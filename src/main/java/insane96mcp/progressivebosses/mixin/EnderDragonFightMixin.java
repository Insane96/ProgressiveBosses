package insane96mcp.progressivebosses.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import insane96mcp.insanelib.core.feature.Feature;
import insane96mcp.progressivebosses.mixin.accessor.EndSpikeAccessor;
import insane96mcp.progressivebosses.module.dragon.DragonFeature;
import insane96mcp.progressivebosses.module.dragon.data.DragonDefinition;
import insane96mcp.progressivebosses.module.dragon.data.LootComponent;
import insane96mcp.progressivebosses.module.dragon.data.SpikesComponent;
import insane96mcp.progressivebosses.utils.LogHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import net.minecraft.world.level.levelgen.feature.EndSpikeFeature;
import net.minecraft.world.phys.AABB;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Mixin(EnderDragonFight.class)
public class EnderDragonFightMixin {

	@Shadow @Final private ServerLevel level;

	@Shadow @Nullable
	private BlockPos exitPortalLocation;


	@Shadow private boolean dragonKilled;

	@Shadow @Final private ServerBossEvent dragonEvent;

	/// If the respawning crystals give a level that has no definition, the respawn fails and the crystals drop
	@WrapWithCondition(method = "tryRespawn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/dimension/end/EnderDragonFight;respawnDragon(Ljava/util/List;)V"))
	private boolean progressivebosses$preventUndefinedLevelRespawn(EnderDragonFight instance, List<EndCrystal> crystals) {
		if (!Feature.isEnabled(DragonFeature.class))
			return true;
		byte lvl = DragonFeature.getDragonLvl(crystals);
		if (DragonFeature.getDragonDefinition(lvl).isPresent())
			return true;

		LogHelper.warn("No Dragon Definition for level %s, the respawning crystals have been dropped", lvl);
		for (EndCrystal crystal : crystals) {
			//Skip the invulnerable crystals spawned by the mod
			if (crystal.isInvulnerable())
				continue;
			ItemEntity itemEntity = new ItemEntity(this.level, crystal.getX(), crystal.getY(), crystal.getZ(), crystal.getPickResult(), 0d, 0d, 0d);
			itemEntity.setDefaultPickUpDelay();
			this.level.addFreshEntity(itemEntity);
			crystal.discard();
		}
		return false;
	}

	@Inject(method = "respawnDragon", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/dimension/end/EnderDragonFight;respawnCrystals:Ljava/util/List;", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
	private void progressivebosses$setupStrongerDragonRespawn(List<EndCrystal> respawnCrystals, CallbackInfo callback) {
		List<EndCrystal> endCrystals = this.level.getEntitiesOfClass(EndCrystal.class, new AABB(this.exitPortalLocation).inflate(48d), EndCrystal::showsBottom);
		for (EndCrystal endCrystal : endCrystals) {
			endCrystal.level().explode(endCrystal, endCrystal.getX(), endCrystal.getY(), endCrystal.getZ(), 6.0F, Level.ExplosionInteraction.NONE);
			endCrystal.discard();
			level.setBlockAndUpdate(endCrystal.blockPosition(), Blocks.AIR.defaultBlockState());
		}

		this.progressivebosses$setupRespawnLevel(respawnCrystals);
	}

	@Unique
	private boolean progressivebosses$respawnLevelSet;

	/// The respawn sequence is saved and resumed without passing from respawnDragon, so the level (and the cages) must be set again
	@Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/dimension/end/DragonRespawnStage;tick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/dimension/end/EnderDragonFight;Ljava/util/List;I)V"))
	private void progressivebosses$restoreRespawnLevel(CallbackInfo callback, @Local List<EndCrystal> respawnCrystals) {
		if (!this.progressivebosses$respawnLevelSet)
			this.progressivebosses$setupRespawnLevel(respawnCrystals);
	}

	@Unique
	private void progressivebosses$setupRespawnLevel(List<EndCrystal> respawnCrystals) {
		this.progressivebosses$respawnLevelSet = true;
		byte lvl = DragonFeature.getDragonLvl(respawnCrystals);
		DragonDefinition definition = DragonFeature.getDragonDefinition(lvl).orElse(null);
		if (definition == null) {
			LogHelper.warn("Failed to get Dragon Definition for level %s. Summoning a lvl 0", lvl);
			lvl = 0;
			definition = DragonFeature.getDragonDefinition(lvl).orElse(null);
			if (definition == null) {
				LogHelper.warn("Failed to get Dragon Definition for level %s. Dragon will be vanilla", lvl);
				return;
			}
		}
		DragonFeature.dragonLvl = lvl;
		SpikesComponent component = definition.getComponent(SpikesComponent.class).orElse(null);
		if (component == null)
			return;

		//Setup caged pillars
		List<EndSpikeFeature.EndSpike> spikes = new ArrayList<>(EndSpikeFeature.getSpikesForLevel(this.level));
		//Order from smaller towers to bigger ones
		spikes.sort(Comparator.comparingInt(EndSpikeFeature.EndSpike::getRadius));

		//Reset all spikes
		for (EndSpikeFeature.EndSpike spike : spikes) {
			((EndSpikeAccessor) spike).setGuarded(false);
		}

		for (int i = 0; i < component.cages; i++) {
			if (i >= spikes.size())
				break;
			((EndSpikeAccessor) spikes.get(i)).setGuarded(true);
		}
	}

	/// Control egg drop via Definition
	@ModifyExpressionValue(method = "setDragonKilled", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/dimension/end/EnderDragonFight;hasPreviouslyKilledDragon:Z", ordinal = 0))
	public boolean progressivebosses$controlEggDrop(boolean previouslyKilled, EnderDragon dragon) {
		if (!Feature.isEnabled(DragonFeature.class))
			return previouslyKilled;
		boolean shouldDropEgg = DragonFeature.getDragonDefinition(dragon)
				.flatMap(definition -> definition.getComponent(LootComponent.class))
				.map(component -> component.dropsEgg)
				.orElse(previouslyKilled);
		return !shouldDropEgg;
	}

	@Inject(method = "onCrystalDestroyed", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/dimension/end/EnderDragonFight;updateCrystalCount()V", shift = At.Shift.AFTER))
	public void progressivebosses$onCrystalDestroyed(EndCrystal pCrystal, DamageSource pDmgSrc, CallbackInfo ci) {
		DragonFeature.onCrystalDestroyed((EnderDragonFight) (Object) this, pCrystal, pDmgSrc);
	}
}
