package insane96mcp.progressivebosses.module.wither.entity.minion;

import insane96mcp.insanelib.ai.ILNearestAttackableTargetGoal;
import insane96mcp.insanelib.util.MCUtils;
import insane96mcp.insanelib.util.MathHelper;
import insane96mcp.progressivebosses.ProgressiveBosses;
import insane96mcp.progressivebosses.mixin.accessor.AbstractSkeletonAccessor;
import insane96mcp.progressivebosses.module.wither.ai.RangedMinionAttackGoal;
import insane96mcp.progressivebosses.module.wither.data.WitherMinionStats;
import insane96mcp.progressivebosses.module.wither.data.WitherStatsReloadListener;
import insane96mcp.progressivebosses.module.wither.entity.PBWither;
import insane96mcp.progressivebosses.setup.PBEntities;
import insane96mcp.progressivebosses.utils.LogHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.function.Predicate;

public class WitherMinion extends AbstractSkeleton {

	public static final Identifier MOVEMENT_SPEED_BONUS_ID = ProgressiveBosses.id("wither_minion_movement_speed_bonus");

	protected final RangedMinionAttackGoal minionBowGoal = new RangedMinionAttackGoal(this, 1.0D, 40, 15.0F);

	private static final Predicate<LivingEntity> NOT_UNDEAD = livingEntity -> livingEntity != null && !livingEntity.is(EntityTypeTags.WITHER_FRIENDS) && livingEntity.attackable();

	WitherMinionStats stats;
	int lvl;
	boolean summonedByPoweredWither;
	@Nullable
	PBWither owner;

	public WitherMinion(EntityType<? extends AbstractSkeleton> type, Level worldIn) {
		super(type, worldIn);
		this.reassesMinionWeapon();
		this.xpReward = 2;
	}

	@Nullable
	public static WitherMinion create(Vec3 pos, PBWither wither) {
		return create(wither.level(), pos, wither, wither.getLvl(), wither.isPowered());
	}

	@Nullable
	public static WitherMinion create(Level level, Vec3 pos, @Nullable PBWither wither, int lvl, boolean isPowered) {
		WitherMinion minion = PBEntities.WITHER_MINION.get().create(level, EntitySpawnReason.MOB_SUMMONED);
		if (minion == null)
			return null;
		CompoundTag minionTags = minion.getPersistentData();
		minionTags.putBoolean("mobspropertiesrandomness:processed", true);

		minion.setPos(pos);
		minion.summonedByPoweredWither = isPowered;
		minion.setLvl(lvl);
		//This level has no minions
		if (minion.stats == null)
			return null;
		minion.setDropChance(EquipmentSlot.MAINHAND, 0f);
		minion.setCanPickUpLoot(false);
		minion.setPersistenceRequired();
		minion.owner = wither;
		AttributeInstance maxHealth = minion.getAttribute(Attributes.MAX_HEALTH);
		if (maxHealth != null) {
			maxHealth.setBaseValue(minion.stats.health.getValue(isPowered));
			minion.setHealth((float) maxHealth.getValue());
		}

		MCUtils.applyModifier(minion, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED_BONUS_ID, minion.stats.bonusMovementSpeed.getValue(isPowered), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

		level.addFreshEntity(minion);
		return minion;
	}

	@Override
	public void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("lvl", this.getLvl());
	}

	/**
	 * (abstract) Protected helper method to read subclass entity data from NBT.
	 */
	@Override
	public void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.setLvl(input.getIntOr("lvl", 0));
	}

	private void setEquipment() {
		this.setDropChance(EquipmentSlot.MAINHAND, 0f);

		float bowChance = this.stats.bowChance.getValue(this.summonedByPoweredWither);
		ItemStack item;

		var enchantments = this.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
		if (this.random.nextFloat() < bowChance) {
			item = new ItemStack(Items.BOW);
			int powerLevel = MathHelper.getAmountWithDecimalChance(this.getRandom(), this.stats.powerChance);
			if (powerLevel > 0)
				item.enchant(enchantments.getOrThrow(Enchantments.POWER), powerLevel);
			int punchLevel = MathHelper.getAmountWithDecimalChance(this.getRandom(), this.stats.punchChance);
			if (punchLevel > 0)
				item.enchant(enchantments.getOrThrow(Enchantments.PUNCH), punchLevel);
		}
		else {
			item = new ItemStack(Items.STONE_SWORD);
			int sharpnessLevel = MathHelper.getAmountWithDecimalChance(this.getRandom(), this.stats.sharpnessChance);
			if (sharpnessLevel > 0)
				item.enchant(enchantments.getOrThrow(Enchantments.SHARPNESS), sharpnessLevel);
			int knockbackLevel = MathHelper.getAmountWithDecimalChance(this.getRandom(), this.stats.knockbackChance);
			if (knockbackLevel > 0)
				item.enchant(enchantments.getOrThrow(Enchantments.KNOCKBACK), knockbackLevel);
		}
		this.setItemSlot(EquipmentSlot.MAINHAND, item);
	}

	public int getLvl() {
		return this.lvl;
	}

	public void setLvl(int lvl) {
		this.lvl = lvl;
		if (!WitherStatsReloadListener.STATS_MAP.containsKey(lvl)) {
			lvl = 0;
			if (!WitherStatsReloadListener.STATS_MAP.containsKey(lvl)) {
				this.discard();
				LogHelper.warn("Failed to load wither stats, wither minion discarded");
				return;
			}
		}
		this.stats = WitherStatsReloadListener.STATS_MAP.get(lvl).minion;
		if (this.stats == null)
			this.discard();
		else
			this.setEquipment();
	}

	@Override
	protected SoundEvent getStepSound() {
		return SoundEvents.WITHER_SKELETON_STEP;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new FloatGoal(this));
		this.goalSelector.addGoal(1, new HelpWitherGoal(this));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, PBWither.class, WitherBoss.class, WitherMinion.class));
		this.targetSelector.addGoal(2, new ILNearestAttackableTargetGoal<>(this, Player.class, true).setIgnoreLineOfSight());
		this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Mob.class, 0, false, false, (livingEntity, level) -> NOT_UNDEAD.test(livingEntity)));
	}

	protected SoundEvent getAmbientSound() {
		return SoundEvents.WITHER_SKELETON_AMBIENT;
	}

	protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
		return SoundEvents.WITHER_SKELETON_HURT;
	}

	protected SoundEvent getDeathSound() {
		return SoundEvents.WITHER_SKELETON_DEATH;
	}



	/**
	 * Gets the pitch of living sounds in living entities.
	 */
	public float getVoicePitch() {
		return (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.33F;
	}

	@Nullable
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor worldIn, DifficultyInstance difficultyIn, EntitySpawnReason reason, @Nullable SpawnGroupData spawnDataIn) {
		SpawnGroupData spawnGroupData = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn);
		this.reassessWeaponGoal();
		return spawnGroupData;
	}

	@Override
	public void reassessWeaponGoal() {
		super.reassessWeaponGoal();
		if (this.minionBowGoal != null)
			this.reassesMinionWeapon();
	}

	private void reassesMinionWeapon() {
		if (!this.level().isClientSide()) {
			AbstractSkeletonAccessor accessor = (AbstractSkeletonAccessor) (Object) this;
			this.goalSelector.removeGoal(accessor.getMeleeGoal());
			this.goalSelector.removeGoal(accessor.getBowGoal());
			this.goalSelector.removeGoal(this.minionBowGoal);
			ItemStack itemstack = this.getItemInHand(ProjectileUtil.getWeaponHoldingHand(this, item -> item instanceof net.minecraft.world.item.BowItem));
			if (itemstack.is(Items.BOW)) {
				this.goalSelector.addGoal(4, this.minionBowGoal);
			} else {
				this.goalSelector.addGoal(4, accessor.getMeleeGoal());
			}

		}
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity entityIn) {
		if (!super.doHurtTarget(level, entityIn)) {
			return false;
		} else {
			if (entityIn instanceof LivingEntity) {
				((LivingEntity)entityIn).addEffect(new MobEffectInstance(MobEffects.WITHER, 200));
			}

			return true;
		}
	}

	@Nullable
	public PBWither getOwner() {
		return this.owner;
	}

	@Override
	public void actuallyHurt(ServerLevel level, DamageSource source, float amount) {
		if (source.is(DamageTypes.FALL))
			return;
		if (source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC))
			amount *= 1.5f;
		if (source.getDirectEntity() != null && source.getDirectEntity().getType() == PBEntities.WITHER_SKULL.get())
			amount *= 2;
		super.actuallyHurt(level, source, amount);
	}

	public boolean canBeAffected(MobEffectInstance potioneffectIn) {
		return !potioneffectIn.is(MobEffects.WITHER) && super.canBeAffected(potioneffectIn);
	}

	//Do not generate Wither Roses
	protected void createWitherRose(@Nullable LivingEntity entitySource) {
	}

	public static AttributeSupplier.Builder prepareAttributes() {
		return LivingEntity.createLivingAttributes()
				.add(Attributes.ATTACK_DAMAGE, 3d)
				.add(Attributes.MAX_HEALTH, 15.0d)
				.add(Attributes.FOLLOW_RANGE, 64.0d)
				.add(Attributes.MOVEMENT_SPEED, 0.25d)
				.add(Attributes.ATTACK_KNOCKBACK, 1d)
				.add(NeoForgeMod.SWIM_SPEED, 3d);
	}

	public static class HelpWitherGoal extends Goal {

		WitherMinion minion;
		Path path = null;

		public HelpWitherGoal(WitherMinion minion) {
			this.minion = minion;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.TARGET));
		}

		@Override
		public boolean canUse() {
			if (this.minion.getOwner() == null
					|| !this.minion.getOwner().needsHealing()
					|| this.minion.getOwner().isDeadOrDying()
					|| this.minion.getOwner().isRemoved())
				return false;
			this.path = this.minion.getNavigation().createPath(this.minion.getOwner(), 2);
			return this.path != null;
		}

		@Override
		public boolean canContinueToUse() {
			return this.minion.getOwner() != null && this.minion.distanceTo(this.minion.getOwner()) > 4d && !this.minion.getOwner().isDeadOrDying() && !this.minion.getOwner().isRemoved();
		}

		@Override
		public void start() {
			this.minion.getNavigation().moveTo(this.path, 1.25D);
		}

		@Override
		public void stop() {
			this.path = null;
		}
	}
}
