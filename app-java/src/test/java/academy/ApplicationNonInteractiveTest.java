package academy;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

import java.io.*;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

public class ApplicationNonInteractiveTest {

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
    void application_prints_single_line_for_non_interactive_mode() {
        CommandLine cmd = new CommandLine(new Application());

        int exitCode = cmd.execute("волокно", "толокно");
        String output = testOut.toString(StandardCharsets.UTF_8).trim();

        assertThat(output).isEqualTo("*олокно;NEG");
        assertThat(exitCode).isGreaterThanOrEqualTo(0);
    }

    @Test
    void application_case_insensitive_non_interactive() {
        CommandLine cmd = new CommandLine(new Application());

        int exitCode = cmd.execute("ОкНо", "оКнО");
        String output = testOut.toString(StandardCharsets.UTF_8).trim();

        assertThat(output).contains("ОкНо;POS");
        assertThat(exitCode).isGreaterThanOrEqualTo(0);
    }
}
