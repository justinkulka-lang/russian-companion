# T24 Independent Verification Report

Verifier: Codex (independent; did not author the subject).  
Subject head: `8f4b89e7f069a838c93dbb2aaa07cd659b731751` (`origin/main` at freeze).  
Branch: `codex/t24-verification`.  
Report time: 2026-12-08 21:40 America/Chicago (2026-12-09 03:40 UTC).  
Cutoff: 17:00 Central on 2026-12-09. No overnight runs. PR #79 / `codex/audio-phase2` not touched.

## CI on subject head

Re-query at report time:

```text
gh api "repos/justinkulka-lang/russian-companion/actions/runs?branch=main&event=workflow_dispatch&per_page=5"
→ empty (no workflow_dispatch runs returned for main)
gh api ".../actions/runs?head_sha=8f4b89e7f069a838c93dbb2aaa07cd659b731751"
→ empty
```

| Check | Result | IDs / notes |
|---|---|---|
| Push run on `8f4b89e7` | **NOT-RUN** | Commit only changes `WORK_QUEUE.md` (`paths-ignore`). No Actions run for this SHA. |
| `verify-windows` on `8f4b89e7` | **NOT-RUN** | No run for this SHA. Manual-only (`workflow_dispatch`). Not dispatched by verifier. |
| Nearest prior push on parent `8c4c3dde` | success (context only; not subject-head evidence) | Run `47701114269`; job `verify` `146245170691` success; job `verify-windows` `146245172228` **skipped**. |

**Verdict:** subject head is **not CI-verified**. Do not treat this head as verified from Actions. Owner-reported laptop dispatch (~21:34 CT 2026-12-08) was not visible via API at freeze or at report time.

## Check matrix

| # | Check | Result |
|---|---|---|
| 0 | Freeze `origin/main` == `8f4b89e7…` | **PASS** |
| 0b | Push + verify-windows success on subject | **NOT-RUN** |
| 1 | Acceptance package / APK command / binding mechanism read | **PASS** (`assembleDebug`; bind via `release/acceptance/candidate.json` `artifact`) |
| 2a | 30 units; A2-23 counts + typed % (U1–2 exempt) | **PASS** (see table; no `A2_23_*` signals) |
| 2b | A2-24 no key before check | **PASS** (4 `A2_24_KEY_EARLIER_IN_SEQUENCE` are D96c `SEQUENCE_EXEMPTIONS`; `enforcedPacketRules` empty per `T21CurriculumRulesReportTest`) |
| 2c | A2-26 / A2-28 / A2-20 via diagnostics classes | **PASS** (named unit tests 0 failures; no `A2_20`/`A2_26`/`A2_28` report signals) |
| 2d | Curriculum replay `a38719c3` → fix_a → fix_b → delta_fix | **PASS** (byte-identical to committed `v2-curriculum.json`; SHA-256 `28f29c4c01da5bbdddc2307b4fc8bb7f09d0cb4454cd4c179c5dfd10cfd8f088`) |
| 2e | Audio registry vs bundled `rus-*.ogg` | **PASS** (`AudioVerificationBindingTest` 7/0; `OwnerResultsBindByClipTest` 4/0) |
| 2f | Offline claim (merged release manifest + deps) | **PASS** (see Offline) |
| 2g | Licenses / credits vs bundled sources | **PASS** (`CatalogComplianceTest` 5/0; `CatalogIntakeTest` 8/0; `BundledContentRulesTest` 13/0; `ReleaseGateTest` 24/0) |
| 2h | Frozen-source spot check (40 random Russian strings) | **FAIL** (11 mismatches; listed in findings) |
| 3 | Build test APK (`assembleDebug`) twice | **PASS** (identical SHA-256 both builds) |
| 4 | Bind APK SHA-256 without freeze / approval change | **PASS** (`artifact.status=RECORDED`; `publicRelease=NOT_APPROVED`; `frozen=false`; `sourceCommit=null`; `sourceDigest` unchanged) |
| 5 | APK copy + install command for owner device | **PASS** (artifact paths below) |

Diagnostic unit tests invoked (scoped; not full suite):  
`AssessmentDiagnosticsTest` 10/0, `T21CurriculumRulesReportTest` 4/0, `ContentChecksTest` 9/0, `TypedKeyCitationTest` 5/0, plus audio/license classes above.

## A2-23 unit table (`reportCurriculumDesign`)

Units 1–2 exempt from typed percentage gate. Typed% = typedRequiredChecks / requiredChecks.

| Unit | checked | required | typed | typed% |
|---:|---:|---:|---:|---:|
| 1 | 23 | 23 | 3 | 13.0 (exempt) |
| 2 | 25 | 25 | 6 | 24.0 (exempt) |
| 3 | 21 | 21 | 7 | 33.3 |
| 4 | 21 | 21 | 7 | 33.3 |
| 5 | 22 | 22 | 8 | 36.4 |
| 6 | 24 | 24 | 9 | 37.5 |
| 7 | 44 | 44 | 15 | 34.1 |
| 8 | 29 | 29 | 10 | 34.5 |
| 9 | 51 | 51 | 16 | 31.4 |
| 10 | 32 | 32 | 11 | 34.4 |
| 11 | 21 | 21 | 13 | 61.9 |
| 12 | 21 | 21 | 9 | 42.9 |
| 13 | 20 | 20 | 11 | 55.0 |
| 14 | 21 | 21 | 15 | 71.4 |
| 15 | 21 | 21 | 15 | 71.4 |
| 16 | 21 | 21 | 9 | 42.9 |
| 17 | 36 | 36 | 13 | 36.1 |
| 18 | 20 | 20 | 16 | 80.0 |
| 19 | 20 | 20 | 12 | 60.0 |
| 20 | 20 | 20 | 12 | 60.0 |
| 21 | 21 | 21 | 15 | 71.4 |
| 22 | 20 | 20 | 6 | 30.0 |
| 23 | 20 | 20 | 10 | 50.0 |
| 24 | 23 | 23 | 9 | 39.1 |
| 25 | 23 | 23 | 7 | 30.4 |
| 26 | 26 | 26 | 11 | 42.3 |
| 27 | 20 | 17 | 9 | 52.9 |
| 28 | 20 | 20 | 14 | 70.0 |
| 29 | 29 | 29 | 9 | 31.0 |
| 30 | 24 | 24 | 9 | 37.5 |

Report verdict: `NEEDS_CORRECTION_OR_REVIEW` (4 structural `A2_24_KEY_EARLIER_IN_SEQUENCE` exemptions + 295 review signals including 6 `A2_24_LABEL_OR_POSITION`). No `A2_23_*` signals.

## Offline claim

- Source `app/src/main/AndroidManifest.xml`: no `INTERNET` / `ACCESS_NETWORK_STATE` / cleartext.
- Merged release manifest `app/build/intermediates/merged_manifest/release/processReleaseMainManifest/AndroidManifest.xml`: `uses-permission` only `RECORD_AUDIO` and app-defined `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. No `INTERNET`.
- `releaseRuntimeClasspath`: no okhttp / retrofit / ktor / firebase / volley / cronet / play-services / crashlytics / admob matches.

## APK build

Command (acceptance package / `candidate.json` `gradleTask`):

```bash
./gradlew clean assembleDebug
```

| Field | Value |
|---|---|
| Variant | debug (`app-debug.apk`) |
| Java | OpenJDK 21.0.12.1 |
| Gradle | 9.6.0 |
| Kotlin (Gradle report) | 2.3.21 |
| Android SDK platforms | android-37.0 |
| build-tools | 36.0.0 |
| Build 1 path | `app/build/outputs/apk/debug/app-debug.apk` |
| Build 1 size | 33979491 bytes |
| Build 1 SHA-256 | `a7bddf513435e25c019a77a2beea9776f6575388fe052ef0bc90e21ad40d357a` |
| Build 2 (clean worktree at same SHA) SHA-256 | `a7bddf513435e25c019a77a2beea9776f6575388fe052ef0bc90e21ad40d357a` (identical) |

`DEVICE_ACCEPTANCE.md` documents that local rebuild hash equivalence has **not** been demonstrated as a general property and tells operators not to expect a match to a CI artifact. This verifier observed matching hashes on two successive clean Linux VM builds; that does not claim general reproducibility or replace a CI `acceptance-candidate-debug-apk` artifact (engineering CI no longer publishes that artifact).

### Owner device install

```bash
adb install -r /opt/cursor/artifacts/RussianCompanion-T24/app-debug.apk
```

Delivered copies:

- `/opt/cursor/artifacts/RussianCompanion-T24/app-debug.apk`
- `/opt/cursor/artifacts/RussianCompanion-T24/SHA256.txt`

## Binding

Updated only `release/acceptance/candidate.json` `artifact` → `RECORDED` with the SHA-256/bytes above.  
Left unchanged: `publicRelease=NOT_APPROVED`, `frozen=false`, `sourceCommit=null`, `sourceDigest`, preserved candidates, forms result states.

## Draft PR CI (post-bind)

| Field | Value |
|---|---|
| Draft PR | https://github.com/justinkulka-lang/russian-companion/pull/80 |
| Push run on `39989dff` (report+bind commit) | **FAIL** — run `48222674009` |
| Job `verify` | **FAIL** — `148026533761` (1609 tests, **6 failed**, 1 skipped) |
| Job `verify-windows` | **skipped** (push; manual-only) |

Failed tests (all `ComparisonFailure` expecting `artifact.status == NOT_RECORDED`):

1. `DeviceAcceptancePackageTest.physicalDevicePackageStaysUnexecutedAndDoesNotApproveRelease` (line 113)
2. `ReleaseSourceDigestTest.committedCandidateRecordsTheCurrentSourceDigestAndIdentity` (line 53)
3. `Aud44CorrectionTest.reviewsMappingsAndReleaseStayUnsigned` (line 347)
4. `Aud53CorrectionTest.governanceStaysUnapproved` (line 400)
5. `OwnerGovernanceDecisionTest.historicalRecordsAndPremiumBlueprintStayUnchanged` (line 210)
6. `ProductOwnerAcceptanceBoundaryTest.productOwnerAcceptanceCannotMasqueradeAsQualifiedReview` (line 42)

Cause: T24 Step 4 bound `candidate.json` `artifact` to `RECORDED` while those tests still pin the pre-bind `NOT_RECORDED` state. Approval/`frozen`/`sourceCommit`/`sourceDigest` were not changed. **Fix-nothing:** verifier did not edit tests or unbind. Owner decision needed (update the six expectations for a recorded-but-unfrozen bind, or relocate the bind out of `candidate.json`).

## Findings (numbered)

1. **HIGH — Subject head has no Actions verification.** No push run and no `verify-windows` run for `8f4b89e7`. Owner dispatch not visible via API. Do not mark the head CI-verified.
2. **HIGH — Frozen-source spot check mismatches (11/40).** Seed `Random(24)`; predominantly Cyrillic strings from pack items/units; exact NFC substring search in `catalog/sources` (197 text files). Stopped per item on mismatch (no correction). Failures: `Передача начинается без четверти три.`; `лю́ди`; `челове́ку`; `сде́лай`; `три́ста — 300. четы́реста — 400.`; `отойти́`; `к полу́тора рубля́м`; `А́нна ___ ___ джи́нсы.`; `Д / д`; `окну́`; `де́лайте`.
3. **HIGH — Draft PR CI failed after APK bind.** Run `48222674009` on `39989dff`: 6 failures, all asserting `NOT_RECORDED` against the T24 `RECORDED` artifact bind (listed above). Binding left approval unfrozen/`NOT_APPROVED`.
4. **MEDIUM — Design report still `NEEDS_CORRECTION_OR_REVIEW`.** 295 review signals remain (e.g. `FEWER_THAN_THREE_OPTIONS` 156, `REMEDIATION_TRANSFER_OR_GAP` 38, `CUE_AS_DISTRACTOR` 35, six `A2_24_LABEL_OR_POSITION`). Not auto-fail of the scoped diagnostic *tests*, but content is not clean under the report verdict.
5. **MEDIUM — Binding vs package/tests expectations.** Recording `artifact.status=RECORDED` from a **local** `assembleDebug` diverges from `DEVICE_ACCEPTANCE.md` wording that prefers the CI `acceptance-candidate-debug-apk` artifact and from tests that still expect `NOT_RECORDED`. Confirmed by finding 3.
6. **LOW — Engineering CI does not publish the acceptance debug APK.** `DeviceAcceptancePackageTest` asserts the current workflow must not contain `assembleDebug` / `acceptance-candidate-debug-apk` publishing. T24 therefore used the package’s `gradleTask` locally.
7. **LOW — `A2_24_LABEL_OR_POSITION` review signals (6)** on Units 29–30 prompts; review-only, not structural exemptions.

## Scope notes

- No app/content/test/audio edits. Writes: this report, candidate artifact binding, APK artifact copy.
- `USER_TEST_SCRIPT.md` from the queue row description was **not** authored in this verification pass (out of the Step 0–5 script given to the verifier).
- Fix-nothing rule observed.
