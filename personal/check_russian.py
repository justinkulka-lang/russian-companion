"""Personal edition accuracy check (owner decision 12/11/2026).

Every Cyrillic word in the authored lesson notes must be a known OpenRussian word form
(nouns, verbs, adjectives, other words with all their forms). Where the notes mark stress
(U+0301 after the vowel), the stressed vowel must match a dictionary stress for that form.

Usage: python3 -I personal/check_russian.py <dictionary dir> <files...>
Dictionary: https://github.com/Badestrand/russian-dictionary (OpenRussian data, CC BY-SA 4.0).
"""
import csv, re, sys, unicodedata, os
csv.field_size_limit(10**9)
ACUTE = "́"
VOWELS = "аеёиоуыэюяАЕЁИОУЫЭЮЯ"

def norm(s):
    return unicodedata.normalize("NFC", s.replace("'", "").replace(ACUTE, "")).lower()

def stress_positions(accented):
    """Index (in the bare word) of each vowel followed by ' (dictionary) or U+0301 (notes)."""
    out, bare = set(), ""
    for ch in unicodedata.normalize("NFD", accented):
        if ch in ("'", ACUTE):
            if bare: out.add(len(bare) - 1)
        elif unicodedata.combining(ch) and ch != "̈":
            continue
        else:
            bare += ch
    return out

forms, stresses = set(), {}
def add(acc):
    for variant in re.split(r"[,;/ ]+", acc or ""):
        variant = variant.strip("()[]-")
        if not variant or not re.search("[а-яё]", variant, re.I): continue
        k = norm(variant)
        forms.add(k); forms.add(k.replace("ё", "е"))
        pos = stress_positions(unicodedata.normalize("NFC", variant.lower()))
        if "ё" in k: pos.add(k.index("ё"))
        if pos: stresses.setdefault(k, set()).add(frozenset(pos))

d = sys.argv[1]
for name in ("nouns", "verbs", "adjectives", "others"):
    with open(os.path.join(d, name + ".csv"), encoding="utf-8") as f:
        for row in csv.DictReader(f, delimiter="\t"):
            for key, val in row.items():
                if key and (key in ("bare", "accented") or key.startswith(("sg_", "pl_", "presfut_", "past_", "imperative_", "comparative", "superlative", "short_", "decl_"))):
                    add(val)

# Personal-pronoun case forms the OpenRussian word lists do not carry as separate rows.
PRONOUN_FORMS = set("""меня мне мной мною тебя тебе тобой тобою его него ему нему им ним нём ней неё нее её ее ей ею нею
нас нам нами вас вам вами их них ими ними себя себе собой собою""".split())
KNOWN = set()
_kw = os.path.join(os.path.dirname(os.path.abspath(__file__)), "known_words.txt")
for _line in open(_kw, encoding="utf-8"):
    if not _line.startswith("#"):
        KNOWN.update(w.lower() for w in _line.split())
# Validate hyphenated по- adverbs against the full dictionary entry and stress.
# Unlisted combinations still get the usual component checks.
word = "[А-Яа-яЁё" + ACUTE + "]+"
def tokens(line):
    for compound in re.finditer(word + "(?:-" + word + ")*", line):
        if norm(compound[0]).startswith("по-") and norm(compound[0]) in forms:
            yield compound
        else:
            yield from component.finditer(line, compound.start(), compound.end())

component = re.compile(word)
bad = 0
for path in sys.argv[2:]:
    text = open(path, encoding="utf-8").read()
    for lineno, line in enumerate(text.splitlines(), 1):
        line = unicodedata.normalize("NFC", line)
        for m in tokens(line):
            tok = m.group(0)
            k = norm(tok)
            if len(k) == 1:  # single letters (letter names, one-letter words)
                continue
            if m.start() > 0 and line[m.start() - 1] == "-" and len(k) <= 4:  # an ending such as -ия or -ешь
                continue
            if k in PRONOUN_FORMS or k in KNOWN:
                continue
            if k not in forms:
                print(f"{path}:{lineno}: UNKNOWN {tok}"); bad += 1; continue
            if ACUTE in tok:
                mine = stress_positions(tok.lower())
                ok = any(mine <= set(p) for p in stresses.get(k, [])) or k not in stresses
                if not ok:
                    print(f"{path}:{lineno}: STRESS {tok} (dictionary: {sorted(sorted(p) for p in stresses.get(k, []))})"); bad += 1
print(f"{bad} problems")
sys.exit(1 if bad else 0)
