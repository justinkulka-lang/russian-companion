package dev.russiancompanion.data.audio

import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Looper
import android.media.AudioManager
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.domain.practice.AbPlaybackDriver
import dev.russiancompanion.domain.practice.AbSessionStatus
import dev.russiancompanion.domain.progress.sha256File
import dev.russiancompanion.domain.progress.sha256Hex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class AndroidPracticeAudioTest {
    @Test
    fun backgroundReleaseStopsCaptureAndZeroLengthFilesAreRejected() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val audio = AndroidPracticeAudio(context, dispatchPlayback = { it() }, dispatchResult = { it() })
        audio.releaseForBackground()
        assertFalse(audio.isCapturing())
        val empty = File(context.filesDir, "recordings/empty.m4a")
        empty.parentFile?.mkdirs()
        empty.writeBytes(byteArrayOf())
        assertFalse(audio.recordingReadable("recordings/empty.m4a"))
        assertNull(audio.stopCapture(keep = true))
        var playFailed = false
        audio.playRecording("recordings/empty.m4a") { succeeded -> playFailed = !succeeded }
        assertTrue(playFailed)
        audio.releaseForBackground()
        assertFalse(audio.isCapturing())
    }

    @Test
    fun audioFocusLossReleasesPlaybackAndCapture() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val manager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val audio = AndroidPracticeAudio(context, manager)
        audio.releaseForBackground()
        Shadows.shadowOf(manager)
        assertFalse(audio.isCapturing())
        assertFalse(audio.modelPlayable("audio/missing-model"))
    }

    @Test
    fun completingTheModelReusesThePlayerAndIgnoresRetiredCallbacks() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val factory = RecordingPlayerFactory()
        val audio = preparedAudio(context, factory)
        val driver = AbPlaybackDriver(
            audio = audio,
            modelReference = MODEL_REF,
            recordingReference = RECORDING_REF,
            modelSpeed = { 0.75f },
        )

        driver.startOnce()
        val player = factory.created.single()
        assertTrue(player.started)
        assertEquals(0.75f, player.appliedSpeed)
        val retiredCompletion = player.completionCallback!!
        val retiredError = player.errorCallback!!

        player.complete()
        // UX-A (D85): two created players -> one reset and reused across the model and recording.
        assertEquals(1, factory.created.size)
        assertFalse(player.released)
        assertTrue(player.started)
        assertEquals(1.0f, player.appliedSpeed)
        assertEquals(AbSessionStatus.PLAYING_RECORDING, driver.session().status)

        retiredCompletion()
        retiredError()
        assertFalse(player.released)
        assertEquals(1, player.notifiedCount)

        player.complete()
        assertFalse(player.released)
        assertEquals(1, driver.session().cyclesCompleted)
        assertFalse(driver.session().active)
        audio.releaseForBackground()
        assertTrue(player.released)
    }

    @Test
    fun loopingRecordingCompletionResetsTheSamePlayerForTheNextModel() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val factory = RecordingPlayerFactory()
        val audio = preparedAudio(context, factory)
        val driver = AbPlaybackDriver(
            audio = audio,
            modelReference = MODEL_REF,
            recordingReference = RECORDING_REF,
            modelSpeed = { 1.0f },
        )

        driver.startLoop()
        val player = factory.created.single()
        val modelPath = player.path
        player.complete()
        assertEquals(File(context.filesDir, RECORDING_REF).absolutePath, player.path)
        player.complete()
        // UX-A (D85): three created players -> one, with the original model replayed after the take.
        assertEquals(1, factory.created.size)
        assertEquals(modelPath, player.path)
        assertTrue(player.started)
        assertFalse(player.released)
        assertEquals(AbSessionStatus.PLAYING_MODEL, driver.session().status)
        assertTrue(driver.session().looping)
        audio.releaseForBackground()
    }

    @Test
    fun disconnectBroadcastPausesPlaybackAndTheNextTapReusesThePlayer() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val factory = RecordingPlayerFactory()
        val audio = preparedAudio(context, factory)
        val results = mutableListOf<Boolean>()
        audio.playModel(MODEL_REF) { results += it }
        val player = factory.created.single()
        assertTrue(player.started)

        context.sendBroadcast(Intent(AudioManager.ACTION_AUDIO_BECOMING_NOISY))
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertEquals(1, player.pauses)
        assertEquals(listOf(false), results)
        assertFalse(player.released)

        audio.playModel(MODEL_REF) { results += it }
        assertEquals(1, factory.created.size)
        assertTrue(player.started)
        player.complete()
        assertEquals(listOf(false, true), results)
        audio.releaseForBackground()
    }

    @Test
    fun verifiedPlaybackRefusesMismatchedPackagedBytesEvenWithAMatchingCacheFile() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val factory = RecordingPlayerFactory()
        val audio = preparedAudio(context, factory)
        val reference = "audio/" + context.assets.list("audio")!!.first { it.endsWith(".ogg") }
        val cache = File(context.cacheDir, "models/${reference.replace('/', '_')}")
        val impostor = byteArrayOf(11, 12, 13, 14)
        cache.writeBytes(impostor)
        try {
            audio.preloadVerifiedModel(reference, sha256Hex(impostor))
            val results = mutableListOf<Boolean>()
            audio.playVerifiedModel(reference, sha256Hex(impostor), 1f, {}, { results += it })
            assertEquals(listOf(false), results)
            assertEquals(0, factory.created.size)
        } finally {
            audio.releaseForBackground()
            cache.delete()
        }
    }

    @Test
    fun errorCleanupReleasesOnlyTheFailedPlayer() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val factory = RecordingPlayerFactory()
        val audio = preparedAudio(context, factory)
        writeRecording(context, "recordings/second.m4a")

        audio.playRecording(RECORDING_REF) { succeeded ->
            if (!succeeded) audio.playRecording("recordings/second.m4a") { }
        }
        assertEquals(1, factory.created.size)
        factory.created[0].error()
        assertEquals(2, factory.created.size)
        assertTrue(factory.created[0].released)
        assertFalse(factory.created[1].released)
        assertEquals(1, factory.created[0].notifiedCount)

        factory.created[0].error()
        factory.created[0].complete()
        assertFalse(factory.created[1].released)
    }

    @Test
    fun verifiedPlaybackRepairsCorruptCacheAndPerformsDiskAndDecoderWorkOffMain() {
        val real = ApplicationProvider.getApplicationContext<Context>()
        val reference = "audio/" + real.assets.list("audio")!!.first { it.endsWith(".ogg") }
        val source = real.assets.open(reference).use { it.readBytes() }
        val cache = File(real.cacheDir, "models/${reference.replace('/', '_')}")
        cache.parentFile!!.mkdirs()
        cache.writeBytes(byteArrayOf(9, 8, 7))
        val disk = AtomicReference<Thread>()
        val decoder = AtomicReference<Thread>()
        val started = CountDownLatch(1)
        val observed = object : ContextWrapper(real) {
            override fun getApplicationContext(): Context = this
            override fun getCacheDir(): File {
                disk.set(Thread.currentThread())
                return real.cacheDir
            }
        }
        val player = object : PlaybackPlayer by FakePlaybackPlayer() {
            override fun prepareAsync(onPrepared: () -> Unit) {
                decoder.set(Thread.currentThread())
                onPrepared()
            }
            override fun start() { started.countDown() }
        }
        val audio = AndroidPracticeAudio(observed, playerFactory = PlaybackPlayerFactory { player })
        try {
            audio.playVerifiedModel(reference, sha256Hex(source), 1f, {}, {})
            assertTrue("Verified clip never started", started.await(10, TimeUnit.SECONDS))
            val main = Looper.getMainLooper().thread
            assertTrue(disk.get() != null && disk.get() != main)
            assertEquals(disk.get(), decoder.get())
            assertTrue(cache.readBytes().contentEquals(source))
        } finally {
            audio.releaseForBackground()
            cache.delete()
        }
    }

    @Test
    fun streamedRecordingDigestMatchesStandardSha256AndLeavesMissingFilesNull() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val audio = AndroidPracticeAudio(context)
        val bytes = ByteArray(20_000) { index -> (index % 251).toByte() }
        val file = File(context.filesDir, "recordings/chunked.m4a")
        file.parentFile?.mkdirs()
        file.writeBytes(bytes)
        val expected = MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { byte -> "%02x".format(byte) }
        assertEquals(expected, sha256Hex(bytes))
        assertEquals(expected, sha256File(file, bufferSize = 64))
        assertEquals(expected, audio.recordingDigest("recordings/chunked.m4a"))
        assertNull(audio.recordingDigest("recordings/missing.m4a"))
        val empty = File(context.filesDir, "recordings/empty-digest.m4a")
        empty.writeBytes(byteArrayOf())
        assertNull(audio.recordingDigest("recordings/empty-digest.m4a"))
        assertNull(sha256File(empty))
    }

    @Test
    fun anInterruptionCannotEraseAnActualTrackedStartWhileMainThreadIsBusy() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        writeModelCache(context, MODEL_REF)
        val factory = RecordingPlayerFactory()
        val main = ArrayDeque<() -> Unit>()
        val audio = AndroidPracticeAudio(context, playerFactory = factory, dispatchPlayback = { it() },
            dispatchResult = { main.addLast(it) })
        val events = mutableListOf<String>()
        audio.playModelTracked(MODEL_REF, { events += "started" }) { events += "finished $it" }
        assertTrue(factory.created.single().started)
        audio.stopPlayback()
        while (main.isNotEmpty()) main.removeFirst()()
        assertEquals(listOf("started", "finished false"), events)
    }

    @Test
    fun aSlowRangeAwaitsSeekAndStoppingInvalidatesThePendingStart() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        writeModelCache(context, MODEL_REF)
        val factory = RecordingPlayerFactory().apply { deferPreparation = true }
        val audio = AndroidPracticeAudio(context, playerFactory = factory, dispatchPlayback = { it() }, dispatchResult = { it() },
            schedulePlaybackTick = {})
        audio.playModelRange(MODEL_REF, 0.75f, 2_000, 5_000) {}
        val player = factory.created.single()
        player.delaySeek = true
        player.preparedCallback!!.invoke()
        assertFalse(player.started)
        assertEquals(1.0f, player.appliedSpeed)
        val stale = player.pendingSeek!!
        audio.stopPlayback()
        stale()
        assertFalse(player.started)
        audio.playModelRange(MODEL_REF, 0.75f, 2_000, 5_000) {}
        factory.created.last().apply {
            delaySeek = true
            preparedCallback!!.invoke()
            assertFalse(started)
            pendingSeek!!.invoke()
            assertTrue(started)
            assertEquals(0.75f, appliedSpeed)
        }
        audio.stopPlayback()
    }

    @Test
    fun aRangeStartsAtItsStartReportsItsPositionAndEndsAtItsEnd() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        writeModelCache(context, MODEL_REF)
        val factory = RecordingPlayerFactory()
        val ticks = ArrayDeque<() -> Unit>()
        val audio = AndroidPracticeAudio(context, playerFactory = factory, dispatchPlayback = { it() }, dispatchResult = { it() },
            schedulePlaybackTick = { ticks.addLast(it) })
        var finished: Boolean? = null
        audio.playModelRange(MODEL_REF, 1.0f, 2_000, 5_000) { finished = it }
        val player = factory.created.single()
        assertTrue(player.started)
        assertEquals(2_000, player.seekedTo)
        player.positionMs = 3_000
        ticks.removeFirst()()
        assertEquals(3_000, audio.playbackPositionMs())
        assertNull(finished)
        player.positionMs = 5_050
        ticks.removeFirst()()
        assertEquals(true, finished)
        assertFalse(player.started)
        assertTrue(ticks.isEmpty())
        // A plain play neither seeks nor watches the position.
        audio.playModel(MODEL_REF) {}
        assertEquals(-1, factory.created.last().seekedTo)
        assertTrue(ticks.isEmpty())
    }

    private fun preparedAudio(context: Context, factory: RecordingPlayerFactory): AndroidPracticeAudio {
        writeModelCache(context, MODEL_REF)
        writeRecording(context, RECORDING_REF)
        return AndroidPracticeAudio(context, playerFactory = factory, dispatchPlayback = { it() }, dispatchResult = { it() })
    }

    private fun writeModelCache(context: Context, reference: String) {
        val cached = File(context.cacheDir, "models/${reference.replace('/', '_')}")
        cached.parentFile?.mkdirs()
        cached.writeBytes(byteArrayOf(1, 2, 3, 4))
    }

    private fun writeRecording(context: Context, reference: String) {
        val file = File(context.filesDir, reference)
        file.parentFile?.mkdirs()
        file.writeBytes(byteArrayOf(9, 8, 7, 6))
    }

    private companion object {
        const val MODEL_REF = "audio/model.ogg"
        const val RECORDING_REF = "recordings/take.m4a"
    }
}

internal class RecordingPlayerFactory : PlaybackPlayerFactory {
    var failPrepare = false
    var deferPreparation = false
    val created = mutableListOf<FakePlaybackPlayer>()

    override fun create(): PlaybackPlayer {
        return FakePlaybackPlayer().also {
            it.failPrepare = failPrepare
            it.deferPreparation = deferPreparation
            created += it
        }
    }
}

internal class FakePlaybackPlayer : PlaybackPlayer {
    var failPrepare = false
    var deferPreparation = false
    var path: String? = null
    var appliedSpeed: Float = 1.0f
    var starts: Int = 0
        private set
    var started: Boolean = false
    var released: Boolean = false
    var notifiedCount: Int = 0
    var pauses: Int = 0
        private set
    var completionCallback: (() -> Unit)? = null
        private set
    var errorCallback: (() -> Unit)? = null
        private set
    var preparedCallback: (() -> Unit)? = null
        private set

    override fun reset() {
        check(!released)
        path = null
        started = false
        seekedTo = -1
        appliedSpeed = 1.0f
        completionCallback = null
        errorCallback = null
        preparedCallback = null
    }

    override fun setDataSource(path: String) {
        this.path = path
    }

    override fun setCompletionListener(listener: (() -> Unit)?) {
        completionCallback = listener
    }

    override fun setErrorListener(listener: (() -> Unit)?) {
        errorCallback = listener
    }

    override fun prepareAsync(onPrepared: () -> Unit) {
        check(!failPrepare) { "Decoder could not prepare" }
        if (deferPreparation) preparedCallback = onPrepared else onPrepared()
    }

    override fun setSpeed(speed: Float) {
        appliedSpeed = speed
    }

    var seekedTo: Int = -1
    var positionMs: Int = 0

    var pendingSeek: (() -> Unit)? = null
    var delaySeek = false
    override fun seekTo(positionMs: Int, onSeeked: () -> Unit) {
        seekedTo = positionMs
        this.positionMs = positionMs
        if (delaySeek) pendingSeek = onSeeked else onSeeked()
    }

    override fun currentPositionMs(): Int = positionMs

    override fun start() {
        starts++
        started = true
    }

    override fun pause() {
        pauses++
        started = false
    }

    override fun release() {
        released = true
        completionCallback = null
        errorCallback = null
        preparedCallback = null
    }

    fun complete() {
        val listener = completionCallback ?: return
        notifiedCount += 1
        listener()
    }

    fun error() {
        val listener = errorCallback ?: return
        notifiedCount += 1
        listener()
    }
}
