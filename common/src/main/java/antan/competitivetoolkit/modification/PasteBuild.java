package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import com.cobblemon.mod.common.api.abilities.PotentialAbility;
import com.cobblemon.mod.common.api.moves.Move;
import com.cobblemon.mod.common.api.pokemon.Natures;
import com.cobblemon.mod.common.api.types.tera.TeraType;
import com.cobblemon.mod.common.api.types.tera.TeraTypes;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public record PasteBuild(BuildPlan plan, List<Component> skipped) {
    public static PasteBuild of(PasteSet set, Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        List<Component> skipped = new ArrayList<>();
        String ability = "";
        for (PotentialAbility potential : pokemon.getForm().getAbilities()) {
            String name = potential.getTemplate().getName();
            if (PasteSet.id(name).equals(set.ability())) {
                ability = name;
            }
        }
        if (ability.isEmpty() && !set.ability().isEmpty()) {
            skipped.add(Component.literal(set.ability()));
        }
        String nature = "";
        if (!set.nature().isEmpty()) {
            ResourceLocation id = ResourceLocation.tryParse("cobblemon:" + set.nature());
            if (id != null && Natures.INSTANCE.getNature(id) != null) {
                nature = id.toString();
            } else {
                skipped.add(Component.literal(set.nature()));
            }
        }
        String tera = "";
        if (!set.tera().isEmpty()) {
            TeraType type = TeraTypes.get(ResourceLocation.fromNamespaceAndPath("cobblemon", set.tera()));
            if (type != null) {
                tera = type.getId().toString();
            } else {
                skipped.add(Component.literal(set.tera()));
            }
        }
        BuildPlan wanted = new BuildPlan(set.ivs(), set.evs(), nature, ability, tera, moves(set, pokemon), set.level(), Extras.none());
        List<PokemonModification> accepted = new ArrayList<>();
        for (PokemonModification part : new BuildModification(wanted).parts()) {
            ModificationResult result = BuildModification.validatePart(part, pokemon, item, config);
            if (result.isSuccess()) {
                accepted.add(part);
            } else if (result != ModificationResult.NO_EFFECT) {
                skipped.add(part instanceof MoveReplacement move
                        ? Component.literal(move.moveName())
                        : result.message());
            }
        }
        return new PasteBuild(filtered(wanted, accepted), List.copyOf(skipped));
    }

    private static BuildPlan filtered(BuildPlan plan, List<PokemonModification> accepted) {
        return new BuildPlan(
                contains(accepted, ChangeType.IVS) ? plan.ivs() : List.of(),
                contains(accepted, ChangeType.EVS) ? plan.evs() : List.of(),
                contains(accepted, ChangeType.NATURE) ? plan.nature() : "",
                contains(accepted, ChangeType.ABILITY) ? plan.ability() : "",
                contains(accepted, ChangeType.TERA) ? plan.tera() : "",
                plan.moves().stream()
                        .filter(move -> accepted.contains(new MoveReplacement(move.slot(), move.move())))
                        .toList(),
                contains(accepted, ChangeType.LEVEL) ? plan.level() : 0,
                Extras.none());
    }

    private static boolean contains(List<PokemonModification> parts, ChangeType type) {
        return parts.stream().anyMatch(part -> part.type() == type);
    }

    private static List<BuildPlan.SlotMove> moves(PasteSet set, Pokemon pokemon) {
        List<String> current = new ArrayList<>(pokemon.getMoveSet().getMoves().stream().map(Move::getName).toList());
        List<BuildPlan.SlotMove> moves = new ArrayList<>();
        for (String wanted : set.moves()) {
            if (current.contains(wanted)) {
                continue;
            }
            int slot = 0;
            while (slot < current.size() && set.moves().contains(current.get(slot))) {
                slot++;
            }
            if (slot >= MoveReplacement.MOVE_SLOTS) {
                break;
            }
            if (slot < current.size()) {
                current.set(slot, wanted);
            } else {
                current.add(wanted);
            }
            moves.add(new BuildPlan.SlotMove(slot, wanted));
        }
        return moves;
    }
}
