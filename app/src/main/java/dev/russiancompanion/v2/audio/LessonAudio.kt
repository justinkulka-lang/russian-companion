package dev.russiancompanion.v2.audio

import dev.russiancompanion.domain.practice.PracticeAudio
import dev.russiancompanion.v2.curriculum.V2CheckItem

internal data class LessonAudio(val engine: PracticeAudio, val clips: LessonAudioClips)

internal interface LessonAudioClips {
    fun exampleReference(id: String, displayed: String): String?
    fun itemReference(id: String, displayed: String): String?
    fun dictation(item: V2CheckItem): String?
}
