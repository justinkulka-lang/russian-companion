package dev.russiancompanion.v2.ui

import android.content.Context
import androidx.compose.ui.res.stringResource
import dev.russiancompanion.R
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import dev.russiancompanion.v2.curriculum.devoiceFinalConsonant
import dev.russiancompanion.v2.curriculum.lenientTypedForm
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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

/**
 * Codex curriculum audit H2: cards met before the grammar they use are recognized first, as whole phrases. The trainer asks
 * for them in writing only from [RecognizeFirst.writeFrom]. Built by personal/build_vocab.py from personal/src/vocab-recognize.tsv.
 */
internal data class RecognizeFirst(val writeFrom: Int, val note: String)

internal const val RECOGNIZE_PATH = "vocab/recognize.tsv"

internal fun parseRecognizeFirst(text: String): Map<String, RecognizeFirst> = text.lineSequence()
    .filter { it.isNotBlank() && !it.startsWith('#') }
    .mapNotNull { line ->
        val cells = line.split('\t')
        if (cells.size < 3) null else cells[1].toIntOrNull()?.let { cells[0] to RecognizeFirst(it, cells[2].trim()) }
    }.toMap()

internal object RecognizeBank {
    @Volatile private var cached: Map<String, RecognizeFirst>? = null
    fun get(context: Context): Map<String, RecognizeFirst> = cached ?: try {
        context.assets.open(RECOGNIZE_PATH).bufferedReader(Charsets.UTF_8).use { parseRecognizeFirst(it.readText()) }
    } catch (_: java.io.IOException) {
        emptyMap()
    }.also { cached = it }
}

/** Audit H2: preview words (a later unit) and recognize-first cards are not written from the English yet. */
internal fun writtenNow(word: VocabWord, currentUnit: Int, rules: Map<String, RecognizeFirst>): Boolean =
    word.unit <= currentUnit && (rules[word.id]?.writeFrom ?: 0) <= currentUnit

/** The line on a new card that says why it is recognized now, or null when it is an ordinary word for this unit. */
internal fun recognizeNote(word: VocabWord, currentUnit: Int, rules: Map<String, RecognizeFirst>): String? {
    val rule = rules[word.id]
    return when {
        rule != null && rule.writeFrom > currentUnit -> rule.note + " Recognize it now; you write it from Unit ${rule.writeFrom}."
        rule != null -> rule.note
        word.unit > currentUnit -> "Preview from Unit ${word.unit}. Recognize it now; you write it from Unit ${word.unit}."
        else -> null
    }
}

/**
 * Binder rev 17 plan minutes for Lessons 1-20 (Codex audit Intake sheet). Each unit's paper gate date is placed by its share of
 * the plan between binder week 1 and the Block 4 date.
 */
internal val BINDER_UNIT_PLAN_MINUTES = intArrayOf(755, 717, 987, 964, 1071, 954, 1125, 1203, 1244, 1367,
    1219, 1247, 1395, 1192, 1332, 1157, 1337, 1197, 1146, 1767)

internal fun binderUnitDay(unit: Int): Long {
    val start = BINDER_WEEK1_DAY.toEpochDay()
    val span = BINDER_BLOCK4_DAY.toEpochDay() - start
    val through = BINDER_UNIT_PLAN_MINUTES.take(unit.coerceIn(0, WORD_PACE_LAST_UNIT)).sum().toLong()
    return start + span * through / BINDER_UNIT_PLAN_MINUTES.sum()
}

/**
 * Audit H2: back-planned word targets for the next two paper gates (this unit and the next). Review comes first in every
 * sitting; these numbers are new words only. Returns one line per gate.
 */
internal fun gatePlanLines(words: List<VocabWord>, states: Map<String, WordState>, currentUnit: Int, today: Long): List<String> =
    listOf(currentUnit, currentUnit + 1).filter { it in 1..WORD_PACE_LAST_UNIT }.distinct().map { gate ->
        val left = words.count { it.unit <= gate && it.id !in states }
        val day = binderUnitDay(gate)
        val days = day - today + 1
        when {
            left == 0 -> "Unit $gate gate (${planDay(day)}): every word through Unit $gate is met."
            days <= 0 -> "Unit $gate gate (${planDay(day)}) has passed on the binder plan: $left words through Unit $gate are still new. Clear due words first, then take new ones at your daily number."
            else -> {
                val rate = ((left + days - 1) / days).toInt()
                "Unit $gate gate (${planDay(day)}): $left words through Unit $gate still new, about $rate a day after review." +
                    if (rate > WORD_DAILY_NEW_CHOICES.last()) " That is more than ${WORD_DAILY_NEW_CHOICES.last()}: start the Unit $gate words now as previews, recognize first." else ""
            }
        }
    }

/**
 * Owner decision 12/11/2026 ("All recordings, skip homographs"): every bundled recording that ships with the app is used,
 * not only the owner-verified ones. personal/build_vocab.py attaches a clip only when its stressed text matches the word,
 * so stress homographs (houses / at home) never share a recording. A clip missing on this device is dropped.
 */
internal fun withPlayableWordAudio(words: List<VocabWord>, playable: ((String) -> Boolean)?): List<VocabWord> =
    words.map { word ->
        if (playable != null && word.audioPath?.let(playable) == true) word else word.copy(clip = String())
    }

@Composable
internal fun rememberWordBank(): List<VocabWord>? {
    val context = LocalContext.current
    val engine = LocalLessonAudio.current?.engine
    val words by produceState<List<VocabWord>?>(null, context, engine) {
        value = withContext(Dispatchers.IO) { withPlayableWordAudio(VocabBank.get(context), engine?.let { e -> e::modelPlayable }) }
    }
    return words
}

/**
 * Box 0 = introduced, first answer pending. Absence means never seen. A right answer moves a word up one box; a wrong answer sends it back to box 1, due again today.
 * Gap analysis 12/13/2026: [recalled] is set once the word has been written from the English with no choices shown, and
 * cleared by a miss. A word never climbs past [WORD_RECALL_GATE_BOX] until it is recalled, and only a recalled word in box 3
 * or higher counts as known. Box [WORD_ANKI_BOX] means the learner keeps this word in Anki, so the trainer leaves it out.
 */
internal data class WordState(val box: Int, val dueDay: Long, val recalled: Boolean = false) {
    val inAnki: Boolean get() = box == WORD_ANKI_BOX
    val known: Boolean get() = box >= 3 && recalled
}

internal const val WORD_ANKI_BOX = -1
internal const val WORD_RECALL_GATE_BOX = 3
internal const val WORD_SPELL_FROM_BOX = 2
internal val WORD_DAILY_NEW_CHOICES = intArrayOf(5, 8, 10, 12)
/** Round 2 (12/14/2026): about 1,750 words through Unit 20 need about 10 new a day to be met by WORD_PACE_DAY. */
internal const val WORD_DAILY_NEW_DEFAULT = 10
/**
 * Binder self-audit 12/15/2026: meet every word through Unit 20 by the binder's Block 4 test deadline (Study Guide
 * rev 17: the Block 4 test passed by Saturday 08/07/2027, end of week 36, for the 09/15/2027 test).
 */
internal val WORD_PACE_DAY: LocalDate = LocalDate.of(2027, 8, 7)
/**
 * Binder self-audit: some units hold far more words than their binder lesson has days for (Units 3, 4, 7, 9 and 16),
 * others far fewer. When the current unit's new words run low, the trainer reads ahead into the next units so the
 * daily limit is never wasted.
 */
internal const val WORD_LOOKAHEAD_FRESH = 24
internal const val WORD_PACE_LAST_UNIT = 20
internal const val WORD_SECONDS_PER_CARD = 8
internal const val WORD_SESSION_LIMIT = 30
internal const val WORD_NEW_PER_SITTING = 10

internal val WORD_INTERVAL_DAYS = intArrayOf(0, 1, 3, 7, 16, 35, 90)
internal const val WORD_TOP_BOX = 6

internal fun nextWordState(state: WordState?, correct: Boolean, today: Long, produced: Boolean = false): WordState =
    if (!correct) WordState(1, today)
    else {
        val recalled = (state?.recalled == true) || produced
        val ceiling = if (recalled) WORD_TOP_BOX else WORD_RECALL_GATE_BOX
        val box = ((state?.box ?: 0).coerceAtLeast(0) + 1).coerceAtMost(ceiling)
        WordState(box, today + WORD_INTERVAL_DAYS[box], recalled)
    }

/** "I already know this": the word skips the first boxes but must still be written from memory before it counts as known. */
internal fun alreadyKnownState(today: Long): WordState = WordState(WORD_RECALL_GATE_BOX, today + 1)

internal fun encodeWordState(state: WordState): String = buildString {
    append(state.box); append(':'); append(state.dueDay)
    if (state.recalled) append(":r")
}

internal fun decodeWordState(value: String): WordState? {
    val parts = value.split(':')
    val box = parts.getOrNull(0)?.toIntOrNull() ?: return null
    val day = parts.getOrNull(1)?.toLongOrNull() ?: return null
    // Older sessions could promote ambiguous English prompts by recognition alone.
    // Preserve the schedule but only an explicit spelling result proves recall.
    if (box !in WORD_ANKI_BOX..WORD_TOP_BOX || parts.size !in 2..3 || (parts.size == 3 && parts[2] != "r")) return null
    return WordState(box, day, recalled = parts.size == 3 && box > 0)
}

internal class WordProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    fun all(): Map<String, WordState> = prefs.all.mapNotNull { (key, value) ->
        (value as? String)?.let(::decodeWordState)?.let { key to it }
    }.toMap()
    fun save(id: String, state: WordState) {
        prefs.edit().putString(id, encodeWordState(state)).apply()
    }
    fun remove(id: String) {
        prefs.edit().remove(id).apply()
    }
    private companion object { const val PREFS_NAME = "word_trainer" }
}

/**
 * Gap analysis 12/13/2026: one daily limit on new words across all sittings, and the words the learner tapped in a lesson,
 * which come first among new words. Kept apart from the word states so old backups and counts are unchanged.
 */
internal class WordPlanStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    var dailyNewLimit: Int
        get() = prefs.getInt(KEY_LIMIT, WORD_DAILY_NEW_DEFAULT)
        set(value) { prefs.edit().putInt(KEY_LIMIT, value).apply() }
    fun newMetToday(today: Long): Int =
        prefs.getInt(countKey(today), if (prefs.getLong(KEY_DAY, -1L) == today) prefs.getInt(KEY_COUNT, 0) else 0)

    private fun countKey(day: Long) = KEY_COUNT + "." + day
    fun addNewMet(today: Long, count: Int) {
        // Retain each local date, including a date revisited across a time-zone boundary.
        prefs.edit().putInt(countKey(today), newMetToday(today) + count).apply()
    }
    fun priority(): List<String> = prefs.getString(KEY_PRIORITY, null)?.split('\n')?.filter { it.isNotBlank() }.orEmpty()
    fun addPriority(id: String) = addPriorities(listOf(id))
    fun addPriorities(ids: Collection<String>) {
        val now = priority()
        val updated = (now + ids).distinct()
        if (updated != now) prefs.edit().putString(KEY_PRIORITY, updated.joinToString("\n")).apply()
    }
    fun dropPriority(ids: Collection<String>) {
        prefs.edit().putString(KEY_PRIORITY, priority().filterNot { it in ids }.joinToString("\n")).apply()
    }
    private companion object {
        const val PREFS_NAME = "word_plan"
        const val KEY_LIMIT = "daily_new_limit"
        const val KEY_DAY = "new_day"
        const val KEY_COUNT = "new_count"
        const val KEY_PRIORITY = "priority"
    }
}

/** Words through Unit 20 not yet met (a word sent to Anki counts as met). */
internal fun wordsNotYetMet(words: List<VocabWord>, states: Map<String, WordState>): Int =
    words.count { it.unit <= WORD_PACE_LAST_UNIT && it.id !in states }

/** New words a day needed to meet the rest by WORD_PACE_DAY; after that day, all of them today. */
internal fun wordsPerDayNeeded(notYetMet: Int, today: Long): Int {
    if (notYetMet <= 0) return 0
    val days = (WORD_PACE_DAY.toEpochDay() - today + 1).coerceAtLeast(1L)
    return ((notYetMet + days - 1) / days).toInt()
}

/** New words still allowed today under the daily limit. */
internal fun newWordsLeftToday(limit: Int, metToday: Int): Int = (limit - metToday).coerceAtLeast(0)

/** Slots through the goal date, accounting for introductions already spent today. */
internal fun remainingWordSlots(today: Long, metToday: Int, limit: Int): Long {
    val laterDays = WORD_PACE_DAY.toEpochDay() - today
    if (laterDays < 0) return 0
    return newWordsLeftToday(limit, metToday) + laterDays * limit
}

internal fun newWordsThisSitting(counts: WordCounts, remaining: Int): Int =
    minOf(remaining, WORD_NEW_PER_SITTING, counts.fresh, (WORD_SESSION_LIMIT - counts.due).coerceAtLeast(0))

internal enum class WordCardKind { MEET, MEANING, LISTEN, SPELL }

private const val CARD_FIELD = '\u001F'
private const val CARD_OPTION = '\u001E'

/** One card per string: word ID, kind and choices, so a sitting can be saved and rebuilt (audit M9). */
internal fun encodeWordCards(cards: List<WordCard>): ArrayList<String> =
    cards.mapTo(ArrayList()) { c -> c.word.id + CARD_FIELD + c.kind.name + CARD_FIELD + c.options.joinToString(CARD_OPTION.toString()) }

/** Rebuilds saved cards; a card whose word is no longer in the bank is dropped. */
internal fun decodeWordCards(codes: List<String>, byId: Map<String, VocabWord>): List<WordCard> = codes.mapNotNull { code ->
    val parts = code.split(CARD_FIELD)
    if (parts.size != 3) return@mapNotNull null
    val word = byId[parts[0]] ?: return@mapNotNull null
    val kind = WordCardKind.entries.firstOrNull { it.name == parts[1] } ?: return@mapNotNull null
    WordCard(word, kind, if (parts[2].isEmpty()) emptyList() else parts[2].split(CARD_OPTION))
}

internal fun wordQueueSaver(byId: Map<String, VocabWord>) = androidx.compose.runtime.saveable.Saver<androidx.compose.runtime.MutableState<List<WordCard>>, ArrayList<String>>(
    save = { encodeWordCards(it.value) },
    restore = { mutableStateOf(decodeWordCards(it, byId)) },
)

internal data class WordCard(val word: VocabWord, val kind: WordCardKind, val options: List<String> = emptyList())

internal enum class WordScope { UNIT, UP_TO_CURRENT, ALL }

internal fun wordsInScope(words: List<VocabWord>, scope: WordScope, unitNumber: Int, currentUnit: Int): List<VocabWord> = when (scope) {
    WordScope.UNIT -> words.filter { it.unit == unitNumber }
    WordScope.UP_TO_CURRENT -> words.filter { it.unit <= currentUnit }
    WordScope.ALL -> words
}

internal data class WordCounts(val due: Int, val fresh: Int, val learning: Int, val known: Int, val inAnki: Int = 0)

internal fun wordCounts(words: List<VocabWord>, states: Map<String, WordState>, today: Long) = WordCounts(
    due = words.count { w -> states[w.id]?.let { !it.inAnki && it.dueDay <= today } == true },
    fresh = words.count { states[it.id] == null },
    learning = words.count { w -> states[w.id]?.let { !it.inAnki && !it.known } == true },
    known = words.count { w -> states[w.id]?.known == true },
    inAnki = words.count { w -> states[w.id]?.inAnki == true },
)

/** The scope's words plus any word the learner tapped in a lesson, wherever it sits in the course. */
internal fun poolWithPriority(scoped: List<VocabWord>, all: List<VocabWord>, priority: List<String>): List<VocabWord> {
    if (priority.isEmpty()) return scoped
    val inPool = scoped.mapTo(HashSet()) { it.id }
    val wanted = priority.toSet()
    return scoped + all.filter { it.id in wanted && it.id !in inPool }
}

/** Keep a later unit's tapped word in the daily rotation once it has been introduced. */
internal fun trainerPool(
    words: List<VocabWord>, scope: WordScope, unit: Int, current: Int, priority: List<String>, states: Map<String, WordState>,
): List<VocabWord> {
    val include = if (scope == WordScope.UP_TO_CURRENT) priority + states.keys else priority
    val reach = if (scope == WordScope.UP_TO_CURRENT) lookaheadUnit(words, current, states) else current
    return poolWithPriority(wordsInScope(words, scope, unit, reach), words, include)
}

/** The last unit the default pool reads to: the current unit, or later ones until enough new words are ready. */
internal fun lookaheadUnit(words: List<VocabWord>, current: Int, states: Map<String, WordState>): Int {
    // Codex audit H2: automatic preview stops at Unit 20 before the test; later units stay open by choice (All 30 units).
    val lastUnit = minOf(words.maxOfOrNull { it.unit } ?: current, maxOf(current, WORD_PACE_LAST_UNIT))
    var reach = current
    while (reach < lastUnit && words.count { it.unit <= reach && it.id !in states } < WORD_LOOKAHEAD_FRESH) reach++
    return reach
}

/** A short cue when the English alone fits more than one word in the set: the first letter and the length. */
internal fun spellingHint(word: VocabWord): String {
    val plain = plainWord(word.russian)
    return "Starts with " + plain.take(1) + ", " + plain.count { it.isLetter() } + " letters"
}

/**
 * One sitting: every due word (most overdue first), then up to [newLimit] new words in course order. New words are met
 * first, then asked. Box 0-1 words are asked for their meaning or, when there is a recording, by ear; box 2 and up are
 * spelled from the English.
 */
internal fun buildWordSession(
    pool: List<VocabWord>,
    states: Map<String, WordState>,
    today: Long,
    random: Random,
    newLimit: Int = 10,
    maxCards: Int = WORD_SESSION_LIMIT,
    priority: List<String> = emptyList(),
    canWrite: (VocabWord) -> Boolean = { true },
): List<WordCard> {
    val due = pool.filter { w -> states[w.id]?.let { !it.inAnki && it.dueDay <= today } == true }
        .sortedBy { states.getValue(it.id).dueDay }.take(maxCards)
    val rank = priority.withIndex().associate { (i, id) -> id to i }
    val fresh = pool.filter { states[it.id] == null }.sortedBy { rank[it.id] ?: Int.MAX_VALUE }
        .take(newLimit.coerceAtMost((maxCards - due.size).coerceAtLeast(0)))
    val meet = fresh.map { WordCard(it, WordCardKind.MEET) }
    val asked = (due + fresh).shuffled(random).map { word ->
        val box = states[word.id]?.box ?: 0
        when {
            // From box 2 the word is written from the English with no choices: recall, not recognition.
            // Audit H2: preview and recognize-first words stay recognition only until their unit.
            box >= WORD_SPELL_FROM_BOX && canWrite(word) -> WordCard(word, WordCardKind.SPELL)
            word.audioPath != null && box >= 1 && random.nextBoolean() ->
                WordCard(word, WordCardKind.LISTEN, russianOptions(word, pool, random))
            else -> WordCard(word, WordCardKind.MEANING, englishOptions(word, pool, random))
        }
    }
    return meet + asked
}

private val englishSenseSeparator = Regex("[,;]\\s+")

internal fun englishSenses(label: String): Set<String> =
    englishSenseSeparator.split(label.lowercase()).map { it.trim().removePrefix("to ") }.toSet()

internal fun englishOptions(word: VocabWord, pool: List<VocabWord>, random: Random): List<String> {
    val senses = englishSenses(word.english)
    val source = nearbyWords(word, pool, random).map { it.english }.distinct()
    val used = senses.toMutableSet()
    val others = source.asSequence().filter { candidate ->
        val meanings = englishSenses(candidate)
        if (meanings.any { it in used }) false else {
            used.addAll(meanings)
            true
        }
    }.take(3).toList()
    return (others + word.english).shuffled(random)
}

internal fun listeningKey(russian: String): String = devoiceFinalConsonant(plainWord(russian))

internal fun russianOptions(word: VocabWord, pool: List<VocabWord>, random: Random): List<String> {
    val used = mutableSetOf(listeningKey(word.russian))
    val others = nearbyWords(word, pool, random).asSequence().map { it.russian }
        .filter { used.add(listeningKey(it)) }.take(3).toList()
    return (others + word.russian).shuffled(random)
}

private fun nearbyWords(word: VocabWord, pool: List<VocabWord>, random: Random): List<VocabWord> =
    pool.filter { kotlin.math.abs(it.unit - word.unit) <= 3 }.shuffled(random) + pool.shuffled(random)

/** True when another word in the set shares an English sense, so the spelling card shows a cue. */
internal fun needsSpellingHint(word: VocabWord, pool: List<VocabWord>): Boolean {
    if (word.russian.count { it.isLetter() } <= 1) return false
    val senses = englishSenses(word.english)
    return pool.any { it.id != word.id && englishSenses(it.english).any { s -> s in senses } }
}

/** Stress marks, case, optional dots and spacing do not count when a word is spelled. */
internal fun plainWord(value: String): String =
    lenientTypedForm(Normalizer.normalize(value, Normalizer.Form.NFC)).trim().replace(Regex("\\s+"), " ")

internal fun spelledRight(response: String, word: VocabWord): Boolean = plainWord(response) == plainWord(word.russian)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun V2WordTrainerScreen(unitNumber: Int, currentUnit: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val wordBank = rememberWordBank()
    val words = wordBank.orEmpty()
    val store = remember { WordProgressStore(context) }
    val plan = remember { WordPlanStore(context) }
    var states by remember { mutableStateOf(store.all()) }
    val recognize = remember(context) { RecognizeBank.get(context) }
    val today = rememberStudyDay()
    var scope by rememberSaveable { mutableStateOf(if (unitNumber > 0) WordScope.UNIT else WordScope.UP_TO_CURRENT) }
    val focusUnit = if (unitNumber > 0) unitNumber else currentUnit
    var priority by remember { mutableStateOf(plan.priority()) }
    var dailyLimit by remember { mutableIntStateOf(plan.dailyNewLimit) }
    var metToday by remember(today) { mutableIntStateOf(plan.newMetToday(today)) }
    val pool = remember(scope, words, focusUnit, currentUnit, priority, states) {
        trainerPool(words, scope, focusUnit, currentUnit, priority, states)
    }
    // Audit M9: the sitting is kept by word IDs, so turning the phone or a process restart does not lose it.
    // Saveable inputs alone do not validate the date on a cold restore.
    var sessionCodes by key(today) { rememberSaveable { mutableStateOf<ArrayList<String>?>(null) } }
    var session by remember(today) { mutableStateOf<List<WordCard>?>(null) }
    LaunchedEffect(words, sessionCodes) {
        val codes = sessionCodes
        if (session == null && codes != null && words.isNotEmpty()) {
            session = decodeWordCards(codes, words.associateBy { it.id }).takeIf { it.isNotEmpty() && it.size == codes.size }
            if (session == null) sessionCodes = null
        }
    }
    fun startSession(cards: List<WordCard>?) {
        session = cards
        sessionCodes = cards?.let { encodeWordCards(it) }
    }
    var showList by rememberSaveable { mutableStateOf(false) }
    fun setState(id: String, next: WordState) {
        store.save(id, next)
        states = states + (id to next)
    }

    val running = session
    if (running != null) {
        BackHandler { startSession(null) }
        key(today) {
            V2WordSession(running, words, note = { recognizeNote(it, currentUnit, recognize) }, onAnswer = { word, correct, produced ->
                setState(word.id, nextWordState(states[word.id], correct, LocalDate.now().toEpochDay(), produced))
            }, onMet = { word ->
                val day = LocalDate.now().toEpochDay()
                if (word.id !in states) {
                    // A rotation or exit between introduction and quiz must not consume another slot.
                    setState(word.id, WordState(0, day))
                    plan.addNewMet(day, 1)
                    metToday = plan.newMetToday(day)
                }
                if (word.id in priority) {
                    plan.dropPriority(listOf(word.id))
                    priority = plan.priority()
                }
            }, onMark = { word, inAnki ->
                setState(word.id, if (inAnki) WordState(WORD_ANKI_BOX, 0) else alreadyKnownState(LocalDate.now().toEpochDay()))
            }, onDone = { startSession(null) }, onBack = { startSession(null) })
        }
        return
    }

    val play = rememberWordPlayback(Unit)
    V2Scaffold(title = "Words", tab = null, onTab = {}, onBack = onBack) {
        if (wordBank == null) {
            Text("Loading words")
            return@V2Scaffold
        }
        if (words.isEmpty()) {
            Text("The word list could not be opened on this device.")
            return@V2Scaffold
        }
        Text(
            "Learn the words for your units with recordings where available. Words you know come back less often; words you miss are due again today.",
            modifier = Modifier.semantics { testTag = "v2-words-heading" },
        )
        Spacer(Modifier.height(8.dp))
        // Screens sheet: due and new lead, with the start button; the word set, limits and pace sit behind one button.
        val counts = wordCounts(pool, states, today)
        val newLeft = newWordsLeftToday(dailyLimit, metToday)
        val newThisSitting = newWordsThisSitting(counts, newLeft)
        val dueThisSitting = counts.due.coerceAtMost(WORD_SESSION_LIMIT)
        val dueMinutes = (counts.due * WORD_SECONDS_PER_CARD + 59) / 60
        Text("Due now: ${counts.due} · New left today: $newLeft", style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { testTag = "v2-words-due-new" })
        Spacer(Modifier.height(8.dp))
        val canStart = counts.due > 0 || newThisSitting > 0
        V2PrimaryButton(
            when {
                counts.due > 0 && newThisSitting > 0 -> stringResource(R.string.trainer_due_and_new, dueThisSitting, newThisSitting)
                counts.due > 0 -> stringResource(R.string.trainer_due, dueThisSitting)
                else -> "Start: up to $newThisSitting new words"
            },
            { startSession(buildWordSession(pool, states, today, Random.Default, newLimit = newThisSitting, priority = priority,
                canWrite = { writtenNow(it, currentUnit, recognize) })) },
            enabled = canStart,
            tag = "v2-words-start",
        )
        if (!canStart && counts.fresh > 0 && newLeft == 0) V2Status("You have met today's new words. Come back tomorrow, or raise the daily number.")
        else if (!canStart) V2Status("Nothing due in this set today. Pick a bigger set or come back tomorrow.")
        // Audit H2: targets back-planned from the next two paper gates on the binder plan.
        val gateLines = remember(words, states, currentUnit, today) { gatePlanLines(words, states, currentUnit, today) }
        gateLines.forEach { Text(it, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.semantics { testTag = "v2-words-gate" }) }
        var showSettings by rememberSaveable { mutableStateOf(false) }
        V2SecondaryButton(if (showSettings) "Hide word set, limit and pace" else "Word set, daily limit and pace",
            { showSettings = !showSettings }, tag = "v2-words-settings")
        if (showSettings) {
        val reach = remember(words, states, currentUnit) { lookaheadUnit(words, currentUnit, states) }
        WordScope.entries.forEach { option ->
            val label = when (option) {
                WordScope.UNIT -> "Unit $focusUnit words only"
                WordScope.UP_TO_CURRENT -> if (reach > currentUnit) "Units 1 to $currentUnit, previewing to $reach" else "Units 1 to $currentUnit"
                WordScope.ALL -> "All 30 units"
            }
            val count = wordsInScope(words, option, focusUnit, if (option == WordScope.UP_TO_CURRENT) reach else currentUnit).size
            if (option == scope) V2PrimaryButton("$label ($count words)", {}, tag = "v2-words-scope-selected")
            else V2SecondaryButton("$label ($count words)", { scope = option })
        }
        V2Status(
            "Due now: ${counts.due}. New: ${counts.fresh}. Learning: ${counts.learning}. Known: ${counts.known}." +
                if (counts.inAnki > 0) " In Anki: ${counts.inAnki}." else "",
        )
        Text(
            "New words today: $metToday of $dailyLimit." + if (counts.due > 0) " Due words take about $dueMinutes min." else "",
            modifier = Modifier.semantics { testTag = "v2-words-daily" },
        )
        if (dailyLimit > WORD_NEW_PER_SITTING) {
            Text("One sitting brings at most $WORD_NEW_PER_SITTING new words, so a limit of $dailyLimit needs a second, short " +
                "sitting later in the day. Clear due words first each time.")
        }
        val notYetMet = remember(words, states) { wordsNotYetMet(words, states) }
        if (notYetMet > 0) {
            val target = WORD_PACE_DAY.toEpochDay()
            val needed = wordsPerDayNeeded(notYetMet, today)
            val goal = planDay(target)
            val advice = when {
                today > target -> stringResource(R.string.trainer_goal_passed, goal)
                notYetMet > remainingWordSlots(today, metToday, WORD_DAILY_NEW_CHOICES.last()) ->
                    stringResource(R.string.trainer_goal_out_of_reach, goal)
                notYetMet > remainingWordSlots(today, metToday, dailyLimit) ->
                    stringResource(R.string.trainer_goal_limit, goal, dailyLimit, needed)
                else -> stringResource(R.string.trainer_goal_rate, goal, needed)
            }
            Text(
                stringResource(R.string.trainer_goal_remaining, notYetMet, WORD_PACE_LAST_UNIT, advice),
                modifier = Modifier.semantics { testTag = "v2-words-pace" },
            )
        }
        FlowRow(Modifier.fillMaxWidth()) {
            WORD_DAILY_NEW_CHOICES.forEach { choice ->
                TextButton(onClick = {
                    plan.dailyNewLimit = choice
                    dailyLimit = choice
                }, modifier = Modifier.semantics { contentDescription = "$choice new words a day" }) {
                    Text(if (choice == dailyLimit) "$choice a day ✓" else "$choice a day")
                }
            }
        }
        }
        if (priority.isNotEmpty()) Text("Words you tapped in a lesson come first: ${priority.size} waiting.")
        V2SecondaryButton(if (showList) "Hide the word list" else "Show the word list", { showList = !showList }, tag = "v2-words-list")
        if (showList) {
            pool.groupBy { it.unit }.toSortedMap().forEach { (unit, unitWords) ->
                Text("Unit $unit", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
                unitWords.forEach { word ->
                    WordRow(word, states[word.id], play = { word.audioPath?.let { play(it) {} } }, bringBack = {
                        store.remove(word.id)
                        states = states - word.id
                    })
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordRow(word: VocabWord, state: WordState?, play: () -> Unit, bringBack: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        V2LearnerText(word.russian, style = MaterialTheme.typography.titleMedium, russianExample = true)
        Text(word.english, style = MaterialTheme.typography.bodyMedium)
        FlowRow {
            Text(
                when {
                    state == null -> "new"
                    state.inAnki -> "in Anki"
                    state.known -> "known"
                    else -> "learning"
                },
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            )
            if (state?.inAnki == true) TextButton(onClick = bringBack) { Text("Bring back") }
            if (word.audioPath != null) TextButton(onClick = play, modifier = Modifier.semantics { contentDescription = "Play ${word.russian}" }) { Text("Play") }
        }
    }
}

@Composable
private fun V2WordSession(
    cards: List<WordCard>,
    pool: List<VocabWord>,
    note: (VocabWord) -> String?,
    onAnswer: (VocabWord, Boolean, Boolean) -> Unit,
    onMet: (VocabWord) -> Unit,
    onMark: (VocabWord, Boolean) -> Unit,
    onDone: () -> Unit,
    onBack: () -> Unit,
) {
    val byId = remember(pool) { pool.associateBy { it.id } }
    var queue by rememberSaveable(cards, saver = wordQueueSaver(byId)) { mutableStateOf(cards) }
    var index by rememberSaveable(cards) { mutableIntStateOf(0) }
    var right by rememberSaveable(cards) { mutableIntStateOf(0) }
    var asked by rememberSaveable(cards) { mutableIntStateOf(0) }
    // The result is written on Check, before Next. Keep that answer locked after recreation.
    var picked by rememberSaveable(cards, index) { mutableStateOf<String?>(null) }
    var typed by rememberSaveable(cards, index) { mutableStateOf("") }
    var retried by rememberSaveable(cards) { mutableStateOf(setOf<String>()) }
    var firstRight by rememberSaveable(cards) { mutableIntStateOf(0) }
    var toAnki by rememberSaveable(cards) { mutableIntStateOf(0) }
    var known by rememberSaveable(cards) { mutableIntStateOf(0) }
    val card = queue.getOrNull(index)
    val playClip = rememberWordPlayback(index)
    var heard by remember(index) { mutableStateOf(false) }
    var audioFailed by remember(index) { mutableStateOf(false) }
    fun play(word: VocabWord) {
        word.audioPath?.let { path ->
            playClip(path) { success ->
                heard = heard || success
                audioFailed = !success
            }
        }
    }

    V2Scaffold(title = "Words", tab = null, onTab = {}, onBack = onBack) {
        if (card == null) {
            Text("Done. $right of $asked right.", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { testTag = "v2-words-done" })
            // Screens sheet: met, recalled, still due and sent to Anki are counted separately.
            val met = cards.count { it.kind == WordCardKind.MEET } - toAnki - known
            V2Status("New words met: $met · Answers right first time: $firstRight · Still due today: ${retried.size}" +
                (if (known > 0) " · Marked already known: $known" else "") + (if (toAnki > 0) " · Moved to Anki: $toAnki" else ""))
            Text("Missed words are due again today. Words you got right come back at longer intervals.")
            V2PrimaryButton("Back to Words", onDone, tag = "v2-words-finish")
            return@V2Scaffold
        }
        V2Status("Card ${index + 1} of ${queue.size}")
        V2ProgressLine(index + 1, queue.size, Modifier.padding(bottom = 8.dp))
        LaunchedEffect(card, index) {
            if (picked != null) return@LaunchedEffect
            if (card.kind == WordCardKind.MEET) onMet(card.word)
            if (card.kind == WordCardKind.MEET || card.kind == WordCardKind.LISTEN) play(card.word)
        }
        fun advance() { if (queue.getOrNull(index) === card) index += 1 }
        fun answer(correct: Boolean) {
            asked += 1
            if (correct) right += 1
            if (correct && card.word.id !in retried) firstRight += 1
            // The second try at a missed word does not move it: it stays due today.
            if (card.word.id !in retried) onAnswer(card.word, correct, card.kind == WordCardKind.SPELL)
            // A missed word is asked once more at the end of the sitting.
            if (!correct && card.word.id !in retried) {
                retried += card.word.id
                val options = englishOptions(card.word, pool, Random.Default)
                queue = queue + WordCard(card.word, WordCardKind.MEANING, options)
            }
        }
        when (card.kind) {
            WordCardKind.MEET -> {
                Text("New word", style = MaterialTheme.typography.labelLarge)
                V2LearnerText(card.word.russian, style = MaterialTheme.typography.displaySmall, russianExample = true,
                    modifier = Modifier.semantics { testTag = "v2-words-russian" })
                Text(card.word.english, style = MaterialTheme.typography.titleLarge)
                note(card.word)?.let { V2LearnerText(it, modifier = Modifier.semantics { testTag = "v2-words-recognize" }) }
                if (card.word.audioPath != null) V2SecondaryButton("Play again", { play(card.word) }, tag = "v2-words-play")
                if (card.word.audioPath != null) Text("Say it out loud with the recording, then go on.")
                V2PrimaryButton("Next", {
                    onMet(card.word)
                    advance()
                }, tag = "v2-words-next")
                fun mark(inAnki: Boolean) {
                    if (queue.getOrNull(index) !== card) return
                    onMet(card.word)
                    onMark(card.word, inAnki)
                    if (inAnki) toAnki += 1 else known += 1
                    val id = card.word.id
                    queue = queue.filterIndexed { i, c -> i <= index || c.word.id != id }
                    advance()
                }
                V2SecondaryButton("I already know this", { mark(false) }, tag = "v2-words-know")
                TextButton(onClick = { mark(true) }, modifier = Modifier.semantics { testTag = "v2-words-anki" }) {
                    Text("I keep this word in Anki")
                }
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
                    if (audioFailed && !heard) {
                        Text("The recording could not play.")
                        V2SecondaryButton("Skip this word", { advance() })
                    }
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
                        if (picked == null && queue.getOrNull(index) === card) {
                            picked = option
                            answer(option == target)
                            if (card.kind == WordCardKind.MEANING) play(card.word)
                        }
                    }, enabled = card.kind != WordCardKind.LISTEN || heard, tag = "v2-words-option-$i")
                }
                picked?.let { chosen ->
                    WordResult(card.word, chosen == target)
                    V2PrimaryButton("Next", { advance() }, tag = "v2-words-next")
                }
            }
            WordCardKind.SPELL -> {
                Text("Write this in Russian", style = MaterialTheme.typography.labelLarge)
                Text(card.word.english, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { testTag = "v2-words-english" })
                if (needsSpellingHint(card.word, pool)) Text(spellingHint(card.word), style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = typed,
                    onValueChange = { if (picked == null) typed = it },
                    label = { Text("Your answer") },
                    singleLine = true,
                    keyboardOptions = RussianAnswerKeyboardOptions,
                    modifier = Modifier.fillMaxWidth().semantics { testTag = "v2-words-typed" },
                )
                if (picked == null) {
                    fun submit(value: String) {
                        if (picked != null || queue.getOrNull(index) !== card) return
                        picked = value
                        answer(spelledRight(value, card.word))
                        play(card.word)
                    }
                    V2PrimaryButton("Check", { submit(typed) }, enabled = typed.isNotBlank(), tag = "v2-words-check")
                    TextButton(onClick = { submit("") }) { Text("I don't know") }
                } else {
                    WordResult(card.word, picked?.let { spelledRight(it, card.word) } == true)
                    V2PrimaryButton("Next", { advance() }, tag = "v2-words-next")
                }
            }
        }
    }
}

@Composable
private fun WordResult(word: VocabWord, correct: Boolean) {
    Column(Modifier.padding(vertical = 8.dp)) {
        Text(if (correct) "Right." else "Not quite. This word is due again today.", style = MaterialTheme.typography.titleMedium)
        V2LearnerText(word.russian, style = MaterialTheme.typography.headlineSmall, russianExample = true)
        Text(word.english)
    }
}
