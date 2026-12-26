package antan.competitivetoolkit.selection;

import antan.competitivetoolkit.compat.MegaShowdownCompat;
import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.config.ServerConfigManager;
import antan.competitivetoolkit.item.ToolkitItem;
import antan.competitivetoolkit.modification.BuildModification;
import antan.competitivetoolkit.modification.BuilderCharges;
import antan.competitivetoolkit.modification.CosmeticOptions;
import antan.competitivetoolkit.modification.Extras;
import antan.competitivetoolkit.modification.ModificationResult;
import antan.competitivetoolkit.modification.ModificationService;
import antan.competitivetoolkit.modification.PokemonLookup;
import antan.competitivetoolkit.modification.Stats6;
import antan.competitivetoolkit.network.ApplyRequestPayload;
import antan.competitivetoolkit.network.BuilderPayload;
import antan.competitivetoolkit.network.BuilderRequestPayload;
import antan.competitivetoolkit.network.ChangeResultPayload;
import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.api.moves.MoveTemplate;
import com.cobblemon.mod.common.api.pokemon.moves.Learnset;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.architectury.networking.NetworkManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

public final class BuilderService {
    private BuilderService() {
    }

    public static void handle(ServerPlayer player, BuilderRequestPayload request) {
        send(player, request.hand(), request.pokemonId());
    }

    public static void apply(ServerPlayer player, ApplyRequestPayload request) {
        ModificationResult result = ToolkitSessions.owner(player)
                .map(owner -> ModificationService.execute(player, owner, request.pokemonId(), request.hand(),
                        new BuildModification(request.plan())))
                .orElse(ModificationResult.POKEMON_NOT_FOUND);
        NetworkManager.sendToPlayer(player, new ChangeResultPayload(result));
        send(player, request.hand(), request.pokemonId());
    }

    static void send(ServerPlayer player, InteractionHand hand, UUID pokemonId) {
        ServerConfig config = ServerConfigManager.get();
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof ToolkitItem item)
                || !item.toolkitId().isBuilder()
                || !config.isEnabled(item.toolkitId())) {
            return;
        }
        int remaining = item.toolkitId().isLimitedBuilder()
                ? Math.max(0, item.toolkitId().builderCapacity() - BuilderCharges.used(stack))
                : -1;
        ToolkitSessions.owner(player).ifPresent(owner -> PokemonLookup.find(owner, pokemonId, config.pcAccess())
                .ifPresent(pokemon -> NetworkManager.sendToPlayer(player, new BuilderPayload(
                        details(owner, pokemon, config, remaining, BuilderCharges.claimed(stack, pokemonId)),
                        SelectionService.entry(pokemon)))));
    }

    private static BuilderDetails details(ServerPlayer owner, Pokemon pokemon, ServerConfig config, int remaining,
                                          boolean claimed) {
        List<Pokemon> party = new ArrayList<>();
        Cobblemon.INSTANCE.getStorage().getParty(owner).forEach(party::add);
        String trainer = pokemon.getOriginalTrainerName();
        return new BuilderDetails(pokemon.getUuid(), pokemon.getForm().getName(), trainer == null ? "" : trainer,
                pokemon.heldItem(),
                Stats6.ALL.stream().map(stat -> pokemon.getForm().getBaseStats().getOrDefault(stat, 1)).toList(),
                pokemon.getSpecies().getResourceIdentifier().toString().equals("cobblemon:shedinja"),
                moves(pokemon), RulesetAnalyzer.analyze(pokemon, party, config),
                pokemon.getMoveSet().getMoves().stream().map(Move::getName).toList(), remaining, claimed, extras(pokemon, config));
    }

    private static ExtraDetails extras(Pokemon pokemon, ServerConfig config) {
        Extras current = new Extras(pokemon.getDmaxLevel(), pokemon.getGmaxFactor() ? 1 : 0, pokemon.getFriendship(),
                CosmeticOptions.id(pokemon.getGender()), pokemon.getCaughtBall().getName().toString());
        return new ExtraDetails(current, MegaShowdownCompat.maxDynamaxLevel(), MegaShowdownCompat.canDynamax(pokemon),
                MegaShowdownCompat.canGigantamax(pokemon), CosmeticOptions.genders(pokemon),
                List.copyOf(CosmeticOptions.balls(config).keySet()));
    }

    private static List<BuilderMove> moves(Pokemon pokemon) {
        Map<String, MoveTemplate> templates = new TreeMap<>();
        Map<String, Integer> sources = new LinkedHashMap<>();
        for (Move move : pokemon.getMoveSet().getMoves()) {
            add(templates, sources, move.getTemplate(), BuilderMove.CURRENT);
        }
        for (var benched : pokemon.getBenchedMoves()) {
            add(templates, sources, benched.getMoveTemplate(), BuilderMove.STORED);
        }
        Learnset learnset = pokemon.getForm().getMoves();
        learnset.getLevelUpMoves().values()
                .forEach(level -> level.forEach(move -> add(templates, sources, move, BuilderMove.LEVEL)));
        learnset.getTmMoves().forEach(move -> add(templates, sources, move, BuilderMove.TM));
        learnset.getEggMoves().forEach(move -> add(templates, sources, move, BuilderMove.EGG));
        learnset.getTutorMoves().forEach(move -> add(templates, sources, move, BuilderMove.TUTOR));
        List<BuilderMove> moves = new ArrayList<>();
        templates.forEach((name, template) ->
                moves.add(new BuilderMove(MoveListService.option(template), sources.get(name))));
        return moves;
    }

    private static void add(Map<String, MoveTemplate> templates, Map<String, Integer> sources,
                            MoveTemplate move, int source) {
        templates.putIfAbsent(move.getName(), move);
        sources.merge(move.getName(), source, (first, second) -> first | second);
    }
}
