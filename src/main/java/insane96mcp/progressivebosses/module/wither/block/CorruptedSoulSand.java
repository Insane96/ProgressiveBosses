package insane96mcp.progressivebosses.module.wither.block;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;


public class CorruptedSoulSand extends BaseEntityBlock {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final MapCodec<CorruptedSoulSand> CODEC = simpleCodec(CorruptedSoulSand::new);

    public CorruptedSoulSand(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public MapCodec<CorruptedSoulSand> codec() {
        return CODEC;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        BlockEntity blockentity = level.getBlockEntity(pos);
        if (blockentity instanceof CorruptedSoulSandBlockEntity) {
            if (!level.isClientSide() && !player.isCreative()) {
                ItemStack itemstack = new ItemStack(this.asItem());
                try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(blockentity.problemPath(), LOGGER)) {
                    TagValueOutput output = TagValueOutput.createWithContext(reporter, level.registryAccess());
                    blockentity.saveCustomOnly(output);
                    blockentity.removeComponentsFromTag(output);
                    BlockItem.setBlockEntityData(itemstack, blockentity.getType(), output);
                    itemstack.applyComponents(blockentity.collectComponents());
                }

                ItemEntity itementity = new ItemEntity(level, (double)pos.getX() + 0.5D, (double)pos.getY() + 0.5D, (double)pos.getZ() + 0.5D, itemstack);
                itementity.setDefaultPickUpDelay();
                level.addFreshEntity(itementity);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public RenderShape getRenderShape(BlockState p_49232_) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CorruptedSoulSandBlockEntity(pos, state);
    }
}
