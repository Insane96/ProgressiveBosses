package insane96mcp.progressivebosses.module.wither.dispenser;

import insane96mcp.progressivebosses.module.wither.SummonHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.SkullBlock;

public class WitherSkullDispenseBehavior extends OptionalDispenseItemBehavior {
	/**
	 * The behavior registered before this one, used when the skull can't summon a Progressive Bosses' Wither.
	 * This allows to summon the normal wither and equip skulls from dispensers.
	 */
	private final DispenseItemBehavior fallback;

	public WitherSkullDispenseBehavior(DispenseItemBehavior fallback) {
		this.fallback = fallback;
	}

	@Override
	public ItemStack execute(BlockSource source, ItemStack stack) {
		this.setSuccess(false);
		Level level = source.level();
		Direction direction = source.state().getValue(DispenserBlock.FACING);
		BlockPos placedPos = source.pos().relative(direction);
		if (level.isEmptyBlock(placedPos) && SummonHelper.canItemSpawnPBWither(level, placedPos, stack)) {
			level.setBlock(placedPos, Blocks.WITHER_SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, direction.getAxis() == Direction.Axis.Y ? 0 : direction.getOpposite().get2DDataValue() * 4), 3);
			SummonHelper.checkSpawnFromSkullPlacement(level.getBlockState(placedPos), placedPos, level, null);

			stack.shrink(1);
			this.setSuccess(true);
			return stack;
		}

		return this.fallback.dispense(source, stack);
	}

	// The fallback plays its own sound and animation
	@Override
	protected void playSound(BlockSource source) {
		if (this.isSuccess())
			super.playSound(source);
	}

	@Override
	protected void playAnimation(BlockSource source, Direction direction) {
		if (this.isSuccess())
			super.playAnimation(source, direction);
	}
}
