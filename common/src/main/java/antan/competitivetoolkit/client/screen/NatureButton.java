package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.selection.Choice;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class NatureButton extends Button {
    private static final List<String> STATS =
            List.of("neutral", "attack", "defense", "special_attack", "special_defense", "speed");
    private final String stat;
    private final boolean selected;

    public NatureButton(int x, int y, int width, int height, Choice nature, boolean selected, OnPress onPress) {
        super(x, y, width, height, Component.translatable(nature.nameKey()), onPress, DEFAULT_NARRATION);
        boolean neutral = nature.raised() <= 0 || nature.raised() == nature.lowered();
        this.stat = STATS.get(neutral ? 0 : nature.raised());
        this.selected = selected;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blitSprite(CompetitiveToolkit.id("nature/" + stat), getX(), getY(), getWidth(), getHeight());
        if (selected || isHoveredOrFocused()) {
            graphics.blitSprite(CompetitiveToolkit.id(selected ? "nature/selected" : "nature/hover"), getX(), getY(),
                    getWidth(), getHeight());
        }
        Font font = Minecraft.getInstance().font;
        boolean dark = stat.equals("attack") || stat.equals("defense");
        graphics.drawString(font, getMessage(), getX() + (getWidth() - font.width(getMessage())) / 2,
                getY() + (getHeight() - 7) / 2, dark ? 0xFFFFFF : 0x15161F, false);
    }
}
