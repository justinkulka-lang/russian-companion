# Language and answer ledger for PR #86

Line numbers identify the d0354758e sources. These files are unchanged from 4c91dda9. This list separates mistranscriptions and incorrect teaching points from useful refinements, ambiguous analysis and recognition uncertainty. The row-level appendices preserve the original evidence. A checker can validate spelling against its dictionary and still miss the wrong meaning, a missing reply or a contradiction with the story.

## words.tsv and vocab-extra.tsv

| Original line | Judgment and correction |
|---|---|
| words.tsv:61/963 | умере́ть and умира́ть shared “die, pass away”. Added perfective and imperfective to the respective prompts. |
| 127/1503 | позво́лить and позволя́ть shared “allow, permit”. Distinguished perfective and imperfective. |
| 261/262 | Я тебя люблю and Я люблю тебя both mean “I love you”. Specified whether the verb comes last or second. |
| 327/340 | отве́тить and отвеча́ть shared “answer, reply, respond”. Distinguished perfective and imperfective. |
| 876/894 | реши́ть and реша́ть shared “decide, determine, resolve”. Distinguished perfective and imperfective. |
| 937/1171 | получи́ть and получа́ть shared “receive, get, obtain”. Distinguished perfective and imperfective. |
| 950/1432 | продолжа́ть and продо́лжить shared “continue, go on, proceed”. Distinguished imperfective and perfective. |
| 1088/1257 | уходи́ть and уезжа́ть shared “leave, depart”. Differentiated on foot and by transport in the movement sense. |
| 1002 | звать lacked the naming cue in Меня зовут. Added “call by name”. |
| 1244 | пря́мо had “straight, frankly, openly”. Clarified the directions sense “straight ahead”. The separate directions gloss on vocab-extra.tsv:282 was skipped because the recorded ID already existed. |
| 1485 | включи́ть was only “turn on”. FAST 10:27 says за́втрак включён, so “include” is essential. |
| 138 | моме́нт “moment, instant, feature” includes a context-dependent secondary sense. Prefer “moment” at beginner level. Editorial suggestion, unchanged. |
| vocab-extra.tsv:4–299 | Checked 296 source lines and 294 inserted headwords. No additional confirmed stress, ё, spelling, gender, aspect or English gloss error among those additions. Рад on line 68 and прямо on 282 already had recorded IDs. The material does not supply systematic gender or verb-pair labels. |

The first eight pairs are **grading ambiguities**. Their original translations are possible English meanings. A first letter plus length did not tell the learner which answer would be accepted. The 19 revised glosses are in [vocabulary.tsv](vocabulary.tsv). That file also lists every timing discrepancy, the candidate form, source location and the reviewed choices for homographs. These include дома́ / до́ма, бо́льший / большо́й, Све́та / свет, сто́ит / стои́т, е́ду / еду́, все / всё and есть as “there is” versus “eat”. No recorded reading was reassigned to a different ID.

## listening.tsv and FAST text

| Source | Problem or uncertainty | Disposition |
|---|---|---|
| listening.tsv:6 | “The grandparents” was ambiguous after two descriptions of family. | Specify the last speaker. |
| listening.tsv:18 | f07-e did not contain the final Хорошо́. | End 182.92 → 184.35 s. |
| listening.tsv:27 | f09-b did not contain the final Спаси́бо. | End 110.20 → 112.65 s. |
| listening.tsv:11,23,31 | Very little margin at the start of f06-b or end of f08-b and f09-e. No definite missing word. | Added a small buffer and decoded again. |
| listening.tsv:10,12,14,15,31 | The gap occurred twice. A second copy revealed the answer. | Mask all whole-token occurrences. No answer-key change. |
| fast/fast-03.md:90,92 | The visitor is heard as Joan Martinez and says ра́да. Original Russian Джон Марти́нез, рад and English John disagreed. | Джоа́н Марти́нес, ра́да and Joan. The first speaker remains Vladimir. |
| fast/fast-03.md:96,98 | The visitor is heard as Steve Peterson and says рад. Original Си́нди, ра́да and English Cindy disagreed. | Стив Пе́терсон, рад and Steve. The first speaker remains Anna. |
| fast/fast-03.md:18,20 | Норма́льно in a greeting is often “Fine” or “OK”. “As usual” is context-dependent. “So so” is normally hyphenated as “so-so”. | Minor editorial choices, unchanged. |
| fast/fast-07.md:22–26 | The repeated question and 70,000-ruble response agree with the album, including the payment direction. | Retained. |
| fast/fast-07.md:301 | ВИНО́, ви́нный отде́л identified a wine department. The English added beer. | “wine, wine department”. |
| fast/fast-07.md:454 | “100 гр” occurs in an advert. Standard metric abbreviation is “100 г”. | Keep the historical wording as a source quotation or annotate it in a future edit. |

Some recognition outputs were phonetically plausible errors, e.g. в мире for в МИДе in f05-b and красное for красная in f08-c. I did not silently substitute ASR words for those lines. See [the full cut review](listening.tsv). A Russian-speaking listener should confirm uncertain reductions and foreign names.

## speaking.tsv

| Line | Finding and action |
|---|---|
| 8 | Э́то до́рого conveys the price objection idiomatically. Сли́шком до́рого would make “too” explicit. Acceptable, unchanged. |
| 9 | Improved the elliptical total question to Ско́лько всё э́то сто́ит? |
| 10 | The script contrasts soup and borscht even though borscht is a soup. It works as a change to a more specific order. A different first dish would make the contrast clearer. |
| 20 | Что ей переда́ть? asks what message to convey. Changed “Can I take a message for her?” to “What should I tell her?” |
| 25 | Когда́ вы конча́ете рабо́тать? asks when. Во ско́лько вы зака́нчиваете рабо́ту? requests the precise finishing time and sounds natural. |
| 30 | “Есть температура” can be understood colloquially. Made the model and English cue explicit about a rising temperature. This is a wording improvement. |

The other turns and 90 bilingual questions are covered in the [situation table](README.md#speaking-coverage). No further definite Russian or translation error was identified. Some questions use later grammar as fixed expressions. They are not independent evidence of mastery at the displayed unit.

## reading.tsv

| Line · unit | Finding and action |
|---|---|
| 5 · U2 | The cursive check required л even though the model contains none. Retained т and м. |
| 7 · U4 | The model omitted the required negative and the ending checklist was incomplete. Made the time reference explicit, added a negative instruction and example and used concrete agreement examples. |
| 8 · U5 | The street and bank conflicted with the story. A brother in Washington did not supply a third town location. “End in -е” contradicts на пло́щади. Corrected the passage, English, choices and model. |
| 9 · U6 | A feminine noun after any verb is not automatically accusative. Restricted the cue to accusative examples in -а. Used the story’s university destination. |
| 10 · U7 | The room was big rather than the story’s small room. The model used two objects, no required demonstrative and an incomplete rule. Aligned it to one room with э́та and three adjectives. |
| 11 · U8 | “Plurals end in -ы or -и” excludes дома́ and о́кна. Used the actual example я́блоки. |
| 12 · U9 | Cheese, quantity and total disagreed with the story. “5 and more” fails at 21 or 22. Restored 500/kg, half a kilo plus three apples, total 270. The price rule now uses final digits and the 11–14 exception. |
| 14 · U11 | Max studied instead of playing chess and Nina visited her sister instead of studying at home. Aligned actions and questions and qualified the regular past cue. |
| 15 · U12 | The story promises to show Max the essay on Saturday. The text introduced the teacher as the recipient. Aligned the time, recipient and answer. |
| 16 · U13 | The text claimed he finished the book yesterday while the story says he had not finished it. Corrected aspect, translation and question. |
| 17 · U14 | The story ends with Kolya buying the bread. The reading asked what Max would buy. Aligned the buyer and question. |
| 18 · U15 | The story’s tea was with honey. The reading prescribed lemon. “-йте or -ите” omits forms such as встаньте. Aligned the drink and used the singular-command plus -те cue. |
| 19 · U16 | The instrumental list did not explain its own irregular людьми́ and generalized professions after быть. Replaced with applicable examples. |
| 20 · U17 | The genitive expresses when the event happens. A calendar date in isolation need not use that form. Clarified context and used numeric month/day choices. |
| 21 · U18 | The comparative rule treated every non-ее form as irregular. Qualified it. |
| 23 · U20 | Идёт followed by е́дет на тролле́йбусе undermined the unit’s transport distinction. First express the intention to visit, then the transport. |

The review distinguishes corrections for consistency from impossible Russian. A different day’s event can be grammatical and still be distracting in a continuous story. No confirmed error was found in U1, U3, U10 or U19. The texts and exercises stay original to this edition.

## fast-follow.tsv

[The 927-line ledger](follow.tsv) gives every original Russian caption, times, independent hypothesis, similarity and action. The score uses normalized character sequences. It is not a probability. For lines 15–29 the single-speaker fragments were replaced with full turns. The former gender alternatives, placeholder surnames and invented Её зовут are gone. Lines 2 and 6 displayed “Baku is the capital of Russia” over Moscow. Lines 55 and 60 used замужем for the male response. Lines 74, 80, 94–115 changed family members or substituted “time”. Lines 163–169 added activities after days. Lines 199–216 and 242–245 confused residence variants. Lines 282–286, 296, 301, 311–313, 360, 370, 381–386, 393, 403, 411–418 substituted products, weights or prices. Lines 446–448, 485–495 confused menu items, eating or drinking. Lines 623–626, 649–654, 666–667, 677–682 confused lines, destinations or speakers. Lines 720, 733, 748, 772, 789, 827–828, 854–857 and 925 concern hotels, rooms, missing items or times. The ledger distinguishes actual changes from uncertain neighboring rows. A removed row can also be a valid partial phrase whose audio was too short to verify.

## Dictionary diagnostics

The generated authored materials and inserted vocabulary passed personal/check_russian.py. The separate broad check on the revised files recorded 136 FAST 3 flags, 13 FAST 7 flags, 23 clip flags and two in the bank. Most were missing names, abbreviations or inflections. The four stress reports were Па́ша as a name rather than the title паша́, украи́нская and украи́нскую with the standard stress on и, and по-мо́ему split into an unrelated standalone моему́ by the checker. The other bank flag was the name Борис. The dictionary does not establish how a foreign name was spoken. I did not weaken the checker or add blanket exceptions.
