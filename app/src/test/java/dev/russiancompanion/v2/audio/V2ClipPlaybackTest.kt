package dev.russiancompanion.v2.audio

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.data.audio.AndroidPracticeAudio
import dev.russiancompanion.data.audio.RecordingPlayerFactory
import dev.russiancompanion.domain.practice.PracticeAudio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class V2ClipPlaybackTest {
    @Test
    fun bundledClipPlaysRecordsAndReplaysWithoutChangingTheSource() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val clip = context.assets.list("audio").orEmpty().first { it.endsWith(".ogg") }
        val model = "audio/$clip"
        val sourceBefore = context.assets.open(model).use { it.readBytes() }
        assertTrue(sourceBefore.isNotEmpty())
        val factory = RecordingPlayerFactory()
        // The fake player prepares synchronously. Keep the timeout on the same test
        // dispatcher too, and verify each preparation cancels it before playback.
        var timeout: (() -> Unit)? = null
        val engine = AndroidPracticeAudio(
            context, playerFactory = factory, dispatchPlayback = { it() }, dispatchResult = { it() },
            schedulePreparationTimeout = { action ->
                check(timeout == null)
                timeout = action
                val cancel: () -> Unit = { if (timeout === action) timeout = null }
                cancel
            },
        )
        val audio = TakeAudio(engine, context)
        val session = V2ClipSession(audio, model, saveTake = { true })

        // UX-A (D85): old: new player per tap; new: shared player reused and reset.
        session.play(1.0f)
        val player = factory.created.single()
        assertEquals(1.0f, player.appliedSpeed)
        player.complete()
        session.play(0.75f)
        assertEquals(0.75f, player.appliedSpeed)
        player.complete()

        val sourceAfter = context.assets.open(model).use { it.readBytes() }
        assertTrue(sourceBefore.contentEquals(sourceAfter))
        val cached = File(context.cacheDir, "models/${model.replace('/', '_')}")
        assertTrue(cached.readBytes().contentEquals(sourceBefore))
        assertTrue(session.modelHeard)

        assertTrue(session.recordStart())
        val take = session.recordStop()
        assertNotNull(take)
        assertTrue(engine.recordingReadable(take!!))
        session.replay()
        player.complete()
        assertTrue(session.takeHeard)
        assertTrue(player.path!!.endsWith("v2-take.m4a"))

        val outcomes = mutableListOf<Boolean>()
        session.compare(0.75f, onFinished = { outcomes.add(it) })
        assertEquals(0.75f, player.appliedSpeed)
        assertEquals(cached.absolutePath, player.path)
        assertTrue(timeout == null)
        player.complete()
        assertTrue(outcomes.isEmpty())
        assertTrue(player.path!!.endsWith("v2-take.m4a"))
        assertTrue(timeout == null)
        player.complete()
        assertEquals(listOf(true), outcomes)
        assertTrue(session.compared)
        assertTrue(session.takeHeard)
        assertEquals(1.0f, player.appliedSpeed)
        assertEquals(1, factory.created.size)
        val sourceAfterCompare = context.assets.open(model).use { it.readBytes() }
        assertTrue(sourceBefore.contentEquals(sourceAfterCompare))
        assertTrue(cached.readBytes().contentEquals(sourceBefore))
        val names = V2ClipSession::class.java.declaredFields.map { it.name } +
            V2ClipSession::class.java.declaredMethods.map { it.name }
        assertTrue(names.none { it.contains("score", ignoreCase = true) })
        assertFalse(names.any { it.contains("pronunciation", ignoreCase = true) })
    }
}

private class TakeAudio(
    private val real: AndroidPracticeAudio,
    private val context: Context,
) : PracticeAudio by real {
    private var captured: String? = null

    override fun startCapture(): String? {
        val directory = File(context.filesDir, "recordings")
        if (!directory.exists() && !directory.mkdirs()) return null
        val file = File(directory, "v2-take.m4a")
        file.writeBytes(byteArrayOf(4, 5, 6, 7))
        captured = "recordings/${file.name}"
        return captured
    }

    override fun saveCapture(persist: (String) -> Boolean): String? =
        stopCapture(keep = true)?.takeIf(persist)

    override fun stopCapture(keep: Boolean): String? {
        val reference = captured
        if (!keep) {
            reference?.let { File(context.filesDir, it).delete() }
            captured = null
            return null
        }
        return reference?.takeIf { real.recordingReadable(it) }
    }
}
