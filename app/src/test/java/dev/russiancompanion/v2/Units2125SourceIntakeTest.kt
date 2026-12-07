package dev.russiancompanion.v2

import dev.russiancompanion.v2.curriculum.BatchBSources
import dev.russiancompanion.v2.curriculum.V2CurriculumPack
import dev.russiancompanion.v2.curriculum.V2LearnerView
import dev.russiancompanion.v2.curriculum.V2PackLoader
import dev.russiancompanion.v2.curriculum.V2ProvenanceRecord
import dev.russiancompanion.v2.curriculum.V2SourceCapability
import dev.russiancompanion.v2.curriculum.V2StartingPoint
import dev.russiancompanion.v2.curriculum.V2Validator
import dev.russiancompanion.v2.curriculum.advancementDecision
import dev.russiancompanion.v2.curriculum.step
import dev.russiancompanion.v2.curriculum.unit
import dev.russiancompanion.v2.review.buildUnitReviewPackage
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

class Units2125SourceIntakeTest {
    private val pages = mapOf(
        21 to "257-268",
        22 to "269-282",
        // T18cd-fix (D63 correction): D61 literal matched an en-dash note; restored plain hyphen
        // 283–293 -> 283-293.
        23 to "283-293",
        // T18cd-fix (D63 correction): 294–304 -> 294-304.
        24 to "294-304",
        25 to "305-319",
    )

    private val packagedMappingNotePages = mapOf(
        21 to "259-270",
        22 to "271-284",
        23 to "285-295",
        24 to "296-306",
        25 to "307-321",
    )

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
    )

    private val preservedMappingDigests = mapOf(
        16 to "f74c6fa2206f8faad47ad15e91b8dce61f886293f64d9a3f2e47947b2d5db8e7",
        17 to "724a3220ec28b620687871fbca1639cc8e64b58fed7fcfe8ba1a29bdf39d6328",
        18 to "f195680e986e1c1069418022707886a4b11b4fe9cf8410e9e8b78e71525008bb",
        19 to "56534b156e7412d1bd8e51bf493e8d80f4b58461446382483a8ed118681dd6b2",
        20 to "f24f256481096bcc5f47bcb849f053bfda59fc67e670492c6b4e7a42b514a8c9",
    )

    private val excludedLearnerText = listOf(
        "don't deserve the title Comrade",
        "wealthy foreigners",
        "Ordinary citizens of foreign countries",
        "only a dozen",
        "Creativity in baby-naming",
        ".ogg",
        "[[Media:",
        "good fighter",
        "Lord of the World",
    )

    private val listeningInstruction = Regex("(?i)\\blisten\\b")

    private val keywordBlob = (
        "\u0441\u0435\u0431\u044f \u0447\u0442\u043e\u0431\u044b declension of numerals \u043e\u0431\u0430 \u043e\u0431\u0435 " +
            "\u043f\u043e\u043b\u0442\u043e\u0440\u0430 collective numeral \u0441\u043e\u0431\u0438\u0440\u0430\u0442\u0435\u043b\u044c\u043d " +
            " ago during elapsed accusative genitive negation negative pronoun \u043d\u0438\u043a\u0442\u043e scope " +
            "diminutive suffix register"
        )

    private val gapObjectives = emptyMap<Int, List<String>>()

    @Test
    fun structuralMappingsAreDigestBoundAndStayUnsigned() {
        val pack = pack()
        assertTrue(V2Validator.validate(pack).errors.joinToString("\n"), V2Validator.validate(pack).ok)
        pages.forEach { (number, range) ->
            val unit = pack.unit(number)!!
            val facts = governedMappingFacts(number)
            val digest = mappingPackageDigest(facts)
            assertEquals("DEVELOPMENT", unit.installState)
            assertEquals("CONTENT_COMPLETE_REVIEW_PENDING", unit.readiness)
            assertEquals("PENDING_CURRICULUM_REVIEWER", unit.mappingStatus)
            assertEquals(number, unit.penguinLesson)
            assertTrue(unit.mappingNote.contains(range))
            assertFalse(unit.mappingNote.contains(packagedMappingNotePages.getValue(number)))
            // T18a-2 expectation change (owner decision D54g), old -> new: Unit 21's mapping note follows the Units 1-20 style without
            // the status token (as Units1620SourceIntakeTest for Units 16-20); its mappingStatus stays PENDING_CURRICULUM_REVIEWER.
            // T18b: Unit 22 too (was number == 21).
            // T18c-2 (D57d): mapping-note status text removed in 21–22 -> 21–23.
            // T18d (D62): Units 21–23 -> Units 21–24 omit reviewer status text in the learner note.
            // T18e (D64): Units 21–24 -> Units 21–25 omit reviewer status text in the learner note.
            assertFalse(unit.mappingNote.contains("PENDING_CURRICULUM_REVIEWER"))
            assertFalse(unit.mappingNote.contains("APPROVED"))
            assertFalse(unit.mappingNote.contains("ISBN"))
            assertFalse(unit.mappingNote.contains("2bcc0c45"))
            assertEquals(range.replace('–', '-'), "${facts.printedPageStart}-${facts.printedPageEnd}")
            assertEquals(number, facts.proposedLessonNumber)
            assertEquals("PENDING_CURRICULUM_REVIEWER", facts.mappingDisposition)
            assertEquals("UNRESOLVED", facts.isbnObservation)
            assertNull(facts.isbn)
            val notes = facts.observedEditionNotes.orEmpty()
            val comparison = notes.substringAfter("Reference-file comparison")
            assertTrue(comparison.contains("2bcc0c45fac4508adf283f4dd939a7e578cf2c1306fdadf4966300532beb6303"))
            assertTrue(comparison.contains("does not match"))
            assertTrue(comparison.contains("Binary-identity continuity is not established"))
            assertTrue(comparison.contains("not evidence of altered instructional content"))
            assertFalse(notes.substringBefore("Reference-file comparison").contains("2bcc0c45"))
            assertTrue(pack.ownedEditionMappings.filter { it.unitNumber == number }.all { it.status == "PENDING_CURRICULUM_REVIEWER" && it.reviewer.isNullOrBlank() && it.reviewedContentDigest.isNullOrBlank() })
            assertEquals(1, pack.ownedEditionMappings.count { it.unitNumber == number })
            val review = pack.unitReviews.first { it.unitNumber == number }
            assertEquals("IMPLEMENTED_PENDING_FINAL_AUDIT", review.status)
            assertTrue(review.reviewer.isNullOrBlank())
            assertEquals(digest, buildUnitReviewPackage(pack, number).mappingPackageDigest)
            assertNotEquals(digest, mappingPackageDigest(facts.copy(printedPageStart = facts.printedPageStart!! + 1)))
            assertNotEquals(digest, mappingPackageDigest(facts.copy(printedPageEnd = facts.printedPageEnd!! + 1)))
            assertNotEquals(digest, mappingPackageDigest(facts.copy(topicDescription = facts.topicDescription + " extra")))
            assertNotEquals(digest, mappingPackageDigest(facts.copy(proposedLessonNumber = facts.proposedLessonNumber!! + 1)))
            assertNotEquals(digest, mappingPackageDigest(facts.copy(mappingDisposition = "APPROVED")))
            assertNotEquals(digest, mappingPackageDigest(facts.copy(isbn = "0000000000")))
            val signedReview = buildUnitReviewPackage(pack, number)
            assertNotEquals(signedReview.contentReviewDigest, signedReview.packContentReviewDigest)
            assertNotEquals(signedReview.contentReviewDigest, signedReview.mappingPackageDigest)
            assertNotEquals(signedReview.reviewPackageDigest, signedReview.repositorySourceDigest)
            assertNotEquals(signedReview.mappingPackageDigest, signedReview.repositorySourceDigest)
        }
        assertEquals(
            "Possession with the reflexive possessive pronoun; reflexive reference; and purpose clauses",
            governedMappingFacts(21).topicDescription,
        )
        assertEquals(
            "Numeral behavior beyond basic counting, including declined numerals, forms for both and one and a half, compound quantities, and collective or quantity expressions",
            governedMappingFacts(22).topicDescription,
        )
        assertEquals(
            "Expressions of elapsed time, duration, ago, during, and distinctions involving completion over a period",
            governedMappingFacts(23).topicDescription,
        )
        assertTrue(governedMappingFacts(24).topicDescription.orEmpty().contains("\u043d\u0435"))
        assertEquals(
            "Diminutives, Russian personal-name forms, social address, requests, apologies, and polite expressions",
            governedMappingFacts(25).topicDescription,
        )
        preservedContentDigests.forEach { (number, digest) ->
            assertEquals("unit $number", digest, V2Validator.unitContentReviewDigest(pack, number))
        }
        preservedMappingDigests.forEach { (number, digest) ->
            assertEquals("mapping $number", digest, mappingPackageDigest(governedMappingFacts(number)))
        }
        assertTrue(pack.units.drop(25).all { it.installState == "DEVELOPMENT" && it.sessions.isNotEmpty() })
        assertEquals("CONTENT_COMPLETE_REVIEW_PENDING", pack.unit(28)!!.readiness)
        assertEquals("CONTENT_COMPLETE_REVIEW_PENDING", pack.unit(26)!!.readiness)
        assertEquals(emptySet<Int>(), pack.units.filter { it.readiness == "NOT_PREPARED" }.map { it.number }.toSet())
    }


    @Test
    fun unsupportedObjectivesCannotAcquireAdvancementChecksOrContentCompleteStatus() {
        val pack = pack()
        gapObjectives.forEach { (number, ids) ->
            val unit = pack.unit(number)!!
            ids.forEach { id ->
                val objective = unit.objectives.first { it.id == id }
                assertEquals("GUIDANCE", objective.kind)
                assertTrue(objective.checkItemIds.isEmpty())
            }
            val withCheck = attachCheck(pack, number, ids.first())
            val attached = V2Validator.validate(withCheck).errors
            assertTrue(attached.joinToString("\n"), attached.any { it.contains("must not carry advancement checks") })
            val claimed = V2Validator.validate(claimComplete(pack, number)).errors
            assertTrue(claimed.joinToString("\n"), claimed.any { it.contains("not content-complete") })
            assertEquals("NOT_PREPARED", unit.readiness)
        }
        assertTrue(reason(pack, 21).isBlank())
        assertTrue(reason(pack, 22).isBlank())
        assertTrue(reason(pack, 23).isBlank())
        assertTrue(reason(pack, 24).isBlank())
        val placement = pack.unit(24)!!.objectives.first { it.id == "obj-u24-placement" }
        assertEquals("RECOGNITION", placement.kind)
        assertTrue(placement.checkItemIds.size >= 2)
        val contrast = pack.unit(24)!!.objectives.first { it.id == "obj-u24-word-order-contrast" }
        assertEquals("RECOGNITION", contrast.kind)
        assertTrue(contrast.checkItemIds.size >= 2)
        assertTrue(reason(pack, 25).isBlank())
        assertTrue(pack.unit(25)!!.objectives.none { it.id == "obj-u25-productive-formation" })
        listOf(21, 22, 23, 24, 25).forEach { number ->
            val unit = pack.unit(number)!!
            val decision = dev.russiancompanion.v2.curriculum.ordinaryUnitRequirements(
                pack,
                unit,
                learner(
                    number,
                    book = true,
                    correct = pack.items.filter { item -> unit.objectives.any { it.id == item.objectiveId } }.map { it.id }.toSet(),
                    steps = unit.sessions.flatMap { it.steps }.map { it.id }.toSet(),
                ),
            )
            assertTrue(decision.remaining.joinToString("\n"), decision.allowed)
            val decisionFull = advancementDecision(
                pack,
                unit,
                learner(
                    number,
                    book = true,
                    correct = pack.items.filter { item -> unit.objectives.any { it.id == item.objectiveId } }.map { it.id }.toSet(),
                    steps = unit.sessions.flatMap { it.steps }.map { it.id }.toSet(),
                ),
            )
            assertFalse(decisionFull.allowed)
            assertEquals(listOf("Complete the assigned earlier-objective review"), decisionFull.remaining)
        }
    }

    @Test
    fun partialStrandsStayShortOfTheMissingSources() {
        val pack = pack()
        assertGap(withoutCapabilities(pack, 21), 21, "without admitted reflexive-object and purpose source capabilities", "4220315", keywordBlob)
        assertGap(withoutCapabilities(pack, 22), 22, "without admitted declined-numeral, both, one-and-a-half, and collective source capabilities", "4371358", keywordBlob)
        assertGap(withoutCapabilities(pack, 24), 24, "without admitted alternation, negative-pronoun, and scope source capabilities", "4233876", keywordBlob)
        assertGap(withoutCapabilities(pack, 24), 24, "without admitted alternation, negative-pronoun, and scope source capabilities", "4195114", keywordBlob)
        assertGap(withoutCapabilities(pack, 25), 25, "without admitted documented-name-form and register source capabilities", "4660786", keywordBlob)
        assertGap(withoutCapabilities(pack, 25), 25, "without admitted documented-name-form and register source capabilities", "3353859", keywordBlob)
        val dictionary = sample(pack, 21, "50e210c4803237779cb562bc1abcea529066031c", "src-openrussian-50e210c4", keywordBlob)
        val fromRows = V2Validator.validate(claimComplete(withoutCapabilities(pack, 21).copy(provenanceRecords = pack.provenanceRecords + dictionary), 21)).errors
        assertTrue(fromRows.joinToString("\n"), fromRows.any { it.contains("without admitted reflexive-object and purpose source capabilities") })
    }

    @Test
    fun unitTwentyThreeElapsedTimeStaysReviewPendingAndPartialEvidenceStaysClosed() {
        val pack = pack()
        val unit = pack.unit(23)!!
        assertEquals("DEVELOPMENT", unit.installState)
        assertEquals("CONTENT_COMPLETE_REVIEW_PENDING", unit.readiness)
        assertEquals("PENDING_CURRICULUM_REVIEWER", unit.mappingStatus)
        assertTrue(unit.mappingNote.contains("completion over a period"))
        // T18c-2 (D57d): review/install commentary -> learner-facing topic; self-attestation stays in the book step.
        assertEquals("Study how Russian expressions place an event in a decade, within a period or in relation to another event.", unit.topicSummary)
        assertFalse(unit.topicSummary.contains("Completion over a period has no admitted frozen span"))
        assertTrue(pack.step("u23-st-book")!!.second.body.contains("mark it done here"))
        assertTrue(unit.sessions.flatMap { it.steps }.any { it.kind == "TEACH" })
        assertTrue(unit.sessions.flatMap { it.steps }.any { it.kind == "BOOK" })
        assertTrue(unit.objectives.single { it.id == "obj-u23-book" }.checkItemIds.isEmpty())
        assertEquals("SELF_ATTESTATION", unit.objectives.single { it.id == "obj-u23-book" }.kind)
        listOf("obj-u23-ranges", "obj-u23-beginning", "obj-u23-during-event", "obj-u23-duration", "obj-u23-elapsed").forEach { id ->
            val objective = unit.objectives.single { it.id == id }
            assertEquals("RECOGNITION", objective.kind)
            assertTrue(objective.checkItemIds.size >= 2)
        }
        assertTrue(reason(pack, 23).isBlank())
        // T18c-1 (D57a, D58b): live completion objective and checks -> live objective and capability absent.
        assertFalse(unit.objectives.any { it.id == "obj-u23-completion" })
        assertFalse(pack.sourceCapabilities.any { it.unitNumber == 23 && it.supportedClaim == "completion-over-period" })
        val completionFixture = withRetiredUnit23Completion(pack)
        val completion = completionFixture.unit(23)!!.objectives.single { it.id == "obj-u23-completion" }
        assertEquals("RECOGNITION", completion.kind)
        assertTrue(completion.checkItemIds.size >= 2)
        assertFalse(V2Validator.unresolvedRequiredSourceCapabilities(pack, 23).any { it.claim == "completion-over-period" })
        val advanced = dev.russiancompanion.v2.curriculum.ordinaryUnitRequirements(
            pack,
            unit,
            learner(
                23,
                book = true,
                correct = unit.objectives.flatMap { it.checkItemIds }.toSet() +
                    unit.sessions.flatMap { it.steps }.flatMap { it.itemIds }.toSet(),
                steps = unit.sessions.flatMap { it.steps }.map { it.id }.toSet(),
            ),
        )
        assertTrue(advanced.remaining.joinToString("\n"), advanced.allowed)
            val advancedFull = advancementDecision(
            pack,
            unit,
            learner(
                23,
                book = true,
                correct = unit.objectives.flatMap { it.checkItemIds }.toSet() +
                    unit.sessions.flatMap { it.steps }.flatMap { it.itemIds }.toSet(),
                steps = unit.sessions.flatMap { it.steps }.map { it.id }.toSet(),
            ),
        )
            assertFalse(advancedFull.allowed)
            assertEquals(listOf("Complete the assigned earlier-objective review"), advancedFull.remaining)
        val elapsed = pack.sourceCapabilities.single { it.supportedClaim == "elapsed-time-duration" }
        assertEquals("obj-u23-duration", elapsed.objectiveId)
        assertEquals(23, elapsed.unitNumber)
        assertTrue(elapsed.exactSpan.contains("emphasizes the duration"))
        assertEquals("src-pressbooks-diverse-russian-usa-grammar", elapsed.sourceId)
        assertFalse(elapsed.exactSpan in BatchBSources.BOUNDED_TIME_SPANS)
        assertTrue(pack.provenanceRecords.filter { it.unitNumber == 23 }.none {
            it.originalSourceText in BatchBSources.BOUNDED_TIME_SPANS
        })
        val review = pack.unitReviews.single { it.unitNumber == 23 }
        assertEquals("IMPLEMENTED_PENDING_FINAL_AUDIT", review.status)
        assertTrue(review.reviewer.isNullOrBlank())
        // T18c-1 (D57a, D58b): duration plus completion gap -> duration gap alone in the live unit.
        val stripped = withoutCapabilities(pack, 23)
        val numbersHour = sample(pack, 23, "4371358", "src-wikibooks-russian-cc-by-sa", "one hour one year one minute elapsed during ago")
        val stretched = V2Validator.validate(claimComplete(stripped.copy(provenanceRecords = stripped.provenanceRecords + numbersHour), 23)).errors
        assertTrue(stretched.joinToString("\n"), stretched.any { it.contains("without an admitted elapsed-time-duration source capability") })
        val dictionary = sample(pack, 23, "50e210c4803237779cb562bc1abcea529066031c", "src-openrussian-50e210c4", keywordBlob)
            .copy(objectiveId = "obj-u23-duration")
        val dictionaryCapability = capability(dictionary, "cap-dictionary-duration", 23, "obj-u23-duration", "elapsed-time-duration")
        val fromRows = V2Validator.validate(
            claimComplete(
                stripped.copy(
                    provenanceRecords = stripped.provenanceRecords + dictionary,
                    sourceCapabilities = stripped.sourceCapabilities + dictionaryCapability,
                ),
                23,
            ),
        ).errors.joinToString("\n")
        assertTrue(fromRows, fromRows.contains("without an admitted elapsed-time-duration source capability"))
        assertTrue(fromRows, fromRows.contains("no independent elapsed-time-duration admission"))
        val bare = V2Validator.validate(claimComplete(stripped, 23)).errors
        assertTrue(bare.joinToString("\n"), bare.any { it.contains("without an admitted elapsed-time-duration source capability") })
        assertTrue(bare.none { it.contains("no teach step") })
        val ago = pack.provenanceRecords.first().copy(
            itemId = "prov-u23-ago-span",
            unitNumber = 23,
            objectiveId = "obj-u23-duration",
            sourceId = "src-wikipedia-russian-grammar-1369617627",
            sourceRevision = "1369617627",
            sourceRecordId = "grammar:ago-probe",
            originalSourceText = BatchBSources.AGO_SPAN,
            shippedText = "ago",
            sourceHash = sha256(BatchBSources.AGO_SPAN),
            contentHash = sha256("ago"),
        )
        val overreach = V2Validator.validate(
            pack.copy(
                provenanceRecords = pack.provenanceRecords + ago,
                sourceCapabilities = pack.sourceCapabilities.filter { it.supportedClaim != "elapsed-time-duration" } + capability(
                    ago,
                    "cap-u23-bounded",
                    23,
                    "obj-u23-duration",
                    "elapsed-time-duration",
                ),
            ),
        ).errors.joinToString("\n")
        assertTrue(overreach, overreach.contains("no independent elapsed-time-duration admission"))
        assertTrue(overreach, overreach.contains("bounded time expression does not clear elapsed-time-duration"))
        assertTrue(overreach, overreach.contains("partial duration evidence does not clear elapsed-time-duration"))
        val host = pack.provenanceRecords.first { it.originalSourceText == elapsed.exactSpan }
        // T18c-1 (D57a, D58b): live completion capability mutations -> planted baseline objective.
        val wrongObjective = V2Validator.validate(
            completionFixture.copy(sourceCapabilities = completionFixture.sourceCapabilities + capability(host, "cap-wrong-objective", 23, "obj-u23-duration", "completion-over-period")),
        ).errors.joinToString("\n")
        assertTrue(wrongObjective, wrongObjective.contains("attached to the wrong unit or objective"))
        val wrongUnit = V2Validator.validate(
            completionFixture.copy(sourceCapabilities = completionFixture.sourceCapabilities + capability(host, "cap-wrong-unit", 24, "obj-u23-completion", "completion-over-period")),
        ).errors.joinToString("\n")
        assertTrue(wrongUnit, wrongUnit.contains("attached to the wrong unit or objective"))
        val wrongClaim = V2Validator.validate(
            completionFixture.copy(sourceCapabilities = completionFixture.sourceCapabilities + capability(host, "cap-wrong-claim", 23, "obj-u23-completion", "elapsed-time-duration")),
        ).errors.joinToString("\n")
        assertTrue(wrongClaim, wrongClaim.contains("attached to the wrong unit or objective"))
        val moved = host.copy(objectiveId = "obj-u23-completion", itemId = "prov-u23-completion-host")
        val forged = capability(moved, "cap-forged-completion", 23, "obj-u23-completion", "completion-over-period")
        listOf(
            forged.copy(sourceId = "src-openrussian-50e210c4"),
            forged.copy(sourceRevision = "999"),
            forged.copy(sourceHash = "0".repeat(64)),
            forged.copy(exactSpan = "not the frozen span"),
        ).forEach { broken ->
            val errors = V2Validator.validate(
                completionFixture.copy(
                    provenanceRecords = completionFixture.provenanceRecords + moved,
                    sourceCapabilities = completionFixture.sourceCapabilities + broken,
                ),
            ).errors.joinToString("\n")
            assertTrue(errors, errors.contains("revision does not match the frozen record") || errors.contains("span is not in the frozen record"))
            assertTrue(errors, errors.contains("no independent completion-over-period admission"))
            val withoutCompletion = completionFixture.sourceCapabilities.filter { it.id != "cap-u23-completion-over-period" }
            assertTrue(V2Validator.unresolvedRequiredSourceCapabilities(
                completionFixture.copy(provenanceRecords = completionFixture.provenanceRecords + moved, sourceCapabilities = withoutCompletion + broken),
                23,
            ).any { it.claim == "completion-over-period" })
        }
        val bookText = unit.sessions.flatMap { it.steps }.first { it.kind == "BOOK" }.body
        val bookRecord = sample(pack, 23, elapsed.sourceRevision, elapsed.sourceId, bookText).copy(objectiveId = "obj-u23-completion")
        val withoutCompletion = completionFixture.copy(
            sourceCapabilities = completionFixture.sourceCapabilities.filter { it.id != "cap-u23-completion-over-period" },
        )
        val bookErrors = V2Validator.validate(
            claimComplete(
                withoutCompletion.copy(
                    provenanceRecords = withoutCompletion.provenanceRecords + bookRecord,
                    sourceCapabilities = withoutCompletion.sourceCapabilities + capability(bookRecord, "cap-book-completion", 23, "obj-u23-completion", "completion-over-period"),
                ),
                23,
            ),
        ).errors.joinToString("\n")
        assertTrue(bookErrors, bookErrors.contains("no independent completion-over-period admission"))
        // T18c-1 (D57a, D59): completion requirement retired; assertion inverted, old -> new
        assertFalse(unit.objectives.any { it.id == "obj-u23-completion" })
        assertFalse(pack.sourceCapabilities.any { it.id == "cap-u23-completion-over-period" })
        assertFalse(V2Validator.contentCompletenessErrors(pack, unit).any { it.contains("completion-over-period") })
        assertFalse(bookErrors, bookErrors.contains("book self-attestation clears"))
    }

    @Test
    fun keywordTextDoesNotAdmitASourceCapability() {
        val pack = pack()
        listOf(21, 22, 23, 24, 25).forEach { number ->
            val unrelated = sample(pack, number, "9000001", "src-wikibooks-russian-cc-by-sa", keywordBlob)
            val base = if (number in listOf(21, 22, 23, 24, 25)) withoutCapabilities(pack, number) else pack
            val claimed = claimComplete(base.copy(provenanceRecords = base.provenanceRecords + unrelated), number)
            val errors = V2Validator.validate(claimed).errors
            assertTrue(errors.joinToString("\n"), errors.any { it.contains("source capability") || it.contains("source capabilities") })
            assertTrue(errors.none { it.contains("keyword") })
        }
    }

    @Test
    fun forgedRevisionMixedSpanAndWrongObjectiveCapabilitiesFail() {
        val pack = pack()
        val host = pack.provenanceRecords.first { it.unitNumber == 21 && it.originalSourceText.length > 40 }
        val other = pack.provenanceRecords.first { it.unitNumber == 25 && it.originalSourceText != host.originalSourceText }
        val forged = capability(host, "cap-forged", host.unitNumber, "obj-u21-object-reference", "reflexive-object")
            .copy(sourceRevision = "9999999")
        val mixed = capability(host, "cap-mixed", host.unitNumber, "obj-u21-object-reference", "reflexive-object")
            .copy(exactSpan = other.originalSourceText)
        val wrongUnit = capability(host, "cap-wrong-unit", 22, "obj-u22-declension", "declined-numeral")
        val wrongObjective = capability(host, "cap-wrong-objective", 21, "obj-u21-svoy", "reflexive-object")
        val keywordRecord = sample(pack, 21, "9000001", "src-wikibooks-russian-cc-by-sa", keywordBlob).copy(
            objectiveId = "obj-u21-object-reference",
        )
        val keywordCapability = capability(
            keywordRecord,
            "cap-keywords",
            21,
            "obj-u21-object-reference",
            "reflexive-object",
        )
        val withCapabilities = pack.copy(
            provenanceRecords = pack.provenanceRecords + keywordRecord,
            sourceCapabilities = listOf(forged, mixed, wrongUnit, wrongObjective, keywordCapability),
        )
        val errors = V2Validator.validate(claimComplete(withCapabilities, 21)).errors.joinToString("\n")
        assertTrue(errors, errors.contains("cap-forged") && errors.contains("revision does not match the frozen record"))
        assertTrue(errors, errors.contains("cap-mixed") && errors.contains("span is not in the frozen record"))
        assertTrue(errors, errors.contains("cap-wrong-unit") && errors.contains("wrong unit or objective"))
        assertTrue(errors, errors.contains("cap-wrong-objective") && errors.contains("wrong unit or objective"))
        assertTrue(errors, errors.contains("cap-keywords") && errors.contains("no reviewable instruction and check chain"))
        assertTrue(errors, errors.contains("without admitted reflexive-object and purpose source capabilities"))
    }

    @Test
    fun checksRejectCircularFeedbackAndLineLabelRecall() {
        val pack = pack()
        val governed = pack.items.filter { item ->
            val unit = item.objectiveId.removePrefix("obj-u").substringBefore("-").toIntOrNull()
            unit in 21..25 && item.assessment != null
        }
        assertTrue(governed.isNotEmpty())
        governed.forEach { item ->
            val assessment = item.assessment ?: error(item.id)
            val why = assessment.whyAnswerDemonstratesObjective
            val differences = assessment.distractorDifference.filter { it.isNotBlank() }
            assertFalse(item.id, item.prompt.contains("line is the", ignoreCase = true))
            assertFalse(item.id, item.prompt.contains("English label", ignoreCase = true))
            assertFalse(item.id, why.trim().endsWith("?"))
            assertFalse(item.id, why.startsWith("Does this", ignoreCase = true))
            assertEquals(item.id, differences.size, differences.toSet().size)
            differences.forEach { difference ->
                assertFalse(item.id, difference.startsWith("Does this", ignoreCase = true))
            }
        }
        val donor = governed.first { item -> item.options.count { it != item.answer } >= 2 }
        val circular = donor.copy(
            prompt = "Which admitted line is the film agreement line?",
            feedback = "Does this answer show the film agreement line?",
            distractorRationales = donor.options.map { option ->
                if (option == donor.answer) "" else "Does this row fail the film agreement line?"
            },
            assessment = donor.assessment!!.copy(
                whyAnswerDemonstratesObjective = "Does this answer show the film agreement line?",
                distractorDifference = donor.options.map { option ->
                    if (option == donor.answer) "" else "Does this row fail the film agreement line?"
                },
            ),
        )
        val errors = V2Validator.validate(pack.copy(items = pack.items.map { if (it.id == donor.id) circular else it })).errors
        val text = errors.joinToString("\n")
        assertTrue(text, text.contains("prompt discloses its classification"))
        assertTrue(text, text.contains("tests line-label recall"))
        assertTrue(text, text.contains("circular feedback"))
        assertTrue(text, text.contains("repeats a generic rationale"))
    }

    @Test
    fun listeningInstructionGuardAllowsListenerNounsButRejectsAudioDirections() {
        listOf("one listener", "several listeners", "Listeners hear polite address", "Listening stays with the book. No audio is mapped here.").forEach {
            assertFalse(it, listeningInstruction.containsMatchIn(it))
        }
        listOf("listen to the recording", "Listen here", "[[Media:clip.ogg|listen]]").forEach {
            assertTrue(it, listeningInstruction.containsMatchIn(it))
        }
        assertTrue(".ogg" in excludedLearnerText)
        assertTrue("[[Media:" in excludedLearnerText)
        assertTrue("don't deserve the title Comrade" in excludedLearnerText)
    }

    @Test
    fun datedNamesClaimsAndLinkedAudioStayOutOfLearnerContent() {
        val pack = pack()
        val root = repo()
        learnerFields(pack, 21..25).forEach { (field, text) ->
            excludedLearnerText.forEach { excluded ->
                assertFalse("$field contains $excluded", excluded in text)
            }
            // T14-A1 (D82a): only the new Unit 24 dictation step may direct the learner to audio.
            // T-AUDIO-2 phase 2 (D110a) expectation change: Units 21 and 25 also host a verified dictation step.
            val verifiedDictation = field in setOf("u24-st-check-dictation", "u21-st-check-dictation", "u25-st-check-dictation") &&
                text == "Listen to the recording before you answer."
            assertFalse("$field contains a listening instruction", !verifiedDictation && listeningInstruction.containsMatchIn(text))
            assertFalse(field, mediaWiki(text))
        }
        pack.provenanceRecords.filter { it.unitNumber in 21..25 }.forEach { record ->
            excludedLearnerText.forEach { excluded ->
                assertFalse("${record.itemId} ships $excluded", excluded in record.shippedText)
            }
            assertFalse("${record.itemId} ships a listening instruction", listeningInstruction.containsMatchIn(record.shippedText))
        }
        val names = frozenFile(root, "wikibooks/names-4660786.txt").readText()
        assertTrue(names.contains("don't deserve the title Comrade"))
        assertTrue(names.contains("Creativity in baby-naming"))
        val useful = frozenFile(root, "wikibooks/useful-words-3353859.txt").readText()
        assertTrue(useful.contains(".ogg"))
        assertTrue(useful.contains("[[Media:"))
        assertTrue(pack.provenanceRecords.filter { it.unitNumber == 25 && it.sourceRevision == "3353859" }.none { record ->
            record.originalSourceText.contains(".ogg") || record.originalSourceText.contains("[[Media:")
        })
        assertEquals(0, pack.audioAssets.size)
        assertTrue(pack.provenanceRecords.none { it.unitNumber in 21..25 && it.audioAssetId != null })
        assertFalse(File(root, "catalog/sources/units-21-25").walkTopDown().any { file ->
            file.isFile && file.extension.lowercase() in setOf("ogg", "mp3", "wav", "png", "jpg", "jpeg", "pdf")
        })
    }

    @Test
    fun noPenguinContentInternetPermissionOrOpenReleaseGate() {
        val root = repo()
        val listed = ProcessBuilder(listOf("git", "ls-files", "*.pdf", "*.PDF"))
            .directory(root)
            .redirectErrorStream(true)
            .start()
            .let { process ->
                val text = process.inputStream.bufferedReader().readText()
                check(process.waitFor() == 0)
                text
            }
        assertEquals("", listed.trim())
        val curriculum = File(root, "app/src/main/assets/content/v2-curriculum.json").readText()
        assertFalse(curriculum.contains("The New Penguin Russian Course"))
        assertFalse(curriculum.contains("PENGUIN_EDITION_MAPPING_INPUT"))
        assertEquals(0, pack().admissions.generatedRussianWords)
        assertFalse(File(root, "app/src/main/AndroidManifest.xml").readText().contains("android.permission.INTERNET"))
        val gradle = File(root, "app/build.gradle.kts").readText()
        assertTrue(gradle.contains("dependsOn(\"checkReleaseGate\")"))
        assertTrue(gradle.contains("verifyReleaseGateAttachment"))
        assertTrue(File(root, "app/src/main/java/dev/russiancompanion/release/ReleaseGate.kt").readText().contains("Public release is not approved."))
        val candidate = File(root, "release/acceptance/candidate.json").readText()
        assertTrue(candidate.contains("\"publicRelease\": \"NOT_APPROVED\""))
        assertTrue(candidate.contains("\"frozen\": false"))
        assertTrue(candidate.contains("\"sourceCommit\": null"))
        assertTrue(candidate.contains("AT-031"))
        val workflow = File(root, ".github/workflows/build.yml").readText()
        assertTrue(workflow.contains("verifyReleaseGateAttachment"))
        assertFalse(workflow.contains("assembleRelease"))
    }

    private fun withoutCapabilities(pack: V2CurriculumPack, number: Int) = pack.copy(
        sourceCapabilities = pack.sourceCapabilities.filter { it.unitNumber != number },
    )

    private fun assertGap(pack: V2CurriculumPack, number: Int, message: String, revision: String, text: String) {
        val added = sample(pack, number, revision, "src-wikibooks-russian-cc-by-sa", text)
        val errors = V2Validator.validate(claimComplete(pack.copy(provenanceRecords = pack.provenanceRecords + added), number)).errors
        assertTrue(errors.joinToString("\n"), errors.any { it.contains(message) })
    }

    private fun attachCheck(pack: V2CurriculumPack, number: Int, objectiveId: String): V2CurriculumPack {
        val donor = pack.unit(number)!!.objectives.firstOrNull { it.kind == "RECOGNITION" }?.checkItemIds?.firstOrNull()
            ?: pack.items.first { it.objectiveId.startsWith("obj-u21-") }.id
        return pack.copy(
            units = pack.units.map { unit ->
                if (unit.number != number) {
                    unit
                } else {
                    unit.copy(
                        objectives = unit.objectives.map { objective ->
                            if (objective.id == objectiveId) objective.copy(checkItemIds = listOf(donor)) else objective
                        },
                    )
                }
            },
        )
    }

    private fun reason(pack: V2CurriculumPack, number: Int): String {
        return pack.unit(number)!!.sessions.flatMap { it.steps }.mapNotNull { it.unavailableReason }.joinToString("\n")
    }

    private fun claimComplete(pack: V2CurriculumPack, number: Int) = pack.copy(
        units = pack.units.map { unit ->
            if (unit.number != number) {
                unit
            } else {
                unit.copy(
                    readiness = "CONTENT_COMPLETE_REVIEW_PENDING",
                    sessions = unit.sessions.map { session ->
                        session.copy(
                            steps = session.steps.map { step ->
                                if (step.kind == "UNAVAILABLE" || !step.unavailableReason.isNullOrBlank()) {
                                    step.copy(kind = "ORIENT", unavailableReason = null)
                                } else {
                                    step
                                }
                            },
                        )
                    },
                )
            }
        },
    )

    private fun capability(
        record: V2ProvenanceRecord,
        id: String,
        unitNumber: Int,
        objectiveId: String,
        claim: String,
    ) = V2SourceCapability(
        id = id,
        sourceId = record.sourceId,
        sourceRevision = record.sourceRevision,
        sourceRecordId = record.sourceRecordId,
        sourceHash = record.sourceHash,
        exactSpan = record.originalSourceText,
        unitNumber = unitNumber,
        objectiveId = objectiveId,
        supportedClaim = claim,
    )

    private fun sample(pack: V2CurriculumPack, number: Int, revision: String, sourceId: String, text: String): V2ProvenanceRecord {
        return pack.provenanceRecords.first().copy(
            itemId = "prov-gap-probe-$number",
            unitNumber = number,
            sourceRevision = revision,
            sourceId = sourceId,
            originalSourceText = text,
            shippedText = text,
            sourceHash = sha256(text),
            contentHash = sha256(text),
        )
    }

    private fun learner(number: Int, book: Boolean, correct: Set<String>, steps: Set<String>) = V2LearnerView(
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
        completedStepIds = steps,
        correctItemIds = correct,
        bookAttestedUnits = if (book) setOf(number) else emptySet(),
        completedUnitNumbers = emptySet(),
    )

    private fun frozenFile(root: File, relative: String): File {
        return File(File(root, "catalog/sources/units-21-25"), relative).canonicalFile
    }

    private fun mediaWiki(text: String): Boolean {
        return listOf("'''", "''", "[[", "]]", "{{", "}}", "<ref", "</ref>", "{|", "|}").any { it in text }
    }

    private fun learnerFields(pack: V2CurriculumPack, units: IntRange): List<Pair<String, String>> {
        val fields = mutableListOf<Pair<String, String>>()
        pack.units.filter { it.number in units }.forEach { unit ->
            fields += unit.id to unit.topicSummary
            fields += unit.id to unit.mappingNote
            unit.sessions.forEach { session ->
                fields += session.id to session.title
                session.steps.forEach { step ->
                    fields += step.id to step.title
                    fields += step.id to step.body
                    step.bookDirection?.let { fields += step.id to it }
                    step.unavailableReason?.let { fields += step.id to it }
                }
            }
            unit.objectives.forEach { objective ->
                fields += objective.id to objective.title
            }
        }
        val exampleIds = pack.units.filter { it.number in units }.flatMap { unit -> unit.objectives.flatMap { it.exampleIds } }.toSet()
        pack.examples.filter { it.id in exampleIds }.forEach { example ->
            fields += example.id to example.display
            fields += example.id to example.note
        }
        val itemIds = pack.units.filter { it.number in units }.flatMap { unit ->
            unit.sessions.flatMap { session -> session.steps.flatMap { it.itemIds } } + unit.objectives.flatMap { it.checkItemIds }
        }.toSet()
        pack.items.filter { it.id in itemIds }.forEach { item ->
            fields += item.id to item.prompt
            item.promptLetter?.let { fields += item.id to it }
            fields += item.id to item.answer
            fields += item.id to item.feedback
            item.options.forEach { fields += item.id to it }
            item.distractorRationales.forEach { fields += item.id to it }
            item.assessment?.let { assessment ->
                fields += item.id to assessment.whyAnswerDemonstratesObjective
                assessment.distractorDifference.forEach { fields += item.id to it }
                assessment.contrastMembers.forEach { fields += item.id to it }
            }
        }
        pack.provenanceRecords.filter { it.unitNumber in units }.forEach { record ->
            fields += record.itemId to record.shippedText
        }
        pack.references.filter { it.introducedInUnit in units }.forEach { reference ->
            fields += reference.id to reference.title
            fields += reference.id to reference.summary
            fields += reference.id to reference.detail
        }
        return fields
    }

    private fun normalized(text: String) = text.replace("\u0301", "").replace("'", "")

    private fun sha256(text: String): String = sha256(text.toByteArray(Charsets.UTF_8))

    private fun sha256(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { byte -> "%02x".format(byte) }
    }

    private fun pack() = V2PackLoader.parse(File(repo(), "app/src/main/assets/content/v2-curriculum.json").readText())

    private fun repo(): File = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }
}
