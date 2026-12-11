package dev.russiancompanion.v2.ui

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import dev.russiancompanion.v2.curriculum.V2CheckItem
import dev.russiancompanion.v2.curriculum.V2CurriculumPack
import dev.russiancompanion.v2.curriculum.isTypedResponse
import java.time.LocalDate
import kotlin.random.Random

/**
 * Personal edition, Phase 6 (owner decision 12/11/2026): a placement test and an A1 practice test. Both use the course's own
 * questions and the word list; neither writes to the course record, so they never change unit progress.
 */
internal enum class QuizPart(val label: String) {
    WORDS("Words"),
    LISTENING("Listening"),
    GRAMMAR("Grammar and reading"),
}

internal data class QuizQuestion(
    val part: QuizPart,
    val unit: Int,
    val options: List<String>,
    val answer: String,
    val item: V2CheckItem? = null,
    val russian: String? = null,
    val audioPath: String? = null,
)

internal fun itemUnit(item: V2CheckItem): Int? = Regex("^u(\\d+)\\b").find(item.id)?.groupValues?.get(1)?.toIntOrNull()

/** Closed questions with a fixed answer; typed questions are left to the lessons. */
internal fun choiceItemsByUnit(pack: V2CurriculumPack): Map<Int, List<V2CheckItem>> = pack.items
    .filter { !it.isTypedResponse() && it.options.size >= 2 && it.answer in it.options && it.prompt.isNotBlank() }
    .mapNotNull { item -> itemUnit(item)?.let { it to item } }
    .groupBy({ it.first }, { it.second })

private fun itemQuestion(item: V2CheckItem, unit: Int, random: Random) =
    QuizQuestion(QuizPart.GRAMMAR, unit, item.options.shuffled(random), item.answer, item = item)

/** Placement goes up the course in bands of three units, four questions a band, while three of four are right. */
internal val PLACEMENT_BANDS: List<IntRange> = (0 until 10).map { (it * 3 + 1)..(it * 3 + 3) }
internal const val PLACEMENT_PER_BAND = 4
internal const val PLACEMENT_PASS = 3

internal fun placementBand(pack: V2CurriculumPack, band: IntRange, random: Random): List<QuizQuestion> {
    val byUnit = choiceItemsByUnit(pack)
    val pool = band.flatMap { unit -> byUnit[unit].orEmpty().map { unit to it } }.shuffled(random)
    // Spread the four questions over the band's units where possible.
    val picked = pool.groupBy { it.first }.values.flatMap { it.take(2) }.shuffled(random).take(PLACEMENT_PER_BAND)
    return picked.map { (unit, item) -> itemQuestion(item, unit, random) }
}

/** The unit to start at, given how many were right in each band tried, in order. */
internal fun placementResult(rightPerBand: List<Int>): Int {
    val failed = rightPerBand.indexOfFirst { it < PLACEMENT_PASS }
    return if (failed < 0) PLACEMENT_BANDS[(rightPerBand.size - 1).coerceIn(0, PLACEMENT_BANDS.lastIndex)].last.coerceAtMost(30)
    else PLACEMENT_BANDS[failed].first
}

internal const val MOCK_LAST_UNIT = 20

internal fun buildMockTest(pack: V2CurriculumPack, words: List<VocabWord>, random: Random): List<QuizQuestion> {
    val inRange = words.filter { it.unit <= MOCK_LAST_UNIT }
    val meaning = inRange.shuffled(random).take(15).map { word ->
        val others = inRange.filter { it.english != word.english }.shuffled(random).map { it.english }.distinct().take(3)
        QuizQuestion(QuizPart.WORDS, word.unit, (others + word.english).shuffled(random), word.english, russian = word.russian)
    }
    val used = meaning.map { it.russian }.toSet()
    val listening = inRange.filter { it.audioPath != null && it.russian !in used }.shuffled(random).take(10).map { word ->
        val others = inRange.filter { plainWord(it.russian) != plainWord(word.russian) }.shuffled(random).map { it.russian }.distinct().take(3)
        QuizQuestion(QuizPart.LISTENING, word.unit, (others + word.russian).shuffled(random), word.russian, audioPath = word.audioPath)
    }
    val byUnit = choiceItemsByUnit(pack)
    val grammar = (1..MOCK_LAST_UNIT).flatMap { unit -> byUnit[unit].orEmpty().map { unit to it } }
        .shuffled(random).take(20).sortedBy { it.first }.map { (unit, item) -> itemQuestion(item, unit, random) }
    return meaning + listening + grammar
}

internal data class MockScore(val day: Long, val right: Map<QuizPart, Int>, val total: Map<QuizPart, Int>)

internal fun scoreQuiz(questions: List<QuizQuestion>, answers: List<String?>, day: Long) = MockScore(
    day,
    QuizPart.entries.associateWith { part -> questions.indices.count { questions[it].part == part && answers.getOrNull(it) == questions[it].answer } },
    QuizPart.entries.associateWith { part -> questions.count { it.part == part } },
)

internal fun MockScore.passedPart(part: QuizPart): Boolean = (total[part] ?: 0) == 0 || (right[part] ?: 0) * 3 >= (total[part] ?: 0) * 2

internal class MockHistoryStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    fun all(): List<MockScore> = prefs.getString(KEY, null).orEmpty().split(';').filter { it.isNotBlank() }.mapNotNull(::decode)
    fun add(score: MockScore) {
        val kept = (all() + score).takeLast(20)
        prefs.edit().putString(KEY, kept.joinToString(";") { encode(it) }).apply()
    }
    private fun encode(score: MockScore) = buildString {
        append(score.day)
        QuizPart.entries.forEach { append(','); append(score.right[it] ?: 0); append('/'); append(score.total[it] ?: 0) }
    }
    private fun decode(text: String): MockScore? {
        val cells = text.split(',')
        val day = cells.firstOrNull()?.toLongOrNull() ?: return null
        if (cells.size != QuizPart.entries.size + 1) return null
        val pairs = cells.drop(1).map { cell -> cell.split('/').mapNotNull { it.toIntOrNull() } }
        if (pairs.any { it.size != 2 }) return null
        return MockScore(day, QuizPart.entries.zip(pairs) { p, v -> p to v[0] }.toMap(), QuizPart.entries.zip(pairs) { p, v -> p to v[1] }.toMap())
    }
    private companion object {
        const val PREFS_NAME = "practice_tests"
        const val KEY = "a1_scores"
    }
}

@Composable
private fun V2QuizQuestionView(question: QuizQuestion, number: Int, count: Int, onAnswer: (String) -> Unit) {
    val audio = LocalLessonAudio.current?.engine
    var chosen by remember(question, number) { mutableStateOf<String?>(null) }
    LaunchedEffect(question, number) { question.audioPath?.let { audio?.playModel(it) { } } }
    V2Status("${question.part.label} · Question $number of $count")
    Spacer(Modifier.height(8.dp))
    when {
        question.item != null -> {
            V2QuestionCue(question.item, "v2-quiz-cue")
            V2LearnerText(question.item.prompt, style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { testTag = "v2-quiz-prompt" })
        }
        question.audioPath != null -> {
            Text("Which word do you hear?", style = MaterialTheme.typography.titleMedium)
            V2SecondaryButton("Play again", { audio?.playModel(question.audioPath) { } }, tag = "v2-quiz-play")
        }
        else -> {
            Text("What does this mean?", style = MaterialTheme.typography.titleMedium)
            V2LearnerText(question.russian.orEmpty(), style = MaterialTheme.typography.headlineMedium, russianExample = true,
                modifier = Modifier.semantics { testTag = "v2-quiz-prompt" })
        }
    }
    Spacer(Modifier.height(8.dp))
    question.options.forEachIndexed { i, option ->
        val mark = if (chosen == option) "●  " else ""
        V2SecondaryButton(mark + option, { chosen = option }, tag = "v2-quiz-option-$i")
    }
    V2PrimaryButton(if (number == count) "Finish" else "Next", { chosen?.let(onAnswer) }, enabled = chosen != null, tag = "v2-quiz-next")
}

@Composable
private fun V2QuizReview(questions: List<QuizQuestion>, answers: List<String?>) {
    val missed = questions.indices.filter { answers.getOrNull(it) != questions[it].answer }
    if (missed.isEmpty()) return
    Text("What you missed", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
    missed.forEach { i ->
        val q = questions[i]
        Column(Modifier.padding(vertical = 6.dp)) {
            V2Status("${q.part.label} · Unit ${q.unit}")
            when {
                q.item != null -> V2LearnerText(q.item.prompt)
                q.russian != null -> V2LearnerText(q.russian, russianExample = true)
                else -> Text("A recording")
            }
            V2LearnerText("Right answer: ${q.answer}")
            answers.getOrNull(i)?.let { V2LearnerText("You chose: $it") }
        }
    }
}

@Composable
internal fun V2PlacementScreen(pack: V2CurriculumPack, currentUnit: Int, onBack: () -> Unit, onSetCurrentUnit: (Int) -> Unit) {
    var started by remember { mutableStateOf(false) }
    var band by remember { mutableIntStateOf(0) }
    var questions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var answers by remember { mutableStateOf<List<String?>>(emptyList()) }
    var index by remember { mutableIntStateOf(0) }
    var rightPerBand by remember { mutableStateOf<List<Int>>(emptyList()) }
    var allAsked by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var allAnswers by remember { mutableStateOf<List<String?>>(emptyList()) }
    var result by remember { mutableStateOf<Int?>(null) }
    V2Scaffold(title = "Placement test", tab = null, onTab = {}, onBack = onBack) {
        val done = result
        if (!started) {
            Text("Find the right unit to work on. Questions start at Unit 1 and get harder while you keep getting them right; it stops at the first set you find hard. It takes 5 to 15 minutes and does not change your progress.",
                modifier = Modifier.semantics { testTag = "v2-placement-intro" })
            V2PrimaryButton("Start", {
                started = true
                questions = placementBand(pack, PLACEMENT_BANDS[0], Random.Default)
            }, tag = "v2-placement-start")
            return@V2Scaffold
        }
        if (done != null) {
            Text("Start at Unit $done", style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading(); testTag = "v2-placement-result" })
            Text(rightPerBand.mapIndexed { i, right ->
                val units = PLACEMENT_BANDS[i]
                "Units ${units.first} to ${units.last}: $right of $PLACEMENT_PER_BAND"
            }.joinToString("\n"))
            if (done != currentUnit) V2PrimaryButton("Make Unit $done my current unit", { onSetCurrentUnit(done); onBack() }, tag = "v2-placement-apply")
            else V2Status("That is already your current unit.")
            Text("All units stay open. Read the lessons for anything below Unit $done that felt shaky.")
            V2QuizReview(allAsked, allAnswers)
            return@V2Scaffold
        }
        val question = questions.getOrNull(index)
        if (question == null) {
            Text("No questions are available for this part of the course.")
            return@V2Scaffold
        }
        V2QuizQuestionView(question, index + 1, questions.size) { answer ->
            answers = answers + answer
            if (index + 1 < questions.size) {
                index += 1
            } else {
                val right = questions.indices.count { answers[it] == questions[it].answer }
                rightPerBand = rightPerBand + right
                allAsked = allAsked + questions
                allAnswers = allAnswers + answers
                val next = band + 1
                if (right < PLACEMENT_PASS || next > PLACEMENT_BANDS.lastIndex) {
                    result = placementResult(rightPerBand)
                } else {
                    band = next
                    questions = placementBand(pack, PLACEMENT_BANDS[next], Random.Default)
                    answers = emptyList()
                    index = 0
                }
            }
        }
    }
}

@Composable
internal fun V2MockTestScreen(pack: V2CurriculumPack, onBack: () -> Unit) {
    val context = LocalContext.current
    val store = remember { MockHistoryStore(context) }
    var history by remember { mutableStateOf(store.all()) }
    var questions by remember { mutableStateOf<List<QuizQuestion>?>(null) }
    var answers by remember { mutableStateOf<List<String?>>(emptyList()) }
    var score by remember { mutableStateOf<MockScore?>(null) }
    V2Scaffold(title = "A1 practice test", tab = null, onTab = {}, onBack = onBack) {
        val running = questions
        val finished = score
        if (running == null) {
            Text("A practice test on Units 1 to $MOCK_LAST_UNIT, the units you plan to finish before your rating test: 15 word meanings, 10 words by ear, and 20 grammar and reading questions. About 20 minutes. Aim for at least 2 in 3 right in every part. It does not change your progress.",
                modifier = Modifier.semantics { testTag = "v2-mock-intro" })
            V2PrimaryButton("Start the practice test", {
                questions = buildMockTest(pack, VocabBank.get(context), Random.Default)
                answers = emptyList()
                score = null
            }, tag = "v2-mock-start")
            if (history.isNotEmpty()) {
                Text("Earlier results", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
                history.asReversed().forEach { past -> V2Status(scoreLine(past)) }
            }
            return@V2Scaffold
        }
        if (finished != null) {
            Text("Your result", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading(); testTag = "v2-mock-result" })
            QuizPart.entries.forEach { part ->
                val right = finished.right[part] ?: 0
                val total = finished.total[part] ?: 0
                V2Status("${part.label}: $right of $total${if (finished.passedPart(part)) ", on target" else ", below 2 in 3"}")
            }
            V2QuizReview(running, answers)
            V2PrimaryButton("Done", { questions = null; score = null }, tag = "v2-mock-done")
            return@V2Scaffold
        }
        val index = answers.size
        val question = running.getOrNull(index) ?: return@V2Scaffold
        V2QuizQuestionView(question, index + 1, running.size) { answer ->
            answers = answers + answer
            if (answers.size == running.size) {
                val result = scoreQuiz(running, answers, LocalDate.now().toEpochDay())
                store.add(result)
                history = store.all()
                score = result
            }
        }
    }
}

private fun scoreLine(score: MockScore): String =
    LocalDate.ofEpochDay(score.day).toString() + ": " + QuizPart.entries.joinToString(", ") { part ->
        "${part.label} ${score.right[part] ?: 0}/${score.total[part] ?: 0}"
    }
