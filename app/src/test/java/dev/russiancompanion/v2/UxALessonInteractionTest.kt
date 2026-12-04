package dev.russiancompanion.v2

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.v2.curriculum.V2LearnerView
import dev.russiancompanion.v2.curriculum.V2PackLoader
import dev.russiancompanion.v2.curriculum.V2StartingPoint
import dev.russiancompanion.v2.curriculum.governedSelectionKey
import dev.russiancompanion.v2.curriculum.isTypedResponse
import dev.russiancompanion.v2.ui.V2SessionScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class UxALessonInteractionTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val pack by lazy {
        V2PackLoader.parse(V2PackLoader.readAsset(ApplicationProvider.getApplicationContext<Context>())!!)
    }
    private val learner = V2LearnerView(
        onboardingCompleted = true, currentUnitNumber = 6, startingPoint = V2StartingPoint.CAN_READ_CYRILLIC,
        hasPenguin = false, hasAnki = false, hasBinder = false, hasTutor = false, dailyMinutes = 20,
        transliterationEnabled = false, currentSessionId = null, currentStepIndex = 0, completedStepIds = emptySet(),
        correctItemIds = emptySet(), bookAttestedUnits = emptySet(), completedUnitNumbers = emptySet(),
    )

    @Test fun lessonBackConfirmsAnUnsavedAnswerAndAnEmptyAnswerAllowsNavigation() {
        val items = pack.items.associateBy { it.id }
        val session = pack.units.single { it.number == 6 }.sessions.first { session ->
            session.steps.any { step -> step.itemIds.any { items.getValue(it).kind == "TYPED_FORM" } }
        }
        val step = session.steps.first { step -> step.itemIds.any { items.getValue(it).kind == "TYPED_FORM" } }
        val item = items.getValue(step.itemIds.first { items.getValue(it).kind == "TYPED_FORM" })
        // RA-FIX A (D87a): the typed question opens after the preceding questions have saved answers.
        val priorAnswers = step.itemIds.takeWhile { it != item.id }
            .associate { id -> governedSelectionKey(step.id, id) to items.getValue(id).answer }
        var exits = 0
        compose.setContent {
            BackHandler { exits++ }
            V2SessionScreen(pack, learner, session.id, session.steps.indexOf(step), false, priorAnswers,
                emptySet(), emptySet(), emptyMap(), { exits++ }, { _, _ -> }, { _, _, _ -> false },
                { _, _ -> }, { _, _ -> }, { _, _ -> }, { _, _ -> }, {}, {}, {}, { _, _ -> }, {})
        }
        fun back() = compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        val draft = item.answer.take(1)
        val input = compose.onNodeWithTag("v2-typed-${item.id}-input")
        input.performScrollTo().performTextReplacement(draft)
        back()
        compose.onNodeWithText("Discard your answer?").assertIsDisplayed()
        compose.runOnIdle { assertEquals(0, exits) }
        compose.onNodeWithText("Keep editing").performClick()
        input.assertTextContains(draft)
        back()
        compose.onNodeWithText("Discard").performClick()
        compose.runOnIdle { assertEquals(1, exits) }
        input.performTextReplacement("")
        back()
        compose.onNodeWithText("Discard your answer?").assertDoesNotExist()
        compose.runOnIdle { assertEquals(2, exits) }
    }

    @Test fun lessonFeedbackRendersTheOutcomeIconDescriptionAndText() {
        val items = pack.items.associateBy { it.id }
        val session = pack.units.single { it.number == 6 }.sessions.first { session ->
            session.steps.any { step -> step.itemIds.any { !items.getValue(it).isTypedResponse() } }
        }
        val step = session.steps.first { step -> step.itemIds.any { !items.getValue(it).isTypedResponse() } }
        val item = items.getValue(step.itemIds.first { !items.getValue(it).isTypedResponse() })
        val key = governedSelectionKey(step.id, item.id)
        val selection = mutableStateOf(mapOf(key to item.options.first { it != item.answer }))
        compose.setContent {
            V2SessionScreen(pack, learner, session.id, session.steps.indexOf(step), false, selection.value,
                emptySet(), emptySet(), emptyMap(), {}, { _, _ -> }, { _, _, _ -> false },
                { _, _ -> }, { _, _ -> }, { _, _ -> }, { _, _ -> }, {}, {}, {}, { _, _ -> }, {})
        }
        val feedback = compose.onNodeWithTag("v2-item-feedback-${item.id}")
        feedback.performScrollTo().assertTextContains("Not quite. Try again.", substring = true)
        compose.onNodeWithContentDescription("Incorrect").assertExists()
        compose.runOnIdle { selection.value = mapOf(key to item.answer) }
        feedback.assertTextContains("Recorded as correct.", substring = true)
        compose.onNodeWithContentDescription("Correct").assertExists()
    }
}
