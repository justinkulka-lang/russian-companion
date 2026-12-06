# T-AUDIO-2 automatic verification

Audio and candidate inventory pinned to `47a91872a971d4e5440854cea5ff60c26f3be039`. Manifest and frozen source baseline `d130b17b9738209a367e13349f56faaeaf2cb891`.

273 candidates across 172 manifest rows. 73 rows have a selected automatic pass. Final verification depends on the tutor results where required and owner sign-off under D107.

## Candidate verdicts by kind

| Group | AUTO-PASS | AUTO-FAIL | NEEDS-HUMAN | SUPERSEDED | Total |
| --- | ---: | ---: | ---: | ---: | ---: |
| Letters | 0 | 0 | 33 | 0 | 33 |
| Words | 73 | 6 | 108 | 51 | 238 |
| Phrases | 0 | 0 | 2 | 0 | 2 |
| Sentences | 0 | 0 | 0 | 0 | 0 |
| **Total** | **73** | **6** | **143** | **51** | **273** |

## Candidate verdicts by priority

| Group | AUTO-PASS | AUTO-FAIL | NEEDS-HUMAN | SUPERSEDED | Total |
| --- | ---: | ---: | ---: | ---: | ---: |
| P1 | 16 | 0 | 43 | 7 | 66 |
| P2 | 41 | 5 | 39 | 35 | 120 |
| P3 | 16 | 1 | 61 | 9 | 87 |
| **Total** | **73** | **6** | **143** | **51** | **273** |

## Thresholds and decisions

- **Transcript.** Faster Whisper 1.2.1, `large-v3` (checkpoint `edaa852ec7e145841d8ffdb056a99866b5f0a478`), ran locally in Russian at temperature 0 with beam size 5 and CPU INT8. Each original was transcribed independently without a prompt or VAD. The CSV keeps Whisper's raw text and token-count-weighted segment mean log-probability. Comparison uses NFC, lowercase, punctuation and stress-mark removal, and collapsed whitespace. Ё and е stay distinct. A nonempty, different Cyrillic transcript needs an average log-probability of **−0.35 or higher** to trigger a failure. This conservative cutoff avoids rejecting brief words on weak decodes. Digits, mixed alphabets, and empty or lower-confidence transcripts need review when the quality screen passes.
- **Stress.** Exact forms were checked against the frozen OpenRussian headword and inflection fields, frequency entries, and explicit forms in Russian sections of the frozen Wiktionary entries. The CSV identifies the source line, column or JSON entry and retains its literal form. A single stated stress pattern must match the marked course form. An attested one-vowel word qualifies under D48. HOMOGRAPH flags, multiple patterns, missing exact forms, and unmarked multivowel forms remain open. This verifies dictionary stress for the course form. The tutor checks the actual stress when the result remains open.
- **Speech and level.** SoundFile decoded original samples. Activity was measured in 10 ms RMS frames with a gate at the greater of −45 dBFS and 34 dB below the loudest frame. Activity bursts under 20 ms were discarded and gaps under 180 ms joined to tolerate short consonant closures. Both edge silences must be under 1.5 s. Word speech spans must be 0.25–4 s with one segment. Phrases use the same minimum and may run longer. Whole-clip RMS must exceed −40 dBFS to screen out clips that are too quiet to review reliably.
- **Clipping and truncation.** The decoded peak must be below 0 dBFS. Three consecutive same-polarity samples at or above 32767/32768 full scale fail the clipping screen. A file edge with an absolute boundary sample and adjacent 10 ms RMS both at or above −30 dBFS is flagged as a possible hard cut. This screens sustained edge discontinuities while tolerating quiet edits near zero.
- **Verdict precedence.** Letter rows and STRESS-OPEN rows always go to the tutor. The CSV retains any transcript or quality warning on those rows. A confirmed-stress candidate otherwise fails on a measured quality failure or a high-confidence different form. If several candidates pass for a row, the highest Whisper score wins, with Phase 1 rank breaking ties. Every other candidate on that row is marked SUPERSEDED and keeps its original automated result.

## Ten closest AUTO-PASS calls

| Row | Candidate | Course text | Raw transcript | Mean log-probability |
| --- | --- | --- | --- | ---: |
| A09-006 | src-A09-006-f1e912b8422b6482 | два |  Два. | -0.683401 |
| A30-008 | src-A30-008-64eb5378c22abc45 | США |  США | -0.662424 |
| A09-038 | src-A09-038-c757aeca276187d0 | сто |  Сто. | -0.659955 |
| A09-025 | src-A09-025-dccbfd2a484ba8cc | оди́ннадцать |  Одиннадцать | -0.657789 |
| A12-008 | src-A12-008-98b6f465e4d8e132 | до́му |  ДОМУ | -0.657149 |
| A09-031 | src-A09-031-614ebfb9f16f56fd | пятьдеся́т |  Пятьдесят. | -0.638614 |
| A16-017 | src-A16-017-bbe1f8224696c0cf | под |  под | -0.631599 |
| A09-041 | src-A09-041-48ee99b8a8cc86c5 | три |  Три. | -0.627011 |
| A09-003 | src-A09-003-68f18c19c8a8518f | во́семь |  восемь | -0.623146 |
| A09-007 | src-A09-007-2e3b1dddd22272db | два́дцать |  Двадцать. | -0.612920 |

## TUTOR SESSION

Review **143 NEEDS-HUMAN candidates** across 98 manifest rows, including 33 letter-name candidates and 78 stress-open candidates. Record the **12 P1 phrases** below. Estimated tutor time is **35–50 minutes**, allowing 10–15 seconds per candidate, 15–25 seconds per phrase, and five minutes for setup and export.

Use [the tutor listen-check sheet](listen-check/tutor.html) and export the schema-1 JSON. The wire field `verifier: "OWNER"` is retained for compatibility with the template. The tutor makes the listening decisions and the owner signs the summary separately. Return failed letter names to the S1 recording list under D106a.

| Manifest row | Phrase to record |
| --- | --- |
| A03-025 | мой стол |
| A03-026 | моя собака |
| A04-050 | Муж говорит |
| A04-051 | Поезд старый |
| A04-052 | Студент новый |
| A04-053 | Я тебя люблю |
| A05-022 | О книге |
| A05-023 | О письме |
| A05-024 | О саде |
| A05-025 | Он в театре |
| A05-026 | Он на крыше |
| A05-027 | я в Москве |
