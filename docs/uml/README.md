# Design diagrams

All diagrams match the current code: every sequence-diagram message is a real
method call, and every class-diagram member exists in the Java source. The final
report (`../TutorMind_Report_Nanyi_Zhao.pdf`) contains the same diagrams.

| Diagram | File | Description |
|---|---|---|
| Use cases | [use-cases.svg](use-cases.svg) | 8 use cases, «include» and «extend» relations — [descriptions](use-cases.md) |
| Classes | [CD0](CD0-packages.svg) … [CD7](CD7-panels.svg) | Package overview and full class diagrams — [notes](classes.md) |
| Sequences | [SD01](SD01-diagnostic.svg) … [SD09](SD09-save.svg) | One per use case plus startup and saving — [notes](sequences.md) |

## Notation

- Use cases: stick-figure actor, named system boundary, solid associations, dashed
  «include» (base → included) and «extend» (extending → base, with condition).
- Sequences: `object:Class` lifeline heads (underlined), activation bars, solid
  synchronous calls, dashed returns, and `alt` / `opt` / `loop` frames with guards.
- Classes: `+ - # ~` visibility, underlined static members, italic abstract
  members, hollow triangles for inheritance (solid) and realization (dashed),
  filled diamonds for composition, open arrows for associations (solid) and
  dependencies (dashed). Grey name-only boxes are classes detailed in another diagram.

## Regenerating

```sh
cd docs/uml
python3 src/class_diagrams.py        # needs Graphviz (dot)
python3 src/use_case_diagram.py
for f in SD*.mmd; do mmdc -c src/mermaid-config.json -i "$f" -o "${f%.mmd}.svg"; done   # Mermaid CLI
```

The sequence SVGs were post-processed to underline the `object:Class` heads.
