package dev.russiancompanion.v2

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import dev.russiancompanion.v2.ui.lessonStepMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class UxBLessonMotionTest {
    private val durationScale = object : MotionDurationScale {
        override var scaleFactor: Float = 1f
    }

    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>(effectContext = durationScale)

    @Test fun advancingFadesTheCurrentStepAndThenCompletes() {
        advanceStep(1f)
        assertNotEquals(Color.Black, centerPixel())
        compose.mainClock.advanceTimeBy(250)
        assertEquals(Color.Black, centerPixel())
    }

    @Test fun animatorScaleZeroShowsTheNewStepImmediately() {
        advanceStep(0f)
        assertEquals(Color.Black, centerPixel())
    }

    private fun advanceStep(scale: Float) {
        durationScale.scaleFactor = scale
        val step = mutableStateOf("first")
        compose.setContent {
            Box(Modifier.size(48.dp).testTag("motion-frame").background(Color.White)) {
                Box(Modifier.fillMaxSize().then(lessonStepMotion(step.value)).background(Color.Black))
            }
        }
        assertEquals(Color.Black, centerPixel())
        compose.mainClock.autoAdvance = false
        compose.runOnIdle { step.value = "second" }
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.advanceTimeByFrame()
    }

    private fun centerPixel(): Color {
        val image = compose.onNodeWithTag("motion-frame").captureToImage()
        return image.toPixelMap()[image.width / 2, image.height / 2]
    }
}
