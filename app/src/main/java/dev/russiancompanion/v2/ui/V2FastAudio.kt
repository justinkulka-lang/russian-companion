package dev.russiancompanion.v2.ui

import android.content.Context
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.layout.heightIn
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.foundation.clickable
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.russiancompanion.R
import kotlinx.coroutines.delay

/**
 * FAST recordings (owner's FSI FAST albums 1-10, 12/12/2026): one Ogg file per album track under assets/fast-audio,
 * listed in assets/fast-audio/tracks.tsv.
 */
internal data class FastTrack(val fast: Int, val track: String, val path: String, val seconds: Int, val note: String) {
    val label: String get() = if (track.startsWith("S")) "Supplement ${track.drop(1).trimStart('0')}" else "Track ${track.trimStart('0')}"
    val length: String get() = "%d:%02d".format(seconds / 60, seconds % 60)
}

internal const val FAST_TRACKS_PATH = "fast-audio/tracks.tsv"

internal fun parseFastTracks(text: String): List<FastTrack> = text.lineSequence()
    .filter { it.isNotBlank() && !it.startsWith("#") }
    .mapNotNull { line ->
        val cells = line.split('\t')
        val fast = cells.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
        if (fast !in FastLessons.titles) return@mapNotNull null
        val seconds = cells.getOrNull(3)?.toIntOrNull() ?: return@mapNotNull null
        FastTrack(fast, cells[1], "fast-audio/" + cells[2], seconds, cells.getOrElse(4) { String() }.trim())
    }.toList()

internal fun readFastTracks(context: Context): List<FastTrack> = try {
    context.assets.open(FAST_TRACKS_PATH).bufferedReader(Charsets.UTF_8).use { parseFastTracks(it.readText()) }
} catch (_: java.io.IOException) {
    emptyList()
}

/** Where the track's material is: the page note from the album, or "continues" for a track without one. */
internal fun fastTrackNote(track: FastTrack): String = when {
    track.note.startsWith("Supplement") -> "Extra practice recorded with the lesson"
    track.note.isNotBlank() -> "Your FAST pages: ${track.note}"
    else -> "Continues from the track before"
}

/** A delayed interruption from the previous play of the same file must not clear the new Stop button. */
internal class FastPlayback {
    var playing by mutableStateOf<String?>(null)
        private set
    var failed by mutableStateOf<String?>(null)
        private set
    private var generation = 0L

    fun start(path: String, onCompleted: () -> Unit = {}): (Boolean) -> Unit {
        val request = ++generation
        playing = path
        failed = null
        return { ok ->
            if (generation == request) {
                playing = null
                if (!ok) failed = path else onCompleted()
            }
        }
    }

    fun stop() {
        generation++
        playing = null
    }
}

/** One FAST line heard in a track, with approximate timing (personal/align_fast_follow.py). */
internal data class FollowLine(val track: String, val startMs: Int, val endMs: Int, val russian: String, val english: String)

internal const val FAST_FOLLOW_PATH = "fast-audio/follow.tsv"
internal const val SKIP_MS = 10_000

internal fun parseFollowLines(text: String): List<FollowLine> = text.lineSequence()
    .filter { it.isNotBlank() && !it.startsWith("#") }
    .mapNotNull { line ->
        val c = line.split('\t')
        val start = c.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
        val end = c.getOrNull(2)?.toIntOrNull() ?: return@mapNotNull null
        if (end <= start || c.size < 4) return@mapNotNull null
        FollowLine(c[0], start, end, c[3], c.getOrElse(4) { String() }.trim())
    }.toList()

internal fun readFollowLines(context: Context): List<FollowLine> = try {
    context.assets.open(FAST_FOLLOW_PATH).bufferedReader(Charsets.UTF_8).use { parseFollowLines(it.readText()) }
} catch (_: java.io.IOException) {
    emptyList()
}

/** The line being heard at [positionMs]: the last line that has started, until 1.5 s after it ends. -1 for none. */
internal fun currentFollowLine(lines: List<FollowLine>, positionMs: Int): Int {
    if (positionMs < 0) return -1
    val i = lines.indexOfLast { it.startMs <= positionMs }
    // Audit M10: a short tail only, so a line does not stay lit far into the pause after it.
    return if (i >= 0 && positionMs <= lines[i].endMs + FOLLOW_TAIL_MS) i else -1
}

internal const val FOLLOW_TAIL_MS = 400

internal fun clock(ms: Int): String = (ms.coerceAtLeast(0) / 1000).let { "%d:%02d".format(it / 60, it % 60) }

/** A loop between two marks, or one line. Start and end in milliseconds. */
internal data class LoopRange(val startMs: Int, val endMs: Int)

@Composable
internal fun V2FastAudioScreen(fastNumber: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val tracks = remember(fastNumber) { readFastTracks(context).filter { it.fast == fastNumber } }
    val follow = remember(fastNumber) { readFollowLines(context).groupBy { it.track } }
    val engine = LocalLessonAudio.current?.engine
    // Share the lesson player and its stop-on-leave and background handling.
    rememberWordPlayback("fast-audio-$fastNumber")
    val playback = remember(engine, fastNumber) { FastPlayback() }
    var slow by rememberSaveable { mutableStateOf(false) }
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    var position by rememberSaveable { mutableIntStateOf(-1) }
    var markA by rememberSaveable { mutableIntStateOf(-1) }
    var loop by remember { mutableStateOf<LoopRange?>(null) }
    var loopLine by remember { mutableIntStateOf(-1) }
    LaunchedEffect(playback.playing) {
        while (playback.playing != null) {
            engine?.playbackPositionMs()?.takeIf { it >= 0 }?.let { position = it }
            delay(200)
        }
    }
    fun play(track: FastTrack, fromMs: Int, toMs: Int = 0) {
        if (open != track.path) markA = -1
        val finish = playback.start(track.path) {
            // Only the current generation may restart, even if a completion was already queued.
            val again = loop
            if (again != null && open == track.path) play(track, again.startMs, again.endMs)
            else position = 0
        }
        open = track.path
        position = fromMs
        if (engine == null) {
            finish(false)
            return
        }
        engine.playModelRange(track.path, if (slow) 0.75f else 1.0f, fromMs, toMs, finish)
    }
    fun stop() {
        loop = null
        loopLine = -1
        playback.stop()
        engine?.stopPlayback()
    }
    LaunchedEffect(playback.failed) {
        if (playback.failed != null) {
            loop = null
            loopLine = -1
        }
    }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner, playback) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) stop() }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            stop()
        }
    }
    V2Scaffold(title = "FAST $fastNumber recordings", tab = null, onTab = {}, onBack = onBack) {
        Text(FastLessons.label(fastNumber), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
        Text(stringResource(R.string.fast_audio_help), modifier = Modifier.semantics { testTag = "v2-fast-audio-help" })
        Spacer(Modifier.height(8.dp))
        V2SecondaryButton(if (slow) "Speed: slower (0.75×)" else "Speed: normal", { slow = !slow }, enabled = playback.playing == null, tag = "v2-fast-audio-speed")
        if (tracks.isEmpty()) {
            Text("No recordings are bundled for this lesson.")
            return@V2Scaffold
        }
        tracks.forEach { track ->
            val lines = follow[track.path.substringAfterLast('/')].orEmpty()
            val isOpen = open == track.path
            Column(Modifier.padding(vertical = 6.dp)) {
                Text("${track.label} · ${track.length}" + (FastLessons.binderLesson(track.fast, track.track)?.let { " · Unit $it" } ?: ""),
                    style = MaterialTheme.typography.titleMedium)
                if (track.note.isNotBlank() || track != tracks.first()) V2Status(fastTrackNote(track))
                if (playback.playing == track.path) {
                    V2PrimaryButton(stringResource(R.string.fast_audio_stop, track.label), { stop() }, tag = "v2-fast-audio-stop-${track.track}")
                } else {
                    V2SecondaryButton(stringResource(R.string.fast_audio_play, track.label), {
                        loop = null
                        loopLine = -1
                        play(track, if (isOpen && position > 0) position else 0)
                    }, tag = "v2-fast-audio-play-${track.track}")
                }
                if (playback.failed == track.path) Text("This recording stopped or could not play.")
                if (!isOpen) {
                    V2SecondaryButton(if (lines.isEmpty()) "Controls" else "Controls and text", { stop(); markA = -1; open = track.path; position = 0 },
                        tag = "v2-fast-audio-open-${track.track}")
                    return@Column
                }
                V2Status("${clock(position)} of ${track.length}" + (loop?.let { " · looping ${clock(it.startMs)} to ${clock(it.endMs)}" } ?: ""))
                V2SecondaryButton("Back 10 s", { loop = null; loopLine = -1; play(track, (position - SKIP_MS).coerceAtLeast(0)) }, tag = "v2-fast-audio-back")
                V2SecondaryButton("Forward 10 s", {
                    loop = null
                    loopLine = -1
                    play(track, (position + SKIP_MS).coerceAtMost(track.seconds * 1000 - 1000).coerceAtLeast(0))
                }, tag = "v2-fast-audio-forward")
                if (markA < 0) {
                    V2SecondaryButton("Loop: mark the start here", { markA = position.coerceAtLeast(0) }, enabled = position >= 0,
                        tag = "v2-fast-audio-mark-a")
                } else {
                    V2SecondaryButton("Loop: mark the end here (from ${clock(markA)})", {
                        val range = LoopRange(minOf(markA, position), maxOf(markA, position))
                        markA = -1
                        if (range.endMs - range.startMs >= 1000) {
                            loop = range
                            loopLine = -1
                            play(track, range.startMs, range.endMs)
                        }
                    }, tag = "v2-fast-audio-mark-b")
                }
                if (loop != null) V2SecondaryButton("Stop the loop", { stop() }, tag = "v2-fast-audio-loop-off")
                if (lines.isNotEmpty()) {
                    Text("Follow along. Tap a line to start there; the timing is approximate.",
                        style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp))
                    val now = if (playback.playing == track.path) currentFollowLine(lines, position) else -1
                    // Audit M10: keep the line being heard on screen in a long track.
                    val requesters = remember(lines) { lines.map { BringIntoViewRequester() } }
                    LaunchedEffect(now) { if (now >= 0) requesters[now].bringIntoView() }
                    lines.forEachIndexed { i, line ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .bringIntoViewRequester(requesters[i])
                                .heightIn(min = 48.dp)
                                .clickable { loop = null; loopLine = -1; play(track, (line.startMs - 300).coerceAtLeast(0)) }
                                .padding(vertical = 4.dp)
                                .semantics { testTag = "v2-fast-audio-line-$i" },
                        ) {
                            V2LearnerText(line.russian, russianExample = true,
                                style = if (i == now) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
                                color = if (i == now) MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Unspecified)
                            if (line.english.isNotEmpty()) {
                                Text(line.english, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (i == now || i == loopLine) {
                                V2SecondaryButton(if (i == loopLine) "Repeating this line" else "Repeat this line", {
                                    val range = LoopRange((line.startMs - 300).coerceAtLeast(0), line.endMs + 300)
                                    loop = range
                                    loopLine = i
                                    play(track, range.startMs, range.endMs)
                                }, tag = "v2-fast-audio-repeat-$i")
                            }
                        }
                    }
                }
            }
        }
    }
}
