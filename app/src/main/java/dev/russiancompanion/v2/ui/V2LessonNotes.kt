package dev.russiancompanion.v2.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.em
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

private fun isCyrillic(c: Char) = c.code in 0x0400..0x052F || c == '\u0301'

/** Design refresh (12/12/2026): Russian runs are set in the serif reading face, a little larger than the English. */
private fun AnnotatedString.Builder.appendWithRussian(text: String) {
    var i = 0
    while (i < text.length) {
        if (isCyrillic(text[i])) {
            var j = i
            // A run of Russian keeps its spaces, hyphens and stress marks together.
            while (j < text.length && (isCyrillic(text[j]) || ((text[j] == ' ' || text[j] == '-') && j + 1 < text.length && isCyrillic(text[j + 1])))) j++
            withStyle(SpanStyle(fontFamily = RussianReadingFont, fontSize = 1.08.em)) { append(text.substring(i, j)) }
            i = j
        } else {
            var j = i
            while (j < text.length && !isCyrillic(text[j])) j++
            append(text.substring(i, j))
            i = j
        }
    }
}

/** Double-asterisk bold is the only inline mark. */
internal fun noteInline(text: String, allBold: Boolean = false): AnnotatedString = buildAnnotatedString {
    if (allBold) {
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { appendWithRussian(text.replace(BOLD_MARK, String())) }
        return@buildAnnotatedString
    }
    val parts = text.split(BOLD_MARK)
    parts.forEachIndexed { index, part ->
        if (index % 2 == 1) withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { appendWithRussian(part) } else appendWithRussian(part)
    }
}

/**
 * The word a table cell names, for tap-to-hear: the cell's text before a gloss in brackets, a dash or a comma, with bold
 * marks removed. Only an exact match (stress included) with a word that has a bundled recording gets a play button.
 */
internal fun cellHeadword(cell: String): String =
    java.text.Normalizer.normalize(
        cell.replace(BOLD_MARK, String()).split(" (", " — ", " - ", ", ", "; ").first().trim(),
        java.text.Normalizer.Form.NFC,
    )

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
    val bank = rememberWordBank()
    val clips = remember(bank) {
        bank.orEmpty().mapNotNull { word -> word.audioPath?.let { java.text.Normalizer.normalize(word.russian, java.text.Normalizer.Form.NFC) to it } }.toMap()
    }
    val play = rememberWordPlayback(unitNumber)
    V2Scaffold(title = "Unit $unitNumber lesson", tab = null, onTab = {}, onBack = onBack) {
        V2LearnerText(unitTitle, style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading(); testTag = "v2-notes-heading" })
        Spacer(Modifier.height(8.dp))
        if (blocks == null) {
            Text("The written lesson for this unit is still being prepared.")
            return@V2Scaffold
        }
        blocks.forEachIndexed { index, block -> NoteBlockView(block, first = index == 0, clips = clips) { path -> play(path) {} } }
    }
}

@Composable
private fun NoteBlockView(block: NoteBlock, first: Boolean, clips: Map<String, String>, play: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    when (block) {
        is NoteBlock.Heading -> {
            if (block.level <= 2 && !first) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = scheme.outlineVariant)
            }
            Spacer(Modifier.height(if (block.level <= 2) 14.dp else 10.dp))
            Text(noteInline(block.text),
                style = if (block.level <= 2) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                color = if (block.level <= 2) scheme.primary else scheme.onBackground,
                modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(4.dp))
        }
        is NoteBlock.Paragraph -> Text(noteInline(block.text), style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(vertical = 4.dp))
        is NoteBlock.Bullets -> Column(Modifier.padding(vertical = 4.dp)) {
            block.items.forEach { item ->
                Row(Modifier.padding(vertical = 3.dp)) {
                    Text("• ", color = scheme.primary, style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.width(18.dp))
                    Text(noteInline(item), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        is NoteBlock.Table -> {
            val columns = block.rows.maxOf { it.size }
            val cellWidth = if (columns <= 3) 172.dp else 126.dp
            Column(
                Modifier
                    .padding(vertical = 8.dp)
                    .horizontalScroll(rememberScrollState())
                    .clip(MaterialTheme.shapes.small)
                    .border(1.dp, scheme.outlineVariant, MaterialTheme.shapes.small),
            ) {
                block.rows.forEachIndexed { rowIndex, cells ->
                    val background = when {
                        rowIndex == 0 -> scheme.primaryContainer
                        rowIndex % 2 == 0 -> scheme.surfaceVariant
                        else -> scheme.surface
                    }
                    Row(Modifier.background(background).height(IntrinsicSize.Min)) {
                        repeat(columns) { column ->
                            val cell = cells.getOrNull(column).orEmpty()
                            val clip = if (rowIndex == 0) null else clips[cellHeadword(cell)]
                            Row(
                                Modifier.width(cellWidth).fillMaxHeight().padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    noteInline(cell, allBold = rowIndex == 0),
                                    color = if (rowIndex == 0) scheme.onPrimaryContainer else scheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                if (clip != null) {
                                    IconButton(
                                        onClick = { play(clip) },
                                        modifier = Modifier.semantics { contentDescription = "Play ${cellHeadword(cell)}" },
                                    ) { Icon(V2Icons.Play, contentDescription = null, tint = scheme.primary) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
