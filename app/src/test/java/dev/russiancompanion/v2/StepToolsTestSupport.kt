package dev.russiancompanion.v2

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo

/**
 * Owner feedback 12/12/2026: a lesson step's bookmark, note and tutor tools sit behind the "v2-step-tools" button.
 * Opens them when they are closed; does nothing when they are already open.
 */
internal fun SemanticsNodeInteractionsProvider.openStepTools() {
    if (onAllNodesWithTag("v2-step-tools-panel").fetchSemanticsNodes().isEmpty()) {
        onNodeWithTag("v2-step-tools").performScrollTo().performClick()
    }
}
