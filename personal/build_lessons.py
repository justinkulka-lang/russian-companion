"""Builds assets/lessons/unit-NN.md from personal/src/unit-NN.md.
Authoring shorthand: an apostrophe right after a Cyrillic vowel marks stress (кни'га -> книга with U+0301)."""
import re, sys, pathlib, unicodedata
root = pathlib.Path(__file__).resolve().parent.parent
src, out = root / "personal" / "src", root / "app" / "src" / "main" / "assets" / "lessons"
out.mkdir(parents=True, exist_ok=True)
for f in sorted(src.glob("unit-*.md")):
    text = re.sub("([аеёиоуыэюяАЕЁИОУЫЭЮЯ])'", "\\1\u0301", f.read_text(encoding="utf-8"))
    (out / f.name).write_text(unicodedata.normalize("NFC", text), encoding="utf-8")
    print("built", f.name)
