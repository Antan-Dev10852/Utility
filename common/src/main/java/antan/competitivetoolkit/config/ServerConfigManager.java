package antan.competitivetoolkit.config;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.network.ToolkitNetwork;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.platform.Platform;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ServerConfigManager {
    private static final String FILE_NAME = CompetitiveToolkit.MOD_ID + "-server.json";
    private static volatile ServerConfig active = defaults();

    private ServerConfigManager() {
    }

    public static void register() {
        LifecycleEvent.SERVER_BEFORE_START.register(ServerConfigManager::load);
        LifecycleEvent.SERVER_STOPPED.register(server -> active = defaults());
        PlayerEvent.PLAYER_JOIN.register(player -> ToolkitNetwork.syncConfig(player, active));
    }

    public static ServerConfig get() {
        return active;
    }

    public static void reload(MinecraftServer server) {
        load(server);
        server.getPlayerList().getPlayers().forEach(player -> ToolkitNetwork.syncConfig(player, active));
    }

    private static void load(MinecraftServer server) {
        Path worldFile = server.getWorldPath(LevelResource.ROOT).resolve("serverconfig").resolve(FILE_NAME);
        Path file = Files.exists(worldFile) ? worldFile : Platform.getConfigFolder().resolve(FILE_NAME);
        active = ConfigFiles.load(file, ServerConfig.class, ServerConfig::new);
    }

    private static ServerConfig defaults() {
        ServerConfig config = new ServerConfig();
        config.validate();
        return config;
    }
}
