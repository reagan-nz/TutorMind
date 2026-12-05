# Sequence diagrams

These diagrams follow the implementation's main calls and state changes.
Routine construction, repeated getters and collection operations are grouped;
see the [diagram notes](README.md#reading-the-diagrams).

## SD-01 — Startup and load

![Startup](01-startup-restore.svg)

[Source](01-startup-restore.puml). `AutoSaveStore.open()` locks the folder and uses
`ProgressSession`/`ProgressManager` to load validated attempts before replacing the
profile. A missing file starts empty. Bad data needs explicit reset or startup
stops. Startup reset uses only SD-07's storage steps; pages are built afterward.

## SD-02 — Diagnostic

![Diagnostic](02-diagnostic.svg)

[Source](02-diagnostic.puml). `LearningPlan.remainingDiagnostic()` selects missing
IDs from the first two questions per topic. `PracticePanel` locks ordinary practice
until these are submitted. The final answer shows diagnostic scores and unlocks
practice. Diagnostic explanations are not shown immediately.

## SD-03 — Hint and answer submission

![Answer submission](03-answer-and-hint.svg)

[Source](03-answer-and-hint.puml). The engine records Hint use, validates submission,
and calls the concrete `Question.checkAnswer()` implementation. It stores one
immutable Attempt, locks duplicate submission, and returns feedback to the panel.
Saving follows recording, so a failed save does not undo the in-memory answer.

## SD-04 — Recommendations

![Recommendations](04-recommended-practice.svg)

[Source](04-recommended-practice.puml). `LearningPlan` derives priorities and reasons
from history. The engine keeps at most ten distinct questions and reasons for the
round. Next advances this snapshot; starting another round recalculates it.

## SD-05 — Mistake review

![Review](05-mistake-review.svg)

[Source](05-mistake-review.puml). Review filters bank questions using history-derived
pending IDs and sorts high-confidence mistakes first. A new attempt preserves old
records. An unhinted correct answer removes a pending mistake; hinted success does
not. Progress/new review requests recompute the set rather than loading a separate list.

## SD-06 — Save and retry

![Save](06-automatic-save.svg)

[Source](06-automatic-save.puml). The panel callback reaches `MainFrame.saveNow()`,
`AutoSaveStore`, `ProgressSession` and `ProgressManager`. The saved baseline changes
only after successful replacement. Failure retains unsaved memory and exposes Retry.
Store guards may stop the operation before file calls.

## SD-07 — Clear records

![Clear](07-clear-history.svg)

[Source](07-clear-history.puml). After confirmation, save empty history before
clearing memory or its baseline. Failure preserves current records. Success selects
Practice and restarts diagnostic. Startup recovery reuses the storage part of this flow.
