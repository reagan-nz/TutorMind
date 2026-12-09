package tutormind.model;

import java.util.List;
import java.util.Objects;

/** Immutable question definition; student responses belong to attempts. */
public abstract class Question {
    private final String id;
    private final Topic topic;
    private final String prompt;
    private final String hint;
    private final String explanation;

    protected Question(String id, Topic topic, String prompt, String hint, String explanation) {
        this.id = requireText(id, "id");
        this.topic = Objects.requireNonNull(topic, "topic");
        this.prompt = requireText(prompt, "prompt");
        this.hint = requireText(hint, "hint");
        this.explanation = requireText(explanation, "explanation");
    }

    protected static String requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }

    public final String getId() { return id; }
    public final Topic getTopic() { return topic; }
    public final String getPrompt() { return prompt; }
    public final String getHint() { return hint; }
    public final String getExplanation() { return explanation; }

    /** Invalid or missing responses return false; callers validate before recording attempts. */
    public abstract boolean checkAnswer(String answer);

    public abstract boolean isValidAnswer(String answer);

    public abstract String getCorrectAnswer();

    /** Converts a valid response to the stored form; each question type defines its own format. */
    public abstract String normalizeAnswer(String answer);

    /** Answer keys the learner can choose, in display order. */
    public abstract List<String> getAnswerKeys();

    /** Text shown beside one answer key. */
    public abstract String getChoiceLabel(String key);
}
