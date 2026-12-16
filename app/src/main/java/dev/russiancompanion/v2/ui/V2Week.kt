package dev.russiancompanion.v2.ui

import android.content.Context
import androidx.compose.ui.res.stringResource
import dev.russiancompanion.R
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp

/**
 * Year-one plan, Phase B: one page for the week across everything the owner studies with (project plan: 10-15 hours a
 * week, about one Penguin lesson a week, the binder with its FAST lesson, the reader, the tutor and the app). It reads the
 * minutes logged on the test plan and the app's own practice records; the reader chapter is a number the learner keeps.
 */
internal const val WEEK_TARGET_LOW_MINUTES = 10 * 60
internal const val WEEK_TARGET_HIGH_MINUTES = 15 * 60

internal data class WeekSummary(
    val minutes: Map<StudyKind, Int>,
    val listeningDone: Int,
    val readingDone: Int,
    val speakingDone: Int,
    val examsDone: Int,
)

/**
 * Binder self-audit 12/15/2026: the binder's weekly rate is the plan minutes of the sittings finished in a week / 60, with
 * a target of 11.3 (Study Guide rev 17, p. 3). Tutor time and Anki sit outside it. The app counts the binder work the
 * learner logs (Penguin book and the Reader) against that target and lists the rest separately.
 */
internal const val BINDER_WEEK_TARGET_MINUTES = 678
internal val BINDER_WEEK_KINDS = setOf(StudyKind.BOOK, StudyKind.READER)

internal fun binderWeekMinutes(minutes: Map<StudyKind, Int>): Int = BINDER_WEEK_KINDS.sumOf { minutes[it] ?: 0 }

/**
 * Audit 12/16/2026: the binder's 11.3 is plan-hours of finished sittings (the sheet's Plan min column), which the app
 * can't see; logged clock time can't show readiness. So the line reports hours logged against 11.3 as a time check
 * only, rounds down so it never shows 11.3 below target, and never says he is on pace.
 */
internal fun binderRateLine(binder: Int): String {
    val rate = "%.1f".format(java.util.Locale.ROOT, Math.floorDiv(binder * 10, 60) / 10.0)
    return if (binder >= BINDER_WEEK_TARGET_MINUTES) "Book and Reader time: $rate hours logged in the last 7 days. That covers the " +
        "binder's 11.3 a week only if those sittings are finished; total the Plan min of finished sittings on your lesson sheets to check."
    else "Book and Reader time: $rate hours logged in the last 7 days, under the 11.3 plan-hours a week the binder needs " +
        "to keep 09/15/2027."
}

/** The Reader chapters each binder lesson sheet lists (Study Guide rev 17); Lessons 21-30 are the audio-only second pass. */
internal fun binderReaderChapters(lesson: Int): String? = when (lesson) {
    2 -> "the front pages (pp. 7–10)"
    3 -> "Chapter 1"; 4 -> "Chapter 2"; 5 -> "Chapters 3–4"; 6 -> "Chapters 5–6"; 7 -> "Chapter 7"; 8 -> "Chapters 8–9"
    9 -> "Chapter 10"; 10 -> "Chapters 11–12"; 11 -> "p. 69 (the Elementary Course page), then Chapters 13–14"; 12 -> "Chapter 15"; 13 -> "Chapter 16"
    14 -> "Chapters 17–18"; 15 -> "Chapters 19–20"; 16 -> "Chapters 21–22"; 17 -> "Chapters 23–24"; 18 -> "Chapters 25–26"
    19 -> "Chapter 27, plus the Appendixes pp. 191–201 for recognition only"; 20 -> "Chapters 28–29"
    in 21..29 -> "Chapters ${(lesson - 21) * 3 + 1}–${(lesson - 21) * 3 + 3}, audio only"
    30 -> "Chapters 28–29, audio only"
    else -> null
}

internal fun weekTargetLine(total: Int): String = when {
    total >= WEEK_TARGET_HIGH_MINUTES -> "At or above the 15-hour top of your weekly range."
    total >= WEEK_TARGET_LOW_MINUTES -> "Inside your 10 to 15 hour weekly range."
    else -> "${(WEEK_TARGET_LOW_MINUTES - total) / 60} h ${(WEEK_TARGET_LOW_MINUTES - total) % 60} min to reach 10 hours."
}

internal fun readWeekSummary(context: Context, today: Long): WeekSummary {
    val week = (today - 6)..today
    return WeekSummary(
        minutes = TestPlanStore(context).weekMinutes(today),
        listeningDone = ListeningStore(context).all().values.count { it.completed && it.day in week },
        readingDone = ReadingStore(context).all().values.count { it.day in week },
        speakingDone = readSpeaking(context).count { s -> SpeakingStore(context).lastDay(s.id)?.let { it in week } == true },
        examsDone = ExamHistoryStore(context).all().count { it.day in week },
    )
}

internal const val READER_CHAPTERS = 29

/** The reader chapter the learner is on (First Russian Reader for Beginners), kept by hand. */
internal class ReaderStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    var chapter: Int
        get() = prefs.getInt(KEY_CHAPTER, 0)
        set(value) { prefs.edit().putInt(KEY_CHAPTER, value.coerceAtLeast(0)).apply() }
    private companion object {
        const val PREFS_NAME = "reader"
        const val KEY_CHAPTER = "chapter"
    }
}

@Composable
internal fun V2WeekScreen(
    unitNumber: Int,
    onBack: () -> Unit,
    onTestPlan: () -> Unit,
    onLesson: () -> Unit,
    onFast: (Int) -> Unit,
    onTutorBrief: () -> Unit,
    onListening: () -> Unit,
    onReading: () -> Unit,
    onSpeaking: () -> Unit,
    onExam: () -> Unit,
) {
    val context = LocalContext.current
    val today = rememberStudyDay()
    val summary = remember(today) { readWeekSummary(context, today) }
    val plan = remember { TestPlanStore(context) }
    val reader = remember { ReaderStore(context) }
    var chapter by remember { mutableIntStateOf(reader.chapter) }
    val total = summary.minutes.values.sum()
    V2Scaffold(title = "This week", tab = null, onTab = {}, onBack = onBack) {
        Text("The last seven days, across the binder, the reader, your tutor and this app.",
            modifier = Modifier.semantics { testTag = "v2-week-heading" })
        // Screens sheet: the next sitting and the plan rate lead; time by activity opens separately.
        val sitting = plan.binderSitting
        Text(if (sitting == null) "Next sitting: enter your last finished sitting in the test plan."
            else "Next sitting: ${sitting.first + 1} (last finished ${sitting.first}, on ${planDay(sitting.second)}).",
            style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp).semantics { testTag = "v2-week-next-sitting" })
        Text(binderRateLine(binderWeekMinutes(summary.minutes)) + " Tutor and Anki time don't count toward it.",
            modifier = Modifier.semantics { testTag = "v2-week-binder-rate" })
        V2Status("${total / 60} h ${total % 60} min logged. ${weekTargetLine(total)}")
        var showTime by rememberSaveable { mutableStateOf(false) }
        V2SecondaryButton(if (showTime) "Hide time by activity" else "Time by activity", { showTime = !showTime },
            tag = "v2-week-time-toggle")
        if (showTime) StudyKind.entries.forEach { kind ->
            val m = summary.minutes[kind] ?: 0
            V2Status("${kind.label}: ${m / 60} h ${m % 60} min")
        }
        V2SecondaryButton("Log minutes", onTestPlan, tag = "v2-week-log")

        Text("Binder", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
        val finished = plan.finishedLessons()
        Text("Penguin Lesson $unitNumber" + if (unitNumber in finished) ", marked finished on ${planDay(finished.getValue(unitNumber))}." else ".")
        V2SecondaryButton("Open the Unit $unitNumber lesson", onLesson, tag = "v2-week-lesson")
        FastLessons.forUnit(unitNumber).forEach { fast ->
            V2SecondaryButton("Open ${FastLessons.label(fast)}", { onFast(fast) }, tag = "v2-week-fast-$fast")
        }
        if (finished.size >= 2) V2Status("Your pace: %.1f days per lesson.".format(daysPerLesson(finished)))

        Text("Reader", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
        Text(if (chapter == 0) "First Russian Reader: no chapter marked yet." else stringResource(R.string.reader_finished, chapter),
            modifier = Modifier.semantics { testTag = "v2-week-reader-status" })
        binderReaderChapters(unitNumber)?.let { V2Status("Your binder's Lesson $unitNumber sheet lists $it.") }
        // Audit L1: the first pass has 29 chapters, so the counter stops there.
        if (chapter < READER_CHAPTERS) V2SecondaryButton("I finished a chapter", {
            chapter = (chapter + 1).coerceAtMost(READER_CHAPTERS)
            reader.chapter = chapter
        }, tag = "v2-week-reader-next")
        else V2Status("All 29 chapters of the first pass are marked. Lessons 21–30 replay them as audio only.")
        if (chapter > 0) V2SecondaryButton("Undo the last chapter", {
            chapter -= 1
            reader.chapter = chapter
        }, tag = "v2-week-reader-undo")

        Text("Tutor", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
        val tutor = summary.minutes[StudyKind.TUTOR] ?: 0
        Text(if (tutor == 0) "No tutor time logged this week." else "Tutor time this week: ${tutor / 60} h ${tutor % 60} min.")
        V2SecondaryButton("Tutor brief", onTutorBrief, tag = "v2-week-brief")

        Text("App practice", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
        Column {
            V2Card("Listening", "${summary.listeningDone} different FAST conversations finished this week.", null, onListening, tag = "v2-week-listening")
            V2Card("Reading and writing", "${summary.readingDone} different tasks done this week.", null, onReading, tag = "v2-week-reading")
            V2Card("Speaking", "${summary.speakingDone} different situations practised this week.", null, onSpeaking, tag = "v2-week-speaking")
            V2Card("Practice exam", if (summary.examsDone == 0) "None this week." else "${summary.examsDone} this week.", null, onExam,
                tag = "v2-week-exam")
        }
    }
}
