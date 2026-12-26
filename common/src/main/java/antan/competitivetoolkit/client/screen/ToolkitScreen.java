package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.client.ClientConfigState;
import antan.competitivetoolkit.network.BuilderRequestPayload;
import antan.competitivetoolkit.network.BuildsRequestPayload;
import antan.competitivetoolkit.network.ExportRequestPayload;
import antan.competitivetoolkit.network.MoveListRequestPayload;
import antan.competitivetoolkit.network.OpenSelectionPayload;
import antan.competitivetoolkit.network.PcRequestPayload;
import antan.competitivetoolkit.selection.ChangeKind;
import antan.competitivetoolkit.selection.PokemonEntry;
import dev.architectury.networking.NetworkManager;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public abstract class ToolkitScreen extends Screen {
    protected static final int PANEL_WIDTH = 300;
    protected static final int PANEL_HEIGHT = 210;
    private static final int HEADER_HEIGHT = 30;
    private static final int SLOT_WIDTH = 46;
    private static final int SLOT_HEIGHT = 31;
    private static final float OPEN_MILLIS = 220.0F;
    final PartyView party;
    protected final OpenSelectionPayload data;
    protected PokemonEntry entry;
    protected int left;
    protected int top;
    private int titleWidth;

    ToolkitScreen(PartyView party, PokemonEntry entry) {
        this(party, entry, entry == null
                ? Component.translatable("screen.competitivetoolkit.select_pokemon")
                : Component.translatable("screen.competitivetoolkit.header", entry.name(), entry.species(),
                        entry.level()));
    }

    ToolkitScreen(PartyView party, PokemonEntry entry, Component title) {
        super(title);
        this.party = party;
        this.data = party.data();
        this.entry = entry;
    }

    @Override
    protected void init() {
        left = (width - PANEL_WIDTH) / 2;
        top = (height - PANEL_HEIGHT - HEADER_HEIGHT) / 2 + HEADER_HEIGHT;
        int buttonX = left + PANEL_WIDTH - 7;
        if (ClientConfigState.serverRules().pcAccess()) {
            buttonX = headerButton(buttonX, 24, "pc", !(this instanceof PcScreen), () -> {
                minecraft.setScreen(new PcScreen(party));
                NetworkManager.sendToServer(new PcRequestPayload(data.hand(), 0));
            });
        }
        buttonX = headerButton(buttonX, 42, "export", true,
                () -> NetworkManager.sendToServer(new ExportRequestPayload(data.hand())));
        if (data.item().isBuilder()) {
            buttonX = headerButton(buttonX, 42, "import", !(this instanceof ImportScreen),
                    () -> minecraft.setScreen(new ImportScreen(party)));
            if (entry != null) {
                buttonX = headerButton(buttonX, 36, "builds", !(this instanceof BuildsScreen), () -> {
                    BuildsScreen screen = new BuildsScreen(party, entry);
                    minecraft.setScreen(screen);
                    screen.request(BuildsRequestPayload.Action.LIST, "");
                });
            }
        }
        titleWidth = buttonX - left - 12;
        List<PokemonEntry> pokemon = party.pokemon();
        for (int index = 0; index < PartyView.SLOTS; index++) {
            PokemonEntry member = index < pokemon.size() ? pokemon.get(index) : null;
            boolean current = member != null && entry != null && member.id().equals(entry.id());
            addRenderableWidget(new PartySlotButton(left + 7 + index * (SLOT_WIDTH + 2), top - HEADER_HEIGHT + 18,
                    SLOT_WIDTH, SLOT_HEIGHT, member, party.previews().get(index), current, button -> {
                if (!current) {
                    choose(member);
                }
            }));
        }
    }

    private int headerButton(int right, int width, String key, boolean active, Runnable action) {
        addRenderableWidget(new ToolkitButton(right - width, top - HEADER_HEIGHT + 3, width, 13,
                Component.translatable("screen.competitivetoolkit." + key), false, button -> action.run()))
                .active = active;
        return right - width - 2;
    }

    void choose(PokemonEntry member) {
        ChangeKind kind = ChangeKind.of(data.item()).orElseThrow();
        if (kind == ChangeKind.BUILDER) {
            minecraft.setScreen(new BuilderScreen(party, member));
            NetworkManager.sendToServer(new BuilderRequestPayload(data.hand(), member.id()));
        } else if (kind == ChangeKind.TEACH_MOVE) {
            minecraft.setScreen(new MoveScreen(party, member));
            NetworkManager.sendToServer(new MoveListRequestPayload(data.hand(), member.id()));
        } else {
            minecraft.setScreen(new ChangeScreen(party, member));
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blitSprite(CompetitiveToolkit.id("panel"), left, top - HEADER_HEIGHT, PANEL_WIDTH,
                PANEL_HEIGHT + HEADER_HEIGHT);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        float progress = ClientConfigState.client().guiAnimations()
                ? Math.clamp((Util.getMillis() - party.openedAt()) / OPEN_MILLIS, 0.0F, 1.0F)
                : 1.0F;
        float remaining = 1.0F - progress;
        float offset = remaining * remaining * remaining * 14.0F;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, offset, 0.0F);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawString(font, font.plainSubstrByWidth(title.getString(), titleWidth), left + 10,
                top - HEADER_HEIGHT + 6, 0x7FE3F0);
        renderContent(graphics, mouseX, mouseY, partialTick);
        graphics.pose().popPose();
    }

    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
