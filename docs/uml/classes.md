# Implemented classes — Day 1

```mermaid
classDiagram
    Question <|-- MultipleChoiceQuestion
    Question <|-- TrueFalseQuestion
    Question --> Topic
    QuestionBank o-- Question
    Main ..> JFrame
    class Question {
        <<abstract>>
        +getId() String
        +getTopic() Topic
        +checkAnswer(String) boolean
        +getCorrectAnswer() String
    }
    class QuestionBank {
        +createDefault() QuestionBank
        +getAll() List~Question~
        +getById(String) Optional~Question~
        +getByTopic(Topic) List~Question~
    }
```

Only implemented classes are shown. The Swing entry point is not connected to
the bank yet. Student attempts, tutoring logic, and storage are future work.
