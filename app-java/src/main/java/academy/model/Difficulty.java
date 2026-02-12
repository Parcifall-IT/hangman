package academy.model;

import java.util.Locale;

public enum Difficulty {
    EASY(10, 10, false),
    MEDIUM(6, 6, true),
    HARD(5, 10, false);

    private final int maxAttempts;
    private final int partsToDraw;
    private final boolean scaffoldPreDrawn;

    Difficulty(int maxAttempts, int partsToDraw, boolean scaffoldPreDrawn) {
        this.maxAttempts = maxAttempts;
        this.partsToDraw = partsToDraw;
        this.scaffoldPreDrawn = scaffoldPreDrawn;
    }

    public int maxAttempts() {
        return maxAttempts;
    }

    public int partsToDraw() {
        return partsToDraw;
    }

    public boolean scaffoldPreDrawn() {
        return scaffoldPreDrawn;
    }

    public int partsPerError() {
        return partsToDraw / maxAttempts;
    }

    public static Difficulty from(String s) {
        if (s == null) return MEDIUM;
        try {
            return Difficulty.valueOf(s.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return MEDIUM;
        }
    }
}
