package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import com.cobblemon.mod.common.api.abilities.PotentialAbility;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.abilities.HiddenAbility;
import net.minecraft.nbt.CompoundTag;

import java.util.Optional;

public record AbilityChange(String abilityName) implements PokemonModification {
    @Override
    public boolean accepts(ToolkitItemId item) {
        return item.isBuilder() || item == ToolkitItemId.ABILITY_SELECTOR || item == ToolkitItemId.MASTER_ABILITY_SELECTOR;
    }

    @Override
    public ModificationResult validate(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        Optional<PotentialAbility> choice = find(pokemon);
        if (choice.isEmpty()) {
            return ModificationResult.INVALID_CHOICE;
        }
        if (pokemon.getAbility().getName().equals(abilityName)) {
            return ModificationResult.NO_EFFECT;
        }
        return choice.get() instanceof HiddenAbility && !config.hiddenAbilityChange()
                ? ModificationResult.HIDDEN_ABILITY_DISABLED
                : ModificationResult.SUCCESS;
    }

    @Override
    public void apply(Pokemon pokemon, ServerConfig config) {
        find(pokemon).ifPresent(choice -> pokemon.updateAbility(choice.getTemplate().create(new CompoundTag())));
    }

    @Override
    public ChangeType type() {
        return ChangeType.ABILITY;
    }

    private Optional<PotentialAbility> find(Pokemon pokemon) {
        for (PotentialAbility potential : pokemon.getForm().getAbilities()) {
            if (potential.getTemplate().getName().equals(abilityName)) {
                return Optional.of(potential);
            }
        }
        return Optional.empty();
    }
}
