package antan.competitivetoolkit.selection;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

public record MoveOption(String id, Component name, Component type, Component category, Component description,
                         double power, double accuracy, int pp, String typeId, String categoryId) {
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeUtf(id);
        ComponentSerialization.STREAM_CODEC.encode(buffer, name);
        ComponentSerialization.STREAM_CODEC.encode(buffer, type);
        ComponentSerialization.STREAM_CODEC.encode(buffer, category);
        ComponentSerialization.STREAM_CODEC.encode(buffer, description);
        buffer.writeDouble(power);
        buffer.writeDouble(accuracy);
        buffer.writeVarInt(pp);
        buffer.writeUtf(typeId);
        buffer.writeUtf(categoryId);
    }

    public static MoveOption read(RegistryFriendlyByteBuf buffer) {
        return new MoveOption(buffer.readUtf(),
                ComponentSerialization.STREAM_CODEC.decode(buffer),
                ComponentSerialization.STREAM_CODEC.decode(buffer),
                ComponentSerialization.STREAM_CODEC.decode(buffer),
                ComponentSerialization.STREAM_CODEC.decode(buffer),
                buffer.readDouble(), buffer.readDouble(), buffer.readVarInt(),
                buffer.readUtf(), buffer.readUtf());
    }
}
