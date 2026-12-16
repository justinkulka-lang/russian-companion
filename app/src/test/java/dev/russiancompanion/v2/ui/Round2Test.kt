package dev.russiancompanion.v2.ui

import java.io.File
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Round 2 (12/14/2026): the vocabulary round and the audit's Medium and Low items. */
class Round2Test {
    private val root = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }
    private val assets = File(root, "app/src/main/assets")
    private val words by lazy { parseVocab(File(assets, "vocab/words.tsv").readText()) }

    @Test fun everydayWordsFromTheComparisonComeBeforeUnitTwenty() {
        val byWord = words.associateBy { plainWord(it.russian) }
        for (w in listOf("ваш", "наш", "собака", "мальчик", "виза", "снег", "футбол", "поликлиника", "холодильник",
            "домашний", "честный", "очки", "подарить", "прибыть", "никогда", "вопрос", "экзамен", "ошибка", "поэтому", "кровать")) {
            val word = byWord[plainWord(w)]
            assertTrue(w, word != null && word.unit <= WORD_PACE_LAST_UNIT)
        }
        assertTrue(words.count { it.unit <= WORD_PACE_LAST_UNIT } >= 1750)
        // Outdated items stay out.
        assertNull(byWord[plainWord("телеграмма")])
        assertNull(byWord[plainWord("кассета")])
    }

    @Test fun thePaceIsTheWordsLeftOverTheDaysLeft() {
        val today = LocalDate.of(2026, 12, 15).toEpochDay()
        val days = WORD_PACE_DAY.toEpochDay() - today + 1
        assertEquals(((1768 + days - 1) / days).toInt(), wordsPerDayNeeded(1768, today))
        assertEquals(0, wordsPerDayNeeded(0, today))
        assertEquals(40, wordsPerDayNeeded(40, WORD_PACE_DAY.toEpochDay() + 10))
        assertTrue(WORD_DAILY_NEW_DEFAULT in WORD_DAILY_NEW_CHOICES)
        assertTrue(wordsPerDayNeeded(words.count { it.unit <= WORD_PACE_LAST_UNIT }, today) <= WORD_DAILY_NEW_DEFAULT)
        val met = words.filter { it.unit <= WORD_PACE_LAST_UNIT }.take(3).associate { it.id to WordState(1, today) }
        assertEquals(words.count { it.unit <= WORD_PACE_LAST_UNIT } - 3, wordsNotYetMet(words, met))
    }

    @Test fun aSavedSittingIsRebuiltFromWordIds() {
        val sample = words.take(3)
        val cards = listOf(WordCard(sample[0], WordCardKind.MEET), WordCard(sample[1], WordCardKind.MEANING, listOf("a", "b c")),
            WordCard(sample[2], WordCardKind.SPELL))
        val byId = words.associateBy { it.id }
        assertEquals(cards, decodeWordCards(encodeWordCards(cards), byId))
        // A word no longer in the bank is dropped, not guessed.
        assertEquals(cards.drop(1), decodeWordCards(encodeWordCards(cards), byId - sample[0].id))
        assertEquals(emptyList<WordCard>(), decodeWordCards(listOf("broken"), byId))
    }

    @Test fun aUnitWithTwoFastAlbumsOpensBoth() {
        assertEquals(listOf(6, 7), FastLessons.forUnit(12))
        assertEquals(-12, listeningFastFor(setOf(6, 7), listOf(6, 7), 12))
        assertEquals(-12, listeningFastFor(setOf(7), listOf(6, 7), 12))
        assertEquals(0, listeningFastFor(emptySet(), listOf(1), 1))
        assertEquals(setOf(6, 7), listeningFilter(-12))
        assertEquals(setOf(4), listeningFilter(4))
        assertNull(listeningFilter(0))
        assertNull(listeningFilter(null))
    }

    @Test fun stretchFollowUpsAreMarked() {
        val situations = parseSpeaking(File(assets, SPEAKING_PATH).readText())
        val family = situations.single { it.id == "family" }
        assertEquals(listOf(true, true, false), family.followUps.map { it.stretch })
        assertTrue(situations.flatMap { it.followUps }.none { it.russian.startsWith("+") })
        assertEquals(16, situations.flatMap { it.followUps }.count { it.stretch })
    }

    @Test fun aLineStopsShowingSoonAfterItEnds() {
        val sample = listOf(FollowLine("t", 1000, 2000, "а", ""))
        assertEquals(0, currentFollowLine(sample, 2000 + FOLLOW_TAIL_MS))
        assertEquals(-1, currentFollowLine(sample, 2001 + FOLLOW_TAIL_MS))
        assertTrue(FOLLOW_TAIL_MS < 1000)
    }

    @Test fun aPageOffersItsUnmetWordsOnce() {
        val dog = words.single { plainWord(it.russian) == plainWord("собака") }
        val page = NotePage("p", listOf(NoteBlock.Paragraph("Это моя собака."), NoteBlock.Story(listOf("Соба́ка тут." to "The dog is here."))))
        assertEquals(listOf(dog.id), pageNewWords(page, words, emptySet(), emptyList()).filter { it.id == dog.id }.map { it.id })
        assertFalse(pageNewWords(page, words, setOf(dog.id), emptyList()).any { it.id == dog.id })
        assertFalse(pageNewWords(page, words, emptySet(), listOf(dog.id)).any { it.id == dog.id })
    }

    @Test fun spellingCuesDistinguishNewAspectAndMotionPairs() {
        val byId = words.associateBy { it.id }
        assertEquals("спеши́ть", byId.getValue("x-спешить").russian)
        assertEquals("заче́м", byId.getValue("x-зачем").russian)
        assertEquals(7, byId.getValue("x-горький").unit)
        assertEquals(15, byId.getValue("x-вагон").unit)
        assertEquals(12, byId.getValue("f-rus-5aa91b45").unit)
        assertTrue("imperfective" in byId.getValue("x-объяснять").english)
        assertTrue("vehicle" in byId.getValue("x-приезжать").english)
        assertFalse(byId.getValue("x-менять").english == byId.getValue("x-изменять").english)
    }

    @Test fun pageImportsDoNotConfuseStressOrDots() {
        val page = NotePage("p", listOf(NoteBlock.Paragraph("Дома́. Всё.")))
        val expected = setOf("дома́", "всё")
        val cards = pageNewWords(page, words, emptySet(), emptyList())
        assertEquals(expected, cards.map { it.russian.lowercase() }.toSet())
        assertTrue(pageNewWords(page, words, emptySet(), cards.map { it.id }).isEmpty())
    }

    @Test fun onlyTheUnseenCardsThroughTwentyAffectPace() {
        val bank = listOf(1, 7, 9, 20, 20, 21).mapIndexed { i, unit -> VocabWord(i.toString(), unit, "", "", "") }
        val states = listOf(WORD_ANKI_BOX, 0, 2, 6).mapIndexed { i, box -> i.toString() to WordState(box, 0) }.toMap()
        assertEquals(1, wordsNotYetMet(bank, states))
        assertEquals(10, WORD_DAILY_NEW_DEFAULT)
        assertEquals(listOf(5, 8, 10, 12), WORD_DAILY_NEW_CHOICES.toList())
        val target = WORD_PACE_DAY.toEpochDay()
        assertEquals(0L, remainingWordSlots(target + 1, 0, 12))
        assertEquals(0L, remainingWordSlots(target, 10, 10))
        assertEquals(2L, remainingWordSlots(target, 10, 12))
        assertEquals(10L, remainingWordSlots(target - 1, 12, 10))
        assertEquals(16L, remainingWordSlots(target - 1, 8, 12))
        assertEquals(9, wordsPerDayNeeded(9, WORD_PACE_DAY.toEpochDay()))
        assertEquals(5, wordsPerDayNeeded(9, WORD_PACE_DAY.toEpochDay() - 1))
    }
}
