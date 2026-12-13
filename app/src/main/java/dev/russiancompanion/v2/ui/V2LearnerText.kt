package dev.russiancompanion.v2.ui

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList

internal val russianSpeechStyle = SpanStyle(
    localeList = LocaleList(Locale("ru")),
    fontFamily = RussianReadingFont,
)
private val russianExampleStyle = russianSpeechStyle.copy(fontSize = RussianExampleSize)
// Keep stress, punctuation within a word, and spaces between Russian words in the same speech span.
private val russianSpeechRuns = Regex("\\p{IsCyrillic}[\\p{IsCyrillic}\\p{M}]*(?:[ \\u00a0'’\\-‑]+\\p{IsCyrillic}[\\p{IsCyrillic}\\p{M}]*)*")

internal fun curriculumSpeechText(text: String, russianExample: Boolean = false): AnnotatedString = buildAnnotatedString {
    append(text)
    russianSpeechRuns.findAll(text).forEach { match ->
        addStyle(if (russianExample) russianExampleStyle else russianSpeechStyle, match.range.first, match.range.last + 1)
    }
}

@Composable
internal fun V2LearnerText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    style: TextStyle = LocalTextStyle.current,
    russianExample: Boolean = false,
) {
    Text(curriculumSpeechText(text, russianExample), modifier = modifier, color = color, style = style)
}
