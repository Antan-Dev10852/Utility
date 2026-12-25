package antan.competitivetoolkit.server;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.config.ServerConfigManager;
import antan.competitivetoolkit.content.ToolkitItemId;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.TickEvent;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class RecipeFilter {
    private static final int INTERVAL_TICKS = 40;
    private static final Map<ResourceLocation, RecipeHolder<?>> REMOVED = new HashMap<>();

    private RecipeFilter() {
    }

    public static void register() {
        LifecycleEvent.SERVER_STARTED.register(RecipeFilter::apply);
        LifecycleEvent.SERVER_STOPPED.register(server -> REMOVED.clear());
        TickEvent.SERVER_POST.register(server -> {
            if (server.getTickCount() % INTERVAL_TICKS == 0) {
                apply(server);
            }
        });
    }

    private static void apply(MinecraftServer server) {
        ServerConfig config = ServerConfigManager.get();
        RecipeManager manager = server.getRecipeManager();
        boolean needed = false;
        for (ToolkitItemId item : ToolkitItemId.values()) {
            ResourceLocation id = CompetitiveToolkit.id(item.path());
            boolean present = manager.byKey(id).isPresent();
            needed |= config.isEnabled(item) ? !present && REMOVED.containsKey(id) : present;
        }
        if (!needed) {
            return;
        }
        Map<ResourceLocation, RecipeHolder<?>> recipes = new LinkedHashMap<>();
        manager.getRecipes().forEach(recipe -> recipes.put(recipe.id(), recipe));
        for (ToolkitItemId item : ToolkitItemId.values()) {
            ResourceLocation id = CompetitiveToolkit.id(item.path());
            if (!config.isEnabled(item)) {
                RecipeHolder<?> removed = recipes.remove(id);
                if (removed != null) {
                    REMOVED.put(id, removed);
                }
            } else if (REMOVED.containsKey(id)) {
                recipes.putIfAbsent(id, REMOVED.remove(id));
            }
        }
        manager.replaceRecipes(recipes.values());
        server.getPlayerList().broadcastAll(new ClientboundUpdateRecipesPacket(manager.getOrderedRecipes()));
    }
}
