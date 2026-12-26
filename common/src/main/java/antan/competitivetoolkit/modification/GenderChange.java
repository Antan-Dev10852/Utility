package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import com.cobblemon.mod.common.pokemon.Gender;
import com.cobblemon.mod.common.pokemon.Pokemon;

import java.util.Locale;

public record GenderChange(String gender) implements PokemonModification {
    @Override
    public boolean accepts(ToolkitItemId item) {
        return item.isBuilder();
    }

    @Override
    public ModificationResult validate(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        if (CosmeticOptions.id(pokemon.getGender()).equals(gender)) {
            return ModificationResult.NO_EFFECT;
        }
        return CosmeticOptions.genders(pokemon).contains(gender)
                ? ModificationResult.SUCCESS
                : ModificationResult.INVALID_CHOICE;
    }

    @Override
    public void apply(Pokemon pokemon, ServerConfig config) {
        pokemon.setGender(Gender.valueOf(gender.toUpperCase(Locale.ROOT)));
    }

    @Override
    public ChangeType type() {
        return ChangeType.GENDER;
    }
}
