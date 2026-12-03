package insane96mcp.progressivebosses.module.wither.entity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/// Same as {@link net.minecraft.client.model.monster.wither.WitherBossModel}, uses its layers
public class PBWitherModel extends EntityModel<PBWitherRenderState> {
    private final ModelPart centerHead;
    private final ModelPart rightHead;
    private final ModelPart leftHead;
    private final ModelPart ribcage;
    private final ModelPart tail;

    public PBWitherModel(ModelPart root) {
        super(root);
        this.ribcage = root.getChild("ribcage");
        this.tail = root.getChild("tail");
        this.centerHead = root.getChild("center_head");
        this.rightHead = root.getChild("right_head");
        this.leftHead = root.getChild("left_head");
    }

    @Override
    public void setupAnim(PBWitherRenderState state) {
        super.setupAnim(state);
        setupHeadRotation(state, this.rightHead, 0);
        setupHeadRotation(state, this.leftHead, 1);
        float anim = Mth.cos(state.ageInTicks * 0.1F);
        this.ribcage.xRot = (0.065F + 0.05F * anim) * (float) Math.PI;
        this.tail.setPos(-2.0F, 6.9F + Mth.cos(this.ribcage.xRot) * 10.0F, -0.5F + Mth.sin(this.ribcage.xRot) * 10.0F);
        this.tail.xRot = (0.265F + 0.1F * anim) * (float) Math.PI;
        this.centerHead.yRot = state.yRot * Mth.DEG_TO_RAD;
        this.centerHead.xRot = state.xRot * Mth.DEG_TO_RAD;
    }

    private static void setupHeadRotation(PBWitherRenderState state, ModelPart head, int headIndex) {
        head.yRot = (state.yHeadRots[headIndex] - state.bodyRot) * Mth.DEG_TO_RAD;
        head.xRot = state.xHeadRots[headIndex] * Mth.DEG_TO_RAD;
    }
}
