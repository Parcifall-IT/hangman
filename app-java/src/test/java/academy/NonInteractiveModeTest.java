package academy;

import academy.engine.HangmanGame;
import academy.engine.NonInteractiveMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

public class NonInteractiveModeTest {

    private final PrintStream systemOut = System.out;
    private ByteArrayOutputStream testOut;

    @BeforeEach
    void setUpStreams() {
        testOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(testOut, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreStreams() throws IOException {
        System.setOut(systemOut);
        testOut.close();
    }

    @Test
    void when_exact_match_then_pos_is_returned() {
        HangmanGame game = new HangmanGame();
        NonInteractiveMode nonInteractive = new NonInteractiveMode(game);

        String out = nonInteractive.execute("окно", "окно");
        assertThat(out).isEqualTo("окно;POS");
    }

    @Test
    void when_partial_guess_then_mask_and_neg_are_returned() {
        HangmanGame game = new HangmanGame();
        NonInteractiveMode nonInteractive = new NonInteractiveMode(game);

        String out1 = nonInteractive.execute("волокно", "толокно");
        assertThat(out1).isEqualTo("*олокно;NEG");

        String out2 = nonInteractive.execute("волокно", "барахло");
        assertThat(out2).isEqualTo("*оло**о;NEG");
    }

    @Test
    void matching_is_case_insensitive() {
        HangmanGame game = new HangmanGame();
        NonInteractiveMode nonInteractive = new NonInteractiveMode(game);

        assertThat(nonInteractive.execute("ОкНо", "окно")).isEqualTo("ОкНо;POS");

        assertThat(nonInteractive.execute("волокно", "ТОЛОКНО")).isEqualTo("*олокно;NEG");
    }
}
