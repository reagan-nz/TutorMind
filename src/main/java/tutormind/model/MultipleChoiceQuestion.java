package tutormind.model;

import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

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
    public boolean isValidAnswer(String answer) {
        if (answer == null) return false;
        String normalized = answer.strip().toUpperCase(Locale.ROOT);
        return normalized.length() == 1 && normalized.charAt(0) >= 'A'
                && normalized.charAt(0) < 'A' + options.size();
    }

    @Override
    public String getCorrectAnswer() {
        return String.valueOf((char) ('A' + correctOptionIndex));
    }

    @Override
    public String normalizeAnswer(String answer) {
        return answer.strip().toUpperCase(Locale.ROOT);
    }

    @Override
    public List<String> getAnswerKeys() {
        return IntStream.range(0, options.size()).mapToObj(i -> String.valueOf((char) ('A' + i))).toList();
    }

    @Override
    public String getChoiceLabel(String key) {
        return key + ". " + options.get(normalizeAnswer(key).charAt(0) - 'A');
    }
}
