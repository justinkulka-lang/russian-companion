package dev.russiancompanion.v2

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.data.local.LocalStore
import dev.russiancompanion.v2.backup.*
import dev.russiancompanion.v2.curriculum.*
import dev.russiancompanion.v2.ui.*
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.io.File

/** A2-32 binder SELF_CHECK, A2-33 tutor task and A2-34 unit test, with English-only fixtures (MA2-162). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class UnitTestAndBinderTest {
    @get:Rule val compose = createComposeRule()
    @After fun reset() { V2UiWork.blockForTests = null }

    @Test fun currentPackReportsWhyNoUnitTestExistsInsteadOfNarrowingTheRule() {
        val p = pack()
        // T14-b: Units 1-2 carry typed items (owner decision), so each has a unit test meeting A2-34.
        for (unit in p.units) {
            // T15b: Unit 7 reaches 48 checked items with 15 typed, so it also has a unit test.
            // T15c: Unit 8 reaches 28 checked items with 9 typed, so it also has a unit test.
            // T15d: Unit 9 reaches 50 checked items with 15 typed, so it also has a unit test.
            // T15e: Unit 10 reaches 32 checked items with 10 typed, so it also has a unit test.
            // T16: Unit 11 reaches 20 checked items with 12 typed, so it also has a unit test (was <= 10).
            // T16b: Unit 12 reaches 20 checked items with 8 typed, so it also has a unit test (was <= 11).
            // T16c: Unit 13 reaches 20 checked items with 11 typed, so it also has a unit test (was <= 12).
            // T16d: Unit 14 reaches 20 checked items with 14 typed (was <= 13); T16e: Unit 15 likewise (was <= 14).
            // T17a: Unit 16 reaches 20 checked items with 8 typed (was <= 15); T17b: Unit 17 reaches 36 checked items with 11 typed (was <= 16).
            // T17c: Unit 18 reaches 20 checked items with 16 typed (was <= 17). T17d: Unit 19 reaches 20 checked items with 12 typed (was <= 18).
            // T17e: Unit 20 reaches 20 checked items with 12 typed (was <= 19).
            // T18a-2 expectation change (owner decision D54e), old -> new: <= 20 -> <= 21; Unit 21 reaches 21 checked items with 15 typed.
            // T18b expectation change (owner decision D56c), old -> new: <= 21 -> <= 22; Unit 22 reaches 20 checked items with 6 typed.
            // T18c-2 expectation change (D57e, D61): old -> new
            // Units 1–22 -> Units 1–23 have unit test plans.
            // T18d (D62): Units 1–23 -> Units 1–24 have a unit test plan.
            // T18e (D64): Units 1–24 -> Units 1–25 have a unit test plan.
            // T19a (D70): Units 1–25 -> Units 1–26 have a unit test plan. Unit 26 reaches 25 checked items with 10 typed.
            // T19d (D77d): Units 1–27 and Unit 29 have a unit test plan.
            // T19c integration: 29 -> 30 units with test plans.
            assertNotNull(unitTestPlan(p, unit))
            assertNull(unitTestUnavailableReason(p, unit))
        }
        unitTestPlan(p, p.unit(1)!!)!!.let { assertEquals(10, it.itemIds.size); assertEquals(3, it.typedCount) }
        unitTestPlan(p, p.unit(2)!!)!!.let { assertEquals(16, it.itemIds.size); assertEquals(5, it.typedCount) }
        // T14-b: Units 3-4 reach 20 checked items with 6 typed.
        // T14-c: Unit 5 likewise; later blocks have no typed items yet.
        for (n in 3..4) unitTestPlan(p, p.unit(n)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(6, it.typedCount) }
        // T21-FIX (D90) expectation change, old -> new: Unit 5 typed 6 -> 7; T21-FIX-A adds typed prepositional production.
        unitTestPlan(p, p.unit(5)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(7, it.typedCount) }
        // T15a: Unit 6 reaches 23 checked items with 8 typed.
        unitTestPlan(p, p.unit(6)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(8, it.typedCount) }
        unitTestPlan(p, p.unit(7)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(15, it.typedCount) }
        unitTestPlan(p, p.unit(8)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(9, it.typedCount) }
        unitTestPlan(p, p.unit(9)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(15, it.typedCount) }
        unitTestPlan(p, p.unit(10)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(10, it.typedCount) }
        unitTestPlan(p, p.unit(11)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(12, it.typedCount) }
        unitTestPlan(p, p.unit(12)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(8, it.typedCount) }
        unitTestPlan(p, p.unit(13)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(11, it.typedCount) }
        unitTestPlan(p, p.unit(14)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(14, it.typedCount) }
        unitTestPlan(p, p.unit(15)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(14, it.typedCount) }
        unitTestPlan(p, p.unit(16)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(8, it.typedCount) }
        // T17f expectation change (CC028, D50c/D50f): u17-i-age-2 is a typed check, so Unit 17 has 12 typed (was 11).
        unitTestPlan(p, p.unit(17)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(12, it.typedCount) }
        unitTestPlan(p, p.unit(18)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(16, it.typedCount) }
        unitTestPlan(p, p.unit(19)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(12, it.typedCount) }
        unitTestPlan(p, p.unit(20)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(12, it.typedCount) }
        unitTestPlan(p, p.unit(21)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(15, it.typedCount) } // T18a-2
        unitTestPlan(p, p.unit(22)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(6, it.typedCount) } // T18b
        // T15b: Unit 7 now has typed items. T15c: Unit 8 too. T15d: Unit 9 too. T15e: Unit 10 too. T16: Unit 11 too. T16b: Unit 12
        // too; T16c: Unit 13 too; T16d: Unit 14 too; T16e: Unit 15 too; T17a: Unit 16 too; T17b: Unit 17 too; T17c: Unit 18 too; T17d: Unit 19 too. Units 11-19 all have unit tests. Units 20-21 have
        // fewer than 10 checked items, so Unit 22 (14 checks) is now the first unit whose only shortfall is having no typed items
        // (was Unit 17; before that Unit 16, then Unit 12).
        // T17c: Unit 19 (8 checks) is now the first unit below the minimum (was Unit 18, which now has a unit test). T17d: Unit 20
        // (8 checks) is (was Unit 19, which now has a unit test).
        // T17e: Unit 21 is now the first unit below the minimum (was Unit 20, which now has a unit test).
        // T18a-2 expectation change (owner decision D54e), old -> new: Unit 21 below the minimum -> Unit 21 has a unit test (21 checked,
        // 15 typed); Unit 22 (14 checks, 0 typed) is the first unit without one.
        assertNull(unitTestUnavailableReason(p, p.unit(21)!!))
        // T18b expectation change (owner decision D56c), old -> new: Unit 22 (0 typed items) -> Unit 22 has a unit test; Unit 23
        // (12 checks, 0 typed) is now the first unit whose only shortfall is having no typed items.
        assertNull(unitTestUnavailableReason(p, p.unit(22)!!))
        // T18c-2 expectation change (D57e, D61): old -> new
        // Unit 23 unavailable with zero typed items -> 20 checked items, including 10 typed.
        unitTestPlan(p, p.unit(23)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(10, it.typedCount) }
        assertNull(unitTestUnavailableReason(p, p.unit(23)!!))
        // T18d (D62): Unit 24 without a plan -> 20 items, eight typed.
        unitTestPlan(p, p.unit(24)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(8, it.typedCount) }
        // T18e (D64): Unit 25 without a plan -> 23 items, seven typed.
        assertNull(unitTestUnavailableReason(p, p.unit(24)!!))
        // T18de (D67): 23 source checks -> capped plan of 20, including all seven typed checks.
        unitTestPlan(p, p.unit(25)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(7, it.typedCount) }
        assertNull(unitTestUnavailableReason(p, p.unit(25)!!))
        // T19a (D70): Unit 26 without a plan -> 20 items, ten typed.
        unitTestPlan(p, p.unit(26)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(10, it.typedCount) }
        assertNull(unitTestUnavailableReason(p, p.unit(26)!!))
        // T19b (D77b): Unit 27 without a plan -> 17 gating items, nine typed (present-passive stays non-gating).
        unitTestPlan(p, p.unit(27)!!)!!.let { assertEquals(17, it.itemIds.size); assertEquals(9, it.typedCount) }
        assertNull(unitTestUnavailableReason(p, p.unit(27)!!))
        // T19c (D77c): Unit 28 without a plan -> 20 items, 14 typed.
        unitTestPlan(p, p.unit(28)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(14, it.typedCount) }
        assertNull(unitTestUnavailableReason(p, p.unit(28)!!))
        // T19d (D77d): Unit 29 plan includes nine typed bookish-note forms (cap 20).
        unitTestPlan(p, p.unit(29)!!)!!.let { assertEquals(20, it.itemIds.size); assertEquals(9, it.typedCount) }
        assertNull(unitTestUnavailableReason(p, p.unit(29)!!))
        // T19e (D77e): Unit 30 now has a unit-test plan.
        assertNotNull(unitTestPlan(p, p.unit(30)!!))
        assertNull(unitTestUnavailableReason(p, p.unit(30)!!))
        val few = p.copy(units = p.units.map { if (it.number != 2) it else it.copy(objectives = it.objectives.map { o -> o.copy(checkItemIds = o.checkItemIds.take(2)) }) })
        assertTrue(unitTestUnavailableReason(few, few.unit(2)!!)!!.contains("at least 10 are needed"))
        assertTrue(courseworkDefects(p).isEmpty())
    }

    @Test fun allUnitTestsPermuteChoicesAndScoreSavedText() {
        val p = pack()
        assertEquals((1..30).toList(), p.units.map { it.number })
        var choices = 0
        var firstCorrect = 0
        for (unit in p.units) {
            val plan = checkNotNull(unitTestPlan(p, unit))
            val attempt = V2UnitTestAttempt("attempt", unit.number, plan.digest, plan.itemIds, plan.passMarkPercent)
            for ((index, id) in plan.itemIds.withIndex()) {
                val item = checkNotNull(p.item(id))
                if (item.isTypedResponse()) continue
                val presented = unitTestPresentedOptions(item, unit.number)
                assertEquals(item.options.sorted(), presented.sorted())
                assertEquals(presented, unitTestPresentedOptions(item.copy(options = item.options.reversed()), unit.number))
                val wrong = presented.first { it != item.answer }
                assertEquals(1, scoreUnitTest(p, attempt.copy(answers = listOf(V2UnitTestAnswer(index, item.answer)))))
                assertEquals(0, scoreUnitTest(p, attempt.copy(answers = listOf(V2UnitTestAnswer(index, wrong)))))
                choices++
                if (presented.first() == item.answer) firstCorrect++
            }
        }
        assertTrue("Correct option first in $firstCorrect of $choices choice questions", choices > 0 && firstCorrect * 2 <= choices)
    }

    @Test fun planUsesTenToTwentyUnitItemsWithAtLeastThirtyPercentTypedAndAFixedPassMark() {
        val f = fixture(typed = 6)
        val plan = unitTestPlan(f, f.unit(4)!!)!!
        assertEquals(20, plan.itemIds.size); assertEquals(6, plan.typedCount); assertEquals(UNIT_TEST_PASS_PERCENT, plan.passMarkPercent)
        assertEquals(plan, unitTestPlan(f, f.unit(4)!!))
        assertTrue(plan.itemIds.all { id -> f.unit(4)!!.objectives.any { id in it.checkItemIds } })
        assertEquals("20 checked items, 6 typed. Pass mark: 80 percent.", unitTestSummary(plan))
        // Fewer typed items shrink the test to keep the typed share; below 10 items there is no test.
        val small = fixture(typed = 4)
        unitTestPlan(small, small.unit(4)!!)!!.let { assertEquals(13, it.itemIds.size); assertEquals(4, it.typedCount) }
        val none = fixture(typed = 2)
        assertNull(unitTestPlan(none, none.unit(4)!!))
        assertTrue(unitTestUnavailableReason(none, none.unit(4)!!)!!.contains("30 percent"))
        assertTrue(unitTestPasses(16, 20, 80)); assertFalse(unitTestPasses(15, 20, 80))
        // A changed reviewed key changes the plan identity.
        val changed = f.copy(items = f.items.map { if (it.id == "fixture-typed-0") it.copy(prompt = it.prompt + " Changed.") else it })
        assertNotEquals(plan.digest, unitTestPlan(changed, changed.unit(4)!!)!!.digest)
    }

    @Test fun attemptsScoreOnceRouteAFailToRemediationAllowRetakeAndSurviveCurrentBackupRestore() {
        val f = fixture(typed = 6)
        LocalStore.openInMemory(context()).use { s ->
            ready(f, s)
            val epoch = s.learnerMutationEpoch()
            val attemptsBefore = s.v2LearnerView().governedAttempts
            val reviewBefore = s.cumulativeReviewHistory()
            val first = s.startUnitTest(f, 4, epoch)!!
            assertEquals(first, s.startUnitTest(f, 4, epoch))
            assertNull(s.submitUnitTest(f, first.id, epoch))
            assertFalse(s.answerUnitTest(f, first.id, 0, "", epoch))
            assertFalse(s.answerUnitTest(f, first.id, 99, "x", epoch))
            first.itemIds.forEachIndexed { index, id -> assertTrue(s.answerUnitTest(f, first.id, index, if (index < 5) wrong(f, id) else right(f, id), epoch)) }
            val failed = s.submitUnitTest(f, first.id, epoch)!!
            assertEquals(15, failed.correctCount); assertFalse(failed.passed); assertTrue(failed.submittedOrder > 0)
            assertFalse(s.answerUnitTest(f, first.id, 0, right(f, first.itemIds[0]), epoch))
            assertNull(s.submitUnitTest(f, first.id, epoch))
            assertTrue(unitTestRemediation(f, failed).isNotEmpty())
            assertTrue(unitTestRemediation(f, failed).all { (o, step) -> step in o.remediationStepIds })
            // Unit-test answers are their own record: no prescribed credit, no review answers.
            assertEquals(attemptsBefore, s.v2LearnerView().governedAttempts)
            assertEquals(reviewBefore, s.cumulativeReviewHistory())
            val retake = s.startUnitTest(f, 4, epoch)!!
            assertNotEquals(first.id, retake.id)
            retake.itemIds.forEachIndexed { index, id -> assertTrue(s.answerUnitTest(f, retake.id, index, right(f, id), epoch)) }
            val passed = s.submitUnitTest(f, retake.id, epoch)!!
            assertTrue(passed.passed); assertEquals(20, passed.correctCount); assertTrue(passed.submittedOrder > failed.submittedOrder)
            // A content change makes an open attempt stale; starting again replaces it.
            val open = s.startUnitTest(f, 4, epoch)!!
            val changed = f.copy(items = f.items.map { if (it.id == "fixture-typed-0") it.copy(prompt = it.prompt + " Changed.") else it })
            assertFalse(unitTestAttemptCurrent(changed, open))
            assertFalse(s.answerUnitTest(changed, open.id, 0, right(changed, open.itemIds[0]), epoch))
            val fresh = s.startUnitTest(changed, 4, epoch)!!
            assertNotEquals(open.id, fresh.id)
            assertEquals(1, s.v2LearnerView().unitTestAttempts.count { it.submittedOrder == 0L })

            val document = s.governedLearnerDocument()
            assertEquals(3, document.unitTestAttempts.size)
            val bytes = ByteArrayOutputStream()
            writeGovernedBackup(bytes, "dev.russiancompanion", f.packId, f.packVersion, "FOLLOW_SYSTEM", document, emptyList())
            val temp = File(context().cacheDir, "unit-test-${System.nanoTime()}")
            try {
                val read = readGovernedBackup(bytes.toByteArray().inputStream(), "dev.russiancompanion", f.packId, f.packVersion, temp) as BackupReadResult.Valid
                assertEquals(document, read.backup.document)
                LocalStore.openInMemory(context()).use { target ->
                    assertEquals(GovernedReplaceOutcome.REPLACED, target.replaceGovernedLearner(read.backup.document, emptyList()))
                    assertEquals(document.unitTestAttempts.toSet(), target.v2LearnerView().unitTestAttempts.toSet())
                    val before = target.governedLearnerFingerprint()
                    val forgedPass = document.copy(unitTestAttempts = document.unitTestAttempts.map { if (it.id == failed.id) it.copy(passed = true) else it })
                    val twoOpen = document.copy(unitTestAttempts = document.unitTestAttempts + fresh.copy(id = "second-open"))
                    for (bad in listOf(forgedPass, twoOpen)) {
                        assertEquals(GovernedReplaceOutcome.UNCHANGED, target.replaceGovernedLearner(bad, emptyList()))
                        assertEquals(before, target.governedLearnerFingerprint())
                    }
                }
            } finally { temp.deleteRecursively() }
        }
    }

    @Test fun binderSelfCheckIsRecordedAsSelfCheckOnlyAndTutorTaskNamesWhatToBring() {
        val f = fixture(typed = 6)
        val p = pack()
        assertNotEquals(V2Validator.unitContentReviewDigest(p, 4), V2Validator.unitContentReviewDigest(f, 4))
        assertEquals(V2Validator.unitContentReviewDigest(p, 5), V2Validator.unitContentReviewDigest(f, 5))
        assertTrue(courseworkDefects(f).isEmpty())
        val bad = f.copy(units = f.units.map { if (it.number == 4) it.copy(binderTask = it.binderTask!!.copy(objectiveIds = listOf("obj-u3-gender")),
            tutorTask = V2TutorTask("t", " ")) else it })
        assertEquals(2, courseworkDefects(bad).size)
        LocalStore.openInMemory(context()).use { s ->
            ready(f, s)
            val epoch = s.learnerMutationEpoch()
            // A unit without a binder task records no self-check.
        assertFalse(s.recordBinderSelfCheck(p.copy(units = p.units.map { if (it.number == 4) it.copy(binderTask = null) else it }), 4, "now", epoch))
            val unit = f.unit(4)!!
            val entry = { unitAssignmentChecklist(f, unit, s.v2LearnerView()).single { it.kind == V2AssignmentKind.BINDER_TASK } }
            assertEquals(V2AssignmentStatus.TODO, entry().status)
            assertTrue(s.recordBinderSelfCheck(f, 4, "now", epoch))
            assertEquals(V2AssignmentStatus.DONE, entry().status)
            // T16c-n2 (D37a): the note is a plain instruction (was "Self-check only; not shown as demonstrated ability.").
            assertEquals("Check this yourself against the model answer.", entry().detail)
            // A self-check is never demonstrated ability: progress and objective states are unchanged.
            val view = s.v2LearnerView()
            assertEquals(currentCompletedUnitNumbers(f, view.copy(binderSelfChecks = emptyList())), currentCompletedUnitNumbers(f, view))
            unit.objectives.forEach { assertEquals(objectiveState(it, view.copy(binderSelfChecks = emptyList()), f), objectiveState(it, view, f)) }
            val edited = f.copy(units = f.units.map { if (it.number == 4) it.copy(binderTask = it.binderTask!!.copy(prompt = "A different fixture prompt.")) else it })
            assertFalse(binderSelfCheckCurrent(edited, view.binderSelfChecks.single()))
            assertNull(binderSelfChecksDefect(view.binderSelfChecks))
            assertNotNull(binderSelfChecksDefect(view.binderSelfChecks + view.binderSelfChecks))
        }
    }

    @Test fun unitScreenAndTestScreenShowPassMarkFirstHideResultsUntilSubmitAndOfferRemediationAndRetake() {
        val f = fixture(typed = 6)
        LocalStore.openInMemory(context()).use { s ->
            ready(f, s)
            compose.setContent { V2App(s, f, {}) }
            waitTag("v2-continue")
            compose.onNodeWithText("Course").performClick()
            waitTag("v2-course-intro"); compose.onNode(hasScrollToIndexAction()).performScrollToIndex(4)
            waitTag("v2-unit-row-4"); compose.onNodeWithTag("v2-unit-row-4").performClick()
            waitTag("v2-binder-prompt"); compose.onNodeWithTag("v2-binder-prompt").performScrollTo().assertTextEquals("Write three fixture sentences about the unit topic.")
            compose.onNodeWithTag("v2-tutor-task").performScrollTo().assertTextEquals("Optional tutor task: bring your three fixture sentences")
            compose.onNodeWithTag("v2-binder-self-check").performScrollTo().performClick()
            waitTag("v2-binder-model"); compose.onNodeWithTag("v2-binder-model").performScrollTo().assertTextEquals("Model answer for comparison: Three short fixture sentences.")
            compose.onNodeWithTag("v2-unit-test-summary").performScrollTo().assertTextEquals("20 checked items, 6 typed. Pass mark: 80 percent.")
            compose.onNodeWithTag("v2-unit-test-open").performScrollTo().performClick()
            waitTag("v2-unit-test-passmark"); compose.onNodeWithTag("v2-unit-test-passmark").assertTextEquals("20 checked items, 6 typed. Pass mark: 80 percent.")
            compose.onNodeWithTag("v2-unit-test-start").performClick()
            waitTag("v2-unit-test-count")
            val attempt = s.v2LearnerView().unitTestAttempts.single()
            attempt.itemIds.forEachIndexed { index, id ->
                val item = f.item(id)!!
                val value = if (index < 5) wrong(f, id) else right(f, id)
                if (index < attempt.itemIds.lastIndex) {
                    val next = f.item(attempt.itemIds[index + 1])!!
                    compose.onNodeWithText("${index + 2}. ${next.prompt}", useUnmergedTree = true).assertDoesNotExist()
                }
                if (item.isTypedResponse()) {
                    compose.onNodeWithTag("v2-test-typed-$index").performScrollTo().performTextReplacement(value)
                    if (index == 0) {
                        compose.onNodeWithText("Practice").performClick()
                        compose.onNodeWithText("Discard your answer?").assertIsDisplayed()
                        compose.onNodeWithText("Keep editing").performClick()
                        compose.onNodeWithTag("v2-test-typed-0").assertTextContains(value)
                    }
                    compose.onNodeWithTag("v2-test-typed-save-$index").performScrollTo().performClick()
                } else {
                    // A tap only selects; nothing is stored until "Save answer".
                    compose.onNodeWithTag("v2-test-option-$index-$value").performScrollTo().performClick()
                    compose.waitForIdle()
                    assertEquals(index, s.v2LearnerView().unitTestAttempts.single().answers.size)
                    compose.onNodeWithTag("v2-test-choice-save-$index").performScrollTo().assertIsEnabled().performClick()
                }
                compose.waitUntil(30_000) { s.v2LearnerView().unitTestAttempts.single().answers.size == index + 1 }
                if (index < attempt.itemIds.lastIndex) {
                    compose.onNodeWithText("Next question").performScrollTo().performClick()
                }
                if (index == 0) {
                    compose.onNodeWithText("Previous question").performScrollTo().performClick()
                    compose.onNodeWithTag("v2-test-typed-0").assertTextContains(value)
                    compose.onNodeWithText("Next question").performScrollTo().performClick()
                }
            }
            assertTrue(compose.onAllNodesWithText("Not quite. Try again.", substring = true).fetchSemanticsNodes().isEmpty())
            compose.onNodeWithTag("v2-unit-test-submit").performScrollTo().assertIsEnabled().performClick()
            waitTag("v2-unit-test-result")
            compose.onNodeWithTag("v2-unit-test-result").assertTextEquals("15 of 20 correct. Pass mark 80 percent. Not passed.")
            // Per-question review: each saved answer exactly as stored, the key, and the grade.
            val submitted = s.v2LearnerView().unitTestAttempts.single()
            submitted.itemIds.forEachIndexed { index, id ->
                val verdict = if (index < 5) "Wrong" else "Correct"
                val saved = if (index < 5) wrong(f, id) else right(f, id)
                compose.onNodeWithTag("v2-review-row-${index + 1}").performScrollTo()
                    .assertTextEquals("You saved: «$saved» · Answer: «${right(f, id)}» · $verdict")
            }
            val missed = unitTestRemediation(f, s.v2LearnerView().unitTestAttempts.single())
            compose.onNodeWithTag("v2-unit-test-remediate-${missed.first().first.id}").performScrollTo().assertIsDisplayed()
            compose.onNodeWithTag("v2-unit-test-retake").performScrollTo().performClick()
            compose.waitUntil(30_000) { s.v2LearnerView().unitTestAttempts.count { it.submittedOrder == 0L } == 1 }
            waitTag("v2-unit-test-count")
        }
    }

    @Test fun unit27TypedQuestionOmitsTheStressQuestionsAndTheirRussianCues() {
        val p = pack()
        val plan = unitTestPlan(p, p.unit(27)!!)!!
        val typedId = "u27-i-type-done"
        val index = plan.itemIds.indexOf(typedId)
        val earlier = plan.itemIds.take(index).mapIndexed { n, id -> V2UnitTestAnswer(n, right(p, id)) }
        val attempt = V2UnitTestAttempt("fixture", 27, plan.digest, plan.itemIds, plan.passMarkPercent, earlier)
        val key = right(p, typedId)
        val stress = plan.itemIds.mapNotNull(p::item).filter { it.id.startsWith("u27-i-stress-") }
        assertTrue(stress.any { it.promptLetter == key })
        LocalStore.openInMemory(context()).use { store ->
            val learner = store.v2LearnerView().copy(unitTestAttempts = listOf(attempt))
            compose.setContent { V2UnitTestScreen(p, learner, 27, false, {}, {}, {}, { _, _, _ -> }, {}, {}) }
            compose.onNodeWithTag("v2-test-typed-$index").assertExists()
            compose.onNodeWithText(key, substring = true, useUnmergedTree = true).assertDoesNotExist()
            stress.forEach { item ->
                compose.onNodeWithText(item.prompt, substring = true, useUnmergedTree = true).assertDoesNotExist()
            }
        }
    }

    // DELTA-01 (D103b): a saved answer is final and only the first unanswered question can be answered. These three typed
    // questions have later questions that display their keys (u27-i-stress-2, u27-i-passive-1, u7-i-default-1).
    @Test fun unitTestStoreRefusesSkippingForwardAndReplacingASavedAnswer() {
        val p = pack()
        LocalStore.openInMemory(context()).use { s ->
            val epoch = s.learnerMutationEpoch()
            for ((unit, ids) in listOf(27 to listOf("u27-i-type-done", "u27-i-type-written"), 7 to listOf("u7-i-type-novaya"))) {
                val attempt = s.startUnitTest(p, unit, epoch)!!
                val positions = ids.map { attempt.itemIds.indexOf(it) }
                assertTrue(positions.toString(), positions.all { it >= 0 })
                // Skipping forward: a later question cannot be answered while an earlier one is unanswered.
                val later = attempt.itemIds.lastIndex
                assertFalse(s.answerUnitTest(p, attempt.id, later, right(p, attempt.itemIds[later]), epoch))
                for (n in 0..positions.max()) {
                    val id = attempt.itemIds[n]
                    if (n > 0) assertFalse(id, s.answerUnitTest(p, attempt.id, n + 1, right(p, attempt.itemIds[n + 1]), epoch))
                    assertTrue(id, s.answerUnitTest(p, attempt.id, n, if (id in ids) wrong(p, id) else right(p, id), epoch))
                }
                // Going back and replacing: a saved answer, right or wrong, is never replaced.
                for ((id, n) in ids.zip(positions)) {
                    assertFalse(id, s.answerUnitTest(p, attempt.id, n, right(p, id), epoch))
                    assertEquals(id, wrong(p, id), s.v2LearnerView().unitTestAttempts.single { it.id == attempt.id }.answers.single { it.index == n }.selected)
                }
            }
        }
    }

    @Test fun unitTestScreenDisablesNextUntilSavedAndShowsEarlierQuestionsReadOnly() {
        val p = pack()
        var answered = listOf<Pair<Int, String>>()
        LocalStore.openInMemory(context()).use { store ->
            val base = store.v2LearnerView()
            // Content can be set only once per test rule, so one composition switches between the three cases; key() gives
            // each case a fresh screen state.
            var case by androidx.compose.runtime.mutableStateOf(Triple(0, "", base))
            compose.setContent {
                val (unit, id, learner) = case
                if (unit != 0) androidx.compose.runtime.key(id) {
                    V2UnitTestScreen(p, learner, unit, false, {}, {}, {}, { _, n, v -> answered = answered + (n to v) }, {}, {})
                }
            }
            for ((unit, ids) in listOf(27 to listOf("u27-i-type-done", "u27-i-type-written"), 7 to listOf("u7-i-type-novaya"))) {
                val plan = unitTestPlan(p, p.unit(unit)!!)!!
                for (id in ids) {
                    val index = plan.itemIds.indexOf(id)
                    val earlier = plan.itemIds.take(index).mapIndexed { n, earlierId -> V2UnitTestAnswer(n, right(p, earlierId)) }
                    // Unanswered: the typed question is current and Next is disabled, so no later question can be opened.
                    val open = V2UnitTestAttempt("fixture-$id", unit, plan.digest, plan.itemIds, plan.passMarkPercent, earlier)
                    val learner = base.copy(unitTestAttempts = listOf(open))
                    case = Triple(unit, id, learner)
                    compose.waitForIdle()
                    compose.onNodeWithTag("v2-test-typed-$index").assertExists().assertIsEnabled()
                    if (index < plan.itemIds.lastIndex) compose.onNodeWithTag("v2-unit-test-next").performScrollTo().assertIsNotEnabled()
                    // Saved: the question becomes read-only and Next opens the following question.
                    case = Triple(unit, id, learner.copy(unitTestAttempts = listOf(open.copy(answers = earlier + V2UnitTestAnswer(index, wrong(p, id))))))
                    compose.waitForIdle()
                    compose.onNodeWithTag("v2-unit-test-next").performScrollTo().assertIsEnabled().performClick()
                    // Going back: the saved answer shows read-only and cannot be answered or replaced.
                    compose.onNodeWithText(androidx.test.core.app.ApplicationProvider.getApplicationContext<Context>()
                        .getString(dev.russiancompanion.R.string.assessment_previous_question)).performScrollTo().performClick()
                    compose.onNodeWithTag("v2-test-typed-$index").assertIsNotEnabled().assertTextContains(wrong(p, id))
                    compose.onNodeWithTag("v2-test-typed-save-$index").assertIsNotEnabled()
                    compose.onNodeWithTag("v2-test-saved-$index").assertExists()
                    if (index > 0) {
                        compose.onNodeWithText(androidx.test.core.app.ApplicationProvider.getApplicationContext<Context>()
                            .getString(dev.russiancompanion.R.string.assessment_previous_question)).performScrollTo().performClick()
                        val before = p.item(plan.itemIds[index - 1])!!
                        if (before.isTypedResponse()) compose.onNodeWithTag("v2-test-typed-${index - 1}").assertIsNotEnabled()
                        else unitTestPresentedOptions(before, unit).forEach { option ->
                            compose.onNodeWithTag("v2-test-option-${index - 1}-$option").assertIsNotEnabled() }
                    }
                    assertTrue(answered.toString(), answered.isEmpty())
                }
            }
        }
    }

    private fun right(p: V2CurriculumPack, id: String): String = p.item(id)!!.let { it.typedAnswerKey?.acceptedAnswers?.first() ?: it.answer }
    private fun wrong(p: V2CurriculumPack, id: String): String = p.item(id)!!.let { item ->
        if (item.isTypedResponse()) "Not the fixture answer" else item.options.first { it != item.answer } }

    /** Unit 4 with English-only typed fixtures, an English binder task with a model answer and a tutor task. */
    private fun fixture(typed: Int): V2CurriculumPack {
        // Unit 4's own typed checks are set aside so the fixture controls the typed share exactly.
        val p = pack().let { base -> base.copy(units = base.units.map { u -> if (u.number != 4) u else u.copy(objectives = u.objectives.map { o ->
            o.copy(checkItemIds = o.checkItemIds.filter { id -> base.item(id)?.isTypedResponse() != true }) }) }) }
        val objective = "obj-u4-pronouns"
        val items = (0 until typed).map { n ->
            val key = V2TypedAnswerKey("fixture-key-$n", 1, listOf("fixture answer $n"))
            V2CheckItem("fixture-typed-$n", "TYPED_FORM", "en", "Type fixture answer $n.", options = emptyList(),
                answer = "fixture answer $n", feedback = "Compare with fixture answer $n.", objectiveId = objective,
                sourceId = "src-app-english-v2", reviewStatus = IMPLEMENTED_PENDING_FINAL_AUDIT,
                typedAnswerKey = key.copy(review = V2TypedKeyReview("English fixture reviewer", RESEARCH_VERIFIED, typedAnswerKeyDigest(key))))
        }
        return p.copy(items = p.items + items, units = p.units.map { unit ->
            if (unit.number != 4) unit else unit.copy(
                objectives = unit.objectives.map { if (it.id == objective) it.copy(checkItemIds = it.checkItemIds + items.map { i -> i.id }) else it },
                binderTask = V2BinderTask("fixture-binder", "Write three fixture sentences about the unit topic.", listOf(objective),
                    "Three short fixture sentences."),
                tutorTask = V2TutorTask("fixture-tutor", "your three fixture sentences"))
        })
    }

    private fun ready(p: V2CurriculumPack, s: LocalStore) {
        for (n in 1..2) { ordinary(p, s, n); s.v2CompleteUnit(n, "done") }
        ordinary(p, s, 3)
        val a = s.openCumulativeReview(p, 3, s.learnerMutationEpoch())!!
        a.slots.indices.forEach { index -> assertTrue(s.answerCumulativeReview(p, a.id, index, p.item(a.slots[index].itemId)!!.answer, s.learnerMutationEpoch())) }
        val session = p.unit(4)!!.sessions.first().id
        assertTrue(runBlocking { s.v2AdvanceUnitIfCurrentAsync(s.learnerMutationEpoch(), 3, "advance", 4, session,
            resumePositionDigest(p, session, 0)!!, GOVERNED_IDENTITY_SCHEMA, p) })
        s.v2SaveProfile(s.v2Profile().copy(onboardingCompleted = true, currentUnitNumber = 4, currentSessionId = null))
    }
    private fun ordinary(p: V2CurriculumPack, s: LocalStore, n: Int) {
        s.v2SaveProfile(s.v2Profile().copy(onboardingCompleted = true, currentUnitNumber = n, currentSessionId = null))
        for (step in p.unit(n)!!.sessions.flatMap { it.steps }) {
            for (id in step.itemIds) s.v2RecordGovernedAttempt(prepareGovernedAttempt(p, id, p.item(id)!!.answer, PRESCRIBED_CHECK, step.id, "same-clock")!!)
            s.v2CompleteGovernedStep(step.id, governedStepCompletionDigest(p, s.v2LearnerView(), step.id)!!, "same-clock")
        }
        s.v2AttestBook(n, "same-clock")
    }
    private fun waitTag(tag: String) = compose.waitUntil(conditionDescription = tag, timeoutMillis = 30000) {
        compose.waitForIdle(); compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    }
    private fun context(): Context = ApplicationProvider.getApplicationContext()
    private fun pack() = sharedPack
    companion object { private val sharedPack by lazy {
        val root = File(if (File("app").isDirectory) "." else "..")
        V2PackLoader.parse(File(root, "app/src/main/assets/content/v2-curriculum.json").readText()).also { V2PackIdentityIndex.warm(it) }
    } }
}
