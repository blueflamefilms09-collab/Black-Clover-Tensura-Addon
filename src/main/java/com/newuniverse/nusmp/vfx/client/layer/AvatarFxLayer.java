package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.client.avatarpath.AvatarLookConfig;
import com.newuniverse.nusmp.client.avatarpath.AvatarStage;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.AbstractVfxLayer;
import com.newuniverse.nusmp.vfx.client.VfxBlend;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxManager;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import com.newuniverse.nusmp.vfx.client.VfxVertexBuffer;
import com.newuniverse.nusmp.vfx.client.avatar.AvatarScenes;
import com.newuniverse.nusmp.vfx.client.flow.FlowTrios;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.Set;

/** The magic of the seven avatar effects: {@link AvatarScenes} drawn at the two ends of the packet, round the bodies of the {@link AvatarStage}. At most {@link MagicMesh#MAX_QUADS} faces, thinned from 24 blocks on and for every one after the first of a frame. */
public final class AvatarFxLayer extends AbstractVfxLayer {
    private final MagicMesh flow = new MagicMesh();
    private final float[] quad = new float[12];
    private int frame, seen;

    @Override public Set<VfxShape> shapes() { return Set.of(VfxShape.AVATAR_FX); }
    @Override public int hardVertexCap(VfxShape shape) { return MagicMesh.MAX_QUADS * 4; }
    @Override public int vertexBudget(VfxShape shape) { return MagicMesh.MAX_QUADS * 4; }
    @Override public int planCost(VfxInstance inst, double distance) { return distance > 24 ? 1600 : 5000; }

    @Override
    public void render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        AvatarStage stage = AvatarStage.of(inst.seed);
        if (stage == null || !AvatarLookConfig.effects()) return;
        if (frame != VfxManager.frame()) { frame = VfxManager.frame(); seen = 0; }
        stage.pose(ctx.partialTick);
        Vec3 base = inst.payload.from(), way = inst.payload.to().subtract(base);
        float d = (float) Math.sqrt(way.x * way.x + way.z * way.z), sin = d < 1e-3f ? 0f : (float) way.x / d, cos = d < 1e-3f ? 1f : (float) way.z / d;
        double cx = ctx.camPos.x - base.x, cy = ctx.camPos.y - base.y, cz = ctx.camPos.z - base.z;
        double away = Math.sqrt(Math.min(base.distanceToSqr(ctx.camPos), inst.payload.to().distanceToSqr(ctx.camPos)));
        Vector3f r = ctx.camRight, u = ctx.camUp;
        flow.begin((float) (cx * cos - cz * sin), (float) cy, (float) (cx * sin + cz * cos), r.x * cos - r.z * sin, r.y, r.x * sin + r.z * cos, u.x * cos - u.z * sin, u.y, u.x * sin + u.z * cos,
                FollowerFxLayer.ownEyes(inst) ? 0.45f : 1f, ctx.detail * (seen++ > 0 ? 0.4f : 1f) * (float) Mth.clampedLerp(1, 0.25, (away - 16) / 24));
        AvatarScenes.play(flow, stage.time(ctx.partialTick), stage.cast);
        float bx = (float) -cx, by = (float) -cy, bz = (float) -cz;
        for (int i = 0; i < flow.quads(); i++) {
            for (int k = 0; k < 12; k += 3) {
                float x = flow.pos[i * 12 + k], z = flow.pos[i * 12 + k + 2];
                quad[k] = bx + x * cos + z * sin;
                quad[k + 1] = by + flow.pos[i * 12 + k + 1];
                quad[k + 2] = bz - x * sin + z * cos;
            }
            float near = FlowTrios.near(quad);                                       // nothing may fill your view
            if (near <= 0) continue;
            if (near < 1) for (int k = i * 4; k < i * 4 + 4; k++) flow.col[k] = MagicMesh.alpha(flow.col[k], near);
            int t = flow.tex[i];
            buf.quad(FollowerFxLayer.picture(t), flow.add[i] ? VfxBlend.ADD : MagicMesh.firm(t) ? VfxBlend.SOLID : VfxBlend.ALPHA, t != MagicMesh.SOFT, quad, flow.uv, i * 8, flow.col, i * 4);
        }
    }
}
