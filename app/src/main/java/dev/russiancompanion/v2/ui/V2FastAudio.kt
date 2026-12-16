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

/**
 * Codex audit H4: a part of an album track that the binder gives to one unit (21 = test prep week 1). [endMs] 0 means the
 * end of the track. Built by personal/build_listening.py from personal/src/fast-slices.tsv.
 */
internal data class FastSlice(val fast: Int, val track: String, val unit: Int, val startMs: Int, val endMs: Int, val label: String) {
    val key: String get() = "$fast-$track-$unit-$startMs"
}

internal const val FAST_SLICES_PATH = "fast-audio/slices.tsv"

internal fun parseFastSlices(text: String): List<FastSlice> = text.lineSequence()
    .filter { it.isNotBlank() && !it.startsWith("#") }
    .mapNotNull { line ->
        val c = line.split('\t')
        if (c.size < 6) return@mapNotNull null
        val fast = c[0].toIntOrNull() ?: return@mapNotNull null
        val unit = c[2].toIntOrNull() ?: return@mapNotNull null
        val start = c[3].toIntOrNull() ?: return@mapNotNull null
        val end = if (c[4] == "-") 0 else c[4].toIntOrNull() ?: return@mapNotNull null
        FastSlice(fast, c[1], unit, start * 1000, end * 1000, c[5].trim())
    }.toList()

internal fun readFastSlices(context: Context): List<FastSlice> = try {
    context.assets.open(FAST_SLICES_PATH).bufferedReader(Charsets.UTF_8).use { parseFastSlices(it.readText()) }
} catch (_: java.io.IOException) {
    emptyList()
}

/**
 * The parts of an album that a unit uses, in track order: a listed part where the binder splits a track, otherwise the
 * whole track (start 0, end 0) for every track the binder gives that unit.
 */
internal fun slicesForUnit(fast: Int, unit: Int, tracks: List<FastTrack>, slices: List<FastSlice>): List<FastSlice> =
    tracks.filter { it.fast == fast }.flatMap { track ->
        val listed = slices.filter { it.fast == fast && it.track == track.track }
        val mine = listed.filter { it.unit == unit }
        when {
            mine.isNotEmpty() -> mine
            listed.isEmpty() && unit in FastLessons.binderLessons(fast, track.track) -> listOf(FastSlice(fast, track.track, unit, 0, 0, "Whole track"))
            else -> emptyList()
        }
    }

/** Audit H4: a separate bookmark for each track part, so two units never move each other's place. */
internal class FastSliceBookmarks(context: Context) {
    private val prefs = context.getSharedPreferences("fast_slice_bookmarks", Context.MODE_PRIVATE)
    fun get(slice: FastSlice): Int = prefs.getInt(slice.key, slice.startMs)
    fun set(slice: FastSlice, positionMs: Int) {
        prefs.edit().putInt(slice.key, positionMs).apply()
    }
}

/** Where a part resumes: its bookmark when that lies inside the part (not in its last two seconds), else its start. */
internal fun sliceResumeMs(slice: FastSlice, bookmarkMs: Int, trackMs: Int): Int {
    val end = if (slice.endMs > 0) slice.endMs else trackMs
    return if (bookmarkMs in slice.startMs until (end - 2000)) bookmarkMs else slice.startMs
}

/** A loop between two marks, or one line. Start and end in milliseconds. */
internal data class LoopRange(val startMs: Int, val endMs: Int)

@Composable
internal fun V2FastAudioScreen(fastNumber: Int, onBack: () -> Unit, unitNumber: Int = 0) {
    val context = LocalContext.current
    val tracks = remember(fastNumber) { readFastTracks(context).filter { it.fast == fastNumber } }
    val parts = remember(fastNumber, unitNumber, tracks) {
        if (unitNumber <= 0) emptyList() else slicesForUnit(fastNumber, unitNumber, tracks, readFastSlices(context))
    }
    val bookmarks = remember(context) { FastSliceBookmarks(context) }
    var playingPart by remember { mutableStateOf<FastSlice?>(null) }
    // Audit H4 and the Screens sheet: the assigned part comes first; the whole album opens on request.
    var showAll by rememberSaveable { mutableStateOf(unitNumber <= 0) }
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
        playingPart?.let { part -> if (position >= 0) bookmarks.set(part, position) }
        playingPart = null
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
        if (unitNumber > 0) {
            Text(if (unitNumber == FAST_PREP) "Your test prep part" else "Your Unit $unitNumber part",
                style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp).semantics { heading(); testTag = "v2-fast-audio-parts" })
            if (parts.isEmpty()) Text("Your binder gives this album no tracks for Unit $unitNumber. Open the whole album below.")
            parts.forEach { part ->
                val track = tracks.firstOrNull { it.track == part.track } ?: return@forEach
                val endMs = if (part.endMs > 0) part.endMs else track.seconds * 1000
                Column(Modifier.padding(vertical = 4.dp)) {
                    Text("${track.label} · ${clock(part.startMs)} to ${clock(endMs)}", style = MaterialTheme.typography.titleSmall)
                    if (part.label != "Whole track") V2Status(part.label)
                    if (playingPart == part && playback.playing == track.path) {
                        V2Status("${clock(position)} of ${clock(endMs)}")
                        V2PrimaryButton("Stop and keep my place", { stop() }, tag = "v2-fast-audio-part-stop-${part.key}")
                    } else {
                        val resume = sliceResumeMs(part, bookmarks.get(part), track.seconds * 1000)
                        V2SecondaryButton(if (resume > part.startMs) "Resume at ${clock(resume)}" else "Play this part", {
                            stop()
                            playingPart = part
                            play(track, resume, part.endMs)
                        }, tag = "v2-fast-audio-part-${part.key}")
                        if (resume > part.startMs) V2SecondaryButton("Start this part again", {
                            stop()
                            bookmarks.set(part, part.startMs)
                            playingPart = part
                            play(track, part.startMs, part.endMs)
                        }, tag = "v2-fast-audio-part-restart-${part.key}")
                    }
                }
            }
            V2SecondaryButton(if (showAll) "Hide the whole album" else "Open the whole album (loop, text, every track)", { showAll = !showAll },
                tag = "v2-fast-audio-show-all")
        }
        if (!showAll) return@V2Scaffold
        tracks.forEach { track ->
            val lines = follow[track.path.substringAfterLast('/')].orEmpty()
            val isOpen = open == track.path
            Column(Modifier.padding(vertical = 6.dp)) {
                Text("${track.label} · ${track.length}" + (FastLessons.binderLabel(track.fast, track.track)?.let { " · $it" } ?: ""),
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
