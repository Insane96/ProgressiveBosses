package insane96mcp.progressivebosses.setup;

import com.mojang.serialization.MapCodec;
import insane96mcp.progressivebosses.ProgressiveBosses;
import insane96mcp.progressivebosses.loot.LvlCondition;
import insane96mcp.progressivebosses.loot.RandomChanceWithLvlCondition;
import insane96mcp.progressivebosses.loot.SetCountPerLvl;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class PBLoot {
    public static final DeferredRegister<MapCodec<? extends LootItemCondition>> LOOT_CONDITIONS = DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, ProgressiveBosses.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends LootItemCondition>, MapCodec<LvlCondition>> LVL = LOOT_CONDITIONS.register("lvl", () -> LvlCondition.CODEC);
    public static final DeferredHolder<MapCodec<? extends LootItemCondition>, MapCodec<RandomChanceWithLvlCondition>> RANDOM_CHANCE_WITH_LVL = LOOT_CONDITIONS.register("random_chance_with_lvl", () -> RandomChanceWithLvlCondition.CODEC);

    public static final DeferredRegister<MapCodec<? extends LootItemFunction>> LOOT_FUNCTION = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, ProgressiveBosses.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends LootItemFunction>, MapCodec<SetCountPerLvl>> SET_COUNT_PER_LVL = LOOT_FUNCTION.register("set_count_per_lvl", () -> SetCountPerLvl.CODEC);
}
