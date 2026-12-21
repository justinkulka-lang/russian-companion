# W-M2 independent audit: Windows Unit 7 pilot

- **Reviewer:** Claude Code (read-only audit, 2026-12-21)
- **Commit reviewed:** `e7d93121d176eb8673482c1aa73ce8ca4b9b2ec5` on `codex/windows-pilot` (WIN-14 DONE handoff). Last code commit: `423bc854517c177c32dbe9ffa990cb793bb65a6a`.
- **Baseline:** `e88f8e71d962e7509d4672a37f8713eccba52c7c` (WIN-04 starting work); governance revision `3f645c72d`.
- **Governing documents read:** `WINDOWS_MASTER_AUTHORITY.md` v2.0, `WINDOWS_ROADMAP.md`, `WINDOWS_LEARNING_SPEC.md`, `WINDOWS_BACKLOG.md`, Windows section of `WORK_QUEUE.md`, `AGENTS.md`, `CLAUDE.md`, `windows/README.md`.
- **Files reviewed in full:** `windows/core/.../Agreement.kt`, `windows/core/.../AgreementTest.kt`, `windows/desktop/.../Main.kt`, `windows/check_binding.py`, the Agreement and recall source lines of `app/src/main/assets/lessons/unit-07.md`.

**Independence.** Every commit from `f1e6a4ae` through `e7d93121` is authored by Cursor Agent (co-authored by the owner account). WIN-01 to WIN-03 were Codex. Claude Code wrote none of the code under review. No application code, test, queue entry or governance file was changed by this audit. This file is the only addition.

**This audit is not owner acceptance, not independent verification and not a release approval.** Those remain with Codex (verification) and the Product Owner (acceptance and device or learning evaluation).

## Verdict

**Not ready for independent verification or owner acceptance.** The milestone is in scope, offline and passes its own checks, but four High findings remain. Two give the learner false or missing results information, one lets a single Enter press discard the session, and one is a gap between the checks the backlog requires and the checks actually run for WIN-12 and WIN-13. No Blocker was found.

| Severity | Count |
| --- | --- |
| Blocker | 0 |
| High | 4 |
| Medium | 6 |
| Low | 8 |

## What was verified

| Check | Result |
| --- | --- |
| Scope after governance `3f645c72d` | Only `WORK_QUEUE.md`, `Agreement.kt`, `AgreementTest.kt` and `Main.kt` changed. Every code commit touched only its task's permitted paths (WIN-12 and WIN-13 only U and T). Every queue commit was queue-only. |
| Offline and persistence | No `java.net`, file, preferences, environment, socket or HTTP use in any `windows/` Kotlin file. State is in memory only. |
| Core tests (Linux, JDK 21, this container) | `./gradlew -p windows :core:test`: 24 tests, 0 failures, 0 errors. |
| Packaged UI check (Linux, `:desktop:run --args=--check`) | Passed at 750 × 490 and 1440 × 900. This was not the packaged Windows `.exe`; the Windows result relies on CI. |
| Release-input binding | `python3 -I windows/check_binding.py`: exit 0, digest `b590d5d6b534cc3a455dc01324a44ced4ddde048c560cb79024449a15ee0e530` across 1,703 files. |
| CI at `423bc854` | [Windows pilot](https://github.com/justinkulka-lang/russian-companion/actions/runs/50856093460) success. [Generated files](https://github.com/justinkulka-lang/russian-companion/actions/runs/50856093516) success. [Engineering verification (Android)](https://github.com/justinkulka-lang/russian-companion/actions/runs/50856093452) still in progress when this audit was written (job `verify` started 17:18 UTC). See L5. |
| Source bindings | All 12 teaching phrases and all 5 recall phrases are bound to the packaged lesson and fail closed on removal or change (tested). The two familiar-form phrases are verbatim from the Say it aloud line. |
| Grading | Optional stress, explicit misplaced stress, Latin or mixed input, blank input, NFC/`й` handling and the 36 same-row wrong-column corrections behave as specified. |
| Repair queue | Distinct misses, never-retried first, failed retries to the end, one removal per correct repair, invalid input does not move the queue, first-pass score fixed. |
| Recall gate | 4:59.999… refused, 5:00 accepted, one recall per window, restart resets the wait. |

## High findings

### H1. One Enter press on the results screen restarts practice and discards the session, even when recall is due

`Main.kt` attaches the page focus requester to **Shuffle and try again** on the results screen (`Action("Shuffle and try again", Modifier.focusRequester(focus), …)`), and the focus effect fires when the round ends. When the five-minute wait ends, **Start recall F4** appears but is not focused. The pilot teaches "Enter to check, Enter again to continue", so the next habitual Enter activates the restart.

Reproduced in a scratch copy (not committed) with real Compose key events at 750 × 490: after a 12-question round the focused node was "Shuffle and try again"; with the clock at 5:00 it was still "Shuffle and try again"; one Enter produced "0 of 12 attempted / Complete the phrase". The practice scores and the elapsed wait were gone.

Spec: "Keep the next action clear", "visible next action", and "Restart clears prior in-memory scores only with clear user action." A default-focused destructive control on a keyboard-first screen does not meet this.

### H2. Recall results are not reported by group

WIN-10 requires the learner to "distinguish fresh first attempts, per-item help, pre-recall refresher and corrections per group". WIN-11 requires "recall groups separately with correct denominators". `Round` keeps only aggregate counters (`firstRight`, `helped`, `helpedRight`, `repairs`) and no per-item outcomes, so no group result can be computed. The results screen shows a fixed line, `Reserved adjective forms    3      ·      Familiar form, new noun    2`, which is the number of items in each group, not how the learner did in each group.

The supporting test (`sessionSummaryDenominatorsStaySeparateFromGuidedTries`) asserts only that the two group sizes add up to 5. The WIN-11 handoff says results show "recall group denominators", which overstates what was built. This matters because the two groups test different things (unseen adjective forms against familiar forms with a new noun), and the spec requires them to be reported separately.

### H3. After a restart that follows a used recall, the results screen makes false statements

`Lesson.submit` sets `finishedAt` only when `!recallUsed`, and `restart` carries `recallUsed = true` forward. A probe (scratch copy, not committed) that completed practice, completed recall, restarted and completed a second practice gave `finishedAt = null`, `recallStartedAt = null`, `practice = null`. The results screen then shows:

- "Practice elapsed time including pauses: still in progress." The round is complete.
- "Time between practice and recall start: 0 s." No recall followed this round. The value comes from the `?: 0` fallback in `Main.kt`.
- Nothing saying that recall is unavailable for the rest of this window.

Spec (WIN-11): "If skipped, unavailable, empty denominator or not yet started, say so", and results must give an "accurate local session summary".

### H4. The keyboard, accessibility and layout checks required for WIN-12 and WIN-13 were not run, yet both tasks are DONE

The WIN-12 backlog checks require "real packaged Compose events at both sizes covering Tab, Shift+Tab, Enter and page shortcuts, hints, guided wrong/right, return to draft/locked response, recall and results" and verification of "semantics labels and selected/disabled state". The packaged check (`checkWindow`) sends one Tab and then asserts only that "Correct." is still visible. It does not check which control has focus. Shift+Tab is never sent. Selected and disabled state are never asserted; the check only confirms that some node's description contains "Form ". Tab during recall and on results is not exercised.

WIN-13 requires checks of "focus and mouse/keyboard scroll". No scroll event is sent at either size.

Section 5 of the authority allows `DONE` "only after task checks pass on the recorded work". These two tasks were closed on weaker checks than the backlog requires. M4 below is a focus defect that the missing checks would likely have caught.

## Medium findings

### M1. Empty denominators are shown as "0 of 0"

A round with no help shows `Without help    12 of 12      ·      With help    0 of 0` (reproduced). A round where every answer used help shows "Without help 0 of 0". Spec: "Show valid and useful denominators, neutral 'no answers' for empty subsets."

### M2. The final results screen drops the practice summary

After recall, the screen keeps only "Earlier practice N of 12 right on the first try". The practice's assisted subset, the correct share of that subset and its repairs are no longer shown. The "Without help / With help" and "You corrected N in review" lines that follow describe the recall round, but nothing labels them as recall. WIN-11 asks for the 12-question counts, the assisted subset and repairs to be shown as well as the recall groups.

### M3. Guided comparisons give away the column before asking for it

Before the learner picks a column, the target card is captioned "Feminine singular" and the instruction says "Press 1–4 or choose a column. кни́га is feminine." Both state the answer to the column step. WIN-06's outcome is to "progress from choosing a gender/number column to choosing the matching adjective form". With the answer on screen, the column step tests nothing. Guided work is unscored, so the score is not affected, but the teaching step is.

### M4. Focus is lost after a guided choice

`LaunchedEffect(lesson) { if (page != PRACTICE || round.current == null) keys.requestFocus() }` moves focus to the root box after every state change on Learn, Compare and results. Reproduced: Tab to "Column Neuter", Enter, and the focused node became the unlabeled root, which has no visible focus indicator. A learner using Tab and Enter loses their place after each choice. (The 1–4 shortcuts still work.) Spec: "clear focus", "predictable" focus order.

### M5. Screen-reader semantics are thin

Titles have no `heading()` semantics. Check feedback (correct, correction, layout slip) has no live region, so it is not announced after Enter. Every `Action` sets a content description equal to its visible text, which may be read twice. The handoffs correctly say that no assistive-technology test was done; this finding is from code inspection only. Spec: "appropriate screen reader semantics".

### M6. Reveal hint is offered during recall

`revealHint()` and the **Reveal hint F5** button are available in delayed recall and show the category and row before checking. Use is counted as help, so the score is not inflated. The spec says recall "continues to have its distinct cue policy" and lists "no category-answer leak before checking". Whether a counted, opt-in hint during recall is allowed is not stated. This needs a manager or owner decision rather than a builder's choice.

## Low findings

- **L1. The injected clock is bypassed on restart.** `Lesson.restart` calls `open(Page.PRACTICE)` with its default `System.nanoTime()`. In production all times use `System.nanoTime()`, so the values are consistent. In the packaged check, where the clock starts at 0, a restart records a real nanosecond time. WIN-11 asks for a clock that tests can inject.
- **L2. Elapsed seconds are rounded up.** `elapsedSeconds` rounds up, so 300.000000001 s shows as 301 s. The overstatement is small, but rounding down or to the nearest second describes observed time more conservatively.
- **L3. One reserved phrase is not verbatim in the lesson.** "интере́сная кни́га" is built by reordering the predicative sentence "Э́та кни́га интере́сная." The other four recall phrases appear verbatim. This item dates from WIN-03 and the W-M2 spec accepts the three WIN-03 items. It does sit awkwardly with "Do not … combine words into new unseen phrases". It is listed for owner or content review, not as a W-M2 defect.
- **L4. Typing the dictionary form in recall gets a generic spelling cue.** For a reserved item, entering "ста́рый" returns "Check the spelling of the whole adjective." This follows the neutral-cue rule, but the learner entered the masculine form shown on screen, so the cue may mislead.
- **L5. Android regression never completed on any W-M2 commit.** "Engineering verification" was cancelled on every commit from `ba2589e6` to `4e6b9199` by the next push. The run for `423bc854` was still in progress during this audit. Each handoff recorded "still running at handoff" and none was later updated to say the run was superseded. Section 5 of the authority asks for the exact status, including supersession.
- **L6. The Learn page does not state the row cue in words.** It says "find … the row from the dictionary form" but never says that -ый means hard, -о́й means stressed ending and -ий means soft. "Soft uses different endings" is vague. A beginner can infer the cue from the masculine column only.
- **L7. A restart erases the Learn/Compare disclosure.** If the learner opens Learn after a completed round and then restarts, `openedAfterPractice` resets. The rule exposure before the restart is not reported before the later recall.
- **L8. No completion state after comparison 9 of 9.** The last comparison shows no "Next comparison" and nothing says the guided set is finished.

## Gaps already disclosed by the builder (confirmed, not new findings)

Recall is same-window only and is not a retention measure. Masculine and soft transfer examples are missing. There is no persistence. Physical keyboard, Windows DPI scaling, window chrome and screen-reader behavior are unverified. The packaged checks run at Density 1.0 only.

## Suggested next step

Per section 1 of the authority, the Product Owner decides whether these findings go back to a builder. The work would be a corrective task set for H1–H4 (and any Medium items the owner accepts) on the same three permitted paths, then a delta audit by a reviewer who did not write the fixes. Nothing in this audit authorizes WIN-15, a new milestone or user testing.
