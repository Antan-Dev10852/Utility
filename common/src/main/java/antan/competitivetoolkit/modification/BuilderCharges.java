package antan.competitivetoolkit.modification;

import antan.competitivetoolkit.content.ToolkitItemId;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.UUID;

public final class BuilderCharges {
    private static final String KEY = "competitivetoolkit_modified";

    private BuilderCharges() {
    }

    public static int used(ItemStack stack) {
        return data(stack).getCompound(KEY).getAllKeys().size();
    }

    public static boolean claimed(ItemStack stack, UUID pokemonId) {
        return data(stack).getCompound(KEY).contains(pokemonId.toString());
    }

    public static boolean allows(ItemStack stack, ToolkitItemId item, UUID pokemonId) {
        return !item.isLimitedBuilder() || data(stack).getCompound(KEY).contains(pokemonId.toString())
                || used(stack) < item.builderCapacity();
    }

    public static void claim(ItemStack stack, ToolkitItemId item, UUID pokemonId) {
        if (!item.isLimitedBuilder()) {
            return;
        }
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            CompoundTag claimed = tag.getCompound(KEY);
            claimed.putBoolean(pokemonId.toString(), true);
            tag.put(KEY, claimed);
        });
    }

    private static CompoundTag data(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }
}
