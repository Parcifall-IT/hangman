package academy.engine;

import academy.ui.ConsoleRenderer;
import academy.data.Dictionary;
import academy.model.Difficulty;
import academy.model.GameResult;
import academy.model.WordEntry;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Scanner;
import java.util.function.Function;
import java.util.function.Supplier;

public class InteractiveMode {
    private final HangmanGame game;
    private final Dictionary dict;
    private final String providedCategory;
    private final String providedDifficulty;
    private final Scanner scanner;
    private final Random random;
    private final ConsoleRenderer renderer;

    public InteractiveMode(HangmanGame game, Dictionary dict, String providedCategory, String providedDifficulty) {
        this.game = Objects.requireNonNull(game);
        this.dict = Objects.requireNonNull(dict);
        this.providedCategory = providedCategory;
        this.providedDifficulty = providedDifficulty;
        this.scanner = new Scanner(System.in);
        this.random = new Random();
        this.renderer = ConsoleRenderer.createDefault(System.out);
    }

    public void start() {
        String category = chooseCategory();
        Difficulty difficulty = chooseDifficulty();

        Optional<WordEntry> entryOpt = dict.randomEntry(Optional.ofNullable(category), Optional.ofNullable(difficulty));
        if (entryOpt.isEmpty()) {
            renderer.renderError(String.format("No words found for category=%s difficulty=%s%n", category, difficulty));
            return;
        }
        WordEntry entry = entryOpt.get();

        game.startNewGame(entry);
        runGameLoop(entry);
    }

    private String chooseCategory() {
        return choose(
            providedCategory,
            dict::categories,
            String::compareToIgnoreCase,
            Function.identity(),
            s -> s,
            "Available categories:"
        );
    }

    private Difficulty chooseDifficulty() {
        return choose(
            providedDifficulty,
            dict::difficulties,
            Comparator.comparing(Enum::name),
            Enum::name,
            Difficulty::from,
            "Available difficulties:"
        );
    }

    private <T> T choose(
        String provided,
        Supplier<Collection<T>> optionsSupplier,
        Comparator<T> sorter,
        Function<T, String> labelizer,
        Function<String, T> parseProvided,
        String headerPrompt
    ) {
        if (provided != null && !provided.isBlank()) return parseProvided.apply(provided);

        var items = new ArrayList<>(optionsSupplier.get());
        if (items.isEmpty()) return null;

        items.sort(sorter);

        System.out.println(headerPrompt);
        for (int i = 0; i < items.size(); i++) {
            renderer.renderInfo(String.format("  %d) %s", i + 1, labelizer.apply(items.get(i))));
        }
        renderer.renderInfo("Choose (number or name) or press ENTER for random: ");
        String line = safeReadLine();
        if (line.isBlank()) {
            return items.get(random.nextInt(items.size()));
        }

        String trimmed = line.trim();
        try {
            int idx = Integer.parseInt(trimmed);
            if (idx >= 1 && idx <= items.size()) return items.get(idx - 1);
            renderer.renderInfo("Invalid number, choosing random.");
            return items.get(random.nextInt(items.size()));
        } catch (NumberFormatException ex) {
            for (T t : items) {
                if (labelizer.apply(t).equalsIgnoreCase(trimmed)) return t;
            }
            renderer.renderInfo("No exact match, choosing random.");
            return items.get(random.nextInt(items.size()));
        }
    }

    private String safeReadLine() {
        try {
            String line = scanner.nextLine();
            return line == null ? "" : line.trim();
        } catch (NoSuchElementException | IllegalStateException e) {
            return "";
        }
    }

    private void runGameLoop(WordEntry entry) {
        final String title = "Hangman game";
        final String instruction = "Type single letters to guess. Type 'hint' for a hint, 'quit' to exit.";

        while (true) {
            renderer.clear();
            renderer.renderHeader(
                title,
                entry.category(),
                entry.difficulty() == null ? null : entry.difficulty().name(),
                entry.word().length(), instruction
            );

            String mask = game.getMask();
            int remaining = game.getRemainingAttempts();
            Collection<Character> guessed = safeGetGuessedLetters();

            int drawnPartsCount = safeGetDrawnPartsCount();

            renderer.renderState(
                mask,
                remaining,
                guessed,
                drawnPartsCount
            );

            renderer.renderInfo("Your input: ");
            String line = safeReadLine();
            if (line.isEmpty()) continue;

            if ("quit".equalsIgnoreCase(line)) {
                renderer.renderInfo("Bye!");
                break;
            }
            if ("hint".equalsIgnoreCase(line)) {
                String hint = game.useHint();
                renderer.renderInfo("Hint: " + (hint.isEmpty() ? "(no hint)" : hint));
                continue;
            }
            if (line.length() > 1) {
                renderer.renderError("Please enter only one letter at a time. Try again.");
                continue;
            }
            char ch = line.charAt(0);
            GameResult result = game.guessLetter(ch);
            if (!result.isWin() && game.getRemainingAttempts() <= 0) {
                renderOutcome(
                    "No attempts left. You lost. Word was: " + entry.word(),
                    true,
                    entry,
                    title,
                    instruction
                );
                break;
            } else if (result.isWin()) {
                renderOutcome(
                    "Congratulations! You guessed the word: " + game.getMask(),
                    false,
                    entry,
                    title,
                    instruction
                );
                break;
            }
        }
    }

    private Collection<Character> safeGetGuessedLetters() {
        try {
            return game.getGuessedLetters();
        } catch (NoSuchMethodError | AbstractMethodError e) {
            return Collections.emptyList();
        }
    }

    private int safeGetAttemptsUsed() {
        try {
            return game.getAttemptsUsed();
        } catch (NoSuchMethodError | AbstractMethodError e) {
            try {
                int max = game.getMaxAttempts();
                return Math.max(0, max - game.getRemainingAttempts());
            } catch (NoSuchMethodError | AbstractMethodError ex) {
                return 0;
            }
        }
    }

    private void renderOutcome(String message, boolean isError, WordEntry entry, String title, String instruction) {
        renderer.clear();
        renderer.renderHeader(
            title,
            entry.category(),
            entry.difficulty() == null ? null : entry.difficulty().name(),
            entry.word().length(), instruction
        );

        int drawnPartsCount = safeGetDrawnPartsCount();

        renderer.renderState(
            game.getMask(),
            game.getRemainingAttempts(),
            safeGetGuessedLetters(),
            drawnPartsCount
        );

        if (isError) renderer.renderError(message);
        else renderer.renderInfo(message);
    }

    private int safeGetDrawnPartsCount() {
        try {
            return game.getDrawnPartsCount();
        } catch (NoSuchMethodError | AbstractMethodError e) {
            return safeGetAttemptsUsed();
        }
    }
}
