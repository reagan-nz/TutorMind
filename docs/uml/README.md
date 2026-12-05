# UML design artifacts

This directory documents the frozen implementation at `41cb4a6`. Runtime source
files and Maven configuration are not changed by this documentation delivery.
See [Proposal coverage](../proposal-coverage.md) for the comparison with the supplied
approved Proposal, including the diagnostic exceptions and absent separate Main Menu view.

## Read the diagrams

| Artifact | Rendered diagram / descriptions | Editable source |
|---|---|---|
| Use cases | [Diagram](use-cases.svg), [nine descriptions](use-cases.md) | [PlantUML](use-cases.puml) |
| Class diagram | [Full class diagram](classes.svg), [responsibilities and overview](classes.md) | [PlantUML](classes.puml) |
| Sequence SD-01 | [Startup and restore](01-startup-restore.svg) | [PlantUML](01-startup-restore.puml) |
| Sequence SD-02 | [Diagnostic gate, resume and completion](02-diagnostic.svg) | [PlantUML](02-diagnostic.puml) |
| Sequence SD-03 | [Hint, answer checking and recording](03-answer-and-hint.svg) | [PlantUML](03-answer-and-hint.puml) |
| Sequence SD-04 | [Recommended practice](04-recommended-practice.svg) | [PlantUML](04-recommended-practice.puml) |
| Sequence SD-05 | [Mistake review and resolution](05-mistake-review.svg) | [PlantUML](05-mistake-review.puml) |
| Sequence SD-06 | [Automatic save, errors and retry](06-automatic-save.svg) | [PlantUML](06-automatic-save.puml) |
| Sequence SD-07 | [Confirmed clear](07-clear-history.svg) | [PlantUML](07-clear-history.puml) |

[Sequence walkthroughs](sequences.md) embed all seven diagrams with source-method
references. SVGs can be opened directly and zoomed without installing a renderer.
PlantUML source is included so the diagrams remain editable; screenshots of code
or a flowchart pretending to be a UML use case diagram are not used.

## Modeling conventions

- The actor is Student, outside the TutorMind system boundary. Local files are an
  I/O resource in sequences, not another person or a database.
- Use-case ellipses describe user goals. Optional hints **extend** practice/review
  before submission. Automatic save/load are internal steps, not manual file-picker goals.
- Class inheritance uses a hollow triangle; composition is used for owned UI/store
  objects, while shared profiles/question references use associations. Record
  components are immutable; routine constructors/accessors/widgets are omitted where noted.
- Sequence lifelines identify class roles. Routine object construction and repeated
  pure getters/collection calculations are grouped for readability. In particular,
  engine selection methods construct their own LearningPlan with the same shared
  bank/profile; the diagrams do not assert that every LearningPlan call uses one instance.
- `alt`, `opt`, `loop` and `ref` frames show alternatives, optional behavior,
  repetition and cross-references. Persistence-before-memory order on reset and
  attempt-before-save order on submission are deliberately explicit.
- No separate ReviewPanel, HomePanel, database, account service, network tutor or
  statistical mastery estimator is invented. Review reuses PracticePanel.

## Re-render

Rendered SVGs were generated and visually inspected with PlantUML 1.2025.10.
The `smetana` class layout and `elk` use-case layout use bundled Java engines,
so no Graphviz installation is needed. With that renderer available locally:

```sh
java -Djava.awt.headless=true -jar /path/to/plantuml-1.2025.10.jar -tsvg docs/uml/*.puml
```

Run from the repository root. The renderer is an authoring tool, not a runtime or
Maven dependency. Generated SVGs are committed alongside the sources. Do not add
personal Proposal headers, student IDs, private messages or local learning data.
