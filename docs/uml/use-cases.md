# Use cases — implemented system

![UML use case diagram](use-cases.svg)

[Editable PlantUML source](use-cases.puml). The only human actor is **Student**.
The system boundary is the local single-user TutorMind application. File loading,
automatic saving and rule calculation are internal behavior, not additional human
actors. Optional hints extend practice/recommended/review sessions before submission;
they do not extend the mandatory diagnostic, where Hint is disabled.

These descriptions document the actual frozen implementation. They do not silently
resolve the Proposal differences listed in [Proposal coverage](../proposal-coverage.md).
The application has Practice and Progress tabs and navigation within Practice; it
does not have a separate Home/Main Menu view.

## UC-01 — Launch or resume TutorMind

- **Actor / trigger:** Student starts the Java application.
- **Preconditions:** Supported JDK and graphical desktop; local folder is accessible.
- **Main flow:** (1) `Main` constructs `MainFrame` on the Swing event thread.
  (2) `AutoSaveStore.open()` acquires the writer lock. (3) If a file exists,
  `ProgressSession.load()` obtains a fully validated history from `ProgressManager`
  and replaces the profile. (4) `PracticePanel` checks diagnostic completion.
  (5) It resumes missing diagnostic IDs or opens a new recommended round.
- **Alternatives / errors:** No file means empty history. A second writer or
  inaccessible folder stops startup. An invalid/unreadable saved file is not
  overwritten silently: with the lock held, Student may explicitly reset it;
  declining or failed reset stops startup and leaves the existing file intact.
- **Success postcondition:** Shared profile and pages are initialized. No ordinary
  round cursor or unsubmitted selection is restored. Diagnostic completion is
  derived from saved diagnostic IDs, not a separate flag.
- **Evidence:** `AutoSaveStoreTest`, `LearningPlanTest`, `PracticePanelTest`.
- **Sequence:** [SD-01](01-startup-restore.svg), [SD-02](02-diagnostic.svg).

## UC-02 — Complete the initial diagnostic

- **Actor / trigger:** Student starts/resumes an incomplete initial diagnostic.
- **Preconditions:** Startup succeeded; fewer than all ten fixed diagnostic IDs
  have a submitted diagnostic attempt. Each Topic contributes its first two bank questions.
- **Main flow:** (1) Display the next unanswered diagnostic question. (2) Student
  selects an answer and Confidence. (3) Validate and record one `Attempt` with
  `diagnostic=true`, no hint and no review flag. (4) Show answer-received feedback,
  lock duplicate submission, and automatically save. (5) Student advances while
  questions remain. (6) The final submission displays first-assessment Topic scores
  and unlocks practice selection and Start recommended practice.
- **Alternatives / errors:** Blank selection does not record/save anything. Hints,
  restart and normal practice-mode/topic controls are disabled. Exit/reopen resumes
  missing IDs without repeating recorded diagnostic attempts. Save failure follows UC-09.
- **Success postcondition:** Exactly one diagnostic record per fixed ID; normal
  practice is unlocked regardless of score. Later practice does not rewrite first-assessment results.
- **Feedback boundary:** The Practice panel does **not** show immediate per-question
  correctness/explanations during diagnostic. Progress can show derived partial
  counts/history while it is in progress; this is not a sealed examination mode.
- **Evidence:** `LearningPlanTest`, `PracticePanelTest`, `AutoSaveStoreTest`.
- **Sequence:** [SD-02](02-diagnostic.svg).

## UC-03 — Practice standard or weak-topic questions

- **Actor / trigger:** Student selects Standard practice or Weak topics first.
- **Preconditions:** Diagnostic complete; app initialized.
- **Main flow:** (1) Select a mode; Standard allows All topics or one Topic.
  (2) Create a fixed round: 50 total/10 per Topic in Standard, or the full bank
  grouped by unseen then lower-accuracy Topics in Weak mode. (3) Student selects
  answer and Confidence, optionally requests Hint, and submits. (4) Validate,
  grade polymorphically, record once, show immediate correctness and conceptual
  explanation, refresh statistics and save. (5) Next advances until exhaustion.
- **Alternatives / errors:** Blank/invalid input creates no attempt; duplicate
  submission is blocked. Weak mode disables Topic selection. Restart/mode change
  abandons unsubmitted input but preserves submitted history. No current question
  means answer/Hint/Next actions are disabled. Save failure follows UC-09.
- **Success postcondition:** Submitted attempts remain in chronological history;
  each bank question appears at most once within that round. A new round recomputes ordering.
- **Evidence:** `TutorEngineTest`, `TutorFeaturesTest`, `PracticePanelTest`.
- **Sequence:** [SD-03](03-answer-and-hint.svg).

## UC-04 — Follow recommended practice

- **Actor / trigger:** Student chooses Start recommended practice or Recommended practice mode.
- **Preconditions:** Diagnostic complete. Before completion, `startRound()` redirects
  to diagnostic; the user-facing selection controls are disabled.
- **Main flow:** (1) `LearningPlan` derives latest attempts and pending mistakes.
  (2) Prioritize high-confidence mistakes, other pending mistakes, hint-assisted
  successes, then uncertain unhinted successes needing a different same-Topic
  question. (3) Fill remaining places from unseen/weak Topics, preferring unattempted
  questions and alternating Topics per pass. (4) Deduplicate and take at most ten.
  (5) Engine snapshots questions and reasons. (6) Student practices as in UC-03.
- **Alternatives / errors:** No targeted mistakes does not block practice: filler
  questions are still offered. A later independent correct answer in the same Topic
  with SOMEWHAT_SURE/VERY_SURE can resolve an uncertainty-consolidation suggestion.
  New history does not reorder an already-running round. Errors follow UC-03/09.
- **Success postcondition:** Each displayed question has a selection reason; no
  duplicate IDs within the recommendation round. No claim of measured mastery is made.
- **Evidence:** `LearningPlanTest`, `PracticePanelTest`.
- **Sequence:** [SD-04](04-recommended-practice.svg).

## UC-05 — Review mistakes

- **Actor / trigger:** Student selects Mistake review, optionally filtering Topic.
- **Preconditions:** Diagnostic complete; app initialized. Pending mistakes may be empty.
- **Main flow:** (1) Derive pending IDs by scanning history. (2) Filter bank candidates
  and prioritize those whose most recent wrong answer had VERY_SURE confidence.
  (3) Snapshot each pending question once. (4) Student answers with optional Hint.
  (5) Record a new review attempt; show feedback and save. (6) Advance until the snapshot is exhausted. Pending IDs are recomputed when
  Progress is opened or a new review snapshot is requested.
- **Alternatives / errors:** Empty review is a normal completed/empty state. A wrong
  answer remains pending; a hinted correct answer leaves an existing mistake pending.
  A correct answer without a hint removes that pending ID. The same resolution
  rule applies to independent correct answers in other modes. UC-09 covers save failure.
- **Success postcondition:** Old attempts are not deleted or rewritten. The pending
  set is deduplicated and derived from all historical attempts; restart refreshes the round.
- **Evidence:** `TutorFeaturesTest`, `StudentProfileTest`, `PracticePanelTest`.
- **Sequence:** [SD-05](05-mistake-review.svg).

## UC-06 — Request a hint

- **Actor / trigger:** Student selects Show hint before submitting a practice/review answer.
- **Preconditions:** Current non-diagnostic question exists and is not submitted.
- **Main flow:** (1) Engine marks `usedHint=true`. (2) Return the question's pre-written
  hint. (3) UI displays it and disables repeated Hint clicks. (4) A later submitted
  attempt records the flag without reducing its correctness score.
- **Alternatives / errors:** Diagnostic, submitted and exhausted states reject/disable
  Hint. Viewing a hint without submitting creates no history entry. Next/new round
  resets transient Hint state. Repeated engine hint requests before submission are idempotent.
- **Success postcondition:** Hint is visible for the current question; the flag is
  persisted only if the Student submits that question.
- **Evidence:** `TutorFeaturesTest`, `PracticePanelTest`.
- **Sequence:** [SD-03](03-answer-and-hint.svg).

## UC-07 — View progress and learning priorities

- **Actor / trigger:** Student opens the Progress tab.
- **Preconditions:** Startup succeeded. Empty or incomplete diagnostic history is allowed.
- **Main flow:** (1) Refresh from the same shared `StudentProfile`. (2) Display
  overall/Topic correctness, confident mistakes and pending IDs. (3) Display first
  diagnostic results and, after completion, recommended question IDs with reasons.
  (4) Display chronological attempts with Confidence, Hint, Review and Diagnostic flags.
- **Alternatives / errors:** Empty history shows no data rather than a measured zero
  score. Large history/recommendation content scrolls. Tables are read-only. Selecting
  Progress does not submit a response or reset the current question.
- **Success postcondition:** No learning records change. Accuracy includes all valid
  diagnostic, review and hinted submissions; it is not an independently measured mastery score.
- **Evidence:** `ProgressPanelTest`, `StudentProfileTest`, `LearningPlanTest`.
- **Sequence support:** Profile derivation in SD-03/05; state described in class diagram.

## UC-08 — Clear all learning records

- **Actor / trigger:** Student selects Clear all learning records and sees confirmation.
- **Preconditions:** The app owns the writer lock. Also available as explicit startup
  recovery when a saved file cannot be loaded and the lock was acquired.
- **Main flow:** (1) Explain that reset cannot be undone. (2) Student confirms.
  (3) Atomically write empty history. (4) Only on success, replace memory and saved
  baseline with empty lists. (5) Reset transient answer/Hint state, restart the
  mandatory diagnostic, refresh Progress and select Practice.
- **Alternatives / errors:** Decline/close confirmation changes nothing. Failed empty
  save preserves current memory/baseline and displays an error. A second writer
  cannot use reset to bypass another app's file lock.
- **Success postcondition:** The saved and current histories are empty; normal
  practice is locked until diagnostic completion. Reopening retains this reset.
- **Evidence:** `AutoSaveStoreTest`, `PracticePanelTest`.
- **Sequence:** [SD-07](07-clear-history.svg).

## UC-09 — Retry saving after a storage failure

- **Actor / trigger:** Student selects Retry save after an automatic save failed.
- **Preconditions:** The app is running; current memory differs from the saved baseline.
- **Main flow:** (1) Retain the full current history after the error. (2) Student fixes
  the local storage issue and requests retry. (3) Save the current snapshot atomically.
  (4) Update baseline/status only after success.
- **Alternatives / errors:** Repeated failure shows the error and unsaved state without
  creating another Attempt. Closing with dirty history first retries saving; after
  failure, the Student must explicitly confirm discarding unsaved records to close.
  Declining discard keeps the app open. There is no silent non-atomic overwrite fallback.
- **Success postcondition:** Current history is persisted exactly once as a snapshot,
  not duplicated as extra attempts; Retry becomes disabled when nothing is dirty.
- **Evidence:** `AutoSaveStoreTest`, `ProgressSessionTest`, desktop failure/retry check.
- **Sequence:** [SD-06](06-automatic-save.svg).
