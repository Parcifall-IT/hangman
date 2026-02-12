package academy;

import academy.data.Dictionary;
import academy.model.Difficulty;
import academy.model.WordEntry;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

public class DictionaryTest {

    private static final String CSV_CONTENT = String.join("\n",
        "word;hint;category;difficulty",
        "окно;проём в стене;дом;EASY",
        "стул;мебель для сидения;дом;EASY",
        "волокно;тонкое волокнистое тело;наука;MEDIUM",
        "магнит;вещь притягивающая металл;наука;MEDIUM"
    );

    @Test
    void loadsCsv_and_reportsSizeAndCategories() throws IOException {
        Path tmp = Files.createTempFile("words", ".csv");
        Files.writeString(tmp, CSV_CONTENT, StandardCharsets.UTF_8);

        Dictionary dict = new Dictionary(tmp, new Random(0));
        assertThat(dict.size()).isEqualTo(4);

        assertThat(dict.categories()).contains("дом", "наука");
        assertThat(dict.difficulties()).contains(Difficulty.EASY, Difficulty.MEDIUM);
    }

    @Test
    void randomEntry_filtersByCategoryAndDifficulty() throws IOException {
        Path tmp = Files.createTempFile("words2", ".csv");
        Files.writeString(tmp, CSV_CONTENT, StandardCharsets.UTF_8);

        Dictionary dict = new Dictionary(tmp, new Random(12345));

        Optional<WordEntry> e1 = dict.randomEntry(Optional.of("дом"), Optional.of(Difficulty.EASY));
        assertThat(e1).isPresent();
        assertThat(e1.get().category()).isEqualToIgnoringCase("дом");
        assertThat(e1.get().difficulty()).isEqualTo(Difficulty.EASY);

        Optional<WordEntry> e2 = dict.randomEntry(Optional.of("наука"), Optional.of(Difficulty.MEDIUM));
        assertThat(e2).isPresent();
        assertThat(e2.get().category()).isEqualToIgnoringCase("наука");
        assertThat(e2.get().difficulty()).isEqualTo(Difficulty.MEDIUM);
    }
}
