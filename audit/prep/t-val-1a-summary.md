# T-VAL-1a · D62f synthesis provenance scan

Pinned `main` at `2744a186057adf3052a09da7fe4e7a578b0e42f6`. The scan covered 14,325 populated learner fields, 10,307 Cyrillic segment occurrences and 75 hash-verified frozen source files. No app files or tests were changed.

## What the counts mean

- The CSV has one row per occurrence, including repeated text across answer keys, options and typed accepted answers. It follows `V2LearnerFields` for Units 1–30, including references, binder and tutor tasks, review copy and the declared answer key. It excludes app-wide notices (unit 0) and internal assessment metadata. The scan includes learner-facing distractor rationales.
- A segment is a contiguous run of Cyrillic words and their accents, with internal hyphens and horizontal spacing retained. Other punctuation and line breaks end a run. The comparison preserves case and ё under NFC. OpenRussian stress apostrophes are read as acute accents on their recorded vowels. The comparison does not strip wiki or HTML tags from the frozen witness.
- Evidence is limited to explicit item and field citations, provenance on linked objectives that ships the segment or a stress variant, and matching source records for references. The scanner checks the referenced span hash and the file and revision in the frozen inventory. An occurrence elsewhere in the same unit or outside the cited span cannot qualify it.
- `FROZEN` means exact cited frozen text. `FROZEN-UNSTRESSED` means only the accent-stripped comparison matched. `SYNTHESIS-ONLY` means a scoped synthesis record matched in shipped or original text and no scoped frozen witness met either comparison. `NONE` means no qualifying scoped evidence matched. The CSV lists the matching record IDs for the assigned class.

## Counts

| Unit | FROZEN | FROZEN-UNSTRESSED | SYNTHESIS-ONLY | NONE |
|---:|---:|---:|---:|---:|
| **Total** | **8,993** | **21** | **278** | **1,015** |
| 1 | 72 | 0 | 0 | 594 |
| 2 | 106 | 0 | 0 | 379 |
| 3 | 144 | 0 | 0 | 0 |
| 4 | 277 | 0 | 19 | 33 |
| 5 | 219 | 12 | 0 | 0 |
| 6 | 391 | 0 | 5 | 1 |
| 7 | 767 | 0 | 0 | 0 |
| 8 | 520 | 0 | 0 | 2 |
| 9 | 577 | 0 | 4 | 3 |
| 10 | 490 | 0 | 0 | 2 |
| 11 | 287 | 0 | 0 | 0 |
| 12 | 428 | 6 | 8 | 0 |
| 13 | 262 | 0 | 3 | 1 |
| 14 | 238 | 0 | 0 | 0 |
| 15 | 237 | 1 | 0 | 0 |
| 16 | 343 | 0 | 1 | 0 |
| 17 | 406 | 0 | 32 | 0 |
| 18 | 173 | 0 | 0 | 0 |
| 19 | 156 | 0 | 18 | 0 |
| 20 | 205 | 0 | 16 | 0 |
| 21 | 225 | 0 | 13 | 0 |
| 22 | 450 | 2 | 33 | 0 |
| 23 | 116 | 0 | 0 | 0 |
| 24 | 315 | 0 | 0 | 0 |
| 25 | 388 | 0 | 0 | 0 |
| 26 | 369 | 0 | 24 | 0 |
| 27 | 92 | 0 | 79 | 0 |
| 28 | 117 | 0 | 0 | 0 |
| 29 | 284 | 0 | 19 | 0 |
| 30 | 339 | 0 | 4 | 0 |

## Validator paths at the pinned commit

- `validateLateUnitRussian` builds a Unit 26–30 set from every record’s shipped and original text. `admittedRegion` tests membership after optional terminal punctuation removal and has no source-type filter. [V2Validator.kt 2180–2201](https://github.com/justinkulka-lang/russian-companion/blob/2744a186057adf3052a09da7fe4e7a578b0e42f6/app/src/main/java/dev/russiancompanion/v2/curriculum/V2Validator.kt#L2180-L2201)
- `validateItem` can satisfy its secondary Cyrillic accepted-answer binding with synthesis shipped text if the source and objective match. The separate `typedKeyCitationErrors` check still requires frozen provenance. [V2Validator.kt 5135–5145](https://github.com/justinkulka-lang/russian-companion/blob/2744a186057adf3052a09da7fe4e7a578b0e42f6/app/src/main/java/dev/russiancompanion/v2/curriculum/V2Validator.kt#L5135-L5145) · [V2Validator.kt 5889–5916](https://github.com/justinkulka-lang/russian-companion/blob/2744a186057adf3052a09da7fe4e7a578b0e42f6/app/src/main/java/dev/russiancompanion/v2/curriculum/V2Validator.kt#L5889-L5916)
- `validateAuthoredEnglish` uses every unit record’s shipped text for host-span coverage and exact answer, option and accepted-answer membership. `unboundLetters` covers Cyrillic letters as well as English letters. [V2Validator.kt 5637–5641](https://github.com/justinkulka-lang/russian-companion/blob/2744a186057adf3052a09da7fe4e7a578b0e42f6/app/src/main/java/dev/russiancompanion/v2/curriculum/V2Validator.kt#L5637-L5641) · [V2Validator.kt 5673–5694](https://github.com/justinkulka-lang/russian-companion/blob/2744a186057adf3052a09da7fe4e7a578b0e42f6/app/src/main/java/dev/russiancompanion/v2/curriculum/V2Validator.kt#L5673-L5694) · [V2Validator.kt 5725–5740](https://github.com/justinkulka-lang/russian-companion/blob/2744a186057adf3052a09da7fe4e7a578b0e42f6/app/src/main/java/dev/russiancompanion/v2/curriculum/V2Validator.kt#L5725-L5740)
- `markedSentenceSourceErrors` uses shipped text from any known source with a record ID, including synthesis, when checking marked sentences. The separate `frozenFactSourceErrors` check requires frozen evidence for fact markers. [V2Validator.kt 5954–5989](https://github.com/justinkulka-lang/russian-companion/blob/2744a186057adf3052a09da7fe4e7a578b0e42f6/app/src/main/java/dev/russiancompanion/v2/curriculum/V2Validator.kt#L5954-L5989) · [V2Validator.kt 5993–6009](https://github.com/justinkulka-lang/russian-companion/blob/2744a186057adf3052a09da7fe4e7a578b0e42f6/app/src/main/java/dev/russiancompanion/v2/curriculum/V2Validator.kt#L5993-L6009)
- `structureValid` resolves cue, answer and distractor records without a frozen-file requirement at that step. `classifyRelation` can accept content-audit and original-synthesis tuples. This is structural evidence. [V2Validator.kt 3844–3887](https://github.com/justinkulka-lang/russian-companion/blob/2744a186057adf3052a09da7fe4e7a578b0e42f6/app/src/main/java/dev/russiancompanion/v2/curriculum/V2Validator.kt#L3844-L3887) · [V2Validator.kt 3687–3695](https://github.com/justinkulka-lang/russian-companion/blob/2744a186057adf3052a09da7fe4e7a578b0e42f6/app/src/main/java/dev/russiancompanion/v2/curriculum/V2Validator.kt#L3687-L3695) · [V2Validator.kt 3518–3577](https://github.com/justinkulka-lang/russian-companion/blob/2744a186057adf3052a09da7fe4e7a578b0e42f6/app/src/main/java/dev/russiancompanion/v2/curriculum/V2Validator.kt#L3518-L3577)
- The pack-wide `validateProvenance` Cyrillic gate runs separately, using `frozenShippedTextByUnit` and `isFrozenSourceRecord` to exclude synthesis, with explicit alphabet and allowlist exceptions. The unfiltered `shippedByUnit` local in `validateProvenance` is unused. [V2Validator.kt 5440–5446](https://github.com/justinkulka-lang/russian-companion/blob/2744a186057adf3052a09da7fe4e7a578b0e42f6/app/src/main/java/dev/russiancompanion/v2/curriculum/V2Validator.kt#L5440-L5446) · [V2Validator.kt 5594–5622](https://github.com/justinkulka-lang/russian-companion/blob/2744a186057adf3052a09da7fe4e7a578b0e42f6/app/src/main/java/dev/russiancompanion/v2/curriculum/V2Validator.kt#L5594-L5622) · [V2Validator.kt 5932–5941](https://github.com/justinkulka-lang/russian-companion/blob/2744a186057adf3052a09da7fe4e7a578b0e42f6/app/src/main/java/dev/russiancompanion/v2/curriculum/V2Validator.kt#L5932-L5941)

## Limits and follow-up evidence

- The late-unit membership path has an exact synthesis match for 38 scan occurrences that lacked a qualifying frozen witness (Unit 26 9, Unit 27 15, Unit 29 10, Unit 30 4). This measures that path’s membership rule on its own. Full validation also runs the separate pack-wide gate.
- All occurrences received a class. The literal scan found 977 occurrences consisting of known alphabet glyphs or groups without a qualifying pinned record. The letter registry has source IDs but no matching frozen record/span hash for those displays. The validator explicitly allows the alphabet forms in Units 1–2.
- Counts can overlap. Of the synthesis-only and none rows, 172 have an additional candidate whose span would match in a simple markup-stripped view. 119 have an exact frozen record elsewhere in the same unit. 7 have an additional candidate after case folding. 51 have a linked native record whose shipped text matches while the stricter span comparison does not establish the witness.
- The scan checks textual backing and attribution. It does not assess translation, grammatical claims or release readiness.

## Top flagged segments by unit

Up to 20 distinct segment/class pairs per unit, ranked by occurrence count. The reference column gives one learner field from the CSV.

### Unit 1

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| NONE | `А` | 33 | `ex-letter-0410.display` |
| NONE | `Р` | 24 | `ex-letter-0420.display` |
| NONE | `Е` | 20 | `ex-letter-0415.display` |
| NONE | `Ь` | 20 | `ex-letter-042c.display` |
| NONE | `а` | 20 | `ex-letter-0410.display` |
| NONE | `Я` | 19 | `ex-letter-042f.display` |
| NONE | `Н` | 18 | `ex-letter-041d.display` |
| NONE | `Й` | 17 | `ex-letter-0419.display` |
| NONE | `Ё` | 16 | `ex-letter-0401.display` |
| NONE | `М` | 16 | `ex-letter-041c.display` |
| NONE | `Ъ` | 16 | `ex-letter-042a.display` |
| NONE | `Б` | 15 | `ex-letter-0411.display` |
| NONE | `Т` | 15 | `ex-letter-0422.display` |
| NONE | `У` | 15 | `ex-letter-0423.display` |
| NONE | `В` | 14 | `ex-letter-0412.display` |
| NONE | `О` | 14 | `ex-letter-041e.display` |
| NONE | `Э` | 14 | `ex-letter-042d.display` |
| NONE | `Ю` | 13 | `ex-letter-042e.display` |
| NONE | `И` | 12 | `ex-letter-0418.display` |
| NONE | `С` | 12 | `ex-letter-0421.display` |

### Unit 2

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| NONE | `к` | 21 | `ref-u2-pairs.detail` |
| NONE | `Щ` | 17 | `u2-i-print-ц.distractorRationales[0]` |
| NONE | `Ж` | 15 | `u2-i-print-ж.answer` |
| NONE | `К` | 15 | `u2-i-print-ж.distractorRationales[0]` |
| NONE | `Ц` | 15 | `u2-i-print-ц.answer` |
| NONE | `щ` | 15 | `u2-i-print-ц.distractorRationales[0]` |
| NONE | `д` | 14 | `ref-u2-pairs.detail` |
| NONE | `т` | 14 | `ref-u2-pairs.detail` |
| NONE | `Б` | 13 | `ex-print-letter-0411.display` |
| NONE | `Ш` | 13 | `u2-i-print-ш.answer` |
| NONE | `г` | 13 | `ref-u2-pairs.detail` |
| NONE | `ж` | 12 | `u2-i-print-ж.answer` |
| NONE | `ц` | 12 | `u2-i-print-ц.answer` |
| NONE | `Ч` | 11 | `u2-i-print-ч.answer` |
| NONE | `б` | 11 | `ex-print-letter-0411.display` |
| NONE | `ш` | 11 | `u2-i-print-ш.answer` |
| NONE | `В` | 10 | `ex-letter-0412.display` |
| NONE | `Г` | 9 | `u2-i-print-г.answer` |
| NONE | `Д` | 9 | `u2-i-print-д.answer` |
| NONE | `Э` | 9 | `u2-i-print-э.answer` |

### Unit 4

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| SYNTHESIS-ONLY | `чита́ть` | 9 | `obj-u4-present-typing.title` |
| SYNTHESIS-ONLY | `мы` | 6 | `u4-g-type-делать-мы.feedback` |
| SYNTHESIS-ONLY | `Муж говорит` | 3 | `u4-g-nominative-1.feedback` |
| NONE | `говори́ть` | 3 | `ex-u4-stress-1f37b6b2.display` |
| NONE | `писа́ть` | 3 | `ex-u4-stress-2114b12f.display` |
| NONE | `чита́ть` | 3 | `ex-u4-stress-6f15e9f1.display` |
| NONE | `вы` | 2 | `u4-i-type-слушать-вы.feedback` |
| NONE | `знать` | 2 | `u4-i-type-знать-они.promptLetter` |
| NONE | `он` | 2 | `u4-i-type-слушать-он.feedback` |
| NONE | `они́` | 2 | `u4-i-type-знать-они.feedback` |
| NONE | `слу́шать` | 2 | `u4-i-type-слушать-вы.promptLetter` |
| NONE | `ты` | 2 | `u4-i-type-понимать-ты.feedback` |
| NONE | `чита́ем` | 2 | `u4-g-type-делать-мы.feedback` |
| NONE | `я` | 2 | `u4-i-type-знать-я.feedback` |
| SYNTHESIS-ONLY | `Поезд старый` | 1 | `u4-i-nom-poezd.promptLetter` |
| NONE | `де́лать` | 1 | `u4-g-type-делать-мы.promptLetter` |
| NONE | `понима́ть` | 1 | `u4-i-type-понимать-ты.promptLetter` |
| NONE | `рабо́тать` | 1 | `u4-i-type-работать-мы.promptLetter` |
| NONE | `чита́ет` | 1 | `u4-i-type-слушать-он.feedback` |
| NONE | `чита́ете` | 1 | `u4-i-type-слушать-вы.feedback` |

### Unit 6

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| SYNTHESIS-ONLY | `Я де́лал стул` | 5 | `ex-u6-animacy-transfer-chair.display` |
| NONE | `Я люблю этого кота` | 1 | `ref-ca-cases.detail` |

### Unit 8

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| NONE | `како́й` | 1 | `ref-u7-adjectives.detail` |
| NONE | `э́тот` | 1 | `ref-u7-adjectives.detail` |

### Unit 9

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| NONE | `я` | 3 | `ref-u9-genitive.detail` |
| SYNTHESIS-ONLY | `две девушки` | 2 | `u9-st-teach-odindva-2.body` |
| SYNTHESIS-ONLY | `один час` | 1 | `u9-st-teach-odindva-6.body` |
| SYNTHESIS-ONLY | `пять лет` | 1 | `u9-i-pattern-3.promptLetter` |

### Unit 10

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| NONE | `Эти женщины любят меня` | 1 | `ref-u10-genitive.detail` |
| NONE | `Я люблю этих женщин` | 1 | `ref-u10-genitive.detail` |

### Unit 12

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| SYNTHESIS-ONLY | `быть` | 2 | `ref-ca-aspect.detail` |
| SYNTHESIS-ONLY | `до́м` | 2 | `u12-st-teach-prep-plural-5.body` |
| SYNTHESIS-ONLY | `кни́га` | 2 | `u12-st-teach-prep-plural-1.body` |
| SYNTHESIS-ONLY | `сто́л` | 2 | `u12-st-teach-prep-plural-3.body` |

### Unit 13

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| SYNTHESIS-ONLY | `что он был англича́нином` | 3 | `u13-i-tense-keep-2.distractorRationales[1]` |
| NONE | `что он был англича́нином` | 1 | `ex-u13-reported-3.display` |

### Unit 16

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| SYNTHESIS-ONLY | `ом` | 1 | `u16-st-teach-inst-adj-2.body` |

### Unit 17

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| SYNTHESIS-ONLY | `Концерт начинается в шесть часов` | 5 | `ex-u17-quarter-hour-0.display` |
| SYNTHESIS-ONLY | `Наш рейс уезжает в половине пятого` | 5 | `ex-u17-quarter-hour-2.display` |
| SYNTHESIS-ONLY | `Передача начинается без четверти три` | 5 | `ex-u17-quarter-hour-3.display` |
| SYNTHESIS-ONLY | `Я приду в четверть восьмого` | 5 | `ex-u17-quarter-hour-1.display` |
| SYNTHESIS-ONLY | `Мы будем свободны в полвторого` | 3 | `ex-u17-quarter-hour-6.display` |
| SYNTHESIS-ONLY | `Он нам позвонил в пятнадцать минут десятого` | 3 | `ex-u17-quarter-hour-5.display` |
| SYNTHESIS-ONLY | `Она была дома в час` | 3 | `ex-u17-quarter-hour-4.display` |
| SYNTHESIS-ONLY | `Она обычно приходит на работу без пятнадцати девять` | 3 | `ex-u17-quarter-hour-7.display` |

### Unit 19

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| SYNTHESIS-ONLY | `Затме́ние должно́ наступи́ть в три часа́` | 8 | `ex-u19-probability-0.display` |
| SYNTHESIS-ONLY | `Слу́жащие должны́ во́время явля́ться на рабо́ту` | 8 | `ex-u19-probability-1.display` |
| SYNTHESIS-ONLY | `Он до́лжен мне пять ты́сяч рубле́й` | 2 | `u19-st-rem-probability.body` |

### Unit 20

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| SYNTHESIS-ONLY | `Он пошёл к другу` | 6 | `ex-u20-motion-4.display` |
| SYNTHESIS-ONLY | `Мальчик отошёл от незнакомца` | 4 | `u20-i-motion-4.feedback` |
| SYNTHESIS-ONLY | `Мяч залетел на крышу дома` | 3 | `ex-u20-motion-7.display` |
| SYNTHESIS-ONLY | `Они улетят из Владивостока через месяц` | 3 | `ex-u20-motion-6.display` |

### Unit 21

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| SYNTHESIS-ONLY | `Я люблю́ себя́` | 13 | `binder-u21-svoy-conjunctions.modelAnswer` |

### Unit 22

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| SYNTHESIS-ONLY | `из полу́тора рубле́й` | 8 | `binder-u22-numerals.modelAnswer` |
| SYNTHESIS-ONLY | `к полу́тора рубля́м` | 8 | `binder-u22-numerals.modelAnswer` |
| SYNTHESIS-ONLY | `полтора́ рубля́` | 8 | `binder-u22-numerals.modelAnswer` |
| SYNTHESIS-ONLY | `полторы́ мину́ты` | 7 | `ex-u22-half-forms-1.display` |
| SYNTHESIS-ONLY | `с полу́тора рубля́ми` | 2 | `u22-st-rem-half-forms.body` |

### Unit 26

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| SYNTHESIS-ONLY | `Здравствуйте` | 13 | `binder-u26-address-letters.modelAnswer` |
| SYNTHESIS-ONLY | `Уважаемый Иван Иванович` | 7 | `binder-u26-address-letters.modelAnswer` |
| SYNTHESIS-ONLY | `С уважением` | 3 | `u26-i-letter-writing-2.prompt` |
| SYNTHESIS-ONLY | `Борису Иванову` | 1 | `ref-u26-word-order-letters.detail` |

### Unit 27

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| SYNTHESIS-ONLY | `сде́ланный` | 22 | `ex-u27-passive-0.display` |
| SYNTHESIS-ONLY | `напи́санный` | 16 | `ex-u27-passive-1.display` |
| SYNTHESIS-ONLY | `уби́тый` | 14 | `ex-u27-passive-2.display` |
| SYNTHESIS-ONLY | `напи́сан` | 6 | `ex-u27-passive-3.display` |
| SYNTHESIS-ONLY | `оставля́ем` | 6 | `ex-u27-present-passive-1.display` |
| SYNTHESIS-ONLY | `напи́санная` | 5 | `u27-i-type-fem.acceptedAnswers[0]` |
| SYNTHESIS-ONLY | `напи́санное` | 5 | `u27-i-type-neut.acceptedAnswers[0]` |
| SYNTHESIS-ONLY | `напи́санные` | 5 | `u27-i-type-plur.acceptedAnswers[0]` |

### Unit 29

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| SYNTHESIS-ONLY | `Пообедав` | 7 | `ex-u29-register-1.display` |
| SYNTHESIS-ONLY | `Я пообедал и пошёл гулять` | 6 | `ex-u29-register-2.display` |
| SYNTHESIS-ONLY | `я пошёл гулять` | 6 | `ex-u29-register-1.display` |

### Unit 30

| Class | Segment | Occurrences | Example learner field |
|---|---|---:|---|
| SYNTHESIS-ONLY | `стоять` | 4 | `u30-dictionary-remediate.body` |
