package academy.ui;

import academy.model.Difficulty;
import academy.model.Part;
import java.io.PrintStream;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

public class ConsoleRenderer {
    private final PrintStream out;

    public ConsoleRenderer(PrintStream out) {
        this.out = Objects.requireNonNull(out);
    }

    public static ConsoleRenderer createDefault(PrintStream out) {
        return new ConsoleRenderer(out);
    }

    public void clear() {
        int fallbackBlankLines = 40;
        for (int i = 0; i < fallbackBlankLines; i++) {
            out.println();
        }
    }

    public void renderHeader(String title, String category, String difficulty, int wordLength, String instruction) {
        out.println(title);
        out.printf("Category: %s, Difficulty: %s%n", safe(category), safe(difficulty));
        out.printf("Word length: %d%n", wordLength);
        out.println(instruction);
        out.println();
    }

    public void renderState(String mask, int remainingAttempts, Collection<Character> guessedLetters, int hangmanStage) {
        renderHangmanByCount(hangmanStage);

        out.println();
        out.println("Word: " + safe(mask));
        out.printf("Remaining attempts: %d%n", remainingAttempts);

        if (guessedLetters != null && !guessedLetters.isEmpty()) {
            out.print("Guessed letters: ");
            boolean first = true;
            for (Character c : guessedLetters) {
                if (!first) out.print(", ");
                out.print(c);
                first = false;
            }
            out.println();
        }
        out.println();
    }

    public void renderHangmanByCount(int drawnPartsCount) {
        List<String> art = HangmanArt.generateByCount(drawnPartsCount);
        for (String line : art) out.println(line);
    }

    public void renderHangman(int stage, Difficulty difficulty) {
        if (difficulty == null) {
            renderHangmanByCount(Math.max(0, stage));
            return;
        }
        int perError = difficulty.partsPerError();
        boolean scaffoldPre = difficulty.scaffoldPreDrawn();
        int partsToDrawDuringGame = difficulty.partsToDraw();

        int scaffoldCount = scaffoldPre ? (Part.size - partsToDrawDuringGame) : 0;
        int drawn = scaffoldCount + Math.max(0, stage) * perError;
        if (drawn > Part.size) drawn = Part.size;

        renderHangmanByCount(drawn);
    }

    public void renderInfo(String msg) {
        out.println(msg);
    }

    public void renderError(String msg) {
        out.println(msg);
    }

    private static String safe(String s) {
        return s == null ? "(unknown)" : s;
    }
}
