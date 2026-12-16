package dev.russiancompanion.v2.ui

import android.content.Context
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp

/**
 * Personal edition, Phase 5 (owner decision 12/11/2026): one Study button. Today lists what to do next in a fixed teaching
 * order, and the button opens the first item: read the lesson, clear due review, do the words, do the unit's next session,
 * then go back over missed topics.
 */
internal enum class StudyStepKind { LESSON, REVIEW, WORDS, UNIT_WORK, MISTAKES, LISTENING, READING, SPEAKING }

internal data class StudyStep(val kind: StudyStepKind, val title: String, val detail: String, val unit: Int? = null)

internal data class StudyInputs(
    val unitNumber: Int,
    val lessonRead: Boolean,
    val hasLesson: Boolean,
    val dueReviews: Int,
    val wordsDue: Int,
    val wordsNew: Int,
    val unitWorkTitle: String?,
    val unitWorkReason: String,
    val openMistakeTopics: Int,
    /** Weak-spot practice from [skillSteps]: the focus skill (if any) comes right after due review, the rest after unit work. */
    val skills: List<SkillStep> = emptyList(),
    val skillFocus: Boolean = false,
)

internal fun studyPlan(inputs: StudyInputs): List<StudyStep> = buildList {
    if (inputs.hasLesson && !inputs.lessonRead) {
        add(StudyStep(StudyStepKind.LESSON, "Read the Unit ${inputs.unitNumber} lesson",
            "Start here: the explanation and examples for this unit, about 15 minutes."))
    }
    if (inputs.dueReviews > 0) {
        add(StudyStep(StudyStepKind.REVIEW, "Due review: ${inputs.dueReviews} questions",
            "Questions from earlier units that are due again today."))
    }
    val skills = inputs.skills.map { StudyStep(it.kind, it.title, it.detail, it.unit) }
    if (inputs.skillFocus) skills.firstOrNull()?.let(::add)
    if ((inputs.wordsDue > 0 || inputs.wordsNew > 0) && skills.none { it.kind == StudyStepKind.WORDS }) {
        val parts = listOfNotNull(
            inputs.wordsDue.takeIf { it > 0 }?.let { "$it due" },
            inputs.wordsNew.takeIf { it > 0 }?.let { "up to ${minOf(it, WORD_DAILY_NEW_CHOICES.last())} new" },
        )
        add(StudyStep(StudyStepKind.WORDS, "Words: ${parts.joinToString(", ")}",
            "Words for Units 1 to ${inputs.unitNumber}, with recordings where available."))
    }
    inputs.unitWorkTitle?.let { add(StudyStep(StudyStepKind.UNIT_WORK, it, inputs.unitWorkReason)) }
    addAll(if (inputs.skillFocus) skills.drop(1) else skills)
    if (inputs.openMistakeTopics > 0) {
        add(StudyStep(StudyStepKind.MISTAKES, "Go over ${inputs.openMistakeTopics} missed topics",
            "Topics you have missed and not yet answered right since."))
    }
    if (inputs.hasLesson && inputs.lessonRead) {
        add(StudyStep(StudyStepKind.LESSON, "Reread the Unit ${inputs.unitNumber} lesson", "Any time you want the rules again."))
    }
}

/** Use the scheduler's focus position, including a language focus that routes to Words. */
internal fun StudyInputs.laterSkillSteps(plan: List<StudyStep>): List<StudyStep> {
    val laterKinds = skills.drop(if (skillFocus) 1 else 0).map { it.kind }
    return plan.filter { it.kind in laterKinds }
}

/** Which unit lessons have been opened. Kept in app preferences, outside the course record. */
internal class LessonReadStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    fun read(): Set<Int> = prefs.getStringSet(KEY, emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
    fun markRead(unitNumber: Int) {
        prefs.edit().putStringSet(KEY, (read() + unitNumber).map { it.toString() }.toSet()).apply()
    }
    /** The lesson page last open for a unit (one section per page). */
    fun page(unitNumber: Int): Int = prefs.getInt(PAGE_KEY_PREFIX + unitNumber, 0)
    fun setPage(unitNumber: Int, page: Int) {
        prefs.edit().putInt(PAGE_KEY_PREFIX + unitNumber, page).apply()
    }
    /** FAST companion lessons: last page open and which have been read through. */
    fun fastPage(fastNumber: Int): Int = prefs.getInt(FAST_PAGE_KEY_PREFIX + fastNumber, 0)
    fun setFastPage(fastNumber: Int, page: Int) {
        prefs.edit().putInt(FAST_PAGE_KEY_PREFIX + fastNumber, page).apply()
    }
    /** Audit H4: a bookmark per FAST lesson and calling unit; null until that unit has opened it. */
    fun fastPageFor(fastNumber: Int, unit: Int): Int? =
        prefs.getInt(FAST_PAGE_KEY_PREFIX + fastNumber + ".u" + unit, -1).takeIf { it >= 0 }
    fun setFastPageFor(fastNumber: Int, unit: Int, page: Int) {
        prefs.edit().putInt(FAST_PAGE_KEY_PREFIX + fastNumber + ".u" + unit, page).apply()
    }
    fun fastRead(): Set<Int> = prefs.getStringSet(FAST_READ_KEY, emptySet()).orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
    fun markFastRead(fastNumber: Int) {
        prefs.edit().putStringSet(FAST_READ_KEY, (fastRead() + fastNumber).map { it.toString() }.toSet()).apply()
    }
    private companion object {
        const val FAST_PAGE_KEY_PREFIX = "fast_page_"
        const val FAST_READ_KEY = "fast_read"
        const val PREFS_NAME = "study_plan"
        const val KEY = "lessons_read"
        const val PAGE_KEY_PREFIX = "lesson_page_"
    }
}

@Composable
internal fun V2StudyPlanList(steps: List<StudyStep>, onStep: (StudyStep) -> Unit) {
    Text("Your study plan", style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.semantics { heading(); testTag = "v2-study-plan" })
    if (steps.isEmpty()) {
        V2Status("Everything for today is done. Pick a unit or practise words if you want more.")
        return
    }
    // Codex audit M5: one next action with its reason; the rest of the plan follows it, without repeating it.
    V2PrimaryButton("Study now: ${steps.first().title}", { onStep(steps.first()) }, tag = "v2-study-now")
    V2Status(steps.first().detail)
    if (steps.size > 1) Text("Then", style = MaterialTheme.typography.titleSmall)
    steps.forEachIndexed { index, step ->
        if (index > 0) V2Card("${index + 1}. ${step.title}", step.detail, null, { onStep(step) }, tag = "v2-study-step-$index")
    }
}

/** Listening, reading and speaking steps that are not today's focus, shown below today's session. */
@Composable
internal fun V2SkillStepList(steps: List<StudyStep>, onStep: (StudyStep) -> Unit) {
    if (steps.isEmpty()) return
    Text("Skill practice", style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.semantics { heading(); testTag = "v2-skill-practice" })
    steps.forEachIndexed { index, step ->
        V2Card(step.title, step.detail, null, { onStep(step) }, tag = "v2-skill-step-$index")
    }
    Spacer(Modifier.height(12.dp))
}
