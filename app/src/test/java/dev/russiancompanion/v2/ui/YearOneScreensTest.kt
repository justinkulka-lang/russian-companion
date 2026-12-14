package dev.russiancompanion.v2.ui

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.domain.appearance.AppearancePreference
import dev.russiancompanion.domain.practice.ScriptedPracticeAudio
import dev.russiancompanion.v2.audio.LessonAudio
import dev.russiancompanion.v2.audio.LessonAudioClips
import dev.russiancompanion.v2.curriculum.V2CheckItem
import dev.russiancompanion.v2.curriculum.V2PackLoader
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w360dp-h800dp")
class YearOneScreensTest {
    @get:Rule val compose = createComposeRule()
    private val engine = ScriptedPracticeAudio()
    private val audio = LessonAudio(engine, object : LessonAudioClips {
        override fun exampleReference(id: String, displayed: String) = null
        override fun itemReference(id: String, displayed: String) = null
        override fun dictation(item: V2CheckItem) = null
        override fun verifiedClip(reference: String) = null
    }, { _, _, _ -> false }, { _, _ -> null })

    private fun click(tag: String) = compose.onNodeWithTag(tag).performScrollTo().assertIsDisplayed().performClick()

    @Test fun listeningWaitsForPlaybackAndOnlyOffersSlowSpeedAfterTheAnswer() {
        compose.setContent {
            CompositionLocalProvider(LocalLessonAudio provides audio) { V2ListeningScreen({}, 6) }
        }
        compose.onNodeWithTag("v2-listening-open-f06-d").assertDoesNotExist()
        click("v2-listening-open-f06-a")
        compose.onNodeWithTag("v2-listening-option-0").assertIsNotEnabled()
        click("v2-listening-play")
        compose.runOnIdle { engine.completeCurrent(false) }
        compose.onNodeWithTag("v2-listening-option-0").assertIsNotEnabled()
        click("v2-listening-play")
        compose.runOnIdle { engine.completeCurrent(true) }
        compose.onNodeWithTag("v2-listening-play").assertDoesNotExist()
        compose.onNodeWithTag("v2-listening-slow").assertDoesNotExist()
        click("v2-listening-option-0")
        click("v2-listening-next")
        click("v2-listening-slow")
        compose.runOnIdle { assertEquals(0.75f, engine.lastSpeed) }
    }

    @Test fun examCannotPlayTheSameQuestionAgainAfterStateRestoration() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pack = V2PackLoader.parse(context.assets.open("content/v2-curriculum.json").bufferedReader().use { it.readText() })
        val restore = StateRestorationTester(compose)
        restore.setContent {
            CompositionLocalProvider(LocalLessonAudio provides audio) { V2MockExamScreen(pack) {} }
        }
        compose.waitUntil(30_000) { compose.onAllNodes(hasTestTag("v2-exam-start") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        click("v2-exam-start")
        click("v2-exam-play")
        compose.runOnIdle { engine.completeCurrent(true) }
        restore.emulateSavedInstanceStateRestore()
        compose.waitUntil(30_000) { compose.onAllNodesWithTag("v2-exam-play").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("v2-exam-play").assertIsNotEnabled()
        compose.onNodeWithTag("v2-exam-option-0").assertIsEnabled()
        assertEquals(1, engine.plays.size)
    }

    @Test fun aCheckedSpellingCannotBeCreditedAgainAfterRestoration() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val word = VocabBank.get(context).first { it.unit == 1 }
        val today = java.time.LocalDate.now().toEpochDay()
        val progress = WordProgressStore(context)
        progress.save(word.id, WordState(2, today))
        WordPlanStore(context).apply { addNewMet(today, dailyNewLimit) }
        val restore = StateRestorationTester(compose)
        restore.setContent { V2WordTrainerScreen(1, 1) {} }
        fun await(tag: String) = compose.waitUntil(30_000) {
            compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
        await("v2-words-start")
        click("v2-words-start")
        compose.onNodeWithTag("v2-words-typed").performScrollTo().performTextInput(word.russian)
        restore.emulateSavedInstanceStateRestore()
        await("v2-words-typed")
        compose.onNodeWithTag("v2-words-typed").assertTextContains(word.russian)
        click("v2-words-check")
        assertEquals(3, progress.all().getValue(word.id).box)
        restore.emulateSavedInstanceStateRestore()
        await("v2-words-typed")
        compose.onNodeWithTag("v2-words-check").assertDoesNotExist()
        compose.onNodeWithTag("v2-words-typed").assertTextContains(word.russian)
        click("v2-words-next")
        compose.onNodeWithTag("v2-words-done").assertTextEquals("Done. 1 of 1 right.")
        assertEquals(3, progress.all().getValue(word.id).box)
    }

    @Test fun missedWordHasJustOneRetryEvenAcrossRestoration() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val word = VocabBank.get(context).first { it.unit == 1 }
        val today = java.time.LocalDate.now().toEpochDay()
        val progress = WordProgressStore(context)
        progress.save(word.id, WordState(2, today))
        WordPlanStore(context).apply { addNewMet(today, dailyNewLimit) }
        val restore = StateRestorationTester(compose)
        restore.setContent { V2WordTrainerScreen(1, 1) {} }
        fun await(tag: String) = compose.waitUntil(30_000) {
            compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
        await("v2-words-start")
        click("v2-words-start")
        compose.onNodeWithTag("v2-words-typed").performScrollTo().performTextInput("incorrect")
        click("v2-words-check")
        restore.emulateSavedInstanceStateRestore()
        await("v2-words-next")
        click("v2-words-next")
        restore.emulateSavedInstanceStateRestore()
        await("v2-words-option-0")
        compose.onNodeWithText(word.english).performScrollTo().performClick()
        click("v2-words-next")
        compose.onNodeWithTag("v2-words-done").assertTextEquals("Done. 1 of 2 right.")
        assertEquals(WordState(1, today), progress.all().getValue(word.id))
    }

    @Test fun examPreparationCannotUnlockOptionsAndFailureDoesNotSpendThePlay() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pack = V2PackLoader.parse(context.assets.open("content/v2-curriculum.json").bufferedReader().use { it.readText() })
        lateinit var start: () -> Unit
        lateinit var finish: (Boolean) -> Unit
        val delayed = object : dev.russiancompanion.domain.practice.PracticeAudio by engine {
            override fun playModelTracked(localAudioReference: String, onStarted: () -> Unit, onFinished: (Boolean) -> Unit) {
                start = onStarted
                finish = onFinished
            }
        }
        val restore = StateRestorationTester(compose)
        restore.setContent {
            CompositionLocalProvider(LocalLessonAudio provides audio.copy(engine = delayed)) { V2MockExamScreen(pack) {} }
        }
        compose.waitUntil(30_000) { compose.onAllNodes(hasTestTag("v2-exam-start") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
        click("v2-exam-start")
        click("v2-exam-play")
        compose.onNodeWithTag("v2-exam-option-0").assertIsNotEnabled()
        compose.onNodeWithTag("v2-exam-play").assertIsNotEnabled()
        compose.runOnIdle { finish(false) }
        compose.onNodeWithTag("v2-exam-play").assertIsEnabled()
        compose.onNodeWithTag("v2-exam-option-0").assertIsNotEnabled()
        click("v2-exam-play")
        compose.runOnIdle { start() }
        restore.emulateSavedInstanceStateRestore()
        compose.waitUntil(30_000) { compose.onAllNodesWithTag("v2-exam-play").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("v2-exam-play").assertIsNotEnabled()
        compose.onNodeWithTag("v2-exam-option-0").assertIsEnabled()
    }

    @Test fun timerOnlyContinuesOnRotationWithoutRecording() {
        val restore = StateRestorationTester(compose)
        restore.setContent { CompositionLocalProvider(LocalLessonAudio provides audio) { V2SpeakingScreen({}, {}) } }
        click("v2-speaking-open-intro")
        click("v2-speaking-timer")
        compose.onNodeWithTag("v2-speaking-record").assertDoesNotExist()
        restore.emulateSavedInstanceStateRestore()
        click("v2-speaking-timer-stop")
        compose.onNodeWithTag("v2-speaking-record").assertIsEnabled()
        compose.onNodeWithTag("v2-speaking-stop").assertDoesNotExist()
    }

    @Test fun readingDraftSurvivesStateRestorationAtDoubleFontScale() {
        val restore = StateRestorationTester(compose)
        restore.setContent {
            CompanionTheme(AppearancePreference.DARK) {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                    V2ReadingScreen({}, 7)
                }
            }
        }
        click("v2-reading-next")
        repeat(3) {
            click("v2-reading-option-0")
            click("v2-reading-next")
        }
        compose.onNodeWithTag("v2-reading-writing").performScrollTo().performTextInput("My draft")
        restore.emulateSavedInstanceStateRestore()
        compose.onNodeWithTag("v2-reading-writing").performScrollTo().assertTextContains("My draft")
    }

    @Test fun weekLogSpeakingAndBriefAreReachableAtDoubleFontScale() {
        var screen by mutableIntStateOf(0)
        compose.setContent {
            CompanionTheme(AppearancePreference.FOLLOW_SYSTEM) {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                    when (screen) {
                        0 -> V2WeekScreen(12, {}, { screen = 1 }, {}, {}, {}, {}, {}, { screen = 2 }, {})
                        1 -> V2TestPlanScreen { screen = 0 }
                        2 -> V2SpeakingScreen({}, { screen = 3 })
                        else -> V2TutorBriefScreen {}
                    }
                }
            }
        }
        compose.onNodeWithTag("v2-week-fast-6").assertExists()
        compose.onNodeWithTag("v2-week-fast-7").assertExists()
        click("v2-week-log")
        click("v2-plan-add-30")
        compose.runOnIdle { screen = 0 }
        compose.onNodeWithText("0 h 30 min logged.", substring = true).assertExists()
        click("v2-week-reader-next")
        compose.onNodeWithTag("v2-week-reader-status").assertTextContains("1", substring = true)
        click("v2-week-reader-undo")
        click("v2-week-speaking")
        click("v2-speaking-brief")
        compose.onNodeWithTag("v2-brief-goal").performScrollTo().assertIsDisplayed()
    }
}
