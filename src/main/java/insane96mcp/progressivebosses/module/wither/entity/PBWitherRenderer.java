package insane96mcp.progressivebosses.module.wither.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import insane96mcp.progressivebosses.ProgressiveBosses;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class PBWitherRenderer extends MobRenderer<PBWither, PBWitherRenderState, PBWitherModel> {
    private static final Identifier WITHER_CHARGING_LOCATION = ProgressiveBosses.id("textures/entity/wither/wither_charge.png");
    private static final Identifier WITHER_INVULNERABLE_LOCATION = Identifier.withDefaultNamespace("textures/entity/wither/wither_invulnerable.png");
    private static final Identifier WITHER_LOCATION = Identifier.withDefaultNamespace("textures/entity/wither/wither.png");

    public PBWitherRenderer(EntityRendererProvider.Context context) {
        super(context, new PBWitherModel(context.bakeLayer(ModelLayers.WITHER)), 1.0F);
        this.addLayer(new PBWitherArmorLayer(this, context.getModelSet()));
    }

    @Override
    protected int getBlockLightLevel(PBWither wither, BlockPos pos) {
        return 15;
    }

    @Override
    public PBWitherRenderState createRenderState() {
        return new PBWitherRenderState();
    }

    @Override
    public void extractRenderState(PBWither wither, PBWitherRenderState state, float partialTicks) {
        super.extractRenderState(wither, state, partialTicks);
        state.invulnerableTicks = remainingTicks(wither.getInvulnerableTicks(), partialTicks);
        for (int i = 0; i < state.xHeadRots.length; i++) {
            state.xHeadRots[i] = wither.getHeadXRot(i);
            state.yHeadRots[i] = wither.getHeadYRot(i);
        }
        state.isPowered = wither.isPowered();
        state.chargingTicks = wither.getChargingTicks();
        state.barrageChargeUpTicks = remainingTicks(wither.getBarrageChargeUpTicks(), partialTicks);
        state.dyingTicks = remainingTicks(wither.getDyingAnimationTicks(), partialTicks);
    }

    private static float remainingTicks(int ticks, float partialTicks) {
        return ticks > 0 ? ticks - partialTicks : 0f;
    }

    @Override
    public Identifier getTextureLocation(PBWitherRenderState state) {
        if (state.dyingTicks > 0)
            return WITHER_LOCATION;
        int c = state.chargingTicks;
        if (c > 0)
            return c < 30 || (c > 50 && c % 10 < 5) || (c < 50 && c % 4 >= 2) ? WITHER_CHARGING_LOCATION : WITHER_LOCATION;
        int i = Mth.ceil(state.invulnerableTicks);
        return i > 0 && (i > 80 || i / 5 % 2 != 1) ? WITHER_INVULNERABLE_LOCATION : WITHER_LOCATION;
    }

    @Override
    protected float getWhiteOverlayProgress(PBWitherRenderState state) {
        if (state.dyingTicks > 0)
            return (95 - Mth.ceil(state.dyingTicks)) / 100f;
        return super.getWhiteOverlayProgress(state);
    }

    @Override
    protected boolean isShaking(PBWitherRenderState state) {
        return state.dyingTicks > 0;
    }

    @Override
    protected void scale(PBWitherRenderState state, PoseStack poseStack) {
        if (state.barrageChargeUpTicks > 0) {
            float scale = 1f;
            scale += (PBWither.BARRAGE_CHARGE_UP_TICKS - state.barrageChargeUpTicks) * 0.01f;
            if (state.barrageChargeUpTicks <= 5)
                scale -= (0.01f * PBWither.BARRAGE_CHARGE_UP_TICKS / 5f) * (5 - state.barrageChargeUpTicks);
            poseStack.scale(scale, scale, scale);
        }

        float scale = 2.0F;
        if (state.invulnerableTicks > 0) {
            scale -= state.invulnerableTicks / 220.0F * 0.5F;
        }
        if (state.dyingTicks > 0) {
            scale += (100f - state.dyingTicks) * 0.01f;
            if (state.dyingTicks <= 5)
                scale -= (5f - (state.dyingTicks + 0.5f)) * 0.45f;
        }
        poseStack.scale(scale, scale, scale);
    }
}
