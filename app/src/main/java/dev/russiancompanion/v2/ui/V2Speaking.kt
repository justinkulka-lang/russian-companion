package dev.russiancompanion.v2.ui

import android.Manifest
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.russiancompanion.domain.practice.SPEAKING_DRAFT
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import android.content.Context
import androidx.compose.ui.res.stringResource
import dev.russiancompanion.R
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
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
import kotlinx.coroutines.delay
import java.time.LocalDate

/**
 * Gap analysis 12/13/2026, step 4: timed speaking turns and a tutor brief. Each situation has three turns: answer, answer
 * again with one detail changed, then ask a question back. The learner records each answer on the phone, replays it and
 * compares it with one model answer. Nothing is scored, recognised or sent anywhere (AGENTS.md: no speech recognition, no
 * pronunciation scoring). Situations marked for the tutor, with their saved takes, make up the tutor brief.
 */
internal data class SpeakingTurn(val task: String, val model: String)

/** A tutor question; [stretch] when it uses grammar from a later unit and is learned as a set phrase (audit M7). */
internal data class FollowUp(val russian: String, val english: String, val stretch: Boolean = false)

internal data class SpeakingSituation(
    val id: String,
    val unit: Int,
    val situation: String,
    val turns: List<SpeakingTurn>,
    val followUps: List<FollowUp> = emptyList(),
)

internal const val SPEAKING_PATH = "speaking/turns.tsv"
internal const val SPEAKING_SECONDS = 45

internal fun parseSpeaking(text: String): List<SpeakingSituation> = text.lineSequence()
    .filter { it.isNotBlank() && !it.startsWith("#") }
    .mapNotNull { line ->
        val c = line.split('\t')
        if (c.size < 9) return@mapNotNull null
        val unit = c[1].toIntOrNull() ?: return@mapNotNull null
        val followUps = c.getOrNull(9).orEmpty().split('|').mapNotNull { q ->
            val raw = q.substringBefore('=', String()).trim()
            val ru = raw.removePrefix("+").trim()
            val en = q.substringAfter('=', String()).trim()
            if (ru.isEmpty() || en.isEmpty()) null else FollowUp(ru, en, stretch = raw.startsWith("+"))
        }
        SpeakingSituation(c[0], unit, c[2], listOf(SpeakingTurn(c[3], c[4]), SpeakingTurn(c[5], c[6]), SpeakingTurn(c[7], c[8])), followUps)
    }.toList()

internal fun readSpeaking(context: Context): List<SpeakingSituation> = try {
    context.assets.open(SPEAKING_PATH).bufferedReader(Charsets.UTF_8).use { parseSpeaking(it.readText()) }
} catch (_: java.io.IOException) {
    emptyList()
}

/** Only the dedicated pending recording can become a speaking take. The course
 * database, orphan sweeper and export never own anything in noBackupFilesDir. */
internal const val SPEAKING_TAKES_DIR = "speaking"

/** The situation id of a stored take named id + turn + ".m4a", or null for any other file. */
internal fun earlierTakeId(name: String): String? {
    val stem = name.removeSuffix(".m4a").takeIf { it != name } ?: return null
    if (stem.length < 2 || stem.last() !in '0'..'2') return null
    return stem.dropLast(1).takeIf { id -> id.all { it.isLetterOrDigit() || it == '-' } }
}

/** The learner's own verdict on a finished situation; speech is never scored by the app. */
internal enum class SpeakingSelf(val label: String, val status: String, val tag: String) {
    UNAIDED("Yes, without help", "Done without help", "v2-speaking-self-unaided"),
    PROMPTED("With a look or a prompt", "Done with a prompt", "v2-speaking-self-prompted"),
    AGAIN("Not yet: try again", "Try again", "v2-speaking-self-again"),
}

internal class SpeakingStore(context: Context) {
    private val root = context.noBackupFilesDir
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    fun lastDay(id: String): Long? = prefs.getLong(dayKey(id), -1L).takeIf { it >= 0 }
    fun markDone(id: String, day: Long) { prefs.edit().putLong(dayKey(id), day).apply() }

    private fun slot(id: String, turn: Int): File {
        require(id.isNotEmpty() && id.all { it.isLetterOrDigit() || it == '-' } && turn in 0..2)
        return File(File(root, SPEAKING_TAKES_DIR), id + turn + ".m4a")
    }

    fun take(id: String, turn: Int): String? = slot(id, turn)
        .takeIf { it.isFile && it.length() > 0 }?.relativeTo(root)?.path

    fun keepSpeakingTake(id: String, turn: Int, reference: String): Boolean {
        if (reference != SPEAKING_DRAFT) return false
        val source = File(root, reference)
        if (!source.isFile || source.length() == 0L) return false
        return try {
            // The previous take remains playable if stopping or moving the new one fails.
            Files.move(source.toPath(), slot(id, turn).toPath(),
                StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            true
        } catch (_: java.io.IOException) {
            false
        }
    }

    /** Takes whose situation is no longer in the course (Unit 4's phone situation was replaced 12/15/2026). */
    fun earlierTakes(currentIds: Set<String>): List<String> =
        (File(root, SPEAKING_TAKES_DIR).listFiles() ?: emptyArray()).asSequence()
            .filter { it.isFile && it.length() > 0 && it.name.endsWith(".m4a") }
            .filter { f -> earlierTakeId(f.name)?.let { it !in currentIds } == true }
            .map { it.relativeTo(root).path }.sorted().toList()

    fun removeEarlierTake(reference: String): Boolean {
        val file = File(root, reference)
        if (file.parentFile?.name != SPEAKING_TAKES_DIR || earlierTakeId(file.name) == null) return false
        return !file.exists() || file.delete()
    }

    fun removeTake(id: String, turn: Int): Boolean = slot(id, turn).let { !it.exists() || it.delete() }
    fun selfCheck(id: String): SpeakingSelf? = SpeakingSelf.entries.getOrNull(prefs.getInt(selfKey(id), -1))
    fun setSelfCheck(id: String, value: SpeakingSelf) { prefs.edit().putInt(selfKey(id), value.ordinal).apply() }
    private fun selfKey(id: String) = "self." + id
    fun inBrief(id: String): Boolean = prefs.getBoolean(briefKey(id), false)
    fun setBrief(id: String, on: Boolean) { prefs.edit().putBoolean(briefKey(id), on).apply() }
    var goal: String
        get() = prefs.getString(GOAL_KEY, null).orEmpty()
        set(value) { prefs.edit().putString(GOAL_KEY, value).apply() }
    private fun dayKey(id: String) = "day." + id
    private fun briefKey(id: String) = "brief." + id
    private companion object {
        const val PREFS_NAME = "speaking_turns"
        const val GOAL_KEY = "goal"
    }
}

@Composable
internal fun V2SpeakingScreen(onBack: () -> Unit, onBrief: () -> Unit) {
    val context = LocalContext.current
    val situations = remember { readSpeaking(context) }
    val store = remember { SpeakingStore(context) }
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    val open = situations.firstOrNull { it.id == openId }
    if (open != null) {
        BackHandler { openId = null }
        V2SpeakingTask(open, store, onDone = {
            store.markDone(open.id, LocalDate.now().toEpochDay())
            refresh += 1
            openId = null
        }, onBack = { openId = null })
        return
    }
    V2Scaffold(title = "Speaking", tab = null, onTab = {}, onBack = onBack) {
        Text(
            "Answer aloud without a script, within $SPEAKING_SECONDS seconds. Then answer again with one detail changed, and ask a " +
                "question back. Record each answer, play it back and compare it with a model answer.",
            modifier = Modifier.semantics { testTag = "v2-speaking-heading" },
        )
        V2SecondaryButton("Tutor brief", onBrief, tag = "v2-speaking-brief")
        if (situations.isEmpty()) {
            Text("The speaking turns could not be opened on this device.")
            return@V2Scaffold
        }
        situations.sortedBy { it.unit }.forEach { s ->
            val status = when {
                refresh < 0 -> ""
                store.inBrief(s.id) -> "In the tutor brief"
                store.lastDay(s.id) != null -> store.selfCheck(s.id)?.status ?: "Viewed"
                else -> "New"
            }
            V2Card(s.situation, "From Unit ${s.unit}. " + s.turns.first().task, status, { openId = s.id }, tag = "v2-speaking-open-${s.id}")
        }
        val engine = LocalLessonAudio.current?.engine
        // Current situations own both their practice takes and their mock-exam takes ("exam-" + id).
        val earlier = remember(refresh) { store.earlierTakes(situations.flatMap { listOf(it.id, examTakeId(it)) }.toSet()) }
        if (earlier.isNotEmpty()) {
            Text("Earlier recordings", style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 12.dp).semantics { heading(); testTag = "v2-speaking-earlier" })
            Text("These answers belong to a speaking situation that is no longer in the course. They stay on this phone " +
                "until you delete them.")
            earlier.forEachIndexed { i, reference ->
                Text("Recording ${i + 1}")
                V2SecondaryButton("Play", { engine?.playRecording(reference) { } }, enabled = engine != null,
                    tag = "v2-speaking-earlier-play")
                V2SecondaryButton("Delete", {
                    store.removeEarlierTake(reference)
                    refresh += 1
                }, tag = "v2-speaking-earlier-delete")
            }
        }
    }
}

@Composable
private fun V2SpeakingTask(situation: SpeakingSituation, store: SpeakingStore, onDone: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val engine = LocalLessonAudio.current?.engine
    var turn by rememberSaveable(situation.id) { mutableIntStateOf(0) }
    val owner = LocalLifecycleOwner.current
    var recording by remember(situation.id, turn) { mutableStateOf(false) }
    var startedAt by remember(situation.id, turn) { mutableStateOf(0L) }
    var interrupted by rememberSaveable(situation.id, turn) { mutableStateOf(false) }
    var secondsLeft by remember(situation.id, turn) { mutableIntStateOf(SPEAKING_SECONDS) }
    // Audit M7: the same timed answer without the microphone.
    var timerEnd by rememberSaveable(situation.id, turn) { mutableStateOf(0L) }
    var permissionPending by remember(situation.id, turn) { mutableStateOf(false) }
    val timing = timerEnd != 0L
    var take by remember(situation.id, turn) { mutableStateOf(store.take(situation.id, turn)) }
    var showModel by rememberSaveable(situation.id, turn) { mutableStateOf(false) }
    var brief by remember(situation.id) { mutableStateOf(store.inBrief(situation.id)) }
    var message by remember(situation.id, turn) { mutableStateOf<String?>(null) }
    val current = situation.turns[turn]
    fun stop() {
        if (!recording) return
        recording = false
        interrupted = false
        val saved = engine?.saveCapture { reference -> store.keepSpeakingTake(situation.id, turn, reference) }
        if (saved != null) take = store.take(situation.id, turn) else message = "The recording could not be saved. Try again."
    }
    fun start() {
        if (!owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) || recording || timerEnd != 0L) return
        interrupted = false
        val started = engine?.startSpeakingCapture() != null
        startedAt = SystemClock.elapsedRealtime()
        interrupted = started
        recording = started
        secondsLeft = SPEAKING_SECONDS
        if (!started) message = "Recording could not start. You can still answer aloud and compare."
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!permissionPending) return@rememberLauncherForActivityResult
        permissionPending = false
        if (granted) start() else message = "Microphone permission is needed to record. You can still answer aloud and compare."
    }
    LaunchedEffect(recording, turn) {
        while (recording) {
            if (engine?.isCapturing() != true) {
                recording = false
                break
            }
            val remaining = SPEAKING_SECONDS * 1000L - (SystemClock.elapsedRealtime() - startedAt)
            if (remaining <= 0L) {
                stop()
                break
            }
            secondsLeft = ((remaining + 999) / 1000).toInt()
            delay(minOf(remaining, 250L))
        }
    }
    LaunchedEffect(timerEnd, turn) {
        while (timerEnd != 0L) {
            val remaining = timerEnd - SystemClock.elapsedRealtime()
            if (remaining !in 1L..SPEAKING_SECONDS * 1000L) {
                timerEnd = 0L
                message = "Time is up. Compare with the model answer."
                break
            }
            secondsLeft = ((remaining + 999) / 1000).toInt()
            delay(minOf(remaining, 250L))
        }
    }
    DisposableEffect(situation.id, turn, owner, engine) {
        fun interrupt() {
            if (recording) {
                recording = false
                engine?.stopCapture(keep = false)
            }
            engine?.stopPlayback()
        }
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) interrupt() }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            interrupt()
        }
    }
    V2Scaffold(title = "Speaking", tab = null, onTab = {}, onBack = onBack) {
        Text(situation.situation, style = MaterialTheme.typography.labelLarge)
        V2Status("Turn ${turn + 1} of ${situation.turns.size}")
        V2ProgressLine(turn + 1, situation.turns.size, Modifier.padding(bottom = 8.dp))
        Text(current.task, style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading(); testTag = "v2-speaking-task" })
        message?.let { V2Status(it) }
        if (interrupted && !recording) V2Status(stringResource(R.string.speaking_interrupted))
        if (recording) {
            Text("Recording: $secondsLeft s left", style = MaterialTheme.typography.titleMedium)
            V2PrimaryButton("Stop", { stop() }, tag = "v2-speaking-stop")
        } else if (timing) {
            Text("Answer aloud: $secondsLeft s left", style = MaterialTheme.typography.titleMedium)
            V2PrimaryButton("I have finished", { timerEnd = 0L }, tag = "v2-speaking-timer-stop")
        } else {
            V2PrimaryButton(if (take == null) "Record my answer" else "Record again", {
                message = null
                engine?.stopPlayback()
                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                if (granted) start() else if (!permissionPending && timerEnd == 0L && !recording) {
                    permissionPending = true
                    permission.launch(Manifest.permission.RECORD_AUDIO)
                }
            }, enabled = engine != null, tag = "v2-speaking-record")
            V2SecondaryButton("Answer aloud with a timer only", timer@{
                if (recording || engine?.isCapturing() == true || timerEnd != 0L) return@timer
                permissionPending = false
                message = null
                engine?.stopPlayback()
                secondsLeft = SPEAKING_SECONDS
                timerEnd = SystemClock.elapsedRealtime() + SPEAKING_SECONDS * 1000L
            }, tag = "v2-speaking-timer")
            take?.let { reference ->
                V2SecondaryButton("Play my answer", { engine?.playRecording(reference) { ok -> if (!ok) message = "This recording stopped or could not play." } }, tag = "v2-speaking-replay")
            }
        }
        if (!recording && !timing) {
            if (!showModel) {
                V2SecondaryButton("Show a model answer", { showModel = true }, tag = "v2-speaking-model")
            } else {
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text("One good answer:", style = MaterialTheme.typography.labelLarge)
                    V2LearnerText(current.model, style = MaterialTheme.typography.titleLarge, russianExample = true)
                    Text("Yours can differ. Check that you said the same things, then try it once more aloud.")
                }
            }
            if (turn < situation.turns.lastIndex) {
                V2PrimaryButton("Next turn", { turn += 1 }, tag = "v2-speaking-next")
            } else {
                if (situation.followUps.isNotEmpty()) {
                    Text("A tutor may ask you next. Answer each one aloud, in a full sentence:",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 12.dp).semantics { heading(); testTag = "v2-speaking-follow-ups" })
                    situation.followUps.forEach { q -> FollowUpLine(q) }
                }
                V2SecondaryButton(if (brief) "In the tutor brief ✓" else "Add to the tutor brief", {
                    brief = !brief
                    store.setBrief(situation.id, brief)
                }, tag = "v2-speaking-add-brief")
                // Codex audit M3: finishing records how it went, so a viewed task is not counted as spoken.
                Text("Did you answer each turn aloud, change one detail and ask back, without looking at the model?",
                    modifier = Modifier.padding(top = 12.dp))
                var self by rememberSaveable(situation.id) { mutableStateOf(store.selfCheck(situation.id)) }
                SpeakingSelf.entries.forEach { option ->
                    V2SecondaryButton(if (self == option) option.label + " ✓" else option.label, {
                        self = option
                        store.setSelfCheck(situation.id, option)
                    }, tag = option.tag)
                }
                V2PrimaryButton("Finish", onDone, tag = "v2-speaking-finish")
            }
        }
    }
}

@Composable
internal fun V2TutorBriefScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val situations = remember { readSpeaking(context) }
    val clips = remember { readListeningClips(context).filterNot { it.held } }
    val store = remember { SpeakingStore(context) }
    val listening = remember { ListeningStore(context).all() }
    val engine = LocalLessonAudio.current?.engine
    var refresh by remember { mutableIntStateOf(0) }
    var goal by rememberSaveable { mutableStateOf(store.goal) }
    DisposableEffect(Unit) { onDispose { engine?.stopPlayback() } }
    V2Scaffold(title = "Tutor brief", tab = null, onTab = {}, onBack = onBack) {
        Text(
            "Bring this to your next tutor session: the situations to practise, your recorded answers to play, and one goal.",
            modifier = Modifier.semantics { testTag = "v2-brief-heading" },
        )
        OutlinedTextField(
            value = goal,
            onValueChange = {
                goal = it
                store.goal = it
            },
            label = { Text("One goal for the session") },
            modifier = Modifier.fillMaxWidth().semantics { testTag = "v2-brief-goal" },
        )
        val chosen = situations.filter { refresh >= 0 && store.inBrief(it.id) }
        Text("Situations to practise", style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 12.dp).semantics { heading() })
        if (chosen.isEmpty()) Text("None yet. Finish a speaking turn and add it to the brief.")
        chosen.forEach { s ->
            Column(Modifier.padding(vertical = 6.dp)) {
                Text(s.situation, style = MaterialTheme.typography.titleSmall)
                s.turns.forEachIndexed { i, t ->
                    Text("${i + 1}. ${t.task}")
                    store.take(s.id, i)?.let { reference ->
                        V2SecondaryButton("Play my answer to turn ${i + 1}", { engine?.playRecording(reference) {} })
                    }
                }
                if (s.followUps.isNotEmpty()) {
                    Text("Ask me:", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 4.dp))
                    s.followUps.forEach { q -> FollowUpLine(q) }
                }
                V2SecondaryButton("Take out of the brief", {
                    store.setBrief(s.id, false)
                    refresh += 1
                })
            }
        }
        val missed = clips.filter { listening[it.id]?.firstRight == false }
        if (missed.isNotEmpty()) {
            Text("Listening you missed the first time", style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 12.dp).semantics { heading() })
            Text("Ask your tutor to say something similar at normal speed and check that you catch it.")
            missed.forEach { clip -> Text("${FastLessons.label(clip.fast)}: ${clip.question}") }
        }
    }
}

@Composable
private fun FollowUpLine(question: FollowUp) {
    Column(Modifier.padding(vertical = 2.dp)) {
        V2LearnerText(question.russian, style = MaterialTheme.typography.bodyLarge, russianExample = true)
        Text(question.english, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (question.stretch) {
            Text("Learn this one as a set phrase; its grammar comes in a later unit.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
