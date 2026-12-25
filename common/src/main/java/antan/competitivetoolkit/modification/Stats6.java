package antan.competitivetoolkit.modification;

import com.cobblemon.mod.common.api.pokemon.stats.Stats;

import java.util.List;

public final class Stats6 {
    public static final List<Stats> ALL = List.of(Stats.HP, Stats.ATTACK, Stats.DEFENCE,
            Stats.SPECIAL_ATTACK, Stats.SPECIAL_DEFENCE, Stats.SPEED);
    public static final int COUNT = 6;
    public static final int PERFECT_IV = 31;

    private Stats6() {
    }
}
