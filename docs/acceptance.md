# Day 5 acceptance walkthrough

Run with JDK 17 or 21 and a graphical desktop:

```sh
mvn clean verify
java -jar target/tutormind-0.1.0-SNAPSHOT.jar
```

## Practice and feedback

1. In Standard practice / All topics, click Submit without an answer. No attempt
   should be recorded. For ENC-01, choose A with VERY_SURE, then submit: incorrect,
   correct answer B, overall 0/1, and one confident mistake.
2. Submit is disabled after answering. Next question clears the selection and hint.
   ENC-02 with false is correct; overall becomes 1/2. Restarting retains history.
3. Change Topic. Only that topic's questions should appear, without duplicate
   questions within the round. An exhausted round disables submission and Next.

## Hint, weak-topic mode, and review

1. Open Mistake review / All topics: ENC-01 should be pending. Use Show hint and
   answer B. Progress shows a correct, hint-assisted review attempt, but ENC-01
   remains pending. Restart review and answer B without a hint: pending clears.
2. A fresh profile with no wrong answers has an empty review round. No attempt is
   recorded merely by opening a review round or hint.
3. Weak topics first ignores the disabled Topic filter and uses all topics. It
   starts with unattempted topics, then lower-accuracy topics. Order is fixed for
   the round; each question appears once. Restart recomputes ordering.
4. Progress shows history flags and derived counts; opening that tab does not
   reset the current question. Existing accuracy includes review and hinted attempts.

## Save, load, and failures

1. Click Save progress. Choose a local `my-practice.tutormind` file. The status bar
   should show no unsaved attempts. Saving an existing file asks for confirmation.
2. Make another attempt. The bar should show unsaved attempts. Cancel the file
   chooser: history and unsaved status must remain unchanged.
3. Load the earlier file. Declining the unsaved-history warning keeps current
   records. Accepting replaces them, restarts the selected round, clears transient
   hints/selections, and recomputes Progress and pending-review state.
4. Close and reopen the application, then load the file. All saved attempts and
   hint/review/confidence fields should return. Nothing loads automatically.
5. Work on a copy of the file: remove END or alter the version/answer/result, then
   try loading. A visible error should appear with no change to current attempts,
   round, selected save file, or dirty state. Keep the original file intact.
6. On close with unsaved attempts: Cancel keeps the window open; Discard closes;
   Save closes only after a successful save. Canceling that save or a failed save
   keeps the application open. No unsaved data should be silently discarded.
7. Check both default and minimum window sizes. Practice may scroll vertically;
   submit/feedback must remain reachable. The Progress tables are read-only.

## Current automated evidence

`mvn -Djava.awt.headless=true clean verify` runs model, engine, bank, panel,
storage, and save-session tests. Storage tests include valid/empty round trips,
duplicate attempts, all persisted flags, unknown versions/IDs, bad enums/booleans,
invalid answers/results, truncation/end-marker/count errors, malformed UTF-8,
size/count boundaries, failed save cleanup, and existing-file preservation.
Integration tests cover engine → file → shared profile, review resolution, weak
ordering, dirty baselines, load failure, and view reset. Desktop UI checks are
separate from the headless Maven test count; the full window and modal dialogs
require a graphical environment.

Day 5 acceptance and any requested design changes remain the user's decision.
