package tutormind.storage;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import tutormind.core.QuestionBank;
import tutormind.model.*;

/** Versioned plain-text attempt history. No Java object deserialization. */
public final class ProgressManager implements ProgressRepository {
    public static final int MAX_ATTEMPTS = 10_000;
    public static final int MAX_BYTES = 1_048_576;
    private static final String HEADER = "TUTORMIND\t2";
    private final QuestionBank bank;

    public ProgressManager(QuestionBank bank) {
        this.bank = Objects.requireNonNull(bank, "bank");
    }

    @Override
    public void save(Path target, List<Attempt> history) throws IOException {
        List<Attempt> snapshot = List.copyOf(history);
        if (snapshot.size() > MAX_ATTEMPTS) throw new IOException("Too many attempts (maximum 10000)");
        StringBuilder text = new StringBuilder(HEADER).append('\n');
        validateDiagnostics(snapshot);
        for (Attempt attempt : snapshot) {
            validate(attempt);
            text.append(attempt.questionId()).append('\t').append(attempt.topic()).append('\t')
                    .append(attempt.answer()).append('\t').append(attempt.correct()).append('\t')
                    .append(attempt.confidence()).append('\t').append(attempt.usedHint()).append('\t')
                    .append(attempt.reviewMode()).append('\t').append(attempt.diagnostic()).append('\n');
        }
        text.append("END\t").append(snapshot.size()).append('\n');
        byte[] bytes = text.toString().getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_BYTES) throw new IOException("Progress file exceeds 1 MiB");
        Path absolute = target.toAbsolutePath();
        Path temporary = Files.createTempFile(absolute.getParent(), ".tutormind-", ".tmp");
        try {
            Files.write(temporary, bytes);
            // Fail rather than silently fall back to a non-atomic replacement.
            Files.move(temporary, absolute, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    @Override
    public List<Attempt> load(Path source) throws IOException {
        byte[] bytes;
        try (var input = Files.newInputStream(source)) {
            bytes = input.readNBytes(MAX_BYTES + 1);
        }
        if (bytes.length > MAX_BYTES) throw new IOException("Progress file exceeds 1 MiB");
        String text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        List<String> lines = text.lines().toList();
        if (lines.size() < 2 || !(HEADER.equals(lines.get(0)) || "TUTORMIND\t1".equals(lines.get(0)))) {
            throw new IOException("Unsupported or invalid TutorMind file header");
        }
        boolean version2 = HEADER.equals(lines.get(0));
        int count = lines.size() - 2;
        if (count > MAX_ATTEMPTS) throw new IOException("Too many attempts (maximum 10000)");
        if (!lines.get(lines.size() - 1).equals("END\t" + count)) {
            throw new IOException("Missing or inconsistent end marker; file may be incomplete");
        }
        List<Attempt> attempts = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            String[] fields = lines.get(i).split("\t", -1);
            if (fields.length != (version2 ? 8 : 7)) throw new IOException("Invalid field count at line " + (i + 1));
            try {
                Attempt attempt = new Attempt(fields[0], Topic.valueOf(fields[1]), fields[2],
                        parseBoolean(fields[3]), Confidence.valueOf(fields[4]),
                        parseBoolean(fields[5]), parseBoolean(fields[6]), version2 && parseBoolean(fields[7]));
                validate(attempt);
                attempts.add(attempt);
            } catch (IllegalArgumentException exception) {
                throw new IOException("Invalid attempt at line " + (i + 1) + ": " + exception.getMessage(), exception);
            }
        }
        validateDiagnostics(attempts);
        return List.copyOf(attempts);
    }

    private void validateDiagnostics(List<Attempt> history) throws IOException {
        var ids = new java.util.HashSet<String>();
        var allowed = new java.util.HashSet<String>();
        for (Question q : bank.getDiagnosticSet()) allowed.add(q.getId());
        for (Attempt attempt : history) if (attempt.diagnostic()) {
            if (!allowed.contains(attempt.questionId()) || !ids.add(attempt.questionId())) {
                throw new IOException("Invalid or duplicate diagnostic question: " + attempt.questionId());
            }
        }
    }

    private static boolean parseBoolean(String value) {
        if (!value.equals("true") && !value.equals("false")) {
            throw new IllegalArgumentException("Boolean fields must be true or false");
        }
        return Boolean.parseBoolean(value);
    }

    private void validate(Attempt attempt) throws IOException {
        Question question = bank.getById(attempt.questionId()).orElseThrow(
                () -> new IOException("Unknown question ID: " + attempt.questionId()));
        if (attempt.questionId().contains("\t") || attempt.questionId().contains("\n")
                || attempt.questionId().contains("\r") || attempt.topic() != question.getTopic()
                || !question.isValidAnswer(attempt.answer())
                || !attempt.answer().equals(attempt.answer().strip())
                || attempt.correct() != question.checkAnswer(attempt.answer())) {
            throw new IOException("Attempt does not match current question bank: " + attempt.questionId());
        }
    }
}
