package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.selection.MoveOption;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

final class MoveCard {
    static final int WIDTH = 144;

    private MoveCard() {
    }

    static int draw(GuiGraphics graphics, Font font, MoveOption move, int x, int y) {
        Sections.label(graphics, font, move.name(), x, y, WIDTH, 13, 0xFFFFFF);
        Sections.icon(graphics, font, "move/type_icon/" + (Types.ELEMENTAL.contains(move.typeId()) ? move.typeId() : "normal"), move.type(), x, y + 14, 71, 13);
        Sections.icon(graphics, font, "move/category/" + move.categoryId(), move.category(), x + 73, y + 14, 71, 13);
        stat(graphics, font, "power", number(move.power(), ""), x, y + 28);
        stat(graphics, font, "accuracy", number(move.accuracy(), "%"), x, y + 40);
        stat(graphics, font, "power_points", Component.literal(String.valueOf(move.pp())), x, y + 52);
        return y + 64;
    }

    private static void stat(GuiGraphics graphics, Font font, String key, Component value, int x, int y) {
        Sections.field(graphics, font, Component.translatable("screen.competitivetoolkit.label_" + key), value,
                x, y, WIDTH, 11, 0xFFFFFF);
    }

    private static Component number(double value, String suffix) {
        return Component.literal(value > 0 ? (int) value + suffix : "—");
    }
}
