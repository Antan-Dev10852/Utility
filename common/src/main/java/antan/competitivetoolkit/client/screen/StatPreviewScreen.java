package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.client.StatMath;
import antan.competitivetoolkit.selection.Choice;
import antan.competitivetoolkit.selection.PokemonEntry;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.pokemon.Species;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

public final class StatPreviewScreen extends ToolkitScreen {
    public record Spread(List<Integer> ivs, List<Integer> evs, Choice nature) {
    }

    private static final int SPEED = 5;
    private final Screen parent;
    private final List<Integer> baseStats;
    private final boolean singleHp;
    private final Spread before;
    private final Spread after;
    private String benchmark = "";
    private int level = 50;

    StatPreviewScreen(PartyView party, PokemonEntry entry, Screen parent, List<Integer> baseStats,
                      boolean singleHp, Spread before, Spread after) {
        super(party, entry);
        this.parent = parent;
        this.baseStats = baseStats;
        this.singleHp = singleHp;
        this.before = before;
        this.after = after;
    }

    @Override
    protected void init() {
        super.init();
        addRenderableWidget(new ToolkitButton(left + 10, top + 24, 60, 16,
                Component.translatable("screen.competitivetoolkit.at_level", level), false, button -> {
            level = level == 50 ? 100 : 50;
            rebuildWidgets();
        }));
        EditBox box = new ToolkitSearchBox(font, left + 10, top + 150, 140, 16,
                Component.translatable("screen.competitivetoolkit.benchmark"));
        box.setValue(benchmark);
        box.setResponder(value -> benchmark = value);
        addRenderableWidget(box);
        addRenderableWidget(new ToolkitButton(left + PANEL_WIDTH - 68, top + PANEL_HEIGHT - 24, 62, 18,
                Component.translatable("screen.competitivetoolkit.back"), false,
                button -> minecraft.setScreen(parent)));
    }

    private int value(int stat, Spread spread) {
        Choice nature = spread.nature();
        return StatMath.value(stat, baseStats.get(stat), spread.ivs().get(stat), spread.evs().get(stat), level,
                nature == null ? -1 : nature.raised(), nature == null ? -1 : nature.lowered(), singleHp);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        for (int stat = 0; stat < StatNames.KEYS.size(); stat++) {
            int old = value(stat, before);
            int now = value(stat, after);
            Sections.field(graphics, font, StatNames.of(stat),
                    Component.translatable("screen.competitivetoolkit.stat_change", old, now), left + 10,
                    top + 44 + stat * 17, 280, 16, now > old ? 0x80FF90 : now < old ? 0xFF8080 : 0xC8C8D0);
        }
        renderBenchmark(graphics, value(SPEED, after));
    }

    private void renderBenchmark(GuiGraphics graphics, int speed) {
        String id = benchmark.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
        if (id.isEmpty()) {
            return;
        }
        Species species = PokemonSpecies.INSTANCE.getByName(id);
        if (species == null) {
            Sections.label(graphics, font, Component.translatable("screen.competitivetoolkit.benchmark_unknown"),
                    left + 154, top + 150, 136, 16, 0xFF8080);
            return;
        }
        int base = species.getBaseStats().getOrDefault(Stats.SPEED, 1);
        int neutral = StatMath.value(SPEED, base, 31, 0, level, -1, -1, false);
        int invested = StatMath.value(SPEED, base, 31, 252, level, -1, -1, false);
        int maximum = invested * 110 / 100;
        line(graphics, top + 169, "benchmark_neutral", neutral, speed);
        line(graphics, top + 182, "benchmark_max", maximum, speed);
    }

    private void line(GuiGraphics graphics, int y, String key, int other, int speed) {
        graphics.drawString(font, Component.translatable("screen.competitivetoolkit." + key, other), left + 10, y,
                speed > other ? 0x80FF90 : speed < other ? 0xFF8080 : 0xE0C070);
    }
}
