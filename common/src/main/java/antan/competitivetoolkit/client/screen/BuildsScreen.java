package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.builds.SavedBuild;
import antan.competitivetoolkit.network.BuildsPayload;
import antan.competitivetoolkit.network.BuildsRequestPayload;
import antan.competitivetoolkit.selection.PokemonEntry;
import dev.architectury.networking.NetworkManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class BuildsScreen extends ToolkitScreen {
    private static final int ROWS = 6;
    private List<SavedBuild> builds = List.of();
    private String name = "";
    private int page;

    BuildsScreen(PartyView party, PokemonEntry entry) {
        super(party, entry);
    }

    public void accept(BuildsPayload payload) {
        if (payload.pokemonId().equals(entry.id())) {
            builds = payload.builds();
            rebuildWidgets();
        }
    }

    void request(BuildsRequestPayload.Action action, String target) {
        NetworkManager.sendToServer(new BuildsRequestPayload(data.hand(), entry.id(), action, target));
    }

    @Override
    protected void init() {
        super.init();
        EditBox box = new ToolkitSearchBox(font, left + 10, top + 24, 200, 18,
                Component.translatable("screen.competitivetoolkit.build_name"));
        box.setMaxLength(SavedBuild.MAX_NAME);
        box.setValue(name);
        box.setResponder(value -> name = value);
        addRenderableWidget(box);
        addRenderableWidget(new ToolkitButton(left + 216, top + 24, 74, 18,
                Component.translatable("screen.competitivetoolkit.save_current"), false,
                button -> request(BuildsRequestPayload.Action.SAVE, name)));
        int lastPage = Math.max(0, (builds.size() - 1) / ROWS);
        page = Math.clamp(page, 0, lastPage);
        for (int index = page * ROWS; index < Math.min(builds.size(), (page + 1) * ROWS); index++) {
            SavedBuild build = builds.get(index);
            int y = top + 50 + (index - page * ROWS) * 20;
            addRenderableWidget(new ToolkitButton(left + 10, y, 258, 18, Component.literal(build.name()), false,
                    button -> minecraft.setScreen(new ImportScreen(party, build.text()))));
            addRenderableWidget(new ToolkitButton(left + 272, y, 18, 18, Component.literal("X"), false,
                    button -> request(BuildsRequestPayload.Action.DELETE, build.name())));
        }
        addRenderableWidget(new ToolkitButton(left + 10, top + PANEL_HEIGHT - 24, 22, 18, Component.literal("<"),
                false, button -> turn(-1))).active = page > 0;
        addRenderableWidget(new ToolkitButton(left + 36, top + PANEL_HEIGHT - 24, 22, 18, Component.literal(">"),
                false, button -> turn(1))).active = page < lastPage;
        addRenderableWidget(new ToolkitButton(left + PANEL_WIDTH - 68, top + PANEL_HEIGHT - 24, 62, 18,
                Component.translatable("screen.competitivetoolkit.back"), false, button -> choose(entry)));
    }

    private void turn(int direction) {
        page += direction;
        rebuildWidgets();
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (builds.isEmpty()) {
            Sections.label(graphics, font, Component.translatable("screen.competitivetoolkit.no_builds"),
                    left + 10, top + 50, PANEL_WIDTH - 20, 18, 0x9A9AAA);
        }
    }
}
