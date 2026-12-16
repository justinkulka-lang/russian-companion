package dev.russiancompanion.v2.ui

import dev.russiancompanion.v2.curriculum.V2PackLoader
import java.io.File
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Personal edition, Phase 6: placement stops at the first hard band; practice-test scoring is per part. */
class AssessmentsTest {
    @Test fun placementStartsAtTheFirstBandMissed() {
        assertEquals(1, placementResult(listOf(1)))
        assertEquals(4, placementResult(listOf(4, 2)))
        assertEquals(10, placementResult(listOf(3, 4, 3, 1)))
        assertEquals(30, placementResult(List(PLACEMENT_BANDS.size) { 4 }))
        assertEquals(10, PLACEMENT_BANDS.size)
        assertEquals(28..30, PLACEMENT_BANDS.last())
    }

    @Test fun placementCoversEachUnitAndReportsTheFirstUntriedBand() {
        assertEquals(1, placementResult(emptyList()))
        assertEquals(4, placementResult(listOf(3)))
        assertEquals(1, placementResult(listOf(5)))
        val root = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }
        val pack = V2PackLoader.parse(File(root, "app/src/main/assets/content/v2-curriculum.json").readText())
        val candidates = choiceItemsByUnit(pack).values.flatten()
        assertFalse(candidates.any { it.id.startsWith("u5-i-prep-field-") || it.id.startsWith("u30-i-capstone-") })
        val objectOrder = candidates.single { it.id == "u6-g-object-0" }
        assertEquals("Which sentence moves the object before the verb?", objectOrder.prompt)
        assertEquals("Я люблю тебя", objectOrder.promptLetter)
        assertEquals("Я тебя люблю", objectOrder.answer)
        assertFalse(candidates.any { it.id in setOf("u4-i-pronoun-вы", "u4-i-pronoun-ты", "u14-i-future-aspect-1",
            "u17-g-clock-reading-0", "u28-i-readings-1", "u28-i-readings-2") })
        for ((_, choices) in choiceItemsByUnit(pack)) {
            assertEquals(choices.size, choices.distinctBy { it.prompt to it.promptLetter }.size)
            assertTrue(choices.all { item -> item.options.count { it == item.answer } == 1 })
        }
        PLACEMENT_BANDS.forEach { band ->
            val questions = placementBand(pack, band, Random(band.first))
            assertEquals(4, questions.size)
            assertEquals(band.toSet(), questions.map { it.unit }.toSet())
        }
    }

    @Test fun scoringCountsEachPartAndTheTwoInThreeTarget() {
        val qs = listOf(
            QuizQuestion(QuizPart.WORDS, 1, listOf("a", "b"), "a"),
            QuizQuestion(QuizPart.WORDS, 1, listOf("a", "b"), "b"),
            QuizQuestion(QuizPart.WORDS, 1, listOf("a", "b"), "a"),
            QuizQuestion(QuizPart.LISTENING, 2, listOf("x", "y"), "x"),
        )
        val score = scoreQuiz(qs, listOf("a", "b", "b", "y"), 7)
        assertEquals(2, score.right[QuizPart.WORDS])
        assertEquals(3, score.total[QuizPart.WORDS])
        assertTrue(score.passedPart(QuizPart.WORDS))
        assertFalse(score.passedPart(QuizPart.LISTENING))
        assertFalse(score.passedPart(QuizPart.GRAMMAR))
    }
}

/** Binder rev 17: the A2 practice test adds dialogue lines from the lesson stories and FAST 1-10. */
class A2PracticeTestTest {
    private val root = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }

    private fun allDialogueLines(): List<DialogueLine> =
        (1..MOCK_LAST_UNIT).flatMap { unit ->
            dialogueLines(unit, parseLessonNotes(File(root, "app/src/main/assets/" + lessonNotesPath(unit)).readText()))
        } + FastLessons.titles.keys.flatMap { fast ->
            dialogueLines(FastLessons.firstUnit(fast)!!, parseLessonNotes(File(root, "app/src/main/assets/" + fastLessonPath(fast)).readText()), fromFast = true)
        }

    @Test fun realPapersCoverDistinctUnitsWithFreshSeedsAndNoHeldDialogue() {
        val assets = File(root, "app/src/main/assets")
        val clips = parseListeningClips(File(assets, LISTENING_PATH).readText())
        val all = allDialogueLines()
        val lines = excludeHeldDialogues(all, clips)
        assertTrue(lines.size < all.size)
        val heldEnglish = clips.filter { it.held }.flatMap { it.english }.toSet()
        assertTrue(lines.none { it.english in heldEnglish })
        val pack = V2PackLoader.parse(File(assets, "content/v2-curriculum.json").readText())
        val words = parseVocab(File(assets, "vocab/words.tsv").readText())
        fun paper(seed: Int) = buildMockTest(pack, words, Random(seed), MockLevel.A2, lines)
        val first = paper(1)
        assertEquals(first, paper(1))
        assertFalse(first == paper(2))
        repeat(10) { seed ->
            val parts = paper(seed).groupBy { it.part }
            for ((part, total) in mapOf(QuizPart.LISTENING to 10, QuizPart.WORDS to 15, QuizPart.GRAMMAR to 20)) {
                val qs = parts.getValue(part)
                assertEquals(total, qs.size)
                assertEquals(total, qs.map { it.unit }.distinct().size)
                assertEquals(total, qs.map { it.audioPath ?: it.item?.id ?: it.russian }.distinct().size)
            }
            assertTrue(parts.getValue(QuizPart.DIALOGUE).flatMap { it.options }.none { it in heldEnglish })
        }
    }

    @Test fun everyUnitAndFastLessonGivesDialogueLines() {
        val lines = allDialogueLines()
        assertEquals((1..MOCK_LAST_UNIT).toSet(), lines.map { it.unit }.toSet())
        assertTrue(lines.size > 200)
        assertFalse(lines.any { it.russian.startsWith("—") })
    }

    @Test fun alternatePhrasingsFromOneLessonAreNeverCompetingAnswers() {
        val lines = allDialogueLines()
        val byUnit = lines.groupBy { it.unit }.mapValues { (_, rows) -> rows.map { it.english }.toSet() }
        // These seeds gave competing send-offs, embassy directions, occupations and room questions.
        for (seed in listOf(657, 1699, 1849, 2583)) {
            val questions = buildDialogueQuestions(lines, MockLevel.A2.dialogueCount, Random(seed))
            assertEquals(15, questions.size)
            for (question in questions) {
                assertEquals(listOf(question.answer), question.options.filter { it in byUnit.getValue(question.unit) })
            }
        }
        assertTrue(buildDialogueQuestions(lines.filter { it.unit == 16 }, 15, Random(657)).isEmpty())
    }

    @Test fun dialogueQuestionsHaveFourDistinctOptionsAndOneRightAnswer() {
        val lines = allDialogueLines()
        repeat(20) { seed ->
            val questions = buildDialogueQuestions(lines, MockLevel.A2.dialogueCount, Random(seed))
            assertEquals(MockLevel.A2.dialogueCount, questions.size)
            questions.forEach { q ->
                assertEquals(QuizPart.DIALOGUE, q.part)
                assertEquals(4, q.options.distinct().size)
                assertTrue(q.answer in q.options)
                assertTrue(q.unit in 1..MOCK_LAST_UNIT)
            }
        }
        assertTrue(buildDialogueQuestions(lines, MockLevel.A1.dialogueCount, Random(1)).isEmpty())
    }

    @Test fun aPracticePartCoversEveryUnitBeforeRepeatingOne() {
        val byUnit = (1..MOCK_LAST_UNIT).associateWith { unit -> (1..(if (unit == 20) 2 else 30)).map { "u$unit-$it" } }
        repeat(50) { seed ->
            val drawn = spreadAcrossUnits(byUnit, 20, Random(seed))
            assertEquals(20, drawn.size)
            assertEquals((1..MOCK_LAST_UNIT).toSet(), drawn.map { it.first }.toSet())
            val fifteen = spreadAcrossUnits(byUnit, 15, Random(seed))
            assertEquals(15, fifteen.map { it.first }.toSet().size)
        }
        assertEquals(3, spreadAcrossUnits(mapOf(1 to listOf("a", "b", "c")), 5, Random(1)).size)
    }
}
