package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.builds.SavedBuild;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;
import java.util.UUID;

public record BuildsPayload(UUID pokemonId, List<SavedBuild> builds) implements CustomPacketPayload {
    public static final Type<BuildsPayload> TYPE = new Type<>(CompetitiveToolkit.id("builds"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BuildsPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeUUID(payload.pokemonId());
                Buffers.writeList(buffer, payload.builds(), (target, build) -> build.write(target));
            },
            buffer -> new BuildsPayload(buffer.readUUID(),
                    Buffers.readList(buffer, source -> SavedBuild.read(source))));

    @Override
    public Type<BuildsPayload> type() {
        return TYPE;
    }
}
