package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.selection.MoveOption;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;

import java.util.Set;

public final class MoveButton extends Button {
    private static final int ICON_SIZE = 9;
    private static final Set<String> CATEGORIES = Set.of("physical", "special", "status");
    private final MoveOption move;
    private final boolean selected;

    public MoveButton(int x, int y, int width, int height, MoveOption move, boolean selected, OnPress onPress) {
        super(x, y, width, height, move.name(), onPress, DEFAULT_NARRATION);
        this.move = move;
        this.selected = selected;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        String type = Types.ELEMENTAL.contains(move.typeId()) ? move.typeId() : "normal";
        graphics.blitSprite(CompetitiveToolkit.id("move/type/" + type), getX(), getY(), getWidth(), getHeight());
        if (selected || isHoveredOrFocused()) {
            graphics.blitSprite(CompetitiveToolkit.id(selected ? "move/selected" : "move/hover"), getX(), getY(),
                    getWidth(), getHeight());
        }
        if (CATEGORIES.contains(move.categoryId())) {
            graphics.blitSprite(CompetitiveToolkit.id("move/category/" + move.categoryId()), getX() + 3,
                    getY() + (getHeight() - ICON_SIZE) / 2, ICON_SIZE, ICON_SIZE);
        }
        renderScrollingString(graphics, Minecraft.getInstance().font, getMessage(), getX() + ICON_SIZE + 5,
                getY(), getX() + getWidth() - 3, getY() + getHeight(), 0xFFFFFF);
    }
}
