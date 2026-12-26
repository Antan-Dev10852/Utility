package antan.competitivetoolkit.modification;

import java.util.Locale;

public enum ChangeType {
    IVS,
    EVS,
    MOVES,
    NATURE,
    ABILITY,
    TERA,
    LEVEL,
    DYNAMAX,
    FRIENDSHIP,
    GENDER,
    BALL;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
