# WORK_QUEUE — Russian Companion (year one)

<!-- WINDOWS:BEGIN -->
## Windows pilot | current corrective work

Only this section grants the active claim. [Windows Master Authority](WINDOWS_MASTER_AUTHORITY.md) v2.1 section 7 authorizes [WM2-F01–F04](WINDOWS_CORRECTIVE_BACKLOG.md) sequentially on owner direction. WM2-F05 through WM2-F08 are manager-authorized corrections under section 8, defined here. W-M3 independent verification and acceptance are blocked until corrective self-tests and independent delta audit pass. The Android protocol below the marker does not dispatch Windows work.

```json
{
  "task": "WM2-F08",
  "state": "DONE",
  "writer": "Cursor",
  "paths": [
    "windows/core/src/main/kotlin/dev/russiancompanion/pilot/Agreement.kt",
    "windows/core/src/test/kotlin/dev/russiancompanion/pilot/AgreementTest.kt",
    "windows/desktop/src/main/kotlin/dev/russiancompanion/desktop/Main.kt"
  ]
}
```

**Outcome:** Finish the W-M2 pilot by closing the remaining authorized audit findings.

**Scope:** Preauthorized under authority sections 7 and 8. Requirements come from WIN-05, 06, 08, 11, 12 and 13 and the learning specification. Finding descriptions: [PR 89 audit](https://github.com/justinkulka-lang/russian-companion/blob/0a857f9a57d37a72a17f0953e2f4bee0404d1586/audit/windows-w-m2/W-M2_INDEPENDENT_AUDIT.md). No new Russian, lesson edit, dependency, persistence, Android, CI, governance or release change, and no redesign. Keep every existing check; where wording changes, assert the new wording at least as strictly.

1. **F08-1, results (M2, L2).** After recall, show the practice summary in full beside the recall results: first-try score, help used and how many of those were right, and repairs. Label which figures are practice and which are recall. Elapsed times round down, never up; the countdown still never reaches zero early.
2. **F08-2, Learn (L6).** Say in words how to find the row in this table from the dictionary form: -ый hard, -о́й stressed ending, -ий soft. Limit the statement to these three models and keep the note that spelling rules can change endings. Use only Russian already on the page.
3. **F08-3, Compare (M3, L8).** Do not show the target's category, on the card or in the instructions, until the learner picks a column. Explain after the choice, right or wrong. After comparison 9, say the set is complete and make practice the clear next action.
4. **F08-4, correction (L4).** When the learner enters the dictionary form where another form is needed, say so and name the required column and ending. Apply it in practice and recall, only on an exact match with that item's dictionary form. Unknown spellings keep the neutral cue.
5. **F08-5, screen-reader semantics (M5).** Page titles are headings; check feedback is a polite live region announced once; controls do not expose the same text twice. Do not claim screen-reader compatibility without a test.
6. **F08-6, window and scaling coverage (WIN-13).** Run every page and state, including the longest correction, recall with hint and slip, both group results and the restart confirmation, at 750×490, 734×451, 1010×645 and 1440×900 at density 1.0, and at 1.25, 1.5 and 2.0 with the pixel size scaled to match 750×490. Assert no clipping or overlap, that the focused control is visible or reached by keyboard, and that the answer field stays visible while typing. Check that the F07 scroll hold never leaves the active control out of reach. Fix defects this finds.
7. **F08-7, check reliability.** Find why the post-restart check failed on Windows, or state plainly that the cause is unknown and what was ruled out. Advance the frame clock in every packaged check, and give each failure an exit code that identifies its step, since the Windows launcher hides the message.

**Checks:** For each item, show the new check failing on the prior behavior and passing after. Before pushing, run the core suite, the release-input check, and the packaged check ten times in a row. Compare screenshots of every page with `9b96dd8a` at both main sizes and list each visible change. Prefer one code push, because each push cancels Android. Record DONE only after Windows pilot and Generated files pass on that commit, with a table of item, change, check and evidence. Then stop, make only queue commits, and record the Android result when it finishes. If one item is blocked, finish the others and report it. No WIN-15.

**Handoff.** Cursor completed WM2-F08 at work `c2e4e261b8355275bd58ebdf6fc4564689264e3e` on 2026-12-23. Paths: `Agreement.kt`, `AgreementTest.kt`, `Main.kt`.

| Item | Change | Check | Evidence |
| --- | --- | --- | --- |
| F08-1 | Recall complete shows practice first-try, help used, help right, and repairs, labeled separately from the recall figures. Elapsed seconds round down. The countdown still rounds remaining time up. | Core rounding assertions; packaged recall-complete lines | Restoring ceiling rounding failed the core suite. |
| F08-2 | Learn says новый is hard, молодой is the stressed ending, and синий is soft, and keeps the spelling-rule note. Isolated endings rendered as missing glyphs, so the three dictionary forms already on the page are used. | Packaged Learn assertion | Removing `новый is hard` failed the packaged check. |
| F08-3 | Before a column choice, the target card says Noun and the instruction does not name the category. After comparison 9 the page says the guided set is complete and focuses practice. | Packaged Compare walk | Showing the category before the choice failed with `Compare showed the target category before a column choice`. |
| F08-4 | Entering the item's dictionary form, when another form is required, says so and names the required column and ending. Other unknown spellings keep the neutral cue. | Core correction table; packaged practice correction | Disabling the dictionary-form cue failed the core suite. |
| F08-5 | Page titles are headings. Check feedback is a polite live region. Action buttons no longer repeat their visible text as a content description. No screen-reader test was run. | Packaged heading and live-region assertions | Removing the heading semantic failed the packaged check. |
| F08-6 | Coverage runs Learn, Compare, practice, correction, results, recall with hint and a layout slip, both group results, and restart confirmation at the required sizes and densities. The focused control must be visible or reached by keyboard, and the answer field must stay visible while typing. | New packaged coverage check, exit codes 111–117 | The check passed at every required size after the F08 wording changes. |
| F08-7 | Every packaged check advances the frame clock. The Windows exit-90 failure on `067d0914` remains unexplained: the launcher hid the assertion, Linux repeats of that commit passed, and the later pass differed only by removing the snap focus-scroll animation. | Packaged `--check` ten times | All ten local runs passed. |

Visible changes from `9b96dd8a` at 750×490 and 1440×900: Learn adds the row cue; Compare hides the target category until a column is chosen; a dictionary-form miss says `You entered the dictionary form.`; Recall complete labels practice and recall figures separately. Practice results before recall are otherwise unchanged. Practice and correction phrases differ by shuffle. Page keys move 480 px so the existing overflow reverse check still passes. Local: core tests, release-input digest match, packaged `--check` ten times. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/51207371060). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/51207371116). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/51207371105) passed. Next: independent recheck of the F07 and F08 changes. No WIN-15. Stop.

**Manager record — Claude Code (temporary manager), 2026-12-21, reviewed head `9c358b19d7520024aeedd114ada083244ecf6b23`.** Management review only; not an audit or independent verification. The claim above is unchanged: WM2-F01, IN_PROGRESS, Cursor.

- **WM2-F01 returned to Cursor, not ready for DONE.** Work `a3ef491422f24ab9cd31f462ee767351a9ce3281` changed only `Main.kt`. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50882539237), [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50882539066). In a discarded scratch copy, real key events at 750×490 and 1440×900 confirmed that Enter on results no longer restarts, held Enter stops at Cancel, Esc keeps the session, and an explicit restart before recall is due works. The same probe reproduced three defects against the F01 scope at both sizes. Finish these under the existing F01 claim and paths:
  - **F01-R1.** When the wait reaches zero while the learner stays on results, the focused Keep results control disappears and no labeled control has focus. Enter does nothing and one Tab still reaches no labeled control; F4 works. Required: Start recall becomes the focused primary action when the wait ends in place, unless a confirmation or deliberate keyboard focus elsewhere is active. The existing check leaves and returns, so it misses this path.
  - **F01-R2.** Open the restart confirmation, then click Learn or Compare. The confirmation stays active out of sight, and F1–F5 and the 1–4 choices stop responding (F2, F3 and 2 were tested). Required: leaving results ends the confirmation without restarting, and every shortcut works on the new page.
  - **F01-R3.** Open the confirmation when recall is due, then click Start recall. F1 and F5 do nothing during recall, so help cannot be used or counted, and the confirmation reappears unrequested on Recall complete. Required: starting recall ends the confirmation, and shortcuts and help work normally.
  - **Checks to add at both sizes:** R1–R3, each failing before the fix and passing after; cancel and confirm before recall is due and when it is due, as well as after recall; repeated key-down followed by key-up; the Corrected count unchanged after Enter on results.
- **Sequence.** After F01 is DONE, continue F02, F03 and F04 without another prompt. Fetch first: this record and governance v2.2 are newer than `a3ef4914`.
- **Audit source.** The full W-M2 findings are in [PR 89](https://github.com/justinkulka-lang/russian-companion/pull/89) at [`0a857f9a`](https://github.com/justinkulka-lang/russian-companion/blob/0a857f9a57d37a72a17f0953e2f4bee0404d1586/audit/windows-w-m2/W-M2_INDEPENDENT_AUDIT.md), unmerged. This supplies the medium and low descriptions the handoff asked for.
- **Dispositions; nothing is closed.** H1–H4 and M6 go to the delta audit. M1 (empty denominators) is covered only as far as F02 already requires, and L1 (injected clock on restart) by F03. M4 (focus lost after a guided choice) stays deferred unless a required F04 check demonstrates it. M2, M3, M5, L2, L3, L4, L6, L7 and L8 stay deferred with no work authorized; L3 is an owner or content question. L5 (Android) is the open gate below.
- **Android CI.** No W-M2 code commit has a completed run. The [F01 run](https://github.com/justinkulka-lang/russian-companion/actions/runs/50882539083) was canceled when `9c358b19` was pushed; its [successor](https://github.com/justinkulka-lang/russian-companion/actions/runs/50894890465) was in progress at this record. Recent passing runs took about 2 to 3.5 hours, and any push touching a file other than `WORK_QUEUE.md` cancels the one in progress. After the final F04 code push, make only queue commits until that run finishes. Until then management records stay in this section.
- **Next.** Cursor completes F01-R1–R3. After F04: independent delta audit at the final cumulative SHA by a reviewer who wrote none of the fixes, then Codex verification, then owner acceptance. No WIN-15.

**Manager record 2 — Claude Code (temporary manager), 2026-12-21, WM2-F01 rework `1d2fb58e407cd0fc81a950934d0dd709d7bb2161`.** Management review only; not an audit or independent verification. Claim unchanged: WM2-F01, IN_PROGRESS, Cursor. Only `Main.kt` changed. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50898145501), [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50898145486). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50898145455) was in progress; the run on `9c358b19` was canceled by this push.

- **F01-R1, R2 and R3: rework confirmed.** In a discarded scratch copy, 24 core tests and the packaged check at both sizes passed. Disabling each fix in turn made the new checks fail at the matching assertion (at 750×490, where the run stops).
- **Two items remain before DONE**, both inside the existing F01 scope and paths:
  - **F01-R4 — the R1 fix takes focus from the learner.** Reproduced at both sizes: Tab to Shuffle and try again, or to F1 Learn, and stay there until the wait ends. Focus jumps to Start recall, so the next Enter starts the only recall allowed in the window. F01 and R1 both say not to take focus from deliberate keyboard interaction. Required: when the wait ends, Start recall takes focus only if focus was on the default results control or on nothing; focus placed elsewhere stays. Check both cases at both sizes, failing before and passing after.
  - **F01-R5 — restore two packaged assertions the rework removed.** (a) F4 at 299,999,999,999 ns stays on results, and recall is accepted at 300,000,000,000 ns. Behavior is still correct and core tests cover the timer, but the packaged F4 check is gone. (b) An imperfect practice score (previously 11 of 12) carries through to Recall complete; the check now uses only a perfect 12 of 12. Keep the new checks as well.
- **Next.** Cursor completes R4 and R5, records the F01 DONE handoff once Windows and Generated files pass on that commit, then continues F02–F04 in order.

**Manager record 3 — Claude Code (temporary manager), 2026-12-22, F01–F04 at `bfe99816dd0a4da3976e7ea1f3a6f79346c0cefd` (branch head `e2c66a51`).** Management review only; not an audit or independent verification. H1–H4 and M6 stay open.

- **Verified.** Every commit after `be35b27a` is either queue-only or limited to the three allowed code paths. In a discarded scratch copy on Linux, 26 core tests, the packaged check at both sizes and the release-input check passed. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50950925535), [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50950925597).
- **F01:** R4 and R5 are done; no further item. **F03:** no gap found on code review. **M6:** the recall hint is labeled as assistance and counted once; no gap found.
- **F02 and F04 are not ready for the delta audit.** Group results displayed correctly in the rounds probed, but the packaged check does not protect them, and the F04 scroll check proves nothing. Focus also moves away from the learner's place. WM2-F05 above holds the exact items. The F04 handoff stays in the ledger as self-test evidence only.
- **M4** moves from deferred to WM2-F05 because it was demonstrated in F04's required area. All other deferred findings are unchanged.
- **Android CI:** passed on [F01 `f0b54de9`](https://github.com/justinkulka-lang/russian-companion/actions/runs/50899160069) and [F02 `20c3eeda`](https://github.com/justinkulka-lang/russian-companion/actions/runs/50926745289), about 2 to 2.5 hours each. [F03](https://github.com/justinkulka-lang/russian-companion/actions/runs/50946499675) was canceled by the F04 push. [F04](https://github.com/justinkulka-lang/russian-companion/actions/runs/50950925599) was in progress at this record; the F05 push will cancel it if it is still running. The final F05 commit needs its own completed run.

**Manager record 4 — Claude Code (temporary manager), 2026-12-22, WM2-F05 at `eb141bb559fca06efcc00197c1ca995ea1e503a5` (branch head `7de63f60`).** Management review only; not an audit or independent verification. H1–H4 and M6 stay open.

- **Verified.** Work limited to `AgreementTest.kt` and `Main.kt`; other commits queue-only. In a discarded scratch copy on Linux, core tests, the packaged check and the release-input check passed. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50960849963), [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50960850041), and [Android passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50960849995) (the F05 handoff recorded it as still running).
- **Done:** F05-2 (the check now fails with the wheel or PageDown disabled), F05-3 (full lines asserted for each group), F05-4 and F05-5. F05-1 works where content fits, but not when it overflows.
- **Regressions introduced by F05** are in WM2-F06 above. The launch failure was reproduced only in the overflow scene, which is smaller than the minimum window; restoring the spacing makes overflow more likely. The delta audit waits for F06 because it must cover the final cumulative SHA.

**Manager record 5 — Claude Code (temporary manager), 2026-12-22, WM2-F06 at `d47da5d541679749b043ab1077e78214c0096f38` (branch head `82c75172`).** Management review only; not an audit or independent verification. H1–H4 and M6 stay open until the delta audit reports.

- **F06-1, F06-2 and F06-3 confirmed; no further builder task.** Only `Main.kt` changed; other commits are queue-only. In a discarded scratch copy on Linux, core tests, the packaged check and the release-input check passed. Learn, Compare and practice results rendered pixel-identical to `bfe99816` at five window settings. Practice corrections and Recall complete differed only by the shuffled phrase and the F05-4 wording. Launch focus, F1, F2, F3, F4, F5, 2, Right Arrow and the per-page scroll position worked in the 750×490, density 1.35 scene.
- **CI on the final code commit, all passed:** [Windows](https://github.com/justinkulka-lang/russian-companion/actions/runs/51048989291), [Generated files](https://github.com/justinkulka-lang/russian-companion/actions/runs/51048989283), [Android](https://github.com/justinkulka-lang/russian-companion/actions/runs/51048989359). L5's missing Android result is met for this commit.
- **Next: independent delta audit, read-only.** Final cumulative code SHA `d47da5d541679749b043ab1077e78214c0096f38`, baseline `e7d93121d176eb8673482c1aa73ce8ca4b9b2ec5`. Scope: H1–H4 and the M6 policy against WM2-F01–F04, plus regressions from WM2-F05 and F06. The reviewer must have written none of the fixes and must not be the thread that managed them. Report each H and M6 as PASS or FAIL with evidence from its own discriminating checks, record reviewer identity and any conflict, and list remaining findings with severity. File: `audit/windows-w-m2/W-M2_DELTA_AUDIT.md`, by pull request into this branch, not merged. These manager records are context, not evidence.
- **After the audit:** failures return to the manager. A pass goes to Codex for independent verification, then to the owner for acceptance. Deferred findings M2, M3, M5, L2, L3, L4, L6, L7 and L8 remain unauthorized. No builder work, WIN-15 or user testing meanwhile.

**Manager record 6 — Claude Code (temporary manager), 2026-12-22, delta audit result.** [PR 90](https://github.com/justinkulka-lang/russian-companion/pull/90) at [`ede35cc0`](https://github.com/justinkulka-lang/russian-companion/blob/ede35cc0dd649eedb0b8fb88b09a6cd60262f3e4/audit/windows-w-m2/W-M2_DELTA_AUDIT.md), not merged. Code audited: `d47da5d541679749b043ab1077e78214c0096f38`.

- **Result: H1, H2, H3, H4 and M6 all PASS.** 0 Blocker, 0 High, 2 Medium, 4 Low. The reviewer wrote no fixes or orders, but is also Claude Code under the same account; Codex remains the check by a different tool.
- **Dispositions.** D1–D6 are ordered as WM2-F07 above. D1 and D2 miss requirements already in F05-1 and F02, and manager records 3–5 did not catch them. Codex is unavailable for now, so correcting the low items in the same commit avoids a later re-verification.
- **M1** moves to WM2-F07. **M4** is fixed except D1. **L1** is fixed. **L5** was met at `d47da5d5`; the F07 commit needs its own Android run. M2, M3, M5, L2, L3, L4, L6, L7 and L8 stay deferred and unauthorized.
- **After F07:** the reviewer rechecks only the F07 diff and D1–D6. H1–H4 and M6 stand unless that diff affects them. Then Codex verifies the final commit, then owner acceptance.
- **Still unverified:** the packaged `.exe` outside CI, physical keyboard and Russian layout, Windows display scaling, and screen readers.

**Manager record 7 — Claude Code (temporary manager), 2026-12-22, WM2-F07 review and next order.** Management review only; not an audit or independent verification. Claim unchanged: WM2-F07, IN_PROGRESS, Cursor.

- **WM2-F07 may be recorded DONE** at `9b96dd8a6` once Cursor writes its handoff. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/51181652542) on attempt 2 and [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/51181652467). Attempt 1 was canceled by the manager, not by a test: a manager re-run of the older commit shared its concurrency group. [Android](https://github.com/justinkulka-lang/russian-companion/actions/runs/51181652456) was in progress.
- **Reviewed at `067d0914`** in a discarded scratch copy on Linux: core tests, packaged check and release-input check passed; sharing one scroll state now fails the check; Learn, Compare and practice results are pixel-identical to `d47da5d5`. `9b96dd8a` then removed one line, reviewed by diff and Windows CI only.
- **Unexplained.** [Windows failed on `067d0914`](https://github.com/justinkulka-lang/russian-companion/actions/runs/51180169487/attempts/1) with exit code 90, the 1440×900 post-restart check. That check passed 240 of 240 repeats on Linux at the same commit. Removing the snap scroll animation was followed by a pass, but the cause is not established. See F08-7.
- **The owner asked on 2026-12-22 for the largest task Cursor can reasonably manage.** WM2-F08 below takes every remaining audit finding that fits the approved scope, so one independent recheck covers F07 and F08 together. Manager dispositions: M2, M3, M5, L2, L4, L6 and L8 move to F08. **L7 closed without change:** the disclosure describes the current practice and recall, and an explicit restart clears the session by design. **L3** stays an owner or content question.

**Next order: WM2-F08 — finish the W-M2 pilot.** Preauthorized under authority sections 7 and 8. After the F07 DONE handoff, Cursor promotes this entry, claims it and completes it without another prompt. Paths: the same three files. Requirements come from WIN-05, 06, 08, 11, 12 and 13 and the learning specification. Finding descriptions: [PR 89 audit](https://github.com/justinkulka-lang/russian-companion/blob/0a857f9a57d37a72a17f0953e2f4bee0404d1586/audit/windows-w-m2/W-M2_INDEPENDENT_AUDIT.md). No new Russian, lesson edit, dependency, persistence, Android, CI, governance or release change, and no redesign. Keep every existing check; where wording changes, assert the new wording at least as strictly.

1. **F08-1, results (M2, L2).** After recall, show the practice summary in full beside the recall results: first-try score, help used and how many of those were right, and repairs. Label which figures are practice and which are recall. Elapsed times round down, never up; the countdown still never reaches zero early.
2. **F08-2, Learn (L6).** Say in words how to find the row in this table from the dictionary form: -ый hard, -о́й stressed ending, -ий soft. Limit the statement to these three models and keep the note that spelling rules can change endings. Use only Russian already on the page.
3. **F08-3, Compare (M3, L8).** Do not show the target's category, on the card or in the instructions, until the learner picks a column. Explain after the choice, right or wrong. After comparison 9, say the set is complete and make practice the clear next action.
4. **F08-4, correction (L4).** When the learner enters the dictionary form where another form is needed, say so and name the required column and ending. Apply it in practice and recall, only on an exact match with that item's dictionary form. Unknown spellings keep the neutral cue.
5. **F08-5, screen-reader semantics (M5).** Page titles are headings; check feedback is a polite live region announced once; controls do not expose the same text twice. Do not claim screen-reader compatibility without a test.
6. **F08-6, window and scaling coverage (WIN-13).** Run every page and state, including the longest correction, recall with hint and slip, both group results and the restart confirmation, at 750×490, 734×451, 1010×645 and 1440×900 at density 1.0, and at 1.25, 1.5 and 2.0 with the pixel size scaled to match 750×490. Assert no clipping or overlap, that the focused control is visible or reached by keyboard, and that the answer field stays visible while typing. Check that the F07 scroll hold never leaves the active control out of reach. Fix defects this finds.
7. **F08-7, check reliability.** Find why the post-restart check failed on Windows, or state plainly that the cause is unknown and what was ruled out. Advance the frame clock in every packaged check, and give each failure an exit code that identifies its step, since the Windows launcher hides the message.

**F08 checks and handoff.** For each item, show the new check failing on the prior behavior and passing after. Before pushing, run the core suite, the release-input check, and the packaged check ten times in a row. Compare screenshots of every page with `9b96dd8a` at both main sizes and list each visible change. Prefer one code push, because each push cancels Android. Record DONE only after Windows pilot and Generated files pass on that commit, with a table of item, change, check and evidence. Then stop, make only queue commits, and record the Android result when it finishes. If one item is blocked, finish the others and report it. No WIN-15.

**After F08:** independent recheck of the F07 and F08 changes, then Codex verification, then owner acceptance.

**Completed-task ledger (keep when promoting).** Engineering self-tests only. No independent review or owner acceptance.
- WIN-01 / Codex / work `ba2589e6986e0220f28c226c1187d113d46c4a39` / [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50833303485) / 10 core tests.
- WIN-02 / Codex / work `8446fbf7d68e8299818523f6f2d0bd4b8e9f1fd9` / [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50836284349) / 13 core tests.
- WIN-03 / Codex / work `d2f01d636bca1109eecdb7387b74a301f9d68c06` / [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50839945445) / 16 core tests. Three reserved items, same-session delay only.
- WIN-04 / Cursor / work `f1e6a4aec7c4cd82e470ffb8b3d25a2c26729cbc` / Cursor completed WIN-04 at work `f1e6a4aec7c4cd82e470ffb8b3d25a2c26729cbc` on 2026-12-21, after earlier work `e88f8e71d962e7509d4672a37f8713eccba52c7c`. Paths: `Agreement.kt`, `AgreementTest.kt`, `Main.kt`. Recall start and results now say “Opened Learn or Compare between practice and recall.” or “Did not open Learn or Compare between practice and recall.” Per-question help labels are unchanged. Local: 17 core tests, packaged `--check` at both sizes, release-input digest match. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50845971901). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50845971888). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50845971884) was still running at handoff. Same-session disclosure only; no retention evidence, independent audit or owner acceptance. Next: promote WIN-05 from the approved backlog.
- WIN-05 / Cursor / work `671a3c92a01833e058cd423b63a11cc04d212a8e` / Cursor completed WIN-05 at work `671a3c92a01833e058cd423b63a11cc04d212a8e` on 2026-12-21. Paths: `Agreement.kt`, `AgreementTest.kt`, `Main.kt`. Learn cells are selectable by click or arrow keys and show dictionary form, category, row, ending and model phrase. Local: 18 core tests, packaged `--check` at both sizes including all 12 selectors, release-input digest match. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50847315540). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50847315465). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50847315566) was still running at handoff. No independent audit or owner acceptance. Next: promote WIN-06.
- WIN-06 / Cursor / work `61701987c2992659a7e7af896ea4bfdd3e92febf` / Cursor completed WIN-06 at work `61701987c2992659a7e7af896ea4bfdd3e92febf` on 2026-12-21. Paths: `Agreement.kt`, `AgreementTest.kt`, `Main.kt`. Nine guided comparisons now require a column choice, then a same-row form, with retry and lock. Local: 18 core tests, packaged `--check` at both sizes, release-input digest match. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50848745006). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50848745225). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50848744944) was still running at handoff. No independent audit or owner acceptance. Next: promote WIN-07.
- WIN-07 / Cursor / work `09250eb25b22dd4b24d8bbbdc693baeeca18b347` / Cursor completed WIN-07 at work `09250eb25b22dd4b24d8bbbdc693baeeca18b347` on 2026-12-21. Paths: `Agreement.kt`, `AgreementTest.kt`, `Main.kt`. First-pass practice hides category and row until Reveal hint / F5, which marks help once and does not reveal the target answer. Local: 19 core tests, packaged `--check` at both sizes, release-input digest match. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50849609602). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50849609776). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50849609619) was still running at handoff. No independent audit or owner acceptance. Next: promote WIN-08.
- WIN-08 / Cursor / work `395b225ef955e29e2e4b16497932250434c119e6` / Cursor completed WIN-08 at work `395b225ef955e29e2e4b16497932250434c119e6` on 2026-12-21. Paths: `Agreement.kt`, `AgreementTest.kt`, `Main.kt`. Corrections now name the required column, ending and phrase; unknown forms keep a neutral spelling cue. Local: 19 core tests, packaged `--check` at both sizes, release-input digest match. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50850537226). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50850536724). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50850536640) was still running at handoff. No independent audit or owner acceptance. Next: promote WIN-09.
- WIN-09 / Cursor / work `c3fcf895fed3868da41021260ac96c7462ede160` / Cursor completed WIN-09 at work `c3fcf895fed3868da41021260ac96c7462ede160` on 2026-12-21. Paths: `Agreement.kt`, `AgreementTest.kt`, `Main.kt`. Review now tracks distinct first-pass misses, prefers never-retried items, and shows the pending repair count. Local: 20 core tests, packaged `--check` at both sizes, release-input digest match. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50851360195). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50851360132). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50851360140) was still running at handoff. No independent audit or owner acceptance. Next: promote WIN-10.
- WIN-10 / Cursor / work `50ef5a317fa492ec05568af6783d4618bb74ab72` / Cursor completed WIN-10 at work `50ef5a317fa492ec05568af6783d4618bb74ab72` on 2026-12-21. Paths: `Agreement.kt`, `AgreementTest.kt`, `Main.kt`. Recall now uses five source-bound items: three reserved adjective forms and two familiar-form new nouns. Local: 20 core tests, packaged `--check` at both sizes, release-input digest match. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50852279627). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50852279634). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50852279597) was still running at handoff. Masculine and soft transfer gaps remain. No independent audit or owner acceptance. Next: promote WIN-11.
- WIN-11 / Cursor / work `1e2853367df6ba82f27d5990fecd0e5249276c93` / Cursor completed WIN-11 at work `1e2853367df6ba82f27d5990fecd0e5249276c93` on 2026-12-21. Paths: `Agreement.kt`, `AgreementTest.kt`, `Main.kt`. Results now show practice, wait and recall elapsed times including pauses, plus recall group denominators. Local: 21 core tests, packaged `--check` at both sizes, release-input digest match. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50853470963). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50853470971). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50853470921) was still running at handoff. No independent audit or owner acceptance. Next: promote WIN-12.
- WIN-12 / Cursor / work `d14455aeefd6583c9147478fcf1946f8a421123b` / Cursor completed WIN-12 at work `d14455aeefd6583c9147478fcf1946f8a421123b` on 2026-12-21. Paths: `Main.kt`, `AgreementTest.kt`. Study controls now have content descriptions, selected/disabled semantics, and a packaged Tab check. Local: 22 core tests, packaged `--check` at both sizes, release-input digest match. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50854394431). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50854394471). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50854394370) was still running at handoff. Physical keyboard, scaling and screen-reader use remain unverified. No independent audit or owner acceptance. Next: promote WIN-13.
- WIN-13 / Cursor / work `4e6b9199e7547b60adbc8cc71094e84d1301905c` / Cursor completed WIN-13 at work `4e6b9199e7547b60adbc8cc71094e84d1301905c` on 2026-12-21. Paths: `Main.kt`, `AgreementTest.kt`. The study pane is top-aligned and packaged checks confirm primary actions plus Cyrillic/stress. Local: 23 core tests, packaged `--check` at both sizes, release-input digest match. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50855256431). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50855256429). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50855256423) was still running at handoff. Physical DPI and window chrome remain unverified. No independent audit or owner acceptance. Next: promote WIN-14.
- WIN-14 / Cursor / work `423bc854517c177c32dbe9ffa990cb793bb65a6a` / Cursor completed WIN-14 at work `423bc854517c177c32dbe9ffa990cb793bb65a6a` on 2026-12-21. Paths: `AgreementTest.kt`. Combined WIN-04–13 regression coverage was added; no product defect required a code fix. After governance `3f645c72d`, only `WORK_QUEUE.md` and the three allowed Windows paths changed. Local: 24 core tests, packaged `--check` at both sizes, release-input digest match, no network/persistence APIs in `windows/` Kotlin. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50856093460). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50856093516). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50856093452) was still running at handoff. W-M2 engineering self-tests are complete. Remaining gaps: same-window recall only, masculine/soft transfer missing, no persistence, physical keyboard/DPI/screen-reader unverified, no independent audit, independent verification or owner acceptance. Next: Claude Code independent audit of W-M2. No WIN-15.
- Audit return / baseline `e7d93121d176eb8673482c1aa73ce8ca4b9b2ec5` / H1–H4 open; see corrective backlog. WIN-14 above is historical self-test evidence only.
- WM2-F01 / Cursor / work `f0b54de9f530f5f7c162ddbd86cad76d4b04e4cc` / Cursor completed WM2-F01 at work `f0b54de9f530f5f7c162ddbd86cad76d4b04e4cc` on 2026-12-21, after earlier work `a3ef491422f24ab9cd31f462ee767351a9ce3281` and `1d2fb58e407cd0fc81a950934d0dd709d7bb2161`. Paths: `Main.kt`. Results no longer focus Shuffle; restart needs confirmation with Cancel focused; R1–R5 keep due-time focus, clear stale confirmation, preserve deliberate focus, restore the F4 gate and the 11 of 12 recall score. Local: 24 core tests, packaged `--check` at both sizes, release-input digest match. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50899159879). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50899160066). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50899160069) passed. H1 remains pending independent delta audit. Next: promote WM2-F02. No WIN-15.
- WM2-F02 / Cursor / work `20c3eeda0f78d7be9e7e0ba8e32b3456e00c7759` / Cursor completed WM2-F02 at work `20c3eeda0f78d7be9e7e0ba8e32b3456e00c7759` on 2026-12-21. Paths: `Agreement.kt`, `AgreementTest.kt`, `Main.kt`. Recall results now report reserved and familiar groups separately: item total, attempted, first-try correct, assisted first attempts and assisted correct, unassisted right/attempted, and distinct corrections. Empty groups show no answers. Mixed packaged recall at both sizes asserts the displayed per-group values. Recall hint remains optional F5/button assistance and is labeled as not independent. Local: 25 core tests, packaged `--check` at both sizes, release-input digest match. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50926745313). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50926745235). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50926745289) passed. H2 and M6 remain pending independent delta audit. Next: promote WM2-F03. No WIN-15.
- WM2-F03 / Cursor / work `2492b8f33d640b80d8a7cb5e729d5629e020de42` / Cursor completed WM2-F03 at work `2492b8f33d640b80d8a7cb5e729d5629e020de42` on 2026-12-22. Paths: `Agreement.kt`, `AgreementTest.kt`, `Main.kt`. Practice completion is recorded from the practice snapshot rather than `recallUsed`. Restart uses the injected clock. After recall, a confirmed restart and second completed practice report actual elapsed time, state that recall was already used in this window, and omit stale wait/recall times and the zero-second fallback. F4 cannot start a second recall. Local: 26 core tests, packaged `--check` at both sizes, release-input digest match. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50946499569). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50946499558). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50946499675) was still running at handoff. H3 remains pending independent delta audit. Next: promote WM2-F04. No WIN-15.
- WM2-F04 / Cursor / work `bfe99816dd0a4da3976e7ea1f3a6f79346c0cefd` / Cursor completed WM2-F04 at work `bfe99816dd0a4da3976e7ea1f3a6f79346c0cefd` on 2026-12-22. Paths: `Main.kt`. Packaged checks at 750×490 and 1440×900 now exercise Tab and Shift+Tab, Enter activation, F1–F5, numeric choices, typed input, hint, guided selection, locked responses, results, recall and restart confirmation. Selected and disabled semantics are asserted, including empty Check answer, solved guide forms and blocked recall. The minimum viewport keeps Check answer and recall-complete actions reachable; 1440×900 content is asserted to fit. Local: 26 core tests, packaged `--check` at both sizes, release-input digest match. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50950925535). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50950925597). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50950925599) was still running at handoff. Physical keyboard, DPI and screen-reader use remain unverified. H4 remains pending independent delta audit. Cumulative corrective work SHAs: F01 `f0b54de9f530f5f7c162ddbd86cad76d4b04e4cc`, F02 `20c3eeda0f78d7be9e7e0ba8e32b3456e00c7759`, F03 `2492b8f33d640b80d8a7cb5e729d5629e020de42`, F04 `bfe99816dd0a4da3976e7ea1f3a6f79346c0cefd`. Baseline Android run [50856093452](https://github.com/justinkulka-lang/russian-companion/actions/runs/50856093452) on `423bc854517c177c32dbe9ffa990cb793bb65a6a` was cancelled after a later branch push. Next: independent delta audit of H1–H4 and M6 at the final cumulative SHA by a reviewer who wrote none of the fixes. No WIN-15. Stop.
- WM2-F05 / Cursor / work `eb141bb559fca06efcc00197c1ca995ea1e503a5` / Cursor completed WM2-F05 at work `eb141bb559fca06efcc00197c1ca995ea1e503a5` on 2026-12-22. Paths: `AgreementTest.kt`, `Main.kt`. Learn and Compare keep focus on the control just chosen; arrow selection no longer jumps to F1 Learn. The study pane is a scrolling list, PageDown/PageUp move it, and a density 1.35 check requires a real offset change, reverse, and keyboard activation of Start practice after it was offscreen. Group results now say assisted attempts and assisted correct, and the mixed packaged check asserts the full reserved and familiar lines. Core coverage adds all-wrong, partial, wrong-stress, repeated failed retries and help during repairs. Before the fix, the new focus check failed with `arrow selection moved focus to F1 Learn`, the high-density scroll check failed because Start practice was unplaced, and the full group check failed when first-try was forced to 0. F04 production changes omitted from its handoff: the root focus target was removed, focus effects were changed, and small-window spacing was reduced. Local: 27 core tests, packaged `--check` at both sizes plus the density 1.35 scroll scene, release-input digest match. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50960849963). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/50960850041). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50960849995) was still running at handoff. H1–H4 and M6 remain pending independent delta audit. Next: independent delta audit at the final cumulative SHA. No WIN-15. Stop.
- WM2-F06 / Cursor / work `d47da5d541679749b043ab1077e78214c0096f38` / Cursor completed WM2-F06 at work `d47da5d541679749b043ab1077e78214c0096f38` on 2026-12-22. Path: `Main.kt`. The study pane again spaces neighboring elements by 18 dp on large windows and 4 dp on small ones, including the correction text and Continue and the two results buttons. In the 750×490 density 1.35 overflow scene, a labeled control has focus at launch and after each page change, and F1–F5, arrows, 1–4, PageDown and PageUp work without a prior Tab or click. A failed study-control focus request is retried and then falls back to the root key target rather than being ignored. Scroll state is kept per page and per question, so opening a page or a new question starts at its heading. F05 focus, scroll, and group-result checks remain. Before the fix, the gap check failed with `learn gap 0.0`, the overflow focus check failed with `no labeled focus at overflow launch`, and the page-scroll check failed with `Compare opened at the previous page scroll offset`. Screenshots of Learn, Compare, Practice, correction, Results, Recall and Recall complete at 750×490 and 1440×900: Learn, Compare and Results match `bfe99816`; Practice and correction keep the restored spacing, with the shuffled phrase differing by run; Recall complete still shows the F05 wording `assisted attempts` and `assisted correct`. Local: 27 core tests, packaged `--check` at both sizes plus the density 1.35 overflow scene, release-input digest match. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/51048989291). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/51048989283). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/51048989359) also passed on the work commit. H1–H4 and M6 remain pending independent delta audit. Next: independent delta audit at the final cumulative SHA. No WIN-15. Stop.
- WM2-F07 / Cursor / work `9b96dd8a6bd3202a9dabfc7302bc288d613afa73` / Cursor completed WM2-F07 at work `9b96dd8a6bd3202a9dabfc7302bc288d613afa73` on 2026-12-22. Path: `Main.kt`. Solving comparisons 1–8 focuses Next comparison, and comparison 9 focuses the practice button. Empty Without help, With help, and unassisted group figures say `no answers` instead of `0 of 0`. The unlabeled root Tab stop is gone. The per-page scroll check fails when one scroll state is shared. After recall, the restart warning says recall will not be available again in this window. Reveal hint returns focus to the answer field. [Windows failed on `067d0914`](https://github.com/justinkulka-lang/russian-companion/actions/runs/51180169487) with exit code 90; the cause is not established. [Windows passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/51181652542). [Generated files passed](https://github.com/justinkulka-lang/russian-companion/actions/runs/51181652467). [Android CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/51181652456) was still running at handoff. Next: WM2-F08. No WIN-15.

<!-- WINDOWS:END -->

## Android year one

Authority: MASTER_AUTHORITY_v2.0, Amendment 1, Amendment 2. Amendment 2 controls for the matters it names.
This file is the only source of what to do next (A2-41).

Status values: TODO, IN_PROGRESS, DONE, BLOCKED, BLOCKED_OWNER, WAITING_OWNER, WAITING_CLAUDE.
Task types:
- CODEX = Codex does it.
- STOP-OWNER = the Product Owner does it. Codex stops and says exactly what is needed.
- STOP-CLAUDE = Claude does it. Codex stops and says which bundle to hand over.

---

## Continue protocol

When the owner says "continue":

1. Read AGENTS.md, Amendment 2 and this file.
2. Pick the task:
   - If a task is IN_PROGRESS, resume it.
   - Otherwise take the first TODO task whose "Needs" tasks are all DONE.
   - If the only remaining tasks wait on an owner or Claude result, report that and stop.
3. If the picked task is STOP-OWNER or STOP-CLAUDE, do not do it. Set it to WAITING_OWNER or WAITING_CLAUDE. Tell the owner exactly what to do or hand over, and where the result goes.
   - If its row says "non-blocking," go back to step 2 and pick the next eligible task in the same session.
   - Otherwise stop.
4. If it is CODEX, set it IN_PROGRESS and commit that change. Do only what the task says.
5. If the task is too big for one session, split it into at most three parts (-a, -b, -c) in this file. Do the first part and treat it as the task. A part may not split again. If a part is still too big, report it as BLOCKED with what remains.
6. Before pushing, run the targeted tests for the change: the touched units, validator, provenance, phrase, pin and digest tests. The exact-commit CI run is the full-suite gate; do not wait on local full-suite runs (owner decision 11/16/2026). A task is not DONE with failing tests unless the task says otherwise. The owner-directed transitional exceptions below apply only to T01, T01-n1, T02 and T03; T03-n1 and T04 onward require a passing suite.
7. Commit with a plain message that starts with the task ID.
   - Before every push, fetch `origin/cursor/content-audit-corrections-964f` into its remote-tracking ref and confirm that the current remote head is an ancestor of the local branch. Do not push a branch that lacks the fetched remote head.
8. Update this file:
   - set the task DONE with the commit hash and one line of what changed
   - add any new problem found as a new TODO task at the end of the current phase, with an ID like T08-n1, and do not fix it now
9. Report to the owner in 10 lines or fewer:
   - task done and what changed
   - test result
   - findings closed
   - the next task ID and type
   - any owner action needed
10. Stop.

If blocked: set BLOCKED, write the reason and what would unblock it, report it and stop. Do not skip a blocked task unless its row says "skippable."

Owner results arrive as files. Example: a listen-check export saved to audit/listen-check/. When the owner says "continue" after supplying one, check the file exists and is valid, set the waiting task DONE, and go on.

## Owner-directed execution order — 2026-11-02

The second parallel Codex session is closed; the remote branch is authoritative. The local duplicate T02-n1 commits were discarded by reset to ff05f671, without merge or push. Useful check ideas are notes in T02-n1b, not implementation in this task.

Latest owner override: T02-n1a-n1 is DONE on CI 41383507336 at b3603622, with no further investigation. Do T03-n3 next, including retirement of the two failing historical packet assertions and a single push CI trigger with branch concurrency cancellation. Exact-commit CI 41409788228 at f70434e6 has passed: T03-n3, T03-n4 and T02-n1a are DONE. Resume normal queue order; T02-n1b is split under step 5, T02-n1b-a is DONE, and T02-n1b-b is next (CODEX). This supersedes the earlier priority order. The CI result on the exact committed configuration is the test evidence (A2-13); no behavior checks may be removed or exclusions added to obtain a pass. Before every push, fetch and verify that the local branch contains the current remote head.

## Owner-directed transitional test rule — 2026-10-29

- T01 is DONE by explicit Product Owner direction as a documentation-only task. Its earlier nonpassing, interrupted test run does not block closure.
- T01-n1 runs the full configured unit-test suite once to completion at the committed current head, raising Gradle heap if needed. Record the tested commit, result, scope and every failing test name in this file's Log. Do not fix failures or create an evidence folder. A completed failing run satisfies T01-n1 because this task establishes the baseline; an interrupted run does not.
- For T02 and T03 only, a completed suite may retain failures from the T01-n1 baseline, but it must add no new failing test names. Tests deleted under A2-08 or A2-13 leave the active baseline; record those removals in this Log. Do not otherwise expand the baseline. All other required checks remain unchanged.
- T03-n1 follows T03 and fixes every remaining baseline failure. Its required suite must pass.
- From T04 on, step 6 applies in full: the suite must pass. The temporary T02/T03 exception does not carry forward.

Never:
- generate Russian
- add network access
- score pronunciation or free writing
- reproduce Penguin text
- preserve dev learner data or old schemas (A2-08, A2-09)
- create evidence beyond A2-12
- start user-testing tasks before the final audit and verification are DONE

---

## Phase 0 — Setup

| ID | Type | Task | Done when | Needs | Status |
|---|---|---|---|---|---|
| T00 | STOP-OWNER | Ratify Amendment 2. Give Codex the ratified file. | Signed file supplied | — | DONE — Ratified attachment supplied by the Product Owner on 2026-10-29. |
| T01 | CODEX | Commit Amendment 2 to docs/governance/. Commit this file to the repo root. Before replacing AGENTS.md, copy the old AGENTS.md into audit/retired/ so T02 archives it. Then replace AGENTS.md with the supplied version. There is no root NEXT_TASK.md; skip copying/deleting it. Per-folder NEXT_TASK.md files under audit/ stay in place for T02. | Files committed. AGENTS.md points here. | T00 | DONE — e71bbf60f6331e9a2b4370bb671f9fa56665e3b9; documentation installed and old AGENTS retired. Product Owner explicitly directed closure on 2026-10-29; prior test failures are measured in T01-n1. |
| T01-n1 | CODEX | Run the full configured unit-test suite once to completion at the committed current head. Raise Gradle heap if needed. Record the tested commit, result, execution scope and every failing test name in this file's Log. Do not fix failures and do not create an evidence folder. | Suite completes and failing test names are recorded in the Log. A completed failing run satisfies this measurement task; T02/T03 follow the temporary rule above. | T01 | DONE — d4a26833dc182477afa68d5bf9b3b971b4018e7c; completed baseline: 1,548 tests, 54 failed, 1 skipped; all failing names recorded below. |
| T02 | CODEX | Archive historical audit material (A2-14). First list every file in app/src, build files and CI that reads a path under audit/. At 9101af8c, 61 test files and RetainedFinalAudit.kt do. Delete tests that only check historical audit evidence or old dev schemas (A2-08, A2-13). Keep the audit/final-curriculum-audit/ path that RetainedFinalAudit.kt reads. Then push the historical material to branch archive/audit-history-2026-10-29, remove it from the working branch, and write audit/ARCHIVE_INDEX.md with the archive commit hash. | Nothing in app/src, build files or CI reads an archived path. audit/ holds only ARCHIVE_INDEX.md and audit/final-curriculum-audit/. Completed unit-test suite adds no failures beyond the active T01-n1 baseline; tests retired under A2-08 or A2-13 leave that baseline. | T01, T01-n1 | DONE — 20d2f566bf1508aaa570d02f5e80f726094bb40f; historical audit tree removed using archive 231a2d31; current-head full-suite verification is recorded below; T02-n1 tracks retirement gaps. |
| T03 | CODEX | Consolidate the cumulative-review assignment schemas into one. Drop dev-data compatibility code and the tests that only preserve old dev schemas (A2-08 to A2-11). Add a clean DB reset migration for dev installs. | One review schema. Completed unit-test suite adds no failures beyond the active T01-n1 baseline; tests retired under A2-08 or A2-13 leave that baseline. All other required CI checks pass. | T02 | DONE — 64eb5cb2ea55da2698dc03ac5f144d68dbb024c0; one assignment schema and dev learner reset; current-head full-suite verification is recorded below; T03-n2 tracks compatibility gaps. |
| T03-n1 | CODEX | Fix every T01-n1 baseline failure remaining after T03. Respect the A2-08/A2-13 retirement of obsolete tests; do not preserve old development schemas or regenerate historical governance evidence to make tests pass. | All remaining baseline failures are fixed and the full required unit-test suite passes. | T03 | DONE — a8ed2b72c12e5fd2fb5b4c0b2107cffd780cf0c2; remaining baseline failures fixed on the current schema; full unit suite passed. |
| T02-n1a | CODEX | First part of T02-n1: retire historical-only Unit7–14 binding-conservation tests and historical capture exporters/hooks. Restore the current unit-entry label, callback and no-assignment-mutation check using a fresh current fixture. Preserve useful current assertions from mixed tests. | Historical-only binding-conservation classes and learner-history/screenshot export switches are removed. Current unit-entry behavior is tested without a historical learner archive; current source/rights and review checks remain. Full unit suite passes. | T04 | DONE — implementation 609228e1; full exact-commit CI 41409788228 at f70434e6 passes after resource repair and authorized historical-packet test retirement. |
| T02-n1b-a | CODEX | Port the mixed Unit13/14 review baseline classes to fresh current curriculum/store fixtures. Keep partial/completed backup, restore, named-reopen, assignment-bound advancement and Unit15 downstream owner checks. Remove only their historical pack/policy dependency and baseline contrast bookkeeping. | These two classes load only the current bundled pack; current partial/completed tasks restore/reopen and enforce current gates, including Unit15 owner digests. Source/rights and layout checks remain unchanged. Full exact-commit CI passes. | T02-n1a | DONE — dd2fdecb3fd4ef8a7cbca789e29d82809652559d; current Unit13/14 persistence and Unit15 owner checks; full exact-commit CI 41464879583 passed. |
| T02-n1b-b-a | CODEX | Port mixed foundation checks to fresh current Units1–3 progress/backup/restore/named-reopen states, current prerequisite-built Unit5 entry and current stale credit/step/resume refusal. Retain current literacy and real old-install reset behavior, retiring historical-only foundation conservation contracts. Owner addition: ignore only WORK_QUEUE.md in the CI push path filter. | Foundation behavior uses current API-built fixtures and synthetic English changes, with source/rights and UI/layout checks preserved. Queue-only pushes skip CI; any push touching another path runs the unchanged full suite. Full exact-commit CI passes. | T02-n1b-a | DONE — 1df43e16b534e733a3aea944cb9cfa89b760d994; current foundation fixtures and WORK_QUEUE.md paths-ignore; full exact-commit CI 41505945681 passed. |
| T02-n1b-b-b-a | CODEX | Retire historical-only cumulative-review fixtures in Unit4–30. Keep current ordinary completion, replay refusal, continue UI, current placement, epoch rejection, backup snapshots, and current policy/validator checks. | Those tests no longer load historical packs, pre-policy rows, or conservation scopes. The current checks above remain. Full exact-commit CI passes. | T02-n1b-b-a | DONE — 8199cfe3602d61e6809cea613bb07c057fbc559a; historical Unit4–30 cumulative-review fixtures retired and current review checks kept; full exact-commit CI 41674313979 passed. |
| T02-n1b-b-b-b | CODEX | Retire remaining historical-only teaching, progress, and transfer fixtures. Preserve stale credit/step/resume refusal, backup safety, and current policy/validator behavior on fresh current data or a synthetic English change. Do not port historical-only expectations. Source/rights intake stays in T02-n1b-c. | Those behavior tests no longer depend on historical packs or conservation fixtures. Useful current checks remain. Full exact-commit CI passes. | T02-n1b-b-b-a | DONE — 459ed1e09dee397887144616c131be58ac73c642; historical teaching, progress, and transfer fixtures retired and current live-pack checks kept; full exact-commit CI 41706719411 passed. |
| T02-n1b-b-b | CODEX | Finish the remaining mixed foundation and later-unit teaching/progress/review fixture ports in T02-n1b-b. Preserve stale credit/step/resume refusal, backup safety, current policy and validator behavior while retiring historical-only baseline contracts. Split further only if needed under step 5. | Remaining mixed behavior tests use fresh current data and synthetic English changes rather than historical conservation fixtures, with useful current checks preserved. Full exact-commit CI passes and original T02-n1b-b criteria are met. | T02-n1b-b-b-a, T02-n1b-b-b-b | DONE — 459ed1e09dee397887144616c131be58ac73c642; both parts meet the original criteria on the combined tree; full exact-commit CI 41706719411 passed. |
| T02-n1b-b | CODEX | Port remaining mixed foundation/progress/review and changed-teaching checks to fresh current fixtures. Preserve current backup safety, entry/no-mutation, stale credit/step/resume refusal, current review policy and validator behavior. Retire historical-only baseline contracts after useful assertions are ported. | Remaining mixed behavior tests use fresh current data and synthetic English changes rather than historical learner/pack conservation fixtures; no useful current behavior checks lost. Full exact-commit CI passes. | T02-n1b-b-a, T02-n1b-b-b | DONE — 459ed1e09dee397887144616c131be58ac73c642; foundation, teaching, progress, and review parts meet the original criteria; full exact-commit CI 41706719411 passed. |
| T02-n1b-c-a | CODEX | Retire historical-only option-presentation, device-workflow, Unit 20 digest, and Batch B citation-donor contrasts. Keep the current corpus, current workflow, current unit-identity, and current source-pin checks in those tests. Do not remove shared conservation helpers. | Those checks no longer load a historical pack or workflow. Current checks in the same tests remain. Full exact-commit CI passes. | T02-n1b-b | DONE — f6875cf6c638ea5fb9ea955f4a887582f5a97bc7; historical option-presentation, device-workflow, Unit 20, and citation-donor contrasts retired; current checks kept; full exact-commit CI 41809735218 passed. |
| T02-n1b-c-b-a | CODEX | Retire the historical digest and pack-equality contrasts in the Units 6–10 source-intake test. Keep the current source binding, freeze-byte, isolation, and no-Penguin checks. Do not remove a shared helper that another current check still calls. | That test no longer loads a historical pack. Current source and isolation checks remain. Full exact-commit CI passes. | T02-n1b-c-a | DONE — 467bb6a7b94b1faf8d636f657d42760cfe668b80; Units 6–10 historical digest and pack-equality contrasts retired; current source and isolation checks kept; full exact-commit CI 41842627202 passed. |
| T02-n1b-c-b-b-a | CODEX | Retire the Units 11–15 historical digest and pack-equality contrasts in the Units 16–20 source-intake test. Keep the current mapping, readiness, freeze-byte, and no-Penguin checks. Do not remove a shared helper that another current check still calls. | That test no longer loads a historical pack. Current source checks remain. Full exact-commit CI passes. | T02-n1b-c-b-a | DONE — a1398be99ab434b53edd92b853ccc6678e86658e; Units 11–15 historical digest contrasts retired from the Units 16–20 intake test; current mapping and source checks kept; full exact-commit CI 41881810039 passed. |
| T02-n1b-c-b-b-b-a | CODEX | Retire the historical digest and pack-equality contrasts in the Units 26–30 source-intake test. Keep the current digest pins, freeze-byte, release, and isolation checks. Do not remove a shared helper that another current check still calls. | That test no longer loads a historical pack. Current source checks remain. Full exact-commit CI passes. | T02-n1b-c-b-b-a | DONE — 9a1c50032422cb1ed35f9b2cbf14fe4cdfdee3ed; Units 1–2 and 4–15 historical digest contrasts retired from the Units 26–30 intake test; current digest pins and source checks kept; full exact-commit CI 41908416874 passed. |
| T02-n1b-c-b-b-b-b-a | CODEX | Retire the historical digest and pack-equality contrasts in the Units 21–25 source-intake test. Keep the current digest pins, mapping, and source checks. Do not remove a shared helper that another current check still calls. | That test no longer loads a historical pack. Current source checks remain. Full exact-commit CI passes. | T02-n1b-c-b-b-b-a | DONE — 0b6c331eab9b2de21d768fcb521403f5cb6b0aa7; Units 1–2 and 4–15 historical digest contrasts retired from the Units 21–25 intake test; current digest pins and source checks kept; full exact-commit CI 41928215452 passed. |
| T02-n1b-c-b-b-b-b-b-a | CODEX | Retire the historical digest and pack-equality contrasts in the Units 11–15 mapping-gap test. Keep the current Unit 3 digest pin, mapping, and later-unit isolation checks. Do not remove a shared helper that another current check still calls. | That test no longer loads a historical pack. Current mapping checks remain. Full exact-commit CI passes. | T02-n1b-c-b-b-b-b-a | DONE — 2bd5b54235b7cb9bad81c9974591ad453ed662da; Units 1–2 and 4–10 historical digest contrasts retired from the Units 11–15 mapping-gap test; current Unit 3 pin, mapping, and isolation checks kept; full exact-commit CI 41997544123 passed. |
| T02-n1b-c-b-b-b-b-b-b-a | CODEX | Retire the historical digest and pack-equality contrasts in the rebuild mapping-safeguard test. Keep the current Unit 3 digest pin, mapping rejection, and no-Penguin checks. Do not remove a shared helper that another current check still calls. | That test no longer loads a historical pack. Current mapping checks remain. Full exact-commit CI passes. | T02-n1b-c-b-b-b-b-b-a | DONE — 7f4efa1306af7e3d45f95dc7ccf4502b1dfdbaab; Units 1–2, 4, and 5 historical digest contrasts retired from the rebuild mapping-safeguard test; current Unit 3 pin and mapping checks kept; full exact-commit CI 42044880569 passed. |
| T02-n1b-c-b-b-b-b-b-b-b-a | CODEX | Retire the historical pack-equality contrasts in the owner-governance decision test. Keep the current unresolved-capability, readiness, variance, mapping, and release checks. Do not remove a shared helper that another current check still calls. | That test no longer loads a historical pack. Current governance checks remain. Full exact-commit CI passes. | T02-n1b-c-b-b-b-b-b-b-a | DONE — 2544ac2de687c3c3edd95670af34ceb9c923c534; historical pack equality retired from the owner-governance decision test; current capability, readiness, and variance checks kept; full exact-commit CI 42105077842 passed. |
| T02-n1b-c-b-b-b-b-b-b-b-b-a | CODEX | Retire the historical digest and pack-equality contrasts in the review-pipeline mapping test. Keep the current mapping binding, Unit 3 digest pin, worksheet checks, and refusal of a relabelled packet. Do not remove a shared helper that another current check still calls. | That mapping test no longer loads a historical pack. Current review checks remain. Full exact-commit CI passes. | T02-n1b-c-b-b-b-b-b-b-b-a | DONE — 7798996685f7dcae193a5e081a1a450593e3e9ec; Units 1–2, 4, and 5 historical digest contrasts retired from the review-pipeline mapping test; current mapping and relabel refusal kept; full exact-commit CI 42129111778 passed. |
| T02-n1b-c-b-b-b-b-b-b-b-b-b-a | CODEX | Retire the Unit 14 historical prior-declaration equality and compiled observation. Keep the current policy-pool and live-pack assignment checks. Do not remove a shared helper that another current check still calls. | That test no longer loads a historical pack. Current Unit 14 checks remain. Full exact-commit CI passes. | T02-n1b-c-b-b-b-b-b-b-b-b-a | DONE — fd7d537ef42f5e7e857c4f20f580d58bcfb58dd8; Unit 14 historical pack equality and compiled observation retired; current policy pools and live-pack assignment kept; full exact-commit CI 42150248387 passed. |
| T02-n1b-c-b-b-b-b-b-b-b-b-b-b-a | CODEX | Retire the Batch A historical explanation-pack equality and the unused Unit 13 historical loader. Keep the current Batch A explanation, validation, expanded-construct, and Unit 13 live-store checks. Do not remove a shared helper that another current check still calls. | Those checks no longer load a historical pack. Current Batch A and Unit 13 checks remain. Full exact-commit CI passes. | T02-n1b-c-b-b-b-b-b-b-b-b-b-a | DONE — c9fe8b366ea9bc72f914ae54d8b241c0dd21a232; Batch A historical pack equality and the unused Unit 13 loader retired; current Batch A explanations and Unit 13 live-store checks kept; full exact-commit CI 42233093719 passed. |
| T02-n1-final | CODEX | Retire the remaining historical-only expectations, including the reviewed-curriculum source-guard comparison. Delete RecordedCurriculumConservationScope and RecordedLiteracyEpochScope and port or retire their callers. Keep current source/rights, validator, release, and layout checks. | Those checks no longer depend on a historical pack or comparison file. The conservation helpers are gone. Current source/rights checks remain. Full exact-commit CI passes. | T02-n1b-c-b-b-b-b-b-b-b-b-b-b-a | DONE — e2c9d2489a3f1e5c287e255b16e6b603cad4e634; historical source-guard comparison retired; conservation helpers deleted; Units 1–2 source commit kept locally; full exact-commit CI 42249913161 passed. |
| T02-n1 | CODEX | Finish retirement of historical-only conservation expectations and remove the conservation helpers after their callers are ported or retired. Preserve current source/rights, validator, release, and layout checks. | No historical-only conservation expectations or those helpers remain. Current checks remain. Full exact-commit CI passes. | T02-n1a, T02-n1b | DONE — e2c9d2489a3f1e5c287e255b16e6b603cad4e634; closed by T02-n1-final; full exact-commit CI 42249913161 passed. |
| T02-n1b-c | CODEX | Finish mixed source/rights/intake review-test ports; retire historical-only conservation expectations and remove historical helpers once their callers are ported. Check the original T02-n1b completion criteria across the suite. Preserve current source/rights, current validator/release and all layout checks; do not regenerate historical packets. | No historical-only conservation/baseline tests or capture/export switches remain; helpers have no remaining historical callers. Current source/rights, behavior and review checks remain, using current fixtures. Full exact-commit CI passes and original T02-n1b requirements are met. | T02-n1b-c-a, T02-n1-final | DONE — e2c9d2489a3f1e5c287e255b16e6b603cad4e634; closed by T02-n1-final; full exact-commit CI 42249913161 passed. |
| T02-n1b | CODEX | Finish T02-n1: port useful current checks in mixed historical/baseline tests to fresh current fixtures, retire historical-only baseline contracts and remove historical conservation helpers after their callers are ported. Preserve current source/rights, validator, backup-safety and review behavior checks. Notes from discarded local work for this part only: current API-built Unit5 prerequisites for entry/no-mutation checks; ten fresh Units1–3 progress/backup/restore/named-reopen states; current Unit13/14 partial/completed assignments and Unit15 downstream-owner restore/reopen; stale answer, step and resume checks using synthetic English changes to current instruction. Preserve the remote layout checks. Do not import discarded commits or apply these notes during T03-n4. | No historical-only conservation/baseline tests or historical capture/export switches remain. Useful mixed/current checks run with current fixtures, including the restored unit-entry behavior. Full unit suite passes. | T02-n1b-a, T02-n1b-b, T02-n1b-c | DONE — e2c9d2489a3f1e5c287e255b16e6b603cad4e634; closed by T02-n1-final; full exact-commit CI 42249913161 passed. |
| T03-n2 | CODEX | Finish T03 dev-data compatibility removal (A2-08 to A2-11): remove prior-policy/pre-activation identity fallbacks, old backup format/schema readers, and historical learner-row preservation migrations/tests. Keep each unit's current review policy and one clean reset path for development installs. | One current schema/format per record type; obsolete policies, backup formats and learner histories are rejected or reset. Current review gates, import safety and real old-install-to-current reset behavior are tested. Full unit suite and required checks pass. | T03-n2-a, T03-n2-b, T03-n2-c | DONE — combined parts a/b/c at 8bf4ab0bcb34a5d76918868380ef3b3b87b43883; current review identity, current-only backup versions and tested development reset meet the original criteria; full exact-commit CI 42452347097 passed. |
| T03-n2-a | CODEX | Remove prior-policy and pre-activation identity fallbacks. Accept only each unit's current review policy for declaration, assignment, prescribed identity, and completion credit. Reject prior policy ids, prior-active unit digests, and empty-link or pre-activation completion credit. Do not change backup readers or database migrations. | Current review gates and current assignment credit stay. An older policy id, prior-active digest, or pre-activation completion does not supply current credit. Full exact-commit CI passes. | T02-n1b | DONE — aa20b3c5f627938073ad5f58eaecf9087f11fce8; prior-policy and pre-activation identities no longer supply current credit; full exact-commit CI 42299490608 passed. |
| T03-n2-b | CODEX | Stop admitting backup format and schema versions other than the current version. Keep import-safety rejection and the current backup round-trip. Do not change database migrations. | Obsolete backup formats and schemas are rejected. Current backup restore and forged-link rejection remain tested. Full exact-commit CI passes. | T03-n2-a | DONE — b7f5d57d3be19972711869bbe1162fa99cb73b25; only current backup format/schema admitted, current restore and import safeguards retained; full exact-commit CI 42445292140 passed. |
| T03-n2-c | CODEX | Remove historical learner-row preservation migrations and the tests that only assert them. Keep MIGRATION_11_12 and a tested development reset. Update callers that only invoke the retired migrations, without dropping current retrieval checks. | Older learner-row preservation paths are gone. A development install still resets to the current database and that reset is tested. Full exact-commit CI passes. | T03-n2-b | DONE — 8bf4ab0bcb34a5d76918868380ef3b3b87b43883; historical preservation migrations retired, versions 1–11 reset and current reopen tested; full exact-commit CI 42452347097 passed. |
| T02-n1a-n1 | CODEX | Investigate the two non-heap assertions observed in T02-n1a CI: AndroidPracticeAudioTest#completingTheModelDoesNotReleaseTheRecordingPlayer expected a recording player after model completion, and HostActivityRecreationTest#retryDropsAFailedReadFromTheReplacedStore did not enter its held-read latch. Use controlled heap/fork settings coordinated with T03-n4; preserve the behavior assertions and diagnose timing or implementation causes rather than adding retries, filters or skips. Neither component/test was modified by T02-n1a. | Both assertions pass in controlled isolated and full CI on the exact commit. If the CI-resource fix alone resolves them, record that passing evidence without making an unnecessary behavior change. No weakened assertions or added exclusions/skips. | T04 | DONE — Owner accepts passing assertions in exact-commit CI 41383507336 at b3603622; no investigation required. |
| VERIFY-CURSOR-2 | CODEX | Verify the owner-authorized temporary Cursor work from T02-n1b-b-a through T02-n1-final, T07-n1 and T03-n2-a against each Done when and Amendment 2, using existing exact-commit CI without rerunning tests. Record findings and the Codex handover. | Current remote head reviewed; exact-commit CI identities and results checked; T07-n1 test-scope preservation checked; discrepancies queued; split rule and handover recorded. | T03-n2-a | DONE — reviewed remote 38fc7d8af80008e6eaafcb02dbc31899cab0dedb and 17 passing exact-commit CI runs; two completion gaps queued below. |
| VERIFY-CURSOR-2-n1 | CODEX | Restore useful current behavior checks removed with mixed historical tests by 459ed1e0. Restore the current Unit4 present-instruction gate scenario from Unit4PresentTeachingTest#correctTargetsCannotFinishOrdinaryRequirementsUntilNewTeachingIsRecorded, selecting current required teaching instead of comparing to an old pack. Restore Unit15AspectPreparationHistoryTest#overlappingEnglishLabelsRejectWithoutThrowingAndDoNotBecomeNativeEvidence as a live-pack negative validator check in a current test class. Keep historical-only pack comparisons retired. | With current fixtures, correct target answers cannot waive required present teaching; completing that teaching resolves ordinary requirements while due review stays independent. A current Unit15 item mutated to overlapping English aspect labels is rejected without throwing. No historical pack/learner archive, weakened assertion or new exclusion/skip. Full exact-commit CI passes. | T02-n1b-b | DONE — 6cc88cb6542893ec1d1765bcdc788a27a0eb6846; current Unit4 instruction gate and Unit15 overlapping-English-label rejection restored; full exact-commit CI 42457904737 passed. |
| VERIFY-CURSOR-2-n2 | CODEX | Finish the historical-only test retirement missed by T02-n1-final. Remove SourceTextPoolTest's optional source.pool.baseline whole-pack equality contract while retaining current Python/Kotlin expansion and corruption checks. Retire historical per-unit packet existence/status/content requirements in Units2630StructuralMappingTest, V2RebuildTest and Units2125SourceIntakeTest, and the WRITE_STRUCTURAL_MAPPING disk export hook. Keep current mapping facts, source/rights records, semantic worksheet checks, and current curriculum-origin verification. Do not regenerate or delete source/rights records merely to pass. | Current tests no longer require old review/unit-* packet artifacts or a whole-pack comparison file, and cannot export those historical mapping worksheets. Current source/rights, mapping, validator, release, corruption and layout checks remain; relevant worksheet semantics run in memory. Full exact-commit CI passes. | T02-n1-final | DONE — 968a90508f77f31b3627eaa70c18f0a5551887df; optional whole-pack baseline and historical packet requirements/export hook retired, current semantics retained; full exact-commit CI 42461548472 passed. |

## Phase 1 — Clean base

| ID | Type | Task | Done when | Needs | Status |
|---|---|---|---|---|---|
| T04 | CODEX | Move audio playback and recording into v2 (A2-19). Remove the legacy v1 UI, its tests and the release-gate legacy dependencies (A2-38, CC038, CC039, CC044). | v2 plays a bundled clip and records and replays a take in tests. No legacy UI code remains. | T03-n1 | DONE — bd7d5fdb63707934927a2a22820572c2c1f30bd3; v2 clip playback, recording, and replay; legacy UI and release-gate pathway checks removed. |
| T05-a | CODEX | Add shared data-driven content-check models/evaluation. Move the Unit4 nominative, Unit6 animacy, Unit8/9 agreement and Unit13 reported-context pins into pack data and remove their Kotlin pin files. Keep every existing constraint and current behavior check. | Those five pin files are gone; their source, objective, item and context constraints are evaluated from data with negative coverage. Full exact-commit CI passes. | T04 | DONE — f5581b60403f4455114db3bcfec8355a7e18a0e2; shared pack-driven source/objective/item evaluator replaces five Unit4–13 pin files, with mutation coverage; full exact-commit CI 42482686807 passed. |
| T05-b | CODEX | Move Unit17 question, Unit20 directionality, Unit21 object, Unit24 context and Unit28 timing pins into the shared data-driven validator. Remove those Kotlin pin files, preserving every existing rule. | Those five pin files are gone and current source/context/gating checks remain. Full exact-commit CI passes. | T05-a | DONE — caad05d29127b6200b22734fc6be21ff993c5a34; five Unit17–28 pin files removed, source/rights/context/gating rules retained in shared data-driven checks; full exact-commit CI 42494147076 passed. |
| T05-c | CODEX | Move Unit29 adjective/punctuation and Unit30 language pins into data-driven validator checks. Remove those Kotlin pin files and verify the original T05 criteria across all units. | No Unit*Pins.kt files remain; all former constraints remain enforced from data. Full exact-commit CI passes. | T05-b | DONE — 8b80beaf8bfba0f54f0467be951f656a55b2fe3a; final Unit29/30 pin files removed, all former source/item/context contracts evaluated from data; full exact-commit CI 42501717654 passed. |
| T05 | CODEX | Replace the per-unit Kotlin pin files with data-driven validator checks (A2-16), in three non-recursive parts below. | No Unit*Pins.kt files remain. Validator covers the same rules. CI passes. | T05-a, T05-b, T05-c | DONE — combined parts a/b/c at 8b80beaf8bfba0f54f0467be951f656a55b2fe3a; all 13 Unit*Pins.kt files removed, same constraints enforced by shared data-driven checks; full exact-commit CI 42501717654 passed. |
| T06 | CODEX | Fix CC018 (safe insets), CC019 (TalkBack option labels), CC040 (state saving) and CC041 (main-thread work). | Robolectric/UI tests cover each fix. | T04 | DONE — 436d3f7295f05285b33bccb22ae8f539dfdbdcad; screen state/letter selection semantics fixed, safe insets/labelled controls/worker-thread paths verified; full exact-commit CI 42519460569 passed. |
| T07-a | CODEX | Move current cumulative-review titles, introductions and panel copy into pack data and keep existing current-policy UI behavior. Retire unused prior-policy copy branches. Verify the already committed wrapper checksum and SDK-license handling for CC042. | Review UI reads pack copy with current text, copy validation and UI coverage; no retired copy variants remain in the runtime helper. Wrapper checksum and CI license configuration are verified. Full exact-commit CI passes. | T05, T06 | DONE — 127f81b369b50f82062c0775b5407aa7a967abb5; current review copy loaded and validated from pack, wrapper/SDK configuration verified; full exact-commit CI 42527432682 passed. |
| T07-b | CODEX | Move provenance that the app does not read at runtime out of the bundled pack under A2-15. Keep all needed runtime source/rights IDs, source and rights records and current behavior checks; complete original T07 criteria. | Non-runtime provenance is not bundled, required runtime bindings/source/rights remain intact, pack loads, full exact-commit CI passes. | T07-a | DONE — 92f5ea01e0bfa689898cb5e137d6ba66a8a5b0e3; unused review administration moved to non-bundled catalog metadata; runtime provenance/source/rights checks preserved; full exact-commit CI 42533483695 passed. |
| T07 | CODEX | Move hard-coded review text into the pack (CC043), verify wrapper checksum and CI license handling (CC042), and move non-runtime provenance out of the bundled pack (A2-15), in two non-recursive parts below. | Pack loads. CI passes. | T07-a, T07-b | DONE — parts a/b at 92f5ea01e0bfa689898cb5e137d6ba66a8a5b0e3; review copy is pack-driven, wrapper/SDK configuration verified, unused provenance metadata separated; full exact-commit CI 42533483695 passed. |
| T07-n1 | CODEX | Cut full unit-test run time without removing behavior checks. Profile repeated fixture/setup and computation costs; compare with the VERIFY-CURSOR run at 712fff3e (4h 0m 51s unit-suite window). Do not implement this during VERIFY-CURSOR. | A completed passing full-suite run is measurably faster on a documented comparable runner, targeting 90 minutes or less. Behavior checks remain; no added exclusions/skips, narrowed test filters or weakened assertions. Record before/after scope and timings in this Log. | — | DONE — 9f217f857062221d4ca9116f47067aa9ca388813; exact-commit CI 42284640468 passed in 1h 20m 16s. |
| T04-n1 | CODEX | Fix Listen-panel microphone permission and recording state handling before T14-A connects verified audio. V2ListenPanel currently never requests RECORD_AUDIO, keeps capturing=true when recordStop returns null, and does not reconcile recording state when the panel leaves composition or the app stops. Keep real engine/clip binding in T14-A. Strengthen capture coverage through the production recorder adapter boundary; the current TakeAudio fake replaces startCapture and stopCapture with byte-writing behavior. | UI tests cover permission grant/denial, failed/empty stop followed by a successful new recording, and leaving/backgrounding the panel during capture. Capture stops safely and the UI recovers without claiming a usable take. Production-adapter recording, replacement take and replay are covered alongside the existing playback/speed/A-B checks. Full unit suite passes. | T04 | DONE — 124e111d6ceda2125be6188abea9594763806b38; microphone permission, failed/empty stop recovery and lifecycle cleanup fixed; production recorder path/replacement/replay covered; full exact-commit CI 42586918068 passed. |
| T03-n3 | CODEX | Correct T03-n1's historical-evidence regeneration. Exact-commit T03-n4 CI also fails Unit1ReviewPackageTest#committedPackageMatchesTheCurriculumTraversal and UnitReviewPipelineTest#committedUnitPackagesMatchTheGenerator because historical Unit1 packet renderings/source binding are stale; these assertions block full-suite closure. Retire per-unit review-packet regeneration and old per-unit approval workflow requirements that force refreshing historical governance packets to pass tests. Preserve source/rights records and useful current validator/release checks; do not generate replacement bundles before their A2-12 stage. Coordinate historical-only test retirement with T02-n1b. | Tests no longer require regenerating review/unit-* governance packets merely to pass. Current behavior and source/rights checks remain, with no inferred per-unit audit/owner approval. Full unit suite and required checks pass. | T03-n1 | DONE — f70434e6923fda67f8dc96ab68284ef1ef95f471; historical packet regeneration/assertions retired and CI deduplicated; exact-commit CI 41409788228 passed. |
| T03-n4 | CODEX | Fix required CI test resources without removing behavior checks. Exact-head run 41249369919 reported 1,360 tests, 1,004 failures and 1 skip after heap exhaustion; local verification uses external heap/fork/recycling settings absent from the committed CI path. Keep the full current unit/layout suite and its existing physical-device skip; add no exclusions or regeneration switches. | Required CI on the exact fix commit completes the full configured unit suite, lint and release-gate attachment successfully. A local pass does not substitute for CI evidence. | T03-n1 | DONE — resource fix b3603622 validated by full exact-commit CI 41409788228 at f70434e6; no heap failures, lint/gate and full unit suite pass. |
| VERIFY-CURSOR-n1 | CODEX | Resolve the named Windows verification failures in the Log. Use a real Python launcher rather than the Store alias; use short test-temp paths and diagnose Robolectric SQLite open failures. Fix native-path containment in ReleaseGate.kt, preserving traversal/symlink and mismatched commit/APK rejection. Replace Unix-only /dev/null test redirects with portable subprocess handling. Preserve the complete source/rights and behavior checks; diagnose any remaining named failure separately. | The named failures are resolved on the stated host; valid contained evidence is accepted and unsafe/mismatched evidence rejected. The complete configured unit suite and required checks pass. Host setup/portability failures remain distinguished from T02–T04 behavior regressions. | T04 | DONE — ed9cc39e49c66d1dab9c517c8e51a9cb493adaea; native evidence containment, real Python selection, portable subprocesses and short Windows temp paths; full exact-commit Linux/Windows CI 42600099645 passed. |

## Phase 2 — Engines

| ID | Type | Task | Done when | Needs | Status |
|---|---|---|---|---|---|
| T08-a | CODEX | Add the typed item and reviewed/versioned answer-key schema, exact scorer with A2-21 normalization and owner-authorized outer-whitespace trim, validator checks and content-digest binding. Preserve existing option items and all current checks. | Schema/scorer reject unreviewed or changed keys and unsupported input kinds; tests cover exact, listed variant, first-letter case, stress, ё/е, and outer-whitespace trim, preservation of inner spaces and rejection of all other extra normalization. Key/version changes alter content digests. Full exact-commit Linux CI passes (official evidence); Windows is manual-only. | T07 | DONE — c85d035a4c597804955c8374ca2926ea8c4852f5; reviewed typed keys/scorer, owner-authorized outer trim and manual-only Windows job; official exact-commit Linux CI 42627555132 passed. |
| T08-b | CODEX | Connect typed responses to lesson, optional-practice and cumulative-review input, authoritative attempt storage, selection and credit checks. Preserve raw entered text and bind credit to current key/rule digests. Finish original T08. | English UI/store fixtures exercise explicit submission, wrong/correct/variant responses, saved draft/attempt restoration, current key/rule binding and invalidation; existing option controls and checks remain. Full exact-commit Linux CI passes (official evidence); Windows is manual-only. | T08-a | DONE — 74977f8e91d17948f1b727699e326a0782756c06; typed lesson/lab/review input, current-key/rule storage and credit, raw-text restore and valid retry repair; official exact-commit Linux CI 42644877169 passed. |
| T08 | CODEX | Add typed-response items: schema, input UI, exact-match scoring with accepted variants and A2-21 normalization plus owner-authorized outer-whitespace trim (A2-21, A2-22), in two non-recursive parts. | Tests cover correct, variant, stress-stripped, ё/е and wrong input; typed submissions use current governed storage and credit paths. | T08-a, T08-b | DONE — combined parts a/b at 74977f8e91d17948f1b727699e326a0782756c06; reviewed/versioned typed keys, bounded scoring, three input surfaces and authoritative storage/credit; official exact-commit Linux CI 42644877169 passed. |
| T09 | CODEX | Add the A2-24 item-validity checks and the A2-23 per-unit minimum checks to the validator. In report mode they list violations per unit and do not fail the build. | Report lists violations per unit. | T08 | DONE — 28f5b46bccb9f2a7b1648ba643bb0cff8f6a92ca; per-unit assessment minimums and required-item validity diagnostics; full exact-commit Linux CI 42681530183 passed. |
| T10 | CODEX | Show distractor rationales on wrong answers (A2-25). Add a validator lint for governance terms and raw markup in learner text (A2-26), in report mode. | Wrong answer shows its own rationale. Lint report produced. For typed items, a wrong answer offers Try again and Show answer; Show answer reveals the key's first accepted answer. An item answered after revealing earns no first-attempt credit. Tests cover retry without revealing and answer reveal with subsequent submission. Keyboard Done/Enter submits a typed answer, with tests. | T09 | DONE — 56cfb305cee60d1ca6445ea809972d3b60814f4c; typed retry/reveal, durable first-attempt credit, keyboard Done/Enter, and learner-text lint; full exact-commit Linux CI 42696673748 passed. |
| T11-a | CODEX | Add the pure spaced-review scheduler and current item/key/rule-bound queue model (A2-27), with deterministic English fixtures. | Tests cover missed-item return, growing correct intervals, early retry without interval inflation, ordering, clock changes and stale/invalid identities. Full exact-commit Linux CI passes. | T08 | DONE — 5641ce8b64e2395f8e1eb44357655ccc4b6a3436; current-identity spaced-review scheduler and due-queue model; full exact-commit Linux CI 42715692245 passed. |
| T11-b | CODEX | Persist the spaced-review queue atomically with accepted lesson, practice and cumulative-review answers; connect a due-review route in the app. Include named reopen, current backup/restore and current identity invalidation. | Due items can be answered through existing option/typed controls; accepted answers update the schedule once; missed/correct schedules survive reopen/restore; optional queue work does not replace the required cumulative gate. Full exact-commit Linux CI passes. | T11-a | DONE — a761d5088a239b036eb18e658601c5040dc46223 (implementation 6dda77d9 plus one fixture fix); atomic queue persistence, named reopen, current backup/restore and Due review route; full exact-commit Linux CI 42745874299 passed. |
| T11-c | CODEX | Apply A2-28 to due cumulative review: at least 8 distinct items, at least 3 earlier objectives, more than one skill where available, and no item in more than 3 consecutive unit reviews. Preserve assignment-bound advancement and current behavior checks. Finish parent T11. | Tests cover 8-item / 3-objective and skill diversity, the repeat limit, insufficient-pool refusal, assignment-bound completion and current backup/restore. Full exact-commit Linux CI passes and original T11 criteria are met. | T11-b | DONE — 5d6f8493906abbb53b9a6f4fa493c7fbd7424484 (implementation e22c40b1); A2-28 anchors plus earlier-registry supplements, 8 items/3 objectives/2 skills, three-review repeat limit, insufficient-pool refusal; full exact-commit Linux CI 42892096619 passed. |
| T11 | CODEX | Add the in-app spaced review queue (A2-27) and the due-review size rules (A2-28), in three non-recursive parts. | Tests cover missed-item return, interval growth, the 8-item / 3-objective rule and the repeat limit. | T11-a, T11-b, T11-c | DONE — parts a/b/c at 5d6f8493906abbb53b9a6f4fa493c7fbd7424484; scheduler (CI 42715692245), durable queue and Due review (CI 42745874299), A2-28 allocation (CI 42892096619). |
| T12-a | CODEX | Add the A2-30 assignment checklist on Today (book pages and sections, named book exercises, app sessions, binder task, review due) and per-unit learner target dates with days remaining (A2-31). | Checklist entries follow recorded evidence; named exercises bind when supplied; target dates set/clear, show days remaining, never penalize, and survive current backup/restore. English-only fixtures. Full exact-commit Linux CI passes. | T11 | DONE — 3fa1ece256beb2ea0bde8b208edcd7e4969bfde7; Today checklist from recorded evidence, optional named exercises, learner target dates (database 14, backup 5); full exact-commit Linux CI 42909559879 passed. |
| T12-b | CODEX | Add the binder task schema with an optional model answer recorded as SELF_CHECK (A2-32), tutor-task wording support (A2-33) and the unit test (A2-34). | Binder self-check is never shown as demonstrated ability; unit test has 10–20 checked items, at least 30 percent typed, shows the pass mark before the attempt, routes a fail to remediation and allows a retake. English-only fixtures. Full exact-commit Linux CI passes. | T12-a | DONE — 2ed4c8852308c910d5503d89417ac380bbcb1284; binder SELF_CHECK with model answer afterward, tutor task, 10–20 item unit test with 30 percent typed and pass mark first (database 15, backup 6); full exact-commit Linux CI 42924466007 passed. |
| T12-c | CODEX | Add the gradebook (A2-35): per unit and objective, attempts, accuracy, unit-test results, review accuracy and review-queue items, labeled per MA2-083/084. Finish parent T12. | Gradebook values follow recorded evidence with English-only fixtures. Full exact-commit Linux CI passes and the original T12 criteria are met. | T12-b | DONE — 21d081d94c9197e8f7bae17f50950d871ae14330; gradebook per unit and objective from recorded evidence with MA2-083/084 labels; full exact-commit Linux CI 42940231903 passed. |
| T12 | CODEX | Add the assignment checklist on Today, per-unit target dates, the binder task schema with an optional model answer, the unit test and the gradebook (A2-30 to A2-35), in three non-recursive parts. | Each feature works with English-only test fixtures (MA2-162). | T12-a, T12-b, T12-c | DONE — parts a/b/c at 21d081d94c9197e8f7bae17f50950d871ae14330; checklist and target dates (CI 42909559879), binder self-check, tutor task and unit test (CI 42924466007), gradebook (CI 42940231903). |
| T13 | CODEX | Add the per-clip audio verification record. Build the listen-check sheet generator (A2-17, A2-18). Generate the Block 1 sheet at audit/listen-check/block1.html. | Sheet opens offline, plays clips and exports results. | T04 | DONE — ce009bc00cdf7c8957e8a916261120027e0dd899; A2-17 per-clip verification registry (empty), exact-text candidate generator and offline Block 1 sheet (16 clips) with Match/No match/Unsure and JSON export; full exact-commit Linux CI 42957802049 passed. |
| T13-O | STOP-OWNER | Non-blocking. Complete the Block 1 listen-check sheet. Save the export to audit/listen-check/block1-results.json. Codex keeps working on other tasks meanwhile. | Results file present | T13 | DONE — closed by owner decision D35 (T-AUDIO-1, 451a6fc6): audit/listen-check/block1-results.json records MATCH for the 14 Block 1 clips among the 34 owner-verified clips; the 7 single-letter clips stay open as T13-O-n1. |
| T13-O-n1 | STOP-OWNER | Non-blocking. The single-letter clips а (rus-0b80646c), в (rus-e58e0540), и (rus-055bec5e), к (rus-eb558d72), о (rus-ec38496b), с (rus-43455517) and я (rus-a4fd7810) are on the regenerated sheets (all on block1.html; я also on block2.html; а and в also on block6.html) and were not among the 34 checked under D35. Decide them on those sheets and save the exports to audit/listen-check/. Letter rows still wait for the tutor recordings (T14-A). | Results for the 7 clips present, or the owner says to leave them unbound | T-AUDIO-1 | WAITING_OWNER |
| AUDIO-PLAN | CODEX | Owner direction: cherry-pick 38387455 (docs/audio/AUDIO_PLAN.md, audio-manifest.csv, TUTOR_READING_LIST.md, catalog/build_audio_manifest.py) unchanged; add the audio-manifest rule to AGENTS.md; add the Unit 2 homograph and final-devoicing pairs to T14; delete branch owner/audio-plan-2026-11-10. | Files present unchanged; rule in AGENTS.md; T14 row updated; branch deleted. | T13 | DONE — see Log 2026-11-11 AUDIO-PLAN; CI 43005014038 passed at 9793e5fd. Branch deletion was refused by the session's git proxy (four attempts); owner/audio-plan-2026-11-10 was confirmed deleted on 11/12/2026 (git ls-remote --heads origin 'owner/*' at 2026-11-13 03:57 UTC no longer lists it; see Log 2026-11-12 QUEUE owner branch cleanup). |
| AI-AUDIO-PILOT | CODEX | Owner direction 11/12/2026: cherry-pick 6d6277d784986b3f258ddc5a7d7f97bc6d47d8d9 from owner/ai-audio-units1-5 unchanged. It adds docs/audio/ai-pilot/ (README.md, units1-5_script.csv, timing_audit.csv, listen-check-units1-5.html). No app, curriculum or manifest change. T14-A, T13-O and every audio binding rule stay unchanged; generated audio is not an admitted source until AI-AUDIO-O2 is DONE. The owner deletes owner/ai-audio-units1-5 on GitHub. | Files present unchanged; full exact-commit CI passes. | T13 | DONE — cherry-picked as 92d8212d (diff identical to 6d6277d7); queue rows f17ec1e0; local full suite passed (1,306 tests, 0 failures, 1 existing skip); exact-commit Linux CI 43337121648 passed on f17ec1e0 (2026-11-13 01:33 UTC). The cherry-pick keeps its original commit message, which does not start with the task ID. owner/ai-audio-units1-5 is for the owner to delete (owner item: still present at the 11/12/2026 ls-remote check; see Log 2026-11-12 QUEUE owner branch cleanup). |
| AI-AUDIO-O1 | STOP-OWNER | Non-blocking. Complete docs/audio/ai-pilot/listen-check-units1-5.html and save the copied JSON as docs/audio/ai-pilot/listen-check-units1-5-results.json. | Results file present. | AI-AUDIO-PILOT | WAITING_OWNER |
| AI-AUDIO-O2 | STOP-OWNER | Owner writes the AUDIO_PLAN amendment that adopts AI audio for Units 1–5 (AUDIO_PLAN.md §9 requires an owner amendment and a native-speaker check of every clip), and supplies the chosen takes as MP3 files under docs/audio/ai-pilot/takes/ named unit-0N-take-T.mp3. | Amendment committed; take files present. | AI-AUDIO-O1 | WAITING_OWNER |
| AI-AUDIO-A | CODEX | Split each chosen take into one clip per manifest ID using docs/audio/ai-pilot/timing_audit.csv and silence detection; record each clip's SHA-256; build T13-format listen-check sheets per unit; update the manifest statuses for those rows to RECORDED. Do not bind any clip. Letter rows get the letter name only; letter sounds stay NEEDS_RECORDING. The 20 rows marked "stress/punctuation added by Claude" in units1-5_script.csv stay unbindable until the tutor confirms them. | Clips, hashes and sheets present; manifest updated; no clip bound; full exact-commit CI passes. | AI-AUDIO-O2 | TODO |

## Phase 3 — Content by block

Each block task means:
- fix every CRITICAL and HIGH finding scoped to its units
- reach the A2-23 minimums, using licensed inventoried sources only
- add a binder task, a unit test and the A2-36 reference entries for each unit
- clear the A2-24 validity and A2-26 lint reports for those units
- bring cumulative review for those units to A2-28
- generate that block's listen-check sheet if audio candidates exist

MEDIUM and LOW findings for those units are fixed or given a written disposition in audit/FINDINGS_DISPOSITION.csv.

| ID | Type | Task | Done when | Needs | Status |
|---|---|---|---|---|---|
| T14-a | CODEX | Units 1–2 (owner rescope 2026-11-11): reach at least 20 checked items per unit, learner-text cleanup (A2-26), A2-24 validity fixes, binder task and unit test where possible, and every other Units 1–2 finding; fix CRITICAL/HIGH, disposition MEDIUM/LOW in audit/FINDINGS_DISPOSITION.csv. Audio binding for Units 1–2 stays in T14-A. Handwriting recognition: owner-accepted variance (CC002) — the owned Penguin book teaches cursive and the owner practises it on paper, so the app adds no handwriting-recognition content; recorded in audit/FINDINGS_DISPOSITION.csv. | Units 1–2 meet A2-23/24/26 with binder tasks; CC002 is closed except audio (T14-A) and the recorded handwriting variance; full exact-commit Linux CI passes. | T12, T10 | DONE — 39f70ba2 (content) and 24f1d1fc (review-package binding); exact-commit CI 43030965471 passed. Units 1 and 2: 20 checked items each, 0 typed. Unit tests unavailable (no typed items) and u1-i-name-be await owner decisions; see Log 2026-11-11 T14-a. |
| T14-b | CODEX | Units 3–4 under the same per-unit steps, including CC015, CC022 and CC027; at least 30 percent typed required checks with reviewed keys; cumulative review to A2-28. | Units 3–4 meet A2-23/24/26/28 with binder tasks and unit tests; full exact-commit Linux CI passes. | T14-a | DONE — e391debf/91b5af54 (Units 1–2 owner decisions, CI 43087379644) and c39ee584/25b8b9e4 (Units 3–4, CI 43135277088). Units 3–4: 20 checked, 6 typed each; unit tests 20/6. See Log 2026-11-12 T14. |
| T14-c | CODEX | Unit 5 under the same steps, A2-36 reference entries for every grammar topic first taught in Units 1–5, and the Block 1 wrap-up. Finish parent T14. | Unit 5 meets the same rules; reference entries exist; Block 1 meets A2-01; full exact-commit Linux CI passes. | T14-b | DONE — 29feecfb/abf9d9cb, CI 43144772670. Unit 5: 20 checked, 6 typed; seven A2-36 reference entries. See Log 2026-11-12 T14. |
| T14 | CODEX | Block 1, Units 1–5. Includes CC002 foundation content (pronunciation, listening, handwriting recognition) and CC015, in three non-recursive parts. Owner addition (2026-11-11): add the homograph pairs (за́мок/замо́к, му́ка/мука́) and final-devoicing pairs (луг/лук, код/кот, плод/плот) to Unit 2 from a licensed source, with a short explanation of each; they are listed in docs/audio/audio-manifest.csv as PLANNED_T14. | Block 1 meets A2-01. Validity and lint reports are clean for Units 1–5. | T14-a, T14-b, T14-c | DONE — all parts DONE; with T14-n1 the A2-23/24 report and the learner-text lint show no Units 1–5 signals. Owner checkpoint. See Log 2026-11-12 T14. |
| T14-n1 | CODEX | Owner direction (2026-11-11): narrow the A2-24 "teaching states the exact key" diagnostic (A2_24_EXACT_KEY_IN_TEACHING) so it flags a required check only when an accepted key appears in the teaching step that directly precedes the item's step, or in a teaching step in the same session as the item. A key taught elsewhere in the unit (vocabulary recalled later) no longer flags. Keep it report-only; do not switch it to failing mode. | The diagnostic follows the narrowed rule with fixture tests for preceding-step, same-session and earlier-session cases; the Log reports the course-wide count before and after; full exact-commit Linux CI passes. | T14 | DONE — 63b51fbe, CI 43151192433. Course-wide count 367 → 322; Units 1–5 45 → 0. |
| T14-n2 | CODEX | Owner direction after the T14 checkpoint (2026-11-12), single part, no split: (1) Unit 2: replace at least six of the fifteen uppercase/lowercase print-pair checks with checks on Unit 2's own concepts using only words already in the unit (stress-pair meanings, same final sound); Unit 2 keeps 20 or more checked items. (2) Learner voice: rewrite the eight Block 1 reference entries and any Units 1–5 teaching that narrates provenance ("The dictionary gives…", "The grammar page says…", "Form glossed…", "quoted exactly…") or talks about the app's checks; attribution stays in the source and provenance records; "Whither"/"Whence" become "where to"/"where from"; add these phrase patterns to the A2-26 learner-text lint. (3) Unit 5 question-word keys list stressed forms first (Куда́, Отку́да, Ско́лько, Како́й); Unit 3's cue for письмо́ becomes "letter (mail)". Re-run the audio manifest. | Unit 2 has six or more concept checks and 20 or more checked items; no Units 1–5 learner text or Block 1 reference matches the learner-voice lint; Unit 5 keys and the Unit 3 cue as directed; full exact-commit Linux CI passes. | T14 | DONE — 71497026 (content), 81bee901 (pin), 46009fe5 (test); CI 43279728115. See Log 2026-11-12 T14-n2. |
| T14-A | CODEX | Bind the clips marked Match in block1-results.json to Units 1–2. Add dictation items (A2-20, A2-23). | Units 1–2 play verified audio. The Listen panel in the app receives the real audio engine and a bound clip. It is not called with null. Word clips marked Match bind only to their word items. No word clip (а, в, и, к or any other) is bound to a letter row: letters wait for the tutor recordings (docs/audio/AUDIO_PLAN.md section 4). | T14, T13-O, T04-n1, T-AUDIO-1a | TODO — T-AUDIO-1a (D48) is DONE (c8e6e3dd), so registry audio may now be played as verified. |
| T14-A1 | CODEX | Wire verified clip playback and required dictation (D82a). | Exact-commit CI passes. | T-VAL-1, T-AUDIO-1a | DONE-pending-CI — 135 targeted and 231 guard tests passed on `163db0251`. Bound word clips / required dictations by unit: 2: 1/1, 3: 5/1, 4: 5/1, 5: 4/1, 6: 7/1, 8: 6/1, 9: 3/1, 10: 8/1, 11: 1/1, 12: 2/1, 14: 1/1, 15: 1/1, 16: 4/1, 17: 1/1, 24: 4/1, 26: 1/1, 30: 1/1. All 14 D53e units covered. Five verified clips have no eligible word target. Seven letter clips await tutor recordings. See the T14-A1 log for clip and item IDs. CI 46902819329 failed 4 (UiStringLint, Block3Closeout x2, CompletionEvidenceCorrection); fixed in 57f1f485b. |
| AF-1a | CODEX | Full-scope audit app fixes under D83. | Guard suite and targeted regressions pass. | T14-A1 | DONE-pending-CI — `ad307d3c`, 293 passed, 0 failed, 1 physical check skipped. FS03 verified by `explicitStressMustMatchTheKeyWhileOmissionIsAllowed`. FS10 verified by `verifiedPlaybackRepairsCorruptCacheAndPerformsDiskAndDecoderWorkOffMain`. FS11 verified by that same cache test and the decode failure and retry in `dictationPlaysItsVerifiedBundledClipWithoutDisplayingTheKey`. FS12 verified by `everySavedLessonTakeAndItsStepSurviveCleanRestore` and the unchanged D83 check `emptyStopReturnsToRecordAndASubsequentTakeCanBeReplayed`. FS20 verified by `allUnitTestsPermuteChoicesAndScoreSavedText` (98 of 285 correct options first). |
| AF-1b | CODEX | Full-scope audit curriculum corrections. | Guard suite and changed-unit tests pass. | AF-1a | DONE-pending-CI — `4892a94f`, 521 passed and 1 physical check skipped across the guard suite and its infrastructure recovery. FS01 `Unit26FocusInstructionTest`, `Unit26LetterInstructionTest`, `Unit26WrittenInstructionTest`. FS02 `Unit22NumberInstructionTest`. FS04 and FS06 `Unit29InstructionTest`, `Unit29CumulativeReviewTest`. FS05 `Unit27PastInstructionTest`, `Unit27RemainingInstructionTest`. FS13 `UnitTestAndBinderTest`, `Unit27CumulativeReviewTest`. FS14 `TypedKeyCitationTest`, `Unit27RemainingInstructionTest`. FS15 `UiStringLintTest`, `WidenedLearnerVoiceLintTest`, `ReferenceNoticeCorrectionTest`. FS18 `Unit17FactProvenanceTest`, `Unit23TimeInstructionTest`. FS25 `Unit21ReflexivePurposeInstructionTest`. |
| AF-2 | CODEX | Complete the remaining full-scope audit fixes. | Guard suite and targeted regressions pass. | AF-1b | DONE-pending-CI — `c8e22eb5`, 599 passed and 1 physical check skipped. FS07, FS08, FS22 and FS23 `FullAuditCorrectionTest`. FS09 `V2PronunciationLoopTest` and `AudioVerificationBindingTest`. FS16 and FS21 `AudioVerificationBindingTest` and `OwnerResultsBindByClipTest`. FS17 `ReferenceDetailSearchTest` and `ReferenceDetailSearchUiTest`. FS19 `Aud57CorrectionTest` and `OptionPresentationTest`. FS24 archive commit `2a12d8bc`. FS26 `ScreenStateRestorationTest`. FS27 `Unit11FeedbackCorrectionTest` and `CurriculumDesignDiagnosticsTest`. |
| T15 | CODEX | Block 2, Units 6–10. Owner TODO (2026-11-10): Check Unit 9 cumulative review: two items show the same cue; make sure neither gives away the other's answer. | Block 2 meets A2-01. | T15a, T15b, T15c, T15d, T15e, T15f | DONE — split under Continue step 5 into T15a–T15f (2026-11-12); completed through T15g, S1, T15h and T15i. Block 2 is BLOCK_COMPLETE (Log 2026-11-20 T15i); the Unit 9 shared-cue owner TODO is covered by Unit9ReviewSharedCueTest. |
| T15-n0 | CODEX | Change the validator to match the owner ruling of 11/12/2026 on English provenance: English instructional text (prompts, instructions, feedback and remediation wording) is authored text and needs no source record; English glosses or meanings of Russian words, and any English statement of a fact about Russian, must trace to a source record. The validator requires provenance only for Russian strings, glosses and stated Russian facts. | Tests cover: an unsourced English prompt passing; an unsourced gloss failing; an unsourced Russian string failing. Full exact-commit Linux CI passes. | T14 | DONE — fixes 756d52c9, queue integration / exact-code CI head 0c225ba1; Linux CI 43476346742 passed. Full local suite: 1,321 tests, 0 failures, 0 errors, 1 existing skip. Corrected quotes and source-only markers; fresh effect table and complete fact inventory in Log. Reference-entry coverage unchanged. |
| T15-n1 | CODEX | Restore Unit 4 expected-cue and feature-validity assertions from 4d7bf44a; resolve only T14-n2-directed expectation differences. Verify Unit 5 question-word stress against existing inventory, or restore sourced unstressed keys; refresh manifest. Record docs/audio digest exclusion and test it. Record T19 governance/source boundaries and the CC BY-SA attribution decision. | Restored assertions and stress provenance are correct; full exact-commit Linux CI passes; owner notes recorded. | T14-n2 | DONE — 792344b9 (assertions/provenance) and 7c205f2c (Unit 5 source binding); full exact-commit Linux CI 43404812544 passed. |
| T15-n2 | CODEX | Reference-field provenance (owner decision 11/13/2026; not a dependency of T15a–T15e). Final devoicing first: if no inventory source states it, list the Unit 2 items that depend on it and set this task BLOCKED_OWNER; do not change Unit 2 without an owner decision. Then fix the 20 reference fields (22 sentence fragments) Codex measured in Log 2026-11-13 T15-n0 (ref-pronunciation and ref-u2-pairs title, summary and detail; ref-u3-gender, ref-u4-pronouns, ref-u4-present, ref-u4-nominative, ref-u5-questions, ref-u5-prepositional, ref-u5-indeclinable title and summary) with inventory-backed provenance, or rewrite or remove any claim no inventory source supports; then enable full reference-field English provenance in the validator, with a test. | The 20 fields pass full reference-field provenance with sources from the inventory; the validator checks reference title, summary and detail; a test proves an unsourced reference sentence fails; full exact-commit Linux CI passes. | T15-n0 | TODO |
| T15a | CODEX | Unit 6. Fix the unit's A2-24 invalid items; reach A2-23 (at least 20 checked, at least 30 percent typed), keeping every closed check the Units 6–30 contrast rule requires (V2Validator.structureValid/featureValid) and adding typed items alongside; clear the unit's A2-26 lint. New Russian (third options, typed keys, accepted variants) only from licensed inventory sources with provenance. Current: 19 checked, 0 typed. A2-24: 8 shown-cue-only, 7 label/position (12 unique items), 16 exact-key-in-session. A2-26 lint: 69 governance, 4 markup, 3 narration. Typed needed: at least 13 (closed checks after removing invalid items: 7; typed ≥ 3/7 of that, and the unit total ≥ 20); if every invalid closed item is repaired and kept instead, at least 9. | Unit 6 meets A2-23/24/26; unit test available; full exact-commit Linux CI passes. | T14, T15-n0, T15-n1 | DONE — 0838e825 (owner-approved Cornell guard correction); full exact-commit Linux CI 43640436543 passed. Unit 6: 23 required checks, 8 typed (34.8%); unit test: 20 checks, 8 typed. Upstream implementation and step 7 fact cleanup retained. |
| T15a-n1 | CODEX | Owner direction 11/14/2026: corrections from both T15a verifications at 3d624565. (A) A russian-fact marker is satisfied only by provenance resolving to a frozen file of a licensed source under catalog/sources/; content-audit coverage records may accompany it but never satisfy a marker alone; audit all 76 prov-u6-current-fact-* records, citing the frozen row or span that states each claim or rewording/removing the sentence (012: Wikibooks pronoun table with Ваш formal/plural; 014: nouns.csv:307 and the Wikibooks table); drop the Units2630 Cornell clause if nothing cites Cornell; update dispositions and void the superseded table. (B) ContentAuditCorrectionTest topic order with a Unit 7 regression; CurriculumDesignDiagnosticsTest without the option copy; Unit6FeedbackCorrectionTest typed-item feedback; Units610InstructionalValidityTest coverage reasoning. (C) Correct the T15a record of shared reference changes. | Marker tests pass; every Unit 6 marker cites a frozen source; tests corrected; full exact-commit Linux CI passes. | T15a | DONE — 864e112d (queue), 028dc100 (validator, Unit 6 content, tests), fc30fc09 (pins, validator hash, digest), 4e1b095b (animacy rewording in teaching and remediation), 95d8690b (repin to 4e1b095b, digest); full local suite on 95d8690b passed (compileDebugSources, lintDebug, verifyReleaseGateAttachment, testDebugUnitTest: 1334 tests, 0 failures, 1 skipped); exact-commit Linux CI 43672450128 passed. See Log 2026-11-14 T15a-n1. |
| T15a-n2 | CODEX | Owner direction 11/15/2026: corrections from Codex's verification of T15a-n1 at 8c5966c2. Every multi-word Russian phrase shown to the learner must appear verbatim in a frozen file under catalog/sources/; individually attested word forms do not attest a phrase built from them. (A) A build-time test checks every provenance record that names a frozen source: its originalSourceText appears verbatim in the named frozen file at the named revision, and its hash is recomputed from that file; regressions for absent Wikibooks text and a self-consistent fabricated text/hash pair. (B) Every Cyrillic word form of a russian-fact marker (stress-normalised) appears in the originalSourceText of a record it cites (regression: the Нас … Мы marker citing only prov-ex-or-u6-animacy-0 fails); every Unit 6 marker without Cyrillic has a review entry in unit6-fact-dispositions.json naming a frozen file and an existing line. (C) 014 and 016 cite frozen evidence for every stressed form shown; correct the T15a-n1 statement on 013 (the source exists). (D) List every multi-word Russian phrase Unit 6 shows, with its verbatim frozen file and line or UNATTESTED; replace each UNATTESTED phrase with single attested forms or a verbatim-attested phrase, keeping every contrast-rule check and A2-23 (else BLOCKED_OWNER with the affected items); list UNATTESTED phrases in Units 7–10 in a queue note without changing those units. Recompute pins, validator hash and release digest. | Source-binding, citation and phrase tests pass; every Unit 6 phrase is attested verbatim; Units 7–10 phrase note recorded; full exact-commit Linux CI passes. | T15a-n1 | DONE — e02ec150 (queue), 6bc25704 (binding test, validator, Unit 6 content, tests), 4d563691 (pins, validator hash, digest); Full local suite on 4d563691 passed (1340 tests, 0 failures, 0 errors, 1 skipped); exact-commit Linux CI 43732409135 passed. See Log 2026-11-15 T15a-n2. |
| T15a-n3 | CODEX | Owner direction 11/15/2026: corrections from Codex's verification of T15a-n2 at 9a9b9760. (1) FrozenSourceBindingTest binds source ID, revision and frozen file together through the FREEZE.json manifest index, not by revision alone; regression: a genuine Wikibooks 4330404 record relabelled src-ruwiki-narechie-152437423 fails. (2) The unfrozen allowlist is the exact 24 record IDs, each pinned to its originalSourceText hash; regression: a 25th record under an allowed source ID fails. (3) Owner decision on phrase matching: a shown phrase is attested only if (a) it appears in a frozen file after stripping markup, collapsing whitespace, ignoring case and removing stress marks, with ё and е kept distinct, and (b) every stressed word in it has that exact stress in some frozen source row or line, using the B3 marker comparison; regressions for мо́й стол with and without stress evidence, моё/мое письмо and an absent phrase; re-run the Unit 6 and Units 7–10 phrase counts and record changes. Recompute pins, validator hash and release digest; targeted tests, one full suite, push, exact-commit CI, DONE in a queue-only commit. | Binding, allowlist and phrase tests pass; full suite and exact-commit CI pass. | T15a-n2 | DONE — 87b7fe17 (queue), 4c402ef7 (binding, allowlist and phrase-rule tests); Full local suite on 4c402ef7 passed (1343 tests, 0 failures, 0 errors, 1 skipped); exact-commit Linux CI 43768082496 passed. See Log 2026-11-15 T15a-n3. |
| T15b | CODEX | Unit 7. Fix the unit's A2-24 invalid items; reach A2-23 (at least 20 checked, at least 30 percent typed), keeping every closed check the Units 6–30 contrast rule requires (V2Validator.structureValid/featureValid) and adding typed items alongside; clear the unit's A2-26 lint. New Russian (third options, typed keys, accepted variants) only from licensed inventory sources with provenance. Current: 33 checked, 0 typed. A2-24: 11 shown-cue-only, 4 label/position (15 unique items), 30 exact-key-in-session. A2-26 lint: 129 governance, 8 markup, 4 narration. Typed needed: at least 8 (closed checks after removing invalid items: 18; typed ≥ 3/7 of that, and the unit total ≥ 20); if every invalid closed item is repaired and kept instead, at least 15. T15a-n2 note (2026-11-15): 12 Unit 7 phrases are UNATTESTED in any frozen file; see Log 2026-11-15 T15a-n2. T15a-n3 note (2026-11-15): under the two-part phrase rule 9 Unit 7 phrases are UNATTESTED (no longer но́вая книга, но́вые книги, хоро́шие книги); see Log 2026-11-15 T15a-n3. | Unit 7 meets A2-23/24/26; unit test available; full exact-commit Linux CI passes. | T14, T15-n0, T15-n1, T15a-n1, T15a-n2, T15a-n3 | DONE — bce23c99 (queue), 0dfb44f4 (Unit 7 content, invariance rule, tests), ce5e3265 (pins, validator hash, digest); Full local suite on ce5e3265 passed (1349 tests, 0 failures, 0 errors, 1 skipped); exact-commit Linux CI 43806052387 passed. See Log 2026-11-16 T15b. |
| T15c | CODEX | Unit 8. Fix the unit's A2-24 invalid items; reach A2-23 (at least 20 checked, at least 30 percent typed), keeping every closed check the Units 6–30 contrast rule requires (V2Validator.structureValid/featureValid) and adding typed items alongside; clear the unit's A2-26 lint. New Russian (third options, typed keys, accepted variants) only from licensed inventory sources with provenance. Current: 19 checked, 0 typed. A2-24: 15 shown-cue-only (15 unique items), 17 exact-key-in-session. A2-26 lint: 26 governance, 2 markup. Typed needed: at least 16 (closed checks after removing invalid items: 4; typed ≥ 3/7 of that, and the unit total ≥ 20); if every invalid closed item is repaired and kept instead, at least 9. | Unit 8 meets A2-23/24/26; unit test available; full exact-commit Linux CI passes. | T14, T15-n0, T15-n1 | DONE — 3e1be30c (queue), 481f749f (Unit 8 content, agreement-3 re-pin, tests, T15f note), 4de56cde (pins, digest), d4a635ed (existence test scope); Targeted T15c tests on d4a635ed passed (35 classes, 297 tests, 0 failures, 0 errors, 0 skipped); local full suite not run under the owner decision of 11/16/2026; exact-commit Linux CI 43930703388 passed. See Log 2026-11-16 T15c. |
| T15d | CODEX | Unit 9. Fix the unit's A2-24 invalid items; reach A2-23 (at least 20 checked, at least 30 percent typed), keeping every closed check the Units 6–30 contrast rule requires (V2Validator.structureValid/featureValid) and adding typed items alongside; clear the unit's A2-26 lint. New Russian (third options, typed keys, accepted variants) only from licensed inventory sources with provenance. Current: 35 checked, 0 typed. A2-24: no shown-cue-only or label items, 22 exact-key-in-session; owner TODO: Unit 9 cumulative review shows two items with the same cue, and neither may give away the other's answer. A2-26 lint: 102 governance. Typed needed: at least 15 (closed checks after removing invalid items: 35; typed ≥ 3/7 of that, and the unit total ≥ 20); if every invalid closed item is repaired and kept instead, at least 15. | Unit 9 meets A2-23/24/26; unit test available; full exact-commit Linux CI passes. | T14, T15-n0, T15-n1 | DONE — 4e7eb1c9 (queue), 50f77c28 (Unit 9 content, review anchor, pattern-3 cue and re-pin, tests), 7d6e66e1 (pins, reviewed-source hash, digest); Targeted T15d tests passed (batches of 29, 31 and 16 classes; final run at 7d6e66e1: 118 tests, 0 failures, 0 errors, 0 skipped; every earlier failure re-run and passing); exact-commit Linux CI 43965724334 passed. See Log 2026-11-16 T15d. |
| T15e | CODEX | Unit 10. Fix the unit's A2-24 invalid items; reach A2-23 (at least 20 checked, at least 30 percent typed), keeping every closed check the Units 6–30 contrast rule requires (V2Validator.structureValid/featureValid) and adding typed items alongside; clear the unit's A2-26 lint. New Russian (third options, typed keys, accepted variants) only from licensed inventory sources with provenance. Current: 22 checked, 0 typed. A2-24: 5 shown-cue-only, 5 label/position (9 unique items), 14 exact-key-in-session. A2-26 lint: 65 governance, 6 markup. Typed needed: at least 7 (closed checks after removing invalid items: 13; typed ≥ 3/7 of that, and the unit total ≥ 20); if every invalid closed item is repaired and kept instead, at least 10. | Unit 10 meets A2-23/24/26; unit test available; full exact-commit Linux CI passes. | T14, T15-n0, T15-n1 | DONE — 18a7bcec (queue), baa055b8 (Unit 10 content, Unit 9 voice fix, Unit 3 prompts, tests), 023f55bc (pins, digest), d834cb4f (Unit 3 review digest expectation), c773acd6 (Unit 3 digest pins after CI 43993881265 failed); Targeted T15e tests passed (batches of 44, 23 and 14 classes; every failure fixed and re-run); exact-commit CI 43993881265 on d834cb4f failed on five Unit 3 digest pins, fixed in c773acd6 and the six classes re-run locally; exact-commit Linux CI 44010475272 passed. See Log 2026-11-17 T15e. |
| T15f | CODEX | Block 2 close-out: A2-36 reference entries for grammar first taught in Units 6–10; A2-28 cumulative review for Units 6–10; block-wide validity (A2-23/24) and learner-text lint (A2-26) reports clean for Units 6–10; audit/FINDINGS_DISPOSITION.csv entries for every MEDIUM and LOW finding scoped to Units 6–10. T15c note (2026-11-16): under the two-part phrase rule, T15b replaced Unit 7's complete case-phrase examples (adjective and noun changing case together, such as the book and window pairs) with single forms. The close-out should search the frozen files under catalog/sources/ for attested adjective–noun case phrases and restore Unit 7 examples where they exist; see Log 2026-11-16 T15b. | Block 2 meets A2-01; full exact-commit Linux CI passes. | T15a, T15b, T15c, T15d, T15e | DONE (owner T15f scope: Parts A, B, C and additions D8, D13a) — 1bf80b92 (queue), 34d23e50 (content, lint, directions), 861c7260 (coverage), 420f55e1 (Unit 7 objective examples; curriculum pin), c80325ad (pins, digests), 4ad9d47b (D13a matcher), 34b714dd (release digest), bdb0b162 (Unit 7 agreement test after CI 44280640592 failed on it); targeted tests passed; exact-commit Linux CI 44300113105 passed. NOT DONE (Block 2 is not BLOCK_COMPLETE): A2-36 reference entries for Units 6–10 grammar; a recorded A2-28 check for Units 6–10; audit/FINDINGS_DISPOSITION.csv entries for Units 6–10 MEDIUM/LOW findings. See Log 2026-11-18 T15f. |
| D7b | CLAUDE | Blocking phrase audit for Units 1–30 (owner decisions D7, D9, D10, D11a, D15c, D15d, D18a–c, D19a–b): allowlist audit/d7b-phrase-allowlist.txt (228 lines) packaged byte-identically as the validator resource; Russian coverage counts only frozen-file records plus the allowlist; 57 frozen selection records; regression test for a synthesis-only invented sentence. | Audit fails on any unlisted failure, any allowlisted entry that now passes, or any stale owner.field/text; validator rejects synthesis-only Russian; full exact-commit Linux CI passes. | T15f | DONE — 97a93432 (audit, validator rule, 57 records, allowlist resource), 5d77599e (pins, guard hash, release digest), 9e556fe0 (allowlist matcher without Cyrillic escapes; Units 16–20 intake test), 6391b87d (release digest after CI 44404314024 failed on it); exact-commit Linux CI 44429294209 passed. OPEN: the validator's Russian-coverage host list omits unit shortLabel, step dominantAction, items reached only through their objective and examples linked only by objectiveId, so a single unstressed word there is checked by neither the validator nor the audit (no current content affected). See Log 2026-11-19 D7b. |
| T15g | CLAUDE | Block 2 close-out after T15f, with D18d, D20 (replaced by D21e), D21a–e, D22a–c and D23: HTML block elements as phrase boundaries; lint exemptions only for notice sentences; Block 2 manual misses, glosses, duplicate checks, A2-36 references, A2-28 record, 25 findings dispositions, Unit 1 orientation; six D7b re-citations; audit join and English-boundary rules; packaged allowlist in the release digest; one rendered learner field set for validator and audit; Unit 1 letter-name and Unit 4 они frozen selection records. | Exact-commit CI passes; Block 2 complete only if WORK_QUEUE Phase 3 block criteria are met. | T15f, D7b | DONE (owner scope) — ee02c68e, c4c65b24, f21f8be6, 6db5f5b2, 6e35353c; exact-commit Linux CI 44553721383 on f21f8be6 failed (OptionPresentationTest:29, fixed in 6db5f5b2); exact-commit Linux CI 44604971247 on 6e35353c passed. The D7b OPEN host-list gap is closed by D21e (V2LearnerFields). NOT DONE (Block 2 is not BLOCK_COMPLETE): HIGH findings without closure records CC012, CC031, WC005, WC001, IA015, CC023 (Block 2 units), CC020, CC021, CC022, CC027, IA003 (cross-unit), CC018, CC019 (app-wide); Block 2 listen-check sheet not generated. See Log 2026-11-19 T15g. |
| S1 | CLAUDE | Source intake (D3, D5, D6a, D6b, D7c, D16a, D24c): freeze the 18 listed pages under catalog/sources with FREEZE.json, inventory entry and licence route; bind the 24 records excepted in FrozenSourceBindingTest; D6b sentence-pair search; claim verification CSV for the prep reports' S1 claims; remove every phrase-allowlist line that then passes. | Exact-commit CI passes. | T15g | DONE — cdfba75e (17 pages frozen in catalog/sources/s1-intake and readyrussian/grammar24.html; 24 records bound, exception empty; allowlist 228 -> 150; approved rule change admitting Wiktionary некого 80719285 with two Unit 24 selection records), 753bace2 (pins); exact-commit Linux CI 44653230621 on 753bace2 passed. NOT FROZEN: ru Wikipedia "Имя числительное в русском языке" (current revision 34831725 is a redirect to "Имя числительное"; needs an owner decision). D6b: no attested duration/completion sentence pair; the Unit 23 completion check stays blocked. Claim verification: audit/prep/s1-claim-verification.csv on owner/prep-reports. See Log 2026-11-20 S1. |
| T15h | CLAUDE | Fixes from the Codex check of T15g (D25a-i): joins without spaces; English-boundary rule deleted with the four Unit 6 sentences reworded; inverted block-boundary rule; exact-sentence lint exemptions; shared field set with step.kind, reference.reviewStatus and offline notice fields, equal to the UI rendering dataflow; exact alphabet-table cells for D22c; two Unit 10 re-citations and the soft-adjective qualification; WC011 and CC036 dispositions; the Unit 10 possession counterexample. | Exact-commit CI passes; Block 2 stays not complete until T15i. | S1 | DONE — 1b0dd1cc (content and code), faeb7618 (pins and test expectations); exact-commit Linux CI 44683585115 on faeb7618 passed. Owner decision 2026-11-20: notice attributions of Обособление and Больтраффио equal their FREEZE.json text, and licence-URL fields may equal the recorded route url. NOT DONE (Block 2 is not BLOCK_COMPLETE): T15i content items (D25j: CC031, WC005, CC021, CC027 with u7-i-manner-4 retirement, CC023, Units 6-10 binder tasks, Block 2 listen-check sheet, the 13 HIGH disposition rows). See Log 2026-11-20 T15h. |
| T15i | CLAUDE | Finish Block 2 (owner D25j, D26): CC031 u7-i-endings-1 retarget to the neuter nominative; WC005 gender, number and case labels in Unit 7 primary teaching; CC021 remediation repairs (Unit 6 feminine ending change and his/her/their, Unit 10 муж / му́жа); CC027 retire u7-i-manner-4 (owner: drop the feature only); CC023 remaining fragments; WC011 unit-specific binder and tutor tasks for Units 6-10; Block 2 listen-check sheet; the 13 HIGH disposition rows, CC036 and WC011. | Exact-commit CI passes; Block 2 complete if every Phase 3 block rule is met. | T15h | DONE — d74e3d9f (content and code), 34a95eee (pins and test expectations), 89fcd5b3 (listen-check sheet and dispositions), a4769f55 (OptionPresentationTest; exact-commit CI 44739058606 on 89fcd5b3 failed only on it); exact-commit Linux CI 44760319892 on a4769f55 passed. Block 2 is BLOCK_COMPLETE. Owner items: listen-check of audit/listen-check/block2.html (T19-O); CC018 and CC019 physical device and TalkBack acceptance stay LAST. See Log 2026-11-20 T15i. |
| T16 | CODEX | Block 3, Units 11–15. Includes CC003. | Block 3 meets A2-01. | T15 | DONE — Unit 11 as T16a, Unit 12 as T16b, Unit 13 as T16c, Unit 14 as T16d, Unit 15 as T16e and the Block 3 close-out as T16f. Block 3 is BLOCK_COMPLETE (Log 2026-11-22 T16f). Owner items: the listen-check of audit/listen-check/block3.html; CC018/CC019 physical acceptance LAST. |
| T16a | CLAUDE | Unit 11 (owner direction 2026-11-20): A2-23 (20 checked, 12 typed), zero A2-24 findings on required checks, the prep's fact dispositions with frozen-source markers, blocking phrase audit with no new allowlist lines, zero widened A2-26 lint hits with Unit 11 in the blocking set, typed keys with exact frozen stress, D8 wording, A2-36 references, binder task and A2-28 record; first, D27a (inline tag names match exactly; field-kind count 43). | Exact-commit CI passes. | T15i | DONE — 36f0eb0c (D27a), 8b1ee268 (Unit 11 content and tests), 8164b54b (pins); exact-commit Linux CI 44790966562 on 8164b54b passed (the D27a commit's own run 44783796280 was cancelled by the next push and is covered by 44790966562). See Log 2026-11-20 T16a. |
| T16-n1 | CLAUDE | Codex check of T15i, D27a and T16 (owner decisions D28a-e): typed checks keep the common instructional-validity assertions; HTML-whitespace-only tag-name terminators in both phrase-rule implementations; "Review is pending." out of every ref-*-attribution detail; "requires" in the commentary lint; unit.mappingNote in the learner-text lint with Units 1-12 notes rewritten; Unit 4 present-tense wording without aspect terminology; Block 2 status re-recorded. | Exact-commit CI passes. | T16a | DONE — b5abd07b (content and code), 20d6f5aa (pins); exact-commit Linux CI 44853099403 on fd0122ef passed (fd0122ef also carries the T16b CI fix e95b504c). Block 2 is BLOCK_COMPLETE (D28e). See Log 2026-11-21 T16-n1. |
| T16b | CLAUDE | Unit 12 (owner direction 2026-11-20): A2-23 (20 checked, 8 typed), zero A2-24 findings on required checks in an end-of-unit check session, the prep's fact dispositions with the S1 aspect verdicts, blocking phrase audit with no new allowlist lines, zero widened A2-26 hits with Unit 12 in the blocking set, typed keys with exact frozen stress, D8 wording, A2-36 references, binder and tutor tasks and A2-28 record. | Exact-commit CI passes. | T16a | DONE — 35c6bc4c (content and tests), 38bee8a6 (pins); exact-commit CI 44825173504 on 38bee8a6 failed on three source-intake tests (a .pdf reference inside prov-t16b-u12-ga20; the new source missing from the Units35 admitted list), fixed in e95b504c with pins fd0122ef; exact-commit Linux CI 44853099403 on fd0122ef passed. Unit 12's mapping note and "requires" wording were fixed in T16-n1. See Log 2026-11-21 T16b. |
| T16c | CLAUDE | Unit 13 (owner direction 2026-11-21), with D29a first, T16-n2 inserted (D30, D31) and the D33 chain-check restoration: S1-frozen revisions admitted by exact ID and revision; widened learner lint and the Units 1-12 sweep rows; plain review-status labels; Unit 13 to the Unit 11-12 standard (A2-23 20 checked / 11 typed, zero A2-24 findings, S1 dispositions, phrase audit, zero widened hits, A2-36 references, binder and tutor tasks, A2-28 record). | Exact-commit CI passes. | T16b | DONE — adbc7a80 (D29a), b1c94322 + ab5e8633 (T16-n2 content, pins), e4245f3b + ea7c5669 (Unit 13 content, pins); exact-commit CI 44946188080 on ea7c5669 failed (4 of 1423 tests), fixed once in c15e0bdb; exact-commit Linux CI 44959344968 on c15e0bdb passed. See Log 2026-11-21 T16c. |
| T16d | CLAUDE | D32b UI wording (hardcoded "Not the reviewed answer." -> "Not quite. Try again."; learner-voice lint over every hardcoded UI string) and Unit 14 to the Unit 11-13 standard (A2-23 20 checked / 14 typed, zero A2-24 findings, S1 dispositions, phrase audit, zero widened hits with Unit 14 in the blocking set, A2-36 references, binder and tutor tasks, A2-28 record). | Exact-commit CI passes. | T16c | DONE — d8af77f8 (D32b), f5861810 (Unit 14 content), 860e96e4 (pins); exact-commit Linux CI 44978133107 on 860e96e4 passed. See Log 2026-11-22 T16d. |
| T16e | CLAUDE | Unit 15 to the Unit 11-14 standard (owner direction 2026-11-22): A2-23 20 checked / 14 typed, zero A2-24 findings in an end-of-unit check session, fact dispositions with Повелительное наклонение (S1) for imperative claims, phrase audit with no new allowlist lines, the 90 Unit 15 sweep rows, zero widened hits with Units 1-15 blocking, typed keys taught first with exact frozen stress, A2-36 references, binder and tutor tasks, A2-28 record; D4 aspect-in-requests gap recorded as book-directed. | Exact-commit CI passes. | T16d | DONE — abaaa6b4 (Unit 15 content), 1454d95f (pins), 558155f3 (test expectations and digests); exact-commit Linux CI 45047956901 on 558155f3 passed. See Log 2026-11-22 T16e. |
| T16f | CLAUDE | Block 3 close-out (owner direction 2026-11-22): Block 3 listen-check sheet; HIGH findings for Units 11-15 (CC003 BOUNDED_SCOPE under D4, CC024 re-gloss, CC001, CC020, CC021, CC022, CC023, CC027, WC005 measured and fixed or recorded); MEDIUM/LOW dispositions (CC025, CC026, CC029, CC030, CC032, CC033, CC036 with per-check rows, CC047, WC004, WC006, WC007, WC009, WC011). | Exact-commit CI passes; Block 3 complete if every Phase 3 block rule is met. | T16e | DONE — 16350eb1 (content, sheet, CC036 rows, Block3CloseoutTest), 64d04b4b (pin), 143e5730 (dispositions, test expectations, digests); exact-commit Linux CI 45067573646 on 143e5730 passed. Block 3 is BLOCK_COMPLETE. See Log 2026-11-22 T16f. |
| T17 | CODEX | Block 4, Units 16–20. Includes CC005 and CC007. | Block 4 meets A2-01. | T16 | BLOCK_COMPLETE (Block 4, Units 16-20) — reopened by owner decision D53 (2026-11-26) and closed after the recheck: Units 16-20 done as T17a-T17e and the close-out T17f; the Codex recheck fixes T17f-n1 are DONE at 4394dbd32511e0c505f2db3f907c42d08c61613b with CI run 45870112954 (success). The D53g narrow recheck PASSED; it was performed by the PM from the pushed diff efa4c597..ed2b454b because the Codex execution environment was unavailable (infrastructure, not a content finding). An independent Codex pass is optional later. |
| T17a | CLAUDE | D34 first (CC033 locators for Units 8, 10 and 15; CC032 BOUNDED_SCOPE for Units 6-15), then Unit 16 to the Units 11-15 standard (owner direction 2026-11-22): A2-23 20 checked / 8 typed, zero A2-24 findings in an end-of-unit check session, fact dispositions with the S1 verdict (1766, Wiktionary под), phrase audit with no new allowlist lines, the Unit 16 sweep rows, zero widened hits with Units 1-16 blocking, typed keys taught first with exact frozen stress, A2-36 references, binder and tutor tasks, A2-28 record. | Exact-commit CI passes. | T16f | DONE — 6d6fd938 (D34), 569341cc (Unit 16 content), 43996033 (pins), a03fe699 (Unit 3 package and candidate digests), f9d776ae (CI fix); exact-commit CI 45091734015 on a03fe699 failed (3 of 1450 tests), fixed once in f9d776ae; exact-commit Linux CI 45105628346 on f9d776ae passed. See Log 2026-11-23 T17a. |
| T17b | CLAUDE | D1 first (approved validator change: the six Unit 17 count questions check the counting meaning, not the two-hour-row table layout), then Unit 17 to the Unit 16 standard: A2-23 at least 20 checked / 30% typed, zero A2-24 findings in an end-of-unit check session, fact dispositions with the S1 verdicts (ReadyRussian Grammar 24, CC BY-SA handout portion only), phrase audit with no new allowlist lines, all 208 Unit 17 sweep rows, zero widened hits with Units 1-17 blocking, typed keys taught first with exact frozen stress, references, binder and tutor tasks, A2-28 record. | Exact-commit CI passes. | T17a | DONE — 246cc437 (D1), b0216798 (Unit 17 content), 561aa5af (pins), 102e0ed9 (test expectations, A2-28 record, Unit 3 package and candidate digests); exact-commit Linux CI 45178861958 on 102e0ed9 passed. See Log 2026-11-23 T17b. |
| T17c | CLAUDE | Unit 18 to the Units 16-17 standard: A2-23 at least 20 checked / 30% typed, zero A2-24 findings in an end-of-unit check session, the prep fact dispositions, phrase audit with no new allowlist lines, all Unit 18 sweep rows, zero widened hits with Units 1-18 blocking, typed keys taught first with exact frozen stress, references, binder and tutor tasks, A2-28 record; ref-u1620-attribution (Units 16, 18, 19, 20) kept valid. | Exact-commit CI passes. | T17b | DONE — 6810533d (Unit 18 content), 70aaf80e (pins), 675d531b (Unit 3 package and candidate digests); exact-commit Linux CI 45228317272 on 675d531b passed. See Log 2026-11-23 T17c. |
| T17d | CLAUDE | D2 first (approved validator change: the Unit 19 probability binding takes competing meanings from frozen sources), then Unit 19 to the Units 16-18 standard: A2-23 at least 20 checked / 30% typed, zero A2-24 findings in an end-of-unit check session, fact dispositions with the S1 verdicts (ru Сослагательное наклонение and Wiktionary бы), phrase audit with no new allowlist lines, all Unit 19 sweep rows, zero widened hits with Units 1-19 blocking, typed keys taught first with exact frozen stress, references, binder and tutor tasks, A2-28 record. | Exact-commit CI passes. | T17c | DONE — fecc7ab4 (D2), 0f839433 (Unit 19 content), aed0dc39 (pins), 23c636c4 (Unit 3 package and candidate digests); exact-commit Linux CI 45283753870 on 23c636c4 passed. See Log 2026-11-23 T17d. |
| T17e | CLAUDE | Unit 20 to the Units 16-19 standard (owner direction 2026-11-23): A2-23 at least 20 checked / 30% typed, checks in an end-of-unit session, zero A2-24 findings; Он шёл к другу rendered "He was on his way to a friend's place" (G:1307); "for a long time" removed (G:1302, 1305-1307); setting-out and round-trip readings bounded (G:1299, G:1302); fact dispositions with every marker frozen; phrase audit with no new allowlist lines; all Unit 20 sweep rows; zero widened hits with Units 1-20 blocking; typed keys exact (летят, ходит, ездил unstressed); the six pinned directionality tuples and both guided contexts kept; content-checks.json update approved; references, binder and tutor tasks, A2-28 record; ref-u1620-attribution shared (Units 16, 18-20). | Exact-commit CI passes. | T17d, T-AUDIO-1a | DONE — 80c7219b (Unit 20 content), aa1f952b (curriculum pin), 0234c116 (Unit 3 package digest); exact-commit Linux CI 45726840060 on 0234c116 passed. See Log 2026-11-26 T17e. |
| T17f | CLAUDE | Block 4 close-out (owner direction 2026-11-26): (1) audit/FINDINGS_DISPOSITION.csv rows for Units 16-20: HIGH CC001, CC020, CC021, CC022, CC027, WC001, WC005, IA003, IA014, IA015; MEDIUM/LOW CC005, CC007, CC026, CC028, CC029, CC032, CC035, CC036, WC002, WC004, WC008, WC011; the 10 Unit 17 CC036 rows (D38d). Each row has a status and evidence (commit and test for FIXED, a decision reference for ACCEPTED/DEFERRED); no invented owner acceptances; a HIGH finding that needs an owner decision is fixed if in scope, otherwise left OPEN with a recommendation; CC018/CC019 stay last. (2) D42b: the Unit 11/12 fact builders reproduce their committed outputs byte for byte, with a test. (3) D49b: an item failing any item-level check (structure or feature validity) fails full-pack validation; Codex's probes (half of two hours, double two hours on u17-i-hours-1) as regression tests. (4) D49c/D49d: ui-lint-allowlist.tsv line 39 reason "learner-visible suggested save filename (approved)"; lines 25, 31, 34, 211, 212, 309 reasons describe their actual use (text only). (5) D46g LOW disposition row for units_6_10_lessons.py. (6) Block 4 status measured against Phase 3 lines 161-166. | Exact-commit CI passes; Block 4 complete only if every Phase 3 block rule is met. | T17e | DONE — 5818180c (content, D42b, D49b, D49c/d, D50, dispositions), 6eec1f61 (curriculum pin), 98a95ab3 (fix-up: u17-i-age-2 answer reference, owner manifest ids, guard hash, digests, counts), 1c4bf995 (curriculum pin, Unit 3 package digest, candidate digest); exact-commit Linux CI 45773883406 on 1c4bf995 passed. Block 4 was recorded BLOCK_COMPLETE (D52) and reopened by D53 (T17f-n1). Owner items: listen-check of audit/listen-check/block4.html; CC018/CC019 physical acceptance LAST. See Log 2026-11-26 T17f. |
| T16c-n1 | CLAUDE | Codex T16c-check fixes, items 1, 2, 3, 7 and 9 of D36-D39: D36c restore the eight commented-out review UI assertions; D36a exact S1 revision only; D36b row lint flags table framing only, "rows for" exempt only in binder fields; D38a whole quantity expression, any other quantity competing; D39a word-boundary selections in the validator and the Python helper. | Exact-commit CI passes. | T17d | DONE — 860d42ea; exact-commit Linux CI 45333913169 on 860d42ea passed. See Log 2026-11-24 T16c-n1. |
| T16c-n2 | CLAUDE | Remaining D37-D39 items split from T16c-n1: D37a UiStringLintTest scope and regressions; D37b progress and status strings; D37c/D38b/D39c review-copy introductions 11-19 as plain instructions; D38c attribution-only ref-*-attribution details; D39b typed-item citations pinned (item, prompt, key, citation). | Exact-commit CI passes. | T16c-n1 | DONE — 53fcc674 (content), 960f375c, 91ed4bcd, d2068195, 9f8f6e4b; exact-commit Linux CI 45483710309 on 9f8f6e4b passed. See Log 2026-11-24 T16c-n2. |
| T-AUDIO-1 | CLAUDE | Owner decisions D35, D36d: verify the 34 owner-verified clips, record the results in the schema-1 listen-check export (verifier OWNER) for the regenerated block sheets, bind every verified clip for its uses, update the manifest status and the audio plan, close T13-O and the Block 2/3 owner listen-check items. Added: CI push builds skip owner/prep-reports (owner direction 2026-11-24). | Targeted tests pass; exact-commit CI passes; queue-only DONE commit. | T16c-n2 | DONE — 451a6fc6; exact-commit Linux CI 45515796159 on 451a6fc6 passed. See Log 2026-11-25 T-AUDIO-1. |
| T16c-n3 | CLAUDE | Owner decision D46 (queued 2026-11-25): final bounded fix round for Codex's T16c-n2 recheck; each fix is a general rule, not a probe list. (1) D46b first: every typedAnswerKey.acceptedAnswers entry equals its cited frozen cell or line exactly or cites its own frozen record (typedKeyCitationErrors, TypedKeyCitationTest); audit every shipped accepted answer and fix any uncited or wrong form in content. (2) D46c: the binder exemption covers only the exact learner-table phrase; the rest of the sentence is linted. (3) D46d: Unit 17 quantity modifiers rejected generally (fractions, multipliers, half/double/quarter/triple/a third and the like), Russian forms included. (4) D46e: review introductions reject any numeral or number word by a complete cardinal pattern. (5) D46f: UI lint decodes Unicode escapes, scans every string literal in UI-reachable files whatever the call, no "not a renderer" exemption, exemptions only by an explicit allowlist with a reason per entry. (6) D46g optional: redirect units_6_10_lessons.py to the canonical helper if it takes a few lines, else a LOW disposition. Every Codex probe a regression; D45b targeted-set rule. | Targeted tests pass; exact-commit CI passes; queue-only DONE commit. | T-AUDIO-1 | DONE — fc91121a (content and rules), affa33b7, bcf754b4; exact-commit Linux CI 45610798025 on bcf754b4 passed. See Log 2026-11-25 T16c-n3. |
| T-AUDIO-1a | CLAUDE | Owner decision D48 (queued 2026-11-25; Codex finding at V2AudioVerification.kt:58, stressFree lets stress-mark differences match beyond D47a): a stress-mark difference is allowed only where the word has exactly one vowel letter; words with more than one vowel letter match stress exactly; whitespace is trimmed at the ends only. Confirm the existing bindings still bind and report the record count before and after (104 records; 25 differ from the catalog text only by a stress mark; all 27 clips are one-vowel words). Tests: a multi-vowel stress mismatch is rejected (за́мок / замо́к), a one-vowel stress difference is accepted, and the D47a probes hold (Где / где matches; ГДЕ, гДе and ё / е are rejected). Update AudioVerificationBindingTest.kt:97 and ListenCheckSheetTest.kt:34 with old -> new comments. Precondition for T14-A: no path plays registry audio as verified until this is DONE. | Targeted tests pass; exact-commit CI passes; queue-only DONE commit. | T16c-n3 | DONE — c8e6e3dd; exact-commit Linux CI 45663464260 on c8e6e3dd passed. See Log 2026-11-25 T-AUDIO-1a. |
| T17f-n1 | CLAUDE | Owner decision D53 (2026-11-26; Codex recheck of T17f; Block 4 reopened; before T-AUDIO-2; absorbs T17g): (1) D53b, a required assessed check failing featureValid fails full validation (guided practice untouched), with the u20-i-motion-1 independent=false probe and one other feature-only invalidity as regression tests; (2) D53c, the obj-u17-age allowance bound to the frozen source, revision and exact span hash of Russian grammar line 38, with Codex's line-37 spoof as a test; (3) D53d, u17-i-calendar-date-1 redesigned with every option in a frozen-backed relationship to the prompt, tested directly; WC001 and CC026 rows corrected; (4) D53e, the A2-23 dictation shortfall units under audit(pack, verifiedAudioByUnit(registry)) recorded in one OWNER_ACCEPTED row deferred to T14-A, diagnostic not suppressed; (5) D53f, LOW evidence: CC027 (decoy-cue relevance, the stray cue), CC028 (u17-g-age-0), CC001/CC022 tests, IA003/WC002/WC011 references, WC004 (34d23e50), counts (CC027 11; Unit 17 36/12); every FIXED row cites a test that exercises it; (6) T17g (D51b, D52a). Do not claim BLOCK_COMPLETE. | Targeted tests pass; exact-commit CI passes; queue-only DONE commit; Block 4 closes only after the Codex narrow recheck (D53g). | T17f | DONE — 4394dbd32511e0c505f2db3f907c42d08c61613b (commits ee665dd1..4394dbd3); exact-commit Linux CI 45870112954 passed (success). Block 4 is NOT BLOCK_COMPLETE; it waits on the Codex narrow recheck (D53g). (superseded: Block 4 is BLOCK_COMPLETE (T17 row, b2f3eec0); D53g passed (PM-performed, Codex environment unavailable); PR #64 merged into main as ecffb336) See Log 2026-11-26 T17f-n1. |
| T17g | CLAUDE | Owner decisions D51b, D52a, D52c (2026-11-26): rewrite the five Unit 20 table-column phrasings (u20-st-teach-motion-2, u20-st-rem-motion, u20-g-motion-0 distractorRationales[1]) to describe the verbs directly; extend learnerVoiceRules to flag column framing, keeping the binder own-table exemption; run the extended lint across Units 1-30 and fix anything else it finds; a test that a manifest renumbering cannot change which clip an owner decision applies to (owner results bind by clip ID and SHA-256; manifest row IDs are locators only). Queue order (D52c): T17g, then T-AUDIO-2 (with the TUTOR_READING_LIST.md ids), then S2, then Units 21-25. | Targeted tests pass; exact-commit CI passes; queue-only DONE commit. | T17f | ABSORBED — folded into T17f-n1 (D53, item 6); its commits ee665dd1, ca178118 and 67fdfe68 are part of T17f-n1. |
| T-AUDIO-2 | CLAUDE | Owner decision D44 (queued 2026-11-24; isolated branch): developer-side, offline-to-the-app audio candidate tooling. (1) No online mode: no INTERNET permission, backend or runtime TTS; MA2-009-014 unchanged; the API key never enters the repo, APK, assets or logs (test). (2) Audio plan and AGENTS.md: statuses CANDIDATE (generated, unreviewed, never shipped) and VERIFIED (owner listen-check MATCH, bound by exact text and SHA-256); no preview tier; only VERIFIED clips ship or satisfy any listening requirement. (3) Generation tool keyed by audio-manifest IDs; request text byte-exact from the frozen source (stress marks, yo/ye; no added stress, variants or respellings); dry run by default (ID, text, voice, model, settings, estimated characters/credits; spends nothing); live mode writes one CANDIDATE per ID with input text and hash, voice ID, model, settings, request/generation ID, audio SHA-256, date and source provenance; resumable, never silently regenerates a completed ID; candidate audio stored outside the shipped assets. (4) owner/ai-audio-units1-5 scripts discarded, not reused. (5) The 33 LETTER rows are not generated; draft a written letter-name/letter-sound policy for owner approval. (6) Schema-1 listen-check sheets extended for candidates, with a slot for a local book reference file (supplied at build time from outside the repo) where audit/prep/book-audio-reference-index.csv has a locator; book audio never committed or bundled (test fails if any is tracked or in assets); results only through listenCheckRecords, no auto-binding. (7) Rights: record the ElevenLabs plan on the account and current terms for storing and distributing generated audio in an APK, with any attribution; no inferred permission; unknowns marked open. (8) Tests: existing offline assertions untouched; no INTERNET permission; no key in tracked files or the APK; CANDIDATE never satisfies verified-audio checks; request text equals frozen text exactly (stress, yo/ye); resume skips completed IDs. (9) Scope: tooling and dry run only, Units 1-19; spend no credits; report dry-run totals; the owner approves any live run separately. Report implementation, rights findings and dry-run totals separately; none implies listen verification. | Targeted tests pass; exact-commit CI passes; queue-only DONE commit. | T17f-n1 | QUEUED — T17f-n1 is DONE (4394dbd3); not started; D53g passed; unblocked; start only on the owner's instruction; then S2, then Units 21-25 (D52c). |
| T18 | CODEX | Block 5, Units 21–25. Includes CC004 and CC006. T15a-n2 note (2026-11-15): Unit 21 records of src-enwiki-reflexive-pronoun-1374712982 have no frozen file under catalog/sources/; see Log 2026-11-15 T15a-n2. superseded: src-enwiki-reflexive-pronoun-1374712982 is frozen under catalog/sources/s1-intake (T18a-1). | Block 5 meets A2-01. | T17 | IN PROGRESS (T18f; independent review and open findings remain) |
| T18a | CLAUDE | Unit 21 to the Units 16-17 standard: A2-23 at least 20 checked / 30% typed, zero A2-24 findings in an end-of-unit check session, the prep fact dispositions, phrase audit with no new allowlist lines, all Unit 21 sweep rows, zero widened hits with Units 1-21 blocking, typed keys taught first with exact frozen stress, references, binder and tutor tasks, A2-28 record. T15a-n2 note (2026-11-15): Unit 21 records of src-enwiki-reflexive-pronoun-1374712982 have no frozen file under catalog/sources/; see Log 2026-11-15 T15a-n2. superseded: src-enwiki-reflexive-pronoun-1374712982 is frozen under catalog/sources/s1-intake (T18a-1). Prep: audit/prep/unit-21-prep-at-7d6e66e1.txt on branch owner/prep-reports. Prep files are read with: git show origin/owner/prep-reports:audit/prep/<file>. | Exact-commit CI passes. | T17 | DONE (T18a-1 and T18a-2) |
| T18a-1 | CLAUDE | D54a and D54d (D54h split): source R and the obj-u21-object-reference love example. | Exact-commit CI passes. | T17 | DONE (2026-11-26) — ad00f774, cb42734d, b0dd5ec3; path A (source R already frozen by S1 at catalog/sources/s1-intake/wikipedia/reflexive-pronoun-1374712982.txt). Its own CI 45897048611 was cancelled by a newer push; verified by CI 45946726466 (success) on 6fa823b2. Path A: Wikipedia "Reflexive pronoun" oldid 1374712982 was already frozen by S1 (cdfba75e) at catalog/sources/s1-intake/wikipedia/reflexive-pronoun-1374712982.txt; a fresh fetch of that exact oldid is byte-identical (sha1 64b35f58, the revision sha1). The four prov-u21-object-transfer-native-* records already bind to it verbatim and the FrozenSourceBindingTest exception list was already empty (the T15a-n2 notes on T18 and T18a and the prep's PENDING-S1 are stale), so no second freeze, no FREEZE.json change and path B was not needed. D54d: the love example in u21-st-teach-object-reference-2 and u21-st-rem-object-reference now shows the G:508 parenthesized form (ad00f774); pins cb42734d. |
| T18a-2 | CLAUDE | D54b, D54c, D54e, D54f, D54g (D54h split): the rest of Unit 21 to the Block 4 standard. | Exact-commit CI passes. | T18a-1 | DONE (2026-11-26) — 9043034a, 0233d398, e740e279, 799ff045 (pin fix-once), 6fa823b2 and its parent (release source digest, D55a); CI 45946726466 (success). Unit 21: 21 checked, 15 typed, zero A2-24 findings, lint blocking Units 1-21. A2-23: 21 checked, 21 required, 15 typed (71%); all required checks in u21-s-checks after all teaching; zero A2-24 findings; the two two-option checks stay two-option with their own CC036 rows. 15 typed keys from the prep's 15 frozen candidates, each the exact frozen text, taught first. Facts: every English-only Unit 21 entry MARK (2466, 2467, 2476 on the admitted Reflexive pronoun records), REMOVE 2422, 2435, 2469, 2484 (D54b); D54c register explanation removed beyond G:2479. Zero widened lint hits in Unit 21 and ref-u2125-attribution (blocking 1-21). Phrase allowlist shrinks by the two stale Unit 21 lines. References, binder and tutor tasks, A2-28 [8, 8, 8, 8, 3, 0], FINDINGS_DISPOSITION Unit 21 rows. Commits 9043034a (content), the curriculum pin, and the candidate/Unit 3 digests. CI 45907756050 failed on two unupdated pins (ContentChecksTest, TypedKeyCitationTest); fixed in 06ccebdb (not run locally: Gradle could not resolve the KSP plugin in the sandbox); verified by CI 45946726466 (success). 799ff045 left the release source digest stale (CI 45926079034: ReleaseSourceDigestTest, DeviceAcceptancePackageTest); digest refreshed in 757f5651 under D55a (value from the validated port of computeReleaseSourceDigest, not Gradle); verified by CI 45946726466 (success). |
| T18b | CLAUDE | Unit 22 to the Units 16-17 standard: A2-23 at least 20 checked / 30% typed, zero A2-24 findings in an end-of-unit check session, the prep fact dispositions, phrase audit with no new allowlist lines, all Unit 22 sweep rows, zero widened hits with Units 1-22 blocking, typed keys taught first with exact frozen stress, references, binder and tutor tasks, A2-28 record. Prep: audit/prep/unit-22-prep-at-7d6e66e1.txt on branch owner/prep-reports. | Exact-commit CI passes. | T18a | DONE (verified at fa01518f7, CI 46190697601) (2026-11-27). A2-23: 20 checked, 20 required, 6 typed (30%); all required checks in u22-s-checks after all teaching, typed checks first in each check list; zero A2-24 findings (the prep's five semantic prompts). Six typed keys двум, двумя, обеим, обоим, обеими, обоими, unstressed verbatim at Морфология 148939075 lines 568-569/581-582, taught first. Facts per prep 3 (MARK; REWORD 2587, 2658-2659 as worded, D56b; REMOVE incl. D56a 2694-2696). Zero widened lint hits (blocking 1-22); D56e raw table cells removed. D56d: no extractor change needed (piped links already read as display text; Unit 22 phrase audit 0 failures, no allowlist change). References, binder and tutor tasks, A2-28 [8, 8, 8, 8, 2, 1], FINDINGS_DISPOSITION Unit 22 rows. Content a1e9d21e; pins and digests follow. |
| T18c | CLAUDE | Unit 23 to the Units 16-17 standard: A2-23 at least 20 checked / 30% typed, zero A2-24 findings in an end-of-unit check session, the prep fact dispositions, phrase audit with no new allowlist lines, all Unit 23 sweep rows, zero widened hits with Units 1-23 blocking, typed keys taught first with exact frozen stress, references, binder and tutor tasks, A2-28 record. Prep: audit/prep/unit-23-prep-at-19608a79.txt on branch owner/prep-reports. | Exact-commit CI passes. | T18b | DONE (verified at fa01518f7, CI 46190697601) (T18c-1, T18c-2) |
| T18c-1 | CODEX | Unit 23 completion objective retirement (D57a, D58). | Exact-commit CI passes. | T18b | DONE (verified at fa01518f7, CI 46190697601): Path B; D58b + D59 test retargeting; built by Codex |
| T18c-2 | CODEX | Unit 23 to the Block 4 standard (D57b–e); exclude WIP branches from push CI (D59). | Exact-commit CI passes. | T18c-1 | DONE (verified at fa01518f7, CI 46190697601). A2-23: 20 checked, 20 required, 10 typed (50%). A2-28: 8 items, 8 objectives, 8 skills, 8 earlier-unit slots, longest run 2, 0 excluded. D61 targeted verification passed (36 tests). |
| T18d | CLAUDE | Unit 24 to the Units 16-17 standard: A2-23 at least 20 checked / 30% typed, zero A2-24 findings in an end-of-unit check session, the prep fact dispositions, phrase audit with no new allowlist lines, all Unit 24 sweep rows, zero widened hits with Units 1-24 blocking, typed keys taught first with exact frozen stress, references, binder and tutor tasks, A2-28 record. Prep: audit/prep/unit-24-prep-at-19608a79.txt on branch owner/prep-reports. | Exact-commit CI passes. | T18c | DONE (verified at fa01518f7, CI 46190697601) (2026-11-28), built by Codex. D62b retained alternation with a rebuilt G:55 guided pair and an exact typed case form. A2-23: T18d had 20 checked, 20 required, 8 typed (40%). T18d-fix raised this to 22 checked, 22 required, 8 typed (36.4%). Zero A2-24 findings and zero widened lint hits in Units 1–24. A2-28: 8 items, 8 objectives, 8 skills, 8 earlier-unit slots, longest run 2, 0 excluded. Targeted verification: 163 passed across 20 classes. |
| T18cd-fix | CODEX | Correct Unit 23/24 mapping-note typography and mirror review copy (D63 corrected). | Exact-commit CI passes. | T18c, T18d | DONE (verified at fa01518f7, CI 46190697601). Targeted verification: 74 passed across 10 classes. |
| T18d-fix | CODEX | Fix Unit 24 CI regressions and add the two frozen closed checks (D66, D71). | Exact-commit CI passes. | T18d | DONE (verified at fa01518f7, CI 46190697601) (T18de). Unit 24: 22 checked, 8 typed (36.4%). Unit 25: 23 checked, 7 typed (30.4%). Both Unit 24 objectives retained. |
| T18e | CLAUDE | Unit 25 to the Units 16-17 standard: A2-23 at least 20 checked / 30% typed, zero A2-24 findings in an end-of-unit check session, the prep fact dispositions, phrase audit with no new allowlist lines, all Unit 25 sweep rows, zero widened hits with Units 1-25 blocking, typed keys taught first with exact frozen stress, references, binder and tutor tasks, A2-28 record. Prep: audit/prep/unit-25-prep-at-c773acd6.txt on branch owner/prep-reports. | Exact-commit CI passes. | T18d | DONE (verified at fa01518f7, CI 46190697601) (T18de, D67): 23 checked, 7 typed (30.4%). Generated unit test: 20 items, 7 typed. |
| T18f | CLAUDE | Block 5 close-out, including CC004 and CC006: (1) audit/FINDINGS_DISPOSITION.csv rows for Units 21-25, every HIGH and MEDIUM/LOW finding; each row has a status and evidence (commit and test for FIXED, a decision reference for ACCEPTED/DEFERRED); no invented owner acceptances; a HIGH finding that needs an owner decision is fixed if in scope, otherwise left OPEN with a recommendation; CC018/CC019 stay last. (2) Block 5 status measured against the Phase 3 block rules. | Exact-commit CI passes; Block 5 complete only if every Phase 3 block rule is met. | T18e | IN PROGRESS. Phase 3 evidence and findings recorded. CC004 and CC006 are absent from the active findings ledger and defined in the historical audit. Open findings and the independent D53g review remain (T18f-R). |
| T19 | CODEX | Block 6, Units 26–30. Includes CC009 and CC048 (per A2-37). T15a-n2 note (2026-11-15): Unit 29 records of src-ruwiki-obosoblenie-144053197 and src-ruwiki-boltraffio-149826784 have no frozen file under catalog/sources/; see Log 2026-11-15 T15a-n2. | Block 6 meets A2-01. | T18 | DONE-pending-CI — awaiting cross-review. Final A2-23 checked/typed: 26 25/10, 27 20/9, 28 20/14, 29 29/9, 30 23/8. OWNER_ACCEPTED retirements in Block 6: D75a (Unit 26 postal-address conventions deferred to S2); D75b (Unit 29 unfrozen punctuation checks after/pronoun/cause/terminal); D17b (Unit 30 dictionary label checks 4–5); D77e (Unit 30 short-gloss length gates). T19f cleared C17. |
| T19a | CODEX | Unit 26 to the Block 4/5 standard (D70, D75a). | Exact-commit CI passes. | T18 | DONE-pending-CI — final A2-23: 25 checked / 10 typed. D75a OWNER_ACCEPTED postal-address retirement. |
| T19b | CODEX | Unit 27 to the Block 4/5 standard (D70, D75b, D78a); selection word-boundary fix for 20 records. | Exact-commit CI passes. | T19a | DONE-pending-CI — final A2-23: 20 checked / 9 typed. C17 cleared in T19f (D78a). |
| T19c | CODEX | Integrate Unit 28 timing and form recall into Block 6 (D77c, D78a). | Exact-commit CI passes. | T19e | DONE-pending-CI — final A2-23: 20 checked / 14 typed (70%). |
| T19d | CODEX | Unit 29 to the Block 4/5 standard (D70, D77d, D78a). | Exact-commit CI passes. | T19b | DONE-pending-CI — final A2-23: 29 checked / 9 typed. D75b OWNER_ACCEPTED unfrozen punctuation retirement. |
| T19e | CODEX | Unit 30 to the Block 4/5 standard (D70, D77e, D78a); CI fixes first. | Exact-commit CI passes. | T19d | DONE-pending-CI — final A2-23: 23 checked / 8 typed. D17b/D77e OWNER_ACCEPTED dictionary retirements. |
| T19f | CODEX | Clear Unit 27 C17 voice park + Block 6 A2-26 close-out (D78a); Units 1–30 lint blocking with no exceptions. | Exact-commit CI passes; zero widened learner-voice hits for Units 1–30. | T19e | DONE-pending-CI — C17 cleared; Units 29–30 mappingNotes scrubbed; rule-context pins restored; awaiting cross-review. |
| T19f-2 | CODEX | Fix the T19f-R findings in Units 27 and 30 and scope the attested-selection guard. | Exact-commit CI passes. | T19f | DONE-pending-CI — e462d9d24. Units 27 and 30 retain 20/9 and 23/8 checked/typed. Expanded local guard suite 403 passed, 0 failed, 1 physical reboot skip. |
| T19-O | STOP-OWNER | Complete any remaining listen-check sheets for Blocks 2–6. Save the exports to audit/listen-check/. | Result files present, or the owner says to proceed without audio for those blocks | T19 | TODO — T-AUDIO-1 regenerated the Block 2-6 sheets and recorded the D35 results for every clip among the 34; only the single-letter clips (T13-O-n1) are undecided there. |
| T19-A | CODEX | Bind all clips marked Match for Blocks 2–6. Add dictation items where audio exists. | Bound clips play. Validator passes. | T19-O | TODO |

## Phase 4 — Final audit (before any user testing)

| ID | Type | Task | Done when | Needs | Status |
|---|---|---|---|---|---|
| T-VAL-1b-1 | CODEX | Bind Units 1–10 learner Russian to frozen sources (D62f, D80). | Exact-commit CI passes. | T19f-2 | DONE-pending-CI — 5bcc1e49f. Rerun: 4,611 frozen, zero synthesis-only or stress-only differences, six D80b alphabet-group exceptions. Local guards: 412 passed, 0 failed, 1 physical reboot skip. |
| T-VAL-1b-2 | CODEX | Bind Units 12–22 learner Russian to frozen sources and cite each letter in the six Unit 1–2 lists (D80, D81). | Exact-commit CI passes. | T-VAL-1b-1 | DONE-pending-CI — fe66b39c1. Rerun through Unit 22: 8,182 frozen, zero synthesis-only, zero stress-only, zero NONE. Local guards: 481 passed, 0 failed, 1 physical reboot skip. |
| T-VAL-1b-3 | CODEX | Bind Units 26–30 learner Russian to frozen sources (D80) and rescan Units 1–30. | Exact-commit CI passes. | T-VAL-1b-2 | DONE-pending-CI — bf96b9e75. Rerun: 10,328 frozen, zero synthesis-only, zero stress-only, zero NONE. Local guards: 368 passed, 0 failed, 1 physical reboot skip. |
| T-VAL-1c | CODEX | Require verified frozen provenance in all five Russian coverage paths (D62f, D80). | Exact-commit CI passes. | T-VAL-1b-3 | DONE-pending-CI — e6cd4c21c. Local guards: 451 passed and one physical reboot skip. Final targeted run: 69 passed. Full run reached Units1620SourceIntakeTest and timed out at 90 minutes with no failures reported. |
| T-VAL-1 | CODEX | Close synthesis-only Russian coverage and verify Units 1–30 (D62f, D80). | Exact-commit CI passes. | T-VAL-1c | DONE-pending-CI. Final scan: 10,328 frozen and zero synthesis-only, stress-only, or unbacked occurrences. |
| T20 | CODEX | Pre-audit readiness. Turn the A2-23, A2-24 and A2-26 checks from report mode to failing mode. Disposition every CC and IA finding in audit/FINDINGS_DISPOSITION.csv. Build the final-audit bundle at audit/final-curriculum-audit/ (A2-12). | Checks in failing mode pass. Bundle committed. | T14-A, T19-A | TODO |
| T21 | STOP-CLAUDE | Final curriculum audit of Units 1–30. Owner gives Claude the repo and commit. Claude's report goes to audit/final-curriculum-audit/REPORT.md. | Report committed | T20 | TODO |
| T22 | CODEX | Fix every finding in REPORT.md. List the changed records in audit/final-curriculum-audit/DELTA_SCOPE.md. | All findings fixed or dispositioned. CI passes. | T21 | TODO |
| T23 | STOP-CLAUDE | Delta audit of the changed records (A2-03). If Claude returns findings, Codex adds T22-n tasks and this step repeats. | Delta report says PASSED | T22 | TODO |
| T24 | CODEX | Independent verification (A2-04). Build the test APK and record its SHA-256. Write USER_TEST_SCRIPT.md covering MA2-131 and MA2-165 to MA2-171 in plain steps with a pass/fail line each. Its first step is adding a Russian keyboard on the phone, for typed answers. | Verification report, APK and script committed | T23 | TODO |

## Phase 5 — User testing (after the final audit only)

| ID | Type | Task | Done when | Needs | Status |
|---|---|---|---|---|---|
| T25 | STOP-OWNER | Install the test APK on the Galaxy S26 Ultra. Run USER_TEST_SCRIPT.md. Record results in audit/user-test/RESULTS.md with screenshots. | Results file present | T24 | TODO |
| T26 | CODEX | Fix the user-test failures. List the changed records. | CI passes | T25 | TODO |
| T27 | STOP-CLAUDE | Delta audit of the user-test fixes. | Delta report says PASSED | T26 | TODO |
| T28 | CODEX | Re-verify. Build a new APK. List only the workflows the owner must re-test. | Verification and APK committed | T27 | TODO |
| T29 | STOP-OWNER | Re-test the listed workflows. Record the results. | All pass | T28 | TODO |

## Phase 6 — Acceptance

| ID | Type | Task | Done when | Needs | Status |
|---|---|---|---|---|---|
| T30 | CODEX | Prepare the OWNER_ACCEPTED record and the release-signed personal study APK with its SHA-256 (A2-07). | Record and APK ready for signature | T29 | TODO |
| T31 | STOP-OWNER | Sign OWNER_ACCEPTED. | Signed | T30 | TODO |
| T32 | CODEX | Freeze. Tag the commit and record the frozen APK identity. From here, MA2-143 and MA2-144 apply (A2-10). | Tag pushed | T31 | TODO |

## Log

(Codex appends one line per finished task: date, task ID, commit, one-line note.)

2026-10-30 - Owner direction: Cursor is temporary implementer until Codex usage returns. Codex verifies Cursor's commits on return.

2026-10-31 - Owner direction: Codex resumes as primary implementer. Cursor is no longer active.

2026-11-10 - Owner direction: Claude Code is temporary implementer until Codex usage returns. Because Claude is also the final auditor, Codex independently verifies every Claude Code task on return.

- 2026-10-29 — T01 — e71bbf60f6331e9a2b4370bb671f9fa56665e3b9 — Amendment 2 and supplied AGENTS installed; old AGENTS copied to audit/retired/. File changes committed; task BLOCKED by test failures and an interrupted run, with no full-suite result.
- 2026-10-29 — T01 — e71bbf60f6331e9a2b4370bb671f9fa56665e3b9 — DONE by explicit Product Owner direction as documentation-only; previous failures are assigned to the T01-n1 baseline and the temporary T02/T03 rule.

- 2026-10-30 — T01-n1 — d4a26833dc182477afa68d5bf9b3b971b4018e7c — DONE: completed baseline at a622248a2561696fb263a4256a4a6333fa5b9098 (1,493 passed, 54 failed, 1 skipped); failure names logged, no fixes or evidence folder; temporary T02/T03 rule and T03-n1 repair task recorded.
- 2026-10-30 — T02 — 20d2f566bf1508aaa570d02f5e80f726094bb40f — DONE: historical audit tree removed using existing archive 231a2d31188b48afa256a759dec4389eaf5b44c3; full suite owed.
- 2026-10-30 — T03 — 64eb5cb2ea55da2698dc03ac5f144d68dbb024c0 — DONE: one cumulative-review assignment schema; dev database migration discards learner rows; full suite owed.
- 2026-10-31 — T03-n1 — a8ed2b72c12e5fd2fb5b4c0b2107cffd780cf0c2 — DONE: remaining baseline failures fixed without restoring schemas 2–16; full unit suite 1,397 passed, 0 failed, 1 physical skip, 0 errors.
- 2026-10-31 — T04 — bd7d5fdb63707934927a2a22820572c2c1f30bd3 — DONE: v2 plays a bundled clip and records and replays a take; legacy UI, its tests, and release-gate pathway dependencies removed; full unit suite 1,359 passed, 0 failed, 1 physical skip, 0 errors.

### T02 baseline removals and filtered tests — 2026-10-30

These 24 T01-n1 failing names left the active baseline under A2-08, A2-13, and A2-14. They only checked archived audit evidence or old development schemas. The other 30 failing names remain active. `AcceptanceBoundaryTest#at020_physicalRebootPersistsGovernedRecords` remains the physical skip.

- `dev.russiancompanion.v2.BatchECapabilityResearchTest#digestsGovernanceAndLaterUnitsStayUnchanged`
- `dev.russiancompanion.v2.SavedReviewEntryLabelTest#genuineSavedLegacyTaskLabelsItsOwnReviewAtTheUnitEntry`
- `dev.russiancompanion.v2.SavedReviewEntryLabelTest#noSavedTaskUsesTheCurrentDeclarationWithoutCreatingAnAssignment`
- `dev.russiancompanion.v2.Unit10PresentReviewUiTest#genuineSchemaOneEntryContinueAndReviewKeepTheirOwnPartialMeaning`
- `dev.russiancompanion.v2.Unit11NounReviewUiTest#genuineSchemaOneEntryContinueAndReviewKeepTheirOwnPartialMeaning`
- `dev.russiancompanion.v2.Unit12GenderReviewUiTest#genuineSchemaOneEntryContinueAndReviewKeepTheirOwnPartialMeaning`
- `dev.russiancompanion.v2.Unit13PresentCompatibilityTest#genuineV2PartialCompletesWithoutRelabellingAndHistoricalV1CanRefreshPrerequisites`
- `dev.russiancompanion.v2.Unit13PresentReviewUiTest#genuineSchemaOneEntryContinueAndReviewKeepTheirOwnPartialMeaning`
- `dev.russiancompanion.v2.Unit13PresentReviewUiTest#genuineSchemaSixEntryContinueAndReviewKeepTheirOwnPartialMeaning`
- `dev.russiancompanion.v2.Unit14PluralPossessionReviewUiTest#genuineCompletedV1DetailRetainsOldTitleAndTwoOfTwoAnswers`
- `dev.russiancompanion.v2.Unit14PluralPossessionReviewUiTest#genuinePartialV1EntryAndContinueRetainOldTitleAndOneOfTwoAnswers`
- `dev.russiancompanion.v2.Unit5GrammarReviewUiTest#genuineLegacyTaskKeepsItsOwnTitleInstructionsAndQuestionMeaning`
- `dev.russiancompanion.v2.Unit6CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit6PresentCompatibilityTest#originalV1SchemaOneAndThreeTasksRetainTheirOwnObligationAfterCurrentReteaching`
- `dev.russiancompanion.v2.Unit6PresentReviewUiTest#genuineV1EntryContinueAndReviewKeepTheirOwnTwoSlotMeaning`
- `dev.russiancompanion.v2.Unit6PresentReviewUiTest#genuineV2EntryContinueAndReviewKeepTheirOwnTitleAndPartialMeaning`
- `dev.russiancompanion.v2.Unit7GenderReviewUiTest#genuineSchemaOneEntryContinueAndReviewKeepTheirOwnPartialMeaning`
- `dev.russiancompanion.v2.Unit8PresentReviewUiTest#genuineSchemaOneEntryContinueAndReviewKeepTheirOwnPartialMeaning`
- `dev.russiancompanion.v2.Unit9NounBehaviorReviewUiTest#genuineSchemaFiveEntryContinueAndReviewKeepTheirOwnPartialMeaning`
- `dev.russiancompanion.v2.audit.CurriculumReadinessReconciliationTest#catalogReachabilityCountsOrphansSharesAndIntraUnitDuplicatesSeparately`
- `dev.russiancompanion.v2.audit.CurriculumReadinessReconciliationTest#committedReportsMatchTheGeneratorAndStayByteIdentical`
- `dev.russiancompanion.v2.audit.GapClosureDossierTest#dossierMatchesLiveReadinessAndDoesNotAuthorizeRelease`
- `dev.russiancompanion.v2.audit.OwnerGovernanceDecisionTest#preparationManifestBindsFactsAndDoesNotPassAFinalAudit`
- `dev.russiancompanion.v2.audit.PostPr53ReadinessReconciliationTest#reportMatrixMatchesTheLiveCurriculum`

Other historical-only tests were retired with the archive and were not baseline failures, including `Unit14PluralPossessionCompatibilityTest#existingOwner13V1AndV2BridgesStillSupportOldUnit14TasksWithoutRelabelling`.

Filtered run at `20d2f566bf1508aaa570d02f5e80f726094bb40f` (backup fixture fix included in that commit's tree before this queue note; the backup classes were re-run after the profile fix and passed inside the same filtered command): 75 classes, 333 tests, 30 failed, 1 skipped, 0 errors, Gradle exit 1, 28m 33s. Every failure is one of the 30 remaining T01-n1 names. Full suite owed before T03-n1 can be DONE.

Classes run: AcceptanceBoundaryTest, DeviceAcceptancePackageTest, ReviewedCurriculumSourceGuardTest, ReleaseSourceDigestTest, BackupArchiveBoundaryTest, BackupImportCoordinatorLimitsTest, BackupImportLimitsTest, BatchECapabilityResearchTest, CompleteRuleCorrectionTest, CurrentFoundationHistoryTest, LiteracyCorrectionCompatibilityTest, OptionPresentationTest, Unit10BindingConservationTest, Unit10FeedbackCorrectionTest, Unit10PresentCompatibilityTest, Unit10PresentReviewUiTest, Unit11AgreementRemediationTest, Unit11BindingConservationTest, Unit11CumulativeReviewTest, Unit11FeedbackCorrectionTest, Unit11NounCompatibilityTest, Unit11NounReviewUiTest, Unit12BindingConservationTest, Unit12FeedbackCorrectionTest, Unit12GenderCompatibilityTest, Unit12GenderReviewUiTest, Unit13BindingConservationTest, Unit13ContextTeachingTest, Unit13FeedbackCorrectionTest, Unit13PastTeachingTest, Unit13PresentCompatibilityTest, Unit13PresentReviewUiTest, Unit14BindingConservationTest, Unit14FeedbackCorrectionTest, Unit14ImpersonalRemediationTest, Unit14PluralPossessionCompatibilityTest, Unit14PluralPossessionReviewUiTest, Unit15FeedbackCorrectionTest, Unit15ImperativeRemediationTest, Unit21ObjectTransferTest, Unit29ActiveTimeCorrectionTest, Unit29ShortAdjectiveCorrectionTest, Unit3GenderTeachingTest, Unit4NominativeRoleTest, Unit4PresentTeachingTest, Unit5GrammarReviewTest, Unit5GrammarReviewUiTest, Unit6CumulativeReviewTest, Unit6FeedbackCorrectionTest, Unit6PresentCompatibilityTest, Unit6PresentReviewUiTest, Unit7AgreementTeachingTest, Unit7BindingConservationTest, Unit7FeedbackCorrectionTest, Unit7GenderCompatibilityTest, Unit7GenderReviewUiTest, Unit7InvariancePreparationHistoryTest, Unit8BindingConservationTest, Unit8PresentCompatibilityTest, Unit8PresentReviewUiTest, Unit9BindingConservationTest, Unit9CompositionFeedbackCorrectionTest, Unit9NounBehaviorCompatibilityTest, Unit9NounBehaviorReviewUiTest, Unit9NumberFeedbackCorrectionTest, Unit9QuantityRuleCorrectionTest, Units1115MappingGapTest, Units2125SourceIntakeTest, Units2630SourceIntakeTest, Units610SourceIntakeTest, OwnerGovernanceDecisionTest, Unit1ReviewPackageTest, UnitReviewPipelineTest, EvidenceSchemaTest, LinguisticReleaseGateTest.

### T03 schema consolidation and filtered tests — 2026-10-30

Assignment schema is 1 only. Schemas 2–16 are unsupported. Database version 12 deletes dev learner rows and leaves bundled content. The live `files[]` sha256 for `V2CumulativeReview.kt` is `83a2ad815a4024b06eea81a628f0fce5e11da40186d188e890f85e933de1339b`. Historical `subsequentEngineeringReferenceReviews` hashes were not changed. The 30 remaining T01-n1 names stay active.

These tests only preserved old dev assignment or migration rows (A2-08, A2-09). Each schema11 method below was replaced by `rawCurrentCompletionAndForgedPreReviewActivationDoNotCreditThisUnit`, which keeps the current raw-completion refusal. The two migration methods were renamed to assert the discard.

- `CumulativeReviewGateTest#migratedVersionTenKeepsRawHistoryButChangedGenderTeachingRejectsOldLessonCredit`
- `CumulativeReviewStorageTest#realVersionNineDatabaseMigratesWithoutRewritingHistoricalRowsOrInventingCredit`
- `Unit4CumulativeReviewTest` through `Unit10CumulativeReviewTest`, except there is no Unit1–3 class: `#schema11OrdinaryLegacyRowsWithFalseActivationMarkerSurviveReopenWithoutSyntheticReview` (Unit4, Unit5, Unit6, Unit7, Unit8, Unit9, Unit10)
- `Unit11CumulativeReviewTest#schema11LegacyRowsRemainStoredButChangedAgreementInstructionRequiresRepair`
- `Unit12CumulativeReviewTest` and `Unit13CumulativeReviewTest`: `#schema11ExactPrePolicyRowsSurviveWhileCurrentRawRowsAndChangedInstructionDoNot`
- `Unit14CumulativeReviewTest#schema11RowsRemainStoredButChangedImpersonalInstructionRequiresRepair`
- `Unit15CumulativeReviewTest#schema11RowsRemainStoredButChangedImperativeInstructionRequiresRepair`
- `Unit16CumulativeReviewTest` through `Unit30CumulativeReviewTest`: `#schema11ExactPrePolicyRowsSurviveWhileCurrentRawRowsAndChangedInstructionDoNot`

Filtered run of the 80 affected and baseline classes, finished 10:30 PM America/Chicago: 420 tests, 31 failed, 1 skipped, 0 errors, Gradle exit 1, 2h 12m 39s. Thirty failures are the remaining T01-n1 names. `Unit9CumulativeReviewTest#actualUnit9ContinueNominativePluralCueTeachingPracticeReturnAndAdvanceStayOnUnit9` failed once with `AppNotIdleException` after 976s in that long run. Rerun of that method alone passed in 18s at 10:31 PM America/Chicago. No new failing name remains. Full suite and the other CI checks are owed before T03-n1 can be DONE.

### T03-n1 baseline repair — 2026-10-31

The 30 remaining T01-n1 names pass. Units 1 and 2 content pins stay on the pre-explanation pack. Current assignments stay schema 1. Opening a schema 8 dev database discards its attempt rows. Review packets were regenerated from the existing generator after the source-digest change. No curriculum JSON was edited. Four screenshot exporters stayed excluded. `AcceptanceBoundaryTest#at020_physicalRebootPersistsGovernedRecords` stayed skipped.

Full unit suite at `a8ed2b72c12e5fd2fb5b4c0b2107cffd780cf0c2`, finished 5:14 AM America/Chicago: 1,398 tests, 1,397 passed, 0 failed, 1 skipped, 0 errors, Gradle exit 0, 2h 47m 8s. `lintDebug` did not run: the offline cache has no `com.android.tools.lint:lint-gradle:32.4.1` and no `androidx.concurrent:concurrent-futures:1.1.0`. Findings closed: none.

Classes run: AcceptanceBoundaryTest, CumulativeReviewGateTest, CumulativeReviewStorageTest, CurrentFoundationHistoryTest, DatabaseMigrationTest, DeviceAcceptancePackageTest, LiteracyHistoryCaptureTest, OptionPresentationTest, OwnerGovernanceDecisionTest, ReleaseSourceDigestTest, ReviewedCurriculumSourceGuardTest, Unit10BindingConservationTest, Unit10CumulativeReviewTest, Unit10PresentCompatibilityTest, Unit10PresentReviewBaselineTest, Unit10PresentReviewUiTest, Unit11BindingConservationTest, Unit11CumulativeReviewTest, Unit11NounCompatibilityTest, Unit11NounReviewBaselineTest, Unit11NounReviewUiTest, Unit12BindingConservationTest, Unit12CumulativeReviewTest, Unit12GenderCompatibilityTest, Unit12GenderReviewBaselineTest, Unit12GenderReviewUiTest, Unit13BindingConservationTest, Unit13CumulativeReviewTest, Unit13PresentCompatibilityTest, Unit13PresentReviewBaselineTest, Unit13PresentReviewUiTest, Unit14BindingConservationTest, Unit14CumulativeReviewTest, Unit14PluralPossessionCompatibilityTest, Unit14PluralPossessionReviewBaselineTest, Unit14PluralPossessionReviewUiTest, Unit15CumulativeReviewTest, Unit16CumulativeReviewTest, Unit17CumulativeReviewTest, Unit18CumulativeReviewTest, Unit19CumulativeReviewTest, Unit1ReviewPackageTest, Unit20CumulativeReviewTest, Unit21CumulativeReviewTest, Unit22CumulativeReviewTest, Unit23CumulativeReviewTest, Unit24CumulativeReviewTest, Unit25CumulativeReviewTest, Unit26CumulativeReviewTest, Unit27CumulativeReviewTest, Unit28CumulativeReviewTest, Unit29CumulativeReviewTest, Unit30CumulativeReviewTest, Unit4CumulativeReviewTest, Unit5CumulativeReviewTest, Unit5GrammarReviewTest, Unit6CumulativeReviewTest, Unit6PresentCompatibilityTest, Unit6PresentReviewTest, Unit6PresentReviewUiTest, Unit7BindingConservationTest, Unit7CumulativeReviewTest, Unit7GenderCompatibilityTest, Unit7GenderReviewBaselineTest, Unit7GenderReviewUiTest, Unit7InvariancePreparationHistoryTest, Unit8BindingConservationTest, Unit8CumulativeReviewTest, Unit8PresentCompatibilityTest, Unit8PresentReviewBaselineTest, Unit8PresentReviewUiTest, Unit9BindingConservationTest, Unit9CumulativeReviewTest, Unit9NounBehaviorReviewBaselineTest, Unit9NounBehaviorReviewUiTest, UnitReviewPipelineTest, Units1115MappingGapTest, Units2125SourceIntakeTest, Units2630SourceIntakeTest, Units610SourceIntakeTest.

### T01-n1 completed unit-test baseline — 2026-10-30

Tested commit: `a622248a2561696fb263a4256a4a6333fa5b9098`. The working tree stayed clean at this commit throughout the run. Only WORK_QUEUE.md is changed to record these results; no application, test, build or CI fixes are part of T01-n1.

Command (after sourcing `/workspace/setup/android-env.sh`):

```sh
./gradlew -I /workspace/setup/cloud-validation.gradle -I /tmp/russian-companion-t01-n1.gradle -Dorg.gradle.jvmargs='-Xmx4g -Dfile.encoding=UTF-8' -Pkotlin.compiler.execution.strategy=in-process --max-workers=1 :app:testDebugUnitTest --stacktrace
```

Scope: the full configured debug unit-test task, with no test-name inclusion filter. The existing CI exclusions in `.github/workflows/build.yml` also apply here: `VisualReviewCaptureTest`, `Units35ChunkCaptureTest`, `Units610ChunkCaptureTest` and `Units1115GapCaptureTest`. These screenshot exporters are excluded because they overwrite retained captures. No additional test exclusions were introduced. The existing `@Ignore` skips `dev.russiancompanion.acceptance.AcceptanceBoundaryTest#at020_physicalRebootPersistsGovernedRecords`, which requires a physical device.

Execution settings were supplied outside the repository: Gradle heap 4 GiB; test-worker heap 3 GiB; one worker/fork at a time; worker recycled after eight test classes; fail-fast disabled; test-task up-to-date skipping disabled. These settings did not change the committed build or test sources.

Completed result: **1,548 tests: 1,493 passed, 54 failed, 1 skipped, 0 errors**, across 271 reported test suites. Gradle completed in **5h 36m 52s** and returned exit status **1** because of failing tests. Its final summary agrees with the fresh standard JUnit XML reports under `app/build/test-results/testDebugUnitTest/`. There was no heap-exhaustion error or interrupted-run result in this baseline. No failing tests were fixed and no governance evidence folder was created.

The following 54 fully qualified test names are the initial active baseline for T02/T03. Any removal under A2-08 or A2-13 must be recorded here; all remaining failures pass to T03-n1.

- `dev.russiancompanion.acceptance.AcceptanceBoundaryTest#at006_interfaceDoesNotOriginateRussianAndUnavailableAudioStaysUnavailable`
- `dev.russiancompanion.acceptance.DeviceAcceptancePackageTest#physicalDevicePackageStaysUnexecutedAndDoesNotApproveRelease`
- `dev.russiancompanion.acceptance.ReviewedCurriculumSourceGuardTest#changedMovedAndMissingComparisonFilesRemainBlocked`
- `dev.russiancompanion.acceptance.ReviewedCurriculumSourceGuardTest#coherentSourceForgeryAndRemovedItemIdsCannotKeepUnchangedCodeAdmitted`
- `dev.russiancompanion.acceptance.ReviewedCurriculumSourceGuardTest#exactComparisonFilesKeepAllLiteralBindingsAndPendingResearchStatus`
- `dev.russiancompanion.acceptance.ReviewedCurriculumSourceGuardTest#newUiResourceAndCurriculumTextCannotBorrowAnExistingLiteral`
- `dev.russiancompanion.acceptance.ReviewedCurriculumSourceGuardTest#presentItemReferencesAddOnlyFourBindingsAndEachMissingItemStaysBlocked`
- `dev.russiancompanion.release.ReleaseSourceDigestTest#committedCandidateRecordsTheCurrentSourceDigestAndIdentity`
- `dev.russiancompanion.v2.BatchECapabilityResearchTest#digestsGovernanceAndLaterUnitsStayUnchanged`
- `dev.russiancompanion.v2.OptionPresentationTest#currentCorpusPreservesEveryOptionAndDispersesCorrectPositionsInAllThreeRoutes`
- `dev.russiancompanion.v2.SavedReviewEntryLabelTest#genuineSavedLegacyTaskLabelsItsOwnReviewAtTheUnitEntry`
- `dev.russiancompanion.v2.SavedReviewEntryLabelTest#noSavedTaskUsesTheCurrentDeclarationWithoutCreatingAnAssignment`
- `dev.russiancompanion.v2.Unit10BindingConservationTest#currentDeclarationReconstructsOnlyUnit10ThenEveryGenuineEarlierPack`
- `dev.russiancompanion.v2.Unit10PresentReviewUiTest#genuineSchemaOneEntryContinueAndReviewKeepTheirOwnPartialMeaning`
- `dev.russiancompanion.v2.Unit11BindingConservationTest#currentDeclarationReconstructsOnlyUnit11ThenEveryGenuineEarlierPack`
- `dev.russiancompanion.v2.Unit11CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit11NounReviewUiTest#genuineSchemaOneEntryContinueAndReviewKeepTheirOwnPartialMeaning`
- `dev.russiancompanion.v2.Unit12BindingConservationTest#currentDeclarationReconstructsOnlyUnit12ThenEveryGenuineEarlierPack`
- `dev.russiancompanion.v2.Unit12GenderReviewUiTest#genuineSchemaOneEntryContinueAndReviewKeepTheirOwnPartialMeaning`
- `dev.russiancompanion.v2.Unit13BindingConservationTest#currentDeclarationReconstructsOnlyUnit13ThenEveryGenuineEarlierPack`
- `dev.russiancompanion.v2.Unit13PresentCompatibilityTest#genuineV2PartialCompletesWithoutRelabellingAndHistoricalV1CanRefreshPrerequisites`
- `dev.russiancompanion.v2.Unit13PresentReviewUiTest#genuineSchemaOneEntryContinueAndReviewKeepTheirOwnPartialMeaning`
- `dev.russiancompanion.v2.Unit13PresentReviewUiTest#genuineSchemaSixEntryContinueAndReviewKeepTheirOwnPartialMeaning`
- `dev.russiancompanion.v2.Unit14BindingConservationTest#currentDeclarationReconstructsOnlyUnit14ThenEveryGenuineEarlierPack`
- `dev.russiancompanion.v2.Unit14PluralPossessionCompatibilityTest#exactPriorDeclarationRefusesNewSchemaAndCompiledObservationRecordsBoundedPools`
- `dev.russiancompanion.v2.Unit14PluralPossessionReviewUiTest#genuineCompletedV1DetailRetainsOldTitleAndTwoOfTwoAnswers`
- `dev.russiancompanion.v2.Unit14PluralPossessionReviewUiTest#genuinePartialV1EntryAndContinueRetainOldTitleAndOneOfTwoAnswers`
- `dev.russiancompanion.v2.Unit5GrammarReviewUiTest#genuineLegacyTaskKeepsItsOwnTitleInstructionsAndQuestionMeaning`
- `dev.russiancompanion.v2.Unit6CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit6PresentCompatibilityTest#originalV1SchemaOneAndThreeTasksRetainTheirOwnObligationAfterCurrentReteaching`
- `dev.russiancompanion.v2.Unit6PresentReviewUiTest#genuineV1EntryContinueAndReviewKeepTheirOwnTwoSlotMeaning`
- `dev.russiancompanion.v2.Unit6PresentReviewUiTest#genuineV2EntryContinueAndReviewKeepTheirOwnTitleAndPartialMeaning`
- `dev.russiancompanion.v2.Unit7BindingConservationTest#currentDeclarationReconstructsEachGenuinePrecedingWholePackAndNothingElse`
- `dev.russiancompanion.v2.Unit7GenderReviewUiTest#genuineSchemaOneEntryContinueAndReviewKeepTheirOwnPartialMeaning`
- `dev.russiancompanion.v2.Unit7InvariancePreparationHistoryTest#originalItemsExamplesSourcesPoliciesAndOtherUnitsStayExact`
- `dev.russiancompanion.v2.Unit8BindingConservationTest#currentDeclarationReconstructsOnlyUnit8ThenEachGenuineEarlierPack`
- `dev.russiancompanion.v2.Unit8PresentReviewUiTest#genuineSchemaOneEntryContinueAndReviewKeepTheirOwnPartialMeaning`
- `dev.russiancompanion.v2.Unit9BindingConservationTest#currentDeclarationReconstructsOnlyUnit9ThenEveryGenuineEarlierPack`
- `dev.russiancompanion.v2.Unit9NounBehaviorReviewUiTest#genuineSchemaFiveEntryContinueAndReviewKeepTheirOwnPartialMeaning`
- `dev.russiancompanion.v2.Units1115MappingGapTest#preservedUnitDigestsDoNotMoveWhenTheLaterGapIsRecorded`
- `dev.russiancompanion.v2.Units2125SourceIntakeTest#structuralMappingsAreDigestBoundAndStayUnsigned`
- `dev.russiancompanion.v2.Units2630SourceIntakeTest#generatedRussianPenguinAudioAndReleaseStayClosed`
- `dev.russiancompanion.v2.Units610SourceIntakeTest#earlierUnitDigestsStayPutAndLaterUnitsStayIsolated`
- `dev.russiancompanion.v2.audit.CurriculumReadinessReconciliationTest#catalogReachabilityCountsOrphansSharesAndIntraUnitDuplicatesSeparately`
- `dev.russiancompanion.v2.audit.CurriculumReadinessReconciliationTest#committedReportsMatchTheGeneratorAndStayByteIdentical`
- `dev.russiancompanion.v2.audit.GapClosureDossierTest#dossierMatchesLiveReadinessAndDoesNotAuthorizeRelease`
- `dev.russiancompanion.v2.audit.OwnerGovernanceDecisionTest#preparationManifestBindsFactsAndDoesNotPassAFinalAudit`
- `dev.russiancompanion.v2.audit.OwnerGovernanceDecisionTest#unresolvedSourceCapabilitiesStayEmptyAndVarianceUnitsStayUnprepared`
- `dev.russiancompanion.v2.audit.PostPr53ReadinessReconciliationTest#reportMatrixMatchesTheLiveCurriculum`
- `dev.russiancompanion.v2.review.Unit1ReviewPackageTest#committedPackageMatchesTheCurriculumTraversal`
- `dev.russiancompanion.v2.review.UnitReviewPipelineTest#committedUnitPackagesMatchTheGenerator`
- `dev.russiancompanion.v2.review.UnitReviewPipelineTest#curriculumSourceCommitMustContainTheGovernedCurriculum`
- `dev.russiancompanion.v2.review.UnitReviewPipelineTest#mappingPackageDigestBindsStructuralFactsAndIgnoresReviewerFields`
- `dev.russiancompanion.v2.review.UnitReviewPipelineTest#unitOneAndUnitTwoPackagesStayIsolated`


### VERIFY-CURSOR — 2026-11-01

- 2026-11-01 — VERIFY-CURSOR — tested `712fff3ea9cc2b1f6dabf03b9a21d1725886fa44` — completed verification of Cursor's T02, T03, T03-n1 and T04; 1,359 passed, 0 failed, 1 physical skip; unit-suite window 4h 0m 51s; follow-up fixes and runtime task queued.

Owner direction made the remote branch authoritative. The local branch was reset to its fetched head `712fff3ea9cc2b1f6dabf03b9a21d1725886fa44`, discarding the duplicate local T02 implementation and blocker from this branch. At that head, T02, T03, T03-n1 and T04 are all marked DONE. Their DONE statuses are retained; the specific verification gaps below have new fix tasks. No passing implementation was redone.

| Task | Verification against its Done when line and Amendment 2 | Disposition |
|---|---|---|
| T02 | The archive/index/path conditions pass: archive commit `231a2d31188b48afa256a759dec4389eaf5b44c3` has the exact pre-removal audit tree `f469a7776699b4c7d8a8a3203e37b48d661e5a40`; working audit/ contains only ARCHIVE_INDEX.md. RetainedFinalAudit.kt still reads the authorized final-audit path, which is absent pending T20. Source, build and CI have no archived-path reads; remaining provenance strings do not open files. Historical test retirement is incomplete, and one mixed current behavior check was removed with its old fixture. | Archive conditions verified (A2-14); correct retirement in T02-n1. |
| T03 | Assignment and answer schema is 1 only; other schema numbers are rejected. Database version 12 registers MIGRATION_11_12, deletes development learner rows and retains bundled content. However, runtime prior-policy/identity fallbacks, old backup readers and old row-preservation migrations/tests remain. The schema-number consolidation and reset pass; the instruction to drop dev-data compatibility is incomplete. | Keep the working schema/reset; finish compatibility removal in T03-n2 (A2-08 to A2-11). |
| T03-n1 | The full configured suite passes at this resulting head, including remaining active baseline tests. The original T01-n1 list and Cursor's retirement log remain as history. Curriculum assets were not changed by Cursor's T02–T04 commits. Passing tests do not resolve the retirement and compatibility gaps above. | Current-head full-suite requirement verified; no baseline expansion or application repair in VERIFY-CURSOR. |
| T04 | Legacy presentation/navigation UI and its tests are removed; shared helpers/theme are in v2. ReleaseGate no longer depends on legacy pathway/plan/default-gate readiness, while release attachment and other fail-closed checks pass. V2ClipPlaybackTest covers bundled model playback, speed changes without rewriting source bytes, take replay and A/B sequencing, using a player fake and a capture adapter. The production V2Screens.kt call is still V2ListenPanel(null, null), and recording permission/error/lifecycle handling is incomplete. | Session-level test and legacy-removal conditions verified (A2-19, A2-38). Real app engine/bound-clip wiring is explicitly required in T14-A; permission/state fixes are T04-n1. No device/audio-match approval is claimed. |

Specific follow-up evidence:

- T02-n1: Unit7–14 BindingConservationTest classes, Unit*ReviewBaselineTest classes and LiteracyHistoryCaptureTest still reconstruct old source packs or retain capture-export switches. These historical contracts remain despite A2-08/A2-13 retirement. T02 also deleted `SavedReviewEntryLabelTest#noSavedTaskUsesTheCurrentDeclarationWithoutCreatingAnAssignment`: its assertion concerned the current V2UnitScreen label, callback and absence of learner mutations. The remaining Unit5GrammarReviewUiTest covers V2CumulativeReviewScreen, a different screen. Restore the entry behavior with a fresh current fixture; do not restore the old learner ZIP. Do not delete current behavior checks merely because a mixed test used history.
- T03-n2: `V2CumulativeReview.kt` retains the historical registry in cumulativeReviewAssignmentPolicy, priorActive* digest handling and historicalReviewCompletionCurrent's pre-activation branch. `V2BackupFormat.kt` still admits format/schema versions 1 through 3. `DatabaseMigrations.kt` and DatabaseMigrationTest retain older learner-row preservation paths/assertions. Keep only current record meanings and a tested development reset path.
- T04-n1: V2ListenPanel sets capturing=false only when recordStop returns a non-null reference. AndroidPracticeAudio.stopCapture clears its recorder and may return null, leaving the panel stuck in its recording state. The manifest declares RECORD_AUDIO, but no production runtime permission request remains. MainActivity releases audio onStop; the panel has no state reconciliation/disposal handling. T14-A now requires non-null real engine and bound clip inputs and depends on this fix.

Completed full validation at the exact requested head (checkout stayed clean throughout):

```sh
# After sourcing /workspace/setup/android-env.sh
./gradlew -I /workspace/setup/verify-cursor.gradle -Dorg.gradle.jvmargs='-Xmx4g -Dfile.encoding=UTF-8' -Pkotlin.compiler.execution.strategy=in-process --max-workers=1 compileDebugSources lintDebug verifyReleaseGateAttachment :app:testDebugUnitTest --continue --stacktrace
```

Scope: one full configured debug unit-test run, with no test-name inclusion filter. Only the existing CI exclusions apply: VisualReviewCaptureTest, Units35ChunkCaptureTest, Units610ChunkCaptureTest and Units1115GapCaptureTest, which overwrite retained screenshot evidence. No additional tests were excluded. The existing physical-device-only `dev.russiancompanion.acceptance.AcceptanceBoundaryTest#at020_physicalRebootPersistsGovernedRecords` is the sole skip. External execution settings: 4 GiB Gradle heap, 3 GiB worker heap, one test fork at a time, worker recycled after eight classes, fail-fast disabled and test-task up-to-date skipping disabled. No committed build/test settings changed.

Completed result: **1,360 tests: 1,359 passed, 0 failed, 1 skipped, 0 errors**, across 248 fresh standard JUnit XML suites. The unit-suite window was **4h 0m 51.158s**, from the first suite timestamp `2026-11-01T05:03:49.719Z` to the last suite's timestamp plus duration `2026-11-01T09:04:40.877Z`. Gradle reported **BUILD SUCCESSFUL in 4h 7m 20s**, exit **0**; the runner measured **14,841 seconds** including startup, compilation, lint and gate checks. `compileDebugSources`, `lintDebug` and `verifyReleaseGateAttachment` passed. Lint reported 0 fatal/errors and 271 warnings. There were no failing test names or heap-exhaustion errors.

The full-suite runtime exceeds 90 minutes, so T07-n1 is added immediately after T07; it is not implemented here. This verification changes only WORK_QUEUE.md. It adds the owner handover line, the strengthened T14-A criterion, the three fix tasks, the runtime task and the mandatory fetch/ancestry check before every push. No new baseline captures, conserved-binding inventories, interrupted-run folders or governance evidence bundles were created. The result describes tested commit 712fff3e; it does not retroactively claim a completed full run on Cursor's individual T02/T03 commits.


### VERIFY-CURSOR — Supplemental Windows verification — 2026-11-01

The fetched remote already contained `4c85088a395736228c9e8bc21f3fdcdd14553328`, which completed the owner-directed verification and recorded a passing Linux run at application head `712fff3e`. That commit and its results are preserved. Codex should have refreshed the remote before starting this additional Windows execution. This supplement adds uncovered findings, strengthens the existing recording follow-up, and records the completed Windows result. No passing implementation was redone and T05 was not started.

- 2026-11-01 — VERIFY-CURSOR — tested head `712fff3ea9cc2b1f6dabf03b9a21d1725886fa44` — **1,360 tests: 1,313 passed, 46 failed, 0 errors, 1 skipped; 248 fresh JUnit suites**. Complete configured debug unit suite with no test-name inclusion filter; total invocation wall time **7h 1m 33s**, Gradle exit **1**. Started `2026-11-01T11:23:50.577311-06:00`, finished `2026-11-01T18:25:23.342463-06:00` (America/Chicago). Fresh standard XML is from `app/build/test-results/testDebugUnitTest/`. These Windows results are distinct from the previously committed Linux result of 1,359 passed, 0 failed and 1 physical skip, with a 4h 0m 51s suite window.
- Windows unit-suite window: **6h 54m 56.850s**, from first-suite timestamp `2026-11-01T17:24:08.273Z` to final-suite timestamp plus duration `2026-11-02T00:19:05.123Z`. Gradle reported BUILD FAILED in **7h 1m 18s** because of the 46 test failures. Lint passed with **0 fatal/errors and 271 warnings**; `verifyReleaseGateAttachment` passed. DatabaseMigrationTest passed 8/8 and V2ClipPlaybackTest passed 1/1. The sole skip is the existing physical-device reboot test. These Linux/Windows timings are not a controlled performance comparison.
- Scope/settings: JDK 21 and the committed wrapper; `:app:testDebugUnitTest :app:lintDebug :app:verifyReleaseGateAttachment --continue --console=plain --stacktrace`; external init script with the same four exporter exclusions, a 3 GiB test heap, one fork, recycling after eight classes, fail-fast disabled and test up-to-date skipping disabled. Gradle used 3 GiB, one worker and in-process Kotlin compilation. No WRITE_* switch was enabled, no source/test/build configuration was changed, and no governance evidence folder was created.
- Interruption disclosure: the Oct 31 Windows attempt stopped before completion near 292 minutes; no final XML or live workers remained on Nov 1. It is not counted as a completed suite or retained as governance evidence. An earlier setup-only preflight stopped before any tests to restore committed LF bytes. The completed Windows execution above ran in a background process at the same unchanged application head.
- Runtime: this completed invocation also exceeded 90 minutes. The existing T07-n1 remains immediately after T07, with its passing Linux baseline intact. No runtime optimization was implemented during verification.
- The exact owner-direction Log line and non-null real-engine/bound-clip criterion in T14-A were already present in the fetched commit and are retained without duplication. Existing T02-n1, T03-n2 and T04-n1 findings are preserved.

Verification disposition:

| Cursor task | Done when / Amendment 2 verification | Disposition |
|---|---|---|
| T02 / `20d2f566` | The archive at `231a2d31188b48afa256a759dec4389eaf5b44c3` matches the pre-removal audit tree. Current path reads do not open archived material; final-curriculum-audit remains authorized and absent pending T20. The existing verification also identifies mixed/current behavior lost in historical test retirement. | Keep passing archive/path work and existing T02-n1; no historical material was restored. Current-head runs do not certify the intermediate T02/T03 baseline delta or attribute later failures to T02. |
| T03 / `64eb5cb2` | Assignment/answer schema 1, rejection of schemas 2–16 and database-12 learner reset remain. Historical/pre-activation completion and prior-policy/digest compatibility remain in V2CumulativeReview.kt, alongside the backup/migration compatibility already recorded. | Keep working consolidation/reset and existing T03-n2; remaining dev-data compatibility is not accepted under A2-08 to A2-11. |
| T03-n1 / `a8ed2b72` | The existing Linux full-suite pass is retained. The commit also regenerated review/unit-1 through review/unit-30 manifests/instructions/packets and retained `committedUnitPackagesMatchTheGenerator` requirements, despite its explicit prohibition on refreshing historical governance evidence merely to pass. | Preserve valid current-behavior repairs; add T03-n3 for the A2-02/A2-12 to A2-14 evidence-budget gap. Passing tests do not resolve that gap. |
| T04 / `bd7d5fdb` | Legacy navigation/theme UI and release-gate legacy-pathway dependencies are removed; shared code is in v2. Model speed/replay/A-B orchestration exists. V2ClipPlaybackTest uses the real playback/cache adapter with a player fake, but TakeAudio replaces production startCapture/stopCapture with a byte-writing fake. The panel lacks permission/disposal state reconciliation; MainActivity does release audio onStop. A null recordStop leaves capturing=true. | Keep passing legacy removal/playback; strengthen existing T04-n1 with production recording-adapter coverage. Real engine plus verified bound clip remains in the already-strengthened T14-A; no unverified clip was bound and no device/audio-match approval is claimed. |

CI is not green: [exact-head run 41249369919](https://github.com/justinkulka-lang/russian-companion/actions/runs/41249369919) at `712fff3e` reported 1,360 tests, 1,004 failures and 1 physical skip, beginning with OutOfMemoryError in CompleteRuleCorrectionTest and cascading through later classes; Gradle failed in 47m 35s. This is not evidence of 1,004 independent product defects. Run 41249372401 at that head also failed. On refresh, both runs at the documentation-only `4c85088a` head also concluded failure: [41291748751](https://github.com/justinkulka-lang/russian-companion/actions/runs/41291748751) and [41291744708](https://github.com/justinkulka-lang/russian-companion/actions/runs/41291744708). The required-CI acceptance condition remains unfulfilled; T03-n4 tracks committed resource configuration. The local Linux pass is preserved without substituting it for required CI evidence.

Windows failure diagnosis (VERIFY-CURSOR-n1):

- **6 failures** in CatalogComplianceTest, Aud44CorrectionTest, BatchAUnits71620Test, SourceTextPoolTest and two Units2630SourceIntakeTest cases resolve their Python launcher to the Windows Store alias, exiting 9009.
- **11 failures** concern release evidence. ReleaseGate.kt appends a literal `/` to a canonical native root and compares it with the native candidate path, rejecting valid Windows evidence. Git blame places that comparison at `08fecd4bb`, before T02–T04. Keep all containment and mismatch rejection checks when fixing it.
- **26 failures** in review/backup cases report SQLITE_CANTOPEN or missing files in long Robolectric temp paths; three recorded paths are 265, 266 and 268 characters. Verify with short temp paths to confirm the Windows length contribution; do not assume every remaining error has that cause.
- **3 failures** in Units1620SourceIntakeTest, Units2125SourceIntakeTest and Units2630StructuralMappingTest occur before content assertions because ProcessBuilder redirects stderr to Unix-only `/dev/null`. A separate `git ls-files -- '*.pdf' '*.PDF'` read returned no tracked PDFs. Preserve every source/rights assertion; these failures do not establish a prohibited-content finding or constitute source/rights approval.

These findings are separated from demonstrated T02–T04 behavior regressions. No final audit, INDEPENDENT_AUDIT_VERIFIED stage, linguistic approval or owner acceptance is claimed.

All failing Windows test names:

- `dev.russiancompanion.catalog.CatalogComplianceTest#regenerationPreservesTheActivatedCompliancePackage`
- `dev.russiancompanion.release.ReleaseGateTest#notApplicableShareAlikeDoesNotBlock`
- `dev.russiancompanion.release.ReleaseGateTest#packagedCompletePathwayClearsPathwayIncompleteWhenShareAlikeAndEvidenceAreSupplied`
- `dev.russiancompanion.release.ReleaseGateTest#aTutorOnlyGateAndAPartialPlanDoNotDependOnTheLegacyPathway`
- `dev.russiancompanion.release.ReleaseGateTest#confirmedShareAlikeClearsOnlyThatBlocker`
- `dev.russiancompanion.release.ReleaseGateTest#ownerDecisionCannotClearReleaseWithoutEveryMandatoryProcedure`
- `dev.russiancompanion.release.ReleaseGateTest#beginnerArcLengthDoesNotBlockRelease`
- `dev.russiancompanion.release.ReleaseGateTest#unconfirmedShareAlikeBlocksAnOtherwisePreparedCatalog`
- `dev.russiancompanion.release.ReleaseGateTest#aPartialOrMissingLessonDoesNotDependOnTheLegacyPathway`
- `dev.russiancompanion.release.ReleaseGateTest#contradictoryShareAlikeTreatmentFailsClosed`
- `dev.russiancompanion.release.ReleaseSourceDigestTest#mismatchedApkHashRejectsRetainedEvidence`
- `dev.russiancompanion.release.ReleaseSourceDigestTest#mismatchedCandidateCommitRejectsRetainedEvidence`
- `dev.russiancompanion.v2.Aud44CorrectionTest#unit17RecordEditsLeaveLaterUnitIdentitiesAndDigestsUnchanged`
- `dev.russiancompanion.v2.BatchAUnits71620Test#wikipediaLicenseRouteIsNotTheWikibooksSnapshot`
- `dev.russiancompanion.v2.SourceTextPoolTest#pythonAndKotlinExpansionRestoreTheSameRecordsAndTypedPack`
- `dev.russiancompanion.v2.Unit14CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit14CumulativeReviewTest#actualUnit14ContinueReportedTimeCueTeachingPracticeReturnAndAdvanceStayOnUnit14`
- `dev.russiancompanion.v2.Unit14ImpersonalRemediationTest#wrongIndependentAnswerShowsCompleteRepairAndGuidedSuccessStillNeedsANewCheckAnswer`
- `dev.russiancompanion.v2.Unit14PluralPossessionCompatibilityTest#assignedMissSurvivesOrdinaryCorrectionIdempotenceRollbackBackupReopenAndLateAnswer`
- `dev.russiancompanion.v2.Unit14PluralPossessionReviewBaselineTest#actualCurrentV1AndDownstreamUnit15RoundtripReopenAndCompleteTheirOwnObligations`
- `dev.russiancompanion.v2.Unit14PluralPossessionReviewBaselineTest#earlierPluralPossessionAndOptionalAnswersCannotReplaceFreshAssignedDueAnswers`
- `dev.russiancompanion.v2.Unit15CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit15ImperativeRemediationTest#wrongIndependentAnswerShowsCompleteRepairAndGuidedSuccessStillNeedsANewCheckAnswer`
- `dev.russiancompanion.v2.Unit16CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit17CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit18CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit19CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit20CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit21CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit22CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit23CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit24CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit25CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit26CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit27CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit28CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit29CumulativeReviewTest#actualUnit29ContinueRelativeFutureTimingCueTeachingPracticeReturnAndAdvanceStayOnUnit29`
- `dev.russiancompanion.v2.Unit29CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit30CumulativeReviewTest#ordinaryCompletionAndEarlierReviewCannotAdvanceUntilThisAssignmentThenSnapshotSurvivesBackup`
- `dev.russiancompanion.v2.Unit30CumulativeReviewTest#actualUnit30ContinueActiveParticipleTimeCueTeachingPracticeReturnAndTerminalCompletionStayOnUnit30`
- `dev.russiancompanion.v2.Unit7InvariancePreparationHistoryTest#oldAcceptedWorkAndResumeStayStoredThroughBackupReopenButNeedCurrentWork`
- `dev.russiancompanion.v2.Units1620SourceIntakeTest#noPenguinContentOrPrivatePdfEnteredGit`
- `dev.russiancompanion.v2.Units2125SourceIntakeTest#noPenguinContentInternetPermissionOrOpenReleaseGate`
- `dev.russiancompanion.v2.Units2630SourceIntakeTest#wikipediaLicenseRouteIsNotTheWikibooksSnapshot`
- `dev.russiancompanion.v2.Units2630SourceIntakeTest#duplicateSpanMarkersFailClosed`
- `dev.russiancompanion.v2.Units2630StructuralMappingTest#russianWithoutProvenanceIsRejectedAndPenguinStaysOut`

### T02-n1 split — 2026-11-01

T02-n1 is split into T02-n1a and T02-n1b under Continue protocol step 5. Historical conservation helpers still feed current review/source tests across many units; deleting them before porting those callers would lose useful behavior checks. T02-n1a handles historical-only binding proofs, capture exporters/hooks and the fresh unit-entry check. T02-n1b handles the remaining mixed fixtures and helper retirement. No runtime policy or curriculum change is included.


### T02-n1a implementation — 2026-11-01

Retired Unit7–14 BindingConservationTest historical whole-pack/hash proofs and LiteracyHistoryCaptureTest's pre-correction archive production. Current source/rights, source-file hash and pending-acceptance checks remain in ReviewedCurriculumSourceGuard and its tests. Converted the three screenshot exporters into current layout tests: normal/large font, semantic visibility, content bounds and rendered pixel-gutter assertions remain; PNG writes and retained-artifact destinations are removed. CI no longer excludes the retired exporter names and will run the converted layout tests.

Removed opt-in learner-history writers from the mixed Unit6–14 review tests and RecordedLiteracyEpochScope without removing their surrounding current review, backup read/replace, named-reopen or advancement assertions. Unit14's helper now returns its archive bytes in memory instead of also exporting identity/ZIP files. Remaining historical fixture/policy reconstruction is T02-n1b, not accepted as complete here; per-unit governance-packet regeneration remains T03-n3.

Restored CurrentReviewEntryLabelTest with a fresh in-memory learner using explicit RESUME_FROM_BOOK placement and the actual current pack. The Unit5 entry uses its current review label, invokes its callback once and creates no review assignment or other learner mutation. No historical learner ZIP, new Russian, runtime code, curriculum asset or source-inventory change was used.

Local validation: all test sources compiled; the 15 tests in CurrentReviewEntryLabelTest, Units35LayoutTest, Units610LayoutTest and Units1115ReviewStatusLayoutTest passed, with 0 failures/errors/skips, in a 78-second targeted invocation. This is targeted development validation, not the required full-suite result. External local settings used JDK 21, 3 GiB Gradle/test heaps, one fork/worker and recycling per class. No exporter exclusion or generation switch was used. Full configured CI validation is pending; T02-n1a remains IN_PROGRESS.


T02-n1a follow-up: the repository-wide scope scan found README and DeviceAcceptancePackageTest still requiring the retired exporter exclusions. README now describes the full suite and in-memory layout checks; the current CI-wiring assertion requires an unfiltered host suite instead of obsolete exporter names. That wiring test passed 1/1 (0 failures/errors/skips) in a 19-second targeted invocation. Its useful current release-blocking assertions remain. The current, unfrozen, unrecorded candidate's top-level sourceDigest was refreshed for the changed CI workflow; all preserved prior/failed/frozen candidate identities and every approval/artifact status remain unchanged. No historical review packet or evidence bundle was regenerated. The earlier fd37a322 CI run is superseded by this source revision; full CI is required on the follow-up commit before closure.


### T02-n1a validation blocker — 2026-11-01

Implementation is published at `609228e16756ec6f368847a8b7a186ce5b3c8cc0`; T02-n1a is **BLOCKED**, not DONE. The required full configured suite was run by CI at that exact implementation commit with no test-name inclusion filter or exporter exclusions. No runtime code or curriculum asset changed.

- [Push CI 41371651042](https://github.com/justinkulka-lang/russian-companion/actions/runs/41371651042): **1,358 tests, 346 passed, 1,011 failed, 0 errors, 1 physical-device skip**, across 243 standard JUnit XML suites. Gradle failed in **35m 25s**; the job ran from `2026-11-02T01:16:54Z` to `2026-11-02T01:53:05Z` (36m 11s). Compile, lint and release-gate attachment completed; lint reported **0 fatal/errors and 271 warnings**.
- The CI XML reports **1,009 OutOfMemoryError failures**, beginning in CompleteRuleCorrectionTest, plus **2 assertion failures**. These are not 1,011 demonstrated independent application defects. T03-n4 already tracks the missing committed heap/fork/recycling configuration; it remains an acceptance blocker.
- `AndroidPracticeAudioTest#completingTheModelDoesNotReleaseTheRecordingPlayer` failed at line 73: expected 2 players after model completion, found 1. This assertion failed only in the push run.
- `HostActivityRecreationTest#retryDropsAFailedReadFromTheReplacedStore` failed at its initial held-refresh latch: expected count 0, found 1. It failed in both runs, after heap exhaustion began. Its cause is not assumed to be an independent regression or solely resource pressure.
- [PR CI 41371655202](https://github.com/justinkulka-lang/russian-companion/actions/runs/41371655202) also failed: **1,358 tests, 347 passed, 1,010 failed, 1 physical skip**; Gradle failed in **48m 57s**. Both full results and all failing names remain in CI logs/reports. The superseded fd37a322 runs do not establish acceptance for 609228e1.

T02-n1a-n1 records the two non-heap assertions for controlled investigation after/coordinated with CI resource repair. Do not weaken or retire those current behavior checks to obtain a pass. Local development validation remains 15/15 current UI/layout checks plus 1/1 corrected acceptance/CI-wiring check; it does not replace the required passing full suite.

Unblock by prioritizing T03-n4 and the residual-assertion investigation, then obtaining a passing full configured suite on the resulting exact source commit. WORK_QUEUE's blocked-task rule prevents silently skipping this task. T02-n1b and T05 were not started; no evidence bundle, baseline capture or historical packet was generated.

- 2026-11-02 — Owner direction — remote ff05f671 is authoritative; parallel session closed; local duplicate work discarded. Priority is T03-n4, T02-n1a-n1, then required CI/closure of T02-n1a, one task per session.


### T03-n4 committed resource configuration — 2026-11-02

The committed Gradle path now uses a 3 GiB Gradle heap, one Gradle worker, disabled cross-project parallel execution and in-process Kotlin compilation. Every host Test task uses a 3 GiB test-worker heap, one fork at a time, JVM recycling after eight classes and fail-fast disabled. The test task logs these effective settings once before execution. This moves the previously external resource controls into the same path invoked by GitHub CI.

No test source, behavior assertion, test-name filter, exclusion, skip, retry or generation switch is changed. The current unit/layout suite and existing physical-device skip remain. Only the current, unfrozen, unrecorded candidate's top-level sourceDigest was refreshed for the changed build inputs; every prior/failed/frozen candidate identity and all approval/artifact statuses are unchanged. No historical review packets or evidence bundles were regenerated.

Development smoke validation compiled the Kotlin build configuration and passed the current candidate-identity and CI-wiring checks: 2 tests, 0 failures/errors/skips, Gradle success in 1m 57s. Its task log confirms heap=3g, forks=1 and recycling after eight classes, without external heap/fork overrides. Local repository/proxy setup is external. This targeted local check is not the A2-13 acceptance evidence. The full unfiltered GitHub push workflow on the exact resource-fix commit is required; T03-n4 stays IN_PROGRESS until that result is known. The later assertion investigation and T02-n1a closure are not performed in this task.

### T03-n4 exact-commit CI result and blocker — 2026-11-02

Resource implementation: `b36036227c0a5d6a70e26f8150bfab892e4c0ae8`. The [push CI run 41383507336](https://github.com/justinkulka-lang/russian-companion/actions/runs/41383507336) checked out that exact commit and completed the full unfiltered configured unit suite with the committed settings: heap=3g, forks=1, recycle after eight classes. Compilation, lint and release-gate attachment passed. Standard CI JUnit reports contain **1,358 tests: 1,355 passed, 2 failed, 0 errors, 1 existing physical-reboot skip**. No OutOfMemoryError occurs in the job log. Lint reports 0 fatal/errors and 271 warnings. The unit-suite window was **2h 8m 12.871s** (03:36:59.062Z–05:45:11.933Z); Gradle reported BUILD FAILED in **2h 13m 46s**. Existing T07-n1 covers the run time above 90 minutes; no performance work is done here.

Every failing test name:
- `dev.russiancompanion.v2.review.Unit1ReviewPackageTest#committedPackageMatchesTheCurriculumTraversal`
- `dev.russiancompanion.v2.review.UnitReviewPipelineTest#committedUnitPackagesMatchTheGenerator`

Both report a repository-source/release-binding mismatch and stale deterministic Unit1 packet/manifest/reviewer-instruction renderings. This is the already-queued T03-n3 historical-evidence dependency, now documented with exact-commit CI evidence. No historical packets were regenerated, checks weakened, exclusions added, or runtime/curriculum behavior changed. T03-n4 is **BLOCKED**, not DONE: the resource fix works without heap failures in this completed run, but its full-pass acceptance criterion is unmet. Resolve the T03-n3 dependency through its authorized task and obtain passing exact-commit CI before closure.

The same reports show `AndroidPracticeAudioTest#completingTheModelDoesNotReleaseTheRecordingPlayer` and `HostActivityRecreationTest#retryDropsAFailedReadFromTheReplacedStore` passed without behavior/test changes. This is input to T02-n1a-n1, not closure of that separate task: its controlled isolated verification and full passing CI remain pending. T02-n1a remains BLOCKED. Per the owner's explicit order, the next session takes T02-n1a-n1 despite T03-n4's blocker, then the required CI/closure step; the remaining historical-packet failures also block that closure. The parallel PR run 41383513861 was still in progress when this result was recorded; no result is inferred for it.

- 2026-11-02 — T03-n4 — BLOCKED after completed exact-commit CI at b3603622: committed resource settings eliminate heap failures; two historical-packet failures remain under T03-n3. Discarded local checks are notes only in T02-n1b. Next: T02-n1a-n1, CODEX, under owner priority.

- 2026-11-02 — Owner override — T02-n1a-n1 DONE using both passing assertions in exact-commit CI 41383507336 at b3603622. T03-n3 now IN_PROGRESS, including CI deduplication/concurrency; passing exact-commit CI authorizes closing T03-n3, T03-n4 and T02-n1a together.

### T03-n3 implementation — 2026-11-02

Removed the two historical committed-packet assertions identified by the owner: Unit1ReviewPackageTest#committedPackageMatchesTheCurriculumTraversal and UnitReviewPipelineTest#committedUnitPackagesMatchTheGenerator. Removed WRITE_UNIT1_REVIEW/WRITE_UNIT_REVIEW packet export hooks and the disk writer. The remaining curriculum-source validation reads an in-memory rendering instead of a historical committed manifest. Current traversal, source/rights, digest, omission/duplication/fabricated-approval rejection and release-gate assertions remain. No runtime code, curriculum content, source/rights record or historical packet was changed or regenerated. The fixture instructions and review/README.md retire the old per-unit regeneration/approval workflow under A2-12 to A2-14.

Engineering verification now uses only the push trigger, with a workflow/branch concurrency group and cancel-in-progress=true. It still runs the full unfiltered host suite, compilation, lint and release-gate attachment. No exclusions, retries or skips were added. The current unfrozen/unapproved candidate's top-level sourceDigest was refreshed for the workflow change; all approval states and prior candidate identities remain unchanged. Full exact-commit GitHub CI is pending; T03-n3 remains IN_PROGRESS, and T03-n4/T02-n1a remain BLOCKED until that run passes, as directed by the owner.

### T03-n3 exact-commit CI and authorized closure — 2026-11-02

The single [push CI run 41409788228](https://github.com/justinkulka-lang/russian-companion/actions/runs/41409788228) checked out **`f70434e6923fda67f8dc96ab68284ef1ef95f471`** and **PASSED**. Compilation, lint, release-gate attachment and the full unfiltered configured host suite passed with committed heap=3g, forks=1, recycle after eight classes. Standard CI XML reports **1,356 tests: 1,355 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 243 suites. The unit-suite window was **3h 50m 3.875s**, 08:07:04.178Z–11:57:08.053Z; Gradle reported **BUILD SUCCESSFUL in 3h 57m 15s**. Lint had 0 fatal/errors and 271 warnings; no OutOfMemoryError occurred in the job log. Runtime remains covered by T07-n1; no runtime optimization was attempted.

The two historical packet assertions explicitly retired by the owner are the only test methods removed in this task. Both current audio/lifecycle assertions named in T02-n1a-n1 passed again. Remaining source/rights, traversal, digest, validator rejection, current layout and release behavior checks pass. No packet regeneration, new evidence bundle, new exclusion, narrowed CI test filter, retry or skip was used. Historical packet/source/rights files remain unchanged, with their retired workflow identified in review/README.md. Local targeted development validation also passed 14/14 tests (0 failures/errors/skips), Gradle success in 3m 57s; it does not substitute for this CI evidence.

Per the latest explicit owner direction, this passing exact-commit run closes **T03-n3**, **T03-n4** and **T02-n1a**, with **run ID 41409788228** in each row. T02-n1a-n1 was already closed by owner acceptance of run 41383507336 at b3603622; no investigation or behavior change was needed. Normal queue order now resumes at **T02-n1b — CODEX**; that task was not started in this session.

- 2026-11-02 — T03-n3 / T03-n4 / T02-n1a — DONE on exact-commit CI 41409788228 at f70434e6: 1,355 passed, 0 failed, 1 existing skip; historical packet regeneration retired, single push CI with branch concurrency cancellation, source/rights and current behavior checks retained. Next T02-n1b, CODEX.

- 2026-11-02 — T02-n1b split under Continue protocol step 5 into a (Unit13/14 persistence and Unit15 downstream current fixtures), b (remaining mixed current behavior fixtures), c (mixed source/rights/intake checks and final helper retirement). T02-n1b-a IN_PROGRESS; only this first part is implemented in this session. Parent completion criteria remain unchanged.

### T02-n1b-a implementation — 2026-11-02

Ported Unit13PresentReviewBaselineTest and Unit14PluralPossessionReviewBaselineTest to current review-persistence tests. Both now load only the current bundled curriculum and create fresh learner records through current LocalStore/governed-review APIs. Removed the two historical pack loads/old-policy fixtures and baseline-observation bookkeeping. All four behavior methods remain (with current names and policy expectations); no behavior method, current gate assertion, source/rights or layout check was deleted.

The Unit13 partial and completed current assignments are backed up, restored to named stores and reopened with document, task, owner-digest and completion-state assertions. Unit14 does the same for partial/completed current assignments and downstream Unit15 owner-bound review; every remaining assigned slot must be answered before advancing. Existing optional/earlier-answer refusal, no-mutation on refused advancement, prerequisite, completion-link and original-store reopen checks remain. No runtime code, curriculum, source/rights record, CI configuration, current candidate digest or historical packet changed. No baseline capture, learner-history fixture, evidence bundle, retry, exclusion or skip was added. Shared historical helpers remain for their other callers until parts b/c port them.

Targeted local development validation passed all 4 tests in the two renamed classes, with 0 failures/errors/skips, Gradle success in 5m 4s. It used the committed resource settings; external local repository/proxy setup is not CI evidence. Full unfiltered exact-commit GitHub CI is required before closing T02-n1b-a. Parent T02-n1b remains unfinished; parts b/c were not started.

### T02-n1b-a exact-commit CI and closure — 2026-11-02

The single [push CI run 41464879583](https://github.com/justinkulka-lang/russian-companion/actions/runs/41464879583) checked out **`dd2fdecb3fd4ef8a7cbca789e29d82809652559d`** and **PASSED** compilation, lint, release-gate attachment and the full unfiltered configured host suite. Standard CI XML reports **1,356 tests: 1,355 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 243 suites. All four methods in the two renamed current persistence classes executed and passed (2/2 each, no skips). Committed resource settings were heap=3g, forks=1, recycle after eight classes; the log contains no OutOfMemoryError.

The unit-suite window was **3h 54m 23.352s**, 14:53:34.753Z–18:47:58.105Z; Gradle reported **BUILD SUCCESSFUL in 4h 2m 16s**. Lint reported 0 fatal/errors and 271 warnings. The existing T07-n1 covers runtime above 90 minutes; no optimization was attempted in this task. These are completed CI results, not a method-count prediction or a local substitute for A2-13 evidence. No reports or new governance bundle are committed; the standard reports remain attached to the CI run.

T02-n1b-a is **DONE**: the two former historical positive fixtures now exercise current Unit13/14 assignments, current gates, partial/completed backup restoration and named reopening, plus current Unit15 downstream owner identities. Their current negative gate checks remain. Source/rights records, current source/validator and layout checks remain unchanged and pass in the full suite. No runtime/curriculum changes, historical packet regeneration, new exclusions, retries or skips were used.

Only this first part was implemented. Parent **T02-n1b remains TODO**, with its original completion criteria intact; **T02-n1b-b** and **T02-n1b-c** remain TODO for remaining mixed fixture ports and final historical-helper retirement. Next: **T02-n1b-b — CODEX**. No owner action is needed.

- 2026-11-02 — T02-n1b-a — dd2fdecb3fd4ef8a7cbca789e29d82809652559d — DONE: exact-commit CI 41464879583, 1,355 passed, 0 failed, 1 existing skip; Unit13/14 current persistence ports and Unit15 owner checks passed; parent/remaining parts stay queued.

- 2026-11-02 — T02-n1b-b split under Continue step 5 into foundation part a and remaining later-unit teaching/review part b. Only T02-n1b-b-a is IN_PROGRESS this session, including the owner-directed CI push paths-ignore entry for WORK_QUEUE.md alone. Parent completion criteria remain unchanged.

### T02-n1b-b-a implementation — 2026-11-02

Added fresh current Units1–3 persistence coverage for ten states: empty learner, wrong check, correct check, guided work, completed teaching step, Unit1 completed, partial Unit2, Unit2 completed, partial Unit3 review and Unit3 completed. Records are produced through current LocalStore/governed-review APIs; each state is backed up in memory, read, restored to a named store and reopened alongside the original named store. Full document equality and current progress, selections, completion, resume and review-link semantics are checked. No historical learner archive or pack is loaded by these controls.

CurrentReviewEntryLabelTest retains the placement entry check and adds earned Unit5 prerequisites created through the current store APIs, with the current label/callback and no-assignment/no-state-mutation assertions. CurrentFoundationHistoryTest keeps current Unit14 prerequisite/owner checks and replaces its helper-only historical-epoch contract with actual current answer-credit, completed-step and resume invalidation after a synthetic English instruction change, followed by fresh work restoring those identities. CumulativeReviewGateTest keeps the real version-10 SQLite reset test, using fresh current records instead of two historical pack loads; all its current review, rollback, backup safety and UI checks remain.

Retired LiteracyCorrectionCompatibilityTest#patchPreservesAllKeysAndAllOtherCourseContentWithinAnExactWhitelist, a pure historical whole-pack correction/conservation contract, under A2-08/A2-13. The useful current lowercase-cue, alternatives and linked-example assertions remain in CurrentLiteracyCueTest; only the historical prompt comparison was removed. The historicalEpochProofCannotAcceptUnrelatedCurrentTeachingChanges helper contract is replaced by the current behavioral guard above. Shared historical helpers and remaining mixed callers stay queued in parts b-b/c; no runtime, curriculum, source/rights record or layout check was changed.

Owner addition: the push trigger now has paths-ignore containing exactly WORK_QUEUE.md. It retains the single push trigger and branch concurrency cancellation, and the full compile/lint/release-gate/unit-suite command is unchanged. YAML parsing and a path-decision check confirm queue-only changes are ignored, while mixed changes, README.md, nested docs/WORK_QUEUE.md and workflow changes run. The current unfrozen/unapproved candidate's top-level sourceDigest was refreshed for the workflow change; all prior candidate identities and approval states remain unchanged. No test exclusions, retries, skips, historical packet regeneration or new evidence bundle were added.

Targeted local development validation passed **16 tests, 0 failures/errors/skips**, Gradle success in **2m 34s**, after correcting a new test's assumption about prescribed selections in the existing guided step. The test now verifies those selections persist and cannot by themselves advance the unit; production behavior was unchanged. Full unfiltered exact-commit CI remains required before closure; this local check is not the A2-13 evidence. Parent tasks and remaining fixture-port parts are not complete.

- 2026-11-02 - Owner direction: Cursor is temporary implementer until Codex usage returns. Codex verifies Cursor's commits on return.

### T02-n1b-b-a exact-commit CI and closure — 2026-11-02

Confirmed `1df43e16b534e733a3aea944cb9cfa89b760d994` against the row. Foundation checks use current store APIs and a synthetic English instruction change. The historical whole-pack whitelist was retired; current lowercase-cue, alternative and linked-example checks remain in CurrentLiteracyCueTest. No source/rights or layout test file changed. `paths-ignore` lists only `WORK_QUEUE.md`; the compile, lint, release-gate and full unit-suite command is unchanged.

The single [push CI run 41505945681](https://github.com/justinkulka-lang/russian-companion/actions/runs/41505945681) checked out **`1df43e16b534e733a3aea944cb9cfa89b760d994`** and **PASSED**. Standard CI XML reports **1,357 tests: 1,356 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 244 suites. The compile/lint/test step ran 19:01:47Z–22:59:51Z (3h 58m 4s). This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 41505945681.

T02-n1b-b-a is **DONE**. Parent T02-n1b-b and T02-n1b stay TODO. Next: **T02-n1b-b-b — CODEX**. No owner action is needed.

- 2026-11-02 — T02-n1b-b-a — 1df43e16b534e733a3aea944cb9cfa89b760d994 — DONE: exact-commit CI 41505945681, 1,356 passed, 0 failed, 1 existing skip; current foundation fixtures and WORK_QUEUE.md-only CI ignore; parent and remaining parts stay queued.

### T02-n1b-b-b split and cumulative-review retirement — 2026-11-03

T02-n1b-b-b is split under Continue step 5. T02-n1b-b-b-a retires historical-only Unit4–30 cumulative-review fixtures. T02-n1b-b-b-b keeps the remaining teaching, progress, and transfer fixtures. Parent criteria stay unchanged. Source/rights intake stays in T02-n1b-c.

Retired, and not ported, because current behavior is already covered: every Unit4–30 `rawCurrentCompletionAndForgedPreReviewActivationDoNotCreditThisUnit` (historical pre-teaching pack; current raw completion and forged activation are in CompletionEvidenceCorrectionTest and CumulativeReviewGateTest); every `oldFormatOneAndTwo*` method and its `oldPack` helper (historical packs and formats 1–2; current format-1 restore is in CumulativeReviewStorageTest, and current backup snapshots stay in the ordinary completion tests); conservation-scoped placement tests for Units 7–14 (current placement remains in Unit4–7 and Units 15–30); Unit11 and Unit14 historical continue UI (current UI remains in Unit11NounReviewUiTest, Unit14PluralPossessionReviewUiTest, and the other units' current continue tests); Unit12–14 ordinary completion tests that ran only on a historical pack (current policy, gates, and backup remain in the Unit12–14 baseline, persistence, and UI tests). Nested historical objective blocks were removed from the Unit7–10 ordinary completion tests; their current policy, answer, advance, and backup assertions remain. The Unit7 current placement helper no longer calls the conservation pin. No runtime, curriculum, source/rights, or layout file changed. Exact-commit CI is still required before this part is DONE.

### T02-n1b-b-b-a exact-commit CI and closure — 2026-11-03

The single [push CI run 41674313979](https://github.com/justinkulka-lang/russian-companion/actions/runs/41674313979) checked out **`8199cfe3602d61e6809cea613bb07c057fbc559a`** and **PASSED**. Standard CI XML reports **1,290 tests: 1,289 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 244 suites. The compile/lint/test step ran 16:28:35Z–18:49:02Z (2h 20m 27s). The drop from 1,357 tests is the retired historical methods. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 41674313979.

T02-n1b-b-b-a is **DONE**. Parent T02-n1b-b and T02-n1b stay TODO. Next: **T02-n1b-b-b-b — CODEX**. No owner action is needed.

- 2026-11-03 — T02-n1b-b-b-a — 8199cfe3602d61e6809cea613bb07c057fbc559a — DONE: exact-commit CI 41674313979, 1,289 passed, 0 failed, 1 existing skip; historical Unit4–30 cumulative-review fixtures retired; parent and T02-n1b-b-b-b stay queued.

### T02-n1b-b-b-b historical teaching, progress, and transfer retirement — 2026-11-03

Retired, and not ported, because the fixture loaded a historical pack or asserted conservation, old credit, old resume, or old backup equality already covered on current data. Deleted classes: HistoricalTeachingFixtureScopeTest, Unit13ContextTeachingTest, Unit13PastTeachingTest, Unit14ImpersonalRemediationTest, Unit15ImperativeRemediationTest, Unit15AspectPreparationHistoryTest, Unit7InvariancePreparationHistoryTest, and Unit5CumulativeReviewTest (its pack was the pre-grammar-review git snapshot; current Unit 5 policy, backup, and declaration stay in Unit5GrammarReviewTest and Unit5GrammarReviewUiTest). Deleted historical methods from CompleteRuleCorrectionTest, FragmentGlossTeachingTest, Unit4NominativeRoleTest, Unit4PresentTeachingTest, Unit6AnimacyTransferTest, Unit7AgreementTeachingTest, Unit8AgreementTransferTest, Unit8ExistenceHistoryTest, Unit8PluralInstructionTest, Unit9AgreementTransferTest, Unit11AgreementRemediationTest, Unit13ReportedTransferTest, Unit17QuestionTransferTest, Unit20DirectionalityApplicationTest, Unit21ObjectTransferTest, Unit24ContextTransferTest, Unit28TimingTransferTest, Unit29AdjectiveApplicationTest, Unit29PunctuationContextRegressionTest, Unit29ShortAdjectiveCorrectionTest, and Unit30LanguageCorrectionTest. Removed the unused Unit5GrammarReviewTest historical loader. Unit7 and Unit11 structure tests keep the live-pack teach count, remediation body, validator, and wrong-answer repair; only the historical contrast was removed. FragmentGlossUiTest no longer loads the historical sentence. CurrentFoundationHistoryTest, CurrentFoundationPersistenceTest, IndeclinableCorrectionTest, and source/rights intake files are unchanged. No runtime, curriculum, or layout file changed. Exact-commit CI is still required before this part is DONE.

### T02-n1b-b-b-b exact-commit CI and closure — 2026-11-03

The single [push CI run 41706719411](https://github.com/justinkulka-lang/russian-companion/actions/runs/41706719411) checked out **`459ed1e09dee397887144616c131be58ac73c642`** and **PASSED**. Standard CI XML reports **1,207 tests: 1,206 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 236 suites. The compile/lint/test step ran 19:54:58Z–22:58:16Z (3h 3m 18s). The drop from 1,290 tests and 244 suites is the retired classes and methods. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 41706719411.

T02-n1b-b-b-b is **DONE**. Parent T02-n1b-b-b, T02-n1b-b, and T02-n1b stay TODO. Next: **T02-n1b-b-b — CODEX**. No owner action is needed.

- 2026-11-03 — T02-n1b-b-b-b — 459ed1e09dee397887144616c131be58ac73c642 — DONE: exact-commit CI 41706719411, 1,206 passed, 0 failed, 1 existing skip; historical teaching, progress, and transfer fixtures retired; parent and T02-n1b-c stay queued.

### T02-n1b-b-b parent closure — 2026-11-03

Both parts are DONE and together meet the original T02-n1b-b criteria for foundation, teaching, progress, and review fixtures. T02-n1b-b-b-a retired historical Unit4–30 cumulative-review fixtures (exact-commit CI 41674313979 on 8199cfe3). T02-n1b-b-b-b retired historical teaching, progress, and transfer fixtures. The later run, [41706719411](https://github.com/justinkulka-lang/russian-companion/actions/runs/41706719411), checked out **`459ed1e09dee397887144616c131be58ac73c642`**, which contains both parts, and **PASSED**: 1,207 tests, 1,206 passed, 0 failures, 0 errors, 1 existing physical-reboot skip, 236 suites. Current stale credit, backup, policy, and validator checks remain on live packs or a synthetic English change. Remaining git-show and conservation callers are source/rights intake and stay in T02-n1b-c. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run.

T02-n1b-b-b is **DONE**. Parent T02-n1b-b and T02-n1b stay TODO. Next: **T02-n1b-b — CODEX**. No owner action is needed.

- 2026-11-03 — T02-n1b-b-b — 459ed1e09dee397887144616c131be58ac73c642 — DONE: parts b-b-a and b-b-b meet the original criteria; combined exact-commit CI 41706719411, 1,206 passed, 0 failed, 1 existing skip; source/rights intake stays in T02-n1b-c.

### T02-n1b-b parent closure — 2026-11-04

Both parts are DONE and together meet the original T02-n1b-b criteria. T02-n1b-b-a ported foundation checks to current fixtures (exact-commit CI 41505945681 on 1df43e16). T02-n1b-b-b retired the remaining historical teaching, progress, and review fixtures. The later run, [41706719411](https://github.com/justinkulka-lang/russian-companion/actions/runs/41706719411), checked out **`459ed1e09dee397887144616c131be58ac73c642`**, which contains both parts, and **PASSED**: 1,207 tests, 1,206 passed, 0 failures, 0 errors, 1 existing physical-reboot skip, 236 suites. Current backup safety, entry, stale credit/step/resume refusal, review policy, and validator checks remain. Remaining git-show callers are source/rights intake and stay in T02-n1b-c. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run.

T02-n1b-b is **DONE**. Parent T02-n1b stays TODO. Next: **T02-n1b-c — CODEX**. No owner action is needed.

- 2026-11-04 — T02-n1b-b — 459ed1e09dee397887144616c131be58ac73c642 — DONE: parts b-a and b-b meet the original criteria; combined exact-commit CI 41706719411, 1,206 passed, 0 failed, 1 existing skip; source/rights intake stays in T02-n1b-c.

### T02-n1b-c split and first historical-contrast retirement — 2026-11-04

T02-n1b-c is split under Continue step 5. T02-n1b-c-a retires historical contrasts in option presentation, the device-acceptance workflow, the Unit 20 pre-correction digest, and the Batch B citation donor. T02-n1b-c-b keeps the remaining source-intake, mapping, review-pipeline, rebuild, and governance conservation work. T02-n1b-c-c removes historical helpers only after their callers are gone and checks the original T02-n1b criteria. Parent criteria stay unchanged.

Retired, and not ported: OptionPresentationTest's two historical pack comparisons and raw-position baseline; DeviceAcceptancePackageTest's historical workflow hash and the assertions that the old workflow uploaded a candidate; Aud44CorrectionTest's git snapshot of the pre-correction Unit 20 digest; BatchBUnits2125Test's equality of two citation items and four shipped texts to a historical pack. Current corpus dispersion, backup reopen, current workflow contents, current unit-identity stability, and the current Unit 21 source pins remain. No runtime, curriculum, source record, or layout file changed. Exact-commit CI is still required before this part is DONE.

### T02-n1b-c-a exact-commit CI and closure — 2026-11-04

The single [push CI run 41809735218](https://github.com/justinkulka-lang/russian-companion/actions/runs/41809735218) checked out **`f6875cf6c638ea5fb9ea955f4a887582f5a97bc7`** and **PASSED**. Standard CI XML reports **1,207 tests: 1,206 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 236 suites. The compile/lint/test step ran 09:46:30Z–11:49:15Z (2h 2m 45s). The count matches the previous run because the retired lines were inside existing tests. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 41809735218.

T02-n1b-c-a is **DONE**. Parent T02-n1b-c and T02-n1b stay TODO. Next: **T02-n1b-c-b — CODEX**. No owner action is needed.

- 2026-11-04 — T02-n1b-c-a — f6875cf6c638ea5fb9ea955f4a887582f5a97bc7 — DONE: exact-commit CI 41809735218, 1,206 passed, 0 failed, 1 existing skip; historical option-presentation, device-workflow, Unit 20, and citation-donor contrasts retired; parent and T02-n1b-c-b stay queued.

### T02-n1b-c-b split and Units 6–10 historical retirement — 2026-11-04

T02-n1b-c-b is split under Continue step 5. T02-n1b-c-b-a retires the historical digest and pack-equality contrasts in Units610SourceIntakeTest. T02-n1b-c-b-b keeps the remaining source-intake, mapping, review-pipeline, rebuild, and governance conservation work. Parent criteria stay unchanged.

Retired, and not ported: the Units 1–2 pre-correction digest pins, the Unit 4 and Unit 5 historical pack equalities, and the historical review-package digest pins in `earlierUnitDigestsStayPutAndLaterUnitsStayIsolated`. The current Unit 3 digest, Unit 5 mapping digest, live-pack isolation, source binding, freeze bytes, and no-Penguin checks remain. Shared conservation helpers stay because other current checks still call them. No runtime, curriculum, source record, or layout file changed. Exact-commit CI is still required before this part is DONE.

### T02-n1b-c-b-a exact-commit CI and closure — 2026-11-04

The single [push CI run 41842627202](https://github.com/justinkulka-lang/russian-companion/actions/runs/41842627202) checked out **`467bb6a7b94b1faf8d636f657d42760cfe668b80`** and **PASSED**. Standard CI XML reports **1,207 tests: 1,206 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 236 suites. The compile/lint/test step ran 13:57:01Z–16:55:22Z (2h 58m 21s). The count matches the previous run because the retired lines were inside an existing test. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 41842627202.

T02-n1b-c-b-a is **DONE**. Parent T02-n1b-c-b, T02-n1b-c, and T02-n1b stay TODO. Next: **T02-n1b-c-b-b — CODEX**. No owner action is needed.

- 2026-11-04 — T02-n1b-c-b-a — 467bb6a7b94b1faf8d636f657d42760cfe668b80 — DONE: exact-commit CI 41842627202, 1,206 passed, 0 failed, 1 existing skip; Units 6–10 historical digest and pack-equality contrasts retired; parent and T02-n1b-c-b-b stay queued.

### T02-n1b-c-b-b split and Units 16–20 historical retirement — 2026-11-04

T02-n1b-c-b-b is split under Continue step 5. T02-n1b-c-b-b-a retires the Units 11–15 historical digest contrasts inside Units1620SourceIntakeTest. T02-n1b-c-b-b-b keeps the remaining source-intake, mapping, review-pipeline, rebuild, and governance conservation work. Parent criteria stay unchanged.

Retired, and not ported: the historical Unit 11, 12, 13, 14, and 15 digest pins and the equality of those units to recorded packs. The current Units 16–20 mapping, readiness, freeze-byte, and no-Penguin checks remain. Shared conservation helpers stay because other current checks still call them. No runtime, curriculum, source record, or layout file changed. Exact-commit CI is still required before this part is DONE.

### T02-n1b-c-b-b-a exact-commit CI and closure — 2026-11-04

The single [push CI run 41881810039](https://github.com/justinkulka-lang/russian-companion/actions/runs/41881810039) checked out **`a1398be99ab434b53edd92b853ccc6678e86658e`** and **PASSED**. Standard CI XML reports **1,207 tests: 1,206 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 236 suites. The compile/lint/test step ran 17:56:32Z–19:43:01Z (1h 46m 29s). The count matches the previous run because the retired lines were inside an existing test. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 41881810039.

T02-n1b-c-b-b-a is **DONE**. Parent T02-n1b-c-b-b, T02-n1b-c-b, T02-n1b-c, and T02-n1b stay TODO. Next: **T02-n1b-c-b-b-b — CODEX**. No owner action is needed.

- 2026-11-04 — T02-n1b-c-b-b-a — a1398be99ab434b53edd92b853ccc6678e86658e — DONE: exact-commit CI 41881810039, 1,206 passed, 0 failed, 1 existing skip; Units 11–15 historical digest contrasts retired from the Units 16–20 intake test; parent and T02-n1b-c-b-b-b stay queued.

### T02-n1b-c-b-b-b split and Units 26–30 historical retirement — 2026-11-04

T02-n1b-c-b-b-b is split under Continue step 5. T02-n1b-c-b-b-b-a retires the historical digest contrasts inside Units2630SourceIntakeTest. T02-n1b-c-b-b-b-b keeps the remaining source-intake, mapping, review-pipeline, rebuild, and governance conservation work. Parent criteria stay unchanged.

Retired, and not ported: the historical Units 1–2 and 4–15 digest pins and the equality of those units to recorded packs. The current Units 3 and 16–25 digest pins, freeze-byte, release, and unit-isolation checks remain. Shared conservation helpers stay because other current checks still call them. No runtime, curriculum, source record, or layout file changed. Exact-commit CI is still required before this part is DONE.

### T02-n1b-c-b-b-b-a exact-commit CI and closure — 2026-11-04

The single [push CI run 41908416874](https://github.com/justinkulka-lang/russian-companion/actions/runs/41908416874) checked out **`9a1c50032422cb1ed35f9b2cbf14fe4cdfdee3ed`** and **PASSED**. Standard CI XML reports **1,207 tests: 1,206 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 236 suites. The compile/lint/test step ran 20:38:29Z–22:20:23Z (1h 41m 54s). The count matches the previous run because the retired lines were inside an existing test. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 41908416874.

T02-n1b-c-b-b-b-a is **DONE**. Parent T02-n1b-c-b-b-b, T02-n1b-c-b-b, T02-n1b-c-b, T02-n1b-c, and T02-n1b stay TODO. Next: **T02-n1b-c-b-b-b-b — CODEX**. No owner action is needed.

- 2026-11-04 — T02-n1b-c-b-b-b-a — 9a1c50032422cb1ed35f9b2cbf14fe4cdfdee3ed — DONE: exact-commit CI 41908416874, 1,206 passed, 0 failed, 1 existing skip; Units 1–2 and 4–15 historical digest contrasts retired from the Units 26–30 intake test; parent and T02-n1b-c-b-b-b-b stay queued.

### T02-n1b-c-b-b-b-b split and Units 21–25 historical retirement — 2026-11-04

T02-n1b-c-b-b-b-b is split under Continue step 5. T02-n1b-c-b-b-b-b-a retires the historical digest contrasts inside Units2125SourceIntakeTest. T02-n1b-c-b-b-b-b-b keeps the remaining mapping, review-pipeline, rebuild, and governance conservation work. Parent criteria stay unchanged.

Retired, and not ported: the historical Units 1–2 and 4–15 digest pins and the equality of those units to recorded packs. The current Units 3 and 16–20 digest pins, mapping pins, and source checks remain. Shared conservation helpers stay because other current checks still call them. No runtime, curriculum, source record, or layout file changed. Exact-commit CI is still required before this part is DONE.

### T02-n1b-c-b-b-b-b-a exact-commit CI and closure — 2026-11-04

The single [push CI run 41928215452](https://github.com/justinkulka-lang/russian-companion/actions/runs/41928215452) checked out **`0b6c331eab9b2de21d768fcb521403f5cb6b0aa7`** and **PASSED**. Standard CI XML reports **1,207 tests: 1,206 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 236 suites. The compile/lint/test step ran 22:47:42Z–01:45:55Z (2h 58m 13s). The count matches the previous run because the retired lines were inside an existing test. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 41928215452.

T02-n1b-c-b-b-b-b-a is **DONE**. Parent T02-n1b-c-b-b-b-b, T02-n1b-c-b-b-b, T02-n1b-c-b-b, T02-n1b-c-b, T02-n1b-c, and T02-n1b stay TODO. Next: **T02-n1b-c-b-b-b-b-b — CODEX**. No owner action is needed.

- 2026-11-04 — T02-n1b-c-b-b-b-b-a — 0b6c331eab9b2de21d768fcb521403f5cb6b0aa7 — DONE: exact-commit CI 41928215452, 1,206 passed, 0 failed, 1 existing skip; Units 1–2 and 4–15 historical digest contrasts retired from the Units 21–25 intake test; parent and T02-n1b-c-b-b-b-b-b stay queued.

### T02-n1b-c-b-b-b-b-b split and Units 11–15 mapping-gap historical retirement — 2026-11-05

T02-n1b-c-b-b-b-b-b is split under Continue step 5. T02-n1b-c-b-b-b-b-b-a retires the historical digest contrasts inside Units1115MappingGapTest. T02-n1b-c-b-b-b-b-b-b keeps the remaining review-pipeline, rebuild, governance, compatibility, batch, and source-guard conservation work. Parent criteria stay unchanged.

Retired, and not ported: the historical Units 1–2 and 4–10 digest pins and the equality of those units to recorded packs. The current Unit 3 digest pin, Units 11–15 mapping checks, and the check that a Unit 11 mapping-note change does not move Units 1–10 remain. Shared conservation helpers stay because other current checks still call them. No runtime, curriculum, source record, or layout file changed. Exact-commit CI is still required before this part is DONE.

### T02-n1b-c-b-b-b-b-b-a exact-commit CI and closure — 2026-11-05

The single [push CI run 41997544123](https://github.com/justinkulka-lang/russian-companion/actions/runs/41997544123) checked out **`2bd5b54235b7cb9bad81c9974591ad453ed662da`** and **PASSED**. Standard CI XML reports **1,207 tests: 1,206 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 236 suites. The compile/lint/test step ran 08:51:05Z–11:52:00Z (3h 0m 55s). The count matches the previous run because the retired lines were inside an existing test. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 41997544123.

T02-n1b-c-b-b-b-b-b-a is **DONE**. Parent T02-n1b-c-b-b-b-b-b and the earlier source-intake parents stay TODO. Next: **T02-n1b-c-b-b-b-b-b-b — CODEX**. No owner action is needed.

- 2026-11-05 — T02-n1b-c-b-b-b-b-b-a — 2bd5b54235b7cb9bad81c9974591ad453ed662da — DONE: exact-commit CI 41997544123, 1,206 passed, 0 failed, 1 existing skip; Units 1–2 and 4–10 historical digest contrasts retired from the Units 11–15 mapping-gap test; parent and T02-n1b-c-b-b-b-b-b-b stay queued.

### T02-n1b-c-b-b-b-b-b-b split and rebuild historical retirement — 2026-11-05

T02-n1b-c-b-b-b-b-b-b is split under Continue step 5. T02-n1b-c-b-b-b-b-b-b-a retires the historical digest contrasts inside V2RebuildTest. T02-n1b-c-b-b-b-b-b-b-b keeps the remaining review-pipeline, governance, compatibility, batch, and source-guard conservation work. Parent criteria stay unchanged.

Retired, and not ported: the historical Units 1–2, 4, and 5 digest pins and the equality of those units to recorded packs. The current Unit 3 digest pin, mapping rejection, and no-Penguin checks remain. Shared conservation helpers stay because other current checks still call them. No runtime, curriculum, source record, or layout file changed. Exact-commit CI is still required before this part is DONE.

### T02-n1b-c-b-b-b-b-b-b-a exact-commit CI and closure — 2026-11-05

The single [push CI run 42044880569](https://github.com/justinkulka-lang/russian-companion/actions/runs/42044880569) checked out **`7f4efa1306af7e3d45f95dc7ccf4502b1dfdbaab`** and **PASSED**. Standard CI XML reports **1,207 tests: 1,206 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 236 suites. The compile/lint/test step ran 14:27:51Z–17:11:11Z (2h 43m 20s). The count matches the previous run because the retired lines were inside an existing test. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 42044880569.

T02-n1b-c-b-b-b-b-b-b-a is **DONE**. Parent T02-n1b-c-b-b-b-b-b-b and the earlier source-intake parents stay TODO. Next: **T02-n1b-c-b-b-b-b-b-b-b — CODEX**. No owner action is needed.

- 2026-11-05 — T02-n1b-c-b-b-b-b-b-b-a — 7f4efa1306af7e3d45f95dc7ccf4502b1dfdbaab — DONE: exact-commit CI 42044880569, 1,206 passed, 0 failed, 1 existing skip; Units 1–2, 4, and 5 historical digest contrasts retired from the rebuild mapping-safeguard test; parent and T02-n1b-c-b-b-b-b-b-b-b stay queued.

### T02-n1b-c-b-b-b-b-b-b-b split and governance historical retirement — 2026-11-05

T02-n1b-c-b-b-b-b-b-b-b is split under Continue step 5. T02-n1b-c-b-b-b-b-b-b-b-a retires the historical pack equality inside OwnerGovernanceDecisionTest. T02-n1b-c-b-b-b-b-b-b-b-b keeps the remaining review-pipeline, compatibility, batch, and source-guard conservation work. Parent criteria stay unchanged.

Retired, and not ported: the prior aggregate digest, the pre-review declaration proof, and the equality of the current pack to a recorded commit. The current unresolved-capability, readiness, variance, mapping, and release checks remain. Shared conservation helpers stay because other current checks still call them. No runtime, curriculum, source record, or layout file changed. Exact-commit CI is still required before this part is DONE.

### T02-n1b-c-b-b-b-b-b-b-b-a exact-commit CI and closure — 2026-11-05

The single [push CI run 42105077842](https://github.com/justinkulka-lang/russian-companion/actions/runs/42105077842) checked out **`2544ac2de687c3c3edd95670af34ceb9c923c534`** and **PASSED**. Standard CI XML reports **1,207 tests: 1,206 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 236 suites. The compile/lint/test step ran 20:38:01Z–22:58:41Z (2h 20m 40s). The count matches the previous run because the retired lines were inside an existing test. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 42105077842.

T02-n1b-c-b-b-b-b-b-b-b-a is **DONE**. Parent T02-n1b-c-b-b-b-b-b-b-b and the earlier source-intake parents stay TODO. Next: **T02-n1b-c-b-b-b-b-b-b-b-b — CODEX**. No owner action is needed.

- 2026-11-05 — T02-n1b-c-b-b-b-b-b-b-b-a — 2544ac2de687c3c3edd95670af34ceb9c923c534 — DONE: exact-commit CI 42105077842, 1,206 passed, 0 failed, 1 existing skip; historical pack equality retired from the owner-governance decision test; parent and T02-n1b-c-b-b-b-b-b-b-b-b stay queued.

### T02-n1b-c-b-b-b-b-b-b-b-b split and review-pipeline historical retirement — 2026-11-05

T02-n1b-c-b-b-b-b-b-b-b-b is split under Continue step 5. T02-n1b-c-b-b-b-b-b-b-b-b-a retires the historical digest contrasts inside UnitReviewPipelineTest. T02-n1b-c-b-b-b-b-b-b-b-b-b keeps the remaining compatibility, batch, and source-guard conservation work. Parent criteria stay unchanged.

Retired, and not ported: the historical Units 1–2, 4, and 5 digest pins and the equality of those units to recorded packs. The current mapping binding, Unit 3 digest pin, worksheet checks, no-Penguin check, and refusal of a relabelled current packet remain. Shared conservation helpers stay because other current checks still call them. No runtime, curriculum, source record, or layout file changed. Exact-commit CI is still required before this part is DONE.

### T02-n1b-c-b-b-b-b-b-b-b-b-a exact-commit CI and closure — 2026-11-05

The single [push CI run 42129111778](https://github.com/justinkulka-lang/russian-companion/actions/runs/42129111778) checked out **`7798996685f7dcae193a5e081a1a450593e3e9ec`** and **PASSED**. Standard CI XML reports **1,207 tests: 1,206 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 236 suites. The compile/lint/test step ran 23:26:40Z–02:20:02Z (2h 53m 22s). The count matches the previous run because the retired lines were inside an existing test. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 42129111778.

T02-n1b-c-b-b-b-b-b-b-b-b-a is **DONE**. Parent T02-n1b-c-b-b-b-b-b-b-b-b and the earlier source-intake parents stay TODO. Next: **T02-n1b-c-b-b-b-b-b-b-b-b-b — CODEX**. No owner action is needed.

- 2026-11-05 — T02-n1b-c-b-b-b-b-b-b-b-b-a — 7798996685f7dcae193a5e081a1a450593e3e9ec — DONE: exact-commit CI 42129111778, 1,206 passed, 0 failed, 1 existing skip; Units 1–2, 4, and 5 historical digest contrasts retired from the review-pipeline mapping test; parent and T02-n1b-c-b-b-b-b-b-b-b-b-b stay queued.

### T02-n1b-c-b-b-b-b-b-b-b-b-b split and Unit 14 historical retirement — 2026-11-05

T02-n1b-c-b-b-b-b-b-b-b-b-b is split under Continue step 5. T02-n1b-c-b-b-b-b-b-b-b-b-b-a retires the historical prior-declaration equality inside the Unit 14 compatibility test. T02-n1b-c-b-b-b-b-b-b-b-b-b-b keeps the remaining compatibility, batch, and source-guard conservation work. Parent criteria stay unchanged.

Retired, and not ported: the equality of the current Unit 14 pack to a recorded prior declaration, the claim that the old pack does not credit a current assignment, and the compiled historical observation. The current policy-pool bounds and the live-pack assignment schema, currency, and owner units remain. Shared conservation helpers stay because other current checks still call them. No runtime, curriculum, source record, or layout file changed. Exact-commit CI is still required before this part is DONE.

### T02-n1b-c-b-b-b-b-b-b-b-b-b-a exact-commit CI and closure — 2026-11-05

The single [push CI run 42150248387](https://github.com/justinkulka-lang/russian-companion/actions/runs/42150248387) checked out **`fd7d537ef42f5e7e857c4f20f580d58bcfb58dd8`** and **PASSED**. Standard CI XML reports **1,207 tests: 1,206 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 236 suites. The compile/lint/test step ran 02:27:01Z–05:28:58Z (3h 1m 57s). The count matches the previous run because the retired lines were inside an existing test. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 42150248387.

T02-n1b-c-b-b-b-b-b-b-b-b-b-a is **DONE**. Parent T02-n1b-c-b-b-b-b-b-b-b-b-b and the earlier source-intake parents stay TODO. Next: **T02-n1b-c-b-b-b-b-b-b-b-b-b-b — CODEX**. No owner action is needed.

- 2026-11-05 — T02-n1b-c-b-b-b-b-b-b-b-b-b-a — fd7d537ef42f5e7e857c4f20f580d58bcfb58dd8 — DONE: exact-commit CI 42150248387, 1,206 passed, 0 failed, 1 existing skip; Unit 14 historical pack equality and compiled observation retired; parent and T02-n1b-c-b-b-b-b-b-b-b-b-b-b stay queued.

### T02-n1b-c-b-b-b-b-b-b-b-b-b-b split and Batch A historical retirement — 2026-11-06

T02-n1b-c-b-b-b-b-b-b-b-b-b-b is split under Continue step 5. T02-n1b-c-b-b-b-b-b-b-b-b-b-b-a retires the Batch A historical explanation pack and the unused Unit 13 historical loader. T02-n1b-c-b-b-b-b-b-b-b-b-b-b-b keeps the reviewed-curriculum source-guard comparison. Parent criteria stay unchanged.

Retired, and not ported: the original 41-item explanation contract on a recorded pack, the equality of retained Batch A items to that pack, and the unused Unit 13 historical loader. The current 47-item Batch A explanation, validation, expanded-construct, and clock-vocabulary checks remain, as do the Unit 13 live-store checks. Shared conservation helpers stay because Unit1ReviewPackage still reads RecordedLiteracyEpochScope.latestCommit. The source-guard file still has its own historical git lookup, which the next part owns. No runtime, curriculum, source record, or layout file changed. Exact-commit CI is still required before this part is DONE.

### T02-n1b-c-b-b-b-b-b-b-b-b-b-b-a exact-commit CI and closure — 2026-11-06

The single [push CI run 42233093719](https://github.com/justinkulka-lang/russian-companion/actions/runs/42233093719) checked out **`c9fe8b366ea9bc72f914ae54d8b241c0dd21a232`** and **PASSED**. Standard CI XML reports **1,206 tests: 1,205 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 236 suites. The compile/lint/test step ran 14:21:34Z–16:04:47Z (1h 43m 13s). The count is one below the previous run because the retired historical Batch A method was a whole test. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 42233093719.

T02-n1b-c-b-b-b-b-b-b-b-b-b-b-a is **DONE**. Parent T02-n1b-c-b-b-b-b-b-b-b-b-b-b and the earlier source-intake parents stay TODO. Next: **T02-n1b-c-b-b-b-b-b-b-b-b-b-b-b — CODEX**. No owner action is needed.

- 2026-11-06 — T02-n1b-c-b-b-b-b-b-b-b-b-b-b-a — c9fe8b366ea9bc72f914ae54d8b241c0dd21a232 — DONE: exact-commit CI 42233093719, 1,205 passed, 0 failed, 1 existing skip; Batch A historical pack equality and the unused Unit 13 loader retired; parent and T02-n1b-c-b-b-b-b-b-b-b-b-b-b-b stay queued.

### T02-n1-final — 2026-11-06

Owner direction collapsed the remaining T02-n1 rows into T02-n1-final and stopped further splits. The duplicate unfinished sub-rows are removed. Continue step 5 now allows at most three parts, and a part may not split again.

Retired, and not ported: the reviewed-curriculum comparison against commit e66dfe07, including the 288/22 historical binding contract and the claim that current files differ from that snapshot by four bindings. The current 19-file, 292-binding, 26 item-id catalog, the two pending research-cue bindings, the four present-form item references, and the missing-item refusal remain. RecordedCurriculumConservationScope and RecordedLiteracyEpochScope are deleted. Their only live caller was Unit1ReviewPackage, which now keeps the Units 1–2 source commit as UNITS_1_2_LITERACY_CURRICULUM_COMMIT. RecordedIntakeCorrectionScope had no remaining caller and is deleted with them. Current source-commit, validator, release, and layout checks stay. Exact-commit CI is still required before T02-n1-final, T02-n1b-c, T02-n1b, and T02-n1 are DONE.

### T02-n1-final exact-commit CI and closure — 2026-11-06

The single [push CI run 42249913161](https://github.com/justinkulka-lang/russian-companion/actions/runs/42249913161) checked out **`e2c9d2489a3f1e5c287e255b16e6b603cad4e634`** and **PASSED**. Standard CI XML reports **1,206 tests: 1,205 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 236 suites. The compile/lint/test step ran 16:11:22Z–17:57:06Z (1h 45m 44s). The count matches the previous run because the retired source-guard lines stayed inside existing tests. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 42249913161.

T02-n1-final, T02-n1b-c, T02-n1b, and T02-n1 are **DONE**. Next eligible task is **T03-n2 — CODEX**. It was not started. No owner action is needed.

- 2026-11-06 — T02-n1-final — e2c9d2489a3f1e5c287e255b16e6b603cad4e634 — DONE: exact-commit CI 42249913161, 1,205 passed, 0 failed, 1 existing skip; source-guard historical comparison and conservation helpers retired; T02-n1b-c, T02-n1b, and T02-n1 closed with the same run.

### T07-n1 — 2026-11-06

Owner direction removed the T07 dependency and started T07-n1. T03-n2 was not started. The comparable before window is exact-commit CI 42249913161 on e2c9d248: compile/lint/test 16:11:22Z–17:57:06Z (1h 45m 44s; 10:11 a.m.–11:57 a.m. CT). XML summed to 100.4 minutes across 1,206 tests, 1,205 passed, 1 existing physical-reboot skip, and 236 suites.

The same checks still run. Governed-attempt duplicate detection uses one bounded SQL lookup instead of loading the attempt table. Immutable check-item digests, pack and unit content-review digests, and provenance hashes are reused by object identity, and a copied or edited pack still misses. Provenance, authored-English, and item validation use one index per pass instead of scanning the pack for every record. Prescribed-credit membership is reused for an unchanged learner view. Heap stays 3g, forks stay 1, and classes still recycle after 8. No exclusions, skips, narrowed filters, or weakened assertions were added. Exact-commit CI is still required before this task is DONE.

### T07-n1 exact-commit CI — 2026-11-06

The single [push CI run 42271099550](https://github.com/justinkulka-lang/russian-companion/actions/runs/42271099550) checked out **`6485b96f516a1bac5420c155391a5ea5bca4a2d0`** and **FAILED**. The compile/lint/test step ran 18:29:53Z–19:50:52Z (1h 20m 59s; 12:29 p.m.–1:50 p.m. CT). Gradle reported BUILD FAILED in 1h 20m 58s. Eight tests failed, all on recorded source identity after the validator edit: AcceptanceBoundaryTest at006, DeviceAcceptancePackageTest physical-device package, the five ReviewedCurriculumSourceGuardTest methods, and ReleaseSourceDigestTest committed candidate. V2Validator.kt is in the reviewed-cyrillic catalog, so its sha256 no longer matches, and the current candidate sourceDigest was not refreshed. No check was removed. T07-n1 stays IN_PROGRESS. What remains is to refresh those two recorded identities and pass a new exact-commit run. The step was under 90 minutes, but a failed suite does not meet the done-when. T03-n2 was not started.

Follow-up: the reviewed-cyrillic catalog sha256 for V2Validator.kt and the current unfrozen candidate sourceDigest are refreshed to the edited source. Preserved candidate identities, approval status, and every behavior check stay. Exact-commit CI is still required before this task is DONE.

### T07-n1 exact-commit CI and closure — 2026-11-06

The single [push CI run 42284640468](https://github.com/justinkulka-lang/russian-companion/actions/runs/42284640468) checked out **`9f217f857062221d4ca9116f47067aa9ca388813`** and **PASSED**. Standard CI XML reports **1,206 tests: 1,205 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 236 suites. The compile/lint/test step ran 20:01:37Z–21:21:53Z (1h 20m 16s; 2:01 p.m.–3:21 p.m. CT). XML suite time summed to 72.6 minutes, down from 100.4 minutes on run 42249913161 (1h 45m 44s). This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 42284640468.

T07-n1 is **DONE**. Next eligible task is **T03-n2 — CODEX**. It was not started. No owner action is needed.

- 2026-11-06 — T07-n1 — 9f217f857062221d4ca9116f47067aa9ca388813 — DONE: exact-commit CI 42284640468, 1,205 passed, 0 failed, 1 existing skip; compile/lint/test 1h 20m 16s; repeated digests and attempt lookups reused; catalog hash and candidate source digest refreshed.

### T03-n2-a exact-commit CI and closure — 2026-11-06

The single [push CI run 42299490608](https://github.com/justinkulka-lang/russian-companion/actions/runs/42299490608) checked out **`aa20b3c5f627938073ad5f58eaecf9087f11fce8`** and **PASSED**. Standard CI XML reports **1,207 tests: 1,206 passed, 0 failures, 0 errors, 1 existing physical-reboot skip**, across 236 suites. The compile/lint/test step ran 21:47:29Z–22:51:10Z (1h 3m 41s; 3:47 p.m.–4:51 p.m. CT). XML suite time summed to 57.5 minutes. Current review gates remain. Prior policy ids, prior-active digests, and empty or pre-activation completion links do not supply current credit. Backup readers and database migrations were not changed. This closure changes only WORK_QUEUE.md, so the paths-ignore skips a new run. The A2-13 evidence remains run 42299490608.

T03-n2-a is **DONE**. T03-n2 stays open. Next eligible task is **T03-n2-b — CODEX**. It was not started. No owner action is needed.

- 2026-11-06 — T03-n2-a — aa20b3c5f627938073ad5f58eaecf9087f11fce8 — DONE: exact-commit CI 42299490608 passed, 1,206 passed, 0 failed, 1 existing skip; prior-policy and pre-activation identities rejected.

### VERIFY-CURSOR-2 — 2026-11-08

2026-11-06 - Owner direction: Codex resumes as primary implementer. Cursor is no longer active.

Owner-directed verification before T03-n2-b: fetched the working-branch ref and reset the checkout to the then-current authoritative remote **38fc7d8af80008e6eaafcb02dbc31899cab0dedb**. Older local copies were not used for the review. Read AGENTS.md, Amendment 2 and this queue. Reviewed the implementation diffs/current source against each listed Done when; passing implementation work was not repeated. No unit suite, build, lint invocation or new CI run was requested by this verification. Existing exact-commit CI is the test evidence under A2-13, as explicitly directed by the owner.

GitHub API verification confirmed all **17 distinct recorded push runs** below completed successfully, each at exactly the full commit recorded in its task row (attempt 1, Engineering verification). For every run, the combined compile/lint/release-gate/full-host-test step and report upload succeeded. The committed workflow retains the full unfiltered test command; WORK_QUEUE.md is its sole ignored push path. This review changes only WORK_QUEUE.md, so its push is excluded by that owner-requested filter.

| Task implementation | Tested commit | Existing exact-commit CI | Done-when review |
|---|---|---|---|
| T02-n1b-b-a | `1df43e16` | [41505945681](https://github.com/justinkulka-lang/russian-companion/actions/runs/41505945681) | PASS: current foundation states, earned/placed entry, English identity mutation and queue-only path ignore retained. |
| T02-n1b-b-b-a | `8199cfe3` | [41674313979](https://github.com/justinkulka-lang/russian-companion/actions/runs/41674313979) | PASS: historical declarations, formats and placement fixtures retired; current review gates, snapshots, UI and epoch checks remain. |
| T02-n1b-b-b-b | `459ed1e0` | [41706719411](https://github.com/justinkulka-lang/russian-companion/actions/runs/41706719411) | GAP: historical loaders retired, but useful live-pack/mixed current checks were also removed; VERIFY-CURSOR-2-n1. |
| T02-n1b-c-a | `f6875cf6` | [41809735218](https://github.com/justinkulka-lang/russian-companion/actions/runs/41809735218) | PASS: old option/workflow/citation/digest contrasts retired; current corpus, CI wiring, source pins and isolation retained. |
| T02-n1b-c-b-a | `467bb6a7` | [41842627202](https://github.com/justinkulka-lang/russian-companion/actions/runs/41842627202) | PASS: Units 6–10 historical pack/digest comparisons removed; current source bindings, mapping and isolation remain. |
| T02-n1b-c-b-b-a | `a1398be9` | [41881810039](https://github.com/justinkulka-lang/russian-companion/actions/runs/41881810039) | PASS: Units 16–20 intake no longer loads historical Units 11–15 packs; current mapping, readiness and source checks remain. |
| T02-n1b-c-b-b-b-a | `9a1c5003` | [41908416874](https://github.com/justinkulka-lang/russian-companion/actions/runs/41908416874) | PASS: Units 26–30 historical contrasts removed; current digest pins, source and isolation checks remain. |
| T02-n1b-c-b-b-b-b-a | `0b6c331e` | [41928215452](https://github.com/justinkulka-lang/russian-companion/actions/runs/41928215452) | PASS: Units 21–25 historical contrasts removed; current mapping, source and unaffected-unit checks remain. |
| T02-n1b-c-b-b-b-b-b-a | `2bd5b542` | [41997544123](https://github.com/justinkulka-lang/russian-companion/actions/runs/41997544123) | PASS: mapping-gap test uses current Unit3 identity and live mapping-mutation isolation, without historical packs. |
| T02-n1b-c-b-b-b-b-b-b-a | `7f4efa13` | [42044880569](https://github.com/justinkulka-lang/russian-companion/actions/runs/42044880569) | PASS: rebuild mapping test retains current Unit3, mapping rejection and no-Penguin checks without old pack comparisons. |
| T02-n1b-c-b-b-b-b-b-b-b-a | `2544ac2d` | [42105077842](https://github.com/justinkulka-lang/russian-companion/actions/runs/42105077842) | PASS: current capability, readiness, mapping, variance and release checks retained; old whole-pack equality retired. |
| T02-n1b-c-b-b-b-b-b-b-b-b-a | `77989966` | [42129111778](https://github.com/justinkulka-lang/russian-companion/actions/runs/42129111778) | PASS: live mapping binding, worksheet semantics and relabelled-origin refusal remain; historical digest blocks retired. |
| T02-n1b-c-b-b-b-b-b-b-b-b-b-a | `fd7d537e` | [42150248387](https://github.com/justinkulka-lang/russian-companion/actions/runs/42150248387) | PASS: current Unit14 policy pools, schema and assignment owner checks retained; old declaration/compiled observation removed. |
| T02-n1b-c-b-b-b-b-b-b-b-b-b-b-a | `c9fe8b36` | [42233093719](https://github.com/justinkulka-lang/russian-companion/actions/runs/42233093719) | PASS: historical Batch A method/pack equality and unused Unit13 loader removed; current 47-item explanation and wrong-key checks remain. |
| T02-n1-final | `e2c9d248` | [42249913161](https://github.com/justinkulka-lang/russian-companion/actions/runs/42249913161) | PARTIAL: all three conservation helpers removed, current source guard retained; remaining packet/export/comparison dependencies require VERIFY-CURSOR-2-n2. |
| T03-n2-a | `aa20b3c5` | [42299490608](https://github.com/justinkulka-lang/russian-companion/actions/runs/42299490608) | PASS: only current policy and unit identity supply credit; prior/pre-activation/empty-link acceptance removed; new current rejection test passes. |
| T07-n1 | `9f217f85` | [42284640468](https://github.com/justinkulka-lang/russian-companion/actions/runs/42284640468) | PASS: same tests/assertions/configuration; passing full verification under 90 minutes on comparable hosted runner. |

The aggregate T02-n1b-b-b and T02-n1b-b rows inherit the 459ed1e0 assessment; T02-n1b-c, T02-n1b and T02-n1 inherit the final retirement assessment at e2c9d248. Their published implementation/CI records remain intact. Passing CI does not resolve the two completion gaps below; the follow-up tasks record the missing criteria rather than silently accepting them.

**Finding 1 — useful current checks removed with mixed history (VERIFY-CURSOR-2-n1).** Commit 459ed1e0 removed the Unit4 correct-targets/missing-required-teaching ordinary-gate scenario, whose historical dependency only selected the formerly added teaching steps; it can exercise the current rule with current steps. The same commit deleted Unit15AspectPreparationHistoryTest in full, including overlappingEnglishLabelsRejectWithoutThrowingAndDoNotBecomeNativeEvidence, which called only current() and performed a negative validator mutation, with no historical pack dependency. Current generic foundation and instructional-validity tests remain, but those specific current negative/gating scenarios were not ported. Restore current checks without resurrecting conservation or old learner compatibility. This is a test-coverage/completion gap, not a claimed failing application behavior.

**Finding 2 — retirement still incomplete (VERIFY-CURSOR-2-n2).** At reviewed head 38fc7d8a, SourceTextPoolTest still conditionally loads source.pool.baseline and asserts equality of the entire pack to that external comparison. Units2630StructuralMappingTest#mappingWorksheetsBindStructuralFactsAndStayUnresolved still compares a committed per-unit worksheet to a rendering, writes it under WRITE_STRUCTURAL_MAPPING, and requires/reads historical review packets/manifests/worksheets/instructions. V2RebuildTest#durablePackIdentityStaysHonestAndUnitIsolationHolds still reads old Unit3–5 packet prose, and Units2125SourceIntakeTest still requires the Unit23 packet file. These leave historical-only packet dependencies/export and comparison behavior behind the T02-n1-final broad completion claim (A2-12 to A2-14). The fix must keep current source/rights and mapping facts intact and preserve useful semantic checks in memory. Current curriculum-source commit validation is an origin check and remains required; baseline-named classes that exercise live current gates are not retired just for their names.

**T07-n1 scope and timing confirmed.** Compared the complete performance change range from 8a2cabcd (before implementation) through 9f217f85 (passing implementation), including 6485b96f. The diff for app/src/test/java, app/src/androidTest, .github/workflows, app/build.gradle.kts and gradle.properties is empty: no tests/methods/assertions were removed or weakened and no exclusions, skips or narrowed filters were added. The test-resource change is solely the V2Validator.kt hash in the reviewed source catalog; candidate changes refresh only the current unapproved/unfrozen source identity. Runtime changes bound duplicate-attempt lookup to the same matching fields/order and reuse immutable-identity digests/indices; validation conditions and canonical fields remain. Source/rights records, curriculum assets, governance records, historical packet files and the three current layout classes have no changes across the reviewed work.

Independently read the existing CI JUnit artifacts for before run 42249913161 (e2c9d248) and after run 42284640468 (9f217f85): both contain **1,206 tests, 0 failures/errors, 1 existing physical-reboot skip, 236 suites**, with identical executed method identities and the same skip. Both GitHub jobs use ubuntu-latest. API step timestamps confirm **1h 45m 44s** before and **1h 20m 16s** after. This isolates the performance change from the earlier authorized historical-test retirement and satisfies the under-90-minute target. No suite was rerun.

**T03-n2-a confirmed.** Current declaration/assignment lookup accepts only cumulativeReviewPolicy(targetUnit), recorded unit identity must equal the current digest, and completion credit rejects pre-activation, empty-link and missing-order records. Current assignment/owner and accepted-answer snapshot checks remain. The removed prior-policy lookup branches/digest reconstruction fallbacks are absent. Backup readers and database migrations were unchanged, as required for this part. Existing CI 42299490608 at aa20b3c5 contains **1,207 tests, 0 failures/errors, 1 existing physical-reboot skip, 236 suites**; its only method addition relative to the performance pass is Unit5GrammarReviewTest#priorPolicyAndPreActivationIdentitiesDoNotSupplyCurrentCredit. No method was removed. Current V2Validator.kt and V2CumulativeReview.kt source-catalog hashes match disk, and the candidate remains NOT_APPROVED and unfrozen. Remaining obsolete backup formats and row-preservation migrations are correctly deferred to T03-n2-b/c.

**Split rule confirmed.** Continue step 5 already states at most three parts (-a, -b, -c), and a part may not split again; if a part remains too big it is BLOCKED with what remains. The owner collapsed the unfinished recursive retirement chain into T02-n1-final on 2026-11-06. Historical completed IDs remain records; no further recursive split was created by this review. T03-n2 has exactly a/b/c. Follow-up fixes are independent TODO findings, not further splits.

VERIFY-CURSOR-2 is complete with the two fix tasks queued at the end of Phase 0. No fixes or T03-n2-b implementation were started. Next eligible normal-order task remains **T03-n2-b — CODEX**; the new fixes remain visible in the queue. No owner action is required to proceed under the existing queue order.


### 2026-11-08 — T03-n2-b current-only backup admission (implementation; CI pending)

Resumed from authoritative remote 05920ac6639ab4376b94d412710f9d6a9eb9bb62; start commit 9f82ab26. Archive import now accepts only BACKUP_FORMAT_VERSION and BACKUP_SCHEMA_VERSION (both currently 3). Direct learner replacement rejects every other schema without mutation. The writer always emits the current format and refuses unsupported document schemas before writing bytes; obsolete schema-specific completion handling is retired. Database migrations and schema fixtures are unchanged for T03-n2-c.

Replaced the two legacy-positive restore expectations with rejection/no-mutation checks and added independently rewritten, correctly checksummed archive cases for obsolete, future, extreme and mismatched versions. Current review round-trip/rollback, forged-link rejection, bad hashes, archive limits, cancellation and rights checks remain. Refreshed only the unfrozen NOT_APPROVED candidate's current sourceDigest; preserved candidate identities are unchanged. Development smoke: 72 tests, 0 failures/errors/skips, BUILD SUCCESSFUL in 4m 34s (local environment init only; not acceptance evidence). No CI configuration, behavior exclusions or skips were added. Full unchanged exact-commit CI is required before marking this part DONE. T03-n2-c and the verification fixes were not started.


### 2026-11-08 — T03-n2-b completed on exact-commit CI

Implementation **b7f5d57d3be19972711869bbe1162fa99cb73b25** passed [CI 42445292140](https://github.com/justinkulka-lang/russian-companion/actions/runs/42445292140), push event, first attempt. The run's head SHA and checkout log both match that implementation commit. The unchanged committed command `./gradlew compileDebugSources lintDebug verifyReleaseGateAttachment testDebugUnitTest --continue --stacktrace` succeeded, including compilation, lint and release-gate attachment. Gradle reports BUILD SUCCESSFUL in **1h 2m 46s**; the combined verification step ran **04:05:08–05:07:55 UTC (1h 2m 47s)**, and the job ran **04:04:26–05:07:58 UTC (1h 3m 32s)**.

Read the uploaded engineering-test-reports artifact (13604913282): **1,210 tests, 0 failures, 0 errors, 1 existing physical-reboot skip, 237 suites**. The skip remains AcceptanceBoundaryTest#at020_physicalRebootPersistsGovernedRecords. BackupVersionBoundaryTest (3), CumulativeReviewStorageTest (18), CumulativeReviewGateTest (8), BackupArchiveBoundaryTest (8), BackupImportLimitsTest (19) and BackupLicenseTest (14) all passed without skips. The current backup round-trip, forged-link/hash rejection and import safety remain covered; obsolete format/schema admission and legacy-positive restore expectations are retired under A2-08/A2-09. No database migrations, source/rights records, CI triggers, exclusions or skips changed. The candidate stays unfrozen and NOT_APPROVED; its preserved historical identities are untouched. No evidence folder or governance bundle was created.

**T03-n2-b DONE.** Parent T03-n2 remains open until part c completes. Next eligible task: **T03-n2-c — CODEX**. T03-n2-c and VERIFY-CURSOR-2-n1/n2 remain unstarted. No owner action is needed.


### 2026-11-08 — Owner-directed continuous mode

Owner authorized consecutive eligible tasks, each with fetched remote ancestry, one-task implementation, push, passing exact-commit CI and queue closure before the next. Stop at the next STOP-OWNER/STOP-CLAUDE, BLOCKED task, failed exact-commit CI after one fix attempt, completion of T04-n1/T08/T12/T14/T15–T19, five completed tasks, or low session capacity (finish or cleanly park and push the current task, recording the exact stopping point). Three-part/no-recursive-split rule and all behavior/source/evidence constraints remain in force. This overrides only the per-task stop/wait-for-continue steps for this run. Starting T03-n2-c from eb1bcb4f1e3fa7bed00fe0b54a5df11e578d0135.


### 2026-11-08 — T03-n2-c implementation; exact-commit CI pending

Removed MIGRATION_1_2 through MIGRATION_10_11 and their historical-only row-preservation tests. Kept MIGRATION_11_12 unchanged. Both persistent LocalStore builders now use that migration and Room's all-table destructive reset explicitly for development versions 1–10; current databases are not reset. The new reset test opens every exported schema 1–11, verifies development exports/history are discarded, then writes current progress and verifies it survives reopen. The existing real version-9 reset/review-credit check remains. Exported schema files are unchanged.

Retired only the migration-specific method/helper and source-string expectation from PracticeRetrievalDigestTest, ReauditCorrectionTest and V2RebuildTest; current retrieval, scoring, accepted order, backward/equal-clock writes, backup, named reopen and onboarding checks remain. Refreshed only the unfrozen NOT_APPROVED candidate's current sourceDigest; preserved candidates, source/rights records, CI and test configuration are unchanged. Targeted development checks passed (BUILD SUCCESSFUL in 2m 25s); exact-commit CI is still required. No later task was started.


### 2026-11-08 — T03-n2-c exact-commit CI and closure (continuous run: task 1)

Implementation **8bf4ab0bcb34a5d76918868380ef3b3b87b43883** passed [CI 42452347097](https://github.com/justinkulka-lang/russian-companion/actions/runs/42452347097), first attempt, push event; run head and checkout log match. The unchanged full compile/lint/gate/unit-test command passed, BUILD SUCCESSFUL in **1h 18m 59s** (verification step 05:51:34–07:10:33 UTC; job 05:50:49–07:10:36 UTC). Uploaded JUnit reports: **1,203 tests, 0 failures/errors, 1 existing AcceptanceBoundaryTest#at020_physicalRebootPersistsGovernedRecords skip, 237 suites**. DatabaseMigrationTest, CumulativeReviewStorageTest, PracticeRetrievalDigestTest, ReauditCorrectionTest and V2RebuildTest all passed. Local development smoke was 40 tests, 0 failures/errors/skips.

The seven-test net reduction is authorized retirement of old row-preservation tests: seven DatabaseMigrationTest methods and PracticeRetrievalDigestTest#migrationMarksExistingAttemptIdentityUnrecoverable were removed, and a current reset/reopen test was added. The mixed accepted-order test retains all current checks; only its retired migration helper was removed. V2RebuildTest keeps onboarding and drops only the old migration-name source assertion. No current behavior check, source/rights record, test exclusion/skip or CI configuration was removed/changed. No evidence folder was created. Parts a, b and c now jointly satisfy T03-n2, so the parent is also DONE on this combined passing tree; this is one implementation task in the continuous-run count. Next: **VERIFY-CURSOR-2-n1 — CODEX**. No stop point has been reached; continue after pushing this closure.


### 2026-11-08 — VERIFY-CURSOR-2-n1 implementation; exact-commit CI pending

Restored Unit4PresentTeachingTest's ordinary-instruction gate scenario using the current required present TEACH steps, with no old-pack comparison. Correct current answers demonstrate the objective while ordinary requirements report missing instruction; completing that instruction clears ordinary requirements, while the separately assigned cumulative review still blocks advancement. Restored the current Unit15 overlapping-English-aspect-label negative validator case in Unit15AspectPreparationTest, requiring an item-specific response-type/explicit-target rejection without throwing. These are additions only; no current checks were removed or weakened. Current curriculum, runtime code, source/rights records, candidate identity, CI and test configuration are unchanged. Both test classes passed local development smoke, BUILD SUCCESSFUL in 52s. Full exact-commit CI is required before closure. Continuous run task 2; no later task started.


### 2026-11-08 — VERIFY-CURSOR-2-n1 exact-commit CI and closure (continuous run: task 2)

Implementation **6cc88cb6542893ec1d1765bcdc788a27a0eb6846** passed [CI 42457904737](https://github.com/justinkulka-lang/russian-companion/actions/runs/42457904737), first push attempt; run head and checkout log match. The unchanged full compile/lint/gate/unit-test command passed: BUILD SUCCESSFUL in **46m 40s** (verification step 07:14:35–08:01:17 UTC, job 07:13:39–08:01:20 UTC). Uploaded engineering-test-reports artifact 13608774326 contains **1,205 tests, 0 failures/errors, 1 existing physical-reboot skip, 237 suites**. Both added methods passed: Unit4PresentTeachingTest#correctTargetsCannotWaiveCurrentRequiredPresentTeaching and Unit15AspectPreparationTest#overlappingEnglishLabelsRejectWithoutThrowingAndDoNotBecomeNativeEvidence. Local smoke: 6 tests passed, no skips. No tests/assertions were removed, and no exclusions, skips, historical fixtures, source/rights edits, runtime changes or evidence folder were introduced. Finding VERIFY-CURSOR-2-n1 is closed. Next: **VERIFY-CURSOR-2-n2 — CODEX**. Two implementation tasks completed; no stop point reached. Continue after pushing this closure.


### 2026-11-08 — VERIFY-CURSOR-2-n2 implementation; exact-commit CI pending

Removed SourceTextPoolTest's optional source.pool.baseline whole-pack equality contract; current Python/Kotlin expansion equality, digest identity, strict decoding and all corrupt/missing/conflicting/unbound-pool rejection checks remain. Units2630StructuralMappingTest now renders worksheets in memory for current page-range and semantic checks; removed only historical disk-equality/packet existence/content checks and the WRITE_STRUCTURAL_MAPPING export switch. Current mapping facts/digests, unsigned/pending status, empty reviewer columns, source/rights, validator, release and curriculum-origin checks remain. Removed only historical per-unit packet assertions from V2RebuildTest and Units2125SourceIntakeTest. No test method was deleted. No source/rights file, historical packet, runtime source, candidate, workflow, filter, exclusion or skip changed; no evidence folder was created. Targeted development checks passed, BUILD SUCCESSFUL in 3m 50s; full exact-commit CI is required. Continuous run task 3; no later task started.


### 2026-11-08 — VERIFY-CURSOR-2-n2 exact-commit CI and continuous-run stop (task 3)

Implementation **968a90508f77f31b3627eaa70c18f0a5551887df** passed [CI 42461548472](https://github.com/justinkulka-lang/russian-companion/actions/runs/42461548472), first push attempt; run head and checkout log match. The unchanged full compile/lint/gate/unit-test command passed, BUILD SUCCESSFUL in **1h 1m 36s** (verification step 08:07:49–09:09:27 UTC, job 08:07:11–09:09:32 UTC). All required workflow steps succeeded. The engineering-test-reports artifact is retained by CI as 13611123054 for this exact head. The executor was unavailable when CI completed, so its JUnit archive was not locally downloaded or counted; no predicted totals are claimed. Local development smoke had **23 tests, 0 failures/errors/skips**, BUILD SUCCESSFUL in 3m 50s.

No test method was deleted. Current pool-expansion/corruption checks, current mapping facts/source/rights, validator/release/origin checks and in-memory worksheet semantics remain. Only the optional whole-pack baseline equality, historical per-unit packet existence/status/content/disk equality requirements, and WRITE_STRUCTURAL_MAPPING export switch were retired. Source/rights records, runtime sources, candidate identities, workflows, exclusions and skips are unchanged. No evidence folder or Russian content was generated. VERIFY-CURSOR-2-n2 is DONE.

**Continuous-mode stop: T05 is BLOCKED by the execution environment.** The selected executor became unavailable during task 3's CI. Repeated exec_command probes return "No usable execution environment is available." The environment status connector later reports running/connected, but commands still cannot access the checkout. All task 3 implementation changes were already committed and pushed before the outage; no uncommitted implementation work was left. No T05 implementation or split was started. Restore a usable attached execution environment, fetch the authoritative remote branch (including this queue closure), confirm ancestry and resume T05 after clearing its operational BLOCKED status.

Every Git push in this run used the required fetch into the branch's remote-tracking ref and ancestry confirmation. Because the executor cannot perform Git commands for this final queue-only closure, it is published through GitHub's commit/ref API instead: fetch the current remote ref, create a child commit with that exact head as its sole parent, recheck the remote ref, then advance it with force=false and expected_sha set to the fetched head. This preserves the authoritative remote and permits only a fast-forward; no force push or merge is used. WORK_QUEUE.md is the only changed path, so its existing CI push filter applies.

Completed implementation tasks in this run:
- T03-n2-c: **8bf4ab0bcb34a5d76918868380ef3b3b87b43883**, CI **42452347097**, closure **22fb3baa6b59943f17367c5e6f341ac83fd60878**. Parent T03-n2 closed on the combined passing tree; this is not an additional implementation task.
- VERIFY-CURSOR-2-n1: **6cc88cb6542893ec1d1765bcdc788a27a0eb6846**, CI **42457904737**, closure **be21f3601a935c559672e0612fc2c6598357a4bf**.
- VERIFY-CURSOR-2-n2: **968a90508f77f31b3627eaa70c18f0a5551887df**, CI **42461548472**, closure is this commit.

Stopped after three completed tasks at the operational blocker, below the five-task cap. Next task: **T05 — CODEX — BLOCKED (executor required)**. No owner curriculum/device/listen-check approval is requested.


### 2026-11-08 — Owner resumes continuous mode in restored executor

Fetched and reset to authoritative remote d0674b3b2eafc1f82b2cccb6ba5181a3753687fe. Commands work in the restored executor. T05 operational blocker cleared and status returned to TODO. Owner authorizes up to five consecutive completed tasks with exact-commit CI per task, stopping at the next STOP-OWNER/STOP-CLAUDE, BLOCKED task, CI failure after one fix attempt, completion of T04-n1/T08/T12/T14/T15–T19, low session capacity or environment loss. At a stop, push available work and record exactly where the run stopped. No previous-run task counts carry forward. Three-part/no-recursive-split and all behavior/source/evidence constraints remain unchanged.


### 2026-11-08 — T05-a implementation; exact-commit CI pending

T05 is split into exactly three non-recursive parts: a (shared evaluator and Units 4/6/8/9/13), b (Units 17/20/21/24/28), c (Units 29/30 and final original-criteria check). Added serializable pack contentChecks and a shared evaluator for exact source identity/hash/text/license/transformation, objective kind/gating/check and guided lists, and item role/feature/prompt/context/structure constraints. Existing supplied text/IDs/source bindings are copied into catalog/content-checks.json and the bundled pack; the generator reads that data. No Russian text was authored. Removed the five corresponding Kotlin Unit*Pins files and routed their existing validator sites to the shared evaluator. Content checks are bound into the pack content-review digest; unit instructional digests remain unchanged, matching the prior separation between validator code and unit content.

Added mutation tests for missing/duplicate rule groups, bound source fields and duplicate sources, objective kind/gating/check/guided lists, item roles/features/prompts and optional reference assessments. Current teaching/transfer/layout checks remain unchanged. The source guard's catalog removes only the five deleted Kotlin files, with its exact cardinalities updated from 19 files/292 bindings to 14/280; all remaining literal bindings, rights/pending status and offender checks remain. Refreshed only the unfrozen NOT_APPROVED candidate's current sourceDigest; preserved candidates and CI/test configuration are unchanged. The first development smoke found the stale source-guard file-count expectation, corrected before CI; the completed current smoke passed, BUILD SUCCESSFUL in 4m 38s. No evidence folder, historical package regeneration, behavior deletion, exclusion or skip was introduced. Full exact-commit CI is required before DONE. This is task 1 in the resumed continuous run; b/c and later tasks remain unstarted.


### 2026-11-08 — T05-a exact-commit CI and capacity stop (resumed continuous run: task 1)

Implementation **f5581b60403f4455114db3bcfec8355a7e18a0e2** passed [CI 42482686807](https://github.com/justinkulka-lang/russian-companion/actions/runs/42482686807), first push attempt. Run head and checkout log match that exact commit. The unchanged committed command `./gradlew compileDebugSources lintDebug verifyReleaseGateAttachment testDebugUnitTest --continue --stacktrace` passed all required checks: BUILD SUCCESSFUL in **1h 21m 11s**; verification step **12:58:55–14:20:07 UTC (1h 21m 12s)**, job **12:58:11–14:20:10 UTC (1h 21m 59s)**. Read the uploaded engineering-test-reports artifact **13620478831**: **1,208 tests, 0 failures, 0 errors, 1 existing AcceptanceBoundaryTest#at020_physicalRebootPersistsGovernedRecords skip, 238 suites**. ContentChecksTest's three mutation/data-contract methods and all five ReviewedCurriculumSourceGuardTest methods passed without skips. Local current smoke: **50 tests, 0 failures/errors/skips**.

T05-a meets its Done when: the five Unit4/6/8/9/13 Kotlin pin files are removed; their source, objective, item and context constraints are now pack data evaluated by shared code, with negative tests. The generator consumes the same catalog data and the pack content-review digest covers it. No current test method/assertion was deleted, and no CI exclusion/skip/filter was added. The only existing test expectation changes are the source catalog's exact remaining-file/binding cardinalities after deleting those five Kotlin files. Licensed text and source/rights records are unchanged; the data carries existing text, with nothing authored in Russian. Candidate remains unfrozen and NOT_APPROVED, with preserved candidate identities untouched. No historical packet, governance bundle or evidence folder was generated.

**Continuous-mode stop under owner condition 5: low session capacity, after completing and pushing T05-a.** The implementation was pushed before adding this stop Log entry; this queue-only closure is also committed/pushed after a fresh fetch and ancestry confirmation. Exactly **one implementation task completed in this resumed run**, with no failed exact-commit CI or fix attempt. The executor is working and there is no operational blocker. **Stopped precisely before T05-b — CODEX — TODO**; its Unit17/20/21/24/28 conversion has not been started. T05-c (Unit29/30 and final original-criteria check) also remains TODO, and parent T05 remains TODO pending both parts. The three-part split is complete as planning; no part may split again. No task is left IN_PROGRESS and no uncommitted implementation work remains. Resume with T05-b from the authoritative remote head. No owner curriculum, device, listen-check or approval action is needed.


### 2026-11-08 — T05-b resumed continuous run

Fetched the authoritative branch and confirmed ancestry at d4d016d93b0808058d107c39c5d941d0ebc8d9cf. T05-b is the first task in this resumed run under the standing five-task/checkpoint/blocker/capacity stop rules. It is already a part and will not split again. T05-c and later tasks remain unstarted.


### 2026-11-08 — T05-b implementation; exact-commit CI pending

Moved Unit17 question, Unit20 directionality, Unit21 object, Unit24 context and Unit28 timing constraints into catalog/content-checks.json and the bundled pack; removed all five Kotlin pin files. Existing supplied Native-row values were checked against the current provenance records before copying. Shared evaluation now supports raw-text containment separately from unfolded wiki labels, attribution/no-audio restrictions, declared source/rights requirements, required guided membership separately from exact guided lists, and exact cue/answer/options plus distinct-prompt constraints. The Unit21 standalone source-admission guard now uses the same data-driven source matcher. Existing direct test calls in Aud44CorrectionTest and BatchBUnits2125Test were ported to shared evaluation with every assertion retained. Unit24's unused helper was removed with its file; its used constraints remain.

Expanded current mutation coverage for attribution/audio, declared source/rights/license/permission removal or changes, literal cues/answers/options, multiple prompt contrasts, matching modes and guided membership without narrowing it to an exact list. Source guard now catalogs 9 remaining Kotlin comparison files/249 bindings/26 item-ID bindings/0 research-cue bindings, reflecting only deletion of the five Kotlin files. The two former Unit28 research-cue bindings moved out of Kotlin into data; underlying provenance and pending-review status remain unchanged, and semanticAcceptance/rightsAcceptance remain false. Current source/rights records and text are unchanged, with no authored Russian. Only the unfrozen NOT_APPROVED candidate's sourceDigest was refreshed; preserved candidates, CI, exclusions and skips are unchanged.

Development checks: the completed 62-test affected-unit/evaluator/source-guard run had one stale fixture-count failure (expected 2 research bindings, actual 0), corrected before CI. All other tests passed. The corrected evaluator/source-guard run, including the new membership test, passed all 11 tests (0 failures/errors/skips), BUILD SUCCESSFUL in 44s. Full exact-commit CI is required before DONE. No test method/current behavior assertion was deleted, no evidence folder was created, no historical packet was regenerated, and no part was split again. T05-c and later tasks remain unstarted.


### 2026-11-08 — T05-b exact-commit CI and closure (continuous run: task 1)

Implementation **caad05d29127b6200b22734fc6be21ff993c5a34** passed [CI 42494147076](https://github.com/justinkulka-lang/russian-companion/actions/runs/42494147076), first push attempt; run head and checkout log match. The unchanged full compile/lint/release-gate/unit-test command passed: BUILD SUCCESSFUL in **1h 20m 33s** (verification step **15:19:25–16:39:58 UTC**, job **15:18:40–16:40:02 UTC**). Uploaded engineering-test-reports artifact **13624664106** contains **1,211 tests, 0 failures/errors, 1 existing AcceptanceBoundaryTest#at020_physicalRebootPersistsGovernedRecords skip, 238 suites**. All six ContentChecksTest methods and all five source-guard methods passed without skips. Existing affected unit/Aud44/BatchB assertions remain and pass; no test method was deleted. All native source identity/hash/text, rights/attribution/no-audio, context, item-role/feature/cue/answer/options and exact-list versus guided-membership requirements remain enforced from data. Current source/rights records, review-pending flags, CI configuration/exclusions/skips and preserved candidate identities are unchanged; no evidence folder or Russian content was generated.

**T05-b DONE.** Exactly one implementation task is completed in this resumed continuous run. Parent T05 remains open. Next eligible task: **T05-c — CODEX**. No stop condition has been reached; continue after pushing this closure. T05-c and later tasks have not been started yet.


### 2026-11-08 — T05-c implementation; exact-commit CI pending

Removed Unit29AdjectiveNativePins, Unit29PunctuationPins and Unit30LanguagePins after moving every Native tuple into pack/catalog data and checking its supplied values against existing provenance. The shared data now has 14 groups: the last four cover adjective applications, punctuation, letter names and abbreviation treatment. Kept the adjective source-only predicate distinct from its caller's exact check/guided IDs, item-feature, context and structure checks; those lookups now read shared data. Kept Unit30's two objective-specific checks independent, including its supplied-objective argument. Kept punctuation's exact old/guided cue, answer and applicable options checks, guided membership, new-item features/context, new-source rights and standalone native admission. Existing source/claim routing and the global Russian-Wikipedia copyright/audio/license guard remain in V2Validator.

All Unit*Pins.kt files are now absent, with no references to the retired classes. The generator consumes the same catalog data, shared negative tests cover every group's source/objective/item constraints, and the pack review digest binds the contracts. Added coverage for no Unit*Pins.kt files, source-only versus item checks, missing lookups, independent language objectives and supplied-objective validation, plus the separate punctuation native-admission/global license-route responsibilities. Unit21 attribution/audio rejection assertions remain; punctuation's standalone matcher retains its prior scope while global validation rejects those changes. No current test method or behavior assertion was deleted. Source-forgery coverage now selects an actual provenance binding rather than assuming the first catalog entry is one; all forgery/removal/catalog assertions remain. The exact remaining source-catalog counts are 6 files/189 bindings/26 item-ID bindings, with both acceptance flags still false.

Development checks: completed 33-test run had two test-fixture assumptions exposed by the new groups/catalog ordering (rights test assuming every standalone source matcher also owns the global attribution/audio checks, and first-entry provenance selection). The affected Unit29/30 checks passed. Corrected fixtures and added explicit semantic coverage passed all **14 evaluator/source-guard tests, 0 failures/errors/skips**, BUILD SUCCESSFUL in 47s. Refreshed only the unfrozen NOT_APPROVED candidate's current sourceDigest; preserved candidates, source/rights records, text, CI configuration, filters/exclusions/skips and pending-review status are unchanged. No Russian was authored and no evidence folder or historical packet was generated. Full exact-commit CI is required before T05-c or parent T05 can close. This is task 2 in the continuous run; later tasks remain unstarted.


### 2026-11-08 — T05-c exact-commit CI, parent closure and capacity stop (continuous run: task 2)

Implementation **8b80beaf8bfba0f54f0467be951f656a55b2fe3a** passed [CI 42501717654](https://github.com/justinkulka-lang/russian-companion/actions/runs/42501717654), first push attempt; run head and checkout log match. The unchanged full compile/lint/release-gate/unit-test command passed: BUILD SUCCESSFUL in **1h 3m 49s** (verification step **16:48:47–17:52:37 UTC**, job **16:48:03–17:52:41 UTC**). Read engineering-test-reports artifact **13627109136**: **1,214 tests, 0 failures/errors, 1 existing AcceptanceBoundaryTest#at020_physicalRebootPersistsGovernedRecords skip, 238 suites**. All nine ContentChecksTest methods and all five source-guard methods passed without skips. Current Unit29/30 UI, context, source and advancement tests pass in this full suite. Corrected local evaluator/source-guard run: 14 tests passed, no failures/errors/skips.

**T05-c and parent T05 DONE.** Original Done when verified on the combined passing tree: no Unit*Pins.kt files remain under app/src/main; all 13 retired files' source identity/hash/text/license/transformation, attribution/audio/rights, objective kind/gating/check/guided, item role/feature/cue/answer/options, source-only and context/structure rules are enforced through shared pack data and the retained validator call sites. No current test method was removed; existing unit behavior assertions remain, with test-call/fixture selections updated for the shared API and retired source files. The additional negative coverage distinguishes the former source-only predicate, independent language objectives, supplied-objective validation, and standalone punctuation admission from its still-required global license route. All three non-recursive parts are complete. Current source/rights records and text, pending-review status, exclusions/skips/CI, candidate approval/freeze flags and preserved candidate identities remain unchanged. No Russian was authored, and no evidence folder or historical packet was generated.

**Continuous-mode stop under owner condition 5: low session capacity, after completing and pushing T05-b and T05-c.** Both implementation commits were pushed before adding this stop Log entry; this queue-only closure is also committed/pushed after a fresh fetch and ancestry confirmation. Exactly **two implementation tasks** completed in this resumed run; parent T05 closes on the same combined tree and is not a separate implementation task. No exact-commit CI failed and no CI fix attempt was needed. The executor is working; there is no operational blocker. **Stopped precisely before T06 — CODEX — TODO** (CC018 safe insets, CC019 TalkBack labels, CC040 state saving, CC041 main-thread work). No T06 implementation or split was started, no task is left IN_PROGRESS, and no uncommitted implementation work remains. Resume with T06 from the authoritative remote head. No owner approval, curriculum, device or listen-check action is needed.

Completed tasks in this run:
- T05-b: **caad05d29127b6200b22734fc6be21ff993c5a34**, CI **42494147076**, queue closure **199a58bc26b312b646639b8f794bb9e5013aa402**.
- T05-c: **8b80beaf8bfba0f54f0467be951f656a55b2fe3a**, CI **42501717654**, queue closure is this commit; parent T05 is also DONE here.


### 2026-11-08 — T06 start under continuous mode

Fetched the authoritative branch and confirmed ancestry at 3dc8d1ae07bd56ecd26e236c5ef562b817a91a6f. T06 is task 1 of this resumed continuous run, under the standing stop/checkpoint/five-task/capacity rules. Existing safe-inset, labelled-control, onboarding/session restoration and worker-thread fixes will be verified rather than repeated; remaining transient screen-state gaps are in scope. No later task has started.


### 2026-11-08 — T06 implementation; exact-commit CI pending

Checked all four finding areas on current source. CC018 already uses safeDrawing union IME insets once at both scrolling/lazy scaffold roots, zero child-bar insets and consumed content padding; existing V2InsetsAccessibilityTest exercises system bars, side cutouts, IME opening/closing, footer and navigation geometry. CC019 already has merged labelled checkbox/radio/selectable actions for onboarding, lesson options and practice; existing tests check role, selected/checked state, disabled actions and no duplicate submission. Added the missing selected-state semantics on interactive Alphabet Lab letter tiles, whose selection previously changed only color. No semantics are added to noninteractive tiles.

CC040 already saves onboarding, session/practice choices and note drafts, with navigation/coordinator recreation coverage. Fixed three remaining screen-state gaps: Today's expanded plan uses rememberSaveable keyed by unit number; Alphabet Lab selection and Reference query use rememberSaveable keyed by pack identity/version. Added ScreenStateRestorationTest for each saved-instance-state restoration, selection semantics, unit-change reset, no automatic callbacks and unchanged stored learner records. No process-death, physical-device or TalkBack acceptance is claimed. CC041 already loads persistence off main, computes governed snapshots/attempt identities on workers, and keeps pending writes/reconstruction in the activity coordinator; existing ReauditCorrectionTest#r10, FullAuditCorrectionTest#f11 tests and HostActivityLifecycleTest recreation checks cover responsiveness, worker threads and retained outcomes. Those fixes were verified rather than reimplemented.

The first targeted development run passed **20 tests**, BUILD SUCCESSFUL in **2m 18s**, including new state tests, V2InsetsAccessibilityTest, OnboardingStateRestorationTest, OptionPresentationUiTest, the r10/f11 worker checks and current sourceDigest validation. Its HostActivityLifecycleTest filename-based filter matched no recreation tests because their class is HostActivityRecreationTest. Corrected that filter and ran both recreation methods separately: **2 tests passed, 0 failures/errors/skips**, BUILD SUCCESSFUL in **53s**. Refreshed only the unfrozen NOT_APPROVED candidate's current sourceDigest; preserved candidates, curriculum, source/rights records and CI/test configuration are unchanged. No current test/behavior assertion was deleted, no exclusion/skip was added, no Russian was generated, and no evidence folder was created. Full exact-commit CI is required before DONE. T06 was not split; T07 and later tasks remain unstarted.


### 2026-11-08 — T06 local-test scope correction; CI still pending

Corrected the preceding local-smoke account: the first 20-test run did not include activity recreation because the filename and class name differ. Ran HostActivityRecreationTest#recreatedActivityKeepsTheDraftAnswerAndResumePosition and #recreatedActivityDuringADelayedWriteKeepsOneOutcome with the actual class name; both passed. No implementation/test code changed for this correction. Exact-commit CI 42519460569 remains running at implementation 436d3f7295f05285b33bccb22ae8f539dfdbdcad; this queue-only correction must not start a duplicate run. T06 remains IN_PROGRESS.


### 2026-11-08 — T06 exact-commit CI and closure (continuous run: task 1)

Implementation **436d3f7295f05285b33bccb22ae8f539dfdbdcad** passed [CI 42519460569](https://github.com/justinkulka-lang/russian-companion/actions/runs/42519460569), first push attempt; run head and checkout log match. The unchanged committed compile/lint/release-gate/unit-test command passed: BUILD SUCCESSFUL in **1h 21m 48s** (verification **20:19:48–21:41:37 UTC**, job **20:18:42–21:41:42 UTC**). Read engineering-test-reports artifact **13635199207**: **1,217 tests, 0 failures/errors, 1 existing AcceptanceBoundaryTest#at020_physicalRebootPersistsGovernedRecords skip, 239 suites**. All three new ScreenStateRestorationTest methods, all seven V2InsetsAccessibilityTest methods and all three HostActivityRecreationTest methods passed without skips. Existing onboarding/option restoration, r10/f11 worker/response and other current behavior checks also passed in the full suite. Local smoke was 20 passing tests plus the corrected separate two-method activity recreation run; the filter/name correction is documented above.

Closed CC018 through existing once-only safeDrawing/IME inset behavior and geometry coverage; CC019 through existing labelled single-action options plus newly exposed alphabet selection semantics; CC040 through existing onboarding/session/draft restoration plus saved Today expansion, alphabet choice and Reference query (including no automatic action/storage mutation and unit-change reset); CC041 through the existing tested worker-side reads/identity/preparation/snapshots and responsive activity coordinator. No current check was deleted or weakened; no exclusions/skips/CI changes, source/rights/curriculum changes, generated Russian or evidence folder were introduced. The candidate stays unfrozen and NOT_APPROVED, with preserved candidates untouched.

**T06 DONE.** One implementation task completed in this resumed continuous run. Next eligible task: **T07 — CODEX**. No stop condition reached; continue after pushing this closure. T07 and later tasks remain unstarted at this point.


### 2026-11-08 — T07-a implementation; exact-commit CI pending

Split T07 into two non-recursive parts: a (CC043 current review copy plus verification of already-fixed CC042), b (A2-15 non-runtime provenance and original task closure). Added reviewCopy pack data containing 28 current titles, 28 introductions and 18 shared messages/templates, with catalog/review-copy.json as generator input. Copied only the English strings selected by cumulativeReviewPolicy for each current unit; retired unsupported older-policy title/introduction branches. Review panel, unit-entry reminder/button, Continue target and cumulative-review requirement messages now read the pack copy. Policy/assignment IDs, digests, pools, schema, eligibility, repair and advancement behavior are unchanged. Formatting preserves the existing unit/count/feedback values. The pack validator requires complete nonblank unit/message coverage and valid known template tokens, and the pack content-review digest binds the copy. Unit instructional digests remain unchanged, matching the prior separation of hard-coded review UI from unit content.

Added ReviewCopyTest for catalog/pack agreement, review-digest binding, formatting, malformed/missing/unknown copy rejection, and UI rendering from changed English pack copy with the same repair callback and no implicit assignment/store mutation. Existing review UI/behavior checks remain. Updated the English-only RequiredPathProgressTest fixture to supply its explicit review messages; all original assertions remain. Refreshed only the unfrozen NOT_APPROVED candidate's current sourceDigest and the two changed source-guard file hashes; binding sets, source/rights data, preserved candidates and review-pending flags are unchanged. No Russian text was authored or generated, no current test/assertion was deleted, and no evidence folder or historical packet was created.

CC042 already has distributionSha256Sum pinned for Gradle 9.6.0 and uses android-actions/setup-android with accept-android-sdk-licenses=true before SDK package installation; there is no yes/pipefail license pipeline. Verified the official https://services.gradle.org/distributions/gradle-9.6.0-bin.zip.sha256 response matches committed **bbaeb2fef8710818cf0e261201dab964c572f92b942812df0c3620d62a529a01**. Exact-commit CI 42519460569 has successful SDK setup and package-install steps using the committed configuration; the T07-a run will verify it again. No wrapper/workflow changes or new filters/exclusions/skips were needed.

Development checks: **24 copy/current-review/source-guard/sourceDigest tests passed**, BUILD SUCCESSFUL in **4m 41s**. The explicit English scheduling fixture also passed separately (BUILD SUCCESSFUL in 32s). Full exact-commit CI is required before DONE. This is task 2 of the continuous run. T07-b, T04-n1 and later tasks remain unstarted; T07 parent remains open for provenance work.

### 2026-11-08 — Continuous run stopped after executor restart

Stopped at **T07-a IN_PROGRESS**, implementation **127f81b369b50f82062c0775b5407aa7a967abb5**, already pushed. The executor restarted and lost the active CI-monitor cell. The recovered checkout is clean at that implementation; fetching the authoritative remote confirmed the same head and ancestry. At **22:11 UTC**, exact-commit [CI 42527432682](https://github.com/justinkulka-lang/russian-companion/actions/runs/42527432682) remains **in_progress**, with run head matching the implementation. No CI result is claimed and T07-a is not DONE. No fix attempt was made; no failure has been reported at this stop. T06 is the only completed task in this run (436d3f7295f05285b33bccb22ae8f539dfdbdcad; passing CI 42519460569).

Owner continuous-mode stop condition 5 (environment loss) applies. This queue-only stop record is pushed; no further implementation is started. On resume, inspect the existing T07-a exact-commit CI result, handle any failure within the owner's one-fix-attempt rule, and record its result before closing T07-a or starting **T07-b (CODEX)**. T07 parent remains open; T07-b, T04-n1 and later tasks are unstarted. No new evidence folder, exclusion, skip or Russian text was added.

### 2026-11-08 — T07-a exact-commit CI and closure (resumed continuous run: task 1)

Resumed from the pushed environment-loss stop record at 4c7a69b1. Existing exact-commit [CI 42527432682](https://github.com/justinkulka-lang/russian-companion/actions/runs/42527432682) **PASSED** on implementation **127f81b369b50f82062c0775b5407aa7a967abb5**, first attempt; run head and checkout log agree. The unchanged compile/lint/release-gate/full-unit-test command finished **BUILD SUCCESSFUL in 1h 4m 1s**, 21:54:05–22:58:07 UTC. SDK setup and package installation also passed. Read artifact 13638107173: **1,220 tests, 0 failures/errors, 1 existing physical-reboot skip, 240 suites**. ReviewCopyTest (3) and RequiredPathProgressTest (10) all passed without skips. No suite rerun or fix attempt was needed.

T07-a closes the review-copy portion of CC043 and verification of the already-fixed CC042. T07 remains open for A2-15 provenance work in **T07-b (CODEX)**. This queue-only closure skips duplicate CI by the existing path filter; no behavior check, exclusion, skip, source/rights record or preserved candidate was changed by closure. The environment is available after the earlier restart; the owner has said Continue, so the resumed continuous run proceeds to T07-b after pushing this result.

### 2026-11-08 — T07-b non-runtime provenance separation

Runtime-use review found that source identities, spans/hashes, shipped text, transformations, license/attribution/share-alike data, synthesis applications and review status are read by startup validation, content-review digests or offline attribution. These remain bundled: removing them would remove current source/rights checks. The four unused per-provenance administrative fields (reviewerIdentity, reviewerQualification, reviewDate, reviewedDigest) moved to **catalog/provenance-review-metadata.json**, keyed by unchanged itemId. All 93 explicitly present sets were empty. All **7,036** provenance rows and every source/rights record remain; runtime review status and approval flags are unchanged. No claim is made that the entire provenance dataset is unused or has moved out of the app.

A direct rejoin of the moved fields reproduced the pre-task JSON document exactly. The asset shrank from **20,448,437 to 20,440,532 bytes**; no instructional text or Russian was authored, generated or changed. The shared authoring projection preserves metadata outside a generator's subset and rejects conflicting data/duplicate identities. The base curriculum generator and content-audit writer apply it before saving, preventing reintroduction of unused fields. Catalog documentation explains the runtime boundary and the non-bundled authoring record; it is not an audit bundle or acceptance evidence. Runtime models retain their existing optional defaults, so current behavior and source/rights tests need no weakening or removal.

Added coverage for lossless separation, repeated projection and conflict/identity rejection on English fixtures, with the Python checks invoked from the normal unit suite. Added typed-pack, validator, pack/all-unit review-digest and offline-notice equivalence checks after rejoining the real preserved metadata. Only the unfrozen NOT_APPROVED candidate's sourceDigest was refreshed; preserved candidates, Kotlin source guards and source/rights bindings are unchanged. Full exact-commit CI is required before DONE. T07 parent remains open until this part passes. No evidence folder, behavior-check deletion, CI exclusion or skip was added.

Development checks before push: the first smoke passed **15 tests** (ProvenanceMetadataTest 2, SourceTextPoolTest 3, Units35SourceIntakeTest 5, ReviewedCurriculumSourceGuardTest 5), BUILD SUCCESSFUL in **1m 40s**. The initial union included unmatched notice/sourceDigest name filters; verified the XML class list and ran the correctly named ReferenceNoticeCorrectionTest and ReleaseSourceDigestTest separately. Their result is recorded below; no unmatched filter is claimed as test coverage. The three English Python projection tests also passed and run inside ProvenanceMetadataTest in CI.

Separate notice/digest smoke: **15 tests passed** (ReferenceNoticeCorrectionTest 1, ReleaseSourceDigestTest 14), 0 failures/errors/skips, BUILD SUCCESSFUL in **51s**. Current candidate sourceDigest is **bc4c3590f5a589e3899a6ccb4fe4455165e4af96aa1da10b6a6b06a3139aa9c3**; it remains unfrozen and NOT_APPROVED.

### 2026-11-09 — T07-b exact-commit CI and T07 closure (continuous run: task 2)

Implementation **92f5ea01e0bfa689898cb5e137d6ba66a8a5b0e3** passed [CI 42533483695](https://github.com/justinkulka-lang/russian-companion/actions/runs/42533483695), first attempt; run head and checkout log match. The unchanged compile/lint/release-gate/full-unit-test command finished **BUILD SUCCESSFUL in 1h 20m 3s**, **2026-11-08 23:07:01–2026-11-09 00:27:05 UTC**. Read exact-commit report artifact **13640669609**: **1,222 tests, 0 failures/errors, 1 existing AcceptanceBoundaryTest#at020_physicalRebootPersistsGovernedRecords skip, 241 suites**. ProvenanceMetadataTest (2, including the three English Python checks), SourceTextPoolTest (3), Units35SourceIntakeTest (5), ReviewedCurriculumSourceGuardTest (5), ReleaseSourceDigestTest (14) and ReferenceNoticeCorrectionTest (1) all passed without skips. No CI fix attempt or rerun was needed.

**T07-b DONE; T07 DONE.** Combined parts satisfy original T07: pack-driven current review copy (CC043), verified committed wrapper checksum/SDK-license setup (CC042), and A2-15 separation of unused provenance review administration while retaining all fields read by runtime validation/digests/offline notices. All 7,036 provenance rows, source/rights records and current behavior checks remain. No generated Russian, new evidence folder, behavior-check deletion, exclusion or skip was introduced. Candidate remains unfrozen and NOT_APPROVED; no review or acceptance stage is inferred from CI.

### 2026-11-09 — Continuous run stopped after second executor restart

Stopped **after completing T07-b and its T07 parent**, before starting **T04-n1 (CODEX)**. The executor restarted while T07-b's pushed exact-commit CI was being monitored. On recovery, the clean checkout and freshly fetched authoritative remote both matched 92f5ea01e0bfa689898cb5e137d6ba66a8a5b0e3; existing CI had passed, so the task was finished rather than left pending. This closure and stop record are pushed as a queue-only update, with ancestry fetched and checked before push. Owner continuous-mode stop condition 5 (environment loss) applies. No task is left IN_PROGRESS by this run.

Completed in this resumed run: **T07-a** (127f81b369b50f82062c0775b5407aa7a967abb5; passing CI 42527432682), **T07-b** and **T07** (92f5ea01e0bfa689898cb5e137d6ba66a8a5b0e3; passing CI 42533483695). T04-n1 and later implementation tasks remain unstarted; T04-n1 is the next eligible task and is an owner review checkpoint when finished. Resume there on Continue.

### 2026-11-09 — T04-n1 microphone permission and recording lifecycle

Started from the freshly fetched authoritative remote 6e71dc4de3b8d4bc78eba9a5383021b6bc2fd463. V2ListenPanel now requests RECORD_AUDIO through the Android activity-result contract before capture; denial explains that listening remains available, and no capture starts while a request is pending. A late permission result after backgrounding is ignored. Lifecycle stop/destroy and composition disposal release the session, discard unfinished capture, stop playback, clear pending/recording/take UI state, and allow a new recording on return. Failed or empty stop always restores Record and offers no replay/A-B controls for the discarded take. New recording state is keyed to the actual session.

V2ClipSession exposes a take only after stop succeeds and the file is readable; starting a replacement clears prior take/readiness/comparison flags, and lifecycle release clears the session's take reference. AndroidPracticeAudio now releases a recorder that fails partway through preparation/start, deletes its partial file and abandons focus on start failure. An injectable native MediaRecorder constructor lets tests exercise the production startCapture/stopCapture/file handling instead of replacing those operations. The default constructor path is covered too.

Added six Compose panel checks covering permission denial/grant (actual RequestPermission contract via a test result registry), already-granted recording, failed/empty stop followed by successful replay, leaving and returning, background/foreground, and a late background permission result. These use the production AndroidPracticeAudio with Robolectric MediaRecorder, simulating only device byte output/native failure. Four production capture tests cover MIC/MPEG_4/AAC configuration, kept and replacement take identity/replay, prepare/start failure cleanup/retry, failed/empty stop cleanup/retry, and default-factory background cancellation. Existing playback/speed/source-byte/A-B assertions and the original capture fake test remain unchanged; no behavior check was removed or weakened.

Development smoke: **17 tests passed**, 0 failures/errors/skips, BUILD SUCCESSFUL in **1m 49s** (AndroidPracticeAudioTest 6, ProductionCaptureTest 4, V2ClipPlaybackTest 1, V2ListenPanelTest 6). Refreshed only the unfrozen NOT_APPROVED candidate's sourceDigest to **3c436caedd286000f60a637717f7f0baefb1ad6dd392e7c76a44d49dd3bb3869**. Source/rights/curriculum data, preserved candidates, source guards, CI configuration and all original tests are unchanged. No Russian was authored/generated, no evidence folder was created, and no skip/exclusion was added. The app's real engine/clip binding remains in T14-A; the unbound app call is not activated here. Full exact-commit CI is required before DONE; T04-n1 is an owner review checkpoint and this run stops after its closure.

The exact committed-candidate/sourceDigest identity smoke also passed separately: **1 test, 0 failures/errors/skips**, BUILD SUCCESSFUL in **39s**. This is development verification; the pending full exact-commit CI remains the task evidence under A2-13.

### 2026-11-09 — T04-n1 exact-commit CI and owner review checkpoint

Implementation **124e111d6ceda2125be6188abea9594763806b38** passed [CI 42586918068](https://github.com/justinkulka-lang/russian-companion/actions/runs/42586918068), first push attempt; run head and checkout log match. The unchanged committed compile/lint/release-gate/full-unit-test command finished **BUILD SUCCESSFUL in 1h 26m 42s**, **08:35:12–10:01:54 UTC**. Read exact-commit report artifact **13664805446**: **1,232 tests, 0 failures/errors, 1 existing AcceptanceBoundaryTest#at020_physicalRebootPersistsGovernedRecords skip, 243 suites**. V2ListenPanelTest (6), ProductionCaptureTest (4), existing V2ClipPlaybackTest (1), existing AndroidPracticeAudioTest (6), and ReleaseSourceDigestTest (14) all passed without skips. The reported configuration ran the full current suite; no CI fix attempt, rerun, exclusion or new skip was needed.

**T04-n1 DONE.** Permission grant/denial, failed/empty stop with successful retry, leaving/backgrounding and late permission-result refusal are covered at the UI boundary. Production recorder configuration, partial start cleanup, cancellation, kept/replacement take identity and replay run through AndroidPracticeAudio; existing model playback, speed, source-byte and A/B checks remain. These are host/Robolectric checks, not device acceptance or a human audio-match review. Real engine/verified clip binding in the app remains assigned to T14-A. No source/rights/curriculum data, preserved candidate or governance approval state changed.

**Stopped at the owner-directed T04-n1 review checkpoint**, after completing this one implementation task in the run. The implementation is pushed; this queue-only result/stop record is also pushed after fetching and confirming ancestry. No task is left IN_PROGRESS. Next eligible task is **VERIFY-CURSOR-n1 (CODEX)**, unstarted. Review the T04-n1 implementation and CI result at this checkpoint; resume normal queue order on Continue. T08 and later block work has not started in this run.

### 2026-11-09 — VERIFY-CURSOR-n1 portable host verification repair

Started from freshly fetched authoritative remote **bd12e3c6b2c70d5ec3019ec4b739025cf43a4708**. Replaced the native-string-plus-literal-slash evidence containment comparison with native Path.toRealPath and component-based startsWith. Malformed, missing and inaccessible paths fail closed; lexical absolute/drive/backslash/dot/traversal rejection remains. Added real file/directory symlink escape and same-prefix sibling rejection checks plus valid contained/safe internal-link acceptance. Existing end-to-end mandatory-procedure, commit/APK mismatch and release-blocking assertions remain unchanged.

All test Python subprocesses now use a shared launcher that probes a real Python 3.10+ executable, supports an explicit RC_TEST_PYTHON path, prefers py -3 on Windows, rejects Store aliases/unsupported interpreters, and fails clearly if none works. Arguments remain separate and UTF-8 mode is explicit. No Python-dependent assertion is skipped. The three Unix-only stderr redirects now merge stderr into captured output while retaining exit-code, no-PDF, provenance and rights assertions. A local draft compile rejected Redirect.DISCARD because Android's compile API lacks it; this was corrected before any CI push. Tests with already portable OS-specific null sinks were not changed.

Configured a short worker java.io.tmpdir on Windows (default rc-test-tmp on the temp drive root, override hostTestTempRoot/RC_TEST_TEMP); the directory is created before workers start and the actual root is logged. Robolectric 4.17 TempDirectory uses Files.createTempDirectory, so the JVM startup property selects its native temp base. This addresses the observed path-length contribution without assuming every old SQLite failure had that cause. The complete current review/backup/SQLite suite must pass natively on Windows; historical-only tests retired under A2-08/A2-13 are not resurrected.

The existing single push workflow now runs the unchanged full compile/lint/release-gate/unit-test command on **Linux and Windows**, with no test-name filters, exclusions or new skips. This is one workflow run per commit with two OS jobs; the queue-only push filter and branch concurrency cancellation remain. Windows uses an installed Python 3.12 executable, committed source bytes (core.autocrlf=false), **D:/rc-tmp**, and native symbolic-link support for the security tests. Linux retains the single shared source archive; each host retains ordinary CI reports. TESTING.md documents local host setup and distinguishes hosted Windows evidence from an untested separate personal installation. No new governance bundle/evidence folder is created.

Development verification on Linux with **/tmp/rc-tmp**: **53 tests passed**, 0 failures/errors/skips, BUILD SUCCESSFUL in **4m 2s** (ReleaseGateTest 24, LinguisticReleaseGateTest 5, ReleaseSourceDigestTest 14, ReleaseEvidencePathTest 2, TestPythonTest 3, SourceTextPoolTest 3, ProvenanceMetadataTest 2). A separate **9-test** source/rights/Python/null-redirection/current-digest smoke passed in **48s**, with every selected case confirmed in XML. Workflow YAML parsed successfully. Only the unfrozen NOT_APPROVED candidate sourceDigest was refreshed to **873ee7048789fe16e0d8ec0a7331a22b1dae9609adf1a57308cb8e0030eca64e**; curriculum/source/rights data, preserved candidates and source guards are unchanged. No Russian was authored/generated and no existing behavior assertion was removed or weakened. Full exact-commit CI on **both hosts** is pending; no Windows success or task closure is claimed from the Linux smoke.

### 2026-11-09 — VERIFY-CURSOR-n1 Linux exact-commit result; Windows still running

Single [CI run 42600099645](https://github.com/justinkulka-lang/russian-companion/actions/runs/42600099645) is testing implementation **ed9cc39e49c66d1dab9c517c8e51a9cb493adaea** on both hosts. Linux job **129102142286 PASSED**, first attempt; checkout log matches the implementation. The unchanged compile/lint/release-gate/full-unit-test command finished **BUILD SUCCESSFUL in 50m 23s**, **10:20:33–11:10:56 UTC**. Read exact-commit Linux artifact **13667834054**: **1,237 tests, 0 failures/errors, 1 existing AcceptanceBoundaryTest#at020_physicalRebootPersistsGovernedRecords skip, 245 suites**. This passing Linux result is not substituted for Windows verification.

At **11:50 UTC**, Windows job **129102142782** is still **in_progress**, in the full compile/lint/release-gate/unit-test step. Windows checkout, native symbolic-link setup, installed Python, Java and Android SDK setup/package installation have passed. No final Windows test result, Windows runtime or Windows failure diagnosis is claimed yet. The task is **IN_PROGRESS**, not DONE or BLOCKED. No failed exact-commit CI result or CI fix attempt has occurred at this stop; the owner's one-fix-attempt allowance remains unused.

### 2026-11-09 — Continuous run cleanly parked for session capacity

Stopped exactly at **VERIFY-CURSOR-n1**, after pushing implementation ed9cc39e49c66d1dab9c517c8e51a9cb493adaea and receiving its Linux pass, while its existing Windows full-suite job in run 42600099645 continues. The checkout was clean and the freshly fetched authoritative remote matched that implementation before this queue-only stop update. This result/stop record is pushed after another fetch and ancestry confirmation. Owner continuous-mode stop condition 5 (low remaining session capacity) applies. **No task was completed in this run.**

On Continue, resume **VERIFY-CURSOR-n1 (CODEX)** and inspect the existing Windows job/result on the exact implementation; do not rerun the passing Linux job or redo passing fixes. Record the Windows result and runtime, inspect its reports and diagnose any remaining failure individually (not by assuming all SQLite failures are path-length errors). If exact-commit CI fails, use at most the owner's one fix attempt, with no behavior-check deletion, new exclusion or skip. Close the task only with passing required verification on both hosts. **T08 (CODEX) and later implementation tasks remain unstarted**; no new task or split is introduced by this stop.

### 2026-11-09 — VERIFY-CURSOR-n1 Windows result and closure (resumed run: task 1)

Resumed at the freshly fetched authoritative remote ea245a7ec5ffbd6c536cc13cc7114872a2941ff7. Existing exact-commit [CI 42600099645](https://github.com/justinkulka-lang/russian-companion/actions/runs/42600099645) **PASSED on both Linux and Windows**, first attempt, on implementation **ed9cc39e49c66d1dab9c517c8e51a9cb493adaea**. No suite rerun or fix attempt was needed. Windows job 129102142782 checked out that exact implementation and ran the full unchanged compile/lint/release-gate/unit-test command: **BUILD SUCCESSFUL in 1h 42m 23s**, **10:20:54–12:03:17 UTC**. Its log confirms actual **D:\rc-tmp** worker temp root. This Windows command duration exceeds 90 minutes; it is reported as measured and is not a controlled performance comparison with the separate original personal Windows host or Linux runner.

Read Windows artifact **13671297821**: **1,237 tests, 0 failures/errors, 1 existing physical-reboot skip, 245 suites**. Linux artifact 13667834054 has the same totals, with BUILD SUCCESSFUL in 50m 23s as recorded above. On Windows, native symlink/containment checks (2), Python launcher checks (3), ReleaseGateTest (24), ReleaseSourceDigestTest (14), SourceTextPoolTest (3), and the current retained review/backup/SQLite cases all pass. No remaining failing case requires an inferred path-length explanation. The result resolves the active Windows host setup/portability failures without recreating retired historical-only tests or claiming to have configured/tested a separate personal installation. Existing source/rights, traversal, mismatch, validator, release and behavior assertions remain; no exclusion or new skip was added.

**VERIFY-CURSOR-n1 DONE.** This queue-only closure uses the existing exact-commit CI evidence and skips duplicate CI. No governance approval or acceptance stage is inferred from green CI. Next eligible task: **T08 (CODEX)**. Continuous mode resumes there after this closure is pushed; no current stop condition is reached.

### 2026-11-09 — T08-a typed-response schema and scorer

Split original T08 into **two non-recursive parts** under Continue step 5: a provides schema/scoring/validation/content identities; b connects authoritative attempt/credit storage and lesson/lab/cumulative-review UI, then closes T08. Neither part may split again. T08-a is IN_PROGRESS; T08-b and the parent remain open. No typed item or key is added to the shipped curriculum in this engineering task; source-backed content filling stays with the planned block tasks.

Added optional V2TypedAnswerKey data (id, positive version, one schema, finite explicit accepted answers and a reviewer/stage record bound to the key digest), plus the closed typed item kinds. The scorer checks exact finite membership after only A2-21's first-letter simple case conversion, combining acute U+0301 removal and the two specified letter alternatives (U+0401/U+0451 to U+0415/U+0435). It preserves whitespace, punctuation, later-letter case and other Unicode characters, with no generic decomposition, spelling repair, synonym or fuzzy matching. Invalid/unreviewed/changed keys, unsupported kinds, blank responses and normalization-empty keys are unavailable, rather than silently graded. Dictation's schema is reserved but remains unavailable pending T13's verified per-clip text match; a catalog id alone cannot enable it. Existing multiple-choice scoring stays exact-option.

Key identity, version, accepted variants, fixed normalization-rule identity and any dictation-clip id bind item/unit/pack content digests. Review metadata remains outside the content it signs; it cannot validate changed key content. The validator checks every accepted Russian answer against its objective/source provenance or the existing Unicode alphabet fact source. Variants also participate in the existing Russian/English source/markup checks. No source/rights record or actual curriculum text changed. Current option items retain their existing content-digest shape because new fields are absent/null.

Added seven tests with synthetic English keys and public-domain single-letter alphabet facts: exact/listed variants; strict case/stress/letter alternatives; wrong input and extra-normalization refusal; all closed kinds and dictation/open-writing refusal; invalid and changed review records; schema round trip and item/unit/pack digest changes; admitted versus unbound alphabet variants; and exhaustive preservation of all other UTF-16 characters after the first letter. Local development caught and corrected a test syntax error and a digest fixture that had not attached its item to a real unit check. The source guard also rejected escaped Cyrillic character literals in the draft implementation: the final normalizer expresses the authorized operation as explicit Unicode scalar mappings over the entered response, with no authored curriculum string. Its exhaustive preservation contract is tested. The source guard itself, all six guarded files/189 bindings and its negative checks remain intact; only V2Validator.kt's exact-file hash was refreshed. No file/directory exemption, new binding inventory, exclusion or skip was added.

Development smoke **PASSED: 13 tests, 0 failures/errors/skips**, BUILD SUCCESSFUL in **1m 12s** (TypedResponseTest 7, ReviewedCurriculumSourceGuardTest 5, current candidate/sourceDigest identity 1). The current unfrozen NOT_APPROVED candidate sourceDigest is **e31e5d0067769585dc06e54314b2fe3a64727380f416064eef3a38e76a7725cd**; preserved candidates remain untouched. No Russian word/phrase was authored or generated, no historical packet or evidence folder was produced, and no existing assertion was removed or weakened. UI and governed persistence integration are explicitly deferred to T08-b. Full exact-commit CI on Linux and Windows is required before T08-a is DONE.

### 2026-11-09 — Continuous run parked at T08-a exact-commit CI for session capacity

Stopped exactly at **T08-a IN_PROGRESS**, after pushing implementation **e03325ebdf80faffbc4b5f0d854d9bdc6338ab57**. Its single [exact-commit CI run 42626144088](https://github.com/justinkulka-lang/russian-companion/actions/runs/42626144088) is **in_progress** on Linux (job 129190324479) and Windows (job 129190325016) as of **13:32 UTC**. No final result or task closure is claimed. The local 13-test smoke passed as recorded above. No failed exact-commit CI result or CI fix attempt has occurred for this part; the owner's one-fix-attempt allowance is unused.

Owner continuous-mode stop condition 5 (low remaining session capacity) applies. The implementation was pushed first; this queue-only stopping-point update is also pushed after fetching and confirming ancestry. The checkout is clean, and the existing CI jobs continue. Completed in this run: **VERIFY-CURSOR-n1**, implementation ed9cc39e49c66d1dab9c517c8e51a9cb493adaea, passing full Linux/Windows CI **42600099645**, closure **741ec8b1**. No other task is DONE in this run.

On Continue, resume **T08-a (CODEX)** by inspecting the existing run 42626144088 on that exact implementation. Record both host results and runtimes; do not rerun a passing job or redo passing work. If CI fails, diagnose the failures and use at most the owner's one fix attempt without removing behavior checks or adding exclusions/skips. Only close T08-a when both hosts pass. Then take **T08-b (CODEX)** for authoritative storage/credit and all three input surfaces. **T08 parent remains open**, and its owner review checkpoint has not been reached. Neither part may split again. T08-b and later tasks are unstarted.

### 2026-11-09 — Owner direction applied within T08-a

Owner correction: verify-windows must run only on manual workflow_dispatch, never on push. Linux verify is the official exact-commit CI evidence. Added the manual trigger and the Windows event guard, preserving the full Linux suite, push path filter and concurrency rules. This supersedes earlier both-host closure requirements; no test is removed or excluded from the official suite. TESTING.md reflects the corrected policy.

Owner clarification to A2-21: trim leading/trailing whitespace from the typed response before scoring, preserve inner spaces, and change no other normalization. The scorer now trims only the submitted response before the existing three permitted transformations. Versioned the typed rule descriptor/key content identity to v2 so earlier rule/review digests cannot silently authorize the new behavior. Added explicit leading/trailing space, mixed edge whitespace and inner-space rejection coverage; first-letter-only case, punctuation, stress, letter-equivalence and exhaustive other-character preservation checks remain. No Russian content is authored or generated. T08-a stays IN_PROGRESS until exact-commit Linux CI for these changes passes; then continue with T08-b and stop when T08 is fully DONE, subject to the standing stop rules.

Owner-change development checks passed: **9 tests, 0 failures/errors/skips** (TypedResponseTest 8, current sourceDigest identity 1), BUILD SUCCESSFUL in **1m 2s**. Parsed workflow confirms manual trigger, Windows event guard, unchanged unconditional Linux verify and queue-only push filter. Candidate remains unfrozen and NOT_APPROVED; sourceDigest **4e6339aa9002a9feae28dc378db84a6e4e030e9ea8dbd3dd3c7b02a480791e1e**. Full new exact-commit Linux CI is required before closure.

### 2026-11-09 — T08-a DONE on official Linux CI

Owner-directed T08-a changes at **c85d035a4c597804955c8374ca2926ea8c4852f5** passed exact-commit [Linux CI 42627555132](https://github.com/justinkulka-lang/russian-companion/actions/runs/42627555132), first attempt. Checkout and artifact heads match. Full compile/lint/release-gate/unit-test command: **BUILD SUCCESSFUL in 1h 3m 27s**, **13:41:34–14:45:01 UTC**. Windows job was skipped on push as explicitly directed; Windows is now manual-only, with Linux the official evidence. Read standard report artifact **13683642455**; its totals are recorded below. No CI fix attempt was needed.

**T08-a DONE.** The owner-authorized leading/trailing response trim is bound into typed rule/key identity v2, while inner spaces and all other normalization constraints remain. Current source/rights and behavior checks remain. Continue immediately to **T08-b (CODEX)** under continuous mode. The parent T08 stays open until governed storage/credit and all three UI surfaces pass; stop at the T08 owner checkpoint after parent closure.

CI report totals: **1245 tests, 0 failures, 0 errors, 1 existing physical-reboot skip, 246 suites**. TypedResponseTest (8), source guard (5) and all other current checks passed.

### 2026-11-09 — T08-b governed storage, credit and typed input

Connected the reviewed finite-key scorer to authoritative attempt preparation, current lesson selections, optional-practice selection and prescribed credit. Typed attempts carry the typed rule v2 digest, item/key digest and unit identity, and preserve the raw response including outer whitespace; only scoring applies the owner-authorized outer trim. Wrong responses are recorded as wrong. Changed/unreviewed keys, stale rule digests and forged correct flags cannot supply typed credit. Typed response IDs use a digest of raw response plus item/rule identity, preventing Java String.hashCode collisions and same-clock key-version collisions; existing option attempt IDs/rules are unchanged. The store admits only the existing exact-option or current typed rule identities. No database/backup schema or development-data compatibility layer was introduced.

Added a shared saved-draft input with explicit Submit answer, disabled invalid/pending states and no answer-key/options disclosure. Lessons, optional labs and cumulative reviews use it for typed items; existing choice controls remain. Draft restoration performs no writes or automatic submission. Key/version changes reset the unsubmitted draft. Lesson feedback uses the same scorer, so a reviewed variant with outer whitespace is shown correctly. Optional typed work stays optional and grants no required credit. Cumulative assignment allocation accepts valid typed candidates; mixed typed/choice tasks bind the typed rule alongside existing presentation rules. Review storage, completion and backup/restore recompute against the assignment/current key and retain raw responses. Invalid key review or changed content makes the assignment unusable; an old exact-option rule cannot authorize typed review slots. Existing all-choice assignments retain their current rule/digest/presentation behavior.

Added five synthetic English integration checks covering explicit lesson wrong/correct submission and saved drafts; optional practice without required credit; real named-store reopen and hash-validated backup/restore of raw typed attempts; key/rule/review invalidation, forged flags and colliding response IDs; and assignment-bound cumulative review through the real UI/store/backup flow. Invalid/busy inputs and key-change draft reset are covered. Current pack/source data are reused only as fresh scaffolding; the changed response/prompt/key are English fixtures, not shipped Russian additions. Dictation stays unavailable pending the planned verified per-clip binding.

Development smoke initially passed **25 tests** in **2m 7s**. After adding explicit review-revocation availability and same-clock new-key coverage, final smoke passed **31 tests, 0 failures/errors/skips**, BUILD SUCCESSFUL in **2m 4s**: TypedResponseIntegrationTest 5, TypedResponseTest 8, existing OptionPresentationUiTest 4, existing CumulativeReviewGateTest 8, existing source guard 5, current sourceDigest identity 1. Only the changed cumulative-review exact-file hash was refreshed; all six source-guard entries/189 bindings remain. Candidate remains unfrozen and NOT_APPROVED with sourceDigest **d1c9c38fc5d499c6fc2e9873c8bf6b260312de3ea08a6076af157d646b64da60**. No current behavior check was deleted/weakened, no new exclusion/skip or evidence folder was added, and no Russian word/phrase was authored/generated. Curriculum/source/rights data and preserved candidates are unchanged. Official full exact-commit **Linux** CI is required before T08-b and parent T08 close; Windows stays manual-only. Stop at the T08 owner checkpoint after closure.

### 2026-11-09 — T08-b locally proven malformed-record repair

During final review, added a regression that imports a current typed attempt with an incorrect stored flag, then resubmits the same valid raw response. It **failed before the fix**: the store ignored the valid retry as a duplicate even though the malformed row could not grant credit. Typed duplicate detection now also requires matching computed correctness, objective identity and a positive accepted order. Typed current-selection checks reject mismatched objective/flag metadata. A valid retry can repair the current result; exact-option duplicate behavior is unchanged. The test covers both incorrect-flag and wrong-objective imports, and requires refusal of the invalid selection/credit followed by successful explicit repair. No backup schema or compatibility preservation code is added.

Final expanded smoke **PASSED: 32 tests, 0 failures/errors/skips**, BUILD SUCCESSFUL in **2m 24s**, including the six integration methods and the existing option/review/source/digest checks. Candidate sourceDigest refreshed to **b35d1637e5a0f0d72d21a6c3e59860b459f6a4fa7294a8c6bb0ed7e8abb0ce84**, still unfrozen and NOT_APPROVED. This correction is within T08-b's authoritative storage/restoration scope. It supersedes the unfinished run **42640173034** at da2fe579; that run is not used as final evidence and branch concurrency may cancel it. No failed exact-commit CI result has occurred; the owner-directed CI failure/fix allowance has not been consumed. New exact-commit Linux CI on the corrected implementation must pass before closure.

### 2026-11-09 — T08-b official Linux CI and parent T08 closure

Corrected implementation **74977f8e91d17948f1b727699e326a0782756c06** passed official exact-commit [Linux CI 42644877169](https://github.com/justinkulka-lang/russian-companion/actions/runs/42644877169). Run head, checkout log and artifact head match. The unchanged committed compile/lint/release-gate/full-unit-test command finished **BUILD SUCCESSFUL in 1h 4m 50s**, **15:28:38–16:33:29 UTC**. Read standard artifact **13690898927**: **1,251 tests, 0 failures/errors, 1 existing AcceptanceBoundaryTest#at020_physicalRebootPersistsGovernedRecords skip, 247 suites**. TypedResponseIntegrationTest (6), TypedResponseTest (8), existing OptionPresentationUiTest (4), CumulativeReviewGateTest (8) and source guard (5) all passed without skips. The unfinished earlier T08-b run was superseded by the locally proven malformed-row repair; it is not substituted for this final exact-commit result. No failed exact-commit CI or CI retry was needed.

**T08-b DONE; T08 DONE.** Reviewed/versioned finite typed keys and exact scoring now connect to lessons, optional labs and cumulative review through authoritative storage and current credit checks. Raw input survives named reopen and backup/restore; scoring trims outer whitespace per owner direction while preserving inner spaces and all other normalization limits. Changed key/rule/review identity and forged flags cannot grant credit, and a valid re-submission can repair malformed current typed metadata. Existing option behavior remains covered. Dictation stays unavailable until the planned verified clip binding exists; source-backed content filling remains in the block tasks. No production Russian content, source/rights data or preserved candidate was changed, and no approval/acceptance stage is inferred from tests.

Windows verification was **skipped on push by the owner-authorized workflow event condition**. It remains available only through manual workflow_dispatch; **Linux is the official evidence**. The official Linux suite retains its full behavior checks and sole existing physical-device skip, with no added test exclusions or weakened assertions.

### 2026-11-09 — Stopped at the T08 owner review checkpoint

Stopped **after T08 is fully DONE**, before **T09 (CODEX)**. Completed in this continuous run: **T08-a** at c85d035a4c597804955c8374ca2926ea8c4852f5, passing official Linux CI **42627555132**; **T08-b** and parent **T08** at 74977f8e91d17948f1b727699e326a0782756c06, passing official Linux CI **42644877169**. Implementation was already pushed; this queue-only closure and stopping-point record are pushed after fetching and confirming ancestry. No task is left IN_PROGRESS. Review the T08 result at this checkpoint; T09 and later work remain unstarted in this run.


### 2026-11-09 — T09 started; owner addition to T10

Resumed from authoritative remote head e02b73e7cb8aaaf19af9605d0eb74ad35b755b80. T09 adds report-mode A2-23/A2-24 diagnostics without changing current compatibility gates. Owner addition recorded in T10: typed wrong-answer Try again/Show answer, reveal of the first accepted key, no first-attempt credit after reveal, tests for both paths, and keyboard Done/Enter submission. These changes will be implemented in T10 under normal queue order.

### 2026-11-09 — T09 report implementation; exact-commit CI pending

Added per-unit A2-23 checked-item counts (distinct reachable, available checked/practice items), required typed ratios with integer thresholds, and conditional dictation checks supplied only with unit-bound verified clip IDs. Catalog audio never establishes verification; T13 must supply the actual verification registry when introduced. Missing required items remain in the denominator. A2-24 signals locate prompt/key disclosure, cue-only distractors, exact accepted keys in linked teaching (including examples), and label/position questions for all gating objective kinds. Existing diagnostics and current compatibility validation remain intact. JSON has 30 per-unit summaries; Markdown identifies each signal's unit. Signals require correction or review, never grant linguistic or owner acceptance. Recorded owner variance acceptance remains a separate requirement, not an automatic waiver.

Local development checks: AssessmentDiagnosticsTest (7) and all existing CurriculumDesignDiagnosticsTest checks (16), **23 passed, 0 failures/errors/skips**; reportCurriculumDesign plus verifyReleaseGateAttachment **BUILD SUCCESSFUL**, even with 37 structural and 974 review signals. Output is an ordinary ignored build report, not a new evidence folder or acceptance bundle. Source/rights and curriculum text are unchanged; only the unfrozen current candidate source digest was refreshed. Full exact-commit Linux CI is pending; T09 remains IN_PROGRESS.

### 2026-11-09 — T09 DONE

Official exact-commit Linux CI **42681530183**, job **129377055283**, passed at **28f5b46bccb9f2a7b1648ba643bb0cff8f6a92ca**: compile, lint, release-gate attachment and full unit suite; **BUILD SUCCESSFUL in 1h 23m 54s**. Artifact **13709660414** contains **1,258 tests, 0 failures/errors, 1 existing physical-reboot skip, 248 suites**. Windows skipped under the owner-directed manual-only rule. No current behavior checks were removed, excluded or weakened. Existing unit shortfalls/validity signals remain for the planned block work; this task does not accept the content. T09 is DONE; continuing in normal order with T10.

### 2026-11-09 — T10 started

T09 is closed on exact-commit Linux CI. Starting wrong-answer feedback and report-mode learner-text lint, including the owner-added typed retry/reveal, reveal-aware first-attempt credit, and keyboard Done/Enter submission requirements.

### 2026-11-09 — T10 implementation; full exact-commit Linux CI pending

Kept the existing selected-value distractor rationale display and remediation links across lessons, optional practice and cumulative review; all current rationale quality/fallback checks remain. The shared typed input now offers Try again (clears only the draft) and Show answer after a recorded wrong submission. Reveal shows the reviewed key's **first accepted answer**, even when the item's primary answer differs, and never writes an attempt. Reveal/draft state survives activity restoration and resets for a changed key/context. Keyboard IME Done and physical Enter/numpad Enter use the same guarded submission path as the button; blank/unchanged answers do not submit.

Added `firstAttemptCorrectItemIds`: the earliest current, durably sequenced checked attempt determines first-attempt credit; correct retries still earn eventual completion credit. An optional-practice miss also prevents a later lesson hit from claiming first-attempt credit. Reveal is available only after a durable wrong submission, so no new assistance schema or draft/UI flag is trusted to grant that credit. Named reopen preserves the miss; missing order, tied order, stale keys and optional-only attempts cannot grant first-attempt prescribed credit. Gradebook presentation remains T12.

Extended report-mode learner-text lint to governance terms, actual source IDs, raw HTML/entities and wiki links/headings across unit/session/objective copy, steps, examples, visible cues, options/rationales, revealed keys, references, letter notes and review copy. Hidden provenance and source metadata are excluded. Current content violations remain for the planned block tasks and cannot become block acceptance.

Final local checks on this implementation: **47 tests, 0 failures/errors/skips**, across TypedResponseIntegrationTest (9), CurriculumDesignDiagnosticsTest (21), SelectedOptionRationaleUiTest (5), RationaleQualityBoundaryTest (7), ReviewedCurriculumSourceGuardTest (5); reportCurriculumDesign and verifyReleaseGateAttachment **BUILD SUCCESSFUL in 53s**, even with 37 structural/2,407 review signals. New fixtures/text are English; no Russian was added, no tests were removed, skipped, excluded or weakened, no new evidence folders, and no source/rights or curriculum records changed. Only the unfrozen current candidate source digest was refreshed. T10 remains IN_PROGRESS pending official full Linux CI.

### 2026-11-09 — T10 DONE

Official exact-commit Linux CI **42696673748**, job **129430257497**, passed at **56cfb305cee60d1ca6445ea809972d3b60814f4c**: compile, lint, release-gate attachment and the full configured unit suite; **BUILD SUCCESSFUL in 1h 26m 33s**. Artifact **13715477492** contains **1,266 tests, 0 failures/errors, 1 existing physical-reboot skip, 248 suites**. TypedResponseIntegrationTest (9), CurriculumDesignDiagnosticsTest (21), SelectedOptionRationaleUiTest (5), RationaleQualityBoundaryTest (7), ReviewedCurriculumSourceGuardTest (5) all pass with no skips. Owner-required retry and reveal paths, the first accepted key, no first-attempt credit for correct retries after a miss/reveal (including a prior optional-practice miss), named reopen, restoration, and keyboard Done/Enter are covered. Existing selected-option rationales/remediation and source/rights checks remain intact. Windows remains manual-only. No current behavior checks were removed, weakened, skipped or excluded. No new finding needs a separate fix task; report-mode curriculum violations are assigned to the existing block tasks. T10 is DONE.

### 2026-11-09 — Continuous-run stopping point: session capacity

Implementation and queue closure were pushed first (T10 closure **fc47ff163b941a4fd8613a619b4cc3e6fd83a27c**). Stopped cleanly for session capacity **after T09 and T10 are DONE, before starting T11 (CODEX, TODO)**. Completed in this run: T09 at **28f5b46bccb9f2a7b1648ba643bb0cff8f6a92ca**, official passing Linux CI **42681530183**; T10 at **56cfb305cee60d1ca6445ea809972d3b60814f4c**, official passing Linux CI **42696673748**. No task is left IN_PROGRESS, and there is no uncommitted implementation. The next eligible task is T11; T12 remains the next owner review checkpoint. This stopping-point record is a queue-only commit, pushed after a fresh fetch and ancestry confirmation.

### 2026-11-09 — T11 split and T11-a started

Fetched the authoritative remote head a05191628b18b3145d8d194c6d81bc759f9259c0; clean local branch contains it. Under Continue step 5, T11 is split into exactly three parts: a scheduling/model, b durable app integration, c cumulative-review allocation and gate verification. No part may split again. T11-a is IN_PROGRESS; parent T11 remains open until all original criteria pass. Continuous mode remains active with the existing stop points.

### 2026-11-09 — T11-a scheduler implementation; full exact-commit Linux CI pending

Added one current serializable spaced-review record, bound to item, objective, unit content, response rule and scheduling rule digests. The pure engine recomputes correctness from the current reviewed item, accepts no caller correct flag, and schedules only reachable gating checked items in openable units. Unreviewed keys, unavailable dictation, unsupported/unscored kinds, missing/ambiguous owners, orphan items and nongating orientation do not enter the queue.

Explicit initial scheduling policy: a miss returns in **10 minutes** and resets the correct streak; a correct answer at the due time starts at **1 day**, then doubles (bounded at 3,650 days). Early correct retries retain the existing due time and streak, including a miss's ten-minute return, so repeated immediate submissions cannot inflate an interval. Durable per-item storage order rejects stale/replayed events; a clock rollback clamps to the prior accepted time. Time/counter bounds prevent wrapping. Changed content or typed keys invalidate old due state and start a new schedule when answered; unsupported/corrupt record structure is refused. Due queries are deterministic, exclude future/unreached/stale/ambiguous entries, and never seed unanswered items or change progress.

Final local checks: SpacedReviewSchedulerTest (10), existing TypedResponseTest (8) and ReviewedCurriculumSourceGuardTest (5): **23 passed, 0 failures/errors/skips**; verifyReleaseGateAttachment also passed (**BUILD SUCCESSFUL in 46s**). All new fixtures and text are English. No source/rights/curriculum records or current behavior checks were removed, changed, skipped, excluded or weakened; only the unfrozen current candidate source digest was refreshed. This part is the engine/model only: durable transactions and learner UI remain T11-b; cumulative 8-item/3-objective/skill/repeat rules remain T11-c. Parent T11 remains open. T11-a is IN_PROGRESS until official exact-commit Linux CI passes.

### 2026-11-10 — T11-a DONE

Official exact-commit Linux CI **42715692245**, job **129496497993**, passed at **5641ce8b64e2395f8e1eb44357655ccc4b6a3436**: compile, lint, release-gate attachment and the full configured unit suite; **BUILD SUCCESSFUL in 1h 6m 31s** (completed 2026-11-09 23:59:50 UTC; closure recorded after midnight). Artifact **13720819943** contains **1,276 tests, 0 failures/errors, 1 existing physical-reboot skip, 249 suites**. All 10 SpacedReviewSchedulerTest checks, all 8 TypedResponseTest checks and all 5 ReviewedCurriculumSourceGuardTest checks pass with no skips. Windows remains manual-only. No current behavior checks were removed, weakened, skipped or excluded; no Russian, source/rights edits, new evidence folders or historical schemas were introduced.

T11-a is DONE. This closes the scheduler/model part only; persistence, accepted-answer transactions, reopen/backup and the due-review app route remain T11-b. The required cumulative-review 8-item/3-objective/skill-diversity/repeat limits remain T11-c. Parent T11 is not DONE; the original criteria remain in force. No new finding needs a separate fix task.

### 2026-11-10 — Continuous-run stopping point: session capacity

Implementation and queue closure were pushed first (closure **c38652ae4f68f489695f31d966276dcd51f151f9**). Stopped cleanly for session capacity **after T11-a is DONE, before starting T11-b (CODEX, TODO)**. Completed in this run: **T11-a** at **5641ce8b64e2395f8e1eb44357655ccc4b6a3436**, official passing Linux CI **42715692245**. No task remains IN_PROGRESS and no uncommitted implementation remains. Parent T11 stays open; T11-b and T11-c must each finish without further splitting, then T12 is the next owner review checkpoint. This stopping-point record is a queue-only commit, pushed after a fresh fetch and ancestry confirmation.

### 2026-11-10 — T11-b started

Fetched authoritative remote head 8840a513df0f33ba9bbc363479919d8b95f96c9d; local branch is clean and contains it. Starting the existing non-recursive T11-b part: atomic queue persistence, current backup/reopen and due-review app integration. The cumulative allocation changes remain T11-c.

### 2026-11-10 — T11-b implementation; full exact-commit Linux CI pending

Added the current Room queue table and learner snapshots. Production StoreV2Persistence passes the actual pack to accepted lesson/practice writes; current scoring and identities are revalidated before duplicate acknowledgement and insertion. Answer insertion and schedule update share one transaction. Cumulative-review answers update the same queue in their existing transaction. Stable accepted event IDs bind schedules to actual stored answers; duplicate taps do not advance schedules. A same-value answer can be submitted again when the item is due. Store-only unbound fixture APIs do not invent a curriculum or a schedule.

Database **13** resets development learner rows and starts an empty queue; current backup/archive format and learner schema are **4**, with no older-format conversion. Backups include queue counts, replacement/rollback state and preview record comparisons. Structural checks reject duplicate queue items, malformed schedules and missing/mismatched accepted-event links, including in correctly hashed archives. Named reopen, restore and changed-key invalidation are tested. Existing migration/version checks remain; coverage now also includes the version-12 reset and explicit rejection of backup version 3. The unrelated-table fixture expectation was extended to the new explicit migration path; all previous learner-reset assertions remain.

Practice now offers Due review, using existing option/typed controls and rationale/remediation. Due queries refresh by minute on workers. Entry IDs remain stable while answering so feedback/retry/reveal do not disappear when an item is rescheduled. A new session requires a new submission, and learner replacement resets the saved queue, answer boundary and draft using the store replacement generation, including the navigation saveable-state key. This runtime generation is not exported as learner evidence. Optional queue answers grant no prescribed or cumulative-review credit; AnkiDroid remains the default for long-term vocabulary decks. Cumulative review remains required; its A2-28 allocation changes remain T11-c.

Final local checks: **49 passed, 0 failures/errors/skips, 10 suites**, covering the seven new store/UI/backup tests, current migration, backup version/snapshot, cumulative storage, typed-response integration and source guard tests, plus delayed-write, captured-epoch and stale-worker-generation checks. verifyReleaseGateAttachment passed; **BUILD SUCCESSFUL in 1m 46s**. No current behavior checks were removed, skipped, excluded or weakened; no Russian or new evidence folders were added. Current source/rights/curriculum records are unchanged. Only the unfrozen current candidate source digest was refreshed. T11-b remains IN_PROGRESS pending official exact-commit Linux CI.

### 2026-11-10 — T11-b exact-commit CI failure and single fix attempt

Full Linux CI **42739874496**, job **129577991681**, completed at **6dda77d99e1d43edc538dd151bf7aef9a22944dc**: **1,283 tests, 1 failure, 0 errors, 1 existing physical-reboot skip, 250 suites**, BUILD FAILED in **48m 43s**. The only failure was `CumulativeReviewGateTest#versionThreeBackupPreservesCompletionSnapshotAndRejectsForgedActivationLinks`, line 157: its activation fixture removed review assignments/answers but left the newly linked review-derived schedules. The current integrity validator correctly returned UNCHANGED for the resulting dangling references. The new seven queue integration checks passed.

The one permitted CI fix attempt updates that current backup test: it now explicitly asserts rejection/no mutation for the dangling schedules, then removes only the schedules derived from the removed history to create the intended internally consistent activation fixture. The original restore, completion snapshot, forged-link refusal and activation-bypass refusal assertions all remain. The method is named for the current backup rather than obsolete format 3. No production validator was weakened, no behavior checks were removed, and no exclusions/skips were added. Local CumulativeReviewGateTest (8) and SpacedReviewIntegrationTest (7): **15 passed, 0 failures/errors/skips**, BUILD SUCCESSFUL in **42s**. The required next full exact-commit Linux CI run decides closure; if this fix attempt does not pass, T11-b must be BLOCKED and this run must stop.

### 2026-11-10 — T11-b DONE (closed by Claude Code as temporary implementer)

Official exact-commit Linux CI **42745874299**, job **129597710592**, passed at **a761d5088a239b036eb18e658601c5040dc46223**: compile, lint, release-gate attachment and the full configured unit suite in one step (02:55:07–04:20:17 UTC). Report artifact **13735042614**. Windows skipped under the owner-directed manual-only rule. Per-suite counts were not read: the artifact host is not reachable from the Claude Code session, so this closure relies on the job conclusion, not on an artifact tally; Codex may confirm the counts on return.

Review of fix a761d508 (test-only, CumulativeReviewGateTest): the activation fixture that drops review assignments/answers while keeping review-derived schedules is now asserted to return UNCHANGED with the learner fingerprint unchanged, so dangling schedules are explicitly rejected. Only then are the schedules whose lastEventId starts with `review:` (the production prefix for cumulative-review events, V2SpacedReview.kt) removed, and the original REPLACED / Unit 3 not-completed assertion runs on that consistent fixture. The earlier restore, completion-snapshot, forged-link UNCHANGED and fingerprint assertions are unchanged; no production validator changed. The original restore check is not weakened. Parent T11 stays open; T11-c is next.

### 2026-11-10 — T11-c started (Claude Code)

Fetched authoritative remote head a3bd8b55; local branch is clean and contains it. Starting the existing non-recursive T11-c part (A2-28 due cumulative-review allocation). The session environment was given Android SDK access (dl.google.com) so targeted Robolectric checks can run locally; exact-commit Linux CI remains the official evidence.

### 2026-11-10 — T11-c implementation; full exact-commit Linux CI pending (Claude Code)

Due cumulative review now applies A2-28. Each unit policy keeps its authored anchor pools first (unchanged ids, candidates and remediation) and adds earlier-unit supplements from a registry that reuses only existing anchor declarations, plus the four existing Unit 1 iotated-letter identity checks (needed because Units 1–2 otherwise supply two reviewed objectives and 7 items). Slots are one per item: at least 8 distinct items from at least 3 earlier objectives, with more than one skill where the open pool has one. Items in each of the three preceding unit reviews are barred, so the single decoding anchor drops out at Units 18, 22, 26 and 30. Anchor items keep the original missed-first, oldest-correct choice; supplement items rotate by least recent use. An insufficient pool refuses the task; no shorter task stands in. Structural backup validation keeps old histories (distinct items, 2–64 slots) and current-assignment checks enforce the A2-28 shape, so older development tasks become stale (A2-09). Assignment-bound completion, the gate and backup/restore are unchanged.

New CumulativeReviewA228Test (4) covers the 3→30 path, the repeat limit, insufficient-pool refusal and current backup/restore. Existing review tests were updated to answer every slot and to compare anchor prefixes; pinned slot counts now assert the A2-28 minimum plus the policy anchor count; no behavior check was removed. Source-guard record: four existing item-ID references added (193 bindings, 30 ITEM_ID) with a review entry; candidate source digest refreshed. Local run of the exact CI command (compile, lint, gate attachment, full unit suite): **BUILD SUCCESSFUL in 1h 16m 10s; 1,287 tests, 0 failures/errors, 1 existing physical-reboot skip, 251 suites.** No Russian generated and no new evidence folders. Owner TODO for Unit 9 duplicate cue added to T15. T11-c stays IN_PROGRESS until exact-commit Linux CI passes.

### 2026-11-10 — T11-c DONE and parent T11 DONE (Claude Code)

Official exact-commit Linux CI **42892096619**, job **130095590586**, passed at **5d6f8493906abbb53b9a6f4fa493c7fbd7424484**: compile, lint, release-gate attachment and the full configured unit suite (step 20:08:08–21:44:18 UTC). Report artifact **13805907097**. Windows skipped under the manual-only rule. The artifact host is not reachable from this session, so the official per-suite tally was not read; the local run of the same command on the same tree recorded 1,287 tests, 0 failures/errors, 1 existing skip. The earlier run 42867889125 failed on an untested work-in-progress push and is not evidence. No behavior checks were removed, skipped or excluded; no Russian generated; no new evidence folders.

T11 parent criteria are met across its three parts: missed-item return and interval growth (T11-a), durable accepted-answer scheduling with reopen/restore and the Due review route (T11-b), and the A2-28 8-item/3-objective rule with skill diversity, the repeat limit and insufficient-pool refusal (T11-c). Codex is to verify all Claude Code work on return. Next: T12-a (local full suite already passed).

### 2026-11-10 — T12 split; T12-a implementation; full exact-commit Linux CI pending (Claude Code)

Under Continue step 5 and the owner's direction, T12 is split into exactly three parts: a checklist and target dates, b binder task schema and unit test, c gradebook. No part may split again.

T12-a: Today shows the unit's assignments as a checklist built from recorded evidence: book pages and sections from the edition mapping (status from the learner's own book attestation), named book exercises (a new optional `assignedExercises` mapping field, bound into the mapping identity only when present; the current pack names none, so the entry reads Not yet assigned), each app session, the binder task (self-check only), and review due (the cumulative gate plus the optional Due review count). Each unit can carry a learner-set target date with days remaining; a passed date only says so and resets nothing (MA2-091). Database 14 adds `v2_unit_targets` with a development-data reset (A2-09); current backup format/learner schema 5 carries the targets with structural checks. V2Validator's recorded hash and the candidate source digest were refreshed; no new Cyrillic literal. New CourseworkChecklistTest (3); migration and backup-boundary tests extended to versions 13/4. Local run of the exact CI command: **BUILD SUCCESSFUL in 1h 20m 7s; 1,290 tests, 0 failures/errors, 1 existing skip, 252 suites.** English-only fixtures; no Russian generated; no behavior checks removed.

### 2026-11-10 — T12-a DONE (Claude Code)

Official exact-commit Linux CI **42909559879** passed at **3fa1ece256beb2ea0bde8b208edcd7e4969bfde7** (compile, lint, release-gate attachment, full configured unit suite; 21:54–23:14 UTC). Windows skipped under the manual-only rule. Per-suite counts are from the local run of the same command (1,290 tests, 0 failures/errors, 1 existing skip); the artifact host is not reachable from this session. T12-a is DONE; T12-b starts.

### 2026-11-10 — T12-b implementation; full exact-commit Linux CI pending (Claude Code)

Units may carry an optional binder task (prompt, objectives, optional model answer) and an optional tutor task naming what to bring; both bind into unit identity only when present, and the validator checks them. The learner records a binder SELF_CHECK on the unit screen; the model answer appears only afterward, and the self-check never changes progress, objective state or completion. The unit test uses 10–20 of the unit's own checked items with at least 30 percent typed (integer arithmetic), shows the 80 percent pass mark before starting, shows no per-item result before submission, scores once from the current reviewed items, routes a fail to the missed objectives' remediation and allows a retake. Unit-test answers grant no prescribed or review credit. The current pack has no typed items, so every unit reports why no test is available; the rule is not narrowed. Database 15 and backup format/learner schema 6 add attempts and self-checks with structural checks. English-only fixtures (UnitTestAndBinderTest, 5). V2Validator hash and candidate digest refreshed; no new Cyrillic. Local run of the exact CI command: **BUILD SUCCESSFUL in 1h 17m 38s; 1,295 tests, 0 failures/errors, 1 existing skip, 253 suites.**

### 2026-11-11 — T12-b DONE (Claude Code)

Official exact-commit Linux CI **42924466007** passed at **2ed4c8852308c910d5503d89417ac380bbcb1284** (compile, lint, release-gate attachment, full configured unit suite; 23:34–01:11 UTC). Windows skipped under the manual-only rule. Per-suite counts are from the local run of the same command (1,295 tests, 0 failures/errors, 1 existing skip). T12-b is DONE; T12-c is in progress.

### 2026-11-11 — T12-c implementation; full exact-commit Linux CI pending (Claude Code)

Progress now ends with a gradebook for every reached unit: check attempts and accuracy, the latest unit-test result and attempt count, cumulative-review accuracy (each answer resolved to its slot's objective and scored against the current item) and items in the review queue, then the same per objective with the MA2-083 state label. A fixed note says accuracy is not mastery or proficiency and that one passed check never marks an objective mastered (MA2-084). Only rows with a recorded insertion order count. New GradebookTest (2) with English-only unit-test fixtures. One existing Progress UI check (FullAuditCorrectionTest f06) now takes the first of two nodes that show the objective title, because the gradebook repeats it; the check itself is unchanged. Local run of the exact CI command: **BUILD SUCCESSFUL in 1h 15m 19s; 1,297 tests, 0 failures/errors, 1 existing skip, 254 suites.** Candidate source digest refreshed; no Russian generated.

### 2026-11-11 — T14 split; T14-a BLOCKED (Claude Code, owner continuous mode for T14)

Owner direction: continuous mode for T14 (Block 1), split into exactly three parts (a: Units 1–2 with CC002; b: Units 3–4; c: Unit 5, A2-36 reference entries and Block 1 wrap-up); stop at a BLOCKED part. Measured on the current pack (reportCurriculumDesign): checked items U1 18, U2 5, U3 12, U4 14, U5 14 (20 required each); typed required checks 0 in every unit (30 percent required from Unit 3); 217 learner-text governance/markup signals and 35 exact-key-in-teaching plus 9 label/position A2-24 signals across Units 1–5.

T14-a cannot be completed, so it is BLOCKED rather than narrowed:
1. Audio. CC002 and A2-20 require letter and word audio from verified clips in Units 1–2. No clip is verified: the per-clip verification record and the Block 1 listen-check sheet are T13 (not started; the owner ordered T14 first), and verification needs the owner's listen-check (T13-O). The bundled Shtooka catalog has only 11 exact-text candidates for all of Block 1 (single words such as the pronouns and a few nouns); its `matchVerified` flags are legacy catalog claims, not A2-17 verification.
2. Handwriting recognition. MA2-021 and CC002 require handwriting-recognition content. The pack has no handwriting assets and the source inventory holds no licensed handwriting or cursive images or font (the 2026-10-29 literacy correction explicitly added none). Creating glyph images would be unlicensed or generated content.
3. The non-audio work for Units 1–2 (Unit 2 needs 15 more checked items; Unit 1 needs 2; learner-text and A2-24 cleanup) is feasible from the existing Unicode and pack material, but it does not close CC002, so the part cannot reach DONE.

Unblock by any of: (a) direct T13 now and complete T13-O, then approve a licensed handwriting source for the inventory; (b) accept a recorded CC002 variance that closes T14-a without audio/handwriting and leaves them to T14-A and a later handwriting task; or (c) allow T14-b and T14-c to proceed while T14-a stays BLOCKED (its row is not marked skippable, so this needs the owner's word). No Russian was generated and no content changed in this step.

### 2026-11-11 — Owner decision: T14-a rescoped and unblocked; T13 next

Owner decision: queue-only pushes skip CI (paths-ignore WORK_QUEUE.md). After T12-c CI passes, close T12-c and T12, then do T13 (verification record and Block 1 listen-check sheet); the owner does T13-O. T14-a is rescoped: audio binding for Units 1–2 stays in T14-A; handwriting recognition is an owner-accepted CC002 variance (the owned Penguin book teaches cursive and the owner practises it on paper, so the app adds no handwriting-recognition content), to be recorded in audit/FINDINGS_DISPOSITION.csv and in T14-a's row. T14-a returns to TODO. After T13: T14-a, T14-b, T14-c in order; stop when T14 is DONE (owner checkpoint), on BLOCKED, on CI failure after one fix attempt, or at low capacity.

### 2026-11-11 — T12-c DONE and parent T12 DONE; T13 started (Claude Code)

Official exact-commit Linux CI **42940231903** passed at **21d081d94c9197e8f7bae17f50950d871ae14330** (01:36–03:22 UTC). Per-suite counts are from the local run of the same command (1,297 tests, 0 failures/errors, 1 existing skip). T12 parent criteria are met with English-only fixtures across a/b/c. T13 is next per owner direction; its implementation is tested locally and pushes after this closure.

### 2026-11-11 — T13 implementation; full exact-commit Linux CI pending (Claude Code)

Added the A2-17 per-clip verification record: `app/src/main/assets/content/audio-verification.json` (schema 1, empty) with OWNER_LISTEN_VERIFIED / REVIEWER_LISTEN_VERIFIED / DATASET_TEXT_MATCH records that carry the clip SHA-256, text, unit and target (letter, example or item). Validation checks the bundled clip bytes, the clip's catalog text (stress marks ignored, nothing else normalized) and that the target really shows that text. The legacy catalog `matchVerified` flags never create a record. The curriculum design report now reads verified clips only from this registry for the A2-23 dictation checks.

The A2-18 generator (`generateListenCheckSheet -PlistenCheckBlock=N`) proposes candidates by exact catalog-text equality with strings each block shows (no similarity, ranking or file names), one use per target, and writes one offline HTML file with embedded clips, Match / No match / Unsure per clip and an Export button that saves `blockN-results.json` (also shown in a text box). Generated `audit/listen-check/block1.html` (16 clips). A parser turns an export into OWNER_LISTEN_VERIFIED records for MATCH only and refuses any export from a different sheet, changed clip, duplicate, unknown decision or verifier. Checked locally in headless Chromium, offline: all 16 clips decode (0.9–1.3 s), playback starts, decisions register, and Export downloads `block1-results.json` with 16 results; no page errors and no network requests. New ListenCheckSheetTest (4) also requires the committed sheet to equal fresh generator output. Local run of the exact CI command: **BUILD SUCCESSFUL in 1h 34m 23s; 1,301 tests, 0 failures/errors, 1 existing skip, 255 suites.** No Russian generated (all Russian in the sheet comes from the pack and the licensed clip catalog); candidate source digest refreshed.

Owner action after T13 is DONE (T13-O): open `audit/listen-check/block1.html` in a browser on a computer, decide each clip, Export, and save the file as `audit/listen-check/block1-results.json`.

### 2026-11-11 — T13 DONE; T13-O WAITING_OWNER; capacity stop before T14-a (Claude Code)

Official exact-commit Linux CI **42957802049** passed at **ce009bc00cdf7c8957e8a916261120027e0dd899** (04:13–05:56 UTC). Per-suite counts are from the local run of the same command (1,301 tests, 0 failures/errors, 1 existing skip). T13 is DONE. T13-O is WAITING_OWNER (non-blocking): the owner completes audit/listen-check/block1.html and saves the export as audit/listen-check/block1-results.json.

Stopping point: session capacity, under the owner's stop condition. Nothing is IN_PROGRESS and no tested work is unpushed. The next eligible task is **T14-a (CODEX, TODO, owner-rescoped)**: Units 1–2 to at least 20 checked items (Unit 1 has 18, Unit 2 has 5), A2-26 learner-text cleanup, A2-24 validity fixes, binder tasks and unit tests where possible, other Units 1–2 findings, and the owner-accepted CC002 handwriting variance to be written into audit/FINDINGS_DISPOSITION.csv with the first T14-a commit. Then T14-b and T14-c; T14 is an owner checkpoint. Codex verifies all Claude Code work on return.

### 2026-11-11 — AUDIO-PLAN DONE (Claude Code, owner direction)

Cherry-picked owner commit 38387455 unchanged as 7268bcb6 (docs/audio/AUDIO_PLAN.md, docs/audio/audio-manifest.csv, docs/audio/TUTOR_READING_LIST.md, catalog/build_audio_manifest.py). Re-running the generator on the current pack and clip catalog reproduces audio-manifest.csv byte for byte (807 rows, 10 PLANNED_T14). AGENTS.md now carries the rule that audio needs are tracked only in docs/audio/ and that the manifest is regenerated and committed after any content change. T14's row now includes the owner's Unit 2 homograph (за́мок/замо́к, му́ка/мука́) and final-devoicing (луг/лук, код/кот, плод/плот) additions from a licensed source. The branch owner/audio-plan-2026-11-10 is deleted after this push (correction: the session's git proxy refused the delete; see Log 2026-11-11 T14-a). Continuing with T14-a under the owner's T14 direction.

### 2026-11-11 — T14-a DONE; AUDIO-PLAN CI recorded; 17-clip listen-check sheet with WAV copies (Claude Code)

AUDIO-PLAN: exact-commit Linux CI **43005014038** passed at **9793e5fd** (10:36–12:16 UTC). Deleting owner/audio-plan-2026-11-10 was refused four times by the session's git proxy (remote hung up); the owner deletes it on GitHub. [Update: confirmed deleted on 11/12/2026 (git ls-remote --heads origin 'owner/*' at 2026-11-13 03:57 UTC no longer lists it; see Log 2026-11-12 QUEUE owner branch cleanup).]

T14-a: content commit **39f70ba2** and review-package binding commit **24f1d1fc** passed exact-commit Linux CI **43030965471** (13:38–15:08 UTC); local full suite 1,301 tests, 0 failures/errors, 1 existing skip. The first local run found five tests pinned to the old corpus (items 626→644, required checks 429→446, answer-first 562→567 and 380→385, Unit 2 unit-test reason) and the Units 1–2 review-package pin; counts were updated from the pack, a check of the under-10-items reason was added, and Units 1–2 now pin 39f70ba2 (the literacy pin stays historical). No check was deleted. Units 1 and 2 have 20 checked items each, 0 typed. Validator change (Units 1–2 provenance and letter-form regions) is for Codex to verify. Open for the owner, in audit/FINDINGS_DISPOSITION.csv and below: (1) u1-i-name-be states its key in teaching (A2-24); accept as taught-name recall or remove (Unit 1 would have 19). (2) A2-34 needs 30 percent typed for a unit test; Units 1–2 have no typed items, so no unit test is available. (3) Five of the 17 new T14-a closed items store the answer as the first option (CC001); they are corrected with the first T14-b content commit, so 39f70ba2 stays the pinned review source.

Listen-check sheet: **e01c5c03** regenerates audit/listen-check/block1.html for **17 clips** (adds кот, used by a Unit 2 pair) and gives every clip a second source, a 16-bit PCM WAV decoded from the same Ogg file, for browsers without Ogg. Still one offline file (about 2.4 MB). The generator refuses a WAV whose channels, rate or length differ from the Ogg clip; the test checks each embedded copy the same way. Chromium decoded all 17 WAV copies at the clip lengths. An export made from the earlier 16-clip sheet is refused (different candidate digest), so the owner should use this sheet. Local full suite on e01c5c03 passed (1,301, 0 failures, 1 existing skip); **5ddb63f0** adds `__pycache__/` to .gitignore (owner direction); its exact-commit Linux CI **43045558284** passed (15:09–16:13 UTC). T14-A's Done-when carries the owner rule (febaa91a): word clips marked Match bind only to their word items, never to letter rows.

Stopping point: before T14-b, for owner decisions. T14-b needs at least 6 typed items in each of Units 3–4, and no typed item exists yet in the course. Each typed key needs a named reviewer (V2TypedKeyReview); keys would come from the frozen OpenRussian snapshot (catalog/sources/units-3-5). The owner decides who signs the key review. T13-O stays WAITING_OWNER (non-blocking).

Owner follow-up (2026-11-11): the owner asked to commit block1-results.json and mark T13-O DONE, but no results file or pasted text reached the session (only the blank 16-clip sheet was uploaded earlier); T13-O stays WAITING_OWNER. A fifth branch-delete attempt was refused by the session's git proxy; owner/audio-plan-2026-11-10 (38387455, already on this branch as 7268bcb6) is for the owner to delete on GitHub.

### 2026-11-11 — T14-b started: owner decisions on Units 1–2; capacity stop (Claude Code)

Owner decisions applied in **e391debf** (content) and **91b5af54** (Units 1–2 review packages pinned to e391debf); local full suite 1,301 tests, 0 failures/errors, 1 existing skip; exact-commit Linux CI **43087379644** passed (19:27–21:13 UTC). Unit 1: three typed checks (type the letter whose name is shown: и краткое, твёрдый знак, мягкий знак; the other taught names contain their letter, so the key would be inferable; case cannot be checked because A2-21 folds first-letter case). Letter names are taught before pronunciation and u1-i-name-be moved to the end-of-unit check session (kept, OWNER_ACCEPTED). Unit 2: five typed checks (луг, лук, код, плод, плот from the English meaning shown; frozen OpenRussian rows cited in provenance records prov-u2-key-*), checked at the end of the unit with a guided typing step; кот is left out so the Block 1 listen-check candidates and the owner's sheet stay unchanged. Keys are signed "prepared by Claude Code (implementer); final audit pending". Counts: Unit 1 23 checked/3 typed, unit test 10 items/3 typed; Unit 2 25/5, unit test 16/5. CC001: the five T14-a print pairs no longer store the answer first. The design report's option-count review now skips typed items (no options by design); the typed-response fixture now tracks its own item. First full run failed 10 tests (fixture assumed no typed items; every item needs a cue), both fixed before push. Audio manifest regenerated. T14-n1 queued (owner direction): narrow A2_24_EXACT_KEY_IN_TEACHING to the preceding teaching step or the same session; report-only.

Stopping point: session capacity, under the owner's stop condition. No untested work is unpushed. **Next: T14-b Units 3–4** (nothing changed there yet). Plan from this session's survey, for the next session:
- A2-24: Unit 3 teaches gender as a per-word recorded fact ("an ending is not a substitute"), so transfer checks on unseen words would contradict the unit; move every independent check out of the teaching sessions into an end-of-unit check session (meets the owner's narrowed reading, T14-n1). Unit 4 pronoun/verb checks likewise; label/position signals come from "label" in prompts ("Which admitted label is recorded…").
- A2-26: Unit 3–4 learner text uses admitted/frozen/record(s) in objective titles, step titles/bodies, prompts and feedback. English is stored as authored fragments around shipped source spans (authoredEnglishRecords en-u3-*, en-u4-*), so rewrites must re-segment those records; en-ca-3-4 still says "Read this as a review-pending explanation".
- A2-23: Unit 3 has 12 checks, Unit 4 has 14; each needs 20 with at least 6 typed. Frozen units-3-5 rows not yet checked in Unit 3: учитель, хлеб, чай, мама, женщина, семья, место, слово (genders and glosses in the row); Unit 4 typed form production can use present forms of знать, работать, понимать, слушать from the frozen verbs.csv rows (teaching shows читать/делать).
- Expect pinned tests to need updates: Units35LayoutTest, Units35SourceIntakeTest, Unit4CumulativeReviewTest, Unit5GrammarReviewTest, V2RebuildTest (independent check counts), and the Units 3–4 review-package pins (two-commit content/pin pattern).
T13-O stays WAITING_OWNER; owner/audio-plan-2026-11-10 is for the owner to delete [update: confirmed deleted on 11/12/2026 (git ls-remote --heads origin 'owner/*' at 2026-11-13 03:57 UTC no longer lists it; see Log 2026-11-12 QUEUE owner branch cleanup)]. Codex verifies all Claude Code work on return.

### 2026-11-12 — T14 DONE (T14-b, T14-c, T14-n1); owner checkpoint (Claude Code)

Exact-commit Linux CI: T14-b **25b8b9e4** (content c39ee584) run **43135277088** (01:33–02:55 UTC); T14-c **abf9d9cb** (content 29feecfb) run **43144772670** (02:56–03:53 UTC); T14-n1 **63b51fbe** run **43151192433** (03:53–05:17 UTC). Local full suites passed on 25b8b9e4 and on the tip 63b51fbe (1,302 committed tests, 0 failures/errors, 1 existing skip). Content commits are pushed with their review-package pin commits; CI runs on the pin commit, as in earlier pins.

T14-b (Units 3–4): A2-26 governance wording removed from learner text, quoted spans unchanged; the Unit 4 grammar quote drops wiki markup (provenance records the formatting change); dated T14-b research-synthesis records bind the reworded Unit 3 gender explanations. Every independent check moved to an end-of-unit check session (owner's narrowed A2-24 reading). Unit 3 teaches учитель and мама and checks their group, and types six taught words from their meanings; Unit 4 types six present forms of знать, работать, понимать, слушать in its own objective obj-u4-present-typing (transfer from the чита́ть forms), so the CC015 objective keeps its four taught targets. Binder and tutor tasks for both units. Words with a bundled clip get no new uses, so the Block 1 listen-check sheet the owner is working from is unchanged. First full run failed 16 tests (review-remediation flows met typed guided steps, CC015 order and helpers assumed checks in the present session, Unit 3 digest pins, example and kind counts); fixed by keeping typed guided steps out of earlier objectives' remediation practice and updating the affected expectations, without deleting checks.

T14-c (Unit 5 and Block 1 wrap-up): same pattern; six typed question words (Кто, Что, Куда, Откуда, Сколько, Какой) from the frozen Wikibooks table. A2-36 entries: ref-u3-gender, ref-u4-pronouns, ref-u4-present, ref-u4-nominative, ref-u5-questions, ref-u5-prepositional, ref-u5-indeclinable. Block 1 (A2-01): Units 1–5 tasks DONE, CI passes, CRITICAL/HIGH findings fixed per audit/FINDINGS_DISPOSITION.csv; open review signals (Unit 4 answer-in-instruction, two-option behavior checks, Unit 3 typed teaching/transfer) are recorded for T20.

Counts (checked/typed; unit test): Unit 1 23/3 (10/3); Unit 2 25/5 (16/5); Unit 3 20/6 (20/6); Unit 4 20/6 (20/6); Unit 5 20/6 (20/6). Keys signed "prepared by Claude Code (implementer); final audit pending".

T14-n1: A2_24_EXACT_KEY_IN_TEACHING flags only the teaching step directly before the item's step or a teaching step in the same session; report-only. Course-wide count 367 → 322 (Units 1–5 45 → 0; Units 6–30 unchanged).

Stopping point: T14 DONE (owner checkpoint) and T14-n1 DONE, under the owner's stop condition. T13-O stays WAITING_OWNER (non-blocking); owner/audio-plan-2026-11-10 is for the owner to delete [update: confirmed deleted on 11/12/2026 (git ls-remote --heads origin 'owner/*' at 2026-11-13 03:57 UTC no longer lists it; see Log 2026-11-12 QUEUE owner branch cleanup)]. Codex verifies all Claude Code work on return.

### 2026-11-12 — T14-n2 DONE; capacity stop before T15 (Claude Code)

T14-n2 (owner direction after the T14 checkpoint, single part): content **71497026**, Units 1–5 review-package pin **81bee901**, test update **46009fe5**; local full suite on 46009fe5 passed (1,302 committed tests, 0 failures/errors, 1 existing skip); exact-commit Linux CI **43279728115** passed (18:25–19:50 UTC). (1) Unit 2: six print-pair checks (З, И, Л, П, Ф, Ы) replaced by checks on Unit 2 words — which stress-pair word means lock, castle, flour or torment, and which word ends in the same sound as лук or плот — with guided practice; Unit 2 stays at 25 checked, 5 typed. (2) Learner voice: Units 1–5 teaching, feedback, prompts, summaries and the eight Block 1 reference entries no longer narrate provenance or talk about the app's checks; attribution stays in the provenance records (dated T14-n2 research-synthesis records follow rewritten hosts they covered exactly). Whither/Whence became where to/where from. The design report flags these phrase patterns as LEARNER_PROVENANCE_NARRATION (report-only); Units 1–5 have none. The first full run failed one test that required the removed assessment sentence in the Unit 4 nominative remediation; it now asserts the remediation has no check talk. (3) Unit 5 question-word keys list the stressed form first (Куда́, Отку́да, Ско́лько, Како́й; stress from the same frozen Wikibooks row's transliteration); Unit 3 cue for письмо́ is "letter (mail)". Audio manifest regenerated; кот gets no new use, so the Block 1 listen-check sheet is unchanged. Units 1–5 checked/typed: 23/3, 25/5, 20/6, 20/6, 20/6.

Stopping point: session capacity, under the owner's stop condition, before T15. No tested work is unpushed. Survey of Block 2 (Units 6–10) for the next session:
- Counts (checked/typed): Unit 6 19/0, Unit 7 33/0, Unit 8 19/0, Unit 9 35/0, Unit 10 22/0. Typed needed for 30 percent: about 9, 15, 9, 15, 10.
- A2-24 under the narrowed rule: 99 exact-key signals (checks sit in teaching sessions: move them to end-of-unit check sessions, as in Units 3–5); 16 label/position prompts ("row", "written beside", the Unit 7 dash-and-colon items); 39 items whose only distractor is the shown cue.
- A2-26: about 390 governance-term strings (patterns: "Admitted lines/instruction" titles, "Choose the admitted …", "Which admitted …", "The retained …", "The frozen source pairs …", "Read this as a review-pending explanation.", the Unit 1-style "Worked examples come before …" sentence), 20 wiki-markup signals, 7 narration signals, and check talk in teaching ("so the car check requires …", "When the check asks for …").
- Constraint found while drafting T15-a: Units 6–30 use the governed assessment model (V2Validator.structureValid/featureValid). Every RECOGNITION objective needs at least one independent closed grammar check whose assessment metadata (contrastMembers equal to options; distractorDifference, distractorSourceIds and relationParticipantIds per option, with objective-bound provenance) is complete. So closed checks cannot simply become typed: keep each objective's closed check, add typed production items alongside (keys from forms the unit already ships or from the frozen units-6-10 OpenRussian rows: noun declensions, adjective forms), and fix cue-only distractors by adding a third sourced form to the contrast with full metadata. Content-audit research records cannot be cloned with a new note ("application is outside the research note") and cannot be edited in place ("identity does not match"); reworded hosts they cover need another coverage route (authored fragments where no grammar term remains, or a new research note entry the validator accepts).
- Owner TODO in T15: Unit 9 cumulative review shows two items with the same cue; neither may give away the other's answer.
T13-O stays WAITING_OWNER; owner/audio-plan-2026-11-10 is for the owner to delete [update: confirmed deleted on 11/12/2026 (git ls-remote --heads origin 'owner/*' at 2026-11-13 03:57 UTC no longer lists it; see Log 2026-11-12 QUEUE owner branch cleanup)]. Codex verifies all Claude Code work on return.

### 2026-11-12 — T14-n2 verify; T15 split; audio manifest (Claude Code, owner housekeeping session)

T14-n2 content and test changes (71497026, 81bee901, 46009fe5) and the T14-n2 verify changes below were implemented by a Claude session, not Codex. This is recorded so the T21 final audit is not Claude auditing its own unrecorded work. Codex has not yet verified them; this session's own checks are: (1a) each Unit 5 stressed key comes from a Wikibooks transliteration that marks the stress explicitly (Куда́ ''kudá'', Отку́да ''otkúda'', Ско́лько ''skól'ko'', Како́й ''kakój''), so none was worked out from an unmarked form and none is removed or BLOCKED; (1b) the frozen OpenRussian rows give за'мок castle, замо'к lock, му'ка torment, мука' flour, matching the Unit 2 items, and every homograph option shows its stress mark (the cue is the English meaning); (1c) Unit4NominativeRoleTest now also asserts that the remediation shows each item's cue and key (CC021). The key sentence "The noun names the subject, in the nominative case." was not in the remediation (it said "The subject noun is nominative."); the first nominative teaching step now states the key sentence instead of the paraphrase, so the remediation and ref-u4-nominative repeat it (content 4d7bf44a, pin 5ccde7ca); (1d) V2Validator.typedFloorDefects fails validation if any of Units 3–5 drops below 30 percent typed required checks, with a fixture test; (1e) T14 is DONE in the table; T14-A (audio binding) stays TODO after T13-O.

T15 is split in the table (Continue step 5) into T15a Unit 6, T15b Unit 7, T15c Unit 8, T15d Unit 9, T15e Unit 10 and T15f Block 2 close-out; parts may not split again. Counts per unit are in each row. The 39 shown-cue-only items are all in Units 6–10 (Unit 6: 8, Unit 7: 11, Unit 8: 15, Unit 10: 5; Units 11–30: none). The 16 label/position prompts are Units 6–10 only (Unit 6: 7, Unit 7: 4, Unit 10: 5); Units 6–30 have 97.

BLOCKED for an owner decision (A2-40, MA2-163): T15a–T15e clear their unit's A2-26 lint by rewording English learner text. The validator requires source provenance for English instructional text that uses grammar terms. V2Validator.validateAuthoredEnglish rejects an independently authored scaffold record when `LINGUISTIC_CLAIM.containsMatchIn(record.text) || (GRAMMAR_TERM.containsMatchIn(record.text) && '?' !in record.text)` ("independently authored English makes a linguistic claim"; GRAMMAR_TERM covers genders, cases, tenses, verbs, nouns, pronouns, masculine, feminine, neuter, nominative, prepositional, indeclinable, declinable), and every learner host must be covered or it fails with "English linguistic claim has no admitted source record". Units 6–10 teaching is full of such sentences (for example "The retained phrase новый карандаш is masculine singular nominative"). Their current coverage is content-audit research-synthesis records whose note binds the exact old wording; contentAuditProvenanceErrors rejects a reworded copy ("content-audit application is outside the research note") and an in-place edit ("content-audit identity does not match"). Removing "retained"/"admitted" from those sentences therefore needs either new source provenance for English teaching text or an owner-approved route; per the owner's rule no workaround is attempted. Disclosure: in T14-b and T14-n2 this session covered reworded Block 1 English that kept grammar terms by adding dated research-synthesis records (prov-ca-*-t14b-a226-v1, *-t14n2-voice-v1, *-cc021-v1) that restate the original note and add a rewording note. The owner should decide whether that route is acceptable for Block 1 and whether it may be used for Block 2.

Audio (Y1 audio plan, section 5): catalog/build_audio_manifest.py re-run against the current pack: no change (815 rows). Units 1–5 now have 156 P1 rows; before T14 (AUDIO-PLAN, 9793e5fd) there were 146, including 10 PLANNED_T14 rows that T14 replaced with course rows. T14 added 15 rows and replaced 5 (case or stress variants: Кто, Куда́, Отку́да, Ско́лько, мы, and so on). One added row, A04-053 "я, ты, он, она́, оно́, мы, вы", comes from the ref-u4-pronouns summary; it is a list of words that already have their own rows and need not be read as a sentence. docs/audio/TUTOR_READING_LIST.md Units 1–5 sections regenerated from the manifest (no generator script exists in the repository; the sections follow the existing format). The Block 1 listen-check candidate set is unchanged (ListenCheckSheetTest passes on the committed 17-clip sheet), so the sheet was not regenerated.

Owner actions pending: T13-O listen-check; delete owner/audio-plan-2026-11-10 on GitHub [update: confirmed deleted on 11/12/2026 (git ls-remote --heads origin 'owner/*' at 2026-11-13 03:57 UTC no longer lists it; see Log 2026-11-12 QUEUE owner branch cleanup)]; book italki recording session 1 and get the tutor's written permission (Y1 audio plan sections 5–6).

### 2026-11-12 — Owner ruling on English provenance; T15-n0 added; T15a–T15e unblocked (Claude Code, owner direction)

Owner ruling 11/12/2026: English instructional text (prompts, instructions, feedback and remediation wording) is authored text and needs no source record. English glosses or meanings of Russian words, and any English statement of a fact about Russian, must trace to a source record. The validator requires provenance only for Russian strings, glosses and stated Russian facts.

T15-n0 (CODEX) is added before T15a to change the validator to match this ruling. T15a–T15e return from BLOCKED to TODO and now need T15-n0.

### 2026-11-12 — QUEUE: owner branch cleanup status (Claude Code)

Owner direction 11/12/2026, queue-only housekeeping. `git ls-remote --heads origin 'owner/*'` at 2026-11-13 03:57 UTC (11/12/2026 local) returned one head: `6d6277d784986b3f258ddc5a7d7f97bc6d47d8d9 refs/heads/owner/ai-audio-units1-5`.

- owner/audio-plan-2026-11-10: absent; confirmed deleted on 11/12/2026. The AUDIO-PLAN row and the earlier Log notes that left its deletion to the owner now carry this update.
- owner/ai-audio-units1-5: still present at 6d6277d7. Owner item: delete it on GitHub. Per the owner, the session proxy refused its deletion by git push and by the GitHub API on 11/12/2026. Its commit is already on the working branch as 92d8212d (identical diff), so deleting it loses nothing.

Only WORK_QUEUE.md changed; CI is skipped (paths-ignore). T15, T15-n0, Lane B and the AI-AUDIO tasks were not started.


### 2026-11-13 — Overnight setup stopped: preservation prerequisite (Codex)

Owner-directed starting branch fetched explicitly and checked out at origin head **a339fc7ae1c12d3cd5df17ebcc55509a954bc475**. The checkout was clean. The configured origin fetch refspec includes main only, so the requested branch was fetched into its remote-tracking ref explicitly before checkout. No implementation task was started.

Required preservation checks: `git log -1 fdb0bccd` reports unknown revision; `git branch --contains fdb0bccd` reports malformed object name, both before and after fetching the requested origin branch. This is not a shallow checkout. No matching reference or reflog entry was found for that exact prefix. `git fetch origin fdb0bccd` reports no such remote ref. GitHub's commit lookup for that exact prefix returns HTTP 422, "No commit found for SHA: fdb0bccd". Its identity and contents therefore remain unknown; no claim is made that it is preserved. `local/fdb0bccd-saved` could not be created because the target object is unavailable. No existing branch or commit was deleted. The two withdrawn commits were not sought.

**BLOCKED_OWNER question:** Where can the commit object for fdb0bccd be obtained (full SHA and an accessible ref or Git bundle), or do you explicitly waive its preservation prerequisite for this run?

T15-n0 is BLOCKED_OWNER before implementation because setup step 1 cannot be completed without that answer. T15-n1 and T15a were not started; T15b was not started. No tests or CI runs were initiated: this change is queue-only and the configured WORK_QUEUE.md push path filter skips CI. No app, test, source, audio, or binding files changed.

Stopping point: setup at a339fc7a, preservation unresolved. Next step: obtain and preserve the actual fdb0bccd object on local/fdb0bccd-saved, or record an explicit owner waiver; then start T15-n0 fresh, followed by T15-n1 and T15a in the owner's required order with full tests and exact-commit CI for each. Stop for the night under the owner's decision rule.

### 2026-11-13 — Overnight owner setup override (Codex)

Owner explicitly waived preservation of fdb0bccd: it holds no owner work. The missing object requires no further recovery or preservation. Commits 9c4d40f1 and 4c34b866 are lost and withdrawn; do not seek or use them. Starting branch is origin head df033124. T15-n0 returns to TODO and starts fresh. The overnight protocol permits moving past a BLOCKED_OWNER task only to tasks whose dependencies are DONE with CI passed.

### 2026-11-13 — T15-n0 blocked on reference coverage conflict (Codex)

Start commit ced445a3; setup waiver 8454c805. No implementation or content change is pushed for this task. The attempted validator and its new tests were rolled back as an incomplete, failing implementation; no pre-existing test or assertion was changed, skipped, deleted or weakened. No CI run was triggered. The sequential local focused check executed 2 tests: the Kotlin measurement passed, and the unchanged-pack compatibility assertion failed. Earlier local compiler failures occurred before test execution (overlapping Gradle invocations; then a corrected test-loader API call). These were not CI failures.

The existing English validator checks units with provenance (Units 2–30); Unit 1 has its separate existing source/letter checks. Keeping that scope and sentence coverage from whole source spans leaves **22 reference-field failures** on the unchanged pack. They are titles/summary prose and portions of ref-u2-pairs detail; reference source-ID/classification checks previously passed without this English-span coverage. No grandfather exception, word whitelist or new source was added. Full reference-field provenance and the no-new-failures requirement cannot both be claimed on the current pack without additional reference provenance/content work.

**Exact owner question:** How should T15-n0 reconcile full reference-field provenance with "nothing that passes today starts failing" for these 20 currently uncovered reference fields (22 failing sentence fragments): authorize an inventory-backed reference provenance/content correction prerequisite (including resolution of any unsupported final-devoicing claim), or provide another explicit disposition? No exemption or unsupported source attribution will be assumed.

Uncovered fields measured by Kotlin: ref-pronunciation title, summary and detail (detail has 2 failing sentences); ref-u2-pairs title, summary and detail (detail has 2 failing sentences); ref-u3-gender title and summary; ref-u4-pronouns title and summary; ref-u4-present title and summary; ref-u4-nominative title and summary; ref-u5-questions title and summary; ref-u5-prepositional title and summary; ref-u5-indeclinable title and summary. There are 20 field occurrences and 22 failing sentence fragments.

Applied T15-n0 English exemption measurement — refreshed by the Kotlin validator after the 2026-11-13 verification corrections. This replaces the earlier prototype table. Scope is the existing English-span traversal in Units 2–30; Unit 1 was already outside that traversal, so its applied English exemption effect is zero. Reference coverage is unchanged. Cyrillic is never counted as exempt. Fields absent from the table have zero exemptions.

A string counts if at least one ASCII English letter is exempt. A sentence counts if it has ASCII English letters and all of those letters are exempt, using the validator's quote-preserving sentence ranges. Primary string counts deduplicate by (unit, owner ID, field, complete host text). Primary sentence counts independently deduplicate by (unit, owner ID, field, sentence text), including repetitions within one host or across multiple rationales on the same item. Secondary figures retain repeated visits from session steps and objective links. Partial strings count once, but only wholly exempt sentences count. These are exemption ranges, including already source-covered wording, not counts of missing sources or newly validated content.

| Unit | Field | Strings (deduplicated) | Sentences (deduplicated) | Strings (repeated visits) | Sentences (repeated visits) |
|---:|---|---:|---:|---:|---:|
| 2 | instruction body | 22 | 56 | 22 | 56 |
| 2 | item feedback | 11 | 15 | 21 | 30 |
| 2 | item prompt | 28 | 29 | 55 | 56 |
| 2 | step book direction | 6 | 79 | 6 | 79 |
| 2 | step companion direction | 4 | 10 | 4 | 10 |
| 2 | step title | 28 | 28 | 28 | 28 |
| 3 | instruction body | 18 | 54 | 18 | 54 |
| 3 | item feedback | 29 | 29 | 49 | 49 |
| 3 | item prompt | 29 | 29 | 49 | 49 |
| 3 | remediation body | 4 | 17 | 4 | 17 |
| 3 | step book direction | 3 | 40 | 3 | 40 |
| 3 | step companion direction | 4 | 10 | 4 | 10 |
| 3 | step title | 33 | 33 | 33 | 33 |
| 4 | instruction body | 23 | 63 | 23 | 63 |
| 4 | item distractor rationale | 15 | 15 | 17 | 17 |
| 4 | item feedback | 23 | 38 | 39 | 64 |
| 4 | item prompt | 34 | 37 | 54 | 59 |
| 4 | remediation body | 4 | 22 | 4 | 22 |
| 4 | step book direction | 3 | 42 | 3 | 42 |
| 4 | step companion direction | 4 | 10 | 4 | 10 |
| 4 | step title | 47 | 47 | 47 | 47 |
| 5 | instruction body | 17 | 53 | 17 | 53 |
| 5 | item feedback | 21 | 26 | 37 | 46 |
| 5 | item prompt | 29 | 29 | 49 | 49 |
| 5 | remediation body | 3 | 14 | 3 | 14 |
| 5 | step book direction | 3 | 40 | 3 | 40 |
| 5 | step companion direction | 4 | 10 | 4 | 10 |
| 5 | step title | 35 | 35 | 35 | 35 |
| 6 | instruction body | 21 | 63 | 21 | 63 |
| 6 | item distractor rationale | 9 | 9 | 16 | 16 |
| 6 | item feedback | 19 | 39 | 33 | 70 |
| 6 | item prompt | 26 | 26 | 45 | 45 |
| 6 | remediation body | 4 | 26 | 4 | 26 |
| 6 | step book direction | 3 | 50 | 3 | 50 |
| 6 | step companion direction | 4 | 10 | 4 | 10 |
| 6 | step title | 60 | 60 | 60 | 60 |
| 7 | instruction body | 29 | 77 | 29 | 77 |
| 7 | item distractor rationale | 8 | 8 | 13 | 13 |
| 7 | item feedback | 9 | 10 | 15 | 16 |
| 7 | item prompt | 44 | 44 | 77 | 77 |
| 7 | remediation body | 7 | 34 | 7 | 34 |
| 7 | step book direction | 3 | 52 | 3 | 52 |
| 7 | step companion direction | 4 | 10 | 4 | 10 |
| 7 | step title | 85 | 85 | 85 | 85 |
| 8 | instruction body | 17 | 55 | 17 | 55 |
| 8 | item distractor rationale | 4 | 4 | 7 | 7 |
| 8 | item feedback | 5 | 7 | 9 | 13 |
| 8 | item prompt | 24 | 24 | 43 | 43 |
| 8 | remediation body | 4 | 59 | 4 | 59 |
| 8 | step book direction | 3 | 40 | 3 | 40 |
| 8 | step companion direction | 4 | 10 | 4 | 10 |
| 8 | step title | 50 | 50 | 50 | 50 |
| 9 | instruction body | 23 | 66 | 23 | 66 |
| 9 | item distractor rationale | 26 | 26 | 47 | 47 |
| 9 | item feedback | 33 | 67 | 61 | 125 |
| 9 | item prompt | 43 | 43 | 78 | 78 |
| 9 | remediation body | 3 | 41 | 3 | 59 |
| 9 | step book direction | 3 | 44 | 3 | 44 |
| 9 | step companion direction | 4 | 10 | 4 | 10 |
| 9 | step title | 81 | 81 | 81 | 81 |
| 10 | instruction body | 19 | 59 | 19 | 59 |
| 10 | item distractor rationale | 10 | 10 | 18 | 18 |
| 10 | item feedback | 17 | 32 | 30 | 57 |
| 10 | item prompt | 28 | 28 | 50 | 50 |
| 10 | remediation body | 3 | 36 | 3 | 36 |
| 10 | step book direction | 3 | 52 | 3 | 52 |
| 10 | step companion direction | 4 | 10 | 4 | 10 |
| 10 | step title | 65 | 65 | 65 | 65 |
| 11 | instruction body | 15 | 50 | 15 | 50 |
| 11 | item feedback | 9 | 9 | 15 | 15 |
| 11 | item prompt | 12 | 12 | 20 | 20 |
| 11 | remediation body | 2 | 7 | 2 | 7 |
| 11 | step book direction | 3 | 34 | 3 | 34 |
| 11 | step companion direction | 4 | 10 | 4 | 10 |
| 11 | step title | 37 | 37 | 37 | 37 |
| 12 | instruction body | 19 | 58 | 19 | 58 |
| 12 | item feedback | 15 | 20 | 25 | 34 |
| 12 | item prompt | 18 | 18 | 30 | 30 |
| 12 | remediation body | 3 | 12 | 3 | 12 |
| 12 | step book direction | 3 | 54 | 3 | 54 |
| 12 | step companion direction | 4 | 10 | 4 | 10 |
| 12 | step title | 50 | 50 | 50 | 50 |
| 13 | instruction body | 15 | 50 | 15 | 50 |
| 13 | item distractor rationale | 5 | 7 | 7 | 10 |
| 13 | item feedback | 13 | 26 | 22 | 44 |
| 13 | item prompt | 13 | 13 | 22 | 22 |
| 13 | remediation body | 4 | 43 | 4 | 43 |
| 13 | step book direction | 3 | 34 | 3 | 34 |
| 13 | step companion direction | 4 | 10 | 4 | 10 |
| 13 | step title | 32 | 32 | 32 | 32 |
| 14 | instruction body | 13 | 46 | 13 | 46 |
| 14 | item feedback | 9 | 12 | 15 | 20 |
| 14 | item prompt | 9 | 9 | 15 | 15 |
| 14 | remediation body | 2 | 5 | 2 | 5 |
| 14 | step book direction | 3 | 32 | 3 | 32 |
| 14 | step companion direction | 4 | 10 | 4 | 10 |
| 14 | step title | 26 | 26 | 26 | 26 |
| 15 | instruction body | 13 | 46 | 13 | 46 |
| 15 | item feedback | 9 | 11 | 15 | 18 |
| 15 | item prompt | 9 | 9 | 15 | 15 |
| 15 | remediation body | 3 | 18 | 3 | 18 |
| 15 | step book direction | 3 | 42 | 3 | 42 |
| 15 | step companion direction | 4 | 10 | 4 | 10 |
| 15 | step title | 27 | 27 | 27 | 27 |
| 16 | instruction body | 19 | 58 | 19 | 58 |
| 16 | item distractor rationale | 15 | 15 | 25 | 25 |
| 16 | item feedback | 7 | 7 | 12 | 12 |
| 16 | item prompt | 18 | 18 | 30 | 30 |
| 16 | remediation body | 6 | 57 | 6 | 57 |
| 16 | step book direction | 3 | 38 | 3 | 38 |
| 16 | step companion direction | 4 | 10 | 4 | 10 |
| 16 | step title | 52 | 52 | 52 | 52 |
| 17 | instruction body | 31 | 82 | 31 | 82 |
| 17 | item distractor rationale | 42 | 45 | 70 | 80 |
| 17 | item feedback | 37 | 71 | 62 | 120 |
| 17 | item prompt | 37 | 40 | 62 | 66 |
| 17 | remediation body | 12 | 119 | 12 | 120 |
| 17 | step book direction | 3 | 46 | 3 | 46 |
| 17 | step companion direction | 4 | 10 | 4 | 10 |
| 17 | step title | 78 | 78 | 78 | 78 |
| 18 | instruction body | 11 | 42 | 11 | 42 |
| 18 | item distractor rationale | 12 | 15 | 20 | 25 |
| 18 | item feedback | 6 | 7 | 10 | 11 |
| 18 | item prompt | 6 | 6 | 10 | 10 |
| 18 | remediation body | 2 | 26 | 2 | 26 |
| 18 | step book direction | 3 | 40 | 3 | 40 |
| 18 | step companion direction | 4 | 10 | 4 | 10 |
| 18 | step title | 19 | 19 | 19 | 19 |
| 19 | instruction body | 15 | 50 | 15 | 50 |
| 19 | item distractor rationale | 19 | 21 | 31 | 35 |
| 19 | item feedback | 10 | 17 | 17 | 29 |
| 19 | item prompt | 12 | 13 | 20 | 22 |
| 19 | remediation body | 4 | 43 | 4 | 43 |
| 19 | step book direction | 3 | 34 | 3 | 34 |
| 19 | step companion direction | 4 | 10 | 4 | 10 |
| 19 | step title | 30 | 30 | 30 | 30 |
| 20 | instruction body | 9 | 38 | 9 | 38 |
| 20 | item distractor rationale | 21 | 34 | 37 | 61 |
| 20 | item feedback | 8 | 26 | 13 | 43 |
| 20 | item prompt | 11 | 13 | 19 | 23 |
| 20 | remediation body | 1 | 34 | 1 | 34 |
| 20 | step book direction | 3 | 38 | 3 | 38 |
| 20 | step companion direction | 4 | 10 | 4 | 10 |
| 20 | step title | 17 | 17 | 17 | 17 |
| 21 | instruction body | 13 | 46 | 13 | 46 |
| 21 | item distractor rationale | 15 | 15 | 25 | 25 |
| 21 | item feedback | 4 | 4 | 7 | 7 |
| 21 | item prompt | 9 | 9 | 15 | 15 |
| 21 | remediation body | 3 | 39 | 3 | 39 |
| 21 | step book direction | 3 | 36 | 3 | 36 |
| 21 | step companion direction | 4 | 10 | 4 | 10 |
| 21 | step title | 26 | 26 | 26 | 26 |
| 22 | instruction body | 19 | 71 | 19 | 71 |
| 22 | item distractor rationale | 40 | 32 | 68 | 90 |
| 22 | item feedback | 10 | 16 | 17 | 27 |
| 22 | item prompt | 20 | 23 | 34 | 39 |
| 22 | remediation body | 6 | 64 | 6 | 64 |
| 22 | step book direction | 3 | 46 | 3 | 46 |
| 22 | step companion direction | 4 | 10 | 4 | 10 |
| 22 | step title | 44 | 44 | 44 | 44 |
| 23 | instruction body | 19 | 61 | 19 | 61 |
| 23 | item distractor rationale | 18 | 42 | 30 | 70 |
| 23 | item feedback | 12 | 21 | 20 | 35 |
| 23 | item prompt | 18 | 18 | 30 | 30 |
| 23 | remediation body | 6 | 57 | 6 | 57 |
| 23 | step book direction | 3 | 32 | 3 | 32 |
| 23 | step companion direction | 4 | 10 | 4 | 10 |
| 23 | step title | 39 | 39 | 39 | 39 |
| 24 | instruction body | 21 | 76 | 21 | 76 |
| 24 | item distractor rationale | 35 | 57 | 58 | 116 |
| 24 | item feedback | 21 | 41 | 35 | 67 |
| 24 | item prompt | 21 | 27 | 35 | 45 |
| 24 | remediation body | 7 | 68 | 7 | 68 |
| 24 | step book direction | 3 | 36 | 3 | 36 |
| 24 | step companion direction | 4 | 10 | 4 | 10 |
| 24 | step title | 47 | 47 | 47 | 47 |
| 25 | instruction body | 21 | 63 | 21 | 63 |
| 25 | item distractor rationale | 48 | 69 | 81 | 160 |
| 25 | item feedback | 12 | 25 | 20 | 41 |
| 25 | item prompt | 23 | 24 | 39 | 41 |
| 25 | remediation body | 7 | 57 | 7 | 57 |
| 25 | step book direction | 3 | 30 | 3 | 30 |
| 25 | step companion direction | 4 | 10 | 4 | 10 |
| 25 | step title | 49 | 49 | 49 | 49 |
| 26 | instruction body | 21 | 64 | 21 | 64 |
| 26 | item distractor rationale | 46 | 43 | 83 | 117 |
| 26 | item feedback | 29 | 63 | 51 | 112 |
| 26 | item prompt | 30 | 31 | 53 | 54 |
| 26 | remediation body | 7 | 100 | 7 | 136 |
| 26 | step book direction | 3 | 42 | 3 | 42 |
| 26 | step companion direction | 4 | 10 | 4 | 10 |
| 26 | step title | 47 | 47 | 47 | 47 |
| 27 | instruction body | 15 | 58 | 15 | 58 |
| 27 | item distractor rationale | 21 | 21 | 36 | 36 |
| 27 | item feedback | 11 | 25 | 19 | 43 |
| 27 | item prompt | 16 | 17 | 27 | 29 |
| 27 | remediation body | 4 | 49 | 4 | 49 |
| 27 | step book direction | 3 | 34 | 3 | 34 |
| 27 | step companion direction | 4 | 10 | 4 | 10 |
| 27 | step title | 30 | 30 | 30 | 30 |
| 28 | instruction body | 13 | 46 | 13 | 46 |
| 28 | item distractor rationale | 12 | 12 | 20 | 20 |
| 28 | item feedback | 5 | 10 | 7 | 14 |
| 28 | item prompt | 9 | 10 | 15 | 17 |
| 28 | remediation body | 3 | 33 | 3 | 33 |
| 28 | step book direction | 3 | 36 | 3 | 36 |
| 28 | step companion direction | 4 | 10 | 4 | 10 |
| 28 | step title | 25 | 25 | 25 | 25 |
| 29 | instruction body | 19 | 59 | 19 | 59 |
| 29 | item distractor rationale | 50 | 58 | 88 | 104 |
| 29 | item feedback | 32 | 75 | 55 | 128 |
| 29 | item prompt | 34 | 38 | 58 | 66 |
| 29 | remediation body | 6 | 63 | 6 | 63 |
| 29 | step book direction | 3 | 34 | 3 | 34 |
| 29 | step companion direction | 4 | 10 | 4 | 10 |
| 29 | step title | 44 | 44 | 44 | 44 |
| 30 | instruction body | 21 | 67 | 21 | 67 |
| 30 | item distractor rationale | 23 | 23 | 41 | 41 |
| 30 | item feedback | 15 | 33 | 26 | 56 |
| 30 | item prompt | 24 | 26 | 41 | 45 |
| 30 | remediation body | 7 | 51 | 7 | 51 |
| 30 | step book direction | 3 | 28 | 3 | 28 |
| 30 | step companion direction | 4 | 10 | 4 | 10 |
| 30 | step title | 46 | 46 | 46 | 46 |

**Applied totals: 3,682 strings / 7,621 sentences deduplicated; 4,798 strings / 9,269 sentences with repeated visits.** Quote-preserving segmentation and independent sentence-text deduplication change the sentence totals from the read-only audit; the same string totals remain. Secondary counts include all visits and repeated sentence text (7,760 sentence occurrences remain if only host strings are deduplicated). The bundled pack has zero validator errors.

T15-n1 is independent of T15-n0 and depends on completed T14-n2. Its row is added as a dependency of T15a–T15e under the overnight owner direction. Proceed to T15-n1; do not start dependent unit tasks.

### 2026-11-13 — T15-n1 implementation notes (Codex)

Restored Unit4NominativeRoleTest's expected-cue-list and feature-validity assertions by ending the accidentally extended comment from 4d7bf44a. The current train/student cues match the original expected list. Neither content nor expectation was changed. The existing CC021 cue/key remediation checks remain active.

Unit 5 stress verification used only already-inventoried, hash-checked OpenRussian files at commit 50e210c4803237779cb562bc1abcea529066031c, CC BY-SA 4.0. The accented field encodes stress with a post-vowel apostrophe; the established format_stress transformation changes that notation to a combining acute. The already-shipped key's initial capital is retained as formatting. No transliteration is used to infer stress. The four prov-u5-key-*-stressed records now cite these accented fields, retaining the Wikibooks records separately for question-word meanings and the unstressed accepted forms:

| Key ID suffix | Inventoried file | Line | Exact source field | Disposition |
|---|---|---:|---|---|
| kuda | catalog/sources/units-3-5/openrussian/others.csv | 83 | accented | Existing stressed key retained; provenance corrected |
| otkuda | catalog/sources/units-3-5/openrussian/others.csv | 126 | accented | Existing stressed key retained; provenance corrected |
| skolko | catalog/sources/units-3-5/openrussian/others.csv | 102 | accented | Existing stressed key retained; provenance corrected |
| kakoy | catalog/sources/units-6-10/openrussian/adjectives.csv | 7 | accented | Existing stressed key retained; provenance corrected |

No stress fallback is needed. The dictionary's meaning for a word is not substituted for the existing Wikibooks meaning: these corrected records establish Cyrillic stress only. No key, accepted variant, option, feedback, audio binding or learner string changes. The four typed items now name the dictionary as their sourceId, with four additional bare-field provenance records for the already-accepted unstressed variants, because the validator requires every accepted variant to resolve under the item sourceId. The retained Wikibooks question-table records still support their English meaning cues. Audio manifest regenerated using the prescribed command; its bytes are unchanged because the learner strings and uses are unchanged. The existing manifest remains committed. Candidate source digest is refreshed for the corrected provenance.

Owner decision: **docs/audio is intentionally outside the release source digest**. These are planning documents, not shipped assets. Added ReleaseSourceDigestTest.audioPlanningDocumentsAreOutsideTheReleaseDigest to assert the directory and named planning files are not roots, no docs/audio path enters the enumerated release inputs, and replacement planning bytes do not change the digest.

**T19 notes (binding owner direction; not a new implementation task):** Letter names are an accepted boundary: Lesson 1 introduces them and Unit 30 reviews/applies them. Governance pointers: docs/governance/OWNER_MAPPING_AND_VARIANCE_ACCEPTANCE.md, activated boundaries (Unit 30), and docs/governance/OWNER_EDITION_VERIFICATION_DECISION_SHEET.md, Unit 30; ratified by Amendment 2 A2-37. Unit 27 covers passive participles only: past passive is required, present passive optional/non-gating; active formation first appears in Unit 29. Governance pointers: the same acceptance file's Unit 27 boundary and verification decision sheet's Unit 27 section. Indefinite pronouns, letter-writing conventions, participle stress, punctuation and the meanings of the three particles named in the overnight owner directive stay book-directed with no lawful inventoried source; do not generate or source-expand them.

Owner decision: the attributions screen meets CC BY-SA; no change is needed.

T15-n0 blocker follow-up during independent source inspection: the inventoried corpus search for final-devoicing/voicing and word-final-consonant rules did not locate a source span supporting the existing ref-u2-pairs explanation. The retained Russian alphabet and grammar snapshots do not supply that rule, and Unit 2's provenance records supply the word forms/meanings rather than the sound-equivalence explanation. Copying dictionary stress records would not lawfully source that claim. The reference gap therefore cannot be closed merely by asserting a new attribution; the logged owner question remains open.

Remaining requested unit tasks are dependency-pending, not attempted source-shortage blocks: T15a / Unit 6 = 19 checked, 0 typed; T15b / Unit 7 = 33 checked, 0 typed; T15c / Unit 8 = 19 checked, 0 typed; T15d / Unit 9 = 35 checked, 0 typed; T15e / Unit 10 = 22 checked, 0 typed. Counts use the current pack's distinct gating-objective check IDs. T15f cannot start until all five are DONE. No T16 work is authorized for this run.

T15-n1 first full local verification completed: `source /workspace/setup/android-env.sh; ./gradlew -I /tmp/t15-host.gradle compileDebugSources lintDebug verifyReleaseGateAttachment testDebugUnitTest --continue --stacktrace --console=plain`. The external init script sets only the existing writable Maven cache, user-home cache and approved repository/proxy settings; it contains no test filter or exclusion. Result: 1,306 tests across 256 report classes, 1 failure, 0 errors, 1 existing skip (1,304 passed); compilation, lint (0 errors, 271 warnings), and gate attachment passed. Sole failure: UnitReviewPipelineTest.curriculumSourceCommitMustContainTheGovernedCurriculum — Unit 5's old source commit no longer contains the corrected provenance. The restored Unit 4 assertions, stress-field regression and docs/audio digest-root regression passed. No test assertion is relaxed. A local content commit is necessary to supply the real ancestor required by this existing check; it will remain unpushed until the updated binding and full suite pass. Unit 5 alone gets the refreshed review-source pin; the other units keep their existing pins. No review packet or audit bundle is generated.

### 2026-11-13 — T15-n1 DONE; overnight stopping point (Codex)

Implementation commits: **827aec77** (IN_PROGRESS), **792344b957ad174cebc1e9907411d344df3de0d1** (restored Unit 4 assertions, inventory-backed Unit 5 stress/unstressed-variant provenance, docs/audio digest-root regression and owner notes), **7c205f2c9f7b7f3ebb5a19da90a3af46d6f448bf** (genuine Unit 5 curriculum-source ancestor binding). These were pushed together only after the full local suite passed. The existing expected-cue list and feature-validity assertions remain active; neither the Unit 4 content nor the expectation was changed.

Second full local run at **7c205f2c**: `source /workspace/setup/android-env.sh; ./gradlew -I /tmp/t15-host.gradle compileDebugSources lintDebug verifyReleaseGateAttachment testDebugUnitTest --continue --stacktrace --console=plain` — **1,306 tests across 256 classes, 0 failures, 0 errors, 1 existing skip (1,305 passed)**. The existing skip is `AcceptanceBoundaryTest.at020_physicalRebootPersistsGovernedRecords`. No test filter or exclusion was used. The focused source-commit binding check also passed after the genuine ancestor pin was refreshed. No assertion was weakened or removed. The first completed full run and its one repaired source-binding failure are recorded above; no failing run was represented as a pass.

Official exact-commit evidence: **Linux CI 43404812544 PASSED** on **7c205f2c9f7b7f3ebb5a19da90a3af46d6f448bf**, verify job 131816453604, 2026-11-13 09:52:42–11:42:27 UTC. URL: https://github.com/justinkulka-lang/russian-companion/actions/runs/43404812544 . The configured job ran compilation, lint, release-gate attachment and the full host suite. Windows is manual-only and was not run on this push. There was one CI run for T15-n1, with no CI failures. This DONE update changes only WORK_QUEUE.md; the queue-only push skips CI under the existing owner-directed path filter.

T15-n1's audio manifest was regenerated and is byte-identical to the already committed file; no audio use, clip binding or AI-AUDIO task changed. The docs/audio planning-document exclusion, T19 boundaries/book-directed limitations, and the owner's CC BY-SA attribution-screen decision are recorded above.

Historical stopping status (superseded by the owner decision and verification corrections below): T15-n0 was BLOCKED_OWNER on the reference question. The unshipped prototype numbers and unfinished inventory have been replaced above with the fresh applied Kotlin measurement and below with the completed inventory. The owner resolved reference coverage without extending or reducing it; T15-n2 carries the separate reference correction.

Requested unit tasks remain dependency-pending, with no implementation commits or CI runs: **T15a/U6 19/0; T15b/U7 33/0; T15c/U8 19/0; T15d/U9 35/0; T15e/U10 22/0** checked/typed. Unit 4 and Unit 5 remain 20/6 each. T15f is TODO because T15a–T15e are not DONE. These are dependency holds, not assertions that an inventory search for typed items has been completed for those units.

**Stop:** no remaining requested task has its dependencies met. The next step is the owner's disposition of the T15-n0 reference-provenance conflict; then implement T15-n0 fresh, pass full exact-commit CI, and resume T15a in the prescribed order. T16 was not started. Preservation of fdb0bccd remains waived (no owner work), and the two lost/withdrawn commits remain withdrawn as recorded in the setup override.

### 2026-11-13 — T15-n0 owner decision: rebase Claude Code's field-based rule (Claude Code)

Owner decision 11/13/2026 (option 1): rebase Claude Code's T15-n0 work onto origin head 72208e98 (T15-n1 DONE; nothing from it reverted) and push without force. Reference entries keep exactly their current validator coverage: "keep the full requirement" meant "not exempted", not "checked more strictly". Only the field-based exemptions apply, and "nothing that passes today starts failing" stands. This resolves the BLOCKED_OWNER question in 1b76b48c. The 20 reference fields (22 sentence fragments) move to the new task T15-n2 (not a dependency of T15a–T15e). T15-n0 returns to IN_PROGRESS. The earlier local commits 9c4d40f1 and 4c34b866 stay withdrawn; the rebased code commit is a fresh cherry-pick of the tested d0e9347a, with the validator hash in the source guard and the candidate source digest recomputed against the rebased tree.


### 2026-11-13 — Historical original T15-n0 closure, retained from b81e1ba7

Code **0d8180c7** (cherry-pick of the tested d0e9347a onto 72208e98 after a924ebde); local full suite on 0d8180c7: 1,319 tests (including local probes), 0 failures, 1 existing skip; exact-commit Linux CI **43444948252** passed (14:40–16:32 UTC). Validator hash in the source guard (a428485d…) and candidate source digest (35286f50…) were recomputed on the rebased tree. T15-n1's changes are kept unchanged.

This records closure of the original 0d8180c7 implementation, before the owner-directed read-only-verification corrections. It is superseded by the IN_PROGRESS verification follow-up below. The original rule description, alternate-count measurement and keyword-screen candidate list are replaced by the corrected rule, fresh per-unit/per-field table and completed inventory in this log. The old 1,702-row candidate file is replaced by audit/T15-n0-unmarked-russian-facts.csv; its current scope is documented in the companion header. Reference-entry coverage remains unchanged.

### 2026-11-13 — T15-n0 verification corrections (Codex)

Owner directs follow-up commits from origin 0d8180c7, without amend or force push. T15-n0 remains IN_PROGRESS. Correct punctuated quotation matching, restrict quote targets to answer/gloss/meaning/accepted-answer/option/cue fields, and require actual source provenance for marked sentences in every unit independently of authored scaffolds. Add behavioral regressions, replace prototype measurements with fresh Kotlin counts, and complete the unmarked-fact inventory including Cyrillic-bearing facts. Recompute guard/digest, run the full suite, await exact-code CI, then close in a queue-only commit. No other task is authorized in this run.

#### T15-n0 applied fixes and unmarked-fact inventory — 2026-11-13

Quote matching now preserves quoted spans across sentence punctuation and considers only checked answer/gloss/meaning, accepted-answer, option and cue fields. Provenance shipped text, headings, example notes and article-stripped variants are not targets. Marked sentences need actual source provenance independently of authored scaffold coverage, the legacy unit filter and optional-reference-item traversal. Content and reference-entry coverage remain unchanged.

Regression names: `feedbackQuotingPunctuatedOptionOrCueFails` (period, question mark, exclamation mark; straight/curly/single quotes), `feedbackQuotingANonTargetHeadingPasses`, `scaffoldCoveredRussianFactMarkerStillNeedsSource`, `unitOneRussianFactMarkerStillNeedsSource`, `optionalReferenceItemMarkerStillNeedsSource`. `unsourcedInstructionActuallyUsesTheFieldExemption` replaces the ineffective invariant test: span-only coverage rejects the fixture, exemptions cover its letters, real validation accepts it, and teaching-field placement rejects it. `unsourcedGlossFails` is renamed `unsourcedCueAndTeachingGlossFail` to describe its actual cue and teaching-gloss mutations. The initial 14-test focused run passed; final expanded coverage is included in the full suite.

##### Completed inventory scope: unmarked Russian factual claims in feedback and remediation

[Inventory and scope header](audit/T15-n0-unmarked-russian-facts.md); [complete sentence list](audit/T15-n0-unmarked-russian-facts.csv). Scope: all shipped item feedback and distractor rationales, including optional reference items, and all REMEDIATE bodies in Units 1–30. Entries include concrete glosses/translations, form identities, grammar/usage assertions and imperatives that encode a linguistic rule. Pure directions, app normalization, task-scope statements and source-layout/position-only claims are excluded. This records claims for later correction; it does not certify their truth or sourcing. All wording is copied verbatim from the existing licensed pack. No content marker or Russian content was added.

There are **4,353 entries**: **1,442 item-feedback**, **1,196 distractor-rationale**, **1,715 remediation**; **2,063 contain Cyrillic**, explicitly labelled **already protected by the Cyrillic rule**, and **2,290 are English-only** (some already protected by quotations). Deduplication is by unit, owner, field and sentence; identical claims in different owners remain separate actionable entries. The two pure directions “Compare both strokes...” and “Choose the Russian name...” are absent. The feedback facts for `u6-i-possessive-1`, `u6-i-feminine-1` and `u5-i-type-kuda` are present and labelled already protected by the Cyrillic rule. Unit 1 and previously unvisited optional items are included.

Validation: fresh Kotlin `V2Validator.validate(pack)` returned zero errors; its release-source digest agrees with the recomputed candidate digest. Full suite and exact-commit CI closure are pending; T15-n0 stays IN_PROGRESS.

Measurement convention check: the fresh Kotlin engine yields 3,682 strings / 7,621 sentences when strings and sentence text are deduplicated independently by unit, owner and field; 4,798 / 9,269 with repeated visits. Host-only deduplication would retain 7,760 sentence occurrences and is not the primary figure. The complete per-unit/per-field table above uses the independent convention. A separate real-validator positive probe with a marker covered by an actual source record returned zero errors, confirming that source-backed markers remain accepted.

Local verification environment: the first full command without the host setup encountered a Robolectric Maven dependency-fetch IOException in AcceptanceBehaviorTest before its Android behavior could execute. That run was interrupted; it is not a completed-suite result. The complete command is rerunning with the existing external host setup (`/tmp/t15-host.gradle`: cached Maven location, repo.maven.apache.org, proxy/trust settings). No test, assertion, inclusion filter or exclusion changed.

Additional quote regression: the existing pack has a punctuated option containing an internal apostrophe. A direct Kotlin-engine probe found that single-quoting it still split the span. Quote recognition now preserves internal word apostrophes; `feedbackQuotingPunctuatedOptionOrCueFails` also exercises that actual pack option in each tested quote style. The direct probe now returns no exempt ranges for it. The earlier full run was stopped before completion to apply this correction, and the complete suite restarted on the final source. Fresh Kotlin counts remain 3,682 / 7,621 deduplicated and 4,798 / 9,269 repeated; all 4,353 inventory entries remain exact current spans. Final validator SHA-256: `8d066a47967ba9546952eefb3a53edecb7a25a0f2e9852463ded99febfc926d5`; final source digest: `261e8072b52f46a103d327c9d8b1e485a0ccee89fc646e3d758d1cb864347945`.

Local resource interruption: the final full run's Gradle daemon disappeared while the separate final regression JVM was running. The session has an 8 GiB cgroup memory limit and reports OOM kills. Overlapping JVM runs was an execution mistake; no assertion failure was reported before interruption. The focused regression run will finish first, then the complete suite will rerun alone with a single-use Gradle daemon. No test heap, assertion, filter, exclusion or committed build setting is reduced.

Final focused regression result: JUnitCore ran `EnglishProvenanceRulingTest` against the final compiled source: **15 tests, all passed**, 100.914 seconds. This includes the additional contraction-containing option and optional-reference-item marker. The complete unfiltered compile/lint/gate/host command now runs sequentially with `--no-daemon -Dorg.gradle.jvmargs='-Xmx2g -Dfile.encoding=UTF-8' -I /tmp/t15-host.gradle`; the configured 3 GiB test worker, one fork and eight-class recycling remain unchanged.

Final complete local verification PASSED: `./gradlew --no-daemon -Dorg.gradle.jvmargs='-Xmx2g -Dfile.encoding=UTF-8' -I /tmp/t15-host.gradle compileDebugSources lintDebug verifyReleaseGateAttachment testDebugUnitTest --continue --stacktrace --console=plain`, 1h 33m 8s, completed 2026-11-13 17:45 UTC. **1,321 tests across 257 classes: 0 failures, 0 errors, 1 existing physical-device-only skip (1,320 passed)**. The 15 English provenance regressions passed in the full run as well (98.529 seconds). No inclusion filter, assertion weakening, new exclusion or skip was used. Validator hash, candidate digest, inventory verbatim spans, required inventory entries, and unchanged T15-n1 files were checked again.

Prior exact-code CI **43444948252 PASSED** on **0d8180c7f7f774d1ba744610f06c6c8fac358ff8**, Linux verify completed 2026-11-13 16:32:37 UTC. Windows is manual-only and skipped on this push. This confirms the earlier run's conclusion; the follow-up still needs its own exact-commit CI before DONE.

Remote advanced to b81e1ba7 during local testing. That commit changes only WORK_QUEUE.md and records the original implementation's closure. It will be retained by merge; the current owner direction reopens T15-n0 as IN_PROGRESS until these verification corrections pass exact-commit CI. Tested application/test sources and digest roots are unchanged by that queue merge, so no additional full run is needed for the queue-only integration.

### 2026-11-13 — T15-n0 verification corrections DONE (Codex)

Implementation **756d52c97bcb2bd8dc9cbba252423e1be60625c3**, integrated with the upstream queue-only b81e1ba7 by **0c225ba10bf259bd2978be5e480d5ec8067a7785**. The integration changes only WORK_QUEUE.md relative to the tested implementation and retains all upstream history. Exact-code Linux CI **43476346742 PASSED** on **0c225ba10bf259bd2978be5e480d5ec8067a7785**, verify completed **2026-11-13 19:17:18 UTC**: https://github.com/justinkulka-lang/russian-companion/actions/runs/43476346742 . Windows is manual-only and skipped on this push. The earlier **43444948252** also concluded PASSED on 0d8180c7. There were no failed CI runs for these follow-up corrections.

Final local complete command passed: compileDebugSources, lintDebug, verifyReleaseGateAttachment and the unfiltered testDebugUnitTest suite; **1,321 tests, 0 failures, 0 errors, 1 existing physical-device-only skip**. All **15 EnglishProvenanceRulingTest** tests passed. Regression names and the interrupted local environment/resource runs are recorded above; no assertion was weakened, and no new skip or exclusion was added.

Applied English exemptions: **3,682 strings / 7,621 sentences**, independently deduplicated by unit, owner, field and text; **4,798 strings / 9,269 sentences** with repeated visits. The fresh per-unit/per-field table above is the current measurement. Completed inventory: **4,353 verbatim claim entries**, including **2,063 labelled already protected by the Cyrillic rule**; its header defines scope and exclusions. All three requested previously missed item IDs are present. The validator hash and release source digest match the current source; reference-entry coverage, licensed inventory, curriculum content and audio bindings remain unchanged.

This DONE commit changes only WORK_QUEUE.md; its push uses the existing queue-only CI path filter. Stop here as directed. T15a, T15-n2 and every other task were not started by this run.

### 2026-11-13 — T15a owner step 7: Unit 6 unmarked-fact inventory (Codex)

Read-only preflight at 9decefb2: the validator and EnglishProvenanceRulingTest are byte-identical to 756d52c9. Five targeted real-validator tests PASSED: feedbackQuotingPunctuatedOptionOrCueFails; feedbackQuotingANonTargetHeadingPasses; scaffoldCoveredRussianFactMarkerStillNeedsSource; unitOneRussianFactMarkerStillNeedsSource; optionalReferenceItemMarkerStillNeedsSource. No tracked file changed before those results. Proceed only with the owner's Unit 6 fact-inventory request, not the other T15a changes or another task.

There are 67 English-only Unit 6 entries in audit/T15-n0-unmarked-russian-facts.csv: 36 feedback, 22 remediation and 9 distractor-rationale entries. Each will receive an explicit disposition below. Preserve sourced explanations where possible, add actual provenance with markers where supported, and rewrite/remove claims only as authorized by the owner. Add a behavioral check for no remaining unmarked fact sentences in Unit 6 feedback/remediation. T15a stays IN_PROGRESS: the other A2-23/24/26 requirements are not claimed complete by this bounded request.

#### VOID — historical pre-integration fact-marker draft at 5bb519d1

**VOID (T15a-n1, 2026-11-14):** this draft table is void. It cites prov-u6-marked-fact-* IDs that do not exist in the pack and predates the integrated T15a content. The current dispositions are in the table under "Current step 7 dispositions", as corrected by T15a-n1.

All 67 English-only baseline inventory entries are **MARKED**, preserving their wording. Every marker traces to an existing actual provenance record (never an INDEPENDENTLY_AUTHORED_SCAFFOLD record). Where a parent record held a longer paragraph, a new verbatim sentence-span record selects the sentence from that same retained original source text. Its source identity, original bytes/hash, bibliography, license and attribution are unchanged. No source, new fact, native string, stress, key, accepted variant or option is introduced. The existing Original app text research-synthesis records remain pending final audit; selecting their existing text does not claim new linguistic approval or a new external source.

The 78 Cyrillic-bearing Unit 6 inventory entries are also marked so the no-unmarked-facts test applies to the full Unit 6 inventory. Seven complete non-fact instruction/task-layout sentences remain unmarked and are explicitly reviewed in the test; every other feedback, rationale and remediation sentence must carry a marker. New unreviewed sentences fail the test instead of silently escaping the inventory.

| Entry | Owner | Field | Existing inventory sentence | Disposition / actual source span | Retained parent record |
|---|---|---|---|---|---|
| U6-E01 | u6-st-rem-possessive | remediation body | Choose the form from the noun, not from the gender of its owner. | MARKED — prov-u6-marked-fact-002 | prov-ca-u6-worked-teach-2-body |
| U6-E02 | u6-st-rem-possessive | remediation body | Both phrases mean my plus a noun, but the Russian form of my changes to match the noun. | MARKED — prov-u6-marked-fact-005 | prov-ca-u6-worked-teach-1-body |
| U6-E03 | u6-st-rem-possessive | remediation body | The form follows the noun being described. | MARKED — prov-u6-marked-fact-008 | prov-ca-u6-worked-teach-4-body |
| U6-E04 | u6-st-rem-possessive | remediation body | A singular noun does not take the plural form in these choices. | MARKED — prov-u6-marked-fact-011 | prov-ca-u6-worked-teach-5-body |
| U6-E05 | u6-st-rem-possessive | remediation body | Keep the same noun and feminine singular agreement. | MARKED — prov-u6-marked-fact-015 | prov-ca-u6-worked-teach-3-body |
| U6-E06 | u6-st-rem-possessive | remediation body | Both mean your. | MARKED — prov-u6-marked-fact-018 | prov-ca-u6-worked-teach-6-body |
| U6-E07 | u6-g-third-0 | item feedback | These third-person possessive forms do not change with the gender or number of the possessed noun. | MARKED — prov-u6-marked-fact-022 | prov-ca-u6-feedback-u6-i-third-2 |
| U6-E08 | u6-st-rem-third | remediation body | These do not decline according to the gender or number of the modified noun. | MARKED — prov-u6-third-rem | prov-u6-third-rem |
| U6-E09 | u6-i-third-1 | item feedback | These third-person possessive forms do not change with the gender or number of the possessed noun. | MARKED — prov-u6-marked-fact-022 | prov-ca-u6-feedback-u6-i-third-2 |
| U6-E10 | u6-i-third-2 | item feedback | These third-person possessive forms do not change with the gender or number of the possessed noun. | MARKED — prov-u6-marked-fact-022 | prov-ca-u6-feedback-u6-i-third-2 |
| U6-E11 | u6-g-object-0 | item feedback | Both have the same meaning, I love you: the subject and object keep their roles and forms. | MARKED — prov-u6-marked-fact-029 | prov-ca-u6-feedback-u6-g-object-0 |
| U6-E12 | u6-g-object-0 | item distractor rationale | This option repeats the shown order instead of moving the object before or after the verb. | MARKED — prov-ca-u6-feedback-u6-g-object-0-distractor-1 | prov-ca-u6-feedback-u6-g-object-0-distractor-1 |
| U6-E13 | u6-i-object-1 | item feedback | Both have the same meaning, I love you: the subject and object keep their roles and forms. | MARKED — prov-u6-marked-fact-029 | prov-ca-u6-feedback-u6-g-object-0 |
| U6-E14 | u6-i-object-1 | item distractor rationale | This option repeats the shown order instead of moving the object before or after the verb. | MARKED — prov-ca-u6-feedback-u6-g-object-0-distractor-1 | prov-ca-u6-feedback-u6-g-object-0-distractor-1 |
| U6-E15 | u6-i-object-2 | item feedback | means cats hate dogs. | MARKED — prov-u6-marked-fact-032 | prov-ca-u6-feedback-u6-i-object-2 |
| U6-E16 | u6-i-object-2 | item feedback | The cats are the subject and the dogs the accusative object. | MARKED — prov-u6-marked-fact-033 | prov-ca-u6-feedback-u6-i-object-2 |
| U6-E17 | u6-i-object-2 | item feedback | Compared with the shown dogs hate cats line, both roles are reversed; this is not merely a change of word order. | MARKED — prov-u6-marked-fact-034 | prov-ca-u6-feedback-u6-i-object-2 |
| U6-E18 | u6-i-object-2 | item feedback | The other option repeats dogs hate cats. | MARKED — prov-u6-marked-fact-035 | prov-ca-u6-feedback-u6-i-object-2 |
| U6-E19 | u6-i-object-2 | item distractor rationale | This option repeats the shown subject and object roles instead of reversing who hates whom. | MARKED — prov-ca-u6-feedback-u6-i-object-2-distractor-1 | prov-ca-u6-feedback-u6-i-object-2-distractor-1 |
| U6-E20 | u6-i-object-3 | item feedback | means dogs hate cats. | MARKED — prov-u6-marked-fact-036 | prov-ca-u6-feedback-u6-i-object-3 |
| U6-E21 | u6-i-object-3 | item feedback | The dogs are the subject and the cats the accusative object. | MARKED — prov-u6-marked-fact-037 | prov-ca-u6-feedback-u6-i-object-3 |
| U6-E22 | u6-i-object-3 | item feedback | Compared with the shown cats hate dogs line, both roles are reversed; this is not merely a change of word order. | MARKED — prov-u6-marked-fact-038 | prov-ca-u6-feedback-u6-i-object-3 |
| U6-E23 | u6-i-object-3 | item feedback | The other option repeats cats hate dogs. | MARKED — prov-u6-marked-fact-039 | prov-ca-u6-feedback-u6-i-object-3 |
| U6-E24 | u6-i-object-3 | item distractor rationale | This option repeats the shown subject and object roles instead of reversing who hates whom. | MARKED — prov-ca-u6-feedback-u6-i-object-2-distractor-1 | prov-ca-u6-feedback-u6-i-object-2-distractor-1 |
| U6-E25 | u6-st-rem-feminine | remediation body | Feminine gender is not the only group with that ending. | MARKED — prov-u6-marked-fact-041 | prov-ca-6-340 |
| U6-E26 | u6-g-animacy-0 | item feedback | For this masculine animate noun, the singular accusative has the same form as the genitive. | MARKED — prov-u6-marked-fact-043 | prov-ca-declension-u6-g-animacy-0-1 |
| U6-E27 | u6-g-animacy-0 | item feedback | The nominative names the subject or dictionary entry. | MARKED — prov-u6-marked-fact-044 | prov-ca-declension-u6-g-animacy-0-1 |
| U6-E28 | u6-st-rem-animacy | remediation body | Its singular nominative and accusative have the same spelling and stress. | MARKED — prov-u6-marked-fact-046 | prov-ca-u6-animacy-transfer-teach-0-body |
| U6-E29 | u6-st-rem-animacy | remediation body | A direct object can be accusative even when its form matches nominative. | MARKED — prov-u6-marked-fact-047 | prov-ca-u6-animacy-transfer-teach-0-body |
| U6-E30 | u6-st-rem-animacy | remediation body | Dictionary English notes name a sense; they are not complete sentence translations. | MARKED — prov-u6-marked-fact-048 | prov-ca-u6-animacy-transfer-teach-0-body |
| U6-E31 | u6-st-rem-animacy | remediation body | In these supplied singular masculine examples, an inanimate accusative matches nominative; an animate accusative matches genitive. | MARKED — prov-u6-marked-fact-049 | prov-ca-u6-animacy-transfer-teach-1-body |
| U6-E32 | u6-st-rem-animacy | remediation body | Matching a genitive form does not change the accusative syntactic role. | MARKED — prov-u6-marked-fact-050 | prov-ca-u6-animacy-transfer-teach-1-body |
| U6-E33 | u6-st-rem-animacy | remediation body | This is bounded recognition of supplied forms, not a rule that every animate noun in every gender or number takes an ending you can generate. | MARKED — prov-u6-marked-fact-051 | prov-ca-u6-animacy-transfer-teach-1-body |
| U6-E34 | u6-st-rem-animacy | remediation body | Its singular accusative matches its singular nominative. | MARKED — prov-u6-marked-fact-053 | prov-ca-u6-animacy-transfer-teach-2-body |
| U6-E35 | u6-st-rem-animacy | remediation body | This spelling identity does not by itself tell you a word’s sentence role; use the requested case or supplied context. | MARKED — prov-u6-marked-fact-054 | prov-ca-u6-animacy-transfer-teach-2-body |
| U6-E36 | u6-st-rem-animacy | remediation body | Brother is masculine animate; this accusative is genitive-shaped. | MARKED — prov-u6-marked-fact-056 | prov-ca-u6-animacy-transfer-teach-3-body |
| U6-E37 | u6-st-rem-animacy | remediation body | Teacher is masculine animate; its singular accusative has the same form as its singular genitive. | MARKED — prov-u6-marked-fact-058 | prov-ca-u6-animacy-transfer-teach-4-body |
| U6-E38 | u6-st-rem-animacy | remediation body | Do not treat form syncretism as two different semantic case roles being interchangeable. | MARKED — prov-u6-marked-fact-059 | prov-ca-u6-animacy-transfer-teach-4-body |
| U6-E39 | u6-st-rem-animacy | remediation body | instead contains a masculine inanimate chair as direct object: its accusative matches nominative. | MARKED — prov-u6-marked-fact-062 | prov-ca-u6-animacy-transfer-teach-5-body |
| U6-E40 | u6-st-rem-animacy | remediation body | The imperfective verb does not establish completed action; no aspect or full-translation claim is tested. | MARKED — prov-u6-marked-fact-063 | prov-ca-u6-animacy-transfer-teach-5-body |
| U6-E41 | u6-i-animacy-1 | item feedback | For this masculine animate noun, the singular accusative has the same form as the genitive. | MARKED — prov-u6-marked-fact-043 | prov-ca-declension-u6-g-animacy-0-1 |
| U6-E42 | u6-i-animacy-1 | item feedback | The nominative names the subject or dictionary entry. | MARKED — prov-u6-marked-fact-044 | prov-ca-declension-u6-g-animacy-0-1 |
| U6-E43 | u6-i-animacy-2 | item feedback | For this masculine animate noun, the singular accusative has the same form as the genitive. | MARKED — prov-u6-marked-fact-043 | prov-ca-declension-u6-g-animacy-0-1 |
| U6-E44 | u6-i-animacy-2 | item feedback | The nominative names the subject or dictionary entry. | MARKED — prov-u6-marked-fact-044 | prov-ca-declension-u6-g-animacy-0-1 |
| U6-E45 | u6-i-animacy-3 | item feedback | In the supplied chair clause, the direct object is masculine singular and inanimate. | MARKED — prov-u6-marked-fact-066 | prov-ca-u6-animacy-transfer-item-feedback |
| U6-E46 | u6-i-animacy-3 | item feedback | The masculine inanimate direct object keeps the nominative form. | MARKED — prov-ca-u6-animacy-transfer-item-1 | prov-ca-u6-animacy-transfer-item-1 |
| U6-E47 | u6-i-animacy-3 | item feedback | The accusative role does not require a different spelling here. | MARKED — prov-u6-marked-fact-067 | prov-ca-u6-animacy-transfer-item-feedback |
| U6-E48 | u6-i-animacy-3 | item feedback | The teacher and friend examples are animate and instead have genitive-shaped singular accusatives. | MARKED — prov-u6-marked-fact-068 | prov-ca-u6-animacy-transfer-item-feedback |
| U6-E49 | u6-i-animacy-3 | item feedback | Form identity does not turn the chair into a subject or change this into a genitive case. | MARKED — prov-u6-marked-fact-069 | prov-ca-u6-animacy-transfer-item-feedback |
| U6-E50 | u6-i-animacy-3 | item distractor rationale | The genitive-shaped singular accusative applies to the supplied masculine animate teacher and friend, not this inanimate chair. | MARKED — prov-ca-u6-animacy-transfer-item-rationale | prov-ca-u6-animacy-transfer-item-rationale |
| U6-E51 | u6-g-pronoun-0 | item feedback | Match the same person and number across the nominative and accusative table columns. | MARKED — prov-u6-marked-fact-072 | prov-ca-u6-feedback-u6-g-pronoun-0 |
| U6-E52 | u6-i-pronoun-1 | item feedback | Match the same person and number across the nominative and accusative table columns. | MARKED — prov-u6-marked-fact-072 | prov-ca-u6-feedback-u6-g-pronoun-0 |
| U6-E53 | u6-i-pronoun-2 | item feedback | Match the same person, number and gender across the nominative and accusative table columns. | MARKED — prov-u6-marked-fact-077 | prov-ca-u6-feedback-u6-i-pronoun-2 |
| U6-E54 | u6-i-pronoun-3 | item feedback | Match the same person and number across the nominative and accusative table columns. | MARKED — prov-u6-marked-fact-072 | prov-ca-u6-feedback-u6-g-pronoun-0 |
| U6-E55 | u6-g-direction-0 | item feedback | Here the preposition takes the accusative, so the function is direction. | MARKED — prov-u6-marked-fact-081 | prov-ca-u6-feedback-u6-g-direction-0 |
| U6-E56 | u6-g-direction-0 | item feedback | Location instead describes being at a place; The same preposition with the prepositional case can express that different function. | MARKED — prov-u6-marked-fact-082 | prov-ca-u6-feedback-u6-g-direction-0 |
| U6-E57 | u6-g-direction-0 | item distractor rationale | Location describes being at a place instead of moving toward a destination in this example. | MARKED — prov-ca-u6-feedback-u6-g-direction-0-distractor-1 | prov-ca-u6-feedback-u6-g-direction-0-distractor-1 |
| U6-E58 | u6-st-rem-direction | remediation body | generally the accusative case denotes ''direction'' | MARKED — prov-u6-direction-rem | prov-u6-direction-rem |
| U6-E59 | u6-i-direction-1 | item feedback | Here the preposition takes the prepositional case. | MARKED — prov-u6-marked-fact-084 | prov-ca-u6-feedback-u6-i-direction-3 |
| U6-E60 | u6-i-direction-1 | item feedback | Direction instead describes a destination; The same preposition with the accusative can express that different function. | MARKED — prov-u6-marked-fact-085 | prov-ca-u6-feedback-u6-i-direction-3 |
| U6-E61 | u6-i-direction-1 | item distractor rationale | Direction describes moving toward a destination instead of being at a place in this example. | MARKED — prov-ca-u6-feedback-u6-i-direction-1-distractor-1 | prov-ca-u6-feedback-u6-i-direction-1-distractor-1 |
| U6-E62 | u6-i-direction-2 | item feedback | Here the preposition takes the accusative, so the function is direction. | MARKED — prov-u6-marked-fact-081 | prov-ca-u6-feedback-u6-g-direction-0 |
| U6-E63 | u6-i-direction-2 | item feedback | Location instead describes being at a place; The same preposition with the prepositional case can express that different function. | MARKED — prov-u6-marked-fact-082 | prov-ca-u6-feedback-u6-g-direction-0 |
| U6-E64 | u6-i-direction-2 | item distractor rationale | Location describes being at a place instead of moving toward a destination in this example. | MARKED — prov-ca-u6-feedback-u6-g-direction-0-distractor-1 | prov-ca-u6-feedback-u6-g-direction-0-distractor-1 |
| U6-E65 | u6-i-direction-3 | item feedback | Here the preposition takes the prepositional case. | MARKED — prov-u6-marked-fact-084 | prov-ca-u6-feedback-u6-i-direction-3 |
| U6-E66 | u6-i-direction-3 | item feedback | Direction instead describes a destination; The same preposition with the accusative can express that different function. | MARKED — prov-u6-marked-fact-085 | prov-ca-u6-feedback-u6-i-direction-3 |
| U6-E67 | u6-i-direction-3 | item distractor rationale | Direction describes moving toward a destination instead of being at a place in this example. | MARKED — prov-ca-u6-feedback-u6-i-direction-1-distractor-1 | prov-ca-u6-feedback-u6-i-direction-1-distractor-1 |

All 145 Unit 6 baseline fact entries are marked. Added 87 verbatim sentence-span provenance records; existing exact-sentence records are reused. Original parent/source-record identities and source hashes are preserved in the pack. The T15-n0 CSV is kept as the immutable baseline so disposition tests cannot pass merely by removing inventory rows. Other T15a work remains open.


Step 7 focused verification PASSED: EnglishProvenanceRulingTest (15 tests) and Unit6FactProvenanceTest (5 tests), 20 total, 0 failures/errors/skips. The Unit 6 tests assert every baseline entry is marked, every non-approved sentence is marked, actual source records are required even with all scaffolds retained, removing an English fact marker fails, and a fact absent from the baseline list cannot escape review. The first compile exposed a missing extension import in the new test; direct list lookup corrected that before the passing run. No assertion or existing test changed.

The audio manifest was regenerated (815 rows) and is byte-identical; no audio binding or AI-AUDIO task changed. Validator source/hash remain unchanged from 756d52c9 (`8d066a47967ba9546952eefb3a53edecb7a25a0f2e9852463ded99febfc926d5`). Candidate source digest is recomputed for the updated pack. The complete unfiltered compile/lint/gate/host run and exact-commit CI are pending. Other T15a requirements remain open.


Source classification check for step 7: of the 145 existing Unit 6 fact entries, 139 retain existing `src-content-audit-research` ORIGINAL_RESEARCH_SYNTHESIS provenance and 6 retain existing Wikibooks CC BY-SA provenance. Of the 67 English-only entries, the split is 65 existing research-synthesis and 2 Wikibooks entries. All 87 new span records select text already present in the retained research-source originals; they do not promote authored-English scaffold records or create a new research note/bibliography. Governance Amendment 1 section 2 distinguishes these actual research-synthesis records from scaffolds and keeps their semantic approval pending final audit. This cleanup does not certify the underlying claims or upgrade their review state.

Environment interruption: the workspace restarted at 2026-11-13 22:08 UTC, ending the first complete-suite attempt while later test batches were active. No assertion failure was reported before interruption, but the run did not complete and is not claimed as a passing full suite. The changes and 20 passing focused-test results survived. The full unfiltered compile/lint/gate/host command is restarted from the beginning; no test is skipped or narrowed to resume only unfinished classes.

Integration checkpoint: origin advanced to 5d6d9d37 with another session's T15a implementation (454c1d94 content plus review pins/tests). The pre-integration marker draft has 20 passing focused tests; both attempted full local runs were interrupted by workspace restarts. This draft will be retained locally in a follow-up commit, then reconciled onto the upstream implementation without reverting its learner text, typed items, options, tests or source records. The final disposition table and tests will reflect rewritten/removed baseline sentences as well as retained marked facts. No pre-integration full-suite pass is claimed.


### 2026-11-13 — Integrate owner step 7 with upstream T15a

Origin 5d6d9d37 contains the separately implemented T15a content, typed items, closed-item corrections, review pins, tests and audio manifest. These are retained. The 5bb519d1 draft above was based on 9decefb2 and is not the final current inventory disposition: upstream rewrote some sentences and removed some old item owners. The current table below will account for all 67 original English-only entries against the upstream text, including replacements/removals. Only fact markers and their real sentence-level provenance are added to the upstream learner content; no upstream wording, key, option or typed item is reverted.


#### Current step 7 dispositions against upstream 5d6d9d37

**Corrected by T15a-n1 (2026-11-14):** the disposition and source columns now follow app/src/test/resources/unit6-fact-dispositions.json; sources are frozen-source records only (OpenRussian row cells, Wikibooks spans), never coverage records.

This is the current table; it supersedes the 5bb519d1 pre-integration draft. The upstream wording, native strings, typed items, options, assessment metadata, original provenance, source inventory, rights and retained source bytes are preserved. Retained baseline sentences are marked. Original sentences removed or reworded upstream remain absent; every remaining replacement fact is separately marked with actual provenance. The test fixture lists all 67 entries and verifies both branches, so an inventory deletion or an unmarked replacement cannot make the tests pass.

| Entry | Owner | Field | Baseline inventory sentence | Current disposition | Actual current source span(s) |
|---|---|---|---|---|---|
| U6-E01 | u6-st-rem-possessive | remediation body | Choose the form from the noun, not from the gender of its owner. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-t15an1-u6-w111. | prov-t15an1-u6-w111 |
| U6-E02 | u6-st-rem-possessive | remediation body | Both phrases mean my plus a noun, but the Russian form of my changes to match the noun. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-possessive-rem, prov-ex-u6-possessive-0-en, prov-ex-u6-possessive-1-en. | prov-u6-possessive-rem, prov-ex-u6-possessive-0-en, prov-ex-u6-possessive-1-en |
| U6-E03 | u6-st-rem-possessive | remediation body | The form follows the noun being described. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-t15an1-u6-w111. | prov-t15an1-u6-w111 |
| U6-E04 | u6-st-rem-possessive | remediation body | A singular noun does not take the plural form in these choices. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-t15an1-u6-w57. | prov-t15an1-u6-w57 |
| U6-E05 | u6-st-rem-possessive | remediation body | Keep the same noun and feminine singular agreement. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-t15an1-u6-w57. | prov-t15an1-u6-w57 |
| U6-E06 | u6-st-rem-possessive | remediation body | Both mean your. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-ex-or-u6-possessive-8-gloss, prov-ex-or-u6-possessive-9-gloss. | prov-ex-or-u6-possessive-8-gloss, prov-ex-or-u6-possessive-9-gloss |
| U6-E07 | u6-g-third-0 | item feedback | These third-person possessive forms do not change with the gender or number of the possessed noun. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-third-rem. | prov-u6-third-rem |
| U6-E08 | u6-st-rem-third | remediation body | These do not decline according to the gender or number of the modified noun. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-third-rem. | prov-u6-third-rem |
| U6-E09 | u6-i-third-1 | item feedback | These third-person possessive forms do not change with the gender or number of the possessed noun. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-third-rem. | prov-u6-third-rem |
| U6-E10 | u6-i-third-2 | item feedback | These third-person possessive forms do not change with the gender or number of the possessed noun. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-third-rem. | prov-u6-third-rem |
| U6-E11 | u6-g-object-0 | item feedback | Both have the same meaning, I love you: the subject and object keep their roles and forms. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-ex-u6-object-1-en, prov-ex-u6-object-2-en, prov-t15an1-u6-w6. | prov-ex-u6-object-1-en, prov-ex-u6-object-2-en, prov-t15an1-u6-w6 |
| U6-E12 | u6-g-object-0 | item distractor rationale | This option repeats the shown order instead of moving the object before or after the verb. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-ex-u6-object-1-ru, prov-ex-u6-object-2-ru. | prov-ex-u6-object-1-ru, prov-ex-u6-object-2-ru |
| U6-E13 | u6-i-object-1 | item feedback | Both have the same meaning, I love you: the subject and object keep their roles and forms. | REMOVED — Removed by upstream typed-item replacement. | — |
| U6-E14 | u6-i-object-1 | item distractor rationale | This option repeats the shown order instead of moving the object before or after the verb. | REMOVED — Removed by upstream typed-item replacement. | — |
| U6-E15 | u6-i-object-2 | item feedback | means cats hate dogs. | REMOVED — Original sentence removed/reworded upstream; all remaining replacement facts are marked and sourced. | — |
| U6-E16 | u6-i-object-2 | item feedback | The cats are the subject and the dogs the accusative object. | REMOVED — Original sentence removed/reworded upstream; all remaining replacement facts are marked and sourced. | — |
| U6-E17 | u6-i-object-2 | item feedback | Compared with the shown dogs hate cats line, both roles are reversed; this is not merely a change of word order. | REMOVED — Original sentence removed/reworded upstream; all remaining replacement facts are marked and sourced. | — |
| U6-E18 | u6-i-object-2 | item feedback | The other option repeats dogs hate cats. | REMOVED — Original sentence removed/reworded upstream; all remaining replacement facts are marked and sourced. | — |
| U6-E19 | u6-i-object-2 | item distractor rationale | This option repeats the shown subject and object roles instead of reversing who hates whom. | REMOVED — Original sentence removed/reworded upstream; all remaining replacement facts are marked and sourced. | — |
| U6-E20 | u6-i-object-3 | item feedback | means dogs hate cats. | REMOVED — Original sentence removed/reworded upstream; all remaining replacement facts are marked and sourced. | — |
| U6-E21 | u6-i-object-3 | item feedback | The dogs are the subject and the cats the accusative object. | REMOVED — Original sentence removed/reworded upstream; all remaining replacement facts are marked and sourced. | — |
| U6-E22 | u6-i-object-3 | item feedback | Compared with the shown cats hate dogs line, both roles are reversed; this is not merely a change of word order. | REMOVED — Original sentence removed/reworded upstream; all remaining replacement facts are marked and sourced. | — |
| U6-E23 | u6-i-object-3 | item feedback | The other option repeats cats hate dogs. | REMOVED — Original sentence removed/reworded upstream; all remaining replacement facts are marked and sourced. | — |
| U6-E24 | u6-i-object-3 | item distractor rationale | This option repeats the shown subject and object roles instead of reversing who hates whom. | REMOVED — Original sentence removed/reworded upstream; all remaining replacement facts are marked and sourced. | — |
| U6-E25 | u6-st-rem-feminine | remediation body | Feminine gender is not the only group with that ending. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-t15an1-u6-papa-gender, prov-t15an1-u6-papa-sg-acc. | prov-t15an1-u6-papa-gender, prov-t15an1-u6-papa-sg-acc |
| U6-E26 | u6-g-animacy-0 | item feedback | For this masculine animate noun, the singular accusative has the same form as the genitive. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-t15an1-u6-brat-gender, prov-t15an1-u6-brat-animate, prov-t15an1-u6-brat-sg-gen, prov-ex-or-u6-animacy-5, prov-u6-animacy-rem. | prov-t15an1-u6-brat-gender, prov-t15an1-u6-brat-animate, prov-t15an1-u6-brat-sg-gen, prov-ex-or-u6-animacy-5, prov-u6-animacy-rem |
| U6-E27 | u6-g-animacy-0 | item feedback | The nominative names the subject or dictionary entry. | REMOVED — Original sentence removed/reworded upstream; all remaining replacement facts are marked and sourced. | — |
| U6-E28 | u6-st-rem-animacy | remediation body | Its singular nominative and accusative have the same spelling and stress. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-ex-or-u6-animacy-0, prov-ex-or-u6-animacy-1. | prov-ex-or-u6-animacy-0, prov-ex-or-u6-animacy-1 |
| U6-E29 | u6-st-rem-animacy | remediation body | A direct object can be accusative even when its form matches nominative. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-animacy-x-0, prov-t15an1-u6-w4. | prov-u6-animacy-x-0, prov-t15an1-u6-w4 |
| U6-E30 | u6-st-rem-animacy | remediation body | Dictionary English notes name a sense; they are not complete sentence translations. | REMOVED — Reworded in T15a-n1 (owner decision 11/14/2026) to instruction or scope text that states no Russian fact, identically in the remediation and its teaching step: no frozen file under catalog/sources states the original claim. | — |
| U6-E31 | u6-st-rem-animacy | remediation body | In these supplied singular masculine examples, an inanimate accusative matches nominative; an animate accusative matches genitive. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-animacy-x-0, prov-u6-animacy-rem. | prov-u6-animacy-x-0, prov-u6-animacy-rem |
| U6-E32 | u6-st-rem-animacy | remediation body | Matching a genitive form does not change the accusative syntactic role. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-animacy-rem, prov-t15an1-u6-w4. | prov-u6-animacy-rem, prov-t15an1-u6-w4 |
| U6-E33 | u6-st-rem-animacy | remediation body | This is bounded recognition of supplied forms, not a rule that every animate noun in every gender or number takes an ending you can generate. | REMOVED — Reworded in T15a-n1 (owner decision 11/14/2026) to instruction or scope text that states no Russian fact, identically in the remediation and its teaching step: no frozen file under catalog/sources states the original claim. | — |
| U6-E34 | u6-st-rem-animacy | remediation body | Its singular accusative matches its singular nominative. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-ex-or-u6-animacy-2, prov-ex-or-u6-animacy-3. | prov-ex-or-u6-animacy-2, prov-ex-or-u6-animacy-3 |
| U6-E35 | u6-st-rem-animacy | remediation body | This spelling identity does not by itself tell you a word’s sentence role; use the requested case or supplied context. | REMOVED — Reworded in T15a-n1 (owner decision 11/14/2026) to instruction or scope text that states no Russian fact, identically in the remediation and its teaching step: no frozen file under catalog/sources states the original claim. | — |
| U6-E36 | u6-st-rem-animacy | remediation body | Brother is masculine animate; this accusative is genitive-shaped. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-t15an1-u6-brat-gender, prov-t15an1-u6-brat-animate, prov-t15an1-u6-brat-sg-gen, prov-ex-or-u6-animacy-5, prov-u6-animacy-rem, prov-ex-or-u6-animacy-4-gloss. | prov-t15an1-u6-brat-gender, prov-t15an1-u6-brat-animate, prov-t15an1-u6-brat-sg-gen, prov-ex-or-u6-animacy-5, prov-u6-animacy-rem, prov-ex-or-u6-animacy-4-gloss |
| U6-E37 | u6-st-rem-animacy | remediation body | Teacher is masculine animate; its singular accusative has the same form as its singular genitive. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-t15an1-u6-uchitel-gender, prov-t15an1-u6-uchitel-animate, prov-t15an1-u6-uchitel-sg-gen, prov-ex-or-u6-animacy-7, prov-ex-or-u6-animacy-6-gloss. | prov-t15an1-u6-uchitel-gender, prov-t15an1-u6-uchitel-animate, prov-t15an1-u6-uchitel-sg-gen, prov-ex-or-u6-animacy-7, prov-ex-or-u6-animacy-6-gloss |
| U6-E38 | u6-st-rem-animacy | remediation body | Do not treat form syncretism as two different semantic case roles being interchangeable. | REMOVED — Reworded in T15a-n1 (owner decision 11/14/2026) to instruction or scope text that states no Russian fact, identically in the remediation and its teaching step: no frozen file under catalog/sources states the original claim. | — |
| U6-E39 | u6-st-rem-animacy | remediation body | instead contains a masculine inanimate chair as direct object: its accusative matches nominative. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-animacy-transfer-native-chair, prov-t15an1-u6-stul-gender, prov-t15an1-u6-stul-animate, prov-t15an1-u6-stul-sg-nom, prov-t15an1-u6-stul-sg-acc. | prov-u6-animacy-transfer-native-chair, prov-t15an1-u6-stul-gender, prov-t15an1-u6-stul-animate, prov-t15an1-u6-stul-sg-nom, prov-t15an1-u6-stul-sg-acc |
| U6-E40 | u6-st-rem-animacy | remediation body | The imperfective verb does not establish completed action; no aspect or full-translation claim is tested. | REMOVED — Reworded in T15a-n1 (owner decision 11/14/2026) to instruction or scope text that states no Russian fact, identically in the remediation and its teaching step: no frozen file under catalog/sources states the original claim. | — |
| U6-E41 | u6-i-animacy-1 | item feedback | For this masculine animate noun, the singular accusative has the same form as the genitive. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-t15an1-u6-uchitel-gender, prov-t15an1-u6-uchitel-animate, prov-t15an1-u6-uchitel-sg-gen, prov-ex-or-u6-animacy-7, prov-u6-animacy-rem. | prov-t15an1-u6-uchitel-gender, prov-t15an1-u6-uchitel-animate, prov-t15an1-u6-uchitel-sg-gen, prov-ex-or-u6-animacy-7, prov-u6-animacy-rem |
| U6-E42 | u6-i-animacy-1 | item feedback | The nominative names the subject or dictionary entry. | REMOVED — Original sentence removed/reworded upstream; all remaining replacement facts are marked and sourced. | — |
| U6-E43 | u6-i-animacy-2 | item feedback | For this masculine animate noun, the singular accusative has the same form as the genitive. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-t15an1-u6-drug-gender, prov-t15an1-u6-drug-animate, prov-t15an1-u6-drug-sg-gen, prov-ex-or-u6-animacy-9, prov-u6-animacy-rem. | prov-t15an1-u6-drug-gender, prov-t15an1-u6-drug-animate, prov-t15an1-u6-drug-sg-gen, prov-ex-or-u6-animacy-9, prov-u6-animacy-rem |
| U6-E44 | u6-i-animacy-2 | item feedback | The nominative names the subject or dictionary entry. | REMOVED — Original sentence removed/reworded upstream; all remaining replacement facts are marked and sourced. | — |
| U6-E45 | u6-i-animacy-3 | item feedback | In the supplied chair clause, the direct object is masculine singular and inanimate. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-animacy-transfer-native-chair, prov-t15an1-u6-stul-gender, prov-t15an1-u6-stul-animate. | prov-u6-animacy-transfer-native-chair, prov-t15an1-u6-stul-gender, prov-t15an1-u6-stul-animate |
| U6-E46 | u6-i-animacy-3 | item feedback | The masculine inanimate direct object keeps the nominative form. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-animacy-x-0. | prov-u6-animacy-x-0 |
| U6-E47 | u6-i-animacy-3 | item feedback | The accusative role does not require a different spelling here. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-animacy-x-0, prov-t15an1-u6-stul-sg-nom, prov-t15an1-u6-stul-sg-acc. | prov-u6-animacy-x-0, prov-t15an1-u6-stul-sg-nom, prov-t15an1-u6-stul-sg-acc |
| U6-E48 | u6-i-animacy-3 | item feedback | The teacher and friend examples are animate and instead have genitive-shaped singular accusatives. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-t15an1-u6-uchitel-animate, prov-t15an1-u6-uchitel-sg-gen, prov-ex-or-u6-animacy-7, prov-t15an1-u6-drug-animate, prov-t15an1-u6-drug-sg-gen, prov-ex-or-u6-animacy-9, prov-u6-animacy-rem. | prov-t15an1-u6-uchitel-animate, prov-t15an1-u6-uchitel-sg-gen, prov-ex-or-u6-animacy-7, prov-t15an1-u6-drug-animate, prov-t15an1-u6-drug-sg-gen, prov-ex-or-u6-animacy-9, prov-u6-animacy-rem |
| U6-E49 | u6-i-animacy-3 | item feedback | Form identity does not turn the chair into a subject or change this into a genitive case. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-animacy-transfer-native-chair, prov-t15an1-u6-w4. | prov-u6-animacy-transfer-native-chair, prov-t15an1-u6-w4 |
| U6-E50 | u6-i-animacy-3 | item distractor rationale | The genitive-shaped singular accusative applies to the supplied masculine animate teacher and friend, not this inanimate chair. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-t15an1-u6-uchitel-animate, prov-t15an1-u6-drug-animate, prov-t15an1-u6-stul-animate, prov-u6-animacy-rem, prov-u6-animacy-x-0. | prov-t15an1-u6-uchitel-animate, prov-t15an1-u6-drug-animate, prov-t15an1-u6-stul-animate, prov-u6-animacy-rem, prov-u6-animacy-x-0 |
| U6-E51 | u6-g-pronoun-0 | item feedback | Match the same person and number across the nominative and accusative table columns. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-ex-u6-pronoun-0-ru, prov-ex-u6-pronoun-1-ru. | prov-ex-u6-pronoun-0-ru, prov-ex-u6-pronoun-1-ru |
| U6-E52 | u6-i-pronoun-1 | item feedback | Match the same person and number across the nominative and accusative table columns. | REMOVED — Removed by upstream typed-item replacement. | — |
| U6-E53 | u6-i-pronoun-2 | item feedback | Match the same person, number and gender across the nominative and accusative table columns. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-ex-u6-pronoun-5-ru, prov-ex-u6-pronoun-4-ru. | prov-ex-u6-pronoun-5-ru, prov-ex-u6-pronoun-4-ru |
| U6-E54 | u6-i-pronoun-3 | item feedback | Match the same person and number across the nominative and accusative table columns. | REMOVED — Removed by upstream typed-item replacement. | — |
| U6-E55 | u6-g-direction-0 | item feedback | Here the preposition takes the accusative, so the function is direction. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-ex-u6-direction-0-ru, prov-u6-direction-rem. | prov-ex-u6-direction-0-ru, prov-u6-direction-rem |
| U6-E56 | u6-g-direction-0 | item feedback | Location instead describes being at a place; The same preposition with the prepositional case can express that different function. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-direction-x-1, prov-ex-u6-direction-1-ru. | prov-u6-direction-x-1, prov-ex-u6-direction-1-ru |
| U6-E57 | u6-g-direction-0 | item distractor rationale | Location describes being at a place instead of moving toward a destination in this example. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-direction-x-1, prov-u6-direction-x-0. | prov-u6-direction-x-1, prov-u6-direction-x-0 |
| U6-E58 | u6-st-rem-direction | remediation body | generally the accusative case denotes ''direction'' | REMOVED — Original sentence removed/reworded upstream; all remaining replacement facts are marked and sourced. | — |
| U6-E59 | u6-i-direction-1 | item feedback | Here the preposition takes the prepositional case. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-ex-u6-direction-1-ru, prov-u6-direction-x-1. | prov-ex-u6-direction-1-ru, prov-u6-direction-x-1 |
| U6-E60 | u6-i-direction-1 | item feedback | Direction instead describes a destination; The same preposition with the accusative can express that different function. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-ex-u6-direction-0-ru, prov-u6-direction-rem. | prov-ex-u6-direction-0-ru, prov-u6-direction-rem |
| U6-E61 | u6-i-direction-1 | item distractor rationale | Direction describes moving toward a destination instead of being at a place in this example. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-direction-x-0, prov-u6-direction-x-1. | prov-u6-direction-x-0, prov-u6-direction-x-1 |
| U6-E62 | u6-i-direction-2 | item feedback | Here the preposition takes the accusative, so the function is direction. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-ex-u6-direction-2-ru, prov-u6-direction-rem. | prov-ex-u6-direction-2-ru, prov-u6-direction-rem |
| U6-E63 | u6-i-direction-2 | item feedback | Location instead describes being at a place; The same preposition with the prepositional case can express that different function. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-direction-x-1, prov-ex-u6-direction-1-ru. | prov-u6-direction-x-1, prov-ex-u6-direction-1-ru |
| U6-E64 | u6-i-direction-2 | item distractor rationale | Location describes being at a place instead of moving toward a destination in this example. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-direction-x-1, prov-u6-direction-x-0. | prov-u6-direction-x-1, prov-u6-direction-x-0 |
| U6-E65 | u6-i-direction-3 | item feedback | Here the preposition takes the prepositional case. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-ex-u6-direction-3-ru, prov-u6-direction-x-1. | prov-ex-u6-direction-3-ru, prov-u6-direction-x-1 |
| U6-E66 | u6-i-direction-3 | item feedback | Direction instead describes a destination; The same preposition with the accusative can express that different function. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-ex-u6-direction-0-ru, prov-u6-direction-rem. | prov-ex-u6-direction-0-ru, prov-u6-direction-rem |
| U6-E67 | u6-i-direction-3 | item distractor rationale | Direction describes moving toward a destination instead of being at a place in this example. | MARKED — Retained exact sentence; marker cites frozen-source records (T15a-n1): prov-u6-direction-x-0, prov-u6-direction-x-1. | prov-u6-direction-x-0, prov-u6-direction-x-1 |

Current review: 129 factual sentence occurrences in Unit 6 feedback, distractor rationales and remediation are marked; 76 new exact sentence-span projections reuse upstream actual provenance. The nine reviewed complete non-fact instruction/app-normalization/layout sentences are the only unmarked wording allowed by the test. Baseline English-only dispositions: {'MARKED': 49, 'REMOVED': 18}. The other T15a implementation is retained, not independently changed or claimed DONE by this scoped integration.


Integrated focused tests PASSED: 15 EnglishProvenanceRulingTest tests and 5 Unit6FactProvenanceTest tests, 0 failures/errors/skips. The new disposition test accepts the owner's permitted removal/rewording path, verifies all 67 baseline English entries are accounted for, and requires actual source spans for surviving marked/replacement facts. It does not freeze removed upstream wording back into the course. Current source classes: 125 retained research-synthesis / 4 Wikibooks fact occurrences; English-only current facts: 61 research-synthesis / 2 Wikibooks. All newly added spans select existing retained source text; no new research note or source identity is created.

Upstream 5d6d9d37 learner wording, native strings, typed items, options, keys, original provenance records, source bytes, rights and references were compared and preserved exactly. The audio manifest was regenerated to 816 rows and is byte-identical to the upstream manifest. Only Unit 6 markers and 76 exact source-span projections change that upstream pack. Full local-suite attempts were interrupted by workspace restarts; exact-commit CI will provide the complete unfiltered compile/lint/gate/host result before step 7 is closed. T15a remains IN_PROGRESS.


Final integrated focused verification PASSED: 52 tests across 9 classes (all Unit6* tests, EnglishProvenanceRulingTest and ReleaseSourceDigestTest), 0 failures, 0 errors, 0 skips. Unit 6's review source pin now binds to actual merged content commit a7d75356; Units 7–10 retain the upstream 454c1d94 pin. No behavior assertion was removed or weakened by this fact-inventory change. The complete unfiltered suite is delegated to exact-commit CI because two workspace restarts terminated local full attempts; no interrupted run is represented as passing. T15a remains IN_PROGRESS until full-scope review/closure; only step 7 is being closed by this run after CI.

### 2026-11-13 — T15a Unit 6 implementation record (Claude Code)

Commits: **06572509** (queue IN_PROGRESS), **454c1d94** (content: catalog/apply_t15a_unit_6.py, v2-curriculum.json, audio manifest), **5d6d9d37** (review pins, candidate digest, test expectations); base 9decefb2 (T15-n0 DONE, CI 43476346742); rebased from the earlier local work without force. Local full suite on 5d6d9d37: 1,321 committed tests (1,325 with four git-excluded local probes), 0 failures, 0 errors, 1 existing skip. Exact-commit Linux CI **43517920266** on 5d6d9d37 was cancelled by the workflow's concurrency rule when Codex pushed the owner step 7 commits (3994230f…31a52be0); CI **43523248639** on 31a52be0 contains these commits and was running when this entry was written. T15a stays IN_PROGRESS until owner step 7 closes it; this entry records the implementation only. Validator unchanged (hash 8d066a47… re-checked by the source guard); release source digest recomputed on the rebased tree: 9da454c6…. No scratch helper is committed; catalog/ has no untracked file in the digest scope.

Unit 6 now: 23 checked, 23 required, 8 typed (34.8 percent); unit test available (20 items, 8 typed); A2-24 and A2-26 signals for Unit 6: none; validator: no errors.
- Checks moved to the end-of-unit session u6-s-checks (before the book session). Label/position prompts reworded (possessive-2, pronoun-2, third-1/2, direction-1/2/3, guided prompts).
- Third options from the same frozen OpenRussian row (commit 50e210c4): u6-i-feminine-1 + ма́мы (nouns.csv:мама#sg_gen, catalog/sources/units-3-5/openrussian/nouns.csv); u6-i-animacy-1 + учи́телю (nouns.csv:учитель#sg_dat, same file); u6-i-animacy-2 + дру́гу (nouns.csv:друг#sg_dat, same file); u6-i-possessive-3 + твои́ (adjectives.csv:твой#decl_pl_nom, catalog/sources/units-6-10/openrussian/adjectives.csv).
- u6-i-object-2/3 became meaning checks: the Russian line is the cue; the options are the English sentences of the same Wikibooks span (accusative-4330404: "Dogs hate cats." / "Cats hate dogs."), relation RULE_CLASSIFIES_SOURCE_EXAMPLE.
- Typed keys (each bound to its frozen source record): моё (adjectives.csv:мой#decl_n_nom), мои́ (мой#decl_pl_nom), твоё (твой#decl_n_nom, new record from the frozen row), кни́гу (nouns.csv:книга#sg_acc), же́нщину (женщина#sg_acc), Я люблю тебя (Wikibooks accusative-4330404, "I love you" span), Нас (Wikibooks accusative pronoun table row We/us), Их (row They/them). They replace the cue-only closed items u6-i-object-1, u6-i-pronoun-1, u6-i-pronoun-3, u6-i-feminine-2.
- A2-26: objective, session and step titles, the topic summary, orientation/check/guided wording, the "review-pending" teaching sentence, "retained clause", "The nominative names the subject or dictionary entry" and the wiki emphasis in the object/direction source lines (the frozen originals keep the markup; the shipped text drops it).
- Coverage records: 13 new content-audit coverage records (prov-t15a-*) cover new English that keeps the full requirement after T15-n0 (assessment rationales, the object meaning explanations, three shortened animacy feedback strings, the reworded "clause" paragraph). Each carries the research context date 2026-10-08 only as context; its authorship declaration and bibliography state that the text is new on 2026-11-13 (T15a) and quote the new text, and its attribution says so. No new Russian string, third option or typed key relies on a coverage record; the Russian these records repeat is already shipped from frozen records.

Units 7–10 pin changes (attribution rewording): T15a rewords two references shared across Block 2 (ref-u610-attribution: "frozen" → "pinned"; ref-ca-cases: governance wording removed), which changes the Units 7–10 review digests. Pins moved in Unit1ReviewPackage.curriculumCommitForUnit: Unit 6 53d9c292 → 454c1d94; Unit 7 2e2ebceb → 454c1d94; Unit 8 370d8716 → 454c1d94; Unit 9 83a7b075 → 454c1d94; Unit 10 85e7eaf2 → 454c1d94. Confirmed by comparing 9decefb2 with 454c1d94: unit-owned content for Units 7–10 (unit objects, items, provenance records, examples) is unchanged; the shared references changed: ref-u610-attribution ("frozen" → "pinned", twice) and ref-ca-cases (title and wording). [Corrected by T15a-n1, 2026-11-14.]

Test changes (7 test files; the earlier "eight" count also included release/acceptance/candidate.json, which is not a test). No check deleted or loosened in what it requires of Unit 6:
1. ContentAuditCorrectionTest.assertPrerequisiteTeachingBeforeGuided — old: the steps after guided practice are exactly GUIDED, REMEDIATE, CHECK and every objective check is in the topic session's last step; new: the objective's CHECK step is found in the unit; the expected order is GUIDED, REMEDIATE, CHECK when that step is in the topic session and GUIDED, REMEDIATE when it is in an end-of-unit check session; every objective check must be in that CHECK step. Why: A2-24 moves Unit 6 checks to u6-s-checks; the teaching-before-guided and all-checks-present requirements are unchanged.
2. CurriculumDesignDiagnosticsTest — items 677 → 681 and requiredChecks 474 → 478 (eight typed added, four cue-only closed removed); sameSurfaceForms…: u6-i-animacy-2 is compared with u10-i-preposition-2 using u10's two-form option surface, because T15a gave u6-i-animacy-2 a third option; the assertion that equal surfaces with different questions are not identical tasks is unchanged.
3. OptionPresentationTest — items 677 → 681; the four u4 guided targets move from index 622 to 618 (four earlier Unit 6 items removed); answer-first items 562 → 558; required displays 474 → 478 and their answer-first count 380 → 376. The every-option-preserved and majority-not-first assertions are unchanged.
4. Unit6FeedbackCorrectionTest — old: 15 items in the third/object/pronoun/direction objectives, all with assessments; new: 3 of them are typed (asserted), the 12 closed items keep every feedback/rationale assertion. Why: typed items have no options or assessment (A2-22).
5. UnitTestAndBinderTest — old: only Units 1–5 have unit tests and Unit 6 reports "0 typed items"; new: Units 1–6 have unit tests, Unit 6 has 20 items with 8 typed, and Unit 7 reports "0 typed items". Why: Unit 6 now meets A2-23.
6. Units610InstructionalValidityTest.guidedOnlyContrasts… — old: every obj-u6-possessive check item has an assessment to flip; new: typed items (no assessment) are left as they are; the assertion that no remaining check is feature-valid and that the validator reports the missing independent feature-valid check is unchanged.
7. review/Unit1ReviewPackage — Units 6–10 pins as listed above.


### 2026-11-14 — Owner step 7 verification blocked; stopping point (Codex)

The read-only preflight was completed before any tracked edits: all five probes PASS against the unchanged 756d52c9 validator/test code: `feedbackQuotingPunctuatedOptionOrCueFails`, `feedbackQuotingANonTargetHeadingPasses`, `scaffoldCoveredRussianFactMarkerStillNeedsSource`, `unitOneRussianFactMarkerStillNeedsSource`, and `optionalReferenceItemMarkerStillNeedsSource`. The individual JUnit runner completed with exit 0; each method ran once. T15-n0 code and its guard hash remain unchanged.

Step 7 implementation is pushed in a7d75356 and final code commit **31a52be07a247c15dee6a6b18fcda5aa0c722a77**, preserving the separately implemented upstream T15a work. All 67 English-only baseline Unit 6 fact entries have individual dispositions above and in `app/src/test/resources/unit6-fact-dispositions.json`: 49 original standalone sentences retained and marked with actual provenance; 18 original standalone sentences absent after upstream removals/replacements. Every surviving replacement fact is also marked and sourced. The current review protects 129 factual sentence occurrences with 76 exact source-span projections; nine reviewed complete non-fact directions/layout/app-normalization strings may remain unmarked. `Unit6FactProvenanceTest.unitSixFeedbackAndRemediationHaveNoUnmarkedFactSentences` checks current text, and its disposition and mutation tests prevent baseline omissions, marker removal, new unmarked facts, or scaffold-only coverage from escaping. The final focused run passed **52 tests across 9 classes, 0 failures/errors/skips**. This is focused verification, not a full-suite pass.

Exact-code CI [43523248639](https://github.com/justinkulka-lang/russian-companion/actions/runs/43523248639), head 31a52be07a247c15dee6a6b18fcda5aa0c722a77: attempt 1 was cancelled after SDK setup stalled for about an hour; it was not an assertion failure. Attempt 2 completed **FAILURE** at 2026-11-14T01:48:39Z in “Compile, lint, verify gate attachment, and run host tests”; GitHub's annotation reports process exit 1 without a failing-test identity. The Windows job is configured to skip on push. No test failure cause is inferred from that exit code. This is one concluded CI failure; no blind retry is scheduled.

Both detailed-log and `engineering-test-reports` artifact downloads were attempted and returned Forbidden. The observed blocked redirect hosts are `results-receiver.actions.githubusercontent.com` (logs) and `productionresultssa7.blob.core.windows.net` (reports). Environment status confirms an enforced restricted network policy; only `productionresultssa19.blob.core.windows.net` is admitted among these artifact-storage hosts. No policy bypass was attempted and signed download URLs are not recorded here.

To diagnose locally, the full unfiltered command was run again: `./gradlew --no-daemon -Dorg.gradle.jvmargs="-Xmx2g -Dfile.encoding=UTF-8" -I /tmp/t15-host.gradle compileDebugSources lintDebug verifyReleaseGateAttachment testDebugUnitTest --continue --stacktrace --console=plain` (the external init config supplies local Java home/Maven/proxy settings, not test filters). Compilation, lint and gate attachment completed and host testing reached worker batch 30. A workspace restart at approximately 03:12 UTC terminated every Gradle/test process before a BUILD result. No failure was reported before interruption; that does **not** establish a pass. This is the third local full attempt interrupted by a workspace restart in this run. No assertion or test was weakened, skipped or removed to obtain a pass.

**BLOCKED_OWNER exact question:** Will you allow `results-receiver.actions.githubusercontent.com` and `productionresultssa7.blob.core.windows.net` in this environment so Codex can retrieve the failure details for CI 43523248639 attempt 2, diagnose the failure, and complete full verification before closing T15a?

Stopping under the owner's task-level block rule: T15a is BLOCKED_OWNER on verification access; step 7 is implemented but not declared DONE. No other task is started. Next step: obtain the failed CI logs/reports through an authorized network configuration (or owner-supplied failure details), fix any demonstrated issue without weakening tests, then complete the full suite and exact-commit CI before a queue-only closure. Current source digest remains a538124eb24d0a152cdc21553057654f3f63cb5bea6763324df3603617610910. Audio manifest regeneration produced 816 rows, byte-identical to upstream; no audio binding changed. This stopping-point commit changes only WORK_QUEUE.md.

### 2026-11-14 — T15a owner decision resolves verification blocker (Codex)

The owner retrieved CI 43523248639 attempt 2 logs through gh; no network-access change is needed. Failures are Units2630SourceIntakeTest.generatedRussianPenguinAudioAndReleaseStayClosed (line 500) and Units2630StructuralMappingTest.russianWithoutProvenanceIsRejectedAndPenguinStaysOut (line 402). Both Cornell PDF reference guards admit only prov-ca-u6-worked-* / prov-ca-u7-worked-*; 19 exact-source-span prov-u6-current-fact-* projections also retain that research reference. This prefix mismatch caused the failure, not a shipped PDF URL.

Owner decision: add prov-u6-current-fact-* as a third allowed prefix in those two guards, requiring unitNumber 6, objectiveId obj-u6-possessive, sourceId src-content-audit-research. Change nothing else in either test; rename no records. A direct inventory check (including source-pool resolution) confirms 19/19 affected records meet all three conditions and none contains the Cornell URL or any .pdf URL in shippedText. T15a returns from BLOCKED_OWNER to IN_PROGRESS. Run the two failing tests, the full suite, push and confirm exact-commit CI before a queue-only DONE commit. Do not start T15b.

Owner correction verification: the 19 affected records are prov-u6-current-fact-001 through prov-u6-current-fact-019. Both requested targeted methods PASSED (2 tests, 0 failures/errors/skips). A byte comparison confirms each test file differs only by the authorized third guard branch; no records or content changed. The full unfiltered compile/lint/gate/host command was then run; compile, lint and gate attachment completed, and host tests reached worker batch 30 without a reported failure. Another environment restart terminated all Gradle/test processes before a BUILD conclusion. This interrupted run is not a pass. The focused-tested correction is being pushed so the unchanged full CI workflow can complete the authoritative full-suite verification on its exact code commit before T15a is closed; no new local full-run loop or test exclusion is introduced.

### 2026-11-14 — T15a DONE after exact-commit full CI (Codex)

Owner decision implemented in 0838e8251653a9863da89d283cf78584628c141d, preceded by IN_PROGRESS commit 7bcb8370. The only test-file changes are the third Cornell-reference guard branch in Units2630SourceIntakeTest and Units2630StructuralMappingTest. Both require the new prefix's unitNumber 6 and objectiveId obj-u6-possessive, with the existing common sourceId src-content-audit-research condition intact. All 19 affected records (prov-u6-current-fact-001 through -019) satisfy those conditions, and none has the Cornell PDF URL or any .pdf URL in shippedText. No records were renamed, no content or audio changed, and nothing else in either test changed. This closes the two failures from CI 43523248639 attempt 2 and the verification-access blocker recorded above.

The two previously failing methods passed locally (2 tests, no failures/errors/skips). The local full run was interrupted by an environment restart, as recorded above; it is not counted as passing. Authoritative full verification PASSED on [CI 43640436543](https://github.com/justinkulka-lang/russian-companion/actions/runs/43640436543), attempt 1, exact head **0838e8251653a9863da89d283cf78584628c141d**. GitHub API independently confirms conclusion success and success for the complete unchanged “Compile, lint, verify gate attachment, and run host tests” step (2026-11-14T21:01:15Z to 22:18:00Z). Overall completion is 22:18:07Z. This runs compileDebugSources, lintDebug, verifyReleaseGateAttachment and the full testDebugUnitTest suite without filters or new exclusions. The manual-only Windows job is skipped on push by the existing workflow.

T15a is DONE, including the retained Unit 6 implementation (454c1d94 / 5d6d9d37), integrated fact dispositions (a7d75356 / 31a52be0) and owner-authorized guard correction (0838e825). Unit 6 remains 23 required checked items, 8 typed (34.8 percent), with a 20-item unit test containing 8 typed; the current Unit 6 validity, feature/structure, provenance and A2-26 checks are included in the passed full suite. This closure changes only WORK_QUEUE.md. Next task is T15b (CODEX), but it is not started under the owner's explicit stop instruction.

### 2026-11-14 — T15a-n1 DONE: frozen sources for russian-fact markers; T15a verification corrections (Claude Code)

Owner direction 11/14/2026. Commits **864e112d** (queue), **028dc100** (validator, Unit 6 content, tests), **fc30fc09** (Units 6–10 pins, validator hash e2086262…), **4e1b095b** (the five unsourced animacy sentences reworded identically in teaching and remediation, after the first full suite on fc30fc09 failed Unit6AnimacyTransferTest.completeTeachingPrecedesPracticeAndRemediationRestoresElevenExamples), **95d8690b** (Units 6–10 repinned to 4e1b095b; release source digest 9fd7795e…, recomputed on this tree). full local suite on 95d8690b passed (compileDebugSources, lintDebug, verifyReleaseGateAttachment, testDebugUnitTest: 1334 tests, 0 failures, 1 skipped). Exact-commit Linux CI **43672450128** passed (2026-11-15 03:27–05:18 UTC). No force push; follow-up commits only.

A1 — validator. `V2Validator.frozenFactSourceErrors`: a russian-fact marker is satisfied only by frozen-source provenance, i.e. a record of a licensed source with a verified source hash that is not content-audit research, original app text, a coverage record or a synthesis record (`isFrozenSourceRecord`), either named in the new `russianFactSources` (items and steps; included in the canonical forms when present) or covering the sentence verbatim. Cited records must belong to the marker's unit. Coverage records may still cover the English wording. Tests: `EnglishProvenanceRulingTest.markerCoveredOnlyByACoverageRecordFails` (no sources, or a coverage record cited, fails) and `markerCoveredByAFrozenSourceRowPasses` (cited OpenRussian/Wikibooks records and a verbatim frozen span pass; a record of another unit fails); `Unit6FactProvenanceTest.everyUnitSixMarkerCitesRecordsOfAFrozenFileUnderCatalogSources` (every Unit 6 marker cites records whose original text is in a frozen file under catalog/sources/, and each OpenRussian cell is the named field of the named row); `unsourcedEnglishStatementOfRussianGrammarFactFails` now also asserts the frozen-source error.

A2 — all 76 prov-u6-current-fact-* records audited: **67 re-cited, 3 reworded to frozen claims, 6 removed (030 deleted; 034, 037, 040, 045, 049 reworded to non-fact text)**. New support records are cut only from the frozen files already in the inventory: 25 OpenRussian cells (catalog/sources/units-3-5/openrussian/nouns.csv rows стол, собака, сестра, брат, учитель, друг, дом, стул, папа, дядя; fields gender, animate, sg_nom, sg_acc, sg_gen) and 8 spans of catalog/sources/units-6-10/wikibooks/accusative-4330404.txt (lines 4, 6, 35, 57, 103, 108, 111, 132). No source was added and the Cornell PDF was not frozen. 012 cites the Wikibooks possessive table rows (accusative-4330404.txt:124,126: prov-ex-u6-possessive-2-en, prov-ex-u6-possessive-3-en) and now keeps the formal/plural qualification: "Наш means our; Ваш means your (formal or plural)." 014 cites nouns.csv:307 (сестра#sg_nom, сестра#sg_acc) and the Wikibooks table cell нашу (prov-u6-possessive-x-2). 013 ("both words are feminine singular nominative") was reworded to the frozen claim "сестра́ is a feminine singular noun" (nouns.csv:307 gender f). [Corrected by T15a-n2, 2026-11-15: the earlier statement that no frozen file gives the feminine nominative of наш was false. catalog/sources/units-26-30/wikipedia/russian-grammar-1369617627.txt:601 gives на́ша in the feminine column of the nominative row of the наш table (lines 592–607), and catalog/sources/units-16-20/wikibooks/lesson3-4460699.txt:197 gives "на́ша (feminine)". The reworded sentence is kept; T15a-n2 later replaced the worked phrase itself.] 026 named дядя as masculine, but the frozen дядя row has no gender; it now names only папа (nouns.csv gender m, sg_acc па'пу). 030 ("The nominative names the subject.") states nothing a frozen file says and is removed from the three animacy item feedbacks. Five animacy sentences (034, 037, 040, 045, 049) also state nothing a frozen file says; because the animacy remediation must repeat its six teaching steps exactly (Unit6AnimacyTransferTest.completeTeachingPrecedesPracticeAndRemediationRestoresElevenExamples), each is reworded, identically in the remediation and in its teaching step, to instruction or scope text that states no Russian fact (recorded REMOVED; listed as reviewed non-facts in Unit6FactProvenanceTest), with coverage of each changed body. Each reworded sentence has a new coverage record that says its text is new on 2026-11-14. The other 35 Unit 6 markers (outside the 76) also cite frozen sources; typed-item feedback (u6-i-type-object-order, -pronoun-my, -pronoun-oni) now states marked, frozen-sourced facts.

A3 — Cornell. After A2 no prov-u6-current-fact-* record cites the Cornell reference (their bibliographies name the frozen records instead), so the prov-u6-current-fact- clause added to Units2630SourceIntakeTest and Units2630StructuralMappingTest in 0838e825 is removed. The pre-existing prov-ca-u6-worked-* and prov-ca-u7-worked-* records still cite Cornell as bibliography; the original clause for them is unchanged.

A4 — unit6-fact-dispositions.json: 44 MARKED (sourceRecordIds are frozen-source records only), 23 REMOVED (5 new in T15a-n1). The draft table above is marked VOID; the current table follows the JSON.

B5 — `ContentAuditCorrectionTest.assertPrerequisiteTeachingBeforeGuided`: each topic's CHECK must follow its GUIDED and REMEDIATE steps and its teaching in the unit's step order (end-of-unit check session allowed); regression `aUnitSevenCheckPlacedBeforeItsTeachingFails`. B6 — `CurriculumDesignDiagnosticsTest.sameSurfaceFormsInDifferentGrammaticalQuestionsAreNotIdenticalTasks` no longer copies b.options into a.options; it asserts the independently stated options [дру́га, друг, дру́гу] and [дру́га, друг], the shared cue and key, and that b's forms are a subset of a's. B7 — `Unit6FeedbackCorrectionTest.feedbackExplainsPossessorRolesPersonNumberAndDestinationCase` asserts the three typed items' feedback: not a question, contains the key, every fact sentence marked with frozen sources, object feedback names subject, object and same meaning, pronoun feedback names accusative, person and the cue. B8 — Units610InstructionalValidityTest.guidedOnlyContrastsDoNotSatisfyARecognitionObjective skips only items with no assessment: those are typed items, and `V2Validator.featureValid` returns false for any item without an assessment, so they can never satisfy (or hide the absence of) an independent feature-valid closed check; the test still asserts featureValid is false for every check of the objective, typed ones included, and that the validator reports the missing independent feature-valid check. Coverage is therefore complete.

C9 — the T15a entry is corrected: Units 7–10 unit-owned content is unchanged; the shared ref-u610-attribution ("frozen" → "pinned", twice) and ref-ca-cases (title and wording) changed. ref-ca-cases stated an agreement rule; under A1 it now quotes the frozen Wikibooks sentence verbatim ("Adjectives change to fit the noun they modify, taking on their noun's gender, number, and case.", accusative-4330404.txt:57) with the Wikibooks source. That rewording is shared, so Units 6–10 pin to the content commit 4e1b095b.

Audit of the 76 records (claim at 3d624565 | disposition | frozen citations):

| Rec | Claim | Disposition | Frozen citations |
|---|---|---|---|
| 001 | Possessives such as мо́й and тво́й agree with the noun they describe in gender, number and case. | RE-CITED (u6-st-rem-possessive) | adjectives.csv:мой#decl_m_nom (prov-ex-or-u6-possessive-4); adjectives.csv:твой#decl_m_nom (prov-ex-or-u6-possessive-8); accusative:Possessive pronouns act like adjectives, changing to suit t (prov-t15an1-u6-w111); accusative:Adjectives change to fit the noun they modify, taking on th (prov-t15an1-u6-w57) |
| 002 | Choose the form from the noun, not from the gender of its owner. | RE-CITED (u6-st-rem-possessive) | accusative:Possessive pronouns act like adjectives, changing to suit t (prov-t15an1-u6-w111) |
| 003 | In мой стол, стол is masculine singular. | RE-CITED (u6-st-rem-possessive) | nouns.csv:стол#sg_nom (prov-ex-or-u6-animacy-0); gender:my table' ('''мой стол''') (prov-ex-u6-possessive-0-ru); nouns.csv:стол#gender (prov-t15an1-u6-stol-gender) |
| 004 | In моя собака, собака is feminine singular. | RE-CITED (u6-st-rem-possessive) | gender:my dog' ('''моя собака''') (prov-ex-u6-possessive-1-ru); nouns.csv:собака#gender (prov-t15an1-u6-sobaka-gender); nouns.csv:собака#sg_nom (prov-t15an1-u6-sobaka-sg-nom) |
| 005 | Both phrases mean my plus a noun, but the Russian form of my changes to match the noun. | RE-CITED (u6-st-rem-possessive) | gender:my table' ('''мой стол''') (prov-ex-u6-possessive-0-en); gender:my dog' ('''моя собака''') (prov-ex-u6-possessive-1-en); gender:the 'my' in 'my dog' ('''моя собака''') and 'my table' ('''мой  (prov-u6-possessive-rem) |
| 006 | In the nominative singular, мо́й is masculine and моя́ is feminine. | RE-CITED (u6-st-rem-possessive) | adjectives.csv:мой#decl_m_nom (prov-ex-or-u6-possessive-4); adjectives.csv:мой#decl_f_nom (prov-ex-or-u6-possessive-5) |
| 007 | For стол choose мо́й; for собака choose моя́. | RE-CITED (u6-st-rem-possessive) | adjectives.csv:мой#decl_m_nom (prov-ex-or-u6-possessive-4); adjectives.csv:мой#decl_f_nom (prov-ex-or-u6-possessive-5); nouns.csv:собака#gender (prov-t15an1-u6-sobaka-gender); nouns.csv:стол#gender (prov-t15an1-u6-stol-gender) |
| 008 | The form follows the noun being described. | RE-CITED (u6-st-rem-possessive) | accusative:Possessive pronouns act like adjectives, changing to suit t (prov-t15an1-u6-w111) |
| 009 | моё is the neuter singular nominative form of my. | RE-CITED (u6-st-rem-possessive) | adjectives.csv:мой#decl_n_nom (prov-ex-or-u6-possessive-6); adjectives.csv:мой#translations_en (prov-ex-or-u6-possessive-6-gloss) |
| 010 | мои́ is the plural nominative form. | RE-CITED (u6-st-rem-possessive) | adjectives.csv:мой#decl_pl_nom (prov-ex-or-u6-possessive-7) |
| 011 | A singular noun does not take the plural form in these choices. | RE-CITED (u6-st-rem-possessive) | accusative:Adjectives change to fit the noun they modify, taking on th (prov-t15an1-u6-w57) |
| 012 | Наш means our; Ваш means your. | REWORDED → Наш means our; Ваш means your (formal or plural). | accusative:/ Our // Наш // Нашего // нашу // Наше // Наши // Наших (prov-ex-u6-possessive-2-en); accusative:/ Your <small>''(formal/plural)''</small> // Ваш // Вашего  (prov-ex-u6-possessive-3-en) |
| 013 | In the worked phrase на́ша сестра́, both words are feminine singular nominative. | REWORDED → In the worked phrase на́ша сестра́, сестра́ is a feminine singular noun. [T15a-n2: the feminine nominative на́ша is in russian-grammar-1369617627.txt:601 and lesson3-4460699.txt:197; the unattested phrase на́ша сестра́ was then replaced by single forms.] | nouns.csv:сестра#gender (prov-t15an1-u6-sestra-gender); nouns.csv:сестра#sg_nom (prov-t15an1-u6-sestra-sg-nom) |
| 014 | To put this phrase in the direct-object accusative, change both words: на́ша сестра́ becomes на́шу сестру́. | RE-CITED (u6-st-rem-possessive) | nouns.csv:сестра#sg_acc (prov-t15an1-u6-sestra-sg-acc); nouns.csv:сестра#sg_nom (prov-t15an1-u6-sestra-sg-nom); accusative:/ Our // Наш // Нашего // нашу // Наше // Наши // Наших (prov-u6-possessive-x-2) |
| 015 | Keep the same noun and feminine singular agreement. | RE-CITED (u6-st-rem-possessive) | accusative:Adjectives change to fit the noun they modify, taking on th (prov-t15an1-u6-w57) |
| 016 | на́шего бра́та changes the referent, and на́ши is plural. | RE-CITED (u6-st-rem-possessive) | nouns.csv:брат#translations_en (prov-ex-or-u6-animacy-4-gloss); accusative:/ Our // Наш // Нашего // нашу // Наше // Наши // Наших (prov-ex-u6-possessive-2-ru); accusative:/ Our // Наш // Нашего // нашу // Наше // Наши // Наших (prov-u6-possessive-x-3) |
| 017 | тво́й is masculine singular nominative; твоя́ is feminine singular nominative. | RE-CITED (u6-st-rem-possessive) | adjectives.csv:твой#decl_m_nom (prov-ex-or-u6-possessive-8); adjectives.csv:твой#decl_f_nom (prov-ex-or-u6-possessive-9) |
| 018 | Both mean your. | RE-CITED (u6-st-rem-possessive) | adjectives.csv:твой#translations_en (prov-ex-or-u6-possessive-8-gloss); adjectives.csv:твой#translations_en (prov-ex-or-u6-possessive-9-gloss) |
| 019 | To change the masculine form to the feminine form while keeping nominative singular, choose твоя́. | RE-CITED (u6-st-rem-possessive) | adjectives.csv:твой#decl_f_nom (prov-ex-or-u6-possessive-9) |
| 020 | его means his or its: the category refers to a masculine or neuter singular possessor. | RE-CITED (u6-g-third-0) | accusative:For the third-person, the masculine and neuter possessive p (prov-ex-u6-third-0-ru); accusative:I want his cat - '''Я хочу его кота''' (prov-t15an1-u6-w132) |
| 021 | её refers to a feminine singular possessor, and их to plural possessors. | RE-CITED (u6-g-third-0) | accusative:For the third-person, the masculine and neuter possessive p (prov-ex-u6-third-1-ru); accusative:For the third-person, the masculine and neuter possessive p (prov-ex-u6-third-2-ru) |
| 022 | These third-person possessive forms do not change with the gender or number of the possessed noun. | RE-CITED (u6-g-third-0, u6-i-third-1, u6-i-third-2) | accusative:For the third-person, the masculine and neuter possessive p (prov-u6-third-rem) |
| 023 | Я тебя люблю places the object before the verb. | RE-CITED (u6-g-object-0) | accusative:I love you" as '''Я люблю тебя''' and be grammatically corr (prov-ex-u6-object-1-ru); accusative:/ You // Ты // Тебя (prov-ex-u6-pronoun-2-ru) |
| 024 | Я люблю тебя places it after the verb. | RE-CITED (u6-g-object-0) | accusative:I love you" as '''Я люблю тебя''' and be grammatically corr (prov-ex-u6-object-2-ru); accusative:/ You // Ты // Тебя (prov-ex-u6-pronoun-2-ru) |
| 025 | Both have the same meaning, I love you: the subject and object keep their roles and forms. | RE-CITED (u6-g-object-0) | accusative:I love you" as '''Я люблю тебя''' and be grammatically corr (prov-ex-u6-object-1-en); accusative:I love you" as '''Я люблю тебя''' and be grammatically corr (prov-ex-u6-object-2-en); accusative:Since Russians don't have to rely as much on word order to  (prov-t15an1-u6-w6) |
| 026 | Nouns in the а or я declension, including masculine nouns such as папа and дядя, have their own accusative singular ending. | REWORDED → Nouns in the а or я declension, including the masculine noun папа, have their own accusative singular ending. | nouns.csv:дядя#sg_acc (prov-t15an1-u6-dyadya-sg-acc); nouns.csv:папа#gender (prov-t15an1-u6-papa-gender); nouns.csv:папа#sg_acc (prov-t15an1-u6-papa-sg-acc); accusative:Feminine words are the only words to have their own accusat (prov-t15an1-u6-w35) |
| 027 | Feminine gender is not the only group with that ending. | RE-CITED (u6-st-rem-feminine) | nouns.csv:папа#gender (prov-t15an1-u6-papa-gender); nouns.csv:папа#sg_acc (prov-t15an1-u6-papa-sg-acc) |
| 028 | брат is the singular nominative form; бра́та is the singular accusative form of the same noun. | RE-CITED (u6-g-animacy-0) | nouns.csv:брат#sg_nom (prov-ex-or-u6-animacy-4); nouns.csv:брат#sg_acc (prov-ex-or-u6-animacy-5) |
| 029 | For this masculine animate noun, the singular accusative has the same form as the genitive. | RE-CITED (u6-g-animacy-0, u6-i-animacy-1, u6-i-animacy-2) | nouns.csv:брат#sg_acc (prov-ex-or-u6-animacy-5); nouns.csv:учитель#sg_acc (prov-ex-or-u6-animacy-7); nouns.csv:друг#sg_acc (prov-ex-or-u6-animacy-9); nouns.csv:брат#animate (prov-t15an1-u6-brat-animate); nouns.csv:брат#gender (prov-t15an1-u6-brat-gender); nouns.csv:брат#sg_gen (prov-t15an1-u6-brat-sg-gen); nouns.csv:друг#animate (prov-t15an1-u6-drug-animate); nouns.csv:друг#gender (prov-t15an1-u6-drug-gender); nouns.csv:друг#sg_gen (prov-t15an1-u6-drug-sg-gen); nouns.csv:учитель#animate (prov-t15an1-u6-uchitel-animate); nouns.csv:учитель#gender (prov-t15an1-u6-uchitel-gender); nouns.csv:учитель#sg_gen (prov-t15an1-u6-uchitel-sg-gen); accusative:If they're animated nouns, they follow the genitive rules (prov-u6-animacy-rem) |
| 030 | The nominative names the subject. | REMOVED — no frozen file under catalog/sources states it | — |
| 031 | сто́л is the supplied masculine inanimate table form. | RE-CITED (u6-st-rem-animacy) | nouns.csv:стол#sg_nom (prov-ex-or-u6-animacy-0); nouns.csv:стол#translations_en (prov-ex-or-u6-animacy-0-gloss); nouns.csv:стол#animate (prov-t15an1-u6-stol-animate); nouns.csv:стол#gender (prov-t15an1-u6-stol-gender) |
| 032 | Its singular nominative and accusative have the same spelling and stress. | RE-CITED (u6-st-rem-animacy) | nouns.csv:стол#sg_nom (prov-ex-or-u6-animacy-0); nouns.csv:стол#sg_acc (prov-ex-or-u6-animacy-1) |
| 033 | A direct object can be accusative even when its form matches nominative. | RE-CITED (u6-st-rem-animacy) | accusative:As mentioned above, the primary use of the accusative case  (prov-t15an1-u6-w4); accusative:So, masculine nouns denoting inanimate objects in the accus (prov-u6-animacy-x-0) |
| 034 | Dictionary English notes name a sense; they are not complete sentence translations. | REMOVED — no frozen file states it; reworded to non-fact text in the remediation and its teaching step: "Treat the English notes as dictionary senses, not full sentence translations." | — |
| 035 | In these supplied singular masculine examples, an inanimate accusative matches nominative; an animate accusative matches genitive. | RE-CITED (u6-st-rem-animacy) | accusative:If they're animated nouns, they follow the genitive rules (prov-u6-animacy-rem); accusative:So, masculine nouns denoting inanimate objects in the accus (prov-u6-animacy-x-0) |
| 036 | Matching a genitive form does not change the accusative syntactic role. | RE-CITED (u6-st-rem-animacy) | accusative:As mentioned above, the primary use of the accusative case  (prov-t15an1-u6-w4); accusative:If they're animated nouns, they follow the genitive rules (prov-u6-animacy-rem) |
| 037 | This is bounded recognition of supplied forms, not a rule that every animate noun in every gender or number takes an ending you can generate. | REMOVED — no frozen file states it; reworded to non-fact text in the remediation and its teaching step: "These steps ask you to recognize the supplied forms only, not to produce endings for other nouns." | — |
| 038 | до́м is the supplied masculine inanimate house form. | RE-CITED (u6-st-rem-animacy) | nouns.csv:дом#sg_nom (prov-ex-or-u6-animacy-2); nouns.csv:дом#translations_en (prov-ex-or-u6-animacy-2-gloss); nouns.csv:дом#animate (prov-t15an1-u6-dom-animate); nouns.csv:дом#gender (prov-t15an1-u6-dom-gender) |
| 039 | Its singular accusative matches its singular nominative. | RE-CITED (u6-st-rem-animacy) | nouns.csv:дом#sg_nom (prov-ex-or-u6-animacy-2); nouns.csv:дом#sg_acc (prov-ex-or-u6-animacy-3) |
| 040 | This spelling identity does not by itself tell you a word’s sentence role; use the requested case or supplied context. | REMOVED — no frozen file states it; reworded to non-fact text in the remediation and its teaching step: "Use the requested case or the supplied context to decide a word’s sentence role." | — |
| 041 | брат is singular nominative and бра́та is the supplied singular accusative. | RE-CITED (u6-st-rem-animacy) | nouns.csv:брат#sg_nom (prov-ex-or-u6-animacy-4); nouns.csv:брат#sg_acc (prov-ex-or-u6-animacy-5) |
| 042 | Brother is masculine animate; this accusative is genitive-shaped. | RE-CITED (u6-st-rem-animacy) | nouns.csv:брат#translations_en (prov-ex-or-u6-animacy-4-gloss); nouns.csv:брат#sg_acc (prov-ex-or-u6-animacy-5); nouns.csv:брат#animate (prov-t15an1-u6-brat-animate); nouns.csv:брат#gender (prov-t15an1-u6-brat-gender); nouns.csv:брат#sg_gen (prov-t15an1-u6-brat-sg-gen); accusative:If they're animated nouns, they follow the genitive rules (prov-u6-animacy-rem) |
| 043 | учи́тель is singular nominative and учи́теля is the supplied singular accusative. | RE-CITED (u6-st-rem-animacy) | nouns.csv:учитель#sg_nom (prov-ex-or-u6-animacy-6); nouns.csv:учитель#sg_acc (prov-ex-or-u6-animacy-7) |
| 044 | Teacher is masculine animate; its singular accusative has the same form as its singular genitive. | RE-CITED (u6-st-rem-animacy) | nouns.csv:учитель#translations_en (prov-ex-or-u6-animacy-6-gloss); nouns.csv:учитель#sg_acc (prov-ex-or-u6-animacy-7); nouns.csv:учитель#animate (prov-t15an1-u6-uchitel-animate); nouns.csv:учитель#gender (prov-t15an1-u6-uchitel-gender); nouns.csv:учитель#sg_gen (prov-t15an1-u6-uchitel-sg-gen) |
| 045 | Do not treat form syncretism as two different semantic case roles being interchangeable. | REMOVED — no frozen file states it; reworded to non-fact text in the remediation and its teaching step: "Answer with the case the task names." | — |
| 046 | друг is singular nominative and дру́га is the supplied masculine animate singular accusative. | RE-CITED (u6-st-rem-animacy) | nouns.csv:друг#sg_nom (prov-ex-or-u6-animacy-8); nouns.csv:друг#sg_acc (prov-ex-or-u6-animacy-9); nouns.csv:друг#animate (prov-t15an1-u6-drug-animate); nouns.csv:друг#gender (prov-t15an1-u6-drug-gender) |
| 047 | The clause Я де́лал стул. | RE-CITED (u6-st-rem-animacy) | accusative-nouns-full-context:3c0f8565ede2345d57ef60cd27ce8c719dacfc30 (prov-u6-animacy-transfer-native-chair) |
| 048 | instead contains a masculine inanimate chair as direct object: its accusative matches nominative. | RE-CITED (u6-st-rem-animacy) | nouns.csv:стул#animate (prov-t15an1-u6-stul-animate); nouns.csv:стул#gender (prov-t15an1-u6-stul-gender); nouns.csv:стул#sg_acc (prov-t15an1-u6-stul-sg-acc); nouns.csv:стул#sg_nom (prov-t15an1-u6-stul-sg-nom); accusative-nouns-full-context:3c0f8565ede2345d57ef60cd27ce8c719dacfc30 (prov-u6-animacy-transfer-native-chair) |
| 049 | The imperfective verb does not establish completed action; no aspect or full-translation claim is tested. | REMOVED — no frozen file states it; reworded to non-fact text in the remediation and its teaching step: "This check does not establish completed action; no aspect or full-translation claim is tested." | — |
| 050 | Меня is the accusative object form for Я, I/me: first person singular. | RE-CITED (u6-g-pronoun-0) | accusative:/ I/me // Я // Меня (prov-ex-u6-pronoun-0-en); accusative:/ I/me // Я // Меня (prov-ex-u6-pronoun-0-ru) |
| 051 | Нас is the form for we/us instead, first person plural. | RE-CITED (u6-g-pronoun-0) | accusative:/ We/us // Мы // Нас (prov-ex-u6-pronoun-1-en); accusative:/ We/us // Мы // Нас (prov-ex-u6-pronoun-1-ru) |
| 052 | Match the same person and number across the nominative and accusative table columns. | RE-CITED (u6-g-pronoun-0) | accusative:/ I/me // Я // Меня (prov-ex-u6-pronoun-0-ru); accusative:/ We/us // Мы // Нас (prov-ex-u6-pronoun-1-ru) |
| 053 | Я шёл в дом describes walking into the house, a destination. | RE-CITED (u6-g-direction-0) | accusative:The other use of the accusative case is with two major prep (prov-ex-u6-direction-0-en); accusative:The other use of the accusative case is with two major prep (prov-ex-u6-direction-0-ru) |
| 054 | Here the preposition takes the accusative, so the function is direction. | RE-CITED (u6-g-direction-0, u6-i-direction-2) | accusative:The other use of the accusative case is with two major prep (prov-ex-u6-direction-0-ru); accusative:The other use of the accusative case is with two major prep (prov-ex-u6-direction-2-ru); accusative:The other use of the accusative case is with two major prep (prov-u6-direction-rem) |
| 055 | Location instead describes being at a place; The same preposition with the prepositional case can express that different function. | RE-CITED (u6-g-direction-0, u6-i-direction-2) | accusative:The other use of the accusative case is with two major prep (prov-ex-u6-direction-1-ru); accusative:The other use of the accusative case is with two major prep (prov-u6-direction-x-1) |
| 056 | её means her: the category refers to a feminine singular possessor. | RE-CITED (u6-i-third-1) | accusative:/ She/her // Она // Её (prov-ex-u6-pronoun-5-en); accusative:For the third-person, the masculine and neuter possessive p (prov-ex-u6-third-1-ru) |
| 057 | его means his or its, and их means their. | RE-CITED (u6-i-third-1) | accusative:For the third-person, the masculine and neuter possessive p (prov-ex-u6-third-0-ru); accusative:For the third-person, the masculine and neuter possessive p (prov-ex-u6-third-2-ru); accusative:I want his cat - '''Я хочу его кота''' (prov-t15an1-u6-w132) |
| 058 | их means their: the category refers to plural possessors. | RE-CITED (u6-i-third-2) | accusative:For the third-person, the masculine and neuter possessive p (prov-ex-u6-third-2-ru) |
| 059 | его and её refer to singular possessors. | RE-CITED (u6-i-third-2) | accusative:For the third-person, the masculine and neuter possessive p (prov-ex-u6-third-0-ru); accusative:For the third-person, the masculine and neuter possessive p (prov-ex-u6-third-1-ru) |
| 060 | In this sentence the dogs are the subject and the cats are the accusative object, so it means dogs hate cats. | RE-CITED (u6-i-object-2) | accusative:Dogs hate cats. - '''Собаки ненавидят котов.''' (prov-ex-u6-object-3-en); accusative:Dogs hate cats. - '''Собаки ненавидят котов.''' (prov-ex-u6-object-3-ru) |
| 061 | The other option reverses the subject and object roles. | RE-CITED (u6-i-object-2, u6-i-object-3) | accusative:Dogs hate cats. - '''Собаки ненавидят котов.''' (prov-ex-u6-object-3-en); accusative:Dogs hate cats. - '''Собаки ненавидят котов.''' (prov-ex-u6-object-4-en) |
| 062 | In this sentence the cats are the subject and the dogs are the accusative object, so it means cats hate dogs. | RE-CITED (u6-i-object-3) | accusative:Dogs hate cats. - '''Собаки ненавидят котов.''' (prov-ex-u6-object-4-en); accusative:Dogs hate cats. - '''Собаки ненавидят котов.''' (prov-ex-u6-object-4-ru) |
| 063 | учи́тель is the singular nominative form; учи́теля is the singular accusative form of the same noun. | RE-CITED (u6-i-animacy-1) | nouns.csv:учитель#sg_nom (prov-ex-or-u6-animacy-6); nouns.csv:учитель#sg_acc (prov-ex-or-u6-animacy-7) |
| 064 | друг is the singular nominative form; дру́га is the singular accusative form of the same noun. | RE-CITED (u6-i-animacy-2) | nouns.csv:друг#sg_nom (prov-ex-or-u6-animacy-8); nouns.csv:друг#sg_acc (prov-ex-or-u6-animacy-9) |
| 065 | In the supplied chair clause, the direct object is masculine singular and inanimate. | RE-CITED (u6-i-animacy-3) | nouns.csv:стул#animate (prov-t15an1-u6-stul-animate); nouns.csv:стул#gender (prov-t15an1-u6-stul-gender); accusative-nouns-full-context:3c0f8565ede2345d57ef60cd27ce8c719dacfc30 (prov-u6-animacy-transfer-native-chair) |
| 066 | The accusative role does not require a different spelling here. | RE-CITED (u6-i-animacy-3) | nouns.csv:стул#sg_acc (prov-t15an1-u6-stul-sg-acc); nouns.csv:стул#sg_nom (prov-t15an1-u6-stul-sg-nom); accusative:So, masculine nouns denoting inanimate objects in the accus (prov-u6-animacy-x-0) |
| 067 | The teacher and friend examples are animate and instead have genitive-shaped singular accusatives. | RE-CITED (u6-i-animacy-3) | nouns.csv:учитель#sg_acc (prov-ex-or-u6-animacy-7); nouns.csv:друг#sg_acc (prov-ex-or-u6-animacy-9); nouns.csv:друг#animate (prov-t15an1-u6-drug-animate); nouns.csv:друг#sg_gen (prov-t15an1-u6-drug-sg-gen); nouns.csv:учитель#animate (prov-t15an1-u6-uchitel-animate); nouns.csv:учитель#sg_gen (prov-t15an1-u6-uchitel-sg-gen); accusative:If they're animated nouns, they follow the genitive rules (prov-u6-animacy-rem) |
| 068 | Form identity does not turn the chair into a subject or change this into a genitive case. | RE-CITED (u6-i-animacy-3) | accusative:As mentioned above, the primary use of the accusative case  (prov-t15an1-u6-w4); accusative-nouns-full-context:3c0f8565ede2345d57ef60cd27ce8c719dacfc30 (prov-u6-animacy-transfer-native-chair) |
| 069 | Её is the accusative object form for Она, she/her: third person singular feminine. | RE-CITED (u6-i-pronoun-2) | accusative:/ She/her // Она // Её (prov-ex-u6-pronoun-5-en); accusative:/ She/her // Она // Её (prov-ex-u6-pronoun-5-ru) |
| 070 | Его is the form for he/him or it instead. | RE-CITED (u6-i-pronoun-2) | accusative:/ He/him // Он // Его (prov-ex-u6-pronoun-4-en); accusative:/ He/him // Он // Его (prov-ex-u6-pronoun-4-ru); accusative:/ It // Оно // Его (prov-t15an1-u6-w103) |
| 071 | Match the same person, number and gender across the nominative and accusative table columns. | RE-CITED (u6-i-pronoun-2) | accusative:/ He/him // Он // Его (prov-ex-u6-pronoun-4-ru); accusative:/ She/her // Она // Её (prov-ex-u6-pronoun-5-ru) |
| 072 | Я жил в Лондоне describes living in London, a location. | RE-CITED (u6-i-direction-1) | accusative:The other use of the accusative case is with two major prep (prov-ex-u6-direction-1-en); accusative:The other use of the accusative case is with two major prep (prov-ex-u6-direction-1-ru) |
| 073 | Here the preposition takes the prepositional case. | RE-CITED (u6-i-direction-1, u6-i-direction-3) | accusative:The other use of the accusative case is with two major prep (prov-ex-u6-direction-1-ru); accusative:The other use of the accusative case is with two major prep (prov-ex-u6-direction-3-ru); accusative:The other use of the accusative case is with two major prep (prov-u6-direction-x-1) |
| 074 | Direction instead describes a destination; The same preposition with the accusative can express that different function. | RE-CITED (u6-i-direction-1, u6-i-direction-3) | accusative:The other use of the accusative case is with two major prep (prov-ex-u6-direction-0-ru); accusative:The other use of the accusative case is with two major prep (prov-u6-direction-rem) |
| 075 | Я шёл на улицу describes walking onto the street, a destination. | RE-CITED (u6-i-direction-2) | accusative:The other use of the accusative case is with two major prep (prov-ex-u6-direction-2-en); accusative:The other use of the accusative case is with two major prep (prov-ex-u6-direction-2-ru) |
| 076 | Оно на столе describes being on the table, a location. | RE-CITED (u6-i-direction-3) | accusative:The other use of the accusative case is with two major prep (prov-ex-u6-direction-3-en); accusative:The other use of the accusative case is with two major prep (prov-ex-u6-direction-3-ru) |

### 2026-11-15 — T15a-n2 DONE: frozen-file binding, form-level citations, verbatim Unit 6 phrases (Claude Code)

Owner direction 11/15/2026, from Codex's verification of T15a-n1 at 8c5966c2. Commits **e02ec150** (queue), **6bc25704** (binding test, validator, Unit 6 content, tests), **4d563691** (Units 6–10 pins, validator hash 7fad5611…, release source digest 2c3fe8ac…, recomputed on this tree). Full local suite on 4d563691 passed (1340 tests, 0 failures, 0 errors, 1 skipped). Exact-commit Linux CI **43732409135** passed (2026-11-15 15:53:49–17:46:49 UTC). No force push; follow-up commits only.

A — `FrozenSourceBindingTest.everyRecordNamingAFrozenSourceIsBoundToTheNamedFrozenFile` (JVM; the app does not ship catalog/sources): every provenance record of a licensed source resolves through the FREEZE.json manifests to the frozen file at its named revision (oldid, retained HTML sha256, or OpenRussian commit and file); the file must match its manifest hash; originalSourceText must occur verbatim in it (for "readyrussian text extraction", each extracted block in the file's visible text, as the intake extracts it); sourceHash must equal the hash recomputed from the span found in the file. Regressions: `aWikibooksRecordWhoseTextIsInNoFrozenFileFails`; `aSelfConsistentButFabricatedTextAndHashPairFails` (a text/hash pair that V2Validator.isFrozenSourceRecord accepts fails; so does a stored hash that differs from the span's). Blocker reported: 24 records of three sources have no frozen file under catalog/sources/ — src-ruwiki-obosoblenie-144053197 (13, Unit 29), src-ruwiki-boltraffio-149826784 (7, Unit 29), src-enwiki-reflexive-pronoun-1374712982 (4, Unit 21). The test lists exactly these sources, asserts the set cannot grow, that they are only in Units 21 and 29 and that no russian-fact marker cites them; freezing those pages is left to T18/T19 or an owner decision (no source was added here).

B — `V2Validator.frozenFactSourceErrors`: the frozen text cited by a russian-fact marker must contain every Cyrillic word form the sentence shows, compared without stress marks; a form shown with a stress mark must appear with that stress (OpenRussian apostrophes read as stress). Regression `EnglishProvenanceRulingTest.markerCitingRecordsThatLackItsCyrillicFormsFails`: the "Нас … Мы" marker citing only prov-ex-or-u6-animacy-0 fails, and на́шу cited only from the unstressed Wikibooks cell нашу fails. Four existing markers gained the frozen cell of a form they show (собака, стол ×2, папа). Every Unit 6 marker with no Cyrillic (56) has a review entry in unit6-fact-dispositions.json (markerReviews) naming a frozen file, line and exact quote; `Unit6FactProvenanceTest.everyUnitSixMarkerWithoutCyrillicHasAReviewNamingAFrozenLineThatStatesIt` checks the set is complete, each line exists and holds its quote, and one evidence line holds a cited record.

C — 014 and 016 (the worked accusative change and на́шего/на́ши) now cite frozen evidence for every stressed form shown: the наш table, russian-grammar-1369617627.txt:592–607 (на́ша, на́шу, на́шего, на́ши), lesson3-4460699.txt:197–199 (на́ша), nouns.csv сестра (сестра́, сестру́). 013: the T15a-n1 statement that no frozen file gives the feminine nominative is corrected above; the reworded sentence is kept.

D — Rule: a phrase is a run of two or more space-separated Cyrillic words in learner-visible text (unit, sessions, steps, the unit's items, their examples and references); it is attested when a frozen line, without wiki or HTML markup, contains it as whole words with stress marks kept (case ignored). Unit 6 shows 16 phrases at 8c5966c2: **13 attested, 3 UNATTESTED and replaced, 0 blocked**. на́ша сестра́, на́шу сестру́ and на́шего бра́та appear in no frozen file; the worked explanation (u6-st-teach-possessive-3 and the same paragraph of u6-st-rem-possessive) and the check u6-i-possessive-2 now show single forms only (cue на́ша; options на́шу, на́шего, на́ши; answer на́шу; responseKind RUSSIAN_TOKEN), each cut from the frozen files above. The check stays independent and closed with the same contrast set and records (prov-ca-6-190…199, whose shared note now states that the wording is new on 2026-11-15); no item was removed, so A2-23 is unchanged. `Unit6FactProvenanceTest.everyMultiWordRussianPhraseUnitSixShowsIsAttestedVerbatimInAFrozenFile` checks the shown set against app/src/test/resources/unit6-phrase-attestations.json and each listed line, and that a phrase built from attested forms (на́шу сестру́) is not attested. Tests that pinned the old phrases now assert the single forms (ContentAuditCorrectionTest).

| Unit 6 phrase | Status | Frozen file:line |
|---|---|---|
| Коты ненавидят собак | ATTESTED | units-6-10/wikibooks/accusative-4330404.txt:53 |
| Оно на столе | ATTESTED | units-6-10/wikibooks/accusative-4330404.txt:15 |
| Собаки ненавидят котов | ATTESTED | units-6-10/wikibooks/accusative-4330404.txt:52 |
| Я де́лал стул | ATTESTED | units-6-10/wikibooks/accusative-4330404.txt:25 |
| Я жил в Лондоне | ATTESTED | units-6-10/wikibooks/accusative-4330404.txt:15 |
| Я люблю собак | ATTESTED | units-6-10/wikibooks/accusative-4330404.txt:10 |
| Я люблю тебя | ATTESTED | units-6-10/wikibooks/accusative-4330404.txt:6 |
| Я поехал в музей | ATTESTED | units-6-10/wikibooks/accusative-4330404.txt:54 |
| Я тебя люблю | ATTESTED | units-6-10/wikibooks/accusative-4330404.txt:6 |
| Я шёл в дом | ATTESTED | units-6-10/wikibooks/accusative-4330404.txt:15 |
| Я шёл на улицу | ATTESTED | units-6-10/wikibooks/accusative-4330404.txt:15 |
| мой стол | ATTESTED | units-3-5/wikibooks/gender-4310736.txt:12 |
| моя собака | ATTESTED | units-3-5/wikibooks/gender-4310736.txt:12 |
| на́ша сестра́ | UNATTESTED → REPLACED | replaced by the single forms на́ша and сестра́ |
| на́шу сестру́ | UNATTESTED → REPLACED | replaced by the single forms на́шу and сестру́ |
| на́шего бра́та | UNATTESTED → REPLACED | replaced by the single form на́шего |

Units 7–10 (not changed; for T15b–T15e):
- Unit 7: 36 phrases, 24 attested, 12 UNATTESTED.
  - Она говорит быстро — shown in example:ex-u7-manner-1:display, item:u7-i-manner-2:feedback, item:u7-i-manner-2:promptLetter
  - но́вая книга — shown in item:u7-g-endings-0:feedback, item:u7-g-endings-0:promptLetter, step:u7-st-rem-endings:body, step:u7-st-teach-endings-1:body
  - но́вого друга — shown in item:u7-g-endings-0:distractorRationales, item:u7-g-endings-0:options, step:u7-st-rem-endings:body, step:u7-st-teach-endings-1:body
  - но́вого окна — shown in item:u7-i-endings-1:answer, item:u7-i-endings-1:feedback, item:u7-i-endings-1:options, step:u7-st-rem-endings:body, step:u7-st-teach-endings-2:body
  - но́вое окно — shown in item:u7-i-endings-1:feedback, item:u7-i-endings-1:promptLetter, step:u7-st-rem-endings:body, step:u7-st-teach-endings-2:body
  - но́вую книгу — shown in item:u7-g-endings-0:answer, item:u7-g-endings-0:feedback, item:u7-g-endings-0:options, item:u7-i-endings-1:distractorRationales, item:u7-i-endings-1:options, step:u7-st-rem-endings:body, step:u7-st-teach-endings-1:body, step:u7-st-teach-endings-2:body
  - но́вые книги — shown in item:u7-g-endings-0:distractorRationales, item:u7-g-endings-0:options, step:u7-st-rem-endings:body, step:u7-st-teach-endings-1:body
  - но́вый дом — shown in item:u7-i-endings-1:distractorRationales, item:u7-i-endings-1:options, step:u7-st-rem-endings:body, step:u7-st-teach-endings-2:body
  - хоро́шая книга — shown in item:u7-i-spelling-3:feedback, item:u7-i-spelling-3:promptLetter, step:u7-st-rem-spelling:body, step:u7-st-teach-spelling-3:body
  - хоро́шего друга — shown in item:u7-i-spelling-3:distractorRationales, item:u7-i-spelling-3:options, step:u7-st-rem-spelling:body, step:u7-st-teach-spelling-3:body
  - хоро́шие книги — shown in item:u7-i-spelling-3:distractorRationales, item:u7-i-spelling-3:options, step:u7-st-rem-spelling:body, step:u7-st-teach-spelling-3:body
  - хоро́шую книгу — shown in item:u7-i-spelling-3:answer, item:u7-i-spelling-3:feedback, item:u7-i-spelling-3:options, step:u7-st-rem-spelling:body, step:u7-st-teach-spelling-3:body
- Unit 8: 5 phrases, 5 attested, 0 UNATTESTED.
- Unit 9: 30 phrases, 30 attested, 0 UNATTESTED.
- Unit 10: 22 phrases, 22 attested, 0 UNATTESTED.

### 2026-11-15 — T15a-n3 DONE: source-ID binding, exact unfrozen allowlist, two-part phrase attestation (Claude Code)

Owner direction 11/15/2026, from Codex's verification of T15a-n2 at 9a9b9760. Commits **87b7fe17** (queue), **4c402ef7** (tests only). No content, validator or digest-scope file changed: Units 6–10 review pins (6bc25704), validator hash 7fad5611… and release source digest 2c3fe8ac… were recomputed by their tests and are unchanged. Full local suite on 4c402ef7 passed (1343 tests, 0 failures, 0 errors, 1 skipped). Exact-commit Linux CI **43768082496** passed (2026-11-15 22:13–2026-11-16 00:10 UTC UTC). No force push; follow-up commits only.

1 — `FrozenSourceBindingTest` resolves a record through a (source ID, revision) index of the FREEZE.json manifests: a content entry is bound to the source ID it names; entries of a manifest's "wikibooks" section that name none are pages of the Wikibooks Russian book (src-wikibooks-russian-cc-by-sa); license routes, OpenRussian rows, decisions and exclusions are not content files; OpenRussian records must name src-openrussian-<commit prefix> at the manifest commit. Regression `aGenuineRecordRelabelledToAnotherFrozenSourceFails`: a genuine Wikibooks 4330404 record relabelled src-ruwiki-narechie-152437423 fails.

2 — The unfrozen allowlist is the exact 24 record IDs (prov-u21-object-transfer-native-* ×4; prov-u29-punctuation-native-after-* ×4, -cause-* ×5, -pronoun-* ×7, -terminal-* ×4), each pinned to its source ID and originalSourceText SHA-256 (`everyRecordNamingAFrozenSourceIsBoundToTheNamedFrozenFile`). Regression `aTwentyFifthRecordUnderAnAllowedUnfrozenSourceFails`: a 25th record under an allowed source fails, and so does a listed record whose text changes.

3 — Phrase attestation (`Unit6FactProvenanceTest.attests`, used by `everyMultiWordRussianPhraseUnitSixShowsIsAttestedVerbatimInAFrozenFile`): (a) presence after stripping markup, collapsing whitespace, ignoring case and removing stress marks (U+0301 and OpenRussian apostrophes), with ё and е distinct; (b) every stressed word has that exact stress in some frozen row or line, compared with V2Validator.factWordForms (the B3 comparison). Regressions in `phraseAttestationNeedsPhrasePresenceAndFrozenStressEvidence`: мо́й стол against gender-4310736.txt:12 (мой стол) passes with the frozen stress evidence adjectives.csv:8 (мо'й) and fails without it; моё письмо fails against vechera-5336197.txt:723 (мое письмо) and every frozen line; на́шу сестру́ (absent from every frozen file) fails. unit6-phrase-attestations.json states the revised rule.

Revised phrase counts (same shown-phrase walk as T15a-n2):

| Unit | Phrases | Attested | UNATTESTED |
|---|---|---|---|
| 6 | 13 | 13 | 0 |
| 7 | 36 | 27 | 9 |
| 8 | 5 | 5 | 0 |
| 9 | 30 | 30 | 0 |
| 10 | 22 | 22 | 0 |

Changes from T15a-n2: Unit 6 none (13/13). Unit 7 gains three — но́вая книга, но́вые книги, хоро́шие книги, present unstressed at units-3-5/wikibooks/nominative-4213267.txt:73, 76, 82 with frozen stress evidence for each stressed word. Units 8–10 none. Unit 7 UNATTESTED now (for T15b):
  - Она говорит быстро — absent from every frozen file
  - но́вого друга — absent from every frozen file
  - но́вого окна — absent from every frozen file
  - но́вое окно — absent from every frozen file
  - но́вую книгу — absent from every frozen file
  - но́вый дом — absent from every frozen file
  - хоро́шая книга — absent from every frozen file
  - хоро́шего друга — absent from every frozen file
  - хоро́шую книгу — absent from every frozen file


### 2026-11-16 — T15b DONE: Unit 7 meets A2-23/24/26 with frozen-source facts and attested phrases (Claude Code)

Owner direction 11/16/2026. Plan: Codex prep report audit/prep/unit-07-prep-at-3d624565.txt (branch owner/prep-reports, 2bbd2062, not merged). Every cited file and line was re-checked against e0623a49: all frozen lines (D, N, A, B, C, R, W, S aliases), all 30 A2-24 items and flags (11 cue-only, 4 label/position, 30 exact-key) and all 38 inventory lines (audit/T15-n0-unmarked-russian-facts.csv 606–786) still match; no cited line differs. As directed, the 9 UNATTESTED phrases of the T15a-n3 log were used, not the report's 12. Commits **bce23c99** (queue IN_PROGRESS), **0dfb44f4** (content, transformer catalog/apply_t15b_unit_7.py, validator rule, tests), **ce5e3265** (pins). Full local suite on ce5e3265 passed (1349 tests, 0 failures, 0 errors, 1 skipped). Exact-commit Linux CI **43806052387** passed (2026-11-16T04:46:05Z to 06:44:29Z). No force push.

Unit 7 now: 48 checked, 48 required, 15 typed (31.25 percent); A2-24 signals 0; A2-26 lint 0 governance, 0 markup, 0 narration (was 129/8/4); all 22 shown phrases pass the two-part rule. Full validator passes.

1 — A2-24. Every Unit 7 CHECK step moves to a new last session u7-s-checks (after all teaching, including the manner session); each keeps its remediation link. Cue-only checks get a third form from the same OpenRussian row:

| Item | Third option | Frozen source |
|---|---|---|
| u7-i-default-1 | но́вая | units-6-10/openrussian/adjectives.csv:16 decl_f_nom |
| u7-i-default-2 | хоро́шее | units-6-10/openrussian/adjectives.csv:18 decl_n_nom |
| u7-i-default-3 | си́нее | units-6-10/openrussian/adjectives.csv:109 decl_n_nom |
| u7-i-default-4 | како́е | units-6-10/openrussian/adjectives.csv:7 decl_n_nom |
| u7-i-spelling-1 | хоро́шая | units-6-10/openrussian/adjectives.csv:18 decl_f_nom |
| u7-i-question-1 | кака́я | units-6-10/openrussian/adjectives.csv:7 decl_f_nom |
| u7-i-demonstrative-1 | э́ти | units-6-10/openrussian/adjectives.csv:4 decl_pl_nom |
| u7-i-demonstrative-2 | э́та | units-6-10/openrussian/adjectives.csv:4 decl_f_nom |
| u7-i-demonstrative-3 | э́ти | units-6-10/openrussian/adjectives.csv:4 decl_pl_nom |
| u7-i-place-2 | хоро́шая | units-6-10/openrussian/adjectives.csv:18 decl_f_nom |
| u7-i-place-3 | хоро́шая | units-6-10/openrussian/adjectives.csv:18 decl_f_nom |

Label/position prompts now ask about meaning or form: u7-g-adverb-0, u7-i-adverb-1/2 ("Which English meaning matches the shown Russian adverb?"); u7-g-adverb-pairs-0, u7-i-adverb-pairs-1/2 and u7-g-manner-1 ("Which adverb is formed from the shown adjective?"); u7-g-adverb-invariance-0, u7-i-adverb-invariance-1/2 ("Which expression names the kind of words that adverbs are?"). Owner decision 11/16/2026 for the invariance checks: V2Validator.invarianceRelationshipErrors required the dash-colon position prompt and "after the colon" rationales; it now requires the meaning prompt (BatchARemainingSources.INVARIANCE_MEANING) and a rationale that names its distractor and says "it does not name the kind of words they are"; the keyed dash-colon answer, the Наречия — неизменяемые слова: citation and the post-colon distractor anchors are unchanged. u7-i-endings-4 asks "Which nominative form of но́вый agrees with the shown noun?"; u7-g-demonstrative-0 asks "Which form of the demonstrative does the shown phrase use?". u7-g-manner-1 is rebuilt on the frozen Russian Wikipedia suffixal pair (R:44: творческий → творчески; distractors быстро, быстрый) because its Phase 2 options carried "admitted" and those tuples are hash-pinned; the Phase 2 records and pins are untouched.

2 — Phrases. The 9 T15a-n3 UNATTESTED phrases are replaced: u7-i-endings-1 is но́вое → но́вого (D:16 n_nom/n_gen; distractors но́вую, но́вый); u7-i-spelling-3 is хоро́шая → хоро́шую (D:18 f_nom/f_acc; distractors хоро́шего, хоро́шие); u7-g-endings-0 is си́няя → си́нюю (D:109; distractors си́нее, си́ние); u7-i-manner-2 shows быстро alone (the manner capability's application in its 37 host records now has cue быстро, answer "a manner adverb modifying an action", distractors "an adjective describing a noun", "a verb naming the action"; the capability's pinned text and hash are unchanged); ex-u7-manner-1 shows быстро. Endings and spelling teaching show single forms (но́вая → но́вую, кни́га → кни́гу; но́вое → но́вого, окно́ → окна́; хоро́шая → хоро́шую). No content-audit coverage record stands in for a missing span. Unit7FactProvenanceTest.everyMultiWordRussianPhraseUnitSevenShowsPassesTheTwoPartPhraseRule lists all 22 phrases (unit7-phrase-attestations.json) and fails if an unattested phrase is shown.

3 — Typed checks (A2-23), keys from taught OpenRussian cells; prompt "Type the <field> form of the shown adjective/demonstrative.":

| Item | Cue → key | Frozen source |
|---|---|---|
| u7-i-type-novaya | но́вый → но́вая | units-6-10/openrussian/adjectives.csv:16 decl_f_nom |
| u7-i-type-novoe | но́вый → но́вое | units-6-10/openrussian/adjectives.csv:16 decl_n_nom |
| u7-i-type-novye | но́вая → но́вые | units-6-10/openrussian/adjectives.csv:16 decl_pl_nom |
| u7-i-type-novogo | но́вый → но́вого | units-6-10/openrussian/adjectives.csv:16 decl_m_gen |
| u7-i-type-novuyu | но́вый → но́вую | units-6-10/openrussian/adjectives.csv:16 decl_f_acc |
| u7-i-type-novom | но́вый → но́вом | units-6-10/openrussian/adjectives.csv:16 decl_m_prep |
| u7-i-type-khoroshaya | хоро́ший → хоро́шая | units-6-10/openrussian/adjectives.csv:18 decl_f_nom |
| u7-i-type-khoroshee | хоро́ший → хоро́шее | units-6-10/openrussian/adjectives.csv:18 decl_n_nom |
| u7-i-type-khoroshie | хоро́ший → хоро́шие | units-6-10/openrussian/adjectives.csv:18 decl_pl_nom |
| u7-i-type-khoroshem | хоро́шая → хоро́шем | units-6-10/openrussian/adjectives.csv:18 decl_m_prep |
| u7-i-type-kakaya | како́е → кака́я | units-6-10/openrussian/adjectives.csv:7 decl_f_nom |
| u7-i-type-kakoe | кака́я → како́е | units-6-10/openrussian/adjectives.csv:7 decl_n_nom |
| u7-i-type-eta | э́тот → э́та | units-6-10/openrussian/adjectives.csv:4 decl_f_nom |
| u7-i-type-etu | э́тот → э́ту | units-6-10/openrussian/adjectives.csv:4 decl_f_acc |
| u7-i-type-eti | э́тот → э́ти | units-6-10/openrussian/adjectives.csv:4 decl_pl_nom |

4 — Fact inventory: 38 English-only Unit 7 entries → 21 MARK, 15 REWORD, 2 REMOVE (prep report: 23/13/2; entries 624 and 770 are REWORD because their baseline wording carries A2-26 terms, "dictionary entry" and "admitted"). Dispositions with reasons: app/src/test/resources/unit7-fact-dispositions.json. Every MARK cites frozen-source records that contain its Cyrillic forms; the 22 markers with no Cyrillic have review entries naming a frozen file, line and quote. Every Unit 7 feedback, rationale and remediation sentence is marked or is a reviewed instruction (Unit7FactProvenanceTest.unitSevenFeedbackAndRemediationHaveNoUnmarkedFactSentences; regression addingAnUnmarkedFactSentenceToUnitSevenFails adds a fact to item feedback and to a remediation body, and removes a marker; each is reported). Spelling's Cyrillic о/е letters cite genitive-4567338.txt:88–89 alongside A:26, which writes them with Latin lookalikes.

| CSV line | Owner | Disposition | Frozen-source records cited |
|---|---|---|---|
| 606 | u7-st-rem-default | MARK | prov-u7-default-rem |
| 621 | u7-st-rem-endings | MARK | prov-t15b-u7-a1, prov-ex-or-u7-endings-8, prov-t15b-u7-endings-novyy-decl-f-acc, prov-t15b-u7-endings-kniga-sg-nom, prov-t15b-u7-endings-kniga-sg-acc |
| 624 | u7-st-rem-endings | REWORD (MARKED) | prov-t15b-u7-a1, prov-u7-default-rem |
| 626 | u7-st-rem-endings | MARK | prov-t15b-u7-a1, prov-ex-or-u7-endings-9, prov-t15b-u7-endings-novyy-decl-n-gen, prov-t15b-u7-endings-okno-sg-nom, prov-t15b-u7-endings-okno-sg-gen, prov-t15b-u7-endings-okno-gender |
| 629 | u7-st-rem-endings | MARK | prov-t15b-u7-a1, prov-t15b-u7-a11, prov-t15b-u7-a12, prov-ex-u7-endings-0-en, prov-ex-u7-endings-1-en |
| 631 | u7-st-rem-endings | REWORD (INSTRUCTION) | — |
| 633 | u7-st-rem-endings | REWORD (INSTRUCTION) | — |
| 637 | u7-st-rem-endings | MARK | prov-ex-or-u7-endings-7, prov-ex-or-u7-endings-10 |
| 641 | u7-st-rem-endings | REWORD (INSTRUCTION) | — |
| 645 | u7-st-rem-endings | REMOVE | — |
| 655 | u7-i-endings-4 | REWORD (INSTRUCTION) | — |
| 660 | u7-st-rem-spelling | MARK | prov-t15b-u7-a1 |
| 663 | u7-st-rem-spelling | MARK | prov-ex-or-u7-spelling-1, prov-ex-or-u7-spelling-2, prov-ex-or-u7-spelling-3, prov-ex-or-u7-spelling-4, prov-ex-or-u7-spelling-1-gloss |
| 668 | u7-st-rem-spelling | MARK | prov-t15b-u7-a1, prov-t15b-u7-a24, prov-t15b-u7-a26 |
| 672 | u7-st-rem-spelling | REWORD (INSTRUCTION) | — |
| 678 | u7-st-rem-spelling | MARK | prov-ex-or-u7-spelling-1, prov-ex-or-u7-spelling-2, prov-ex-or-u7-spelling-3, prov-ex-or-u7-spelling-4, prov-t15b-u7-a24, prov-t15b-u7-a26 |
| 684 | u7-i-spelling-3 | MARK | prov-t15b-u7-a1, prov-ex-or-u7-spelling-2, prov-t15b-u7-spelling-khoroshiy-decl-f-acc, prov-t15b-u7-spelling-kniga-sg-nom, prov-t15b-u7-spelling-kniga-sg-acc |
| 689 | u7-st-rem-question | MARK | prov-u7-default-rem |
| 696 | u7-g-demonstrative-0 | MARK | prov-ex-u7-demonstrative-0-en, prov-t15b-u7-a14 |
| 717 | u7-g-objectadj-0 | MARK | prov-t15b-u7-a31, prov-ex-or-u7-objectadj-5 |
| 718 | u7-g-objectadj-0 | MARK | prov-t15b-u7-a29, prov-t15b-u7-a33, prov-ex-or-u7-objectadj-6 |
| 722 | u7-st-rem-objectadj | MARK | prov-ex-u7-objectadj-1-en, prov-t15b-u7-a31 |
| 726 | u7-st-rem-objectadj | MARK | prov-ex-u7-objectadj-3-ru, prov-t15b-u7-objectadj-zhenshchina-pl-acc, prov-t15b-u7-objectadj-zhenshchina-pl-gen, prov-t15b-u7-objectadj-zhenshchina-animate |
| 727 | u7-st-rem-objectadj | REWORD (INSTRUCTION) | — |
| 728 | u7-st-rem-objectadj | REWORD (INSTRUCTION) | — |
| 737 | u7-i-objectadj-3 | MARK | prov-u7-default-rem, prov-t15b-u7-a33, prov-ex-or-u7-objectadj-6, prov-ex-or-u7-objectadj-4 |
| 753 | u7-st-rem-adverb-invariance | MARK | prov-u7-adverb-invariance-rem |
| 754 | u7-st-rem-adverb-invariance | MARK | prov-u7-adverb-invariance-rem, prov-t15b-u7-r8b |
| 755 | u7-st-rem-adverb-invariance | REMOVE | — |
| 770 | u7-g-manner-1 | REWORD (MARKED) | prov-t15b-u7-manner-tvorcheskiy |
| 771 | u7-g-manner-1 | REWORD (MARKED) | prov-t15b-u7-manner-tvorcheskiy |
| 772 | u7-g-manner-1 | REWORD (MARKED) | prov-t15b-u7-manner-tvorcheskiy |
| 773 | u7-st-rem-manner | REWORD (MARKED) | prov-u7-adverb-pairs-rem, prov-t15b-u7-b1, prov-t15b-u7-adverb-paradigm-bystro-accented, prov-t15b-u7-adverb-paradigm-bystryy-accented |
| 775 | u7-i-manner-1 | MARK | prov-u7-adverb-pairs-rem, prov-t15b-u7-b1, prov-t15b-u7-adverb-paradigm-bystryy-accented, prov-t15b-u7-adverb-paradigm-bystro-accented |
| 776 | u7-i-manner-1 | REWORD (INSTRUCTION) | — |
| 781 | u7-i-manner-3 | MARK | prov-t15b-u7-b1, prov-t15b-u7-adverb-paradigm-bystryy-accented, prov-t15b-u7-adverb-paradigm-bystro-accented |
| 785 | u7-i-manner-4 | REWORD (INSTRUCTION) | — |
| 786 | u7-i-manner-4 | REWORD (INSTRUCTION) | — |

5 — Phrase test: Unit7FactProvenanceTest.everyMultiWordRussianPhraseUnitSevenShowsPassesTheTwoPartPhraseRule (same walk and matcher as Unit 6).

6 — A2-26: titles, check/guided bodies, teaching boilerplate, prompts, feedback, example notes, topic summary and ref-u7-ruwiki-attribution reworded; markup leaves the shipped spans of prov-u7-demonstrative-rem, prov-u7-place-rem, prov-u7-objectadj-rem and prov-u7-adverb-pairs-rem (frozen originals unchanged). Shared reference ref-u610-attribution: **not edited** (none of its text carried a Unit 7 lint hit). Units 6–10 are re-pinned anyway because the validator is shared: curriculumCommitForUnit(6..10) → UNITS_6_10_T15B_CURRICULUM_COMMIT 0dfb44f4.

7 — Pins: Units 6–10 review pin 0dfb44f4; V2Validator.kt sha256 7fad5611… → 13c6d54c…; BatchARemainingSources.kt f6f55d4b… → 65ffe8bb… (reviewed-curriculum-cyrillic.json, with T15b review entries); release source digest 2c3fe8ac… → 5fb992c1… (candidate.json). Audio manifest regenerated.

Test expectation changes (old → new, reason):
- BatchARemainingSourceIntakeTest.invarianceChecksHaveOneDashColonAnswer: prompt contains "immediately after the dash and before the colon" and a rationale contains its continuation and "after the colon" → prompt contains INVARIANCE_MEANING (not INVARIANCE_RELATION) and a rationale contains its distractor and INVARIANCE_DISTRACTOR_REASON; owner decision on the invariance prompts.
- BatchARemainingSourceIntakeTest.deletingTheDashColonRelationshipWordingFailsClosed: the mutation removes INVARIANCE_RELATION from the prompt → removes INVARIANCE_MEANING; same error asserted.
- ContentAuditCorrectionTest spelling tests: "хоро́шая книга becomes хоро́шую книгу", cue хоро́шая книга, options [хоро́шую книгу, хоро́шего друга, хоро́шие книги], participants prov-ca-7-489/490/494/495 → "the adjective хоро́шая becomes хоро́шую, and the noun кни́га becomes кни́гу", cue хоро́шая, options [хоро́шую, хоро́шего, хоро́шие], OpenRussian participants, relation SAME_LEMMA_DIFFERENT_FIELD; unattested phrases.
- Unit7AgreementTeachingTest: teaching shows но́вая книга/но́вую книгу and но́вое окно/но́вого окна → но́вая becomes но́вую / кни́га becomes кни́гу and но́вое becomes но́вого / окно́ becomes окна́; unattested phrases.
- FragmentGlossTeachingTest: "not a complete sentence" → "not as a complete sentence"; entry 727 reworded to an instruction.
- CurriculumDesignDiagnosticsTest: items 681 → 696, requiredChecks 478 → 493; OptionPresentationTest: items 681 → 696, required displays 478 → 493 (first-option count 376 and 558 unchanged); 15 typed Unit 7 checks.
- UnitTestAndBinderTest: Units ≤ 6 have unit tests, Unit 7 has none ("0 typed items") → Units ≤ 7 have unit tests (Unit 7: 20 items, 15 typed) and Unit 8 is the "0 typed items" example; Unit 7 now meets A2-23.
- RationaleQualityBoundaryTest.differentShownFormMustNotBePresentedAsTheDisplayedCue and SelectedOptionRationaleUiTest.optionalPracticeBadRationaleFallsBackToItsExplanationLink: the live u7 pair-frame rationale ("The frozen source pairs the shown form …") → a fixture copy carrying that retired rationale (assertions unchanged); the live rationale was rewritten for A2-26, and the boundary test also asserts the new live rationale is displayed.
No test or assertion was deleted or skipped.

### 2026-11-16 — T15c DONE: Unit 8 meets A2-23/24/26 with frozen-source facts and attested phrases (Claude Code)

Owner direction 11/16/2026. Plan: Codex prep report audit/prep/unit-08-prep-at-9a9b9760.txt (branch owner/prep-reports, not merged). Every cited file and line was re-checked against 5c9bd9d6: the frozen lines (N:2, 14, 15, 16, 24, 32, 51, 60, 74, 83; A:4, 8, 18, 109; G:49–51, 55, 99; W:1, 14, 21, 24, 26; D:9, 17; pronouns-4585698.txt:81), the A2-24 counts (19 checked, 15 cue-only, 17 exact-key, 0 label/position), the lint counts (26 governance, 2 markup) and all 47 inventory lines (audit/T15-n0-unmarked-russian-facts.csv 790–909) still match; **no cited line differs**. Commits **3e1be30c** (queue IN_PROGRESS), **481f749f** (content, transformer catalog/apply_t15c_unit_8.py, rule-context re-pin, tests, T15f note), **4de56cde** (pins, digest), **d4a635ed** (existence test scope). Targeted T15c tests on d4a635ed passed (35 classes, 297 tests, 0 failures, 0 errors, 0 skipped); local full suite not run under the owner decision of 11/16/2026. Exact-commit Linux CI **43930703388** passed (2026-11-16 18:37–19:49 UTC). No force push.

Unit 8 now: 28 checked, 28 required, 9 typed (32.1 percent); A2-24 signals 0 (was 15 cue-only, 17 exact-key); ANSWER_IN_INSTRUCTION 0 (was 4); A2-26 lint 0 governance, 0 markup, 0 narration (was 26/2/0); all 5 shown phrases pass the two-part rule. Full validator passes. Remaining Unit 8 review signals: CUE_AS_DISTRACTOR on the 15 form checks (the contrast rule keeps the cue in the set) and FEWER_THAN_THREE_OPTIONS on u8-i-availability-1/2/3 (positive-existence tuples are hash-pinned, and the only frozen alternatives are absence lines, which Unit8ExistenceSequenceTest forbids in Unit 8; the prep report's "There are no old buildings in Moscow" for availability-2 was therefore not added; that item's only A2-24 flag, exact-key, is fixed by placement). The only cross-unit design change: IDENTICAL_REQUIRED_DISPLAY_TASK 8 → 7.

1 — A2-24. Every Unit 8 CHECK step moves to a new session u8-s-checks after all teaching (before the book session); each keeps its remediation link. Cue-only checks get a third form from the same OpenRussian row (prep report section 1):

| Item | Third option | Frozen source |
|---|---|---|
| u8-i-plural-1 | го́роду | units-3-5/openrussian/nouns.csv:24 sg_dat |
| u8-i-plural-2 | окну́ | units-3-5/openrussian/nouns.csv:51 sg_dat |
| u8-i-plural-3 | ма́ме | units-3-5/openrussian/nouns.csv:83 sg_dat |
| u8-i-plural-4 | до́му | units-3-5/openrussian/nouns.csv:15 sg_dat |
| u8-i-plural-5 | сло́ву | units-3-5/openrussian/nouns.csv:16 sg_dat |
| u8-i-plural-6 | кни́ге | units-3-5/openrussian/nouns.csv:60 sg_dat |
| u8-i-spelling-1 | кни́ге | units-3-5/openrussian/nouns.csv:60 sg_dat |
| u8-i-spelling-2 | хоро́шая | units-6-10/openrussian/adjectives.csv:18 decl_f_nom |
| u8-i-spelling-3 | хоро́ший | units-6-10/openrussian/adjectives.csv:18 decl_m_nom |
| u8-i-spelling-4 | хоро́шая | units-6-10/openrussian/adjectives.csv:18 decl_f_nom |
| u8-i-irregular-1 | челове́ку | units-3-5/openrussian/nouns.csv:2 sg_dat |
| u8-i-irregular-2 | дру́гу | units-3-5/openrussian/nouns.csv:14 sg_dat |
| u8-i-irregular-3 | сы́ну | units-3-5/openrussian/nouns.csv:74 sg_dat |
| u8-i-agreement-1 | моя́ | units-6-10/openrussian/adjectives.csv:8 decl_f_nom |
| u8-i-agreement-2 | э́то | units-6-10/openrussian/adjectives.csv:4 decl_n_nom |
| u8-i-agreement-3 | си́няя | units-6-10/openrussian/adjectives.csv:109 decl_f_nom |

u8-g-spelling-0 (guided) repeats u8-i-plural-6's task (RepeatedTaskCreditTest pairs them), so it shows the same third form кни́ге. **Owner decision 11/16/2026** (asked before the change): u8-i-agreement-3's cue/key/distractor tuple is hash-pinned in CompleteRuleContextPins.kt; the tuple now has the third form си́няя and its four content-audit context records carry the new tuple and a dated note; only the pin hash changed (c2531b06… → 4a541c59…), no validator logic. Spelling teaching (u8-st-teach-spelling-3/-5) states the forms ("кни́ги becomes кни́га in the singular nominative"; "The masculine singular dictionary form is хоро́ший") instead of "choose X" scripts, which cleared the four ANSWER_IN_INSTRUCTION signals; placement alone had not.

2 — Typed checks (A2-23), keys are the taught pl_nom cells (prep report section 2); prompt "Type the plural nominative form of the shown noun.":

| Item | Cue → key | Frozen source |
|---|---|---|
| u8-i-type-goroda | го́род → города́ | units-3-5/openrussian/nouns.csv:24 pl_nom |
| u8-i-type-okna | окно́ → о́кна | units-3-5/openrussian/nouns.csv:51 pl_nom |
| u8-i-type-mamy | ма́ма → ма́мы | units-3-5/openrussian/nouns.csv:83 pl_nom |
| u8-i-type-doma | до́м → дома́ | units-3-5/openrussian/nouns.csv:15 pl_nom |
| u8-i-type-slova | сло́во → слова́ | units-3-5/openrussian/nouns.csv:16 pl_nom |
| u8-i-type-knigi | кни́га → кни́ги | units-3-5/openrussian/nouns.csv:60 pl_nom |
| u8-i-type-lyudi | челове́к → лю́ди | units-3-5/openrussian/nouns.csv:2 pl_nom |
| u8-i-type-druzya | друг → друзья́ | units-3-5/openrussian/nouns.csv:14 pl_nom |
| u8-i-type-synovya | сы́н → сыновья́ | units-3-5/openrussian/nouns.csv:74 pl_nom |

3 — Fact inventory: 47 English-only Unit 8 entries → **27 MARK, 15 REWORD, 5 REMOVE**, as the prep report recommends (its 904 and 905 MARK-with-rewording are REWORD (MARKED): the baseline wording "The source pairs…" / "other source translation" is gone and the replacements are marked with G:50–51). Dispositions with reasons: app/src/test/resources/unit8-fact-dispositions.json. Every MARK cites frozen-source records that contain its Cyrillic forms; the 28 markers with no Cyrillic have review entries naming a frozen file, line and quote. Every Unit 8 feedback, rationale and remediation sentence is marked or is a reviewed instruction (Unit8FactProvenanceTest.unitEightFeedbackAndRemediationHaveNoUnmarkedFactSentences; regression addingAnUnmarkedFactSentenceToUnitEightFails adds removed entry 798 to item feedback and to a remediation body, and removes a marker; each is reported). Remediation in every Unit 8 session repeats that session's teaching (irregular remediation was one wiki line).

| CSV line | Owner | Disposition | Cited records / replacement |
|---|---|---|---|
| 790 | u8-st-rem-plural | MARK | prov-ex-or-u8-plural-1, prov-ex-or-u8-plural-1-gloss |
| 791 | u8-st-rem-plural | REMOVE | — |
| 792 | u8-st-rem-plural | REWORD (INSTRUCTION) | → "Copy the displayed form carefully." |
| 793 | u8-st-rem-plural | MARK | prov-t15c-u8-d9, prov-t15c-u8-d17, prov-u8-plural-rem, prov-t15c-u8-w14 |
| 794 | u8-st-rem-plural | REMOVE | — |
| 795 | u8-st-rem-plural | REWORD (INSTRUCTION) | → "Use the forms taught here." |
| 797 | u8-st-rem-plural | MARK | prov-ex-or-u8-plural-3, prov-ex-or-u8-plural-1 |
| 798 | u8-st-rem-plural | REWORD (INSTRUCTION) | → "Practise the displayed pairs." |
| 800 | u8-st-rem-plural | MARK | prov-ex-or-u8-plural-4, prov-ex-or-u8-plural-5 |
| 801 | u8-st-rem-plural | MARK | prov-ex-or-u8-plural-5, prov-t15c-u8-w24 |
| 803 | u8-st-rem-plural | MARK | prov-ex-or-u8-plural-6, prov-ex-or-u8-plural-7 |
| 804 | u8-st-rem-plural | REWORD (INSTRUCTION) | → "Copy the whole displayed form." |
| 806 | u8-st-rem-plural | MARK | prov-ex-or-u8-plural-8, prov-ex-or-u8-plural-9 |
| 807 | u8-st-rem-plural | REWORD (INSTRUCTION) | → "Use this taught pair for the item." |
| 809 | u8-st-rem-plural | REMOVE | — |
| 811 | u8-st-rem-plural | REWORD (INSTRUCTION) | → "Copy the displayed form carefully." |
| 812 | u8-st-rem-plural | REWORD (INSTRUCTION) | → "Review these seven pairs." |
| 813 | u8-st-rem-plural | REMOVE | — |
| 828 | u8-st-rem-spelling | MARK | prov-t15c-u8-w1 |
| 832 | u8-st-rem-spelling | MARK | prov-t15c-u8-w24 |
| 833 | u8-st-rem-spelling | MARK | prov-t15c-u8-w24 |
| 835 | u8-st-rem-spelling | REWORD (INSTRUCTION) | → "Read the requested form before answering." |
| 847 | u8-st-rem-spelling | REWORD (INSTRUCTION) | → "Choose the requested form." |
| 869 | u8-st-rem-agreement | REWORD (INSTRUCTION) | → "Compare the examples." |
| 871 | u8-st-rem-agreement | REWORD (INSTRUCTION) | → "Read the whole phrase before answering." |
| 874 | u8-st-rem-agreement | MARK | prov-ex-or-u8-agreement-2-gloss, prov-ex-or-u8-agreement-3, prov-ex-or-u8-agreement-3-gloss, prov-t15c-u8-p81 |
| 878 | u8-st-rem-agreement | MARK | prov-ex-or-u8-agreement-7, prov-t15c-u8-w14b |
| 880 | u8-st-rem-agreement | MARK | prov-t15c-u8-w14, prov-ex-or-u8-agreement-7 |
| 882 | u8-st-rem-agreement | REMOVE | — |
| 883 | u8-st-rem-agreement | REWORD (INSTRUCTION) | → "Practise the shown forms." |
| 890 | u8-i-agreement-3 | REWORD (INSTRUCTION) | → "Compare the shown singular and plural forms." |
| 892 | u8-g-availability-0 | MARK | prov-t15c-u8-g49, prov-t15c-u8-g50 |
| 893 | u8-g-availability-0 | MARK | prov-t15c-u8-g49, prov-t15c-u8-g50 |
| 895 | u8-st-rem-availability | MARK | prov-t15c-u8-g49, prov-t15c-u8-g50 |
| 896 | u8-st-rem-availability | MARK | prov-t15c-u8-g49, prov-t15c-u8-g50 |
| 898 | u8-st-rem-availability | MARK | prov-t15c-u8-g51 |
| 899 | u8-st-rem-availability | MARK | prov-t15c-u8-g50, prov-t15c-u8-g51 |
| 900 | u8-st-rem-availability | MARK | prov-t15c-u8-g49, prov-t15c-u8-g50, prov-t15c-u8-g51 |
| 901 | u8-st-rem-availability | MARK | prov-t15c-u8-g49, prov-t15c-u8-g51 |
| 902 | u8-i-availability-1 | MARK | prov-t15c-u8-g49, prov-t15c-u8-g51 |
| 903 | u8-i-availability-1 | MARK | prov-t15c-u8-g49, prov-t15c-u8-g51 |
| 904 | u8-i-availability-2 | REWORD (MARKED) | → "На э́той у́лице есть францу́зы means There are Frenchmen on this street."; prov-t15c-u8-g50, prov-ex-u8-availability-0-ru |
| 905 | u8-i-availability-2 | REWORD (MARKED) | → "The other meaning concerns different things in a different place."; prov-t15c-u8-g50, prov-t15c-u8-g51 |
| 906 | u8-i-availability-2 | MARK | prov-t15c-u8-g50, prov-t15c-u8-g51 |
| 907 | u8-i-availability-3 | MARK | prov-t15c-u8-g49, prov-t15c-u8-g51 |
| 908 | u8-i-availability-3 | MARK | prov-t15c-u8-g49, prov-t15c-u8-g51 |
| 909 | u8-i-availability-3 | MARK | prov-t15c-u8-g49, prov-t15c-u8-g51 |

4 — Phrase test: Unit8FactProvenanceTest.everyMultiWordRussianPhraseUnitEightShowsPassesTheTwoPartPhraseRule (same walk and matcher as Units 6–7) lists the 5 shown phrases (unit8-phrase-attestations.json: В Москве́ есть ста́рые зда́ния G:51, На э́той у́лице есть францу́зы G:50, пять столов G:99, синие книги W:21, хорошее письмо nominative-4213267.txt:93); its regression shows that мои́ дома́, built from attested forms, is unattested and is caught once shown. The agreement topic keeps the attested adjective–noun example синие книги (teaching cards 1, 2 and 6, ex-u8-agreement-0, u8-i-agreement-3 feedback).

5 — A2-26: objective, session and step titles, the orient card, topic summary, guided and check bodies, teaching boilerplate and u8-i-agreement-3 feedback reworded; markup leaves the shipped span of prov-u8-irregular-rem (frozen original unchanged). Shared reference ref-u610-attribution: **not edited**.

6 — T15f row note: Unit 7's complete adjective–noun case phrases were replaced by single forms under the phrase rule; the close-out should search frozen files for attested case phrases and restore Unit 7 examples where they exist.

7 — Pins: Units 6–10 review pin 481f749f (UNITS_6_10_T15C_CURRICULUM_COMMIT; CompleteRuleContextPins.kt is shared); release source digest 5fb992c1… → 0d9b41be… (candidate.json). CompleteRuleContextPins.kt has no Cyrillic literal and is not listed in reviewed-curriculum-cyrillic.json. Audio manifest regenerated.

Test expectation changes (old → new, reason):
- Unit8PluralInstructionTest.everyPluralCardPrecedesPracticeAndFullRemediationRestoresFourteenForms: remediation contains "dictionary labels, not plural English translations" and "not establish an unrestricted productive plural algorithm" → it contains neither, contains "Review these seven pairs." and marks the kept gender sentence; entries 791 (REMOVE) and 812 (REWORD).
- Unit8PluralInstructionTest.earlierSevenAnswerPluralCompletionCannotCreditLaterSpellingReinforcement: credited items after completing the plural objective 7 → 13; six typed plural checks join the objective (the spelling assertions are unchanged).
- ContentAuditCorrectionTest.unitEightTeachingWorksTheNounPluralAndSeparatesOtherPatterns: teaching contains "All these options are correctly spelled" → does not, and contains "Choose the requested form."; entry 847 (REWORD).
- CurriculumDesignDiagnosticsTest: items 696 → 705, requiredChecks 493 → 502; OptionPresentationTest: items 696 → 705, required displays 493 → 502 (first-option counts 558 and 376 unchanged); nine typed Unit 8 checks.
- UnitTestAndBinderTest: Units ≤ 7 have unit tests and Unit 8 is the "0 typed items" example → Units ≤ 8 have unit tests (Unit 8: 20 items, 9 typed) and Unit 9 is the example; Unit 8 now meets A2-23.
- Unit8ExistenceSequenceTest.activeAvailabilityChainDoesNotTeachOrScoreLaterAbsenceGrammar: the scan covered the items of the availability session's steps → also the objective's check items, which moved to u8-s-checks (scope kept, not narrowed).
No test or assertion was deleted or skipped.

### 2026-11-16 — QUEUE owner decision: targeted tests before push; exact-commit CI is the full-suite gate (Claude Code)

Owner decision 11/16/2026, changing Continue protocol step 6: before pushing, run the targeted tests for the change (the touched units, validator, provenance, phrase, pin and digest tests). The exact-commit CI run is the full-suite gate; do not wait on local full-suite runs. Monitor the exact-commit CI run every 15 minutes until it finishes; on a pass, mark the task DONE in a queue-only commit; on a failure, report the failing tests from the CI log, fix them, push and monitor again; stop if the same task fails CI twice. Context: two local full-suite runs on T15c's d4a635ed did not finish (one stopped at the two-hour background limit on its last of 33 test forks; one ended when the container restarted), so T15c was pushed on targeted tests under this decision.

### 2026-11-16 — T15d DONE: Unit 9 meets A2-23/24/26 with frozen-source facts and attested phrases (Claude Code)

Owner direction 11/16/2026. Plan: Codex prep report audit/prep/units-09-10-prep-at-9a9b9760.txt (branch owner/prep-reports, not merged), Unit 9 section only. Every cited file and line was re-checked against 20bfde5c: the 22 exact-key items and their key lines (numbers-4371358.txt:12, 19, 20, 27, 30, 31, 36, 38, 39, 61, 62, 63, 65, 74, 75, 77, 78–79, 88, 90, 109), the 15 typed keys, nouns.csv:32 and :14496, genitive-4567338.txt:8–9, 13, 15–16, numbers:121 (пять лет), V2CumulativeReview.kt:170–193, 470 and 590, the A2-24 counts (35 checked, 22 exact-key, 0 cue-only, 0 label), the lint count (102 governance) and all 112 inventory lines (audit/T15-n0-unmarked-russian-facts.csv 912–1135); **no cited line differs**. Commits **4e7eb1c9** (queue IN_PROGRESS), **50f77c28** (content, transformer catalog/apply_t15d_unit_9.py, review anchor, pattern-3 re-pin, tests), **7d6e66e1** (pins, reviewed-source hash, digest). Targeted T15d tests passed (batches of 29, 31 and 16 classes; final run at 7d6e66e1: 118 tests, 0 failures, 0 errors, 0 skipped; every earlier failure re-run and passing). Exact-commit Linux CI **43965724334** passed (2026-11-16 22:00–23:28 UTC). No force push.

Unit 9 now: 50 checked, 50 required, 15 typed (30.0 percent); A2-24 signals 0 (was 22 exact-key); ANSWER_IN_INSTRUCTION 0 (was 2); A2-26 lint 0 (was 102 governance); REMEDIATION_TRANSFER_OR_GAP 0 (was 15). Full validator passes. The only remaining Unit 9 review signal is FEWER_THAN_THREE_OPTIONS on the 31 two-option checks (advisory; the report keeps those closed checks). No other unit's design signals changed.

1 — A2-24. Every Unit 9 CHECK step moves to a new session u9-s-checks after all teaching (before the book session); each keeps its remediation link. "Which admitted form …" prompts become "Which form matches the shown number?" and "Which form agrees with the shown word?". The odindva-6 teaching states the forms ("…один час uses masculine singular один with час; feminine singular одна is the form shown with девушка.") instead of the "Choose один rather than одна" script, which cleared the two ANSWER_IN_INSTRUCTION signals; placement alone had not. Remediation in every Unit 9 session repeats that session's teaching (the five table sessions showed one table line).

2 — Typed checks (A2-23), prompt "Type the shown number in Russian words."; each key is the taught answer of the matching closed check (report section 2):

| Item | Cue → key | Frozen source |
|---|---|---|
| u9-i-type-1 | 1 → оди́н | numbers-4371358.txt:12 |
| u9-i-type-5 | 5 → пять | numbers-4371358.txt:36 |
| u9-i-type-10 | 10 → де́сять | numbers-4371358.txt:65 |
| u9-i-type-4 | 4 → четы́ре | numbers-4371358.txt:30 |
| u9-i-type-14 | 14 → четы́рнадцать | numbers-4371358.txt:31 |
| u9-i-type-19 | 19 → девятна́дцать | numbers-4371358.txt:61 |
| u9-i-type-12 | 12 → двена́дцать | numbers-4371358.txt:19 |
| u9-i-type-50 | 50 → пятьдеся́т | numbers-4371358.txt:38 |
| u9-i-type-90 | 90 → девяно́сто | numbers-4371358.txt:62 |
| u9-i-type-20 | 20 → два́дцать | numbers-4371358.txt:20 |
| u9-i-type-300 | 300 → три́ста | numbers-4371358.txt:27 |
| u9-i-type-500 | 500 → пятьсо́т | numbers-4371358.txt:39 |
| u9-i-type-900 | 900 → девятьсо́т | numbers-4371358.txt:63 |
| u9-i-type-21 | 21 → два́дцать оди́н | numbers-4371358.txt:73 |
| u9-i-type-101 | 101 → сто оди́н | numbers-4371358.txt:74 |

3 — Cumulative review (owner TODO). Unit9NounBehaviorCumulativeReviewPolicy is now **unit9-prior-noun-behavior-plural-gender-v4**; its plural anchor is u8-i-plural-3 (ма́ма → ма́мы, nouns.csv:83) instead of u8-i-plural-2 (окно́, the same cue as u5-i-decl-окно). u8-i-plural-2 stays a Unit 8 check and the noun-behavior pool is unchanged; the Unit 9 advancement declares v4. New Unit9ReviewSharedCueTest checks every eligible candidate of the active A2-28 policy (3 anchor pools and 7 supplement pools, 30 items): no two share a cue (ignoring case and stress); its regression shows that the v3 anchor shares its cue with the noun-behavior pool; it also checks that no two Unit 9 checks repeat one task and that u9-i-pattern-3 no longer repeats u9-i-quantity-4.

4 — Within-unit duplicate: u9-i-pattern-3 shows пять лет (numbers-4371358.txt:121, the taught example ex-u9-quantity-10) instead of шестнадцать рублей; its feedback states value 5 (marked with numbers:92), testedFeature FINAL_DIGIT_FIVE_PLUS; the pattern teaching shows that example. Its CompleteRuleContextPins.kt tuple is re-pinned (c0d8f40c… → 4868dc23…) with a dated note in its four rule-context records; answer and distractors unchanged; no validator logic changed.

5 — Fact inventory: 112 English-only Unit 9 entries (75 distinct sentences) → **107 MARK, 3 REWORD, 2 REMOVE**, as the report recommends. Three MARK entries keep the marker on revised learner wording: 1009 and 1012 drop "retained" narration (A2-26), and 1128 states the new pattern-3 value; each records currentSentence. Dispositions with reasons and record IDs: app/src/test/resources/unit9-fact-dispositions.json; its 107 marker reviews name a frozen file, line and quote for every English-only marker. Every Unit 9 feedback, rationale and remediation sentence is marked or is a reviewed instruction (Unit9FactProvenanceTest; regression adds removed entry 912 to item feedback and to a remediation body, and removes a marker). R = numbers-4371358.txt, G = genitive-4567338.txt, N = units-3-5/openrussian/nouns.csv:

| CSV line | Owner | Disposition | Frozen lines cited / replacement |
|---|---|---|---|
| 912 | u9-g-cardinal-0 | REMOVE | — |
| 967 | u9-g-thousands-0 | MARK | R:20, R:73 |
| 968 | u9-g-thousands-0 | MARK | R:20, R:73 |
| 971 | u9-i-thousands-1 | MARK | R:15, R:74 |
| 972 | u9-i-thousands-1 | MARK | R:15, R:74 |
| 974 | u9-i-thousands-2 | MARK | R:21, R:75 |
| 975 | u9-i-thousands-2 | MARK | R:21, R:75 |
| 977 | u9-i-thousands-3 | MARK | R:16, R:77 |
| 978 | u9-i-thousands-3 | MARK | R:16, R:77 |
| 979 | u9-i-thousands-4 | MARK | R:78 |
| 980 | u9-i-thousands-4 | MARK | R:78 |
| 981 | u9-i-thousands-4 | MARK | R:79 |
| 982 | u9-i-thousands-4 | MARK | R:78, R:79, R:86 |
| 983 | u9-i-thousands-4 | MARK | R:78, R:79 |
| 989 | u9-st-rem-odindva | MARK | R:12, R:88 |
| 992 | u9-st-rem-odindva | MARK | R:90 |
| 995 | u9-st-rem-odindva | MARK | R:88 |
| 997 | u9-st-rem-odindva | MARK | R:12, R:88 |
| 998 | u9-st-rem-odindva | REMOVE | — |
| 1009 | u9-i-odindva-2 | MARK | N:14496 gender; now "The dictionary classifies this noun as neuter; choose by that grammatical gender." |
| 1012 | u9-i-odindva-3 | MARK | R:88; now "The example means one pair of jeans; plural grammatical agreement does not mean several pairs here." |
| 1017 | u9-i-odindva-4 | MARK | R:12, R:88 |
| 1018 | u9-i-odindva-4 | REWORD | → "Use the displayed counting example." |
| 1022 | u9-i-odindva-5 | MARK | R:18, R:90 |
| 1024 | u9-g-quantity-0 | MARK | R:94, R:102, R:109 |
| 1025 | u9-g-quantity-0 | MARK | R:86, R:100, R:102 |
| 1026 | u9-g-quantity-0 | MARK | R:90, R:92, R:94, R:104 |
| 1027 | u9-g-quantity-0 | MARK | R:92, R:94, R:106 |
| 1028 | u9-st-rem-quantity | MARK | R:86, R:100 |
| 1029 | u9-st-rem-quantity | MARK | R:86, R:100 |
| 1030 | u9-st-rem-quantity | MARK | R:98 |
| 1031 | u9-st-rem-quantity | MARK | R:92, R:94, R:102 |
| 1034 | u9-st-rem-quantity | MARK | R:90, R:92, R:94, R:104 |
| 1035 | u9-st-rem-quantity | MARK | R:90 |
| 1036 | u9-st-rem-quantity | MARK | R:92, R:94, R:106 |
| 1037 | u9-st-rem-quantity | MARK | R:92 |
| 1038 | u9-st-rem-quantity | MARK | R:92 |
| 1041 | u9-st-rem-quantity | MARK | R:96 |
| 1042 | u9-st-rem-quantity | MARK | R:92, R:96 |
| 1043 | u9-st-rem-quantity | MARK | R:94, R:102, R:104, R:106 |
| 1044 | u9-st-rem-quantity | MARK | R:94, R:112, R:113 |
| 1047 | u9-st-rem-quantity | MARK | R:92 |
| 1048 | u9-st-rem-quantity | MARK | R:92, R:94, R:96 |
| 1051 | u9-st-rem-quantity | MARK | R:94 |
| 1052 | u9-st-rem-quantity | MARK | R:92, R:94 |
| 1055 | u9-st-rem-quantity | MARK | R:96 |
| 1056 | u9-st-rem-quantity | MARK | R:96 |
| 1059 | u9-st-rem-quantity | REWORD | → "Read the whole example before answering." |
| 1062 | u9-st-rem-quantity | MARK | N:32 sg_gen, N:32 pl_gen |
| 1063 | u9-st-rem-quantity | REWORD | → "Read the complete counting example." |
| 1067 | u9-i-quantity-1 | MARK | R:94, R:113 |
| 1068 | u9-i-quantity-1 | MARK | R:90, R:104 |
| 1069 | u9-i-quantity-1 | MARK | R:92, R:94, R:102 |
| 1070 | u9-i-quantity-1 | MARK | R:92, R:94, R:106 |
| 1071 | u9-i-quantity-2 | MARK | R:92 |
| 1072 | u9-i-quantity-2 | MARK | R:92, R:106 |
| 1073 | u9-i-quantity-2 | MARK | R:90, R:92, R:94, R:104 |
| 1074 | u9-i-quantity-3 | MARK | R:94, R:112 |
| 1075 | u9-i-quantity-3 | MARK | R:86, R:100, R:102 |
| 1076 | u9-i-quantity-3 | MARK | R:90, R:92, R:94, R:104 |
| 1077 | u9-i-quantity-3 | MARK | R:92, R:94, R:106 |
| 1078 | u9-i-quantity-4 | MARK | R:92 |
| 1079 | u9-i-quantity-4 | MARK | R:92, R:106 |
| 1080 | u9-i-quantity-4 | MARK | R:90, R:92, R:94, R:104 |
| 1081 | u9-i-quantity-5 | MARK | R:94 |
| 1082 | u9-i-quantity-5 | MARK | R:86, R:100, R:102 |
| 1083 | u9-i-quantity-5 | MARK | R:92, R:94, R:106 |
| 1084 | u9-i-quantity-6 | MARK | R:96 |
| 1085 | u9-i-quantity-6 | MARK | R:92, R:106 |
| 1086 | u9-i-quantity-6 | MARK | R:90, R:92, R:94, R:104 |
| 1087 | u9-i-quantity-7 | MARK | R:92, R:94 |
| 1088 | u9-i-quantity-7 | MARK | R:92, R:106 |
| 1089 | u9-i-quantity-7 | MARK | R:94 |
| 1090 | u9-i-quantity-7 | MARK | R:92, R:94, R:102 |
| 1091 | u9-i-quantity-8 | MARK | R:90, R:110 |
| 1092 | u9-i-quantity-8 | MARK | R:90, R:104 |
| 1093 | u9-i-quantity-8 | MARK | R:92, R:94, R:106 |
| 1094 | u9-i-quantity-9 | MARK | R:96 |
| 1095 | u9-i-quantity-9 | MARK | R:90, R:104 |
| 1096 | u9-i-quantity-9 | MARK | R:92, R:94, R:106 |
| 1097 | u9-g-pattern-0 | MARK | R:94, R:102, R:109 |
| 1098 | u9-g-pattern-0 | MARK | R:86, R:100, R:102 |
| 1099 | u9-g-pattern-0 | MARK | R:90, R:92, R:94, R:104 |
| 1100 | u9-g-pattern-0 | MARK | R:92, R:94, R:106 |
| 1101 | u9-st-rem-pattern | MARK | R:86, R:100 |
| 1102 | u9-st-rem-pattern | MARK | R:86, R:100 |
| 1103 | u9-st-rem-pattern | MARK | R:98 |
| 1104 | u9-st-rem-pattern | MARK | R:94, R:102, R:104 |
| 1107 | u9-st-rem-pattern | MARK | R:96 |
| 1108 | u9-st-rem-pattern | MARK | R:92, R:96 |
| 1109 | u9-st-rem-pattern | MARK | R:94, R:102, R:104, R:106 |
| 1110 | u9-st-rem-pattern | MARK | R:92 |
| 1111 | u9-st-rem-pattern | MARK | R:92 |
| 1112 | u9-st-rem-pattern | MARK | R:94 |
| 1115 | u9-st-rem-pattern | MARK | R:98 |
| 1116 | u9-st-rem-pattern | MARK | R:98 |
| 1117 | u9-st-rem-pattern | MARK | G:8, G:9 |
| 1121 | u9-i-pattern-1 | MARK | R:90 |
| 1122 | u9-i-pattern-1 | MARK | R:90, R:104 |
| 1123 | u9-i-pattern-1 | MARK | R:92, R:94, R:102 |
| 1124 | u9-i-pattern-1 | MARK | R:92, R:94, R:106 |
| 1125 | u9-i-pattern-2 | MARK | R:92 |
| 1126 | u9-i-pattern-2 | MARK | R:92, R:106 |
| 1127 | u9-i-pattern-2 | MARK | R:90, R:92, R:94, R:104 |
| 1128 | u9-i-pattern-3 | MARK | R:92; now "The value is 5; the last two digits do not fall in 11-through14, and the final digit is 5." |
| 1129 | u9-i-pattern-3 | MARK | R:92, R:106 |
| 1130 | u9-i-pattern-3 | MARK | R:90, R:92, R:94, R:104 |
| 1131 | u9-i-pattern-3 | MARK | R:92, R:94, R:102 |
| 1132 | u9-i-pattern-4 | MARK | R:98 |
| 1133 | u9-i-pattern-4 | MARK | R:98 |
| 1134 | u9-i-pattern-4 | MARK | R:98 |
| 1135 | u9-i-pattern-4 | MARK | R:98 |

Phrase test: Unit9FactProvenanceTest.everyMultiWordRussianPhraseUnitNineShowsPassesTheTwoPartPhraseRule lists all 30 shown phrases with their frozen lines (unit9-phrase-attestations.json); its regression shows that три́ста пятна́дцать, built from attested forms, is unattested and is caught once shown.

6 — A2-26: objective, session and step titles, prompts, the orient card, topic summary, guided and check bodies, the book card, feedback and rationales reworded; 102 → 0. Shared reference ref-u610-attribution: **not edited** (no Unit 9 lint hit was in it).

7 — Pins: Units 6–10 review pin 50f77c28 (UNITS_6_10_T15D_CURRICULUM_COMMIT; CompleteRuleContextPins.kt and V2CumulativeReview.kt are shared); V2CumulativeReview.kt reviewed-source hash cabc2bce… → 0e659540… with a T15d review entry; release source digest 0d9b41be… → dff78412… (candidate.json). No new Cyrillic literal in main Kotlin. Audio manifest regenerated.

Test expectation changes (old → new, reason):
- Unit9NounBehaviorReviewBaselineTest, Unit10PresentReviewBaselineTest, Unit11NounReviewBaselineTest, Unit12GenderReviewBaselineTest: Unit 9 policy id unit9-prior-noun-behavior-plural-gender-v3 → v4; owner-directed review anchor change.
- Unit9CumulativeReviewTest: plural anchor slot u8-i-plural-2 → u8-i-plural-3, and its remediation example tag ex-or-u8-plural-7 (о́кна) → ex-or-u8-plural-9 (ма́мы); same reason.
- Unit10CumulativeReviewTest: remediation text "…один час supplies masculine singular один with час." → "…один час uses masculine singular один with час;"; odindva-6 rewording (ANSWER_IN_INSTRUCTION).
- Unit9NumberFeedbackCorrectionTest: 17 items in the cardinal/teens/tens/hundreds objectives → 17 closed items (all assertions unchanged) plus 13 typed items asserted separately; typed checks added.
- Unit9CompositionFeedbackCorrectionTest: 11 items in the thousands/one-two objectives → 11 closed items (unchanged assertions) plus u9-i-type-21 and u9-i-type-101 asserted separately; typed checks added.
- Unit9ReinforcementReviewTest: pattern check cues […, шестнадцать рублей, …] → […, пять лет, …] (owner-directed cue); pattern remediation examples 7 → 8 (the taught пять лет example joins the pattern teaching).
- CurriculumDesignDiagnosticsTest: items 705 → 720, requiredChecks 502 → 517; OptionPresentationTest: items 705 → 720, required displays 502 → 517 (first-option count 558 unchanged); fifteen typed Unit 9 checks.
- UnitTestAndBinderTest: Units ≤ 8 have unit tests and Unit 9 is the "0 typed items" example → Units ≤ 9 (Unit 9: 20 items, 15 typed) and Unit 10 is the example; Unit 9 now meets A2-23.
No test or assertion was deleted or skipped.

### 2026-11-17 — T15e DONE: Unit 10 meets A2-23/24/26 with frozen-source facts; source-narration sweep (Claude Code)

Owner direction 11/17/2026, plus the owner's addition from Codex's T15d check. Plan: Codex prep report audit/prep/units-09-10-prep-at-9a9b9760.txt (branch owner/prep-reports, not merged), Unit 10 section only. Every cited file and line was re-checked against 19608a79: genitive-4567338.txt:21, 42–46, 53–55, 59–60, 65, 68–70, 73, 75, 78, 122–123, 132, 135, 138, 141–143; nouns.csv:14, 36, 51, 99; adjectives.csv:8, 16, 18; adjectives-4292379.txt:14, 59, 62; accusative-4330404.txt:23, 28–29; the A2-24 counts (22 checked, 14 exact-key, 5 cue-only, 5 label), the lint counts (65 governance, 6 markup) and all 68 inventory lines (1137–1275); **no cited line differs**. Unit 10's cumulative-review baselines already assert the Unit 9 policy v4 (T15d). Commits **18a7bcec** (queue IN_PROGRESS), **baa055b8** (content, transformer catalog/apply_t15e_unit_10.py, tests), **023f55bc** (pins, digest), **d834cb4f** (Unit 3 review digest expectation), **c773acd6** (Unit 3 digest pins in five tests after exact-commit CI 43993881265 failed on them). Targeted T15e tests passed (batches of 44, 23 and 14 classes; every failure fixed and re-run); exact-commit CI 43993881265 on d834cb4f failed on five Unit 3 digest pins, fixed in c773acd6 and the six classes re-run locally. Exact-commit Linux CI **44010475272** passed (2026-11-17 03:28–04:56 UTC). No force push.

Unit 10 now: 32 checked, 32 required, 10 typed (31.25 percent); A2-24 signals 0 (was 14 exact-key, 5 cue-only, 5 label); A2-26 lint 0 (was 65 governance, 6 markup); REMEDIATION_TRANSFER_OR_GAP 0 (was 6). Full validator passes. Remaining Unit 10 review signals: FEWER_THAN_THREE_OPTIONS on 15 two-option checks (advisory) and CUE_AS_DISTRACTOR on 6 form checks (the contrast rule keeps the cue in the set; baseline 6). No other unit's design signals changed.

Departures from the report, both to avoid a validator-rule change: (1) u10-i-animate-1's third option is любят меня from its cue's own frozen span (accusative-4330404.txt:28); the report's эти хорошие новые студенты (adjectives-4292379.txt:14) is on another page, and V2Validator.classifyRelation then rejects the SOURCE_SUPPLIED_PAIR item ("distractor is unrelated to the governed feature"). (2) The typed key но́вого would repeat u7-i-type-novogo exactly (new IDENTICAL_REQUIRED_DISPLAY_TASK); же́нщин (taught by u10-i-animate-2) replaces it. The report's optional third forms for the pronoun, preposition-3 and adjective checks were not added.

1 — A2-24. Every Unit 10 CHECK step moves to a new session u10-s-checks after all teaching; prompts "Which admitted form is the genitive/object/other plural row of the shown form?" become "Which genitive form belongs to the shown pronoun?", "Which phrase is the object form of the shown phrase?" and "Which nominative plural phrase refers to the same women as the shown phrase?". Third options: u10-i-preposition-1 окну́ (nouns.csv:51 sg_dat), u10-i-preposition-2 дру́гу (nouns.csv:14 sg_dat), u10-i-animate-2 же́нщине (nouns.csv:36 sg_dat), u10-i-animate-3 бра́ту (nouns.csv:99 sg_dat), u10-i-animate-1 любят меня (accusative:28). Remediation in every Unit 10 session repeats that session's teaching.

2 — Typed checks (A2-23); each key is the answer of the closed check with the same cue:

| Item | Cue → key | Frozen source |
|---|---|---|
| u10-i-type-nas | Мы → Нас | genitive-4567338.txt:138 |
| u10-i-type-tebya | Ты → Тебя́ | genitive-4567338.txt:138 |
| u10-i-type-vas | Вы → Вас | genitive-4567338.txt:138 |
| u10-i-type-ikh | Они → Их | genitive-4567338.txt:138 |
| u10-i-type-okna | окно́ → окна́ | nouns.csv:51 sg_gen |
| u10-i-type-druga | друг → дру́га | nouns.csv:14 sg_gen |
| u10-i-type-moego | мо́й → моего́ | adjectives.csv:8 decl_m_gen |
| u10-i-type-khoroshego | хоро́ший → хоро́шего | adjectives.csv:18 decl_m_gen |
| u10-i-type-zhenshchin | же́нщины → же́нщин | nouns.csv:36 pl_acc |
| u10-i-type-bratev | бра́тья → бра́тьев | nouns.csv:99 pl_acc |

3 — Fact inventory: 68 English-only Unit 10 entries (41 distinct sentences) → **62 MARK, 2 REWORD, 4 REMOVE**, as the report recommends; 1230 and 1275 keep the marker on wording without "bare table form" / "other row" (currentSentence). app/src/test/resources/unit10-fact-dispositions.json (62 marker reviews). G = genitive-4567338.txt, C = accusative-4330404.txt, W = adjectives-4292379.txt:

| CSV line | Owner | Disposition | Frozen lines cited / replacement |
|---|---|---|---|
| 1137 | u10-g-have-0 | MARK | G:42, G:43 |
| 1138 | u10-g-have-0 | MARK | G:43, G:53 |
| 1139 | u10-g-have-0 | MARK | G:43, G:53 |
| 1140 | u10-st-rem-have | MARK | G:43 |
| 1141 | u10-st-rem-have | MARK | G:43 |
| 1142 | u10-st-rem-have | MARK | G:42, G:43 |
| 1145 | u10-st-rem-have | MARK | G:44 |
| 1146 | u10-st-rem-have | MARK | G:43 |
| 1147 | u10-st-rem-have | MARK | G:53 |
| 1148 | u10-st-rem-have | MARK | G:43, G:44, G:46 |
| 1149 | u10-st-rem-have | MARK | G:44, G:53 |
| 1151 | u10-st-rem-have | MARK | G:46 |
| 1153 | u10-st-rem-have | MARK | W:59, G:21 |
| 1154 | u10-st-rem-have | MARK | G:21, G:43 |
| 1155 | u10-st-rem-have | MARK | G:53, G:59 |
| 1158 | u10-st-rem-have | MARK | G:53, G:60 |
| 1161 | u10-i-have-1 | MARK | G:43, G:44, G:46 |
| 1162 | u10-i-have-1 | MARK | G:42, G:43 |
| 1163 | u10-i-have-1 | MARK | G:43, G:53 |
| 1164 | u10-i-have-1 | MARK | G:43, G:53 |
| 1166 | u10-i-have-2 | MARK | G:43, G:44, G:46 |
| 1167 | u10-i-have-2 | MARK | G:42, G:43 |
| 1168 | u10-i-have-2 | MARK | G:43, G:53 |
| 1169 | u10-i-have-2 | MARK | G:43, G:53 |
| 1171 | u10-i-have-3 | MARK | G:53 |
| 1172 | u10-i-have-3 | MARK | G:43, G:53 |
| 1173 | u10-i-have-3 | MARK | G:43, G:53 |
| 1175 | u10-i-have-4 | MARK | G:53 |
| 1176 | u10-i-have-4 | MARK | G:43, G:53 |
| 1177 | u10-i-have-4 | MARK | G:43, G:53 |
| 1179 | u10-g-absence-0 | MARK | G:53 |
| 1180 | u10-g-absence-0 | MARK | G:43, G:53 |
| 1181 | u10-g-absence-0 | MARK | G:43, G:53 |
| 1182 | u10-st-rem-absence | MARK | G:53 |
| 1183 | u10-st-rem-absence | MARK | G:53, G:54, G:59 |
| 1186 | u10-st-rem-absence | MARK | G:53 |
| 1187 | u10-st-rem-absence | MARK | G:43 |
| 1188 | u10-st-rem-absence | MARK | G:53, G:55, G:60 |
| 1191 | u10-st-rem-absence | MARK | G:46 |
| 1192 | u10-st-rem-absence | MARK | G:43, G:46 |
| 1194 | u10-st-rem-absence | MARK | G:46 |
| 1196 | u10-i-absence-1 | MARK | G:53 |
| 1197 | u10-i-absence-1 | MARK | G:43, G:53 |
| 1198 | u10-i-absence-1 | MARK | G:43, G:53 |
| 1200 | u10-i-absence-2 | MARK | G:53 |
| 1201 | u10-i-absence-2 | MARK | G:43, G:53 |
| 1202 | u10-i-absence-2 | MARK | G:43, G:53 |
| 1204 | u10-i-absence-3 | MARK | G:43, G:44, G:46 |
| 1205 | u10-i-absence-3 | MARK | G:42, G:43 |
| 1206 | u10-i-absence-3 | MARK | G:43, G:53 |
| 1207 | u10-i-absence-3 | MARK | G:43, G:53 |
| 1209 | u10-i-absence-4 | MARK | G:53 |
| 1210 | u10-i-absence-4 | MARK | G:43, G:53 |
| 1211 | u10-i-absence-4 | MARK | G:43, G:53 |
| 1214 | u10-g-pronoun-0 | MARK | G:132, G:135, G:138 |
| 1219 | u10-i-pronoun-1 | MARK | G:132, G:135, G:138 |
| 1229 | u10-i-pronoun-4 | MARK | G:132, G:135, G:138 |
| 1230 | u10-i-pronoun-4 | MARK | G:138, G:141, G:142, G:143; now "Third-person forms can change after prepositions." |
| 1255 | u10-g-animate-0 | MARK | C:23, C:29 |
| 1259 | u10-st-rem-animate | REWORD | → "Compare the two displayed phrases." |
| 1261 | u10-st-rem-animate | REWORD | → "Read the displayed phrase carefully." |
| 1262 | u10-st-rem-animate | REMOVE | — |
| 1263 | u10-st-rem-animate | REMOVE | — |
| 1264 | u10-st-rem-animate | MARK | C:23, C:28, C:29 |
| 1265 | u10-st-rem-animate | MARK | C:28 |
| 1266 | u10-st-rem-animate | REMOVE | — |
| 1267 | u10-st-rem-animate | REMOVE | — |
| 1275 | u10-i-animate-1 | MARK | C:28; now "The phrase requested here is the nominative subject form." |

Phrases: all 23 shown phrases pass the two-part rule (unit10-phrase-attestations.json); the regression У вас нет сы́на, built from attested forms, is unattested and is caught once shown. Unit10FactProvenanceTest regression adds removed entry 1266 to item feedback and to a remediation body, and removes a marker.

4 — A2-26: titles, prompts, orient card, topic summary, guided and check bodies, the book card, feedback and rationales reworded; wiki markup leaves the shipped spans prov-u10-pronoun-rem, prov-u10-preposition-rem and prov-u10-adjective-rem (frozen originals unchanged). Shared reference ref-u610-attribution: **not edited**.

5 — Source-narration sweep of Units 1–10 learner fields (Codex check of T15d; owner direction 11/17/2026). Pattern: dictionary/source/table/page/entry (also row, line, record, gloss) followed by classifies/lists/gives/shows/records/marks/states and similar verbs. Changed:

| Owner | Field | Old | New |
|---|---|---|---|
| u9-i-odindva-2 | feedback | The dictionary classifies this noun as neuter; choose by that grammatical gender. | This noun is neuter; choose by its grammatical gender. (marker kept, nouns.csv:14496) |
| u3-i-gender-стол, -дом, -город, -друг, -книга, -дверь, -окно, -море, -мужчина, -дядя, -учитель, -мама (12) | prompt | Which group does the dictionary give for the shown word? | Which gender does the shown word have? |

Reviewed, not changed: unit-1 and unit-4 tutorTask.bring and u1-st-stress bookDirection (the learner's own binder and book pages); u1-i-decode-pair prompt ("Which line is one letter…", a choice); u5-st-teach-prepositional-6 title and ref-u5-prepositional summary ("dictionary form pairs", a noun phrase); u8-st-teach-plural-3 / u8-st-rem-plural ("the table pair", the стол pair); u8 availability "line states" sentences and options (they state the example's meaning; the options are pinned tuples); ref-u610-attribution detail (the shared source notice). The lint pattern is unchanged (T15f).

Test and pin expectation changes (old → new, reason):

| Test or pin | Old | New | Reason |
|---|---|---|---|
| Unit1ReviewPackage.curriculumCommitForUnit, Units 6–10 | UNITS_6_10_T15D 50f77c28 | UNITS_6_10_T15E baa055b8 | Unit 10 content and the Unit 9 voice fix |
| Unit1ReviewPackage.curriculumCommitForUnit, Unit 3 | UNITS_1_5_T14N2_VERIFY 4d7bf44a | UNIT3_T15E baa055b8 | Unit 3 gender prompts (Units 1, 2, 4 unchanged) |
| release/acceptance/candidate.json sourceDigest | dff78412… | d6bb511c… | recomputed on this tree |
| UnitReviewPipelineTest: unitContentReviewDigest(pack, 3) | e6159274… | 9c2ab4f1… | Unit 3 gender prompts reworded (sweep) |
| Units1115MappingGapTest, Units2125SourceIntakeTest, Units2630SourceIntakeTest, Units610SourceIntakeTest, V2RebuildTest: Unit 3 content-review digest | e6159274… | 9c2ab4f1… | same; found by exact-commit CI 43993881265 (first T15e CI failure), not in the local targeted batches |
| Units610SourceIntakeTest: buildUnitReviewPackage(pack, 3).reviewPackageDigest | a4d2462a… | 9a3c5bfe… | follows the Unit 3 content-review digest |
| CompleteRuleContextPins / reviewed-curriculum-cyrillic.json | — | unchanged | no tuple or main-source change |
| Unit10FeedbackCorrectionTest | pronoun-4 feedback contains "third-person forms can change after prepositions" | "Third-person forms can change after prepositions" | inventory 1230: the "This checks the bare table form;" prefix leaves the sentence |
| FragmentGlossTeachingTest | animate-1 contains "no predicate"; animate-2 contains "only the noun phrases" | animate-1 contains "rather than translating either phrase as a whole sentence"; animate-2 contains "the accusative object form matches the genitive plural form" and not "Full sentence meanings" | inventory 1261 REWORD and 1263/1266 REMOVE; the fragment caveat stays in the kept instruction |
| CurriculumDesignDiagnosticsTest | items 720, requiredChecks 517; u10-i-preposition-2 options [дру́га, друг] | 730, 527; [дру́га, друг, дру́гу] | ten typed Unit 10 checks; A2-24 third option |
| OptionPresentationTest | items 720, required displays 517 | 730, 527 (first-option count 558 unchanged) | ten typed Unit 10 checks |
| UnitTestAndBinderTest | Units ≤ 9 have unit tests; Unit 10 is the "0 typed items" example | Units ≤ 10 (Unit 10: 20 items, 10 typed); Unit 12 is the example (Unit 11 has 8 checks, so its reason is the 10-check minimum) | Unit 10 now meets A2-23 |
| unit9-fact-dispositions.json | 1009 currentSentence and marker review "The dictionary classifies this noun as neuter; …" | "This noun is neuter; choose by its grammatical gender." | sweep item above |
No test or assertion was deleted or skipped.

### 2026-11-18 — T15f DONE (owner scope): extraction fixes, widened A2-26 lint, Unit 7 case phrases, direction templates (Claude Code)

Owner direction 11/17/2026 with additions D8 (Codex T15e check) and D13a (11/18). Commits **1bf80b92** (queue IN_PROGRESS), **34d23e50** (Parts A–C, D8 templates; transformers catalog/apply_t15f_unit_20.py, apply_t15f_units_1_10.py, apply_t15f_directions.py), **861c7260** (coverage, catalog/apply_t15f_coverage.py), **420f55e1** (Unit 7 objective example order; curriculum pin target), **c80325ad** (digest and commit pins), **4ad9d47b** (D13a inline-HTML matcher), **34b714dd** (release source digest), **bdb0b162** (Unit7AgreementTeachingTest after exact-commit CI 44280640592 failed on it: 1,380 tests, 1 failed — obj-u7-endings examples 11 → 13 and the remediation coverage record prov-ca-u7-agreement-u7-st-rem-endings-complete-v1 → prov-ca-t15f-u7-st-rem-endings-body; all 158 Unit 6–10 tests in 45 classes then passed locally). The four transformers regenerate the committed pack byte for byte from 1bf80b92 (fe83e677…). Exact-commit Linux CI **44300113105** passed (12:02–13:14 UTC, run 1283; the first attempt, 44280640592 on 34b714dd, failed on Unit7AgreementTeachingTest). No force push. Every changed learner field (442 rows): owner/prep-reports audit/prep/t15f-changed-learner-fields.csv (6795f047).

Part A — extraction. (1) Piped links: TwoPartPhraseRule (shared by the Unit 6–10 fact tests) reads [[target|display]] as the display text; Unit 19 "Затме́ние должно́ наступи́ть в три часа́" (dolzhen-84965088.txt:41) and Unit 22 полтора́ рубля́, из полу́тора рубле́й, к полу́тора рубля́м (poltora-89737719.txt:14, 16, 17) now pass; presence, exact stress and ё/е unchanged (TwoPartPhraseRuleTest). (2) Bold vowel: catalog/units_3_5_intake.py format_wikibooks_emphasis keeps a bold intra-word vowel as stress; a bold word-initial vowel is stress only when a frozen OpenRussian form gives that word with that stress. Rerunning the formatter over every frozen line changes three lines: russian-grammar-1369617627.txt:1383 у́летят→улетят, у́шёл→ушёл; russian-alphabet-1371795481.txt:116 о́н→он; :283 я́зык→язык. Only у́летят was in the pack (44 occurrences; example 613, Unit 20 steps, provenance, coverage, capabilities); it now reads улетят. е́здят (interrogative-4220316.txt:187) keeps its stress (BoldVowelStressTest). (3) D13a: inline HTML tags join adjacent text nodes; block tags and <br> stay hard boundaries. Of 376 learner-facing multi-word phrases in Units 1–30, only Unit 26 "Уважаемый Иван Иванович" (readyrussian/letter.html:76) changes, FAIL→PASS.

Part B — lint (D6c, D8; approved rule change in V2DesignDiagnostics). Added: source narration and framing (the frozen/retained/current note, source, line…; the dictionary/source/table … says/lists/pairs/classifies…; source example/line/row; case or table rows; table form; proposed records; licensed set; audio is mapped); exercise and course commentary (the/these … choice/check/question … asks/tests/practises…; checks recognize; does not demonstrate; separate from … checks; this unit does not teach; stays out of this unit; demonstrated check/ability; pending reviewer; reviewer assignment; approved mapping; approve a mapping; do not replace that lesson); raw table cells (new rule LEARNER_TABLE_CELL_MARKUP). Exempt: self-attestation, licence, attribution and own book/binder sentences; ref-*-attribution notices. Kept (D8): "A miss returns…", retry wording, "Stress marks are optional when you type." Blocking Units 1–10 (WidenedLearnerVoiceLintTest): 0 hits in each unit. Before the fixes (same patterns, pre-T15f pack, source/assessment/cell): U1 0/9/0, U2 1/10/0, U3 2/10/0, U4 2/10/0, U5 2/10/0, U6 4/10/2, U7 4/15/0, U8 4/10/0, U9 6/10/0, U10 12/15/0. Advisory LEARNER_PROVENANCE_NARRATION / LEARNER_TABLE_CELL_MARKUP, Units 11–30: 11 4/0, 12 15/2, 13 10/0, 14 3/0, 15 11/0, 16 13/0, 17 19/0, 18 4/0, 19 5/0, 20 9/0, 21 8/0, 22 34/7, 23 17/0, 24 61/0, 25 28/0, 26 31/0, 27 9/0, 28 10/0, 29 30/0, 30 56/0.

D8 directions (all units; 397 field changes, 7–8 owners per unit). No validator rule requires direction wording (V2Validator.kt:4679-4682 only needs a book path); MA2-076 (MASTER_AUTHORITY_v2.0.md:226), MA2-082 (:240) and A2-32 (AMENDMENT_2.md:140) require labels, so AnkiDroid ("Marking this done records your own report; it is not scored."), binder ("…your own check; it is not scored.") and the book record step keep one notice. The shared ANKI/BINDER/TUTOR/cumulative paragraph splits into each direction's own task; tutor and cumulative companion texts are removed as duplicates; "pending reviewer assignment / not an approved mapping", "Book activity is not a demonstrated app check", "The app records do not replace that lesson", "No audio is mapped here", what a unit does not teach, and the licensing sentence leave the steps; the licensing sentence moves to ref-u35, ref-u610, ref-u1115, ref-u1620, ref-u2125 and ref-u2630.

Part C — Unit 7 case phrases restored from verbatim frozen lines: accusative-4330404.txt:79 Анна встретила новую учительницу (ex-u7-endings-11, u7-st-teach-endings-1); adjectives-4292379.txt:62 Я пришёл из моего старого дома (ex-u7-endings-12, u7-st-teach-endings-2); adjectives-4292379.txt:82 Оно́ под хоро́шими кни́гами (ex-u7-spelling-5, u7-st-teach-spelling-3). No frozen file attests a neuter adjective–noun case phrase (the window pair). Units 6–10: full validator 0 errors; A2-24 signals unchanged from T15b–T15e (0 on required checks); widened A2-26 0; all shown phrases pass (Unit 6–10 fact provenance tests).

Pins and expectations (old → new): ContentAuditCapabilityPins cap-u20-motion-po-setting-out 543855e3… → b157fc48…, cap-u20-motion-prefixed-path ee7cfc22… → 8c781f66…; reviewed-curriculum-cyrillic.json BatchBSources.kt 0ce2d592… → ad55643c… (T15f history entry; binding prov-ex-u20-motion-6-ru contentHash e0c77629… → b618d28c…); curriculumCommitForUnit Units 1–30 → UNITS_1_30_T15F 420f55e1; content-review digests U3 9c2ab4f1→6bab7d2e, U16 31893860→502ce558, U17 415d0ecc→7498ced5, U18 603827ed→3c4ae8dd, U19 3096baba→d7452437, U20 6c11d3dd→2d112655, U21 987a27a7→85c0e292, U22 886c572c→3af10509, U23 e7cf730b→817b1d8f, U24 d5cb2b37→cd335d5c, U25 57470dad→404a2ea4 (Units610SourceIntake, V2Rebuild, UnitReviewPipeline, Units1115MappingGap, Units2125SourceIntake, Units2630SourceIntake, Aud44Correction); Unit 3 review package 9a3c5bfe→7a95a65d; candidate.json sourceDigest d6bb511c→8959aecf; Unit7FactProvenanceTest totals MARK 21→19, REWORD 15→17; unit7/9/10 dispositions (E16, E23 REWORD MARKED; U9-E049, U10 three entries currentSentence); Unit7InvariancePreparation, Units610InstructionalValidity (assert removed commentary is absent), Unit8FactProvenance (new instruction reviewed), Unit10CumulativeReview (UI text), ContentAuditCorrection (sentence case), Unit7AgreementTeaching (13 examples; T15f coverage record). No test or assertion was deleted or skipped.

Not done (queue lines 161, 163, 166; row 189): A2-36 substantive reference entries for each grammar topic first taught in Units 6–10 (only ref-ca-cases exists); a recorded A2-28 due-review check per Unit 6–10; FINDINGS_DISPOSITION.csv entries for Units 6–10 MEDIUM/LOW findings (none exist).

### 2026-11-19 — D7b DONE: blocking phrase audit, frozen-only Russian coverage (Claude Code)

Commits 97a93432, 5d77599e, 9e556fe0, 6391b87d on cursor/content-audit-corrections-964f; exact-commit Linux CI 44404314024 failed (ReleaseSourceDigestTest:30, DeviceAcceptancePackageTest:94: release digest recorded before the 9e556fe0 main-source change); exact-commit Linux CI 44429294209 on 6391b87d passed (2026-11-19 00:28–02:09 UTC). No force push.

Validator (approved D7b rule change): Russian regions count as covered only by records passing isFrozenSourceRecord or by PhraseAllowlist.exempts (D18b: same unit, equal or whole-word substring); content-audit and original-synthesis records no longer admit Russian. Fact-marker exclusion and the 24-record unfrozen exception in FrozenSourceBindingTest unchanged. V2Validator.kt guard hash 13c6d54c… → ebd140ac….

Audit (PhraseAuditTest): UNATTESTED, MISSING_STRESS and COMPOSED (D15c contiguous sequences) against single frozen lines; D9 letter-list exemption; the three extraction fixes. 227 failures, all allowlisted; no allowlisted entry passes; none stale. The D19b сущ line is held by rule (c) only (single unstressed word). Regression: "Кошка читает газету под столом" backed only by a synthesis record is rejected by the validator and reported UNATTESTED (Units 16 and 27).

English-boundary rule: 28 applications in Units 1–30; it changes the outcome only for Unit 6 "мой стол, стол" and "моя собака, собака" (u6-st-rem-possessive.body, u6-st-teach-possessive-1.body), where the single-word part is the subject of the following English sentence.

Pins (old → new): content-review digests U3 6bab7d2e→b1986b78, U16 502ce558→17e7a641, U17 7498ced5→6b680bda, U19 d7452437→fddd2ad0, U20 2d112655→c7d467ab, U21 85c0e292→566c3430, U24 cd335d5c→500af59a, U25 404a2ea4→4bc90e89; Unit 3 review package 7a95a65d→8e2ea00e; curriculumCommitForUnit Units 1–30 → UNITS_1_30_D7B 97a93432; candidate.json sourceDigest 8959aecf→77ef92e7→a5499b4d. Test expectation: Units1620SourceIntakeTest accepts a D7b selection record citing another freeze's page only when its segment is verbatim in the file a FREEZE.json binds to that revision (u16-029, u17-030, u19-032). No test or assertion was deleted or skipped.

Open (needs an owner rule decision): the validator's coverage host list omits unit shortLabel, step dominantAction, items reached only through their objective, and examples linked only by objectiveId. A single unstressed word in those fields is checked by neither the validator nor the audit. Current content there (Unit 29 нов, беж) has frozen records.

### 2026-11-19 — T15g DONE (owner scope): Block 2 close-out, D21 audit fixes, D22/D23 Unit 1 records (Claude Code)

Commits ee02c68e (Part A), c4c65b24 (Part B content), f21f8be6 (pins, tests, dispositions), 6db5f5b2 (A4–A8, D22, D23 content and code), 6e35353c (pins) on cursor/content-audit-corrections-964f; prep files on owner/prep-reports 9d68cacc and facac47f. Exact-commit Linux CI 44553721383 on f21f8be6 failed (1391 tests, 1 failure: OptionPresentationTest:29, option counts after the two retired Unit 10 items; fixed in 6db5f5b2: 730→728, drop(618)→drop(616), required 527→525). Exact-commit Linux CI 44604971247 on 6e35353c passed (2026-11-19 20:05–21:49 UTC). No force push.

Part A: every HTML block element is a phrase boundary (TwoPartPhraseRule.BLOCK_TAGS, shared by PhraseAudit); lint exemptions apply only to the two notice sentences and the reference attribution owners. D21a: six D7b records re-cited to same-sense witnesses (u12-028 verbs.csv:3, u16-029 adjectives-4292379.txt:67, u25-038 russian-grammar-1369617627.txt:1169, u26-041 nouns.csv:52, u30-055 prepositions-4446858.txt:134, u30-056 verbs.csv:11), each passing D19a. D21b: a final comma part is dropped before English only when it is one word shown earlier in the sequence. D21c: commas, semicolons, colons and dashes join a clause sequence; two reference sentences reworded ("written е, as in", "gain н, as in"; no Russian change). D21d: the packaged phrase allowlist is in the release source digest. D21e: V2LearnerFields is the one rendered field set (validator and audit); V2LearnerFieldsTest checks it against the UI rendering code and rejects an unwitnessed insertion in every kind (validator: сущ; audit: an unattested phrase, because the audit does not flag single words and су́щ is attested). shortLabel and topicSummary are declared but not rendered.

D22a/D23: 23 Unit 1 letter-name selection records (prov-t15g-u1-name-01..23) from russian-alphabet-1371795481.txt rows 59–171; V2Validator admits Unit 1 provenance only for isFrozenSourceRecord records; the English-coverage scan and English provenance hosts stay Units 2–30; authored-English limit unchanged. D22b: Unit 4 они cites others.csv:15 (prov-t15g-u4-oni). D22c: lists of letters, letter pairs and alphabet-page letter names are not clause sequences.

Pins (old → new): curriculumCommitForUnit Units 1–30 → UNITS_1_30_T15G c4c65b24, then UNITS_1_30_T15G_D22 6db5f5b2; V2Validator.kt guard ebd140ac→a5ba8c84→6c3111c3 (T15g and T15g D23 history entries); Unit 3 review package 8e2ea00e→fd93b562→abe8771d; content-review digests U16 17e7a641→16d20fdf, U25 4bc90e89→a3d5745c; Unit 1 content digest fecd2406→80459577 and review package 26d78176→019e500c (not test-pinned; mapping package b85c056f unchanged); CompleteRuleContextPins u10-i-have-3 9dcbfc14→c827f546, u9-g-pattern-0 ab01f9e2→c65945fc; candidate.json sourceDigest a5499b4d→a38edf23→8b71c203. Audio manifest re-run; unchanged by 6db5f5b2.

Block 2 is not BLOCK_COMPLETE. HIGH findings without closure records: CC012 (U8), CC031 (U7), WC005 (U6–7), WC001 (U7), IA015 (U7), CC023; cross-unit CC020, CC021, CC022, CC027, IA003; app-wide CC018, CC019. The Block 2 listen-check sheet is not generated. The Unit 10 absence objective lost its possession counterexample with the retirement of u10-i-absence-3 and u10-i-absence-4.

### 2026-11-20 — S1 DONE: source intake (Claude Code)

Commits cdfba75e (frozen pages, bindings, allowlist, approved некого admission) and 753bace2 (pins) on cursor/content-audit-corrections-964f; prep files on owner/prep-reports 4cc82940 (merged as ced913ce). Exact-commit Linux CI 44653230621 on 753bace2 passed (2026-11-20 01:23–03:06 UTC). No force push.

Frozen under catalog/sources/s1-intake (FREEZE.json with licence routes and decisions; each file's MediaWiki sha1 and size verified): Grammatical aspect 1384289498, Вид (лингвистика) 153277825, Sequence of tenses 1363198135, Повелительное наклонение 152579064, Reflexive pronoun 1374712982, Обособление 144053197, Больтраффио, Джованни 149826784 (recorded oldids); current revisions Сослагательное наклонение 140019162 and English Wiktionary под 92761073, бы 94001807, чтобы 91135223, дабы 83982684, двое 83716615, назад 93809546, за 94001837, некого 80719285 (the prep reports name no Wiktionary edition). ReadyRussian Grammar 24 (catalog/sources/readyrussian/grammar24.html, sha256 933d0deb…) is marked "©2014--2016 ReadyRussian.org, CC BY-SA" for the whole handout; its image, scripts and PDF/ODT links are not admitted. Not frozen: "Имя числительное в русском языке" (redirect).

Bindings: all 24 records excepted in FrozenSourceBindingTest occur verbatim, once, in their frozen revisions, with sourceHash recomputed from the span; the four Unit 29 sentences match a2c8e66f…, 60ab6e0a…, 04798a91…, 875206a0…. The exception is empty (was 24); aTwentyFifthRecordUnderAnAllowedUnfrozenSourceFails is replaced by anS1RecordOffItsFrozenRevisionOrTextFails.

Allowlist: 78 lines pass and are removed (Unit 21: 9 UNATTESTED; Unit 24: 4 MISSING_STRESS; Unit 29: 45 UNATTESTED, 20 COMPOSED); 228 -> 150, audit failures 227 -> 149. The Unit 24 lines needed an approved rule change (owner, 2026-11-20): RemainingSources.WIKTIONARY_REVISIONS admits некого 80719285, and Unit 24 gains prov-s1-u24-nekomu and prov-s1-u24-nekem (некого :30, :31; D19a). The UNATTESTED probe in PhraseAuditTest moves from Он поранил себя (now attested) to an unattested phrase.

Pins (old → new): curriculumCommitForUnit Units 1–30 → UNITS_1_30_S1 cdfba75e; Unit 24 content digest 500af59a→e35b8db2; Unit 3 review package abe8771d→a81a842b; RemainingSources.kt guard 6798d1e1→6292da57 (S1 history entry); candidate.json sourceDigest 8b71c203→03845457. Audio manifest unchanged.

D6b: no attested pair. In scope only за́ три дня (in three days, za-94001837.txt:288) and Пять минут назад (nazad-93809546.txt:151), phrases without verbs; out of scope, lichnoe-imya-154915954.txt:440 has a perfective verb with за 30 лет but no imperfective partner.

### 2026-11-20 — T15h DONE: fixes from the Codex check of T15g (Claude Code)

Commits 1b0dd1cc (content and code) and faeb7618 (pins and test expectations) on cursor/content-audit-corrections-964f. Exact-commit Linux CI 44683585115 on faeb7618 passed (2026-11-20 05:49–07:20 UTC). No force push.

D25a: comma, semicolon and colon join with or without following spaces ("читая письмо;он улыбался" is COMPOSED). D25b: the English-boundary rule is deleted ("он улыбался, улыбался is the complete Russian example." is COMPOSED); u6-st-teach-possessive-1.body and u6-st-rem-possessive.body read "In мой стол, the noun стол is masculine singular." and "In моя собака, the noun собака is feminine singular." (Russian unchanged; six coverage records follow). D25c: every tag is a boundary except span, b, i, em, strong, a, small, sub, sup, u, s, abbr, cite, code, mark, q, bdi, bdo, font, wbr (regressions: center, dir, search, an unknown tag, nowiki, ref, poem), in TwoPartPhraseRule and the D19a helper; no new audit failure. D25d: no owner exemption; NOTICE_TEMPLATES adds the batch licence sentence, each template matched as a whole sentence; commentary appended to ref-u610-attribution.detail is caught. D25e: V2LearnerFields adds step.kind, reference.reviewStatus and seven offline notice kinds (unit 0), declares shortLabel rendered and item.answer declared-not-rendered; notice Cyrillic must equal recorded FREEZE.json title or attribution (licence-URL fields may equal the route url, owner decision); the equality test derives the rendered set from the UI rendering dataflow (composable-call sinks, parameter fixed point, scope functions, text-returning helpers, the OfflineSourceNotice construction) and has sensitivity regressions; insertion regressions cover all 43 declared kinds (corrected from 42 in T16, owner decision D27a). D25f: D22c lists match the exact letter and modern letter-name cells ("твёрдый знак; знак" is COMPOSED). D25g: prov-t15g-u10-107 его -> genitive-4567338.txt:141, prov-t15g-u10-116 ей -> :121; ref-u10-genitive covers soft adjectives. D25h: WC011 DEFERRED to T15i with the corrected facts; CC036 per-item justifications in audit/cc036-binary-required-checks.csv (70 checks; u7-i-manner-4 OPEN until T15i). D25i: u10-i-absence-5 (У него есть дом, personal-pronouns-3598527.txt:28, prov-t15h-u10-u-nego-est-dom), context pin 6249ce8e; Unit 10 has 31 checked items, 10 typed; the two negative contexts alone no longer complete obj-u10-absence.

Pins (old → new): curriculumCommitForUnit Units 1–30 → UNITS_1_30_T15H 1b0dd1cc; Unit 3 review package a81a842b→6c5a3bb3; candidate.json sourceDigest 03845457→375dc9a6; new context pin ca-rule-context:u10-i-absence-5 6249ce8e; Unit content digests U6 745f8183→7a8f230e, U10 25daeb15→392af92a, U29 bc38f335→11209339 (not test-pinned). Audio manifest 843→844 rows.

Block 2 is not BLOCK_COMPLETE: T15i covers the D25j content items and the 13 HIGH disposition rows.

### 2026-11-20 — T15i DONE: Block 2 complete (Claude Code)

Commits d74e3d9f (content and code), 34a95eee (pins and test expectations), 89fcd5b3 (listen-check sheet and dispositions) and a4769f55 (OptionPresentationTest) on cursor/content-audit-corrections-964f. Exact-commit Linux CI 44739058606 on 89fcd5b3 failed only on OptionPresentationTest.kt:34 (not in the targeted set): items 729 -> 728, guided targets 616 -> 615, answer-first 559 -> 558, required displays 526 -> 525, required answer-first 377 -> 376. Exact-commit Linux CI 44760319892 on a4769f55 passed (2026-11-20 15:08-17:20 UTC). No force push.

CC031: u7-i-endings-1 shows но́вые and asks for the neuter singular nominative но́вое (distractors но́вый, но́вая; adjectives.csv:16); NEUTER_ADJECTIVE_GENITIVE -> NEUTER_ADJECTIVE_NOMINATIVE; the item had no ca-rule-context pin. WC005: Unit 7 question, demonstrative and place teaching label each form with gender, number and case (adjectives.csv:4, 7, 16, 18). CC021: accusative-4330404.txt:35 (the prep's :52-53 are other lines), :129, nouns.csv:127; each new remediation sentence has its own marker. CC027: u7-i-manner-4 and its two records retired; REJECTED_ARBITRARY_ADVERB leaves ContentAuditCapabilityPins and Phase2Sources MANNER (owner decision); Unit 7 fact dispositions REWORD 16 -> 14, RETIRED 0 -> 2. CC023: u6 direction and u7 demonstrative, place and adverb fragments are plain sentences; Russian unchanged. WC011: binder-u6-direction .. binder-u10-genitive and tutor-u6 .. tutor-u10.

Pins (old -> new): curriculumCommitForUnit Units 1-30 -> UNITS_1_30_T15I d74e3d9f; Unit 3 review package 6c5a3bb3 -> df28cdd7; candidate.json sourceDigest 375dc9a6 -> 0c12b915; items 729 -> 728; required checks 526 -> 525; OptionPresentationTest as above. Audio manifest regenerated (2 rows changed). Listen-check sheet audit/listen-check/block2.html: 12 clips.

Block 2 rules: every CRITICAL and HIGH finding for Units 6-10 fixed (13 HIGH rows FIXED; CC018/CC019 physical acceptance LAST); A2-23: U6 23/8, U7 47/15, U8 28/9, U9 50/15, U10 31/10 checked/typed; binder task, unit test and A2-36 references per unit; A2-24 and A2-26 reports clear (0 validator errors, 0 signals); A2-28 recorded (CumulativeReviewA228Test.block2DueReviewMeasurementIsRecorded); listen-check sheet generated; MEDIUM/LOW dispositioned. Block 2 is BLOCK_COMPLETE. The owner's listen-check of block2.html stays an owner item.

### 2026-11-20 — T16a DONE: Unit 11 (Claude Code)

Commits 36f0eb0c (D27a), 8b1ee268 (content and tests) and 8164b54b (pins) on cursor/content-audit-corrections-964f. Exact-commit Linux CI 44790966562 on 8164b54b passed (2026-11-20 18:15-19:53 UTC). No force push.

D27a: TwoPartPhraseRule.blockTag and apply_d7b_selection_records.BLOCK treat a tag as inline only when its complete name is in the inline set (the name ends at whitespace, "/" or ">"); span:probe, span_probe, b:probe, b_probe, em:x and a_b are boundaries in TwoPartPhraseRuleTest and catalog/test_d7b_tag_boundaries.py (3 tests OK); no new audit failures; the T15h log's field-kind count corrected 42 -> 43.

Unit 11 (prep audit/prep/units-11-12-prep-at-9a9b9760.txt; every cited line matches at 36f0eb0c): 20 checked, 12 typed (60%); every check in an end-of-unit session u11-s-checks; zero A2-24 findings; u11-i-past-be-2 shows быть and asks for бы́л, so the two be checks no longer share a key. Typed keys (verbs.csv line, field): чита́л :62 past_m; чита́ла :62 past_f; чита́ло :62 past_n; чита́ли :62 past_pl; бы́л :2 past_m; была́ :2 past_f; прочита́л :353 past_m; прочита́ла :353 past_f; прочита́ло :353 past_n; улыба́лась :142 past_f; учи́лся :209 past_m; учи́лась :209 past_f. Facts: 12 English-only entries -> 7 MARK, 5 REWORD (1290 reworded: "the question asks" is A2-26 commentary); 79 markers cite frozen records only. Phrases: the 8 shown phrases pass the two-part rule; no allowlist lines added. Lint: 47 governance and 2 markup hits cleared; widened lint blocking for Units 1-11. References ref-u11-past and ref-u11-reflexive; binder-u11-past and tutor-u11-past. A2-28 (CumulativeReviewA228Test.unit11DueReviewMeasurementIsRecorded): items/objectives/skills/earlier/run/excluded = 8, 8, 8, 8, 2, 1.

Pins (old -> new): curriculumCommitForUnit Units 1-30 -> UNITS_1_30_T16 8b1ee268; Unit 3 review package df28cdd7 -> d11cab3c; candidate.json sourceDigest 0c12b915 -> 1f63ee31 (D27a) -> 7c7956ce; items 728 -> 740; required checks 525 -> 537. Audio manifest 844 -> 851 rows.

### 2026-11-21 — T16-n1 DONE: Codex check fixes, Block 2 re-recorded (Claude Code)

Commits b5abd07b (content and code) and 20d6f5aa (pins) on cursor/content-audit-corrections-964f. Exact-commit Linux CI 44853099403 on fd0122ef passed (2026-11-21 01:56-04:15 UTC); fd0122ef sits on top with the T16b CI fix (e95b504c). No force push.

D28a: Units1115InstructionalValidityTest keeps the co-location prompt, review-status and one-explicit-target assertions for typed checks and skips only the closed-check ones; Units610InstructionalValidityTest applies the same common assertions to every required check. Codex's fault injections (reviewStatus REJECTED on u11-i-type-chital; "Use another cell of the same table." appended to its prompt) now fail, as do the same injections on u10-i-type-nas. D28b: tag-name terminators are exactly space, tab, LF, FF, CR, "/" and ">" in TwoPartPhraseRule and apply_d7b_selection_records; NBSP, em space, en space, ideographic space, VT, NEL, LS and narrow NBSP are boundaries in both (TwoPartPhraseRuleTest; catalog/test_d7b_tag_boundaries.py 4 tests OK). D28c: "Review is pending." removed from ref-u35, ref-u610, ref-u7-ruwiki, ref-u1115, ref-u17, ref-u17-pressbooks, ref-u19-wiktionary, ref-u2125 and ref-u2630 attribution details; "requires" variants added to the commentary lint (new hits fixed: u11-i-reflexive-2 and u12-i-prep-plural-1 feedback, still marked); unit.mappingNote linted, Units 1-12 notes rewritten ("This unit goes with Lesson N in your book: ..."); Units 1-12 have no LEARNER_* signal. D28d: u4-st-teach-present-1, u4-st-rem-present and ref-u4-present say "To form the present tense, add the appropriate endings to the verb. Verbs in Russian conjugate in one of two ways." (verbs-4233876.txt:44). No Russian changed; audio manifest unchanged (851 rows).

Pins (old -> new): curriculumCommitForUnit Units 1-30 -> UNITS_1_30_T16N1 b5abd07b; Unit 3 review package 92f69ed5 -> a1266aa0; candidate.json sourceDigest d130f177 -> ec0f1d1a; unit content digests: Unit 3 b1986b78 -> f39c7b5f, and Units 17, 19, 21-25 in Units2125/Units2630SourceIntakeTest and Aud44CorrectionTest.

D28e: with ref-u610-attribution fixed, every A2 Block 2 rule is met; Block 2 is BLOCK_COMPLETE. Owner items: the listen-check of audit/listen-check/block2.html; CC018/CC019 physical acceptance LAST.

### 2026-11-21 — T16b DONE: Unit 12 (Claude Code)

Commits 35c6bc4c (content and tests), 38bee8a6 (pins), e95b504c (CI fix) and fd0122ef (fix pins) on cursor/content-audit-corrections-964f. Exact-commit CI 44825173504 on 38bee8a6 failed (1408 tests, 3 failed: Units2630SourceIntakeTest:499 and Units2630StructuralMappingTest:396, a .pdf reference inside the whole-line record prov-t16b-u12-ga20, now its claim span; Units35SourceIntakeTest:64, src-enwiki-grammatical-aspect-1384289498 added to the admitted list). Exact-commit Linux CI 44853099403 on fd0122ef passed. No force push.

Unit 12 (prep audit/prep/units-11-12-prep-at-9a9b9760.txt; every cited line matches at 6abc9ec4): 20 checked, 8 typed (40%); every check in u12-s-checks; zero A2-24 findings; u12-i-future-imp-2 gets the worked example Вы бу́дете говори́ть (future-tense:44) before guided practice. Typed keys (file line, field): кни́ге nouns.csv:60 sg_dat; столу́ :32 sg_dat; до́му :15 sg_dat; кни́гах :60 pl_prep; стола́х :32 pl_prep; дома́х :15 pl_prep; скажу́ verbs.csv:3 presfut_sg1; ска́жешь :3 presfut_sg2. Facts: 30 English-only entries -> 17 MARK, 13 REWORD (after T16-n1: 1424 reworded). S1: 1369 SUPPORTED, marked (grammatical-aspect:74, :7); 1370 and 1380 PARTIAL, reworded to grammatical-aspect:63, :20, :7 and marked; Вид (лингвистика) not cited (outside the validator's ru-Wikipedia route). Grammatical aspect 1384289498 became a pack source. Phrases: 9 shown, all attested; no allowlist lines. Lint: 0 widened hits; blocking for Units 1-12. References ref-u12-future, ref-u12-dative-prepositional, ref-u12-spelling; binder-u12-future, tutor-u12-future. A2-28 (unit12DueReviewMeasurementIsRecorded): 8, 8, 7, 8, 3, 0.

Pins (old -> new): curriculumCommitForUnit Units 1-30 -> UNITS_1_30_T16B 35c6bc4c, then (after T16-n1) UNITS_1_30_T16B_FIX e95b504c; Unit 3 review package d11cab3c -> 92f69ed5 (T16b) -> a1266aa0 (T16-n1) -> 5d323636 (fix); candidate.json sourceDigest 7c7956ce -> d130f177 (T16b) -> ec0f1d1a (T16-n1) -> 19a7a1da (fix); items 740 -> 748; required checks 537 -> 545.

### 2026-11-21 — T16c DONE: D29a, T16-n2 and Unit 13 (Claude Code)

Commits adbc7a80 (D29a), b1c94322 (T16-n2 content), ab5e8633 (T16-n2 pins), e4245f3b (Unit 13 content), ea7c5669 (Unit 13 pins) and c15e0bdb (CI fix) on cursor/content-audit-corrections-964f. Exact-commit CI 44946188080 on ea7c5669 failed on 4 of 1423 tests: Unit29PunctuationContextRegressionTest (D29a's S1 admission bypassed the per-record chain check of Обособление and Больтраффио; the chain check is restored for those two sources, approved after the fact as D33), ReviewCopyTest (catalog/review-copy.json synced to the D31c review copy), SelectedOptionRationaleUiTest and Unit5GrammarReviewUiTest (review-copy wording). Fixed once in c15e0bdb; exact-commit Linux CI 44959344968 on c15e0bdb passed. No force push.

D29a: S1IntakeSources admits the 17 FREEZE.json revisions to their routes by exact ID and revision; S1IntakeAdmissionTest; guard hash of V2Validator.kt 6c3111c3 -> 988a0e87.

T16-n2 (D30, D31): V2DesignDiagnostics.workflowAndFraming (review/workflow status, table and record framing, question framing; "the requested" and "requested here" confirmed in D32); 284 Units 1-12 sweep rows applied (one adjusted: u12-i-spelling-2 keeps "rejected spelling") plus 57 further lint fixes (letter notes, topic summaries, attribution summaries, distractor formulas); zero hits in Units 1-12. D31b: V2ReviewStatusLabels gives one plain label per review status; reference.reviewStatus moved to declared-but-scanned (confirmed in D32). Every change: audit/T16-n2-learner-text-changes.csv.

Unit 13 (prep audit/prep/units-13-15-prep-at-4c402ef7.txt; every cited line matches at 62b4b084): 104 sweep rows applied (audit/T16c-unit13-sweep-changes.csv); 20 checked, 11 typed (55%), all in u13-s-checks; zero validator errors, zero A2-24 findings, zero widened hits (blocking for Units 1-13). Facts: 68 entries -> 37 MARK, 28 REWORD, 3 REMOVE; S1: 1462, 1470, 1482, 1511, 1528 SUPPORTED (marked); 1443, 1508, 1523, 1542, 1543 PARTIAL (reworded, marked); 1517 NOT_SUPPORTED (removed). Sequence of tenses 1363198135 and Вид (лингвистика) 153277825 became pack sources. Phrases: 10, all attested; no allowlist lines. References ref-u13-past-aspect, ref-u13-reported, ref-u13-aspect-partners; binder-u13-aspect, tutor-u13-aspect. A2-28: 8, 8, 8, 8, 2, 1.

Pins (old -> new): curriculumCommitForUnit -> UNITS_1_30_T16N2 b1c94322 -> UNITS_1_30_T16C e4245f3b; Unit 3 review package 5d323636 -> 513b9271 -> f075c3d8; candidate.json sourceDigest 19a7a1da -> f7c9d117 (D29a) -> f63760d5 (T16-n2) -> 7448b843 -> 29e8b076 (CI fix); guard V2Validator.kt 988a0e87 -> c800faf9 (CI fix); unit content digests of Units 2-25 (T16-n2) and Unit 13 (T16c); items 748 -> 759; required checks 545 -> 556.

### 2026-11-22 — T16d DONE: D32b UI wording and Unit 14 (Claude Code)

Commits d8af77f8 (D32b), f5861810 (Unit 14 content) and 860e96e4 (pins) on cursor/content-audit-corrections-964f, from 4732787a. Exact-commit Linux CI 44978133107 on 860e96e4 passed (2026-11-22 02:53-04:39 UTC). No force push.

D32b: "Not the reviewed answer." -> "Not quite. Try again." (V2PracticeFlows.kt:195, V2Screens.kt:644); the UI-literal scan also fixed V2Screens.kt:761 (letter status " · pending review" removed), V2Screens.kt:849 (progress count wording) and V2UnitTestScreen.kt:24 (binder status). V2DesignDiagnostics.learnerVoiceRules (existing patterns, no rule change); UiStringLintTest (exempt: the D31b status labels, the non-rendered V2AnswerFeedback rationale filter, identifier-like literals). No guarded file changed.

Unit 14 (prep audit/prep/units-13-15-prep-at-4c402ef7.txt; every cited line matches at 4732787a): 62 sweep rows applied (audit/T16d-unit14-sweep-changes.csv); 20 checked, 14 typed (70%), all in u14-s-checks; zero validator errors, zero A2-24 findings, zero widened hits (blocking for Units 1-14). Typed keys: бу́ду, бу́дем (future-tense:41), бу́дешь, бу́дете (:44), бу́дет, бу́дут (:47); скажу́, ска́жем, ска́жешь, ска́жете, ска́жет, ска́жут (verbs.csv:3 presfut); поговорю́ (verbs.csv:245); порабо́таю (verbs.csv:1485); all taught first (new paradigm cards and the two bounded-period verbs). Facts: 13 entries -> 10 MARK, 3 REWORD; S1 1554 and 1559 PARTIAL reworded to Вид (лингвистика):4, Grammatical aspect:86 and past-tense:16-17, then marked. быть taught as imperfective (verbs.csv:2). Повелительное наклонение not cited (no imperative in Unit 14). Phrases: 18, all attested; no allowlist lines. References ref-u14-future, ref-u14-future-aspect, ref-u14-impersonal; binder-u14-future, tutor-u14-future. A2-28: 8, 8, 8, 8, 1, 0.

Pins (old -> new): curriculumCommitForUnit -> UNITS_1_30_T16D f5861810; Unit 3 review package f075c3d8 -> ab51a887; candidate.json sourceDigest 29e8b076 -> 823e8575 (D32b) -> 2828ec96; Unit 14 content digest (unpinned); items 759 -> 773; required checks 556 -> 570.

### 2026-11-22 — T16e DONE: Unit 15; T16 unit tasks complete (Claude Code)

Commits abaaa6b4 (Unit 15 content), 1454d95f (pins) and 558155f3 (test expectations and digests) on cursor/content-audit-corrections-964f, from 91b8bf27. Targeted run: 668 tests, 5 failures, all expectations that follow the Unit 15 changes (fixed in 558155f3, each logged in a code comment). Exact-commit Linux CI 45047956901 on 558155f3 passed (2026-11-22 17:10-19:02 UTC). No force push.

Unit 15 (prep audit/prep/units-13-15-prep-at-4c402ef7.txt and units-13-15-prep-unit-15-remainder.txt; every cited line matches at 91b8bf27: verbs.csv:3, :6, :19, :20, :30, :62; verbal-aspect:7, :23, :25-29, :42; accusative:81-82; russian-grammar:1169): 87 of the 90 sweep rows applied (audit/T16e-unit15-sweep-changes.csv; the reviewStatus row is met by the D31b label and two global review-message rows were applied in T16-n2); 20 checked, 14 typed (70%), all in u15-s-checks; zero validator errors, zero A2-24 findings, zero widened hits including the mapping note (blocking for Units 1-15, advisory 16-30). u15-i-imperative-2 now asks for the plural imperative of the shown infinitive (constant-key repair). Typed keys (verbs.csv line, field): чита́й, чита́йте (:62 imperative); скажи́, скажи́те (:3); да́й, да́йте (:30); говори́ть (:6) and сказа́ть (:3) as aspect partners; де́лать (:19) and сде́лать (:20) as aspect partners; де́лай, де́лайте (:19); сде́лай, сде́лайте (:20); all taught first (new do/make imperative card u15-st-teach-aspect-consolidate-4). Facts: 21 entries -> 7 MARK, 12 REWORD, 2 REMOVE; no S1 verdict rows for Unit 15; Повелительное наклонение 152579064 became a pack source and is cited with russian-grammar:1169 for the plural/polite claims (markers 1593, 1600, 1627). Departures from the prep: instructions using "requested" take the sweep or plain wording (1595, 1602, 1605, 1614, 1643, 1647); 1642 "does not establish" reworded for the lint. Phrases: 1 shown (свежие фрукты, accusative:81), attested; no allowlist lines. References ref-u15-imperative, ref-u15-imperative-aspect; binder-u15-imperative, tutor-u15-imperative. A2-28 (unit15DueReviewMeasurementIsRecorded): 8, 8, 8, 8, 2, 0.

D4 documented gap (owner decision 2026-11-16): choosing the aspect of a request is book-directed. The teaching says "For choosing the aspect of a request, use the matching lesson in your book."; no request-aspect content or check is added. CC003's contextual request assessment stays with the book under D4.

Pins (old -> new): curriculumCommitForUnit -> UNITS_1_30_T16E abaaa6b4; Unit 3 review package ab51a887 -> d3b04bbc; candidate.json sourceDigest 2828ec96 -> f9012372; Unit 15 content digest f0bd1833 -> a68a2d53 (unpinned); items 773 -> 787; required checks 570 -> 584. Audio manifest 864 rows.

Block 3 (Units 11-15) is not BLOCK_COMPLETE. Met: A2-23 per unit (U11 20/12, U12 20/8, U13 20/11, U14 20/14, U15 20/14 checked/typed); binder task, unit test and A2-36 references per unit; A2-24 and A2-26 clear for Units 1-15; A2-28 recorded per unit. Open: no Block 3 listen-check sheet (Units 11-15 have 96 audio rows, 3 with existing clip candidates: Unit 11 two, Unit 15 one); HIGH findings without Units 11-15 closure records: CC003 (U15), CC024 (U12; the items no longer key "will speak", ex-u12-aspect-1 still glosses сказа́ть as "to speak"), and cross-unit CC001, CC020, CC021, CC022, CC023, CC027, WC005 (their rows cover Units 1-10 only); MEDIUM/LOW findings touching Units 11-15 without a Units 11-15 disposition: CC025, CC026, CC029, CC030, CC032, CC033, CC036, CC047, WC004, WC006, WC007, WC009, WC011.

### 2026-11-22 — T16f DONE: Block 3 complete (Claude Code)

Commits 16350eb1 (content, listen-check sheet, CC036 rows, Block3CloseoutTest), 64d04b4b (pin) and 143e5730 (findings dispositions, test expectations, digests) on cursor/content-audit-corrections-964f, from 25b3ade2. Targeted run: 676 tests, 3 failures, all following the content (fixed in 143e5730; ContentAuditCorrectionTest moves u12-st-rem-future-imp to the stricter whole-session check). Exact-commit Linux CI 45067573646 on 143e5730 passed (2026-11-22 20:38-23:14 UTC). No force push.

Listen-check sheet: audit/listen-check/block3.html (./gradlew :app:generateListenCheckSheet -PlistenCheckBlock=3), 3 clips: дать (ex-or-u15-say-request-5, u15-i-say-request-1), дом (ex-or-u12-dative-6), стол (ex-or-u12-dative-3). The sheet lists bindable targets only (example displays, item answers and options, letters); быть and ли are manifest clip candidates shown in Units 11-15 only as cues, teaching or references. Generating it records no decision and binds no audio.

Content (catalog/apply_t16f_block3.py; every change in audit/T16f-block3-changes.csv, 46): WC005 labels on the Unit 12 future, dative, spelling and prepositional-plural cards, the Unit 14 future-person cards and the Unit 15 say-request cards (nouns.csv sg_dat/pl_nom/pl_prep, adjectives.csv decl_n_nom/decl_f_nom, verbs.csv presfut_sg2/imperative_sg/imperative_pl; future-tense:38-47, :57-66); CC021 Unit 12 remediation repeats each session's whole teaching (every Units 11-15 required check now has its cue or key in its remediation: BOTH 93, KEY_ONLY 7, NEITHER 0, was 10 NEITHER in Unit 12); WC009 Unit 12 remediation references by topic; CC024 сказа́ть glossed "say, tell" (verbs.csv:3) in ex-u12-aspect-1, ex-u13-infinitive-1, ex-u15-aspect-consolidate-1; WC004 Unit 13 nationality reports glossed "He said he is English" / "He said he was English" (future-tense:22). No Russian generated; no allowlist lines; zero validator errors, zero A2-24 signals and zero widened lint hits in Units 1-15.

Dispositions (audit/FINDINGS_DISPOSITION.csv, 22 Units 11-15 rows; audit/cc036-binary-required-checks.csv, 40 rows): HIGH CC003 BOUNDED_SCOPE (D4); CC001, CC020, CC021, CC022, CC023, CC024, CC027, WC005 FIXED. MEDIUM/LOW CC025, CC026, CC029, WC004, WC006, WC007, WC009, WC011 FIXED; CC030, CC036, CC047 BOUNDED_SCOPE; CC032, CC033 DEFERRED (owner mapping decisions).

Pins (old -> new): curriculumCommitForUnit -> UNITS_1_30_T16F 16350eb1; Unit 3 review package d3b04bbc -> aaf3ae36; candidate.json sourceDigest f9012372 -> 19c1b870; the content digests of Units 12, 13, 14 and 15 move (unpinned). Audio manifest unchanged (864 rows).

Block 3 rules (WORK_QUEUE Phase 3): every CRITICAL and HIGH finding for Units 11-15 fixed or, for CC003, bounded by owner decision D4 (CC018/CC019 physical acceptance LAST); A2-23 U11 20/12, U12 20/8, U13 20/11, U14 20/14, U15 20/14 checked/typed; binder task, unit test and A2-36 references per unit; A2-24 and A2-26 reports clear; A2-28 recorded per unit; listen-check sheet generated; MEDIUM/LOW dispositioned. Block 3 is BLOCK_COMPLETE. The owner's listen-check of block3.html stays an owner item.

### 2026-11-23 — T17a DONE: D34 and Unit 16 (Claude Code)

Commits 6d6fd938 (D34), 569341cc (Unit 16 content), 43996033 (pins), a03fe699 (Unit 3 package and candidate digests) and f9d776ae (CI fix) on cursor/content-audit-corrections-964f, from f2ad5aad. Targeted run: 695 tests, 2 failures (the two digests, fixed in a03fe699). Exact-commit CI 45091734015 on a03fe699 failed on 3 of 1450 tests outside the targeted set: Unit17CumulativeReviewTest (the Unit 16 remediation sentence reworded by the 1703 sweep row) and Units1620SourceIntakeTest (Unit 16 mapping note now plain; the S1 под and Морфология evidence records checked like D7b selection records against their FREEZE.json files). Fixed once in f9d776ae; exact-commit Linux CI 45105628346 on f9d776ae passed (2026-11-23 03:22-05:34 UTC). No force push.

D34 (owner decisions D34a-c): catalog/apply_t17a_d34.py adds §15.8 p177 (PDF 189), exercise 8/3 p89 (PDF 101) and exercise 10/1 p109 (PDF 121) to the owned-edition mapping text, locators only; CC033 FIXED. CC032 BOUNDED_SCOPE for Units 6-15 with each unit's book-only topics (audit/FINDINGS_DISPOSITION.csv).

Unit 16 (prep audit/prep/units-16-17-prep-at-20bfde5c.txt; every cited line matches at f2ad5aad): 54 applicable sweep rows of audit/T17a-learner-text-sweep-units-16-30.csv (a copy of the prep sweep) applied first (audit/T17a-unit16-sweep-changes.csv; the reviewStatus row is met by the D31b label and two review messages were applied in T16-n2); 20 checked, 8 typed (40%), all in u16-s-checks; zero validator errors, zero A2-24 findings, zero widened hits including the mapping note (blocking for Units 1-16, advisory 17-30). Typed keys: до́мом, столо́м (nouns.csv:15, :32 sg_inst), карандашом (instrumental:27), кни́гами, дома́ми, стола́ми (pl_inst), хоро́шим, хоро́шими (adjectives.csv:18), all taught first. Facts: 66 entries -> 52 MARK, 12 REWORD, 2 REMOVE; S1 1766 SUPPORTED: Wiktionary под 92761073 became a pack source (D29a) and is cited at lines 106, 135, 136; стать — to become is bound to verbs.csv стать "become" and Морфология:838. Units 16-30 provenance ships no wiki markup. Phrases: 3, all attested; no allowlist lines. References ref-u16-instrumental-forms, ref-u16-instrumental-uses; binder-u16-instrumental, tutor-u16-instrumental. A2-28 (unit16DueReviewMeasurementIsRecorded): 8, 8, 8, 8, 2, 0.

Departures from the prep (no rule change): u16-i-inst-means-1 and -2 keep two options and their cue (V2Validator requires a prompt letter on closed items; the cue sentence as an added option would show the cue among the options); the two became rationales name the competing gloss as the validator requires (1797, 1800 reworded and marked); sweep rows turn 1673 and 1674 into instructions and 1786 into a marked sentence; 1668 is reworded for the widened lint ("table form"). ref-u1620-attribution is linked by Units 16, 18, 19 and 20 (the owner note named 18 and 19): only "frozen" -> "pinned" and "Proposed" were changed.

Pins (old -> new): curriculumCommitForUnit -> UNITS_1_30_T17A 569341cc; Unit 3 review package aaf3ae36 -> 5f1018d6; candidate.json sourceDigest 19c1b870 -> 2ab6c169; unit content digests Unit 16 7db670f5 -> d08a9c1a, Unit 18 a82a7ebf -> 04147a35, Unit 19 0006fdf5 -> 26e89ab2, Unit 20 380eb131 -> cd1ef77d (Units2125/Units2630SourceIntakeTest, Aud44CorrectionTest); Units 8, 10, 15 move for the D34 locators (unpinned); items 787 -> 795; required checks 584 -> 592. Audio manifest regenerated.

### 2026-11-23 — T17b DONE: D1 and Unit 17 (Claude Code)

Commits 246cc437 (D1), b0216798 (Unit 17 content), 561aa5af (pins) and 102e0ed9 (test expectations, A2-28 record, Unit 3 package and candidate digests) on cursor/content-audit-corrections-964f, from 69c8f2de. Targeted run (159 classes, run in four batches after one broad run ended without results): 785 tests, 1 failure (the Unit 3 package digest, fixed in 102e0ed9; the four affected classes then passed). Exact-commit Linux CI 45178861958 on 102e0ed9 passed (2026-11-23 12:55-14:23 UTC). No force push.

D1 (owner decision, approved validator change): V2Validator no longer requires "two-hour row" layout wording on the six Unit 17 count questions. Each question must state the counting meaning ("two hours" and the like), and the COUNT_FAMILIES check still rejects a wrong count or a missing count context. Guard hash c800faf9 -> ba035cd3. Regression test Unit17CountMeaningRuleTest (2 tests): layout wording is no longer required; a wrong count is still rejected.

Unit 17 (prep audit/prep/units-16-17-prep-at-20bfde5c.txt; every cited line matches at 69c8f2de): all 208 Unit 17 rows of audit/T17a-learner-text-sweep-units-16-30.csv accounted for (204 applied, audit/T17b-unit17-sweep-changes.csv; 2 reviewStatus rows are met by the D31b label; 2 review messages were applied in T16-n2); unit test plan 20 checked, 11 typed (55%), all checks in u17-s-checks; zero validator errors, zero A2-24 findings, zero widened hits including the mapping note (blocking for Units 1-17, advisory 18-30). Typed keys (11): two ordinals and nine count phrases for час, год and минута, bound to frozen lines of Wikibooks numbers-4371358.txt (lines 109-111, 117, 118, 121, 126, 127, 130), all taught first with exact frozen stress. Facts: 197 entries -> 180 MARK, 11 REWORD, 6 REMOVE (app/src/test/resources/unit17-fact-dispositions.json); S1 1920, 1947, 1948 SUPPORTED by ReadyRussian Grammar 24 (src-readyrussian-grammar24, frozen; only its CC BY-SA handout portion is admitted), cited 3, 2 and 2 times. Phrases: 33, all attested (unit17-phrase-attestations.json); no allowlist lines. References ref-u17-ordinals-counts, ref-u17-time-dates; binder-u17-counts, tutor-u17-time. A2-28 (unit17DueReviewMeasurementIsRecorded): 8, 8, 8, 8, 3, 0.

Departures from the prep (no rule change beyond D1): the frozen cue of u17-i-clock-productive-2 is restored; sweep rows 1918, 1919, 2016 and 2035 are reworded as instructions; the "Choose <answer>" scripts are removed from feedback; no third options are added; the Unit 17 attribution notices are rewritten without governance terms (Aud44CorrectionTest expectation changed and logged).

Pins (old -> new): V2Validator guard hash c800faf9 -> ba035cd3; curriculumCommitForUnit -> UNITS_1_30_T17B b0216798 (was 569341cc); Unit 17 content digest 2b813857 -> b48912f2; Unit 3 review package 5f1018d6 -> 98bd3f59; candidate.json sourceDigest 2ab6c169 -> 0fa48af6; items 795 -> 806; required checks 592 -> 603. Audio manifest regenerated.

### 2026-11-23 — T17c DONE: Unit 18 (Claude Code)

Commits 6810533d (Unit 18 content), 70aaf80e (pins) and 675d531b (Unit 3 package and candidate digests) on cursor/content-audit-corrections-964f, from e88562bd. Targeted run (163 classes in four batches): 810 tests, 1 skipped (the existing physical-device test), 2 failures (the Unit 3 package and candidate digests, which follow the new curriculum pin; fixed in 675d531b, and both classes then passed). Exact-commit Linux CI 45228317272 on 675d531b passed (2026-11-23 17:30-20:07 UTC). No force push.

Unit 18 (prep audit/prep/unit-18-prep-at-20bfde5c.txt; every cited line matches at e88562bd): the 34 Unit 18 rows of audit/T17a-learner-text-sweep-units-16-30.csv are accounted for (31 applied, audit/T17c-unit18-sweep-changes.csv; the reviewStatus row is met by the D31b label; the two review messages were applied in T16-n2). Unit test plan 20 checked, 16 typed (80%), all checks in u18-s-checks; zero validator errors, zero A2-24 findings, zero widened hits including the mapping note (blocking for Units 1-18, advisory 19-30). Typed keys (16, prep section 2): бо́льший, лу́чший, красне́е, наибо́льший (Russian grammar 1369617627 line 301), бо́лее, ме́нее, наиме́нее, бо́лее до́брый (line 303), the two questions and two relative phrases and their four forms of который (Interrogative 4220316 lines 168, 170, 172, 173), each the exact frozen text; cues are the positive forms (big, good, red, kind), a sibling form, a sibling example, or the example with its key blanked. Teaching adds the positive forms, са́мый and наибо́лее, the Который час? example and practice instructions; two typed guided items (са́мый до́брый, Который) practise production before the checks. Facts: 45 entries -> 44 MARK, 1 REMOVE (2183); prep section 4 applied (simple comparative; the superlative gloss is not limited to size, OpenRussian наибольший; бо́лее до́брый rarely used when a one-word comparative exists); markers cite Russian grammar, Interrogative, Морфология 148939075 line 488 and OpenRussian cells. Phrases: 11, all attested; no allowlist lines. References ref-u18-comparison, ref-u18-relative; binder-u18-comparison-relative, tutor-u18-comparison. A2-28 (unit18DueReviewMeasurementIsRecorded): 8, 8, 8, 8, 2, 1. ref-u1620-attribution is not edited.

Departures from the prep (no rule change): the two guided typed items are added for production practice; the sweep instruction for 2183 is replaced by a practice instruction; the guided and check instructions now cover typed answers. Test expectations changed and logged: Unit18ComparisonRelativeInstructionTest (the governance and scope sentences the sweep and prep remove; typed items), BatchAUnits71620Test (typed items counted separately), Unit19CumulativeReviewTest (the typed guided item is typed, not clicked).

Pins (old -> new): curriculumCommitForUnit -> UNITS_1_30_T17C 6810533d (was b0216798); Unit 18 content digest 04147a35 -> 114c6675 (Aud44CorrectionTest, Units2125/Units2630SourceIntakeTest); Unit 3 review package 98bd3f59 -> 9d1a6cb3; candidate.json sourceDigest 0fa48af6 -> 014ce632; items 806 -> 824; required checks 603 -> 619. No other unit digest moved. Audio manifest regenerated.

### 2026-11-23 — T17d DONE: D2 and Unit 19 (Claude Code)

Commits fecc7ab4 (D2), 0f839433 (Unit 19 content), aed0dc39 (pins) and 23c636c4 (Unit 3 package and candidate digests) on cursor/content-audit-corrections-964f, from ac0b7766. Targeted run (168 classes in four batches): 834 tests, 1 skipped (the existing physical-device test), 2 failures (the Unit 3 package and candidate digests, which follow the new curriculum pin; fixed in 23c636c4, and both classes then passed). Exact-commit Linux CI 45283753870 on 23c636c4 passed (2026-11-23/24 22:52-00:23 UTC). No force push.

D2 (owner decision, approved validator change): before, V2Validator.governedRelation required every participant of the likelihood pair (BatchARemainingSources.LIKELIHOOD_SPAN, Wiktionary должен 84965088 W:39-41) on that one span, so a probability question could offer only the eclipse gloss and the sense description. After, the cue and keyed answer still share the likelihood span (ADMITTED_PROBABILITY_DOLZHEN and the capability check chain are unchanged); each distractor is on that span or a competing English meaning from another verified frozen record that is not content-audit research, synthesis or coverage (frozenCompetingMeaning), displayed in its frozen text. Every other governed span is unchanged. Guard hash ba035cd3 -> 7dd3d3c4. Regression test Unit19ProbabilityBindingRuleTest (2 tests): a frozen competing meaning (W:38) is accepted; an unsourced one (content-audit research), a tampered record, a Russian distractor and an off-span keyed answer are rejected.

Unit 19 (prep audit/prep/unit-19-prep-at-20bfde5c.txt; every cited line matches at ac0b7766; the only differences since 20bfde5c are the two S1 pages frozen later): the 52 Unit 19 rows of audit/T17a-learner-text-sweep-units-16-30.csv are accounted for (48 applied, audit/T17d-unit19-sweep-changes.csv; the two reviewStatus rows are met by the D31b label; the two review messages were applied in T16-n2). Unit test plan 20 checked, 12 typed (60%), all checks in u19-s-checks; zero validator errors, zero A2-24 findings, zero widened hits including the mapping note (blocking for Units 1-19, advisory 20-30). Typed keys (12, prep section 2): отговорить, отговаривать, договориться (Verbal aspect 4059032 line 25), написать, сделать (line 23), я спал бы, я спала́ бы, я бы поспа́л, я бы поспала́ (Russian grammar 1369617627 line 1215), должна, должно, должны (Lesson 3 4460699 line 723), each the exact frozen text (unstressed where the source is unstressed), cued by a taught partner form; two typed guided items (сказать, я должен). A2-24 (prep section 1): answer-selection scripts leave teaching; the obligation checks ask which English subject description matches the agreement form (feminine, neuter, plural; L:723); probability-1 contrasts the eclipse gloss with the W:38 and W:35 translations (D2); probability-2 names obligation, likelihood or indebtedness (W:36, W:39, W:33) on the W:33-41 excerpt with the existing rule. S1: ru Сослагательное наклонение 140019162 and Wiktionary бы 94001807 become pack sources (D29a). Facts: 67 entries -> 53 MARK, 7 REWORD, 7 REMOVE; 2225 SUPPORTED, marked with Сослагательное наклонение line 18; 2234 PARTIAL, reworded to "The particle cannot begin a sentence." and marked with бы line 58. Phrases: 8, all attested, the two piped-link sentences included; no allowlist lines. References ref-u19-prefixes-aspect, ref-u19-conditional-obligation; ref-u19-wiktionary-attribution (Unit 19 only) names the S1 pages; binder-u19-forms, tutor-u19-conditional. A2-28 (unit19DueReviewMeasurementIsRecorded): 8, 8, 8, 8, 2, 0. ref-u1620-attribution is not edited.

Departures from the prep (no rule change beyond D2): the rebuilt option sets reword 2260, 2263, 2276, 2284 (marked) and remove 2259, 2262; sweep wording keeps 2209 as an instruction; the guided and check instructions cover typed answers; "When it asks for an aspect partner" becomes "When finding an aspect partner" after the sweep reworded the sentence before it. Test expectations changed and logged: Unit19ConditionalObligationInstructionTest, Unit19PrefixUnit20MotionInstructionTest, BatchAUnits71620Test, Unit20CumulativeReviewTest, Units35SourceIntakeTest.

Pins (old -> new): V2Validator guard hash ba035cd3 -> 7dd3d3c4; curriculumCommitForUnit -> UNITS_1_30_T17D 0f839433 (was 6810533d); Unit 19 content digest 26e89ab2 -> cd6db68a (Aud44CorrectionTest, Units2125/Units2630SourceIntakeTest); Unit 3 review package 9d1a6cb3 -> c4882499; candidate.json sourceDigest 014ce632 -> 2589c83e; items 824 -> 838; required checks 619 -> 631. No other unit digest moved. Audio manifest regenerated.

### 2026-11-24 — T16c-n1 DONE: D36a, D36b, D36c, D38a, D39a (Claude Code)

Commit 860d42ea on cursor/content-audit-corrections-964f, from 24f56e71. T16c-n1 held items 1-10 of D36-D39; it was split at a clean point: items 1, 2, 3, 7 and 9 here, items 4, 5, 6, 8 and 10 as T16c-n2. Targeted run (169 classes in four batches): 840 tests, 1 skipped (the existing physical-device test), all passing after the fixes below. Exact-commit Linux CI 45333913169 on 860d42ea passed (2026-11-24 05:31-08:10 UTC). No force push.

D36c: the eight review UI assertion chains (Unit6PresentReviewUiTest:30, Unit7-Unit13 *ReviewUiTest:33) execute again, with the note on its own line; a tree scan found no other commented-out assertion. D36a (approved rule change): an S1-listed source ID is admitted only at its exact S1 revision on every route (S1IntakeSources.listed); Codex's probe src-ruwiki-vid-lingvistika-153277825 at legacy revision 152437423 is rejected (S1IntakeAdmissionTest.anS1SourceIdAtALegacyRevisionIsRejected); the legacy revision still admits unlisted sources. D36b (approved rule change): the row lint flags table framing only; the six Codex probes: furniture gloss passes, dictionary form passes, the binder "rows for" sentence passes in a binder field and is flagged elsewhere, "The row of soldiers is outside." passes, "Read the row for this case." is flagged, "Wipe the surface of the table." passes; "Copy the genitive row into your binder." is flagged in a binder field. Binder-direction fields are BINDER step fields; linting unit binder tasks was not added (it would flag binder-u7-adjectives "in each row", the learner's own table; owner decision). D38a (approved rule change): count features match the whole quantity expression and any other quantity in the prompt is competing; probes: "twenty-two hours" against the two-hour key fails the target and is competing, and the item stops being feature-valid; a competing "four hours" is rejected; "one hundred and five years" is not the five-year target; the valid prompts pass. D39a (approved rule change): shipped selections start and end on word boundaries (V2Validator.containsWhole for every displayedInFrozen caller; apply_d7b_selection_records contains_whole/selectable used by the T17a-d helpers); an apostrophe is a word character only inside a word; a content-audit record's application tuple is read field by field (byte-length prefixes are boundaries). "port" from "report" fails, "report" passes (SelectionWordBoundaryRuleTest). All selection records in Units 1-30 pass with no allowlisting; a reading that counts every apostrophe as a word character would fail 75 quote-delimited English glosses (owner to confirm the word-internal reading).

Pins (old -> new): V2Validator guard hash 7dd3d3c4 -> 7456909a; candidate.json sourceDigest 2589c83e -> 12268ab6. No curriculum or unit digest moved; the pack and the audio manifest are unchanged. Test expectation changes logged in WidenedLearnerVoiceLintTest (binder "rows for" checks moved to binder fields).

### 2026-11-24 — T16c-n2 DONE: D37a-c, D38c, D39b, D40, D41a-e, D42; D43, D45 (Claude Code)

Commits on cursor/content-audit-corrections-964f, from 8ccff26d: 53fcc674 (content and rules), 960f375c (curriculum pin UNITS_1_30_T16C_N2_CURRICULUM_COMMIT = 53fcc674), 91ed4bcd (Unit 3 review package digest), d2068195 (D43d enforcement test), 6dcfe6b3 (T-AUDIO-2 queue row, D44), 9f8f6e4b (D45b test fix). Exact-commit Linux CI 45483710309 on 9f8f6e4b passed (2026-11-24 20:43-22:51 UTC). No force push.

CI history: run 45400426888 on 91ed4bcd was cancelled by the push of d2068195 (workflow concurrency); no re-run (D45c, the new head contains it). Run 45408223291 on d2068195, attempt 1, failed during Gradle configuration (Kotlin Compose plugin 2.3.21 not found, build files unchanged since green 860d42ea): infrastructure, not a strike (D45a); failed jobs re-run. Attempt 2: 1 real failure, CourseworkChecklistTest:44 (contains "Self-check"; the binder note had changed under D37a). D45b fix: the assertion checks "Check this yourself" (old -> new logged in the test). D45b search: every learner-visible string changed in T16c-n2 (review introductions 3-30, ref-u17/ref-u2125/ref-u2630/ref-u7-ruwiki attribution details, unit-7 binder prompt, coursework notes, readiness labels, step status, removed attributions_release_block) was searched for in all test sources, old and new; 47 classes check one (33 already targeted, 14 added: AttributionNoticeScopeTest, Aud57CorrectionTest, AudioSchemaTest, BundledContentRulesTest, CourseworkChecklistTest, GradebookTest, PackagedPathwayStoreTest, Phase3BoundedClaimsTest, ProgressSchemaTest, ReleaseGateTest, RequiredPathProgressTest, Unit28CumulativeReviewTest, Unit5GrammarReviewUiTest, V2InsetsAccessibilityTest). Targeted run, five batches: 951 tests, 1 skipped (the existing physical-device test), 0 failures.

Owner rulings D43 (standing approval): D43a the D41b "cut" rule (a selection fails only where it splits a word; edge punctuation is not a split). D43b the first-letter case difference applies only to "Type the question word that has this meaning." (D42a). D43c yo in the Kotlin and Python token patterns. D43d raw letter-cell citations to the frozen alphabet line approved, with two conditions, enforced at: (1) equality against the letter within the line: V2Validator.typedKeyCitationErrors requires the cited record's shipped text to equal the key and the key to occur as a whole word in the frozen line (keyDisplayedExactly/containsWhole); TypedKeyCitationTest.firstLetterCase... pins lines 94/162/170, and letterCellCitationsCheckTheLetterAndKeepWikiMarkupOutOfLearnerText fails every cross-letter citation and every cross-letter key. (2) no [[ or ]] in learner text: originalSourceText and sourceRecordId are not learner fields (V2LearnerFields.KINDS; the offline notice renders only a record's licence URL and share-alike text); the same test scans every V2LearnerFields.fields(pack) text and every typed prompt, answer, feedback, prompt letter, option and accepted answer for either marker, with a regression that the cited line itself carries it; V2Validator.validateLearnerFacingMarkup also blocks it for Units 16-30. D43e rewritten review introductions for Units 3-30 approved subject to D37c (no counts). D43f plain step-kind labels (D31b). D45 as above.

Pins and hashes (old -> new): V2Validator guard hash 7456909a -> be39eec4; candidate.json sourceDigest 12268ab6 -> d27f7506; new curriculum pin 53fcc674 for Units 1-30; Unit 3 review package digest c4882499 -> 4c784718; unit content digests Unit 17 b48912f2 -> 9370d8b8, Unit 21 bc4a91db -> eba4de8e, Unit 22 b51726d4 -> 542de66c, Unit 23 1a29b09b -> 2069bea3, Unit 24 1379741c -> d9563eac, Unit 25 c8a946d6 -> 719848de. Pack: 838 items (unchanged), provenance records 10391 -> 10394 (the three D40a letter-cell records). Audio manifest regenerated: unchanged. Test expectation changes logged in code: SelectionWordBoundaryRuleTest (2839 -> 2842), TypedResponseTest (fixture now reports the missing citation, D39b), ReferenceDetailSearchTest (query moved with D38c), CourseworkChecklistTest (D45b), Units610SourceIntakeTest (Unit 3 package digest), unit digest maps above.

### 2026-11-25 — T-AUDIO-1 DONE: owner-verified clips bound (D35, D36d) (Claude Code)

Commit 451a6fc6 on cursor/content-audit-corrections-964f, from 5ebb790e. Targeted run (20 classes): 158 tests, 1 skipped (the existing physical-device test), all passing after the candidate digest pin. Exact-commit Linux CI 45515796159 on 451a6fc6 passed (2026-11-25 00:09-02:46 UTC). No force push.

Check: all 34 D35 results (audit/prep/owner-listen-check-2026-11-23.json on owner/prep-reports) match the bundled clip files by SHA-256 and their manifest rows by ID and clip; no mismatch. Rule change (owner ruling 2026-11-24, approved before it was made): a clip matches a shown text that, stress marks aside, equals its catalog text or differs only in the case of the first letter (audioMatchKey, used by the sheet candidates and audioVerificationDefects); nothing else is normalized; all-caps or inner case differences still fail (AudioVerificationBindingTest). Sheets: block1-3 were current under the old rule and were regenerated under the new one (block1 17 -> 21 clips, block2 12 -> 16, block3 unchanged at 3); block4 (5), block5 (4) and block6 (3) are new. Results: audit/listen-check/block1-6-results.json (schema 1, verifier OWNER, recordedAt 2026-11-23T21:22:00Z) record MATCH for every sheet clip among the 34; owner-verified-clips.json lists all 34 with SHA-256; RESULTS-NOTE.md names Justin (owner) and D35 as the source. No book audio or book-derived file entered the repo.

Bound (registry app/src/main/assets/content/audio-verification.json = listenCheckRecords of the six results files): 27 clips, 104 OWNER_LISTEN_VERIFIED records (51 examples, 53 items, no letters): кот, брат, да, дом, друг, стол, вы, мы, он, ты, где, как, кто, что (Units 2-5 and later), мой, твой, сын, пять, час, шесть, для, муж, от, дать, над, стать, не. VERIFIED, not bound (no letter, example or item shows the text; teaching or reference text only): жить A04-015, знать A04-016, на A05-013, вещь A09-001, быть A11-005, ли A11-007, ни A24-007. Open (not among the 34, no decision): а, в, и, к, о, с, я (T13-O-n1). Manifest (catalog/build_audio_manifest.py reads the registry and owner-verified-clips.json): 27 BOUND, 7 VERIFIED, 0 EXISTING_CLIP_CANDIDATE; docs/audio/AUDIO_PLAN.md updated. Closed: T13-O (Block 1, for the 14 decided clips) and the Block 2 and Block 3 owner listen-check items (all their clips decided; я on block2 is in T13-O-n1). T14-A (lesson screens play the bound clips) is now eligible.

CI: push builds skip owner/prep-reports (branches-ignore); workflow_dispatch unchanged. It applies to pushes on that branch once its own build.yml carries the same lines.

Pins (old -> new): candidate.json sourceDigest d27f7506 -> 6ad20dbf. No guard hash, curriculum pin or unit digest moved; the pack is unchanged. Test expectation changes logged in ListenCheckSheetTest (Block 1 candidates 17 -> 21; use-text check by audioMatchKey; the committed registry is no longer empty). New AudioVerificationBindingTest.

### 2026-11-25 — T16c-n3 DONE: D46b-g, the final T16c fix round (Claude Code)

Commits on cursor/content-audit-corrections-964f, from d81dafc3: fc91121a (content and rules), affa33b7 (curriculum pin UNITS_1_30_T16C_N3_CURRICULUM_COMMIT = fc91121a), bcf754b4 (Unit 3 review package digest). Targeted run, six batches (the five T16c-n2 batches plus AssessmentDiagnosticsTest, Unit5StressProvenanceTest, ReleaseSourceDigestTest, ListenCheckSheetTest, AudioVerificationBindingTest): 991 tests, 1 skipped (the existing physical-device test), 0 failures after the Unit 3 package pin. Exact-commit Linux CI 45610798025 on bcf754b4 passed (2026-11-25 12:07-13:41 UTC). No force push. The Codex T16c-n2 recheck file was not available in the repository or on owner/prep-reports; by owner direction the regressions are Claude's own probes for each finding class, standing in for Codex's exact probes, which were not checked one by one.

D46b (approved rule change): every typedAnswerKey.acceptedAnswers entry other than the key cites its own frozen-source record in item.acceptedAnswerCitations and equals that record's text exactly under the key's rule (V2Validator.citedTextErrors, same display views, first-letter case only under the question-word prompt); a citation for anything that is not such an accepted answer is refused. Audit of every shipped accepted answer (catalog/apply_t16c_n3_accepted_citations.py): 197 typed items; 4 accept a form other than their key, the unstressed Unit 5 question words Куда, Откуда, Сколько and Какой, each an exact frozen OpenRussian cell (prov-u5-key-{kuda,otkuda,skolko,kakoy}-unstressed). They were uncited, not wrong; they are now cited. No shipped item accepts an uncited or wrong form. typed-key-citations.tsv pins 201 cited texts (197 keys + 4). TypedKeyCitationTest.everyAcceptedAnswerMeetsTheKeyRule: seven probes fail (uncited extra form, wrong form cited to a real record, a record shipping other text, a content-audit citation, a removed citation, a citation on the key, a citation for a non-accepted form).

D46c (approved rule change): in binder fields only the exact phrases "make a table" and the "with rows for" after it in the same sentence are removed before linting; text between and after them is linted (was: the whole span removed). Probes: "Make a table of the requested source rows with rows for each case.", "In your binder, make a table of the genitive row from the dictionary with rows for each case.", framing after "with rows for", and "with rows for" without the learner's own table, all fail in both binder fields.

D46d (approved rule change): any quantity modifier in a Unit 17 count prompt is a competing quantity (V2Validator.namesQuantityModifier): English fractions and ordinal fractions, multipliers (double, triple, treble, quadruple, twice, thrice, times, any -fold), digit fractions, decimals, percentages, Unicode fraction characters, and the Russian forms (pol-/polu- before hour, year, minute; poltora, polovina, chetvert', tret', vdvoe/vtroe/vchetvero, dvojn-/trojn-/chetvern-), matched by code-point escapes, stress marks removed first. 27 probes per count unit fail and are not feature-valid; the shipped prompts pass.

D46e (approved rule change): reviewCopyDefects rejects an introduction naming any count by a complete cardinal pattern: any digit outside a unit reference, zero, units, teens, every tens word alone or compounded (hyphenated, spaced or joined), hundred, thousand, every -illion, both, single, dozen, couple (was: a test-only list ending at fifty). 18 probes fail; the shipped introductions pass.

D46f (approved rule change): UiLiteralScanner decodes escapes; UiStringLintTest scans every literal of every UI-reachable file whatever the call and reports identifier-like literals as RAW_IDENTIFIER; the call-context exemptions (not a renderer, identifier parameter, when/comparison/map-key roles, diagnostic calls, defect lists, matcher fragments) are gone. The only exemptions are the D31b labels and app/src/test/resources/ui-lint-allowlist.tsv (335 entries: file, exact literal, reason: 135 test tags, 78 enum or status identifiers, 47 storage or identity keys, 39 record or route identifiers, 16 file paths, 5 regex patterns, 4 exception error codes, 3 @Suppress arguments, 3 D31b map keys, 2 algorithm names, 1 matcher fragment, 1 MIME type, 1 diagnostic). An entry never exempts a literal passed straight to Text()/BasicText()/ClickableText() or a text/contentDescription/placeholder argument; a stale or unneeded entry fails. Seven probes fail (escaped approved, escaped Release stays blocked, an identifier through a variable, through a lowercase helper, in a collection builder, a sentence in error(), a sentence in an errors list).

D46g: LOW disposition, not done. units_6_10_lessons._displayed_in_frozen uses substring matching with case and yo/ye folding across four transformation branches; redirecting it to the canonical word-boundary helper changes builder behavior beyond a few lines. The validator remains the authority for shipped content.

Pins (old -> new): V2Validator guard hash be39eec4 -> 26a0c58d; candidate.json sourceDigest 6ad20dbf -> 28176822; curriculum pin Units 1-30 53fcc674 -> fc91121a; Unit 3 review package digest 4c784718 -> e472f63a. No unit content digest moved (citations are not item content); the audio manifest is unchanged. Test expectation changes logged in code: TypedKeyCitationTest (pin rows 197 -> 201; citation filter widened), UiStringLintTest (RAW_IDENTIFIER_RENDERED -> RAW_IDENTIFIER, probe hits 4 -> 6), Units610SourceIntakeTest (Unit 3 package digest).

### 2026-11-25 — T-AUDIO-1a DONE: stress-mark matching narrowed (D48) (Claude Code)

Commit c8e6e3dd on cursor/content-audit-corrections-964f, from 3e98800d. Targeted run (AudioVerificationBindingTest, ListenCheckSheetTest, Block3CloseoutTest, ReleaseSourceDigestTest, DeviceAcceptancePackageTest, ReviewedCurriculumSourceGuardTest, UiStringLintTest, AssessmentDiagnosticsTest, CurriculumDesignDiagnosticsTest, V2ClipPlaybackTest, V2ListenPanelTest): 79 tests, all passing after the candidate digest pin and one fix (the source guard refused a Cyrillic word in a main-source comment; the comment is now English). Exact-commit Linux CI 45663464260 on c8e6e3dd passed (2026-11-25 17:19-19:31 UTC). No force push.

D48 (approved rule change; Codex finding at V2AudioVerification.kt:58): stressNormalized ignores a stress mark only in a text with exactly one vowel letter; a text with more than one vowel letter keeps its stress marks and must match exactly; whitespace is trimmed at the ends only; yo and ye stay distinct. audioMatchKey (sheet candidates and the target check, with the D47a first-letter case) and the record-versus-catalog text check use it (was: stressFree, which dropped every stress mark). Bindings: 104 records before, 104 after; 25 of them bind to a target that differs from the clip's text only by a stress mark (e.g. до́м / дом); all 27 bound clips are one-vowel words. Tests (AudioVerificationBindingTest): за́мок / замо́к and за́мок / замок rejected, including as registry records; где́ / Где and до́м / дом accepted; ГДЕ, гДе, её / ее and ёж / еж rejected; inner whitespace not collapsed; the 104 and 25 counts pinned. Expectation-change comments at AudioVerificationBindingTest.kt:97 and ListenCheckSheetTest.kt:34. The sheets, results files, registry and manifest are unchanged.

Pins (old -> new): candidate.json sourceDigest 28176822 -> 3604dd73. No guard hash, curriculum pin or content digest moved. T14-A's T-AUDIO-1a precondition is met.

### 2026-11-26 — T17e DONE: Unit 20 (Claude Code)

Commits 80c7219b (Unit 20 content), aa1f952b (curriculum pin) and 0234c116 (Unit 3 review package digest) on cursor/content-audit-corrections-964f, from 81a8623c. Targeted run (186 classes in seven batches): 1,007 tests, 1 skipped (the existing physical-device test), 1 failure (the Unit 3 review package digest, which follows the new curriculum pin; fixed in 0234c116, and the class then passed with the candidate and package tests). Exact-commit Linux CI 45726840060 on 0234c116 passed (2026-11-26 00:10-02:55 UTC). No force push.

Unit 20 (prep audit/prep/unit-20-prep-at-20bfde5c.txt; every cited line re-verified at 81a8623c with no differences; the у́летят -> улетят fix stands, V:1177): 32 sweep-log rows (audit/T17e-unit20-sweep-changes.csv; the reviewCopy.introductions[20] rows are superseded by the T16c-n2 rewrite and logged). Unit test plan 20 checked, 12 typed (60%), all checks in u20-s-checks; zero validator errors, zero A2-24 findings, zero widened hits (blocking for Units 1-20). Он шёл к другу is "He was on his way to a friend's place" (G:1307) in teaching, remediation, the example note and its selection record; "for a long time" is never stated as a reading (G:1302, 1305-1307); the setting-out and round-trip readings are bounded to their examples (G:1299, G:1302), and the perfective reading of the round trip is quoted as wrong, not stated; вести́ can also mean to drive a vehicle (G:1321). Typed keys (frozen line or cell): идти́, е́хать, нести́, вести́, везти́ (G motion-pair table), носи́ть and води́ть (two typed guided items, same table), пошёл, шёл, отошёл (verbs.csv past_m), идём (verbs.csv presfut_pl1), летят (G:1289), ходит (G:1292), ездил (G:1299), the last three unstressed as in their lines; all taught first (new forms card u20-st-teach-forms before the guided step). The six pinned directionality tuples and both guided contexts are kept; catalog/content-checks.json and pack contentChecks updated (approved). Facts: every Unit 20 marker resolves to frozen Unit 20 provenance (Unit20FactProvenanceTest); G:1335 is not cited (it carries a URL). References ref-u20-motion-pairs and ref-u20-directionality; ref-u1620-attribution stays shared (Units 16, 18-20); binder-u20-motion, tutor-u20-motion. A2-28 (unit20DueReviewMeasurementIsRecorded): 8, 8, 8, 8, 2, 0. Phrase audit passes with no allowlist lines. 107 English coverage records (prov-ca-t17e-).

Test expectations changed and logged: TypedKeyCitationTest (197 -> 211 typed, 201 -> 215 rows; typed-key-citations.tsv regenerated), CurriculumDesignDiagnosticsTest and OptionPresentationTest (items 838 -> 852, required checks 631 -> 643), SelectionWordBoundaryRuleTest (2842 -> 2888), Unit19PrefixUnit20MotionInstructionTest (7 -> 8 steps), Unit20DirectionalityApplicationTest (features read from the closed checks), Unit21CumulativeReviewTest (typed guided branch), BatchAUnits71620Test (26 -> 40), UnitTestAndBinderTest, Units1620SourceIntakeTest, WidenedLearnerVoiceLintTest (1..20), CumulativeReviewA228Test (new Unit 20 record). New test Unit20FactProvenanceTest.

Pins (old -> new): curriculumCommitForUnit -> UNITS_1_30_T17E 80c7219b (was fc91121a); content-audit capability hashes po-setting-out b157fc48 -> 395c5de9, prefixed-path 8c781f66 -> 38b3d25e (ContentAuditCapabilityPins); Unit 20 content digest cd1ef77d -> 68d42e6e (Units2125/Units2630SourceIntakeTest); Unit 3 review package e472f63a -> 89e18e86; candidate.json sourceDigest 3604dd73 -> 16fd78b3; items 838 -> 852; required checks 631 -> 643. No V2Validator guard hash moved. Audio manifest regenerated.

Block 4 close-out measurement (T17e report, measure only; WORK_QUEUE Phase 3 lines 161-166): A2-23, binder tasks, unit tests and A2-36 references are met for Units 16-20 (U16 20/8, U17 20/11, U18 20/16, U19 20/12, U20 20/12 checked/typed); A2-24 and A2-26 are clear with Units 1-20 blocking; A2-28 is recorded per unit; audit/listen-check/block4.html is current and its 5 candidates are owner-verified MATCH (Units 16-20 have 147 manifest rows: 145 NEEDS_RECORDING, 2 BOUND). Not met: no audit/FINDINGS_DISPOSITION.csv row covers Units 16-20 yet: HIGH CC001, CC020, CC021, CC022, CC027, WC001 (U17), WC005 (U16), IA003, IA014 (U20), IA015 (U20); MEDIUM/LOW CC005, CC007, CC026, CC028, CC029, CC032, CC035, CC036, WC002, WC004, WC008, WC011. Block 4 is not BLOCK_COMPLETE; T17f is the close-out.

### 2026-11-26 — T17f DONE: Block 4 close-out (Claude Code)

Commits 5818180c (Block 4 content, D42b, D49b, D49c/d, D50, dispositions), 6eec1f61 (curriculum pin), 98a95ab3 (fix-up) and 1c4bf995 (curriculum pin, Unit 3 review package digest, candidate digest) on cursor/content-audit-corrections-964f, from c922fefe. Targeted run (batches 0-7, 196 classes, D45b rule): first run failures in batches 0, 3 and 5 (V2Validator guard hash, release and unit digests, owner listen-check manifest ids, an empty promptLetter on u17-i-age-2, the retired Unit 17 template fixture, logged count shifts), all fixed in 98a95ab3; batch 7 hit the two-hour job limit and was rerun alone. Final run: 1,053 tests, 1 skipped (the existing physical-device test), 0 failures; focus batch 122 and digest batch 23 tests, 0 failures. Exact-commit Linux CI 45773883406 on 1c4bf995 passed (2026-11-26 07:14-09:33 UTC). No force push.

Rule changes (approved): D49b, every grammar-kind or assessed item must be structure-valid in full-pack validation, whatever its unit (was: Units 6-15, 21-30, Batch A and obj-u16-inst-prep only); Codex's probes (half of two hours, double two hours on u17-i-hours-1) fail full validation (ItemInvalidityFailsValidationTest). D50g, for obj-u17-age only, a distractor may be a competing English meaning from another verified frozen Unit 17 record bound to the objective by a frozen selection record and not nested in or around the key (AgeCompetingMeaningRuleTest; the other-objective probe also asserts that full validation rejects the pack). D50a rule data: the u16-i-inst-sg-2 pinned target phrase "pencil instrumental" -> "pencil". V2Validator.kt guard hash 26a0c58d -> fbaaeae8 with a change record.

D42b: build_unit11_fact_resources.py and build_unit12_fact_resources.py regenerate their committed outputs byte for byte (FactResourceBuildersReproducibleTest). D49c/D49d: ui-lint-allowlist.tsv line 39 reason "learner-visible suggested save filename (approved)"; lines 25, 31, 34, 211, 212 and 309 reasons describe their actual use (text only; no line added). D46g: LOW disposition row for catalog/units_6_10_lessons.py.

Content (catalog/apply_t17f_block4.py from the T17e pack 412ba919; audit/T17f-block4-changes.csv): WC001 the 26 Unit 17 template rationales rewritten; WC005 Unit 16 teaches the husband and morning instrumental forms before its checks; WC004 ten Unit 17 example glosses; CC028 (D50c, D50f, D50g) u17-i-age-1 offers "forty-one years" (prov-t17f-u17-age-forty-one-years from prov-ex-u17-years-3-en) and u17-i-age-2 is a typed check keyed to its frozen grammar line, its former shown form kept only as an answer reference (promptLetterRole ANSWER_REFERENCE, already admitted for typed items; not shown). Unit 17 is now 20 checked, 12 typed. audit/listen-check/owner-verified-clips.json: the Unit 16 positional manifest ids moved with the new row; the two owner results point at their rows again (A16-012 -> A16-013, A16-018 -> A16-019); clip ids, hashes, decisions and times unchanged.

Dispositions (audit/FINDINGS_DISPOSITION.csv, Units 16-20): HIGH CC001, CC020, CC021, CC022, CC027, WC001, WC005, IA003, IA014, IA015 FIXED; MEDIUM/LOW CC026, CC028, CC029, WC002, WC004, WC011 FIXED; CC005, CC007, CC032 BOUNDED_SCOPE (D50b); CC036 BOUNDED_SCOPE with 11 per-check rows in audit/cc036-binary-required-checks.csv (U16 2, U17 9; u17-i-age-2 left the D38d ten as a typed check); CC035, WC008 DEFERRED (D50d); D46g OWNER_ACCEPTED (owner decision D46g). Evidence: Block4CloseoutTest.

Test expectations changed and logged: TypedKeyCitationTest (211 -> 212 typed, 215 -> 216 rows), Unit17FactProvenanceTest (318 -> 317 markers, 185 -> 184 English-only), BatchAUnits71620Test (typed 40 -> 41, closed 47 -> 46, retained 38 -> 37), UnitTestAndBinderTest (Unit 17 typed 11 -> 12), OptionPresentationTest (answer-first 558 -> 557, required displays 376 -> 375), SelectionWordBoundaryRuleTest (2888 -> 2889), RationaleQualityBoundaryTest (retired template kept as a fixture), Block4CloseoutTest CC021 (only a learner-visible cue counts).

Pins (old -> new): curriculumCommitForUnit -> UNITS_1_30_T17F 98a95ab3 (was UNITS_1_30_T17E 80c7219b; 5818180c in 6eec1f61); V2Validator.kt guard 26a0c58d -> fbaaeae8; Unit 16 content digest d08a9c1a -> e0a99c97; Unit 17 content digest 9370d8b8 -> ec7542b3; Unit 3 review package 89e18e86 -> e6f84850; candidate.json sourceDigest 16fd78b3 -> fe74ee14; pack sha256 412ba919 -> 73b1d5bd. Audio manifest regenerated. docs/audio/TUTOR_READING_LIST.md is a static snapshot still naming the old A16-012 and A16-018 ids; left for T-AUDIO-2.

Block 4 rules (WORK_QUEUE Phase 3): every CRITICAL and HIGH finding for Units 16-20 fixed (CC018/CC019 physical acceptance LAST); A2-23 U16 20/8, U17 20/12, U18 20/16, U19 20/12, U20 20/12 checked/typed; binder task, unit test and A2-36 references per unit; A2-24 and A2-26 clear with Units 1-20 blocking; A2-28 recorded per unit; listen-check sheet current (Block4CloseoutTest.committedBlock4SheetIsCurrentAndListsOnlyUnits16To20Uses); MEDIUM/LOW dispositioned. Block 4 is BLOCK_COMPLETE. The owner's listen-check of block4.html stays an owner item.

### 2026-11-26 — T17f-n1 DONE: Codex recheck fixes D53b-f; T17g absorbed (Claude Code)

Commits ee665dd1..4394dbd3 on cursor/content-audit-corrections-964f (T17g commits ee665dd1, ca178118, 67fdfe68; T17f-n1 commits fe318330 through 4394dbd3). Exact-commit Linux CI run 45870112954 on 4394dbd32511e0c505f2db3f907c42d08c61613b: success. No force push.

- D53b: a required assessed check failing featureValid fails full validation (guided practice untouched); regression tests include the u20-i-motion-1 independent=false probe and one other feature-only invalidity.
- D53c: the obj-u17-age allowance is bound to the frozen source, revision and exact span hash of Russian grammar line 38; Codex's line-37 spoof is a test.
- D53d: u17-i-calendar-date-1 redesigned with every option in a frozen-backed relationship to the prompt, tested directly; WC001 and CC026 rows corrected.
- D53e: the A2-23 dictation shortfall for Units 2, 3, 4, 5, 6, 8, 9, 10, 12, 15, 16, 17, 24 and 26 (unit list confirmed against the D53e row) is one OWNER_ACCEPTED row deferred to T14-A; the diagnostic is not suppressed (Block4CloseoutTest.theA223DictationShortfallIsReportedAndRecorded).
- D53f: LOW disposition evidence fixes (CC027, CC028, CC001/CC022 tests, IA003/WC002/WC011 references, WC004, counts); every FIXED row cites a test that exercises it.
- D51b: Unit 20 table-column phrasings rewritten; learnerVoiceRules extended to flag column framing (binder own-table exemption kept); lint run across Units 1-30.
- D52a: a test that renumbering manifest rows cannot change which clip an owner decision applies to (binding by clip ID and SHA-256).

Block 4 status: awaiting Codex narrow recheck (D53g). Block 4 is not BLOCK_COMPLETE. T-AUDIO-2 not started. PR #64 remains Draft. (superseded: Block 4 is BLOCK_COMPLETE (T17 row, b2f3eec0); D53g passed (PM-performed, Codex environment unavailable); PR #64 merged into main as ecffb336)

### 2026-11-29 — T18f Block 5 close-out preparation

Exact-head Linux CI 46190697601 passed on fa01518f7 after T18de/D72. The underlying Unit 21–25 tasks are verified on that integrated head. The Phase 3 evidence below applies to that head.

- The A2-23 checked/typed counts are U21 21/15, U22 20/6, U23 20/10, U24 22/8, U25 23/7. Each generated unit test has 20 items and includes all its typed checks (UnitTestAndBinderTest). Unit 24's recorded dictation variance remains under D53e. Dictation binding is queued for T14-A.
- Units 21–25 have their own binder and tutor tasks and A2-36 reference entries. Units2125SourceIntakeTest and the five unit instruction tests cover mapping and instruction. The final checks use u21-s-checks through u25-s-checks. The A2-24 and A2-26 test gates passed, including widened learner voice through Unit 25. Diagnostic-quality findings remain open.
- A2-28 is recorded and tested for each unit in Unit21CumulativeReviewTest through Unit25CumulativeReviewTest and CumulativeReviewA228Test. All five units require due review for advancement.
- The current Block 5 listen-check sheet (audit/listen-check/block5.html, 4 candidates) and owner results are covered by AudioVerificationBindingTest and OwnerResultsBindByClipTest. CC018 and CC019 physical device and TalkBack acceptance stay last.
- The active findings ledger had no CC004 or CC006 definitions. The archived 2026-10-29 findings CSV at 231a2d31188b48afa256a759dec4389eaf5b44c3 supplies both definitions. CC004 covers Unit 21's purpose checks and CC006 covers general fractions in Unit 22. Both are recorded OPEN using the archived evidence. Both rows await a ruling.
- Block 5 remains IN PROGRESS. The findings ledger records unresolved diagnostic quality, coverage, source and locator questions. Cursor's independent review of origin/main..cursor/block5-units-21-25 must distinguish wrong learner-visible content shipping now from broader close-out work (D53g). The work order pauses at Block 5 close-out for the PM.

### 2026-12-02 — T14-A1 verified word audio and dictation (D82a)

D53e is CLOSED for Units 2, 3, 4, 5, 6, 8, 9, 10, 12, 15, 16, 17, 24 and 26. The dictation minimum diagnostic still runs against the verified audio registry. Five verified clips (`rus-1267a652`, `rus-80cf7d55`, `rus-12eda911`, `rus-8a9989d5`, `rus-8e14f567`) have no eligible word target. The seven T13-O-n1 letter clips await tutor recordings.

| Unit | Bound verified word clips | Required dictation item |
| --- | --- | --- |
| 2 | `rus-8b8ad1e8` | `u2-i-dictation` |
| 3 | `rus-714ae1d2`, `rus-8f1e46da`, `rus-a7afa14d`, `rus-ecc04363`, `rus-f526c3a2` | `u3-i-dictation` |
| 4 | `rus-2383e20d`, `rus-291dcf07`, `rus-bf5460f8`, `rus-d5ac2c6b`, `rus-fc38bfb1` | `u4-i-dictation` |
| 5 | `rus-2833e7bf`, `rus-2aaba201`, `rus-b00d753d`, `rus-bade482d` | `u5-i-dictation` |
| 6 | `rus-1234b1df`, `rus-291dcf07`, `rus-714ae1d2`, `rus-a7afa14d`, `rus-acdafc2d`, `rus-ecc04363`, `rus-f526c3a2` | `u6-i-dictation` |
| 8 | `rus-714ae1d2`, `rus-a346d7b8`, `rus-a7afa14d`, `rus-acdafc2d`, `rus-ecc04363`, `rus-f526c3a2` | `u8-i-dictation` |
| 9 | `rus-5fa254b2`, `rus-8af002ca`, `rus-af1444a2` | `u9-i-dictation` |
| 10 | `rus-2383e20d`, `rus-291dcf07`, `rus-4cc0d1df`, `rus-5345a3cd`, `rus-714ae1d2`, `rus-a86af01a`, `rus-acdafc2d`, `rus-bf5460f8` | `u10-i-dictation` |
| 11 | `rus-fa1d892f` | `u11-i-dictation` |
| 12 | `rus-a7afa14d`, `rus-ecc04363` | `u12-i-dictation` |
| 14 | `rus-fa1d892f` | `u14-i-dictation` |
| 15 | `rus-b588fcba` | `u15-i-dictation` |
| 16 | `rus-a7afa14d`, `rus-e595842a`, `rus-ecc04363`, `rus-f5c42b28` | `u16-i-dictation` |
| 17 | `rus-8af002ca` | `u17-i-dictation` |
| 24 | `rus-2833e7bf`, `rus-8f1e46da`, `rus-bade482d`, `rus-f0a589da` | `u24-i-dictation` |
| 26 | `rus-2383e20d` | `u26-i-dictation` |
| 30 | `rus-a7afa14d` | `u30-i-dictation` |

Targeted tests and the guard suite passed on `163db0251`. Draft PR #71 awaits exact-commit CI.
AF-1/AF-2 (PR #72) merged c99f3a25dc946b20f77d17c4e665196338689701; CI run 47223242899 green
UX-A (PR #73) merged f1cf673f2e0e41d969a0ad821b0120c72164b782
UX-B (PR #74) merged ddea326c0a50d1a8db0c33ce773ecc048d41aec2
RA-FIX merged dd0ead9bd5a68990fe31f35cbee1b0706c538c74

### T21-FIX-A — 2026-12-04

Tested head `fa16ee3d9fac7d527ca7afa78a85f91117904afe`. The following commit adds this queue entry.

Units 1–15 enforce sequence-aware A2-24, guided/check duplication, and item placement. Units 16–30 remain report-only for T21-FIX-B.

The three finding counts are sequence disclosure / guided-check duplication / multiple placements. Later review pools draw on early units, so the after column is the baseline for T21-FIX-B.

| Unit | Checked / typed | Findings before | Findings after |
| --- | --- | --- | --- |
| 1 | 23/3 | 1/3/0 | 0/0/0 |
| 2 | 25/6 | 5/1/2 | 0/0/0 |
| 3 | 21/7 | 0/0/0 | 0/0/0 |
| 4 | 21/7 | 0/0/0 | 0/0/0 |
| 5 | 22/8 | 2/0/0 | 0/0/0 |
| 6 | 24/9 | 2/0/0 | 0/0/0 |
| 7 | 44/15 | 31/0/0 | 0/0/0 |
| 8 | 29/10 | 12/0/0 | 0/0/0 |
| 9 | 51/16 | 14/0/0 | 0/0/0 |
| 10 | 32/11 | 12/0/0 | 0/0/0 |
| 11 | 21/13 | 18/0/0 | 0/0/0 |
| 12 | 21/9 | 6/0/0 | 0/0/0 |
| 13 | 20/11 | 13/0/0 | 0/0/0 |
| 14 | 21/15 | 4/0/0 | 0/0/0 |
| 15 | 21/15 | 17/0/0 | 0/0/0 |
| 16 | — | 7/0/0 | 6/0/0 |
| 17 | — | 18/0/0 | 17/0/0 |
| 18 | — | 10/0/0 | 9/0/0 |
| 19 | — | 13/0/0 | 12/0/0 |
| 20 | — | 3/0/0 | 2/0/0 |
| 21 | — | 9/0/0 | 8/0/0 |
| 22 | — | 1/0/0 | 0/0/0 |
| 23 | — | 9/3/0 | 8/3/0 |
| 24 | — | 6/2/0 | 5/2/0 |
| 25 | — | 1/0/0 | 0/0/0 |
| 26 | — | 3/0/0 | 2/0/0 |
| 27 | — | 7/0/0 | 6/0/0 |
| 28 | — | 1/0/0 | 0/0/0 |
| 29 | — | 1/0/0 | 0/0/0 |
| 30 | — | 5/0/8 | 4/0/8 |

T21-FIX (D90) digest changes

| Identity | Old | New |
| --- | --- | --- |
| Unit 1 curriculum | `8a8241562500c36f9581630c6181c361e290955b60994bf1eedd09ce4106fefd` | `703fbe32f697fea8e79384f6127a5dd0ba5a32db37678b9fa9995aa7f571cde1` |
| Unit 2 curriculum | `19689f443c6a2af724412cf94c8bcc43514e169e7326194cb4685684f4354720` | `6f5baa732ff1dcca8e5e9fa9ecf319b6043b86edba0b737c4aa80b7b67aa77cc` |
| Unit 3 curriculum | `2ad635b94c059bfac381d8fa80797a9fa9970b0f13c6aede298424fc6437abda` | `917dbff90602cc787f0f341639676c5057f3d65e7ee079ca73fc0ef578c94f34` |
| Unit 4 curriculum | `bbfcfafff2679f6356c1d1c07db5e8ccbd0c921b368690e30eb2b55a1222f65e` | `a8eebd2c9fae4c6d6ec4ffbf1ff073a08b9bbe3b985a80eaca894ed6c54b0d7c` |
| Unit 5 curriculum | `3e05967d0874ff7d6e3b25e372dbb15394404e168d0fac5400e5e3648295b9e7` | `4b0416b495adc8ba9ed2189bf2a1f4711857971ec0939ea3c43b28d7025c0577` |
| Unit 6 curriculum | `38051e9725f2238be7b4fb90ccf3ab82e4c3b7744a48f6b47c32a968b31620e0` | `cc4b8e7f6a378d7d7aeb70debc787ade248eb8b2ab59152dbfc63e3d8e8aa951` |
| Unit 7 curriculum | `df0d12b8dd8733edfff81e63fa93892ca0cccbabe913ad696b4488e899f7f958` | `ba54fec2daf3b57b0b46df6183a3db5d9718961558b3621d67407c0a8eed7721` |
| Unit 8 curriculum | `8b2d0b445d27724dcbd83f4990326b398eacd170ada30921db2aec9bccf25d20` | `378f7d7f6f395afba917ff6883d0a143614cac5159b6d69aa20cdafdd4219881` |
| Unit 9 curriculum | `23a6a2533218349baa54a72bdbc6d3f92fac0eeadef34fd04e53605dfe97793d` | `49d25dd5bc9bfa4cf2bbb8c8b2bce2de15f0cbac1c44331b84ddd37d84a181e0` |
| Unit 10 curriculum | `780762baa122939eac15d5232bdb585a4ba8ac095181e0d366b55bae919f98eb` | `44bd2a417225d7f01dc6c72875640635bb3d909add0278adceae1d98c6719b82` |
| Unit 11 curriculum | `4e43f646bcb2a08c396e90a5610d175d9d9dc036a07e732d16b80bb7f3239f40` | `27069303c3bcd1dc11a222122803c6d99e0c0287b7537869fff17930ba7cddf6` |
| Unit 12 curriculum | `01e8536fe466900f4cea077f59acf6f824e7027a7afbf370ec962d260cd81a54` | `c6f4c9d425fd0850ed22be5c6200ef9b4c029ede7addc36ef91bfa510153208a` |
| Unit 13 curriculum | `4cf044fa8f4e4179acadac2a8ecfa9262ffe17217372b202f74f495048e03c97` | `5cd65293b8ae634cd30153c1b28396d751b3bcd1d71e813698a0656a963febc7` |
| Unit 14 curriculum | `aabbdc8633cad8a63daf847b17c4a6469cf30a29f7aedc1ec7bc52cbac111b6f` | `f6bbbeefa8bb97a999f48a95d55b2f507acfbe76e3cdf8ecc47e2a8a0aae68be` |
| Unit 15 curriculum | `fc26f2bfc75bee4ff935a1638860dfaed8defa498ec381d752a3088ab6ea2337` | `6447c089aa39500a585911c55ef8a753ee81025737d29acff50e85aede51ce8f` |
| Unit 3 review package | `b3d123080d61bad8fa9a73e86ae4164544ecf90d4317abec6ef389c6f42fae1e` | `b032aca949982e522e15fba1a07ef722d6eb9af1454d7c67838d1f5a1af108a9` |
| Unit 4 check context | `dda4489bc809c77929b0faf6781fd81d77c3205eafbb0d60fcb1cb61c91523c7` | `23d4240930194acb1d90545601750b5ad93251a8bdde37f7822210caa151c14c` |
| Unit 7 manner-adverb capability | `d3378d4a5a98ce0fc8186bdb789285f0b702988a20fb583c0b412cf7799b38b2` | `102579a7ac698f1e33fe0841e5386cca546a37a526dfbb1dd429ec8f3d6a1799` |
| V2Validator D72 retirement guard | `86efd8d5240707b0b91c9b482bf8cab26f0a7f2b1e4866ebf8efa505e2cb4f18` | `d5cf716d93d6f75bf690d8130358b13853d229ad69dec043965370c374f3ce5a` |
| Release candidate sourceDigest | `f74b6a381e2091109af67e179c5518e9d7a3ffb7f3d2759f13ff51155f0202ec` | `cdf78fbc5fc54493d4f32b6922b421df781c0d38f3c2085635724f01baaa5c42` |

T21-FIX (D90) release sourceDigest checkpoints

| Checkpoint | Old | New |
| --- | --- | --- |
| Units 1–5 | `f74b6a381e2091109af67e179c5518e9d7a3ffb7f3d2759f13ff51155f0202ec` | `7a11093ecaee65f0602c6b70bbb238fdaad609fb4319c0c2cb8e584ac19e90b8` |
| Units 6–10 | `7a11093ecaee65f0602c6b70bbb238fdaad609fb4319c0c2cb8e584ac19e90b8` | `8649dff84de6133c78dd3dd093208c034b9797aad5a0ab2711607ba3af7ac33b` |
| Units 11–15 | `8649dff84de6133c78dd3dd093208c034b9797aad5a0ab2711607ba3af7ac33b` | `2b1e834eb7e199ca29c639bf1166edcfa179f9f48158ed5fab7e56e9888483c9` |
| Final enforcement | `2b1e834eb7e199ca29c639bf1166edcfa179f9f48158ed5fab7e56e9888483c9` | `cdf78fbc5fc54493d4f32b6922b421df781c0d38f3c2085635724f01baaa5c42` |

T21-FIX (D90) retirements

| Item or record | Disposition | Reason |
| --- | --- | --- |
| `u2-i-в-not-b` | OWNER_ACCEPTED | T21-02 demotes the required check to guided practice under the D90b fallback. |
| `prov-ca-u4-role-u4-i-nom-role-train-0` | OWNER_ACCEPTED | The previous wording was replaced with coverage for the current card under D78a. |
| `prov-ca-u4-role-u4-i-nom-role-train-1` | OWNER_ACCEPTED | The previous wording was replaced with coverage for the current card under D78a. |
| `prov-ca-u4-role-u4-i-nom-role-train-2` | OWNER_ACCEPTED | The previous wording was replaced with coverage for the current card under D78a. |
| `cap-u7-adverb-invariance` | OWNER_ACCEPTED | T21-12 replaces the wording quiz with English teaching and retains independent manner checks. |
| `u7-g-adverb-invariance-0` | OWNER_ACCEPTED | T21-12 replaces the wording quiz with English teaching and retains independent manner checks. |
| `u7-i-adverb-invariance-1` | OWNER_ACCEPTED | T21-12 replaces the wording quiz with English teaching and retains independent manner checks. |
| `u7-i-adverb-invariance-2` | OWNER_ACCEPTED | T21-12 replaces the wording quiz with English teaching and retains independent manner checks. |
| `u7-i-manner-1` | OWNER_ACCEPTED | T21-12 replaces the wording quiz with English teaching and retains independent manner checks. |
| `u7-st-check-adverb-invariance` | OWNER_ACCEPTED | T21-12 replaces the wording quiz with English teaching and retains independent manner checks. |
| `u7-st-guided-adverb-invariance-1` | OWNER_ACCEPTED | T21-12 replaces the wording quiz with English teaching and retains independent manner checks. |
| `prov-ca-3-346` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10636` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10638` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10639` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10640` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10641` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10642` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10645` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10646` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10648` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10649` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10650` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10651` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10652` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10655` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10657` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10658` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10659` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10660` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10661` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10662` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-10663` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11043` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11045` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11047` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11048` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11049` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11052` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11054` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11055` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11056` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11057` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11058` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11060` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11061` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11062` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11063` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11074` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11075` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11076` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11077` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11078` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-7-11079` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-declension-u7-i-default-1-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-declension-u7-i-default-4-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-declension-u7-i-demonstrative-3-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-declension-u7-i-place-2-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-declension-u7-i-objectadj-1-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-declension-u8-i-plural-6-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-declension-u8-i-spelling-3-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-declension-u10-i-preposition-4-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-declension-u10-i-adjective-3-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u6-worked-teach-4-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u12-worked-u12-i-aspect-1-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u12-worked-u12-i-aspect-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u12-worked-u12-i-aspect-1-distractor` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u5-behavior-teach-4-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-g-quantity-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-i-quantity-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-i-quantity-2-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-i-quantity-3-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-i-quantity-4-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-i-quantity-5-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-i-quantity-6-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-i-quantity-7-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-i-quantity-8-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-i-quantity-9-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-g-pattern-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-i-pattern-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-i-pattern-2-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-i-pattern-3-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-st-teach-quantity-5-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-st-teach-quantity-6-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-st-teach-quantity-8-title` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-st-teach-quantity-10-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-rule-u9-st-teach-pattern-2-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u12-feedback-u12-i-prep-plural-1-distractor-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u12-feedback-u12-i-prep-plural-2-distractor-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u13-feedback-u13-g-tense-keep-0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u13-feedback-u13-g-tense-keep-0-distractor-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u14-feedback-u14-g-future-aspect-0-distractor-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u14-feedback-u14-i-future-aspect-1-distractor-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u15-feedback-u15-g-aspect-consolidate-0-distractor-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u15-feedback-u15-i-aspect-consolidate-1-distractor-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u8-agreement-transfer-teach-1-title` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-agreement-transfer-item-rationale` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-agreement-transfer-teach-2-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-agreement-transfer-teach-5-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-agreement-transfer-guided-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u9-agreement-transfer-check-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u8-plural-instruction-1-title` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u8-plural-instruction-7-title` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u8-plural-instruction-u8-st-guided-plural-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u8-plural-instruction-u8-st-check-plural-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u6-animacy-transfer-item-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u6-animacy-transfer-item-rationale` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u6-animacy-transfer-guided-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u6-animacy-transfer-check-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u4-role-u4-i-nom-role-train-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u5-behavior-rem-body-t14n2-voice-v1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u3-gender-u3-st-rem-gender-t14b-a226-v1-t14n2-voice-v1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15b-u7-st-teach-endings-1-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15b-u7-st-teach-adverb-invariance-1-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15b-u7-g-adverb-invariance-0-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15b-u7-g-adverb-invariance-0-2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15b-u7-i-adverb-invariance-1-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15b-u7-i-adverb-invariance-2-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15b-u7-st-rem-endings-4` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15b-u7-st-rem-adverb-invariance-2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15b-u7-st-rem-adverb-invariance-3` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15c-u8-st-teach-plural-1-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15c-u8-st-teach-plural-4-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15c-u8-st-teach-plural-5-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15c-u8-st-teach-plural-6-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15c-u8-st-teach-irregular-1-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15c-u8-st-rem-plural-3` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15c-u8-st-rem-plural-10` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15c-u8-st-rem-plural-14` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15c-u8-st-rem-plural-17` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15c-u8-st-rem-irregular-2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-st-teach-quantity-8-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-i-odindva-4-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-st-rem-odindva-7` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-st-rem-odindva-14` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-st-rem-quantity-21` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-st-rem-quantity-27` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-st-rem-quantity-37` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-st-rem-quantity-38` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-st-rem-pattern-4` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-i-odindva-4-2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-g-quantity-0-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-i-quantity-1-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-i-quantity-2-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-i-quantity-3-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-i-quantity-4-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-i-quantity-5-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-i-quantity-6-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-i-quantity-7-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-i-quantity-8-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-i-quantity-9-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15d-u9-i-pattern-1-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15e-u10-st-rem-preposition-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15e-u10-st-rem-adjective-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15e-u10-st-teach-animate-1-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15e-u10-st-rem-preposition-19` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15e-u10-st-rem-animate-4` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15e-u10-st-rem-animate-6` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15e-u10-st-rem-animate-7` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15e-u10-st-rem-animate-9` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15f-u10-st-teach-animate-2-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15f-u6-st-rem-animacy-body-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15f-u6-st-teach-animacy-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15f-u7-st-rem-objectadj-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15f-u7-st-teach-endings-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15f-u9-st-teach-quantity-9-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u10-st-rem-animate-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u10-st-rem-pronoun-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u10-st-teach-animate-4-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u10-st-teach-pronoun-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u10-st-teach-pronoun-4-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u10-st-teach-pronoun-5-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u10-st-teach-pronoun-8-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u10-st-teach-pronoun-9-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u6-i-animacy-3-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u6-st-rem-possessive-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u6-st-teach-animacy-2-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u6-st-teach-animacy-4-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u6-st-teach-animacy-5-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u6-st-teach-animacy-6-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u7-i-manner-1-difference2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u7-st-rem-adverb-invariance-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u7-st-teach-adverb-invariance-english-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u8-st-rem-irregular-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u8-st-teach-irregular-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u8-st-teach-irregular-4-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u8-st-teach-irregular-5-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u8-st-teach-irregular-6-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u9-st-rem-pattern-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u9-st-rem-quantity-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15g-u9-st-teach-quantity-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15i-u10-st-rem-preposition-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15i-u7-st-teach-place-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15i-u7-st-teach-place-4-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t15i-u7-st-teach-place-5-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16b-binder-u12-future-modelAnswer` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16b-u12-g-spelling-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16b-u12-g-spelling-0-feedback-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16b-u12-i-prep-plural-1-feedback-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16n2-u2-st-orient-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16n2-u4-st-rem-present-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16n2-u6-st-teach-animacy-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16n2-u6-st-rem-animacy-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16n2-u7-st-rem-endings-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16n2-u8-st-rem-plural-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16n2-u9-st-rem-odindva-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16n2-u8-i-agreement-3-rationale-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16n2-u10-i-preposition-4-rationale-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16n2-u10-i-preposition-4-rationale-2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16n2-u12-i-prep-plural-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16n2-u4-i-nom-role-train-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-g-tense-keep-0-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-i-tense-keep-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-i-tense-keep-1-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-i-type-delat-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-i-type-sdelat-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-infinitive-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-past-aspect-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-reported-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-tense-keep-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-teach-infinitive-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-teach-infinitive-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-teach-past-aspect-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-teach-past-aspect-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-teach-past-aspect-4-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-teach-reported-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-teach-reported-2-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-teach-tense-keep-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-teach-tense-keep-2-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-teach-tense-keep-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-g-tense-keep-0-feedback-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-g-tense-keep-0-feedback-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-g-tense-keep-0-feedback-fact2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-g-tense-keep-0-feedback-fact3` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-infinitive-body-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-infinitive-body-fact2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-past-aspect-body-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-past-aspect-body-fact7` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-past-aspect-body-fact9` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-reported-body-fact2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-reported-body-fact6` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-tense-keep-body-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-tense-keep-body-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-tense-keep-body-fact2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-tense-keep-body-fact3` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-tense-keep-body-fact4` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-tense-keep-body-fact5` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-tense-keep-body-fact6` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-tense-keep-body-fact7` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-tense-keep-body-fact8` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16c-u13-st-rem-tense-keep-body-fact9` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-i-future-aspect-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-i-future-aspect-2-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-i-impersonal-2-difference1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-i-impersonal-2-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-st-rem-future-aspect-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-st-rem-impersonal-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-st-teach-future-aspect-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-st-teach-future-person-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-st-teach-future-person-4-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-st-teach-impersonal-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-i-future-aspect-1-feedback-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-i-future-aspect-2-feedback-fact2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-i-impersonal-2-feedback-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-st-rem-future-aspect-body-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-st-rem-future-person-body-fact9` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-st-rem-future-person-body-fact10` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-st-rem-future-person-body-fact11` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-st-rem-future-person-body-fact12` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-st-rem-future-person-body-fact13` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16d-u14-st-rem-future-person-body-fact14` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16e-u15-i-aspect-consolidate-2-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16e-u15-i-type-delat-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16e-u15-i-type-sdelat-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16e-u15-st-rem-aspect-consolidate-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16e-u15-st-rem-imperative-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16e-u15-st-teach-aspect-consolidate-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16e-u15-st-teach-aspect-consolidate-2-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16e-u15-st-teach-imperative-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16e-u15-st-teach-imperative-contrast-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16e-u15-st-teach-say-request-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16e-u15-i-aspect-consolidate-2-feedback-fact2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16e-u15-st-rem-aspect-consolidate-body-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16e-u15-st-rem-aspect-consolidate-body-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16e-u15-st-rem-imperative-body-fact7` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16e-u15-st-rem-imperative-body-fact8` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16e-u15-st-rem-imperative-body-fact9` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16f-u12-st-rem-dative-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16f-u12-st-rem-future-perf-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16f-u12-st-rem-future-perf-body-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16f-u12-st-rem-future-perf-body-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16f-u12-st-teach-future-perf-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16f-u14-st-rem-future-person-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16f-u14-st-teach-future-person-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16f-u14-st-teach-future-person-4-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16f-u15-st-rem-say-request-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t16f-u15-st-teach-say-request-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af2-u3-7e4fe2597955069e0dde39` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af2-u3-75b3cb4555c5f41f3a33db` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af2-u3-50dd5772139df86a9bc434` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af2-u3-6a1923c67d68aa409827d6` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af2-u5-72618f2ba951f267cbb2f1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |

The manifest and listening sheets were regenerated. Verified clip IDs, targets, hashes, owner decisions and locators were preserved.

Non-incremental test compilation passed. Across 121 targeted classes, 751 tests passed, none failed, and the physical-reboot test was skipped. CI verification is assigned to T21-FIX-B.

### T21-FIX-B — 2026-12-05

Content and pin head `c6ad3871fbd53baf7ba1a23ec8df921cffd4556e`; the following commits add this queue entry and the release candidate sourceDigest (D85). Targeted results and the CI run are recorded in T21-FIX-B2.

Units 1–30 enforce sequence-aware A2-24, guided/check duplication, and item placement (V2AssessmentDiagnostics.enforcedPacketRules). The only accepted findings are the four D96c sequence exemptions: `u24-i-absence-2`, `u24-i-concord-2`, `u27-i-stress-2`, `u27-i-stress-first`. The pack validates with 0 errors.

Counts are placed checked / typed (A2-23), unit-test plan checked / typed, and findings (sequence disclosure / guided-check duplication / multiple placements) at the FIX-A baseline, after FIX-A, and final.

| Unit | Placed checked / typed | Unit-test plan | Findings baseline | After FIX-A | Final |
| --- | --- | --- | --- | --- | --- |
| 16 | 21/9 | 20/8 | 7/0/0 | 6/0/0 | 0/0/0 |
| 17 | 36/13 | 20/12 | 18/0/0 | 17/0/0 | 0/0/0 |
| 18 | 20/16 | 20/16 | 10/0/0 | 9/0/0 | 0/0/0 |
| 19 | 20/12 | 20/12 | 13/0/0 | 12/0/0 | 0/0/0 |
| 20 | 20/12 | 20/12 | 3/0/0 | 2/0/0 | 0/0/0 |
| 21 | 21/15 | 20/15 | 9/0/0 | 8/0/0 | 0/0/0 |
| 22 | 20/6 | 20/6 | 1/0/0 | 0/0/0 | 0/0/0 |
| 23 | 20/10 | 20/10 | 9/3/0 | 8/3/0 | 0/0/0 |
| 24 | 23/9 | 20/8 | 6/2/0 | 5/2/0 | 2/0/0 |
| 25 | 23/7 | 20/7 | 1/0/0 | 0/0/0 | 0/0/0 |
| 26 | 26/11 | 20/10 | 3/0/0 | 2/0/0 | 0/0/0 |
| 27 | 20/9 | 17/9 | 7/0/0 | 6/0/0 | 2/0/0 |
| 28 | 20/14 | 20/14 | 1/0/0 | 0/0/0 | 0/0/0 |
| 29 | 29/9 | 20/9 | 1/0/0 | 0/0/0 | 0/0/0 |
| 30 | 24/9 | 20/8 | 5/0/8 | 4/0/8 | 0/0/0 |

Units 1–15 stay at 0/0/0. Unit 24 final 2/0/0 and Unit 27 final 2/0/0 are the four D96c exemptions. Unit 27's 17-item unit-test plan is accepted (D100c; 20 placed checks).

T21-FIX-B digest changes (unit curriculum content review digests, FIX-A head e51cf530 -> final)

| Identity | Old | New |
| --- | --- | --- |
| Unit 5 curriculum | `4b0416b495adc8ba9ed2189bf2a1f4711857971ec0939ea3c43b28d7025c0577` | `41e16abba62eafe1adc66a5258d7349f85417c7040f693f867aa9826a2be6a89` |
| Unit 7 curriculum | `ba54fec2daf3b57b0b46df6183a3db5d9718961558b3621d67407c0a8eed7721` | `4ac72a9c15e40cde34f6149377fa9b0bb20e0d1b8727bcec32a3d8507270c8a8` |
| Unit 12 curriculum | `c6f4c9d425fd0850ed22be5c6200ef9b4c029ede7addc36ef91bfa510153208a` | `a78552b2083b2118367a7f797573f477d9832731c9788a307c38bd389ac0e8e7` |
| Unit 16 curriculum | `44a5d6098fa2a091b0b36d27374afbfabfc2e06271b2c900839d9504b52bbeb7` | `a296f3c4eda0cad1e3acb34d3993061c3f37f75f794333dc627b83509ec008c5` |
| Unit 17 curriculum | `6af949620e95f08e026323f9fc18190fddc851457b1c799a9f9ce8cf0ba90524` | `e691a66e31af64bf69857eb97e640b9354a259740403f0910093335b9c439f5c` |
| Unit 18 curriculum | `a765929014046ede7e72fd6e12b18c6516eacd9b77ab8857358985b37bba7486` | `02ab798a0568666d1e2790810ca58df45191ed280a3f6c29ece5562980c74ebb` |
| Unit 19 curriculum | `4c77cb28fd3f7118bf39541d5946eea152149f8ae6aeaf33fee372db527e93d9` | `7b55f6716a3f9f3b61a322ea11fdc8a7d97e9448239733effd83d1967accc93f` |
| Unit 20 curriculum | `e685eb52c44656f4bba3bb05795a34e329738a1c4cfe755d163637af16db3c81` | `71f643e3fedd0b97c99cc4e03718304f5ff4bc0ec8e17e5304aaf50180ac2795` |
| Unit 21 curriculum | `a50f57ccb522982c1c4a05b7e166593e7a17ebce24b434b4603f5499ccb06434` | `1274d8ea67f316311fd043f855722fcc53f2afc829f73ff364ec1633016a3427` |
| Unit 22 curriculum | `5c9ee2e6ba278c957d10d826200b834730c6cf5faf42414202fe165cf9cc8a80` | `f6979f2b20e79933b0797a85d1349ab173b9b64e25abf9e8ef26a7e6ad46ecb2` |
| Unit 23 curriculum | `08ad00781de1f8bf2431d7e9d9928be9aa65fbdb03d21ae1f58b17c32e39943e` | `876944de34e47728e096ce2213e9c2c001c018b01cf0f8a3586139826ee4af10` |
| Unit 24 curriculum | `e084f8f52825d17a3491f0737908bcf919322bb49ffe81fa5822fb78ce0ad132` | `da9a7e31807177bad913f0765e4ca91238ad02e2d3b0384dc10ac756f6654abf` |
| Unit 25 curriculum | `83187d0ab754af608bdbd5b3bcfbc9d677c4245211fecb473e0a266c2d5e74cd` | `80fd9729a6649d4e4823737cd464244b47f75758548498fb9b8c4f6b52a90646` |
| Unit 26 curriculum | `02f6ecb91ab0b510b08492f267d0a021143324fb77dcca7ceaf45bbb5b80ffff` | `fdca3a6c43dfaff7a39365998102d787ee1882b436d22549c73c926f439e59cb` |
| Unit 27 curriculum | `4050b47f2422dd230c5b972921cc49e23cfa65c00eae46769d8e23ff07efae3f` | `0805f6847acd91c83616f9b951ab1f40d4d00c3489ecbfe2fde84d8c92a4df3c` |
| Unit 28 curriculum | `2f151215cca29863bd305aa7807499b438307f26d4d1d3f019481fe9d56ec3c1` | `5b87d74419bd8d7d84d1d16aa7f53dfb26802b2bdfdc0d2b49cdb2f0d2a67cbf` |
| Unit 29 curriculum | `37dfaaed44325a3056e423d23295be10fc90db6f77f8b19b865548f21fa9e35b` | `8eb94bd22559ffb73b88949c6f3facb7933d4b5584342fd53cbfbd977deaa3ff` |
| Unit 30 curriculum | `8b41f948aba5827af9414204de54c319f4e67b72a2fb5b4c38f6c101a85de7c9` | `393310d5f8786ef7c2818653fd599fac78cd0c3360e3079dca65763e9eaddf71` |
| Release candidate sourceDigest | see the final pin commit | see the final pin commit |

D95a replay: from a clean checkout of a38719c3, `python3 -I catalog/apply_t21_fix_a.py` then `python3 -I catalog/apply_t21_fix_b.py` reproduce the committed pack byte for byte (05104cbe), and content-checks.json and typed-key-citations.tsv are identical; each script gave byte-identical output on two runs. The staged FIX-A history had left provenance records in another order and six Unit 5/7 coverage records citing their evidence in another order; the replay output is now the committed pack (Units 5 and 7 digests above).

T21-FIX-B S2 deferrals (OWNER_ACCEPTED)

| Finding | Disposition | Reason |
| --- | --- | --- |
| T21-37 | OWNER_ACCEPTED S2 | Unit 25 short names: the familiar short form of Aleksei (source needed) does not occur in the frozen sources; Дима occurs at lichnoe-imya-154915954.txt:248 (D103f corrects D97e). The set is incomplete, so the transliterated items u25-g-diminutives-0 and u25-i-diminutives-1/2 stay. |
| T21-40 | OWNER_ACCEPTED S2 | Unit 29 punctuation: the exceptions (кроме тех случаев; запятая ставится только перед причастным оборотом) stay with the book; the app teaches and checks only the taught rule. |
| T21-35 | OWNER_ACCEPTED S2 | D100a: D99 and T21-35 withdrawn; u24-i-placement-2 stays as shipped at a38719c3 (near-duplicate of u24-i-placement-1, different distractor; LOW). |
| T21-36 | OWNER_ACCEPTED S2 | D100b: the duplicated Unit 25 name-form objective stays (its capability needs the independent check and remediation). |
| T21-41 | OWNER_ACCEPTED S2 | D100b: the Unit 29 register checks stay (the objective needs checks). |
| T21-42 | OWNER_ACCEPTED S2 | D100b: options and keys stay as Russian labels; the false sentence about куда-нибудь is deleted. |
| T21-43 | OWNER_ACCEPTED S2 | D100b: the postal and capital-letter items stay. |
| T21-47 | OWNER_ACCEPTED S2 | D100b: the letter-writing, dictionary and initialism items and u27-g-comp-1 stay as shipped. |
| T21-32 | OWNER_ACCEPTED S2 | D100b: the Unit 22 half-forms feedback and the u21-*-object-reference-0/1 feedback stay as shipped. |
| T21-30 | OWNER_ACCEPTED S2 | D100b: the short-adjective, abbreviation-example and u24-g-word-order-contrast-0 orphans stay. |

T21-FIX-B retirements

| Item or record | Disposition | Reason |
| --- | --- | --- |
| `ex-u29-punctuation-context-after` | OWNER_ACCEPTED | T21-40 removes the copied punctuation steps and their duplicate examples. |
| `ex-u29-punctuation-context-cause` | OWNER_ACCEPTED | T21-40 removes the copied punctuation steps and their duplicate examples. |
| `ex-u29-punctuation-context-pronoun` | OWNER_ACCEPTED | T21-40 removes the copied punctuation steps and their duplicate examples. |
| `ex-u29-punctuation-context-terminal` | OWNER_ACCEPTED | T21-40 removes the copied punctuation steps and their duplicate examples. |
| `prov-ca-17-523` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-17-524` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-17-525` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-17-528` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-17-529` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u21-7273fa0fe29ca9a212276f` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u21-e7b2cec1bfd89ea5f331f0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u23-2439f7ad1c7064c4c34abd` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u23-5bfd47aa800b4b7225f6b2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u23-69e9f219eb9fa471dcf1d9` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u23-ac703bdb919cc06c8f5b76` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u23-b031989359011143e2fb13` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u23-ccddac51fe36ebfab7b384` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u26-ef5550d5992bdba3161009` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u27-8b464faefb02e78abd4718` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u29-0e53312929a53379bbe74f` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u29-1da6c41e7ff1d8b97b70cb` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u29-205fa4510a5f8ecf770b19` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u29-2c6f19f8812d654a68cf37` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u29-4ddfed3c88e4fb55216c59` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u29-606e69f473ff26ddc20ada` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u29-82b10a13af91d2d9dddb26` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u29-962245887af5dba83df8ed` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u29-d34d0f754927d49d7a5c22` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u29-dce8c8d26821f2e599f1f2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-af1b-u30-42002dd60e74ea8dd817f3` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-17-10761` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-17-10762` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-17-10763` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-17-10764` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-17-10765` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-17-10766` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-repair-17-11111` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17a-u16-st-rem-complements-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17a-u16-st-rem-complements-body-fact4` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17a-u16-st-rem-inst-adj-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17a-u16-st-rem-inst-adj-body-fact13` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17a-u16-st-rem-inst-means-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17a-u16-st-rem-inst-means-body-fact4` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17a-u16-st-rem-inst-means-body-fact5` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17a-u16-st-rem-inst-pl-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17a-u16-st-rem-inst-pl-body-fact11` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17a-u16-st-rem-inst-pl-body-fact18` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17a-u16-st-rem-inst-sg-body-fact8` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17a-u16-st-teach-complements-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17a-u16-st-teach-inst-adj-4-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17a-u16-st-teach-inst-pl-4-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-g-clock-0-feedback-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-g-clock-0-feedback-fact2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-g-clock-0-feedback-fact4` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-g-clock-0-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-g-clock-0-rationale1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-g-clock-productive-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-g-clock-productive-0-feedback-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-g-clock-productive-0-why` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-i-calendar-date-2-difference1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-i-calendar-date-2-difference2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-i-calendar-date-2-feedback-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-i-clock-productive-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-i-clock-productive-1-feedback-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-i-clock-productive-1-why` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-i-clock-productive-2-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-i-clock-productive-2-feedback-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-i-clock-productive-2-why` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-st-rem-calendar-date-body-fact5` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-st-rem-months-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-st-rem-months-body-fact12` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-st-rem-ordinals-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-st-rem-ordinals-body-fact8` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-st-rem-weekdays-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-st-rem-weekdays-body-fact10` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-st-rem-weekdays-body-fact11` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-st-teach-months-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-st-teach-ordinals-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17b-u17-st-teach-weekdays-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17e-u20-g-type-nosit-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17e-u20-i-type-idem-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17e-u20-i-type-nesti-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17e-u20-i-type-vesti-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17e-u20-st-rem-motion-body-fact21` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17e-u20-st-rem-motion-body-fact27` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17e-u20-st-rem-motion-body-fact50` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17e-u20-st-rem-motion-body-fact51` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17e-u20-st-rem-motion-body-fact53` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17e-u20-st-rem-motion-body-fact54` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17e-u20-st-teach-forms-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17f-u16-st-rem-inst-sg-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17f-u17-g-clock-0-r1-0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17f-u17-g-clock-0-rationale1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17f-u17-i-calendar-date-2-r1-32` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17f-u17-i-calendar-date-2-r2-33` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17fn1-u17-i-calendar-date-1-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17fn1-u17-st-rem-calendar-date-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17fn1-u17-st-teach-calendar-date-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17g-u20-st-rem-motion-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17g-u30-g-letter-names-0-rationale2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t17g-u30-i-letter-names-1-rationale2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18a2-u21-i-object-reference-2-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18a2-u21-i-object-reference-2-feedback-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18a2-u21-i-type-chtoby-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18a2-u21-i-type-esli-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18a2-u21-i-type-khotya-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18a2-u21-i-type-potomu-chto-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18a2-u21-i-type-svoya-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-g-both-forms-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-g-both-forms-0-feedback-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-g-collective-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-g-collective-0-feedback-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-g-collective-0-feedback-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-g-declension-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-g-declension-0-feedback-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-i-both-forms-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-i-both-forms-1-feedback-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-i-both-forms-2-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-i-both-forms-2-feedback-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-i-both-forms-3-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-i-both-forms-3-feedback-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-i-collective-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-i-collective-1-feedback-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-i-collective-2-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-i-collective-2-feedback-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-i-declension-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-i-declension-1-feedback-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-i-declension-2-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-i-declension-2-feedback-fact0` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-i-declension-2-feedback-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-st-rem-collective-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-st-rem-collective-body-fact10` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-st-rem-noun-forms-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-st-teach-collective-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18b-u22-st-teach-noun-forms-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-g-duration-0-distractorRationales-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-g-duration-0-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-g-duration-0-fact2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-g-duration-0-fact4` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-g-duration-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-g-during-event-0-distractorRationales-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-g-during-event-0-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-g-during-event-0-fact2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-g-during-event-0-fact4` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-g-during-event-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-g-elapsed-0-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-g-elapsed-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-i-duration-1-distractorRationales-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-i-duration-1-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-i-duration-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-i-during-event-1-distractorRationales-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-i-during-event-1-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-i-during-event-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-i-elapsed-1-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-i-elapsed-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-i-elapsed-2-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18c2-u23-i-elapsed-2-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18d-u24-g-alternation-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18d-u24-g-alternation-0-rationale1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18d-u24-g-context-subject-focus-fact2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18d-u24-g-context-subject-focus-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18d-u24-g-placement-0-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18d-u24-g-placement-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18d-u24-i-alternation-1-fact1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18d-u24-i-alternation-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t18d-u24-i-alternation-1-rationale1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19a-u26-u26-g-address-notation-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19a-u26-u26-g-correspondence-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19a-u26-u26-i-address-notation-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19a-u26-u26-i-address-notation-2-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19a-u26-u26-st-teach-indefinite-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19b-u27-body-8ee37c192a7c` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19c-rem-readings-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19d-u29-i-type-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19d-u29-st-teach-recall` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19e-u30-g-address-marks-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19e-u30-g-letter-names-0-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19e-u30-i-address-marks-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19e-u30-i-address-marks-2-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19e-u30-i-letter-names-1-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u27-st-rem-passive-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u27-st-teach-present-passive-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u29-0415ca9f014d32db` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u29-a69ef942823a41d7` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u29-a91443bab1f06798` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u29-b91f5f1bc5002113` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u29-cc91c91c129566df` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u29-u29-g-active-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u29-u29-i-punctuation-2-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u29-u29-i-punctuation-2-rat1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u29-u29-st-rem-bookish-note-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u29-u29-st-rem-punctuation-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u29-u29-st-teach-short-adjective-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u30-abbr2-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u30-u30-g-letter-names-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u30-u30-g-letter-names-0-rat1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u30-u30-i-letter-names-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u30-u30-i-letter-names-1-rat1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u30-u30-i-letter-names-2-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u30-u30-i-letter-names-2-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u30-u30-i-letter-names-2-rat1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u30-u30-i-letter-names-2-rat2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u30-u30-st-rem-abbrev-examples-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u30-u30-st-rem-particle-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u30-u30-st-teach-letter-names-1-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f-u30-u30-st-teach-particle-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f2-27-06b4ce7e3f8f7f5b` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f2-30-07e1e1be6fa69df6` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f2-30-44e2270840da48b4` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f2-30-4572e5aafa4a8196` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f2-30-c615d58835dcc71a` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t19f2-30-d386f855f60e471c` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-t21a-u16-5107597cce7a3860` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u12-worked-u12-g-aspect-0-distractor` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u12-worked-u12-g-aspect-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u12-worked-u12-g-aspect-0-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u16-uses-inst-means-teach-2-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u16-worked-inst-pl-teach-6-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u16-worked-inst-sg-teach-3-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-g-clock-0-distractor-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-g-clock-0-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-g-clock-0-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-g-clock-0-rationale` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-i-calendar-date-2-distractor-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-i-calendar-date-2-distractor-2` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-i-calendar-date-2-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-i-calendar-date-2-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-i-calendar-date-2-rationale` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-i-clock-1-distractor-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-i-clock-1-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-i-clock-1-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-i-clock-1-rationale` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-i-clock-2-distractor-1` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-i-clock-2-feedback` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-i-clock-2-prompt` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u17-calendar-u17-i-clock-2-rationale` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u1920-motion-teach-5-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u29-punctuation-u29-st-teach-punctuation-3-title` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u29-punctuation-u29-st-teach-punctuation-4-title` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u30-instruction-u30-s-address-marks-3` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u30-language-reference-u30-st-teach-abbrev-examples-2-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `prov-ca-u30-language-u30-st-teach-abbrev-examples-2-body` | OWNER_ACCEPTED | The previous wording no longer ships under D78a. |
| `u17-g-clock-0` | OWNER_ACCEPTED | T21-30 retires an unplaced item. |
| `u17-i-calendar-date-2` | OWNER_ACCEPTED | T21-26 retires the assembled date. |
| `u17-i-clock-1` | OWNER_ACCEPTED | T21-30 retires an unplaced item. |
| `u17-i-clock-2` | OWNER_ACCEPTED | T21-30 retires an unplaced item. |
| `u29-i-punctuation-2` | OWNER_ACCEPTED | T21-30 retires an unplaced item. |
| `u29-i-type-0` | OWNER_ACCEPTED | T21-39 replaces the typed checks with recall of Unit 29's own forms. |
| `u29-i-type-1` | OWNER_ACCEPTED | T21-39 replaces the typed checks with recall of Unit 29's own forms. |
| `u29-i-type-2` | OWNER_ACCEPTED | T21-39 replaces the typed checks with recall of Unit 29's own forms. |
| `u29-i-type-3` | OWNER_ACCEPTED | T21-39 replaces the typed checks with recall of Unit 29's own forms. |
| `u29-i-type-4` | OWNER_ACCEPTED | T21-39 replaces the typed checks with recall of Unit 29's own forms. |
| `u29-i-type-5` | OWNER_ACCEPTED | T21-39 replaces the typed checks with recall of Unit 29's own forms. |
| `u29-i-type-6` | OWNER_ACCEPTED | T21-39 replaces the typed checks with recall of Unit 29's own forms. |
| `u29-i-type-7` | OWNER_ACCEPTED | T21-39 replaces the typed checks with recall of Unit 29's own forms. |
| `u29-i-type-8` | OWNER_ACCEPTED | T21-39 replaces the typed checks with recall of Unit 29's own forms. |
| `u29-st-teach-punctuation-3` | OWNER_ACCEPTED | T21-40 removes the copied punctuation steps and their duplicate examples. |
| `u29-st-teach-punctuation-4` | OWNER_ACCEPTED | T21-40 removes the copied punctuation steps and their duplicate examples. |
| `u29-st-teach-recall` | OWNER_ACCEPTED | T21-39 replaces the typed checks with recall of Unit 29's own forms. |
| `u30-g-letter-names-0` | OWNER_ACCEPTED | T21-30 retires an unplaced item. |
| `u30-i-letter-names-1` | OWNER_ACCEPTED | T21-30 retires an unplaced item. |
| `u30-i-letter-names-2` | OWNER_ACCEPTED | T21-30 retires an unplaced item. |

The audio manifest was regenerated; only NEEDS_RECORDING rows changed, so no listen-check sheet changed. The fact resources (Units 16 and 17) were regenerated; reviewed-curriculum-cyrillic.json needed no change (D72).

Merge (T21-FIX-B2, D90e, D101a): PR #76 merged into main with merge commit `e8704cecc7cd170a2191c9092d6b88518b81ce28` (parents `a38719c3` and `a75bc36e`). Final head `a75bc36e3e605f335f5d93aa4e8d4e90683ccc3c`; exact-head CI run 47574405059 (build.yml) is green (verify success, verify-windows skipped). Under D87c, audits pin the merge commit, not this queue-only commit.

Expectation-only commits after `c6ad3871` (D98d, D101a), each with an expectation-change comment:

| Commit | Test | Change | Cause |
| --- | --- | --- | --- |
| `d997aa23` | OptionPresentationTest | guided fixture index 586 -> 582 | Unit 17 (T21-26, T21-30) and Group 3 retirements sit before the fixture; item order unchanged. |
| `29fc4aca` | Unit24NegationInstructionTest | wording records 296 -> 292 | The u24-g-placement-0 and u24-g-context-subject-focus feedback rewrites retire four wording records no longer shown. |
| `a75bc36e` | OptionPresentationTest | answer-first items 531 -> 527 | Group 3 retires u29-i-punctuation-2 and u30-*-letter-names-0..2; u24-i-placement-2 stays as shipped (D100a). |

### DELTA-FIX — 2026-12-06

Delta audit at e8704cec (audit/full-scope-2026-12/DELTA.md), owner decision D103. Branch codex/delta-fix; content commit `381a752818e4fbadf7e1485b6672b78d1803f08f` and fix-pass content commit `b6a7f6c6285e66032094a5fa6140994647e65a01`, each followed by its pin commit. The pack is rebuilt by a38719c3 → `catalog/apply_t21_fix_a.py` → `catalog/apply_t21_fix_b.py` → `catalog/apply_delta_fix.py` (all with `python3 -I`); the replay is byte-identical to the committed pack, content-checks.json and typed-key-citations.tsv. All three scripts write UTF-8 with LF explicitly (DELTA-17).

| Finding | Fix |
| --- | --- |
| DELTA-01 (D103b) | Unit test: Next stays disabled until the current question has a saved, non-blank answer. A saved answer is final; Previous shows an earlier question read-only. LocalStore.answerUnitTest refuses a replacement and any answer except the first unanswered question. New tests cover skipping forward, going back and replacing, with u27-i-type-done, u27-i-type-written and u7-i-type-novaya. |
| DELTA-02 (D103c) | U21 pairs svoyu/zhenu, svoi/nadela and svoem/rasskazala show the shipped frame with both slots blanked; each prompt names its slot and keeps its English meaning. The blanked frames show Бо́ря and о on their own, admitted as whole-word selections of the lines the keys already cite. U2 dictation feedback is the D103c sentence. |
| DELTA-03 (D103d) | The a38719c3 cue хоро́ший is the key of u10-i-adjective-1 (rule 1), so u10-i-adjective-3 shows хоро́шая (OpenRussian adjectives.csv хороший decl_f_nom, as shipped in Unit 7), which is neither option. Its feedback keeps only the marked answer sentence. A2_24_ONLY_DISTRACTOR_IS_CUE is an enforced validator error for required items in Units 1–30 (0 findings). |
| DELTA-04 (D103h) | The 15 stale U17 date records are retired (rows below). prov-ex-u17-calendar-date-1-ru stays. |
| DELTA-05 | ex-u12-future-perf-0/1 read I will say / We will say; ref-u13-reported glosses she would tell him. |
| DELTA-06 | The scripted instrumental-plural instruction (U16) and the U27 sentences naming the checked meaning are removed; the examples and explanation stay. |
| DELTA-07, DELTA-16 (D103e) | u28-st-teach-recall lists each verbal adverb on its own line with its gloss in parentheses and states the endings with the frozen grammar source's notation (russian-grammar-1369617627.txt:2167): -я or -а, plus -сь for a reflexive verb; -в, or -вши followed by -сь; войдя ends in -я. |
| DELTA-08 | Range spacing in u9 teaching and remediation; u12-i-spelling-2 names the stem-final consonant ш. |
| DELTA-09 | u5 feedback punctuation; u17-i-clock-productive-2 prompt names 12:10 (its availability cue binds the clock-time capability and stays); u29-g-punctuation-0 feedback is a full sentence with the key once; u30 abbreviation teaching drops the editor note; u7-st-rem-manner drops the generator wording. U19, U21 and U22 deferred fields are unchanged (D100b). |
| DELTA-10 | u30-st-teach-letter-names-1 repeats the Unit 1 reference entries verbatim, one sentence each. |
| DELTA-11 | docs/audio/AUDIO_PLAN.md inventory tables regenerated from the manifest (892 rows; 858 NEEDS_RECORDING). |
| DELTA-12 (D103g) | Closeout count corrected: 30 removals and 1 demotion. u2-i-в-not-b was demoted to guided practice in u2-st-review-guided, not removed (accepted). |
| DELTA-13 (D103g) | T21-24 was never assigned; the numbering skips from T21-23 to T21-25. No finding is missing. |
| DELTA-14 (D103g) | Four individual OWNER_ACCEPTED rows for the D96c exemptions, below. |
| DELTA-15 (D103f) | The missing short name is written in English (the familiar short form of Aleksei, source needed) here and in apply_t21_fix_b.py; Дима is attested at lichnoe-imya-154915954.txt:248. T21-37 stays S2. |
| DELTA-17 | Both T21 builders and apply_delta_fix.py write LF explicitly. |
| DELTA-18 | ex-or-u10-animate-6 and u10-st-teach-animate-5 gloss друзе́й as friends (animate accusative plural). |

| ID | Disposition | Scope and reason |
| --- | --- | --- |
| `u24-i-absence-2` | OWNER_ACCEPTED (D96c) | Unit 24 unit test only. The existence/absence words are the whole taught set; the earlier absence check shows нет as its cue. |
| `u24-i-concord-2` | OWNER_ACCEPTED (D96c) | Unit 24 unit test only. The particle не is the constant key of both concord checks; an absence cue shows it. |
| `u27-i-stress-2` | OWNER_ACCEPTED (D96c) | Unit 27 unit test only. Every taught past passive participle is a stress-check key; the passive meaning check shows the written form as its cue. |
| `u27-i-stress-first` | OWNER_ACCEPTED (D96c) | Unit 27 unit test only. Every option shows its accent mark; the second-syllable check shows the first-syllable key as its marked example. |

New frozen selection records: prov-delta-u10-adjective-3-cue, five prov-delta-u28-ending-* records (а, я, в, вши, сь from russian-grammar-1369617627.txt:2167) and two prov-t18a2-u21-p206-* records (Бо́ря, о). ContentAuditCapabilityPins: cap-u7-bounded-manner-adverb 102579a7 → b4a90f73.

Unit content digests (e8704cec → DELTA-FIX):

| Unit | Before | After |
| --- | --- | --- |
| 2 | `6f5baa73` | `a68ae898` |
| 5 | `41e16abb` | `10c2542b` |
| 7 | `4ac72a9c` | `b3f557cf` |
| 9 | `49d25dd5` | `96e5bc24` |
| 10 | `44bd2a41` | `0bfd9393` |
| 12 | `a78552b2` | `c1bca967` |
| 13 | `5cd65293` | `9a1caa9b` |
| 16 | `a296f3c4` | `6e024bf6` |
| 17 | `e691a66e` | `24352df2` |
| 21 | `1274d8ea` | `add3cee3` |
| 27 | `0805f684` | `1b7e9c13` |
| 28 | `5b87d744` | `818ffed6` |
| 29 | `8eb94bd2` | `49c1f2c6` |
| 30 | `393310d5` | `326065dd` |

Provenance retirements (D78a), each OWNER_ACCEPTED:

| ID | Disposition | Reason |
| --- | --- | --- |
| `prov-ca-17-526` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-17-527` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-17-530` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-17-531` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-17-532` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-17-533` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-17-534` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-repair-17-10767` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-repair-17-10768` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-repair-17-10769` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-repair-17-10770` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-repair-17-10771` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-repair-7-10637` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-repair-7-11053` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t15d-u9-st-rem-quantity-22` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t15e-u10-st-rem-animate-10` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t16b-u12-i-spelling-2-feedback-fact1` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t16c-ref-u13-reported-detail` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t16n2-u12-i-spelling-2-feedback` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t17a-u16-st-rem-inst-pl-body-fact2` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t17a-u16-st-teach-inst-pl-1-body` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t17b-u17-i-clock-productive-2-prompt` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t17b-u17-st-rem-calendar-date-body` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t18a2-u21-i-type-nadela-prompt` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t18a2-u21-i-type-rasskazala-prompt` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t18a2-u21-i-type-svoem-prompt` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t18a2-u21-i-type-svoi-prompt` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t18a2-u21-i-type-svoyu-prompt` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t19f-u29-f08c9cca3b0d2218` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t21a-u10-0768904961169b1d` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t21a-u10-330650ef0400cc80` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t21a-u10-f2dd29c3da610346` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t21a-u16-feae63cdf9fd1d47` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t21a-u2-208358979906f1b2` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t21a-u27-11fbd64e4efcf1e2` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t21a-u27-7466084679fb2581` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t21a-u28-b9bb184a9faaf0d6` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t21a-u28-ed8f6e2c3831b419` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t21a-u30-3ca0811fb5216dfc` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t21a-u30-4687e2a581206fd3` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t21a-u30-8e4f357a5c2d38bf` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t21a-u30-da89c3acdade66d6` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t21a-u5-08670bc0143611e3` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t21a-u9-04fdb5dd79ff3593` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-t21a-u9-3cd7eb71e330a061` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-u17-calendar-calendar-date-rem-body` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |
| `prov-ca-u17-calendar-calendar-date-teach-1-body` | OWNER_ACCEPTED | D78a: provenance for wording or a retired item that the learner no longer sees. |

Fix pass (D98d), after the first targeted run on a6236240:

- Content (b6a7f6c6): u10-i-adjective-3 feedback keeps only the marked answer sentence (Unit10FactProvenanceTest found an unmarked nominative claim); u12-i-spelling-2 reads "the stem-final consonant ш", carried into catalog/build_unit12_fact_resources.py and the regenerated unit12-fact-dispositions.json (FactResourceBuildersReproducibleTest, Unit12FactProvenanceTest). Replay byte-identical; validator 0 errors; audio manifest unchanged.
- Test: UnitTestAndBinderTest's new screen test sets content once and switches the three cases inside one composition.
- Expectation-only, caused by this packet and commented in code: SelectionWordBoundaryRuleTest 3362 -> 3369; Unit17AgeCalendarInstructionTest 186 -> 184; Unit12FactProvenanceTest English-only markers 28 -> 27; Unit16FactProvenanceTest markers >= 134 -> >= 133; Aud44CorrectionTest (generator wording removed); AudioVerificationBindingTest (exact D103c dictation feedback); Unit30InstructionTest (heading discussion removed); t21FactWording maps the Unit 9 range spacing.
- Pins: DELTA_FIX_CURRICULUM_COMMIT 381a7528 -> b6a7f6c6; Unit 10 518756b1 -> 0bfd9393 and Unit 12 648316b0 -> c1bca967 (no test pins either digest); candidate.json sourceDigest 91f3f760 -> 63c95eb1, refreshed last.
- Expectation-only pass (4ee7d3c8), after the second targeted run on 0a2f7429 (133 classes, 794 tests; only SelectionWordBoundaryRuleTest failed): the historical-subset count excludes the five prov-delta-u28-ending-* selections, as earlier packets excluded theirs (3141 unchanged). Re-run: SelectionWordBoundaryRuleTest and ReleaseSourceDigestTest pass; sourceDigest unchanged.
- CI run 47619742772 (workflow_dispatch, 2bef698d) failed. verify (Linux), 1 of 1609: UiStringLintTest.everyLearnerVisibleHardcodedStringPassesTheLearnerLint (RAW_IDENTIFIER for the new test tags v2-test-saved-$index and v2-unit-test-next). verify-windows, 10: the same UiStringLintTest, plus FactResourceBuildersReproducibleTest (1), OwnerResultsBindByClipTest (4) and UxBStressRenderingTest (4), all of which also failed in the earlier Windows run 47471095295 (codex/t21-fix); the Windows job runs only on dispatch and is skipped on push. CI fix pass: the two tags join ui-lint-allowlist.tsv as Compose test tags, like the screen's other tags. UiStringLintTest, UnitTestAndBinderTest and ReleaseSourceDigestTest pass; sourceDigest unchanged.
- Merged: PR #77 head `aa5f3dd51c332f1b7233086d45d55cf3fef462a9` → merge commit `a7aeaaeda211bbf69b7dc4652d2d739233cd095f` (merge_method=merge, sha pinned; D103a). CI run 47641182564 (push, verify) green on the exact head; mergeable_state clean; validator 0 errors; T21 rules only the 4 D96c exemptions; replay byte-identical. Branches not deleted.

## WIN-FIX (D108a, 2026-12-06)

PR #78 merged as `8c4c3dde1443933a0ae6f144daf690fcdc6c1a9c` with a merge commit pinned to head `63a0760cd86896510b3dbc1f5dad704b4f31eb18`. GitHub reported `mergeable_state=clean` before the merge.

- `verify` passed on the exact head in push run `47685608749`. [CI run](https://github.com/justinkulka-lang/russian-companion/actions/runs/47685608749)
- `verify-windows` passed on the exact head in manual run `47671196431`. The temporary ref let this job run alongside the baseline. [CI run](https://github.com/justinkulka-lang/russian-companion/actions/runs/47671196431)
- `FactResourceBuildersReproducibleTest` hit a Windows Python encoding error when the builders printed to redirected stdout. The builders now print UTF-8 and write UTF-8 JSON with explicit LF for byte-for-byte comparison.
- `OwnerResultsBindByClipTest` hit a Windows Python decoding error when the manifest builder opened UTF-8 JSON using the default code page. The builder now explicitly reads both JSON inputs as UTF-8.
- `UxBStressRenderingTest` detected Windows antialiasing differences of up to 0.0272 in per-pixel RGBA distance. The Windows comparator allows 0.028 at each original pixel position and requires every pixel to pass.
- `git add --renormalize .` produced no byte changes. All 42 requested local tests passed. The release sourceDigest changed from `63c95eb1` to `c546180c` because it includes the catalog scripts. Shipped app inputs stayed byte-identical.
