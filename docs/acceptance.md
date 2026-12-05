# Learning-loop acceptance walkthrough

Use a disposable progress folder for reset/failure tests, not your real history:

```sh
mvn clean verify
java -Dtutormind.dataDir=/absolute/test-folder -jar target/tutormind-0.1.0-SNAPSHOT.jar
```

## Diagnostic and automatic resume

1. On first launch, mode/topic/restart/recommended controls and Hint are disabled.
   Submitting without an answer shows an instruction and creates no attempt.
2. For ENC-01 choose A with VERY_SURE. Submit records an answer without revealing
   the explanation yet. Close and reopen: continue with ENC-02, without duplicating
   ENC-01. No save-file selection should appear.
3. Finish the diagnostic (10 total questions, two per Topic). The final submission
   shows first-assessment results and unlocks practice. There is no required score.
4. Reopen after completion: practice remains unlocked, and the diagnostic is not
   repeated. The Progress tab retains its original diagnostic results.

## Recommended practice, hints, and review

1. With ENC-01 wrong at VERY_SURE, Start recommended practice should prioritize it
   with a high-confidence-mistake reason. Reasons should describe priorities, not
   assert a psychological diagnosis or mastery level.
2. Use Hint and answer B. The correct attempt counts in accuracy, but the existing
   mistake stays pending. Open Mistake review; independently answer B without a
   hint. The pending mistake clears, but old attempts and confidence remain visible.
3. A correct NOT_SURE answer without a hint should produce a different question in
   the same Topic for consolidation. A later independent, correct answer in that
   Topic with SOMEWHAT_SURE or VERY_SURE resolves that suggestion.
4. An initially hint-assisted correct answer also receives an independent-practice
   recommendation even if it never entered the wrong-answer list.
5. Each recommended round contains at most 10 unique questions. Restart recomputes
   priorities. Standard mode has 50 questions or 10 for one Topic; Weak mode groups
   the bank by unseen then lower-accuracy Topics. Empty review is a normal state.
6. Progress keeps the established all-attempt accuracy definition and separately
   displays diagnostic/hint/review flags and recommendation reasons.

## Automatic storage, errors, and clear

1. Each submitted answer changes the saved file. Reopen and confirm attempts,
   confidence, diagnostic progress, and pending review are restored automatically.
2. A second new app using the same folder must refuse to become another writer.
3. In a disposable folder only, corrupt the saved file with the app closed. On
   startup, declining reset preserves the file. Explicitly accepting reset starts
   a fresh diagnostic. No silent partial load or overwrite is allowed.
4. Clear all learning records: declining must preserve memory and disk; confirming
   clears both, locks normal practice, and begins a new diagnostic. Reopen to confirm.
5. If saving fails, an error and unsaved state must be visible. Fix the storage
   problem and use Retry save; do not silently discard current attempts. A failed
   clear must preserve the current history. Closing after a failed save asks before
   discarding unsaved attempts.
6. Test default and minimum window sizes. Practice and recommendations can scroll;
   all actions and feedback must remain reachable. Tables are read-only.

## Automated checks

The Maven suite also executes representative Java snippets and checks invalid/valid
code pairs with the Java compiler. It covers model validation, 50-question coverage and answer keys,
round exhaustion, diagnostic flag/ID validation and resume, priority rules, unique
recommendations, view locking and unlock, legacy format 1 reading, current format 2
round trips, corrupt/oversize files, saved baselines, automatic restart, reset,
save failures/retry, and single-writer locks. Desktop checks exercise actual Swing
windows separately from the headless test count.

Final learner usability and course submission acceptance remain the user's decision.
