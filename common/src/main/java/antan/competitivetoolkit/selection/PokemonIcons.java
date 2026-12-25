package antan.competitivetoolkit.selection;

import com.cobblemon.mod.common.item.PokemonItem;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector4f;

public final class PokemonIcons {
    private PokemonIcons() {
    }

    public static ItemStack of(Pokemon pokemon) {
        return PokemonItem.from(pokemon, 1, new Vector4f(1.0F, 1.0F, 1.0F, 1.0F));
    }
}
