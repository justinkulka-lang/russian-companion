package dev.russiancompanion.v2.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import dev.russiancompanion.domain.appearance.AppearancePreference
import dev.russiancompanion.v2.curriculum.continueTarget
import dev.russiancompanion.v2.curriculum.step
import dev.russiancompanion.v2.curriculum.topicLabel
import dev.russiancompanion.v2.curriculum.unit
import androidx.compose.material3.Text

@Composable
internal fun V2NavHost(
    navController: NavHostController,
    state: V2UiState,
    appearance: AppearancePreference,
    appearanceSaveFailed: Boolean,
    selections: Map<String, String>,
    lockedItemIds: Set<String>,
    pendingKeys: Set<String>,
    noteDrafts: Map<String, String>,
    onRetryOpen: () -> Unit,
    onAppearance: (AppearancePreference) -> Unit,
    onCompleteOnboarding: (V2OnboardingDraft) -> Unit,
    onCompleteStep: (String, () -> Unit) -> Unit,
    onAttempt: (String, String, String) -> Boolean,
    onOpenCumulativeReview: (Int) -> Unit,
    onCumulativeAnswer: (String, Int, String) -> Unit,
    onPracticeAttempt: (String, String, String) -> Boolean,
    onBookmark: (String, String) -> Unit,
    onNoteDraft: (String, String) -> Unit,
    onNote: (String, String) -> Unit,
    onTutor: (String, String) -> Unit,
    onAttestBook: (Int) -> Unit,
    onSetUnitTarget: (Int, Long?) -> Unit = { _, _ -> },
    onStartUnitTest: (Int) -> Unit = {},
    onUnitTestAnswer: (String, Int, String) -> Unit = { _, _, _ -> },
    onSubmitUnitTest: (String) -> Unit = {},
    onBinderSelfCheck: (Int) -> Unit = {},
    onAdvance: (Int) -> Unit,
    onResumeAt: (String, Int) -> Unit,
    onTransliteration: (Boolean) -> Unit,
    onSetCurrentUnit: (Int) -> Unit = {},
    backup: V2BackupCoordinator,
    recordedAt: () -> String,
    writesBusy: Boolean,
    onRestored: () -> Unit,
) {
    val start = when {
        !state.localDataOpen || state.pack == null -> V2LocalDataRoute
        state.learner?.onboardingCompleted != true -> V2OnboardingRoute
        else -> V2TodayRoute
    }
    fun goTab(tab: V2Tab) {
        val route: Any = when (tab) {
            V2Tab.TODAY -> V2TodayRoute
            V2Tab.COURSE -> V2CourseRoute
            V2Tab.PRACTICE -> V2PracticeRoute
            V2Tab.REFERENCE -> V2ReferenceRoute
            V2Tab.PROGRESS -> V2ProgressRoute
        }
        navController.navigate(route) {
            popUpTo(V2TodayRoute) { inclusive = tab == V2Tab.TODAY }
            launchSingleTop = true
        }
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    NavHost(navController = navController, startDestination = start) {
        composable<V2LocalDataRoute> {
            V2LocalDataScreen(message = state.packError ?: "Local data could not be opened.", onRetry = onRetryOpen)
        }
        composable<V2OnboardingRoute> {
            V2OnboardingScreen(saveFailed = state.saveFailed, onFinished = onCompleteOnboarding)
        }
        composable<V2TodayRoute> {
            val pack = state.pack
            val learner = state.learner
            if (pack == null || learner == null) {
                V2LocalDataScreen(message = "Today is unavailable.", onRetry = onRetryOpen)
            } else {
                val target = rememberGoverned(pack, learner, label = "continue") { continueTarget(pack, learner) }
                if (target == null) {
                    Text("Preparing today's plan")
                } else V2TodayScreen(
                    pack = pack,
                    learner = learner,
                    target = target,
                    onTab = ::goTab,
                    onSavedWork = { navController.navigate(V2SavedWorkRoute) },
                    onSetUnitTarget = onSetUnitTarget,
                    onTestPlan = { navController.navigate(V2TestPlanRoute) },
                    onWeek = { navController.navigate(V2WeekRoute) },
                    onListening = { navController.navigate(V2ListeningFastRoute(0, learner.currentUnitNumber)) },
                    onStudy = { step ->
                        when (step.kind) {
                            StudyStepKind.LISTENING -> navController.navigate(V2ListeningFastRoute(0, learner.currentUnitNumber))
                            StudyStepKind.SPEAKING -> navController.navigate(V2SpeakingRoute)
                            StudyStepKind.READING -> navController.navigate(V2ReadingRoute(step.unit ?: 0))
                            StudyStepKind.LESSON -> navController.navigate(V2LessonNotesRoute(learner.currentUnitNumber))
                            StudyStepKind.REVIEW -> navController.navigate(V2LabRoute("spaced"))
                            StudyStepKind.WORDS -> navController.navigate(V2WordsRoute())
                            StudyStepKind.MISTAKES -> navController.navigate(V2MistakeLogRoute)
                            StudyStepKind.UNIT_WORK -> if (target.opensCumulativeReview) {
                                navController.navigate(V2CumulativeReviewRoute(target.unitNumber))
                            } else if (target.opensUnitReview) {
                                navController.navigate(V2UnitRoute(target.unitNumber))
                            } else if (target.sessionId != null) {
                                onResumeAt(target.sessionId, target.stepIndex)
                                navController.navigate(V2SessionRoute(target.sessionId, target.stepIndex))
                            }
                        }
                    },
                    onContinue = { target ->
                        if (target.opensCumulativeReview) {
                            navController.navigate(V2CumulativeReviewRoute(target.unitNumber))
                        } else if (target.opensUnitReview) {
                            navController.navigate(V2UnitRoute(target.unitNumber))
                        } else if (target.sessionId != null) {
                            onResumeAt(target.sessionId, target.stepIndex)
                            navController.navigate(V2SessionRoute(target.sessionId, target.stepIndex))
                        }
                    },
                )
            }
        }
        composable<V2CourseRoute> {
            val pack = state.pack
            val learner = state.learner
            if (pack == null || learner == null) return@composable
            V2CourseScreen(
                pack = pack,
                learner = learner,
                onTab = ::goTab,
                onOpenUnit = { number -> navController.navigate(V2UnitRoute(number)) },
            )
        }
        composable<V2UnitRoute> { entry ->
            val pack = state.pack
            val learner = state.learner
            if (pack == null || learner == null) return@composable
            val number = entry.toRoute<V2UnitRoute>().unitNumber
            V2UnitScreen(
                pack = pack,
                learner = learner,
                unitNumber = number,
                onBack = { navController.popBackStack() },
                onTab = ::goTab,
                onOpenSession = { sessionId ->
                    onResumeAt(sessionId, 0)
                    navController.navigate(V2SessionRoute(sessionId, 0))
                },
                onAttestBook = onAttestBook,
                onAdvance = onAdvance,
                onOpenCumulativeReview = { navController.navigate(V2CumulativeReviewRoute(number)) },
                onOpenUnitTest = { navController.navigate(V2UnitTestRoute(number)) },
                onBinderSelfCheck = { onBinderSelfCheck(number) },
                onSetCurrentUnit = onSetCurrentUnit,
                onOpenLessonNotes = { navController.navigate(V2LessonNotesRoute(number)) },
                onOpenFast = { navController.navigate(V2FastLessonRoute(it, number)) },
                onOpenWords = { navController.navigate(V2WordsRoute(number)) },
                onOpenStep = { sessionId, stepIndex ->
                    onResumeAt(sessionId, stepIndex)
                    navController.navigate(V2SessionRoute(sessionId, stepIndex))
                },
            )
        }
        composable<V2UnitTestRoute> { entry ->
            val number = entry.toRoute<V2UnitTestRoute>().unitNumber
            val pack = state.pack ?: return@composable
            val learner = state.learner ?: return@composable
            V2UnitTestScreen(pack, learner, number, pendingKeys.any { it.startsWith("unit-test:") },
                onBack = { navController.popBackStack() }, onTab = ::goTab,
                onStart = { onStartUnitTest(number) }, onAnswer = onUnitTestAnswer, onSubmit = onSubmitUnitTest,
                onRemediate = { step ->
                    val located = pack.step(step) ?: return@V2UnitTestScreen
                    navController.navigate(V2SessionRoute(located.first.id, located.first.steps.indexOf(located.second), remedial = true))
                })
        }
        composable<V2CumulativeReviewRoute> { entry ->
            val targetUnit = entry.toRoute<V2CumulativeReviewRoute>().unitNumber
            val pack = state.pack ?: return@composable
            val learner = state.learner ?: return@composable
            V2CumulativeReviewScreen(pack, learner, targetUnit, pendingKeys.any { it.startsWith("review:") },
                onBack = { navController.popBackStack() }, onTab = ::goTab,
                onStart = { onOpenCumulativeReview(targetUnit) }, onAnswer = onCumulativeAnswer,
                onOpenEarlierUnit = { number -> navController.navigate(V2UnitRoute(number)) },
                onGate = { navController.navigate(V2UnitRoute(targetUnit)) },
                onRemediate = { step ->
                    val located = pack.step(step) ?: return@V2CumulativeReviewScreen
                    navController.navigate(V2SessionRoute(located.first.id, located.first.steps.indexOf(located.second), remedial = true))
                })
        }
        composable<V2SessionRoute> { entry ->
            val pack = state.pack
            val learner = state.learner
            if (pack == null || learner == null) return@composable
            val route = entry.toRoute<V2SessionRoute>()
            V2SessionScreen(
                pack = pack,
                learner = learner,
                sessionId = route.sessionId,
                initialIndex = route.stepIndex,
                remedial = route.remedial,
                selections = selections,
                lockedItemIds = lockedItemIds,
                pendingKeys = pendingKeys,
                noteDrafts = noteDrafts,
                onBack = { navController.popBackStack() },
                onCompleteStep = onCompleteStep,
                onAttempt = onAttempt,
                onBookmark = onBookmark,
                onNoteDraft = onNoteDraft,
                onNote = onNote,
                onTutor = onTutor,
                onOpenReference = { id -> navController.navigate(V2ReferenceEntryRoute(id)) },
                onRemediate = { stepId ->
                    val located = pack.step(stepId) ?: return@V2SessionScreen
                    val index = located.first.steps.indexOfFirst { it.id == stepId }
                    if (index >= 0) {
                        navController.navigate(V2SessionRoute(located.first.id, index, remedial = true))
                    }
                },
                onReturnToCheck = { navController.popBackStack() },
                onPosition = onResumeAt,
                onFinished = { navController.popBackStack() },
            )
        }
        composable<V2PracticeRoute> {
            val pack = state.pack
            val learner = state.learner
            if (pack == null || learner == null) return@composable
            V2PracticeScreen(
                pack = pack,
                learner = learner,
                onTab = ::goTab,
                onAlphabet = { navController.navigate(V2AlphabetLabRoute) },
                onLab = { labId -> navController.navigate(V2LabRoute(labId)) },
                onSavedWork = { navController.navigate(V2SavedWorkRoute) },
                onWords = { navController.navigate(V2WordsRoute()) },
                onPlacement = { navController.navigate(V2PlacementRoute) },
                onMockTest = { navController.navigate(V2MockTestRoute) },
                onListening = { navController.navigate(V2ListeningRoute) },
                onSpeaking = { navController.navigate(V2SpeakingRoute) },
                onReading = { navController.navigate(V2ReadingRoute()) },
                onExam = { navController.navigate(V2MockExamRoute) },
            )
        }
        composable<V2PlacementRoute> {
            val pack = state.pack ?: return@composable
            V2PlacementScreen(pack, state.learner?.currentUnitNumber ?: 1, onBack = { navController.popBackStack() },
                onSetCurrentUnit = onSetCurrentUnit)
        }
        composable<V2MockTestRoute> {
            val pack = state.pack ?: return@composable
            V2MockTestScreen(pack, onBack = { navController.popBackStack() })
        }
        composable<V2WordsRoute> { entry ->
            val number = entry.toRoute<V2WordsRoute>().unitNumber
            V2WordTrainerScreen(number, state.learner?.currentUnitNumber ?: 1, onBack = { navController.popBackStack() })
        }
        composable<V2SavedWorkRoute> {
            val pack = state.pack
            val learner = state.learner
            if (pack == null || learner == null) return@composable
            V2SavedWorkScreen(
                pack = pack,
                learner = learner,
                onBack = { navController.popBackStack() },
                onResume = { sessionId, index ->
                    onResumeAt(sessionId, index)
                    navController.navigate(V2SessionRoute(sessionId, index))
                },
                onOpenReference = { id -> navController.navigate(V2ReferenceEntryRoute(id)) },
            )
        }
        composable<V2LessonNotesRoute> { entry ->
            val number = entry.toRoute<V2LessonNotesRoute>().unitNumber
            val title = state.pack?.unit(number)?.topicLabel().orEmpty()
            V2LessonNotesScreen(number, title, onBack = { navController.popBackStack() },
                onListening = { navController.navigate(V2ListeningFastRoute(listeningFastFor(context, number), number)) },
                onReading = { navController.navigate(V2ReadingRoute(number)) })
        }
        composable<V2FastLessonRoute> { entry ->
            val fastRoute = entry.toRoute<V2FastLessonRoute>()
            val fast = fastRoute.fastNumber
            // Audit H4: the unit that opened this FAST lesson; 0 means the learner's current unit.
            val caller = fastRoute.unitNumber.takeIf { it > 0 } ?: state.learner?.currentUnitNumber ?: 0
            val hasClips = androidx.compose.runtime.remember(fast) { readListeningClips(context).any { !it.held && it.fast == fast } }
            V2FastLessonScreen(fast, currentUnit = state.learner?.currentUnitNumber, callerUnit = caller, onBack = { navController.popBackStack() },
                onOpenAudio = { navController.navigate(V2FastAudioRoute(fast, caller)) },
                onListening = {
                    navController.navigate(V2ListeningFastRoute(if (hasClips) fast else 0, state.learner?.currentUnitNumber ?: 0))
                })
        }
        composable<V2ListeningRoute> {
            V2ListeningScreen(onBack = { navController.popBackStack() }, currentUnit = state.learner?.currentUnitNumber ?: 0,
                onAlphabetTrack = { navController.navigate(V2FastAudioRoute(1, state.learner?.currentUnitNumber ?: 0)) })
        }
        composable<V2ListeningFastRoute> { entry ->
            val route = entry.toRoute<V2ListeningFastRoute>()
            V2ListeningScreen(onBack = { navController.popBackStack() }, onlyFast = route.fastNumber.takeIf { it != 0 },
                unitNumber = route.unitNumber.takeIf { it > 0 })
        }
        composable<V2ReadingRoute> { entry ->
            val unit = entry.toRoute<V2ReadingRoute>().unitNumber
            V2ReadingScreen(onBack = { navController.popBackStack() }, startUnit = unit.takeIf { it > 0 })
        }
        composable<V2MockExamRoute> {
            val pack = state.pack ?: return@composable
            V2MockExamScreen(pack, onBack = { navController.popBackStack() })
        }
        composable<V2WeekRoute> {
            val unit = state.learner?.currentUnitNumber ?: 1
            V2WeekScreen(
                unitNumber = unit,
                onBack = { navController.popBackStack() },
                onTestPlan = { navController.navigate(V2TestPlanRoute) },
                onLesson = { navController.navigate(V2LessonNotesRoute(unit)) },
                onFast = { navController.navigate(V2FastLessonRoute(it, unit)) },
                onTutorBrief = { navController.navigate(V2TutorBriefRoute) },
                onListening = { navController.navigate(V2ListeningRoute) },
                onReading = { navController.navigate(V2ReadingRoute()) },
                onSpeaking = { navController.navigate(V2SpeakingRoute) },
                onExam = { navController.navigate(V2MockExamRoute) },
            )
        }
        composable<V2SpeakingRoute> {
            V2SpeakingScreen(onBack = { navController.popBackStack() }, onBrief = { navController.navigate(V2TutorBriefRoute) },
                currentUnit = state.learner?.currentUnitNumber ?: 0)
        }
        composable<V2TestPlanRoute> {
            V2TestPlanScreen(onBack = { navController.popBackStack() })
        }
        composable<V2TutorBriefRoute> {
            V2TutorBriefScreen(onBack = { navController.popBackStack() })
        }
        composable<V2FastAudioRoute> { entry ->
            val audioRoute = entry.toRoute<V2FastAudioRoute>()
            V2FastAudioScreen(audioRoute.fastNumber, unitNumber = audioRoute.unitNumber, onBack = { navController.popBackStack() })
        }
        composable<V2LabRoute> { entry ->
            val pack = state.pack
            val learner = state.learner
            if (pack == null || learner == null) return@composable
            val labId = entry.toRoute<V2LabRoute>().labId
            if (labId == "pronunciation") {
                V2PronunciationLabScreen(pack, learner, onBack = { navController.popBackStack() })
                return@composable
            }
            androidx.compose.runtime.key(learner.storageEpoch) {
                V2LabScreen(
                    pack = pack,
                    learner = learner,
                    labId = labId,
                    pendingKeys = pendingKeys,
                    onBack = { navController.popBackStack() },
                    onSubmit = { itemId, selected -> onPracticeAttempt(labId, itemId, selected) },
                )
            }
        }
        composable<V2AlphabetLabRoute> {
            val pack = state.pack
            val learner = state.learner
            if (pack == null || learner == null) return@composable
            V2AlphabetLabScreen(
                pack = pack,
                learner = learner,
                onBack = { navController.popBackStack() },
                onRecognition = { navController.navigate(V2LabRoute("alphabet")) },
                onAlphabetCheck = { navController.navigate(V2AlphabetCheckRoute) },
            )
        }
        composable<V2AlphabetCheckRoute> {
            V2AlphabetCheckScreen(onBack = { navController.popBackStack() })
        }
        composable<V2ReferenceRoute> {
            val pack = state.pack
            val learner = state.learner
            if (pack == null || learner == null) return@composable
            V2ReferenceScreen(
                pack = pack,
                learner = learner,
                onTab = ::goTab,
                onOpen = { id -> navController.navigate(V2ReferenceEntryRoute(id)) },
                onOpenCurriculum = { result ->
                    val sessionId = result.sessionId
                    if (sessionId == null) {
                        navController.navigate(V2UnitRoute(result.unitNumber))
                    } else {
                        onResumeAt(sessionId, result.stepIndex)
                        navController.navigate(V2SessionRoute(sessionId, result.stepIndex))
                    }
                },
            )
        }
        composable<V2ReferenceEntryRoute> { entry ->
            val pack = state.pack
            if (pack == null) return@composable
            V2ReferenceDetailScreen(
                pack = pack,
                entryId = entry.toRoute<V2ReferenceEntryRoute>().entryId,
                onBack = { navController.popBackStack() },
                onBookmark = onBookmark,
            )
        }
        composable<V2ProgressRoute> {
            val pack = state.pack
            val learner = state.learner
            if (pack == null || learner == null) return@composable
            V2ProgressScreen(
                pack = pack,
                learner = learner,
                onTab = ::goTab,
                onSettings = { navController.navigate(V2SettingsRoute) },
                onBackup = { navController.navigate(V2BackupRoute) },
                onMistakes = { navController.navigate(V2MistakeLogRoute) },
            )
        }
        composable<V2MistakeLogRoute> {
            val pack = state.pack
            val learner = state.learner
            if (pack == null || learner == null) return@composable
            V2MistakeLogScreen(pack, learner, onBack = { navController.popBackStack() },
                onOpenLesson = { navController.navigate(V2LessonNotesRoute(it)) })
        }
        composable<V2SettingsRoute> {
            val learner = state.learner
            V2SettingsScreen(
                appearance = appearance,
                appearanceSaveFailed = appearanceSaveFailed,
                transliterationEnabled = learner?.transliterationEnabled == true,
                onBack = { navController.popBackStack() },
                onAppearance = onAppearance,
                onTransliteration = onTransliteration,
                onAttributions = { navController.navigate(V2AttributionsRoute) },
                pack = state.pack,
                currentUnit = learner?.currentUnitNumber ?: 1,
                onSetCurrentUnit = onSetCurrentUnit,
            )
        }
        composable<V2BackupRoute> {
            V2BackupScreen(
                coordinator = backup,
                recordedAt = recordedAt,
                writesBusy = writesBusy,
                onBack = { navController.popBackStack() },
                onRestored = onRestored,
            )
        }
        composable<V2AttributionsRoute> {
            val pack = state.pack
            if (pack != null) V2AttributionsScreen(pack = pack, onBack = { navController.popBackStack() })
        }
    }
}
