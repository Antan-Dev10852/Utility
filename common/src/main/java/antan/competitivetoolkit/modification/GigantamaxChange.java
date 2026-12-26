package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import antan.competitivetoolkit.compat.MegaShowdownCompat;
import com.cobblemon.mod.common.pokemon.Pokemon;

public record GigantamaxChange(boolean enabled) implements PokemonModification {
    @Override
    public boolean accepts(ToolkitItemId item) {
        return item.isBuilder();
    }

    @Override
    public ModificationResult validate(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        if (pokemon.getGmaxFactor() == enabled) {
            return ModificationResult.NO_EFFECT;
        }
        return MegaShowdownCompat.canGigantamax(pokemon)
                ? ModificationResult.SUCCESS
                : ModificationResult.INVALID_CHOICE;
    }

    @Override
    public void apply(Pokemon pokemon, ServerConfig config) {
        pokemon.setGmaxFactor(enabled);
    }

    @Override
    public ChangeType type() {
        return ChangeType.DYNAMAX;
    }
}
