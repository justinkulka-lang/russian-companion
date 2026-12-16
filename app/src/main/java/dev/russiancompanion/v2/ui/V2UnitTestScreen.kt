package dev.russiancompanion.v2.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import dev.russiancompanion.R
import dev.russiancompanion.v2.curriculum.*

/** A2-32/33/34 on the unit screen: binder self-check, optional tutor task, unit-test entry. */
@Composable
internal fun V2UnitCourseworkSection(pack: V2CurriculumPack, learner: V2LearnerView, unit: V2Unit,
                                     onOpenUnitTest: () -> Unit, onBinderSelfCheck: () -> Unit) {
    unit.binderTask?.let { task ->
        Text("Binder task", style = MaterialTheme.typography.titleMedium)
        V2LearnerText(task.prompt, modifier = Modifier.semantics { testTag = "v2-binder-prompt" })
        val checked = learner.binderSelfChecks.any { it.unitNumber == unit.number && binderSelfCheckCurrent(pack, it) }
        if (!checked) {
            V2SecondaryButton("I did this in my binder", onBinderSelfCheck, tag = "v2-binder-self-check")
        } else {
            Text("Self-check recorded. Marking this done records your own check; it is not scored.", modifier = Modifier.semantics { testTag = "v2-binder-status" })
            task.modelAnswer?.let { V2LearnerText("Model answer for comparison: $it", modifier = Modifier.semantics { testTag = "v2-binder-model" }) }
        }
    }
    unit.tutorTask?.let { task ->
        V2LearnerText("Optional tutor task: bring ${task.bring}", modifier = Modifier.semantics { testTag = "v2-tutor-task" })
    }
    Text("Unit test", style = MaterialTheme.typography.titleMedium)
    Text("A passing score here counts toward advancing.",
        modifier = Modifier.semantics { testTag = "v2-unit-test-not-advancement" })
    val plan = unitTestPlan(pack, unit)
    if (plan == null) {
        Text(unitTestUnavailableReason(pack, unit) ?: "Unit test not yet available.",
            modifier = Modifier.semantics { testTag = "v2-unit-test-unavailable" })
        return
    }
    Text(unitTestSummary(plan), modifier = Modifier.semantics { testTag = "v2-unit-test-summary" })
    learner.unitTestAttempts.filter { it.unitNumber == unit.number && it.submittedOrder > 0 }.maxByOrNull { it.submittedOrder }?.let {
        Text("Last result: ${unitTestResult(it)}", modifier = Modifier.semantics { testTag = "v2-unit-test-last" })
    }
    V2SecondaryButton("Open unit test", onOpenUnitTest, tag = "v2-unit-test-open")
}

internal fun unitTestSummary(plan: V2UnitTestPlan): String =
    "${plan.itemIds.size} checked items, ${plan.typedCount} typed. Pass mark: ${plan.passMarkPercent} percent."

internal fun unitTestResult(a: V2UnitTestAttempt): String =
    "${a.correctCount} of ${a.itemIds.size} correct. Pass mark ${a.passMarkPercent} percent. " +
        if (a.passed) "Passed." else "Not passed."

/** The pass mark shows before the attempt (MA2-085). No per-item result shows until submission. */
@Composable
internal fun V2UnitTestScreen(pack: V2CurriculumPack, learner: V2LearnerView, unitNumber: Int, busy: Boolean,
    onBack: () -> Unit, onTab: (V2Tab) -> Unit, onStart: () -> Unit,
    onAnswer: (String, Int, String) -> Unit, onSubmit: (String) -> Unit, onRemediate: (String) -> Unit) {
    val unit = pack.unit(unitNumber) ?: return
    val plan = unitTestPlan(pack, unit)
    val attempts = learner.unitTestAttempts.filter { it.unitNumber == unitNumber }
    val open = attempts.singleOrNull { it.submittedOrder == 0L && unitTestAttemptCurrent(pack, it) }
    var index by rememberSaveable(open?.id) {
        val firstUnanswered = open?.let { attempt ->
            attempt.itemIds.indices.firstOrNull { n -> attempt.answers.none { it.index == n } }
        }
        mutableIntStateOf(firstUnanswered ?: 0)
    }
    var drafts by rememberSaveable(open?.id) { mutableStateOf<Map<Int, String>>(emptyMap()) }
    val answers = open?.answers.orEmpty().associate { it.index to it.selected }
    val hasDraft = drafts.any { (question, answer) -> answer.isNotBlank() && answer != answers[question] }
    val exit = V2LessonBackAction("unit-test:$unitNumber", hasDraft, onBack, onTab, R.string.assessment_discard_message)
    key(open?.id, index) {
        V2Scaffold("Unit $unitNumber test", V2Tab.COURSE, exit.tab, exit.back) {
            if (plan == null) {
                Text(unitTestUnavailableReason(pack, unit) ?: "Unit test not yet available.",
                    modifier = Modifier.semantics { testTag = "v2-unit-test-unavailable" })
                return@V2Scaffold
            }
            Text(unitTestSummary(plan), modifier = Modifier.semantics { testTag = "v2-unit-test-passmark" })
            if (open == null) {
                val submitted = attempts.filter { it.submittedOrder > 0 }
                val last = submitted.maxByOrNull { it.submittedOrder }
                // Screens sheet: this score is app credit; the binder sheet's checklist (80% first try) is the paper gate.
                V2Status("App credit only. The gate is your binder sheet's checklist: 80% on the first try, a clean copy, " +
                    "mistakes logged.")
                if (last != null) {
                    Text(unitTestResult(last), modifier = Modifier.semantics { testTag = "v2-unit-test-result" })
                    Text(
                        if (submitted.size == 1) "This was your first try. If your paper sheet asks for a first-try score, it is this one."
                        else "Try ${submitted.size}. Your first-try score was: ${unitTestResult(submitted.minBy { it.submittedOrder })}",
                        modifier = Modifier.semantics { testTag = "v2-unit-test-first-try" },
                    )
                    // One retry leads; the review and the topics to repair follow it.
                    V2PrimaryButton("Retake unit test", onStart, enabled = !busy, tag = "v2-unit-test-retake")
                    if (!last.passed) {
                        Text("Before retaking, review these objectives.")
                        unitTestRemediation(pack, last).forEach { (objective, step) ->
                            V2SecondaryButton("Review: ${objective.shownTitle}", { onRemediate(step) }, tag = "v2-unit-test-remediate-${objective.id}")
                        }
                    }
                    V2UnitTestReview(pack, last)
                } else {
                    V2PrimaryButton("Start unit test", onStart, enabled = !busy, tag = "v2-unit-test-start")
                }
                return@V2Scaffold
            }
            Text("${open.answers.size} of ${open.itemIds.size} answered", modifier = Modifier.semantics { testTag = "v2-unit-test-count" })
            V2ProgressLine(open.answers.size, open.itemIds.size, Modifier.padding(vertical = 4.dp))
            val item = open.itemIds.getOrNull(index)?.let(pack::item) ?: return@V2Scaffold
            val saved = answers[index]
            V2LearnerText("${index + 1}. ${item.prompt}")
            if (item.promptLetterRole == "CUE") item.promptLetter?.let { V2LearnerText(it) }
            // DELTA-01 (D103b): a saved answer is final. An earlier question is shown read-only, and Next stays disabled until
            // the current question has a saved, non-blank answer, so no later question is visible before an earlier one is answered.
            val answerable = !busy && saved == null
            if (item.isTypedResponse()) {
                val draft = if (saved != null) saved else drafts[index].orEmpty()
                V2TestTypedAnswer(index, saved, draft, answerable, { drafts = drafts + (index to it) }) { value ->
                    onAnswer(open.id, index, value)
                }
            } else {
                // Two steps: a tap only selects; "Save answer" makes it final, so a slip of the finger is never graded.
                val chosen = saved ?: drafts[index]
                unitTestPresentedOptions(item, open.unitNumber, open.id).forEach { option ->
                    V2SecondaryButton(
                        when {
                            option == saved -> "Saved: $option"
                            option == chosen -> "Selected: $option"
                            else -> option
                        },
                        { drafts = drafts + (index to option) },
                        enabled = answerable, tag = "v2-test-option-$index-$option")
                }
                if (saved == null) {
                    V2PrimaryButton(if (chosen == null) "Pick an answer, then save" else "Save answer: $chosen",
                        { chosen?.let { onAnswer(open.id, index, it) } },
                        enabled = answerable && chosen != null, tag = "v2-test-choice-save-$index")
                }
            }
            if (saved != null) Text("Answer saved. Saved answers cannot be changed.", modifier = Modifier.semantics { testTag = "v2-test-saved-$index" })
            if (index > 0) {
                V2SecondaryButton(stringResource(R.string.assessment_previous_question), { index -= 1 }, enabled = !busy)
            }
            if (index < open.itemIds.lastIndex) {
                V2PrimaryButton(stringResource(R.string.assessment_next_question), { index += 1 },
                    enabled = !busy && !saved.isNullOrBlank(), tag = "v2-unit-test-next")
            } else {
                if (hasDraft) Text(stringResource(R.string.assessment_save_edited_answers))
                V2PrimaryButton("Submit unit test", { onSubmit(open.id) }, enabled = !busy && !hasDraft && answers.size == open.itemIds.size,
                    tag = "v2-unit-test-submit")
            }
        }
    }
}

/** Typed test answer: saves the raw text only; no correctness, retry or reveal until submission. */
@Composable
private fun V2TestTypedAnswer(
    index: Int, saved: String?, draft: String, enabled: Boolean, onDraftChange: (String) -> Unit, onSave: (String) -> Unit,
) {
    androidx.compose.material3.OutlinedTextField(
        value = draft, onValueChange = onDraftChange, enabled = enabled,
        textStyle = LocalTextStyle.current.copy(fontFamily = RussianReadingFont),
        label = { Text("Your answer") },
        keyboardOptions = RussianAnswerKeyboardOptions,
        modifier = Modifier.semantics { testTag = "v2-test-typed-$index" },
    )
    V2SecondaryButton(if (saved != null && saved == draft) "Saved" else "Save answer", { if (draft.isNotBlank()) onSave(draft) },
        enabled = enabled && draft.isNotBlank() && draft != saved, tag = "v2-test-typed-save-$index")
}

/** One row of the post-submit review: what was asked, exactly what was saved, the key, and the grade. */
internal data class V2UnitTestReviewRow(
    val number: Int, val prompt: String, val saved: String?, val expected: String, val correct: Boolean, val latinHint: Boolean,
    val options: List<String>,
)

internal fun unitTestReviewRows(pack: V2CurriculumPack, attempt: V2UnitTestAttempt): List<V2UnitTestReviewRow> =
    attempt.itemIds.mapIndexedNotNull { index, id ->
        val item = pack.item(id) ?: return@mapIndexedNotNull null
        val saved = attempt.answers.lastOrNull { it.index == index }?.selected
        val correct = saved != null && scoreCheckedResponse(item, saved) == true
        val cue = item.promptLetter?.takeIf { item.promptLetterRole == "CUE" }?.let { " $it" }.orEmpty()
        V2UnitTestReviewRow(index + 1, item.prompt + cue, saved,
            if (item.isTypedResponse()) item.typedAnswerKey?.acceptedAnswers?.firstOrNull() ?: item.answer else item.answer,
            correct, !correct && saved != null && item.isTypedResponse() && responseHasLatinLetters(item, saved),
            if (item.isTypedResponse()) emptyList() else unitTestPresentedOptions(item, attempt.unitNumber, attempt.id))
    }

/** Every character of a saved typed answer, so a keyboard that sends something unexpected can be seen. */
internal fun codePointLabel(text: String): String =
    text.codePoints().toArray().joinToString(" ") { "U+%04X".format(it) }

@Composable
private fun V2UnitTestReview(pack: V2CurriculumPack, attempt: V2UnitTestAttempt) {
    Text("Your answers", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { testTag = "v2-unit-test-review" })
    unitTestReviewRows(pack, attempt).forEach { row ->
        val verdict = if (row.correct) "Correct" else "Wrong"
        V2LearnerText("${row.number}. ${row.prompt}", modifier = Modifier.semantics { testTag = "v2-review-prompt-${row.number}" })
        row.options.forEach { V2LearnerText(it) }
        V2LearnerText("You saved: «${row.saved ?: "(no answer)"}» · Answer: «${row.expected}» · $verdict",
            modifier = Modifier.semantics { testTag = "v2-review-row-${row.number}" })
        if (!row.correct && row.saved != null && pack.item(attempt.itemIds[row.number - 1])?.isTypedResponse() == true) {
            Text("Characters saved: ${codePointLabel(row.saved)}", style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.semantics { testTag = "v2-review-codepoints-${row.number}" })
        }
        if (row.latinHint) Text("Your answer contains Latin letters; switch to the Russian keyboard.",
            modifier = Modifier.semantics { testTag = "v2-review-latin-${row.number}" })
        val reviewed = pack.item(attempt.itemIds[row.number - 1])
        if (!row.correct && row.saved != null && !row.latinHint && reviewed != null) {
            V2MistakeHelp(reviewed, row.saved, answerShown = true, tag = "v2-review-mistake-${row.number}")
        }
    }
}
