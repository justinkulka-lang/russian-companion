package dev.russiancompanion.v2.audio

import dev.russiancompanion.domain.practice.PracticeAudio

/**
 * Unscored model playback, slowed playback, local recording, replay, and A/B comparison.
 * Slowed playback is a player speed. It does not rewrite the source clip.
 */
internal class V2ClipSession(
    private val audio: PracticeAudio,
    private val modelReference: String,
    private val saveTake: (String) -> Boolean,
    private val verifiedSha256: String? = null,
) {
    var takeReference: String? = null
        private set

    var modelHeard: Boolean = false
        private set

    var takeHeard: Boolean = false
        private set

    var compared: Boolean = false
        private set

    fun play(
        speed: Float, onStarted: () -> Unit = {}, onFinished: (Boolean) -> Unit = {},
        onInterrupted: () -> Unit = { onFinished(false) },
    ) {
        val boundedSpeed = speed.coerceIn(SLOW_SPEED, NORMAL_SPEED)
        val finished: (Boolean) -> Unit = { succeeded ->
            if (succeeded) modelHeard = true
            onFinished(succeeded)
        }
        val digest = verifiedSha256
        if (digest == null) audio.playModel(modelReference, boundedSpeed, finished)
        else audio.playVerifiedModel(modelReference, digest, boundedSpeed, onStarted, finished, onInterrupted)
    }

    fun recordStart(): Boolean {
        takeReference = null
        takeHeard = false
        compared = false
        return audio.startCapture() != null
    }

    fun recordStop(): String? {
        takeReference = audio.saveCapture(saveTake)
        return takeReference
    }

    fun restoreTake(reference: String?) {
        takeReference = reference
    }

    fun release(background: Boolean = true) {
        if (background) audio.releaseForBackground() else audio.endPanelSession()
        takeReference = null
        takeHeard = false
        compared = false
    }

    fun replay(
        onStarted: () -> Unit = {}, onInterrupted: (() -> Unit)? = null,
        onFinished: (Boolean) -> Unit = {},
    ) {
        val reference = takeReference
        if (reference == null) {
            onFinished(false)
            return
        }
        audio.playRecordingWithStatus(reference, onStarted, { succeeded ->
            if (succeeded) takeHeard = true
            onFinished(succeeded)
        }, onInterrupted ?: { onFinished(false) })
    }

    fun compare(
        speed: Float = SLOW_SPEED, onStarted: () -> Unit = {}, onFinished: (Boolean) -> Unit = {},
        onInterrupted: () -> Unit = { onFinished(false) },
    ) {
        val take = takeReference ?: return
        play(speed, onStarted, onFinished = { played ->
            if (!played || takeReference != take) {
                onFinished(false)
            } else {
                replay(onFinished = { replayed ->
                    if (replayed) compared = true
                    onFinished(replayed)
                }, onInterrupted = onInterrupted)
            }
        }, onInterrupted = onInterrupted)
    }

    private companion object {
        const val SLOW_SPEED = 0.75f
        const val NORMAL_SPEED = 1.0f
    }
}
