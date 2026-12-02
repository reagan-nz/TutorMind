package tutormind.model;

/** Derived snapshot, never independently updated or persisted. */
public record TopicProgress(int attempts, int correct, int confidentMistakes) {
    public TopicProgress {
        if (attempts < 0 || correct < 0 || correct > attempts
                || confidentMistakes < 0 || confidentMistakes > attempts - correct) {
            throw new IllegalArgumentException("Inconsistent progress counts");
        }
    }

    /** No attempts yields 0; the UI displays no data instead of a percentage. */
    public double accuracy() {
        return attempts == 0 ? 0.0 : (double) correct / attempts;
    }
}
