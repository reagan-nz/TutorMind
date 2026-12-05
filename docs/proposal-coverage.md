# Proposal-to-implementation coverage

## Source and review boundary

Source: the user-supplied text of **Final Project Proposal — TutorMind: Rule-based
Tutor**, supplied in this chat after the earlier OOP attachment could no longer be
retrieved. Only technical clauses are summarized here; the original cover/header
and personal identifiers are deliberately not copied into the repository.

Implementation baseline: `41cb4a620a95593a87f52970c99f2813856d344a`. This is a
source/test/documentation comparison, not an instructor grading decision or a claim
that learning effectiveness was experimentally demonstrated. The subsequent
learning-loop additions were requested by the user; this review does not establish
instructor approval of changes to the original Proposal's wording.

**Conclusion: most functional commitments are present, but literal Proposal
conformance is not fully closed. Three rows below are partial: Hint availability,
immediate explanations during diagnostic, and a separate Main Menu view.**
The first two arise from the same diagnostic exception. The implementation remains
frozen; this documentation change does not alter those behaviors.

| ID | Proposal commitment | Current implementation and evidence | Assessment |
|---|---|---|---|
| P01 | Java Swing practice program | `Main`, `MainFrame`, `PracticePanel`, `ProgressPanel`; actual-window checks and panel tests | Present |
| P02 | Encapsulation, Inheritance, Polymorphism, Static/Instance, Object References | Five `Topic` enum values; ten questions per Topic | Present |
| P03 | Local bank; concepts, code-output prediction and error detection | `QuestionBank`/`ExtraQuestions`; e.g. POL-01/REF-03/STA-09 evaluate code behavior, POL-05 asks about a compilation error; [inventory](question-bank.md) | Present; embedded local definitions meet “local bank,” not an external editable file |
| P04 | Multiple-Choice and True/False | Two concrete `Question` subclasses; 25 of each; `QuestionBankTest`, `QuestionTest` | Present |
| P05 | Optional pre-written hints before answering | `TutorEngine.showHint()` and Hint control work in normal/recommended/weak/review practice; hints are explicitly forbidden during mandatory diagnostic | **Partial — Proposal does not state this diagnostic exception** |
| P06 | Immediate conceptual explanations on submission | `PracticePanel.submit()` immediately shows explanations for non-diagnostic answers. Diagnostic shows receipt only, then Topic results after completion; it does not automatically show each question's explanation | **Partial — diagnostic behavior differs from the general promise** |
| P07 | Confidence before submission; distinguish uncertain success and high-confidence mistakes | `Confidence`, immutable `Attempt`; `LearningPlan` reasons/priority; `LearningPlanTest`, `ConceptExamplesTest` supports representative question content | Present; confidence does not change correctness score |
| P08 | Per-topic performance prioritizes weaker areas | `StudentProfile.getTopicProgress()`, `TutorEngine.startWeakTopics()`, `LearningPlan.recommendations()` | Present; deterministic rules, not a validated mastery estimator |
| P09 | Log missed questions for targeted review | History-derived `getReviewQuestionIds()` and `startReview()`; high-confidence ordering and independent-correct resolution | Present; no separate duplicated persisted review list |
| P10 | Overall and per-topic performance breakdown | `TopicProgress` snapshots and `ProgressPanel`; `StudentProfileTest`, `ProgressPanelTest` | Present; denominator includes all valid attempts, including review/hints/diagnostic |
| P11 | Save/load progress and review data using local files | `AutoSaveStore`, `ProgressSession`, `ProgressManager`; automatic load/save; pending review is reconstructed from saved history | Present; no manual picker in the final workflow |
| P12 | Abstract Question with shared data/evaluation, extended by two types | `Question` plus concrete subclasses; polymorphic `checkAnswer()` and `isValidAnswer()` | Present |
| P13 | StudentProfile encapsulates TopicProgress, attempts and review list | Private attempt history; immutable snapshots; TopicProgress and pending-review IDs are derived through profile methods | Responsibility present; derived data rather than separately stored mutable collections is a design refinement |
| P14 | QuestionBank manages questions; TutorEngine checks answers, updates progress and selects topics; ProgressManager performs I/O | Engine delegates grading to Question, records into StudentProfile, delegates recommendation rules to LearningPlan; ProgressManager validates/read/writes files | Present through delegated responsibilities, not one monolithic engine |
| P15 | Separate views for main menu, practice/review and progress, decoupled from tutoring logic | Practice and Progress tabs exist; review reuses PracticePanel. MainFrame/navigation controls serve navigation, but there is no independent Main Menu/Home view | **Partial — literal separate Main Menu view is absent** |
| P16 | Use Case descriptions/diagrams, Sequence diagrams and Class diagram | [UML index](uml/README.md): editable PlantUML plus rendered SVGs, detailed use cases and seven sequences tied to actual methods | Present with this documentation delivery |
| P17 | Functional Swing implementation and meaningful incremental GitHub history by the planned deadline | Runnable Maven project, local persistence and staged development commits; GitHub URL in README | Implementation/history present; official upload and instructor access are not certified here |

## Additions and deliberate implementation refinements

- Mandatory ten-question initial diagnostic with resume, introduced by the user's
  later learning-loop request. First-assessment scores remain separate from later practice.
- Confidence-aware recommendation explanations and up to ten questions per round.
- Fifty questions instead of the original Proposal's unspecified question count.
- Automatic persistence, confirmed clear, failure retry and single-writer protection.
- Immutable records and derived statistics/review state instead of storing duplicate
  mutable counters/lists. No statistical model, account system, server or database.
- Admin question-bank GUI was described as optional in the earlier discussion and
  is not promised in the supplied Proposal; it is not included in the frozen app.

## Open conformance decisions — no runtime changes made

1. Determine whether the instructor accepts Hint/feedback restrictions during the
   additional diagnostic. The unrestricted Proposal wording should not be silently
   rewritten to claim this is already fully compliant.
2. Determine whether embedded navigation in Practice is accepted in place of the
   promised separate Main Menu view. The diagrams show the existing two tabs and
   do not invent a HomePanel/Main Menu class or screen.

Any runtime adjustment to close these differences requires lifting the current
feature freeze. This comparison does not authorize or implement such an adjustment.

## Submission status

The supplied instructor notice requires UML artifacts, implementation and a GitHub
URL. It states a December 10, 11:59 PM deadline with no grace period. It does not
identify the final upload portal or timezone; the user reports that the portal has
not been announced. This commit supplies repository documentation, not an official
course submission. The repository remains private; instructor access must be
arranged before relying on the URL as the delivered implementation.
