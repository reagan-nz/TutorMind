# UML diagrams

| Diagram | Files |
|---|---|
| Use cases | [use-cases.svg](use-cases.svg), [descriptions](use-cases.md) |
| Classes | CD0 to CD7 (`CD*.svg`), [notes](classes.md) |
| Sequences | SD01 to SD09 (`SD*.svg`, sources in `SD*.mmd`), [notes](sequences.md) |

To regenerate: `python3 src/class_diagrams.py` (needs Graphviz), `python3 src/use_case_diagram.py`,
and `mmdc -c src/mermaid-config.json -i SD01-diagnostic.mmd -o SD01-diagnostic.svg` for each sequence diagram.
