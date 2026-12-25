package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.client.ModelPreview;
import antan.competitivetoolkit.network.OpenSelectionPayload;
import antan.competitivetoolkit.selection.PokemonEntry;
import net.minecraft.Util;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

record PartyView(OpenSelectionPayload data, List<PokemonEntry> pokemon, List<ModelPreview> previews,
                 long openedAt) {
    static final int SLOTS = 6;

    static PartyView of(OpenSelectionPayload data) {
        return new PartyView(data, new ArrayList<>(data.pokemon()), Stream.generate(() -> new ModelPreview(false)).limit(SLOTS).toList(),
                Util.getMillis());
    }

    void update(PokemonEntry updated) {
        pokemon.replaceAll(member -> member.id().equals(updated.id()) ? updated : member);
    }
}
