package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.network.ChangeRequestPayload;
import antan.competitivetoolkit.network.MoveListPayload;
import antan.competitivetoolkit.selection.MoveOption;
import antan.competitivetoolkit.selection.PokemonEntry;
import dev.architectury.networking.NetworkManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MoveScreen extends ToolkitScreen {
    private static final int ROWS = 5;
    private final List<Button> rows = new ArrayList<>();
    private String selected = "";
    private final ScrollingDescription description = new ScrollingDescription();
    private List<MoveOption> moves;
    private MoveOption focused;
    private String query = "";
    private int page;
    private Button previous;
    private Button next;
    private Button confirm;

    MoveScreen(PartyView party, PokemonEntry entry) {
        super(party, entry);
    }

    public void accept(MoveListPayload payload) {
        if (payload.pokemonId().equals(entry.id())) {
            moves = payload.moves();
            rebuildWidgets();
        }
    }

    @Override
    protected void init() {
        super.init();
        rows.clear();
        EditBox search = new ToolkitSearchBox(font, left + 10, top + 24, 126, 18,
                Component.translatable("screen.competitivetoolkit.search"));
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            page = 0;
            refresh();
        });
        addRenderableWidget(search);
        previous = addRenderableWidget(new ToolkitButton(left + 10, top + 158, 30, 16, Component.literal("<"),
                false, button -> {
            page--;
            refresh();
        }));
        next = addRenderableWidget(new ToolkitButton(left + 106, top + 158, 30, 16, Component.literal(">"),
                false, button -> {
            page++;
            refresh();
        }));
        confirm = addRenderableWidget(new ToolkitButton(left + PANEL_WIDTH - 90, top + PANEL_HEIGHT - 28, 80, 20,
                Component.translatable("screen.competitivetoolkit.confirm"), false, button -> confirm()));
        refresh();
    }

    private void refresh() {
        rows.forEach(this::removeWidget);
        rows.clear();
        String needle = query.toLowerCase(Locale.ROOT);
        List<MoveOption> matches = moves == null ? List.of() : moves.stream()
                .filter(move -> (move.name().getString() + " " + move.type().getString())
                        .toLowerCase(Locale.ROOT).contains(needle))
                .toList();
        int lastPage = Math.max(0, (matches.size() - 1) / ROWS);
        page = Math.clamp(page, 0, lastPage);
        previous.active = page > 0;
        next.active = page < lastPage;
        for (int index = page * ROWS; index < Math.min(matches.size(), (page + 1) * ROWS); index++) {
            MoveOption move = matches.get(index);
            rows.add(addRenderableWidget(new MoveButton(left + 10, top + 46 + (index - page * ROWS) * 22,
                    126, 20, move, selected.equals(move.id()), button -> toggle(move))));
        }
        confirm.active = !selected.isEmpty();
    }

    private void toggle(MoveOption move) {
        focused = move;
        selected = move.id();
        refresh();
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Component source = Component.translatable("screen.competitivetoolkit.source_egg");
        graphics.drawString(font, source, left + 10, top + PANEL_HEIGHT - 22, 0xE0C070);
        int x = left + 146;
        if (moves == null || moves.isEmpty()) {
            Sections.label(graphics, font, Component.translatable(moves == null
                    ? "screen.competitivetoolkit.loading"
                    : "screen.competitivetoolkit.no_moves"), x, top + 24, MoveCard.WIDTH, 14, 0x9A9AAA);
            return;
        }
        if (focused == null) {
            return;
        }
        int y = MoveCard.draw(graphics, font, focused, x, top + 24);
        description.render(graphics, font, focused, x, y, top + 182);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return description.scroll(mouseX, mouseY, scrollY)
                || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void confirm() {
        NetworkManager.sendToServer(new ChangeRequestPayload(data.hand(), entry.id(), selected));
        onClose();
    }
}
