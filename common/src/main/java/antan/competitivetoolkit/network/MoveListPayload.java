package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.selection.MoveOption;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record MoveListPayload(UUID pokemonId, List<MoveOption> moves) implements CustomPacketPayload {
    public static final Type<MoveListPayload> TYPE = new Type<>(CompetitiveToolkit.id("move_list"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MoveListPayload> CODEC =
            StreamCodec.of((buffer, payload) -> payload.write(buffer), MoveListPayload::read);

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeUUID(pokemonId);
        buffer.writeVarInt(moves.size());
        moves.forEach(move -> move.write(buffer));
    }

    private static MoveListPayload read(RegistryFriendlyByteBuf buffer) {
        UUID pokemonId = buffer.readUUID();
        int count = buffer.readVarInt();
        List<MoveOption> moves = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            moves.add(MoveOption.read(buffer));
        }
        return new MoveListPayload(pokemonId, List.copyOf(moves));
    }

    @Override
    public Type<MoveListPayload> type() {
        return TYPE;
    }
}
