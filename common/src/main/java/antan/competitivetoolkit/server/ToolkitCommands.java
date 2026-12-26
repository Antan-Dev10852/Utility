package antan.competitivetoolkit.server;

import antan.competitivetoolkit.config.Ruleset;
import antan.competitivetoolkit.config.ServerConfig;
import antan.competitivetoolkit.config.ServerConfigManager;
import antan.competitivetoolkit.item.ToolkitItem;
import antan.competitivetoolkit.permission.Permissions;
import antan.competitivetoolkit.selection.RulesetAnalyzer;
import antan.competitivetoolkit.selection.SelectionService;
import com.cobblemon.mod.common.Cobblemon;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

import java.util.ArrayList;
import java.util.List;

public final class ToolkitCommands {
    private static final int RELOAD_LEVEL = 3;

    private ToolkitCommands() {
    }

    public static void register() {
        CommandRegistrationEvent.EVENT.register((dispatcher, registry, selection) -> dispatcher.register(
                Commands.literal("competitivetoolkit")
                        .then(Commands.literal("reload")
                                .requires(source -> Permissions.has(source, "admin.reload",
                                        source.hasPermission(RELOAD_LEVEL)))
                                .executes(ToolkitCommands::reload))
                        .then(Commands.literal("edit")
                                .requires(source -> Permissions.has(source, "admin.edit", source.hasPermission(
                                        ServerConfigManager.get().ownershipBypassPermissionLevel())))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(ToolkitCommands::edit)))
                        .then(HistoryCommands.history())
                        .then(HistoryCommands.undo())
                        .then(Commands.literal("check")
                                .then(Commands.argument("ruleset", StringArgumentType.string())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                                ServerConfigManager.get().rulesets().keySet().stream()
                                                        .map(StringArgumentType::escapeIfRequired), builder))
                                        .executes(context -> check(context, context.getSource().getPlayerOrException()))
                                        .then(Commands.argument("player", EntityArgument.player())
                                                .requires(source -> Permissions.has(source, "admin.check", source.hasPermission(
                                                        ServerConfigManager.get().ownershipBypassPermissionLevel())))
                                                .executes(context -> check(context,
                                                        EntityArgument.getPlayer(context, "player"))))))));
    }

    private static int reload(CommandContext<CommandSourceStack> context) {
        ServerConfigManager.reload(context.getSource().getServer());
        context.getSource().sendSuccess(
                () -> Component.translatable("command.competitivetoolkit.reloaded"), true);
        return 1;
    }

    private static int edit(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer actor = context.getSource().getPlayerOrException();
        ServerPlayer target = EntityArgument.getPlayer(context, "player");
        for (InteractionHand hand : InteractionHand.values()) {
            if (actor.getItemInHand(hand).getItem() instanceof ToolkitItem item) {
                SelectionService.open(actor, target, hand, item.toolkitId());
                return 1;
            }
        }
        context.getSource().sendFailure(Component.translatable("message.competitivetoolkit.wrong_item"));
        return 0;
    }

    private static int check(CommandContext<CommandSourceStack> context, ServerPlayer target) {
        String name = StringArgumentType.getString(context, "ruleset");
        ServerConfig config = ServerConfigManager.get();
        Ruleset rules = config.rulesets().get(name);
        if (rules == null) {
            context.getSource().sendFailure(Component.translatable("command.competitivetoolkit.unknown_ruleset", name));
            return 0;
        }
        List<Pokemon> party = new ArrayList<>();
        Cobblemon.INSTANCE.getStorage().getParty(target).forEach(party::add);
        List<Component> issues = RulesetAnalyzer.full(party, rules);
        context.getSource().sendSuccess(() -> Component.translatable(issues.isEmpty()
                ? "screen.competitivetoolkit.rules_legal"
                : "screen.competitivetoolkit.rules_illegal", name), false);
        issues.forEach(issue -> context.getSource().sendSuccess(() -> issue, false));
        return issues.isEmpty() ? 1 : 0;
    }
}
