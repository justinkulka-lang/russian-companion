package dev.russiancompanion.v2

import dev.russiancompanion.v2.curriculum.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Unit27RemainingInstructionTest {
    @Test fun attestedSelectionGrantsAnApplicationOnlyToTheUnit27StressObjective() {
        val p = pack()
        val item = p.item("u27-i-stress-2")!!
        val records = p.provenanceRecords.associateBy { it.itemId }
        val participants = item.assessment!!.relationParticipantIds.map(records::getValue)
        val cue = participants.first()
        assertEquals("t19b attested selection", cue.transformation)
        assertEquals("STATED_APPLICATION", V2Validator.classifyRelation(cue, participants[1], participants.drop(2)))

        val otherObjective = participants.map { it.copy(objectiveId = "obj-u27-present-passive") }
        val otherUnit = participants.map { it.copy(unitNumber = 26) }
        for (outside in listOf(otherObjective, otherUnit)) {
            assertNotEquals("STATED_APPLICATION", V2Validator.classifyRelation(outside[0], outside[1], outside.drop(2)))
        }
    }

    @Test fun comprehensionSeparatesTheWriterFromAnUnspecifiedReaderBeforePractice() {
        val p = pack()
        val s = p.unit(27)!!.sessions.single { it.id == "u27-s-gap-comprehension" }
        val teaching = s.steps.takeWhile { it.kind != "GUIDED" }.filter { it.kind == "TEACH" }
        assertEquals("Both readings must be explained before the first guided choice", 2, teaching.size)
        val text = teaching.joinToString("\n") { it.body }
        // T19b (D75b): old teaching named Anna and a table. The live reading is the frozen Ivan sentence and the book.
        assertTrue(text.contains("Ivan is the writer"))
        assertTrue(text.contains("does not name the reader"))
        assertTrue(text.contains("the book had been read"))
        assertTrue(p.item("u27-i-comp-2")!!.feedback.contains("does not identify that reader"))
    }

    @Test fun optionalPresentTeachingDistinguishesFiniteInfinitiveAndPassiveMeanings() {
        val p = pack()
        val s = p.unit(27)!!.sessions.single { it.id == "u27-s-present-passive" }
        val teaching = s.steps.takeWhile { it.kind != "GUIDED" }.filter { it.kind == "TEACH" }
        assertEquals("Optional study must also teach both cards before practice", 2, teaching.size)
        val text = teaching.joinToString("\n") { it.body }
        assertTrue(text.contains("first-person plural present-tense form"))
        assertTrue(text.contains("not itself a participle"))
        assertTrue(text.contains("does not by itself name a we subject"))
        // T19b (D75b): old "does not establish" / "retained accents". The live card names the limit without those phrases.
        assertTrue(text.contains("does not name every infinitive that permits a present passive"))
        assertTrue(text.contains("accents on these present passive forms are on the third syllable"))
        for (id in listOf("u27-g-present-passive-0", "u27-i-present-passive-1", "u27-i-present-passive-2")) {
            val item = p.item(id)!!
            assertFalse("The learner must interpret meaning rather than a source's layout", item.prompt.contains("parenthetical") || item.prompt.contains("admitted"))
            assertTrue(item.feedback.contains(item.answer))
            for (option in item.options) assertTrue("Untaught option $option", text.contains(option))
        }
    }

    @Test fun remediationRestoresEveryCardAndExampleWithoutMakingOptionalStudyRequired() {
        val p = pack()
        val unit = p.unit(27)!!
        for (id in listOf("u27-s-gap-comprehension", "u27-s-present-passive")) {
            val s = unit.sessions.single { it.id == id }
            val teaching = s.steps.filter { it.kind == "TEACH" }
            val remediation = s.steps.single { it.kind == "REMEDIATE" }
            assertEquals(teaching.joinToString("\n\n") { it.body }, remediation.body)
            assertEquals(teaching.flatMap { it.exampleIds }.distinct(), remediation.exampleIds)
            assertEquals(2, remediation.exampleIds.size)
        }
        assertFalse(unit.objectives.single { it.id == "obj-u27-present-passive" }.gating)
        assertTrue(unit.objectives.single { it.id == "obj-u27-comprehension" }.gating)
        // AF-1b / FS05: the English policy item is replaced by an independent first-syllable check.
        assertNull(p.item("u27-i-stress-4"))
        assertEquals(listOf("u27-i-stress-2", "u27-i-stress-3", "u27-i-stress-first"), unit.objectives.single { it.id == "obj-u27-stress" }.checkItemIds)
        assertEquals("DEVELOPMENT", unit.installState)
        assertEquals("CONTENT_COMPLETE_REVIEW_PENDING", unit.readiness)
    }

    @Test fun pendingInstructionHasBoundProvenanceAndTheProductionValidatorAcceptsIt() {
        val p = pack()
        val records = p.provenanceRecords.filter { it.itemId.startsWith("prov-ca-u27-remaining-") }
        assertEquals(11, records.size) // T19f D78a: retired unused research-note CA rows whose shipped text left the pack; old -> new 13 -> 11
        records.forEach { assertContentAuditResearch(it) }
        assertTrue(p.provenanceRecords.any { it.itemId.startsWith("prov-ca-t19f-") && it.unitNumber == 27 })
        val result = V2Validator.validate(p)
        assertTrue(result.errors.joinToString("\n"), result.ok)
    }

    @Test fun stressLessonRemediationAndBinderCompareTheThreeAssessedForms() {
        val p = pack()
        val unit = p.unit(27)!!
        val check = p.step("u27-stress-check")!!.second
        val teach = p.step("u27-stress-teach-1")!!.second
        val assessed = check.itemIds.map { p.item(it)!!.answer }.toSet()
        assertEquals(assessed, teach.exampleIds.map { p.example(it)!!.display }.toSet())
        val remediation = p.step(check.remediationStepId!!)!!.second
        assertEquals(teach.exampleIds, remediation.exampleIds)
        assertEquals(listOf(teach.body, p.step("u27-stress-teach-2")!!.second.body).joinToString("\n\n"), remediation.body)
        assertTrue("ref-ca-participles" in check.referenceIds)
        val model = unit.binderTask!!.modelAnswer!!
        assertTrue(model.contains(p.example("ex-u27-passive-0")!!.note))
        assertTrue(model.contains(p.item("u27-i-type-written")!!.answer))
        assertTrue(model.contains(p.item("u27-i-type-read")!!.answer))
    }

    @Test fun mutableApplicationMetadataCannotRebindTheAlreadyReadCheckToTheWritingCue() {
        // T19b (D75b): old mutated the content-audit synthesis on the live comprehension capability.
        // The live claim is the frozen Ivan sentence. The Anna reading stays in the historical fixture.
        val p = pack()
        val cap = p.sourceCapabilities.single { it.id == "cap-obj-u27-comprehension" }
        assertEquals("src-wikipedia-russian-grammar-1369617627", cap.sourceId)
        assertFalse(cap.sourceRecordId.startsWith("phase3:"))
        val root = if (File("src/test/resources").isDirectory) File(".") else File("app")
        val historical = java.util.zip.GZIPInputStream(java.io.FileInputStream(File(root, "src/test/resources/unit27-historical-probes.json.gz"))).use { stream ->
            stream.readBytes().toString(Charsets.UTF_8)
        }
        assertTrue(historical.contains("Anna is still reading aloud"))
        assertFalse(p.item("u27-i-comp-3")!!.options.contains("Anna is still reading aloud"))
    }

    private fun hash(text: String): String = java.security.MessageDigest.getInstance("SHA-256")
        .digest(text.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it.toInt() and 255) }

    private fun pack(): V2CurriculumPack = V2PackLoader.parse(
        (System.getProperty("unit27.remaining.baseline")?.let(::File)
            ?: File(if (File("app").isDirectory) "." else "..", "app/src/main/assets/content/v2-curriculum.json")).readText(),
    )
}
