# No. Do not install the d0354758e APK for study

**Russian Companion · PR #86 · Phases A and B · 12/14/2026**

The main risks are teaching incorrect answers, overstating recall and misreporting a timed exam. I found no bundled reserved lesson, unexpected network permission or app path uploading voice. Use a corrected GitHub Actions phone build after verification. No corrected APK was produced in this audit. The S26 Ultra microphone, real speaker and headset behavior, TalkBack and a restored Android process still require hardware verification.

I reviewed the nine commits from a3dbe7893136708f4eb57b5467ed1612d0754711 through **d0354758e6a4cb8850ae30b6bf415ca8bf67df1d**. Git and the PR report 78 changed files, including 33 binary cuts. The correction branch starts at that head. Code and generated assets are in a2f84679e. See [fix PR #87](https://github.com/justinkulka-lang/russian-companion/pull/87) for the final full-suite result. References below use the **audited** line numbers unless marked revised. Kotlin UI files are in app/src/main/java/dev/russiancompanion/v2/ui, audio files in data/audio under the same application package. TSV source files and FAST markdown are in personal/src. The word list is app/src/main/assets/vocab/words.tsv. The linked appendices are UTF-8 and tab-separated.

### What changed while the audit ran

The [4c91dda9 verification](https://github.com/justinkulka-lang/russian-companion/actions/runs/49175143030) completed 1,671 tests with four real failures and one skip. The same four also failed on the initial correction branch. New cards had pushed the session and Alphabet Lab off the first screen, including the large-text navigation path. A parameter comment in V2LessonNotes.kt:361 was parsed as a regular expression by V2LearnerFieldsTest.kt:184. The failures were unrelated to Maven.

The final three upstream commits changed six files. They removed that comment, moved Alphabet Lab up, moved the nonfocus skills and test plan below Today’s session, updated the allowlist and candidate, and added both test classes to targeted checks. See V2Screens.kt:353–388,882–902 and V2StudyPlan.kt:113–123. The existing visibility and field assertions remain intact. [Full verification on d0354758e](https://github.com/justinkulka-lang/russian-companion/actions/runs/49212708305) passed. All content, scripts, audio and the pinned pack were byte-identical across the two audited heads. The ten High issues remained. PR #87 is based on the newer head and preserves these upstream fixes.

## How to read the evidence

The report covers the full diff, all 30 units, all ten permitted FAST lessons and all 33 navigation destinations. I reviewed all 33 clips, 90 speaking turns, 90 follow-ups and 60 reading questions. For evidence by line see the [language corrections](language.md), [1,523 vocabulary cards](vocabulary.tsv), [296 source additions](extras.tsv), [external coverage gaps](coverage-gaps.tsv), [33 clip decodes](listening.tsv) and [927 caption checks](follow.tsv). Hardware-only paths are marked explicitly.

## Findings

### Blocker

None identified. I checked the app asset tree, the downloaded APK, the track index, each clip and each caption track. Lessons 1 through 10 supply the albums. A track numbered 11 in an allowed album is a track number. There is no reserved lesson in the app. The explicit lesson rejection is at personal/build_listening.py:37–41. I also closed the mislabeled-track loophole described below.

### High

| ID and location | Fault and evidence | Correction on the branch |
|---|---|---|
| H1 · V2WordTrainer.kt:126–132, 214–217, 284–287 | A legacy value such as 4:9 counted as recalled. The base trainer allowed recognition-only advances for ambiguous English senses, including two ways to say “I love you”. A one-letter cue could reveal a complete answer. Eight equal-gloss pairs shared both cue and length. | Keep every old ID, box and due day. Require explicit :r after correct spelling to count as known. Hide single-letter cues, compare against the whole bank and distinguish the eight prompts. This conservatively understates some genuine old recall until the next correct spelling. |
| H2 · V2WordTrainer.kt:158–161, 302–332, 473–505 and V2Screens.kt:276–286 | Leaving during introductions could either avoid the charge or spend it before any progress existed. The same new word could cost another slot. Returning across a time zone replaced the only counter. A tapped later word could disappear from due work. Today counted fresh stock even after the daily allowance was spent. | Record a first encounter once as box 0 due today, retain counters by local date, refresh on resume and midnight, include started words in cumulative review and cap Today by remaining slots and the 30-word sitting. Tests cover stepping back across dates and interrupted introductions. |
| H3 · personal/build_vocab.py:95–125, 154–171 | A whole unit was treated as a bag of words. Twenty-eight expressions moved early, including all six future forms of “speak”. Pack inflections were skipped. Dots and homographs changed meaning, e.g. зелёный at U26 instead of U9, Све́та as “light”, and сто́ит as “stands”. | Match contiguous phrases within a single example, option or line. Analyze the pack too. Normalize lookups, review ambiguous contexts by original ID, and distribute unsourced frequency entries evenly. See [every row](vocabulary.tsv) and the exceptions below. |
| H4 · fast/fast-03.md:90,92,96,98 and fast-follow.tsv:15–29 | Both speakers answering the introductions had the wrong names and gender endings. Two independent 40-second Russian decodes identify Joan and Steve. The old short captions omitted their names and even inserted Её зовут. | Use Джоа́н Марти́нес and ра́да, Стив Пе́терсон and рад. Replace 15 fragments with eight turns. Keep the presenters Vladimir and Anna. The spelling Марти́нес is a transliteration choice. A devoiced final consonant alone cannot establish spelling. |
| H5 · personal/align_fast_follow.py:10–12, 42–64 and fast-follow.tsv:2,55,94–115,296,370,393,403,495,667,720,925 | A 0.72 word similarity could preserve the frame while changing the answer. Moscow came out as Baku, “not married” changed gender, oranges became apples, and 400,000 became 70,000. The repeat button reinforced the wrong text. | Require exact normalized matches in future alignment. Recheck every window independently, retain 657, realign 22 old windows into 15 and omit 248 unsupported windows. **672 captions on all 48 previously covered tracks** remain. Omissions include conservative exclusions for clipped phrases and uncertain recognition. [Every decision](follow.tsv) is available for further human alignment. |
| H6 · V2Listening.kt:74–81, 119–122, 162–208, 239–255 and listening.tsv:18,27 | Incrementing plays on a tap unlocked answers on failure. Replays and later attempts could earn first-listen credit. Five gaps exposed a second copy of the answer. Two clips ended before the final reply. | Require one successful normal playback before answering, preserve the first pick separately from the latest result, mask every whole-token occurrence and allow slow replay at the gap. Extend f07-e and f09-b through the last reply. Also pad three tight edges. Independent decodes confirm both restored replies. |
| H7 · V2MockExam.kt:193–238, 259–270, 299–307, 380–406 | A restored seed can precede the asynchronously loaded words. The timer captured a null paper, broke at expiry and never restarted. Integer truncation lost almost a second. An old elapsed-time deadline after reboot or several sections in background could grant extra time. Rapid callbacks could advance twice. | Restart on paper availability, compare boot counts, round remaining seconds up and guard each action with section, question and deadline. Carry expired deadlines forward, fill unanswered slots with wrong answers and finish a live recording at timeout. A restored pre-reboot attempt expires instead of gaining hours. The exam requires the bundled audio pool. |
| H8 · V2Speaking.kt:82–112, 166–205, V2MockExam.kt:259–267, 373–407 and AndroidPracticeAudio.kt:241–317 | Phase B moved takes away from the orphan sweep, but the move accepted a supplied course path. An unchecked previous reference and an ignored delete could delete the wrong file or count an old exam take. Capture and the countdown could diverge after an interruption. This is an internal integrity risk, with no external caller demonstrated. | Create only a dedicated private pending take, promote atomically to a validated per-turn slot, retain an old take on failure, check exam cleanup before starting and cancel a live capture on stop/disposal. Reject course references. The elapsed clock and engine state now drive the 45-second timer. No migration from the uninstalled PR build. |
| H9 · SequentialPlayback.kt:60–64,109–130, V2FastAudio.kt:139–166,186–210 and AndroidPracticeAudio.kt:139–184 | Android seek is asynchronous and nonzero playback parameters can start audio. The old player set speed and started before the seek completed. A stale success could restart a loop after Stop, interruption or departure. | Await the seek callback under the preparation timeout, check the active request before start and completion, invalidate loop callbacks, reset track-specific controls and stop on disposal/background. A delayed-seek fake reproduces Stop before start. |
| H10 · reading.tsv:7–12,14–18,23 | Exercises taught overbroad endings or contradicted their own models and story. Examples include the prepositional in на площади, numbers ending in 1–4, Max’s room and market total, the unfinished book, the bread buyer and the doctor’s drink. | Align the original passages, glosses and key choices to story facts, make the models satisfy the prompt, narrow the rules and remove the simultaneous walking/riding cue. The [language ledger](language.md) identifies the rows. |

### Medium

| ID and location | Fault and evidence | Fix or remaining action |
|---|---|---|
| M1 · V2TestPlan.kt:49–75, 108–121, 144–149 | SMART parsing accepted nonexistent dates, identical dates gave zero pace and a stale date could forecast a past finish. U21 could replace the U20 date. Equal-day results were unordered. | Fixed with strict calendar dates, fallback pace for insufficient or inconsistent data, today as a floor, U20 anchoring and stable latest-entry ordering. Do not infer course completion from an out-of-sequence checkmark. |
| M2 · V2SkillPlan.kt:29–83, V2StudyPlan.kt:48–59 and V2Screens.kt:286–297,353–357 | Grammar and words could be selected as the weakest skill but produced no focus step. Completed reading/writing or listening also disappeared. New listening included unreached lessons. The Today label stopped at 10 although 12 was selectable. | Added a Words focus without a duplicate row, review fallbacks, reached-unit filtering for counts, a nonnegative 14-day window and the 12 maximum. In the updated layout, use the actual scheduled focus to separate later skills. Otherwise a Words focus also moves the first unrelated conversation above the session. A new test checks the split with no focus, language focus and writing focus. The Words focus still requires choosing a grammar review separately. Consider a direct grammar link. |
| M3 · V2Assessments.kt:368–377, V2Listening.kt:109–114, V2MockExam.kt:87–93 | The five held clip IDs were hidden in practice, but A2 translation choices could reuse their dialogue. Source lessons and albums remain accessible. Repeated exams draw all five again. | Removed held transcript lines and their English choices from A2. Keep full lessons open. Treat later attempts as rehearsal. Use genuinely unfamiliar material outside the app to estimate transfer. |
| M4 · personal/build_listening.py:33–52 | Declaring an allowed lesson with a different filename bypassed the explicit lesson-number test. The old script also left unlisted files in the output. No such content shipped. | Check the manifest pair, prefix, ID, duplicate IDs, held flag, whole gap and exact directory contents. Both the explicit and disguised reserved inputs now fail. |
| M5 · V2NavHost.kt:279–300 and V2LessonNotes.kt:359–387 | FAST 1–3 lacked the listening link. U12 pairs with two albums, but the shortcut chooses only the first. | Added a fallback to all conversations for clipless pages. Both U12 albums remain accessible from This week. A two-choice shortcut would improve discovery. |
| M6 · V2MockExam.kt:300–304, 360–366 | The one-play allowance is consumed on request. A decoder failure or rotation mid-play can cost the item. | Availability is checked before starting and duplicate taps are guarded. Still distinguish a failure before any audio starts from an interrupted play, and show a fault on the result. Retain the strict once-only rule after audio starts. |
| M7 · V2Speaking.kt:181–220, 256–310 and speaking.tsv:4–7, 14–22 | Denying the microphone still permits speaking aloud, but there is no standalone timed silent mode. Some early follow-ups require grammar taught much later. | Keep self-assessment. Offer a timer without recording and mark stretch questions or give a simpler alternative. The brief should let the learner select current misses versus historical first misses. |
| M8 · personal/build_vocab.py:90–125 and vocab-extra.tsv:4–299 | Frequency fillers are useful but do not guarantee that every new task has vocabulary support. There is no checked-in level inventory. Examples and evidence are below. | Add an approved A1/A2 headword inventory, include new skill-task text in the coverage report, and prioritize common missing nouns over unencountered filler. Keep progress IDs. |
| M9 · V2WordTrainer.kt:296–318, 435–453 and V2LessonNotes.kt:380–391 | Rotation loses a live queue and incomplete typing. Only underlined recorded words can be prioritized, excluding the largest group of new additions. | Started cards now survive as due. Remaining work is to save the queue by IDs and add a separate add-to-plan action for unrecorded words. |
| M10 · V2FastAudio.kt:113–118, 215–240 and fast-follow.tsv:2–928 | Even a correct caption can remain highlighted 1.5 seconds into a pause. Most tracks have partial coverage and there are 68 tracks overall. | Retain the approximate timing label. Human-check tight boundaries, fill omitted turns and make the active line easier to find in a long track. |

### Low

| ID and location | Evidence | Fix or remaining action |
|---|---|---|
| L1 · V2Week.kt:43–50, 106–114 | “I finished a chapter” increments the number, then “on chapter” describes it as current. Week counts are most-recent records per item. | Fixed the chapter label and tested increment/undo. Label the other counters as distinct items if repeated sessions need to be distinguished. |
| L2 · V2Reading.kt:179–203, V2Listening.kt:164–168 | Practice order is fixed by item ID, making repeat attempts predictable. Checkmarks and crosses may be spoken differently by screen readers. | Persist a per-visit random seed. Add explicit selected/right/wrong semantics and test with TalkBack. Ordinary practice exams already vary by attempt. |
| L3 · V2TestPlan.kt:235–275, V2Week.kt:86–120 | Dates use the intended US order. “Until” can be read as inclusive even though the end of the window is exclusive. Interim scores are strings. | State the last active day explicitly. Keep the test’s own scale and let the owner select a skill. Avoid automatic conversions. |
| L4 · personal/src/fast/fast-07.md:301, speaking.tsv:9,20,25,30 | A sign gloss adds beer. The phone follow-up translation and a few everyday prompts are loose. | Revised as listed in [language.md](language.md). Short prelearned expressions remain useful during early speaking. |

## Vocabulary coverage

| Check | Result |
|---|---|
| Bank vs base | 1,523 IDs vs 1,229. Zero lost IDs or changed Russian, gloss or audio fields in the audited PR for those 1,229. The quoted 1,227 counts normalized spellings. In the enlarged bank 1,521 remain after folding stress and ё. Separate cards for все / всё and до́ма / дома́ are justified. |
| [All additions](extras.tsv) | 296 non-comment rows, 294 new IDs. Lines 68 and 282 are already recorded. No duplicate ID, no confirmed erroneous stress, spelling or ё in the 294. Gender and aspect are not structured fields. |
| Availability | Original U1–20 has 1,283, revised 1,279. Both lists have 1,000 distinct existing recordings across U1–30. All 30 units have at least 15 cards after rebuilding. The original 294 extras have no dedicated recordings. |
| [All placement checks](vocabulary.tsv) | Independent token/lemma and contiguous phrase scan over 30 lessons, 30 stories, 10 FAST files, pack examples, prompts, options and answers. Used pymorphy3 as a second opinion alongside OpenRussian. The search does not count new reading or speaking tasks as first encounters. |
| Findings | 983 agree directly. Changed 43 early and 11 late assignments to the independently found unit, including 28 early phrases. Of 22 context overrides, 21 change units. Two other ambiguous rows and 49 without independent hits shift under the new frequency distribution. Total 126 changes, not 126 proven errors. |
| Ambiguity | 25 alternative analyses remain flagged in the appendix. Do not turn the sound exercise к into как, уха́ soup into у́хо, душ shower into душа́, or хорошо́ “well” into the adjective хоро́ший. For до́лжен the parser missed должны́ in FAST 10:114, so U16 stands. Short forms, pronouns and ambiguous participles merit human review. |
| Unattested | 439 have no independent match, including 436 frequency entries and three pack forms with punctuation or alternatives. The frequency schedule is deliberate. Every row cannot truthfully be called a first encounter. FAST 1 uses the brief’s U2 placement even though its page is also linked in U1. |
| Specific evidence | words.tsv:592 Я бу́ду говори́ть moves U8 → U12. Lines 781, 1002, 1433, 1501 move wine U9 → U5 (FAST 4:117), call U14 → U3 (unit-03:56), green U26 → U9 (FAST 7:118), aunt U29 → U5 (FAST 4:171). Lines 88,172,323,398 distinguish new houses from “at home”, бо́льший from больша́я, light from Sveta, standing from cost. Line 1485 learns включи́ть with включён in FAST 10:27. |
| Functional needs | Missing standalone entries even across U1–30 include ваш, соба́ка, ма́льчик, плита́, холоди́льник, футбо́л, бага́ж, ви́за, снег, о́зеро, выходны́е, поликли́ника and банкома́т. Some occur in phrases, e.g. моя собака. U3 reading uses the stove and fridge, U6 football, U11 speaking snow. This is a practical needs sample. See the separate external comparison below. |

The trainer asks for spelling from box 2. A correct recognition response alone stops at box 3. A miss resets recall and puts the word due today. “I already know this” skips early boxes and schedules spelling tomorrow. Anki uses −1 and excludes review. Bring back removes that state. A previously recalled word still needs box 3. Priority taps apply to new underlined recordings and respect the allowance. The estimate rounds due cards × 8 seconds up to whole minutes and excludes introductions, writing overhead and retries. The daily limits 5, 8 and 12 count local calendar days. The app cannot determine whether someone used a keyboard suggestion or looked away at notes.

### External vocabulary comparison

For a reproducible point of comparison I used the public [lexchecker data at 522f725](https://github.com/vitiugin/lexchecker/tree/522f725ce39213d0baf595f4f8b7de9e573e9d22/Data). Its elementary and basic files serve as A1/A2 planning proxies. The source does not establish the requirements of the owner’s test. I excluded punctuation-only rows, deduplicated case and е/ё variants, ignored stress and matched whole forms, including expressions. Their union has 1,307 distinct forms. A matched card does not prove that the learner knows it. An unmatched form may be an inflection of a known word or appear in a larger expression.

| Comparison | Distinct forms | U1–20 at d0354758e | U1–20 revised | Anywhere by U30 |
|---|---:|---:|---:|---:|
| Elementary | 772 | 505 | 504 | 536 |
| Basic | 542 | 231 | 229 | 269 |
| Union, seven overlaps | 1,307 | 731 | 728 | 800 |

[Every missed form](coverage-gaps.tsv) has its source line, first original and revised units and any literal phrase-card matches through U20. It includes gaps on either head, so counts must be deduplicated across the files. Of the 579 forms missing through U20 after corrections, 72 are taught later and 507 lack a matching card. The new words contribute 176 matches through U20. Correct timing moves a few previously early items beyond U20. Make a separate, purposeful fundamentals list for these gaps. High-value candidates from the elementary file include ваш, виза, мальчик, поликлиника, снег, собака and футбол.

### Per-unit checks

Each row includes the lesson and story sources, FAST links and every vocabulary ID. The week view uses the app’s unit as the suggested binder lesson. The dated Penguin list may differ if the owner studies out of order.

| Unit | Lesson and story | FAST | Old cards | Revised cards | Reading | Speaking situations |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | Both | 1 | 79 | 78 | r01 | 1 |
| 2 | Both | 1 | 64 | 63 | r02 | 2 |
| 3 | Both | 2 | 105 | 102 | r03 | 2 |
| 4 | Both | 3 | 103 | 100 | r04 | 2 |
| 5 | Both | 4 | 76 | 76 | r05 | 1 |
| 6 | Both | 4 | 36 | 37 | r06 | 0 |
| 7 | Both | 5 | 114 | 120 | r07 | 1 |
| 8 | Both | 6 | 66 | 58 | r08 | 1 |
| 9 | Both | 7 | 156 | 152 | r09 | 2 |
| 10 | Both | 7 | 32 | 31 | r10 | 1 |
| 11 | Both | 7 | 36 | 37 | r11 | 1 |
| 12 | Both | 6, 7 | 26 | 28 | r12 | 1 |
| 13 | Both | 8 | 93 | 91 | r13 | 2 |
| 14 | Both | 8 | 23 | 30 | r14 | 2 |
| 15 | Both | — | 27 | 27 | r15 | 2 |
| 16 | Both | 10 | 90 | 89 | r16 | 2 |
| 17 | Both | 8 | 25 | 29 | r17 | 3 |
| 18 | Both | 10 | 27 | 31 | r18 | 0 |
| 19 | Both | 10 | 30 | 29 | r19 | 2 |
| 20 | Both | 9 | 75 | 71 | r20 | 2 |
| 21 | Both | — | 27 | 28 | — | 0 |
| 22 | Both | — | 24 | 23 | — | 0 |
| 23 | Both | — | 25 | 25 | — | 0 |
| 24 | Both | — | 27 | 27 | — | 0 |
| 25 | Both | — | 26 | 24 | — | 0 |
| 26 | Both | — | 27 | 26 | — | 0 |
| 27 | Both | — | 26 | 25 | — | 0 |
| 28 | Both | — | 19 | 22 | — | 0 |
| 29 | Both | — | 18 | 20 | — | 0 |
| 30 | Both | — | 21 | 24 | — | 0 |

## Listening coverage

I independently decoded all 33 cut files and checked the adjoining album audio with the Russian Zipformer transducer, sherpa-onnx int8, 04/20/2025 model, outside the app. I compared each exchange with the dialogue, question, answer, three wrong choices and gap. These are independent machine transcriptions. I did not listen through headphones. Decoding is weaker for proper names, reductions and endings. [Cut-by-cut evidence](listening.tsv) includes the hypotheses, approximate leading/trailing signal margins, and corrected decodes. Margins are diagnostics, not word boundaries. Times below are original seconds. “Exam” means excluded from the 28 practice clips and Today. Each gap accepts case, stress and е for ё under the normal typed matcher. All 33 have four distinct options and a transcript token for the gap.

| Line · ID | Use | Track · seconds | Answer from audio | Gap | Verdict and action |
| --- | --- | --- | --- | --- | --- |
| 4 · f04-a | Practice | 04-01 · 10.71–25.16 | A son and a daughter | дочь | Two alternative marital replies, one clear children answer. |
| 5 · f04-b | Practice | 04-01 · 58.66–74.61 | One son | оди́н | Linda names one son after both marital alternatives. |
| 6 · f04-c | Practice | 04-01 · 106.70–131.86 | In Washington | Вашингто́не | Two families. Fixed the question to identify the last speaker. |
| 7 · f04-d | Practice | 04-01 · 193.38–208.96 | Mother, father, brother and sister | оте́ц | Use the second voice. The other family has just parents and speaker. |
| 8 · f05-a | Practice | 05-01 · 14.07–37.38 | At an aviation factory | заво́де | The engineer works at the factory. The economist works at the embassy. |
| 9 · f05-b | Practice | 05-01 · 92.09–115.72 | Secretary in the information department | секрета́рь | Secretary is explicit. ASR renders the ministry acronym as мире. |
| 10 · f06-a | Practice | 06-01 · 17.68–41.50 | 2 Prospekt Mira, apartment 5 | кварти́ра | Address includes house and flat. Mask both instances of the gap. |
| 11 · f06-b | Practice | 06-01 · 93.98–116.53 | Far away, in a new district | райо́не | 30 ms start margin. Moved start to 93.76 and checked Катя. |
| 12 · f06-c | Practice | 06-01 · 166.46–195.49 | In a house in Maryland | жила́ | Maryland and house are both stated. Mask both instances. |
| 13 · f06-d | Exam | 06-01 · 251.41–280.13 | In an apartment in New York | Нью-Йо́рке | Contrast apartment and city. Keep the hyphen in Нью-Йорке. |
| 14 · f07-a | Practice | 07-01 · 13.05–44.36 | 35,000 rubles | пять | The price is repeated. Mask both copies of пять. |
| 15 · f07-b | Practice | 07-01 · 116.59–146.10 | 70,000 rubles | Се́мьдесят | Repeated Сколько? and the second price are correct. Mask both. |
| 16 · f07-c | Practice | 07-05 · 8.31–23.93 | Two kilos of apples at 3,000 rubles a kilo | два | Distinguish per-kilo price from quantity. |
| 17 · f07-d | Exam | 07-05 · 58.55–74.98 | Three kilos at 6,000 rubles a kilo | три | Quantity and unit price audible. Caption 296 was for apples. |
| 18 · f07-e | Practice | 07-06 · 154.19–182.92 | Half a kilo of cottage cheese for 400 rubles | полкило́ | Original ends before Хорошо. End now 184.35. |
| 19 · f07-f | Practice | 07-07 · 65.02–86.44 | 300 grams | три́ста | The unit is grams. The cashier amount is a distractor cue. |
| 20 · f07-g | Practice | 07-07 · 135.65–158.99 | A long white loaf and a loaf of black bread | чёрного | The two bread types and the total are present. |
| 21 · f07-h | Exam | 07-11 · 86.79–123.40 | To buy the small old samovar for 400,000 rubles | беру́ | The selected samovar costs 400,000. Captions 393 and 403 disagreed. |
| 22 · f08-a | Practice | 08-01 · 117.20–133.00 | The menu | меню́ | The waiter offers the menu. No audio indication of a bill. |
| 23 · f08-b | Practice | 08-01 · 171.60–185.60 | A free table | свобо́дный | The table comes before the menu. Padded end to 185.88. |
| 24 · f08-c | Practice | 08-03 · 80.20–129.00 | There is no black caviar | борщ | No black caviar. The longer exchange includes борщ. ASR ending uncertain. |
| 25 · f08-d | Practice | 08-05 · 43.20–65.60 | Together | чек | Вместе resolves the payment question. Accept чек as spoken. |
| 26 · f09-a | Practice | 09-01 · 46.00–71.30 | Krasnopresnenskaya, the third stop | тре́тья | The long station name and ordinal both support the key. |
| 27 · f09-b | Practice | 09-03 · 86.00–110.20 | He has passed his station | обра́тную | Original ends before Спасибо. End now 112.65. |
| 28 · f09-c | Practice | 09-03 · 177.80–193.80 | No | выхожу́ | Нет, не выхожу resolves the exchange. |
| 29 · f09-g | Practice | 09-03 · 297.20–313.50 | To the right | вы́ход | The transfer is right. The first direction is an exit. |
| 30 · f09-d | Practice | 09-04 · 94.10–126.40 | A big yellow building with an American flag | жёлтое | Color and flag identify the building. |
| 31 · f09-e | Practice | 09-05 · 253.40–272.95 | Number 122 | теа́тр | The route is 122. End now 273.25. Mask both theatre mentions. |
| 32 · f09-f | Exam | 09-06 · 83.60–98.30 | Six thousand | одну́ | Шесть тысяч is the price. Одну refers to the booklet. |
| 33 · f10-a | Practice | 10-01 · 16.60–80.60 | Three | вто́рник | Трое суток supports three hotel nights. Tuesday is the departure day. |
| 34 · f10-b | Practice | 10-04 · 93.90–112.10 | To the right | сто́рону | 503 and направо are repeated. |
| 35 · f10-c | Practice | 10-04 · 159.60–185.40 | Toilet paper | бума́ги | The missing item is toilet paper. Бумаги is in the negative construction. |
| 36 · f10-d | Exam | 10-07 · 80.30–114.40 | Without sugar, with biscuits | са́хара | No sugar and yes to biscuits. Do not confuse with the delay. |

### Follow-along cross-checks

All original 927 windows were within the measured duration and nonoverlapping in order. The 672 revised windows pass the same check. The [window ledger](follow.tsv) records each source line, target, independent recognition, similarity and action. I used an extra 300 ms on either side and wider windows for selected conflicts. Recognition uncertainty and omitted speech are listed separately from confirmed mismatches. The table shows representative checks across FAST 2–10. The app displays the FAST text only.

| Track | Source line | Seconds | Evidence and decision |
| --- | --- | --- | --- |
| 02-01 | 2 | 22.60–23.86 | The wide window begins with Москва around 21.2. Replaced Баку and aligned the full line. |
| 02-02 | 6 | 115.80–117.10 | Again Москва around 114.1. Realigned. |
| 03-02 | 20 | 56.04–59.08 | The recording names the wife directly. No Её зовут. Restored full turns. |
| 03-03 | 29 | 38.07–39.85 | Male Steve says рад. The surname continues past 39.85. Extended to 42.47. |
| 04-01 | 55 | 14.65–17.07 | Male не женат with the caption не замужем. Removed. |
| 04-02 | 94 | 37.15–37.87 | Мать versus дети. Removed. |
| 05-01 | 127 | 30.04–30.92 | Window captures only А кто вы. Removed the overlong caption. |
| 06-01 | 212 | 257.71–258.99 | The variant is Leninsky Prospekt. Росинка belongs to another exchange. Removed. |
| 07-02 | 282 | 68.55–70.19 | Russian souvenir versus shawl. Re-aligned through сувенир. |
| 07-05 | 296 | 60.85–62.41 | Oranges in the variant. Omitted the apple question. |
| 07-08 | 370 | 70.47–71.61 | Different price in the number drill. Omitted. |
| 07-11 | 393 | 110.63–111.75 | The samovar costs 400,000. The caption gave 70,000. Omitted. |
| 08-02 | 446 | 153.40–153.90 | The preparation list mentions white sauce and lemon. Realigned the list. |
| 08-04 | 495 | 70.44–71.42 | Есть versus пить. Omitted. |
| 09-04 | 626 | 41.45–46.69 | Филёвская versus Замоскворецкая. Omitted. |
| 09-05 | 667 | 232.93–233.57 | Кино versus посольство. Omitted. |
| 10-01 | 720 | 39.77–41.37 | Европейская versus Прибалтийская. Omitted. |
| 10-09 | 925 | 165.60–166.56 | Six versus seven. Omitted. |

## Speaking coverage

Reviewed three prompts, three model answers and all three bilingual follow-ups per row. The models suit a masculine speaker where gender is specified. “Stretch” indicates useful rehearsed language that comes before systematic grammar instruction. Speaking is self-assessed against a model. Tutor questions are prompts, never scored.

| Line · ID | Unit | Situation | 3 turns and 3 follow-ups |
| --- | --- | --- | --- |
| 4 · intro | 3 | Meeting someone at a reception | Natural reception script. Embassy, job and locative are stretch for U3. |
| 5 · family | 5 | Talking about family | Family and marriage forms agree. Son’s age needs a later dative pattern. |
| 6 · work | 7 | Talking about work | Factory and profession work. Previous employment is a past-tense stretch. |
| 7 · home | 8 | A new apartment | Address is coherent. переехал and the floor question are stretch forms. |
| 8 · gift | 9 | In a gift shop | Demonstratives agree. Дорого conveys the objection in context. |
| 9 · market | 9 | At the market | Weights and fruit cases work. Clarified total-price question. |
| 10 · cafe | 13 | In a café | Natural change of order. Borscht is itself a soup, so treat it as a correction of the order. |
| 11 · hotel | 16 | At a hotel desk | Reservation, number of nights and floor are consistent. |
| 12 · plans | 17 | Making plans | Good past, future and Saturday contrast. |
| 13 · meet | 17 | Arranging to meet | Seven changes to eight. Один presumes a male addressee. |
| 14 · repair | 4 | You did not understand | Useful repair sequence. По́нял and slower speech are learned chunks. |
| 15 · route | 20 | Asking the way | Transport versus on foot is clear. Bolshoi in the genitive is correct. |
| 16 · greet | 1 | Saying hello | Polite salutation and farewell are appropriate memorized chunks. |
| 17 · whatis | 2 | Asking what something is | Contrast а не and what versus who are clear. |
| 18 · where | 2 | Where things are | Скажите is a useful memorized request before imperatives. |
| 19 · languages | 3 | Languages you speak | Natural language adverbs. Present verb endings are a stretch. |
| 20 · phone | 4 | On the phone | Phone etiquette works. Corrected the English message question. |
| 21 · age | 10 | Age and birthdays | Age datives work as chunks. Birthday date production comes later. |
| 22 · weather | 11 | The weather | Weather and yesterday contrast work. Tomorrow previews future tense. |
| 23 · time | 12 | Telling the time | Clock and shop-opening questions are clear. Clock forms are early. |
| 24 · study | 13 | Why you study Russian | Work purpose and duration are clear. Tutor can ask about difficulty. |
| 25 · day | 14 | Your daily routine | Routine and metro travel work. Revised the exact finish-time question. |
| 26 · hobby | 14 | Free time | Tennis and film hobbies are idiomatic. Regular motion previews U20. |
| 27 · ticket | 15 | Buying a train ticket | Train destination and platform work. The short final question is natural. |
| 28 · describe | 16 | Describing a person | Friend description and dark hair agree. Tutor uses the same male referent. |
| 29 · weekend | 17 | Last weekend | Yaroslavl, old church and travel follow-ups are consistent. |
| 30 · doctor | 15 | At the doctor's | Headache and medication are clear. Revised fever wording and cue together. |
| 31 · visit | 19 | Visiting friends | Invitation, compliment and request to sit are natural. |
| 32 · bank | 19 | At the bank | Direction of exchange and rate are unambiguous. |
| 33 · taxi | 20 | Taking a taxi | Station, duration and stop requests are concise taxi language. |

## Reading and writing coverage

Reviewed all 60 questions, 120 distractors, 20 writing models and their self-checks against unit-NN.md and story/unit-NN.md. Each revised key is supported by its passage. The first task is sign recognition, which requires word knowledge. Some distractors are conspicuously easy. Treat early set phrases as examples rather than a claim that every inflection has already been taught. Written text is saved on change and remains unscored.

| Line · ID | Unit | Task | Passage, key and writing review |
| --- | --- | --- | --- |
| 4 · r01 | 1 | Signs in the street | Pharmacy, taxi and six letters. Аптека has six. Capitals match. |
| 5 · r02 | 2 | A note for the landlady | Recipient, location, thanks. Removed a cursive letter absent from the model. |
| 6 · r03 | 3 | The flat | Window/table versus cooker/fridge. Model has five Это sentences. |
| 7 · r04 | 4 | Who does what | Working now versus employment. Added a required negative model. |
| 8 · r05 | 5 | Where is everything? | Corrected pharmacy street and bank. Three places now modeled. Площади is not an -е form. |
| 9 · r06 | 6 | Kolya's day | Football, shop and purchases are explicit. University matches the story. Restricted the accusative hint. |
| 10 · r07 | 7 | Max's room | Room size corrected. Three adjectives now describe one object using эта. |
| 11 · r08 | 8 | At the market | Produce and flowers are clear. Narrowed the plural hint. |
| 12 · r09 | 9 | How much? | Restored price per kilo, amount and change context. Fixed 11–14 and final digits. |
| 13 · r10 | 10 | Max has a problem | Possession and lack. Laptop is compatible with Kolya’s computer. Printer owner stays Anna. |
| 14 · r11 | 11 | Max's Saturday | Evening chess and Nina at home now match. Qualified the regular past ending. |
| 15 · r12 | 12 | Plans for Saturday | Kolya shows the essay to Max on Saturday. Dative model is appropriate. |
| 16 · r13 | 13 | Anna's book | The book is unfinished. Changed the question to match. Aspect model is separate. |
| 17 · r14 | 14 | A cold day | Kolya buys bread. Corrected question referent. Impersonal weather model works. |
| 18 · r15 | 15 | At the doctor's | Tea with honey and three days inside. Replaced incomplete imperative rule. |
| 19 · r16 | 16 | A walk with Anna | Walk and history are an additional scene. Refined instrumental check for людьми. |
| 20 · r17 | 17 | Anna's birthday | Birthday, age, time, floor and flat match. Month/day choices, no invented year. |
| 21 · r18 | 18 | Moscow or Yaroslavl? | City comparison is coherent. Qualified the comparative rule. |
| 22 · r19 | 19 | A trip to Rostov | Real versus hypothetical trip, time and car inference are supported. |
| 23 · r20 | 20 | Around town | Market habit and bus are clear. Removed walking/riding conflict for Max. |

## Navigation and regression coverage

All 33 destinations in V2NavHost.kt are listed. Line numbers refer to that file at d0354758e. Each row is a source review. “Compose” indicates a path exercised with a scripted player or direct callbacks. The full Android back stack was reviewed statically. Existing suite results are reported separately.

| Line · screen | What was checked and what remains |
|---|---|
| 72 · Local data | Offline entry, no change to the learner database or reset contract. |
| 75 · Onboarding | No new startup permission prompt. Recording remains opt-in. |
| 78 · Today | Study actions route by kind and reading unit. Plan and week are accessible with empty stores. Unread lesson remains first, then due review, then active focus. Date changes refresh the summary. |
| 129 · Course | Unit selection remains open through U30. Scoring does not lock navigation. |
| 140 · Unit | Lesson, word and FAST links preserve the unit. U12 has two FAST pairings. |
| 170 · Unit test | Course assessment and its existing relationship to advancement are unchanged. |
| 182 · Cumulative review | Same question bank and order. No new skill preference gates review. |
| 196 · Session | Curriculum pin, typed matching, shuffling and recording ownership checked. The shared audio engine changed, including the course path. |
| 231 · Practice | Links to listening, reading, speaking and the timed exam coexist with placement and ordinary tests. Long pages rely on scrolling. |
| 251 · Placement | Four questions per three-unit band, stop on first weak band. Choice filtering retained. |
| 256 · A1 and A2 practice | 10 by ear, 15 meanings, 20 grammar, plus 15 dialogue items for A2. Separate a1_scores and a2_scores keys. No held clip or translation choice. |
| 260 · Word trainer | Box tests, caps, ambiguity, daily budget, Anki, priority, cues and large-font wrapping. Full list remains expensive to compose. Rotation retains progress but exits a sitting. |
| 264 · Saved work | Course work remains separate from private speech takes. No new export route. |
| 279 · Lesson reader | All U1–30 get listening. Only U1–20 get reading. Tapping an underlined fresh word plays it and queues it once. Inline links can be smaller than 48 dp. |
| 286 · FAST lesson | Album link, listening action and fallback checked for F1–10. Full text remains open including source exchanges. |
| 295 · Listening | 28 ordinary items. Back inside a task returns to the list. Normal speed precedes answers, slow replay is restricted to later stages. |
| 298 · Filtered listening | Compose F6 excludes f06-d, verifies failed and successful playback and 0.75× gap play. Zero filter falls back to the full practice list. |
| 302 · Reading and writing | Compose U7 at 200% in dark mode, three choices answered, draft restored with StateRestorationTester. Results and writing are stored separately. Check rows have 48 dp minimum height. |
| 306 · Practice exam | Compose starts a real paper with a scripted engine, plays once and restores the disabled play button. No previous-item action. System Back leaves the exam. No resume after a deliberate exit. |
| 310 · This week | Compose checked both U12 album links, test-plan log and return, 30-minute update, reader controls, speaking and brief at 200%. Counts are distinct last records per item except exam history. |
| 325 · Speaking | Compose checked list to brief. Task Back returns to list. Permission denial leaves oral practice and model comparison. Interruption cancels an unsaved take. Real capture remains unverified. |
| 328 · Test plan | Compose at 200% checked logging with an empty store. Calendar, rolling minutes and focus boundaries have host tests. Long rows now wrap. |
| 331 · Tutor brief | Compose reached editable goal. Includes selected scenarios, task cues, playback buttons, follow-ups and missed prompts. Screen is for showing locally. It does not message a tutor. |
| 334 · FAST player | Range, delayed seek, completion and stale-callback tests. Speed changes require stopping. Skip clamps to start or near track end. Stop or leaving cancels the loop. No actual Bluetooth/unplug test. |
| 337 · Labs / due review | Existing lab keys and spaced review entry still resolve. No test-plan write changes course scores. |
| 357 · Alphabet lab | Existing course audio path retained. Introductory FAST pages gain access to practice. |
| 368 · Reference | Index and cross-links retained. No additional route gate. |
| 388 · Reference detail | Detail and pop behavior unchanged. |
| 398 · Progress | Unit progress remains independent of self-rating and practice exam scores. |
| 411 · My mistakes | Missed-topic log stays distinct from listening and reading misses. |
| 418 · Settings | Appearance, current-unit picker and local data links unchanged. No blanket microphone permission. |
| 433 · Backup | Governed course recordings may be included in a user-requested backup. New speaking files never enter that list. Preference omissions remain as directed. |
| 442 · Attributions | No new downloaded content, runtime recognition or service dependency. |

### Cross-screen checks and limits

The scaffold in V2Chrome.kt:74–115 scrolls. Top-level back callbacks pop the navigation controller. The revised listening, speaking and reading tasks also intercept system Back for the in-screen list. Route values and many task fields use saved-instance state. A composition restoration test does not kill an OS process, guarantee restoration after a force-stop, or exercise the S26 Ultra. Reading drafts are written to app-private preferences as they change. A result is committed at completion. Exam answers, seed, play history and deadlines depend on saved state until the result is stored.

The light/dark foreground-to-background contrast ratios from V2Theme.kt:34–89 respectively are 7.32/7.94 for primary, 15.90/14.43 for background, 17.19/13.51 for surface, 7.98/8.62 for surface variant and 13.45/7.50 for primary container. I measured opaque theme tokens. Disabled, selected and composited pixels can differ. The 360 dp host checks use 2× font scale for representative long screens. Text buttons, headings and explicit playback descriptions are useful. A test tag is not a spoken label. Check inline words, repeated Play and Repeat controls, countdown announcements and checkmark-only states with TalkBack. No claim of exhaustive device accessibility or rotation testing.

## Integrity and test interpretation

- The initial 4c91dda9 digest **adbf5521bce213bd1cbc7d44fa64e677d647b639e7b1a84898725d6a34a43c30** matched. The audited d0354758e source digest matches **4358b9a41be5529234730da60a878e9c54607fd82fdfb23be76a560adf9dda42**. The revised digest is **28a27858903c1e22a12820bc0b65b51420cf8c3b6a4e40cc8e1728fc5eaacd7d**. The only change in release/acceptance/candidate.json is the top-level field. Historical entries stay unchanged. Curriculum bytes and V2PackLoader’s SHA-256 pin are unchanged at **9bf81edde74b2b6820945b6caa8b01b84b8802bd4d6e09d209d1b8360fbd2eca**.
- The audited [phone workflow](https://github.com/justinkulka-lang/russian-companion/actions/runs/49212708228) and [targeted workflow](https://github.com/justinkulka-lang/russian-companion/actions/runs/49212708253) passed. I checked both optimized Actions APKs. The d0354758e APK SHA-256 was 08483b061ee0af67551a21f4051065eb247856f72937298284487226f76c6430 and matched its checksum. All 1,162 tracked assets matched their Git blobs. The two additional assets were baseline optimization profiles. The earlier 4c91dda9 APK SHA-256 was d7b3388bfd446b6db860e570ccbb2c3d72988f8aaac1c4576c621c76e5439eb2. DEX contains the eight route descriptors, recorder, permission, playback callbacks and preference keys. These use direct platform calls. No missing R8 dependency was evident. Presence is weaker evidence than execution. I did not build an APK locally, publish a release or change signing.
- AndroidManifest.xml:4–9 was unchanged. RECORD_AUDIO was already declared. The merged APK also has its package-scoped dynamic receiver permission. There is no INTERNET permission, runtime speech recognizer, remote scoring or app upload path. The owner can explicitly export existing course data. Android services and a user-chosen keyboard are outside this application review.
- On the audited build, capture starts under filesDir/recordings and a successful new speaking take moves to filesDir/speaking. The orphan cleanup in LocalStore.kt:1542,2489 targets course recordings. V2BackupEngine.kt:49 serializes the governed recording list. On the branch, noBackupFilesDir/speaking holds up to 90 practice slots, three current exam slots and a single pending file. Saving replaces one turn. Failure preserves the old file. Rotation, going into the background and focus loss can discard an unsaved take. Death during capture can leave a single pending file until replacement. A busy microphone can fail or return silent input depending on the OS. Neither success nor sound quality was verified on hardware.
- The shared player serializes requests. Position polling is range-only on the playback thread and stops when playback stops. The screen samples at 200 ms. Short A–B selections below one second are ignored. Stopping before a pending seek cannot restart playback. The app handles focus loss and the becoming-noisy broadcast. Range endings are polling-based, so they are not sample-accurate.
- Rebuilt build_lessons.py, build_vocab.py with the repository OpenRussian CSVs, and build_listening.py with FFmpeg **7.1.5-0+deb13u1**. Original assets reproduced byte-for-byte. Two corrected builds matched over 78 generated files. Rebuilt the 892-row course audio manifest without a diff. I rebuilt from the checked-in timing source. The original Whisper word-window input was unavailable for a fresh alignment run.
- The authored lesson files, speaking turns, reading tasks and the 294 generated extra headwords pass personal/check_russian.py with **0 problems**. A separate broad run over FAST 3, FAST 7, all clip transcripts and the full bank reports 174 flags. See [language.md](language.md) for scope. No dictionary exemptions were added in the corrections. The guard and real learner-string lint are part of the suite. The new reader status tag has a row in ui-lint-allowlist.tsv. New display prose uses Android resources because UiStringLintTest rejects unnecessary exemptions for displayed literals.
- The PR raised word counts and retained exact normalized, recording and uniqueness checks. CompanionAuditTest added exactly follow.tsv to the audio directory equality. Updated clip counts match the expansion. StudyPlanTest was scheduled by the PR, not edited there. I found no loosened assertion hiding a regression. The original box>3 test codified an unsupported inference. I replaced that assertion with migration checks for every box and explicit recall. The revised Today assertion expects the actual selectable maximum 12. Structural checks in ListeningSpeakingTest and YearOnePlanTest cannot validate meaning or timing. The old exam ordering assertion merely sorted enum ordinals. The old player fake treated seeks as instantaneous.
- Additional tests use real seeded papers, actual held IDs and repeated gap tokens, delayed seek/cancellation, invalid dates, file replacement and wrong-source rejection, preference reopens, focus and weekly boundaries, an exam timeout and saved-state restoration. In 10 sampled A2 seeds, the 10 listening, 15 meaning and 20 grammar items came from 10, 15 and 20 distinct units. Ten and fifteen items cannot each cover 20 units. The guarantee is one per available unit before repeating in that part. The word lists are drawn separately and a seed recreates one visit. A1 and A2 history use separate keys.
- The exam durations total 55 minutes. It draws five held and one practice clip plus six recorded words, nine questions from the three reading bands, 10 meanings and 15 grammar items, one writing task and three speaking situations. Unanswered scored items count wrong. Writing and speech are unscored. History keeps 20 exam entries. The weakest below-target scored section can become the focus. Two in three is an internal practice target only.
- Dates use MM/DD/YYYY. Empty or one-entry pace defaults to 8.4 days per lesson. Five dated lesson numbers give at most four intervals. The projection assumes earlier lessons are done if a later number is marked. Tests cross 03/14/2027 and 11/07/2027 using calendar days. The weekly range is today and the preceding six dates across App, Penguin book, Tutor, Anki and Reader. Focus days are 0 to 13. The exam selects a weak section and the interim page accepts skill scores on their own scales with manual focus choice.

## Fit for the rating goal

The earlier gap-report files were not in this checkout. I used the stated gaps and the owner’s Year One revision 17 study guide. The main improvement is the ability to practice each skill offline, work on missed material and separate recognition from production. These are useful rehearsals. They cannot establish an official rating. The local A1 and A2 labels do not translate to an ILR, CEFR, ACTFL or TORFL result.

1. **Protect vocabulary time.** From zero, 1,279 cards need at least 256, 160 or 107 introduction days at 5, 8 or 12 per day. At eight per day, five days a week gives only 1,080 slots in the 27 weeks to 06/20/2027. Six days gives 1,296. These are optimistic ceilings because unit scope and due reviews can crowd out new cards. At steady state eight new words × six return visits can already exceed one 30-word sitting per day. Plan a second short sitting when due work fills the first. Start with eight, raise the limit only when reviews stay manageable and typed recall holds.
2. **Finish lessons with time to spare.** Eight weeks before 08/15/2027 is 06/20/2027. Eight weeks before 09/15/2027 is 07/21/2027. At the default pace from 12/13/2026, twenty lessons take 168 days, to 05/30/2027. A projection is useful only if dated completions are accurate. Do not count an app score as an official result.
3. **Measure transfer.** Keep weekly tutor time for unscripted follow-ups and corrections to a short original message. Use unfamiliar listening and reading at checkpoints. The five held clips become familiar after one exam, and the book, stories and FAST source lessons can expose their content earlier. Preserve the owner’s separate mock material.
4. **Prioritize the next changes.** Reconcile the high-use missing words, add uncued work and robust tracking of repeated attempts, align the remaining audio with a Russian-speaking listener, then test the actual optimized phone build. Avoid raising card counts without regard to daily review capacity.

The owner-deferred digest-keyed progress, backup coverage of preference stores, stable signing key and whether passing a unit test advances the course were left alone. No merge or release action is part of this audit.
