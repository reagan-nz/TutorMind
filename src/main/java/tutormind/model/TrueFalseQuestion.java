package tutormind.model;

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
}
