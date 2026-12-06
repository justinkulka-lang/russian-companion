# NOT READY for T24 — delta audit at e8704cec

A learner can copy the answer to the next U21 cloze from the current cue, skip ahead in a U7 or U27 unit test to see an unanswered key, and solve a new U10 two-option check by rejecting its displayed cue. All three paths are present on the exact tree that passed CI. The U17 date retirement removed the question but left its obsolete evidence in the shipped asset.

| Result | Evidence at the merge |
|---|---|
| Previous audit findings | 32 CLOSED, 4 PARTIAL, 0 OPEN across all 36 input rows. FS15, FS16, FS27 and RA-01 are PARTIAL. Eight of the nine RA-numbered findings are CLOSED. |
| T21 dispositions | 24 FIXED, 9 OWNER_ACCEPTED, 14 OPEN. The 14 include the undefined T21-24. For mixed findings the status follows the outstanding, unwaived portion. |
| Production validator and assessment floor | Zero validation errors. All 30 units pass A2-23. The three packet rules return exactly four raw findings, all authorized under D96c, and zero enforced findings. |
| Regression evidence | The published CI artifact contains 1,606 passed tests, zero failures, zero errors and one skipped test. The isolated POSIX replay matches every byte of the pack. Actual learner paths still fail A2-24 and the retirement census fails its zero-reference condition for one ID. |

[Open findings and fixes](delta-findings.csv) · [All T21 dispositions with specification locators](delta-t21-status.csv) · [All FS and RA dispositions with pinned evidence](delta-ra-status.csv)

## Remaining work

| Responsibility | What remains |
|---|---|
| Code and curriculum | Close the disclosure paths, replace the invalid U10 choice, retire or rebind obsolete U17 evidence, align the U12–14 future glosses, remove U16 answer scripting and finish the U28 endings explanation. The findings CSV also identifies the outstanding learner copy, current audio inventory and literal-source exceptions. |
| Formal verification | Reconcile the missing T21-24 definition, the 30 removals plus one demotion, and the four missing individual D96c disposition rows. After corrections, pin the resulting tree, repeat the affected checks, conduct T24 and bind the exact test APK SHA-256 and acceptance script. The merge CI status below is separate from that independent verification. |
| Owner-only | The owner supplies the outstanding tutor letter recordings, confirms candidate listen-checks, and accepts rights and owned-edition mappings. After independent verification, perform S26 Ultra airplane-mode operation, 200% navigation, TalkBack spoken order, restart/reboot, clean restore and minified-build acceptance. Sign the freeze once the results qualify. The candidate still records `NOT_APPROVED`, `frozen: false` and an unrecorded artifact in `release/acceptance/candidate.json:4–14`. |

## Identity and audit inputs

The audited detached HEAD was `e8704cecc7cd170a2191c9092d6b88518b81ce28`, with parents `a38719c3b686439086d768a7bcb66fb61ca0120f` and `a75bc36e3e605f335f5d93aa4e8d4e90683ccc3c`. Both the merge and second parent resolve to tree `7545de7971f99edfdf264b7b827bcf7e2ceda4b8`. The output of `git diff a75bc36e e8704cec --stat` was empty. The sole changed path in `d130b17b` is `WORK_QUEUE.md`. All source conclusions below use the merge.

The push run for `a75bc36e`, number 47574405059, succeeded on the identical tree. Its `engineering-test-reports` artifact (ID 15958904596, SHA-256 `67c67afdfb3d6896dbbd12ea20b9c5e3a4d94931b7022913caebd9a7cc0fa07c`) supplied the JUnit XML and the actual cumulative-review assignments. A second `build.yml` push run exists for the merge, number 47585694046. GitHub reported it in progress at 01:33 UTC on 2026-12-06. [Tested parent](https://github.com/justinkulka-lang/russian-companion/actions/runs/47574405059) · [Exact merge](https://github.com/justinkulka-lang/russian-companion/actions/runs/47585694046)

The reports input was `7272aa31384320685fbf3fc13bfb649173201c80`. The comparison used REPORT.md and findings.csv for the original 27 findings at `c5a494b5`, REAUDIT.md and both re-audit CSVs at the `7436ff40` source baseline, the six T21 block finding files, and D54–D102 including subdecisions. The prior requirements matrix has 235 rows (157 MET, 59 PARTIAL, 19 NOT MET). Those are historical counts. This delta classifies the requested findings and regressions. The source authorities are the pinned AGENTS.md, WORK_QUEUE.md T21-FIX-A/B, MA2 with Amendments 1 and 2, acceptance criteria v1.0 and blueprint §16.

D102a cleanup deleted exactly `wip/t21-fix-b`, `wip/t21-fix-b-stop`, `wip/t21-fix-b-stop2`, `wip/t21-fix-b-stop3` and `wip/t21-fix-b-stop4` in one atomic push. A subsequent remote-head query returned none of them.

## Validator and three-rule result

A standalone JVM harness compiled the pinned curriculum and notice sources with the Kotlin serialization compiler plugin, Android SDK types and the repository’s serialization dependencies. The harness supplied the debug BuildConfig constant and the non-database profile/audio type declarations required to link the module. It called the production `V2PackLoader.parse`, `V2Validator.validate(pack, repositoryRoot)`, `V2AssessmentDiagnostics.audit`, `enforcedPacketRules`, `unitTestPlan` and `cumulativeReviewDeclaredPolicy`. The harness, mutation probes and replay files lived outside the source checkout. No local Gradle task ran.

| Packet rule across U1–30 | Raw | Enforced | Evidence |
|---|---:|---:|---|
| Earlier key in sequence | 4 | 0 | U24 unit test, u24-i-absence-1 → u24-i-absence-2 and u24-i-absence-2 → u24-i-concord-2. U27 unit test, u27-i-passive-1 → u27-i-stress-2 and u27-i-stress-2 → u27-i-stress-first. |
| Guided/required duplicate cue, key and options | 0 | 0 | U23/U24 guided reversals and U12 guided aspect differ from their required displays. |
| Multiple step placements | 0 | 0 | The U1 cumulative step is explicitly excluded. A separate all-item census found seven items with zero placements, precisely the optional U24/U29/U30 items accepted by D100b. The implemented placement rule only counts IDs it encounters. |

`V2Validator.kt:21` invokes the disclosure diagnostics. `V2AssessmentDiagnostics.kt:98–147` checks authored CHECK order, the test plan and declared review candidates. It compares normalized **whole fields** under D91a. Earlier options and visible feedback count for typed questions. `V2DesignDiagnostics.kt:199` checks guided signatures and repeated placement. The independent pre/post check below also considers what is visible on the actual screen.

D96c covers only the four named selection IDs in the **unit test**. The sequence check reported zero elsewhere, including the two other presentation contexts. The owner’s decision and the Kotlin allowlist identify all four. `WORK_QUEUE.md:3542` is a group statement, and the individual OWNER_ACCEPTED rows described by `V2AssessmentDiagnostics.kt:152` are missing. The code and decision agree on which items are exempt. The evidence ledger is incomplete.

The full assessment audit also emitted one cue-only distractor (U10) and six label/position screening signals (u29-i-active-2, u30-i-abbreviation-1/-2, u30-i-address-marks-1 and u30-i-particle-1/-2). The latter ask for time, category, abbreviation meaning or use from displayed Russian. The word “label” or “first” alone does not establish invalidity. The U10 signal is substantive. The cue of u10-i-adjective-3 was changed to its only distractor. A learner can select the other option without knowing the genitive. This condition is expressly listed in Amendment 2 at line 109.

## RA-01 and RA-02

**RA-01 — PARTIAL.** In lessons, one question renders at a time and a required unanswered question cannot advance through the normal footer (`V2Screens.kt:547–552, 596–606`). The unit test also composes one question. Its Next and Previous controls are enabled while the attempt is idle, even before saving an answer. Returning to an earlier question allows a first or replacement answer (`V2UnitTestScreen.kt:102–124`, `LocalStore.kt:1387–1398`). These are live test-plan positions, numbered from one.

| Earlier typed question | Later display reachable before saving | Consequence |
|---|---|---|
| U27 #1 u27-i-type-done | #12 u27-i-stress-2 displays the exact done/made form as its CUE. | Skip forward, read the form, return to #1 and enter it. |
| U27 #2 u27-i-type-written | #10 u27-i-passive-1 displays the written form and asks for its English meaning. | The cue supplies the spelling for #2. |
| U7 #1 u7-i-type-novaya | #16 u7-i-default-1 includes the feminine singular form among the choices. | The choice remains available before the learner commits #1. |

The validator scans these plans only in forward order. The same-screen/teaching and forward-order diagnostics return no enforced finding for these three items. The passing one-question UI test exercises simultaneous visibility. It leaves the skip-and-return path open.

**RA-02 — CLOSED.** u29-s-active and u29-s-bookish-note contain the lessons. Their independent checks now run in u29-s-checks, which contains no TEACH step. `V2AssessmentDiagnostics.kt:37–85` collects required keys, normalizes words and compares earlier teaching bodies and displayed examples within the current session. `V2Validator.kt:21` propagates the result.

| Live item | Prompt, key and placement |
|---|---|
| u29-i-active-1 | Reads the supplied active participle and selects “in the present” in u29-st-check-active. ex-u29-active-1 gives the gloss in the earlier teaching session. |
| u29-i-bookish-note-1 | Reads the joined-verbs sentence and chooses “colloquial language” in u29-st-check-bookish-note. |
| u29-i-bookish-note-2 | Reads the adverbial opening and chooses “Having eaten, I went for a walk” in the same check step. The bookish-note teaching occurs earlier in the course. |

Six isolated in-memory probes inserted the exact existing answer into an earlier TEACH card of each tested item's own session. The production validator returned `A2_24_EXACT_KEY_IN_TEACHING` for **each** of the three RA-01 IDs and **each** of the three RA-02 IDs. No probe changed the pack on disk. The D88a boundary permits teaching in a preceding session subject to T21’s specific instructional review.

## High-severity T21 traces

| Finding | Pinned live evidence | Result |
|---|---|---|
| T21-01, U2 | u2-i-dictation in u2-st-check-dictation says “It means cat.” Its single key and clip rus-8b8ad1e8 match the old pack. prov-t14a1-u2-dictation and the registry bind the same text and SHA-256. u2-i-type-код independently requests “code”. u2-i-pair-sound-лук asks for the same final sound with another pair. u2-st-devoicing links ex-u2-pair-код and ex-u2-pair-кот with distinct glosses. | FIXED under D92a. The later lesson disclosure from the dictation feedback is a distinct T21-25 path. |
| T21-25, successful repairs | The old cue on u17-i-type-odin-chas gave the two-hours key. It now has an English retrieval prompt and no decorative cue. u18-i-type-woman previously displayed the key to u18-i-type-man and now has no Russian cue. u11-i-type-chitala now cues the infinitive instead of the masculine past answer. | These live cases pass the rule. |
| T21-25, U21 clozes | u21-i-type-svoyu is #4 in u21-st-check-object-reference and #10 in the test. u21-i-type-zhenu follows immediately in both. Their English translation is identical. The earlier Russian sentence displays the noun that the later question blanks. Both cues equal their baseline values. The other Block 5 verb cues are still visible. The U21 plan puts u21-i-type-svoi and u21-i-type-svoem first and second, then shows their keys in u21-i-type-nadela and u21-i-type-rasskazala at positions five and four. The unit-test skip-and-return route also reaches those cues. | OPEN. D91a explains the zero mechanical count. Block 5 explicitly identified this embedded pair for repair. D96c grants no U21 exception. |
| T21-26, U17 | u17-i-calendar-date-2 is absent. u17-i-calendar-date-1 uses the sourced 28 August date, u17-g-calendar-date-0 uses the year abbreviation, and u17-i-months-1 asks for the June gloss. u17-st-teach-calendar-date-1, ex-u17-calendar-date-1 and prov-ex-u17-calendar-date-1-ru agree. No learner field displays the retired date. | OPEN on D78a evidence only. Twelve provenance records still carry an application with the obsolete whole date, answer and distractors. Examples include prov-ca-17-526, prov-ca-17-527 and prov-ca-repair-17-10767. Three further records retain old card text, including prov-ca-u17-calendar-calendar-date-teach-1-body. These remnants predate the fix and are separate from the changed-string census. |
| T21-39, U29 | u29-i-type-chitayushchaya → prov-ex-u29-active-1-ru, u29-i-type-nov → prov-t21b-u29-i-type-nov, u29-i-type-bezh → prov-t21b-u29-i-type-bezh. Each has its own English prompt, one key equal to the citation’s shippedText, a placement in u29-st-check-typed and a matching binder line. The other six pass the same joins. | FIXED. All nine appear in the plan. The unit has 9 typed out of 29 required (31.0%). D100d covers the six selection copies under obj-u29-bookish-note. |

## Regression sweep

### A2-23 by unit

Counts below are unique scorable IDs **actually placed** in CHECK/PRACTICE steps. Required counts intersect these placements with gating objective check IDs. Every required ID resolved and was placed. The typed denominator is the required column. The dictation column joins exact item/clip bindings. The separate test-plan size is shown to avoid treating a capped examination as the unit’s full assessment inventory. There are **739 placed, 736 required, 316 required typed and 17 bound dictations**. Units 1–2 are exempt from the percentage floor. I reran the production assessment diagnostic with the verified clip IDs grouped by unit from all 178 registry rows. All 17 units with verified audio have a bound dictation. The diagnostic emitted zero A2-23 signals.

| Unit | Placed checks | Required | Required typed | Typed share | Dictations | Test plan |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | 23 | 23 | 3 | 13.0% | 0 | 10 |
| 2 | 25 | 25 | 6 | 24.0% | 1 | 16 |
| 3 | 21 | 21 | 7 | 33.3% | 1 | 20 |
| 4 | 21 | 21 | 7 | 33.3% | 1 | 20 |
| 5 | 22 | 22 | 8 | 36.4% | 1 | 20 |
| 6 | 24 | 24 | 9 | 37.5% | 1 | 20 |
| 7 | 44 | 44 | 15 | 34.1% | 0 | 20 |
| 8 | 29 | 29 | 10 | 34.5% | 1 | 20 |
| 9 | 51 | 51 | 16 | 31.4% | 1 | 20 |
| 10 | 32 | 32 | 11 | 34.4% | 1 | 20 |
| 11 | 21 | 21 | 13 | 61.9% | 1 | 20 |
| 12 | 21 | 21 | 9 | 42.9% | 1 | 20 |
| 13 | 20 | 20 | 11 | 55.0% | 0 | 20 |
| 14 | 21 | 21 | 15 | 71.4% | 1 | 20 |
| 15 | 21 | 21 | 15 | 71.4% | 1 | 20 |
| 16 | 21 | 21 | 9 | 42.9% | 1 | 20 |
| 17 | 36 | 36 | 13 | 36.1% | 1 | 20 |
| 18 | 20 | 20 | 16 | 80.0% | 0 | 20 |
| 19 | 20 | 20 | 12 | 60.0% | 0 | 20 |
| 20 | 20 | 20 | 12 | 60.0% | 0 | 20 |
| 21 | 21 | 21 | 15 | 71.4% | 0 | 20 |
| 22 | 20 | 20 | 6 | 30.0% | 0 | 20 |
| 23 | 20 | 20 | 10 | 50.0% | 0 | 20 |
| 24 | 23 | 23 | 9 | 39.1% | 1 | 20 |
| 25 | 23 | 23 | 7 | 30.4% | 0 | 20 |
| 26 | 26 | 26 | 11 | 42.3% | 1 | 20 |
| 27 | 20 | 17 | 9 | 52.9% | 0 | 17 |
| 28 | 20 | 20 | 14 | 70.0% | 0 | 20 |
| 29 | 29 | 29 | 9 | 31.0% | 0 | 20 |
| 30 | 24 | 24 | 9 | 37.5% | 1 | 20 |

Unit 27 has 20 placed checks. The 3 optional present-passive checks do not enter its 17-item plan. Its required typed share is 9/17 (52.9%). This is the D100c disposition. Unit 22 is exactly at both floors.

### A2-24 across presentation paths

The authored sequence sweep produced the four D96c exceptions and no other whole-field matches under the packet rule. An independent, word-bounded check of earlier displayed prompts, cues, options and eligible feedback also detects embedded text. A word appearing incidentally in another item is a screening signal. The identical U21 wife sentence with the blanks exchanged is a direct disclosure. In U2 the earlier dictation feedback explicitly pairs the word for code with its English gloss before u2-i-type-код requests it. These are forward disclosures even without using Previous.

The review allocator ranks candidates by learner history and selects across objectives (`V2CumulativeReview.kt:563, 604–654`). The screen renders every assigned slot and cue before requiring an answer (`V2CumulativeReviewScreen.kt:47–61`). I checked both directions across all co-assigned items on the **28 actual CI assignments**. No item’s whole-field key was disclosed under D91a. Five distinct embedded key/other-field pairs involved incidental words such as “masculine” and “written” about a different item. None supplied the specific requested pairing. An any-order comparison over the entire eligible candidate registry found one possible exact pair in the U12–30 policies: u11-i-past-aspect-2 has the answer to u11-i-past-aspect-1 as its cue. They were never co-assigned on the measured path. A pool membership check does not establish that both can be allocated together on another valid history. The positive result is bounded to the exercised assignments.

### A2-28 cumulative review

All 28 due units (U3–30) had an eight-item assignment with eight distinct live IDs on the CI full-course path. Each drew from at least three earlier objectives and at least two skills. The intersection of each four consecutive assignments was empty (25 windows). Inspection of the allocator shows a separate exclusion for items used in all three previous reviews and validation before accepting an assignment. The `CumulativeReviewA228Test` XML contains 17 passing methods, including the through-U30 path, insufficient-pool refusal and current backup/restore. No local Gradle rerun was used.

### A2-26 learner voice

The sample contains 60 distinct changed fields, 35 TEACH bodies and 25 item feedback strings. I compared final values by stable record ID and field to `a38719c3`. There were 230 eligible changed fields. For each nonempty unit/field group I selected the lowest SHA-256 of `e8704cec/<field>/<id>`, then filled to 60 by the lowest SHA-256 of `<id>/<field>` among remaining candidates. Each field was read in full. A changed field can retain a defect from its old wording. “Clear” below concerns voice, sentence assembly and scripted responses in the sampled field. Separate items can still have an assessment defect.

| Pack record | Changed field | Review |
| --- | --- | --- |
| `u1-st-pronunciation` | body | Clear. |
| `u1-g-guided-confusable` | feedback | Clear. |
| `u2-i-dictation` | feedback | Clear English but prints a later typed answer with its gloss. |
| `u3-st-teach-gender-1` | body | Clear. |
| `u4-st-teach-present-6` | body | Clear. |
| `u4-i-nom-role-train` | feedback | Explains the addressed person’s role after answering. |
| `u5-st-teach-questions-5` | body | Question ends with a redundant period. |
| `u5-i-pattern-pattern-gde-zhivete` | feedback | Feedback also ends with “?.”. |
| `u6-st-teach-feminine-1` | body | Clear. |
| `u6-i-animacy-3` | feedback | Lengthy but explains the case and its different forms. |
| `u7-st-teach-place-5` | body | Both inflections receive the same generic English gloss. |
| `u7-i-demonstrative-3` | feedback | Clear. |
| `u8-st-teach-irregular-5` | body | Clear. |
| `u8-g-availability-0` | feedback | Clear. |
| `u9-st-teach-quantity-5` | body | Missing spaces in the number ranges. |
| `u9-i-quantity-9` | feedback | Clear. |
| `u10-st-teach-pronoun-8` | body | Clear. |
| `u10-i-adjective-3` | feedback | Grammatical feedback. The item’s cue separately gives away the choice. |
| `u12-st-teach-dative-2` | body | Clear. |
| `u12-i-prep-plural-1` | feedback | Identifies both forms and explains their contrast. |
| `u13-st-teach-reported-1` | body | Clear. |
| `u13-g-tense-keep-0` | feedback | Clear. |
| `u14-st-teach-future-person-3` | body | Clear. |
| `u14-i-future-aspect-1` | feedback | Clear. |
| `u15-st-teach-aspect-consolidate-2` | body | Copying an example is an instruction in this teaching card. |
| `u15-i-aspect-consolidate-2` | feedback | Clear. |
| `u16-st-teach-inst-sg-3` | body | Clear. |
| `u17-st-teach-months-3` | body | Explains why a standalone capitalized example can differ from a date. |
| `u17-i-clock-productive-1` | feedback | Repeats the matched expression. D98c accepts this feedback formula. |
| `u20-st-teach-forms` | body | Clear. |
| `u20-i-motion-4` | feedback | Clear. |
| `u21-i-object-reference-2` | feedback | Clear. |
| `u22-st-teach-noun-forms-3` | body | Clear. |
| `u22-i-declension-2` | feedback | Clear. |
| `u23-g-ranges-0` | feedback | Clear. |
| `u24-st-teach-alternation-1` | body | Clear. |
| `u24-g-alternation-0` | feedback | Clear. |
| `u26-st-teach-indefinite-3` | body | Clear. |
| `u26-i-address-notation-2` | feedback | “The shown mark is glossed” describes the source annotation. |
| `u27-st-teach-passive-2` | body | “These perfective examples are not a claim” comments on the material. |
| `u28-st-teach-recall` | body | Lists examples by aspect and omits the requested endings. |
| `u29-st-teach-short-adjective-3` | body | The English article leads into an ungrammatical noun phrase. |
| `u29-g-punctuation-0` | feedback | Lowercase sentence fragment and repeated key. |
| `u30-st-teach-letter-names-1` | body | Two verbs spliced together in the U1 reference. |
| `u30-i-address-marks-2` | feedback | Same source-annotation wording as U26. |
| `u14-st-teach-impersonal-1` | body | Clear. |
| `u29-i-type-zhivushchie` | feedback | Generic spelling feedback. |
| `u10-st-teach-animate-5` | body | Singular English gloss on a plural Russian form. |
| `u10-st-teach-adjective-5` | body | Both inflections receive the same generic English gloss. |
| `u22-i-declension-1` | feedback | Clear. |
| `u29-i-type-nov` | feedback | Generic spelling feedback. |
| `u10-st-teach-pronoun-9` | body | Clear. |
| `u13-st-teach-reported-2` | body | Repeats the past-reporting/future-action explanation. |
| `u9-st-teach-pattern-2` | body | Clear. |
| `u15-st-teach-aspect-consolidate-1` | body | Asks the learner to recognize “this supplied pair”. |
| `u30-st-teach-abbrev-examples-2` | body | English table-heading instructions address an editor. |
| `u9-st-teach-odindva-5` | body | Clear. |
| `u1-st-signs` | body | Clear. |
| `u15-st-teach-imperative-1` | body | Clear. |
| `u8-st-teach-plural-4` | body | Clear. |


### Frozen Russian in the T21-FIX diff

The comparison covers the 90 changed paths from `a38719c3..a75bc36e`. I decoded structured fields in JSON, CSV and TSV, string literals and comments in the builders and Kotlin, and the text in documentation and references. For the pack I compared fields by record ID and path, including provenance and object keys. I searched each changed Russian-only field and each contiguous Cyrillic span in mixed-language fields against individual decoded baseline pack values, then the frozen files in `catalog/sources`. Matching used NFC and case-sensitive substrings, preserving stress, ё, spacing and punctuation. Record separators prevented matches across different baseline fields.

There were 1,792 changed Cyrillic-bearing pack fields and 802 distinct search strings across the whole diff, including overlapping whole values and spans. The baseline pack supplied 791 witnesses. Frozen files supplied the next two. The nine raw span misses are accounted for below. An additional whole-field pass admitted arbitrary punctuation, including underscores in clozes, for fields without non-Cyrillic letters. It checked seven more whole-field candidates. Six had witnesses and the remaining one was the bracketed regular expression `[Ѐ-ӿ]`. The distinction between an actual Russian expression and the boundary between two English examples matters when interpreting the literal counts.

| Search result | Pinned evidence and interpretation |
|---|---|
| Frozen witness `учи́ться` | `catalog/sources/units-11-15/wikibooks/past-tense-4567337.txt:111`. |
| Frozen witness `Дима` | `catalog/sources/units-21-25/supplemental/lichnoe-imya-154915954.txt:248`. D97e’s statement that both names are absent is inaccurate. The other required name is still missing. |
| **CRITICAL** — `Алёша` | Neither corpus contains this name. `WORK_QUEUE.md:3596` and `catalog/apply_t21_fix_b.py:1070` use it to document the short-name deferral. It occurs outside the shipped learner material. DELTA-15 applies the requested whole-diff rule. |
| **CRITICAL** — `думая, учась` and `сказав, научившись, устав` | Two unattested verbatim lists in `u28-st-teach-recall`, also serialized in provenance and generated at `catalog/apply_t21_fix_b.py:932`. Each underlying form was already shipped. The literal failure concerns their joined presentation. D89a enumerates specific earlier formatting acceptances. See DELTA-16. |
| `дэ; Ж` and `зэ; К` | The scan crosses from a letter name at the end of one English clause to the subject of the next. See `u30-st-teach-letter-names-1` and `catalog/apply_t21_fix_b.py:959`. The English assembly defect is DELTA-10. |
| `отойти́, ездил` and `пойти́, отошёл` | In `u20-st-teach-forms` and `catalog/apply_t21_fix_b.py:556`, each match crosses between two separate English “past form from infinitive” pairs. The component forms have baseline witnesses. |
| `кроме тех случаев; запятая ставится только перед причастным оборотом` | The punctuation in `WORK_QUEUE.md:3597` and `catalog/apply_t21_fix_b.py:942` separates two independently attested labels listed in an English disposition. The disposition is outside the learner pack. |
| `Ѐ-ӿ` | A decoded regular-expression character range in `catalog/apply_t21_fix_b.py:23` and `catalog/update_t21_fix_b_fact_resources.py:68,112`. |

The 15 stale U17 provenance records are covered separately by T21-26. Baseline occurrence satisfies the change-only lookup but does not establish original frozen-source provenance for the assembled date.

### Learner-facing retirement census

Each line below is an individual OWNER_ACCEPTED row in the pinned WORK_QUEUE.md. I joined each ID to the shipped registry, authored step fields, objective fields, every production unit-test plan and all declared review candidates. None of the 31 appears in a test plan, review pool or objective. Thirty are absent from the pack’s live registry. The U2 queue row cites the D90b fallback. D90b refers to T21-02, whose block specification is for U4. The U2 demotion itself is explicitly recorded at line 3231. It is still reachable as a live step reference, so the requested 31-for-31 disappearance check fails.

| Learner-facing ID | Queue line | Live placement | Test plans | Review pools |
| --- | --- | --- | --- | --- |
| `u2-i-в-not-b` | 3231 | Guided in `u2-st-review-guided` | 0 | 0 |
| `u7-g-adverb-invariance-0` | 3236 | Absent | 0 | 0 |
| `u7-i-adverb-invariance-1` | 3237 | Absent | 0 | 0 |
| `u7-i-adverb-invariance-2` | 3238 | Absent | 0 | 0 |
| `u7-i-manner-1` | 3239 | Absent | 0 | 0 |
| `u7-st-check-adverb-invariance` | 3240 | Absent | 0 | 0 |
| `u7-st-guided-adverb-invariance-1` | 3241 | Absent | 0 | 0 |
| `ex-u29-punctuation-context-after` | 3611 | Absent | 0 | 0 |
| `ex-u29-punctuation-context-cause` | 3612 | Absent | 0 | 0 |
| `ex-u29-punctuation-context-pronoun` | 3613 | Absent | 0 | 0 |
| `ex-u29-punctuation-context-terminal` | 3614 | Absent | 0 | 0 |
| `u17-g-clock-0` | 3853 | Absent | 0 | 0 |
| `u17-i-calendar-date-2` | 3854 | Absent | 0 | 0 |
| `u17-i-clock-1` | 3855 | Absent | 0 | 0 |
| `u17-i-clock-2` | 3856 | Absent | 0 | 0 |
| `u29-i-punctuation-2` | 3857 | Absent | 0 | 0 |
| `u29-i-type-0` | 3858 | Absent | 0 | 0 |
| `u29-i-type-1` | 3859 | Absent | 0 | 0 |
| `u29-i-type-2` | 3860 | Absent | 0 | 0 |
| `u29-i-type-3` | 3861 | Absent | 0 | 0 |
| `u29-i-type-4` | 3862 | Absent | 0 | 0 |
| `u29-i-type-5` | 3863 | Absent | 0 | 0 |
| `u29-i-type-6` | 3864 | Absent | 0 | 0 |
| `u29-i-type-7` | 3865 | Absent | 0 | 0 |
| `u29-i-type-8` | 3866 | Absent | 0 | 0 |
| `u29-st-teach-punctuation-3` | 3867 | Absent | 0 | 0 |
| `u29-st-teach-punctuation-4` | 3868 | Absent | 0 | 0 |
| `u29-st-teach-recall` | 3869 | Absent | 0 | 0 |
| `u30-g-letter-names-0` | 3870 | Absent | 0 | 0 |
| `u30-i-letter-names-1` | 3871 | Absent | 0 | 0 |
| `u30-i-letter-names-2` | 3872 | Absent | 0 | 0 |

### Deterministic replay

A separate checkout started at `a38719c3`. The two builders were supplied from the pinned merge, then run from that checkout against its original pack and supporting files. Each used the checkout’s own catalog modules. A second clean-input POSIX replay reproduced the same three files. The POSIX test ran `python3 -I catalog/apply_t21_fix_a.py` followed by `python3 -I catalog/apply_t21_fix_b.py`. Both exited 0. The comparison read the output and the pinned file as bytes without Git filters or newline normalization.

| Replayed file | POSIX byte comparison |
|---|---|
| `app/src/main/assets/content/v2-curriculum.json` | Identical, 31,348,842 bytes. SHA-256 `1c12a21bda3e9eaeda3b6e41fbd7ba383993d0a9939a6f5ad9bcca7aedcc7c79`. |
| `catalog/content-checks.json` | Identical, 110,570 bytes. SHA-256 `409793675f40dbbee6825abed1a04387c8a359a1154328672043710725da987a`. |
| `app/src/test/resources/typed-key-citations.tsv` | Identical, 69,858 bytes. SHA-256 `c790513ad7d6448d5e8329d040f3507aa5a5de42067ce14c0040d3cf77b11605`. |

The pack’s pinned Git blob is `993be7b32411b99838aa458cb7e28124529f1d8a`, also the pack blob of replay commit `05104cbe` cited at WORK_QUEUE.md:3590. The raw Git object and the rebuilt pack matched. A supplementary Windows-native Python 3.12 replay with isolated mode and UTF-8 output wrote the same JSON followed by CRLF instead of LF. The native pack was one byte longer and had SHA-256 `8ab8fca3adb69ec49d12205d072cad16f9c19d91af05bd1ad96cec47f9ea5bf0`. The native replay’s default legacy console encoding also failed on its Cyrillic progress output without UTF-8. The exact POSIX replay required by D95a passes. The builders’ default output newline makes a platform-independent byte-identity claim fail.

## Owner-accepted S2 work

The following deferrals are excluded from the T24 blocker list. They apply to the named content only. The status CSV distinguishes a full acceptance from a finding whose other parts still need work.

| Scope | Owner authority | Deferred work |
|---|---|---|
| FS18, U17 | D83b, FINDINGS_DISPOSITION.csv:194–197 | Four whole-sentence quarter-hour translations. The remaining checks use the sourced clock reading. |
| T21-20, U11–15 | D90a | Broader verb recycling beyond the available frozen examples. |
| T21-30, U24/U29/U30 | D100b, WORK_QUEUE.md:3605 | Placing the seven optional short-adjective, abbreviation-example and word-order items. |
| T21-32, U21/U22 | D100b, WORK_QUEUE.md:3604 | Rewriting the specified object-reference and half-forms feedback. |
| T21-35, U24 | D100a, WORK_QUEUE.md:3598 | The placement near-duplicate retains its distinct distractor. D99 was withdrawn. |
| T21-36, U25 | D100b, WORK_QUEUE.md:3599 | Consolidating the duplicated name-form objective. |
| T21-37, U25 | D90b, D97e, WORK_QUEUE.md:3596 | Replacing the transliterated short-name items with a complete frozen Russian set. |
| T21-40, U29 | D90b, D100d/e, WORK_QUEUE.md:3597 | Punctuation exceptions stay with the book. The app checks the rule it teaches. |
| T21-41, U29 | D100b, WORK_QUEUE.md:3600 | Replacing register checks that the objective needs. |
| T21-42, U26 | D100b, WORK_QUEUE.md:3601 | Replacing the Russian labels used as keys and options. The false semantic assertion was removed. |
| T21-43, U26 | D100b, WORK_QUEUE.md:3602 | Replacing the specified postal and capital-letter items. |
| T21-47, U26–30 | D100b, WORK_QUEUE.md:3603 | Redesigning the listed letter-writing, dictionary, initialism and comparative choices. |
| Earlier U23, U26 and U30 retirements | D57a, D75a, D17b/D75b, FINDINGS_DISPOSITION.csv:124,168,182 | Completion within a period, full postal-address conventions and two unsupported dictionary-label checks. |

Other accepted S1 decisions include the U19 probability cue (D97e), the U17 feedback formula (D98c), the four U24/U27 test exemptions (D96c), U27’s 17-question plan (D100c) and the U29 typed-to-selection mapping (D100d). The audit preserves those dispositions. The omitted individual D96c records are a documentation finding about a granted exception.
