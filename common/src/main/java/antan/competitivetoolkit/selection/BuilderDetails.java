package antan.competitivetoolkit.selection;

import antan.competitivetoolkit.network.Buffers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.UUID;

public record BuilderDetails(UUID pokemonId, String form, String originalTrainer, ItemStack heldItem,
                             List<Integer> baseStats, boolean singleHp, List<BuilderMove> moves,
                             List<RulesetReport> reports, List<String> currentMoves, int remaining,
                             boolean claimed, ExtraDetails extras) {
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeUUID(pokemonId);
        buffer.writeUtf(form);
        buffer.writeUtf(originalTrainer);
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, heldItem);
        Buffers.writeNumbers(buffer, baseStats);
        buffer.writeBoolean(singleHp);
        Buffers.writeList(buffer, moves, (target, move) -> move.write(target));
        Buffers.writeList(buffer, reports, (target, report) -> report.write(target));
        Buffers.writeList(buffer, currentMoves, (target, move) -> target.writeUtf(move));
        buffer.writeVarInt(remaining);
        buffer.writeBoolean(claimed);
        extras.write(buffer);
    }

    public static BuilderDetails read(RegistryFriendlyByteBuf buffer) {
        return new BuilderDetails(buffer.readUUID(), buffer.readUtf(), buffer.readUtf(),
                ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer),
                Buffers.readNumbers(buffer),
                buffer.readBoolean(),
                Buffers.readList(buffer, source -> BuilderMove.read(source)),
                Buffers.readList(buffer, source -> RulesetReport.read(source)),
                Buffers.readList(buffer, source -> source.readUtf()),
                buffer.readVarInt(),
                buffer.readBoolean(),
                ExtraDetails.read(buffer));
    }
}
