package insane96mcp.progressivebosses.module.dragon.corruptedendcrystal;

import insane96mcp.progressivebosses.mixin.accessor.AreaEffectCloudAccessor;
import insane96mcp.progressivebosses.module.dragon.DragonFeature;
import insane96mcp.progressivebosses.setup.PBEntities;
import insane96mcp.progressivebosses.setup.PBItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.end.EnderDragonFight;

public class CorruptedEndCrystal extends EndCrystal {
    public CorruptedEndCrystal(EntityType<? extends CorruptedEndCrystal> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public CorruptedEndCrystal(Level pLevel, double pX, double pY, double pZ) {
        this(PBEntities.CORRUPTED_END_CRYSTAL.get(), pLevel);
        this.setPos(pX, pY, pZ);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource pSource, float pAmount) {
        if (this.isInvulnerableToBase(pSource)
                || pSource.getEntity() instanceof EnderDragon
                || (pSource.is(DamageTypeTags.IS_EXPLOSION) && DragonFeature.explosionImmuneCrystals))
            return false;

        if (!this.isRemoved()) {
            this.remove(RemovalReason.KILLED);
            if (!pSource.is(DamageTypeTags.IS_EXPLOSION)) {
                DamageSource damageSource = pSource.getEntity() != null ? this.damageSources().explosion(this, pSource.getEntity()) : null;
                level.explode(this, damageSource, null, this.getX(), this.getY(), this.getZ(), 9.0F, false, Level.ExplosionInteraction.BLOCK);
            }

            this.onDestroyedBy(level, pSource);
        }

        return true;
    }

    private void onDestroyedBy(ServerLevel level, DamageSource pSource) {
        EnderDragonFight enddragonfight = level.getDragonFight();
        if (enddragonfight != null)
            enddragonfight.onCrystalDestroyed(this, pSource);
    }

    public void tick() {
        ++this.time;
        if (this.tickCount % 100 == 1 && this.level() instanceof ServerLevel level) {
            AreaEffectCloud cloud = EntityType.AREA_EFFECT_CLOUD.create(level, EntitySpawnReason.TRIGGERED);
            if (cloud == null)
                return;
            cloud.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 160));
            cloud.setDuration(101);
            cloud.setDurationOnUse(0);
            cloud.setRadius(4f);
            cloud.setRadiusPerTick(0f);
            cloud.setWaitTime(0);
            ((AreaEffectCloudAccessor) cloud).setReapplicationDelay(10);
            cloud.setPos(this.position());
            level.addFreshEntity(cloud);
        }
    }

    public ItemStack getPickResult() {
        return new ItemStack(PBItems.CORRUPTED_END_CRYSTAL.get());
    }
}
