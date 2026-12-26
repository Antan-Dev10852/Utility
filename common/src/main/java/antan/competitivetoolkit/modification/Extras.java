package antan.competitivetoolkit.modification;

import net.minecraft.network.FriendlyByteBuf;

public record Extras(int dynamaxLevel, int gigantamax, int friendship, String gender, String ball) {
    private static final int MAX_TEXT = 128;

    public static Extras none() {
        return new Extras(-1, -1, -1, "", "");
    }

    public boolean isEmpty() {
        return equals(none());
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(dynamaxLevel);
        buffer.writeVarInt(gigantamax);
        buffer.writeVarInt(friendship);
        buffer.writeUtf(gender, MAX_TEXT);
        buffer.writeUtf(ball, MAX_TEXT);
    }

    public static Extras read(FriendlyByteBuf buffer) {
        return new Extras(buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                buffer.readUtf(MAX_TEXT), buffer.readUtf(MAX_TEXT));
    }
}
