package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ServerConfigPayload(String json) implements CustomPacketPayload {
    public static final Type<ServerConfigPayload> TYPE = new Type<>(CompetitiveToolkit.id("server_config"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ServerConfigPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(262144), ServerConfigPayload::json,
            ServerConfigPayload::new);

    @Override
    public Type<ServerConfigPayload> type() {
        return TYPE;
    }
}
