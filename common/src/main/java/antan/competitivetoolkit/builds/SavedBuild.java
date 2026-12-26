package antan.competitivetoolkit.builds;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public record SavedBuild(String name, String species, String text) {
    public static final int MAX_NAME = 24;
    private static final int MAX_SPECIES = 128;
    private static final int MAX_TEXT = 1024;

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("name", name);
        tag.putString("species", species);
        tag.putString("text", text);
        return tag;
    }

    public static SavedBuild load(CompoundTag tag) {
        return new SavedBuild(tag.getString("name"), tag.getString("species"), tag.getString("text"));
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(name, MAX_NAME);
        buffer.writeUtf(species, MAX_SPECIES);
        buffer.writeUtf(text, MAX_TEXT);
    }

    public static SavedBuild read(FriendlyByteBuf buffer) {
        return new SavedBuild(buffer.readUtf(MAX_NAME), buffer.readUtf(MAX_SPECIES), buffer.readUtf(MAX_TEXT));
    }
}
