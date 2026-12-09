package tutormind.storage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import tutormind.model.Attempt;

/** Storage abstraction: higher-level classes depend on this interface, not on a file format. */
public interface ProgressRepository {
    void save(Path target, List<Attempt> history) throws IOException;

    List<Attempt> load(Path source) throws IOException;
}
