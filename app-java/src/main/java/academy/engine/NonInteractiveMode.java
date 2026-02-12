package academy.engine;

import academy.model.GameResult;

public class NonInteractiveMode {
    private final HangmanGame game;

    public NonInteractiveMode(HangmanGame game) {
        this.game = game;
    }

    public String execute(String secret, String guess) {
        game.startNewGame(secret);
        GameResult result = game.guessWhole(guess);
        String status = result.isWin() ? "POS" : "NEG";
        return result.mask() + ";" + status;
    }
}
