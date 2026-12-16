package dev.russiancompanion.v2.ui

import java.io.File
import java.time.LocalDate
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Codex curriculum audit, the items finished on 12/16/2026 (H2 back-plan and recognize-first cards, and later rounds). */
class AuditCompletionTest {
    private val root = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }
    private val assets = File(root, "app/src/main/assets")
    private val words by lazy { parseVocab(File(assets, VOCAB_PATH).readText()) }
    private val rules by lazy { parseRecognizeFirst(File(assets, RECOGNIZE_PATH).readText()) }

    @Test fun unitGateDatesRunFromWeekOneToBlockFour() {
        assertEquals(BINDER_WEEK1_DAY.toEpochDay(), binderUnitDay(0))
        assertEquals(BINDER_BLOCK4_DAY.toEpochDay(), binderUnitDay(20))
        assertEquals(20, BINDER_UNIT_PLAN_MINUTES.size)
        (1..20).forEach { assertTrue(binderUnitDay(it) > binderUnitDay(it - 1)) }
    }

    @Test fun gateLinesBackPlanTheNextTwoGatesAndStopAtUnitTwenty() {
        val day = LocalDate.of(2026, 12, 16).toEpochDay()
        val lines = gatePlanLines(words, emptyMap(), 3, day)
        assertEquals(2, lines.size)
        assertTrue(lines[0].startsWith("Unit 3 gate (")); assertTrue(lines[1].startsWith("Unit 4 gate ("))
        assertTrue(lines.all { "a day after review" in it || "has passed" in it })
        assertEquals(1, gatePlanLines(words, emptyMap(), 20, day).size)
        assertTrue(gatePlanLines(words, emptyMap(), 22, day).isEmpty())
        val all = words.associate { it.id to WordState(1, day) }
        assertTrue(gatePlanLines(words, all, 5, day).all { "every word" in it })
    }

    @Test fun recognizeFirstCardsAreNotWrittenBeforeTheirUnit() {
        assertEquals(15, rules.size)
        val byId = words.associateBy { it.id }
        rules.forEach { (id, rule) ->
            val word = byId.getValue(id)
            assertTrue(id, word.unit <= rule.writeFrom)
            assertTrue(id, rule.note.isNotBlank())
        }
        val moy = byId.getValue("p-ex-u3-phrase-moy-stol")
        assertFalse(writtenNow(moy, 5, rules)); assertTrue(writtenNow(moy, 6, rules))
        assertTrue(recognizeNote(moy, 3, rules)!!.contains("write it from Unit 6"))
        val preview = words.first { it.unit == 9 && it.id !in rules }
        assertFalse(writtenNow(preview, 8, rules))
        assertTrue(recognizeNote(preview, 8, rules)!!.startsWith("Preview from Unit 9"))
        assertNull(recognizeNote(preview, 9, rules))
    }

    @Test fun aSessionAsksPreviewWordsForMeaningNotSpelling() {
        val today = 100L
        val pool = words.filter { it.unit in 8..9 }
        val states = pool.associate { it.id to WordState(3, today) }
        val session = buildWordSession(pool, states, today, Random(1), canWrite = { writtenNow(it, 8, rules) })
        assertTrue(session.filter { it.word.unit == 9 }.none { it.kind == WordCardKind.SPELL })
        assertTrue(session.any { it.word.unit == 8 && it.kind == WordCardKind.SPELL })
    }

    @Test fun sharedTracksSplitAtTheNarratorsCuesAndEachUnitGetsItsOwnPart() {
        val tracks = parseFastTracks(File(assets, FAST_TRACKS_PATH).readText())
        val slices = parseFastSlices(File(assets, FAST_SLICES_PATH).readText())
        val t12 = slices.filter { it.fast == 7 && it.track == "12" }
        assertEquals(listOf(11 to 0, 12 to 54_000), t12.map { it.unit to it.startMs })
        assertEquals(54_000, t12.first().endMs)
        assertEquals(listOf("12"), slicesForUnit(7, 12, tracks, slices).map { it.track })
        assertEquals(listOf("10", "11", "12"), slicesForUnit(7, 11, tracks, slices).map { it.track })
        assertEquals(listOf("05", "06", "07"), slicesForUnit(9, FAST_PREP, tracks, slices).map { it.track })
        assertEquals(listOf("01", "02", "03", "04"), slicesForUnit(9, 20, tracks, slices).map { it.track })
        assertTrue(slicesForUnit(8, 17, tracks, slices).first().let { it.track == "05" && it.startMs == 143_000 })
        // Every track the binder shares between two lessons has a listed part for each lesson that has audio in it.
        listOf(Triple(7, "06", 9), Triple(7, "06", 10), Triple(7, "10", 10), Triple(7, "10", 11), Triple(8, "05", 14),
            Triple(8, "05", 17), Triple(10, "03", 16), Triple(10, "03", 18)).forEach { (fast, track, unit) ->
            assertTrue("$fast $track $unit", slices.any { it.fast == fast && it.track == track && it.unit == unit })
        }
        val part = t12.last()
        assertEquals(54_000, sliceResumeMs(part, 10_000, 268_000))
        assertEquals(120_000, sliceResumeMs(part, 120_000, 268_000))
        assertEquals(54_000, sliceResumeMs(part, 267_000, 268_000))
    }

    @Test fun aFastLessonOpensAtTheCallingUnitsMarker() {
        val fast7 = paginateLessonNotes(parseLessonNotes(File(assets, fastLessonPath(7)).readText()))
        assertEquals(0, fastStartPage(fast7, 9))
        assertEquals("Unit 12 starts here", fast7[fastStartPage(fast7, 12)].title)
        val fast9 = paginateLessonNotes(parseLessonNotes(File(assets, fastLessonPath(9)).readText()))
        assertEquals("Test prep starts here", fast9[fastStartPage(fast9, FAST_PREP)].title)
    }

    @Test fun speakingLabelsSetPhrasesOffersASimplerAnswerAndSuggestsATurn() {
        val situations = parseSpeaking(File(assets, SPEAKING_PATH).readText())
        val labelled = situations.filter { it.setPhrases.isNotEmpty() }
        assertEquals(19, labelled.size)
        assertTrue(labelled.all { it.simpler.isNotBlank() })
        assertTrue(situations.filter { it.setPhrases.isEmpty() }.all { it.simpler.isBlank() })
        assertTrue(situations.first { it.id == "work" }.setPhrases.any { it.first.contains("свою") })
        assertEquals(120, WEEKLY_RETELL.seconds)
        assertTrue(WEEKLY_RETELL.turns.single().model.isBlank())
        assertEquals("greet", suggestedSituation(situations, 3) { false }!!.id)
        assertNull(suggestedSituation(situations, 0) { false })
        val intro = situations.first { it.id == "intro" }
        (0L..40L).forEach { assertTrue(surpriseFollowUp(intro, it) in intro.followUps.indices) }
    }

    @Test fun earlyListeningGapsGiveTheEndingAndHearingIsToldApartFromSpelling() {
        val clips = parseListeningClips(File(assets, LISTENING_PATH).readText())
        assertEquals(21, clips.count { it.endingGiven })
        assertTrue(clips.filter { it.fast == 9 }.none { it.endingGiven })
        val clip = clips.first { it.id == "f06-d" }
        assertTrue(plainWord(clip.gap).endsWith(gapEnding(clip)))
        assertFalse(gapHeardRight(clip.gap, clip))
        assertTrue(gapHeardRight("хлеп", clip.copy(gap = "хлеб")))
    }

    @Test fun storyLinesUsingLaterFormsAreMarkedAndReadingModelsAvoidThem() {
        val lessons = File(assets, "lessons")
        listOf(2, 3, 4, 5, 7, 8, 9, 15).forEach { u ->
            assertTrue("unit $u", File(lessons, "unit-%02d.md".format(u)).readText().contains("is a set phrase"))
        }
        val reading = File(assets, "reading/tasks.tsv").readText()
        assertFalse(reading.contains("Кафе́ на у́лице Свобо́ды"))
        assertFalse(reading.contains("Моя́ жена́ не рабо́тает"))
    }

    // Codex audit M10: whole-list checks against expectations written out independently of the app's own tables.

    @Test fun everyCheckedObjectiveHasABinderErrorCode() {
        val pack = dev.russiancompanion.v2.curriculum.V2PackLoader.parse(File(assets, "content/v2-curriculum.json").readText())
        val codes = File(assets, ERROR_CODES_PATH).readLines().filter { it.isNotBlank() && !it.startsWith("#") }
            .associate { it.substringBefore('\t') to it.substringAfter('\t').trim() }
        val checked = pack.units.flatMap { it.objectives }.filter { it.checkItemIds.isNotEmpty() }.map { it.id }
        assertEquals(159, checked.size)
        assertEquals(emptyList<String>(), checked.filter { codes[it]?.firstOrNull()?.let { c -> c in "CAGVSWOPL" } != true })
    }

    @Test fun speakingSituationsAndStretchPositionsAreExactlyTheListed() {
        val situations = parseSpeaking(File(assets, SPEAKING_PATH).readText())
        assertEquals(listOf("intro", "family", "work", "home", "gift", "market", "cafe", "hotel", "plans", "meet", "repair", "route",
            "greet", "whatis", "where", "languages", "daily", "age", "weather", "time", "study", "day", "hobby", "ticket", "describe",
            "weekend", "doctor", "visit", "bank", "taxi"), situations.map { it.id })
        val stretch = situations.associate { s -> s.id to s.followUps.indices.filter { s.followUps[it].stretch } }.filterValues { it.isNotEmpty() }
        assertEquals(mapOf("intro" to listOf(1, 2), "family" to listOf(0, 1), "work" to listOf(0, 2), "home" to listOf(1, 2),
            "repair" to listOf(0, 1), "languages" to listOf(0, 1, 2), "age" to listOf(0, 1), "hobby" to listOf(1)), stretch)
        // Unit 4: the offer to repeat uses an infinitive (Lesson 4 has none yet), so it is a set phrase.
        val repair = situations.single { it.id == "repair" }
        assertTrue(repair.followUps.single { it.english == "Shall I say it again?" }.stretch)
    }

    @Test fun eachUnitRoutesToTheBinderFastAlbumsAndNoLaterListening() {
        // Study Guide rev 17: FAST 1 -> L1-2, 2 -> 3, 3 -> 4, 4 -> 5-6, 5 -> 7, 6 -> 8 and 12, 7 -> 9-12, 8 -> 13, 14, 17,
        // 9 -> 20, 10 -> 16, 18, 19. FAST 11 is never routed.
        val expected = mapOf(1 to listOf(1), 2 to listOf(1), 3 to listOf(2), 4 to listOf(3), 5 to listOf(4), 6 to listOf(4),
            7 to listOf(5), 8 to listOf(6), 9 to listOf(7), 10 to listOf(7), 11 to listOf(7), 12 to listOf(6, 7), 13 to listOf(8),
            14 to listOf(8), 15 to emptyList(), 16 to listOf(10), 17 to listOf(8), 18 to listOf(10), 19 to listOf(10), 20 to listOf(9))
        val clips = parseListeningClips(File(assets, LISTENING_PATH).readText())
        val tracks = parseFastTracks(File(assets, FAST_TRACKS_PATH).readText())
        val slices = parseFastSlices(File(assets, FAST_SLICES_PATH).readText())
        assertTrue(tracks.none { it.fast > 10 })
        (1..20).forEach { unit ->
            assertEquals("Unit $unit albums", expected.getValue(unit), FastLessons.forUnit(unit))
            val scoped = listeningClipsInScope(clips, null, unit)
            assertTrue("Unit $unit listening", scoped.all { it.lesson in 1..unit })
            if (unit <= ALPHABET_LAST_UNIT) assertTrue(scoped.isEmpty())
            expected.getValue(unit).forEach { fast ->
                assertTrue("Unit $unit has a part of FAST $fast", slicesForUnit(fast, unit, tracks, slices).isNotEmpty())
            }
        }
        // FAST 7 track 12: Unit 11 hears 0:00 to 0:54, Unit 12 from 0:54 ("Page 62").
        assertEquals(listOf(0 to 54_000), slicesForUnit(7, 11, tracks, slices).filter { it.track == "12" }.map { it.startMs to it.endMs })
        assertEquals(listOf(54_000 to 0), slicesForUnit(7, 12, tracks, slices).filter { it.track == "12" }.map { it.startMs to it.endMs })
    }

    @Test fun unseenClipsComeFirstInTheRehearsalAndRepeatsAreLabelled() {
        val pack = dev.russiancompanion.v2.curriculum.V2PackLoader.parse(File(assets, "content/v2-curriculum.json").readText())
        val clips = parseListeningClips(File(assets, LISTENING_PATH).readText())
        val tasks = parseReadingTasks(File(assets, READING_PATH).readText())
        val situations = parseSpeaking(File(assets, SPEAKING_PATH).readText())
        val held = clips.filter { it.held }.map { it.id }.toSet()
        val paper = buildExamPaper(pack, words, clips, tasks, situations, Random(3), heardBefore = held)
        val listening = paper.questions.filter { it.audioPath != null && it.section == ExamSection.LISTENING }.take(EXAM_CLIPS)
        val byPath = clips.associateBy { it.path }
        assertTrue(listening.none { byPath.getValue(it.audioPath!!).id in held })
        assertTrue(listening.none { it.repeat })
        val all = clips.filter { it.fast in FastLessons.titles }.map { it.id }.toSet()
        val again = buildExamPaper(pack, words, clips, tasks, situations, Random(3), heardBefore = all)
        assertTrue(again.questions.filter { it.section == ExamSection.LISTENING && it.audioPath != null }.take(EXAM_CLIPS).all { it.repeat })
    }
}
