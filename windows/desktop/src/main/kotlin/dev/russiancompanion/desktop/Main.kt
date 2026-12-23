package dev.russiancompanion.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.*
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import dev.russiancompanion.pilot.Agreement
import dev.russiancompanion.pilot.Check
import dev.russiancompanion.pilot.Comparison
import dev.russiancompanion.pilot.Lesson
import dev.russiancompanion.pilot.Page
import dev.russiancompanion.pilot.Prompt
import dev.russiancompanion.pilot.Round
import java.awt.Canvas
import java.awt.Dimension
import java.awt.event.KeyEvent as AwtKey
import kotlin.system.exitProcess

private val ink = Color(0xFF162B40)
private val paper = Color(0xFFF6F6F2)
private val teal = Color(0xFF08695D)
private val muted = Color(0xFF546477)
private val mint = Color(0xFF8BE1CB)
private val pale = Color(0xFFCFDBE5)
private val rust = Color(0xFFA04022)

fun main(args: Array<String>) {
    if (args.contentEquals(arrayOf("--check"))) {
        System.setProperty("java.awt.headless", "true")
        try {
            val prompts = Agreement.load()
            check(prompts.size == 12 && prompts.all { it.check(it.answer) == Check.RIGHT })
            checkWindow(prompts, 750, 490)
            checkWindow(prompts, 1440, 900)
            checkRecallGate(prompts, 750, 490)
            checkRecallGate(prompts, 1440, 900)
            checkMixedRecall(prompts, 750, 490)
            checkMixedRecall(prompts, 1440, 900)
            checkPostRestart(prompts, 750, 490)
            checkPostRestart(prompts, 1440, 900)
            checkKeyboardCoverage(prompts, 750, 490)
            checkKeyboardCoverage(prompts, 1440, 900)
            checkScrollOverflow(prompts, 750, 490, 1.35f)
            checkSpacing(prompts, 750, 490)
            checkSpacing(prompts, 1440, 900)
            checkOverflowFocus(prompts)
            checkPageScrollReset(prompts)
            checkSolvedFocus(prompts, 750, 490)
            checkSolvedFocus(prompts, 1440, 900)
            checkEmptyScores(prompts, 750, 490)
            checkEmptyScores(prompts, 1440, 900)
            checkTabLabels(prompts, 750, 490)
            checkTabLabels(prompts, 1440, 900)
            checkRestartWording(prompts, 750, 490)
            checkRestartWording(prompts, 1440, 900)
            checkHintFocus(prompts, 750, 490)
            checkHintFocus(prompts, 1440, 900)
            checkF08(prompts)
            println("Packaged Unit 7 and keyboard checks passed.")
        } catch (failure: Throwable) {
            failure.printStackTrace()
            exitProcess(1)
        }
        exitProcess(0)
    }
    val prompts = Agreement.load()
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Russian Companion  /  Windows pilot",
            state = rememberWindowState(width = 1010.dp, height = 680.dp),
        ) {
            LaunchedEffect(Unit) { window.minimumSize = Dimension(750, 490) }
            Pilot(prompts)
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun Pilot(prompts: List<Prompt>, clock: () -> Long = System::nanoTime) {
    var lesson by remember(prompts) { mutableStateOf(Lesson(Round.start(prompts))) }
    val comparison = remember(prompts) { Comparison(prompts) }
    val round = lesson.round
    val page = lesson.page
    val choiceKeys = listOf(Key.One, Key.Two, Key.Three, Key.Four)
    var confirmRestart by remember { mutableStateOf(false) }
    var holdResultsFocus by remember { mutableStateOf(true) }
    val studyList = remember(page, round.current) { LazyListState() }
    var holdScroll by remember { mutableStateOf(true) }
    val bringIntoView = remember {
        object : BringIntoViewSpec {
            override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
                if (holdScroll) return 0f
                return super.calculateScrollDistance(offset, size, containerSize)
            }
        }
    }
    fun open(next: Page) {
        confirmRestart = false
        lesson = lesson.open(next, clock())
    }
    fun choose(index: Int) { lesson = lesson.choose(comparison, index) }
    fun beginRecall() {
        confirmRestart = false
        lesson = lesson.beginRecall(clock())
    }
    val keys = remember { FocusRequester() }
    LaunchedEffect(lesson, confirmRestart) {
        if (confirmRestart && (lesson.page != Page.PRACTICE || lesson.round.current != null)) confirmRestart = false
    }
    fun select(card: Prompt) { lesson = lesson.select(card) }
    fun move(dx: Int, dy: Int) {
        val current = lesson.selected ?: prompts.first()
        val index = prompts.indexOf(current).coerceAtLeast(0)
        val row = (index / 4 + dy).coerceIn(0, 2)
        val column = (index % 4 + dx).coerceIn(0, 3)
        select(prompts[row * 4 + column])
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(paper).focusRequester(keys).onPreviewKeyEvent { event ->
        if (event.isAltPressed || event.isCtrlPressed || event.isMetaPressed) return@onPreviewKeyEvent false
        val down = event.type == KeyEventType.KeyDown
        if (event.key == Key.Tab || event.key == Key.DirectionDown || event.key == Key.DirectionUp ||
            event.key == Key.DirectionLeft || event.key == Key.DirectionRight) holdScroll = false
        if (down && (event.key == Key.PageDown || event.key == Key.PageUp)) holdScroll = true
        when {
            confirmRestart && event.key == Key.Escape -> if (down) confirmRestart = false
            confirmRestart -> return@onPreviewKeyEvent false
            event.key == Key.F1 -> if (down) open(Page.LEARN)
            event.key == Key.F2 -> if (down) open(Page.COMPARE)
            event.key == Key.F4 -> if (down) beginRecall()
            event.key == Key.F3 -> if (down) open(Page.PRACTICE)
            event.key == Key.F5 -> if (down) lesson = lesson.revealHint()
            event.key == Key.Escape && page != Page.PRACTICE ->
                if (down) open(if (lesson.started) Page.PRACTICE else Page.LEARN)
            page == Page.COMPARE && event.key in choiceKeys -> if (down) choose(choiceKeys.indexOf(event.key))
            page == Page.LEARN && event.key == Key.DirectionRight -> if (down) move(1, 0)
            page == Page.LEARN && event.key == Key.DirectionLeft -> if (down) move(-1, 0)
            page == Page.LEARN && event.key == Key.DirectionDown -> if (down) move(0, 1)
            page == Page.LEARN && event.key == Key.DirectionUp -> if (down) move(0, -1)
            event.key == Key.PageDown -> if (down) studyList.dispatchRawDelta(480f)
            event.key == Key.PageUp -> if (down) studyList.dispatchRawDelta(-480f)
            else -> return@onPreviewKeyEvent false
        }
        true
    }) {
        val small = maxWidth < 960.dp || maxHeight < 620.dp
        val paneHeight = maxHeight
        Row(Modifier.fillMaxSize()) {
            Column(Modifier.width(if (small) 170.dp else 228.dp).fillMaxHeight().background(ink)
                .verticalScroll(rememberScrollState()).padding(if (small) 14.dp else 24.dp)) {
                Text("Russian\nCompanion", color = Color.White, fontFamily = FontFamily.Serif,
                    fontSize = if (small) 23.sp else 29.sp)
                Spacer(Modifier.height(if (small) 18.dp else 34.dp))
                Text("UNIT 07", color = mint, fontSize = 13.sp, letterSpacing = 1.5.sp)
                Text("Adjective agreement", color = Color.White, fontWeight = FontWeight.Bold,
                    fontSize = if (small) 14.sp else 17.sp)
                Spacer(Modifier.height(14.dp))
                val practice = when {
                    round.current == null -> "Results"
                    lesson.started -> "Resume"
                    else -> "Practice"
                }
                listOf(Page.LEARN to "Learn", Page.COMPARE to "Compare", Page.PRACTICE to practice)
                    .forEachIndexed { index, (target, title) ->
                        val active = target == page
                        Row(Modifier.fillMaxWidth().background(if (active) Color(0xFF2D4960) else ink,
                            RoundedCornerShape(6.dp)).semantics { selected = active }
                            .semantics { contentDescription = "F${index + 1} $title" }
                            .onFocusChanged { if (it.isFocused) holdResultsFocus = false }
                            .button { open(target) }.padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("F${index + 1}", color = mint, fontSize = 14.sp)
                            Spacer(Modifier.width(12.dp))
                            Text(title, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                Spacer(Modifier.height(if (small) 16.dp else 32.dp))
                Box(Modifier.fillMaxWidth().height(4.dp).background(Color(0xFF39536A))) {
                    Box(Modifier.fillMaxWidth(round.attempted.toFloat() / round.total).height(4.dp).background(mint))
                }
                Spacer(Modifier.height(10.dp))
                Text("${round.attempted} of ${round.total} attempted", color = Color.White, fontSize = 14.sp)
                Text("First try right    ${round.firstRight}", color = pale, fontSize = 14.sp)
                Text("Used help    ${round.helped}", color = pale, fontSize = 14.sp)
                if (round.reviewing) Text("Corrected    ${round.repairs}", color = mint, fontSize = 14.sp)
                Spacer(Modifier.height(20.dp))
                Text("Offline  ·  Scores clear on restart or close.", color = pale, fontSize = 13.sp)
            }
            Box(Modifier.weight(1f).height(paneHeight), contentAlignment = Alignment.TopCenter) {
                key(page) {
                    val focus = remember { FocusRequester() }
                    val columnReady = lesson.columnChoice == comparison.items[lesson.guidedIndex].target.category
                    LaunchedEffect(page, round.current, lesson.checked, lesson.guideSolved(comparison), lesson.guidedIndex,
                        columnReady, confirmRestart) {
                        if (!confirmRestart || page != Page.PRACTICE || round.current != null) {
                            var focused = false
                            repeat(8) {
                                if (!focused) {
                                    withFrameNanos { }
                                    focused = runCatching { focus.requestFocus(); true }.getOrDefault(false)
                                }
                            }
                            if (!focused) keys.requestFocus()
                        }
                    }
                    val practiceLabel = when {
                        round.current == null -> "See results"
                        lesson.started -> "Resume practice"
                        else -> "Start practice"
                    }
                    val padding = if (small) 8.dp else 32.dp
                    CompositionLocalProvider(LocalBringIntoViewSpec provides bringIntoView) {
                    LazyColumn(
                        Modifier.widthIn(max = if (page == Page.LEARN) 980.dp else 740.dp)
                            .fillMaxWidth().fillMaxHeight(),
                        state = studyList,
                        contentPadding = PaddingValues(padding),
                        verticalArrangement = Arrangement.spacedBy(if (small) 4.dp else 18.dp),
                    ) {
                        item {
                        Column(
                            Modifier.fillMaxWidth().wrapContentHeight(unbounded = true),
                            verticalArrangement = Arrangement.spacedBy(if (small) 4.dp else 18.dp),
                        ) {
                        when (page) {
                            Page.LEARN -> {
                                Explanation(prompts, lesson.selected ?: prompts.first(), small, ::select)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Action("Compare two forms", Modifier.focusRequester(focus)) { open(Page.COMPARE) }
                                    Action(practiceLabel, secondary = true) { open(Page.PRACTICE) }
                                }
                            }
                            Page.COMPARE -> {
                                Guided(comparison, lesson, small, focus, ::choose) { lesson = lesson.nextGuide(comparison) }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    val solved = lesson.guideSolved(comparison)
                                    Action(practiceLabel, if (solved && lesson.guidedIndex == comparison.items.lastIndex) Modifier.focusRequester(focus) else Modifier) {
                                        open(Page.PRACTICE)
                                    }
                                    Action("Back to rule", secondary = true) { open(Page.LEARN) }
                                }
                            }
                            Page.PRACTICE -> if (round.current == null) {
                                val resultsFocus = remember { FocusRequester() }
                                Title(if (lesson.practice == null) "Round complete" else "Recall complete", small)
                                lesson.practice?.let {
                                    Text("Practice    ${it.firstRight} of ${it.total} right on the first try", color = muted)
                                    Text("Practice help used    ${it.helped}    Practice help right    ${it.helpedRight}", color = muted)
                                    Text(if (it.repairs == 0) "Practice repairs    none" else "Practice repairs    ${it.repairs}", color = muted)
                                }
                                Text(if (lesson.practice == null) "${round.firstRight} of ${round.total} correct on the first try."
                                    else "Recall    ${round.firstRight} of ${round.total} correct on the first try.")
                                if (lesson.practice != null) {
                                    GroupResult("Reserved adjective forms", round.groupScore("Reserved adjective forms"))
                                    GroupResult("Familiar form, new noun", round.groupScore("Familiar form, new noun"))
                                    Text("Masculine and soft transfer examples are still missing.", color = muted, fontSize = 14.sp)
                                }
                                Text((if (lesson.practice == null) "" else "Recall ") +
                                    "Without help    ${scoreText(round.firstRight - round.helpedRight, round.total - round.helped)}" +
                                    "      ·      With help    ${scoreText(round.helpedRight, round.helped)}", color = teal)
                                Text(
                                    if (lesson.practice == null) {
                                        if (round.repairs == 0) "No repeats needed." else "You corrected ${round.repairs} in review."
                                    } else if (round.repairs == 0) "Recall repairs    none"
                                    else "Recall repairs    ${round.repairs}",
                                    color = muted,
                                )
                                if (lesson.practice != null) Text(
                                    if (lesson.openedAfterPractice) "Opened Learn or Compare between practice and recall."
                                    else "Did not open Learn or Compare between practice and recall.",
                                    color = muted,
                                )
                                Text(
                                    when (val practiceElapsed = lesson.elapsedSeconds(lesson.practiceStartedAt, lesson.finishedAt)) {
                                        null -> if (lesson.practiceStartedAt == null) "Practice elapsed time including pauses: not started."
                                        else if (lesson.round.current != null) "Practice elapsed time including pauses: still in progress."
                                        else "Practice elapsed time including pauses: unavailable."
                                        else -> "Practice elapsed time including pauses: $practiceElapsed s."
                                    },
                                    color = muted,
                                )
                                Text(
                                    when {
                                        lesson.recallUsed && lesson.practice == null ->
                                            "Recall already used in this window. Earlier wait and recall times are unavailable."
                                        !lesson.recallUsed -> "Recall not started."
                                        else -> when (val wait = lesson.elapsedSeconds(lesson.finishedAt, lesson.recallStartedAt)) {
                                            null -> "Time between practice and recall start: unavailable."
                                            else -> "Time between practice and recall start: $wait s."
                                        }
                                    },
                                    color = muted,
                                )
                                if (lesson.practice != null) Text(
                                    when (val recallElapsed = lesson.elapsedSeconds(lesson.recallStartedAt, lesson.recallFinishedAt)) {
                                        null -> if (lesson.round.current != null) "Recall elapsed time including pauses: still in progress."
                                        else "Recall elapsed time including pauses: unavailable."
                                        else -> "Recall elapsed time including pauses: $recallElapsed s."
                                    },
                                    color = muted,
                                )
                                var now by remember(lesson.finishedAt) { mutableStateOf(clock()) }
                                val left = lesson.secondsLeft(now)
                                LaunchedEffect(lesson.finishedAt) {
                                    while ((lesson.secondsLeft(now) ?: 0L) > 0L) {
                                        kotlinx.coroutines.delay(1000)
                                        now = clock()
                                    }
                                }
                                LaunchedEffect(left, confirmRestart) {
                                    if (!confirmRestart && left == 0L && holdResultsFocus) focus.requestFocus()
                                }
                                if (left != null) {
                                    Text("Five recall examples after a five-minute break. Keep this window open. " +
                                        "Restarting practice resets the wait.", color = muted)
                                    if (left > 0L) {
                                        Text("Recall in ${left / 60}:${(left % 60).toString().padStart(2, '0')}", color = teal)
                                    } else if (!confirmRestart) {
                                        Action("Start recall   F4", Modifier.focusRequester(focus)) { beginRecall() }
                                    } else {
                                        Action("Start recall   F4") { beginRecall() }
                                    }
                                }
                                if (confirmRestart) {
                                    Text(
                                        if (lesson.practice != null) {
                                            "Restart clears the scores. Recall will not be available again in this window. Cancel keeps this session."
                                        } else {
                                            "Restart clears the scores and the recall wait. Cancel keeps this session."
                                        },
                                        color = rust,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Action("Cancel", Modifier.focusRequester(resultsFocus), secondary = true) {
                                            confirmRestart = false
                                        }
                                        Action("Confirm restart") {
                                            confirmRestart = false
                                            lesson = lesson.restart(prompts, clock())
                                        }
                                    }
                                    LaunchedEffect(confirmRestart) { resultsFocus.requestFocus() }
                                } else {
                                    if (left != 0L) {
                                        Action("Keep results", Modifier.focusRequester(focus), secondary = true,
                                            onFocus = { if (it) holdResultsFocus = true }) {}
                                    }
                                    Action("Shuffle and try again", secondary = true,
                                        onFocus = { if (it) holdResultsFocus = false }) { confirmRestart = true }
                                }
                            } else {
                                Exercise(lesson, prompts, small, focus, { lesson = lesson.edit(it) },
                                    { lesson = lesson.submit(clock()) }, { lesson = lesson.revealHint() })
                            }
                        }
                        }
                        }
                    }
                    }
                }
            }
        }
    }
}

private fun scoreText(right: Int, total: Int) = if (total == 0) "no answers" else "$right of $total"

@Composable
private fun GroupResult(name: String, score: dev.russiancompanion.pilot.GroupScore) {
    if (score.attempted == 0) Text("$name    ${score.total} items    no answers", color = muted, fontSize = 14.sp)
    else Text(
        "$name    ${score.total} items    attempted ${score.attempted}    first try ${score.firstRight}    " +
            "assisted attempts ${score.helped}    assisted correct ${score.helpedRight}    unassisted ${scoreText(score.unassistedRight, score.unassistedAttempted)}    " +
            "corrections ${score.repairs}",
        color = muted, fontSize = 14.sp,
    )
}

@Composable
private fun Title(value: String, small: Boolean) {
    BasicText(
        value,
        modifier = Modifier.semantics { heading() },
        style = TextStyle(color = ink, fontSize = if (small) 27.sp else 36.sp, fontFamily = FontFamily.Serif),
    )
}

@Composable
private fun Form(card: Prompt, small: Boolean) {
    val ending = card.ending
    BasicText(buildAnnotatedString {
        append(card.answer.dropLast(ending.length))
        withStyle(SpanStyle(color = teal, fontWeight = FontWeight.Bold)) { append(ending) }
    }, style = TextStyle(color = ink, fontFamily = FontFamily.Serif, fontSize = if (small) 19.sp else 24.sp))
}

@Composable
private fun Explanation(prompts: List<Prompt>, selected: Prompt, small: Boolean, select: (Prompt) -> Unit) {
    Title("Match the ending to the noun", small)
    Text("Find the column from the noun first, then the row from the dictionary form. " +
        "In this table, новый is hard, молодой is the stressed ending, and синий is soft.", color = muted)
    Text("Selected dictionary form     ${selected.dictionaryForm}      Selected category     ${selected.category}",
        color = muted, fontSize = if (small) 13.sp else 16.sp)
    Text("Selected row     ${selected.pattern}      Selected ending     -${selected.ending}      " +
        "Selected model     ${selected.phrase}", fontSize = if (small) 13.sp else 16.sp)
    val rows = prompts.chunked(4)
    val labelSize = if (small) 13.sp else 15.sp
    Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(10.dp))
        .padding(if (small) 6.dp else 16.dp), verticalArrangement = Arrangement.spacedBy(if (small) 4.dp else 12.dp)) {
        Row {
            for (label in listOf("Pattern") + rows.first().map { it.category }) {
                Box(Modifier.weight(1f)) { Text(label, color = muted, fontSize = labelSize, fontWeight = FontWeight.Bold) }
            }
        }
        for (row in rows) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFDFE7E5)))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    Text(row.first().pattern.substringBefore(" (").replaceFirstChar { it.uppercase() },
                        fontSize = labelSize, fontWeight = FontWeight.Bold)
                }
                for (card in row) {
                    val active = card == selected
                    Column(Modifier.weight(1f).background(if (active) Color(0xFFD9EBE6) else Color.White,
                        RoundedCornerShape(6.dp)).semantics { this.selected = active }
                        .semantics { contentDescription = "Select ${card.phrase}" }
                        .button { select(card) }.padding(if (small) 2.dp else 4.dp)) {
                        Form(card, small)
                        Text(card.noun, color = muted, fontSize = if (small) 14.sp else 17.sp)
                    }
                }
            }
        }
    }
    Text("Arrow keys or click a cell. Hard follows the first row. Stressed endings keep the accent on the ending. " +
        "Soft uses different endings. Spelling rules can still change some vowels; this table shows only the three packaged rows.",
        color = muted, fontSize = if (small) 13.sp else 16.sp)
}

@Composable
private fun Guided(
    guide: Comparison, lesson: Lesson, small: Boolean, focus: FocusRequester,
    choose: (Int) -> Unit, next: () -> Unit,
) {
    val item = guide.items[lesson.guidedIndex]
    val from = item.model
    val to = item.target
    val columnReady = lesson.columnChoice == to.category
    val selected = lesson.choice
    val solved = lesson.guideSolved(guide)
    Text("GUIDED COMPARISON   /   UNSCORED", color = teal, letterSpacing = 1.sp, fontSize = 13.sp)
    Title(if (columnReady) "Choose the matching form" else "Choose the noun column", small)
    Text("Comparison ${lesson.guidedIndex + 1} of ${guide.items.size}. Choose the column, then the same-row form.",
        color = muted)
    Row(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(10.dp)).padding(if (small) 8.dp else 16.dp)) {
        listOf(from, to).forEach { card ->
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    if (card == to && !columnReady) "Noun"
                    else "${card.category} ${if (card.category == "Plural") "plural" else "singular"}",
                    color = muted, fontSize = 14.sp,
                )
                Text(if (card == from) card.phrase else "_____  ${card.noun}", fontFamily = FontFamily.Serif,
                    fontSize = if (small) 20.sp else 30.sp)
            }
        }
    }
    val hint = when {
        !columnReady && lesson.columnChoice == null ->
            "Press 1–4 or choose a column."
        !columnReady ->
            "${lesson.columnChoice} is the wrong column. ${to.noun} is ${to.category.lowercase()}. Try the ${to.category.lowercase()} column."
        selected == null -> "Press 1–4 or choose a form. Stay in the same row and look for the ${to.category.lowercase()} column."
        solved -> "Correct. ${to.phrase}. ${to.noun} is ${to.category.lowercase()}, so use -${to.ending}."
        else -> "${selected.answer} is ${selected.category.lowercase()}. ${to.noun} is ${to.category.lowercase()}. " +
            "Try the ${to.category.lowercase()} form in the same row."
    }
    Text(hint, color = if (solved) teal else if (lesson.columnChoice == null && selected == null) muted else rust)
    if (!columnReady) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            guide.columns.forEachIndexed { index, category ->
                val modifier = if (index == 0) Modifier.focusRequester(focus) else Modifier
                Column(modifier.weight(1f).background(if (lesson.columnChoice == category) Color(0xFFD9EBE6) else Color.White,
                    RoundedCornerShape(8.dp)).semantics { this.selected = lesson.columnChoice == category }
                    .semantics { contentDescription = "Column $category" }
                    .button { choose(index) }.padding(if (small) 6.dp else 10.dp)) {
                    Text("${index + 1}", color = muted, fontSize = 13.sp)
                    Text(category, fontWeight = FontWeight.Bold, fontSize = if (small) 13.sp else 16.sp)
                }
            }
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            guide.row(item).forEachIndexed { index, card ->
                val modifier = if (index == 0 && !solved) Modifier.focusRequester(focus) else Modifier
                Column(modifier.weight(1f).background(if (selected == card) Color(0xFFD9EBE6) else Color.White,
                    RoundedCornerShape(8.dp)).semantics { this.selected = selected == card }
                    .semantics {
                        contentDescription = "Form ${card.answer}"
                        if (solved) disabled()
                    }
                    .button(enabled = !solved) { choose(index) }.padding(if (small) 6.dp else 10.dp)) {
                    Text("${index + 1}", color = muted, fontSize = 13.sp)
                    Form(card, small)
                }
            }
        }
    }
    if (solved && lesson.guidedIndex < guide.items.lastIndex) {
        Action("Next comparison", Modifier.focusRequester(focus), secondary = true, onClick = next)
    }
    if (solved && lesson.guidedIndex == guide.items.lastIndex) {
        Text("The guided set is complete.", color = teal)
    }
    Text("Guided tries    ${lesson.guidedTries}     ·     Separate from the 12 practice questions", color = muted,
        fontSize = 14.sp)
}

@Composable
private fun Exercise(
    lesson: Lesson, prompts: List<Prompt>, small: Boolean, focus: FocusRequester,
    edit: (String) -> Unit, submit: () -> Unit, hint: () -> Unit,
) {
    val card = checkNotNull(lesson.round.current)
    val checked = lesson.checked
    val result = lesson.result
    val draft = lesson.draft
    val stage = when {
        lesson.practice != null && lesson.round.reviewing -> "RECALL   /   TRY AGAIN"
        lesson.practice != null -> "DELAYED RECALL"
        lesson.round.reviewing -> "REVIEW   /   TRY AGAIN"
        else -> "PRACTICE   /   NOMINATIVE"
    }
    Text(if (lesson.withHelp) "$stage   ·   HELP USED" else stage, color = teal,
        letterSpacing = 1.2.sp, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    Title("Complete the phrase", small)
    if (lesson.round.reviewing) Text(
        "${lesson.round.pendingRepair} distinct item${if (lesson.round.pendingRepair == 1) "" else "s"} need repair. " +
            "First-pass misses return until each is corrected.",
        color = muted,
    )
    Text("Type only the adjective. Match the noun’s gender and number. Stress marks are optional.", color = muted)
    Box(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp))) {
        Column(Modifier.padding(if (small) 8.dp else 22.dp), verticalArrangement = Arrangement.spacedBy(if (small) 4.dp else 6.dp)) {
            Text("Dictionary form     ${card.dictionaryForm}", color = muted, fontSize = 18.sp)
            Text("_____  ${card.noun}", fontSize = if (small) 28.sp else 35.sp, color = ink, fontFamily = FontFamily.Serif)
            if (lesson.hintShown) Text("${card.category}  ·  ${card.pattern}", color = teal)
            if (lesson.practice != null) {
                Text(Agreement.recallGroup(card), color = teal)
                Text("Same session  ·  F1 for help", color = teal)
                Text(
                    if (lesson.openedAfterPractice) "Opened Learn or Compare between practice and recall."
                    else "Did not open Learn or Compare between practice and recall.",
                    color = muted, fontSize = 14.sp,
                )
            }
        }
    }
    if (!lesson.checked) Action("Reveal hint   F5", secondary = true) {
        hint()
        focus.requestFocus()
    }
    if (lesson.practice != null && !lesson.checked) Text(
        "Recall hint is assistance. A hinted answer is not independent.",
        color = muted, fontSize = 14.sp,
    )
    Text("Your adjective", fontSize = 14.sp, fontWeight = FontWeight.Bold)
    BasicTextField(
        value = draft, onValueChange = edit,
        singleLine = true, readOnly = checked, cursorBrush = SolidColor(teal),
        textStyle = TextStyle(color = ink, fontSize = 22.sp),
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Your adjective" }
            .background(Color.White, RoundedCornerShape(8.dp))
            .border(1.dp, teal, RoundedCornerShape(8.dp)).padding(if (small) 6.dp else 14.dp)
            .focusRequester(focus).onPreviewKeyEvent { event ->
            if (event.key == Key.Enter || event.key == Key.NumPadEnter) {
                if (event.type == KeyEventType.KeyUp) submit()
                true
            } else false
        },
    )
    val message = when (result) {
        Check.LAYOUT -> "Switch to the Russian keyboard with Windows + Space and try again. No attempt counted."
        Check.FORM, Check.STRESS -> checkNotNull(card.correction(draft, prompts))
        Check.RIGHT -> "Correct.    ${card.phrase}"
        else -> "Windows + Space switches installed keyboard layouts."
    }
    BasicText(
        message,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        style = TextStyle(
            color = when (result) { null -> muted; Check.RIGHT -> teal; else -> rust },
            fontSize = 16.sp,
        ),
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Action(if (checked) "Continue" else "Check answer", enabled = draft.isNotBlank(), onClick = submit)
        Text("Enter", color = muted)
    }
}

@Composable
private fun Text(
    value: String,
    color: Color = ink,
    fontSize: TextUnit = 16.sp,
    fontFamily: FontFamily = FontFamily.SansSerif,
    fontWeight: FontWeight = FontWeight.Normal,
    lineHeight: TextUnit = TextUnit.Unspecified,
    letterSpacing: TextUnit = TextUnit.Unspecified,
) {
    BasicText(value, style = TextStyle(color = color, fontSize = fontSize, fontFamily = fontFamily,
        fontWeight = fontWeight, lineHeight = lineHeight, letterSpacing = letterSpacing))
}

@Composable
private fun Modifier.button(enabled: Boolean = true, onClick: () -> Unit): Modifier {
    var focused by remember { mutableStateOf(false) }
    return onFocusChanged { focused = it.isFocused }
        .border(2.dp, if (focused) Color(0xFFDC8829) else Color.Transparent, RoundedCornerShape(7.dp))
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
}

@Composable
private fun Action(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    secondary: Boolean = false,
    onFocus: ((Boolean) -> Unit)? = null,
    onClick: () -> Unit,
) {
    val fill = if (secondary) Color(0xFFD9EBE6) else if (enabled) teal else muted
    Box(modifier.background(fill, RoundedCornerShape(8.dp))
        .semantics {
            if (!enabled) disabled()
        }
        .onFocusChanged { onFocus?.invoke(it.isFocused) }
        .button(enabled, onClick)
        .padding(horizontal = 18.dp, vertical = 12.dp)) {
        Text(label, color = if (secondary) teal else Color.White, fontWeight = FontWeight.Bold)
    }
}

// Exercise the actual packaged Compose UI without opening a study window. The Windows
// launcher hides stderr, so the exit code also identifies the size and failing step.
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
private fun checkWindow(prompts: List<Prompt>, width: Int, height: Int) {
    var time = 0L
    val scene = ImageComposeScene(width, height, Density(1f)) { Pilot(prompts) { time } }
    val canvas = Canvas()
    var frameClock = 0L
    fun render() { repeat(3) { frameClock += 16_000_000L; scene.render(frameClock).close() } }
    fun tree(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::tree)
    fun nodes() = scene.semanticsOwners.flatMap { tree(it.rootSemanticsNode) }
    fun label(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
    fun visible(text: String) = nodes().any { node ->
        val bounds = node.boundsInRoot
        text in label(node) && bounds.width > 0 && bounds.height > 0 &&
            bounds.left >= 0 && bounds.right <= width && bounds.top >= 0 && bounds.bottom <= height
    }
    fun description(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString("").orEmpty()
    fun focusedLabel(): String {
        val node = nodes().firstOrNull { it.config.getOrNull(SemanticsProperties.Focused) == true } ?: return ""
        return description(node).ifEmpty { label(node) }
    }
    fun field() = nodes().single { it.config.getOrNull(SemanticsActions.SetText) != null }
    fun type(text: String) {
        check(field().config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(text)))
        render()
    }
    fun press(key: Key, code: Int, char: Char = AwtKey.CHAR_UNDEFINED) {
        for (action in listOf(AwtKey.KEY_PRESSED, AwtKey.KEY_RELEASED)) {
            val native = AwtKey(canvas, action, System.currentTimeMillis(), 0, code, char)
            val type = if (action == AwtKey.KEY_PRESSED) KeyEventType.KeyDown else KeyEventType.KeyUp
            scene.sendKeyEvent(KeyEvent(key, type, char.code, nativeEvent = native))
            render()
        }
    }
    fun tabTo(text: String) {
        repeat(40) {
            if (text in focusedLabel()) return
            press(Key.Tab, AwtKey.VK_TAB)
        }
        check(text in focusedLabel())
    }
    fun click(text: String) {
        val node = nodes().first { text in description(it) || text in label(it) }
        check(node.config[SemanticsActions.OnClick].action!!.invoke())
        render()
    }
    fun holdEnter() {
        repeat(3) {
            val native = AwtKey(canvas, AwtKey.KEY_PRESSED, System.currentTimeMillis(), 0, AwtKey.VK_ENTER, '\n')
            scene.sendKeyEvent(KeyEvent(Key.Enter, KeyEventType.KeyDown, '\n'.code, nativeEvent = native))
            render()
        }
        val released = AwtKey(canvas, AwtKey.KEY_RELEASED, System.currentTimeMillis(), 0, AwtKey.VK_ENTER, '\n')
        scene.sendKeyEvent(KeyEvent(Key.Enter, KeyEventType.KeyUp, '\n'.code, nativeEvent = released))
        render()
    }
    fun waitUntil(ok: () -> Boolean) {
        repeat(40) {
            render()
            if (ok()) return
            Thread.sleep(100)
        }
        check(ok())
    }
    fun confirmRestartNow() {
        tabTo("Shuffle and try again")
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("Restart clears the scores and the recall wait") && "Cancel" in focusedLabel())
        tabTo("Confirm restart")
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("Complete the phrase") && visible("0 of 12 attempted"))
    }
    var step = 1
    try {
        render()
        val reserved = Agreement.recall()
        check(reserved.none { visible(it.phrase) })
        check(prompts.all { visible(it.answer) && visible(it.noun) && visible(it.category) })
        check(listOf("Hard", "Stressed ending", "Soft").all(::visible))
        check(visible("Find the column from the noun first"))
        check(visible("0 of 12 attempted") && visible("Compare two forms") && visible("Start practice"))
        check(prompts.all { card -> card.phrase.any { it in '\u0400'..'\u04FF' } && "\u0301" in card.answer })
        for (row in 0..2) {
            for (column in 0..3) {
                if (row + column > 0) {
                    if (column == 0) {
                        press(Key.DirectionDown, AwtKey.VK_DOWN)
                        repeat(3) { press(Key.DirectionLeft, AwtKey.VK_LEFT) }
                    } else press(Key.DirectionRight, AwtKey.VK_RIGHT)
                }
                val card = prompts[row * 4 + column]
                check(visible("Selected dictionary form     ${card.dictionaryForm}") &&
                    visible("Selected category     ${card.category}") &&
                    visible("Selected row     ${card.pattern}") &&
                    visible("Selected ending     -${card.ending}") &&
                    visible("Selected model     ${card.phrase}") &&
                    visible("0 of 12 attempted") && reserved.none { visible(it.phrase) })
            }
        }
        step = 2
        press(Key.F2, AwtKey.VK_F2)
        check(visible("GUIDED COMPARISON") && visible("Comparison 1 of 9"))
        press(Key.One, AwtKey.VK_1, '1')
        check(visible("wrong column") && visible("feminine"))
        step = 3
        press(Key.Two, AwtKey.VK_2, '2')
        check(visible("Choose the matching form"))
        press(Key.One, AwtKey.VK_1, '1')
        check(visible("Try the feminine form"))
        press(Key.Two, AwtKey.VK_2, '2')
        check(visible("Correct.") && visible("0 of 12 attempted"))
        check(nodes().any { "Form " in (it.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString("") ?: "") })
        press(Key.Tab, AwtKey.VK_TAB)
        check(visible("Correct."))
        step = 4
        press(Key.F3, AwtKey.VK_F3)
        check(visible("Complete the phrase") && !visible("HELP USED"))
        fun currentCard(): Prompt {
            val labels = nodes().map(::label)
            return prompts.single { "_____  ${it.noun}" in labels && "Dictionary form     ${it.dictionaryForm}" in labels }
        }
        fun finishPractice() {
            repeat(24) {
                if (visible("Round complete") || visible("Recall in")) return
                type(currentCard().answer)
                press(Key.Enter, AwtKey.VK_ENTER, '\n')
                press(Key.Enter, AwtKey.VK_ENTER, '\n')
            }
            check(visible("Round complete") || visible("Recall in"))
        }
        fun finishPracticeMiss() {
            val miss = currentCard()
            val wrong = prompts.first { it.pattern == miss.pattern && it != miss }
            type(wrong.answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            repeat(11) {
                type(currentCard().answer)
                press(Key.Enter, AwtKey.VK_ENTER, '\n')
                press(Key.Enter, AwtKey.VK_ENTER, '\n')
            }
            type(miss.answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            check(visible("Round complete") && visible("First try right    11"))
        }
        val first = currentCard()
        check(!visible("${first.category}  ·  ${first.pattern}") && visible("Reveal hint"))
        if (first.answer != first.dictionaryForm) check(!visible(first.answer))
        press(Key.F5, AwtKey.VK_F5)
        check(visible("${first.category}  ·  ${first.pattern}") && visible("HELP USED"))
        if (first.answer != first.dictionaryForm) check(!visible(first.answer))
        val card = currentCard()
        type("x" + card.answer)
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("No attempt counted"))
        step = 5
        type(card.answer)
        press(Key.F1, AwtKey.VK_F1)
        check(visible("Match the ending"))
        press(Key.Escape, AwtKey.VK_ESCAPE)
        check(visible("HELP USED") && field().config[SemanticsProperties.EditableText].text == card.answer)
        step = 6
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("Correct.") && visible("Continue"))
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("1 of 12 attempted") && visible("Used help    1") && !visible("HELP USED"))
        step = 7
        val next = currentCard()
        val wrong = prompts.first { it.pattern == next.pattern && it != next }
        type(wrong.answer)
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(
            (if (wrong.answer == next.dictionaryForm) visible("You entered the dictionary form.")
            else visible("${wrong.answer} is ${wrong.category.lowercase()}")) &&
            visible("use -${next.ending}") && visible(next.phrase) && visible("Continue") &&
            visible(next.category.lowercase()) &&
            nodes().any { it.config.getOrNull(SemanticsProperties.EditableText)?.text == wrong.answer })
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("2 of 12 attempted") && visible("First try right    1"))
        step = 8
        repeat(11) {
            type(currentCard().answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        check(visible("Recall in 5:00") && visible("12 of 12 attempted") && visible("First try right    11") &&
            visible("Corrected    1"))
        check("Keep results" in focusedLabel() && "Shuffle and try again" !in focusedLabel())
        holdEnter()
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("Round complete") && visible("12 of 12 attempted") && visible("First try right    11") &&
            visible("Used help    1") && visible("Corrected    1") && visible("Recall in 5:00") &&
            "Keep results" in focusedLabel())
        time = 299_999_999_999L
        press(Key.F4, AwtKey.VK_F4)
        check(visible("Round complete") && visible("12 of 12 attempted") && visible("First try right    11") &&
            !visible("DELAYED RECALL"))
        time = 0L
        tabTo("Shuffle and try again")
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("Restart clears the scores and the recall wait") && "Cancel" in focusedLabel())
        holdEnter()
        check(visible("Round complete") && visible("12 of 12 attempted") && visible("Corrected    1") &&
            !visible("Restart clears the scores"))
        tabTo("Shuffle and try again")
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        click("F1 Learn")
        check(visible("Match the ending") && !visible("Restart clears the scores"))
        press(Key.F2, AwtKey.VK_F2)
        check(visible("GUIDED COMPARISON"))
        press(Key.Two, AwtKey.VK_2, '2')
        check(visible("Choose the matching form") || visible("wrong column") || visible("Correct."))
        press(Key.F3, AwtKey.VK_F3)
        check(visible("Round complete") && visible("12 of 12 attempted") && visible("Recall in 5:00"))
        tabTo("Shuffle and try again")
        time = 300_000_000_000L
        waitUntil { visible("Start recall") }
        check("Shuffle and try again" in focusedLabel() && "Start recall" !in focusedLabel())
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("Restart clears the scores and the recall wait") && !visible("DELAYED RECALL"))
        press(Key.Escape, AwtKey.VK_ESCAPE)
        check(visible("Round complete") && visible("First try right    11") && !visible("DELAYED RECALL"))
        time = 0L
        confirmRestartNow()
        finishPractice()
        check(visible("Round complete") && visible("12 of 12 attempted") && visible("Recall in 5:00"))
        press(Key.F1, AwtKey.VK_F1)
        press(Key.F3, AwtKey.VK_F3)
        check(visible("Round complete") && visible("Recall in 5:00"))
        time = 300_000_000_000L
        waitUntil { visible("Start recall") && "Start recall" in focusedLabel() }
        check(visible("Round complete") && visible("12 of 12 attempted") && !visible("Keep results"))
        tabTo("Shuffle and try again")
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("Restart clears the scores and the recall wait") && "Cancel" in focusedLabel())
        press(Key.Escape, AwtKey.VK_ESCAPE)
        check(visible("Start recall") && visible("12 of 12 attempted") && !visible("Confirm restart"))
        confirmRestartNow()
        finishPractice()
        check(visible("Round complete") && visible("12 of 12 attempted") && visible("Recall in 5:00"))
        tabTo("F1 Learn")
        time += 300_000_000_000L
        waitUntil { visible("Start recall") }
        check("F1 Learn" in focusedLabel() && "Start recall" !in focusedLabel())
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("Match the ending") && !visible("DELAYED RECALL"))
        press(Key.F3, AwtKey.VK_F3)
        check(visible("Round complete") && visible("Start recall"))
        confirmRestartNow()
        finishPracticeMiss()
        check(visible("Round complete") && visible("First try right    11") && visible("Recall in 5:00"))
        press(Key.F1, AwtKey.VK_F1)
        press(Key.F3, AwtKey.VK_F3)
        time += 300_000_000_000L
        waitUntil { visible("Start recall") && "Start recall" in focusedLabel() }
        tabTo("Shuffle and try again")
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        click("Start recall")
        check(visible("DELAYED RECALL") && visible("0 of 5 attempted") && !visible("Restart clears the scores"))
        press(Key.F1, AwtKey.VK_F1)
        check(visible("Match the ending"))
        press(Key.F3, AwtKey.VK_F3)
        press(Key.F5, AwtKey.VK_F5)
        check(visible("HELP USED") && visible("DELAYED RECALL"))
        press(Key.F3, AwtKey.VK_F3)
        step = 9
        check(visible("DELAYED RECALL") && visible("0 of 5 attempted") &&
            visible("Opened Learn or Compare between practice and recall.") &&
            !visible("Restart clears the scores"))
        val seen = mutableSetOf<Prompt>()
        repeat(5) {
            val item = reserved.single { visible("_____  ${it.noun}") }
            check(seen.add(item) && visible(Agreement.recallGroup(item)))
            if (item.answer != item.dictionaryForm) check(!visible(item.answer))
            type(item.answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            check(visible("Correct."))
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        check(visible("Recall complete") && visible("Practice    11 of 12") && visible("5 of 5 correct") &&
            visible("Opened Learn or Compare between practice and recall.") && visible("Without help") &&
            !visible("Restart clears the scores"))
        check("Keep results" in focusedLabel() && "Shuffle and try again" !in focusedLabel())
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("Recall complete") && visible("5 of 5 correct") && visible("Practice    11 of 12"))
        tabTo("Shuffle and try again")
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("Recall will not be available again in this window") && "Cancel" in focusedLabel())
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("Recall complete") && visible("5 of 5 correct") && !visible("Restart clears the scores"))
        tabTo("Shuffle and try again")
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("Recall will not be available again in this window") && "Cancel" in focusedLabel())
        press(Key.Escape, AwtKey.VK_ESCAPE)
        check(visible("Recall complete") && visible("5 of 5 correct") && !visible("Confirm restart"))
        tabTo("Shuffle and try again")
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        tabTo("Confirm restart")
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("Complete the phrase") && visible("0 of 12 attempted") && !visible("Recall complete"))
    } catch (failure: Throwable) {
        failure.printStackTrace()
        exitProcess((if (width == 750) 10 else 20) + step)
    } finally {
        scene.close()
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
private fun checkRecallGate(prompts: List<Prompt>, width: Int, height: Int) {
    var time = 0L
    val scene = ImageComposeScene(width, height, Density(1f)) { Pilot(prompts) { time } }
    val canvas = Canvas()
    var frameClock = 0L
    fun render() { repeat(3) { frameClock += 16_000_000L; scene.render(frameClock).close() } }
    fun tree(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::tree)
    fun nodes() = scene.semanticsOwners.flatMap { tree(it.rootSemanticsNode) }
    fun label(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
    fun visible(text: String) = nodes().any { text in label(it) }
    fun field() = nodes().single { it.config.getOrNull(SemanticsActions.SetText) != null }
    fun type(text: String) {
        check(field().config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(text)))
        render()
    }
    fun press(key: Key, code: Int, char: Char = AwtKey.CHAR_UNDEFINED) {
        for (action in listOf(AwtKey.KEY_PRESSED, AwtKey.KEY_RELEASED)) {
            val native = AwtKey(canvas, action, System.currentTimeMillis(), 0, code, char)
            val type = if (action == AwtKey.KEY_PRESSED) KeyEventType.KeyDown else KeyEventType.KeyUp
            scene.sendKeyEvent(KeyEvent(key, type, char.code, nativeEvent = native))
            render()
        }
    }
    try {
        render()
        press(Key.F3, AwtKey.VK_F3)
        repeat(12) {
            val labels = nodes().map(::label)
            val card = prompts.single { "_____  ${it.noun}" in labels && "Dictionary form     ${it.dictionaryForm}" in labels }
            type(card.answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        check(visible("Round complete"))
        time = 299_999_999_999L
        press(Key.F4, AwtKey.VK_F4)
        check(visible("Round complete") && !visible("DELAYED RECALL"))
        time = 300_000_000_000L
        press(Key.F4, AwtKey.VK_F4)
        check(visible("DELAYED RECALL") && visible("0 of 5 attempted"))
    } catch (failure: Throwable) {
        failure.printStackTrace()
        exitProcess(if (width == 750) 40 else 50)
    } finally {
        scene.close()
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
private fun checkMixedRecall(prompts: List<Prompt>, width: Int, height: Int) {
    var time = 0L
    val scene = ImageComposeScene(width, height, Density(1f)) { Pilot(prompts) { time } }
    val canvas = Canvas()
    var frameClock = 0L
    fun render() { repeat(3) { frameClock += 16_000_000L; scene.render(frameClock).close() } }
    fun tree(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::tree)
    fun nodes() = scene.semanticsOwners.flatMap { tree(it.rootSemanticsNode) }
    fun label(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
    fun visible(text: String) = nodes().any { text in label(it) }
    fun field() = nodes().single { it.config.getOrNull(SemanticsActions.SetText) != null }
    fun type(text: String) {
        check(field().config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(text)))
        render()
    }
    fun press(key: Key, code: Int, char: Char = AwtKey.CHAR_UNDEFINED) {
        for (action in listOf(AwtKey.KEY_PRESSED, AwtKey.KEY_RELEASED)) {
            val native = AwtKey(canvas, action, System.currentTimeMillis(), 0, code, char)
            val type = if (action == AwtKey.KEY_PRESSED) KeyEventType.KeyDown else KeyEventType.KeyUp
            scene.sendKeyEvent(KeyEvent(key, type, char.code, nativeEvent = native))
            render()
        }
    }
    fun current(): Prompt {
        val labels = nodes().map(::label)
        return (prompts + Agreement.recall()).single {
            "_____  ${it.noun}" in labels && "Dictionary form     ${it.dictionaryForm}" in labels
        }
    }
    try {
        render()
        press(Key.F3, AwtKey.VK_F3)
        repeat(12) {
            type(current().answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        time = 300_000_000_000L
        press(Key.F4, AwtKey.VK_F4)
        check(visible("DELAYED RECALL") && visible("Recall hint is assistance"))
        var reservedAssistedCorrect = false
        var reservedWrong = false
        var familiarUnassisted = false
        var familiarAssistedWrong = false
        var guard = 0
        while (!visible("Recall complete") && guard++ < 20) {
            val item = current()
            val group = Agreement.recallGroup(item)
            val reviewing = visible("TRY AGAIN")
            when {
                !reviewing && group == "Reserved adjective forms" && !reservedAssistedCorrect -> {
                    press(Key.F5, AwtKey.VK_F5)
                    check(visible("HELP USED") && visible("Recall hint is assistance"))
                    type(item.answer)
                    reservedAssistedCorrect = true
                }
                !reviewing && group == "Reserved adjective forms" && !reservedWrong -> {
                    type(item.answer.repeat(2))
                    reservedWrong = true
                }
                !reviewing && group == "Familiar form, new noun" && !familiarUnassisted -> {
                    type(item.answer)
                    familiarUnassisted = true
                }
                !reviewing && group == "Familiar form, new noun" && !familiarAssistedWrong -> {
                    press(Key.F1, AwtKey.VK_F1)
                    press(Key.F3, AwtKey.VK_F3)
                    check(visible("HELP USED"))
                    type(item.answer.repeat(2))
                    familiarAssistedWrong = true
                }
                else -> type(item.answer)
            }
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        check(visible("Recall complete"))
        check(visible("Reserved adjective forms    3 items    attempted 3    first try 2    assisted attempts 1    assisted correct 1    unassisted 1 of 2    corrections 1"))
        check(visible("Familiar form, new noun    2 items    attempted 2    first try 1    assisted attempts 1    assisted correct 0    unassisted 1 of 1    corrections 1"))
        check(reservedAssistedCorrect && reservedWrong && familiarUnassisted && familiarAssistedWrong)
    } catch (failure: Throwable) {
        failure.printStackTrace()
        exitProcess(if (width == 750) 60 else 70)
    } finally {
        scene.close()
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
private fun checkPostRestart(prompts: List<Prompt>, width: Int, height: Int) {
    var time = 0L
    val scene = ImageComposeScene(width, height, Density(1f)) { Pilot(prompts) { time } }
    val canvas = Canvas()
    var frameClock = 0L
    fun render() { repeat(3) { frameClock += 16_000_000L; scene.render(frameClock).close() } }
    fun tree(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::tree)
    fun nodes() = scene.semanticsOwners.flatMap { tree(it.rootSemanticsNode) }
    fun label(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
    fun visible(text: String) = nodes().any { node ->
        val bounds = node.boundsInRoot
        text in label(node) && bounds.width > 0 && bounds.height > 0 &&
            bounds.left >= 0 && bounds.right <= width && bounds.top >= 0 && bounds.bottom <= height
    }
    fun present(text: String) = nodes().any { text in label(it) }
    fun description(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString("").orEmpty()
    fun focusedLabel(): String {
        val node = nodes().firstOrNull { it.config.getOrNull(SemanticsProperties.Focused) == true } ?: return ""
        return description(node).ifEmpty { label(node) }
    }
    fun field() = nodes().single { it.config.getOrNull(SemanticsActions.SetText) != null }
    fun type(text: String) {
        check(field().config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(text)))
        render()
    }
    fun press(key: Key, code: Int, char: Char = AwtKey.CHAR_UNDEFINED) {
        for (action in listOf(AwtKey.KEY_PRESSED, AwtKey.KEY_RELEASED)) {
            val native = AwtKey(canvas, action, System.currentTimeMillis(), 0, code, char)
            val type = if (action == AwtKey.KEY_PRESSED) KeyEventType.KeyDown else KeyEventType.KeyUp
            scene.sendKeyEvent(KeyEvent(key, type, char.code, nativeEvent = native))
            render()
        }
    }
    fun tabTo(text: String) {
        repeat(40) {
            if (text in focusedLabel()) return
            press(Key.Tab, AwtKey.VK_TAB)
        }
        check(text in focusedLabel())
    }
    fun current(): Prompt {
        val labels = nodes().map(::label)
        return (prompts + Agreement.recall()).single {
            "_____  ${it.noun}" in labels && "Dictionary form     ${it.dictionaryForm}" in labels
        }
    }
    fun finishPractice(miss: Boolean = false) {
        if (miss) {
            val card = current()
            val wrong = prompts.first { it.pattern == card.pattern && it != card }
            type(wrong.answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        repeat(24) {
            if (visible("Round complete") || visible("Recall complete") || visible("Recall in")) return
            type(current().answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        check(visible("Round complete") || visible("Recall complete") || visible("Recall in"))
    }
    fun confirmRestartNow() {
        tabTo("Shuffle and try again")
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(present("Recall will not be available again in this window") && "Cancel" in focusedLabel())
        tabTo("Confirm restart")
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(visible("Complete the phrase") && visible("0 of 12 attempted"))
    }
    try {
        render()
        press(Key.F3, AwtKey.VK_F3)
        finishPractice()
        check(visible("Round complete") && visible("Practice elapsed time including pauses: 0 s.") &&
            visible("Recall not started.") && !present("still in progress") &&
            !present("Time between practice and recall start: 0 s."))
        time = 300_000_000_000L
        press(Key.F4, AwtKey.VK_F4)
        check(visible("DELAYED RECALL"))
        time = 304_000_000_000L
        repeat(5) {
            type(current().answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        check(visible("Recall complete") && visible("Practice elapsed time including pauses: 0 s.") &&
            visible("Time between practice and recall start: 300 s.") &&
            visible("Recall elapsed time including pauses: 4 s.") && !present("still in progress"))
        time = 400_000_000_000L
        confirmRestartNow()
        time = 412_000_000_000L
        finishPractice(miss = true)
        check(visible("Round complete") && visible("First try right    11") && visible("Corrected    1") &&
            visible("Practice elapsed time including pauses: 12 s.") &&
            visible("Recall already used in this window. Earlier wait and recall times are unavailable.") &&
            !present("still in progress") && !present("Time between practice and recall start: 0 s.") &&
            !present("Time between practice and recall start: 300 s.") &&
            !present("Recall elapsed time including pauses: 4 s.") &&
            !present("Start recall") && !present("DELAYED RECALL"))
        press(Key.F4, AwtKey.VK_F4)
        check(visible("Round complete") && visible("12 of 12 attempted") && visible("First try right    11") &&
            visible("Corrected    1") && visible("Practice elapsed time including pauses: 12 s.") &&
            visible("Recall already used in this window. Earlier wait and recall times are unavailable.") &&
            !present("DELAYED RECALL") && !present("Start recall"))
    } catch (failure: Throwable) {
        failure.printStackTrace()
        exitProcess(if (width == 750) 80 else 90)
    } finally {
        scene.close()
    }
}


@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
private fun checkKeyboardCoverage(prompts: List<Prompt>, width: Int, height: Int) {
    var time = 0L
    val scene = ImageComposeScene(width, height, Density(1f)) { Pilot(prompts) { time } }
    val canvas = Canvas()
    var frameClock = 0L
    fun render() { repeat(3) { frameClock += 16_000_000L; scene.render(frameClock).close() } }
    fun tree(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::tree)
    fun nodes() = scene.semanticsOwners.flatMap { tree(it.rootSemanticsNode) }
    fun label(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
    fun description(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString("").orEmpty()
    fun visible(text: String) = nodes().any { node ->
        val bounds = node.boundsInRoot
        text in label(node) && bounds.width > 0 && bounds.height > 0 &&
            bounds.left >= 0 && bounds.right <= width && bounds.top >= 0 && bounds.bottom <= height
    }
    fun present(text: String) = nodes().any { text in label(it) || text in description(it) }
    fun node(text: String) = nodes().first { text in description(it) || text in label(it) }
    fun focusedLabel(): String {
        val focused = nodes().firstOrNull { it.config.getOrNull(SemanticsProperties.Focused) == true } ?: return ""
        return description(focused).ifEmpty { label(focused) }
    }
    fun selected(text: String) = node(text).config.getOrNull(SemanticsProperties.Selected) == true
    fun disabled(text: String) = node(text).config.getOrNull(SemanticsProperties.Disabled) != null
    fun bounds(text: String) = node(text).boundsInRoot
    fun fullyVisible(text: String): Boolean {
        val box = bounds(text)
        return box.width > 0 && box.height > 0 && box.left >= 0 && box.right <= width &&
            box.top >= 0 && box.bottom <= height
    }
    fun field() = nodes().single { it.config.getOrNull(SemanticsActions.SetText) != null }
    fun type(text: String) {
        check(field().config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(text)))
        render()
    }
    fun press(key: Key, code: Int, char: Char = AwtKey.CHAR_UNDEFINED, shift: Boolean = false) {
        val mods = if (shift) AwtKey.SHIFT_DOWN_MASK else 0
        for (action in listOf(AwtKey.KEY_PRESSED, AwtKey.KEY_RELEASED)) {
            val native = AwtKey(canvas, action, System.currentTimeMillis(), mods, code, char)
            val type = if (action == AwtKey.KEY_PRESSED) KeyEventType.KeyDown else KeyEventType.KeyUp
            scene.sendKeyEvent(KeyEvent(key, type, char.code, isShiftPressed = shift, nativeEvent = native))
            render()
        }
    }
    fun tab(shift: Boolean = false) = press(Key.Tab, AwtKey.VK_TAB, shift = shift)
    fun tabTo(text: String, shift: Boolean = false) {
        repeat(40) {
            if (text in focusedLabel()) return
            tab(shift)
        }
        check(text in focusedLabel()) { "focus ${focusedLabel()} missing $text" }
    }
    fun enter() = press(Key.Enter, AwtKey.VK_ENTER, '\n')
    fun current(): Prompt {
        val labels = nodes().map(::label)
        return (prompts + Agreement.recall()).single {
            "_____  ${it.noun}" in labels && "Dictionary form     ${it.dictionaryForm}" in labels
        }
    }
    fun wheel(delta: Float) {
        scene.sendPointerEvent(
            eventType = PointerEventType.Scroll,
            position = Offset(width * 0.62f, height * 0.55f),
            scrollDelta = Offset(0f, delta),
        )
        render()
    }
    fun overlaps(a: String, b: String): Boolean {
        val first = bounds(a)
        val second = bounds(b)
        return first.left < second.right && first.right > second.left &&
            first.top < second.bottom && first.bottom > second.top
    }
    try {
        render()
        fun overflowLabels() = nodes().mapNotNull { node ->
            val text = label(node).ifEmpty { description(node) }
            val box = node.boundsInRoot
            if (text.isBlank() || box.height <= 0f) null
            else if (box.bottom > height + 0.5f || box.top < -0.5f || box.right > width + 0.5f) text.take(40) else null
        }
        check(overflowLabels().isEmpty()) { "learn overflow ${overflowLabels()}" }
        check(visible("Match the ending") && selected("F1 Learn") && selected("Select ${prompts.first().phrase}"))
        check("Compare two forms" in focusedLabel())
        press(Key.F2, AwtKey.VK_F2)
        check(visible("GUIDED COMPARISON"))
        press(Key.F1, AwtKey.VK_F1)
        check(visible("Match the ending"))
        tabTo("Start practice")
        press(Key.DirectionRight, AwtKey.VK_RIGHT)
        check(selected("Select ${prompts[1].phrase}") && "Start practice" in focusedLabel()) {
            "arrow selection moved focus to ${focusedLabel()}"
        }
        tabTo("Select ${prompts[2].phrase}")
        enter()
        check(selected("Select ${prompts[2].phrase}") && "Select ${prompts[2].phrase}" in focusedLabel()) {
            "cell Enter moved focus to ${focusedLabel()}"
        }
        tabTo("Select ${prompts[0].phrase}")
        enter()
        check(selected("Select ${prompts[0].phrase}"))
        tabTo("Start practice")
        tab(shift = true)
        check("Compare two forms" in focusedLabel())
        enter()
        check(visible("GUIDED COMPARISON") && selected("F2 Compare") && "Column Masculine" in focusedLabel())
        tab()
        check("Column Feminine" in focusedLabel())
        tab(shift = true)
        check("Column Masculine" in focusedLabel())
        tabTo("Column Neuter")
        enter()
        check(visible("wrong column") && selected("Column Neuter") && "Column Neuter" in focusedLabel()) {
            "wrong column moved focus to ${focusedLabel()}"
        }
        press(Key.One, AwtKey.VK_1, '1')
        check(visible("wrong column") && selected("Column Masculine") && !selected("Column Feminine"))
        press(Key.Two, AwtKey.VK_2, '2')
        check(visible("Choose the matching form") && "Form" in focusedLabel())
        val guide = Comparison(prompts)
        val target = guide.target
        val wrongForm = guide.row(guide.items.first()).first { it != target }
        press(Key.One, AwtKey.VK_1, '1')
        check(selected("Form ${wrongForm.answer}") || selected("Form ${guide.model.answer}"))
        val rightIndex = guide.row(guide.items.first()).indexOf(target)
        press(listOf(Key.One, Key.Two, Key.Three, Key.Four)[rightIndex],
            listOf(AwtKey.VK_1, AwtKey.VK_2, AwtKey.VK_3, AwtKey.VK_4)[rightIndex], ('1'.code + rightIndex).toChar())
        check(visible("Correct.") && selected("Form ${target.answer}") && disabled("Form ${target.answer}"))
        val triesBefore = nodes().map(::label).first { it.startsWith("Guided tries") }
        nodes().first { "Form ${target.answer}" in description(it) }
            .config.getOrNull(SemanticsActions.OnClick)?.action?.invoke()
        render()
        check(nodes().map(::label).any { it == triesBefore } && visible("Correct."))
        tabTo("Next comparison")
        check(fullyVisible("Next comparison") && "Next comparison" in focusedLabel())
        enter()
        check(visible("Comparison 2 of 9") && "Column Masculine" in focusedLabel())
        press(Key.F3, AwtKey.VK_F3)
        check(visible("Complete the phrase") && "Your adjective" in focusedLabel())
        check(disabled("Check answer") && visible("0 of 12 attempted"))
        enter()
        check(visible("0 of 12 attempted") && visible("Complete the phrase"))
        nodes().first { "Check answer" in description(it) || "Check answer" in label(it) }.config.getOrNull(SemanticsActions.OnClick)?.action?.invoke()
        render()
        check(visible("0 of 12 attempted"))
        val first = current()
        press(Key.F5, AwtKey.VK_F5)
        check(visible("HELP USED") && visible("${first.category}  ·  ${first.pattern}"))
        type("x" + first.answer)
        enter()
        check(visible("No attempt counted") && visible("0 of 12 attempted"))
        type(first.answer)
        check(!disabled("Check answer"))
        tabTo("Check answer")
        check(fullyVisible("Check answer"))
        enter()
        check(visible("Correct.") && visible("Continue"))
        tabTo("Continue")
        enter()
        check(visible("1 of 12 attempted") && visible("Used help    1"))
        press(Key.F1, AwtKey.VK_F1)
        check(visible("Match the ending"))
        press(Key.DirectionRight, AwtKey.VK_RIGHT)
        check(selected("Select ${prompts[1].phrase}") && !selected("Select ${prompts[0].phrase}"))
        check(visible("Selected model     ${prompts[1].phrase}"))
        press(Key.F3, AwtKey.VK_F3)
        check(visible("HELP USED") && field().config[SemanticsProperties.EditableText].text.isEmpty())
        val second = current()
        val wrong = prompts.first { it.pattern == second.pattern && it != second }
        type(wrong.answer)
        enter()
        check(visible(second.phrase) && visible("Continue") && visible("1 of 12 attempted"))
        if (overflowLabels().isNotEmpty() || !fullyVisible("Continue")) {
            val continueTop = bounds("Continue").top
            wheel(140f)
            check(bounds("Continue").top != continueTop || fullyVisible("Continue"))
            wheel(-140f)
            check(fullyVisible("Continue") || overflowLabels().isEmpty() || bounds("Continue").top == continueTop)
        } else {
            check(overflowLabels().isEmpty() && fullyVisible("Continue") && fullyVisible(second.phrase))
        }
        enter()
        check(visible("2 of 12 attempted"))
        repeat(10) {
            type(current().answer)
            enter()
            enter()
        }
        check(visible("TRY AGAIN") && visible("Corrected    0"))
        type(current().answer)
        enter()
        enter()
        check(visible("Round complete") && visible("Recall in 5:00") && "Keep results" in focusedLabel())
        tab()
        check("Shuffle and try again" in focusedLabel())
        tab(shift = true)
        check("Keep results" in focusedLabel())
        enter()
        check(visible("Round complete") && visible("12 of 12 attempted") && visible("Recall in 5:00"))
        press(Key.F4, AwtKey.VK_F4)
        check(visible("Round complete") && !visible("DELAYED RECALL") && visible("12 of 12 attempted"))
        time = 300_000_000_000L
        repeat(25) { render(); Thread.sleep(40) }
        check(visible("Start recall") && "Start recall" in focusedLabel())
        tab()
        check("Shuffle and try again" in focusedLabel())
        tab(shift = true)
        check("Start recall" in focusedLabel())
        enter()
        check(visible("DELAYED RECALL") && visible("0 of 5 attempted") && "Your adjective" in focusedLabel())
        val recallItem = current()
        type(recallItem.answer)
        val checkTopBefore = if (present("Check answer")) bounds("Check answer").top else -1f
        val fieldTopBefore = bounds("Your adjective").top
        val hintTopBefore = bounds("Reveal hint").top
        val overflowed = !fullyVisible("Check answer") || bounds("Check answer").height <= 0f
        if (overflowed || height <= 490) {
            wheel(160f)
            val moved = bounds("Your adjective").top != fieldTopBefore || bounds("Reveal hint").top != hintTopBefore ||
                (present("Check answer") && bounds("Check answer").top != checkTopBefore) ||
                fullyVisible("Check answer")
            check(moved) { "wheel scroll did not move recall content" }
            wheel(-160f)
            check(bounds("Reveal hint").top == hintTopBefore || bounds("Your adjective").top == fieldTopBefore ||
                fullyVisible("Check answer"))
            tabTo("Check answer")
            if (!fullyVisible("Check answer")) {
                wheel(200f)
            }
            check(fullyVisible("Check answer")) { "Check answer stayed offscreen after keyboard focus" }
        } else {
            check(fullyVisible("Check answer") && fullyVisible("Reveal hint") && fullyVisible("Your adjective"))
        }
        tabTo("Check answer")
        enter()
        check(visible("Correct."))
        enter()
        repeat(4) {
            type(current().answer)
            enter()
            enter()
        }
        check(visible("Recall complete") && visible("Reserved adjective forms") &&
            visible("Familiar form, new noun") && "Keep results" in focusedLabel())
        if (!fullyVisible("Shuffle and try again") || !fullyVisible("Reserved adjective forms")) {
            wheel(160f)
            check(fullyVisible("Shuffle and try again") || fullyVisible("Reserved adjective forms"))
            wheel(-160f)
        } else {
            check(fullyVisible("Keep results") && fullyVisible("Shuffle and try again") &&
                fullyVisible("Reserved adjective forms") && fullyVisible("Familiar form, new noun"))
        }
        check(!overlaps("Keep results", "Shuffle and try again"))
        tabTo("Shuffle and try again")
        check(fullyVisible("Shuffle and try again"))
        enter()
        check(visible("Recall will not be available again in this window") && "Cancel" in focusedLabel())
        tab()
        check("Confirm restart" in focusedLabel())
        tab(shift = true)
        check("Cancel" in focusedLabel())
        enter()
        check(visible("Recall complete") && visible("5 of 5 correct") && !visible("Confirm restart"))
        press(Key.F4, AwtKey.VK_F4)
        check(visible("Recall complete") && visible("5 of 5 attempted") && !visible("DELAYED RECALL"))
        check(focusedLabel().isNotEmpty())
    } catch (failure: Throwable) {
        failure.printStackTrace()
        exitProcess(if (width == 750) 100 else 110)
    } finally {
        scene.close()
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
private fun checkScrollOverflow(prompts: List<Prompt>, width: Int, height: Int, density: Float) {
    val scene = ImageComposeScene(width, height, Density(density)) { Pilot(prompts) }
    val canvas = Canvas()
    var frame = 0L
    fun render() { repeat(3) { frame += 16_000_000L; scene.render(frame).close() } }
    fun tree(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::tree)
    fun nodes() = scene.semanticsOwners.flatMap { tree(it.rootSemanticsNode) }
    fun label(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
    fun description(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString("").orEmpty()
    fun node(text: String) = nodes().first { text in description(it) || text in label(it) }
    fun bounds(text: String) = node(text).boundsInRoot
    fun fullyVisible(text: String): Boolean {
        val box = bounds(text)
        return box.width > 0 && box.height > 0 && box.left >= 0 && box.right <= width &&
            box.top >= 0 && box.bottom <= height
    }
    fun focusedLabel(): String {
        val focused = nodes().firstOrNull { it.config.getOrNull(SemanticsProperties.Focused) == true } ?: return ""
        return description(focused).ifEmpty { label(focused) }
    }
    fun press(key: Key, code: Int, char: Char = AwtKey.CHAR_UNDEFINED) {
        for (action in listOf(AwtKey.KEY_PRESSED, AwtKey.KEY_RELEASED)) {
            val native = AwtKey(canvas, action, System.currentTimeMillis(), 0, code, char)
            val type = if (action == AwtKey.KEY_PRESSED) KeyEventType.KeyDown else KeyEventType.KeyUp
            scene.sendKeyEvent(KeyEvent(key, type, char.code, nativeEvent = native))
            render()
        }
    }
    fun wheel(delta: Float) {
        scene.sendPointerEvent(
            eventType = PointerEventType.Scroll,
            position = Offset(width * 0.62f, height * 0.55f),
            scrollDelta = Offset(0f, delta),
        )
        render()
    }
    try {
        render()
        val landmark = "Match the ending"
        val target = "Start practice"
        fun targetVisible() = nodes().any { target in description(it) || target in label(it) } && fullyVisible(target)
        check(bounds(landmark).height > 0f)
        check(!targetVisible()) { "expected $target offscreen before scrolling at density $density" }
        val startTop = bounds(landmark).top
        wheel(240f)
        check(bounds(landmark).top < startTop) { "mouse wheel did not change scroll offset" }
        val wheeledTop = bounds(landmark).top
        wheel(-240f)
        check(bounds(landmark).top == startTop) { "mouse wheel did not reverse scroll offset" }
        check(!targetVisible())
        press(Key.Tab, AwtKey.VK_TAB)
        press(Key.PageDown, AwtKey.VK_PAGE_DOWN)
        check(bounds(landmark).top < startTop) { "keyboard navigation did not change scroll offset" }
        val keyedTop = bounds(landmark).top
        press(Key.PageUp, AwtKey.VK_PAGE_UP)
        check(bounds(landmark).top > keyedTop) { "keyboard navigation did not reverse scroll offset" }
        repeat(20) {
            if (targetVisible()) return@repeat
            press(Key.PageDown, AwtKey.VK_PAGE_DOWN)
        }
        repeat(30) {
            if (targetVisible() && target in focusedLabel()) return@repeat
            press(Key.Tab, AwtKey.VK_TAB)
        }
        check(targetVisible() && target in focusedLabel()) { "keyboard navigation did not reach $target" }
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(nodes().any { "Complete the phrase" in label(it) })
        check(wheeledTop < startTop)
    } catch (failure: Throwable) {
        failure.printStackTrace()
        exitProcess(120)
    } finally {
        scene.close()
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
private fun checkSpacing(prompts: List<Prompt>, width: Int, height: Int) {
    var time = 0L
    val scene = ImageComposeScene(width, height, Density(1f)) { Pilot(prompts) { time } }
    val canvas = Canvas()
    var frameClock = 0L
    fun render() { repeat(3) { frameClock += 16_000_000L; scene.render(frameClock).close() } }
    fun tree(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::tree)
    fun nodes() = scene.semanticsOwners.flatMap { tree(it.rootSemanticsNode) }
    fun label(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
    fun bounds(text: String) = nodes().first { text in label(it) || text in (it.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString("") ?: "") }.boundsInRoot
    fun gap(above: String, below: String) = bounds(below).top - bounds(above).bottom
    fun press(key: Key, code: Int, char: Char = AwtKey.CHAR_UNDEFINED) {
        for (action in listOf(AwtKey.KEY_PRESSED, AwtKey.KEY_RELEASED)) {
            val native = AwtKey(canvas, action, System.currentTimeMillis(), 0, code, char)
            val type = if (action == AwtKey.KEY_PRESSED) KeyEventType.KeyDown else KeyEventType.KeyUp
            scene.sendKeyEvent(KeyEvent(key, type, char.code, nativeEvent = native))
            render()
        }
    }
    fun field() = nodes().single { it.config.getOrNull(SemanticsActions.SetText) != null }
    fun type(text: String) {
        check(field().config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(text)))
        render()
    }
    val expect = if (width < 960) 4f else 18f
    try {
        render()
        check(gap("Match the ending to the noun", "Find the column from the noun first") >= expect - 0.5f) {
            "learn gap ${gap("Match the ending to the noun", "Find the column from the noun first")}"
        }
        press(Key.F3, AwtKey.VK_F3)
        val cardLabels = nodes().map(::label)
        val card = prompts.single { "_____  ${it.noun}" in cardLabels && "Dictionary form     ${it.dictionaryForm}" in cardLabels }
        val wrong = prompts.first { it.pattern == card.pattern && it != card }
        type(wrong.answer)
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        val correction = nodes().map(::label).first { wrong.answer in it || card.phrase in it }
        check(bounds("Continue").top - nodes().first { label(it) == correction }.boundsInRoot.bottom >= expect - 0.5f) {
            "correction gap ${bounds("Continue").top - nodes().first { label(it) == correction }.boundsInRoot.bottom}"
        }
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        repeat(11) {
            val labels = nodes().map(::label)
            val item = prompts.single { "_____  ${it.noun}" in labels && "Dictionary form     ${it.dictionaryForm}" in labels }
            type(item.answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        type(card.answer)
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(nodes().any { "Round complete" in label(it) })
        check(gap("Keep results", "Shuffle and try again") >= expect - 0.5f) {
            "results gap ${gap("Keep results", "Shuffle and try again")}"
        }
    } catch (failure: Throwable) {
        failure.printStackTrace()
        exitProcess(if (width == 750) 130 else 140)
    } finally {
        scene.close()
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
private fun checkOverflowFocus(prompts: List<Prompt>) {
    val width = 750
    val height = 490
    val scene = ImageComposeScene(width, height, Density(1.35f)) { Pilot(prompts) }
    val canvas = Canvas()
    var frame = 0L
    fun render() { repeat(4) { frame += 16_000_000L; scene.render(frame).close() } }
    fun tree(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::tree)
    fun nodes() = scene.semanticsOwners.flatMap { tree(it.rootSemanticsNode) }
    fun label(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
    fun description(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString("").orEmpty()
    fun focusedLabel(): String {
        val focused = nodes().firstOrNull { it.config.getOrNull(SemanticsProperties.Focused) == true } ?: return ""
        return description(focused).ifEmpty { label(focused) }
    }
    fun press(key: Key, code: Int, char: Char = AwtKey.CHAR_UNDEFINED) {
        for (action in listOf(AwtKey.KEY_PRESSED, AwtKey.KEY_RELEASED)) {
            val native = AwtKey(canvas, action, System.currentTimeMillis(), 0, code, char)
            val type = if (action == AwtKey.KEY_PRESSED) KeyEventType.KeyDown else KeyEventType.KeyUp
            scene.sendKeyEvent(KeyEvent(key, type, char.code, nativeEvent = native))
            render()
        }
    }
    try {
        render()
        check(focusedLabel().isNotEmpty()) { "no labeled focus at overflow launch" }
        press(Key.F2, AwtKey.VK_F2)
        check(nodes().any { "GUIDED COMPARISON" in label(it) } && focusedLabel().isNotEmpty())
        press(Key.Two, AwtKey.VK_2, '2')
        check(nodes().any { "Choose the matching form" in label(it) || "wrong column" in label(it) })
        press(Key.F1, AwtKey.VK_F1)
        val before = nodes().first { (it.config.getOrNull(SemanticsProperties.Selected) == true) && "Select " in description(it) }
        press(Key.DirectionRight, AwtKey.VK_RIGHT)
        val after = nodes().first { (it.config.getOrNull(SemanticsProperties.Selected) == true) && "Select " in description(it) }
        check(description(before) != description(after)) { "Right Arrow did nothing in the overflow scene" }
        press(Key.F3, AwtKey.VK_F3)
        check(nodes().any { "Complete the phrase" in label(it) } && focusedLabel().isNotEmpty())
        press(Key.F5, AwtKey.VK_F5)
        check(nodes().any { "HELP USED" in label(it) })
        press(Key.PageDown, AwtKey.VK_PAGE_DOWN)
        press(Key.PageUp, AwtKey.VK_PAGE_UP)
    } catch (failure: Throwable) {
        failure.printStackTrace()
        exitProcess(150)
    } finally {
        scene.close()
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
private fun checkPageScrollReset(prompts: List<Prompt>) {
    val width = 750
    val height = 490
    val scene = ImageComposeScene(width, height, Density(2.0f)) { Pilot(prompts) }
    val canvas = Canvas()
    var frame = 0L
    fun render() { repeat(4) { frame += 16_000_000L; scene.render(frame).close() } }
    fun tree(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::tree)
    fun nodes() = scene.semanticsOwners.flatMap { tree(it.rootSemanticsNode) }
    fun label(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
    fun field() = nodes().single { it.config.getOrNull(SemanticsActions.SetText) != null }
    fun type(text: String) {
        check(field().config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(text)))
        render()
    }
    fun press(key: Key, code: Int, char: Char = AwtKey.CHAR_UNDEFINED) {
        for (action in listOf(AwtKey.KEY_PRESSED, AwtKey.KEY_RELEASED)) {
            val native = AwtKey(canvas, action, System.currentTimeMillis(), 0, code, char)
            val type = if (action == AwtKey.KEY_PRESSED) KeyEventType.KeyDown else KeyEventType.KeyUp
            scene.sendKeyEvent(KeyEvent(key, type, char.code, nativeEvent = native))
            render()
        }
    }
    fun headingTop(text: String) {
        val heading = nodes().firstOrNull { text in label(it) }
        val box = heading?.boundsInRoot
        check(box != null && box.height > 0f && box.top >= 0f && box.bottom <= height) {
            "$text opened at the previous scroll offset"
        }
    }
    try {
        render()
        press(Key.PageDown, AwtKey.VK_PAGE_DOWN)
        press(Key.PageDown, AwtKey.VK_PAGE_DOWN)
        press(Key.F2, AwtKey.VK_F2)
        headingTop("GUIDED COMPARISON")
        press(Key.F3, AwtKey.VK_F3)
        headingTop("Complete the phrase")
        press(Key.PageDown, AwtKey.VK_PAGE_DOWN)
        press(Key.PageDown, AwtKey.VK_PAGE_DOWN)
        val labels = nodes().map(::label)
        val card = prompts.single { "_____  ${it.noun}" in labels && "Dictionary form     ${it.dictionaryForm}" in labels }
        type(card.answer)
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        headingTop("Complete the phrase")
        check(nodes().any { "1 of 12 attempted" in label(it) })
    } catch (failure: Throwable) {
        failure.printStackTrace()
        exitProcess(160)
    } finally {
        scene.close()
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
private fun checkSolvedFocus(prompts: List<Prompt>, width: Int, height: Int) {
    val scene = ImageComposeScene(width, height, Density(1f)) { Pilot(prompts) }
    val canvas = Canvas()
    var frame = 0L
    fun render() { repeat(3) { frame += 16_000_000L; scene.render(frame).close() } }
    fun tree(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::tree)
    fun nodes() = scene.semanticsOwners.flatMap { tree(it.rootSemanticsNode) }
    fun label(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
    fun description(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString("").orEmpty()
    fun focusedLabel(): String {
        val focused = nodes().firstOrNull { it.config.getOrNull(SemanticsProperties.Focused) == true } ?: return ""
        return description(focused).ifEmpty { label(focused) }
    }
    fun press(key: Key, code: Int, char: Char = AwtKey.CHAR_UNDEFINED) {
        for (action in listOf(AwtKey.KEY_PRESSED, AwtKey.KEY_RELEASED)) {
            val native = AwtKey(canvas, action, System.currentTimeMillis(), 0, code, char)
            val type = if (action == AwtKey.KEY_PRESSED) KeyEventType.KeyDown else KeyEventType.KeyUp
            scene.sendKeyEvent(KeyEvent(key, type, char.code, nativeEvent = native))
            render()
        }
    }
    val comparison = Comparison(prompts)
    val keys = listOf(Key.One, Key.Two, Key.Three, Key.Four)
    val codes = listOf(AwtKey.VK_1, AwtKey.VK_2, AwtKey.VK_3, AwtKey.VK_4)
    fun chooseNumber(index: Int) = press(keys[index], codes[index], ('1'.code + index).toChar())
    try {
        render()
        press(Key.F2, AwtKey.VK_F2)
        comparison.items.forEachIndexed { index, item ->
            chooseNumber(comparison.columns.indexOf(item.target.category))
            chooseNumber(comparison.row(item).indexOf(item.target))
            check(nodes().any { "Correct." in label(it) })
            if (index < comparison.items.lastIndex) {
                check("Next comparison" in focusedLabel()) {
                    "solved comparison ${index + 1} focused ${focusedLabel()}"
                }
                press(Key.Enter, AwtKey.VK_ENTER, '\n')
                check(nodes().any { "Comparison ${index + 2} of 9" in label(it) })
            } else {
                check("Start practice" in focusedLabel() || "Resume practice" in focusedLabel()) {
                    "solved comparison 9 focused ${focusedLabel()}"
                }
            }
        }
    } catch (failure: Throwable) {
        failure.printStackTrace()
        exitProcess(if (width == 750) 170 else 180)
    } finally {
        scene.close()
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
private fun checkEmptyScores(prompts: List<Prompt>, width: Int, height: Int) {
    var time = 0L
    val scene = ImageComposeScene(width, height, Density(1f)) { Pilot(prompts) { time } }
    val canvas = Canvas()
    var frameClock = 0L
    fun render() { repeat(3) { frameClock += 16_000_000L; scene.render(frameClock).close() } }
    fun tree(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::tree)
    fun nodes() = scene.semanticsOwners.flatMap { tree(it.rootSemanticsNode) }
    fun label(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
    fun field() = nodes().single { it.config.getOrNull(SemanticsActions.SetText) != null }
    fun type(text: String) {
        check(field().config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(text)))
        render()
    }
    fun press(key: Key, code: Int, char: Char = AwtKey.CHAR_UNDEFINED) {
        for (action in listOf(AwtKey.KEY_PRESSED, AwtKey.KEY_RELEASED)) {
            val native = AwtKey(canvas, action, System.currentTimeMillis(), 0, code, char)
            val type = if (action == AwtKey.KEY_PRESSED) KeyEventType.KeyDown else KeyEventType.KeyUp
            scene.sendKeyEvent(KeyEvent(key, type, char.code, nativeEvent = native))
            render()
        }
    }
    fun current(): Prompt {
        val labels = nodes().map(::label)
        return (prompts + Agreement.recall()).single {
            "_____  ${it.noun}" in labels && "Dictionary form     ${it.dictionaryForm}" in labels
        }
    }
    fun finish(assisted: Boolean) {
        repeat(24) {
            if (nodes().any { "Round complete" in label(it) || "Recall complete" in label(it) }) return
            if (assisted) press(Key.F5, AwtKey.VK_F5)
            type(current().answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
    }
    try {
        render()
        press(Key.F3, AwtKey.VK_F3)
        finish(false)
        check(nodes().any { "Round complete" in label(it) })
        check(nodes().none { "0 of 0" in label(it) }) { "no-help results still show 0 of 0" }
        check(nodes().any { "With help    no answers" in label(it) })
        time = 300_000_000_000L
        press(Key.F4, AwtKey.VK_F4)
        finish(false)
        check(nodes().any { "Recall complete" in label(it) })
        check(nodes().none { "0 of 0" in label(it) })
    } catch (failure: Throwable) {
        failure.printStackTrace()
        exitProcess(if (width == 750) 190 else 200)
    } finally {
        scene.close()
    }
    val assisted = ImageComposeScene(width, height, Density(1f)) { Pilot(prompts) { time } }
    var assistedFrame = 0L
    fun renderAssisted() { repeat(3) { assistedFrame += 16_000_000L; assisted.render(assistedFrame).close() } }
    fun treeA(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::treeA)
    fun nodesA() = assisted.semanticsOwners.flatMap { treeA(it.rootSemanticsNode) }
    fun labelA(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
    fun fieldA() = nodesA().single { it.config.getOrNull(SemanticsActions.SetText) != null }
    fun typeA(text: String) {
        check(fieldA().config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(text)))
        renderAssisted()
    }
    fun pressA(key: Key, code: Int, char: Char = AwtKey.CHAR_UNDEFINED) {
        for (action in listOf(AwtKey.KEY_PRESSED, AwtKey.KEY_RELEASED)) {
            val native = AwtKey(canvas, action, System.currentTimeMillis(), 0, code, char)
            val type = if (action == AwtKey.KEY_PRESSED) KeyEventType.KeyDown else KeyEventType.KeyUp
            assisted.sendKeyEvent(KeyEvent(key, type, char.code, nativeEvent = native))
            renderAssisted()
        }
    }
    fun currentA(): Prompt {
        val labels = nodesA().map(::labelA)
        return (prompts + Agreement.recall()).single {
            "_____  ${it.noun}" in labels && "Dictionary form     ${it.dictionaryForm}" in labels
        }
    }
    try {
        time = 0L
        renderAssisted()
        pressA(Key.F3, AwtKey.VK_F3)
        repeat(24) {
            if (nodesA().any { "Round complete" in labelA(it) }) return@repeat
            pressA(Key.F5, AwtKey.VK_F5)
            typeA(currentA().answer)
            pressA(Key.Enter, AwtKey.VK_ENTER, '\n')
            pressA(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        check(nodesA().any { "Round complete" in labelA(it) })
        check(nodesA().none { "0 of 0" in labelA(it) }) { "all-assisted results still show 0 of 0" }
        check(nodesA().any { "Without help    no answers" in labelA(it) })
        time = 300_000_000_000L
        pressA(Key.F4, AwtKey.VK_F4)
        repeat(16) {
            if (nodesA().any { "Recall complete" in labelA(it) }) return@repeat
            pressA(Key.F5, AwtKey.VK_F5)
            typeA(currentA().answer)
            pressA(Key.Enter, AwtKey.VK_ENTER, '\n')
            pressA(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        check(nodesA().any { "Recall complete" in labelA(it) })
        check(nodesA().none { "0 of 0" in labelA(it) }) { "all-assisted recall still shows 0 of 0" }
        check(nodesA().any { "unassisted no answers" in labelA(it) })
    } catch (failure: Throwable) {
        failure.printStackTrace()
        exitProcess(if (width == 750) 190 else 200)
    } finally {
        assisted.close()
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
private fun checkTabLabels(prompts: List<Prompt>, width: Int, height: Int) {
    var time = 0L
    val scene = ImageComposeScene(width, height, Density(1f)) { Pilot(prompts) { time } }
    val canvas = Canvas()
    var frameClock = 0L
    fun render() { repeat(3) { frameClock += 16_000_000L; scene.render(frameClock).close() } }
    fun tree(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::tree)
    fun nodes() = scene.semanticsOwners.flatMap { tree(it.rootSemanticsNode) }
    fun label(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
    fun description(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString("").orEmpty()
    fun focused() = nodes().firstOrNull { it.config.getOrNull(SemanticsProperties.Focused) == true }
    fun focusedLabel(): String {
        val node = focused() ?: return ""
        return description(node).ifEmpty { label(node) }
    }
    fun field() = nodes().single { it.config.getOrNull(SemanticsActions.SetText) != null }
    fun type(text: String) {
        check(field().config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(text)))
        render()
    }
    fun press(key: Key, code: Int, char: Char = AwtKey.CHAR_UNDEFINED) {
        for (action in listOf(AwtKey.KEY_PRESSED, AwtKey.KEY_RELEASED)) {
            val native = AwtKey(canvas, action, System.currentTimeMillis(), 0, code, char)
            val type = if (action == AwtKey.KEY_PRESSED) KeyEventType.KeyDown else KeyEventType.KeyUp
            scene.sendKeyEvent(KeyEvent(key, type, char.code, nativeEvent = native))
            render()
        }
    }
    fun cycle(page: String) {
        check(focusedLabel().isNotEmpty()) { "$page has no labeled focus" }
        val startLabel = focusedLabel()
        val startBox = focused()!!.boundsInRoot
        repeat(60) {
            press(Key.Tab, AwtKey.VK_TAB)
            val node = focused()
            check(node != null && focusedLabel().isNotEmpty()) { "$page has an unlabeled Tab stop" }
            if (focusedLabel() == startLabel) return
        }
        check(false) { "$page Tab cycle did not return" }
    }
    fun current(): Prompt {
        val labels = nodes().map(::label)
        return (prompts + Agreement.recall()).single {
            "_____  ${it.noun}" in labels && "Dictionary form     ${it.dictionaryForm}" in labels
        }
    }
    try {
        render()
        check(focusedLabel().isNotEmpty())
        press(Key.F2, AwtKey.VK_F2)
        check(nodes().any { "GUIDED COMPARISON" in label(it) })
        press(Key.F1, AwtKey.VK_F1)
        cycle("Learn")
        press(Key.F2, AwtKey.VK_F2)
        cycle("Compare")
        press(Key.F3, AwtKey.VK_F3)
        cycle("Practice")
        repeat(24) {
            if (nodes().any { "Round complete" in label(it) }) return@repeat
            type(current().answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        cycle("Results")
        time = 300_000_000_000L
        press(Key.F4, AwtKey.VK_F4)
        cycle("Recall")
        repeat(12) {
            if (nodes().any { "Recall complete" in label(it) }) return@repeat
            type(current().answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        cycle("Recall complete")
    } catch (failure: Throwable) {
        failure.printStackTrace()
        exitProcess(if (width == 750) 210 else 220)
    } finally {
        scene.close()
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
private fun checkRestartWording(prompts: List<Prompt>, width: Int, height: Int) {
    var time = 0L
    val scene = ImageComposeScene(width, height, Density(1f)) { Pilot(prompts) { time } }
    val canvas = Canvas()
    var frameClock = 0L
    fun render() { repeat(3) { frameClock += 16_000_000L; scene.render(frameClock).close() } }
    fun tree(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::tree)
    fun nodes() = scene.semanticsOwners.flatMap { tree(it.rootSemanticsNode) }
    fun label(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
    fun description(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString("").orEmpty()
    fun focusedLabel(): String {
        val focused = nodes().firstOrNull { it.config.getOrNull(SemanticsProperties.Focused) == true } ?: return ""
        return description(focused).ifEmpty { label(focused) }
    }
    fun field() = nodes().single { it.config.getOrNull(SemanticsActions.SetText) != null }
    fun type(text: String) {
        check(field().config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(text)))
        render()
    }
    fun press(key: Key, code: Int, char: Char = AwtKey.CHAR_UNDEFINED) {
        for (action in listOf(AwtKey.KEY_PRESSED, AwtKey.KEY_RELEASED)) {
            val native = AwtKey(canvas, action, System.currentTimeMillis(), 0, code, char)
            val type = if (action == AwtKey.KEY_PRESSED) KeyEventType.KeyDown else KeyEventType.KeyUp
            scene.sendKeyEvent(KeyEvent(key, type, char.code, nativeEvent = native))
            render()
        }
    }
    fun current(): Prompt {
        val labels = nodes().map(::label)
        return (prompts + Agreement.recall()).single {
            "_____  ${it.noun}" in labels && "Dictionary form     ${it.dictionaryForm}" in labels
        }
    }
    try {
        render()
        press(Key.F3, AwtKey.VK_F3)
        repeat(24) {
            if (nodes().any { "Round complete" in label(it) }) return@repeat
            type(current().answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        repeat(20) {
            if ("Shuffle and try again" in focusedLabel()) return@repeat
            press(Key.Tab, AwtKey.VK_TAB)
        }
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(nodes().any { "recall wait" in label(it) }) { "restart warning omitted the recall wait" }
        press(Key.Escape, AwtKey.VK_ESCAPE)
        time = 300_000_000_000L
        press(Key.F4, AwtKey.VK_F4)
        repeat(12) {
            if (nodes().any { "Recall complete" in label(it) }) return@repeat
            type(current().answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        repeat(20) {
            if ("Shuffle and try again" in focusedLabel()) return@repeat
            press(Key.Tab, AwtKey.VK_TAB)
        }
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(nodes().any { "will not be available again in this window" in label(it) }) {
            "restart warning after recall did not say recall is unavailable"
        }
        check(nodes().none { "recall wait" in label(it) }) { "restart warning after recall still mentions the recall wait" }
    } catch (failure: Throwable) {
        failure.printStackTrace()
        exitProcess(if (width == 750) 230 else 240)
    } finally {
        scene.close()
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
private fun checkHintFocus(prompts: List<Prompt>, width: Int, height: Int) {
    val scene = ImageComposeScene(width, height, Density(1f)) { Pilot(prompts) }
    val canvas = Canvas()
    var frameClock = 0L
    fun render() { repeat(3) { frameClock += 16_000_000L; scene.render(frameClock).close() } }
    fun tree(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::tree)
    fun nodes() = scene.semanticsOwners.flatMap { tree(it.rootSemanticsNode) }
    fun label(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
    fun description(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString("").orEmpty()
    fun focusedLabel(): String {
        val focused = nodes().firstOrNull { it.config.getOrNull(SemanticsProperties.Focused) == true } ?: return ""
        return description(focused).ifEmpty { label(focused) }
    }
    fun field() = nodes().single { it.config.getOrNull(SemanticsActions.SetText) != null }
    fun press(key: Key, code: Int, char: Char = AwtKey.CHAR_UNDEFINED) {
        for (action in listOf(AwtKey.KEY_PRESSED, AwtKey.KEY_RELEASED)) {
            val native = AwtKey(canvas, action, System.currentTimeMillis(), 0, code, char)
            val type = if (action == AwtKey.KEY_PRESSED) KeyEventType.KeyDown else KeyEventType.KeyUp
            scene.sendKeyEvent(KeyEvent(key, type, char.code, nativeEvent = native))
            render()
        }
    }
    try {
        render()
        press(Key.F3, AwtKey.VK_F3)
        val hint = nodes().first { "Reveal hint" in description(it) || "Reveal hint" in label(it) }
        check(hint.config[SemanticsActions.OnClick].action!!.invoke())
        render()
        check(nodes().any { "HELP USED" in label(it) })
        check("Your adjective" in focusedLabel()) { "mouse hint left focus on ${focusedLabel()}" }
        check(field().config[SemanticsActions.SetText].action!!.invoke(AnnotatedString("а")))
        render()
        check(field().config[SemanticsProperties.EditableText].text == "а")
        press(Key.F1, AwtKey.VK_F1)
        press(Key.F3, AwtKey.VK_F3)
        repeat(12) {
            if ("Reveal hint" in focusedLabel()) return@repeat
            press(Key.Tab, AwtKey.VK_TAB)
        }
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check("Your adjective" in focusedLabel()) { "keyboard hint left focus on ${focusedLabel()}" }
    } catch (failure: Throwable) {
        failure.printStackTrace()
        exitProcess(if (width == 750) 250 else 260)
    } finally {
        scene.close()
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
private fun checkF08(prompts: List<Prompt>) {
    val sizes = listOf(
        Triple(750, 490, 1f),
        Triple(734, 451, 1f),
        Triple(1010, 645, 1f),
        Triple(1440, 900, 1f),
        Triple(938, 613, 1.25f),
        Triple(1125, 735, 1.5f),
        Triple(1500, 980, 2f),
    )
    sizes.forEachIndexed { index, (width, height, density) ->
        try {
            checkF08Scene(prompts, width, height, density)
        } catch (failure: Throwable) {
            failure.printStackTrace()
            exitProcess(111 + index)
        }
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, androidx.compose.ui.InternalComposeUiApi::class)
private fun checkF08Scene(prompts: List<Prompt>, width: Int, height: Int, density: Float) {
    var time = 0L
    val scene = ImageComposeScene(width, height, Density(density)) { Pilot(prompts) { time } }
    val canvas = Canvas()
    var frame = 0L
    fun render() { repeat(3) { frame += 16_000_000L; scene.render(frame).close() } }
    fun tree(node: SemanticsNode): List<SemanticsNode> = listOf(node) + node.children.flatMap(::tree)
    fun nodes() = scene.semanticsOwners.flatMap { tree(it.rootSemanticsNode) }
    fun label(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()
    fun description(node: SemanticsNode) =
        node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString("").orEmpty()
    fun focused() = nodes().firstOrNull { it.config.getOrNull(SemanticsProperties.Focused) == true }
    fun focusedLabel(): String {
        val node = focused() ?: return ""
        return description(node).ifEmpty { label(node) }
    }
    fun field() = nodes().single { it.config.getOrNull(SemanticsActions.SetText) != null }
    fun type(text: String) {
        check(field().config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(text)))
        render()
    }
    fun press(key: Key, code: Int, char: Char = AwtKey.CHAR_UNDEFINED) {
        for (action in listOf(AwtKey.KEY_PRESSED, AwtKey.KEY_RELEASED)) {
            val native = AwtKey(canvas, action, System.currentTimeMillis(), 0, code, char)
            val type = if (action == AwtKey.KEY_PRESSED) KeyEventType.KeyDown else KeyEventType.KeyUp
            scene.sendKeyEvent(KeyEvent(key, type, char.code, nativeEvent = native))
            render()
        }
    }
    fun current(): Prompt {
        val labels = nodes().map(::label)
        return (prompts + Agreement.recall()).single {
            "_____  ${it.noun}" in labels && "Dictionary form     ${it.dictionaryForm}" in labels
        }
    }
    fun reachFocus() {
        val node = focused()
        check(node != null && focusedLabel().isNotEmpty()) { "no labeled focus at ${width}x$height d$density" }
        val box = node!!.boundsInRoot
        if (box.height > 0f && box.top >= 0f && box.bottom <= height) return
        repeat(12) {
            press(Key.PageDown, AwtKey.VK_PAGE_DOWN)
            val again = focused()?.boundsInRoot
            if (again != null && again.height > 0f && again.top >= 0f && again.bottom <= height) return
        }
        check(false) { "focused control stayed out of reach at ${width}x$height d$density" }
    }
    try {
        render()
        check(nodes().any { "новый is hard" in label(it) && "синий is soft" in label(it) })
        check(nodes().any { it.config.getOrNull(SemanticsProperties.Heading) != null && "Match the ending" in label(it) })
        reachFocus()
        press(Key.F2, AwtKey.VK_F2)
        check(nodes().none { "is feminine" in label(it) || "is neuter" in label(it) || "Feminine singular" in label(it) }) {
            "Compare showed the target category before a column choice"
        }
        val comparison = Comparison(prompts)
        comparison.items.forEachIndexed { index, item ->
            val column = comparison.columns.indexOf(item.target.category)
            press(listOf(Key.One, Key.Two, Key.Three, Key.Four)[column], listOf(AwtKey.VK_1, AwtKey.VK_2, AwtKey.VK_3, AwtKey.VK_4)[column], ('1'.code + column).toChar())
            val form = comparison.row(item).indexOf(item.target)
            press(listOf(Key.One, Key.Two, Key.Three, Key.Four)[form], listOf(AwtKey.VK_1, AwtKey.VK_2, AwtKey.VK_3, AwtKey.VK_4)[form], ('1'.code + form).toChar())
            if (index < comparison.items.lastIndex) press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        check(nodes().any { "The guided set is complete." in label(it) })
        check("Start practice" in focusedLabel() || "Resume practice" in focusedLabel())
        press(Key.F3, AwtKey.VK_F3)
        reachFocus()
        val card = current()
        if (card.dictionaryForm != card.answer) {
            type(card.dictionaryForm)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            check(nodes().any { "You entered the dictionary form." in label(it) && "-${card.ending}" in label(it) })
            check(nodes().any { it.config.getOrNull(SemanticsProperties.LiveRegion) == LiveRegionMode.Polite })
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        type("яяя")
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(nodes().any { label(it).startsWith("Check the spelling") })
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        repeat(24) {
            if (nodes().any { "Round complete" in label(it) }) return@repeat
            type(current().answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        check(nodes().any { "Round complete" in label(it) })
        reachFocus()
        time = 300_000_000_000L
        press(Key.F4, AwtKey.VK_F4)
        press(Key.F5, AwtKey.VK_F5)
        type("xxxx")
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(nodes().any { "No attempt counted" in label(it) })
        val fieldBox = field().boundsInRoot
        check(fieldBox.height > 0f && fieldBox.bottom <= height) { "answer field not visible while typing" }
        type(current().answer)
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        repeat(12) {
            if (nodes().any { "Recall complete" in label(it) }) return@repeat
            type(current().answer)
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
            press(Key.Enter, AwtKey.VK_ENTER, '\n')
        }
        check(nodes().any { "Practice help used" in label(it) && "Practice help right" in label(it) })
        check(nodes().any { "Recall without help" in label(it) || "Recall    " in label(it) })
        check(nodes().any { "Reserved adjective forms" in label(it) } && nodes().any { "Familiar form, new noun" in label(it) })
        reachFocus()
        repeat(20) {
            if ("Shuffle and try again" in focusedLabel()) return@repeat
            press(Key.Tab, AwtKey.VK_TAB)
        }
        press(Key.Enter, AwtKey.VK_ENTER, '\n')
        check(nodes().any { "will not be available again in this window" in label(it) })
        reachFocus()
    } finally {
        scene.close()
    }
}
