package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.CompetitiveToolkit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;

public final class TypeButton extends Button {
    private static final int ICON_SIZE = 9;
    private static final int LABEL_WIDTH = 40;
    private final String type;
    private final boolean selected;

    public TypeButton(int x, int y, int width, int height, String type, boolean selected, OnPress onPress) {
        super(x, y, width, height, Types.name(type), onPress, DEFAULT_NARRATION);
        this.type = type;
        this.selected = selected;
        if (width < LABEL_WIDTH) {
            setTooltip(Tooltip.create(Types.name(type)));
        }
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blitSprite(CompetitiveToolkit.id("move/type/" + type), getX(), getY(), getWidth(), getHeight());
        if (selected || isHoveredOrFocused()) {
            graphics.blitSprite(CompetitiveToolkit.id(selected ? "move/selected" : "move/hover"), getX(), getY(),
                    getWidth(), getHeight());
        }
        boolean labelled = getWidth() >= LABEL_WIDTH;
        int iconX = labelled ? getX() + 3 : getX() + (getWidth() - ICON_SIZE) / 2;
        graphics.blitSprite(CompetitiveToolkit.id("move/type_icon/" + type), iconX,
                getY() + (getHeight() - ICON_SIZE) / 2, ICON_SIZE, ICON_SIZE);
        if (labelled) {
            renderScrollingString(graphics, Minecraft.getInstance().font, getMessage(), getX() + ICON_SIZE + 5,
                    getY(), getX() + getWidth() - 2, getY() + getHeight(), 0xFFFFFF);
        }
    }
}
