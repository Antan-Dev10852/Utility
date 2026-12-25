package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.modification.ModificationResult;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ChangeResultPayload(ModificationResult result) implements CustomPacketPayload {
    public static final Type<ChangeResultPayload> TYPE = new Type<>(CompetitiveToolkit.id("change_result"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ChangeResultPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> buffer.writeEnum(payload.result()),
            buffer -> new ChangeResultPayload(buffer.readEnum(ModificationResult.class)));

    @Override
    public Type<ChangeResultPayload> type() {
        return TYPE;
    }
}
