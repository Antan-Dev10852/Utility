package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

final class Sections {
    private static final int PADDING = 4;

    private Sections() {
    }

    static void box(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.blitSprite(CompetitiveToolkit.id("box"), x, y, width, height);
    }

    static void label(GuiGraphics graphics, Font font, Component text, int x, int y, int width, int height,
                      int color) {
        box(graphics, x, y, width, height);
        graphics.drawString(font, font.plainSubstrByWidth(text.getString(), width - PADDING * 2), x + PADDING,
                y + (height - 7) / 2, color);
    }

    static void field(GuiGraphics graphics, Font font, Component name, Component value, int x, int y, int width,
                      int height, int color) {
        box(graphics, x, y, width, height);
        int textY = y + (height - 7) / 2;
        graphics.drawString(font, name, x + PADDING, textY, 0x9A9AAA);
        String fitted = font.plainSubstrByWidth(value.getString(), width - PADDING * 3 - font.width(name));
        graphics.drawString(font, fitted, x + width - PADDING - font.width(fitted), textY, color);
    }

    static void icon(GuiGraphics graphics, Font font, String sprite, Component text, int x, int y, int width,
                     int height) {
        box(graphics, x, y, width, height);
        graphics.blitSprite(CompetitiveToolkit.id(sprite), x + 3, y + (height - 9) / 2, 9, 9);
        graphics.drawString(font, font.plainSubstrByWidth(text.getString(), width - 17), x + 15,
                y + (height - 7) / 2, 0xFFFFFF);
    }
}
