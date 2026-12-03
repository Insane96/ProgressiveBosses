package insane96mcp.progressivebosses.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import insane96mcp.progressivebosses.ProgressiveBosses;
import insane96mcp.progressivebosses.module.dragon.corruptedendcrystal.CorruptedEndCrystalRenderer;
import insane96mcp.progressivebosses.setup.ClientSetup;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.client.renderer.entity.state.EnderDragonRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnderDragonRenderer.class)
public class EnderDragonRendererMixin {
    @Unique
    private static final Identifier ANGERED_EYES_LOCATION = ProgressiveBosses.id("textures/entity/enderdragon/angered_dragon_eyes.png");
    @Unique
    private static final RenderType ANGERED_EYES = RenderTypes.eyes(ANGERED_EYES_LOCATION);

    @WrapOperation(method = "submit(Lnet/minecraft/client/renderer/entity/state/EnderDragonRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EnderDragonRenderer;submitCrystalBeams(FFFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"))
    private void progressivebosses$useCorruptedBeam(float deltaX, float deltaY, float deltaZ, float timeInTicks, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, Operation<Void> original, @Local(argsOnly = true) EnderDragonRenderState state) {
        if (state.getRenderDataOrDefault(ClientSetup.DRAGON_CORRUPTED_BEAM, false))
            CorruptedEndCrystalRenderer.submitCrystalBeams(deltaX, deltaY, deltaZ, timeInTicks, poseStack, submitNodeCollector, lightCoords);
        else
            original.call(deltaX, deltaY, deltaZ, timeInTicks, poseStack, submitNodeCollector, lightCoords);
    }

    @ModifyExpressionValue(method = "submit(Lnet/minecraft/client/renderer/entity/state/EnderDragonRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/EnderDragonRenderer;EYES:Lnet/minecraft/client/renderer/rendertype/RenderType;"))
    private RenderType progressivebosses$changeEyesIfAngered(RenderType original, @Local(argsOnly = true) EnderDragonRenderState state) {
        return state.getRenderDataOrDefault(ClientSetup.DRAGON_ANGERED, false) ? ANGERED_EYES : original;
    }
}
