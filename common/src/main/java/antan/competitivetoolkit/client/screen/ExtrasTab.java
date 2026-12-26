package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.client.ClientConfigState;
import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.modification.ChangeType;
import antan.competitivetoolkit.modification.Extras;
import antan.competitivetoolkit.modification.FriendshipChange;
import antan.competitivetoolkit.selection.ExtraDetails;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.Consumer;

final class ExtrasTab {
    private static final int ROW = 22;
    private ExtraDetails details;
    private int dynamaxLevel;
    private boolean gigantamax;
    private int friendship;
    private String gender = "";
    private String ball = "";

    void load(ExtraDetails received) {
        details = received;
    }

    void reset() {
        if (details == null) {
            return;
        }
        Extras current = details.current();
        dynamaxLevel = current.dynamaxLevel();
        gigantamax = current.gigantamax() == 1;
        friendship = current.friendship();
        gender = current.gender();
        ball = current.ball();
    }

    Extras pending() {
        if (details == null) {
            return Extras.none();
        }
        Extras current = details.current();
        return new Extras(
                dynamaxLevel == current.dynamaxLevel() ? -1 : dynamaxLevel,
                gigantamax == (current.gigantamax() == 1) ? -1 : gigantamax ? 1 : 0,
                friendship == current.friendship() ? -1 : friendship,
                gender.equals(current.gender()) ? "" : gender,
                ball.equals(current.ball()) ? "" : ball);
    }

    int cost() {
        Extras pending = pending();
        ServerConfig rules = ClientConfigState.serverRules();
        int cost = 0;
        cost += pending.dynamaxLevel() < 0 && pending.gigantamax() < 0 ? 0 : rules.builderCost(ChangeType.DYNAMAX);
        cost += pending.friendship() < 0 ? 0 : rules.builderCost(ChangeType.FRIENDSHIP);
        cost += pending.gender().isEmpty() ? 0 : rules.builderCost(ChangeType.GENDER);
        cost += pending.ball().isEmpty() ? 0 : rules.builderCost(ChangeType.BALL);
        return cost;
    }

    void init(int left, int top, Consumer<AbstractWidget> add, Runnable rebuild) {
        ServerConfig rules = ClientConfigState.serverRules();
        boolean dynamax = details.dynamax() && rules.isTabEnabled(ChangeType.DYNAMAX);
        stepper(left, top + 44, add, rebuild, dynamax,
                direction -> dynamaxLevel = Math.clamp(dynamaxLevel + direction, 0, details.maxDynamaxLevel()));
        toggle(left, top + 44 + ROW, add, rebuild,
                details.gigantamax() && rules.isTabEnabled(ChangeType.DYNAMAX),
                Component.translatable(gigantamax ? "options.on" : "options.off"), () -> gigantamax = !gigantamax);
        stepper(left, top + 44 + ROW * 2, add, rebuild, rules.isTabEnabled(ChangeType.FRIENDSHIP), direction -> {
            int step = Screen.hasControlDown() ? FriendshipChange.MAXIMUM : Screen.hasShiftDown() ? 10 : 1;
            friendship = Math.clamp(friendship + direction * step, 0, FriendshipChange.MAXIMUM);
        });
        toggle(left, top + 44 + ROW * 3, add, rebuild,
                details.genders().size() > 1 && rules.isTabEnabled(ChangeType.GENDER),
                Component.translatable("screen.competitivetoolkit.gender_" + gender),
                () -> gender = cycle(details.genders(), gender, 1));
        stepper(left, top + 44 + ROW * 4, add, rebuild,
                !details.balls().isEmpty() && rules.isTabEnabled(ChangeType.BALL),
                direction -> ball = cycle(details.balls(), ball, direction));
    }

    void render(GuiGraphics graphics, Font font, int left, int top) {
        field(graphics, font, left, top + 44, "dynamax_level",
                details.dynamax() ? Component.literal(dynamaxLevel + " / " + details.maxDynamaxLevel()) : unavailable());
        field(graphics, font, left, top + 44 + ROW, "gigantamax",
                details.gigantamax() ? Component.empty() : unavailable());
        field(graphics, font, left, top + 44 + ROW * 2, "friendship",
                Component.literal(String.valueOf(friendship)));
        field(graphics, font, left, top + 44 + ROW * 3, "gender", Component.empty());
        ItemStack stack = stack(ball);
        field(graphics, font, left, top + 44 + ROW * 4, "ball", stack.getHoverName());
        graphics.renderItem(stack, left + 262, top + 44 + ROW * 4);
    }

    private static ItemStack stack(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        return location == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.get(location));
    }

    private static Component unavailable() {
        return Component.literal("-");
    }

    private static void field(GuiGraphics graphics, Font font, int left, int y, String key, Component value) {
        Sections.field(graphics, font, Component.translatable("screen.competitivetoolkit.label_" + key), value,
                left + 10, y, 196, 18, 0xFFFFFF);
    }

    private static void stepper(int left, int y, Consumer<AbstractWidget> add, Runnable rebuild, boolean active,
                                Consumer<Integer> change) {
        ToolkitButton lower = new ToolkitButton(left + 210, y, 22, 18, Component.literal("<"), false, button -> {
            change.accept(-1);
            rebuild.run();
        });
        ToolkitButton raise = new ToolkitButton(left + 234, y, 22, 18, Component.literal(">"), false, button -> {
            change.accept(1);
            rebuild.run();
        });
        lower.active = active;
        raise.active = active;
        add.accept(lower);
        add.accept(raise);
    }

    private static void toggle(int left, int y, Consumer<AbstractWidget> add, Runnable rebuild, boolean active,
                               Component label, Runnable change) {
        ToolkitButton button = new ToolkitButton(left + 210, y, 46, 18, label, false, pressed -> {
            change.run();
            rebuild.run();
        });
        button.active = active;
        add.accept(button);
    }

    private static String cycle(List<String> values, String current, int direction) {
        int index = values.indexOf(current);
        return values.get(Math.floorMod(index < 0 ? 0 : index + direction, values.size()));
    }
}
