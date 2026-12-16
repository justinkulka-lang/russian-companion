package dev.russiancompanion.v2.ui

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Codex curriculum audit H1 (12/16/2026): the binder sitting check and the 08/07/2027 deadline. */
class BinderPaceTest {
    @Test fun expectedSittingFollowsTheBinderPhases() {
        assertEquals(0, expectedBinderSitting(LocalDate.of(2026, 11, 28).toEpochDay()))
        assertEquals(80, expectedBinderSitting(LocalDate.of(2027, 1, 16).toEpochDay()))
        assertEquals(180, expectedBinderSitting(LocalDate.of(2027, 3, 27).toEpochDay()))
        assertEquals(400, expectedBinderSitting(LocalDate.of(2027, 8, 7).toEpochDay()))
        assertEquals(400, expectedBinderSitting(LocalDate.of(2027, 9, 1).toEpochDay()))
    }

    @Test fun sittingLineSaysAheadOrBehindFromThePaperNumber() {
        val day = LocalDate.of(2027, 3, 27).toEpochDay()
        assertTrue(binderSittingLine(190, day).contains("at or ahead"))
        assertTrue(binderSittingLine(170, day).contains("10 sittings behind"))
    }

    @Test fun aTimelyBlock4PassKeepsTheMainDate() {
        val passed = LocalDate.of(2027, 7, 25).toEpochDay()
        assertTrue(passed <= latestSafeFinish(MAIN_TEST_DAY))
    }
}
