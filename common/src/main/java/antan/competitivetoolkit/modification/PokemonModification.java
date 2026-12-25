package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import com.cobblemon.mod.common.pokemon.Pokemon;

import java.util.List;

public interface PokemonModification {
    boolean accepts(ToolkitItemId item);

    ModificationResult validate(Pokemon pokemon, ToolkitItemId item, ServerConfig config);

    void apply(Pokemon pokemon, ServerConfig config);

    ChangeType type();

    default List<ChangeType> changedTypes(Pokemon pokemon, ToolkitItemId item, ServerConfig config) {
        return List.of(type());
    }
}
