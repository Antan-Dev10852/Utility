package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.selection.BuilderDetails;
import antan.competitivetoolkit.selection.PokemonEntry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record BuilderPayload(BuilderDetails details, PokemonEntry entry) implements CustomPacketPayload {
    public static final Type<BuilderPayload> TYPE = new Type<>(CompetitiveToolkit.id("builder"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BuilderPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> {
                payload.details().write(buffer);
                payload.entry().write(buffer);
            },
            buffer -> new BuilderPayload(BuilderDetails.read(buffer), PokemonEntry.read(buffer)));

    @Override
    public Type<BuilderPayload> type() {
        return TYPE;
    }
}
