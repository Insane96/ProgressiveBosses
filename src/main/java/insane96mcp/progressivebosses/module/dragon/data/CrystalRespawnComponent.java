package insane96mcp.progressivebosses.module.dragon.data;

import com.google.gson.*;
import com.google.gson.annotations.JsonAdapter;
import insane96mcp.insanelib.core.ModNBTData;
import insane96mcp.progressivebosses.ProgressiveBosses;
import insane96mcp.progressivebosses.module.dragon.phase.DragonCrystalRespawnPhase;
import insane96mcp.progressivebosses.utils.Utils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import javax.annotation.Nullable;
import java.lang.reflect.Type;
import java.util.UUID;

@JsonAdapter(CrystalRespawnComponent.Serializer.class)
public class CrystalRespawnComponent implements DragonComponent, PhaseChanger {

    public static final ResourceLocation DRAGON_PHANTOM = ProgressiveBosses.id("dragon_phantom");
    public static final ResourceLocation PHANTOM_CRYSTAL = ProgressiveBosses.id("crystal");
    public static final ResourceLocation LAST_RESPAWN_TAG = ProgressiveBosses.id("last_respawn");
    public static final ResourceLocation CRYSTAL_DEATH = ProgressiveBosses.id("crystal_death");

    public DragonValue minRespawnChance;
    public DragonValue minRespawnChanceAtHealth;
    public DragonValue maxRespawnChance;
    public DragonValue maxRespawnChanceAtHealth;
    public DragonValue respawned;
    @Nullable
    public DragonValue phantomCount;
    public DragonValue phantomSize;
    @Nullable
    public DragonValue cagedChance;
    @Nullable
    public DragonValue corruptedChance;
    @Nullable
    public DragonValue cooldown;

    public static void onPhantomHurt(LivingDamageEvent.Pre event) {
        if (!ModNBTData.contains(event.getEntity(), DRAGON_PHANTOM)
                || !(event.getSource().getEntity() instanceof EnderDragon))
            return;

        event.setNewDamage(event.getNewDamage() * 0.1f);
    }

    public static void tickCrystalPhantom(EntityTickEvent.Post event) {
        if (event.getEntity().level().isClientSide
                || event.getEntity().tickCount % 30 != 0
                || !ModNBTData.contains(event.getEntity(), CrystalRespawnComponent.PHANTOM_CRYSTAL))
            return;

        Entity crystal = ((ServerLevel)event.getEntity().level()).getEntity(ModNBTData.get(event.getEntity(), CrystalRespawnComponent.PHANTOM_CRYSTAL, UUID.class));
        if (crystal == null || crystal.isRemoved()) {
            if (!ModNBTData.contains(event.getEntity(), CRYSTAL_DEATH)) {
                ModNBTData.put(event.getEntity(), CRYSTAL_DEATH, event.getEntity().level().getGameTime());
            }
            else if (event.getEntity().level().getGameTime() - ModNBTData.get(event.getEntity(), CRYSTAL_DEATH, Long.class) > 20 * 30) {
                event.getEntity().kill();
            }
        }
    }

    @Override
    public int getPriority() {
        return 1;
    }

    @Override
    public EnderDragonPhase<?> getPhase() {
        return DragonCrystalRespawnPhase.getPhaseType();
    }

    @Override
    public boolean shouldExecute(EnderDragon dragon) {
        if (DragonCrystalRespawnPhase.isInCooldown(dragon, dragon.level(), this))
            return false;
        float healthRatio = dragon.getHealth() / dragon.getMaxHealth();

        float chance = Utils.getChanceAtValue(healthRatio, this.minRespawnChanceAtHealth.getValue(dragon), this.maxRespawnChanceAtHealth.getValue(dragon), this.minRespawnChance.getValue(dragon), this.maxRespawnChance.getValue(dragon));

        return dragon.getRandom().nextFloat() < chance;
    }

    @Override
    public void execute(EnderDragon dragon, boolean forceBegin) {
        dragon.getPhaseManager().setPhase(DragonCrystalRespawnPhase.getPhaseType());
        if (forceBegin)
            dragon.getPhaseManager().getPhase(DragonCrystalRespawnPhase.getPhaseType()).begin();
    }

    public static class Serializer implements JsonDeserializer<CrystalRespawnComponent> {
        @Override
        public CrystalRespawnComponent deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            CrystalRespawnComponent component = new CrystalRespawnComponent();
            JsonObject jObject = json.getAsJsonObject();
            component.minRespawnChance = GsonHelper.getAsObject(jObject, "min_respawn_chance", context, DragonValue.class);
            component.minRespawnChanceAtHealth = GsonHelper.getAsObject(jObject, "min_respawn_chance_at_health", context, DragonValue.class);
            component.maxRespawnChance = GsonHelper.getAsObject(jObject, "max_respawn_chance", context, DragonValue.class);
            component.maxRespawnChanceAtHealth = GsonHelper.getAsObject(jObject, "max_respawn_chance_at_health", context, DragonValue.class);
            component.respawned = GsonHelper.getAsObject(jObject, "respawned", context, DragonValue.class);
            component.phantomCount = GsonHelper.getAsObject(jObject, "phantom_count", context, DragonValue.class);
            component.phantomSize = GsonHelper.getAsObject(jObject, "phantom_size", context, DragonValue.class);
            component.cagedChance = GsonHelper.getAsObject(jObject, "caged_chance", context, DragonValue.class);
            component.corruptedChance = GsonHelper.getAsObject(jObject, "corrupted_chance", context, DragonValue.class);
            component.cooldown = GsonHelper.getAsObject(jObject, "cooldown", context, DragonValue.class);
            return component;
        }
    }
}
