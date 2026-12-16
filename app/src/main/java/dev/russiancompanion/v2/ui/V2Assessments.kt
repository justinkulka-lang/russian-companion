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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Personal edition, Phase 6 (owner decision 12/11/2026): a placement test and an A1 practice test. Both use the course's own
 * questions and the word list; neither writes to the course record, so they never change unit progress.
 */
internal enum class QuizPart(val label: String) {
    WORDS("Words"),
    LISTENING("Listening"),
    GRAMMAR("Grammar and reading"),
    DIALOGUE("Dialogues"),
}

/**
 * Binder rev 17 (12/12/2026) sets the Year One target at A2 (ACTFL Intermediate Low, ILR 1) with A1 as the checkpoint.
 * The A2 test adds a dialogue part: lines from the lesson stories and FAST 1-10 dialogues, read for meaning.
 */
internal enum class MockLevel(val title: String, val storeKey: String, val dialogueCount: Int) {
    A1("A1 checkpoint", "a1_scores", 0),
    A2("A2 target", "a2_scores", 15),
}

internal const val MOCK_BASE_QUESTIONS = 45

internal data class DialogueLine(val unit: Int, val russian: String, val english: String, val fromFast: Boolean = false)

/** The reader also uses Story for signs, lists and adverts. Only use dialogue turns from FAST. */
internal fun dialogueLines(unit: Int, blocks: List<NoteBlock>, fromFast: Boolean = false): List<DialogueLine> =
    blocks.filterIsInstance<NoteBlock.Story>().flatMap { it.lines }.mapNotNull { (ru, en) ->
        val speaker = ru.length >= 3 && ru[0].isLetter() && ru[1] == ':' && ru[2].isWhitespace()
        if (fromFast && !speaker && !ru.startsWith('—')) return@mapNotNull null
        val text = (if (speaker) ru.drop(2) else ru.removePrefix("—")).trim()
        if (text.length < 8 || en.isBlank() || text.none { Character.UnicodeBlock.of(it) == Character.UnicodeBlock.CYRILLIC }) null
        else DialogueLine(unit, text, en.trim(), fromFast)
    }

/** A held exchange must not be rehearsed as an A2 translation or a distractor. */
internal fun excludeHeldDialogues(lines: List<DialogueLine>, clips: List<ListeningClip>): List<DialogueLine> {
    val held = clips.filter { it.held }
    val russian = held.flatMap { it.transcript }.map { plainWord(it.removePrefix("—")) }.toSet()
    val english = held.flatMap { it.english }.toSet()
    return lines.filterNot { plainWord(it.russian) in russian || it.english in english }
}

internal fun buildDialogueQuestions(lines: List<DialogueLine>, count: Int, random: Random): List<QuizQuestion> {
    if (count == 0) return emptyList()
    val sentenceEnds = setOf('.', '!', '?')
    val pool = lines.filter { it.unit in 1..MOCK_LAST_UNIT && it.russian.lastOrNull() in sentenceEnds && '/' !in it.russian }
        .groupBy { it.russian }
        .values.mapNotNull { matches -> matches.first().takeIf { line -> matches.all { it.english == line.english } } }
    val englishCounts = pool.groupingBy { it.english.lowercase().trimEnd('.', '?', '!') }.eachCount()
    val usable = pool.filter { englishCounts[it.english.lowercase().trimEnd('.', '?', '!')] == 1 }
    if (usable.size < 4) return emptyList()
    val shuffled = usable.shuffled(random)
    // Include both sources when available, even on a draw that would otherwise contain just one.
    val selected = (shuffled.distinctBy { it.fromFast } + shuffled).distinct().take(count).shuffled(random)
    return selected.map { line ->
        // A lesson often teaches several ways to say the same thing. In particular the hotel
        // dialogues ask for a room number in two ways and have two equivalent farewells.
        val wrong = usable.filter { it.unit != line.unit }.shuffled(random).take(3).map { it.english }
        if (wrong.size < 3) return emptyList()
        QuizQuestion(QuizPart.DIALOGUE, line.unit, (wrong + line.english).shuffled(random), line.english, russian = line.russian)
    }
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

// Standalone questions cannot depend on unseen readings, a source-specific translation,
// the concert being in the evening, or a nonstandard stress mark in a quoted example.
private val contextualQuizItems = setOf(
    "u1-g-guided-iotated",
    "u14-i-future-aspect-1",
    "u17-g-clock-reading-0",
    "u17-i-clock-reading-2",
    "u27-i-comp-3",
    "u28-g-readings-0",
    "u28-i-readings-1",
    "u28-i-readings-2",
    "u30-i-abbrev-examples-2",
    "u24-g-concord-0",
    "u29-g-register-1", "u29-i-register-1", "u29-i-register-2", "u29-i-register-3", "u29-i-register-4", "u29-i-register-5",
    "u29-g-reading-1", "u29-i-reading-1", "u29-i-reading-2", "u29-i-reading-3",
    "u30-g-capstone-0", "u30-i-capstone-1", "u30-i-capstone-2",
)

internal fun choiceItemsByUnit(pack: V2CurriculumPack): Map<Int, List<V2CheckItem>> {
    val unitsByObjective = pack.units.flatMap { unit -> unit.objectives.map { it.id to unit.number } }.toMap()
    return pack.items.asSequence()
        .filter { item -> !item.isTypedResponse() && item.options.distinct().size >= 2 && item.answer in item.options &&
            item.prompt.isNotBlank() && !item.id.startsWith("u5-i-prep-field-") && item.id !in contextualQuizItems }
        // A generic "you" competes with "you (plural)" in the pronoun pair.
        .filterNot { item -> item.options.count { it.substringBefore('(').trim() == item.answer.substringBefore('(').trim() } > 1 }
        .mapNotNull { item -> unitsByObjective[item.objectiveId]?.let { it to item } }
        .distinctBy { (unit, item) -> Triple(unit, item.prompt, item.promptLetter) }
        .groupBy({ it.first }, { it.second })
}

private fun itemQuestion(item: V2CheckItem, unit: Int, random: Random) =
    QuizQuestion(QuizPart.GRAMMAR, unit, item.options.shuffled(random), item.answer, item = item)

/** Placement goes up the course in bands of three units, four questions a band, while three of four are right. */
internal val PLACEMENT_BANDS: List<IntRange> = (0 until 10).map { (it * 3 + 1)..(it * 3 + 3) }
internal const val PLACEMENT_PER_BAND = 4
internal const val PLACEMENT_PASS = 3

internal fun placementBand(pack: V2CurriculumPack, band: IntRange, random: Random): List<QuizQuestion> =
    placementBand(choiceItemsByUnit(pack), band, random)

private fun placementBand(byUnit: Map<Int, List<V2CheckItem>>, band: IntRange, random: Random): List<QuizQuestion> {
    val byBandUnit = band.map { unit -> byUnit[unit].orEmpty().shuffled(random).map { unit to it } }
    val first = byBandUnit.mapNotNull { it.firstOrNull() }
    val remaining = byBandUnit.flatMap { it.drop(1) }.shuffled(random)
    val usedObjectives = first.map { it.second.objectiveId }.toSet()
    val extra = remaining.sortedBy { it.second.objectiveId in usedObjectives }.take(PLACEMENT_PER_BAND - first.size)
    return (first + extra).shuffled(random).map { (unit, item) -> itemQuestion(item, unit, random) }
}

/** The first unpassed or untried band, or the last unit if the learner passed all bands. */
private fun bandCount(includePostTest: Boolean): Int =
    if (includePostTest) PLACEMENT_BANDS.size else PLACEMENT_BANDS.count { it.last <= MOCK_LAST_UNIT + 1 }

internal fun placementResult(rightPerBand: List<Int>): Int {
    val passed = rightPerBand.take(PLACEMENT_BANDS.size).takeWhile { it in PLACEMENT_PASS..PLACEMENT_PER_BAND }.size
    return PLACEMENT_BANDS.getOrNull(passed)?.first ?: PLACEMENT_BANDS.last().last
}

internal const val MOCK_LAST_UNIT = 20

/**
 * Gap analysis 12/13/2026: draw [count] entries spread evenly over the units, one from each unit in a random order before any
 * unit gives a second, so a 20-question part covers all 20 units instead of leaving the last ones out about half the time.
 */
internal fun <T> spreadAcrossUnits(byUnit: Map<Int, List<T>>, count: Int, random: Random): List<Pair<Int, T>> {
    val queues = byUnit.filterValues { it.isNotEmpty() }.mapValues { (_, items) -> ArrayDeque(items.shuffled(random)) }
    val order = queues.keys.shuffled(random)
    val out = mutableListOf<Pair<Int, T>>()
    while (out.size < count && queues.values.any { it.isNotEmpty() }) {
        for (unit in order) {
            if (out.size == count) break
            queues.getValue(unit).removeFirstOrNull()?.let { out += unit to it }
        }
    }
    return out
}

internal fun buildMockTest(
    pack: V2CurriculumPack,
    words: List<VocabWord>,
    random: Random,
    level: MockLevel = MockLevel.A1,
    dialogues: List<DialogueLine> = emptyList(),
): List<QuizQuestion> {
    val inRange = words.filter { it.unit in 1..MOCK_LAST_UNIT }
    // Reserve the audio questions before drawing meanings so a meaning cannot remove a needed clip.
    val listeningWords = spreadAcrossUnits(
        inRange.filter { it.audioPath != null }.distinctBy { plainWord(it.russian) }.groupBy { it.unit }, 10, random,
    ).map { it.second }
    val listeningIds = listeningWords.map { it.id }.toSet()
    val meaning = spreadAcrossUnits(inRange.filter { it.id !in listeningIds }.groupBy { it.unit }, 15, random).map { it.second }.map { word ->
        QuizQuestion(QuizPart.WORDS, word.unit, englishOptions(word, inRange, random), word.english, russian = word.russian)
    }
    val listening = listeningWords.map { word ->
        QuizQuestion(QuizPart.LISTENING, word.unit, russianOptions(word, inRange, random), word.russian, audioPath = word.audioPath)
    }
    val byUnit = choiceItemsByUnit(pack)
    val grammar = spreadAcrossUnits(byUnit.filterKeys { it in 1..MOCK_LAST_UNIT }, 20, random)
        .sortedBy { it.first }.map { (unit, item) -> itemQuestion(item, unit, random) }
    return meaning + listening + grammar + buildDialogueQuestions(dialogues, level.dialogueCount, random)
}

internal data class MockScore(val day: Long, val right: Map<QuizPart, Int>, val total: Map<QuizPart, Int>)

internal fun scoreQuiz(questions: List<QuizQuestion>, answers: List<String?>, day: Long) = MockScore(
    day,
    QuizPart.entries.associateWith { part -> questions.indices.count { questions[it].part == part && answers.getOrNull(it) == questions[it].answer } },
    QuizPart.entries.associateWith { part -> questions.count { it.part == part } },
)

internal fun MockScore.passedPart(part: QuizPart): Boolean {
    val count = total[part] ?: return false
    return count > 0 && (right[part] ?: 0) * 3 >= count * 2
}

internal class MockHistoryStore(context: Context, private val key: String = MockLevel.A1.storeKey) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    fun all(): List<MockScore> = prefs.getString(key, null).orEmpty().split(';').filter { it.isNotBlank() }.mapNotNull(::decode)
    fun add(score: MockScore) {
        val kept = (all() + score).takeLast(20)
        prefs.edit().putString(key, kept.joinToString(";") { encode(it) }).apply()
    }
    private fun encode(score: MockScore) = buildString {
        append(score.day)
        QuizPart.entries.forEach { append(','); append(score.right[it] ?: 0); append('/'); append(score.total[it] ?: 0) }
    }
    private fun decode(text: String): MockScore? {
        val cells = text.split(',')
        val day = cells.firstOrNull()?.toLongOrNull()?.takeIf { it in LocalDate.MIN.toEpochDay()..LocalDate.MAX.toEpochDay() } ?: return null
        // Scores saved before the dialogue part existed have one pair fewer; that part counts as 0 of 0.
        if (cells.size != QuizPart.entries.size + 1 && cells.size != QuizPart.entries.size) return null
        val pairs = (cells.drop(1) + List(QuizPart.entries.size + 1 - cells.size) { "0/0" }).map { cell ->
            val values = cell.split('/')
            if (values.size != 2) return null
            val right = values[0].toIntOrNull() ?: return null
            val total = values[1].toIntOrNull() ?: return null
            if (total !in 0..45 || right !in 0..total) return null
            listOf(right, total)
        }
        return MockScore(day, QuizPart.entries.zip(pairs) { p, v -> p to v[0] }.toMap(), QuizPart.entries.zip(pairs) { p, v -> p to v[1] }.toMap())
    }
    private companion object {
        const val PREFS_NAME = "practice_tests"
    }
}

@Composable
private fun V2QuizQuestionView(question: QuizQuestion, number: Int, count: Int, onAnswer: (String) -> Unit) {
    val playClip = rememberWordPlayback(question to number)
    var chosen by rememberSaveable(question.answer, number) { mutableStateOf<String?>(null) }
    var heard by remember(question, number) { mutableStateOf(false) }
    var audioFailed by remember(question, number) { mutableStateOf(false) }
    val path = question.audioPath
    fun play() {
        if (path != null) playClip(path) { success ->
            heard = heard || success
            audioFailed = !success
        }
    }
    LaunchedEffect(question, number) { play() }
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
            V2SecondaryButton("Play again", { play() }, tag = "v2-quiz-play")
            if (audioFailed && !heard) Text("The recording could not play. Try playing it again.")
        }
        question.part == QuizPart.DIALOGUE -> {
            Text("What does this line mean?", style = MaterialTheme.typography.titleMedium)
            V2LearnerText(question.russian.orEmpty(), style = MaterialTheme.typography.titleLarge, russianExample = true,
                modifier = Modifier.semantics { testTag = "v2-quiz-prompt" })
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
        V2SecondaryButton(mark + option, { chosen = option }, enabled = path == null || heard, tag = "v2-quiz-option-$i")
    }
    V2PrimaryButton(if (number == count) "Finish" else "Next", { chosen?.let(onAnswer) }, enabled = chosen != null && (path == null || heard), tag = "v2-quiz-next")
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
                q.item != null -> {
                    V2QuestionCue(q.item, "v2-quiz-review-cue")
                    V2LearnerText(q.item.prompt)
                }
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
    var seed by rememberSaveable { mutableStateOf<Long?>(null) }
    var answers by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    // Screens sheet: the learner chooses whether to sample post-test units (21 to 30).
    var includePostTest by rememberSaveable { mutableStateOf(false) }
    val bandCount = bandCount(includePostTest)
    val bands = remember(pack, seed, bandCount) {
        seed?.let { value ->
            val byUnit = choiceItemsByUnit(pack)
            val random = Random(value)
            PLACEMENT_BANDS.take(bandCount).map { placementBand(byUnit, it, random) }
        }
    }
    val rightPerBand = bands.orEmpty().take(answers.size / PLACEMENT_PER_BAND)
        .mapIndexed { index, questions ->
            questions.indices.count { question -> questions[question].answer == answers[index * PLACEMENT_PER_BAND + question] }
        }
    val done = rightPerBand.any { it < PLACEMENT_PASS } || rightPerBand.size == bandCount
    V2Scaffold(title = "Placement test", tab = null, onTab = {}, onBack = onBack) {
        if (bands == null) {
            Text("Find a unit to work on. The test starts at Unit 1 and ends at the first set you find hard. It takes about 5 to 15 minutes.",
                modifier = Modifier.semantics { testTag = "v2-placement-intro" })
            Text("Include Units ${PLACEMENT_BANDS[bandCount(false) - 1].last + 1} to 30? They come after the rating test.", style = MaterialTheme.typography.titleSmall)
            V2SecondaryButton((if (!includePostTest) "●  " else "") + "No: Units 1 to ${PLACEMENT_BANDS[bandCount(false) - 1].last} only",
                { includePostTest = false }, tag = "v2-placement-target-only")
            V2SecondaryButton((if (includePostTest) "●  " else "") + "Yes: sample all 30 units",
                { includePostTest = true }, tag = "v2-placement-all")
            V2PrimaryButton("Start", { seed = Random.nextLong() }, tag = "v2-placement-start")
            return@V2Scaffold
        }
        if (done) {
            val result = placementResult(rightPerBand).coerceAtMost(PLACEMENT_BANDS[bandCount - 1].last)
            Text("Start at Unit $result", style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading(); testTag = "v2-placement-result" })
            Text(rightPerBand.mapIndexed { i, right ->
                val units = PLACEMENT_BANDS[i]
                "Units ${units.first} to ${units.last}: $right of $PLACEMENT_PER_BAND"
            }.joinToString("\n"))
            if (result != currentUnit) V2PrimaryButton("Make Unit $result my current unit", { onSetCurrentUnit(result); onBack() }, tag = "v2-placement-apply")
            else V2Status("That is already your current unit.")
            Text("All units stay open. Read the lessons for anything below Unit $result that felt shaky.")
            if (!includePostTest && rightPerBand.size == bandCount && rightPerBand.all { it >= PLACEMENT_PASS }) {
                V2Status("You passed every set up to Unit ${PLACEMENT_BANDS[bandCount - 1].last}. Units after that were not sampled.")
            }
            V2QuizReview(bands.flatten().take(answers.size), answers)
            return@V2Scaffold
        }
        val band = bands[rightPerBand.size]
        if (band.size != PLACEMENT_PER_BAND) {
            Text("There are too few questions to score this set.")
            return@V2Scaffold
        }
        val index = answers.size % PLACEMENT_PER_BAND
        V2QuizQuestionView(band[index], index + 1, PLACEMENT_PER_BAND) { answer ->
            answers = answers + answer
        }
    }
}

@Composable
internal fun V2MockTestScreen(pack: V2CurriculumPack, onBack: () -> Unit) {
    val context = LocalContext.current
    var levelName by rememberSaveable { mutableStateOf(MockLevel.A2.name) }
    val level = MockLevel.valueOf(levelName)
    val store = remember(level) { MockHistoryStore(context, level.storeKey) }
    var history by remember(store) { mutableStateOf(store.all()) }
    val words = rememberWordBank()
    val dialogues by produceState<List<DialogueLine>?>(null, context) {
        value = withContext(Dispatchers.IO) {
            val lines = (1..MOCK_LAST_UNIT).flatMap { unit -> readLessonNotes(context, unit)?.let { dialogueLines(unit, it) }.orEmpty() } +
                FastLessons.titles.keys.flatMap { fast ->
                    val unit = FastLessons.firstUnit(fast) ?: return@flatMap emptyList<DialogueLine>()
                    readFastLesson(context, fast)?.let { dialogueLines(unit, it, fromFast = true) }.orEmpty()
                }
            excludeHeldDialogues(lines, readListeningClips(context))
        }
    }
    var seed by rememberSaveable { mutableStateOf<Long?>(null) }
    var answers by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var finishedDay by rememberSaveable { mutableStateOf<Long?>(null) }
    val running = remember(pack, words, dialogues, seed, level) {
        seed?.let { value -> words?.let { w -> dialogues?.let { d -> buildMockTest(pack, w, Random(value), level, d) } } }
    }
    val score = remember(running, answers, finishedDay) {
        finishedDay?.let { day -> running?.let { scoreQuiz(it, answers, day) } }
    }
    V2Scaffold(title = "Short skills check: ${level.title}", tab = null, onTab = {}, onBack = onBack) {
        val finished = score
        if (running == null) {
            // A restored attempt owns its level and answers while the assets reload.
            if (seed != null) {
                Text("Loading words, recordings and dialogues")
                return@V2Scaffold
            }
            MockLevel.entries.forEach { option ->
                val mark = if (option == level) "●  " else ""
                V2SecondaryButton(mark + option.title, { levelName = option.name }, tag = "v2-mock-level-${option.name}")
            }
            Spacer(Modifier.height(8.dp))
            val dialoguePart = if (level.dialogueCount > 0) ", and ${level.dialogueCount} lines from the lesson stories and FAST dialogues to read for meaning" else ""
            Text("Practise Units 1 to $MOCK_LAST_UNIT with 15 word meanings, 10 words by ear, 20 grammar and reading questions$dialoguePart. " +
                "Allow about ${if (level.dialogueCount > 0) 30 else 20} minutes. This app sets a practice target of 2 in 3 correct in each part. " +
                    "It is a quick app check, not one of your binder's block tests, which need 80% (75% for the midterm and final). " +
                "Your binder aims for A2 by the test date, with A1 as the checkpoint.",
                modifier = Modifier.semantics { testTag = "v2-mock-intro" })
            val ready = words != null && dialogues != null && words.count { it.unit in 1..MOCK_LAST_UNIT && it.audioPath != null } >= 10
            V2PrimaryButton("Start the practice test", {
                seed = Random.nextLong()
                answers = emptyList()
                finishedDay = null
            }, enabled = ready, tag = "v2-mock-start")
            if (words == null || dialogues == null) Text("Loading words, recordings and dialogues")
            else if (words.count { it.unit in 1..MOCK_LAST_UNIT && it.audioPath != null } < 10) {
                Text("This test needs ten playable recordings.")
            }
            if (history.isNotEmpty()) {
                var showHistory by rememberSaveable { mutableStateOf(false) }
                V2SecondaryButton(if (showHistory) "Hide earlier results" else "Earlier results (${history.size})",
                    { showHistory = !showHistory }, tag = "v2-mock-history")
                if (showHistory) history.asReversed().forEach { past -> V2Status(scoreLine(past)) }
            }
            return@V2Scaffold
        }
        if (running.size != MOCK_BASE_QUESTIONS + level.dialogueCount) {
            Text("There are too few questions to score this test.")
            return@V2Scaffold
        }
        if (finished != null) {
            Text("Your result", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading(); testTag = "v2-mock-result" })
            QuizPart.entries.filter { (finished.total[it] ?: 0) > 0 }.forEach { part ->
                val right = finished.right[part] ?: 0
                val total = finished.total[part] ?: 0
                V2Status("${part.label}: $right of $total${if (finished.passedPart(part)) ", app target met (app practice only)" else ", below the app's 2 in 3"}")
            }
            // Screens sheet: repeat the short-check disclaimer and name the weakest part.
            QuizPart.entries.filter { (finished.total[it] ?: 0) > 0 }
                .minByOrNull { (finished.right[it] ?: 0).toDouble() / (finished.total[it] ?: 1) }
                ?.let { weak -> Text("Weakest part: ${weak.label}.", style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { testTag = "v2-mock-weakest" }) }
            V2Status("A short app check against the app's 2-in-3 target, not a binder block test (80%) or an official rating.")
            V2QuizReview(running, answers)
            V2PrimaryButton("Done", { seed = null; finishedDay = null; answers = emptyList() }, tag = "v2-mock-done")
            return@V2Scaffold
        }
        val index = answers.size
        val question = running.getOrNull(index) ?: return@V2Scaffold
        V2QuizQuestionView(question, index + 1, running.size) { answer ->
            answers = answers + answer
            if (answers.size == running.size) {
                val day = LocalDate.now().toEpochDay()
                store.add(scoreQuiz(running, answers, day))
                finishedDay = day
                history = store.all()
            }
        }
    }
}

private fun scoreLine(score: MockScore): String =
    LocalDate.ofEpochDay(score.day).toString() + ": " + QuizPart.entries.filter { (score.total[it] ?: 0) > 0 }.joinToString(", ") { part ->
        "${part.label} ${score.right[part] ?: 0}/${score.total[part] ?: 0}"
    }
