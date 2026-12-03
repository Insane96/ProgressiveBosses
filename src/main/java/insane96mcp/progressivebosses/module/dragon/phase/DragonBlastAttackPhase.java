package insane96mcp.progressivebosses.module.dragon.phase;

import insane96mcp.insanelib.core.ModNBTData;
import insane96mcp.progressivebosses.mixin.accessor.EnderDragonPhaseAccessor;
import insane96mcp.progressivebosses.module.dragon.DragonFeature;
import insane96mcp.progressivebosses.module.dragon.data.AngerComponent;
import insane96mcp.progressivebosses.module.dragon.data.BlastAttackComponent;
import insane96mcp.progressivebosses.module.dragon.data.DragonDefinition;
import insane96mcp.progressivebosses.module.dragon.data.PhaseChanger;
import insane96mcp.progressivebosses.network.BeginBlastAttackPhase;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonSittingPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class DragonBlastAttackPhase extends AbstractDragonSittingPhase {
    private static EnderDragonPhase<DragonBlastAttackPhase> PHASE;

    private int blowUpTick;
    private int timeToBlowUp;

    public DragonBlastAttackPhase(EnderDragon pDragon) {
        super(pDragon);
    }

    @Override
    public void doClientTick() {
        RandomSource random = this.dragon.getRandom();
        double x = this.dragon.getX();
        double y = this.dragon.getY() + 2;
        double z = this.dragon.getZ();
        if (--this.blowUpTick > 30) {
            int particles = (int) ((1f - ((float) this.blowUpTick / this.timeToBlowUp)) * 200);
            for (int i = 0; i < particles; i++) {
                double r = 96;
                double v = r / 2f;
                double x1 = x + random.nextFloat() * r - v;
                double y1 = y + random.nextFloat() * r - v;
                double z1 = z + random.nextFloat() * r - v;
                Vec3 dir = new Vec3(x1 - x, y1 - y, z1 - z).normalize().scale(-4f * (1f - ((double) this.blowUpTick / this.timeToBlowUp)));
                this.dragon.level().addParticle(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1f), true, false, x1, y1, z1, dir.x, dir.y, dir.z);
            }
        }
        if (this.blowUpTick > 9)
            this.dragon.flapTime = 0.25f + ((float) this.blowUpTick / this.timeToBlowUp * 0.6f);
        else if (this.blowUpTick >= 4) {
            this.dragon.flapTime = 0.35f - (8 - this.blowUpTick + 1) * 0.08f;
        }
        else {
            this.dragon.flapTime = 0.8f - (4 - this.blowUpTick) * 0.05f;
        }
        if (this.blowUpTick == 4) {
            for (int i = 0; i < 4000; i++) {
                double r = 8;
                double v = r / 2f;
                double x1 = x + random.nextFloat() * r - v;
                double y1 = y + random.nextFloat() * r - v;
                double z1 = z + random.nextFloat() * r - v;
                Vec3 dir = new Vec3(x1 - x, y1 - y, z1 - z).normalize().scale(5f);
                this.dragon.level().addParticle(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1f), true, false, x1, y1, z1, dir.x, dir.y, dir.z);
            }
        }
    }

    public void doServerTick(ServerLevel level) {
        DragonDefinition definition = DragonFeature.getDragonDefinition(this.dragon).orElse(null);
        if (definition == null)
            return;
        BlastAttackComponent component = definition.getComponent(BlastAttackComponent.class).orElse(null);
        if (component == null)
            return;
        if (--this.blowUpTick == 0) {
            int radius = component.range.getIntValue(this.dragon);
            int sqrRadius = radius * radius;
            List<Entity> entities = this.dragon.level().getEntities((Entity) null, this.dragon.getBoundingBox().inflate(radius), EntitySelector.NO_CREATIVE_OR_SPECTATOR);
            float damage = component.damage.getValue(this.dragon);
            for (Entity entity : entities) {
                if (entity == this.dragon
                        || entity instanceof EnderDragonPart
                        || this.dragon.distanceToSqr(entity) > sqrRadius)
                    continue;
                double distanceX = entity.getX() - this.dragon.getX();
                double distanceY = entity.getY() - this.dragon.getY();
                double distanceZ = entity.getZ() - this.dragon.getZ();
                double distance = Math.sqrt(distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ);
                double multiplier = component.knockback == null ? 0f : component.knockback.getValue(this.dragon);
                if (multiplier > 0) {
                    if (!(entity instanceof Player))
                        multiplier *= 2d;
                    double knockbackReduction = entity instanceof LivingEntity living ? 1.0D - living.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) : 1d;
                    entity.push((distanceX / distance) * multiplier * knockbackReduction, Math.max(1f, distanceY / distance * multiplier * 0.5d * knockbackReduction), (distanceZ / distance) * multiplier * knockbackReduction);
                    if (entity instanceof LivingEntity living)
                        living.hurtMarked = true;
                }
                entity.hurtServer(level, this.dragon.damageSources().explosion(this.dragon, this.dragon), damage);
            }
            for (int i = 0; i < 8; i++) {
                this.dragon.level().playSound(null, this.dragon.getX() + this.dragon.getRandom().nextFloat() * 48f - 24f, this.dragon.getY() + this.dragon.getRandom().nextFloat() * 48f - 24f, this.dragon.getZ() + this.dragon.getRandom().nextFloat() * 48f - 24f, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 4f, 0.7f);
            }
            definition.getComponent(AngerComponent.class).ifPresent(angerComponent -> AngerComponent.setAngered(this.dragon, true));
            ModNBTData.put(this.dragon, BlastAttackComponent.LAST_BLAST_TAG, this.dragon.level().getGameTime());
        }
        else if (this.blowUpTick <= -component.timeBeforeTakeoff) {
            if (!PhaseChanger.trySetNewPhase(this.dragon, definition, this.getPhase()))
                this.dragon.getPhaseManager().setPhase(EnderDragonPhase.TAKEOFF);
        }
        else {
            if (this.blowUpTick % 5 == 0 && this.blowUpTick > 10) {
                this.dragon.level().playSound(null, this.dragon, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 4f, 0.5f + (1f - this.blowUpTick / (float) this.timeToBlowUp) * 1.2f);
            }
            this.dragon.flapTime = 1f - (this.timeToBlowUp - this.blowUpTick) / (float) this.timeToBlowUp;
        }
    }

    /**
     * Called when this phase is set to active
     */
    public void begin() {
        DragonDefinition definition = DragonFeature.getDragonDefinition(this.dragon).orElse(null);
        if (definition == null)
            return;
        BlastAttackComponent component = definition.getComponent(BlastAttackComponent.class).orElse(null);
        if (component == null)
            return;
        this.initBlowUpTick(component.chargeUpTime.getIntValue(this.dragon));
        if (!this.dragon.level().isClientSide())
            ((ServerLevel) this.dragon.level()).players().forEach(player -> BeginBlastAttackPhase.sync(player, this.dragon, this.timeToBlowUp));
    }

    public void initBlowUpTick(int ticks) {
        this.blowUpTick = Math.max(10, ticks);
        this.timeToBlowUp = this.blowUpTick;
    }

    public static boolean isInCooldown(EnderDragon dragon, Level level, BlastAttackComponent component) {
        if (component.cooldown == null)
            return false;
        return level.getGameTime() - ModNBTData.get(dragon, BlastAttackComponent.LAST_BLAST_TAG, Long.class) < component.cooldown.getIntValue(dragon);
    }

    public @NotNull EnderDragonPhase<DragonBlastAttackPhase> getPhase() {
        return PHASE;
    }

    public static EnderDragonPhase<DragonBlastAttackPhase> getPhaseType() {
        return PHASE;
    }

    public static void init() {
        PHASE = EnderDragonPhaseAccessor.invokeCreate(DragonBlastAttackPhase.class, "BlastAttack");
    }
}