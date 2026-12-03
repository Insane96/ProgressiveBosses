package insane96mcp.progressivebosses.module.dragon.corruptedendcrystal;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import insane96mcp.progressivebosses.ProgressiveBosses;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.crystal.EndCrystalModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EndCrystalRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class CorruptedEndCrystalRenderer extends EntityRenderer<CorruptedEndCrystal, EndCrystalRenderState> {
    private static final Identifier END_CRYSTAL_LOCATION = ProgressiveBosses.id("textures/entity/corrupted_end_crystal/corrupted_end_crystal.png");
    private static final Identifier CRYSTAL_BEAM_LOCATION = ProgressiveBosses.id("textures/entity/corrupted_end_crystal/corrupted_end_crystal_beam.png");
    private static final RenderType BEAM = RenderTypes.endCrystalBeam(CRYSTAL_BEAM_LOCATION);
    private final EndCrystalModel model;

    public CorruptedEndCrystalRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.5F;
        this.model = new EndCrystalModel(context.bakeLayer(ModelLayers.END_CRYSTAL));
    }

    @Override
    public void submit(EndCrystalRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.scale(2.0F, 2.0F, 2.0F);
        poseStack.translate(0.0F, -0.5F, 0.0F);
        submitNodeCollector.submitModel(this.model, state, poseStack, END_CRYSTAL_LOCATION, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        poseStack.popPose();
        Vec3 beamOffset = state.beamOffset;
        if (beamOffset != null) {
            poseStack.translate(beamOffset);
            submitCrystalBeams((float) -beamOffset.x, (float) -beamOffset.y + EndCrystalRenderer.getY(state.ageInTicks), (float) -beamOffset.z, state.ageInTicks, poseStack, submitNodeCollector, state.lightCoords);
        }
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    /// Same as {@link net.minecraft.client.renderer.entity.EnderDragonRenderer#submitCrystalBeams} but with the corrupted texture
    public static void submitCrystalBeams(float deltaX, float deltaY, float deltaZ, float timeInTicks, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords) {
        float horizontalLength = Mth.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        float length = Mth.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
        poseStack.pushPose();
        poseStack.translate(0.0F, 2.0F, 0.0F);
        poseStack.mulPose(Axis.YP.rotation((float) (-Math.atan2(deltaZ, deltaX)) - (float) (Math.PI / 2)));
        poseStack.mulPose(Axis.XP.rotation((float) (-Math.atan2(horizontalLength, deltaY)) - (float) (Math.PI / 2)));
        float v0 = -timeInTicks * 0.01F;
        float v1 = length / 32.0F - timeInTicks * 0.01F;
        submitNodeCollector.submitCustomGeometry(poseStack, BEAM, (pose, buffer) -> {
            float lastSin = 0.0F;
            float lastCos = 0.75F;
            float lastU = 0.0F;

            for (int i = 1; i <= 8; i++) {
                float sin = Mth.sin(i * (float) (Math.PI * 2) / 8.0F) * 0.75F;
                float cos = Mth.cos(i * (float) (Math.PI * 2) / 8.0F) * 0.75F;
                float u = i / 8.0F;
                buffer.addVertex(pose, lastSin * 0.2F, lastCos * 0.2F, 0.0F).setColor(0xFF000000).setUv(lastU, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, 0.0F, -1.0F, 0.0F);
                buffer.addVertex(pose, lastSin, lastCos, length).setColor(0xFFFFFFFF).setUv(lastU, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, 0.0F, -1.0F, 0.0F);
                buffer.addVertex(pose, sin, cos, length).setColor(0xFFFFFFFF).setUv(u, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, 0.0F, -1.0F, 0.0F);
                buffer.addVertex(pose, sin * 0.2F, cos * 0.2F, 0.0F).setColor(0xFF000000).setUv(u, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(lightCoords).setNormal(pose, 0.0F, -1.0F, 0.0F);
                lastSin = sin;
                lastCos = cos;
                lastU = u;
            }
        });
        poseStack.popPose();
    }

    @Override
    public EndCrystalRenderState createRenderState() {
        return new EndCrystalRenderState();
    }

    @Override
    public void extractRenderState(CorruptedEndCrystal entity, EndCrystalRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.ageInTicks = entity.time + partialTicks;
        state.showsBottom = entity.showsBottom();
        BlockPos beamTarget = entity.getBeamTarget();
        state.beamOffset = beamTarget != null ? Vec3.atCenterOf(beamTarget).subtract(entity.getPosition(partialTicks)) : null;
    }

    @Override
    public boolean shouldRender(CorruptedEndCrystal entity, Frustum frustum, double camX, double camY, double camZ) {
        return super.shouldRender(entity, frustum, camX, camY, camZ) || entity.getBeamTarget() != null;
    }
}
