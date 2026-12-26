package antan.competitivetoolkit.builds;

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
import java.util.UUID;

public final class BuildLibrary extends SavedData {
    private static final String NAME = "competitivetoolkit_builds";

    private final Map<UUID, List<SavedBuild>> builds = new HashMap<>();

    public static BuildLibrary get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(BuildLibrary::new, BuildLibrary::load, null), NAME);
    }

    public List<SavedBuild> builds(UUID player, String species) {
        return builds.getOrDefault(player, List.of()).stream()
                .filter(build -> build.species().equals(species))
                .toList();
    }

    public boolean store(UUID player, SavedBuild build, int limit) {
        List<SavedBuild> list = builds.computeIfAbsent(player, key -> new ArrayList<>());
        for (int index = 0; index < list.size(); index++) {
            if (matches(list.get(index), build.species(), build.name())) {
                list.set(index, build);
                setDirty();
                return true;
            }
        }
        if (list.size() >= limit) {
            return false;
        }
        list.add(build);
        setDirty();
        return true;
    }

    public void remove(UUID player, String species, String name) {
        List<SavedBuild> list = builds.get(player);
        if (list != null && list.removeIf(build -> matches(build, species, name))) {
            setDirty();
        }
    }

    private static boolean matches(SavedBuild build, String species, String name) {
        return build.species().equals(species) && build.name().equalsIgnoreCase(name);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag players = new CompoundTag();
        builds.forEach((player, list) -> {
            ListTag values = new ListTag();
            list.forEach(build -> values.add(build.save()));
            players.put(player.toString(), values);
        });
        tag.put("players", players);
        return tag;
    }

    private static BuildLibrary load(CompoundTag tag, HolderLookup.Provider registries) {
        BuildLibrary library = new BuildLibrary();
        CompoundTag players = tag.getCompound("players");
        for (String key : players.getAllKeys()) {
            ListTag values = players.getList(key, Tag.TAG_COMPOUND);
            List<SavedBuild> list = new ArrayList<>();
            for (int index = 0; index < values.size(); index++) {
                list.add(SavedBuild.load(values.getCompound(index)));
            }
            library.builds.put(UUID.fromString(key), list);
        }
        return library;
    }
}
