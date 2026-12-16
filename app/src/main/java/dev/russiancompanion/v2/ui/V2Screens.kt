package dev.russiancompanion.v2.ui

import dev.russiancompanion.v2.curriculum.cumulativeReviewPolicy
import dev.russiancompanion.v2.curriculum.cumulativeReviewTitle
import dev.russiancompanion.v2.curriculum.currentCumulativeAssignment

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import dev.russiancompanion.R
import dev.russiancompanion.domain.appearance.AppearancePreference
import dev.russiancompanion.v2.curriculum.V2ContinueTarget
import dev.russiancompanion.v2.curriculum.V2CurriculumPack
import dev.russiancompanion.v2.curriculum.V2LearnerView
import dev.russiancompanion.v2.curriculum.V2StartingPoint
import dev.russiancompanion.v2.curriculum.V2AssignmentStatus
import dev.russiancompanion.v2.curriculum.unitAssignmentChecklist
import dev.russiancompanion.v2.curriculum.unitTargetLabel
import dev.russiancompanion.v2.curriculum.dueSpacedReviews
import dev.russiancompanion.v2.curriculum.currentCompletedUnitNumbers
import dev.russiancompanion.v2.curriculum.V2Objective
import dev.russiancompanion.v2.curriculum.V2UnitState
import dev.russiancompanion.v2.curriculum.advancementDecision
import dev.russiancompanion.v2.curriculum.advancementRuleSummary
import dev.russiancompanion.v2.curriculum.example
import dev.russiancompanion.v2.curriculum.completedStepCounts
import dev.russiancompanion.v2.curriculum.governedSelectionKey
import dev.russiancompanion.v2.curriculum.currentObjective
import dev.russiancompanion.v2.curriculum.installLabel
import dev.russiancompanion.v2.curriculum.item
import dev.russiancompanion.v2.curriculum.lessonPresentedOptions
import dev.russiancompanion.v2.curriculum.isTypedResponse
import dev.russiancompanion.v2.curriculum.scoreCheckedResponse
import dev.russiancompanion.v2.curriculum.objectiveState
import dev.russiancompanion.v2.curriculum.practiceOffers
import dev.russiancompanion.v2.curriculum.practiceQueue
import dev.russiancompanion.v2.curriculum.reviewedGuidedPractice
import dev.russiancompanion.v2.curriculum.stepCompletionItemIds
import dev.russiancompanion.v2.curriculum.step
import dev.russiancompanion.v2.curriculum.V2PackIdentityIndex
import dev.russiancompanion.v2.curriculum.recordGovernedIdentityForTests
import dev.russiancompanion.v2.curriculum.recordedSessionCount
import dev.russiancompanion.v2.curriculum.reference
import dev.russiancompanion.v2.curriculum.CurriculumSearchResult
import dev.russiancompanion.v2.curriculum.searchCurriculum
import dev.russiancompanion.v2.curriculum.searchReferences
import dev.russiancompanion.v2.curriculum.session
import dev.russiancompanion.v2.curriculum.todaysSession
import dev.russiancompanion.v2.curriculum.topicLabel
import dev.russiancompanion.v2.curriculum.missingRecognitionChecks
import dev.russiancompanion.v2.curriculum.unit
import dev.russiancompanion.v2.curriculum.unitState
import dev.russiancompanion.v2.curriculum.visibleReferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

@Composable
internal fun <T> rememberGoverned(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    label: String = "",
    refreshKey: Any? = null,
    compute: () -> T,
): T? {
    val inline = V2UiWork.blocking()
    val inlineValue = remember(pack, learner, inline, label, refreshKey) {
        if (inline) {
            V2PackIdentityIndex.warm(pack)
            compute()
        } else {
            null
        }
    }
    // Keep the last worker snapshot so a learner refresh does not blank the screen.
    var published by remember { mutableStateOf<T?>(null) }
    val generation = remember { java.util.concurrent.atomic.AtomicLong(0) }
    LaunchedEffect(pack, learner, inline, label, refreshKey) {
        if (inline) return@LaunchedEffect
        val token = generation.incrementAndGet()
        recordGovernedIdentityForTests(if (label.isEmpty()) "scheduled" else "$label:scheduled")
        val computed = try {
            withContext(Dispatchers.Default) {
                V2UiWork.governedComputeEnteredForTests?.countDown()
                V2UiWork.governedComputeGateForTests?.invoke(label, token)
                recordGovernedIdentityForTests(label)
                V2PackIdentityIndex.warm(pack)
                compute()
            }
        } catch (cancelled: CancellationException) {
            withContext(NonCancellable) {
                V2UiWork.governedSnapshotOutcomeForTests?.invoke(label, token, false)
            }
            throw cancelled
        }
        val publish = token == generation.get()
        if (publish) published = computed
        V2UiWork.governedSnapshotOutcomeForTests?.invoke(label, token, publish)
    }
    return if (inline) inlineValue else published
}

@Composable
internal fun V2LocalDataScreen(message: String, onRetry: (() -> Unit)?) {
    V2Scaffold(title = "Local data", tab = null, onTab = {}, footer = {
        if (onRetry != null) {
            androidx.compose.foundation.layout.Box(Modifier.padding(16.dp)) {
                V2PrimaryButton("Retry", onRetry, tag = "v2-retry")
            }
        }
    }) {
        Text(message, style = MaterialTheme.typography.bodyLarge)
        V2Status("Bundled curriculum and saved progress are affected.")
    }
}

@Composable
internal fun V2OnboardingScreen(saveFailed: Boolean, onFinished: (V2OnboardingDraft) -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    var penguin by rememberSaveable { mutableStateOf(true) }
    var anki by rememberSaveable { mutableStateOf(false) }
    var binder by rememberSaveable { mutableStateOf(false) }
    var tutor by rememberSaveable { mutableStateOf(false) }
    var start by rememberSaveable { mutableStateOf(V2StartingPoint.NEW_TO_CYRILLIC) }
    var minutes by rememberSaveable { mutableIntStateOf(35) }
    val title = when (page) {
        0 -> "Welcome"
        1 -> "Study system"
        2 -> "Starting point"
        3 -> "Daily commitment"
        else -> "Ready"
    }
    V2Scaffold(
        title = title,
        tab = null,
        onTab = {},
        footer = {
            androidx.compose.foundation.layout.Box(Modifier.padding(16.dp)) {
                when (page) {
                    4 -> V2PrimaryButton("Start Unit 1", {
                        onFinished(
                            V2OnboardingDraft(penguin, anki, binder, tutor, start, minutes),
                        )
                    }, tag = "v2-start-unit-1")
                    else -> V2PrimaryButton("Next", { page += 1 }, tag = "v2-onboarding-next")
                }
            }
        },
    ) {
        when (page) {
            0 -> {
                Text(
                    "Russian Companion is a fully offline course companion. It tells you the current unit, what to study in your own book, and what the app can practice with verified material.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.semantics { testTag = "v2-onboarding-welcome" },
                )
                Spacer(Modifier.height(12.dp))
                Text("Your data stays on this device. There is no account and no network.")
            }
            1 -> {
                Text("Select the companions you have. This changes guidance, not the curriculum.")
                CompanionToggle("I have the book", penguin) { penguin = it }
                CompanionToggle("I use AnkiDroid", anki) { anki = it }
                CompanionToggle("I keep a binder", binder) { binder = it }
                CompanionToggle("I have a tutor now", tutor) { tutor = it }
            }
            2 -> {
                Text("New to Cyrillic is the recommended start. These choices adjust guidance; you will still begin at Unit 1.")
                StartingChoice(V2StartingPoint.NEW_TO_CYRILLIC, start) { start = it }
                StartingChoice(V2StartingPoint.CAN_READ_CYRILLIC, start) { start = it }
                StartingChoice(V2StartingPoint.RESUME_FROM_BOOK, start) { start = it }
                if (start == V2StartingPoint.RESUME_FROM_BOOK) {
                    V2Status("You will begin at Unit 1. Choosing a starting point does not record any completed work.")
                }
            }
            3 -> {
                Text("Choose a daily time. There are no streaks and no punishment for missing a day.")
                listOf(20, 35, 50).forEach { value ->
                    CompanionToggle("$value minutes", minutes == value) { minutes = value }
                }
            }
            else -> {
                Text("Unit 1 — Learning to read Russian", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
                Text("You will learn printed letter identities, avoid Latin look-alike traps, and do Lesson 1 in your book.")
            }
        }
        if (saveFailed) V2Status("The setup was not saved. Stay here and try again.")
    }
}

@Composable
private fun CompanionToggle(label: String, selected: Boolean, onChange: (Boolean) -> Unit) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = selected, role = Role.Checkbox, onValueChange = onChange),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        androidx.compose.material3.Checkbox(checked = selected, onCheckedChange = null)
        Text(label)
    }
}

@Composable
private fun StartingChoice(value: V2StartingPoint, selected: V2StartingPoint, onSelect: (V2StartingPoint) -> Unit) {
    val label = when (value) {
        V2StartingPoint.NEW_TO_CYRILLIC -> "New to Cyrillic"
        V2StartingPoint.CAN_READ_CYRILLIC -> "I can already read Cyrillic"
        V2StartingPoint.RESUME_FROM_BOOK -> "Resume from a book lesson"
    }
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(selected = value == selected, role = Role.RadioButton,
                onClick = { if (value != selected) onSelect(value) }),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        RadioButton(selected = value == selected, onClick = null)
        Text(label)
    }
}

@Composable
internal fun V2TodayScreen(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    target: V2ContinueTarget,
    onTab: (V2Tab) -> Unit,
    onContinue: (V2ContinueTarget) -> Unit,
    onSavedWork: () -> Unit,
    onSetUnitTarget: (Int, Long?) -> Unit = { _, _ -> },
    onStudy: (StudyStep) -> Unit = { if (it.kind == StudyStepKind.UNIT_WORK) onContinue(target) },
    onTestPlan: () -> Unit = {},
    onWeek: () -> Unit = {},
    onListening: () -> Unit = {},
) {
    val unit = pack.unit(learner.currentUnitNumber)
    val minute = rememberReviewMinute()
    val context = androidx.compose.ui.platform.LocalContext.current
    val inputs = rememberGoverned(pack, learner, label = "today-study", refreshKey = minute to target) {
        val reached = dev.russiancompanion.v2.curriculum.practiceUnitNumbers(pack, learner).toSet()
        val day = java.time.LocalDate.now().toEpochDay()
        val wordPlan = WordPlanStore(context)
        val states = WordProgressStore(context).all()
        val words = trainerPool(VocabBank.get(context), WordScope.UP_TO_CURRENT, learner.currentUnitNumber,
            learner.currentUnitNumber, wordPlan.priority(), states)
        val counts = wordCounts(words, states, day)
        val remaining = newWordsLeftToday(wordPlan.dailyNewLimit, wordPlan.newMetToday(day))
        StudyInputs(
            unitNumber = learner.currentUnitNumber,
            lessonRead = learner.currentUnitNumber in LessonReadStore(context).read(),
            hasLesson = learner.currentUnitNumber in 1..30,
            dueReviews = dueSpacedReviews(pack, learner.spacedReviews, reached, minute * 60_000).size,
            wordsDue = counts.due,
            wordsNew = newWordsThisSitting(counts, remaining),
            unitWorkTitle = target.title.takeUnless { target.unavailable },
            unitWorkReason = target.reason,
            openMistakeTopics = mistakeLog(pack, learner).count { !it.fixedSince },
        ).let { base ->
            val skillInputs = readSkillInputs(context, learner.currentUnitNumber, java.time.LocalDate.now().toEpochDay())
            val steps = skillSteps(skillInputs)
            base.copy(skills = steps, skillFocus = skillInputs.focus != null && steps.isNotEmpty() &&
                (steps.first().skill == skillInputs.focus || (skillInputs.focus == TestSkill.WRITING && steps.first().skill == TestSkill.READING)))
        }
    }
    val plan = remember(inputs) { inputs?.let(::studyPlan) }
    val checklist = rememberGoverned(pack, learner, label = "today-checklist", refreshKey = minute) {
        unit?.let { current ->
            val reached = dev.russiancompanion.v2.curriculum.practiceUnitNumbers(pack, learner).toSet()
            val due = dueSpacedReviews(pack, learner.spacedReviews, reached, minute * 60_000).size
            unitAssignmentChecklist(pack, current, learner, due)
        }
    }
    val governed = rememberGoverned(pack, learner, label = "today") {
        val current = unit
        Triple(
            current?.let { currentObjective(pack, it, learner) }?.let { it.copy(title = OBJECTIVE_LABELS[it.id] ?: it.title) },
            current?.let { todaysSession(pack, it, learner) },
            current?.let { recordedSessionCount(pack, it, learner) } ?: 0,
        )
    }
    val doneSteps = rememberGoverned(pack, learner, label = "today-plan") {
        unit?.sessions?.associate { session ->
            session.id to session.steps.all { completedStepCounts(pack, learner, it.id) }
        } ?: emptyMap()
    }
    if (governed == null) {
        V2Scaffold(title = "Today", tab = V2Tab.TODAY, onTab = onTab) {
            Text("Preparing today's plan")
        }
        return
    }
    val objective = governed.first
    val today = governed.second
    val recorded = governed.third
    var showPlan by rememberSaveable(learner.currentUnitNumber) { mutableStateOf(false) }
    V2Scaffold(
        title = "Today",
        tab = V2Tab.TODAY,
        onTab = onTab,
        footer = {
            androidx.compose.foundation.layout.Box(Modifier.padding(16.dp)) {
                V2SecondaryButton(
                    text = if (target.unavailable) "Unavailable" else "Browse unit work",
                    onClick = { onContinue(target) },
                    enabled = !target.unavailable,
                    tag = "v2-continue",
                )
            }
        },
    ) {
        V2LearnerText(
            "Unit ${learner.currentUnitNumber} · ${unit?.topicLabel() ?: "Unavailable"}",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading(); testTag = "v2-today-unit" },
        )
        V2LearnerText(objective?.title ?: "No current objective", modifier = Modifier.semantics { testTag = "v2-today-objective" })
        Spacer(Modifier.height(12.dp))
        if (target.unavailable) {
            V2LearnerText(target.title, style = MaterialTheme.typography.titleMedium)
            Text(target.reason)
            Spacer(Modifier.height(12.dp))
        }
        // Skill practice that is not the current focus sits below today's session, so the session stays on the first screen.
        val laterSkills = inputs?.laterSkillSteps(plan.orEmpty()).orEmpty()
        if (plan == null) Text("Preparing your study plan") else V2StudyPlanList(plan.filterNot { it in laterSkills }, onStudy)
        Spacer(Modifier.height(12.dp))
        if (today != null) {
            Text("Today’s session", style = MaterialTheme.typography.titleMedium)
            V2LearnerText("${today.title} · ${today.estimatedMinutes} min of a ${learner.dailyMinutes}-minute commitment")
        } else {
            Text("Today’s session is complete for this unit.")
        }
        V2Status("$recorded of ${unit?.sessions?.size ?: 0} sessions recorded")
        V2UnitProgressBar(recorded, unit?.sessions?.size ?: 0)
        V2SecondaryButton("Saved work", onSavedWork, tag = "v2-open-saved-work")
        if (unit != null) {
            V2SecondaryButton(
                if (showPlan) "Hide full unit plan" else "Show full unit plan",
                { showPlan = !showPlan },
            )
            if (showPlan) {
                unit.sessions.forEach { session ->
                    val done = doneSteps?.get(session.id) == true
                    V2Status("${session.title} — ${if (done) "Recorded" else "Not finished"} · ${session.estimatedMinutes} min")
                }
            }
        }
        // Skill practice, the test plan, the week view and the listening shortcut sit below today's session.
        Spacer(Modifier.height(12.dp))
        V2SkillStepList(laterSkills, onStudy)
        val testPlan = remember(minute) { testPlanSummary(TestPlanStore(context), java.time.LocalDate.now().toEpochDay()) }
        V2Card("Test plan", testPlan, null, onTestPlan, tag = "v2-open-test-plan")
        V2Card("This week", "Your hours, the binder lesson, the reader, your tutor and app practice in one place.", null, onWeek,
            tag = "v2-open-week")
        if (learner.currentUnitNumber > ALPHABET_LAST_UNIT) V2SecondaryButton("Listen: FAST conversations", onListening, tag = "v2-today-listening")
        // The count tiles sit below the plan so the plan and today's session stay at the top of a phone screen.
        if (inputs != null) {
            Spacer(Modifier.height(12.dp))
            V2StatRow(
                listOf(
                    V2Stat("Words due", inputs.wordsDue),
                    V2Stat("New words", inputs.wordsNew),
                    V2Stat("Reviews due", inputs.dueReviews),
                    V2Stat("Mistakes to fix", inputs.openMistakeTopics),
                ),
            )
        }
        if (unit != null) {
            Spacer(Modifier.height(12.dp))
            V2UnitTargetControl(unit.number, learner.unitTargets[unit.number], onSetUnitTarget)
            Spacer(Modifier.height(12.dp))
            Text("Unit assignments", style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading(); testTag = "v2-checklist" })
            checklist.orEmpty().forEach { entry ->
                val mark = when (entry.status) {
                    V2AssignmentStatus.DONE -> "Done"
                    V2AssignmentStatus.TODO -> "To do"
                    V2AssignmentStatus.NOT_ASSIGNED -> "Not yet assigned"
                }
                Column(Modifier.padding(vertical = 4.dp).semantics(mergeDescendants = true) { testTag = "v2-checklist-${entry.id}" }) {
                    Text("$mark · ${entry.label}")
                    entry.detail?.let { V2Status(it) }
                }
            }
        }
    }
}

@Composable
internal fun V2CourseScreen(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    onTab: (V2Tab) -> Unit,
    onOpenUnit: (Int) -> Unit,
) {
    val recordedByUnit = rememberGoverned(pack, learner, label = "course") {
        pack.units.associate { candidate ->
            candidate.number to recordedSessionCount(pack, candidate, learner)
        }
    }
    V2LazyScaffold(title = "Course", tab = V2Tab.COURSE, onTab = onTab) {
        item {
            Text(
                "All thirty units are open. Study them in any order alongside your book.",
                modifier = Modifier.padding(bottom = 12.dp).semantics { testTag = "v2-course-intro" },
            )
        }
        items(pack.units, key = { it.id }) { unit ->
            val state = unitState(pack, unit, learner)
            val status = when (state) {
                V2UnitState.CURRENT -> "Current"
                V2UnitState.AVAILABLE -> "Available"
                V2UnitState.COMPLETED -> "Completed"
                V2UnitState.LOCKED -> "Locked"
                V2UnitState.NOT_YET_INSTALLED -> "Not yet installed"
            }
            val progress = if (unit.sessions.isEmpty() || recordedByUnit == null) {
                installLabel(unit)
            } else {
                "${recordedByUnit[unit.number] ?: 0}/${unit.sessions.size}"
            }
            V2UnitRow(
                number = unit.number,
                topic = unit.topicLabel(),
                state = status,
                progress = progress,
                onClick = { onOpenUnit(unit.number) },
            )
        }
    }
}

@Composable
internal fun V2UnitScreen(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    unitNumber: Int,
    onBack: () -> Unit,
    onTab: (V2Tab) -> Unit,
    onOpenSession: (String) -> Unit,
    onAttestBook: (Int) -> Unit,
    onAdvance: (Int) -> Unit,
    onOpenCumulativeReview: () -> Unit = {},
    onOpenUnitTest: () -> Unit = {},
    onBinderSelfCheck: () -> Unit = {},
    onSetCurrentUnit: (Int) -> Unit = {},
    onOpenLessonNotes: () -> Unit = {},
    onOpenFast: (Int) -> Unit = {},
    onOpenWords: () -> Unit = {},
    onOpenStep: (String, Int) -> Unit = { sessionId, _ -> onOpenSession(sessionId) },
) {
    val unit = pack.unit(unitNumber) ?: return
    val state = unitState(pack, unit, learner)
    val decision = rememberGoverned(pack, learner, label = "unit") { advancementDecision(pack, unit, learner) }
    V2Scaffold(title = "Unit ${unit.number}", tab = V2Tab.COURSE, onTab = onTab, onBack = onBack) {
        Text(
            unit.topicLabel(),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading(); testTag = "v2-unit-heading" },
        )
        Text(
            when (state) {
                V2UnitState.NOT_YET_INSTALLED -> "Not yet installed"
                V2UnitState.LOCKED -> "Locked by prerequisite"
                V2UnitState.CURRENT -> "Current"
                V2UnitState.AVAILABLE -> "Available"
                V2UnitState.COMPLETED -> "Completed"
            },
            modifier = Modifier.semantics { testTag = "v2-unit-state" },
        )
        Text("Penguin Lesson ${unit.penguinLesson}", modifier = Modifier.semantics { testTag = "v2-unit-install" })
        if (state == V2UnitState.NOT_YET_INSTALLED) {
            Text("This unit is on the map so you can see the Penguin sequence. It has no lesson content, audio, or completion path.")
            return@V2Scaffold
        }
        if (state == V2UnitState.LOCKED) {
            Text("Finish the previous openable unit before this one opens as current work.")
            return@V2Scaffold
        }
        if (unit.number == 1) {
            Text("Letter board", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { testTag = "v2-section-letter-board" })
            V2LetterBoard(pack.letters)
            Spacer(Modifier.height(12.dp))
        }
        V2PrimaryButton("Read the lesson", onOpenLessonNotes, tag = "v2-open-lesson-notes")
        FastLessons.forUnit(unit.number).forEach { fast ->
            V2SecondaryButton(FastLessons.label(fast), { onOpenFast(fast) }, tag = "v2-open-fast-$fast")
        }
        V2SecondaryButton("Learn this unit's words", onOpenWords, tag = "v2-open-unit-words")
        if (unit.number != learner.currentUnitNumber) {
            V2SecondaryButton("Make this my current unit", { onSetCurrentUnit(unit.number) }, tag = "v2-set-current-unit")
        }
        Text("Sessions", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { testTag = "v2-section-sessions" })
        unit.sessions.forEach { session ->
            V2Card(
                title = session.title,
                body = "${session.estimatedMinutes} min · ${session.steps.size} steps",
                onClick = { onOpenSession(session.id) },
            )
        }
        V2SecondaryButton("I completed the book work for this unit", { onAttestBook(unit.number) })
        unit.advancement?.let { rule ->
            Text(
                advancementRuleSummary(rule),
                modifier = Modifier.semantics { testTag = "v2-advancement-rule" },
            )
        }
        if (cumulativeReviewPolicy(unit.number) != null) {
            Text(pack.reviewCopy.text("beforeAdvancing"))
            V2SecondaryButton(cumulativeReviewTitle(pack, unit.number), onOpenCumulativeReview, tag = "v2-open-cumulative-review")
        }
        if (decision == null) {
            V2Status("Preparing advancement")
        } else {
            V2Status(
                if (decision.allowed) {
                    "App unit complete. Your paper sheet's gate (80% first try, clean copy, mistakes logged) is separate."
                } else {
                    "Remaining: ${decision.remaining.joinToString("; ")}"
                },
            )
            V2PrimaryButton("Mark unit done and go to the next", { onAdvance(unit.number) }, enabled = decision.allowed, tag = "v2-advance")
            if (!decision.allowed) {
                val missing = rememberGoverned(pack, learner, label = "unit-missing") { missingRecognitionChecks(pack, unit, learner) }
                if (!missing.isNullOrEmpty()) {
                    Text("Questions not yet answered correctly (${missing.size})", style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { testTag = "v2-missing-checks" })
                    Text("Each of these must be answered right once in its lesson. Tap one to go straight to it.")
                    missing.forEach { m ->
                        val where = m.session?.let { "${it.title}, step ${m.stepIndex + 1}" } ?: "not in a lesson step"
                        val cue = m.item.promptLetter?.takeIf { m.item.promptLetterRole == "CUE" }?.let { " ($it)" }.orEmpty()
                        if (m.session != null) {
                            V2SecondaryButton("${m.item.prompt}$cue · $where", { onOpenStep(m.session.id, m.stepIndex) },
                                tag = "v2-missing-${m.item.id}")
                        } else {
                            V2LearnerText("${m.item.prompt}$cue · $where", modifier = Modifier.semantics { testTag = "v2-missing-${m.item.id}" })
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        V2UnitCourseworkSection(pack, learner, unit, onOpenUnitTest, onBinderSelfCheck)
    }
}

@Composable
internal fun V2SessionScreen(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    sessionId: String,
    initialIndex: Int,
    remedial: Boolean,
    selections: Map<String, String>,
    lockedItemIds: Set<String>,
    pendingKeys: Set<String>,
    noteDrafts: Map<String, String>,
    onBack: () -> Unit,
    onCompleteStep: (String, () -> Unit) -> Unit,
    onAttempt: (String, String, String) -> Boolean,
    onBookmark: (String, String) -> Unit,
    onNoteDraft: (String, String) -> Unit,
    onNote: (String, String) -> Unit,
    onTutor: (String, String) -> Unit,
    onOpenReference: (String) -> Unit,
    onRemediate: (String) -> Unit,
    onReturnToCheck: () -> Unit,
    onPosition: (String, Int) -> Unit,
    onFinished: () -> Unit,
) {
    val session = pack.session(sessionId) ?: return
    var index by rememberSaveable(sessionId) {
        mutableIntStateOf(initialIndex.coerceIn(0, session.steps.lastIndex))
    }
    val routeStep = session.steps[index]
    var shownStepId by rememberSaveable(routeStep.id) { mutableStateOf(routeStep.id) }
    val step = if (remedial) pack.step(shownStepId)?.second ?: routeStep else routeStep
    val lessonAudio = LocalLessonAudio.current
    val lessonClips = lessonAudio?.clips
    LaunchedEffect(lessonAudio, pack, step.id) {
        withContext(Dispatchers.IO) {
            lessonAudio?.preloadStep(pack, step, includeWordClips = step.kind != "CHECK")
        }
    }
    var activeListenWord by remember(step.id) { mutableStateOf<String?>(null) }
    var answerDrafts by rememberSaveable(step.id) { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    // A new option order on each visit to a step, stable while the step stays open.
    val optionVisit = rememberSaveable(step.id) { kotlin.random.Random.nextLong().toString(16) }
    val lessonBack = V2LessonBackAction(step.id, answerDrafts.values.any { it }, onBack)
    val requiredItemIds = remember(pack, step.id) { stepCompletionItemIds(pack, step.id).toSet() }
    fun selectedAnswer(stepId: String, itemId: String): String? {
        return selections[governedSelectionKey(stepId, itemId)]
    }
    val isolatedQuestions = remember(pack, step.id) {
        step.kind == "CHECK" || pack.units.any { unit -> unit.objectives.any { objective ->
            objective.gating && objective.checkItemIds.any { it in step.itemIds }
        } }
    }
    var questionIndex by rememberSaveable(step.id) {
        val unanswered = step.itemIds.indexOfFirst { selectedAnswer(step.id, it) == null }
        mutableIntStateOf(if (unanswered >= 0) unanswered else step.itemIds.lastIndex.coerceAtLeast(0))
    }
    val visibleItemIds = if (isolatedQuestions) listOfNotNull(step.itemIds.getOrNull(questionIndex)) else step.itemIds
    val nextQuestion = isolatedQuestions && questionIndex < step.itemIds.lastIndex
    val questionState = rememberSaveableStateHolder()
    val guidedPractice = if (remedial) reviewedGuidedPractice(pack, routeStep.id) else emptyList()
    val guidedIndex = guidedPractice.indexOf(step.id)
    val navigationOpen = remember { mutableStateOf(true) }
    val consumedSteps = remember { mutableSetOf<String>() }
    DisposableEffect(Unit) {
        navigationOpen.value = true
        onDispose { navigationOpen.value = false }
    }
    if (!remedial) {
        LaunchedEffect(session.id, index) {
            onPosition(session.id, index)
        }
    }
    V2Scaffold(
        title = session.title,
        tab = null,
        onTab = {},
        onBack = lessonBack.back,
        contentModifier = lessonStepMotion(step.id),
        footer = {
            androidx.compose.foundation.layout.Box(Modifier.padding(16.dp)) {
                if (remedial && nextQuestion) {
                    V2PrimaryButton(stringResource(R.string.assessment_next_question), { questionIndex += 1 },
                        tag = "v2-next-practice")
                } else if (remedial && guidedIndex < 0 && guidedPractice.isNotEmpty()) {
                    V2PrimaryButton(
                        text = "Review the guided practice",
                        onClick = { shownStepId = guidedPractice.first() },
                        tag = "v2-review-practice",
                    )
                } else if (remedial && guidedIndex >= 0 && guidedIndex < guidedPractice.lastIndex) {
                    V2PrimaryButton(
                        text = "Next guided practice",
                        onClick = { shownStepId = guidedPractice[guidedIndex + 1] },
                        tag = "v2-next-practice",
                    )
                } else if (remedial) {
                    V2PrimaryButton(
                        text = "Return to the check",
                        onClick = onReturnToCheck,
                        tag = "v2-return-to-check",
                    )
                } else {
                    val requiredBeforeContinuing = if (nextQuestion) visibleItemIds.filter { it in requiredItemIds } else requiredItemIds
                    val unanswered = requiredBeforeContinuing.any { selectedAnswer(step.id, it) == null }
                    V2PrimaryButton(
                        text = if (nextQuestion) stringResource(R.string.assessment_next_question)
                            else if (index == session.steps.lastIndex) "Finish session" else step.dominantAction,
                        onClick = {
                            if (unanswered) return@V2PrimaryButton
                            if (nextQuestion) {
                                questionIndex += 1
                                return@V2PrimaryButton
                            }
                            val stepId = step.id
                            onCompleteStep(stepId) {
                                if (!navigationOpen.value || !consumedSteps.add(stepId)) return@onCompleteStep
                                if (index == session.steps.lastIndex) onFinished() else index += 1
                            }
                        },
                        enabled = "step:${step.id}" !in pendingKeys && !unanswered,
                        tag = "v2-session-continue",
                    )
                }
            }
        },
    ) {
        V2LearnerText(step.title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading(); testTag = "v2-step-title" })
        V2Status(stepStatus(index, session.steps.size, step.kind))
        V2ProgressLine(index + 1, session.steps.size, Modifier.padding(bottom = 8.dp))
            V2LearnerText(step.body)
            if (requiredItemIds.any { selectedAnswer(step.id, it) == null }) {
                V2Status(if (requiredItemIds.size == step.itemIds.size) {
                    "Answer each item before this step is recorded."
                } else {
                    "Answer each required item before this step is recorded."
                })
            }
        step.exampleIds.forEach { exampleId ->
            val example = pack.example(exampleId) ?: return@forEach
            V2LearnerText(
                example.display,
                style = MaterialTheme.typography.bodyLarge,
                russianExample = true,
                modifier = Modifier.semantics { testTag = "v2-example-$exampleId" },
            )
            if (example.note.isNotBlank()) {
                V2LearnerText(
                    example.note,
                    modifier = Modifier.semantics { testTag = "v2-example-note-$exampleId" },
                )
            }
            if (step.kind != "CHECK") {
                val reference = lessonClips?.exampleReference(example.id, example.display)
                V2WordListen(reference, step.id, example.id, example.display, activeListenWord) { activeListenWord = it }
            }
        }
        step.unavailableReason?.let { V2Status("Unavailable: $it") }
        step.bookDirection?.let { Text("Book work: $it") }
        step.companionDirection?.let { Text("Companion: $it") }
        step.referenceIds.forEach { id ->
            V2SecondaryButton(pack.reference(id)?.title ?: id, { onOpenReference(id) })
        }
        if (isolatedQuestions && questionIndex > 0) {
            V2SecondaryButton(stringResource(R.string.assessment_previous_question), { questionIndex -= 1 })
        }
        visibleItemIds.forEach { itemId ->
            val item = pack.item(itemId) ?: return@forEach
            questionState.SaveableStateProvider(governedSelectionKey(step.id, itemId)) {
                if (itemId !in requiredItemIds) V2Status("Optional practice · not required to complete this step")
                val selected = selectedAnswer(step.id, item.id)
                val locked = item.id in lockedItemIds
                V2QuestionCue(item, "v2-prompt-letter")
                val displayedWord = if (step.kind == "CHECK") null
                    else item.promptLetter?.takeIf { item.promptLetterRole == "CUE" } ?: selected
                if (displayedWord != null) {
                    val reference = lessonClips?.itemReference(item.id, displayedWord)
                    V2WordListen(reference, step.id, item.id, displayedWord, activeListenWord) { activeListenWord = it }
                }
                V2LearnerText(item.prompt, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { testTag = "v2-item-prompt-${item.id}" })
                if (item.isTypedResponse()) {
                    V2TypedResponseInput(item, step.id, selected, !locked,
                        onDraftChanged = { answerDrafts = answerDrafts + (item.id to it) }) { value -> onAttempt(item.id, value, step.id) }
                } else lessonPresentedOptions(item, step.id, optionVisit).forEach { option ->
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(selected = selected == option, enabled = !locked,
                                role = Role.RadioButton,
                                onClick = { if (selected != option) onAttempt(item.id, option, step.id) })
                            .semantics { testTag = "v2-option-${item.id}-$option" },
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = selected == option,
                            enabled = !locked,
                            onClick = null,
                        )
                        V2LearnerText(option)
                    }
                }
                if (selected != null) {
                    val correct = scoreCheckedResponse(item, selected) == true
                    V2AnswerOutcome(
                        correct,
                        if (correct) "Recorded as correct. ${item.feedback}" else "Not quite. Try again. ${item.feedback}",
                        modifier = Modifier.semantics { testTag = "v2-item-feedback-${item.id}" },
                    )
                    selectedWrongOptionRationale(item, selected)?.let { rationale ->
                        V2LearnerText(rationale, Modifier.semantics { testTag = "v2-item-rationale-${item.id}" })
                    }
                    if (!correct) {
                        V2MistakeHelp(item, selected, tag = "v2-mistake-${item.id}")
                        step.remediationStepId?.let { target ->
                            V2SecondaryButton(
                                "Open the explanation",
                                { onRemediate(target) },
                                tag = "v2-remediation-${item.id}",
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        val note = noteDrafts[step.id].orEmpty()
        // Owner feedback 12/12/2026 ("too much crammed into every page"): bookmark, note and tutor tools sit behind one
        // button, open by default only while a note draft exists.
        var toolsOpen by rememberSaveable(step.id) { mutableStateOf(note.isNotBlank()) }
        TextButton(
            onClick = { toolsOpen = !toolsOpen },
            modifier = Modifier.heightIn(min = 48.dp).semantics { testTag = "v2-step-tools" },
        ) { Text(if (toolsOpen) "Hide notes and bookmarks" else "Notes, bookmark and tutor") }
        if (toolsOpen) androidx.compose.foundation.layout.Column(Modifier.semantics { testTag = "v2-step-tools-panel" }) {
        V2SecondaryButton("Bookmark this step", { onBookmark(step.id, "STEP") })
        OutlinedTextField(
            value = note,
            onValueChange = { onNoteDraft(step.id, it) },
            label = { Text("Local note") },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTag = "v2-note-draft" },
        )
        V2SecondaryButton(
            "Save note",
            { if (note.isNotBlank()) onNote(step.id, note) },
            enabled = note.isNotBlank() && "note:${step.id}" !in pendingKeys,
            tag = "v2-save-note",
        )
        V2SecondaryButton(
            "Mark a question for a tutor",
            { onTutor(step.id, note.ifBlank { "Please review this step." }) },
            enabled = "tutor:${step.id}" !in pendingKeys,
            tag = "v2-tutor",
        )
        }
        learner.notes.filter { it.targetId == step.id }.forEach { saved ->
            Text(
                "Saved note: ${saved.text}",
                modifier = Modifier.semantics { testTag = "v2-saved-note-${saved.id}" },
            )
        }
        learner.tutorItems.filter { it.targetId == step.id }.forEach { saved ->
            Text(
                "Tutor question: ${saved.note}",
                modifier = Modifier.semantics { testTag = "v2-saved-tutor-${saved.id}" },
            )
        }
    }
}

@Composable
internal fun V2PracticeScreen(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    onTab: (V2Tab) -> Unit,
    onAlphabet: () -> Unit,
    onLab: (String) -> Unit,
    onSavedWork: () -> Unit,
    onWords: () -> Unit = {},
    onPlacement: () -> Unit = {},
    onMockTest: () -> Unit = {},
    onListening: () -> Unit = {},
    onSpeaking: () -> Unit = {},
    onReading: () -> Unit = {},
    onExam: () -> Unit = {},
    onAlphabetCheck: () -> Unit = {},
) {
    val minute = rememberReviewMinute()
    val audio = LocalLessonAudio.current?.clips
    val choices = rememberGoverned(pack, learner, label = "practice", refreshKey = minute to audio) {
        val offers = practiceOffers(pack, learner, audio)
        val recommended = offers.firstOrNull { offer ->
            offer.runnable && (offer.id in setOf("listening", "pronunciation") || practiceQueue(pack, learner, offer.id).isNotEmpty())
        }
        offers to recommended
    }
    val recommended = choices?.second
    val alphabetDetail = "Letter board, print pairs, and confusable forms."
    V2Scaffold(title = "Practice", tab = V2Tab.PRACTICE, onTab = onTab) {
        PracticeGroupHeading("Today", "v2-practice-group-today")
        Text(
            recommended?.detail ?: alphabetDetail,
            modifier = Modifier.semantics { testTag = "v2-practice-heading" },
        )
        V2PrimaryButton(recommended?.title ?: "Alphabet Lab", {
            if (recommended == null) onAlphabet() else onLab(recommended.id)
        }, tag = "v2-practice-recommended")
        PracticeGroupHeading("By skill", "v2-practice-group-skill")
        if (recommended != null) V2Card("Alphabet Lab", alphabetDetail, "Available", onAlphabet)
        V2Card("Words", "Learn and review the words for your units, with recordings. New words and due words each day.",
            null, onWords, tag = "v2-open-words")
        V2Card("Listening: FAST conversations", "Hear a short conversation once at normal speed, answer, fill a gap, then read along.",
            null, onListening, tag = "v2-open-listening")
        V2Card("Speaking turns", "Answer aloud in $SPEAKING_SECONDS seconds, change a detail, ask a question back. Build a tutor brief.",
            null, onSpeaking, tag = "v2-open-speaking")
        V2Card("Reading and writing", "A short text for each of Units 1 to 20, three questions, then a few sentences of your own.",
            null, onReading, tag = "v2-open-reading")
        PracticeGroupHeading("Tests", "v2-practice-group-tests")
        V2Card("Alphabet check: no chart", "The 33 letters and 20 words in the binder's decoding code, without the chart. Forms A to C or mixed practice.",
            null, onAlphabetCheck, tag = "v2-open-alphabet-check")
        V2Card("Short skills check: A1 or A2", "Words, listening, grammar and reading from Units 1 to 20, plus dialogues at A2, scored by part.",
            null, onMockTest, tag = "v2-open-mock-test")
        V2Card("Placement test", "Find the unit that matches what you already know.", null, onPlacement, tag = "v2-open-placement")
        V2Card("55-minute rehearsal: timed", "Five timed parts like a rating test: listening, reading, grammar and words, writing, speaking.",
            null, onExam, tag = "v2-open-exam")
        V2SecondaryButton("Saved work", onSavedWork, tag = "v2-open-saved-work")
        if (unit != null) {
            V2SecondaryButton(
                if (showPlan) "Hide full unit plan" else "Show full unit plan",
                { showPlan = !showPlan },
            )
            if (showPlan) {
                unit.sessions.forEach { session ->
                    val done = doneSteps?.get(session.id) == true
                    V2Status("${session.title} — ${if (done) "Recorded" else "Not finished"} · ${session.estimatedMinutes} min")
                }
            }
        }
        // Skill practice, the test plan, the week view and the listening shortcut sit below today's session.
        Spacer(Modifier.height(12.dp))
        V2SkillStepList(laterSkills, onStudy)
        val testPlan = remember(minute) { testPlanSummary(TestPlanStore(context), java.time.LocalDate.now().toEpochDay()) }
        V2Card("Test plan", testPlan, null, onTestPlan, tag = "v2-open-test-plan")
        V2Card("This week", "Your hours, the binder lesson, the reader, your tutor and app practice in one place.", null, onWeek,
            tag = "v2-open-week")
        if (learner.currentUnitNumber > ALPHABET_LAST_UNIT) V2SecondaryButton("Listen: FAST conversations", onListening, tag = "v2-today-listening")
        // The count tiles sit below the plan so the plan and today's session stay at the top of a phone screen.
        if (inputs != null) {
            Spacer(Modifier.height(12.dp))
            V2StatRow(
                listOf(
                    V2Stat("Words due", inputs.wordsDue),
                    V2Stat("New words", inputs.wordsNew),
                    V2Stat("Reviews due", inputs.dueReviews),
                    V2Stat("Mistakes to fix", inputs.openMistakeTopics),
                ),
            )
        }
        if (unit != null) {
            Spacer(Modifier.height(12.dp))
            V2UnitTargetControl(unit.number, learner.unitTargets[unit.number], onSetUnitTarget)
            Spacer(Modifier.height(12.dp))
            Text("Unit assignments", style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading(); testTag = "v2-checklist" })
            checklist.orEmpty().forEach { entry ->
                val mark = when (entry.status) {
                    V2AssignmentStatus.DONE -> "Done"
                    V2AssignmentStatus.TODO -> "To do"
                    V2AssignmentStatus.NOT_ASSIGNED -> "Not yet assigned"
                }
                Column(Modifier.padding(vertical = 4.dp).semantics(mergeDescendants = true) { testTag = "v2-checklist-${entry.id}" }) {
                    Text("$mark · ${entry.label}")
                    entry.detail?.let { V2Status(it) }
                }
            }
        }
    }
}

@Composable
internal fun V2CourseScreen(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    onTab: (V2Tab) -> Unit,
    onOpenUnit: (Int) -> Unit,
) {
    val recordedByUnit = rememberGoverned(pack, learner, label = "course") {
        pack.units.associate { candidate ->
            candidate.number to recordedSessionCount(pack, candidate, learner)
        }
    }
    V2LazyScaffold(title = "Course", tab = V2Tab.COURSE, onTab = onTab) {
        item {
            Text(
                "All thirty units are open. Study them in any order alongside your book.",
                modifier = Modifier.padding(bottom = 12.dp).semantics { testTag = "v2-course-intro" },
            )
        }
        items(pack.units, key = { it.id }) { unit ->
            val state = unitState(pack, unit, learner)
            val status = when (state) {
                V2UnitState.CURRENT -> "Current"
                V2UnitState.AVAILABLE -> "Available"
                V2UnitState.COMPLETED -> "Completed"
                V2UnitState.LOCKED -> "Locked"
                V2UnitState.NOT_YET_INSTALLED -> "Not yet installed"
            }
            val progress = if (unit.sessions.isEmpty() || recordedByUnit == null) {
                installLabel(unit)
            } else {
                "${recordedByUnit[unit.number] ?: 0}/${unit.sessions.size}"
            }
            V2UnitRow(
                number = unit.number,
                topic = unit.topicLabel(),
                state = status,
                progress = progress,
                onClick = { onOpenUnit(unit.number) },
            )
        }
    }
}

@Composable
internal fun V2UnitScreen(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    unitNumber: Int,
    onBack: () -> Unit,
    onTab: (V2Tab) -> Unit,
    onOpenSession: (String) -> Unit,
    onAttestBook: (Int) -> Unit,
    onAdvance: (Int) -> Unit,
    onOpenCumulativeReview: () -> Unit = {},
    onOpenUnitTest: () -> Unit = {},
    onBinderSelfCheck: () -> Unit = {},
    onSetCurrentUnit: (Int) -> Unit = {},
    onOpenLessonNotes: () -> Unit = {},
    onOpenFast: (Int) -> Unit = {},
    onOpenWords: () -> Unit = {},
    onOpenStep: (String, Int) -> Unit = { sessionId, _ -> onOpenSession(sessionId) },
) {
    val unit = pack.unit(unitNumber) ?: return
    val state = unitState(pack, unit, learner)
    val decision = rememberGoverned(pack, learner, label = "unit") { advancementDecision(pack, unit, learner) }
    V2Scaffold(title = "Unit ${unit.number}", tab = V2Tab.COURSE, onTab = onTab, onBack = onBack) {
        Text(
            unit.topicLabel(),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading(); testTag = "v2-unit-heading" },
        )
        Text(
            when (state) {
                V2UnitState.NOT_YET_INSTALLED -> "Not yet installed"
                V2UnitState.LOCKED -> "Locked by prerequisite"
                V2UnitState.CURRENT -> "Current"
                V2UnitState.AVAILABLE -> "Available"
                V2UnitState.COMPLETED -> "Completed"
            },
            modifier = Modifier.semantics { testTag = "v2-unit-state" },
        )
        Text("Penguin Lesson ${unit.penguinLesson}", modifier = Modifier.semantics { testTag = "v2-unit-install" })
        if (state == V2UnitState.NOT_YET_INSTALLED) {
            Text("This unit is on the map so you can see the Penguin sequence. It has no lesson content, audio, or completion path.")
            return@V2Scaffold
        }
        if (state == V2UnitState.LOCKED) {
            Text("Finish the previous openable unit before this one opens as current work.")
            return@V2Scaffold
        }
        if (unit.number == 1) {
            Text("Letter board", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { testTag = "v2-section-letter-board" })
            V2LetterBoard(pack.letters)
            Spacer(Modifier.height(12.dp))
        }
        V2PrimaryButton("Read the lesson", onOpenLessonNotes, tag = "v2-open-lesson-notes")
        FastLessons.forUnit(unit.number).forEach { fast ->
            V2SecondaryButton(FastLessons.label(fast), { onOpenFast(fast) }, tag = "v2-open-fast-$fast")
        }
        V2SecondaryButton("Learn this unit's words", onOpenWords, tag = "v2-open-unit-words")
        if (unit.number != learner.currentUnitNumber) {
            V2SecondaryButton("Make this my current unit", { onSetCurrentUnit(unit.number) }, tag = "v2-set-current-unit")
        }
        Text("Sessions", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { testTag = "v2-section-sessions" })
        unit.sessions.forEach { session ->
            V2Card(
                title = session.title,
                body = "${session.estimatedMinutes} min · ${session.steps.size} steps",
                onClick = { onOpenSession(session.id) },
            )
        }
        V2SecondaryButton("I completed the book work for this unit", { onAttestBook(unit.number) })
        unit.advancement?.let { rule ->
            Text(
                advancementRuleSummary(rule),
                modifier = Modifier.semantics { testTag = "v2-advancement-rule" },
            )
        }
        if (cumulativeReviewPolicy(unit.number) != null) {
            Text(pack.reviewCopy.text("beforeAdvancing"))
            V2SecondaryButton(cumulativeReviewTitle(pack, unit.number), onOpenCumulativeReview, tag = "v2-open-cumulative-review")
        }
        if (decision == null) {
            V2Status("Preparing advancement")
        } else {
            V2Status(
                if (decision.allowed) {
                    "App unit complete. Your paper sheet's gate (80% first try, clean copy, mistakes logged) is separate."
                } else {
                    "Remaining: ${decision.remaining.joinToString("; ")}"
                },
            )
            V2PrimaryButton("Mark unit done and go to the next", { onAdvance(unit.number) }, enabled = decision.allowed, tag = "v2-advance")
            if (!decision.allowed) {
                val missing = rememberGoverned(pack, learner, label = "unit-missing") { missingRecognitionChecks(pack, unit, learner) }
                if (!missing.isNullOrEmpty()) {
                    Text("Questions not yet answered correctly (${missing.size})", style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { testTag = "v2-missing-checks" })
                    Text("Each of these must be answered right once in its lesson. Tap one to go straight to it.")
                    missing.forEach { m ->
                        val where = m.session?.let { "${it.title}, step ${m.stepIndex + 1}" } ?: "not in a lesson step"
                        val cue = m.item.promptLetter?.takeIf { m.item.promptLetterRole == "CUE" }?.let { " ($it)" }.orEmpty()
                        if (m.session != null) {
                            V2SecondaryButton("${m.item.prompt}$cue · $where", { onOpenStep(m.session.id, m.stepIndex) },
                                tag = "v2-missing-${m.item.id}")
                        } else {
                            V2LearnerText("${m.item.prompt}$cue · $where", modifier = Modifier.semantics { testTag = "v2-missing-${m.item.id}" })
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        V2UnitCourseworkSection(pack, learner, unit, onOpenUnitTest, onBinderSelfCheck)
    }
}

@Composable
internal fun V2SessionScreen(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    sessionId: String,
    initialIndex: Int,
    remedial: Boolean,
    selections: Map<String, String>,
    lockedItemIds: Set<String>,
    pendingKeys: Set<String>,
    noteDrafts: Map<String, String>,
    onBack: () -> Unit,
    onCompleteStep: (String, () -> Unit) -> Unit,
    onAttempt: (String, String, String) -> Boolean,
    onBookmark: (String, String) -> Unit,
    onNoteDraft: (String, String) -> Unit,
    onNote: (String, String) -> Unit,
    onTutor: (String, String) -> Unit,
    onOpenReference: (String) -> Unit,
    onRemediate: (String) -> Unit,
    onReturnToCheck: () -> Unit,
    onPosition: (String, Int) -> Unit,
    onFinished: () -> Unit,
) {
    val session = pack.session(sessionId) ?: return
    var index by rememberSaveable(sessionId) {
        mutableIntStateOf(initialIndex.coerceIn(0, session.steps.lastIndex))
    }
    val routeStep = session.steps[index]
    var shownStepId by rememberSaveable(routeStep.id) { mutableStateOf(routeStep.id) }
    val step = if (remedial) pack.step(shownStepId)?.second ?: routeStep else routeStep
    val lessonAudio = LocalLessonAudio.current
    val lessonClips = lessonAudio?.clips
    LaunchedEffect(lessonAudio, pack, step.id) {
        withContext(Dispatchers.IO) {
            lessonAudio?.preloadStep(pack, step, includeWordClips = step.kind != "CHECK")
        }
    }
    var activeListenWord by remember(step.id) { mutableStateOf<String?>(null) }
    var answerDrafts by rememberSaveable(step.id) { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    // A new option order on each visit to a step, stable while the step stays open.
    val optionVisit = rememberSaveable(step.id) { kotlin.random.Random.nextLong().toString(16) }
    val lessonBack = V2LessonBackAction(step.id, answerDrafts.values.any { it }, onBack)
    val requiredItemIds = remember(pack, step.id) { stepCompletionItemIds(pack, step.id).toSet() }
    fun selectedAnswer(stepId: String, itemId: String): String? {
        return selections[governedSelectionKey(stepId, itemId)]
    }
    val isolatedQuestions = remember(pack, step.id) {
        step.kind == "CHECK" || pack.units.any { unit -> unit.objectives.any { objective ->
            objective.gating && objective.checkItemIds.any { it in step.itemIds }
        } }
    }
    var questionIndex by rememberSaveable(step.id) {
        val unanswered = step.itemIds.indexOfFirst { selectedAnswer(step.id, it) == null }
        mutableIntStateOf(if (unanswered >= 0) unanswered else step.itemIds.lastIndex.coerceAtLeast(0))
    }
    val visibleItemIds = if (isolatedQuestions) listOfNotNull(step.itemIds.getOrNull(questionIndex)) else step.itemIds
    val nextQuestion = isolatedQuestions && questionIndex < step.itemIds.lastIndex
    val questionState = rememberSaveableStateHolder()
    val guidedPractice = if (remedial) reviewedGuidedPractice(pack, routeStep.id) else emptyList()
    val guidedIndex = guidedPractice.indexOf(step.id)
    val navigationOpen = remember { mutableStateOf(true) }
    val consumedSteps = remember { mutableSetOf<String>() }
    DisposableEffect(Unit) {
        navigationOpen.value = true
        onDispose { navigationOpen.value = false }
    }
    if (!remedial) {
        LaunchedEffect(session.id, index) {
            onPosition(session.id, index)
        }
    }
    V2Scaffold(
        title = session.title,
        tab = null,
        onTab = {},
        onBack = lessonBack.back,
        contentModifier = lessonStepMotion(step.id),
        footer = {
            androidx.compose.foundation.layout.Box(Modifier.padding(16.dp)) {
                if (remedial && nextQuestion) {
                    V2PrimaryButton(stringResource(R.string.assessment_next_question), { questionIndex += 1 },
                        tag = "v2-next-practice")
                } else if (remedial && guidedIndex < 0 && guidedPractice.isNotEmpty()) {
                    V2PrimaryButton(
                        text = "Review the guided practice",
                        onClick = { shownStepId = guidedPractice.first() },
                        tag = "v2-review-practice",
                    )
                } else if (remedial && guidedIndex >= 0 && guidedIndex < guidedPractice.lastIndex) {
                    V2PrimaryButton(
                        text = "Next guided practice",
                        onClick = { shownStepId = guidedPractice[guidedIndex + 1] },
                        tag = "v2-next-practice",
                    )
                } else if (remedial) {
                    V2PrimaryButton(
                        text = "Return to the check",
                        onClick = onReturnToCheck,
                        tag = "v2-return-to-check",
                    )
                } else {
                    val requiredBeforeContinuing = if (nextQuestion) visibleItemIds.filter { it in requiredItemIds } else requiredItemIds
                    val unanswered = requiredBeforeContinuing.any { selectedAnswer(step.id, it) == null }
                    V2PrimaryButton(
                        text = if (nextQuestion) stringResource(R.string.assessment_next_question)
                            else if (index == session.steps.lastIndex) "Finish session" else step.dominantAction,
                        onClick = {
                            if (unanswered) return@V2PrimaryButton
                            if (nextQuestion) {
                                questionIndex += 1
                                return@V2PrimaryButton
                            }
                            val stepId = step.id
                            onCompleteStep(stepId) {
                                if (!navigationOpen.value || !consumedSteps.add(stepId)) return@onCompleteStep
                                if (index == session.steps.lastIndex) onFinished() else index += 1
                            }
                        },
                        enabled = "step:${step.id}" !in pendingKeys && !unanswered,
                        tag = "v2-session-continue",
                    )
                }
            }
        },
    ) {
        V2LearnerText(step.title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading(); testTag = "v2-step-title" })
        V2Status(stepStatus(index, session.steps.size, step.kind))
        V2ProgressLine(index + 1, session.steps.size, Modifier.padding(bottom = 8.dp))
            V2LearnerText(step.body)
            if (requiredItemIds.any { selectedAnswer(step.id, it) == null }) {
                V2Status(if (requiredItemIds.size == step.itemIds.size) {
                    "Answer each item before this step is recorded."
                } else {
                    "Answer each required item before this step is recorded."
                })
            }
        step.exampleIds.forEach { exampleId ->
            val example = pack.example(exampleId) ?: return@forEach
            V2LearnerText(
                example.display,
                style = MaterialTheme.typography.bodyLarge,
                russianExample = true,
                modifier = Modifier.semantics { testTag = "v2-example-$exampleId" },
            )
            if (example.note.isNotBlank()) {
                V2LearnerText(
                    example.note,
                    modifier = Modifier.semantics { testTag = "v2-example-note-$exampleId" },
                )
            }
            if (step.kind != "CHECK") {
                val reference = lessonClips?.exampleReference(example.id, example.display)
                V2WordListen(reference, step.id, example.id, example.display, activeListenWord) { activeListenWord = it }
            }
        }
        step.unavailableReason?.let { V2Status("Unavailable: $it") }
        step.bookDirection?.let { Text("Book work: $it") }
        step.companionDirection?.let { Text("Companion: $it") }
        step.referenceIds.forEach { id ->
            V2SecondaryButton(pack.reference(id)?.title ?: id, { onOpenReference(id) })
        }
        if (isolatedQuestions && questionIndex > 0) {
            V2SecondaryButton(stringResource(R.string.assessment_previous_question), { questionIndex -= 1 })
        }
        visibleItemIds.forEach { itemId ->
            val item = pack.item(itemId) ?: return@forEach
            questionState.SaveableStateProvider(governedSelectionKey(step.id, itemId)) {
                if (itemId !in requiredItemIds) V2Status("Optional practice · not required to complete this step")
                val selected = selectedAnswer(step.id, item.id)
                val locked = item.id in lockedItemIds
                V2QuestionCue(item, "v2-prompt-letter")
                val displayedWord = if (step.kind == "CHECK") null
                    else item.promptLetter?.takeIf { item.promptLetterRole == "CUE" } ?: selected
                if (displayedWord != null) {
                    val reference = lessonClips?.itemReference(item.id, displayedWord)
                    V2WordListen(reference, step.id, item.id, displayedWord, activeListenWord) { activeListenWord = it }
                }
                V2LearnerText(item.prompt, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { testTag = "v2-item-prompt-${item.id}" })
                if (item.isTypedResponse()) {
                    V2TypedResponseInput(item, step.id, selected, !locked,
                        onDraftChanged = { answerDrafts = answerDrafts + (item.id to it) }) { value -> onAttempt(item.id, value, step.id) }
                } else lessonPresentedOptions(item, step.id, optionVisit).forEach { option ->
                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(selected = selected == option, enabled = !locked,
                                role = Role.RadioButton,
                                onClick = { if (selected != option) onAttempt(item.id, option, step.id) })
                            .semantics { testTag = "v2-option-${item.id}-$option" },
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = selected == option,
                            enabled = !locked,
                            onClick = null,
                        )
                        V2LearnerText(option)
                    }
                }
                if (selected != null) {
                    val correct = scoreCheckedResponse(item, selected) == true
                    V2AnswerOutcome(
                        correct,
                        if (correct) "Recorded as correct. ${item.feedback}" else "Not quite. Try again. ${item.feedback}",
                        modifier = Modifier.semantics { testTag = "v2-item-feedback-${item.id}" },
                    )
                    selectedWrongOptionRationale(item, selected)?.let { rationale ->
                        V2LearnerText(rationale, Modifier.semantics { testTag = "v2-item-rationale-${item.id}" })
                    }
                    if (!correct) {
                        V2MistakeHelp(item, selected, tag = "v2-mistake-${item.id}")
                        step.remediationStepId?.let { target ->
                            V2SecondaryButton(
                                "Open the explanation",
                                { onRemediate(target) },
                                tag = "v2-remediation-${item.id}",
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        val note = noteDrafts[step.id].orEmpty()
        // Owner feedback 12/12/2026 ("too much crammed into every page"): bookmark, note and tutor tools sit behind one
        // button, open by default only while a note draft exists.
        var toolsOpen by rememberSaveable(step.id) { mutableStateOf(note.isNotBlank()) }
        TextButton(
            onClick = { toolsOpen = !toolsOpen },
            modifier = Modifier.heightIn(min = 48.dp).semantics { testTag = "v2-step-tools" },
        ) { Text(if (toolsOpen) "Hide notes and bookmarks" else "Notes, bookmark and tutor") }
        if (toolsOpen) androidx.compose.foundation.layout.Column(Modifier.semantics { testTag = "v2-step-tools-panel" }) {
        V2SecondaryButton("Bookmark this step", { onBookmark(step.id, "STEP") })
        OutlinedTextField(
            value = note,
            onValueChange = { onNoteDraft(step.id, it) },
            label = { Text("Local note") },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTag = "v2-note-draft" },
        )
        V2SecondaryButton(
            "Save note",
            { if (note.isNotBlank()) onNote(step.id, note) },
            enabled = note.isNotBlank() && "note:${step.id}" !in pendingKeys,
            tag = "v2-save-note",
        )
        V2SecondaryButton(
            "Mark a question for a tutor",
            { onTutor(step.id, note.ifBlank { "Please review this step." }) },
            enabled = "tutor:${step.id}" !in pendingKeys,
            tag = "v2-tutor",
        )
        }
        learner.notes.filter { it.targetId == step.id }.forEach { saved ->
            Text(
                "Saved note: ${saved.text}",
                modifier = Modifier.semantics { testTag = "v2-saved-note-${saved.id}" },
            )
        }
        learner.tutorItems.filter { it.targetId == step.id }.forEach { saved ->
            Text(
                "Tutor question: ${saved.note}",
                modifier = Modifier.semantics { testTag = "v2-saved-tutor-${saved.id}" },
            )
        }
    }
}

@Composable
internal fun V2PracticeScreen(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    onTab: (V2Tab) -> Unit,
    onAlphabet: () -> Unit,
    onLab: (String) -> Unit,
    onSavedWork: () -> Unit,
    onWords: () -> Unit = {},
    onPlacement: () -> Unit = {},
    onMockTest: () -> Unit = {},
    onListening: () -> Unit = {},
    onSpeaking: () -> Unit = {},
    onReading: () -> Unit = {},
    onExam: () -> Unit = {},
    onAlphabetCheck: () -> Unit = {},
) {
    val minute = rememberReviewMinute()
    val audio = LocalLessonAudio.current?.clips
    val choices = rememberGoverned(pack, learner, label = "practice", refreshKey = minute to audio) {
        val offers = practiceOffers(pack, learner, audio)
        val recommended = offers.firstOrNull { offer ->
            offer.runnable && (offer.id in setOf("listening", "pronunciation") || practiceQueue(pack, learner, offer.id).isNotEmpty())
        }
        offers to recommended
    }
    val recommended = choices?.second
    val alphabetDetail = "Letter board, print pairs, and confusable forms."
    V2Scaffold(title = "Practice", tab = V2Tab.PRACTICE, onTab = onTab) {
        PracticeGroupHeading("Today", "v2-practice-group-today")
        Text(
            recommended?.detail ?: alphabetDetail,
            modifier = Modifier.semantics { testTag = "v2-practice-heading" },
        )
        V2PrimaryButton(recommended?.title ?: "Alphabet Lab", {
            if (recommended == null) onAlphabet() else onLab(recommended.id)
        }, tag = "v2-practice-recommended")
        if (recommended != null) V2Card("Alphabet Lab", alphabetDetail, "Available", onAlphabet)
        V2Card("Words", "Learn and review the words for your units, with recordings. New words and due words each day.",
            null, onWords, tag = "v2-open-words")
        V2Card("Listening: FAST conversations", "Hear a short conversation once at normal speed, answer, fill a gap, then read along.",
            null, onListening, tag = "v2-open-listening")
        V2Card("Speaking turns", "Answer aloud in $SPEAKING_SECONDS seconds, change a detail, ask a question back. Build a tutor brief.",
            null, onSpeaking, tag = "v2-open-speaking")
        V2Card("Short skills check: A1 or A2", "Words, listening, grammar and reading from Units 1 to 20, plus dialogues at A2, scored by part.",
            null, onMockTest, tag = "v2-open-mock-test")
        V2Card("Placement test", "Find the unit that matches what you already know.", null, onPlacement, tag = "v2-open-placement")
        V2Card("Reading and writing", "A short text for each of Units 1 to 20, three questions, then a few sentences of your own.",
            null, onReading, tag = "v2-open-reading")
        V2Card("55-minute rehearsal: timed", "Five timed parts like a rating test: listening, reading, grammar and words, writing, speaking.",
            null, onExam, tag = "v2-open-exam")
        V2SecondaryButton("Saved work", onSavedWork, tag = "v2-open-saved-work")
        val offers = choices?.first
        if (offers == null) {
            V2Status("Preparing practice")
            return@V2Scaffold
        }
        PracticeGroupHeading("Course labs", "v2-practice-group-labs")
        offers.filterNot { it.id == recommended?.id }.forEach { offer ->
            if (offer.runnable) {
                V2Card(offer.title, offer.detail, "Optional", { onLab(offer.id) })
            } else {
                V2Status("${offer.title}. ${offer.detail}")
            }
        }
    }
}

@Composable
private fun PracticeGroupHeading(text: String, tag: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.semantics { heading(); testTag = tag },
    )
}

@Composable
internal fun V2AlphabetLabScreen(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    onBack: () -> Unit,
    onRecognition: () -> Unit = {},
    onAlphabetCheck: () -> Unit = {},
) {
    var selectedId by rememberSaveable(pack.packId, pack.packVersion) { mutableStateOf<String?>(null) }
    val selected = pack.letters.firstOrNull { it.id == selectedId }
    val confusable = pack.letters.filter { !it.latinLookalike.isNullOrBlank() }
    V2Scaffold(title = "Alphabet Lab", tab = null, onTab = {}, onBack = onBack) {
        Text(
            if (learner.transliterationEnabled) {
                "Transliteration support is on. Turn it off in Settings when print recognition is stable."
            } else {
                "Transliteration is off."
            },
            modifier = Modifier.padding(bottom = 8.dp),
        )
        Text("Confusable forms", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading(); testTag = "v2-section-confusable" })
        confusable.forEach { letter ->
            V2ConfusableRow(letter.uppercase, letter.latinLookalike.orEmpty())
        }
        Spacer(Modifier.height(12.dp))
        Text("Letter board", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { testTag = "v2-section-letter-board" })
        V2LetterBoard(pack.letters, selectedId) { selectedId = it.id }
        selected?.let { letter ->
            V2Status("${letter.uppercase} ${letter.lowercase} · ${letter.group}")
        }
        Spacer(Modifier.height(12.dp))
        Text("Print pairs", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { testTag = "v2-section-print-pairs" })
        V2PrintPairGrid(pack.letters)
        Spacer(Modifier.height(12.dp))
        V2SecondaryButton("Letter recognition checks", onRecognition, tag = "v2-alphabet-recognition")
        V2SecondaryButton("Alphabet check (binder Forms A and B)", onAlphabetCheck, tag = "v2-alphabet-check")
        V2Status("Letter recordings are unavailable.")
    }
}

@Composable
internal fun V2ReferenceScreen(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    onTab: (V2Tab) -> Unit,
    onOpen: (String) -> Unit,
    onOpenCurriculum: (CurriculumSearchResult) -> Unit = {},
) {
    var query by rememberSaveable(pack.packId, pack.packVersion) { mutableStateOf("") }
    val entries = searchReferences(visibleReferences(pack, learner), query)
    val curriculum = rememberGoverned(pack, learner, label = "curriculum-search", refreshKey = query) {
        Triple(query, learner, searchCurriculum(pack, learner, query))
    }?.takeIf { it.first == query && it.second == learner }?.third
    V2LazyScaffold(title = "Reference", tab = V2Tab.REFERENCE, onTab = onTab) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search lessons and reference") },
                modifier = Modifier.fillMaxWidth().semantics { testTag = "v2-reference-search" },
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Reference entries appear as you reach their units.",
                modifier = Modifier.semantics { testTag = "v2-reference-heading" },
            )
        }
        items(entries, key = { it.id }) { entry ->
            V2Card(entry.title, entry.summary, "Unit ${entry.introducedInUnit}", onClick = { onOpen(entry.id) })
        }
        items(curriculum.orEmpty(), key = { it.id }) { result ->
            V2Card(result.title, result.description, onClick = { onOpenCurriculum(result) },
                tag = "v2-curriculum-search-${result.id}")
        }
        if (query.isNotBlank() && curriculum == null) {
            item { V2Status("Searching lessons") }
        } else if (entries.isEmpty() && curriculum.isNullOrEmpty()) {
            item { V2Status("No lessons or reference entries match.") }
        }
    }
}

@Composable
internal fun V2ReferenceDetailScreen(
    pack: V2CurriculumPack,
    entryId: String,
    onBack: () -> Unit,
    onBookmark: (String, String) -> Unit,
) {
    val entry = pack.reference(entryId) ?: return
    V2Scaffold(title = entry.title, tab = null, onTab = {}, onBack = onBack) {
        V2LearnerText(entry.summary, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        V2LearnerText(entry.detail)
        // T16-n2 (D31b): one plain learner label per status; the raw enum value is never shown.
        V2Status(V2ReviewStatusLabels.label(entry.reviewStatus))
        V2SecondaryButton("Bookmark", { onBookmark(entry.id, "REFERENCE") })
    }
}

@Composable
internal fun V2ProgressScreen(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    onTab: (V2Tab) -> Unit,
    onSettings: () -> Unit,
    onBackup: () -> Unit,
    onMistakes: () -> Unit = {},
) {
    val unit = pack.unit(learner.currentUnitNumber)
    val objectiveLines = rememberGoverned(pack, learner, label = "progress") {
        val shown = unit?.objectives.orEmpty().map { it.copy(title = OBJECTIVE_LABELS[it.id] ?: it.title) }
        shown.map { objective ->
            "${objective.title}: ${objectiveState(objective, learner, pack).name.replace('_', ' ').lowercase()}"
        }
    }
    V2Scaffold(title = "Progress", tab = V2Tab.PROGRESS, onTab = onTab) {
        Text(
            "Your study record.",
            modifier = Modifier.semantics { testTag = "v2-progress-heading" },
        )
        V2PrimaryButton("My mistakes", onMistakes, tag = "v2-open-mistakes")
        V2Status("Current unit: ${unit?.title ?: "Unavailable"}")
        val currentCompletions = dev.russiancompanion.v2.curriculum.currentCompletedUnitNumbers(pack, learner)
        V2Status("Completed units: ${currentCompletions.sorted().joinToString().ifBlank { "none" }}")
        val historicalOnly = learner.completedUnitNumbers - currentCompletions
        if (historicalOnly.isNotEmpty()) {
            V2Status("Past completion records need current evidence: ${historicalOnly.sorted().joinToString()}")
        }
        V2Status("Book self-attestations: ${learner.bookAttestedUnits.sorted().joinToString().ifBlank { "none" }}")
        V2Status("In-app checks answered correctly: ${learner.correctItemIds.size}. This count includes earlier answers, not only the checks this unit requires.")
        if (objectiveLines == null) {
            V2Status("Preparing objective state")
        } else {
            objectiveLines.forEach { line -> V2Status(line) }
        }
        Text("A local backup is saved only after you start it and it finishes. The app does not claim these records are protected unless that backup succeeded.")
        V2SecondaryButton("Back up or restore", onBackup, tag = "v2-open-backup")
        V2SecondaryButton("Settings, appearance, and attributions", onSettings)
        V2GradebookSection(pack, learner)
    }
}

/** A2-35: per unit and objective, from recorded evidence only; labels follow MA2-083/084. */
@Composable
internal fun V2GradebookSection(pack: V2CurriculumPack, learner: V2LearnerView) {
    val book = rememberGoverned(pack, learner, label = "gradebook") { dev.russiancompanion.v2.curriculum.gradebook(pack, learner) }
    Spacer(Modifier.height(12.dp))
    Text("Gradebook", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading(); testTag = "v2-gradebook" })
    Text(dev.russiancompanion.v2.curriculum.GRADEBOOK_NOTE, modifier = Modifier.semantics { testTag = "v2-gradebook-note" })
    if (book == null) { V2Status("Preparing gradebook"); return }
    book.forEach { unit ->
        Column(Modifier.padding(vertical = 6.dp).semantics(mergeDescendants = true) { testTag = "v2-gradebook-unit-${unit.unitNumber}" }) {
            V2LearnerText("Unit ${unit.unitNumber} · ${unit.title}", style = MaterialTheme.typography.titleSmall)
            Text("Check attempts: ${unit.attempts.label()}")
            Text("Unit test: " + (unit.unitTests.lastOrNull()?.let { last ->
                "${unitTestResult(last)} ${unit.unitTests.size} ${if (unit.unitTests.size == 1) "attempt" else "attempts"}."
            } ?: "none recorded"))
            Text("Review accuracy: ${unit.review.label()}")
            Text("Items in review queue: ${unit.queueItems}")
        }
        unit.objectives.forEach { o ->
            V2LearnerText("${o.title}: ${o.stateLabel}. Attempts ${o.attempts.label()}. Review ${o.review.label()}. Queue ${o.queueItems}.",
                modifier = Modifier.padding(start = 12.dp).semantics { testTag = "v2-gradebook-objective-${o.objectiveId}" })
        }
    }
}

@Composable
internal fun V2SettingsScreen(
    appearance: AppearancePreference,
    appearanceSaveFailed: Boolean,
    transliterationEnabled: Boolean,
    onBack: () -> Unit,
    onAppearance: (AppearancePreference) -> Unit,
    onTransliteration: (Boolean) -> Unit,
    onAttributions: () -> Unit,
    pack: V2CurriculumPack? = null,
    currentUnit: Int = 1,
    onSetCurrentUnit: (Int) -> Unit = {},
) {
    V2Scaffold(title = "Settings", tab = null, onTab = {}, onBack = onBack) {
        Text("Appearance", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { testTag = "v2-settings-heading" })
        FilterChip(
            selected = appearance == AppearancePreference.DARK,
            onClick = { onAppearance(AppearancePreference.DARK) },
            label = { Text("Dark") },
            modifier = Modifier.heightIn(min = 48.dp),
        )
        FilterChip(
            selected = appearance == AppearancePreference.FOLLOW_SYSTEM,
            onClick = { onAppearance(AppearancePreference.FOLLOW_SYSTEM) },
            label = { Text("Follow system") },
            modifier = Modifier.heightIn(min = 48.dp),
        )
        if (appearanceSaveFailed) V2Status("Appearance was not saved.")
        Text("Transliteration", style = MaterialTheme.typography.titleMedium)
        CompanionToggle("Show transliteration support notes", transliterationEnabled, onTransliteration)
        if (pack != null) V2CurrentUnitPicker(pack, currentUnit, onSetCurrentUnit)
        Text("Limits", style = MaterialTheme.typography.titleMedium)
        V2Status("Unrelated catalog audio is not assigned to Units 1–2.")
        V2Status("The app does not score handwriting or pronunciation.")
        V2Status("Handwriting study uses your book until verified images exist.")
        V2Status("Unit 2 reviews Unit 1 letters and does not teach Lesson 3 grammar.")
        Text("Secondary tools", style = MaterialTheme.typography.titleMedium)
        V2SecondaryButton("Attributions and licenses", onAttributions)
        V2Status("Version ${dev.russiancompanion.BuildConfig.VERSION_NAME}")
        Text("Build ${dev.russiancompanion.BuildConfig.GIT_COMMIT.take(8)} · ${dev.russiancompanion.BuildConfig.VERSION_CODE}",
            modifier = Modifier.semantics { testTag = "v2-settings-build" })
    }
}

@Composable
internal fun V2AttributionsScreen(pack: V2CurriculumPack, onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var catalog by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<dev.russiancompanion.v2.notices.OfflineNoticeCatalog?>(null) }
    androidx.compose.runtime.LaunchedEffect(pack.packId, pack.packVersion) {
        catalog = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            dev.russiancompanion.v2.notices.loadOfflineNotices(context, pack)
        }
    }
    val notices = catalog
    V2LazyScaffold(title = "Attributions", tab = null, onTab = {}, onBack = onBack) {
        item {
            Text(
                "Licenses and attributions packaged with this app. These notices stay on the device.",
                modifier = Modifier.semantics { testTag = "v2-attributions-heading" },
            )
        }
        if (notices == null) {
            item { V2Status("Preparing notices") }
        } else {
            item { Text(notices.penguinStatement) }
            items(notices.sources, key = { "source:${it.id}" }) { source ->
                V2LearnerText(source.creatorOrProject, style = MaterialTheme.typography.titleMedium)
                Text("License: ${source.license}")
                V2LearnerText(source.attribution)
                Text("Modification: ${source.modification}")
                Text("Share-alike: ${source.shareAlike}")
                source.licenseUrls.forEach { url -> Text(url) }
                V2Status(source.availability)
                Spacer(Modifier.height(12.dp))
            }
            items(notices.licenses, key = { "license:${it.name}" }) { license ->
                Text(license.title, style = MaterialTheme.typography.titleMedium)
                V2Status(license.availability)
                Text(license.body)
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

/** Text semantics expose the same complete governed cue in lesson and optional practice. */
@Composable
internal fun V2QuestionCue(item: dev.russiancompanion.v2.curriculum.V2CheckItem, tag: String) {
    if (item.promptLetterRole != "CUE") return
    item.promptLetter?.takeIf { it.isNotBlank() }?.let { cue ->
        V2LearnerText(
            cue,
            style = if (cue.length <= 3) MaterialTheme.typography.displayLarge else MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { testTag = tag },
        )
    }
}


/** Today's date for target-date display; tests may pin it. */
internal object V2TodayClock {
    @Volatile var epochDayForTests: Long? = null
    fun epochDay(): Long = epochDayForTests ?: java.time.LocalDate.now().toEpochDay()
}

/** A2-31: an optional learner-set date with days remaining. Missing it changes nothing. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun V2UnitTargetControl(unitNumber: Int, targetEpochDay: Long?, onSetUnitTarget: (Int, Long?) -> Unit) {
    val today = V2TodayClock.epochDay()
    var picking by rememberSaveable(unitNumber) { mutableStateOf(false) }
    Text(unitTargetLabel(targetEpochDay, today), modifier = Modifier.semantics { testTag = "v2-today-target" })
    V2SecondaryButton(if (targetEpochDay == null) "Set a target date" else "Change target date", { picking = true },
        tag = "v2-target-set")
    if (targetEpochDay != null) {
        V2SecondaryButton("Clear target date", { onSetUnitTarget(unitNumber, null) }, tag = "v2-target-clear")
    }
    if (picking) {
        val initial = (targetEpochDay ?: (today + 14)) * 86_400_000L
        val state = androidx.compose.material3.rememberDatePickerState(initialSelectedDateMillis = initial)
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { picking = false },
            confirmButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { onSetUnitTarget(unitNumber, Math.floorDiv(it, 86_400_000L)) }
                        picking = false
                    },
                    modifier = Modifier.semantics { testTag = "v2-target-save" },
                ) { Text("Save") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { picking = false }) { Text("Cancel") }
            },
        ) { androidx.compose.material3.DatePicker(state = state) }
    }
}

/**
 * T16c-n2 (owner decisions D37a/D37b): the step status line names the kind of step in plain words, never the raw kind value
 * (was "Step 2 of 5 · TEACH"). An unknown kind shows the position only.
 */
private val STEP_KIND_LABELS = mapOf(
    "ORIENT" to "Orientation", "TEACH" to "Teaching", "GUIDED" to "Guided practice", "CHECK" to "Check",
    "REMEDIATE" to "Another look", "BOOK" to "Book work", "ANKI" to "AnkiDroid practice", "BINDER" to "Binder",
    "TUTOR" to "Tutor task", "SPEAK" to "Speaking",
)

internal fun stepStatus(index: Int, count: Int, kind: String): String =
    "Step ${index + 1} of $count" + (STEP_KIND_LABELS[kind]?.let { " · $it" } ?: "")


/** Choose which unit Today opens. */
@Composable
private fun V2CurrentUnitPicker(pack: V2CurriculumPack, currentUnit: Int, onSetCurrentUnit: (Int) -> Unit) {
    val numbers = pack.units.map { it.number }.sorted()
    if (numbers.isEmpty()) return
    var pick by rememberSaveable(currentUnit) { mutableIntStateOf(currentUnit.coerceIn(numbers.first(), numbers.last())) }
    val unit = pack.unit(pick)
    Text("Current unit", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { testTag = "v2-current-unit-heading" })
    Text("Now: Unit $currentUnit. Pick the unit that matches the Penguin lesson you are on.")
    // Both buttons use the full width. Stack them so Later has room even at large font sizes.
    V2SecondaryButton("Earlier", { pick = (pick - 1).coerceAtLeast(numbers.first()) }, enabled = pick > numbers.first(),
        tag = "v2-current-unit-earlier")
    V2SecondaryButton("Later", { pick = (pick + 1).coerceAtMost(numbers.last()) }, enabled = pick < numbers.last(),
        tag = "v2-current-unit-later")
    Text("Unit $pick: ${unit?.topicLabel().orEmpty()} · Penguin Lesson ${unit?.penguinLesson ?: "?"}",
        modifier = Modifier.semantics { testTag = "v2-current-unit-pick" })
    if (pick != currentUnit) {
        V2Status("Your current unit is where Today picks up. You can study any unit.")
        V2PrimaryButton("Make Unit $pick my current unit", { onSetCurrentUnit(pick) }, tag = "v2-current-unit-set")
    }
}

/** Audit L5: learner-facing names for objectives whose pack title describes an internal control (pack unchanged). */
private val OBJECTIVE_LABELS = mapOf("obj-u29-reading" to "Read the formal passage")

internal val V2Objective.shownTitle: String get() = OBJECTIVE_LABELS[id] ?: title
