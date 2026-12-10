# Year-One Audio Plan

This is the single source for audio in the year-one app. It records what needs audio, where each piece of audio comes from, how it is verified, and how the list stays current. The data behind it is audio-manifest.csv. The tutor's copy is TUTOR_READING_LIST.md.

Governing rules: Amendment 2, A2-17 to A2-20 (verified audio match, listen-check sheets, audio in the app, foundation audio). MA2-092 to MA2-111 (rights).

The tables below are regenerated from the manifest for T-AUDIO-2 phase 2 (2026-12-06). The archived planning snapshot from 2026-11-11 used curriculum commit `877f4145` and listed 807 entries.

## 1. Where things stand

- The app plays verified model recordings and supports slow playback, local recording, replay and comparison. 21 units have a dictation tied to a verified clip and an exact frozen key.
- The APK bundles 1,073 licensed clips (1,000 Shtooka plus 73 D107 AUTO-PASS). The owner's 2026-11-23 listen-check confirmed 34 matches; D110a signed off 73 AUTO-PASS clips. The registry has 406 targets tied to 96 verified clips. 11 verified clips have no eligible target. Block exports, the global owner results, and `audit/listen-check/d107-auto-pass-evidence.json` remain in `audit/listen-check/`.
- D48 allows a stress mark to differ only for a word with exactly one vowel letter. Other words must match the stress exactly. Matching permits initial-letter case differences and trims only outside whitespace. Yo and ye remain distinct.
- Letter-name recordings and the 12 P1 phrases are OWNER_ACCEPTED deferrals for S1.1 under D110b. T-AUDIO-2 phase 2 shipped the 73 AUTO-PASS clips.
- The source audio is recorded by a native speaker.

## 2. What needs audio

The current manifest has 892 rows. It includes the 33 letters and the learner-visible words, phrases and sentences eligible for recording.

| Status | Rows |
|---|---:|
| NEEDS_RECORDING | 785 |
| EXISTING_CLIP_CANDIDATE | 0 |
| VERIFIED | 11 |
| BOUND | 96 |
| PLANNED_T14 | 0 |

| Kind | Rows |
|---|---:|
| Letters | 33 |
| Words | 536 |
| Phrases | 200 |
| Sentences and questions | 123 |

| Priority | Units | Rows |
|---|---|---:|
| P1 | 1–5 | 157 |
| P2 | 6–15 | 359 |
| P3 | 16–30 | 376 |

Primary unit and reuse across units are recorded in the manifest.

## 3. What was left out, and why

- Single letters and letter-name words (бэ, вэ, эль, мягкий знак, and so on): covered by the 33 letter rows.
- Lists of letters (А а, О о, У у…): covered by the letter rows.
- Grammar endings and abbreviations (-ть, -ами, -ович, кв., ул., сущ.): not spoken on their own.
- Wrong answer options in items: some show deliberately wrong forms. Only the cue and the reviewed answer are listed.
- Rejected stress examples do not receive recordings.

## 4. Flags in the manifest

- "course text has no stress mark" (341 rows): the course shows the word without a stress mark. The tutor says it with normal stress. The listen-check confirms it.
- "short: check it is a word, not an ending" (55 rows): short strings the script could not confirm are whole words. Check before recording. Most are real words such as нет, она́ or без.
- "HOMOGRAPH" marks words with more than one form in the course that differ in stress. Each displayed stress needs its own verified match.
- "existing word clip covers the sound only" (7 letter rows): a Shtooka word clip exists for that letter's sound, but not its name. Record the letter row anyway.

## 5. Recording plan

Who: one native Russian speaker, booked through italki as a paid session. Use the same speaker for the whole course, so the voice stays consistent.

When, in two sessions tied to content work:
1. **Session 1, after T14 (Units 1–5 content complete).** About 150–200 lines with T14's new items. Roughly 15–20 minutes of reading. Do this first, because Units 1–2 are the alphabet and sound lessons.
2. **Session 2, after T19 (Units 6–30 content complete).** About 650–750 lines. Roughly 60–75 minutes of reading, which may need two bookings.

These timings are estimates. They assume about 3 seconds per word and 6 per sentence, plus retakes.

Re-run the manifest script before each session. The content blocks will add new items, so the reading list grows.

How:
- Send the tutor TUTOR_READING_LIST.md for the units in that session.
- Quiet room. Phone or computer recorder. Save as WAV or M4A, mono.
- Read each line once, with a two-second pause between lines. Do not read the ID numbers aloud. Say each letter's name, then its sound.
- One file per unit, named by unit, such as unit-03.wav.
- Ask the tutor to mark any line that looks wrong to them: a misspelling, a wrong stress mark or an odd phrase. That gives the course a partial native-speaker check at no extra cost.

Recording also covers the 34 owner-verified Shtooka clips. It keeps one voice throughout. The Shtooka clips stay as a backup.

## 6. Permission

Before using the recordings, get a written permission from the tutor, by email or italki message. Suggested text:

"I recorded these Russian words and sentences for Justin Kulka's personal Russian-learning app. I give Justin Kulka a permanent, non-exclusive right to use, edit and include these recordings in that app and its future versions, without further payment."

Save the message. It becomes the rights record for a new source, "commissioned tutor recordings," added to the source inventory before any recording is bound (MA2-092 to MA2-111). This is practical wording, not legal advice.

## 7. From recording to app

1. Codex splits each unit file into one clip per line, using the pauses, and names each clip by its manifest ID.
2. Codex builds that unit's listen-check sheet (T13 format): each clip beside its text, with Match / No match / Unsure.
3. The owner completes the sheet. Each clip marked Match is recorded as OWNER_LISTEN_VERIFIED, with its SHA-256 and text (A2-17).
4. Codex binds only Match clips to their items and letters, and adds dictation items where the unit allows (A2-20, A2-23).
5. No Match or Unsure clips go back on the next session's re-record list.

## 8. Keeping this list current

- The manifest is generated by catalog/build_audio_manifest.py from the pack. Re-run it after every content change. Commit the updated CSV with that change.
- New rows keep their unit-based IDs. IDs of existing rows do not change unless their text changes.
- A row's status moves NEEDS_RECORDING → RECORDED → VERIFIED → BOUND. Record each move in the CSV, with the clip ID and SHA-256.
- No other document tracks audio needs. Anything about audio that is not in this plan or its CSV is not tracked.

## 9. Open items

- Handwriting: covered by a separate owner variance under CC002. A tutor's cursive samples, collected in the same session with the same permission, could close it later.
- AI-generated audio: not adopted. Revisit only by owner amendment, with a native-speaker check of every clip.
