# TutorMind

A Java Swing program for practicing OOP concepts through topic-based exercises and mistake review.

## Current scope

- Immutable question hierarchy, five topics, and a 10-question in-memory bank.
- Swing practice: choose a topic, select an answer and confidence, submit, see
  correctness/explanation, and continue to the next question.
- Immutable attempt records and history-derived overall/topic statistics,
  including mistakes made with VERY_SURE confidence.
- One submission per question in a round; missing/invalid answers are not recorded.
  Restarting or changing topic preserves history and starts a fresh round.

Progress is in memory for the current app session only. Closing the app loses
history. Hints, adaptive selection, mistake review, and file persistence are not
implemented yet. Topic rounds are sequential; all-topic rounds contain 10 questions.
Repeated practice counts as additional attempts, not additional unique questions.

Multiple-choice responses use labels A-Z; true/false responses use `true`/`false`.
Case and surrounding whitespace are normalized by the engine. Question metadata
is required and nonblank. Accuracy uses all valid attempts in this session;
no attempts is shown as “No attempts yet,” not as a measured zero score.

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
or click **Restart round**. Closing the window exits; progress is not saved yet.
This application requires a graphical environment.

Run automated tests without a display:

```sh
mvn -Djava.awt.headless=true test
```

Panel interaction tests run on Swing's event dispatch thread without a JFrame.
Actual frame rendering is checked separately on a graphical desktop.

## Layout

```text
src/main/java/tutormind/
  Main.java     Application entry point
  model/        Questions, attempts, confidence, profile, statistics
  core/         Question bank and practice engine
  ui/           Practice panel and main frame
  storage/      Future file persistence
docs/uml/       Future UML diagrams
```

The reserved directories contain `.gitkeep` placeholders so Git preserves them;
no empty business classes are created in advance.

## Five-day plan

1. **Completed:** setup, question hierarchy, 10-question bank, and model/bank tests.
2. **Completed:** attempts, confidence, derived topic statistics, and basic Swing practice with feedback.
3. Hints, weak-topic selection, mistake review, and progress view.
4. File save/load, integration checks, UML, and documentation.
5. User acceptance review and essential fixes.

This is a delivery plan, not an assertion that effort or completion can be
measured as exactly 20% per day.

Keep commits small and based on completed work. Do not upload student IDs,
private correspondence, credentials, or personal materials.
