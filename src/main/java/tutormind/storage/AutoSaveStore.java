package tutormind.storage;

import java.io.IOException;
import java.nio.channels.*;
import java.nio.file.*;
import tutormind.core.ProgressSession;
import tutormind.model.StudentProfile;

/** One fixed local file, protected against two running writers. */
public final class AutoSaveStore implements AutoCloseable {
    private final Path file;
    private final ProgressSession session;
    private FileChannel channel;
    private FileLock lock;
    private boolean recoveryRequired;

    public AutoSaveStore(Path file, StudentProfile profile, ProgressManager manager) {
        this.file = file.toAbsolutePath();
        this.session = new ProgressSession(profile, manager);
    }

    public static Path defaultPath() {
        String override = System.getProperty("tutormind.dataDir");
        return (override == null ? Path.of(System.getProperty("user.home"), "Documents", "TutorMind")
                : Path.of(override)).resolve("progress.tutormind");
    }

    public void open() throws IOException {
        if (channel != null) throw new IOException("Storage is already open");
        Files.createDirectories(file.getParent());
        channel = FileChannel.open(file.resolveSibling("progress.lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        try {
            lock = channel.tryLock();
            if (lock == null) throw new IOException("TutorMind is already using this progress folder. Close the other instance first.");
        } catch (IOException | OverlappingFileLockException exception) {
            channel.close(); channel = null;
            throw new IOException("Cannot open progress folder; another TutorMind instance may be running.", exception);
        }
        if (Files.exists(file)) {
            try { session.load(file); }
            catch (IOException exception) { recoveryRequired = true; throw exception; }
        }
    }

    public boolean canReset() { return lock != null && lock.isValid(); }
    public boolean isDirty() { return session.isDirty(); }
    public Path getFile() { return file; }

    public void save() throws IOException {
        if (!canReset() || recoveryRequired) throw new IOException("Progress storage is unavailable; the existing file was not overwritten.");
        session.save(file);
    }

    /** Write the empty snapshot first; a failed reset must preserve current memory. */
    public void clear() throws IOException {
        if (!canReset()) throw new IOException("Progress storage is not available");
        session.clear(file);
        recoveryRequired = false;
    }

    @Override public void close() throws IOException {
        if (lock != null && lock.isValid()) lock.release();
        if (channel != null) channel.close();
    }
}
