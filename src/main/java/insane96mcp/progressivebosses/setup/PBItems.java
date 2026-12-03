package insane96mcp.progressivebosses.setup;

import insane96mcp.progressivebosses.ProgressiveBosses;
import insane96mcp.progressivebosses.module.dragon.corruptedendcrystal.CorruptedEndCrystalItem;
import insane96mcp.progressivebosses.module.wither.block.CorruptedSoulSandItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class PBItems {
    public static final DeferredRegister.Items REGISTRY = DeferredRegister.Items.createItems(ProgressiveBosses.MOD_ID);

    public static final DeferredItem<Item> NETHER_STAR_SHARD = REGISTRY.registerSimpleItem("nether_star_shard");
    public static final DeferredItem<BlockItem> CORRUPTED_SOUL_SAND = REGISTRY.registerItem("corrupted_soul_sand", properties -> new CorruptedSoulSandItem(PBBlocks.CORRUPTED_SOUL_SAND.get(), properties.useBlockDescriptionPrefix()));

    public static final DeferredItem<Item> ELDER_GUARDIAN_SPIKE = REGISTRY.registerSimpleItem("elder_guardian_spike");

    public static final DeferredItem<Item> CORRUPTED_END_CRYSTAL = REGISTRY.registerItem("corrupted_end_crystal", CorruptedEndCrystalItem::new);
}
