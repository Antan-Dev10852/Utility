package antan.competitivetoolkit.server;

import antan.competitivetoolkit.config.ServerConfigManager;
import antan.competitivetoolkit.history.ChangeHistory;
import antan.competitivetoolkit.history.HistoryEntry;
import antan.competitivetoolkit.history.UndoService;
import antan.competitivetoolkit.modification.ChangeType;
import antan.competitivetoolkit.permission.Permissions;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Locale;

public final class HistoryCommands {
    private static final String PREFIX = "command.competitivetoolkit.history.";

    private HistoryCommands() {
    }

    static LiteralArgumentBuilder<CommandSourceStack> history() {
        return Commands.literal("history")
                .executes(context -> list(context, context.getSource().getPlayerOrException()))
                .then(Commands.argument("player", EntityArgument.player())
                        .requires(HistoryCommands::isAdmin)
                        .executes(context -> list(context, EntityArgument.getPlayer(context, "player"))));
    }

    static LiteralArgumentBuilder<CommandSourceStack> undo() {
        return Commands.literal("undo")
                .then(Commands.argument("entry", LongArgumentType.longArg(1))
                        .executes(context -> undo(context, context.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player())
                                .requires(HistoryCommands::isAdmin)
                                .executes(context -> undo(context, EntityArgument.getPlayer(context, "player")))));
    }

    private static boolean isAdmin(CommandSourceStack source) {
        return Permissions.has(source, "admin.history",
                source.hasPermission(ServerConfigManager.get().ownershipBypassPermissionLevel()));
    }

    private static boolean canUndoOwn(CommandSourceStack source) {
        return Permissions.has(source, "undo", ServerConfigManager.get().playerUndo());
    }

    private static int list(CommandContext<CommandSourceStack> context, ServerPlayer target) {
        CommandSourceStack source = context.getSource();
        List<HistoryEntry> entries = ChangeHistory.get(source.getServer()).entries(target.getUUID());
        if (entries.isEmpty()) {
            source.sendSuccess(() -> Component.translatable(PREFIX + "empty"), false);
            return 0;
        }
        boolean self = source.getPlayer() == target;
        boolean canUndo = isAdmin(source) || self && canUndoOwn(source);
        for (HistoryEntry entry : entries) {
            MutableComponent types = Component.empty();
            for (ChangeType type : entry.before().differences(entry.after())) {
                if (!types.getSiblings().isEmpty()) {
                    types.append(", ");
                }
                types.append(Component.translatable(PREFIX + "type." + type.id()));
            }
            MutableComponent line = Component.translatable(PREFIX + "entry", entry.id(),
                    Component.translatable("cobblemon.species." + entry.species().toLowerCase(Locale.ROOT)
                            .replaceAll("[^a-z0-9]", "") + ".name"),
                    types, entry.actor(), (System.currentTimeMillis() - entry.time()) / 60000L);
            if (canUndo) {
                String command = "/competitivetoolkit undo " + entry.id()
                        + (self ? "" : " " + target.getGameProfile().getName());
                line.append(" ").append(Component.translatable(PREFIX + "button")
                        .withStyle(style -> style.withColor(ChatFormatting.GOLD)
                                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))));
            }
            source.sendSuccess(() -> line, false);
        }
        return entries.size();
    }

    private static int undo(CommandContext<CommandSourceStack> context, ServerPlayer target)
            throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer actor = source.getPlayerOrException();
        if (!isAdmin(source) && !canUndoOwn(source)) {
            source.sendFailure(Component.translatable(PREFIX + "disabled"));
            return 0;
        }
        UndoService.Result result = UndoService.undo(actor, target, LongArgumentType.getLong(context, "entry"));
        Component message = Component.translatable(PREFIX + result.name().toLowerCase(Locale.ROOT));
        if (result != UndoService.Result.UNDONE) {
            source.sendFailure(message);
            return 0;
        }
        source.sendSuccess(() -> message, false);
        return 1;
    }
}
