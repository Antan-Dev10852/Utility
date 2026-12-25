package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.modification.BuildPlan;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

import java.util.UUID;

public record ApplyRequestPayload(InteractionHand hand, UUID pokemonId, BuildPlan plan) implements CustomPacketPayload {
    public static final Type<ApplyRequestPayload> TYPE = new Type<>(CompetitiveToolkit.id("apply_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ApplyRequestPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeEnum(payload.hand());
                buffer.writeUUID(payload.pokemonId());
                payload.plan().write(buffer);
            },
            buffer -> new ApplyRequestPayload(buffer.readEnum(InteractionHand.class), buffer.readUUID(),
                    BuildPlan.read(buffer)));

    @Override
    public Type<ApplyRequestPayload> type() {
        return TYPE;
    }
}
