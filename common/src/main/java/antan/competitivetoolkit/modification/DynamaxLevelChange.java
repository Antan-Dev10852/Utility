package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import antan.competitivetoolkit.compat.MegaShowdownCompat;
import com.cobblemon.mod.common.pokemon.Pokemon;

public record DynamaxLevelChange(int level) implements PokemonModification {
    @Override
    public boolean accepts(ToolkitItemId item) {
        return item.isBuilder();
    }

    @Override
    public ModificationResult validate(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        if (!MegaShowdownCompat.canDynamax(pokemon) || level < 0 || level > MegaShowdownCompat.maxDynamaxLevel()) {
            return ModificationResult.INVALID_CHOICE;
        }
        return pokemon.getDmaxLevel() == level ? ModificationResult.NO_EFFECT : ModificationResult.SUCCESS;
    }

    @Override
    public void apply(Pokemon pokemon, ServerConfig config) {
        pokemon.setDmaxLevel(level);
        MegaShowdownCompat.refresh(pokemon);
    }

    @Override
    public ChangeType type() {
        return ChangeType.DYNAMAX;
    }
}
