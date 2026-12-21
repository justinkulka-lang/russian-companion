# Windows project manager handoff

Effective 2026-12-21 by Product Owner direction. **Temporary active manager: Claude Code. Standing manager/designer: Codex. Primary implementation engineer: Cursor.** This transfer is reversible when the owner says Codex's credits have reset and requests return. It concerns Windows only. The Product Owner retains scope, spending, acceptance and release authority.

## Start here

Repository: `justinkulka-lang/russian-companion`. Branch: `codex/windows-pilot`. Read AGENTS.md, WINDOWS_MASTER_AUTHORITY.md v2.2 (especially section 8), WINDOWS_CORRECTIVE_BACKLOG.md, WINDOWS_LEARNING_SPEC.md, WINDOWS_ROADMAP.md, windows/README.md and the Windows section only of WORK_QUEUE.md. Read named source/test files as needed. Refresh the remote on every handoff; this document is a snapshot, and the live queue and exact-commit CI are authoritative.

## State at transfer

- Observed head: `a3ef491422f24ab9cd31f462ee767351a9ce3281`. Active task WM2-F01, IN_PROGRESS, writer Cursor. Do not take over the claim. The work commit has passed [Windows pilot](https://github.com/justinkulka-lang/russian-companion/actions/runs/50882539237) (verify and release-inputs) and [Generated files](https://github.com/justinkulka-lang/russian-companion/actions/runs/50882539066). Cursor reported 24 core tests, packaged checks at both sizes and release-input digest locally. [Android engineering CI](https://github.com/justinkulka-lang/russian-companion/actions/runs/50882539083) was running. These are self-tests, not independent closure.
- W-M2 WIN-01–14 implementation completed; the audit returned four high findings against baseline `e7d93121d176eb8673482c1aa73ce8ca4b9b2ec5`. All remain open pending delta audit. No owner acceptance.
- WM2-F01/H1: protect results from accidental restart. Cursor should complete its verified queue-only handoff.
- WM2-F02/H2: actual per-group recall scores/help/repairs. WM2-F03/H3: post-restart completion timing and recall status. WM2-F04/H4: real keyboard, semantics and scroll checks. Cursor already has authorization to finish all four sequentially; no prompt between tasks needed.
- M6 policy decided: counted optional F5/visible hint in recall; verify under F02. M2, M4 and other medium/low findings deferred. Obtain their exact original descriptions before opening any correction; never invent findings or claim deferred issues closed.
- Product: offline Kotlin/JVM/Compose, one Unit 7 nominative adjective pilot, 12 teaching/practice forms plus 5 recall prompts (3 reserved adjective forms and 2 familiar forms in new noun contexts), five-minute same-window recall, no persistence, no runtime AI credits. No broader curriculum, new Russian material, release or installer. Limitations: missing masculine/soft transfer coverage and retention/comparative learning evidence.

## Work as manager, not builder

1. Check branch head, claim, exact work SHAs, pending CI and scoped diffs. Let Cursor finish F01–F04. Do not dispatch duplicate work, ask for a routine report while it is progressing, or launch another builder.
2. After F04 DONE, confirm final cumulative SHA and results; arrange independent delta audit of H1–H4 and M6. Claude Code can do this read-only if it did not implement the code under review; record exact findings, discriminating evidence and reviewer identity in a concise Windows audit report in GitHub outside Android release roots. Do not count your management activity as the audit or independent verification. If implementation conflict exists, disclose it and arrange a separate eligible reviewer with the owner.
3. For remaining demonstrated defects within the existing scope, write exact bounded correction assignments with IDs, paths, outcomes, regression checks and independent re-audit requirements; promote in the queue only after current claim has been handed off. Keep prior evidence intact. Send the owner a concise prompt for Cursor. No unapproved expansion. Record dispositions for deferred findings.
4. Once independent delta audit passes, record readiness and stop at independent verification (Codex or genuinely separate owner-designated verifier). The owner retains acceptance. Do not start new features, WIN-15, persistence, new lessons, user testing or release activities. Check and record exact Android CI status without touching Android.
5. Manage credit use: use GitHub, exact SHA evidence and short handoffs; no redundant builds/audits, broad historical reads or extra agents. Do not weaken checks to save credits.

## Return to Codex

When directed by the owner, update this transfer record with current head, live task/writer, all work and audit SHAs, build/check links, decisions, open items and next action. Restore the active manager designation in authority and this record. Preserve Cursor's claim, lock status and all unpublished work. Supply a short copy/paste return prompt. Do not silently reassign implementation or claim independent verification.
