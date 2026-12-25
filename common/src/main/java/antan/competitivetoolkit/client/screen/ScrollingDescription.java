package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.selection.MoveOption;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

final class ScrollingDescription {
    private static final int LINE_HEIGHT = 9;
    private static final int BAR_WIDTH = 2;
    private String moveId = "";
    private int offset;
    private int hidden;
    private int left;
    private int top;
    private int height;

    void render(GuiGraphics graphics, Font font, MoveOption move, int x, int y, int bottom) {
        if (!move.id().equals(moveId)) {
            moveId = move.id();
            offset = 0;
        }
        List<FormattedCharSequence> lines = font.split(move.description(), MoveCard.WIDTH - 10);
        int visible = Math.min(lines.size(), Math.max(0, (bottom - y - 4) / LINE_HEIGHT));
        hidden = visible == 0 ? 0 : lines.size() - visible;
        offset = Math.clamp(offset, 0, hidden);
        left = x;
        top = y;
        height = visible == 0 ? 0 : visible * LINE_HEIGHT + 5;
        if (visible == 0) {
            return;
        }
        Sections.box(graphics, x, y, MoveCard.WIDTH, height);
        for (int index = 0; index < visible; index++) {
            graphics.drawString(font, lines.get(offset + index), x + 4, y + 3 + index * LINE_HEIGHT, 0xC8C8D0);
        }
        if (hidden > 0) {
            int track = height - 4;
            int thumb = Math.max(4, track * visible / lines.size());
            int thumbTop = y + 2 + (track - thumb) * offset / hidden;
            int barLeft = x + MoveCard.WIDTH - BAR_WIDTH - 2;
            graphics.fill(barLeft, y + 2, barLeft + BAR_WIDTH, y + 2 + track, 0xFF151722);
            graphics.fill(barLeft, thumbTop, barLeft + BAR_WIDTH, thumbTop + thumb, 0xFF7FE3F0);
        }
    }

    boolean scroll(double mouseX, double mouseY, double amount) {
        if (hidden == 0 || mouseX < left || mouseX >= left + MoveCard.WIDTH || mouseY < top
                || mouseY >= top + height) {
            return false;
        }
        offset = Math.clamp(offset - (int) Math.signum(amount), 0, hidden);
        return true;
    }
}
