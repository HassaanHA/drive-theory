#!/usr/bin/env python3
"""Check the rule questions of one country without writing anything (safe to run while others edit content).

  python3 -I tools/check_content.py dk                       check every rules file
  python3 -I tools/check_content.py dk --files 03_speed.md   check only these files (compared against the whole country)
  python3 -I tools/check_content.py dk --show                also print the flagged questions with their options

Checks:
  errors     a file that does not parse (same rules as build_content.py), or an id used twice in the country
  LONG       one right answer, text options only, and the right answer is clearly the longest
             (more than 1.3 x the longest wrong option, in either language): a learner can guess it from length
  SHORT      the right answer is less than half as long as the shortest wrong option (the opposite give-away)
  REPEAT     two questions ask the same thing: same image and question text, or almost the same words in the
             English question + right answer (sign questions generated from signs.tsv are included)

Exit code 1 when a checked file has an error, a LONG or a REPEAT. SHORT is a warning.
"""
import importlib.util
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
_spec = importlib.util.spec_from_file_location("build_content", ROOT / "tools" / "build_content.py")
build = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(build)

LONG_RATIO = 1.3
SHORT_RATIO = 0.5
REPEAT_JACCARD = 0.7
STOPWORDS = set("""a an the of to in on at by for with from and or is are be been was were it its this that these
those you your do does did may must can should what which who when where how why there their they he she his her
as if than then so not no any all some one into over under up out about after before while also""".split())


def words(text):
    return {w for w in re.findall(r"[a-z0-9åäöæø]+", text.lower()) if w not in STOPWORDS}


def length_flags(q, langs):
    """LONG / SHORT for one-answer text questions, else None."""
    if len(q["correct"]) != 1 or any(o.get("image") for o in q["options"]) or len(q["options"]) < 2:
        return None
    flags = set()
    for lang in langs:
        lens = [len(o["text"][lang]) for o in q["options"]]
        right = lens[q["correct"][0]]
        wrong = [n for i, n in enumerate(lens) if i != q["correct"][0]]
        if right > LONG_RATIO * max(wrong):
            flags.add("LONG")
        if right < SHORT_RATIO * min(wrong):
            flags.add("SHORT")
    return flags


def is_longest(q, lang):
    lens = [len(o["text"][lang]) for o in q["options"]]
    right = lens[q["correct"][0]]
    return lens.count(max(lens)) == 1 and right == max(lens)


def repeat_key(q):
    right = " ".join(q["options"][i]["text"]["en"] for i in q["correct"])
    # The exact-text check keeps every word: "When must you ..." and "When may you not ..." are different questions.
    exact = " ".join(re.findall(r"[a-z0-9åäöæø]+", q["question"]["en"].lower()))
    return (q.get("image") or "", exact, words(q["question"]["en"] + " " + right))


def main():
    args = sys.argv[1:]
    if not args:
        raise SystemExit(__doc__)
    country = args[0]
    show = "--show" in args
    scope = None
    if "--files" in args:
        scope = {a for a in args[args.index("--files") + 1:] if not a.startswith("--")}

    meta = json.loads((ROOT / "content" / country / "country.json").read_text(encoding="utf-8"))
    langs = meta["languages"]
    categories = {c["key"] for c in meta["categories"]}
    signs = build.load_signs(country, langs)
    by_code = {s["code"]: s for s in signs}

    errors, questions, file_of = [], [], {}
    for q in build.sign_questions(country, signs, langs):
        questions.append(q)
        file_of[q["id"]] = "signs.tsv"
    paths = sorted((ROOT / "content" / country / "rules").glob("*.md"))
    if scope:
        unknown = scope - {p.name for p in paths}
        if unknown:
            raise SystemExit(f"unknown files: {sorted(unknown)}")
    for path in paths:
        try:
            parsed = build.parse_rule_file(path, country, langs, by_code, categories)
        except build.BuildError as e:
            if scope is None or path.name in scope:
                errors.append(f"{path.name}: {e}")
            continue
        for q in parsed:
            questions.append(q)
            file_of[q["id"]] = path.name

    def in_scope(q):
        f = file_of[q["id"]]
        return f != "signs.tsv" and (scope is None or f in scope)

    checked = [q for q in questions if in_scope(q)]
    ids = [q["id"] for q in questions]
    for q in checked:
        if ids.count(q["id"]) > 1:
            errors.append(f"{file_of[q['id']]}: id {q['id']} is used more than once")

    long_, short = [], []
    single = longest = 0
    for q in checked:
        flags = length_flags(q, langs)
        if flags is None:
            continue
        single += 1
        longest += is_longest(q, langs[0])
        if "LONG" in flags:
            long_.append(q)
        if "SHORT" in flags:
            short.append(q)

    keys = {q["id"]: repeat_key(q) for q in questions}
    repeats, seen = [], set()
    for q in checked:
        img, qwords, qa = keys[q["id"]]
        for other in questions:
            if other["id"] == q["id"] or (other["id"], q["id"]) in seen:
                continue
            oimg, owords, oa = keys[other["id"]]
            if img != oimg:
                continue
            same_text = qwords and qwords == owords
            jac = len(qa & oa) / max(1, len(qa | oa))
            if same_text or jac >= REPEAT_JACCARD:
                seen.add((q["id"], other["id"]))
                repeats.append((q, other, jac))

    def line(q):
        opts = " | ".join(("+" if i in q["correct"] else "-") + o["text"]["en"] for i, o in enumerate(q["options"]))
        return f"    {q['id']} ({file_of[q['id']]}): {q['question']['en']}\n      {opts}"

    for e in errors:
        print(f"ERROR  {e}")
    for q in long_:
        print(f"LONG   {q['id']} ({file_of[q['id']]})")
        if show:
            print(line(q))
    for q in short:
        print(f"SHORT  {q['id']} ({file_of[q['id']]})")
        if show:
            print(line(q))
    for q, other, jac in repeats:
        print(f"REPEAT {q['id']} ({file_of[q['id']]}) ~ {other['id']} ({file_of[other['id']]}) words {jac:.2f}")
        if show:
            print(line(q))
            print(line(other))
    share = f"{100 * longest // single}%" if single else "-"
    print(f"\n{len(checked)} questions checked | errors {len(errors)} | LONG {len(long_)} | SHORT {len(short)} | "
          f"REPEAT {len(repeats)} | right answer is the longest in {share} of one-answer text questions (fair: ~25-35%)")
    sys.exit(1 if errors or long_ or repeats else 0)


if __name__ == "__main__":
    main()
