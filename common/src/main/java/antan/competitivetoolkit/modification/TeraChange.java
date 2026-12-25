package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import com.cobblemon.mod.common.api.types.tera.TeraType;
import com.cobblemon.mod.common.api.types.tera.TeraTypes;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

public record TeraChange(ResourceLocation teraId) implements PokemonModification {
    @Override
    public boolean accepts(ToolkitItemId item) {
        return item.isBuilder() || item == ToolkitItemId.TERA_SELECTOR;
    }

    @Override
    public ModificationResult validate(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        TeraType type = TeraTypes.get(teraId);
        if (type == null) {
            return ModificationResult.INVALID_CHOICE;
        }
        if (config.teraBlacklist().contains(pokemon.getSpecies().getName().toLowerCase(Locale.ROOT))) {
            return ModificationResult.SPECIES_BLACKLISTED;
        }
        return pokemon.getTeraType().getId().equals(teraId) ? ModificationResult.NO_EFFECT : ModificationResult.SUCCESS;
    }

    @Override
    public void apply(Pokemon pokemon, ServerConfig config) {
        TeraType type = TeraTypes.get(teraId);
        if (type != null) {
            pokemon.setTeraType(type);
        }
    }

    @Override
    public ChangeType type() {
        return ChangeType.TERA;
    }
}
