package dev.russiancompanion.v2

import dev.russiancompanion.v2.curriculum.BatchARemainingSources
import dev.russiancompanion.v2.curriculum.Phase2Sources
import dev.russiancompanion.v2.curriculum.V2CurriculumPack
import dev.russiancompanion.v2.curriculum.V2LearnerView
import dev.russiancompanion.v2.curriculum.V2PackLoader
import dev.russiancompanion.v2.curriculum.V2SourceCapability
import dev.russiancompanion.v2.curriculum.V2StartingPoint
import dev.russiancompanion.v2.curriculum.V2Validator
import dev.russiancompanion.v2.curriculum.advancementDecision
import dev.russiancompanion.v2.curriculum.ordinaryUnitRequirements
import dev.russiancompanion.v2.curriculum.unit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.security.MessageDigest

/**
 * Phase 2 ships two bounded claims and keeps the retired broad claims closed.
 * A wrong identity, a cloned check, or a readiness edit does not clear them.
 */
class Phase2BoundedClaimsTest {
    @Test
    fun liveClaimsResolveOnlyTheBoundedSynthesis() {
        val pack = pack()
        assertTrue(V2Validator.validate(pack).errors.joinToString("\n"), V2Validator.validate(pack).ok)
        assertEquals(
            emptySet<String>(),
            unresolved(pack, 7),
        )
        assertEquals(emptySet<String>(), unresolved(pack, 23))
        assertEquals(emptySet<String>(), unresolved(pack, 25))
        assertEquals(emptySet<String>(), unresolved(pack, 26))
        assertEquals(emptySet<String>(), unresolved(pack, 27))
        assertEquals(emptySet<String>(), unresolved(pack, 29))
        assertEquals(emptySet<String>(), unresolved(pack, 30))
        listOf(7, 23, 25).forEach { number ->
            val unit = pack.unit(number)!!
            assertEquals("CONTENT_COMPLETE_REVIEW_PENDING", unit.readiness)
            assertEquals("DEVELOPMENT", unit.installState)
            assertEquals("PENDING_CURRICULUM_REVIEWER", unit.mappingStatus)
            val ordinary = ordinaryUnitRequirements(pack, unit, learner(unit))
            assertTrue(ordinary.remaining.joinToString("\n"), ordinary.allowed)
            assertAssignedReviewStillRequired(pack, unit)
        }
        assertTrue(pack.sourceCapabilities.none { it.supportedClaim == "adverb-paradigm" })
        assertTrue(pack.sourceCapabilities.none { it.supportedClaim == "productive-diminutive" })
        assertTrue(pack.unit(25)!!.objectives.none { it.id == "obj-u25-productive-formation" })
        // T18c-1 (D57a, D58b): a live completion capability and records -> neither is shipped.
        assertFalse(pack.sourceCapabilities.any { it.unitNumber == 23 && it.supportedClaim == "completion-over-period" })
        assertFalse(pack.provenanceRecords.any { it.objectiveId == "obj-u23-completion" })
        val completionFixture = withRetiredUnit23Completion(pack)
        Phase2Sources.ADMISSIONS.forEach { admission ->
            // T18c-1 (D57a, D58b): live completion records -> metadata assertions on the planted records.
            val target = if (admission == Phase2Sources.COMPLETION) completionFixture else pack
            val records = target.provenanceRecords.filter { it.sourceRecordId == admission.recordId }
            assertTrue(records.isNotEmpty())
            records.forEach { record ->
                val synthesis = record.synthesis!!
                assertEquals(Phase2Sources.SOURCE_ID, record.sourceId)
                assertEquals(Phase2Sources.REVISION, record.sourceRevision)
                assertEquals(Phase2Sources.DATE, synthesis.sourceDateOrVersion)
                assertEquals(admission.binding, synthesis.objectiveOrClaimBinding)
                assertTrue(synthesis.bibliography.isNotBlank())
                assertTrue(synthesis.authorshipDeclaration.contains("original research synthesis"))
                assertEquals("", synthesis.finalAudit.artifactIdentity)
                assertEquals("", synthesis.finalAudit.disposition)
                assertTrue(synthesis.applications.isNotEmpty())
            }
        }
        assertFalse(File(repo(), "audit/final-curriculum-audit").exists())
    }

    @Test
    fun identitySpanAndRelabelMutationsStayClosed() {
        val current = pack()
        val completionFixture = withRetiredUnit23Completion(current)
        // T18e (D64, D65): also exercise identity and relabel mutations on the frozen Unit 25 admission.
        (Phase2Sources.ADMISSIONS + Phase2Sources.NAME_FORM).forEach { admission ->
            // T18c-1 (D57a, D58b): live synthesis identity mutations -> baseline fixture for completion.
            val completion = admission == Phase2Sources.COMPLETION
            val pack = if (completion) completionFixture else current
            val live = pack.sourceCapabilities.single { it.supportedClaim == admission.claim }
            listOf(
                live.copy(id = "cap-phase2-source", sourceId = "src-openrussian-50e210c4"),
                live.copy(id = "cap-phase2-revision", sourceRevision = "1"),
                live.copy(id = "cap-phase2-record", sourceRecordId = "other-record"),
                live.copy(id = "cap-phase2-hash", sourceHash = "0".repeat(64)),
                live.copy(id = "cap-phase2-span", exactSpan = "altered text that is not the frozen span"),
                live.copy(id = "cap-phase2-unit", unitNumber = if (live.unitNumber == 7) 8 else 7),
                live.copy(id = "cap-phase2-objective", objectiveId = "obj-u1-alphabet"),
                live.copy(id = "cap-phase2-claim", supportedClaim = "register"),
            ).forEach { broken ->
                val replaced = replace(pack, live.id, broken)
                val errors = V2Validator.validate(replaced).errors.joinToString("\n")
                assertTrue(broken.id + "\n" + errors, errors.contains("no independent") || errors.contains("wrong unit or objective") || errors.contains("revision does not match") || errors.contains("span is not in the frozen record") || errors.contains("does not clear") || errors.contains("Source capability ${broken.id} corrected intake"))
                assertTrue(broken.id, unresolved(replaced, admission.unitNumber).contains(admission.claim) || broken.supportedClaim != admission.claim || broken.unitNumber != admission.unitNumber)
            }
            val dictionary = live.copy(
                id = "cap-phase2-dictionary",
                sourceId = "src-openrussian-50e210c4",
                sourceRecordId = "dictionary-row",
                exactSpan = "dictionary row",
            )
            assertTrue(errors(replace(pack, live.id, dictionary)).contains("a dictionary row does not clear ${admission.claim}"))
            val book = live.copy(id = "cap-phase2-book", exactSpan = "Self-attest only after the Lesson work in your copy.")
            val bookErrors = errors(replace(pack, live.id, book))
            assertTrue(bookErrors, bookErrors.contains("book self-attestation does not clear ${admission.claim}") || bookErrors.contains("Source capability ${book.id} corrected intake"))
            assertTrue(bookErrors, bookErrors.contains("span is not in the frozen record") || bookErrors.contains("Source capability ${book.id} corrected intake"))
            assertTrue(unresolved(replace(pack, live.id, book), admission.unitNumber).contains(admission.claim))
            val keywordSpan = "${admission.claim} co-occurrence"
            // T18de (D65, D67): for the frozen name-form claim, forge the record on its real source and revision.
            // The exact admission must reject the invented record even with a resolving source, rights and objective.
            val frozenNameForm = admission == Phase2Sources.NAME_FORM
            val keyword = live.copy(
                id = "cap-phase2-keyword",
                sourceId = if (frozenNameForm) live.sourceId else "src-phase2-keyword",
                sourceRevision = if (frozenNameForm) live.sourceRevision else "keyword",
                sourceRecordId = "keyword:${admission.claim}",
                sourceHash = sha256(keywordSpan),
                exactSpan = keywordSpan,
            )
            val keywordHost = pack.provenanceRecords.first {
                it.sourceRecordId == admission.recordId &&
                    (!frozenNameForm || (it.objectiveId == live.objectiveId && it.sourceHash == live.sourceHash))
            }.copy(
                itemId = "prov-${keyword.id}",
                sourceId = keyword.sourceId,
                sourceRevision = keyword.sourceRevision,
                sourceRecordId = keyword.sourceRecordId,
                sourceHash = keyword.sourceHash,
                originalSourceText = keywordSpan,
                shippedText = keywordSpan,
                contentHash = sha256(keywordSpan),
                licenseId = "CC BY-SA 4.0",
            )
            val keywordPack = replace(pack, live.id, keyword).copy(
                provenanceRecords = pack.provenanceRecords + keywordHost,
            )
            val keywordErrors = errors(keywordPack)
            assertTrue(keywordErrors, keywordErrors.contains("keyword or co-occurrence evidence does not clear ${admission.claim}"))
            assertTrue(keywordErrors, keywordErrors.contains("Source capability ${keyword.id} has no independent ${admission.claim} admission"))
            if (frozenNameForm) {
                assertFalse(keywordErrors, keywordErrors.contains("attached to the wrong unit or objective"))
                assertFalse(keywordErrors, keywordErrors.contains("source does not resolve"))
                assertFalse(keywordErrors, keywordErrors.contains("rights do not resolve"))
                assertTrue(unresolved(keywordPack, 25).contains(admission.claim))
            }
            val stamped = pack.copy(
                provenanceRecords = pack.provenanceRecords.map { it.copy(reviewStatus = "APPROVED") },
                admissions = pack.admissions.copy(penguinProseAssets = 3, generatedRussianWords = 2),
            )
            // T18c-1 (D57a, D58b): stamped legacy completion resolved -> stamped fixture still lacks a frozen admission.
            assertEquals(completion, unresolved(stamped, admission.unitNumber).contains(admission.claim))
            if (completion) {
                val admissionError = "Source capability ${live.id} has no independent ${admission.claim} admission"
                assertTrue(errors(stamped), errors(stamped).contains(admissionError))
            }
            val removed = pack.copy(sourceCapabilities = pack.sourceCapabilities.filter { it.id != live.id })
            val flipped = removed.copy(
                units = removed.units.map { unit ->
                    if (unit.number == admission.unitNumber) unit.copy(readiness = "CONTENT_COMPLETE_REVIEW_PENDING") else unit
                },
            )
            assertTrue(unresolved(flipped, admission.unitNumber).contains(admission.claim))
            // T18c-1 (D57a, D59): completion requirement retired; assertion inverted, old -> new
            if (completion) {
                val currentUnit = current.unit(23)!!
                assertFalse(currentUnit.objectives.any { it.id == "obj-u23-completion" })
                assertFalse(current.sourceCapabilities.any { it.id == "cap-u23-completion-over-period" })
                assertFalse(V2Validator.contentCompletenessErrors(current, currentUnit).any { it.contains("completion-over-period") })
            } else {
                assertTrue(errors(flipped), V2Validator.contentCompletenessErrors(flipped, flipped.unit(admission.unitNumber)!!).isNotEmpty())
            }
            val decision = advancementDecision(flipped, flipped.unit(admission.unitNumber)!!, learner(flipped.unit(admission.unitNumber)!!))
            assertFalse(decision.allowed)
        }

        val pack = current
        val invariance = pack.provenanceRecords.first {
            it.objectiveId == "obj-u7-adverb-invariance" && it.originalSourceText == BatchARemainingSources.INVARIANCE_SPAN
        }
        val manner = pack.sourceCapabilities.single { it.supportedClaim == "bounded-manner-adverb-formation" }
        val relabeledManner = replace(
            retarget(pack, invariance.originalSourceText, manner.objectiveId),
            manner.id,
            manner.copy(sourceId = invariance.sourceId, sourceRevision = invariance.sourceRevision,
                sourceRecordId = invariance.sourceRecordId, sourceHash = invariance.sourceHash,
                exactSpan = invariance.originalSourceText),
        )
        val mannerErrors = errors(relabeledManner)
        assertTrue(mannerErrors, mannerErrors.contains("bounded adverb evidence does not clear bounded-manner-adverb-formation"))
        assertTrue(unresolved(relabeledManner, 7).contains("bounded-manner-adverb-formation"))

        val classification = pack.sourceCapabilities.single { it.supportedClaim == "diminutive-form-classification" }
        val nameForm = pack.sourceCapabilities.single { it.supportedClaim == "documented-name-form" }
        val relabeledName = replace(
            retarget(pack, classification.exactSpan, nameForm.objectiveId),
            nameForm.id,
            classification.copy(id = nameForm.id, objectiveId = nameForm.objectiveId, supportedClaim = nameForm.supportedClaim),
        )
        val nameErrors = errors(relabeledName)
        assertTrue(nameErrors, nameErrors.contains("bounded diminutive recognition does not clear documented-name-form"))
        assertTrue(unresolved(relabeledName, 25).contains("documented-name-form"))

        val duration = pack.sourceCapabilities.single { it.supportedClaim == "elapsed-time-duration" }
        // T18c-1 (D57a, D58b): live completion relabel target -> planted baseline objective.
        val completion = completionFixture.sourceCapabilities.single { it.supportedClaim == "completion-over-period" }
        val relabeledDuration = replace(
            retarget(completionFixture, duration.exactSpan, completion.objectiveId),
            completion.id,
            duration.copy(id = completion.id, objectiveId = completion.objectiveId, supportedClaim = completion.supportedClaim),
        )
        val durationErrors = errors(relabeledDuration)
        assertTrue(durationErrors, durationErrors.contains("duration evidence does not clear completion-over-period"))
        assertTrue(unresolved(relabeledDuration, 23).contains("completion-over-period"))
    }

    @Test
    fun duplicateChecksMissingChainAndLayoutRecallDoNotClearTheClaim() {
        val pack = pack()
        val duplicated = pack.copy(items = pack.items.map { item ->
            if (item.id == "u7-i-manner-2") pack.items.first { it.id == "u7-i-manner-3" }.copy(id = item.id) else item
        })
        val duplicateErrors = errors(duplicated)
        assertTrue(duplicateErrors, duplicateErrors.contains("duplicate assessment checks do not clear bounded-manner-adverb-formation") || duplicateErrors.contains("duplicates its independent check"))
        assertTrue(unresolved(duplicated, 7).contains("bounded-manner-adverb-formation"))

        // T18c-1 (D57a, D58b): live layout and distractor mutations -> planted baseline completion items.
        val completionFixture = withRetiredUnit23Completion(pack)
        val controlErrors = errors(completionFixture)
        assertFalse(controlErrors, controlErrors.contains("label or source-layout recall does not clear completion-over-period"))
        assertFalse(controlErrors, controlErrors.contains("distractor does not explain aspect and construction"))
        val layout = completionFixture.copy(items = completionFixture.items.map { item ->
            if (item.id == "u23-i-completion-1") item.copy(prompt = "Which admitted line label is written beside the shown form?") else item
        })
        val layoutErrors = errors(layout)
        assertTrue(layoutErrors, layoutErrors.contains("label or source-layout recall does not clear completion-over-period"))
        assertTrue(unresolved(layout, 23).contains("completion-over-period"))

        val thinDistractor = completionFixture.copy(items = completionFixture.items.map { item ->
            if (item.id != "u23-i-completion-1") {
                item
            } else {
                item.copy(distractorRationales = item.distractorRationales.map { if (it.isBlank()) it else "The other sentence uses a different verb." })
            }
        })
        val thinErrors = errors(thinDistractor)
        assertTrue(thinErrors, thinErrors.contains("distractor does not explain aspect and construction"))
        assertTrue(unresolved(thinDistractor, 23).contains("completion-over-period"))

        listOf(
            "instructionStepIds" to "missing instruction",
            "practiceStepIds" to "missing guided practice",
            "checkItemIds" to "missing independent check",
            "remediationStepIds" to "missing remediation",
        ).forEach { (field, message) ->
            val stripped = pack.copy(units = pack.units.map { unit ->
                if (unit.number != 25) {
                    unit
                } else {
                    unit.copy(objectives = unit.objectives.map { objective ->
                        if (objective.id != "obj-u25-documented-name-form") {
                            objective
                        } else when (field) {
                            "instructionStepIds" -> objective.copy(instructionStepIds = emptyList())
                            "practiceStepIds" -> objective.copy(practiceStepIds = emptyList())
                            "checkItemIds" -> objective.copy(checkItemIds = emptyList())
                            else -> objective.copy(remediationStepIds = emptyList())
                        }
                    })
                }
            })
            val found = errors(stripped)
            assertTrue(field + "\n" + found, found.contains(message))
            assertTrue(unresolved(stripped, 25).contains("documented-name-form"))
        }

        val silent = pack.copy(items = pack.items.map { item ->
            if (item.id == "u25-i-name-form-1") item.copy(feedback = "") else item
        })
        val silentErrors = errors(silent)
        assertTrue(silentErrors, silentErrors.contains("missing feedback"))
        assertTrue(unresolved(silent, 25).contains("documented-name-form"))
    }

    @Test
    fun sashkaStaysDismissiveAndNameReadingsCannotBeSwapped() {
        val pack = pack()
        val unit = pack.unit(25)!!
        assertEquals("CONTENT_COMPLETE_REVIEW_PENDING", unit.readiness)
        assertEquals("DEVELOPMENT", unit.installState)
        assertTrue(V2Validator.contentCompletenessErrors(pack, unit).joinToString("\n"), V2Validator.contentCompletenessErrors(pack, unit).isEmpty())
        assertFalse(unresolved(pack, 25).contains("documented-name-form"))
        assertTrue(ordinaryUnitRequirements(pack, unit, learner(unit)).allowed)
        assertAssignedReviewStillRequired(pack, unit)
        assertTrue(pack.sourceCapabilities.none { it.supportedClaim == "productive-diminutive" })
        assertTrue(pack.unit(25)!!.objectives.none { it.id == "obj-u25-productive-formation" })
        val governed = pack.provenanceRecords.single { it.itemId == "prov-ex-u25-nickname-rule-2-en" }
        assertEquals("\u043e\u0442\u0442\u0435\u043d\u043e\u043a \u043f\u0440\u0435\u043d\u0435\u0431\u0440\u0435\u0436\u0435\u043d\u0438\u044f", governed.shippedText)
        val sashka = pack.items.single { it.id == "u25-i-name-form-2" }
        val mashenka = pack.items.single { it.id == "u25-i-name-form-1" }
        val maryunya = pack.items.single { it.id == "u25-g-name-form-1" }
        // T18e (D64, D65): English synthesis applications -> frozen L:284–286 applications.
        val marusya = pack.items.single { it.id == "u25-i-name-form-base" }
        assertTrue(pack.items.none { it.id == "u25-i-name-form-3" })
        assertEquals("\u0421\u0430\u0448\u043a\u0430", sashka.promptLetter)
        assertEquals(governed.shippedText, sashka.answer)
        assertTrue(sashka.feedback.contains(sashka.answer))
        assertEquals("от краткой формы", mashenka.answer)
        assertEquals("от полной формы имени", maryunya.answer)
        assertEquals("Маруся", marusya.promptLetter)
        assertEquals("Мария", marusya.answer)
        assertEquals(setOf(sashka.answer, mashenka.answer, maryunya.answer, marusya.answer).size, 4)
        val source = File(repo(), "catalog/sources/units-21-25/supplemental/lichnoe-imya-154915954.txt")
            .readLines().slice(283..285).joinToString("\n")
        val records = pack.provenanceRecords.associateBy { it.itemId }
        for (item in listOf(sashka, mashenka, maryunya, marusya)) {
            val assessment = item.assessment!!
            assertEquals("STATED_APPLICATION", assessment.relationKind)
            val participants = assessment.relationParticipantIds.map(records::getValue)
            for (record in participants) {
                assertEquals(source, record.originalSourceText)
                assertTrue(V2Validator.isFrozenSourceRecord(pack, record))
            }
            assertEquals("STATED_APPLICATION", V2Validator.classifyRelation(participants[0], participants[1], participants.drop(2)))
        }
        assertEquals(governed.shippedText, pack.examples.single { it.id == "ex-u25-name-form-1" }.note)

        val familiar = replaceNameAnswer(pack, "u25-i-name-form-2", "documented familiar short-form coloring")
        val familiarErrors = errors(familiar)
        assertFalse(V2Validator.featureValid(familiar, familiar.items.single { it.id == sashka.id }))
        assertTrue(familiarErrors, familiarErrors.contains("conflicting governed descriptions"))
        assertTrue(unresolved(familiar, 25).contains("documented-name-form"))
        assertFalse(advancementDecision(familiar, familiar.unit(25)!!, learner(familiar.unit(25)!!)).allowed)
        assertFalse(ordinaryUnitRequirements(familiar, familiar.unit(25)!!, learner(familiar.unit(25)!!)).allowed)

        val silentFeedback = replaceNameAnswer(pack, "u25-i-name-form-2", sashka.answer, feedback = "This reading is conventional.")
        assertTrue(errors(silentFeedback), errors(silentFeedback).contains("feedback does not agree with the keyed answer"))

        val swapped = replaceNameAnswer(pack, "u25-i-name-form-2", mashenka.answer)
        val swappedErrors = errors(swapped)
        assertTrue(swappedErrors, swappedErrors.contains("conflicting governed descriptions"))
        assertTrue(unresolved(swapped, 25).contains("documented-name-form"))
        val swappedWithMaryunya = replaceNameAnswer(pack, "u25-i-name-form-2", maryunya.answer)
        assertTrue(errors(swappedWithMaryunya), errors(swappedWithMaryunya).contains("conflicting governed descriptions"))

        // T18e (D64, D65): the retired dictionary-policy probe -> wrong attested base must fail.
        val wrongBase = replaceNameAnswer(pack, marusya.id, marusya.options[1])
        val wrongBaseErrors = errors(wrongBase)
        assertTrue(wrongBaseErrors, wrongBaseErrors.contains("conflicting governed descriptions"))
        assertTrue(unresolved(wrongBase, 25).contains("documented-name-form"))
    }

    private fun replaceNameAnswer(
        pack: V2CurriculumPack,
        itemId: String,
        answer: String,
        feedback: String? = null,
    ): V2CurriculumPack {
        return pack.copy(items = pack.items.map { item ->
            if (item.id != itemId) {
                item
            } else {
                item.copy(
                    answer = answer,
                    feedback = feedback ?: item.feedback,
                )
            }
        })
    }

    private fun retarget(pack: V2CurriculumPack, span: String, objectiveId: String): V2CurriculumPack =
        pack.copy(provenanceRecords = pack.provenanceRecords.map { record ->
            if (record.originalSourceText == span) record.copy(objectiveId = objectiveId) else record
        })

    private fun replace(pack: V2CurriculumPack, id: String, capability: V2SourceCapability): V2CurriculumPack =
        pack.copy(sourceCapabilities = pack.sourceCapabilities.filter { it.id != id } + capability)

    private fun errors(pack: V2CurriculumPack): String = V2Validator.validate(pack).errors.joinToString("\n")

    private fun unresolved(pack: V2CurriculumPack, number: Int): Set<String> =
        V2Validator.unresolvedRequiredSourceCapabilities(pack, number).map { it.claim }.toSet()

    /** Unit-local synthetic evidence has no assigned earlier-objective review. */
    private fun assertAssignedReviewStillRequired(pack: V2CurriculumPack, unit: dev.russiancompanion.v2.curriculum.V2Unit) {
        val decision = advancementDecision(pack, unit, learner(unit))
        assertFalse(decision.allowed)
        assertEquals(listOf("Complete the assigned earlier-objective review"), decision.remaining)
    }

    private fun learner(unit: dev.russiancompanion.v2.curriculum.V2Unit) = V2LearnerView(
        onboardingCompleted = true,
        currentUnitNumber = unit.number,
        startingPoint = V2StartingPoint.NEW_TO_CYRILLIC,
        hasPenguin = true,
        hasAnki = false,
        hasBinder = false,
        hasTutor = false,
        dailyMinutes = 25,
        transliterationEnabled = true,
        currentSessionId = null,
        currentStepIndex = 0,
        completedStepIds = unit.sessions.flatMap { it.steps }.map { it.id }.toSet(),
        correctItemIds = (
            unit.objectives.flatMap { it.checkItemIds } +
                unit.sessions.flatMap { it.steps }.flatMap { it.itemIds }
            ).toSet(),
        bookAttestedUnits = setOf(unit.number),
        completedUnitNumbers = emptySet(),
    )

    private fun pack() = V2PackLoader.parse(File(repo(), "app/src/main/assets/content/v2-curriculum.json").readText())

    private fun repo(): File = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }

    private fun sha256(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
