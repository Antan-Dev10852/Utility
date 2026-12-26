package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public record BuildModification(BuildPlan plan) implements PokemonModification {
    @Override
    public boolean accepts(ToolkitItemId item) {
        return item.isBuilder();
    }

    @Override
    public ModificationResult validate(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        boolean changes = false;
        for (PokemonModification part : parts()) {
            ModificationResult result = validatePart(part, pokemon, item, config);
            if (result.isSuccess()) {
                changes = true;
            } else if (result != ModificationResult.NO_EFFECT) {
                return result;
            }
        }
        return changes ? ModificationResult.SUCCESS : ModificationResult.NO_EFFECT;
    }

    @Override
    public void apply(Pokemon pokemon, ServerConfig config) {
        for (PokemonModification part : parts()) {
            if (validatePart(part, pokemon, ToolkitItemId.POKEBUILDER, config).isSuccess()) {
                part.apply(pokemon, config);
            }
        }
    }

    @Override
    public ChangeType type() {
        return ChangeType.IVS;
    }

    @Override
    public List<ChangeType> changedTypes(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        return parts().stream()
                .filter(part -> validatePart(part, pokemon, item, config).isSuccess())
                .map(PokemonModification::type)
                .distinct()
                .toList();
    }

    public static ModificationResult validatePart(PokemonModification part, Pokemon pokemon, ToolkitItemId item,
                                                  ServerConfig config) {
        ModificationResult result = part.validate(pokemon, item, config);
        return result.isSuccess() && !config.isTabEnabled(part.type()) ? ModificationResult.TAB_DISABLED : result;
    }

    public List<PokemonModification> parts() {
        List<PokemonModification> parts = new ArrayList<>();
        if (plan.level() > 0) {
            parts.add(new LevelChange(plan.level()));
        }
        if (!plan.ivs().isEmpty()) {
            parts.add(new IvDistribution(plan.ivs()));
        }
        if (!plan.evs().isEmpty()) {
            parts.add(new EvDistribution(plan.evs()));
        }
        ResourceLocation nature = plan.nature().isEmpty() ? null : ResourceLocation.tryParse(plan.nature());
        if (nature != null) {
            parts.add(new NatureChange(nature));
        }
        if (!plan.ability().isEmpty()) {
            parts.add(new AbilityChange(plan.ability()));
        }
        ResourceLocation tera = plan.tera().isEmpty() ? null : ResourceLocation.tryParse(plan.tera());
        if (tera != null) {
            parts.add(new TeraChange(tera));
        }
        Extras extras = plan.extras();
        if (extras.dynamaxLevel() >= 0) {
            parts.add(new DynamaxLevelChange(extras.dynamaxLevel()));
        }
        if (extras.gigantamax() >= 0) {
            parts.add(new GigantamaxChange(extras.gigantamax() == 1));
        }
        if (extras.friendship() >= 0) {
            parts.add(new FriendshipChange(extras.friendship()));
        }
        if (!extras.gender().isEmpty()) {
            parts.add(new GenderChange(extras.gender()));
        }
        if (!extras.ball().isEmpty()) {
            parts.add(new BallChange(extras.ball()));
        }
        plan.moves().forEach(move -> parts.add(new MoveReplacement(move.slot(), move.move())));
        return parts;
    }
}
