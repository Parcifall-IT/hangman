package academy.model;

public enum Part {
    BASE, POLE, BEAM, ROPE, HEAD, BODY, LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG;

    public static final int size;

    static {
        size = values().length;
    }
}
