# Russian Companion for Windows

This developer pilot tests one part of Unit 7, nominative adjective agreement. It uses the personal edition at `6a6dda4b` as its starting point. The Android project, release gates and application data stay separate. The pilot has no sign-in, API, network calls, telemetry or runtime AI. It is not a release candidate.

## Run from the repository root

Use a full JDK 21 with `jpackage`. The existing Gradle wrapper resolves build dependencies on the first build. The installed application needs no connection. No Android SDK is needed for this build.

```powershell
.\gradlew.bat -p windows :core:test :desktop:run
```

Select the Russian layout in Windows. Type just the adjective and press Enter to check, then Enter again to continue. An English keyboard slip does not count as an attempt. Stress marks are optional. A supplied accent in the wrong position gets separate feedback.

Each round uses all twelve phrases in a shuffled order. Misses reappear after the first pass. A correction never increases the first-pass result. The round is held in memory only. Closing the window clears it. Nothing imports, writes or synchronizes a learner profile.

## Build and verify on Windows

```powershell
.\gradlew.bat -p windows :core:test :desktop:createDistributable
if ($LASTEXITCODE -ne 0) { throw "Gradle failed" }
$exe = Resolve-Path 'windows/desktop/build/compose/binaries/main/app/RussianCompanionPilot/RussianCompanionPilot.exe'
$check = Start-Process -FilePath $exe.Path -ArgumentList '--check' -Wait -PassThru -WindowStyle Hidden
if ($check.ExitCode -ne 0) { throw "Content check failed" }
```

The check loads the bundled lesson and verifies all twelve model forms without opening a window. The app image includes its own Java runtime. Keep the entire folder together. The image is for engineering checks only. No installer or release is published.

The [Windows workflow](../.github/workflows/windows-pilot.yml) runs the tests, creates the app image and starts it with `--check`. Its separate Linux job checks the Android source fingerprint because Android counts every workflow file among its release inputs. On a clean checkout with committed line endings, `python3 -I windows/check_binding.py` reports any mismatch without editing files. The Android release tests and approval gates still apply.

## Boundaries

- `core` holds plain Kotlin/JVM parsing, answer checks and round state. It has no Android or UI dependencies. Only the desktop build consumes it today.
- `desktop` contains the Compose window and keyboard interaction. Its UI and process do not access the Android database or preference files.
- The build reads `app/src/main/assets/lessons/unit-07.md` from the same checkout. It packages only this lesson. Follow the personal edition source and review rules in [AGENTS.md](../AGENTS.md) for content edits. Invalid table structure fails the tests.
- The root Gradle build remains Android-only. Always pass `-p windows` for desktop work. Both builds read the existing version catalog.
- Keep private recordings, study histories, local configuration and credentials out of Git. This repository is public.

## Scope of the pilot

A full Unit 7 pilot would include instruction, independent typed answers, delayed practice on different examples and a keyboard-accessible review. Compare it with the Android lesson using equivalent unseen questions after a delay, along with completion time and requests for help. Today's twelve example phrases are for checking the software. They cannot establish a learning advantage or a proficiency level.
