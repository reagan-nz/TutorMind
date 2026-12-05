package tutormind.core;

import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import tutormind.model.*;

/** Fixed-snapshot practice rounds; one submission per question per round. */
public final class TutorEngine {
    private final QuestionBank bank;
    private final StudentProfile profile;
    private List<Question> round = List.of();
    private int index;
    private boolean submitted;
    private boolean usedHint;
    private boolean reviewMode;
    private boolean diagnosticMode;
    private Map<String, String> reasons = Map.of();

    public TutorEngine(QuestionBank bank, StudentProfile profile) {
        this.bank = Objects.requireNonNull(bank, "bank");
        this.profile = Objects.requireNonNull(profile, "profile");
        startAll();
    }

    public void startDiagnostic() {
        start(new LearningPlan(bank, profile).remainingDiagnostic(), false);
        diagnosticMode = true;
    }

    public void startRecommended() {
        var recommendations = new LearningPlan(bank, profile).recommendations();
        start(recommendations.stream().map(LearningPlan.Recommendation::question).toList(), false);
        Map<String, String> map = new java.util.HashMap<>();
        for (var recommendation : recommendations) map.put(recommendation.question().getId(), recommendation.reason());
        reasons = Map.copyOf(map);
    }

    public String getRecommendationReason() {
        return getCurrentQuestion().map(q -> reasons.getOrDefault(q.getId(), "")).orElse("");
    }

    public boolean isDiagnosticMode() { return diagnosticMode; }

    public void startAll() { start(bank.getAll(), false); }
    public void startTopic(Topic topic) { start(bank.getByTopic(topic), false); }

    /** Unseen topics first, then lowest accuracy; ties use fewer attempts and enum order. */
    public void startWeakTopics() {
        Map<Topic, TopicProgress> stats = new EnumMap<>(Topic.class);
        for (Topic topic : Topic.values()) stats.put(topic, profile.getTopicProgress(topic));
        List<Topic> topics = new ArrayList<>(List.of(Topic.values()));
        topics.sort(Comparator.<Topic>comparingInt(t -> stats.get(t).attempts() == 0 ? 0 : 1)
                .thenComparingDouble(t -> stats.get(t).accuracy())
                .thenComparingInt(t -> stats.get(t).attempts())
                .thenComparingInt(Topic::ordinal));
        List<Question> questions = new ArrayList<>();
        for (Topic topic : topics) questions.addAll(bank.getByTopic(topic));
        start(questions, false);
    }

    public void startReview() { startReviewQuestions(bank.getAll()); }
    public void startReview(Topic topic) { startReviewQuestions(bank.getByTopic(topic)); }

    private void startReviewQuestions(List<Question> candidates) {
        var pending = new HashSet<>(profile.getReviewQuestionIds());
        LearningPlan plan = new LearningPlan(bank, profile);
        start(candidates.stream().filter(q -> pending.contains(q.getId()))
                .sorted(Comparator.comparingInt(q -> plan.reviewPriority(q.getId()))).toList(), true);
    }

    public String showHint() {
        Question question = getCurrentQuestion().orElseThrow(
                () -> new IllegalStateException("No current question"));
        if (submitted) throw new IllegalStateException("Answer already submitted");
        if (diagnosticMode) throw new IllegalStateException("Hints are unavailable during the diagnostic");
        usedHint = true;
        return question.getHint();
    }

    public boolean isReviewMode() { return reviewMode; }

    private void start(List<Question> questions, boolean reviewMode) {
        round = List.copyOf(questions);
        diagnosticMode = false;
        reasons = Map.of();
        this.reviewMode = reviewMode;
        usedHint = false;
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
                question.checkAnswer(normalized), confidence, usedHint, reviewMode, diagnosticMode);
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
        usedHint = false;
    }
}
