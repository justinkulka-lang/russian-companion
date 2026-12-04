package dev.russiancompanion.v2.audio

import android.Manifest
import android.app.Application
import android.content.Context
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.core.app.ActivityOptionsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.data.audio.AndroidPracticeAudio
import dev.russiancompanion.data.audio.RecorderProbe
import dev.russiancompanion.data.audio.RecordingPlayerFactory
import dev.russiancompanion.v2.curriculum.V2PackLoader
import dev.russiancompanion.v2.ui.LocalLessonAudio
import dev.russiancompanion.v2.ui.V2ListenPanel
import dev.russiancompanion.v2.ui.V2TypedResponseInput
import dev.russiancompanion.v2.ui.V2WordListen
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowMediaRecorder

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class V2ListenPanelTest {
    @get:Rule val compose = createComposeRule()
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val probe = RecorderProbe(context)
    private val players = RecordingPlayerFactory()
    private val audio = AndroidPracticeAudio(context, playerFactory = players, recorderFactory = probe::create,
        dispatchPlayback = { it() }, dispatchResult = { it() })
    private val registry = PermissionRegistry(context)
    private val owner = PanelLifecycle()
    private val visible = mutableStateOf(true)
    private val registryOwner = object : ActivityResultRegistryOwner { override val activityResultRegistry = registry }

    @Before fun denyMicrophoneInitially() { shadowOf(context).denyPermissions(Manifest.permission.RECORD_AUDIO) }

    @Test fun dictationPlaysItsVerifiedBundledClipWithoutDisplayingTheKey() {
        val pack = V2PackLoader.parse(V2PackLoader.readAsset(context)!!)
        val item = pack.items.single { it.id == "u2-i-dictation" }
        val registry = kotlinx.serialization.json.Json.decodeFromString<V2AudioVerificationRegistry>(
            context.assets.open("content/audio-verification.json").bufferedReader().use { it.readText() },
        )
        val clipId = item.dictationAudioAssetId!!
        val bytes = context.assets.open("audio/$clipId.ogg").use { it.readBytes() }
        val clips = mapOf(clipId to V2CatalogClip(clipId, item.answer, sha256Hex(bytes)))
        val verified = VerifiedWordAudio(registry, pack, clips)
        var attempts = 0
        compose.setContent {
            CompositionLocalProvider(LocalLessonAudio provides LessonAudio(audio, verified, { _, _, _ -> false }, { _, _ -> null })) {
                Column {
                    val unbound = verified.itemReference("unbound-word", item.answer)
                    V2WordListen(unbound, "check", "unbound-word", item.answer, null) {}
                    V2TypedResponseInput(item, "check", "wrong", true) { attempts++ }
                }
            }
        }
        compose.onNodeWithText("Listen to ${item.answer}").assertDoesNotExist()
        compose.onNodeWithTag("v2-play-model").assertDoesNotExist()
        compose.onNodeWithText(item.answer).assertDoesNotExist()
        compose.onNodeWithTag("v2-typed-${item.id}-reveal").assertDoesNotExist()
        val answerField = compose.onNodeWithTag("v2-typed-${item.id}-input")
        val submit = compose.onNodeWithTag("v2-typed-${item.id}-submit")
        answerField.assertIsNotEnabled()
        compose.runOnIdle { players.failPrepare = true }
        compose.onNodeWithText("Play recording").performClick()
        compose.onNodeWithText("This audio can't play right now").assertIsDisplayed()
        submit.assertIsNotEnabled()
        compose.runOnIdle { players.failPrepare = false }
        compose.onNodeWithText("Play recording").performClick()
        compose.onNodeWithText("Playing audio").assertIsDisplayed()
        submit.assertIsNotEnabled()
        compose.runOnIdle {
            val player = players.created.last()
            assertTrue(player.started)
            assertArrayEquals(bytes, java.io.File(player.path!!).readBytes())
            player.error()
        }
        compose.onNodeWithText("This audio can't play right now").assertIsDisplayed()
        answerField.assertIsNotEnabled()
        submit.assertIsNotEnabled()
        assertEquals(0, attempts)
        compose.onNodeWithText("Play recording").performClick()
        compose.runOnIdle { players.created.last().complete() }
        answerField.assertIsEnabled().performTextReplacement(item.answer)
        submit.assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(1, attempts) }
    }

    private fun show(granted: Boolean = true) {
        if (granted) shadowOf(context).grantPermissions(Manifest.permission.RECORD_AUDIO)
        val id = context.assets.list("audio")!!.first { it.endsWith(".ogg") }.removeSuffix(".ogg")
        val model = "audio/$id.ogg"
        val clip = VerifiedLessonClip(id, model, context.assets.open(model).use { sha256Hex(it.readBytes()) })
        compose.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides registryOwner, LocalLifecycleOwner provides owner) {
                Column { if (visible.value) V2ListenPanel(clip, audio, saveTake = { true }, latestTake = { null }) }
            }
        }
    }

    @Test fun permissionDenialDoesNotCaptureAndGrantStartsOnlyAfterTheRecordRequest() {
        show(granted = false)
        compose.onNodeWithTag("v2-record").performClick()
        assertEquals(Manifest.permission.RECORD_AUDIO, registry.requested)
        assertEquals(1, registry.launches)
        assertTrue(probe.created.isEmpty())
        compose.onNodeWithTag("v2-record").assertIsNotEnabled()
        compose.runOnIdle { registry.respond(false) }
        compose.onNodeWithText("Microphone permission is needed to record. Listening still works.").assertIsDisplayed()
        compose.onNodeWithTag("v2-record").assertIsEnabled()
        compose.onNodeWithTag("v2-stop-recording").assertDoesNotExist()
        compose.onNodeWithTag("v2-replay-take").assertDoesNotExist()
        compose.onNodeWithTag("v2-play-model").assertIsEnabled()
        assertFalse(audio.isCapturing())
        compose.onNodeWithTag("v2-record").performClick()
        compose.runOnIdle { registry.respond(true) }
        compose.onNodeWithTag("v2-stop-recording").assertIsDisplayed()
        assertTrue(audio.isCapturing())
        assertEquals(1, probe.created.size)
        keepAndReplayTake()
    }

    @Test fun emptyStopReturnsToRecordAndASubsequentTakeCanBeReplayed() = recoverFromStop("empty")
    @Test fun failedStopReturnsToRecordAndASubsequentTakeCanBeReplayed() = recoverFromStop("stop")

    private fun recoverFromStop(failure: String) {
        probe.failure = failure
        show()
        compose.onNodeWithTag("v2-record").performClick()
        assertEquals(0, registry.launches)
        assertTrue(audio.isCapturing())
        compose.runOnIdle { probe.writeTake(if (failure == "empty") byteArrayOf() else byteArrayOf(1, 2)) }
        val output = probe.output()
        compose.onNodeWithTag("v2-stop-recording").performClick()
        compose.onNodeWithTag("v2-record").assertIsEnabled()
        compose.onNodeWithTag("v2-replay-take").assertDoesNotExist()
        compose.onNodeWithTag("v2-compare-take").assertDoesNotExist()
        compose.onNodeWithText("No recording was saved. Try again.").assertIsDisplayed()
        assertFalse(audio.isCapturing())
        assertFalse(output.exists())
        compose.runOnIdle { probe.failure = null }
        compose.onNodeWithTag("v2-record").performClick()
        keepAndReplayTake()
    }

    @Test fun leavingCompositionCancelsCaptureAndReturningDoesNotOfferTheDiscardedTake() {
        show()
        compose.onNodeWithTag("v2-record").performClick()
        compose.runOnIdle { probe.writeTake() }
        val output = probe.output()
        compose.runOnIdle { visible.value = false }
        compose.waitForIdle()
        assertFalse(audio.isCapturing())
        assertFalse(output.exists())
        assertEquals(ShadowMediaRecorder.STATE_RELEASED, shadowOf(probe.created.last()).state)
        compose.runOnIdle { visible.value = true }
        compose.onNodeWithTag("v2-record").assertIsEnabled()
        compose.onNodeWithTag("v2-replay-take").assertDoesNotExist()
        compose.onNodeWithTag("v2-record").performClick()
        keepAndReplayTake()
    }

    @Test fun backgroundingDiscardsCaptureAndForegroundingAllowsANewTake() {
        show()
        compose.onNodeWithTag("v2-record").performClick()
        compose.runOnIdle { probe.writeTake() }
        val output = probe.output()
        compose.runOnIdle { owner.registry.currentState = Lifecycle.State.CREATED }
        assertFalse(audio.isCapturing())
        assertFalse(output.exists())
        compose.onNodeWithTag("v2-record").assertIsNotEnabled()
        compose.onNodeWithTag("v2-replay-take").assertDoesNotExist()
        compose.runOnIdle { owner.registry.currentState = Lifecycle.State.RESUMED }
        compose.onNodeWithTag("v2-record").assertIsEnabled().performClick()
        keepAndReplayTake()
    }

    @Test fun aPermissionResultAfterBackgroundingDoesNotStartAnUnexpectedCapture() {
        show(granted = false)
        compose.onNodeWithTag("v2-record").performClick()
        compose.runOnIdle {
            owner.registry.currentState = Lifecycle.State.CREATED
            registry.respond(true)
            owner.registry.currentState = Lifecycle.State.RESUMED
        }
        compose.onNodeWithTag("v2-record").assertIsEnabled()
        assertTrue(probe.created.isEmpty())
        assertFalse(audio.isCapturing())
        compose.onNodeWithTag("v2-replay-take").assertDoesNotExist()
        compose.onNodeWithTag("v2-record").performClick()
        compose.runOnIdle { registry.respond(true) }
        keepAndReplayTake()
    }

    private fun keepAndReplayTake() {
        compose.runOnIdle { probe.writeTake() }
        val output = probe.output()
        compose.onNodeWithTag("v2-stop-recording").performClick()
        assertFalse(audio.isCapturing())
        compose.onNodeWithTag("v2-record").assertIsEnabled()
        compose.onNodeWithTag("v2-replay-take").assertIsDisplayed().performClick()
        assertEquals(output.absolutePath, players.created.last().path)
        compose.runOnIdle { players.created.last().complete() }
        compose.onNodeWithTag("v2-compare-take").assertIsDisplayed()
    }
}

private class PanelLifecycle : LifecycleOwner {
    val registry = LifecycleRegistry.createUnsafe(this).apply { currentState = Lifecycle.State.RESUMED }
    override val lifecycle: Lifecycle get() = registry
}

private class PermissionRegistry(private val context: Context) : ActivityResultRegistry() {
    private var code: Int? = null
    var requested: String? = null
    var launches = 0
    override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) {
        code = requestCode
        requested = contract.createIntent(context, input).getStringArrayExtra("androidx.activity.result.contract.extra.PERMISSIONS")?.single()
        launches++
    }
    fun respond(granted: Boolean) { dispatchResult(code!!, granted) }
}
