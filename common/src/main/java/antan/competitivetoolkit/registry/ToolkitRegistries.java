package antan.competitivetoolkit.registry;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.content.ToolkitItemId;
import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ToolkitRegistries {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.create(CompetitiveToolkit.MOD_ID, Registries.DATA_COMPONENT_TYPE);
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(CompetitiveToolkit.MOD_ID, Registries.SOUND_EVENT);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(CompetitiveToolkit.MOD_ID, Registries.ITEM);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(CompetitiveToolkit.MOD_ID, Registries.CREATIVE_MODE_TAB);

    public static final RegistrySupplier<CreativeModeTab> MAIN_TAB = TABS.register("main",
            () -> CreativeTabRegistry.create(
                    Component.translatable("itemGroup." + CompetitiveToolkit.MOD_ID + ".main"),
                    () -> new ItemStack(ToolkitItems.get(ToolkitItemId.POKEBUILDER).get())));

    private ToolkitRegistries() {
    }

    public static void register() {
        ToolkitItems.bootstrap();
        DATA_COMPONENTS.register();
        SOUNDS.register();
        ITEMS.register();
        TABS.register();
    }
}
