package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.client.ClientConfigState;
import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.content.ToolkitItemId;
import antan.competitivetoolkit.modification.HyperTraining;
import antan.competitivetoolkit.network.ChangeRequestPayload;
import antan.competitivetoolkit.selection.ChangeKind;
import antan.competitivetoolkit.selection.Choice;
import antan.competitivetoolkit.selection.PokemonEntry;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import dev.architectury.networking.NetworkManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.List;

public final class ChangeScreen extends ToolkitScreen {
    private static final int NATURE_ROWS = 4;
    private static final int NATURE_COLUMN_WIDTH = 160;
    private static final int ABILITY_ROWS = 6;
    private static final int TERA_COLUMNS = 4;
    private final ChangeKind kind;
    private final NatureFilter natureFilter = new NatureFilter();
    private final List<Button> rows = new ArrayList<>();
    private Choice selected;
    private String teraChoice = "";
    private int zeroStat = -1;
    private int page;
    private Button previous;
    private Button next;
    private Button confirm;

    ChangeScreen(PartyView party, PokemonEntry entry) {
        super(party, entry);
        this.kind = ChangeKind.of(data.item()).orElseThrow();
    }

    @Override
    protected void init() {
        super.init();
        rows.clear();
        previous = null;
        next = null;
        if (kind == ChangeKind.NATURE) {
            natureFilter.addWidgets(font, left + 10, top + 24, NATURE_COLUMN_WIDTH, this::addRenderableWidget, () -> {
                page = 0;
                refresh();
            });
        }
        if (kind == ChangeKind.NATURE || kind == ChangeKind.ABILITY) {
            previous = addRenderableWidget(new ToolkitButton(left + 10, top + 160, 30, 16, Component.literal("<"),
                    false, button -> turn(-1)));
            next = addRenderableWidget(new ToolkitButton(left + (kind == ChangeKind.NATURE ? 140 : 106), top + 160,
                    30, 16, Component.literal(">"), false, button -> turn(1)));
        }
        if (kind == ChangeKind.TERA) {
            for (int index = 0; index < Types.TERA.size(); index++) {
                String type = Types.TERA.get(index);
                addRenderableWidget(new TypeButton(left + 6 + index % TERA_COLUMNS * 72,
                        top + 42 + index / TERA_COLUMNS * 22, 70, 20, type, type.equals(teraChoice), button -> {
                    teraChoice = type;
                    rebuildWidgets();
                }));
            }
        }
        if (kind == ChangeKind.ZERO_TRAINING) {
            for (int index = 0; index < StatNames.KEYS.size(); index++) {
                int stat = index;
                addRenderableWidget(new ToolkitButton(left + 10, top + 32 + index * 22, 126, 20, StatNames.of(index),
                        index == zeroStat, button -> {
                    zeroStat = stat;
                    rebuildWidgets();
                }));
            }
        }
        confirm = addRenderableWidget(new ToolkitButton(left + PANEL_WIDTH - 90, top + PANEL_HEIGHT - 28, 80, 20,
                Component.translatable("screen.competitivetoolkit.confirm"), false, button -> confirm()));
        refresh();
    }

    private void refresh() {
        rows.forEach(this::removeWidget);
        rows.clear();
        if (kind == ChangeKind.NATURE || kind == ChangeKind.ABILITY) {
            boolean natures = kind == ChangeKind.NATURE;
            List<Choice> list = natures ? natureFilter.apply(data.natures()) : entry.abilities();
            int perPage = natures ? NATURE_ROWS : ABILITY_ROWS;
            int lastPage = Math.max(0, (list.size() - 1) / perPage);
            page = Math.clamp(page, 0, lastPage);
            for (int index = page * perPage; index < Math.min(list.size(), (page + 1) * perPage); index++) {
                Choice choice = list.get(index);
                Button.OnPress press = button -> {
                    selected = choice;
                    refresh();
                };
                int row = index - page * perPage;
                if (natures) {
                    rows.add(addRenderableWidget(new NatureButton(left + 10, top + 80 + row * 18,
                            NATURE_COLUMN_WIDTH, 16, choice, choice.equals(selected), press)));
                } else {
                    MutableComponent label = Component.translatable(choice.nameKey());
                    if (choice.hidden()) {
                        label = Component.translatable("screen.competitivetoolkit.hidden", label);
                    }
                    rows.add(addRenderableWidget(new ToolkitButton(left + 10, top + 28 + row * 22, 126, 20, label,
                            choice.equals(selected), press)));
                }
            }
            previous.active = page > 0;
            next.active = page < lastPage;
        }
        confirm.active = canConfirm();
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        switch (kind) {
            case HYPER_TRAINING -> renderTraining(graphics);
            case EV_RESET -> renderReset(graphics);
            case ZERO_TRAINING -> renderZero(graphics);
            case NATURE, ABILITY -> renderChoice(graphics);
            case TERA -> label(graphics, Component.translatable("screen.competitivetoolkit.current_tera",
                    Types.name(Types.path(entry.teraId()))), 6, 24, 288, 0x9A9AAA);
            case TEACH_MOVE, BUILDER -> {
            }
        }
        int cost = data.item().isMasterSelector() ? ClientConfigState.serverRules().masterSelectorCost() : 0;
        Component note = cost > 0
                ? Component.translatable("screen.competitivetoolkit.reusable_cost", cost)
                : Component.translatable(data.item().isConsumedOnUse()
                        ? "screen.competitivetoolkit.consumed"
                        : "screen.competitivetoolkit.reusable");
        Sections.label(graphics, font, note, left + 10, top + PANEL_HEIGHT - 28, 190, 20, 0xE0C070);
    }

    private void renderTraining(GuiGraphics graphics) {
        HyperTraining training = HyperTraining.forItem(data.item()).orElseThrow();
        for (int index = 0; index < StatNames.KEYS.size(); index++) {
            int before = entry.ivs().get(index);
            boolean changes = training.stats().contains(Stats.values()[index]) && before != training.target();
            Component line = changes
                    ? Component.translatable("screen.competitivetoolkit.iv_change", StatNames.of(index), before,
                            training.target())
                    : Component.translatable("screen.competitivetoolkit.iv", StatNames.of(index), before);
            label(graphics, line, 20, 32 + index * 17, 260, changes ? 0x80FF90 : 0xC8C8D0);
        }
        int minimum = minimumLevel();
        if (entry.level() < minimum) {
            label(graphics, Component.translatable("screen.competitivetoolkit.needs_level", minimum), 20, 140, 260,
                    0xFF8080);
        }
    }

    private void renderZero(GuiGraphics graphics) {
        for (int index = 0; index < StatNames.KEYS.size(); index++) {
            int before = entry.ivs().get(index);
            Component line = index == zeroStat && before != 0
                    ? Component.translatable("screen.competitivetoolkit.iv_change", StatNames.of(index), before, 0)
                    : Component.translatable("screen.competitivetoolkit.iv", StatNames.of(index), before);
            label(graphics, line, 146, 32 + index * 22, 144, index == zeroStat ? 0x80FF90 : 0xC8C8D0);
        }
    }

    private void renderReset(GuiGraphics graphics) {
        for (int index = 0; index < StatNames.KEYS.size(); index++) {
            label(graphics, Component.translatable("screen.competitivetoolkit.ev_change", StatNames.of(index),
                    entry.evs().get(index), 0), 20, 32 + index * 17, 260, 0xC8C8D0);
        }
    }

    private void renderChoice(GuiGraphics graphics) {
        int x = kind == ChangeKind.NATURE ? 178 : 146;
        int width = kind == ChangeKind.NATURE ? 116 : 144;
        label(graphics, Component.translatable("screen.competitivetoolkit.current"), x, 26, width, 0x9A9AAA);
        describe(graphics, current(), x, 42, width);
        if (selected != null) {
            label(graphics, Component.translatable("screen.competitivetoolkit.new"), x, 94, width, 0x9A9AAA);
            describe(graphics, selected, x, 110, width);
        }
    }

    private void describe(GuiGraphics graphics, Choice choice, int x, int y, int width) {
        if (choice == null) {
            return;
        }
        if (kind == ChangeKind.NATURE) {
            NaturePanel.describe(graphics, font, choice, left + x, top + y, width, null);
        } else {
            label(graphics, Component.translatable(choice.nameKey()), x, y, width, 0xFFFFFF);
        }
    }

    private void label(GuiGraphics graphics, Component text, int x, int y, int width, int color) {
        Sections.label(graphics, font, text, left + x, top + y, width, 15, color);
    }

    private Choice current() {
        String id = kind == ChangeKind.NATURE ? entry.natureId() : entry.abilityId();
        List<Choice> choices = kind == ChangeKind.NATURE ? data.natures() : entry.abilities();
        return choices.stream().filter(choice -> choice.id().equals(id)).findFirst().orElse(null);
    }

    private int minimumLevel() {
        ServerConfig rules = ClientConfigState.serverRules();
        return data.item() == ToolkitItemId.GOLDEN_BOTTLE_CAP
                ? rules.goldenCapMinimumLevel()
                : rules.capMinimumLevel();
    }

    private boolean canConfirm() {
        return switch (kind) {
            case HYPER_TRAINING -> entry.level() >= minimumLevel();
            case ZERO_TRAINING -> zeroStat >= 0 && entry.level() >= minimumLevel()
                    && entry.ivs().get(zeroStat) > 0;
            case EV_RESET -> entry.evs().stream().anyMatch(value -> value > 0);
            case NATURE -> selected != null && !selected.id().equals(entry.natureId());
            case ABILITY -> selected != null && !selected.id().equals(entry.abilityId());
            case TERA -> !teraChoice.isEmpty() && !Types.teraId(teraChoice).equals(entry.teraId());
            case TEACH_MOVE, BUILDER -> false;
        };
    }

    private void confirm() {
        String choice = kind == ChangeKind.TERA ? Types.teraId(teraChoice)
                : kind == ChangeKind.ZERO_TRAINING ? String.valueOf(zeroStat)
                : selected == null ? "" : selected.id();
        NetworkManager.sendToServer(new ChangeRequestPayload(data.hand(), entry.id(), choice));
        onClose();
    }

    private void turn(int direction) {
        page += direction;
        refresh();
    }
}
