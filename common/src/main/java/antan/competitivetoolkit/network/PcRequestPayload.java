package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

public record PcRequestPayload(InteractionHand hand, int box) implements CustomPacketPayload {
    public static final Type<PcRequestPayload> TYPE = new Type<>(CompetitiveToolkit.id("pc_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PcRequestPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeEnum(payload.hand());
                buffer.writeVarInt(payload.box());
            },
            buffer -> new PcRequestPayload(buffer.readEnum(InteractionHand.class), buffer.readVarInt()));

    @Override
    public Type<PcRequestPayload> type() {
        return TYPE;
    }
}
