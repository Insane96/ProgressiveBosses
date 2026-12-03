package insane96mcp.progressivebosses.module.dragon.phase;

import com.google.common.collect.ImmutableList;
import insane96mcp.insanelib.core.ModNBTData;
import insane96mcp.insanelib.util.MathHelper;
import insane96mcp.progressivebosses.ProgressiveBosses;
import insane96mcp.progressivebosses.mixin.accessor.EnderDragonAccessor;
import insane96mcp.progressivebosses.mixin.accessor.EnderDragonPhaseAccessor;
import insane96mcp.progressivebosses.mixin.accessor.MobAccessor;
import insane96mcp.progressivebosses.mixin.accessor.EndSpikeAccessor;
import insane96mcp.progressivebosses.module.dragon.DragonFeature;
import insane96mcp.progressivebosses.module.dragon.corruptedendcrystal.CorruptedEndCrystal;
import insane96mcp.progressivebosses.module.dragon.data.CrystalRespawnComponent;
import insane96mcp.progressivebosses.module.dragon.data.DragonDefinition;
import insane96mcp.progressivebosses.module.dragon.data.VulnerabilitiesComponent;
import insane96mcp.progressivebosses.setup.PBEntities;
import insane96mcp.progressivebosses.utils.LogHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.feature.EndSpikeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.EndSpikeConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.*;

public class DragonCrystalRespawnPhase extends AbstractDragonPhaseInstance {
	private static final ResourceKey<LootTable> DRAGON_PHANTOM_LOOT_TABLE = ResourceKey.create(Registries.LOOT_TABLE, ProgressiveBosses.id("entities/dragon_phantom"));
	private static EnderDragonPhase<DragonCrystalRespawnPhase> CRYSTAL_RESPAWN;

	public Vec3 targetLocation;
	private final ArrayList<EndSpikeFeature.EndSpike> spikesToRespawn = new ArrayList<>();

	public DragonCrystalRespawnPhase(EnderDragon dragonIn) {
		super(dragonIn);
	}

	public void doServerTick(ServerLevel level) {
		DragonDefinition definition = DragonFeature.getDragonDefinition(this.dragon).orElse(null);
		if (definition == null) {
			dragon.getPhaseManager().setPhase(EnderDragonPhase.TAKEOFF);
			return;
		}
		CrystalRespawnComponent component = definition.getComponent(CrystalRespawnComponent.class).orElse(null);
		if (component == null) {
			dragon.getPhaseManager().setPhase(EnderDragonPhase.TAKEOFF);
			return;
		}

		if (this.targetLocation == null) {
			if (this.spikesToRespawn.isEmpty()) {
				//dragon.getPhaseManager().setPhase(DragonBlastAttackPhase.getPhaseType());
				dragon.getPhaseManager().setPhase(EnderDragonPhase.LANDING);
				((EnderDragonAccessor) dragon).setSittingDamageReceived(0f);
				return;
			}
			this.targetLocation = new Vec3(spikesToRespawn.get(0).getCenterX() + 0.5, spikesToRespawn.get(0).getHeight() + 1, spikesToRespawn.get(0).getCenterZ() + 0.5);
		}

		double distanceToTarget = this.targetLocation.distanceToSqr(dragon.getX(), dragon.getY(), dragon.getZ());
		if (distanceToTarget < 9d) { //sqrt = 3
			EndSpikeFeature.EndSpike spike = spikesToRespawn.get(0);
			EndSpikeAccessor spikeAccessor = (EndSpikeAccessor) spike;
			boolean shouldBeGuarded = component.cagedChance != null && this.dragon.getRandom().nextFloat() < component.cagedChance.getValue(this.dragon);
			boolean wasGuarded = spike.isGuarded();
			spikeAccessor.setGuarded(shouldBeGuarded);
			this.dragon.level().explode(null, spike.getCenterX() + 0.5F, spike.getHeight(), spike.getCenterZ() + 0.5F, 5.0F, Level.ExplosionInteraction.BLOCK);
			RandomSource yungRandom = RandomSource.create(-1157087832721040245L); // Generates 0.0058419704 for Yung's Better End Island spikes to generate guarded
			net.minecraft.world.level.levelgen.feature.Feature.END_SPIKE.place(new EndSpikeConfiguration(true, ImmutableList.of(spike), null), (ServerLevel) this.dragon.level(), ((ServerLevel) this.dragon.level()).getChunkSource().getGenerator(), shouldBeGuarded ? yungRandom : this.dragon.getRandom(), new BlockPos(spike.getCenterX(), 45, spike.getCenterZ()));
			spikeAccessor.setGuarded(wasGuarded);
			EndCrystal crystal = this.dragon.level().getEntitiesOfClass(EndCrystal.class, spike.getTopBoundingBox()).stream().filter(c -> !(c instanceof CorruptedEndCrystal)).findFirst().orElse(null);
			if (crystal != null) {
				if (component.corruptedChance != null && this.dragon.getRandom().nextFloat() < component.corruptedChance.getValue(this.dragon)) {
					CorruptedEndCrystal corruptedEndCrystal = PBEntities.CORRUPTED_END_CRYSTAL.get().create(level, EntitySpawnReason.TRIGGERED);
					corruptedEndCrystal.setPos(crystal.getX(), crystal.getY(), crystal.getZ());
					corruptedEndCrystal.setShowBottom(true);
					crystal.discard();
					this.dragon.level().addFreshEntity(corruptedEndCrystal);
					// Otherwise the phantoms would be bound to the discarded crystal
					crystal = corruptedEndCrystal;
				}
				int phantomCount = component.phantomCount != null ? component.phantomCount.getIntValue(this.dragon) : 0;
				for (int i = 0; i < phantomCount; i++) {
					summonPhantom(spike, crystal, component);
				}
			}
			spikesToRespawn.remove(0);
			if (this.spikesToRespawn.isEmpty()) {
				LogHelper.info("No more crystals to respawn left");
				ModNBTData.put(this.dragon, CrystalRespawnComponent.LAST_RESPAWN_TAG, this.dragon.level().getGameTime());
			}
			this.targetLocation = null;
		}
	}

	private void summonPhantom(EndSpikeFeature.EndSpike spike, EndCrystal crystal, CrystalRespawnComponent component) {
		Phantom phantom = EntityType.PHANTOM.create(this.dragon.level(), EntitySpawnReason.MOB_SUMMONED);
		if (phantom == null)
			return;
		float angle = phantom.getRandom().nextFloat() * (float) Math.PI * 2f;
		float x = (float) (spike.getCenterX() + Math.floor(Math.cos(angle) * 6f)) + 0.5f;
		float z = (float) (spike.getCenterZ() + Math.floor(Math.sin(angle) * 6f)) + 0.5f;
		phantom.setPos(x, spike.getHeight() + 10, z);
		phantom.setPhantomSize(component.phantomSize.getIntValue(this.dragon));
		if (phantom.getAttribute(Attributes.ATTACK_KNOCKBACK) != null)
            //noinspection DataFlowIssue
            phantom.getAttribute(Attributes.ATTACK_KNOCKBACK).setBaseValue(10d);
		phantom.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(32d);
		phantom.getAttribute(Attributes.MAX_HEALTH).setBaseValue(phantom.getAttributeBaseValue(Attributes.MAX_HEALTH) * 0.5f);
		phantom.setHealth((float) phantom.getAttributeValue(Attributes.MAX_HEALTH));
		ModNBTData.put(phantom, CrystalRespawnComponent.PHANTOM_CRYSTAL, crystal.getUUID());
		((MobAccessor) phantom).setLootTable(Optional.of(DRAGON_PHANTOM_LOOT_TABLE));
		List<WrappedGoal> toRemoveList = new ArrayList<>();
		for (WrappedGoal wrappedGoal : phantom.targetSelector.getAvailableGoals()) {
			if (wrappedGoal.getGoal() instanceof PhantomAttackPlayerTargetGoal) {
				toRemoveList.add(wrappedGoal);
				phantom.targetSelector.addGoal(1, new PhantomAttackPlayerTargetGoal(phantom));
			}
		}
		for (WrappedGoal toRemove : toRemoveList) {
			phantom.targetSelector.removeGoal(toRemove);
		}
		ModNBTData.put(phantom, CrystalRespawnComponent.DRAGON_PHANTOM, true);
		this.dragon.level().addFreshEntity(phantom);
	}

	/**
	 * Called when this phase is set to active
	 */
	public void begin() {
		this.targetLocation = null;
		this.spikesToRespawn.clear();
		if (dragon.level().isClientSide())
			return;
		DragonDefinition definition = DragonFeature.getDragonDefinition(this.dragon).orElse(null);
		if (definition == null)
			return;
		CrystalRespawnComponent component = definition.getComponent(CrystalRespawnComponent.class).orElse(null);
		if (component == null)
			return;
		double crystalsToRespawn = component.respawned.getIntValue(this.dragon);
		crystalsToRespawn = MathHelper.getAmountWithDecimalChance(dragon.getRandom(), crystalsToRespawn);
		if (crystalsToRespawn == 0d)
			return;

		List<EndSpikeFeature.EndSpike> spikes = new ArrayList<>(EndSpikeFeature.getSpikesForLevel((ServerLevel)dragon.level()));
		Collections.shuffle(spikes);
		int spawned = 0;
		for (EndSpikeFeature.EndSpike spike : spikes) {
			if (!dragon.level().getEntitiesOfClass(EndCrystal.class, spike.getTopBoundingBox()).isEmpty())
				continue;
			this.addCrystalRespawn(spike);
			if (++spawned >= crystalsToRespawn)
				break;
		}
	}

	/**
	 * Returns the maximum amount dragon may rise or fall during this phase
	 */
	public float getFlySpeed() {
		return 2F;
	}

	/**
	 * Returns the location the dragon is flying toward
	 */
	@Nullable
	public Vec3 getFlyTargetLocation() {
		return this.targetLocation;
	}

	public void addCrystalRespawn(EndSpikeFeature.EndSpike spike) {
		if (!this.spikesToRespawn.contains(spike))
			this.spikesToRespawn.add(spike);
	}

	@Override
	public float onHurt(DamageSource source, float amount) {
		if (source.is(DamageTypeTags.IS_EXPLOSION) && !source.getMsgId().equals("fireworks"))
			return amount;

		return amount * DragonFeature.getDragonDefinition(this.dragon)
				.flatMap(stats -> stats.getComponent(VulnerabilitiesComponent.class))
				.flatMap(component -> Optional.ofNullable(component.respawningCrystalDamageMultiplier))
				.map(respawningCrystalDamageMultiplier -> respawningCrystalDamageMultiplier.getValue(this.dragon))
				.orElse(1f);
	}

	public static boolean isInCooldown(EnderDragon dragon, Level level, CrystalRespawnComponent component) {
		if (component.cooldown == null)
			return false;
		return level.getGameTime() - ModNBTData.get(dragon, CrystalRespawnComponent.LAST_RESPAWN_TAG, Long.class) < component.cooldown.getIntValue(dragon);
	}

	public EnderDragonPhase<DragonCrystalRespawnPhase> getPhase() {
		return CRYSTAL_RESPAWN;
	}

	public static EnderDragonPhase<DragonCrystalRespawnPhase> getPhaseType() {
		return CRYSTAL_RESPAWN;
	}

	public static void init() {
		CRYSTAL_RESPAWN = EnderDragonPhaseAccessor.invokeCreate(DragonCrystalRespawnPhase.class, "CrystalRespawn");
	}

	static class PhantomAttackPlayerTargetGoal extends Goal {
		private final TargetingConditions attackTargeting = TargetingConditions.forCombat().range(64.0D);
		private int nextScanTick = reducedTickDelay(20);
		private final Phantom phantom;

        PhantomAttackPlayerTargetGoal(Phantom phantom) {
            this.phantom = phantom;
        }

        /**
		 * Returns whether execution should begin. You can also read and cache any state necessary for execution in this
		 * method as well.
		 */
		public boolean canUse() {
			if (this.nextScanTick > 0) {
				--this.nextScanTick;
				return false;
			} else {
				this.nextScanTick = reducedTickDelay(30);
				ServerLevel level = getServerLevel(this.phantom);
				List<Player> list = level.getNearbyPlayers(this.attackTargeting, this.phantom, this.phantom.getBoundingBox().inflate(this.phantom.getAttributeValue(Attributes.FOLLOW_RANGE), this.phantom.getAttributeValue(Attributes.FOLLOW_RANGE) * 2, this.phantom.getAttributeValue(Attributes.FOLLOW_RANGE)));
				if (!list.isEmpty()) {
					list.sort(Comparator.<Entity, Double>comparing(Entity::getY).reversed());

					for(Player player : list) {
						if (TargetingConditions.DEFAULT.test(level, this.phantom, player)) {
							this.phantom.setTarget(player);
							return true;
						}
					}
				}

				return false;
			}
		}

		/**
		 * Returns whether an in-progress EntityAIBase should continue executing
		 */
		public boolean canContinueToUse() {
			LivingEntity livingentity = this.phantom.getTarget();
			return livingentity != null && TargetingConditions.DEFAULT.test(getServerLevel(this.phantom), this.phantom, livingentity);
		}
	}
}
