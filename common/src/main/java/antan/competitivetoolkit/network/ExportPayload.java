package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ExportPayload(String text) implements CustomPacketPayload {
    private static final int MAX_LENGTH = 32767;
    public static final Type<ExportPayload> TYPE = new Type<>(CompetitiveToolkit.id("export"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ExportPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeUtf(payload.text(), MAX_LENGTH);
            },
            buffer -> new ExportPayload(buffer.readUtf(MAX_LENGTH)));

    @Override
    public Type<ExportPayload> type() {
        return TYPE;
    }
}
