package academy.data;

import academy.model.Difficulty;
import academy.model.WordEntry;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class Dictionary {
    private final List<WordEntry> entries;
    private final Random random;

    public Dictionary() {
        this.entries = new ArrayList<>();
        this.random = new Random();
    }

    public Dictionary(String classpathResource) throws IOException {
        this(classpathResource, new Random());
    }

    public Dictionary(String classpathResource, Random random) throws IOException {
        this.random = Objects.requireNonNull(random);
        try (InputStream in = Dictionary.class.getResourceAsStream(classpathResource)) {
            if (in == null) throw new IOException("Resource not found: " + classpathResource);
            this.entries = loadFromStream(in);
        }
    }

    public Dictionary(Path csvPath, Random random) throws IOException {
        this.random = Objects.requireNonNull(random);
        try (InputStream in = Files.newInputStream(csvPath)) {
            this.entries = loadFromStream(in);
        }
    }

    private List<WordEntry> loadFromStream(InputStream in) throws IOException {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            List<String> lines = br.lines()
                .map(String::trim)
                .filter(l -> !l.isEmpty())
                .toList();
            if (lines.isEmpty()) return Collections.emptyList();

            int start = 0;
            String first = lines.getFirst().toLowerCase(Locale.ROOT);
            if (first.contains("word") || first.contains("hint") || first.contains("category")) {
                start = 1;
            }

            List<WordEntry> result = new ArrayList<>();
            for (int i = start; i < lines.size(); i++) {
                String line = lines.get(i);
                String[] parts = line.split(";", -1);

                String word = parts.length > 0 ? parts[0].trim() : "";

                if (word.isEmpty()) continue;

                String hint = parts.length > 1 ? parts[1].trim() : "";
                String category = parts.length > 2 ? parts[2].trim() : "default";
                String difficulty = parts.length > 3 ? parts[3].trim() : "";

                WordEntry e = new WordEntry(word, hint, category, Difficulty.from(difficulty));
                result.add(e);
            }

            return Collections.unmodifiableList(result);
        }
    }

    public Set<String> categories() {
        return entries.stream()
            .map(WordEntry::category)
            .collect(Collectors.toCollection(TreeSet::new));
    }

    public Set<Difficulty> difficulties() {
        return entries.stream()
            .map(WordEntry::difficulty)
            .collect(Collectors.toCollection(() -> EnumSet.noneOf(Difficulty.class)));
    }

    public Optional<WordEntry> randomEntry(Optional<String> categoryOpt, Optional<Difficulty> difficultyOpt) {
        List<WordEntry> filtered = entries.stream()
            .filter(e -> categoryOpt.map(c -> e.category().equalsIgnoreCase(c)).orElse(true))
            .filter(e -> difficultyOpt.map(d -> e.difficulty() == d).orElse(true))
            .toList();
        if (filtered.isEmpty()) return Optional.empty();
        return Optional.of(filtered.get(random.nextInt(filtered.size())));
    }

    public Optional<String> randomCategory() {
        List<String> list = new ArrayList<>(categories());
        if (list.isEmpty()) return Optional.empty();
        return Optional.of(list.get(random.nextInt(list.size())));
    }

    public Optional<Difficulty> randomDifficulty() {
        List<Difficulty> list = new ArrayList<>(difficulties());
        if (list.isEmpty()) return Optional.empty();
        return Optional.of(list.get(random.nextInt(list.size())));
    }

    public int size() {
        return entries.size();
    }
}
