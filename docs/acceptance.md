# Testing

Run the JUnit suite:

```sh
mvn -Djava.awt.headless=true clean verify
```

| Tests | Main checks |
|---|---|
| QuestionTest, QuestionBankTest, ConceptExamplesTest | Answer validation, 50-question coverage, answer keys, and Java code examples. |
| StudentProfileTest | Immutable history, derived counts and pending-review rules. |
| TutorEngineTest, TutorFeaturesTest | Round progression, duplicate submission, hints and review. |
| LearningPlanTest | Diagnostic resume, recommendation priorities, reasons and unique questions. |
| ProgressSessionTest, ProgressManagerTest, AutoSaveStoreTest | Save/load, repository abstraction, old file format, invalid files, failed writes, reset and writer locks. |
| HomePanelTest, PracticePanelTest, ProgressPanelTest | Main menu actions, required confidence, explanations, Swing control state, diagnostic unlock and statistics. |

All 121 tests pass.

Panel tests run on Swing's event thread without opening a frame. File tests use
temporary folders. Actual windows and dialogs are checked separately below.

## Manual walkthrough

Use a separate folder when testing reset or file errors:

```sh
java -Dtutormind.dataDir=/absolute/test-folder -jar target/tutormind-0.1.0-SNAPSHOT.jar
```

1. **Start fresh.** The Main Menu appears first. Click *Start practice*: diagnostic
   mode locks Hint and normal practice controls. Submit without an answer or without
   a confidence rating: no attempt should be recorded. A submitted answer shows the
   explanation.
2. **Resume.** For ENC-01, choose A with VERY_SURE and submit. Close and reopen.
   The app should resume with ENC-02 without repeating the first record.
3. **Finish diagnostic.** Complete all ten questions. Check topic results and
   unlocked practice controls. Later practice must not change these diagnostic scores.
4. **Follow a recommendation.** ENC-01 should be prioritized as a high-confidence
   mistake. Answer B with a Hint: the mistake stays pending. Answer B independently
   in Mistake review: it clears, but both attempts remain in history.
5. **Check uncertainty.** A correct NOT_SURE answer without a Hint should suggest
   another question in the same topic. A later independent correct answer in that
   topic with SOMEWHAT_SURE or VERY_SURE resolves that suggestion.
6. **Check modes and statistics.** Recommended rounds have at most ten unique
   questions; Standard has 50 or ten for one topic. Empty review is allowed.
   Progress includes all attempts and shows the hint/review/diagnostic flags.
7. **Reopen after saving.** Records and diagnostic completion should return
   automatically. A second instance must not write to the same folder.
8. **Clear records.** Cancel confirmation first: nothing changes. Confirm it next:
   disk and memory become empty, and the diagnostic starts again. Reopen to check.
9. **Test errors in the disposable folder only.** A corrupt startup file must not
   be silently overwritten. Decline reset to retain it. Failed saving must show
   unsaved status and allow Retry save. Failed clear must preserve current history.
   Closing after a failed save must ask before discarding unsaved attempts.
10. **Resize.** At default and minimum sizes, actions and feedback remain reachable
    by scrolling. Progress tables are read-only; changing tabs preserves the question.
