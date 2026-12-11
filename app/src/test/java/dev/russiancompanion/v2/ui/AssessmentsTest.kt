package dev.russiancompanion.v2.ui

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
        assertTrue(score.passedPart(QuizPart.GRAMMAR))
    }
}
