package dev.russiancompanion.domain.practice

internal const val SPEAKING_DRAFT = "speaking/pending.m4a"

internal interface PracticeAudio {
    fun startSpeakingCapture(): String? = null

    fun modelPlayable(localAudioReference: String): Boolean

    fun playableReferences(references: Collection<String>): Set<String> {
        return references.filterTo(linkedSetOf(), ::modelPlayable)
    }

    fun recordingReadable(localFileReference: String): Boolean

    fun playModel(localAudioReference: String, onFinished: (Boolean) -> Unit)

    fun playModel(localAudioReference: String, speed: Float, onFinished: (Boolean) -> Unit) {
        playModel(localAudioReference, onFinished)
    }

    /**
     * Plays part of a bundled recording, from [startMs] to [endMs] (0 or less = to the end). Engines without seeking
     * play the whole file.
     */
    fun playModelRange(localAudioReference: String, speed: Float, startMs: Int, endMs: Int, onFinished: (Boolean) -> Unit) {
        playModel(localAudioReference, speed, onFinished)
    }

    /**
     * Plays a bundled recording and reports when sound actually starts, so a caller can tell a clip that never started
     * from one that was cut off. The start callback may run on the playback thread. Only record state there.
     * Engines that cannot tell report the start at once.
     */
    fun playModelTracked(localAudioReference: String, onStarted: () -> Unit, onFinished: (Boolean) -> Unit) {
        onStarted()
        playModel(localAudioReference, onFinished)
    }

    /** The position of the recording now playing, in milliseconds, or -1 when unknown. */
    fun playbackPositionMs(): Int = -1

    fun playVerifiedModel(
        localAudioReference: String,
        sha256: String,
        speed: Float,
        onStarted: () -> Unit,
        onFinished: (Boolean) -> Unit,
        onInterrupted: () -> Unit = { onFinished(false) },
    ) = onFinished(false)

    fun preloadVerifiedModel(localAudioReference: String, sha256: String) = Unit

    fun playRecording(localFileReference: String, onFinished: (Boolean) -> Unit)

    fun playRecordingWithStatus(
        localFileReference: String,
        onStarted: () -> Unit,
        onFinished: (Boolean) -> Unit,
        onInterrupted: () -> Unit,
    ) {
        onStarted()
        playRecording(localFileReference, onFinished)
    }

    fun recordingBytes(localFileReference: String): Long? = null

    fun recordingDigest(localFileReference: String): String? = null

    fun stopPlayback()

    fun endPanelSession() {
        stopPlayback()
        stopCapture(keep = false)
    }

    fun releaseForBackground() {
        stopPlayback()
        stopCapture(keep = false)
    }

    /** Starts a capture and returns its private file reference, or null when capture does not start. */
    fun startCapture(): String?

    /**
     * Stops the current capture.
     * When [keep] is true and the file is readable, returns that file reference.
     */
    fun stopCapture(keep: Boolean): String?

    /** Finish a capture and publish its reference only if persistence succeeds. */
    fun saveCapture(persist: (String) -> Boolean): String? =
        stopCapture(keep = true)?.takeIf { recordingReadable(it) && persist(it) }

    /** Claim the current capture and return work that can finish it on a worker thread. */
    fun prepareCaptureSave(persist: (String) -> Boolean): () -> String? = { saveCapture(persist) }

    fun isCapturing(): Boolean = false
}

internal data class PracticeProgress(
    val modelPlayable: Boolean,
    val modelPlayed: Boolean,
    val hasReadableRecording: Boolean,
    val modelReplayedAfterRecording: Boolean,
    val userRecordingPlayed: Boolean,
    val microphoneGranted: Boolean,
    val alreadyCompleted: Boolean,
)

internal data class PracticeWriteAdmission(
    val accepted: Boolean,
    val reason: String? = null,
)

internal data class StoredRecordingRef(
    val audioModelId: String,
    val localFileReference: String,
    val completed: Boolean,
)

/**
 * Recording begins only after a playable licensed model has been heard and
 * the microphone is granted. A recording-only substitute is never offered.
 * A completed readable take cannot be replaced; an unreadable take can.
 */
internal fun canStartRecording(progress: PracticeProgress): Boolean {
    if (!progress.modelPlayable || !progress.modelPlayed || !progress.microphoneGranted) return false
    if (!progress.hasReadableRecording) return true
    return !progress.alreadyCompleted
}

/**
 * Completion requires the A/B sequence against a playable model and a
 * readable local recording. It never depends on a pronunciation score.
 */
internal fun canCompletePractice(progress: PracticeProgress): Boolean {
    return progress.modelPlayable &&
        progress.modelPlayed &&
        progress.hasReadableRecording &&
        progress.modelReplayedAfterRecording &&
        progress.userRecordingPlayed &&
        !progress.alreadyCompleted
}

internal fun recordingCommitAccepted(
    modelEligible: Boolean,
    localFileReference: String,
    requestedCompleted: Boolean,
): PracticeWriteAdmission {
    if (!modelEligible) return PracticeWriteAdmission(false, "ineligible-model")
    if (localFileReference.isBlank()) return PracticeWriteAdmission(false, "file-required")
    if (requestedCompleted) return PracticeWriteAdmission(false, "completion-not-committed")
    return PracticeWriteAdmission(true)
}

internal fun listenCompletionAccepted(
    modelEligible: Boolean,
    expectedAudioModelId: String,
    recording: StoredRecordingRef?,
): PracticeWriteAdmission {
    if (!modelEligible) return PracticeWriteAdmission(false, "ineligible-model")
    if (recording == null) return PracticeWriteAdmission(false, "recording-required")
    if (recording.audioModelId != expectedAudioModelId) {
        return PracticeWriteAdmission(false, "wrong-model")
    }
    if (recording.localFileReference.isBlank()) {
        return PracticeWriteAdmission(false, "file-required")
    }
    if (recording.completed) return PracticeWriteAdmission(false, "already-completed")
    return PracticeWriteAdmission(true)
}

internal data class ListenPlanRef(
    val id: String,
    val segmentId: String,
    val audioModelIds: List<String>,
)

internal fun listenPlanPrescribing(
    plans: List<ListenPlanRef>,
    activeSegmentId: String?,
    audioModelId: String,
): ListenPlanRef? {
    if (activeSegmentId == null || audioModelId.isBlank()) return null
    return plans.firstOrNull { plan ->
        plan.segmentId == activeSegmentId && audioModelId in plan.audioModelIds
    }
}

internal fun completedRecordingCountsTowardPlan(recording: StoredRecordingRef): Boolean {
    return recording.completed && recording.localFileReference.isNotBlank()
}

/**
 * A listen plan completes only when every prescribed model has a valid
 * completed recording, including the model being completed now. Library
 * audio outside the prescription never satisfies the plan.
 */
internal fun listenPlanSatisfiedByCompletions(
    prescribedAudioModelIds: List<String>,
    completedAudioModelIds: Set<String>,
): Boolean {
    return prescribedAudioModelIds.isNotEmpty() &&
        prescribedAudioModelIds.all { it in completedAudioModelIds }
}

internal fun prescribedListenPlanComplete(
    prescribedAudioModelIds: List<String>,
    completedAudioModelIds: Set<String>,
    completingAudioModelId: String,
): Boolean {
    if (completingAudioModelId !in prescribedAudioModelIds) return false
    return listenPlanSatisfiedByCompletions(
        prescribedAudioModelIds,
        completedAudioModelIds + completingAudioModelId,
    )
}

internal fun previousAdmittedModelId(admittedIds: List<String>, currentId: String): String? {
    val index = admittedIds.indexOf(currentId)
    if (index <= 0) return null
    return admittedIds[index - 1]
}

internal fun nextAdmittedModelId(admittedIds: List<String>, currentId: String): String? {
    val index = admittedIds.indexOf(currentId)
    if (index < 0 || index >= admittedIds.lastIndex) return null
    return admittedIds[index + 1]
}

internal fun practiceJudgmentLabelForbidden(label: String): Boolean {
    val lowered = label.lowercase()
    return listOf("score", "fluency", "accent", "transcript", "pass", "fail", "correct", "incorrect")
        .any { token -> lowered.contains(token) }
}
