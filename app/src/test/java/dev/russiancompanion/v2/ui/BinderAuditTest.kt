package dev.russiancompanion.v2.ui

import java.io.File
import java.time.LocalDate
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Binder self-audit (12/15/2026): the app against Study Guide rev 17 and the FAST binder pages (rev 16.3). */
class BinderAuditTest {
    private val root = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }
    private val assets = File(root, "app/src/main/assets")
    private val words by lazy { parseVocab(File(assets, "vocab/words.tsv").readText()) }

    @Test fun wordPaceFollowsTheBinderBlockFourDeadlineAndReadsAhead() {
        assertEquals(LocalDate.of(2027, 8, 7), WORD_PACE_DAY)
        assertEquals(BINDER_BLOCK4_DAY, WORD_PACE_DAY)
        val small = (1..3).flatMap { u -> (1..10).map { VocabWord("u$u-$it", u, "r$u$it", "e$u$it", "") } }
        assertEquals(3, lookaheadUnit(small, 1, emptyMap()))
        val many = (1..3).flatMap { u -> (1..30).map { VocabWord("u$u-$it", u, "r$u$it", "e$u$it", "") } }
        assertEquals(1, lookaheadUnit(many, 1, emptyMap()))
        val met = many.filter { it.unit == 1 }.take(20).associate { it.id to WordState(1, 0) }
        assertEquals(2, lookaheadUnit(many, 1, met))
        val late = (18..30).flatMap { u -> (1..3).map { VocabWord("w$u-$it", u, "w", "x", "") } }
        assertEquals(20, lookaheadUnit(late, 18, emptyMap()))
        assertEquals(22, lookaheadUnit(late, 22, emptyMap()))
        val pool = trainerPool(many, WordScope.UP_TO_CURRENT, 1, 1, emptyList(), met)
        assertTrue(pool.any { it.unit == 2 })
        assertTrue(trainerPool(many, WordScope.UNIT, 1, 1, emptyList(), met).all { it.unit == 1 })
    }

    @Test fun fastTracksAndClipsCarryTheirBinderLesson() {
        assertEquals(1, FastLessons.binderLesson(1, "06"))
        assertEquals(2, FastLessons.binderLesson(1, "07"))
        assertEquals(2, FastLessons.binderLesson(1, "S01"))
        assertEquals(6, FastLessons.binderLesson(4, "03"))
        assertEquals(12, FastLessons.binderLesson(6, "03"))
        assertEquals(10, FastLessons.binderLesson(7, "08"))
        assertEquals(14, FastLessons.binderLesson(8, "05"))
        assertEquals(18, FastLessons.binderLesson(10, "04"))
        assertNull(FastLessons.binderLesson(2, "S01"))
        val clips = parseListeningClips(File(assets, LISTENING_PATH).readText())
        val byId = clips.associateBy { it.id }
        assertEquals(14, byId.getValue("f08-d").lesson)
        assertEquals(18, byId.getValue("f10-b").lesson)
        assertEquals(16, byId.getValue("f10-a").lesson)
        assertTrue(clips.all { it.lesson in 1..FAST_PREP })
        assertTrue(clips.all { if (it.lesson == FAST_PREP) it.fast == 9 else FastLessons.forUnit(it.lesson).contains(it.fast) })
        assertEquals(11, byId.getValue("f07-h").lesson)
        assertEquals(14, byId.getValue("f08-c").lesson)
        assertEquals(FAST_PREP, byId.getValue("f09-f").lesson)
        assertEquals("Units 11 and 12", FastLessons.binderLabel(7, "12"))
        assertEquals("Unit 20 and test prep", FastLessons.binderLabel(9, "05"))
        assertEquals("Test prep", FastLessons.binderLabel(9, "07"))
        assertEquals(2, listeningClipsInScope(clips, null, 13).count { it.fast == 8 })
        assertTrue(listeningClipsInScope(clips, 8, 13).none { it.id == "f08-d" })
        assertTrue(listeningClipsInScope(clips, null, 2).isEmpty())
        assertFalse(clipForUnit(byId.getValue("f08-d"), 13))
        assertTrue(clipForUnit(byId.getValue("f08-d"), 14))
        assertTrue(clipForUnit(byId.getValue("f08-d"), null))
    }

    @Test fun splitFastLessonsMarkWhereEachBinderLessonStarts() {
        val starts = mapOf(1 to listOf(2), 4 to listOf(6), 6 to listOf(12), 7 to listOf(10, 11, 12), 8 to listOf(14, 17), 10 to listOf(18, 19))
        for ((fast, units) in starts) {
            val pages = paginateLessonNotes(parseLessonNotes(File(assets, fastLessonPath(fast)).readText())).map { it.title }
            for (unit in units) assertTrue("FAST $fast, Unit $unit", "Unit $unit starts here" in pages)
            assertTrue(units.all { fast in FastLessons.forUnit(it) })
        }
        val fast4 = File(assets, fastLessonPath(4)).readText()
        assertTrue(fast4.contains("Recognition only until Unit 9"))
        val fast1 = File(assets, fastLessonPath(1)).readText()
        for (title in listOf("Hard and soft consonants", "Rule 1: the vowels о and а", "Rule 2: the vowels е and я")) {
            assertTrue(title, fast1.contains("## $title"))
        }
    }

    @Test fun alphabetCheckUsesTheBinderCodeAndGate() {
        val code = parseAlphabetCode(File(assets, ALPHABET_CODE_PATH).readText())
        assertEquals(33, code.size)
        assertEquals("zhyena", alphabetCodeOf("жена́", code))
        assertEquals("dom", alphabetCodeOf("Дом", code))
        assertEquals("shchi", alphabetCodeOf("щи", code))
        assertEquals("pod\"yezd", alphabetCodeOf("подъезд", code))
        assertNull(alphabetCodeOf("кафе!", code))
        assertTrue(alphabetAnswerRight(" Zhyena ", "zhyena"))
        assertTrue(alphabetAnswerRight("’", "'"))
        val form = buildAlphabetCheck(code, words, Random(1))
        assertEquals(33, form.count { it.isLetter })
        assertEquals(ALPHABET_CHECK_WORDS, form.count { !it.isLetter })
        assertTrue(alphabetGatePassed(33, 33, 18))
        assertFalse(alphabetGatePassed(32, 33, 20))
        assertFalse(alphabetGatePassed(33, 33, 17))
        val forms = parseAlphabetForms(File(assets, ALPHABET_FORMS_PATH).readText())
        assertEquals(setOf("A", "B", "C"), forms.keys)
        for ((name, rows) in forms) {
            val items = buildAlphabetForm(code, rows)
            assertEquals(name, 33, items.count { it.isLetter })
            assertEquals(name, 33, items.filter { it.isLetter }.map { it.code }.toSet().size)
            assertEquals(name, 20, items.count { !it.isLetter })
        }
        val formB = buildAlphabetForm(code, forms.getValue("B")).filterNot { it.isLetter }
        assertEquals("okno", formB.first().code)
        assertEquals("s\"yel", formB.single { it.shown == "съел" }.code)
        assertEquals("yolka", formB.single { it.shown == "ЁЛКА" }.code)
        val unit1 = File(assets, "lessons/unit-01.md").readText()
        assertTrue(unit1.contains("## The binder's decoding code"))
    }

    @Test fun weeklyRateCountsBinderWorkOnlyAndReaderFollowsTheSheets() {
        val week = mapOf(StudyKind.BOOK to 600, StudyKind.READER to 90, StudyKind.TUTOR to 120, StudyKind.ANKI to 60, StudyKind.APP to 30)
        assertEquals(690, binderWeekMinutes(week))
        assertTrue(binderRateLine(690).contains("only if those sittings are finished"))
        assertFalse(binderRateLine(690).contains("on pace"))
        assertTrue(binderRateLine(600).contains("under the 11.3"))
        assertTrue(binderRateLine(677).contains("11.2 hours"))
        assertEquals("Chapter 1", binderReaderChapters(3))
        assertEquals("Chapters 28–29", binderReaderChapters(20))
        assertEquals("Chapters 1–3, audio only", binderReaderChapters(21))
        assertNull(binderReaderChapters(1))
    }

    @Test fun mistakesGetBinderErrorCodes() {
        assertEquals('C', binderErrorCode("Recognize instrumental singular nouns"))
        assertEquals('A', binderErrorCode("Two aspect pairs"))
        assertEquals('G', binderErrorCode("Adjective endings that agree with the noun"))
        assertEquals('V', binderErrorCode("Past-tense endings"))
        assertEquals('S', binderErrorCode("Identify staged printed letters"))
        assertEquals('W', binderErrorCode("Numbers 11 through 20"))
        val entries = listOf(MistakeLogEntry("a", 4, "Recognize present-tense forms", 2, false, 1),
            MistakeLogEntry("b", 4, "Type present forms", 1, false, 2), MistakeLogEntry("c", 4, "Recognize personal pronouns", 1, true, 3))
        assertEquals('V', topBinderCode(entries, 4))
        assertNull(topBinderCode(entries, 5))
        val codes = File(assets, ERROR_CODES_PATH).readLines().filter { it.isNotBlank() && !it.startsWith("#") }
            .associate { it.substringBefore('\t') to it.substringAfter('\t') }
        assertEquals(159, codes.size)
        assertTrue(codes.values.all { it.length == 1 && it[0] in "CAGVSWOPL" })
        assertEquals('S', binderErrorCode(MistakeLogEntry("obj-u1-letter-identity", 1, "Identify staged printed letters", 1, false, 1), codes))
        val weighted = listOf(MistakeLogEntry("x", 6, "Accusative of nouns", 9, false, 1),
            MistakeLogEntry("y", 6, "Word one", 1, false, 2), MistakeLogEntry("z", 6, "Word two", 1, false, 3))
        assertEquals('C', topBinderCode(weighted, 6, mapOf("x" to "C", "y" to "W", "z" to "W")))
    }

    @Test fun theHeldTelephoneLessonIsNotPractisedBeforeTheMock() {
        val turns = File(assets, "speaking/turns.tsv").readText()
        for (phrase in listOf("Кто говори́т", "переда́ть", "но́мер телефо́на", "Алло́")) assertFalse(phrase, turns.contains(phrase))
    }

    @Test fun earlierSpeakingTakesAreRecognised() {
        assertEquals("phone", earlierTakeId("phone0.m4a"))
        assertEquals("daily", earlierTakeId("daily2.m4a"))
        assertNull(earlierTakeId("pending.m4a"))
        assertNull(earlierTakeId("phone3.m4a"))
        assertNull(earlierTakeId("phone0.ogg"))
    }

    @Test fun noPhoneCallExchangesBeforeTheMock() {
        assertTrue(words.none { it.russian.trim().trimEnd('\u0301').startsWith("\u0430\u043b\u043b\u043e") })
        for (unit in listOf(24, 26, 27, 30)) {
            val text = File(assets, "lessons/unit-%02d.md".format(unit)).readText()
            assertFalse(unit.toString(), text.contains("Someone called") || text.contains("Did anyone call"))
        }
    }

    @Test fun alphabetAttemptsKeepTheirFormAndOlderRecordsStillRead() {
        assertEquals(AlphabetAttempt(0L, 20000L, 33, 18, 12L, ""), parseAlphabetAttempt("20000,33,18,12"))
        assertEquals(AlphabetAttempt(7L, 20001L, 32, 20, 9L, "B"), parseAlphabetAttempt("7,20001,32,20,9,B"))
        assertNull(parseAlphabetAttempt("7,20001,32,20,9,Z"))
    }

    @Test fun recognitionOnlySectionsAreFoundOnTheirPages() {
        val pages = paginateLessonNotes(parseLessonNotes(File(assets, fastLessonPath(6)).readText()))
        val units = recognitionUnits(pages)
        assertTrue(units.contains(11))
        val drill = pages.indexOfFirst { it.title.startsWith("Drill: where have they been?") }
        assertEquals(11, units[drill])
        assertNull(units[0])
        val fast8 = paginateLessonNotes(parseLessonNotes(File(assets, fastLessonPath(8)).readText()))
        assertTrue(recognitionUnits(fast8).contains(16))
    }

    @Test fun lessonOneOffersNoConversationsBecauseFastOneIsTheAlphabet() {
        val clips = parseListeningClips(File(assets, LISTENING_PATH).readText())
        assertTrue(clips.none { it.fast == 1 || it.lesson in 1..ALPHABET_LAST_UNIT })
        val ui = File(root, "app/src/main/java/dev/russiancompanion/v2/ui")
        val notes = File(ui, "V2LessonNotes.kt").readText()
        assertTrue("if (unitNumber > ALPHABET_LAST_UNIT) onListening" in notes)
        assertTrue("finishAction = if (fastNumber == 1 || onListening == null) null" in notes)
        assertTrue("if (learner.currentUnitNumber > ALPHABET_LAST_UNIT) V2SecondaryButton(\"Listen: FAST conversations\"" in File(ui, "V2Screens.kt").readText())
    }
}
