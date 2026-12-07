# Use cases

![Use case diagram](use-cases.svg)

[PlantUML source](use-cases.puml). The diagram shows student learning goals.
Loading, saving, clearing records, and handling save errors are supporting system
flows, so they are documented in the sequence diagrams rather than listed as
separate user goals. Optional Hint extends a practice/review session before
submission and is unavailable during the diagnostic.

## UC-01 — Complete the initial diagnostic

- **Trigger:** The student opens TutorMind with an incomplete diagnostic.
- **Preconditions:** Startup has loaded or initialized the local profile.
- **Flow:** Show the next unanswered question, collect an answer and confidence,
  record and automatically save it, then advance. The final submission shows
  first-assessment topic scores and unlocks practice, regardless of score.
- **Alternatives:** A blank answer creates no record. Hints and ordinary practice
  controls remain disabled. Reopening resumes the next missing question. A storage
  error is shown without dropping the in-memory attempt.
- **Result:** Ten fixed diagnostic attempts can be resumed. Their results remain
  separate from later practice for the diagnostic summary. Immediate per-question
  explanations are withheld in this mode.

## UC-02 — Practice Java/OOP questions

- **Trigger:** The student starts Standard or Weak Topics practice, optionally
  selecting a topic.
- **Preconditions:** The initial diagnostic is complete.
- **Flow:** Build a round, answer each question with a confidence rating, optionally
  view a hint, receive immediate feedback, and advance. Standard practice uses the
  bank or selected topic. Weak Topics orders unseen topics before lower-accuracy
  topics and disables the topic picker.
- **Alternatives:** Invalid or missing answers create no record. Duplicate
  submissions are blocked. Changing mode/restarting discards unsubmitted input but
  retains saved attempts. An exhausted round has no active question.
- **Result:** Each submitted attempt updates shared history, summary statistics,
  and automatic local saving. See [SD-03](03-answer-and-hint.svg).

## UC-03 — Follow recommended practice

- **Trigger:** The student starts Recommended practice.
- **Preconditions:** The initial diagnostic is complete; otherwise the panel
  redirects to it.
- **Flow:** Rank high-confidence mistakes, other pending mistakes, hint-assisted
  successes, and uncertain unhinted successes. Fill remaining places from unseen
  or weaker topics, preferring unattempted questions and topic variety. Keep up to
  ten questions with visible reasons, then answer them as in UC-02.
- **Alternatives:** If there are no targeted questions, the round uses eligible
  filler questions. A running round is not reordered after each answer; a new round
  recalculates it.
- **Result:** A short practice round reflects the history at the time it starts.
  See [SD-04](04-recommended-practice.svg).

## UC-04 — Review mistakes

- **Trigger:** The student starts Mistake Review, optionally filtered by topic.
- **Preconditions:** The initial diagnostic is complete.
- **Flow:** Derive pending question IDs from attempt history, prioritize
  high-confidence mistakes, and present each question once. Record and save review
  attempts with immediate feedback.
- **Alternatives:** Empty review shows an empty/completed state. Wrong answers stay
  pending; hinted success leaves an existing mistake pending; a correct answer
  without a hint clears it. Save errors keep the attempt in memory and report the
  unsaved state.
- **Result:** The review list is derived again from history when requested; old
  attempts are retained. See [SD-05](05-mistake-review.svg).

## UC-05 — View progress

- **Trigger:** The student opens Progress.
- **Preconditions:** TutorMind has started; empty or incomplete history is allowed.
- **Flow:** Read the shared profile and show overall/topic performance, confident
  mistakes, diagnostic results, recommendation reasons, and attempt history.
- **Alternatives:** Empty history shows no data; long content can be scrolled. The
  view is read-only and does not submit an answer or reset the current question.
- **Result:** The student can see the basis for review and recommendations.
  Accuracy describes recorded answers, not measured mastery.

## Supporting flows

Starting TutorMind restores saved attempts before selecting the diagnostic or
recommended practice. Each valid submission is saved automatically. The app also
offers an explicit, confirmed Clear All action and a retry after save failure.
These are supporting controls rather than standalone student learning goals;
their state changes are shown in [SD-01](01-startup-restore.svg),
[SD-06](06-automatic-save.svg), and [SD-07](07-clear-history.svg).
