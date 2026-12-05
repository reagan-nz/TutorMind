package tutormind.core;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import tutormind.model.*;
import static org.junit.jupiter.api.Assertions.*;

class TutorFeaturesTest {
    private final StudentProfile profile = new StudentProfile();
    private final QuestionBank bank = QuestionBank.createDefault();
    private final TutorEngine engine = new TutorEngine(bank, profile);

    private void record(String id, boolean correct, boolean hint, boolean review) {
        Question q = bank.getById(id).orElseThrow();
        String incorrect = q instanceof TrueFalseQuestion
                ? (q.getCorrectAnswer().equals("true") ? "false" : "true")
                : (q.getCorrectAnswer().equals("A") ? "B" : "A");
        profile.recordAttempt(new Attempt(id, q.getTopic(), correct ? q.getCorrectAnswer() : incorrect,
                correct, Confidence.NOT_SURE, hint, review));
    }

    private List<String> orderedTopics(Topic... topics) {
        return java.util.Arrays.stream(topics).flatMap(topic -> bank.getByTopic(topic).stream()).map(Question::getId).toList();
    }

    private List<String> finishRound() {
        List<String> ids = new ArrayList<>();
        while (engine.getCurrentQuestion().isPresent()) {
            Question q = engine.getCurrentQuestion().orElseThrow();
            ids.add(q.getId());
            engine.submitAnswer(q.getCorrectAnswer(), Confidence.NOT_SURE);
            engine.nextQuestion();
        }
        return ids;
    }

    @Test
    void hintIsIdempotentAndDoesNotRecordAnAttempt() {
        assertEquals(bank.getById("ENC-01").orElseThrow().getHint(), engine.showHint());
        assertEquals(engine.showHint(), engine.showHint());
        assertTrue(profile.getAttemptHistory().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> engine.submitAnswer("", Confidence.NOT_SURE));
        Attempt attempt = engine.submitAnswer("B", Confidence.NOT_SURE);
        assertTrue(attempt.usedHint());
        assertTrue(attempt.correct());
        assertFalse(attempt.reviewMode());
        assertThrows(IllegalStateException.class, engine::showHint);
        engine.nextQuestion();
        assertFalse(engine.submitAnswer("false", Confidence.NOT_SURE).usedHint());
    }

    @Test
    void restartingOrSwitchingModeResetsUnsubmittedHint() {
        engine.showHint();
        engine.startAll();
        assertFalse(engine.submitAnswer("B", Confidence.NOT_SURE).usedHint());
        engine.startWeakTopics();
        engine.showHint();
        engine.startTopic(Topic.INHERITANCE);
        assertFalse(engine.submitAnswer("B", Confidence.NOT_SURE).usedHint());
    }

    @Test
    void emptyAndExhaustedRoundsRejectHint() {
        engine.startReview();
        assertEquals(0, engine.getRoundSize());
        assertThrows(IllegalStateException.class, engine::showHint);
        engine.startTopic(Topic.ENCAPSULATION);
        finishRound();
        assertThrows(IllegalStateException.class, engine::showHint);
    }

    @Test
    void reviewDeduplicatesMistakesAndFiltersTopicInBankOrder() {
        record("INH-01", false, false, false);
        record("ENC-01", false, false, false);
        record("ENC-01", false, false, true);
        engine.startReview();
        assertEquals(2, engine.getRoundSize());
        assertEquals("ENC-01", engine.getCurrentQuestion().orElseThrow().getId());
        engine.startReview(Topic.INHERITANCE);
        assertEquals(List.of("INH-01"), finishRound());
        assertTrue(profile.getAttemptHistory().get(3).reviewMode());
        assertEquals(List.of("ENC-01"), profile.getReviewQuestionIds());
    }

    @Test
    void hintedReviewSuccessStaysPendingUntilIndependentSuccess() {
        record("ENC-01", false, false, false);
        engine.startReview();
        engine.showHint();
        Attempt hinted = engine.submitAnswer("B", Confidence.VERY_SURE);
        assertTrue(hinted.usedHint());
        assertTrue(hinted.reviewMode());
        assertEquals(List.of("ENC-01"), profile.getReviewQuestionIds());
        engine.nextQuestion();
        assertTrue(engine.getCurrentQuestion().isEmpty());
        engine.startReview();
        engine.submitAnswer("B", Confidence.NOT_SURE);
        assertTrue(profile.getReviewQuestionIds().isEmpty());
        assertEquals(new TopicProgress(3, 2, 0), profile.getOverallProgress());
        engine.startReview();
        assertTrue(engine.getCurrentQuestion().isEmpty());
    }

    @Test
    void incorrectReviewRemainsPendingAndStandardSuccessAlsoResolvesIt() {
        record("ENC-01", false, false, false);
        engine.startReview();
        engine.submitAnswer("A", Confidence.VERY_SURE);
        assertEquals(List.of("ENC-01"), profile.getReviewQuestionIds());
        assertEquals(1, profile.getOverallProgress().confidentMistakes());
        engine.startAll();
        Attempt attempt = engine.submitAnswer("B", Confidence.NOT_SURE);
        assertFalse(attempt.reviewMode());
        assertTrue(profile.getReviewQuestionIds().isEmpty());
    }

    @Test
    void reviewRoundIsAFixedSnapshotWithNoRepeatAfterResolution() {
        record("ENC-01", false, false, false);
        record("INH-01", false, false, false);
        engine.startReview();
        assertEquals(List.of("ENC-01", "INH-01"), finishRound());
        assertEquals(2, engine.getRoundSize());
        assertEquals(2, engine.getPosition());
        assertTrue(profile.getReviewQuestionIds().isEmpty());
        assertThrows(IllegalStateException.class, () -> engine.submitAnswer("B", Confidence.NOT_SURE));
    }

    @Test
    void weakColdStartIsStableAndContainsEveryQuestionOnce() {
        engine.startWeakTopics();
        assertEquals(orderedTopics(Topic.values()), finishRound());
        assertEquals(50, profile.getAttemptHistory().stream().map(Attempt::questionId).distinct().count());
    }

    @Test
    void weakRoundPrioritizesUnseenThenLowestAccuracyAndFreezesOrdering() {
        record("ENC-01", true, false, false);
        record("INH-01", false, false, false);
        engine.startWeakTopics();
        assertEquals(orderedTopics(Topic.POLYMORPHISM, Topic.STATIC_INSTANCE, Topic.OBJECT_REFERENCES, Topic.INHERITANCE, Topic.ENCAPSULATION), finishRound());
    }

    @Test
    void weakAccuracyTiesPreferFewerAttemptsThenTopicOrder() {
        for (Topic topic : Topic.values()) {
            Question q = bank.getByTopic(topic).get(0);
            record(q.getId(), false, false, false);
        }
        record("ENC-01", false, false, false);
        engine.startWeakTopics();
        assertEquals(orderedTopics(Topic.INHERITANCE, Topic.POLYMORPHISM, Topic.STATIC_INSTANCE, Topic.OBJECT_REFERENCES, Topic.ENCAPSULATION), finishRound());
    }

    @Test
    void emptyBankSupportsAllModesAndSkipsUnknownReviewIds() {
        record("ENC-01", false, false, false);
        TutorEngine empty = new TutorEngine(new QuestionBank(List.of()), profile);
        empty.startWeakTopics();
        assertTrue(empty.getCurrentQuestion().isEmpty());
        empty.startReview();
        assertEquals(0, empty.getRoundSize());
        empty.startReview(Topic.ENCAPSULATION);
        assertTrue(empty.getCurrentQuestion().isEmpty());
        assertThrows(NullPointerException.class, () -> empty.startReview(null));
    }
}
