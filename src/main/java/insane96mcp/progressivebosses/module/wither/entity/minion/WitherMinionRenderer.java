package insane96mcp.progressivebosses.module.wither.entity.minion;

import com.mojang.blaze3d.vertex.PoseStack;
import insane96mcp.progressivebosses.ProgressiveBosses;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.AbstractSkeletonRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;

public class WitherMinionRenderer extends AbstractSkeletonRenderer<WitherMinion, SkeletonRenderState> {
	private static final Identifier MINION_TEXTURES = ProgressiveBosses.id("textures/entity/wither_minion.png");

	public WitherMinionRenderer(EntityRendererProvider.Context context) {
		super(context, ModelLayers.SKELETON, ModelLayers.SKELETON_ARMOR);
	}

	@Override
	public SkeletonRenderState createRenderState() {
		return new SkeletonRenderState();
	}

	@Override
	public Identifier getTextureLocation(SkeletonRenderState state) {
		return MINION_TEXTURES;
	}

	@Override
	protected void scale(SkeletonRenderState state, PoseStack poseStack) {
		poseStack.scale(0.75f, 0.75f, 0.75f);
	}
}
