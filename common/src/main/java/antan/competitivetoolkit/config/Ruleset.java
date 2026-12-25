package antan.competitivetoolkit.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Ruleset {
    private int maxLevel = 100;
    private int maxEvTotal = ServerConfig.MAX_EV_TOTAL;
    private boolean speciesClause = true;
    private boolean itemClause = true;
    private List<String> bannedSpecies = new ArrayList<>();
    private List<String> bannedMoves = new ArrayList<>(List.of("fissure", "sheercold", "horndrill", "guillotine"));
    private List<String> bannedAbilities = new ArrayList<>();
    private List<String> bannedItems = new ArrayList<>();

    public void validate() {
        maxLevel = Math.clamp(maxLevel, 1, 100);
        maxEvTotal = Math.clamp(maxEvTotal, 0, 1530);
        bannedSpecies = normalize(bannedSpecies);
        bannedMoves = normalize(bannedMoves);
        bannedAbilities = normalize(bannedAbilities);
        bannedItems = normalize(bannedItems);
    }

    static List<String> normalize(List<String> values) {
        List<String> result = new ArrayList<>();
        if (values != null) {
            for (String value : values) {
                if (value != null && !value.isBlank()) {
                    result.add(value.strip().toLowerCase(Locale.ROOT));
                }
            }
        }
        return result;
    }

    public boolean speciesClause() {
        return speciesClause;
    }

    public boolean itemClause() {
        return itemClause;
    }

    public int maxLevel() {
        return maxLevel;
    }

    public int maxEvTotal() {
        return maxEvTotal;
    }

    public List<String> bannedSpecies() {
        return bannedSpecies;
    }

    public List<String> bannedMoves() {
        return bannedMoves;
    }

    public List<String> bannedAbilities() {
        return bannedAbilities;
    }

    public List<String> bannedItems() {
        return bannedItems;
    }
}
