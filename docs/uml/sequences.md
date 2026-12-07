# Sequence diagrams

Each diagram uses the Student as an actor and activation bars for participating
objects. `opt`, `alt`, and `loop` fragments show optional actions, branches, and
repeated questions. Routine construction and getter calls are grouped where they
do not change the behavior being explained.

## SD-01 — Startup and restore

![Startup](01-startup-restore.svg)

[Source](01-startup-restore.puml). Opening the app locks the progress folder and
loads validated attempts before creating the practice views. A missing file starts
an empty profile. Corrupt data needs explicit reset or startup stops.

## SD-02 — Initial diagnostic

![Diagnostic](02-diagnostic.svg)

[Source](02-diagnostic.puml). `LearningPlan.remainingDiagnostic()` selects missing
IDs from the first two questions per topic. The panel resumes from history and
unlocks ordinary practice after the final answer. Explanations are deferred.

## SD-03 — Answer and optional hint

![Answer submission](03-answer-and-hint.svg)

[Source](03-answer-and-hint.puml). For each question, an `opt` fragment handles a
hint, while `alt` fragments distinguish no selection, invalid input, and correct
or incorrect answers. The engine calls the concrete `Question.checkAnswer()`,
records one immutable Attempt, then the UI requests automatic saving. A save failure
does not undo the in-memory attempt.

## SD-04 — Recommendations

![Recommendations](04-recommended-practice.svg)

[Source](04-recommended-practice.puml). `LearningPlan` derives priorities and reasons
from history. The engine keeps at most ten distinct questions for the round. Next
advances this snapshot; starting a new round recalculates it.

## SD-05 — Mistake review

![Review](05-mistake-review.svg)

[Source](05-mistake-review.puml). Review filters bank questions using history-derived
pending IDs and sorts high-confidence mistakes first. A `loop` covers the fixed
review round; Progress is inspected only when the student opens it. An unhinted
correct answer removes a pending mistake, while hinted success does not. History
remains the source of truth.

## SD-06 — Automatic save and retry

![Save](06-automatic-save.svg)

[Source](06-automatic-save.puml). Each valid submission reaches `MainFrame.saveNow()`,
`AutoSaveStore`, `ProgressSession`, and `ProgressManager`. An `alt` fragment shows
success or failure; an `opt` fragment covers a student retry. The saved baseline
changes only after successful replacement.

## SD-07 — Clear records

![Clear](07-clear-history.svg)

[Source](07-clear-history.puml). Clear All is a supporting control, not a separate
learning use case. An `alt` fragment shows cancel versus confirmation, then success
versus failed saving. Empty history is persisted before memory is cleared. Startup
recovery reuses only the storage part of this flow.
