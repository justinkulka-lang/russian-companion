package dev.russiancompanion.v2.ui

import android.content.Context
import android.os.SystemClock
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import java.time.LocalDate
import kotlin.random.Random

/**
 * Binder self-audit 12/15/2026: the Alphabet check of Study Guide rev 17 (p. 5). Part 1 is the 33 letters in mixed
 * order, Part 2 is 20 words; each is answered in the binder's decoding code (assets/alphabet/code.tsv). A word is right
 * only if every letter is; capitals and stress do not count. Form A (end of Lesson 1) is practice; Form B (end of
 * Lesson 2) is part of the Lesson 2 gate: 33 of 33 letters and at least 18 of 20 words.
 */
internal const val ALPHABET_CODE_PATH = "alphabet/code.tsv"
internal const val ALPHABET_CHECK_WORDS = 20
internal const val ALPHABET_GATE_WORDS = 18

internal fun parseAlphabetCode(text: String): Map<Char, String> = text.lineSequence()
    .filter { it.isNotBlank() && !it.startsWith("#") }
    .mapNotNull { line -> line.split('\t').takeIf { it.size == 2 && it[0].length == 1 }?.let { it[0][0] to it[1] } }
    .toMap()

internal fun readAlphabetCode(context: Context): Map<Char, String> = try {
    context.assets.open(ALPHABET_CODE_PATH).bufferedReader(Charsets.UTF_8).use { parseAlphabetCode(it.readText()) }
} catch (_: java.io.IOException) {
    emptyMap()
}

/** The decoding code of a word: lower case, stress marks dropped; null when a character has no code. */
internal fun alphabetCodeOf(word: String, code: Map<Char, String>): String? {
    val plain = java.text.Normalizer.normalize(word.lowercase(), java.text.Normalizer.Form.NFD).replace("́", "")
    val letters = java.text.Normalizer.normalize(plain, java.text.Normalizer.Form.NFC)
    val out = StringBuilder()
    for (c in letters) out.append(code[c] ?: return null)
    return out.toString()
}

/** A typed code is right when it matches exactly, ignoring capitals, spaces and the kind of apostrophe or quote. */
internal fun alphabetAnswerRight(typed: String, expected: String): Boolean {
    fun norm(s: String) = s.trim().lowercase().replace(" ", "")
        .replace('’', '\'').replace('‘', '\'').replace('“', '"').replace('”', '"')
    return norm(typed) == norm(expected)
}

internal data class AlphabetCheckItem(val shown: String, val code: String, val isLetter: Boolean)

/** One form: the 33 letters shuffled, then 20 single words from Units 1-2 that the code can spell. */
internal fun buildAlphabetCheck(code: Map<Char, String>, words: List<VocabWord>, random: Random): List<AlphabetCheckItem> {
    val letters = code.entries.shuffled(random).map { (letter, c) ->
        AlphabetCheckItem(letter.uppercaseChar().toString() + " " + letter, c, isLetter = true)
    }
    val pool = words.asSequence().filter { it.unit <= 2 && ' ' !in it.russian.trim() && '-' !in it.russian }
        .mapNotNull { w -> alphabetCodeOf(w.russian.trim(), code)?.let { c -> AlphabetCheckItem(w.russian.trim(), c, isLetter = false) } }
        .distinctBy { it.code }.toList()
    return letters + pool.shuffled(random).take(ALPHABET_CHECK_WORDS)
}

internal fun alphabetGatePassed(lettersRight: Int, letters: Int, wordsRight: Int): Boolean =
    letters > 0 && lettersRight == letters && wordsRight >= ALPHABET_GATE_WORDS

/** Attempts, newest last: day, letters right, words right, minutes. */
internal class AlphabetCheckStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    fun attempts(): List<List<Long>> = prefs.getString(KEY, null).orEmpty().split('\n').filter { it.isNotBlank() }
        .mapNotNull { line -> line.split(',').mapNotNull { it.toLongOrNull() }.takeIf { it.size == 4 } }
    fun add(day: Long, letters: Int, words: Int, minutes: Long) {
        val all = attempts() + listOf(listOf(day, letters.toLong(), words.toLong(), minutes))
        prefs.edit().putString(KEY, all.takeLast(20).joinToString("\n") { it.joinToString(",") }).apply()
    }
    private companion object {
        const val PREFS_NAME = "alphabet_check"
        const val KEY = "attempts"
    }
}

@Composable
internal fun V2AlphabetCheckScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val code = remember { readAlphabetCode(context) }
    val store = remember { AlphabetCheckStore(context) }
    var seed by rememberSaveable { mutableStateOf<Long?>(null) }
    var answers by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var typed by rememberSaveable { mutableStateOf("") }
    var startedAt by rememberSaveable { mutableLongStateOf(0L) }
    var minutes by rememberSaveable { mutableLongStateOf(-1L) }
    var saved by rememberSaveable { mutableIntStateOf(0) }
    val items = remember(seed) { seed?.let { buildAlphabetCheck(code, VocabBank.get(context), Random(it)) }.orEmpty() }
    V2Scaffold(title = "Alphabet check", tab = null, onTab = {}, onBack = onBack) {
        if (seed == null || items.isEmpty()) {
            Text("The check from your binder: the 33 letters in mixed order, then 20 words. Type each one in the binder's " +
                "decoding code (Unit 1 shows it). Work without the chart and note your time.")
            Text("Form A at the end of Unit 1 is practice. Form B at the end of Unit 2 is part of the gate: 33 of 33 letters " +
                "and at least 18 of 20 words.", modifier = Modifier.semantics { testTag = "v2-abc-intro" })
            store.attempts().lastOrNull()?.let { last ->
                V2Status("Last check: letters ${last[1]} of 33, words ${last[2]} of $ALPHABET_CHECK_WORDS, ${last[3]} min.")
            }
            V2PrimaryButton("Start the check", {
                seed = Random.nextLong()
                answers = emptyList()
                typed = ""
                minutes = -1
                startedAt = SystemClock.elapsedRealtime()
            }, enabled = code.size == 33, tag = "v2-abc-start")
            return@V2Scaffold
        }
        if (answers.size >= items.size) {
            val letterItems = items.filter { it.isLetter }
            val lettersRight = letterItems.indices.count { alphabetAnswerRight(answers[it], letterItems[it].code) }
            val wordItems = items.filterNot { it.isLetter }
            val wordsRight = wordItems.indices.count { alphabetAnswerRight(answers[letterItems.size + it], wordItems[it].code) }
            if (minutes < 0) minutes = ((SystemClock.elapsedRealtime() - startedAt) / 60_000L).coerceAtLeast(0L)
            if (saved == 0) {
                store.add(LocalDate.now().toEpochDay(), lettersRight, wordsRight, minutes)
                saved = 1
            }
            Text("Your result", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            V2Status("Letters $lettersRight of ${letterItems.size} · words $wordsRight of ${wordItems.size} · $minutes min")
            Text(if (alphabetGatePassed(lettersRight, letterItems.size, wordsRight)) "This meets the Form B gate."
                else "Below the Form B gate. Replay FAST 1's tracks for each missed letter, write it with the chart covered, then retake.",
                modifier = Modifier.semantics { testTag = "v2-abc-result" })
            val missed = letterItems.indices.filterNot { alphabetAnswerRight(answers[it], letterItems[it].code) }
            if (missed.isNotEmpty()) {
                Text("Letters to log in your mistake log:", style = MaterialTheme.typography.titleSmall)
                missed.forEach { i -> Text("${letterItems[i].shown} = ${letterItems[i].code} (you typed \"${answers[i]}\")") }
            }
            wordItems.indices.filterNot { alphabetAnswerRight(answers[letterItems.size + it], wordItems[it].code) }.forEach { i ->
                Text("${wordItems[i].shown} = ${wordItems[i].code}")
            }
            V2PrimaryButton("Done", { seed = null; saved = 0 }, tag = "v2-abc-done")
            return@V2Scaffold
        }
        val item = items[answers.size]
        val letterCount = items.count { it.isLetter }
        V2Status(if (item.isLetter) "Part 1, letter ${answers.size + 1} of $letterCount"
            else "Part 2, word ${answers.size - letterCount + 1} of ${items.size - letterCount}")
        V2LearnerText(item.shown, style = MaterialTheme.typography.headlineMedium, russianExample = true)
        OutlinedTextField(
            value = typed,
            onValueChange = { typed = it },
            label = { Text("Decoding code") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().semantics { testTag = "v2-abc-input" },
        )
        V2PrimaryButton("Next", {
            answers = answers + typed
            typed = ""
        }, enabled = typed.isNotBlank(), tag = "v2-abc-next")
    }
}
