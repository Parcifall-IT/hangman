package academy;

import java.util.Arrays;
import java.util.Objects;
import org.jetbrains.annotations.NotNull;

public record AppConfig(
    int fontSize,
    String[] words,
    String category,
    String difficulty,
    String dictPath,
    Long dictRandomSeed
) {
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        AppConfig appConfig = (AppConfig) o;
        return fontSize == appConfig.fontSize
            && Objects.deepEquals(words, appConfig.words)
            && Objects.equals(category, appConfig.category)
            && Objects.equals(difficulty, appConfig.difficulty)
            && Objects.equals(dictPath, appConfig.dictPath)
            && Objects.equals(dictRandomSeed, appConfig.dictRandomSeed);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fontSize, Arrays.hashCode(words), category, difficulty, dictPath, dictRandomSeed);
    }

    @Override
    @NotNull
    public String toString() {
        return "AppConfig{" +
            "fontSize=" + fontSize +
            ", words=" + (words == null ? "null" : Arrays.asList(words).toString()) +
            ", category=" + (category == null ? "null" : category) +
            ", difficulty=" + (difficulty == null ? "null" : difficulty) +
            ", dictPath=" + (dictPath == null ? "null" : dictPath) +
            ", dictRandomSeed=" + (dictRandomSeed == null ? "null" : dictRandomSeed) +
            '}';
    }
}
