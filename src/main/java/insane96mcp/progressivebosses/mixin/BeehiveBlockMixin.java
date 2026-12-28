package insane96mcp.progressivebosses.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import insane96mcp.progressivebosses.module.wither.entity.PBWither;
import insane96mcp.progressivebosses.module.wither.entity.skull.PBWitherSkull;
import net.minecraft.world.level.block.BeehiveBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Bees get out of a hive destroyed by the Progressive Bosses' Wither or its skulls, like with the vanilla ones.
 */
@Mixin(BeehiveBlock.class)
public abstract class BeehiveBlockMixin {
	@WrapOperation(method = "getDrops", at = @At(value = "CONSTANT", args = "classValue=net/minecraft/world/entity/boss/wither/WitherBoss"))
	private boolean progressivebosses$pbWitherReleasesBees(Object entity, Operation<Boolean> original) {
		return original.call(entity) || entity instanceof PBWither;
	}

	@WrapOperation(method = "getDrops", at = @At(value = "CONSTANT", args = "classValue=net/minecraft/world/entity/projectile/WitherSkull"))
	private boolean progressivebosses$pbWitherSkullReleasesBees(Object entity, Operation<Boolean> original) {
		return original.call(entity) || entity instanceof PBWitherSkull;
	}
}
