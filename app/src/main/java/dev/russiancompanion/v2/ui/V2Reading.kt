package dev.russiancompanion.v2.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import kotlin.random.Random

/**
 * Year-one plan, Phase B: one short reading and one writing task per unit (Units 1-20), from personal/src/reading.tsv.
 * The learner reads a text written for that unit, answers three questions on it, then writes a few sentences of their
 * own. Writing is never scored (AGENTS.md): the learner compares with one model answer and ticks a self-check.
 */
internal data class ReadingQuestion(val question: String, val answer: String, val wrong: List<String>)

internal data class ReadingTask(
    val id: String,
    val unit: Int,
    val title: String,
    val text: List<String>,
    val english: List<String>,
    val questions: List<ReadingQuestion>,
    val writingTask: String,
    val model: String,
    val selfCheck: List<String>,
)

internal const val READING_PATH = "reading/tasks.tsv"

internal fun parseReadingTasks(text: String): List<ReadingTask> = text.lineSequence()
    .filter { it.isNotBlank() && !it.startsWith("#") }
    .mapNotNull { line ->
        val c = line.split('\t')
        if (c.size < 9) return@mapNotNull null
        val unit = c[1].toIntOrNull() ?: return@mapNotNull null
        val questions = c[5].split('|').mapNotNull { q ->
            val parts = q.split('~').map { it.trim() }
            if (parts.size < 3) null else ReadingQuestion(parts[0], parts[1], parts.drop(2))
        }
        ReadingTask(c[0], unit, c[2], c[3].split('|').map { it.trim() }, c[4].split('|').map { it.trim() }, questions,
            c[6], c[7], c[8].split('|').map { it.trim() }.filter { it.isNotEmpty() })
    }.toList()

internal fun readReadingTasks(context: Context): List<ReadingTask> = try {
    context.assets.open(READING_PATH).bufferedReader(Charsets.UTF_8).use { parseReadingTasks(it.readText()) }
} catch (_: java.io.IOException) {
    emptyList()
}

/** The day a task was finished, how many questions were right on the first pick, and whether something was written. */
internal data class ReadingResult(val day: Long, val right: Int, val of: Int, val wrote: Boolean)

internal fun encodeReadingResult(r: ReadingResult): String = "${r.day}:${r.right}:${r.of}:${if (r.wrote) 1 else 0}"

internal fun decodeReadingResult(value: String?): ReadingResult? {
    val p = value?.split(':') ?: return null
    if (p.size < 4) return null
    return ReadingResult(p[0].toLongOrNull() ?: return null, p[1].toIntOrNull() ?: return null,
        p[2].toIntOrNull() ?: return null, p[3] == "1")
}

internal class ReadingStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    fun result(id: String): ReadingResult? = decodeReadingResult(prefs.getString(RESULT + id, null))
    fun all(): Map<String, ReadingResult> = prefs.all.mapNotNull { (key, value) ->
        if (!key.startsWith(RESULT)) null else decodeReadingResult(value as? String)?.let { key.removePrefix(RESULT) to it }
    }.toMap()
    fun save(id: String, result: ReadingResult) { prefs.edit().putString(RESULT + id, encodeReadingResult(result)).apply() }
    fun writing(id: String): String = prefs.getString(TEXT + id, null).orEmpty()
    fun saveWriting(id: String, text: String) { prefs.edit().putString(TEXT + id, text).apply() }
    private companion object {
        const val PREFS_NAME = "reading_tasks"
        const val RESULT = "result."
        const val TEXT = "text."
    }
}

@Composable
internal fun V2ReadingScreen(onBack: () -> Unit, startUnit: Int? = null) {
    val context = LocalContext.current
    val tasks = remember { readReadingTasks(context).sortedBy { it.unit } }
    val store = remember { ReadingStore(context) }
    var results by remember { mutableStateOf(store.all()) }
    var openId by rememberSaveable { mutableStateOf(startUnit?.let { u -> tasks.firstOrNull { it.unit == u }?.id }) }
    val open = tasks.firstOrNull { it.id == openId }
    if (open != null) {
        BackHandler { openId = null }
        V2ReadingTask(open, store, onDone = { result ->
            store.save(open.id, result)
            results = store.all()
            openId = null
        }, onBack = { openId = null })
        return
    }
    V2Scaffold(title = "Reading and writing", tab = null, onTab = {}, onBack = onBack) {
        Text(
            "One short text for each unit. Read it, answer three questions, then write a few sentences of your own and compare.",
            modifier = Modifier.semantics { testTag = "v2-reading-heading" },
        )
        if (tasks.isEmpty()) {
            Text("The reading tasks could not be opened on this device.")
            return@V2Scaffold
        }
        V2Status("${tasks.count { it.id in results }} of ${tasks.size} done.")
        // Screens sheet: resume the next text not yet done, then the list by unit block.
        tasks.firstOrNull { it.id !in results }?.let { next ->
            V2PrimaryButton("Resume: Unit ${next.unit}, ${next.title}", { openId = next.id }, tag = "v2-reading-resume")
        }
        tasks.forEach { task ->
            if (task === tasks.first() || (task.unit - 1) / 5 != (tasks[tasks.indexOf(task) - 1].unit - 1) / 5) {
                val from = (task.unit - 1) / 5 * 5 + 1
                Text("Units $from to ${from + 4}", style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 12.dp).semantics { heading() })
            }
            val result = results[task.id]
            val status = when {
                result == null -> "New"
                else -> "${result.right} of ${result.of} right" + if (result.wrote) ", written" else ""
            }
            V2Card("Unit ${task.unit}: ${task.title}", task.writingTask, status, { openId = task.id }, tag = "v2-reading-open-${task.id}")
        }
    }
}

private enum class ReadingStage { READ, QUESTIONS, WRITE }

@Composable
private fun V2ReadingTask(task: ReadingTask, store: ReadingStore, onDone: (ReadingResult) -> Unit, onBack: () -> Unit) {
    var stage by rememberSaveable(task.id) { mutableStateOf(ReadingStage.READ) }
    var showEnglish by rememberSaveable(task.id) { mutableStateOf(false) }
    var question by rememberSaveable(task.id) { mutableIntStateOf(0) }
    val visitSeed = rememberSaveable(task.id) { Random.nextInt() }
    var right by rememberSaveable(task.id) { mutableIntStateOf(0) }
    var picked by rememberSaveable(task.id, question) { mutableStateOf<String?>(null) }
    var written by rememberSaveable(task.id) { mutableStateOf(store.writing(task.id)) }
    var showModel by rememberSaveable(task.id) { mutableStateOf(false) }
    // Sequence and Screens sheets: write first; the model opens after a draft here or in the notebook, or by a separate skip.
    var inNotebook by rememberSaveable(task.id) { mutableStateOf(false) }
    var ticked by rememberSaveable(task.id) { mutableStateOf(String()) }
    V2Scaffold(title = "Reading and writing", tab = null, onTab = {}, onBack = onBack) {
        Text("Unit ${task.unit}: ${task.title}", style = MaterialTheme.typography.labelLarge)
        when (stage) {
            ReadingStage.READ -> {
                Text("1. Read", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                Text("Read it twice: once for the gist, once slowly, aloud.")
                task.text.forEachIndexed { i, line ->
                    Column(Modifier.padding(vertical = 4.dp)) {
                        V2LearnerText(line, style = MaterialTheme.typography.titleLarge, russianExample = true)
                        if (showEnglish) {
                            Text(task.english.getOrElse(i) { String() }, style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                V2SecondaryButton(if (showEnglish) "Hide the English" else "Show the English", { showEnglish = !showEnglish },
                    tag = "v2-reading-english")
                V2PrimaryButton("Next: questions", {
                    showEnglish = false
                    stage = ReadingStage.QUESTIONS
                }, tag = "v2-reading-next")
            }
            ReadingStage.QUESTIONS -> {
                val q = task.questions[question]
                Text("2. Questions", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                V2Status("Question ${question + 1} of ${task.questions.size}")
                V2ProgressLine(question + 1, task.questions.size, Modifier.padding(bottom = 8.dp))
                // Screens sheet: the passage stays above the one question and can fold away at large font sizes.
                var passageOpen by rememberSaveable(task.id) { mutableStateOf(true) }
                V2SecondaryButton(if (passageOpen) "Hide the text" else "Show the text again", { passageOpen = !passageOpen },
                    tag = "v2-reading-passage-toggle")
                if (passageOpen) task.text.forEach { line -> V2LearnerText(line, style = MaterialTheme.typography.bodyLarge, russianExample = true) }
                Text(q.question, style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(top = 8.dp).semantics { testTag = "v2-reading-question" })
                // Audit L2: the order changes with each visit, so a repeat cannot be answered by position.
                val options = remember(task.id, question, visitSeed) { (q.wrong + q.answer).shuffled(Random((task.id + question).hashCode() xor visitSeed)) }
                options.forEachIndexed { i, option ->
                    val mark = when {
                        picked == null -> ""
                        option == q.answer -> "  ✓ right answer"
                        option == picked -> "  ✗ your answer"
                        else -> ""
                    }
                    V2SecondaryButton(option + mark, {
                        if (picked == null) {
                            picked = option
                            if (option == q.answer) right += 1
                        }
                    }, tag = "v2-reading-option-$i")
                }
                picked?.let { choice ->
                    Text(if (choice == q.answer) "Right." else "The answer is: ${q.answer}", style = MaterialTheme.typography.titleMedium)
                    if (question < task.questions.lastIndex) {
                        V2PrimaryButton("Next question", { if (task.questions.getOrNull(question) === q) question += 1 }, tag = "v2-reading-next")
                    } else {
                        V2PrimaryButton("Next: write", { stage = ReadingStage.WRITE }, tag = "v2-reading-next")
                    }
                }
            }
            ReadingStage.WRITE -> {
                Text("3. Write", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                Text(task.writingTask, style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { testTag = "v2-reading-writing-task" })
                Text("Write it here or in your notebook. Nothing is graded.")
                OutlinedTextField(
                    value = written,
                    onValueChange = {
                        written = it
                        store.saveWriting(task.id, it)
                    },
                    label = { Text("Your sentences") },
                    keyboardOptions = RussianAnswerKeyboardOptions,
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().semantics { testTag = "v2-reading-writing" },
                )
                if (!showModel) {
                    val drafted = written.isNotBlank() || inNotebook
                    if (!drafted) V2SecondaryButton("I wrote it in my notebook", { inNotebook = true }, tag = "v2-reading-notebook")
                    V2SecondaryButton(if (drafted) "Show a model answer" else "Skip: show the model before writing", { showModel = true },
                        tag = "v2-reading-model")
                } else {
                    Text("One good answer:", style = MaterialTheme.typography.labelLarge)
                    V2LearnerText(task.model, style = MaterialTheme.typography.titleLarge, russianExample = true)
                    Text("Check your own sentences:", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
                    task.selfCheck.forEachIndexed { i, item ->
                        val on = i.toString() in ticked.split(',')
                        Row(
                            Modifier.fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .toggleable(value = on, role = Role.Checkbox, onValueChange = { now ->
                                    val set = ticked.split(',').filter { it.isNotEmpty() }.toMutableSet()
                                    if (now) set += i.toString() else set -= i.toString()
                                    ticked = set.sorted().joinToString(",")
                                })
                                .padding(vertical = 4.dp)
                                .semantics { testTag = "v2-reading-check-$i" },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(checked = on, onCheckedChange = null)
                            V2LearnerText(item, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
                V2PrimaryButton("Finish", {
                    onDone(ReadingResult(LocalDate.now().toEpochDay(), right, task.questions.size, written.isNotBlank() || inNotebook))
                }, tag = "v2-reading-finish")
            }
        }
    }
}
