package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import com.cobblemon.mod.common.api.moves.BenchedMove;
import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.pokemon.moves.Learnset;
import com.cobblemon.mod.common.pokemon.Pokemon;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record MoveReplacement(int slot, String moveName) implements PokemonModification {
    public static final int MOVE_SLOTS = 4;

    @Override
    public boolean accepts(ToolkitItemId item) {
        return item.isBuilder();
    }

    @Override
    public ModificationResult validate(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        boolean known = pokemon.getMoveSet().getMoves().stream().anyMatch(move -> move.getName().equals(moveName));
        if (known) {
            return ModificationResult.NO_EFFECT;
        }
        return slot >= 0 && slot < MOVE_SLOTS && find(pokemon).isPresent()
                ? ModificationResult.SUCCESS
                : ModificationResult.INVALID_CHOICE;
    }

    @Override
    public void apply(Pokemon pokemon, ServerConfig config) {
        find(pokemon).ifPresent(template -> {
            int stages = raisedStages(pokemon);
            Move learned = template.create(template.getPp() + stages * template.getPp() / 5, stages);
            List<Move> current = pokemon.getMoveSet().getMoves();
            if (slot < current.size()) {
                Move replaced = current.get(slot);
                pokemon.getMoveSet().setMove(slot, learned);
                pokemon.getBenchedMoves()
                        .add(new BenchedMove(replaced.getTemplate(), replaced.getRaisedPpStages()));
            } else {
                pokemon.getMoveSet().add(learned);
            }
            pokemon.getBenchedMoves().remove(template);
        });
    }

    @Override
    public ChangeType type() {
        return ChangeType.MOVES;
    }

    private int raisedStages(Pokemon pokemon) {
        for (BenchedMove benched : pokemon.getBenchedMoves()) {
            if (benched.getMoveTemplate().getName().equals(moveName)) {
                return benched.getPpRaisedStages();
            }
        }
        return 0;
    }

    private Optional<MoveTemplate> find(Pokemon pokemon) {
        Learnset learnset = pokemon.getForm().getMoves();
        List<MoveTemplate> available = new ArrayList<>();
        pokemon.getBenchedMoves().forEach(benched -> available.add(benched.getMoveTemplate()));
        learnset.getLevelUpMoves().values().forEach(level -> level.forEach(available::add));
        learnset.getTmMoves().forEach(available::add);
        learnset.getEggMoves().forEach(available::add);
        learnset.getTutorMoves().forEach(available::add);
        return available.stream().filter(move -> move.getName().equals(moveName)).findFirst();
    }
}
