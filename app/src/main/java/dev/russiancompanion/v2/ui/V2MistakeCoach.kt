package dev.russiancompanion.v2.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import dev.russiancompanion.v2.curriculum.V2CheckItem
import dev.russiancompanion.v2.curriculum.isTypedResponse
import dev.russiancompanion.v2.curriculum.item
import dev.russiancompanion.v2.curriculum.attemptMatchesCurrentOptional
import dev.russiancompanion.v2.curriculum.attemptSuppliesStepSelection
import dev.russiancompanion.v2.curriculum.OPTIONAL_PRACTICE
import java.text.Normalizer

/**
 * Personal edition (owner decision 12/11/2026): after a wrong answer, say what kind of mistake it was and give the rule.
 * The rules come from assets/feedback/objective-rules.tsv (one per objective, built from personal/src and checked by
 * personal/check_russian.py). Nothing here changes grading or the recorded attempt.
 */
private const val RULES_PATH = "feedback/objective-rules.tsv"

private val YO = 0x0451.toChar()
private val IE = 0x0435.toChar()
private val SOFT_SIGN = 0x044C.toChar()
private val HARD_SIGN = 0x044A.toChar()

private open class TabbedAsset(private val path: String) {
    @Volatile private var cache: Map<String, String>? = null
    fun get(context: android.content.Context): Map<String, String> = cache ?: synchronized(this) {
        cache ?: try {
            context.assets.open(path).bufferedReader(Charsets.UTF_8).useLines { lines ->
                lines.mapNotNull { line ->
                    val tab = line.indexOf('\t')
                    if (tab <= 0) null else line.substring(0, tab) to line.substring(tab + 1).trim()
                }.toMap()
            }
        } catch (_: java.io.IOException) {
            emptyMap()
        }.also { cache = it }
    }
}

private object ObjectiveRules : TabbedAsset(RULES_PATH)

/** Audit M2: each checked topic's default binder code, by objective ID (assets/feedback/error-codes.tsv). */
private object ErrorCodes : TabbedAsset(ERROR_CODES_PATH)

internal const val ERROR_CODES_PATH = "feedback/error-codes.tsv"

private fun plain(text: String): String =
    Normalizer.normalize(text, Normalizer.Form.NFD).filterNot { it == '\u0301' }
        .let { Normalizer.normalize(it, Normalizer.Form.NFC) }
        .trim().lowercase().replace(Regex("\\s+"), " ").trimEnd('.', '!', '?')

private fun distance(a: String, b: String): Int {
    if (kotlin.math.abs(a.length - b.length) > 2) return 3
    val previous = IntArray(b.length + 1) { it }
    val current = IntArray(b.length + 1)
    for (i in 1..a.length) {
        current[0] = i
        for (j in 1..b.length) {
            val cost = if (a[i - 1] == b[j - 1]) 0 else 1
            current[j] = minOf(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + cost)
        }
        current.copyInto(previous)
    }
    return previous[b.length]
}

/** What kind of mistake a typed answer is, compared with the closest accepted answer. Null when nothing useful can be said. */
internal fun typedMistakeDiagnosis(response: String, accepted: List<String>, answerShown: Boolean): String? {
    val mine = plain(response)
    if (mine.isEmpty() || accepted.isEmpty()) return null
    val keys = accepted.map(::plain)
    if (mine in keys) return null
    val folded = { s: String -> s.replace(YO, IE) }
    if (keys.any { folded(mine) == folded(it) }) {
        return "Check which words need the two dots over the letter."
    }
    val withoutSigns = { s: String -> s.filterNot { it == SOFT_SIGN || it == HARD_SIGN } }
    if (keys.any { withoutSigns(mine) == withoutSigns(it) }) {
        return "Check where the soft sign or hard sign belongs."
    }
    return when (keys.minOf { distance(mine, it) }) {
        1 -> "The spelling differs by one character. Check the word and its form."
        2 -> "The spelling differs by two characters. Check the word and its form."
        else -> if (answerShown) "Compare your answer with the example above." else null
    }
}

/** The mistake explanation shown after a wrong answer, for any question in any unit. */
@Composable
internal fun V2MistakeHelp(item: V2CheckItem, response: String, answerShown: Boolean = false, tag: String) {
    val context = LocalContext.current
    val rule = remember(item.objectiveId) { ObjectiveRules.get(context)[item.objectiveId] }
    val diagnosis = remember(item.id, response, answerShown) {
        if (item.isTypedResponse()) {
            typedMistakeDiagnosis(response, item.typedAnswerKey?.acceptedAnswers.orEmpty().ifEmpty { listOf(item.answer) }, answerShown)
        } else null
    }
    if (rule == null && diagnosis == null) return
    // Screens sheet: one corrective distinction first; the full rule waits behind a button so the retry stays in view.
    var ruleOpen by androidx.compose.runtime.saveable.rememberSaveable(item.id) { androidx.compose.runtime.mutableStateOf(false) }
    Column(Modifier.padding(vertical = 6.dp).semantics { testTag = tag }) {
        diagnosis?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        rule?.let {
            androidx.compose.material3.TextButton(
                onClick = { ruleOpen = !ruleOpen },
                modifier = Modifier.heightIn(min = 48.dp).semantics { testTag = "$tag-rule-toggle" },
            ) { Text(if (ruleOpen) "Hide the rule" else "Show the rule") }
            if (ruleOpen) V2LearnerText(it)
        }
    }
}

internal data class MistakeLogEntry(
    val objectiveId: String,
    val unitNumber: Int,
    val title: String,
    val misses: Int,
    val fixedSince: Boolean,
    val lastOrder: Long,
)

/**
 * Binder self-audit 12/15/2026: the binder's error codes (Study Guide rev 17, p. 8), first in the mistake log's Rule
 * column: C case, A aspect, G agreement, V verb form, S spelling, W word choice, O word order, P pronunciation or stress,
 * L listening. The app suggests one from the topic's title; the learner can overrule it in the paper log.
 */
internal fun binderErrorCode(title: String): Char {
    val t = title.lowercase()
    fun has(vararg words: String) = words.any { it in t }
    return when {
        has("aspect", "perfective", "aspect pair", "genuine aspect") -> 'A'
        has("agree", "agreement") -> 'G'
        has("genitive", "dative", "accusative", "instrumental", "prepositional", "nominative", "case", "object",
            "possession", "absence", "his, her") -> 'C'
        has("tense", "present form", "past", "future", "conjugat", "verb", "request", "infinitive", "motion", "conditional",
            "obligation", "imperative") -> 'V'
        has("word order") -> 'O'
        has("stress", "pronunciation", "intonation", "sound") -> 'P'
        has("listen", "heard") -> 'L'
        has("letter", "print", "alphabet", "spelling", "cyrillic", "vowel", "plural spelling") -> 'S'
        else -> 'W'
    }
}

/** A topic's code: its objective's default where one is set, otherwise a guess from the title. */
internal fun binderErrorCode(entry: MistakeLogEntry, codes: Map<String, String>): Char =
    codes[entry.objectiveId]?.firstOrNull()?.takeIf { it in "CAGVSWOPL" } ?: binderErrorCode(entry.title)

/** Audit M2: the code with the most wrong answers in one unit, fixed or not; null when there are none. */
internal fun topBinderCode(entries: List<MistakeLogEntry>, unitNumber: Int, codes: Map<String, String> = emptyMap()): Char? =
    entries.filter { it.unitNumber == unitNumber }
        .groupBy { binderErrorCode(it, codes) }.mapValues { (_, list) -> list.sumOf { it.misses } }
        .maxByOrNull { it.value }?.key

/** Wrong answers grouped by objective, most recent first. "Fixed" means the last answer to each missed question was right. */
internal fun mistakeLog(pack: dev.russiancompanion.v2.curriculum.V2CurriculumPack,
    learner: dev.russiancompanion.v2.curriculum.V2LearnerView): List<MistakeLogEntry> {
    val checked = mutableMapOf<dev.russiancompanion.v2.curriculum.GovernedAttemptView, Boolean>()
    val attempts = learner.governedAttempts.orEmpty().filter { attempt ->
        if (attempt.acceptedOrder <= 0) return@filter false
        // Repeated identical answers use the same content identity, regardless of when they were saved.
        val evidence = attempt.copy(id = String(), recordedAtLocal = String(), acceptedOrder = 0)
        checked.getOrPut(evidence) {
            pack.item(attempt.itemId)?.objectiveId == attempt.objectiveId &&
                if (attempt.attemptRole == OPTIONAL_PRACTICE) attemptMatchesCurrentOptional(attempt, pack, attempt.stepId)
                else attemptSuppliesStepSelection(attempt, pack, attempt.stepId)
        }
    }
    val titles = pack.units.flatMap { unit -> unit.objectives.map { it.id to (unit.number to it.title) } }.toMap()
    return attempts.groupBy { it.objectiveId }.mapNotNull { (objectiveId, rows) ->
        val wrong = rows.filter { !it.correct }
        if (wrong.isEmpty()) return@mapNotNull null
        val (unitNumber, title) = titles[objectiveId] ?: return@mapNotNull null
        val latest = rows.groupingBy { it.itemId }.reduce { _, earlier, later ->
            if (earlier.acceptedOrder >= later.acceptedOrder) earlier else later
        }
        val fixed = wrong.all { latest[it.itemId]?.correct == true }
        MistakeLogEntry(objectiveId, unitNumber, title, wrong.size, fixed, wrong.maxOf { it.acceptedOrder })
    }.sortedWith(compareBy<MistakeLogEntry>({ it.fixedSince }, { -it.lastOrder }))
}

@Composable
internal fun V2MistakeLogScreen(
    pack: dev.russiancompanion.v2.curriculum.V2CurriculumPack,
    learner: dev.russiancompanion.v2.curriculum.V2LearnerView,
    onBack: () -> Unit,
    onOpenLesson: (Int) -> Unit,
) {
    val context = LocalContext.current
    val rules = remember { ObjectiveRules.get(context) }
    val codes = remember { ErrorCodes.get(context) }
    val entries = rememberGoverned(pack, learner, label = "mistake-log") { mistakeLog(pack, learner) }
    V2Scaffold(title = "My mistakes", tab = null, onTab = {}, onBack = onBack) {
        if (entries == null) {
            Text("Loading your mistakes")
            return@V2Scaffold
        }
        if (entries.isEmpty()) {
            Text("No wrong answers yet. Mistakes you make in lessons and the practice labs are collected here by topic.")
            return@V2Scaffold
        }
        // Screens sheet: this unit first, with counts; every unit stays one tap away.
        var allUnits by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
        val unitNow = learner.currentUnitNumber
        val shown = if (allUnits) entries else entries.filter { it.unitNumber == unitNow }
        val openHere = entries.count { it.unitNumber == unitNow && !it.fixedSince }
        val openAll = entries.count { !it.fixedSince }
        V2Status("Unit $unitNow: ${entries.count { it.unitNumber == unitNow }} topics missed, $openHere still open. " +
            "All units: ${entries.size} topics, $openAll still open.")
        V2SecondaryButton(if (allUnits) "Show Unit $unitNow only" else "Show every unit", { allUnits = !allUnits },
            tag = "v2-mistake-log-scope")
        Text("Newest first; topics you now answer right move to the bottom. Each shows your binder's error code (C case, " +
            "A aspect, G agreement, V verb form, S spelling, W word choice, O word order, P pronunciation or stress, " +
            "L listening) for your paper mistake log.")
        if (shown.isEmpty()) V2Status("No missed topics in Unit $unitNow. Show every unit to see earlier ones.")
        shown.map { it.unitNumber }.distinct().sorted().forEach { unit ->
            topBinderCode(entries, unit, codes)?.let { code ->
                val open = entries.count { it.unitNumber == unit && !it.fixedSince }
                V2Status("Unit $unit: code $code is the most common open app topic ($open topics still open). Use your paper " +
                    "log to pick the exercise.")
            }
        }
        shown.forEach { entry ->
            Column(Modifier.padding(vertical = 8.dp).semantics { testTag = "v2-mistake-log-${entry.objectiveId}" }) {
                V2LearnerText("Unit ${entry.unitNumber} · ${binderErrorCode(entry, codes)} · ${entry.title}", style = MaterialTheme.typography.titleSmall)
                V2Status(if (entry.fixedSince) "Missed ${entry.misses} times, now answered right" else "Missed ${entry.misses} times, still to fix")
                rules[entry.objectiveId]?.let { V2LearnerText(it) }
                if (!entry.fixedSince) V2SecondaryButton("Retry: read the Unit ${entry.unitNumber} lesson, then answer again",
                    { onOpenLesson(entry.unitNumber) })
            }
        }
    }
}
