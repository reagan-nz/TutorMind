package tutormind.model;

import java.util.List;
import java.util.Locale;

public final class TrueFalseQuestion extends Question {
    private final boolean correctAnswer;

    public TrueFalseQuestion(String id, Topic topic, String prompt, String hint,
                             String explanation, boolean correctAnswer) {
        super(id, topic, prompt, hint, explanation);
        this.correctAnswer = correctAnswer;
    }

    @Override
    public boolean checkAnswer(String answer) {
        return answer != null && getCorrectAnswer().equalsIgnoreCase(answer.strip());
    }

    @Override
    public boolean isValidAnswer(String answer) {
        return answer != null && (answer.strip().equalsIgnoreCase("true")
                || answer.strip().equalsIgnoreCase("false"));
    }

    @Override
    public String getCorrectAnswer() {
        return Boolean.toString(correctAnswer);
    }

    @Override
    public String normalizeAnswer(String answer) {
        return answer.strip().toLowerCase(Locale.ROOT);
    }

    @Override
    public List<String> getAnswerKeys() {
        return List.of("true", "false");
    }

    @Override
    public String getChoiceLabel(String key) {
        return "true".equals(normalizeAnswer(key)) ? "True" : "False";
    }
}
