package dev.russiancompanion.pilot

import java.text.Normalizer
import kotlin.random.Random

/** One closed question. The learner types the adjective only, never a free sentence. */
data class Prompt(
    val pattern: String,
    val category: String,
    val dictionaryForm: String,
    val noun: String,
    val answer: String,
) {
    val phrase get() = "$answer $noun"

    // Only the three nominative rows in this table. The accent is a combining mark.
    val ending: String get() = answer.substring(answer.indices.filter { answer[it].isLetter() }.takeLast(2).first())

    fun check(input: String): Check {
        val value = Normalizer.normalize(input.trim().lowercase(), Normalizer.Form.NFC)
        val expected = Normalizer.normalize(answer.lowercase(), Normalizer.Form.NFC)
        return when {
            value.isBlank() -> Check.EMPTY
            value.any { Character.UnicodeScript.of(it.code) == Character.UnicodeScript.LATIN } -> Check.LAYOUT
            value.replace(ACUTE, "") != expected.replace(ACUTE, "") -> Check.FORM
            ACUTE in value && value != expected -> Check.STRESS
            else -> Check.RIGHT
        }
    }

    /** Diagnose only forms we can identify in this adjective's own table row. */
    fun correction(input: String, table: List<Prompt>): String? {
        return when (check(input)) {
            Check.STRESS -> "The letters are right. Put the stress where the accent appears in $answer. " +
                "$noun is ${category.lowercase()}, so use -$ending.  $phrase"
            Check.FORM -> {
                val typed = Normalizer.normalize(input.trim().lowercase(), Normalizer.Form.NFC).replace(ACUTE, "")
                val dictionary = Normalizer.normalize(dictionaryForm.lowercase(), Normalizer.Form.NFC).replace(ACUTE, "")
                val other = table.singleOrNull { it.dictionaryForm == dictionaryForm && it.check(input) == Check.RIGHT }
                val clue = when {
                    typed == dictionary && dictionaryForm != answer -> "You entered the dictionary form."
                    other == null -> "Check the spelling of the whole adjective."
                    else -> "${other.answer} is ${other.category.lowercase()}."
                }
                "$clue  $noun is ${category.lowercase()}, so use -$ending.  $phrase"
            }
            else -> null
        }
    }

    private companion object {
        const val ACUTE = "\u0301"
    }
}

enum class Check { EMPTY, LAYOUT, FORM, STRESS, RIGHT }

/** Keep the teaching table separate from the reserved Unit 7 examples. */
object Agreement {
    fun load(): List<Prompt> = parse(source())

    private fun source(): String {
        val stream = checkNotNull(javaClass.getResourceAsStream("/pilot/unit-07.md")) {
            "Unit 7 was not packaged."
        }
        return stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    fun recall(lesson: String = source()): List<Prompt> {
        val teaching = parse(lesson)
        val lines = lesson.lines()
        fun after(prefix: String) = lines.single { it.startsWith(prefix) }.removePrefix(prefix)
        val old = after("?? an old house || ").substringBefore(' ')
        val chair = lines.single { it.startsWith("> ") && "an old armchair" in it }
            .substringBefore(". ||").split(' ').takeLast(2)
        val interesting = lines.single { " — interesting |" in it }.split(' ')[1]
        val book = after("?? This book is interesting. || ").removeSuffix(".").split(' ')
        val big = lines.single { it.endsWith("| big |") }.split('|')[2].trim()
        val window = after("?? a big window || ").split(' ')
        val reserved = listOf(
            Prompt("hard", "Neuter", old, chair.last(), chair.first()),
            Prompt("hard", "Feminine", interesting, book[1], book[2]),
            Prompt("stressed ending", "Neuter", big, window[1], window[0]),
        )
        val aloud = lines.single { it.startsWith("!! ") && "но́вая кварти́ра" in it }
            .removePrefix("!! ").substringBefore(" || ").split(", ")
        val flat = aloud.single { it.endsWith("кварти́ра") }.split(' ')
        val books = aloud.single { it.endsWith("кни́ги") }.split(' ')
        val neu = teaching.single { it.pattern.startsWith("hard") && it.category == "Masculine" }
        val familiar = listOf(
            Prompt("hard", "Feminine", neu.dictionaryForm, flat[1], flat[0]),
            Prompt("hard", "Plural", neu.dictionaryForm, books[1], books[0]),
        )
        val items = reserved + familiar
        // Only accept the reviewed examples. A source edit needs a new binding check.
        require(reserved.map { it.dictionaryForm to it.phrase } == listOf(
            "ста́рый" to "ста́рое кре́сло", "интере́сный" to "интере́сная кни́га", "большо́й" to "большо́е окно́",
        ))
        require(familiar.map { it.dictionaryForm to it.phrase } == listOf(
            "но́вый" to "но́вая кварти́ра", "но́вый" to "но́вые кни́ги",
        ))
        require(reserved.all { item -> teaching.none { item.check(it.answer) == Check.RIGHT } })
        require(familiar.all { item -> teaching.any { item.check(it.answer) == Check.RIGHT } })
        require(items.map { it.phrase }.distinct().size == 5)
        return items
    }

    fun recallGroup(item: Prompt) =
        if (item.phrase in setOf("но́вая кварти́ра", "но́вые кни́ги")) "Familiar form, new noun"
        else "Reserved adjective forms"

    fun parse(lesson: String): List<Prompt> {
        val section = lesson.lineSequence().map { it.trim() }
            .dropWhile { it != "## 2. Agreement" }.drop(1)
            .takeWhile { !it.startsWith("## ") }
        val rows = section.filter { it.startsWith("|") }.map { row ->
            require(row.endsWith("|"))
            row.drop(1).dropLast(1).split('|').map { it.trim() }.also { require(it.size == 5) }
        }.toList()
        require(rows.size == 5) { "Expected one header, a separator and three example rows." }
        val categories = rows.first().drop(1)
        require(categories == listOf("Masculine", "Feminine", "Neuter", "Plural"))
        require(rows[1].all { it.matches(Regex("-{3,}")) })
        require(rows.drop(2).map { it[0] } == listOf("hard (most adjectives)", "stressed ending", "soft"))
        val word = Regex("[А-Яа-яЁё]+(?:\u0301[А-Яа-яЁё]*)?")
        return rows.drop(2).flatMap { row ->
            val base = row[1].substringBefore(' ')
            categories.mapIndexed { index, category ->
                val parts = row[index + 1].split(' ')
                require(parts.size == 2 && parts.all(word::matches)) { "Invalid phrase for $category" }
                Prompt(row[0], category, base, parts[1], parts[0])
            }
        }.also { prompts -> require(prompts.distinctBy { it.phrase }.size == prompts.size) }
    }
}

/** Keep first tries, including their assisted subset, separate from repairs. */
@ConsistentCopyVisibility
data class Round private constructor(
    private val queue: List<Prompt>,
    val total: Int,
    val attempted: Int = 0,
    val firstRight: Int = 0,
    val repairs: Int = 0,
    val helped: Int = 0,
    val helpedRight: Int = 0,
    val missed: List<Prompt> = emptyList(),
    val retried: List<Prompt> = emptyList(),
    val firstMarks: Map<Prompt, Pair<Boolean, Boolean>> = emptyMap(),
    val repairedItems: Set<Prompt> = emptySet(),
) {
    val current get() = queue.firstOrNull()
    val remaining get() = queue.size
    val reviewing get() = attempted == total
    val pendingRepair get() = if (reviewing) queue.distinct().size else missed.size

    fun advance(input: String, withHelp: Boolean = false): Round {
        val prompt = current ?: return this
        val verdict = prompt.check(input)
        if (verdict == Check.EMPTY || verdict == Check.LAYOUT) return this
        val correct = verdict == Check.RIGHT
        val nextMissed = if (!reviewing && !correct && prompt !in missed) missed + prompt else missed
        val nextRetried = if (reviewing && prompt !in retried) retried + prompt else retried
        var nextQueue = queue.drop(1) + if (correct) emptyList() else listOf(prompt)
        val nextAttempted = if (reviewing) attempted else attempted + 1
        if (nextAttempted == total) {
            nextQueue = nextQueue.distinct().let { items ->
                items.filter { it !in nextRetried } + items.filter { it in nextRetried }
            }
        }
        return copy(
            queue = nextQueue,
            attempted = nextAttempted,
            firstRight = if (!reviewing && correct) firstRight + 1 else firstRight,
            helped = if (!reviewing && withHelp) helped + 1 else helped,
            helpedRight = if (!reviewing && withHelp && correct) helpedRight + 1 else helpedRight,
            repairs = if (reviewing && correct) repairs + 1 else repairs,
            missed = nextMissed,
            retried = nextRetried,
            firstMarks = if (!reviewing && prompt !in firstMarks) firstMarks + (prompt to (correct to withHelp)) else firstMarks,
            repairedItems = if (reviewing && correct) repairedItems + prompt else repairedItems,
        )
    }

    fun groupScore(group: String, items: List<Prompt> = Agreement.recall()): GroupScore {
        val members = items.filter { Agreement.recallGroup(it) == group }
        val marks = members.mapNotNull { firstMarks[it] }
        return GroupScore(
            total = members.size,
            attempted = marks.size,
            firstRight = marks.count { it.first },
            helped = marks.count { it.second },
            helpedRight = marks.count { it.first && it.second },
            repairs = members.count { it in repairedItems },
        )
    }

    companion object {
        fun start(prompts: List<Prompt>, random: Random = Random.Default): Round {
            require(prompts.isNotEmpty())
            return Round(prompts.shuffled(random), prompts.size)
        }
    }
}


data class GroupScore(
    val total: Int,
    val attempted: Int,
    val firstRight: Int,
    val helped: Int,
    val helpedRight: Int,
    val repairs: Int,
) {
    val unassistedAttempted get() = attempted - helped
    val unassistedRight get() = firstRight - helpedRight
}

enum class Page { LEARN, COMPARE, PRACTICE }

data class GuideItem(val model: Prompt, val target: Prompt)

/** Nine unscored comparisons: each row's masculine model to feminine, neuter and plural. */
class Comparison(private val prompts: List<Prompt>) {
    val columns = listOf("Masculine", "Feminine", "Neuter", "Plural")
    val choices = prompts.filter { it.pattern == prompts.first().pattern }
    val items = prompts.chunked(4).flatMap { row ->
        val model = row.single { it.category == "Masculine" }
        listOf("Feminine", "Neuter", "Plural").map { category ->
            GuideItem(model, row.single { it.category == category })
        }
    }
    val model get() = items.first().model
    val target get() = items.first().target
    fun row(item: GuideItem) = prompts.filter { it.pattern == item.model.pattern }
}

/** Keep the active response intact across page changes, even after checking it. */
data class Lesson(
    val round: Round,
    val page: Page = Page.LEARN,
    val started: Boolean = false,
    val choice: Prompt? = null,
    val guidedTries: Int = 0,
    val draft: String = "",
    val result: Check? = null,
    val withHelp: Boolean = false,
    val finishedAt: Long? = null,
    val practice: Round? = null,
    val recallUsed: Boolean = false,
    val openedAfterPractice: Boolean = false,
    val selected: Prompt? = null,
    val guidedIndex: Int = 0,
    val columnChoice: String? = null,
    val hintShown: Boolean = false,
    val practiceStartedAt: Long? = null,
    val recallStartedAt: Long? = null,
    val recallFinishedAt: Long? = null,
) {
    fun guideSolved(comparison: Comparison): Boolean {
        val item = comparison.items.getOrNull(guidedIndex) ?: return false
        return columnChoice == item.target.category && choice == item.target
    }
    val checked get() = result == Check.RIGHT || result == Check.FORM || result == Check.STRESS

    fun open(next: Page, now: Long = System.nanoTime()): Lesson {
        val afterPractice = !recallUsed && round.current == null
        return copy(
            page = next,
            started = started || next == Page.PRACTICE,
            withHelp = withHelp || (page == Page.PRACTICE && next != page && round.current != null && !checked),
            openedAfterPractice = openedAfterPractice ||
                (afterPractice && next != page && (next == Page.LEARN || next == Page.COMPARE)),
            practiceStartedAt = practiceStartedAt ?: if (next == Page.PRACTICE) now else null,
        )
    }

    fun elapsedSeconds(start: Long?, end: Long?): Long? {
        if (start == null || end == null) return null
        return (end - start).coerceAtLeast(0) / 1_000_000_000L
    }

    fun select(card: Prompt): Lesson =
        if (page != Page.LEARN) this else copy(selected = card)

    fun choose(comparison: Comparison, index: Int): Lesson {
        if (page != Page.COMPARE || guideSolved(comparison)) return this
        val item = comparison.items.getOrNull(guidedIndex) ?: return this
        if (columnChoice != item.target.category) {
            val category = comparison.columns.getOrNull(index) ?: return this
            return copy(columnChoice = category, guidedTries = guidedTries + 1)
        }
        val selected = comparison.row(item).getOrNull(index) ?: return this
        return copy(choice = selected, guidedTries = guidedTries + 1)
    }

    fun nextGuide(comparison: Comparison): Lesson {
        if (page != Page.COMPARE || !guideSolved(comparison) || guidedIndex >= comparison.items.lastIndex) return this
        return copy(guidedIndex = guidedIndex + 1, columnChoice = null, choice = null)
    }

    fun edit(value: String): Lesson =
        if (page != Page.PRACTICE || checked || round.current == null) this else copy(draft = value, result = null)

    // Monotonic nanoseconds. Only the completed initial round can start a delay.
    fun secondsLeft(now: Long): Long? {
        val start = finishedAt ?: return null
        if (recallUsed || round.current != null) return null
        val remaining = (300_000_000_000L - (now - start)).coerceAtLeast(0)
        return (remaining + 999_999_999L) / 1_000_000_000L
    }

    fun revealHint(): Lesson {
        if (page != Page.PRACTICE || checked || round.current == null || hintShown) return this
        return copy(hintShown = true, withHelp = true)
    }

    fun beginRecall(now: Long): Lesson {
        if (page != Page.PRACTICE || secondsLeft(now) != 0L) return this
        return copy(round = Round.start(Agreement.recall()), practice = round, recallUsed = true,
            hintShown = false, withHelp = false, recallStartedAt = now)
    }

    fun restart(prompts: List<Prompt>, now: Long = System.nanoTime()) =
        Lesson(Round.start(prompts), recallUsed = recallUsed).open(Page.PRACTICE, now)

    fun submit(now: Long = System.nanoTime()): Lesson {
        if (page != Page.PRACTICE || draft.isBlank()) return this
        val card = round.current ?: return this
        if (!checked) return copy(result = card.check(draft))
        val next = round.advance(draft, withHelp)
        val recalling = practice != null
        return copy(round = next, draft = "", result = null, withHelp = false, hintShown = false,
            finishedAt = if (next.current == null && !recalling) now else finishedAt,
            recallFinishedAt = if (next.current == null && recalling) now else recallFinishedAt)
    }
}
