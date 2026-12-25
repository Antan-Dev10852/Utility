package antan.competitivetoolkit.modification;

import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.util.UUID;

public final class PokemonLookup {
    private PokemonLookup() {
    }

    public static Optional<Pokemon> find(ServerPlayer owner, UUID pokemonId, boolean includePc) {
        for (Pokemon pokemon : Cobblemon.INSTANCE.getStorage().getParty(owner)) {
            if (pokemon.getUuid().equals(pokemonId)) {
                return Optional.of(pokemon);
            }
        }
        if (includePc) {
            for (Pokemon pokemon : Cobblemon.INSTANCE.getStorage().getPC(owner)) {
                if (pokemon.getUuid().equals(pokemonId)) {
                    return Optional.of(pokemon);
                }
            }
        }
        return Optional.empty();
    }
}
