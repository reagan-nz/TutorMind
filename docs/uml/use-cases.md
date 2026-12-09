# Use cases

![Use case diagram](use-cases.svg)

The Student is the only actor. Startup, loading and automatic saving are supporting system flows
(SD-08, SD-09), not student goals. Buttons such as *Next question* are steps inside a use case.

## UC-01 Complete initial diagnostic

| UC Reference Name/Number | **UC-01 Complete initial diagnostic** |
|---|---|
| Overview | On first use, the student answers a fixed diagnostic of 10 questions (the first two of every topic). Each answer needs a confidence rating; hints are disabled. After each submission the result and the explanation are shown. When all 10 are answered, per-topic scores are shown and the other practice modes unlock. Closing the program resumes at the next unanswered question. |
| Related use cases | «include» UC-06. Must be completed before UC-02, UC-03 and UC-04. |
| Actors | Student |
| Sequence diagram | [SD-01](SD01-diagnostic.svg) |

## UC-02 Practice questions by topic

| UC Reference Name/Number | **UC-02 Practice questions by topic** |
|---|---|
| Overview | The student chooses Standard practice for one topic or all topics, or Weak topics first (topics with no attempts first, then lowest accuracy). The system builds a round and presents the questions one by one. |
| Related use cases | «include» UC-06; UC-07 may extend each answer. Requires UC-01. |
| Actors | Student |
| Sequence diagram | [SD-02](SD02-practice.svg) |

## UC-03 Follow recommended practice

| UC Reference Name/Number | **UC-03 Follow recommended practice** |
|---|---|
| Overview | The system builds a round of at most 10 questions: high-confidence mistakes, other pending mistakes, hint-assisted successes, unsure correct answers, then unattempted questions from weaker topics. The reason for each question is shown. |
| Related use cases | «include» UC-06; UC-07 may extend each answer. Requires UC-01. |
| Actors | Student |
| Sequence diagram | [SD-03](SD03-recommended.svg) |

## UC-04 Review mistakes

| UC Reference Name/Number | **UC-04 Review mistakes** |
|---|---|
| Overview | The student reviews pending mistakes, optionally for one topic; high-confidence mistakes come first. A mistake stays pending until answered correctly without a hint. |
| Related use cases | «include» UC-06 (review attempts); UC-07 may extend each answer. Requires UC-01. |
| Actors | Student |
| Sequence diagram | [SD-04](SD04-review.svg) |

## UC-05 View progress summary

| UC Reference Name/Number | **UC-05 View progress summary** |
|---|---|
| Overview | Shows overall accuracy, a per-topic table, pending mistakes, diagnostic results, current priorities with reasons and the full attempt history. Read-only. |
| Related use cases | None in the diagram; displays data produced through UC-06. |
| Actors | Student |
| Sequence diagram | [SD-05](SD05-progress.svg) |

## UC-06 Answer question and rate confidence

| UC Reference Name/Number | **UC-06 Answer question and rate confidence** |
|---|---|
| Overview | The student selects an answer and a confidence level and submits. Missing input creates no record. The question validates, normalizes and grades the answer polymorphically; an Attempt is recorded; the result and explanation are shown; progress is saved automatically. |
| Related use cases | Included by UC-01 to UC-04. Extended by UC-07. |
| Actors | Student |
| Sequence diagram | [SD-06](SD06-answer.svg) |

## UC-07 Request hint

| UC Reference Name/Number | **UC-07 Request hint** |
|---|---|
| Overview | Before submitting, the student may show the pre-written hint. The attempt is marked hint-assisted and does not clear a pending mistake. Not available in the diagnostic. |
| Related use cases | «extend» UC-06, condition: not in the initial diagnostic. |
| Actors | Student |
| Sequence diagram | [SD-06](SD06-answer.svg) |

## UC-08 Clear learning records

| UC Reference Name/Number | **UC-08 Clear learning records** |
|---|---|
| Overview | After confirmation the system saves an empty history file first and then clears memory, so a failed save loses nothing. Practice returns to a fresh diagnostic. Declining changes nothing. |
| Related use cases | None in the diagram; afterwards the student starts again with UC-01. |
| Actors | Student |
| Sequence diagram | [SD-07](SD07-clear.svg) |
