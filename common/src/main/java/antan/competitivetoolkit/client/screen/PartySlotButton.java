package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.client.ModelPreview;
import antan.competitivetoolkit.selection.PokemonEntry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class PartySlotButton extends Button {
    private final PokemonEntry entry;
    private final ModelPreview preview;
    private final boolean selected;

    public PartySlotButton(int x, int y, int width, int height, PokemonEntry entry, ModelPreview preview,
                           boolean selected, OnPress onPress) {
        super(x, y, width, height, entry == null ? Component.empty() : entry.name(), onPress, DEFAULT_NARRATION);
        this.entry = entry;
        this.preview = preview;
        this.selected = selected;
        this.active = entry != null;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        String sprite = !active ? "button_disabled"
                : selected ? "button_selected"
                : isHoveredOrFocused() ? "button_hover" : "button";
        graphics.blitSprite(CompetitiveToolkit.id(sprite), getX(), getY(), getWidth(), getHeight());
        if (entry != null && (preview == null || !preview.render(graphics, entry.speciesId(), entry.aspects(),
                getX() + 2, getY() + 2, getWidth() - 4, getHeight() - 4, partialTick)) && !entry.icon().isEmpty()) {
            graphics.renderItem(entry.icon(), getX() + (getWidth() - 16) / 2, getY() + (getHeight() - 16) / 2);
        }
    }
}
