package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import com.cobblemon.mod.common.api.moves.BenchedMove;
import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.pokemon.Pokemon;

import java.util.Optional;

public record TeachMove(String moveName) implements PokemonModification {
    private static final int MOVE_SLOTS = 4;

    @Override
    public boolean accepts(ToolkitItemId item) {
        return item == ToolkitItemId.EGG_MOVE_SCROLL;
    }

    @Override
    public ModificationResult validate(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        return find(pokemon).isPresent() ? ModificationResult.SUCCESS : ModificationResult.INVALID_CHOICE;
    }

    @Override
    public void apply(Pokemon pokemon, ServerConfig config) {
        find(pokemon).ifPresent(move -> {
            if (pokemon.getMoveSet().getMoves().size() < MOVE_SLOTS) {
                pokemon.getMoveSet().add(move.create());
            } else {
                pokemon.getBenchedMoves().add(new BenchedMove(move, 0));
            }
        });
    }

    @Override
    public ChangeType type() {
        return ChangeType.MOVES;
    }

    private Optional<MoveTemplate> find(Pokemon pokemon) {
        return Learnsets.teachable(pokemon).stream()
                .filter(move -> move.getName().equals(moveName))
                .findFirst();
    }
}
