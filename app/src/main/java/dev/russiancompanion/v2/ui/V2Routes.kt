package dev.russiancompanion.v2.ui

import kotlinx.serialization.Serializable

@Serializable
internal data object V2OnboardingRoute

@Serializable
internal data object V2LocalDataRoute

@Serializable
internal data object V2TodayRoute

@Serializable
internal data object V2CourseRoute

@Serializable
internal data class V2UnitRoute(val unitNumber: Int)

@Serializable
internal data class V2SessionRoute(
    val sessionId: String,
    val stepIndex: Int = 0,
    val remedial: Boolean = false,
)

@Serializable
internal data class V2CumulativeReviewRoute(val unitNumber: Int = 3)

@Serializable
internal data class V2UnitTestRoute(val unitNumber: Int)

@Serializable
internal data class V2LessonNotesRoute(val unitNumber: Int)

@Serializable
internal data class V2FastLessonRoute(val fastNumber: Int, val unitNumber: Int = 0)

@Serializable
internal data class V2FastAudioRoute(val fastNumber: Int, val unitNumber: Int = 0)

@Serializable
internal data object V2MistakeLogRoute

@Serializable
internal data object V2ListeningRoute

@Serializable
internal data object V2SpeakingRoute

@Serializable
internal data object V2TutorBriefRoute

@Serializable
internal data object V2TestPlanRoute

/** unitNumber 0 opens the list; a unit number opens that unit's reading and writing task. */
@Serializable
internal data class V2ReadingRoute(val unitNumber: Int = 0)

/** Listening clips for one FAST lesson, opened from a lesson page. */
@Serializable
internal data class V2ListeningFastRoute(val fastNumber: Int, val unitNumber: Int = 0)

@Serializable
internal data object V2MockExamRoute

@Serializable
internal data object V2WeekRoute

/** unitNumber 0 opens the word trainer on the units up to the current one. */
@Serializable
internal data class V2WordsRoute(val unitNumber: Int = 0)

@Serializable
internal data object V2PlacementRoute

@Serializable
internal data object V2MockTestRoute

@Serializable
internal data object V2PracticeRoute

@Serializable
internal data object V2AlphabetLabRoute

@Serializable
internal data object V2AlphabetCheckRoute

@Serializable
internal data class V2LabRoute(val labId: String)

@Serializable
internal data object V2SavedWorkRoute

@Serializable
internal data object V2ReferenceRoute

@Serializable
internal data class V2ReferenceEntryRoute(val entryId: String)

@Serializable
internal data object V2ProgressRoute

@Serializable
internal data object V2SettingsRoute

@Serializable
internal data object V2AttributionsRoute

@Serializable
internal data object V2BackupRoute

internal enum class V2Tab {
    TODAY,
    COURSE,
    PRACTICE,
    REFERENCE,
    PROGRESS,
}
