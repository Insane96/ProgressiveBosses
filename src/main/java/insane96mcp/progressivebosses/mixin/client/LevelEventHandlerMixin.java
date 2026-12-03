package insane96mcp.progressivebosses.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.LevelEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelEventHandler.class)
public class LevelEventHandlerMixin {
	@ModifyExpressionValue(method = "levelEvent", at = @At(value = "CONSTANT", args = "floatValue=64.0"))
    public float progressivebosses$increaseDragonSoundRange(float original) {
        return 128f;
    }
}
