package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.client.PokePaste;
import antan.competitivetoolkit.network.ImportRequestPayload;
import antan.competitivetoolkit.network.ImportResultPayload;
import dev.architectury.networking.NetworkManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class ImportScreen extends ToolkitScreen {
    private static final int LINE_HEIGHT = 14;
    private static final int LINES_TOP = 78;
    private static final int VISIBLE_LINES = 7;
    private String text = "";
    private String previewed = "";
    private List<Component> lines = List.of();
    private int offset;
    private boolean waiting;
    private boolean confirmable;
    private Button preview;
    private Button apply;

    ImportScreen(PartyView party) {
        super(party, null, Component.translatable("screen.competitivetoolkit.import_title"));
    }

    ImportScreen(PartyView party, String initial) {
        this(party);
        text = initial;
    }

    @Override
    protected void init() {
        super.init();
        PasteBox box = new PasteBox(font, left + 10, top + 24, PANEL_WIDTH - 20, 50,
                Component.translatable("screen.competitivetoolkit.import_hint"));
        box.setCharacterLimit(ImportRequestPayload.MAX_LENGTH);
        box.setValue(text);
        box.setValueListener(value -> {
            if (!value.equals(text)) {
                confirmable = false;
            }
            text = value;
        });
        addRenderableWidget(box);
        setInitialFocus(box);
        preview = addRenderableWidget(new ToolkitButton(left + PANEL_WIDTH - 154, top + PANEL_HEIGHT - 24, 70, 18,
                Component.translatable("screen.competitivetoolkit.preview"), false, button -> preview()));
        apply = addRenderableWidget(new ToolkitButton(left + PANEL_WIDTH - 80, top + PANEL_HEIGHT - 24, 70, 18,
                Component.translatable("screen.competitivetoolkit.confirm"), false, button -> apply()));
    }

    private void preview() {
        String id = PokePaste.linkId(text).orElse(null);
        if (id == null) {
            send(text, false);
            return;
        }
        String requested = text;
        waiting = true;
        show(List.of(Component.translatable("screen.competitivetoolkit.loading")));
        PokePaste.fetch(id).whenComplete((body, error) -> minecraft.execute(() -> {
            if (minecraft.screen != this || !requested.equals(text)) {
                waiting = false;
                return;
            }
            if (error == null) {
                send(body, false);
            } else {
                waiting = false;
                show(List.of(Component.translatable("message.competitivetoolkit.import_failed")));
            }
        }));
    }

    private void apply() {
        confirmable = false;
        send(previewed, true);
    }

    private void send(String paste, boolean applying) {
        if (paste.length() > ImportRequestPayload.MAX_LENGTH) {
            waiting = false;
            show(List.of(Component.translatable("message.competitivetoolkit.import_invalid")));
            return;
        }
        waiting = true;
        previewed = paste;
        NetworkManager.sendToServer(new ImportRequestPayload(data.hand(), paste, applying));
    }

    public void accept(ImportResultPayload payload) {
        waiting = false;
        confirmable = payload.confirmable();
        show(payload.lines());
        payload.updated().forEach(party::update);
    }

    private void show(List<Component> shown) {
        lines = shown;
        offset = 0;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (mouseY >= top + LINES_TOP && mouseY < top + LINES_TOP + VISIBLE_LINES * LINE_HEIGHT) {
            offset = Math.clamp(offset - (int) Math.signum(scrollY), 0, Math.max(0, lines.size() - VISIBLE_LINES));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        preview.active = !waiting && !text.isBlank();
        apply.active = !waiting && confirmable;
        for (int row = 0; row < VISIBLE_LINES && offset + row < lines.size(); row++) {
            Component line = lines.get(offset + row);
            int y = top + LINES_TOP + row * LINE_HEIGHT;
            int color = line.getStyle().getColor() == null ? 0xE0E0E8 : line.getStyle().getColor().getValue();
            Sections.label(graphics, font, line, left + 10, y, PANEL_WIDTH - 20, 13, color);
            if (mouseX >= left + 10 && mouseX < left + PANEL_WIDTH - 10 && mouseY >= y && mouseY < y + 13
                    && font.width(line) > PANEL_WIDTH - 28) {
                graphics.renderTooltip(font, font.split(line, 220), mouseX, mouseY);
            }
        }
        if (lines.size() > VISIBLE_LINES) {
            graphics.drawString(font, Component.translatable("screen.competitivetoolkit.scroll"), left + 10,
                    top + PANEL_HEIGHT - 19, 0x9A9AAA);
        }
    }
}
