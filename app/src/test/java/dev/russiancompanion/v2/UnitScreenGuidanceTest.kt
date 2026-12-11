package dev.russiancompanion.v2

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.RussianCompanionApplication
import dev.russiancompanion.data.local.LocalStore
import dev.russiancompanion.v2.curriculum.*
import dev.russiancompanion.v2.ui.V2UnitScreen
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Audit F1/F2/F6: the unit screen says what advancing needs, names the missing questions, and placement opens a later unit. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class UnitScreenGuidanceTest {
    @get:Rule val compose = createComposeRule()

    private val pack: V2CurriculumPack by lazy {
        val root = listOf(File("."), File("..")).first { File(it, "app/src/main").exists() }
        V2PackLoader.parse(File(root, "app/src/main/assets/content/v2-curriculum.json").readText())
    }

    private fun store(): LocalStore {
        val context = ApplicationProvider.getApplicationContext<Context>()
        (context.applicationContext as RussianCompanionApplication).closeStartupStoreForTests()
        return LocalStore.openInMemory(context)
    }

    @Test fun missingQuestionsAreNamedAndOpenTheirLessonStep() {
        store().use { store ->
            store.v2SaveProfile(store.v2Profile().copy(onboardingCompleted = true, currentUnitNumber = 1))
            val learner = store.v2LearnerView()
            val unit = pack.unit(1)!!
            val missing = missingRecognitionChecks(pack, unit, learner)
            val gatingItems = unit.objectives.filter { it.kind == "RECOGNITION" && it.gating }
                .flatMap { o -> pack.items.filter { it.objectiveId == o.id } }
            assertEquals(gatingItems.map { it.id }.toSet(), missing.map { it.item.id }.toSet())
            assertTrue(missing.all { it.session != null && it.stepIndex >= 0 })
            var opened: Pair<String, Int>? = null
            compose.setContent {
                V2UnitScreen(pack, learner, 1, {}, {}, {}, {}, {}, onOpenStep = { s, i -> opened = s to i })
            }
            compose.waitUntil(30_000) { compose.onAllNodesWithTag("v2-missing-checks").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag("v2-missing-checks").performScrollTo().assertIsDisplayed()
            compose.onNodeWithTag("v2-unit-test-not-advancement").performScrollTo()
                .assertTextEquals("A passing score here counts toward advancing.")
            val first = missing.first()
            compose.onNodeWithTag("v2-missing-${first.item.id}").performScrollTo().performClick()
            compose.waitForIdle()
            assertEquals(first.session!!.id to first.stepIndex, opened)
        }
    }

    /** Owner decision 12/11/2026: a passed unit test satisfies the in-app check and instruction requirements; a failed one does not. */
    @Test fun aPassedUnitTestSatisfiesTheInAppCheckRequirement() {
        store().use { store ->
            store.v2SaveProfile(store.v2Profile().copy(onboardingCompleted = true, currentUnitNumber = 1))
            val unit = pack.unit(1)!!
            val epoch = store.learnerMutationEpoch()
            fun checkRows() = ordinaryUnitRequirements(pack, unit, store.v2LearnerView()).remaining
                .filter { it.startsWith("Demonstrate") }
            assertTrue(checkRows().isNotEmpty())
            val first = store.startUnitTest(pack, 1, epoch)!!
            first.itemIds.forEachIndexed { i, id -> assertTrue(store.answerUnitTest(pack, first.id, i, "\u0021" + i, epoch) ||
                store.answerUnitTest(pack, first.id, i, pack.item(id)!!.options.first { it != pack.item(id)!!.answer }, epoch)) }
            assertFalse(store.submitUnitTest(pack, first.id, epoch)!!.passed)
            assertTrue(checkRows().isNotEmpty())
            val retake = store.startUnitTest(pack, 1, epoch)!!
            retake.itemIds.forEachIndexed { i, id ->
                val item = pack.item(id)!!
                assertTrue(store.answerUnitTest(pack, retake.id, i, item.typedAnswerKey?.acceptedAnswers?.first() ?: item.answer, epoch))
            }
            assertTrue(store.submitUnitTest(pack, retake.id, epoch)!!.passed)
            assertEquals(emptyList<String>(), checkRows())
            assertTrue(missingRecognitionChecks(pack, unit, store.v2LearnerView()).isEmpty())
            // With the test passed, only the one-tap book self-attestation remains for Unit 1.
            assertEquals(listOf("Self-attest the book work for this unit"), ordinaryUnitRequirements(pack, unit, store.v2LearnerView()).remaining)
            store.v2AttestBook(1, "guidance-test")
            assertTrue(advancementDecision(pack, unit, store.v2LearnerView()).allowed)
        }
    }

    @Test fun placingTheLearnerAtUnit5OpensItWithoutCompletingEarlierUnits() {
        store().use { store ->
            store.v2SaveProfile(store.v2Profile().copy(onboardingCompleted = true, currentUnitNumber = 5, startingPoint = "RESUME_FROM_BOOK"))
            val learner = store.v2LearnerView()
            assertEquals(V2UnitState.CURRENT, unitState(pack, pack.unit(5)!!, learner))
            for (n in 1..4) assertNotEquals(V2UnitState.COMPLETED, unitState(pack, pack.unit(n)!!, learner))
            assertTrue(currentCompletedUnitNumbers(pack, learner).isEmpty())
            // Personal edition (12/11/2026): no unit is ever locked; later units open as Available.
            for (n in 6..30) assertEquals(V2UnitState.AVAILABLE, unitState(pack, pack.unit(n)!!, learner))
        }
    }
}
