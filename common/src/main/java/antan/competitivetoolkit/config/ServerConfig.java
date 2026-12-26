package antan.competitivetoolkit.config;

import antan.competitivetoolkit.content.ToolkitItemId;
import antan.competitivetoolkit.modification.ChangeType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ServerConfig implements ValidatedConfig {
    public static final int MAX_EV_PER_STAT = 252;
    public static final int MAX_EV_TOTAL = 510;
    private static final int MAX_COST = 100;

    private Map<String, Boolean> enabledItems = new LinkedHashMap<>();
    private Map<String, Boolean> builderTabs = new LinkedHashMap<>();
    private Map<String, Integer> builderLevelCosts = new LinkedHashMap<>();
    private int masterSelectorLevelCost = 3;
    private boolean pokeBuilderEvEditing = true;
    private boolean ivEditingChangesGenes = false;
    private boolean hiddenAbilityChange = true;
    private boolean pcAccess = true;
    private boolean untradeableAfterModification = false;
    private int capMinimumLevel = 50;
    private int goldenCapMinimumLevel = 1;
    private List<String> speciesBlacklist = new ArrayList<>();
    private List<String> teraBlacklist = new ArrayList<>(List.of("ogerpon", "terapagos"));
    private Map<String, Ruleset> rulesets = new LinkedHashMap<>(Map.of("Standard", new Ruleset()));
    private int evPerStatLimit = MAX_EV_PER_STAT;
    private int evTotalLimit = MAX_EV_TOTAL;
    private int modificationCooldownSeconds = 0;
    private int ownershipBypassPermissionLevel = 2;
    private List<Integer> importLevels = new ArrayList<>(List.of(50, 100));
    private int historySize = 20;
    private int savedBuildLimit = 30;
    private boolean playerUndo = true;
    private List<String> ballBlacklist = new ArrayList<>(List.of("cobblemon:cherish_ball"));

    @Override
    public void validate() {
        Map<String, Boolean> items = new LinkedHashMap<>();
        for (ToolkitItemId item : ToolkitItemId.values()) {
            Boolean enabled = enabledItems == null ? null : enabledItems.get(item.path());
            items.put(item.path(), enabled == null || enabled);
        }
        enabledItems = items;
        Map<String, Boolean> tabs = new LinkedHashMap<>();
        Map<String, Integer> costs = new LinkedHashMap<>();
        for (ChangeType type : ChangeType.values()) {
            Boolean tab = builderTabs == null ? null : builderTabs.get(type.id());
            tabs.put(type.id(), tab == null || tab);
            Integer cost = builderLevelCosts == null ? null : builderLevelCosts.get(type.id());
            costs.put(type.id(), Math.clamp(cost == null ? defaultCost(type) : cost, 0, MAX_COST));
        }
        builderTabs = tabs;
        builderLevelCosts = costs;
        masterSelectorLevelCost = Math.clamp(masterSelectorLevelCost, 0, MAX_COST);
        capMinimumLevel = Math.clamp(capMinimumLevel, 1, 100);
        goldenCapMinimumLevel = Math.clamp(goldenCapMinimumLevel, 1, 100);
        speciesBlacklist = Ruleset.normalize(speciesBlacklist);
        teraBlacklist = Ruleset.normalize(teraBlacklist);
        if (rulesets == null) {
            rulesets = new LinkedHashMap<>();
        }
        rulesets.values().removeIf(ruleset -> ruleset == null);
        rulesets.values().forEach(Ruleset::validate);
        evPerStatLimit = Math.clamp(evPerStatLimit, 0, MAX_EV_PER_STAT);
        evTotalLimit = Math.clamp(evTotalLimit, 0, MAX_EV_TOTAL);
        modificationCooldownSeconds = Math.clamp(modificationCooldownSeconds, 0, 86400);
        ownershipBypassPermissionLevel = Math.clamp(ownershipBypassPermissionLevel, 0, 4);
        importLevels = importLevels == null ? new ArrayList<>() : new ArrayList<>(importLevels.stream()
                .filter(level -> level != null && level >= 1 && level <= 100)
                .distinct()
                .toList());
        historySize = Math.clamp(historySize, 0, 100);
        savedBuildLimit = Math.clamp(savedBuildLimit, 0, 200);
        ballBlacklist = Ruleset.normalize(ballBlacklist);
    }

    private static int defaultCost(ChangeType type) {
        return switch (type) {
            case IVS, ABILITY, TERA, LEVEL -> 5;
            case EVS, NATURE -> 3;
            case MOVES, FRIENDSHIP, BALL -> 1;
            case DYNAMAX, GENDER -> 5;
        };
    }

    public boolean isEnabled(ToolkitItemId item) {
        return enabledItems.getOrDefault(item.path(), true);
    }

    public boolean isTabEnabled(ChangeType type) {
        return builderTabs.getOrDefault(type.id(), true);
    }

    public int builderCost(ChangeType type) {
        return builderLevelCosts.getOrDefault(type.id(), 0);
    }

    public int masterSelectorCost() {
        return masterSelectorLevelCost;
    }

    public boolean pokeBuilderEvEditing() {
        return pokeBuilderEvEditing;
    }

    public boolean ivEditingChangesGenes() {
        return ivEditingChangesGenes;
    }

    public boolean hiddenAbilityChange() {
        return hiddenAbilityChange;
    }

    public boolean pcAccess() {
        return pcAccess;
    }

    public boolean untradeableAfterModification() {
        return untradeableAfterModification;
    }

    public int capMinimumLevel() {
        return capMinimumLevel;
    }

    public int goldenCapMinimumLevel() {
        return goldenCapMinimumLevel;
    }

    public List<String> speciesBlacklist() {
        return speciesBlacklist;
    }

    public List<String> teraBlacklist() {
        return teraBlacklist;
    }

    public Map<String, Ruleset> rulesets() {
        return rulesets;
    }

    public int evPerStatLimit() {
        return evPerStatLimit;
    }

    public int evTotalLimit() {
        return evTotalLimit;
    }

    public int modificationCooldownSeconds() {
        return modificationCooldownSeconds;
    }

    public List<Integer> importLevels() {
        return importLevels;
    }

    public int historySize() {
        return historySize;
    }

    public List<String> ballBlacklist() {
        return ballBlacklist;
    }

    public int savedBuildLimit() {
        return savedBuildLimit;
    }

    public boolean playerUndo() {
        return playerUndo;
    }

    public int ownershipBypassPermissionLevel() {
        return ownershipBypassPermissionLevel;
    }
}
