package academy;

import academy.ui.ConsoleRenderer;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ConsoleRendererTest {

    @Test
    void renderHeaderAndState_containsExpectedLines_and_safeHandlesNulls() {
        ByteArrayOutputStream bout = new ByteArrayOutputStream();
        ConsoleRenderer renderer = new ConsoleRenderer(new PrintStream(bout, true, StandardCharsets.UTF_8));

        renderer.clear();
        renderer.renderHeader("Title", null, null, 5, "Instructions here");

        renderer.renderState("к****", 4, List.of('к', 'а'), 2);

        String out = bout.toString(StandardCharsets.UTF_8);

        assertThat(out).contains("Title");
        assertThat(out).contains("Category: (unknown), Difficulty: (unknown)");
        assertThat(out).contains("Word length: 5");
        assertThat(out).contains("Instructions here");

        assertThat(out).contains("Word: к****");
        assertThat(out).contains("Remaining attempts: 4");
        assertThat(out).contains("Guessed letters: к, а");
    }

    @Test
    void clear_printsManyBlankLines() {
        ByteArrayOutputStream bout = new ByteArrayOutputStream();
        ConsoleRenderer renderer = new ConsoleRenderer(new PrintStream(bout, true, StandardCharsets.UTF_8));

        renderer.clear();
        String out = bout.toString(StandardCharsets.UTF_8);

        long newlineCount = out.chars().filter(ch -> ch == '\n').count();
        assertThat(newlineCount).isGreaterThanOrEqualTo(40);
    }

    @Test
    void renderInfoAndError_printsMessages() {
        ByteArrayOutputStream bout = new ByteArrayOutputStream();
        ConsoleRenderer renderer = new ConsoleRenderer(new PrintStream(bout, true, StandardCharsets.UTF_8));

        renderer.renderInfo("some info");
        renderer.renderError("some error");

        String out = bout.toString(StandardCharsets.UTF_8);
        assertThat(out).contains("some info");
        assertThat(out).contains("some error");
    }

    @Test
    void renderState_withNullOrEmptyGuessedLetters_doesNotPrintGuessedLine_and_handlesNullMask() {
        ByteArrayOutputStream bout = new ByteArrayOutputStream();
        ConsoleRenderer renderer = new ConsoleRenderer(new PrintStream(bout, true, StandardCharsets.UTF_8));

        renderer.renderState(null, 2, null, 0);
        String out1 = bout.toString(StandardCharsets.UTF_8);
        assertThat(out1).contains("Word: (unknown)");
        assertThat(out1).contains("Remaining attempts: 2");
        assertThat(out1).doesNotContain("Guessed letters:");

        bout.reset();
        renderer.renderState("*****", 1, List.of(), 0);
        String out2 = bout.toString(StandardCharsets.UTF_8);
        assertThat(out2).contains("Word: *****");
        assertThat(out2).contains("Remaining attempts: 1");
        assertThat(out2).doesNotContain("Guessed letters:");
    }
}
