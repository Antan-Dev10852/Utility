package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SessionClosePayload(boolean closed) implements CustomPacketPayload {
    public static final Type<SessionClosePayload> TYPE = new Type<>(CompetitiveToolkit.id("session_close"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SessionClosePayload> CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeBoolean(payload.closed());
            },
            buffer -> new SessionClosePayload(buffer.readBoolean()));

    @Override
    public Type<SessionClosePayload> type() {
        return TYPE;
    }
}
