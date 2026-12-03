package insane96mcp.progressivebosses.module.wither.block;

import insane96mcp.progressivebosses.setup.PBBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;

public class CorruptedSoulSandBlockEntity extends BlockEntity {
    int lvl;

    public CorruptedSoulSandBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(PBBlocks.CORRUPTED_SOUL_SAND_BLOCK_ENTITY.get(), pPos, pBlockState);
    }

    public int getLvl() {
        return this.lvl;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.lvl = input.getIntOr("lvl", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("lvl", this.lvl);
    }
}
