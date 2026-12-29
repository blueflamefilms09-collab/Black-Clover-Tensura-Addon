package com.newuniverse.nusmp.vfx.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

import java.util.Arrays;

/**
 * The solid shapes of New Order: real balls, thick rings, ribbons of writing and boxes, all through ONE texture and sorted far to near before they are drawn, because the effect buffer has no depth of its own.
 * Every face has a lit and a dark side; closed shapes drop the faces that look away. One shared scratch mesh, so a frame allocates only a few vectors. Camera at the origin. Client render thread only; no Minecraft
 * client class is named, so the tests can run it.
 */
public final class OrderMesh {
    /** Rows of the sheet: one ribbon of writing per rule (row = the rule's ordinal), and the last row is plain white. */
    public static final ResourceLocation SHEET = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/vfx/neworder/orders.png");
    public static final int ROWS = 32, WHITE_ROW = 31, MAX_QUADS = 400;

    private static final Vector3f SUN = new Vector3f(0.35f, 0.85f, 0.40f).normalize();
    private static final float ROW_INSET = 1f / 64f / ROWS;

    private final float[] pos = new float[MAX_QUADS * 12], uv = new float[MAX_QUADS * 4];
    private final int[] near = new int[MAX_QUADS], far = new int[MAX_QUADS];
    private final long[] order = new long[MAX_QUADS];
    private final Vector3f p0 = new Vector3f(), p1 = new Vector3f(), p2 = new Vector3f(), p3 = new Vector3f();
    private int count;
    private final float[] ahead = new float[MAX_QUADS];
    private float fade = 1f, before = 1f;

    public OrderMesh begin(float fade) { count = 0; before = 1f; noRings = false; bright = false; this.fade = Mth.clamp(fade, 0f, 1f); return this; }

    public int quads() { return count; }
    private boolean noRings;
    /** Leaves out every ring of this effect that goes round a body; small ones (a sword's collar) stay. */
    public void noRings(boolean on) { noRings = on; }

    private boolean bright;
    /** What follows shines by itself: no dark side (eyes, fangs of light). */
    public void bright(boolean on) { bright = on; }

    /** What follows is drawn as if it stood this much nearer (0.8) than it does: a ripple on its water, the writing on its dome. 1 = where it is. */
    public void before(float share) { before = share; }

    /** Draws far to near. A shape too many is left out at the add, never half drawn over the limit. */
    public void draw(VfxVertexBuffer buf) {
        for (int i = 0; i < count; i++) {
            int k = i * 12;
            float x = pos[k] + pos[k + 6], y = pos[k + 1] + pos[k + 7], z = pos[k + 2] + pos[k + 8];
            order[i] = ((long) Float.floatToIntBits((x * x + y * y + z * z) * ahead[i]) << 32) | i;
        }
        Arrays.sort(order, 0, count);
        for (int n = count - 1; n >= 0; n--) {
            int i = (int) order[n], k = i * 12, t = i * 4;
            p0.set(pos[k], pos[k + 1], pos[k + 2]);
            p1.set(pos[k + 3], pos[k + 4], pos[k + 5]);
            p2.set(pos[k + 6], pos[k + 7], pos[k + 8]);
            p3.set(pos[k + 9], pos[k + 10], pos[k + 11]);
            buf.quad(SHEET, VfxBlend.ALPHA, p0, p1, p2, p3, uv[t], uv[t + 1], uv[t + 2], uv[t + 3], near[i], far[i]);
        }
    }

    // ------------------------------------------------------------------ one face
    private void add(Vector3f a, Vector3f b, Vector3f c, Vector3f d, int row, float u0, float u1, int c0, int c1) {
        if (count >= MAX_QUADS || fade <= 0.01f) return;
        int k = count * 12, t = count * 4;
        pos[k] = a.x; pos[k + 1] = a.y; pos[k + 2] = a.z; pos[k + 3] = b.x; pos[k + 4] = b.y; pos[k + 5] = b.z;
        pos[k + 6] = c.x; pos[k + 7] = c.y; pos[k + 8] = c.z; pos[k + 9] = d.x; pos[k + 10] = d.y; pos[k + 11] = d.z;
        uv[t] = u0; uv[t + 1] = row / (float) ROWS + ROW_INSET; uv[t + 2] = u1; uv[t + 3] = (row + 1) / (float) ROWS - ROW_INSET;
        ahead[count] = before * before;
        near[count] = c0; far[count] = c1;
        count++;
    }

    private void solid(Vector3f a, Vector3f b, Vector3f c, Vector3f d, int c0, int c1) { add(a, b, c, d, WHITE_ROW, 0.25f, 0.5f, c0, c1); }

    private static float lit(float nx, float ny, float nz) { return Math.max(0f, nx * SUN.x + ny * SUN.y + nz * SUN.z); }

    private int tint(int argb, float shade, float alpha) {
        if (bright) shade = Math.max(shade, 0.92f);
        int a = Mth.clamp((int) ((argb >>> 24) * alpha * fade), 0, 255);
        return (a << 24) | (Mth.clamp((int) (((argb >> 16) & 255) * shade), 0, 255) << 16) | (Mth.clamp((int) (((argb >> 8) & 255) * shade), 0, 255) << 8) | Mth.clamp((int) ((argb & 255) * shade), 0, 255);
    }

    // ------------------------------------------------------------------ shapes
    /**
     * A round shell: the part of a real sphere the camera can see, clear in the middle and bright at the rim, darker on the side away from the sun. The rings run round the line of sight, so its outline is a true
     * circle from every side. With the camera inside, nothing is drawn (the writing rings still show the edge).
     */
    public void ball(Vector3f c, float r, int argb, float middle, float rim, int rings, int segs) {
        float d = c.length();
        if (r <= 0.01f || d <= r * 1.02f) return;
        Vector3f n = new Vector3f(c).negate().div(d), x = side(n), y = new Vector3f(n).cross(x);
        float edge = (float) Math.sqrt(1f - r * r / (d * d));              // sine of the angle to the outline
        for (int i = 0; i < rings; i++) {
            float t0 = i / (float) rings, t1 = (i + 1) / (float) rings;
            float a0 = (float) Math.asin(edge * Mth.sin(t0 * Mth.HALF_PI)), a1 = (float) Math.asin(edge * Math.min(1f, Mth.sin(t1 * Mth.HALF_PI)));
            for (int s = 0; s < segs; s++) {
                float b0 = Mth.TWO_PI * s / segs, b1 = Mth.TWO_PI * (s + 1) / segs, bm = (b0 + b1) * 0.5f;
                solid(shell(c, n, x, y, r, a0, b0), shell(c, n, x, y, r, a0, b1), shell(c, n, x, y, r, a1, b1), shell(c, n, x, y, r, a1, b0),
                        shellTint(argb, n, x, y, a0, bm, middle + (rim - middle) * t0 * t0 * t0), shellTint(argb, n, x, y, a1, bm, middle + (rim - middle) * t1 * t1 * t1));
            }
        }
    }

    private static Vector3f shell(Vector3f c, Vector3f n, Vector3f x, Vector3f y, float r, float a, float b) {
        float ca = Mth.cos(a) * r, sa = Mth.sin(a) * r, cb = Mth.cos(b) * sa, sb = Mth.sin(b) * sa;
        return new Vector3f(c.x + n.x * ca + x.x * cb + y.x * sb, c.y + n.y * ca + x.y * cb + y.y * sb, c.z + n.z * ca + x.z * cb + y.z * sb);
    }

    private int shellTint(int argb, Vector3f n, Vector3f x, Vector3f y, float a, float b, float alpha) {
        float ca = Mth.cos(a), sa = Mth.sin(a), cb = Mth.cos(b) * sa, sb = Mth.sin(b) * sa;
        float l = lit(n.x * ca + x.x * cb + y.x * sb, n.y * ca + x.y * cb + y.y * sb, n.z * ca + x.z * cb + y.z * sb);
        float shine = l > 0.9f ? (l - 0.9f) * 5f : 0f;                      // the small highlight that makes it read as a ball
        return tint(VfxVertexBuffer.whiten(argb, Math.min(0.9f, shine)), 0.5f + 0.5f * l, Math.min(1f, alpha + shine));
    }

    /** A standing ribbon of writing round an axis: navy with the writing in the colour of its rule (both are in the sheet; only the strength of {@code argb} counts). Read from the outside and the inside; the far half is darker. */
    public void ribbon(int row, Vector3f c, Vector3f axis, float r, float half, float turn, int argb, int segs) {
        if (noRings && r > 0.3f) return;
        if (r <= 0.01f) return;
        Vector3f n = new Vector3f(axis).normalize(), x = side(n), y = new Vector3f(n).cross(x);
        float wraps = Math.max(1, Math.round(Mth.TWO_PI * r / (half * 2f * 16f)));
        boolean within = new Vector3f(n).mul(n.dot(c)).sub(c).lengthSquared() < r * r;      // you stand inside this ring: all of it is its bright side
        for (int i = 0; i < segs; i++) {
            float a0 = Mth.TWO_PI * i / segs + turn, a1 = Mth.TWO_PI * (i + 1) / segs + turn;
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            Vector3f o0 = new Vector3f(x).mul(c0).add(y.x * s0, y.y * s0, y.z * s0), o1 = new Vector3f(x).mul(c1).add(y.x * s1, y.y * s1, y.z * s1);
            Vector3f m0 = new Vector3f(o0).mul(r).add(c), m1 = new Vector3f(o1).mul(r).add(c);
            boolean inside = m0.dot(o0) > 0f;
            float u0 = wraps * i / segs, u1 = wraps * (i + 1) / segs;
            if (inside) { u0 = -u0; u1 = -u1; }                           // so the words are not mirrored on the far side
            int col = tint(argb | 0xFFFFFF, (inside ? within ? 0.95f : 0.5f : 0.8f) + 0.3f * lit(o0.x, o0.y, o0.z), inside && !within ? 0.75f : 1f);
            add(lift(m0, n, -half), lift(m1, n, -half), lift(m1, n, half), lift(m0, n, half), row, u0, u1, col, col);
        }
    }

    /** A thick closed ring (a torus with a square body): four sides, the ones that look away are dropped. */
    public void ring(Vector3f c, Vector3f axis, float r, float thick, int argb, int segs) { ring(c, axis, r, thick, argb, segs, false); }

    /** {@code arch}: only the half above the middle (a dome's arch; the rest would lie under the ground). */
    public void ring(Vector3f c, Vector3f axis, float r, float thick, int argb, int segs, boolean arch) {
        if (noRings && r > 0.3f) return;
        if (r <= 0.01f || thick <= 0.001f) return;
        Vector3f n = new Vector3f(axis).normalize(), x = side(n), y = new Vector3f(n).cross(x);
        for (int i = 0; i < segs; i++) {
            float a0 = Mth.TWO_PI * i / segs, a1 = Mth.TWO_PI * (i + 1) / segs, am = (a0 + a1) * 0.5f;
            Vector3f o0 = out(x, y, a0), o1 = out(x, y, a1), om = out(x, y, am);
            if (arch && om.y < -0.02f) continue;
            for (int s = 0; s < 4; s++) {
                float q0 = Mth.HALF_PI * s, q1 = q0 + Mth.HALF_PI, qm = q0 + Mth.HALF_PI * 0.5f;     // a diamond body: no side is ever flat to the ground
                Vector3f normal = new Vector3f(om).mul(Mth.cos(qm)).add(n.x * Mth.sin(qm), n.y * Mth.sin(qm), n.z * Mth.sin(qm));
                Vector3f a = tube(c, o0, n, r, thick, q0);
                if (normal.dot(a) >= 0f) continue;
                int col = tint(argb, 0.5f + 0.5f * lit(normal.x, normal.y, normal.z), 1f);
                solid(a, tube(c, o1, n, r, thick, q0), tube(c, o1, n, r, thick, q1), tube(c, o0, n, r, thick, q1), col, col);
            }
        }
    }

    private static Vector3f tube(Vector3f c, Vector3f o, Vector3f n, float r, float thick, float q) {
        float a = r + thick * Mth.cos(q), b = thick * Mth.sin(q);
        return new Vector3f(c.x + o.x * a + n.x * b, c.y + o.y * a + n.y * b, c.z + o.z * a + n.z * b);
    }

    /** A thick round slab: a top (or a bottom, seen from below) and a standing edge. */
    public void disc(Vector3f c, float r, float half, int argb, int segs) {
        if (r <= 0.01f) return;
        boolean above = c.y + half < 0f;
        float y = c.y + (above ? half : -half);
        int face = tint(argb, above ? 0.95f : 0.45f, 1f), n = segs & ~1;
        for (int i = 0; i < n; i++) {
            float a0 = Mth.TWO_PI * i / n, a1 = Mth.TWO_PI * (i + 1) / n, am = (a0 + a1) * 0.5f, nx = Mth.cos(am), nz = Mth.sin(am);
            Vector3f p = new Vector3f(c.x + Mth.cos(a0) * r, y, c.z + Mth.sin(a0) * r), q = new Vector3f(c.x + Mth.cos(a1) * r, y, c.z + Mth.sin(a1) * r);
            if ((i & 1) == 0 && Math.abs(c.y) > half) solid(new Vector3f(c.x, y, c.z), p, q, new Vector3f(c.x + Mth.cos(a1 + a1 - a0) * r, y, c.z + Mth.sin(a1 + a1 - a0) * r), face, face);
            if (nx * (c.x + nx * r) + nz * (c.z + nz * r) >= 0f) continue;
            int col = tint(argb, 0.45f + 0.5f * lit(nx, 0, nz), 1f);
            solid(new Vector3f(p.x, c.y - half, p.z), new Vector3f(q.x, c.y - half, q.z), new Vector3f(q.x, c.y + half, q.z), new Vector3f(p.x, c.y + half, p.z), col, col);
        }
    }

    /** A great dome of glass panels that is seen from the inside too, every second panel brighter; {@code whole} = the lower half as well. Strong at the ground, thin overhead, a band of light runs up it ({@code sweep} 0..1). */
    public void dome(Vector3f c, float r, int argb, float strength, float sweep, int rings, int segs, boolean whole) {
        if (r <= 0.01f) return;
        float from = whole ? -1.2f : 0f, step = (1.4f - from) / rings;
        for (int i = 0; i < rings; i++) {
            float e0 = from + step * i, e1 = e0 + step, y0 = c.y + Mth.sin(e0) * r, y1 = c.y + Mth.sin(e1) * r, r0 = Mth.cos(e0) * r, r1 = Mth.cos(e1) * r, u = (i + 0.5f) / rings;
            float light = strength * (1f - 0.6f * u) + 0.22f * Math.max(0f, 1f - Math.abs(u - sweep) * rings * 0.8f);
            for (int s = 0; s < segs; s++) {
                float a0 = Mth.TWO_PI * s / segs, a1 = Mth.TWO_PI * (s + 1) / segs, ca = Mth.cos(a0), sa = Mth.sin(a0), cb = Mth.cos(a1), sb = Mth.sin(a1);
                int col = tint(((s + i) & 1) == 0 ? VfxVertexBuffer.whiten(argb, 0.25f) : argb, 1f, light * (((s + i) & 1) == 0 ? 1.25f : 0.75f));
                solid(new Vector3f(c.x + ca * r0, y0, c.z + sa * r0), new Vector3f(c.x + cb * r0, y0, c.z + sb * r0), new Vector3f(c.x + cb * r1, y1, c.z + sb * r1), new Vector3f(c.x + ca * r1, y1, c.z + sa * r1), col, col);
            }
        }
    }

    /** A puddle: a thick sheet with an uneven edge that moves like water. */
    public void puddle(Vector3f c, float r, float half, float phase, int argb, int segs) {
        if (r <= 0.01f) return;
        int n = segs & ~1, face = tint(argb, 0.95f, 1f);
        for (int i = 0; i < n; i++) {
            Vector3f p = shore(c, r, phase, i, n), q = shore(c, r, phase, i + 1, n);
            if ((i & 1) == 0) solid(new Vector3f(c.x, c.y + half, c.z), p, q, shore(c, r, phase, i + 2, n), face, face);
            float am = Mth.TWO_PI * (i + 0.5f) / n, nx = Mth.cos(am), nz = Mth.sin(am);
            if (nx * (c.x + nx * r) + nz * (c.z + nz * r) >= 0f) continue;
            int col = tint(argb, 0.55f + 0.45f * lit(nx, 0, nz), 1.3f);
            solid(new Vector3f(p.x, c.y - half, p.z), new Vector3f(q.x, c.y - half, q.z), q, p, col, col);
        }
    }

    private static Vector3f shore(Vector3f c, float r, float phase, int i, int n) {
        float a = Mth.TWO_PI * (i % n) / n, d = r * (0.86f + 0.09f * Mth.sin(3f * a + 1.3f) + 0.05f * Mth.sin(5f * a - phase) + 0.03f * Mth.sin(2f * a + phase * 1.7f));
        return new Vector3f(c.x + Mth.cos(a) * d, c.y + 0.05f, c.z + Mth.sin(a) * d);
    }

    /** A box: centre, three directions (their length = half the size along them). */
    public void box(Vector3f c, Vector3f ax, Vector3f ay, Vector3f az, int argb) {
        side(c, ax, ay, az, argb); side(c, ay, az, ax, argb); side(c, az, ax, ay, argb);
    }

    /** The one of the two faces across {@code n} that looks at the camera. */
    private void side(Vector3f c, Vector3f n, Vector3f u, Vector3f v, int argb) {
        float s = Math.signum(-(n.x * c.x + n.y * c.y + n.z * c.z)), len = n.length();
        if (s == 0f || len < 1e-5f) return;
        Vector3f m = new Vector3f(n).mul(s).add(c);
        if (m.x * n.x * s + m.y * n.y * s + m.z * n.z * s >= 0f) return;     // the camera is inside the slab: neither face is seen from outside
        int col = tint(argb, 0.46f + 0.54f * lit(n.x * s / len, n.y * s / len, n.z * s / len), 1f);
        solid(new Vector3f(m).sub(u).sub(v), new Vector3f(m).add(u).sub(v), new Vector3f(m).add(u).add(v), new Vector3f(m).sub(u).add(v), col, col);
    }

    /** A small upright cube (a spark, a stone). */
    public void cube(Vector3f c, float half, int argb) { box(c, new Vector3f(half, 0, 0), new Vector3f(0, half, 0), new Vector3f(0, 0, half), argb); }

    /** A bar from a to b, {@code half} thick. */
    public void bar(Vector3f a, Vector3f b, float half, int argb) {
        Vector3f d = new Vector3f(b).sub(a).mul(0.5f);
        if (d.lengthSquared() < 1e-6f) return;
        Vector3f x = side(new Vector3f(d).normalize()), y = new Vector3f(d).normalize().cross(x);
        box(new Vector3f(a).add(b).mul(0.5f), d, x.mul(half), y.mul(half), argb);
    }

    /** One free face with the light on it, left out when it looks away from the camera ({@code within} = a point inside the solid, so the winding does not matter). */
    public void face(Vector3f a, Vector3f b, Vector3f c, Vector3f d, Vector3f within, int argb, boolean outline) {
        Vector3f n = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a)), m = new Vector3f(a).add(b).add(c).add(d).mul(0.25f);
        if (n.lengthSquared() < 1e-12f) return;
        n.normalize();
        if (n.dot(new Vector3f(m).sub(within)) < 0f) n.negate();
        if (n.dot(m) >= 0f != outline) return;
        int col = tint(argb, outline ? 1f : 0.46f + 0.54f * lit(n.x, n.y, n.z), 1f);
        solid(a, b, c, d, col, col);
    }

    /** The glowing edge of a box: only the faces that look AWAY, a little larger and unlit, so they stand out round the solid box drawn over them. */
    public void rim(Vector3f c, Vector3f ax, Vector3f ay, Vector3f az, float grow, int argb) {
        Vector3f x = longer(ax, grow), y = longer(ay, grow), z = longer(az, grow);
        away(c, x, y, z, argb); away(c, y, z, x, argb); away(c, z, x, y, argb);
    }

    private static Vector3f longer(Vector3f v, float by) { float l = v.length(); return l < 1e-5f ? new Vector3f(v) : new Vector3f(v).mul((l + by) / l); }

    private void away(Vector3f c, Vector3f n, Vector3f u, Vector3f v, int argb) {
        Vector3f m = new Vector3f(n).mul(n.dot(c) < 0f ? -1f : 1f).add(c);
        int col = tint(argb, 1f, 1f);
        solid(new Vector3f(m).sub(u).sub(v), new Vector3f(m).add(u).sub(v), new Vector3f(m).add(u).add(v), new Vector3f(m).sub(u).add(v), col, col);
    }

    /** A bar with a glowing edge: black lightning. */
    public void rimmedBar(Vector3f a, Vector3f b, float half, float grow, int argb, int rimArgb) {
        Vector3f d = new Vector3f(b).sub(a).mul(0.5f);
        if (d.lengthSquared() < 1e-6f || half <= 0.001f) return;
        Vector3f way = new Vector3f(d).normalize(), x = side(way), y = new Vector3f(way).cross(x), c = new Vector3f(a).add(b).mul(0.5f);
        d.add(way.mul(half * 0.7f));                                         // the pieces of a bent bolt run into each other, so no corner is open
        x.mul(half); y.mul(half);
        rim(c, d, x, y, grow, rimArgb);
        box(c, d, x, y, argb);
    }

    // ------------------------------------------------------------------ helpers
    private static Vector3f out(Vector3f x, Vector3f y, float a) { float c = Mth.cos(a), s = Mth.sin(a); return new Vector3f(x.x * c + y.x * s, x.y * c + y.y * s, x.z * c + y.z * s); }
    private static Vector3f lift(Vector3f p, Vector3f n, float d) { return new Vector3f(p.x + n.x * d, p.y + n.y * d, p.z + n.z * d); }
    /** Any unit vector square to the unit vector n. */
    private static Vector3f side(Vector3f n) { return (Math.abs(n.y) > 0.95f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).cross(n).normalize(); }
}
