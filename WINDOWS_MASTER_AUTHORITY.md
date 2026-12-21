# Russian Companion • Windows Master Authority

Version 2.2 · 2026-12-21 · Applies to the Windows pilot in `justinkulka-lang/russian-companion`

**Start with the Windows section of [WORK_QUEUE.md](WORK_QUEUE.md).** It is the only active assignment and handoff record. [WINDOWS_BACKLOG.md](WINDOWS_BACKLOG.md) defines the owner-approved next tasks for the current milestone. [WINDOWS_ROADMAP.md](WINDOWS_ROADMAP.md) defines milestone boundaries and [WINDOWS_LEARNING_SPEC.md](WINDOWS_LEARNING_SPEC.md) defines learning requirements. Only a task claimed in the Windows queue authorizes code edits. Roadmap proposals, reviews, issues and conversations do not authorize additional work.

## 1. Decisions and responsibilities

The Product Owner decides the product scope, acceptance, spending, release and any change to these boundaries. Codex is the project designer and standing manager. The owner has temporarily delegated Windows project management to Claude Code under section 8. It maintains this authority, defines the ordered backlog, sets checks and reconciles handoffs. On 2026-12-21 the owner authorized sequential implementation of the Unit 7 milestone from WIN-04 through WIN-14 and this governance revision. Cursor is the first builder. This authority supplies the complete work orders without further manager prompts. It cannot approve its own expansion of the project.

The owner may direct Cursor, Codex or Claude Code to implement the current approved milestone sequentially, one claimed task at a time. The selected platform is interchangeable when credits run low. One tool writes at a time. Others can review the same commit read-only. An implementer reports its checks as self-tests. An independent reviewer must be separate from the work under review.

This is a Windows operating instruction. Retain [AGENTS.md](AGENTS.md), the personal edition decision, [v2.0](docs/governance/MASTER_AUTHORITY_v2.0.md), [Amendment 1](docs/governance/MASTER_AUTHORITY_v2.0_AMENDMENT_1.md) and [Amendment 2](docs/governance/MASTER_AUTHORITY_v2.0_AMENDMENT_2.md). Their content, rights, evidence and release controls still apply. The Windows assignment process covers pilot implementation only. Formal audits remain with Claude, independent verification with Codex and acceptance with the owner. If independence cannot be met, report it. No Android task, approval or role is changed.

## 2. What the pilot must demonstrate

A beginner working alone should be able to learn a rule, produce a Russian answer, understand an error, correct it and check recall later. The current milestone is **one Windows pilot for Unit 7**. Its purpose is to decide whether keyboard practice and the larger workspace justify further development. Keep the Android personal edition usable throughout.

- Reuse the checked-in lesson and existing feedback rules where applicable. Keep learning logic in Kotlin under `windows/core` and presentation in Compose under `windows/desktop`. Use the separate build in [windows/README.md](windows/README.md).
- Keep the next action clear. Preserve Cyrillic, ё, stress marks and legible text. Count guided responses, first attempts and corrections separately. Do not claim proficiency or a learning gain from rehearsed answers.
- A completed pilot should include explanation, worked examples, guided practice, independent responses, corrective explanations and delayed practice on different examples. These outcomes have individual preauthorized tasks. The milestone is nominative adjective agreement only and forgets results on close.
- Before recommending expansion, compare equivalent unseen items after a delay, assistance needed and time spent against the phone experience. Label missing evidence. Only the owner can decide to expand.

## 3. Hard limits

| Area | Boundary |
| --- | --- |
| Runtime | Fully offline, zero usage credits. No accounts, subscriptions, API calls, analytics, cloud services, automatic downloads or runtime AI. Development dependencies and CI stay outside the learning session. |
| Material | Follow the personal edition authoring, source, validation, attribution and audio rules. No copied Penguin material, fabricated keys, unreviewed filler, automated speech recognition or scoring of pronunciation or open writing. |
| Data | No learner data, private recordings, credentials or signing material in Git or public logs. No reading or altering phone progress, migrations, synchronization or new persistence in this pilot unless separately authorized. |
| Engineering | No unassigned paths, unrelated cleanup, Android edits, new dependencies, platform replacements, CI edits, exceptions to tests or changes to acceptance evidence under a feature task. Propose a separate change with its reason. |
| Release | No merge to main, force push, destructive reset, publication, signing, release, account changes or spending from a routine task. No claim that builds alone establish approval. |

The remaining 29 units, extra languages, multi-year courses, new media collections, new rating systems and professional electives are outside the current milestone. A future idea goes in the handoff as a proposal. It does not enter implementation automatically.

## 4. Before any edit

1. Identify the request. Advice, review and audit stay read-only. An explicit Windows build request or “continue” on the pilot authorizes the active Windows task and, when the owner requests milestone continuation, the remaining ordered backlog entries in this milestone under sections 4–6. Never select a historical Android row for Windows. Do not start if the assignment, branch, scope or prerequisite is unclear.
2. Use the `codex/windows-pilot` branch and refresh `origin/codex/windows-pilot`. Verify the current commit and read the short Windows section at the top of the queue, including the handoff. State the task ID, writer, allowed paths, expected result and checks. Leave other people's work untouched.
3. For a requested build with a TODO task, publish a queue-only claim using the current branch head as the expected parent. Set `state` to `IN_PROGRESS` and `writer` to exactly `Cursor`, `Codex` or `Claude Code`. Confirm the remote claim before editing code. A competing update requires a fresh read. Never overwrite another claim or take an idle task based on elapsed time.
4. On an existing claim, resume only the matching assignment. When the owner switches tools, confirm the former session has stopped, preserve its work and transfer the claim in a queue-only update. If another copy has unpublished work, reconcile it first. No platform may enlarge its own allowed paths or change the checks to pass.

### Scope check for a Git checkout

After claiming, fetch the pilot ref again. From the repository root run the following with the actual task ID and writer. Repeat before committing and before pushing.

```powershell
git fetch origin codex/windows-pilot:refs/remotes/origin/codex/windows-pilot
python -I tools/windows_scope.py WIN-01 "Claude Code"
```

The helper reads the remote-tracking queue and checks local commits, staged, unstaged and untracked paths. A queue-only claim or handoff is separate from a code change. When working through GitHub without a checkout, verify the same remote claim, ancestry and exact file list through GitHub before moving a branch. Stop on any unexpected difference. This is a local check, not a server permission or a semantic review.

## 5. Finish or transfer each task

- Test the affected behavior and regressions. Run the Windows checks in the README for code changes. Preserve existing branch ancestry and verification rules. Check the exact diff against the claim and the current remote head. Commit with the task ID first. Push only a fast-forward with the expected parent.
- For each handoff, update only the Windows section of the queue, in a separate commit. Include the task, writer, exact work commit, changed paths, tests and results, unresolved issues and the single next action. Keep the compact completed-task ledger in the Windows section intact. On promotion, move the previous DONE handoff into that ledger verbatim (one bullet, including its commit and check links). Never include a secret, private work sample or a full transcript.
- If credits are low, checkpoint partial work and identify untested changes. Use `IN_PROGRESS` for work awaiting checks and `BLOCKED` for an impediment. A handoff can be resumed without repeating completed work. Run a new check if its inputs changed.
- Use `DONE` only after task checks pass on the recorded work, including the Windows workflow and Generated files for code changes. This does not grant independent approval or owner acceptance. Record the exact Android regression status if running or superseded by a later code push. Investigate failures relevant to the claimed work; stop for any unresolved failing check or release-input mismatch. If the owner asked to complete the milestone, continue according to section 6. Do not open another milestone.
- Keep reports short. Reuse exact-commit evidence. Read the relevant files and tests instead of the full historical queue. Never send work to another platform, buy credits or start parallel jobs on the owner's behalf without permission.


## 6. Sequential milestone execution and credit conservation

**Owner-authorized mode:** If the owner directs a builder to complete the approved Windows milestone, that builder may proceed from WIN-04 through WIN-14 without another prompt. This supersedes the version 1.0 one-task-per-session limit. One active claim and one writer remain mandatory. The builder must not modify the authority, backlog, learning specification, roadmap, agent rules or scope helper.

1. If the queue has an IN_PROGRESS claim for this builder, resume it using the recorded evidence and actual remote head. If the previous tool is different, require the owner to confirm it has stopped and reconcile unpublished changes before a queue-only transfer. No timeout transfers. If the queue is BLOCKED, resolve only within the exact task scope or notify the owner.
2. Finish the current task and publish its DONE handoff before promoting another. A DONE task has no code-writing authority.
3. Select exactly the next ID from the ordered backlog. Check dependencies and the milestone boundary. Copy that entry's outcome, scope, checks and exact permitted paths into the Windows queue. Retain the completed handoff in the ledger. Use state TODO and writer null. Push a queue-only promotion and verify its remote head. Then use the ordinary queue-only claim protocol in section 4. Do not combine promotions, claims or handoffs with code.
4. Before coding, confirm the new queue matches the backlog entry, including allowed paths. Run the existing scope helper for the actual ID and writer. Finish tests and push the exact allowed diff. Wait for Windows and generated checks for the actual work commit. Record separate Android regression status; do not change Android or CI to speed it up. Reuse successful exact-input checks on queue-only changes.
5. Resume steps 2–4 while preauthorized tasks remain, the owner has requested milestone execution, and no blocker exists. Stop on owner cancellation, unavailable credits, a genuine dependency outside scope, unresolved verification failure, or completion of WIN-14. For low credits checkpoint the exact work and pending checks in the queue, without marking unverified work DONE.
6. At milestone end record a concise readiness handoff for Claude Code's independent audit. Keep formal audit, independent verification and Product Owner device/learning evaluation separate; the implementer may not award these approvals. Do not expand scope, create a release, or run owner user testing. A new milestone requires owner authorization and a new manager-approved backlog.

**Save credits.** Read the named entry and directly affected files/tests, not the entire Android archive or all historical documents repeatedly. Reuse exact-commit checks and repository handoffs. Use existing code, deterministic tests and packaged material. Keep reports to task ID, commit, check results, blockers and next action. Do not ask the owner for routine implementation decisions. Do not launch extra AI agents or repeated independent audits for each small passing task. Never weaken a check to save credits. Preserve visible build failures and stop if a fix requires additional permissions or paths.

**Cross-tool continuation.** All implementation context must live in the branch, including decisions, source bindings, tests, exact work commits and outstanding work. No chat transcript or manually attached document is needed. Cursor, Codex and Claude Code use the same queue and writer rules. A builder's own review is a self-test. If a tool implemented a change, it cannot act as its independent reviewer for that change.

## 7. W-M2 audit return — authorized corrective work

The owner directed H1–H4 corrective tasks before independent verification or acceptance. The WIN-14 DONE handoff is preserved as engineering self-tests only. It did not close these four findings. The added [WINDOWS_CORRECTIVE_BACKLOG.md](WINDOWS_CORRECTIVE_BACKLOG.md) defines WM2-F01–F04, in order, for the existing W-M2 pilot. This section supersedes the WIN-14 stop only for these corrective tasks. No WIN-15 or expansion. The owner may direct one builder to complete the four tasks sequentially using sections 4–6 and the corrective backlog; replace the WIN-14 endpoint in that procedure with WM2-F04. Keep existing claim/transfer requirements and exact allowed paths. Do not touch the original backlog, spec, authority, audit records, roadmap, agent rules or scope helper during implementation.

M6 decision: a counted category/row hint during recall is permitted, including F5 and its visible button; the first response is assisted, not independent. See F02 for test criteria. Other mediums (including M2/M4) and lows are deferred, not closed. No unlisted corrections.

W-M3 verification and acceptance remain blocked until all four corrective self-tests pass, an independent delta auditor who did not implement the fixes verifies H1–H4 and the M6 policy at the final cumulative SHA, and remaining findings are recorded with disposition. If the auditor finds issues, return them to the manager. Record the exact Android CI outcome, including if superseded or pending; do not bypass Android gates. Do not start further feature work, user testing or release activity. A new task after WM2-F04 requires manager authorization.


## 8. Temporary manager delegation (owner-directed 2026-12-21)

The owner has directed Claude Code to act as temporary Windows project manager until the owner returns the role to Codex. [WINDOWS_MANAGER_HANDOFF.md](WINDOWS_MANAGER_HANDOFF.md) is the active transfer record. This is a delegation of management within the existing owner-approved Unit 7 pilot, not a transfer of the Product Owner role or an expansion of the milestone. All earlier scope, release, evidence, independence and one-writer controls remain in force. Where earlier sections name Codex as the manager, Claude Code temporarily performs those management duties. Earlier references to Codex as independent verifier remain in force.

Claude Code may inspect GitHub, prioritize and dispatch authorized tasks, review work and check evidence, write bounded corrective work orders for demonstrated defects against the already-approved requirements, reconcile handoffs and maintain concise Windows management records. It may authorize those corrective work orders only within the same three Windows code paths and existing W-M2 requirements, using explicit task IDs, checks and the queue/claim protocol. It may not weaken requirements or tests, authorize new features/milestones/dependencies/persistence/content, change Android or CI, spend funds, merge, release or accept on the owner's behalf. Any scope expansion or new owner decision remains with the owner.

Cursor remains the builder unless the owner explicitly switches tools. Do not take over, edit or reassign its active claim while it is working. Management-only documentation updates must preserve the active claim, all unpublished work and Android sections. Refresh the remote and use a non-forced fast-forward; coordinate any update with an active builder. Claude Code should remain out of implementation so it can perform an independent code delta audit where eligible. It may not audit code it wrote or revised, or count its management review as independent verification. Formal independent verification follows a passing delta audit and remains with Codex (or an owner-designated genuinely separate verifier). Do not bypass the remaining gates because of credit limits.

When the owner tells Claude Code to return management to Codex, record the exact current branch SHA, active claim, completed and pending checks, open defects, decisions and next action in the transfer record; update the active manager designation without transferring the code claim. The delegation remains active until the owner directs its return.
