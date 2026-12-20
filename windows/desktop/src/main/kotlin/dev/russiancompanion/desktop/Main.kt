package dev.russiancompanion.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import dev.russiancompanion.pilot.Agreement
import dev.russiancompanion.pilot.Check
import dev.russiancompanion.pilot.Prompt
import dev.russiancompanion.pilot.Round
import java.awt.Dimension

private val ink = Color(0xFF162B40)
private val paper = Color(0xFFF6F6F2)
private val teal = Color(0xFF08695D)
private val muted = Color(0xFF546477)
private val rust = Color(0xFFA04022)

fun main(args: Array<String>) {
    val prompts = Agreement.load()
    if (args.contentEquals(arrayOf("--check"))) {
        check(prompts.size == 12 && prompts.all { it.check(it.answer) == Check.RIGHT })
        println("Packaged Unit 7 check passed.")
        return
    }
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

@Composable
internal fun Pilot(prompts: List<Prompt>) {
    var round by remember { mutableStateOf(Round.start(prompts)) }
    Row(Modifier.fillMaxSize().background(paper)) {
        Column(Modifier.width(230.dp).fillMaxHeight().background(ink).verticalScroll(rememberScrollState()).padding(24.dp)) {
            Text("Russian\nCompanion", color = Color.White, fontFamily = FontFamily.Serif, fontSize = 29.sp, lineHeight = 32.sp)
            Spacer(Modifier.height(44.dp))
            Text("UNIT 07", color = Color(0xFF8BE1CB), fontSize = 13.sp, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(10.dp))
            Text("Adjective agreement", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(24.dp))
            Box(Modifier.fillMaxWidth().height(5.dp).background(Color(0xFF39536A))) {
                Box(Modifier.fillMaxWidth(round.attempted.toFloat() / round.total).height(5.dp).background(Color(0xFF8BE1CB)))
            }
            Spacer(Modifier.height(10.dp))
            Text("${round.attempted} of ${round.total} attempted", color = Color.White)
            Spacer(Modifier.height(24.dp))
            Text("Right on first try", color = Color(0xFFBDCDDA))
            Text("${round.firstRight} / ${round.attempted}", color = Color.White, fontSize = 24.sp)
            if (round.reviewing) {
                Spacer(Modifier.height(16.dp))
                Text("Corrected in review", color = Color(0xFFBDCDDA))
                Text(round.repairs.toString(), color = Color.White, fontSize = 24.sp)
            }
            Spacer(Modifier.height(42.dp))
            Text("Offline pilot\nScores last until you close this window or start over.", color = Color(0xFFBDCDDA), fontSize = 14.sp)
        }
        Box(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(36.dp), contentAlignment = Alignment.Center) {
            val card = round.current
            if (card == null) {
                Column(Modifier.widthIn(max = 550.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Text("Round complete", fontFamily = FontFamily.Serif, fontSize = 34.sp, color = ink)
                    Text("${round.firstRight} of ${round.total} correct on the first try. " +
                        if (round.repairs == 0) "No repeats needed." else "You corrected ${round.repairs} in review.", color = muted)
                    Action("Shuffle and try again") { round = Round.start(prompts) }
                }
            } else {
                Exercise(card, round.reviewing) { answer -> round = round.advance(answer) }
            }
        }
    }
}

@Composable
private fun Exercise(card: Prompt, reviewing: Boolean, onNext: (String) -> Unit) {
    var draft by remember(card) { mutableStateOf("") }
    var result by remember(card) { mutableStateOf<Check?>(null) }
    val focus = remember { FocusRequester() }
    val checked = result == Check.RIGHT || result == Check.FORM || result == Check.STRESS
    LaunchedEffect(card, checked) { focus.requestFocus() }

    fun submit() {
        if (checked) {
            onNext(draft)
            draft = ""
            result = null
        } else if (draft.isNotBlank()) {
            result = card.check(draft)
        }
    }

    Column(Modifier.widthIn(max = 600.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(if (reviewing) "REVIEW   /   TRY AGAIN" else "PRACTICE   /   NOMINATIVE", color = teal,
            letterSpacing = 1.2.sp, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("Complete the phrase", color = ink, fontSize = 34.sp, fontFamily = FontFamily.Serif)
        Text("Type only the adjective. Match the noun’s gender and number. Stress marks are optional.", color = muted)
        Box(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp))) {
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Dictionary form     ${card.dictionaryForm}", color = muted, fontSize = 18.sp)
                Text("_____  ${card.noun}", fontSize = 35.sp, color = ink, fontFamily = FontFamily.Serif)
                Text("${card.category}  ·  ${card.pattern}", color = teal)
            }
        }
        Text("Your adjective", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        BasicTextField(
            value = draft, onValueChange = { if (!checked) { draft = it; result = null } },
            singleLine = true, readOnly = checked, cursorBrush = SolidColor(teal),
            textStyle = TextStyle(color = ink, fontSize = 22.sp),
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Your adjective" }
                .background(Color.White, RoundedCornerShape(8.dp))
                .border(1.dp, teal, RoundedCornerShape(8.dp)).padding(14.dp)
                .focusRequester(focus).onPreviewKeyEvent { event ->
                if (event.key == Key.Enter || event.key == Key.NumPadEnter) {
                    if (event.type == KeyEventType.KeyUp) submit()
                    true
                } else false
            },
        )
        val message = when (result) {
            Check.LAYOUT -> "Switch to the Russian keyboard with Windows + Space and try again. No attempt counted."
            Check.FORM -> "Compare the adjective ending with the model.    ${card.phrase}"
            Check.STRESS -> "The spelling is right. Check the stressed vowel.    ${card.phrase}"
            Check.RIGHT -> "Correct.    ${card.phrase}"
            else -> "Windows + Space switches installed keyboard layouts."
        }
        Text(message, color = when (result) { null -> muted; Check.RIGHT -> teal; else -> rust }, fontSize = 16.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Action(if (checked) "Continue" else "Check answer", enabled = draft.isNotBlank(), onClick = ::submit)
            Text("Enter", color = muted)
        }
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
private fun Action(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(Modifier.background(if (enabled) teal else muted, RoundedCornerShape(8.dp))
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .padding(horizontal = 24.dp, vertical = 14.dp)) {
        Text(label, color = Color.White, fontWeight = FontWeight.Bold)
    }
}
