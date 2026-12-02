# TutorMind

A Java Swing program for practicing OOP concepts through topic-based exercises and mistake review.

## Current scope

Maven project skeleton, Swing welcome window, and immutable question models:
`Question`, `MultipleChoiceQuestion`, `TrueFalseQuestion`, and `Topic`.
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
  core/         Future practice logic
  ui/           Future Swing screens
  storage/      Future file persistence
docs/uml/       Future UML diagrams
```

The reserved directories contain `.gitkeep` placeholders so Git preserves them;
no empty business classes are created in advance.

## Eight-day plan

1. Project setup, question hierarchy, and model tests.
2. Question bank and a small reviewed OOP question set.
3. Attempts, confidence, and derived topic statistics.
4. Basic Swing practice flow and answer feedback.
5. Hints, weak-topic selection, and mistake review.
6. File save/load and progress view.
7. Integration checks, UML, and documentation.
8. User acceptance review and essential fixes.

This is a sequencing plan, not a claim that each day is equal effort.
Keep commits small and based on completed work. Do not upload student IDs,
private correspondence, credentials, or personal materials.
