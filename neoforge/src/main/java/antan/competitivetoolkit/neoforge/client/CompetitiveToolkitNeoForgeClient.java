package antan.competitivetoolkit.neoforge.client;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.client.CompetitiveToolkitClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = CompetitiveToolkit.MOD_ID, dist = Dist.CLIENT)
public final class CompetitiveToolkitNeoForgeClient {
    public CompetitiveToolkitNeoForgeClient() {
        CompetitiveToolkitClient.init();
    }
}
