package antan.competitivetoolkit.history;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.modification.ChangeType;
import antan.competitivetoolkit.modification.PokemonLookup;
import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Optional;

public final class UndoService {
    public enum Result {
        UNDONE,
        MISSING_ENTRY,
        MISSING_POKEMON,
        IN_BATTLE,
        CHANGED_SINCE
    }

    private UndoService() {
    }

    public static Result undo(ServerPlayer actor, ServerPlayer owner, long id) {
        ChangeHistory history = ChangeHistory.get(owner.server);
        Optional<HistoryEntry> found = history.entry(owner.getUUID(), id);
        if (found.isEmpty()) {
            return Result.MISSING_ENTRY;
        }
        HistoryEntry entry = found.get();
        if (isBattling(actor) || isBattling(owner)) {
            return Result.IN_BATTLE;
        }
        Optional<Pokemon> target = PokemonLookup.find(owner, entry.pokemonId(), true);
        if (target.isEmpty()) {
            return Result.MISSING_POKEMON;
        }
        Pokemon pokemon = target.get();
        PokemonSnapshot current = PokemonSnapshot.of(pokemon);
        List<ChangeType> changed = entry.before().differences(entry.after());
        if ((!current.form().equals(entry.after().form()) && !changed.contains(ChangeType.GENDER))
                || !changed.stream().allMatch(type -> entry.after().stillMatches(current, type))) {
            return Result.CHANGED_SINCE;
        }
        changed.forEach(type -> entry.before().restore(pokemon, type, entry.after()));
        if (entry.before().tradeable() != entry.after().tradeable()) {
            pokemon.setTradeable(entry.before().tradeable());
        }
        history.remove(owner.getUUID(), id);
        CompetitiveToolkit.LOGGER.info("{} undid change {} on {} owned by {}", actor.getGameProfile().getName(),
                id, entry.species(), owner.getGameProfile().getName());
        return Result.UNDONE;
    }

    private static boolean isBattling(ServerPlayer player) {
        return Cobblemon.INSTANCE.getBattleRegistry().getBattleByParticipatingPlayer(player) != null;
    }
}
