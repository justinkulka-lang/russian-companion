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

    @Test fun markedEndingsKeepThePackagedStressOnTheRightLetter() {
        assertEquals(listOf("ый", "ая", "ое", "ые", "о́й", "а́я", "о́е", "ы́е", "ий", "яя", "ее", "ие"),
            cards.map { it.ending })
        assertEquals(listOf("Masculine", "Feminine", "Neuter", "Plural"),
            Comparison(cards).choices.map { it.category })
    }

    @Test fun comparisonIsUnscoredAndLocksOnceSolved() {
        val guide = Comparison(cards)
        assertEquals(9, guide.items.size)
        assertEquals(9, guide.items.map { it.model.pattern to it.target.category }.toSet().size)
        assertEquals(cards[0], guide.model)
        assertEquals(cards[1], guide.target)
        assertTrue(guide.items.none { item -> Agreement.recall().any { it.phrase == item.target.phrase } })
        val original = Round.start(cards)
        val intro = Lesson(original)
        assertSame(intro, intro.choose(guide, 1))
        val wrongColumn = intro.open(Page.COMPARE).choose(guide, 0)
        assertEquals("Masculine", wrongColumn.columnChoice)
        assertEquals(null, wrongColumn.choice)
        assertSame(wrongColumn, wrongColumn.submit())
        val column = wrongColumn.open(Page.LEARN).open(Page.COMPARE).choose(guide, 1)
        assertEquals("Feminine", column.columnChoice)
        val wrongForm = column.choose(guide, 0)
        assertEquals(guide.model, wrongForm.choice)
        val solved = wrongForm.choose(guide, 1)
        assertEquals(guide.target, solved.choice)
        assertTrue(solved.guideSolved(guide))
        assertSame(solved, solved.choose(guide, 2))
        assertEquals(4, solved.guidedTries)
        val next = solved.nextGuide(guide)
        assertEquals(1, next.guidedIndex)
        assertEquals(null, next.columnChoice)
        val practice = solved.open(Page.PRACTICE)
        assertSame(original, practice.round)
        assertEquals(false, practice.withHelp)
        val resumed = practice.open(Page.COMPARE)
        assertEquals(solved.choice, resumed.choice)
        assertEquals(solved.guidedIndex, resumed.guidedIndex)
        var walk = Lesson(original).open(Page.COMPARE)
        for (item in guide.items) {
            walk = walk.choose(guide, guide.columns.indexOf(item.target.category))
            walk = walk.choose(guide, guide.row(item).indexOf(item.target))
            assertTrue(walk.guideSolved(guide))
            if (item != guide.items.last()) walk = walk.nextGuide(guide)
        }
        assertEquals(8, walk.guidedIndex)
        assertSame(original, walk.round)
    }

    @Test fun returningToPracticePreservesTheDraftAndCountsHelpOnce() {
        val round = Round.start(cards)
        val direct = Lesson(round).open(Page.PRACTICE).open(Page.PRACTICE)
        assertSame(direct, direct.submit())
        assertEquals(false, direct.withHelp)
        val answer = round.current!!.answer
        val draft = direct.edit(answer.take(2))
        val back = draft.open(Page.LEARN).open(Page.COMPARE).choose(Comparison(cards), 0)
            .open(Page.PRACTICE).open(Page.LEARN).open(Page.PRACTICE)
        assertSame(round, back.round)
        assertEquals(draft.draft, back.draft)
        assertTrue(back.withHelp)
        val slip = back.edit("x" + answer).submit().submit()
        assertEquals(Check.LAYOUT, slip.result)
        assertSame(round, slip.round)
        val checked = slip.edit(answer.replace("\u0301", "")).submit()
        assertTrue(checked.checked)
        assertSame(checked, checked.edit(""))
        val next = checked.submit()
        assertEquals(1, next.round.attempted)
        assertEquals(1, next.round.firstRight)
        assertEquals(1, next.round.helped)
        assertEquals(1, next.round.helpedRight)
        assertEquals(false, next.withHelp)
        assertEquals("", next.draft)
    }

    @Test fun helpAfterFeedbackCannotChangeAResultAndAssistedRetriesStaySeparate() {
        val round = Round.start(cards)
        val missed = round.current!!
        val checked = Lesson(round).open(Page.PRACTICE).edit(missed.answer + missed.answer).submit()
        val back = checked.open(Page.COMPARE).open(Page.PRACTICE)
        assertEquals(checked, back)
        assertEquals(Check.FORM, back.result)
        var lesson = back.submit()
        repeat(11) { lesson = lesson.edit(lesson.round.current!!.answer).submit().submit() }
        assertEquals(missed, lesson.round.current)
        lesson = lesson.open(Page.LEARN).open(Page.PRACTICE).edit(missed.answer).submit().submit()
        assertEquals(0, lesson.round.helped)
        assertEquals(11, lesson.round.firstRight)
        assertEquals(1, lesson.round.repairs)
        assertEquals(0, lesson.round.remaining)
        assertSame(lesson, lesson.submit())
    }

    @Test fun evenAnIncorrectAssistedAnswerUsesOneFirstTry() {
        val first = Lesson(Round.start(cards)).open(Page.PRACTICE)
        val wrong = first.round.current!!.answer.repeat(2)
        val next = first.open(Page.LEARN).open(Page.PRACTICE).edit(wrong).submit().submit()
        assertEquals(1, next.round.helped)
        assertEquals(0, next.round.helpedRight)
        assertEquals(1, next.round.attempted)
        assertEquals(0, next.round.firstRight)
        assertEquals(12, next.round.remaining)
    }

    @Test fun correctionsContrastOnlyKnownFormsInTheSameRow() {
        var comparisons = 0
        for (target in cards) {
            for (other in cards) {
                val feedback = target.correction(other.answer, cards)
                when {
                    other == target -> assertEquals(null, feedback)
                    other.pattern != target.pattern -> assertTrue(feedback!!.startsWith("Check the spelling"))
                    else -> {
                        comparisons++
                        val expected = if (other.answer == target.dictionaryForm && target.dictionaryForm != target.answer) {
                            "You entered the dictionary form.  ${target.noun} is ${target.category.lowercase()}, so use -${target.ending}.  ${target.phrase}"
                        } else {
                            "${other.answer} is ${other.category.lowercase()}.  " +
                                "${target.noun} is ${target.category.lowercase()}, so use -${target.ending}.  ${target.phrase}"
                        }
                        assertEquals(expected, feedback)
                        assertTrue(feedback!!.contains(target.category.lowercase()))
                        assertTrue(feedback.contains("-${target.ending}"))
                        assertTrue(feedback.endsWith(target.phrase))
                        assertEquals(expected, target.correction(" " + other.answer.uppercase().replace("\u0301", "") + " ", cards))
                    }
                }
            }
        }
        assertEquals(36, comparisons)
    }

    @Test fun stressAndKeyboardSlipsAreSeparateFromAnUnknownForm() {
        val target = cards[1]
        assertEquals(null, target.correction(" ", cards))
        assertEquals(null, target.correction("нoвая", cards))
        assertEquals(null, target.correction("новая", cards))
        assertTrue(target.correction("нова́я", cards)!!.contains("stress"))
        assertTrue(target.correction("нова́я", cards)!!.contains(target.category.lowercase()))
        assertTrue(target.correction("нова́я", cards)!!.endsWith(target.phrase))
        val unknown = target.correction(target.answer.repeat(2), cards)!!
        assertTrue(unknown.startsWith("Check the spelling"))
        assertTrue(unknown.contains(target.noun))
        assertTrue(unknown.contains("-${target.ending}"))
        assertTrue(unknown.endsWith(target.phrase))
        val otherRow = cards.first { it.dictionaryForm != target.dictionaryForm }
        val otherUnknown = target.correction(otherRow.answer, cards)!!
        assertTrue(otherUnknown.startsWith("Check the spelling"))
        assertTrue(!otherUnknown.contains("is ${otherRow.category.lowercase()}"))
    }

    @Test fun correctionStillExplainsTheRequeuedItemWithoutChangingFirstTryCredit() {
        var lesson = Lesson(Round.start(cards)).open(Page.PRACTICE)
        val card = lesson.round.current!!
        val wrong = cards.first { it != card && it.pattern == card.pattern }
        fun miss(): String {
            lesson = lesson.edit(wrong.answer).submit()
            assertEquals(Check.FORM, lesson.result)
            return lesson.round.current!!.correction(lesson.draft, cards)!!
        }
        val first = miss()
        lesson = lesson.submit()
        repeat(11) { lesson = lesson.edit(lesson.round.current!!.answer).submit().submit() }
        assertTrue(lesson.round.reviewing)
        assertEquals(first, miss())
        val end = lesson.submit().edit(card.answer).submit().submit().round
        assertEquals(11, end.firstRight)
        assertEquals(1, end.repairs)
        assertEquals(0, end.remaining)
    }

    @Test fun reservedExamplesAreSourceBoundAndAbsentFromTeaching() {
        val items = Agreement.recall()
        assertEquals(listOf("ста́рое кре́сло", "интере́сная кни́га", "большо́е окно́", "но́вая кварти́ра", "но́вые кни́ги"),
            items.map { it.phrase })
        assertEquals(listOf("Reserved adjective forms", "Reserved adjective forms", "Reserved adjective forms",
            "Familiar form, new noun", "Familiar form, new noun"), items.map(Agreement::recallGroup))
        assertEquals(listOf("Neuter", "Feminine", "Neuter", "Feminine", "Plural"), items.map { it.category })
        val source = javaClass.getResourceAsStream("/pilot/unit-07.md")!!.bufferedReader().use { it.readText() }
        for (item in items.take(3)) {
            assertTrue(cards.none { item.check(it.answer) == Check.RIGHT })
            assertEquals(Check.FORM, item.check(item.dictionaryForm))
            assertTrue(runCatching { Agreement.recall(source.replace(item.answer, "")) }.isFailure)
            assertTrue(runCatching { Agreement.recall(source.replace(item.dictionaryForm, "")) }.isFailure)
        }
        for (item in items.drop(3)) {
            assertTrue(cards.any { item.check(it.answer) == Check.RIGHT })
            assertTrue(cards.none { it.phrase == item.phrase })
            assertTrue(runCatching { Agreement.recall(source.replace(item.phrase, "")) }.isFailure)
        }
        assertTrue(runCatching { Agreement.recall(source.replace("но́вая кварти́ра", "")) }.isFailure)
    }

    @Test fun delayStartsAfterRepairsAndSurvivesNavigationButResetsOnRestart() {
        var lesson = Lesson(Round.start(cards)).open(Page.PRACTICE)
        val start = 123L
        val due = start + 300_000_000_000L
        val miss = lesson.round.current!!
        lesson = lesson.edit(miss.answer.repeat(2)).submit().submit()
        repeat(11) { lesson = lesson.edit(lesson.round.current!!.answer).submit().submit() }
        assertSame(lesson, lesson.beginRecall(due))
        lesson = lesson.edit(miss.answer).submit().submit(start)
        assertEquals(300L, lesson.secondsLeft(start))
        assertEquals(1L, lesson.secondsLeft(due - 1))
        assertSame(lesson, lesson.beginRecall(due - 1))
        assertEquals(null, lesson.restart(cards).secondsLeft(due))
        val back = lesson.open(Page.LEARN).open(Page.PRACTICE)
        val recall = back.beginRecall(due)
        assertSame(lesson.round, recall.practice)
        assertEquals(5, recall.round.total)
        assertEquals(0, recall.round.attempted)
    }

    @Test fun recallScoresHelpAndRepairsSeparatelyAndCannotBeRepeatedAsFresh() {
        var lesson = Lesson(Round.start(cards)).open(Page.PRACTICE)
        repeat(12) { lesson = lesson.edit(lesson.round.current!!.answer).submit().submit(0L) }
        val original = lesson.round
        lesson = lesson.beginRecall(300_000_000_000L)
        val missed = lesson.round.current!!
        lesson = lesson.edit("x").submit()
        assertEquals(Check.LAYOUT, lesson.result)
        lesson = lesson.edit(missed.dictionaryForm).submit().submit()
        lesson = lesson.open(Page.COMPARE).open(Page.PRACTICE)
        repeat(5) { lesson = lesson.edit(lesson.round.current!!.answer).submit().submit() }
        assertSame(original, lesson.practice)
        assertEquals(12, original.firstRight)
        assertEquals(4, lesson.round.firstRight)
        assertEquals(1, lesson.round.helpedRight)
        assertEquals(1, lesson.round.repairs)
        assertEquals(0, lesson.round.remaining)
        assertSame(lesson, lesson.beginRecall(Long.MAX_VALUE))
        lesson = lesson.restart(cards)
        repeat(12) { lesson = lesson.edit(lesson.round.current!!.answer).submit().submit(0L) }
        assertSame(lesson, lesson.beginRecall(300_000_000_000L))
    }

    @Test fun recallRecordsOpeningLearnOrCompareOnlyAfterPracticeUntilRecallBegins() {
        fun finish(start: Long = 0L): Lesson {
            var lesson = Lesson(Round.start(cards)).open(Page.PRACTICE)
            repeat(12) { lesson = lesson.edit(lesson.round.current!!.answer).submit().submit(start) }
            return lesson
        }
        val due = 300_000_000_000L
        val untouched = finish()
        assertEquals(false, untouched.openedAfterPractice)
        assertEquals(300L, untouched.secondsLeft(0L))
        assertEquals(12, untouched.round.firstRight)
        assertEquals(false, untouched.open(Page.PRACTICE).openedAfterPractice)
        val during = Lesson(Round.start(cards)).open(Page.PRACTICE).open(Page.LEARN).open(Page.COMPARE)
            .open(Page.PRACTICE)
        assertEquals(false, during.openedAfterPractice)
        var beforeDone = during
        repeat(12) { beforeDone = beforeDone.edit(beforeDone.round.current!!.answer).submit().submit(0L) }
        assertEquals(false, beforeDone.openedAfterPractice)
        val learn = untouched.open(Page.LEARN)
        assertEquals(true, learn.openedAfterPractice)
        assertEquals(true, learn.open(Page.LEARN).open(Page.COMPARE).open(Page.LEARN).openedAfterPractice)
        val compare = untouched.open(Page.COMPARE)
        assertEquals(true, compare.openedAfterPractice)
        val expired = untouched.open(Page.PRACTICE)
        assertEquals(0L, expired.secondsLeft(due))
        val late = expired.open(Page.LEARN).open(Page.PRACTICE)
        assertEquals(true, late.openedAfterPractice)
        assertEquals(0L, late.secondsLeft(due))
        val recall = late.beginRecall(due)
        assertEquals(true, recall.openedAfterPractice)
        assertEquals(5, recall.round.total)
        assertEquals(12, recall.practice!!.firstRight)
        assertEquals(false, recall.withHelp)
        val helped = recall.open(Page.COMPARE).open(Page.PRACTICE)
        assertEquals(true, helped.openedAfterPractice)
        assertEquals(true, helped.withHelp)
        val cleanRecall = untouched.beginRecall(due).open(Page.LEARN).open(Page.PRACTICE)
        assertEquals(false, cleanRecall.openedAfterPractice)
        assertEquals(true, cleanRecall.withHelp)
        val restarted = late.restart(cards)
        assertEquals(false, restarted.openedAfterPractice)
        assertEquals(null, restarted.secondsLeft(due))
        var again = restarted
        repeat(12) { again = again.edit(again.round.current!!.answer).submit().submit(0L) }
        assertEquals(false, again.openedAfterPractice)
        assertEquals(300L, again.secondsLeft(0L))
        assertEquals(12, again.round.firstRight)
        assertEquals(0, again.round.helped)
    }

    @Test fun learnSelectionShowsEachPackagedCellWithoutChangingPractice() {
        val original = Round.start(cards, Random(3))
        var lesson = Lesson(original)
        assertEquals(null, lesson.selected)
        val opened = lesson.open(Page.PRACTICE)
        assertSame(opened, opened.select(cards[0]))
        for (card in cards) {
            lesson = Lesson(original).select(card)
            assertEquals(card, lesson.selected)
            assertEquals(card.dictionaryForm, lesson.selected!!.dictionaryForm)
            assertEquals(card.category, lesson.selected!!.category)
            assertEquals(card.pattern, lesson.selected!!.pattern)
            assertEquals(card.ending, lesson.selected!!.ending)
            assertEquals(card.phrase, lesson.selected!!.phrase)
            assertSame(original, lesson.round)
            assertEquals(0, lesson.round.attempted)
            assertEquals(0, lesson.guidedTries)
        }
        val reserved = Agreement.recall()
        assertTrue(cards.none { card -> reserved.any { it.phrase == card.phrase } })
        val practice = Lesson(original).open(Page.PRACTICE).edit(original.current!!.answer)
        assertSame(practice, practice.select(cards[1]))
        assertEquals(original.current!!.answer, practice.draft)
    }

    @Test fun optionalHintMarksHelpOnceWithoutChangingFirstAttempts() {
        val round = Round.start(cards, Random(5))
        val start = Lesson(round).open(Page.PRACTICE)
        assertEquals(false, start.hintShown)
        val hinted = start.revealHint()
        assertEquals(true, hinted.hintShown)
        assertEquals(true, hinted.withHelp)
        assertEquals(0, hinted.round.attempted)
        assertSame(hinted, hinted.revealHint())
        val back = hinted.open(Page.LEARN).open(Page.PRACTICE)
        assertEquals(true, back.hintShown)
        assertEquals(true, back.withHelp)
        val checked = back.edit(round.current!!.answer).submit()
        assertSame(checked, checked.revealHint())
        val next = checked.submit()
        assertEquals(1, next.round.attempted)
        assertEquals(1, next.round.helped)
        assertEquals(1, next.round.firstRight)
        assertEquals(false, next.hintShown)
        val clean = next.edit(next.round.current!!.answer).submit().submit()
        assertEquals(2, clean.round.attempted)
        assertEquals(1, clean.round.helped)
        assertEquals(2, clean.round.firstRight)
    }

    @Test fun repairQueueKeepsDistinctMissesAndPrioritizesNeverRetriedItems() {
        fun play(misses: Int): Pair<Round, List<Prompt>> {
            var round = Round.start(cards, Random(11))
            val missed = mutableListOf<Prompt>()
            repeat(12) {
                val card = round.current!!
                if (missed.size < misses) {
                    missed += card
                    round = round.advance(card.answer.repeat(2))
                } else round = round.advance(card.answer)
            }
            return round to missed
        }
        val (perfect, _) = play(0)
        assertEquals(0, perfect.pendingRepair)
        assertEquals(0, perfect.remaining)
        val (one, oneMiss) = play(1)
        assertTrue(one.reviewing)
        assertEquals(1, one.pendingRepair)
        assertEquals(oneMiss.single(), one.current)
        val (two, twoMiss) = play(2)
        assertEquals(2, two.pendingRepair)
        assertEquals(twoMiss.toSet(), setOf(two.current, two.advance(two.current!!.answer).current))
        var retry = two.advance(two.current!!.answer.repeat(2))
        assertEquals(2, retry.remaining)
        assertEquals(2, retry.queueDistinct())
        assertEquals(twoMiss[1], retry.current)
        retry = retry.advance(retry.current!!.answer)
        assertEquals(1, retry.repairs)
        assertEquals(1, retry.remaining)
        assertEquals(twoMiss[0], retry.current)
        val done = retry.advance(retry.current!!.answer)
        assertEquals(2, done.repairs)
        assertEquals(0, done.remaining)
        assertEquals(10, done.firstRight)
        val (all, _) = play(12)
        assertEquals(12, all.pendingRepair)
        assertEquals(0, all.firstRight)
        var seen = mutableSetOf<Prompt>()
        var walk = all
        repeat(12) {
            assertTrue(seen.add(walk.current!!))
            walk = walk.advance(walk.current!!.answer)
        }
        assertEquals(12, walk.repairs)
        assertEquals(0, walk.remaining)
        val invalid = one.advance("")
        assertSame(one, invalid)
        assertSame(one, one.advance("wrong keyboard"))
    }

    private fun Round.queueDistinct() = pendingRepair

    @Test fun sessionTimesAreDeterministicAndClearOnRestart() {
        var lesson = Lesson(Round.start(cards)).open(Page.PRACTICE, 1_000_000_000L)
        assertEquals(1_000_000_000L, lesson.practiceStartedAt)
        repeat(12) { lesson = lesson.edit(lesson.round.current!!.answer).submit().submit(6_000_000_000L) }
        assertEquals(5L, lesson.elapsedSeconds(lesson.practiceStartedAt, lesson.finishedAt))
        assertEquals(null, lesson.elapsedSeconds(lesson.practiceStartedAt, null))
        lesson = lesson.beginRecall(306_000_000_000L)
        assertEquals(300L, lesson.elapsedSeconds(lesson.finishedAt, lesson.recallStartedAt))
        repeat(5) { lesson = lesson.edit(lesson.round.current!!.answer).submit().submit(310_000_000_000L) }
        assertEquals(4L, lesson.elapsedSeconds(lesson.recallStartedAt, lesson.recallFinishedAt))
        assertEquals(0, lesson.round.helped)
        assertEquals(5, lesson.round.firstRight)
        assertEquals(3 + 2, Agreement.recall().size)
        val restarted = lesson.restart(cards, 400_000_000_000L)
        assertEquals(400_000_000_000L, restarted.practiceStartedAt)
        assertEquals(null, restarted.recallStartedAt)
        assertEquals(null, restarted.finishedAt)
        assertEquals(null, restarted.recallFinishedAt)
    }

    @Test fun postRestartPracticeReportsElapsedTimeAndUnavailableRecall() {
        fun finish(lesson: Lesson, now: Long, miss: Boolean = false): Lesson {
            var current = lesson
            if (miss) {
                val card = current.round.current!!
                current = current.edit(card.answer.repeat(2)).submit().submit(now)
            }
            while (current.round.current != null) {
                current = current.edit(current.round.current!!.answer).submit().submit(now)
            }
            return current
        }
        assertEquals(0L, Lesson(Round.start(cards)).elapsedSeconds(0L, 0L))
        assertEquals(300L, Lesson(Round.start(cards)).elapsedSeconds(0L, 300_000_000_001L))
        var almost = Lesson(Round.start(cards)).open(Page.PRACTICE, 0L)
        repeat(12) { almost = almost.edit(almost.round.current!!.answer).submit().submit(1_000_000_000L) }
        assertEquals(1L, almost.secondsLeft(300_999_999_999L))
        assertEquals(null, Lesson(Round.start(cards)).elapsedSeconds(0L, null))
        assertEquals(null, Lesson(Round.start(cards)).elapsedSeconds(null, 0L))
        var lesson = Lesson(Round.start(cards)).open(Page.PRACTICE, 0L)
        lesson = finish(lesson, 0L)
        assertEquals(0L, lesson.finishedAt)
        assertEquals(0L, lesson.elapsedSeconds(lesson.practiceStartedAt, lesson.finishedAt))
        assertEquals(false, lesson.recallUsed)
        assertEquals(null, lesson.practice)
        assertEquals(300L, lesson.secondsLeft(0L))
        assertEquals(null, lesson.recallStartedAt)
        assertEquals(null, lesson.recallFinishedAt)
        val due = 300_000_000_000L
        assertEquals(0L, lesson.secondsLeft(due))
        lesson = lesson.beginRecall(due)
        assertEquals(due, lesson.recallStartedAt)
        assertEquals(0L, lesson.finishedAt)
        lesson = finish(lesson, due + 4_000_000_000L)
        assertEquals(5, lesson.round.firstRight)
        assertEquals(4L, lesson.elapsedSeconds(lesson.recallStartedAt, lesson.recallFinishedAt))
        assertEquals(300L, lesson.elapsedSeconds(lesson.finishedAt, lesson.recallStartedAt))
        val priorPractice = lesson.practice
        val priorRecall = lesson.round
        val blocked = lesson.beginRecall(Long.MAX_VALUE)
        assertSame(lesson, blocked)
        assertEquals(5, blocked.round.firstRight)
        assertEquals(due + 4_000_000_000L, blocked.recallFinishedAt)
        val restarted = lesson.restart(cards, 400_000_000_000L)
        assertEquals(true, restarted.recallUsed)
        assertEquals(null, restarted.practice)
        assertEquals(400_000_000_000L, restarted.practiceStartedAt)
        assertEquals(null, restarted.finishedAt)
        assertEquals(null, restarted.recallStartedAt)
        assertEquals(null, restarted.recallFinishedAt)
        assertEquals(0, restarted.round.attempted)
        assertEquals(0, restarted.round.firstRight)
        assertEquals(12, restarted.round.total)
        assertEquals(null, restarted.secondsLeft(due))
        assertSame(priorPractice, lesson.practice)
        assertSame(priorRecall, lesson.round)
        var second = finish(restarted, 412_000_000_000L, miss = true)
        assertEquals(11, second.round.firstRight)
        assertEquals(1, second.round.repairs)
        assertEquals(12, second.round.attempted)
        assertEquals(412_000_000_000L, second.finishedAt)
        assertEquals(12L, second.elapsedSeconds(second.practiceStartedAt, second.finishedAt))
        assertEquals(null, second.recallStartedAt)
        assertEquals(null, second.recallFinishedAt)
        assertEquals(null, second.practice)
        assertEquals(true, second.recallUsed)
        assertEquals(null, second.secondsLeft(Long.MAX_VALUE))
        assertSame(second, second.beginRecall(Long.MAX_VALUE))
        assertEquals(11, second.round.firstRight)
        assertEquals(412_000_000_000L, second.finishedAt)
        val beforeRecall = finish(Lesson(Round.start(cards)).open(Page.PRACTICE, 1_000_000_000L), 6_000_000_000L)
        val fresh = beforeRecall.restart(cards, 10_000_000_000L)
        assertEquals(false, fresh.recallUsed)
        assertEquals(10_000_000_000L, fresh.practiceStartedAt)
        val again = finish(fresh, 16_000_000_000L)
        assertEquals(6L, again.elapsedSeconds(again.practiceStartedAt, again.finishedAt))
        assertEquals(300L, again.secondsLeft(16_000_000_000L))
        assertEquals(0L, again.secondsLeft(316_000_000_000L))
        val window = finish(Lesson(Round.start(cards)).open(Page.PRACTICE, 0L), 5_000_000_000L)
        assertEquals(5L, window.elapsedSeconds(window.practiceStartedAt, window.finishedAt))
        assertEquals(false, window.recallUsed)
    }

    @Test fun sessionSummaryDenominatorsStaySeparateFromGuidedTries() {
        var lesson = Lesson(Round.start(cards)).open(Page.PRACTICE)
        repeat(12) { lesson = lesson.edit(lesson.round.current!!.answer).submit().submit(0L) }
        assertEquals(12, lesson.round.firstRight)
        assertEquals(0, lesson.guidedTries)
        lesson = lesson.beginRecall(300_000_000_000L)
        repeat(5) { lesson = lesson.edit(lesson.round.current!!.answer).submit().submit() }
        assertEquals(5, lesson.round.total)
        assertEquals(3 + 2, Agreement.recall().groupingBy(Agreement::recallGroup).eachCount().values.sum())
        val reserved = lesson.round.groupScore("Reserved adjective forms")
        val familiar = lesson.round.groupScore("Familiar form, new noun")
        assertEquals(3, reserved.total)
        assertEquals(2, familiar.total)
        assertEquals(3, reserved.attempted)
        assertEquals(2, familiar.attempted)
        assertEquals(5, reserved.firstRight + familiar.firstRight)
        assertEquals(lesson.round.firstRight, reserved.firstRight + familiar.firstRight)
    }

    @Test fun recallGroupsReportMixedFirstTriesHelpAndRepairs() {
        var lesson = Lesson(Round.start(cards)).open(Page.PRACTICE)
        repeat(12) { lesson = lesson.edit(lesson.round.current!!.answer).submit().submit(0L) }
        lesson = lesson.beginRecall(300_000_000_000L)
        val reserved = Agreement.recall().filter { Agreement.recallGroup(it) == "Reserved adjective forms" }
        val familiar = Agreement.recall().filter { Agreement.recallGroup(it) == "Familiar form, new noun" }
        val seen = mutableSetOf<Prompt>()
        var reservedAssistedCorrect = false
        var reservedWrongRepaired = false
        var familiarUnassisted = false
        var familiarAssistedWrong = false
        while (lesson.round.current != null) {
            val item = lesson.round.current!!
            val group = Agreement.recallGroup(item)
            if (!lesson.round.reviewing) seen += item
            when {
                !lesson.round.reviewing && group == "Reserved adjective forms" && !reservedAssistedCorrect -> {
                    lesson = lesson.revealHint().edit(item.answer).submit().submit()
                    reservedAssistedCorrect = true
                }
                !lesson.round.reviewing && group == "Reserved adjective forms" && !reservedWrongRepaired -> {
                    lesson = lesson.edit(item.answer.repeat(2)).submit().submit()
                    reservedWrongRepaired = true
                }
                !lesson.round.reviewing && group == "Familiar form, new noun" && !familiarUnassisted -> {
                    lesson = lesson.edit(item.answer.replace("\u0301", "")).submit().submit()
                    familiarUnassisted = true
                }
                !lesson.round.reviewing && group == "Familiar form, new noun" && !familiarAssistedWrong -> {
                    lesson = lesson.open(Page.LEARN).open(Page.PRACTICE).edit(item.answer.repeat(2)).submit().submit()
                    familiarAssistedWrong = true
                }
                else -> lesson = lesson.edit(item.answer).submit().submit()
            }
        }
        assertEquals(5, seen.size)
        val reservedScore = lesson.round.groupScore("Reserved adjective forms")
        val familiarScore = lesson.round.groupScore("Familiar form, new noun")
        assertEquals(3, reservedScore.attempted)
        assertEquals(2, familiarScore.attempted)
        assertEquals(1, reservedScore.helped)
        assertEquals(1, reservedScore.helpedRight)
        assertEquals(1, reservedScore.repairs)
        assertEquals(1, familiarScore.helped)
        assertEquals(0, familiarScore.helpedRight)
        assertEquals(1, familiarScore.repairs)
        assertEquals(lesson.round.attempted, reservedScore.attempted + familiarScore.attempted)
        assertEquals(lesson.round.firstRight, reservedScore.firstRight + familiarScore.firstRight)
        assertEquals(lesson.round.helped, reservedScore.helped + familiarScore.helped)
        assertEquals(lesson.round.helpedRight, reservedScore.helpedRight + familiarScore.helpedRight)
        assertEquals(lesson.round.repairs, reservedScore.repairs + familiarScore.repairs)
        assertEquals(reservedScore.unassistedAttempted, reservedScore.attempted - reservedScore.helped)
        val empty = Round.start(Agreement.recall()).groupScore("Reserved adjective forms")
        assertEquals(0, empty.attempted)
        assertEquals(3, empty.total)
        val hinted = Lesson(Round.start(cards)).open(Page.PRACTICE)
        var recall = hinted
        repeat(12) { recall = recall.edit(recall.round.current!!.answer).submit().submit(0L) }
        recall = recall.beginRecall(300_000_000_000L).revealHint().revealHint()
        assertEquals(true, recall.withHelp)
        val locked = recall.edit(recall.round.current!!.answer).submit()
        assertSame(locked, locked.revealHint())
        val blank = recall.edit("").submit()
        assertSame(recall.round, blank.round)
        assertEquals(0, blank.round.attempted)
        val mixed = recall.edit("x" + recall.round.current!!.answer).submit()
        assertEquals(Check.LAYOUT, mixed.result)
        assertSame(recall.round, mixed.round)
        assertEquals(0, recall.round.attempted)
        assertTrue(reserved.size == 3 && familiar.size == 2)
    }

    @Test fun recallGroupsCoverWrongPartialStressRetriesAndRepairHelp() {
        fun startRecall(): Lesson {
            var lesson = Lesson(Round.start(cards)).open(Page.PRACTICE)
            repeat(12) { lesson = lesson.edit(lesson.round.current!!.answer).submit().submit(0L) }
            return lesson.beginRecall(300_000_000_000L)
        }
        fun answerAll(lesson: Lesson, input: (Prompt) -> String): Lesson {
            var current = lesson
            while (current.round.current != null && !current.round.reviewing) {
                val item = current.round.current!!
                current = current.edit(input(item)).submit().submit()
            }
            return current
        }
        val allWrong = answerAll(startRecall()) { it.answer.repeat(2) }
        val reservedWrong = allWrong.round.groupScore("Reserved adjective forms")
        val familiarWrong = allWrong.round.groupScore("Familiar form, new noun")
        assertEquals(3, reservedWrong.attempted)
        assertEquals(0, reservedWrong.firstRight)
        assertEquals(2, familiarWrong.attempted)
        assertEquals(0, familiarWrong.firstRight)
        var partial = startRecall()
        val first = partial.round.current!!
        partial = partial.edit(first.answer).submit().submit()
        val partialReserved = partial.round.groupScore("Reserved adjective forms")
        val partialFamiliar = partial.round.groupScore("Familiar form, new noun")
        assertEquals(1, partialReserved.attempted + partialFamiliar.attempted)
        assertEquals(3, partialReserved.total)
        assertEquals(2, partialFamiliar.total)
        var stress = startRecall()
        val stressed = stress.round.current!!
        val letters = stressed.answer.replace("\u0301", "")
        val wrongStress = "\u0301" + letters
        assertEquals(Check.STRESS, stressed.check(wrongStress))
        stress = stress.edit(wrongStress).submit().submit()
        val stressGroup = stress.round.groupScore(Agreement.recallGroup(stressed))
        assertEquals(1, stressGroup.attempted)
        assertEquals(0, stressGroup.firstRight)
        var retries = startRecall()
        val miss = retries.round.current!!
        retries = retries.edit(miss.answer.repeat(2)).submit().submit()
        while (retries.round.current != null && !retries.round.reviewing) {
            retries = retries.edit(retries.round.current!!.answer).submit().submit()
        }
        val beforeRetry = retries.round.groupScore(Agreement.recallGroup(miss))
        retries = retries.edit(miss.answer.repeat(2)).submit().submit()
        retries = retries.edit(miss.answer.repeat(2)).submit().submit()
        val afterRetry = retries.round.groupScore(Agreement.recallGroup(miss))
        assertEquals(beforeRetry.repairs, afterRetry.repairs)
        assertEquals(beforeRetry.firstRight, afterRetry.firstRight)
        retries = retries.edit(miss.answer).submit().submit()
        assertEquals(beforeRetry.repairs + 1, retries.round.groupScore(Agreement.recallGroup(miss)).repairs)
        var repairHelp = startRecall()
        val helpedMiss = repairHelp.round.current!!
        repairHelp = repairHelp.edit(helpedMiss.answer.repeat(2)).submit().submit()
        while (repairHelp.round.current != null && !repairHelp.round.reviewing) {
            repairHelp = repairHelp.edit(repairHelp.round.current!!.answer).submit().submit()
        }
        val beforeHelp = repairHelp.round.groupScore(Agreement.recallGroup(helpedMiss))
        repairHelp = repairHelp.revealHint().edit(helpedMiss.answer).submit().submit()
        val afterHelp = repairHelp.round.groupScore(Agreement.recallGroup(helpedMiss))
        assertEquals(beforeHelp.helped, afterHelp.helped)
        assertEquals(beforeHelp.firstRight, afterHelp.firstRight)
        assertEquals(beforeHelp.repairs + 1, afterHelp.repairs)
    }

    @Test fun packagedPhrasesKeepCyrillicAndStressMarks() {
        assertTrue(cards.all { card ->
            card.phrase.any { it in '\u0400'..'\u04FF' } && "\u0301" in card.answer && "\u0301" in card.phrase
        })
        assertTrue(Agreement.recall().all { "\u0301" in it.answer && it.phrase.any { ch -> ch in '\u0400'..'\u04FF' } })
    }

    @Test fun milestoneFlowKeepsHintRepairRecallAndDisclosureTogether() {
        var lesson = Lesson(Round.start(cards, Random(4))).open(Page.COMPARE).open(Page.PRACTICE, 0L)
        lesson = lesson.revealHint()
        assertTrue(lesson.hintShown && lesson.withHelp)
        val first = lesson.round.current!!
        lesson = lesson.edit(first.answer).submit().submit(1_000_000_000L)
        val miss = lesson.round.current!!
        lesson = lesson.edit(miss.answer.repeat(2)).submit().submit()
        repeat(10) { lesson = lesson.edit(lesson.round.current!!.answer).submit().submit() }
        assertTrue(lesson.round.reviewing)
        assertEquals(1, lesson.round.pendingRepair)
        lesson = lesson.edit(miss.answer).submit().submit(2_000_000_000L)
        assertEquals(0, lesson.round.remaining)
        lesson = lesson.open(Page.LEARN).open(Page.PRACTICE)
        assertTrue(lesson.openedAfterPractice)
        lesson = lesson.beginRecall(302_000_000_000L)
        assertEquals(5, lesson.round.total)
        repeat(5) { lesson = lesson.edit(lesson.round.current!!.answer).submit().submit(303_000_000_000L) }
        assertEquals(5, lesson.round.firstRight)
        assertEquals(0, lesson.round.remaining)
        assertTrue(lesson.openedAfterPractice)
        assertEquals(5, Agreement.recall().size)
    }
}
