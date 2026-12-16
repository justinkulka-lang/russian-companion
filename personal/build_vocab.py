#!/usr/bin/env python3
"""Personal edition, Phase 4: build assets/vocab/words.tsv for the word trainer.

Sources (no Penguin text is used):
  1. Single words and short phrases already in the curriculum pack (LEXICAL examples with an English note).
  2. The 1,000 bundled Shtooka recordings (frequency list), glossed from OpenRussian data
     (Badestrand/russian-dictionary CSVs, CC BY-SA) and hand fixes in personal/src/vocab-glosses.tsv.
  3. personal/src/vocab-extra.tsv: words the stories and FAST lessons need that 1 and 2 lack (gap analysis 12/13/2026).
Each word goes to the earliest unit whose pack content, lesson notes, story or paired FAST lesson uses it, in any
inflected form (OpenRussian forms); frequency words no unit uses are spread across the 30 units by frequency rank,
so every unit has a word list.

Usage: python3 personal/build_vocab.py DICT_DIR
"""
import csv, json, re, sys, unicodedata, pathlib, collections

ROOT = pathlib.Path(__file__).resolve().parent.parent
ASSETS = ROOT / "app/src/main/assets"
STRESS = "́"

def strip(s): return unicodedata.normalize("NFC", s).replace(STRESS, "").replace("'", "").lower().replace("ё", "е").strip()
def stressed(s): return unicodedata.normalize("NFC", re.sub(r"([аеёиоуыэюяАЕЁИОУЫЭЮЯ])'", lambda m: m.group(1) + STRESS, s))

BAD_NOTE = re.compile(r"Written stress mark|If the subject|^nye$|present tense$|^exists$|capital letter|in the past$|participle$|the named man", re.I)
GRAMMAR_NOTE = re.compile(r"nominative|accusative|genitive|dative|instrumental|prepositional|plural|singular|past|tense|to one person|\(she\)|\(he\)")
PROPER = {"александр", "москва", "англия", "борис"}
VOWELS = "аеёиоуыэюя"
# Keep distinct meanings for a recorded adverb and an inflected noun with different stress.
STRESS_HOMOGRAPHS = {"дома"}
# The corrected gloss also admits this word's earlier pack example. Keep its existing progress key.
PACK_ID_OVERRIDES = {"ex-u27-passive-1": "ex-u27-stress-2"}
# FAST companion lesson -> the first unit it is paired with (binder rev 17). FAST 1 (alphabet) is read with Units 1-2.
FAST_FIRST_UNIT = {1: 2, 2: 3, 3: 4, 4: 5, 5: 7, 6: 8, 7: 9, 8: 13, 9: 20, 10: 16}
FORM_COLUMNS = ("sg_", "pl_", "presfut_", "past_", "imperative_", "short_", "decl_")


def spelling(text):
    return stressed(text).lower().strip()


def word_key(text):
    normalized = spelling(text)
    bare = normalized.replace(STRESS, "")
    return normalized if bare in STRESS_HOMOGRAPHS else bare


def clip_key(text):
    normalized = spelling(text)
    return normalized.replace(STRESS, "") if sum(c in VOWELS for c in normalized) == 1 else normalized

def gloss_from(raw):
    senses = [p.strip() for p in re.split(r"[;,]", raw) if p.strip() and not re.search(r"[А-Яа-яЁёA-Za-z]*[А-Яа-яЁё]", p)]
    out = []
    for s in senses:
        if len(out) == 3 or len(", ".join(out + [s])) > 30: break
        out.append(s)
    return ", ".join(out or senses[:1])

def main(dict_dir):
    pack = json.load(open(ASSETS / "content/v2-curriculum.json", encoding="utf-8"))
    catalog = json.load(open(ASSETS / "content/bundled-content.json", encoding="utf-8"))
    texts = {t["id"]: t["stressMarkedText"] for t in catalog["sourceTexts"]}
    freq = [(a["id"], texts[a["sourceTextId"]]) for a in catalog["audioModels"]
            if (ASSETS / a["localAudioReference"]).is_file()]
    clip_text = {cid: stressed(text) for cid, text in freq}
    clip_by_form = {clip_key(t): cid for cid, t in freq}
    for cid, text in freq:
        key = word_key(text)
        if key == spelling(text).replace(STRESS, ""):
            clip_by_form.setdefault(key, cid)

    dic = {}
    lemmas = collections.defaultdict(set)
    for name in ["nouns", "verbs", "adjectives", "others"]:
        for r in csv.DictReader(open(pathlib.Path(dict_dir) / f"{name}.csv", encoding="utf-8"), delimiter="\t"):
            if r["translations_en"].strip():
                bare = strip(r["bare"])
                dic.setdefault(bare, r["translations_en"])
                for col, val in r.items():
                    if isinstance(val, str) and col.startswith(FORM_COLUMNS):
                        for form in val.split(","):
                            if strip(form): lemmas[strip(form)].add(bare)
    fixes = {}
    fix_path = ROOT / "personal/src/vocab-glosses.tsv"
    if fix_path.exists():
        for line in fix_path.read_text(encoding="utf-8").splitlines():
            if line.strip() and not line.startswith("#"):
                ru, en = line.split("\t")
                fixes[word_key(ru)] = en.strip()

    # Where each unit uses words: pack examples/items plus lesson notes.
    unit_tokens = collections.defaultdict(set)
    tok = re.compile(r"[А-Яа-яЁё́'-]+")
    def unit_of(ident, objective=""):
        m = re.match(r"(?:ex-|)u(\d+)-", ident) or re.match(r"obj-u(\d+)-", objective or "")
        return int(m.group(1)) if m else None
    # Phrases must be contiguous within one example, option, or line. Matching
    # unrelated words anywhere in a unit surfaced future paradigms four units early.
    phrases = collections.defaultdict(set)
    def add_text(u, text):
        for line in text.splitlines():
            tokens = [strip(t).strip("-") for t in tok.findall(line)]
            for i, form in enumerate(tokens):
                if not form: continue
                unit_tokens[u].add(form)
                if form not in dic: unit_tokens[u].update(lemmas.get(form, ()))
                for size in (2, 3):
                    phrases[u].add(" ".join(tokens[i:i + size]))
    for e in pack["examples"]:
        u = unit_of(e["id"], e.get("objectiveId"))
        if u: add_text(u, e["display"])
    for it in pack["items"]:
        u = unit_of(it["id"], it.get("objectiveId"))
        if u:
            for text in (it["prompt"], it["answer"], *it["options"]): add_text(u, text)
    for u in range(1, 31):
        for p in (ROOT / f"personal/src/unit-{u:02d}.md", ROOT / f"personal/src/story/unit-{u:02d}.md"):
            if p.exists(): add_text(u, p.read_text(encoding="utf-8"))
    # A FAST lesson split across binder lessons has "## Unit N starts here" pages; text after one belongs to unit N.
    # FAST 1's second part (Unit 2) is letter-reading practice, not vocabulary, so it places no words.
    for lesson, u in FAST_FIRST_UNIT.items():
        p = ROOT / f"personal/src/fast/fast-{lesson:02d}.md"
        if not p.exists(): continue
        parts = re.split(r"^## Unit (\d+) starts here\s*$", p.read_text(encoding="utf-8"), flags=re.M)
        add_text(u, parts[0])
        for i in range(1, len(parts), 2):
            if lesson != 1: add_text(int(parts[i]), parts[i + 1])
    def first_unit(form):
        form = strip(form)
        uses = phrases if " " in form else unit_tokens
        for u in range(1, 31):
            if form in uses[u]: return u
        return None

    rows, seen = [], set()
    for e in pack["examples"]:
        if e["kind"] != "LEXICAL": continue
        disp, note = e["display"].strip(), (e.get("note") or "").strip()
        if not note or len(note) > 40 or len(disp.split()) > 3 or re.search(r"[.!?…]", disp): continue
        if re.search(r"[A-Za-z]", disp) or not re.search(r"[А-Яа-яЁё]", disp): continue
        note = note.rstrip(".").strip()
        if re.search(r"[А-Яа-яЁё]", note) or BAD_NOTE.search(note): note = ""
        if len(disp.split()) == 1 and len(note) > 1 and note[0].isupper() and note[1].islower() and not re.match(r"(I|I'm|Monday|Tuesday|Wednesday|Thursday|Friday|Saturday|Sunday|January|February|March|April|May|June|July|August|September|October|November|December|England|USSR|USA)\b", note): note = note[0].lower() + note[1:]
        u = unit_of(e["id"], e.get("objectiveId"))
        key = word_key(disp)
        lookup = strip(disp)
        if not u or key in seen: continue
        u = min(u, first_unit(lookup) or u)
        if fixes.get(key) == "-": continue  # a gloss of "-" drops a pack card (audit M4: grouped answers)
        if key in fixes:
            note = fixes[key]
        if len(disp.split()) == 1:
            # A single word must be a dictionary headword, or carry a note that names its grammatical form.
            if key not in fixes:
                if lookup not in dic and not GRAMMAR_NOTE.search(note): continue
                if lookup in dic and not note: note = gloss_from(dic[lookup])
            if disp[:1].isupper() and not re.match(r"[А-ЯЁ][а-яё\u0301]*$", disp) is None and lookup not in PROPER: disp = disp[:1].lower() + disp[1:]
        if not note: continue
        seen.add(key)
        row_id = PACK_ID_OVERRIDES.get(e["id"], e["id"])
        clip = clip_by_form.get(clip_key(disp), "")
        recorded = clip_text.get(clip, "")
        if STRESS not in disp and STRESS in recorded:
            disp = recorded[:1].upper() + recorded[1:] if disp[:1].isupper() else recorded
        rows.append([f"p-{row_id}", u, unicodedata.normalize("NFC", disp), note.rstrip("."), clip])

    for cid, text in freq:
        key = word_key(text)
        if key in seen: continue
        lookup = strip(text)
        en = fixes.get(key) or (gloss_from(dic[lookup]) if lookup in dic else None)
        if not en:
            print("NO GLOSS:", text, file=sys.stderr); continue
        seen.add(key)
        u = first_unit(key)
        row = [f"f-{cid}", u, stressed(text), en, cid]
        rows.append(row)
    extra_path = ROOT / "personal/src/vocab-extra.tsv"
    for line in extra_path.read_text(encoding="utf-8").splitlines() if extra_path.exists() else []:
        if not line.strip() or line.startswith("#"): continue
        unit, ru, en = line.split("\t")
        text = stressed(ru)
        key = word_key(text)
        if key in seen: continue
        seen.add(key)
        u = min(int(unit), first_unit(strip(text)) or int(unit))
        rows.append([f"x-{strip(text)}", u, text, en.strip(), clip_by_form.get(clip_key(text), "")])
    # Reviewed ambiguous inflections and homographs, keyed by the existing
    # progress ID. A dash means no attested usage, so retain frequency scheduling.
    by_id = {row[0]: row for row in rows}
    ranks = {f"f-{cid}": rank for rank, (cid, _) in enumerate(freq)}
    overrides = set()
    latest = {}
    for line in (ROOT / "personal/src/vocab-placement.tsv").read_text(encoding="utf-8").splitlines():
        if not line or line.startswith("#"): continue
        key, unit, evidence = line.split("\t")
        limit = unit.startswith("<=")
        if limit:
            unit = unit[2:]
        if key in overrides or not evidence or ((limit or unit != "-") and not 1 <= int(unit) <= 30):
            raise ValueError(line)
        overrides.add(key)
        if limit:
            latest[key] = int(unit)
        else:
            by_id[key][1] = None if unit == "-" else int(unit)
    leftover = [(ranks[row[0]], row) for row in rows if row[1] is None]
    leftover.sort()
    for i, (_, row) in enumerate(leftover):
        row[1] = 1 + (30 * i // len(leftover))

    # Moving a filler forward for a task or a deadline should leave every
    # other frequency slot intact, including the last one in Unit 20.
    for key, unit in latest.items():
        by_id[key][1] = min(by_id[key][1], unit)

    rows.sort(key=lambda r: (r[1], r[0].startswith("f-")))
    out = ASSETS / "vocab/words.tsv"
    out.parent.mkdir(exist_ok=True)
    with open(out, "w", encoding="utf-8", newline="\n") as f:
        f.write("# id\tunit\trussian\tenglish\tclip. Built by personal/build_vocab.py; edit sources, not this file.\n")
        for r in rows: f.write("\t".join(str(c) for c in r) + "\n")
    # Recognize-first cards (audit H2): written from a later unit only; each id must exist and sit before that unit.
    units = {r[0]: r[1] for r in rows}
    rec = ["# id\twrite from unit\tnote. Built by personal/build_vocab.py from personal/src/vocab-recognize.tsv."]
    for line in (ROOT / "personal/src/vocab-recognize.tsv").read_text(encoding="utf-8").splitlines():
        if not line.strip() or line.startswith("#"): continue
        key, unit, note = line.split("\t")
        if key not in units or not units[key] <= int(unit) <= 30 or not note.strip(): raise ValueError("vocab-recognize: " + line)
        rec.append("\t".join([key, unit, note.strip()]))
    (ASSETS / "vocab/recognize.tsv").write_text("\n".join(rec) + "\n", encoding="utf-8", newline="\n")
    c = collections.Counter(r[1] for r in rows)
    print(len(rows), "words;", sum(1 for r in rows if r[4]), "with recordings;", "per unit:", [c[u] for u in range(1, 31)])

if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "/home/user/dict")
