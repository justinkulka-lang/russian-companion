#!/usr/bin/env python3
"""Gap analysis 12/13/2026, steps 3 and 4: FAST listening practice and timed speaking turns (personal/src/speaking.tsv).

Source: personal/src/listening.tsv. Each row names a dialogue section of personal/src/fast/fast-NN.md and the place in a
FAST album track where it is first read at normal speed (timed with Whisper and checked line by line against the section).
Writes app/src/main/assets/fast-listen/clips.tsv (the transcript comes from the FAST section, with stress) and cuts one
Ogg clip per row from app/src/main/assets/fast-audio with ffmpeg. FAST 11 is never used.

Usage: python3 -I personal/build_listening.py
"""
import pathlib, re, subprocess, unicodedata

ROOT = pathlib.Path(__file__).resolve().parent.parent
ASSETS = ROOT / "app/src/main/assets"
OUT = ASSETS / "fast-listen"

def stressed(s):
    return unicodedata.normalize("NFC", re.sub(r"([аеёиоуыэюяАЕЁИОУЫЭЮЯ])'", lambda m: m.group(1) + "́", s))

def section(fast, title):
    lines, inside = [], False
    for line in (ROOT / f"personal/src/fast/fast-{fast:02d}.md").read_text(encoding="utf-8").splitlines():
        if line.startswith("## "):
            inside = line[3:].strip() == title
        elif inside and line.startswith("> "):
            ru, en = line[2:].split("||")
            lines.append((stressed(ru.strip()), en.strip()))
    if not lines: raise SystemExit(f"FAST {fast}: no dialogue lines under '{title}'")
    return lines

def main():
    OUT.mkdir(exist_ok=True)
    rows = []
    for line in (ROOT / "personal/src/listening.tsv").read_text(encoding="utf-8").splitlines():
        if not line.strip() or line.startswith("#"): continue
        cid, fast, title, track, start, end, question, answer, wrong, gap, held = line.split("\t")
        fast = int(fast)
        if fast == 11: raise SystemExit("FAST 11 is held for the mock test")
        lines = section(fast, title)
        gap = stressed(gap)
        if not any(gap in ru for ru, _ in lines): raise SystemExit(f"{cid}: gap word {gap} is not in the transcript")
        clip = f"{cid}.ogg"
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-ss", start, "-to", end, "-i", str(ASSETS / "fast-audio" / track),
                        "-map_metadata", "-1", "-ac", "1", "-c:a", "libvorbis", "-q:a", "3", str(OUT / clip)], check=True)
        transcript = " | ".join(ru for ru, _ in lines)
        english = " | ".join(en for _, en in lines)
        rows.append([cid, str(fast), clip, question, answer, wrong, gap, transcript, english, held])
    with open(OUT / "clips.tsv", "w", encoding="utf-8", newline="\n") as f:
        f.write("# id\tfast\tclip\tquestion\tanswer\twrong (|)\tgap\ttranscript (|)\tenglish (|)\theld. Built by personal/build_listening.py; edit sources, not this file.\n")
        for r in rows: f.write("\t".join(r) + "\n")
    print(len(rows), "clips")
    # Speaking turns: copied with stress marks into assets/speaking/turns.tsv.
    speak = ASSETS / "speaking"
    speak.mkdir(exist_ok=True)
    out = ["# id\tunit\tsituation\ttask 1\tmodel 1\ttask 2\tmodel 2\ttask 3\tmodel 3. Built by personal/build_listening.py from personal/src/speaking.tsv."]
    for line in (ROOT / "personal/src/speaking.tsv").read_text(encoding="utf-8").splitlines():
        if not line.strip() or line.startswith("#"): continue
        c = line.split("\t")
        if len(c) != 9: raise SystemExit("speaking.tsv row needs 9 cells: " + line)
        out.append("\t".join(stressed(x) if i in (4, 6, 8) else x for i, x in enumerate(c)))
    (speak / "turns.tsv").write_text("\n".join(out) + "\n", encoding="utf-8")
    print(len(out) - 1, "speaking turns")

if __name__ == "__main__":
    main()
