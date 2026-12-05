package tutormind.storage;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tutormind.core.*;
import tutormind.model.*;
import static org.junit.jupiter.api.Assertions.*;

class AutoSaveStoreTest {
    @TempDir Path directory;
    private final QuestionBank bank = QuestionBank.createDefault();
    private AutoSaveStore store(Path file, StudentProfile profile) {
        return new AutoSaveStore(file, profile, new ProgressManager(bank));
    }
    @Test
    void autosavesResumesDiagnosticAndClearsBothDiskAndMemory() throws Exception {
        Path file = directory.resolve("nested/progress.tutormind");
        StudentProfile profile = new StudentProfile();
        try (var store = store(file, profile)) {
            store.open(); TutorEngine engine = new TutorEngine(bank, profile); engine.startDiagnostic();
            engine.submitAnswer("A", Confidence.VERY_SURE); assertTrue(store.isDirty());
            store.save(); assertFalse(store.isDirty());
        }
        StudentProfile reopened = new StudentProfile();
        try (var store = store(file, reopened)) {
            store.open(); assertEquals(profile.getAttemptHistory(), reopened.getAttemptHistory());
            assertEquals(9, new LearningPlan(bank, reopened).remainingDiagnostic().size());
            assertEquals(List.of("ENC-01"), reopened.getReviewQuestionIds());
            store.clear(); assertTrue(reopened.getAttemptHistory().isEmpty()); assertFalse(store.isDirty());
            assertEquals(10, new LearningPlan(bank, reopened).remainingDiagnostic().size());
        }
        assertTrue(new ProgressManager(bank).load(file).isEmpty());
    }
    @Test
    void secondWriterIsRejectedAndLockReleasesOnClose() throws Exception {
        Path file = directory.resolve("progress.tutormind");
        try (var first = store(file, new StudentProfile()); var second = store(file, new StudentProfile())) {
            first.open(); assertThrows(IOException.class, second::open);
            assertFalse(second.canReset()); assertTrue(first.canReset());
            first.save();
        }
        try (var next = store(file, new StudentProfile())) { next.open(); assertTrue(next.canReset()); }
    }
    @Test
    void corruptStartupNeverOverwritesWithoutExplicitReset() throws Exception {
        Path file = directory.resolve("progress.tutormind"); Files.writeString(file, "corrupt");
        try (var store = store(file, new StudentProfile())) {
            assertThrows(IOException.class, store::open);
            assertTrue(store.canReset()); assertThrows(IOException.class, store::save);
            assertEquals("corrupt", Files.readString(file));
            store.clear(); store.save();
        }
        assertTrue(new ProgressManager(bank).load(file).isEmpty());
    }
    @Test
    void failedAutosaveAndFailedClearKeepUnsavedMemory() throws Exception {
        Path file = directory.resolve("progress.tutormind"); StudentProfile profile = new StudentProfile();
        try (var store = store(file, profile)) {
            store.open();
            new TutorEngine(bank, profile).submitAnswer("B", Confidence.VERY_SURE);
            Files.createDirectory(file); Files.writeString(file.resolve("block"), "keep");
            assertThrows(IOException.class, store::save); assertTrue(store.isDirty());
            assertThrows(IOException.class, store::clear);
            assertEquals(1, profile.getAttemptHistory().size()); assertTrue(store.isDirty());
            Files.delete(file.resolve("block")); Files.delete(file);
            store.save(); assertFalse(store.isDirty());
        }
        assertEquals(1, new ProgressManager(bank).load(file).size());
    }
    @Test
    void v1HistoryLoadsWithoutPretendingDiagnosticWasCompleted() throws Exception {
        Path file = directory.resolve("progress.tutormind");
        Files.writeString(file, "TUTORMIND\t1\nENC-01\tENCAPSULATION\tB\ttrue\tVERY_SURE\tfalse\tfalse\nEND\t1\n");
        StudentProfile profile = new StudentProfile();
        try (var store = store(file, profile)) {
            store.open(); assertEquals(1, profile.getAttemptHistory().size());
            assertFalse(profile.getAttemptHistory().get(0).diagnostic());
            assertFalse(new LearningPlan(bank, profile).diagnosticComplete());
            store.save(); assertTrue(Files.readString(file).startsWith("TUTORMIND\t2\n"));
        }
    }
    @Test
    void duplicateOrInvalidDiagnosticRowsAreRejected() throws Exception {
        Path file = directory.resolve("bad.tutormind"); ProgressManager manager = new ProgressManager(bank);
        String row = "ENC-01\tENCAPSULATION\tB\ttrue\tVERY_SURE\tfalse\tfalse\ttrue\n";
        Files.writeString(file, "TUTORMIND\t2\n" + row + row + "END\t2\n");
        assertThrows(IOException.class, () -> manager.load(file));
        Files.writeString(file, "TUTORMIND\t2\n" + row.replace("ENC-01", "ENC-03") + "END\t1\n");
        assertThrows(IOException.class, () -> manager.load(file));
        Files.writeString(file, "TUTORMIND\t2\n" + row.replace("false\tfalse\ttrue", "true\tfalse\ttrue") + "END\t1\n");
        assertThrows(IOException.class, () -> manager.load(file));
        assertThrows(IllegalArgumentException.class, () -> new Attempt("ENC-01", Topic.ENCAPSULATION,
                "B", true, Confidence.VERY_SURE, true, false, true));
    }
}
