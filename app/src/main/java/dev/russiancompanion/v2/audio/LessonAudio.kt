package dev.russiancompanion.v2.audio

import dev.russiancompanion.domain.practice.PracticeAudio
import dev.russiancompanion.v2.curriculum.V2CheckItem

internal data class VerifiedLessonClip(val id: String, val reference: String, val sha256: String)

internal data class LessonAudio(
    val engine: PracticeAudio,
    val clips: LessonAudioClips,
    val saveTake: (stepId: String, clipId: String, reference: String) -> Boolean,
    val latestTake: (stepId: String, clipId: String) -> String?,
)

internal interface LessonAudioClips {
    fun exampleReference(id: String, displayed: String): String?
    fun itemReference(id: String, displayed: String): String?
    fun dictation(item: V2CheckItem): String?
    fun verifiedClip(reference: String): VerifiedLessonClip?
}
