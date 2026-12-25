package antan.competitivetoolkit.selection;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.config.ServerConfigManager;
import antan.competitivetoolkit.item.ToolkitItem;
import antan.competitivetoolkit.modification.Learnsets;
import antan.competitivetoolkit.modification.PokemonLookup;
import antan.competitivetoolkit.network.MoveListPayload;
import antan.competitivetoolkit.network.MoveListRequestPayload;
import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.architectury.networking.NetworkManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class MoveListService {
    private MoveListService() {
    }

    public static void handle(ServerPlayer player, MoveListRequestPayload request) {
        ItemStack stack = player.getItemInHand(request.hand());
        ServerConfig config = ServerConfigManager.get();
        if (!(stack.getItem() instanceof ToolkitItem item) || !config.isEnabled(item.toolkitId())) {
            return;
        }
        ToolkitSessions.owner(player)
                .flatMap(owner -> PokemonLookup.find(owner, request.pokemonId(), config.pcAccess()))
                .ifPresent(pokemon -> NetworkManager.sendToPlayer(player,
                        new MoveListPayload(request.pokemonId(), options(pokemon))));
    }

    private static List<MoveOption> options(Pokemon pokemon) {
        return Learnsets.teachable(pokemon).stream()
                .sorted(Comparator.comparing(MoveTemplate::getName))
                .map(MoveListService::option)
                .toList();
    }

    static MoveOption option(MoveTemplate move) {
        return new MoveOption(move.getName(), move.getDisplayName(), move.getElementalType().getDisplayName(),
                move.getDamageCategory().getDisplayName(), move.getDescription(), move.getPower(),
                move.getAccuracy(), move.getPp(),
                id(move.getElementalType().getName()), id(move.getDamageCategory().getName()));
    }

    private static String id(Object name) {
        String text = String.valueOf(name).toLowerCase(Locale.ROOT);
        return text.substring(text.indexOf(':') + 1);
    }
}
