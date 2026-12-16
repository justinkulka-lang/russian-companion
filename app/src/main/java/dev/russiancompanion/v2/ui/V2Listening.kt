package dev.russiancompanion.v2.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import kotlin.random.Random

/**
 * Gap analysis 12/13/2026, step 3: connected listening from the FAST albums. Each clip is one FAST dialogue at normal
 * speed, cut by personal/build_listening.py into assets/fast-listen. The learner hears it with the text hidden and answers
 * a question on a detail, then fills one gap with the text shown (replay and slower speed allowed), then reads along at
 * normal speed. Clips marked held stay out of practice for the timed exam.
 */
internal data class ListeningClip(
    val id: String,
    val fast: Int,
    val path: String,
    val question: String,
    val answer: String,
    val wrong: List<String>,
    val gap: String,
    val transcript: List<String>,
    val english: List<String>,
    val held: Boolean,
    /** The binder lesson whose FAST tracks the clip comes from; 0 when not given. */
    val lesson: Int = 0,
    /** Codex audit (Sequence sheet): the gap word's ending is taught later, so the app gives it. */
    val endingGiven: Boolean = false,
)

/** The ending shown for a gap whose form is taught later: its last two letters (one for a short word), without stress. */
internal fun gapEnding(clip: ListeningClip): String {
    val bare = plainWord(clip.gap)
    return bare.takeLast(if (bare.length > 3) 2 else 1)
}

/** Screens sheet: a gap heard right but spelled differently (same sound after final devoicing) is told apart. */
internal fun gapHeardRight(response: String, clip: ListeningClip): Boolean =
    !gapAnswerRight(response, clip) && listeningKey(response) == listeningKey(clip.gap)

internal const val LISTENING_PATH = "fast-listen/clips.tsv"
private const val GAP_MARK = "_____"

internal fun parseListeningClips(text: String): List<ListeningClip> = text.lineSequence()
    .filter { it.isNotBlank() && !it.startsWith("#") }
    .mapNotNull { line ->
        val c = line.split('\t')
        if (c.size < 10) return@mapNotNull null
        val fast = c[1].toIntOrNull() ?: return@mapNotNull null
        if (fast !in FastLessons.titles) return@mapNotNull null
        ListeningClip(c[0], fast, "fast-listen/" + c[2], c[3], c[4], c[5].split('|').map { it.trim() }, c[6],
            c[7].split('|').map { it.trim() }, c[8].split('|').map { it.trim() }, c[9].trim().firstOrNull() == '1',
            c.getOrNull(10)?.trim()?.toIntOrNull() ?: 0, c.getOrNull(11)?.trim() == "1")
    }.toList()

internal fun readListeningClips(context: Context): List<ListeningClip> = try {
    context.assets.open(LISTENING_PATH).bufferedReader(Charsets.UTF_8).use { parseListeningClips(it.readText()) }
} catch (_: java.io.IOException) {
    emptyList()
}

/** The FAST lesson whose practice clips a unit's lesson page opens, or 0 for all clips when its FAST lessons have none. */
internal fun listeningFastFor(context: Context, unitNumber: Int): Int =
    listeningFastFor(readListeningClips(context).filterNot { it.held }.map { it.fast }.toSet(), FastLessons.forUnit(unitNumber), unitNumber)

/**
 * The listening filter for a unit's lesson page: one FAST lesson, or (audit M5) every FAST lesson the unit pairs with,
 * written as minus the unit number, when more than one has conversations. 0 means all conversations.
 */
internal fun listeningFastFor(withClips: Set<Int>, paired: List<Int>, unitNumber: Int): Int {
    val usable = paired.filter { it in withClips }
    // Binder self-audit: always keep the unit, so clips from a later binder lesson's tracks wait for that unit.
    return if (usable.isEmpty()) 0 else -unitNumber
}

/** A clip on a unit's page: only clips whose binder lesson has been reached. */
internal fun clipForUnit(clip: ListeningClip, unitNumber: Int?): Boolean = unitNumber == null || clip.lesson <= unitNumber

/**
 * Audit H3: one scope for every route into Listening. A clip shows when its album is allowed (one FAST lesson, the
 * unit's paired lessons, or any) and its binder lesson has been reached by the calling unit.
 */
internal fun listeningClipsInScope(clips: List<ListeningClip>, onlyFast: Int?, unitNumber: Int?): List<ListeningClip> {
    val allowed = listeningFilter(onlyFast)
    val unit = unitNumber?.takeIf { it > 0 } ?: onlyFast?.takeIf { it < 0 }?.let { -it }
    return clips.filter { !it.held && (allowed == null || it.fast in allowed) && clipForUnit(it, unit) }
}

internal fun listeningFilter(onlyFast: Int?): Set<Int>? = when {
    onlyFast == null || onlyFast == 0 -> null
    onlyFast > 0 -> setOf(onlyFast)
    else -> FastLessons.forUnit(-onlyFast).toSet()
}

/** Mask every full occurrence so a repeated price or question cannot give away the answer. */
internal fun gappedTranscript(clip: ListeningClip): List<String> {
    val token = Regex("""[\p{L}\p{M}\p{Pd}]+""")
    return clip.transcript.map { line ->
        token.replace(line) { if (gapAnswerRight(it.value, clip)) GAP_MARK else it.value }
    }
}

internal fun gapAnswerRight(response: String, clip: ListeningClip): Boolean = plainWord(response) == plainWord(clip.gap)

/** One result per clip: the day, whether the first answer was right and whether the gap was right. */
/** Screens sheet: a missed clip comes back after this many days. */
internal const val LISTENING_RETRY_DAYS = 2L

internal data class ListeningResult(val day: Long, val firstRight: Boolean, val gapRight: Boolean,
    val firstEverRight: Boolean = firstRight, val completed: Boolean = true)

internal class ListeningStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    fun all(): Map<String, ListeningResult> = prefs.all.mapNotNull { (key, value) ->
        val parts = (value as? String)?.split(':') ?: return@mapNotNull null
        val day = parts.getOrNull(0)?.toLongOrNull() ?: return@mapNotNull null
        val flags = parts.getOrNull(1).orEmpty()
        key to ListeningResult(day, flags.getOrNull(0) == '1', flags.getOrNull(1) == '1',
            (flags.getOrNull(2) ?: flags.getOrNull(0)) == '1', flags.getOrNull(3) != '0')
    }.toMap()
    fun save(id: String, result: ListeningResult) {
        val firstEverRight = all()[id]?.firstEverRight ?: result.firstEverRight
        prefs.edit().putString(id, buildString {
            append(result.day)
            append(':')
            append(if (result.firstRight) '1' else '0')
            append(if (result.gapRight) '1' else '0')
            append(if (firstEverRight) '1' else '0')
            append(if (result.completed) '1' else '0')
        }).apply()
    }
    private companion object { const val PREFS_NAME = "fast_listening" }
}

@Composable
internal fun V2ListeningScreen(
    onBack: () -> Unit,
    onlyFast: Int? = null,
    unitNumber: Int? = null,
    currentUnit: Int = 0,
    onAlphabetTrack: () -> Unit = {},
) {
    val context = LocalContext.current
    val all = remember { readListeningClips(context) }
    var browseAll by rememberSaveable { mutableStateOf(false) }
    val scoped = onlyFast != null || (unitNumber ?: 0) > 0
    val clips = remember(onlyFast, unitNumber, browseAll) {
        if (browseAll) listeningClipsInScope(all, null, null) else listeningClipsInScope(all, onlyFast, unitNumber)
    }
    val store = remember { ListeningStore(context) }
    var results by remember { mutableStateOf(store.all()) }
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    val open = clips.firstOrNull { it.id == openId }
    if (open != null) {
        BackHandler { openId = null }
        val siblings = clips.filter { it.fast == open.fast }
        V2ListeningTask(open, "${FastLessons.label(open.fast)}" + (if (open.lesson > 0) " · Lesson ${open.lesson}" else "") +
            " · conversation ${siblings.indexOf(open) + 1} of ${siblings.size}", onFirst = { right ->
            if (open.id !in results) {
                store.save(open.id, ListeningResult(LocalDate.now().toEpochDay(), right, false, completed = false))
                results = store.all()
            }
        }, onDone = { result ->
            store.save(open.id, result)
            results = store.all()
            openId = null
        }, onBack = { openId = null })
        return
    }
    V2Scaffold(title = "Listening", tab = null, onTab = {}, onBack = onBack) {
        Text(
            "Short FAST conversations at normal speed. Listen once with the text hidden and answer, then fill a gap, then read along.",
            modifier = Modifier.semantics { testTag = "v2-listening-heading" },
        )
        val scopeUnit = unitNumber?.takeIf { it > 0 } ?: onlyFast?.takeIf { it < 0 }?.let { -it }
        if (scoped && !browseAll) {
            V2Status(when {
                onlyFast != null && onlyFast > 0 && scopeUnit != null -> "${FastLessons.label(onlyFast)}: conversations up to Unit $scopeUnit."
                onlyFast != null && onlyFast > 0 -> "${FastLessons.label(onlyFast)} conversations."
                else -> "Conversations up to Unit $scopeUnit."
            })
        }
        if (all.isEmpty()) {
            Text("The listening clips could not be opened on this device.")
            return@V2Scaffold
        }
        if (clips.isEmpty()) {
            Text(if (scopeUnit != null && scopeUnit <= 2) "Units 1 and 2 have no conversations yet: FAST 1 is the alphabet. " +
                "Play FAST 1's tracks from its lesson page instead."
                else "No conversation is assigned up to this unit yet. Use this unit's FAST album, or come back after the next unit.",
                modifier = Modifier.semantics { testTag = "v2-listening-none" })
        }
        // Screens sheet: at Units 1 and 2 the assigned listening is FAST 1's alphabet tracks, even from the unfiltered list.
        if (!scoped && !browseAll && currentUnit in 1..ALPHABET_LAST_UNIT) {
            V2Card("Your listening now: FAST 1, the alphabet", "Units 1 and 2 have no conversations. Play FAST 1's alphabet " +
                "tracks; the conversations below are for later units.", null, onAlphabetTrack, tag = "v2-listening-alphabet")
        }
        if (scoped && !browseAll) V2SecondaryButton("Browse all conversations", { browseAll = true }, tag = "v2-listening-browse-all")
        if (clips.isEmpty()) return@V2Scaffold
        // Earlier misses come first, then the next new clip.
        val recommended = clips.firstOrNull { results[it.id]?.let { r -> !r.completed || !r.firstRight } == true &&
            (results[it.id]?.day ?: 0L) + LISTENING_RETRY_DAYS <= LocalDate.now().toEpochDay() }
            ?: clips.firstOrNull { it.id !in results }
        if (recommended != null) {
            val miss = recommended.id in results
            V2PrimaryButton((if (miss) "Retry an earlier miss: " else "Next: ") + "${FastLessons.label(recommended.fast)}, " +
                "conversation ${clips.filter { it.fast == recommended.fast }.indexOf(recommended) + 1}",
                { openId = recommended.id }, tag = "v2-listening-recommended")
        }
        val firstTry = clips.count { results[it.id]?.let { r -> r.completed && r.firstEverRight } == true }
        val tried = clips.count { results[it.id]?.completed == true }
        V2Status("$tried of ${clips.size} clips done. Right on the first listen: $firstTry.")
        clips.groupBy { it.fast }.toSortedMap().forEach { (fast, fastClips) ->
            Text(FastLessons.label(fast), style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = 12.dp).semantics { heading() })
            fastClips.forEachIndexed { i, clip ->
                val result = results[clip.id]
                val status = when {
                    result == null -> "New"
                    !result.completed || !result.firstRight -> "Try again from ${planDay(result.day + LISTENING_RETRY_DAYS)}"
                    result.firstEverRight -> "Right first time"
                    else -> "Done"
                }
                V2Card("Conversation ${i + 1}" + (if (clip.lesson > 0) " · Lesson ${clip.lesson}" else ""), clip.question, status, { openId = clip.id }, tag = "v2-listening-open-${clip.id}")
            }
        }
    }
}

private enum class ListeningStage { HIDDEN, GAP, READ }

@Composable
private fun V2ListeningTask(clip: ListeningClip, where: String, onFirst: (Boolean) -> Unit, onDone: (ListeningResult) -> Unit, onBack: () -> Unit) {
    val engine = LocalLessonAudio.current?.engine
    rememberWordPlayback("listening-${clip.id}")
    val playback = remember(clip.id) { FastPlayback() }
    var stage by rememberSaveable(clip.id) { mutableStateOf(ListeningStage.HIDDEN) }
    var heard by rememberSaveable(clip.id) { mutableStateOf(false) }
    var picked by rememberSaveable(clip.id) { mutableStateOf<String?>(null) }
    var typed by rememberSaveable(clip.id) { mutableStateOf("") }
    var gapChecked by rememberSaveable(clip.id) { mutableStateOf(false) }
    // Audit L2: the order changes with each visit, so a repeat cannot be answered by position.
    val visitSeed = rememberSaveable(clip.id) { Random.nextInt() }
    val options = remember(clip.id, visitSeed) { (clip.wrong + clip.answer).shuffled(Random(clip.id.hashCode() xor visitSeed)) }
    fun play(slow: Boolean) {
        val finish = playback.start(clip.path) { heard = true }
        if (engine == null) finish(false) else engine.playModel(clip.path, if (slow) 0.75f else 1.0f, finish)
    }
    @Composable
    fun PlayButtons(allowSlow: Boolean) {
        if (playback.playing == clip.path) {
            V2PrimaryButton("Stop", {
                playback.stop()
                engine?.stopPlayback()
            }, tag = "v2-listening-stop")
        } else {
            V2PrimaryButton(if (!heard) "Play at normal speed" else "Play again", { play(false) }, tag = "v2-listening-play")
            if (allowSlow) V2SecondaryButton("Play slower (0.75×)", { play(true) }, tag = "v2-listening-slow")
        }
        if (playback.failed == clip.path) Text("This recording stopped or could not play.")
    }

    V2Scaffold(title = "Listening", tab = null, onTab = {}, onBack = onBack) {
        Text(where, style = MaterialTheme.typography.labelLarge, modifier = Modifier.semantics { testTag = "v2-listening-where" })
        when (stage) {
            ListeningStage.HIDDEN -> {
                Text("1. Listen with the text hidden", style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() })
                Text(clip.question, style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { testTag = "v2-listening-question" })
                if (!heard) PlayButtons(allowSlow = false)
                Spacer(Modifier.height(8.dp))
                options.forEachIndexed { i, option ->
                    val mark = when {
                        picked == null -> ""
                        option == clip.answer -> "  ✓ right answer"
                        option == picked -> "  ✗ your answer"
                        else -> ""
                    }
                    V2SecondaryButton(option + mark, {
                        if (picked == null && heard) {
                            picked = option
                            onFirst(option == clip.answer)
                        }
                    }, enabled = heard, tag = "v2-listening-option-$i")
                }
                picked?.let { choice ->
                    Text(if (choice == clip.answer) "Right." else "Not this time. The answer is: ${clip.answer}",
                        style = MaterialTheme.typography.titleMedium)
                    V2PrimaryButton("Next: fill the gap", { stage = ListeningStage.GAP }, tag = "v2-listening-next")
                }
            }
            ListeningStage.GAP -> {
                Text("2. Fill the gap", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                Text("Play it again, slower if you like, and write the missing word.")
                if (clip.endingGiven) {
                    Text("Some words here use endings from a later unit: take them as heard chunks. The missing word ends in -${gapEnding(clip)}.",
                        modifier = Modifier.semantics { testTag = "v2-listening-ending" })
                }
                PlayButtons(allowSlow = true)
                gappedTranscript(clip).forEach { line ->
                    V2LearnerText(line, style = MaterialTheme.typography.bodyLarge, russianExample = true,
                        modifier = Modifier.padding(vertical = 2.dp))
                }
                OutlinedTextField(
                    value = typed,
                    onValueChange = { if (!gapChecked) typed = it },
                    label = { Text("Missing word") },
                    singleLine = true,
                    keyboardOptions = RussianAnswerKeyboardOptions,
                    modifier = Modifier.fillMaxWidth().semantics { testTag = "v2-listening-gap" },
                )
                if (!gapChecked) {
                    V2PrimaryButton("Check", { gapChecked = true }, enabled = typed.isNotBlank(), tag = "v2-listening-check")
                } else {
                    Text(when {
                        gapAnswerRight(typed, clip) -> "Right."
                        gapHeardRight(typed, clip) -> "You heard it. Only the spelling differs:"
                        else -> "The word is:"
                    }, style = MaterialTheme.typography.titleMedium)
                    V2LearnerText(clip.gap, style = MaterialTheme.typography.headlineSmall, russianExample = true)
                    V2PrimaryButton("Next: read along", {
                        playback.stop()
                        engine?.stopPlayback()
                        stage = ListeningStage.READ
                    }, tag = "v2-listening-next")
                }
            }
            ListeningStage.READ -> {
                Text("3. Read along at normal speed", style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() })
                PlayButtons(allowSlow = false)
                clip.transcript.forEachIndexed { i, line ->
                    Column(Modifier.padding(vertical = 4.dp)) {
                        V2LearnerText(line, style = MaterialTheme.typography.bodyLarge, russianExample = true)
                        Text(clip.english.getOrElse(i) { String() }, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text("Say each line along with the recording, then finish.")
                if (picked != clip.answer || !gapAnswerRight(typed, clip)) {
                    Text("Come back to this one from ${planDay(LocalDate.now().toEpochDay() + LISTENING_RETRY_DAYS)}: " +
                        "it moves to the top of the list then.", style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.semantics { testTag = "v2-listening-retry-date" })
                }
                V2PrimaryButton("Finish", {
                    playback.stop()
                    engine?.stopPlayback()
                    onDone(ListeningResult(LocalDate.now().toEpochDay(), picked == clip.answer, gapAnswerRight(typed, clip)))
                }, tag = "v2-listening-finish")
            }
        }
    }
}
