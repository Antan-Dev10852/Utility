package antan.competitivetoolkit.selection;

import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.PlayerEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class ToolkitSessions {
    private record Session(InteractionHand hand, UUID ownerId) {
    }

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    private ToolkitSessions() {
    }

    public static void register() {
        PlayerEvent.PLAYER_QUIT.register(player -> end(player));
        LifecycleEvent.SERVER_STOPPED.register(server -> SESSIONS.clear());
    }

    public static void start(ServerPlayer actor, InteractionHand hand, ServerPlayer owner) {
        SESSIONS.put(actor.getUUID(), new Session(hand, owner.getUUID()));
    }

    public static void end(ServerPlayer actor) {
        SESSIONS.remove(actor.getUUID());
    }

    public static boolean isUsing(ServerPlayer actor, ItemStack stack) {
        Session session = SESSIONS.get(actor.getUUID());
        return session != null && actor.isAlive() && actor.getItemInHand(session.hand()) == stack;
    }

    public static Optional<ServerPlayer> owner(ServerPlayer actor) {
        Session session = SESSIONS.get(actor.getUUID());
        if (session == null || session.ownerId().equals(actor.getUUID())) {
            return Optional.of(actor);
        }
        return Optional.ofNullable(actor.server.getPlayerList().getPlayer(session.ownerId()));
    }
}
