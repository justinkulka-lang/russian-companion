#!/usr/bin/env python3
"""Year-one plan, Phase B: follow-along text for the FAST album tracks.

Input: a JSON file of Whisper segments per track ({"fast-05-01.ogg": [{"s": start, "e": end, "t": text}, ...]}), made with
faster-whisper (model small, language ru, word timestamps, VAD filter) over app/src/main/assets/fast-audio. Each segment is
matched to the closest Russian line of the same lesson in personal/src/fast/fast-NN.md (dialogue lines, drill lines and
answers). A segment is kept only when the match ratio is exact (partial matches can swap places, prices and people); runs of segments on the same line are merged.
The text shown in the app is always the FAST line, never the recogniser's words, so the timing is approximate but the
text is the lesson's own.

Writes personal/src/fast-follow.tsv. Rebuild the app asset with personal/build_listening.py.
Usage: python3 -I personal/align_fast_follow.py <whisper.json>
"""
import difflib, json, pathlib, re, sys, unicodedata

ROOT = pathlib.Path(__file__).resolve().parent.parent
MIN_RATIO = 1.0

def norm(s):
    s = unicodedata.normalize("NFD", s.replace("'", "")).lower()
    s = "".join(c for c in s if not unicodedata.combining(c) or c == "̈")
    s = unicodedata.normalize("NFC", s).replace("ё", "е")
    return re.sub(r"[^а-я ]+", " ", s).split()

def candidates(fast):
    out = []
    for line in (ROOT / f"personal/src/fast/fast-{fast:02d}.md").read_text(encoding="utf-8").splitlines():
        if "||" in line:
            body = line[2:] if line.startswith("> ") else line[3:] if line[:3] in ("!! ", "?? ") else line
            if "||" not in body: continue
            for side in body.split("||"):
                side = side.strip()
                words = norm(side)
                if len(words) >= 2: out.append((side, words))
    return out

def main():
    asr = json.load(open(sys.argv[1], encoding="utf-8"))
    rows = []
    for track in sorted(asr):
        m = re.match(r"fast-(\d\d)-", track)
        fast = int(m.group(1))
        if fast == 11 or fast > 10: continue  # FAST 11 is held for the mock test and never used
        cands = candidates(fast)
        found = []
        for seg in asr[track]:
            # Whisper often runs two or three lines into one segment, so match windows of its words, best first.
            words = [(w[0], w[1], norm(w[2])) for w in seg.get("w", [])]
            words = [(a, b, x[0]) for a, b, x in words if x]
            free = [True] * len(words)
            while True:
                best = None
                for text, target in cands:
                    n = len(target)
                    for size in (n,):
                        for i in range(0, len(words) - size + 1):
                            if not all(free[i:i + size]): continue
                            r = difflib.SequenceMatcher(None, [x[2] for x in words[i:i + size]], target).ratio()
                            if best is None or r > best[0]: best = (r, i, size, text)
                if best is None or best[0] < MIN_RATIO: break
                r, i, size, text = best
                for k in range(i, i + size): free[k] = False
                found.append([track, words[i][0], words[i + size - 1][1], text])
        found.sort(key=lambda row: row[1])
        last = None
        for row in found:
            if last and last[3] == row[3] and row[1] - last[2] < 1.5:
                last[2] = row[2]
            else:
                last = row
                rows.append(last)
    out = ["# FAST follow-along timing (approximate), from personal/align_fast_follow.py. track\tstart s\tend s\tFAST line (apostrophe stress)"]
    out += [f"{t}\t{s:.2f}\t{e:.2f}\t{x}" for t, s, e, x in rows]
    (ROOT / "personal/src/fast-follow.tsv").write_text("\n".join(out) + "\n", encoding="utf-8")
    print(len(rows), "timed lines over", len({r[0] for r in rows}), "tracks")

if __name__ == "__main__":
    main()
