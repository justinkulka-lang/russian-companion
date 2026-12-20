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

    private companion object {
        const val ACUTE = "\u0301"
    }
}

enum class Check { EMPTY, LAYOUT, FORM, STRESS, RIGHT }

/** Read only the nominative agreement table in the checked-in personal lesson. */
object Agreement {
    fun load(): List<Prompt> {
        val stream = checkNotNull(javaClass.getResourceAsStream("/pilot/unit-07.md")) {
            "Unit 7 was not packaged."
        }
        return stream.bufferedReader(Charsets.UTF_8).use { parse(it.readText()) }
    }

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

/** The first pass measures independent answers. Repairs cannot change that score. */
@ConsistentCopyVisibility
data class Round private constructor(
    private val queue: List<Prompt>,
    val total: Int,
    val attempted: Int = 0,
    val firstRight: Int = 0,
    val repairs: Int = 0,
) {
    val current get() = queue.firstOrNull()
    val remaining get() = queue.size
    val reviewing get() = attempted == total

    fun advance(input: String): Round {
        val prompt = current ?: return this
        val verdict = prompt.check(input)
        if (verdict == Check.EMPTY || verdict == Check.LAYOUT) return this
        val correct = verdict == Check.RIGHT
        return copy(
            queue = queue.drop(1) + if (correct) emptyList() else listOf(prompt),
            attempted = if (reviewing) attempted else attempted + 1,
            firstRight = if (!reviewing && correct) firstRight + 1 else firstRight,
            repairs = if (reviewing && correct) repairs + 1 else repairs,
        )
    }

    companion object {
        fun start(prompts: List<Prompt>, random: Random = Random.Default): Round {
            require(prompts.isNotEmpty())
            return Round(prompts.shuffled(random), prompts.size)
        }
    }
}
