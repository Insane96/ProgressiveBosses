package insane96mcp.progressivebosses;

import com.mojang.logging.LogUtils;
import insane96mcp.insanelib.setup.ILModConfig;
import insane96mcp.insanelib.util.IntegratedPack;
import insane96mcp.progressivebosses.commands.PBCommand;
import insane96mcp.progressivebosses.data.ComponentRegistry;
import insane96mcp.progressivebosses.module.PBModules;
import insane96mcp.progressivebosses.module.dragon.data.DragonDefinitionReloadListener;
import insane96mcp.progressivebosses.module.dragon.phase.DragonBlastAttackPhase;
import insane96mcp.progressivebosses.module.dragon.phase.DragonCrystalRespawnPhase;
import insane96mcp.progressivebosses.module.dragon.phase.PBDragonHoldingPatternPhase;
import insane96mcp.progressivebosses.module.dragon.phase.PBDragonStrafePlayerPhase;
import insane96mcp.progressivebosses.module.elderguardian.data.ElderGuardianStatsReloadListener;
import insane96mcp.progressivebosses.module.wither.data.WitherStatsReloadListener;
import insane96mcp.progressivebosses.module.wither.dispenser.WitherSkullDispenseBehavior;
import insane96mcp.progressivebosses.module.wither.entity.PBWither;
import insane96mcp.progressivebosses.module.wither.entity.minion.WitherMinion;
import insane96mcp.progressivebosses.network.NetworkHandler;
import insane96mcp.progressivebosses.setup.*;
import net.minecraft.network.protocol.game.ClientboundProjectilePowerPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.slf4j.Logger;

import java.util.function.BooleanSupplier;

@Mod(ProgressiveBosses.MOD_ID)
public class ProgressiveBosses {
    public static final String MOD_ID = "progressivebosses";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final Identifier LVL = id("lvl");

    public static ILModConfig CONFIG;

    public ProgressiveBosses(IEventBus eventBus, ModContainer modContainer) {
        //TODO One module only, with dragon, wither and guardian being features
        // The modules must be created before the configs loading their features
        PBModules.init(eventBus);
        CONFIG = new ILModConfig(MOD_ID, ModConfig.Type.SERVER, eventBus, ProgressiveBosses.class.getClassLoader());
        modContainer.registerConfig(ModConfig.Type.SERVER, CONFIG.spec, MOD_ID + "/server.toml");
        if (FMLEnvironment.getDist().isClient()) {
            eventBus.addListener(ClientSetup::registerEntityRenderers);
            eventBus.addListener(ClientSetup::registerRenderStateModifiers);
        }
        eventBus.addListener(ClientSetup::creativeTabsBuildContents);
        eventBus.addListener(NetworkHandler::register);
        eventBus.addListener(this::commonSetup);
        eventBus.addListener(this::registerAttributes);
        PBItems.REGISTRY.register(eventBus);
        PBEntities.REGISTRY.register(eventBus);
        PBBlocks.BLOCKS.register(eventBus);
        PBBlocks.BLOCK_ENTITY_TYPES.register(eventBus);
        PBLoot.LOOT_CONDITIONS.register(eventBus);
        PBLoot.LOOT_FUNCTION.register(eventBus);

        DragonCrystalRespawnPhase.init();
        PBDragonStrafePlayerPhase.init();
        PBDragonHoldingPatternPhase.init();
        DragonBlastAttackPhase.init();

        DispenserBlock.registerBehavior(Items.WITHER_SKELETON_SKULL, new WitherSkullDispenseBehavior(DispenserBlock.DISPENSER_REGISTRY.get(Items.WITHER_SKELETON_SKULL)));

        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onAddReloadListener(AddServerReloadListenersEvent event) {
        event.addListener(id("ender_dragon"), DragonDefinitionReloadListener.INSTANCE);
        event.addListener(id("wither"), WitherStatsReloadListener.INSTANCE);
        event.addListener(id("elder_guardian"), ElderGuardianStatsReloadListener.INSTANCE);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        ComponentRegistry.init();
    }

    @SubscribeEvent
    public void registerCommands(RegisterCommandsEvent event) {
        PBCommand.register(event.getDispatcher());
    }

    /**
     * Vanilla sends a projectile's acceleration only along with the motion updates, not when it spawns. So the clients accelerate
     * the boosted projectiles (acid balls and wither skulls) with the default power and lag behind until the first update arrives.
     */
    @SubscribeEvent
    public void syncAccelerationPower(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof AbstractHurtingProjectile projectile
                && projectile.accelerationPower != AbstractHurtingProjectile.INITAL_ACCELERATION_POWER
                && event.getEntity() instanceof ServerPlayer player)
            player.connection.send(new ClientboundProjectilePowerPacket(projectile.getId(), projectile.accelerationPower));
    }

    public void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(PBEntities.WITHER.get(), PBWither.prepareAttributes().build());
        event.put(PBEntities.WITHER_MINION.get(), WitherMinion.prepareAttributes().build());
    }

    public static void addClientPack(String path, String description, BooleanSupplier enabled) {
        IntegratedPack.addClientPack(MOD_ID, path, description, enabled);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static String lang(String path) {
        return MOD_ID + "." + path;
    }
}
