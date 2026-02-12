package academy;

import academy.engine.HangmanGame;
import academy.model.GameResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HangmanGameTest {

    @Test
    void exactMatchShouldReturnPos() {
        HangmanGame game = new HangmanGame();
        game.startNewGame("окно");

        GameResult r = game.guessWhole("окно");

        assertEquals("окно", r.mask());
        assertTrue(r.isWin());
    }

    @Test
    void partialGuessShouldRevealLettersAndBeNeg() {
        HangmanGame game = new HangmanGame();
        game.startNewGame("волокно");

        GameResult r1 = game.guessWhole("толокно");

        assertEquals("*олокно", r1.mask());
        assertFalse(r1.isWin());

        GameResult r2 = game.guessWhole("барахло");

        assertEquals("*оло**о", r2.mask());
        assertFalse(r2.isWin());
    }

    @Test
    void caseInsensitiveMatching() {
        HangmanGame game = new HangmanGame();
        game.startNewGame("Hello");

        GameResult r = game.guessWhole("hello");

        assertEquals("Hello", r.mask());
        assertTrue(r.isWin());
    }
}
