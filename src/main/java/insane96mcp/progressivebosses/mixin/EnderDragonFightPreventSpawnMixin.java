package insane96mcp.progressivebosses.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import insane96mcp.progressivebosses.module.dragon.DragonFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.Nullable;

@Mixin(EnderDragonFight.class)
public abstract class EnderDragonFightPreventSpawnMixin {

	@Shadow private boolean dragonKilled;

	@Shadow private boolean hasPreviouslyKilledDragon;

	@Shadow @Final private ServerLevel level;

	@Shadow @Nullable private BlockPos exitPortalLocation;

	@Definition(id = "dragonKilled", field = "Lnet/minecraft/world/level/dimension/end/EnderDragonFight;dragonKilled:Z")
	@Expression("this.dragonKilled = false")
	@WrapOperation(method = "scanState", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 1))
	private void progressivebosses$spawnGuardianCrystals(EnderDragonFight instance, boolean value, Operation<Void> original) {
		this.dragonKilled = true;
		for (Direction direction : Direction.Plane.HORIZONTAL) {
			EndCrystal crystal = EntityType.END_CRYSTAL.create(this.level, EntitySpawnReason.EVENT);
			crystal.setInvulnerable(true);
			crystal.setShowBottom(false);
			crystal.setPos(this.exitPortalLocation.getCenter().relative(direction, 3).add(0, 1, 0));
			this.level.addFreshEntity(crystal);
		}
		// The respawn sequence is started by DragonFeature#levelTick as soon as a player approaches
	}

	@Definition(id = "enderdragon", local = @Local(type = EnderDragon.class))
	@Expression("enderdragon != null")
	@WrapOperation(method = "setRespawnStage", at = @At("MIXINEXTRAS:EXPRESSION"))
	public boolean progressivebosses$preventDragonAdvancement(Object left, Object right, Operation<Boolean> original) {
		// The first dragon is summoned by the mod, not by the players
		return this.hasPreviouslyKilledDragon && original.call(left, right);
	}
}
