package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.pokemon.Pokemon;

import java.util.List;

public record IvDistribution(List<Integer> values) implements PokemonModification {
    @Override
    public boolean accepts(ToolkitItemId item) {
        return item.isBuilder();
    }

    @Override
    public ModificationResult validate(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        if (values.size() != Stats6.COUNT
                || values.stream().anyMatch(value -> value < 0 || value > Stats6.PERFECT_IV)) {
            return ModificationResult.INVALID_CHOICE;
        }
        for (int index = 0; index < Stats6.COUNT; index++) {
            if (pokemon.getIvs().getEffectiveBattleIV(Stats6.ALL.get(index)) != values.get(index)) {
                return ModificationResult.SUCCESS;
            }
        }
        return ModificationResult.NO_EFFECT;
    }

    @Override
    public void apply(Pokemon pokemon, ServerConfig config) {
        for (int index = 0; index < Stats6.COUNT; index++) {
            Stats stat = Stats6.ALL.get(index);
            int value = values.get(index);
            if (pokemon.getIvs().getEffectiveBattleIV(stat) == value) {
                continue;
            }
            if (config.ivEditingChangesGenes()) {
                pokemon.getIvs().set(stat, value);
                if (pokemon.getIvs().isHyperTrained(stat)) {
                    pokemon.getIvs().setHyperTrainedIV(stat, value);
                }
            } else {
                pokemon.getIvs().setHyperTrainedIV(stat, value);
            }
        }
    }

    @Override
    public ChangeType type() {
        return ChangeType.IVS;
    }
}
