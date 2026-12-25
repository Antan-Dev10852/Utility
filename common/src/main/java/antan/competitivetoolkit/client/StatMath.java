package antan.competitivetoolkit.client;

public final class StatMath {
    private StatMath() {
    }

    public static int value(int stat, int base, int iv, int ev, int level, int raised, int lowered,
                            boolean singleHp) {
        if (stat == 0) {
            return singleHp ? 1 : (2 * base + iv + ev / 4 + 100) * level / 100 + 10;
        }
        int value = (2 * base + iv + ev / 4) * level / 100 + 5;
        if (raised == lowered) {
            return value;
        }
        if (stat == raised) {
            return value * 110 / 100;
        }
        return stat == lowered ? value * 90 / 100 : value;
    }
}
