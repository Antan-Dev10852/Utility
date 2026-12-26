package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.pokemon.Pokemon;

import java.util.List;
import java.util.Optional;

public record HyperTraining(ToolkitItemId cap, List<Stats> stats, int target) implements PokemonModification {
    public static Optional<HyperTraining> forItem(ToolkitItemId item) {
        return switch (item) {
            case HP_BOTTLE_CAP -> perfect(item, List.of(Stats.HP));
            case ATTACK_BOTTLE_CAP -> perfect(item, List.of(Stats.ATTACK));
            case DEFENSE_BOTTLE_CAP -> perfect(item, List.of(Stats.DEFENCE));
            case SPECIAL_ATTACK_BOTTLE_CAP -> perfect(item, List.of(Stats.SPECIAL_ATTACK));
            case SPECIAL_DEFENSE_BOTTLE_CAP -> perfect(item, List.of(Stats.SPECIAL_DEFENCE));
            case SPEED_BOTTLE_CAP -> perfect(item, List.of(Stats.SPEED));
            case GOLDEN_BOTTLE_CAP -> perfect(item, Stats6.ALL);
            case ATTACK_ZERO_CAP -> Optional.of(new HyperTraining(item, List.of(Stats.ATTACK), 0));
            case SPEED_ZERO_CAP -> Optional.of(new HyperTraining(item, List.of(Stats.SPEED), 0));
            default -> Optional.empty();
        };
    }

    public static Optional<HyperTraining> zero(int stat) {
        return stat < 0 || stat >= Stats6.COUNT
                ? Optional.empty()
                : Optional.of(new HyperTraining(ToolkitItemId.SILVER_BOTTLE_CAP, List.of(Stats6.ALL.get(stat)), 0));
    }

    private static Optional<HyperTraining> perfect(ToolkitItemId item, List<Stats> stats) {
        return Optional.of(new HyperTraining(item, stats, Stats6.PERFECT_IV));
    }

    @Override
    public boolean accepts(ToolkitItemId item) {
        return item == cap;
    }

    @Override
    public ModificationResult validate(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        int minimum = cap == ToolkitItemId.GOLDEN_BOTTLE_CAP
                ? config.goldenCapMinimumLevel()
                : config.capMinimumLevel();
        if (pokemon.getLevel() < minimum) {
            return ModificationResult.LEVEL_TOO_LOW;
        }
        boolean changes = stats.stream().anyMatch(stat -> pokemon.getIvs().getEffectiveBattleIV(stat) != target);
        return changes ? ModificationResult.SUCCESS : ModificationResult.NO_EFFECT;
    }

    @Override
    public void apply(Pokemon pokemon, ServerConfig config) {
        for (Stats stat : stats) {
            if (pokemon.getIvs().getEffectiveBattleIV(stat) != target) {
                pokemon.getIvs().setHyperTrainedIV(stat, target);
            }
        }
    }

    @Override
    public ChangeType type() {
        return ChangeType.IVS;
    }
}
