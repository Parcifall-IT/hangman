package academy.ui;

import academy.model.Difficulty;
import academy.model.Part;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;


public final class HangmanArt {

    private static final List<Part> PART_SEQUENCE;
    static {
        PART_SEQUENCE = List.of(
            Part.BASE,
            Part.POLE,
            Part.BEAM,
            Part.ROPE,
            Part.HEAD,
            Part.BODY,
            Part.LEFT_ARM,
            Part.RIGHT_ARM,
            Part.LEFT_LEG,
            Part.RIGHT_LEG
        );
    }

    private HangmanArt() {}

    public static List<String> generateByParts(Set<Part> partsSet) {
        Objects.requireNonNull(partsSet, "partsSet must not be null");
        boolean base = partsSet.contains(Part.BASE);
        boolean pole = partsSet.contains(Part.POLE);
        boolean beam = partsSet.contains(Part.BEAM);
        boolean rope = partsSet.contains(Part.ROPE);
        boolean head = partsSet.contains(Part.HEAD);
        boolean body = partsSet.contains(Part.BODY);
        boolean lArm = partsSet.contains(Part.LEFT_ARM);
        boolean rArm = partsSet.contains(Part.RIGHT_ARM);
        boolean lLeg = partsSet.contains(Part.LEFT_LEG);
        boolean rLeg = partsSet.contains(Part.RIGHT_LEG);

        boolean needVertical = pole || beam || rope || head || body || lArm || rArm || lLeg || rLeg;

        List<String> lines = new ArrayList<>(6);

        lines.add(beam ? "  =========" : "");
        lines.add(rope ? "     |   |" : needVertical ? "     |": "");

        String headChar = head ? "O" : " ";
        String headPrefix = needVertical ? "     |   " : "";
        lines.add(headPrefix + headChar);

        char leftArmChar  = lArm ? '/' : ' ';
        char bodyChar     = body ? '|' : ' ';
        char rightArmChar = rArm ? '\\' : ' ';
        if (body || lArm || rArm) {
            String prefix = needVertical ? "     |  " : "";
            lines.add(prefix + String.format("%c%c%c", leftArmChar, bodyChar, rightArmChar));
        } else {
            lines.add(needVertical ? "     |" : "");
        }

        char leftLegChar  = lLeg ? '/' : ' ';
        char rightLegChar = rLeg ? '\\' : ' ';
        if (lLeg || rLeg) {
            String prefix = needVertical ? "     |  " : "";
            lines.add(prefix + String.format("%c %c", leftLegChar, rightLegChar));
        } else {
            lines.add(needVertical ? "     |" : "");
        }

        lines.add(needVertical ? "     |" : "");

        lines.add(base ? "  =========" : "");

        return lines;
    }

    public static List<String> generateByCount(int drawnPartsCount) {
        int n = Math.max(0, Math.min(drawnPartsCount, PART_SEQUENCE.size()));
        Set<academy.model.Part> set = EnumSet.noneOf(academy.model.Part.class);
        for (int i = 0; i < n; i++) set.add(PART_SEQUENCE.get(i));
        return generateByParts(set);
    }

    public static List<String> generate(int stage, Difficulty difficulty) {
        Objects.requireNonNull(difficulty, "difficulty must be non-null");

        int perError = difficulty.partsPerError();
        boolean scaffoldPre = difficulty.scaffoldPreDrawn();
        int partsToDrawDuringGame = difficulty.partsToDraw();

        int scaffoldCount = scaffoldPre ? (PART_SEQUENCE.size() - partsToDrawDuringGame) : 0;
        int drawn = scaffoldCount + Math.max(0, stage) * perError;
        drawn = Math.min(PART_SEQUENCE.size(), drawn);

        return generateByCount(drawn);
    }
}
