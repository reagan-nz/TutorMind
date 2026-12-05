# Proposal comparison

Comparison of the approved **TutorMind: Rule-based Tutor** proposal with runtime
version `41cb4a6`. Personal information from the proposal is not included here.

| ID | Proposal item | Implementation |
|---|---|---|
| P01 | Java Swing application | MainFrame with Practice and Progress tabs. |
| P02 | Five foundational Java/OOP topics | All five Topics, with ten questions each. |
| P03 | Local questions: concepts, code output and error detection | QuestionBank and ExtraQuestions; examples include POL-01, REF-03, STA-09 and POL-05. |
| P04 | Multiple-choice and true/false | Two Question subclasses; 25 questions of each type. |
| P05 | Optional hints before answering | Available in practice and review; **disabled during diagnostic**. |
| P06 | Immediate explanations after submission | Available in practice and review; **diagnostic shows a receipt and later topic results, not each explanation**. |
| P07 | Confidence tracking | Each Attempt records confidence; recommendations distinguish uncertain success and high-confidence mistakes. |
| P08 | Practice based on topic performance | Weak-topic ordering and LearningPlan recommendations use profile statistics. |
| P09 | Targeted mistake review | Pending IDs are derived from history; an independent correct answer resolves a mistake. |
| P10 | Overall and per-topic summary | Progress displays accuracy, confident mistakes, history and recommendation reasons. |
| P11 | Local save/load | Automatic startup loading and per-answer saving. Review state is reconstructed from history. |
| P12 | Abstract Question hierarchy | Question defines validation/grading; the two subclasses implement it. |
| P13 | StudentProfile encapsulation | Private history with derived TopicProgress snapshots and review IDs. |
| P14 | Separate tutoring and storage responsibilities | QuestionBank, TutorEngine, LearningPlan and ProgressManager share these responsibilities. |
| P15 | Main menu, practice/review and progress views | Practice/review share one panel; Progress has its own tab. **There is no separate Main Menu view.** |
| P16 | Use cases, sequences and class diagram | Included in the [UML documentation](uml/README.md). |
| P17 | Functional program and incremental GitHub history | Runnable Maven project and development commits. |

## Changes from the original plan

The later learning-loop design added an initial diagnostic, automatic saving,
confirmed record clearing, and confidence-based recommendations. The diagnostic
restrictions and lack of a separate Main Menu are differences from the original
wording, not missing details in the diagrams.

The implementation also derives statistics and review state from attempts instead
of storing duplicate counters/lists. LearningPlan handles selection rules so the
engine can concentrate on the current round. The bank remains embedded in Java;
an external editor was not promised in the proposal.

The comparison describes the current design. It does not establish instructor
approval of these changes. The original proposal and implementation should both
be available when discussing them.
