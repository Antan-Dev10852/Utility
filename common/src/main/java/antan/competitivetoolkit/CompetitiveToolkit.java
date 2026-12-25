package antan.competitivetoolkit;

import antan.competitivetoolkit.config.ServerConfigManager;
import antan.competitivetoolkit.modification.ModificationService;
import antan.competitivetoolkit.network.ToolkitNetwork;
import antan.competitivetoolkit.registry.ToolkitRegistries;
import antan.competitivetoolkit.selection.ToolkitSessions;
import antan.competitivetoolkit.server.RecipeFilter;
import antan.competitivetoolkit.server.ToolkitCommands;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CompetitiveToolkit {
    public static final String MOD_ID = "competitivetoolkit";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private CompetitiveToolkit() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void init() {
        ToolkitRegistries.register();
        ToolkitNetwork.register();
        ServerConfigManager.register();
        ModificationService.register();
        ToolkitSessions.register();
        RecipeFilter.register();
        ToolkitCommands.register();
    }
}
