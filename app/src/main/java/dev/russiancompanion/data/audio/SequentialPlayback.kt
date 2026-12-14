package dev.russiancompanion.data.audio

import android.media.AudioAttributes
import android.media.MediaPlayer

internal fun interface PlaybackPlayerFactory {
    fun create(): PlaybackPlayer
}

internal interface PlaybackPlayer {
    fun reset()
    fun setDataSource(path: String)
    fun setCompletionListener(listener: (() -> Unit)?)
    fun setErrorListener(listener: (() -> Unit)?)
    fun prepareAsync(onPrepared: () -> Unit)
    fun setSpeed(speed: Float)
    fun seekTo(positionMs: Int, onSeeked: () -> Unit) = onSeeked()
    fun currentPositionMs(): Int = 0
    fun start()
    fun pause()
    fun release()
}

internal class MediaPlaybackPlayer(
    private val player: MediaPlayer = MediaPlayer(),
) : PlaybackPlayer {
    override fun reset() {
        player.setOnSeekCompleteListener(null)
        player.reset()
    }

    override fun setDataSource(path: String) {
        player.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )
        player.setDataSource(path)
    }

    override fun setCompletionListener(listener: (() -> Unit)?) {
        player.setOnCompletionListener(listener?.let { callback -> MediaPlayer.OnCompletionListener { callback() } })
    }

    override fun setErrorListener(listener: (() -> Unit)?) {
        player.setOnErrorListener(listener?.let { callback ->
            MediaPlayer.OnErrorListener { _, _, _ -> callback(); true }
        })
    }

    override fun prepareAsync(onPrepared: () -> Unit) {
        player.setOnPreparedListener {
            player.setOnPreparedListener(null)
            onPrepared()
        }
        player.prepareAsync()
    }

    override fun setSpeed(speed: Float) {
        player.playbackParams = player.playbackParams.setSpeed(speed)
    }

    override fun seekTo(positionMs: Int, onSeeked: () -> Unit) {
        player.setOnSeekCompleteListener {
            player.setOnSeekCompleteListener(null)
            onSeeked()
        }
        player.seekTo(positionMs.toLong(), MediaPlayer.SEEK_CLOSEST)
    }
    override fun currentPositionMs(): Int = player.currentPosition
    override fun start() = player.start()
    override fun pause() = player.pause()
    override fun release() = player.release()
}

/** Owns a reusable player on the playback looper. Callbacks and timeouts belong to one attempt. */
internal class SequentialPlayback(
    private val factory: PlaybackPlayerFactory,
    private val scheduleTimeout: (() -> Unit) -> (() -> Unit),
) {
    private class Attempt(
        val finished: (Boolean) -> Unit,
        val interrupted: () -> Unit,
    ) {
        var started = false
        var cancelTimeout: (() -> Unit)? = null
    }

    private var player: PlaybackPlayer? = null
    private var active: Attempt? = null

    fun play(
        path: String,
        speed: Float,
        canStart: () -> Boolean,
        onStarted: () -> Unit,
        onFinished: (Boolean) -> Unit,
        onInterrupted: () -> Unit,
        startMs: Int = 0,
    ) {
        stop()
        if (!canStart()) {
            onInterrupted()
            return
        }
        val attempt = Attempt(onFinished, onInterrupted)
        active = attempt
        try {
            val current = player?.also { it.reset() } ?: factory.create().also { player = it }
            current.setDataSource(path)
            current.setCompletionListener {
                if (active === attempt) finish(attempt, succeeded = true)
            }
            current.setErrorListener { fail(attempt) }
            attempt.cancelTimeout = scheduleTimeout { fail(attempt) }
            fun begin() {
                if (active !== attempt || attempt.started) return
                if (!canStart()) return stop()
                try {
                    attempt.cancelTimeout?.invoke()
                    attempt.cancelTimeout = null
                    // Setting non-zero playback parameters can itself start a prepared player.
                    current.setSpeed(speed)
                    current.start()
                    attempt.started = true
                    onStarted()
                } catch (_: Exception) {
                    fail(attempt)
                }
            }
            current.prepareAsync {
                if (active === attempt && !attempt.started) {
                    try {
                        if (startMs > 0 && canStart()) current.seekTo(startMs, ::begin) else begin()
                    } catch (_: Exception) {
                        fail(attempt)
                    }
                }
            }
        } catch (_: Exception) {
            fail(attempt)
        }
    }

    val isActive: Boolean get() = active != null

    /** Where the started attempt is playing, or -1 before it starts. */
    fun positionMs(): Int {
        val attempt = active ?: return -1
        if (!attempt.started) return -1
        return runCatching { player?.currentPositionMs() }.getOrNull() ?: -1
    }

    /** Ends the active attempt as a normal finish (used when a range reaches its end). */
    fun complete() {
        val attempt = active ?: return
        resetPlayer()
        finish(attempt, succeeded = true)
    }

    fun pause() {
        val attempt = active ?: return
        if (attempt.started) {
            if (runCatching { player?.pause() }.isFailure) releasePlayer()
        } else {
            resetPlayer()
        }
        interrupt(attempt)
    }

    fun stop() {
        val attempt = active ?: return
        resetPlayer()
        interrupt(attempt)
    }

    fun release() {
        val attempt = active
        releasePlayer()
        if (attempt != null) interrupt(attempt)
    }

    private fun fail(attempt: Attempt) {
        if (active !== attempt) return
        releasePlayer()
        finish(attempt, succeeded = false)
    }

    private fun finish(attempt: Attempt, succeeded: Boolean) {
        deactivate(attempt)
        attempt.finished(succeeded)
    }

    private fun interrupt(attempt: Attempt) {
        deactivate(attempt)
        attempt.interrupted()
    }

    private fun deactivate(attempt: Attempt) {
        active = null
        attempt.cancelTimeout?.invoke()
        player?.setCompletionListener(null)
        player?.setErrorListener(null)
    }

    private fun resetPlayer() {
        if (runCatching { player?.reset() }.isFailure) releasePlayer()
    }

    private fun releasePlayer() {
        val current = player
        player = null
        runCatching { current?.release() }
    }
}
