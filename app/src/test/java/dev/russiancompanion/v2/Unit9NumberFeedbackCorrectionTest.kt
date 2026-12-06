package dev.russiancompanion.v2

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.russiancompanion.data.local.LocalStore
import dev.russiancompanion.v2.curriculum.*
import dev.russiancompanion.v2.ui.V2App
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import kotlinx.serialization.json.*

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class Unit9NumberFeedbackCorrectionTest {
    @get:Rule val compose = createComposeRule()
    @Test fun numberFeedbackDistinguishesActualValuesAndPlaceValue() {
        val p = pack()
        val objectives = setOf("obj-u9-cardinal", "obj-u9-teens", "obj-u9-tens", "obj-u9-hundreds")
        // T15d adds thirteen typed checks to these objectives; the closed feedback checks below are unchanged.
        val all = p.items.filter { it.objectiveId in objectives }
        assertEquals(13, all.count { it.kind == "TYPED_FORM" })
        // T14-A1 (D82a): the new listening check is outside the 17 closed number questions.
        val items = all.filter { it.kind !in setOf("TYPED_FORM", "TYPED_DICTATION") }
        assertEquals(17, items.size)
        for (item in items) {
            assertFalse(item.id, item.feedback.startsWith("Does"))
            assertTrue(item.id, item.feedback.contains("(${item.promptLetter})"))
            assertEquals(item.feedback, item.assessment!!.whyAnswerDemonstratesObjective)
            assertEquals(item.distractorRationales, item.assessment.distractorDifference)
            assertTrue(item.id, item.distractorRationales.filter { it.isNotBlank() }.all { it.contains("instead of") })
        }
        assertTrue(p.item("u9-i-teens-3")!!.feedback.contains("twelve (12)") && p.item("u9-i-teens-3")!!.feedback.contains("twenty (20)"))
        assertTrue(p.item("u9-i-hundreds-1")!!.feedback.contains("three hundreds") && p.item("u9-i-hundreds-1")!!.feedback.contains("three tens"))
        assertTrue(p.item("u9-i-hundreds-2")!!.feedback.contains("five hundred (500)") && p.item("u9-i-hundreds-2")!!.feedback.contains("five (5)"))
        val validation = V2Validator.validate(p)
        assertTrue(validation.errors.joinToString("\n"), validation.ok)
    }
    @Test fun wrongHundredsSelectionDisplaysTheDifferentValues() {
        val p = pack(); val item = p.item("u9-i-hundreds-1")!!
        val step = p.unit(9)!!.sessions.flatMap { it.steps }.first { item.id in it.itemIds }
        val owner = p.step(step.id)!!
        val context: Context = ApplicationProvider.getApplicationContext()
        LocalStore.openInMemory(context).use { store ->
            store.v2SaveProfile(store.v2Profile().copy(onboardingCompleted = true, currentUnitNumber = 9, startingPoint = "RESUME_FROM_BOOK",
                currentSessionId = owner.first.id, currentStepIndex = owner.first.steps.indexOf(step)).verifiedResume(p))
            compose.setContent { V2App(store = store, pack = p, onRetryOpen = {}) }
            compose.onNodeWithTag("v2-continue").performClick()
            // T21-FIX (D90, T21-25) expectation change: the check step now opens with typed retrieval (u9-i-type-300 precedes
            // u9-i-hundreds-1), so the earlier items of the step are answered correctly before the wrong hundreds selection.
            for (earlier in step.itemIds.takeWhile { it != item.id }.map { p.item(it)!! }) {
                if (earlier.isTypedResponse()) {
                    compose.onNodeWithTag("v2-typed-${earlier.id}-input").performScrollTo().performTextInput(earlier.answer)
                    compose.onNodeWithTag("v2-typed-${earlier.id}-submit").performScrollTo().performClick()
                } else {
                    compose.onNodeWithTag("v2-option-${earlier.id}-${earlier.answer}").performScrollTo().performClick()
                }
                compose.waitForIdle()
                // A check step shows one question at a time; the footer advances to the next question.
                compose.onNodeWithTag("v2-session-continue").performClick()
                compose.waitForIdle()
            }
            compose.onNodeWithTag("v2-option-${item.id}-три́дцать").performScrollTo().performClick()
            compose.onNodeWithTag("v2-item-feedback-${item.id}").performScrollTo().assertTextEquals("Not quite. Try again. ${item.feedback}")
            assertFalse(item.id in creditItemIds(p, store.v2LearnerView()))
        }
    }
    private fun root() = File(if (File("app").isDirectory) "." else "..")
    private fun pack() = V2PackLoader.parse(File(root(), "app/src/main/assets/content/v2-curriculum.json").readText())
}
