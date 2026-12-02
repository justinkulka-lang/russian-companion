# Cursor builder handoff (from 2026-11-30)

Read with builder-handoff.md, interim-pm-authority.md, interim-pm-log.md and owner-decisions-2026-11-16.txt (all on owner/prep-reports). Those govern; this file adds the Cursor-specific procedure that prevents the Block 5 failure patterns.

## Roles (no exceptions)
- Codex = interim PM. Writes every Cursor prompt. Every prompt starts with the line "FOR CURSOR (builder) — <task id>".
- Cursor = builder. Runs only prompts that start with "FOR CURSOR". If a prompt starts with anything else, do nothing and say "Not a Cursor prompt."
- Owner = relays prompts and reports, nothing else.
- Cursor never reviews Codex's plan as PM, and Codex never reviews its own builds. Block 5's independent review (T18f-R) is done by Cursor because Codex built Block 5.

## Why Block 5 kept failing (and what Cursor does instead)
1. Targeted tests missed cross-cutting guards -> Cursor runs the GUARD SUITE below before every push. No exceptions.
2. Mirror/pin files left stale (content-checks.json, review-copy.json, typed TSV, digests, candidate.json, listen-check locators, ReviewedCurriculumSourceGuard registry) -> the D56f checklist plus D66 and D72 rules, every packet.
3. Builders could not read CI logs (403) -> Cursor reads them with gh on the owner's machine: gh run view <id> --log-failed.
4. Work lost in ephemeral sessions -> Cursor works in the owner's local clone; still push WIP to wip/<task> before each test run.
5. Prompts pasted into the wrong tool -> the FOR CURSOR rule above.

## GUARD SUITE (run before every push; add the touched unit's own Unit<NN>*Test classes)
./gradlew testDebugUnitTest --quiet \
 --tests '*ReviewCopyTest' --tests '*ContentChecksTest' --tests '*TypedKeyCitationTest' \
 --tests '*ReleaseSourceDigestTest' --tests '*DeviceAcceptancePackageTest' --tests '*PhraseAuditTest' \
 --tests '*FrozenSourceBindingTest' --tests '*ProductOwnerAcceptanceBoundaryTest' \
 --tests '*ReviewedCurriculumSourceGuardTest' --tests '*AcceptanceBoundaryTest' \
 --tests '*AudioVerificationBindingTest' --tests '*OwnerResultsBindByClipTest' \
 --tests '*SelectionWordBoundaryRuleTest' --tests '*UnitTestAndBinderTest' \
 --tests '*Units2125SourceIntakeTest' --tests '*Units2630SourceIntakeTest' --tests '*Units610SourceIntakeTest' \
 --tests '*CurriculumDesignDiagnosticsTest' --tests '*OptionPresentationTest' --tests '*WidenedLearnerVoiceLintTest' \
 --tests '*CumulativeReviewA228Test' --tests '*Unit1ReviewPackageTest' --tests '*UnitReviewPipelineTest' \
 --tests '*BatchBUnits2125Test' --tests '*Phase2BoundedClaimsTest' --tests '*ContentAuditCorrectionTest' \
 --tests '*S1IntakeAdmissionTest' --tests '*CurrentPhase2TupleMutationTest' --tests '*BatchECapabilityResearchTest' \
 --tests '*UiStringLintTest' --tests '*CompletionEvidenceCorrectionTest' --tests '*Block*CloseoutTest'
Plus the D66 search: search app/src/test only for every id you retired, renamed or changed, and add those classes.
If the guard suite fails for a reason the task did not anticipate, apply the D70 table; if still failing after one fix, push to wip/<task> and report. Never push red to the PR branch.

## Before the block close-out push (T18f) only
Run the FULL suite once locally with --quiet (it is time, not tokens, on the owner's machine), and push only if it is green. This replaces waiting 3 hours to discover a failure.

## First Cursor task: T-CUR-0 preflight (no changes)
Codex issues it first. It confirms JDK/Android SDK/Gradle run, gh is authenticated and can read run logs, the local clone is on the current branch heads, and runs the guard suite on the current Block 5 head to record a baseline (which tests already fail and why).

## Report format
(1) modified files, (2) concise summary with test pass/fail counts for the guard suite, (3) unresolved edge cases — under 40 lines.

## Block 6 authority (D76, 2026-11-29)
For T19 (Block 6, Units 26-30) Cursor applies the D70 decision table in interim-pm-authority.md (including D71, D72, D75b rows) itself, without asking, and records each decision as C1, C2, … in audit/prep/cursor-log.md on owner/prep-reports, one entry per unit (commits, guard-suite result, decisions with reasons, anything parked). The hard limits in that table still apply: park and log, never decide them. Units never wait on each other; a parked unit is skipped and the next started.
