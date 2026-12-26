package antan.competitivetoolkit.compat;

import antan.competitivetoolkit.CompetitiveToolkit;
import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.architectury.platform.Platform;

import java.util.Locale;

public final class MegaShowdownCompat {
    private static final String MOD = "mega_showdown";
    private static final String PACKAGE = "com.github.yajatkaul.mega_showdown.";

    private MegaShowdownCompat() {
    }

    public static boolean dynamaxEnabled() {
        if (!Platform.isModLoaded(MOD)) {
            return false;
        }
        try {
            return Class.forName(PACKAGE + "config.MegaShowdownConfig").getField("dynamax").getBoolean(null);
        } catch (ReflectiveOperationException exception) {
            CompetitiveToolkit.LOGGER.warn("Could not read the Mega Showdown Dynamax setting", exception);
            return false;
        }
    }

    public static int maxDynamaxLevel() {
        return Cobblemon.config.getMaxDynamaxLevel();
    }

    public static boolean canDynamax(Pokemon pokemon) {
        return dynamaxEnabled() && !pokemon.getSpecies().getDynamaxBlocked();
    }

    public static boolean canGigantamax(Pokemon pokemon) {
        return canDynamax(pokemon)
                && (pokemon.getSpecies().getName().toLowerCase(Locale.ROOT).equals("urshifu")
                || pokemon.getSpecies().getForms().stream().anyMatch(form -> form.getLabels().contains("gmax")));
    }

    public static void refresh(Pokemon pokemon) {
        try {
            Class.forName(PACKAGE + "cobblemon.features.GlobalFeatureManager")
                    .getMethod("update", Pokemon.class)
                    .invoke(null, pokemon);
        } catch (ReflectiveOperationException exception) {
            CompetitiveToolkit.LOGGER.warn("Could not refresh Mega Showdown features", exception);
        }
    }
}
