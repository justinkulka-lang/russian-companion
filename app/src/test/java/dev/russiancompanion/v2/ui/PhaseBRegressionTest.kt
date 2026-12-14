package dev.russiancompanion.v2.ui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.domain.practice.SPEAKING_DRAFT
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class PhaseBRegressionTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()

    @Test fun weekAndFocusRespectTheWindowAndReadingIsAvailableForWritingEvenAfterCompletion() {
        val store = TestPlanStore(context)
        store.addMinutes(92, StudyKind.APP, 100)
        store.addMinutes(93, StudyKind.APP, 10)
        store.addMinutes(99, StudyKind.TUTOR, 30)
        assertEquals(40, readWeekSummary(context, 99).minutes.values.sum())
        assertEquals(store.weekMinutes(99), readWeekSummary(context, 99).minutes)
        store.focus = TestSkill.WRITING to 86L
        ReadingStore(context).save("r01", ReadingResult(92, 3, 3, true))
        assertEquals(1, skillSteps(readSkillInputs(context, 1, 99)).first().unit)
        assertNull(readSkillInputs(context, 1, 100).focus)
        store.focus = TestSkill.LANGUAGE to 99L
        assertEquals(StudyStepKind.WORDS, skillSteps(readSkillInputs(context, 1, 99)).first().kind)
        assertEquals(0, readSkillInputs(context, 1, 99).listeningNew)
        assertEquals(28, readSkillInputs(context, 20, 99).listeningNew)
        val heard = ListeningStore(context)
        heard.save("f04-a", ListeningResult(98, false, false, completed = false))
        heard.save("f04-a", ListeningResult(99, true, true))
        assertFalse(heard.all().getValue("f04-a").firstEverRight)
        assertEquals(1, readWeekSummary(context, 99).listeningDone)
    }

    @Test fun crossingMidnightInEitherDirectionPreservesBothBudgetsAndDrafts() {
        WordPlanStore(context).apply {
            addNewMet(100, 8)
            addNewMet(101, 2)
            addPriority("x")
            addPriority("x")
        }
        WordPlanStore(context).apply {
            assertEquals(WORD_DAILY_NEW_DEFAULT - 8, newWordsLeftToday(dailyNewLimit, newMetToday(100)))
            assertEquals(WORD_DAILY_NEW_DEFAULT - 2, newWordsLeftToday(dailyNewLimit, newMetToday(101)))
            assertEquals(listOf("x"), priority())
        }
        val result = ReadingResult(100, 2, 3, true)
        ReadingStore(context).apply {
            saveWriting("r1", "Test draft")
            save("r1", result)
        }
        assertEquals(result, ReadingStore(context).result("r1"))
        assertEquals("Test draft", ReadingStore(context).writing("r1"))
    }

    @Test fun replacementAndExamCleanupCannotTakeACourseFileOrLoseThePriorTake() {
        val course = File(context.filesDir, "recordings/course.m4a")
        course.parentFile!!.mkdirs()
        course.writeText("course")
        val root = context.noBackupFilesDir
        val draft = File(root, SPEAKING_DRAFT)
        draft.parentFile!!.mkdirs()
        val store = SpeakingStore(context)
        assertFalse(store.keepSpeakingTake("intro", 0, "recordings/course.m4a"))
        assertFalse(store.keepSpeakingTake("intro", 0, course.absolutePath))
        for (text in listOf("first", "second")) {
            draft.writeText(text)
            assertTrue(store.keepSpeakingTake("intro", 0, SPEAKING_DRAFT))
            assertFalse(draft.exists())
            assertFalse(store.keepSpeakingTake("intro", 0, SPEAKING_DRAFT))
            assertEquals(text, File(root, store.take("intro", 0)!!).readText())
        }
        draft.writeText("exam")
        assertTrue(store.keepSpeakingTake("exam-intro", 0, SPEAKING_DRAFT))
        assertTrue(store.removeTake("exam-intro", 0))
        assertNull(store.take("exam-intro", 0))
        assertEquals("second", File(root, store.take("intro", 0)!!).readText())
        assertEquals("course", course.readText())
    }
}
