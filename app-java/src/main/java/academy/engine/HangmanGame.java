package academy.engine;

import academy.model.Difficulty;
import academy.model.GameResult;
import academy.model.Part;
import academy.model.WordEntry;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.IntStream;

public class HangmanGame {
    private WordEntry entry;
    private String secret;
    private String secretLower;
    private StringBuilder mask;
    private int maxAttempts = 0;
    private int attemptsUsed = 0;
    private final Set<Character> guessedLetters = new HashSet<>();
    private boolean hintUsed = false;

    private int drawnPartsCount = 0;
    private int remainingAttempts = 0;

    public HangmanGame() {
    }

    public void startNewGame(String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalArgumentException("Secret word must be non-empty");
        }
        this.entry = null;
        this.secret = secret;
        this.secretLower = secret.toLowerCase(Locale.ROOT);
        this.mask = new StringBuilder();
        mask.append("*".repeat(secret.length()));
        this.attemptsUsed = 0;
        this.guessedLetters.clear();
        this.hintUsed = false;
        this.maxAttempts = 6;
        this.remainingAttempts = this.maxAttempts;
        this.drawnPartsCount = 0;
    }

    public void startNewGame(WordEntry entry) {
        this.entry = Objects.requireNonNull(entry);
        this.secret = entry.word();
        this.secretLower = secret.toLowerCase(Locale.ROOT);
        this.mask = new StringBuilder();
        mask.append("*".repeat(secret.length()));
        this.attemptsUsed = 0;
        this.guessedLetters.clear();
        this.hintUsed = false;

        Difficulty d = entry.difficulty();
        this.maxAttempts = d.maxAttempts();
        this.remainingAttempts = this.maxAttempts;

        if (d.scaffoldPreDrawn()) {
            this.drawnPartsCount = Math.max(0, Part.size - d.partsToDraw());
        } else {
            this.drawnPartsCount = 0;
        }
    }

    public int getDrawnPartsCount() {
        return drawnPartsCount;
    }

    public String getMask() {
        return mask.toString();
    }

    public int getAttemptsUsed() {
        return attemptsUsed;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public int getRemainingAttempts() {
        return remainingAttempts;
    }

    public boolean isWin() {
        return mask.indexOf("*") < 0;
    }

    public boolean isLost() {
        return getRemainingAttempts() <= 0 && !isWin();
    }

    public String useHint() {
        if (entry == null) return "";
        hintUsed = true;
        return entry.hint();
    }

    public boolean isHintUsed() {
        return hintUsed;
    }

    public GameResult guessLetter(char letter) {
        char l = Character.toLowerCase(letter);

        if (!Character.isLetter(l) || guessedLetters.contains(l)) {
            return new GameResult(getMask(), isWin(), attemptsUsed, maxAttempts);
        }

        guessedLetters.add(l);

        List<Integer> matches = IntStream.range(0, secret.length())
            .filter(i -> secretLower.charAt(i) == l && mask.charAt(i) == '*')
            .boxed()
            .toList();

        matches.forEach(i -> mask.setCharAt(i, secret.charAt(i)));

        if (matches.isEmpty()) {
            onWrongGuess();
        }

        return new GameResult(getMask(), isWin(), attemptsUsed, maxAttempts);
    }

    public GameResult guessWhole(String guess) {
        String g = (guess == null ? "" : guess).toLowerCase(Locale.ROOT);

        boolean revealAll = g.equals(secretLower);

        IntStream.range(0, secret.length())
            .forEach(i -> {
                char orig = secret.charAt(i);
                char lower = secretLower.charAt(i);
                if (revealAll || g.indexOf(lower) >= 0) {
                    mask.setCharAt(i, orig);
                } else {
                    mask.setCharAt(i, '*');
                }
            });


        return new GameResult(getMask(), isWin(), attemptsUsed, maxAttempts);
    }

    public Collection<Character> getGuessedLetters() {
        return Collections.unmodifiableSet(guessedLetters);
    }

    public WordEntry getEntry() {
        return entry;
    }

    public void onWrongGuess() {
        attemptsUsed++;
        remainingAttempts = Math.max(0, maxAttempts - attemptsUsed);

        if (entry == null) return;

        int toAdd = Math.max(1, entry.difficulty().partsPerError());
        int canAdd = Math.min(toAdd, Math.max(0, Part.size - drawnPartsCount));
        drawnPartsCount += canAdd;
    }
}
