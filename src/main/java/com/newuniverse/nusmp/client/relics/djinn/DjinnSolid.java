package com.newuniverse.nusmp.client.relics.djinn;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.client.SafeAdditive;
import com.newuniverse.nusmp.perf.PerfSettings;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * What a Djinn's act is made of, never a flat picture (the owner's rule): solid bars and blocks, water with a round, wet surface, and soft light that falls off to nothing. An act is run twice, once for
 * the matter and once for the light round it, and each call draws only in its own run, so the two render types are not mixed. The player's effect quality ({@code VfxQuality}) thins it out. Nothing is
 * allocated. Render thread only.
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

    /** The player's effect quality: 0.5, 0.75 or 1. */
    float detail = 1f;
    private float scale = 1f;

    private DjinnSolid() {}

    static DjinnSolid begin(PoseStack pose, MultiBufferSource buffers, boolean light) {
        ONE.light = light;
        ONE.pose = pose.last();
        ONE.scale = ONE.pose.pose().transformDirection(1f, 0f, 0f, ONE.d).length();
        ONE.detail = PerfSettings.vfxQuality().detail;
        ONE.rows = 0;
        ONE.out = buffers.getBuffer(light ? SafeAdditive.additive(WHITE) : RenderType.entityTranslucent(WHITE));
        return ONE;
    }

    private boolean skip(boolean glow, float alpha) { return glow != light || alpha <= 0.02f; }

    /** {@code n} at the player's effect quality, at least 2. */
    int count(int n) { return Math.max(2, Math.round(n * detail)); }

    /** A square bar from a to b, {@code w} thick on each side of its line; as light, a soft beam round that line. */
    void bar(boolean glow, int rgb, float alpha, float ax, float ay, float az, float bx, float by, float bz, float w) {
        if (skip(glow, alpha) || w <= 0.005f) return;
        pose.pose().transformPosition((ax + bx) / 2f, (ay + by) / 2f, (az + bz) / 2f, e);
        w = Math.min(w, e.length() * (glow ? 0.03f : 0.012f) / scale);      // never a thick beam right before the eyes
        if (light) { beam(rgb, alpha, ax, ay, az, bx, by, bz, w); return; }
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

    /** A small block; as light, a soft round glow about its middle. */
    void cube(boolean glow, int rgb, float alpha, Matrix4f m, float r) {
        if (glow) flare(rgb, alpha, m.getTranslation(e), r * 3f);
        else box(false, rgb, alpha, m, -r, -r, -r, r, r, r);
    }

    /** A ring of {@code sides} bars lying flat at height y round the body's axis, turned by {@code turn} radians. */
    void ring(boolean glow, int rgb, float alpha, float y, float r, float w, int sides, float turn) {
        if (skip(glow, alpha)) return;
        for (int i = 0; i < sides; i++) {
            float a = turn + i * 6.2832f / sides, b = a + 6.2832f / sides;
            bar(glow, rgb, alpha, DjinnAct.cos(a) * r, y, DjinnAct.sin(a) * r, DjinnAct.cos(b) * r, y, DjinnAct.sin(b) * r, w);
        }
    }

    // ================================================================ light
    /** Two crossfading ribbons that always face the camera: a tight bright one and a wide faint one. */
    private void beam(int rgb, float alpha, float ax, float ay, float az, float bx, float by, float bz, float w) {
        Matrix4f m = pose.pose();
        m.transformPosition(ax, ay, az, u);
        m.transformPosition(bx, by, bz, v);
        d.set(v).sub(u).normalize();
        n.set(u).add(v).mul(-0.5f).normalize();                               // towards the camera
        d.cross(n, e);
        if (e.lengthSquared() < 1e-4f) return;                                // seen from its end
        e.normalize();
        for (int layer = 0; layer < 2; layer++) {
            float wide = w * scale * (layer == 0 ? 1.7f : 4.5f), k = alpha * (layer == 0 ? 0.9f : 0.3f), x = e.x * wide, y = e.y * wide, z = e.z * wide;
            shine(u.x, u.y, u.z, rgb, k); shine(u.x + x, u.y + y, u.z + z, rgb, 0f); shine(v.x + x, v.y + y, v.z + z, rgb, 0f); shine(v.x, v.y, v.z, rgb, k);
            shine(u.x, u.y, u.z, rgb, k); shine(v.x, v.y, v.z, rgb, k); shine(v.x - x, v.y - y, v.z - z, rgb, 0f); shine(u.x - x, u.y - y, u.z - z, rgb, 0f);
        }
    }

    /** A soft round glow that faces the camera. */
    void flare(int rgb, float alpha, Vector3f at, float r) {
        if (skip(true, alpha)) return;
        pose.pose().transformPosition(at, c0);
        n.set(c0).negate().normalize();
        u.set(0f, 1f, 0f);
        if (Math.abs(n.y) > 0.9f) u.set(1f, 0f, 0f);
        u.cross(n).normalize();
        n.cross(u, v);
        fan(rgb, alpha, r * scale);
    }

    /** Light lying on the ground at height y, brightest in the middle. */
    void pool(int rgb, float alpha, float y, float r) {
        if (skip(true, alpha)) return;
        pose.pose().transformPosition(0f, y, 0f, c0);
        u.set(1f, 0f, 0f);
        v.set(0f, 0f, -1f);
        fan(rgb, alpha, r * scale);
    }

    private void fan(int rgb, float alpha, float r) {
        for (int i = 0; i < 16; i += 2) {                                     // an inner bright disc and a wide faint skirt, two slices a quad
            for (int layer = 0; layer < 2; layer++) {
                float k = alpha * (layer == 0 ? 0.7f : 0.3f), q = layer == 0 ? r * 0.45f : r;
                shine(c0.x, c0.y, c0.z, rgb, k);
                for (int j = 0; j < 3; j++) {
                    float a = (i + j) * 0.3927f, x = DjinnAct.cos(a) * q, y = DjinnAct.sin(a) * q;
                    shine(c0.x + u.x * x + v.x * y, c0.y + u.y * x + v.y * y, c0.z + u.z * x + v.z * y, rgb, 0f);
                }
            }
        }
    }

    private void shine(float x, float y, float z, int rgb, float k) {
        k = Math.min(1f, k);
        put(x, y, z, (rgb >> 16 & 255) * k, (rgb >> 8 & 255) * k, (rgb & 255) * k, 255f);
    }

    /** One corner in the pose's own space, full bright; the normal points up, so the game's own shading leaves the colour alone. */
    private void put(float x, float y, float z, float r, float g, float b, float a) {
        out.addVertex(x, y, z).setColor((int) r, (int) g, (int) b, (int) a).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(DjinnDraw.FULL).setNormal(0f, 1f, 0f);
    }

    // ================================================================ water
    /** Corners of one row: x y z, then r g b a. */
    private static final int ROW = 49;
    private float[] last = new float[ROW * 7], row = new float[ROW * 7];
    private int rows, at, lastAt;
    private final Vector3f c0 = new Vector3f(), w = new Vector3f(), t = new Vector3f(), side = new Vector3f(), up = new Vector3f();

    /** The next row starts a new surface. */
    void cut() { rows = 0; at = 0; }

    /**
     * The next slice of a round stream, joined to the slice before it: {@code dir} is the way it runs, {@code flow} moves the light and dark bands along it. Every corner is shaded by the view: deep blue
     * where you look into it, pale at its edges, a glint where the sky is mirrored.
     */
    void water(Vector3f mid, Vector3f dir, float r, float alpha, float flow, float foam) {
        pose.pose().transformPosition(mid, c0);
        pose.pose().transformDirection(dir, t).normalize();
        if (rows == 0) side.set(Math.abs(t.y) < 0.9f ? 0f : 1f, Math.abs(t.y) < 0.9f ? 1f : 0f, 0f);
        side.fma(-side.dot(t), t);
        if (side.lengthSquared() < 1e-5f) side.set(t.z, t.x, t.y).fma(-(t.z * t.x + t.x * t.y + t.y * t.z), t);
        side.normalize();
        t.cross(side, up);
        int sides = detail < 0.6f ? 5 : detail < 0.9f ? 6 : 8;
        for (int i = 0; i <= sides; i++) {
            float a = (i % sides) * 6.2832f / sides, k = r * scale * (1f + 0.14f * DjinnAct.sin(a * 2f + flow * 0.8f));
            n.set(side).mul(DjinnAct.cos(a)).fma(DjinnAct.sin(a), up);
            corner(c0.x + n.x * k, c0.y + n.y * k, c0.z + n.z * k, alpha, a + flow, foam);
        }
        endRow();
    }

    /** One corner of an open sheet of water, in model pixels; {@code nx..nz} is where its outside looks, in the same space. */
    void sheet(float x, float y, float z, float nx, float ny, float nz, float alpha, float flow, float foam) {
        pose.pose().transformPosition(x, y, z, w);
        float px = w.x, py = w.y, pz = w.z;
        pose.pose().transformDirection(nx, ny, nz, n).normalize();
        corner(px, py, pz, alpha, flow, foam);
    }

    private void corner(float x, float y, float z, float alpha, float flow, float foam) {
        w.set(x, y, z).negate().normalize();
        float rim = 1f - Math.abs(n.dot(w)), r, g, b, a;
        rim *= rim;
        if (light) {
            float gl = Math.max(0f, n.dot(w.add(0.35f, 0.85f, 0.4f).normalize()));
            gl *= gl; gl *= gl; gl *= gl; gl *= gl;                           // the 16th power: a small wet glint
            float k = alpha * (0.85f * gl + 0.22f * rim);
            r = 150f * k; g = 215f * k; b = 255f * k; a = 255f;
        } else {
            float band = 0.5f + 0.5f * DjinnAct.sin(flow), lit = 0.6f + 0.4f * n.y, f = Math.min(1f, foam + 0.5f * rim + 0.7f * Math.max(0f, band - 0.82f) / 0.18f * 0.5f);
            r = lerp((14f + 46f * band) * lit, 216f, f);
            g = lerp((78f + 92f * band) * lit, 243f, f);
            b = lerp((178f + 77f * band) * lit, 255f, f);
            a = 255f * Math.min(1f, alpha * (0.74f + 0.26f * Math.max(rim, foam)));
        }
        int o = at++ * 7;
        row[o] = x; row[o + 1] = y; row[o + 2] = z; row[o + 3] = r; row[o + 4] = g; row[o + 5] = b; row[o + 6] = a;
    }

    void endRow() {
        if (rows++ > 0) for (int i = 0; i + 1 < Math.min(at, lastAt); i++) {
            int o = i * 7;
            corner(last, o); corner(last, o + 7); corner(row, o + 7); corner(row, o);
        }
        float[] x = last;
        last = row;
        row = x;
        lastAt = at;
        at = 0;
    }

    private void corner(float[] q, int o) { put(q[o], q[o + 1], q[o + 2], q[o + 3], q[o + 4], q[o + 5], q[o + 6]); }

    private static float lerp(float a, float b, float k) { return DjinnAct.lerp(a, b, k); }

    // ================================================================ blocks
    private void emit(int rgb, float alpha) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255, a = (int) (255 * Math.min(1f, alpha));
        for (int[] f : FACES) {
            int p = f[0] * 3, q = f[1] * 3, s = f[3] * 3;
            d.set(c[q] - c[p], c[q + 1] - c[p + 1], c[q + 2] - c[p + 2]);
            e.set(c[s] - c[p], c[s + 1] - c[p + 1], c[s + 2] - c[p + 2]);
            e.cross(d, n);
            if (n.lengthSquared() < 1e-9f) continue;
            if ((rgb >> 8 & 255) > 0xB0) n.set(0f, 1f, 0f);                      // lightning and foam shine: lit from above on every side, or the game shades them grey like stone
            else pose.normal().transform(n).normalize();
            for (int i : f) {
                pose.pose().transformPosition(c[i * 3], c[i * 3 + 1], c[i * 3 + 2], e);
                out.addVertex(e.x, e.y, e.z).setColor(r, g, b, a).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(DjinnDraw.FULL).setNormal(n.x, n.y, n.z);
            }
        }
    }
}
