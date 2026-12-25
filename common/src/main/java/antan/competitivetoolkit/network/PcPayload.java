package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.selection.PokemonEntry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

public record PcPayload(int box, int boxCount, List<PokemonEntry> pokemon) implements CustomPacketPayload {
    public static final Type<PcPayload> TYPE = new Type<>(CompetitiveToolkit.id("pc"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PcPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> {
                buffer.writeVarInt(payload.box());
                buffer.writeVarInt(payload.boxCount());
                Buffers.writeList(buffer, payload.pokemon(), (target, entry) -> entry.write(target));
            },
            buffer -> new PcPayload(buffer.readVarInt(), buffer.readVarInt(),
                    Buffers.readList(buffer, source -> PokemonEntry.read(source))));

    @Override
    public Type<PcPayload> type() {
        return TYPE;
    }
}
