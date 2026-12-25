package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import com.cobblemon.mod.common.api.pokemon.Natures;
import com.cobblemon.mod.common.pokemon.Nature;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.resources.ResourceLocation;

public record NatureChange(ResourceLocation natureId) implements PokemonModification {
    @Override
    public boolean accepts(ToolkitItemId item) {
        return item.isBuilder() || item == ToolkitItemId.NATURE_SELECTOR || item == ToolkitItemId.MASTER_NATURE_SELECTOR;
    }

    @Override
    public ModificationResult validate(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        Nature nature = Natures.INSTANCE.getNature(natureId);
        if (nature == null) {
            return ModificationResult.INVALID_CHOICE;
        }
        return nature.equals(pokemon.getEffectiveNature())
                ? ModificationResult.NO_EFFECT
                : ModificationResult.SUCCESS;
    }

    @Override
    public void apply(Pokemon pokemon, ServerConfig config) {
        Nature nature = Natures.INSTANCE.getNature(natureId);
        if (nature != null) {
            pokemon.setMintedNature(nature.equals(pokemon.getNature()) ? null : nature);
        }
    }

    @Override
    public ChangeType type() {
        return ChangeType.NATURE;
    }
}
