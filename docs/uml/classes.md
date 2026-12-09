# Classes

The class diagram is split by package. Grey boxes are classes shown in full in
another diagram.

| Diagram | Contents |
|---|---|
| [CD-0](CD0-packages.svg) | Package overview; dependencies point one way (no cycles) |
| [CD-1](CD1-questions.svg) | `Question` (abstract), `MultipleChoiceQuestion`, `TrueFalseQuestion`, `Topic` |
| [CD-2](CD2-learner.svg) | `StudentProfile`, `Attempt`, `TopicProgress`, `Confidence` |
| [CD-3](CD3-engine.svg) | `TutorEngine`, `LearningPlan`, `LearningPlan.Recommendation` |
| [CD-4](CD4-bank.svg) | `QuestionBank`, `ExtraQuestions` |
| [CD-5](CD5-storage.svg) | `ProgressRepository` (interface), `ProgressManager`, `ProgressSession`, `AutoSaveStore` |
| [CD-6](CD6-frame.svg) | `Main`, `MainFrame`, `HomePanel` |
| [CD-7](CD7-panels.svg) | `PracticePanel`, `ProgressPanel` |

## SOLID

- **SRP:** selection rules live only in `LearningPlan`; file format only in `ProgressManager`.
- **OCP:** new question types are new `Question` subclasses; the engine and UI have no `instanceof` checks.
- **LSP:** both question types (and any `ProgressRepository`) are substitutable for their supertype.
- **ISP:** `ProgressRepository` exposes only `save` and `load`.
- **DIP:** `ProgressSession` and `AutoSaveStore` depend on `ProgressRepository`, not on the file class.
