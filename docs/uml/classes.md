# Implemented learning-loop classes

![Full UML class diagram](classes.svg)

[Editable PlantUML](classes.puml). Open the SVG directly to zoom. It covers all
19 top-level application types plus nested `LearningPlan.Recommendation`; JFrame
and JPanel are explicitly marked as external Swing types. Constructors, routine
widget fields and implicit record accessors are omitted where noted.

## Responsibilities

| Package / type | Responsibility |
|---|---|
| `tutormind.Main` | Start the frame on Swing's event thread; report startup I/O failure. |
| `model.Question` | Immutable shared question definition and abstract validation/grading contract. |
| `model.MultipleChoiceQuestion` | Immutable choices, A-Z answer-label validation and grading. |
| `model.TrueFalseQuestion` | Strict true/false answer validation and grading. |
| `model.Topic` | The five supported OOP topics. |
| `model.Confidence` | Three learner-reported confidence levels. |
| `model.Attempt` | Immutable submission, outcome, confidence and hint/review/diagnostic flags. |
| `model.TopicProgress` | Immutable derived counts and accuracy calculation. |
| `model.StudentProfile` | Encapsulate history; derive statistics and pending-review IDs. |
| `core.QuestionBank` | Manage local questions, ID lookup, Topic filtering and unique IDs. |
| `core.ExtraQuestions` | Package-private factory for additional built-in question definitions. |
| `core.TutorEngine` | Own current-round snapshot, cursor, Hint/submission state; validate and record answers. |
| `core.LearningPlan` | Derive diagnostic coverage and explainable recommendation/review priorities. |
| `core.LearningPlan.Recommendation` | Immutable question/priority/reason returned by selection. |
| `core.ProgressSession` | Track saved history baseline; update it only after successful save/load/clear. |
| `storage.ProgressManager` | Validate versioned text files against the bank; bounded reading and atomic writing. |
| `storage.AutoSaveStore` | Fixed-path startup load, save/clear operations and single-writer lock lifecycle. |
| `ui.MainFrame` | Compose shared objects/pages; wire save/reset/status/error/close actions. |
| `ui.PracticePanel` | Collect inputs, gate diagnostic mode, display questions/feedback and invoke save callback. |
| `ui.ProgressPanel` | Read-only shared-history statistics, diagnostic scores and recommendation/history views. |

## Simplified dependency overview

```mermaid
classDiagram
    Question <|-- MultipleChoiceQuestion
    Question <|-- TrueFalseQuestion
    Question --> Topic
    QuestionBank o-- Question
    Main ..> MainFrame
    MainFrame *-- PracticePanel
    MainFrame *-- ProgressPanel
    MainFrame *-- AutoSaveStore
    AutoSaveStore *-- ProgressSession
    PracticePanel --> LearningPlan
    ProgressPanel --> LearningPlan
    TutorEngine --> LearningPlan
    LearningPlan --> QuestionBank
    LearningPlan --> StudentProfile
    ProgressSession --> StudentProfile
    ProgressSession --> ProgressManager
    ProgressManager --> QuestionBank
    ProgressPanel --> StudentProfile
    PracticePanel --> TutorEngine
    PracticePanel --> StudentProfile
    TutorEngine --> QuestionBank
    TutorEngine --> StudentProfile
    StudentProfile --> Attempt : history
    StudentProfile ..> TopicProgress
    Attempt --> Confidence
    Attempt --> Topic
    class Question {
        <<abstract>>
        +isValidAnswer(String) boolean
        +checkAnswer(String) boolean
        +getCorrectAnswer() String
    }
    class TutorEngine {
        +startAll()
        +startDiagnostic()
        +startRecommended()
        +startTopic(Topic)
        +startWeakTopics()
        +startReview()
        +startReview(Topic)
        +showHint() String
        +getCurrentQuestion() Optional~Question~
        +submitAnswer(String, Confidence) Attempt
        +nextQuestion()
    }
    class LearningPlan {
        +remainingDiagnostic() List~Question~
        +diagnosticComplete() boolean
        +diagnosticSummary() String
        +recommendations() List~Recommendation~
    }
    class AutoSaveStore {
        +open()
        +save()
        +clear()
        +isDirty() boolean
        +close()
    }
    class ProgressSession {
        +isDirty() boolean
        +save(Path)
        +load(Path)
    }
    class ProgressManager {
        +save(Path, List~Attempt~)
        +load(Path) List~Attempt~
    }
    class StudentProfile {
        +recordAttempt(Attempt)
        +replaceAttempts(List~Attempt~)
        +getAttemptHistory() List~Attempt~
        +getTopicProgress(Topic) TopicProgress
        +getOverallProgress() TopicProgress
        +getReviewQuestionIds() List~String~
    }
```

The engine validates before recording and blocks duplicate submission in a round.
TopicProgress is a derived immutable snapshot. Attempt history is the single
source of truth. Switching topic or restarting preserves in-memory history.
Attempts additionally record usedHint and reviewMode. The engine snapshots weak-topic
and review rounds; review state is derived from history. A correct answer without
a hint resolves an existing mistake. ProgressPanel reads the shared profile on tab
activation. All valid attempts retain the existing accuracy semantics.
LearningPlan derives diagnostic completion and explainable recommendation priorities
from immutable attempts, now including a diagnostic flag. PracticePanel locks mode
selection and hints until the first assessment is complete. TutorEngine continues
to own one fixed, duplicate-free round at a time.

AutoSaveStore loads a single local file, holds a writer lock, and saves after a
submission. ProgressSession updates the saved baseline only after successful I/O.
ProgressManager reads validated versions 1/2 and writes version 2 atomically. A
confirmed reset saves empty history before clearing memory. No database, account
system, server, or statistical learner model is involved.
