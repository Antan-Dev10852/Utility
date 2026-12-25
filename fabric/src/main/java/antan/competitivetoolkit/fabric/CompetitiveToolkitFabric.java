package antan.competitivetoolkit.fabric;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.fabricmc.api.ModInitializer;

public final class CompetitiveToolkitFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        CompetitiveToolkit.init();
    }
}
