package antan.competitivetoolkit.modification;

import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.pokemon.Pokemon;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Learnsets {
    private Learnsets() {
    }

    public static List<MoveTemplate> teachable(Pokemon pokemon) {
        Map<String, MoveTemplate> moves = new LinkedHashMap<>();
        add(moves, pokemon.getForm().getMoves().getEggMoves());
        moves.keySet().removeIf(name -> knows(pokemon, name));
        return List.copyOf(moves.values());
    }

    public static boolean knows(Pokemon pokemon, String moveName) {
        for (Move move : pokemon.getMoveSet().getMoves()) {
            if (move.getName().equals(moveName)) {
                return true;
            }
        }
        for (var benched : pokemon.getBenchedMoves()) {
            if (benched.getMoveTemplate().getName().equals(moveName)) {
                return true;
            }
        }
        return false;
    }

    private static void add(Map<String, MoveTemplate> moves, Iterable<MoveTemplate> additions) {
        additions.forEach(move -> moves.putIfAbsent(move.getName(), move));
    }
}
