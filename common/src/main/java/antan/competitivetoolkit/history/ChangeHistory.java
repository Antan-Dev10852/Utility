package antan.competitivetoolkit.history;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class ChangeHistory extends SavedData {
    private static final String NAME = "competitivetoolkit_history";

    private final Map<UUID, List<HistoryEntry>> entries = new HashMap<>();
    private long nextId = 1;

    public static ChangeHistory get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(ChangeHistory::new, ChangeHistory::load, null), NAME);
    }

    public void record(UUID owner, UUID pokemonId, String species, String actor, PokemonSnapshot before,
                       PokemonSnapshot after, int limit) {
        if (limit <= 0) {
            return;
        }
        List<HistoryEntry> list = entries.computeIfAbsent(owner, key -> new ArrayList<>());
        list.addFirst(new HistoryEntry(nextId++, pokemonId, species, actor, System.currentTimeMillis(),
                before, after));
        while (list.size() > limit) {
            list.removeLast();
        }
        setDirty();
    }

    public List<HistoryEntry> entries(UUID owner) {
        return List.copyOf(entries.getOrDefault(owner, List.of()));
    }

    public Optional<HistoryEntry> entry(UUID owner, long id) {
        return entries(owner).stream().filter(entry -> entry.id() == id).findFirst();
    }

    public void remove(UUID owner, long id) {
        List<HistoryEntry> list = entries.get(owner);
        if (list != null && list.removeIf(entry -> entry.id() == id)) {
            setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLong("nextId", nextId);
        CompoundTag owners = new CompoundTag();
        entries.forEach((owner, list) -> {
            ListTag values = new ListTag();
            list.forEach(entry -> values.add(entry.save()));
            owners.put(owner.toString(), values);
        });
        tag.put("owners", owners);
        return tag;
    }

    private static ChangeHistory load(CompoundTag tag, HolderLookup.Provider registries) {
        ChangeHistory history = new ChangeHistory();
        history.nextId = Math.max(1, tag.getLong("nextId"));
        CompoundTag owners = tag.getCompound("owners");
        for (String key : owners.getAllKeys()) {
            ListTag values = owners.getList(key, Tag.TAG_COMPOUND);
            List<HistoryEntry> list = new ArrayList<>();
            for (int index = 0; index < values.size(); index++) {
                list.add(HistoryEntry.load(values.getCompound(index)));
            }
            history.entries.put(UUID.fromString(key), list);
        }
        return history;
    }
}
