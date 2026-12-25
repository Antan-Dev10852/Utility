package antan.competitivetoolkit.client;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.config.ClientConfig;
import antan.competitivetoolkit.config.ConfigFiles;
import antan.competitivetoolkit.config.ServerConfig;
import dev.architectury.platform.Platform;

public final class ClientConfigState {
    private static ClientConfig client = new ClientConfig();
    private static ServerConfig serverRules = defaultRules();

    private ClientConfigState() {
    }

    public static void load() {
        client = ConfigFiles.load(
                Platform.getConfigFolder().resolve(CompetitiveToolkit.MOD_ID + "-client.json"),
                ClientConfig.class,
                ClientConfig::new);
    }

    public static ClientConfig client() {
        return client;
    }

    public static ServerConfig serverRules() {
        return serverRules;
    }

    public static void acceptServerRules(String json) {
        serverRules = ConfigFiles.fromJson(json, ServerConfig.class, ServerConfig::new);
    }

    public static void resetServerRules() {
        serverRules = defaultRules();
    }

    private static ServerConfig defaultRules() {
        ServerConfig config = new ServerConfig();
        config.validate();
        return config;
    }
}
