package dev.russiancompanion.v2.ui

import android.Manifest
import android.content.Context
import androidx.compose.ui.res.stringResource
import dev.russiancompanion.R
import android.content.pm.PackageManager
import android.os.SystemClock
import android.provider.Settings
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.core.content.ContextCompat
import dev.russiancompanion.v2.curriculum.V2CheckItem
import dev.russiancompanion.v2.curriculum.V2CurriculumPack
import kotlinx.coroutines.delay
import java.time.LocalDate
import kotlin.random.Random

/**
 * Year-one plan, Phase B: a timed practice exam in the shape of a rating test. Five timed parts in a fixed order, no going
 * back: listening (FAST conversations, including the clips held out of practice, and words by ear, each heard once),
 * reading (three unit texts), grammar and words, writing (one task, never scored) and speaking (three recorded answers,
 * never scored). Listening, reading and grammar are scored against the app's own practice target of 2 in 3. That target
 * is this app's, not an official CEFR, ILR, ACTFL or TORFL standard. Nothing here writes to the course record.
 */
internal enum class ExamSection(val label: String, val minutes: Int, val skill: TestSkill) {
    LISTENING("Listening", 12, TestSkill.LISTENING),
    READING("Reading", 15, TestSkill.READING),
    LANGUAGE("Grammar and words", 12, TestSkill.LANGUAGE),
    WRITING("Writing", 10, TestSkill.WRITING),
    SPEAKING("Speaking", 6, TestSkill.SPEAKING),
}

internal val SCORED_SECTIONS = listOf(ExamSection.LISTENING, ExamSection.READING, ExamSection.LANGUAGE)

internal data class ExamQuestion(
    val section: ExamSection,
    val unit: Int,
    val prompt: String,
    val options: List<String>,
    val answer: String,
    val russian: String? = null,
    val audioPath: String? = null,
    val text: List<String>? = null,
    val item: V2CheckItem? = null,
    /** Codex audit M3: this clip was heard before, in an earlier rehearsal or in practice. */
    val repeat: Boolean = false,
)

internal data class ExamPaper(val questions: List<ExamQuestion>, val writing: ReadingTask?, val speaking: List<SpeakingSituation>)

internal const val EXAM_CLIPS = 6
internal const val EXAM_WORDS_BY_EAR = 6
internal const val EXAM_READING_TEXTS = 3
internal const val EXAM_MEANINGS = 10
internal const val EXAM_GRAMMAR = 15
internal const val EXAM_SPEAKING = 3

/** The units each reading text is drawn from: one early, one middle and one late text. */
internal val EXAM_READING_BANDS = listOf(3..8, 9..14, 15..MOCK_LAST_UNIT)

internal fun buildExamPaper(
    pack: V2CurriculumPack,
    words: List<VocabWord>,
    clips: List<ListeningClip>,
    tasks: List<ReadingTask>,
    situations: List<SpeakingSituation>,
    random: Random,
    heardBefore: Set<String> = emptySet(),
): ExamPaper {
    // Codex audit M3: fresh clips first (held, then practice clips not yet heard); clips heard before fill the rest
    // and are labelled as repeats.
    val usable = clips.filter { it.fast in FastLessons.titles }
    val (fresh, heard) = usable.partition { it.id !in heardBefore }
    val chosenClips = (fresh.filter { it.held }.shuffled(random) + fresh.filterNot { it.held }.shuffled(random) +
        heard.filter { it.held }.shuffled(random) + heard.filterNot { it.held }.shuffled(random)).take(EXAM_CLIPS)
    val clipQuestions = chosenClips.map { clip ->
        ExamQuestion(ExamSection.LISTENING, clip.lesson.takeIf { it > 0 }?.coerceAtMost(20) ?: FastLessons.firstUnit(clip.fast) ?: 0, clip.question,
            (clip.wrong + clip.answer).shuffled(random), clip.answer, audioPath = clip.path, repeat = clip.id in heardBefore)
    }
    val base = buildMockTest(pack, words, random)
    val byEar = base.filter { it.part == QuizPart.LISTENING }.take(EXAM_WORDS_BY_EAR).map { q ->
        ExamQuestion(ExamSection.LISTENING, q.unit, "Which word do you hear?", q.options, q.answer, audioPath = q.audioPath)
    }
    val readingTasks = EXAM_READING_BANDS.mapNotNull { band -> tasks.filter { it.unit in band }.randomOrNull(random) }
    val reading = readingTasks.flatMap { task ->
        task.questions.map { q ->
            ExamQuestion(ExamSection.READING, task.unit, q.question, (q.wrong + q.answer).shuffled(random), q.answer, text = task.text)
        }
    }
    val meanings = base.filter { it.part == QuizPart.WORDS }.take(EXAM_MEANINGS).map { q ->
        ExamQuestion(ExamSection.LANGUAGE, q.unit, "What does this mean?", q.options, q.answer, russian = q.russian)
    }
    val grammar = base.filter { it.part == QuizPart.GRAMMAR }.shuffled(random).take(EXAM_GRAMMAR).sortedBy { it.unit }.map { q ->
        ExamQuestion(ExamSection.LANGUAGE, q.unit, q.item?.prompt.orEmpty(), q.options, q.answer, item = q.item)
    }
    val usedIds = readingTasks.map { it.id }.toSet()
    val writing = tasks.filter { it.unit in 9..MOCK_LAST_UNIT && it.id !in usedIds }.randomOrNull(random)
    val speaking = situations.filter { it.unit in 1..MOCK_LAST_UNIT }.shuffled(random).take(EXAM_SPEAKING)
    return ExamPaper(clipQuestions + byEar + reading + meanings + grammar, writing, speaking)
}

internal data class ExamScore(
    val day: Long,
    val right: Map<ExamSection, Int>,
    val total: Map<ExamSection, Int>,
    val wrote: Boolean,
    val spoken: Int,
)

internal fun scoreExam(paper: ExamPaper, answers: List<String>, day: Long, wrote: Boolean, spoken: Int) = ExamScore(
    day,
    SCORED_SECTIONS.associateWith { s -> paper.questions.indices.count { paper.questions[it].section == s && answers.getOrNull(it) == paper.questions[it].answer } },
    SCORED_SECTIONS.associateWith { s -> paper.questions.count { it.section == s } },
    wrote,
    spoken,
)

internal fun ExamScore.onTarget(section: ExamSection): Boolean {
    val count = total[section] ?: 0
    return count > 0 && (right[section] ?: 0) * 3 >= count * 2
}

/** The scored part with the lowest share right, or null when every part is on target. */
internal fun ExamScore.weakest(): ExamSection? = SCORED_SECTIONS.filter { (total[it] ?: 0) > 0 && !onTarget(it) }
    .minByOrNull { (right[it] ?: 0).toDouble() / (total[it] ?: 1) }

internal fun encodeExamScore(score: ExamScore): String = buildString {
    append(score.day)
    SCORED_SECTIONS.forEach { append(','); append(score.right[it] ?: 0); append('/'); append(score.total[it] ?: 0) }
    append(','); append(if (score.wrote) 1 else 0)
    append(','); append(score.spoken)
}

internal fun decodeExamScore(text: String): ExamScore? {
    val cells = text.split(',')
    if (cells.size != SCORED_SECTIONS.size + 3) return null
    val day = cells[0].toLongOrNull()?.takeIf { it in 0..LocalDate.MAX.toEpochDay() } ?: return null
    if (cells[cells.size - 2] !in listOf("0", "1")) return null
    val pairs = cells.subList(1, 1 + SCORED_SECTIONS.size).map { cell ->
        val v = cell.split('/')
        if (v.size != 2) return null
        val r = v.getOrNull(0)?.toIntOrNull() ?: return null
        val t = v.getOrNull(1)?.toIntOrNull() ?: return null
        if (t !in 0..100 || r !in 0..t) return null
        r to t
    }
    val spoken = cells.last().toIntOrNull()?.takeIf { it in 0..EXAM_SPEAKING } ?: return null
    return ExamScore(day, SCORED_SECTIONS.zip(pairs) { s, p -> s to p.first }.toMap(),
        SCORED_SECTIONS.zip(pairs) { s, p -> s to p.second }.toMap(), cells[cells.size - 2] == "1", spoken)
}

internal class ExamHistoryStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    fun all(): List<ExamScore> = prefs.getString(KEY, null).orEmpty().split(';').filter { it.isNotBlank() }.mapNotNull(::decodeExamScore)
    fun add(score: ExamScore) {
        prefs.edit().putString(KEY, (all() + score).takeLast(20).joinToString(";") { encodeExamScore(it) }).apply()
    }
    /** Listening clip IDs already used in a rehearsal. */
    fun usedClips(): Set<String> = prefs.getString(USED, null).orEmpty().split(',').filter { it.isNotBlank() }.toSet()
    fun addUsedClips(ids: Collection<String>) {
        prefs.edit().putString(USED, (usedClips() + ids).sorted().joinToString(",")).apply()
    }
    private companion object {
        const val PREFS_NAME = "practice_exam"
        const val KEY = "history"
        const val USED = "used_clips"
    }
}

private fun examLine(score: ExamScore): String = planDay(score.day) + ": " +
    SCORED_SECTIONS.joinToString(", ") { "${it.label} ${score.right[it] ?: 0}/${score.total[it] ?: 0}" } +
    ", speaking ${score.spoken}/$EXAM_SPEAKING recorded"

internal fun examSecondsLeft(deadline: Long, now: Long, sameBoot: Boolean): Int =
    if (!sameBoot || now >= deadline) 0 else ((deadline - now + 999L) / 1000L).toInt()

internal fun padExamAnswers(paper: ExamPaper, section: ExamSection, answers: List<String>): List<String> {
    val count = paper.questions.indexOfLast { it.section == section } + 1
    return answers + List((count - answers.size).coerceAtLeast(0)) { String() }
}

@Composable
internal fun V2MockExamScreen(pack: V2CurriculumPack, onBack: () -> Unit) {
    val context = LocalContext.current
    val engine = LocalLessonAudio.current?.engine
    rememberWordPlayback("mock-exam")
    val store = remember { ExamHistoryStore(context) }
    var history by remember { mutableStateOf(store.all()) }
    val words = rememberWordBank()
    val clips = remember { readListeningClips(context) }
    val tasks = remember { readReadingTasks(context) }
    val situations = remember { readSpeaking(context) }
    var seed by rememberSaveable { mutableStateOf<Long?>(null) }
    var section by rememberSaveable { mutableIntStateOf(0) }
    // The section deadline on the elapsed-time clock, so rotation and the back button cannot reset it.
    var deadline by rememberSaveable { mutableLongStateOf(0L) }
    var answers by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    // Each paper owns its callbacks. Count a started question as interrupted
    // until playback completes, including when the activity is saved mid-clip.
    var played by rememberSaveable(seed) { mutableStateOf(listOf<Int>()) }
    var completedPlays by rememberSaveable(seed) { mutableStateOf(listOf<Int>()) }
    var pendingPlay by remember(seed) { mutableIntStateOf(-1) }
    var playMessage by remember(seed, section, answers.size) { mutableStateOf<String?>(null) }
    var written by rememberSaveable { mutableStateOf(String()) }
    var speakingTurn by rememberSaveable { mutableIntStateOf(0) }
    var finishedDay by rememberSaveable { mutableStateOf<Long?>(null) }
    // The clips heard before are fixed when the exam starts, so the paper stays the same through rotation.
    var heardBefore by rememberSaveable { mutableStateOf(listOf<String>()) }
    val paper = remember(seed, words) {
        seed?.let { s -> words?.let { buildExamPaper(pack, it, clips, tasks, situations, Random(s), heardBefore.toSet()) } }
    }
    val speakingStore = remember { SpeakingStore(context) }
    var secondsLeft by remember { mutableIntStateOf(0) }
    val current = ExamSection.entries.getOrNull(section)
    val boot = remember { Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1) }
    var startedBoot by rememberSaveable { mutableIntStateOf(boot) }
    var cleanupFailed by remember { mutableStateOf(false) }
    val activeSection = section
    fun inTime() = section == activeSection && boot == startedBoot && SystemClock.elapsedRealtime() < deadline

    fun startSection(index: Int, from: Long = SystemClock.elapsedRealtime()) {
        engine?.stopPlayback()
        section = index
        deadline = from + (ExamSection.entries.getOrNull(index)?.minutes ?: 0) * 60_000L
    }
    fun finishExam() {
        val p = paper ?: return
        val day = LocalDate.now().toEpochDay()
        val spoken = p.speaking.count { speakingStore.take(examTakeId(it), 0) != null }
        store.add(scoreExam(p, answers, day, written.isNotBlank(), spoken))
        history = store.all()
        finishedDay = day
        section = ExamSection.entries.size
    }
    fun endSection(expired: Boolean = false) {
        if (activeSection != section || finishedDay != null) return
        val p = paper ?: return
        val s = current ?: return
        // Time is up or the part is done: unanswered questions in this part count as wrong.
        answers = padExamAnswers(p, s, answers)
        if (section + 1 < ExamSection.entries.size) {
            // Keep charging elapsed time while backgrounded. A pre-reboot clock cannot grant extra time.
            startSection(section + 1, if (expired) deadline else SystemClock.elapsedRealtime())
        } else {
            val situation = p.speaking.getOrNull(speakingTurn)
            if (situation != null && engine?.isCapturing() == true) {
                engine.saveCapture { ref -> speakingStore.keepSpeakingTake(examTakeId(situation), 0, ref) }
            }
            finishExam()
        }
    }
    LaunchedEffect(seed, section, deadline, finishedDay, paper) {
        if (paper == null) return@LaunchedEffect
        while (seed != null && finishedDay == null && current != null && activeSection == section) {
            secondsLeft = examSecondsLeft(deadline, SystemClock.elapsedRealtime(), startedBoot == boot)
            if (secondsLeft == 0) {
                endSection(expired = true)
                break
            }
            delay(250)
        }
    }
    DisposableEffect(Unit) { onDispose { engine?.stopPlayback() } }

    V2Scaffold(title = "Practice exam", tab = null, onTab = {}, onBack = onBack) {
        val p = paper
        if (seed == null || p == null) {
            if (seed != null) {
                Text("Loading words and recordings")
                return@V2Scaffold
            }
            Text(
                "Five timed parts in a row, like a rating test: listening, reading, grammar and words, writing, speaking. " +
                    "About ${ExamSection.entries.sumOf { it.minutes }} minutes. Each recording plays once and you cannot go back. " +
                    "When a part's time runs out, it ends.",
                modifier = Modifier.semantics { testTag = "v2-exam-intro" },
            )
            ExamSection.entries.forEach { V2Status("${it.label}: ${it.minutes} min") }
            Text("Listening, reading and grammar are scored against this app's practice target of 2 in 3 per part. " +
                "That target is the app's, not an official standard. Writing and speaking are not scored: you compare with models.")
            // Codex audit M3: the five held conversations recur, so only the first exam is a first hearing.
            if (history.isNotEmpty()) Text("Each rehearsal uses conversations you have not heard first. Once those run out, a " +
                "conversation heard before is marked as a repeat: it checks memory, not new speech.")
            Text("Find a quiet place with headphones and the microphone free before you start.")
            if (cleanupFailed) V2Status(stringResource(R.string.exam_cleanup_failed))
            V2PrimaryButton("Start the exam", start@{
                if (seed != null) return@start
                cleanupFailed = situations.any { !speakingStore.removeTake(examTakeId(it), 0) }
                if (cleanupFailed) return@start
                startedBoot = boot
                val practised = ListeningStore(context).all().keys
                heardBefore = (store.usedClips() + practised).sorted()
                val nextSeed = Random.nextLong()
                words?.let { w ->
                    store.addUsedClips(buildExamPaper(pack, w, clips, tasks, situations, Random(nextSeed), heardBefore.toSet())
                        .questions.mapNotNull { q -> clips.firstOrNull { it.path == q.audioPath }?.id })
                }
                seed = nextSeed
                answers = emptyList()
                written = String()
                speakingTurn = 0
                finishedDay = null
                startSection(0)
            }, enabled = engine != null && words.orEmpty().count { it.unit <= MOCK_LAST_UNIT && it.audioPath != null } >= EXAM_WORDS_BY_EAR &&
                clips.count { engine.modelPlayable(it.path) } == clips.size && clips.size >= EXAM_CLIPS &&
                tasks.size >= MOCK_LAST_UNIT && situations.size >= EXAM_SPEAKING, tag = "v2-exam-start")
            if (words == null) Text("Loading words and recordings")
            if (history.isNotEmpty()) {
                var showHistory by rememberSaveable { mutableStateOf(false) }
                V2SecondaryButton(if (showHistory) "Hide earlier results" else "Earlier results (${history.size})",
                    { showHistory = !showHistory }, tag = "v2-exam-history")
                if (showHistory) history.asReversed().forEach { V2Status(examLine(it)) }
            }
            return@V2Scaffold
        }
        val day = finishedDay
        if (day != null || current == null) {
            V2ExamResult(p, answers, written, history.lastOrNull(), speakingStore, played.count { it !in completedPlays }, onFocus = { skill ->
                TestPlanStore(context).focus = skill to LocalDate.now().toEpochDay()
            }, onDone = {
                seed = null
                finishedDay = null
                section = 0
            })
            return@V2Scaffold
        }
        Text("${current.label} · part ${section + 1} of ${ExamSection.entries.size}", style = MaterialTheme.typography.labelLarge)
        V2Status("Time left: %d:%02d".format(secondsLeft / 60, secondsLeft % 60))
        when (current) {
            ExamSection.LISTENING, ExamSection.READING, ExamSection.LANGUAGE -> {
                val indices = p.questions.indices.filter { p.questions[it].section == current }
                val index = answers.size
                if (index !in indices) {
                    // Every question in this part is answered.
                    V2PrimaryButton("Next part", { if (inTime()) endSection() }, tag = "v2-exam-next-part")
                    return@V2Scaffold
                }
                V2Status("Question ${indices.indexOf(index) + 1} of ${indices.size}")
                playMessage?.let { V2Status(it) }
                val preparing = pendingPlay == index && index !in played
                V2ExamQuestionView(p.questions[index], index, index in played, preparing, onPlay = { path ->
                    if (engine != null && inTime() && answers.size == index && index !in played && pendingPlay != index) {
                        pendingPlay = index
                        playMessage = null
                        engine.playModelTracked(path, onStarted = {
                            played = played + index
                        }) { ok ->
                            if (pendingPlay == index) pendingPlay = -1
                            if (index !in played) playMessage = "The clip did not start. Tap play again."
                            else if (ok) completedPlays = completedPlays + index
                        }
                    }
                }) { answer ->
                    if (inTime() && answers.size == index && (p.questions[index].audioPath == null || index in played)) {
                        engine?.stopPlayback()
                        answers = answers + answer
                        if (answers.size > indices.last()) endSection()
                    }
                }
            }
            ExamSection.WRITING -> {
                val task = p.writing
                if (task == null) {
                    Text("No writing task is available.")
                } else {
                    Text(task.writingTask, style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.semantics { heading(); testTag = "v2-exam-writing-task" })
                    OutlinedTextField(
                        value = written,
                        onValueChange = { if (inTime()) written = it },
                        label = { Text("Your answer") },
                        keyboardOptions = RussianAnswerKeyboardOptions,
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().semantics { testTag = "v2-exam-writing" },
                    )
                    V2Status(if (written.isBlank()) "Nothing written yet." else "${written.trim().split(Regex("\\s+")).size} words so far.")
                }
                Spacer(Modifier.height(16.dp))
                V2PrimaryButton("Hand in my writing and go to speaking", { if (inTime()) endSection() }, tag = "v2-exam-next-part")
            }
            ExamSection.SPEAKING -> {
                val situation = p.speaking.getOrNull(speakingTurn)
                if (situation == null) {
                    V2PrimaryButton("Finish the exam", { if (inTime()) endSection() }, tag = "v2-exam-next-part")
                } else {
                    V2ExamSpeakingTurn(situation, speakingTurn, p.speaking.size, speakingStore, ::inTime) next@{
                        if (!inTime() || p.speaking.getOrNull(speakingTurn) != situation) return@next
                        if (speakingTurn + 1 < p.speaking.size) speakingTurn += 1 else endSection()
                    }
                }
            }
        }
    }
}

internal fun examTakeId(situation: SpeakingSituation) = "exam-" + situation.id

@Composable
private fun V2ExamQuestionView(
    question: ExamQuestion,
    index: Int,
    alreadyPlayed: Boolean,
    preparing: Boolean,
    onPlay: (String) -> Unit,
    onAnswer: (String) -> Unit,
) {
    var chosen by rememberSaveable(index) { mutableStateOf<String?>(null) }
    if (question.repeat) V2Status("Heard before: this one checks memory, not new speech.")
    question.text?.let { lines ->
        // Screens sheet: the passage folds away at large font sizes, so the question and options fit.
        var passageOpen by rememberSaveable(lines) { mutableStateOf(true) }
        V2SecondaryButton(if (passageOpen) "Hide the text" else "Show the text again", { passageOpen = !passageOpen },
            tag = "v2-exam-passage-toggle")
        if (passageOpen) lines.forEach { V2LearnerText(it, style = MaterialTheme.typography.bodyLarge, russianExample = true) }
    }
    question.item?.let { V2QuestionCue(it, "v2-exam-cue") }
    V2LearnerText(question.prompt, style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 8.dp).semantics { testTag = "v2-exam-prompt" })
    question.russian?.let { V2LearnerText(it, style = MaterialTheme.typography.headlineMedium, russianExample = true) }
    val path = question.audioPath
    if (path != null) {
        val label = when {
            preparing -> stringResource(R.string.exam_preparing_audio)
            alreadyPlayed -> "Played (once only)"
            else -> "Play (once only)"
        }
        V2SecondaryButton(label, { onPlay(path) }, enabled = !alreadyPlayed && !preparing, tag = "v2-exam-play")
    }
    question.options.forEachIndexed { i, option ->
        val mark = if (chosen == option) "●  " else ""
        V2SecondaryButton(mark + option, { chosen = option }, enabled = path == null || alreadyPlayed, tag = "v2-exam-option-$i")
    }
    V2PrimaryButton("Next", { chosen?.let(onAnswer) }, enabled = chosen != null && (path == null || alreadyPlayed), tag = "v2-exam-next")
}

@Composable
private fun V2ExamSpeakingTurn(situation: SpeakingSituation, turn: Int, count: Int, store: SpeakingStore, inTime: () -> Boolean, onNext: () -> Unit) {
    val context = LocalContext.current
    val engine = LocalLessonAudio.current?.engine
    var recording by remember(situation.id) { mutableStateOf(false) }
    var secondsLeft by remember(situation.id) { mutableIntStateOf(SPEAKING_SECONDS) }
    var message by remember(situation.id) { mutableStateOf<String?>(null) }
    val owner = LocalLifecycleOwner.current
    var startedAt by remember(situation.id) { mutableLongStateOf(0L) }
    var saved by remember(situation.id) { mutableStateOf(store.take(examTakeId(situation), 0) != null) }
    fun stop() {
        if (!recording) return
        recording = false
        val ok = engine?.saveCapture { ref -> store.keepSpeakingTake(examTakeId(situation), 0, ref) } != null
        saved = ok
        if (!ok) message = "The recording could not be saved."
    }
    fun start() {
        if (!inTime() || recording || saved || !owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return
        recording = engine?.startSpeakingCapture() != null
        startedAt = SystemClock.elapsedRealtime()
        secondsLeft = SPEAKING_SECONDS
        if (!recording) message = "Recording could not start. Answer aloud anyway."
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) start() else message = "Microphone permission is needed to record. Answer aloud anyway."
    }
    LaunchedEffect(recording, situation.id) {
        while (recording) {
            if (engine?.isCapturing() != true) {
                recording = false
                message = "The recording could not be saved."
                break
            }
            secondsLeft = examSecondsLeft(startedAt + SPEAKING_SECONDS * 1000L, SystemClock.elapsedRealtime(), true)
            if (secondsLeft == 0 || !inTime()) {
                stop()
                break
            }
            delay(250)
        }
    }
    DisposableEffect(situation.id, owner, engine) {
        fun interrupt() {
            if (recording) {
                recording = false
                engine?.stopCapture(keep = false)
                message = "The recording could not be saved."
            }
        }
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) interrupt() }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            interrupt()
        }
    }
    V2Status("Answer ${turn + 1} of $count")
    Text(situation.situation, style = MaterialTheme.typography.labelLarge)
    Text(situation.turns.first().task, style = MaterialTheme.typography.headlineSmall,
        modifier = Modifier.semantics { heading(); testTag = "v2-exam-speaking-task" })
    message?.let { V2Status(it) }
    Text(when {
        recording -> "Microphone on"
        saved -> "Saved on this phone"
        else -> "Not recorded yet"
    }, style = MaterialTheme.typography.labelLarge, modifier = Modifier.semantics { testTag = "v2-exam-capture-state" })
    when {
        recording -> {
            Text("Recording: $secondsLeft s left", style = MaterialTheme.typography.titleMedium)
            V2PrimaryButton("Stop", { stop() }, tag = "v2-exam-stop")
        }
        !saved -> V2PrimaryButton("Record my answer ($SPEAKING_SECONDS s)", {
            message = null
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            if (granted) start() else permission.launch(Manifest.permission.RECORD_AUDIO)
        }, enabled = engine != null, tag = "v2-exam-record")
        else -> V2Status("Recorded. You can play it back at the end.")
    }
    if (!recording) V2SecondaryButton(if (turn + 1 < count) "Next answer" else "Finish the exam", onNext, tag = "v2-exam-next")
}

@Composable
private fun V2ExamResult(
    paper: ExamPaper,
    answers: List<String>,
    written: String,
    score: ExamScore?,
    speakingStore: SpeakingStore,
    clipsCutOff: Int,
    onFocus: (TestSkill) -> Unit,
    onDone: () -> Unit,
) {
    val engine = LocalLessonAudio.current?.engine
    var focusSet by rememberSaveable { mutableStateOf(false) }
    Text("Your result", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading(); testTag = "v2-exam-result" })
    // Screens sheet: one recommended action first, then the scores, then written and oral replay separately.
    score?.weakest()?.let { weak ->
        Text("Next: ${weak.label}. ${focusAdvice(weak.skill)}", style = MaterialTheme.typography.titleMedium)
        V2PrimaryButton(if (focusSet) "Focus set for two weeks ✓" else "Make ${weak.label.lowercase()} my focus for two weeks", {
            onFocus(weak.skill)
            focusSet = true
        }, enabled = !focusSet, tag = "v2-exam-focus")
    }
    if (clipsCutOff > 0) V2Status("The sound stopped early on $clipsCutOff listening " + (if (clipsCutOff == 1) "clip" else "clips") + ". Count the listening score with that in mind.")
    score?.let { s ->
        SCORED_SECTIONS.forEach { section ->
            V2Status("${section.label}: ${s.right[section] ?: 0} of ${s.total[section] ?: 0}" +
                if (s.onTarget(section)) ", on the 2-in-3 target" else ", below 2 in 3")
        }
        V2Status("The 2-in-3 target is this app's, not an official standard.")
    }
    var showWriting by rememberSaveable { mutableStateOf(false) }
    var showSpeaking by rememberSaveable { mutableStateOf(false) }
    if (paper.writing != null) V2SecondaryButton(if (showWriting) "Hide your writing" else "Review your writing",
        { showWriting = !showWriting }, tag = "v2-exam-review-writing")
    if (paper.speaking.isNotEmpty()) V2SecondaryButton(if (showSpeaking) "Hide your speaking" else "Replay and rate your speaking",
        { showSpeaking = !showSpeaking }, tag = "v2-exam-review-speaking")
    paper.writing?.takeIf { showWriting }?.let { task ->
        Text("Writing", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
        Text(task.writingTask)
        V2LearnerText(if (written.isBlank()) "You wrote nothing." else written, style = MaterialTheme.typography.bodyLarge)
        Text("One good answer:", style = MaterialTheme.typography.labelLarge)
        V2LearnerText(task.model, style = MaterialTheme.typography.bodyLarge, russianExample = true)
        task.selfCheck.forEach { V2LearnerText("• $it") }
    }
    if (paper.speaking.isNotEmpty() && showSpeaking) {
        Text("Speaking", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
        paper.speaking.forEachIndexed { i, s ->
            Column(Modifier.padding(vertical = 4.dp)) {
                Text("${i + 1}. ${s.turns.first().task}")
                val take = speakingStore.take(examTakeId(s), 0)
                if (take != null) {
                    V2SecondaryButton("Play my answer ${i + 1}", { engine?.playRecording(take) {} }, tag = "v2-exam-replay-$i")
                } else {
                    V2Status("Not recorded.")
                }
                V2LearnerText(s.turns.first().model, style = MaterialTheme.typography.bodyLarge, russianExample = true)
                // Your own rating, after hearing yourself; the app does not score speech.
                var self by rememberSaveable(s.id) { mutableStateOf(speakingStore.selfCheck(examTakeId(s))) }
                Text("How did it go?", style = MaterialTheme.typography.labelLarge)
                SpeakingSelf.entries.forEach { option ->
                    V2SecondaryButton(if (self == option) option.label + " ✓" else option.label, {
                        self = option
                        speakingStore.setSelfCheck(examTakeId(s), option)
                    }, tag = "v2-exam-self-$i-${option.name.lowercase()}")
                }
            }
        }
    }
    val missed = paper.questions.indices.filter { answers.getOrNull(it) != paper.questions[it].answer }
    if (missed.isNotEmpty()) {
        Text("What you missed", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
        missed.forEach { i ->
            val q = paper.questions[i]
            Column(Modifier.padding(vertical = 4.dp)) {
                V2Status("${q.section.label} · Unit ${q.unit}")
                V2LearnerText(q.prompt)
                q.russian?.let { V2LearnerText(it, russianExample = true) }
                V2LearnerText("Right answer: ${q.answer}")
                answers.getOrNull(i)?.takeIf { it.isNotEmpty() }?.let { V2LearnerText("You chose: $it") } ?: Text("No answer in time.")
            }
        }
    }
    V2PrimaryButton("Done", onDone, tag = "v2-exam-done")
}
