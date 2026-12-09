package tutormind.core;

import java.util.*;
import tutormind.model.*;

/** Small deterministic rules; each recommendation has a human-readable reason. */
public final class LearningPlan {
    public record Recommendation(Question question, int priority, String reason) { }
    private final QuestionBank bank;
    private final StudentProfile profile;

    public LearningPlan(QuestionBank bank, StudentProfile profile) {
        this.bank = Objects.requireNonNull(bank);
        this.profile = Objects.requireNonNull(profile);
    }

    public List<Question> diagnosticQuestions() { return bank.getDiagnosticSet(); }

    /** Unseen topics first, then lowest accuracy; ties use fewer attempts and enum order. */
    public List<Topic> weakTopicOrder() {
        Map<Topic, TopicProgress> stats = new EnumMap<>(Topic.class);
        for (Topic topic : Topic.values()) stats.put(topic, profile.getTopicProgress(topic));
        List<Topic> topics = new ArrayList<>(List.of(Topic.values()));
        topics.sort(Comparator.<Topic>comparingInt(t -> stats.get(t).attempts() == 0 ? 0 : 1)
                .thenComparingDouble(t -> stats.get(t).accuracy())
                .thenComparingInt(t -> stats.get(t).attempts())
                .thenComparingInt(Topic::ordinal));
        return List.copyOf(topics);
    }

    public List<Question> remainingDiagnostic() {
        Set<String> answered = new HashSet<>();
        profile.getAttemptHistory().stream().filter(Attempt::diagnostic).forEach(a -> answered.add(a.questionId()));
        return diagnosticQuestions().stream().filter(q -> !answered.contains(q.getId())).toList();
    }

    public boolean diagnosticComplete() { return remainingDiagnostic().isEmpty(); }

    public String diagnosticSummary() {
        StringBuilder result = new StringBuilder("Diagnostic results (first assessment only):\n");
        for (Topic topic : Topic.values()) {
            var rows = profile.getAttemptHistory().stream().filter(a -> a.diagnostic() && a.topic() == topic).toList();
            result.append(topic).append(": ").append(rows.stream().filter(Attempt::correct).count())
                    .append(" / ").append(rows.size()).append(" correct\n");
        }
        return result.toString();
    }

    public int reviewPriority(String id) {
        List<Attempt> history = profile.getAttemptHistory();
        for (int i = history.size() - 1; i >= 0; i--) {
            Attempt a = history.get(i);
            if (a.questionId().equals(id) && !a.correct()) return a.confidence() == Confidence.VERY_SURE ? 0 : 1;
        }
        return 1;
    }

    public List<Recommendation> recommendations() {
        List<Attempt> history = profile.getAttemptHistory();
        Map<String, Attempt> latest = new HashMap<>();
        for (Attempt attempt : history) latest.put(attempt.questionId(), attempt);
        Set<String> pending = new HashSet<>(profile.getReviewQuestionIds());
        Map<String, Recommendation> targets = new LinkedHashMap<>();
        for (Question q : bank.getAll()) {
            Attempt last = latest.get(q.getId());
            if (pending.contains(q.getId())) {
                int priority = reviewPriority(q.getId());
                targets.put(q.getId(), new Recommendation(q, priority, priority == 0
                        ? "High-confidence mistake: check this concept again"
                        : "Pending mistake: answer independently without a hint"));
            } else if (last != null && last.correct() && last.usedHint()) {
                targets.put(q.getId(), new Recommendation(q, 2, "Hint-assisted success: try independently"));
            }
        }
        for (int i = 0; i < history.size(); i++) {
            Attempt source = history.get(i);
            if (!source.correct() || source.usedHint() || source.confidence() != Confidence.NOT_SURE
                    || latest.get(source.questionId()) != source) continue;
            boolean consolidated = false;
            for (int j = i + 1; j < history.size(); j++) {
                Attempt later = history.get(j);
                if (later.topic() == source.topic() && later.correct() && !later.usedHint()
                        && later.confidence() != Confidence.NOT_SURE) { consolidated = true; break; }
            }
            if (consolidated) continue;
            List<Question> alternatives = new ArrayList<>(bank.getByTopic(source.topic()));
            alternatives.sort(Comparator.comparingInt(q -> latest.containsKey(q.getId()) ? 1 : 0));
            for (Question q : alternatives) if (!q.getId().equals(source.questionId()) && !targets.containsKey(q.getId())) {
                targets.put(q.getId(), new Recommendation(q, 3, "Consolidate " + source.topic()
                        + ": a different question after an uncertain correct answer"));
                break;
            }
        }
        List<Recommendation> result = new ArrayList<>(targets.values());
        result.sort(Comparator.comparingInt(Recommendation::priority));
        List<Topic> topics = weakTopicOrder();
        List<List<Question>> groups = new ArrayList<>();
        for (Topic topic : topics) {
            List<Question> candidates = new ArrayList<>(bank.getByTopic(topic));
            candidates.sort(Comparator.comparingInt(q -> latest.containsKey(q.getId()) ? 1 : 0));
            groups.add(candidates.stream().filter(q -> !targets.containsKey(q.getId())).toList());
        }
        // Fill in topic order, one question per topic per pass, rather than one whole topic.
        int longest = groups.stream().mapToInt(List::size).max().orElse(0);
        for (int i = 0; i < longest; i++) for (List<Question> group : groups) if (i < group.size()) {
            Question q = group.get(i);
            result.add(new Recommendation(q, 4, latest.containsKey(q.getId())
                    ? "Continue practice in a lower-accuracy topic" : "Explore an unattempted question in a priority topic"));
        }
        return result.stream().limit(10).toList();
    }
}
