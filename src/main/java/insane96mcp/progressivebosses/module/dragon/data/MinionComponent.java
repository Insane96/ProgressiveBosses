package insane96mcp.progressivebosses.module.dragon.data;

import com.google.gson.*;
import com.google.gson.annotations.JsonAdapter;
import insane96mcp.insanelib.ai.ILNearestAttackableTargetGoal;
import insane96mcp.insanelib.core.ModNBTData;
import insane96mcp.insanelib.util.MCUtils;
import insane96mcp.progressivebosses.ProgressiveBosses;
import insane96mcp.progressivebosses.mixin.accessor.MobAccessor;
import insane96mcp.progressivebosses.module.dragon.ai.DragonMinionAttackGoal;
import insane96mcp.progressivebosses.utils.LogHelper;
import net.minecraft.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@JsonAdapter(MinionComponent.Serializer.class)
public class MinionComponent implements DragonComponent {
    public static final Identifier FOLLOW_RANGE_BONUS_ID = ProgressiveBosses.id("follow_range_bonus");

    public DragonValue health;
    public DragonValue spawned;
    public DragonValue averageCooldown;
    public DragonValue deltaCooldown;

    public static final Identifier DRAGON_MINION = ProgressiveBosses.id("dragon_minion");
    private static final ResourceKey<LootTable> DRAGON_MINION_LOOT_TABLE = ResourceKey.create(Registries.LOOT_TABLE, ProgressiveBosses.id("entities/dragon_minion"));
    public static final Identifier DRAGON_MINION_COOLDOWN = ProgressiveBosses.id("dragon_minion_cooldown");

    public static void onMinionHurt(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof Shulker shulker))
            return;

        if (!ModNBTData.get(shulker, DRAGON_MINION, Boolean.class))
            return;

        if (event.getSource().getEntity() instanceof EnderDragon)
            //TODO More damage hooks, so I can cancel the damage
            event.setNewDamage(0f);
    }

    public void summonMinion(EnderDragon dragon, Level world, Vec3 pos) {
        Shulker shulker = EntityType.SHULKER.create(world, EntitySpawnReason.MOB_SUMMONED);
        if (shulker == null) {
            LogHelper.warn("Failed to summon Dragon Minion");
            return;
        }
        ModNBTData.put(shulker, DRAGON_MINION, true);

        //TODO fix?
        //minionTags.putBoolean("mobspropertiesrandomness:processed", true);

        shulker.setPos(pos.x, pos.y, pos.z);
        shulker.setCustomName(Component.translatable(Util.makeDescriptionId("entity", DRAGON_MINION)));
        ((MobAccessor) shulker).setLootTable(Optional.of(DRAGON_MINION_LOOT_TABLE));
        shulker.setPersistenceRequired();
        shulker.setComponent(DataComponents.SHULKER_COLOR, DyeColor.PURPLE);

        shulker.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.health.getValue(dragon));
        MCUtils.applyModifier(shulker, Attributes.FOLLOW_RANGE, FOLLOW_RANGE_BONUS_ID, 96, AttributeModifier.Operation.ADD_VALUE);

        world.addFreshEntity(shulker);
        setMinionAI(shulker);
    }

    public static void setMinionAI(Shulker shulker) {
        ArrayList<Goal> toRemove = new ArrayList<>();
        shulker.goalSelector.getAvailableGoals().forEach(goal -> {
            if (goal.getGoal() instanceof Shulker.ShulkerAttackGoal)
                toRemove.add(goal.getGoal());
        });
        toRemove.forEach(shulker.goalSelector::removeGoal);
        shulker.goalSelector.addGoal(4, new DragonMinionAttackGoal(shulker, 200));

        toRemove.clear();
        shulker.targetSelector.getAvailableGoals().forEach(goal -> {
            if (goal.getGoal() instanceof NearestAttackableTargetGoal)
                toRemove.add(goal.getGoal());
            if (goal.getGoal() instanceof HurtByTargetGoal)
                toRemove.add(goal.getGoal());
        });
        toRemove.forEach(shulker.targetSelector::removeGoal);

        shulker.targetSelector.addGoal(2, new ILNearestAttackableTargetGoal<>(shulker, Player.class, false).setIgnoreLineOfSight());
        shulker.targetSelector.addGoal(1, new HurtByTargetGoal(shulker, Shulker.class, EnderDragon.class));
    }

    @Override
    public void tick(EnderDragon dragon) {
        Level level = dragon.level();

        int cooldown = ModNBTData.get(dragon, DRAGON_MINION_COOLDOWN, Integer.class);
        if (--cooldown > 0) {
            ModNBTData.put(dragon, DRAGON_MINION_COOLDOWN, cooldown);
            return;
        }

        //If there is no player on the main island don't spawn minions
        BlockPos centerPodium = dragon.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EndPodiumFeature.getLocation(BlockPos.ZERO));
        AABB bb = new AABB(centerPodium).inflate(96d);
        List<ServerPlayer> players = level.getEntitiesOfClass(ServerPlayer.class, bb);

        if (players.isEmpty())
            return;

        cooldown = (int) level.getRandom().triangle(this.averageCooldown.getIntValue(dragon), this.deltaCooldown.getIntValue(dragon));
        ModNBTData.put(dragon, DRAGON_MINION_COOLDOWN, cooldown);
        int spawned = this.spawned.getIntValue(dragon);
        for (int i = 0; i < spawned; i++) {
            float angle = level.getRandom().nextFloat() * (float) Math.PI * 2f;
            float x = (float) (Math.cos(angle) * (Mth.nextFloat(dragon.getRandom(), 1f, 4f)));
            float z = (float) (Math.sin(angle) * (Mth.nextFloat(dragon.getRandom(), 1f, 4f)));
            float y = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.containing(x, 255, z)).getY();
            summonMinion(dragon, level, new Vec3(x, y, z));
        }
    }

    @Override
    public void apply(EnderDragon dragon) {
        int cooldown = (int) dragon.getRandom().triangle(this.averageCooldown.getIntValue(dragon), this.deltaCooldown.getIntValue(dragon));
        ModNBTData.put(dragon, DRAGON_MINION_COOLDOWN, cooldown);
    }

    public static class Serializer implements JsonDeserializer<MinionComponent> {
        @Override
        public MinionComponent deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            MinionComponent component = new MinionComponent();
            JsonObject jObject = json.getAsJsonObject();
            component.health = GsonHelper.getAsObject(jObject, "health", context, DragonValue.class);
            component.spawned = GsonHelper.getAsObject(jObject, "spawned", context, DragonValue.class);
            component.averageCooldown = GsonHelper.getAsObject(jObject, "average_cooldown", context, DragonValue.class);
            component.deltaCooldown = GsonHelper.getAsObject(jObject, "delta_cooldown", context, DragonValue.class);
            return component;
        }
    }
}
