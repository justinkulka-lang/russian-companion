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
    val setPhrases: List<Pair<String, String>> = emptyList(),
    val simpler: String = String(),
    val seconds: Int = SPEAKING_SECONDS,
)

/**
 * Codex audit M3: the weekly two-minute retell, recorded like a turn but with no model answer. The surprise question comes
 * from the tutor, not the app.
 */
internal val WEEKLY_RETELL = SpeakingSituation(
    id = "retell",
    unit = 0,
    situation = "Weekly two-minute retell",
    turns = listOf(SpeakingTurn("Retell this week's FAST dialogue from memory: who is there, where, what they want and what was said.", String())),
    seconds = 120,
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
        // Columns 11-12 (Codex audit, Sequence sheet): set phrases learned whole, and a simpler first answer.
        val sets = c.getOrNull(10).orEmpty().split('|').mapNotNull { q ->
            val ru = q.substringBefore('=', String()).trim()
            val en = q.substringAfter('=', String()).trim()
            if (ru.isEmpty() || en.isEmpty()) null else ru to en
        }
        SpeakingSituation(c[0], unit, c[2], listOf(SpeakingTurn(c[3], c[4]), SpeakingTurn(c[5], c[6]), SpeakingTurn(c[7], c[8])), followUps,
            sets, c.getOrNull(11).orEmpty().trim())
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
internal fun V2SpeakingScreen(onBack: () -> Unit, onBrief: () -> Unit, currentUnit: Int = 0) {
    val context = LocalContext.current
    val situations = remember { readSpeaking(context) }
    val store = remember { SpeakingStore(context) }
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    val open = (situations + WEEKLY_RETELL).firstOrNull { it.id == openId }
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
        fun status(s: SpeakingSituation) = when {
            refresh < 0 -> ""
            store.inBrief(s.id) -> "In the tutor brief"
            store.lastDay(s.id) != null -> store.selfCheck(s.id)?.status ?: "Viewed"
            else -> "New"
        }
        // Screens sheet: open with the suggested turn, then the weekly retell, then the rest grouped by unit.
        val suggested = suggestedSituation(situations, currentUnit) { store.lastDay(it.id) != null }
        if (suggested != null) {
            Text("Suggested now", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp).semantics { heading() })
            V2Card(suggested.situation, "From Unit ${suggested.unit}. " + suggested.turns.first().task, status(suggested),
                { openId = suggested.id }, tag = "v2-speaking-suggested")
        }
        val retellDay = remember(refresh) { store.lastDay(WEEKLY_RETELL.id) }
        V2Card(WEEKLY_RETELL.situation, "Once a week, two minutes aloud. Then ask your tutor one question you did not prepare.",
            retellDay?.let { "Last done ${planDay(it)}" } ?: "New", { openId = WEEKLY_RETELL.id }, tag = "v2-speaking-open-retell")
        situations.sortedBy { it.unit }.groupBy { it.unit }.forEach { (unit, group) ->
            Text("Unit $unit", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp).semantics { heading() })
            group.forEach { s ->
                V2Card(s.situation, s.turns.first().task, status(s), { openId = s.id }, tag = "v2-speaking-open-${s.id}")
            }
        }
        val engine = LocalLessonAudio.current?.engine
        // Current situations own both their practice takes and their mock-exam takes ("exam-" + id).
        val earlier = remember(refresh) { store.earlierTakes(situations.flatMap { listOf(it.id, examTakeId(it)) }.toSet() + WEEKLY_RETELL.id) }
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

/** The first situation up to the current unit that has not been done, else the newest one up to it. */
internal fun suggestedSituation(situations: List<SpeakingSituation>, currentUnit: Int, done: (SpeakingSituation) -> Boolean): SpeakingSituation? {
    if (currentUnit <= 0) return null
    val reached = situations.filter { it.unit <= currentUnit }.sortedBy { it.unit }
    return reached.firstOrNull { !done(it) } ?: reached.lastOrNull()
}

/** One tutor question picked by the day, so it changes from day to day but not when the screen turns. */
internal fun surpriseFollowUp(situation: SpeakingSituation, day: Long): Int =
    if (situation.followUps.isEmpty()) 0 else Math.floorMod(day + situation.id.hashCode(), situation.followUps.size.toLong()).toInt()

@Composable
private fun V2SpeakingTask(situation: SpeakingSituation, store: SpeakingStore, onDone: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val engine = LocalLessonAudio.current?.engine
    var turn by rememberSaveable(situation.id) { mutableIntStateOf(0) }
    val owner = LocalLifecycleOwner.current
    var recording by remember(situation.id, turn) { mutableStateOf(false) }
    var startedAt by remember(situation.id, turn) { mutableStateOf(0L) }
    var interrupted by rememberSaveable(situation.id, turn) { mutableStateOf(false) }
    var secondsLeft by remember(situation.id, turn) { mutableIntStateOf(situation.seconds) }
    // Audit M7: the same timed answer without the microphone.
    var timerEnd by rememberSaveable(situation.id, turn) { mutableStateOf(0L) }
    var permissionPending by remember(situation.id, turn) { mutableStateOf(false) }
    val timing = timerEnd != 0L
    var take by remember(situation.id, turn) { mutableStateOf(store.take(situation.id, turn)) }
    var showModel by rememberSaveable(situation.id, turn) { mutableStateOf(false) }
    // Screens sheet and audit M3: speak first; the model opens after an attempt, or by a separate skip.
    var attempted by rememberSaveable(situation.id, turn) { mutableStateOf(store.take(situation.id, turn) != null) }
    var showSimpler by rememberSaveable(situation.id) { mutableStateOf(false) }
    var showAllFollowUps by rememberSaveable(situation.id) { mutableStateOf(false) }
    var brief by remember(situation.id) { mutableStateOf(store.inBrief(situation.id)) }
    var message by remember(situation.id, turn) { mutableStateOf<String?>(null) }
    val current = situation.turns[turn]
    fun stop() {
        if (!recording) return
        recording = false
        interrupted = false
        val saved = engine?.saveCapture { reference -> store.keepSpeakingTake(situation.id, turn, reference) }
        if (saved != null) {
            take = store.take(situation.id, turn)
            attempted = true
        } else message = "The recording could not be saved. Try again."
    }
    fun start() {
        if (!owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) || recording || timerEnd != 0L) return
        interrupted = false
        val started = engine?.startSpeakingCapture() != null
        startedAt = SystemClock.elapsedRealtime()
        interrupted = started
        recording = started
        secondsLeft = situation.seconds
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
            val remaining = situation.seconds * 1000L - (SystemClock.elapsedRealtime() - startedAt)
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
            if (remaining !in 1L..situation.seconds * 1000L) {
                timerEnd = 0L
                attempted = true
                message = if (situation.turns[turn].model.isBlank()) "Time is up." else "Time is up. Compare with the model answer."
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
        if (turn == 0 && situation.setPhrases.isNotEmpty() && !recording && !timing) {
            Text("Set phrases here. Learn them whole; a later unit explains their grammar:", style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 4.dp).semantics { testTag = "v2-speaking-set-phrases" })
            situation.setPhrases.forEach { (ru, en) ->
                V2LearnerText(ru, style = MaterialTheme.typography.bodyLarge, russianExample = true)
                Text(en, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (situation.simpler.isNotBlank()) {
                if (!showSimpler) V2SecondaryButton("Too hard? A simpler first answer", { showSimpler = true }, tag = "v2-speaking-simpler")
                else V2LearnerText("Simpler: " + situation.simpler, style = MaterialTheme.typography.bodyLarge, russianExample = true)
            }
        }
        if (interrupted && !recording) V2Status(stringResource(R.string.speaking_interrupted))
        if (recording) {
            Text("Recording: $secondsLeft s left", style = MaterialTheme.typography.titleMedium)
            V2PrimaryButton("Stop", { stop() }, tag = "v2-speaking-stop")
        } else if (timing) {
            Text("Answer aloud: $secondsLeft s left", style = MaterialTheme.typography.titleMedium)
            V2PrimaryButton("I have finished", { timerEnd = 0L; attempted = true }, tag = "v2-speaking-timer-stop")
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
                secondsLeft = situation.seconds
                timerEnd = SystemClock.elapsedRealtime() + situation.seconds * 1000L
            }, tag = "v2-speaking-timer")
            take?.let { reference ->
                V2SecondaryButton("Play my answer", { engine?.playRecording(reference) { ok -> if (!ok) message = "This recording stopped or could not play." } }, tag = "v2-speaking-replay")
            }
        }
        if (!recording && !timing) {
            if (current.model.isBlank()) {
                if (attempted) Text("Play it back. Did you say who, where, what they wanted and what was said?")
            } else if (!showModel) {
                V2SecondaryButton(if (attempted) "Show a model answer" else "Skip: show the model without answering", { showModel = true },
                    tag = "v2-speaking-model")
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
                    // Screens sheet: one surprise question first; the full list opens on request.
                    Text("A surprise question. Answer it aloud, in a full sentence:",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 12.dp).semantics { heading(); testTag = "v2-speaking-follow-ups" })
                    val surprise = remember(situation.id) { surpriseFollowUp(situation, LocalDate.now().toEpochDay()) }
                    FollowUpLine(situation.followUps[surprise])
                    if (situation.followUps.size > 1) {
                        if (!showAllFollowUps) V2SecondaryButton("Every question a tutor may ask", { showAllFollowUps = true }, tag = "v2-speaking-all-follow-ups")
                        else situation.followUps.forEachIndexed { i, q -> if (i != surprise) FollowUpLine(q) }
                    }
                }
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
                // Screens sheet: the tutor choice sits in the summary, after the self-check.
                V2SecondaryButton(if (brief) "In the tutor brief ✓" else "Add to the tutor brief", {
                    brief = !brief
                    store.setBrief(situation.id, brief)
                }, tag = "v2-speaking-add-brief")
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
        var showRest by rememberSaveable { mutableStateOf(false) }
        Text("Situation to practise", style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 12.dp).semantics { heading() })
        if (chosen.isEmpty()) Text("None yet. Finish a speaking turn and add it to the brief.")
        // Screens sheet: one situation and one question lead; the rest of the brief opens on request.
        chosen.forEachIndexed { index, s ->
            if (index > 0 && !showRest) return@forEachIndexed
            if (index == 1) Text("Also in the brief", style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 12.dp).semantics { heading() })
            Column(Modifier.padding(vertical = 6.dp).semantics { testTag = "v2-brief-situation-$index" }) {
                Text(s.situation, style = MaterialTheme.typography.titleSmall)
                s.turns.forEachIndexed { i, t ->
                    Text("${i + 1}. ${t.task}")
                    store.take(s.id, i)?.let { reference ->
                        V2SecondaryButton("Play my answer to turn ${i + 1}", { engine?.playRecording(reference) {} })
                    }
                }
                if (s.followUps.isNotEmpty()) {
                    Text("Ask me this:", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 4.dp))
                    FollowUpLine(s.followUps[surpriseFollowUp(s, java.time.LocalDate.now().toEpochDay())])
                }
                V2SecondaryButton("Take out of the brief", {
                    store.setBrief(s.id, false)
                    refresh += 1
                })
            }
        }
        val missed = clips.filter { listening[it.id]?.firstRight == false }
        val more = (chosen.size - 1).coerceAtLeast(0) + missed.size
        if (more > 0) {
            V2SecondaryButton(if (showRest) "Hide the rest of the brief" else "The rest of the brief ($more more)",
                { showRest = !showRest }, tag = "v2-brief-show-rest")
        }
        if (showRest && missed.isNotEmpty()) {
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
