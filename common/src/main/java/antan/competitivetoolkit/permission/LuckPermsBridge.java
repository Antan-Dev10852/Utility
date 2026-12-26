package antan.competitivetoolkit.permission;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.util.Tristate;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

final class LuckPermsBridge {
    private LuckPermsBridge() {
    }

    static Optional<Boolean> check(ServerPlayer player, String node) {
        try {
            Tristate state = LuckPermsProvider.get()
                    .getPlayerAdapter(ServerPlayer.class)
                    .getPermissionData(player)
                    .checkPermission(node);
            return state == Tristate.UNDEFINED ? Optional.empty() : Optional.of(state.asBoolean());
        } catch (IllegalStateException exception) {
            CompetitiveToolkit.LOGGER.warn("LuckPerms is not ready", exception);
            return Optional.empty();
        }
    }
}
