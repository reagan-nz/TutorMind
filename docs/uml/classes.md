# Classes

![Class diagram](classes.svg)

[PlantUML source](classes.puml). The diagram includes all 19 top-level application
types and the nested Recommendation record. JFrame and JPanel belong to Swing.
Routine constructors, widget fields and record accessors are omitted.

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

## Main relationships

Question defines the common contract; MultipleChoiceQuestion and TrueFalseQuestion
supply their own validation and grading. TutorEngine owns the current round, while
LearningPlan decides diagnostic and recommendation order.

StudentProfile stores attempts. TopicProgress and pending-review IDs are calculated
from that history rather than saved as separate mutable data. Practice and Progress
use the same profile.

MainFrame connects the panels and automatic storage. ProgressSession tracks which
history was last saved; ProgressManager handles validation and file I/O. A save
failure does not undo an answer already recorded in memory.
