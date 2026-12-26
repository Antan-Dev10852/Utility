package antan.competitivetoolkit.selection;

import antan.competitivetoolkit.builds.BuildLibrary;
import antan.competitivetoolkit.builds.SavedBuild;
import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.config.ServerConfigManager;
import antan.competitivetoolkit.item.ToolkitItem;
import antan.competitivetoolkit.modification.ModificationResult;
import antan.competitivetoolkit.modification.PokemonLookup;
import antan.competitivetoolkit.network.BuildsPayload;
import antan.competitivetoolkit.network.BuildsRequestPayload;
import antan.competitivetoolkit.permission.Permissions;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.architectury.networking.NetworkManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class BuildLibraryService {
    private BuildLibraryService() {
    }

    public static void handle(ServerPlayer player, BuildsRequestPayload request) {
        if (!(player.getItemInHand(request.hand()).getItem() instanceof ToolkitItem item)
                || !item.toolkitId().isBuilder()) {
            return;
        }
        if (!Permissions.has(player, "builds", true)) {
            player.displayClientMessage(ModificationResult.NO_PERMISSION.message(), true);
            return;
        }
        ServerConfig config = ServerConfigManager.get();
        ToolkitSessions.owner(player)
                .flatMap(owner -> PokemonLookup.find(owner, request.pokemonId(), config.pcAccess()))
                .ifPresent(pokemon -> process(player, pokemon, request, config));
    }

    private static void process(ServerPlayer player, Pokemon pokemon, BuildsRequestPayload request,
                                ServerConfig config) {
        BuildLibrary library = BuildLibrary.get(player.server);
        String species = pokemon.getSpecies().getResourceIdentifier() + "/" + pokemon.getForm().getName();
        String name = request.name().strip();
        if (request.action() == BuildsRequestPayload.Action.SAVE && !name.isEmpty()) {
            SavedBuild build = new SavedBuild(name, species, PasteExportService.build(pokemon));
            if (!library.store(player.getUUID(), build, config.savedBuildLimit())) {
                player.displayClientMessage(Component.translatable("message.competitivetoolkit.builds_full"), true);
            }
        } else if (request.action() == BuildsRequestPayload.Action.DELETE) {
            library.remove(player.getUUID(), species, name);
        }
        NetworkManager.sendToPlayer(player,
                new BuildsPayload(request.pokemonId(), library.builds(player.getUUID(), species)));
    }
}
