package dev.russiancompanion.v2.ui

import android.content.Context
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Gap analysis 12/13/2026, step 5: the plan tied to the test dates. Plan B scope is Penguin Lessons 1-20 before the rating
 * test (best case the week of 08/15/2027, main date 09/15/2027). The learner logs minutes in one tap (app, book, tutor, Anki,
 * reader), marks each Penguin lesson finished, and enters interim results by skill on the test's own scale. The forecast
 * uses the last five dated lessons, or the stated pace (about 1.2 weeks a lesson) until two are logged. Stored in app
 * preferences, apart from course progress.
 */
internal val BEST_CASE_TEST_DAY: LocalDate = LocalDate.of(2027, 8, 15)
internal val MAIN_TEST_DAY: LocalDate = LocalDate.of(2027, 9, 15)
/** Study Guide rev 17: the Block 4 test must be passed by Saturday 08/07/2027 (end of week 36) for the main date. */
internal val BINDER_BLOCK4_DAY: LocalDate = LocalDate.of(2027, 8, 7)
internal const val PLAN_LAST_LESSON = 20
/** Study Guide rev 17, Phase 5: six weeks of test prep after the Block 4 test. */
internal const val PLAN_BUFFER_WEEKS = 6L
internal const val STATED_DAYS_PER_LESSON = 8.4
internal const val FOCUS_DAYS = 14L

internal enum class StudyKind(val label: String) { APP("App"), BOOK("Penguin book"), TUTOR("Tutor"), ANKI("Anki"), READER("Reader") }

internal enum class TestSkill(val label: String) {
    LISTENING("Listening"), READING("Reading"), SPEAKING("Speaking"), WRITING("Writing"), LANGUAGE("Grammar and words")
}

internal data class InterimResult(val day: Long, val skill: TestSkill, val score: String)

private val planDate: DateTimeFormatter = DateTimeFormatter.ofPattern("MM/dd/uuuu", java.util.Locale.ROOT)
    .withResolverStyle(java.time.format.ResolverStyle.STRICT)

internal fun planDay(day: Long): String = LocalDate.ofEpochDay(day).format(planDate)

internal fun parsePlanDay(text: String): Long? = try {
    LocalDate.parse(text.trim(), planDate).toEpochDay()
} catch (_: java.time.format.DateTimeParseException) {
    null
}

/** Days per lesson from the last five dated lessons, or the stated pace with fewer than two dated lessons. */
internal fun daysPerLesson(finished: Map<Int, Long>): Double {
    val recent = finished.toSortedMap().entries.toList().takeLast(5)
    if (recent.size < 2) return STATED_DAYS_PER_LESSON
    val lessons = recent.last().key - recent.first().key
    val days = recent.last().value - recent.first().value
    return if (lessons <= 0 || days <= 0 || recent.zipWithNext().any { (a, b) -> b.value < a.value }) STATED_DAYS_PER_LESSON else days.toDouble() / lessons
}

/** The day Lesson 20 is likely finished: from the last finished lesson (or today) at the current pace. */
internal fun projectedFinishDay(finished: Map<Int, Long>, today: Long): Long {
    finished[PLAN_LAST_LESSON]?.let { return it }
    val last = finished.filterKeys { it in 1 until PLAN_LAST_LESSON }.maxByOrNull { it.key }
    val lastLesson = last?.key ?: 0
    val from = maxOf(today, last?.value ?: today)
    return from + Math.round((PLAN_LAST_LESSON - lastLesson) * daysPerLesson(finished))
}

/**
 * Latest Lesson 20 (Block 4) finish for a test date. Codex audit H1: for 09/15/2027 that is the binder's own 08/07/2027;
 * for the conditional best case it is [PLAN_BUFFER_WEEKS] weeks of prep before the date.
 */
internal fun latestSafeFinish(testDay: LocalDate): Long =
    if (testDay == MAIN_TEST_DAY) BINDER_BLOCK4_DAY.toEpochDay() else testDay.minusWeeks(PLAN_BUFFER_WEEKS).toEpochDay()

/** Study Guide rev 17: week 1 began 11/29/2026; Phases 1-4 end at sittings 80, 180, 291 and 400 after weeks 7, 17, 26, 36. */
internal val BINDER_WEEK1_DAY: LocalDate = LocalDate.of(2026, 11, 29)
internal const val BINDER_PACE_SITTING = 180
private val BINDER_PHASE_ENDS = listOf(0.0 to 0, 7.0 to 80, 17.0 to 180, 26.0 to 291, 36.0 to 400)

/** The sitting the binder schedule expects to be finished by [day], interpolated within each phase. */
internal fun expectedBinderSitting(day: Long): Int {
    val weeks = (day - BINDER_WEEK1_DAY.toEpochDay() + 1) / 7.0
    if (weeks <= 0) return 0
    val (endWeek, endSitting) = BINDER_PHASE_ENDS.last()
    if (weeks >= endWeek) return endSitting
    val i = BINDER_PHASE_ENDS.indexOfFirst { it.first >= weeks }
    val (w0, s0) = BINDER_PHASE_ENDS[i - 1]
    val (w1, s1) = BINDER_PHASE_ENDS[i]
    return (s0 + (s1 - s0) * (weeks - w0) / (w1 - w0)).toInt()
}

/** One line comparing the last finished binder sitting with the schedule; the paper sheet is the source. */
internal fun binderSittingLine(sitting: Int, onDay: Long): String {
    val expected = expectedBinderSitting(onDay)
    val gap = sitting - expected
    val where = when {
        gap >= 0 -> "at or ahead of the binder schedule (about sitting $expected)"
        else -> "${-gap} sittings behind the binder schedule (about sitting $expected)"
    }
    return "Last finished binder sitting: $sitting on ${planDay(onDay)}, $where."
}

internal fun weeksBetween(from: Long, to: Long): Long = (to - from) / 7

internal class TestPlanStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    var interimDay: Long?
        get() = prefs.getLong(KEY_INTERIM, -1L).takeIf { it >= 0 }
        set(value) { prefs.edit().apply { if (value == null) remove(KEY_INTERIM) else putLong(KEY_INTERIM, value) }.apply() }
    fun finishedLessons(): Map<Int, Long> = prefs.all.mapNotNull { (key, value) ->
        if (!key.startsWith(LESSON_PREFIX)) null else key.removePrefix(LESSON_PREFIX).toIntOrNull()?.let { n -> (value as? Long)?.let { n to it } }
    }.toMap()
    fun finishLesson(lesson: Int, day: Long) { prefs.edit().putLong(LESSON_PREFIX + lesson, day).apply() }
    fun undoLesson(lesson: Int) { prefs.edit().remove(LESSON_PREFIX + lesson).apply() }
    fun addMinutes(day: Long, kind: StudyKind, minutes: Int) {
        val key = MINUTES_PREFIX + day + '.' + kind.ordinal
        prefs.edit().putInt(key, prefs.getInt(key, 0) + minutes).putString(KEY_LAST_MINUTES, "$key,$minutes").apply()
    }
    /** Minutes by kind over the seven days ending [today]. */
    fun weekMinutes(today: Long): Map<StudyKind, Int> {
        val out = mutableMapOf<StudyKind, Int>()
        prefs.all.forEach { (key, value) ->
            if (!key.startsWith(MINUTES_PREFIX)) return@forEach
            val parts = key.removePrefix(MINUTES_PREFIX).split('.')
            val day = parts.getOrNull(0)?.toLongOrNull() ?: return@forEach
            val kind = parts.getOrNull(1)?.toIntOrNull()?.let { StudyKind.entries.getOrNull(it) } ?: return@forEach
            if (day in (today - 6)..today) out[kind] = (out[kind] ?: 0) + ((value as? Int) ?: 0)
        }
        return out
    }
    fun results(): List<InterimResult> = prefs.all.toSortedMap(reverseOrder()).mapNotNull { (key, value) ->
        if (!key.startsWith(RESULT_PREFIX)) return@mapNotNull null
        val parts = (value as? String)?.split('\n') ?: return@mapNotNull null
        val day = parts.getOrNull(0)?.toLongOrNull() ?: return@mapNotNull null
        val skill = parts.getOrNull(1)?.toIntOrNull()?.let { TestSkill.entries.getOrNull(it) } ?: return@mapNotNull null
        InterimResult(day, skill, parts.getOrNull(2).orEmpty())
    }.sortedByDescending { it.day }
    fun addResult(result: InterimResult) {
        val last = prefs.all.keys.mapNotNull { it.removePrefix(RESULT_PREFIX).toLongOrNull() }.maxOrNull() ?: 0L
        val key = RESULT_PREFIX + maxOf(last + 1, System.currentTimeMillis())
        prefs.edit().putString(key, buildString {
            append(result.day); append('\n'); append(result.skill.ordinal); append('\n'); append(result.score)
        }).apply()
    }
    /** The last finished binder sitting from the paper sheet, the day it was entered, and the day 180 was first reached. */
    var binderSitting: Pair<Int, Long>?
        get() = prefs.getInt(KEY_SITTING, -1).takeIf { it > 0 }?.let { it to prefs.getLong(KEY_SITTING_DAY, 0L) }
        set(value) {
            prefs.edit().apply {
                if (value == null) remove(KEY_SITTING).remove(KEY_SITTING_DAY)
                else {
                    putInt(KEY_SITTING, value.first).putLong(KEY_SITTING_DAY, value.second)
                    if (value.first >= BINDER_PACE_SITTING && !prefs.contains(KEY_PACE_DAY)) putLong(KEY_PACE_DAY, value.second)
                    if (value.first < BINDER_PACE_SITTING) remove(KEY_PACE_DAY)
                }
            }.apply()
        }
    val paceCheckpointDay: Long? get() = prefs.getLong(KEY_PACE_DAY, -1L).takeIf { it >= 0 }
    /** Codex audit H1: the last minutes entry, so a mistaken tap can be undone. */
    fun undoLastMinutes(): Boolean {
        val last = prefs.getString(KEY_LAST_MINUTES, null)?.split(',') ?: return false
        val key = last.getOrNull(0) ?: return false
        val minutes = last.getOrNull(1)?.toIntOrNull() ?: return false
        val left = prefs.getInt(key, 0) - minutes
        prefs.edit().apply { if (left > 0) putInt(key, left) else remove(key) }.remove(KEY_LAST_MINUTES).apply()
        return true
    }
    val canUndoMinutes: Boolean get() = prefs.contains(KEY_LAST_MINUTES)
    var focus: Pair<TestSkill, Long>?
        get() {
            val skill = prefs.getInt(KEY_FOCUS_SKILL, -1).let { TestSkill.entries.getOrNull(it) } ?: return null
            return skill to prefs.getLong(KEY_FOCUS_DAY, 0L)
        }
        set(value) {
            prefs.edit().apply {
                if (value == null) remove(KEY_FOCUS_SKILL).remove(KEY_FOCUS_DAY)
                else putInt(KEY_FOCUS_SKILL, value.first.ordinal).putLong(KEY_FOCUS_DAY, value.second)
            }.apply()
        }
    private companion object {
        const val PREFS_NAME = "test_plan"
        const val KEY_INTERIM = "interim"
        const val KEY_FOCUS_SKILL = "focus"
        const val KEY_FOCUS_DAY = "focus.day"
        const val KEY_SITTING = "binder.sitting"
        const val KEY_SITTING_DAY = "binder.sitting.day"
        const val KEY_PACE_DAY = "binder.pace.day"
        const val KEY_LAST_MINUTES = "minutes.last"
        const val LESSON_PREFIX = "lesson."
        const val MINUTES_PREFIX = "minutes."
        const val RESULT_PREFIX = "result."
    }
}

/** One line for Today: weeks to the best-case date, this week's minutes, and any two-week focus. */
internal fun testPlanSummary(store: TestPlanStore, today: Long): String {
    val week = store.weekMinutes(today).values.sum()
    val focus = store.focus?.takeIf { today - it.second in 0 until FOCUS_DAYS }
    // Codex audit H1: count down to the main date; the binder's Block 4 deadline is the date that matters before it.
    val block4 = BINDER_BLOCK4_DAY.toEpochDay()
    val lead = if (today <= block4) "${weeksBetween(today, block4)} weeks to Block 4 (${planDay(block4)}). "
        else "${weeksBetween(today, MAIN_TEST_DAY.toEpochDay()).coerceAtLeast(0)} weeks to ${planDay(MAIN_TEST_DAY.toEpochDay())}. "
    return lead +
        "This week: ${week / 60} h ${week % 60} min." +
        (focus?.let { " Focus: ${it.first.label} through ${planDay(it.second + FOCUS_DAYS - 1)}." } ?: "")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun V2TestPlanScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val store = remember { TestPlanStore(context) }
    val today = rememberStudyDay()
    var version by remember { mutableIntStateOf(0) }
    fun changed() { version += 1 }
    val finished = remember(version) { store.finishedLessons() }
    val week = remember(version, today) { store.weekMinutes(today) }
    val results = remember(version) { store.results() }
    var kind by rememberSaveable { mutableStateOf(StudyKind.APP) }
    var interimText by rememberSaveable { mutableStateOf(store.interimDay?.let(::planDay).orEmpty()) }
    var skill by rememberSaveable { mutableStateOf(TestSkill.LISTENING) }
    var score by rememberSaveable { mutableStateOf("") }
    var customMinutes by rememberSaveable { mutableStateOf("") }
    var sittingText by rememberSaveable { mutableStateOf("") }
    var section by rememberSaveable { mutableStateOf(PlanSection.LOG) }
    V2Scaffold(title = "Test plan", tab = null, onTab = {}, onBack = onBack) {
        // Screens sheet: one next deadline leads; log, pace and checkpoint are separate views.
        Text(nextPlanDeadline(store, finished, today), style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { testTag = "v2-plan-next-deadline" })
        FlowRow(Modifier.fillMaxWidth()) {
            PlanSection.entries.forEach { sec ->
                TextButton(onClick = { section = sec }, modifier = Modifier.semantics { testTag = "v2-plan-section-${sec.name.lowercase()}" }) {
                    Text(if (sec == section) sec.label + " ✓" else sec.label)
                }
            }
        }
        if (section == PlanSection.PACE) {
        Text(
            "Plan B: Penguin Lessons 1 to $PLAN_LAST_LESSON before the rating test. Best case the week of " +
                "${planDay(BEST_CASE_TEST_DAY.toEpochDay())}; main date ${planDay(MAIN_TEST_DAY.toEpochDay())}.",
            modifier = Modifier.semantics { testTag = "v2-plan-heading" },
        )
        Text(
            "Your binder's dates: Block 4 passed by ${planDay(BINDER_BLOCK4_DAY.toEpochDay())} keeps " +
                "${planDay(MAIN_TEST_DAY.toEpochDay())}. Take the OPIc, the A1 checkpoint, within two weeks of binder sitting 180, " +
                "and enter its rating here. ${planDay(BEST_CASE_TEST_DAY.toEpochDay())} is a best case only if you are ahead.",
            modifier = Modifier.semantics { testTag = "v2-plan-binder-dates" },
        )
        }
        if (section == PlanSection.LOG) {

        Text("Binder sittings", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
        val sitting = remember(version) { store.binderSitting }
        V2Status(sitting?.let { binderSittingLine(it.first, it.second) }
            ?: "Enter the number of the last sitting you finished on your paper sheets. This is the app's only pace check.",
            )
        store.paceCheckpointDay?.let { day ->
            V2Status("You reached sitting $BINDER_PACE_SITTING on ${planDay(day)}: take the OPIc by ${planDay(day + 14)}.")
        }
        OutlinedTextField(
            value = sittingText,
            onValueChange = { sittingText = it.filter(Char::isDigit).take(3) },
            label = { Text("Last finished sitting") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().semantics { testTag = "v2-plan-sitting" },
        )
        V2SecondaryButton("Save the sitting", {
            sittingText.toIntOrNull()?.takeIf { it in 1..722 }?.let { store.binderSitting = it to today }
            sittingText = ""
            changed()
        }, enabled = sittingText.toIntOrNull()?.let { it in 1..722 } == true, tag = "v2-plan-sitting-save")

        Text("Minutes this week", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
        val total = week.values.sum()
        V2Status("${total / 60} h ${total % 60} min in the last 7 days. Your target is 10 to 15 hours.")
        V2Status(binderRateLine(binderWeekMinutes(week)) + " Tutor and Anki time don't count toward it.")
        StudyKind.entries.filter { (week[it] ?: 0) > 0 }.forEach { k -> Text("${k.label}: ${week[k]} min") }
        FlowRow(Modifier.fillMaxWidth()) {
            StudyKind.entries.forEach { k ->
                TextButton(onClick = { kind = k }) { Text(if (k == kind) k.label + " ✓" else k.label) }
            }
        }
        FlowRow(Modifier.fillMaxWidth()) {
            listOf(15, 30, 60).forEach { m ->
                TextButton(onClick = {
                    store.addMinutes(today, kind, m)
                    changed()
                }, modifier = Modifier.semantics { testTag = "v2-plan-add-$m" }) { Text("+$m min") }
            }
        }
        OutlinedTextField(
            value = customMinutes,
            onValueChange = { customMinutes = it.filter(Char::isDigit).take(3) },
            label = { Text("Other amount (minutes)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().semantics { testTag = "v2-plan-custom-minutes" },
        )
        V2SecondaryButton("Add these minutes", {
            customMinutes.toIntOrNull()?.takeIf { it in 1..600 }?.let { store.addMinutes(today, kind, it) }
            customMinutes = ""
            changed()
        }, enabled = customMinutes.toIntOrNull()?.let { it in 1..600 } == true, tag = "v2-plan-custom-add")
        if (remember(version) { store.canUndoMinutes }) V2SecondaryButton("Undo the last minutes", {
            store.undoLastMinutes()
            changed()
        }, tag = "v2-plan-undo-minutes")

        Text("Penguin lessons finished", style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 12.dp).semantics { heading() })
        val last = finished.keys.maxOrNull() ?: 0
        V2Status(if (last == 0) "No lesson marked finished yet." else "Last lesson finished: $last, on ${planDay(finished.getValue(last))}.")
        if (last < 30) {
            V2PrimaryButton("I finished Lesson ${last + 1} today", {
                store.finishLesson(last + 1, today)
                changed()
            }, tag = "v2-plan-finish-lesson")
        }
        if (last > 0) TextButton(onClick = {
            store.undoLesson(last)
            changed()
        }) { Text("Undo Lesson $last") }
        }
        if (section == PlanSection.PACE) {
        val last = finished.keys.maxOrNull() ?: 0
        Text("Forecast", style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 12.dp).semantics { heading() })
        V2Status(if (last == 0) "No lesson marked finished yet." else "Last lesson finished: $last, on ${planDay(finished.getValue(last))}.")
        val projected = projectedFinishDay(finished, today)
        val pace = daysPerLesson(finished)
        Text(
            "At ${"%.1f".format(pace / 7)} weeks a lesson" + (if (finished.size < 2) " (your stated pace)" else "") +
                ", Lesson $PLAN_LAST_LESSON is done about ${planDay(projected)}.",
            modifier = Modifier.semantics { testTag = "v2-plan-forecast" },
        )
        val augustSafe = latestSafeFinish(BEST_CASE_TEST_DAY)
        val septemberSafe = latestSafeFinish(MAIN_TEST_DAY)
        Text(
            when {
                projected <= augustSafe -> "At this pace Lesson $PLAN_LAST_LESSON is done before ${planDay(augustSafe)}, which leaves " +
                    "$PLAN_BUFFER_WEEKS weeks of prep for the ${planDay(BEST_CASE_TEST_DAY.toEpochDay())} best case. Your paper " +
                    "Block 4 result decides."
                projected <= septemberSafe -> "At this pace Lesson $PLAN_LAST_LESSON is done by the binder's " +
                    "${planDay(BINDER_BLOCK4_DAY.toEpochDay())}, which keeps ${planDay(MAIN_TEST_DAY.toEpochDay())}. Your paper " +
                    "Block 4 result decides."
                else -> "At this pace Lesson $PLAN_LAST_LESSON is done after ${planDay(BINDER_BLOCK4_DAY.toEpochDay())}. Cut double " +
                    "reviews and extra rereading first; keep listening, speaking and words."
            },
        )

        }
        if (section == PlanSection.CHECKPOINT) {
        Text("Interim test", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
        OutlinedTextField(
            value = interimText,
            onValueChange = { interimText = it },
            label = { Text("Interim test date (MM/DD/YYYY)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().semantics { testTag = "v2-plan-interim" },
        )
        val parsed = parsePlanDay(interimText)
        V2SecondaryButton("Save the date", {
            store.interimDay = parsed
            changed()
        }, enabled = parsed != null, tag = "v2-plan-save-interim")
        store.interimDay?.let { day ->
            V2Status(if (day >= today) "${day - today} days to the interim test." else "Interim test was on ${planDay(day)}.")
        }
        Text("Enter each result on the test's own scale. A skill with no result stays untested.")
        FlowRow(Modifier.fillMaxWidth()) {
            TestSkill.entries.take(3).forEach { s -> TextButton(onClick = { skill = s }) { Text(if (s == skill) s.label + " ✓" else s.label) } }
        }
        FlowRow(Modifier.fillMaxWidth()) {
            TestSkill.entries.drop(3).forEach { s -> TextButton(onClick = { skill = s }) { Text(if (s == skill) s.label + " ✓" else s.label) } }
        }
        OutlinedTextField(
            value = score,
            onValueChange = { score = it },
            label = { Text("Score or level for ${skill.label}") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().semantics { testTag = "v2-plan-score" },
        )
        V2SecondaryButton("Save result", {
            store.addResult(InterimResult(today, skill, score.trim()))
            score = ""
            changed()
        }, enabled = score.isNotBlank(), tag = "v2-plan-save-result")
        TestSkill.entries.forEach { s ->
            val latest = results.firstOrNull { it.skill == s }
            Text("${s.label}: " + (latest?.let { it.score + " (" + planDay(it.day) + ")" } ?: "untested"))
        }
        if (results.isNotEmpty()) {
            Text("Which skill was weakest? For two weeks Today suggests that skill first. Set aside three 20-minute sessions a week for it yourself, then retry it on material you have not seen.")
            TestSkill.entries.filter { s -> results.any { it.skill == s } }.forEach { s ->
                V2SecondaryButton("Focus on ${s.label}", {
                    store.focus = s to today
                    changed()
                })
            }
        }
        store.focus?.takeIf { version >= 0 && today - it.second in 0 until FOCUS_DAYS }?.let { (s, start) ->
            V2Status("Focus: ${s.label} through ${planDay(start + FOCUS_DAYS - 1)}. ${focusAdvice(s)}")
        }
        }
    }
}

internal enum class PlanSection(val label: String) { LOG("Log"), PACE("Pace"), CHECKPOINT("Checkpoint") }

/** Screens sheet: the one next date that matters, earliest first. */
internal fun nextPlanDeadline(store: TestPlanStore, finished: Map<Int, Long>, today: Long): String {
    val next = (finished.keys.maxOrNull() ?: 0) + 1
    val candidates = buildList {
        store.interimDay?.takeIf { it >= today }?.let { add(it to "Interim test") }
        store.paceCheckpointDay?.let { it + 14 }?.takeIf { it >= today }?.let { add(it to "Take the OPIc (A1 checkpoint)") }
        if (next <= PLAN_LAST_LESSON) binderUnitDay(next).takeIf { it >= today }?.let { add(it to "Binder plan: Lesson $next done") }
        BINDER_BLOCK4_DAY.toEpochDay().takeIf { it >= today }?.let { add(it to "Block 4 passed") }
        MAIN_TEST_DAY.toEpochDay().takeIf { it >= today }?.let { add(it to "Rating test") }
    }
    val first = candidates.minByOrNull { it.first } ?: return "No deadline ahead in the plan."
    return "Next: ${first.second} by ${planDay(first.first)} (${first.first - today} days)."
}

internal fun focusAdvice(skill: TestSkill): String = when (skill) {
    TestSkill.LISTENING -> "Do a FAST listening conversation every day and ask your tutor for normal-speed questions."
    TestSkill.READING -> "Read a Reader chapter every day: the gist first, then one detail."
    TestSkill.SPEAKING -> "Do two speaking turns every day and bring the tutor brief to each session."
    TestSkill.WRITING -> "Write a short message in your notebook every day and have your tutor check one a week."
    TestSkill.LANGUAGE -> "Raise new words to 12 a day and redo the unit tests you missed."
}
