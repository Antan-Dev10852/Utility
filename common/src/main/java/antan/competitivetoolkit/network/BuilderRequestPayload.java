package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

import java.util.UUID;

public record BuilderRequestPayload(InteractionHand hand, UUID pokemonId) implements CustomPacketPayload {
    public static final Type<BuilderRequestPayload> TYPE = new Type<>(CompetitiveToolkit.id("builder_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BuilderRequestPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeEnum(payload.hand());
                buffer.writeUUID(payload.pokemonId());
            },
            buffer -> new BuilderRequestPayload(buffer.readEnum(InteractionHand.class), buffer.readUUID()));

    @Override
    public Type<BuilderRequestPayload> type() {
        return TYPE;
    }
}
