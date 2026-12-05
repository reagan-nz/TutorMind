# Saved progress

TutorMind uses `~/Documents/TutorMind/progress.tutormind`. Startup loads the file;
each submitted answer saves it. A `progress.lock` file is used with an operating
system lock to prevent two running writers. The lock releases when the app exits.

For an isolated test, set `-Dtutormind.dataDir=/absolute/test-folder`.

## File format

Version 2 is UTF-8 text with tab-separated fields and no column-heading row:

```text
TUTORMIND<TAB>2
questionId<TAB>topic<TAB>answer<TAB>correct<TAB>confidence<TAB>usedHint<TAB>reviewMode<TAB>diagnostic
END<TAB>numberOfAttempts
```

The writer uses LF; the reader also accepts CRLF. Boolean values are `true` or
`false`, and Topic/Confidence use their enum names. Repeated question IDs represent
separate attempts. Diagnostic IDs must be unique, come from the first two questions
per topic, and have neither hint nor review flags.

Version 1 has seven fields and no diagnostic flag. It is read with `diagnostic=false`
and written as version 2 on the next save. Old manually selected files are not
searched automatically. To use one, close the app, back up existing progress, and
copy the old file to the fixed location.

## Validation and failure handling

Files are limited to 1 MiB and 10,000 attempts. Loading checks encoding, version,
field/count markers, enum and boolean values, known question IDs, valid answers,
stored correctness, and diagnostic constraints before replacing history. Statistics,
pending review and diagnostic completion are then derived from that history.

Saving validates first, writes a temporary file in the same directory, and
atomically replaces the saved file. If this fails, the saved baseline is unchanged
and unsaved attempts stay in memory. Retry saves the current snapshot without
creating another attempt. Clear uses the same process with an empty history,
replacing memory only after the write succeeds.

A corrupt startup file requires an explicit reset or the app stops without
changing it. Closing after failed saving asks before discarding unsaved records.
A crash may leave a `.tutormind-*.tmp` file. These files, saved history and the lock
file are ignored by Git.

The format is plain text, not encrypted or tamper-proof. It stores submissions,
not unsubmitted choices or ordinary round position. Diagnostic resumes by saved
IDs; other practice starts a fresh recommended round after reopening.
