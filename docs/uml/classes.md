# Classes

The class diagram is split by package so every class can show all attributes and
methods (with parameters and return types) at a readable size. Grey name-only
boxes are classes drawn in full in another diagram.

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

## Responsibilities

| Type | Responsibility |
|---|---|
| `Main` | Start the window on Swing's event thread; report startup I/O failure. |
| `model.Question` | Shared immutable question data; abstract grading, validation, normalization and choice labels. |
| `model.MultipleChoiceQuestion` / `TrueFalseQuestion` | Type-specific answers, grading and labels. |
| `model.Topic`, `model.Confidence` | The five topics and three confidence levels. |
| `model.Attempt` | One immutable submission with confidence and hint/review/diagnostic flags. |
| `model.TopicProgress` | Derived counts and accuracy. |
| `model.StudentProfile` | Encapsulated attempt history; derives statistics and pending mistakes. |
| `core.QuestionBank` | The 50 questions, ID/topic lookup and the diagnostic set. |
| `core.ExtraQuestions` | Package-private factory for the additional questions. |
| `core.TutorEngine` | Current round, hints and answer submission. |
| `core.LearningPlan` | All selection rules: diagnostic, weak-topic order, recommendations, review priority. |
| `storage.ProgressRepository` | Save/load abstraction used by higher-level storage classes (DIP). |
| `storage.ProgressManager` | Versioned text file format, validation and atomic writing. |
| `storage.ProgressSession` | Tracks the last saved snapshot (dirty state). |
| `storage.AutoSaveStore` | Fixed file path, writer lock, automatic save and clear. |
| `ui.MainFrame` | Builds the three views and wires saving, clearing and status. |
| `ui.HomePanel` | Main menu: start practice, review mistakes, view progress. |
| `ui.PracticePanel` | Practice/review view: questions, hints, confidence, feedback. |
| `ui.ProgressPanel` | Read-only progress summary. |

## SOLID

- **SRP:** selection rules live only in `LearningPlan`; file format only in `ProgressManager`.
- **OCP:** new question types are new `Question` subclasses; the engine and UI have no `instanceof` checks.
- **LSP:** both question types (and any `ProgressRepository`) are substitutable for their supertype.
- **ISP:** `ProgressRepository` exposes only `save` and `load`.
- **DIP:** `ProgressSession` and `AutoSaveStore` depend on `ProgressRepository`, not on the file class.
