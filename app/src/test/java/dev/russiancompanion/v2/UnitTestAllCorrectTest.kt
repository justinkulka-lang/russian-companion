package dev.russiancompanion.v2

import dev.russiancompanion.v2.curriculum.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Every unit's real test, answered correctly the way a learner types it, scores full marks and passes. */
class UnitTestAllCorrectTest {
    private val pack: V2CurriculumPack by lazy {
        val root = listOf(File("."), File("..")).first { File(it, "app/src/main").exists() }
        V2PackLoader.parse(File(root, "app/src/main/assets/content/v2-curriculum.json").readText())
    }

    private fun answered(plan: V2UnitTestPlan, typed: (String) -> String): V2UnitTestAttempt =
        V2UnitTestAttempt("all-correct-${plan.unitNumber}", plan.unitNumber, plan.digest, plan.itemIds, plan.passMarkPercent,
            plan.itemIds.mapIndexed { index, id ->
                val item = pack.item(id)!!
                V2UnitTestAnswer(index, if (item.isTypedResponse()) typed(item.typedAnswerKey!!.acceptedAnswers.first()) else item.answer)
            })

    @Test fun everyUnitTestAnsweredCorrectlyPassesWithFullMarks() {
        for (unit in pack.units) {
            val plan = unitTestPlan(pack, unit) ?: continue
            for ((label, typed) in listOf<Pair<String, (String) -> String>>(
                "as keyed" to { it },
                "capitalized with spaces" to { " ${it.replaceFirstChar(Char::uppercaseChar)} " },
                "all capitals" to { it.uppercase() },
                "phone keyboard spacing" to { it.replace(" ", "  ").replace(' ', ' ') },
            )) {
                val attempt = answered(plan, typed)
                val correct = scoreUnitTest(pack, attempt)
                assertEquals("Unit ${unit.number} $label", plan.itemIds.size, correct)
                assertTrue("Unit ${unit.number} $label", unitTestPasses(correct, plan.itemIds.size, plan.passMarkPercent))
            }
        }
    }

    @Test fun unit1TestPassesWhenTheLettersAreWrittenInBothCases() {
        val plan = unitTestPlan(pack, pack.unit(1)!!)!!
        assertEquals(10, plan.itemIds.size)
        assertEquals(3, plan.typedCount)
        for (typed in listOf<(String) -> String>({ "${it.uppercase()}${it}" }, { "${it.uppercase()} $it" },
                { java.text.Normalizer.normalize(it, java.text.Normalizer.Form.NFD) + "​" })) {
            assertEquals(10, scoreUnitTest(pack, answered(plan, typed)))
        }
    }

    @Test fun unit28TypedKeyWithANoBreakSpaceAcceptsAnOrdinarySpace() {
        val item = pack.item("u28-i-type-10")!!
        val key = item.typedAnswerKey!!.acceptedAnswers.first()
        assertTrue(key.contains(' '))
        assertEquals(true, scoreCheckedResponse(item, key.replace(' ', ' ')))
    }
}
