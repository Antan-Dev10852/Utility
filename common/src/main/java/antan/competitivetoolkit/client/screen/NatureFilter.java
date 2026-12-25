package antan.competitivetoolkit.client.screen;

import antan.competitivetoolkit.selection.Choice;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

final class NatureFilter {
    private static final int[] RAISE_OPTIONS = {-2, -1, 1, 2, 3, 4, 5};
    private static final int[] LOWER_OPTIONS = {-2, 1, 2, 3, 4, 5};

    private String query = "";
    private int raiseIndex;
    private int lowerIndex;

    void addWidgets(Font font, int x, int y, int width, Consumer<AbstractWidget> add, Runnable changed) {
        EditBox search = new ToolkitSearchBox(font, x, y, width, 16,
                Component.translatable("screen.competitivetoolkit.search"));
        search.setValue(query);
        search.setResponder(value -> {
            query = value;
            changed.run();
        });
        add.accept(search);
        add.accept(new ToolkitButton(x, y + 18, width, 16, label("raises", RAISE_OPTIONS[raiseIndex]), false,
                button -> {
                    raiseIndex = (raiseIndex + 1) % RAISE_OPTIONS.length;
                    button.setMessage(label("raises", RAISE_OPTIONS[raiseIndex]));
                    changed.run();
                }));
        add.accept(new ToolkitButton(x, y + 36, width, 16, label("lowers", LOWER_OPTIONS[lowerIndex]), false,
                button -> {
                    lowerIndex = (lowerIndex + 1) % LOWER_OPTIONS.length;
                    button.setMessage(label("lowers", LOWER_OPTIONS[lowerIndex]));
                    changed.run();
                }));
    }

    List<Choice> apply(List<Choice> source) {
        String needle = query.toLowerCase(Locale.ROOT);
        int raise = RAISE_OPTIONS[raiseIndex];
        int lower = LOWER_OPTIONS[lowerIndex];
        return source.stream()
                .filter(choice -> Component.translatable(choice.nameKey()).getString().toLowerCase(Locale.ROOT)
                        .contains(needle))
                .filter(choice -> raise == -2 || (raise == -1 ? neutral(choice) : !neutral(choice)
                        && choice.raised() == raise))
                .filter(choice -> lower == -2 || (!neutral(choice) && choice.lowered() == lower))
                .toList();
    }

    static boolean neutral(Choice choice) {
        return choice.raised() < 0 || choice.raised() == choice.lowered();
    }

    private static Component label(String key, int option) {
        Component value = option == -2
                ? Component.translatable("screen.competitivetoolkit.filter_any")
                : option == -1 ? Component.translatable("screen.competitivetoolkit.neutral") : StatNames.of(option);
        return Component.translatable("screen.competitivetoolkit." + key).append(": ").append(value);
    }
}
