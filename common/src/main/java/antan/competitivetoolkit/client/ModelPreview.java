package antan.competitivetoolkit.client;

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.client.gui.PokemonGuiUtilsKt;
import com.cobblemon.mod.common.client.gui.ProfileTransformType;
import com.cobblemon.mod.common.client.render.models.blockbench.FloatingState;
import com.cobblemon.mod.common.entity.PoseType;
import com.cobblemon.mod.common.pokemon.RenderablePokemon;
import com.cobblemon.mod.common.pokemon.Species;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

import java.util.HashSet;
import java.util.List;

public final class ModelPreview {
    private static final float BASE_SCALE = 3.8F;
    private static final float DEGREES_PER_SECOND = 40.0F;
    private final FloatingState state = new FloatingState();
    private final long startMillis = Util.getMillis();
    private final boolean spinning;
    private String key = "";
    private RenderablePokemon renderable;
    private boolean broken;

    public ModelPreview(boolean spinning) {
        this.spinning = spinning;
    }

    public boolean render(GuiGraphics graphics, String speciesId, List<String> aspects, int x, int y, int width,
                          int height, float partialTick) {
        String current = speciesId + aspects;
        if (!current.equals(key)) {
            key = current;
            broken = false;
            renderable = resolve(speciesId, aspects);
        }
        if (renderable == null || broken) {
            return false;
        }
        float spin = spinning && ClientConfigState.client().guiAnimations()
                ? (Util.getMillis() - startMillis) / 1000.0F * DEGREES_PER_SECOND
                : 0.0F;
        PoseStack pose = graphics.pose();
        graphics.enableScissor(x, y, x + width, y + height);
        pose.pushPose();
        pose.translate(x + width / 2.0, y - height * 0.3, 100);
        float scale = BASE_SCALE * Math.min(1.0F, height / 100.0F);
        pose.scale(scale, scale, scale);
        Quaternionf rotation = new Quaternionf().rotationXYZ((float) Math.toRadians(13),
                (float) Math.toRadians(35 + spin), 0);
        try {
            PokemonGuiUtilsKt.drawProfilePokemon(renderable, pose, rotation, PoseType.PROFILE, state, partialTick,
                    20.0F, ProfileTransformType.SUMMARY, false, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 15);
        } catch (RuntimeException exception) {
            broken = true;
        }
        pose.popPose();
        graphics.disableScissor();
        return !broken;
    }

    private static RenderablePokemon resolve(String speciesId, List<String> aspects) {
        ResourceLocation id = ResourceLocation.tryParse(speciesId);
        Species species = id == null ? null : PokemonSpecies.INSTANCE.getByIdentifier(id);
        return species == null ? null
                : new RenderablePokemon(species, new HashSet<>(aspects), ItemStack.EMPTY);
    }
}
