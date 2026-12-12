package dev.russiancompanion.v2

import dev.russiancompanion.v2.ui.FastLessons
import dev.russiancompanion.v2.ui.NoteBlock
import dev.russiancompanion.v2.ui.paginateLessonNotes
import dev.russiancompanion.v2.ui.parseLessonNotes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** FAST companion lessons (owner decision 12/12/2026): FAST 1-10 bundled and paired by binder rev 17; FAST 11 held back. */
class FastLessonsTest {
    private val root = listOf(File("."), File("..")).first { File(it, "app/src/main").exists() }
    private val dir = File(root, "app/src/main/assets/fast")

    @Test
    fun fastOneToTenAreBundledAndElevenIsNot() {
        (1..10).forEach { assertTrue("fast-%02d.md".format(it), File(dir, "fast-%02d.md".format(it)).isFile) }
        assertFalse(File(dir, "fast-11.md").exists())
    }

    @Test
    fun pairingFollowsBinderRev17() {
        assertEquals(listOf(1), FastLessons.forUnit(1))
        assertEquals(listOf(4), FastLessons.forUnit(6))
        assertEquals(listOf(6, 7), FastLessons.forUnit(12))
        assertEquals(listOf(9), FastLessons.forUnit(20))
        assertEquals(emptyList<Int>(), FastLessons.forUnit(15))
        // Every bundled FAST lesson is reachable from at least one unit.
        (1..10).forEach { fast -> assertTrue((1..30).any { fast in FastLessons.forUnit(it) }) }
    }

    @Test
    fun phraseLinesStaySeparateAndPagesStayShort() {
        val blocks = parseLessonNotes("## Words\nдом || house\nкот || cat\nNote: a paragraph.\n")
        val phrases = blocks.filterIsInstance<NoteBlock.Phrases>().single()
        assertEquals(listOf("дом" to "house", "кот" to "cat"), phrases.lines)
        assertTrue(blocks.last() is NoteBlock.Paragraph)
        (1..10).forEach { n ->
            val pages = paginateLessonNotes(parseLessonNotes(File(dir, "fast-%02d.md".format(n)).readText()))
            assertTrue(pages.size > 3)
            pages.forEach { page ->
                val paragraphs = page.blocks.filterIsInstance<NoteBlock.Paragraph>()
                assertTrue("raw pair marker on FAST $n", paragraphs.none { it.text.contains("||") })
            }
        }
    }
}
