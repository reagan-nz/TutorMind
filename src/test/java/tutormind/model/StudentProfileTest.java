package tutormind.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StudentProfileTest {
    @Test
    void emptyProfileHasNoAttempts() {
        StudentProfile p = new StudentProfile();
        assertEquals(new TopicProgress(0, 0, 0), p.getOverallProgress());
        assertEquals(0, p.getTopicProgress(Topic.INHERITANCE).accuracy());
    }

    @Test
    void derivesTopicAndOverallCountsFromHistory() {
        StudentProfile p = new StudentProfile();
        p.recordAttempt(new Attempt("A", Topic.INHERITANCE, "true", true, Confidence.VERY_SURE));
        p.recordAttempt(new Attempt("A", Topic.INHERITANCE, "false", false, Confidence.VERY_SURE));
        p.recordAttempt(new Attempt("B", Topic.ENCAPSULATION, "A", false, Confidence.NOT_SURE));
        assertEquals(new TopicProgress(3, 1, 1), p.getOverallProgress());
        assertEquals(new TopicProgress(2, 1, 1), p.getTopicProgress(Topic.INHERITANCE));
        assertEquals(0.5, p.getTopicProgress(Topic.INHERITANCE).accuracy());
        assertEquals(new TopicProgress(1, 0, 0), p.getTopicProgress(Topic.ENCAPSULATION));
    }

    @Test
    void historyIsAnImmutableSnapshot() {
        StudentProfile p = new StudentProfile();
        var snapshot = p.getAttemptHistory();
        p.recordAttempt(new Attempt("A", Topic.INHERITANCE, "true", true, Confidence.NOT_SURE));
        assertTrue(snapshot.isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> p.getAttemptHistory().clear());
        assertThrows(NullPointerException.class, () -> p.recordAttempt(null));
        assertThrows(NullPointerException.class, () -> p.getTopicProgress(null));
    }

    @Test
    void validatesAttemptAndProgressFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new Attempt(" ", Topic.INHERITANCE, "A", true, Confidence.NOT_SURE));
        assertThrows(NullPointerException.class,
                () -> new Attempt("A", Topic.INHERITANCE, "A", true, null));
        assertThrows(IllegalArgumentException.class, () -> new TopicProgress(1, 2, 0));
        assertThrows(IllegalArgumentException.class, () -> new TopicProgress(1, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new TopicProgress(-1, 0, 0));
    }

    @Test
    void reviewStateIsDerivedInOrderAndHistoryRemainsUntouched() {
        StudentProfile p = new StudentProfile();
        p.recordAttempt(new Attempt("A", Topic.INHERITANCE, "false", false, Confidence.NOT_SURE));
        p.recordAttempt(new Attempt("A", Topic.INHERITANCE, "false", false, Confidence.NOT_SURE));
        p.recordAttempt(new Attempt("B", Topic.ENCAPSULATION, "A", false, Confidence.NOT_SURE));
        var snapshot = p.getReviewQuestionIds();
        assertEquals(java.util.List.of("A", "B"), snapshot);
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        p.recordAttempt(new Attempt("A", Topic.INHERITANCE, "true", true, Confidence.NOT_SURE, true, true));
        assertEquals(java.util.List.of("A", "B"), p.getReviewQuestionIds());
        p.recordAttempt(new Attempt("A", Topic.INHERITANCE, "true", true, Confidence.NOT_SURE, false, true));
        assertEquals(java.util.List.of("B"), p.getReviewQuestionIds());
        p.recordAttempt(new Attempt("A", Topic.INHERITANCE, "false", false, Confidence.NOT_SURE));
        assertEquals(java.util.List.of("B", "A"), p.getReviewQuestionIds());
        assertEquals(java.util.List.of("A", "B"), snapshot);
        assertEquals(6, p.getAttemptHistory().size());
    }

    @Test
    void hintedCorrectAnswerDoesNotCreateANewMistake() {
        StudentProfile p = new StudentProfile();
        p.recordAttempt(new Attempt("A", Topic.INHERITANCE, "true", true, Confidence.NOT_SURE, true, false));
        assertTrue(p.getReviewQuestionIds().isEmpty());
        assertEquals(new TopicProgress(1, 1, 0), p.getOverallProgress());
    }

    @Test
    void replacementValidatesBeforeClearingAndCopiesCallerData() {
        StudentProfile profile = new StudentProfile();
        Attempt original = new Attempt("A", Topic.INHERITANCE, "true", true, Confidence.NOT_SURE);
        profile.recordAttempt(original);
        assertThrows(NullPointerException.class, () -> profile.replaceAttempts(null));
        assertThrows(NullPointerException.class,
                () -> profile.replaceAttempts(java.util.Arrays.asList(original, null)));
        assertEquals(java.util.List.of(original), profile.getAttemptHistory());
        var input = new java.util.ArrayList<>(java.util.List.of(original));
        profile.replaceAttempts(input);
        input.clear();
        assertEquals(java.util.List.of(original), profile.getAttemptHistory());
        profile.replaceAttempts(java.util.List.of());
        assertTrue(profile.getAttemptHistory().isEmpty());
    }
}
