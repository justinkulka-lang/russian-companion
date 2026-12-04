package dev.russiancompanion.v2.audio

import dev.russiancompanion.domain.practice.PracticeAudio
import dev.russiancompanion.v2.curriculum.V2CheckItem
import dev.russiancompanion.v2.curriculum.V2CurriculumPack
import dev.russiancompanion.v2.curriculum.V2Step
import dev.russiancompanion.v2.curriculum.example
import dev.russiancompanion.v2.curriculum.isDictation
import dev.russiancompanion.v2.curriculum.item

internal data class VerifiedLessonClip(val id: String, val reference: String, val sha256: String)

internal data class LessonAudio(
    val engine: PracticeAudio,
    val clips: LessonAudioClips,
    val saveTake: (stepId: String, clipId: String, reference: String) -> Boolean,
    val latestTake: (stepId: String, clipId: String) -> String?,
) {
    fun preloadStep(pack: V2CurriculumPack, step: V2Step, includeWordClips: Boolean) {
        val references = buildSet {
            if (includeWordClips) {
                step.exampleIds.mapNotNull(pack::example).forEach { example ->
                    clips.exampleReference(example.id, example.display)?.let(::add)
                }
            }
            step.itemIds.mapNotNull(pack::item).forEach { item ->
                if (item.isDictation()) clips.dictation(item)?.let(::add)
                if (includeWordClips) {
                    audioItemTexts(item).mapNotNull { clips.itemReference(item.id, it) }.forEach(::add)
                }
            }
        }
        references.mapNotNull(clips::verifiedClip).forEach { clip ->
            engine.preloadVerifiedModel(clip.reference, clip.sha256)
        }
    }
}

internal interface LessonAudioClips {
    fun exampleReference(id: String, displayed: String): String?
    fun itemReference(id: String, displayed: String): String?
    fun dictation(item: V2CheckItem): String?
    fun verifiedClip(reference: String): VerifiedLessonClip?
}
