package antan.competitivetoolkit.selection;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.config.ServerConfigManager;
import antan.competitivetoolkit.content.ToolkitItemId;
import antan.competitivetoolkit.item.ToolkitItem;
import antan.competitivetoolkit.modification.BuildModification;
import antan.competitivetoolkit.modification.BuildPlan;
import antan.competitivetoolkit.modification.BuilderCharges;
import antan.competitivetoolkit.modification.ModificationResult;
import antan.competitivetoolkit.modification.ModificationService;
import antan.competitivetoolkit.modification.PasteBuild;
import antan.competitivetoolkit.modification.PasteSet;
import antan.competitivetoolkit.network.ImportRequestPayload;
import antan.competitivetoolkit.network.ImportResultPayload;
import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.architectury.networking.NetworkManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class PasteImportService {
    private static final String PREFIX = "message.competitivetoolkit.import_";

    private PasteImportService() {
    }

    public static void handle(ServerPlayer player, ImportRequestPayload request) {
        if (!(player.getItemInHand(request.hand()).getItem() instanceof ToolkitItem item)
                || !item.toolkitId().isBuilder()) {
            return;
        }
        ToolkitSessions.owner(player).ifPresent(owner ->
                process(player, owner, request, item.toolkitId()));
    }

    private static void process(ServerPlayer player, ServerPlayer owner, ImportRequestPayload request,
                                ToolkitItemId item) {
        ServerConfig config = ServerConfigManager.get();
        ItemStack stack = player.getItemInHand(request.hand());
        List<PasteSet> sets = PasteSet.parse(request.text());
        List<Component> lines = new ArrayList<>();
        List<PokemonEntry> updated = new ArrayList<>();
        List<Pokemon> available = new ArrayList<>();
        Cobblemon.INSTANCE.getStorage().getParty(owner).forEach(available::add);
        boolean onCooldown = ModificationService.isOnCooldown(player);
        int free = item.isLimitedBuilder()
                ? item.builderCapacity() - BuilderCharges.used(stack)
                : Integer.MAX_VALUE;
        int totalCost = 0;
        int ready = 0;
        for (PasteSet set : sets) {
            Pokemon target = match(available, PasteSet.id(set.species()));
            if (target == null) {
                lines.add(Component.translatable(PREFIX + "missing", set.species()));
                continue;
            }
            available.remove(target);
            Component name = target.getSpecies().getTranslatedName();
            PasteBuild build = PasteBuild.of(set, target, item, config);
            BuildModification modification = new BuildModification(build.plan());
            ModificationResult result = modification.validate(target, item, config);
            if (ModificationService.isBlacklisted(target, config)) {
                result = ModificationResult.SPECIES_BLACKLISTED;
            } else if (result.isSuccess() && !BuilderCharges.claimed(stack, target.getUuid()) && !request.apply()) {
                if (free > 0) {
                    free--;
                } else {
                    result = ModificationResult.DEVICE_FULL;
                }
            }
            if (request.apply()) {
                if (result.isSuccess()) {
                    result = onCooldown ? ModificationResult.ON_COOLDOWN : ModificationService.executeBatched(
                            player, owner, target.getUuid(), request.hand(), modification);
                }
                lines.add(Component.translatable(PREFIX + "line", name, result.message()));
                updated.add(SelectionService.entry(target));
            } else {
                MutableComponent header = Component.translatable(PREFIX + "line", name, result.isSuccess()
                        ? Component.translatable(PREFIX + "ready")
                        : result.message());
                lines.add(header.withStyle(ChatFormatting.AQUA));
                if (result.isSuccess()) {
                    describe(lines, build.plan());
                    totalCost += ModificationService.cost(target, item, modification, config);
                    ready++;
                }
            }
            if (!build.skipped().isEmpty()) {
                MutableComponent skipped = Component.translatable(PREFIX + "skipped");
                build.skipped().forEach(part -> skipped.append(" ").append(part));
                lines.add(skipped.withStyle(ChatFormatting.GOLD));
            }
        }
        if (sets.isEmpty()) {
            lines.add(Component.translatable(PREFIX + "invalid"));
        }
        if (!request.apply() && ready > 0) {
            lines.add(Component.translatable(PREFIX + "cost",
                    player.getAbilities().instabuild ? 0 : totalCost).withStyle(ChatFormatting.GREEN));
        }
        NetworkManager.sendToPlayer(player, new ImportResultPayload(lines, updated, !request.apply() && ready > 0));
    }

    private static void describe(List<Component> lines, BuildPlan plan) {
        if (plan.level() > 0) {
            lines.add(Component.translatable(PREFIX + "level", plan.level()));
        }
        if (!plan.ivs().isEmpty()) {
            lines.add(Component.translatable(PREFIX + "ivs", join(plan.ivs())));
        }
        if (!plan.evs().isEmpty()) {
            lines.add(Component.translatable(PREFIX + "evs", join(plan.evs())));
        }
        if (!plan.nature().isEmpty()) {
            lines.add(Component.translatable(PREFIX + "nature", path(plan.nature())));
        }
        if (!plan.ability().isEmpty()) {
            lines.add(Component.translatable(PREFIX + "ability",
                    Component.translatable("cobblemon.ability." + plan.ability())));
        }
        if (!plan.tera().isEmpty()) {
            lines.add(Component.translatable(PREFIX + "tera",
                    Component.translatable("type.competitivetoolkit." + path(plan.tera()))));
        }
        plan.moves().forEach(move -> lines.add(Component.translatable(PREFIX + "move", move.slot() + 1,
                Component.translatable("cobblemon.move." + move.move()))));
    }

    private static String join(List<Integer> values) {
        return values.stream().map(String::valueOf).collect(Collectors.joining("/"));
    }

    private static String path(String id) {
        return id.substring(id.indexOf(':') + 1);
    }

    private static Pokemon match(List<Pokemon> party, String wanted) {
        for (Pokemon pokemon : party) {
            String species = PasteSet.id(pokemon.getSpecies().getName());
            String form = PasteSet.id(pokemon.getForm().getName());
            boolean base = form.equals("normal") || form.equals(species);
            if (wanted.equals(base ? species : species + form)) {
                return pokemon;
            }
        }
        return null;
    }
}
