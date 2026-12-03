# Russian Companion full-scope independent audit

**NOT READY.** 4 CRITICAL, 15 HIGH, 5 MEDIUM and 3 LOW findings. Units 2, 22 and 26 can teach an incorrect answer or rule. A completed lesson take can be omitted from a backup and lost on a clean reinstall. Nine required Unit 29 production checks have indistinguishable instructions.

Audited main commit `c5a494b5d4fa6faf6e2550b464f1516bbd38d762` on detached HEAD. GitHub reported PR #71 merged. The report-branch input commit was `7c1f600d569c35d3f7b4b795189a82fa7a856672`. Exact-commit Linux CI completed successfully. Windows is configured for manual dispatch. The source checkout stayed clean. This report is an independent read-only assessment on the reports branch. Formal final audit, delta, release verification, target-device testing and owner approval are governed separately.

[Requirement matrix](requirements.csv) · [Findings and recommended fixes](findings.csv) · [300-item sample and source comparisons](sample-check.csv) · [Exact-commit CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/46986082106)

## A. Requirement coverage

The matrix contains 178 MA2 clauses, all 42 A2 clauses and 15 separately identified Amendment 1 provisions. The A1 suffixes are report locators into the four unnumbered sets of obligations. The assessment is 126 MET, 81 PARTIAL and 28 NOT MET. A scheduled acceptance artifact is marked NOT MET when it does not exist. An enforced rule withholding release can itself be MET. The findings count excludes future owner and review stages and counts each distinct defect once.

| Clause | Result | Evidence that decides the result |
|---|---|---|
| A2-01 | NOT MET | The queue records six work blocks. Block 6 still contains FS01, FS04–07 and FS13–14. The block completion rule requires closure of CRITICAL/HIGH defects. |
| A2-20 | PARTIAL / KNOWN | One U2 word dictation. Verified model/name playback is absent from the U1 letter board. T13-O-n1 records outstanding tutor audio. |
| A2-23 | MET | 743 checked items, 740 required. Every unit has at least 20 checked items. Required typed fraction reaches 30% in U3–30. All 17 units with eligible bound word audio have required dictation. |
| A2-24 | NOT MET | FS04/05/06/20. The validator recognizes some literal cues and label phrasings, but the U29 generic cue and raw unit-test ordering pass. |
| A2-26 | NOT MET | FS15. Unambiguous examples include That is the label kept here and Register classification is a different objective. |
| A2-28 | MET | CumulativeReviewA228Test.completePathThroughUnit30MeetsSizeObjectiveSkillAndRepeatRules, including earlier objectives, two skills and repeat exclusion. |
| A2-36 | NOT MET | No reference entry is introduced in U29 or U30. Only one short, repeated participle statement at U27. FS07. |

### Known owner decisions

The prep branch contains only the early version of the disposition ledger. The union below includes every OWNER_ACCEPTED and OWNER_ACCEPTED_VARIANCE scope from both ledgers. Separate implementation regressions are identified by the fields where they still occur.

| Status | ID | Accepted scope |
|---|---|---|
| KNOWN | CC002 | Units 1-2 handwriting recognition |
| KNOWN | A2-24 | u1-i-name-be exact key in teaching |
| KNOWN | TYPED-KEYS | Typed answer keys |
| KNOWN | D46g | catalog/units_6_10_lessons.py helper matching |
| KNOWN | D57a | Unit 23 completion within a period |
| KNOWN | D75a | Unit 26 complete postal-address conventions |
| KNOWN | D75b | Unit 29 unfrozen punctuation checks |
| KNOWN | D17b | Unit 30 dictionary label checks |
| KNOWN | D77e | Unit 30 short gloss length |

**KNOWN D76** — the 13 Block 5 LOW ledger entries are CC004, CC006, CC008, CC010, CC027, CC030, CC032, WC001, WC004, WC006, WC008, IA009 and IA016. CC033 is a separate open book-locator row. **KNOWN D79** — en-u27-141 retains “does not test stress”. **KNOWN T13-O-n1** — five verified words have no target and seven letter clips await tutor recordings. **KNOWN** — T-AUDIO-2 has not started. Device and TalkBack acceptance are pending with the owner. D53e has since closed for all 14 named units. Existing bounded-scope, future native-language and book-only decisions continue to apply.

## B. Source fidelity

An independently written Python traversal reconstructed 14,498 populated curriculum field occurrences, including declared-but-scanned fields, references reused by multiple units, binder and tutor tasks, review copy, options, explanations and typed variants. It used the prep CSV only to identify candidate record IDs for pre-T14-A1 fields. It re-read the current field, the live record, the actual frozen file, recorded revision or content-addressed route, both record hashes and the frozen inventory digest. New dictations were resolved through their own keyCitation. The scan never accepted a synthetic record or an occurrence in an unrelated file. Letter enumerations follow D81.

**10,362 of 10,362 Russian segment occurrences have a source witness under the documented display transformations.** The prep snapshot accounts for 10,328. The 17 added dictations contribute 34 answer and accepted-answer occurrences. All 55 source files used by this scan matched their frozen SHA-256. Comparison preserved case, marked stress and ё, and required whole Cyrillic words. No stress-stripping or ё/е folding was used to admit source text.

| Selected witness | Occurrence count |
|---|---|
| raw | 7770 |
| OpenRussian stress notation | 2355 |
| rendered markup | 223 |
| raw (transcribed HTML span) | 14 |

The 14 transcribed-span cases come from the ReadyRussian clock lesson. Both the cited transcription and the original HTML contain the exact phrase. For OpenRussian, a stress apostrophe following the vowel renders as a combining acute. Markup cases join or expose the original visible characters. A byte-literal reading of “verbatim” therefore has exceptions. Appendix 1 lists every affected location, including allowed transformations. The counts above give the best verified cited-span witness found per occurrence. A different incidental occurrence elsewhere in the file is not used to justify the cited span.

**All 329 accepted-answer entries across 325 typed items exactly equal the shipped value of their indicated frozen-source record.** Four items have a separately cited second variant. Of the 329 keys, 205 occur directly in the cited span, 115 use OpenRussian stress notation, and nine use rendered source markup. All 17 dictation keys equal the exact owner-verified clip transcription. A valid key can still have an underspecified prompt or a misleading grading rule (FS03/04/14).

As a separate clause-boundary check, 175 punctuation-joined Cyrillic sequences matched within a candidate record and 138 did not form a single cited quotation. Inspection of the latter found letter or form lists, contrasts, fragments crossing list boundaries and the explanatory address fragment “Москва, г”. Appendix 2 lists every such occurrence. The project’s blocking PhraseAuditTest also checks composed clauses beyond word segments. The tracked D7b allowance file is empty.

The Attributions screen also renders bibliographic metadata. All 26 source titles and 15 attribution fields containing Cyrillic match their own source ID’s frozen inventory entry. The displayed Cyrillic license URL matches catalog/sources/units-26-30/FREEZE.json:91. The only Cyrillic in the packaged notice bodies is есть at units-6-10-curriculum-notice.txt:12, attested by prov-t15g-u8-081. Letter englishNote fields contain no Cyrillic. Reference search terms are lookup metadata at V2ProgressRules.kt:418. These ancillary checks are additional to the curriculum occurrence counts above.

**Hand sample.** The population was all 950 curriculum items attributed by objective to Units 1–30, including guided items and ungated practice. For each unit in ascending order, ten items were drawn without replacement from the ID-sorted list with Python Random seeded once from hex c5a494b5. For each draw the CSV preserves prompt, actual visible cue or clip, key, options, explanations, source locators and an individual language judgment. An ANSWER_REFERENCE that the UI hides was excluded from the shown-cue column. The English-only policy item has its synthesis IDs and an explicit failed assessment. Classification in this file reflects the individual manual note. Systemic findings such as missing wrong-option rationale fields and test-order bias also apply to sampled items where applicable.

## C. Teaching quality and unit checks

All objective-listed checks were found in an ordered session after at least one linked instruction step. That structural result does not establish that the instruction teaches the right rule. For example, both the U26 initial lesson and its remediation affirm the same false readings. The 30 printed page ranges match every corresponding_pages value in the governed worksheets and the ranges in the book direction fields. WS references use printed pages. PDF indices are separate. FS23 concerns omitted individual locators.

| Unit | Checked | Required | Typed required | Dictations | Steps | Earlier teaching gaps | Printed pages | New instructional refs¹ | Test size | Choice items | First option correct | Teaching assessment |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 1 | 23 | 23 | 3 | 0 | 43 | 0 | 1-11 | 10 | 10 | 7 | 4 | Printed pairs and names precede the checks. The D81 alphabet-list rule is applied per glyph. The name-be exception and absent letter recordings are KNOWN. |
| 2 | 26 | 26 | 6 | 1 | 29 | 0 | 12-23 | 2 | 16 | 11 | 1 | Print pairs, final devoicing and two stress minimal pairs have frozen witnesses. The castle exercise also accepts the explicitly stressed lock homograph (FS03). |
| 3 | 21 | 21 | 7 | 1 | 34 | 0 | 24-35 | 2 | 20 | 14 | 3 | Gender and introductory greetings have dictionary support. Fourteen required choice items omit distractor rationales (FS08). |
| 4 | 21 | 21 | 7 | 1 | 48 | 0 | 36-45 | 3 | 20 | 14 | 6 | Personal pronoun and conjugation keys match the frozen rows. Twelve required choice items omit distractor rationales (FS08). |
| 5 | 21 | 21 | 7 | 1 | 36 | 0 | 46-55 | 3 | 20 | 14 | 3 | Question-word answer-reference fields stay hidden. Fourteen required choice items omit rationales. Question feedback adds periods after question marks (FS08/27). |
| 6 | 24 | 24 | 9 | 1 | 61 | 0 | 56-67 | 3 | 20 | 12 | 12 | Possessive agreement and direction/location examples distinguish animate and inanimate objects. Unit-test option order is predictable (FS20). |
| 7 | 47 | 47 | 15 | 0 | 85 | 0 | 68-80 | 2 | 20 | 5 | 5 | Adjective agreement and suffixal adverb pairs are source-bound. The manner-policy retirement and WC008 cinema interpretation retain their governed scope. |
| 8 | 29 | 29 | 10 | 1 | 51 | 0 | 81-91 | 2 | 20 | 11 | 11 | Plural, spelling and existence contrasts precede practice. The plural of человек and plural stress of город agree with the cited forms. |
| 9 | 51 | 51 | 16 | 1 | 82 | 0 | 92-106 | 2 | 20 | 5 | 5 | Cardinals, genitive quantities and compound values have frozen examples. The unit distinguishes the last two digits for the teens. The later Unit 22 exception conflicts (FS02). |
| 10 | 32 | 32 | 11 | 1 | 66 | 0 | 107-121 | 2 | 20 | 10 | 8 | Presence and absence take distinct noun cases. У него есть дом supplies the positive contrast. Dictation keys для to the matching word clip. |
| 11 | 21 | 21 | 13 | 1 | 38 | 0 | 122-132 | 2 | 20 | 8 | 8 | Past gender/number and reflexive endings agree with the paradigm. One prompt repeats form (FS27). |
| 12 | 21 | 21 | 9 | 1 | 51 | 0 | 133-148 | 4 | 20 | 12 | 12 | Future/person questions target agreement. CC024 records why the frozen cue I will speak is retained and why say/tell is used for the lexical pair. |
| 13 | 20 | 20 | 11 | 0 | 33 | 0 | 149-161 | 3 | 20 | 9 | 9 | Reported speech keeps present nationality versus an explicit past copula distinct. Perfective/imperfective reading examples explain the difference between event and process. |
| 14 | 21 | 21 | 15 | 1 | 29 | 0 | 162-170 | 3 | 20 | 6 | 6 | Compound future and simple perfective future are treated separately. The paradigms and frozen typed forms support those tasks. |
| 15 | 21 | 21 | 15 | 1 | 29 | 0 | 171-187 | 2 | 20 | 6 | 6 | Imperative/person and aspect-pair tasks retain the distinction between plural/polite and familiar singular. D4 bounds the content available from sources. |
| 16 | 21 | 21 | 9 | 1 | 53 | 0 | 188-200 | 2 | 20 | 12 | 12 | Instrumental plural and singular exercise cues have matching forms. WC008 already defers naturalness of the cited meeting example, independently of its source identity. |
| 17 | 37 | 37 | 13 | 1 | 79 | 0 | 201-214 | 2 | 20 | 8 | 7 | Time, dates and counted nouns have distinct objectives. Complete sentences are sometimes graded on a bare time gloss (FS18). WC008 defers native judgment on the flight wording. |
| 18 | 20 | 20 | 16 | 0 | 19 | 0 | 215-229 | 2 | 20 | 4 | 4 | The comparison examples and relative clauses have frozen pairs. The adjective form versus its English degree is identifiable in the items inspected. |
| 19 | 20 | 20 | 12 | 0 | 30 | 0 | 230-239 | 2 | 20 | 8 | 8 | Conditional and obligation agreement examples have source support. The dissuade and agree lexical pairs preserve aspect. |
| 20 | 20 | 20 | 12 | 0 | 18 | 0 | 240-256 | 3 | 20 | 8 | 8 | Motion distinguishes a trip in progress, repeated activity and setting out. Several feedback strings editorialize about what the answer is (FS15). |
| 21 | 21 | 21 | 15 | 0 | 26 | 0 | 257-268 | 3 | 20 | 5 | 5 | Possessive and object-reference examples use the frozen pair. Two prompts call an inflected form a dictionary form (FS25). Keep the separate D76 items KNOWN. |
| 22 | 20 | 20 | 6 | 0 | 44 | 0 | 269-282 | 3 | 20 | 14 | 14 | The case forms and collective numerals are attested. Three compound-number explanations omit the above-99 condition in their own source (FS02). |
| 23 | 20 | 20 | 10 | 0 | 38 | 0 | 283-293 | 3 | 20 | 10 | 10 | The completion-within-a-period objective is retired under D57a. The tutor explicitly routes that topic to the owned book. Several elapsed-time glosses omit the duration (FS18). |
| 24 | 23 | 23 | 9 | 1 | 52 | 0 | 294-304 | 3 | 20 | 12 | 12 | Both negative direct-object alternatives occur at the frozen G:55 span. The second flagged closed check uses the source's distinct English reading. Missing owned-book locator is FS23. D76 issues remain KNOWN. |
| 25 | 23 | 23 | 7 | 0 | 51 | 0 | 305-319 | 2 | 20 | 13 | 13 | The L:284 base-name example replaces productive invention. Full, short and affectionate forms use the source's categories. The outstanding neutral locator is FS23. |
| 26 | 26 | 26 | 11 | 1 | 52 | 0 | 320-331 | 1 | 20 | 10 | 10 | Six teaching/remediation pairs and the reference promote incorrect alternatives. The three-line postal-notation boundary remains accepted (FS01). |
| 27 | 20 | 17 | 9 | 0 | 31 | 0 | 332-342 | 1 | 17 | 8 | 8 | The dated owner direction retires a policy question still in the required path. This is also the only unit without the structured coursework pair (FS05/13/14). |
| 28 | 20 | 20 | 14 | 0 | 27 | 0 | 343-354 | 1 | 20 | 6 | 6 | Relative action timing in the resting/reading and hearing/accepting passages matches the source. Both timing objectives use separate required checks and pinned identities. |
| 29 | 29 | 29 | 9 | 0 | 46 | 0 | 355-367 | 0 | 20 | 11 | 11 | Nine required typed prompts are indistinguishable. Several closed checks target English source labels. There is no substantive first-introduction reference (FS04/06/07). |
| 30 | 24 | 24 | 9 | 1 | 48 | 0 | 368-377 | 0 | 20 | 12 | 12 | Abbreviations, particles and dictionary use are taught. There is no new reference entry and the two retired dictionary items remain on the guided screen (FS07/19). |

¹ Count of entries introduced in the unit after excluding IDs for attribution notices. Counts alone do not establish substantive topic coverage. U27 has three optional checked items in addition to its 17 required checks.

**False alternatives in Unit 26.** Each of the following fields explicitly calls a distractor “another reading”. The frozen sources and the item rationales themselves distinguish these cases. The word-order example says the speaker made the trip. Focus can emphasize a different part of the sentence but cannot negate the trip. The letter source distinguishes an enclosure from a respectful closing.

- `u26-st-teach-word-order-1.body`
- `u26-st-rem-word-order.body`
- `u26-st-teach-vy-capital-1.body`
- `u26-st-rem-vy-capital.body`
- `u26-st-teach-address-notation-1.body`
- `u26-st-rem-address-notation.body`
- `u26-st-teach-indefinite-1.body`
- `u26-st-rem-indefinite.body`
- `u26-st-teach-letter-writing-1.body`
- `u26-st-rem-letter-writing.body`
- `u26-st-teach-correspondence-1.body`
- `u26-st-rem-correspondence.body`
- `ref-u26-word-order-letters.detail`

**Additional instructional evidence.** The frozen numerals source gives the last-digit rule at line 94 and the above-99 qualification at line 96 with 203 versus 213. The three Unit 22 feedback fields repeat only the first rule. Unit 29 uses nine different frozen keys with the same visible cue, whereas its step explicitly says each form can be determined “from its description”. The two Unit 30 dictionary limit checks are absent from required IDs but still occur in u30-dictionary-guided. The accepted scope of retirement is unchanged by this observation.

The zero-length rationale counts cover every wrong option in the required item arrays. The 143 missing fields are distributed across these items:

- Unit 3 — `u3-i-gender-город`, `u3-i-gender-друг`, `u3-i-gender-дверь`, `u3-i-gender-море`, `u3-i-gender-дядя`, `u3-i-gender-учитель`, `u3-i-gender-мама`, `u3-i-phrase-пожалуйста`, `u3-i-phrase-да`, `u3-i-phrase-нет`, `u3-i-phrase-это`, `u3-i-name-moya-sobaka`, `u3-i-name-chto-eto`, `u3-i-name-kto-eto`
- Unit 4 — `u4-i-pronoun-ты`, `u4-i-pronoun-вы`, `u4-i-pronoun-он`, `u4-i-pronoun-она`, `u4-i-pronoun-оно`, `u4-i-pronoun-они`, `u4-i-verb-говорить-мы`, `u4-i-verb-видеть-он`, `u4-i-verb-писать-вы`, `u4-i-verb-идти-они`, `u4-i-stress-1f37b6b2`, `u4-i-stress-2114b12f`
- Unit 5 — `u5-i-q-kogda`, `u5-i-q-pochemu`, `u5-i-q-kak`, `u5-i-q-gde`, `u5-i-pattern-pattern-kto-eto`, `u5-i-pattern-pattern-kak-dela`, `u5-i-pattern-pattern-gde-zhivete`, `u5-i-prep-o-sade`, `u5-i-prep-v-moskve`, `u5-i-indecl-такси`, `u5-i-indecl-метро`, `u5-i-indecl-кино`, `u5-i-decl-книга`, `u5-i-decl-окно`

## D. Learner voice

The sweep covered lesson and remediation cards, feedback, distractor rationales, book directions, binder/tutor work, reference text, cumulative review copy, offline notices and Kotlin UI text. Source-presentation examples include u27-i-present-passive-2 (“the parenthetical ... kept here”), u29-g-short-agreement-m (“without inventing ... a general ... algorithm”) and u30-st-teach-abbreviation-3 (“the source permits”). The Unit 29 reading lesson also discusses which objective the learner is answering. Six attribution entries still deny that audio is included. The packaged Units 3–5 and 6–10 curriculum notices repeat this claim at line 12 and the Units 26–30 notice at line 14. The UI prints its internal source.id at V2Screens.kt:960. Legal attribution is required by MA2-109. The owner expressly allowed D8 operating instructions and D31b’s plain review-status label. Those approved notices are KNOWN. FS15 concerns the additional editorial text and stale claims. FS27 records broken, duplicated and incomplete English outside the D76 dispositions.

## E. App behaviour

The production manifest requests RECORD_AUDIO only and disables automatic backup. A production Kotlin and manifest search for sockets, HTTP clients, URL connections, WebView loading and download managers found no instructional network path. Stored source URLs are metadata. First-run, Course and Continue resolve into authored sessions, and local writes use Room. Host tests cover transaction order, reopen, saved review assignments, backup/restore, and traversal through Unit 30. See AcceptanceBehaviorTest.at019_closedStoreReopensWithTheSameUserRecordsAndRecordingBytes and CumulativeReviewA228Test.assignmentBoundCompletionNeedsEverySlotAndSurvivesCurrentBackupRestore. FS12 concerns the separate unregistered lesson take.

**T14-A1 startup.** RussianCompanionApplication.kt:37 starts store opening on a single background executor. MainActivity.kt:34–45 passes database, curriculum and registry work to V2StartupHost, which runs the load under Dispatchers.IO (V2App.kt:111). Opening the store is serialized. Registry parsing and each asset read handle failure. A bad curriculum or unavailable store produces a visible startup state. The activity need not wait for completion on its UI thread. The learning route does depend on this load completing. The source and host tests do not establish a universal crash-free or latency guarantee on the owner’s device.

**Playback.** The only production caller of V2ListenPanel passes a non-null reference at V2ListenPanel.kt:44. The two word targets come from verified lookups in V2Screens.kt:609 and 628. VerifiedWordAudio checks actual asset digest, clip text, target and owner result. Dictation checks its own item, clip ID, SHA and answer. A missing or hash-corrupt packaged clip produces no reference and disables its input. An existing nonempty private cache file bypasses that digest check and a decoder failure is ignored by the dictation button (FS11). Synchronous cache population and prepare are separate from the correct background startup load (FS10). The separate unit-test planner deliberately excludes dictations (V2UnitTest.kt:56), while lesson, review and practice typed inputs share V2DictationPlayback.

**Response rules.** A2-21 and D42c authorize learner-response folding of ё/е, omission of stress and first-letter case. V2TypedResponse.kt:41–62 removes combining acute, folds ё/е and lowercases the first letter. Lines 95–104 trim only outer input whitespace and compare finite key membership. Later case, internal spacing and punctuation remain material. D41c governs source comparisons and D47a/D48 govern clip binding. Audio preserves ё and allows a stress-mark difference only for one-vowel words. Source verification above was stricter still. FS03 is a linguistic defect in choosing that scoring mode for a lexical stress contrast.

**Accessibility.** Compose Text exposes written cues. Host tests cover checked/selected state, label ownership, touch handling and safe insets. V2Chrome.kt imposes minimum sizes on major controls. Russian spans lack explicit speech-language metadata (FS22). Compact/expanded selection is absent (FS26). Actual TalkBack output, font-scale usability, contrast and touch behavior on the Galaxy remain pending owner evidence.

## F. Validator and guard boundaries

| Decision | Live check and scope |
|---|---|
| D57a / D58b | obj-u23-completion is absent. The retired completion gate is conditional at V2Validator.kt:6441. OriginalApplicationTuplePins.kt identifies the removed tuple. The book/tutor task expressly routes this work to the owned book. |
| D62b / D71 | obj-u24-alternation has two independent closed IDs (alternation-1 and alternation-genitive) plus one typed item. The former alternation-2 is absent. The two frozen readings of G:55 are retained. D71 counts flagged closed checks; a typed record does not substitute for the closed contrast. |
| D64c / D65 / D72 | obj-u25-documented-name-form keeps the original first two checks and the new base check. u25-i-name-form-3 is absent. V2Validator.kt:1747 binds the exact four item tuples and :1774 pins their record hashes. The relation classifier at :3656ff checks the named objective, revision, source identity, hashes and named participants. |
| D75a | Unit26PostalNotation.matches binds the named capability and objective. V2Validator.kt:1273, 1466 and 3628 isolate the three-line model. Full postal conventions remain with the owned book. |
| D77a–b / C16 | The letter-writing objective still requires its own checks. The changed Unit 27 attested-selection path explicitly checks unitNumber 27 and obj-u27-stress (V2Validator.kt:3634). The comprehension path requires the named objective and a shared frozen span (:3648). FS05 documents the live English policy exception and the contradictory retirement record. |
| D77c / C21–C22 | Unit28LiveClaims.matches pins the timing identifiers, objectives and R14 hashes. V2Validator.kt:1859, 2337 and 3626 enforce identity, independent check structure and objective scope. The prose test at :3296 works by claim name. Full admission also requires the objective/pin path. Both named objectives have two independent checks. |
| D77d–g | Unfrozen U29 punctuation checks were retired under D75b. Unit 29 production nevertheless passes with nine semantically identical cues (FS04). The U30 dictionary-use narrowing at V2Validator.kt:1704 excludes unassessed dictation from that capability. Historical guided U30 IDs still render (FS19). D77f/g concern execution and merging. |
| T14-A1 audio cue | V2RebuildTest.kt:159–173 accepts a missing visual cue only for TYPED_DICTATION with a live VerifiedWordAudio.dictation lookup. The test rejects missing IDs/hashes, the wrong hash and a non-dictation kind. V2TypedResponse.kt:84–90 prevents exposed visual dictation keys and unexpected clip metadata. |
| Synthesis and Cyrillic | SynthesisCoverageClosedTest checks the live pack and five negative routes, including secondary accepted answers, authored English, marked sentences and relation participants. ReviewedCurriculumSourceGuard verifies file digests and binding identities. The independent scan found six production Kotlin files with Cyrillic or Cyrillic Unicode escapes. All six match their exact registered source digests. |

The scoped guards above and exact-commit CI provide evidence about the named validation paths. They do not establish the truth of English teaching generated from otherwise valid frozen words. FS01 and FS04 both survive these checks on the live pack.

## G. Release readiness

Independently hashed 1508 governed files in lexical repository-relative path order. Each path and its bytes were prefixed with a 4-byte big-endian length as in ReleaseSourceDigest.kt:175 and :237. Computed and candidate values both equal `e8365fe591f5e8c3d170036555b6467c08c6492f2c162317f5f16383f284102f`. The production curriculum JSON SHA-256 is `42304ecc187dc047ba1b4cd29337fb87f67eb7a1c5dca7e82fe9b7a79650133d` (raw packaged bytes).

All 34 original owner MATCH IDs and hashes agree with the consolidated register, packaged catalog text and actual OGG bytes. Of these, 29 clips are bound to 179 item/example targets. Every target matched its visible word under D47a/D48. The 896 manifest rows are 862 NEEDS_RECORDING, 29 BOUND and five VERIFIED without a target. Regenerating the manifest into memory reproduced the tracked CSV byte for byte (SHA-256 a91f2b2991f90a0e27a3e584e4ffe74bcd531b7fa80155c7744c508515a32671). The 17 exact dictation keys match the relevant clip text and the cited frozen record. FS21 concerns the current per-block sheet citations; it does not invalidate the original owner listens. Letter rows remain for the tutor.

GitHub Actions run 46986082106 on the audited merge SHA finished successfully. The jobs API confirms success for compileDebugSources, lintDebug, verifyReleaseGateAttachment and testDebugUnitTest in the Linux verification step. The Windows job was skipped as configured for push. The source and test artifacts were listed. The binary redirect for the test archive was inaccessible from this execution environment, so this report claims job-level success and does not infer individual test counts from the artifact. The reports-only branch is deliberately excluded from push CI.

**Signed release remains blocked.** candidate.json is unfrozen, has a null current sourceCommit, marks the artifact NOT_RECORDED and sets publicRelease to NOT_APPROVED. The pack and all unit reviews stop at IMPLEMENTED_PENDING_FINAL_AUDIT. Retained physical evidence is MISSING. Release Gradle tasks depend on checkReleaseGate. app/build.gradle.kts:37 defines the release build type without a repository-provided signing configuration. External owner signing would still require a cleared release gate and the appropriate private key. The audit performed no signed build, APK installation or owner-device session.

### Finding register

| ID | Severity | Unit | Evidence-backed finding |
|---|---|---|---|
| FS01 | CRITICAL | 26 | Teaching presents wrong answers as alternative meanings. |
| FS02 | CRITICAL | 22 | The rule for numeral agreement gives learners the wrong noun form above 99. |
| FS03 | CRITICAL | 2 | An explicitly wrong lexical stress earns correct feedback for castle. |
| FS04 | HIGH | 29 | Nine required typed prompts provide no clue to the expected response. |
| FS05 | HIGH | 27 | The required stress check retains a retired English policy question and can be cleared without locating stress. |
| FS06 | HIGH | 29 | Required items reward recall of where an English label was written. |
| FS07 | HIGH | app | The block lacks substantive offline reference coverage for newly taught grammar. |
| FS08 | HIGH | app | Forty required multiple-choice items have no distractor-specific explanation. |
| FS09 | HIGH | app | Listening and Pronunciation labs are unconditionally unavailable. |
| FS10 | HIGH | app | Lesson audio still performs disk and decoder work on the UI thread after startup. |
| FS11 | HIGH | app | A corrupt cached clip can disable dictation playback indefinitely without telling the learner. |
| FS12 | CRITICAL | app | A finished lesson recording can disappear from the learner’s work and be absent from backup. |
| FS13 | HIGH | 27 | Unit 27 lacks the structured, objective-specific coursework used by its neighbors. |
| FS14 | HIGH | 27 | English cues leave long versus short passive forms unspecified but grade only one form. |
| FS15 | HIGH | app | Learners still see source, assessment and reviewer-facing commentary. |
| FS16 | LOW | app | The governing audio plan's inventory and operating description are stale. |
| FS17 | MEDIUM | app | Search omits curriculum metadata. |
| FS18 | HIGH | app | The prompted English gloss drops meaningful parts of the displayed Russian. |
| FS19 | MEDIUM | 30 | Two controls recorded as retired still render in guided practice. |
| FS20 | HIGH | app | Unit tests reveal most multiple-choice keys by their position. |
| FS21 | LOW | app | Some verified bindings cite a block result that cannot substantiate that decision. |
| FS22 | MEDIUM | app | Russian examples expose their text to TalkBack with no Russian language annotation. |
| FS23 | MEDIUM | app | Two catalogued book locators remain absent from the owned-edition directions. |
| FS24 | MEDIUM | app | The working audit directory retains engineering evidence beyond the A2-12 stage bundles. |
| FS25 | HIGH | 21 | Two prompts call feminine or plural inflections the dictionary form. |
| FS26 | HIGH | app | The live UI has no compact versus expanded layout selection. |
| FS27 | LOW | app | Some feedback and prompts contain sentence-assembly errors. |

### Appendix 1. Every cited-span display-encoding difference

The following groups preserve every unit, owner and field for which the best demonstrated frozen span uses source stress notation or markup. These are literal-span differences requested in section B. The governed presentation transform yields the exact learner text in each case. Locations appearing twice have two occurrences. The distinction matters when reproducing the check directly on the original bytes.

| Frozen encoding | Displayed Russian | All affected field occurrences |
|---|---|---|
| OpenRussian stress notation | бра́та | U6/u6-st-teach-animacy-4.body · U6/u6-st-rem-animacy.body · U6/u6-g-animacy-0.answer · U6/u6-g-animacy-0.feedback · U6/u6-g-animacy-0.options[0] · U6/ex-or-u6-animacy-5.display |
| OpenRussian stress notation | бра́ту | U10/u10-i-animate-3.options[2] · U10/u10-i-animate-3.distractorRationales[2] |
| OpenRussian stress notation | бра́тьев | U10/u10-st-teach-animate-4.body · U10/u10-st-rem-animate.body · U10/u10-i-animate-3.answer · U10/u10-i-animate-3.feedback · U10/u10-i-animate-3.options[0] · U10/u10-i-type-bratev.answer · U10/u10-i-type-bratev.acceptedAnswers[0] · U10/ex-or-u10-animate-5.display |
| OpenRussian stress notation | бра́тья | U8/u8-st-teach-irregular-3.body · U8/u8-st-rem-irregular.body · U10/u10-st-teach-animate-4.body · U10/u10-st-rem-animate.body · U8/u8-g-irregular-0.answer · U8/u8-g-irregular-0.feedback · U8/u8-g-irregular-0.options[0] · U10/u10-i-animate-3.promptLetter · U10/u10-i-animate-3.feedback · U10/u10-i-animate-3.options[1] · U10/u10-i-animate-3.distractorRationales[1] · U10/u10-i-type-bratev.promptLetter · U8/ex-or-u8-irregular-2.display · U10/ex-or-u10-animate-4.display |
| OpenRussian stress notation | бы́л | U11/binder-u11-past.modelAnswer · U11/u11-st-teach-past-be-1.body · U11/u11-st-teach-past-be-2.body · U11/u11-st-rem-past-be.body · U11/u11-st-rem-past-be.body · U11/u11-g-past-be-0.promptLetter · U11/u11-i-past-be-1.feedback · U11/u11-i-past-be-1.options[1] · U11/u11-i-past-be-1.distractorRationales[1] · U11/u11-i-past-be-2.answer · U11/u11-i-past-be-2.feedback · U11/u11-i-past-be-2.options[0] · U11/u11-i-type-byl.answer · U11/u11-i-type-byl.acceptedAnswers[0] · U11/u11-i-type-byla.promptLetter · U11/ex-or-u11-past-be-0.display · U11/ref-u11-past.detail |
| OpenRussian stress notation | бы́ли | U11/binder-u11-past.modelAnswer · U11/u11-st-teach-past-be-2.body · U11/u11-st-teach-past-be-3.body · U11/u11-st-rem-past-be.body · U11/u11-st-rem-past-be.body · U11/u11-g-past-be-0.feedback · U11/u11-g-past-be-0.options[2] · U11/u11-g-past-be-0.distractorRationales[2] · U11/u11-i-past-be-1.answer · U11/u11-i-past-be-1.feedback · U11/u11-i-past-be-1.options[0] · U11/u11-i-past-be-2.feedback · U11/u11-i-past-be-2.options[1] · U11/u11-i-past-be-2.distractorRationales[1] · U11/ex-or-u11-past-be-3.display · U11/ref-u11-past.detail |
| OpenRussian stress notation | бы́ло | U11/binder-u11-past.modelAnswer · U11/u11-st-teach-past-be-2.body · U11/u11-st-teach-past-be-3.body · U11/u11-st-rem-past-be.body · U11/u11-st-rem-past-be.body · U14/u14-st-teach-impersonal-3.body · U14/u14-st-rem-impersonal.body · U11/u11-g-past-be-0.feedback · U11/u11-g-past-be-0.options[1] · U11/u11-g-past-be-0.distractorRationales[1] · U11/u11-i-past-be-2.feedback · U11/u11-i-past-be-2.options[2] · U11/u11-i-past-be-2.distractorRationales[2] · U11/ex-or-u11-past-be-2.display · U14/ex-or-u14-impersonal-3.display · U11/ref-u11-past.detail |
| OpenRussian stress notation | бы́стро | U7/u7-st-teach-manner-3.body · U7/u7-st-rem-manner.body · U7/u7-i-manner-1.promptLetter · U7/u7-i-manner-1.feedback · U7/u7-i-manner-3.feedback · U7/u7-i-manner-3.distractorRationales[1] |
| OpenRussian stress notation | бы́стрый | U7/u7-st-teach-manner-3.body · U7/u7-st-rem-manner.body · U7/u7-i-manner-1.promptLetter · U7/u7-i-manner-1.feedback · U7/u7-i-manner-2.distractorRationales[1] · U7/u7-i-manner-3.prompt · U7/u7-i-manner-3.promptLetter · U7/u7-i-manner-3.feedback · U7/u7-i-manner-3.distractorRationales[2] |
| OpenRussian stress notation | ви́деть | U4/u4-st-teach-present-6.body · U4/u4-st-teach-present-видеть.body · U4/u4-st-rem-present.body · U4/u4-st-rem-present.body · U4/u4-i-verb-видеть-он.promptLetter · U4/u4-g-present-видеть-я.promptLetter |
| OpenRussian stress notation | ви́дим | U4/u4-st-teach-present-видеть.body · U4/u4-st-rem-present.body · U4/u4-i-verb-видеть-он.options[3] · U4/u4-g-present-видеть-я.options[3] |
| OpenRussian stress notation | ви́дит | U4/u4-st-teach-present-видеть.body · U4/u4-st-rem-present.body · U4/u4-i-verb-видеть-он.answer · U4/u4-i-verb-видеть-он.feedback · U4/u4-i-verb-видеть-он.options[0] · U4/u4-g-present-видеть-я.feedback · U4/u4-g-present-видеть-я.options[0] · U4/ex-u4-present-видеть-он.display |
| OpenRussian stress notation | ви́дишь | U4/u4-st-teach-present-видеть.body · U4/u4-st-rem-present.body · U4/u4-i-verb-видеть-он.options[2] · U4/u4-g-present-видеть-я.options[2] |
| OpenRussian stress notation | ви́жу | U4/u4-st-teach-present-видеть.body · U4/u4-st-rem-present.body · U4/u4-i-verb-видеть-он.options[1] · U4/u4-g-present-видеть-я.answer · U4/u4-g-present-видеть-я.feedback · U4/u4-g-present-видеть-я.options[1] |
| OpenRussian stress notation | вода́ | U3/u3-st-teach-gender-3.body · U3/u3-st-rem-gender.body · U3/u3-i-type-вода.answer · U3/u3-i-type-вода.feedback · U3/u3-i-type-вода.acceptedAnswers[0] · U3/ex-u3-вода.display · U3/ref-u3-gender.detail |
| OpenRussian stress notation | второ́й | U17/binder-u17-counts.prompt · U17/binder-u17-counts.modelAnswer · U17/u17-st-teach-ordinals-1.body · U17/u17-st-teach-ordinals-3.body · U17/u17-g-ordinals-0.promptLetter · U17/u17-i-ordinals-1.answer · U17/u17-i-ordinals-1.options[0] · U17/u17-i-ordinals-2.options[1] · U17/u17-i-ordinals-2.distractorRationales[1] · U17/u17-i-type-vtoroi.answer · U17/u17-i-type-vtoroi.acceptedAnswers[0] · U17/ex-u17-ordinals-1.display · U17/ref-u17-ordinals-counts.detail |
| OpenRussian stress notation | го́род | U3/u3-st-teach-gender-2.body · U3/u3-st-rem-gender.body · U8/u8-st-teach-plural-3.body · U8/u8-st-teach-plural-3.body · U8/u8-st-rem-plural.body · U8/u8-st-rem-plural.body · U3/u3-i-gender-город.promptLetter · U8/u8-i-plural-1.promptLetter · U8/u8-i-plural-1.feedback · U8/u8-i-plural-1.options[1] · U8/u8-i-plural-1.distractorRationales[1] · U8/u8-i-type-goroda.promptLetter · U3/ex-u3-город.display · U8/ex-or-u8-plural-2.display · U3/ref-u3-gender.detail |
| OpenRussian stress notation | го́роду | U8/u8-i-plural-1.options[2] · U8/u8-i-plural-1.distractorRationales[2] |
| OpenRussian stress notation | говори́м | U4/u4-st-teach-present-говорить.body · U4/u4-st-rem-present.body · U4/u4-i-verb-говорить-мы.answer · U4/u4-i-verb-говорить-мы.feedback · U4/u4-i-verb-говорить-мы.options[0] · U4/u4-g-present-говорить-я.feedback · U4/u4-g-present-говорить-я.options[0] · U4/ex-u4-present-говорить-мы.display |
| OpenRussian stress notation | говори́т | U4/u4-st-teach-present-говорить.body · U4/u4-st-rem-present.body · U4/u4-i-verb-говорить-мы.options[3] · U4/u4-g-present-говорить-я.options[3] |
| OpenRussian stress notation | говори́ть | U4/u4-st-teach-present-6.body · U4/u4-st-teach-present-говорить.body · U4/u4-st-rem-present.body · U4/u4-st-rem-present.body · U4/u4-st-teach-stress-1.body · U4/u4-i-verb-говорить-мы.promptLetter · U4/u4-i-stress-1f37b6b2.promptLetter · U4/u4-g-present-говорить-я.promptLetter · U4/ex-u4-stress-1f37b6b2.display |
| OpenRussian stress notation | говори́шь | U4/u4-st-teach-present-говорить.body · U4/u4-st-rem-present.body · U4/u4-i-verb-говорить-мы.options[2] · U4/u4-g-present-говорить-я.options[2] |
| OpenRussian stress notation | говорю́ | U4/u4-st-teach-present-говорить.body · U4/u4-st-rem-present.body · U4/u4-i-verb-говорить-мы.options[1] · U4/u4-g-present-говорить-я.answer · U4/u4-g-present-говорить-я.feedback · U4/u4-g-present-говорить-я.options[1] |
| OpenRussian stress notation | города́ | U8/u8-st-teach-plural-3.body · U8/u8-st-rem-plural.body · U8/u8-i-plural-1.answer · U8/u8-i-plural-1.feedback · U8/u8-i-plural-1.options[0] · U8/u8-i-type-goroda.answer · U8/u8-i-type-goroda.acceptedAnswers[0] · U8/ex-or-u8-plural-3.display |
| OpenRussian stress notation | да́й | U15/binder-u15-imperative.modelAnswer · U15/u15-st-teach-say-request-3.body · U15/u15-st-teach-say-request-4.body · U15/u15-st-rem-say-request.body · U15/u15-st-rem-say-request.body · U15/u15-i-say-request-1.promptLetter · U15/u15-i-type-dai.answer · U15/u15-i-type-dai.acceptedAnswers[0] · U15/ex-or-u15-say-request-3.display · U15/ref-u15-imperative.detail |
| OpenRussian stress notation | да́йте | U15/binder-u15-imperative.modelAnswer · U15/u15-st-teach-say-request-4.body · U15/u15-st-teach-say-request-4.body · U15/u15-st-rem-say-request.body · U15/u15-st-rem-say-request.body · U15/u15-i-say-request-1.answer · U15/u15-i-say-request-1.feedback · U15/u15-i-say-request-1.options[0] · U15/u15-i-type-daite.answer · U15/u15-i-type-daite.acceptedAnswers[0] · U15/ex-or-u15-say-request-4.display · U15/ref-u15-imperative.detail |
| OpenRussian stress notation | де́лаем | U4/u4-i-verb-делать-я.options[3] · U4/u4-g-type-делать-мы.answer · U4/u4-g-type-делать-мы.feedback · U4/u4-g-type-делать-мы.acceptedAnswers[0] |
| OpenRussian stress notation | де́лает | U4/u4-i-verb-делать-я.options[2] |
| OpenRussian stress notation | де́лаешь | U4/u4-i-verb-делать-я.options[1] |
| OpenRussian stress notation | де́лай | U15/binder-u15-imperative.modelAnswer · U15/u15-st-teach-aspect-consolidate-4.body · U15/u15-st-rem-aspect-consolidate.body · U15/u15-i-type-delai.answer · U15/u15-i-type-delai.acceptedAnswers[0] · U15/ex-or-u15-aspect-consolidate-4.display · U15/ref-u15-imperative-aspect.detail |
| OpenRussian stress notation | де́лайте | U15/binder-u15-imperative.modelAnswer · U15/u15-st-teach-aspect-consolidate-4.body · U15/u15-st-rem-aspect-consolidate.body · U15/u15-i-type-delaite.answer · U15/u15-i-type-delaite.acceptedAnswers[0] · U15/ex-or-u15-aspect-consolidate-5.display · U15/ref-u15-imperative-aspect.detail |
| OpenRussian stress notation | де́лать | U4/u4-st-teach-present-4.body · U4/u4-st-rem-present.body · U4/u4-i-verb-делать-я.promptLetter · U4/u4-g-type-делать-мы.promptLetter · U4/ex-u4-verb-делать.display · U4/ref-u4-present.summary · U4/ref-u4-present.detail |
| OpenRussian stress notation | де́лаю | U4/u4-st-teach-present-4.body · U4/u4-st-rem-present.body · U4/u4-i-verb-делать-я.answer · U4/u4-i-verb-делать-я.feedback · U4/u4-i-verb-делать-я.options[0] · U4/ref-u4-present.detail |
| OpenRussian stress notation | до́м | U6/u6-st-teach-animacy-3.body · U6/u6-st-rem-animacy.body · U8/u8-st-teach-plural-7.body · U8/u8-st-teach-plural-7.body · U8/u8-st-rem-plural.body · U8/u8-st-rem-plural.body · U12/u12-st-teach-dative-5.body · U12/u12-st-teach-dative-5.body · U12/u12-st-teach-dative-6.body · U12/u12-st-rem-dative.body · U12/u12-st-rem-dative.body · U12/u12-st-rem-dative.body · U12/u12-st-teach-prep-plural-5.body · U12/u12-st-teach-prep-plural-6.body · U12/u12-st-rem-prep-plural.body · U12/u12-st-rem-prep-plural.body · U16/binder-u16-instrumental.modelAnswer · U16/u16-st-teach-inst-sg-4.body · U16/u16-st-teach-inst-sg-4.body · U16/u16-st-rem-inst-sg.body · U16/u16-st-rem-inst-sg.body · U16/u16-st-teach-inst-pl-4.body · U16/u16-st-rem-inst-pl.body · U8/u8-i-plural-4.promptLetter · U8/u8-i-plural-4.feedback · U8/u8-i-plural-4.options[1] · U8/u8-i-plural-4.distractorRationales[1] · U12/u12-i-dative-2.promptLetter · U12/u12-i-dative-2.feedback · U16/u16-i-inst-sg-1.promptLetter · U16/u16-i-inst-pl-1.promptLetter · U8/u8-i-type-doma.promptLetter · U12/u12-i-type-domu.promptLetter · U16/u16-i-type-domom.promptLetter · U16/u16-i-type-domami.promptLetter · U6/ex-or-u6-animacy-2.display · U6/ex-or-u6-animacy-3.display · U8/ex-or-u8-plural-10.display · U12/ex-or-u12-dative-6.display · U16/ex-or-u16-inst-sg-4.display · U16/ex-or-u16-inst-pl-4.display · U12/ref-u12-dative-prepositional.detail · U16/ref-u16-instrumental-forms.detail · U16/ref-u16-instrumental-forms.detail |
| OpenRussian stress notation | до́ме | U16/u16-st-teach-inst-sg-5.body · U16/u16-st-rem-inst-sg.body · U16/u16-i-inst-sg-1.options[2] · U16/u16-i-inst-sg-1.distractorRationales[2] · U16/ex-or-u16-inst-sg-7.display |
| OpenRussian stress notation | до́мом | U16/binder-u16-instrumental.modelAnswer · U16/u16-st-teach-inst-sg-4.body · U16/u16-st-teach-inst-sg-4.body · U16/u16-st-teach-inst-sg-4.body · U16/u16-st-teach-inst-sg-5.body · U16/u16-st-rem-inst-sg.body · U16/u16-st-rem-inst-sg.body · U16/u16-st-rem-inst-sg.body · U16/u16-st-rem-inst-sg.body · U16/u16-st-teach-inst-pl-5.body · U16/u16-st-rem-inst-pl.body · U16/u16-i-inst-sg-1.answer · U16/u16-i-inst-sg-1.feedback · U16/u16-i-inst-sg-1.options[0] · U16/u16-i-inst-pl-1.options[2] · U16/u16-i-inst-pl-1.distractorRationales[2] · U16/u16-i-type-domom.answer · U16/u16-i-type-domom.acceptedAnswers[0] · U16/ex-or-u16-inst-sg-5.display · U16/ex-or-u16-inst-pl-7.display · U16/ref-u16-instrumental-forms.detail |
| OpenRussian stress notation | до́му | U12/u12-st-teach-dative-5.body · U12/u12-st-teach-dative-5.body · U12/u12-st-rem-dative.body · U12/u12-st-rem-dative.body · U12/u12-st-teach-prep-plural-6.body · U12/u12-st-teach-prep-plural-6.body · U12/u12-st-rem-prep-plural.body · U12/u12-st-rem-prep-plural.body · U16/u16-st-teach-inst-sg-5.body · U16/u16-st-rem-inst-sg.body · U8/u8-i-plural-4.options[2] · U8/u8-i-plural-4.distractorRationales[2] · U12/u12-i-dative-2.answer · U12/u12-i-dative-2.feedback · U12/u12-i-dative-2.options[0] · U12/u12-i-prep-plural-2.feedback · U12/u12-i-prep-plural-2.options[1] · U12/u12-i-prep-plural-2.distractorRationales[1] · U16/u16-i-inst-sg-1.options[1] · U16/u16-i-inst-sg-1.distractorRationales[1] · U12/u12-i-type-domu.answer · U12/u12-i-type-domu.acceptedAnswers[0] · U12/ex-or-u12-dative-7.display · U12/ex-or-u12-prep-plural-8.display · U16/ex-or-u16-inst-sg-6.display · U12/ref-u12-dative-prepositional.detail |
| OpenRussian stress notation | дома́ | U8/u8-st-teach-plural-7.body · U8/u8-st-teach-plural-7.body · U8/u8-st-rem-plural.body · U8/u8-st-rem-plural.body · U12/u12-st-teach-dative-6.body · U12/u12-st-teach-dative-6.body · U12/u12-st-rem-dative.body · U12/u12-st-rem-dative.body · U12/u12-st-teach-prep-plural-5.body · U12/u12-st-teach-prep-plural-5.body · U12/u12-st-rem-prep-plural.body · U12/u12-st-rem-prep-plural.body · U8/u8-i-plural-4.answer · U8/u8-i-plural-4.feedback · U8/u8-i-plural-4.options[0] · U12/u12-i-dative-2.feedback · U12/u12-i-dative-2.options[1] · U12/u12-i-dative-2.distractorRationales[1] · U12/u12-i-prep-plural-2.promptLetter · U8/u8-i-type-doma.answer · U8/u8-i-type-doma.acceptedAnswers[0] · U12/u12-i-type-domakh.promptLetter · U8/ex-or-u8-plural-11.display · U12/ex-or-u12-dative-8.display · U12/ex-or-u12-prep-plural-6.display · U12/ref-u12-dative-prepositional.detail |
| OpenRussian stress notation | дома́м | U16/u16-st-teach-inst-pl-5.body · U16/u16-st-rem-inst-pl.body · U16/u16-i-inst-pl-1.options[1] · U16/u16-i-inst-pl-1.distractorRationales[1] · U16/ex-or-u16-inst-pl-6.display |
| OpenRussian stress notation | дома́ми | U16/binder-u16-instrumental.modelAnswer · U16/u16-st-teach-inst-pl-2.body · U16/u16-st-teach-inst-pl-4.body · U16/u16-st-teach-inst-pl-4.body · U16/u16-st-teach-inst-pl-5.body · U16/u16-st-rem-inst-pl.body · U16/u16-st-rem-inst-pl.body · U16/u16-st-rem-inst-pl.body · U16/u16-st-rem-inst-pl.body · U16/u16-i-inst-pl-1.answer · U16/u16-i-inst-pl-1.feedback · U16/u16-i-inst-pl-1.options[0] · U16/u16-i-type-domami.answer · U16/u16-i-type-domami.acceptedAnswers[0] · U16/ex-or-u16-inst-pl-5.display |
| OpenRussian stress notation | дома́х | U12/u12-st-teach-prep-plural-5.body · U12/u12-st-teach-prep-plural-5.body · U12/u12-st-rem-prep-plural.body · U12/u12-st-rem-prep-plural.body · U12/u12-i-prep-plural-2.answer · U12/u12-i-prep-plural-2.feedback · U12/u12-i-prep-plural-2.options[0] · U12/u12-i-type-domakh.answer · U12/u12-i-type-domakh.acceptedAnswers[0] · U12/ex-or-u12-prep-plural-7.display · U12/ref-u12-dative-prepositional.detail |
| OpenRussian stress notation | дру́га | U6/u6-st-teach-animacy-6.body · U6/u6-st-rem-animacy.body · U6/u6-i-animacy-2.answer · U6/u6-i-animacy-2.feedback · U6/u6-i-animacy-2.options[0] · U6/ex-or-u6-animacy-9.display |
| OpenRussian stress notation | дру́гу | U6/u6-i-animacy-2.options[2] · U8/u8-i-irregular-2.options[2] · U8/u8-i-irregular-2.distractorRationales[2] |
| OpenRussian stress notation | друзе́й | U10/u10-st-teach-animate-5.body · U10/u10-st-rem-animate.body · U10/ex-or-u10-animate-6.display |
| OpenRussian stress notation | друзья́ | U8/u8-st-teach-irregular-4.body · U8/u8-st-rem-irregular.body · U8/u8-i-irregular-2.answer · U8/u8-i-irregular-2.feedback · U8/u8-i-irregular-2.options[0] · U8/u8-i-type-druzya.answer · U8/u8-i-type-druzya.acceptedAnswers[0] · U8/ex-or-u8-irregular-4.display |
| OpenRussian stress notation | дя́дя | U3/binder-u3-groups.prompt · U3/u3-st-teach-gender-5.body · U3/u3-st-rem-gender.body · U3/u3-i-gender-дядя.promptLetter · U3/ex-u3-дядя.display · U3/ref-u3-gender.detail |
| OpenRussian stress notation | же́нщин | U10/u10-st-teach-animate-3.body · U10/u10-st-rem-animate.body · U10/u10-i-animate-2.answer · U10/u10-i-animate-2.feedback · U10/u10-i-animate-2.options[0] · U10/u10-i-type-zhenshchin.answer · U10/u10-i-type-zhenshchin.acceptedAnswers[0] · U10/ex-or-u10-animate-2.display |
| OpenRussian stress notation | же́нщина | U6/u6-st-teach-feminine-4.body · U6/u6-i-type-zhenshchina-acc.promptLetter · U6/ex-or-u6-feminine-4.display |
| OpenRussian stress notation | же́нщине | U10/u10-i-animate-2.options[2] · U10/u10-i-animate-2.distractorRationales[2] |
| OpenRussian stress notation | же́нщину | U6/u6-st-teach-feminine-4.body · U6/u6-i-type-zhenshchina-acc.answer · U6/u6-i-type-zhenshchina-acc.acceptedAnswers[0] · U6/ex-or-u6-feminine-5.display |
| OpenRussian stress notation | же́нщины | U10/u10-st-teach-animate-3.body · U10/u10-st-rem-animate.body · U10/u10-i-animate-2.promptLetter · U10/u10-i-animate-2.feedback · U10/u10-i-animate-2.options[1] · U10/u10-i-animate-2.distractorRationales[1] · U10/u10-i-type-zhenshchin.promptLetter · U10/ex-or-u10-animate-3.display |
| OpenRussian stress notation | за́мок | U2/u2-st-stress-pairs.body · U2/u2-g-type-castle.answer · U2/u2-g-type-castle.feedback · U2/u2-g-type-castle.acceptedAnswers[0] · U2/u2-i-pair-lock.options[0] · U2/u2-i-pair-lock.distractorRationales[0] · U2/u2-i-pair-castle.answer · U2/u2-i-pair-castle.feedback · U2/u2-i-pair-castle.options[2] · U2/u2-i-pair-torment.options[1] · U2/u2-i-pair-torment.distractorRationales[1] · U2/ex-u2-pair-замок-2.display · U2/ref-u2-pairs.detail |
| OpenRussian stress notation | замо́к | U2/u2-st-stress-pairs.body · U2/u2-i-pair-lock.answer · U2/u2-i-pair-lock.feedback · U2/u2-i-pair-lock.options[1] · U2/u2-i-pair-castle.options[0] · U2/u2-i-pair-castle.distractorRationales[0] · U2/u2-i-pair-flour.options[2] · U2/u2-i-pair-flour.distractorRationales[2] · U2/ex-u2-pair-замок-4.display · U2/ref-u2-pairs.detail |
| OpenRussian stress notation | здра́вствуйте | U3/u3-st-teach-phrases-1.body · U3/u3-i-phrase-здравствуйте.promptLetter · U3/ex-u3-phrase-здравствуйте.display |
| OpenRussian stress notation | зна́ю | U4/u4-i-type-знать-я.answer · U4/u4-i-type-знать-я.feedback · U4/u4-i-type-знать-я.acceptedAnswers[0] |
| OpenRussian stress notation | зна́ют | U4/u4-i-type-знать-они.answer · U4/u4-i-type-знать-они.feedback · U4/u4-i-type-знать-они.acceptedAnswers[0] |
| OpenRussian stress notation | идти́ | U4/u4-st-teach-present-7.body · U4/u4-st-teach-present-идти.body · U4/u4-st-rem-present.body · U4/u4-st-rem-present.body · U4/u4-i-verb-идти-они.promptLetter · U4/u4-g-present-идти-я.promptLetter |
| OpenRussian stress notation | иду́ | U4/u4-st-teach-present-идти.body · U4/u4-st-rem-present.body · U4/u4-i-verb-идти-они.options[1] · U4/u4-g-present-идти-я.answer · U4/u4-g-present-идти-я.feedback · U4/u4-g-present-идти-я.options[1] |
| OpenRussian stress notation | иду́т | U4/u4-st-teach-present-идти.body · U4/u4-st-rem-present.body · U4/u4-i-verb-идти-они.answer · U4/u4-i-verb-идти-они.feedback · U4/u4-i-verb-идти-они.options[0] · U4/u4-g-present-идти-я.feedback · U4/u4-g-present-идти-я.options[0] · U4/ex-u4-present-идти-они.display |
| OpenRussian stress notation | извини́ | U25/binder-u25-names-courtesy.modelAnswer · U25/u25-st-teach-courtesy-2.body · U25/u25-st-rem-courtesy.body · U25/u25-i-courtesy-2.options[1] · U25/u25-i-courtesy-2.distractorRationales[1] · U25/u25-i-type-familiar-apology.answer · U25/u25-i-type-familiar-apology.acceptedAnswers[0] · U25/ex-u25-courtesy-2.note · U25/ref-u25-courtesy.detail |
| OpenRussian stress notation | извини́те | U25/u25-i-courtesy-2.answer · U25/u25-i-courtesy-2.feedback · U25/u25-i-courtesy-2.options[0] |
| OpenRussian stress notation | извини́ть | U25/u25-st-teach-courtesy-3.body · U25/u25-st-rem-courtesy.body · U25/u25-i-courtesy-2.promptLetter · U25/ref-u25-courtesy.detail |
| OpenRussian stress notation | кака́я | U7/u7-st-teach-default-6.body · U7/u7-st-teach-question-1.body · U7/u7-i-default-4.promptLetter · U7/u7-i-default-4.feedback · U7/u7-i-default-4.options[1] · U7/u7-i-default-4.distractorRationales[1] · U7/u7-g-question-0.options[1] · U7/u7-g-question-0.distractorRationales[1] · U7/u7-i-question-1.options[2] · U7/u7-i-question-1.distractorRationales[2] · U7/u7-i-question-2.answer · U7/u7-i-question-2.feedback · U7/u7-i-question-2.options[0] · U7/u7-i-question-3.promptLetter · U7/u7-i-question-3.feedback · U7/u7-i-type-kakaya.answer · U7/u7-i-type-kakaya.acceptedAnswers[0] · U7/u7-i-type-kakoe.promptLetter · U7/ex-or-u7-default-9.display · U7/ex-or-u7-question-1.display |
| OpenRussian stress notation | каки́е | U7/u7-st-teach-question-3.body · U7/u7-g-question-0.answer · U7/u7-g-question-0.feedback · U7/u7-g-question-0.options[0] · U7/u7-i-question-2.options[1] · U7/u7-i-question-2.distractorRationales[1] · U7/ex-or-u7-question-3.display |
| OpenRussian stress notation | како́е | U7/u7-st-teach-question-3.body · U7/u7-i-default-4.options[2] · U7/u7-i-default-4.distractorRationales[2] · U7/u7-i-question-1.answer · U7/u7-i-question-1.feedback · U7/u7-i-question-1.options[0] · U7/u7-i-question-3.options[1] · U7/u7-i-question-3.distractorRationales[1] · U7/u7-i-type-kakaya.promptLetter · U7/u7-i-type-kakoe.answer · U7/u7-i-type-kakoe.acceptedAnswers[0] · U7/ex-or-u7-question-2.display |
| OpenRussian stress notation | како́й | U7/u7-st-teach-default-6.body · U7/u7-st-teach-question-1.body · U7/u7-i-default-4.answer · U7/u7-i-default-4.feedback · U7/u7-i-default-4.options[0] · U7/u7-g-question-0.promptLetter · U7/u7-g-question-0.feedback · U7/u7-i-question-1.promptLetter · U7/u7-i-question-1.feedback · U7/u7-i-question-1.options[1] · U7/u7-i-question-1.distractorRationales[1] · U7/u7-i-question-2.promptLetter · U7/u7-i-question-2.feedback · U7/u7-i-question-3.answer · U7/u7-i-question-3.feedback · U7/u7-i-question-3.options[0] · U5/u5-i-type-kakoy.answer · U5/u5-i-type-kakoy.feedback · U5/u5-i-type-kakoy.acceptedAnswers[0] · U7/ex-or-u7-default-8.display · U7/ex-or-u7-question-0.display · U8/ref-u7-adjectives.detail · U7/ref-u7-adjectives.detail |
| OpenRussian stress notation | кафе́ | U5/u5-st-teach-indeclinable-3.body · U5/u5-st-rem-indeclinable.body · U5/ex-u5-indecl-кафе.display · U5/ref-u5-indeclinable.detail |
| OpenRussian stress notation | кино́ | U5/u5-st-teach-indeclinable-2.body · U5/u5-st-rem-indeclinable.body · U5/u5-i-indecl-кино.promptLetter · U5/u5-i-indecl-кино.feedback · U5/ex-u5-indecl-кино.display · U5/ref-u5-indeclinable.detail |
| OpenRussian stress notation | кни́га | U3/u3-st-teach-gender-3.body · U3/u3-st-rem-gender.body · U5/binder-u5-questions.prompt · U5/u5-st-teach-prepositional-6.body · U5/u5-st-rem-indeclinable.body · U5/u5-st-teach-indeclinable-4.body · U6/u6-st-teach-feminine-1.body · U7/u7-st-teach-endings-1.body · U7/u7-st-rem-endings.body · U7/u7-st-teach-spelling-3.body · U7/u7-st-rem-spelling.body · U8/binder-u8-plurals.modelAnswer · U8/u8-st-teach-plural-4.body · U8/u8-st-teach-plural-4.body · U8/u8-st-rem-plural.body · U8/u8-st-rem-plural.body · U8/u8-st-teach-spelling-3.body · U8/u8-st-teach-spelling-3.body · U8/u8-st-teach-spelling-3.body · U8/u8-st-rem-spelling.body · U8/u8-st-rem-spelling.body · U8/u8-st-rem-spelling.body · U12/u12-st-teach-dative-1.body · U12/u12-st-teach-dative-1.body · U12/u12-st-rem-dative.body · U12/u12-st-rem-dative.body · U12/u12-st-teach-prep-plural-1.body · U12/u12-st-teach-prep-plural-3.body · U12/u12-st-rem-prep-plural.body · U12/u12-st-rem-prep-plural.body · U16/binder-u16-instrumental.modelAnswer · U16/u16-st-teach-inst-pl-1.body · U16/u16-st-rem-inst-pl.body · U3/u3-i-gender-книга.promptLetter · U5/u5-i-prep-field-книга.promptLetter · U5/u5-i-prep-field-книга.options[0] · U5/u5-i-decl-книга.promptLetter · U5/u5-i-decl-книга.feedback · U6/u6-g-feminine-0.promptLetter · U6/u6-g-feminine-0.feedback · U6/u6-g-feminine-0.options[1] · U6/u6-g-feminine-0.distractorRationales[1] · U7/u7-i-spelling-3.feedback · U8/u8-i-plural-6.promptLetter · U8/u8-i-plural-6.feedback · U8/u8-i-plural-6.options[1] · U8/u8-i-plural-6.distractorRationales[1] · U8/u8-i-spelling-1.answer · U8/u8-i-spelling-1.feedback · U8/u8-i-spelling-1.options[0] · U12/u12-g-dative-0.promptLetter · U12/u12-g-dative-0.feedback · U16/u16-g-inst-pl-0.promptLetter · U3/u3-i-type-книга.answer · U3/u3-i-type-книга.feedback · U3/u3-i-type-книга.acceptedAnswers[0] · U6/u6-i-type-kniga-acc.promptLetter · U8/u8-i-type-knigi.promptLetter · U12/u12-i-type-knige.promptLetter · U16/u16-i-type-knigami.promptLetter · U3/ex-u3-книга.display · U6/ex-or-u6-feminine-0.display · U8/ex-or-u8-plural-4.display · U8/ex-or-u8-spelling-3.display · U12/ex-or-u12-dative-0.display · U16/ex-or-u16-inst-pl-0.display · U3/ref-u3-gender.detail · U5/ref-u5-prepositional.detail · U5/ref-u5-indeclinable.detail · U12/ref-u12-dative-prepositional.detail · U16/ref-u16-instrumental-forms.detail |
| OpenRussian stress notation | кни́гам | U16/u16-st-teach-inst-pl-3.body · U16/u16-st-rem-inst-pl.body · U16/u16-g-inst-pl-0.options[1] · U16/u16-g-inst-pl-0.distractorRationales[1] · U16/ex-or-u16-inst-pl-2.display |
| OpenRussian stress notation | кни́гами | U16/binder-u16-instrumental.modelAnswer · U16/u16-st-teach-inst-pl-1.body · U16/u16-st-teach-inst-pl-1.body · U16/u16-st-teach-inst-pl-2.body · U16/u16-st-teach-inst-pl-3.body · U16/u16-st-rem-inst-pl.body · U16/u16-st-rem-inst-pl.body · U16/u16-st-rem-inst-pl.body · U16/u16-st-rem-inst-pl.body · U16/u16-g-inst-pl-0.answer · U16/u16-g-inst-pl-0.feedback · U16/u16-g-inst-pl-0.options[0] · U16/u16-i-type-knigami.answer · U16/u16-i-type-knigami.acceptedAnswers[0] · U16/ex-or-u16-inst-pl-1.display · U16/ref-u16-instrumental-forms.detail |
| OpenRussian stress notation | кни́гах | U12/u12-st-teach-prep-plural-1.body · U12/u12-st-teach-prep-plural-1.body · U12/u12-st-rem-prep-plural.body · U12/u12-st-rem-prep-plural.body · U16/u16-st-teach-inst-pl-3.body · U16/u16-st-rem-inst-pl.body · U12/u12-g-prep-plural-0.answer · U12/u12-g-prep-plural-0.feedback · U12/u12-g-prep-plural-0.options[0] · U16/u16-g-inst-pl-0.options[2] · U16/u16-g-inst-pl-0.distractorRationales[2] · U12/u12-i-type-knigakh.answer · U12/u12-i-type-knigakh.acceptedAnswers[0] · U12/ex-or-u12-prep-plural-1.display · U16/ex-or-u16-inst-pl-3.display · U12/ref-u12-dative-prepositional.detail |
| OpenRussian stress notation | кни́ге | U5/binder-u5-questions.prompt · U5/u5-st-teach-prepositional-6.body · U12/u12-st-teach-dative-1.body · U12/u12-st-teach-dative-1.body · U12/u12-st-rem-dative.body · U12/u12-st-rem-dative.body · U12/u12-st-teach-prep-plural-3.body · U12/u12-st-teach-prep-plural-3.body · U12/u12-st-rem-prep-plural.body · U12/u12-st-rem-prep-plural.body · U5/u5-i-prep-field-книга.answer · U5/u5-i-prep-field-книга.feedback · U5/u5-i-prep-field-книга.options[1] · U8/u8-i-plural-6.options[2] · U8/u8-i-plural-6.distractorRationales[2] · U8/u8-i-spelling-1.options[2] · U8/u8-i-spelling-1.distractorRationales[2] · U12/u12-g-dative-0.answer · U12/u12-g-dative-0.feedback · U12/u12-g-dative-0.options[0] · U12/u12-g-prep-plural-0.feedback · U12/u12-g-prep-plural-0.options[1] · U12/u12-g-prep-plural-0.distractorRationales[1] · U12/u12-i-type-knige.answer · U12/u12-i-type-knige.acceptedAnswers[0] · U12/ex-or-u12-dative-1.display · U12/ex-or-u12-prep-plural-2.display · U5/ref-u5-prepositional.detail · U12/ref-u12-dative-prepositional.detail |
| OpenRussian stress notation | кни́ги | U8/binder-u8-plurals.modelAnswer · U8/u8-st-teach-plural-4.body · U8/u8-st-rem-plural.body · U8/u8-st-teach-spelling-2.body · U8/u8-st-teach-spelling-3.body · U8/u8-st-teach-spelling-3.body · U8/u8-st-teach-spelling-3.body · U8/u8-st-teach-spelling-4.body · U8/u8-st-rem-spelling.body · U8/u8-st-rem-spelling.body · U8/u8-st-rem-spelling.body · U8/u8-st-rem-spelling.body · U8/u8-st-rem-spelling.body · U12/u12-st-teach-dative-3.body · U12/u12-st-rem-dative.body · U12/u12-st-teach-prep-plural-1.body · U12/u12-st-teach-prep-plural-1.body · U12/u12-st-rem-prep-plural.body · U12/u12-st-rem-prep-plural.body · U8/u8-i-plural-6.answer · U8/u8-i-plural-6.feedback · U8/u8-i-plural-6.options[0] · U8/u8-i-spelling-1.promptLetter · U8/u8-i-spelling-1.feedback · U8/u8-i-spelling-1.options[1] · U8/u8-i-spelling-1.distractorRationales[1] · U12/u12-g-dative-0.feedback · U12/u12-g-dative-0.options[1] · U12/u12-g-dative-0.distractorRationales[1] · U12/u12-g-prep-plural-0.promptLetter · U8/u8-i-type-knigi.answer · U8/u8-i-type-knigi.acceptedAnswers[0] · U12/u12-i-type-knigakh.promptLetter · U8/ex-or-u8-plural-5.display · U8/ex-or-u8-spelling-4.display · U12/ex-or-u12-dative-2.display · U12/ex-or-u12-prep-plural-0.display · U12/ref-u12-dative-prepositional.detail |
| OpenRussian stress notation | кни́гу | U6/u6-st-teach-feminine-1.body · U7/u7-st-teach-endings-1.body · U7/u7-st-rem-endings.body · U7/u7-st-teach-spelling-3.body · U7/u7-st-rem-spelling.body · U6/u6-g-feminine-0.answer · U6/u6-g-feminine-0.feedback · U6/u6-g-feminine-0.options[0] · U7/u7-i-spelling-3.feedback · U6/u6-i-type-kniga-acc.answer · U6/u6-i-type-kniga-acc.acceptedAnswers[0] · U6/ex-or-u6-feminine-1.display |
| OpenRussian stress notation | ко́фе | U5/u5-st-teach-indeclinable-2.body · U5/u5-st-rem-indeclinable.body · U5/ex-u5-indecl-кофе.display · U5/ref-u5-indeclinable.detail |
| OpenRussian stress notation | куда́ | U5/u5-i-type-kuda.answer · U5/u5-i-type-kuda.feedback · U5/u5-i-type-kuda.acceptedAnswers[0] |
| OpenRussian stress notation | лю́ди | U8/u8-st-teach-irregular-5.body · U8/u8-st-rem-irregular.body · U8/u8-i-irregular-1.answer · U8/u8-i-irregular-1.feedback · U8/u8-i-irregular-1.options[0] · U8/u8-i-type-lyudi.answer · U8/u8-i-type-lyudi.acceptedAnswers[0] · U8/ex-or-u8-irregular-6.display |
| OpenRussian stress notation | ма́ма | U3/u3-st-teach-gender-3.body · U3/u3-st-rem-gender.body · U6/u6-st-teach-feminine-3.body · U8/u8-st-teach-plural-6.body · U8/u8-st-teach-plural-6.body · U8/u8-st-rem-plural.body · U8/u8-st-rem-plural.body · U6/u6-i-feminine-1.promptLetter · U6/u6-i-feminine-1.feedback · U6/u6-i-feminine-1.options[1] · U6/u6-i-feminine-1.distractorRationales[1] · U8/u8-i-plural-3.promptLetter · U8/u8-i-plural-3.feedback · U8/u8-i-plural-3.options[1] · U8/u8-i-plural-3.distractorRationales[1] · U3/u3-i-gender-мама.promptLetter · U8/u8-i-type-mamy.promptLetter · U6/ex-or-u6-feminine-2.display · U8/ex-or-u8-plural-8.display · U3/ex-u3-мама.display · U3/ref-u3-gender.detail |
| OpenRussian stress notation | ма́ме | U8/u8-i-plural-3.options[2] · U8/u8-i-plural-3.distractorRationales[2] |
| OpenRussian stress notation | ма́му | U6/u6-st-teach-feminine-3.body · U6/u6-i-feminine-1.answer · U6/u6-i-feminine-1.feedback · U6/u6-i-feminine-1.options[0] · U6/ex-or-u6-feminine-3.display |
| OpenRussian stress notation | ма́мы | U8/u8-st-teach-plural-6.body · U8/u8-st-rem-plural.body · U6/u6-i-feminine-1.options[2] · U8/u8-i-plural-3.answer · U8/u8-i-plural-3.feedback · U8/u8-i-plural-3.options[0] · U8/u8-i-type-mamy.answer · U8/u8-i-type-mamy.acceptedAnswers[0] · U8/ex-or-u8-plural-9.display |
| OpenRussian stress notation | меню́ | U5/u5-st-teach-indeclinable-3.body · U5/u5-st-rem-indeclinable.body · U5/ex-u5-indecl-меню.display · U5/ref-u5-indeclinable.detail |
| OpenRussian stress notation | метро́ | U5/u5-st-teach-indeclinable-2.body · U5/u5-st-rem-indeclinable.body · U5/u5-i-indecl-метро.promptLetter · U5/u5-i-indecl-метро.feedback · U5/ex-u5-indecl-метро.display · U5/ref-u5-indeclinable.detail |
| OpenRussian stress notation | мо́й | U6/u6-st-teach-possessive-2.body · U6/u6-st-teach-possessive-4.body · U6/u6-st-teach-possessive-4.body · U6/u6-st-rem-possessive.body · U6/u6-st-rem-possessive.body · U6/u6-st-rem-possessive.body · U8/u8-st-teach-agreement-3.body · U8/u8-st-teach-agreement-3.body · U8/u8-st-rem-agreement.body · U8/u8-st-rem-agreement.body · U10/u10-st-teach-preposition-10.body · U10/u10-st-rem-preposition.body · U6/u6-g-possessive-0.options[1] · U6/u6-g-possessive-0.distractorRationales[1] · U6/u6-i-possessive-1.answer · U6/u6-i-possessive-1.feedback · U6/u6-i-possessive-1.options[0] · U8/u8-i-agreement-1.promptLetter · U8/u8-i-agreement-1.feedback · U8/u8-i-agreement-1.options[1] · U8/u8-i-agreement-1.distractorRationales[1] · U10/u10-i-preposition-3.promptLetter · U10/u10-i-preposition-3.feedback · U10/u10-i-preposition-4.answer · U10/u10-i-preposition-4.feedback · U10/u10-i-preposition-4.options[0] · U6/u6-i-type-moy-neuter.promptLetter · U6/u6-i-type-moy-plural.promptLetter · U10/u10-i-type-moego.promptLetter · U6/ex-or-u6-possessive-4.display · U8/ex-or-u8-agreement-2.display · U10/ex-or-u10-preposition-17.display |
| OpenRussian stress notation | мо́ре | U3/u3-st-teach-gender-4.body · U3/u3-st-rem-gender.body · U3/u3-i-gender-море.promptLetter · U3/ex-u3-море.display · U3/ref-u3-gender.detail |
| OpenRussian stress notation | мои́ | U6/u6-st-teach-possessive-5.body · U6/u6-st-rem-possessive.body · U8/u8-st-teach-agreement-3.body · U8/u8-st-teach-agreement-3.body · U8/u8-st-rem-agreement.body · U8/u8-st-rem-agreement.body · U6/u6-g-possessive-0.options[2] · U6/u6-g-possessive-0.distractorRationales[2] · U8/u8-i-agreement-1.answer · U8/u8-i-agreement-1.feedback · U8/u8-i-agreement-1.options[0] · U6/u6-i-type-moy-plural.answer · U6/u6-i-type-moy-plural.acceptedAnswers[0] · U6/ex-or-u6-possessive-7.display · U8/ex-or-u8-agreement-3.display |
| OpenRussian stress notation | молоко́ | U3/u3-st-teach-gender-4.body · U3/u3-st-rem-gender.body · U10/u10-st-teach-preposition-7.body · U10/u10-st-rem-preposition.body · U10/u10-g-preposition-0.promptLetter · U10/u10-g-preposition-0.feedback · U10/u10-g-preposition-0.options[1] · U10/u10-g-preposition-0.distractorRationales[1] · U3/u3-i-type-молоко.answer · U3/u3-i-type-молоко.feedback · U3/u3-i-type-молоко.acceptedAnswers[0] · U3/ex-u3-молоко.display · U10/ex-or-u10-preposition-11.display · U3/ref-u3-gender.detail |
| OpenRussian stress notation | моя́ | U6/u6-st-teach-possessive-4.body · U6/u6-st-teach-possessive-4.body · U6/u6-st-rem-possessive.body · U6/u6-st-rem-possessive.body · U10/u10-st-teach-preposition-11.body · U10/u10-st-rem-preposition.body · U6/u6-g-possessive-0.answer · U6/u6-g-possessive-0.feedback · U6/u6-g-possessive-0.options[0] · U6/u6-i-possessive-1.options[1] · U6/u6-i-possessive-1.distractorRationales[1] · U8/u8-i-agreement-1.options[2] · U8/u8-i-agreement-1.distractorRationales[2] · U10/u10-i-preposition-3.options[1] · U10/u10-i-preposition-3.distractorRationales[1] · U10/u10-i-preposition-4.options[2] · U10/u10-i-preposition-4.distractorRationales[2] · U6/ex-or-u6-possessive-5.display · U10/ex-or-u10-preposition-19.display |
| OpenRussian stress notation | му́жа | U10/u10-st-teach-preposition-11.body · U10/u10-st-rem-preposition.body · U10/u10-i-preposition-2.answer · U10/u10-i-preposition-2.feedback · U10/u10-i-preposition-2.options[0] |
| OpenRussian stress notation | му́жу | U10/u10-i-preposition-2.options[2] · U10/u10-i-preposition-2.distractorRationales[2] |
| OpenRussian stress notation | му́ка | U2/u2-st-stress-pairs.body · U2/u2-i-pair-lock.options[2] · U2/u2-i-pair-lock.distractorRationales[2] · U2/u2-i-pair-flour.options[0] · U2/u2-i-pair-flour.distractorRationales[0] · U2/u2-i-pair-torment.answer · U2/u2-i-pair-torment.feedback · U2/u2-i-pair-torment.options[2] · U2/ex-u2-pair-мука-2.display · U2/ref-u2-pairs.detail |
| OpenRussian stress notation | мужчи́на | U3/binder-u3-groups.prompt · U3/u3-st-teach-gender-5.body · U3/u3-st-rem-gender.body · U3/u3-i-gender-мужчина.promptLetter · U3/ex-u3-мужчина.display · U3/ref-u3-gender.detail |
| OpenRussian stress notation | мука́ | U2/u2-st-stress-pairs.body · U2/u2-i-pair-castle.options[1] · U2/u2-i-pair-castle.distractorRationales[1] · U2/u2-i-pair-flour.answer · U2/u2-i-pair-flour.feedback · U2/u2-i-pair-flour.options[1] · U2/u2-i-pair-torment.options[0] · U2/u2-i-pair-torment.distractorRationales[0] · U2/ex-u2-pair-мука-4.display · U2/ref-u2-pairs.detail |
| OpenRussian stress notation | но́вая | U7/binder-u7-adjectives.modelAnswer · U7/u7-st-teach-default-1.body · U7/u7-st-teach-endings-1.body · U7/u7-st-teach-endings-1.body · U7/u7-st-teach-endings-5.body · U7/u7-st-teach-endings-6.body · U7/u7-st-teach-endings-6.body · U7/u7-st-teach-endings-7.body · U7/u7-st-teach-endings-7.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-g-default-0.promptLetter · U7/u7-g-default-0.feedback · U7/u7-g-default-0.options[1] · U7/u7-g-default-0.distractorRationales[1] · U7/u7-i-default-1.options[2] · U7/u7-i-default-1.distractorRationales[2] · U7/u7-i-endings-1.options[2] · U7/u7-i-endings-1.distractorRationales[2] · U7/u7-i-endings-2.options[1] · U7/u7-i-endings-2.distractorRationales[1] · U7/u7-i-endings-3.promptLetter · U7/u7-i-endings-3.feedback · U7/u7-i-endings-4.answer · U7/u7-i-endings-4.feedback · U7/u7-i-endings-4.options[0] · U7/u7-i-objectadj-3.promptLetter · U7/u7-i-objectadj-3.feedback · U7/u7-i-type-novaya.answer · U7/u7-i-type-novaya.acceptedAnswers[0] · U7/u7-i-type-novye.promptLetter · U7/ex-or-u7-default-1.display · U7/ex-or-u7-endings-8.display |
| OpenRussian stress notation | но́вого | U7/u7-st-teach-endings-2.body · U7/u7-st-rem-endings.body · U7/u7-st-teach-objectadj-4.body · U7/u7-st-rem-objectadj.body · U10/u10-st-teach-adjective-4.body · U10/u10-st-rem-adjective.body · U7/u7-g-objectadj-0.answer · U7/u7-g-objectadj-0.feedback · U7/u7-g-objectadj-0.options[0] · U7/u7-i-objectadj-1.promptLetter · U7/u7-i-objectadj-1.feedback · U7/u7-i-objectadj-2.options[1] · U7/u7-i-objectadj-2.distractorRationales[1] · U10/u10-g-adjective-0.promptLetter · U10/u10-g-adjective-0.feedback · U10/u10-i-adjective-2.answer · U10/u10-i-adjective-2.feedback · U10/u10-i-adjective-2.options[0] · U7/u7-i-type-novogo.answer · U7/u7-i-type-novogo.acceptedAnswers[0] · U7/ex-or-u7-objectadj-5.display · U10/ex-or-u10-adjective-4.display |
| OpenRussian stress notation | но́вое | U7/binder-u7-adjectives.modelAnswer · U7/u7-st-teach-default-3.body · U7/u7-st-teach-endings-2.body · U7/u7-st-teach-endings-6.body · U7/u7-st-teach-endings-6.body · U7/u7-st-teach-endings-7.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-i-default-1.promptLetter · U7/u7-i-default-1.feedback · U7/u7-i-default-1.options[1] · U7/u7-i-default-1.distractorRationales[1] · U7/u7-i-endings-1.answer · U7/u7-i-endings-1.feedback · U7/u7-i-endings-1.options[0] · U7/u7-i-endings-3.options[1] · U7/u7-i-endings-3.distractorRationales[1] · U7/u7-i-type-novoe.answer · U7/u7-i-type-novoe.acceptedAnswers[0] · U7/ex-or-u7-default-2.display · U7/ex-or-u7-endings-9.display |
| OpenRussian stress notation | но́вой | U10/u10-st-teach-adjective-4.body · U10/u10-st-rem-adjective.body · U10/u10-g-adjective-0.options[1] · U10/u10-g-adjective-0.distractorRationales[1] · U10/u10-i-adjective-2.options[1] · U10/u10-i-adjective-2.distractorRationales[1] · U10/ex-or-u10-adjective-5.display |
| OpenRussian stress notation | но́вую | U7/u7-st-teach-endings-1.body · U7/u7-st-rem-endings.body · U7/u7-st-teach-place-4.body · U7/u7-st-teach-objectadj-5.body · U7/u7-st-rem-objectadj.body · U7/u7-g-place-0.options[1] · U7/u7-g-place-0.distractorRationales[1] · U7/u7-i-place-1.options[1] · U7/u7-i-place-1.distractorRationales[1] · U7/u7-g-objectadj-0.options[1] · U7/u7-g-objectadj-0.distractorRationales[1] · U7/u7-i-objectadj-1.options[1] · U7/u7-i-objectadj-1.distractorRationales[1] · U7/u7-i-objectadj-2.promptLetter · U7/u7-i-objectadj-2.feedback · U7/u7-i-objectadj-3.answer · U7/u7-i-objectadj-3.feedback · U7/u7-i-objectadj-3.options[0] · U7/u7-i-type-novuyu.answer · U7/u7-i-type-novuyu.acceptedAnswers[0] · U7/ex-or-u7-place-5.display · U7/ex-or-u7-objectadj-6.display |
| OpenRussian stress notation | но́вые | U7/binder-u7-adjectives.modelAnswer · U7/u7-st-teach-default-3.body · U7/u7-st-teach-endings-1.body · U7/u7-st-teach-endings-5.body · U7/u7-st-teach-endings-5.body · U7/u7-st-teach-endings-7.body · U7/u7-st-teach-endings-7.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U8/u8-st-teach-agreement-4.body · U8/u8-st-teach-agreement-4.body · U8/u8-st-rem-agreement.body · U8/u8-st-rem-agreement.body · U7/u7-i-endings-1.promptLetter · U7/u7-i-endings-1.feedback · U7/u7-i-endings-2.answer · U7/u7-i-endings-2.feedback · U7/u7-i-endings-2.options[0] · U7/u7-i-endings-4.feedback · U7/u7-i-endings-4.options[2] · U7/u7-i-endings-4.distractorRationales[2] · U8/u8-g-agreement-0.answer · U8/u8-g-agreement-0.feedback · U8/u8-g-agreement-0.options[0] · U7/u7-i-type-novye.answer · U7/u7-i-type-novye.acceptedAnswers[0] · U7/ex-or-u7-default-3.display · U7/ex-or-u7-endings-10.display · U8/ex-or-u8-agreement-5.display |
| OpenRussian stress notation | но́вый | U7/binder-u7-adjectives.modelAnswer · U7/u7-st-teach-default-1.body · U7/u7-st-teach-endings-1.body · U7/u7-st-teach-endings-2.body · U7/u7-st-teach-endings-5.body · U7/u7-st-teach-endings-5.body · U7/u7-st-teach-endings-6.body · U7/u7-st-teach-endings-6.body · U7/u7-st-teach-endings-7.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-st-rem-endings.body · U7/u7-st-teach-place-3.body · U7/u7-st-teach-objectadj-4.body · U7/u7-st-rem-objectadj.body · U8/u8-st-teach-agreement-4.body · U8/u8-st-teach-agreement-4.body · U8/u8-st-rem-agreement.body · U8/u8-st-rem-agreement.body · U10/u10-st-teach-adjective-3.body · U10/u10-st-rem-adjective.body · U7/u7-g-default-0.answer · U7/u7-g-default-0.feedback · U7/u7-g-default-0.options[0] · U7/u7-i-default-1.answer · U7/u7-i-default-1.feedback · U7/u7-i-default-1.options[0] · U7/u7-i-endings-1.options[1] · U7/u7-i-endings-1.distractorRationales[1] · U7/u7-i-endings-2.promptLetter · U7/u7-i-endings-2.feedback · U7/u7-i-endings-3.answer · U7/u7-i-endings-3.feedback · U7/u7-i-endings-3.options[0] · U7/u7-i-endings-4.prompt · U7/u7-i-endings-4.feedback · U7/u7-i-endings-4.options[1] · U7/u7-i-endings-4.distractorRationales[1] · U7/u7-g-place-0.promptLetter · U7/u7-g-place-0.feedback · U7/u7-i-place-1.answer · U7/u7-i-place-1.feedback · U7/u7-i-place-1.options[0] · U7/u7-g-objectadj-0.promptLetter · U7/u7-g-objectadj-0.feedback · U7/u7-i-objectadj-1.answer · U7/u7-i-objectadj-1.feedback · U7/u7-i-objectadj-1.options[0] · U7/u7-i-objectadj-2.answer · U7/u7-i-objectadj-2.feedback · U7/u7-i-objectadj-2.options[0] · U7/u7-i-objectadj-3.options[1] · U7/u7-i-objectadj-3.distractorRationales[1] · U8/u8-g-agreement-0.promptLetter · U8/u8-g-agreement-0.feedback · U8/u8-g-agreement-0.options[1] · U8/u8-g-agreement-0.distractorRationales[1] · U10/u10-g-adjective-0.answer · U10/u10-g-adjective-0.feedback · U10/u10-g-adjective-0.options[0] · U10/u10-i-adjective-2.promptLetter · U10/u10-i-adjective-2.feedback · U7/u7-i-type-novaya.promptLetter · U7/u7-i-type-novoe.promptLetter · U7/u7-i-type-novogo.promptLetter · U7/u7-i-type-novuyu.promptLetter · U7/u7-i-type-novom.promptLetter · U7/ex-or-u7-default-0.display · U7/ex-or-u7-endings-7.display · U7/ex-or-u7-place-3.display · U7/ex-or-u7-objectadj-4.display · U8/ex-or-u8-agreement-4.display · U10/ex-or-u10-adjective-3.display |
| OpenRussian stress notation | но́вых | U10/u10-st-teach-adjective-5.body · U10/u10-st-rem-adjective.body · U10/u10-i-adjective-2.options[2] · U10/u10-i-adjective-2.distractorRationales[2] · U10/ex-or-u10-adjective-6.display |
| OpenRussian stress notation | о́кна | U8/binder-u8-plurals.modelAnswer · U8/u8-st-teach-plural-5.body · U8/u8-st-rem-plural.body · U8/u8-i-plural-2.answer · U8/u8-i-plural-2.feedback · U8/u8-i-plural-2.options[0] · U8/u8-i-type-okna.answer · U8/u8-i-type-okna.acceptedAnswers[0] · U8/ex-or-u8-plural-7.display |
| OpenRussian stress notation | оди́н | U9/u9-st-teach-odindva-6.body · U9/ex-or-u9-odindva-8.display |
| OpenRussian stress notation | окна́ | U7/u7-st-teach-endings-2.body · U7/u7-st-rem-endings.body |
| OpenRussian stress notation | окно́ | U3/u3-st-teach-gender-4.body · U3/u3-st-rem-gender.body · U5/u5-st-rem-indeclinable.body · U5/u5-st-teach-indeclinable-4.body · U7/u7-st-teach-endings-2.body · U7/u7-st-rem-endings.body · U8/binder-u8-plurals.modelAnswer · U8/u8-st-teach-plural-5.body · U8/u8-st-teach-plural-5.body · U8/u8-st-rem-plural.body · U8/u8-st-rem-plural.body · U10/u10-st-teach-preposition-8.body · U10/u10-st-rem-preposition.body · U3/u3-i-gender-окно.promptLetter · U5/u5-i-decl-окно.promptLetter · U5/u5-i-decl-окно.feedback · U8/u8-i-plural-2.promptLetter · U8/u8-i-plural-2.feedback · U8/u8-i-plural-2.options[1] · U8/u8-i-plural-2.distractorRationales[1] · U10/u10-i-preposition-1.promptLetter · U10/u10-i-preposition-1.feedback · U10/u10-i-preposition-1.options[1] · U10/u10-i-preposition-1.distractorRationales[1] · U3/u3-i-type-окно.answer · U3/u3-i-type-окно.feedback · U3/u3-i-type-окно.acceptedAnswers[0] · U8/u8-i-type-okna.promptLetter · U10/u10-i-type-okna.promptLetter · U3/ex-u3-окно.display · U8/ex-or-u8-plural-6.display · U10/ex-or-u10-preposition-13.display · U3/ref-u3-gender.detail · U5/ref-u5-indeclinable.detail |
| OpenRussian stress notation | окну́ | U8/u8-i-plural-2.options[2] · U8/u8-i-plural-2.distractorRationales[2] · U10/u10-i-preposition-1.options[2] · U10/u10-i-preposition-1.distractorRationales[2] |
| OpenRussian stress notation | она́ | U4/u4-st-teach-pronouns-3.body · U4/u4-i-pronoun-она.promptLetter · U4/ex-u4-она.display · U4/ref-u4-pronouns.summary · U4/ref-u4-pronouns.detail |
| OpenRussian stress notation | они́ | U4/u4-st-teach-pronouns-3.body · U4/u4-i-pronoun-они.promptLetter · U4/u4-i-type-знать-они.prompt · U4/u4-i-type-знать-они.feedback · U4/ex-u4-они.display · U4/ref-u4-pronouns.summary · U4/ref-u4-pronouns.detail |
| OpenRussian stress notation | оно́ | U4/u4-st-teach-pronouns-3.body · U4/u4-i-pronoun-оно.promptLetter · U4/ex-u4-оно.display · U4/ref-u4-pronouns.summary · U4/ref-u4-pronouns.detail |
| OpenRussian stress notation | отку́да | U5/u5-i-type-otkuda.answer · U5/u5-i-type-otkuda.feedback · U5/u5-i-type-otkuda.acceptedAnswers[0] |
| OpenRussian stress notation | отойти́ | U20/binder-u20-motion.modelAnswer · U20/u20-st-teach-forms.body · U20/u20-st-rem-motion.body · U20/u20-i-type-otoshel.promptLetter |
| OpenRussian stress notation | пальто́ | U5/u5-st-teach-indeclinable-2.body · U5/u5-st-rem-indeclinable.body · U5/ex-u5-indecl-пальто.display · U5/ref-u5-indeclinable.detail |
| OpenRussian stress notation | пе́рвый | U17/binder-u17-counts.prompt · U17/binder-u17-counts.modelAnswer · U17/u17-st-teach-ordinals-1.body · U17/u17-st-teach-ordinals-3.body · U17/u17-g-ordinals-0.answer · U17/u17-g-ordinals-0.options[0] · U17/u17-i-ordinals-1.promptLetter · U17/u17-i-ordinals-2.promptLetter · U17/u17-i-type-pervyi.answer · U17/u17-i-type-pervyi.acceptedAnswers[0] · U17/ex-u17-ordinals-0.display · U17/ref-u17-ordinals-counts.detail |
| OpenRussian stress notation | пи́шет | U4/u4-st-teach-present-писать.body · U4/u4-st-rem-present.body · U4/u4-i-verb-писать-вы.options[3] · U4/u4-g-present-писать-я.options[3] |
| OpenRussian stress notation | пи́шете | U4/u4-st-teach-present-писать.body · U4/u4-st-rem-present.body · U4/u4-i-verb-писать-вы.answer · U4/u4-i-verb-писать-вы.feedback · U4/u4-i-verb-писать-вы.options[0] · U4/u4-g-present-писать-я.feedback · U4/u4-g-present-писать-я.options[0] · U4/ex-u4-present-писать-вы.display |
| OpenRussian stress notation | пи́шешь | U4/u4-st-teach-present-писать.body · U4/u4-st-rem-present.body · U4/u4-i-verb-писать-вы.options[2] · U4/u4-g-present-писать-я.options[2] |
| OpenRussian stress notation | писа́ть | U4/u4-st-teach-present-7.body · U4/u4-st-teach-present-писать.body · U4/u4-st-rem-present.body · U4/u4-st-rem-present.body · U4/u4-st-teach-stress-1.body · U4/u4-i-verb-писать-вы.promptLetter · U4/u4-i-stress-2114b12f.promptLetter · U4/u4-g-present-писать-я.promptLetter · U4/ex-u4-stress-2114b12f.display |
| OpenRussian stress notation | письме́ | U5/binder-u5-questions.prompt · U5/u5-st-teach-prepositional-6.body · U5/u5-i-prep-field-письмо.answer · U5/u5-i-prep-field-письмо.feedback · U5/u5-i-prep-field-письмо.options[1] · U5/ref-u5-prepositional.detail |
| OpenRussian stress notation | письмо́ | U3/u3-st-teach-gender-4.body · U3/u3-st-rem-gender.body · U5/binder-u5-questions.prompt · U5/u5-st-teach-prepositional-6.body · U5/u5-i-prep-field-письмо.promptLetter · U5/u5-i-prep-field-письмо.options[0] · U3/u3-g-type-письмо.answer · U3/u3-g-type-письмо.feedback · U3/u3-g-type-письмо.acceptedAnswers[0] · U3/ex-u3-письмо.display · U3/ref-u3-gender.detail · U5/ref-u5-prepositional.detail |
| OpenRussian stress notation | пишу́ | U4/u4-st-teach-present-писать.body · U4/u4-st-rem-present.body · U4/u4-i-verb-писать-вы.options[1] · U4/u4-g-present-писать-я.answer · U4/u4-g-present-писать-я.feedback · U4/u4-g-present-писать-я.options[1] |
| OpenRussian stress notation | поговори́ть | U14/u14-st-teach-future-aspect-4.body · U14/u14-st-rem-future-aspect.body · U14/u14-i-type-pogovoryu.promptLetter · U14/ex-or-u14-future-aspect-4.display |
| OpenRussian stress notation | поговорю́ | U14/u14-st-teach-future-aspect-4.body · U14/u14-st-rem-future-aspect.body · U14/u14-i-type-pogovoryu.answer · U14/u14-i-type-pogovoryu.acceptedAnswers[0] · U14/ex-or-u14-future-aspect-5.display |
| OpenRussian stress notation | пожа́луйста | U3/u3-st-teach-phrases-1.body · U3/u3-i-phrase-пожалуйста.promptLetter · U3/ex-u3-phrase-пожалуйста.display |
| OpenRussian stress notation | пойти́ | U20/binder-u20-motion.modelAnswer · U20/u20-st-teach-forms.body · U20/u20-st-rem-motion.body · U20/u20-i-type-poshel.promptLetter |
| OpenRussian stress notation | понима́ешь | U4/u4-i-type-понимать-ты.answer · U4/u4-i-type-понимать-ты.feedback · U4/u4-i-type-понимать-ты.acceptedAnswers[0] |
| OpenRussian stress notation | понима́ть | U4/u4-st-teach-present-5.body · U4/u4-st-rem-present.body · U4/u4-i-type-понимать-ты.promptLetter |
| OpenRussian stress notation | порабо́тать | U14/u14-st-teach-future-aspect-4.body · U14/u14-st-rem-future-aspect.body · U14/u14-i-type-porabotayu.promptLetter · U14/ex-or-u14-future-aspect-6.display |
| OpenRussian stress notation | прочита́л | U11/u11-st-teach-past-aspect-1.body · U11/u11-st-teach-past-aspect-2.body · U11/u11-st-teach-past-aspect-3.body · U11/u11-st-teach-past-aspect-4.body · U11/u11-st-rem-past-aspect.body · U11/u11-st-rem-past-aspect.body · U11/u11-st-rem-past-aspect.body · U11/u11-st-rem-past-aspect.body · U13/binder-u13-aspect.modelAnswer · U13/u13-st-teach-past-aspect-5.body · U13/u13-st-rem-past-aspect.body · U11/u11-g-past-aspect-0.promptLetter · U11/u11-g-past-aspect-0.feedback · U11/u11-i-past-aspect-1.answer · U11/u11-i-past-aspect-1.feedback · U11/u11-i-past-aspect-1.options[0] · U11/u11-i-past-aspect-2.promptLetter · U11/u11-i-past-aspect-2.feedback · U11/u11-i-type-prochital.answer · U11/u11-i-type-prochital.acceptedAnswers[0] · U11/u11-i-type-prochitala.promptLetter · U11/u11-i-type-prochitalo.promptLetter · U13/u13-i-type-prochital.answer · U13/u13-i-type-prochital.acceptedAnswers[0] · U11/ex-or-u11-past-aspect-2.display · U13/ex-or-u13-past-aspect-8.display · U13/ref-u13-past-aspect.detail |
| OpenRussian stress notation | прочита́ла | U11/u11-st-teach-past-aspect-1.body · U11/u11-st-teach-past-aspect-2.body · U11/u11-st-teach-past-aspect-3.body · U11/u11-st-teach-past-aspect-4.body · U11/u11-st-rem-past-aspect.body · U11/u11-st-rem-past-aspect.body · U11/u11-st-rem-past-aspect.body · U11/u11-st-rem-past-aspect.body · U13/binder-u13-aspect.modelAnswer · U13/u13-st-teach-past-aspect-5.body · U13/u13-st-rem-past-aspect.body · U11/u11-g-past-aspect-0.options[1] · U11/u11-g-past-aspect-0.distractorRationales[1] · U11/u11-i-past-aspect-1.options[1] · U11/u11-i-past-aspect-1.distractorRationales[1] · U11/u11-i-past-aspect-2.answer · U11/u11-i-past-aspect-2.feedback · U11/u11-i-past-aspect-2.options[0] · U11/u11-i-type-prochitala.answer · U11/u11-i-type-prochitala.acceptedAnswers[0] · U13/u13-i-type-prochitala.answer · U13/u13-i-type-prochitala.acceptedAnswers[0] · U11/ex-or-u11-past-aspect-3.display · U13/ex-or-u13-past-aspect-9.display · U13/ref-u13-past-aspect.detail |
| OpenRussian stress notation | прочита́ло | U11/u11-st-teach-past-aspect-1.body · U11/u11-st-teach-past-aspect-2.body · U11/u11-st-teach-past-aspect-3.body · U11/u11-st-teach-past-aspect-4.body · U11/u11-st-rem-past-aspect.body · U11/u11-st-rem-past-aspect.body · U11/u11-st-rem-past-aspect.body · U11/u11-st-rem-past-aspect.body · U13/binder-u13-aspect.modelAnswer · U13/u13-st-teach-past-aspect-5.body · U13/u13-st-rem-past-aspect.body · U11/u11-g-past-aspect-0.answer · U11/u11-g-past-aspect-0.feedback · U11/u11-g-past-aspect-0.options[0] · U11/u11-i-past-aspect-1.promptLetter · U11/u11-i-past-aspect-1.feedback · U11/u11-i-past-aspect-2.options[1] · U11/u11-i-past-aspect-2.distractorRationales[1] · U11/u11-i-type-prochital.promptLetter · U11/u11-i-type-prochitalo.answer · U11/u11-i-type-prochitalo.acceptedAnswers[0] · U13/u13-i-type-prochitalo.answer · U13/u13-i-type-prochitalo.acceptedAnswers[0] · U11/ex-or-u11-past-aspect-4.display · U13/ex-or-u13-past-aspect-10.display · U13/ref-u13-past-aspect.detail |
| OpenRussian stress notation | прочита́ть | U13/u13-st-teach-past-aspect-5.body · U13/u13-st-rem-past-aspect.body · U13/u13-i-type-prochital.promptLetter · U13/u13-i-type-prochitala.promptLetter · U13/u13-i-type-prochitalo.promptLetter · U13/ex-or-u13-past-aspect-7.display · U13/ref-u13-past-aspect.detail |
| OpenRussian stress notation | ра́дио | U5/u5-st-teach-indeclinable-1.body · U5/u5-st-rem-indeclinable.body · U5/u5-i-indecl-радио.promptLetter · U5/u5-i-indecl-радио.feedback · U5/ex-u5-indecl-радио.display · U5/ref-u5-indeclinable.detail |
| OpenRussian stress notation | рабо́та | U3/u3-st-teach-gender-3.body · U3/u3-st-rem-gender.body · U3/u3-i-type-работа.answer · U3/u3-i-type-работа.feedback · U3/u3-i-type-работа.acceptedAnswers[0] · U3/ex-u3-работа.display · U3/ref-u3-gender.detail |
| OpenRussian stress notation | рабо́таем | U4/u4-i-type-работать-мы.answer · U4/u4-i-type-работать-мы.feedback · U4/u4-i-type-работать-мы.acceptedAnswers[0] |
| OpenRussian stress notation | рабо́тать | U4/u4-st-teach-present-5.body · U4/u4-st-rem-present.body · U4/u4-i-type-работать-мы.promptLetter · U4/ex-u4-verb-работать.display |
| OpenRussian stress notation | сде́лай | U15/binder-u15-imperative.modelAnswer · U15/u15-st-teach-aspect-consolidate-4.body · U15/u15-st-rem-aspect-consolidate.body · U15/u15-i-type-sdelai.answer · U15/u15-i-type-sdelai.acceptedAnswers[0] · U15/ex-or-u15-aspect-consolidate-6.display · U15/ref-u15-imperative-aspect.detail |
| OpenRussian stress notation | сде́лайте | U15/binder-u15-imperative.modelAnswer · U15/u15-st-teach-aspect-consolidate-4.body · U15/u15-st-rem-aspect-consolidate.body · U15/u15-i-type-sdelaite.answer · U15/u15-i-type-sdelaite.acceptedAnswers[0] · U15/ex-or-u15-aspect-consolidate-7.display · U15/ref-u15-imperative-aspect.detail |
| OpenRussian stress notation | сестра́ | U6/u6-st-teach-possessive-3.body · U6/u6-st-teach-possessive-3.body · U6/u6-st-rem-possessive.body · U6/u6-st-rem-possessive.body |
| OpenRussian stress notation | сестру́ | U6/u6-st-teach-possessive-3.body · U6/u6-st-rem-possessive.body |
| OpenRussian stress notation | си́нее | U7/u7-i-default-3.options[2] · U7/u7-i-default-3.distractorRationales[2] · U7/u7-g-endings-0.options[1] · U7/u7-g-endings-0.distractorRationales[1] |
| OpenRussian stress notation | си́ние | U7/u7-g-endings-0.options[2] · U7/u7-g-endings-0.distractorRationales[2] |
| OpenRussian stress notation | си́ний | U7/u7-st-teach-default-5.body · U7/u7-i-default-3.answer · U7/u7-i-default-3.feedback · U7/u7-i-default-3.options[0] · U7/ex-or-u7-default-6.display |
| OpenRussian stress notation | си́нюю | U7/u7-g-endings-0.answer · U7/u7-g-endings-0.feedback · U7/u7-g-endings-0.options[0] |
| OpenRussian stress notation | си́няя | U7/u7-st-teach-default-5.body · U8/u8-st-teach-agreement-6.body · U8/u8-st-rem-agreement.body · U7/u7-i-default-3.promptLetter · U7/u7-i-default-3.feedback · U7/u7-i-default-3.options[1] · U7/u7-i-default-3.distractorRationales[1] · U7/u7-g-endings-0.promptLetter · U7/u7-g-endings-0.feedback · U8/u8-i-agreement-3.options[2] · U8/u8-i-agreement-3.distractorRationales[2] · U7/ex-or-u7-default-7.display |
| OpenRussian stress notation | скажи́ | U15/binder-u15-imperative.modelAnswer · U15/u15-st-teach-say-request-1.body · U15/u15-st-teach-say-request-1.body · U15/u15-st-rem-say-request.body · U15/u15-st-rem-say-request.body · U15/u15-g-say-request-0.promptLetter · U15/u15-i-say-request-2.answer · U15/u15-i-say-request-2.feedback · U15/u15-i-say-request-2.options[0] · U15/u15-i-type-skazhi.answer · U15/u15-i-type-skazhi.acceptedAnswers[0] · U15/ex-or-u15-say-request-0.display · U15/ref-u15-imperative.detail |
| OpenRussian stress notation | скажи́те | U15/binder-u15-imperative.modelAnswer · U15/u15-st-teach-say-request-1.body · U15/u15-st-teach-say-request-1.body · U15/u15-st-rem-say-request.body · U15/u15-st-rem-say-request.body · U15/u15-g-say-request-0.answer · U15/u15-g-say-request-0.feedback · U15/u15-g-say-request-0.options[0] · U15/u15-i-say-request-2.promptLetter · U15/u15-i-type-skazhite.answer · U15/u15-i-type-skazhite.acceptedAnswers[0] · U15/ex-or-u15-say-request-1.display · U15/ref-u15-imperative.detail |
| OpenRussian stress notation | сказа́ть | U15/u15-st-teach-say-request-1.body · U15/u15-st-teach-say-request-2.body · U15/u15-st-teach-say-request-3.body · U15/u15-g-say-request-0.feedback · U15/u15-g-say-request-0.options[1] · U15/u15-g-say-request-0.distractorRationales[1] · U15/u15-i-say-request-2.feedback · U15/u15-i-say-request-2.options[1] · U15/u15-i-say-request-2.distractorRationales[1] · U15/u15-i-type-skazhi.promptLetter · U15/u15-i-type-skazhite.promptLetter · U15/ex-or-u15-say-request-2.display |
| OpenRussian stress notation | ско́лько | U5/u5-i-type-skolko.answer · U5/u5-i-type-skolko.feedback · U5/u5-i-type-skolko.acceptedAnswers[0] |
| OpenRussian stress notation | сло́во | U8/binder-u8-plurals.modelAnswer · U8/u8-st-teach-plural-8.body · U8/u8-st-teach-plural-8.body · U8/u8-st-rem-plural.body · U8/u8-st-rem-plural.body · U8/u8-i-plural-5.promptLetter · U8/u8-i-plural-5.feedback · U8/u8-i-plural-5.options[1] · U8/u8-i-plural-5.distractorRationales[1] · U8/u8-i-type-slova.promptLetter · U8/ex-or-u8-plural-12.display |
| OpenRussian stress notation | сло́ву | U8/u8-i-plural-5.options[2] · U8/u8-i-plural-5.distractorRationales[2] |
| OpenRussian stress notation | слова́ | U8/binder-u8-plurals.modelAnswer · U8/u8-st-teach-plural-8.body · U8/u8-st-rem-plural.body · U8/u8-i-plural-5.answer · U8/u8-i-plural-5.feedback · U8/u8-i-plural-5.options[0] · U8/u8-i-type-slova.answer · U8/u8-i-type-slova.acceptedAnswers[0] · U8/ex-or-u8-plural-13.display |
| OpenRussian stress notation | слу́шает | U4/u4-i-type-слушать-он.answer · U4/u4-i-type-слушать-он.feedback · U4/u4-i-type-слушать-он.acceptedAnswers[0] |
| OpenRussian stress notation | слу́шаете | U4/u4-i-type-слушать-вы.answer · U4/u4-i-type-слушать-вы.feedback · U4/u4-i-type-слушать-вы.acceptedAnswers[0] |
| OpenRussian stress notation | слу́шать | U4/u4-st-teach-present-5.body · U4/u4-st-rem-present.body · U4/u4-i-type-слушать-он.promptLetter · U4/u4-i-type-слушать-вы.promptLetter |
| OpenRussian stress notation | смотре́ть | U4/u4-st-teach-present-6.body · U4/u4-st-rem-present.body |
| OpenRussian stress notation | спаси́бо | U3/u3-st-teach-phrases-1.body · U3/u3-i-phrase-спасибо.promptLetter · U3/ex-u3-phrase-спасибо.display |
| OpenRussian stress notation | сто́л | U6/u6-st-teach-animacy-1.body · U6/u6-st-rem-animacy.body · U8/binder-u8-plurals.modelAnswer · U8/u8-st-teach-plural-1.body · U8/u8-st-rem-plural.body · U12/u12-st-teach-dative-3.body · U12/u12-st-teach-dative-4.body · U12/u12-st-rem-dative.body · U12/u12-st-rem-dative.body · U12/u12-st-teach-prep-plural-3.body · U12/u12-st-teach-prep-plural-4.body · U12/u12-st-rem-prep-plural.body · U12/u12-st-rem-prep-plural.body · U16/binder-u16-instrumental.modelAnswer · U16/u16-st-teach-inst-sg-1.body · U16/u16-st-teach-inst-sg-2.body · U16/u16-st-rem-inst-sg.body · U16/u16-st-rem-inst-sg.body · U16/u16-st-teach-inst-pl-6.body · U16/u16-st-rem-inst-pl.body · U8/u8-g-plural-0.promptLetter · U8/u8-g-plural-0.feedback · U8/u8-g-plural-0.options[1] · U8/u8-g-plural-0.distractorRationales[1] · U12/u12-i-dative-1.promptLetter · U12/u12-i-dative-1.feedback · U16/u16-g-inst-sg-0.promptLetter · U16/u16-i-inst-pl-2.promptLetter · U12/u12-i-type-stolu.promptLetter · U16/u16-i-type-stolom.promptLetter · U16/u16-i-type-stolami.promptLetter · U6/ex-or-u6-animacy-0.display · U6/ex-or-u6-animacy-1.display · U8/ex-or-u8-plural-0.display · U12/ex-or-u12-dative-3.display · U16/ex-or-u16-inst-sg-0.display · U16/ex-or-u16-inst-pl-8.display · U12/ref-u12-dative-prepositional.detail · U16/ref-u16-instrumental-forms.detail · U16/ref-u16-instrumental-forms.detail |
| OpenRussian stress notation | стола́ | U9/u9-st-teach-quantity-9.body · U9/u9-st-rem-quantity.body · U9/ex-or-u9-quantity-15.display |
| OpenRussian stress notation | стола́м | U16/u16-st-teach-inst-pl-7.body · U16/u16-st-rem-inst-pl.body · U16/u16-i-inst-pl-2.options[1] · U16/u16-i-inst-pl-2.distractorRationales[1] · U16/ex-or-u16-inst-pl-10.display |
| OpenRussian stress notation | стола́ми | U16/binder-u16-instrumental.modelAnswer · U16/u16-st-teach-inst-pl-2.body · U16/u16-st-teach-inst-pl-6.body · U16/u16-st-teach-inst-pl-6.body · U16/u16-st-teach-inst-pl-7.body · U16/u16-st-rem-inst-pl.body · U16/u16-st-rem-inst-pl.body · U16/u16-st-rem-inst-pl.body · U16/u16-st-rem-inst-pl.body · U16/u16-i-inst-pl-2.answer · U16/u16-i-inst-pl-2.feedback · U16/u16-i-inst-pl-2.options[0] · U16/u16-i-type-stolami.answer · U16/u16-i-type-stolami.acceptedAnswers[0] · U16/ex-or-u16-inst-pl-9.display · U16/ref-u16-instrumental-forms.detail |
| OpenRussian stress notation | стола́х | U12/u12-st-teach-prep-plural-4.body · U12/u12-st-teach-prep-plural-4.body · U12/u12-st-rem-prep-plural.body · U12/u12-st-rem-prep-plural.body · U12/u12-i-prep-plural-1.answer · U12/u12-i-prep-plural-1.feedback · U12/u12-i-prep-plural-1.options[0] · U12/u12-i-type-stolakh.answer · U12/u12-i-type-stolakh.acceptedAnswers[0] · U12/ex-or-u12-prep-plural-4.display · U12/ref-u12-dative-prepositional.detail |
| OpenRussian stress notation | столе́ | U16/u16-st-teach-inst-sg-3.body · U16/u16-st-rem-inst-sg.body · U16/u16-g-inst-sg-0.options[2] · U16/u16-g-inst-sg-0.distractorRationales[2] · U16/ex-or-u16-inst-sg-3.display |
| OpenRussian stress notation | столо́в | U9/u9-st-teach-quantity-10.body · U9/u9-st-rem-quantity.body · U9/ex-or-u9-quantity-16.display |
| OpenRussian stress notation | столо́м | U16/binder-u16-instrumental.modelAnswer · U16/u16-st-teach-inst-sg-1.body · U16/u16-st-teach-inst-sg-2.body · U16/u16-st-teach-inst-sg-3.body · U16/u16-st-teach-inst-sg-4.body · U16/u16-st-rem-inst-sg.body · U16/u16-st-rem-inst-sg.body · U16/u16-st-rem-inst-sg.body · U16/u16-st-rem-inst-sg.body · U16/u16-st-teach-inst-pl-7.body · U16/u16-st-rem-inst-pl.body · U16/u16-g-inst-sg-0.answer · U16/u16-g-inst-sg-0.feedback · U16/u16-g-inst-sg-0.options[0] · U16/u16-i-inst-pl-2.options[2] · U16/u16-i-inst-pl-2.distractorRationales[2] · U16/u16-i-type-stolom.answer · U16/u16-i-type-stolom.acceptedAnswers[0] · U16/ex-or-u16-inst-sg-1.display · U16/ex-or-u16-inst-pl-11.display · U16/ref-u16-instrumental-forms.detail |
| OpenRussian stress notation | столу́ | U12/u12-st-teach-dative-4.body · U12/u12-st-teach-dative-4.body · U12/u12-st-rem-dative.body · U12/u12-st-rem-dative.body · U12/u12-st-teach-prep-plural-4.body · U12/u12-st-teach-prep-plural-4.body · U12/u12-st-rem-prep-plural.body · U12/u12-st-rem-prep-plural.body · U16/u16-st-teach-inst-sg-3.body · U16/u16-st-rem-inst-sg.body · U12/u12-i-dative-1.answer · U12/u12-i-dative-1.feedback · U12/u12-i-dative-1.options[0] · U12/u12-i-prep-plural-1.feedback · U12/u12-i-prep-plural-1.options[1] · U12/u12-i-prep-plural-1.distractorRationales[1] · U16/u16-g-inst-sg-0.options[1] · U16/u16-g-inst-sg-0.distractorRationales[1] · U12/u12-i-type-stolu.answer · U12/u12-i-type-stolu.acceptedAnswers[0] · U12/ex-or-u12-dative-4.display · U12/ex-or-u12-prep-plural-5.display · U16/ex-or-u16-inst-sg-2.display · U12/ref-u12-dative-prepositional.detail |
| OpenRussian stress notation | столы́ | U8/binder-u8-plurals.modelAnswer · U8/u8-st-teach-plural-1.body · U8/u8-st-rem-plural.body · U12/u12-st-teach-dative-4.body · U12/u12-st-teach-dative-4.body · U12/u12-st-rem-dative.body · U12/u12-st-rem-dative.body · U12/u12-st-teach-prep-plural-3.body · U12/u12-st-teach-prep-plural-3.body · U12/u12-st-rem-prep-plural.body · U12/u12-st-rem-prep-plural.body · U8/u8-g-plural-0.answer · U8/u8-g-plural-0.feedback · U8/u8-g-plural-0.options[0] · U12/u12-i-dative-1.feedback · U12/u12-i-dative-1.options[1] · U12/u12-i-dative-1.distractorRationales[1] · U12/u12-i-prep-plural-1.promptLetter · U12/u12-i-type-stolakh.promptLetter · U8/ex-or-u8-plural-1.display · U12/ex-or-u12-dative-5.display · U12/ex-or-u12-prep-plural-3.display · U12/ref-u12-dative-prepositional.detail |
| OpenRussian stress notation | стою́ | U30/u30-dictionary-teach-2.body · U30/u30-dictionary-remediate.body · U30/u30-i-dictionary-2.feedback |
| OpenRussian stress notation | стоя́л | U30/u30-dictionary-teach-2.body · U30/u30-dictionary-remediate.body · U30/u30-i-dictionary-2.feedback |
| OpenRussian stress notation | сы́н | U8/u8-st-teach-irregular-5.body · U8/u8-st-rem-irregular.body · U8/u8-i-irregular-3.promptLetter · U8/u8-i-irregular-3.feedback · U8/u8-i-irregular-3.options[1] · U8/u8-i-irregular-3.distractorRationales[1] · U8/u8-i-type-synovya.promptLetter · U8/ex-or-u8-irregular-7.display |
| OpenRussian stress notation | сы́ну | U8/u8-i-irregular-3.options[2] · U8/u8-i-irregular-3.distractorRationales[2] |
| OpenRussian stress notation | сыновья́ | U8/u8-st-teach-irregular-6.body · U8/u8-st-rem-irregular.body · U8/u8-i-irregular-3.answer · U8/u8-i-irregular-3.feedback · U8/u8-i-irregular-3.options[0] · U8/u8-i-type-synovya.answer · U8/u8-i-type-synovya.acceptedAnswers[0] · U8/ex-or-u8-irregular-8.display |
| OpenRussian stress notation | такси́ | U5/u5-st-teach-indeclinable-1.body · U5/u5-st-rem-indeclinable.body · U5/u5-i-indecl-такси.promptLetter · U5/u5-i-indecl-такси.feedback · U5/ex-u5-indecl-такси.display · U5/ref-u5-indeclinable.detail |
| OpenRussian stress notation | тво́й | U6/u6-st-teach-possessive-2.body · U6/u6-st-teach-possessive-6.body · U6/u6-st-rem-possessive.body · U6/u6-st-rem-possessive.body · U6/u6-i-possessive-3.promptLetter · U6/u6-i-possessive-3.feedback · U6/u6-i-possessive-3.options[1] · U6/u6-i-possessive-3.distractorRationales[1] · U6/u6-i-type-tvoy-neuter.promptLetter · U6/ex-or-u6-possessive-8.display |
| OpenRussian stress notation | твои́ | U6/u6-i-possessive-3.options[2] |
| OpenRussian stress notation | твоя́ | U6/u6-st-teach-possessive-6.body · U6/u6-st-teach-possessive-6.body · U6/u6-st-rem-possessive.body · U6/u6-st-rem-possessive.body · U6/u6-i-possessive-3.answer · U6/u6-i-possessive-3.feedback · U6/u6-i-possessive-3.options[0] · U6/ex-or-u6-possessive-9.display |
| OpenRussian stress notation | учи́лась | U11/u11-st-teach-reflexive-5.body · U11/u11-st-rem-reflexive.body · U11/u11-i-reflexive-2.answer · U11/u11-i-reflexive-2.options[0] · U11/u11-i-type-uchilsya.promptLetter · U11/u11-i-type-uchilas.answer · U11/u11-i-type-uchilas.acceptedAnswers[0] · U11/ex-or-u11-reflexive-7.display |
| OpenRussian stress notation | учи́лись | U11/u11-st-teach-reflexive-6.body · U11/u11-st-rem-reflexive.body · U11/u11-i-reflexive-2.options[1] · U11/u11-i-reflexive-2.distractorRationales[1] · U11/ex-or-u11-reflexive-8.display |
| OpenRussian stress notation | учи́лся | U11/u11-st-teach-reflexive-5.body · U11/u11-st-rem-reflexive.body · U11/u11-i-reflexive-2.promptLetter · U11/u11-i-type-uchilsya.answer · U11/u11-i-type-uchilsya.acceptedAnswers[0] · U11/u11-i-type-uchilas.promptLetter · U11/ex-or-u11-reflexive-6.display · U11/ref-u11-reflexive.detail |
| OpenRussian stress notation | учи́тель | U3/u3-st-teach-gender-2.body · U3/u3-st-rem-gender.body · U6/u6-st-teach-animacy-5.body · U6/u6-st-rem-animacy.body · U6/u6-i-animacy-1.promptLetter · U6/u6-i-animacy-1.feedback · U6/u6-i-animacy-1.options[1] · U6/u6-i-animacy-1.distractorRationales[1] · U3/u3-i-gender-учитель.promptLetter · U6/ex-or-u6-animacy-6.display · U3/ex-u3-учитель.display · U3/ref-u3-gender.detail |
| OpenRussian stress notation | учи́телю | U6/u6-i-animacy-1.options[2] |
| OpenRussian stress notation | учи́теля | U6/u6-st-teach-animacy-5.body · U6/u6-st-rem-animacy.body · U6/u6-i-animacy-1.answer · U6/u6-i-animacy-1.feedback · U6/u6-i-animacy-1.options[0] · U6/ex-or-u6-animacy-7.display |
| OpenRussian stress notation | хоро́шая | U7/u7-st-teach-default-4.body · U7/u7-st-teach-spelling-3.body · U7/u7-st-teach-spelling-3.body · U7/u7-st-rem-spelling.body · U7/u7-st-rem-spelling.body · U12/u12-st-teach-spelling-3.body · U12/u12-st-teach-spelling-3.body · U12/u12-st-rem-spelling.body · U12/u12-st-rem-spelling.body · U16/u16-st-teach-inst-adj-4.body · U16/u16-st-rem-inst-adj.body · U7/u7-i-default-2.promptLetter · U7/u7-i-default-2.feedback · U7/u7-i-default-2.options[1] · U7/u7-i-default-2.distractorRationales[1] · U7/u7-i-spelling-1.options[2] · U7/u7-i-spelling-1.distractorRationales[2] · U7/u7-i-spelling-3.promptLetter · U7/u7-i-spelling-3.feedback · U7/u7-i-place-2.options[2] · U7/u7-i-place-2.distractorRationales[2] · U7/u7-i-place-3.options[2] · U7/u7-i-place-3.distractorRationales[2] · U8/u8-g-spelling-0.options[2] · U8/u8-g-spelling-0.distractorRationales[2] · U8/u8-i-spelling-2.options[2] · U8/u8-i-spelling-2.distractorRationales[2] · U8/u8-i-spelling-4.options[2] · U8/u8-i-spelling-4.distractorRationales[2] · U12/u12-i-spelling-1.feedback · U12/u12-i-spelling-1.options[1] · U12/u12-i-spelling-1.distractorRationales[1] · U16/u16-i-inst-adj-1.options[2] · U16/u16-i-inst-adj-1.distractorRationales[2] · U16/u16-i-inst-adj-2.options[1] · U16/u16-i-inst-adj-2.distractorRationales[1] · U7/u7-i-type-khoroshaya.answer · U7/u7-i-type-khoroshaya.acceptedAnswers[0] · U7/u7-i-type-khoroshem.promptLetter · U7/ex-or-u7-default-5.display · U7/ex-or-u7-spelling-2.display · U12/ex-or-u12-spelling-2.display · U16/ex-or-u16-inst-adj-5.display |
| OpenRussian stress notation | хоро́шего | U7/u7-st-teach-spelling-3.body · U7/u7-st-rem-spelling.body · U7/u7-i-spelling-3.options[1] · U7/u7-i-spelling-3.distractorRationales[1] |
| OpenRussian stress notation | хоро́шее | U7/u7-st-teach-spelling-2.body · U7/u7-st-teach-spelling-3.body · U7/u7-st-teach-spelling-4.body · U7/u7-st-teach-spelling-4.body · U7/u7-st-rem-spelling.body · U7/u7-st-rem-spelling.body · U7/u7-st-rem-spelling.body · U7/u7-st-rem-spelling.body · U8/u8-st-teach-spelling-5.body · U8/u8-st-teach-spelling-5.body · U8/u8-st-teach-spelling-5.body · U8/u8-st-rem-spelling.body · U8/u8-st-rem-spelling.body · U8/u8-st-rem-spelling.body · U12/u12-st-teach-spelling-1.body · U12/u12-st-teach-spelling-1.body · U12/u12-st-rem-spelling.body · U12/u12-st-rem-spelling.body · U7/u7-i-default-2.options[2] · U7/u7-i-default-2.distractorRationales[2] · U7/u7-g-spelling-0.promptLetter · U7/u7-g-spelling-0.feedback · U7/u7-g-spelling-0.options[1] · U7/u7-g-spelling-0.distractorRationales[1] · U7/u7-i-spelling-1.answer · U7/u7-i-spelling-1.feedback · U7/u7-i-spelling-1.options[0] · U7/u7-i-spelling-2.promptLetter · U7/u7-i-spelling-2.feedback · U8/u8-i-spelling-2.promptLetter · U8/u8-i-spelling-2.feedback · U8/u8-i-spelling-2.options[1] · U8/u8-i-spelling-2.distractorRationales[1] · U8/u8-i-spelling-3.answer · U8/u8-i-spelling-3.feedback · U8/u8-i-spelling-3.options[0] · U8/u8-i-spelling-4.promptLetter · U8/u8-i-spelling-4.feedback · U12/u12-i-spelling-1.answer · U12/u12-i-spelling-1.feedback · U12/u12-i-spelling-1.options[0] · U7/u7-i-type-khoroshee.answer · U7/u7-i-type-khoroshee.acceptedAnswers[0] · U7/ex-or-u7-spelling-3.display · U8/ex-or-u8-spelling-6.display · U12/ex-or-u12-spelling-1.display |
| OpenRussian stress notation | хоро́шем | U7/u7-st-teach-place-5.body · U7/u7-i-place-2.answer · U7/u7-i-place-2.feedback · U7/u7-i-place-2.options[0] · U7/u7-i-place-3.promptLetter · U7/u7-i-place-3.feedback · U7/u7-i-place-3.options[1] · U7/u7-i-place-3.distractorRationales[1] · U7/u7-i-type-khoroshem.answer · U7/u7-i-type-khoroshem.acceptedAnswers[0] · U7/ex-or-u7-place-7.display |
| OpenRussian stress notation | хоро́шему | U16/u16-st-teach-inst-adj-3.body · U16/u16-st-rem-inst-adj.body · U16/u16-g-inst-adj-0.options[1] · U16/u16-g-inst-adj-0.distractorRationales[1] · U16/u16-i-inst-adj-2.promptLetter · U16/ex-or-u16-inst-adj-2.display |
| OpenRussian stress notation | хоро́шие | U7/u7-st-teach-spelling-2.body · U7/u7-st-teach-spelling-3.body · U7/u7-st-teach-spelling-4.body · U7/u7-st-teach-spelling-4.body · U7/u7-st-rem-spelling.body · U7/u7-st-rem-spelling.body · U7/u7-st-rem-spelling.body · U7/u7-st-rem-spelling.body · U8/u8-st-teach-spelling-2.body · U8/u8-st-teach-spelling-5.body · U8/u8-st-teach-spelling-5.body · U8/u8-st-teach-spelling-5.body · U8/u8-st-rem-spelling.body · U8/u8-st-rem-spelling.body · U8/u8-st-rem-spelling.body · U8/u8-st-rem-spelling.body · U16/u16-st-teach-inst-adj-3.body · U16/u16-st-rem-inst-adj.body · U7/u7-g-spelling-0.answer · U7/u7-g-spelling-0.feedback · U7/u7-g-spelling-0.options[0] · U7/u7-i-spelling-1.promptLetter · U7/u7-i-spelling-1.feedback · U7/u7-i-spelling-1.options[1] · U7/u7-i-spelling-1.distractorRationales[1] · U7/u7-i-spelling-2.options[1] · U7/u7-i-spelling-2.distractorRationales[1] · U7/u7-i-spelling-3.options[2] · U7/u7-i-spelling-3.distractorRationales[2] · U8/u8-g-spelling-0.answer · U8/u8-g-spelling-0.feedback · U8/u8-g-spelling-0.options[0] · U8/u8-i-spelling-2.answer · U8/u8-i-spelling-2.feedback · U8/u8-i-spelling-2.options[0] · U8/u8-i-spelling-3.promptLetter · U8/u8-i-spelling-3.feedback · U8/u8-i-spelling-3.options[1] · U8/u8-i-spelling-3.distractorRationales[1] · U8/u8-i-spelling-4.options[1] · U8/u8-i-spelling-4.distractorRationales[1] · U16/u16-i-inst-adj-1.promptLetter · U16/u16-i-inst-adj-2.options[2] · U16/u16-i-inst-adj-2.distractorRationales[2] · U7/u7-i-type-khoroshie.answer · U7/u7-i-type-khoroshie.acceptedAnswers[0] · U7/ex-or-u7-spelling-4.display · U8/ex-or-u8-spelling-2.display · U16/ex-or-u16-inst-adj-3.display |
| OpenRussian stress notation | хоро́ший | U7/u7-st-teach-default-4.body · U7/u7-st-teach-spelling-1.body · U7/u7-st-teach-spelling-4.body · U7/u7-st-rem-spelling.body · U7/u7-st-rem-spelling.body · U7/u7-st-teach-place-5.body · U8/u8-st-teach-spelling-1.body · U8/u8-st-teach-spelling-5.body · U8/u8-st-rem-spelling.body · U8/u8-st-rem-spelling.body · U10/u10-st-teach-adjective-5.body · U10/u10-st-rem-adjective.body · U12/u12-st-teach-spelling-1.body · U12/u12-st-teach-spelling-1.body · U12/u12-st-teach-spelling-3.body · U12/u12-st-rem-spelling.body · U12/u12-st-rem-spelling.body · U12/u12-st-rem-spelling.body · U16/binder-u16-instrumental.prompt · U16/binder-u16-instrumental.modelAnswer · U16/u16-st-teach-inst-adj-1.body · U16/u16-st-rem-inst-adj.body · U7/u7-i-default-2.answer · U7/u7-i-default-2.feedback · U7/u7-i-default-2.options[0] · U7/u7-i-spelling-2.answer · U7/u7-i-spelling-2.feedback · U7/u7-i-spelling-2.options[0] · U7/u7-i-place-2.promptLetter · U7/u7-i-place-2.feedback · U7/u7-i-place-2.options[1] · U7/u7-i-place-2.distractorRationales[1] · U7/u7-i-place-3.answer · U7/u7-i-place-3.feedback · U7/u7-i-place-3.options[0] · U8/u8-g-spelling-0.promptLetter · U8/u8-g-spelling-0.feedback · U8/u8-g-spelling-0.options[1] · U8/u8-g-spelling-0.distractorRationales[1] · U8/u8-i-spelling-3.options[2] · U8/u8-i-spelling-3.distractorRationales[2] · U8/u8-i-spelling-4.answer · U8/u8-i-spelling-4.feedback · U8/u8-i-spelling-4.options[0] · U10/u10-i-adjective-1.answer · U10/u10-i-adjective-1.feedback · U10/u10-i-adjective-1.options[0] · U10/u10-i-adjective-3.promptLetter · U10/u10-i-adjective-3.feedback · U12/u12-i-spelling-1.promptLetter · U16/u16-g-inst-adj-0.promptLetter · U7/u7-i-type-khoroshaya.promptLetter · U7/u7-i-type-khoroshee.promptLetter · U7/u7-i-type-khoroshie.promptLetter · U10/u10-i-type-khoroshego.promptLetter · U16/u16-i-type-khoroshim.promptLetter · U16/u16-i-type-khoroshimi.promptLetter · U7/ex-or-u7-default-4.display · U7/ex-or-u7-spelling-1.display · U7/ex-or-u7-place-6.display · U8/ex-or-u8-spelling-1.display · U10/ex-or-u10-adjective-7.display · U12/ex-or-u12-spelling-0.display · U16/ex-or-u16-inst-adj-0.display · U16/ref-u16-instrumental-forms.detail |
| OpenRussian stress notation | хоро́шим | U16/binder-u16-instrumental.modelAnswer · U16/u16-st-teach-inst-adj-1.body · U16/u16-st-teach-inst-adj-2.body · U16/u16-st-teach-inst-adj-3.body · U16/u16-st-teach-inst-adj-4.body · U16/u16-st-rem-inst-adj.body · U16/u16-st-rem-inst-adj.body · U16/u16-st-rem-inst-adj.body · U16/u16-st-rem-inst-adj.body · U16/u16-g-inst-adj-0.answer · U16/u16-g-inst-adj-0.feedback · U16/u16-g-inst-adj-0.options[0] · U16/u16-i-inst-adj-1.options[1] · U16/u16-i-inst-adj-1.distractorRationales[1] · U16/u16-i-inst-adj-2.answer · U16/u16-i-inst-adj-2.feedback · U16/u16-i-inst-adj-2.options[0] · U16/u16-i-type-khoroshim.answer · U16/u16-i-type-khoroshim.acceptedAnswers[0] · U16/ex-or-u16-inst-adj-1.display · U16/ref-u16-instrumental-forms.detail |
| OpenRussian stress notation | хоро́шими | U16/binder-u16-instrumental.modelAnswer · U16/u16-st-teach-inst-adj-4.body · U16/u16-st-teach-inst-adj-4.body · U16/u16-st-rem-inst-adj.body · U16/u16-st-rem-inst-adj.body · U16/u16-g-inst-adj-0.options[2] · U16/u16-g-inst-adj-0.distractorRationales[2] · U16/u16-i-inst-adj-1.answer · U16/u16-i-inst-adj-1.feedback · U16/u16-i-inst-adj-1.options[0] · U16/u16-i-type-khoroshimi.answer · U16/u16-i-type-khoroshimi.acceptedAnswers[0] · U16/ex-or-u16-inst-adj-4.display · U16/ref-u16-instrumental-forms.detail |
| OpenRussian stress notation | хоро́шую | U7/u7-st-teach-spelling-3.body · U7/u7-st-rem-spelling.body · U7/u7-i-spelling-3.answer · U7/u7-i-spelling-3.feedback · U7/u7-i-spelling-3.options[0] |
| OpenRussian stress notation | челове́к | U8/u8-st-teach-irregular-4.body · U8/u8-st-rem-irregular.body · U8/u8-i-irregular-1.promptLetter · U8/u8-i-irregular-1.feedback · U8/u8-i-irregular-1.options[1] · U8/u8-i-irregular-1.distractorRationales[1] · U8/u8-i-type-lyudi.promptLetter · U8/ex-or-u8-irregular-5.display |
| OpenRussian stress notation | челове́ку | U8/u8-i-irregular-1.options[2] · U8/u8-i-irregular-1.distractorRationales[2] |
| OpenRussian stress notation | чита́ем | U4/u4-st-teach-present-3.body · U4/u4-st-rem-type-present.body · U4/u4-st-rem-present.body · U4/u4-i-verb-читать-ты.options[3] · U4/u4-i-type-работать-мы.feedback · U4/u4-g-type-делать-мы.feedback · U4/ref-u4-present.detail |
| OpenRussian stress notation | чита́ет | U4/u4-st-teach-present-2.body · U4/u4-st-rem-type-present.body · U4/u4-st-rem-present.body · U4/u4-i-verb-читать-ты.options[2] · U4/u4-i-type-слушать-он.feedback · U4/ref-u4-present.detail |
| OpenRussian stress notation | чита́ете | U4/u4-st-teach-present-3.body · U4/u4-st-rem-type-present.body · U4/u4-st-rem-present.body · U4/u4-i-type-слушать-вы.feedback · U4/ref-u4-present.detail |
| OpenRussian stress notation | чита́ешь | U4/u4-st-teach-present-2.body · U4/u4-st-rem-type-present.body · U4/u4-st-rem-present.body · U4/u4-i-verb-читать-ты.answer · U4/u4-i-verb-читать-ты.feedback · U4/u4-i-verb-читать-ты.options[0] · U4/u4-i-type-понимать-ты.feedback · U4/ref-u4-present.detail |
| OpenRussian stress notation | чита́й | U15/binder-u15-imperative.modelAnswer · U15/u15-st-teach-imperative-1.body · U15/u15-st-teach-imperative-contrast.body · U15/u15-st-teach-imperative-contrast.body · U15/u15-st-rem-imperative.body · U15/u15-st-rem-imperative.body · U15/u15-st-rem-imperative.body · U15/u15-g-imperative-0.promptLetter · U15/u15-i-imperative-1.answer · U15/u15-i-imperative-1.feedback · U15/u15-i-imperative-1.options[0] · U15/u15-i-imperative-2.feedback · U15/u15-i-imperative-2.options[1] · U15/u15-i-imperative-2.distractorRationales[1] · U15/u15-i-type-chitai.answer · U15/u15-i-type-chitai.acceptedAnswers[0] · U15/ex-or-u15-imperative-0.display · U15/ref-u15-imperative.detail |
| OpenRussian stress notation | чита́йте | U15/binder-u15-imperative.modelAnswer · U15/u15-st-teach-imperative-1.body · U15/u15-st-teach-imperative-contrast.body · U15/u15-st-teach-imperative-contrast.body · U15/u15-st-rem-imperative.body · U15/u15-st-rem-imperative.body · U15/u15-st-rem-imperative.body · U15/u15-g-imperative-0.answer · U15/u15-g-imperative-0.feedback · U15/u15-g-imperative-0.options[0] · U15/u15-i-imperative-1.promptLetter · U15/u15-i-imperative-2.answer · U15/u15-i-imperative-2.feedback · U15/u15-i-imperative-2.options[0] · U15/u15-i-type-chitaite.answer · U15/u15-i-type-chitaite.acceptedAnswers[0] · U15/ex-or-u15-imperative-1.display · U15/ref-u15-imperative.detail |
| OpenRussian stress notation | чита́л | U13/binder-u13-aspect.modelAnswer · U13/u13-st-teach-past-aspect-3.body · U13/u13-st-teach-past-aspect-3.body · U13/u13-st-teach-past-aspect-4.body · U13/u13-st-rem-past-aspect.body · U13/u13-st-rem-past-aspect.body · U13/u13-st-rem-past-aspect.body · U13/u13-i-past-aspect-2.answer · U13/u13-i-past-aspect-2.feedback · U13/u13-i-past-aspect-2.options[0] · U13/u13-i-type-chital.answer · U13/u13-i-type-chital.acceptedAnswers[0] · U13/ex-or-u13-past-aspect-3.display · U13/ref-u13-past-aspect.detail |
| OpenRussian stress notation | чита́ла | U13/binder-u13-aspect.modelAnswer · U13/u13-st-teach-past-aspect-3.body · U13/u13-st-teach-past-aspect-4.body · U13/u13-st-rem-past-aspect.body · U13/u13-st-rem-past-aspect.body · U13/u13-i-past-aspect-2.feedback · U13/u13-i-past-aspect-2.options[1] · U13/u13-i-past-aspect-2.distractorRationales[1] · U13/u13-i-type-chitala.answer · U13/u13-i-type-chitala.acceptedAnswers[0] · U13/ex-or-u13-past-aspect-4.display · U13/ref-u13-past-aspect.detail |
| OpenRussian stress notation | чита́ли | U13/binder-u13-aspect.modelAnswer · U13/u13-st-teach-past-aspect-5.body · U13/u13-st-rem-past-aspect.body · U13/u13-i-type-chitali.answer · U13/u13-i-type-chitali.acceptedAnswers[0] · U13/ex-or-u13-past-aspect-6.display · U13/ref-u13-past-aspect.detail |
| OpenRussian stress notation | чита́ло | U13/binder-u13-aspect.modelAnswer · U13/u13-st-teach-past-aspect-5.body · U13/u13-st-rem-past-aspect.body · U13/u13-i-type-chitalo.answer · U13/u13-i-type-chitalo.acceptedAnswers[0] · U13/ex-or-u13-past-aspect-5.display · U13/ref-u13-past-aspect.detail |
| OpenRussian stress notation | чита́ть | U4/binder-u4-present.prompt · U4/obj-u4-present-typing.title · U4/u4-st-teach-present-2.title · U4/u4-st-teach-present-2.body · U4/u4-st-teach-present-3.title · U4/u4-st-teach-present-3.body · U4/u4-st-guided-type-present.body · U4/u4-st-rem-type-present.title · U4/u4-st-rem-type-present.body · U4/u4-st-rem-type-present.body · U4/u4-st-rem-present.body · U4/u4-st-rem-present.body · U4/u4-st-teach-stress-1.body · U13/u13-st-teach-past-aspect-3.body · U13/u13-st-teach-past-aspect-4.body · U13/u13-st-teach-past-aspect-5.body · U13/u13-st-teach-past-aspect-5.body · U13/u13-st-rem-past-aspect.body · U13/u13-st-rem-past-aspect.body · U13/u13-st-rem-past-aspect.body · U13/u13-st-rem-past-aspect.body · U15/binder-u15-imperative.modelAnswer · U15/u15-st-teach-imperative-contrast.body · U15/u15-st-teach-imperative-contrast.body · U15/u15-st-teach-imperative-3.body · U15/u15-st-rem-imperative.body · U15/u15-st-rem-imperative.body · U15/u15-st-rem-imperative.body · U4/u4-i-verb-читать-ты.promptLetter · U4/u4-i-stress-6f15e9f1.promptLetter · U13/u13-i-past-aspect-2.promptLetter · U15/u15-g-imperative-0.feedback · U15/u15-g-imperative-0.options[1] · U15/u15-g-imperative-0.distractorRationales[1] · U15/u15-i-imperative-1.feedback · U15/u15-i-imperative-1.options[1] · U15/u15-i-imperative-1.distractorRationales[1] · U15/u15-i-imperative-2.promptLetter · U4/u4-i-type-знать-я.feedback · U4/u4-i-type-знать-они.feedback · U4/u4-i-type-работать-мы.feedback · U4/u4-i-type-понимать-ты.feedback · U4/u4-i-type-слушать-он.feedback · U4/u4-i-type-слушать-вы.feedback · U4/u4-g-type-делать-мы.feedback · U13/u13-i-type-chital.promptLetter · U13/u13-i-type-chitala.promptLetter · U13/u13-i-type-chitalo.promptLetter · U13/u13-i-type-chitali.promptLetter · U15/u15-i-type-chitai.promptLetter · U15/u15-i-type-chitaite.promptLetter · U4/ex-u4-verb-читать.display · U4/ex-u4-stress-6f15e9f1.display · U13/ex-or-u13-past-aspect-2.display · U15/ex-or-u15-imperative-2.display · U4/ref-u4-present.summary · U4/ref-u4-present.detail · U4/ref-u4-present.detail · U13/ref-u13-past-aspect.detail |
| OpenRussian stress notation | чита́ю | U4/u4-st-teach-present-2.body · U4/u4-st-rem-type-present.body · U4/u4-st-rem-present.body · U4/u4-i-verb-читать-ты.options[1] · U4/u4-i-type-знать-я.feedback · U4/ref-u4-present.detail |
| OpenRussian stress notation | чита́ют | U4/u4-st-teach-present-3.body · U4/u4-st-rem-type-present.body · U4/u4-st-rem-present.body · U4/u4-i-type-знать-они.feedback · U4/ref-u4-present.detail |
| OpenRussian stress notation | шко́ла | U3/u3-st-teach-gender-3.body · U3/u3-st-rem-gender.body · U3/u3-i-type-школа.answer · U3/u3-i-type-школа.feedback · U3/u3-i-type-школа.acceptedAnswers[0] · U3/ex-u3-школа.display · U3/ref-u3-gender.detail |
| OpenRussian stress notation | э́та | U7/u7-st-teach-demonstrative-1.body · U8/u8-st-teach-agreement-5.body · U8/u8-st-teach-agreement-5.body · U8/u8-st-rem-agreement.body · U8/u8-st-rem-agreement.body · U7/u7-g-demonstrative-0.feedback · U7/u7-g-demonstrative-0.options[1] · U7/u7-g-demonstrative-0.distractorRationales[1] · U7/u7-i-demonstrative-1.promptLetter · U7/u7-i-demonstrative-1.feedback · U7/u7-i-demonstrative-1.options[1] · U7/u7-i-demonstrative-1.distractorRationales[1] · U7/u7-i-demonstrative-2.options[2] · U7/u7-i-demonstrative-2.distractorRationales[2] · U7/u7-i-demonstrative-3.answer · U7/u7-i-demonstrative-3.feedback · U7/u7-i-demonstrative-3.options[0] · U8/u8-i-agreement-2.promptLetter · U8/u8-i-agreement-2.feedback · U8/u8-i-agreement-2.options[1] · U8/u8-i-agreement-2.distractorRationales[1] · U7/u7-i-type-eta.answer · U7/u7-i-type-eta.acceptedAnswers[0] · U7/ex-or-u7-demonstrative-1.display · U8/ex-or-u8-agreement-6.display |
| OpenRussian stress notation | э́ти | U7/u7-st-teach-demonstrative-3.body · U8/u8-st-teach-agreement-5.body · U8/u8-st-teach-agreement-5.body · U8/u8-st-rem-agreement.body · U8/u8-st-rem-agreement.body · U7/u7-g-demonstrative-0.answer · U7/u7-g-demonstrative-0.feedback · U7/u7-g-demonstrative-0.options[0] · U7/u7-i-demonstrative-1.options[2] · U7/u7-i-demonstrative-1.distractorRationales[2] · U7/u7-i-demonstrative-2.answer · U7/u7-i-demonstrative-2.feedback · U7/u7-i-demonstrative-2.options[0] · U7/u7-i-demonstrative-3.options[2] · U7/u7-i-demonstrative-3.distractorRationales[2] · U8/u8-i-agreement-2.answer · U8/u8-i-agreement-2.feedback · U8/u8-i-agreement-2.options[0] · U7/u7-i-type-eti.answer · U7/u7-i-type-eti.acceptedAnswers[0] · U7/ex-or-u7-demonstrative-3.display · U8/ex-or-u8-agreement-7.display · U8/ref-u7-adjectives.detail · U7/ref-u7-adjectives.detail |
| OpenRussian stress notation | э́то | U3/u3-st-teach-phrases-2.body · U7/u7-st-teach-demonstrative-3.body · U3/u3-i-phrase-это.promptLetter · U7/u7-i-demonstrative-2.promptLetter · U7/u7-i-demonstrative-2.feedback · U7/u7-i-demonstrative-2.options[1] · U7/u7-i-demonstrative-2.distractorRationales[1] · U8/u8-i-agreement-2.options[2] · U8/u8-i-agreement-2.distractorRationales[2] · U3/ex-u3-phrase-это.display · U7/ex-or-u7-demonstrative-2.display |
| OpenRussian stress notation | э́тот | U7/u7-st-teach-demonstrative-3.body · U7/u7-i-type-eta.promptLetter · U7/u7-i-type-etu.promptLetter · U7/u7-i-type-eti.promptLetter · U8/ref-u7-adjectives.detail · U7/ref-u7-adjectives.detail |
| OpenRussian stress notation | э́ту | U7/u7-st-teach-demonstrative-4.body · U7/u7-i-demonstrative-1.answer · U7/u7-i-demonstrative-1.feedback · U7/u7-i-demonstrative-1.options[0] · U7/u7-i-demonstrative-3.promptLetter · U7/u7-i-demonstrative-3.feedback · U7/u7-i-demonstrative-3.options[1] · U7/u7-i-demonstrative-3.distractorRationales[1] · U7/u7-i-type-etu.answer · U7/u7-i-type-etu.acceptedAnswers[0] · U7/ex-or-u7-demonstrative-4.display |
| rendered markup | Затме́ние должно́ наступи́ть в три часа́ | U19/u19-st-teach-probability-1.body · U19/u19-st-rem-probability.body · U19/u19-g-probability-0.answer · U19/u19-g-probability-0.feedback · U19/u19-g-probability-0.options[0] · U19/u19-i-probability-1.promptLetter · U19/ex-u19-probability-0.display · U19/ref-u19-conditional-obligation.detail |
| rendered markup | Здравствуйте | U26/binder-u26-address-letters.modelAnswer · U26/u26-st-teach-letter-writing-1.body · U26/u26-st-teach-letter-writing-2.body · U26/u26-st-rem-letter-writing.body · U26/u26-st-rem-letter-writing.body · U26/u26-i-letter-writing-1.promptLetter · U26/u26-i-letter-writing-1.feedback · U26/u26-i-letter-writing-1.distractorRationales[1] · U26/u26-i-type-greeting.answer · U26/u26-i-type-greeting.acceptedAnswers[0] · U26/ex-u26-letter-writing-0.display · U26/ref-u26-word-order-letters.detail · U26/ref-u26-word-order-letters.detail |
| rendered markup | Концерт начинается в шесть часов | U17/u17-st-teach-quarter-hour-2.body · U17/u17-st-rem-quarter-hour.body · U17/u17-g-quarter-hour-0.promptLetter · U17/u17-g-quarter-hour-0.feedback · U17/ex-u17-quarter-hour-0.display |
| rendered markup | Мальчик отошёл от незнакомца | U20/u20-st-teach-motion-5.body · U20/u20-st-rem-motion.body · U20/u20-i-motion-4.promptLetter · U20/u20-i-motion-4.feedback |
| rendered markup | Мы будем свободны в полвторого | U17/u17-st-teach-quarter-hour-4.body · U17/u17-st-rem-quarter-hour.body · U17/ex-u17-quarter-hour-6.display |
| rendered markup | Мяч залетел на крышу дома | U20/u20-st-teach-motion-5.body · U20/u20-st-rem-motion.body · U20/ex-u20-motion-7.display |
| rendered markup | Наш рейс уезжает в половине пятого | U17/u17-st-teach-quarter-hour-4.body · U17/u17-st-rem-quarter-hour.body · U17/u17-i-quarter-hour-2.promptLetter · U17/u17-i-quarter-hour-2.feedback · U17/ex-u17-quarter-hour-2.display |
| rendered markup | Он до́лжен мне пять ты́сяч рубле́й | U19/u19-st-teach-probability-2.body · U19/u19-st-rem-probability.body |
| rendered markup | Он нам позвонил в пятнадцать минут десятого | U17/u17-st-teach-quarter-hour-3.body · U17/u17-st-rem-quarter-hour.body · U17/ex-u17-quarter-hour-5.display |
| rendered markup | Он пошёл к другу | U20/u20-st-teach-motion-4.body · U20/u20-st-rem-motion.body · U20/u20-i-motion-3.promptLetter · U20/u20-i-motion-3.feedback · U20/ex-u20-motion-4.display · U20/ref-u20-directionality.detail |
| rendered markup | Она была дома в час | U17/u17-st-teach-quarter-hour-2.body · U17/u17-st-rem-quarter-hour.body · U17/ex-u17-quarter-hour-4.display |
| rendered markup | Она обычно приходит на работу без пятнадцати девять | U17/u17-st-teach-quarter-hour-5.body · U17/u17-st-rem-quarter-hour.body · U17/ex-u17-quarter-hour-7.display |
| rendered markup | Они улетят из Владивостока через месяц | U20/u20-st-teach-motion-5.body · U20/u20-st-rem-motion.body · U20/ex-u20-motion-6.display |
| rendered markup | Передача начинается без четверти три | U17/u17-st-teach-quarter-hour-5.body · U17/u17-st-rem-quarter-hour.body · U17/u17-i-quarter-hour-3.promptLetter · U17/u17-i-quarter-hour-3.feedback · U17/ex-u17-quarter-hour-3.display |
| rendered markup | Слу́жащие должны́ во́время явля́ться на рабо́ту | U19/u19-st-teach-probability-2.body · U19/u19-st-rem-probability.body · U19/u19-g-probability-0.options[1] · U19/u19-g-probability-0.distractorRationales[1] · U19/u19-i-probability-2.promptLetter · U19/u19-i-probability-2.feedback · U19/ex-u19-probability-1.display · U19/ref-u19-conditional-obligation.detail |
| rendered markup | Уважаемый Иван Иванович | U26/binder-u26-address-letters.modelAnswer · U26/u26-st-teach-letter-writing-2.body · U26/u26-st-rem-letter-writing.body · U26/u26-i-type-respected.answer · U26/u26-i-type-respected.acceptedAnswers[0] · U26/ex-u26-letter-writing-1.display · U26/ref-u26-word-order-letters.detail |
| rendered markup | Эти женщины любят меня | U10/ref-u10-genitive.detail |
| rendered markup | Я де́лал стул | U6/u6-st-teach-animacy-6.body · U6/u6-st-rem-animacy.body · U6/u6-i-animacy-3.promptLetter · U6/ex-u6-animacy-transfer-chair.display · U6/ref-ca-cases.detail |
| rendered markup | Я люблю этих женщин | U10/ref-u10-genitive.detail |
| rendered markup | Я люблю этого кота | U6/ref-ca-cases.detail |
| rendered markup | Я люблю́ себя́ | U21/binder-u21-svoy-conjunctions.modelAnswer · U21/u21-st-teach-object-reference-1.body · U21/u21-st-teach-object-reference-2.body · U21/u21-st-teach-object-reference-3.body · U21/u21-st-rem-object-reference.body · U21/u21-st-rem-object-reference.body · U21/u21-st-rem-object-reference.body · U21/u21-g-object-reference-0.promptLetter · U21/u21-g-object-reference-0.feedback · U21/u21-g-object-reference-0.feedback · U21/u21-g-object-reference-0.feedback · U21/ex-u21-object-reference-0.display · U21/ref-u21-object-reference.detail |
| rendered markup | Я приду в четверть восьмого | U17/u17-st-teach-quarter-hour-3.body · U17/u17-st-rem-quarter-hour.body · U17/u17-i-quarter-hour-1.promptLetter · U17/u17-i-quarter-hour-1.feedback · U17/ex-u17-quarter-hour-1.display |
| rendered markup | из полу́тора рубле́й | U22/binder-u22-numerals.modelAnswer · U22/u22-st-teach-half-forms-3.body · U22/u22-st-rem-half-forms.body · U22/u22-i-half-forms-2.promptLetter · U22/u22-i-half-forms-2.feedback · U22/u22-i-half-forms-2.feedback · U22/ex-u22-half-forms-2.display · U22/ref-u22-declined.detail |
| rendered markup | к полу́тора рубля́м | U22/binder-u22-numerals.modelAnswer · U22/u22-st-teach-half-forms-3.body · U22/u22-st-rem-half-forms.body · U22/u22-i-half-forms-3.promptLetter · U22/u22-i-half-forms-3.feedback · U22/u22-i-half-forms-3.feedback · U22/ex-u22-half-forms-3.display · U22/ref-u22-declined.detail |
| rendered markup | напи́сан | U27/u27-st-teach-passive-3.body · U27/u27-st-rem-passive.body · U27/u27-i-type-short.answer · U27/u27-i-type-short.feedback · U27/u27-i-type-short.acceptedAnswers[0] · U27/ex-u27-passive-3.display |
| rendered markup | напи́санная | U27/u27-st-teach-passive-4.body · U27/u27-st-rem-passive.body · U27/u27-i-type-fem.answer · U27/u27-i-type-fem.feedback · U27/u27-i-type-fem.acceptedAnswers[0] |
| rendered markup | напи́санное | U27/u27-st-teach-passive-4.body · U27/u27-st-rem-passive.body · U27/u27-i-type-neut.answer · U27/u27-i-type-neut.feedback · U27/u27-i-type-neut.acceptedAnswers[0] |
| rendered markup | напи́санные | U27/u27-st-teach-passive-4.body · U27/u27-st-rem-passive.body · U27/u27-i-type-plur.answer · U27/u27-i-type-plur.feedback · U27/u27-i-type-plur.acceptedAnswers[0] |
| rendered markup | напи́санный | U27/u27-st-teach-passive-1.body · U27/u27-st-teach-passive-2.body · U27/u27-st-teach-passive-3.body · U27/u27-st-teach-passive-3.body · U27/u27-st-teach-passive-4.body · U27/u27-st-rem-passive.body · U27/u27-st-rem-passive.body · U27/u27-st-rem-passive.body · U27/u27-st-rem-passive.body · U27/u27-st-rem-passive.body · U27/u27-i-passive-1.promptLetter · U27/u27-i-passive-1.feedback · U27/u27-i-type-written.answer · U27/u27-i-type-written.feedback · U27/u27-i-type-written.acceptedAnswers[0] · U27/ex-u27-passive-1.display |
| rendered markup | оставля́ем | U27/u27-st-teach-present-passive-1.body · U27/u27-st-teach-present-passive-2.body · U27/u27-st-rem-present-passive.body · U27/u27-st-rem-present-passive.body · U27/u27-i-present-passive-1.promptLetter · U27/ex-u27-present-passive-1.display |
| rendered markup | полтора́ рубля́ | U22/binder-u22-numerals.modelAnswer · U22/u22-st-teach-half-forms-1.body · U22/u22-st-rem-half-forms.body · U22/u22-g-half-forms-0.promptLetter · U22/u22-g-half-forms-0.feedback · U22/u22-g-half-forms-0.feedback · U22/ex-u22-half-forms-0.display · U22/ref-u22-declined.detail |
| rendered markup | полторы́ мину́ты | U22/u22-st-teach-half-forms-1.body · U22/u22-st-rem-half-forms.body · U22/u22-i-half-forms-1.promptLetter · U22/u22-i-half-forms-1.feedback · U22/u22-i-half-forms-1.feedback · U22/ex-u22-half-forms-1.display · U22/ref-u22-declined.detail |
| rendered markup | с полу́тора рубля́ми | U22/u22-st-teach-half-forms-3.body · U22/u22-st-rem-half-forms.body |
| rendered markup | сде́ланный | U27/u27-st-teach-passive-1.body · U27/u27-st-teach-passive-1.body · U27/u27-st-teach-passive-2.body · U27/u27-st-teach-passive-3.body · U27/u27-st-rem-passive.body · U27/u27-st-rem-passive.body · U27/u27-st-rem-passive.body · U27/u27-st-rem-passive.body · U27/u27-stress-teach-1.body · U27/u27-stress-remediate.body · U27/u27-g-passive-0.promptLetter · U27/u27-g-passive-0.feedback · U27/u27-i-stress-2.options[1] · U27/u27-i-stress-2.distractorRationales[1] · U27/u27-i-stress-3.options[2] · U27/u27-i-stress-3.distractorRationales[2] · U27/u27-g-stress-past.options[2] · U27/u27-g-stress-past.distractorRationales[2] · U27/u27-i-type-done.answer · U27/u27-i-type-done.feedback · U27/u27-i-type-done.acceptedAnswers[0] · U27/ex-u27-passive-0.display |
| rendered markup | уби́тый | U27/u27-st-teach-passive-1.body · U27/u27-st-teach-passive-2.body · U27/u27-st-teach-passive-3.body · U27/u27-st-teach-passive-3.body · U27/u27-st-rem-passive.body · U27/u27-st-rem-passive.body · U27/u27-st-rem-passive.body · U27/u27-st-rem-passive.body · U27/u27-i-passive-2.promptLetter · U27/u27-i-passive-2.feedback · U27/u27-i-type-killed.answer · U27/u27-i-type-killed.feedback · U27/u27-i-type-killed.acceptedAnswers[0] · U27/ex-u27-passive-2.display |
| rendered markup | что он был англича́нином | U13/u13-i-tense-keep-2.feedback · U13/u13-i-tense-keep-2.options[1] · U13/u13-i-tense-keep-2.distractorRationales[1] · U13/ex-u13-reported-3.display |

#### Accepted keys with a display-encoding difference

| Item | Accepted text | Source record | Encoding |
|---|---|---|---|
| u2-g-type-castle | за́мок | prov-u2-key-castle | OpenRussian stress notation |
| u3-i-type-вода | вода́ | prov-u3-key-вода | OpenRussian stress notation |
| u3-i-type-работа | рабо́та | prov-u3-key-работа | OpenRussian stress notation |
| u3-i-type-книга | кни́га | prov-u3-key-книга | OpenRussian stress notation |
| u3-i-type-школа | шко́ла | prov-u3-key-школа | OpenRussian stress notation |
| u3-i-type-окно | окно́ | prov-u3-key-окно | OpenRussian stress notation |
| u3-i-type-молоко | молоко́ | prov-u3-key-молоко | OpenRussian stress notation |
| u3-g-type-письмо | письмо́ | prov-u3-key-письмо | OpenRussian stress notation |
| u4-i-type-знать-я | зна́ю | prov-u4-key-знать-я | OpenRussian stress notation |
| u4-i-type-знать-они | зна́ют | prov-u4-key-знать-они | OpenRussian stress notation |
| u4-i-type-работать-мы | рабо́таем | prov-u4-key-работать-мы | OpenRussian stress notation |
| u4-i-type-понимать-ты | понима́ешь | prov-u4-key-понимать-ты | OpenRussian stress notation |
| u4-i-type-слушать-он | слу́шает | prov-u4-key-слушать-он | OpenRussian stress notation |
| u4-i-type-слушать-вы | слу́шаете | prov-u4-key-слушать-вы | OpenRussian stress notation |
| u4-g-type-делать-мы | де́лаем | prov-u4-key-делать-мы | OpenRussian stress notation |
| u5-i-type-kuda | куда́ | prov-u5-key-kuda-stressed | OpenRussian stress notation |
| u5-i-type-otkuda | отку́да | prov-u5-key-otkuda-stressed | OpenRussian stress notation |
| u5-i-type-skolko | ско́лько | prov-u5-key-skolko-stressed | OpenRussian stress notation |
| u5-i-type-kakoy | како́й | prov-u5-key-kakoy-stressed | OpenRussian stress notation |
| u6-i-type-moy-plural | мои́ | prov-ex-or-u6-possessive-7 | OpenRussian stress notation |
| u6-i-type-kniga-acc | кни́гу | prov-ex-or-u6-feminine-1 | OpenRussian stress notation |
| u6-i-type-zhenshchina-acc | же́нщину | prov-ex-or-u6-feminine-5 | OpenRussian stress notation |
| u7-i-type-novaya | но́вая | prov-ex-or-u7-default-1 | OpenRussian stress notation |
| u7-i-type-novoe | но́вое | prov-ex-or-u7-endings-9 | OpenRussian stress notation |
| u7-i-type-novye | но́вые | prov-ex-or-u7-endings-10 | OpenRussian stress notation |
| u7-i-type-novogo | но́вого | prov-ex-or-u7-objectadj-5 | OpenRussian stress notation |
| u7-i-type-novuyu | но́вую | prov-ex-or-u7-objectadj-6 | OpenRussian stress notation |
| u7-i-type-novom | но́вом | prov-ex-or-u7-place-4 | OpenRussian stress notation |
| u7-i-type-khoroshaya | хоро́шая | prov-ex-or-u7-spelling-2 | OpenRussian stress notation |
| u7-i-type-khoroshee | хоро́шее | prov-ex-or-u7-spelling-3 | OpenRussian stress notation |
| u7-i-type-khoroshie | хоро́шие | prov-ex-or-u7-spelling-4 | OpenRussian stress notation |
| u7-i-type-khoroshem | хоро́шем | prov-ex-or-u7-place-7 | OpenRussian stress notation |
| u7-i-type-kakaya | кака́я | prov-ex-or-u7-question-1 | OpenRussian stress notation |
| u7-i-type-kakoe | како́е | prov-ex-or-u7-question-2 | OpenRussian stress notation |
| u7-i-type-eta | э́та | prov-ex-or-u7-demonstrative-1 | OpenRussian stress notation |
| u7-i-type-etu | э́ту | prov-ex-or-u7-demonstrative-4 | OpenRussian stress notation |
| u7-i-type-eti | э́ти | prov-ex-or-u7-demonstrative-3 | OpenRussian stress notation |
| u8-i-type-goroda | города́ | prov-ex-or-u8-plural-3 | OpenRussian stress notation |
| u8-i-type-okna | о́кна | prov-ex-or-u8-plural-7 | OpenRussian stress notation |
| u8-i-type-mamy | ма́мы | prov-ex-or-u8-plural-9 | OpenRussian stress notation |
| u8-i-type-doma | дома́ | prov-ex-or-u8-plural-11 | OpenRussian stress notation |
| u8-i-type-slova | слова́ | prov-ex-or-u8-plural-13 | OpenRussian stress notation |
| u8-i-type-knigi | кни́ги | prov-ex-or-u8-plural-5 | OpenRussian stress notation |
| u8-i-type-lyudi | лю́ди | prov-ex-or-u8-irregular-6 | OpenRussian stress notation |
| u8-i-type-druzya | друзья́ | prov-ex-or-u8-irregular-4 | OpenRussian stress notation |
| u8-i-type-synovya | сыновья́ | prov-ex-or-u8-irregular-8 | OpenRussian stress notation |
| u10-i-type-okna | окна́ | prov-ex-or-u10-preposition-14 | OpenRussian stress notation |
| u10-i-type-druga | дру́га | prov-ex-or-u10-preposition-16 | OpenRussian stress notation |
| u10-i-type-moego | моего́ | prov-ex-or-u10-preposition-18 | OpenRussian stress notation |
| u10-i-type-zhenshchin | же́нщин | prov-ex-or-u10-animate-2 | OpenRussian stress notation |
| u10-i-type-khoroshego | хоро́шего | prov-ex-or-u10-adjective-8 | OpenRussian stress notation |
| u10-i-type-bratev | бра́тьев | prov-ex-or-u10-animate-5 | OpenRussian stress notation |
| u11-i-type-chital | чита́л | prov-ex-or-u11-past-read-0 | OpenRussian stress notation |
| u11-i-type-chitala | чита́ла | prov-ex-or-u11-past-read-1 | OpenRussian stress notation |
| u11-i-type-chitalo | чита́ло | prov-ex-or-u11-past-read-2 | OpenRussian stress notation |
| u11-i-type-chitali | чита́ли | prov-ex-or-u11-past-read-3 | OpenRussian stress notation |
| u11-i-type-byl | бы́л | prov-ex-or-u11-past-be-0 | OpenRussian stress notation |
| u11-i-type-byla | была́ | prov-ex-or-u11-past-be-1 | OpenRussian stress notation |
| u11-i-type-prochital | прочита́л | prov-ex-or-u11-past-aspect-2 | OpenRussian stress notation |
| u11-i-type-prochitala | прочита́ла | prov-ex-or-u11-past-aspect-3 | OpenRussian stress notation |
| u11-i-type-prochitalo | прочита́ло | prov-ex-or-u11-past-aspect-4 | OpenRussian stress notation |
| u11-i-type-ulybalas | улыба́лась | prov-ex-or-u11-reflexive-2 | OpenRussian stress notation |
| u11-i-type-uchilsya | учи́лся | prov-ex-or-u11-reflexive-6 | OpenRussian stress notation |
| u11-i-type-uchilas | учи́лась | prov-ex-or-u11-reflexive-7 | OpenRussian stress notation |
| u12-i-type-knige | кни́ге | prov-ex-or-u12-dative-1 | OpenRussian stress notation |
| u12-i-type-stolu | столу́ | prov-ex-or-u12-dative-4 | OpenRussian stress notation |
| u12-i-type-domu | до́му | prov-ex-or-u12-dative-7 | OpenRussian stress notation |
| u12-i-type-knigakh | кни́гах | prov-ex-or-u12-prep-plural-1 | OpenRussian stress notation |
| u12-i-type-stolakh | стола́х | prov-ex-or-u12-prep-plural-4 | OpenRussian stress notation |
| u12-i-type-domakh | дома́х | prov-ex-or-u12-prep-plural-7 | OpenRussian stress notation |
| u12-i-type-skazhu | скажу́ | prov-ex-or-u12-future-perf-2 | OpenRussian stress notation |
| u12-i-type-skazhesh | ска́жешь | prov-ex-or-u12-future-perf-4 | OpenRussian stress notation |
| u13-i-type-chital | чита́л | prov-ex-or-u13-past-aspect-3 | OpenRussian stress notation |
| u13-i-type-chitala | чита́ла | prov-ex-or-u13-past-aspect-4 | OpenRussian stress notation |
| u13-i-type-chitalo | чита́ло | prov-ex-or-u13-past-aspect-5 | OpenRussian stress notation |
| u13-i-type-chitali | чита́ли | prov-ex-or-u13-past-aspect-6 | OpenRussian stress notation |
| u13-i-type-prochital | прочита́л | prov-ex-or-u13-past-aspect-8 | OpenRussian stress notation |
| u13-i-type-prochitala | прочита́ла | prov-ex-or-u13-past-aspect-9 | OpenRussian stress notation |
| u13-i-type-prochitalo | прочита́ло | prov-ex-or-u13-past-aspect-10 | OpenRussian stress notation |
| u13-i-type-govorit | говори́ть | prov-t16c-u13-v-5149fe34-accented | OpenRussian stress notation |
| u13-i-type-skazat | сказа́ть | prov-t16c-u13-v-44e15ca6-accented | OpenRussian stress notation |
| u13-i-type-delat | де́лать | prov-t16c-u13-v-3b647b63-accented | OpenRussian stress notation |
| u13-i-type-sdelat | сде́лать | prov-t16c-u13-v-c3925fb3-accented | OpenRussian stress notation |
| u14-i-type-skazhu | скажу́ | prov-ex-or-u14-future-person-2 | OpenRussian stress notation |
| u14-i-type-skazhem | ска́жем | prov-t16d-u14-v-59c7abef-presfut_pl1 | OpenRussian stress notation |
| u14-i-type-skazhesh | ска́жешь | prov-t16d-u14-v-52ab3b40-presfut_sg2 | OpenRussian stress notation |
| u14-i-type-skazhete | ска́жете | prov-t16d-u14-v-68415c11-presfut_pl2 | OpenRussian stress notation |
| u14-i-type-skazhet | ска́жет | prov-ex-or-u14-future-person-3 | OpenRussian stress notation |
| u14-i-type-skazhut | ска́жут | prov-ex-or-u14-future-person-4 | OpenRussian stress notation |
| u14-i-type-pogovoryu | поговорю́ | prov-ex-or-u14-future-aspect-5 | OpenRussian stress notation |
| u14-i-type-porabotayu | порабо́таю | prov-ex-or-u14-future-aspect-7 | OpenRussian stress notation |
| u15-i-type-chitai | чита́й | prov-ex-or-u15-imperative-0 | OpenRussian stress notation |
| u15-i-type-chitaite | чита́йте | prov-ex-or-u15-imperative-1 | OpenRussian stress notation |
| u15-i-type-skazhi | скажи́ | prov-ex-or-u15-say-request-0 | OpenRussian stress notation |
| u15-i-type-skazhite | скажи́те | prov-ex-or-u15-say-request-1 | OpenRussian stress notation |
| u15-i-type-dai | да́й | prov-ex-or-u15-say-request-3 | OpenRussian stress notation |
| u15-i-type-daite | да́йте | prov-ex-or-u15-say-request-4 | OpenRussian stress notation |
| u15-i-type-govorit | говори́ть | prov-t16e-u15-v-5149fe34-accented | OpenRussian stress notation |
| u15-i-type-skazat | сказа́ть | prov-t16e-u15-v-44e15ca6-accented | OpenRussian stress notation |
| u15-i-type-delat | де́лать | prov-t16e-u15-v-3b647b63-accented | OpenRussian stress notation |
| u15-i-type-sdelat | сде́лать | prov-t16e-u15-v-c3925fb3-accented | OpenRussian stress notation |
| u15-i-type-delai | де́лай | prov-ex-or-u15-aspect-consolidate-4 | OpenRussian stress notation |
| u15-i-type-delaite | де́лайте | prov-ex-or-u15-aspect-consolidate-5 | OpenRussian stress notation |
| u15-i-type-sdelai | сде́лай | prov-ex-or-u15-aspect-consolidate-6 | OpenRussian stress notation |
| u15-i-type-sdelaite | сде́лайте | prov-ex-or-u15-aspect-consolidate-7 | OpenRussian stress notation |
| u16-i-type-domom | до́мом | prov-ex-or-u16-inst-sg-5 | OpenRussian stress notation |
| u16-i-type-stolom | столо́м | prov-ex-or-u16-inst-sg-1 | OpenRussian stress notation |
| u16-i-type-knigami | кни́гами | prov-ex-or-u16-inst-pl-1 | OpenRussian stress notation |
| u16-i-type-domami | дома́ми | prov-ex-or-u16-inst-pl-5 | OpenRussian stress notation |
| u16-i-type-stolami | стола́ми | prov-ex-or-u16-inst-pl-9 | OpenRussian stress notation |
| u16-i-type-khoroshim | хоро́шим | prov-ex-or-u16-inst-adj-1 | OpenRussian stress notation |
| u16-i-type-khoroshimi | хоро́шими | prov-ex-or-u16-inst-adj-4 | OpenRussian stress notation |
| u17-i-type-pervyi | пе́рвый | prov-t17b-u17-ad-2f76d153-decl_m_nom | OpenRussian stress notation |
| u17-i-type-vtoroi | второ́й | prov-t17b-u17-ad-d0336bcd-decl_m_nom | OpenRussian stress notation |
| u25-i-type-familiar-apology | извини́ | prov-t18e-u25-v308-courtesy-14 | OpenRussian stress notation |
| u26-i-type-greeting | Здравствуйте! | prov-ex-u26-letter-writing-0-ru | rendered markup |
| u26-i-type-respected | Уважаемый Иван Иванович | prov-ex-u26-letter-writing-1-ru | rendered markup |
| u27-i-type-done | сде́ланный | prov-ex-u27-passive-0-ru | rendered markup |
| u27-i-type-written | напи́санный | prov-ex-u27-passive-1-ru | rendered markup |
| u27-i-type-killed | уби́тый | prov-ex-u27-passive-2-ru | rendered markup |
| u27-i-type-short | напи́сан | prov-ex-u27-passive-3-ru | rendered markup |
| u27-i-type-fem | напи́санная | prov-t19b-extract-437fde77 | rendered markup |
| u27-i-type-neut | напи́санное | prov-t19b-extract-9e75302f | rendered markup |
| u27-i-type-plur | напи́санные | prov-t19b-extract-ecec8791 | rendered markup |

### Appendix 2. Punctuation-separated sequences checked as separate source selections

| Unit | Owner and field | Displayed sequence |
|---|---|---|
| 1 | u1-st-vowels.body | А а, О о, У у, Э э, Ы ы, И и |
| 1 | u1-st-cons.body | М м, Т т, К к, П п, Б б, Д д, Г г |
| 1 | u1-st-teach-letter-names.body | бэ; В |
| 1 | u1-st-teach-letter-names.body | вэ; Г |
| 1 | u1-st-teach-letter-names.body | гэ; Д |
| 1 | u1-st-teach-letter-names.body | дэ; Е |
| 1 | u1-st-teach-letter-names.body | жэ; З |
| 1 | u1-st-teach-letter-names.body | зэ; И |
| 1 | u1-st-teach-letter-names.body | и краткое; К |
| 1 | u1-st-teach-letter-names.body | ка; Л |
| 1 | u1-st-teach-letter-names.body | эль; М |
| 1 | u1-st-teach-letter-names.body | эм; Н |
| 1 | u1-st-teach-letter-names.body | эн; О |
| 1 | u1-st-teach-letter-names.body | пэ; Р |
| 1 | u1-st-teach-letter-names.body | эр; С |
| 1 | u1-st-teach-letter-names.body | эс; Т |
| 1 | u1-st-teach-letter-names.body | тэ; У |
| 1 | u1-st-teach-letter-names.body | эф; Х |
| 1 | u1-st-teach-letter-names.body | ха; Ц |
| 1 | u1-st-teach-letter-names.body | цэ; Ч |
| 1 | u1-st-teach-letter-names.body | че; Ш |
| 1 | u1-st-teach-letter-names.body | ша; Щ |
| 1 | u1-st-teach-letter-names.body | ща; Ъ |
| 1 | u1-st-teach-letter-names.body | твёрдый знак; Ы |
| 1 | u1-st-teach-letter-names.body | мягкий знак; Э |
| 4 | binder-u4-present.prompt | я, ты, он, мы, вы, они |
| 5 | u5-st-teach-indeclinable-2.body | метро́, кино́, пальто́ |
| 5 | u5-st-rem-indeclinable.body | метро́, кино́, пальто́ |
| 7 | u7-st-teach-endings-7.body | но́вый, но́вая, но́вое |
| 7 | u7-st-rem-endings.body | но́вый, но́вая, но́вое |
| 8 | binder-u8-plurals.modelAnswer | сто́л, столы́ |
| 8 | binder-u8-plurals.modelAnswer | кни́га, кни́ги |
| 8 | binder-u8-plurals.modelAnswer | окно́, о́кна |
| 8 | binder-u8-plurals.modelAnswer | сло́во, слова́ |
| 8 | u8-st-teach-spelling-2.body | кни́ги, и |
| 8 | u8-st-teach-spelling-2.body | хоро́шие, и |
| 8 | u8-st-rem-spelling.body | кни́ги, и |
| 8 | u8-st-rem-spelling.body | хоро́шие, и |
| 11 | u11-st-teach-past-aspect-2.body | прочита́л, прочита́ла |
| 11 | u11-st-rem-past-aspect.body | прочита́л, прочита́ла |
| 12 | u12-st-teach-future-imp-2.body | буду, будешь, будет, бу́дем, бу́дете |
| 12 | u12-st-rem-future-imp.body | буду, будешь, будет, бу́дем, бу́дете |
| 13 | u13-st-teach-past-aspect-5.body | прочита́л, прочита́ла |
| 13 | u13-st-rem-past-aspect.body | прочита́л, прочита́ла |
| 15 | binder-u15-imperative.modelAnswer | чита́й, чита́йте |
| 15 | binder-u15-imperative.modelAnswer | скажи́, скажи́те |
| 15 | binder-u15-imperative.modelAnswer | да́й, да́йте |
| 15 | binder-u15-imperative.modelAnswer | де́лай, де́лайте |
| 15 | binder-u15-imperative.modelAnswer | сде́лай, сде́лайте |
| 16 | binder-u16-instrumental.modelAnswer | сто́л: столо́м, стола́ми |
| 16 | binder-u16-instrumental.modelAnswer | до́м: до́мом, дома́ми |
| 16 | binder-u16-instrumental.modelAnswer | кни́га: кни́гами |
| 16 | binder-u16-instrumental.modelAnswer | хоро́ший: хоро́шим |
| 16 | u16-st-teach-inst-pl-2.body | кни́гами, дома́ми |
| 16 | u16-st-rem-inst-pl.body | кни́гами, дома́ми |
| 16 | u16-st-teach-inst-adj-4.body | хоро́шими; хоро́шим |
| 16 | u16-st-rem-inst-adj.body | хоро́шими; хоро́шим |
| 20 | binder-u20-motion.modelAnswer | идти́; пошёл |
| 20 | binder-u20-motion.modelAnswer | пойти́; отошёл |
| 20 | binder-u20-motion.modelAnswer | отойти́; ездил |
| 20 | binder-u20-motion.modelAnswer | идти́; ходит |
| 20 | binder-u20-motion.modelAnswer | ходи́ть; летят |
| 20 | u20-st-teach-forms.body | ходи́ть, е́хать |
| 20 | u20-st-teach-forms.body | е́здить, нести́ |
| 20 | u20-st-teach-forms.body | носи́ть, вести́ |
| 20 | u20-st-teach-forms.body | води́ть, везти́ |
| 20 | u20-st-teach-forms.body | идти́, пошёл |
| 20 | u20-st-rem-motion.body | ходи́ть, е́хать |
| 20 | u20-st-rem-motion.body | е́здить, нести́ |
| 20 | u20-st-rem-motion.body | носи́ть, вести́ |
| 20 | u20-st-rem-motion.body | води́ть, везти́ |
| 20 | u20-st-rem-motion.body | идти́, пошёл |
| 21 | u21-st-teach-svoy-1.body | свой, своя, своё |
| 21 | u21-st-rem-svoy.body | свой, своя, своё |
| 22 | binder-u22-numerals.modelAnswer | обоим, обоими |
| 22 | binder-u22-numerals.modelAnswer | обеим, обеими |
| 22 | binder-u22-numerals.modelAnswer | дво́е, тро́е, че́тверо |
| 26 | u26-st-teach-address-notation-1.body | Москва, г |
| 26 | u26-st-rem-address-notation.body | Москва, г |
| 27 | u27-st-teach-passive-4.body | прочи́танный, напи́санная, напи́санное |
| 27 | u27-st-rem-passive.body | прочи́танный, напи́санная, напи́санное |
| 30 | u30-dictionary-teach-1.body | стол, стола, столу, столом, столе |
| 30 | u30-dictionary-teach-2.body | стоять, стою́, стоит, стоя́л |
| 30 | u30-dictionary-remediate.body | стол, стола, столу, столом, столе |
| 30 | u30-dictionary-remediate.body | стоять, стою́, стоит, стоя́л |
| 30 | u30-g-dictionary-1.feedback | стол, стола, столу, столом, столе |
| 30 | u30-i-dictionary-5.promptLetter | стол, стола, столу, столом, столе |
| 1 | ref-ca-letter-names.detail | бэ; В |
| 1 | ref-ca-letter-names.detail | вэ; Г |
| 1 | ref-ca-letter-names.detail | гэ; Д |
| 1 | ref-ca-letter-names.detail | дэ; Е |
| 1 | ref-ca-letter-names.detail | жэ; З |
| 1 | ref-ca-letter-names.detail | зэ; И |
| 1 | ref-ca-letter-names.detail | и краткое; К |
| 1 | ref-ca-letter-names.detail | ка; Л |
| 1 | ref-ca-letter-names.detail | эль; М |
| 1 | ref-ca-letter-names.detail | эм; Н |
| 1 | ref-ca-letter-names.detail | эн; О |
| 1 | ref-ca-letter-names.detail | пэ; Р |
| 1 | ref-ca-letter-names.detail | эр; С |
| 1 | ref-ca-letter-names.detail | эс; Т |
| 1 | ref-ca-letter-names.detail | тэ; У |
| 1 | ref-ca-letter-names.detail | эф; Х |
| 1 | ref-ca-letter-names.detail | ха; Ц |
| 1 | ref-ca-letter-names.detail | цэ; Ч |
| 1 | ref-ca-letter-names.detail | че; Ш |
| 1 | ref-ca-letter-names.detail | ша; Щ |
| 1 | ref-ca-letter-names.detail | ща; Ъ |
| 1 | ref-ca-letter-names.detail | твёрдый знак; Ы |
| 1 | ref-ca-letter-names.detail | мягкий знак; Э |
| 4 | ref-u4-pronouns.summary | я, ты, он, она́, оно́, мы, вы |
| 5 | ref-u5-indeclinable.detail | метро́, кино́, пальто́ |
| 6 | ref-u6-possessives.detail | Мой, Твой, Наш |
| 6 | ref-u6-possessives.detail | Наш, Нашего, нашу, Наше, Наши, Наших |
| 8 | ref-u8-plurals.detail | ы: стол |
| 8 | ref-u8-plurals.detail | ы: машина |
| 8 | ref-u8-plurals.detail | а: письмо |
| 10 | ref-u10-genitive.detail | Меня́, Мы |
| 10 | ref-u10-genitive.detail | Нас, Ты |
| 10 | ref-u10-genitive.detail | Тебя́, Вы |
| 10 | ref-u10-genitive.detail | Вас, Он |
| 10 | ref-u10-genitive.detail | её, Они |
| 13 | ref-u13-past-aspect.detail | чита́л, чита́ла, чита́ло, чита́ли |
| 13 | ref-u13-past-aspect.detail | прочита́л, прочита́ла, прочита́ло |
| 15 | ref-u15-imperative.detail | чита́йте, скажи́ |
| 15 | ref-u15-imperative.detail | скажи́те, да́й |
| 16 | ref-u16-instrumental-forms.detail | столо́м, до́м |
| 16 | ref-u16-instrumental-forms.detail | кни́гами, до́м |
| 16 | ref-u16-instrumental-forms.detail | дома́ми, сто́л |
| 20 | ref-u20-motion-pairs.detail | шёл, пошёл |
| 20 | ref-u20-motion-pairs.detail | идти́, ходит |
| 22 | ref-u22-declined.detail | два, две |
| 22 | ref-u22-declined.detail | оба, обе |
| 22 | ref-u22-declined.detail | двум; обоим |
| 22 | ref-u22-declined.detail | двумя; обоими |
| 22 | ref-u22-collective.detail | дво́е, три |
| 22 | ref-u22-collective.detail | тро́е, четы́ре |
| 26 | ref-u26-word-order-letters.detail | Москва, г |

### Reproducibility

The independent scripts ran from stdin against a detached, clean main checkout. The procedure above can be repeated from the fixed main and report-input commits. For the sample, use the CPython random.Random.sample implementation, one generator for all units, sorted Unicode item IDs and seed int("c5a494b5", 16). Source identity and transformed-key locators are retained in the sample and appendices. Evidence here distinguishes code inspection, existing CI, independent byte measurements and curriculum-language review. Qualified linguistic sign-off and physical-device acceptance remain pending.

#### Source comparison script

Run this Python 3 program from the audited repository root with the reports input commit available locally. It reads the historical record-ID index through Git and verifies each witness against the actual frozen checkout. The two appendices preserve the affected locations.

```python
from pathlib import Path
import csv,json,re,random,hashlib,io,subprocess,html,unicodedata as ud
from collections import Counter,defaultdict
from functools import lru_cache
from urllib.parse import unquote
P=Path('app/src/main/assets/content');p=json.loads((P/'v2-curriculum.json').read_text());U=p['units'];I={i['id']:i for i in p['items']};O={o['id']:u['number'] for u in U for o in u['objectives']};R={r['itemId']:r for r in p['provenanceRecords']}
D=list(csv.DictReader(io.StringIO(subprocess.check_output(['git','show','7c1f600d569c35d3f7b4b795189a82fa7a856672:audit/prep/t-val-1b-final-scan.csv'],text=True))));links=defaultdict(set)
for d in D:links[int(d['unit']),d['owner id'],d['field'],d['segment']].update(d['cited record ids'].split('|'))
sha=lambda b:hashlib.sha256(b).hexdigest()
def orig(r):return r.get('originalSourceText',p['sourceTextPool'].get(r.get('originalSourceTextRef'),''))
def allsteps(u):return [s for session in u['sessions'] for s in session['steps']]
def descendants(x):
 if isinstance(x,dict):
  yield x
  for y in x.values():yield from descendants(y)
 if isinstance(x,list):
  for y in x:yield from descendants(y)
F={}; byrev=defaultdict(set);byurl=defaultdict(set); frozenHash={}
for f in Path('catalog/sources').rglob('*'):
 if f.suffix not in ('.txt','.html','.csv','.tsv'):continue
 b=f.read_bytes();F[f]=b.decode('utf-8-sig');byrev[sha(b)].add(f)
 for rev in re.findall(r'-(\d{6,})\.',f.name):byrev[rev].add(f)
for fr in Path('catalog/sources').rglob('FREEZE.json'):
 for x in descendants(json.loads(fr.read_text())):
  f=x.get('file',x.get('path'));h=x.get('sha256')
  if not isinstance(f,str) or not h:continue
  f=(fr.parent/f).resolve().relative_to(Path.cwd())
  if f not in F:continue
  assert sha(f.read_bytes())==h;frozenHash[f]=h
  if isinstance(x.get('url'),str):byurl[unquote(x['url'])].add(f)
def can(r):
 u=unquote(r['sourceUrl']);v=r['sourceRevision']
 if 'Badestrand/russian-dictionary' in u:return sorted(f for f in F if f.name==u.split('/')[-1] and v in u)
 return sorted(byrev[v]|byurl[u])
def fmt(s,f):
 s=ud.normalize('NFC',s);return re.sub("([аеёиоуыэюяАЕЁИОУЫЭЮЯ])'",r"\1́",s) if f.suffix=='.csv' else s
def vis(s,f):
 s=re.sub(r'<[^>]*>','',html.unescape(s)).replace("'''",'').replace("''",'')
 s=re.sub(r'\[\[(?:[^\]\|]*\|)?([^\]\|]+)\]\]',r'\1',s);return fmt(s,f)
def whole(s,t):return bool(re.search(r'(?<![А-Яа-яЁё\u0301])'+re.escape(s)+r'(?![А-Яа-яЁё\u0301])',t))
@lru_cache(None)
def witness(id,s):
 r=R.get(id)
 if not r or r.get('synthesis') or r['sourceUrl'].startswith('urn:'):return None
 t=orig(r)
 if not t or sha(t.encode())!=r['sourceHash'] or sha(r['shippedText'].encode())!=r['contentHash']:return None
 for f in can(r):
  text=F[f];j=text.find(t)
  if j<0 and 'readyrussian/grammar20' in str(f):
   if whole(s,t) and whole(s,text):return f,text[:text.find(s)].count('\n')+1,'raw (transcribed HTML span)'
  if j<0:continue
  for label,a in [('raw',ud.normalize('NFC',t)),('OpenRussian stress notation',fmt(t,f)),('rendered markup',vis(t,f))]:
   if whole(s,a):
    delta=t.find(s);return f,text[:j+max(0,delta)].count('\n')+1,label
 return None
word=r'[А-Яа-яЁё][А-Яа-яЁё\u0301]*';rx=re.compile(word+r'(?:[ \t\xa0-]+'+word+r')*')
def segments(s):return rx.findall(ud.normalize('NFC',s))
fields=[];eu=defaultdict(set);ru=defaultdict(set)
def add(n,d,ks):
 for k in ks.split():
  v=d.get(k)
  if isinstance(v,str) and v:fields.append((n,d['id'],k,v))
  if isinstance(v,list):fields.extend((n,d['id'],f'{k}[{j}]',s) for j,s in enumerate(v) if s)
for u in U:
 n=u['number'];add(n,u,'title shortLabel topicSummary mappingNote')
 for k,ks in [('binderTask','prompt modelAnswer'),('tutorTask','bring')]:
  if u.get(k):add(n,u[k],ks)
 for o in u['objectives']:
  add(n,o,'title')
  for id in o.get('exampleIds',[]):eu[id].add(n)
 for se in u['sessions']:
  add(n,se,'title')
  for st in se['steps']:
   add(n,st,'title body bookDirection companionDirection unavailableReason dominantAction kind')
   for id in st.get('exampleIds',[]):eu[id].add(n)
   for id in st.get('referenceIds',[]):ru[id].add(n)
for i in I.values():add(O[i['objectiveId']],dict(i,acceptedAnswers=i.get('typedAnswerKey',{}).get('acceptedAnswers',[])),'prompt promptLetter answer feedback options distractorRationales acceptedAnswers')
for e in p['examples']:
 for n in eu[e['id']] or {O.get(e.get('objectiveId'))}:add(n,e,'display note')
for r in p['references']:
 for n in ru[r['id']]|{r['introducedInUnit']}:add(n,r,'title summary detail reviewStatus')
for l in p['letters']:add(1,l,'uppercase lowercase group latinLookalike')
for k,vals in p['reviewCopy'].items():
 for j,t in vals.items():
  for n in (range(1,31) if k=='messages' else [int(j)]):fields.append((n,'reviewCopy',f'{k}[{j}]',t))
def kws(i):return [(s,i.get('acceptedAnswerCitations',{}).get(s,i.get('keyCitation'))) for s in i.get('typedAnswerKey',{}).get('acceptedAnswers',[])]
def scan():
 hits=Counter();notes=[];unmatched=[];physical=set()
 for n,id,k,t in fields:
  for s1 in segments(t):
   ss=s1.split() if (n,id,k,s1) not in links and n in (1,2) and len(s1.split())>1 and all(len(a)==1 for a in s1.split()) else [s1]
   for s in ss:
    ids=links.get((n,id,k,s),set()) or {q for key,q in kws(I.get(id,{})) if key==s}
    opts=[(w,id2) for id2 in sorted(ids) if (w:=witness(id2,s))]
    if not opts:unmatched.append((n,id,k,s));continue
    w,id2=min(opts,key=lambda x:(not x[0][2].startswith('raw'),x[0][2],str(x[0][0]),x[0][1]))
    hits[w[2]]+=1;physical.add(w[0])
    if 'raw' not in w[2]:notes.append((n,id,k,s,id2,w))
 return hits,notes,unmatched,physical
def clausescan():
 bad=[];good=0
 rx2=re.compile(word+r'(?:(?:[ \t\xa0-]+|[ \t\xa0]*[,;:][ \t\xa0]*)'+word+')+')
 for n,id,k,text in fields:
  for m in rx2.finditer(text):
   s=m[0]
   if not re.search('[,;:]',s):continue
   parts=segments(s)
   if all(len(z)==1 for z in parts):continue
   ids=set().union(*(links.get((n,id,k,z),set()) for z in parts))
   if id in I:ids.update(q for a,q in kws(I[id]) if q)
   ok=False
   for rid in ids:
    r=R[rid];wfiles=can(r)
    for f in wfiles:
     if whole(s,vis(orig(r),f)):ok=True;break
    if ok:break
   if ok:good+=1
   else:bad.append((n,id,k,s))
 return good,bad

hits, differences, missing, files = scan()
assert not missing, missing
assert files <= set(frozenHash)
print("Populated fields:", len(fields), "Russian occurrences:", sum(hits.values()), hits)
print("Cited frozen files:", len(files), "encoding differences:", len(differences))
counts = Counter()
for item in I.values():
    for accepted, record_id in kws(item):
        record = R[record_id]
        assert record["shippedText"] == accepted, (item["id"], record_id)
        hit = witness(record_id, ud.normalize("NFC", accepted))
        assert hit, (item["id"], accepted, record_id)
        counts[hit[2]] += 1
print("Accepted answers:", sum(counts.values()), counts)
good, joined = clausescan()
print("Punctuation-joined spans:", good, "separate selections:", len(joined))

```
