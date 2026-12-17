package com.newuniverse.nusmp.client.realm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;

/**
 * Why (6.1.0): the realm tears and gates are drawn like an End portal, not as a floating slit that crossed two planes and blended over its neighbours. A natural tear: a ring of 12 real End-portal-frame
 * block models (the 5x5 ring without its corners) with their Eyes, a 3x3 portal surface in the End portal's own starfield, and a light column in the realm's colour. A gate a player made already
 * stands on a real ring of eight blocks round its centre, so only the surface and the column are drawn. Client only draws; nothing is a block and nothing is collidable.
 * Cost per tear: 12 block models and 5 quads, only within {@link #RANGE} blocks, at most {@link #MAX_DRAWN} tears a frame; no allocation but the pose stack.
 */
final class RealmFramePortal {
    private RealmFramePortal() {}

    static final double RANGE = 64.0;
    static final int MAX_DRAWN = 8;
    private static final BlockState FRAME = Blocks.END_PORTAL_FRAME.defaultBlockState().setValue(EndPortalFrameBlock.HAS_EYE, true);
    /** The 12 frame cells round the 3x3 interior, as offsets from the centre cell. */
    private static final int[][] RING = {{-2, -1}, {-2, 0}, {-2, 1}, {2, -1}, {2, 0}, {2, 1}, {-1, -2}, {0, -2}, {1, -2}, {-1, 2}, {0, 2}, {1, 2}};

    /** {@code fy}: the ground the tear floats over (its top face); {@code open}: 0..1 grow-in; {@code accent}: 0xRRGGBB of the realm. */
    static void draw(Minecraft mc, PoseStack pose, MultiBufferSource.BufferSource buffers, double camX, double camY, double camZ, double x, double fy, double z, boolean gate, float open, int accent) {
        int cx = (int) Math.floor(x), cz = (int) Math.floor(z);
        // a gate's centre block is solid: its top is the surface's floor; a natural tear stands on the ground and its frames rise from it
        double base = gate ? fy + 1.1 : fy;
        int by = (int) Math.floor(gate ? fy + 0.1 : fy);
        BlockPos lightPos = new BlockPos(cx, by + 1, cz);
        int light = mc.level == null ? 0xF000F0 : Math.max(LevelRenderer.getLightColor(mc.level, lightPos), 0x900090);
        if (!gate && open > 0.3f) {
            for (int[] r : RING) {
                pose.pushPose();
                pose.translate(cx + r[0] - camX, by - camY, cz + r[1] - camZ);
                mc.getBlockRenderer().renderSingleBlock(FRAME, pose, buffers, light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
        }
        float surface = (float) (base + 0.75 - (gate ? 0.75 : 0.0));
        Matrix4f m = pose.last().pose();
        float x0 = (float) (cx - 1 - camX), x1 = (float) (cx + 2 - camX), z0 = (float) (cz - 1 - camZ), z1 = (float) (cz + 2 - camZ), y = (float) (surface - camY);
        VertexConsumer portal = buffers.getBuffer(RenderType.endPortal());
        portal.addVertex(m, x0, y, z0); portal.addVertex(m, x0, y, z1); portal.addVertex(m, x1, y, z1); portal.addVertex(m, x1, y, z0);
        portal.addVertex(m, x1, y, z0); portal.addVertex(m, x1, y, z1); portal.addVertex(m, x0, y, z1); portal.addVertex(m, x0, y, z0);      // both windings: it is seen from above and from below, whatever the cull state
        // the light column: four faces fading upward, additive, in the realm colour
        float r = ((accent >> 16) & 255) / 255f, g = ((accent >> 8) & 255) / 255f, b = (accent & 255) / 255f, a = 0.38f * Math.min(1f, open);
        float h = 2.6f * Math.min(1f, open);
        VertexConsumer col = buffers.getBuffer(com.newuniverse.nusmp.client.SafeAdditive.lightning());
        face(col, m, x0, z0, x1, z0, y, h, r, g, b, a); face(col, m, x1, z0, x1, z1, y, h, r, g, b, a);
        face(col, m, x1, z1, x0, z1, y, h, r, g, b, a); face(col, m, x0, z1, x0, z0, y, h, r, g, b, a);
    }

    private static void face(VertexConsumer vc, Matrix4f m, float ax, float az, float bx, float bz, float y, float h, float r, float g, float b, float a) {
        vc.addVertex(m, ax, y, az).setColor(r, g, b, a);
        vc.addVertex(m, bx, y, bz).setColor(r, g, b, a);
        vc.addVertex(m, bx, y + h, bz).setColor(r, g, b, 0f);
        vc.addVertex(m, ax, y + h, az).setColor(r, g, b, 0f);
        vc.addVertex(m, ax, y + h, az).setColor(r, g, b, 0f);      // and back again, so the face shows from both sides
        vc.addVertex(m, bx, y + h, bz).setColor(r, g, b, 0f);
        vc.addVertex(m, bx, y, bz).setColor(r, g, b, a);
        vc.addVertex(m, ax, y, az).setColor(r, g, b, a);
    }
}
