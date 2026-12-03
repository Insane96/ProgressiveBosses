package insane96mcp.progressivebosses.mixin.accessor;

import net.minecraft.world.level.ServerExplosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerExplosion.class)
public interface ServerExplosionAccessor {
    @Accessor
    boolean isFire();
}
