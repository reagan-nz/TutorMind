# Sequence diagrams

One diagram per use case plus two supporting flows. Sources are the `.mmd` files
(Mermaid); every message is a method in the Java code.

| Diagram | Use case | Main calls |
|---|---|---|
| [SD-01](SD01-diagnostic.svg) | UC-01 Complete initial diagnostic | `startRecommendedPractice()`, `diagnosticComplete()`, `startDiagnostic()`, `diagnosticSummary()` |
| [SD-02](SD02-practice.svg) | UC-02 Practice questions by topic | `startWeakTopics()` / `startTopic(topic)` / `startAll()`, `weakTopicOrder()`, `getAnswerKeys()` |
| [SD-03](SD03-recommended.svg) | UC-03 Follow recommended practice | `startRecommended()`, `recommendations()`, `reviewPriority(id)`, `getRecommendationReason()` |
| [SD-04](SD04-review.svg) | UC-04 Review mistakes | `startMistakeReview()`, `startReview(...)`, `getReviewQuestionIds()` |
| [SD-05](SD05-progress.svg) | UC-05 View progress summary | `openProgress()`, `ProgressPanel.refresh()`, `getTopicProgress(topic)` |
| [SD-06](SD06-answer.svg) | UC-06 Answer question, UC-07 Request hint | `showHint()`, `submitAnswer(...)`, `isValidAnswer`, `normalizeAnswer`, `checkAnswer`, `recordAttempt` |
| [SD-07](SD07-clear.svg) | UC-08 Clear learning records | `AutoSaveStore.clear()`, `ProgressSession.clear(file)`, `replaceAttempts(...)` |
| [SD-08](SD08-startup.svg) | Startup (supporting) | `new MainFrame()`, `open()`, `load(file)`, `replaceAttempts(...)` |
| [SD-09](SD09-save.svg) | Automatic save (supporting) | `saveNow()`, `save()`, `save(target, snapshot)`, `showFailure(...)` |
