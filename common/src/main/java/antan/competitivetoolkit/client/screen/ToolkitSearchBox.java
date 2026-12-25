package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public final class ToolkitSearchBox extends EditBox {
    private static final int PADDING = 4;
    private static final int TEXT_HEIGHT = 8;
    private final int frameHeight;

    public ToolkitSearchBox(Font font, int x, int y, int width, int height, Component message) {
        super(font, x + PADDING, y + (height - TEXT_HEIGHT) / 2, width - PADDING * 2,
                height - (height - TEXT_HEIGHT) / 2, message);
        this.frameHeight = height;
        setBordered(false);
        setHint(message);
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blitSprite(CompetitiveToolkit.id(isFocused() ? "search_focused" : "search"),
                getX() - PADDING, getY() - (frameHeight - TEXT_HEIGHT) / 2, getWidth() + PADDING * 2, frameHeight);
        super.renderWidget(graphics, mouseX, mouseY, partialTick);
    }
}
