package com.newuniverse.nusmp.client.labyrinth.gate;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.newuniverse.nusmp.client.SafeAdditive;
import com.newuniverse.nusmp.labyrinth.gate.GateHeartBlock;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * 7.73.0: the round gate at the foot of the entrance: three discs of light turning against each other in place of the gate blocks (which are not drawn), and a soft pillar of light standing in the shaft. At most 3 + 24 quads a frame for
 * the one entrance in view (1 + 24 from further than 64 blocks), nothing beyond {@link #FAR} blocks.
 */
public final class GateHeartRenderer implements BlockEntityRenderer<GateHeartBlock.Heart> {
    private static final ResourceLocation SWIRL = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/hub/gate_swirl.png");
    private static final int FAR = 192, NEAR = 64;
    private static final float RADIUS = 7.05f, PILLAR = 96f;

    private final BlockEntityRenderDispatcher dispatcher;

    public GateHeartRenderer(BlockEntityRendererProvider.Context ctx) { dispatcher = ctx.getBlockEntityRenderDispatcher(); }

    @Override public boolean shouldRenderOffScreen(GateHeartBlock.Heart be) { return true; }

    @Override public int getViewDistance() { return FAR; }

    @Override public AABB getRenderBoundingBox(GateHeartBlock.Heart be) {
        BlockPos p = be.getBlockPos();
        return new AABB(p.getX() - 7, p.getY(), p.getZ() - 7, p.getX() + 8, p.getY() + PILLAR, p.getZ() + 8);
    }

    @Override
    public void render(GateHeartBlock.Heart be, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (be.getLevel() == null) return;
        float t = be.getLevel().getGameTime() % 72000 + partial;                      // every turn below is whole after an hour
        Vec3 cam = dispatcher.camera.getPosition();
        double dx = cam.x - be.getBlockPos().getX() - 0.5, dz = cam.z - be.getBlockPos().getZ() - 0.5, dy = cam.y - be.getBlockPos().getY(), flat = Math.sqrt(dx * dx + dz * dz);
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        boolean near = flat < NEAR && Math.abs(dy) < NEAR;
        VertexConsumer vc = buffers.getBuffer(SafeAdditive.emissive(SWIRL));
        disc(pose, vc, 0.86f, RADIUS, -t * 0.45f, 0.72f, 0.6f, 0.95f, 1f);
        if (near) {
            disc(pose, vc, 0.92f, RADIUS * 0.72f, -t * 0.9f, 0.95f, 0.8f, 1f, 0.6f);
            disc(pose, vc, 0.98f, RADIUS * 0.4f, t * 1.35f, 1f, 0.95f, 1f, 0.7f);
        }
        pose.mulPose(Axis.YP.rotation((float) Math.atan2(dx, dz)));                   // the pillar's face turns to the viewer
        float fade = (float) Math.min(1, Math.max(0, (flat - 2) / 8));                // looking straight down it there is nothing to see
        if (fade > 0.01f) {
            VertexConsumer glow = buffers.getBuffer(SafeAdditive.lightning());
            Matrix4f m = pose.last().pose();
            float pulse = 0.9f + 0.1f * (float) Math.sin(t * 0.06f);
            pillar(glow, m, 6.2f, 0.26f * fade * pulse, 0.45f, 0.24f, 0.95f);
            pillar(glow, m, 2.6f, 0.42f * fade * pulse, 0.72f, 0.5f, 1f);
        }
        pose.popPose();
    }

    private static void disc(PoseStack pose, VertexConsumer vc, float y, float r, float degrees, float red, float green, float blue, float alpha) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(degrees));
        PoseStack.Pose p = pose.last();
        for (int i = 0; i < 4; i++) {
            float u = i == 1 || i == 2 ? 1 : 0, v = i < 2 ? 1 : 0;
            vc.addVertex(p.pose(), (u * 2 - 1) * r, y, (v * 2 - 1) * r).setColor(red, green, blue, alpha).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(p, 0, 1, 0);
        }
        pose.popPose();
    }

    /** Bright along its middle, gone at its edges; strongest at the gate, gone at its top. Three lengths, two halves, both sides. */
    private static void pillar(VertexConsumer vc, Matrix4f m, float w, float a, float r, float g, float b) {
        float[] h = {1.2f, 34, 60, PILLAR}, s = {1f, 0.85f, 0.4f, 0f};
        for (int i = 0; i < 3; i++) for (int side = -1; side <= 1; side += 2) {
            float x = w * side;
            float[][] q = {{0, h[i], a * s[i]}, {x, h[i], 0}, {x, h[i + 1], 0}, {0, h[i + 1], a * s[i + 1]}};
            for (float[] c : q) vc.addVertex(m, c[0], c[1], 0).setColor(r, g, b, c[2]);
            for (int k = 3; k >= 0; k--) vc.addVertex(m, q[k][0], q[k][1], 0).setColor(r, g, b, q[k][2]);
        }
    }
}
