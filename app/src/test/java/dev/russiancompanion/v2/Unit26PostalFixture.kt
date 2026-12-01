package dev.russiancompanion.v2

import dev.russiancompanion.v2.curriculum.Unit26PostalNotation
import dev.russiancompanion.v2.curriculum.V2CurriculumPack
import dev.russiancompanion.v2.curriculum.V2PackLoader
import dev.russiancompanion.v2.curriculum.V2SourceCapability
import dev.russiancompanion.v2.curriculum.V2Validator
import dev.russiancompanion.v2.curriculum.correctedCapabilityDefects
import dev.russiancompanion.v2.curriculum.unit
import org.junit.Assert.assertEquals
import java.util.zip.GZIPInputStream

/** The old Unit 26 postal records from 99cac438a, for D75a mutation tests. */
internal object Unit26PostalFixture {
    private val legacy by lazy {
        val input = checkNotNull(javaClass.getResourceAsStream("/unit26-postal-pre-d75.json.gz"))
        V2PackLoader.parse(GZIPInputStream(input).bufferedReader().use { it.readText() })
    }

    fun assertHistoricalIntake(pack: V2CurriculumPack, capability: V2SourceCapability) {
        // T-VAL-1c (D62f): zero intake defects -> four checks lack frozen Russian coverage.
        val uncovered = listOf("u26-i-postal-1", "u26-i-postal-2", "u26-i-postal-6", "u26-i-postal-11")
        assertEquals(
            uncovered.map { "Source capability ${capability.id} corrected intake has an invalid independent application $it" },
            correctedCapabilityDefects(pack, capability),
        )
        val records = pack.provenanceRecords.associateBy { it.itemId }
        pack.items.filter { it.objectiveId == capability.objectiveId }.forEach { item ->
            val participants = item.assessment!!.relationParticipantIds.map(records::getValue)
            assertEquals(
                item.id,
                "STATED_APPLICATION",
                V2Validator.classifyRelation(participants[0], participants[1], participants.drop(2)),
            )
        }
    }

    fun plant(pack: V2CurriculumPack): V2CurriculumPack {
        val oldUnit = legacy.units.single()
        val objective = Unit26PostalNotation.OBJECTIVE
        val unit = pack.unit(26)!!
        val withLegacy = unit.copy(
            objectives = unit.objectives.map { if (it.id == objective) oldUnit.objectives.single() else it },
            // T19a: postal checks now sit in u26-s-checks with the other unit checks.
            sessions = unit.sessions.filterNot { it.id == "u26-s-postal-checks" }.map { session ->
                val replaced = if (session.id == oldUnit.sessions.single().id) oldUnit.sessions.single() else session
                if (replaced.id == "u26-s-checks") replaced.copy(steps = replaced.steps.filter { step -> step.itemIds.none { "postal" in it } }) else replaced
            },
        )
        return pack.copy(
            units = pack.units.map { if (it.number == 26) withLegacy else it },
            items = pack.items.filterNot { it.objectiveId == objective } + legacy.items,
            examples = pack.examples.filterNot { it.objectiveId == objective } + legacy.examples,
            provenanceRecords = pack.provenanceRecords.filterNot { it.objectiveId == objective } + legacy.provenanceRecords,
            sourceCapabilities = pack.sourceCapabilities.filterNot { it.objectiveId == objective } + legacy.sourceCapabilities,
        )
    }
}
