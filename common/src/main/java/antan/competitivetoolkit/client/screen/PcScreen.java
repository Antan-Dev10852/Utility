package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.network.PcPayload;
import antan.competitivetoolkit.network.PcRequestPayload;
import antan.competitivetoolkit.selection.PokemonEntry;
import dev.architectury.networking.NetworkManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class PcScreen extends ToolkitScreen {
    private static final int COLUMNS = 6;
    private static final int SLOT_WIDTH = 46;
    private static final int SLOT_HEIGHT = 30;
    private PcPayload box;

    PcScreen(PartyView party) {
        super(party, null);
    }

    public void accept(PcPayload payload) {
        box = payload;
        rebuildWidgets();
    }

    @Override
    protected void init() {
        super.init();
        if (box == null) {
            return;
        }
        for (int index = 0; index < box.pokemon().size(); index++) {
            PokemonEntry member = box.pokemon().get(index);
            PartySlotButton slot = new PartySlotButton(left + 7 + index % COLUMNS * (SLOT_WIDTH + 2),
                    top + 24 + index / COLUMNS * (SLOT_HEIGHT + 2), SLOT_WIDTH, SLOT_HEIGHT, member, null, false,
                    button -> choose(member));
            addRenderableWidget(slot);
        }
        addRenderableWidget(new ToolkitButton(left + 10, top + PANEL_HEIGHT - 24, 22, 18, Component.literal("<"),
                false, button -> turn(-1)));
        addRenderableWidget(new ToolkitButton(left + PANEL_WIDTH - 32, top + PANEL_HEIGHT - 24, 22, 18,
                Component.literal(">"), false, button -> turn(1)));
    }

    private void turn(int direction) {
        NetworkManager.sendToServer(new PcRequestPayload(data.hand(), box.box() + direction));
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Component text = box == null
                ? Component.translatable("screen.competitivetoolkit.loading")
                : Component.translatable("screen.competitivetoolkit.box", box.box() + 1, box.boxCount());
        graphics.drawCenteredString(font, text, left + PANEL_WIDTH / 2, top + PANEL_HEIGHT - 19, 0x9A9AAA);
        if (box == null) {
            return;
        }
        for (int index = 0; index < box.pokemon().size(); index++) {
            int x = left + 7 + index % COLUMNS * (SLOT_WIDTH + 2);
            int y = top + 24 + index / COLUMNS * (SLOT_HEIGHT + 2);
            if (mouseX >= x && mouseX < x + SLOT_WIDTH && mouseY >= y && mouseY < y + SLOT_HEIGHT) {
                PokemonEntry member = box.pokemon().get(index);
                graphics.renderTooltip(font, Component.translatable("screen.competitivetoolkit.header",
                        member.name(), member.species(), member.level()), mouseX, mouseY);
            }
        }
    }
}
