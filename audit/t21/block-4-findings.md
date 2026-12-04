# T21 final curriculum audit — Block 4 (Units 16–20)

Auditor: Claude (PM). Pin: dd0ead9bd5a68990fe31f35cbee1b0706c538c74 (D87c). Inputs: digest-16..20.md (412162ca); pack checks run against the pinned v2-curriculum.json.

## Verdict

| Unit | Verdict | Blocking findings |
| --- | --- | --- |
| 16 | PASS | none (T21-25 also applies) |
| 17 | FAIL until T21-26 is fixed | T21-26, T21-25, T21-27, T21-28 |
| 18 | PASS WITH CONDITIONS | T21-25 |
| 19 | PASS WITH CONDITIONS | T21-25 |
| 20 | PASS WITH CONDITIONS | T21-29 |

The linguistic content of this block is correct and better explained than earlier blocks. I checked:
- instrumental -ом/-ем/-ой, -ами/-ями and -ым/-им with the spelling restriction
- means vs accompaniment vs location
- над/под/перед/между
- стать, остаться, казаться, оказаться
- ordinals
- one/two/five hours, years and minutes, including the 11–14 exception
- мне двадцать лет
- weekdays and months
- Который час? vs который-questions
- the четверть/пол-/без четверти clock systems
- comparatives (бо́льший, лу́чший, красне́е, бо́лее до́брый, наибо́льший, са́мый)
- который relative clauses, including с кото́рой
- отговорить/отговаривать and договориться/договариваться
- бы-conditionals with gender agreement
- должен/должна/должно/должны: obligation, likelihood and owing
- the five motion pairs, unidirectional vs multidirectional uses, пошёл (setting out), and шёл/отошёл/ездил/идём/ходит/летят

Typed shares are 35–80%.

## Findings

T21-25 · HIGH · pack-wide (shows up in Units 16–20; also in Units 1, 2, 7, 8, 10–15, 21, 23, 24 and 26–29) · a check's key is shown as an earlier check's cue in the same check sequence. I scanned the pinned pack. In 96 required checks across 21 units, the key had already been displayed as the cue of an earlier item in that unit's check sequence. Examples:
- u18-i-type-woman's cue is Человек, который изменил мир, the key of the next item u18-i-type-man, and vice versa.
- u17-i-type-odin-chas's cue два часа is the key of u17-i-type-dva-chasa.
- u11-i-type-chital and u11-i-type-chitala are each other's cue and key.
- u19-i-type-spal-by and u19-i-type-spala-by are each other's cue and key.

RA-FIX's one-question-at-a-time rule stops same-screen disclosure, but the learner still sees the answer one screen earlier. This is an A2-24 "key shown before its check" failure, and the A2-24 diagnostic does not detect it, because it only checks the same screen.

Fix:
(a) Where the cue is decoration, because the prompt already names the target in English (U17 count/ordinal typed items, U18 typed phrase and question items), remove the cue or replace it with the unit's dictionary or base form.
(b) Where the cue is the base a transformation needs (paradigm items), reorder each check step, and the unit-test and cumulative-review sequences, so that no key appears as an earlier cue.
(c) Where two items cue each other, change one cue to another shipped form of the same word, such as the infinitive or dictionary form (for example, cue чита́ть for u11-i-type-chitala). Never compose Russian.
(d) Extend the A2-24 diagnostic so it is sequence-aware: within a check step sequence, the unit test and cumulative review, flag any check whose normalized key equals a cue, option or feedback text already displayed. Enforce 0 in the validator. Report the count before and after.

T21-26 · HIGH · Unit 17 · composed Russian (D89b ruling). The date 15 мая 1996 г. appears in u17-i-calendar-date-2 (cue and feedback) and in u17-st-teach-calendar-date-1. No frozen source contains it: мая, г. and the digits were sourced separately and assembled, which the frozen-source rule forbids. Ruling: retire u17-i-calendar-date-2 with an OWNER_ACCEPTED "taught by the Penguin book; deferred to S2" row, and delete the sentence "15 мая 1996 г. means 15 May 1996." from the teaching step. Keep the sourced 28 августа 2017 г. example. Unit 17 keeps 36 checked items (A2-23 still met). Retire or re-point the provenance records that existed only for the assembled date (D78a).

T21-27 · MEDIUM · Units 6, 16 and 17 (most acute in 17) · teaching steps script the exact answer to an item that is checked later. Examples:
- "For the shown четверг, select Thursday. For the shown воскресенье, select Sunday." Those are exactly u17-i-weekdays-1/2.
- "For Июнь select June, and for Декабрь select December." Those are exactly u17-i-months-1/2.
- "For the first ordinal, choose пе́рвый; for the second … второ́й; for the third … тре́тий."
- U16: "Given до́м and an instrumental singular request, choose до́мом"; "Given an instrumental plural request, choose кни́гами"; "For a plural instrumental request select хоро́шими".
- U6: "For стол choose мо́й".

The check then tests the scripted pair. Fix (English only): delete the "for X select Y" sentences; the rules and example lists already present are sufficient.

T21-28 · MEDIUM · Unit 17 · example cards are attached to the wrong teaching steps. u17-st-teach-quarter-hour-3's text discusses 7.15 and 9.15 but displays the 4.30 and 2.45 examples. -4 discusses 4.30 and 1.30 but displays 13.00 and 9.15. -5 discusses 2.45 and 8.45 but displays 1.30 and 8.45. Fix: attach each existing example to the step that discusses it.

T21-29 · MEDIUM · Unit 20 · Unit 20 has one teaching session followed immediately by its check session. u20-st-teach-forms is a verbatim answer list for the typed checks ("шёл is the masculine past form of идти́, пошёл of пойти́ … идём is the we form of идти́ … летят is the unidirectional they form"). The directionality checks reuse the teaching's labels word for word. All 20 checks are D88a REVIEW. Fix (structure only): split u20-s-motion into two sessions (meanings and directionality; forms), and move u20-s-book so that it sits between the teaching and u20-s-checks. Rewrite u20-st-teach-forms as a table-style list of pairs and forms without the "Practise writing each of these forms" instruction. Keys are unchanged.

T21-30 · LOW · Unit 17 · three items with no session placement (u17-g-clock-0, u17-i-clock-1, u17-i-clock-2: Который час? → What time is it?). They are unreachable and not counted. Fix: place u17-g-clock-0 in the optional obj-u17-clock-vocabulary step, or delete all three along with their unused provenance.

T21-31 · LOW · Units 17 and 19 · cues that are raw source fragments: "This is used after the half hour.", "This option is always available.", "In Russian we can state the number of minutes into the hour which is in progress.", "(with a verb) Used to express likelihood. Usually translated as "should"." The feedback is then built from them ("This option is always available. corresponds to в двенадцать часов десять минут."). u17-i-calendar-date-1 tests the English term "the expanded form", which is source terminology, not Russian. Fix: plain English cues and feedback; replace the terminology key with a meaning question if a sourced option exists; otherwise leave the item and rewrite only its prompt and feedback.

T21-15 (extended) · LOW · glosses that are labels: U17 ordinal notes read "Ordinal numbers"; U19 conditional notes read "a male speaker"/"a female speaker" without the meaning ("I would sleep"); the U20 пошёл note reads "beginning of a movement". Fix: add the meaning.

T21-04 (extended) · LOW · reviewer-voice: U20 "There is no additional relative clause in this displayed sentence"; "do not substitute a translation of a different example"; U16 "Review the verb meanings above before retrying. The second form means remain."

## D88a REVIEW dispositions (Block 4)

- U16 ×4, U17 ×2, U18 ×10 and U19 ×4: ACCEPTED (recall in the end-of-unit session). The U18 and U19 typed items are covered by T21-25.
- U20 ×20: see T21-29.

## Reviewed and accepted without change

- Binary count-phrase items in U17 (one/two/five) are valid; their keys vary.
- U18's typed full-sentence and question items (Которое яблоко моё? etc.) are valid once T21-25 removes the sibling cues.
- The U17 clock reading "в шесть часов → 18.00" depends on the concert context, and the teaching says so.
