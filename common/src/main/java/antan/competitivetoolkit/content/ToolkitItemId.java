package antan.competitivetoolkit.content;

public enum ToolkitItemId {
    POKEBUILDER("pokebuilder"),
    SINGLE_POKEBUILDER("single_pokebuilder"),
    TEAM_POKEBUILDER("team_pokebuilder"),
    HP_BOTTLE_CAP("hp_bottle_cap"),
    ATTACK_BOTTLE_CAP("attack_bottle_cap"),
    DEFENSE_BOTTLE_CAP("defense_bottle_cap"),
    SPECIAL_ATTACK_BOTTLE_CAP("special_attack_bottle_cap"),
    SPECIAL_DEFENSE_BOTTLE_CAP("special_defense_bottle_cap"),
    SPEED_BOTTLE_CAP("speed_bottle_cap"),
    GOLDEN_BOTTLE_CAP("golden_bottle_cap"),
    ATTACK_ZERO_CAP("attack_zero_cap"),
    SPEED_ZERO_CAP("speed_zero_cap"),
    SILVER_BOTTLE_CAP("silver_bottle_cap"),
    RESET_BAG("reset_bag"),
    NATURE_SELECTOR("nature_selector"),
    MASTER_NATURE_SELECTOR("master_nature_selector"),
    ABILITY_SELECTOR("ability_selector"),
    MASTER_ABILITY_SELECTOR("master_ability_selector"),
    TERA_SELECTOR("tera_selector"),
    EGG_MOVE_SCROLL("egg_move_scroll");

    private final String path;

    ToolkitItemId(String path) {
        this.path = path;
    }

    public int builderCapacity() {
        return switch (this) {
            case SINGLE_POKEBUILDER -> 1;
            case TEAM_POKEBUILDER -> 6;
            case POKEBUILDER -> Integer.MAX_VALUE;
            default -> 0;
        };
    }

    public boolean isBuilder() {
        return builderCapacity() > 0;
    }

    public boolean isLimitedBuilder() {
        return isBuilder() && this != POKEBUILDER;
    }

    public boolean isMasterSelector() {
        return this == MASTER_NATURE_SELECTOR || this == MASTER_ABILITY_SELECTOR;
    }

    public boolean isConsumedOnUse() {
        return !isBuilder() && !isMasterSelector();
    }

    public String path() {
        return path;
    }
}
