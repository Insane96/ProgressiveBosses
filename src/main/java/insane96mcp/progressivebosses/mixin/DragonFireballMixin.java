package insane96mcp.progressivebosses.mixin;

import insane96mcp.progressivebosses.module.dragon.DragonFeature;
import insane96mcp.progressivebosses.module.dragon.data.AcidballComponent;
import insane96mcp.progressivebosses.module.dragon.data.DragonDefinition;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DragonFireball.class)
public class DragonFireballMixin extends AbstractHurtingProjectile {

	protected DragonFireballMixin(EntityType<? extends AbstractHurtingProjectile> p_i50173_1_, Level p_i50173_2_) {
		super(p_i50173_1_, p_i50173_2_);
	}

	@Inject(at = @At("HEAD"), method = "onHit(Lnet/minecraft/world/phys/HitResult;)V", cancellable = true)
	private void progressivebosses$onAcidBallHit(HitResult result, CallbackInfo callback) {
		if (!(this.getOwner() instanceof EnderDragon dragon))
			return;
		DragonDefinition definition = DragonFeature.getDragonDefinition(dragon).orElse(null);
		if (definition == null)
			return;
		AcidballComponent component = definition.getComponent(AcidballComponent.class).orElse(null);
		if (component == null)
			return;
		if (component.onAcidBallImpact((DragonFireball) (Object) this, dragon, result))
			callback.cancel();
	}
}
