package dev.russiancompanion.v2.ui

import java.io.File
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Personal edition, Phase 4: the word list covers all 30 units and the trainer schedules words as described. */
class WordTrainerTest {
    private val root = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }
    private val assets = File(root, "app/src/main/assets")
    private val words by lazy { parseVocab(File(assets, VOCAB_PATH).readText()) }

    @Test fun everyUnitHasWordsAndEveryRecordingExists() {
        assertEquals(1229, words.size)
        assertEquals(1227, words.map { plainWord(it.russian) }.toSet().size)
        assertFalse(words.any { word -> word.english.any { Character.UnicodeBlock.of(it) == Character.UnicodeBlock.CYRILLIC } })
        assertEquals((1..30).toSet(), words.map { it.unit }.toSet())
        (1..30).forEach { unit -> assertTrue("unit $unit", words.count { it.unit == unit } >= 15) }
        assertEquals(words.size, words.map { it.id }.toSet().size)
        assertEquals(1000, words.count { it.audioPath != null })
        assertEquals(1000, words.mapNotNull { it.audioPath }.distinct().size)
        words.mapNotNull { it.audioPath }.forEach { path -> assertTrue(path, File(assets, path).isFile) }
        words.forEach { assertTrue(it.id, it.russian.isNotBlank() && it.english.isNotBlank()) }
    }

    @Test fun theRecordingDistinguishesHomeFromHouses() {
        val home = words.single { it.english == "at home" }
        val houses = words.single { it.english == "houses" }
        assertEquals("rus-aa85a0e2", home.clip)
        assertEquals(null, houses.audioPath)
        assertFalse(home.russian == houses.russian)
        assertTrue(words.any { it.clip == "rus-8dd7cbaf" })
    }

    @Test fun listeningChoicesDistinguishSoundsAsWellAsSpellings() {
        for ((left, right) in listOf("кот" to "код", "лук" to "луг", "плот" to "плод", "пруд" to "прут", "медь" to "меть")) {
            assertEquals(listeningKey(left), listeningKey(right))
            assertFalse(plainWord(left) == plainWord(right))
        }
        val pool = words.filter { it.unit <= MOCK_LAST_UNIT }
        val cat = pool.single { it.russian == "кот" }
        assertTrue(pool.any { it.russian == "код" })
        val choices = russianOptions(cat, pool, Random(23))
        assertFalse("код" in choices)
        assertTrue("кот" in choices)
        words.filter { it.audioPath != null }.forEachIndexed { i, word ->
            val options = russianOptions(word, words, Random(i))
            assertEquals(word.id, 4, options.map(::listeningKey).toSet().size)
            assertEquals(word.id, 1, options.count { it == word.russian })
        }
    }

    @Test fun rightAnswersSpaceOutAndMissesAreDueToday() {
        val first = nextWordState(null, correct = true, today = 100)
        assertEquals(WordState(1, 101), first)
        val second = nextWordState(first, correct = true, today = 101)
        assertEquals(WordState(2, 104), second)
        assertEquals(WordState(1, 104), nextWordState(second, correct = false, today = 104))
        var top: WordState? = null
        repeat(10) { top = nextWordState(top, true, 0) }
        assertEquals(WORD_TOP_BOX, top!!.box)
    }

    @Test fun aSittingMeetsNewWordsThenAsksDueAndNewOnes() {
        val pool = (1..40).map { VocabWord("w$it", 1, "r$it", "e$it", if (it % 2 == 0) "clip$it" else "") }
        val states = mapOf("w1" to WordState(1, 5), "w2" to WordState(3, 5), "w3" to WordState(2, 99))
        val cards = buildWordSession(pool, states, today = 10, random = Random(1))
        val meet = cards.filter { it.kind == WordCardKind.MEET }
        assertEquals(10, meet.size)
        assertTrue(meet.none { it.word.id in states })
        val asked = cards.filter { it.kind != WordCardKind.MEET }.map { it.word.id }
        assertEquals(12, asked.size)
        assertTrue("w1" in asked && "w2" in asked && "w3" !in asked)
        assertEquals(WordCardKind.SPELL, cards.last { it.word.id == "w2" }.kind)
        cards.filter { it.kind == WordCardKind.MEANING || it.kind == WordCardKind.LISTEN }.forEach { card ->
            assertEquals(4, card.options.size)
            assertEquals(4, card.options.toSet().size)
            val target = if (card.kind == WordCardKind.MEANING) card.word.english else card.word.russian
            assertTrue(target in card.options)
        }
    }

    @Test fun spellingIgnoresStressCaseAndYo() {
        val word = VocabWord("x", 1, "е́щё", "still", "")
        assertTrue(spelledRight("Еще", word))
        assertTrue(spelledRight(" ещё ", word))
        assertFalse(spelledRight("ещ", word))
    }

    @Test fun scopesFilterByUnit() {
        val pool = (1..30).map { VocabWord("w$it", it, "r$it", "e$it", "") }
        assertEquals(1, wordsInScope(pool, WordScope.UNIT, 7, 12).size)
        assertEquals(12, wordsInScope(pool, WordScope.UP_TO_CURRENT, 7, 12).size)
        assertEquals(30, wordsInScope(pool, WordScope.ALL, 7, 12).size)
    }
}
