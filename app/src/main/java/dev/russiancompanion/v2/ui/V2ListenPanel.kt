package dev.russiancompanion.v2.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.text
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.russiancompanion.R
import dev.russiancompanion.domain.practice.PracticeAudio
import dev.russiancompanion.v2.audio.LessonAudio
import dev.russiancompanion.v2.audio.V2ClipSession
import dev.russiancompanion.v2.audio.VerifiedLessonClip
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import dev.russiancompanion.v2.curriculum.V2CheckItem
import dev.russiancompanion.v2.curriculum.isDictation

internal val LocalLessonAudio = staticCompositionLocalOf<LessonAudio?> { null }

/** Stop the shared player when a word or test question leaves the screen. */
@Composable
internal fun rememberWordPlayback(key: Any?): (String, (Boolean) -> Unit) -> Unit {
    val audio = LocalLessonAudio.current
    val owner = LocalLifecycleOwner.current
    DisposableEffect(audio, owner, key) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) audio?.engine?.stopPlayback()
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            audio?.engine?.stopPlayback()
        }
    }
    return { path, finished ->
        val clip = audio?.clips?.verifiedClip(path)
        when {
            audio == null -> finished(false)
            clip != null -> audio.engine.playVerifiedModel(clip.reference, clip.sha256, 1.0f, {}, finished)
            // Owner decision 12/11/2026: bundled recordings outside the listen-check registry also play.
            else -> audio.engine.playModel(path, 1.0f, finished)
        }
    }
}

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
        spokenTarget = displayed,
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
    V2AudioButton("Play recording", playing = phase == PlaybackPhase.PLAYING, onClick = {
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
            onInterrupted = { if (current == request) phase = PlaybackPhase.IDLE },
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
private fun V2AudioButton(
    text: String, playing: Boolean, onClick: () -> Unit, enabled: Boolean, tag: String? = null,
    spokenTarget: String? = null,
) {
    val playbackState = stringResource(if (playing) R.string.audio_state_playing else R.string.audio_state_stopped)
    val spokenLabel = spokenTarget?.takeIf { it.isNotBlank() }?.let {
        curriculumSpeechText(stringResource(R.string.audio_target_description, text, it))
    }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics {
            stateDescription = playbackState
            if (spokenLabel == null) contentDescription = text else this.text = spokenLabel
            if (tag != null) testTag = tag
        },
    ) {
        val color = LocalContentColor.current
        Canvas(Modifier.size(16.dp)) {
            if (playing) {
                drawRect(color, Offset(size.width * .16f, size.height * .35f), Size(size.width * .16f, size.height * .3f))
                drawRect(color, Offset(size.width * .42f, size.height * .15f), Size(size.width * .16f, size.height * .7f))
                drawRect(color, Offset(size.width * .68f, size.height * .28f), Size(size.width * .16f, size.height * .44f))
            } else {
                drawPath(Path().apply {
                    moveTo(size.width * .28f, size.height * .15f)
                    lineTo(size.width * .82f, size.height * .5f)
                    lineTo(size.width * .28f, size.height * .85f)
                    close()
                }, color)
            }
        }
        Spacer(Modifier.width(8.dp))
        V2LearnerText(text, modifier = if (spokenLabel == null) Modifier else Modifier.clearAndSetSemantics {})
        if (playing) {
            Spacer(Modifier.width(8.dp))
            CircularProgressIndicator(Modifier.size(16.dp), color = color, strokeWidth = 2.dp)
        }
    }
}

private enum class ListenAction { MODEL, SLOW, LOOP, REPLAY, COMPARE }

@Composable
internal fun V2ListenPanel(
    clip: VerifiedLessonClip,
    audio: PracticeAudio,
    saveTake: (String) -> Boolean,
    latestTake: () -> String?,
    allowLoop: Boolean = false,
    spokenTarget: String? = null,
) {
    val save = androidx.compose.runtime.rememberUpdatedState(saveTake)
    val session = remember(audio, clip) { V2ClipSession(audio, clip.reference, { save.value(it) }, clip.sha256) }
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var capturing by remember(session) { mutableStateOf(false) }
    var saving by remember(session) { mutableStateOf(false) }
    var takeReady by remember(session) { mutableStateOf(false) }
    var permissionPending by remember(session) { mutableStateOf(false) }
    var active by remember(session, owner) { mutableStateOf(owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) }
    var message by remember(session) { mutableStateOf<String?>(null) }
    var phase by remember(session) { mutableStateOf(PlaybackPhase.IDLE) }
    var recordingSequence by remember(session) { mutableStateOf(0) }
    var playbackSequence by remember(session) { mutableStateOf(0) }
    var playingAction by remember(session) { mutableStateOf<ListenAction?>(null) }
    var looping by remember(session) { mutableStateOf(false) }
    LaunchedEffect(session, active) {
        if (active) {
            val sequence = recordingSequence
            val saved = withContext(Dispatchers.IO) { runCatching(latestTake).getOrNull() }
            if (saved != null && sequence == recordingSequence && !capturing && !saving) {
                session.restoreTake(saved)
                takeReady = true
            }
        }
    }
    fun play(
        action: ListenAction,
        onFinished: (Boolean) -> Unit = {},
        start: (() -> Unit, (Boolean) -> Unit, () -> Unit) -> Unit,
    ) {
        val request = ++playbackSequence
        playingAction = action
        phase = PlaybackPhase.LOADING
        fun finish(success: Boolean, next: PlaybackPhase) {
            if (request != playbackSequence) return
            if (!success) looping = false
            playingAction = null
            phase = next
            onFinished(success)
        }
        start(
            { if (request == playbackSequence) phase = PlaybackPhase.PLAYING },
            { success -> finish(success, if (success) PlaybackPhase.IDLE else PlaybackPhase.FAILED) },
            { finish(false, PlaybackPhase.IDLE) },
        )
    }
    LaunchedEffect(session, active, looping) {
        if (!active || !looping) return@LaunchedEffect
        while (looping) {
            val result = CompletableDeferred<Boolean>()
            play(ListenAction.LOOP, onFinished = { result.complete(it) }) { started, finished, interrupted ->
                session.play(1.0f, started, finished, interrupted)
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
        fun release(background: Boolean) {
            if (capturing) message = "Recording stopped. No take was saved."
            active = false
            looping = false
            playbackSequence++
            phase = PlaybackPhase.IDLE
            permissionPending = false
            session.release(background)
            capturing = false
            takeReady = false
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> active = true
                Lifecycle.Event.ON_STOP, Lifecycle.Event.ON_DESTROY -> release(background = true)
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            release(background = false)
        }
    }
    message?.let { V2Status(it) }
    if (saving) V2Status(stringResource(R.string.audio_saving_take))
    val savedMessage = stringResource(R.string.audio_take_saved)
    PlaybackStatus(phase)
    val canPlay = active && !capturing && !saving && !phase.isBusy && !looping
    fun playing(action: ListenAction) = phase == PlaybackPhase.PLAYING && playingAction == action
    V2AudioButton("Play model", playing(ListenAction.MODEL), {
        play(ListenAction.MODEL) { started, finished, interrupted -> session.play(1.0f, started, finished, interrupted) }
    }, enabled = canPlay, tag = "v2-play-model", spokenTarget = spokenTarget)
    V2AudioButton("Play slowly", playing(ListenAction.SLOW), {
        play(ListenAction.SLOW) { started, finished, interrupted -> session.play(0.75f, started, finished, interrupted) }
    }, enabled = canPlay, tag = "v2-play-slowly", spokenTarget = spokenTarget)
    if (allowLoop) {
        V2AudioButton(
            if (looping) "Stop loop" else "Loop phrase",
            playing(ListenAction.LOOP),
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
            spokenTarget = spokenTarget,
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
                if (saving) return@V2SecondaryButton
                // A lookup started on resume may have read the previous take.
                recordingSequence++
                val finish = audio.prepareCaptureSave(saveTake)
                capturing = false
                saving = true
                scope.launch(start = CoroutineStart.UNDISPATCHED) {
                    // A stopped take must finish saving even if this panel closes.
                    val kept = withContext(Dispatchers.IO + NonCancellable) { runCatching(finish).getOrNull() }
                    saving = false
                    message = if (kept != null) savedMessage else "No recording was saved. Try again."
                    if (active) {
                        session.restoreTake(kept)
                        takeReady = kept != null
                    }
                }
            },
            tag = "v2-stop-recording",
        )
    }
    if (takeReady) {
        V2AudioButton("Replay take", playing(ListenAction.REPLAY), {
            play(ListenAction.REPLAY) { started, finished, interrupted -> session.replay(onStarted = started, onFinished = finished, onInterrupted = interrupted) }
        }, enabled = canPlay, tag = "v2-replay-take", spokenTarget = spokenTarget)
        V2AudioButton("Hear model, then take", playing(ListenAction.COMPARE), {
            play(ListenAction.COMPARE) { started, finished, interrupted ->
                session.compare(onStarted = started, onFinished = finished, onInterrupted = interrupted)
            }
        }, enabled = canPlay, tag = "v2-compare-take", spokenTarget = spokenTarget)
    }
}
