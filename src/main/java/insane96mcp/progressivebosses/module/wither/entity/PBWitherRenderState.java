package insane96mcp.progressivebosses.module.wither.entity;

import net.minecraft.client.renderer.entity.state.WitherRenderState;

public class PBWitherRenderState extends WitherRenderState {
    public int chargingTicks;
    /// The remaining ticks, 0 if it's not charging up the barrage attack
    public float barrageChargeUpTicks;
    /// The remaining ticks, 0 if it's not dying
    public float dyingTicks;
}
