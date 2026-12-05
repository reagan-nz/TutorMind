package tutormind.core;

import java.util.List;
import org.junit.jupiter.api.Test;
import tutormind.model.*;
import static org.junit.jupiter.api.Assertions.*;

class TutorEngineTest {
    private final StudentProfile profile = new StudentProfile();
    private final TutorEngine engine = new TutorEngine(QuestionBank.createDefault(), profile);

    @Test
    void recordsValidAnswersAndBlocksDuplicateSubmission() {
        assertEquals("ENC-01", engine.getCurrentQuestion().orElseThrow().getId());
        Attempt a = engine.submitAnswer(" b ", Confidence.SOMEWHAT_SURE);
        assertTrue(a.correct());
        assertEquals("B", a.answer());
        assertEquals(Confidence.SOMEWHAT_SURE, a.confidence());
        assertThrows(IllegalStateException.class, () -> engine.submitAnswer("A", Confidence.NOT_SURE));
        assertEquals(1, profile.getAttemptHistory().size());
        engine.nextQuestion();
        assertEquals("ENC-02", engine.getCurrentQuestion().orElseThrow().getId());
        assertFalse(engine.isSubmitted());
    }

    @Test
    void invalidInputsDoNotChangeStateOrHistory() {
        for (String input : new String[]{null, "", " ", "D", "AB", "1"}) {
            assertThrows(IllegalArgumentException.class, () -> engine.submitAnswer(input, Confidence.NOT_SURE));
        }
        assertThrows(NullPointerException.class, () -> engine.submitAnswer("A", null));
        assertThrows(IllegalStateException.class, engine::nextQuestion);
        assertTrue(profile.getAttemptHistory().isEmpty());
        assertFalse(engine.isSubmitted());
        assertEquals(1, engine.getPosition());
    }

    @Test
    void falseIsValidButArbitraryTextIsNot() {
        engine.startTopic(Topic.OBJECT_REFERENCES);
        engine.submitAnswer("A", Confidence.VERY_SURE);
        engine.nextQuestion();
        assertThrows(IllegalArgumentException.class, () -> engine.submitAnswer("yes", Confidence.NOT_SURE));
        Attempt attempt = engine.submitAnswer(" FALSE ", Confidence.VERY_SURE);
        assertFalse(attempt.correct());
        assertEquals("false", attempt.answer());
        assertEquals(2, profile.getOverallProgress().confidentMistakes());
    }

    @Test
    void exhaustsRoundAndRestartsWithoutDeletingHistory() {
        engine.startTopic(Topic.INHERITANCE);
        assertEquals(10, engine.getRoundSize());
        for (int i = 0; i < 10; i++) {
            Question q = engine.getCurrentQuestion().orElseThrow();
            engine.submitAnswer(q.getCorrectAnswer(), Confidence.NOT_SURE);
            engine.nextQuestion();
        }
        assertTrue(engine.getCurrentQuestion().isEmpty());
        assertThrows(IllegalStateException.class, () -> engine.submitAnswer("A", Confidence.NOT_SURE));
        assertThrows(IllegalStateException.class, engine::nextQuestion);
        engine.startAll();
        assertEquals(50, engine.getRoundSize());
        assertEquals(1, engine.getPosition());
        assertEquals(10, profile.getAttemptHistory().size());
        assertEquals(new TopicProgress(10, 10, 0), profile.getOverallProgress());
    }

    @Test
    void switchingTopicAbandonsUnsubmittedQuestionWithoutRecordingIt() {
        engine.startTopic(Topic.POLYMORPHISM);
        assertEquals("POL-01", engine.getCurrentQuestion().orElseThrow().getId());
        assertTrue(profile.getAttemptHistory().isEmpty());
        assertThrows(NullPointerException.class, () -> engine.startTopic(null));
        assertEquals("POL-01", engine.getCurrentQuestion().orElseThrow().getId());
    }

    @Test
    void emptyBankIsSafe() {
        TutorEngine empty = new TutorEngine(new QuestionBank(List.of()), profile);
        assertTrue(empty.getCurrentQuestion().isEmpty());
        assertEquals(0, empty.getPosition());
        assertEquals(0, empty.getRoundSize());
        assertThrows(IllegalStateException.class, empty::nextQuestion);
    }

    @Test
    void allFiftyQuestionsCanBeSubmittedOnceWithExpectedAggregate() {
        while (engine.getCurrentQuestion().isPresent()) {
            Question q = engine.getCurrentQuestion().orElseThrow();
            engine.submitAnswer(q.getCorrectAnswer(), Confidence.VERY_SURE);
            engine.nextQuestion();
        }
        assertEquals(new TopicProgress(50, 50, 0), profile.getOverallProgress());
        for (Topic topic : Topic.values()) assertEquals(new TopicProgress(10, 10, 0), profile.getTopicProgress(topic));
    }
}
