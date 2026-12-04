package dev.russiancompanion.v2.ui

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.currentCoroutineContext

@Composable
internal fun lessonStepMotion(stepId: String): Modifier {
    val progress = rememberLessonStepProgress(stepId)
    // Animate the current content only. Keeping the previous step composed would keep its audio and actions active.
    return Modifier.graphicsLayer {
        alpha = progress.value
        translationY = 8.dp.toPx() * (1f - progress.value)
    }
}

@Composable
internal fun rememberLessonStepProgress(stepId: String): State<Float> {
    val progress = remember { Animatable(1f) }
    var previousStep by remember { mutableStateOf(stepId) }
    LaunchedEffect(stepId) {
        if (previousStep == stepId) return@LaunchedEffect
        previousStep = stepId
        if (currentCoroutineContext()[MotionDurationScale]?.scaleFactor == 0f) {
            progress.snapTo(1f)
        } else {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis = 200))
        }
    }
    return progress.asState()
}

internal fun View.performAnswerHapticFeedback(correct: Boolean) {
    if (!isHapticFeedbackEnabled) return
    val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        if (correct) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.REJECT
    } else {
        if (correct) HapticFeedbackConstants.KEYBOARD_TAP else HapticFeedbackConstants.CLOCK_TICK
    }
    performHapticFeedback(effect)
}
