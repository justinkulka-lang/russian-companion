package dev.russiancompanion.v2

import android.content.Context
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.v2.ui.performAnswerHapticFeedback
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class UxBHapticFeedbackTest {
    @Test
    @Config(sdk = [33])
    fun android30AndLaterUseConfirmAndReject() {
        assertFeedback(HapticFeedbackConstants.CONFIRM, HapticFeedbackConstants.REJECT)
    }

    @Test
    @Config(sdk = [26])
    fun android26UsesLightFeedbackWithoutOverridingTheSetting() {
        assertFeedback(HapticFeedbackConstants.KEYBOARD_TAP, HapticFeedbackConstants.CLOCK_TICK)
    }

    private fun assertFeedback(confirm: Int, reject: Int) {
        val view = View(ApplicationProvider.getApplicationContext<Context>())
        view.isHapticFeedbackEnabled = true
        view.performAnswerHapticFeedback(correct = true)
        assertEquals(confirm, shadowOf(view).lastHapticFeedbackPerformed())
        view.performAnswerHapticFeedback(correct = false)
        assertEquals(reject, shadowOf(view).lastHapticFeedbackPerformed())
        view.isHapticFeedbackEnabled = false
        view.performAnswerHapticFeedback(correct = true)
        assertEquals(reject, shadowOf(view).lastHapticFeedbackPerformed())
    }
}
