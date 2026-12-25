package antan.competitivetoolkit.item;

import antan.competitivetoolkit.content.ToolkitItemId;
import antan.competitivetoolkit.modification.BuilderCharges;
import antan.competitivetoolkit.selection.ChangeKind;
import antan.competitivetoolkit.selection.SelectionService;
import antan.competitivetoolkit.selection.ToolkitSessions;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class ToolkitItem extends Item {
    private final ToolkitItemId toolkitId;

    public ToolkitItem(ToolkitItemId toolkitId, Properties properties) {
        super(properties);
        this.toolkitId = toolkitId;
    }

    public ToolkitItemId toolkitId() {
        return toolkitId;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (ChangeKind.of(toolkitId).isEmpty()) {
            return super.use(level, player, hand);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            SelectionService.open(serverPlayer, serverPlayer, hand, toolkitId);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (entity instanceof ServerPlayer player && toolkitId.isLimitedBuilder()
                && BuilderCharges.used(stack) >= toolkitId.builderCapacity()
                && !ToolkitSessions.isUsing(player, stack)) {
            stack.setCount(0);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(getDescriptionId() + ".description").withStyle(ChatFormatting.GRAY));
        if (toolkitId.isLimitedBuilder()) {
            lines.add(Component.translatable("item.competitivetoolkit.builder_remaining",
                    Math.max(0, toolkitId.builderCapacity() - BuilderCharges.used(stack)))
                    .withStyle(ChatFormatting.AQUA));
        }
    }
}
