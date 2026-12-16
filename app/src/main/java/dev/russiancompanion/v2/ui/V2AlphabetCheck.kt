package dev.russiancompanion.v2.ui

import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
    val plain = java.text.Normalizer.normalize(word.lowercase(), java.text.Normalizer.Form.NFD).replace("\u0301", "")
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

internal const val ALPHABET_FORMS_PATH = "alphabet/forms.tsv"

/** The binder's printed forms (assets/alphabet/forms.tsv): form name to its 33 letters then 20 words, in binder order. */
internal fun parseAlphabetForms(text: String): Map<String, List<Pair<Boolean, String>>> = text.lineSequence()
    .filter { it.isNotBlank() && !it.startsWith("#") }
    .mapNotNull { line -> line.split('\t').takeIf { it.size == 3 && (it[1] == "L" || it[1] == "W") } }
    .groupBy({ it[0] }, { (it[1] == "L") to it[2] })

internal fun readAlphabetForms(context: Context): Map<String, List<Pair<Boolean, String>>> = try {
    context.assets.open(ALPHABET_FORMS_PATH).bufferedReader(Charsets.UTF_8).use { parseAlphabetForms(it.readText()) }
} catch (_: java.io.IOException) {
    emptyMap()
}

/** One binder form as check items; empty when any letter or word has no code. */
internal fun buildAlphabetForm(code: Map<Char, String>, rows: List<Pair<Boolean, String>>): List<AlphabetCheckItem> {
    val items = rows.map { (isLetter, text) -> alphabetCodeOf(text, code)?.let { AlphabetCheckItem(text, it, isLetter) } }
    return if (items.any { it == null }) emptyList() else items.filterNotNull().sortedBy { !it.isLetter }
}

internal fun alphabetGatePassed(lettersRight: Int, letters: Int, wordsRight: Int): Boolean =
    letters > 0 && lettersRight == letters && wordsRight >= ALPHABET_GATE_WORDS

/** One finished check. Form: "" mixed practice, or the binder form A, B or C. Minutes are elapsed, breaks included. */
internal data class AlphabetAttempt(val id: Long, val day: Long, val letters: Int, val words: Int, val minutes: Long, val form: String)

internal fun parseAlphabetAttempt(line: String): AlphabetAttempt? {
    val c = line.split(',')
    return when (c.size) {
        // Before 12/16/2026: day, letters, words, minutes.
        4 -> c.map { it.toLongOrNull() ?: return null }.let { AlphabetAttempt(0L, it[0], it[1].toInt(), it[2].toInt(), it[3], "") }
        6 -> AlphabetAttempt(c[0].toLongOrNull() ?: return null, c[1].toLongOrNull() ?: return null, c[2].toIntOrNull() ?: return null,
            c[3].toIntOrNull() ?: return null, c[4].toLongOrNull() ?: return null, c[5].takeIf { it in setOf("", "A", "B", "C") } ?: return null)
        else -> null
    }
}

/** Codex audit M8: one keyed record per attempt, written when the last answer is entered; saving again replaces it. */
internal class AlphabetCheckStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    fun attempts(): List<AlphabetAttempt> = prefs.getString(KEY, null).orEmpty().split('\n').filter { it.isNotBlank() }
        .mapNotNull(::parseAlphabetAttempt)
    fun save(attempt: AlphabetAttempt) {
        val all = attempts().filterNot { it.id != 0L && it.id == attempt.id } + attempt
        prefs.edit().putString(KEY, all.takeLast(20).joinToString("\n") {
            listOf(it.id, it.day, it.letters, it.words, it.minutes, it.form).joinToString(",")
        }).apply()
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
    val forms = remember { readAlphabetForms(context) }
    var form by rememberSaveable { mutableStateOf("") }
    val store = remember { AlphabetCheckStore(context) }
    var seed by rememberSaveable { mutableStateOf<Long?>(null) }
    var answers by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var typed by rememberSaveable { mutableStateOf("") }
    var startedAt by rememberSaveable { mutableLongStateOf(0L) }
    var minutes by rememberSaveable { mutableLongStateOf(-1L) }
    val items = remember(seed, form) {
        val rows = forms[form]
        when {
            seed == null -> emptyList()
            rows != null -> buildAlphabetForm(code, rows)
            else -> buildAlphabetCheck(code, VocabBank.get(context), Random(seed ?: 0L))
        }
    }
    // Screens sheet: leaving mid-check asks once, so a stray back tap does not end the attempt.
    val midCheck = seed != null && items.isNotEmpty() && answers.size < items.size
    var leaveAsked by remember(seed) { mutableStateOf(false) }
    val back: () -> Unit = {
        if (midCheck && !leaveAsked) {
            leaveAsked = true
        } else {
            onBack()
        }
    }
    androidx.activity.compose.BackHandler(enabled = midCheck) { back() }
    V2Scaffold(title = "Alphabet check", tab = null, onTab = {}, onBack = back) {
        if (leaveAsked && midCheck) Text("Leave now and this attempt is not saved. Tap back again to leave.",
            style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { testTag = "v2-abc-leave-warning" })
        if (seed == null || items.isEmpty()) {
            Text("The check from your binder: the 33 letters in mixed order, then 20 words. Type each one in the binder's " +
                "decoding code (Unit 1 shows it). Work without the chart and note your time.")
            Text("Form A at the end of Unit 1 is practice. Form B at the end of Unit 2 is part of the gate: 33 of 33 letters " +
                "and at least 18 of 20 words.", modifier = Modifier.semantics { testTag = "v2-abc-intro" })
            store.attempts().lastOrNull()?.let { last ->
                val what = if (last.form.isEmpty()) "mixed practice" else "Form ${last.form}"
                V2Status("Last check ($what, ${planDay(last.day)}): letters ${last.letters} of 33, words ${last.words} of " +
                    "$ALPHABET_CHECK_WORDS, ${last.minutes} min elapsed.")
            }
            Text("Forms A, B and C are the same letters and words as your binder's printed forms. Keep the binder form " +
                "you have not done yet closed, and use mixed practice for extra runs.")
            listOf(
                Triple("A", "Form A (practice, end of Unit 1)", "v2-abc-form-a"),
                Triple("", "Practice against the Form B standard (mixed words)", "v2-abc-start"),
                Triple("B", "Form B (Unit 2 gate)", "v2-abc-form-b"),
                Triple("C", "Form C (retake)", "v2-abc-form-c"),
            ).forEach { (name, label, tag) ->
                if (name == "A") Text("Practice", style = MaterialTheme.typography.titleSmall, modifier = Modifier.semantics { heading() })
                if (name == "B") Text("Gate: the last sitting of Lesson 2 on your binder sheet", style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.semantics { heading() })
                V2PrimaryButton(label, {
                    form = name
                    seed = Random.nextLong()
                    answers = emptyList()
                    typed = ""
                    minutes = -1
                    startedAt = System.currentTimeMillis()
                }, enabled = code.size == 33 && (name.isEmpty() || forms[name]?.size == 53),
                    tag = tag)
            }
            return@V2Scaffold
        }
        if (answers.size >= items.size) {
            val letterItems = items.filter { it.isLetter }
            val lettersRight = letterItems.indices.count { alphabetAnswerRight(answers[it], letterItems[it].code) }
            val wordItems = items.filterNot { it.isLetter }
            val wordsRight = wordItems.indices.count { alphabetAnswerRight(answers[letterItems.size + it], wordItems[it].code) }
            Text("Your result", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            V2Status("Letters $lettersRight of ${letterItems.size} · words $wordsRight of ${wordItems.size} · " +
                "${minutes.coerceAtLeast(0)} min elapsed, breaks included")
            val passed = alphabetGatePassed(lettersRight, letterItems.size, wordsRight)
            V2Status(if (form == "B" || form == "C") "Gate attempt (Form $form)" else if (form == "A") "Practice (Form A)" else "Practice (mixed words)")
            Text(when {
                    passed && form == "B" -> "This meets the Form B pass mark. The paper Form B is the actual gate: record that " +
                        "result on your Lesson 2 sheet."
                    passed -> "Practice threshold reached. Record the actual gate on your Lesson 2 sheet."
                    else -> "Below the binder's pass mark. Replay FAST 1's tracks for each missed letter, write it with the " +
                        "chart covered, then retake."
                }, modifier = Modifier.semantics { testTag = "v2-abc-result" })
            val missed = letterItems.indices.filterNot { alphabetAnswerRight(answers[it], letterItems[it].code) }
            val missedWords = wordItems.indices.filterNot { alphabetAnswerRight(answers[letterItems.size + it], wordItems[it].code) }
            var showLetters by rememberSaveable(seed) { mutableStateOf(false) }
            var showWords by rememberSaveable(seed) { mutableStateOf(false) }
            if (missed.isNotEmpty()) {
                V2SecondaryButton(if (showLetters) "Hide missed letters" else "Missed letters (${missed.size})", { showLetters = !showLetters },
                    tag = "v2-abc-show-letters")
                if (showLetters) {
                    Text("Letters to log in your mistake log:", style = MaterialTheme.typography.titleSmall)
                    missed.forEach { i -> Text("${letterItems[i].shown} = ${letterItems[i].code} (you typed \"${answers[i]}\")") }
                }
            }
            if (missedWords.isNotEmpty()) {
                V2SecondaryButton(if (showWords) "Hide missed words" else "Missed words (${missedWords.size})", { showWords = !showWords },
                    tag = "v2-abc-show-words")
                if (showWords) missedWords.forEach { i -> Text("${wordItems[i].shown} = ${wordItems[i].code}") }
            }
            V2PrimaryButton("Done", { seed = null }, tag = "v2-abc-done")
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
            if (answers.size >= items.size) {
                // The result is saved once, here, keyed by this attempt; a restored screen never writes it again.
                minutes = ((System.currentTimeMillis() - startedAt) / 60_000L).coerceIn(0L, 600L)
                val letterItems = items.filter { it.isLetter }
                val wordItems = items.filterNot { it.isLetter }
                store.save(AlphabetAttempt(seed ?: 0L, LocalDate.now().toEpochDay(),
                    letterItems.indices.count { alphabetAnswerRight(answers[it], letterItems[it].code) },
                    wordItems.indices.count { alphabetAnswerRight(answers[letterItems.size + it], wordItems[it].code) },
                    minutes, form))
            }
        }, enabled = typed.isNotBlank(), tag = "v2-abc-next")
    }
}
