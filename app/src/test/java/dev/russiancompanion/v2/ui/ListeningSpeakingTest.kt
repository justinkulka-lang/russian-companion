package dev.russiancompanion.v2.ui

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Gap analysis 12/13/2026, steps 3 and 4: FAST listening clips and speaking turns are complete and consistent. */
class ListeningSpeakingTest {
    private val root = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }
    private val assets = File(root, "app/src/main/assets")

    @Test fun everyListeningClipHasAudioAQuestionAndAGapInItsTranscript() {
        val clips = parseListeningClips(File(assets, LISTENING_PATH).readText())
        assertEquals(33, clips.size)
        assertEquals(28, clips.count { !it.held })
        assertEquals(clips.size, clips.map { it.id }.toSet().size)
        clips.forEach { clip ->
            assertTrue(clip.id, File(assets, clip.path).isFile)
            assertTrue(clip.id, clip.fast in 1..10)
            assertEquals(clip.id, 3, clip.wrong.size)
            assertFalse(clip.id, clip.answer in clip.wrong)
            assertEquals(clip.id, 4, (clip.wrong + clip.answer).toSet().size)
            assertEquals(clip.id, clip.transcript.size, clip.english.size)
            assertTrue(clip.id, gappedTranscript(clip).joinToString(" ").contains("_____"))
            assertFalse(clip.id, gappedTranscript(clip) == clip.transcript)
            assertTrue(clip.id, gapAnswerRight(clip.gap.uppercase(), clip))
        }
        assertFalse(File(assets, "fast-listen").list()!!.any { it.contains("11") && it.startsWith("f11") })
        assertEquals(clips.map { File(it.path).name }.toSet() + "clips.tsv", File(assets, "fast-listen").list()!!.toSet())
    }

    @Test fun everySpeakingSituationHasThreeTurnsWithModels() {
        val situations = parseSpeaking(File(assets, SPEAKING_PATH).readText())
        assertEquals(30, situations.size)
        assertEquals(situations.size, situations.map { it.id }.toSet().size)
        situations.forEach { s ->
            assertEquals(s.id, 3, s.turns.size)
            assertEquals(s.id, 3, s.followUps.size)
            s.followUps.forEach { q ->
                assertTrue(s.id, q.russian.any { Character.UnicodeBlock.of(it) == Character.UnicodeBlock.CYRILLIC })
                assertTrue(s.id, q.english.isNotBlank() && q.english.none { Character.UnicodeBlock.of(it) == Character.UnicodeBlock.CYRILLIC })
            }
            assertTrue(s.id, s.unit in 1..20)
            s.turns.forEach { t ->
                assertTrue(s.id, t.task.isNotBlank() && t.model.any { Character.UnicodeBlock.of(it) == Character.UnicodeBlock.CYRILLIC })
            }
        }
    }

    @Test fun noGapIsGivenAwayByAnotherTurnAndNoStalePlayCanRestartALoop() {
        val clips = parseListeningClips(File(assets, LISTENING_PATH).readText())
        assertEquals(setOf("f06-d", "f07-d", "f07-h", "f09-f", "f10-d"), clips.filter { it.held }.map { it.id }.toSet())
        clips.forEach { clip ->
            val words = Regex("""[\p{L}\p{M}\p{Pd}]+""").findAll(gappedTranscript(clip).joinToString(" "))
            assertFalse(clip.id, words.any { gapAnswerRight(it.value, clip) })
            assertTrue(gapAnswerRight(plainWord(clip.gap).uppercase(), clip))
            assertFalse(gapAnswerRight(clip.gap + "x", clip))
        }
        val play = FastPlayback()
        var loops = 0
        val old = play.start("clip") { loops++ }
        val current = play.start("clip") { loops++ }
        old(true)
        assertEquals("clip", play.playing)
        play.stop()
        current(true)
        assertEquals(0, loops)
    }
}
