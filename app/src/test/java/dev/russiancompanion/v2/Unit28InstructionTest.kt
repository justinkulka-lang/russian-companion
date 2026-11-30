package dev.russiancompanion.v2

import dev.russiancompanion.v2.curriculum.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Unit28InstructionTest {
    @Test fun timingIsRelativeAndEachExampleHasASharedActor() {
        val p = pack()
        val imperfective = lesson(p, "u28-s-imperfective-adverb")
        // T19c (D77c): reading and smiling -> the overlap of reading and resting.
        assertTrue(imperfective.contains("reading takes place during the rest"))
        assertTrue(imperfective.contains("Павел Сергеич Вязовский"))
        val perfective = lesson(p, "u28-s-perfective-adverb")
        // T19c (D77c): writing and sending -> hearing before a future acceptance.
        assertTrue(perfective.contains("hear the proposal before deciding to accept it"))
        assertTrue(perfective.contains("The speaker is the one expressing hope"))
        assertTrue(perfective.contains("main action is still in the future"))
    }

    @Test fun passageInstructionPrecedesPracticeAndDistinguishesEpisodes() {
        val p = pack()
        val s = p.unit(28)!!.sessions.single { it.id == "u28-s-readings" }
        assertEquals(2, s.steps.takeWhile { it.kind != "GUIDED" }.count { it.kind == "TEACH" })
        val text = lesson(p, s.id)
        assertTrue(text.contains("what he does during the rest"))
        assertTrue(text.contains("стоит, сложа руки"))
        assertTrue(text.contains("The arms are folded while the person stands"))
        for (id in listOf("u28-g-readings-0", "u28-i-readings-1", "u28-i-readings-2")) {
            val item = p.item(id)!!
            assertFalse(item.prompt.contains("admitted"))
            assertFalse(item.feedback.contains("admitted"))
        }
    }

    @Test fun remediationRestoresAllCardsAndThePreviouslyOmittedThirdExample() {
        val u = pack().unit(28)!!
        for (s in u.sessions.filter { it.id in listOf("u28-s-imperfective-adverb", "u28-s-perfective-adverb", "u28-s-readings") }) {
            val teaching = s.steps.filter { it.kind == "TEACH" }
            val remediation = s.steps.single { it.kind == "REMEDIATE" }
            assertEquals(teaching.joinToString("\n\n") { it.body }, remediation.body)
            assertEquals(teaching.flatMap { it.exampleIds }.distinct(), remediation.exampleIds)
        }
        assertEquals("DEVELOPMENT", u.installState)
        assertEquals("CONTENT_COMPLETE_REVIEW_PENDING", u.readiness)
    }

    @Test fun newPendingProvenanceAndFullProductionValidationRemainValid() {
        val p = pack()
        // T19c (D78a): historical research wording -> new frozen-evidence coverage.
        val records = p.provenanceRecords.filter { it.itemId.startsWith("prov-ca-t19c-") }
        assertTrue(records.isNotEmpty())
        assertTrue(records.all { V2Validator.isFrozenSourceRecord(p, it) })
        val result = V2Validator.validate(p)
        assertTrue(result.errors.joinToString("\n"), result.ok)
    }

    @Test fun mutableMetadataCannotDropTheMainClauseFromAContextualCue() {
        val p = pack()
        for (objective in listOf("obj-u28-imperfective-adverb", "obj-u28-perfective-adverb")) {
            val cap = p.sourceCapabilities.single { it.id == "cap-$objective" }
            val items = p.items.filter { it.objectiveId == objective }
            val oldCue = requireNotNull(items.first().promptLetter)
            val bareCue = oldCue.substringBefore(" ")
            val cueIds = items.map { it.assessment!!.relationParticipantIds.first() }.toSet()
            val records = p.provenanceRecords.map { r ->
                if (r.sourceRecordId != cap.sourceRecordId || r.sourceHash != cap.sourceHash) r
                else {
                    val text = if (r.itemId in cueIds) bareCue else r.shippedText
                    r.copy(shippedText = text, contentHash = hash(text))
                }
            }
            val forged = p.copy(items = p.items.map { if (it.objectiveId == objective) it.copy(promptLetter = bareCue) else it }, provenanceRecords = records)
            assertEquals(cap.exactSpan, forged.sourceCapabilities.single { it.id == cap.id }.exactSpan)
            assertTrue("The hashed full sentence must bind the timing and shared-subject application: $objective",
                !V2ContentChecks.matches(forged, "unit28-timing"))
        }
    }

    @Test fun allRecallKeysAreTaughtBeforeTheChecksAndCitedVerbatim() {
        val p = pack()
        val unit = p.unit(28)!!
        val (summaries, signals) = V2AssessmentDiagnostics.audit(p)
        val summary = summaries.single { it.unit == unit.number }
        // T19c (D77c): 6 -> 20 checked, 0 -> 14 typed.
        assertEquals(20, summary.checkedItems)
        assertEquals(20, summary.requiredChecks)
        assertEquals(14, summary.typedRequiredChecks)
        val unitSignals = signals.filter { it.unit == unit.number && it.rule.startsWith("A2_24_") }
        assertTrue(unitSignals.toString(), unitSignals.isEmpty())
        val lint = V2DesignDiagnostics.audit(p).signals.filter { it.unit == unit.number && it.rule.startsWith("LEARNER_") }
        assertTrue(lint.toString(), lint.isEmpty())

        val session = unit.sessions.single { it.id == "u28-s-recall-checks" }
        val taught = p.step("u28-st-teach-recall")!!.second.body
        assertTrue(unit.sessions.indexOf(p.step("u28-st-teach-recall")!!.first) < unit.sessions.indexOf(session))
        val items = session.steps.single().itemIds.map { p.item(it)!! }
        assertEquals(listOf("думая", "учась", "сказав", "научившись", "войдя", "читая",
            "устав", "устав писать", "ложился", "ложился на\u00a0диван", "отдыхал", "отдыхал читая",
            "стоит", "сложа руки"), items.map { it.answer })
        assertTrue(items.all { item ->
            val key = item.answer
            key in taught && key !in item.prompt && key !in item.promptLetter.orEmpty() &&
                key !in session.steps.single().body && item.typedAnswerKey!!.acceptedAnswers == listOf(key) &&
                V2Validator.typedKeyCitationErrors(p, item).isEmpty()
        })
    }

    private fun hash(text: String) = java.security.MessageDigest.getInstance("SHA-256")
        .digest(text.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it.toInt() and 255) }

    private fun lesson(p: V2CurriculumPack, id: String) = p.unit(28)!!.sessions.single { it.id == id }
        .steps.filter { it.kind == "TEACH" }.joinToString("\n") { it.body }
    private fun pack() = V2PackLoader.parse(File(if (File("app").isDirectory) "." else "..", "app/src/main/assets/content/v2-curriculum.json").readText())
}
