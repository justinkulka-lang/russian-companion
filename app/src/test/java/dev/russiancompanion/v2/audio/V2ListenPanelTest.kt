package dev.russiancompanion.v2.audio

import android.Manifest
import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import androidx.core.app.ActivityOptionsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.data.audio.AndroidPracticeAudio
import dev.russiancompanion.data.audio.RecorderProbe
import dev.russiancompanion.data.audio.RecordingPlayerFactory
import dev.russiancompanion.v2.backup.BackupWorkRegistry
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
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class V2ListenPanelTest {
    @get:Rule val compose = createComposeRule()
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val probe = RecorderProbe(context)
    private val players = RecordingPlayerFactory()
    private var timeout: (() -> Unit)? = null
    private val audio = AndroidPracticeAudio(context, playerFactory = players, recorderFactory = probe::create,
        dispatchPlayback = { it() }, dispatchResult = { it() },
        schedulePreparationTimeout = { action ->
            timeout = action
            val cancel: () -> Unit = { if (timeout === action) timeout = null }
            cancel
        })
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
        // UX-A (D85): startup byte digest -> catalog metadata, with the real packaged bytes checked on play.
        val clips = listOf(CatalogAudioMetadata(clipId, "audio/$clipId.ogg", item.answer))
        val verified = VerifiedWordAudio.fromCatalogMetadata(registry, pack, clips)
        val atStartup = verified.dictation(item)
        assertEquals("audio/$clipId.ogg", atStartup)
        assertNull(VerifiedWordAudio.fromCatalogMetadata(registry.copy(records = emptyList()), pack, clips).dictation(item))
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
        compose.onNodeWithContentDescription("Play recording").assertExists()
        compose.onNodeWithContentDescription(item.answer, substring = true).assertDoesNotExist()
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

    @Test fun delayedPreparationTimesOutWithTheExistingFailureAndIgnoresALateCallback() {
        players.deferPreparation = true
        show()
        compose.onNodeWithTag("v2-play-model").performClick()
        compose.onNodeWithText("Loading audio").assertIsDisplayed()
        compose.runOnIdle {
            val player = players.created.single()
            val prepared = player.preparedCallback!!
            timeout!!.invoke()
            prepared()
            assertFalse(player.started)
            assertTrue(player.released)
        }
        compose.onNodeWithText("This audio can't play right now").assertIsDisplayed()
        compose.onNodeWithTag("v2-play-model").assertIsEnabled()
    }

    @Test fun onlyThePlayingButtonReportsPlayingAndReplayReusesThePlayer() {
        show()
        val model = compose.onNodeWithTag("v2-play-model")
        val slow = compose.onNodeWithTag("v2-play-slowly")
        val playing = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Playing")
        val stopped = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Stopped")

        model.assert(stopped).performClick()
        model.assert(playing)
        slow.assert(stopped)
        compose.runOnIdle { players.created.single().complete() }
        model.assert(stopped).performClick()
        model.assert(playing)
        compose.runOnIdle { players.created.single().complete() }
        slow.performClick().assert(playing)
        model.assert(stopped)
        compose.runOnIdle {
            players.created.single().complete()
            visible.value = false
        }
        model.assertDoesNotExist()
        compose.runOnIdle { visible.value = true }
        model.performClick().assert(playing)
        compose.runOnIdle { players.created.single().complete() }
    }

    @Test fun modelPlayButtonsDescribeThePackWordAndPlaybackSpeed() {
        val pack = V2PackLoader.parse(requireNotNull(V2PackLoader.readAsset(context)))
        val word = pack.items.first { it.id == "u2-i-dictation" }.answer
        show(spokenTarget = word)
        // RA-FIX (FS22): replace the flattened content description with locale-aware spoken text.
        for ((tag, label) in listOf("v2-play-model" to "Play model", "v2-play-slowly" to "Play slowly")) {
            val semantics = compose.onNodeWithTag(tag).fetchSemanticsNode().config
            val spoken = semantics[SemanticsProperties.Text].single()
            assertNull(semantics.getOrNull(SemanticsProperties.ContentDescription))
            assertEquals("$label: $word", spoken.text)
            assertTrue(spoken.spanStyles.any {
                it.start == label.length + 2 && it.end == spoken.length &&
                    it.item.localeList == LocaleList(Locale("ru"))
            })
        }
    }

    @Test fun stopImmediatelyShowsSavingAndKeepsTheFileLeasedUntilTheWorkerFinishes() {
        val entered = CountDownLatch(1)
        val resume = CountDownLatch(1)
        val saves = AtomicInteger()
        val saveThread = AtomicReference<Thread>()
        show(saveTake = {
            saves.incrementAndGet()
            saveThread.set(Thread.currentThread())
            entered.countDown()
            resume.await(15, TimeUnit.SECONDS)
        })
        compose.onNodeWithTag("v2-record").performClick()
        compose.runOnIdle { probe.writeTake() }
        val output = probe.output()
        try {
            compose.onNodeWithTag("v2-stop-recording").performClick()
            assertTrue(entered.await(10, TimeUnit.SECONDS))
            assertNotEquals(Looper.getMainLooper().thread, saveThread.get())
            compose.onNodeWithText("Saving recording").assertIsDisplayed()
            compose.onNodeWithTag("v2-record").assertIsNotEnabled()
            compose.onNodeWithTag("v2-stop-recording").assertDoesNotExist()
            compose.onNodeWithTag("v2-replay-take").assertDoesNotExist()
            assertEquals(1, saves.get())
            assertTrue(BackupWorkRegistry.recordingHeld(output))
        } finally {
            resume.countDown()
        }
        awaitMessage("Recording saved")
        compose.onNodeWithTag("v2-replay-take").assertIsEnabled()
        assertTrue(BackupWorkRegistry.recordingHeld(output))
        compose.runOnIdle { visible.value = false }
        compose.waitForIdle()
        assertFalse(BackupWorkRegistry.recordingHeld(output))
        assertTrue(output.isFile)
    }

    private fun show(granted: Boolean = true, spokenTarget: String? = null, saveTake: (String) -> Boolean = { true }) {
        if (granted) shadowOf(context).grantPermissions(Manifest.permission.RECORD_AUDIO)
        val id = context.assets.list("audio")!!.first { it.endsWith(".ogg") }.removeSuffix(".ogg")
        val model = "audio/$id.ogg"
        val clip = VerifiedLessonClip(id, model, context.assets.open(model).use { sha256Hex(it.readBytes()) })
        compose.setContent {
            CompositionLocalProvider(LocalActivityResultRegistryOwner provides registryOwner, LocalLifecycleOwner provides owner) {
                Column {
                    if (visible.value) V2ListenPanel(
                        clip, audio, saveTake = saveTake, latestTake = { null }, spokenTarget = spokenTarget,
                    )
                }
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
        awaitMessage("No recording was saved. Try again.")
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
        awaitMessage("Recording saved")
        assertFalse(audio.isCapturing())
        compose.onNodeWithTag("v2-record").assertIsEnabled()
        compose.onNodeWithTag("v2-replay-take").assertIsDisplayed().performClick()
        assertEquals(output.absolutePath, players.created.last().path)
        compose.runOnIdle { players.created.last().complete() }
        compose.onNodeWithTag("v2-compare-take").assertIsDisplayed()
    }

    private fun awaitMessage(text: String) = compose.waitUntil(10_000) {
        compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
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
