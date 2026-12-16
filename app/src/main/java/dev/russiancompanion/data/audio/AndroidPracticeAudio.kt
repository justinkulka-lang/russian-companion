package dev.russiancompanion.data.audio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaRecorder
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import androidx.core.content.ContextCompat
import dev.russiancompanion.v2.backup.BackupWorkRegistry
import dev.russiancompanion.domain.practice.PracticeAudio
import dev.russiancompanion.domain.practice.SPEAKING_DRAFT
import dev.russiancompanion.domain.progress.sha256File
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

internal class AndroidPracticeAudio(
    private val context: Context,
    private val audioManager: AudioManager = context.applicationContext
        .getSystemService(Context.AUDIO_SERVICE) as AudioManager,
    playerFactory: PlaybackPlayerFactory = PlaybackPlayerFactory { MediaPlaybackPlayer() },
    private val recorderFactory: () -> MediaRecorder = { createRecorder(context.applicationContext) },
    private val dispatchPlayback: (() -> Unit) -> Unit = { task -> playbackHandler.post { task() } },
    private val dispatchResult: (() -> Unit) -> Unit = { task -> mainHandler.post { task() } },
    schedulePreparationTimeout: (() -> Unit) -> (() -> Unit) = ::scheduleTimeout,
    private val schedulePlaybackTick: (() -> Unit) -> Unit = { task -> playbackHandler.postDelayed({ task() }, TICK_MS) },
) : PracticeAudio {
    private val positionMs = java.util.concurrent.atomic.AtomicInteger(-1)
    private val appContext: Context
        get() = context.applicationContext
    private val playback = SequentialPlayback(playerFactory, schedulePreparationTimeout)
    // Accessed only on the playback looper. Cache reuse still checks the file's digest.
    private val verifiedAssets = mutableSetOf<Pair<String, String>>()
    private val noisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != AudioManager.ACTION_AUDIO_BECOMING_NOISY) return
            playbackRequest.incrementAndGet()
            endPlaybackFocus()
            dispatchPlayback { playback.pause() }
        }
    }
    private var noisyReceiverRegistered = false
    private val playbackRequest = AtomicLong()
    private val captureLock = Any()
    private data class Capture(val recorder: MediaRecorder, val file: File, val replayGeneration: Long, val reference: String)
    private var capture: Capture? = null
    private var replayGeneration = 0L
    private var replayTake: File? = null
    private var hasFocus: Boolean = false
    private val packagedAssets: Set<String> by lazy { listPackagedAssets() }
    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        if (change == AudioManager.AUDIOFOCUS_LOSS ||
            change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT ||
            change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK
        ) {
            releaseForBackground()
        }
    }
    private val focusRequest: AudioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )
        .setOnAudioFocusChangeListener(focusListener)
        .build()

    override fun modelPlayable(localAudioReference: String): Boolean {
        if (localAudioReference.isBlank()) return false
        if (localAudioReference in packagedAssets) return true
        return try {
            appContext.assets.open(localAudioReference).use { input -> input.read() >= 0 }
        } catch (_: IOException) {
            false
        }
    }

    override fun playableReferences(references: Collection<String>): Set<String> {
        return references.filterTo(linkedSetOf(), ::modelPlayable)
    }

    override fun recordingReadable(localFileReference: String): Boolean {
        val file = recordingFile(localFileReference)
        return file.isFile && file.length() > 0L
    }

    override fun playModel(localAudioReference: String, onFinished: (Boolean) -> Unit) {
        playModel(localAudioReference, 1.0f, onFinished)
    }

    override fun playModel(localAudioReference: String, speed: Float, onFinished: (Boolean) -> Unit) {
        playFile(speed.coerceIn(0.75f, 1.0f), { cacheModel(localAudioReference, null) }, {}, onFinished)
    }

    override fun playModelTracked(localAudioReference: String, onStarted: () -> Unit, onFinished: (Boolean) -> Unit) {
        playFile(1.0f, { cacheModel(localAudioReference, null) }, onStarted, onFinished, trackStart = true)
    }

    override fun playModelRange(localAudioReference: String, speed: Float, startMs: Int, endMs: Int, onFinished: (Boolean) -> Unit) {
        playFile(speed.coerceIn(0.75f, 1.0f), { cacheModel(localAudioReference, null) }, {}, onFinished,
            startMs = startMs.coerceAtLeast(0), endMs = endMs, watch = true)
    }

    override fun playbackPositionMs(): Int = positionMs.get()

    override fun playVerifiedModel(
        localAudioReference: String, sha256: String, speed: Float,
        onStarted: () -> Unit, onFinished: (Boolean) -> Unit, onInterrupted: () -> Unit,
    ) {
        playFile(speed.coerceIn(0.75f, 1.0f), { cacheModel(localAudioReference, sha256) },
            onStarted, onFinished, onInterrupted)
    }

    override fun preloadVerifiedModel(localAudioReference: String, sha256: String) {
        dispatchPlayback { cacheModel(localAudioReference, sha256) }
    }

    private fun playFile(
        speed: Float, file: () -> File?, onStarted: () -> Unit, onFinished: (Boolean) -> Unit,
        onInterrupted: () -> Unit = { onFinished(false) },
        startMs: Int = 0,
        endMs: Int = 0,
        watch: Boolean = false,
        trackStart: Boolean = false,
    ) {
        positionMs.set(-1)
        if (!requestFocus()) {
            onFinished(false)
            return
        }
        if (!observeAudioDisconnects()) {
            endPlaybackFocus()
            onFinished(false)
            return
        }
        val request = playbackRequest.incrementAndGet()
        fun settle(notify: () -> Unit) {
            dispatchResult {
                if (request == playbackRequest.get()) endPlaybackFocus()
                notify()
            }
        }
        dispatchPlayback {
            fun current() = request == playbackRequest.get()
            if (!current()) {
                settle(onInterrupted)
                return@dispatchPlayback
            }
            val available = file()
            if (!current()) {
                settle(onInterrupted)
            } else if (available == null) {
                playback.stop()
                settle { onFinished(false) }
            } else {
                playback.play(available.absolutePath, speed, canStart = ::current,
                    // For a one-play item the start is a fact even if Stop arrives
                    // before the main looper handles its next callback.
                    onStarted = {
                        if (trackStart) onStarted() else dispatchResult { if (current()) onStarted() }
                    },
                    onFinished = { succeeded -> settle { if (watch && !current()) onInterrupted() else onFinished(succeeded) } },
                    onInterrupted = { settle(onInterrupted) },
                    startMs = startMs,
                )
                if (watch) watchPosition(::current, endMs)
            }
        }
    }

    /** On the playback looper: keeps [positionMs] current and ends a range at [endMs]. */
    private fun watchPosition(current: () -> Boolean, endMs: Int) {
        if (!current() || !playback.isActive) return
        val at = playback.positionMs()
        if (at >= 0) positionMs.set(at)
        if (endMs > 0 && at >= endMs) {
            playback.complete()
            return
        }
        schedulePlaybackTick { watchPosition(current, endMs) }
    }

    private fun observeAudioDisconnects(): Boolean {
        if (noisyReceiverRegistered) return true
        return runCatching {
            ContextCompat.registerReceiver(appContext, noisyReceiver,
                IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY), ContextCompat.RECEIVER_NOT_EXPORTED)
            noisyReceiverRegistered = true
        }.isSuccess
    }

    private fun endPlaybackFocus() {
        if (noisyReceiverRegistered) {
            appContext.unregisterReceiver(noisyReceiver)
            noisyReceiverRegistered = false
        }
        if (!isCapturing()) abandonFocus()
    }

    override fun recordingBytes(localFileReference: String): Long? {
        val file = recordingFile(localFileReference)
        return file.takeIf { it.isFile && it.length() > 0L }?.length()
    }

    override fun recordingDigest(localFileReference: String): String? {
        return sha256File(recordingFile(localFileReference))
    }

    override fun playRecording(localFileReference: String, onFinished: (Boolean) -> Unit) =
        playRecordingWithStatus(localFileReference, {}, onFinished, { onFinished(false) })

    override fun playRecordingWithStatus(
        localFileReference: String, onStarted: () -> Unit, onFinished: (Boolean) -> Unit, onInterrupted: () -> Unit,
    ) {
        playFile(RECORDING_SPEED, {
            recordingFile(localFileReference).takeIf { it.isFile && it.length() > 0L }
        }, onStarted, onFinished, onInterrupted)
    }

    override fun stopPlayback() {
        playbackRequest.incrementAndGet()
        endPlaybackFocus()
        dispatchPlayback { playback.stop() }
    }

    override fun endPanelSession() {
        stopCapture(keep = false)
        stopPlayback()
        releaseReplayTake()
    }

    override fun releaseForBackground() {
        stopCapture(keep = false)
        playbackRequest.incrementAndGet()
        endPlaybackFocus()
        dispatchPlayback { playback.release() }
        releaseReplayTake()
    }

    override fun startCapture(): String? = startRecorder(appContext.filesDir, "$RECORDINGS_DIR/${UUID.randomUUID()}.m4a")

    override fun startSpeakingCapture(): String? = startRecorder(appContext.noBackupFilesDir, SPEAKING_DRAFT)

    private fun startRecorder(root: File, reference: String): String? {
        stopCapture(keep = false)
        releaseReplayTake()
        if (!requestFocus()) return null
        val file = File(root, reference)
        val directory = file.parentFile!!
        if (!directory.exists() && !directory.mkdirs()) {
            abandonFocus()
            return null
        }
        BackupWorkRegistry.holdRecordings(listOf(file))
        var mediaRecorder: MediaRecorder? = null
        val created = try {
            val active = recorderFactory()
            mediaRecorder = active
            active.setAudioSource(MediaRecorder.AudioSource.MIC)
            active.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            active.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            active.setOutputFile(file.absolutePath)
            active.prepare()
            active.start()
            synchronized(captureLock) { capture = Capture(active, file, replayGeneration, reference) }
            true
        } catch (_: Exception) {
            releaseRecorder(mediaRecorder)
            file.delete()
            BackupWorkRegistry.releaseRecordings(listOf(file))
            abandonFocus()
            false
        }
        if (!created) return null
        return reference
    }

    override fun stopCapture(keep: Boolean): String? =
        takeCapture()?.let { finishCapture(it, keep) { true } }

    override fun saveCapture(persist: (String) -> Boolean): String? =
        prepareCaptureSave(persist)()

    override fun prepareCaptureSave(persist: (String) -> Boolean): () -> String? {
        // Detach the take before leaving the click handler. Panel/background cleanup can no longer stop it.
        val pending = AtomicReference(takeCapture())
        return { pending.getAndSet(null)?.let { finishCapture(it, keep = true, retainForReplay = true, persist = persist) } }
    }

    private fun takeCapture(): Capture? = synchronized(captureLock) {
        capture.also { capture = null }
    }

    private fun finishCapture(
        capture: Capture,
        keep: Boolean,
        retainForReplay: Boolean = false,
        persist: (String) -> Boolean,
    ): String? {
        val file = capture.file
        var saved = false
        try {
            // Release the recorder before validating or registering the finished file.
            try {
                capture.recorder.stop()
            } finally {
                releaseRecorder(capture.recorder)
            }
            if (!keep || !file.isFile || file.length() == 0L) return null
            val reference = capture.reference
            saved = persist(reference)
            return reference.takeIf { saved }
        } catch (_: Exception) {
            return null
        } finally {
            if (!saved) file.delete()
            if (capture.reference == SPEAKING_DRAFT) abandonFocus()
            if (capture.reference == SPEAKING_DRAFT || !saved || !retainForReplay || !retainReplayTake(capture)) {
                BackupWorkRegistry.releaseRecordings(listOf(file))
            }
        }
    }

    private fun retainReplayTake(capture: Capture): Boolean {
        val previous = synchronized(captureLock) {
            if (capture.replayGeneration != replayGeneration) return false
            // Transfer the active capture's lease to the take the panel can replay.
            replayTake.also { replayTake = capture.file }
        }
        previous?.let { BackupWorkRegistry.releaseRecordings(listOf(it)) }
        return true
    }

    private fun releaseReplayTake() {
        val file = synchronized(captureLock) {
            replayGeneration++
            replayTake.also { replayTake = null }
        }
        file?.let { BackupWorkRegistry.releaseRecordings(listOf(it)) }
    }

    override fun isCapturing(): Boolean = synchronized(captureLock) { capture != null }

    private fun requestFocus(): Boolean {
        val granted = audioManager.requestAudioFocus(focusRequest) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        hasFocus = granted
        return granted
    }

    private fun abandonFocus() {
        if (!hasFocus) return
        audioManager.abandonAudioFocusRequest(focusRequest)
        hasFocus = false
    }

    private fun listPackagedAssets(): Set<String> {
        return try {
            listAssets("audio").toSet()
        } catch (_: IOException) {
            emptySet()
        }
    }

    private fun listAssets(directory: String): List<String> {
        val names = appContext.assets.list(directory) ?: return emptyList()
        return names.flatMap { name ->
            val path = "$directory/$name"
            val children = appContext.assets.list(path)
            if (children.isNullOrEmpty()) listOf(path) else listAssets(path)
        }
    }

    private fun cacheModel(reference: String, expectedSha256: String?): File? {
        val directory = File(appContext.cacheDir, "models")
        val cached = File(directory, reference.replace('/', '_'))
        fun valid(file: File): Boolean = if (expectedSha256 == null) {
            file.isFile && file.length() > 0L
        } else {
            sha256File(file) == expectedSha256
        }

        var temporary: File? = null
        return try {
            val verifiedAsset = expectedSha256?.let { reference to it }
            // On first use check the packaged bytes even when a cache file already exists.
            if ((verifiedAsset == null || verifiedAsset in verifiedAssets) && valid(cached)) return cached
            directory.mkdirs()
            val staging = File.createTempFile("clip-", ".tmp", directory)
            temporary = staging
            appContext.assets.open(reference).use { input ->
                staging.outputStream().use { output -> input.copyTo(output) }
            }
            if (!valid(staging)) return null
            Files.move(staging.toPath(), cached.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            if (verifiedAsset != null) verifiedAssets += verifiedAsset
            cached
        } catch (_: IOException) {
            null
        } finally {
            temporary?.delete()
        }
    }

    private fun releaseRecorder(active: MediaRecorder?) {
        try {
            active?.release()
        } catch (_: Exception) {
            // The recorder is already unusable.
        }
    }

    private fun recordingFile(localFileReference: String): File {
        val root = if (localFileReference.startsWith("speaking/")) appContext.noBackupFilesDir else appContext.filesDir
        return File(root, localFileReference)
    }

    private companion object {
        val playbackHandler: Handler by lazy {
            val worker = HandlerThread("russian-companion-playback").apply { start() }
            Handler(worker.looper)
        }
        val mainHandler: Handler by lazy { Handler(Looper.getMainLooper()) }

        fun scheduleTimeout(onTimeout: () -> Unit): () -> Unit {
            val timeout = Runnable(onTimeout)
            playbackHandler.postDelayed(timeout, 8_000L)
            return { playbackHandler.removeCallbacks(timeout) }
        }

        @Suppress("DEPRECATION")
        fun createRecorder(context: Context): MediaRecorder =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()

        const val RECORDINGS_DIR = "recordings"
        const val RECORDING_SPEED = 1.0f
        const val TICK_MS = 120L
    }
}
