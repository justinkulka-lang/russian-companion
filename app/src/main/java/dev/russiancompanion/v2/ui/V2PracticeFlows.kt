package dev.russiancompanion.v2.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import dev.russiancompanion.R
import dev.russiancompanion.v2.audio.pronunciationTargets
import dev.russiancompanion.v2.curriculum.isDictation
import dev.russiancompanion.v2.curriculum.V2CurriculumPack
import dev.russiancompanion.v2.curriculum.V2LearnerView
import dev.russiancompanion.v2.curriculum.practiceLabSnapshot
import dev.russiancompanion.v2.curriculum.savedWorkEntries
import dev.russiancompanion.v2.curriculum.V2CheckItem
import dev.russiancompanion.v2.curriculum.V2Step
import dev.russiancompanion.v2.curriculum.example
import dev.russiancompanion.v2.curriculum.labPresentedOptions
import dev.russiancompanion.v2.curriculum.isTypedResponse
import dev.russiancompanion.v2.curriculum.item

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
internal fun V2SavedWorkScreen(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    onBack: () -> Unit,
    onResume: (String, Int) -> Unit,
    onOpenReference: (String) -> Unit,
) {
    val entries = rememberGoverned(pack, learner, label = "saved-work") {
        savedWorkEntries(pack, learner)
    }
    V2Scaffold(title = "Saved work", tab = null, onTab = {}, onBack = onBack) {
        Text(
            "Resume a saved lesson, bookmark, note, or tutor question. Completed checks are not listed here.",
            modifier = Modifier.semantics { testTag = "v2-saved-heading" },
        )
        if (entries == null) {
            V2Status("Preparing saved work")
            return@V2Scaffold
        }
        if (entries.isEmpty()) {
            V2Status("No saved work yet.")
        }
        // Screens sheet: filter by unit first; the latest resumable step is one tap away.
        val unitOf = remember(pack, entries) {
            entries.associate { e -> e.id to e.sessionId?.let { sid -> pack.units.firstOrNull { u -> u.sessions.any { it.id == sid } }?.number } }
        }
        val units = unitOf.values.filterNotNull().distinct().sorted()
        var unitFilter by rememberSaveable { mutableIntStateOf(0) }
        if (units.size > 1) {
            androidx.compose.foundation.layout.FlowRow(Modifier.fillMaxWidth()) {
                (listOf(0) + units).forEach { u ->
                    androidx.compose.material3.TextButton(onClick = { unitFilter = u },
                        modifier = Modifier.semantics { testTag = "v2-saved-filter-$u" }) {
                        Text((if (u == 0) "All units" else "Unit $u") + if (u == unitFilter) " ✓" else "")
                    }
                }
            }
        }
        val shown = if (unitFilter == 0) entries else entries.filter { unitOf[it.id] == unitFilter }
        shown.firstOrNull { it.resumable && it.sessionId != null }?.let { e ->
            V2PrimaryButton("Resume: ${e.title}", { onResume(e.sessionId!!, e.stepIndex) }, tag = "v2-saved-resume")
        }
        shown.forEach { entry ->
            V2Card(
                title = entry.title,
                body = entry.detail,
                status = if (entry.resumable) "Can resume" else "Not resumed",
                tag = "v2-saved-${entry.id}",
                onClick = if (!entry.resumable) {
                    null
                } else if (entry.referenceId != null) {
                    { onOpenReference(entry.referenceId) }
                } else if (entry.sessionId != null) {
                    { onResume(entry.sessionId, entry.stepIndex) }
                } else {
                    null
                },
            )
        }
    }
}

@Composable
internal fun V2LabScreen(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    labId: String,
    pendingKeys: Set<String>,
    onBack: () -> Unit,
    onSubmit: (String, String) -> Boolean,
) {
    var visitIds by rememberSaveable(labId, learner.storageEpoch) { mutableStateOf<List<String>?>(null) }
    val boundary = rememberSaveable(labId, learner.storageEpoch) { learner.governedAttempts.orEmpty().maxOfOrNull { it.acceptedOrder } ?: 0L }
    val minute = rememberReviewMinute()
    val capturedIds = visitIds.takeIf { labId == "spaced" }
    val audio = LocalLessonAudio.current?.clips
    val published = rememberGoverned(pack, learner, label = "practice-lab", refreshKey = listOf(labId, learner.storageEpoch, capturedIds, minute, audio)) {
        practiceLabSnapshot(pack, learner, labId, capturedIds, audio = audio)
    }
    val snapshot = published?.takeIf { it.storageEpoch == learner.storageEpoch }
    val visitSeed = rememberSaveable(labId, learner.storageEpoch) { kotlin.random.Random.nextLong() }
    androidx.compose.runtime.LaunchedEffect(labId, learner.storageEpoch, snapshot) {
        if (visitIds == null && snapshot?.offer?.id == labId && snapshot.items.isNotEmpty()) {
            val initial = if (labId == "mixed" || V2UiWork.keepPracticeQuestionOrderForTests) snapshot.items
                else snapshot.items.shuffled(kotlin.random.Random(visitSeed))
            visitIds = ArrayList(initial.map { it.id })
        }
    }
    val offer = snapshot?.offer
    val items = visitIds.orEmpty()
    var index by rememberSaveable(labId, learner.storageEpoch) { mutableIntStateOf(0) }
    val itemId = items.getOrNull(index)
    val item = itemId?.let(pack::item)
    var chosen by rememberSaveable(labId, learner.storageEpoch, itemId) { mutableStateOf<String?>(null) }
    val recorded = item?.let { snapshot?.recordedByItem[it.id] }?.takeIf { labId != "spaced" || it.acceptedOrder > boundary }
    var explanationOpen by rememberSaveable(labId, learner.storageEpoch, index, itemId) { mutableStateOf(false) }
    var typedDraft by remember(labId, learner.storageEpoch, index, itemId) { mutableStateOf(false) }
    val labExit = V2LessonBackAction(
        labId, typedDraft || (chosen != null && chosen != recorded?.selected), onBack,
        message = R.string.assessment_discard_message,
    )
    val pending = itemId != null && pendingKeys.any { it.startsWith("practice:$labId:$itemId:") }
    V2Scaffold(
        title = offer?.title ?: "Practice",
        tab = null,
        onTab = {},
        onBack = labExit.back,
        footer = {
            Box(Modifier.padding(16.dp)) {
                val differentAnswer = chosen != null && chosen != recorded?.selected
                val showSubmit = item != null && (recorded == null || differentAnswer)
                if (item?.isTypedResponse() == true || !showSubmit) {
                    val atEnd = items.isEmpty() || index >= items.lastIndex
                    V2PrimaryButton(
                        text = when {
                            atEnd -> "Done"
                            item?.isDictation() == true && recorded == null -> "Skip item"
                            else -> "Next item"
                        },
                        onClick = {
                            if (items.isNotEmpty() && index < items.lastIndex) index += 1
                            else labExit.back()
                        },
                        tag = "v2-lab-next",
                        enabled = item?.isTypedResponse() != true || (item?.isDictation() == true || recorded != null) && !pending,
                    )
                } else {
                    V2PrimaryButton(
                        text = "Submit answer",
                        enabled = differentAnswer && !pending,
                        onClick = {
                            val selection = chosen ?: return@V2PrimaryButton
                            if (selection == recorded?.selected) return@V2PrimaryButton
                            onSubmit(item.id, selection)
                        },
                        tag = "v2-lab-submit",
                    )
                }
            }
        },
    ) {
        if (snapshot == null || (visitIds == null && snapshot.items.isNotEmpty())) {
            Text("Preparing practice", modifier = Modifier.semantics { testTag = "v2-lab-preparing" })
            return@V2Scaffold
        }
        if (offer?.runnable != true) {
            Text(offer?.detail ?: "This practice is unavailable.", modifier = Modifier.semantics { testTag = "v2-lab-blocked" })
            return@V2Scaffold
        }
        if (item == null) {
            Text(
                if (labId == "spaced") "Nothing is due for review right now." else "No questions of this kind yet for the units up to your current one.",
                modifier = Modifier.semantics { testTag = "v2-lab-empty" },
            )
            return@V2Scaffold
        }
        Text(
            "Question ${index + 1} of ${items.size}",
            modifier = Modifier.semantics { heading(); testTag = "v2-lab-progress" },
        )
        V2ProgressLine(index + 1, items.size, Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(8.dp))
        V2QuestionCue(item, "v2-lab-cue")
        V2LearnerText(item.prompt, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { testTag = "v2-lab-prompt" })
        if (item.isTypedResponse()) {
            V2TypedResponseInput(item, "$labId:${learner.storageEpoch}:${item.id}", recorded?.selected, !pending,
                tag = "v2-lab-typed-${item.id}", onDraftChanged = { typedDraft = it }) { value -> onSubmit(item.id, value) }
        } else labPresentedOptions(item, labId, visitSeed.toString(16)).forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .selectable(selected = (chosen ?: recorded?.selected) == option,
                        enabled = !pending, role = Role.RadioButton,
                        onClick = { chosen = option })
                    .semantics { testTag = "v2-lab-option-$option" },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = (chosen ?: recorded?.selected) == option,
                    enabled = !pending,
                    onClick = null,
                )
                V2LearnerText(option)
            }
        }
        if (recorded != null) {
            V2AnswerOutcome(
                recorded.correct,
                if (recorded.correct) {
                    "Recorded as correct. ${item.feedback}"
                } else {
                    "Not quite. Try again. ${item.feedback}"
                },
                modifier = Modifier.semantics { testTag = "v2-lab-feedback" },
            )
            selectedWrongOptionRationale(item, recorded.selected)?.let { rationale ->
                V2LearnerText(rationale, Modifier.semantics { testTag = "v2-lab-rationale" })
            }
            if (!recorded.correct && !item.isTypedResponse()) V2MistakeHelp(item, recorded.selected, tag = "v2-lab-mistake")
            val teaching = labExplanationSteps(pack, item)
            if (teaching.isNotEmpty()) {
                V2SecondaryButton(
                    text = if (explanationOpen) "Close explanation" else "Review explanation",
                    onClick = { explanationOpen = !explanationOpen },
                    tag = if (explanationOpen) "v2-lab-close-explanation" else "v2-lab-review",
                )
                if (explanationOpen) {
                    teaching.forEach { step ->
                        V2LearnerText(step.title, style = MaterialTheme.typography.titleMedium)
                        V2LearnerText(step.body, modifier = Modifier.semantics { testTag = "v2-lab-explanation-${step.id}" })
                    }
                    teaching.flatMap { it.exampleIds }.distinct().forEach { id ->
                        pack.example(id)?.let { example ->
                            V2LearnerText(example.display, style = MaterialTheme.typography.bodyLarge, russianExample = true,
                                modifier = Modifier.semantics { testTag = "v2-lab-explanation-example-$id" })
                            if (example.note.isNotBlank()) V2LearnerText(example.note)
                        }
                    }
                }
            }
        }
    }
}

/** Only the queued item's own declared teaching; no navigation or progress write is available. */
internal fun labExplanationSteps(pack: V2CurriculumPack, item: V2CheckItem): List<V2Step> {
    val unit = pack.units.firstOrNull { u -> u.objectives.any { it.id == item.objectiveId } } ?: return emptyList()
    val objective = unit.objectives.singleOrNull { it.id == item.objectiveId } ?: return emptyList()
    val steps = unit.sessions.flatMap { it.steps }
    val teaching = objective.instructionStepIds.mapNotNull { id -> steps.firstOrNull { it.id == id && it.kind == "TEACH" } }
    return teaching.ifEmpty {
        objective.remediationStepIds.mapNotNull { id -> steps.firstOrNull { it.id == id && it.kind == "REMEDIATE" } }
    }
}

@Composable
internal fun V2PronunciationLabScreen(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    onBack: () -> Unit,
) {
    val audio = LocalLessonAudio.current
    val targets = rememberGoverned(pack, learner, label = "pronunciation-lab", refreshKey = audio) {
        pronunciationTargets(pack, learner, audio?.clips)
    }
    var position by rememberSaveable(pack.packId, learner.storageEpoch) { mutableIntStateOf(0) }
    val target = targets?.getOrNull(position)
    V2Scaffold(title = "Pronunciation Lab", tab = null, onTab = {}, onBack = onBack) {
        if (audio == null) {
            V2Status("Audio is unavailable right now.")
        } else if (targets == null) {
            V2Status("Preparing recordings")
        } else if (target == null) {
            V2Status("No recordings are available for the lessons you have studied.")
        } else {
            V2LearnerText(target.phrase, style = MaterialTheme.typography.titleLarge)
            Text("Listen first. Then say the phrase along with the model. Record it on your own and compare.")
            V2ListenPanel(
                target.clip, audio.engine,
                saveTake = { audio.saveTake(target.stepId, target.clip.id, it) },
                latestTake = { audio.latestTake(target.stepId, target.clip.id) },
                allowLoop = true,
                spokenTarget = target.phrase,
            )
            if (position > 0) V2SecondaryButton("Previous phrase", { position-- })
            if (position < targets.lastIndex) V2SecondaryButton("Next phrase", { position++ })
        }
    }
}
