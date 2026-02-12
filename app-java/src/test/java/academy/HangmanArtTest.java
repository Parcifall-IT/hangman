package academy;

import academy.model.Difficulty;
import academy.model.Part;
import academy.ui.HangmanArt;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class HangmanArtTest {

    @Test
    void testGenerateByPartsEmpty() {
        List<String> result = HangmanArt.generateByParts(EnumSet.noneOf(Part.class));

        assertNotNull(result);
        assertTrue(result.stream().allMatch(String::isBlank));
    }

    @Test
    void testGenerateByPartsBaseOnly() {
        Set<Part> parts = EnumSet.of(Part.BASE);
        List<String> result = HangmanArt.generateByParts(parts);

        assertTrue(result.stream().anyMatch(line -> line.contains("=========")));
    }

    @Test
    void testGenerateByPartsHeadOnly() {
        Set<Part> parts = EnumSet.of(Part.HEAD);
        List<String> result = HangmanArt.generateByParts(parts);

        assertTrue(result.stream().anyMatch(line -> line.contains("O")));
    }

    @Test
    void testGenerateByPartsFull() {
        Set<Part> allParts = EnumSet.allOf(Part.class);
        List<String> result = HangmanArt.generateByParts(allParts);

        assertTrue(result.stream().anyMatch(line -> line.contains("O")));
        assertTrue(result.stream().anyMatch(line -> line.contains("|")));
        assertTrue(result.stream().anyMatch(line -> line.contains("/")));
        assertTrue(result.stream().anyMatch(line -> line.contains("\\")));
        assertTrue(result.stream().anyMatch(line -> line.contains("=========")));
    }

    @Test
    void testGenerateByCount() {
        List<String> none = HangmanArt.generateByCount(0);
        assertTrue(none.stream().allMatch(String::isBlank));

        List<String> few = HangmanArt.generateByCount(3);
        assertTrue(few.stream().anyMatch(line -> !line.isEmpty()));
    }

    @Test
    void testGenerateWithDifficulty() {
        Difficulty easy = Difficulty.EASY;

        List<String> stage0 = HangmanArt.generate(0, easy);
        List<String> stage3 = HangmanArt.generate(3, easy);

        long count0 = stage0.stream().filter(s -> !s.isEmpty()).count();
        long count3 = stage3.stream().filter(s -> !s.isEmpty()).count();

        assertTrue(count3 >= count0);
    }

    @Test
    void testGenerateNullDifficulty() {
        assertThrows(NullPointerException.class, () -> HangmanArt.generate(1, null));
    }

    @Test
    void testGenerateByPartsNull() {
        assertThrows(NullPointerException.class, () -> HangmanArt.generateByParts(null));
    }
}
