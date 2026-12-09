# Proposal coverage

How each item of the approved **TutorMind: Rule-based Tutor** proposal is implemented.

| ID | Proposal item | Implementation |
|---|---|---|
| P01 | Java Swing program | `MainFrame` with three views. |
| P02 | Foundational topics: Encapsulation, Inheritance, Polymorphism, Static vs. Instance, Object References | `Topic`; ten questions per topic (50 in total). |
| P03 | Local question bank: conceptual, code-output prediction, error detection | `QuestionBank`, `ExtraQuestions` (e.g. POL-01, REF-03, STA-09, POL-05); code examples are compile-checked by `ConceptExamplesTest`. |
| P04 | Multiple-choice and true/false questions | Abstract `Question` with `MultipleChoiceQuestion` and `TrueFalseQuestion` (25 each). |
| P05 | Optional pre-written hints before answering | `TutorEngine.showHint()` in all practice and review modes (not in the short diagnostic baseline). |
| P06 | Immediate conceptual explanations upon submission | `PracticePanel.submit()` shows the result and explanation after every answer, diagnostic included. |
| P07 | Confidence rating before submitting | `Confidence`; the panel requires a rating before an `Attempt` is recorded. |
| P08 | Per-topic tracking; more practice in weaker areas | `StudentProfile.getTopicProgress()`, `LearningPlan.weakTopicOrder()`, recommended practice. |
| P09 | Mistake log for targeted review | `StudentProfile.getReviewQuestionIds()`, `TutorEngine.startReview(...)`. |
| P10 | Overall and per-topic performance breakdown | `ProgressPanel`; summary line on `HomePanel`. |
| P11 | Save and load progress locally | `ProgressRepository`, `ProgressManager`, `ProgressSession`, `AutoSaveStore`. |
| P12 | Question hierarchy (inheritance and polymorphism) | `Question` defines prompt, topic, hint, explanation and abstract evaluation methods. |
| P13 | StudentProfile encapsulates topic progress, attempts and review list | Private attempt history; `TopicProgress` and the review list are derived from it. |
| P14 | QuestionBank, TutorEngine, ProgressManager responsibilities | As proposed; `LearningPlan` holds the selection rules used by `TutorEngine`. |
| P15 | Separate views for main menu, practice/review sessions and progress summary | `HomePanel` (Main Menu), `PracticePanel`, `ProgressPanel`. |
| P16 | Use case diagram with descriptions, sequence diagrams, class diagram | [UML documentation](uml/README.md) and the final report PDF. |
| P17 | Functional implementation and traceable Git history | Maven project, 121 JUnit tests, incremental commits. |

## Additions beyond the proposal

- A 10-question diagnostic (two per topic) gives the first recommendations a baseline.
- Recommended practice explains why each question was chosen.
- Saving is automatic after every answer, with a Retry button if writing fails.
