# Russian Companion • Windows Master Authority

Version 1.0 · 2026-12-20 · Applies to the Windows pilot in `justinkulka-lang/russian-companion`

**Start with the Windows section of [WORK_QUEUE.md](WORK_QUEUE.md).** It is the only work list. This document defines boundaries. A feature mentioned here, in a review, in an issue or in an earlier conversation is never a work order by itself.

## 1. Decisions and responsibilities

The Product Owner decides the product scope, acceptance, spending, release and any change to these boundaries. Codex is the project designer and manager. It maintains this authority, selects the smallest useful next task inside the agreed milestone, sets checks and reconciles handoffs. It cannot approve its own expansion of the project.

The owner may direct Cursor, Codex or Claude Code to implement one Windows task. The selected platform is interchangeable when credits run low. One tool writes at a time. Others can review the same commit read-only. An implementer reports its checks as self-tests. An independent reviewer must be separate from the work under review.

This is a Windows operating instruction. Retain [AGENTS.md](AGENTS.md), the personal edition decision, [v2.0](docs/governance/MASTER_AUTHORITY_v2.0.md), [Amendment 1](docs/governance/MASTER_AUTHORITY_v2.0_AMENDMENT_1.md) and [Amendment 2](docs/governance/MASTER_AUTHORITY_v2.0_AMENDMENT_2.md). Their content, rights, evidence and release controls still apply. The Windows assignment process covers pilot implementation only. Formal audits remain with Claude, independent verification with Codex and acceptance with the owner. If independence cannot be met, report it. No Android task, approval or role is changed.

## 2. What the pilot must demonstrate

A beginner working alone should be able to learn a rule, produce a Russian answer, understand an error, correct it and check recall later. The current milestone is **one Windows pilot for Unit 7**. Its purpose is to decide whether keyboard practice and the larger workspace justify further development. Keep the Android personal edition usable throughout.

- Reuse the checked-in lesson and existing feedback rules where applicable. Keep learning logic in Kotlin under `windows/core` and presentation in Compose under `windows/desktop`. Use the separate build in [windows/README.md](windows/README.md).
- Keep the next action clear. Preserve Cyrillic, ё, stress marks and legible text. Count guided responses, first attempts and corrections separately. Do not claim proficiency or a learning gain from rehearsed answers.
- A completed pilot should include explanation, worked examples, guided practice, independent responses, corrective explanations and delayed practice on different examples. These outcomes require individual tasks. The present round covers nominative agreement only and forgets results on close.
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

1. Identify the request. Advice, review and audit stay read-only. An explicit Windows build request or “continue” on the pilot selects only the active Windows task. Never select a historical Android row for Windows. Do not start if the assignment, branch, scope or prerequisite is unclear.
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

## 5. Finish or transfer one task

- Test the affected behavior and regressions. Run the Windows checks in the README for code changes. Preserve existing branch ancestry and verification rules. Check the exact diff against the claim and the current remote head. Commit with the task ID first. Push only a fast-forward with the expected parent.
- For each handoff, update only the Windows section of the queue, in a separate commit. Include the task, writer, exact work commit, changed paths, tests and results, unresolved issues and the single next action. Never include a secret, private work sample or a full transcript.
- If credits are low, checkpoint partial work and identify untested changes. Use `IN_PROGRESS` for work awaiting checks and `BLOCKED` for an impediment. A handoff can be resumed without repeating completed work. Run a new check if its inputs changed.
- Use `DONE` only after the task checks pass on the recorded work. This does not grant owner acceptance. Stop after the task or handoff. If no task is eligible, report why. On the next “continue” after a completed task, Codex may prepare the next bounded task within Unit 7. Do not open another milestone.
- Keep reports short. Reuse exact-commit evidence. Read the relevant files and tests instead of the full historical queue. Never send work to another platform, buy credits or start parallel jobs on the owner's behalf without permission.
