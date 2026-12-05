package dev.russiancompanion.v2

import dev.russiancompanion.v2.curriculum.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Unit7InvariancePreparationTest {
    @Test fun lessonExplainsAdverbInvarianceWithoutTheSourceWordingQuiz() {
        val p = pack()
        val session = p.unit(7)!!.sessions.single { it.id == "u7-s-adverb-invariance" }
        val teaching = session.steps.filter { it.kind == "TEACH" }
        assertTrue(teaching.any { it.body.contains("keep the same form across case, gender, and number") })
        assertTrue(teaching.none { it.body.contains(BatchARemainingSources.INVARIANCE_SHOWN) })
        assertTrue(session.steps.none { it.kind == "GUIDED" || it.kind == "CHECK" })
        assertTrue(p.unit(7)!!.objectives.single { it.id == "obj-u7-adverb-invariance" }.checkItemIds.isEmpty())
        assertTrue(listOf("u7-i-adverb-invariance-1", "u7-i-adverb-invariance-2", "u7-i-manner-1")
            .all { p.item(it) == null })
    }

    private fun pack() = V2PackLoader.parse(File(if (File("app").isDirectory) "." else "..",
        "app/src/main/assets/content/v2-curriculum.json").readText())
}
