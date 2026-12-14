#!/usr/bin/env python3
"""Round 2 (12/14/2026): second check of follow-along caption windows.

Input: a TSV of candidate windows (track, start s, end s, FAST line) found by personal/align_fast_follow.py (exact
matches with faster-whisper small). Each window, padded by 0.3 s, is transcribed again with faster-whisper medium.
A caption was restored only when the medium transcript contains the FAST line word for word with at most two extra
words. Writes the medium transcripts to the JSON path given second.
Usage: python3 -I personal/verify_fast_follow.py <candidates.tsv> <out.json>
"""
import sys,json,subprocess,numpy as np
from faster_whisper import WhisperModel
m=WhisperModel("medium",device="cpu",compute_type="int8",cpu_threads=4)
A=__import__('pathlib').Path(__file__).resolve().parent.parent.joinpath('app/src/main/assets/fast-audio').as_posix()+'/'
rows=[l.rstrip('\n').split('\t') for l in open(sys.argv[1])]
out={}
for i,(t,s,e,txt) in enumerate(rows):
    s0=max(0,float(s)-0.3); d=float(e)-float(s)+0.6
    a=np.frombuffer(subprocess.run(["ffmpeg","-v","quiet","-ss",str(s0),"-t",str(d),"-i",A+t,"-f","f32le","-ac","1","-ar","16000","-"],capture_output=True).stdout,np.float32)
    segs,_=m.transcribe(a,language="ru",beam_size=5,vad_filter=False,condition_on_previous_text=False)
    out[i]=" ".join(x.text.strip() for x in segs)
    json.dump(out,open('sys.argv[2]','w'),ensure_ascii=False)
print('done')
