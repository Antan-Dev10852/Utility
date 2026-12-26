package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import com.cobblemon.mod.common.pokemon.Pokemon;

public record LevelChange(int level) implements PokemonModification {
    @Override
    public boolean accepts(ToolkitItemId item) {
        return item.isBuilder();
    }

    @Override
    public ModificationResult validate(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        if (pokemon.getLevel() == level) {
            return ModificationResult.NO_EFFECT;
        }
        return config.importLevels().contains(level)
                ? ModificationResult.SUCCESS
                : ModificationResult.LEVEL_NOT_ALLOWED;
    }

    @Override
    public void apply(Pokemon pokemon, ServerConfig config) {
        pokemon.setLevel(level);
    }

    @Override
    public ChangeType type() {
        return ChangeType.LEVEL;
    }
}
