package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import com.cobblemon.mod.common.pokemon.Pokemon;

public record FriendshipChange(int value) implements PokemonModification {
    public static final int MAXIMUM = 255;

    @Override
    public boolean accepts(ToolkitItemId item) {
        return item.isBuilder();
    }

    @Override
    public ModificationResult validate(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        if (value < 0 || value > MAXIMUM) {
            return ModificationResult.INVALID_CHOICE;
        }
        return pokemon.getFriendship() == value ? ModificationResult.NO_EFFECT : ModificationResult.SUCCESS;
    }

    @Override
    public void apply(Pokemon pokemon, ServerConfig config) {
        pokemon.incrementFriendship(value - pokemon.getFriendship(), true);
    }

    @Override
    public ChangeType type() {
        return ChangeType.FRIENDSHIP;
    }
}
