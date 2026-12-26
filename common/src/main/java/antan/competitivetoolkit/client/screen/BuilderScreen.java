package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.CompetitiveToolkit;
import antan.competitivetoolkit.client.ClientConfigState;
import antan.competitivetoolkit.client.ModelPreview;
import antan.competitivetoolkit.client.StatMath;
import antan.competitivetoolkit.config.ClientConfig;
import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.modification.BuildPlan;
import antan.competitivetoolkit.modification.ChangeType;
import antan.competitivetoolkit.modification.ModificationResult;
import antan.competitivetoolkit.network.ApplyRequestPayload;
import antan.competitivetoolkit.network.BuilderPayload;
import antan.competitivetoolkit.selection.BuilderDetails;
import antan.competitivetoolkit.selection.BuilderMove;
import antan.competitivetoolkit.selection.Choice;
import antan.competitivetoolkit.selection.MoveOption;
import antan.competitivetoolkit.selection.PokemonEntry;
import antan.competitivetoolkit.selection.RulesetReport;
import dev.architectury.networking.NetworkManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public final class BuilderScreen extends ToolkitScreen {
    private enum Tab {
        OVERVIEW(null),
        IVS(ChangeType.IVS),
        EVS(ChangeType.EVS),
        MOVES(ChangeType.MOVES),
        NATURE(ChangeType.NATURE),
        ABILITY(ChangeType.ABILITY),
        TERA(ChangeType.TERA),
        EXTRA(null),
        RULES(null);

        private final ChangeType type;

        Tab(ChangeType type) {
            this.type = type;
        }
    }

    private record RuleLine(Component text, int indent, int color) {
    }

    private record Preset(String key, List<Integer> values) {
    }

    private static final int MOVE_ROWS = 5;
    private static final int NATURE_ROWS = 4;
    private static final int COMPACT_MOVE_ROWS = 7;
    private static final int MOVE_SLOTS = 4;
    private static final int RULE_ROWS = 10;
    private static final int PERFECT_IV = 31;
    private static final int TAB_STEP = 32;
    private static final List<String> STAT_SPRITES =
            List.of("neutral", "attack", "defense", "special_attack", "special_defense", "speed");
    private static final int[] STAT_COLORS =
            {0xFFE8E8EC, 0xFFBE3232, 0xFF3250BE, 0xFF50D2E1, 0xFFF08CBE, 0xFF5AC85A};
    private static final List<String> FILTER_KEYS =
            List.of("all", "current", "stored", "level", "tm", "egg", "tutor");
    private static final List<Integer> FILTERS = List.of(0, BuilderMove.CURRENT, BuilderMove.STORED,
            BuilderMove.LEVEL, BuilderMove.TM, BuilderMove.EGG, BuilderMove.TUTOR);
    private static final List<String> CATEGORIES = List.of("", "physical", "special", "status");
    private static final List<Preset> PRESETS = List.of(
            new Preset("preset_physical", List.of(0, 252, 0, 0, 4, 252)),
            new Preset("preset_special", List.of(0, 0, 0, 252, 4, 252)),
            new Preset("preset_defense", List.of(252, 0, 252, 0, 4, 0)),
            new Preset("preset_special_defense", List.of(252, 0, 4, 0, 252, 0)),
            new Preset("preset_reset", List.of(0, 0, 0, 0, 0, 0)));

    private final List<Integer> evs = new ArrayList<>();
    private final List<Integer> ivs = new ArrayList<>();
    private final Map<Integer, String> moveChanges = new TreeMap<>();
    private final List<EditBox> statBoxes = new ArrayList<>();
    private final List<AbstractWidget> rows = new ArrayList<>();
    private final ModelPreview preview = new ModelPreview(true);
    private final ScrollingDescription description = new ScrollingDescription();
    private final NatureFilter natureFilter = new NatureFilter();
    private BuilderDetails details;
    private Tab tab = Tab.OVERVIEW;
    private String nature = "";
    private String ability = "";
    private String tera = "";
    private int filter;
    private int category;
    private String typeFilter = "";
    private boolean pickingType;
    private String moveQuery = "";
    private int page;
    private MoveOption focused;
    private boolean discard = true;
    private Button previous;
    private Button next;
    private Button apply;
    private Button undo;
    private final ExtrasTab extras = new ExtrasTab();
    private Component status;
    private int statusColor;

    BuilderScreen(PartyView party, PokemonEntry entry) {
        super(party, entry);
    }

    public void accept(BuilderPayload payload) {
        BuilderDetails received = payload.details();
        if (!received.pokemonId().equals(entry.id())) {
            return;
        }
        details = received;
        extras.load(received.extras());
        entry = payload.entry();
        party.update(entry);
        if (discard) {
            clearPending();
            discard = false;
        }
        rebuildWidgets();
    }

    public void showResult(ModificationResult result) {
        status = result.message();
        statusColor = result.isSuccess() ? 0x80FF90 : 0xFF8080;
        discard = result.isSuccess();
    }

    private void clearPending() {
        evs.clear();
        evs.addAll(entry.evs());
        ivs.clear();
        ivs.addAll(entry.ivs());
        moveChanges.clear();
        nature = "";
        ability = "";
        tera = "";
        extras.reset();
    }

    private BuildPlan plan() {
        if (details == null) {
            return BuildPlan.empty();
        }
        return new BuildPlan(
                ivs.equals(entry.ivs()) ? List.of() : List.copyOf(ivs),
                evs.equals(entry.evs()) ? List.of() : List.copyOf(evs),
                nature.equals(entry.natureId()) ? "" : nature,
                ability.equals(entry.abilityId()) ? "" : ability,
                tera.equals(entry.teraId()) ? "" : tera,
                moveChanges.entrySet().stream()
                        .map(change -> new BuildPlan.SlotMove(change.getKey(), change.getValue()))
                        .toList(),
                0, extras.pending());
    }

    private int cost(BuildPlan plan) {
        ServerConfig rules = ClientConfigState.serverRules();
        int cost = 0;
        cost += plan.ivs().isEmpty() ? 0 : rules.builderCost(ChangeType.IVS);
        cost += plan.evs().isEmpty() ? 0 : rules.builderCost(ChangeType.EVS);
        cost += plan.nature().isEmpty() ? 0 : rules.builderCost(ChangeType.NATURE);
        cost += plan.ability().isEmpty() ? 0 : rules.builderCost(ChangeType.ABILITY);
        cost += plan.tera().isEmpty() ? 0 : rules.builderCost(ChangeType.TERA);
        cost += plan.moves().isEmpty() ? 0 : rules.builderCost(ChangeType.MOVES);
        return cost + extras.cost();
    }

    @Override
    protected void init() {
        super.init();
        rows.clear();
        statBoxes.clear();
        previous = null;
        next = null;
        apply = null;
        undo = null;
        ServerConfig rules = ClientConfigState.serverRules();
        for (Tab value : Tab.values()) {
            addRenderableWidget(new ToolkitButton(left + 6 + value.ordinal() * TAB_STEP, top + 22, TAB_STEP - 1, 16,
                    Component.translatable("screen.competitivetoolkit.tab_" + value.name().toLowerCase(Locale.ROOT)),
                    value == tab, button -> {
                tab = value;
                page = 0;
                pickingType = false;
                rebuildWidgets();
            })).active = value.type == null || rules.isTabEnabled(value.type);
        }
        if (details == null) {
            return;
        }
        switch (tab) {
            case OVERVIEW -> initCurrentMoves();
            case IVS, EVS -> initStats();
            case MOVES -> initMoves();
            case NATURE -> initNatures();
            case ABILITY -> initAbilities();
            case TERA -> initTera();
            case RULES -> initPager(10, 34);
            case EXTRA -> extras.init(left, top, this::addRenderableWidget, this::rebuildWidgets);
        }
        apply = addRenderableWidget(new ToolkitButton(left + PANEL_WIDTH - 68, top + PANEL_HEIGHT - 24, 62, 18,
                Component.translatable("screen.competitivetoolkit.apply"), false,
                button -> NetworkManager.sendToServer(new ApplyRequestPayload(data.hand(), entry.id(), plan()))));
        undo = addRenderableWidget(new ToolkitButton(left + PANEL_WIDTH - 90, top + PANEL_HEIGHT - 24, 20, 18,
                Component.literal("X"), false, button -> {
            clearPending();
            rebuildWidgets();
        }));
    }

    private void initCurrentMoves() {
        for (int index = 0; index < details.currentMoves().size(); index++) {
            MoveOption move = option(details.currentMoves().get(index));
            if (move == null) {
                continue;
            }
            addRenderableWidget(new MoveButton(left + 180, top + 58 + index * 13, 110, 12, move, false, button -> {
                tab = Tab.MOVES;
                filter = FILTERS.indexOf(BuilderMove.CURRENT);
                page = 0;
                focused = move;
                rebuildWidgets();
            })).active = ClientConfigState.serverRules().isTabEnabled(ChangeType.MOVES);
        }
    }

    private void initStats() {
        for (int index = 0; index < values().size(); index++) {
            int stat = index;
            int y = top + 56 + index * 18;
            EditBox box = new ToolkitSearchBox(font, left + 180, y, 30, 16, Component.empty());
            box.setMaxLength(tab == Tab.IVS ? 2 : 3);
            box.setFilter(text -> text.chars().allMatch(Character::isDigit));
            box.setValue(String.valueOf(values().get(index)));
            box.setResponder(text -> {
                int typed = text.isEmpty() ? 0 : Integer.parseInt(text);
                int allowed = Math.min(typed, maximum(stat));
                values().set(stat, allowed);
                if (allowed != typed) {
                    statBoxes.get(stat).setValue(String.valueOf(allowed));
                }
            });
            box.setEditable(editable());
            statBoxes.add(addRenderableWidget(box));
            addRenderableWidget(new ToolkitButton(left + 212, y, 16, 16, Component.literal("-"), false,
                    button -> changeStat(stat, -step()))).active = editable();
            addRenderableWidget(new ToolkitButton(left + 230, y, 16, 16, Component.literal("+"), false,
                    button -> changeStat(stat, step()))).active = editable();
        }
        addRenderableWidget(new ToolkitButton(left + 190, top + 40, 56, 14,
                Component.translatable("screen.competitivetoolkit.stats"), false, button -> openPreview()));
        if (tab == Tab.EVS) {
            for (int index = 0; index < PRESETS.size(); index++) {
                Preset preset = PRESETS.get(index);
                presetButton(index, preset.key(), () -> applyPreset(preset.values()));
            }
        } else {
            presetButton(0, "preset_perfect", () -> applyPreset(Collections.nCopies(6, PERFECT_IV)));
            presetButton(1, "preset_zero_attack", () -> setStat(1, 0));
            presetButton(2, "preset_zero_speed", () -> setStat(5, 0));
        }
    }

    private void openPreview() {
        minecraft.setScreen(new StatPreviewScreen(party, entry, this, details.baseStats(), details.singleHp(),
                new StatPreviewScreen.Spread(entry.ivs(), entry.evs(), nature(entry.natureId())),
                new StatPreviewScreen.Spread(List.copyOf(ivs), List.copyOf(evs), nature(chosenNature()))));
    }

    private Choice nature(String id) {
        return data.natures().stream().filter(value -> value.id().equals(id)).findFirst().orElse(null);
    }

    private void presetButton(int index, String key, Runnable action) {
        addRenderableWidget(new ToolkitButton(left + 6 + index * 33, top + PANEL_HEIGHT - 24, 32, 18,
                Component.translatable("screen.competitivetoolkit." + key), false, button -> action.run()))
                .active = editable();
    }

    private void applyPreset(List<Integer> preset) {
        for (int stat = 0; stat < preset.size(); stat++) {
            values().set(stat, 0);
        }
        for (int stat = 0; stat < preset.size(); stat++) {
            values().set(stat, Math.min(preset.get(stat), maximum(stat)));
        }
        rebuildWidgets();
    }

    private void setStat(int stat, int value) {
        statBoxes.get(stat).setValue(String.valueOf(value));
    }

    private void initMoves() {
        EditBox search = new ToolkitSearchBox(font, left + 10, top + 40, 126, 16,
                Component.translatable("screen.competitivetoolkit.search"));
        search.setValue(moveQuery);
        search.setResponder(value -> {
            moveQuery = value;
            page = 0;
            if (!pickingType) {
                refreshMoves();
            }
        });
        addRenderableWidget(search);
        addRenderableWidget(new ToolkitButton(left + 10, top + 57, 126, 15,
                Component.translatable("screen.competitivetoolkit.filter_" + FILTER_KEYS.get(filter)), false,
                button -> {
            filter = (filter + 1) % FILTERS.size();
            page = 0;
            rebuildWidgets();
        }));
        addRenderableWidget(new ToolkitButton(left + 10, top + 73, 62, 15, typeFilter.isEmpty()
                ? Component.translatable("screen.competitivetoolkit.filter_type")
                : Types.name(typeFilter), pickingType, button -> {
            pickingType = !pickingType;
            rebuildWidgets();
        }));
        addRenderableWidget(new ToolkitButton(left + 74, top + 73, 62, 15, Component.translatable(
                "screen.competitivetoolkit.filter_category" + (category == 0 ? "" : "_" + CATEGORIES.get(category))),
                false, button -> {
            category = (category + 1) % CATEGORIES.size();
            page = 0;
            rebuildWidgets();
        }));
        initPager(10, 114);
        initViewOptions();
        if (pickingType) {
            initTypeGrid();
        } else {
            refreshMoves();
        }
        initSlots();
    }

    private void initViewOptions() {
        ClientConfig settings = ClientConfigState.client();
        addRenderableWidget(new ToolkitButton(left + 34, top + PANEL_HEIGHT - 24, 44, 18, Component.translatable(
                "screen.competitivetoolkit.sort_" + settings.moveSort().name().toLowerCase(Locale.ROOT)), false,
                button -> changeView(settings::cycleMoveSort)));
        addRenderableWidget(new ToolkitButton(left + 79, top + PANEL_HEIGHT - 24, 16, 18, Component.literal("="),
                settings.compactMoveList(), button -> changeView(settings::toggleCompactMoveList)));
        ToolkitButton favorite = new ToolkitButton(left + 96, top + PANEL_HEIGHT - 24, 16, 18,
                Component.literal("*"), focused != null && settings.isFavorite(focused.id()),
                button -> changeView(() -> settings.toggleFavorite(focused.id())));
        favorite.active = focused != null;
        addRenderableWidget(favorite);
    }

    private void changeView(Runnable change) {
        change.run();
        ClientConfigState.save();
        page = 0;
        rebuildWidgets();
    }

    private static Comparator<MoveOption> order() {
        ClientConfig settings = ClientConfigState.client();
        Comparator<MoveOption> byName = Comparator.comparing(move -> move.name().getString());
        Comparator<MoveOption> chosen = switch (settings.moveSort()) {
            case NAME -> byName;
            case POWER -> Comparator.comparingDouble(MoveOption::power).reversed().thenComparing(byName);
            case ACCURACY -> Comparator.comparingDouble(MoveOption::accuracy).reversed().thenComparing(byName);
            case TYPE -> Comparator.comparing(MoveOption::typeId).thenComparing(byName);
        };
        return Comparator.<MoveOption, Boolean>comparing(move -> !settings.isFavorite(move.id()))
                .thenComparing(chosen);
    }

    private void initTypeGrid() {
        addRenderableWidget(new ToolkitButton(left + 10, top + 91, 30, 17,
                Component.translatable("screen.competitivetoolkit.filter_any"), typeFilter.isEmpty(),
                button -> pickType("")));
        for (int index = 0; index < Types.ELEMENTAL.size(); index++) {
            String type = Types.ELEMENTAL.get(index);
            int cell = index + 1;
            addRenderableWidget(new TypeButton(left + 10 + cell % 4 * 32, top + 91 + cell / 4 * 18, 30, 17, type,
                    type.equals(typeFilter), button -> pickType(type)));
        }
        previous.active = false;
        next.active = false;
    }

    private void pickType(String type) {
        typeFilter = type;
        pickingType = false;
        page = 0;
        rebuildWidgets();
    }

    private void initSlots() {
        int learned = details.currentMoves().size();
        for (int slot = 0; slot < MOVE_SLOTS; slot++) {
            int target = slot;
            int x = left + 146 + slot % 2 * 73;
            int y = top + 154 + slot / 2 * 14;
            String pending = moveChanges.get(slot);
            MoveOption shown = pending != null ? option(pending)
                    : slot < learned ? option(details.currentMoves().get(slot)) : null;
            Button.OnPress press = button -> assign(target);
            if (shown != null) {
                addRenderableWidget(new MoveButton(x, y, 71, 13, shown, pending != null, press));
            } else if (slot == 0 || slot <= learned || moveChanges.containsKey(slot - 1)) {
                addRenderableWidget(new ToolkitButton(x, y, 71, 13,
                        Component.translatable("screen.competitivetoolkit.learn"), false, press));
            }
        }
    }

    private void assign(int slot) {
        boolean usable = focused != null && !details.currentMoves().contains(focused.id());
        if (usable && !focused.id().equals(moveChanges.get(slot))) {
            moveChanges.values().remove(focused.id());
            moveChanges.put(slot, focused.id());
        } else {
            moveChanges.remove(slot);
        }
        int next = details.currentMoves().size();
        while (moveChanges.containsKey(next)) {
            next++;
        }
        int firstGap = next;
        moveChanges.keySet().removeIf(index -> index > firstGap);
        rebuildWidgets();
    }

    private void refreshMoves() {
        clearRows();
        String needle = moveQuery.toLowerCase(Locale.ROOT);
        int source = FILTERS.get(filter);
        List<MoveOption> matches = details.moves().stream()
                .filter(move -> source == 0 || move.has(source))
                .map(BuilderMove::move)
                .filter(move -> typeFilter.isEmpty() || move.typeId().equals(typeFilter))
                .filter(move -> category == 0 || move.categoryId().equals(CATEGORIES.get(category)))
                .filter(move -> move.name().getString().toLowerCase(Locale.ROOT).contains(needle))
                .sorted(order())
                .toList();
        boolean compact = ClientConfigState.client().compactMoveList();
        int perPage = compact ? COMPACT_MOVE_ROWS : MOVE_ROWS;
        int step = compact ? 13 : 18;
        turnPages(matches.size(), perPage);
        for (int index = page * perPage; index < Math.min(matches.size(), (page + 1) * perPage); index++) {
            MoveOption move = matches.get(index);
            rows.add(addRenderableWidget(new MoveButton(left + 10, top + 91 + (index - page * perPage) * step,
                    126, step - 1, move, move.equals(focused), button -> {
                focused = move;
                rebuildWidgets();
            })));
        }
    }

    private void initNatures() {
        natureFilter.addWidgets(font, left + 10, top + 40, 160, this::addRenderableWidget, () -> {
            page = 0;
            refreshNatures();
        });
        initPager(10, 148);
        refreshNatures();
    }

    private void refreshNatures() {
        clearRows();
        List<Choice> matches = natureFilter.apply(data.natures());
        turnPages(matches.size(), NATURE_ROWS);
        String chosen = chosenNature();
        for (int index = page * NATURE_ROWS; index < Math.min(matches.size(), (page + 1) * NATURE_ROWS); index++) {
            Choice choice = matches.get(index);
            rows.add(addRenderableWidget(new NatureButton(left + 10, top + 96 + (index - page * NATURE_ROWS) * 18,
                    160, 16, choice, choice.id().equals(chosen), button -> {
                nature = choice.id();
                refreshNatures();
            })));
        }
    }

    private void initAbilities() {
        String chosen = ability.isEmpty() ? entry.abilityId() : ability;
        for (int index = 0; index < entry.abilities().size(); index++) {
            Choice choice = entry.abilities().get(index);
            MutableComponent label = Component.translatable(choice.nameKey());
            if (choice.hidden()) {
                label = Component.translatable("screen.competitivetoolkit.hidden", label);
            }
            addRenderableWidget(new ToolkitButton(left + 10, top + 42 + index * 22, 126, 20, label,
                    choice.id().equals(chosen), button -> {
                ability = choice.id();
                rebuildWidgets();
            }));
        }
    }

    private void initTera() {
        String chosen = tera.isEmpty() ? entry.teraId() : tera;
        for (int index = 0; index < Types.TERA.size(); index++) {
            String type = Types.TERA.get(index);
            addRenderableWidget(new TypeButton(left + 6 + index % 4 * 72, top + 58 + index / 4 * 22, 70, 20, type,
                    Types.teraId(type).equals(chosen), button -> {
                tera = Types.teraId(type);
                rebuildWidgets();
            }));
        }
    }

    private void initPager(int previousX, int nextX) {
        previous = addRenderableWidget(new ToolkitButton(left + previousX, top + PANEL_HEIGHT - 24, 22, 18,
                Component.literal("<"), false, button -> turn(-1)));
        next = addRenderableWidget(new ToolkitButton(left + nextX, top + PANEL_HEIGHT - 24, 22, 18,
                Component.literal(">"), false, button -> turn(1)));
    }

    private void turnPages(int size, int perPage) {
        int lastPage = Math.max(0, (size - 1) / perPage);
        page = Math.clamp(page, 0, lastPage);
        previous.active = page > 0;
        next.active = page < lastPage;
    }

    private void clearRows() {
        rows.forEach(this::removeWidget);
        rows.clear();
    }

    private void turn(int direction) {
        page += direction;
        rebuildWidgets();
    }

    private List<Integer> values() {
        return tab == Tab.IVS ? ivs : evs;
    }

    private boolean editable() {
        return tab == Tab.IVS || ClientConfigState.serverRules().pokeBuilderEvEditing();
    }

    private int maximum(int stat) {
        if (tab == Tab.IVS) {
            return PERFECT_IV;
        }
        ServerConfig rules = ClientConfigState.serverRules();
        int others = total(evs) - evs.get(stat);
        return Math.max(0, Math.min(rules.evPerStatLimit(), rules.evTotalLimit() - others));
    }

    private int step() {
        if (tab == Tab.IVS) {
            return hasControlDown() ? PERFECT_IV : hasShiftDown() ? 5 : 1;
        }
        return hasControlDown() ? ServerConfig.MAX_EV_PER_STAT : hasShiftDown() ? 32 : 4;
    }

    private void changeStat(int stat, int amount) {
        setStat(stat, Math.clamp(values().get(stat) + amount, 0, maximum(stat)));
    }

    private static int total(List<Integer> numbers) {
        return numbers.stream().mapToInt(Integer::intValue).sum();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (details != null && (tab == Tab.IVS || tab == Tab.EVS) && editable()
                && mouseX >= left + 88 && mouseX < left + 210) {
            int row = (int) Math.floor((mouseY - top - 56) / 18);
            if (row >= 0 && row < statBoxes.size() && scrollY != 0) {
                changeStat(row, (int) Math.signum(scrollY) * step());
                return true;
            }
        }
        return tab == Tab.MOVES && description.scroll(mouseX, mouseY, scrollY)
                || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (details == null) {
            label(graphics, Component.translatable("screen.competitivetoolkit.loading"), 6, 44, 288, 14, 0x9A9AAA);
            return;
        }
        BuildPlan plan = plan();
        ServerConfig rules = ClientConfigState.serverRules();
        boolean legal = plan.evs().isEmpty() || total(evs) <= rules.evTotalLimit()
                && evs.stream().allMatch(value -> value <= rules.evPerStatLimit());
        apply.active = !plan.isEmpty() && legal;
        undo.active = !plan.isEmpty();
        switch (tab) {
            case OVERVIEW -> renderOverview(graphics, partialTick);
            case IVS, EVS -> renderStats(graphics, mouseX, mouseY, legal);
            case MOVES -> renderMove(graphics);
            case NATURE -> renderNature(graphics);
            case ABILITY -> renderAbility(graphics);
            case TERA -> label(graphics, Component.translatable("screen.competitivetoolkit.current_tera",
                    Types.name(Types.path(entry.teraId()))), 6, 42, 288, 14, 0x9A9AAA);
            case RULES -> renderRules(graphics);
            case EXTRA -> extras.render(graphics, font, left, top);
        }
        int cost = cost(plan);
        if (cost > 0) {
            Component text = Component.translatable("screen.competitivetoolkit.cost", cost);
            graphics.drawString(font, text, left + PANEL_WIDTH - 93 - font.width(text), top + PANEL_HEIGHT - 19,
                    0x80FF90);
        }
        renderStatus(graphics, plan);
    }

    private void renderStatus(GuiGraphics graphics, BuildPlan plan) {
        Component message = status;
        int color = statusColor;
        if (details.remaining() == 0) {
            message = Component.translatable("screen.competitivetoolkit.breaks_on_close");
            color = 0xFFB040;
        } else if (details.remaining() == 1 && !details.claimed() && !plan.isEmpty()) {
            message = Component.translatable("screen.competitivetoolkit.last_charge");
            color = 0xFFB040;
        }
        if (message != null) {
            graphics.drawCenteredString(font, message, left + PANEL_WIDTH / 2,
                    Math.min(height - 9, top + PANEL_HEIGHT + 3), color);
        }
    }

    private void renderOverview(GuiGraphics graphics, float partialTick) {
        Sections.box(graphics, left + 180, top + 112, 110, 70);
        if (!preview.render(graphics, entry.speciesId(), entry.aspects(), left + 186, top + 112, 104, 70, partialTick)
                && !entry.icon().isEmpty()) {
            graphics.pose().pushPose();
            graphics.pose().translate(left + 211, top + 123, 0);
            graphics.pose().scale(3.0F, 3.0F, 1.0F);
            graphics.renderItem(entry.icon(), 0, 0);
            graphics.pose().popPose();
        }
        info(graphics, 0, "species", entry.species());
        info(graphics, 1, "form", Component.literal(details.form()));
        info(graphics, 2, "level", number(entry.level()));
        info(graphics, 3, "trainer", Component.literal(details.originalTrainer()));
        info(graphics, 4, "nature", choiceName(data.natures(), entry.natureId()));
        info(graphics, 5, "ability", choiceName(entry.abilities(), entry.abilityId()));
        info(graphics, 6, "tera", Types.name(Types.path(entry.teraId())));
        info(graphics, 7, "held_item", details.heldItem().isEmpty()
                ? Component.literal("-") : details.heldItem().getHoverName());
        info(graphics, 8, "iv_total", Component.literal(total(entry.ivs()) + " / 186"));
        info(graphics, 9, "ev_total", number(total(entry.evs())));
        label(graphics, Component.translatable("screen.competitivetoolkit.moves"), 180, 44, 110, 13, 0x9A9AAA);
        if (details.remaining() >= 0) {
            graphics.drawString(font, Component.translatable("item.competitivetoolkit.builder_remaining",
                    details.remaining()), left + 10, top + PANEL_HEIGHT - 19, 0x7FE3F0);
        }
    }

    private void info(GuiGraphics graphics, int row, String key, Component value) {
        Sections.field(graphics, font, Component.translatable("screen.competitivetoolkit.label_" + key), value,
                left + 10, top + 42 + row * 14, 166, 13, 0xFFFFFF);
    }

    private int statValue(int stat, List<Integer> withIvs, List<Integer> withEvs, String natureId) {
        Choice choice = data.natures().stream().filter(value -> value.id().equals(natureId))
                .findFirst().orElse(null);
        return StatMath.value(stat, details.baseStats().get(stat), withIvs.get(stat), withEvs.get(stat),
                entry.level(), choice == null ? -1 : choice.raised(), choice == null ? -1 : choice.lowered(),
                details.singleHp());
    }

    private String chosenNature() {
        return nature.isEmpty() ? entry.natureId() : nature;
    }

    private void renderStats(GuiGraphics graphics, int mouseX, int mouseY, boolean legal) {
        boolean individual = tab == Tab.IVS;
        ServerConfig rules = ClientConfigState.serverRules();
        Component tooltip = null;
        for (int index = 0; index < values().size(); index++) {
            int y = 56 + index * 18;
            graphics.blitSprite(CompetitiveToolkit.id("nature/" + STAT_SPRITES.get(index)), left + 6, top + y, 80, 16);
            boolean light = index != 1 && index != 2;
            graphics.drawString(font, StatNames.of(index), left + 10, top + y + 4, light ? 0x15161F : 0xFFFFFF, false);
            Sections.box(graphics, left + 88, top + y, 90, 16);
            float fraction = values().get(index) / (float) (individual ? PERFECT_IV : ServerConfig.MAX_EV_PER_STAT);
            graphics.fill(left + 90, top + y + 4, left + 176, top + y + 12, 0xFF151722);
            graphics.fill(left + 90, top + y + 4, left + 90 + Math.round(86 * Math.clamp(fraction, 0.0F, 1.0F)),
                    top + y + 12, STAT_COLORS[index]);
            int before = statValue(index, entry.ivs(), entry.evs(), entry.natureId());
            int after = statValue(index, ivs, evs, chosenNature());
            label(graphics, number(after), 250, y, 44, 16,
                    after > before ? 0x80FF90 : after < before ? 0xFF8080 : 0xC8C8D0);
            if (mouseX >= left + 250 && mouseX < left + 294 && mouseY >= top + y && mouseY < top + y + 16) {
                tooltip = Component.translatable("screen.competitivetoolkit.stat_change", before, after);
            }
        }
        Component summary = individual
                ? Component.translatable("screen.competitivetoolkit.perfect_count",
                        ivs.stream().filter(value -> value == PERFECT_IV).count())
                : Component.translatable("screen.competitivetoolkit.ev_remaining", rules.evTotalLimit() - total(evs));
        label(graphics, summary, 6, 40, 180, 14, legal ? 0x80FF90 : 0xFF6060);
        label(graphics, Component.translatable("screen.competitivetoolkit.stat"), 250, 40, 44, 14, 0x9A9AAA);
        label(graphics, Component.translatable(editable()
                        ? "screen.competitivetoolkit.stat_hint"
                        : "message.competitivetoolkit.ev_editing_disabled"), 6, 166, 288, 14,
                editable() ? 0x9A9AAA : 0xFF6060);
        if (tooltip != null) {
            graphics.renderTooltip(font, tooltip, mouseX, mouseY);
        }
    }

    private void renderMove(GuiGraphics graphics) {
        label(graphics, Component.translatable("screen.competitivetoolkit.replace"), 146, 141, 144, 12, 0xE0C070);
        if (focused == null) {
            return;
        }
        int x = left + 146;
        int y = MoveCard.draw(graphics, font, focused, x, top + 40);
        description.render(graphics, font, focused, x, y, top + 139);
    }

    private void renderNature(GuiGraphics graphics) {
        Choice current = data.natures().stream().filter(value -> value.id().equals(entry.natureId()))
                .findFirst().orElse(null);
        label(graphics, Component.translatable("screen.competitivetoolkit.current"), 178, 40, 116, 13, 0x9A9AAA);
        NaturePanel.describe(graphics, font, current, left + 178, top + 54, 116,
                stat -> statValue(stat, ivs, evs, entry.natureId()));
        if (!nature.isEmpty() && !nature.equals(entry.natureId())) {
            Choice chosen = data.natures().stream().filter(value -> value.id().equals(nature))
                    .findFirst().orElse(null);
            label(graphics, Component.translatable("screen.competitivetoolkit.new"), 178, 108, 116, 13, 0x9A9AAA);
            NaturePanel.describe(graphics, font, chosen, left + 178, top + 122, 116,
                    stat -> statValue(stat, ivs, evs, nature));
        }
    }

    private void renderAbility(GuiGraphics graphics) {
        label(graphics, Component.translatable("screen.competitivetoolkit.current"), 146, 42, 144, 13, 0x9A9AAA);
        label(graphics, choiceName(entry.abilities(), entry.abilityId()), 146, 56, 144, 15, 0xFFFFFF);
        if (!ability.isEmpty() && !ability.equals(entry.abilityId())) {
            label(graphics, Component.translatable("screen.competitivetoolkit.new"), 146, 76, 144, 13, 0x9A9AAA);
            label(graphics, choiceName(entry.abilities(), ability), 146, 90, 144, 15, 0xFFFFFF);
        }
    }

    private List<RuleLine> ruleLines() {
        List<RuleLine> lines = new ArrayList<>();
        for (RulesetReport report : details.reports()) {
            lines.add(verdict("screen.competitivetoolkit.rules_", report.name(), report.issues().isEmpty()));
            report.issues().forEach(issue -> lines.add(new RuleLine(issue, 8, 0xE0C070)));
            lines.add(verdict("screen.competitivetoolkit.team_", report.name(), report.teamIssues().isEmpty()));
            report.teamIssues().forEach(issue -> lines.add(new RuleLine(issue, 8, 0xE0C070)));
        }
        if (details.reports().isEmpty()) {
            lines.add(new RuleLine(Component.translatable("screen.competitivetoolkit.rules_none"), 0, 0x9A9AAA));
        }
        return lines;
    }

    private static RuleLine verdict(String prefix, String name, boolean legal) {
        return new RuleLine(Component.translatable(prefix + (legal ? "legal" : "illegal"), name), 0,
                legal ? 0x80FF90 : 0xFF8080);
    }

    private void renderRules(GuiGraphics graphics) {
        List<RuleLine> lines = ruleLines();
        turnPages(lines.size(), RULE_ROWS);
        for (int index = page * RULE_ROWS; index < Math.min(lines.size(), (page + 1) * RULE_ROWS); index++) {
            RuleLine line = lines.get(index);
            label(graphics, line.text(), 6 + line.indent(), 42 + (index - page * RULE_ROWS) * 14,
                    288 - line.indent(), 13, line.color());
        }
    }

    private void label(GuiGraphics graphics, Component component, int x, int y, int width, int height, int color) {
        Sections.label(graphics, font, component, left + x, top + y, width, height, color);
    }

    private MoveOption option(String moveId) {
        return details.moves().stream().map(BuilderMove::move).filter(move -> move.id().equals(moveId))
                .findFirst().orElse(null);
    }

    private static Component choiceName(List<Choice> choices, String id) {
        return choices.stream().filter(choice -> choice.id().equals(id)).findFirst()
                .map(choice -> (Component) Component.translatable(choice.nameKey()))
                .orElseGet(() -> Component.literal(id));
    }

    private static Component number(int value) {
        return Component.literal(String.valueOf(value));
    }
}
