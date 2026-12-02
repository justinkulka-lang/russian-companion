package dev.russiancompanion.v2

import dev.russiancompanion.v2.curriculum.ContentAuditSources
import dev.russiancompanion.v2.curriculum.V2CurriculumPack
import dev.russiancompanion.v2.curriculum.V2PackLoader
import dev.russiancompanion.v2.curriculum.V2Validator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SynthesisCoverageClosedTest {
    private val root = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }
    private val pack by lazy { V2PackLoader.parse(File(root, "app/src/main/assets/content/v2-curriculum.json").readText()) }
    private val registerCheck by lazy { pack.items.single { it.id == "u29-i-register-1" } }
    private val firstRegion by lazy { registerCheck.promptLetter!!.substringBefore(',') }

    @Test
    fun livePackValidates() {
        assertEquals(emptyList<String>(), V2Validator.validate(pack, root).errors)
    }

    @Test
    fun lateUnitRejectsRussianBackedOnlyBySynthesis() {
        assertError(withoutFrozenRegisterWitness(), "Unit 29 Russian text has no frozen provenance record: $firstRegion")
    }

    @Test
    fun secondaryAcceptedAnswerBindingRejectsASynthesisFieldOnACitedSource() {
        val item = pack.items.single { it.id == "u26-i-type-greeting" }
        val synthesis = pack.provenanceRecords.first { it.synthesis != null }.synthesis
        val records = pack.provenanceRecords.map { record ->
            if (record.sourceId == item.sourceId && record.objectiveId == item.objectiveId &&
                record.shippedText == item.answer
            ) record.copy(synthesis = synthesis) else record
        }
        assertError(
            pack.copy(provenanceRecords = records),
            "Typed item ${item.id} accepted answer has no admitted source binding from frozen provenance: ${item.answer}",
        )
    }

    @Test
    fun authoredEnglishHostRejectsRussianCoveredByAContentAuditSpan() {
        val audit = pack.provenanceRecords.single { it.itemId == "prov-ca-t19d-u29-register-teach-1" }
        assertEquals(ContentAuditSources.SOURCE_ID, audit.sourceId)
        assertTrue(V2Validator.containsWhole(audit.shippedText, firstRegion))
        assertError(
            withoutFrozenRegisterWitness(),
            "Russian text has no frozen source record in teaching body u29-register-teach-1: $firstRegion",
        )
    }

    @Test
    fun markedSentenceRejectsRussianCoveredByAContentAuditSpan() {
        val changed = registerCheck.copy(feedback = firstRegion, russianFacts = listOf(firstRegion))
        val fixture = withoutFrozenRegisterWitness().copy(
            items = pack.items.map { if (it.id == changed.id) changed else it },
        )
        assertError(
            fixture,
            "Russian text has no frozen source record: $firstRegion (marked sentence in unit 29, ${changed.id})",
        )
    }

    @Test
    fun statedApplicationStillNeedsFrozenCoverageForItsRussianCue() {
        val participantIds = registerCheck.assessment!!.relationParticipantIds
        val (cue, answer) = participantIds.take(2).map { id -> pack.provenanceRecords.single { it.itemId == id } }
        val distractors = participantIds.drop(2).map { id -> pack.provenanceRecords.single { it.itemId == id } }
        assertEquals("STATED_APPLICATION", V2Validator.classifyRelation(cue, answer, distractors))
        assertError(
            withoutFrozenRegisterWitness(),
            "Item ${registerCheck.id} contrast has Russian without frozen provenance: $firstRegion",
        )
    }

    private fun withoutFrozenRegisterWitness(): V2CurriculumPack = pack.copy(
        provenanceRecords = pack.provenanceRecords.filterNot { record ->
            record.unitNumber == 29 && V2Validator.isFrozenSourceRecord(pack, record) &&
                V2Validator.containsWhole(record.shippedText, firstRegion)
        },
    )

    private fun assertError(fixture: V2CurriculumPack, expected: String) {
        val errors = V2Validator.validate(fixture).errors
        assertTrue(errors.joinToString("\n"), expected in errors)
    }
}
