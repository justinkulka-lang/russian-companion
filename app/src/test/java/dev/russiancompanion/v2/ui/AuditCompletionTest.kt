package dev.russiancompanion.v2.ui

import java.io.File
import java.time.LocalDate
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Codex curriculum audit, the items finished on 12/16/2026 (H2 back-plan and recognize-first cards, and later rounds). */
class AuditCompletionTest {
    private val root = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }
    private val assets = File(root, "app/src/main/assets")
    private val words by lazy { parseVocab(File(assets, VOCAB_PATH).readText()) }
    private val rules by lazy { parseRecognizeFirst(File(assets, RECOGNIZE_PATH).readText()) }

    @Test fun unitGateDatesRunFromWeekOneToBlockFour() {
        assertEquals(BINDER_WEEK1_DAY.toEpochDay(), binderUnitDay(0))
        assertEquals(BINDER_BLOCK4_DAY.toEpochDay(), binderUnitDay(20))
        assertEquals(20, BINDER_UNIT_PLAN_MINUTES.size)
        (1..20).forEach { assertTrue(binderUnitDay(it) > binderUnitDay(it - 1)) }
    }

    @Test fun gateLinesBackPlanTheNextTwoGatesAndStopAtUnitTwenty() {
        val day = LocalDate.of(2026, 12, 16).toEpochDay()
        val lines = gatePlanLines(words, emptyMap(), 3, day)
        assertEquals(2, lines.size)
        assertTrue(lines[0].startsWith("Unit 3 gate (")); assertTrue(lines[1].startsWith("Unit 4 gate ("))
        assertTrue(lines.all { "a day after review" in it || "has passed" in it })
        assertEquals(1, gatePlanLines(words, emptyMap(), 20, day).size)
        assertTrue(gatePlanLines(words, emptyMap(), 22, day).isEmpty())
        val all = words.associate { it.id to WordState(1, day) }
        assertTrue(gatePlanLines(words, all, 5, day).all { "every word" in it })
    }

    @Test fun recognizeFirstCardsAreNotWrittenBeforeTheirUnit() {
        assertEquals(15, rules.size)
        val byId = words.associateBy { it.id }
        rules.forEach { (id, rule) ->
            val word = byId.getValue(id)
            assertTrue(id, word.unit <= rule.writeFrom)
            assertTrue(id, rule.note.isNotBlank())
        }
        val moy = byId.getValue("p-ex-u3-phrase-moy-stol")
        assertFalse(writtenNow(moy, 5, rules)); assertTrue(writtenNow(moy, 6, rules))
        assertTrue(recognizeNote(moy, 3, rules)!!.contains("write it from Unit 6"))
        val preview = words.first { it.unit == 9 && it.id !in rules }
        assertFalse(writtenNow(preview, 8, rules))
        assertTrue(recognizeNote(preview, 8, rules)!!.startsWith("Preview from Unit 9"))
        assertNull(recognizeNote(preview, 9, rules))
    }

    @Test fun aSessionAsksPreviewWordsForMeaningNotSpelling() {
        val today = 100L
        val pool = words.filter { it.unit in 8..9 }
        val states = pool.associate { it.id to WordState(3, today) }
        val session = buildWordSession(pool, states, today, Random(1), canWrite = { writtenNow(it, 8, rules) })
        assertTrue(session.filter { it.word.unit == 9 }.none { it.kind == WordCardKind.SPELL })
        assertTrue(session.any { it.word.unit == 8 && it.kind == WordCardKind.SPELL })
    }
}
