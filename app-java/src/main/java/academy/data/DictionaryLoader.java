package academy.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Random;

public final class DictionaryLoader {
    private DictionaryLoader() {}

    public static Dictionary load(String path, Random random) throws IOException {
        Objects.requireNonNull(path, "path must be non-null");
        Random rnd = random == null ? new Random() : random;

        if (path.startsWith("/")) {
            return new Dictionary(path, rnd);
        } else {
            Path p = Path.of(path);
            if (!Files.exists(p)) throw new IOException("File not found: " + p.toAbsolutePath());
            return new Dictionary(p, rnd);
        }
    }
}
