# T21 final curriculum audit — Block 6 (Units 26–30)

Auditor: Claude (PM). Pin: dd0ead9bd5a68990fe31f35cbee1b0706c538c74 (D87c). Inputs: digest-26..30.md (412162ca); pack scans against the pinned v2-curriculum.json.

## Verdict

| Unit | Verdict | Blocking findings |
| --- | --- | --- |
| 26 | PASS WITH CONDITIONS | T21-42, T21-43 |
| 27 | PASS WITH CONDITIONS | T21-44 |
| 28 | PASS WITH CONDITIONS | T21-45 |
| 29 | FAIL | T21-39 (also T21-40, T21-41) |
| 30 | PASS WITH CONDITIONS | T21-46 |

The Russian checked here is correct: word-order focus readings; Вы/Вас/Вам capitalisation in letters; the address abbreviations г./ул./д./кв.; the letter formulas Здравствуйте!, Уважаемый Иван Иванович, к настоящему письму прилагается, С уважением; кто-то/куда-нибудь/кое-какие; сде́ланный/напи́санный/уби́тый/прочи́танный with their long and short forms; обсужда́емый/оставля́емый; the verbal adverbs думая, учась, читая, сказав, научившись, устав, войдя; чита́ющая/чита́вшая/живу́щие; но́вый vs нов/нова́/но́во/новы́ and the invariant беж; participial-phrase comma placement; СССР (masculine) and США (plural), both indeclinable; в МИД/в МИДе; Пусть/Да будет vs бы; the U1 letter names гэ…эль.

## Findings

T21-39 · HIGH · Unit 29 · the typed requirement is met only by re-testing Unit 28. All nine typed checks (u29-i-type-0..8: думая, учась, сказав, научившись, войдя, устав писать, отдыхал читая, стоит, сложа руки) repeat Unit 28 recall items (u28-i-type-*). None tests a Unit 29 construct. The "Forms to type later" teaching step is a bare list with no glosses. Without these items Unit 29's typed share is 0%. Fix: replace u29-i-type-0..8 with typed items keyed to Unit 29's own shipped forms, cued by English description: чита́ющая (reading, present active, feminine singular), чита́вшая (reading, past active, feminine singular), живу́щие (living, present active, plural), но́вый (new, long form, masculine singular), нов, нова́, но́во, новы́ (new, short form; masculine, feminine, neuter, plural) and беж (beige, invariant). All are verbatim shipped text, so nothing is composed. Retire the old IDs with OWNER_ACCEPTED rows (still tested in U28), delete u29-st-teach-recall, and rewrite the binder model answer to the new nine forms.

T21-40 · MEDIUM · Unit 29 · the punctuation teaching is copy-pasted. u29-st-teach-punctuation-3 ("pronoun and cause exceptions") and -4 ("continuing clause and sentence end") repeat the body of -1 word for word. Their four examples (context-pronoun/-cause/-after/-terminal) all show the same sentence. The exceptions are never taught, yet кроме тех случаев and запятая ставится только перед причастным оборотом appear as distractors. Fix: delete teach-3 and teach-4 with their duplicate examples; replace the untaught distractors in u29-g-punctuation-0 and u29-i-punctuation-1 with the other taught label only (binary accepted); add an OWNER_ACCEPTED S2 row saying the exceptions stay with the book.

T21-41 · MEDIUM · Unit 29 · the register checks are tautological. u29-i-register-1..5 ask the learner to pick the teaching sentence verbatim ("the adverbial opening is the bookish option in this pair").
- register-1 and register-2 duplicate u29-g-bookish-note-0 and u29-i-bookish-note-1.
- register-3, -4 and -5 test claims about the scope of the pair; -4 and -5 have no Cyrillic at all.

Fix: retire u29-i-register-1..5 with OWNER_ACCEPTED rows and keep the u29-s-gap-register teaching and guided item. After T21-39 and T21-41, Unit 29 has 24 checked items, 9 typed (37.5%).

T21-42 · MEDIUM · Unit 26 · the indefinite-pronoun options are untranslated Russian academic labels (референтность и неизвестность говорящему; являются нереферентными; референтный денотативный статус слабой определённости). The teaching body also has a false sentence: "The example В доме действительно кто-то был can also be used with a meaning of куда-нибудь." Fix (English only): delete that sentence; change the options and keys of u26-g-indefinite-0 and u26-i-indefinite-1/2 to the taught English: "a particular one unknown to the speaker" (-то), "no particular one; any" (-нибудь), "a particular one known to the speaker but not the listener" (кое-). Keep the Russian labels only as example notes.

T21-43 · MEDIUM · Unit 26 · the postal and capital-letter checks are ill-formed.
- u26-i-postal-1/2/3 use unrelated fragments as cues: кв. 15 for the recipient question, Москва for the street question and Иванову for the postcode question. The Иванову cue points at a distractor.
- u26-i-vy-capital-1/2 (and the guided item) always have the key "capital letter", and the cue displays the answer.

Fix: give the postal items no cue (the prompt alone) or the full three-line address. Rewrite the capital-letter items to test the taught meaning in English: "In a personal letter, what can the capital in Вас signal?" with "respectful address to one recipient" / "address to several people" / "only the start of a sentence".

T21-44 · MEDIUM · Unit 27 · checks miss their constructs.
- u27-i-present-passive-1/2 test оставля́ем "we leave" and оставля́ть "to leave", which are a finite verb and an infinitive, not participles.
- u27-i-comp-2 and -3 share a cue, and their distractors are absurd ("the book wrote Ivan").
- The typed cues "killed" and "read" do not say which form is wanted; убит and читал are equally valid answers.

Unit 27 sits exactly at the 20-item floor, so nothing can be retired. Fix: reword the two present-passive prompts as supporting-form contrasts and keep them optional; replace the comp-2 distractors with plausible English ("Ivan read the book"; "the book was written by Ivan"); extend the two typed cues with "long form, masculine singular nominative, past passive".

T21-45 · MEDIUM · Unit 28 · the verbal adverbs have no formation statement. The examples are only labelled "Imperfective form"/"Perfective form", and the 14 typed recall items are glossary memorisation. Also, the multiple-choice check section (u28-s-checks) runs before the recall section (u28-s-recall-checks), and its cues and options show the keys of u28-i-type-6..14; this is the same class as T21-25. Fix: move u28-s-recall-checks ahead of u28-s-checks. Add one English teaching sentence describing the shipped examples: imperfective думая, учась, читая end in -я/-а(сь); perfective сказав, научившись, устав end in -в/-вшись; perfective войдя ends in -я.

T21-46 · MEDIUM · Unit 30 · the eight typed letter-name items (u30-i-type-0..7) are placed in two CHECK steps, u30-st-check-letter-names and u30-st-check-typed, so the learner answers each one twice. In the first step, the multiple-choice items u30-i-native-name-b/v show бэ and вэ immediately before the typed Б and В items. Fix: remove the eight typed IDs from u30-st-check-letter-names, and put u30-st-check-typed first. гэ…эль are taught in Unit 1 (u1 session 9); add that verbatim reference line as a U30 teaching example so the review has a visible source. Add a validator rule that an item ID may appear in only one step. The U1 cumulative step is the only allowed exception, and it is already listed.

T21-47 · LOW · Units 26–30 · weak distractors and same-session repeats:
- reviewer-voice distractors: "a part-of-speech label does not state the furniture sense" (U30 dictionary) and "every unfamiliar recipient forbids any greeting translated as dear" (U26);
- u30-i-dictionary-1 ≈ -3 (на столе / table);
- u30-g-initialism-use ≈ u30-i-initialism-ussr and u27-g-comp-1 ≈ u27-i-comp-1 (T21-33 class);
- u29-i-active-1/2 always have the key "in the present"; only three active participles are shown and formation is not stated (T21-10 class).

Fix: replace the meta distractors with the other taught gloss, change the guided items under the T21-33 rule, and accept the rest.

T21-27 (extended) · teaching that scripts check answers: U27 "Choose we leave for the finite form and to leave for the infinitive"; U30 "Select that supplied grouping when asked about гороно here", "A question about the first mark therefore selects street", "Choose building for this supplied mark", "Choose the imperative label for the two let examples".

T21-04 (extended) · reviewer-voice: U29 orient "Proposed Unit 29 uses active lines…"; U29 "The correct glosses remain in Vocabulary Lab…"; U30 "The new checks show the letter…", "The optional heading question is reference literacy and cannot satisfy the language checks"; U27 "do not invent an unlisted form from this small set".

T21-32 (extended) · garbled feedback: U26 "it begins with a capital letter in personal letters and official papers. capital letter.", "к настоящему письму прилагается with enclosed please find."; U29 punctuation feedback repeats the key three times; U30 tails repeat the key.

T21-30 (extended) · items with no session placement: U29 ×4 (u29-g-short-adjective-0, u29-i-short-adjective-1/2, u29-i-punctuation-2); U30 ×6 (u30-g-letter-names-0, u30-i-letter-names-1/2, u30-g-abbrev-examples-0, u30-i-abbrev-examples-1/2). These belong to optional objectives that have no session. Place them in one optional session per unit or delete them along with their objectives.

## D88a REVIEW dispositions (Block 6)

- U26 ×5 (address/postal): ACCEPTED. The marks are taught in u26-s-address-notation before the book session.
- U27 ×6 (typed and stress): ACCEPTED. сде́ланный and напи́санный are taught in u27-s-passive; прочи́танный is in the stress-reference session.
- U29 ×2 (type-5/6): moot under T21-39.
- U30 dictation стол: ACCEPTED.

## Reviewed and accepted without change

- U30 address-mark checks repeat U26 verbatim; accepted as cumulative review, which matches the objective title.
- U30 capstone and particle checks are binary.
- U27 stress checks show the accent marks; recognising the marked vowel is the construct.
- The "had been read" gloss for книга прочитана is kept as supplied.
