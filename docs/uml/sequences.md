# Sequence diagram walkthroughs

These diagrams describe actual source methods in the frozen implementation.
Participants are class roles; pure getter/collection operations are grouped, not
an exhaustive line-by-line trace. Error handling and observable state changes are
shown explicitly. See the [modeling conventions](README.md#modeling-conventions).

## SD-01 — Startup, load and recovery

![Startup and restore](01-startup-restore.svg)

[Source](01-startup-restore.puml). Entry: `Main.main()` → `MainFrame` constructor →
`AutoSaveStore.open()`. A valid saved list passes through `ProgressSession.load()`
and `ProgressManager.load()` before `StudentProfile.replaceAttempts()`. Missing
history starts empty. The writer lock is held even after a corrupt-file load
failure so only the owning app can explicitly reset it. Decline/error aborts startup.
Recovery reuses the **store/session part** of SD-07; pages are only constructed afterward.

## SD-02 — Initial diagnostic and resume

![Diagnostic](02-diagnostic.svg)

[Source](02-diagnostic.puml). `PracticePanel` checks `LearningPlan.diagnosticComplete()`;
`TutorEngine.startDiagnostic()` snapshots `remainingDiagnostic()`. Diagnostic IDs
are the first two bank questions per Topic. Only saved attempts with `diagnostic=true`
count toward completion. On the final submission, the panel advances the engine and
shows first-assessment scores. Normal controls unlock without a pass-score threshold.
The panel does not show each diagnostic explanation immediately; this is a Proposal
coverage difference, not a feature claimed to match the original wording.

## SD-03 — Hint, submit, feedback and recording

![Answer and hint](03-answer-and-hint.svg)

[Source](03-answer-and-hint.puml). `TutorEngine.showHint()` marks a transient flag;
`submitAnswer()` validates and invokes concrete `Question.checkAnswer()` through
the common abstract type. It creates one immutable `Attempt`, records it, then
locks further submission. Normal practice shows feedback before invoking the save
callback. The attempt exists in memory even if the subsequent save fails.

## SD-04 — Recommendation snapshot

![Recommended practice](04-recommended-practice.svg)

[Source](04-recommended-practice.puml). The panel guards diagnostic completion before
`TutorEngine.startRecommended()`. `LearningPlan.recommendations()` derives reasons
and priorities from history. It returns no more than ten distinct questions.
The engine stores questions and reasons for the round. `nextQuestion()` only
advances that snapshot; it does not dynamically rerank after each answer.

## SD-05 — Mistake review and resolution

![Mistake review](05-mistake-review.svg)

[Source](05-mistake-review.puml). `startReview()`/`startReview(topic)` combines bank
candidates with `StudentProfile.getReviewQuestionIds()`, then applies
`LearningPlan.reviewPriority()`. A submission adds another attempt; it does not
edit/delete previous attempts or persist an independently maintained review list.
Opening Progress (through MainFrame's tab listener) or requesting a new review
round recomputes pending IDs. Wrong answers remain; hinted success does not remove
an existing mistake; an unhinted correct answer removes it in any practice mode.

## SD-06 — Automatic save, failure and retry

![Automatic save](06-automatic-save.svg)

[Source](06-automatic-save.puml). The panel's `onAttempt` callback calls
`MainFrame.saveNow()` → `AutoSaveStore.save()` → `ProgressSession.save()` →
`ProgressManager.save()`. The saved baseline updates only after file replacement
succeeds. Failure retains memory and the old baseline, displays an error and
allows retry. Retry saves the current snapshot without recording another attempt.
Guard failures in AutoSaveStore can short-circuit before manager/file calls.

## SD-07 — Clear all records

![Clear records](07-clear-history.svg)

[Source](07-clear-history.puml). The learner must confirm before `AutoSaveStore.clear()`.
`ProgressSession.clear()` asks the manager to save an empty list **before** clearing
memory or the baseline. If saving fails, current records are retained. Success
restarts diagnostic, resets temporary UI state, refreshes Progress, and selects
Practice. Startup recovery uses the same atomic storage operation before pages exist.
