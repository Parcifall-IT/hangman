package academy.model;

import java.util.Objects;

public final class WordEntry {
    private final String word;
    private final String hint;
    private final String category;
    private final Difficulty difficulty;

    public WordEntry(String word, String hint, String category, Difficulty difficulty) {
        this.word = Objects.requireNonNull(word).trim();
        this.hint = hint == null ? "" : hint.trim();
        this.category = category == null ? "default" : category.trim();
        this.difficulty = Objects.requireNonNull(difficulty);
    }

    public String word() {
        return word;
    }

    public String hint() {
        return hint;
    }

    public String category() {
        return category;
    }

    public Difficulty difficulty() {
        return difficulty;
    }

    @Override
    public String toString() {
        return "WordEntry{" +
            "word='" + word + '\'' +
            ", hint='" + hint + '\'' +
            ", category='" + category + '\'' +
            ", difficulty=" + difficulty +
            '}';
    }
}
