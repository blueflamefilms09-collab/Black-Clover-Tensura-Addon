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
    /** All of it is drawn with one picture (tools/relics/djinn_magic_atlas.py), so blocks, circles, clouds and strokes share one buffer; PLAIN is the middle of its white square. */
    private static final ResourceLocation ATLAS = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/djinn/magic.png");
    private static final float PLAIN_U = 0.5625f, PLAIN_V = 0.9375f;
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
    /** Blocks within which a picture fades out before the eyes, so that whoever casts it still sees the field; 0 = never. */
    float clear;

    /** The light of a Dark Djinn's element: its bright blocks turn black, the deep-coloured ones and all its light take this colour. Negative: a light Djinn. */
    private int dark = -1;

    private DjinnSolid() {}

    static DjinnSolid begin(PoseStack pose, MultiBufferSource buffers, boolean light) {
        ONE.light = light;
        ONE.clear = 0f;
        ONE.dark = -1;
        ONE.pose = pose.last();
        ONE.scale = ONE.pose.pose().transformDirection(1f, 0f, 0f, ONE.d).length();
        ONE.detail = PerfSettings.vfxQuality().detail;
        ONE.rows = 0;
        ONE.out = buffers.getBuffer(light ? SafeAdditive.additive(ATLAS) : RenderType.entityTranslucent(ATLAS));
        return ONE;
    }

    DjinnSolid dark(int rgb) { dark = rgb; return this; }

    /** One corner's colour goes out, as {@link #dark} wants it. */
    private VertexConsumer colour(VertexConsumer vc, float r, float g, float b, float a) {
        if (dark >= 0) {
            float k = 0.3f * r + 0.59f * g + 0.11f * b;
            float most = Math.max(1f, Math.max(r, Math.max(g, b))), low = light ? 0f : 14f;
            k = light ? k / 255f : Math.clamp(1.3f - k / 130f, 0f, 1f) * (1f - Math.min(r, Math.min(g, b)) / most);
            r = low + ((dark >> 16 & 255) - low) * k;
            g = low + ((dark >> 8 & 255) - low) * k;
            b = low + ((dark & 255) - low) * k;
        }
        return vc.setColor((int) r, (int) g, (int) b, (int) a);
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
        emit(rgb, alpha, 2);                                                // a bar's two ends are too small to see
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
        emit(rgb, alpha, 0);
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
    private void put(float x, float y, float z, float r, float g, float b, float a) { put(x, y, z, r, g, b, a, PLAIN_U, PLAIN_V); }

    private void put(float x, float y, float z, float r, float g, float b, float a, float tu, float tv) {
        if (clear > 0f) {
            float k = seen(x, y, z);
            if (light) { r *= k; g *= k; b *= k; } else a *= k;
        }
        colour(out.addVertex(x, y, z), r, g, b, a).setUv(tu, tv).setOverlay(OverlayTexture.NO_OVERLAY).setLight(DjinnDraw.FULL).setNormal(0f, 1f, 0f);
    }

    /** How much of a corner at x, y, z (camera space) is left so near the eyes. */
    private float seen(float x, float y, float z) { return Math.clamp(((float) Math.sqrt(x * x + y * y + z * z) - 0.5f) / clear, 0f, 1f); }

    // ================================================================ water
    /** Corners of one row: x y z, then r g b a. */
    private static final int ROW = 50;
    private float[] last = new float[ROW * 7], row = new float[ROW * 7];
    private int rows, at, lastAt;
    private final Vector3f c0 = new Vector3f(), w = new Vector3f(), t = new Vector3f(), side = new Vector3f(), up = new Vector3f();

    /** The next row starts a new surface. */
    void cut() { rows = 0; at = 0; laid = false; }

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
        int sides = detail < 0.6f ? 4 : detail < 0.9f ? 5 : 6;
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

    // ================================================================ flame, wind, roots, sound: rows in plain colours
    private final Vector3f f0 = new Vector3f(), f1 = new Vector3f(), f2 = new Vector3f(), f3 = new Vector3f();

    /** True in the pass that adds light, false in the solid one. */
    boolean light() { return light; }

    /** The next corner of a row in one colour: solid with this alpha, or that much light. */
    void dot(float x, float y, float z, int rgb, float alpha) {
        pose.pose().transformPosition(x, y, z, w);
        float k = Math.max(0f, Math.min(1f, alpha)), m = light ? k : 1f;
        int o = at++ * 7;
        row[o] = w.x; row[o + 1] = w.y; row[o + 2] = w.z; row[o + 3] = (rgb >> 16 & 255) * m; row[o + 4] = (rgb >> 8 & 255) * m; row[o + 5] = (rgb & 255) * m; row[o + 6] = light ? 255f : 255f * k;
    }

    private static int mix(int a, int b, float k) {
        k = Math.max(0f, Math.min(1f, k));
        return (int) lerp(a >> 16 & 255, b >> 16 & 255, k) << 16 | (int) lerp(a >> 8 & 255, b >> 8 & 255, k) << 8 | (int) lerp(a & 255, b & 255, k);
    }

    private static final float[] FLAME = {0.86f, 0.98f, 0.72f, 0.46f, 0.22f};
    private static final int[] FIRE = {0xFFF07A, 0xFFCC34, 0xFF961A, 0xFF5812, 0xDE2A0C};
    static final int GOLD = 0xFFD873, ORANGE = 0xFF7A1C, RED = 0xD8240A;

    /** A flame from its root to root + (dx, dy, dz): a gold heart in an orange body whose tip runs out red. It licks to both sides by itself. Five blocks. */
    void flame(float x, float y, float z, float dx, float dy, float dz, float r, float flick, float alpha) {
        if (light || alpha <= 0.02f || r <= 0.02f) return;
        f0.set(dx, dy, dz);
        float len = f0.length();
        if (len < 0.05f) return;
        f0.div(len);
        f1.set(Math.abs(f0.y) < 0.9f ? 0f : 1f, Math.abs(f0.y) < 0.9f ? 1f : 0f, 0f).cross(f0).normalize();
        f0.cross(f1, f2);
        len *= 1f + 0.2f * DjinnAct.sin(flick * 1.7f) + 0.08f * DjinnAct.sin(flick * 2.9f);
        for (int k = 0; k < 5; k++) {
            float u = (k + 0.5f) / 5f, lick = u * r * 0.9f, px = DjinnAct.sin(flick + u * 3.2f) * lick, py = DjinnAct.cos(flick * 0.8f + u * 3.4f) * lick;
            bm.set(f1.x, f1.y, f1.z, 0f, f0.x, f0.y, f0.z, 0f, f2.x, f2.y, f2.z, 0f, x + f0.x * len * u + f1.x * px + f2.x * py, y + f0.y * len * u + f1.y * px + f2.y * py, z + f0.z * len * u + f1.z * px + f2.z * py, 1f);
            bm.rotateY(r * 7f + k * 0.12f);
            block(FIRE[k], alpha, bm, r * FLAME[k], len * 0.115f, r * FLAME[k]);
        }
    }

    /** The next slice of a round root or stem, shaded from above; as light, a plain glow of that colour. */
    void tube(Vector3f mid, Vector3f dir, float r, int sides, int rgb, float alpha) {
        f0.set(dir).normalize();
        if (rows == 0) f3.set(Math.abs(f0.y) < 0.9f ? 0f : 1f, Math.abs(f0.y) < 0.9f ? 1f : 0f, 0f);
        f3.fma(-f3.dot(f0), f0);
        if (f3.lengthSquared() < 1e-5f) f3.set(f0.y, f0.z, f0.x).fma(-(f0.y * f0.x + f0.z * f0.y + f0.x * f0.z), f0);
        f3.normalize();
        f0.cross(f3, f2);
        for (int i = 0; i <= sides; i++) {
            float th = (i % sides) * 6.2832f / sides, cs = DjinnAct.cos(th), sn = DjinnAct.sin(th), nx = f3.x * cs + f2.x * sn, ny = f3.y * cs + f2.y * sn, nz = f3.z * cs + f2.z * sn;
            dot(mid.x + nx * r, mid.y + ny * r, mid.z + nz * r, light ? rgb : mix(0, rgb, 0.72f - 0.28f * ny + 0.1f * nx), alpha);
        }
        endRow();
    }

    /** The next slice of a band of wind or light: bright along its middle, nothing at both edges. (ax, ay, az) reaches from the middle to an edge. */
    void band(float x, float y, float z, float ax, float ay, float az, int rgb, float alpha) {
        dot(x - ax, y - ay, z - az, rgb, 0f);
        dot(x, y, z, rgb, light ? alpha * 0.8f : alpha * 0.7f);
        dot(x + ax, y + ay, z + az, rgb, 0f);
        endRow();
    }

    // ================================================================ drawn: clouds, strokes and circles out of the picture
    /** Cells: 0 to 3 billows of cloud, TONGUE a flame, SLASH a crescent whose sharp edge is up, SPRAY and the one after it foam and drops. */
    static final int TONGUE = 4, SLASH = 5, SPRAY = 6;
    private final Vector3f s0 = new Vector3f(), s1 = new Vector3f(), t0 = new Vector3f(), t1 = new Vector3f();
    private boolean laid;
    private float laidU, laidA;
    private int laidRgb;

    private void put(Vector3f p, int rgb, float k, float tu, float tv) {
        k = Math.max(0f, Math.min(1f, k));
        float m = light ? k : 1f;
        put(p.x, p.y, p.z, (rgb >> 16 & 255) * m, (rgb >> 8 & 255) * m, (rgb & 255) * m, light ? 255f : 255f * k, tu, tv);
    }

    /** A billow that always faces the camera, r to each side, leaning by {@code turn} radians (they are lit from above, so lean little). One quad. */
    void puff(int cell, boolean glow, int rgb, float alpha, float x, float y, float z, float r, float turn) { puff(cell, glow, rgb, alpha, x, y, z, r, r, turn); }

    private void puff(int cell, boolean glow, int rgb, float alpha, float x, float y, float z, float r, float high, float turn) {
        if (skip(glow, alpha) || Math.abs(r) <= 0.05f) return;
        pose.pose().transformPosition(x, y, z, c0);
        n.set(c0).negate().normalize();
        u.set(0f, 1f, 0f);
        if (Math.abs(n.y) > 0.95f) u.set(1f, 0f, 0f);
        u.cross(n).normalize();
        n.cross(u, v);
        float cs = DjinnAct.cos(turn) * scale, sn = DjinnAct.sin(turn) * scale;
        t0.set(u).mul(cs).fma(sn, v).mul(r);
        t1.set(v).mul(cs).fma(-sn, u).mul(high);
        cell(cell, rgb, alpha);
    }

    /** A drawn flame that stands at x, y, z: gold at its foot and red at its tips, a bright heart and its light on top. One quad solid, two of light: solid ones in one another would cut each other. */
    void tongue(float x, float y, float z, float r, float high, float flick, float alpha) {
        for (int k = 0; k < 3; k++) {
            float h = high * (k == 0 ? 1f : k == 1 ? 0.62f : 1.1f) * (1f + 0.12f * DjinnAct.sin(flick * 1.3f + k)), w = r * (k == 0 ? 1f : k == 1 ? 0.7f : 1.2f) * (((int) (flick * 0.5f) + k & 1) == 0 ? 1f : -1f);
            foot = k == 0 ? 0xFFD24A : k == 1 ? 0xFFE9A0 : ORANGE;
            puff(TONGUE, k > 0, k == 0 ? RED : k == 1 ? ORANGE : RED, alpha * (k == 0 ? 0.96f : k == 1 ? 0.75f : 0.4f), x, y - h * 0.5f, z, w, h * 0.5f, 0.1f * DjinnAct.sin(flick + k * 1.7f));
        }
        foot = -1;
    }

    /** A cell laid out in the space of {@code m}: hx to each side along x, hy along z, its top towards -z. One quad. */
    void flat(int cell, boolean glow, int rgb, float alpha, Matrix4f m, float hx, float hy) {
        if (skip(glow, alpha)) return;
        pose.pose().mul(m, tm);
        tm.getTranslation(c0);
        tm.transformDirection(hx, 0f, 0f, t0);
        tm.transformDirection(0f, 0f, -hy, t1);
        cell(cell, rgb, alpha);
    }

    private int foot = -1;                                                     // the colour of a cell's lower edge, -1: the same as above

    private void cell(int cell, int rgb, float alpha) {
        int low = foot < 0 ? rgb : foot;
        float u0, v0, size = 0.25f;
        if (cell >= STAR) { u0 = (cell - STAR) * 0.5f; v0 = 0f; size = 0.5f; }
        else if (cell >= SPRAY) { u0 = 0.625f + (cell - SPRAY) * 0.125f; v0 = 0.875f; size = 0.125f; }
        else { u0 = (cell & 3) * 0.25f; v0 = cell < 4 ? 0.5f : 0.75f; }
        put(s0.set(c0).sub(t0).add(t1), rgb, alpha, u0, v0);
        put(s0.set(c0).add(t0).add(t1), rgb, alpha, u0 + size, v0);
        put(s0.set(c0).add(t0).sub(t1), low, alpha, u0 + size, v0 + size);
        put(s0.set(c0).sub(t0).sub(t1), low, alpha, u0, v0 + size);
    }

    /** The next slice of a painted ribbon; (ax, ay, az) reaches from its middle to an edge, {@code along} 0 to 1 is how far down the stroke it is. {@code soft}: one plain soft line instead of brush strokes. */
    void stroke(boolean soft, float x, float y, float z, float ax, float ay, float az, int rgb, float alpha, float along) {
        pose.pose().transformPosition(x - ax, y - ay, z - az, t0);
        pose.pose().transformPosition(x + ax, y + ay, z + az, t1);
        float v0 = soft ? 0.8135f : 0.7505f, v1 = v0 + 0.0615f, q = 0.5005f + 0.499f * along;
        if (laid && Math.max(alpha, laidA) > 0.02f) {
            put(s0, laidRgb, laidA, laidU, v0); put(t0, rgb, alpha, q, v0); put(t1, rgb, alpha, q, v1); put(s1, laidRgb, laidA, laidU, v1);
        }
        s0.set(t0); s1.set(t1);
        laid = true; laidU = q; laidA = alpha; laidRgb = rgb;
    }

    /** One stretch of lightning from a to b, w thick: white hot, in a wide glow. One quad solid, two of light. */
    void ray(int core, int glow, float alpha, Vector3f a, Vector3f b, float w) {
        if (alpha <= 0.02f) return;
        pose.pose().transformPosition(a, u);
        pose.pose().transformPosition(b, v);
        d.set(v).sub(u);
        float len = d.length();
        if (len < 1e-4f) return;
        d.div(len);
        n.set(u).add(v).mul(-0.5f).normalize();
        d.cross(n, e);
        if (e.lengthSquared() < 1e-4f) return;
        e.normalize();
        u.fma(-w * scale * 0.4f, d); v.fma(w * scale * 0.4f, d);              // a little overlap closes the bends
        for (int layer = light ? 1 : 0; layer < (light ? 3 : 1); layer++) {
            float wide = w * scale * (layer == 0 ? 1.5f : layer == 1 ? 2.2f : 7f), k = alpha * (layer == 2 ? 0.45f : 1f);
            int rgb = layer == 2 ? glow : core;
            put(s0.set(u).fma(-wide, e), rgb, k, 0.6f, 0.8135f); put(s0.set(v).fma(-wide, e), rgb, k, 0.9f, 0.8135f);
            put(s0.set(v).fma(wide, e), rgb, k, 0.9f, 0.875f); put(s0.set(u).fma(wide, e), rgb, k, 0.6f, 0.875f);
        }
    }

    /** A soft ring lying flat at height y round (x, z), w wide. */
    void hoop(int rgb, float alpha, float x, float y, float z, float r, float w, int sides) {
        if (alpha <= 0.02f) return;
        sides = Math.min(48, count(sides));
        cut();
        for (int i = 0; i <= sides; i++) {
            float th = (i % sides) * 6.2832f / sides, cs = DjinnAct.cos(th), sn = DjinnAct.sin(th);
            stroke(true, x + cs * r, y, z + sn * r, cs * w, 0f, sn * w, rgb, light ? alpha * 0.6f : alpha * 0.9f, 0.5f);
        }
        cut();
    }

    /** A ring of sound: standing bars, high and low like the picture of a voice. */
    void voice(int rgb, float alpha, float x, float y, float z, float r, float high, int bars, float turn) {
        if (light || alpha <= 0.02f) return;
        bars = count(bars);
        float half = Math.min(2.4f / bars, 1.6f / r) * r, deep = Math.max(0.3f, half * 0.4f);
        for (int i = 0; i < bars; i++) {
            float th = turn + i * 6.2832f / bars;
            block(rgb, alpha, bm.translation(x + DjinnAct.cos(th) * r, y, z + DjinnAct.sin(th) * r).rotateY(-th), deep, high * loud(i), half);
        }
    }

    /** How high bar i of a voice stands, 0.3 to 1. */
    static float loud(int i) { return 0.3f + 0.7f * Math.abs(DjinnAct.sin(i * 1.7f) * DjinnAct.sin(i * 0.6f + 1f)); }

    /** A small bright square that always faces the camera: a spark, a seed. One quad. */
    void mote(float x, float y, float z, float r, int rgb, float alpha) {
        if (r <= 0.01f || alpha <= 0.02f) return;
        pose.pose().transformPosition(x, y, z, c0);
        n.set(c0).negate().normalize();
        u.set(0f, 1f, 0f);
        if (Math.abs(n.y) > 0.9f) u.set(1f, 0f, 0f);
        u.cross(n).normalize();
        n.cross(u, v);
        float q = r * scale * (light ? 2.2f : 1f), k = Math.min(1f, alpha) * (light ? 0.45f : 1f), m = light ? k : 1f, a = light ? 255f : 255f * k;
        float cr = (rgb >> 16 & 255) * m, cg = (rgb >> 8 & 255) * m, cb = (rgb & 255) * m;
        put(c0.x + u.x * q, c0.y + u.y * q, c0.z + u.z * q, cr, cg, cb, a);
        put(c0.x + v.x * q, c0.y + v.y * q, c0.z + v.z * q, cr, cg, cb, a);
        put(c0.x - u.x * q, c0.y - u.y * q, c0.z - u.z * q, cr, cg, cb, a);
        put(c0.x - v.x * q, c0.y - v.y * q, c0.z - v.z * q, cr, cg, cb, a);
    }

    /** A leaf or a petal in the space of {@code m}: from its stalk at 0 to its tip at -h, folded a little along its middle. One quad, solid only. */
    void leaf(Matrix4f m, float half, float h, int rgb, float alpha) {
        if (light || alpha <= 0.02f) return;
        int dark = mix(0, rgb, 0.72f);
        cut();
        for (int i = 0; i < 4; i++) {
            m.transformPosition(i == 1 ? half : i == 3 ? -half : 0f, i == 0 ? 0f : i == 2 ? -h : -h * 0.55f, i == 1 || i == 3 ? -half * 0.5f : 0f, e);
            pose.pose().transformPosition(e.x, e.y, e.z, w);
            int q = i == 0 || i == 3 ? dark : rgb;
            put(w.x, w.y, w.z, q >> 16 & 255, q >> 8 & 255, q & 255, 255f * Math.min(1f, alpha));
        }
    }

    /** For the tests: the same shapes into any buffer, without the game's render types. */
    static DjinnSolid measure(PoseStack pose, VertexConsumer into, boolean light) {
        ONE.light = light;
        ONE.clear = 0f;
        ONE.dark = -1;
        ONE.pose = pose.last();
        ONE.scale = ONE.pose.pose().transformDirection(1f, 0f, 0f, ONE.d).length();
        ONE.detail = 1f;
        ONE.rows = 0;
        ONE.out = into;
        return ONE;
    }

    // ================================================================ blocks
    private final Matrix4f bm = new Matrix4f(), tm = new Matrix4f();
    private final Vector3f mid = new Vector3f();
    private final Vector3f[] axes = {new Vector3f(), new Vector3f(), new Vector3f()};

    /** A block round the origin of {@code m}, hx, hy, hz to each side, lit from above like every block here. Solid only; the sides nobody can see are left out, so it costs three quads at most. */
    void block(int rgb, float alpha, Matrix4f m, float hx, float hy, float hz) {
        if (light || alpha <= 0.02f || hx <= 0.005f || hy <= 0.005f || hz <= 0.005f) return;
        pose.pose().mul(m, tm);
        tm.getTranslation(mid);
        tm.transformDirection(hx, 0f, 0f, axes[0]);
        tm.transformDirection(0f, hy, 0f, axes[1]);
        tm.transformDirection(0f, 0f, hz, axes[2]);
        float a = 255f * Math.min(1f, alpha);
        for (int i = 0; i < 3; i++) {
            Vector3f p = axes[i], q = axes[(i + 1) % 3], s = axes[(i + 2) % 3];
            float on = p.dot(mid), size = p.lengthSquared(), k = on + size < 0f ? 1f : on - size > 0f ? -1f : 0f;
            if (k == 0f || size < 1e-10f) continue;
            float inv = k / (float) Math.sqrt(size), up = p.y * inv, shade = 0.9f + 0.1f * up - 0.1f * Math.abs(p.x * inv), r = (rgb >> 16 & 255) * shade, g = (rgb >> 8 & 255) * shade, b = (rgb & 255) * shade;
            for (int n = 0; n < 4; n++) {
                float u = n == 0 || n == 3 ? -1f : 1f, v = n < 2 ? -1f : 1f;
                put(mid.x + p.x * k + q.x * u + s.x * v, mid.y + p.y * k + q.y * u + s.y * v, mid.z + p.z * k + q.z * u + s.z * v, r, g, b, a);
            }
        }
    }

    /** A block that reaches from a to b, w thick to one side and h to the other. */
    void link(int rgb, float alpha, Vector3f a, Vector3f b, float w, float h) {
        if (light) return;
        f0.set(b).sub(a);
        float len = f0.length();
        if (len < 0.01f) return;
        f0.div(len);
        f1.set(Math.abs(f0.y) < 0.9f ? 0f : 1f, Math.abs(f0.y) < 0.9f ? 1f : 0f, 0f).cross(f0).normalize();
        f0.cross(f1, f2);
        block(rgb, alpha, bm.set(f1.x, f1.y, f1.z, 0f, f0.x, f0.y, f0.z, 0f, f2.x, f2.y, f2.z, 0f, (a.x + b.x) / 2f, (a.y + b.y) / 2f, (a.z + b.z) / 2f, 1f), w, len / 2f, h);
    }

    private static final int STAR = 8, RUNES = 9;

    /** Solomon's seal under a great magic: the mod's own drawn circles, the eight-point star turning inside the ring of runes. {@code grow} 0 to 1 lays it out from the middle. Six quads. */
    void seal(int rgb, int pale, float alpha, float r, float turn, float grow) {
        if (alpha <= 0.02f || grow <= 0.02f) return;
        r *= grow;
        float k = light ? 0.75f : 0.9f;
        flat(RUNES, light, rgb, alpha * k, bm.translation(0f, 23.5f, 0f).rotateY(turn * 1.5f), r, r);
        flat(STAR, light, pale, alpha * k, bm.translation(0f, 23.3f, 0f).rotateY(-turn), r * 0.8f, r * 0.8f);
        flat(STAR, light, rgb, alpha * k * 0.6f, bm.translation(0f, 23.1f, 0f).rotateY(turn * 3f), r * 0.34f, r * 0.34f);
    }

    private void emit(int rgb, float alpha, int first) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255, a = (int) (255 * Math.min(1f, alpha));
        for (int side = first; side < 6; side++) {
            int[] f = FACES[side];
            int p = f[0] * 3, q = f[1] * 3, s = f[3] * 3;
            d.set(c[q] - c[p], c[q + 1] - c[p + 1], c[q + 2] - c[p + 2]);
            e.set(c[s] - c[p], c[s + 1] - c[p + 1], c[s + 2] - c[p + 2]);
            e.cross(d, n);
            if (n.lengthSquared() < 1e-9f) continue;
            if ((rgb >> 8 & 255) > 0xB0) n.set(0f, 1f, 0f);                      // lightning and foam shine: lit from above on every side, or the game shades them grey like stone
            else pose.normal().transform(n).normalize();
            for (int i : f) {
                pose.pose().transformPosition(c[i * 3], c[i * 3 + 1], c[i * 3 + 2], e);
                float k = clear > 0f ? seen(e.x, e.y, e.z) : 1f, l = light ? k : 1f;
                colour(out.addVertex(e.x, e.y, e.z), r * l, g * l, b * l, light ? a : a * k).setUv(PLAIN_U, PLAIN_V).setOverlay(OverlayTexture.NO_OVERLAY).setLight(DjinnDraw.FULL).setNormal(n.x, n.y, n.z);
            }
        }
    }
}
