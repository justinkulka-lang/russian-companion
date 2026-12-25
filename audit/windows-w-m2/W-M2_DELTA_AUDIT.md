# W-M2 delta audit: Windows Unit 7 pilot

- **Date:** 2026-12-22. Read-only audit.
- **Final code commit:** `d47da5d541679749b043ab1077e78214c0096f38`
- **Baseline:** `e7d93121d176eb8673482c1aa73ce8ca4b9b2ec5`
- **Brief:** Manager record 5 in the Windows section of `WORK_QUEUE.md`. Criteria: `WINDOWS_CORRECTIVE_BACKLOG.md` (F01–F04 and M6), WM2-F05 and F06 in the queue, and `WINDOWS_LEARNING_SPEC.md`. Original findings: [PR 89](https://github.com/justinkulka-lang/russian-companion/pull/89).

This is not independent verification, owner acceptance or release approval.

## Verdict

**The delta audit passes. H1, H2, H3, H4 and the M6 policy each PASS.** No Blocker or High finding remains. Two Medium and four Low findings are listed below. The manager should fix or explicitly defer them before Codex verification, as the corrective backlog requires. D1 is the one most likely to affect a learner.

| Item | Result |
| --- | --- |
| H1. Enter on results discards the session | **PASS** |
| H2. Recall outcomes per group | **PASS**, with residual D2 |
| H3. False statements after a post-recall restart | **PASS** |
| H4. Keyboard, semantics and scroll coverage | **PASS**, with residuals D1, D3 and D4 |
| M6. Counted hint during recall | **PASS** |
| F05 and F06 regressions, including layout | One found, Low (D3). Spacing is restored. |

## Reviewer and conflicts

The reviewer is Claude Code (Claude Opus 5.6) in a separate thread from the temporary manager. This thread wrote none of the code, tests, correction orders or manager records. All eight commits that change `windows/` between the two SHAs were authored by Cursor Agent.

Conflict to weigh: the temporary manager, who wrote the F05 and F06 orders, and the PR 89 auditor are also Claude Code under the same account. The thread is separate but the tool is not. Codex verification remains the check by a different tool.

## Method

I added a separate probe to throwaway copies of the baseline, `bfe99816` (F04), `eb141bb5` (F05) and the final commit. It drives the real `Pilot` composable with Compose key, mouse and wheel events, an injected learner clock and an advancing frame clock. It keeps its own tally of expected results. Nothing from it was committed. I also broke individual behaviors on purpose and ran the project's own `--check` against each.

| Check | Result |
| --- | --- |
| Core tests at the final commit | 27 run, 0 failures |
| `--check` at the final commit, Linux | Passed |
| `check_binding.py` | Exit 0, digest `b590d5d6b534cc3a455dc01324a44ced4ddde048c560cb79024449a15ee0e530`, unchanged from PR 89 |
| Changed code paths | Only `Agreement.kt`, `AgreementTest.kt` and `Main.kt` |
| Network, file or preferences APIs in `windows/` Kotlin | None found |
| CI on `d47da5d5` (confirmed by API, not rerun) | [Windows](https://github.com/justinkulka-lang/russian-companion/actions/runs/51048989291), [Generated files](https://github.com/justinkulka-lang/russian-companion/actions/runs/51048989283) and [Android](https://github.com/justinkulka-lang/russian-companion/actions/runs/51048989359) succeeded |

## Evidence

### H1: PASS

On the baseline, my probe reproduced the defect: focus was on Shuffle and try again, and Enter left "0 of 12 attempted". At the final commit, at 750×490 and 1440×900:

- Enter, held Enter, numeric keypad Enter and Space before recall is due left all four counters unchanged. The timer kept running. Leaving and returning changed nothing.
- Restart opened a confirmation with Cancel focused. Pressing Enter twice on Shuffle was safe. Esc cancelled, and navigating away dropped the confirmation.
- When the wait ended during a confirmation, focus stayed on Cancel and F4 did nothing. With default focus, Start recall took focus and Enter started recall.
- Results after recall survived repeated Enter. Only Confirm restart cleared the scores.

### H2: PASS

My probe answered recall in randomized orders with a mix of right and wrong answers, F5, the hint button, F1, F2, invalid input, help after checking, help during repairs and repeated misses. It covered 14 complete recall sessions: 8 at 750×490 and 6 at 1440×900, including all-assisted and all-wrong sessions. The full displayed line for both groups matched the probe's own tally every time, and the groups added up to the overall counters. No answer appeared before checking.

### H3: PASS

On the baseline, the second practice after recall showed "still in progress" and "0 s". At the final commit, at both sizes, it showed "Practice elapsed time including pauses: 33 s." for a 33-second practice and "Recall already used in this window. Earlier wait and recall times are unavailable." F4 did not start a second recall. A restart before recall gave a fresh wait, refused one nanosecond early and accepted at exactly five minutes.

### H4: PASS

- Tab completed a full cycle on Learn, Compare, solved Compare, practice, correction, results, recall and Recall complete, and Shift+Tab reversed it. Every labeled stop was fully visible at both sizes.
- Selected state was exclusive on Learn and correct on Compare. Solved forms and an empty Check answer were disabled, and a mouse click on them did nothing. All nine comparisons can be completed by keyboard.
- Wheel and PageDown/PageUp moved the content at density 1.35. At density 1.0, no page state I visited overflowed at 750×490 or 1440×900.

The project's checks now detect the failures they name:

| Behavior deliberately broken | `--check` |
| --- | --- |
| Restart without confirmation; Confirm focused by default | Fails (18, 18) |
| Groups swapped; corrections forced to 0 | Fails (60, 60) |
| Practice finish not recorded after recall; unavailable message removed | Fails (80, 80) |
| Hint not counted as help | Fails (14) |
| Sidebar selected state removed; disabled state removed | Fails (100, 100) |
| PageDown disabled; wheel disabled | Fails (120, 120) |
| Inner page spacing removed | Fails (130) |
| Scroll position shared between pages and questions | **Passes; see D4** |

### M6: PASS

F5 and the visible button revealed only the category and row. Both marked the current answer HELP USED before checking and counted once in the correct group, including when repeated. Help after checking, or during repairs, never changed first-try results. The page states "Recall hint is assistance. A hinted answer is not independent."

### Regressions and layout

- At 1440×900, Learn, Compare, practice and correction are pixel-identical to the baseline. Recall and the results pages differ only by the intended new text and controls.
- At 750×490, padding and gaps are tighter than the baseline. That came from F04 and is disclosed in the F05 order. No clipping or overlap was seen.
- `minimumSize` applies to the whole window, so the usable area is smaller than 750×490 on Windows. I also tested 734×451, my estimate of that area. Everything fit except recall with a hint and a keyboard-layout slip together. There Check answer falls below the fold, but Enter still works and the page scrolls.

## Remaining findings

### Medium

**D1. After a comparison is solved, focus lands on Start practice instead of Next comparison.** Reproduced at both sizes on comparison 1 of 9. "Correct" appears, focus is on Start practice, and Enter opens practice, skipping the other eight comparisons. If the learner returns to Compare to finish them, the first practice question is marked HELP USED. Cause: both controls carry the same focus requester when a comparison is solved but is not the last. This is not a regression; the baseline behaves the same way. It does miss F05-1, which says focus goes to the first relevant new control. The packaged check tabs to Next comparison first, so it does not notice.

**D2. Empty subsets still show "0 of 0" (M1, still open).** The overall line shows "With help 0 of 0" or "Without help 0 of 0". The new group lines show "unassisted 0 of 0" when every answer in the group was assisted. A group with no attempts would correctly say "no answers". F02 asks for a zero denominator to be distinguished, and the specification asks for neutral "no answers" wording. The numbers are accurate.

### Low

**D3. Every page has one unlabeled Tab stop (regression from F05).** After the last study control, Tab moves to the root container, which has no label or visible focus. The next Tab continues normally, so it is not a trap. The baseline had it, F04 removed it, and F05 brought it back with the root `focusable()`.

**D4. The overflow checks are weaker than they look.** (a) The per-page scroll check still passes when one scroll state is shared by all pages and questions. At density 1.35 Compare nearly fits, so the shared offset resets by itself. At density 2.0 the shared version opened question 2 at question 1's offset, while the final code opened it at the title. The shipped behavior is therefore correct but unprotected. (b) The checks render every frame at time zero, so scroll-to-focus animations never run.

**D5. The restart warning is inaccurate after recall.** It still says restarting clears "the recall wait" when no wait exists, and does not say that recall will be unavailable in this window.

**D6. Clicking Reveal hint with the mouse leaves focus on that button.** The learner must return to the answer field before typing. F5 does not have this problem. The baseline behaves the same way.

### Status of earlier findings

- **M4:** fixed for selections and wrong choices. The solved-comparison case remains as D1.
- **L1:** fixed. Restart uses the injected clock.
- **L5:** met for this commit. Android CI completed successfully.
- **M2, M3, M5, L2, L3, L4, L6, L7 and L8:** deferred by the manager, not re-audited, still open.

## Not verified

- The packaged Windows `.exe` was not run here; that rests on CI. My runs were on Linux, where fonts differ from Windows and could change wrapping.
- A physical keyboard, the Russian keyboard layout, Windows display scaling, window borders and screen readers were not tested. Probe answers were set through the text field's accessibility action, not typed character by character.

## Next step

Return to the manager to record this result and to fix or defer D1–D6. Any code change needs its own check of the changed commit. After that, Codex performs independent verification, then the owner decides on acceptance. This audit does not authorize WIN-15, new work or user testing.
