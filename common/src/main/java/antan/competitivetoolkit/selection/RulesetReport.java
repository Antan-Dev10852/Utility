package antan.competitivetoolkit.selection;

import antan.competitivetoolkit.network.Buffers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;

import java.util.List;

public record RulesetReport(String name, List<Component> issues, List<Component> teamIssues) {
    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeUtf(name);
        Buffers.writeComponents(buffer, issues);
        Buffers.writeComponents(buffer, teamIssues);
    }

    public static RulesetReport read(RegistryFriendlyByteBuf buffer) {
        return new RulesetReport(buffer.readUtf(), Buffers.readComponents(buffer), Buffers.readComponents(buffer));
    }
}
