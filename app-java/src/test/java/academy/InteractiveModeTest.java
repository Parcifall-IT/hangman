package academy;

import academy.data.Dictionary;
import academy.engine.HangmanGame;
import academy.engine.InteractiveMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;

public class InteractiveModeTest {

    private final InputStream systemIn = System.in;
    private final PrintStream systemOut = System.out;
    private ByteArrayOutputStream testOut;

    @BeforeEach
    void setUpStreams() {
        testOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(testOut, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreStreams() throws IOException {
        System.setIn(systemIn);
        System.setOut(systemOut);
        testOut.close();
    }

    @Test
    void fullGame_winByLetters_shouldCongratulate() throws Exception {
        String csv = String.join("\n",
            "word;hint;category;difficulty",
            "окно;проём в стене;дом;EASY"
        );
        Path tmp = Files.createTempFile("words-test", ".csv");
        Files.writeString(tmp, csv, StandardCharsets.UTF_8);

        String userInput = String.join(System.lineSeparator(), "о", "к", "н", "о");
        ByteArrayInputStream in = new ByteArrayInputStream(userInput.getBytes(StandardCharsets.UTF_8));
        System.setIn(in);

        Dictionary dict = new Dictionary(tmp, new Random(0));
        HangmanGame game = new HangmanGame();

        InteractiveMode interactive = new InteractiveMode(game, dict, "дом", "EASY");
        interactive.start();

        String output = testOut.toString(StandardCharsets.UTF_8);
        assertThat(output).contains("Congratulations");
        assertThat(output).contains("окно");
        assertThat(game.getMask()).isEqualTo("окно");

        Files.deleteIfExists(tmp);
    }

    @Test
    void entering_more_than_one_character_prompts_reentry_and_doesNotChangeState() throws Exception {
        String csv = String.join("\n",
            "word;hint;category;difficulty",
            "окно;проём в стене;дом;EASY"
        );
        Path tmp = Files.createTempFile("words-test-2", ".csv");
        Files.writeString(tmp, csv, StandardCharsets.UTF_8);

        String userInput = String.join(System.lineSeparator(), "ab", "о", "quit");
        ByteArrayInputStream in = new ByteArrayInputStream(userInput.getBytes(StandardCharsets.UTF_8));
        System.setIn(in);

        Dictionary dict = new Dictionary(tmp, new Random(0));
        HangmanGame game = new HangmanGame();

        InteractiveMode interactive = new InteractiveMode(game, dict, "дом", "EASY");
        interactive.start();

        String output = testOut.toString(StandardCharsets.UTF_8);
        assertThat(output).contains("Please enter only one letter at a time");
        assertThat(game.getMask()).contains("о");

        Files.deleteIfExists(tmp);
    }
}
