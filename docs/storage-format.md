# Progress storage

The default local file is `~/Documents/TutorMind/progress.tutormind`; override its
folder with `-Dtutormind.dataDir=/absolute/test-folder` for isolated tests. The app
automatically loads at startup and saves after every valid submission. The adjacent
`progress.lock` prevents a second running writer. Merely leaving a lock file behind
does not lock a profile: the operating system lock is released when the process exits.

## Current format 2

UTF-8 text with tab-separated fields. No column heading is stored.

```text
TUTORMIND<TAB>2
questionId<TAB>topic<TAB>answer<TAB>correct<TAB>confidence<TAB>usedHint<TAB>reviewMode<TAB>diagnostic
END<TAB>numberOfAttempts
```

The writer uses LF; the reader accepts CRLF as well. Empty history contains only
the header and `END<TAB>0`. Boolean fields are exactly `true`/`false`. Topic and
Confidence use enum names. Repeated non-diagnostic question IDs represent separate
chronological attempts. Diagnostic IDs are unique, restricted to the fixed first
two bank questions in each Topic, and cannot have hint or review flags.

Format 1 (seven fields, no diagnostic flag) remains readable. Its records receive
`diagnostic=false` and preserve history without pretending an assessment occurred.
A subsequent save writes format 2. This reader compatibility does not discover
old manually chosen files: move a backup to the fixed location with the app closed
if you want it to be loaded. Do not overwrite existing personal progress casually.

## Validation and failure behavior

Limits are 1,048,576 bytes and 10,000 attempts. Headers, end/count markers, field
counts, UTF-8, enum values, strict booleans, diagnostic constraints, known IDs,
matching Topics, valid answers, and stored correctness are checked before replacing
history. Results, pending review, and diagnostic completion are derived from that
history; there is no separate completion flag to get out of sync.

Validation is not authentication or encryption. A text edit that satisfies every
rule cannot necessarily be detected. Hint use and confidence are self-reported
records, not independently verified behavior. Existing question IDs and original
answers are retained across this release.

Save validates first, writes a unique temporary file in the same directory, and
uses ATOMIC_MOVE plus REPLACE_EXISTING. An unsupported filesystem causes a visible
failure rather than a non-atomic fallback. The saved baseline updates only after
success. Reset uses the same atomic save with empty history before clearing memory.
A crashed process may leave an ignored `.tutormind-*.tmp` file; a machine/storage
failure is outside this small app's durability guarantees.

A corrupt startup file blocks normal operation. The user may explicitly reset it
or decline and keep the file. Save errors retain unsaved memory and expose Retry
save. Closing after a failed save asks before discarding records. Only submitted
attempts are stored: ordinary practice starts a fresh recommended round on reopen;
an incomplete diagnostic resumes from its next missing question ID.
