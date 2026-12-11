package dev.russiancompanion.v2.ui

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import dev.russiancompanion.v2.curriculum.lenientTypedForm
import java.text.Normalizer
import java.time.LocalDate
import kotlin.random.Random

/**
 * Personal edition, Phase 4 (owner decision 12/11/2026): a word trainer for every unit. The word list (assets/vocab/words.tsv)
 * is built by personal/build_vocab.py from the pack's own word examples and the 1,000 bundled recordings, glossed from
 * OpenRussian data. Progress is a small Leitner box per word, kept in app preferences, outside the course record, so it never
 * touches unit progress.
 */
internal data class VocabWord(val id: String, val unit: Int, val russian: String, val english: String, val clip: String) {
    val audioPath: String? get() = clip.takeIf { it.isNotBlank() }?.let { "audio/" + it + ".ogg" }
}

internal const val VOCAB_PATH = "vocab/words.tsv"

internal fun parseVocab(text: String): List<VocabWord> = text.lineSequence()
    .filter { it.isNotBlank() && !it.startsWith('#') }
    .mapNotNull { line ->
        val cells = line.split('\t')
        if (cells.size < 5) null else cells[1].toIntOrNull()?.let { unit ->
            VocabWord(cells[0], unit, cells[2], cells[3], cells[4].trim())
        }
    }.toList()

internal object VocabBank {
    @Volatile private var cached: List<VocabWord>? = null
    fun get(context: Context): List<VocabWord> = cached ?: try {
        context.assets.open(VOCAB_PATH).bufferedReader(Charsets.UTF_8).use { parseVocab(it.readText()) }
    } catch (_: java.io.IOException) {
        emptyList()
    }.also { cached = it }
}

/** Box 0 = never seen. A right answer moves a word up one box; a wrong answer sends it back to box 1, due again today. */
internal data class WordState(val box: Int, val dueDay: Long)

internal val WORD_INTERVAL_DAYS = intArrayOf(0, 1, 3, 7, 16, 35, 90)
internal const val WORD_TOP_BOX = 6

internal fun nextWordState(state: WordState?, correct: Boolean, today: Long): WordState =
    if (!correct) WordState(1, today)
    else {
        val box = ((state?.box ?: 0) + 1).coerceAtMost(WORD_TOP_BOX)
        WordState(box, today + WORD_INTERVAL_DAYS[box])
    }

internal class WordProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    fun all(): Map<String, WordState> = prefs.all.mapNotNull { (key, value) ->
        val parts = (value as? String)?.split(':') ?: return@mapNotNull null
        val box = parts.getOrNull(0)?.toIntOrNull() ?: return@mapNotNull null
        val day = parts.getOrNull(1)?.toLongOrNull() ?: return@mapNotNull null
        key to WordState(box, day)
    }.toMap()
    fun save(id: String, state: WordState) {
        prefs.edit().putString(id, buildString { append(state.box); append(':'); append(state.dueDay) }).apply()
    }
    private companion object { const val PREFS_NAME = "word_trainer" }
}

internal enum class WordCardKind { MEET, MEANING, LISTEN, SPELL }

internal data class WordCard(val word: VocabWord, val kind: WordCardKind, val options: List<String> = emptyList())

internal enum class WordScope { UNIT, UP_TO_CURRENT, ALL }

internal fun wordsInScope(words: List<VocabWord>, scope: WordScope, unitNumber: Int, currentUnit: Int): List<VocabWord> = when (scope) {
    WordScope.UNIT -> words.filter { it.unit == unitNumber }
    WordScope.UP_TO_CURRENT -> words.filter { it.unit <= currentUnit }
    WordScope.ALL -> words
}

internal data class WordCounts(val due: Int, val fresh: Int, val learning: Int, val known: Int)

internal fun wordCounts(words: List<VocabWord>, states: Map<String, WordState>, today: Long) = WordCounts(
    due = words.count { w -> states[w.id]?.let { it.box > 0 && it.dueDay <= today } == true },
    fresh = words.count { states[it.id] == null },
    learning = words.count { w -> states[w.id]?.box in 1..2 },
    known = words.count { w -> (states[w.id]?.box ?: 0) >= 3 },
)

/**
 * One sitting: every due word (most overdue first), then up to [newLimit] new words in course order. New words are met
 * first, then asked. Box 1-2 words are asked for their meaning or, when there is a recording, by ear; box 3 and up are
 * spelled from the English.
 */
internal fun buildWordSession(
    pool: List<VocabWord>,
    states: Map<String, WordState>,
    today: Long,
    random: Random,
    newLimit: Int = 10,
    maxCards: Int = 30,
): List<WordCard> {
    val due = pool.filter { w -> states[w.id]?.let { it.box > 0 && it.dueDay <= today } == true }
        .sortedBy { states.getValue(it.id).dueDay }.take(maxCards)
    val fresh = pool.filter { states[it.id] == null }.take(newLimit.coerceAtMost((maxCards - due.size).coerceAtLeast(0)))
    val meet = fresh.map { WordCard(it, WordCardKind.MEET) }
    val asked = (due + fresh).shuffled(random).map { word ->
        val box = states[word.id]?.box ?: 0
        when {
            box >= 3 -> WordCard(word, WordCardKind.SPELL)
            word.audioPath != null && box >= 1 && random.nextBoolean() ->
                WordCard(word, WordCardKind.LISTEN, russianOptions(word, pool, random))
            else -> WordCard(word, WordCardKind.MEANING, englishOptions(word, pool, random))
        }
    }
    return meet + asked
}

private fun englishOptions(word: VocabWord, pool: List<VocabWord>, random: Random): List<String> =
    (pickOthers(word, pool, random) { it.english } + word.english).shuffled(random)

private fun russianOptions(word: VocabWord, pool: List<VocabWord>, random: Random): List<String> =
    (pickOthers(word, pool, random) { it.russian } + word.russian).shuffled(random)

private fun pickOthers(word: VocabWord, pool: List<VocabWord>, random: Random, label: (VocabWord) -> String): List<String> {
    val near = pool.filter { kotlin.math.abs(it.unit - word.unit) <= 3 }
    val source = (near.shuffled(random) + pool.shuffled(random)).map(label)
    return source.filter { it != label(word) && plainWord(it) != plainWord(label(word)) }.distinct().take(3)
}

/** Stress marks, case, yo/ye and spacing do not count when a word is spelled. */
internal fun plainWord(value: String): String =
    lenientTypedForm(Normalizer.normalize(value, Normalizer.Form.NFC)).trim().replace(Regex("\\s+"), " ")

internal fun spelledRight(response: String, word: VocabWord): Boolean = plainWord(response) == plainWord(word.russian)

@Composable
internal fun V2WordTrainerScreen(unitNumber: Int, currentUnit: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val words = remember { VocabBank.get(context) }
    val store = remember { WordProgressStore(context) }
    var states by remember { mutableStateOf(store.all()) }
    val today = remember { LocalDate.now().toEpochDay() }
    var scope by rememberSaveable { mutableStateOf(if (unitNumber > 0) WordScope.UNIT else WordScope.UP_TO_CURRENT) }
    val focusUnit = if (unitNumber > 0) unitNumber else currentUnit
    val pool = remember(scope, words) { wordsInScope(words, scope, focusUnit, currentUnit) }
    var session by remember { mutableStateOf<List<WordCard>?>(null) }
    var showList by rememberSaveable { mutableStateOf(false) }
    val audio = LocalLessonAudio.current?.engine
    val play: (VocabWord) -> Unit = { word -> word.audioPath?.let { path -> audio?.playModel(path) { } } }

    val running = session
    if (running != null) {
        V2WordSession(running, pool, play, onAnswer = { word, correct ->
            val next = nextWordState(states[word.id], correct, today)
            store.save(word.id, next)
            states = states + (word.id to next)
        }, onDone = { session = null }, onBack = { session = null })
        return
    }

    V2Scaffold(title = "Words", tab = null, onTab = {}, onBack = onBack) {
        if (words.isEmpty()) {
            Text("The word list could not be opened on this device.")
            return@V2Scaffold
        }
        Text(
            "Learn the words for your units with their recordings. Words you know come back less often; words you miss come back tomorrow.",
            modifier = Modifier.semantics { testTag = "v2-words-heading" },
        )
        Spacer(Modifier.height(8.dp))
        WordScope.entries.forEach { option ->
            val label = when (option) {
                WordScope.UNIT -> "Unit $focusUnit words only"
                WordScope.UP_TO_CURRENT -> "Units 1 to $currentUnit"
                WordScope.ALL -> "All 30 units"
            }
            val count = wordsInScope(words, option, focusUnit, currentUnit).size
            if (option == scope) V2PrimaryButton("$label ($count words)", {}, tag = "v2-words-scope-selected")
            else V2SecondaryButton("$label ($count words)", { scope = option })
        }
        val counts = wordCounts(pool, states, today)
        V2Status("Due now: ${counts.due}. New: ${counts.fresh}. Learning: ${counts.learning}. Known: ${counts.known}.")
        val canStart = counts.due > 0 || counts.fresh > 0
        V2PrimaryButton(
            if (counts.due > 0) "Start: ${counts.due} due, up to 10 new" else "Start: up to 10 new words",
            { session = buildWordSession(pool, states, today, Random.Default) },
            enabled = canStart,
            tag = "v2-words-start",
        )
        if (!canStart) V2Status("Nothing due in this set today. Pick a bigger set or come back tomorrow.")
        V2SecondaryButton(if (showList) "Hide the word list" else "Show the word list", { showList = !showList }, tag = "v2-words-list")
        if (showList) {
            pool.groupBy { it.unit }.toSortedMap().forEach { (unit, unitWords) ->
                Text("Unit $unit", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
                unitWords.forEach { word -> WordRow(word, states[word.id], play) }
            }
        }
    }
}

@Composable
private fun WordRow(word: VocabWord, state: WordState?, play: (VocabWord) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Column(Modifier.weight(1f)) {
            V2LearnerText(word.russian, style = MaterialTheme.typography.titleMedium, russianExample = true)
            Text(word.english, style = MaterialTheme.typography.bodyMedium)
        }
        Text(
            when (state?.box ?: 0) { 0 -> "new"; 1, 2 -> "learning"; else -> "known" },
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        )
        if (word.audioPath != null) TextButton(onClick = { play(word) }) { Text("Play") }
    }
}

@Composable
private fun V2WordSession(
    cards: List<WordCard>,
    pool: List<VocabWord>,
    play: (VocabWord) -> Unit,
    onAnswer: (VocabWord, Boolean) -> Unit,
    onDone: () -> Unit,
    onBack: () -> Unit,
) {
    var queue by remember(cards) { mutableStateOf(cards) }
    var index by remember(cards) { mutableIntStateOf(0) }
    var right by remember(cards) { mutableIntStateOf(0) }
    var asked by remember(cards) { mutableIntStateOf(0) }
    var picked by remember(cards, index) { mutableStateOf<String?>(null) }
    var typed by remember(cards, index) { mutableStateOf("") }
    val retried = remember(cards) { mutableSetOf<String>() }
    val card = queue.getOrNull(index)

    V2Scaffold(title = "Words", tab = null, onTab = {}, onBack = onBack) {
        if (card == null) {
            Text("Done. $right of $asked right.", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { testTag = "v2-words-done" })
            Text("Missed words come back tomorrow. Words you got right come back in a few days, then less and less often.")
            V2PrimaryButton("Back to Words", onDone, tag = "v2-words-finish")
            return@V2Scaffold
        }
        V2Status("Card ${index + 1} of ${queue.size}")
        LaunchedEffect(card, index) {
            if (card.kind == WordCardKind.MEET || card.kind == WordCardKind.LISTEN) play(card.word)
        }
        fun advance() { index += 1 }
        fun answer(correct: Boolean) {
            asked += 1
            if (correct) right += 1
            // The second try at a missed word does not move it: it stays due tomorrow.
            if (card.word.id !in retried) onAnswer(card.word, correct)
            // A missed word is asked once more at the end of the sitting.
            if (!correct && card.word.id !in retried) {
                retried += card.word.id
                val options = if (card.kind == WordCardKind.MEANING) card.options else
                    (pool.filter { it.id != card.word.id && it.english != card.word.english }.shuffled().map { it.english }
                        .distinct().take(3) + card.word.english).shuffled()
                queue = queue + WordCard(card.word, WordCardKind.MEANING, options)
            }
        }
        when (card.kind) {
            WordCardKind.MEET -> {
                Text("New word", style = MaterialTheme.typography.labelLarge)
                V2LearnerText(card.word.russian, style = MaterialTheme.typography.displaySmall, russianExample = true,
                    modifier = Modifier.semantics { testTag = "v2-words-russian" })
                Text(card.word.english, style = MaterialTheme.typography.titleLarge)
                if (card.word.audioPath != null) V2SecondaryButton("Play again", { play(card.word) }, tag = "v2-words-play")
                Text("Say it out loud with the recording, then go on.")
                V2PrimaryButton("Next", { advance() }, tag = "v2-words-next")
            }
            WordCardKind.MEANING, WordCardKind.LISTEN -> {
                val target = if (card.kind == WordCardKind.MEANING) card.word.english else card.word.russian
                if (card.kind == WordCardKind.MEANING) {
                    Text("What does this mean?", style = MaterialTheme.typography.labelLarge)
                    V2LearnerText(card.word.russian, style = MaterialTheme.typography.displaySmall, russianExample = true,
                        modifier = Modifier.semantics { testTag = "v2-words-russian" })
                    if (card.word.audioPath != null) V2SecondaryButton("Play", { play(card.word) }, tag = "v2-words-play")
                } else {
                    Text("Which word do you hear?", style = MaterialTheme.typography.labelLarge)
                    V2PrimaryButton("Play again", { play(card.word) }, tag = "v2-words-play")
                }
                Spacer(Modifier.height(8.dp))
                card.options.forEachIndexed { i, option ->
                    val chosen = picked
                    val mark = when {
                        chosen == null -> ""
                        option == target -> "  ✓"
                        option == chosen -> "  ✗"
                        else -> ""
                    }
                    V2SecondaryButton(option + mark, {
                        if (picked == null) {
                            picked = option
                            answer(option == target)
                            if (card.kind == WordCardKind.MEANING) play(card.word)
                        }
                    }, tag = "v2-words-option-$i")
                }
                picked?.let { chosen ->
                    WordResult(card.word, chosen == target)
                    V2PrimaryButton("Next", { advance() }, tag = "v2-words-next")
                }
            }
            WordCardKind.SPELL -> {
                Text("Write this in Russian", style = MaterialTheme.typography.labelLarge)
                Text(card.word.english, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { testTag = "v2-words-english" })
                OutlinedTextField(
                    value = typed,
                    onValueChange = { if (picked == null) typed = it },
                    label = { Text("Your answer") },
                    singleLine = true,
                    keyboardOptions = RussianAnswerKeyboardOptions,
                    modifier = Modifier.fillMaxWidth().semantics { testTag = "v2-words-typed" },
                )
                if (picked == null) {
                    V2PrimaryButton("Check", {
                        picked = typed
                        answer(spelledRight(typed, card.word))
                        play(card.word)
                    }, enabled = typed.isNotBlank(), tag = "v2-words-check")
                    TextButton(onClick = {
                        picked = typed.ifBlank { " " }
                        answer(false)
                        play(card.word)
                    }) { Text("I don't know") }
                } else {
                    WordResult(card.word, spelledRight(typed, card.word))
                    V2PrimaryButton("Next", { advance() }, tag = "v2-words-next")
                }
            }
        }
    }
}

@Composable
private fun WordResult(word: VocabWord, correct: Boolean) {
    Column(Modifier.padding(vertical = 8.dp)) {
        Text(if (correct) "Right." else "Not quite. It comes back at the end and again tomorrow.", style = MaterialTheme.typography.titleMedium)
        V2LearnerText(word.russian, style = MaterialTheme.typography.headlineSmall, russianExample = true)
        Text(word.english)
    }
}
