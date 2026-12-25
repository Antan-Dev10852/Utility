package antan.competitivetoolkit.network;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.content.ToolkitItemId;
import antan.competitivetoolkit.selection.Choice;
import antan.competitivetoolkit.selection.PokemonEntry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;

import java.util.ArrayList;
import java.util.List;

public record OpenSelectionPayload(InteractionHand hand, ToolkitItemId item, List<Choice> natures,
                                   List<PokemonEntry> pokemon) implements CustomPacketPayload {
    public static final Type<OpenSelectionPayload> TYPE = new Type<>(CompetitiveToolkit.id("open_selection"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenSelectionPayload> CODEC =
            StreamCodec.of((buffer, payload) -> payload.write(buffer), OpenSelectionPayload::read);

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeEnum(hand);
        buffer.writeEnum(item);
        buffer.writeVarInt(natures.size());
        natures.forEach(choice -> choice.write(buffer));
        buffer.writeVarInt(pokemon.size());
        pokemon.forEach(entry -> entry.write(buffer));
    }

    private static OpenSelectionPayload read(RegistryFriendlyByteBuf buffer) {
        InteractionHand hand = buffer.readEnum(InteractionHand.class);
        ToolkitItemId item = buffer.readEnum(ToolkitItemId.class);
        int natureCount = buffer.readVarInt();
        List<Choice> natures = new ArrayList<>();
        for (int index = 0; index < natureCount; index++) {
            natures.add(Choice.read(buffer));
        }
        int pokemonCount = buffer.readVarInt();
        List<PokemonEntry> pokemon = new ArrayList<>();
        for (int index = 0; index < pokemonCount; index++) {
            pokemon.add(PokemonEntry.read(buffer));
        }
        return new OpenSelectionPayload(hand, item, List.copyOf(natures), List.copyOf(pokemon));
    }

    @Override
    public Type<OpenSelectionPayload> type() {
        return TYPE;
    }
}
