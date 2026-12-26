package antan.competitivetoolkit.modification;

import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;

public record BuildPlan(List<Integer> ivs, List<Integer> evs, String nature, String ability, String tera,
                        List<SlotMove> moves, int level, Extras extras) {
    private static final int MAX_TEXT = 128;

    public record SlotMove(int slot, String move) {
    }

    public static BuildPlan empty() {
        return new BuildPlan(List.of(), List.of(), "", "", "", List.of(), 0, Extras.none());
    }

    public boolean isEmpty() {
        return ivs.isEmpty() && evs.isEmpty() && nature.isEmpty() && ability.isEmpty() && tera.isEmpty()
                && moves.isEmpty() && level == 0 && extras.isEmpty();
    }

    public void write(FriendlyByteBuf buffer) {
        writeNumbers(buffer, ivs);
        writeNumbers(buffer, evs);
        buffer.writeUtf(nature, MAX_TEXT);
        buffer.writeUtf(ability, MAX_TEXT);
        buffer.writeUtf(tera, MAX_TEXT);
        buffer.writeVarInt(moves.size());
        for (SlotMove move : moves) {
            buffer.writeVarInt(move.slot());
            buffer.writeUtf(move.move(), MAX_TEXT);
        }
        buffer.writeVarInt(level);
        extras.write(buffer);
    }

    public static BuildPlan read(FriendlyByteBuf buffer) {
        List<Integer> ivs = readNumbers(buffer);
        List<Integer> evs = readNumbers(buffer);
        String nature = buffer.readUtf(MAX_TEXT);
        String ability = buffer.readUtf(MAX_TEXT);
        String tera = buffer.readUtf(MAX_TEXT);
        int count = bounded(buffer.readVarInt(), MoveReplacement.MOVE_SLOTS);
        List<SlotMove> moves = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            moves.add(new SlotMove(buffer.readVarInt(), buffer.readUtf(MAX_TEXT)));
        }
        return new BuildPlan(ivs, evs, nature, ability, tera, List.copyOf(moves), buffer.readVarInt(), Extras.read(buffer));
    }

    private static void writeNumbers(FriendlyByteBuf buffer, List<Integer> numbers) {
        buffer.writeVarInt(numbers.size());
        numbers.forEach(buffer::writeVarInt);
    }

    private static List<Integer> readNumbers(FriendlyByteBuf buffer) {
        int count = bounded(buffer.readVarInt(), Stats6.COUNT);
        List<Integer> numbers = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            numbers.add(buffer.readVarInt());
        }
        return List.copyOf(numbers);
    }

    private static int bounded(int count, int maximum) {
        if (count < 0 || count > maximum) {
            throw new IllegalArgumentException("Invalid list size: " + count);
        }
        return count;
    }
}
