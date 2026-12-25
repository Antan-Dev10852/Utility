package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import com.cobblemon.mod.common.pokemon.Pokemon;

import java.util.List;

public record EvDistribution(List<Integer> values) implements PokemonModification {
    public static EvDistribution cleared() {
        return new EvDistribution(List.of(0, 0, 0, 0, 0, 0));
    }

    @Override
    public boolean accepts(ToolkitItemId item) {
        return item.isBuilder() || item == ToolkitItemId.RESET_BAG;
    }

    @Override
    public ModificationResult validate(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        if (item.isBuilder() && !config.pokeBuilderEvEditing()) {
            return ModificationResult.EV_EDITING_DISABLED;
        }
        if (values.size() != Stats6.COUNT || values.stream().anyMatch(value -> value < 0)) {
            return ModificationResult.INVALID_CHOICE;
        }
        boolean unchanged = true;
        for (int index = 0; index < Stats6.COUNT; index++) {
            unchanged &= pokemon.getEvs().getOrDefault(Stats6.ALL.get(index)) == values.get(index);
        }
        if (unchanged) {
            return ModificationResult.NO_EFFECT;
        }
        if (values.stream().anyMatch(value -> value > config.evPerStatLimit())
                || values.stream().mapToLong(Integer::longValue).sum() > config.evTotalLimit()) {
            return ModificationResult.EV_LIMIT_EXCEEDED;
        }
        return ModificationResult.SUCCESS;
    }

    @Override
    public void apply(Pokemon pokemon, ServerConfig config) {
        for (int index = 0; index < Stats6.COUNT; index++) {
            int current = pokemon.getEvs().getOrDefault(Stats6.ALL.get(index));
            pokemon.getEvs().set(Stats6.ALL.get(index), Math.min(current, values.get(index)));
        }
        for (int index = 0; index < Stats6.COUNT; index++) {
            pokemon.getEvs().set(Stats6.ALL.get(index), values.get(index));
        }
    }

    @Override
    public ChangeType type() {
        return ChangeType.EVS;
    }
}
