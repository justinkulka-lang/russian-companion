# AGENTS.md — Russian Companion

Read this first in every session.

## Windows pilot

For Windows work in this checkout, including an unqualified “continue” on `codex/windows-pilot`, read [WINDOWS_MASTER_AUTHORITY.md](WINDOWS_MASTER_AUTHORITY.md) and only the section between `<!-- WINDOWS:BEGIN -->` and `<!-- WINDOWS:END -->` at the top of [WORK_QUEUE.md](WORK_QUEUE.md). Read the source and tests for the assigned task. For the active temporary management delegation, read [WINDOWS_MANAGER_HANDOFF.md](WINDOWS_MANAGER_HANDOFF.md) and authority section 8. Apply the hard rules below.

Use that section's one-active-task protocol, writer assignment and the preauthorized [Windows backlog](WINDOWS_BACKLOG.md). For owner-directed milestone execution, complete entries sequentially using sections 4–7 of the Windows Master Authority. For the W-M2 audit return, use WINDOWS_CORRECTIVE_BACKLOG.md; stop at WM2-F04 or a blocker. Stop at the milestone boundary or a genuine blocker. A request to review, plan or explain is read-only. Never fall through to Android work, change your own scope, or treat the existing Windows demo as approval for a full port. If the section is absent, do not start Windows changes.

## Personal edition (owner decision 12/11/2026)

The owner chose a personal edition. It supersedes "Generate no Russian" and the frozen-source rule for this app:
authored English explanations and Russian examples are allowed in personal/src/ (built into app/src/main/assets/lessons/
by personal/build_lessons.py) and must pass personal/check_russian.py against the OpenRussian word lists. Never copy
Penguin prose, dialogues, exercises, answers or tables. Units never lock. The plan is the project doc
"Russian Companion: full review and redesign plan".

## What governs this repo

1. docs/governance/MASTER_AUTHORITY_v2.0.md
2. docs/governance/MASTER_AUTHORITY_v2.0_AMENDMENT_1.md
3. docs/governance/MASTER_AUTHORITY_v2.0_AMENDMENT_2.md (controls for the matters it names)

## What to do for Android

WORK_QUEUE.md at the repo root is the only task list. When the owner says "continue," follow the Continue protocol in WORK_QUEUE.md exactly: one task, tests, commit, update the queue, short report, stop.

NEXT_TASK.md and the old checkpoint notes are retired and archived (A2-41). Do not resume Unit 13 or Unit 14 baseline-capture work.

## Hard rules

- Offline only. No INTERNET permission. No runtime AI.
- The Personal edition section governs authored content. Use licensed sources for material authored by others.
- Do not reproduce Penguin text, exercises, tables, translations or answer keys.
- Do not score pronunciation or free writing. No speech recognition.
- Until OWNER_ACCEPTED, do not preserve development learner data or old schemas (A2-08, A2-09).
- Evidence is limited to A2-12 bundles. Do not create baseline captures, conserved-binding inventories or interrupted-run folders.
- Report blockers. Do not narrow a requirement to make a task pass.
- No user-testing tasks before the final audit and independent verification are DONE.
- Audio needs are tracked only in docs/audio/. After any content change, re-run python3 -I catalog/build_audio_manifest.py app/src/main/assets/content/v2-curriculum.json app/src/main/assets/content/bundled-content.json docs/audio/audio-manifest.csv and commit the updated manifest.

## Android and formal review roles

- Codex implements and independently verifies.
- Claude performs the final audit and delta audits.
- The Product Owner ratifies, does listen-checks, runs user testing and accepts.
