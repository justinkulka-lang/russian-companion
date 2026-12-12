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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * FAST recordings (owner's FSI FAST albums 1-10, 12/12/2026): one Ogg file per album track under assets/fast-audio,
 * listed in assets/fast-audio/tracks.tsv. FAST 11 is held for the mock test and is not bundled.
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

@Composable
internal fun V2FastAudioScreen(fastNumber: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val tracks = remember(fastNumber) { readFastTracks(context).filter { it.fast == fastNumber } }
    val engine = LocalLessonAudio.current?.engine
    // Registers the stop-on-leave and stop-on-background behaviour shared with the word recordings.
    rememberWordPlayback("fast-audio-$fastNumber")
    var playing by remember { mutableStateOf<String?>(null) }
    var failed by remember { mutableStateOf<String?>(null) }
    var slow by rememberSaveable { mutableStateOf(false) }
    V2Scaffold(title = "FAST $fastNumber recordings", tab = null, onTab = {}, onBack = onBack) {
        Text(FastLessons.label(fastNumber), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
        Text("Play the tracks in order with the FAST lesson open. Repeat each line aloud in the pause.")
        Spacer(Modifier.height(8.dp))
        V2SecondaryButton(if (slow) "Speed: slower (0.75×)" else "Speed: normal", { slow = !slow }, tag = "v2-fast-audio-speed")
        if (tracks.isEmpty()) {
            Text("No recordings are bundled for this lesson.")
            return@V2Scaffold
        }
        tracks.forEach { track ->
            Column(Modifier.padding(vertical = 6.dp)) {
                Text("${track.label} · ${track.length}", style = MaterialTheme.typography.titleMedium)
                V2Status(fastTrackNote(track))
                if (playing == track.path) {
                    V2PrimaryButton("Stop", {
                        engine?.stopPlayback()
                        playing = null
                    }, tag = "v2-fast-audio-stop-${track.track}")
                } else {
                    V2SecondaryButton("Play", {
                        failed = null
                        playing = track.path
                        val path = track.path
                        if (engine == null) {
                            failed = path
                            playing = null
                        } else {
                            engine.playModel(path, if (slow) 0.75f else 1.0f) { ok ->
                                // A track stopped with the Stop button has already cleared [playing]; that is not a failure.
                                if (playing == path) {
                                    if (!ok) failed = path
                                    playing = null
                                }
                            }
                        }
                    }, tag = "v2-fast-audio-play-${track.track}")
                }
                if (failed == track.path) Text("This recording stopped or could not play.")
            }
        }
    }
}
