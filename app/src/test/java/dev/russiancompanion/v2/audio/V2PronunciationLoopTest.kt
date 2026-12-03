package dev.russiancompanion.v2.audio

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.data.audio.AndroidPracticeAudio
import dev.russiancompanion.data.audio.RecordingPlayerFactory
import dev.russiancompanion.v2.ui.V2ListenPanel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class V2PronunciationLoopTest {
    @get:Rule val compose = createComposeRule()

    @Test fun loopsTheSameVerifiedModelAndStopsOnRequest() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val name = context.assets.list("audio")!!.first { it.endsWith(".ogg") }
        val path = "audio/$name"
        val clip = VerifiedLessonClip(name.removeSuffix(".ogg"), path, context.assets.open(path).use { sha256Hex(it.readBytes()) })
        val players = RecordingPlayerFactory()
        val audio = AndroidPracticeAudio(context, playerFactory = players, dispatchPlayback = { it() }, dispatchResult = { it() })
        compose.setContent {
            Column { V2ListenPanel(clip, audio, saveTake = { false }, latestTake = { null }, allowLoop = true) }
        }
        compose.onNodeWithText("Loop phrase").performClick()
        compose.runOnIdle { players.created.single().complete() }
        compose.waitUntil(timeoutMillis = 5_000) { players.created.size == 2 }
        compose.runOnIdle { assertEquals(players.created[0].path, players.created[1].path) }
        compose.onNodeWithText("Stop loop").performClick()
        compose.onNodeWithText("Loop phrase").assertIsDisplayed()
        compose.mainClock.advanceTimeBy(600)
        compose.runOnIdle { assertEquals(2, players.created.size) }
    }
}
