package insane96mcp.progressivebosses.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import insane96mcp.progressivebosses.module.dragon.DragonFeature;
import insane96mcp.progressivebosses.module.dragon.data.SittingAttackComponent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonSittingFlamingPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.Optional;

@Mixin(DragonSittingFlamingPhase.class)
public abstract class DragonSittingFlamingPhaseMixin extends AbstractDragonPhaseInstance {

	@Shadow @Nullable private AreaEffectCloud flame;

	public DragonSittingFlamingPhaseMixin(EnderDragon pDragon) {
		super(pDragon);
	}

	@ModifyExpressionValue(method = "doServerTick", at = @At(value = "CONSTANT", args = "intValue=200", ordinal = 0))
	public int progressivebosses$sittingFlamingTime(int original) {
		return DragonFeature.getDragonDefinition(this.dragon)
				.flatMap(stats -> stats.getComponent(SittingAttackComponent.class))
				.flatMap(component -> Optional.ofNullable(component.flamingTime))
				.map(flamingTime -> flamingTime.getIntValue(this.dragon))
				.orElse(original);
	}

	@ModifyExpressionValue(method = "doServerTick", at = @At(value = "CONSTANT", args = "intValue=4", ordinal = 0))
	public int progressivebosses$sittingFlamesBeforeTakeoff(int original) {
		return DragonFeature.getDragonDefinition(this.dragon)
				.flatMap(stats -> stats.getComponent(SittingAttackComponent.class))
				.flatMap(component -> Optional.ofNullable(component.flamesBeforeTakeOff))
				.map(flamesBeforeTakeOff -> flamesBeforeTakeOff.getIntValue(this.dragon))
				.orElse(original);
	}

	@ModifyExpressionValue(method = "doServerTick", at = @At(value = "CONSTANT", args = "intValue=10", ordinal = 0))
	public int progressivebosses$timeBeforeSummonCloud(int original) {
		return 5;
	}

	@ModifyArg(method = "doServerTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/AreaEffectCloud;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)V"))
	public MobEffectInstance progressivebosses$strongerFlamingCloud(MobEffectInstance pEffectInstance) {
		return DragonFeature.getDragonDefinition(this.dragon)
				.flatMap(stats -> stats.getComponent(SittingAttackComponent.class))
				.flatMap(component -> Optional.ofNullable(component.acidAmplifier))
				.map(acidAmplifier -> new MobEffectInstance(MobEffects.INSTANT_DAMAGE, 1, acidAmplifier.getIntValue(this.dragon)))
				.orElse(pEffectInstance);
	}

	@Inject(method = "doServerTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/AreaEffectCloud;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;)V", shift = At.Shift.AFTER))
	public void progressivebosses$instantDamageCloud(CallbackInfo ci) {
		if (this.flame != null)
			this.flame.setWaitTime(0);
	}
}
