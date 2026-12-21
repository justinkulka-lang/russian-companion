# W-M2 corrective backlog — independent audit return

Owner directed 2026-12-21. Manager: Codex. Baseline: `e7d93121d176eb8673482c1aa73ce8ca4b9b2ec5` (WIN-14 DONE handoff; code commit `423bc854517c177c32dbe9ffa990cb793bb65a6a`). The 24 core tests and [Windows workflow](https://github.com/justinkulka-lang/russian-companion/actions/runs/50856093460) passed but did not exercise the identified failures. The following are manager-verified defects from the owner's audit return; all four are open. W-M3 independent verification, acceptance, user testing and expansion are blocked pending corrective self-tests and an independent delta audit. See section 7 of [Master Authority](WINDOWS_MASTER_AUTHORITY.md).

## Exact scope for every correction

- `windows/core/src/main/kotlin/dev/russiancompanion/pilot/Agreement.kt`
- `windows/core/src/test/kotlin/dev/russiancompanion/pilot/AgreementTest.kt`
- `windows/desktop/src/main/kotlin/dev/russiancompanion/desktop/Main.kt`

Only these three code paths are permitted, plus separate queue-only promotion/claim/handoff commits. One writer at a time. Cursor is the recommended builder; any selected tool may implement with the correct writer claim. No new Russian content, lesson edits, additional features, dependency, Android, governance, CI, persistence, publication or release changes. Preserve all existing behavior outside the defects, source binding, offline operation, original counts and checks.

Execute F01 through F04 in order. Use the existing scope helper with the actual ID and writer. For each task, run the Windows README build and packaged checks at both sizes; verify exact work-commit Windows CI, Generated files and release-input check. Record actual results, remaining failures, code SHA and Android CI status. Never weaken a behavioral assertion; demonstrate the defect with a failing-before or equivalent discriminating regression test and passing-after. A builder may report DONE as self-tested, never audit closure. Each H finding remains pending independent delta audit until a reviewer confirms the fix on the final cumulative commit.

## WM2-F01 — H1: protect scores from accidental restart

**Outcome:** Enter on results cannot silently discard a completed round or recall wait.

**Scope:** Replace automatic focus on Shuffle and try again with a safe non-destructive results focus. When recall is due, Start recall must be the primary non-destructive action and reachable by keyboard (Enter or F4); do not steal focus from an active confirmation or ongoing deliberate keyboard interaction. Before due, Enter must preserve completed practice and wait. Restart in any results state must require an explicit, accessible confirmation explaining scores/wait will clear; default focus on Cancel or equivalent non-destructive control, Esc cancels. Do not let a single keypress/auto-repeat or navigation trigger restart. Preserve one recall per window and existing F1–F5 practice behavior. No storage.

**Checks:** Real packaged Compose key events at 750×490 and 1440×900: finish practice, press Enter before due and confirm 12 attempted, prior correct/assistance/repair counters and remaining timer are unchanged; navigate away/return before and after due; at due, Enter on default focused control starts recall or leaves results unchanged, and Start recall can be activated by keyboard without resetting the session. Explicitly focus and activate restart, verify confirmation and safe default, Cancel/Esc preserves results, then explicitly confirm restart and verify clear/reset. Cover recall-complete results and repeat Enter/key-up behavior. Check actual focus/visible state, not just existence of labels.

## WM2-F02 — H2: report actual recall outcomes per group

**Dependency:** WM2-F01 DONE.

**Outcome:** Both recall groups report actual outcomes, not only total sizes.

**Scope:** Retain immutable per-prompt first response and distinct repair outcome in memory keyed by the existing exact packaged prompt identity; derive counts by existing Agreement.recallGroup for the five known recall items. For each group separately display item total, attempted, first-try correct, assisted first attempts and assisted correct (and derive unassisted right/attempted), distinct corrections; distinguish no attempts/zero denominator. Show totals that reconcile with overall counters. Keep prerecall visit disclosure distinct from within-recall help. Retried misses cannot overwrite first-pass credit or inflate repair counts. Do not expose answers early or add recall items.

**M6 manager decision:** Keep optional F5 and the visible Reveal hint control during recall; both may reveal only category/row, clearly mark that current attempt assisted before response checking, and count once in the relevant group. Explicitly label the recall hint as assistance, do not present assisted recall as independent. F1/F2 help remains counted. Hint after a locked answer must not change the first-pass score. Repeated help and invalid input must not create attempts. Help during repairs never changes first-try counters. This settles the policy question, but M6 is not audited closed until the delta reviewer checks this behavior.

**Checks:** Deterministic mixed outcomes across both groups, including reserved assisted correct, reserved wrong then repaired, familiar unassisted correct and familiar assisted wrong then repaired; assert exact distinct per-group attempted/right/helped/helped-right/repairs, group totals vs aggregate and unassisted denominators. Include all-correct, all-wrong, partial, empty/no-denominator, wrong stress, mixed/blank, repeated failed retries, optional stress, F5 vs button and F1/F2, repeated hints and post-check help. Real packaged interaction at both sizes must answer the five items with a deliberately mixed pattern and repairs, then assert the displayed per-group values; a test of 3+2=5 alone is insufficient. Keep existing complete flow.

## WM2-F03 — H3: correct post-restart completion and recall status

**Dependency:** WM2-F02 DONE.

**Outcome:** Completed practice after a prior recall reports actual elapsed time and unavailable recall.

**Scope:** Record practice completion independently of recallUsed; distinguish active ordinary practice from recall by the actual phase (practice snapshot or equivalent). Use the injected monotonic clock consistently on restart and all completion paths. One recall per open window remains mandatory. Fresh practice resets previous scores and timing after explicit H1 confirmation. After a recalled session, subsequent completed practice must report its actual elapsed time including pauses, explicitly state recall has already been used in this window, and omit or label old wait/recall duration unavailable. Never fabricate zero seconds for an absent timestamp. Never label completed practice still in progress. New window can recall as before.

**Checks:** Deterministic clock tests for first practice, due recall, completed recall, restart after recall, second completed practice (including repair), no second F4 recall and no stale prior recall counters/timestamps. Also restart before recall (fresh five-minute delay), time zero as a valid observed value vs null, and completion without recall. Packaged checks at both sizes use explicit confirmed restart after recall, complete another practice with injected time, assert completed duration and unavailable recall message; assert no false still-in-progress, zero fallback wait, stale recall time, or second recall control. Verify scores/timers unchanged after blocked recall.

## WM2-F04 — H4: close actual keyboard, semantics and scroll coverage

**Dependency:** WM2-F03 DONE.

**Outcome:** Meet WIN-12 and WIN-13 acceptance criteria with real assertions rather than a Tab event alone.

**Scope:** Test actual Compose keyboard focus and navigation, selected/disabled semantics and scrollability for all existing learning states; fix demonstrated defects only in the allowed paths. Preserve H1–H3 checks, focus safety and existing visual design. No broader UX redesign.

**Checks:** At 750×490 and 1440×900, prove Tab and Shift+Tab move focus to expected controls in opposite directions and activate the intended action by Enter; verify F1–F5 and numeric choices, typed input, hint, guided column/form selection, wrong/right, locked response navigation and results/recall/restart confirm. Assert semantic selected state switches on Learn selectors and guide choices; disabled actions are semantically disabled/non-activatable (check empty answer, solved guide and recall availability) and do not mutate counters. Explicitly exercise scrolling on content exceeding minimum viewport via keyboard and mouse/Compose scroll input; assert scroll offset or visible/reachable target bounds change and can reverse, then activate a formerly offscreen relevant control without relying on semantics-only click to bypass focus. Where larger viewport has no overflow, assert content fits; if it overflows test scroll there too. Verify no clipping/overlap obscures essential content, focus visible/reachable, long/error states, both group results and final action. Run complete packaged regression and full core suite. Report physical keyboard, DPI and screen-reader evidence as unverified if not tested. Do not substitute a label-existence check or screenshots for behavior.

## Final exit and review gate

After F04 DONE, stop implementation. Preserve all four work SHAs, actual test/CI links and medium/low deferrals in the ledger. Record the Android engineering workflow status on baseline 423bc854 (run 50856093452), and final cumulative fix work SHA; if baseline canceled, record why if available and the superseding exact-code check status. No Android edits or bypasses. Current Android run may finish independently of correction work; unresolved failures require investigation; do not declare acceptance while required checks remain pending.

Next: independent delta audit of all four fixes and M6 policy against the exact cumulative final work SHA by a reviewer that did not implement them. Reviewer must reproduce the original failures or inspect discriminating tests, run/inspect required checks, verify scope and report each H PASS/FAIL with evidence. No self-audit. Independent verification follows only after a passing delta audit and resolution/explicit deferral of remaining findings. Owner acceptance follows required verification and gates. Do not promote WIN-15 or content expansion. Medium M2, M4 and other mediums besides the M6 policy, and lows, remain deferred/unclosed; request exact audit descriptions before authorizing separate fixes. No new implementation authority inferred from a finding.
