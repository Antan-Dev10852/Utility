package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class ToolkitButton extends Button {
    private final boolean selected;

    public ToolkitButton(int x, int y, int width, int height, Component message, boolean selected,
                         OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.selected = selected;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        String sprite = !active ? "button_disabled"
                : selected ? "button_selected"
                : isHoveredOrFocused() ? "button_hover" : "button";
        graphics.blitSprite(CompetitiveToolkit.id(sprite), getX(), getY(), getWidth(), getHeight());
        renderScrollingString(graphics, Minecraft.getInstance().font, 4, active ? 0xFFFFFF : 0x8A8A99);
    }
}
