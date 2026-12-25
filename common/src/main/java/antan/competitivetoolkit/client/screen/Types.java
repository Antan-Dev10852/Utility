package antan.competitivetoolkit.client.screen;

import net.minecraft.network.chat.Component;

import java.util.List;

final class Types {
    static final List<String> ELEMENTAL = List.of("normal", "fire", "water", "electric", "grass", "ice",
            "fighting", "poison", "ground", "flying", "psychic", "bug",
            "rock", "ghost", "dragon", "dark", "steel", "fairy");
    static final List<String> TERA = List.of("normal", "fire", "water", "electric", "grass", "ice",
            "fighting", "poison", "ground", "flying", "psychic", "bug",
            "rock", "ghost", "dragon", "dark", "steel", "fairy", "stellar");

    private Types() {
    }

    static Component name(String type) {
        return Component.translatable("type.competitivetoolkit." + type);
    }

    static String teraId(String type) {
        return "cobblemon:" + type;
    }

    static String path(String id) {
        return id.substring(id.indexOf(':') + 1);
    }
}
