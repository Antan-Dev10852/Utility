package antan.competitivetoolkit.config;

import java.util.LinkedHashSet;
import java.util.Set;

public final class ClientConfig implements ValidatedConfig {
    public enum MoveSort {
        NAME,
        POWER,
        ACCURACY,
        TYPE
    }

    private boolean guiAnimations = true;
    private boolean guiSounds = true;
    private boolean compactMoveList = false;
    private MoveSort moveSort = MoveSort.NAME;
    private Set<String> favoriteMoves = new LinkedHashSet<>();

    @Override
    public void validate() {
        if (moveSort == null) {
            moveSort = MoveSort.NAME;
        }
        if (favoriteMoves == null) {
            favoriteMoves = new LinkedHashSet<>();
        }
        favoriteMoves.removeIf(move -> move == null || move.isBlank());
    }

    public boolean guiAnimations() {
        return guiAnimations;
    }

    public boolean guiSounds() {
        return guiSounds;
    }

    public boolean compactMoveList() {
        return compactMoveList;
    }

    public MoveSort moveSort() {
        return moveSort;
    }

    public boolean isFavorite(String move) {
        return favoriteMoves.contains(move);
    }

    public void toggleCompactMoveList() {
        compactMoveList = !compactMoveList;
    }

    public void cycleMoveSort() {
        moveSort = MoveSort.values()[(moveSort.ordinal() + 1) % MoveSort.values().length];
    }

    public void toggleFavorite(String move) {
        if (!favoriteMoves.remove(move)) {
            favoriteMoves.add(move);
        }
    }
}
