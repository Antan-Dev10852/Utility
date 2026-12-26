package antan.competitivetoolkit.history;

import net.minecraft.nbt.CompoundTag;

import java.util.UUID;

public record HistoryEntry(long id, UUID pokemonId, String species, String actor, long time,
                           PokemonSnapshot before, PokemonSnapshot after) {
    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("id", id);
        tag.putUUID("pokemon", pokemonId);
        tag.putString("species", species);
        tag.putString("actor", actor);
        tag.putLong("time", time);
        tag.put("before", before.save());
        tag.put("after", after.save());
        return tag;
    }

    public static HistoryEntry load(CompoundTag tag) {
        return new HistoryEntry(tag.getLong("id"), tag.getUUID("pokemon"), tag.getString("species"),
                tag.getString("actor"), tag.getLong("time"), PokemonSnapshot.load(tag.getCompound("before")),
                PokemonSnapshot.load(tag.getCompound("after")));
    }
}
