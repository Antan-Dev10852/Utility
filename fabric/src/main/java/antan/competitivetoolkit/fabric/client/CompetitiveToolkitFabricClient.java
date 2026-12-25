package antan.competitivetoolkit.fabric.client;

import antan.competitivetoolkit.client.CompetitiveToolkitClient;
import net.fabricmc.api.ClientModInitializer;

public final class CompetitiveToolkitFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CompetitiveToolkitClient.init();
    }
}
