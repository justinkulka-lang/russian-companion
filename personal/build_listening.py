#!/usr/bin/env python3
"""Gap analysis 12/13/2026: FAST listening practice, timed speaking turns (personal/src/speaking.tsv) and reading and
writing tasks (personal/src/reading.tsv).

Source: personal/src/listening.tsv. Each row names a dialogue section of personal/src/fast/fast-NN.md and the place in a
FAST album track where it is first read at normal speed (timed with Whisper and checked line by line against the section).
Writes app/src/main/assets/fast-listen/clips.tsv (the transcript comes from the FAST section, with stress) and cuts one
Ogg clip per row from app/src/main/assets/fast-audio with ffmpeg. FAST 11 is never used.

Usage: python3 -I personal/build_listening.py
"""
import os, pathlib, re, subprocess, unicodedata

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

# Binder self-audit 12/15/2026: the binder lesson (= unit) that first uses each album track ("FAST pages for the binder"
# rev 16.3, kept by Study Guide rev 17). A clip is offered on a unit's page from that lesson on. Mirrors FastLessons.binderLesson.
TRACK_LESSONS = {1: [(1, 6, 1), (7, 11, 2)], 2: [(1, 3, 3)], 3: [(1, 5, 4)], 4: [(1, 2, 5), (3, 4, 6)], 5: [(1, 5, 7)],
                 6: [(1, 2, 8), (3, 3, 12)], 7: [(1, 7, 9), (8, 11, 10), (12, 12, 11)], 8: [(1, 3, 13), (4, 5, 14), (6, 7, 17)],
                 9: [(1, 7, 20)], 10: [(1, 3, 16), (4, 6, 18), (7, 9, 19)]}

# Codex audit H3/H4 (12/16/2026): where an album track spans two binder lessons, the clip goes with the lesson whose
# printed pages hold its dialogue. 21 stands for test prep (after Lesson 20).
# Codex audit, Sequence sheet: clips heard before the unit that teaches their gap word's ending. The app gives the ending.
SUPPLY_ENDING = {"f04-a", "f04-b", "f04-c", "f04-d", "f05-a", "f06-a", "f06-b", "f06-c", "f06-d", "f07-a", "f07-b", "f07-c",
                 "f07-d", "f07-e", "f07-f", "f07-g", "f07-h", "f08-a", "f08-b", "f08-c", "f10-a"}
CLIP_LESSONS = {"f07-e": 10, "f07-f": 10, "f07-g": 10, "f07-h": 11, "f08-c": 14, "f09-e": 21, "f09-f": 21}

def binder_lesson(fast, track):
    n = int(track.rsplit("-", 1)[1].split(".")[0])
    return next(lesson for lo, hi, lesson in TRACK_LESSONS[fast] if lo <= n <= hi)

def main():
    OUT.mkdir(exist_ok=True)
    rows = []
    ids = set()
    tracks = {(int(c[0]), c[2]) for line in (ASSETS / "fast-audio/tracks.tsv").read_text(encoding="utf-8").splitlines()
              if line and not line.startswith("#") for c in [line.split("\t")]}
    for line in (ROOT / "personal/src/listening.tsv").read_text(encoding="utf-8").splitlines():
        if not line.strip() or line.startswith("#"): continue
        cid, fast, title, track, start, end, question, answer, wrong, gap, held = line.split("\t")
        fast = int(fast)
        if fast == 11: raise SystemExit("FAST 11 is held for the mock test")
        if not 1 <= fast <= 10 or (fast, track) not in tracks or not track.startswith(f"fast-{fast:02d}-"):
            raise SystemExit(f"{cid}: unexpected FAST track {track}")
        if not re.fullmatch(f"f{fast:02d}-[a-z]+", cid) or cid in ids or held not in ("0", "1"):
            raise SystemExit(f"Invalid or repeated clip: {cid}")
        ids.add(cid)
        lines = section(fast, title)
        gap = stressed(gap)
        if not any(gap in re.findall(r"[А-Яа-яЁё́-]+", ru) for ru, _ in lines): raise SystemExit(f"{cid}: gap word {gap} is not in the transcript")
        clip = f"{cid}.ogg"
        # RC_SKIP_AUDIO=1 (the generated-files check on GitHub) rebuilds the text outputs only; ffmpeg versions differ byte for byte.
        if not os.environ.get("RC_SKIP_AUDIO"): subprocess.run(["ffmpeg", "-v", "error", "-y", "-ss", start, "-to", end, "-i", str(ASSETS / "fast-audio" / track),
                        "-map_metadata", "-1", "-fflags", "+bitexact", "-flags:a", "+bitexact", "-ac", "1", "-c:a", "libvorbis", "-q:a", "3", str(OUT / clip)], check=True)
        transcript = " | ".join(ru for ru, _ in lines)
        english = " | ".join(en for _, en in lines)
        rows.append([cid, str(fast), clip, question, answer, wrong, gap, transcript, english, held, str(CLIP_LESSONS.get(cid) or binder_lesson(fast, track)),
                     "1" if cid in SUPPLY_ENDING else "0"])
    with open(OUT / "clips.tsv", "w", encoding="utf-8", newline="\n") as f:
        f.write("# id\tfast\tclip\tquestion\tanswer\twrong (|)\tgap\ttranscript (|)\tenglish (|)\theld\tbinder lesson\tending given. Built by personal/build_listening.py; edit sources, not this file.\n")
        for r in rows: f.write("\t".join(r) + "\n")
    if SUPPLY_ENDING - ids: raise SystemExit(f"SUPPLY_ENDING names unknown clips: {sorted(SUPPLY_ENDING - ids)}")
    extras = {p.name for p in OUT.iterdir()} - {"clips.tsv"} - {cid + ".ogg" for cid in ids}
    if extras: raise SystemExit(f"Unlisted files in {OUT}: {sorted(extras)}")
    print(len(rows), "clips")
    # Track parts (audit H4): copied to assets/fast-audio/slices.tsv after checking each track and time.
    lengths = {(int(c[0]), c[1]): int(c[3]) for line in (ASSETS / "fast-audio/tracks.tsv").read_text(encoding="utf-8").splitlines()
               if line and not line.startswith("#") for c in [line.split("\t")]}
    sl = ["# fast\ttrack\tunit\tstart s\tend s (- = end)\tlabel. Built by personal/build_listening.py from personal/src/fast-slices.tsv."]
    for line in (ROOT / "personal/src/fast-slices.tsv").read_text(encoding="utf-8").splitlines():
        if not line.strip() or line.startswith("#"): continue
        fast, track, unit, start, end, label = line.split("\t")
        length = lengths.get((int(fast), track))
        stop = length if end == "-" else int(end)
        if length is None or not 1 <= int(unit) <= 21 or not 0 <= int(start) < stop <= length or not label.strip():
            raise SystemExit("fast-slices: " + line)
        sl.append("\t".join([fast, track, unit, start, end, label.strip()]))
    (ASSETS / "fast-audio/slices.tsv").write_text("\n".join(sl) + "\n", encoding="utf-8", newline="\n")
    print(len(sl) - 1, "track parts")
    # Speaking turns: copied with stress marks into assets/speaking/turns.tsv.
    speak = ASSETS / "speaking"
    speak.mkdir(exist_ok=True)
    out = ["# id\tunit\tsituation\ttask 1\tmodel 1\ttask 2\tmodel 2\ttask 3\tmodel 3\ttutor follow-ups (Russian=English, |)\tset phrases (Russian=English, |)\tsimpler turn-1 answer. Built by personal/build_listening.py from personal/src/speaking.tsv."]
    for line in (ROOT / "personal/src/speaking.tsv").read_text(encoding="utf-8").splitlines():
        if not line.strip() or line.startswith("#"): continue
        c = line.split("\t")
        if len(c) != 12: raise SystemExit("speaking.tsv row needs 12 cells: " + line)
        sets = []
        for q in filter(None, c[10].split("|")):
            ru, sep, en = q.partition("=")
            if not sep or not ru.strip() or not en.strip(): raise SystemExit("set phrase needs Russian=English: " + q)
            sets.append(stressed(ru.strip()) + "=" + en.strip())
        c[10] = "|".join(sets)
        c[11] = stressed(c[11].strip()) if c[11].strip() else ""
        if bool(c[10]) != bool(c[11]): raise SystemExit("set phrases and a simpler answer go together: " + line)
        follow = []
        for q in c[9].split("|"):
            ru, sep, en = q.partition("=")
            stretch = ru.strip().startswith("+")
            ru = ru.strip().removeprefix("+").strip()
            if not sep or not ru or not en.strip(): raise SystemExit("follow-up needs Russian=English: " + q)
            follow.append(("+" if stretch else "") + stressed(ru) + "=" + en.strip())
        c[9] = "|".join(follow)
        out.append("\t".join(stressed(x) if i in (4, 6, 8) else x for i, x in enumerate(c)))
    (speak / "turns.tsv").write_text("\n".join(out) + "\n", encoding="utf-8")
    print(len(out) - 1, "speaking turns")
    # Reading and writing tasks: copied with stress marks into assets/reading/tasks.tsv.
    read = ASSETS / "reading"
    read.mkdir(exist_ok=True)
    out = ["# id\tunit\ttitle\ttext (|)\tenglish (|)\tquestions (question~answer~wrong~wrong, |)\twriting task\tmodel\tself-check (|). "
           "Built by personal/build_listening.py from personal/src/reading.tsv."]
    units = set()
    for line in (ROOT / "personal/src/reading.tsv").read_text(encoding="utf-8").splitlines():
        if not line.strip() or line.startswith("#"): continue
        c = line.split("\t")
        if len(c) != 9: raise SystemExit("reading.tsv row needs 9 cells: " + line)
        if len(c[3].split("|")) != len(c[4].split("|")): raise SystemExit(c[0] + ": Russian and English line counts differ")
        for q in c[5].split("|"):
            if len(q.split("~")) != 4: raise SystemExit(c[0] + ": a question needs question~answer~wrong~wrong: " + q)
        units.add(int(c[1]))
        out.append(stressed(line))
    if units != set(range(1, 21)): raise SystemExit("reading.tsv must cover Units 1-20 once each")
    (read / "tasks.tsv").write_text("\n".join(out) + "\n", encoding="utf-8")
    print(len(out) - 1, "reading tasks")
    # Follow-along text for the FAST album tracks: personal/src/fast-follow.tsv (timed by personal/align_fast_follow.py)
    # with each line's English from the lesson file.
    cyr = re.compile("[А-Яа-яЁё]")
    english = {}
    for fast in range(1, 11):
        for line in (ROOT / f"personal/src/fast/fast-{fast:02d}.md").read_text(encoding="utf-8").splitlines():
            body = line[2:] if line.startswith("> ") else line[3:] if line[:3] in ("!! ", "?? ") else line
            if body is None or "||" not in body: continue
            left, right = (x.strip() for x in body.split("||", 1))
            # Audit H8: a drill's "?? Russian || cue" answer side is a task cue, not a translation, so it is never used.
            drill = line.startswith("?? ")
            if not drill or cyr.search(left) is None: english.setdefault((fast, right), left if not cyr.search(left) else "")
            if not drill: english.setdefault((fast, left), right if not cyr.search(right) else "")
            else:
                english.setdefault((fast, left), "")
                if cyr.search(right): english.setdefault((fast, right), "")
    # Drill cues that name a situation ("You're traveling alone.") get a real translation here.
    fixes = {}
    for line in (ROOT / "personal/src/fast-follow-english.tsv").read_text(encoding="utf-8").splitlines():
        if not line.strip() or line.startswith("#"): continue
        fast, ru, en = line.split("\t")
        fixes[(int(fast), ru)] = en
    tracks = {l.split("\t")[2] for l in (ASSETS / "fast-audio/tracks.tsv").read_text(encoding="utf-8").splitlines() if l and not l.startswith("#")}
    out = ["# track\tstart ms\tend ms\tRussian\tEnglish. Approximate timing. Built by personal/build_listening.py from personal/src/fast-follow.tsv."]
    for line in (ROOT / "personal/src/fast-follow.tsv").read_text(encoding="utf-8").splitlines():
        if not line.strip() or line.startswith("#"): continue
        track, start, end, text = line.split("\t")
        fast = int(track[5:7])
        if fast == 11 or fast > 10: raise SystemExit("fast-follow.tsv: FAST 11 must stay out of the app")
        if track not in tracks: raise SystemExit(f"fast-follow.tsv: unknown track {track}")
        if (fast, text) not in english: raise SystemExit(f"fast-follow.tsv: {track}: line not in fast-{fast:02d}.md: {text}")
        a, b = round(float(start) * 1000), round(float(end) * 1000)
        if b <= a: raise SystemExit(f"fast-follow.tsv: {track}: end before start at {start}")
        out.append("\t".join([track, str(a), str(b), stressed(text), fixes.get((fast, text), english[(fast, text)])]))
    (ASSETS / "fast-audio/follow.tsv").write_text("\n".join(out) + "\n", encoding="utf-8")
    print(len(out) - 1, "follow-along lines")

if __name__ == "__main__":
    main()
