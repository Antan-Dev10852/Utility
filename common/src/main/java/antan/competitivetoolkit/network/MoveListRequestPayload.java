package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

import java.util.UUID;

public record MoveListRequestPayload(InteractionHand hand, UUID pokemonId) implements CustomPacketPayload {
    public static final Type<MoveListRequestPayload> TYPE = new Type<>(CompetitiveToolkit.id("move_list_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MoveListRequestPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeEnum(payload.hand());
                buffer.writeUUID(payload.pokemonId());
            },
            buffer -> new MoveListRequestPayload(buffer.readEnum(InteractionHand.class), buffer.readUUID()));

    @Override
    public Type<MoveListRequestPayload> type() {
        return TYPE;
    }
}
