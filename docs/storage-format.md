# TutorMind progress format — version 1

UTF-8 text; each record occupies one line. Fields are separated by a tab character.
The writer uses LF line endings. The reader also accepts CRLF. No Java object
serialization or external parser is used.

```text
TUTORMIND<TAB>1
questionId<TAB>topic<TAB>answer<TAB>correct<TAB>confidence<TAB>usedHint<TAB>reviewMode
END<TAB>numberOfAttempts
```

The second line above illustrates a record; there is no column-heading line in a
real file. An empty file history consists of the version header and `END<TAB>0`.
Repeated question IDs are allowed: these are chronological attempts, not unique
question definitions. File order drives review state. Booleans must be exactly
`true` or `false`; Topic and Confidence names must match the Java enums.

Every record is checked against the current QuestionBank: known ID, matching
Topic, valid answer, and correctness matching `checkAnswer`. The header version,
record count, field count, UTF-8 encoding, and size limits are checked before the
profile changes. This is structural/semantic validation, not a digital signature;
it cannot detect every possible edit that still satisfies those rules. It cannot
verify hint use, confidence, or review intent independently of the saved record.

Version 1 has no migration from older formats (Days 1–3 did not write progress
files). If a future question bank changes existing IDs or correct answers, some
files may no longer load; no silent identity remapping or repair is performed.
The app shows the error and retains the current history.

On save, all records are validated before writing. A unique temporary file in the
same directory is written, then moved with ATOMIC_MOVE and REPLACE_EXISTING. A
filesystem without atomic replacement support causes a visible save failure.
Temporary files are cleaned on normal failure; a forcibly terminated process may
leave an ignored `.tutormind-*.tmp` file. This is not a guarantee against hardware
failure or loss of an unsaved session.

Limits: 1,048,576 bytes and 10,000 attempts. Derived statistics, pending-review
lists, filenames, user identifiers, practice mode, and round cursor are not stored.
