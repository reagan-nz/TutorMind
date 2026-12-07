# Design diagrams

Start with the use cases, class diagram, and answer-submission sequence. The other
sequences explain diagnostic, recommendation, review, and storage behavior.

| Diagram | Description | Editable source |
|---|---|---|
| [Use cases](use-cases.svg) | [Five student learning goals](use-cases.md) | [PlantUML](use-cases.puml) |
| [Classes](classes.svg) | [Class responsibilities](classes.md) | [PlantUML](classes.puml) |
| [SD-03: Answer and Hint](03-answer-and-hint.svg) | Validation, grading, recording and feedback | [PlantUML](03-answer-and-hint.puml) |
| [SD-02: Diagnostic](02-diagnostic.svg) | Initial assessment, resume and completion | [PlantUML](02-diagnostic.puml) |
| [SD-04: Recommendations](04-recommended-practice.svg) | Priorities and a fixed question round | [PlantUML](04-recommended-practice.puml) |
| [SD-05: Mistake review](05-mistake-review.svg) | Pending mistakes and independent correction | [PlantUML](05-mistake-review.puml) |
| [SD-01: Startup](01-startup-restore.svg) | Load saved progress and handle errors | [PlantUML](01-startup-restore.puml) |
| [SD-06: Save](06-automatic-save.svg) | Automatic save, failure and retry | [PlantUML](06-automatic-save.puml) |
| [SD-07: Clear](07-clear-history.svg) | Confirm reset and save before clearing memory | [PlantUML](07-clear-history.puml) |

Open an SVG directly to zoom. [Sequence notes](sequences.md) connect the diagrams
to Java methods. [Proposal comparison](../proposal-coverage.md) records the design changes.

## Reading the diagrams

Student is modeled as an actor. The use case diagram focuses on learning goals;
startup, reset, and save retry are supporting flows. Sequence diagrams use
activation bars and `opt`, `alt`, and `loop` where the implementation branches or
repeats. Optional hints extend practice and review, but are unavailable during the
diagnostic. Shared objects use associations; owned panels and storage objects use
composition. Record components are immutable.

Sequence participants show class roles. Routine constructors, repeated getters and
collection operations are grouped. Engine methods create their own LearningPlan
objects using the shared question bank and profile. Review uses PracticePanel;
there is no separate ReviewPanel or HomePanel.

## Updating the images

The diagrams use PlantUML 1.2025.10 with its Java layout engines. From the repository root:

```sh
java -Djava.awt.headless=true -jar /path/to/plantuml-1.2025.10.jar -tsvg docs/uml/*.puml
```

PlantUML is only needed to edit/render the diagrams, not to run TutorMind.
