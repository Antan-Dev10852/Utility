package antan.competitivetoolkit.registry;

import antan.competitivetoolkit.content.ToolkitItemId;
import antan.competitivetoolkit.item.ToolkitItem;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

public final class ToolkitItems {
    private static final Map<ToolkitItemId, RegistrySupplier<Item>> ITEMS = new EnumMap<>(ToolkitItemId.class);

    static {
        register(ToolkitItemId.SINGLE_POKEBUILDER, 1, Rarity.UNCOMMON);
        register(ToolkitItemId.TEAM_POKEBUILDER, 1, Rarity.RARE);
        register(ToolkitItemId.POKEBUILDER, 1, Rarity.EPIC);
        register(ToolkitItemId.HP_BOTTLE_CAP, 64, Rarity.UNCOMMON);
        register(ToolkitItemId.ATTACK_BOTTLE_CAP, 64, Rarity.UNCOMMON);
        register(ToolkitItemId.DEFENSE_BOTTLE_CAP, 64, Rarity.UNCOMMON);
        register(ToolkitItemId.SPECIAL_ATTACK_BOTTLE_CAP, 64, Rarity.UNCOMMON);
        register(ToolkitItemId.SPECIAL_DEFENSE_BOTTLE_CAP, 64, Rarity.UNCOMMON);
        register(ToolkitItemId.SPEED_BOTTLE_CAP, 64, Rarity.UNCOMMON);
        register(ToolkitItemId.GOLDEN_BOTTLE_CAP, 16, Rarity.EPIC);
        register(ToolkitItemId.ATTACK_ZERO_CAP, 64, Rarity.UNCOMMON);
        register(ToolkitItemId.SPEED_ZERO_CAP, 64, Rarity.UNCOMMON);
        register(ToolkitItemId.SILVER_BOTTLE_CAP, 64, Rarity.RARE);
        register(ToolkitItemId.RESET_BAG, 16, Rarity.UNCOMMON);
        register(ToolkitItemId.TERA_SELECTOR, 16, Rarity.RARE);
        register(ToolkitItemId.NATURE_SELECTOR, 16, Rarity.UNCOMMON);
        register(ToolkitItemId.MASTER_NATURE_SELECTOR, 1, Rarity.EPIC);
        register(ToolkitItemId.ABILITY_SELECTOR, 16, Rarity.RARE);
        register(ToolkitItemId.MASTER_ABILITY_SELECTOR, 1, Rarity.EPIC);
        register(ToolkitItemId.EGG_MOVE_SCROLL, 16, Rarity.RARE);
    }

    private ToolkitItems() {
    }

    public static RegistrySupplier<Item> get(ToolkitItemId id) {
        return ITEMS.get(id);
    }

    public static void bootstrap() {
    }

    private static void register(ToolkitItemId id, int stackSize, Rarity rarity) {
        register(id, stackSize, rarity, properties -> new ToolkitItem(id, properties));
    }

    private static void register(ToolkitItemId id, int stackSize, Rarity rarity,
                                 Function<Item.Properties, Item> factory) {
        ITEMS.put(id, ToolkitRegistries.ITEMS.register(id.path(), () -> factory.apply(new Item.Properties()
                .stacksTo(stackSize)
                .rarity(rarity)
                .arch$tab(ToolkitRegistries.MAIN_TAB))));
    }
}
