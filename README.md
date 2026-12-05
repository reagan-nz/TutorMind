# TutorMind

A single-user Java Swing OOP tutor with a diagnostic → recommended practice →
review learning loop. JDK 17/21 and Maven 3.9+; no server or database.

## Run

```sh
mvn clean verify
java -jar target/tutormind-0.1.0-SNAPSHOT.jar
```

On macOS, select JDK 17 if Maven uses a different JDK:

```sh
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
export PATH="$JAVA_HOME/bin:$PATH"
```

A graphical desktop is required. Automated tests also run headlessly:

```sh
mvn -Djava.awt.headless=true clean verify
```

## Learning flow

1. **First-time diagnostic:** 10 fixed introductory questions, two from each Topic.
   Hints, restart, topic changes, and practice-mode selection are locked. Confidence
   is recorded. Each submitted answer is saved; reopening continues at the next
   unanswered diagnostic question. Results appear after the final submission.
2. **Results:** first-assessment correctness by Topic. These scores do not change
   when a question is later practiced. They suggest priorities, not mastery labels.
3. **Start recommended practice:** a round of at most 10 distinct questions with
   visible reasons. Recommendations are recomputed at the start of each round.
4. **Review and continue:** mistakes remain pending until a later independent
   correct answer. Practice modes become freely selectable after the diagnostic.
   No forced endless Standard/Review/Weak cycle or passing-score requirement.

The question bank contains **50 questions: 10 per Topic**, with five multiple-choice
and five true/false questions in each. It includes concept checks, small code
examples, and common misconceptions. Existing IDs and original answer keys are
preserved. See [question inventory](docs/question-bank.md).

## Explainable recommendation rules

Priority order (ties retain bank order):

1. Pending mistakes most recently answered incorrectly with VERY_SURE confidence.
   The message asks the learner to check the concept; it does not diagnose a misconception.
2. Other pending mistakes, requiring a correct answer without a hint.
3. A latest correct answer that used a hint, requiring independent practice.
4. A correct answer without a hint but with NOT_SURE confidence: suggest a different
   question in the same Topic, preferring an unattempted one. A later correct,
   unhinted answer in that Topic with SOMEWHAT_SURE or VERY_SURE confidence resolves
   this consolidation suggestion.
5. Fill remaining places with practice: unseen Topics, then lower historical
   accuracy, fewer attempts, and Topic enum order. Within each Topic, prefer
   unattempted questions. Fill one question per Topic per pass for variety.

Recommendation lists are deduplicated and fixed for the round. Mistake review
also puts high-confidence mistakes first and supports Topic filtering. Weak topics
first remains available as a full-bank round after the diagnostic; it groups
questions by unseen/weak Topic. The Topic picker is disabled in global recommended
and weak-topic modes.

A wrong answer creates a pending mistake. Hinted success keeps an existing mistake
pending but does not create a new mistake by itself. A later correct answer without
a hint removes the pending mistake regardless of confidence or practice mode. A
later error can make it pending again. This is deliberately a small set of rules,
not a probabilistic learner model.

Overall and Topic accuracy retain the original definition: all valid attempts,
including diagnostic, review, and hint-assisted answers. High-confidence mistakes
are incorrect attempts with VERY_SURE confidence. Progress separately shows the
first diagnostic, recommendation reasons, and hint/review/diagnostic flags. Empty
history is displayed as no data. Only valid submitted answers create attempts.

## Automatic storage and reset

- Progress is automatically loaded at startup and saved after every valid submission.
  There is no file chooser and no manual import/export screen.
- Default file: `~/Documents/TutorMind/progress.tutormind`. Hover over the status
  bar to see its exact location. This is independent of the launch directory.
- To isolate a test run: `java -Dtutormind.dataDir=/absolute/test-folder -jar target/tutormind-0.1.0-SNAPSHOT.jar`.
- A file lock prevents two new app instances from writing the same progress folder.
  Close the first window before reopening the same profile.
- Failed saving is visibly reported; unsaved attempts remain in memory. Use **Retry
  save**. Closing with failed saving requires explicit confirmation to discard.
- **Clear all learning records** requires confirmation. It writes an empty saved
  history first, then clears the current profile and restarts the diagnostic.
  A failed clear preserves the current history. This reset is not undoable.
- Corrupt startup data is never silently overwritten. The app asks whether to
  explicitly reset it; declining leaves the file unchanged and does not start practice.
- Storage uses validated UTF-8 text and atomic file replacement. It stores attempts,
  including the diagnostic flag; it does not store redundant statistics or transient
  selections, hint display state, or round position. Non-diagnostic practice starts
  a new recommended round on reopening. Diagnostic resume is derived from saved IDs.
- Current writes use format 2. Format 1 can still be read; its records do not count
  as diagnostic submissions. Old manually selected files are not discovered or
  deleted automatically. To retain one, with the app closed, copy it to the default
  file before starting this version, keeping a backup of any existing file.
- Limits: 10,000 attempts and 1 MiB. Save reports an error rather than silently
  dropping records. Learning files and lock/temp files must not be committed.

GitHub repository: [reagan-nz/TutorMind](https://github.com/reagan-nz/TutorMind).

For the course design deliverables, start with the [UML artifact index](docs/uml/README.md)
and [Proposal coverage comparison](docs/proposal-coverage.md). The comparison identifies
unresolved wording/UI differences; technical test success does not certify literal
Proposal conformance or official course submission.

See [acceptance checks](docs/acceptance.md), [storage format](docs/storage-format.md),
and [implemented class diagram](docs/uml/classes.md).

## Layout

```text
src/main/java/tutormind/
  Main.java
  model/      Questions, attempts, confidence, profile, derived statistics
  core/       Question bank, learning rules, round engine, saved-baseline tracking
  ui/         Practice, progress, automatic-save status and reset confirmation
  storage/    Validated text files and single-writer automatic storage
```

Keep commits based on completed work. Do not upload student IDs, private
correspondence, credentials, personal materials, or local learning history.
