# UX / performance inventory (read-only)

- Repository: justinkulka-lang/russian-companion
- Inspected: `main` at `c5a494b5d4fa6faf6e2550b464f1516bbd38d762` (Merge PR #71: T14-A1 verified audio and dictation, 2026-12-02)
- Date of inventory: 2026-12-03
- Method: static reading only. No Gradle, no tests, no device. Nothing on `main`, `cursor/audit-fix-1` or PR #72 was touched.
- Paths read: `app/build.gradle.kts`, `gradle.properties`, `app/src/main/AndroidManifest.xml`, `app/src/main/res/values*/themes.xml`, `app/src/main/java/dev/russiancompanion/v2/ui/*`, `RussianCompanionApplication.kt`, `presentation/MainActivity.kt`, the audio classes reached from `V2ListenPanel.kt` (`data/audio/AndroidPracticeAudio.kt`, `data/audio/SequentialPlayback.kt`, `v2/audio/V2ClipSession.kt`, `v2/audio/LessonAudio.kt`), and blueprint section 16.
- Not present at the named path: `app/proguard-rules.pro`, `app/src/main/res/font/`. The prompt's `V2TypedResponse.kt` is `V2TypedResponseInput.kt` on `main`.
- Status words: PRESENT / PARTIAL / ABSENT. For item 16 only, PRESENT means the main-thread problem exists. Line numbers refer to `main` at the sha above. Paths are shortened: `ui/` = `app/src/main/java/dev/russiancompanion/v2/ui/`, `audio/` = `.../data/audio/`.

Blueprint section 16 (docs/design/PREMIUM_OFFLINE_APP_BLUEPRINT_v2.0.md:393-409) is the yardstick: safe drawing insets, 48 dp targets, AA contrast, TalkBack names and roles, 200% font scaling without hidden actions, colour never alone, loading off the main thread.

## Results

| # | Item | Status | Evidence | Note |
|---|------|--------|----------|------|
| 1 | Edge-to-edge and window insets on lesson screens | PRESENT | `presentation/MainActivity.kt:25-26` (`setDecorFitsSystemWindows(false)` + `enableEdgeToEdge()`); `ui/V2Chrome.kt:75,125` (`windowInsetsPadding(safeDrawing.union(ime))`); `ui/V2Chrome.kt:79,129,155,186` (content and bars take zero insets); `res/values/themes.xml:4-5` | Lesson screens use `V2Scaffold` so insets are owned once at the root. `ui/V2Theme.kt:65-66` still sets `statusBarColor`/`navigationBarColor`, which are deprecated and probably ignored under enforced edge-to-edge at targetSdk 36 (`app/build.gradle.kts:17`). The double call at MainActivity:25-26 is redundant. |
| 2 | imePadding / keyboard insets keep footer above keyboard | PRESENT | `ui/V2Chrome.kt:75,125` (`ime` unioned into root padding); footer is the Scaffold `bottomBar` (`ui/V2Chrome.kt:81-88`; `ui/V2Screens.kt:546-583`) | No literal `imePadding` call; the union does the job. `AndroidManifest.xml:14-16` sets no `windowSoftInputMode`. The note field (`ui/V2Screens.kt:676`) relies on default bring-into-view inside `verticalScroll` (`ui/V2Chrome.kt:95`); no explicit handling. |
| 3 | Russian keyboard hint on typed-answer fields | ABSENT | `ui/V2TypedResponseInput.kt:43-44` (capitalization/autocorrect/`Done` only); `ui/V2UnitTestScreen.kt:105-109` (no `keyboardOptions`); no `hintLocales`, `LocaleList`, `platformImeOptions` anywhere in `ui/` | Learners get the system keyboard in whatever layout is active. Whether `KeyboardOptions` has a locale hint depends on the Compose version (catalog not in scope). |
| 4 | State survival (lesson step and typed answer) | PRESENT | `ui/V2Screens.kt:516,520` (`index`, `shownStepId` in `rememberSaveable`); `ui/V2TypedResponseInput.kt:32-35` (draft, revealed); `ui/V2UnitTestScreen.kt:104`; `ui/V2App.kt:86-98,155` (note drafts via a custom `Saver`); `ui/V2Screens.kt:537-539` (resume position persisted via `onPosition`) | No `SavedStateHandle`; the two ViewModels (`ui/V2WriteCoordinator.kt:48`, `ui/V2BackupCoordinator.kt:75`) hold write/backup state. Typed draft is keyed on item identity, so it survives rotation and process death while the back-stack entry lives. |
| 5 | Predictive back enabled; confirm-before-discard on mid-lesson back | ABSENT | `AndroidManifest.xml:7-21` has no `android:enableOnBackInvokedCallback`; no `BackHandler`/`OnBackPressedCallback`/dialog in `ui/` or `presentation/`; back is a `TextButton` calling `onBack` (`ui/V2Chrome.kt:165-172`, `ui/V2Screens.kt:545`) | System back pops the lesson immediately and drops the typed draft (note drafts are hoisted and survive). Step position is saved, so progress is not lost. At targetSdk 36 predictive-back behaviour may apply by default on Android 16 (not verified here). |
| 6 | Missing/corrupt audio clip handling | PARTIAL | Missing: `ui/V2ListenPanel.kt:37,69` (button silently omitted when `modelPlayable` is false); dictation shows "This recording is unavailable." (`ui/V2ListenPanel.kt:53-56`). Failure on play: `ui/V2ListenPanel.kt:60,114-115` pass an empty callback; `audio/SequentialPlayback.kt:105-114` and `audio/AndroidPracticeAudio.kt:70-81` report failure via `onFinished(false)` | A clip that exists but cannot be decoded, or an audio-focus denial, gives a button that does nothing and no message. `modelPlayable` only checks the asset exists and has one readable byte (`AndroidPracticeAudio.kt:47-55`), not that it decodes. No crash path found. |
| 7 | Audio engine: shared player, preload, focus, noisy/Bluetooth, background release | PARTIAL | Shared: one engine per process (`RussianCompanionApplication.kt:21`); `SequentialPlayback` owns at most one player (`audio/SequentialPlayback.kt:79-115`). Preload: none; `cacheModel` copies the asset on first play (`AndroidPracticeAudio.kt:201-214`) and `prepare()` is synchronous (`SequentialPlayback.kt:109`). Focus: `AndroidPracticeAudio.kt:29-45,172-182`. Noisy/Bluetooth: no `ACTION_AUDIO_BECOMING_NOISY` receiver (a grep of the app package returned no hit). Background: `MainActivity.kt:67-71`, `ui/V2ListenPanel.kt:90-111` | Present: single owner, focus request (`USAGE_MEDIA`/`CONTENT_TYPE_SPEECH`), release on stop. Gaps: a new `MediaPlayer` per play; no preload; focus is abandoned only in `releaseForBackground` (`:112`), not after a clip ends; a transient or duck loss stops playback and never resumes (`:29-36`); `MediaPlaybackPlayer` sets no `AudioAttributes` on the player (`SequentialPlayback.kt:19-72`); unplugging headphones or a Bluetooth drop is not handled. |
| 8 | Slower playback: pitch-preserved? speed? | PRESENT | `ui/V2ListenPanel.kt:115` (`play(0.75f)`); `v2/audio/V2ClipSession.kt:79-82`; `audio/SequentialPlayback.kt:51-55` (`playbackParams.setSpeed`, pitch untouched); clamp `AndroidPracticeAudio.kt:80` | One slow speed, 0.75x; range clamped to 0.75-1.0. `PlaybackParams` changes only speed (pitch stays at its default 1.0), so the platform time-stretch keeps pitch. Not verified on a device. The A/B compare also plays the model at 0.75 (`V2ClipSession.kt:64-77`). |
| 9 | Playing-state indicator on audio buttons | ABSENT | `ui/V2ListenPanel.kt:114-115,143-144` (static labels); `V2ClipSession.kt:10-83` has no playing flag; `PracticeAudio` exposes only `isCapturing` (`AndroidPracticeAudio.kt:170`) | Only recording has a state change ("Record" becomes "Stop recording", `ui/V2ListenPanel.kt:116-141`). Playback has no spinner, label change or stop control; a second tap restarts the clip. |
| 10 | Fonts for Russian; serif bundled; combining-acute test | ABSENT | No `res/font/`; no `FontFamily`/`fontFamily`/custom `Typography` in `ui/` (grep empty); `ui/V2Theme.kt:72` uses the default `MaterialTheme` typography | Russian renders in the platform default sans (Roboto on stock Android; OEM fonts may differ). No serif. No UI code or check for U+0301 combining acute (`ui/V2AnswerFeedback.kt:25-26` only normalises to NFC). Tests were outside the read scope, so a font-rendering test is not ruled out elsewhere. |
| 11 | Font scaling, hard-coded sizes, clipping | PARTIAL | No `fontSize`/`.sp` literals and no `maxLines`/`overflow`/`softWrap` in `ui/` (grep empty), so text uses M3 typography and wraps. Fixed dp: `ui/V2Chrome.kt:330` (`size(width = 64.dp, height = 72.dp)` letter tile holding headlineMedium + titleMedium); `ui/V2Chrome.kt:183-198` (M3 `NavigationBar`, items `heightIn(min = 48.dp)`) | The 48 dp values are minimums, which grow. The letter tile is a hard cap and will clip at large scales. The nav bar uses a one-letter text icon plus a label (`ui/V2Chrome.kt:192`); label clipping at 200% is likely but unmeasured. Blueprint requires 200% with no hidden actions; no evidence of a test in scope. |
| 12 | TalkBack: play-button descriptions, Russian language tag | PARTIAL | No `contentDescription` anywhere in `ui/`. Play buttons are text buttons with visible labels (`ui/V2ListenPanel.kt:40,60,114-115`), so they have names. Headings (`ui/V2Chrome.kt:160,299`; `ui/V2Screens.kt:585`), `Role.RadioButton` (`ui/V2Screens.kt:639-641`), `Role.Tab` + state (`ui/V2Chrome.kt:197-198`) present. No `LocaleSpan`/`AnnotatedString`/locale semantics | Russian text (cue, options, examples) is plain `Text` (`ui/V2Screens.kt:597,650,984-988`), so TalkBack reads it with the device's speech language and may spell or mispronounce it. "Listen to <word>" repeats the word in the active TTS language. The nav "icon" is a letter, read in addition to the label. |
| 13 | Colour not sole state signal; dynamic colour | PARTIAL | Feedback is text only: "Recorded as correct. …" / "Not quite. Try again. …" (`ui/V2Screens.kt:653-661`); radio selection via `RadioButton` (`:645-649`); `ui/V2Chrome.kt:197-198` state text. Dynamic colour: none (`ui/V2Theme.kt:19-49,52-79`) | Right/wrong is carried by words, not colour, so it is not colour-only. There is no icon, and no colour either, so correct/incorrect look alike at a glance. Dynamic colour is off; the schemes are fixed. |
| 14 | Contrast of every token pair in V2Theme.kt | PARTIAL | Computed (WCAG 2.x) from `ui/V2Theme.kt:19-49`; table below | All defined text pairs pass 4.5:1 and all outlines pass 3:1. Lowest defined text pair: dark `primary` on `surfaceVariant` 9.99; light `primary` on `surfaceVariant` 6.52 (cards and unit rows sit on `surfaceVariant`, `ui/V2Chrome.kt`). Flag: tokens absent from V2Theme.kt fall back to material3 baseline colours (`secondaryContainer`, light `secondary`/`error`/`onError`, `outlineVariant`); the selected nav indicator is then ~1.85:1 (dark) / ~1.26:1 (light) against `surface` (inferred from baseline values, material3 version not read). Disabled states not computed. |
| 15 | Release build: minify, R8 full, shrinkResources, baseline profile | ABSENT | `app/build.gradle.kts:36-40` (`isMinifyEnabled = false`, nothing else); no `app/proguard-rules.pro`; `gradle.properties:1-7` has no R8 setting; dependencies `app/build.gradle.kts:225-232,239` have no `profileinstaller`/baseline-profile module | Release APKs are unshrunk, unobfuscated and have no baseline profile. Release is gated by `checkReleaseGate` (`app/build.gradle.kts:103-123,185-189`). |
| 16 | Startup: parsing / digest / source-guard work on the main thread | PARTIAL (problem found) | Off main: `RussianCompanionApplication.kt:32-40` (store opens on a daemon executor); pack load and clip catalog on IO (`ui/V2App.kt:109-119`, `MainActivity.kt:33-46`, `RussianCompanionApplication.kt:66-77`); governed snapshots on `Dispatchers.Default` (`ui/V2Screens.kt:103-120`); digests on `Default` (`ui/V2App.kt:230,264,287,…`). On main: first lesson composition calls `modelPlayable` (`ui/V2ListenPanel.kt:37`), which lazily lists all packaged assets recursively (`AndroidPracticeAudio.kt:28,184-199`); tap path does asset copy + `prepare()` synchronously (`AndroidPracticeAudio.kt:75,201-214`, `SequentialPlayback.kt:109`) | No JSON parsing, SHA-256 or source-guard on the main thread in production (the inline path in `ui/V2UiWork.kt:44` and `ui/V2Runtime.kt:15-17` is Robolectric-only). The main-thread cost is asset I/O: `app/src/main/assets/audio` holds 1000 files (17 MB) and the listing calls `assets.list` once per entry. Separately, the "Loading curriculum" screen (`ui/V2App.kt:120-124`) waits for the whole pack parse and for every verified clip's bytes to be read (`RussianCompanionApplication.kt:70-76`) before the first usable screen. Whether `V2PackLoader.load` validates is not visible from the allowed paths. |
| 17 | Splash screen API and windowBackground | PARTIAL | No `core-splashscreen` dependency (`app/build.gradle.kts:225-232`); theme parent `android:Theme.Material.NoActionBar` (`res/values/themes.xml:3`); `windowBackground` hard-coded `#FF121212` (`res/values/themes.xml:6`, `res/values-v27/themes.xml:6`); `res/values-night/themes.xml:3` sets nothing | The splash API is absent. A dark window background exists but is fixed, so a user in light mode sees a dark window before the light UI (`CompanionLightColors` background `#F7F2EA`, `ui/V2Theme.kt:42`), a visible flash. The night variant (`values-night`) wins over `values-v27` in night mode and sets no items, so the transparent-bar and background items are not applied there. |
| 18 | Haptics and transitions (durations, reduced motion) | PARTIAL | Haptics: no `HapticFeedback`/`performHapticFeedback` in `ui/`. Transitions: `ui/V2NavHost.kt:67` uses the default `NavHost` with no `enterTransition`/`exitTransition`; no `animate*`/`AnimatedVisibility`/`tween` in `ui/` | Haptics absent. Transitions are library defaults (the stock fade; duration set by the navigation-compose version, which was not read). No app-level reduced-motion code; Compose animations follow the system animator-duration scale on their own. |
| 19 | Background work (WorkManager/services) | ABSENT | No `work`/`workmanager` dependency (`app/build.gradle.kts:225-232`); no `<service>`, `<receiver>`, `<provider>` in `AndroidManifest.xml:7-22` | Only a startup executor (`RussianCompanionApplication.kt:32-40`) and ViewModel coroutine scopes (`ui/V2WriteCoordinator.kt:51`, `ui/V2BackupCoordinator.kt:76`). For an offline app this absence is by design, not a defect. |
| 20 | Screenshot testing (Roborazzi/Paparazzi) | ABSENT | `app/build.gradle.kts:1-6` (plugins) and `:234-239` (test deps: junit, robolectric, androidx test core, compose ui-test); no screenshot library | Robolectric Compose tests exist, but no image-diff setup. Blueprint line 408 asks for large-phone screenshots before freeze. |

### Contrast ratios (item 14), WCAG 2.x relative luminance

Dark (`ui/V2Theme.kt:19-35`)

| Foreground on background | Ratio | Needs | Result |
|---|---|---|---|
| onBackground on background | 16.37 | 4.5 | pass |
| onSurface on surface | 15.03 | 4.5 | pass |
| onSurface on surfaceVariant | 12.49 | 4.5 | pass |
| onSurfaceVariant on background (`V2Status`) | 13.78 | 4.5 | pass |
| onSurfaceVariant on surface | 12.65 | 4.5 | pass |
| onSurfaceVariant on surfaceVariant | 10.51 | 4.5 | pass |
| primary on background / surface / surfaceVariant | 13.09 / 12.02 / 9.99 | 4.5 | pass |
| onPrimary on primary | 12.55 | 4.5 | pass |
| onPrimaryContainer on primaryContainer | 10.11 | 4.5 | pass |
| secondary on background / onSecondary on secondary | 10.43 / 10.43 | 4.5 | pass |
| error on background / surface; onError on error | 11.03 / 10.13; 7.72 | 4.5 | pass |
| outline vs background / surface / surfaceVariant | 6.05 / 5.55 / 4.62 | 3.0 | pass |

Light (`ui/V2Theme.kt:37-49`)

| Foreground on background | Ratio | Needs | Result |
|---|---|---|---|
| onBackground on background | 15.43 | 4.5 | pass |
| onSurface on surface | 16.69 | 4.5 | pass |
| onSurface on surfaceVariant | 13.25 | 4.5 | pass |
| onSurfaceVariant on background / surface / surfaceVariant | 8.52 / 9.21 / 7.32 | 4.5 | pass |
| primary on background / surface / surfaceVariant | 7.60 / 8.22 / 6.52 | 4.5 | pass |
| onPrimary on primary | 8.03 | 4.5 | pass |
| onPrimaryContainer on primaryContainer | 12.14 | 4.5 | pass |
| outline vs background / surface / surfaceVariant | 4.19 / 4.54 / 3.60 | 3.0 | pass |

Not defined in V2Theme.kt (material3 baseline defaults, inferred, not read from the library): light `secondary` 5.79 on background, light `error` 5.80 on background, `secondaryContainer` (nav indicator) vs `surface` 1.85 dark / 1.26 light, below 3:1 for a state indicator. Disabled-state contrast was not computed. `windowBackground` `#121212` against the light background `#F7F2EA` is 16.81:1, i.e. a stark dark-to-light flash rather than a contrast problem.

## Packet A scope (learner-facing UX, accessibility, audio behaviour)

The prompt did not define the packets. This split is a proposal; adjust as needed.

- Item 3: Russian keyboard hint on typed-answer fields.
- Item 5: predictive back opt-in and a confirm-before-discard on mid-lesson back.
- Item 6: user-visible message when a clip fails to play (decode failure, focus denied).
- Item 7 (behaviour): audio focus release after clip end, resume policy, becoming-noisy/Bluetooth handling, playback `AudioAttributes`.
- Item 9: playing-state indicator and a stop/replay affordance on audio buttons.
- Item 10: bundled serif for Russian reading text and a combining-acute (U+0301) rendering check.
- Item 11: letter tile and nav bar at 200% font scale.
- Item 12: Russian language tag on Russian text for TalkBack; descriptions for play buttons beyond their label.
- Item 13: icon plus text for correct/incorrect feedback.
- Item 14: define the missing colour tokens (nav indicator, light error/secondary) so they are not baseline purple, and re-check indicator contrast.
- Item 18: haptics and an explicit reduced-motion policy for transitions.

## Packet B scope (performance, build, release, test infrastructure)

- Item 7 (performance): preload current-step clips; stop copying assets and calling `prepare()` on the tap path; reuse one player instead of creating one per play.
- Item 15: enable minify and resource shrinking for release, add `proguard-rules.pro`, add a baseline profile and `profileinstaller`.
- Item 16: move the packaged-asset listing out of first composition (and avoid one `assets.list` call per file); consider whether the startup load must read every verified clip's bytes before the first screen.
- Item 17: core-splashscreen and a day/night-correct `windowBackground`; fix the night theme.
- Item 20: add screenshot tests (Roborazzi or Paparazzi) for the large-phone and 200%-scale cases.

Item 19 (background work) has no scope: its absence is by design for this offline app.
