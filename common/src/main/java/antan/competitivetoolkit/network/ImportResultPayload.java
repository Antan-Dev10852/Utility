package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.selection.PokemonEntry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

public record ImportResultPayload(List<Component> lines, List<PokemonEntry> updated, boolean confirmable) implements CustomPacketPayload {
    public static final Type<ImportResultPayload> TYPE = new Type<>(CompetitiveToolkit.id("import_result"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ImportResultPayload> CODEC = StreamCodec.of(
            (buffer, payload) -> {
                Buffers.writeComponents(buffer, payload.lines());
                Buffers.writeList(buffer, payload.updated(), (target, entry) -> entry.write(target));
                buffer.writeBoolean(payload.confirmable());
            },
            buffer -> new ImportResultPayload(Buffers.readComponents(buffer),
                    Buffers.readList(buffer, source -> PokemonEntry.read(source)), buffer.readBoolean()));

    @Override
    public Type<ImportResultPayload> type() {
        return TYPE;
    }
}
