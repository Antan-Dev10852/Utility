package antan.competitivetoolkit.selection;

import antan.competitivetoolkit.network.Buffers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.UUID;

public record PokemonEntry(UUID id, Component name, Component species, int level, List<Integer> ivs,
                           List<Integer> evs, String natureId, String abilityId, String teraId,
                           List<Choice> abilities, ItemStack icon, String speciesId, List<String> aspects) {
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeUUID(id);
        ComponentSerialization.STREAM_CODEC.encode(buffer, name);
        ComponentSerialization.STREAM_CODEC.encode(buffer, species);
        buffer.writeVarInt(level);
        Buffers.writeNumbers(buffer, ivs);
        Buffers.writeNumbers(buffer, evs);
        buffer.writeUtf(natureId);
        buffer.writeUtf(abilityId);
        buffer.writeUtf(teraId);
        Buffers.writeList(buffer, abilities, (target, choice) -> choice.write(target));
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, icon);
        buffer.writeUtf(speciesId);
        Buffers.writeList(buffer, aspects, (target, aspect) -> target.writeUtf(aspect));
    }

    public static PokemonEntry read(RegistryFriendlyByteBuf buffer) {
        return new PokemonEntry(buffer.readUUID(),
                ComponentSerialization.STREAM_CODEC.decode(buffer),
                ComponentSerialization.STREAM_CODEC.decode(buffer),
                buffer.readVarInt(),
                Buffers.readNumbers(buffer),
                Buffers.readNumbers(buffer),
                buffer.readUtf(),
                buffer.readUtf(),
                buffer.readUtf(),
                Buffers.readList(buffer, source -> Choice.read(source)),
                ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer),
                buffer.readUtf(),
                Buffers.readList(buffer, source -> source.readUtf()));
    }
}
