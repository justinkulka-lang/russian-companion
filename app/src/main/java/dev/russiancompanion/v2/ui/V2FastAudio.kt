package dev.russiancompanion.v2.ui

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

    fun start(path: String): (Boolean) -> Unit {
        val request = ++generation
        playing = path
        failed = null
        return { ok ->
            if (generation == request) {
                playing = null
                if (!ok) failed = path
            }
        }
    }

    fun stop() {
        generation++
        playing = null
    }
}

@Composable
internal fun V2FastAudioScreen(fastNumber: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val tracks = remember(fastNumber) { readFastTracks(context).filter { it.fast == fastNumber } }
    val engine = LocalLessonAudio.current?.engine
    // Share the lesson player and its stop-on-leave and background handling.
    rememberWordPlayback("fast-audio-$fastNumber")
    val playback = remember(engine, fastNumber) { FastPlayback() }
    var slow by rememberSaveable { mutableStateOf(false) }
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
            Column(Modifier.padding(vertical = 6.dp)) {
                Text("${track.label} · ${track.length}", style = MaterialTheme.typography.titleMedium)
                if (track.note.isNotBlank() || track != tracks.first()) V2Status(fastTrackNote(track))
                if (playback.playing == track.path) {
                    V2PrimaryButton(stringResource(R.string.fast_audio_stop, track.label), {
                        playback.stop()
                        engine?.stopPlayback()
                    }, tag = "v2-fast-audio-stop-${track.track}")
                } else {
                    V2SecondaryButton(stringResource(R.string.fast_audio_play, track.label), {
                        val finish = playback.start(track.path)
                        if (engine == null) finish(false)
                        else engine.playModel(track.path, if (slow) 0.75f else 1.0f, finish)
                    }, tag = "v2-fast-audio-play-${track.track}")
                }
                if (playback.failed == track.path) Text("This recording stopped or could not play.")
            }
        }
    }
}
