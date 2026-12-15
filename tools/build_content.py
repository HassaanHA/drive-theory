#!/usr/bin/env python3
"""Build the bundled question bank for one country from the human-readable sources in content/<country>/.

Sources (all reviewable by a driving instructor without reading JSON):
  content/<country>/signs.tsv        sign catalogue -> "what does this sign mean?" questions
  content/<country>/rules/*.md       hand-written rule questions (format below)
  content/<country>/guide.md         "how to get your licence" steps
  content/<country>/country.json     languages, categories, exam format

Rule question format (one block per question, blocks separated by a line with only "---"):

  ## rw-01                          stable id (progress is stored per id: never renumber)
  C: right_of_way                   category key (optional: defaults to the file's "# category:" line)
  I: B4                             optional sign image (code from signs.tsv)
  Q: Swedish question || English question
  + correct option sv || en         one or more "+" lines
  - wrong option sv || en
  E: explanation sv || en
  S: Trafikförordningen (1998:1276) 3 kap. 21 §

Output: composeApp/src/commonMain/composeResources/files/<country>/bank.json
The build fails on any incomplete question (missing language, no correct answer, unknown image ...).

Usage: python3 -I tools/build_content.py se
"""
import hashlib
import json
import pathlib
import random
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / "composeApp/src/commonMain/composeResources/files"

# Signs that also get a reverse question ("which sign means ...?" with four sign images).
REVERSE = {
    "se": ["A10", "A19", "A28", "A29", "A34", "A35", "A36", "A39", "B1", "B2", "B4", "B5", "B6", "B7", "B8",
           "C1", "C2", "C17", "C19", "C25", "C26", "C27", "C28", "C35", "C38", "C39", "D1c", "D2", "D3", "D4",
           "D5", "D6", "D10", "E1", "E3", "E5", "E6", "E7", "E9", "E15", "E16", "E17", "E18", "E19", "E24"],
    "dk": ["A11", "A16", "A17", "A19", "A21", "A22", "A26", "A31", "A36", "A39", "A72", "A73", "A99",
           "B11", "B13", "B15", "B16", "B17", "B18", "B19", "C11.2", "C12", "C19", "C21", "C51", "C53", "C55",
           "C56", "C59", "C61", "C62", "D11", "D12", "D21", "D22", "D27", "D55", "E17", "E18", "E19", "E33",
           "E42", "E43", "E49", "E51", "E53", "E55", "E56", "E90"],
    "fi": ["A1.1", "A2.1", "A4", "A5", "A8", "A10", "A11", "A13", "A14", "A15", "A16", "A17", "A18", "A20.1",
           "A21", "A22.3", "A23", "A24", "A26", "A27", "A29.1", "A33", "B1", "B2", "B3", "B4", "B5", "B6", "B7",
           "C1", "C2", "C17", "C18", "C20", "C28", "C29", "C32", "C33", "C34", "C37", "C38", "C39", "C44.1",
           "C47", "C48", "D1.1", "D2", "D3.1", "D4", "D5", "D6", "D10", "E1", "E5", "E14.1", "E15", "E17", "E21",
           "E22", "E24", "E26", "E28", "F24.1", "F25", "H19.1", "H20"],
}

SIGN_Q = {
    "se": {"sv": "Vad betyder det här vägmärket?", "en": "What does this road sign mean?"},
    "dk": {"da": "Hvad betyder denne færdselstavle?", "en": "What does this road sign mean?"},
    "fi": {"fi": "Mitä tämä liikennemerkki tarkoittaa?", "sv": "Vad betyder det här vägmärket?",
           "en": "What does this road sign mean?"},
}
REVERSE_Q = {
    "se": {"sv": "Vilket vägmärke betyder: {name}?", "en": "Which road sign means: {name}?"},
    "dk": {"da": "Hvilken færdselstavle betyder: {name}?", "en": "Which road sign means: {name}?"},
    "fi": {"fi": "Mikä liikennemerkki tarkoittaa: {name}?", "sv": "Vilket vägmärke betyder: {name}?",
           "en": "Which road sign means: {name}?"},
}
SIGN_SOURCE = {
    "se": {"A": "2 kap. 5 §", "B": "2 kap. 6 §", "C": "2 kap. 8 §", "D": "2 kap. 10 §", "E": "2 kap. 12 §",
           "F": "2 kap. 17 §", "G": "2 kap. 22 §", "H": "2 kap. 24 §", "I": "2 kap. 26 §", "J": "2 kap. 27 §",
           "T": "2 kap. 30 §", "X": "5 kap."},
    "dk": {"A": "§ 13", "B": "§ 16", "C": "§ 19", "D": "§ 23", "E": "§ 27"},
    "fi": {c: "liite 3" for c in "ABCDEFGHI"},
}
SIGN_LAW = {"se": "Vägmärkesförordningen (2007:90)", "dk": "Bekendtgørelse om vejafmærkning (BEK nr. 425 af 13/04/2023)",
            "fi": "Tieliikennelaki (729/2018)"}


class BuildError(Exception):
    pass


def seeded(key):
    return random.Random(int(hashlib.sha256(key.encode()).hexdigest()[:12], 16))


def split_langs(text, langs, where):
    parts = [p.strip() for p in text.split("||")]
    if len(parts) != len(langs) or not all(parts):
        raise BuildError(f"{where}: expected {len(langs)} non-empty languages separated by '||': {text!r}")
    return dict(zip(langs, parts))


def load_signs(country, langs):
    signs = []
    for n, line in enumerate((ROOT / "content" / country / "signs.tsv").read_text(encoding="utf-8").splitlines(), 1):
        if not line.strip() or line.startswith("#"):
            continue
        cols = line.split("\t")
        if len(cols) != 2 + 2 * len(langs):
            raise BuildError(f"signs.tsv:{n}: expected {2 + 2 * len(langs)} columns, got {len(cols)}")
        code, _file = cols[0], cols[1]
        names = dict(zip(langs, cols[2:2 + len(langs)]))
        meanings = dict(zip(langs, cols[2 + len(langs):]))
        img = f"signs/{country}/{code}.png"
        if not (RES / img).exists():
            raise BuildError(f"signs.tsv:{n}: image {img} missing - run tools/fetch_sign_images.py {country}")
        signs.append({"code": code, "base": re.sub(r"[a-z]$", "", code), "cls": code[0],
                      "names": names, "meanings": meanings, "image": img})
    return signs


def sign_questions(country, signs, langs):
    by_code = {s["code"]: s for s in signs}
    questions = []

    def distractors(sign, salt):
        pool = [s for s in signs if s["cls"] == sign["cls"] and s["base"] != sign["base"]]
        if len(pool) < 3:  # small classes borrow from neighbouring information classes
            pool = [s for s in signs if s["base"] != sign["base"] and s["cls"] in "EFGHIJTX"]
        rng = seeded(f"{country}-{salt}-{sign['code']}")
        return rng.sample(pool, 3)

    for s in signs:
        opts = [s] + distractors(s, "m")
        seeded(f"{country}-order-{s['code']}").shuffle(opts)
        law = SIGN_LAW[country]
        questions.append({
            "id": f"{country}-sign-{s['code']}",
            "category": "signs",
            "image": s["image"],
            "question": SIGN_Q[country],
            "options": [{"text": o["names"]} for o in opts],
            "correct": [opts.index(s)],
            "explanation": {l: f"{s['names'][l]}: {s['meanings'][l]}" for l in langs},
            "source": f"{law} {SIGN_SOURCE[country].get(s['cls'], '')}, {s['base']}".replace(" ,", ","),
        })

    for code in REVERSE.get(country, []):
        if code not in by_code:
            raise BuildError(f"REVERSE lists unknown sign {code}")
        s = by_code[code]
        opts = [s] + distractors(s, "r")
        seeded(f"{country}-rorder-{code}").shuffle(opts)
        questions.append({
            "id": f"{country}-signr-{code}",
            "category": "signs",
            "image": None,
            "question": {l: REVERSE_Q[country][l].format(name=s["names"][l]) for l in langs},
            "options": [{"text": {l: o["base"] for l in langs}, "image": o["image"]} for o in opts],
            "correct": [opts.index(s)],
            "explanation": {l: f"{s['base']} – {s['names'][l]}: {s['meanings'][l]}" for l in langs},
            "source": f"{SIGN_LAW[country]} {SIGN_SOURCE[country].get(s['cls'], '')}, {s['base']}",
        })
    return questions


def rule_questions(country, langs, signs, categories):
    by_code = {s["code"]: s for s in signs}
    questions = []
    for path in sorted((ROOT / "content" / country / "rules").glob("*.md")):
        questions += parse_rule_file(path, country, langs, by_code, categories)
    return questions


def parse_rule_file(path, country, langs, by_code, categories):
    """All questions of one rules/*.md file; raises BuildError on the first incomplete one."""
    questions = []
    text = path.read_text(encoding="utf-8")
    m = re.search(r"^# category:\s*(\S+)", text, re.M)
    default_cat = m.group(1) if m else None
    for block in re.split(r"^---\s*$", text, flags=re.M):
        lines = [l.rstrip() for l in block.strip().splitlines() if l.strip() and not l.startswith("# ")]
        if not lines:
            continue
        head = lines[0]
        if not head.startswith("## "):
            raise BuildError(f"{path.name}: block must start with '## <id>': {head!r}")
        qid = f"{country}-{head[3:].strip()}"
        where = f"{path.name} {qid}"
        q = {"id": qid, "category": default_cat, "image": None, "options": [], "correct": []}
        for line in lines[1:]:
            tag, _, rest = line.partition(" ")
            if tag == "C:":
                q["category"] = rest.strip()
            elif tag == "I:":
                code = rest.strip()
                if code not in by_code:
                    raise BuildError(f"{where}: unknown sign image {code}")
                q["image"] = by_code[code]["image"]
            elif tag == "Q:":
                q["question"] = split_langs(rest, langs, where)
            elif tag in ("+", "-"):
                if tag == "+":
                    q["correct"].append(len(q["options"]))
                q["options"].append({"text": split_langs(rest, langs, where)})
            elif tag == "E:":
                q["explanation"] = split_langs(rest, langs, where)
            elif tag == "S:":
                q["source"] = rest.strip()
            else:
                raise BuildError(f"{where}: unknown line {line!r}")
        for key in ("question", "explanation", "source"):
            if not q.get(key):
                raise BuildError(f"{where}: missing {key}")
        if q["category"] not in categories:
            raise BuildError(f"{where}: unknown category {q['category']!r}")
        if len(q["options"]) < 2 or not q["correct"]:
            raise BuildError(f"{where}: needs at least 2 options and 1 correct")
        texts = [o["text"][langs[0]] for o in q["options"]]
        if len(set(texts)) != len(texts):
            raise BuildError(f"{where}: duplicate option text")
        # Shuffle so the right answer is not always first (stable per id).
        order = list(range(len(q["options"])))
        seeded(qid).shuffle(order)
        q["correct"] = sorted(order.index(i) for i in q["correct"])
        q["options"] = [q["options"][i] for i in order]
        questions.append(q)
    return questions


def parse_guide(country, langs):
    path = ROOT / "content" / country / "guide.md"
    if not path.exists():
        return []
    steps = []
    for block in re.split(r"^---\s*$", path.read_text(encoding="utf-8"), flags=re.M):
        lines = [l.rstrip() for l in block.strip().splitlines() if l.strip() and not l.startswith("# ")]
        if not lines:
            continue
        step = {"title": None, "body": {l: [] for l in langs}, "link": None}
        for line in lines:
            tag, _, rest = line.partition(" ")
            if tag == "T:":
                step["title"] = split_langs(rest, langs, "guide")
            elif tag.rstrip(":") in langs and tag.endswith(":"):
                step["body"][tag.rstrip(":")].append(rest.strip())
            elif tag == "L:":
                step["link"] = rest.strip()
            else:
                raise BuildError(f"guide.md: unknown line {line!r}")
        if not step["title"] or not all(step["body"][l] for l in langs):
            raise BuildError(f"guide.md: step incomplete: {lines[0]!r}")
        steps.append(step)
    return steps


def main():
    country = sys.argv[1]
    meta = json.loads((ROOT / "content" / country / "country.json").read_text(encoding="utf-8"))
    langs = meta["languages"]
    categories = {c["key"] for c in meta["categories"]}
    try:
        signs = load_signs(country, langs)
        questions = sign_questions(country, signs, langs) + rule_questions(country, langs, signs, categories)
        guide = parse_guide(country, langs)
    except BuildError as e:
        raise SystemExit(f"BUILD FAILED: {e}")
    ids = [q["id"] for q in questions]
    dupes = {i for i in ids if ids.count(i) > 1}
    if dupes:
        raise SystemExit(f"BUILD FAILED: duplicate ids {sorted(dupes)}")
    bank = {"country": country.upper(), "version": meta["version"], "languages": langs,
            "exam": meta["exam"], "categories": meta["categories"], "guide": guide, "questions": questions}
    out = RES / country / "bank.json"
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(bank, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    per_cat = {}
    for q in questions:
        per_cat[q["category"]] = per_cat.get(q["category"], 0) + 1
    print(f"{len(questions)} questions -> {out.relative_to(ROOT)}")
    for c in meta["categories"]:
        print(f"  {c['key']:<14} {per_cat.get(c['key'], 0)}")
    print(f"  guide steps    {len(guide)}")


if __name__ == "__main__":
    main()
