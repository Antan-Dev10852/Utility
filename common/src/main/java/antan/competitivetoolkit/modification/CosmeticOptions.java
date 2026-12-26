package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.config.ServerConfig;
import com.cobblemon.mod.common.item.PokeBallItem;
import com.cobblemon.mod.common.pokeball.PokeBall;
import com.cobblemon.mod.common.pokemon.Gender;
import com.cobblemon.mod.common.pokemon.Pokemon;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CosmeticOptions {
    private CosmeticOptions() {
    }

    public static Map<String, PokeBall> balls(ServerConfig config) {
        Map<String, PokeBall> balls = new LinkedHashMap<>();
        BuiltInRegistries.ITEM.forEach(item -> {
            if (item instanceof PokeBallItem ball) {
                String id = ball.getPokeBall().getName().toString();
                if (!config.ballBlacklist().contains(id)) {
                    balls.put(id, ball.getPokeBall());
                }
            }
        });
        return balls;
    }

    public static List<String> genders(Pokemon pokemon) {
        float ratio = pokemon.getForm().getMaleRatio();
        if (ratio > 0.0F && ratio < 1.0F) {
            return List.of(id(Gender.MALE), id(Gender.FEMALE));
        }
        return List.of(id(pokemon.getGender()));
    }

    public static String id(Gender gender) {
        return gender.name().toLowerCase(Locale.ROOT);
    }
}
