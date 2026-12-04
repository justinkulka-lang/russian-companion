package dev.russiancompanion.v2.audio

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.data.audio.AndroidPracticeAudio
import dev.russiancompanion.data.audio.RecordingPlayerFactory
import dev.russiancompanion.v2.curriculum.V2PackLoader
import dev.russiancompanion.v2.curriculum.V2StartingPoint
import dev.russiancompanion.v2.curriculum.example
import dev.russiancompanion.v2.curriculum.unit
import dev.russiancompanion.v2.referenceSearchLearner
import dev.russiancompanion.v2.ui.LocalLessonAudio
import dev.russiancompanion.v2.ui.V2LabScreen
import dev.russiancompanion.v2.ui.V2ListenPanel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class V2PronunciationLoopTest {
    @get:Rule val compose = createComposeRule()

    @Test fun listeningLabOffersOnePlaybackAndRecordsOnlyTheTypedAnswer() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val pack = V2PackLoader.parse(V2PackLoader.readAsset(context)!!)
        val item = pack.items.single { it.id == "u2-i-dictation" }
        val registry = kotlinx.serialization.json.Json.decodeFromString<V2AudioVerificationRegistry>(
            context.assets.open("content/audio-verification.json").bufferedReader().use { it.readText() },
        )
        val clipId = item.dictationAudioAssetId!!
        val clipPath = "audio/$clipId.ogg"
        val bytes = context.assets.open(clipPath).use { it.readBytes() }
        val clips = VerifiedWordAudio(registry, pack, mapOf(clipId to V2CatalogClip(clipId, item.answer, sha256Hex(bytes))))
        val players = RecordingPlayerFactory()
        val audio = AndroidPracticeAudio(context, playerFactory = players, dispatchPlayback = { it() }, dispatchResult = { it() })
        val lessonAudio = LessonAudio(audio, clips, { _, _, _ -> false }, { _, _ -> null })
        val learner = referenceSearchLearner(2).copy(
            startingPoint = V2StartingPoint.RESUME_FROM_BOOK,
            completedStepIds = pack.unit(2)!!.objectives.flatMap { it.instructionStepIds }.toSet(),
        )
        val attempts = mutableListOf<Pair<String, String>>()
        var exits = 0
        compose.setContent {
            CompositionLocalProvider(LocalLessonAudio provides lessonAudio) {
                V2LabScreen(pack, learner, "listening", emptySet(), { exits++ }) { id, answer ->
                    attempts.add(id to answer)
                    true
                }
            }
        }
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Play recording").fetchSemanticsNodes().isNotEmpty() }
        compose.onAllNodesWithText("Play recording").assertCountEquals(1)
        val answer = compose.onNodeWithTag("v2-lab-typed-${item.id}-input")
        answer.assertIsNotEnabled()
        compose.onNodeWithText("Play recording").performClick()
        compose.runOnIdle { players.created.single().complete() }
        answer.performScrollTo().assertIsEnabled().performTextInput(item.answer)
        compose.onNodeWithTag("v2-back").performClick()
        compose.onNodeWithText("Discard your answer?").assertIsDisplayed()
        compose.onNodeWithText("Keep editing").performClick()
        assertEquals(0, exits)
        compose.onNodeWithTag("v2-lab-typed-${item.id}-submit").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(listOf(item.id to item.answer), attempts) }
    }

    @Test fun anExactlyMatchingVerifiedPhraseIsEligibleAndAChangedSpellingIsUnavailable() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val pack = V2PackLoader.parse(V2PackLoader.readAsset(context)!!)
        val example = pack.example("ex-u26-word-order-2")!!
        val clip = V2CatalogClip("verified-phrase-fixture", example.display, "1".repeat(64))
        val record = V2AudioVerificationRecord(clip.id, clip.sha256, clip.text, 26, "EXAMPLE", example.id,
            OWNER_LISTEN_VERIFIED, "OWNER", "2026-12-04T16:00:00Z")
        val verified = VerifiedWordAudio(V2AudioVerificationRegistry(records = listOf(record)), pack, mapOf(clip.id to clip))
        val learner = referenceSearchLearner(26).copy(
            startingPoint = V2StartingPoint.RESUME_FROM_BOOK,
            completedStepIds = pack.unit(26)!!.objectives.flatMap { it.instructionStepIds }.toSet(),
        )
        val target = pronunciationTargets(pack, learner, verified).single()
        assertEquals(example.display, target.phrase)
        assertEquals(clip.sha256, target.clip.sha256)
        assertNull(verified.exampleReference(example.id, example.display.replaceFirstChar { it.lowercase() }))
    }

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
        // UX-A (D85): second player created -> second start on the same player, for the same clip.
        val firstPath = compose.runOnIdle {
            val player = players.created.single()
            player.path.also { player.complete() }
        }
        compose.waitUntil(timeoutMillis = 5_000) { players.created.single().starts == 2 }
        compose.runOnIdle { assertEquals(firstPath, players.created.single().path) }
        compose.onNodeWithText("Stop loop").performClick()
        compose.onNodeWithText("Loop phrase").assertIsDisplayed()
        compose.mainClock.advanceTimeBy(600)
        compose.runOnIdle { assertEquals(2, players.created.single().starts) }
    }
}
