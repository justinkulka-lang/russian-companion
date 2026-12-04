package dev.russiancompanion.v2.ui

import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import dev.russiancompanion.R

internal class V2LessonExitActions(val back: () -> Unit, val tab: (V2Tab) -> Unit)

@Composable
internal fun V2LessonBackAction(
    stepId: String,
    hasDraft: Boolean,
    onBack: () -> Unit,
    onTab: (V2Tab) -> Unit = {},
    message: Int = R.string.lesson_discard_message,
): V2LessonExitActions {
    var confirming by rememberSaveable(stepId) { mutableStateOf(false) }
    var requestedTab by rememberSaveable(stepId) { mutableStateOf<V2Tab?>(null) }
    fun exit(tab: V2Tab?) {
        if (tab == null) onBack() else onTab(tab)
    }
    fun request(tab: V2Tab?) {
        if (hasDraft) {
            requestedTab = tab
            confirming = true
        } else exit(tab)
    }
    BackHandler(enabled = hasDraft) { request(null) }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(stringResource(R.string.lesson_discard_title)) },
            text = { Text(stringResource(message)) },
            confirmButton = {
                TextButton(onClick = {
                    confirming = false
                    exit(requestedTab)
                }) { Text(stringResource(R.string.lesson_discard_confirm)) }
            },
            dismissButton = { TextButton(onClick = { confirming = false }) { Text(stringResource(R.string.lesson_discard_cancel)) } },
        )
    }
    return V2LessonExitActions({ request(null) }, { request(it) })
}
