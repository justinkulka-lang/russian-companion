package dev.russiancompanion.v2.ui

import dev.russiancompanion.v2.curriculum.V2PackLoader
import java.io.File
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Year-one plan, Phase B: reading and writing, weak spots on Today, the timed exam, follow-along text and the week view. */
class YearOnePlanTest {
    private val root = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }
    private val assets = File(root, "app/src/main/assets")
    private fun cyrillic(s: String) = s.any { Character.UnicodeBlock.of(it) == Character.UnicodeBlock.CYRILLIC }

    @Test fun thereIsOneReadingTaskForEachOfUnitsOneToTwenty() {
        val tasks = parseReadingTasks(File(assets, READING_PATH).readText())
        assertEquals((1..20).toList(), tasks.map { it.unit }.sorted())
        assertEquals(tasks.size, tasks.map { it.id }.toSet().size)
        tasks.forEach { t ->
            assertEquals(t.id, t.text.size, t.english.size)
            assertTrue(t.id, t.text.all(::cyrillic))
            assertEquals(t.id, 3, t.questions.size)
            t.questions.forEach { q ->
                assertEquals(t.id, 2, q.wrong.size)
                assertFalse(t.id, q.answer in q.wrong)
                assertEquals(t.id, 3, (q.wrong + q.answer).toSet().size)
            }
            assertTrue(t.id, t.writingTask.isNotBlank() && cyrillic(t.model))
            assertTrue(t.id, t.selfCheck.size >= 2)
        }
    }

    @Test fun readingResultsRoundTripAndRejectGarbage() {
        val r = ReadingResult(20_000, 2, 3, true)
        assertEquals(r, decodeReadingResult(encodeReadingResult(r)))
        assertNull(decodeReadingResult("x:1:2:1"))
        assertNull(decodeReadingResult("1:2"))
        assertNull(decodeReadingResult(null))
    }

    private val noSkills = SkillInputs(7, null, null, listeningMissed = 0, listeningNew = 0, readingMissedUnits = emptyList(),
        readingNewUnits = emptyList(), speakingNew = 0, speakingDone = 0)

    @Test fun missedWorkComesBeforeNewWorkAndTheFocusSkillLeads() {
        assertTrue(skillSteps(noSkills).isEmpty())
        val some = noSkills.copy(listeningNew = 5, readingNewUnits = listOf(3, 4), speakingNew = 2)
        assertEquals(listOf(StudyStepKind.LISTENING, StudyStepKind.READING), skillSteps(some).map { it.kind })
        assertEquals(3, skillSteps(some)[1].unit)
        val missedReading = some.copy(readingMissedUnits = listOf(5))
        assertEquals(StudyStepKind.READING, skillSteps(missedReading).first().kind)
        assertEquals(5, skillSteps(missedReading).first().unit)
        val focused = some.copy(focus = TestSkill.SPEAKING, focusUntil = 20_014)
        val steps = skillSteps(focused)
        assertEquals(StudyStepKind.SPEAKING, steps.first().kind)
        assertTrue(steps.first().detail.contains("Your focus runs through"))
        assertEquals(3, steps.size)
        assertEquals(StudyStepKind.READING, skillSteps(some.copy(focus = TestSkill.WRITING, focusUntil = 1)).first().kind)
    }

    @Test fun theFocusStepSitsRightAfterDueReviewAndTheRestAfterUnitWork() {
        val base = StudyInputs(7, lessonRead = true, hasLesson = true, dueReviews = 4, wordsDue = 3, wordsNew = 0,
            unitWorkTitle = "Session 2", unitWorkReason = "Next step", openMistakeTopics = 0)
        val skills = skillSteps(noSkills.copy(listeningMissed = 1, speakingNew = 2, focus = TestSkill.SPEAKING, focusUntil = 1))
        val plan = studyPlan(base.copy(skills = skills, skillFocus = true)).map { it.kind }
        assertEquals(listOf(StudyStepKind.REVIEW, StudyStepKind.SPEAKING, StudyStepKind.WORDS, StudyStepKind.UNIT_WORK,
            StudyStepKind.LISTENING, StudyStepKind.LESSON), plan)
        val unfocused = studyPlan(base.copy(skills = skillSteps(noSkills.copy(listeningNew = 1)))).map { it.kind }
        assertEquals(listOf(StudyStepKind.REVIEW, StudyStepKind.WORDS, StudyStepKind.UNIT_WORK, StudyStepKind.LISTENING,
            StudyStepKind.LESSON), unfocused)
    }

    @Test fun onlyTheActualFocusStaysAboveTheSession() {
        val base = StudyInputs(7, lessonRead = true, hasLesson = true, dueReviews = 4, wordsDue = 3, wordsNew = 0,
            unitWorkTitle = "Session 2", unitWorkReason = "Next step", openMistakeTopics = 0)
        val pool = noSkills.copy(listeningMissed = 1, readingNewUnits = listOf(3), speakingNew = 1)
        fun split(focus: TestSkill?): Pair<List<StudyStepKind>, List<StudyStepKind>> {
            val inputs = base.copy(skills = skillSteps(pool.copy(focus = focus)), skillFocus = focus != null)
            val plan = studyPlan(inputs)
            val later = inputs.laterSkillSteps(plan)
            return plan.filterNot { it in later }.map { it.kind } to later.map { it.kind }
        }
        val usual = listOf(StudyStepKind.REVIEW, StudyStepKind.WORDS, StudyStepKind.UNIT_WORK, StudyStepKind.LESSON)
        val extras = listOf(StudyStepKind.LISTENING, StudyStepKind.READING)
        assertEquals(usual to extras, split(null))
        assertEquals(usual to extras, split(TestSkill.LANGUAGE))
        val writing = split(TestSkill.WRITING)
        assertEquals(StudyStepKind.READING, writing.first[1])
        assertEquals(listOf(StudyStepKind.LISTENING, StudyStepKind.SPEAKING), writing.second)
    }

    @Test fun theExamHasEveryPartAndUsesTheHeldClipsFirst() {
        val pack = V2PackLoader.parse(File(assets, "content/v2-curriculum.json").readText())
        val words = parseVocab(File(assets, "vocab/words.tsv").readText())
        val clips = parseListeningClips(File(assets, LISTENING_PATH).readText())
        val tasks = parseReadingTasks(File(assets, READING_PATH).readText())
        val situations = parseSpeaking(File(assets, SPEAKING_PATH).readText())
        repeat(5) { seed ->
            val paper = buildExamPaper(pack, words, clips, tasks, situations, Random(seed))
            val bySection = paper.questions.groupBy { it.section }
            assertEquals(EXAM_CLIPS + EXAM_WORDS_BY_EAR, bySection[ExamSection.LISTENING]!!.size)
            assertEquals(EXAM_READING_TEXTS * 3, bySection[ExamSection.READING]!!.size)
            assertEquals(EXAM_MEANINGS + EXAM_GRAMMAR, bySection[ExamSection.LANGUAGE]!!.size)
            val heldPaths = clips.filter { it.held }.map { it.path }.toSet()
            assertEquals(heldPaths, paper.questions.take(5).map { it.audioPath }.toSet())
            assertEquals(12, paper.questions.mapNotNull { it.audioPath }.distinct().size)
            assertEquals(paper, buildExamPaper(pack, words, clips, tasks, situations, Random(seed)))
            val reading = bySection.getValue(ExamSection.READING)
            listOf(3..8, 9..14, 15..20).forEach { band ->
                assertEquals(3, reading.count { it.unit in band })
                assertEquals(1, reading.filter { it.unit in band }.map { it.text }.distinct().size)
            }
            val skipped = padExamAnswers(paper, ExamSection.READING, listOf(paper.questions.first().answer))
            assertEquals(21, skipped.size)
            val score = scoreExam(paper, skipped, 42L, false, 0)
            assertEquals(1, score.right[ExamSection.LISTENING])
            assertEquals(0, score.right[ExamSection.READING])
            assertTrue(paper.questions.all { it.answer in it.options })
            assertTrue(paper.questions.all { it.unit in 0..20 })
            assertTrue(paper.writing != null && paper.writing!!.unit in 9..20)
            assertFalse(paper.questions.any { q -> q.text != null && q.text == paper.writing!!.text })
            assertEquals(EXAM_SPEAKING, paper.speaking.toSet().size)
            // The section order is fixed and every part has time.
            assertEquals(ExamSection.entries, ExamSection.entries.sortedBy { it.ordinal })
            assertTrue(ExamSection.entries.all { it.minutes > 0 })
        }
    }

    @Test fun examScoresRoundTripAndNameTheWeakestPart() {
        val score = ExamScore(20_100, mapOf(ExamSection.LISTENING to 5, ExamSection.READING to 9, ExamSection.LANGUAGE to 20),
            mapOf(ExamSection.LISTENING to 12, ExamSection.READING to 9, ExamSection.LANGUAGE to 25), wrote = true, spoken = 2)
        assertEquals(score, decodeExamScore(encodeExamScore(score)))
        assertEquals(ExamSection.LISTENING, score.weakest())
        assertTrue(score.onTarget(ExamSection.READING))
        assertFalse(score.onTarget(ExamSection.LISTENING))
        assertNull(decodeExamScore("1,2/3"))
        assertNull(decodeExamScore("1,5/3,1/1,1/1,1,0"))
    }

    @Test fun followAlongLinesExistOnlyForBundledTracksAndNeverForFastEleven() {
        val lines = parseFollowLines(File(assets, FAST_FOLLOW_PATH).readText())
        val tracks = parseFastTracks(File(assets, FAST_TRACKS_PATH).readText()).map { it.path.substringAfterLast('/') }.toSet()
        assertTrue(lines.size > 300)
        assertTrue(lines.all { it.track in tracks && it.endMs > it.startMs && cyrillic(it.russian) })
        assertFalse(lines.any { it.track.startsWith("fast-11") })
        val sample = listOf(FollowLine("t", 1000, 2000, "а", ""), FollowLine("t", 5000, 6000, "б", ""))
        assertEquals(-1, currentFollowLine(sample, 500))
        assertEquals(0, currentFollowLine(sample, 1500))
        assertEquals(0, currentFollowLine(sample, 2000 + FOLLOW_TAIL_MS))
        assertEquals(-1, currentFollowLine(sample, 2001 + FOLLOW_TAIL_MS))
        assertEquals(-1, currentFollowLine(sample, 3400))
        assertEquals(-1, currentFollowLine(sample, 4000))
        assertEquals(1, currentFollowLine(sample, 5000))
        assertEquals("1:05", clock(65_400))
    }

    @Test fun theWeekLineReportsTheTenToFifteenHourRange() {
        assertEquals("10 h 0 min to reach 10 hours.", weekTargetLine(0))
        assertEquals("Inside your 10 to 15 hour weekly range.", weekTargetLine(12 * 60))
        assertEquals("At or above the 15-hour top of your weekly range.", weekTargetLine(15 * 60))
    }

    @Test fun expiredSectionsGetNoExtraTickOrRebootCredit() {
        assertEquals(1, examSecondsLeft(1001, 1000, true))
        assertEquals(0, examSecondsLeft(1001, 1001, true))
        assertEquals(0, examSecondsLeft(50000, 1000, false))
        assertNull(decodeExamScore("1,1/2,1/2,1/2,1,4"))
    }
}
