package dev.russiancompanion.v2.review

import dev.russiancompanion.v2.curriculum.V2CheckItem
import dev.russiancompanion.v2.curriculum.V2CurriculumPack
import dev.russiancompanion.v2.curriculum.V2Example
import dev.russiancompanion.v2.curriculum.V2Letter
import dev.russiancompanion.v2.curriculum.V2Objective
import dev.russiancompanion.v2.curriculum.V2ReferenceEntry
import dev.russiancompanion.v2.curriculum.V2Session
import dev.russiancompanion.v2.curriculum.V2Step
import dev.russiancompanion.v2.curriculum.V2Unit
import dev.russiancompanion.release.currentReleaseBinding
import dev.russiancompanion.v2.curriculum.V2Validator
import java.io.File
import dev.russiancompanion.v2.curriculum.example
import dev.russiancompanion.v2.curriculum.item
import dev.russiancompanion.v2.curriculum.letter
import dev.russiancompanion.v2.curriculum.reference
import dev.russiancompanion.v2.curriculum.step
import dev.russiancompanion.v2.curriculum.unit
import java.security.MessageDigest

internal const val UNIT1_REVIEW_SCHEMA_VERSION = 3

/**
 * Commit that contains the curriculum, validators, and review pipeline.
 * Review packets are generated in a later commit, so this value is not HEAD.
 */
internal const val UNITS_1_2_LITERACY_CURRICULUM_COMMIT = "0107931bfee92fa932c93ae63d3f4a34080cb2bf"
// T14-a Units 1-2 corrections (20 checked items each, Unit 2 pairs); the literacy pin above stays historical.
internal const val UNITS_1_2_T14A_CURRICULUM_COMMIT = "39f70ba2dcdf74142d25581f26a3ee596b77a282"
// T14-b owner decisions on Units 1-2 (typed items, letter-name check placement); the T14-a pin stays historical.
internal const val UNITS_1_2_T14B_CURRICULUM_COMMIT = "e391debf7955e93fe1159e29279d17cefaa22b34"
// T14-b Units 3-4 (and the Unit 2 typed-objective links; Unit 5 shares the reworded Units 3-5 attribution reference): Units 1-5 bind here; earlier pins stay historical.
internal const val UNITS_1_5_T14B_CURRICULUM_COMMIT = "c39ee5840159c7aad24445f33e2fcce2912424d9"
// T14-c Unit 5 and the Block 1 reference entries: Units 1-5 bind here; earlier pins stay historical.
internal const val UNITS_1_5_T14C_CURRICULUM_COMMIT = "29feecfb7f2f16d105803f7005abbfa411254e1d"
// T14-n2 Unit 2 concept checks and Units 1-5 learner voice: Units 1-5 bind here; earlier pins stay historical.
internal const val UNITS_1_5_T14N2_CURRICULUM_COMMIT = "714970263fd2f4860a3dd8bab5d100ba3310a372"
// T14-n2 verify (CC021 Unit 4 key sentence): Units 1-5 bind here; earlier pins stay historical.
internal const val UNITS_1_5_T14N2_VERIFY_CURRICULUM_COMMIT = "4d7bf44aeee231b7695960fc24c5e32abdeb2e0c"

internal const val UNITS_1_5_CURRICULUM_COMMIT = "4a6c21da07b515df226a090cc0ff6b1ff4a78aa1"

// Owner step 7: bind Unit 6 to the retained merged fact-marker source; Units 7-10 keep the upstream pin.
internal const val UNIT6_T15A_FACTS_CURRICULUM_COMMIT = "a7d75356dde08bb8172d221f1a69cab25cd10d7b"
// T15a-n1 Unit 6 frozen fact sources and the shared ref-ca-cases rewording: Units 6-10 bind here; earlier pins stay historical.
internal const val UNITS_6_10_T15A_N1_CURRICULUM_COMMIT = "4e1b095b977414fc9c5cb338aa74fb13207100d4"
// T15a-n2 Unit 6 verbatim phrases and frozen-form citations: Units 6-10 bind here (the validator is shared); earlier pins stay historical.
internal const val UNITS_6_10_T15A_N2_CURRICULUM_COMMIT = "6bc25704502f1e759caa7af50579a70ec87a8e3f"
// T15b Unit 7 content and the invariance meaning rule: Units 6-10 bind here (the validator is shared); earlier pins stay historical.
internal const val UNITS_6_10_T15B_CURRICULUM_COMMIT = "0dfb44f47002f374a30dee48b84c63533d88db68"
// T15c: Unit 8 content and the shared CompleteRuleContextPins.kt change; Units 6-10 bind to this commit.
internal const val UNITS_6_10_T15C_CURRICULUM_COMMIT = "481f749f71811cb7b677af626a9228a3ad8477c9"
// T15d: Unit 9 content and the shared CompleteRuleContextPins.kt and V2CumulativeReview.kt changes; Units 6-10 bind to this commit.
internal const val UNITS_6_10_T15D_CURRICULUM_COMMIT = "50f77c2819fbf06eadf091b03320890718ca8c32"
// T15e: Unit 10 content and the Unit 9 learner-voice fix; Units 6-10 bind to this commit.
internal const val UNITS_6_10_T15E_CURRICULUM_COMMIT = "baa055b809c7c947702ce3897789b475af5f0b6a"
// T15e: the Unit 3 gender prompts no longer narrate the dictionary; Unit 3 binds here, Units 1, 2 and 4 keep T14-n2.
internal const val UNIT3_T15E_CURRICULUM_COMMIT = "baa055b809c7c947702ce3897789b475af5f0b6a"
// T15f: the D8 direction templates change every unit, Units 1-10 also lose their source framing; Units 1-30 bind here.
internal const val UNITS_1_30_T15F_CURRICULUM_COMMIT = "420f55e1495645c2ae63a94823766e4cfbdf511c"
// D7b: 57 frozen selection records (provenance only) and the D7b validator rule; Units 1-30 bind here.
internal const val UNITS_1_30_D7B_CURRICULUM_COMMIT = "97a93432c53e3a8dc2216a2f0116470cc6403652"
// T15g: Unit 1 orientation and the Block 2 close-out content (Units 6-10).
internal const val UNITS_1_30_T15G_CURRICULUM_COMMIT = "c4c65b24807a5b36a829c2b0c9be72c0d0f8cd49"
// T15g A4/D22: six D7b re-citations, the Unit 1 letter-name and Unit 4 они records, two reworded references; Units 1-30 bind here.
internal const val UNITS_1_30_T15G_D22_CURRICULUM_COMMIT = "6db5f5b255dd6fc6afb79e1b983c8cbedd163c76"
// S1: the frozen S1 pages bind the Unit 21 and Unit 29 records; Unit 24 gains two frozen records; Units 1-30 bind here.
internal const val UNITS_1_30_S1_CURRICULUM_COMMIT = "cdfba75eba12e6a491e8d07b8d293e2a05cdeb4a"
// T15h: D25 content (Unit 6 wording, Unit 10 counterexample and re-citations, two source attributions); Units 1-30 bind here.
internal const val UNITS_1_30_T15H_CURRICULUM_COMMIT = "1b0dd1ccddc6b37330b43573fdc03d3a481518ae"
// T15i: Block 2 content (CC031, WC005, CC021, CC027, CC023, WC011 binder and tutor tasks); Units 1-30 bind here.
internal const val UNITS_1_30_T15I_CURRICULUM_COMMIT = "d74e3d9fd37e0f1c136ed18ce171c25065353928"
// T16: Unit 11 content (A2-23/24/26, facts, references, binder task); Units 1-30 bind here.
internal const val UNITS_1_30_T16_CURRICULUM_COMMIT = "8b1ee268b34bec34c4432ce8c0bb81a6e502cac3"
// T16b: Unit 12 content (A2-23/24/26, facts, S1 aspect claims, references, binder task); Units 1-30 bind here.
internal const val UNITS_1_30_T16B_CURRICULUM_COMMIT = "35c6bc4cc1968d894362e4617731155eb4ddd08b"
// T16-n1: attribution notices, Units 1-12 mapping notes, Unit 4 present wording, two feedback rewords; Units 1-30 bind here.
internal const val UNITS_1_30_T16N1_CURRICULUM_COMMIT = "b5abd07b53fc2030dee5745b5601c6a27e32f6c3"
// T16b CI fix: the Grammatical aspect record holds its claim span (no .pdf reference); Units 1-30 bind here.
internal const val UNITS_1_30_T16B_FIX_CURRICULUM_COMMIT = "e95b504c5279a340cce64e6aa4916cad13a93018"
// T16-n2: widened learner lint, Units 1-12 sweep rows, plain review-status labels; Units 1-30 bind here.
internal const val UNITS_1_30_T16N2_CURRICULUM_COMMIT = "b1c94322a90a165cf733778aaf3480bde166a70f"
// T16c: Unit 13 content (A2-23/24/26, facts, S1 claims, references, binder task); Units 1-30 bind here.
internal const val UNITS_1_30_T16C_CURRICULUM_COMMIT = "e4245f3bf57a77bd0734a5cda57cdb77d2cb830b"
// T16d: D32b UI wording and Unit 14 content (A2-23/24/26, facts, S1 claims, references, binder task); Units 1-30 bind here.
internal const val UNITS_1_30_T16D_CURRICULUM_COMMIT = "f5861810e2e1f0855a991e53f172acad535e6086"
// T16e: Unit 15 content (A2-23/24/26, facts, S1 imperative citations, references, binder task); Units 1-30 bind here.
internal const val UNITS_1_30_T16E_CURRICULUM_COMMIT = "abaaa6b4c8644e7f42cec90fa0abc5c71ac4bae0"
// T16f: Block 3 close-out (Unit 12 labels and remediation; say/tell and Unit 13 glosses); Units 1-30 bind here.
internal const val UNITS_1_30_T16F_CURRICULUM_COMMIT = "16350eb17db28a3918bebdc30acd725200bc6cfc"
// T17a: Unit 16 content (A2-23/24/26, facts, S1 citation, references, binder task) after the D34 locators; Units 1-30 bind here.
internal const val UNITS_1_30_T17A_CURRICULUM_COMMIT = "569341cc39d565f743f142d62437250df9d1ae90"
// T17b: Unit 17 content (A2-23/24/26, facts, S1 Grammar 24 citations, references, binder task) after the D1 validator change;
// Units 1-30 bind here.
internal const val UNITS_1_30_T17B_CURRICULUM_COMMIT = "b0216798a2e0b3e85d39ff83eed814652d150c0a"
// T17c: Unit 18 content (A2-23/24/26, facts, typed checks, references, binder task); Units 1-30 bind here.
internal const val UNITS_1_30_T17C_CURRICULUM_COMMIT = "6810533d02c4ebff60018af2438d65a72cf1ea6d"
// T17d: Unit 19 content (A2-23/24/26, facts, S1 conditional citations, typed checks, references, binder task) after the D2
// validator change; Units 1-30 bind here.
internal const val UNITS_1_30_T17D_CURRICULUM_COMMIT = "0f83943305d5b00745a75d35fe594534c2763d5f"
// T16c-n2: Codex T16c-n1 check fixes (D37-D42: review copy, attribution scope, key citations, letter-cell records); Units
// 1-30 bind here.
internal const val UNITS_1_30_T16C_N2_CURRICULUM_COMMIT = "53fcc674a8c81d56871cd1d768054a445cb7d64c"
// T16c-n3: accepted-answer citations (D46b) in the pack; Units 1-30 bind here.
internal const val UNITS_1_30_T16C_N3_CURRICULUM_COMMIT = "fc91121ac31203bb6d0711efa730313198583a79"
// T17e: Unit 20 content (A2-23/24/26, facts, typed checks, references, binder task); Units 1-30 bind here.
internal const val UNITS_1_30_T17E_CURRICULUM_COMMIT = "80c7219be47e31bfe24e45c251ca03e1c4d34aa3"
// T17f: Block 4 close-out content (WC001, WC005, WC004, CC028) and its fix-up (98a95ab3; was 5818180c); Units 1-30 bind here.
internal const val UNITS_1_30_T17F_CURRICULUM_COMMIT = "98a95ab35cb0203d437646e79f8ec38278f360ba"
// T17g: Unit 20 column phrasings (D51b) and the column-lint rewords in Units 3, 6, 22 and 30; Units 1-30 bind here.
internal const val UNITS_1_30_T17G_CURRICULUM_COMMIT = "ee665dd1459350d3a034ad8a50bbccc98b46ddb7"
// T17f-n1: the Codex recheck fixes (D53d date check, D53f stray cues and age remediation) the date-wording fix and the age-teaching fix-up (da0742ef; was ffc690b7, fe318330); Units 1-30 bind here.
internal const val UNITS_1_30_T17F_N1_CURRICULUM_COMMIT = "da0742ef662e846208f505f9c582c0101bbad85e"
// T18a-1: the Unit 21 love example restored to the frozen G:508 form (D54d); Units 1-30 bind here.
internal const val UNITS_1_30_T18A1_CURRICULUM_COMMIT = "ad00f7745aeae69a9f43d94a1e1c38a710745122"
// T18a-2: Unit 21 to the Block 4 standard (D54b, D54c, D54e, D54f, D54g) and the shared ref-u2125-attribution notice; Units 1-30 bind here.
internal const val UNITS_1_30_T18A2_CURRICULUM_COMMIT = "9043034afeba8b8ef9709b77a23ed68d21de9b5c"
// T18b: Unit 22 to the Block 4 standard (D56a-D56e); Units 1-30 bind here.
internal const val UNITS_1_30_T18B_CURRICULUM_COMMIT = "a1e9d21ef43f6e87378e75e1e5b5da0e516ec8aa"
// T18c-1 (D57a, D58b): a1e9d21e -> fa7d6c1d for the shared validator and Unit 23 content.
internal const val UNITS_1_30_T18C1_CURRICULUM_COMMIT = "fa7d6c1d87a2947db32a9f2a2e36fc88be262ea3"
// T18c-2 (D57b-e): fa7d6c1d -> 639d4b83 for Unit 23 and the shared Units 21–25 attribution.
internal const val UNITS_1_30_T18C2_CURRICULUM_COMMIT = "639d4b8399e0ed438a0ed42565cd289f28c8018f"
// T18d (D62): 639d4b83 -> 03c670df for Unit 24 and the shared Units 21–25 attribution.
internal const val UNITS_1_30_T18D_CURRICULUM_COMMIT = "03c670dfd51ad193bf885662711294e65f87e7da"
// T18cd-fix (D63 correction): 03c670df -> 54fffead for the Unit 23 and 24 mapping notes.
internal const val UNITS_1_30_T18CD_FIX_CURRICULUM_COMMIT = "54fffead90cdbec751fd94d576ba300d632da478"
// T18e (D64, D65): 54fffead -> d8060593 for the Unit 25 content and guard.
// T18e (D64): d80605939 -> fd76d8aea after correcting frozen rationale evidence.
internal const val UNITS_1_30_T18E_CURRICULUM_COMMIT = "fd76d8aeaa9491e35b8ab13c4ca8105c6b58e36f"
// T18de (D67, D71): fd76d8ae -> 583e3c45 for the Unit 24 checks and Unit 25 book text.
internal const val UNITS_1_30_T18DE_CURRICULUM_COMMIT = "583e3c4582fcbfc42ae5958a39c8143c520cf7d0"
// T18de (D72): 583e3c45 -> 043160ff for the literal-free Unit 25 bindings.
internal const val UNITS_1_30_T18DE_D72_CURRICULUM_COMMIT = "043160ff738510faca67e26d3fe0d1095229f25f"
// T19a (D75a): 043160ff -> c379e81f for the Unit 26 postal scope.
// T19a standard: c379e81f -> 806322e7 after the Unit 26 check-session content.
// T19a standard: 806322e7 -> dbdc5d56 after the explanation and closing-gloss repair.
// T19b (D78a): dbdc5d56 -> ecbd2a72 after Unit 27 claim removal and content-audit rewrite.
// T19b selection-boundary fix: ecbd2a72 -> 85501dd7 after Unit 27 selection-record retype.
// T19d (D77d): 85501dd7 -> a3164282 after Unit 29 finish.
// T19e (D77e): a3164282 -> 508c91ba after Unit 30 finish.
// T19e (D77e): rem/teach + mappingNote coverage provenance pin.
internal const val UNITS_1_30_T19A_CURRICULUM_COMMIT = "490beeb318a1e365e3caf65b8092a5498b25de8d"

// T15a Unit 6 (A2-23/24/26): Unit 6 binds here; earlier pins stay historical.
internal const val UNIT6_T15A_CURRICULUM_COMMIT = "454c1d94c0ba61cb3713269de6c3a49421786128"

internal const val UNITS_6_10_CURRICULUM_COMMIT = "ae777d85fe3616fc8e065890201d40c241d113bc"

internal const val UNITS_11_15_CURRICULUM_COMMIT = "b22fa0cca895a677386a77d03a63301f7454aa07"

internal const val UNITS_16_20_CURRICULUM_COMMIT = "100ed31a3e3a8fee3ce6b7f8fc186a7ff1422cee"

internal const val UNITS_21_25_CURRICULUM_COMMIT = "f8b8b09a3f82b14abbaa16f39ccbc514c1241fd7"

internal const val UNITS_26_30_CURRICULUM_COMMIT = "f8b8b09a3f82b14abbaa16f39ccbc514c1241fd7"

internal const val CONTENT_AUDIT_CORRECTION_CURRICULUM_COMMIT = "4f5cb8024d3f68a37052fdf85b5755bffa2a0904"

internal const val UNIT5_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "1e84576413cbd0e51cc07934baf416154e69bd0b"
internal const val UNIT5_INDECLINABILITY_CURRICULUM_COMMIT = "7873c4794c65d06dacf8f80bcb8fcbf110f975b3"

internal const val COMPLETE_RULE_CURRICULUM_COMMIT = "1ab25bc6813963cbb3f41da92f2c4ffe8383a1ae"

internal const val UNIT6_FEEDBACK_CURRICULUM_COMMIT = "4e5e7adc8b9cfa96024e6b8c9c9db18d260a9634"

internal const val UNIT10_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "4ceb59d48b54471ba845664f19c9a605f6e70567"
internal const val UNIT9_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "a5461529bff30a83bfe3564b7c545ffb9c2f4b8e"
internal const val UNIT8_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "c0a758abc8e0afc103a9987f268848630586d35e"
internal const val UNIT7_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "0b74bb808563cf8b304c7b7ce6ab2465bca76ef8"
internal const val UNIT7_FEEDBACK_CURRICULUM_COMMIT = "b48d4a575e0d8496de4e02c4e7af6d4795d4309f"

internal const val UNIT9_NUMBER_FEEDBACK_CURRICULUM_COMMIT = "8e5db89c56d9421a6efcffa6f0a14c0f0b6c042a"

internal const val UNIT10_FEEDBACK_CURRICULUM_COMMIT = "4e624bc2af8fa70e488bd627cb2dc68d03b60406"

internal const val UNIT11_AGREEMENT_REMEDIATION_CURRICULUM_COMMIT = "37e6a0cbd7de30a539e90a0481f6ab8c5c562ed9"
internal const val UNIT11_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "89a8323e451ac73345081125b44ab6f107a6995c"
internal const val UNIT11_FEEDBACK_CURRICULUM_COMMIT = "d38b3d897651f4e963dc51211ef6f3078f752a3b"

internal const val UNIT12_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "71b56a1f80584feb36ad6e28bee6744b9c8a7ec9"
internal const val UNIT12_FEEDBACK_CURRICULUM_COMMIT = "c0b6feef2244e363496a68129cdd1aaeb8d84148"

internal const val UNIT13_FEEDBACK_CURRICULUM_COMMIT = "95b45043cd02ff5ad26e6c4ce9c7d8641795f0a0"

internal const val UNIT14_IMPERSONAL_REPAIR_CURRICULUM_COMMIT = "e88130c42b21fc2440cb82792a3bc3841fe69563"
internal const val UNIT14_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "fc482ecd8e9e5f77f59fea67357936e364ac70f6"
internal const val UNIT14_FEEDBACK_CURRICULUM_COMMIT = "b1d0b0a86bf6a8fe0f6e09902fd33650fd93be9b"

internal const val UNIT30_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "96242a17a87cc2ec0f5d7418cd98a9d3220a9e99"
internal const val UNIT29_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "08d94c67628ec1fede5cafd2aa310aae4cecd6e9"
internal const val UNIT28_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "9787004735b187bce207b938c73d21e0628532f9"
internal const val UNIT27_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "1b2b2cc43f097125e970ca99404f5bff61f58ce7"
internal const val UNIT26_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "be62aba972609535d70ad8174873bd41c57a4482"
internal const val UNIT25_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "643faa96490c247d31e9080a32b274cc09a1df14"
internal const val UNIT24_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "dc4aa918f6098e17f8ffb8b297b356770a0f10d3"
internal const val UNIT23_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "0db5c4dc6278d119448ddc69b0bf82c0b7a73fbd"
internal const val UNIT22_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "177a10ba3f1626226c63d9e49b038ba1e5d45f09"
internal const val UNIT21_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "78bc1d96fe99e9ca9a0cd2daffd7a6663313bffb"
internal const val UNIT20_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "e5faf806e5b88e2e31833ce9429365eafeae49c7"
internal const val UNIT19_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "49033e19f9a090793ff64f3f6e9d44bc4c0d5aac"
internal const val UNIT18_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "96fff68390ba77498983de3044b7e0010fdd2d8b"
internal const val UNIT17_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "443c0331623ebe10b81c96f3a4d1204462a46644"
internal const val UNIT16_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "9ee2fa6bf235e6f310f8b5005a26644e57cddafc"
internal const val UNIT15_IMPERATIVE_REPAIR_CURRICULUM_COMMIT = "1e571336b9157b884beb2e6e5e79c3b95aa99480"
internal const val UNIT15_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "8aa1051f188c979e09deb854729d56121551fd50"
internal const val UNIT15_FEEDBACK_CURRICULUM_COMMIT = "434b32c618f45faa67a765d63d7d1f080ffd05d9"

internal const val UNIT29_ACTIVE_TIME_CURRICULUM_COMMIT = "b4346e2797e8c4dd0965b4665773397d5e9be742"

internal const val UNIT29_ADJECTIVE_CURRICULUM_COMMIT = "f844dd187be8e2e4d650c40305655815c8b2c3ec"

internal const val UNIT29_APPLICATION_CURRICULUM_COMMIT = "73a40c14b8afb01b521bddf24179c3454f0bae04"
// Genuine contextual punctuation implementation ancestor; older receipt constants remain historical.
internal const val UNIT29_PUNCTUATION_CURRICULUM_COMMIT = "3761263941eb500b0d542df5c2c18d80146fcbb4"

internal const val UNIT30_LANGUAGE_CURRICULUM_COMMIT = "a2d7a2f62645aa6a95f7dd69590f7e61eb8b38b2"

internal const val UNIT20_DIRECTION_CURRICULUM_COMMIT = "1bc59ded74292cd8353fc27f8f89ba89bff80f6d"

internal const val UNIT17_QUESTION_TRANSFER_CURRICULUM_COMMIT = "4580f773097f0346e3a8000d8798de259a2e68a0"

internal const val UNIT13_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "4433aca0323c2e6ae9ee8c7c44a6b6db6eadf076"
internal const val UNIT13_REPORTED_TRANSFER_CURRICULUM_COMMIT = "e465017d6e6c14d6ca6cda390be0ef1fd7a95035"
internal const val UNIT28_TIMING_TRANSFER_CURRICULUM_COMMIT = "f6651768a7d9a358341344198dc8384be7a1c5bf"
internal const val UNIT24_CONTEXT_TRANSFER_CURRICULUM_COMMIT = "db323d1a07613846a088cd44cb9f2b72d24753c9"
internal const val UNIT21_OBJECT_TRANSFER_CURRICULUM_COMMIT = "f47b8649cc72425d3b2854a2dadccdc89c17e617"
// Bounded schema2 selector implementation; original schema1 ancestor remains historical.
// Separate Units5/6 schema3 extension; earlier selector identities stay historical.
internal const val UNIT7_AGREEMENT_TEACHING_CURRICULUM_COMMIT = "7d92d8813e105932391448d94247534493337118"
internal const val UNIT13_WIDER_REVIEW_CURRICULUM_COMMIT = "41ef8eebc5f7ff25cd30cb19164662dfab858f66"
internal const val UNIT13_CONTEXT_TEACHING_CURRICULUM_COMMIT = "b92a7c847d1d8c4d7270f08f518b6608f95936f7"
internal const val UNIT13_PAST_TEACHING_CURRICULUM_COMMIT = "fa3899de2258b6c0cd987d51a4b376aed408f9c2"
internal const val UNIT9_WIDER_REVIEW_CURRICULUM_COMMIT = "d93fa913f75ad5cd80c97c8e036242a389558a3d"
internal const val UNIT7_GENDER_REVIEW_CURRICULUM_COMMIT = "2e2ebcebc81f54c04db7f0ac24e99374674c97c5"
internal const val UNIT6_PRESENT_REVIEW_CURRICULUM_COMMIT = "53d9c292e1f32f204bdff2b09b8f10d02b6b28a6"
internal const val UNIT6_WIDER_REVIEW_CURRICULUM_COMMIT = "886732be191b5d897f0f57cfb266482562b7b2a2"
internal const val UNITS5_6_RECENT_SELECTION_CURRICULUM_COMMIT = "6f596153b234c1edf44522c9727962ae40204d47"
internal const val UNIT3_GENDER_TEACHING_CURRICULUM_COMMIT = "057367e58751c4db86af05f5b84b463537ffa3c7"
internal const val UNIT3_RECENT_SELECTION_CURRICULUM_COMMIT = "08510c1c05f54579e9a9b9aa515b5dcf34e6e747"
internal const val UNIT3_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "81933b52d85153ea848f63125ea3b1afe12de83d"
internal const val UNIT4_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "a1e8f319b0b55f8e1dbcced680c34f32d240d217"
internal const val UNIT4_NOMINATIVE_ROLE_CURRICULUM_COMMIT = "087f17c59c21d5a3cc6c272f588ec4cd60cea387"
internal const val UNIT6_CUMULATIVE_REVIEW_CURRICULUM_COMMIT = "68cfac6b93741b8b955219f822aabefdd46dbf49"
internal const val UNIT6_ANIMACY_TRANSFER_CURRICULUM_COMMIT = "30ca4e8a8200dc34704a8fcb2aab03ed1df2c97e"
internal const val UNIT8_PLURAL_INSTRUCTION_CURRICULUM_COMMIT = "4a67bce3a8c94efd7e63f49d911f91746376ecb2"
internal const val UNIT8_AGREEMENT_TRANSFER_CURRICULUM_COMMIT = "4295962682885f00cdcfcac0923aa213716b9cd5"

// Current pending-review sources; prior implementation constants above remain historical.
internal const val UNIT4_PRESENT_TEACHING_CURRICULUM_COMMIT = "e6db0bdfe0bbb40edf190623e2123014946f305b"
internal const val UNIT7_INVARIANCE_PREPARATION_CURRICULUM_COMMIT = "b7e53230e2119b1e57d781b1e1b955f074a38601"
internal const val UNIT8_EXISTENCE_SEQUENCE_CURRICULUM_COMMIT = "fe919656bfa2775b5cc2c22f2496d4258343cfea"
internal const val UNIT10_FRAGMENT_MEANING_CURRICULUM_COMMIT = "7efff9e18328c612de235236d98e834bb85cd1db"
internal const val UNIT15_ASPECT_PREPARATION_CURRICULUM_COMMIT = "0f8001a8ec2cb76a7bc994a2c8d77db09a272d04"

internal const val UNIT5_GRAMMAR_REVIEW_CURRICULUM_COMMIT = "2fb455d4cf0b69808d431a2b9db3583b4d4b0dcb"

internal const val UNIT8_PRESENT_REVIEW_CURRICULUM_COMMIT = "370d8716e2747c439da1a450a83b71b129a5c879"

internal const val UNIT9_NOUN_BEHAVIOR_REVIEW_CURRICULUM_COMMIT = "83a7b075983be5f7f9117e72d2967a9aaa06ce56"

// Actual verified Unit10 present/numeral implementation; earlier source constants remain historical.
internal const val UNIT10_PRESENT_REVIEW_CURRICULUM_COMMIT = "85e7eaf21335a107d64b99a4f1969bab4f74670d"

// Actual verified Unit11 noun-behavior/possession-absence core; earlier pins remain historical.
internal const val UNIT11_NOUN_REVIEW_CURRICULUM_COMMIT = "c2d297e79fa677aa1375917cfbe052e4c0806633"

// Actual verified Unit12 lexical/past-gender core; earlier teaching/source pins remain historical.
internal const val UNIT12_GENDER_REVIEW_CURRICULUM_COMMIT = "ca0fdaeca8de81ab6a5d4935fbcdcb068c4af913"

// Actual verified Unit13 supplied-present/aspect/past core; older sources stay historical.
internal const val UNIT13_PRESENT_REVIEW_CURRICULUM_COMMIT = "bd00e5082c9f31d2ae3b379dd6204dd3b28e4475"

// Actual verified Unit14 supplied-plural/possession/reported-time core; older sources stay historical.
internal const val UNIT14_PLURAL_POSSESSION_REVIEW_CURRICULUM_COMMIT = "d72afd1232857a857624c20c58f4bcd3cb5c8564"

// T15-n1 corrects Unit 5 stress provenance; this is the genuine content ancestor.
internal const val UNIT5_T15N1_CURRICULUM_COMMIT = "792344b957ad174cebc1e9907411d344df3de0d1"

internal const val UNITS_1_30_T19C_CURRICULUM_COMMIT = "cf06337fdd8c7ad1ab021cb59af23d77d7bfd974"

internal const val UNITS_1_30_T19C_INTEGRATION_CURRICULUM_COMMIT = "9600ba4e7f649c1200490b24af991a01b8b9b565"

// T19f: 9600ba4e -> f10db07cb39d353eb6f8715d8045ef8a9bce26a2 after Unit 27 C17 voice park clear and Block 6 A2-26 close-out.
internal const val UNITS_1_30_T19F_CURRICULUM_COMMIT = "f10db07cb39d353eb6f8715d8045ef8a9bce26a2"

// T19f-2: f10db07c -> 2a9b3be1 after the Unit 27 and 30 review fixes.
internal const val UNITS_1_30_T19F2_CURRICULUM_COMMIT = "2a9b3be1ec8a5c709e98ee1fe8f25057a854d338"

// T-VAL-1b-1 (D80): 2a9b3be1 -> 79a0e355 after Units 1–10 source backing.
internal const val UNITS_1_30_TVAL1B1_CURRICULUM_COMMIT = "79a0e355b8696a363a00159bc8c9a7366a563d69"

// T-VAL-1b-2 (D80, D81): 79a0e355 -> 4c95ffd6 for the frozen bindings.
internal const val UNITS_1_30_TVAL1B2_CURRICULUM_COMMIT = "4c95ffd60e5a5a35267c5d96fa8111f5fe9479ae"

// T-VAL-1b-3 (D80): 4c95ffd6 -> 50ce4e6d for the frozen bindings.
internal const val UNITS_1_30_TVAL1B3_CURRICULUM_COMMIT = "50ce4e6dbc2e7592681ba6796e82eb000c789728"

// T14-A1 (D82a): 203ea54a -> 41f6a7eb after refreshing the dictation feedback.
internal const val AUDIO_DICTATION_CURRICULUM_COMMIT = "41f6a7eba4e7d4d9ad165010953a23516ada77fe"

// AF-1b (D78a): Units 3–30 bind the corrected lesson and shared attribution revision.
internal const val AUDIT_WAVE_ONE_CURRICULUM_COMMIT = "67f8570e5cac3c2eb255077a7e1920b1f1ff6f08"

// AF-1b (FS06): pin the Unit 29 event-order follow-up.
internal const val AUDIT_WAVE_ONE_UNIT29_COMMIT = "6e3cfeb4367e0166a40625a41bde7458fc8dd16b"

// AF-1b (FS01 and FS18): Units 17, 23 and 26 bind the restored teaching and source citations.
internal const val AUDIT_WAVE_ONE_REMEDIATION_COMMIT = "2bff19529af2445f6c496c30d7d48cbd808676c2"

// AF-1b / FS18: preserve the existing frozen fact markers alongside the new glosses.
internal const val AUDIT_WAVE_ONE_SENTENCE_FACTS_COMMIT = "accccaf054d64d5b4ce62a10041c125fad999df3"

// AF-2 / D78a: the exact content commit for audit corrections in these nine units.
internal const val AUDIT_WAVE_TWO_CURRICULUM_COMMIT = "267c8c17f7e9bd66ca48426b74e1edd879406b10"

// AF-2 / FS27: the restored explicit masculine-past cue has its own content revision.
internal const val AUDIT_WAVE_TWO_UNIT11_COMMIT = "2b9dbab531b2d689166aacbc12642466011cc307"

// AF-2 / FS08 and FS27: exact learner-voice corrections for Units 4 and 30.
internal const val AUDIT_WAVE_TWO_LEARNER_VOICE_COMMIT = "58220254ddf5a4a19b61debe621e96979797765b"

// AF-1b CI fix 5 (FS18): accccaf0 -> dc560448 for Unit 17 verbatim clock readings.
internal const val AUDIT_WAVE_ONE_UNIT17_CLOCK_COMMIT = "dc56044834b46326699ede70721d5326633014b3"

// RA-FIX A (D56f): replace the five previous unit bindings with the exact disclosure-repair commit for the seven changed units.
internal const val RA_FIX_ASSESSMENT_CURRICULUM_COMMIT = "8e649c2a8a0e32ce3dfa3fca753ecac343f5dae7"

// RA-FIX B (D56f): 2bff1952 / 267c8c17 -> 70c614b5 for the Unit 26 and 27 curriculum corrections.
internal const val RA_FIX_LESSON_CURRICULUM_COMMIT = "70c614b50537873c062ac89496dd9d6fca6fcdfb"

// RA-FIX C (D87b): Units 1–30 bind 946059b4, where each typed key gained the explicit-stress rule identity.
internal const val RA_FIX_TYPED_RULE_CURRICULUM_COMMIT = "946059b4e78de171db4549130e2cce4a57d11917"

// RA-FIX verification (D56f, D78a): 946059b4 -> d316f07b for the Unit 4 and 27 provenance corrections.
internal const val RA_FIX_LESSON_PROVENANCE_COMMIT = "d316f07b3852c265b500556028b396b72c80df01"

// T21-FIX (D90): Units 1–3 and 5, 946059b4 -> 9f48a84717c0c92289e594485eebe1e1db5170b5; Unit 4, d316f07b -> 9f48a84717c0c92289e594485eebe1e1db5170b5.
internal const val T21_FIX_A_UNITS_1_5_CURRICULUM_COMMIT = "9f48a84717c0c92289e594485eebe1e1db5170b5"

// T21-FIX (D90): Units 11–15, 946059b4e78de171db4549130e2cce4a57d11917 -> 23da803ecb71301e8113740ab60b9957c76bedd0.
internal const val T21_FIX_A_UNITS_11_15_CURRICULUM_COMMIT = "23da803ecb71301e8113740ab60b9957c76bedd0"

// T21-FIX (D90): superseded coverage is removed in Units 2–10 and 12–15.
// Units 2–5 9f48a84717c0c92289e594485eebe1e1db5170b5 -> e474e873eece373d1f654c5bfe9b8f3537405137.
// Units 6–10 57f78fda9f7eda7a18bd79397bb1d438f939c730 -> e474e873eece373d1f654c5bfe9b8f3537405137.
// Units 12–15 23da803ecb71301e8113740ab60b9957c76bedd0 -> e474e873eece373d1f654c5bfe9b8f3537405137.
internal const val T21_FIX_A_FINAL_CURRICULUM_COMMIT = "e474e873eece373d1f654c5bfe9b8f3537405137"

// T21-FIX (D90): T21-FIX-B Group 1 (D96a-c) changes Units 16-21, 23, 24, 26, 27 and 30.
// Unit 27 d316f07b3852c265b500556028b396b72c80df01, the others 946059b4e78de171db4549130e2cce4a57d11917 -> 9895807336cae56e590f637a39602b452fd7eada.
internal const val T21_FIX_B_GROUP_1_CURRICULUM_COMMIT = "9895807336cae56e590f637a39602b452fd7eada"
internal val T21_FIX_B_GROUP_1_UNITS = setOf(16, 17, 18, 19, 20, 21, 23, 24, 26, 27, 30)

// T21-FIX (D90): T21-FIX-B Group 2 changes Units 16, 17, 19 and 20 again:
// 9895807336cae56e590f637a39602b452fd7eada -> b3ea3733aa85dbc05e50c4882e547f5fd167cfce.
internal const val T21_FIX_B_GROUP_2_CURRICULUM_COMMIT = "b3ea3733aa85dbc05e50c4882e547f5fd167cfce"
internal val T21_FIX_B_GROUP_2_UNITS = setOf(16, 17, 19, 20)

// T21-FIX (D90): T21-FIX-B Steps A-B change Unit 17 again (T21-31 feedback markers):
// b3ea3733aa85dbc05e50c4882e547f5fd167cfce -> d3d1b2697a056cba424c24d32e4a46a87c09e77c.
// T21-FIX (D90): the Steps A-B fix pass changes Unit 12 (u12-g-aspect-0) and Unit 17 (quarter-hour remediation):
// d3d1b2697a056cba424c24d32e4a46a87c09e77c -> 8692da59fe6d9a6f61fe184809ff59964b40232f.
internal const val T21_FIX_B_STEP_B_CURRICULUM_COMMIT = "8692da59fe6d9a6f61fe184809ff59964b40232f"
internal val T21_FIX_B_STEP_B_UNITS = setOf(12, 17)

// T21-FIX (D90, D94a): T21-FIX-B Group 3 changes Units 21-30 (text fixes T21-32 to T21-47):
// Units 21, 23, 24, 26, 27 and 30 9895807336cae56e590f637a39602b452fd7eada, Units 22, 25, 28 and 29 their earlier commits
// -> c7e375bcf2c18e2850f6e9b842abe6e48783a1de.
internal const val T21_FIX_B_GROUP_3_CURRICULUM_COMMIT = "c7e375bcf2c18e2850f6e9b842abe6e48783a1de"
internal val T21_FIX_B_GROUP_3_UNITS = (21..30).toSet()

// T21-FIX (D90, D94a, D100): the Group 3 fix pass changes Units 22, 24 and 27 again:
// c7e375bcf2c18e2850f6e9b842abe6e48783a1de -> e41ead8b1b9396f999b6276dd7104fcc8a21c18e.
internal const val T21_FIX_B_D100_CURRICULUM_COMMIT = "e41ead8b1b9396f999b6276dd7104fcc8a21c18e"
internal val T21_FIX_B_D100_UNITS = setOf(22, 24, 27)

// T21-FIX (D90, D95a): the replayed pack reorders provenance and the citations of six Unit 5 and Unit 7 coverage records:
// Units 5 and 7 e474e873eece373d1f654c5bfe9b8f3537405137 -> 05104cbe9c404718768a29676692235f980d95f9.
internal const val T21_FIX_B_REPLAY_CURRICULUM_COMMIT = "05104cbe9c404718768a29676692235f980d95f9"
internal val T21_FIX_B_REPLAY_UNITS = setOf(5, 7)

// DELTA-FIX (D103, D94a): the delta-audit corrections change Units 2, 5, 7, 9, 10, 12, 13, 16, 17, 21 and 27-30:
// their earlier commits -> 381a752818e4fbadf7e1485b6672b78d1803f08f; the D98d fix pass (Units 10 and 12) -> b6a7f6c6.
internal const val DELTA_FIX_CURRICULUM_COMMIT = "b6a7f6c6285e66032094a5fa6140994647e65a01"
internal val DELTA_FIX_UNITS = setOf(2, 5, 7, 9, 10, 12, 13, 16, 17, 21, 27, 28, 29, 30)

// T-AUDIO-2 phase 2 (D110a, D94a): dictations and audio bindings for Units 13, 18, 21 and 25.
internal const val T_AUDIO_2_PHASE2_CURRICULUM_COMMIT = "21ed9f7006239337c6a14b5e9b42ccd7ef89a272"
// T-AUDIO-2 phase 2 CI fix content commit (catalog sync for 73 clips).
internal const val T_AUDIO_2_PHASE2_CI_FIX_CURRICULUM_COMMIT = "21ed9f7006239337c6a14b5e9b42ccd7ef89a272"
internal val T_AUDIO_2_PHASE2_UNITS = setOf(13, 18, 21, 25)

internal fun curriculumCommitForUnit(unitNumber: Int): String =
    // T15a also rewords the Units 6-10 attribution reference, so Units 7-10 bind to the same commit.
    // T19c (D77c, D78a): a3164282 -> cf06337f after the Unit 28 refit and rationale fix.
    // T19c integration: cf06337f / 490beeb3 -> 9600ba4e for the merged curriculum.
    // T19f: 9600ba4e -> f10db07cb39d353eb6f8715d8045ef8a9bce26a2 after C17 voice rewrite.
    if (unitNumber in T_AUDIO_2_PHASE2_UNITS) T_AUDIO_2_PHASE2_CURRICULUM_COMMIT
    else if (unitNumber in DELTA_FIX_UNITS) DELTA_FIX_CURRICULUM_COMMIT
    else if (unitNumber in T21_FIX_B_REPLAY_UNITS) T21_FIX_B_REPLAY_CURRICULUM_COMMIT
    else if (unitNumber in T21_FIX_B_D100_UNITS) T21_FIX_B_D100_CURRICULUM_COMMIT
    else if (unitNumber in T21_FIX_B_GROUP_3_UNITS) T21_FIX_B_GROUP_3_CURRICULUM_COMMIT
    else if (unitNumber in T21_FIX_B_STEP_B_UNITS) T21_FIX_B_STEP_B_CURRICULUM_COMMIT
    else if (unitNumber in T21_FIX_B_GROUP_2_UNITS) T21_FIX_B_GROUP_2_CURRICULUM_COMMIT
    else if (unitNumber in T21_FIX_B_GROUP_1_UNITS) T21_FIX_B_GROUP_1_CURRICULUM_COMMIT
    else if (unitNumber in 2..10 || unitNumber in 12..15) T21_FIX_A_FINAL_CURRICULUM_COMMIT
    else if (unitNumber == 1) T21_FIX_A_UNITS_1_5_CURRICULUM_COMMIT
    else if (unitNumber == 11) T21_FIX_A_UNITS_11_15_CURRICULUM_COMMIT
    else if (unitNumber == 4 || unitNumber == 27) RA_FIX_LESSON_PROVENANCE_COMMIT
    else if (unitNumber in 1..30) RA_FIX_TYPED_RULE_CURRICULUM_COMMIT
    else if (unitNumber in 26..27) RA_FIX_LESSON_CURRICULUM_COMMIT
    else if (unitNumber in setOf(1, 2, 4, 6, 19, 29, 30)) RA_FIX_ASSESSMENT_CURRICULUM_COMMIT
    else if (unitNumber == 11) AUDIT_WAVE_TWO_UNIT11_COMMIT
    else if (unitNumber == 4 || unitNumber == 30) AUDIT_WAVE_TWO_LEARNER_VOICE_COMMIT
    else if (unitNumber in setOf(3, 5, 24, 25, 27, 29)) AUDIT_WAVE_TWO_CURRICULUM_COMMIT
    else if (unitNumber == 17) AUDIT_WAVE_ONE_UNIT17_CLOCK_COMMIT
    else if (unitNumber == 23) AUDIT_WAVE_ONE_SENTENCE_FACTS_COMMIT
    else if (unitNumber == 26) AUDIT_WAVE_ONE_REMEDIATION_COMMIT
    else if (unitNumber == 29) AUDIT_WAVE_ONE_UNIT29_COMMIT
    else if (unitNumber in 3..30) AUDIT_WAVE_ONE_CURRICULUM_COMMIT
    else if (unitNumber in setOf(2, 3, 4, 5, 6, 8, 9, 10, 11, 12, 14, 15, 16, 17, 24, 26, 30)) AUDIO_DICTATION_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_TVAL1B3_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_TVAL1B2_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_TVAL1B1_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T19F2_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T19F_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T19C_INTEGRATION_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T19C_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T19A_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T18DE_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T18E_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T18CD_FIX_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T18D_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T18C2_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T18C1_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T18B_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T18A2_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T18A1_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T17F_N1_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T17G_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T17F_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T17E_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T16C_N3_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T16C_N2_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T17D_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T17C_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T17B_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T17A_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T16F_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T16E_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T16D_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T16C_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T16N2_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T16B_FIX_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T16N1_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T16B_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T16_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T15I_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T15H_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_S1_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T15G_D22_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T15G_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) UNITS_1_30_T15F_CURRICULUM_COMMIT
    else if (unitNumber in 6..10) UNITS_6_10_T15E_CURRICULUM_COMMIT
    else if (unitNumber == 3) UNIT3_T15E_CURRICULUM_COMMIT
    else if (unitNumber == 6) UNIT6_T15A_FACTS_CURRICULUM_COMMIT
    else if (unitNumber in 7..10) UNIT6_T15A_CURRICULUM_COMMIT
    else if (unitNumber == 5) UNIT5_T15N1_CURRICULUM_COMMIT
    else if (unitNumber in 1..4) UNITS_1_5_T14N2_VERIFY_CURRICULUM_COMMIT
    else if (unitNumber == 5) UNIT5_GRAMMAR_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 3) UNIT3_GENDER_TEACHING_CURRICULUM_COMMIT
    else if (unitNumber == 4) UNIT4_PRESENT_TEACHING_CURRICULUM_COMMIT
    else if (unitNumber == 8) UNIT8_PRESENT_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 9) UNIT9_NOUN_BEHAVIOR_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 10) UNIT10_PRESENT_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 11) UNIT11_NOUN_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 12) UNIT12_GENDER_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 13) UNIT13_PRESENT_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 14) UNIT14_PLURAL_POSSESSION_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 15) UNIT15_ASPECT_PREPARATION_CURRICULUM_COMMIT
    else if (unitNumber == 16) UNIT16_CUMULATIVE_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 17) UNIT17_CUMULATIVE_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 18) UNIT18_CUMULATIVE_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 19) UNIT19_CUMULATIVE_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 20) UNIT20_CUMULATIVE_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 21) UNIT21_CUMULATIVE_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 22) UNIT22_CUMULATIVE_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 23) UNIT23_CUMULATIVE_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 24) UNIT24_CUMULATIVE_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 25) UNIT25_CUMULATIVE_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 26) UNIT26_CUMULATIVE_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 27) UNIT27_CUMULATIVE_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 28) UNIT28_CUMULATIVE_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 29) UNIT29_CUMULATIVE_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 30) UNIT30_CUMULATIVE_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 29) UNIT29_PUNCTUATION_CURRICULUM_COMMIT
    else if (unitNumber == 30) UNIT30_LANGUAGE_CURRICULUM_COMMIT
    else if (unitNumber == 20) UNIT20_DIRECTION_CURRICULUM_COMMIT
    else if (unitNumber == 17) UNIT17_QUESTION_TRANSFER_CURRICULUM_COMMIT
    else if (unitNumber == 5) UNITS5_6_RECENT_SELECTION_CURRICULUM_COMMIT
    else if (unitNumber == 6) UNIT6_PRESENT_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 7) UNIT7_GENDER_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 9) UNIT9_WIDER_REVIEW_CURRICULUM_COMMIT
    else if (unitNumber == 28) UNIT28_TIMING_TRANSFER_CURRICULUM_COMMIT
    else if (unitNumber == 24) UNIT24_CONTEXT_TRANSFER_CURRICULUM_COMMIT
    else if (unitNumber == 21) UNIT21_OBJECT_TRANSFER_CURRICULUM_COMMIT
    else if (unitNumber == 1 || unitNumber == 2) UNITS_1_2_LITERACY_CURRICULUM_COMMIT
    else if (unitNumber in 1..30) CONTENT_AUDIT_CORRECTION_CURRICULUM_COMMIT else UNITS_11_15_CURRICULUM_COMMIT

internal const val CURRICULUM_SOURCE_COMMIT = UNITS_6_10_CURRICULUM_COMMIT

internal const val UNIT1_REVIEW_SOURCE_COMMIT = UNITS_1_5_CURRICULUM_COMMIT

internal const val REVIEW_SOURCE_COMMIT = UNITS_1_5_CURRICULUM_COMMIT

internal fun reviewPacketName(unitNumber: Int) = "UNIT_${unitNumber}_REVIEW_PACKET.md"

internal fun reviewManifestName(unitNumber: Int) = "UNIT_${unitNumber}_REVIEW_MANIFEST.json"

internal fun reviewWorksheetName(unitNumber: Int) = "UNIT_${unitNumber}_REVIEW_WORKSHEET.tsv"

internal fun reviewMappingName(unitNumber: Int) = "UNIT_${unitNumber}_OWNED_EDITION_MAPPING_WORKSHEET.tsv"

internal fun reviewFileNames(unitNumber: Int) = listOf(
    reviewPacketName(unitNumber),
    reviewManifestName(unitNumber),
    reviewWorksheetName(unitNumber),
    reviewMappingName(unitNumber),
    UNIT1_INSTRUCTIONS_NAME,
)

internal fun reviewPackageId(unitNumber: Int) = "unit-$unitNumber-linguistic-and-mapping-review"

internal const val UNIT1_REVIEW_APPLICATION_ID = "dev.russiancompanion"

internal const val UNIT1_REVIEW_VERSION_NAME = "2.0.0-dev"

internal const val UNIT1_REVIEW_VERSION_CODE = 5

internal const val UNIT1_PACKET_NAME = "UNIT_1_REVIEW_PACKET.md"

internal const val UNIT1_MANIFEST_NAME = "UNIT_1_REVIEW_MANIFEST.json"

internal const val UNIT1_WORKSHEET_NAME = "UNIT_1_REVIEW_WORKSHEET.tsv"

internal const val UNIT1_MAPPING_NAME = "UNIT_1_OWNED_EDITION_MAPPING_WORKSHEET.tsv"

internal const val UNIT1_INSTRUCTIONS_NAME = "REVIEWER_INSTRUCTIONS.md"

internal val UNIT1_REVIEW_FILE_NAMES = listOf(
    UNIT1_PACKET_NAME,
    UNIT1_MANIFEST_NAME,
    UNIT1_WORKSHEET_NAME,
    UNIT1_MAPPING_NAME,
    UNIT1_INSTRUCTIONS_NAME,
)

private val WORKSHEET_HEADER = listOf(
    "record_id",
    "record_type",
    "objective_ids",
    "session_ids",
    "content",
    "source_id",
    "rights_ids",
    "classification",
    "current_review_status",
    "content_hash",
    "disposition",
    "correction_comment",
    "reviewer_identity",
    "review_date",
    "reviewed_version_digest",
    "reviewer_qualification",
)

private val MAPPING_HEADER = listOf(
    "record_id",
    "record_type",
    "app_title",
    "mapping_record_id",
    "edition_identification",
    "author",
    "publisher_edition",
    "observed_edition_notes",
    "isbn_observation",
    "isbn",
    "owned_copy_verified",
    "corresponding_lesson",
    "corresponding_pages",
    "corresponding_topic",
    "observation_source",
    "unresolved_questions",
    "alignment_disposition",
    "mapping_package_digest",
    "variance_conflict",
    "reviewer_notes",
    "reviewer_identity",
    "review_date",
    "reviewed_version_digest",
    "reviewer_qualification",
)

private val BLANK_REVIEW_COLUMNS = listOf(
    "disposition",
    "correction_comment",
    "reviewer_identity",
    "review_date",
    "reviewed_version_digest",
    "reviewer_qualification",
)

private val BLANK_MAPPING_COLUMNS = listOf(
    "isbn",
    "owned_copy_verified",
    "variance_conflict",
    "reviewer_notes",
    "reviewer_identity",
    "review_date",
    "reviewed_version_digest",
    "reviewer_qualification",
)

private const val OBSERVED_EDITION_TITLE = "The New Penguin Russian Course: A Complete Course for Beginners"

private const val OBSERVED_EDITION_AUTHOR = "Nicholas J. Brown"

private const val OBSERVED_PUBLISHER_IMPRINT = "Penguin Books"

private const val REFERENCE_FILE_COMPARISON =
    " Reference-file comparison retained as reference-file evidence only: three independently valid split PDFs cover ordered PDF indices 1-176, 177-352, and 353-528, total extent 528 PDF indices, in an observed uninterrupted page sequence. Part SHA-256 values are de6715e5ff4c52394a5a68462fafbf1d9608906fe01704af73d44eceb4da1bcd, 7bab8f041ed0a2f6f8e4a27c336c39c395b97b6fcd9d542781f755cef42ee304, and 72384a3305f64115ecf9b6028944ac06b40ca33705ff2b113f9e3ecb7eb3a1da. Concatenation SHA-256 4b3374d001f007a6dd92dfdc8f1a386d5b2591a102a166cf5c003642fdc793bc does not match retained private-file SHA-256 2bcc0c45fac4508adf283f4dd939a7e578cf2c1306fdadf4966300532beb6303 because splitting rewrites PDF object structure. Binary-identity continuity is not established. That mismatch is not evidence of altered instructional content. Printed lesson page N is PDF index N+12. PDF indices 2 and 4 are blank, so no copyright year was read. The introduction is signed SSEES, London, 1996. That year is not a copyright-page year. The back cover prints ISBN 0-14-012041-6. The barcode was read. Formal ISBN verification stays unresolved. The barcode digits are recorded only in the Product Owner acceptance record and are not copied into this worksheet. The Product Owner confirmed the supplied reference file is a legally owned reference copy for private mapping comparison only. That confirmation does not authorize committing, packaging, reproducing, distributing, or adapting Penguin-protected content. Qualified curriculum review is not recorded."

private const val OBSERVED_EDITION_NOTES =
    "Introduction signed Nicholas J. Brown, SSEES, London, 1996. That year is the introduction signature, not a copyright-page year. Scanned file extent was 528 pages. Formal ISBN verification remains unresolved. The Product Owner confirmed that the supplied reference file is a legally owned reference copy for private mapping comparison only. That confirmation is not reviewer verification." +
        REFERENCE_FILE_COMPARISON

private const val MAPPING_OBSERVATION_SOURCE =
    "Product Owner structural mapping input v1.0. Page numbers are printed book pages. The input is private and is not repository curriculum."

private const val UNITS_11_15_EDITION_NOTES =
    "Introduction signed Nicholas J. Brown, SSEES, London, 1996. That year is the introduction signature, not a copyright-page year. Scanned file extent was 528 pages. Formal ISBN verification remains unresolved. The Product Owner confirmed that the supplied reference file is a legally owned reference copy for private mapping comparison only. That confirmation is not reviewer verification. Private-file SHA-256 is 2bcc0c45fac4508adf283f4dd939a7e578cf2c1306fdadf4966300532beb6303." +
        REFERENCE_FILE_COMPARISON

private const val UNITS_11_15_OBSERVATION_SOURCE =
    "Product Owner structural mapping input for Units 11-15, v1.0, visually inspected on 23 September 2026. Page numbers are printed book pages. The private PDF is not repository curriculum."

private const val UNITS_16_20_EDITION_NOTES =
    "Introduction signed Nicholas J. Brown, SSEES, London, 1996. That year is the introduction signature, not a copyright-page year. Scanned file extent was 528 pages. Formal ISBN verification remains unresolved. The Product Owner confirmed that the supplied reference file is a legally owned reference copy for private mapping comparison only. That confirmation is not reviewer verification. Private-file SHA-256 is 2bcc0c45fac4508adf283f4dd939a7e578cf2c1306fdadf4966300532beb6303." +
        REFERENCE_FILE_COMPARISON

private const val UNITS_16_20_OBSERVATION_SOURCE =
    "Product Owner structural mapping input for Units 16-20, v1.0, visually inspected on 24 September 2026. Page numbers are printed book pages. The private PDF is not repository curriculum."

private const val UNITS_21_25_EDITION_NOTES =
    "Introduction signed Nicholas J. Brown, SSEES, London, 1996. That year is the introduction signature, not a copyright-page year. Scanned file extent was 528 pages. Formal ISBN verification remains unresolved. The Product Owner confirmed that the supplied reference file is a legally owned reference copy for private mapping comparison only. That confirmation is not reviewer verification." +
        REFERENCE_FILE_COMPARISON

private const val UNITS_21_25_OBSERVATION_SOURCE =
    "Product Owner structural mapping input for Units 21-25, v1.0, visually inspected on 24 September 2026. Page numbers are printed book pages. The private PDF is not repository curriculum."

private const val UNITS_26_30_EDITION_NOTES =
    "Introduction signed Nicholas J. Brown, SSEES, London, 1996. That year is the introduction signature, not a copyright-page year. Scanned file extent was 528 pages. Formal ISBN verification remains unresolved. The Product Owner confirmed that the supplied reference file is a legally owned reference copy for private mapping comparison only. That confirmation is not reviewer verification." +
        REFERENCE_FILE_COMPARISON

private const val UNITS_26_30_OBSERVATION_SOURCE =
    "Product Owner structural mapping input for Units 26-30, v1.0, visually inspected on 24 September 2026. Page numbers are printed book pages. The private PDF is not repository curriculum. Classification RESEARCH_GAPS_BLOCK_IMPLEMENTATION. This observation is not an approved alignment."

private const val MAPPING_UNRESOLVED_QUESTIONS =
    "Formal ISBN verification and the copyright-page year remain unresolved. Confirm whether app objectives cover the required skill progression without later material. Confirm Unit 1 and Unit 2 linguistic accuracy. Review Units 3-5 only after lawful source-based content is prepared. The Product Owner accepted the observed edition identity and the printed page ranges, including corrected Lessons 21-25, for private mapping comparison only. Binary-identity continuity is not established, and the concatenation mismatch is not evidence of altered instructional content. That acceptance is not qualified curriculum review. Final curriculum audit is not recorded here. Mapping disposition stays PENDING_CURRICULUM_REVIEWER."

private data class StructuralMappingObservation(
    val unitNumber: Int,
    val lessonLabel: String,
    val printedPages: String,
    val topic: String,
    val observedEditionNotes: String = OBSERVED_EDITION_NOTES,
    val observationSource: String = MAPPING_OBSERVATION_SOURCE,
)

private val STRUCTURAL_MAPPING_OBSERVATIONS = listOf(
    StructuralMappingObservation(
        1,
        "Lesson 1",
        "1-11",
        "Cyrillic reading foundation: alphabet, pronunciation orientation, transliteration, and street-sign reading",
    ),
    StructuralMappingObservation(
        2,
        "Lesson 2",
        "12-23",
        "Russian handwriting and additional pronunciation",
    ),
    StructuralMappingObservation(
        3,
        "Lesson 3",
        "24-35",
        "Everyday phrases, naming things, introductory grammar, and grammatical gender",
    ),
    StructuralMappingObservation(
        4,
        "Lesson 4",
        "36-45",
        "Verbs, personal pronouns, present tense, conjugation, word stress, and introduction to nouns and cases",
    ),
    StructuralMappingObservation(
        5,
        "Lesson 5",
        "46-55",
        "Asking questions, the prepositional case, indeclinable nouns, and dialogue work",
    ),
    StructuralMappingObservation(
        6,
        "Lesson 6",
        "56-67",
        "Possession, destinations and movement, the accusative, and personal-name orientation",
    ),
    StructuralMappingObservation(
        7,
        "Lesson 7",
        "68-80",
        "Adjectives, agreement, question and demonstrative forms, case agreement, and introductory adverbs",
    ),
    StructuralMappingObservation(
        8,
        "Lesson 8",
        "81-91",
        "Noun plurals, spelling rules, and availability",
    ),
    StructuralMappingObservation(
        9,
        "Lesson 9",
        "92-106",
        "Cardinal numbers, quantity-driven genitive, and neutral quantity practice",
    ),
    StructuralMappingObservation(
        10,
        "Lesson 10",
        "107-121",
        "Possession and existence, genitive pronouns and prepositions, and genitive adjective agreement",
    ),
    StructuralMappingObservation(
        11,
        "Lesson 11",
        "122-132",
        "Past-tense formation and use, including reflexive verbs",
        UNITS_11_15_EDITION_NOTES,
        UNITS_11_15_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        12,
        "Lesson 12",
        "133-148",
        "Future formation, introductory verbal aspect, the dative case, additional spelling rules, and prepositional plural",
        UNITS_11_15_EDITION_NOTES,
        UNITS_11_15_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        13,
        "Lesson 13",
        "149-161",
        "Aspect in past-tense contexts, tense selection, infinitive aspect, and reported speech",
        UNITS_11_15_EDITION_NOTES,
        UNITS_11_15_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        14,
        "Lesson 14",
        "162-170",
        "Aspect in future-tense contexts and impersonal constructions",
        UNITS_11_15_EDITION_NOTES,
        UNITS_11_15_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        15,
        "Lesson 15",
        "171-187",
        "Requests, imperative forms, and consolidation of aspect use",
        UNITS_11_15_EDITION_NOTES,
        UNITS_11_15_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        16,
        "Lesson 16",
        "188-200",
        "Instrumental case: principal uses; singular and plural noun forms; adjective agreement; common instrumental-governing constructions; instrumental complements with identity, role, or becoming",
        UNITS_16_20_EDITION_NOTES,
        UNITS_16_20_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        17,
        "Lesson 17",
        "201-214",
        "Time, weekdays, calendar dates, years, age expressions, and ordinal numbers",
        UNITS_16_20_EDITION_NOTES,
        UNITS_16_20_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        18,
        "Lesson 18",
        "215-229",
        "Comparative forms, superlative expression, and relative clauses built with the inflected relative pronoun который",
        UNITS_16_20_EDITION_NOTES,
        UNITS_16_20_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        19,
        "Lesson 19",
        "230-239",
        "Conditional constructions with бы; obligation or probability with forms of должен; productive meanings of selected verbal prefixes",
        UNITS_16_20_EDITION_NOTES,
        UNITS_16_20_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        20,
        "Lesson 20",
        "240-256",
        "Unidirectional and multidirectional verbs of motion; motion by foot or transport; carrying/leading motion pairs; selected prefixed motion verbs; cumulative review through Lesson 20",
        UNITS_16_20_EDITION_NOTES,
        UNITS_16_20_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        21,
        "Lesson 21",
        "257-268",
        "Possession with the reflexive possessive pronoun; reflexive reference; and purpose clauses",
        UNITS_21_25_EDITION_NOTES,
        UNITS_21_25_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        22,
        "Lesson 22",
        "269-282",
        "Numeral behavior beyond basic counting, including declined numerals, forms for both and one and a half, compound quantities, and collective or quantity expressions",
        UNITS_21_25_EDITION_NOTES,
        UNITS_21_25_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        23,
        "Lesson 23",
        "283-293",
        "Expressions of elapsed time, duration, ago, during, and distinctions involving completion over a period",
        UNITS_21_25_EDITION_NOTES,
        UNITS_21_25_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        24,
        "Lesson 24",
        "294-304",
        "Negation, case behavior under negation, negative pronouns or particles, and the position or scope of \u043d\u0435",
        UNITS_21_25_EDITION_NOTES,
        UNITS_21_25_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        25,
        "Lesson 25",
        "305-319",
        "Diminutives, Russian personal-name forms, social address, requests, apologies, and polite expressions",
        UNITS_21_25_EDITION_NOTES,
        UNITS_21_25_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        26,
        "Lesson 26",
        "320-331",
        "Stock expressions; indefinite pronouns and adverbs; word order; postal addresses; letter writing; vocabulary and correspondence work",
        UNITS_26_30_EDITION_NOTES,
        UNITS_26_30_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        27,
        "Lesson 27",
        "332-342",
        "Participles: types and stress. Past passive formation and stress are the main lesson. Present passive is marked extra. Active participle formation is not in this lesson.",
        UNITS_26_30_EDITION_NOTES,
        UNITS_26_30_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        28,
        "Lesson 28",
        "343-354",
        "Imperfective and perfective verbal adverbs, formation and use, vocabulary and readings",
        UNITS_26_30_EDITION_NOTES,
        UNITS_26_30_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        29,
        "Lesson 29",
        "355-367",
        "Bookish style, present and past active participles, shipped participial-phrase punctuation, short-form adjectives, and bookish reading",
        UNITS_26_30_EDITION_NOTES,
        UNITS_26_30_OBSERVATION_SOURCE,
    ),
    StructuralMappingObservation(
        30,
        "Lesson 30",
        "368-377",
        "Course orientation, dictionary use, abbreviations, review and application of letter names, particles, vocabulary and a final reading",
        UNITS_26_30_EDITION_NOTES,
        UNITS_26_30_OBSERVATION_SOURCE,
    ),
)

internal data class Unit1ReviewRecord(
    val id: String,
    val type: String,
    val objectiveIds: List<String>,
    val sessionIds: List<String>,
    val content: String,
    val sourceId: String,
    val rightsIds: List<String>,
    val classification: String,
    val reviewStatus: String,
    val contentHash: String,
)

internal data class Unit1ReviewEdge(
    val fromId: String,
    val toId: String,
    val kind: String,
)

internal data class MappingPackageFacts(
    val unitNumber: Int,
    val mappingRecordId: String?,
    val editionTitle: String?,
    val author: String?,
    val publisherImprint: String?,
    val observedEditionNotes: String?,
    val proposedLessonNumber: Int?,
    val printedPageStart: Int?,
    val printedPageEnd: Int?,
    val topicDescription: String?,
    val observationSource: String?,
    val isbnObservation: String?,
    val isbn: String?,
    val mappingDisposition: String?,
)

internal data class Unit1ReviewPackage(
    val unitNumber: Int,
    val contentReviewDigest: String,
    val packContentReviewDigest: String,
    val mappingPackageDigest: String,
    val unitReviewStatus: String,
    val reviewPackageDigest: String,
    val repositorySourceDigest: String,
    val records: List<Unit1ReviewRecord>,
    val edges: List<Unit1ReviewEdge>,
    val unresolved: List<String>,
    val bookDirectedIds: List<String>,
    val unavailableIds: List<String>,
)

internal data class Unit1ReviewFiles(
    val files: Map<String, String>,
)

internal fun buildUnit1ReviewPackage(pack: V2CurriculumPack): Unit1ReviewPackage = buildUnitReviewPackage(pack, 1)

internal fun buildUnitReviewPackage(
    pack: V2CurriculumPack,
    unitNumber: Int,
    mappingFacts: MappingPackageFacts = governedMappingFacts(unitNumber),
): Unit1ReviewPackage = buildUnitReviewPackageWithSource(pack, unitNumber, mappingFacts, curriculumCommitForUnit(unitNumber))

/** Reconstruct a historical digest; current rendering/validation always use the current source binding. */
internal fun buildHistoricalUnitReviewPackage(
    pack: V2CurriculumPack,
    unitNumber: Int,
    recordedSourceCommit: String,
): Unit1ReviewPackage {
    require(Regex("[0-9a-f]{40}").matches(recordedSourceCommit))
    return buildUnitReviewPackageWithSource(pack, unitNumber, governedMappingFacts(unitNumber), recordedSourceCommit)
}

private fun buildUnitReviewPackageWithSource(
    pack: V2CurriculumPack,
    unitNumber: Int,
    mappingFacts: MappingPackageFacts,
    sourceCommit: String,
): Unit1ReviewPackage {
    val unit = pack.unit(unitNumber)
    val unresolved = mutableListOf<String>()
    val records = mutableListOf<Unit1ReviewRecord>()
    val seen = linkedSetOf<String>()
    val edges = mutableListOf<Unit1ReviewEdge>()
    val bookDirected = mutableListOf<String>()
    val unavailable = mutableListOf<String>()
    if (unitNumber !in 1..30) {
        unresolved += "Unit $unitNumber is outside Units 1-30"
    }
    if (unit == null) {
        unresolved += "Unit $unitNumber is missing from the curriculum pack"
        val instructional = V2Validator.unitContentReviewDigest(pack, unitNumber)
        val distinctUnresolved = unresolved.distinct()
        val mappingDigest = mappingPackageDigest(mappingFacts)
        return Unit1ReviewPackage(
            unitNumber = unitNumber,
            contentReviewDigest = instructional,
            packContentReviewDigest = V2Validator.contentReviewDigest(pack),
            mappingPackageDigest = mappingDigest,
            unitReviewStatus = "MISSING",
            reviewPackageDigest = reviewPackageDigest(
                unitNumber,
                "MISSING",
                "",
                "",
                "MISSING",
                instructional,
                mappingDigest,
                emptyList(),
                emptyList(),
                emptyList(),
                emptyList(),
                distinctUnresolved,
                sourceCommit,
            ),
            repositorySourceDigest = repositorySourceDigest(),
            records = emptyList(),
            edges = emptyList(),
            unresolved = distinctUnresolved,
            bookDirectedIds = emptyList(),
            unavailableIds = emptyList(),
        )
    }
    fun add(record: Unit1ReviewRecord) {
        if (!seen.add(record.id)) {
            unresolved += "Curriculum id ${record.id} is emitted more than once before deduplication"
            return
        }
        records += record
    }
    fun addEdge(edge: Unit1ReviewEdge) {
        if (edges.any { it == edge }) {
            unresolved += "Relationship ${edge.fromId} ${edge.kind} ${edge.toId} is duplicated"
            return
        }
        edges += edge
    }
    val unitReviewMatches = pack.unitReviews.filter { it.unitNumber == unitNumber }
    val unitReviewStatus = when (unitReviewMatches.size) {
        0 -> {
            unresolved += "Unit $unitNumber review record is missing"
            "MISSING"
        }
        1 -> {
            add(unitReviewRecord(unitReviewMatches.first()))
            unitReviewMatches.first().status
        }
        else -> {
            unresolved += "Unit $unitNumber has more than one review record"
            "DUPLICATE"
        }
    }
    add(unitRecord(unit))
    val advancement = unit.advancement
    if (advancement == null) {
        unresolved += "Unit $unitNumber advancement rule is missing"
    } else {
        add(
            record(
                id = "unit-$unitNumber-advancement",
                type = "ADVANCEMENT",
                objectiveIds = emptyList(),
                sessionIds = emptyList(),
                content = listOf(
                    "requireInstruction=${advancement.requireInstruction}",
                    "requireBookSelfAttestation=${advancement.requireBookSelfAttestation}",
                    "requireAppChecks=${advancement.requireAppChecks}",
                    "minimumDistinctChecks=${advancement.minimumDistinctChecks}",
                    "requireDueReview=${advancement.requireDueReview}",
                    "tutorOptional=${advancement.tutorOptional}",
                ).joinToString("\n"),
                sourceId = "",
                rightsIds = emptyList(),
                classification = "",
                reviewStatus = "NO_SEPARATE_REVIEW_FIELD",
            ),
        )
    }
    val objectiveOrder = unit.objectives.map { it.id }
    unit.objectives.forEach { objective ->
        add(objectiveRecord(objective))
        objective.instructionStepIds.forEach { stepId ->
            addEdge(Unit1ReviewEdge(objective.id, stepId, "INSTRUCTION"))
            if (pack.step(stepId) == null) unresolved += "Objective ${objective.id} instruction $stepId cannot be resolved"
        }
        objective.exampleIds.forEach { exampleId ->
            addEdge(Unit1ReviewEdge(objective.id, exampleId, "EXAMPLE"))
            if (pack.example(exampleId) == null) unresolved += "Objective ${objective.id} example $exampleId cannot be resolved"
        }
        objective.practiceStepIds.forEach { stepId ->
            addEdge(Unit1ReviewEdge(objective.id, stepId, "PRACTICE"))
            if (pack.step(stepId) == null) unresolved += "Objective ${objective.id} practice $stepId cannot be resolved"
        }
        objective.checkItemIds.forEach { itemId ->
            addEdge(Unit1ReviewEdge(objective.id, itemId, "CHECK"))
            if (pack.item(itemId) == null) unresolved += "Objective ${objective.id} check $itemId cannot be resolved"
        }
        objective.remediationStepIds.forEach { stepId ->
            addEdge(Unit1ReviewEdge(objective.id, stepId, "REMEDIATION"))
            if (pack.step(stepId) == null) unresolved += "Objective ${objective.id} remediation $stepId cannot be resolved"
        }
    }
    val guidedItemIds = linkedSetOf<String>()
    val checkItemIds = linkedSetOf<String>()
    unit.sessions.forEach { session ->
        add(sessionRecord(session))
        session.objectiveIds.forEach { objectiveId ->
            addEdge(Unit1ReviewEdge(session.id, objectiveId, "OBJECTIVE"))
            if (unit.objectives.none { it.id == objectiveId }) {
                unresolved += "Session ${session.id} objective $objectiveId cannot be resolved"
            }
        }
        session.steps.forEach { step ->
            add(stepRecord(pack, unit, step, session))
            if (!step.bookDirection.isNullOrBlank()) bookDirected += step.id
            if (step.kind == "UNAVAILABLE" || !step.unavailableReason.isNullOrBlank()) unavailable += step.id
            if (step.kind == "GUIDED") guidedItemIds += step.itemIds
            if (step.kind == "CHECK") checkItemIds += step.itemIds
            step.remediationStepId?.let { target ->
                addEdge(Unit1ReviewEdge(step.id, target, "REMEDIATION"))
                if (pack.step(target) == null) unresolved += "Step ${step.id} remediation $target cannot be resolved"
            }
            step.exampleIds.forEach { exampleId ->
                addEdge(Unit1ReviewEdge(step.id, exampleId, "EXAMPLE"))
                if (pack.example(exampleId) == null) unresolved += "Step ${step.id} example $exampleId cannot be resolved"
            }
            step.itemIds.forEach { itemId ->
                addEdge(Unit1ReviewEdge(step.id, itemId, "ITEM"))
                if (pack.item(itemId) == null) unresolved += "Step ${step.id} item $itemId cannot be resolved"
            }
            step.referenceIds.forEach { referenceId ->
                addEdge(Unit1ReviewEdge(step.id, referenceId, "REFERENCE"))
                if (pack.reference(referenceId) == null) unresolved += "Step ${step.id} reference $referenceId cannot be resolved"
            }
        }
    }
    val exampleIds = linkedSetOf<String>()
    unit.objectives.forEach { exampleIds += it.exampleIds }
    unit.sessions.forEach { session -> session.steps.forEach { exampleIds += it.exampleIds } }
    exampleIds.forEach { exampleId ->
        val example = pack.example(exampleId) ?: return@forEach
        add(exampleRecord(pack, unit, example))
    }
    val itemIds = linkedSetOf<String>()
    itemIds += guidedItemIds
    itemIds += checkItemIds
    unit.objectives.forEach { itemIds += it.checkItemIds }
    itemIds.forEach { itemId ->
        val item = pack.item(itemId) ?: return@forEach
        val type = when {
            itemId in guidedItemIds && itemId in checkItemIds -> "GUIDED_AND_INDEPENDENT_CHECK"
            itemId in guidedItemIds -> "GUIDED_PRACTICE"
            else -> "INDEPENDENT_CHECK"
        }
        add(itemRecord(pack, unit, item, type))
    }
    val referenceIds = linkedSetOf<String>()
    unit.sessions.forEach { session -> session.steps.forEach { referenceIds += it.referenceIds } }
    referenceIds.forEach { referenceId ->
        val reference = pack.reference(referenceId) ?: return@forEach
        add(referenceRecord(pack, unit, reference))
    }
    pack.provenanceRecords.filter { it.unitNumber == unitNumber }.sortedBy { it.itemId }.forEach { provenance ->
        add(provenanceRecord(pack, unit, provenance))
        if (unit.objectives.none { it.id == provenance.objectiveId }) {
            unresolved += "Provenance ${provenance.itemId} objective ${provenance.objectiveId} cannot be resolved"
        } else {
            addEdge(Unit1ReviewEdge(provenance.objectiveId, provenance.itemId, "PROVENANCE"))
        }
        if (provenance.audioAssetId != null && pack.audioAssets.none { it.id == provenance.audioAssetId }) {
            unresolved += "Provenance ${provenance.itemId} audio ${provenance.audioAssetId} cannot be resolved"
        }
    }
    pack.authoredEnglishRecords.filter { it.unitNumber == unitNumber }.sortedBy { it.id }.forEach { authored ->
        add(authoredEnglishRecord(pack, authored))
    }
    if (unitNumber >= 26) {
        pack.sourceCapabilities.filter { it.unitNumber == unitNumber }.sortedBy { it.id }.forEach { capability ->
            add(
                record(
                    id = capability.id,
                    type = "SOURCE_CAPABILITY",
                    objectiveIds = listOf(capability.objectiveId),
                    sessionIds = emptyList(),
                    content = listOf(
                        "sourceId=${capability.sourceId}",
                        "sourceRevision=${capability.sourceRevision}",
                        "sourceRecordId=${capability.sourceRecordId}",
                        "sourceHash=${capability.sourceHash}",
                        "supportedClaim=${capability.supportedClaim}",
                        "exactSpan=${capability.exactSpan}",
                    ).joinToString("\n"),
                    sourceId = capability.sourceId,
                    rightsIds = pack.rights.filter { it.sourceId == capability.sourceId }.map { it.id },
                    classification = "SOURCE_CAPABILITY",
                    reviewStatus = "IMPLEMENTED_PENDING_FINAL_AUDIT",
                ),
            )
            if (unit.objectives.none { it.id == capability.objectiveId }) {
                unresolved += "Source capability ${capability.id} objective ${capability.objectiveId} cannot be resolved"
            } else {
                addEdge(Unit1ReviewEdge(capability.objectiveId, capability.id, "SOURCE_CAPABILITY"))
            }
        }
    }
    val letterIds = exampleIds.mapNotNull { pack.example(it)?.letterId?.takeIf { id -> id.isNotBlank() } }.distinct()
    letterIds.forEach { letterId ->
        val letter = pack.letter(letterId)
        if (letter == null) {
            unresolved += "Letter $letterId cannot be resolved"
        } else {
            add(letterRecord(pack, unit, letter))
        }
    }
    val sourceIds = records.map { it.sourceId }.filter { it.isNotBlank() }.distinct()
    sourceIds.forEach { sourceId ->
        val source = pack.sources.firstOrNull { it.id == sourceId }
        if (source == null) {
            unresolved += "Source $sourceId cannot be resolved"
        } else {
            add(
                record(
                    id = source.id,
                    type = "SOURCE",
                    objectiveIds = emptyList(),
                    sessionIds = emptyList(),
                    content = listOf(source.title, source.license, source.attribution, source.modification).joinToString("\n"),
                    sourceId = source.id,
                    rightsIds = pack.rights.filter { it.sourceId == source.id }.map { it.id },
                    classification = "",
                    reviewStatus = "NO_SEPARATE_REVIEW_FIELD",
                ),
            )
        }
    }
    val rightsIds = sourceIds.flatMap { sourceId -> pack.rights.filter { it.sourceId == sourceId }.map { it.id } }.distinct()
    rightsIds.forEach { rightsId ->
        val rights = pack.rights.firstOrNull { it.id == rightsId }
        if (rights == null) {
            unresolved += "Rights $rightsId cannot be resolved"
        } else {
            add(
                record(
                    id = rights.id,
                    type = "RIGHTS",
                    objectiveIds = emptyList(),
                    sessionIds = emptyList(),
                    content = listOf(rights.sourceId, rights.license, "permitsAppUse=${rights.permitsAppUse}").joinToString("\n"),
                    sourceId = rights.sourceId,
                    rightsIds = listOf(rights.id),
                    classification = "",
                    reviewStatus = "NO_SEPARATE_REVIEW_FIELD",
                ),
            )
        }
    }
    if (sourceIds.isEmpty()) unresolved += "Unit $unitNumber records do not cite a source"
    objectiveOrder.forEach { objectiveId ->
        if (records.none { it.id == objectiveId }) unresolved += "Objective $objectiveId was not emitted"
    }
    val instructional = V2Validator.unitContentReviewDigest(pack, unitNumber)
    val distinctUnresolved = unresolved.distinct()
    val distinctBookDirected = bookDirected.distinct()
    val distinctUnavailable = unavailable.distinct()
    val mappingDigest = mappingPackageDigest(mappingFacts)
    return Unit1ReviewPackage(
        unitNumber = unitNumber,
        contentReviewDigest = instructional,
        packContentReviewDigest = V2Validator.contentReviewDigest(pack),
        mappingPackageDigest = mappingDigest,
        unitReviewStatus = unitReviewStatus,
        reviewPackageDigest = reviewPackageDigest(
            unitNumber,
            unit.installState,
            unit.readiness,
            unit.mappingStatus,
            unitReviewStatus,
            instructional,
            mappingDigest,
            records,
            edges,
            distinctBookDirected,
            distinctUnavailable,
            distinctUnresolved,
            sourceCommit,
        ),
        repositorySourceDigest = repositorySourceDigest(),
        records = records,
        edges = edges,
        unresolved = distinctUnresolved,
        bookDirectedIds = distinctBookDirected,
        unavailableIds = distinctUnavailable,
    )
}

internal fun renderUnit1ReviewFiles(pack: V2CurriculumPack): Unit1ReviewFiles = renderUnitReviewFiles(pack, 1)

internal fun renderUnitReviewFiles(pack: V2CurriculumPack, unitNumber: Int): Unit1ReviewFiles {
    val review = buildUnitReviewPackage(pack, unitNumber)
    val names = reviewFileNames(unitNumber)
    return Unit1ReviewFiles(
        files = linkedMapOf(
            names[0] to renderPacket(pack, review),
            names[1] to renderManifest(pack, review),
            names[2] to renderWorksheet(review),
            names[3] to renderMappingWorksheet(pack, unitNumber),
            names[4] to renderInstructions(review),
        ),
    )
}

internal fun validateUnit1ReviewFiles(pack: V2CurriculumPack, files: Map<String, String>): List<String> =
    validateUnitReviewFiles(pack, 1, files)

internal fun validateUnitReviewFiles(pack: V2CurriculumPack, unitNumber: Int, files: Map<String, String>): List<String> {
    val errors = mutableListOf<String>()
    val names = reviewFileNames(unitNumber)
    val expected = renderUnitReviewFiles(pack, unitNumber).files
    names.forEach { name ->
        if (name !in files) errors += "Review file $name is omitted"
    }
    files.keys.filter { it !in names }.forEach { name ->
        errors += "Review file $name is not part of the Unit $unitNumber package"
    }
    val rendered = buildUnitReviewPackage(pack, unitNumber)
    if (rendered.unresolved.isNotEmpty()) {
        errors += "Unit $unitNumber review traversal cannot resolve: ${rendered.unresolved.joinToString("; ")}"
    }
    val unit = pack.unit(unitNumber)
    val manifest = files[reviewManifestName(unitNumber)]
    if (manifest != null) {
        val digest = jsonStringField(manifest, "contentReviewDigest")
        val mappingDigest = jsonStringField(manifest, "mappingPackageDigest")
        val packageDigest = jsonStringField(manifest, "reviewPackageDigest")
        val sourceDigest = jsonStringField(manifest, "repositorySourceDigest")
        if (digest != rendered.contentReviewDigest) {
            errors += "Content-review digest does not match the application digest"
        }
        if (mappingDigest != rendered.mappingPackageDigest) {
            errors += "Mapping package digest does not match the structural mapping"
        }
        if (packageDigest != rendered.reviewPackageDigest) {
            errors += "Review package digest does not match the review package"
        }
        if (mappingDigest != null && mappingDigest == digest) {
            errors += "Mapping package digest is only an alias of the content-review digest"
        }
        if (mappingDigest != null && mappingDigest == packageDigest) {
            errors += "Review package digest is only an alias of the mapping package digest"
        }
        if (sourceDigest != rendered.repositorySourceDigest) {
            errors += "Repository source digest does not match the release binding"
        }
        if (digest != null && digest == packageDigest) {
            errors += "Review package digest is only an alias of the content-review digest"
        }
        if (digest != null && digest == sourceDigest) {
            errors += "Content-review digest collides with the repository source digest"
        }
        if (packageDigest != null && packageDigest == sourceDigest) {
            errors += "Review package digest collides with the repository source digest"
        }
        if (jsonStringField(manifest, "packageId") != reviewPackageId(unitNumber)) {
            errors += "Review package is not for Unit $unitNumber"
        }
        val recordedCommit = jsonStringField(manifest, "curriculumSourceCommit")
        val unitCommit = curriculumCommitForUnit(unitNumber)
        if (recordedCommit != unitCommit) {
            errors += "Package curriculum source commit does not match the curriculum revision"
        }
        if (recordedCommit != null) {
            errors += curriculumSourceCommitErrors(recordedCommit, reviewRepositoryRoot(), unitNumber)
        }
        if (unit != null && jsonStringField(manifest, "installState") != unit.installState) {
            errors += "Package does not keep Unit $unitNumber in ${unit.installState}"
        }
        if (unit != null && jsonStringField(manifest, "readiness") != unit.readiness) {
            errors += "Package does not keep Unit $unitNumber readiness ${unit.readiness}"
        }
        if (unit != null && jsonStringField(manifest, "mappingStatus") != unit.mappingStatus) {
            errors += "Package does not keep the Unit $unitNumber mapping unsigned"
        }
        val unitReview = pack.unitReviews.singleOrNull { it.unitNumber == unitNumber }
        val expectedReviewStatus = if (unitReview == null && pack.unitReviews.count { it.unitNumber == unitNumber } > 1) {
            "DUPLICATE"
        } else {
            unitReview?.status ?: "MISSING"
        }
        if (jsonStringField(manifest, "unitReviewStatus") != expectedReviewStatus) {
            errors += "Package does not keep the Unit $unitNumber review pending"
        }
        if (jsonStringField(manifest, "packContentReviewDigest") != V2Validator.contentReviewDigest(pack)) {
            errors += "Pack content-review digest does not match the repository aggregate"
        }
        if (jsonStringField(manifest, "contentReviewDigest") == jsonStringField(manifest, "packContentReviewDigest")) {
            errors += "Unit content-review digest is only an alias of the pack aggregate"
        }
        val recordsJson = manifest.substringAfter("\"records\": [").substringBefore("\n  ],\n  \"edges\"")
        val ids = Regex("\"id\": \"([^\"]+)\"").findAll(recordsJson).map { it.groupValues[1] }.toList()
        if (ids.size != ids.distinct().size) errors += "Manifest repeats a stable id"
        val expectedIds = rendered.records.map { it.id }
        if (ids != expectedIds) errors += "Manifest record ids do not match the Unit $unitNumber traversal"
        rendered.records.forEach { record ->
            if (!manifest.contains("\"contentHash\": \"${record.contentHash}\"")) {
                errors += "Content hash for ${record.id} does not match"
            }
        }
        val edgesJson = manifest.substringAfter("\"edges\": [").substringBefore("\n  ],\n  \"bookDirectedIds\"")
        val edgeTriples = Regex("\"from\": \"([^\"]+)\", \"to\": \"([^\"]+)\", \"kind\": \"([^\"]+)\"").findAll(edgesJson).map {
            Triple(it.groupValues[1], it.groupValues[2], it.groupValues[3])
        }.toList()
        val expectedEdges = rendered.edges.map { Triple(it.fromId, it.toId, it.kind) }
        if (edgeTriples != expectedEdges) errors += "Manifest edges do not match the Unit $unitNumber traversal"
    }
    val worksheet = files[reviewWorksheetName(unitNumber)]
    if (worksheet != null) {
        errors += worksheetErrors(worksheet, rendered, unitNumber)
    }
    val mapping = files[reviewMappingName(unitNumber)]
    if (mapping != null) {
        errors += mappingErrors(mapping, pack, unitNumber)
    }
    val combined = files.values.joinToString("\n")
    val instructional = files.filterKeys { it != reviewMappingName(unitNumber) }.values.joinToString("\n")
    if (combined.contains("Penguin-aligned")) errors += "Package describes Unit $unitNumber as Penguin-aligned"
    if (instructional.contains("The New Penguin Russian Course")) errors += "Package introduces Penguin prose"
    if (Regex("(?i)exercise\\s+\\d+").containsMatchIn(combined)) errors += "Package introduces Penguin exercise content"
    if (combined.contains("Qualified Reviewer")) errors += "Package fabricates a reviewer identity"
    if (combined.contains("installState: INSTALLED") || combined.contains("\"installState\": \"INSTALLED\"")) {
        errors += "Package describes Unit $unitNumber as installed"
    }
    if (combined.contains("\"readiness\": \"INSTALLABLE\"") || combined.contains("readiness: INSTALLABLE")) {
        errors += "Package describes Unit $unitNumber as installable"
    }
    if (combined.contains("\"readiness\": \"REVIEW_APPROVED\"") || combined.contains("readiness: REVIEW_APPROVED")) {
        errors += "Package describes Unit $unitNumber as reviewed"
    }
    if (combined.contains("\"status\": \"APPROVED\"") || combined.contains("unitReviewStatus\": \"APPROVED\"") || combined.contains("linguisticReviewStatus\": \"APPROVED\"")) {
        errors += "Package pre-populates linguistic review as approved"
    }
    if (combined.contains("08663616a79af9009c657ecfb66d7f6d42a531bf")) {
        errors += "Package records a curriculum commit that predates this curriculum"
    }
    expected.forEach { (name, text) ->
        val actual = files[name] ?: return@forEach
        if (actual != text) errors += "Review file $name is not the deterministic rendering"
    }
    return errors.distinct()
}

private fun worksheetErrors(worksheet: String, rendered: Unit1ReviewPackage, unitNumber: Int): List<String> {
    val errors = mutableListOf<String>()
    val rows = parseTsv(worksheet)
    if (rows.isEmpty()) return listOf("Review worksheet is empty")
    if (rows.first() != WORKSHEET_HEADER) errors += "Review worksheet header is not the governed column set"
    val body = rows.drop(1)
    val ids = body.map { it[0] }
    if (ids.size != ids.distinct().size) errors += "Review worksheet repeats a stable id"
    if (ids != rendered.records.map { it.id }) errors += "Review worksheet omits or reorders a Unit $unitNumber record"
    val disposition = WORKSHEET_HEADER.indexOf("disposition")
    val identity = WORKSHEET_HEADER.indexOf("reviewer_identity")
    val date = WORKSHEET_HEADER.indexOf("review_date")
    val digest = WORKSHEET_HEADER.indexOf("reviewed_version_digest")
    val comment = WORKSHEET_HEADER.indexOf("correction_comment")
    val qualification = WORKSHEET_HEADER.indexOf("reviewer_qualification")
    val hash = WORKSHEET_HEADER.indexOf("content_hash")
    body.forEachIndexed { index, row ->
        if (row.size != WORKSHEET_HEADER.size) {
            errors += "Review worksheet row ${index + 2} has the wrong column count"
            return@forEachIndexed
        }
        if (row[disposition].isNotBlank() || row[identity].isNotBlank() || row[date].isNotBlank() || row[digest].isNotBlank() || row[comment].isNotBlank() || row[qualification].isNotBlank()) {
            errors += "Review worksheet pre-populates a reviewer field for ${row[0]}"
        }
        if (row[disposition] == "APPROVED" || row[disposition] == "CORRECTION_REQUIRED" || row[disposition] == "REJECTED") {
            errors += "Review worksheet disposition for ${row[0]} is not blank"
        }
        val expected = rendered.records.firstOrNull { it.id == row[0] }
        if (expected != null && row[hash] != expected.contentHash) {
            errors += "Review worksheet hash for ${row[0]} does not match"
        }
    }
    return errors
}

private fun mappingErrors(mapping: String, pack: V2CurriculumPack, unitNumber: Int): List<String> {
    val errors = mutableListOf<String>()
    val unit = pack.unit(unitNumber) ?: return listOf("Unit $unitNumber is missing")
    val rows = parseTsv(mapping)
    if (rows.isEmpty()) return listOf("Mapping worksheet is empty")
    if (rows.first() != MAPPING_HEADER) errors += "Mapping worksheet header is not the governed column set"
    val expectedIds = unit.objectives.map { it.id } + unit.sessions.map { it.id }
    val body = rows.drop(1)
    val ids = body.map { it[0] }
    if (ids.size != ids.distinct().size) errors += "Mapping worksheet repeats a stable id"
    if (ids != expectedIds) errors += "Mapping worksheet does not list every Unit $unitNumber objective and session"
    val observation = STRUCTURAL_MAPPING_OBSERVATIONS.firstOrNull { it.unitNumber == unitNumber }
    if (body.isNotEmpty() && observation == null) {
        errors += "Mapping worksheet has rows for Unit $unitNumber without a structural observation"
    }
    body.forEach { row ->
        if (row.size != MAPPING_HEADER.size) {
            errors += "Mapping worksheet row ${row.firstOrNull()} has the wrong column count"
            return@forEach
        }
        val value = { column: String -> row[MAPPING_HEADER.indexOf(column)] }
        BLANK_MAPPING_COLUMNS.forEach { column ->
            if (value(column).isNotBlank()) {
                errors += "Mapping worksheet pre-populates $column for ${row[0]}"
            }
        }
        if (value("isbn").isNotBlank() || Regex("(?i)\\b97[89]\\d{10}\\b").containsMatchIn(value("isbn"))) {
            errors += "Mapping worksheet records an invented ISBN for ${row[0]}"
        }
        if (value("app_title").contains(OBSERVED_EDITION_TITLE)) {
            errors += "Mapping worksheet places edition identity in app content for ${row[0]}"
        }
        listOf(
            "edition_identification",
            "author",
            "publisher_edition",
            "observed_edition_notes",
            "corresponding_lesson",
            "corresponding_pages",
            "observation_source",
            "unresolved_questions",
        ).forEach { column ->
            if (Regex("[\\u0400-\\u04FF]").containsMatchIn(value(column))) {
                errors += "Mapping worksheet introduces Russian lesson content in $column for ${row[0]}"
            }
        }
        val topic = value("corresponding_topic")
        if (Regex("[\\u0400-\\u04FF]").containsMatchIn(topic) && topic != observation?.topic) {
            errors += "Mapping worksheet introduces Russian lesson content in corresponding_topic for ${row[0]}"
        }
        if (observation != null) {
            if (value("edition_identification") != OBSERVED_EDITION_TITLE ||
                value("author") != OBSERVED_EDITION_AUTHOR ||
                value("publisher_edition") != OBSERVED_PUBLISHER_IMPRINT
            ) {
                errors += "Mapping worksheet is missing edition identity for ${row[0]}"
            }
            if (value("corresponding_lesson") != observation.lessonLabel || value("corresponding_lesson") != "Lesson $unitNumber") {
                errors += "Mapping worksheet is for the wrong unit or lesson for ${row[0]}"
            }
            if (value("corresponding_pages") != observation.printedPages) {
                errors += "Mapping worksheet page range does not match the observed pages for ${row[0]}"
            }
            if (value("corresponding_pages").isBlank() && value("alignment_disposition") == "APPROVED") {
                errors += "Mapping worksheet approves a blank page range for ${row[0]}"
            }
            if (value("corresponding_topic") != observation.topic) {
                errors += "Mapping worksheet topic does not match the structural observation for ${row[0]}"
            }
            if (value("observation_source") != observation.observationSource) {
                errors += "Mapping worksheet observation source does not match the structural input for ${row[0]}"
            }
            if (value("observed_edition_notes") != observation.observedEditionNotes) {
                errors += "Mapping worksheet edition notes do not match the structural observation for ${row[0]}"
            }
            if (value("alignment_disposition") != "PENDING_CURRICULUM_REVIEWER") {
                errors += "Mapping worksheet disposition for ${row[0]} is not pending"
            }
            if (value("alignment_disposition") == "APPROVED") {
                if (value("corresponding_pages").isBlank()) {
                    errors += "Mapping worksheet approves a blank page range for ${row[0]}"
                }
                if (value("reviewer_identity").isBlank() || value("reviewer_qualification").isBlank()) {
                    errors += "Mapping worksheet is APPROVED without an identified qualified reviewer for ${row[0]}"
                }
                val digest = value("reviewed_version_digest")
                if (digest != V2Validator.unitContentReviewDigest(pack, unitNumber)) {
                    errors += "Mapping worksheet reviewed content digest does not match the unit content-review digest for ${row[0]}"
                }
            }
            if (value("isbn_observation") != "UNRESOLVED") {
                errors += "Mapping worksheet ISBN observation is not unresolved for ${row[0]}"
            }
            if (value("mapping_record_id") != "map-pending-unit-$unitNumber") {
                errors += "Mapping worksheet is for the wrong unit or lesson for ${row[0]}"
            }
            val parsed = mappingFactsFromRow(unitNumber, row)
            val computed = mappingPackageDigest(parsed)
            if (value("mapping_package_digest") != computed) {
                errors += "Mapping package digest does not match the structural mapping facts for ${row[0]}"
            }
            if (computed != mappingPackageDigest(governedMappingFacts(unitNumber))) {
                errors += "Mapping package digest does not match the governed mapping for ${row[0]}"
            }
        }
    }
    if (Regex("(?i)\\b97[89]\\d{10}\\b|\\b\\d{9}[\\dX]\\b").containsMatchIn(mapping)) {
        errors += "Mapping worksheet records an invented ISBN"
    }
    // Matches a fixed list of known prohibited mapping-input markers only.
    // This is not comprehensive copyright detection and does not recognize every copy or paraphrase.
    if (mapping.contains(".pdf", ignoreCase = true) || mapping.contains("PENGUIN_EDITION_MAPPING_INPUT")) {
        errors += "Mapping worksheet matches a known prohibited mapping-input marker"
    }
    val governedDigest = mappingPackageDigest(governedMappingFacts(unitNumber))
    if (STRUCTURAL_MAPPING_OBSERVATIONS.any { it.unitNumber == unitNumber } && !mapping.contains("mappingPackageDigest: $governedDigest")) {
        errors += "Mapping worksheet omits the mapping package digest"
    }
    if (!mapping.contains("must not contain copied Penguin prose")) {
        errors += "Mapping worksheet omits the Penguin-prose warning"
    }
    if (!mapping.contains("Observed edition facts") || !mapping.contains("Proposed structural mapping") || !mapping.contains("Unresolved facts") || !mapping.contains("Final curriculum audit is not recorded")) {
        errors += "Mapping worksheet does not distinguish observed, proposed, unresolved, and linguistic-review facts"
    }
    return errors.distinct()
}

private fun renderPacket(pack: V2CurriculumPack, review: Unit1ReviewPackage): String {
    val unitRecord = review.records.firstOrNull { it.type == "UNIT" }
    val unit = pack.unit(review.unitNumber)
    return buildString {
        append("# Unit ${review.unitNumber} linguistic and owned-edition mapping packet\n\n")
        append("This packet prepares review. It records an unsigned structural mapping proposal. It does not record a qualified review, an approved edition alignment, or an install decision.\n\n")
        append("The owned-edition mapping worksheet separates observed edition facts, the proposed lesson and printed page range, unresolved edition questions, and matters that still require qualified linguistic review. ")
        append("ISBN, owned-copy verification, variance, reviewer identity, qualification, date, and approval stay blank. ")
        append("The disposition remains PENDING_CURRICULUM_REVIEWER.\n\n")
        if (unit?.installState == "DEVELOPMENT" && unit.readiness == "CONTENT_COMPLETE_REVIEW_PENDING") {
            append("Unit ${review.unitNumber} remains in development. Its readiness is content-complete and review-pending. ")
        } else {
            append("Unit ${review.unitNumber} install state is ${unit?.installState ?: "missing"} and readiness is ${unit?.readiness?.ifBlank { "unset" } ?: "unset"}. ")
        }
        if (unit?.mappingStatus == "PENDING_CURRICULUM_REVIEWER") {
            append("The Lesson ${review.unitNumber} relationship is a proposed, unsigned mapping. It is not an approved edition alignment.\n\n")
        } else {
            append("No owned-edition mapping is approved for this unit.\n\n")
        }
        append("## Package identity\n\n")
        append("- Schema version: $UNIT1_REVIEW_SCHEMA_VERSION\n")
        append("- Application: $UNIT1_REVIEW_APPLICATION_ID\n")
        append("- Version: $UNIT1_REVIEW_VERSION_NAME ($UNIT1_REVIEW_VERSION_CODE)\n")
        append("- Curriculum source commit: ${curriculumCommitForUnit(review.unitNumber)}\n")
        append("- Unit content-review SHA-256: ${review.contentReviewDigest}\n")
        append("- Mapping-package SHA-256: ${review.mappingPackageDigest}\n")
        append("- Pack content-review SHA-256: ${review.packContentReviewDigest}\n")
        append("- Review-package SHA-256: ${review.reviewPackageDigest}\n")
        append("- Repository source SHA-256: ${review.repositorySourceDigest}\n\n")
        append("`unitContentReviewDigest` binds this unit's instructional curriculum. ")
        append("It covers this unit and the reachable instructional records, relationships, shared dependencies, sources, rights, assets, and advancement rule. ")
        append("It does not cover any other unit. Recording a review status, reviewer signature, mapping approval, install state, or readiness does not change it.\n\n")
        append("`mappingPackageDigest` binds the proposed edition-mapping facts for Unit ${review.unitNumber}: edition identity, lesson, printed page range, topic description, observation source, ISBN observation state, and the pending disposition. ")
        append("Reviewer identity, qualification, date, notes, correction notes, and signature stay outside that digest.\n\n")
        append("`packContentReviewDigest` is the repository aggregate of instructional curriculum. It is not an approval of this unit, and it is not part of the review-package digest.\n\n")
        append("`reviewPackageDigest` identifies this complete pending review package. It binds the ordered instructional records and the mapping-package digest. ")
        append("Changing a proposed page range or topic changes the mapping-package digest and therefore this package digest.\n\n")
        append("`repositorySourceDigest` binds repository and release inputs. Recording an approval later changes that repository hash. ")
        append("That change does not replace the signed content-review digest or the mapping-package digest.\n\n")
        append("The marker scan used by this package detects only a fixed list of known prohibited mapping-input markers. ")
        append("It is not comprehensive copyright detection and cannot recognize every copy or close paraphrase of protected material.\n\n")
        append("## Unit\n\n")
        append(unitRecord?.content ?: "Unit ${review.unitNumber} is missing.")
        append("\n\n## Not yet approved\n\n")
        append("No reviewer has signed this packet. Reviewer identity, qualification, review date, disposition, and reviewed digest are blank. ")
        append("Do not treat this development unit as reviewed, installable, or installed.\n\n")
        append("## Records\n\n")
        review.records.forEach { record ->
            append("### ${record.type} `${record.id}`\n\n")
            append("- Objectives: ${record.objectiveIds.joinToString(", ").ifBlank { "none" }}\n")
            append("- Sessions: ${record.sessionIds.joinToString(", ").ifBlank { "none" }}\n")
            append("- Source: ${record.sourceId.ifBlank { "none" }}\n")
            append("- Rights: ${record.rightsIds.joinToString(", ").ifBlank { "none" }}\n")
            append("- Classification: ${record.classification.ifBlank { "none" }}\n")
            append("- Current review status: ${record.reviewStatus}\n")
            append("- Content hash: ${record.contentHash}\n\n")
            append(record.content)
            append("\n\n")
        }
        append("## Instructional relationships\n\n")
        if (review.edges.isEmpty()) {
            append("None.\n\n")
        } else {
            review.edges.forEach { append("- `${it.fromId}` ${it.kind} `${it.toId}`\n") }
        }
        append("\n## Book-directed experiences\n\n")
        if (review.bookDirectedIds.isEmpty()) append("None.\n\n") else review.bookDirectedIds.forEach { append("- `$it`\n") }
        if (review.unitNumber >= 26 && unit != null) {
            append("\n## Unsupported-capability register\n\n")
            val supported = pack.sourceCapabilities.filter { it.unitNumber == review.unitNumber }
            if (supported.isEmpty()) append("None admitted.\n\n") else supported.forEach { append("- `${it.id}` supports `${it.supportedClaim}` for `${it.objectiveId}`\n") }
            val unsupported = unit.objectives.filter { it.kind == "GUIDANCE" }
            if (unsupported.isEmpty()) append("\nNo guidance objective is recorded.\n\n") else {
                append("\nGuidance objectives stay unsupported until an admitted frozen capability exists:\n\n")
                unsupported.forEach { append("- `${it.id}` ${it.title}\n") }
            }
            append("\n## Book-directed register\n\n")
            val bookSteps = unit.sessions.flatMap { it.steps }.filter { !it.bookDirection.isNullOrBlank() || !it.unavailableReason.isNullOrBlank() }
            if (bookSteps.isEmpty()) append("None.\n\n") else bookSteps.forEach { step ->
                append("- `${step.id}` ${step.bookDirection ?: step.unavailableReason.orEmpty()}\n")
            }
            append("\n## Optional non-gating register\n\n")
            val optional = unit.objectives.filter { !it.gating }
            if (optional.isEmpty()) append("None.\n\n") else optional.forEach { append("- `${it.id}` ${it.title}\n") }
        }
        append("\n## Unavailable experiences\n\n")
        if (review.unavailableIds.isEmpty()) append("None.\n\n") else review.unavailableIds.forEach { append("- `$it`\n") }
        append("\n## Unresolved relationships\n\n")
        if (review.unresolved.isEmpty()) append("None. Every referenced Unit ${review.unitNumber} identifier resolves.\n") else review.unresolved.forEach { append("- $it\n") }
    }
}

private fun renderManifest(pack: V2CurriculumPack, review: Unit1ReviewPackage): String {
    val unitRecord = review.records.firstOrNull { it.type == "UNIT" }
    val unit = pack.unit(review.unitNumber)
    val counts = review.records.groupingBy { it.type }.eachCount().toSortedMap()
    return buildString {
        append("{\n")
        append("  \"schemaVersion\": $UNIT1_REVIEW_SCHEMA_VERSION,\n")
        append("  \"packageId\": ${jsonString(reviewPackageId(review.unitNumber))},\n")
        append("  \"applicationId\": ${jsonString(UNIT1_REVIEW_APPLICATION_ID)},\n")
        append("  \"versionName\": ${jsonString(UNIT1_REVIEW_VERSION_NAME)},\n")
        append("  \"versionCode\": $UNIT1_REVIEW_VERSION_CODE,\n")
        append("  \"curriculumSourceCommit\": ${jsonString(curriculumCommitForUnit(review.unitNumber))},\n")
        append("  \"contentReviewDigest\": ${jsonString(review.contentReviewDigest)},\n")
        append("  \"mappingPackageDigest\": ${jsonString(review.mappingPackageDigest)},\n")
        append("  \"packContentReviewDigest\": ${jsonString(review.packContentReviewDigest)},\n")
        append("  \"reviewPackageDigest\": ${jsonString(review.reviewPackageDigest)},\n")
        append("  \"repositorySourceDigest\": ${jsonString(review.repositorySourceDigest)},\n")
        append("  \"unitReviewStatus\": ${jsonString(review.unitReviewStatus)},\n")
        append("  \"unit\": {\n")
        append("    \"id\": ${jsonString(unit?.id ?: "unit-${review.unitNumber}")},\n")
        append("    \"installState\": ${jsonString(unit?.installState ?: "MISSING")},\n")
        append("    \"readiness\": ${jsonString(unit?.readiness.orEmpty())},\n")
        append("    \"mappingStatus\": ${jsonString(unit?.mappingStatus ?: "MISSING")},\n")
        append("    \"contentHash\": ${jsonString(unitRecord?.contentHash.orEmpty())}\n")
        append("  },\n")
        append("  \"counts\": {\n")
        counts.entries.forEachIndexed { index, (type, count) ->
            val comma = if (index == counts.size - 1) "" else ","
            append("    ${jsonString(type)}: $count$comma\n")
        }
        append("  },\n")
        append("  \"records\": [\n")
        review.records.forEachIndexed { index, record ->
            val comma = if (index == review.records.lastIndex) "" else ","
            append("    {\"id\": ${jsonString(record.id)}, \"type\": ${jsonString(record.type)}, \"objectiveIds\": ${jsonArray(record.objectiveIds)}, \"sessionIds\": ${jsonArray(record.sessionIds)}, \"contentHash\": ${jsonString(record.contentHash)}, \"sourceId\": ${jsonString(record.sourceId)}, \"rightsIds\": ${jsonArray(record.rightsIds)}, \"reviewStatus\": ${jsonString(record.reviewStatus)}}$comma\n")
        }
        append("  ],\n")
        append("  \"edges\": [\n")
        review.edges.forEachIndexed { index, edge ->
            val comma = if (index == review.edges.lastIndex) "" else ","
            append("    {\"from\": ${jsonString(edge.fromId)}, \"to\": ${jsonString(edge.toId)}, \"kind\": ${jsonString(edge.kind)}}$comma\n")
        }
        append("  ],\n")
        append("  \"bookDirectedIds\": ${jsonArray(review.bookDirectedIds)},\n")
        append("  \"unavailableIds\": ${jsonArray(review.unavailableIds)},\n")
        append("  \"unresolved\": ${jsonArray(review.unresolved)}\n")
        append("}\n")
    }
}

private fun renderWorksheet(review: Unit1ReviewPackage): String {
    val lines = mutableListOf(WORKSHEET_HEADER.joinToString("\t"))
    review.records.forEach { record ->
        lines += listOf(
            record.id,
            record.type,
            record.objectiveIds.joinToString(","),
            record.sessionIds.joinToString(","),
            record.content,
            record.sourceId,
            record.rightsIds.joinToString(","),
            record.classification,
            record.reviewStatus,
            record.contentHash,
            "",
            "",
            "",
            "",
            "",
            "",
        ).joinToString("\t") { escapeTsv(it) }
    }
    lines += "# Allowed disposition values, to be entered by the reviewer and not by this generator: APPROVED, CORRECTION_REQUIRED, REJECTED."
    lines += "# Reviewer identity, qualification, review date, correction comment, and reviewed version digest must stay blank until a human reviewer completes them."
    return lines.joinToString("\n") + "\n"
}

private fun renderMappingWorksheet(pack: V2CurriculumPack, unitNumber: Int): String {
    val unit = pack.unit(unitNumber) ?: error("Unit $unitNumber is missing")
    val facts = governedMappingFacts(unitNumber)
    val digest = mappingPackageDigest(facts)
    val lines = mutableListOf(
        "# Warning: this worksheet must not contain copied Penguin prose or exercises.",
        "# Observed edition facts: edition_identification, author, publisher_edition, and observed_edition_notes.",
        "# Proposed structural mapping: corresponding_lesson, corresponding_pages, corresponding_topic, and alignment_disposition PENDING_CURRICULUM_REVIEWER.",
        "# Unresolved facts: isbn, owned_copy_verified, variance_conflict, and unresolved_questions. The isbn column stays blank. isbn_observation stays UNRESOLVED. A back-cover reading in the edition notes is not an accepted ISBN.",
        "# Final curriculum audit is not recorded. Reviewer identity, qualification, date, notes, and reviewed digest stay blank. This worksheet is not an approval. IMPLEMENTED_PENDING_FINAL_AUDIT is not OWNER_ACCEPTED.",
        "# mappingRecordId: ${facts.mappingRecordId.orEmpty()}",
        "# mappingPackageDigest: $digest",
        "# mappingPackageDigest binds the proposed edition-mapping facts. Reviewer identity, qualification, date, notes, correction notes, and signature are outside this digest.",
        "# The marker scan detects only known prohibited mapping-input markers. It is not comprehensive copyright detection.",
        MAPPING_HEADER.joinToString("\t"),
    )
    val populated = facts.mappingRecordId != null
    if (unitNumber in 26..30 && populated) {
        lines.add(
            8,
            "# This worksheet records a pending structural observation only. It is not a review packet and it does not approve instructional content.",
        )
    }
    if (unit.objectives.isEmpty() && unit.sessions.isEmpty()) {
        if (unitNumber !in 26..30) {
            lines.add(
                8,
                "# This worksheet records a pending structural observation only. It is not a review packet and it does not approve instructional content.",
            )
        }
        lines += mappingRow(unit.id, "UNIT", unit.title, if (populated) facts else null, digest)
    } else {
        unit.objectives.forEach { objective ->
            lines += mappingRow(objective.id, "OBJECTIVE", objective.title, if (populated) facts else null, digest)
        }
        unit.sessions.forEach { session ->
            lines += mappingRow(session.id, "SESSION", session.title, if (populated) facts else null, digest)
        }
    }
    return lines.joinToString("\n") + "\n"
}

internal fun structuralMappingWorksheet(pack: V2CurriculumPack, unitNumber: Int): String {
    return renderMappingWorksheet(pack, unitNumber)
}

private fun mappingRow(
    id: String,
    type: String,
    title: String,
    facts: MappingPackageFacts?,
    digest: String,
): String {
    val structural = if (facts == null) {
        List(15) { "" }
    } else {
        listOf(
            facts.mappingRecordId.orEmpty(),
            facts.editionTitle.orEmpty(),
            facts.author.orEmpty(),
            facts.publisherImprint.orEmpty(),
            facts.observedEditionNotes.orEmpty(),
            facts.isbnObservation.orEmpty(),
            facts.isbn.orEmpty(),
            "",
            "Lesson ${facts.proposedLessonNumber}",
            "${facts.printedPageStart}-${facts.printedPageEnd}",
            facts.topicDescription.orEmpty(),
            facts.observationSource.orEmpty(),
            MAPPING_UNRESOLVED_QUESTIONS,
            facts.mappingDisposition.orEmpty(),
            digest,
        )
    }
    return (listOf(id, type, title) + structural + List(6) { "" })
        .joinToString("\t") { escapeTsv(it) }
}

private fun renderInstructions(review: Unit1ReviewPackage): String {
    return """
        # Reviewer instructions for the Unit ${review.unitNumber} packet

        Schema version: $UNIT1_REVIEW_SCHEMA_VERSION
        Application: $UNIT1_REVIEW_APPLICATION_ID $UNIT1_REVIEW_VERSION_NAME ($UNIT1_REVIEW_VERSION_CODE)
        Curriculum source commit: ${curriculumCommitForUnit(review.unitNumber)}
        Unit content-review digest: ${review.contentReviewDigest}
        Mapping-package digest: ${review.mappingPackageDigest}
        Pack content-review digest: ${review.packContentReviewDigest}
        Review-package digest: ${review.reviewPackageDigest}
        Repository source digest: ${review.repositorySourceDigest}

        This packet was generated from the packaged curriculum at curriculum source commit ${curriculumCommitForUnit(review.unitNumber)}. That commit contains this unit's reviewed records. A later commit that changes only other units does not change this digest. This packet commit records that identity and does not perform review.

        ## Digests

        `unitContentReviewDigest` (manifest field `contentReviewDigest`) binds the instructional curriculum for Unit ${review.unitNumber}. It is canonical JSON, digest schema ${V2Validator.CONTENT_REVIEW_DIGEST_SCHEMA}, with scope `unit`. It includes this unit and the reachable instructional records, relationships, shared dependencies, sources, rights, assets, and advancement rule. It excludes review status, reviewer signature fields, the reviewed digest, mapping approval status, install state, and readiness. Recording those workflow values leaves this digest unchanged. A later change to substantive content reachable from this unit changes it and invalidates this unit's approval. A change that this unit cannot reach does not. Approval binds only to version $UNIT1_REVIEW_VERSION_NAME and this unit digest. Signing Unit ${review.unitNumber} does not approve any other unit.

        `mappingPackageDigest` binds the proposed edition-mapping facts in fixed order: unit number, mapping record id, edition title, author, publisher imprint, observed-edition notes, proposed lesson number, printed page start, printed page end, topic description, observation source, ISBN observation state, ISBN value or null, and the current mapping disposition. Reviewer identity, reviewer qualification, review date, reviewer notes, correction notes, and signature are outside this digest. Completing those workflow fields does not rewrite the mapping facts. Changing the lesson, page range, title, author, publisher, topic, observation source, ISBN state, or ISBN value changes this digest.

        `packContentReviewDigest` is the pack-wide instructional aggregate used for repository and release integrity. It is not the digest a unit reviewer signs, and it is not hashed into `reviewPackageDigest`.

        `reviewPackageDigest` identifies the complete pending review package. It binds the manifest metadata, ordered instructional records, relationship hashes, book-directed and unavailable lists, the pending instructional workflow fields, the curriculum source commit, the unit content-review digest, and `mappingPackageDigest`. A changed mapping fact changes this package digest because the mapping-package digest is an input. It does not approve the curriculum by itself.

        `repositorySourceDigest` binds repository and release inputs. It tracks the repository and release state after an approval is recorded. A later commit changes it. Release-gate validation and the state-transition rules still have to accept that repository state. It is not the digest the reviewer signs, and it is not a substitute for `mappingPackageDigest`.

        `curriculumSourceCommit` is the commit that contains this unit's governed curriculum. It is an ancestor of the packet commit. A packet that names its own commit, or a commit that does not contain this curriculum, is rejected.

        ## Qualifications

        The repository does not name, appoint, or attest a reviewer. Reviewer identity and qualification stay blank. IMPLEMENTED_PENDING_FINAL_AUDIT records implementation only. It is not RESEARCH_VERIFIED, FINAL_CURRICULUM_AUDIT_PASSED, INDEPENDENT_AUDIT_VERIFIED, or OWNER_ACCEPTED. Green CI, a counter, self-attestation, or a model name does not fill those stages.

        ## What must be checked

        Check every Cyrillic identity, phonetic statement, instructional explanation, answer key, feedback item, remediation statement, lesson placement, and mapping row. Compare the mapping worksheet with the Product Owner's legally owned edition. Do not copy protected text, exercises, answer keys, screenshots, or scans into the repository or the worksheet.

        The package marker scan detects only a fixed list of known prohibited mapping-input markers, such as the private mapping-input filename or a PDF extension inside the mapping worksheet. It is not comprehensive copyright detection. It cannot recognize every copy or close paraphrase of protected material. The final curriculum audit still has to make that comparison. It does not claim physical possession of the owned book.

        ## What approval means

        A later OWNER_ACCEPTED disposition applies only to version $UNIT1_REVIEW_VERSION_NAME, unit content-review digest ${review.contentReviewDigest}, and mapping-package digest ${review.mappingPackageDigest}, and only after RESEARCH_VERIFIED, IMPLEMENTED_PENDING_FINAL_AUDIT, FINAL_CURRICULUM_AUDIT_PASSED, and INDEPENDENT_AUDIT_VERIFIED are recorded for that same digest. Confirm review-package digest ${review.reviewPackageDigest} and curriculum source commit ${curriculumCommitForUnit(review.unitNumber)} before relying on this packet. Any later substantive instructional change reachable from Unit ${review.unitNumber} invalidates downstream audit states. Any later change to the proposed edition facts invalidates the mapping-package digest. Leave correction comment, reviewer identity, reviewer qualification, review date, and reviewed digest blank. The mapping disposition in this packet remains PENDING_CURRICULUM_REVIEWER. CI does not approve that mapping.

        Unresolved findings, corrections, or a missing owned-edition comparison prevent APPROVED, MAPPING_APPROVED, INSTALLABLE, and INSTALLED. This packet must not be used to mark Unit ${review.unitNumber} reviewed, installable, installed, or as an approved edition alignment. A packet for one unit cannot approve another unit.

        ## In-memory validation fixture

        This rendering supports current traversal, source/rights, digest and validator checks in memory. It does not authorize a per-unit approval workflow or regeneration of historical `review/unit-*` files. Amendment 2 limits governance bundles to the final audit, delta audits, independent verification, user test and owner acceptance stages. Historical packets are not current approval evidence.
    """.trimIndent() + "\n"
}

private fun unitReviewRecord(review: dev.russiancompanion.v2.curriculum.V2UnitReviewRecord): Unit1ReviewRecord {
    return record(
        id = review.id,
        type = "UNIT_REVIEW",
        objectiveIds = emptyList(),
        sessionIds = emptyList(),
        content = listOf(
            "status=${review.status}",
            "reviewer=${review.reviewer.orEmpty()}",
            "reviewerQualification=${review.reviewerQualification.orEmpty()}",
            "packVersion=${review.packVersion?.toString().orEmpty()}",
            "reviewedContentDigest=${review.reviewedContentDigest.orEmpty()}",
            "curriculumMappingId=${review.curriculumMappingId.orEmpty()}",
            "notes=${review.notes.orEmpty()}",
        ).joinToString("\n"),
        sourceId = "",
        rightsIds = emptyList(),
        classification = "",
        reviewStatus = review.status,
    )
}

private fun unitRecord(unit: V2Unit): Unit1ReviewRecord {
    return record(
        id = unit.id,
        type = "UNIT",
        objectiveIds = unit.objectives.map { it.id },
        sessionIds = unit.sessions.map { it.id },
        content = listOf(
            "number=${unit.number}",
            "title=${unit.title}",
            "topicSummary=${unit.topicSummary}",
            "installState=${unit.installState}",
            "readiness=${unit.readiness}",
            "mappingStatus=${unit.mappingStatus}",
            "mappingNote=${unit.mappingNote}",
            "penguinLessonField=${unit.penguinLesson}",
            "prerequisites=${unit.prerequisiteUnitNumbers.joinToString(",")}",
            "estimatedMinutes=${unit.estimatedMinutes?.toString().orEmpty()}",
        ).joinToString("\n"),
        sourceId = "",
        rightsIds = emptyList(),
        classification = "",
        reviewStatus = "NO_SEPARATE_REVIEW_FIELD",
    )
}

private fun objectiveRecord(objective: V2Objective): Unit1ReviewRecord {
    return record(
        id = objective.id,
        type = "OBJECTIVE",
        objectiveIds = listOf(objective.id),
        sessionIds = emptyList(),
        content = listOf(
            "title=${objective.title}",
            "kind=${objective.kind}",
            "unitNumber=${objective.unitNumber}",
            "instruction=${objective.instructionStepIds.joinToString(",")}",
            "examples=${objective.exampleIds.joinToString(",")}",
            "practice=${objective.practiceStepIds.joinToString(",")}",
            "checks=${objective.checkItemIds.joinToString(",")}",
            "remediation=${objective.remediationStepIds.joinToString(",")}",
        ).joinToString("\n"),
        sourceId = "",
        rightsIds = emptyList(),
        classification = "",
        reviewStatus = "NO_SEPARATE_REVIEW_FIELD",
    )
}

private fun sessionRecord(session: V2Session): Unit1ReviewRecord {
    return record(
        id = session.id,
        type = "SESSION",
        objectiveIds = session.objectiveIds,
        sessionIds = listOf(session.id),
        content = listOf(
            "title=${session.title}",
            "estimatedMinutes=${session.estimatedMinutes}",
            "objectives=${session.objectiveIds.joinToString(",")}",
            "steps=${session.steps.joinToString(",") { it.id }}",
        ).joinToString("\n"),
        sourceId = "",
        rightsIds = emptyList(),
        classification = "",
        reviewStatus = "NO_SEPARATE_REVIEW_FIELD",
    )
}

private fun stepRecord(pack: V2CurriculumPack, unit: V2Unit, step: V2Step, session: V2Session): Unit1ReviewRecord {
    return record(
        id = step.id,
        type = "STEP",
        objectiveIds = objectiveIdsFor(unit, step.id, session),
        sessionIds = listOf(session.id),
        content = listOf(
            "kind=${step.kind}",
            "title=${step.title}",
            "body=${step.body}",
            "dominantAction=${step.dominantAction}",
            "references=${step.referenceIds.joinToString(",")}",
            "items=${step.itemIds.joinToString(",")}",
            "examples=${step.exampleIds.joinToString(",")}",
            "unavailableReason=${step.unavailableReason.orEmpty()}",
            "bookDirection=${step.bookDirection.orEmpty()}",
            "companionDirection=${step.companionDirection.orEmpty()}",
            "remediationStepId=${step.remediationStepId.orEmpty()}",
        ).joinToString("\n"),
        sourceId = "",
        rightsIds = emptyList(),
        classification = "",
        reviewStatus = "NO_SEPARATE_REVIEW_FIELD",
    )
}

private fun exampleRecord(pack: V2CurriculumPack, unit: V2Unit, example: V2Example): Unit1ReviewRecord {
    return record(
        id = example.id,
        type = "EXAMPLE",
        objectiveIds = listOf(example.objectiveId),
        sessionIds = sessionIdsReferring(unit) { it.exampleIds.contains(example.id) },
        content = listOf(
            "kind=${example.kind}",
            "letterId=${example.letterId}",
            "display=${example.display}",
            "note=${example.note}",
            "objectiveId=${example.objectiveId}",
            "reviewStatus=${example.reviewStatus}",
        ).joinToString("\n"),
        sourceId = example.sourceId,
        rightsIds = rightsIds(pack, example.sourceId),
        classification = "",
        reviewStatus = example.reviewStatus,
    )
}

private fun itemRecord(pack: V2CurriculumPack, unit: V2Unit, item: V2CheckItem, type: String): Unit1ReviewRecord {
    return record(
        id = item.id,
        type = type,
        objectiveIds = listOf(item.objectiveId),
        sessionIds = sessionIdsReferring(unit) { it.itemIds.contains(item.id) },
        content = listOf(
            "kind=${item.kind}",
            "language=${item.language}",
            "prompt=${item.prompt}",
            "promptLetter=${item.promptLetter.orEmpty()}",
            "options=${item.options.joinToString(" | ")}",
            "answer=${item.answer}",
            "feedback=${item.feedback}",
            "objectiveId=${item.objectiveId}",
            "containsGeneratedRussian=${item.containsGeneratedRussian}",
            "reviewStatus=${item.reviewStatus}",
        ).let { lines ->
            val withRationales = if (item.distractorRationales.isEmpty()) {
                lines
            } else {
                lines + "distractorRationales=${item.distractorRationales.joinToString(" | ")}"
            }
            val assessment = item.assessment ?: return@let withRationales
            withRationales + listOf(
                "testedFeature=${assessment.testedFeature}",
                "evidenceMode=${assessment.evidenceMode}",
                "contrastSetId=${assessment.contrastSetId}",
                "cueLanguage=${assessment.cueLanguage}",
                "independent=${assessment.independent}",
                "answerSourceIds=${assessment.answerSourceIds.joinToString(" | ")}",
                "distractorSourceIds=${assessment.distractorSourceIds.joinToString(" | ")}",
                "distractorDifference=${assessment.distractorDifference.joinToString(" | ")}",
                "whyAnswerDemonstratesObjective=${assessment.whyAnswerDemonstratesObjective}",
                "contrastMembers=${assessment.contrastMembers.joinToString(" | ")}",
                "relationKind=${assessment.relationKind}",
                "relationParticipantIds=${assessment.relationParticipantIds.joinToString(" | ")}",
            ) + if (assessment.responseKind.isBlank()) {
                emptyList()
            } else {
                listOf("responseKind=${assessment.responseKind}")
            }
        }.joinToString("\n"),
        sourceId = item.sourceId,
        rightsIds = rightsIds(pack, item.sourceId),
        classification = "",
        reviewStatus = item.reviewStatus,
    )
}

private fun provenanceRecord(
    pack: V2CurriculumPack,
    unit: V2Unit,
    provenance: dev.russiancompanion.v2.curriculum.V2ProvenanceRecord,
): Unit1ReviewRecord {
    return record(
        id = provenance.itemId,
        type = "PROVENANCE",
        objectiveIds = listOf(provenance.objectiveId),
        sessionIds = unit.sessions.filter { provenance.objectiveId in it.objectiveIds }.map { it.id },
        content = listOf(
            "recordType=${provenance.recordType}",
            "sourceUrl=${provenance.sourceUrl}",
            "sourceRevision=${provenance.sourceRevision}",
            "sourceRecordId=${provenance.sourceRecordId}",
            "originalSourceText=${provenance.originalSourceText}",
            "shippedText=${provenance.shippedText}",
            "transformation=${provenance.transformation}",
            "licenseId=${provenance.licenseId}",
            "licenseUrl=${provenance.licenseUrl}",
            "attribution=${provenance.attribution}",
            "shareAlikeTreatment=${provenance.shareAlikeTreatment}",
            "sourceHash=${provenance.sourceHash}",
            "contentHash=${provenance.contentHash}",
            "audioAssetId=${provenance.audioAssetId.orEmpty()}",
            "reviewerIdentity=${provenance.reviewerIdentity}",
            "reviewerQualification=${provenance.reviewerQualification}",
            "reviewDate=${provenance.reviewDate}",
            "reviewedDigest=${provenance.reviewedDigest}",
        ).joinToString("\n"),
        sourceId = provenance.sourceId,
        rightsIds = rightsIds(pack, provenance.sourceId),
        classification = "",
        reviewStatus = provenance.reviewStatus,
    )
}

private fun authoredEnglishRecord(
    pack: V2CurriculumPack,
    authored: dev.russiancompanion.v2.curriculum.V2AuthoredEnglishRecord,
): Unit1ReviewRecord {
    return record(
        id = authored.id,
        type = "AUTHORED_ENGLISH",
        objectiveIds = emptyList(),
        sessionIds = emptyList(),
        content = listOf(
            "classification=${authored.classification}",
            "text=${authored.text}",
        ).joinToString("\n"),
        sourceId = "src-app-english-v2",
        rightsIds = rightsIds(pack, "src-app-english-v2"),
        classification = authored.classification,
        reviewStatus = "IMPLEMENTED_PENDING_FINAL_AUDIT",
    )
}

private fun referenceRecord(pack: V2CurriculumPack, unit: V2Unit, reference: V2ReferenceEntry): Unit1ReviewRecord {
    return record(
        id = reference.id,
        type = "REFERENCE",
        objectiveIds = emptyList(),
        sessionIds = sessionIdsReferring(unit) { it.referenceIds.contains(reference.id) },
        content = listOf(
            "title=${reference.title}",
            "summary=${reference.summary}",
            "detail=${reference.detail}",
            "classification=${reference.classification}",
            "introducedInUnit=${reference.introducedInUnit}",
            "searchTerms=${reference.searchTerms.joinToString(",")}",
            "reviewStatus=${reference.reviewStatus}",
        ).joinToString("\n"),
        sourceId = reference.sourceId,
        rightsIds = rightsIds(pack, reference.sourceId),
        classification = reference.classification,
        reviewStatus = reference.reviewStatus,
    )
}

private fun letterRecord(pack: V2CurriculumPack, unit: V2Unit, letter: V2Letter): Unit1ReviewRecord {
    val exampleIds = pack.examples.filter { it.letterId == letter.id }.map { it.id }.toSet()
    return record(
        id = letter.id,
        type = "LETTER",
        objectiveIds = pack.examples.filter { it.letterId == letter.id }.map { it.objectiveId }.distinct(),
        sessionIds = sessionIdsReferring(unit) { step -> step.exampleIds.any { it in exampleIds } },
        content = listOf(
            "uppercase=${letter.uppercase}",
            "lowercase=${letter.lowercase}",
            "group=${letter.group}",
            "englishNote=${letter.englishNote}",
            "latinLookalike=${letter.latinLookalike.orEmpty()}",
            "audioAssetId=${letter.audioAssetId.orEmpty()}",
            "exampleWordId=${letter.exampleWordId.orEmpty()}",
            "reviewStatus=${letter.reviewStatus}",
        ).joinToString("\n"),
        sourceId = letter.sourceId,
        rightsIds = rightsIds(pack, letter.sourceId),
        classification = "",
        reviewStatus = letter.reviewStatus,
    )
}

private fun objectiveIdsFor(unit: V2Unit, stepId: String, session: V2Session): List<String> {
    val fromObjectives = unit.objectives.filter { objective ->
        stepId in objective.instructionStepIds || stepId in objective.practiceStepIds || stepId in objective.remediationStepIds
    }.map { it.id }
    return (session.objectiveIds + fromObjectives).distinct()
}

private fun sessionIdsReferring(unit: V2Unit, predicate: (V2Step) -> Boolean): List<String> {
    return unit.sessions.filter { session -> session.steps.any(predicate) }.map { it.id }
}

private fun rightsIds(pack: V2CurriculumPack, sourceId: String): List<String> {
    return pack.rights.filter { it.sourceId == sourceId }.map { it.id }
}

private fun record(
    id: String,
    type: String,
    objectiveIds: List<String>,
    sessionIds: List<String>,
    content: String,
    sourceId: String,
    rightsIds: List<String>,
    classification: String,
    reviewStatus: String,
): Unit1ReviewRecord {
    val hash = sha256(
        canonObj(
            "type" to canonStr(type),
            "id" to canonStr(id),
            "objectiveIds" to canonArr(objectiveIds.map(::canonStr)),
            "sessionIds" to canonArr(sessionIds.map(::canonStr)),
            "content" to canonStr(content),
            "sourceId" to canonStr(sourceId),
            "rightsIds" to canonArr(rightsIds.map(::canonStr)),
            "classification" to canonStr(classification),
            "reviewStatus" to canonStr(reviewStatus),
        ),
    )
    return Unit1ReviewRecord(id, type, objectiveIds, sessionIds, content, sourceId, rightsIds, classification, reviewStatus, hash)
}

internal fun governedMappingFacts(unitNumber: Int): MappingPackageFacts {
    val observation = STRUCTURAL_MAPPING_OBSERVATIONS.firstOrNull { it.unitNumber == unitNumber } ?: return MappingPackageFacts(
        unitNumber = unitNumber,
        mappingRecordId = null,
        editionTitle = null,
        author = null,
        publisherImprint = null,
        observedEditionNotes = null,
        proposedLessonNumber = null,
        printedPageStart = null,
        printedPageEnd = null,
        topicDescription = null,
        observationSource = null,
        isbnObservation = null,
        isbn = null,
        mappingDisposition = null,
    )
    val pages = observation.printedPages.split("-")
    return MappingPackageFacts(
        unitNumber = unitNumber,
        mappingRecordId = "map-pending-unit-$unitNumber",
        editionTitle = OBSERVED_EDITION_TITLE,
        author = OBSERVED_EDITION_AUTHOR,
        publisherImprint = OBSERVED_PUBLISHER_IMPRINT,
        observedEditionNotes = observation.observedEditionNotes,
        proposedLessonNumber = observation.lessonLabel.removePrefix("Lesson ").toInt(),
        printedPageStart = pages[0].toInt(),
        printedPageEnd = pages[1].toInt(),
        topicDescription = observation.topic,
        observationSource = observation.observationSource,
        isbnObservation = "UNRESOLVED",
        isbn = null,
        mappingDisposition = "PENDING_CURRICULUM_REVIEWER",
    )
}

internal fun mappingPackageDigest(facts: MappingPackageFacts): String {
    return sha256(
        canonObj(
            "unitNumber" to canonNum(facts.unitNumber),
            "mappingRecordId" to canonStrOrNull(facts.mappingRecordId),
            "editionTitle" to canonStrOrNull(facts.editionTitle),
            "author" to canonStrOrNull(facts.author),
            "publisherImprint" to canonStrOrNull(facts.publisherImprint),
            "observedEditionNotes" to canonStrOrNull(facts.observedEditionNotes),
            "proposedLessonNumber" to canonNumOrNull(facts.proposedLessonNumber),
            "printedPageStart" to canonNumOrNull(facts.printedPageStart),
            "printedPageEnd" to canonNumOrNull(facts.printedPageEnd),
            "topicDescription" to canonStrOrNull(facts.topicDescription),
            "observationSource" to canonStrOrNull(facts.observationSource),
            "isbnObservation" to canonStrOrNull(facts.isbnObservation),
            "isbn" to canonStrOrNull(facts.isbn),
            "mappingDisposition" to canonStrOrNull(facts.mappingDisposition),
        ),
    )
}

internal fun mappingFactsFromRow(unitNumber: Int, row: List<String>): MappingPackageFacts {
    fun value(column: String): String = row[MAPPING_HEADER.indexOf(column)]
    val pages = value("corresponding_pages").split("-")
    return MappingPackageFacts(
        unitNumber = unitNumber,
        mappingRecordId = value("mapping_record_id").ifBlank { null },
        editionTitle = value("edition_identification").ifBlank { null },
        author = value("author").ifBlank { null },
        publisherImprint = value("publisher_edition").ifBlank { null },
        observedEditionNotes = value("observed_edition_notes").ifBlank { null },
        proposedLessonNumber = value("corresponding_lesson").removePrefix("Lesson ").toIntOrNull(),
        printedPageStart = pages.getOrNull(0)?.toIntOrNull(),
        printedPageEnd = pages.getOrNull(1)?.toIntOrNull(),
        topicDescription = value("corresponding_topic").ifBlank { null },
        observationSource = value("observation_source").ifBlank { null },
        isbnObservation = value("isbn_observation").ifBlank { null },
        isbn = value("isbn").ifBlank { null },
        mappingDisposition = value("alignment_disposition").ifBlank { null },
    )
}

private fun reviewPackageDigest(
    unitNumber: Int,
    installState: String,
    readiness: String,
    mappingStatus: String,
    linguisticReviewStatus: String,
    contentReviewDigest: String,
    mappingPackageDigest: String,
    records: List<Unit1ReviewRecord>,
    edges: List<Unit1ReviewEdge>,
    bookDirectedIds: List<String>,
    unavailableIds: List<String>,
    unresolved: List<String>,
    sourceCommit: String,
): String {
    return sha256(
        canonObj(
            "digestSchema" to "2",
            "schemaVersion" to UNIT1_REVIEW_SCHEMA_VERSION.toString(),
            "packageId" to canonStr(reviewPackageId(unitNumber)),
            "applicationId" to canonStr(UNIT1_REVIEW_APPLICATION_ID),
            "versionName" to canonStr(UNIT1_REVIEW_VERSION_NAME),
            "versionCode" to UNIT1_REVIEW_VERSION_CODE.toString(),
            "curriculumSourceCommit" to canonStr(sourceCommit),
            "contentReviewDigest" to canonStr(contentReviewDigest),
            "mappingPackageDigest" to canonStr(mappingPackageDigest),
            "unitReviewStatus" to canonStr(linguisticReviewStatus),
            "unit" to canonObj(
                "id" to canonStr("unit-$unitNumber"),
                "installState" to canonStr(installState),
                "readiness" to canonStr(readiness),
                "mappingStatus" to canonStr(mappingStatus),
            ),
            "records" to canonArr(records.map { record ->
                canonObj(
                    "id" to canonStr(record.id),
                    "type" to canonStr(record.type),
                    "objectiveIds" to canonArr(record.objectiveIds.map(::canonStr)),
                    "sessionIds" to canonArr(record.sessionIds.map(::canonStr)),
                    "contentHash" to canonStr(record.contentHash),
                    "sourceId" to canonStr(record.sourceId),
                    "rightsIds" to canonArr(record.rightsIds.map(::canonStr)),
                    "classification" to canonStr(record.classification),
                    "reviewStatus" to canonStr(record.reviewStatus),
                )
            }),
            "edges" to canonArr(edges.map { edge ->
                canonObj(
                    "from" to canonStr(edge.fromId),
                    "to" to canonStr(edge.toId),
                    "kind" to canonStr(edge.kind),
                )
            }),
            "bookDirectedIds" to canonArr(bookDirectedIds.map(::canonStr)),
            "unavailableIds" to canonArr(unavailableIds.map(::canonStr)),
            "unresolved" to canonArr(unresolved.map(::canonStr)),
        ),
    )
}

private fun canonObj(vararg fields: Pair<String, String>): String {
    return fields.joinToString(prefix = "{", postfix = "}") { (key, value) -> "${canonStr(key)}:$value" }
}

private fun canonArr(values: List<String>): String = values.joinToString(prefix = "[", postfix = "]")

private fun canonNum(value: Int): String = value.toString()

private fun canonNumOrNull(value: Int?): String = value?.toString() ?: "null"

private fun canonStrOrNull(value: String?): String = if (value == null) "null" else canonStr(value)

private fun canonStr(value: String): String = jsonString(value)

internal fun reviewRepositoryRoot(): File =
    listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }

internal const val UNIT9_AGREEMENT_TRANSFER_CURRICULUM_COMMIT = "3fcf287f2118e51f39d4c339f9a06bc526fbe57b"

internal fun curriculumSourceCommitErrors(recorded: String, repositoryRoot: File, unitNumber: Int): List<String> {
    val errors = mutableListOf<String>()
    if (!Regex("[0-9a-f]{40}").matches(recorded)) {
        errors += "Curriculum source commit is not a full commit id"
        return errors
    }
    val head = gitOutput(repositoryRoot, "rev-parse", "HEAD")?.trim()
    if (head.isNullOrBlank()) {
        errors += "Curriculum source commit cannot be resolved"
        return errors
    }
    if (recorded == head) {
        errors += "Curriculum source commit is the packet commit itself"
    }
    if (gitExit(repositoryRoot, "merge-base", "--is-ancestor", recorded, "HEAD") != 0) {
        errors += "Curriculum source commit is not an ancestor of HEAD"
    }
    val committed = gitOutput(repositoryRoot, "show", "$recorded:app/src/main/assets/content/v2-curriculum.json")
    if (committed == null) {
        errors += "Curriculum source commit does not contain the packaged curriculum"
        return errors
    }
    val current = File(repositoryRoot, "app/src/main/assets/content/v2-curriculum.json")
    val currentText = if (current.isFile) current.readText() else ""
    try {
        val recordedPack = dev.russiancompanion.v2.curriculum.V2PackLoader.parse(committed)
        val headPack = dev.russiancompanion.v2.curriculum.V2PackLoader.parse(currentText)
        if (V2Validator.unitContentReviewDigest(recordedPack, unitNumber) != V2Validator.unitContentReviewDigest(headPack, unitNumber)) {
            errors += "Unit $unitNumber content-review digest at the curriculum source commit does not match this revision"
        }
    } catch (_: RuntimeException) {
        errors += "Curriculum source commit does not contain a readable curriculum"
    }
    return errors
}

private fun gitOutput(root: File, vararg args: String): String? {
    val process = ProcessBuilder(listOf("git") + args)
        .directory(root)
        .redirectError(File(if (System.getProperty("os.name").startsWith("Windows", ignoreCase = true)) "NUL" else "/dev/null"))
        .start()
    val text = process.inputStream.bufferedReader().readText()
    return if (process.waitFor() == 0) text else null
}

private fun gitExit(root: File, vararg args: String): Int {
    val process = ProcessBuilder(listOf("git") + args)
        .directory(root)
        .redirectOutput(File(if (System.getProperty("os.name").startsWith("Windows", ignoreCase = true)) "NUL" else "/dev/null"))
        .redirectError(File(if (System.getProperty("os.name").startsWith("Windows", ignoreCase = true)) "NUL" else "/dev/null"))
        .start()
    return process.waitFor()
}

internal fun repositorySourceDigest(): String {
    val root = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }
    return currentReleaseBinding(root)?.sourceDigest ?: error("Release source digest is unavailable")
}

private fun sha256(text: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { byte -> "%02x".format(byte) }
}

private fun jsonString(value: String): String {
    return buildString {
        append('"')
        value.forEach { char ->
            when (char) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (char.code < 0x20) append("\\u%04x".format(char.code)) else append(char)
            }
        }
        append('"')
    }
}

private fun jsonArray(values: List<String>): String {
    return values.joinToString(prefix = "[", postfix = "]") { jsonString(it) }
}

private fun escapeTsv(value: String): String {
    return value.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "\\r")
}

private fun unescapeTsv(value: String): String {
    val out = StringBuilder()
    var index = 0
    while (index < value.length) {
        val char = value[index]
        if (char == '\\' && index + 1 < value.length) {
            when (value[index + 1]) {
                '\\' -> out.append('\\')
                't' -> out.append('\t')
                'n' -> out.append('\n')
                'r' -> out.append('\r')
                else -> out.append(value[index + 1])
            }
            index += 2
        } else {
            out.append(char)
            index += 1
        }
    }
    return out.toString()
}

internal fun parseTsv(text: String): List<List<String>> {
    return text.lineSequence()
        .filter { it.isNotBlank() && !it.startsWith("#") }
        .map { line -> line.split('\t').map(::unescapeTsv) }
        .toList()
}

private fun jsonStringField(json: String, name: String): String? {
    val match = Regex("\"${Regex.escape(name)}\": \"((?:\\\\.|[^\"\\\\])*)\"").find(json) ?: return null
    return unescapeJson(match.groupValues[1])
}

private fun unescapeJson(value: String): String {
    val out = StringBuilder()
    var index = 0
    while (index < value.length) {
        val char = value[index]
        if (char == '\\' && index + 1 < value.length) {
            when (val next = value[index + 1]) {
                '\\', '"' -> out.append(next)
                'n' -> out.append('\n')
                'r' -> out.append('\r')
                't' -> out.append('\t')
                else -> out.append(next)
            }
            index += 2
        } else {
            out.append(char)
            index += 1
        }
    }
    return out.toString()
}
