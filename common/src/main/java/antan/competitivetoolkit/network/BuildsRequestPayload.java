package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

import java.util.UUID;

public record BuildsRequestPayload(InteractionHand hand, UUID pokemonId, Action action, String name)
        implements CustomPacketPayload {
    public enum Action {
        LIST,
        SAVE,
        DELETE
    }

    private static final int MAX_NAME = 24;
    public static final Type<BuildsRequestPayload> TYPE = new Type<>(CompetitiveToolkit.id("builds_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BuildsRequestPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeEnum(payload.hand());
                buffer.writeUUID(payload.pokemonId());
                buffer.writeEnum(payload.action());
                buffer.writeUtf(payload.name(), MAX_NAME);
            },
            buffer -> new BuildsRequestPayload(buffer.readEnum(InteractionHand.class), buffer.readUUID(),
                    buffer.readEnum(Action.class), buffer.readUtf(MAX_NAME)));

    @Override
    public Type<BuildsRequestPayload> type() {
        return TYPE;
    }
}
