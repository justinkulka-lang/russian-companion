package dev.russiancompanion.v2.ui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.RussianCompanionApplication
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

class CompanionAuditTest {
    private val assets = listOf(File("src/main/assets"), File("app/src/main/assets")).first { it.isDirectory }

    @Test fun allThirtyUnitsHaveExactlyTheirAssignedCompanions() {
        val expected = listOf(1, 1, 2, 3, 4, 4, 5, 6, 7, 7, 7, 7, 8, 8, 0, 10, 8, 10, 10, 9)
        for (unit in 1..30) {
            val ids = when (unit) {
                12 -> listOf(6, 7)
                else -> listOfNotNull(expected.getOrNull(unit - 1)?.takeIf { it != 0 })
            }
            assertEquals("Unit $unit", ids, FastLessons.forUnit(unit))
        }
        assertEquals((1..10).toSet(), FastLessons.titles.keys)
        assertEquals((1..10).map { File(fastLessonPath(it)).name }.toSet(), assets.resolve("fast").list()!!.toSet())
        val tracks = parseFastTracks(assets.resolve(FAST_TRACKS_PATH).readText())
        assertEquals((1..10).toSet(), tracks.map { it.fast }.toSet())
        assertEquals(tracks.map { File(it.path).name }.toSet() + "tracks.tsv" + "follow.tsv" + "slices.tsv", assets.resolve("fast-audio").list()!!.toSet())
        tracks.forEach {
            val name = "fast-%02d-%s.ogg".format(Locale.ROOT, it.fast, it.track.lowercase())
            assertEquals("fast-audio/$name", it.path)
        }
        assertTrue(parseFastTracks("${FastLessons.titles.size + 1}\t01\tunknown.ogg\t120\t").isEmpty())
    }

    @Test fun assetNamesAreAsciiRegardlessOfLocale() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("ar-EG"))
            assertEquals("lessons/unit-07.md", lessonNotesPath(7))
            assertEquals("fast/fast-03.md", fastLessonPath(3))
        } finally {
            Locale.setDefault(original)
        }
    }

    @Test(timeout = 5000) fun nestedBulletsAndPairMarkersAlwaysAdvanceTheReader() {
        assertEquals(listOf(NoteBlock.Paragraph("- >")), parseLessonNotes("- \n> \n"))
        val blocks = parseLessonNotes("List\n- a || b\n    - nested\n- last\n|---|---|\n")
        assertEquals(listOf(NoteBlock.Paragraph("List"), NoteBlock.Bullets(listOf("a || b")),
            NoteBlock.Bullets(listOf("nested"), nested = true), NoteBlock.Bullets(listOf("last"))), blocks)
    }

    @Test fun paginationPreservesEveryBlockAndEveryAnswer() {
        val files = (1..30).map { lessonNotesPath(it) } + (1..10).map { fastLessonPath(it) }
        files.forEach { file ->
            val blocks = parseLessonNotes(assets.resolve(file).readText())
            val pages = paginateLessonNotes(blocks)
            assertEquals(file, blocks, pages.flatMap { it.blocks })
            assertTrue(file, pages.isNotEmpty())
            pages.forEach { page ->
                assertTrue("$file ${page.title}", page.blocks.any { it !is NoteBlock.Heading })
                assertTrue("$file ${page.title}", page.blocks.sumOf { it.textLength() } <= 1400)
                page.blocks.filterIsInstance<NoteBlock.Recall>().forEach {
                    assertTrue(file, it.prompt.isNotBlank() && it.answer.isNotBlank())
                }
                if (page.title.contains("self-test", true)) page.blocks.filterIsInstance<NoteBlock.Table>().forEach {
                    assertTrue("$file ${page.title}", it.rows.size > 1 && it.rows.all { cells -> cells.size == 2 })
                }
            }
        }
    }

    @Test fun staleCallbacksCannotClearAReplayedTrack() {
        val player = FastPlayback()
        val first = player.start("a")
        player.stop()
        val second = player.start("a")
        first(false)
        assertEquals("a", player.playing)
        assertNull(player.failed)
        val third = player.start("b")
        second(true)
        assertEquals("b", player.playing)
        third(false)
        assertEquals("b", player.failed)
        assertNull(player.playing)
    }

    @Test fun practiceUsesCompleteStoryLinesAndSpokenTurnsFromBothSources() {
        val stories = (1..20).flatMap { unit -> dialogueLines(unit, parseLessonNotes(assets.resolve(lessonNotesPath(unit)).readText())) }
        val fast = (1..10).flatMap { n ->
            dialogueLines(FastLessons.firstUnit(n)!!, parseLessonNotes(assets.resolve(fastLessonPath(n)).readText()), fromFast = true)
        }
        assertTrue(fast.isNotEmpty())
        assertTrue(fast.none { it.russian.getOrNull(1) == ':' })
        val drills = listOf(NoteBlock.Say(listOf("один, два, три" to "one, two, three")))
        assertTrue(dialogueLines(1, drills).isEmpty())
        repeat(25) { seed ->
            val draws = buildDialogueQuestions(stories + fast, 15, Random(seed))
            assertEquals(15, draws.size)
            assertTrue(draws.any { q -> stories.any { it.russian == q.russian } })
            assertTrue(draws.any { q -> fast.any { it.russian == q.russian } })
            assertEquals(15, draws.map { it.russian }.distinct().size)
            draws.forEach { q ->
                assertTrue(q.russian!!.last() in ".?!")
                assertEquals(4, q.options.toSet().size)
                assertEquals(1, q.options.count { it == q.answer })
                assertTrue((stories + fast).any { it.russian == q.russian && it.english == q.answer })
            }
        }
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class CompanionPersistenceTest {
    @Test fun competingStartupRequestsShareTheCompletePack() {
        val app = ApplicationProvider.getApplicationContext<RussianCompanionApplication>()
        val workers = Executors.newFixedThreadPool(2)
        try {
            val loads = List(2) { workers.submit(java.util.concurrent.Callable { app.curriculum }) }
            val pack = loads.first().get()
            assertSame(pack, loads.last().get())
            assertTrue(pack.provenanceRecords.isNotEmpty())
            assertEquals(30, pack.units.size)
        } finally {
            workers.shutdownNow()
        }
    }

    @Test fun oldA1ScoresSurviveAndA2HistoryIsSeparateAndBounded() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("practice_tests", Context.MODE_PRIVATE)
        prefs.edit().clear().putString("a1_scores", "1,12/15,7/10,18/20;2,17/15,7/10,18/20").commit()
        val a1 = MockHistoryStore(context, MockLevel.A1.storeKey)
        val a2 = MockHistoryStore(context, MockLevel.A2.storeKey)
        val old = a1.all().single()
        assertEquals(0, old.total[QuizPart.DIALOGUE])
        assertTrue(a2.all().isEmpty())
        val score = old.copy(right = old.right + (QuizPart.DIALOGUE to 10), total = old.total + (QuizPart.DIALOGUE to 15))
        repeat(21) { a2.add(score.copy(day = it.toLong())) }
        assertEquals((1L..20L).toList(), a2.all().map { it.day })
        assertTrue(a2.all().all { it.passedPart(QuizPart.DIALOGUE) })
        assertEquals(listOf(old), a1.all())
        a1.add(old.copy(day = 2))
        assertEquals(old, a1.all().first())
    }
}
