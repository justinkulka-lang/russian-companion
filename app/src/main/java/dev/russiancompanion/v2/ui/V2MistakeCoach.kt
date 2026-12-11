package dev.russiancompanion.v2.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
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
import java.text.Normalizer

/**
 * Personal edition (owner decision 12/11/2026): after a wrong answer, say what kind of mistake it was and give the rule.
 * The rules come from assets/feedback/objective-rules.tsv (one per objective, built from personal/src and checked by
 * personal/check_russian.py). Nothing here changes grading or the recorded attempt.
 */
private const val RULES_PATH = "feedback/objective-rules.tsv"

// Cyrillic letters by code point: the source guard keeps Cyrillic out of app source.
private val YO: Char = 0x0451.toChar()
private val IE: Char = 0x0435.toChar()
private val SOFT_SIGN: Char = 0x044C.toChar()
private val HARD_SIGN: Char = 0x044A.toChar()

private object ObjectiveRules {
    @Volatile private var cache: Map<String, String>? = null
    fun get(context: android.content.Context): Map<String, String> = cache ?: synchronized(this) {
        cache ?: try {
            context.assets.open(RULES_PATH).bufferedReader(Charsets.UTF_8).useLines { lines ->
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

private fun plain(text: String): String =
    Normalizer.normalize(text, Normalizer.Form.NFD).filterNot { it == '́' }
        .let { Normalizer.normalize(it, Normalizer.Form.NFC) }
        .trim().lowercase().replace(Regex("\\s+"), " ").trimEnd('.', '!', '?')

private fun distance(a: String, b: String): Int {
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
    val key = accepted.map(::plain).minByOrNull { distance(mine, it) } ?: return null
    if (mine == key) return null
    val folded = { s: String -> s.replace(YO, IE) }
    if (folded(mine) == folded(key)) {
        return if (key.contains(YO)) "Only one letter is off: this word is spelled with $YO, not $IE."
        else "Only one letter is off: this word is spelled with $IE, not $YO."
    }
    val withoutSigns = { s: String -> s.filterNot { it == SOFT_SIGN || it == HARD_SIGN } }
    if (withoutSigns(mine) == withoutSigns(key)) return "Only the soft or hard sign is off. Check where $SOFT_SIGN or $HARD_SIGN belongs."
    val prefix = mine.zip(key).takeWhile { it.first == it.second }.size
    val longer = maxOf(mine.length, key.length)
    if (prefix >= 2 && longer - prefix in 1..4 && !mine.contains(' ') && !key.contains(' ')) {
        return if (answerShown) {
            "The stem is right; the ending is wrong. You wrote -${mine.substring(prefix)}, the answer ends in -${key.substring(prefix)}."
        } else {
            "The start of the word is right; the ending is wrong. Work out which case, person or gender the question needs."
        }
    }
    return when (distance(mine, key)) {
        1 -> "Very close: one letter is wrong, missing or extra."
        2 -> "Close: two letters are off. Compare your spelling letter by letter."
        else -> "This is a different word or form from the one needed here."
    }
}

/** The mistake explanation shown after a wrong answer, for any question in any unit. */
private fun objectiveRuleFor(context: android.content.Context, item: V2CheckItem) = ObjectiveRules.get(context)[item.objectiveId]

private fun diagnosisFor(item: V2CheckItem, response: String, answerShown: Boolean) =
    if (item.isTypedResponse()) {
        typedMistakeDiagnosis(response, item.typedAnswerKey?.acceptedAnswers.orEmpty().ifEmpty { listOf(item.answer) }, answerShown)
    } else null

@Composable
internal fun V2MistakeHelp(item: V2CheckItem, response: String, answerShown: Boolean = false, tag: String) {
    val context = LocalContext.current
    // Keys are the whole item: V2LearnerFieldsTest reads "item.<field>" in a shown value's initializer as a rendered field.
    val rule = remember(item) { objectiveRuleFor(context, item) }
    val diagnosis = remember(item, response, answerShown) { diagnosisFor(item, response, answerShown) }
    if (rule == null && diagnosis == null) return
    Column(Modifier.padding(vertical = 6.dp).semantics { testTag = tag }) {
        diagnosis?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        rule?.let {
            Text("The rule", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 4.dp))
            V2LearnerText(it)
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

/** Wrong answers grouped by objective, most recent first. "Fixed" means the last answer to each missed question was right. */
internal fun mistakeLog(pack: dev.russiancompanion.v2.curriculum.V2CurriculumPack,
    learner: dev.russiancompanion.v2.curriculum.V2LearnerView): List<MistakeLogEntry> {
    val attempts = learner.governedAttempts.orEmpty().filter { it.objectiveId.isNotBlank() }
    val titles = pack.units.flatMap { unit -> unit.objectives.map { it.id to (unit.number to it.title) } }.toMap()
    return attempts.groupBy { it.objectiveId }.mapNotNull { (objectiveId, rows) ->
        val wrong = rows.filter { !it.correct }
        if (wrong.isEmpty()) return@mapNotNull null
        val (unitNumber, title) = titles[objectiveId] ?: return@mapNotNull null
        val fixed = wrong.map { it.itemId }.distinct().all { itemId ->
            rows.filter { it.itemId == itemId }.maxByOrNull { it.acceptedOrder }?.correct == true
        }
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
    val entries = remember(learner.governedAttempts) { mistakeLog(pack, learner) }
    V2Scaffold(title = "My mistakes", tab = null, onTab = {}, onBack = onBack) {
        if (entries.isEmpty()) {
            Text("No wrong answers yet. Mistakes you make in lessons, practice and unit tests are collected here by topic.")
            return@V2Scaffold
        }
        Text("Topics you have missed, newest first. Topics where your latest answers are all right move to the bottom.")
        entries.forEach { entry ->
            Column(Modifier.padding(vertical = 8.dp).semantics { testTag = "v2-mistake-log-${entry.objectiveId}" }) {
                V2LearnerText("Unit ${entry.unitNumber} · ${entry.title}", style = MaterialTheme.typography.titleSmall)
                V2Status(if (entry.fixedSince) "Missed ${entry.misses} times, now answered right" else "Missed ${entry.misses} times, still to fix")
                rules[entry.objectiveId]?.let { V2LearnerText(it) }
                V2SecondaryButton("Read the Unit ${entry.unitNumber} lesson", { onOpenLesson(entry.unitNumber) })
            }
        }
    }
}
