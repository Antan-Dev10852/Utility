package antan.competitivetoolkit.client.screen;

import net.minecraft.network.chat.Component;

import java.util.List;

final class StatNames {
    static final List<String> KEYS =
            List.of("hp", "attack", "defense", "special_attack", "special_defense", "speed");

    private StatNames() {
    }

    static Component of(int index) {
        return Component.translatable("stat.competitivetoolkit." + KEYS.get(index));
    }
}
