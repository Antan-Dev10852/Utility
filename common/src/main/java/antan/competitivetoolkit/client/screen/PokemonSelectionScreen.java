package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.network.OpenSelectionPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class PokemonSelectionScreen extends ToolkitScreen {
    public PokemonSelectionScreen(OpenSelectionPayload data) {
        super(PartyView.of(data), null);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.drawCenteredString(font, Component.translatable("screen.competitivetoolkit.select_hint"),
                left + PANEL_WIDTH / 2, top + PANEL_HEIGHT / 2 - 4, 0x9A9AAA);
    }
}
