package antan.competitivetoolkit.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

public final class Buffers {
    private Buffers() {
    }

    public static <T> void writeList(RegistryFriendlyByteBuf buffer, List<T> values,
                                     BiConsumer<RegistryFriendlyByteBuf, T> writer) {
        buffer.writeVarInt(values.size());
        values.forEach(value -> writer.accept(buffer, value));
    }

    public static <T> List<T> readList(RegistryFriendlyByteBuf buffer,
                                       Function<RegistryFriendlyByteBuf, T> reader) {
        int count = buffer.readVarInt();
        List<T> values = new ArrayList<>();
        for (int index = 0; index < count; index++) {
            values.add(reader.apply(buffer));
        }
        return List.copyOf(values);
    }

    public static void writeNumbers(RegistryFriendlyByteBuf buffer, List<Integer> numbers) {
        writeList(buffer, numbers, (target, number) -> target.writeVarInt(number));
    }

    public static List<Integer> readNumbers(RegistryFriendlyByteBuf buffer) {
        return readList(buffer, source -> source.readVarInt());
    }

    public static void writeComponents(RegistryFriendlyByteBuf buffer, List<Component> components) {
        writeList(buffer, components,
                (target, component) -> ComponentSerialization.STREAM_CODEC.encode(target, component));
    }

    public static List<Component> readComponents(RegistryFriendlyByteBuf buffer) {
        return readList(buffer, source -> ComponentSerialization.STREAM_CODEC.decode(source));
    }
}
