package dev.russiancompanion.pilot

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class AgreementTest {
    private val cards = Agreement.load()

    @Test fun sourceTableIsComplete() {
        assertEquals(12, cards.size)
        assertEquals(3, cards.map { it.pattern }.distinct().size)
        assertEquals(setOf(3), cards.groupingBy { it.category }.eachCount().values.toSet())
        assertEquals("но́вая кни́га", cards[1].phrase)
        assertEquals("си́ние глаза́", cards.last().phrase)
    }

    @Test fun answersAllowOptionalStressButRespectAnExplicitMark() {
        for (card in cards) {
            assertEquals(Check.RIGHT, card.check(card.answer))
            assertEquals(Check.RIGHT, card.check("  " + card.answer.replace("\u0301", "").uppercase() + " "))
        }
        assertEquals(Check.STRESS, cards[1].check("нова́я"))
        assertEquals(Check.FORM, cards[1].check(cards[0].answer))
        assertEquals(Check.LAYOUT, cards[1].check("нoвая")) // Latin o
        assertEquals(Check.EMPTY, cards[1].check("  "))
        assertEquals(Check.RIGHT, cards.first().check("новыи\u0306"))
    }

    @Test fun changedOrDamagedTablesFailClosed() {
        val markdown = javaClass.getResourceAsStream("/pilot/unit-07.md")!!.bufferedReader().use { it.readText() }
        for (bad in listOf("", markdown.replace("Masculine", "Other"), markdown.replace(cards[0].phrase, ""),
            markdown.replace(cards[0].phrase, cards[1].phrase), markdown.replace("## 2. Agreement", "## Removed"))) {
            assertTrue(runCatching { Agreement.parse(bad) }.isFailure)
        }
        assertEquals(cards, Agreement.parse(markdown.replace("\r\n", "\n").replace("\n", "\r\n")))
    }

    @Test fun missedPromptsComeBackWithoutRewritingFirstPassAccuracy() {
        var round = Round.start(cards, Random(7))
        val missed = round.current!!
        assertSame(round, round.advance(""))
        assertSame(round, round.advance("wrong keyboard"))
        round = round.advance(missed.answer + missed.answer)
        repeat(11) { round = round.advance(round.current!!.answer) }
        assertTrue(round.reviewing)
        assertEquals(1, round.remaining)
        assertEquals(missed, round.current)
        round = round.advance(missed.answer + missed.answer)
        assertEquals(1, round.remaining)
        round = round.advance(missed.answer)
        assertEquals(0, round.remaining)
        assertEquals(11, round.firstRight)
        assertEquals(1, round.repairs)
        assertSame(round, round.advance(missed.answer))
    }

    @Test fun aPerfectRoundEndsAfterTwelveAnswers() {
        var round = Round.start(cards)
        repeat(12) { round = round.advance(round.current!!.answer) }
        assertEquals(0, round.remaining)
        assertEquals(12, round.firstRight)
        assertEquals(0, round.repairs)
    }
}
