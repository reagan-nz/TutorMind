package tutormind.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import tutormind.core.QuestionBank;
import tutormind.model.*;
import static org.junit.jupiter.api.Assertions.*;

class ProgressManagerTest {
    @TempDir Path directory;
    private final ProgressManager manager = new ProgressManager(QuestionBank.createDefault());
    private final Attempt valid = new Attempt("ENC-01", Topic.ENCAPSULATION, "B", true,
            Confidence.NOT_SURE, true, true);
    private static final String ROW = "ENC-01\tENCAPSULATION\tB\ttrue\tNOT_SURE\ttrue\ttrue";

    @Test
    void roundTripsEveryFlagAndPreservesChronologicalDuplicates() throws Exception {
        List<Attempt> history = List.of(valid,
                new Attempt("ENC-01", Topic.ENCAPSULATION, "A", false, Confidence.VERY_SURE),
                new Attempt("REF-02", Topic.OBJECT_REFERENCES, "false", false, Confidence.SOMEWHAT_SURE, false, true));
        Path file = directory.resolve("history.tutormind");
        manager.save(file, history);
        assertEquals(history, manager.load(file));
        assertThrows(UnsupportedOperationException.class, () -> manager.load(file).clear());
        try (var files = Files.list(directory)) { assertEquals(1, files.count()); }
    }

    @Test
    void emptyHistoryIsAValidFileAndCanReplaceAnExistingFile() throws Exception {
        Path file = directory.resolve("history.tutormind");
        manager.save(file, List.of(valid));
        manager.save(file, List.of());
        assertEquals("TUTORMIND\t2\nEND\t0\n", Files.readString(file));
        assertTrue(manager.load(file).isEmpty());
    }

    static Stream<String> malformedFiles() {
        String full = "TUTORMIND\t1\n" + ROW + "\nEND\t1\n";
        return Stream.of("", "TUTORMIND\t99\nEND\t0\n", "TUTORMIND\t1\n" + ROW,
                full.replace("END\t1", "END\t2"), full + "extra\n",
                full.replace("ENC-01", "UNKNOWN"), full.replace("ENCAPSULATION", "INHERITANCE"),
                full.replace("ENCAPSULATION", "INVALID_TOPIC"), full.replace("NOT_SURE", "INVALID_CONFIDENCE"),
                full.replace("B\ttrue", "Z\ttrue"), full.replace("B\ttrue", "A\ttrue"),
                full.replace("B\ttrue", "B\tfalse"), full.replace("NOT_SURE\ttrue", "NOT_SURE\tYES"),
                full.replace("B\ttrue", "B\tTRUE"), full.replace("NOT_SURE\ttrue\ttrue", "NOT_SURE\ttrue"),
                full.replace("B\ttrue", " B \ttrue"), full.replace("ENC-01", ""),
                full.replace(ROW, ROW + "\textra"), full + "\n");
    }

    @ParameterizedTest
    @MethodSource("malformedFiles")
    void rejectsMalformedOrIncompatibleFiles(String text) throws Exception {
        Path file = directory.resolve("bad.tutormind");
        Files.writeString(file, text);
        assertThrows(IOException.class, () -> manager.load(file));
    }

    @Test
    void rejectsInvalidUtf8AndOversizeFiles() throws Exception {
        Path file = directory.resolve("bad.tutormind");
        Files.write(file, new byte[]{(byte) 0xc3, (byte) 0x28});
        assertThrows(IOException.class, () -> manager.load(file));
        Files.write(file, new byte[ProgressManager.MAX_BYTES + 1]);
        assertThrows(IOException.class, () -> manager.load(file));
    }

    @Test
    void enforcesAttemptLimitInBothDirections() throws Exception {
        Path file = directory.resolve("history.tutormind");
        manager.save(file, Collections.nCopies(ProgressManager.MAX_ATTEMPTS, valid));
        assertEquals(ProgressManager.MAX_ATTEMPTS, manager.load(file).size());
        byte[] before = Files.readAllBytes(file);
        assertThrows(IOException.class,
                () -> manager.save(file, Collections.nCopies(ProgressManager.MAX_ATTEMPTS + 1, valid)));
        assertArrayEquals(before, Files.readAllBytes(file));
        Files.writeString(file, "TUTORMIND\t1\n" + (ROW + "\n").repeat(ProgressManager.MAX_ATTEMPTS + 1)
                + "END\t10001\n");
        assertThrows(IOException.class, () -> manager.load(file));
    }

    @Test
    void invalidSaveKeepsPreviousFileIntact() throws Exception {
        Path file = directory.resolve("good.tutormind");
        manager.save(file, List.of(valid));
        byte[] before = Files.readAllBytes(file);
        Attempt wrong = new Attempt("ENC-01", Topic.ENCAPSULATION, "A", true, Confidence.NOT_SURE);
        assertThrows(IOException.class, () -> manager.save(file, List.of(wrong)));
        assertArrayEquals(before, Files.readAllBytes(file));
    }

    @Test
    void ioFailuresCleanTemporaryFilesAndPreserveOtherFiles() throws Exception {
        Path targetDirectory = Files.createDirectory(directory.resolve("existing-directory"));
        Path sentinel = targetDirectory.resolve("keep.txt");
        Files.writeString(sentinel, "keep");
        assertThrows(IOException.class, () -> manager.save(targetDirectory, List.of(valid)));
        assertEquals("keep", Files.readString(sentinel));
        try (var files = Files.list(directory)) {
            assertTrue(files.noneMatch(p -> p.getFileName().toString().startsWith(".tutormind-")));
        }
        assertThrows(IOException.class, () -> manager.load(directory.resolve("missing")));
        assertThrows(IOException.class, () -> manager.save(directory.resolve("missing-parent/file"), List.of(valid)));
    }

    @Test
    void supportsPlatformLineEndings() throws Exception {
        Path file = directory.resolve("windows.tutormind");
        Files.writeString(file, "TUTORMIND\t1\r\n" + ROW + "\r\nEND\t1\r\n");
        assertEquals(List.of(valid), manager.load(file));
    }
}
