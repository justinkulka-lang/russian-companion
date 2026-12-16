package dev.russiancompanion.v2.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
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
    data class Bullets(val items: List<String>, val nested: Boolean = false) : NoteBlock
    data class Table(val rows: List<List<String>>) : NoteBlock
    /** "> Russian || English" lines: a short story or dialogue, read first, English on request. */
    data class Story(val lines: List<Pair<String, String>>) : NoteBlock
    /** "!! Russian || English" lines: say these aloud. */
    data class Say(val lines: List<Pair<String, String>>) : NoteBlock
    /** "?? prompt || answer": try it, then reveal. */
    data class Recall(val prompt: String, val answer: String) : NoteBlock
    /** Unmarked "Russian || English" lines: a phrase list (FAST word lists and examples), at most [PHRASES_PER_BLOCK]. */
    data class Phrases(val lines: List<Pair<String, String>>) : NoteBlock
}

private const val PHRASES_PER_BLOCK = 8

private fun splitPair(text: String): Pair<String, String> {
    val parts = text.split("||", limit = 2)
    return parts[0].trim() to parts.getOrElse(1) { String() }.trim()
}

private fun isBullet(line: String) = line.trimStart().startsWith("- ")

private fun isMarkedLine(line: String) = line.startsWith("> ") || line.startsWith("!! ") || line.startsWith("?? ")

internal fun lessonNotesPath(unitNumber: Int): String = "lessons/unit-%02d.md".format(java.util.Locale.ROOT, unitNumber)

internal fun parseLessonNotes(markdown: String): List<NoteBlock> {
    val blocks = mutableListOf<NoteBlock>()
    val lines = markdown.replace("\r\n", "\n").split("\n").map { it.trimEnd() }
    var i = 0
    while (i < lines.size) {
        val line = lines[i]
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
                if (rows.isNotEmpty()) blocks += NoteBlock.Table(rows)
            }
            line.startsWith("> ") || line.startsWith("!! ") -> {
                val marker = line.substring(0, line.indexOf(' ') + 1)
                val items = mutableListOf<Pair<String, String>>()
                while (i < lines.size && lines[i].startsWith(marker)) {
                    items += splitPair(lines[i].removePrefix(marker))
                    i++
                }
                blocks += if (marker == "> ") NoteBlock.Story(items) else NoteBlock.Say(items)
            }
            line.startsWith("?? ") -> {
                val (prompt, answer) = splitPair(line.removePrefix("?? "))
                blocks += NoteBlock.Recall(prompt, answer)
                i++
            }
            line.contains("||") && !isBullet(line) -> {
                val items = mutableListOf<Pair<String, String>>()
                while (i < lines.size && lines[i].isNotBlank() && lines[i].contains("||") && !lines[i].startsWith('#') &&
                    !isBullet(lines[i]) && !lines[i].trimStart().startsWith('|') && !isMarkedLine(lines[i])
                ) {
                    items += splitPair(lines[i].trim())
                    i++
                }
                items.chunked(PHRASES_PER_BLOCK).forEach { blocks += NoteBlock.Phrases(it) }
            }
            isBullet(line) -> {
                val items = mutableListOf<String>()
                val indent = line.length - line.trimStart().length
                while (i < lines.size && isBullet(lines[i]) && lines[i].indexOf('-') == indent) {
                    items += lines[i].trimStart().removePrefix("- ").trim()
                    i++
                }
                blocks += NoteBlock.Bullets(items, nested = indent > 0)
            }
            else -> {
                val text = StringBuilder()
                while (i < lines.size && lines[i].isNotBlank() && !lines[i].startsWith('#') &&
                    !isBullet(lines[i]) && !lines[i].trimStart().startsWith('|') && !isMarkedLine(lines[i]) &&
                    !(text.isNotEmpty() && lines[i].contains("||"))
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

/** One screen of a lesson: the heading it starts with (if any) and its blocks. */
internal data class NotePage(val title: String, val blocks: List<NoteBlock>)

private val RECOGNITION_MARK = Regex("""Recognition only until Unit (\d+)""")

/** For each page, the unit its section's "Recognition only until Unit N" note names; continued pages share it. */
internal fun recognitionUnits(pages: List<NotePage>): List<Int?> {
    var title: String? = null
    var unit: Int? = null
    return pages.map { page ->
        if (page.title != title) {
            title = page.title
            unit = null
        }
        page.blocks.firstNotNullOfOrNull { b -> (b as? NoteBlock.Paragraph)?.let { RECOGNITION_MARK.find(it.text) } }
            ?.let { unit = it.groupValues[1].toInt() }
        unit
    }
}

internal fun NoteBlock.textLength(): Int = when (this) {
    is NoteBlock.Heading -> text.length
    is NoteBlock.Paragraph -> text.length
    is NoteBlock.Bullets -> items.sumOf { it.length }
    is NoteBlock.Table -> rows.sumOf { row -> row.sumOf { it.length } }
    is NoteBlock.Story -> lines.sumOf { it.first.length + it.second.length }
    is NoteBlock.Say -> lines.sumOf { it.first.length + it.second.length }
    is NoteBlock.Recall -> prompt.length + answer.length
    is NoteBlock.Phrases -> lines.sumOf { it.first.length + it.second.length }
}

/**
 * Design change (owner feedback 12/12/2026, "too much crammed into every page"): a lesson is read one section per
 * screen. A new page starts at every level-2 heading; a long section is split again at its level-3 headings. The
 * level-1 title and its introduction are the first page.
 */
/* Codex audit M6: 1,200 characters, so a dense rule page and its drill no longer share one screen. */
internal fun paginateLessonNotes(blocks: List<NoteBlock>, maxChars: Int = 1200): List<NotePage> {
    val sections = mutableListOf<MutableList<NoteBlock>>()
    for (block in blocks) {
        if (sections.isEmpty() || (block is NoteBlock.Heading && block.level <= 2)) sections += mutableListOf<NoteBlock>()
        sections.last() += block
    }
    val pages = mutableListOf<NotePage>()
    for (section in sections) {
        val title = (section.firstOrNull() as? NoteBlock.Heading)?.takeIf { it.level <= 2 }?.text.orEmpty()
        val total = section.sumOf { it.textLength() }
        if (total <= maxChars || section.none { it is NoteBlock.Heading && it.level == 3 }) {
            pages += NotePage(title, section)
            continue
        }
        var current = mutableListOf<NoteBlock>()
        var subtitle = title
        for (block in section) {
            if (block is NoteBlock.Heading && block.level == 3 && current.any { it !is NoteBlock.Heading }) {
                pages += NotePage(subtitle, current)
                current = mutableListOf()
                subtitle = if (title.isEmpty()) block.text else title
            }
            current += block
        }
        if (current.isNotEmpty()) pages += NotePage(subtitle, current)
    }
    return pages.flatMap { page -> splitLongPage(page, maxChars) }
}

/** A page still over budget (a long word list or drill) is cut between blocks so each screen stays short. */
private fun splitLongPage(page: NotePage, maxChars: Int): List<NotePage> {
    if (page.blocks.size < 2 || page.blocks.sumOf { it.textLength() } <= maxChars) return listOf(page)
    val out = mutableListOf<NotePage>()
    var current = mutableListOf<NoteBlock>()
    var size = 0
    for (block in page.blocks) {
        val length = block.textLength()
        if (current.any { it !is NoteBlock.Heading } && size + length > maxChars) {
            out += NotePage(page.title, current)
            current = mutableListOf()
            size = 0
        }
        current += block
        size += length
    }
    if (current.isNotEmpty()) out += NotePage(page.title, current)
    return out
}

private fun isCyrillic(c: Char) = Character.UnicodeBlock.of(c) == Character.UnicodeBlock.CYRILLIC || c == '\u0301'

/** Design refresh (12/12/2026): Russian runs are set in the serif reading face, a little larger than the English. */
private fun AnnotatedString.Builder.appendWithRussian(text: String) {
    var i = 0
    while (i < text.length) {
        if (isCyrillic(text[i])) {
            var j = i
            // A run of Russian keeps its spaces, hyphens and stress marks together.
            while (j < text.length && (isCyrillic(text[j]) || ((text[j] == ' ' || text[j] == '-') && j + 1 < text.length && isCyrillic(text[j + 1])))) j++
            withStyle(russianSpeechStyle.copy(fontSize = 1.08.em)) { append(text.substring(i, j)) }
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

internal fun fastLessonPath(fastNumber: Int): String = "fast/fast-%02d.md".format(java.util.Locale.ROOT, fastNumber)

internal fun readFastLesson(context: android.content.Context, fastNumber: Int): List<NoteBlock>? = try {
    if (fastNumber !in FastLessons.titles) null else context.assets.open(fastLessonPath(fastNumber)).bufferedReader(Charsets.UTF_8).use { parseLessonNotes(it.readText()) }
} catch (_: java.io.IOException) {
    null
}

internal fun readLessonNotes(context: android.content.Context, unitNumber: Int): List<NoteBlock>? = try {
    context.assets.open(lessonNotesPath(unitNumber)).bufferedReader(Charsets.UTF_8).use { parseLessonNotes(it.readText()) }
} catch (_: java.io.IOException) {
    null
}

@Composable
internal fun V2LessonNotesScreen(
    unitNumber: Int,
    unitTitle: String,
    onBack: () -> Unit,
    onListening: (() -> Unit)? = null,
    onReading: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val blocks = remember(unitNumber) { readLessonNotes(context, unitNumber) }
    val store = remember(context) { LessonReadStore(context) }
    LessonReader(
        readerKey = "unit-$unitNumber",
        blocks = blocks,
        headingText = unitTitle,
        screenTitle = "Unit $unitNumber lesson",
        savedPage = { store.page(unitNumber) },
        onPage = { store.setPage(unitNumber, it) },
        onLastPage = { store.markRead(unitNumber) },
        audioOwner = unitNumber,
        onBack = onBack,
        finishAction = if (onListening == null && onReading == null) null else {
            {
                // Units 1 and 2 are FAST 1, the alphabet: no conversation button there.
                if (unitNumber > ALPHABET_LAST_UNIT) onListening?.let { V2SecondaryButton("Listen: FAST conversations", it, tag = "v2-notes-listening") }
                if (unitNumber in 1..MOCK_LAST_UNIT) onReading?.let { V2SecondaryButton("Read and write: Unit $unitNumber", it, tag = "v2-notes-reading") }
            }
        },
    )
}

/**
 * Audit H4: where a FAST lesson opens for the unit that called it: the page of its "Unit N starts here" marker (or
 * "Test prep starts here" for test prep), else the first page.
 */
internal fun fastStartPage(pages: List<NotePage>, unit: Int): Int {
    if (unit <= 0) return 0
    val marker = if (unit == FAST_PREP) "Test prep starts here" else "Unit $unit starts here"
    return pages.indexOfFirst { it.title == marker }.coerceAtLeast(0)
}

/** Units 1 and 2 are FAST 1 (the alphabet), which has no conversations. */
internal const val ALPHABET_LAST_UNIT = 2

/** FAST companion lesson (FSI FAST Russian, U.S. Government work), read in the same one-idea-per-page reader. */
@Composable
internal fun V2FastLessonScreen(
    fastNumber: Int,
    onBack: () -> Unit,
    onOpenAudio: () -> Unit = {},
    onListening: (() -> Unit)? = null,
    currentUnit: Int? = null,
    callerUnit: Int = 0,
) {
    val context = LocalContext.current
    val blocks = remember(fastNumber) { readFastLesson(context, fastNumber) }
    val firstPage = remember(blocks, callerUnit) { blocks?.let { fastStartPage(paginateLessonNotes(it), callerUnit) } ?: 0 }
    val store = remember(context) { LessonReadStore(context) }
    LessonReader(
        readerKey = "fast-$fastNumber",
        blocks = blocks,
        headingText = String(),
        screenTitle = "FAST $fastNumber",
        savedPage = { if (callerUnit > 0) store.fastPageFor(fastNumber, callerUnit) ?: firstPage else store.fastPage(fastNumber) },
        onPage = { if (callerUnit > 0) store.setFastPageFor(fastNumber, callerUnit, it) else store.setFastPage(fastNumber, it) },
        onLastPage = { store.markFastRead(fastNumber) },
        audioOwner = 100 + fastNumber,
        onBack = onBack,
        currentUnit = currentUnit,
        // Screens sheet: one audio button, scoped to the unit that opened this lesson; other activities in the finish menu.
        everyPageAction = {
            V2SecondaryButton(when {
                callerUnit == FAST_PREP -> "Play the test prep part"
                callerUnit > 0 -> "Play the Unit $callerUnit part"
                fastNumber == 1 -> "Play the FAST 1 album"
                else -> "Recordings with the text"
            }, onOpenAudio, tag = "v2-notes-fast-audio")
        },
        finishAction = if (fastNumber == 1 || onListening == null) null else {
            { V2SecondaryButton("Listen: FAST conversations", onListening, tag = "v2-notes-listening") }
        },
    )
}

@Composable
private fun LessonReader(
    readerKey: String,
    blocks: List<NoteBlock>?,
    headingText: String,
    screenTitle: String,
    savedPage: () -> Int,
    onPage: (Int) -> Unit,
    onLastPage: () -> Unit,
    audioOwner: Int,
    onBack: () -> Unit,
    firstPageAction: (@Composable () -> Unit)? = null,
    everyPageAction: (@Composable () -> Unit)? = null,
    currentUnit: Int? = null,
    finishAction: (@Composable () -> Unit)? = null,
) {
    val pages = remember(blocks) { blocks?.let { paginateLessonNotes(it) }.orEmpty() }
    val recognition = remember(pages) { recognitionUnits(pages) }
    var page by rememberSaveable(readerKey) {
        mutableIntStateOf(savedPage().coerceIn(0, (pages.size - 1).coerceAtLeast(0)))
    }
    LaunchedEffect(readerKey, page, pages.size) {
        onPage(page)
        // The lesson counts as read once its last page is reached.
        if (pages.isNotEmpty() && page == pages.lastIndex) onLastPage()
    }
    val bank = rememberWordBank()
    val clips = remember(bank) {
        bank.orEmpty().mapNotNull { word -> word.audioPath?.let { lessonWordKey(word.russian) to it } }.toMap()
    }
    val play = rememberWordPlayback(audioOwner)
    val context = LocalContext.current
    // Gap analysis 12/13/2026: a word tapped in a lesson that the learner has not met yet goes to the front of the new
    // words in the word trainer.
    val wordsByClip = remember(bank) { bank.orEmpty().filter { it.audioPath != null }.groupBy { it.audioPath!! } }
    var addedFromPage by remember { mutableIntStateOf(0) }
    val playPath: (String) -> Unit = { path ->
        play(path) {}
        val fresh = wordsByClip[path].orEmpty().filter { WordProgressStore(context).all()[it.id] == null }
        if (fresh.isNotEmpty()) {
            val plan = WordPlanStore(context)
            val before = plan.priority()
            plan.addPriorities(fresh.map { it.id })
            if (plan.priority().size > before.size) {
                addedFromPage += 1
                android.widget.Toast.makeText(context, "Added to your new words", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }
    key(page) {
        V2Scaffold(
            title = screenTitle,
            tab = null,
            onTab = {},
            onBack = onBack,
            footer = if (pages.size > 1) {
                {
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Codex audit M9: a short label that fits at 200% text, with the full name for TalkBack.
                        Box(Modifier.weight(1f)) {
                            V2SecondaryButton("Prev", { page -= 1 }, enabled = page > 0, tag = "v2-notes-previous", description = "Previous page")
                        }
                        Box(Modifier.weight(1f)) {
                            if (page < pages.lastIndex) V2PrimaryButton("Next", { page += 1 }, tag = "v2-notes-next")
                            else V2PrimaryButton("Finish", onBack, tag = "v2-notes-finish")
                        }
                    }
                }
            } else null,
        ) {
            if (page == 0 && headingText.isNotEmpty()) {
                V2LearnerText(headingText, style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading(); testTag = "v2-notes-heading" })
                Spacer(Modifier.height(8.dp))
            }
            if (blocks == null) {
                Text("The written lesson for this unit is still being prepared.")
                return@V2Scaffold
            }
            val current = pages.getOrNull(page) ?: return@V2Scaffold
            if (page == 0) firstPageAction?.invoke()
            Text("Page ${page + 1} of ${pages.size}", style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            V2ProgressLine(page + 1, pages.size, Modifier.padding(top = 4.dp, bottom = 8.dp))
            val selfTest = current.title.contains("self-test", ignoreCase = true)
            // Codex audit H5: before the unit that teaches it, a recognition-only drill shows its answers to read and hear.
            val holdUntil = recognition.getOrNull(page)?.takeIf { currentUnit == null || currentUnit < it }
            if (holdUntil != null) V2Status("Recognize this now. Unit $holdUntil teaches it; practise it aloud in test prep or once " +
                "you reach Unit $holdUntil.")
            current.blocks.forEachIndexed { index, block ->
                if (selfTest && block is NoteBlock.Table) {
                    block.rows.drop(1).forEach { row ->
                        NoteBlockView(NoteBlock.Recall(row.getOrElse(0) { String() }, row.getOrElse(1) { String() }),
                            first = false, clips = clips, play = playPath)
                    }
                } else if (holdUntil != null && block is NoteBlock.Recall) {
                    NoteBlockView(NoteBlock.Say(listOf(block.answer to block.prompt)), first = index == 0, clips = clips, play = playPath)
                } else {
                    NoteBlockView(block, first = index == 0, clips = clips, play = playPath)
                }
            }
            // Audit M9: words on this page that are not met yet, recorded or not, can join the new words in one tap.
            val pageWords = remember(current, bank, addedFromPage) { pageNewWords(current, bank.orEmpty(), WordProgressStore(context).all().keys, WordPlanStore(context).priority()) }
            if (pageWords.isNotEmpty()) {
                V2SecondaryButton("Add ${pageWords.size} new " + (if (pageWords.size == 1) "word" else "words") + " from this page to my words", {
                    val plan = WordPlanStore(context)
                    plan.addPriorities(pageWords.map { it.id })
                    addedFromPage += 1
                    android.widget.Toast.makeText(context, "Added to your new words", android.widget.Toast.LENGTH_SHORT).show()
                }, tag = "v2-notes-add-words")
            }
            everyPageAction?.let {
                Spacer(Modifier.height(12.dp))
                it()
            }
            // Screens sheet: the lesson's activities sit in one finish menu on the last page.
            if (page == pages.lastIndex) finishAction?.let {
                Text("When you finish this lesson:", style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 12.dp).semantics { heading(); testTag = "v2-notes-finish-menu" })
                it()
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

internal fun noteBlockText(block: NoteBlock): String = when (block) {
    is NoteBlock.Heading -> block.text
    is NoteBlock.Paragraph -> block.text
    is NoteBlock.Bullets -> block.items.joinToString(" ")
    is NoteBlock.Table -> block.rows.flatten().joinToString(" ")
    is NoteBlock.Story -> block.lines.joinToString(" ") { it.first }
    is NoteBlock.Say -> block.lines.joinToString(" ") { it.first }
    is NoteBlock.Recall -> block.prompt + " " + block.answer
    is NoteBlock.Phrases -> block.lines.joinToString(" ") { it.first }
}

/** One-word cards whose word appears on the page and that the learner has not met or already queued. */
internal fun pageNewWords(page: NotePage, bank: List<VocabWord>, met: Set<String>, queued: List<String>): List<VocabWord> {
    val tokens = page.blocks.flatMap { b -> wordPattern.findAll(noteBlockText(b)).map { lessonWordKey(it.value) }.toList() }
    val exact = tokens.toSet()
    val onPage = tokens.mapTo(hashSetOf(), ::plainWord)
    val candidates = bank.filter { ' ' !in it.russian && plainWord(it.russian) in onPage }
    // Compare against all senses before removing queued cards. Otherwise a second tap
    // could queue the other meaning of a homograph such as houses and at home.
    val counts = candidates.groupingBy { plainWord(it.russian) }.eachCount()
    val excluded = met + queued
    return candidates.filter { w ->
        w.id !in excluded && (counts[plainWord(w.russian)] == 1 || lessonWordKey(w.russian) in exact)
    }
}

/** Lookup key for tap-to-hear: NFC, lower case, stress marks kept. */
internal fun lessonWordKey(text: String): String =
    java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFC).lowercase()

// Cyrillic letters (\p{IsCyrillic}) and the combining acute stress mark; written as classes, not code points, because
// the source guard forbids Cyrillic code-point escapes in UI code.
private val wordPattern = Regex("[\\p{IsCyrillic}\\p{Mn}]+(?:-[\\p{IsCyrillic}\\p{Mn}]+)*")

/** A Russian line with every word that has a recording underlined and tappable. */
private fun tappableRussian(text: String, clips: Map<String, String>, linkColor: androidx.compose.ui.graphics.Color, play: (String) -> Unit): AnnotatedString =
    buildAnnotatedString {
        var last = 0
        val style = SpanStyle(fontFamily = RussianReadingFont)
        for (match in wordPattern.findAll(text)) {
            withStyle(style) { append(text.substring(last, match.range.first)) }
            val path = clips[lessonWordKey(match.value)]
            if (path != null) {
                withLink(
                    LinkAnnotation.Clickable(
                        tag = path,
                        styles = TextLinkStyles(russianSpeechStyle.copy(color = linkColor,
                            textDecoration = TextDecoration.Underline)),
                        linkInteractionListener = { play(path) },
                    ),
                ) { withStyle(russianSpeechStyle) { append(match.value) } }
            } else {
                withStyle(russianSpeechStyle) { append(match.value) }
            }
            last = match.range.last + 1
        }
        withStyle(style) { append(text.substring(last)) }
    }

@Composable
private fun StoryCard(lines: List<Pair<String, String>>, clips: Map<String, String>, play: (String) -> Unit, say: Boolean) {
    val scheme = MaterialTheme.colorScheme
    var showEnglish by rememberSaveable(lines) { mutableStateOf(false) }
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (say) scheme.secondaryContainer else scheme.primaryContainer,
        contentColor = if (say) scheme.onSecondaryContainer else scheme.onPrimaryContainer,
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                if (say) "Say it aloud" else "Read it first. Tap an underlined word to hear it.",
                style = MaterialTheme.typography.labelLarge,
            )
            Spacer(Modifier.height(8.dp))
            lines.forEach { (russian, english) ->
                Text(
                    tappableRussian(russian, clips, if (say) scheme.secondary else scheme.primary, play),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal),
                    modifier = Modifier.padding(vertical = 4.dp),
                )
                if ((showEnglish || say) && english.isNotEmpty()) {
                    Text(english, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 4.dp))
                }
            }
            if (!say && lines.any { it.second.isNotEmpty() }) {
                TextButton(onClick = { showEnglish = !showEnglish }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(if (showEnglish) "Hide the English" else "Show the English")
                }
            }
        }
    }
}

@Composable
private fun PhraseList(lines: List<Pair<String, String>>, clips: Map<String, String>, play: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        lines.forEachIndexed { index, (russian, english) ->
            if (index > 0) HorizontalDivider(color = scheme.outlineVariant)
            Column(Modifier.padding(vertical = 8.dp)) {
                Text(
                    tappableRussian(russian, clips, scheme.primary, play),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                )
                if (english.isNotEmpty()) {
                    Text(english, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun RecallCard(prompt: String, answer: String) {
    val scheme = MaterialTheme.colorScheme
    var shown by rememberSaveable(prompt, answer) { mutableStateOf(false) }
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = scheme.surface,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(noteInline(prompt), style = MaterialTheme.typography.titleMedium)
            if (shown) {
                Spacer(Modifier.height(6.dp))
                Text(noteInline(answer), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal),
                    color = scheme.tertiary)
            } else {
                Text("Say or write your answer, then check.", style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant)
                TextButton(onClick = { shown = true }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Show the answer") }
            }
        }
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
        is NoteBlock.Story -> StoryCard(block.lines, clips, play, say = false)
        is NoteBlock.Say -> StoryCard(block.lines, clips, play, say = true)
        is NoteBlock.Recall -> RecallCard(block.prompt, block.answer)
        is NoteBlock.Phrases -> PhraseList(block.lines, clips, play)
        is NoteBlock.Paragraph -> Text(noteInline(block.text),
            style = MaterialTheme.typography.bodyLarge.copy(hyphens = androidx.compose.ui.text.style.Hyphens.Auto),
            modifier = Modifier.padding(vertical = 4.dp))
        is NoteBlock.Bullets -> Column(Modifier.padding(start = if (block.nested) 18.dp else 0.dp).padding(vertical = 4.dp)) {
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
            // Codex audit M6: two columns fit the 312 dp reading width of a 360 dp phone without sideways scrolling.
            val cellWidth = when { columns <= 2 -> 150.dp; columns == 3 -> 120.dp; else -> 126.dp }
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
                            val clip = if (rowIndex == 0) null else clips[lessonWordKey(cellHeadword(cell))]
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
