package antan.competitivetoolkit.selection;

import net.minecraft.network.FriendlyByteBuf;

public record Choice(String id, String nameKey, int raised, int lowered, boolean hidden) {
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(id);
        buffer.writeUtf(nameKey);
        buffer.writeVarInt(raised + 1);
        buffer.writeVarInt(lowered + 1);
        buffer.writeBoolean(hidden);
    }

    public static Choice read(FriendlyByteBuf buffer) {
        return new Choice(buffer.readUtf(), buffer.readUtf(),
                buffer.readVarInt() - 1, buffer.readVarInt() - 1, buffer.readBoolean());
    }
}
