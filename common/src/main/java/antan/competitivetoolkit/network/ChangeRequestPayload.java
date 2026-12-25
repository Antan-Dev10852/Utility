package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

import java.util.UUID;

public record ChangeRequestPayload(InteractionHand hand, UUID pokemonId,
                                   String choice) implements CustomPacketPayload {
    public static final Type<ChangeRequestPayload> TYPE = new Type<>(CompetitiveToolkit.id("change_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ChangeRequestPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeEnum(payload.hand());
                buffer.writeUUID(payload.pokemonId());
                buffer.writeUtf(payload.choice(), 256);
            },
            buffer -> new ChangeRequestPayload(buffer.readEnum(InteractionHand.class), buffer.readUUID(),
                    buffer.readUtf(256)));

    @Override
    public Type<ChangeRequestPayload> type() {
        return TYPE;
    }
}
