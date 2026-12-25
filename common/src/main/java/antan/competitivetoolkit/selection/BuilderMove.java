package antan.competitivetoolkit.selection;

import net.minecraft.network.RegistryFriendlyByteBuf;

public record BuilderMove(MoveOption move, int sources) {
    public static final int CURRENT = 1;
    public static final int STORED = 2;
    public static final int LEVEL = 4;
    public static final int TM = 8;
    public static final int EGG = 16;
    public static final int TUTOR = 32;

    public boolean has(int source) {
        return (sources & source) != 0;
    }

    public void write(RegistryFriendlyByteBuf buffer) {
        move.write(buffer);
        buffer.writeVarInt(sources);
    }

    public static BuilderMove read(RegistryFriendlyByteBuf buffer) {
        return new BuilderMove(MoveOption.read(buffer), buffer.readVarInt());
    }
}
