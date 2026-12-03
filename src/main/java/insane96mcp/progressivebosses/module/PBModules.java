package insane96mcp.progressivebosses.module;

import insane96mcp.insanelib.core.feature.Module;
import insane96mcp.progressivebosses.ProgressiveBosses;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.config.ModConfig;

public class PBModules {
	public static final String ENDER_DRAGON = ProgressiveBosses.MOD_ID + ":ender_dragon";
	public static final String WITHER = ProgressiveBosses.MOD_ID + ":wither";
	public static final String ELDER_GUARDIAN = ProgressiveBosses.MOD_ID + ":elder_guardian";

	public static void init(IEventBus eventBus) {
		create(ENDER_DRAGON, "Ender Dragon", eventBus);
		create(WITHER, "Wither", eventBus);
		create(ELDER_GUARDIAN, "Elder Guardian", eventBus);
	}

	public static void create(String id, String name, IEventBus eventBus) {
		Module.Builder.create(Identifier.parse(id), name, ModConfig.Type.SERVER, eventBus).build();
	}
}
