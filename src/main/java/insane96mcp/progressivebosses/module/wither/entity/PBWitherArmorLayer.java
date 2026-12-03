package insane96mcp.progressivebosses.module.wither.entity;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class PBWitherArmorLayer extends EnergySwirlLayer<PBWitherRenderState, PBWitherModel> {
    private static final Identifier WITHER_ARMOR_LOCATION = Identifier.withDefaultNamespace("textures/entity/wither/wither_armor.png");
    private final PBWitherModel model;

    public PBWitherArmorLayer(RenderLayerParent<PBWitherRenderState, PBWitherModel> renderer, EntityModelSet modelSet) {
        super(renderer);
        this.model = new PBWitherModel(modelSet.bakeLayer(ModelLayers.WITHER_ARMOR));
    }

    @Override
    protected boolean isPowered(PBWitherRenderState state) {
        return state.isPowered;
    }

    @Override
    protected float xOffset(float tickCount) {
        return Mth.cos(tickCount * 0.02F) * 3.0F;
    }

    @Override
    protected Identifier getTextureLocation() {
        return WITHER_ARMOR_LOCATION;
    }

    @Override
    protected PBWitherModel model() {
        return this.model;
    }
}
