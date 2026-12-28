package insane96mcp.progressivebosses.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import insane96mcp.progressivebosses.module.wither.entity.PBWither;
import net.minecraft.world.entity.ai.sensing.PiglinSpecificSensor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Makes Piglins see the Progressive Bosses' Wither as a nemesis, like the vanilla one.
 */
@Mixin(PiglinSpecificSensor.class)
public abstract class PiglinSpecificSensorMixin {
	@WrapOperation(method = "doTick", at = @At(value = "CONSTANT", args = "classValue=net/minecraft/world/entity/boss/wither/WitherBoss"))
	private boolean progressivebosses$pbWitherIsNemesis(Object entity, Operation<Boolean> original) {
		return original.call(entity) || entity instanceof PBWither;
	}
}
