package insane96mcp.progressivebosses.mixin.accessor;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.dimension.end.EnderDragonFight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EnderDragonFight.class)
public interface EnderDragonFightAccessor {
    @Accessor
    void setDragonKilled(boolean dragonKilled);
    @Accessor
    ServerLevel getLevel();
    @Accessor
    BlockPos getExitPortalLocation();

    @Accessor("dragonKilled")
    boolean isDragonKilled();
}
