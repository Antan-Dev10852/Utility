package antan.competitivetoolkit.permission;

import antan.competitivetoolkit.CompetitiveToolkit;
import dev.architectury.platform.Platform;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

public final class Permissions {
    private Permissions() {
    }

    public static boolean has(ServerPlayer player, String node, boolean fallback) {
        if (!Platform.isModLoaded("luckperms")) {
            return fallback;
        }
        return LuckPermsBridge.check(player, CompetitiveToolkit.MOD_ID + "." + node).orElse(fallback);
    }

    public static boolean has(CommandSourceStack source, String node, boolean fallback) {
        ServerPlayer player = source.getPlayer();
        return player == null ? fallback : has(player, node, fallback);
    }
}
