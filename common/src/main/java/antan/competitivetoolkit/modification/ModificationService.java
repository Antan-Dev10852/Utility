package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.config.ServerConfigManager;
import antan.competitivetoolkit.content.ToolkitItemId;
import antan.competitivetoolkit.history.ChangeHistory;
import antan.competitivetoolkit.history.PokemonSnapshot;
import antan.competitivetoolkit.permission.Permissions;
import antan.competitivetoolkit.item.ToolkitItem;
import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.architectury.event.events.common.LifecycleEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class ModificationService {
    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();

    private ModificationService() {
    }

    public static void register() {
        LifecycleEvent.SERVER_STOPPED.register(server -> COOLDOWNS.clear());
    }

    public static ModificationResult execute(ServerPlayer actor, ServerPlayer owner, UUID pokemonId,
                                             InteractionHand hand, PokemonModification modification) {
        return execute(actor, owner, pokemonId, hand, modification, true);
    }

    public static ModificationResult executeBatched(ServerPlayer actor, ServerPlayer owner, UUID pokemonId,
                                                    InteractionHand hand, PokemonModification modification) {
        return execute(actor, owner, pokemonId, hand, modification, false);
    }

    public static boolean isOnCooldown(ServerPlayer actor) {
        return COOLDOWNS.getOrDefault(actor.getUUID(), 0L) > System.currentTimeMillis();
    }

    public static boolean isBlacklisted(Pokemon pokemon, ServerConfig config) {
        return config.speciesBlacklist().contains(pokemon.getSpecies().getName().toLowerCase(Locale.ROOT));
    }

    public static int cost(Pokemon pokemon, ToolkitItemId item, PokemonModification modification,
                           ServerConfig config) {
        if (item.isMasterSelector()) {
            return config.masterSelectorCost();
        }
        if (!item.isBuilder()) {
            return 0;
        }
        return modification.changedTypes(pokemon, item, config).stream().mapToInt(config::builderCost).sum();
    }

    private static ModificationResult execute(ServerPlayer actor, ServerPlayer owner, UUID pokemonId,
                                              InteractionHand hand, PokemonModification modification,
                                              boolean checkCooldown) {
        ServerConfig config = ServerConfigManager.get();
        ItemStack stack = actor.getItemInHand(hand);
        if (!(stack.getItem() instanceof ToolkitItem toolkitItem) || !modification.accepts(toolkitItem.toolkitId())) {
            return ModificationResult.WRONG_ITEM;
        }
        ToolkitItemId item = toolkitItem.toolkitId();
        if (!config.isEnabled(item)) {
            return ModificationResult.ITEM_DISABLED;
        }
        if (!actor.getUUID().equals(owner.getUUID()) && !Permissions.has(actor, "admin.others",
                actor.hasPermissions(config.ownershipBypassPermissionLevel()))) {
            return ModificationResult.NOT_OWNER;
        }
        if (isBattling(actor) || isBattling(owner)) {
            return ModificationResult.IN_BATTLE;
        }
        long now = System.currentTimeMillis();
        if (checkCooldown && isOnCooldown(actor)) {
            return ModificationResult.ON_COOLDOWN;
        }
        Optional<Pokemon> found = PokemonLookup.find(owner, pokemonId, config.pcAccess());
        if (found.isEmpty()) {
            return ModificationResult.POKEMON_NOT_FOUND;
        }
        Pokemon pokemon = found.get();
        if (isBlacklisted(pokemon, config)) {
            return ModificationResult.SPECIES_BLACKLISTED;
        }
        if (!BuilderCharges.allows(stack, item, pokemonId)) {
            return ModificationResult.DEVICE_FULL;
        }
        ModificationResult result = modification.validate(pokemon, item, config);
        if (!result.isSuccess()) {
            return result;
        }
        if (!Permissions.has(actor, "use." + item.path(), true)
                || !modification.changedTypes(pokemon, item, config).stream()
                .allMatch(type -> Permissions.has(actor, "modify." + type.id(), true))) {
            return ModificationResult.NO_PERMISSION;
        }
        int levels = actor.getAbilities().instabuild ? 0 : cost(pokemon, item, modification, config);
        if (actor.experienceLevel < levels) {
            return ModificationResult.NOT_ENOUGH_XP;
        }
        PokemonSnapshot before = PokemonSnapshot.of(pokemon);
        modification.apply(pokemon, config);
        if (config.untradeableAfterModification()) {
            pokemon.setTradeable(false);
        }
        String species = pokemon.getSpecies().getName();
        ChangeHistory.get(owner.server).record(owner.getUUID(), pokemonId, species,
                actor.getGameProfile().getName(), before, PokemonSnapshot.of(pokemon), config.historySize());
        CompetitiveToolkit.LOGGER.info("{} modified {} owned by {} using {}", actor.getGameProfile().getName(),
                species, owner.getGameProfile().getName(), item.path());
        if (levels > 0) {
            actor.giveExperienceLevels(-levels);
        }
        BuilderCharges.claim(stack, item, pokemonId);
        if (item.isConsumedOnUse()) {
            stack.consume(1, actor);
        }
        COOLDOWNS.put(actor.getUUID(), now + config.modificationCooldownSeconds() * 1000L);
        return ModificationResult.SUCCESS;
    }

    private static boolean isBattling(ServerPlayer player) {
        return Cobblemon.INSTANCE.getBattleRegistry().getBattleByParticipatingPlayer(player) != null;
    }
}
