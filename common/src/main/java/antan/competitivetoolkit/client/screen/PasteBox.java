package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.network.chat.Component;

public final class PasteBox extends MultiLineEditBox {
    public PasteBox(Font font, int x, int y, int width, int height, Component message) {
        super(font, x, y, width, height, message, message);
    }

    protected void renderBackground(GuiGraphics graphics) {
        graphics.blitSprite(CompetitiveToolkit.id(isFocused() ? "search_focused" : "search"), getX(), getY(),
                getWidth(), getHeight());
    }
}
