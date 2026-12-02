package tutormind.core;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import tutormind.model.*;

/** Sequential practice round; one submission per question per round. */
public final class TutorEngine {
    private final QuestionBank bank;
    private final StudentProfile profile;
    private List<Question> round = List.of();
    private int index;
    private boolean submitted;

    public TutorEngine(QuestionBank bank, StudentProfile profile) {
        this.bank = Objects.requireNonNull(bank, "bank");
        this.profile = Objects.requireNonNull(profile, "profile");
        startAll();
    }

    public void startAll() { start(bank.getAll()); }
    public void startTopic(Topic topic) { start(bank.getByTopic(topic)); }

    private void start(List<Question> questions) {
        round = questions;
        index = 0;
        submitted = false;
    }

    public Optional<Question> getCurrentQuestion() {
        return index < round.size() ? Optional.of(round.get(index)) : Optional.empty();
    }

    public int getRoundSize() { return round.size(); }
    public int getPosition() { return Math.min(index + 1, round.size()); }
    public boolean isSubmitted() { return submitted; }

    public Attempt submitAnswer(String answer, Confidence confidence) {
        Question question = getCurrentQuestion().orElseThrow(
                () -> new IllegalStateException("No current question"));
        if (submitted) throw new IllegalStateException("Already submitted");
        Objects.requireNonNull(confidence, "confidence");
        if (!question.isValidAnswer(answer)) throw new IllegalArgumentException("Select a valid answer");
        String normalized = answer.strip().toUpperCase(Locale.ROOT);
        if (question instanceof TrueFalseQuestion) normalized = normalized.toLowerCase(Locale.ROOT);
        Attempt attempt = new Attempt(question.getId(), question.getTopic(), normalized,
                question.checkAnswer(normalized), confidence);
        profile.recordAttempt(attempt);
        submitted = true;
        return attempt;
    }

    public void nextQuestion() {
        if (getCurrentQuestion().isEmpty() || !submitted) {
            throw new IllegalStateException("Submit the current answer first");
        }
        index++;
        submitted = false;
    }
}
