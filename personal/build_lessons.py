"""Builds assets/lessons/unit-NN.md from personal/src/unit-NN.md.
Authoring shorthand: an apostrophe right after a Cyrillic vowel marks stress (кни'га -> книга with U+0301)."""
import re, sys, pathlib, unicodedata
root = pathlib.Path(__file__).resolve().parent.parent
src, out = root / "personal" / "src", root / "app" / "src" / "main" / "assets" / "lessons"
out.mkdir(parents=True, exist_ok=True)
def with_story(name, text):
    """Story-first expansion (owner decision 12/12/2026): src/story/unit-NN.md adds a story after the introduction
    and say-aloud, build-it and spaced-recall pages before the self-test."""
    story = src / "story" / name
    if not story.exists():
        return text
    top, _, bottom = story.read_text(encoding="utf-8").partition("@@BOTTOM@@")
    first = text.find("\n## ")
    text = text[:first + 1] + top.strip() + "\n\n" + text[first + 1:]
    test = text.find("\n## Quick self-test")
    if test < 0:
        test = len(text)
    return text[:test + 1] + bottom.strip() + "\n\n" + text[test + 1:]

for f in sorted(src.glob("unit-*.md")):
    text = with_story(f.name, f.read_text(encoding="utf-8"))
    text = re.sub("([аеёиоуыэюяАЕЁИОУЫЭЮЯ])'", "\\1\u0301", text)
    (out / f.name).write_text(unicodedata.normalize("NFC", text), encoding="utf-8")
    print("built", f.name)
# FAST companion lessons (FSI FAST Russian 1-10, U.S. Government work). FAST 11 stays out: it is the mock test.
fast_out = root / "app" / "src" / "main" / "assets" / "fast"
fast_out.mkdir(parents=True, exist_ok=True)
for f in sorted((src / "fast").glob("fast-*.md")):
    if f.name == "fast-11.md":
        continue
    text = re.sub("([аеёиоуыэюяАЕЁИОУЫЭЮЯ])'", "\\1\u0301", f.read_text(encoding="utf-8"))
    (fast_out / f.name).write_text(unicodedata.normalize("NFC", text), encoding="utf-8")
    print("built", f.name)
rules = src / "objective-rules.tsv"
if rules.exists():
    fb = root / "app" / "src" / "main" / "assets" / "feedback"
    fb.mkdir(parents=True, exist_ok=True)
    text = re.sub("([аеёиоуыэюяАЕЁИОУЫЭЮЯ])'", "\\1\u0301", rules.read_text(encoding="utf-8"))
    (fb / "objective-rules.tsv").write_text(unicodedata.normalize("NFC", text), encoding="utf-8")
    print("built objective-rules.tsv")
codes = src / "error-codes.tsv"
if codes.exists():
    fb = root / "app" / "src" / "main" / "assets" / "feedback"
    (fb / "error-codes.tsv").write_text(codes.read_text(encoding="utf-8"), encoding="utf-8")
    print("built error-codes.tsv")
