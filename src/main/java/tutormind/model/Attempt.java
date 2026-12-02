package tutormind.model;

import java.util.Objects;

/** One immutable, valid submission. Question definitions never store responses. */
public record Attempt(String questionId, Topic topic, String answer,
                      boolean correct, Confidence confidence) {
    public Attempt {
        Question.requireText(questionId, "questionId");
        Objects.requireNonNull(topic, "topic");
        Question.requireText(answer, "answer");
        Objects.requireNonNull(confidence, "confidence");
    }
}
