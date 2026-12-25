package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

public record ImportRequestPayload(InteractionHand hand, String text, boolean apply) implements CustomPacketPayload {
    public static final int MAX_LENGTH = 8000;
    public static final Type<ImportRequestPayload> TYPE = new Type<>(CompetitiveToolkit.id("import_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ImportRequestPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeEnum(payload.hand());
                buffer.writeUtf(payload.text(), MAX_LENGTH);
                buffer.writeBoolean(payload.apply());
            },
            buffer -> new ImportRequestPayload(buffer.readEnum(InteractionHand.class), buffer.readUtf(MAX_LENGTH),
                    buffer.readBoolean()));

    @Override
    public Type<ImportRequestPayload> type() {
        return TYPE;
    }
}
