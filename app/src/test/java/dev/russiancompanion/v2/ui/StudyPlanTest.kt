package dev.russiancompanion.v2.ui

import org.junit.Assert.assertEquals
import org.junit.Test

/** Personal edition, Phase 5: the study plan puts the lesson first, then due work, then the unit, then missed topics. */
class StudyPlanTest {
    private val base = StudyInputs(7, lessonRead = false, hasLesson = true, dueReviews = 4, wordsDue = 3, wordsNew = 25,
        unitWorkTitle = "Session 2", unitWorkReason = "Next step", openMistakeTopics = 2)

    @Test fun freshUnitStartsWithTheLesson() {
        assertEquals(listOf(StudyStepKind.LESSON, StudyStepKind.REVIEW, StudyStepKind.WORDS, StudyStepKind.UNIT_WORK, StudyStepKind.MISTAKES),
            studyPlan(base).map { it.kind })
        assertEquals("Words: 3 due, up to 10 new", studyPlan(base)[2].title)
    }

    @Test fun onceReadTheLessonMovesToTheEndAndEmptyWorkDropsOut() {
        val plan = studyPlan(base.copy(lessonRead = true, dueReviews = 0, wordsDue = 0, wordsNew = 0, openMistakeTopics = 0))
        assertEquals(listOf(StudyStepKind.UNIT_WORK, StudyStepKind.LESSON), plan.map { it.kind })
    }
}
