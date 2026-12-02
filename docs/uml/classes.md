# Implemented classes — Day 2

```mermaid
classDiagram
    Question <|-- MultipleChoiceQuestion
    Question <|-- TrueFalseQuestion
    Question --> Topic
    QuestionBank o-- Question
    Main ..> MainFrame
    MainFrame *-- PracticePanel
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
        +getCurrentQuestion() Optional~Question~
        +submitAnswer(String, Confidence) Attempt
        +nextQuestion()
    }
    class StudentProfile {
        +recordAttempt(Attempt)
        +getAttemptHistory() List~Attempt~
        +getTopicProgress(Topic) TopicProgress
        +getOverallProgress() TopicProgress
    }
```

The engine validates before recording and blocks duplicate submission in a round.
TopicProgress is a derived immutable snapshot. Attempt history is the single
source of truth. Switching topic or restarting preserves in-memory history.
No persistence, adaptive selection, hints, or mistake-review workflow exists yet.
