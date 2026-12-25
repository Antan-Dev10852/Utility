package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

public record BuilderClosePayload(InteractionHand hand) implements CustomPacketPayload {
    public static final Type<BuilderClosePayload> TYPE = new Type<>(CompetitiveToolkit.id("builder_close"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BuilderClosePayload> CODEC = StreamCodec.of(
            (buffer, payload) -> buffer.writeEnum(payload.hand()),
            buffer -> new BuilderClosePayload(buffer.readEnum(InteractionHand.class)));

    @Override
    public Type<BuilderClosePayload> type() {
        return TYPE;
    }
}
