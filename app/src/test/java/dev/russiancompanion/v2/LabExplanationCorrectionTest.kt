package dev.russiancompanion.v2

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.russiancompanion.data.local.LocalStore
import dev.russiancompanion.v2.curriculum.*
import dev.russiancompanion.v2.ui.V2App
import dev.russiancompanion.v2.ui.labExplanationSteps
import dev.russiancompanion.v2.ui.V2UiWork
import org.junit.Assert.*
import org.junit.Rule
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class LabExplanationCorrectionTest {
    @Before fun keepFixtureQuestionOrder() {
        V2UiWork.keepPracticeQuestionOrderForTests = true
    }

    @After fun restorePracticeQuestionOrder() {
        V2UiWork.keepPracticeQuestionOrderForTests = false
    }

    @get:Rule val compose = createComposeRule()
    @Test fun wrongGrammarAnswerCanReviewDeclaredTeachingWithoutWritingProgress() = check(8, "grammar", "Grammar Lab", false)
    @Test fun correctVocabularyAnswerCanReviewTeachingAndKeepItsSavedSelection() = check(3, "vocabulary", "Course questions: words and forms", true)
    @Test fun crossUnitDeclarationsCannotRevealFutureTeaching() {
        val p = V2PackLoader.parse(File(if(File("app").isDirectory) "." else "..", "app/src/main/assets/content/v2-curriculum.json").readText())
        val item = p.item("u8-g-availability-0")!!
        val future = p.unit(30)!!.sessions.flatMap { it.steps }.first { it.kind == "TEACH" }
        val changed = p.copy(units = p.units.map { unit -> if (unit.number != 8) unit else unit.copy(objectives = unit.objectives.map {
            if (it.id != item.objectiveId) it else it.copy(instructionStepIds = listOf(future.id), remediationStepIds = listOf(future.id))
        }) })
        assertTrue(labExplanationSteps(changed, item).isEmpty())
    }
    private fun check(number: Int, lab: String, title: String, correct: Boolean) {
        val p = V2PackLoader.parse(File(if(File("app").isDirectory) "." else "..", "app/src/main/assets/content/v2-curriculum.json").readText())
        val context: Context = ApplicationProvider.getApplicationContext()
        LocalStore.openInMemory(context).use { store ->
            store.v2SaveProfile(store.v2Profile().copy(onboardingCompleted = true, currentUnitNumber = number, startingPoint = "RESUME_FROM_BOOK"))
            val candidates = practiceQueue(p, store.v2LearnerView(), lab)
            val objectives = p.unit(number)!!.objectives.map { it.id }.toSet()
            val item = candidates.first { it.objectiveId in objectives && !it.isTypedResponse() }
            val otherCandidates = candidates.filter { it.id != item.id }.map { it.id }.toSet()
            val labPack = p.copy(items = p.items.filterNot { it.id in otherCandidates })
            val answer = if (correct) item.answer else item.options.first { it != item.answer }
            store.v2RecordGovernedAttempt(prepareGovernedAttempt(labPack, item.id, answer, OPTIONAL_PRACTICE, practiceStepId(lab), "2026-10-12T22:00")!!)
            val before = store.v2LearnerView()
            val owner = p.units.single { unit -> unit.objectives.any { it.id == item.objectiveId } }
            val objective = owner.objectives.single { it.id == item.objectiveId }
            val teaching = owner.sessions.flatMap { it.steps }.filter { it.id in objective.instructionStepIds && it.kind == "TEACH" }
            assertTrue(teaching.isNotEmpty())
            compose.setContent { V2App(store = store, pack = labPack, onRetryOpen = {}) }
            compose.onNodeWithText("Practice").performClick()
            compose.onNodeWithText(title).performScrollTo().performClick()
            compose.onNodeWithTag("v2-lab-review").performScrollTo().performClick()
            teaching.forEach { compose.onNodeWithTag("v2-lab-explanation-${it.id}").performScrollTo().assertTextEquals(it.body) }
            teaching.flatMap { it.exampleIds }.distinct().forEach { id ->
                compose.onNodeWithTag("v2-lab-explanation-example-$id").performScrollTo().assertTextEquals(p.example(id)!!.display)
            }
            compose.onNodeWithTag("v2-lab-close-explanation").performScrollTo().performClick()
            compose.onNodeWithTag("v2-lab-option-$answer").performScrollTo().assertIsSelected()
            assertEquals(before, store.v2LearnerView())
            assertTrue(store.v2StepProgress().isEmpty())
            assertTrue(creditItemIds(labPack, store.v2LearnerView()).isEmpty())
        }
    }
}
