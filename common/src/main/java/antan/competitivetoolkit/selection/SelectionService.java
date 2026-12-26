package antan.competitivetoolkit.selection;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.config.ServerConfigManager;
import antan.competitivetoolkit.content.ToolkitItemId;
import antan.competitivetoolkit.item.ToolkitItem;
import antan.competitivetoolkit.modification.AbilityChange;
import antan.competitivetoolkit.modification.EvDistribution;
import antan.competitivetoolkit.modification.HyperTraining;
import antan.competitivetoolkit.modification.ModificationResult;
import antan.competitivetoolkit.modification.ModificationService;
import antan.competitivetoolkit.modification.NatureChange;
import antan.competitivetoolkit.modification.PokemonModification;
import antan.competitivetoolkit.modification.Stats6;
import antan.competitivetoolkit.modification.TeachMove;
import antan.competitivetoolkit.modification.TeraChange;
import antan.competitivetoolkit.network.ChangeRequestPayload;
import antan.competitivetoolkit.network.ChangeResultPayload;
import antan.competitivetoolkit.network.OpenSelectionPayload;
import antan.competitivetoolkit.network.PcPayload;
import antan.competitivetoolkit.network.PcRequestPayload;
import antan.competitivetoolkit.permission.Permissions;
import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.api.abilities.PotentialAbility;
import com.cobblemon.mod.common.api.pokemon.Natures;
import com.cobblemon.mod.common.api.pokemon.stats.Stat;
import com.cobblemon.mod.common.api.storage.pc.PCBox;
import com.cobblemon.mod.common.api.storage.pc.PCStore;
import com.cobblemon.mod.common.pokemon.Nature;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.abilities.HiddenAbility;
import dev.architectury.networking.NetworkManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class SelectionService {
    private SelectionService() {
    }

    public static void open(ServerPlayer actor, ServerPlayer owner, InteractionHand hand, ToolkitItemId item) {
        ServerConfig config = ServerConfigManager.get();
        if (!config.isEnabled(item)) {
            actor.displayClientMessage(ModificationResult.ITEM_DISABLED.message(), true);
            return;
        }
        if (!Permissions.has(actor, "use." + item.path(), true)) {
            actor.displayClientMessage(ModificationResult.NO_PERMISSION.message(), true);
            return;
        }
        List<PokemonEntry> entries = new ArrayList<>();
        for (Pokemon pokemon : Cobblemon.INSTANCE.getStorage().getParty(owner)) {
            entries.add(entry(pokemon));
        }
        if (entries.isEmpty() && !config.pcAccess()) {
            actor.displayClientMessage(ModificationResult.POKEMON_NOT_FOUND.message(), true);
            return;
        }
        ToolkitSessions.start(actor, hand, owner);
        NetworkManager.sendToPlayer(actor, new OpenSelectionPayload(hand, item, natures(), entries));
    }

    public static void handle(ServerPlayer player, ChangeRequestPayload request) {
        ModificationResult result = modification(player, request)
                .flatMap(change -> ToolkitSessions.owner(player).map(owner -> ModificationService.execute(
                        player, owner, request.pokemonId(), request.hand(), change)))
                .orElse(ModificationResult.INVALID_CHOICE);
        NetworkManager.sendToPlayer(player, new ChangeResultPayload(result));
    }

    public static void browse(ServerPlayer player, PcRequestPayload request) {
        if (!(player.getItemInHand(request.hand()).getItem() instanceof ToolkitItem item)
                || !ServerConfigManager.get().isEnabled(item.toolkitId())
                || !ServerConfigManager.get().pcAccess()) {
            return;
        }
        ToolkitSessions.owner(player).ifPresent(owner -> {
            PCStore store = Cobblemon.INSTANCE.getStorage().getPC(owner);
            List<PCBox> boxes = store.getBoxes();
            if (boxes.isEmpty()) {
                return;
            }
            int index = Math.floorMod(request.box(), boxes.size());
            List<PokemonEntry> entries = new ArrayList<>();
            boxes.get(index).forEach(pokemon -> entries.add(entry(pokemon)));
            NetworkManager.sendToPlayer(player, new PcPayload(index, boxes.size(), entries));
        });
    }

    private static Optional<PokemonModification> modification(ServerPlayer player, ChangeRequestPayload request) {
        if (!(player.getItemInHand(request.hand()).getItem() instanceof ToolkitItem item)) {
            return Optional.empty();
        }
        Optional<ChangeKind> kind = ChangeKind.of(item.toolkitId());
        if (kind.isEmpty()) {
            return Optional.empty();
        }
        ResourceLocation id = ResourceLocation.tryParse(request.choice());
        PokemonModification change = switch (kind.get()) {
            case HYPER_TRAINING -> HyperTraining.forItem(item.toolkitId()).orElse(null);
            case ZERO_TRAINING -> HyperTraining.zero(StatChoice.parse(request.choice())).orElse(null);
            case EV_RESET -> EvDistribution.cleared();
            case NATURE -> id == null ? null : new NatureChange(id);
            case ABILITY -> new AbilityChange(request.choice());
            case TERA -> id == null ? null : new TeraChange(id);
            case TEACH_MOVE -> new TeachMove(request.choice());
            case BUILDER -> null;
        };
        return Optional.ofNullable(change);
    }

    private static List<Choice> natures() {
        return Natures.INSTANCE.all().stream()
                .sorted(Comparator.comparing((Nature nature) -> nature.getName().toString()))
                .map(nature -> new Choice(nature.getName().toString(), nature.getDisplayName(),
                        statIndex(nature.getIncreasedStat()), statIndex(nature.getDecreasedStat()), false))
                .toList();
    }

    private static int statIndex(Stat stat) {
        return stat == null ? -1 : Stats6.ALL.indexOf(stat);
    }

    static PokemonEntry entry(Pokemon pokemon) {
        MutableComponent species = pokemon.getSpecies().getTranslatedName();
        Component nickname = pokemon.getNickname();
        List<Integer> ivs = Stats6.ALL.stream().map(stat -> pokemon.getIvs().getEffectiveBattleIV(stat)).toList();
        List<Integer> evs = Stats6.ALL.stream().map(stat -> pokemon.getEvs().getOrDefault(stat)).toList();
        List<Choice> abilities = new ArrayList<>();
        for (PotentialAbility potential : pokemon.getForm().getAbilities()) {
            String id = potential.getTemplate().getName();
            if (abilities.stream().noneMatch(choice -> choice.id().equals(id))) {
                abilities.add(new Choice(id, potential.getTemplate().getDisplayName(), -1, -1,
                        potential instanceof HiddenAbility));
            }
        }
        return new PokemonEntry(pokemon.getUuid(), nickname == null ? species : nickname, species,
                pokemon.getLevel(), ivs, evs, pokemon.getEffectiveNature().getName().toString(),
                pokemon.getAbility().getName(), pokemon.getTeraType().getId().toString(), abilities,
                PokemonIcons.of(pokemon),
                pokemon.getSpecies().getResourceIdentifier().toString(), List.copyOf(pokemon.getAspects()));
    }
}
