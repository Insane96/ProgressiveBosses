package insane96mcp.progressivebosses.setup;

import insane96mcp.progressivebosses.ProgressiveBosses;
import insane96mcp.progressivebosses.module.dragon.corruptedendcrystal.CorruptedEndCrystal;
import insane96mcp.progressivebosses.module.dragon.corruptedendcrystal.CorruptedEndCrystalRenderer;
import insane96mcp.progressivebosses.module.dragon.data.AngerComponent;
import insane96mcp.progressivebosses.module.dragon.phase.DragonBlastAttackPhase;
import insane96mcp.progressivebosses.module.wither.data.WitherStatsReloadListener;
import insane96mcp.progressivebosses.module.wither.entity.PBWitherRenderer;
import insane96mcp.progressivebosses.module.wither.entity.minion.WitherMinionRenderer;
import insane96mcp.progressivebosses.module.wither.entity.skull.PBWitherSkullRenderer;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

public class ClientSetup {
	public static final ContextKey<Boolean> DRAGON_ANGERED = new ContextKey<>(ProgressiveBosses.id("dragon_angered"));
	public static final ContextKey<Boolean> DRAGON_CORRUPTED_BEAM = new ContextKey<>(ProgressiveBosses.id("dragon_corrupted_beam"));

	public static void registerRenderStateModifiers(final RegisterRenderStateModifiersEvent event) {
		event.registerEntityModifier(EnderDragonRenderer.class, (dragon, state) -> {
			state.setRenderData(DRAGON_ANGERED, AngerComponent.isAngered(dragon));
			state.setRenderData(DRAGON_CORRUPTED_BEAM, dragon.nearestCrystal instanceof CorruptedEndCrystal);
			// Keep the head up while blasting
			if (dragon.getPhaseManager().getCurrentPhase().getPhase() == DragonBlastAttackPhase.getPhaseType())
				state.isSitting = false;
		});
	}

	public static void registerEntityRenderers(final EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(PBEntities.WITHER.get(), PBWitherRenderer::new);
		event.registerEntityRenderer(PBEntities.WITHER_SKULL.get(), PBWitherSkullRenderer::new);
		event.registerEntityRenderer(PBEntities.WITHER_MINION.get(), WitherMinionRenderer::new);
		event.registerEntityRenderer(PBEntities.CORRUPTED_END_CRYSTAL.get(), CorruptedEndCrystalRenderer::new);
	}

	public static void creativeTabsBuildContents(final BuildCreativeModeTabContentsEvent event)
	{
		if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS)
		{
			//No need for the lvl 0 corruption
			for (int i = 1; i < WitherStatsReloadListener.STATS_MAP.size(); i++) {
				ItemStack stack = new ItemStack(PBItems.CORRUPTED_SOUL_SAND.get(), 1);
				TagValueOutput output = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
				output.putInt("lvl", i);
				BlockItem.setBlockEntityData(stack, PBBlocks.CORRUPTED_SOUL_SAND_BLOCK_ENTITY.get(), output);
				event.accept(stack);
			}
			event.insertAfter(new ItemStack(Items.END_CRYSTAL), new ItemStack(PBItems.CORRUPTED_END_CRYSTAL.get()), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		}
		else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS)
		{
			event.insertAfter(new ItemStack(Items.NETHER_STAR), new ItemStack(PBItems.NETHER_STAR_SHARD.get()), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
			event.insertAfter(new ItemStack(Items.PRISMARINE_CRYSTALS), new ItemStack(PBItems.ELDER_GUARDIAN_SPIKE.get()), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		}
	}
}