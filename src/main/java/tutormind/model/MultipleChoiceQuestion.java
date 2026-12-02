package tutormind.model;

import java.util.List;
import java.util.Locale;

public final class MultipleChoiceQuestion extends Question {
    private final List<String> options;
    private final int correctOptionIndex;

    /** Options use A-Z labels; the correct option index is zero-based. */
    public MultipleChoiceQuestion(String id, Topic topic, String prompt, String hint,
                                  String explanation, List<String> options, int correctOptionIndex) {
        super(id, topic, prompt, hint, explanation);
        this.options = List.copyOf(options);
        if (this.options.size() < 2 || this.options.size() > 26) {
            throw new IllegalArgumentException("Provide between 2 and 26 options");
        }
        for (String option : this.options) {
            requireText(option, "option");
        }
        if (correctOptionIndex < 0 || correctOptionIndex >= this.options.size()) {
            throw new IllegalArgumentException("Correct option index is out of range");
        }
        this.correctOptionIndex = correctOptionIndex;
    }

    public List<String> getOptions() { return options; }

    @Override
    public boolean checkAnswer(String answer) {
        return answer != null
                && getCorrectAnswer().equals(answer.strip().toUpperCase(Locale.ROOT));
    }

    @Override
    public String getCorrectAnswer() {
        return String.valueOf((char) ('A' + correctOptionIndex));
    }
}
