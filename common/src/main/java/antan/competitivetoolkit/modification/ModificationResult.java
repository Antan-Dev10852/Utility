package antan.competitivetoolkit.modification;

import net.minecraft.network.chat.Component;

import java.util.Locale;

public enum ModificationResult {
    SUCCESS,
    NOT_OWNER,
    IN_BATTLE,
    POKEMON_NOT_FOUND,
    WRONG_ITEM,
    ITEM_DISABLED,
    ON_COOLDOWN,
    NO_EFFECT,
    INVALID_CHOICE,
    HIDDEN_ABILITY_DISABLED,
    EV_EDITING_DISABLED,
    EV_LIMIT_EXCEEDED,
    DEVICE_FULL,
    NOT_ENOUGH_XP,
    SPECIES_BLACKLISTED,
    TAB_DISABLED,
    LEVEL_TOO_LOW,
    LEVEL_NOT_ALLOWED,
    NO_PERMISSION;

    public boolean isSuccess() {
        return this == SUCCESS;
    }

    public Component message() {
        return Component.translatable("message.competitivetoolkit." + name().toLowerCase(Locale.ROOT));
    }
}
