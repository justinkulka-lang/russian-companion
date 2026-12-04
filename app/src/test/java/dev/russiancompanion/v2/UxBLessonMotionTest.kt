package dev.russiancompanion.v2

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import dev.russiancompanion.v2.ui.rememberLessonStepProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class UxBLessonMotionTest {
    private val durationScale = object : MotionDurationScale {
        override var scaleFactor: Float = 1f
    }

    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>(effectContext = durationScale)

    @Test fun advancingFadesTheCurrentStepAndThenCompletes() {
        val frames = advanceStep(1f)
        assertTrue(frames.toString(), frames.any { it in 0f..<1f })
        assertEquals(1f, frames.last(), 0f)
    }

    @Test fun animatorScaleZeroShowsTheNewStepImmediately() {
        val frames = advanceStep(0f)
        assertTrue(frames.isNotEmpty())
        assertTrue(frames.toString(), frames.all { it == 1f })
    }

    private fun advanceStep(scale: Float): List<Float> {
        durationScale.scaleFactor = scale
        val step = mutableStateOf("first")
        val frames = mutableListOf<Float>()
        compose.setContent {
            val currentStep = step.value
            val frame = rememberLessonStepProgress(currentStep).value
            SideEffect { if (currentStep == "second") frames += frame }
            Box(Modifier.size(48.dp))
        }
        compose.runOnIdle { step.value = "second" }
        compose.waitForIdle()
        return compose.runOnIdle { frames.toList() }
    }
}
