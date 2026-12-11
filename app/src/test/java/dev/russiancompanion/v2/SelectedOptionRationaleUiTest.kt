package dev.russiancompanion.v2

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.data.local.LocalStore
import dev.russiancompanion.v2.curriculum.*
import dev.russiancompanion.v2.ui.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Actual UI regressions, not qualified assessment or physical accessibility acceptance. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SelectedOptionRationaleUiTest {
    @Before fun keepFixtureQuestionOrder() {
        V2UiWork.keepPracticeQuestionOrderForTests = true
    }

    @After fun restorePracticeQuestionOrder() {
        V2UiWork.keepPracticeQuestionOrderForTests = false
    }

    @get:Rule val compose = createComposeRule()

    @Test fun lessonExplainsEachSelectedWrongValueWithoutChangingGradingOrCommonFeedback() {
        val p = Unit8PresentFixtures.pack
        val item = p.item("u7-i-endings-4")!!
        val located = p.units.flatMap { it.sessions }.first { s ->
            s.steps.any { item.id in it.itemIds && it.kind == "CHECK" }
        }
        val index = located.steps.indexOfFirst { item.id in it.itemIds && it.kind == "CHECK" }
        val step = located.steps[index]
        val selected = mutableStateOf(selectionsBefore(p, step, item.id))
        LocalStore.openInMemory(context()).use { store ->
            store.v2SaveProfile(store.v2Profile().copy(onboardingCompleted = true, currentUnitNumber = 7))
            compose.setContent {
                V2SessionScreen(p, store.v2LearnerView(), located.id, index, false, selected.value,
                    emptySet(), emptySet(), emptyMap(), {}, { _, _ -> }, { id, value, stepId ->
                        store.v2RecordGovernedAttempt(prepareGovernedAttempt(p, id, value,
                            PRESCRIBED_CHECK, stepId, "rationale-host")!!)
                        selected.value = selected.value + (governedSelectionKey(stepId, id) to value)
                        true
                    }, { _, _ -> }, { _, _ -> }, { _, _ -> }, { _, _ -> }, {}, {}, {}, { _, _ -> }, {})
            }
            for (wrong in item.options.filter { it != item.answer }) {
                val rationale = diagnosticRationale(item, wrong)
                val tag = "v2-option-${item.id}-$wrong"
                compose.onNodeWithTag(tag).performScrollTo().performClick()
                compose.onNodeWithTag(tag).assertIsSelected()
                compose.onNodeWithTag("v2-item-feedback-${item.id}")
                    .performScrollTo().assertTextEquals("Not quite. Try again. ${item.feedback}")
                compose.onNodeWithTag("v2-item-rationale-${item.id}")
                    .performScrollTo().assertTextEquals(rationale).assertIsDisplayed()
                assertFalse(store.v2Attempts().last().correct)
                assertFalse(item.id in creditItemIds(p, store.v2LearnerView()))
            }
            compose.onNodeWithTag("v2-option-${item.id}-${item.answer}").performScrollTo().performClick()
            compose.onNodeWithTag("v2-item-feedback-${item.id}").performScrollTo().assertTextEquals("Recorded as correct. ${item.feedback}")
            compose.onNodeWithTag("v2-item-rationale-${item.id}").assertDoesNotExist()
            assertTrue(store.v2Attempts().last().correct)
            assertEquals(item.answer, store.v2Attempts().last().selected)
            assertEquals(step.id, store.v2Attempts().last().stepId)
        }
    }

    @Test fun optionalPracticeExplainsTheSubmittedWrongValueWithoutRequiredCredit() {
        val p = Unit8PresentFixtures.pack
        LocalStore.openInMemory(context()).use { store ->
            // Mixed Practice revisits completed units; establish their real governed histories.
            Unit8PresentFixtures.prepare(store, through = 7)
            assertEquals((1..7).toSet(), currentCompletedUnitNumbers(p, store.v2LearnerView()))
            val requiredCreditBeforePractice = creditItemIds(p, store.v2LearnerView())
            val stepsBeforePractice = store.v2StepProgress()
            // Seed another lab's genuine optional miss so Mixed Practice prioritizes an existing
            // specific explanation, rather than the separately tested defective adverb rationale.
            val target = p.item("u7-i-endings-4")!!
            val targetWrong = target.options.first { it != target.answer }
            store.v2RecordGovernedAttempt(prepareGovernedAttempt(p, target.id, targetWrong,
                OPTIONAL_PRACTICE, practiceStepId("grammar"), "rationale-seed")!!)
            val attemptsBeforeSelection = store.v2Attempts()
            val learner = mutableStateOf(store.v2LearnerView())
            val item = practiceQueue(p, learner.value, "mixed").first()
            assertEquals(target.id, item.id)
            val wrong = item.options.first { it != item.answer }
            val rationale = diagnosticRationale(item, wrong)
            compose.setContent {
                V2LabScreen(p, learner.value, "mixed", emptySet(), {}, { id, value ->
                    store.v2RecordGovernedAttempt(prepareGovernedAttempt(p, id, value,
                        OPTIONAL_PRACTICE, practiceStepId("mixed"), "rationale-host")!!)
                    learner.value = store.v2LearnerView()
                    true
                })
            }
            compose.waitUntil(30_000) { compose.onAllNodesWithTag("v2-lab-option-$wrong").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag("v2-lab-option-$wrong").performScrollTo().performClick()
            assertEquals(attemptsBeforeSelection, store.v2Attempts())
            compose.onNodeWithTag("v2-lab-submit").performClick()
            compose.onNodeWithTag("v2-lab-feedback").performScrollTo()
                .assertTextEquals("Not quite. Try again. ${item.feedback}")
            compose.onNodeWithTag("v2-lab-rationale").performScrollTo().assertTextEquals(rationale).assertIsDisplayed()
            assertEquals(attemptsBeforeSelection.size + 1, store.v2Attempts().size)
            assertEquals(wrong, store.v2Attempts().last().selected)
            assertFalse(store.v2Attempts().last().correct)
            assertEquals(requiredCreditBeforePractice, creditItemIds(p, store.v2LearnerView()))
            assertEquals(stepsBeforePractice, store.v2StepProgress())
        }
    }

    @Test fun optionalPracticeBadRationaleFallsBackToItsExplanationLink() {
        val live = Unit8PresentFixtures.pack
        LocalStore.openInMemory(context()).use { store ->
            // A placed current unit is available for optional practice without fabricated earlier credit.
            store.v2SaveProfile(store.v2Profile().copy(onboardingCompleted = true, currentUnitNumber = 7))
            val learner = mutableStateOf(store.v2LearnerView())
            val candidates = practiceQueue(live, learner.value, "grammar")
            val objectives = live.unit(7)!!.objectives.map { it.id }.toSet()
            val first = candidates.first { it.objectiveId in objectives && !it.isTypedResponse() }
            val otherCandidates = candidates.filter { it.id != first.id }.map { it.id }.toSet()
            val firstWrong = first.options.first { it != first.answer }
            // T15b rewrote the live Unit 7 pair-frame rationales; a retired pair-frame rationale naming a different
            // shown form is the fixture for the fallback.
            val other = if (first.promptLetter == "хорошо") "быстро" else "хорошо"
            val retired = "The frozen source pairs the shown form \"$other\" with the admitted gloss \"$firstWrong\"."
            val p = live.copy(items = live.items.filterNot { it.id in otherCandidates }.map { candidate ->
                if (candidate.id != first.id) candidate
                else candidate.copy(distractorRationales = candidate.options.map { if (it == firstWrong) retired else "" })
            })
            val item = p.item(first.id)!!
            val wrong = firstWrong
            assertTrue(diagnosticRationale(item, wrong).contains("pairs the shown form"))
            compose.setContent {
                V2LabScreen(p, learner.value, "grammar", emptySet(), {}, { id, value ->
                    store.v2RecordGovernedAttempt(prepareGovernedAttempt(p, id, value,
                        OPTIONAL_PRACTICE, practiceStepId("grammar"), "rationale-host")!!)
                    learner.value = store.v2LearnerView()
                    true
                })
            }
            compose.waitUntil(30_000) { compose.onAllNodesWithTag("v2-lab-option-$wrong").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag("v2-lab-option-$wrong").performScrollTo().performClick()
            assertTrue(store.v2Attempts().isEmpty())
            compose.onNodeWithTag("v2-lab-submit").performClick()
            compose.onNodeWithTag("v2-lab-feedback").performScrollTo()
                .assertTextEquals("Not quite. Try again. ${item.feedback}")
            compose.onNodeWithTag("v2-lab-rationale").assertDoesNotExist()
            compose.onNodeWithTag("v2-lab-review").performScrollTo().assertHasClickAction().performClick()
            val teaching = labExplanationSteps(p, item).first { it.kind == "TEACH" }
            compose.onNodeWithTag("v2-lab-explanation-${teaching.id}").performScrollTo().assertIsDisplayed()
            assertEquals(wrong, store.v2Attempts().last().selected)
            assertFalse(store.v2Attempts().last().correct)
            assertTrue(creditItemIds(p, store.v2LearnerView()).isEmpty())
            assertTrue(store.v2StepProgress().isEmpty())
        }
    }

    @Test fun assignedReviewExplainsTheSelectedWrongValueWithoutCompletingItsSlot() {
        val p = Unit8PresentFixtures.pack
        LocalStore.openInMemory(context()).use { store ->
            Unit8PresentFixtures.prepare(store)
            val assignment = store.openCumulativeReview(p, 8, store.learnerMutationEpoch())!!
            val index = assignment.slots.indexOfFirst { it.itemId == "u7-i-endings-4" }
            assertTrue(index >= 0)
            val item = p.item(assignment.slots[index].itemId)!!
            val wrong = item.options.first { it != item.answer }
            val rationale = diagnosticRationale(item, wrong)
            val learner = mutableStateOf(store.v2LearnerView())
            compose.setContent {
                V2CumulativeReviewScreen(p, learner.value, 8, false, {}, {}, {}, { id, slot, value ->
                    assertTrue(store.answerCumulativeReview(p, id, slot, value, store.learnerMutationEpoch()))
                    learner.value = store.v2LearnerView()
                }, {}, {}, {})
            }
            val tag = "v2-review-option-$index-$wrong"
            compose.waitUntil(30_000) { compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag(tag).performScrollTo().performClick()
            compose.onNodeWithTag("v2-review-feedback-$index").performScrollTo()
                .assertTextEquals("Try again. ${item.feedback}") // T16-n2 (D31c): the review-copy message (was "Not quite. Try again.")
            compose.onNodeWithTag("v2-review-rationale-$index").performScrollTo().assertTextEquals(rationale).assertIsDisplayed()
            assertEquals(wrong, store.cumulativeReviewHistory().second.last().selected)
            assertFalse(index in completedReviewSlots(p, assignment, store.cumulativeReviewHistory().second))
            assertEquals(assignment, store.cumulativeReviewHistory().first.single { it.id == assignment.id })
        }
    }

    @Test fun lessonOptionHasMergedLabelRoleSelectionAndClickSemantics() {
        val p = Unit8PresentFixtures.pack
        val item = p.item("u7-i-endings-4")!!
        val session = p.units.flatMap { it.sessions }.first { s -> s.steps.any { item.id in it.itemIds && it.kind == "CHECK" } }
        val index = session.steps.indexOfFirst { item.id in it.itemIds && it.kind == "CHECK" }
        val selected = mutableStateOf(selectionsBefore(p, session.steps[index], item.id))
        LocalStore.openInMemory(context()).use { store ->
            compose.setContent {
                V2SessionScreen(p, store.v2LearnerView(), session.id, index, false, selected.value,
                    emptySet(), emptySet(), emptyMap(), {}, { _, _ -> }, { id, value, stepId ->
                        selected.value = selected.value + (governedSelectionKey(stepId, id) to value); true
                    }, { _, _ -> }, { _, _ -> }, { _, _ -> }, { _, _ -> }, {}, {}, {}, { _, _ -> }, {})
            }
            for (option in item.options) {
                val row = compose.onNodeWithTag("v2-option-${item.id}-$option").performScrollTo()
                val config = row.fetchSemanticsNode().config
                assertEquals(option, config[SemanticsProperties.Text].joinToString("") { it.text })
                assertEquals(Role.RadioButton, config[SemanticsProperties.Role])
                assertFalse(config[SemanticsProperties.Selected])
                assertNotNull(config[SemanticsActions.OnClick].action)
            }
            compose.onNodeWithTag("v2-option-${item.id}-${item.answer}").performScrollTo().performClick().assertIsSelected()
            assertTrue(store.v2Attempts().isEmpty())
        }
    }

    private fun diagnosticRationale(item: V2CheckItem, wrong: String): String {
        val rationale = item.distractorRationales[item.options.indexOf(wrong)]
        assertTrue("Fixture needs a distinct existing wrong-option explanation", rationale.isNotBlank() && rationale !in item.feedback)
        return rationale
    }
    private fun context(): Context = ApplicationProvider.getApplicationContext()
}
