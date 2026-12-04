package tutormind.model;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Objects;

/** Attempt history is the only source of truth for progress. */
public final class StudentProfile {
    private final List<Attempt> attempts = new ArrayList<>();

    public void recordAttempt(Attempt attempt) {
        attempts.add(Objects.requireNonNull(attempt, "attempt"));
    }

    /** Validate the full replacement before touching the current history. */
    public void replaceAttempts(List<Attempt> history) {
        List<Attempt> replacement = List.copyOf(history);
        attempts.clear();
        attempts.addAll(replacement);
    }

    public List<Attempt> getAttemptHistory() { return List.copyOf(attempts); }

    public TopicProgress getTopicProgress(Topic topic) {
        Objects.requireNonNull(topic, "topic");
        return summarize(attempts.stream().filter(a -> a.topic() == topic).toList());
    }

    public TopicProgress getOverallProgress() { return summarize(attempts); }

    /** A mistake stays pending until a later correct answer without a hint. */
    public List<String> getReviewQuestionIds() {
        LinkedHashSet<String> pending = new LinkedHashSet<>();
        for (Attempt attempt : attempts) {
            if (!attempt.correct()) pending.add(attempt.questionId());
            else if (!attempt.usedHint()) pending.remove(attempt.questionId());
        }
        return List.copyOf(pending);
    }

    private TopicProgress summarize(List<Attempt> history) {
        int correct = 0;
        int confidentMistakes = 0;
        for (Attempt attempt : history) {
            if (attempt.correct()) correct++;
            else if (attempt.confidence() == Confidence.VERY_SURE) confidentMistakes++;
        }
        return new TopicProgress(history.size(), correct, confidentMistakes);
    }
}
