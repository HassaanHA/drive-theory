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
  P: 4                              error points, only in a country whose exam counts them (Germany): 2-5;
                                    without it the category's "points" from country.json applies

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
    "de": ["101", "102", "114", "123", "125", "131", "133-10", "136-10", "138-10", "142-10", "151", "201", "205",
           "206", "208", "209", "215", "220-20", "222", "224", "237", "239", "240", "241-30", "242.1", "244.1", "245",
           "250", "251", "253", "254", "260", "267", "268", "270.1", "272", "274.1", "275-30", "276", "277", "277.1",
           "282", "283", "286", "290.1", "301", "306", "307", "308", "310", "311", "314", "325.1", "327", "330.1",
           "331.1", "350", "357", "600", "605", "610", "625"],
    "no": ["100", "104", "106", "110", "114", "116", "122", "124", "126", "134", "135", "140", "142", "146.1",
           "149", "202", "204", "206", "208", "210", "212", "214", "302", "306.0", "306.1", "306.7", "330.1", "332",
           "334", "336", "362", "364", "366", "370", "372", "402.3", "404.1", "406", "502", "503", "508.1", "509",
           "516", "520", "522", "524", "526", "527.1", "530", "540", "548", "552", "556.1", "565", "570", "806",
           "812", "828.3", "831"],
    "fr": ["A1a", "A2b", "A3", "A4", "A7", "A8", "A13a", "A13b", "A14", "A15b", "A17", "A18", "A19", "A21", "A24",
           "AB1", "AB2", "AB3a", "AB4", "AB6", "AB7", "AB25", "B0", "B1", "B2a", "B2c", "B3", "B6a1", "B6d", "B7b",
           "B9b", "B9i", "B12", "B14-50", "B15", "B16", "B21-1", "B21a1", "B21b", "B22a", "B25", "B26", "B27a", "B30",
           "B31", "B33-70", "B34", "B52", "B54", "C1a", "C4a", "C8", "C12", "C13a", "C18", "C20a", "C26a", "C107",
           "C111", "C115", "C207", "EB10", "EB20", "AK5"],
}

SIGN_Q = {
    "se": {"sv": "Vad betyder det här vägmärket?", "en": "What does this road sign mean?"},
    "dk": {"da": "Hvad betyder denne færdselstavle?", "en": "What does this road sign mean?"},
    "fi": {"fi": "Mitä tämä liikennemerkki tarkoittaa?", "sv": "Vad betyder det här vägmärket?",
           "en": "What does this road sign mean?"},
    "de": {"de": "Was bedeutet dieses Verkehrszeichen?", "en": "What does this road sign mean?"},
    "no": {"nb": "Hva betyr dette trafikkskiltet?", "en": "What does this road sign mean?"},
    "fr": {"fr": "Que signifie ce panneau ?", "en": "What does this road sign mean?"},
}
REVERSE_Q = {
    "se": {"sv": "Vilket vägmärke betyder: {name}?", "en": "Which road sign means: {name}?"},
    "dk": {"da": "Hvilken færdselstavle betyder: {name}?", "en": "Which road sign means: {name}?"},
    "fi": {"fi": "Mikä liikennemerkki tarkoittaa: {name}?", "sv": "Vilket vägmärke betyder: {name}?",
           "en": "Which road sign means: {name}?"},
    "de": {"de": "Welches Verkehrszeichen bedeutet: {name}?", "en": "Which road sign means: {name}?"},
    "no": {"nb": "Hvilket trafikkskilt betyr: {name}?", "en": "Which road sign means: {name}?"},
    "fr": {"fr": "Quel panneau signifie : {name} ?", "en": "Which road sign means: {name}?"},
}
SIGN_SOURCE = {
    "se": {"A": "2 kap. 5 §", "B": "2 kap. 6 §", "C": "2 kap. 8 §", "D": "2 kap. 10 §", "E": "2 kap. 12 §",
           "F": "2 kap. 17 §", "G": "2 kap. 22 §", "H": "2 kap. 24 §", "I": "2 kap. 26 §", "J": "2 kap. 27 §",
           "T": "2 kap. 30 §", "X": "5 kap."},
    "dk": {"A": "§ 13", "B": "§ 16", "C": "§ 19", "D": "§ 23", "E": "§ 27"},
    "fi": {c: "liite 3" for c in "ABCDEFGHI"},
    # Germany: the annex of the StVO the sign is in ("M" = road markings, see sign_class).
    "de": {"1": "Anlage 1", "2": "Anlage 2", "3": "Anlage 3", "4": "Anlage 3", "6": "Anlage 4",
           "Z": "§ 39 Abs. 3 (Zusatzzeichen, Verkehrszeichenkatalog)"},
    # Norway: the section of skiltforskriften that lists the sign group (first digit of the sign number).
    "no": {"1": "§ 4", "2": "§ 6", "3": "§ 8", "4": "§ 10", "5": "§ 12", "6": "§ 14", "8": "§ 18", "9": "§ 20"},
    # France: the part of the IISR that deals with the sign's family (see sign_class).
    "fr": {"A": "2e partie", "G": "2e partie", "AB": "3e partie", "B": "4e partie", "C": "5e partie", "E": "5e partie",
           "AK": "8e partie"},
}
SIGN_LAW = {"se": "Vägmärkesförordningen (2007:90)", "dk": "Bekendtgørelse om vejafmærkning (BEK nr. 425 af 13/04/2023)",
            "fi": "Tieliikennelaki (729/2018)", "de": "Straßenverkehrs-Ordnung (StVO)",
            "no": "Skiltforskriften (FOR-2005-10-07-1219)",
            "fr": "Instruction interministérielle sur la signalisation routière (IISR)"}

# German signs that settle who goes first: a wrong answer costs 5 error points, as in the real test.
DE_PRIORITY_SIGNS = {"102", "201", "205", "206", "208", "215", "301", "306", "307", "308", "342", "350", "101-11"}
# German road markings (drawn in perspective): they are only mixed with each other as wrong options.
DE_MARKINGS = {"293", "294", "295", "296", "297", "297.1", "298", "299", "340", "341", "342"}
POINTS_RANGE = range(2, 6)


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
        # Germany and France: a letter or number suffix is a different sign (A1a right bend, A1b left bend).
        base = code if country in ("de", "fr") else re.sub(r"[a-z]$", "", code)
        signs.append({"code": code, "base": base, "cls": sign_class(country, code),
                      "label": code[1:] if country == "de" and code.startswith("Z") else base,
                      "names": names, "meanings": meanings, "image": img})
    return signs


def sign_class(country, code):
    if country == "de" and code in DE_MARKINGS:
        return "M"
    if country == "fr" and code[:2] in ("AB", "AK"):  # priority signs and temporary signs are their own families
        return code[:2]
    return code[0]


def sign_source(country, s):
    if country == "de":
        annex = "Anlage 2" if s["cls"] == "M" and s["code"] < "300" else "Anlage 3" if s["cls"] == "M" else SIGN_SOURCE["de"][s["cls"]]
        return f"{SIGN_LAW['de']} {annex}, {'Zusatzzeichen' if s['cls'] == 'Z' else 'Zeichen'} {s['label']}"
    return f"{SIGN_LAW[country]} {SIGN_SOURCE[country].get(s['cls'], '')}, {s['base']}".replace(" ,", ",")


def sign_points(country, s):
    """Error points of a sign question (only for a country whose exam counts them)."""
    if s["code"] in DE_PRIORITY_SIGNS:
        return 5
    return 4 if s["cls"] == "1" else 3


def sign_questions(country, signs, langs):
    by_code = {s["code"]: s for s in signs}
    questions = []

    def distractors(sign, salt):
        pool = [s for s in signs if s["cls"] == sign["cls"] and s["base"] != sign["base"]]
        if len(pool) < 3:  # small classes borrow from neighbouring information classes
            pool = [s for s in signs if s["base"] != sign["base"] and s["cls"] in "EFGHIJTX"]
        if len(pool) < 3:  # numbered sign groups (Norway) have no letter classes to borrow from: any other sign
            pool = [s for s in signs if s["base"] != sign["base"]]
        rng = seeded(f"{country}-{salt}-{sign['code']}")
        return rng.sample(pool, 3)

    for s in signs:
        opts = [s] + distractors(s, "m")
        seeded(f"{country}-order-{s['code']}").shuffle(opts)
        questions.append({
            "id": f"{country}-sign-{s['code']}",
            "category": "signs",
            "image": s["image"],
            "question": SIGN_Q[country],
            "options": [{"text": o["names"]} for o in opts],
            "correct": [opts.index(s)],
            "explanation": {l: f"{s['names'][l]}: {s['meanings'][l]}" for l in langs},
            "source": sign_source(country, s),
            "points": sign_points(country, s),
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
            "options": [{"text": {l: o["label"] for l in langs}, "image": o["image"]} for o in opts],
            "correct": [opts.index(s)],
            "explanation": {l: f"{s['label']} – {s['names'][l]}: {s['meanings'][l]}" for l in langs},
            "source": sign_source(country, s) if country == "de"
            else f"{SIGN_LAW[country]} {SIGN_SOURCE[country].get(s['cls'], '')}, {s['base']}",
            "points": sign_points(country, s),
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
            elif tag == "P:":
                if not rest.strip().isdigit() or int(rest) not in POINTS_RANGE:
                    raise BuildError(f"{where}: P: must be 2, 3, 4 or 5")
                q["points"] = int(rest)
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


# ---------------------------------------------------------------- drives

ACTOR_KINDS = {"car", "van", "bus", "truck", "tractor", "ambulance", "bike", "pedestrian", "child", "ball",
               "moose", "deer", "reindeer", "train", "tram"}
WEATHERS = ("day", "dusk", "snow", "night", "rain", "fog")
RING = 7.0  # width of a roundabout's circulating lane, as Roundabout.RING in the app
# Groups that only appear in a drive's JSON when the script uses them, so older drives stay byte-for-byte the same.
OPTIONAL_GROUPS = ("beams", "works", "tunnels", "tramways", "roundabouts")
LIGHT_STATES = {"red", "red_amber", "green", "amber", "off"}


def _num(text, where):
    try:
        return float(text)
    except ValueError:
        raise BuildError(f"{where}: not a number: {text!r}")


def _opts(tokens, where, allowed):
    opts, flags = {}, set()
    for tok in tokens:
        if "=" in tok:
            k, _, v = tok.partition("=")
            if k not in allowed:
                raise BuildError(f"{where}: unknown option {k!r}")
            opts[k] = v
        else:
            if tok not in allowed:
                raise BuildError(f"{where}: unknown word {tok!r}")
            flags.add(tok)
    return opts, flags


def _spot(text, where):
    if "," not in text:
        raise BuildError(f"{where}: expected x,s but got {text!r}")
    x, _, s = text.partition(",")
    return {"x": _num(x, where), "s": _num(s, where)}


def parse_drive(path, country, langs, sign_codes, question_ids):
    """One drive script. See content/README-drives.md for the format."""
    name = path.name
    drive = {"id": None, "title": None, "description": None, "weather": "day", "length": None,
             "roads": [], "curves": [], "speeds": [], "stops": [], "steers": [], "cuts": [], "signs": [],
             "crossings": [], "junctions": [], "lights": [], "rails": [], "actors": [], "cues": [],
             **{group: [] for group in OPTIONAL_GROUPS}}
    for n, raw in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
        line = raw.strip()
        where = f"drives/{name}:{n}"
        if not line or line.startswith("#"):
            continue
        tag, _, rest = line.partition(" ")
        rest = rest.strip()
        if tag == "ID:":
            drive["id"] = f"{country}-drive-{rest}"
        elif tag == "T:":
            drive["title"] = split_langs(rest, langs, where)
        elif tag == "D:":
            drive["description"] = split_langs(rest, langs, where)
        elif tag == "W:":
            if rest not in WEATHERS:
                raise BuildError(f"{where}: weather must be one of {', '.join(WEATHERS)}")
            drive["weather"] = rest
        elif tag == "L:":
            drive["length"] = _num(rest, where)
        elif tag.startswith("@"):
            s = _num(tag[1:], where)
            parse_drive_event(drive, s, rest, where, sign_codes, question_ids, country)
        else:
            raise BuildError(f"{where}: unknown line {line!r}")
    for key in ("id", "title", "description", "length"):
        if not drive[key]:
            raise BuildError(f"drives/{name}: missing {key}")
    if not drive["roads"] or drive["roads"][0]["s"] != 0:
        raise BuildError(f"drives/{name}: needs a road at @0")
    if not drive["cues"]:
        raise BuildError(f"drives/{name}: has no 'ask' line")
    length = drive["length"]
    for group in ("speeds", "stops", "signs", "crossings", "junctions", "lights", "rails", "cues", "beams",
                  "works", "tunnels", "tramways", "roundabouts"):
        for item in drive[group]:
            if not 0 <= item["s"] <= length or not item.get("to", 0) <= length:
                raise BuildError(f"drives/{name}: {group[:-1]} at {item['s']} is outside the drive (0-{length})")
    for ring in drive["roundabouts"]:
        # Our car only drives straight on: it would drive into the island, so a cut must skip the ring.
        near, far = ring["s"] - ring["radius"] - 1, ring["s"] + ring["radius"] + RING
        if not any(cut["s"] <= near and cut["to"] >= far for cut in drive["cuts"]):
            raise BuildError(f"drives/{name}: the roundabout at {ring['s']} needs a cut from before {near} to after {far}")
    if drive["weather"] != "night" and drive["beams"]:
        raise BuildError(f"drives/{name}: 'beam' only shows at night (W: night)")
    for cut in drive["cuts"]:
        for cue in drive["cues"]:
            if cut["s"] < cue["s"] < cut["to"]:
                raise BuildError(f"drives/{name}: the ask at {cue['s']} is skipped by the cut {cut['s']}->{cut['to']}")
    for key in ("cues", "speeds", "stops", "steers", "cuts", "roads", "beams"):
        drive[key].sort(key=lambda item: item["s"])
    for group in OPTIONAL_GROUPS:
        if not drive[group]:
            del drive[group]
    return drive


def parse_drive_event(drive, s, rest, where, sign_codes, question_ids, country):
    head, *tokens = rest.split()
    if head == "road":
        if not tokens or tokens[0] not in ("town", "rural", "motorway"):
            raise BuildError(f"{where}: road needs town, rural or motorway")
        opts, _ = _opts(tokens[1:], where, {"lanes", "centre", "cycle", "merge"})
        if opts.get("merge") and tokens[0] != "motorway":
            raise BuildError(f"{where}: merge=yes is for a motorway section only")
        if opts.get("centre", "dashed") not in ("dashed", "solid", "none"):
            raise BuildError(f"{where}: centre must be dashed, solid or none")
        drive["roads"].append({"s": s, "kind": tokens[0], "lanes": int(opts.get("lanes", 2 if tokens[0] == "motorway" else 1)),
                               "centre": opts.get("centre", "dashed"), "cycle": opts.get("cycle") == "yes",
                               "merge": opts.get("merge") == "yes"})
    elif head == "curve":
        if len(tokens) != 2:
            raise BuildError(f"{where}: curve <degrees> <length>")
        drive["curves"].append({"s": s, "degrees": _num(tokens[0], where), "length": _num(tokens[1], where)})
    elif head == "speed":
        drive["speeds"].append({"s": s, "kmh": _num(tokens[0], where)})
    elif head == "stop":
        drive["stops"].append({"s": s, "seconds": _num(tokens[0], where)})
    elif head == "steer":
        opts, _ = _opts(tokens[1:], where, {"len"})
        drive["steers"].append({"s": s, "x": _num(tokens[0], where), "length": _num(opts.get("len", "30"), where)})
    elif head == "cut":
        to = _num(tokens[0], where)
        if to <= s:
            raise BuildError(f"{where}: a cut must jump forward")
        drive["cuts"].append({"s": s, "to": to})
    elif head == "sign":
        if len(tokens) < 2 or tokens[0] not in ("left", "right"):
            raise BuildError(f"{where}: sign <left|right> <CODE[,CODE]>")
        codes = tokens[1].split(",")
        for code in codes:
            if code not in sign_codes:
                raise BuildError(f"{where}: unknown sign {code}")
        opts, _ = _opts(tokens[2:], where, {"x"})
        sign = {"s": s, "side": tokens[0], "codes": codes}
        if "x" in opts:
            sign["x"] = _num(opts["x"], where)
        drive["signs"].append(sign)
    elif head == "crossing":
        drive["crossings"].append({"s": s})
    elif head == "junction":
        if not tokens or tokens[0] not in ("both", "left", "right"):
            raise BuildError(f"{where}: junction <both|left|right> [give=us|them|stop|none]")
        opts, _ = _opts(tokens[1:], where, {"give", "tram"})
        give = opts.get("give", "none")
        if give not in ("us", "them", "stop", "none"):
            raise BuildError(f"{where}: give must be us, them, stop or none")
        junction = {"s": s, "left": tokens[0] in ("both", "left"), "right": tokens[0] in ("both", "right"), "give": give}
        if opts.get("tram") == "yes":
            junction["tram"] = True
        drive["junctions"].append(junction)
    elif head == "lights":
        side = tokens[0] if tokens and tokens[0] in ("left", "right") else "right"
        rest_tokens = tokens[1:] if tokens and tokens[0] in ("left", "right") else tokens
        trigger, phases = None, []
        for tok in rest_tokens:
            if tok.startswith("trigger="):
                trigger = _num(tok[8:], where)
            elif "@" in tok:
                state, _, at = tok.partition("@")
                if state not in LIGHT_STATES:
                    raise BuildError(f"{where}: unknown light state {state!r}")
                phases.append({"at": _num(at, where), "state": state})
            else:
                raise BuildError(f"{where}: unknown lights word {tok!r}")
        if trigger is None or not phases:
            raise BuildError(f"{where}: lights need trigger=<s> and at least one state@seconds")
        drive["lights"].append({"s": s, "side": side, "trigger": trigger, "phases": phases})
    elif head == "rail":
        opts, flags = _opts(tokens, where, {"trigger", "down", "up", "nobarriers"})
        for key in ("trigger", "down", "up"):
            if key not in opts:
                raise BuildError(f"{where}: rail needs trigger=, down= and up=")
        drive["rails"].append({"s": s, "barriers": "nobarriers" not in flags, "trigger": _num(opts["trigger"], where),
                               "down": _num(opts["down"], where), "up": _num(opts["up"], where)})
    elif head == "beam":
        if tokens not in (["high"], ["low"]):
            raise BuildError(f"{where}: beam high|low")
        drive["beams"].append({"s": s, "high": tokens[0] == "high"})
    elif head == "works":
        opts, _ = _opts(tokens, where, {"to", "side", "taper"})
        if "to" not in opts or _num(opts["to"], where) <= s:
            raise BuildError(f"{where}: works needs to=<s> after its start")
        side = opts.get("side", "right")
        if side not in ("left", "right"):
            raise BuildError(f"{where}: side must be left or right")
        drive["works"].append({"s": s, "to": _num(opts["to"], where), "side": side,
                               "taper": _num(opts.get("taper", "20"), where)})
    elif head == "tunnel":
        opts, _ = _opts(tokens, where, {"to"})
        if "to" not in opts or _num(opts["to"], where) <= s:
            raise BuildError(f"{where}: tunnel needs to=<s> after its start")
        drive["tunnels"].append({"s": s, "to": _num(opts["to"], where)})
    elif head == "tramway":
        opts, _ = _opts(tokens, where, {"to", "x"})
        if "to" not in opts or "x" not in opts or _num(opts["to"], where) <= s:
            raise BuildError(f"{where}: tramway needs to=<s> after its start and x=<metres>")
        drive["tramways"].append({"s": s, "to": _num(opts["to"], where), "x": _num(opts["x"], where)})
    elif head == "roundabout":
        opts, _ = _opts(tokens, where, {"r", "arms"})
        arms = opts.get("arms", "both")
        if arms not in ("both", "left", "right", "none"):
            raise BuildError(f"{where}: arms must be both, left, right or none")
        radius = _num(opts.get("r", "10"), where)
        if not 4 <= radius <= 30:
            raise BuildError(f"{where}: r must be 4-30 metres")
        drive["roundabouts"].append({"s": s, "radius": radius, "left": arms in ("both", "left"),
                                     "right": arms in ("both", "right")})
    elif head == "ask":
        if not tokens:
            raise BuildError(f"{where}: ask needs at least one question id")
        ids = []
        for qid in tokens:
            full = f"{country}-{qid}"
            if full not in question_ids:
                raise BuildError(f"{where}: unknown question {qid}")
            ids.append(full)
        drive["cues"].append({"s": s, "questions": ids})
    elif head in ACTOR_KINDS:
        spec, sep, route = rest.partition(":")
        if not sep:
            raise BuildError(f"{where}: an actor needs ': x,s | ...' after its options")
        opts, flags = _opts(spec.split()[1:], where, {"colour", "blink", "face", "always", "reflector", "beacon"})
        parts = [p.strip() for p in route.split("|")]
        actor = {"kind": head, "trigger": s, "always": "always" in flags, "colour": int(opts.get("colour", "0")),
                 "start": _spot(parts[0], where), "steps": []}
        for flag in ("reflector", "beacon"):
            if flag in flags:
                actor[flag] = True
        if "blink" in opts:
            if opts["blink"] not in ("left", "right"):
                raise BuildError(f"{where}: blink must be left or right")
            actor["blink"] = opts["blink"]
        if "face" in opts:
            if opts["face"] not in ("back", "front", "left", "right"):
                raise BuildError(f"{where}: face must be back, front, left or right")
            actor["face"] = opts["face"]
        for part in parts[1:]:
            words = part.split()
            if len(words) == 2 and words[0] == "wait" and words[1].endswith("s"):
                actor["steps"].append({"seconds": _num(words[1][:-1], where)})
            elif len(words) == 2 and (words[0].endswith("s") or words[0].endswith("s~")):
                ease = words[0].endswith("~")
                secs = words[0].rstrip("~")[:-1]
                step = {"seconds": _num(secs, where), **_spot(words[1], where)}
                if ease:
                    step["ease"] = True
                actor["steps"].append(step)
            else:
                raise BuildError(f"{where}: actor step must be '<n>s x,s', '<n>s~ x,s' or 'wait <n>s': {part!r}")
        drive["actors"].append(actor)
    else:
        raise BuildError(f"{where}: unknown event {head!r}")


def parse_drives(country, langs, signs, questions):
    folder = ROOT / "content" / country / "drives"
    if not folder.exists():
        return []
    sign_codes = {s["code"] for s in signs}
    question_ids = {q["id"] for q in questions}
    drives = [parse_drive(path, country, langs, sign_codes, question_ids) for path in sorted(folder.glob("*.md"))]
    ids = [d["id"] for d in drives]
    if len(set(ids)) != len(ids):
        raise BuildError(f"duplicate drive ids {ids}")
    return drives


def apply_points(meta, questions):
    """Error points per question for an exam that counts them (Germany); none at all for the others, so their banks
    stay as they were. A rule question's "P:" wins, else its category's "points" from country.json."""
    if meta["exam"].get("maxErrorPoints") is None:
        for q in questions:
            if q.get("points") is not None and not q["id"].split("-", 1)[1].startswith("sign"):
                raise BuildError(f"{q['id']}: 'P:' is only for a country whose exam counts error points")
            q.pop("points", None)
        return
    default = {c["key"]: c.get("points") for c in meta["categories"]}
    for q in questions:
        if q.get("points") is None:
            q["points"] = default.get(q["category"])
        if q["points"] not in POINTS_RANGE:
            raise BuildError(f"{q['id']}: no error points (give 'P:' or a \"points\" for category {q['category']})")


def main():
    country = sys.argv[1]
    meta = json.loads((ROOT / "content" / country / "country.json").read_text(encoding="utf-8"))
    langs = meta["languages"]
    categories = {c["key"] for c in meta["categories"]}
    try:
        signs = load_signs(country, langs)
        questions = sign_questions(country, signs, langs) + rule_questions(country, langs, signs, categories)
        apply_points(meta, questions)
        guide = parse_guide(country, langs)
        drives = parse_drives(country, langs, signs, questions)
    except BuildError as e:
        raise SystemExit(f"BUILD FAILED: {e}")
    ids = [q["id"] for q in questions]
    dupes = {i for i in ids if ids.count(i) > 1}
    if dupes:
        raise SystemExit(f"BUILD FAILED: duplicate ids {sorted(dupes)}")
    bank = {"country": country.upper(), "version": meta["version"], "languages": langs,
            "exam": meta["exam"], "categories": [{k: v for k, v in c.items() if k != "points"} for c in meta["categories"]],
            "guide": guide, "questions": questions, "drives": drives}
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
    print(f"  drives         {len(drives)} ({sum(len(d['cues']) for d in drives)} stops, "
          f"{len({q for d in drives for c in d['cues'] for q in c['questions']})} questions)")


if __name__ == "__main__":
    main()
