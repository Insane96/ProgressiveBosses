package insane96mcp.progressivebosses.mixin.accessor;

import net.minecraft.world.level.levelgen.feature.EndSpikeFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EndSpikeFeature.EndSpike.class)
public interface EndSpikeAccessor {
    @Mutable
    @Accessor
    void setGuarded(boolean guarded);
}
