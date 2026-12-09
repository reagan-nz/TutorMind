package tutormind.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tutormind.model.*;
import tutormind.core.QuestionBank;
import tutormind.core.TutorEngine;
import static org.junit.jupiter.api.Assertions.*;

class ProgressSessionTest {
    @TempDir Path directory;
    private final QuestionBank bank = QuestionBank.createDefault();
    private final StudentProfile profile = new StudentProfile();
    private final ProgressSession session = new ProgressSession(profile, new ProgressManager(bank));

    @Test
    void engineFileAndProfileRoundTripRetainsReviewHintAndWeakTopicBehavior() throws Exception {
        TutorEngine engine = new TutorEngine(bank, profile);
        assertFalse(session.isDirty());
        engine.submitAnswer("A", Confidence.VERY_SURE);
        engine.startReview();
        engine.showHint();
        engine.submitAnswer("B", Confidence.NOT_SURE);
        assertTrue(session.isDirty());
        Path file = directory.resolve("saved.tutormind");
        session.save(file);
        assertFalse(session.isDirty());
        engine.startReview();
        engine.submitAnswer("B", Confidence.NOT_SURE);
        assertTrue(profile.getReviewQuestionIds().isEmpty());
        assertTrue(session.isDirty());
        session.load(file);
        assertFalse(session.isDirty());
        assertEquals(file.toAbsolutePath(), session.getCurrentFile().orElseThrow());
        assertEquals(new TopicProgress(2, 1, 1), profile.getOverallProgress());
        assertEquals(List.of("ENC-01"), profile.getReviewQuestionIds());
        assertTrue(profile.getAttemptHistory().get(1).usedHint());
        assertTrue(profile.getAttemptHistory().get(1).reviewMode());
        engine.startWeakTopics();
        assertEquals("INH-01", engine.getCurrentQuestion().orElseThrow().getId());
        engine.startReview();
        assertFalse(engine.isSubmitted());
        assertFalse(engine.submitAnswer("B", Confidence.NOT_SURE).usedHint());
        assertTrue(profile.getReviewQuestionIds().isEmpty());
        StudentProfile reopened = new StudentProfile();
        ProgressSession fresh = new ProgressSession(reopened, new ProgressManager(bank));
        fresh.load(file);
        assertEquals(profile.getAttemptHistory().subList(0, 2), reopened.getAttemptHistory());
        assertEquals(new TopicProgress(2, 1, 1), reopened.getOverallProgress());
    }

    @Test
    void badLoadPreservesCurrentHistoryBaselineAndFileSelection() throws Exception {
        TutorEngine engine = new TutorEngine(bank, profile);
        engine.submitAnswer("B", Confidence.NOT_SURE);
        Path good = directory.resolve("good.tutormind");
        session.save(good);
        engine.nextQuestion();
        engine.showHint();
        engine.submitAnswer("false", Confidence.VERY_SURE);
        var history = profile.getAttemptHistory();
        Path bad = directory.resolve("bad.tutormind");
        Files.writeString(bad, "TUTORMIND\t1\nENC-01\tENCAPSULATION\tB\ttrue\tNOT_SURE\tfalse\tfalse\nBAD");
        assertThrows(IOException.class, () -> session.load(bad));
        assertEquals(history, profile.getAttemptHistory());
        assertTrue(engine.isSubmitted());
        assertTrue(session.isDirty());
        assertEquals(good.toAbsolutePath(), session.getCurrentFile().orElseThrow());
        assertThrows(IOException.class, () -> session.save(directory.resolve("missing/file")));
        assertTrue(session.isDirty());
        assertEquals(good.toAbsolutePath(), session.getCurrentFile().orElseThrow());
        session.load(good);
        assertFalse(session.isDirty());
        assertEquals(1, profile.getAttemptHistory().size());
    }

    @Test
    void validEmptyLoadReplacesHistoryAndResetsBaseline() throws Exception {
        profile.recordAttempt(new Attempt("ENC-01", Topic.ENCAPSULATION, "A", false, Confidence.NOT_SURE));
        Path empty = directory.resolve("empty.tutormind");
        new ProgressManager(bank).save(empty, List.of());
        session.load(empty);
        assertTrue(profile.getAttemptHistory().isEmpty());
        assertTrue(profile.getReviewQuestionIds().isEmpty());
        assertFalse(session.isDirty());
    }

    @Test
    void sessionWorksWithAnyRepositoryImplementation() throws Exception {
        java.util.Map<Path, List<Attempt>> memory = new java.util.HashMap<>();
        ProgressRepository inMemory = new ProgressRepository() {
            @Override public void save(Path target, List<Attempt> history) { memory.put(target, List.copyOf(history)); }
            @Override public List<Attempt> load(Path source) { return memory.getOrDefault(source, List.of()); }
        };
        StudentProfile local = new StudentProfile();
        ProgressSession memorySession = new ProgressSession(local, inMemory);
        local.recordAttempt(new Attempt("ENC-01", Topic.ENCAPSULATION, "B", true, Confidence.NOT_SURE));
        assertTrue(memorySession.isDirty());
        memorySession.save(directory.resolve("x"));
        assertFalse(memorySession.isDirty());
        assertEquals(1, memory.get(directory.resolve("x")).size());
        assertTrue(new ProgressManager(QuestionBank.createDefault()) instanceof ProgressRepository);
    }
}
