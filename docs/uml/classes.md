# Implemented classes — Day 4

```mermaid
classDiagram
    Question <|-- MultipleChoiceQuestion
    Question <|-- TrueFalseQuestion
    Question --> Topic
    QuestionBank o-- Question
    Main ..> MainFrame
    MainFrame *-- PracticePanel
    MainFrame *-- ProgressPanel
    MainFrame --> ProgressSession
    ProgressSession --> StudentProfile
    ProgressSession --> ProgressManager
    ProgressManager --> QuestionBank
    ProgressPanel --> StudentProfile
    PracticePanel --> TutorEngine
    PracticePanel --> StudentProfile
    TutorEngine --> QuestionBank
    TutorEngine --> StudentProfile
    StudentProfile *-- Attempt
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
        +startTopic(Topic)
        +startWeakTopics()
        +startReview()
        +startReview(Topic)
        +showHint() String
        +getCurrentQuestion() Optional~Question~
        +submitAnswer(String, Confidence) Attempt
        +nextQuestion()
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
ProgressManager validates complete versioned attempt files against the current bank,
and atomically replaces files on save. ProgressSession tracks the saved snapshot
and selected path; only a successful operation updates that baseline. Load replaces
history as a whole, then the UI restarts the selected practice mode. Unsaved changes
trigger a Save / Discard / Cancel prompt on close. File errors preserve current state.
