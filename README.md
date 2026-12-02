# TutorMind

A Java Swing program for practicing OOP concepts through topic-based exercises and mistake review.

## Milestone 0

This initial commit contains only the Maven project skeleton and a welcome window.
Question models, practice logic, progress tracking, and storage are not implemented yet.
There are no business classes or automated business tests in this milestone.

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
  model/        Future domain objects
  core/         Future practice logic
  ui/           Future Swing screens
  storage/      Future file persistence
docs/uml/       Future UML diagrams
```

The reserved directories contain `.gitkeep` placeholders so Git preserves them;
no empty business classes are created in advance.

## Development and course use

Keep changes small and commit actual completed work. This skeleton was generated
with AI assistance; it must not be represented as independently authored work.
Follow the course's AI-use and disclosure rules, and review and understand the code
before using it for coursework. Course-specific AI permission has not been verified.
Do not upload student IDs, private correspondence, proposals containing personal
information, credentials, or other personal materials. No license is added yet.
