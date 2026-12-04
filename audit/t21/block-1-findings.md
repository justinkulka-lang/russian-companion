# T21 final curriculum audit — Block 1 (Units 1–5)

Auditor: Claude (PM). Pin: dd0ead9bd5a68990fe31f35cbee1b0706c538c74 (D87c). Inputs: digest-01..05.md (412162ca), SOURCE-NOT-FOUND.md, D89.

## Verdict

| Unit | Verdict | Blocking findings |
| --- | --- | --- |
| 1 | PASS | none |
| 2 | FAIL until T21-01 is fixed | T21-01 |
| 3 | PASS | none |
| 4 | PASS WITH CONDITIONS | T21-02 |
| 5 | PASS WITH CONDITIONS | T21-03 |

Every taught Russian form I checked is correct: letter names, the за́мок/замо́к and му́ка/мука́ stress pairs, final devoicing, the noun genders (including дя́дя and мужчи́на), the pronouns, the present forms of чита́ть, говори́ть, ви́деть, писа́ть and идти́, the typed transfer forms (зна́ю, зна́ют, рабо́таем, понима́ешь, слу́шает, слу́шаете), the question words, and the indeclinable nouns. Unit 1 and 2 typed shares are below 30% under the A2-23 exemption. Units 3–5 are at 33.3%.

## Findings

T21-01 · HIGH · Unit 2 · u2-i-dictation. The dictation plays кот and accepts only кот. The same unit teaches that код and кот end in the same sound at the end of a word said on its own (u2-st-devoicing), so a learner who hears the clip correctly cannot tell which word to type. The check's key cannot be determined from what the learner hears, so the check is invalid under A2-24. Fix: rebind this dictation to another verified Unit 2 clip with no homophone, if one exists. Otherwise accept код as a correct answer, with feedback that both spellings sound the same at the end of a word. Do not change the clip.

T21-02 · MEDIUM · Unit 4 · u4-i-nom-role-train and u4-i-nom-role-student. These are the only required checks for obj-u4-nominative. Both have two options, and the key is always "subject, nominative". The teaching in the preceding session states that exact answer for both clauses (D88a). A learner passes by always choosing the same option, so the check measures nothing. Fix: give the objective at least one check where the right answer is not "nominative subject", using a frozen-source Unit 3–5 clause that contains a direct object. If no sourced clause exists, change both items to guided practice and keep Unit 4 at 20 or more checked items with other sourced Unit 4 checks. Otherwise STOP and report.

T21-03 · MEDIUM · Unit 5 · obj-u5-prepositional. The unit is titled "prepositional case", but its required checks only translate whole phrases (О саде, я в Москве). The teaching never says that кни́ге and письме́ are the forms used after о, в and на; it calls them "the second form". The only form-level items (u5-i-prep-field-*) are guided, not checked, so the case itself is never assessed. Fix: rewrite the English teaching (u5-st-teach-prepositional-5 and -6) to name the prepositional case and the -е ending after о, в and на. Add at least one required typed check that asks for the form used in a supplied sourced phrase (key кни́ге from О книге, or письме́ from О письме), placed in u5-s-check.

T21-04 · LOW · Units 1–5 · learner text that reads as reviewer or implementation notes (A2-26 editorial). Examples: "Proposed Lesson 2" (u2-st-orient); "Marked example words are not installed" (u1-st-stress); "Handwriting assets are not installed" (u1-g-guided-print); "This list is the app's name inventory" (u1-st-teach-letter-names); "This guided step still does not score a whole word" (u1-g-guided-decoding); "Say decline for these nouns. Do not say they conjugate." (u3-st-teach-gender-5); "the supplied form for this entry" (U4 example notes); "Written punctuation is not listening practice" (U5 question feedback); "No new form needs to be invented" (u5-st-teach-indeclinable-4); repeated sentences in u1-st-orient, u1-st-pronunciation and every "Guided contrast" body ("Choose once with the explanation still in view. Practise with the explanation in view."). Fix: rewrite as plain learner-facing English, or delete.

T21-05 · LOW · Units 3 and 5 · Как дела? is glossed "How do you do?/How're things?". "How do you do?" is a formal greeting on introduction, not the meaning of Как дела?. Fix: use "How are things?" everywhere this gloss appears (teaching, examples, options, keys), consistently in U3 and U5.

T21-06 · LOW · Unit 3 · gloss and label inconsistencies. го́род is taught as "town" but its distractor rationale says "city"; ма́ма is taught as "mom" but the rationale says "mother"; "Three greetings" groups спаси́бо and пожа́луйста, which are not greetings; u3-st-teach-gender-1 opens with a quoted "So, in Russian, ...". Fix: align the English.

T21-07 · LOW · Unit 1 · u1-i-й-not-vowel keys "A consonant letter, not a vowel", but no teaching step says Й is a consonant. Fix: add one English sentence to u1-st-signs.

T21-08 · LOW · Unit 4 · "говори́ть — to speak" is the only infinitive glossed with "to". Fix: "speak".

T21-09 · LOW · Units 1–2 · letter-pair displays cite src-app-english-v2 instead of src-unicode-cyrillic (D89c). Fix: relabel the source only.

## D88a REVIEW dispositions (Block 1)

- u3-i-name-moya-sobaka, u3-i-name-chto-eto, u3-i-name-kto-eto: ACCEPTED. These are four-option meaning checks in the end-of-unit session, and no key is shown on the check screen.
- u4-i-stress-1f37b6b2: false positive (the digit key matched teaching text). ACCEPTED.
- u4-i-nom-role-train, u4-i-nom-role-student: see T21-02.

## Reviewed and accepted without change

- Binary classification items in Unit 5 (indeclinable/declinable) have mixed keys and taught nouns. Weak but valid.
- The Unit 2 alphabet session lists 15 letters and checks 9 of them. The unchecked letters are covered by the letter board and Unit 1.
- моя собака has no stress marks because its frozen source has none. Adding them would be composing; no change.
- Recognition of stress marks with the mark visible (U4 stress checks) matches the objective ("notice the written mark").
