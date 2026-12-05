# Use cases

![Use case diagram](use-cases.svg)

[PlantUML source](use-cases.puml). The actor is Student. Loading, saving and rule
calculation happen inside the app. Optional Hint extends practice/review before
submission; it is disabled during the diagnostic.

## UC-01 — Launch or resume

- **Trigger:** Student starts TutorMind on a graphical desktop.
- **Preconditions:** Supported JDK and accessible progress folder.
- **Flow:** Acquire the writer lock, validate/load any saved history, create the
  shared profile and pages, then resume diagnostic or open recommended practice.
- **Alternatives:** No file starts an empty profile. An unavailable lock/folder
  stops startup. A bad saved file requires explicit reset; declining retains it.
- **Result:** Pages share one profile. Unsubmitted choices and ordinary round
  position are not restored. See [SD-01](01-startup-restore.svg).

## UC-02 — Complete the initial diagnostic

- **Trigger:** Startup finds an incomplete diagnostic.
- **Preconditions:** Fewer than ten fixed diagnostic IDs have submitted records.
- **Flow:** Display the next unanswered question, collect answer and Confidence,
  record/save one diagnostic attempt, then advance. The final submission shows
  first-assessment topic scores and unlocks practice, regardless of score.
- **Alternatives:** Blank answers create no record. Hint, restart and normal mode
  controls are disabled. Reopening resumes the next missing ID. Save errors use UC-09.
- **Result:** One diagnostic record per fixed question. Practice does not rewrite
  diagnostic results. The Practice panel withholds per-question explanations;
  Progress can still show partial counts. See [SD-02](02-diagnostic.svg).

## UC-03 — Practice standard or weak-topic questions

- **Trigger:** Student selects Standard practice or Weak topics first.
- **Preconditions:** Diagnostic complete.
- **Flow:** Build a fixed round, collect answer and Confidence, optionally show a
  Hint, grade/record the answer, show feedback, save, and advance. Standard has
  50 questions or ten for one topic; Weak mode groups the full bank by unseen then
  lower-accuracy topics and disables the Topic picker.
- **Alternatives:** Invalid answers create no record; duplicate submission is
  blocked. Restart/mode changes discard unsubmitted input but retain history.
  An exhausted round disables answer actions. Save errors use UC-09.
- **Result:** No duplicate questions within a round. See [SD-03](03-answer-and-hint.svg).

## UC-04 — Follow recommended practice

- **Trigger:** Student selects Start recommended practice or its mode.
- **Preconditions:** Diagnostic complete; otherwise the panel redirects to diagnostic.
- **Flow:** Prioritize high-confidence mistakes, other pending mistakes, Hint-assisted
  success, then uncertain unhinted success. For uncertain success, choose a different
  same-topic question unless later consolidated. Fill remaining places using unseen/
  weaker topics, preferring unattempted questions and one per topic per pass.
  Store at most ten distinct questions and their reasons, then practice as in UC-03.
- **Alternatives:** No targeted mistakes still allows practice using filler questions.
  A later correct, unhinted answer in the same topic with SOMEWHAT_SURE/VERY_SURE
  resolves an uncertainty suggestion. A running round is not reordered after each answer.
- **Result:** Questions have visible selection reasons. Restart recomputes the round.
  See [SD-04](04-recommended-practice.svg).

## UC-05 — Review mistakes

- **Trigger:** Student selects Mistake review, optionally with a Topic filter.
- **Preconditions:** Diagnostic complete. The pending list may be empty.
- **Flow:** Derive pending IDs from history, filter bank questions and prioritize
  high-confidence mistakes. Present each once. Record/save review answers with
  immediate feedback; derive pending IDs again when Progress opens or review restarts.
- **Alternatives:** Empty review shows a completed state. Wrong answers remain
  pending. Hinted success retains an existing mistake; an independent correct
  answer removes it in any mode. Save errors use UC-09.
- **Result:** Old attempts remain unchanged; pending IDs have no duplicates.
  See [SD-05](05-mistake-review.svg).

## UC-06 — Request a hint

- **Trigger:** Student selects Show hint.
- **Preconditions:** Current non-diagnostic question exists and is unsubmitted.
- **Flow:** Set `usedHint=true`, display the pre-written hint, and disable repeated
  Hint clicks. A later submission records the flag without a score penalty.
- **Alternatives:** Diagnostic, submitted and empty rounds disable Hint. Viewing
  a hint alone creates no attempt. Next/new round resets its temporary state.
- **Result:** The hint belongs to the current question; it is saved only with a
  submitted attempt. See [SD-03](03-answer-and-hint.svg).

## UC-07 — View progress

- **Trigger:** Student opens Progress.
- **Preconditions:** Startup succeeded; empty/incomplete history is allowed.
- **Flow:** Read the shared profile to display overall/topic accuracy, confident
  mistakes, pending IDs, diagnostic scores and attempt flags. After diagnostic,
  show recommendation IDs and reasons.
- **Alternatives:** Empty history shows no data. Long content scrolls; tables are
  read-only. Opening the tab does not submit an answer or reset the question.
- **Result:** Records are unchanged. Accuracy includes diagnostic, review and Hint
  attempts; it describes recorded performance, not measured mastery.

## UC-08 — Clear learning records

- **Trigger:** Student selects Clear all learning records.
- **Preconditions:** The app holds the writer lock. Reset is also offered during
  startup recovery if a file cannot be loaded.
- **Flow:** Ask for confirmation, atomically save empty history, then clear memory
  and the saved baseline. Reset temporary inputs, restart diagnostic, refresh
  Progress and select Practice.
- **Alternatives:** Declining changes nothing. Failed saving keeps current records.
  A second writer cannot reset a locked profile.
- **Result:** Both histories are empty; practice stays locked until diagnostic
  completion. The reset persists after reopening. See [SD-07](07-clear-history.svg).

## UC-09 — Retry failed saving

- **Trigger:** Student selects Retry save after an automatic save error.
- **Preconditions:** Current history differs from the saved baseline.
- **Flow:** Keep unsaved history in memory. After the storage problem is fixed,
  save the current snapshot and update status/baseline on success.
- **Alternatives:** Another failure reports unsaved state without duplicating
  attempts. Closing first retries saving; if that fails, closing requires explicit
  discard confirmation. Declining keeps the app open.
- **Result:** The snapshot is saved; Retry is disabled until another unsaved change.
  See [SD-06](06-automatic-save.svg).
