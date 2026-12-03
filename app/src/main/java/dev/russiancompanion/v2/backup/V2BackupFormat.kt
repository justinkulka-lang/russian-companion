package dev.russiancompanion.v2.backup

import dev.russiancompanion.v2.curriculum.CumulativeReviewAssignment
import dev.russiancompanion.v2.curriculum.CumulativeReviewAnswer
import dev.russiancompanion.v2.curriculum.reviewHistoryDefects
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.ByteArrayOutputStream
import java.io.RandomAccessFile
import java.security.DigestOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipException
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import dev.russiancompanion.v2.curriculum.LEGACY_UNVERIFIED
import dev.russiancompanion.v2.curriculum.UNRECOVERABLE_GOVERNED_IDENTITY

internal const val BACKUP_FORMAT_VERSION = 6
internal const val BACKUP_SCHEMA_VERSION = 6
internal const val BACKUP_LEARNER_ENTRY = "learner.json"
internal const val BACKUP_MANIFEST_ENTRY = "manifest.json"

internal const val BACKUP_SAVED = "Backup saved. This device has a successful local backup."
internal const val BACKUP_FAILED = "Backup failed. The records on this device are unchanged."
internal const val BACKUP_CANCELLED = "Backup cancelled. The records on this device are unchanged."
internal const val RESTORE_TOO_LARGE =
    "This backup exceeds the supported import limits. The records on this device are unchanged."
internal const val RESTORE_FAILED = "Restore failed. The records already on this device are unchanged."
internal const val RESTORE_RECOVERY_REQUIRED =
    "Restore failed. Local recovery is still required. Open the app again to finish restoring the learner records from before this attempt."
internal const val RESTORE_CLEANUP_PENDING =
    "Restore finished. Learner records were replaced with the backup. Recording cleanup is still required. Open the app again to finish removing the replaced recording files. The learner records were not rolled back."
internal const val RESTORE_CLEANUP_PENDING_APPEARANCE_FAILED =
    "Restore finished. Learner records were replaced with the backup. Recording cleanup is still required. The appearance preference could not be saved and is unchanged. Open the app again to finish removing the replaced recording files. The learner records were not rolled back."
internal const val RESTORE_DONE = "Restore finished. Learner records were replaced with the backup. They were not merged."
internal const val RESTORE_LEARNER_REPLACED_APPEARANCE_FAILED =
    "Restore finished. Learner records were replaced with the backup. The appearance preference could not be saved and is unchanged."
internal const val RESTORE_CANCELLED = "Restore cancelled. The records on this device are unchanged."
internal const val REPLACE_EXPLANATION =
    "Restoring replaces learner records on this device with this backup. It does not merge. Records only on this device will be removed."

internal val backupJson = Json {
    ignoreUnknownKeys = false
    explicitNulls = true
    encodeDefaults = true
}

@Serializable
internal data class BackupManifest(
    val formatVersion: Int,
    val applicationId: String,
    val packId: String,
    val packVersion: Int,
    val appearance: String,
    val attemptCount: Int,
    val noteCount: Int,
    val bookmarkCount: Int,
    val tutorCount: Int,
    val stepCount: Int,
    val recordingCount: Int,
    val activityCount: Int,
    val evidenceCount: Int,
    val files: List<BackupFileRecord>,
    val reviewAssignmentCount: Int = 0,
    val reviewAnswerCount: Int = 0,
    val spacedReviewCount: Int = 0,
    val unitTargetCount: Int = 0,
    val unitTestAttemptCount: Int = 0,
    val binderSelfCheckCount: Int = 0,
)

@Serializable
internal data class BackupFileRecord(
    val path: String,
    val sha256: String,
    val bytes: Long,
)

@Serializable
internal data class GovernedLearnerDocument(
    val schemaVersion: Int,
    val profile: BackupProfile,
    val steps: List<BackupStep>,
    val attempts: List<BackupAttempt>,
    val bookmarks: List<BackupBookmark>,
    val notes: List<BackupNote>,
    val tutorQueue: List<BackupTutorItem>,
    val bookAttestations: List<BackupBookAttestation>,
    val unitCompletions: List<BackupUnitCompletion>,
    val learnerState: BackupLearnerState?,
    val planInstances: List<BackupPlanInstance>,
    val activityLogs: List<BackupActivityLog>,
    val evidence: List<BackupEvidence>,
    val tutorRequirements: List<BackupTutorRequirement>,
    val decisions: List<BackupDecision>,
    val recordings: List<BackupRecording>,
    val reviewAssignments: List<CumulativeReviewAssignment> = emptyList(),
    val reviewAnswers: List<CumulativeReviewAnswer> = emptyList(),
    val spacedReviews: List<dev.russiancompanion.v2.curriculum.V2SpacedReviewRecord> = emptyList(),
    val unitTargets: List<dev.russiancompanion.v2.curriculum.V2UnitTarget> = emptyList(),
    val unitTestAttempts: List<dev.russiancompanion.v2.curriculum.V2UnitTestAttempt> = emptyList(),
    val binderSelfChecks: List<dev.russiancompanion.v2.curriculum.V2BinderSelfCheck> = emptyList(),
)

@Serializable
internal data class BackupProfile(
    val id: String,
    val onboardingCompleted: Boolean,
    val currentUnitNumber: Int,
    val startingPoint: String,
    val hasPenguin: Boolean,
    val hasAnki: Boolean,
    val hasBinder: Boolean,
    val hasTutor: Boolean,
    val dailyMinutes: Int,
    val transliterationEnabled: Boolean,
    val currentSessionId: String?,
    val currentStepIndex: Int,
    val resumeContentDigest: String = "",
    val resumeIdentitySchema: Int = 0,
)

@Serializable
internal data class BackupStep(
    val stepId: String,
    val completedAtLocal: String,
    val contentDigest: String = UNRECOVERABLE_GOVERNED_IDENTITY,
    val identitySchema: Int = 0,
)

@Serializable
internal data class BackupAttempt(
    val id: String,
    val itemId: String,
    val selected: String,
    val correct: Boolean,
    val recordedAtLocal: String,
    val itemDigest: String = UNRECOVERABLE_GOVERNED_IDENTITY,
    val unitContentDigest: String = UNRECOVERABLE_GOVERNED_IDENTITY,
    val ruleDigest: String = UNRECOVERABLE_GOVERNED_IDENTITY,
    val identitySchema: Int = 0,
    val attemptRole: String = LEGACY_UNVERIFIED,
    val objectiveId: String = "",
    val unitNumber: Int = 0,
    val stepId: String = "",
    val acceptedOrder: Long = 0,
)

@Serializable
internal data class BackupBookmark(
    val targetId: String,
    val kind: String,
    val createdAtLocal: String,
    val targetDigest: String = UNRECOVERABLE_GOVERNED_IDENTITY,
    val identitySchema: Int = 0,
)

@Serializable
internal data class BackupNote(
    val id: String,
    val targetId: String,
    val text: String,
    val createdAtLocal: String,
    val userAuthoredRussian: Boolean,
    val targetDigest: String = UNRECOVERABLE_GOVERNED_IDENTITY,
    val identitySchema: Int = 0,
)

@Serializable
internal data class BackupTutorItem(
    val id: String,
    val targetId: String,
    val note: String,
    val createdAtLocal: String,
    val targetDigest: String = UNRECOVERABLE_GOVERNED_IDENTITY,
    val identitySchema: Int = 0,
)

@Serializable
internal data class BackupBookAttestation(val unitNumber: Int, val recordedAtLocal: String)

@Serializable
internal data class BackupUnitCompletion(val unitNumber: Int, val recordedAtLocal: String,
    val preReviewActivation: Boolean = true, val reviewPolicyDigest: String = "", val reviewAssignmentId: String = "", val reviewCompletionOrder: Long = 0)

@Serializable
internal data class BackupLearnerState(
    val id: String,
    val activeSegmentId: String?,
    val onboardingCompleted: Boolean,
    val planContext: String?,
)

@Serializable
internal data class BackupPlanInstance(
    val id: String,
    val localDate: String,
    val segmentId: String,
    val planDefinitionId: String,
    val completionState: String,
    val completedAtLocal: String?,
)

@Serializable
internal data class BackupActivityLog(
    val id: String,
    val category: String,
    val durationMinutes: Int,
    val completed: Boolean,
    val recordedAtLocal: String,
    val segmentId: String?,
    val planInstanceId: String?,
    val selfAttested: Boolean,
)

@Serializable
internal data class BackupEvidence(
    val id: String,
    val gateDefinitionId: String,
    val evidenceType: String,
    val enteredValue: String,
    val selfAttestationStatus: String,
    val recordedAtLocal: String,
)

@Serializable
internal data class BackupTutorRequirement(val gateDefinitionId: String, val recordedAtLocal: String)

@Serializable
internal data class BackupDecision(
    val id: String,
    val gateDefinitionId: String,
    val ruleVersion: String,
    val ruleSnapshot: String,
    val evidenceIds: String,
    val conditionOutcomes: String,
    val status: String,
    val evaluatedAtLocal: String,
)

@Serializable
internal data class BackupRecording(
    val id: String,
    val audioModelId: String,
    val localFileReference: String,
    val createdAtLocal: String,
    val markedForTutorReview: Boolean,
    val completionState: String,
    val activityLogId: String?,
    val lessonStepId: String? = null,
)

internal data class StagedRecording(val recording: BackupRecording, val file: File)

internal data class ValidatedBackup(
    val manifest: BackupManifest,
    val document: GovernedLearnerDocument,
    val recordings: List<StagedRecording>,
)

internal sealed interface BackupReadResult {
    data class Valid(val backup: ValidatedBackup) : BackupReadResult
    data class Rejected(val reason: BackupRejection) : BackupReadResult
}

internal enum class GovernedReplaceOutcome {
    REPLACED,
    UNCHANGED,
    RECOVERY_REQUIRED,
    CLEANUP_PENDING,
}

internal enum class BackupRejection {
    RESOURCE_LIMIT,
    CANCELLED,
    MALFORMED,
    TRUNCATED,
    UNSUPPORTED_VERSION,
    INTEGRITY,
    INCOMPLETE,
    INCOMPATIBLE,
    UNAUTHORIZED,
}

internal class BackupWriteException(message: String = "backup-write-failed") : IOException(message)

internal object V2BackupFaults {
    @Volatile var failWrite: Boolean = false
    @Volatile var failBeforeMutation: Boolean = false
    @Volatile var failInsideReplacement: Boolean = false
    @Volatile var failAfterCommit: Boolean = false
    @Volatile var failDuringFilePublish: Boolean = false
    @Volatile var crashAfterFileSwapBeforeCommit: Boolean = false
    @Volatile var failJournalWrite: Boolean = false
    @Volatile var failSnapshotRestore: Boolean = false
    @Volatile var throwOnRestore: Throwable? = null
    @Volatile var throwOnCurrentDocument: Throwable? = null
    @Volatile var beforeMutationHold: kotlinx.coroutines.CompletableDeferred<Unit>? = null
    @Volatile var replacementEntered: java.util.concurrent.CountDownLatch? = null
    @Volatile var holdDuringReplacement: java.util.concurrent.CountDownLatch? = null
    @Volatile var holdAfterCommit: kotlinx.coroutines.CompletableDeferred<Unit>? = null
    @Volatile var retainSwapArtifact: Boolean = false
    @Volatile var boundaryQueuedForTests: java.util.concurrent.CountDownLatch? = null
    @Volatile var boundaryOpenedForTests: java.util.concurrent.CountDownLatch? = null
    @Volatile var afterBoundaryBeforeIo: kotlinx.coroutines.CompletableDeferred<Unit>? = null
    @Volatile var stagingCreateEntered: java.util.concurrent.CountDownLatch? = null
    @Volatile var stagingCreateHold: java.util.concurrent.CountDownLatch? = null
    @Volatile var failStagingCreate: Boolean = false

    /** Counts down on the staging worker immediately before a queued incoming delete waits. */
    @Volatile var stagingDeleteEntered: java.util.concurrent.CountDownLatch? = null

    /** When set, the staging worker waits here before the ownership check and delete. */
    @Volatile var stagingDeleteHold: java.util.concurrent.CountDownLatch? = null

    fun reset() {
        failWrite = false
        failBeforeMutation = false
        failInsideReplacement = false
        failAfterCommit = false
        failDuringFilePublish = false
        crashAfterFileSwapBeforeCommit = false
        failJournalWrite = false
        failSnapshotRestore = false
        throwOnRestore = null
        throwOnCurrentDocument = null
        beforeMutationHold = null
        replacementEntered = null
        holdDuringReplacement = null
        holdAfterCommit = null
        retainSwapArtifact = false
        boundaryQueuedForTests = null
        boundaryOpenedForTests = null
        afterBoundaryBeforeIo = null
        stagingCreateEntered = null
        stagingCreateHold?.countDown()
        stagingCreateHold = null
        failStagingCreate = false
        stagingDeleteEntered = null
        stagingDeleteHold?.countDown()
        stagingDeleteHold = null
    }
}

/**
 * Incoming staging and recording inputs that a restore is still reading.
 * Every coordinator shares this set. A sweep must not delete a held path.
 */
internal object BackupWorkRegistry {
    private val lock = Any()
    private val incoming = HashMap<String, Int>()
    private val recordingInputs = HashMap<String, Int>()

    @Volatile
    var lastDeleteThreadForTests: Thread? = null

    fun holdIncoming(file: File) {
        synchronized(lock) { addCount(incoming, canonical(file)) }
    }

    /**
     * Own [file] before it exists, then create it under the same lock a sweep
     * uses to delete. A concurrent sweep cannot observe an unowned directory.
     * A failed creation drops exactly the lease this call acquired.
     */
    fun createOwnedIncoming(file: File) {
        val key = canonical(file)
        synchronized(lock) {
            file.parentFile?.mkdirs()
            addCount(incoming, key)
            try {
                if (!file.isDirectory && !file.mkdirs() && !file.isDirectory) error("staging-directory")
            } catch (error: Throwable) {
                dropCount(incoming, key)
                throw error
            }
        }
        try {
            V2BackupFaults.stagingCreateEntered?.countDown()
            val hold = V2BackupFaults.stagingCreateHold
            if (hold != null && !hold.await(20, java.util.concurrent.TimeUnit.SECONDS)) {
                error("staging-create-hold")
            }
            if (V2BackupFaults.failStagingCreate) error("staging-directory")
        } catch (error: Throwable) {
            synchronized(lock) { dropCount(incoming, key) }
            throw error
        }
    }

    fun incomingOwnershipForTests(file: File): Int = synchronized(lock) { incoming[canonical(file)] ?: 0 }

    fun incomingOwnershipTotalForTests(): Int = synchronized(lock) { incoming.values.sum() }

    fun releaseIncoming(file: File) {
        synchronized(lock) { dropCount(incoming, canonical(file)) }
    }

    /**
     * Delete [file] only when it currently has no incoming owner.
     * The check and the delete share the acquisition/sweep lock, so a lease
     * taken before this runs cannot observe a half-deleted directory.
     * Callers that clean up after release must invoke this when the worker
     * executes, not when the cleanup is scheduled.
     */
    fun deleteIncomingIfUnowned(file: File) {
        synchronized(lock) { deleteIncomingIfUnownedLocked(file) }
    }

    fun incomingHeld(file: File): Boolean = synchronized(lock) { (incoming[canonical(file)] ?: 0) > 0 }

    fun holdRecordings(files: Collection<File>) {
        synchronized(lock) { files.forEach { addCount(recordingInputs, canonical(it)) } }
    }

    fun releaseRecordings(files: Collection<File>) {
        synchronized(lock) { files.forEach { dropCount(recordingInputs, canonical(it)) } }
    }

    fun recordingHeld(file: File): Boolean = synchronized(lock) { (recordingInputs[canonical(file)] ?: 0) > 0 }

    fun sweepUnownedIncoming(recoveryDir: File, alsoKeep: File?) {
        if (!recoveryDir.isDirectory) return
        val children = recoveryDir.listFiles() ?: return
        for (child in children) {
            if (!child.isDirectory || !child.name.startsWith("incoming-")) continue
            synchronized(lock) {
                val kept = alsoKeep != null && canonical(alsoKeep) == canonical(child)
                if (!kept) deleteIncomingIfUnownedLocked(child)
            }
        }
    }

    fun clearForTests() {
        synchronized(lock) {
            incoming.clear()
            recordingInputs.clear()
        }
        lastDeleteThreadForTests = null
    }

    private fun addCount(counts: HashMap<String, Int>, key: String) {
        counts[key] = (counts[key] ?: 0) + 1
    }

    private fun dropCount(counts: HashMap<String, Int>, key: String) {
        val next = (counts[key] ?: 0) - 1
        if (next <= 0) counts.remove(key) else counts[key] = next
    }

    private fun deleteIncomingIfUnownedLocked(file: File) {
        if ((incoming[canonical(file)] ?: 0) != 0) return
        lastDeleteThreadForTests = Thread.currentThread()
        file.deleteRecursively()
    }

    private fun canonical(file: File): String = runCatching { file.canonicalPath }.getOrElse { file.absolutePath }
}

/**
 * Checked after the package hash matches and before any learner row is replaced.
 * Order 0 may repeat: it is historical and has no recorded sequence. A negative
 * order or a repeated positive order is malformed.
 */
internal fun acceptedOrderDefects(attempts: List<BackupAttempt>): String? {
    val positives = HashSet<Long>()
    for (attempt in attempts) {
        val order = attempt.acceptedOrder
        if (order < 0L) return "negative accepted order"
        if (order == 0L) continue
        if (!positives.add(order)) return "duplicate accepted order"
    }
    return null
}

@Serializable
internal data class PreservedExportRecord(
    val id: String,
    val exportedAtLocal: String,
    val destinationReference: String? = null,
    val logCount: Int,
    val evidenceCount: Int,
    val progressCount: Int,
    val recordingCount: Int,
    val status: String,
    val documentReference: String? = null,
    val recordingSetDigest: String? = null,
)

@Serializable
internal data class ReplacementJournal(
    val phase: String,
    val previousFingerprint: String,
    val nextFingerprint: String,
    val snapshotDir: String,
    val previousDocument: String,
    val exports: List<PreservedExportRecord>,
)

internal fun writeGovernedBackup(
    output: OutputStream,
    applicationId: String,
    packId: String,
    packVersion: Int,
    appearance: String,
    document: GovernedLearnerDocument,
    recordingFiles: List<Pair<BackupRecording, File>>,
    limits: BackupImportLimits = BackupImportLimits(),
) {
    if (V2BackupFaults.failWrite) throw BackupWriteException()
    if (document.schemaVersion != BACKUP_SCHEMA_VERSION) throw BackupWriteException("unsupported-backup-schema")
    val learnerBytes = backupJson.encodeToString(GovernedLearnerDocument.serializer(), document).encodeToByteArray()
    if (recordingFiles.size > limits.entryCount - 2) throw BackupWriteException("backup-size-limit")
    var declaredExpanded = 0L
    fun account(size: Long, maximum: Long) {
        if (size < 0 || size > maximum || size > limits.expandedBytes - declaredExpanded) throw BackupWriteException("backup-size-limit")
        declaredExpanded += size
    }
    account(learnerBytes.size.toLong(), limits.learnerBytes)
    val staged = recordingFiles.map { (recording, file) ->
        account(file.length(), limits.recordingBytes)
        val path = recordingEntryPath(recording.id, recording.localFileReference)
        BackupFileRecord(path = path, sha256 = sha256(file), bytes = file.length()) to file
    }
    val files = mutableListOf(BackupFileRecord(BACKUP_LEARNER_ENTRY, sha256(learnerBytes), learnerBytes.size.toLong()))
    files += staged.map { it.first }
    val manifest = BackupManifest(
        formatVersion = BACKUP_FORMAT_VERSION,
        applicationId = applicationId,
        packId = packId,
        packVersion = packVersion,
        appearance = appearance,
        attemptCount = document.attempts.size,
        noteCount = document.notes.size,
        bookmarkCount = document.bookmarks.size,
        tutorCount = document.tutorQueue.size,
        stepCount = document.steps.size,
        recordingCount = document.recordings.size,
        activityCount = document.activityLogs.size,
        evidenceCount = document.evidence.size,
        files = files,
        reviewAssignmentCount = document.reviewAssignments.size,
        reviewAnswerCount = document.reviewAnswers.size,
        spacedReviewCount = document.spacedReviews.size,
        unitTargetCount = document.unitTargets.size,
        unitTestAttemptCount = document.unitTestAttempts.size,
        binderSelfCheckCount = document.binderSelfChecks.size,
    )
    val manifestBytes = backupJson.encodeToString(BackupManifest.serializer(), manifest).encodeToByteArray()
    account(manifestBytes.size.toLong(), limits.manifestBytes)
    val directorySize = (files.map { it.path } + BACKUP_MANIFEST_ENTRY).sumOf { 46L + it.toByteArray(Charsets.UTF_8).size }
    if (directorySize > limits.directoryBytes) throw BackupWriteException("backup-size-limit")
    val budget = ImportBudget(limits.expandedBytes).apply { used = learnerBytes.size.toLong() + manifestBytes.size }
    ZipOutputStream(BackupOutputLimit(output, limits.inputBytes)).use { zip ->
        putBytes(zip, BACKUP_MANIFEST_ENTRY, manifestBytes)
        putBytes(zip, BACKUP_LEARNER_ENTRY, learnerBytes)
        staged.forEach { (record, file) ->
            zip.putNextEntry(ZipEntry(record.path))
            try {
                file.inputStream().use { input -> copyImport(input, zip, limits.recordingBytes, budget) { false } }
            } catch (_: BackupImportAbort) { throw BackupWriteException("backup-size-limit") }
            zip.closeEntry()
        }
    }
}

private class BackupOutputLimit(private val output: OutputStream, private val maximum: Long) : OutputStream() {
    private var written = 0L
    override fun write(value: Int) {
        if (written >= maximum) throw BackupWriteException("backup-size-limit")
        written++; output.write(value)
    }
    override fun write(bytes: ByteArray, offset: Int, length: Int) {
        if (length.toLong() > maximum - written) throw BackupWriteException("backup-size-limit")
        written += length; output.write(bytes, offset, length)
    }
    override fun flush() = output.flush()
    override fun close() = output.close()
}

/** Import policy, independent of archive format and legacy identity schemas. */
internal data class BackupImportLimits(
    val inputBytes: Long = 256L * 1024 * 1024,
    val entryCount: Int = 2048,
    val directoryBytes: Long = 1024L * 1024,
    val manifestBytes: Long = 1024L * 1024,
    val learnerBytes: Long = 16L * 1024 * 1024,
    val recordingBytes: Long = 64L * 1024 * 1024,
    val expandedBytes: Long = 512L * 1024 * 1024,
) {
    init {
        require(inputBytes > 0 && entryCount > 0 && directoryBytes > 0 && manifestBytes > 0 && learnerBytes > 0 &&
            recordingBytes > 0 && expandedBytes > 0)
    }
}

private class BackupImportAbort(val reason: BackupRejection) : RuntimeException()
private class ImportBudget(val maximum: Long) { var used: Long = 0 }

internal fun readGovernedBackup(
    input: InputStream,
    expectedApplicationId: String,
    expectedPackId: String,
    expectedPackVersion: Int,
    stagingDir: File,
    limits: BackupImportLimits = BackupImportLimits(),
    cancelled: () -> Boolean = { false },
): BackupReadResult {
    val ownedFiles = mutableListOf<File>()
    var accepted = false
    try {
        checkImportCancellation(cancelled)
        val result = readBoundedBackup(input, expectedApplicationId, expectedPackId, expectedPackVersion,
            stagingDir, limits, cancelled, ownedFiles)
        accepted = result is BackupReadResult.Valid
        return result
    } catch (abort: BackupImportAbort) {
        return BackupReadResult.Rejected(abort.reason)
    } catch (_: IOException) {
        return BackupReadResult.Rejected(BackupRejection.TRUNCATED)
    } finally {
        if (!accepted) ownedFiles.asReversed().forEach { it.delete() }
    }
}

private fun readBoundedBackup(
    input: InputStream,
    expectedApplicationId: String,
    expectedPackId: String,
    expectedPackVersion: Int,
    stagingDir: File,
    limits: BackupImportLimits,
    cancelled: () -> Boolean,
    ownedFiles: MutableList<File>,
): BackupReadResult {
    val budget = ImportBudget(limits.expandedBytes)
    stagingDir.mkdirs()
    val zipFile = File(stagingDir, "incoming.zip")
    if (!zipFile.createNewFile()) return BackupReadResult.Rejected(BackupRejection.UNAUTHORIZED)
    ownedFiles += zipFile
    try {
        zipFile.outputStream().use { destination -> copyImport(input, destination, limits.inputBytes, null, cancelled) }
    } catch (_: IOException) {
        return BackupReadResult.Rejected(BackupRejection.TRUNCATED)
    }
    if (zipFile.length() < 2L) return BackupReadResult.Rejected(BackupRejection.MALFORMED)
    val zipHeader = ByteArray(2)
    val headerBytes = zipFile.inputStream().use { it.read(zipHeader) }
    val looksLikeZip = headerBytes == 2 && zipHeader[0] == 'P'.code.toByte() && zipHeader[1] == 'K'.code.toByte()
    checkZipDirectoryLimits(zipFile, limits, if (looksLikeZip) BackupRejection.TRUNCATED else BackupRejection.MALFORMED)
    val opened = try {
        ZipFile(zipFile)
    } catch (_: ZipException) {
        return BackupReadResult.Rejected(if (looksLikeZip) BackupRejection.TRUNCATED else BackupRejection.MALFORMED)
    } catch (_: IOException) {
        return BackupReadResult.Rejected(BackupRejection.MALFORMED)
    }
    opened.use { zip ->
        val names = linkedSetOf<String>()
        val entries = zip.entries()
        while (entries.hasMoreElements()) {
            checkImportCancellation(cancelled)
            if (names.size >= limits.entryCount) throw BackupImportAbort(BackupRejection.RESOURCE_LIMIT)
            val name = entries.nextElement().name
            if (!allowedBackupEntry(name) || !names.add(name)) {
                return BackupReadResult.Rejected(BackupRejection.UNAUTHORIZED)
            }
        }
        if (BACKUP_MANIFEST_ENTRY !in names || BACKUP_LEARNER_ENTRY !in names) {
            return BackupReadResult.Rejected(BackupRejection.INCOMPLETE)
        }
        val manifestBytes = readEntry(zip, BACKUP_MANIFEST_ENTRY, limits.manifestBytes, budget, cancelled) ?: return BackupReadResult.Rejected(BackupRejection.TRUNCATED)
        val manifest = try {
            backupJson.decodeFromString(BackupManifest.serializer(), manifestBytes.toString(Charsets.UTF_8))
        } catch (_: Exception) {
            return BackupReadResult.Rejected(BackupRejection.MALFORMED)
        }
        if (manifest.formatVersion != BACKUP_FORMAT_VERSION) {
            return BackupReadResult.Rejected(BackupRejection.UNSUPPORTED_VERSION)
        }
        if (manifest.applicationId != expectedApplicationId) {
            return BackupReadResult.Rejected(BackupRejection.UNAUTHORIZED)
        }
        if (manifest.packId != expectedPackId || manifest.packVersion != expectedPackVersion) {
            return BackupReadResult.Rejected(BackupRejection.INCOMPATIBLE)
        }
        if (manifest.appearance != "DARK" && manifest.appearance != "FOLLOW_SYSTEM") {
            return BackupReadResult.Rejected(BackupRejection.INCOMPATIBLE)
        }
        if (manifest.files.size >= limits.entryCount) throw BackupImportAbort(BackupRejection.RESOURCE_LIMIT)
        val declared = manifest.files.map { it.path }
        if (declared.size != declared.toSet().size) return BackupReadResult.Rejected(BackupRejection.UNAUTHORIZED)
        if (BACKUP_LEARNER_ENTRY !in declared) return BackupReadResult.Rejected(BackupRejection.INCOMPLETE)
        val expectedNames = declared.toSet() + BACKUP_MANIFEST_ENTRY
        if (names.toSet() != expectedNames) return BackupReadResult.Rejected(BackupRejection.INCOMPLETE)
        val jsonEntries = mutableMapOf(BACKUP_MANIFEST_ENTRY to manifestBytes)
        for (file in manifest.files) {
            checkImportCancellation(cancelled)
            if (file.path.startsWith("recordings/")) continue
            val entry = zip.getEntry(file.path) ?: return BackupReadResult.Rejected(BackupRejection.INCOMPLETE)
            if (entry.size >= 0 && entry.size != file.bytes) return BackupReadResult.Rejected(BackupRejection.INTEGRITY)
            val bytes = jsonEntries[file.path] ?: readEntry(zip, file.path, limits.learnerBytes, budget, cancelled)
                ?.also { jsonEntries[file.path] = it } ?: return BackupReadResult.Rejected(BackupRejection.TRUNCATED)
            if (bytes.size.toLong() != file.bytes || sha256(bytes) != file.sha256) {
                return BackupReadResult.Rejected(BackupRejection.INTEGRITY)
            }
        }
        val learnerRecord = manifest.files.firstOrNull { it.path == BACKUP_LEARNER_ENTRY }
            ?: return BackupReadResult.Rejected(BackupRejection.INCOMPLETE)
        val learnerBytes = jsonEntries[BACKUP_LEARNER_ENTRY]
            ?: return BackupReadResult.Rejected(BackupRejection.TRUNCATED)
        if (learnerBytes.size.toLong() != learnerRecord.bytes || sha256(learnerBytes) != learnerRecord.sha256) {
            return BackupReadResult.Rejected(BackupRejection.INTEGRITY)
        }
        val document = try {
            backupJson.decodeFromString(GovernedLearnerDocument.serializer(), learnerBytes.toString(Charsets.UTF_8))
        } catch (_: Exception) {
            return BackupReadResult.Rejected(BackupRejection.MALFORMED)
        }
        if (document.schemaVersion != BACKUP_SCHEMA_VERSION) {
            return BackupReadResult.Rejected(BackupRejection.UNSUPPORTED_VERSION)
        }
        if (spacedReviewBackupDefects(document) != null) return BackupReadResult.Rejected(BackupRejection.MALFORMED)
        if (dev.russiancompanion.v2.curriculum.unitTargetsDefect(document.unitTargets) != null) return BackupReadResult.Rejected(BackupRejection.MALFORMED)
        if (dev.russiancompanion.v2.curriculum.unitTestAttemptsDefect(document.unitTestAttempts) != null ||
            dev.russiancompanion.v2.curriculum.binderSelfChecksDefect(document.binderSelfChecks) != null) return BackupReadResult.Rejected(BackupRejection.MALFORMED)
        if (completionActivationDefects(document) != null) return BackupReadResult.Rejected(BackupRejection.MALFORMED)
        if (reviewHistoryDefects(document.reviewAssignments, document.reviewAnswers) != null) {
            return BackupReadResult.Rejected(BackupRejection.MALFORMED)
        }
        if (
            document.reviewAssignments.size != manifest.reviewAssignmentCount ||
            document.reviewAnswers.size != manifest.reviewAnswerCount ||
            document.spacedReviews.size != manifest.spacedReviewCount ||
            document.unitTargets.size != manifest.unitTargetCount ||
            document.unitTestAttempts.size != manifest.unitTestAttemptCount ||
            document.binderSelfChecks.size != manifest.binderSelfCheckCount ||
            document.attempts.size != manifest.attemptCount ||
            document.notes.size != manifest.noteCount ||
            document.bookmarks.size != manifest.bookmarkCount ||
            document.tutorQueue.size != manifest.tutorCount ||
            document.steps.size != manifest.stepCount ||
            document.recordings.size != manifest.recordingCount ||
            document.activityLogs.size != manifest.activityCount ||
            document.evidence.size != manifest.evidenceCount
        ) {
            return BackupReadResult.Rejected(BackupRejection.INCOMPLETE)
        }
        if (duplicateIds(document)) return BackupReadResult.Rejected(BackupRejection.MALFORMED)
        if (acceptedOrderDefects(document.attempts) != null) {
            return BackupReadResult.Rejected(BackupRejection.MALFORMED)
        }
        if (backupProfileDefects(document.profile) != null) {
            return BackupReadResult.Rejected(BackupRejection.MALFORMED)
        }
        val stagedRecordings = mutableListOf<StagedRecording>()
        val recordingPaths = document.recordings.map { recordingEntryPath(it.id, it.localFileReference) }
        if (recordingPaths.toSet().size != recordingPaths.size) {
            return BackupReadResult.Rejected(BackupRejection.MALFORMED)
        }
        val declaredRecordings = manifest.files.map { it.path }.filter { it.startsWith("recordings/") }.toSet()
        if (declaredRecordings != recordingPaths.toSet()) return BackupReadResult.Rejected(BackupRejection.INCOMPLETE)
        val declaredHashes = manifest.files.associate { it.path to it }
        for (recording in document.recordings) {
            checkImportCancellation(cancelled)
            if (!safeRecordingId(recording.id)) return BackupReadResult.Rejected(BackupRejection.UNAUTHORIZED)
            val path = recordingEntryPath(recording.id, recording.localFileReference)
            val declaredFile = declaredHashes[path] ?: return BackupReadResult.Rejected(BackupRejection.INCOMPLETE)
            val target = File(stagingDir, "${recording.id}.bin")
            if (!target.createNewFile()) return BackupReadResult.Rejected(BackupRejection.UNAUTHORIZED)
            ownedFiles += target
            val entry = zip.getEntry(path) ?: return BackupReadResult.Rejected(BackupRejection.INCOMPLETE)
            val digest = MessageDigest.getInstance("SHA-256")
            val size: Long
            try {
                if (entry.size > limits.recordingBytes) throw BackupImportAbort(BackupRejection.RESOURCE_LIMIT)
                zip.getInputStream(entry).use { source ->
                    DigestOutputStream(target.outputStream(), digest).use { destination ->
                        size = copyImport(source, destination, limits.recordingBytes, budget, cancelled)
                    }
                }
            } catch (_: IOException) {
                return BackupReadResult.Rejected(BackupRejection.TRUNCATED)
            }
            if (size != declaredFile.bytes || hex(digest.digest()) != declaredFile.sha256) {
                return BackupReadResult.Rejected(BackupRejection.INTEGRITY)
            }
            stagedRecordings += StagedRecording(recording, target)
        }
        checkImportCancellation(cancelled)
        return BackupReadResult.Valid(ValidatedBackup(manifest, document, stagedRecordings))
    }
}

internal fun recordingEntryPath(id: String, localFileReference: String): String {
    val extension = localFileReference.substringAfterLast('.', "m4a").lowercase()
    val safe = if (extension.length in 1..8 && extension.all { it.isLetterOrDigit() }) extension else "m4a"
    return "recordings/$id.$safe"
}

internal fun allowedBackupEntry(name: String): Boolean {
    if (name == BACKUP_MANIFEST_ENTRY || name == BACKUP_LEARNER_ENTRY) return true
    if (!name.startsWith("recordings/") || name.contains("..") || name.contains('\\')) return false
    val leaf = name.removePrefix("recordings/")
    val id = leaf.substringBeforeLast('.', "")
    val extension = leaf.substringAfterLast('.', "")
    return id.isNotEmpty() && safeRecordingId(id) && extension.length in 1..8 && extension.all { it.isLetterOrDigit() }
}

internal fun safeRecordingId(id: String): Boolean {
    return id.length in 1..80 && id.all { it.isLetterOrDigit() || it == '_' || it == '-' }
}

/**
 * Semantic profile rules checked after the package hash matches and before
 * any learner record is replaced. A correctly hashed package can still be
 * rejected here.
 */
internal fun backupProfileDefects(profile: BackupProfile): String? {
    if (profile.id != "local") return "profile id"
    if (profile.currentUnitNumber !in 1..30) return "unit"
    if (profile.currentStepIndex !in 0..64) return "step index"
    if (profile.startingPoint !in setOf("NEW_TO_CYRILLIC", "CAN_READ_CYRILLIC", "RESUME_FROM_BOOK")) {
        return "starting point"
    }
    if (profile.dailyMinutes !in setOf(20, 35, 50)) return "daily minutes"
    val session = profile.currentSessionId
    if (session != null && (session.isBlank() || session.length > 80 || session.any { it !in SESSION_ID_CHARS })) {
        return "session"
    }
    return when (profile.resumeIdentitySchema) {
        0 -> if (profile.resumeContentDigest.isEmpty() || profile.resumeContentDigest == UNRECOVERABLE_GOVERNED_IDENTITY) {
            null
        } else {
            "legacy resume digest"
        }
        1 -> if (profile.resumeContentDigest.matches(HEX_64)) null else "resume digest"
        else -> "resume schema"
    }
}

private val SESSION_ID_CHARS = ('a'..'z') + ('A'..'Z') + ('0'..'9') + listOf('_', '-', ':')
private val HEX_64 = Regex("^[a-f0-9]{64}$")

private fun duplicateIds(document: GovernedLearnerDocument): Boolean {
    fun <T> dup(values: List<T>, id: (T) -> String) = values.size != values.map(id).toSet().size
    return dup(document.steps) { it.stepId } ||
        dup(document.attempts) { it.id } ||
        dup(document.bookmarks) { it.targetId } ||
        dup(document.notes) { it.id } ||
        dup(document.tutorQueue) { it.id } ||
        dup(document.bookAttestations) { it.unitNumber.toString() } ||
        dup(document.unitCompletions) { it.unitNumber.toString() } ||
        dup(document.planInstances) { it.id } ||
        dup(document.activityLogs) { it.id } ||
        dup(document.evidence) { it.id } ||
        dup(document.tutorRequirements) { it.gateDefinitionId } ||
        dup(document.decisions) { it.id } ||
        dup(document.recordings) { it.id }
}

private fun readEntry(zip: ZipFile, name: String, maximum: Long, budget: ImportBudget,
    cancelled: () -> Boolean): ByteArray? {
    val entry = zip.getEntry(name) ?: return null
    if (entry.size > maximum) throw BackupImportAbort(BackupRejection.RESOURCE_LIMIT)
    return try {
        zip.getInputStream(entry).use { source ->
            val output = ByteArrayOutputStream()
            copyImport(source, output, maximum, budget, cancelled)
            output.toByteArray()
        }
    } catch (_: IOException) {
        null
    }
}

/** Bound ZipFile's central-directory allocation before constructing it, including ZIP64. */
private fun checkZipDirectoryLimits(file: File, limits: BackupImportLimits, missingEnd: BackupRejection) {
    RandomAccessFile(file, "r").use { input ->
        val tail = ByteArray(minOf(input.length(), 65557L).toInt())
        input.seek(input.length() - tail.size); input.readFully(tail)
        fun unsigned(bytes: ByteArray, at: Int, count: Int): Long {
            var value = 0L
            for (i in 0 until count) value = value or ((bytes[at + i].toLong() and 255) shl (8 * i))
            if (value < 0) throw BackupImportAbort(BackupRejection.RESOURCE_LIMIT)
            return value
        }
        val end = (tail.size - 22 downTo 0).firstOrNull { i ->
            unsigned(tail, i, 4) == 0x06054b50L && i + 22 + unsigned(tail, i + 20, 2) == tail.size.toLong()
        } ?: throw BackupImportAbort(missingEnd)
        var count = unsigned(tail, end + 10, 2)
        var bytes = unsigned(tail, end + 12, 4)
        var offset = unsigned(tail, end + 16, 4)
        val standardCount = count; val standardBytes = bytes; val standardOffset = offset
        if ((count != 65535L && count > limits.entryCount) ||
            (bytes != 0xffffffffL && bytes > limits.directoryBytes)) throw BackupImportAbort(BackupRejection.RESOURCE_LIMIT)
        val endOffset = input.length() - tail.size + end
        val locator = ByteArray(20)
        if (endOffset >= 20) { input.seek(endOffset - 20); input.readFully(locator) }
        if (unsigned(locator, 0, 4) == 0x07064b50L) {
            val zip64Offset = unsigned(locator, 8, 8)
            if (zip64Offset > input.length() - 56) throw BackupImportAbort(BackupRejection.TRUNCATED)
            val record = ByteArray(56); input.seek(zip64Offset); input.readFully(record)
            if (unsigned(record, 0, 4) != 0x06064b50L) throw BackupImportAbort(BackupRejection.TRUNCATED)
            val recordSize = unsigned(record, 4, 8)
            if (recordSize < 44) throw BackupImportAbort(BackupRejection.TRUNCATED)
            if (recordSize > limits.directoryBytes) throw BackupImportAbort(BackupRejection.RESOURCE_LIMIT)
            count = unsigned(record, 32, 8); bytes = unsigned(record, 40, 8); offset = unsigned(record, 48, 8)
            // Reject ambiguous headers rather than letting ZipFile fall back to an unchecked representation.
            if ((standardCount != 65535L && standardCount != count) ||
                (standardBytes != 0xffffffffL && standardBytes != bytes) ||
                (standardOffset != 0xffffffffL && standardOffset != offset)) throw BackupImportAbort(BackupRejection.TRUNCATED)
        }
        if (count > limits.entryCount || bytes > limits.directoryBytes) throw BackupImportAbort(BackupRejection.RESOURCE_LIMIT)
        if (offset > input.length() || bytes > input.length() - offset) throw BackupImportAbort(BackupRejection.TRUNCATED)
    }
}

private fun checkImportCancellation(cancelled: () -> Boolean) {
    if (cancelled() || Thread.currentThread().isInterrupted) throw BackupImportAbort(BackupRejection.CANCELLED)
}

/** Read at most one byte past a limit and never write or allocate that excess. */
private fun copyImport(source: InputStream, destination: OutputStream, maximum: Long,
    budget: ImportBudget?, cancelled: () -> Boolean): Long {
    val buffer = ByteArray(8192)
    var copied = 0L
    while (true) {
        checkImportCancellation(cancelled)
        val remaining = minOf(maximum - copied, budget?.let { it.maximum - it.used } ?: Long.MAX_VALUE)
        val requested = if (remaining >= buffer.size) buffer.size else remaining.toInt() + 1
        val count = source.read(buffer, 0, requested)
        checkImportCancellation(cancelled)
        if (count < 0) break
        if (count.toLong() > remaining) throw BackupImportAbort(BackupRejection.RESOURCE_LIMIT)
        if (count == 0) continue
        destination.write(buffer, 0, count)
        copied += count
        budget?.let { it.used += count }
    }
    return copied
}

private fun putBytes(zip: ZipOutputStream, name: String, bytes: ByteArray) {
    zip.putNextEntry(ZipEntry(name))
    zip.write(bytes)
    zip.closeEntry()
}

internal fun sha256(bytes: ByteArray): String = hex(MessageDigest.getInstance("SHA-256").digest(bytes))

internal fun sha256(file: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    file.inputStream().use { input ->
        val buffer = ByteArray(8192)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            digest.update(buffer, 0, read)
        }
    }
    return hex(digest.digest())
}

private fun hex(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }

internal const val BACKUP_SAVED_WITH_LATER_CHANGES =
    "Backup saved. Newer learner changes were not included. Back up again to save them."

internal fun completionActivationDefects(document: GovernedLearnerDocument): String? {
    if (document.schemaVersion != BACKUP_SCHEMA_VERSION) return "unsupported learner schema"
    for (row in document.unitCompletions) {
        if (row.preReviewActivation &&
            (row.reviewPolicyDigest.isNotEmpty() || row.reviewAssignmentId.isNotEmpty() || row.reviewCompletionOrder != 0L)) return "invalid pre-review completion"
        if (!row.preReviewActivation &&
            (row.reviewPolicyDigest.isNotEmpty() || row.reviewAssignmentId.isNotEmpty() || row.reviewCompletionOrder != 0L)) {
            val a = document.reviewAssignments.singleOrNull { it.id == row.reviewAssignmentId } ?: return "missing completion assignment"
            if (a.targetUnit != row.unitNumber || a.policyDigest != row.reviewPolicyDigest ||
                row.reviewCompletionOrder <= a.boundary ||
                row.reviewCompletionOrder > (document.reviewAnswers.maxOfOrNull { it.acceptedOrder } ?: 0)) return "invalid completion assignment link"
        }
    }
    return null
}
