# TutorMind

A Java Swing program for practicing OOP concepts through topic-based exercises and mistake review.

## Current scope

- Immutable question hierarchy, five topics, and a 10-question in-memory bank.
- Swing practice: choose a topic, select an answer and confidence, submit, see
  correctness/explanation, and continue to the next question.
- Immutable attempt records and history-derived overall/topic statistics,
  including mistakes made with VERY_SURE confidence.
- Three practice modes: Standard practice, Weak topics first, and Mistake review.
- Hints are available before submission and recorded on the resulting attempt.
- A Progress tab shows topic statistics, pending mistakes, and read-only attempt
  history with separate Hint used / Review flags.
- One submission per question in a round; missing/invalid answers are not recorded.
  Restarting or changing topic preserves history and starts a fresh round.

Use **Save progress** to save attempt history to a local `.tutormind` file and
**Load progress** to reopen it. Saving/loading is manual; there is no auto-save or
auto-load. The status bar shows the selected filename and unsaved changes. Closing
with unsaved attempts offers Save / Discard / Cancel. Standard topic rounds are
sequential; standard all-topic rounds contain 10 questions.
Repeated practice counts as additional attempts, not additional unique questions.

Multiple-choice responses use labels A-Z; true/false responses use `true`/`false`.
Case and surrounding whitespace are normalized by the engine. Question metadata
is required and nonblank. Accuracy uses all loaded and current valid attempts;
no attempts is shown as “No attempts yet,” not as a measured zero score.

## Tutoring rules

- **Weak topics first:** unattempted topics first, then attempted topics by lowest
  historical accuracy. Ties use fewer attempts, then Topic enum order. Each topic's
  questions retain bank order. This mode uses all topics, so the Topic picker is
  disabled. The order is computed at round start and remains fixed until restart;
  each bank question appears once per round. The ordering is deterministic.
- **Mistake review:** a wrong answer puts the question ID in a derived pending set.
  A later correct answer without a hint removes it, in any mode. Hinted success
  keeps an existing mistake pending; hinted success alone does not create one.
  Later mistakes can put a question back in the set. Confidence is tracked but
  does not change this rule. Review supports topic filtering, deduplicates IDs,
  uses bank order, and snapshots the pending questions at round start. Restart
  review to refresh that list. An empty review round is a normal state.
- **Hints:** viewing a hint does not create an attempt. Hint use is recorded only
  on submission and resets on the next question or a new round. No hints can be
  requested after submission. Correct hinted answers still count as correct in
  the existing accuracy calculation; Progress separately identifies hint use.
- **Statistics:** all valid attempts, including review and hinted attempts, count
  in the existing overall/topic accuracy. Confident mistakes are incorrect attempts
  with VERY_SURE confidence. Restart, mode switch, and topic switch preserve the
  shared in-memory history. The Progress tab refreshes from that history when opened.

## Requirements

- JDK 17 or 21 (compilation targets Java 17)
- Maven 3.9+
- A graphical desktop for Swing

Check that `java -version` and `mvn -version` use the intended JDK.
On macOS, if JDK 17 is installed:

```sh
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
export PATH="$JAVA_HOME/bin:$PATH"
```

## Build and run

From the repository root:

```sh
mvn clean verify
java -jar target/tutormind-0.1.0-SNAPSHOT.jar
```

A window titled **TutorMind** opens the practice screen. Select a topic (or
All topics), an answer, and a confidence level, then click **Submit answer**.
Read the feedback and click **Next question**. After a round ends, choose a topic
or click **Restart round**. Select a practice mode for weak-topic or mistake
review rounds. Click **Show hint** before submitting when needed. Use the
**Progress** tab for the detailed history and statistics; switching tabs preserves
the current question. Use **Save progress** before exiting, then **Load progress**
in a later run. Loading replaces history rather than merging it and starts a new
round in the selected mode; statistics and pending mistakes are recalculated.
You must confirm before replacing unsaved history or overwriting a saved file.
A failed/canceled load leaves the current history and round intact.
This application requires a graphical environment.

Run automated tests without a display:

```sh
mvn -Djava.awt.headless=true test
```

Panel interaction tests run on Swing's event dispatch thread without a JFrame.
Actual frame rendering is checked separately on a graphical desktop.

## Save-file behavior

- Files store only chronological attempts (question ID, topic, answer, correctness,
  confidence, hint flag, review flag), not a profile name or personal information.
- Round position, unsubmitted selections, shown-but-unsubmitted hints, and practice
  mode are not stored. Loading restarts the currently selected mode and topic.
- Version 1 uses a UTF-8 tab-separated format with a header and an end/count marker.
  Unknown versions, incomplete files, invalid fields, unknown IDs, mismatched topics,
  and correctness inconsistent with the current question bank are rejected as a whole.
- Loading does not merge, repair, or silently skip invalid records. No current history
  or save baseline changes unless the entire file passes validation.
- Limits: 1 MiB and 10,000 attempts per file. Files with invalid UTF-8 are rejected.
- Save writes a temporary file in the destination directory and then atomically
  replaces the selected file. If the filesystem does not support atomic replacement,
  save reports a failure instead of falling back to an unsafe overwrite. The directory
  must exist and be writable. Previous save status is retained on failure.
- `.tutormind` files and interrupted save temporary files are ignored by Git.
  Do not put personal information into them or commit learning history.
- File validation checks consistency, not authenticity or encryption. The data is
  plain text; this is a small local course application, not a multi-user storage system.

See [acceptance checks](docs/acceptance.md) for the Day 5 walkthrough and
[storage format](docs/storage-format.md) for field details.

## Layout

```text
src/main/java/tutormind/
  Main.java     Application entry point
  model/        Questions, attempts, confidence, profile, statistics
  core/         Question bank and practice engine
  ui/           Practice panel, progress panel, and main frame
  storage/      Validated, versioned local attempt-history files
docs/uml/       Future UML diagrams
```

The reserved directories contain `.gitkeep` placeholders so Git preserves them;
no empty business classes are created in advance.

## Five-day plan

1. **Completed:** setup, question hierarchy, 10-question bank, and model/bank tests.
2. **Completed:** attempts, confidence, derived topic statistics, and basic Swing practice with feedback.
3. **Completed:** hints, weak-topic selection, mistake review, and progress view.
4. **Completed:** file save/load, integration checks, UML, and documentation.
5. User acceptance review and essential fixes.

This is a delivery plan, not an assertion that effort or completion can be
measured as exactly 20% per day.

Keep commits small and based on completed work. Do not upload student IDs,
private correspondence, credentials, or personal materials.
