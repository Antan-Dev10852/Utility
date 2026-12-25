package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

public record ExportRequestPayload(InteractionHand hand) implements CustomPacketPayload {
    public static final Type<ExportRequestPayload> TYPE = new Type<>(CompetitiveToolkit.id("export_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ExportRequestPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeEnum(payload.hand());
            },
            buffer -> new ExportRequestPayload(buffer.readEnum(InteractionHand.class)));

    @Override
    public Type<ExportRequestPayload> type() {
        return TYPE;
    }
}
