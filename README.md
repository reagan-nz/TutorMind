# TutorMind

TutorMind is a Java Swing application for practicing introductory Java/OOP.
It has 50 questions covering encapsulation, inheritance, polymorphism,
static vs. instance members, and object references.

## Run

Requirements: JDK 17 or newer and a graphical desktop.

```sh
mvn clean verify                                   # build and run 121 tests
java -jar target/tutormind-0.1.0-SNAPSHOT.jar
```

Without Maven:

```sh
mkdir -p out && javac -d out $(find src/main/java -name "*.java")
java -cp out tutormind.Main
```

If needed, select JDK 17 on macOS before building:

```sh
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
export PATH="$JAVA_HOME/bin:$PATH"
```

## How it works

- The **Main Menu** offers *Start practice*, *Review mistakes* and *View progress summary*.
- Start with a 10-question diagnostic, two questions per topic. Hints and practice
  selection unlock after completion. Reopening resumes an unfinished diagnostic.
- Choose recommended practice, a topic, weak-topic practice, or mistake review.
  Each topic has five multiple-choice and five true/false questions.
- Select an answer and rate your confidence (required). Every answer receives
  immediate feedback and an explanation; the diagnostic also shows topic results at the end.
- Recommendations prioritize high-confidence mistakes and questions that still
  need independent practice. An uncertain correct answer can lead to a different
  question in the same topic. Each recommended round has at most 10 distinct questions.
- A wrong answer stays in review until answered correctly without a hint.
  Overall accuracy counts all submitted diagnostic, practice, and review answers.

## Saved progress

Progress loads at startup and saves after each submission to
`~/Documents/TutorMind/progress.tutormind`. Hover over the status bar for its location.
**Clear all learning records** asks for confirmation and restarts the diagnostic.
If saving fails, keep the window open and use **Retry save**.

Only one app instance can use a progress folder at a time. Diagnostic progress
resumes by question ID; other practice rounds start fresh when reopened.
See [storage details](docs/storage-format.md) for the file format and test-folder option.

## Project structure

```text
src/main/java/tutormind/
  Main.java   Application entry point
  model/      Questions, attempts, confidence, and progress data
  core/       Question bank, practice rounds, and recommendation rules
  ui/         Main window, main menu, practice and progress views
  storage/    ProgressRepository interface, file format and automatic saving
src/test/     JUnit tests
```

## Documentation

- [Final report (PDF)](docs/TutorMind_Report_Nanyi_Zhao.pdf)
- [Tests and manual checks](docs/acceptance.md)
- [UML diagrams and use cases](docs/uml/README.md)
- [Question bank and answer key](docs/question-bank.md)
- [Proposal comparison and design changes](docs/proposal-coverage.md)

This is a small rule-based tutor. Its scores describe recorded answers, not proven
mastery. It uses fixed local questions and has no question editor or account system.

Repository: [reagan-nz/TutorMind](https://github.com/reagan-nz/TutorMind).
