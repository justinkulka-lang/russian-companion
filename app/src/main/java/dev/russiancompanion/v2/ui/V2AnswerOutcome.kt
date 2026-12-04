package dev.russiancompanion.v2.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.russiancompanion.R

@Composable
internal fun V2AnswerOutcome(correct: Boolean, text: String, modifier: Modifier = Modifier) {
    val color = if (correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    val description = stringResource(if (correct) R.string.answer_correct else R.string.answer_incorrect)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(18.dp).semantics { contentDescription = description }) {
            val width = 2.dp.toPx()
            if (correct) {
                val knee = Offset(size.width * .42f, size.height * .72f)
                drawLine(color, Offset(size.width * .18f, size.height * .51f), knee, width, StrokeCap.Round)
                drawLine(color, knee, Offset(size.width * .83f, size.height * .27f), width, StrokeCap.Round)
            } else {
                drawLine(color, Offset(size.width * .26f, size.height * .26f),
                    Offset(size.width * .74f, size.height * .74f), width, StrokeCap.Round)
                drawLine(color, Offset(size.width * .74f, size.height * .26f),
                    Offset(size.width * .26f, size.height * .74f), width, StrokeCap.Round)
            }
        }
        V2LearnerText(text, modifier = modifier, color = color)
    }
}
