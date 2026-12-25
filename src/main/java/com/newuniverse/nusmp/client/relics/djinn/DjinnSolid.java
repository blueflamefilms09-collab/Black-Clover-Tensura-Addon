package com.newuniverse.nusmp.client.relics.djinn;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.client.SafeAdditive;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Untextured solid blocks for a Djinn's act: bolts, water, drops and rings are built from six-sided bars and boxes, never from flat pictures (the owner's rule). An act is run twice, once for the matter
 * and once for the light round it, and each call draws only in its own run, so the two render types are not mixed. Nothing is allocated. Render thread only.
 */
final class DjinnSolid {
    private static final ResourceLocation WHITE = ResourceLocation.withDefaultNamespace("textures/misc/white.png");
    private static final int[][] FACES = {{0, 1, 2, 3}, {5, 4, 7, 6}, {4, 0, 3, 7}, {1, 5, 6, 2}, {4, 5, 1, 0}, {3, 2, 6, 7}};
    private static final DjinnSolid ONE = new DjinnSolid();

    private boolean light;
    private VertexConsumer out;
    private PoseStack.Pose pose;
    private final float[] c = new float[24];
    private final Vector3f d = new Vector3f(), u = new Vector3f(), v = new Vector3f(), e = new Vector3f(), n = new Vector3f();

    private DjinnSolid() {}

    static DjinnSolid begin(PoseStack pose, MultiBufferSource buffers, boolean light) {
        ONE.light = light;
        ONE.pose = pose.last();
        ONE.out = buffers.getBuffer(light ? SafeAdditive.additive(WHITE) : RenderType.entityTranslucent(WHITE));
        return ONE;
    }

    private boolean skip(boolean glow, float alpha) { return glow != light || alpha <= 0.02f; }

    /** A square bar from a to b, {@code w} thick on each side of its line. */
    void bar(boolean glow, int rgb, float alpha, float ax, float ay, float az, float bx, float by, float bz, float w) {
        if (skip(glow, alpha) || w <= 0.005f) return;
        d.set(bx - ax, by - ay, bz - az);
        if (d.lengthSquared() < 1e-6f) return;
        d.normalize();
        if (Math.abs(d.y) < 0.9f) u.set(0f, 1f, 0f); else u.set(1f, 0f, 0f);
        u.cross(d).normalize().mul(w);
        d.cross(u, v);                                                      // as long as u: d is a unit vector square to it
        for (int i = 0; i < 8; i++) {
            float su = (i & 3) == 0 || (i & 3) == 3 ? -1f : 1f, sv = (i & 3) < 2 ? -1f : 1f;
            c[i * 3] = (i < 4 ? ax : bx) + u.x * su + v.x * sv;
            c[i * 3 + 1] = (i < 4 ? ay : by) + u.y * su + v.y * sv;
            c[i * 3 + 2] = (i < 4 ? az : bz) + u.z * su + v.z * sv;
        }
        emit(rgb, alpha);
    }

    void bar(boolean glow, int rgb, float alpha, Vector3f a, Vector3f b, float w) { bar(glow, rgb, alpha, a.x, a.y, a.z, b.x, b.y, b.z, w); }

    /** A box in the space of {@code m}. */
    void box(boolean glow, int rgb, float alpha, Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1) {
        if (skip(glow, alpha)) return;
        for (int i = 0; i < 8; i++) {
            m.transformPosition((i & 3) == 0 || (i & 3) == 3 ? x0 : x1, (i & 3) < 2 ? y0 : y1, i < 4 ? z0 : z1, e);
            c[i * 3] = e.x;
            c[i * 3 + 1] = e.y;
            c[i * 3 + 2] = e.z;
        }
        emit(rgb, alpha);
    }

    void cube(boolean glow, int rgb, float alpha, Matrix4f m, float r) { box(glow, rgb, alpha, m, -r, -r, -r, r, r, r); }

    /** A ring of {@code sides} bars lying flat at height y round the body's axis, turned by {@code turn} radians. */
    void ring(boolean glow, int rgb, float alpha, float y, float r, float w, int sides, float turn) {
        if (skip(glow, alpha)) return;
        for (int i = 0; i < sides; i++) {
            float a = turn + i * 6.2832f / sides, b = a + 6.2832f / sides;
            bar(glow, rgb, alpha, DjinnAct.cos(a) * r, y, DjinnAct.sin(a) * r, DjinnAct.cos(b) * r, y, DjinnAct.sin(b) * r, w);
        }
    }

    private void emit(int rgb, float alpha) {
        float k = Math.min(1f, alpha);
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255, a = (int) (255 * k);
        if (light) {                                                        // light is weighed by its strength, not by its cover
            r = (int) (r * k);
            g = (int) (g * k);
            b = (int) (b * k);
            a = 255;
        }
        for (int[] f : FACES) {
            int p = f[0] * 3, q = f[1] * 3, s = f[3] * 3;
            d.set(c[q] - c[p], c[q + 1] - c[p + 1], c[q + 2] - c[p + 2]);
            e.set(c[s] - c[p], c[s + 1] - c[p + 1], c[s + 2] - c[p + 2]);
            e.cross(d, n);
            if (n.lengthSquared() < 1e-9f) continue;
            pose.normal().transform(n).normalize();
            for (int i : f) {
                pose.pose().transformPosition(c[i * 3], c[i * 3 + 1], c[i * 3 + 2], e);
                out.addVertex(e.x, e.y, e.z).setColor(r, g, b, a).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(DjinnDraw.FULL).setNormal(n.x, n.y, n.z);
            }
        }
    }
}
