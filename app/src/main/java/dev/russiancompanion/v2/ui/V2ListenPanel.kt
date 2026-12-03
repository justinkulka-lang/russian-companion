package dev.russiancompanion.v2.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.russiancompanion.domain.practice.PracticeAudio
import dev.russiancompanion.v2.audio.LessonAudio
import dev.russiancompanion.v2.audio.V2ClipSession
import dev.russiancompanion.v2.audio.VerifiedLessonClip
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import dev.russiancompanion.v2.curriculum.V2CheckItem
import dev.russiancompanion.v2.curriculum.isDictation

internal val LocalLessonAudio = staticCompositionLocalOf<LessonAudio?> { null }

@Composable
internal fun V2WordListen(
    modelReference: String?,
    stepId: String,
    id: String,
    displayed: String,
    activeWord: String?,
    onSelectWord: (String?) -> Unit,
) {
    val audio = LocalLessonAudio.current ?: return
    val clip = modelReference?.let(audio.clips::verifiedClip) ?: return
    val selected = activeWord == id
    V2SecondaryButton(
        if (selected) "Hide audio controls" else "Listen to $displayed",
        { onSelectWord(if (selected) null else id) },
    )
    // Every clip in this step shares the same player and recorder.
    if (selected) V2ListenPanel(
        clip, audio.engine,
        saveTake = { audio.saveTake(stepId, clip.id, it) },
        latestTake = { audio.latestTake(stepId, clip.id) },
    )
}

/** The prompt plays only its verified recording and never exposes its transcription. */
@Composable
internal fun V2DictationPlayback(item: V2CheckItem): Boolean {
    if (!item.isDictation()) return true
    val audio = LocalLessonAudio.current
    val clip = audio?.clips?.let { clips -> clips.dictation(item)?.let(clips::verifiedClip) }
    if (audio == null || clip == null) {
        V2Status("This recording is unavailable.")
        return false
    }
    val owner = LocalLifecycleOwner.current
    var phase by remember(audio, item.id, clip) { mutableStateOf(PlaybackPhase.IDLE) }
    var heard by remember(audio, item.id, clip) { mutableStateOf(false) }
    var request by remember(audio, item.id, clip) { mutableStateOf(0) }
    DisposableEffect(audio.engine, item.id, clip, owner) {
        fun cancel() {
            if (phase.isBusy) {
                request++
                phase = PlaybackPhase.IDLE
                audio.engine.stopPlayback()
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) cancel()
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            cancel()
        }
    }
    PlaybackStatus(phase)
    V2SecondaryButton("Play recording", {
        val current = ++request
        phase = PlaybackPhase.LOADING
        heard = false
        audio.engine.playVerifiedModel(
            clip.reference, clip.sha256, 1.0f,
            onStarted = { if (current == request) phase = PlaybackPhase.PLAYING },
            onFinished = { success ->
                if (current == request) {
                    heard = success
                    phase = if (success) PlaybackPhase.IDLE else PlaybackPhase.FAILED
                }
            },
        )
    }, enabled = !phase.isBusy)
    return heard
}

private enum class PlaybackPhase {
    IDLE, LOADING, PLAYING, FAILED;

    val isBusy: Boolean get() = this == LOADING || this == PLAYING
}

@Composable
private fun PlaybackStatus(phase: PlaybackPhase) {
    when (phase) {
        PlaybackPhase.IDLE -> Unit
        PlaybackPhase.LOADING -> V2Status("Loading audio")
        PlaybackPhase.PLAYING -> V2Status("Playing audio")
        PlaybackPhase.FAILED -> V2Status("This audio can't play right now")
    }
}

@Composable
internal fun V2ListenPanel(
    clip: VerifiedLessonClip,
    audio: PracticeAudio,
    saveTake: (String) -> Boolean,
    latestTake: () -> String?,
    allowLoop: Boolean = false,
) {
    val save = androidx.compose.runtime.rememberUpdatedState(saveTake)
    val session = remember(audio, clip) { V2ClipSession(audio, clip.reference, { save.value(it) }, clip.sha256) }
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var capturing by remember(session) { mutableStateOf(false) }
    var takeReady by remember(session) { mutableStateOf(false) }
    var permissionPending by remember(session) { mutableStateOf(false) }
    var active by remember(session, owner) { mutableStateOf(owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) }
    var message by remember(session) { mutableStateOf<String?>(null) }
    var phase by remember(session) { mutableStateOf(PlaybackPhase.IDLE) }
    var recordingSequence by remember(session) { mutableStateOf(0) }
    var playbackSequence by remember(session) { mutableStateOf(0) }
    var looping by remember(session) { mutableStateOf(false) }
    LaunchedEffect(session, active) {
        if (active) {
            val sequence = recordingSequence
            val saved = withContext(Dispatchers.IO) { runCatching(latestTake).getOrNull() }
            if (saved != null && sequence == recordingSequence && !capturing) {
                session.restoreTake(saved)
                takeReady = true
            }
        }
    }
    fun play(
        onFinished: (Boolean) -> Unit = {},
        start: (() -> Unit, (Boolean) -> Unit) -> Unit,
    ) {
        val request = ++playbackSequence
        phase = PlaybackPhase.LOADING
        start(
            { if (request == playbackSequence) phase = PlaybackPhase.PLAYING },
            { success ->
                if (request == playbackSequence) {
                    if (!success) looping = false
                    phase = if (success) PlaybackPhase.IDLE else PlaybackPhase.FAILED
                    onFinished(success)
                }
            },
        )
    }
    LaunchedEffect(session, active, looping) {
        if (!active || !looping) return@LaunchedEffect
        while (looping) {
            val result = CompletableDeferred<Boolean>()
            play(onFinished = { result.complete(it) }) { started, finished ->
                session.play(1.0f, started, finished)
            }
            if (!result.await()) break
            delay(300)
        }
    }
    fun startRecording() {
        recordingSequence++
        takeReady = false
        capturing = session.recordStart()
        message = if (capturing) null else "Recording could not start. Try again."
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (permissionPending) {
            permissionPending = false
            if (granted && active) startRecording()
            else if (!granted) message = "Microphone permission is needed to record. Listening still works."
        }
    }
    DisposableEffect(session, owner) {
        fun release() {
            if (capturing) message = "Recording stopped. No take was saved."
            active = false
            looping = false
            playbackSequence++
            phase = PlaybackPhase.IDLE
            permissionPending = false
            session.release()
            capturing = false
            takeReady = false
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> active = true
                Lifecycle.Event.ON_STOP, Lifecycle.Event.ON_DESTROY -> release()
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            release()
        }
    }
    message?.let { V2Status(it) }
    PlaybackStatus(phase)
    val canPlay = active && !capturing && !phase.isBusy && !looping
    V2SecondaryButton("Play model", { play { started, finished -> session.play(1.0f, started, finished) } },
        enabled = canPlay, tag = "v2-play-model")
    V2SecondaryButton("Play slowly", { play { started, finished -> session.play(0.75f, started, finished) } },
        enabled = canPlay, tag = "v2-play-slowly")
    if (allowLoop) {
        V2SecondaryButton(
            if (looping) "Stop loop" else "Loop phrase",
            {
                if (looping) {
                    looping = false
                    playbackSequence++
                    audio.stopPlayback()
                    phase = PlaybackPhase.IDLE
                } else {
                    looping = true
                    phase = PlaybackPhase.IDLE
                }
            },
            enabled = looping || canPlay,
        )
    }
    if (!capturing) {
        V2SecondaryButton(
            if (allowLoop && takeReady) "Record another take" else "Record",
            {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    startRecording()
                } else {
                    permissionPending = true
                    permission.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            enabled = canPlay && !permissionPending,
            tag = "v2-record",
        )
    } else {
        V2SecondaryButton(
            "Stop recording",
            {
                // A lookup started on resume may have read the previous take.
                recordingSequence++
                val kept = session.recordStop()
                capturing = false
                takeReady = kept != null
                message = if (takeReady) null else "No recording was saved. Try again."
            },
            tag = "v2-stop-recording",
        )
    }
    if (takeReady) {
        V2SecondaryButton("Replay take", { play { started, finished -> started(); session.replay(finished) } },
            enabled = canPlay, tag = "v2-replay-take")
        V2SecondaryButton("Hear model, then take", { play { started, finished -> session.compare(onStarted = started, onFinished = finished) } },
            enabled = canPlay, tag = "v2-compare-take")
    }
}
