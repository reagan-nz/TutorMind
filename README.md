# TutorMind

A Java Swing program for practicing OOP concepts through topic-based exercises and mistake review.

## Current scope

Maven project skeleton, Swing welcome window, and immutable question models:
`Question`, `MultipleChoiceQuestion`, `TrueFalseQuestion`, and `Topic`.
`QuestionBank` provides ID/topic lookup and 10 built-in Java OOP questions
(two per topic, covering both question types). The bank rejects duplicate IDs
and exposes immutable lists. Unknown IDs return an empty `Optional`.
Practice flow, progress tracking, and storage are not implemented yet.

Multiple-choice responses use option labels A-Z (case-insensitive), with a
zero-based correct option index in the constructor. True/false responses accept
only `true` or `false` (case-insensitive). Surrounding whitespace is ignored.
Missing or invalid responses return false; the future UI must validate responses
before recording attempts. Question metadata is required and nonblank.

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

A window titled **TutorMind** displays **Welcome to TutorMind**.
Close the window to exit. This application requires a graphical environment.

## Layout

```text
src/main/java/tutormind/
  Main.java     Application entry point
  model/        Question hierarchy and topics
  core/         In-memory question bank
  ui/           Future Swing screens
  storage/      Future file persistence
docs/uml/       Future UML diagrams
```

The reserved directories contain `.gitkeep` placeholders so Git preserves them;
no empty business classes are created in advance.

## Five-day plan

1. **Completed:** setup, question hierarchy, 10-question bank, and model/bank tests.
2. Attempts, confidence, derived topic statistics, and basic Swing practice with feedback.
3. Hints, weak-topic selection, mistake review, and progress view.
4. File save/load, integration checks, UML, and documentation.
5. User acceptance review and essential fixes.

This is a delivery plan, not an assertion that effort or completion can be
measured as exactly 20% per day. The current GUI still shows only the welcome
window; question-bank behavior is validated through tests.

Keep commits small and based on completed work. Do not upload student IDs,
private correspondence, credentials, or personal materials.
