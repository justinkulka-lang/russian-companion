package dev.russiancompanion

import android.app.Application
import android.os.StatFs
import java.util.concurrent.Executors
import java.time.LocalDateTime
import dev.russiancompanion.data.appearance.AppearanceStore
import dev.russiancompanion.data.audio.AndroidPracticeAudio
import dev.russiancompanion.data.export.openAppRecording
import dev.russiancompanion.data.local.LocalStore
import dev.russiancompanion.data.navigation.RoomNavigationGateway
import dev.russiancompanion.domain.navigation.NavigationGateway
import dev.russiancompanion.domain.practice.PracticeAudio
import dev.russiancompanion.v2.audio.LessonAudio
import dev.russiancompanion.v2.audio.V2AudioVerificationRegistry
import dev.russiancompanion.v2.audio.VerifiedWordAudio
import dev.russiancompanion.v2.audio.readCatalogAudioMetadata
import dev.russiancompanion.v2.curriculum.V2CurriculumPack
import dev.russiancompanion.v2.curriculum.V2PackLoader
import kotlinx.serialization.json.Json

class RussianCompanionApplication : Application() {
    // The packaged curriculum is immutable for this process. A rotation during the blocking parse
    // must wait for the same load. Synchronized lazy retries if the initializer threw.
    internal val curriculum: V2CurriculumPack by lazy { V2PackLoader.load(this) }

    internal val practiceAudio: PracticeAudio by lazy { AndroidPracticeAudio(this) }

    internal val appearanceStore: AppearanceStore by lazy { AppearanceStore.onDisk(this) }

    internal var localStore: LocalStore? = null
        private set

    var localDataFailedToOpen: Boolean = false
        private set

    private val openLock = Any()
    private val startup = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "russian-companion-startup").apply { isDaemon = true }
    }
    private var storeOpenAttempted = false

    override fun onCreate() {
        super.onCreate()
        startup.execute { awaitLocalStore() }
    }

    /**
     * File-database tests own `russian-companion.db`. Startup opens that same file
     * on a background thread and would reseed the packaged catalog under them.
     * Waiting here finishes that open, and closing the store leaves [localStore]
     * set so startup does not open the file again.
     */
    internal fun closeStartupStoreForTests() {
        awaitLocalStore()?.close()
    }

    internal fun awaitLocalStore(force: Boolean = false): LocalStore? {
        if (force) {
            retryOpen()
            return localStore
        }
        synchronized(openLock) {
            if (localStore != null) return localStore
            if (storeOpenAttempted && localDataFailedToOpen) return null
            storeOpenAttempted = true
            openStore()
            return localStore
        }
    }

    internal fun loadLessonAudio(pack: V2CurriculumPack): LessonAudio? = runCatching {
        val registry = Json.decodeFromString<V2AudioVerificationRegistry>(
            assets.open("content/audio-verification.json").bufferedReader().use { it.readText() },
        )
        val catalog = assets.open("content/bundled-content.json").bufferedReader().use { it.readText() }
        val clips = VerifiedWordAudio.fromCatalogMetadata(registry, pack, readCatalogAudioMetadata(catalog))
        val store = checkNotNull(localStore)
        LessonAudio(
            practiceAudio, clips,
            saveTake = { step, clip, reference ->
                store.saveLessonRecording(step, clip, reference, LocalDateTime.now().toString())
                true
            },
            latestTake = store::latestLessonRecording,
        )
    }.getOrNull()

    internal fun gateway(): NavigationGateway? {
        val store = localStore ?: return null
        return RoomNavigationGateway(
            store,
            { LocalStore.readPackagedSeed(this) },
            practiceAudio,
            openRecording = { reference -> openAppRecording(this, reference) },
            readCatalogNotice = { LocalStore.readPackagedCatalogNotice(this) },
            readLicenseNotices = { LocalStore.readPackagedLicenseNotices(this) },
            availableBytes = {
                try {
                    StatFs(filesDir.absolutePath).availableBytes
                } catch (_: Exception) {
                    null
                }
            },
            applicationVersion = BuildConfig.VERSION_NAME,
        )
    }

    internal fun retryOpen(): NavigationGateway? {
        synchronized(openLock) {
            val opened = try {
                LocalStore.open(this)
            } catch (_: Exception) {
                localDataFailedToOpen = localStore == null
                storeOpenAttempted = true
                return gateway()
            }
            val previous = localStore
            localStore = opened
            if (previous != null && previous != opened) previous.close()
            localDataFailedToOpen = false
            storeOpenAttempted = true
            return gateway()
        }
    }

    private fun openStore() {
        try {
            localStore = LocalStore.open(this)
            localDataFailedToOpen = false
        } catch (_: Exception) {
            localStore = null
            localDataFailedToOpen = true
        }
    }
}
