package insane96mcp.progressivebosses.module.wither.block;

import insane96mcp.progressivebosses.ProgressiveBosses;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Consumer;

public class CorruptedSoulSandItem extends BlockItem {
    public CorruptedSoulSandItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);

        TypedEntityData<BlockEntityType<?>> blockEntityData = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        int lvl = blockEntityData != null ? blockEntityData.copyTagWithoutId().getIntOr("lvl", 0) : 0;
        tooltip.accept(Component.translatable(ProgressiveBosses.MOD_ID + ".corrupted_soul_sand.corruption_level", lvl).withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable(ProgressiveBosses.MOD_ID + ".corrupted_soul_sand.info").withStyle(ChatFormatting.DARK_AQUA));
    }
}
