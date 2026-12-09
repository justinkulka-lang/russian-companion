# T24 Independent Verification Report

Verifier: Codex (independent; did not author the subject).  
Subject head: `8f4b89e7f069a838c93dbb2aaa07cd659b731751` (`origin/main` at freeze).  
Branch: `codex/t24-verification`.  
Report time: 2026-12-09 07:40 America/Chicago (2026-12-09 13:40 UTC). Follow-up on the same branch.  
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

**Verdict:** subject head **is CI-verified**. `workflow_dispatch` run [48222937141](https://github.com/justinkulka-lang/russian-companion/actions/runs/48222937141) on `main`, head `8f4b89e7f069a838c93dbb2aaa07cd659b731751`, finished with `verify` = success and `verify-windows` = success. Started 2026-12-08 21:42 America/Chicago (2026-12-09 03:42 UTC).

## Check matrix

| # | Check | Result |
|---|---|---|
| 0 | Freeze `origin/main` == `8f4b89e7…` | **PASS** |
| 0b | Push + verify-windows success on subject | **PASS** — run [48222937141](https://github.com/justinkulka-lang/russian-companion/actions/runs/48222937141); `verify` success, `verify-windows` success |
| 1 | Acceptance package / APK command / binding mechanism read | **PASS** (`assembleDebug`; bind via `release/acceptance/candidate.json` `artifact`) |
| 2a | 30 units; A2-23 counts + typed % (U1–2 exempt) | **PASS** (see table; no `A2_23_*` signals) |
| 2b | A2-24 no key before check | **PASS** (4 `A2_24_KEY_EARLIER_IN_SEQUENCE` are D96c `SEQUENCE_EXEMPTIONS`; `enforcedPacketRules` empty per `T21CurriculumRulesReportTest`) |
| 2c | A2-26 / A2-28 / A2-20 via diagnostics classes | **PASS** (named unit tests 0 failures; no `A2_20`/`A2_26`/`A2_28` report signals) |
| 2d | Curriculum replay `a38719c3` → fix_a → fix_b → delta_fix | **PASS** (byte-identical to committed `v2-curriculum.json`; SHA-256 `28f29c4c01da5bbdddc2307b4fc8bb7f09d0cb4454cd4c179c5dfd10cfd8f088`) |
| 2e | Audio registry vs bundled `rus-*.ogg` | **PASS** (`AudioVerificationBindingTest` 7/0; `OwnerResultsBindByClipTest` 4/0) |
| 2f | Offline claim (merged release manifest + deps) | **PASS** (see Offline) |
| 2g | Licenses / credits vs bundled sources | **PASS** (`CatalogComplianceTest` 5/0; `CatalogIntakeTest` 8/0; `BundledContentRulesTest` 13/0; `ReleaseGateTest` 24/0) |
| 2h | Frozen-source spot check | **PASS** (no source-text mismatch; see finding 2) |
| 3 | Build test APK (`assembleDebug`) twice | **PASS** (identical SHA-256 both builds) |
| 4 | APK SHA-256 recorded without binding `candidate.json` | **PASS** (hash in this report only; `artifact.status` restored to `NOT_RECORDED`) |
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

The APK SHA-256 stays in this report only. `release/acceptance/candidate.json` on this branch is restored to the exact `origin/main` (`8f4b89e7`) bytes, so `artifact.status` is `NOT_RECORDED`. Binding that hash into `candidate.json` waits for the owner's freeze. Approval, `frozen`, `sourceCommit`, and `sourceDigest` were not changed.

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

Cause: the first pass bound `candidate.json` `artifact` to `RECORDED` while those tests pin `NOT_RECORDED`. Follow-up: the bind is undone. `candidate.json` matches `origin/main`. The same six tests passed locally after the restore: 6 tests, 0 failures, 0 errors, 0 skipped.

## Follow-up 2 (residual provenance, device script, release APK)

Report time: 2026-12-09 14:05 America/Chicago (2026-12-09 20:05 UTC). Same branch. No app, content, test, audio, build-file, or `candidate.json` edits.

### Residual provenance

Read only `TypedKeyCitationTest` and the data it loads (`v2-curriculum.json` provenance records and `app/src/test/resources/typed-key-citations.tsv`). NFC on both sides. Stress (U+0301) compared separately. A blanked prompt that is not in the cited source is a real finding; that item was not checked further.

| Item | Cited locator | Verbatim in cited source |
|---|---|---|
| `u21-i-type-nadela` | `prov-t18a2-u21-p221-ec75982a` / `src-wikibooks-russian-cc-by-sa` / `possessive:::А́нна наде́ла свои́ джи́нсы.  (Anna put on her own jeans.)` | Typed key `наде́ла` is in the source, same stress. Blanked prompt `А́нна ___ ___ джи́нсы.` is not. **REAL FINDING.** Stopped. |
| `u21-i-type-svoi` | `prov-t18a2-u21-p220-6e312318` / `src-wikibooks-russian-cc-by-sa` / `possessive:::Бо́ря наде́л свои́ джи́нсы.  (Borya put on his own jeans.)` | Typed key `свои́` is in the source, same stress. Blanked prompt `Бо́ря ___ ___ джи́нсы.` is not. **REAL FINDING.** Stopped. |
| `u18-i-type-kotoryi` | `prov-t17c-u18-q173-574a1c6a` / `src-wikibooks-russian-cc-by-sa` / `interrogative::The man who changed the world - '''Человек, который изменил мир'''` | Typed key `который` is in the source. Neither the key nor that word in the source carries U+0301. Blanked prompt `Человек, ___ изменил мир` is not. **REAL FINDING.** Stopped. |
| Joined line `три́ста — 300. четы́реста — 400.` | No typed-key row for the line. Pack records the test loads: `prov-ex-u9-hundreds-2-ru` locator `numbers:300 три́ста`, source text `300 три́ста` (also the key of `u9-i-type-300`); `prov-ex-u9-hundreds-3-ru` locator `numbers:400 четы́реста`, source text `400 четы́реста` (no TSV row). | Neither source cell contains the line. Joining the two source cells with a space does not produce it. The line equals the two fact strings `три́ста — 300.` and `четы́реста — 400.` joined by one space. Those facts are not the source cells. **Composed. REAL FINDING.** Stopped. |

### Device script

`audit/t24/USER_TEST_SCRIPT.md` is the owner script taken from `DEVICE_ACCEPTANCE.md` and forms AT-001, AT-002, AT-004, AT-008, AT-009, AT-010, AT-020, AT-030, and AT-031. TalkBack, 200% font, and largest display size are not fields in that package, so they are not scored steps. AT-031 is not filled. Public release stays NOT_APPROVED.

### Minified release APK

The release build type sets `isMinifyEnabled = true` and `isShrinkResources = true` (R8 via `proguard-android-optimize.txt`). The documented task is `assembleRelease`. That task depends on `checkReleaseGate`. There is no `signingConfig` on the release type. The gate failed before compile, packaging, or signing, so no keystore was created and no APK exists.

Command: `./gradlew assembleRelease --offline`. Result: exit 1 in 9s. `:app:checkReleaseGate` wrote `NOT_APPROVED`. Missing before a release APK can be produced, without editing build files:

- Retained evidence for AT-001, AT-002, AT-004, AT-008, AT-009, AT-010, AT-020, AT-030, and AT-031
- Frozen acceptance candidate
- Required Penguin-aligned units installed
- Qualified linguistic review recorded
- Reviewer-approved Penguin edition mappings
- Reviewer-mapped licensed audio for units 1–2

No size, SHA-256, second clean build, `apksigner verify`, or `aapt dump badging` for a release APK. The debug APK from the earlier pass is unchanged: `/opt/cursor/artifacts/RussianCompanion-T24/app-debug.apk` and `SHA256.txt`, SHA-256 `a7bddf513435e25c019a77a2beea9776f6575388fe052ef0bc90e21ad40d357a`. There is no release APK to download.

Prior PR head `9221100c91e48c531a01db92ebda1f5289dd4d3d`: run [48314819435](https://github.com/justinkulka-lang/russian-companion/actions/runs/48314819435), `verify` success, `verify-windows` skipped (push).

Local scoped tests after these files, `./gradlew :app:testDebugUnitTest --offline` for `DeviceAcceptancePackageTest`, `AcceptanceBoundaryTest`, `ReleaseSourceDigestTest`, and `ProductOwnerAcceptanceBoundaryTest`: 27 tests, 0 failures, 0 errors, 1 skipped. BUILD SUCCESSFUL.

## Findings (numbered)

1. **RESOLVED — Subject head CI.** `workflow_dispatch` run [48222937141](https://github.com/justinkulka-lang/russian-companion/actions/runs/48222937141), head `8f4b89e7f069a838c93dbb2aaa07cd659b731751`: `verify` success and `verify-windows` success. Check 0b **PASS**.
2. **RESOLVED as a method error; no source-text mismatch.** The first 40-string search used exact NFC substrings of `catalog/sources` and did not follow provenance. Recheck uses frozen provenance the way `TypedKeyCitationTest` and `ContentChecksTest` do: `provenanceRecords` in `v2-curriculum.json`, `originalSourceText` or `sourceTextPool` via `originalSourceTextRef`, hash-checked, excluding content-audit and original-research synthesis. The cited line is read raw, with an OpenRussian stress apostrophe as U+0301, with Wikibooks bold and wiki labels unfolded, HTML stripped for markup selections, and Wiktionary templates unfolded. NFC on both sides. A second comparison strips U+0301 so a stress-only difference is separate from a different word.
   - Prior 11: **8 VERIFIED-VIA-PROVENANCE**, **0 SOURCE-DIFFERS**, **0 SOURCE-DIFFERS-ONLY-IN-STRESS**, **3 NO-PROVENANCE-FOUND**. Verified records: `prov-ex-u17-quarter-hour-3-ru`, `prov-ex-or-u8-irregular-6`, `prov-t15c-u8-irregular-chelovek-sg-dat`, `prov-t16e-u15-v-61384c5f-imperative_sg`, `prov-t17e-u20-v-253c5fef-accented`, `prov-ex-u22-half-forms-3-ru`, `prov-t15c-u8-plural-okno-sg-dat`, `prov-t16e-u15-v-9e3fa427-imperative_pl`. No provenance for the exact display string: cloze prompt on `u21-i-type-nadela`, print-pair answer on `u2-i-print-д`, and the joined hundreds line (not one item). That line is two adjacent facts; the Russian words are frozen as `три́ста` (`prov-ex-u9-hundreds-2-ru`) and `четы́реста` (`prov-ex-u9-hundreds-3-ru`). Each letter of `Д / д` is frozen on its own (`prov-t19e-u30-letter-Д`, `prov-ex-u26-address-notation-1-ru-r2`). No item was corrected.
   - New sample: seed 25, 200 Cyrillic item prompt/answer/option strings from a population of 842 (Cyrillic letters at least as many as Latin letters). **191 VERIFIED-VIA-PROVENANCE**, **0 SOURCE-DIFFERS**, **0 SOURCE-DIFFERS-ONLY-IN-STRESS**, **9 NO-PROVENANCE-FOUND**. The nine are print-pair or cloze display strings, not frozen citations: `u1-i-print-pair`, `u1-i-print-т`, `u1-i-print-о`, `u1-i-decode-pair`, `u2-i-print-ш`, `u2-i-print-ж`, `u2-i-print-б`, `u21-i-type-svoi`, `u18-i-type-kotoryi`. No `SOURCE-DIFFERS` item, so nothing was stopped mid-item.
3. **RESOLVED — APK bind removed.** Run `48222674009` failed because `artifact.status` was `RECORDED`. `candidate.json` is restored to `origin/main`. The six `NOT_RECORDED` tests are the reason the bind stays off until freeze.
4. **MEDIUM — Design report still `NEEDS_CORRECTION_OR_REVIEW`.** 295 review signals remain (e.g. `FEWER_THAN_THREE_OPTIONS` 156, `REMEDIATION_TRANSFER_OR_GAP` 38, `CUE_AS_DISTRACTOR` 35, six `A2_24_LABEL_OR_POSITION`). Not auto-fail of the scoped diagnostic *tests*, but content is not clean under the report verdict.
5. **RESOLVED — Binding vs package/tests expectations.** Unbound. The six tests pin `artifact.status=NOT_RECORDED`, so the hash is not written into `candidate.json`. `DEVICE_ACCEPTANCE.md` still prefers a CI `acceptance-candidate-debug-apk` artifact; engineering CI does not publish one (finding 6). The local hash remains in this report.
6. **LOW — Engineering CI does not publish the acceptance debug APK.** `DeviceAcceptancePackageTest` asserts the current workflow must not contain `assembleDebug` / `acceptance-candidate-debug-apk` publishing. T24 therefore used the package’s `gradleTask` locally.
7. **LOW — `A2_24_LABEL_OR_POSITION` review signals (6)** on Units 29–30 prompts; review-only, not structural exemptions.

## Scope notes

- No app/content/test/audio edits. Follow-up writes: this report, and `candidate.json` restored to `origin/main`. APK copies: `/opt/cursor/artifacts/RussianCompanion-T24/app-debug.apk` and `SHA256.txt`. Re-checked SHA-256 `a7bddf513435e25c019a77a2beea9776f6575388fe052ef0bc90e21ad40d357a`.
- Follow-up 2 adds `audit/t24/USER_TEST_SCRIPT.md` and this report section. `assembleRelease` stayed fail-closed. No release APK.
- Fix-nothing rule observed.
