# T21 final curriculum audit — Block 5 (Units 21–25)

Auditor: Claude (PM). Pin: dd0ead9bd5a68990fe31f35cbee1b0706c538c74 (D87c). Inputs: digest-21..25.md (412162ca); pack scans against the pinned v2-curriculum.json.

## Verdict

| Unit | Verdict | Blocking findings |
| --- | --- | --- |
| 21 | PASS WITH CONDITIONS | T21-25 (cloze cues) |
| 22 | PASS | none |
| 23 | PASS WITH CONDITIONS | T21-33 |
| 24 | PASS WITH CONDITIONS | T21-34, T21-35 |
| 25 | PASS WITH CONDITIONS | T21-36, T21-37 |

The Russian checked here is correct:
- свой agreement with the possessed noun, including своей in the genitive under negation
- себя vs его
- the conjunctions чтобы, если, потому что, хотя
- one/two–four/five counting with the 11–14 rule; двум/двумя; обоим/обеим/обоими/обеими; о двух/об обоих/о полутора
- полтора/полторы + genitive singular; полутора + plural oblique cases
- the collectives дво́е/тро́е/че́тверо
- decade, part-of-period, во время, в течение, перед + instrumental, после + genitive, через, назад
- не before a verb or predicate; нет + genitive; никто/ничто + не; не́кого/не́кто
- the scope of не (Мне не холодно vs Не мне холодно) and the word-order focus readings
- имя/отчество/фамилия, -ович/-овна, Как Вас зовут / Меня зовут, Извините/извини, and the name-form categories from the source

Typed shares are 30–71%.

## Findings

T21-33 · MEDIUM · Units 1, 2, 23 and 24 · required checks are identical to guided-practice items. These checks repeat a guided item the learner has already answered with feedback, with the same cue, key and options:
- u1-i-а-identity and u2-i-print-б are the same item ID placed in both a GUIDED and a CHECK step
- u1-g-guided-confusable ≈ u1-i-р-not-p
- u23-g-ranges-0 = u23-i-ranges-2
- u23-g-during-event-0 = u23-i-during-event-2
- u23-g-duration-0 = u23-i-duration-2
- u24-g-alternation-0 = u24-i-alternation-genitive
- u24-g-concord-0 = u24-i-concord-2

Fix: change the guided item, never the check. Either practise a different taught pair or reverse the direction (English cue with Russian options), using shipped text only. For U1 and U2, place a different existing item in the guided step. Add a validator rule: no required check may share cue, key and options with a guided item in the same unit.

T21-34 · MEDIUM · Unit 24 · the кни́ги gloss is wrong. "Я не ви́жу кни́ги — I don't see any books", and the teaching says "The ending in кни́ги is not unambiguous genitive plural." Here кни́ги is genitive singular, which gives the indefinite reading "I don't see a book / any book". The genitive plural would be книг. Fix (English only): gloss "I don't see a book (any book)"; teaching: "кни́ги here is genitive singular, used for the indefinite 'not a single book' reading; кни́гу (accusative) refers to a specific book." Update the guided item, both alternation checks and the option rationales consistently, keeping the two options distinct.

T21-35 · MEDIUM · Unit 24 · duplicate checks. u24-i-placement-1 and u24-i-placement-2 have the same cue (Не мне холодно.) and the same key. Fix: retire u24-i-placement-2 with an OWNER_ACCEPTED row. Unit 24 keeps 22 checked items, 9 typed (41%). The constant-key concord pair (u24-i-concord-1/2 → не) is accepted, because recognising the predicate particle is the construct.

T21-36 · MEDIUM · Unit 25 · a duplicated objective. obj-u25-documented-name-form repeats obj-u25-nickname-rule: the teaching steps are repeated (Марюня/Машенька/Сашка), u25-i-name-form-1 = u25-i-nickname-rule-1 (Машенька) and u25-i-name-form-2 = u25-i-nickname-rule-2 (Сашка). Fix: retire u25-i-name-form-1 and u25-i-name-form-2 with OWNER_ACCEPTED rows. Unit 25 keeps 21 checked items, 7 typed (33%). Merge the duplicate teaching into the nickname-rule session, and move u25-i-name-form-base there.

T21-37 · MEDIUM · Unit 25 · short names are taught and tested only in English transliteration (Sasha, Alyosha, Dima, Misha, Lena, Olya, Natasha, Katya). The learner never sees Саша, Алёша or Дима, so the check measures English name trivia, not Russian. Fix: search the Unit 21–25 frozen sources (lichnoe-imya and the related pages) for the Russian short forms. If Саша, Алёша and Дима occur verbatim, show them in the teaching and make the options and keys of u25-g-diminutives-0 and u25-i-diminutives-1/2 the Russian forms. If they do not occur, keep the items and add an OWNER_ACCEPTED S2 row recording the gap. Never compose the Russian forms.

T21-38 · LOW · Unit 25 · u25-i-type-polite-apology and -familiar-apology require capitalisation ("with an initial capital", "starting with lowercase"). Capitalisation is not the construct. Fix: remove those phrases, and confirm that the typed scorer is case-insensitive for these items. Option labels and the u25-i-address-3 cue are oblique-case fragments of the source sentence (отстранённо-официального регистра, полному имени); accepted, because they are glossed.

T21-32 · LOW · cross-unit · the feedback template produces garbled text: "Compare "двум" with "Дательный".<br>…" and 'In context: "In the nominative and accusative".' (U21, U22); "It was me who went to the shop.. This is the speaker is the person in focus." and "This is the experiencer is contrasted." (U24); "matches before: earlier than the named reference event" (U23); the double full stops; "subject:the" (U21). Fix: regenerate the feedback strings as plain sentences ("двум is the dative form."). Do not change keys.

T21-25 (extended) · Unit 21 · the paired cloze items reveal each other's keys. u21-i-type-svoyu's cue shows жену́ and u21-i-type-zhenu's cue shows свою́; u21-i-type-rasskazala's cue shows своём, the key of u21-i-type-svoem; u21-i-type-nadela's cue shows свои́, the key of u21-i-type-svoi. The typed conjunction items cue each other (чтобы ↔ если, хотя ↔ потому что), though the prompt already names the meaning. Same fix as T21-25: reorder, or blank both slots in a shared cue only where the source sentence allows it; remove the decorative conjunction cues.

T21-30 (extended) · u24-g-word-order-contrast-0 has no session placement.

T21-04 (extended) · reviewer-voice: U22 teaching steps that carry rationale and check text ("Find another counting phrase in the two-through-four group, rather than translating the cue."; "Here, че́тверо is a collective but has the wrong quantity for three."; "The alternative translation one and a half hours … names hours"); U24 "A pronunciation label is not a translation"; U25 "Use only the documented forms in this exercise. Use only the forms taught in this exercise."

## D88a REVIEW dispositions (Block 5)

- U21 ×6 (purpose conjunctions): ACCEPTED. The cues are covered by T21-25.
- U22 ×2 (collectives): ACCEPTED.
- U23–U25: no rows. These units place the book and direction sessions between teaching and checks.

## Reviewed and accepted without change

- U22 uses Russian case names (Дательный/Творительный/Предложный) as options; they are taught with English glosses.
- U23's twenty checks are ten expressions in both directions. Once T21-25's ordering is applied, this is a valid production/recognition design.
- The tutor tasks in U23 (за + perfective) and U24 (case under negation) send the remaining Penguin topics to the tutor and the book, as the unit titles promise.
