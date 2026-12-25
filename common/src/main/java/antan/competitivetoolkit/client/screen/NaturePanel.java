package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.selection.Choice;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.function.IntFunction;

final class NaturePanel {
    private NaturePanel() {
    }

    static void describe(GuiGraphics graphics, Font font, Choice nature, int x, int y, int width,
                         IntFunction<Integer> values) {
        if (nature == null) {
            return;
        }
        Sections.label(graphics, font, Component.translatable(nature.nameKey()), x, y, width, 15, 0xFFFFFF);
        if (NatureFilter.neutral(nature)) {
            Sections.label(graphics, font, Component.translatable("screen.competitivetoolkit.neutral"), x, y + 16,
                    width, 15, 0xC8C8D0);
            return;
        }
        Sections.label(graphics, font, line("+ ", nature.raised(), values), x, y + 16, width, 15, 0x80FF90);
        Sections.label(graphics, font, line("- ", nature.lowered(), values), x, y + 32, width, 15, 0xFF8080);
    }

    private static Component line(String sign, int stat, IntFunction<Integer> values) {
        MutableComponent line = Component.literal(sign).append(StatNames.of(stat));
        return values == null ? line : line.append(" " + values.apply(stat));
    }
}
