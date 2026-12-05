package tutormind.core;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import tutormind.model.Attempt;
import tutormind.model.StudentProfile;
import tutormind.storage.ProgressManager;

/** Saved baseline and file selection for a shared in-memory profile. */
public final class ProgressSession {
    private final StudentProfile profile;
    private final ProgressManager manager;
    private List<Attempt> saved = List.of();
    private Path currentFile;

    public ProgressSession(StudentProfile profile, ProgressManager manager) {
        this.profile = Objects.requireNonNull(profile, "profile");
        this.manager = Objects.requireNonNull(manager, "manager");
    }

    public boolean isDirty() { return !saved.equals(profile.getAttemptHistory()); }
    public Optional<Path> getCurrentFile() { return Optional.ofNullable(currentFile); }

    public void save(Path target) throws IOException {
        List<Attempt> snapshot = profile.getAttemptHistory();
        manager.save(target, snapshot);
        saved = snapshot;
        currentFile = target.toAbsolutePath();
    }

    public void clear(Path target) throws IOException {
        manager.save(target, List.of());
        profile.replaceAttempts(List.of());
        saved = List.of();
        currentFile = target.toAbsolutePath();
    }

    public void load(Path source) throws IOException {
        List<Attempt> loaded = manager.load(source);
        profile.replaceAttempts(loaded);
        saved = loaded;
        currentFile = source.toAbsolutePath();
    }
}
