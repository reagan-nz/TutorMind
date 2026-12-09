package tutormind.core;

import java.util.List;
import org.junit.jupiter.api.Test;
import tutormind.model.*;
import static org.junit.jupiter.api.Assertions.*;

class LearningPlanTest {
    private final QuestionBank bank = QuestionBank.createDefault();
    private final StudentProfile profile = new StudentProfile();
    private final LearningPlan plan = new LearningPlan(bank, profile);
    private void add(String id, String answer, Confidence confidence, boolean hint) {
        Question q = bank.getById(id).orElseThrow();
        profile.recordAttempt(new Attempt(id, q.getTopic(), answer, q.checkAnswer(answer), confidence, hint, false));
    }
    @Test
    void diagnosticCoversFiveTopicsResumesAndIgnoresOrdinaryHistory() {
        assertEquals(10, plan.diagnosticQuestions().size());
        for (Topic topic : Topic.values()) assertEquals(2, plan.diagnosticQuestions().stream().filter(q -> q.getTopic()==topic).count());
        add("ENC-01", "B", Confidence.VERY_SURE, false);
        assertEquals(10, plan.remainingDiagnostic().size());
        TutorEngine engine = new TutorEngine(bank, profile); engine.startDiagnostic();
        assertThrows(IllegalStateException.class, engine::showHint);
        engine.submitAnswer("A", Confidence.VERY_SURE);
        assertEquals(9, plan.remainingDiagnostic().size());
        TutorEngine resumed = new TutorEngine(bank, profile); resumed.startDiagnostic();
        assertEquals("ENC-02", resumed.getCurrentQuestion().orElseThrow().getId());
        while (resumed.getCurrentQuestion().isPresent()) {
            Question q = resumed.getCurrentQuestion().orElseThrow();
            resumed.submitAnswer(q.getCorrectAnswer(), Confidence.VERY_SURE); resumed.nextQuestion();
        }
        assertTrue(plan.diagnosticComplete());
        assertEquals(10, profile.getAttemptHistory().stream().filter(Attempt::diagnostic).count());
        assertTrue(plan.diagnosticSummary().contains("ENCAPSULATION: 1 / 2"));
    }
    @Test
    void highConfidenceMistakesAreFirstAndReviewOrderUsesConfidence() {
        add("ENC-01", "A", Confidence.NOT_SURE, false);
        add("REF-01", "A", Confidence.VERY_SURE, false);
        var recommendations = plan.recommendations();
        assertEquals("REF-01", recommendations.get(0).question().getId());
        assertEquals(0, recommendations.get(0).priority());
        assertTrue(recommendations.get(0).reason().contains("High-confidence"));
        TutorEngine engine = new TutorEngine(bank, profile); engine.startReview();
        assertEquals("REF-01", engine.getCurrentQuestion().orElseThrow().getId());
        add("REF-01", "B", Confidence.VERY_SURE, false);
        assertEquals("ENC-01", plan.recommendations().get(0).question().getId());
    }
    @Test
    void hintedSuccessNeedsIndependentPracticeAndThenReleasesPriority() {
        add("ENC-01", "B", Confidence.VERY_SURE, true);
        assertEquals(2, plan.recommendations().get(0).priority());
        add("ENC-01", "B", Confidence.VERY_SURE, false);
        assertTrue(plan.recommendations().stream().noneMatch(r -> r.priority() < 4));
    }
    @Test
    void uncertainSuccessSelectsDifferentQuestionAndLaterConsolidationResolvesIt() {
        add("ENC-01", "B", Confidence.NOT_SURE, false);
        var first = plan.recommendations().get(0);
        assertEquals(3, first.priority());
        assertNotEquals("ENC-01", first.question().getId());
        assertEquals(Topic.ENCAPSULATION, first.question().getTopic());
        Question q = first.question(); add(q.getId(), q.getCorrectAnswer(), Confidence.SOMEWHAT_SURE, false);
        assertTrue(plan.recommendations().stream().noneMatch(r -> r.priority() == 3));
    }
    @Test
    void recommendationsAreBoundedUniqueAndFallbackExploresMultipleTopics() {
        var recommendations = plan.recommendations();
        assertEquals(10, recommendations.size());
        assertEquals(10, recommendations.stream().map(r -> r.question().getId()).distinct().count());
        assertEquals(5, recommendations.subList(0, 5).stream().map(r -> r.question().getTopic()).distinct().count());
        assertThrows(UnsupportedOperationException.class, recommendations::clear);
        assertTrue(new LearningPlan(new QuestionBank(List.of()), profile).recommendations().isEmpty());
    }
    @Test
    void recommendedRoundFreezesReasonsAndContainsNoDuplicates() {
        add("REF-01", "A", Confidence.VERY_SURE, false);
        TutorEngine engine = new TutorEngine(bank, profile); engine.startRecommended();
        assertEquals(10, engine.getRoundSize());
        assertEquals("REF-01", engine.getCurrentQuestion().orElseThrow().getId());
        assertTrue(engine.getRecommendationReason().contains("High-confidence"));
        var ids = new java.util.HashSet<String>();
        while (engine.getCurrentQuestion().isPresent()) {
            Question q = engine.getCurrentQuestion().orElseThrow(); assertTrue(ids.add(q.getId()));
            engine.submitAnswer(q.getCorrectAnswer(), Confidence.VERY_SURE); engine.nextQuestion();
        }
        assertEquals(10, ids.size());
    }

    @Test
    void weakTopicOrderPutsUnseenTopicsFirstThenLowerAccuracy() {
        StudentProfile profile = new StudentProfile();
        profile.recordAttempt(new Attempt("ENC-01", Topic.ENCAPSULATION, "B", true, Confidence.VERY_SURE));
        profile.recordAttempt(new Attempt("INH-01", Topic.INHERITANCE, "A", false, Confidence.VERY_SURE));
        List<Topic> order = new LearningPlan(QuestionBank.createDefault(), profile).weakTopicOrder();
        assertEquals(List.of(Topic.POLYMORPHISM, Topic.STATIC_INSTANCE, Topic.OBJECT_REFERENCES,
                Topic.INHERITANCE, Topic.ENCAPSULATION), order);
    }
}
