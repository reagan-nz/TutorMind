package tutormind.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Attempt history is the only source of truth for progress. */
public final class StudentProfile {
    private final List<Attempt> attempts = new ArrayList<>();

    public void recordAttempt(Attempt attempt) {
        attempts.add(Objects.requireNonNull(attempt, "attempt"));
    }

    public List<Attempt> getAttemptHistory() { return List.copyOf(attempts); }

    public TopicProgress getTopicProgress(Topic topic) {
        Objects.requireNonNull(topic, "topic");
        return summarize(attempts.stream().filter(a -> a.topic() == topic).toList());
    }

    public TopicProgress getOverallProgress() { return summarize(attempts); }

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
