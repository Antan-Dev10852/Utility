package antan.competitivetoolkit.selection;

import antan.competitivetoolkit.content.ToolkitItemId;
import antan.competitivetoolkit.modification.HyperTraining;

import java.util.Optional;

public enum ChangeKind {
    HYPER_TRAINING,
    ZERO_TRAINING,
    EV_RESET,
    NATURE,
    ABILITY,
    TERA,
    TEACH_MOVE,
    BUILDER;

    public static Optional<ChangeKind> of(ToolkitItemId item) {
        return switch (item) {
            case SILVER_BOTTLE_CAP -> Optional.of(ZERO_TRAINING);
            case RESET_BAG -> Optional.of(EV_RESET);
            case NATURE_SELECTOR, MASTER_NATURE_SELECTOR -> Optional.of(NATURE);
            case ABILITY_SELECTOR, MASTER_ABILITY_SELECTOR -> Optional.of(ABILITY);
            case TERA_SELECTOR -> Optional.of(TERA);
            case EGG_MOVE_SCROLL -> Optional.of(TEACH_MOVE);
            case SINGLE_POKEBUILDER, TEAM_POKEBUILDER, POKEBUILDER -> Optional.of(BUILDER);
            default -> HyperTraining.forItem(item).map(training -> HYPER_TRAINING);
        };
    }
}
