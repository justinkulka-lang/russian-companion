package dev.russiancompanion.v2

import dev.russiancompanion.testing.pythonProcess

import dev.russiancompanion.release.ReleaseDecision
import dev.russiancompanion.release.assessRepositoryRelease
import dev.russiancompanion.v2.curriculum.V2CurriculumPack
import dev.russiancompanion.v2.curriculum.V2LearnerView
import dev.russiancompanion.v2.curriculum.V2PackLoader
import dev.russiancompanion.v2.curriculum.V2ProvenanceRecord
import dev.russiancompanion.v2.curriculum.V2SourceCapability
import dev.russiancompanion.v2.curriculum.V2StartingPoint
import dev.russiancompanion.v2.curriculum.V2Validator
import dev.russiancompanion.v2.curriculum.advancementDecision
import dev.russiancompanion.v2.curriculum.unit
import dev.russiancompanion.v2.review.governedMappingFacts
import dev.russiancompanion.v2.review.mappingPackageDigest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.security.MessageDigest

class Units2630SourceIntakeTest {
    private val preservedContentDigests = mapOf(
        // T15e: the Unit 3 gender prompts no longer narrate the dictionary (was e6159274...).
        // T16-n1 (D28c): the Unit 3 mapping note and attribution notice changed (was b1986b78...).
        // T17g expectation change, old -> new: 81f65bc5 -> c5166e9b (Unit 3 binder task own-table wording (column lint)).
        // T14-A1 (D82a): c5166e9b -> cbb66b25 after required dictation.
        // T14-A1 (D82a): cbb66b25 -> 839bfe2f after refreshing dictation feedback.
        // AF-1b (D78a, FS15): 839bfe2f -> 83a04c17 for corrected content and shared attribution.
        // AF-2 / D56f: 83a04c17 -> 94164f1e for the corrected Unit 3 content.
        // RA-FIX C (D87b): 94164f1e -> 2ad635b9 because unit content binds the explicit-stress rule.
        // T21-FIX (D90): 2ad635b94c059bfac381d8fa80797a9fa9970b0f13c6aede298424fc6437abda -> 5b138bad79c485845fe7f73255af2f4c6f17a9391256a93d5608cc786ea9369c
        // T21-FIX (D90): 5b138bad79c485845fe7f73255af2f4c6f17a9391256a93d5608cc786ea9369c -> 917dbff90602cc787f0f341639676c5057f3d65e7ee079ca73fc0ef578c94f34 after retiring superseded Unit 3 wording.
        3 to "917dbff90602cc787f0f341639676c5057f3d65e7ee079ca73fc0ef578c94f34",
        // T15g A4: prov-d7b-u16-029 re-cited to adjectives-4292379.txt:67 (was 17e7a641...).
        // T17a: Unit 16 content (was 7db670f5...).
        // T17f (WC005): u16-st-teach-inst-sg-6 and u16-st-rem-inst-sg teach the instrumental forms of husband and morning
        // (was d08a9c1a...).
        // T17f-n1 expectation change, old -> new: e0a99c97 -> 4cc55e2d (Unit 16 stray-cue prompts, D53f).
        // T-VAL-1b-2 (D80): 4cc55e2d -> c6184e1e after the frozen bindings.
        // T14-A1 (D82a): c6184e1e -> f41a7c0c after required dictation.
        // T14-A1 (D82a): f41a7c0c -> c1715357 after refreshing dictation feedback.
        // AF-1b (D78a, FS15): c1715357 -> fb9b239d for corrected content and shared attribution.
        // RA-FIX C (D87b): fb9b239d -> 44a5d609 because unit content binds the explicit-stress rule.
        // T21-FIX (D90): 44a5d609 -> 3d578fe4 after the T21-FIX-B Unit 16-30 fixes.
        // T21-FIX (D90): 3d578fe4 -> a296f3c4 after the T21-FIX-B Group 2 Unit 16-20 fixes.
        // DELTA-FIX (D103) expectation change, Unit 16 content digest old -> new: a296f3c4 -> 6e024bf6.
        16 to "6e024bf6507df93ea092bddab9de763ca8ad65188578f9e5bb1b60b2f324e380",
        // T16-n1 (D28c): attribution notices and Units 1-12 mapping notes changed (unit 17 was 6b680bda...).
        // T17f: Unit 17 content (WC001 rationales, WC004 glosses, CC028 age checks; was 9370d8b8...).
        // T17f-n1 expectation change, old -> new: ec7542b3 -> 197ee50a (Unit 17 date check D53d and age teaching and remediation D53f).
        // T-VAL-1b-2 (D80): 197ee50a -> 2360ec49 after the frozen bindings.
        // T14-A1 (D82a): 2360ec49 -> a4d47a9e after required dictation.
        // T14-A1 (D82a): a4d47a9e -> 9f3120b9 after refreshing dictation feedback.
        // AF-1b (D78a, FS15): 9f3120b9 -> 78d721f2 for corrected content and shared attribution.
        // AF-1b / D70: 78d721f2 -> ddcd814c for complete teaching and evidence.
        // AF-1b / FS18: ddcd814c -> 33aeab02 with retained fact markers.
        // AF-1b CI fix 5 (FS18): 33aeab02 -> 5806dd83 after restoring verbatim clock readings.
        // RA-FIX C (D87b): 5806dd83 -> 6af94962 because unit content binds the explicit-stress rule.
        // T21-FIX (D90): 6af94962 -> da95c976 after the T21-FIX-B Unit 16-30 fixes.
        // T21-FIX (D90): da95c976 -> b97de7f1 after the T21-FIX-B Group 2 Unit 16-20 fixes.
        // T21-FIX (D90) expectation change, Unit 17 content digest old -> new: b97de7f1 -> b401fe06 (T21-FIX-B Steps A-B, T21-31).
        // T21-FIX (D90) expectation change, Unit 17 content digest old -> new: b401fe06 -> e691a66e (Steps A-B fix pass,
        // quarter-hour remediation example order).
        // DELTA-FIX (D103) expectation change, Unit 17 content digest old -> new: e691a66e -> 24352df2.
        17 to "24352df2998e0da3d4749e44b66f4d8d667a370ffd1e68d43fb89d7ef1e29a58",
        // T17a: the shared ref-u1620-attribution notice (was a82a7ebf...). T17c: Unit 18 content (was 04147a35...).
        // AF-1b (D78a, FS15): 114c6675 -> 7c01891c for corrected content and shared attribution.
        // RA-FIX C (D87b): 7c01891c -> a7659290 because unit content binds the explicit-stress rule.
        // T21-FIX (D90): a7659290 -> 02ab798a after the T21-FIX-B Unit 16-30 fixes.
        // T-AUDIO-2 phase 2 (D110a) expectation change: 02ab798a -> 6769dafc after the Unit 18 dictation.
        18 to "6769dafcc1e13eecfdd3174c6d3162dca1e2a28f6fb83f48ad353c566d30b23a",
        // T16-n1 (D28c): attribution notices and Units 1-12 mapping notes changed (unit 19 was fddd2ad0...).
        // T17a: the shared ref-u1620-attribution notice (was 0006fdf5...). T17d: Unit 19 content (was 26e89ab2...).
        // T-VAL-1b-2 (D80): cd6db68a -> 9c77d059 after the frozen bindings.
        // AF-1b (D78a, FS15): 9c77d059 -> 8c7f7f0a for corrected content and shared attribution.
        // RA-FIX A (D56f): 8c7f7f0a -> e8631146 after removing answer disclosure.
        // RA-FIX C (D87b): e8631146 -> 4c77cb28 because unit content binds the explicit-stress rule.
        // T21-FIX (D90): 4c77cb28 -> 319bb20c after the T21-FIX-B Unit 16-30 fixes.
        // T21-FIX (D90): 319bb20c -> 7b55f671 after the T21-FIX-B Group 2 Unit 16-20 fixes.
        19 to "7b55f6716a3f9f3b61a322ea11fdc8a7d97e9448239733effd83d1967accc93f",
        // T17a: the shared ref-u1620-attribution notice (was 380eb131...).
        // T17g expectation change, old -> new: 68d42e6e -> e0876766 (Unit 20 column phrasings, D51b).
        // T17f-n1 expectation change, old -> new: e0876766 -> b61e9d0d (T17f-n1: u20-i-motion-3 names the shown sentence, D53f).
        // T-VAL-1b-2 (D80): b61e9d0d -> 181d9f69 after the frozen bindings.
        // AF-1b (D78a, FS15): 181d9f69 -> e820bdc2 for corrected content and shared attribution.
        // RA-FIX C (D87b): e820bdc2 -> e685eb52 because unit content binds the explicit-stress rule.
        // T21-FIX (D90): e685eb52 -> 9356b3be after the T21-FIX-B Unit 16-30 fixes.
        // T21-FIX (D90): 9356b3be -> 71f643e3 after the T21-FIX-B Group 2 Unit 16-20 fixes.
        20 to "71f643e3fedd0b97c99cc4e03718304f5ff4bc0ec8e17e5304aaf50180ac2795", // T17e: Unit 20 content (was cd1ef77d...)
        // T16-n1 (D28c): attribution notices and Units 1-12 mapping notes changed (unit 21 was 566c3430...).
        // T18a-2 expectation change, old -> new: eba4de8e -> 2b4139bd (Unit 21 content, D54b-g).
        // T18c-2 (D57d, D60): 2b4139bd -> b0ab60e8 after the Units 21–25 source notice update.
        // T18d (D62): b0ab60e8 -> a9720cd7 after updating the shared Units 21–25 attribution.
        // T-VAL-1b-2 (D80): a9720cd7 -> 11202726 after the frozen bindings.
        // AF-1b (D78a, FS15): 11202726 -> 2a2b5e02 for corrected content and shared attribution.
        // RA-FIX C (D87b): 2a2b5e02 -> a50f57cc because unit content binds the explicit-stress rule.
        // T21-FIX (D90): a50f57cc -> 635a4b79 after the T21-FIX-B Unit 16-30 fixes.
        // T21-FIX (D90) expectation change, Unit 21 content digest old -> new: 635a4b79 -> 1274d8ea (T21-FIX-B Group 3,
        // Units 21-30 text fixes).
        // DELTA-FIX (D103) expectation change, Unit 21 content digest old -> new: 1274d8ea -> add3cee3.
        // T-AUDIO-2 phase 2 (D110a) expectation change: add3cee3 -> 6341e3b4 after the Unit 21 dictation.
        21 to "6341e3b4c446a3d081757b823571e0ab0dca7a489abec36a6a6dc18275aafd98", // T16c-n2: attribution notice / binder text (was bc4a91db...)
        // T16-n1 (D28c): attribution notices and Units 1-12 mapping notes changed (unit 22 was 3af10509...).
        // T17g expectation change, old -> new: 542de66c -> 78528098 (Unit 22 collective column wording (column lint)).
        // T18a-2 expectation change (owner decision D54g), old -> new: 78528098 -> dddf9c27 (the shared ref-u2125-attribution notice).
        // T18b expectation change, old -> new: dddf9c27 -> 83be9453 (Unit 22 content, D56).
        // T18c-2 (D57d, D60): 83be9453 -> 49fe3d96 after the Units 21–25 source notice update.
        // T18d (D62): 49fe3d96 -> de3b56c7 after updating the shared Units 21–25 attribution.
        // T-VAL-1b-2 (D80): de3b56c7 -> 2644a5ae after the frozen bindings.
        // AF-1b (D78a, FS15): 2644a5ae -> 164e93ab for corrected content and shared attribution.
        // RA-FIX C (D87b): 164e93ab -> 5c9ee2e6 because unit content binds the explicit-stress rule.
        // T21-FIX (D90) expectation change, Unit 22 content digest old -> new: 5c9ee2e6 -> 924e3d49 (T21-FIX-B Group 3,
        // Units 21-30 text fixes).
        // T21-FIX (D90, D100) expectation change, Unit 22 content digest old -> new: 924e3d49 -> f6979f2b (the half-forms option sentence stays (D100d)).
        22 to "f6979f2b20e79933b0797a85d1349ab173b9b64e25abf9e8ef26a7e6ad46ecb2", // T16c-n2: attribution notice / binder text (was b51726d4...)
        // T16-n1 (D28c): attribution notices and Units 1-12 mapping notes changed (unit 23 was 817b1d8f...).
        // T18a-2 expectation change (owner decision D54g), old -> new: 2069bea3 -> 43526f2d (the shared ref-u2125-attribution notice).
        // T18c-1 (D57a, D58b): 43526f2d -> ee8c4aa3 for the Unit 23 retirement.
        // T18c-2 (D57d, D60): ee8c4aa3 -> a3e912f8 after the Units 21–25 source notice update.
        // T18d (D62): a3e912f8 -> c31fc7c5 after updating the shared Units 21–25 attribution.
        // T18cd-fix (D63 correction): c31fc7c5 -> bda97620 after correcting the mapping note.
        // AF-1b (D78a, FS15): bda97620 -> 29894e74 for corrected content and shared attribution.
        // AF-1b / D70: 29894e74 -> 3924e5bc for complete teaching and evidence.
        // AF-1b / FS18: 3924e5bc -> 690988df with retained fact markers.
        // RA-FIX C (D87b): 690988df -> 08ad0078 because unit content binds the explicit-stress rule.
        // T21-FIX (D90): 08ad0078 -> 39d0cd1a after the T21-FIX-B Unit 16-30 fixes.
        // T21-FIX (D90) expectation change, Unit 23 content digest old -> new: 39d0cd1a -> 876944de (T21-FIX-B Group 3,
        // Units 21-30 text fixes).
        23 to "876944de34e47728e096ce2213e9c2c001c018b01cf0f8a3586139826ee4af10", // T16c-n2: attribution notice / binder text (was 1a29b09b...)
        // S1: Unit 24 gains frozen records for the dative and instrumental of nekogo (was 500af59a...).
        // T16-n1 (D28c): attribution notices and Units 1-12 mapping notes changed (unit 24 was e35b8db2...).
        // T18a-2 expectation change (owner decision D54g), old -> new: d9563eac -> a1917516 (the shared ref-u2125-attribution notice).
        // T18c-2 (D57d, D60): a1917516 -> 9aedca81 after the Units 21–25 source notice update.
        // T18d (D62): 9aedca81 -> b8f90fdd after updating the shared Units 21–25 attribution.
        // T18d (D62): b8f90fdd -> c2a3a2f8 after the Unit 24 phrase-audit fix.
        // T18cd-fix (D63 correction): c2a3a2f8 -> b8d94d2c after correcting the mapping note.
        // T18de (D67, D71): b8d94d2c -> cd7cb3ba for the verified content update.
        // T14-A1 (D82a): cd7cb3ba -> e3c4af44 after required dictation.
        // T14-A1 (D82a): e3c4af44 -> 37422def after refreshing dictation feedback.
        // AF-1b (D78a, FS15): 37422def -> 112a5947 for corrected content and shared attribution.
        // AF-2 / D56f: 112a5947 -> d2262053 for the corrected Unit 24 content.
        // RA-FIX C (D87b): d2262053 -> e084f8f5 because unit content binds the explicit-stress rule.
        // T21-FIX (D90): e084f8f5 -> 80d6fb63 after the T21-FIX-B Unit 16-30 fixes.
        // T21-FIX (D90) expectation change, Unit 24 content digest old -> new: 80d6fb63 -> c95aa940 (T21-FIX-B Group 3,
        // Units 21-30 text fixes).
        // T21-FIX (D90, D100) expectation change, Unit 24 content digest old -> new: c95aa940 -> da9a7e31 (u24-i-placement-2 restored as shipped (D100a)).
        24 to "da9a7e31807177bad913f0765e4ca91238ad02e2d3b0384dc10ac756f6654abf", // T16c-n2: attribution notice / binder text (was 1379741c...)
        // T15g A4: prov-d7b-u25-038 re-cited to russian-grammar-1369617627.txt:1169 (was 4bc90e89...).
        // T16-n1 (D28c): attribution notices and Units 1-12 mapping notes changed (unit 25 was a3d5745c...).
        // T18a-2 expectation change (owner decision D54g), old -> new: 719848de -> e8acc32b (the shared ref-u2125-attribution notice).
        // T18c-2 (D57d, D60): e8acc32b -> 06a7498b after the Units 21–25 source notice update.
        // T18d (D62): 06a7498b -> c06c6112 after updating the shared Units 21–25 attribution.
        // T18e (D64): c06c6112 -> 1e8eeed3 after the Unit 25 update.
        // T18e (D64): 1e8eeed3 -> 5ab08492 after the verification fix.
        // T18de (D67, D71): 5ab08492 -> 72586cf0 for the verified content update.
        // T18de (D72): 72586cf0 -> 4d126cd9 for the updated Unit 25 record identity.
        // AF-1b (D78a, FS15): 4d126cd9 -> 59610c69 for corrected content and shared attribution.
        // AF-2 / D56f: 59610c69 -> 723cd86f for the corrected Unit 25 content.
        // RA-FIX C (D87b): 723cd86f -> 83187d0a because unit content binds the explicit-stress rule.
        // T21-FIX (D90) expectation change, Unit 25 content digest old -> new: 83187d0a -> 80fd9729 (T21-FIX-B Group 3,
        // Units 21-30 text fixes).
        // T-AUDIO-2 phase 2 (D110a) expectation change: 80fd9729 -> 39798465 after the Unit 25 dictation.
        25 to "397984655a772cd43551062b8d255fca4af282140e9e81f25720a6a9834d14c1", // T16c-n2: attribution notice / binder text (was c8a946d6...)
        // T19a (D75a): Unit 26 was unpinned here. Bind the frozen postal-content revision.
        // T19a standard: 98467ebe -> eeca1f15 after the check session, typed checks and explanations.
        // T-VAL-1b-3 (D80): eeca1f15 -> ea4e0c6a after the frozen bindings.
        // T14-A1 (D82a): ea4e0c6a -> 987b5392 after required dictation.
        // T14-A1 (D82a): 987b5392 -> 82b2432c after refreshing dictation feedback.
        // AF-1b (D78a, FS15): 82b2432c -> da9b40e3 for corrected content and shared attribution.
        // AF-1b / D70: da9b40e3 -> 67870764 for complete teaching and evidence.
        // AF-1b / FS01: 67870764 -> e24ee25b for the restored typed-retrieval cues.
        // RA-FIX B (D56f): e24ee25b -> 0b678fd1 after the learner-facing correction.
        // RA-FIX C (D87b): 0b678fd1 -> 02f6ecb9 because unit content binds the explicit-stress rule.
        // T21-FIX (D90): 02f6ecb9 -> e089dfb1 after the T21-FIX-B Unit 16-30 fixes.
        // T21-FIX (D90) expectation change, Unit 26 content digest old -> new: e089dfb1 -> fdca3a6c (T21-FIX-B Group 3,
        // Units 21-30 text fixes).
        26 to "fdca3a6c43dfaff7a39365998102d787ee1882b436d22549c73c926f439e59cb",
        // T19b (D78a): Unit 27 instructional content after claim removal and CA rewrite.
        // T19b selection-boundary fix: 529c9669 -> b6640a02 after cue/option provenance retype.
        // T19c integration: b6640a02 / 2ab81f62 -> 2ab81f62.
        // T19f: 2ab81f62 -> 6351dc65 after C17 learner-voice rewrite, D78a coverage, and mappingNote restore.
        // T19f-2: 6351dc65 -> 9d5c8b92 after the exact source and wording corrections.
        // T-VAL-1b-3 (D80): 9d5c8b92 -> b2c2e0f8 after the frozen bindings.
        // AF-1b (D78a, FS15): b2c2e0f8 -> 04dddb02 for corrected content and shared attribution.
        // AF-2 / D56f: 04dddb02 -> d3b75298 for the corrected Unit 27 content.
        // RA-FIX B (D56f): d3b75298 -> 96030946 after the learner-facing correction.
        // RA-FIX C (D87b): 96030946 -> 0aa3f9ad because unit content binds the explicit-stress rule.
        // RA-FIX verification (D56f, D78a): 0aa3f9ad -> 4050b47f after retiring the superseded title records.
        // T21-FIX (D90): 4050b47f -> 1cf03e4d after the T21-FIX-B Unit 16-30 fixes.
        // T21-FIX (D90) expectation change, Unit 27 content digest old -> new: 1cf03e4d -> 72cf0a8a (T21-FIX-B Group 3,
        // Units 21-30 text fixes).
        // T21-FIX (D90, D100) expectation change, Unit 27 content digest old -> new: 72cf0a8a -> 0805f684 (the two option sentences are reworded, not deleted (D100d)).
        // DELTA-FIX (D103) expectation change, Unit 27 content digest old -> new: 0805f684 -> 1b7e9c13.
        27 to "1b7e9c13f952de27194f06c6d838243c6257c336b6da1988aafe0b1ad282febe",
        // T19c integration: d5eddf1d / unpinned -> d5eddf1d.
        // AF-1b (D78a, FS15): d5eddf1d -> 364358a0 for corrected content and shared attribution.
        // RA-FIX C (D87b): 364358a0 -> 2f151215 because unit content binds the explicit-stress rule.
        // T21-FIX (D90) expectation change, Unit 28 content digest old -> new: 2f151215 -> 5b87d744 (T21-FIX-B Group 3,
        // Units 21-30 text fixes).
        // DELTA-FIX (D103) expectation change, Unit 28 content digest old -> new: 5b87d744 -> 818ffed6.
        28 to "818ffed61027543dfe8f6f570adb35d4e32a617857e42c4b77f7da656f4a7b1e",
        // AF-1b (FS06): bind Unit 29 event-order choices as content, preserving its structural mapping.
        // AF-2 / D56f: 6e6525b8 -> d1ec6312 for the corrected Unit 29 content.
        // RA-FIX A (D56f): d1ec6312 -> ff0196ed after removing answer disclosure.
        // RA-FIX C (D87b): ff0196ed -> 37dfaaed because unit content binds the explicit-stress rule.
        // T21-FIX (D90) expectation change, Unit 29 content digest old -> new: 37dfaaed -> 8eb94bd2 (T21-FIX-B Group 3,
        // Units 21-30 text fixes).
        // DELTA-FIX (D103) expectation change, Unit 29 content digest old -> new: 8eb94bd2 -> 49c1f2c6.
        29 to "49c1f2c6d796ae66fa61be21f1e4c2185a122147e0868b459243e88dbf1519d7",
        // T19c integration: unpinned -> 9c8b7ce8.
        // T19f: 9c8b7ce8 -> 6c4f4d56 after Block 6 voice close-out scrub and mappingNote restore.
        // T19f-2: 6c4f4d56 -> c8f0d398 after the exact source and wording corrections.
        // T-VAL-1b-3 (D80): c8f0d398 -> 911be269 after the frozen bindings.
        // T14-A1 (D82a): 911be269 -> b7c40915 after required dictation.
        // T14-A1 (D82a): b7c40915 -> edad7ef2 after refreshing dictation feedback.
        // AF-1b (D78a, FS15): edad7ef2 -> b3e47552 for corrected content and shared attribution.
        // AF-2 / D56f: b3e47552 -> fa3c73d4 for the corrected Unit 30 content.
        // AF-2 / FS27: fa3c73d4 -> 477fe0e5 for the learner-facing direction.
        // RA-FIX A (D56f): 477fe0e5 -> 132adf78 after removing answer disclosure.
        // RA-FIX C (D87b): 132adf78 -> 8b41f948 because unit content binds the explicit-stress rule.
        // T21-FIX (D90): 8b41f948 -> f663ed2d after the T21-FIX-B Unit 16-30 fixes.
        // T21-FIX (D90) expectation change, Unit 30 content digest old -> new: f663ed2d -> 393310d5 (T21-FIX-B Group 3,
        // Units 21-30 text fixes).
        // DELTA-FIX (D103) expectation change, Unit 30 content digest old -> new: 393310d5 -> 326065dd.
        30 to "326065dddca7019fd3d969b2d4099ac66c4c2b882807bd5a85bdb2bcd1e1d10b",
    )

    private val preservedMappingDigests = mapOf(
        26 to "c15db22cc82dcfa6c49d6d0e50beea0f90b16dfc4db90777623e99d540790489",
        27 to "3924f3a8ac211579b4db3e387cb48632d27e9b41925e227b63b004bf652a3bc0",
        28 to "0fb9199bfef05acc54935be340710bd53e19fcd6066349300e09c29fb4b035e8",
        29 to "a7ebe370698a0dffe4f0311ccfbfff6f217171ffab7dda232447d4b62e2b4071",
        30 to "97f4c8beeb1d0e6827b94bedc1e379381c763c2c3522013890b75802630440a2",
    )

    @Test
    fun retainedSourceBytesMatchTheFrozenIdentityTwice() {
        val root = repo()
        val freeze = Json.parseToJsonElement(File(root, "catalog/sources/units-26-30/FREEZE.json").readText()).jsonObject
        val license = freeze.getValue("license").jsonObject
        assertEquals("2026-09-24", freeze.getValue("retrieved").jsonPrimitive.content)
        assertEquals("CC BY-SA 4.0", license.getValue("licenseId").jsonPrimitive.content)
        assertEquals("https://creativecommons.org/licenses/by-sa/4.0/", license.getValue("licenseUrl").jsonPrimitive.content)
        assertEquals("4622060", license.getValue("wikibooksLicenseOldid").jsonPrimitive.content)
        val copyrights = File(root, "catalog/sources/units-3-5/wikibooks/copyrights-4622060.txt").readBytes()
        assertEquals(license.getValue("wikibooksLicenseTextSha256").jsonPrimitive.content, sha256(copyrights))
        assertEquals(sha256(copyrights), sha256(copyrights.copyOf()))
        assertTrue(String(copyrights, Charsets.UTF_8).contains("Creative Commons Attribution-ShareAlike 4.0"))
        val routes = license.getValue("routes").jsonObject
        val wikipedia = routes.getValue("wikipedia").jsonObject
        val wikibooks = routes.getValue("wikibooks").jsonObject
        assertNotEquals(wikipedia.getValue("file").jsonPrimitive.content, wikibooks.getValue("file").jsonPrimitive.content)
        assertEquals("1369466282", wikipedia.getValue("oldid").jsonPrimitive.content)
        assertTrue(wikipedia.getValue("url").jsonPrimitive.content.contains("oldid=1369466282"))
        assertEquals("2026-09-24", wikipedia.getValue("retrieved").jsonPrimitive.content)
        val wikipediaBytes = File(root, "catalog/sources/units-26-30/${wikipedia.getValue("file").jsonPrimitive.content}").readBytes()
        val wikipediaHash = sha256(wikipediaBytes)
        assertEquals(wikipediaHash, sha256(wikipediaBytes.copyOf()))
        assertEquals(wikipedia.getValue("sha256").jsonPrimitive.content, wikipediaHash)
        assertTrue(String(wikipediaBytes, Charsets.UTF_8).contains(wikipedia.getValue("requiredStatement").jsonPrimitive.content))
        assertTrue(File(root, "app/src/main/assets/licenses/cc-by-sa-4.0.txt").isFile)
        assertTrue(File(root, "app/src/main/assets/licenses/units-26-30-curriculum-notice.txt").readText().contains("Wikipedia:Copyrights oldid 1369466282"))
        assertTrue(File(root, "app/src/main/assets/licenses/units-26-30-curriculum-notice.txt").readText().contains("Wikibooks:Copyrights oldid 4622060"))
        assertTrue(File(root, "app/src/main/assets/licenses/units-26-30-curriculum-notice.txt").readText().contains("oldid 154562152"))
        val expected = mapOf(
            "grammar" to "1369617627",
            "alphabet" to "1371795481",
            "address" to "3353858",
            "morfologiya" to "148939075",
            "neopredelennoe" to "149963314",
            "prichastie" to "153078996",
            "ostavlyaemyj" to "74231596",
            "obsuzhdaemyj" to "74233962",
            "napisannyj" to "74228228",
            "prochitannyj" to "74232159",
            "guidelines" to "92541199",
            "vechera" to "5336197",
        )
        freeze.getValue("pages").jsonArray.forEach { element ->
            val page = element.jsonObject
            val key = page.getValue("key").jsonPrimitive.content
            assertEquals(expected.getValue(key), page.getValue("oldid").jsonPrimitive.content)
            assertTrue(page.getValue("url").jsonPrimitive.content.contains("oldid=${page.getValue("oldid").jsonPrimitive.content}"))
            val bytes = File(root, "catalog/sources/units-26-30/${page.getValue("file").jsonPrimitive.content}").readBytes()
            val first = sha256(bytes)
            val second = sha256(bytes.copyOf())
            assertEquals(first, second)
            assertEquals(page.getValue("sha256").jsonPrimitive.content, first)
            assertEquals(page.getValue("size").jsonPrimitive.content.toInt(), bytes.size)
            val revision = Json.parseToJsonElement(
                File(root, "catalog/sources/units-26-30/${page.getValue("revisionFile").jsonPrimitive.content}").readText(),
            ).jsonObject
            assertEquals(page.getValue("oldid").jsonPrimitive.content, revision.getValue("revid").jsonPrimitive.content)
            assertEquals(page.getValue("mediawikiSha1").jsonPrimitive.content, revision.getValue("sha1").jsonPrimitive.content)
            assertEquals(page.getValue("timestamp").jsonPrimitive.content, revision.getValue("timestamp").jsonPrimitive.content)
            assertEquals(page.getValue("parentid").jsonPrimitive.content, revision.getValue("parentid").jsonPrimitive.content)
            val truncated = sha256(bytes.dropLast(1).toByteArray())
            assertNotEquals(page.getValue("sha256").jsonPrimitive.content, truncated)
        }
        assertFalse(File(root, "catalog/sources/units-26-30/missing-source-bytes.txt").exists())
    }

    @Test
    fun admittedCapabilitiesBindSpanUnitObjectiveAndClaim() {
        val pack = pack()
        val expected = mapOf(
            "cap-obj-u26-word-order" to Triple(26, "obj-u26-word-order", "word-order"),
            "cap-obj-u26-indefinite" to Triple(26, "obj-u26-indefinite", "indefinite-pronoun"),
            "cap-obj-u26-letter-writing" to Triple(26, "obj-u26-letter-writing", "letter-writing"),
            "cap-obj-u26-correspondence" to Triple(26, "obj-u26-correspondence", "correspondence-work"),
            "cap-obj-u26-postal-address" to Triple(26, "obj-u26-postal-address", "postal-address"),
            "cap-obj-u27-passive" to Triple(27, "obj-u27-passive", "passive-participle"),
            "cap-obj-u27-stress" to Triple(27, "obj-u27-stress", "participle-stress"),
            "cap-obj-u27-comprehension" to Triple(27, "obj-u27-comprehension", "participle-comprehension"),
            "cap-obj-u28-imperfective-adverb" to Triple(28, "obj-u28-imperfective-adverb", "imperfective-verbal-adverb"),
            "cap-obj-u28-perfective-adverb" to Triple(28, "obj-u28-perfective-adverb", "perfective-verbal-adverb"),
            "cap-obj-u28-readings" to Triple(28, "obj-u28-readings", "verbal-adverb-reading"),
            "cap-obj-u29-active" to Triple(29, "obj-u29-active", "active-participle"),
            "cap-obj-u29-punctuation" to Triple(29, "obj-u29-punctuation", "participle-punctuation"),
            "cap-obj-u29-register" to Triple(29, "obj-u29-register", "bookish-register"),
            "cap-obj-u29-reading" to Triple(29, "obj-u29-reading", "bookish-reading"),
            "cap-obj-u29-short-adjective" to Triple(29, "obj-u29-short-adjective", "short-form-adjective"),
            "cap-obj-u30-letter-names" to Triple(30, "obj-u30-letter-names", "letter-name-review"),
            "cap-obj-u30-abbreviation" to Triple(30, "obj-u30-abbreviation", "abbreviation"),
            "cap-obj-u30-particle" to Triple(30, "obj-u30-particle", "particle"),
            "cap-obj-u30-capstone" to Triple(30, "obj-u30-capstone", "capstone-reading"),
            "cap-obj-u30-dictionary" to Triple(30, "obj-u30-dictionary", "dictionary-use"),
        )
        val admitted = pack.sourceCapabilities.filter { it.unitNumber in 26..30 }
        assertEquals(expected.keys, admitted.map { it.id }.toSet())
        admitted.forEach { capability ->
            val binding = expected.getValue(capability.id)
            assertEquals(binding.first, capability.unitNumber)
            assertEquals(binding.second, capability.objectiveId)
            assertEquals(binding.third, capability.supportedClaim)
            assertTrue(capability.sourceUrlBound(pack))
            val hosts = pack.provenanceRecords.filter {
                it.sourceId == capability.sourceId &&
                    it.sourceRevision == capability.sourceRevision &&
                    it.sourceRecordId == capability.sourceRecordId &&
                    it.originalSourceText == capability.exactSpan
            }
            assertTrue(capability.id, hosts.isNotEmpty())
            // T19b (D77b): the stress span is also cited on the reference objective; prefer the live claim host.
            val host = hosts.firstOrNull { it.objectiveId == capability.objectiveId } ?: hosts.first()
            assertEquals(sha256(host.originalSourceText), capability.sourceHash)
            assertEquals(sha256(host.originalSourceText), host.sourceHash)
            assertEquals(capability.unitNumber, host.unitNumber)
            assertEquals(capability.objectiveId, host.objectiveId)
            if (host.sourceId == "src-ruwikisource-vechera-5336197") {
                assertEquals("Public domain", host.licenseId)
                assertTrue(host.attribution.contains("Чернышевский"))
                assertTrue(host.attribution.contains("5723825"))
                assertFalse(host.shareAlikeTreatment.contains("CC BY-SA"))
                assertTrue(host.shareAlikeTreatment.contains("public domain"))
                assertTrue(host.sourceUrl.contains("oldid=${host.sourceRevision}"))
            } else if (host.sourceId.startsWith("src-readyrussian-")) {
                assertEquals("CC BY-SA 4.0", host.licenseId)
                assertEquals("https://creativecommons.org/licenses/by-sa/4.0/", host.licenseUrl)
                assertTrue(host.attribution.contains("ReadyRussian.org"))
                assertTrue(host.attribution.contains(host.sourceRevision))
                assertFalse(host.attribution.contains("Wikipedia:Copyrights"))
                assertFalse(host.attribution.contains("Wiktionary:Copyrights"))
                assertTrue(host.sourceUrl.contains("readyrussian.org"))
                assertNull(host.audioAssetId)
            } else if (host.sourceId == "src-content-audit-research") {
                assertContentAuditResearch(host)
            } else if (host.sourceId == "src-original-research-synthesis") {
                assertEquals("Original app text", host.licenseId)
                assertEquals("urn:russian-companion:license:original-app-text", host.licenseUrl)
                assertTrue(host.attribution.contains("original research synthesis"))
                assertTrue(host.attribution.contains(host.sourceRevision))
                assertTrue(host.attribution.contains("No Penguin prose"))
                assertTrue(host.shareAlikeTreatment.contains("not a CC BY-SA quotation"))
                assertEquals("urn:russian-companion:original-research-synthesis:${host.sourceRevision}", host.sourceUrl)
            } else {
                assertEquals("CC BY-SA 4.0", host.licenseId)
                assertEquals("https://creativecommons.org/licenses/by-sa/4.0/", host.licenseUrl)
                assertTrue(host.attribution.contains("CC BY-SA 4.0"))
                assertTrue(host.shareAlikeTreatment.contains("CC BY-SA 4.0"))
                assertTrue(host.shareAlikeTreatment.contains("Application code"))
                assertTrue(host.sourceUrl.contains("oldid="))
            }
            assertEquals("IMPLEMENTED_PENDING_FINAL_AUDIT", host.reviewStatus)
            assertTrue(host.reviewerIdentity.isBlank())
            assertNull(host.audioAssetId)
        }
        val notice = pack.references.single { it.id == "ref-u2630-attribution" }
        assertEquals("LICENSE_OR_ATTRIBUTION", notice.classification)
        assertTrue(notice.detail.contains("CC BY-SA 4.0"))
        assertTrue(notice.detail.contains("Application code"))
        assertTrue(notice.detail.contains("user recordings"))
        // AF-1b / FS15: verified lesson recordings are packaged; linked pronunciation media are separate.
        assertTrue(notice.detail.contains("Some lessons include verified recordings."))
        assertTrue(notice.detail.contains("Linked media, Phonos, and pronunciation files are not included."))
    }

    @Test
    fun partialStrandsDoNotClearBroadClaimsAndOptionalMaterialDoesNotGate() {
        val pack = pack()
        assertTrue(V2Validator.validate(pack).errors.joinToString("\n"), V2Validator.validate(pack).ok)
        val unit27 = pack.unit(27)!!
        val present = unit27.objectives.single { it.id == "obj-u27-present-passive" }
        assertFalse(present.gating)
        assertTrue(unit27.objectives.none { it.id.contains("active") })
        val hosts = learnerText(pack, 27)
        listOf("чита́ющая", "чита́вшая", "живу́щие", "active present participle", "active past participle").forEach { banned ->
            assertFalse(hosts, banned in hosts)
        }
        val decision = advancementDecision(pack, unit27, learner(27))
        assertFalse(decision.remaining.any { it.contains(present.title) })
        assertTrue(pack.unit(29)!!.objectives.any { it.id == "obj-u29-active" })
        val orient = pack.unit(30)!!.sessions.flatMap { it.steps }.first { it.id == "u30-st-orient" }.body
        assertTrue(orient.contains("Unit 1"))
        assertFalse(orient.contains("for the first time"))
        assertFalse(pack.unit(30)!!.topicSummary.contains("for the first time"))
        listOf(26, 27, 28, 29, 30).forEach { number ->
            val unit = pack.unit(number)!!
            assertEquals("DEVELOPMENT", unit.installState)
            assertEquals("CONTENT_COMPLETE_REVIEW_PENDING", unit.readiness)
            assertEquals("PENDING_CURRICULUM_REVIEWER", unit.mappingStatus)
            assertNotEquals("INSTALLABLE", unit.installState)
            assertNotEquals("INSTALLED", unit.installState)
            assertTrue(unit.sessions.any { session -> session.steps.any { !it.unavailableReason.isNullOrBlank() || !it.bookDirection.isNullOrBlank() } })
            assertEquals(preservedMappingDigests.getValue(number), mappingPackageDigest(governedMappingFacts(number)))
        }
        val blocked = advancementDecision(pack, pack.unit(26)!!, learner(26, book = true))
        assertFalse(blocked.allowed)
        assertFalse(blocked.remaining.any { it.contains("not content-complete") || it.contains("source capabilit") })
        assertFalse(blocked.remaining.any { it == "This unit is not prepared" })
        assertTrue(blocked.remaining.any { it.contains("instruction") || it.contains("Demonstrate") })
    }

    @Test
    fun presentPassiveGlossFollowsOnlyTheExplicitParenthetical() {
        val pack = pack()
        val objective = "obj-u27-present-passive"
        assertTrue(pack.examples.none { it.objectiveId == objective && it.display.endsWith("\u0435\u043c\u044b\u0439") && it.note == "we leave" })
        assertTrue(pack.items.none { it.objectiveId == objective && (it.promptLetter ?: "").endsWith("\u0435\u043c\u044b\u0439") && it.answer == "we leave" })
        val paired = pack.items.single { it.objectiveId == objective && it.answer == "we leave" }
        assertEquals("\u043e\u0441\u0442\u0430\u0432\u043b\u044f\u0301\u0435\u043c", paired.promptLetter)
        assertEquals("EXPLICIT_PARENTHETICAL_GLOSS", paired.assessment!!.relationKind)
        assertEquals("EXPLICIT_PARENTHETICAL_GLOSS", paired.assessment!!.evidenceMode)
        assertFalse(paired.feedback.contains("written beside the shown form"))
        val cueId = paired.assessment!!.relationParticipantIds.first()
        val participle = "\u043e\u0441\u0442\u0430\u0432\u043b\u044f\u0301\u0435\u043c\u044b\u0439"
        val stolenCue = pack.provenanceRecords.single { it.itemId == cueId }.copy(
            shippedText = participle,
            contentHash = sha256(participle),
        )
        val stolen = pack.copy(
            provenanceRecords = replace(pack, stolenCue),
            items = pack.items.map { if (it.id == paired.id) it.copy(promptLetter = stolenCue.shippedText) else it },
        )
        val stolenErrors = V2Validator.validate(stolen).errors
        assertTrue(stolenErrors.joinToString("\n"), stolenErrors.any { paired.id in it })

        val answerId = paired.assessment!!.answerSourceIds.single()
        val changedAnswer = pack.provenanceRecords.single { it.itemId == answerId }.copy(
            shippedText = "to leave",
            contentHash = sha256("to leave"),
        )
        val changedParticipant = pack.copy(
            provenanceRecords = replace(pack, changedAnswer),
            items = pack.items.map { item ->
                if (item.id != paired.id) item else item.copy(answer = "to leave", options = item.options.map { if (it == "we leave") "to leave" else it })
            },
        )
        val participantErrors = V2Validator.validate(changedParticipant).errors
        assertTrue(participantErrors.joinToString("\n"), participantErrors.any { paired.id in it })

        val moved = pack.copy(
            provenanceRecords = pack.provenanceRecords.map { record ->
                if (!record.originalSourceText.contains("(\u0077e leave)")) record else {
                    val text = record.originalSourceText
                        .replace("\u043e\u0441\u0442\u0430\u0432\u043b\u044f\u0301'''\u0435\u043c''' (we leave)", "\u043e\u0441\u0442\u0430\u0432\u043b\u044f\u0301'''\u0435\u043c'''")
                        .replace("\u043e\u0441\u0442\u0430\u0432\u043b\u044f\u0301'''\u0435\u043c'''\u044b\u0439", "\u043e\u0441\u0442\u0430\u0432\u043b\u044f\u0301'''\u0435\u043c'''\u044b\u0439 (we leave)")
                    record.copy(originalSourceText = text, sourceHash = sha256(text))
                }
            },
        )
        val movedErrors = V2Validator.validate(moved).errors
        assertTrue(movedErrors.joinToString("\n"), movedErrors.any { paired.id in it })

        val cooccurrence = pack.copy(
            provenanceRecords = pack.provenanceRecords.map { record ->
                if ("(we leave)" !in record.originalSourceText) record else {
                    val text = record.originalSourceText.replace("(we leave)", "we leave")
                    record.copy(originalSourceText = text, sourceHash = sha256(text))
                }
            },
        )
        val cooccurrenceErrors = V2Validator.validate(cooccurrence).errors
        assertTrue(cooccurrenceErrors.joinToString("\n"), cooccurrenceErrors.any { paired.id in it })
        assertFalse(cooccurrenceErrors.isEmpty())
    }

    @Test
    fun wikipediaLicenseRouteIsNotTheWikibooksSnapshot() {
        val root = repo()
        val script = """
            import json
            from pathlib import Path
            from units_26_30_intake import license_admission_errors
            root = Path('.').resolve().parent
            freeze_path = root / 'catalog/sources/units-26-30/FREEZE.json'
            source_root = freeze_path.parent
            freeze = json.loads(freeze_path.read_text())
            assert license_admission_errors(freeze, source_root) == []
            wikibooks_only = json.loads(json.dumps(freeze))
            for page in wikibooks_only['pages']:
                if page['sourceId'].startswith('src-wikipedia-'):
                    page['licenseRoute'] = 'wikibooks'
            wikibooks_errors = license_admission_errors(wikibooks_only, source_root)
            assert any('only Wikibooks license evidence' in error for error in wikibooks_errors), wikibooks_errors
            changed_hash = json.loads(json.dumps(freeze))
            changed_hash['license']['routes']['wikipedia']['sha256'] = '0' * 64
            hash_errors = license_admission_errors(changed_hash, source_root)
            assert any('Wikipedia license evidence hash does not match' in error for error in hash_errors), hash_errors
            missing_statement = license_admission_errors(freeze, source_root, {'wikipedia': b'no license statement here'})
            assert any('does not state CC BY-SA 4.0' in error for error in missing_statement), missing_statement
            print('ok')
        """.trimIndent()
        val process = pythonProcess("-c", script)
            .directory(File(root, "catalog"))
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().readText()
        assertEquals(output, 0, process.waitFor())
        val pack = pack()
        val wikipedia = pack.provenanceRecords.filter { it.unitNumber in 26..30 && it.sourceId.startsWith("src-wikipedia-") }
        assertTrue(wikipedia.isNotEmpty())
        wikipedia.forEach { record ->
            assertTrue(record.attribution.contains("Wikipedia:Copyrights oldid 1369466282"))
            assertFalse(record.attribution.contains("Wikibooks:Copyrights"))
        }
        val onlyWikibooks = pack.copy(
            provenanceRecords = pack.provenanceRecords.map { record ->
                if (!record.sourceId.startsWith("src-wikipedia-")) record else record.copy(
                    attribution = "Wikibooks contributors, CC BY-SA 4.0, via Wikibooks:Copyrights oldid 4622060.",
                )
            },
        )
        val errors = V2Validator.validate(onlyWikibooks).errors
        assertTrue(errors.joinToString("\n"), errors.any { it.contains("Wikipedia license route is missing") })
    }

    @Test
    fun duplicateSpanMarkersFailClosed() {
        val root = repo()
        val script = """
            import units_26_30_lessons as lessons
            def rejected(text, start, end):
                try:
                    lessons._span_in(text, start, end, 'sample')
                except SystemExit as error:
                    return 'ambiguous' in str(error)
                return False
            assert rejected('alpha beta alpha end', 'alpha', 'end')
            assert rejected('start end middle end', 'start', 'end')
            assert lessons._span_in('start unique body end', 'start', 'end', 'sample') == 'start unique body end'
            admitted = lessons._span('grammar', 'Basic word order, both in conversation and written language', 'Word order can express logical stress, and degree of definiteness.')
            assert admitted.startswith('Basic word order')
            print('ok')
        """.trimIndent()
        val process = pythonProcess("-c", script)
            .directory(File(root, "catalog"))
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().readText()
        assertEquals(output, 0, process.waitFor())
    }

    @Test
    fun forgedMutableWrongAndExcludedSourcesStayClosed() {
        val live = pack()
        // Preserve the original frozen-source mutation coverage after the live claim moves to pending contextual synthesis.
        val historical = live.provenanceRecords.first { it.sourceHash == "30e7e08a32bd5ca619593ff841bc22fff849a3ce2fc516d1f0cf67ea0c8e5bb6" }
        val host = live.sourceCapabilities.single { it.id == "cap-obj-u26-word-order" }.copy(
            sourceId=historical.sourceId,sourceRevision=historical.sourceRevision,sourceRecordId=historical.sourceRecordId,
            sourceHash=historical.sourceHash,exactSpan=historical.originalSourceText,
        )
        val pack = live.copy(sourceCapabilities=live.sourceCapabilities.map { if(it.id==host.id)host else it })
        val provenance = pack.provenanceRecords.first {
            it.sourceRecordId == host.sourceRecordId && it.originalSourceText == host.exactSpan
        }
        val changedRecords = pack.provenanceRecords.map { record ->
            if (record.sourceRecordId == host.sourceRecordId && record.originalSourceText == host.exactSpan) {
                record.copy(originalSourceText = record.originalSourceText + " changed")
            } else {
                record
            }
        }
        val changedErrors = V2Validator.validate(pack.copy(provenanceRecords = changedRecords)).errors
        assertTrue(changedErrors.joinToString("\n"), changedErrors.any { it.contains("source hash does not match the frozen record") })

        val missing = pack.copy(
            provenanceRecords = pack.provenanceRecords.filter { record ->
                !(record.sourceId == host.sourceId &&
                    record.sourceRevision == host.sourceRevision &&
                    record.sourceRecordId == host.sourceRecordId &&
                    record.sourceHash == host.sourceHash)
            },
        )
        val missingErrors = V2Validator.validate(missing).errors
        assertTrue(missingErrors.joinToString("\n"), missingErrors.any { it.contains(host.id) })

        val forged = host.copy(sourceRevision = "9999999")
        assertTrue(errorsFor(pack, forged).any { it.contains("revision does not match the frozen record") })

        val other = pack.provenanceRecords.first { it.unitNumber == 30 && it.originalSourceText != host.exactSpan }
        val copied = host.copy(id = "cap-copied-span", exactSpan = other.originalSourceText)
        assertTrue(errorsFor(pack, copied).joinToString("\n"), errorsFor(pack, copied).any { it.contains("span is not in the frozen record") })

        val wrongRecord = host.copy(sourceRecordId = "grammar:not-the-admitted-record")
        assertTrue(errorsFor(pack, wrongRecord).any { it.contains("revision does not match the frozen record") || it.contains("not an admitted frozen source") })

        val wrongUnit = host.copy(id = "cap-wrong-unit", unitNumber = 27, objectiveId = "obj-u27-passive", supportedClaim = "passive-participle")
        assertTrue(errorsFor(pack, wrongUnit).any { it.contains("wrong unit or objective") })

        val wrongObjective = host.copy(id = "cap-wrong-objective", objectiveId = "obj-u26-indefinite", supportedClaim = "indefinite-pronoun")
        assertTrue(errorsFor(pack, wrongObjective).any { it.contains("wrong unit") || it.contains("not an admitted frozen source") || it.contains("revision does not match") })

        val wrongClaim = host.copy(id = "cap-wrong-claim", supportedClaim = "letter-writing")
        assertTrue(errorsFor(pack, wrongClaim).any { it.contains("wrong unit or objective") })

        val keyword = capability(sample(pack, 26, "current", "src-wiktionary-excluded", "indefinite pronoun word order postal address"), "cap-keyword", 26, "obj-u26-indefinite", "indefinite-pronoun")
        val keywordErrors = errorsFor(pack.copy(provenanceRecords = pack.provenanceRecords + keywordProvenance(pack)), keyword)
        assertTrue(keywordErrors.joinToString("\n"), keywordErrors.any { it.contains("excluded source") || it.contains("not an admitted frozen source") })

        val mutable = host.copy(
            id = "cap-mutable",
            sourceRevision = "current",
            sourceId = "src-wikipedia-russian-grammar-current",
        )
        val mutableProvenance = provenance.copy(
            itemId = "prov-mutable",
            sourceId = mutable.sourceId,
            sourceRevision = "current",
            sourceUrl = "https://en.wikipedia.org/wiki/Russian_grammar",
        )
        val mutableErrors = V2Validator.validate(
            pack.copy(
                provenanceRecords = pack.provenanceRecords + mutableProvenance,
                sourceCapabilities = pack.sourceCapabilities + mutable,
            ),
        ).errors
        assertTrue(mutableErrors.joinToString("\n"), mutableErrors.any { it.contains("mutable webpage") || it.contains("excluded source") || it.contains("not an admitted frozen source") })

        val unrelated = sample(pack, 26, "4220315", "src-wikibooks-russian-cc-by-sa", "An unrelated CC BY-SA sentence does not state the indefinite series.")
        val unrelatedErrors = V2Validator.validate(claimReady(pack.copy(provenanceRecords = pack.provenanceRecords + unrelated), 26)).errors
        assertFalse(unrelatedErrors.joinToString("\n"), unrelatedErrors.any { it.contains("postal-address") })
        assertFalse(V2Validator.unresolvedRequiredSourceCapabilities(pack, 26).any { it.claim == "indefinite-pronoun" })

        val pages = host.copy(id = "cap-pages", exactSpan = "320-331", supportedClaim = "indefinite-pronoun", objectiveId = "obj-u26-indefinite")
        val pageErrors = errorsFor(pack, pages)
        assertTrue(pageErrors.joinToString("\n"), pageErrors.any { it.contains("structural page range") || it.contains("not an admitted frozen source") || it.contains("span is not in the frozen record") })
    }

    @Test
    fun generatedRussianPenguinAudioAndReleaseStayClosed() {
        val pack = pack()
        val root = repo()
        assertEquals(0, pack.admissions.generatedRussianWords)
        assertEquals(0, pack.admissions.penguinProseAssets)
        assertEquals(0, pack.admissions.catalogAudioBoundToUnits)
        assertEquals(0, pack.audioAssets.size)
        assertTrue(pack.provenanceRecords.none { it.unitNumber in 26..30 && it.audioAssetId != null })
        val audio = pack.provenanceRecords.first { it.unitNumber == 26 }.copy(audioAssetId = "audio-unrelated")
        val audioErrors = V2Validator.validate(pack.copy(provenanceRecords = replace(pack, audio))).errors
        assertTrue(audioErrors.any { it.contains("audio") })
        val generated = pack.items.first { it.objectiveId.startsWith("obj-u26-") }.copy(containsGeneratedRussian = true)
        val generatedErrors = V2Validator.validate(pack.copy(items = pack.items.map { if (it.id == generated.id) generated else it })).errors
        assertTrue(generatedErrors.joinToString("\n"), generatedErrors.any { it.contains("generated") || it.contains(generated.id) })
        val curriculum = File(root, "app/src/main/assets/content/v2-curriculum.json").readText()
        assertFalse(curriculum.contains("The New Penguin Russian Course"))
        // A verified primary-reference URL in research metadata is not a bundled PDF.
        val cornellReference = "https://russian.cornell.edu/russian.web/courses/121/Leed_Less_9-12.pdf"
        val upuReference = "https://www.upu.int/UPU/media/upu/PostalEntitiesFiles/addressingUnit/rusEn.pdf"
        assertFalse(curriculum.replace(cornellReference, "").replace(upuReference, "").contains(".pdf"))
        // T19a (D75a): the UPU bibliography moved from live synthesis into the postal fixture.
        assertTrue(pack.provenanceRecords.none { it.originalSourceText.contains(upuReference) })
        val historicalBibliography = Unit26PostalFixture.plant(pack).provenanceRecords.filter {
            it.originalSourceText.contains(upuReference)
        }
        assertTrue(historicalBibliography.isNotEmpty())
        assertTrue(historicalBibliography.all {
            it.itemId.startsWith("prov-ca-u26-postal-") && it.unitNumber == 26 &&
                it.objectiveId == "obj-u26-postal-address" && it.sourceId == "src-content-audit-research"
        })
        assertTrue(pack.provenanceRecords.filter { it.originalSourceText.contains(cornellReference) }.all {
            ((it.itemId.startsWith("prov-ca-u6-worked-") && it.unitNumber == 6 && it.objectiveId == "obj-u6-possessive") ||
                (it.itemId.startsWith("prov-ca-u7-worked-") && it.unitNumber == 7 && it.objectiveId == "obj-u7-spelling")) &&
                it.sourceId == "src-content-audit-research"
        })
        assertTrue(pack.provenanceRecords.none { it.shippedText.contains(".pdf") })
        assertTrue(pack.units.flatMap { it.sessions }.flatMap { it.steps }.none { step ->
            listOf(step.title, step.body, step.bookDirection.orEmpty(), step.companionDirection.orEmpty())
                .any { it.contains(".pdf") }
        })
        assertTrue(pack.items.none { item ->
            (listOf(item.prompt, item.promptLetter.orEmpty(), item.feedback, item.answer) +
                item.options + item.distractorRationales).any { it.contains(".pdf") }
        })
        assertTrue(pack.examples.none { it.display.contains(".pdf") || it.note.contains(".pdf") })
        assertFalse(File(root, "app/src/main/assets").walkTopDown().any {
            it.isFile && it.extension.equals("pdf", ignoreCase = true)
        })
        assertFalse(curriculum.contains("not vital"))
        assertFalse(curriculum.contains("predictible"))
        assertFalse(File(root, "app/src/main/AndroidManifest.xml").readText().contains("android.permission.INTERNET"))
        val proposal = File(root, "docs/governance/UNITS_26_30_AUTHORITY_VARIANCE_PROPOSAL.md").readText()
        assertTrue(proposal.contains("Status: PROPOSED_NOT_ACTIVATED"))
        assertFalse(proposal.contains("Status: ACTIVATED"))
        val resolution = File(root, "docs/governance/UNITS_26_30_AUTHORITY_VARIANCE_PROPOSED_RESOLUTION.md").readText()
        assertTrue(resolution.contains("PROPOSED_NOT_ACTIVATED"))
        assertTrue(resolution.contains("ACTIVATE_WITH_CORRECTIONS"))
        assertFalse(resolution.contains("Status: ACTIVATED"))
        assertEquals(
            "2736372535c82dc5a2c5ac42ab42fad0756169095f799da758c36c88f9b2af4c",
            sha256(File(root, "docs/governance/MASTER_AUTHORITY_v2.0.md").readBytes()),
        )
        val assessment = assessRepositoryRelease(root)
        assertEquals(ReleaseDecision.NOT_APPROVED, assessment.decision)
        assertTrue(assessment.blockers.joinToString("\n") { it.message }, assessment.blockers.any {
            it.message.contains("AT-031") || it.message.contains("not approved") || it.name.contains("FROZEN")
        })
        preservedContentDigests.forEach { (number, digest) ->
            assertEquals("unit $number", digest, V2Validator.unitContentReviewDigest(pack, number))
        }
        val unit23 = V2Validator.unitContentReviewDigest(pack, 23)
        val shifted = pack.copy(
            units = pack.units.map { unit -> if (unit.number == 26) unit.copy(topicSummary = unit.topicSummary + " extra") else unit },
        )
        assertEquals(unit23, V2Validator.unitContentReviewDigest(shifted, 23))
        assertNotEquals(V2Validator.unitContentReviewDigest(pack, 26), V2Validator.unitContentReviewDigest(shifted, 26))
        (1..25).forEach { number ->
            assertEquals(V2Validator.unitContentReviewDigest(pack, number), V2Validator.unitContentReviewDigest(shifted, number))
        }
    }

    @Test
    fun neighboringSpansKeywordsAndInactiveVariancesStayClosed() {
        val pack = pack()
        assertTrue(V2Validator.validate(pack).errors.joinToString("\n"), V2Validator.validate(pack).ok)
        val resolvedLate = setOf(
            "postal-address",
            "bookish-register",
            "participle-stress",
            "participle-comprehension",
            "bookish-reading",
            "dictionary-use",
        )
        assertTrue(pack.sourceCapabilities.any { it.supportedClaim == "letter-writing" })
        assertTrue(pack.sourceCapabilities.any { it.supportedClaim == "correspondence-work" })
        assertTrue(pack.sourceCapabilities.any { it.supportedClaim == "participle-stress" })
        assertTrue(pack.sourceCapabilities.any { it.supportedClaim == "verbal-adverb-reading" })
        assertTrue(pack.sourceCapabilities.any { it.supportedClaim == "dictionary-use" })
        assertTrue(pack.sourceCapabilities.any { it.supportedClaim == "capstone-reading" })
        assertEquals(resolvedLate, pack.sourceCapabilities.map { it.supportedClaim }.filter { it in resolvedLate }.toSet())
        assertTrue(V2Validator.unresolvedRequiredSourceCapabilities(pack, 26).none { it.claim in resolvedLate })
        assertTrue(V2Validator.unresolvedRequiredSourceCapabilities(pack, 27).none { it.claim in resolvedLate })
        assertTrue(V2Validator.unresolvedRequiredSourceCapabilities(pack, 29).none { it.claim in resolvedLate })
        assertTrue(V2Validator.unresolvedRequiredSourceCapabilities(pack, 30).none { it.claim in resolvedLate })

        val abbreviation = pack.sourceCapabilities.single { it.id == "cap-obj-u30-abbreviation" }
        assertTrue(abbreviation.exactSpan.contains("\u0432 \u041c\u0418\u0414 \u0438 \u0432 \u041c\u0418\u0414\u0435"))
        assertFalse(abbreviation.exactSpan.contains("\u0421\u0421\u0421\u0420"))
        val gloss = pack.provenanceRecords.first { it.shippedText == "\u0421\u0421\u0421\u0420" }
        assertTrue(
            errorsForRebound(pack, gloss, "cap-gloss-as-abbreviation", 30, "obj-u30-abbreviation", "abbreviation")
                .any { it.contains("does not state the abbreviation contrast") },
        )
        val address = pack.provenanceRecords.first { it.originalSourceText.startsWith("The lines are marked with abbreviations:") }
        assertTrue(
            errorsForRebound(pack, address, "cap-address-as-abbreviation", 30, "obj-u30-abbreviation", "abbreviation")
                .any { it.contains("does not state the abbreviation contrast") },
        )
        assertTrue(
            errorsForRebound(pack, address, "cap-address-as-postal", 26, "obj-u26-postal-address", "postal-address")
                .any { it.contains("address marks do not clear postal-address") },
        )
        val letterOnly = "\u0431\u0443\u043a\u0432\u0435\u043d\u043d\u044b\u0435 \u0430\u0431\u0431\u0440\u0435\u0432\u0438\u0430\u0442\u0443\u0440\u044b \u0438 \u0437\u0432\u0443\u043a\u043e\u0432\u044b\u0435 \u0430\u0431\u0431\u0440\u0435\u0432\u0438\u0430\u0442\u0443\u0440\u044b \u043d\u0430 \u0433\u043b\u0430\u0441\u043d\u0443\u044e"
        assertTrue(
            errorsForText(pack, letterOnly, "cap-letter-only", 30, "obj-u30-abbreviation", "abbreviation")
                .any { it.contains("does not state the abbreviation contrast") },
        )
        assertTrue(
            errorsForText(pack, "abbreviation particle dictionary postal address", "cap-keyword-abbreviation", 30, "obj-u30-abbreviation", "abbreviation")
                .any { it.contains("does not state the abbreviation contrast") },
        )
        assertTrue(
            errorsForText(pack, "\u043a\u0442\u043e-\u0442\u043e \u043a\u0442\u043e-\u043d\u0438\u0431\u0443\u0434\u044c \u043a\u043e\u0435-\u0447\u0442\u043e", "cap-inventory", 26, "obj-u26-indefinite", "indefinite-pronoun")
                .any { it.contains("indefinite inventory does not clear") },
        )
        val oneExample = "\u041f\u0440\u043e\u0433\u0440\u0430\u043c\u043c\u0430, \u043d\u0430\u043f\u0438\u0441\u0430\u043d\u043d\u0430\u044f \u0432 \u0441\u043f\u0435\u0448\u043a\u0435, \u0432\u044b\u043f\u043e\u043b\u043d\u0438\u043b\u0430 \u043d\u0435\u0434\u043e\u043f\u0443\u0441\u0442\u0438\u043c\u0443\u044e \u043e\u043f\u0435\u0440\u0430\u0446\u0438\u044e."
        assertTrue(
            errorsForText(pack, oneExample, "cap-one-example", 29, "obj-u29-punctuation", "participle-punctuation")
                .any { it.contains("does not state participle-punctuation") },
        )
        val indefinite = pack.sourceCapabilities.single { it.supportedClaim == "indefinite-pronoun" }
        val punctuation = pack.sourceCapabilities.single { it.supportedClaim == "participle-punctuation" }
        assertTrue(V2Validator.unresolvedRequiredSourceCapabilities(pack, 26).none { it.claim == "indefinite-pronoun" })
        assertTrue(V2Validator.unresolvedRequiredSourceCapabilities(pack, 29).none { it.claim == "participle-punctuation" })
        val brokenIndefinite = pack.copy(
            sourceCapabilities = pack.sourceCapabilities.filter { it.id != indefinite.id } + indefinite.copy(sourceHash = "0".repeat(64)),
        )
        assertTrue(V2Validator.unresolvedRequiredSourceCapabilities(brokenIndefinite, 26).any { it.claim == "indefinite-pronoun" })
        val brokenPunctuation = pack.copy(
            sourceCapabilities = pack.sourceCapabilities.filter { it.id != punctuation.id } + punctuation.copy(sourceRevision = "9999999"),
        )
        assertTrue(V2Validator.unresolvedRequiredSourceCapabilities(brokenPunctuation, 29).any { it.claim == "participle-punctuation" })
        val indefiniteHost = pack.provenanceRecords.first {
            it.sourceRecordId == indefinite.sourceRecordId && it.originalSourceText == indefinite.exactSpan
        }
        assertTrue(
            errorsForRebound(pack, indefiniteHost, "cap-indefinite-as-postal", 26, "obj-u26-postal-address", "postal-address")
                .any { it.contains("address marks do not clear postal-address") },
        )
        val punctuationHost = pack.provenanceRecords.first {
            it.sourceRecordId == punctuation.sourceRecordId && it.originalSourceText == punctuation.exactSpan
        }
        assertTrue(
            errorsForRebound(pack, punctuationHost, "cap-punctuation-as-register", 29, "obj-u29-register", "bookish-register")
                .any { it.contains("adverbial bookish note does not clear bookish-register") },
        )
        assertTrue(
            errorsForText(pack, "\u0444\u043e\u0440\u043c\u043e\u043e\u0431\u0440\u0430\u0437\u0443\u044e\u0449\u0438\u0435 (\u0431\u044b, \u043f\u0443\u0441\u0442\u044c, \u0434\u0430)", "cap-class-list", 30, "obj-u30-particle", "particle")
                .any { it.contains("does not state the particle contrast") },
        )
        val lunch = pack.provenanceRecords.first { it.shippedText.startsWith("\u041f\u043e\u043e\u0431\u0435\u0434\u0430\u0432") }
        assertTrue(
            errorsForRebound(pack, lunch, "cap-lunch-as-register", 29, "obj-u29-register", "bookish-register")
                .any { it.contains("adverbial bookish note does not clear bookish-register") },
        )
        val reading = errorsForRebound(pack, lunch, "cap-verbal-reading", 28, "obj-u28-readings", "verbal-adverb-reading")
        assertTrue(reading.joinToString("\n"), reading.any { it.contains("bounded verbal-adverb examples do not clear verbal-adverb-reading") })
        assertTrue(reading.any { it.contains("has no reviewable instruction and check chain") })

        val dictionary = errorsForText(pack, "nominative heading", "cap-dictionary-row", 30, "obj-u30-abbreviation", "abbreviation", "src-openrussian-50e210c4")
        assertTrue(dictionary.any { it.contains("a dictionary row does not clear abbreviation") })
        val attested = errorsForText(pack, "Self-attest Lesson 30", "cap-self-attest", 30, "obj-u30-abbreviation", "abbreviation")
        assertTrue(attested.any { it.contains("book self-attestation does not clear abbreviation") })

        pack.items.filter { it.objectiveId == "obj-u30-abbreviation" || it.objectiveId == "obj-u30-particle" }.forEach { item ->
            assertEquals(item.id, 1, item.options.count { it == item.answer })
            val cyrillicOptions = item.options.map { option -> option.any { it.code in 0x0400..0x04FF } }.toSet()
            assertEquals(item.id, 1, cyrillicOptions.size)
            assertEquals(item.id, item.options.toSet().size, item.options.size)
            val assessment = item.assessment!!
            assertTrue(item.id, assessment.whyAnswerDemonstratesObjective.contains(item.answer))
            item.options.forEachIndexed { index, option ->
                if (option != item.answer) {
                    assertTrue(item.id, assessment.distractorDifference[index].contains(option))
                    assertTrue(item.id, item.distractorRationales[index].contains(option))
                }
            }
            val differences = assessment.distractorDifference.filter { it.isNotBlank() }
            assertEquals(item.id, differences.toSet().size, differences.size)
            assertTrue(item.id, differences.isNotEmpty())
        }
        val layout = pack.items.first { it.objectiveId == "obj-u30-abbreviation" && it.assessment!!.independent }
        listOf(
            "Which admitted form does the source also allow beside the shown form?",
            "Which admitted form is written beside the shown form?",
            "Which admitted form is listed with the shown form?",
            "Which admitted form is grouped with the shown form?",
            "Which admitted form is shown in the source beside this one?",
            "Which admitted form is the other source line?",
            "Which item appears in the source set?",
        ).forEach { prompt ->
            val recalled = layout.copy(prompt = prompt)
            val layoutErrors = V2Validator.validate(
                pack.copy(items = pack.items.map { if (it.id == layout.id) recalled else it }),
            ).errors
            assertTrue(prompt + "\n" + layoutErrors.joinToString("\n"), layoutErrors.any { it.contains("line-label recall") })
        }

        val particle = pack.items.first { it.objectiveId == "obj-u30-particle" && it.assessment!!.independent }
        val shownOnly = particle.copy(
            assessment = particle.assessment!!.copy(
                whyAnswerDemonstratesObjective = "The frozen line gives ${particle.promptLetter} and keeps the same sentence.",
            ),
        )
        val shownOnlyErrors = V2Validator.validate(
            pack.copy(items = pack.items.map { if (it.id == particle.id) shownOnly else it }),
        ).errors
        assertTrue(shownOnlyErrors.joinToString("\n"), shownOnlyErrors.any { it.contains("does not cite the keyed answer") })
        val otherLine = particle.copy(prompt = "Which admitted example is the other command line?")
        val otherErrors = V2Validator.validate(
            pack.copy(items = pack.items.map { if (it.id == particle.id) otherLine else it }),
        ).errors
        assertTrue(otherErrors.joinToString("\n"), otherErrors.any { it.contains("line-label recall") })
        val sourceSet = particle.copy(prompt = "Which item appears in the source set?")
        val sourceSetErrors = V2Validator.validate(
            pack.copy(items = pack.items.map { if (it.id == particle.id) sourceSet else it }),
        ).errors
        assertTrue(sourceSetErrors.joinToString("\n"), sourceSetErrors.any { it.contains("line-label recall") })
        val mixed = particle.copy(options = listOf(particle.answer, "command"))
        val mixedErrors = V2Validator.validate(
            pack.copy(items = pack.items.map { if (it.id == particle.id) mixed else it }),
        ).errors
        assertTrue(mixedErrors.joinToString("\n"), mixedErrors.any { it.contains("response type") })
        val unsupported = particle.copy(
            answer = "command",
            options = listOf("command", particle.options.first { it != particle.answer }),
            assessment = particle.assessment!!.copy(whyAnswerDemonstratesObjective = "The keyed use is command."),
        )
        val unsupportedErrors = V2Validator.validate(
            pack.copy(items = pack.items.map { if (it.id == particle.id) unsupported else it }),
        ).errors
        assertTrue(unsupportedErrors.joinToString("\n"), unsupportedErrors.any { it.contains("keyed answer is not in the frozen span") })

        val readings = pack.unit(28)!!.objectives.single { it.id == "obj-u28-readings" }
        assertEquals("RECOGNITION", readings.kind)
        assertTrue(readings.checkItemIds.size >= 2)
        assertTrue(readings.exampleIds.size >= 2)
        assertEquals("CONTENT_COMPLETE_REVIEW_PENDING", pack.unit(28)!!.readiness)
        val unit28 = pack.unit(28)!!
        val advanced = dev.russiancompanion.v2.curriculum.ordinaryUnitRequirements(
            pack,
            unit28,
            learner(28, book = true).copy(
                completedStepIds = unit28.sessions.flatMap { it.steps }.map { it.id }.toSet(),
                correctItemIds = (
                    unit28.objectives.flatMap { it.checkItemIds } +
                        unit28.sessions.flatMap { it.steps }.flatMap { it.itemIds }
                    ).toSet(),
            ),
        )
        assertTrue(advanced.remaining.joinToString("\n"), advanced.allowed)
            val advancedFull = advancementDecision(
            pack,
            unit28,
            learner(28, book = true).copy(
                completedStepIds = unit28.sessions.flatMap { it.steps }.map { it.id }.toSet(),
                correctItemIds = (
                    unit28.objectives.flatMap { it.checkItemIds } +
                        unit28.sessions.flatMap { it.steps }.flatMap { it.itemIds }
                    ).toSet(),
            ),
        )
            assertFalse(advancedFull.allowed)
            assertEquals(listOf("Complete the assigned earlier-objective review"), advancedFull.remaining)
        assertFalse(advanced.remaining.any { it.contains("verbal-adverb-reading") })

        listOf(27, 29, 30).forEach { number ->
            assertEquals("CONTENT_COMPLETE_REVIEW_PENDING", pack.unit(number)!!.readiness)
            assertTrue(V2Validator.activatedAuthorityVariance(number))
            val errors = V2Validator.validate(claimReady(pack, number)).errors
            assertFalse(errors.joinToString("\n"), errors.any { it.contains("unresolved authority variance") })
        }
        pack.provenanceRecords.filter { it.unitNumber == 30 && it.sourceId.startsWith("src-ruwiki-") }.forEach { record ->
            assertTrue(record.attribution.contains("oldid 154562152"))
            assertTrue(record.attribution.contains("CC BY-SA 4.0"))
            assertFalse(record.attribution.contains("Wikipedia:Copyrights"))
            assertFalse(record.attribution.contains("Wikibooks:Copyrights"))
            assertFalse(record.attribution.contains("Wiktionary:Copyrights"))
        }
    }

    @Test
    fun readingAndCorrespondenceExperiencesFailClosed() {
        val pack = pack()
        assertFalse(V2Validator.ADMITTED_CORRESPONDENCE_WORK.isEmpty())
        assertTrue(V2Validator.ADMITTED_PARTICIPLE_COMPREHENSION.isEmpty())
        assertFalse(V2Validator.ADMITTED_VERBAL_ADVERB_READING.isEmpty())
        assertTrue(V2Validator.ADMITTED_BOOKISH_READING.isEmpty())

        val unit28 = V2Validator.validate(claimReady(pack, 28)).errors
        assertFalse(unit28.joinToString("\n"), unit28.any { it.contains("verbal-adverb-reading") })
        assertFalse(unit28.any { it.contains("unresolved authority variance") })
        assertTrue(unit28.joinToString("\n"), unit28.isEmpty())
        val unit26 = V2Validator.validate(claimReady(pack, 26)).errors
        assertTrue(unit26.joinToString("\n"), unit26.isEmpty())
        assertFalse(unit26.any { it.contains("postal-address") })
        assertFalse(unit26.any { it.contains("correspondence-work") })
        val unit26Claims = V2Validator.unresolvedRequiredSourceCapabilities(pack, 26).map { it.claim }
        assertEquals(emptyList<String>(), unit26Claims)
        val unit27 = V2Validator.validate(claimReady(pack, 27)).errors
        assertFalse(unit27.any { it.contains("unresolved authority variance") })
        assertFalse(unit27.any { it.contains("participle-comprehension") })
        assertFalse(unit27.any { it.contains("participle-stress") })
        val unit27WithoutVariance = V2Validator.unresolvedLateUnitAdvancementBlockers(pack, pack.unit(27)!!, emptySet())
        assertTrue(unit27WithoutVariance.joinToString("\n"), unit27WithoutVariance.isEmpty())
        val unit29 = V2Validator.validate(claimReady(pack, 29)).errors
        assertFalse(unit29.any { it.contains("unresolved authority variance") })
        assertFalse(unit29.any { it.contains("bookish-reading") })
        assertFalse(unit29.any { it.contains("bookish-register") })
        val unit29WithoutVariance = V2Validator.unresolvedLateUnitAdvancementBlockers(pack, pack.unit(29)!!, emptySet())
        assertTrue(unit29WithoutVariance.joinToString("\n"), unit29WithoutVariance.isEmpty())

        val approved = pack.copy(
            unitReviews = pack.unitReviews.map { review ->
                if (review.unitNumber == 28) review.copy(status = "APPROVED") else review
            },
        )
        assertFalse(V2Validator.unresolvedRequiredSourceCapabilities(approved, 28).any { it.claim == "verbal-adverb-reading" })
        assertFalse(V2Validator.unresolvedRequiredSourceCapabilities(claimReady(pack, 28), 28).any { it.claim == "verbal-adverb-reading" })
        assertTrue(pack.unit(28)!!.objectives.any { it.checkItemIds.isNotEmpty() })
        assertFalse(V2Validator.unresolvedRequiredSourceCapabilities(pack, 28).any { it.claim == "verbal-adverb-reading" })

        val attested = errorsForText(pack, "Self-attest Lesson 26", "cap-attest-correspondence", 26, "obj-u26-correspondence", "correspondence-work")
        assertTrue(attested.any { it.contains("book self-attestation does not clear correspondence-work") })
        assertTrue(attested.any { it.contains("has no independent correspondence-work admission") })
        val keyword = errorsForText(pack, "correspondence work letter writing", "cap-keyword-correspondence", 26, "obj-u26-correspondence", "correspondence-work")
        assertTrue(keyword.any { it.contains("has no independent correspondence-work admission") })
        val comprehension = errorsForText(pack, "participle comprehension passage", "cap-keyword-comprehension", 27, "obj-u27-comprehension", "participle-comprehension")
        assertTrue(comprehension.any { it.contains("has no independent participle-comprehension admission") })
        val bookish = errorsForText(pack, "bookish reading passage", "cap-keyword-bookish", 29, "obj-u29-reading", "bookish-reading")
        assertTrue(bookish.any { it.contains("has no independent bookish-reading admission") })

        val readingSpan = pack.sourceCapabilities.single { it.supportedClaim == "verbal-adverb-reading" }.exactSpan
        val probe = pack.provenanceRecords.first { it.unitNumber == 28 && it.originalSourceText != readingSpan }
        val matched = V2Validator.LateExperienceAdmission(
            sourceId = probe.sourceId,
            sourceRevision = probe.sourceRevision,
            sourceRecordId = probe.sourceRecordId,
            sourceHash = probe.sourceHash,
            exactSpan = probe.originalSourceText,
            unitNumber = 28,
            objectiveId = "obj-u28-readings",
            governedClaim = "verbal-adverb-reading",
        )
        val candidate = capability(probe, "cap-local-reading", 28, "obj-u28-readings", "verbal-adverb-reading").copy(
            sourceId = matched.sourceId,
            sourceRevision = matched.sourceRevision,
            sourceRecordId = matched.sourceRecordId,
            sourceHash = matched.sourceHash,
            exactSpan = matched.exactSpan,
        )
        assertFalse(V2Validator.admitsLateExperience(candidate, V2Validator.ADMITTED_VERBAL_ADVERB_READING, "verbal-adverb-reading"))
        assertTrue(V2Validator.admitsLateExperience(candidate, setOf(matched), "verbal-adverb-reading"))
        assertFalse(V2Validator.admitsLateExperience(candidate, setOf(matched.copy(sourceHash = "0".repeat(64))), "verbal-adverb-reading"))
        assertFalse(V2Validator.admitsLateExperience(candidate.copy(objectiveId = "obj-u28-perfective-adverb"), setOf(matched), "verbal-adverb-reading"))
        val admittedButUnchecked = errorsForRebound(pack, probe, "cap-admitted-unchecked", 28, "obj-u28-readings", "verbal-adverb-reading")
        assertTrue(admittedButUnchecked.any { it.contains("has no reviewable instruction and check chain") })
    }

    private fun errorsForRebound(
        pack: V2CurriculumPack,
        record: V2ProvenanceRecord,
        id: String,
        number: Int,
        objectiveId: String,
        claim: String,
    ): List<String> {
        val rebound = record.copy(itemId = "prov-$id", unitNumber = number, objectiveId = objectiveId)
        val added = capability(rebound, id, number, objectiveId, claim)
        return V2Validator.validate(
            pack.copy(
                provenanceRecords = pack.provenanceRecords + rebound,
                sourceCapabilities = pack.sourceCapabilities + added,
            ),
        ).errors
    }

    private fun errorsForText(
        pack: V2CurriculumPack,
        text: String,
        id: String,
        number: Int,
        objectiveId: String,
        claim: String,
        sourceId: String = "src-ruwiki-morfologiya-148939075",
    ): List<String> {
        val record = pack.provenanceRecords.first().copy(
            itemId = "prov-$id",
            unitNumber = number,
            objectiveId = objectiveId,
            sourceId = sourceId,
            sourceRevision = "148939075",
            sourceRecordId = "morfologiya:$id",
            originalSourceText = text,
            shippedText = text,
            sourceHash = sha256(text),
            contentHash = sha256(text),
            sourceUrl = "https://ru.wikipedia.org/w/index.php?title=%D0%9C%D0%BE%D1%80%D1%84%D0%BE%D0%BB%D0%BE%D0%B3%D0%B8%D1%8F_%D1%80%D1%83%D1%81%D1%81%D0%BA%D0%BE%D0%B3%D0%BE_%D1%8F%D0%B7%D1%8B%D0%BA%D0%B0&oldid=148939075",
        )
        val added = capability(record, id, number, objectiveId, claim)
        return V2Validator.validate(
            pack.copy(
                provenanceRecords = pack.provenanceRecords + record,
                sourceCapabilities = pack.sourceCapabilities + added,
            ),
        ).errors
    }

    private fun V2SourceCapability.sourceUrlBound(pack: V2CurriculumPack): Boolean {
        return pack.provenanceRecords.any {
            it.sourceId == sourceId && it.sourceRevision == sourceRevision && (
                (it.sourceId == "src-content-audit-research" &&
                    it.sourceUrl == "urn:russian-companion:content-audit-research:2026-10-08" &&
                    sourceRevision == "content-audit-2026-10-08" &&
                    it.synthesis != null) ||
                it.sourceUrl.contains("oldid=$sourceRevision") ||
                    (it.sourceId.startsWith("src-readyrussian-") &&
                        it.sourceUrl.contains("readyrussian.org") &&
                        sourceRevision.length == 64 &&
                        it.attribution.contains(sourceRevision)) ||
                    (it.sourceId == "src-original-research-synthesis" &&
                        it.sourceUrl == "urn:russian-companion:original-research-synthesis:$sourceRevision" &&
                        it.attribution.contains(sourceRevision))
                )
        }
    }

    private fun errorsFor(pack: V2CurriculumPack, capability: V2SourceCapability): List<String> {
        val replaced = pack.sourceCapabilities.filter { it.id != capability.id } + capability
        return V2Validator.validate(pack.copy(sourceCapabilities = replaced)).errors
    }

    private fun keywordProvenance(pack: V2CurriculumPack): V2ProvenanceRecord {
        return sample(pack, 26, "current", "src-wiktionary-excluded", "indefinite pronoun word order postal address").copy(
            sourceUrl = "https://en.wiktionary.org/wiki/Russian",
            objectiveId = "obj-u26-indefinite",
        )
    }

    private fun replace(pack: V2CurriculumPack, record: V2ProvenanceRecord): List<V2ProvenanceRecord> {
        return pack.provenanceRecords.map { if (it.itemId == record.itemId) record else it }
    }

    private fun claimReady(pack: V2CurriculumPack, number: Int) = pack.copy(
        units = pack.units.map { unit ->
            if (unit.number != number) unit else unit.copy(readiness = "CONTENT_COMPLETE_REVIEW_PENDING")
        },
    )

    private fun capability(
        record: V2ProvenanceRecord,
        id: String,
        number: Int,
        objectiveId: String,
        claim: String,
    ) = V2SourceCapability(
        id = id,
        sourceId = record.sourceId,
        sourceRevision = record.sourceRevision,
        sourceRecordId = record.sourceRecordId,
        sourceHash = record.sourceHash,
        exactSpan = record.originalSourceText,
        unitNumber = number,
        objectiveId = objectiveId,
        supportedClaim = claim,
    )

    private fun sample(pack: V2CurriculumPack, number: Int, revision: String, sourceId: String, text: String): V2ProvenanceRecord {
        return pack.provenanceRecords.first().copy(
            itemId = "prov-intake-$number",
            unitNumber = number,
            objectiveId = "obj-u$number-probe",
            sourceRevision = revision,
            sourceId = sourceId,
            originalSourceText = text,
            shippedText = text,
            sourceHash = sha256(text),
            contentHash = sha256(text),
            sourceUrl = "https://en.wiktionary.org/wiki/Russian",
        )
    }

    private fun learnerText(pack: V2CurriculumPack, number: Int): String {
        val unit = pack.unit(number)!!
        val ids = unit.objectives.map { it.id }.toSet()
        return buildString {
            unit.sessions.forEach { session -> session.steps.forEach { append(it.body).append('\n').append(it.title).append('\n') } }
            pack.examples.filter { it.objectiveId in ids }.forEach { append(it.display).append('\n').append(it.note).append('\n') }
            pack.items.filter { it.objectiveId in ids }.forEach { item ->
                append(item.prompt).append('\n').append(item.answer).append('\n').append(item.feedback).append('\n')
            }
        }
    }

    private fun learner(number: Int, book: Boolean = false) = V2LearnerView(
        onboardingCompleted = true,
        currentUnitNumber = number,
        startingPoint = V2StartingPoint.NEW_TO_CYRILLIC,
        hasPenguin = true,
        hasAnki = false,
        hasBinder = false,
        hasTutor = false,
        dailyMinutes = 25,
        transliterationEnabled = true,
        currentSessionId = null,
        currentStepIndex = 0,
        completedStepIds = emptySet(),
        correctItemIds = emptySet(),
        bookAttestedUnits = if (book) setOf(number) else emptySet(),
        completedUnitNumbers = emptySet(),
    )

    private fun sha256(text: String): String = sha256(text.toByteArray(Charsets.UTF_8))

    private fun sha256(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { byte -> "%02x".format(byte) }
    }

    private fun pack() = V2PackLoader.parse(File(repo(), "app/src/main/assets/content/v2-curriculum.json").readText())

    private fun repo(): File = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }
}
