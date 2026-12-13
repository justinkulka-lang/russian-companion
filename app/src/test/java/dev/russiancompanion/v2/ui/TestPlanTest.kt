package dev.russiancompanion.v2.ui

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Gap analysis 12/13/2026, step 5: the forecast and dates behind the test plan. */
class TestPlanTest {
    private val dec13 = LocalDate.of(2026, 12, 13).toEpochDay()

    @Test fun theStatedPaceIsUsedUntilTwoLessonsAreDated() {
        assertEquals(STATED_DAYS_PER_LESSON, daysPerLesson(emptyMap()), 0.0)
        assertEquals(STATED_DAYS_PER_LESSON, daysPerLesson(mapOf(5 to dec13)), 0.0)
        // Lessons 5 to 9 in 28 days: 7 days a lesson.
        assertEquals(7.0, daysPerLesson(mapOf(5 to dec13, 6 to dec13 + 7, 7 to dec13 + 14, 8 to dec13 + 21, 9 to dec13 + 28)), 0.0)
        // Only the last four lessons count.
        assertEquals(7.0, daysPerLesson(mapOf(1 to dec13 - 100, 5 to dec13, 6 to dec13 + 7, 7 to dec13 + 14, 8 to dec13 + 21, 9 to dec13 + 28)), 0.0)
    }

    @Test fun theForecastCountsTheLessonsLeft() {
        // Lesson 5 finished today at a week a lesson: 15 lessons left, done 105 days later.
        val finished = mapOf(4 to dec13 - 7, 5 to dec13)
        assertEquals(dec13 + 105, projectedFinishDay(finished, dec13))
        assertEquals(dec13, projectedFinishDay(mapOf(20 to dec13), dec13 + 30))
    }

    @Test fun safeFinishesLeaveEightWeeksAndDatesRoundTrip() {
        assertEquals(LocalDate.of(2027, 6, 20).toEpochDay(), latestSafeFinish(BEST_CASE_TEST_DAY))
        assertEquals(LocalDate.of(2027, 7, 21).toEpochDay(), latestSafeFinish(MAIN_TEST_DAY))
        assertEquals("08/15/2027", planDay(BEST_CASE_TEST_DAY.toEpochDay()))
        assertEquals(BEST_CASE_TEST_DAY.toEpochDay(), parsePlanDay("08/15/2027"))
        assertNull(parsePlanDay("15/08/2027"))
        assertEquals(35L, weeksBetween(dec13, BEST_CASE_TEST_DAY.toEpochDay()))
    }

    @Test fun invalidCalendarDaysAndImpossiblePacesCannotGiveFalseReassurance() {
        assertNull(parsePlanDay("02/29/2027"))
        assertNull(parsePlanDay("04/31/2027"))
        for (start in listOf("03/13/2027", "11/06/2027")) {
            val day = parsePlanDay(start)!!
            assertEquals(1.0, daysPerLesson(linkedMapOf(6 to day + 2, 4 to day, 5 to day + 1)), 0.0)
        }
        assertEquals(STATED_DAYS_PER_LESSON, daysPerLesson(mapOf(3 to 5L, 4 to 5L)), 0.0)
        assertEquals(STATED_DAYS_PER_LESSON, daysPerLesson(mapOf(3 to 5L, 4 to 9L, 5 to 8L)), 0.0)
        assertEquals(135L, projectedFinishDay(mapOf(14 to 1L, 15 to 8L), 100))
        assertEquals(10L, projectedFinishDay(mapOf(20 to 10L, 21 to 25L), 40))
    }
}
