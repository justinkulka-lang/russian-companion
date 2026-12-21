# Windows premium learning specification — W-M2

Scope: only the existing nominative adjective patterns in Unit 7. The following requirements govern the approved backlog. This is the learning specification, not a release approval. Content stays within the packaged `app/src/main/assets/lessons/unit-07.md`.

## Learning sequence

| Step | Learner experience | Required behavior |
| --- | --- | --- |
| Learn | Understand how the noun determines the column and adjective determines the row | Show the four columns, dictionary cue, stress and ending; select a row/column and see the existing model. Plain English explanations, exact Russian source forms |
| Compare | Practice changing an ending with help | Multiple guided comparisons covering all three rows and target columns, immediate explanation and retry, no score inflation |
| Practice | Type the adjective only | 12 original shuffled items, no answer reveal before check, optional hint counted as help. Correct spelling with optional stress; explicitly misplaced stress gets separate feedback. Empty and Latin/mixed slips do not consume a first attempt |
| Repair | Understand each miss | Use the actual known same-adjective form or a neutral spelling cue; show the exact required form, target and rule. Wrong answers return after the first pass. Separate guided retry, attempted, first-right and corrected indicators |
| Recall | Test again after five minutes from practice completion including repairs | Reserve three existing unseen adjective answers and two existing recombined phrases with familiar adjective forms, distinct reporting. No answers exposed before check. Track pre-recall Learn/Compare visits, per-item help, repeat status. One recall per open window. Do not present this as a retention or proficiency measurement |
| Results | Understand what happened and next actions | Exact counts and denominators, clear labels for assistance and recall exposure, observed elapsed time, corrections, known coverage gap and skip/restart behavior |

## Safety and content invariants

- Only Russian already present in the packaged lesson. Preserve stress, ё, source punctuation and letter identity. Do not generate new Russian inflections or combine words into new unseen phrases. New Russian material requires separate content approval and validation. English explanations must accurately describe the fixed example, without copying Penguin.
- No unrelated spelling topics, prepositional, accusative, adverbs, demonstratives, other lessons or languages. The three teaching rows cover the original table; acknowledge that broader spelling rules exist. Do not teach false universal rules.
- The three reserved examples from WIN-03 are distinct from the teaching answer forms. The two extra familiar-form phrases authorized in WIN-10 differ in noun context but share adjective answers with teaching. Report these groups separately. Coverage is limited; masculine answers equal the dictionary cue and no new soft-row phrase is available from the approved lesson examples. Do not synthesize additional coverage.
- Core Kotlin owns grading and state. No runtime AI, network, user accounts, downloads, telemetry, databases, new dependencies or speech/open-answer scoring. All data ephemeral and no personal activity logged to Git.
- Keep original first-pass score immutable after a miss, separate from repairs. A checked response cannot change on a page switch. Explicit hint/help before checking counts as assistance. A pre-recall rule visit does not change first-attempt counts; disclose it separately, including on results. Describe observed behavior only, never infer absence of outside help.
- Show valid and useful denominators, neutral "no answers" for empty subsets, no proficiency claim or percent without denominator. Study duration is elapsed in the open app, with the five-minute break separate; do not label elapsed time as active engagement.
- Desktop: visible next action, clear focus, keyboard access without mouse, no focus trap, appropriate screen reader semantics, scroll at minimum 750 × 490 and useful larger 1440 × 900 layout. Support scale where supported; report unverified physical display/accessibility evidence. Maintain existing shortcuts and valid text input with Russian layout.
- Restart clears prior in-memory scores only with clear user action; shutting the app clears state. A restarted practice session does not earn a second fresh recall within that window.

## Verification

Each task preserves all existing requirements, tests and scope checks. Test the task-specific edge cases in the backlog. Run the documented Windows build and packaged check at both sizes; check the Android release fingerprint and generated assets. Check code paths for absence of network or persistence. Do not replace a behavioral assertion with a weaker one. Preserve evidence and actual limitations in queue handoffs. The completed app is a developer pilot, awaiting independent review and owner acceptance.

## Audit-return clarification (2026-12-21)

The optional recall F5 hint and visible hint button may reveal only the category/row, mark that first response assisted and appear in its actual group counts. Pre-recall activity stays separately disclosed. See WINDOWS_CORRECTIVE_BACKLOG.md for exact H1–H4 and M6 acceptance checks; these clarify existing W-M2 requirements and do not authorize new learning scope.
