package dev.russiancompanion.v2.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

/**
 * Personal edition (owner decision 12/11/2026): authored lesson notes, one Markdown file per unit under
 * assets/lessons. They sit outside the curriculum pack, so editing them never changes a question or voids progress.
 * Every Russian word in them is checked against OpenRussian forms by personal/check_russian.py.
 */
internal sealed interface NoteBlock {
    data class Heading(val level: Int, val text: String) : NoteBlock
    data class Paragraph(val text: String) : NoteBlock
    data class Bullets(val items: List<String>) : NoteBlock
    data class Table(val rows: List<List<String>>) : NoteBlock
}

internal fun lessonNotesPath(unitNumber: Int): String = "lessons/unit-%02d.md".format(unitNumber)

internal fun parseLessonNotes(markdown: String): List<NoteBlock> {
    val blocks = mutableListOf<NoteBlock>()
    val lines = markdown.replace("\r\n", "\n").split("\n")
    var i = 0
    while (i < lines.size) {
        val line = lines[i].trimEnd()
        when {
            line.isBlank() -> i++
            line.startsWith('#') -> {
                val level = line.takeWhile { it == '#' }.length
                blocks += NoteBlock.Heading(level, line.drop(level).trim())
                i++
            }
            line.trimStart().startsWith('|') -> {
                val rows = mutableListOf<List<String>>()
                while (i < lines.size && lines[i].trimStart().startsWith('|')) {
                    val cells = lines[i].trim().removePrefix("|").removeSuffix("|").split('|').map { it.trim() }
                    if (!cells.all { cell -> cell.isNotEmpty() && cell.all { it == '-' || it == ':' } }) rows += cells
                    i++
                }
                blocks += NoteBlock.Table(rows)
            }
            line.startsWith("- ") -> {
                val items = mutableListOf<String>()
                while (i < lines.size && lines[i].startsWith("- ")) {
                    items += lines[i].removePrefix("- ").trim()
                    i++
                }
                blocks += NoteBlock.Bullets(items)
            }
            else -> {
                val text = StringBuilder()
                while (i < lines.size && lines[i].isNotBlank() && !lines[i].startsWith('#') &&
                    !lines[i].startsWith("- ") && !lines[i].trimStart().startsWith('|')
                ) {
                    if (text.isNotEmpty()) text.append(' ')
                    text.append(lines[i].trim())
                    i++
                }
                blocks += NoteBlock.Paragraph(text.toString())
            }
        }
    }
    return blocks
}

private val BOLD_MARK = String(charArrayOf('*', '*'))

/** Double-asterisk bold is the only inline mark. */
internal fun noteInline(text: String, allBold: Boolean = false): AnnotatedString = buildAnnotatedString {
    if (allBold) {
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(text.replace(BOLD_MARK, String())) }
        return@buildAnnotatedString
    }
    val parts = text.split(BOLD_MARK)
    parts.forEachIndexed { index, part ->
        if (index % 2 == 1) withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(part) } else append(part)
    }
}

internal fun readLessonNotes(context: android.content.Context, unitNumber: Int): List<NoteBlock>? = try {
    context.assets.open(lessonNotesPath(unitNumber)).bufferedReader(Charsets.UTF_8).use { parseLessonNotes(it.readText()) }
} catch (_: java.io.IOException) {
    null
}

@Composable
internal fun V2LessonNotesScreen(unitNumber: Int, unitTitle: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val blocks = remember(unitNumber) { readLessonNotes(context, unitNumber) }
    androidx.compose.runtime.LaunchedEffect(unitNumber, blocks) { if (blocks != null) LessonReadStore(context).markRead(unitNumber) }
    V2Scaffold(title = "Unit $unitNumber lesson", tab = null, onTab = {}, onBack = onBack) {
        V2LearnerText(unitTitle, style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading(); testTag = "v2-notes-heading" })
        Spacer(Modifier.height(8.dp))
        if (blocks == null) {
            Text("The written lesson for this unit is still being prepared.")
            return@V2Scaffold
        }
        blocks.forEach { block -> NoteBlockView(block) }
    }
}

@Composable
private fun NoteBlockView(block: NoteBlock) {
    when (block) {
        is NoteBlock.Heading -> {
            Spacer(Modifier.height(if (block.level <= 2) 16.dp else 10.dp))
            Text(noteInline(block.text),
                style = if (block.level <= 2) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(4.dp))
        }
        is NoteBlock.Paragraph -> Text(noteInline(block.text), modifier = Modifier.padding(vertical = 4.dp))
        is NoteBlock.Bullets -> Column(Modifier.padding(vertical = 4.dp)) {
            block.items.forEach { item ->
                Row(Modifier.padding(vertical = 2.dp)) {
                    Text("•  ")
                    Text(noteInline(item))
                }
            }
        }
        is NoteBlock.Table -> Column(Modifier.padding(vertical = 6.dp).horizontalScroll(rememberScrollState())) {
            block.rows.forEachIndexed { rowIndex, cells ->
                Row {
                    val columns = block.rows.maxOf { it.size }
                    repeat(columns) { column ->
                        val cell = cells.getOrNull(column).orEmpty()
                        Text(
                            noteInline(cell, allBold = rowIndex == 0),
                            modifier = Modifier
                                .width(if (columns <= 3) 172.dp else 126.dp)
                                .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                .padding(6.dp),
                        )
                    }
                }
            }
        }
    }
}
