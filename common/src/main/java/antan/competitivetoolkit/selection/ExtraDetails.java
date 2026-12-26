package antan.competitivetoolkit.selection;

import antan.competitivetoolkit.modification.Extras;
import antan.competitivetoolkit.network.Buffers;
import net.minecraft.network.RegistryFriendlyByteBuf;

import java.util.List;

public record ExtraDetails(Extras current, int maxDynamaxLevel, boolean dynamax, boolean gigantamax,
                           List<String> genders, List<String> balls) {
    public void write(RegistryFriendlyByteBuf buffer) {
        current.write(buffer);
        buffer.writeVarInt(maxDynamaxLevel);
        buffer.writeBoolean(dynamax);
        buffer.writeBoolean(gigantamax);
        Buffers.writeList(buffer, genders, (target, value) -> target.writeUtf(value));
        Buffers.writeList(buffer, balls, (target, value) -> target.writeUtf(value));
    }

    public static ExtraDetails read(RegistryFriendlyByteBuf buffer) {
        return new ExtraDetails(Extras.read(buffer), buffer.readVarInt(), buffer.readBoolean(),
                buffer.readBoolean(), Buffers.readList(buffer, source -> source.readUtf()),
                Buffers.readList(buffer, source -> source.readUtf()));
    }
}
