package antan.competitivetoolkit.config;

import antan.competitivetoolkit.CompetitiveToolkit;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

public final class ConfigFiles {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ConfigFiles() {
    }

    public static <T extends ValidatedConfig> T load(Path path, Class<T> type, Supplier<T> defaults) {
        if (Files.notExists(path)) {
            T config = validated(defaults.get());
            save(path, config);
            return config;
        }
        try {
            T config = GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), type);
            if (config != null) {
                T result = validated(config);
                save(path, result);
                return result;
            }
            CompetitiveToolkit.LOGGER.error("Config {} is empty, using defaults", path);
        } catch (IOException | JsonParseException exception) {
            CompetitiveToolkit.LOGGER.error("Could not read config {}, using defaults", path, exception);
        }
        return validated(defaults.get());
    }

    public static String toJson(ValidatedConfig config) {
        return GSON.toJson(config);
    }

    public static <T extends ValidatedConfig> T fromJson(String json, Class<T> type, Supplier<T> defaults) {
        try {
            T config = GSON.fromJson(json, type);
            if (config != null) {
                return validated(config);
            }
        } catch (JsonParseException exception) {
            CompetitiveToolkit.LOGGER.error("Received invalid config data", exception);
        }
        return validated(defaults.get());
    }

    private static <T extends ValidatedConfig> T validated(T config) {
        config.validate();
        return config;
    }

    private static void save(Path path, ValidatedConfig config) {
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(config), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            CompetitiveToolkit.LOGGER.error("Could not write config {}", path, exception);
        }
    }
}
