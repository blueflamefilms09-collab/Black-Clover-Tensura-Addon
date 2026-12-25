package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.vfx.MixParts;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/**
 * The 3D look of a wizard's own spells and of every mixed magic (visual.solidMixes; the flat look before is BornMagicLayer). Built from {@link MixParts}: the more solid of the two magics gives the big body and the
 * motion, the other one grows on it as small bodies and gives the light and the pieces that fly off. 32 bodies, 17 surfaces and 11 motions, so every pair has its own look and both parents can be told from the shapes.
 * Same rules as BriarBloomLayer: solid things are opaque, have depth and hard pixels, never fade (they shrink); only light is flat. All faces come from one 128 x 128 grey texture tinted with the two colours.
 */
final class BornMagicSolid {
    private static final ResourceLocation SOLID = VfxTextures.byName("mix_solid"), LIGHTS = VfxTextures.byName("briar_lights_px"), RUNES = VfxTextures.byName("briar_runes_px"), GLOW = VfxTextures.GLOW;
    private static final int FLASH = 0, SLASH = 1, RING = 2, WHITE = 0xFFFFFFFF, EYE = 17, IRIS = 18, LIT = 19, EDGE = 20;
    /** faces of one effect; pieces get simpler near it and stop at it */
    static final int MAX_QUADS = 1200;
    private static final Vector3f UP = new Vector3f(0, 1, 0);

    private interface Path { Vector3f at(float t); }

    private VfxRenderContext ctx;
    private VfxVertexBuffer buf;
    private long seed;
    private float age, D;
    private int used;
    /** the frame the pieces are built in: foot o, across x and y, along z; s = size */
    private final Vector3f o = new Vector3f(), X = new Vector3f(), Y = new Vector3f(), Z = new Vector3f();
    private float s;
    private int tile, col, dark;
    private MixParts.Magic lead, follow;
    private int leadCol, followCol;

    static boolean can(VfxInstance inst) { return inst.shape.ordinal() >= VfxShape.MIX_BEAM.ordinal() && inst.shape.ordinal() <= VfxShape.MIX_RAIN.ordinal() && com.newuniverse.nusmp.vfx.SolidSpells.mixes() && MixParts.of(inst.seed, 0) != null; }

    // ---------------------------------------------------------------- small helpers
    private static float cl(float x) { return Mth.clamp(x, 0, 1); }
    private static float sm(float x) { x = cl(x); return x * x * (3 - 2 * x); }
    private static float back(float x) { return x <= 0 ? 0 : VfxAnim.easeOutBack(cl(x)); }
    private static float cub(float x) { return VfxAnim.easeOutCubic(cl(x)); }
    private float h(int k, int salt) { return ElementFx.hash(seed, k, salt); }
    private static Vector3f v(Vector3f a) { return new Vector3f(a); }
    private static Vector3f v(float x, float y, float z) { return new Vector3f(x, y, z); }
    private static Vector3f mix(Vector3f a, Vector3f b, float t) { return new Vector3f(a).lerp(b, t); }
    private static int al(int c, float k) { return VfxVertexBuffer.withAlpha(c, cl(k)); }
    private static Vector3f side(Vector3f t) { return v(t).cross(Math.abs(t.y) > .9f * t.length() ? v(1, 0, 0) : UP).normalize(); }

    private void paint(int tile, int col) { this.tile = tile; this.col = col; dark = VfxVertexBuffer.lerpColor(col, 0xFF100A24, .62f); }

    /** stands the frame at a foot, looking along an axis */
    private void frame(Vector3f foot, Vector3f axis, float size, float roll) {
        o.set(foot); Z.set(axis).normalize(); Vector3f a = side(Z), b = v(Z).cross(a); float c = Mth.cos(roll), n = Mth.sin(roll);
        X.set(a).mul(c).fma(n, b); Y.set(b).mul(c).fma(-n, a); s = size;
    }
    private Vector3f P(float x, float y, float z) { return v(o).fma(x * s, X).fma(y * s, Y).fma(z * s, Z); }

    // ---------------------------------------------------------------- solid pieces
    /** One face, lit by its own direction. in = a point inside: faces that look away are skipped; null = seen from both sides. */
    private void quad(Vector3f a, Vector3f b, Vector3f c, Vector3f d, Vector3f in, float shade) {
        float ex = c.x - a.x, ey = c.y - a.y, ez = c.z - a.z, fx = d.x - b.x, fy = d.y - b.y, fz = d.z - b.z;
        float nx = ey * fz - ez * fy, ny = ez * fx - ex * fz, nz = ex * fy - ey * fx, l = Mth.sqrt(nx * nx + ny * ny + nz * nz); if (l < 1e-7f || used >= MAX_QUADS) return;
        float mx = (a.x + b.x + c.x + d.x) / 4, my = (a.y + b.y + c.y + d.y) / 4, mz = (a.z + b.z + c.z + d.z) / 4;
        float out = in == null ? -(nx * mx + ny * my + nz * mz) : nx * (mx - in.x) + ny * (my - in.y) + nz * (mz - in.z); if (out < 0) { nx = -nx; ny = -ny; nz = -nz; }
        if (in != null && nx * mx + ny * my + nz * mz > 0) return; used++;
        float sun = (nx * .38f + ny * .82f + nz * .42f) / l, k = shade * (.62f + .46f * sun);
        int c0 = tile == LIT ? VfxVertexBuffer.lerpColor(col, WHITE, .55f) : k < .8f ? VfxVertexBuffer.lerpColor(dark, col, Math.max(0, k / .8f)) : VfxVertexBuffer.lerpColor(col, WHITE, Math.min(.34f, (k - .8f) * .9f));
        float u = (tile % 8 + .02f) / 8, w = (tile / 8 + .02f) / 8, e = .96f / 8; buf.quad(SOLID, VfxBlend.SOLID, a, b, c, d, u, w, u + e, w + e, c0 | 0xFF000000, c0 | 0xFF000000);
    }

    /** a bar with n sides along a path; r0 r1 = its radius at both ends, flat = how much thinner it is one way (1 = round) */
    private void tube(Path f, int n, int sides, float r0, float r1, float flat, float shade) {
        Vector3f[] p = new Vector3f[n + 1], lo = null; for (int i = 0; i <= n; i++) p[i] = f.at((float) i / n);
        Vector3f r = null;
        for (int i = 0; i <= n; i++) {
            Vector3f t = v(p[Math.min(n, i + 1)]).sub(p[Math.max(0, i - 1)]); if (t.lengthSquared() < 1e-9f) t.set(Z); t.normalize();
            if (r == null) { r = v(X).fma(-X.dot(t), t); if (r.lengthSquared() < 1e-3f) r = side(t); else r.normalize(); } else { r.fma(-r.dot(t), t); if (r.lengthSquared() < 1e-6f) r = side(t); else r.normalize(); }
            Vector3f u = v(t).cross(r); float q = Mth.lerp((float) i / n, r0, r1) * s; Vector3f[] hi = new Vector3f[sides];
            for (int j = 0; j < sides; j++) { float a = (j + .5f) * Mth.TWO_PI / sides; hi[j] = v(p[i]).fma(Mth.cos(a) * q, r).fma(Mth.sin(a) * q * flat, u); }
            if (lo != null) for (int j = 0; j < sides; j++) { int k = (j + 1) % sides; quad(lo[j], lo[k], hi[k], hi[j], mix(p[i - 1], p[i], .5f), shade); }
            if ((i == 0 && r0 > .04f || i == n && r1 > .04f)) for (int j = 0; j + 2 < sides; j += 2) quad(hi[0], hi[j + 1], hi[j + 2], hi[Math.min(j + 3, sides - 1)], i == 0 ? p[1] : p[n - 1], shade);
            lo = hi;
        }
    }
    private void bar(Vector3f a, Vector3f b, float r0, float r1, int sides, float shade) { tube(t -> mix(a, b, t), 1, sides, r0, r1, 1, shade); }
    /** a hoop round c in the plane of a and b */
    private void hoop(Vector3f c, Vector3f a, Vector3f b, float ra, float rb, float thick, int n, float shade) { tube(t -> v(c).fma(Mth.cos(t * Mth.TWO_PI) * ra * s, a).fma(Mth.sin(t * Mth.TWO_PI) * rb * s, b), n, 4, thick, thick, 1, shade); }

    private void box(float cx, float cy, float cz, float hx, float hy, float hz, float turn, float tilt, float shade) {
        float c = Mth.cos(turn), n = Mth.sin(turn), ct = Mth.cos(tilt), st = Mth.sin(tilt); Vector3f[] q = new Vector3f[8];
        for (int i = 0; i < 8; i++) { float x = (i & 1) == 0 ? -hx : hx, y = (i & 2) == 0 ? -hy : hy, z = (i & 4) == 0 ? -hz : hz, y2 = y * ct - z * st, z2 = y * st + z * ct; q[i] = P(cx + x * c - y2 * n, cy + x * n + y2 * c, cz + z2); }
        Vector3f m = P(cx, cy, cz);
        quad(q[0], q[1], q[3], q[2], m, shade); quad(q[4], q[5], q[7], q[6], m, shade); quad(q[0], q[1], q[5], q[4], m, shade); quad(q[2], q[3], q[7], q[6], m, shade); quad(q[0], q[2], q[6], q[4], m, shade); quad(q[1], q[3], q[7], q[5], m, shade);
    }
    /** a box with cut corners: the round thing of this world */
    private void ball(float cx, float cy, float cz, float r, float turn, float shade) {
        float a = r * .5f, c = Mth.cos(turn), n = Mth.sin(turn); Vector3f m = P(cx, cy, cz);
        for (int ax = 0; ax < 3; ax++) for (int g = -1; g <= 1; g += 2) { quad(at(m, c, n, ax, g * r, -a, -a), at(m, c, n, ax, g * r, a, -a), at(m, c, n, ax, g * r, a, a), at(m, c, n, ax, g * r, -a, a), m, shade);
            for (int k = -1; k <= 1; k += 2) quad(at(m, c, n, ax, g * r, k * a, -a), at(m, c, n, ax, g * r, k * a, a), at(m, c, n, ax, g * a, k * r, a), at(m, c, n, ax, g * a, k * r, -a), m, shade); }
        for (int i = 0; i < 8; i++) { float x = (i & 1) == 0 ? -1 : 1, y = (i & 2) == 0 ? -1 : 1, z = (i & 4) == 0 ? -1 : 1; Vector3f p = at(m, c, n, 0, x * r, y * a, z * a); quad(p, at(m, c, n, 0, x * a, y * r, z * a), at(m, c, n, 0, x * a, y * a, z * r), p, m, shade); }
    }
    private Vector3f at(Vector3f m, float c, float n, int ax, float a, float b, float d) {
        float x = ax == 0 ? a : ax == 1 ? d : b, y = ax == 0 ? b : ax == 1 ? a : d, z = ax == 0 ? d : ax == 1 ? b : a; return v(m).fma((x * c - y * n) * s, X).fma((x * n + y * c) * s, Y).fma(z * s, Z);
    }
    /** a flat shape in the plane of X and Z with thickness: pairs of x, z round its edge; ridge = how far its middle is raised */
    private void plate(float thick, float ridge, float shade, float cx, float cz, float... e) {
        int n = e.length / 2; Vector3f m = P(cx, 0, cz);
        for (int g = -1; g <= 1; g += 2) { Vector3f top = P(cx, g * (thick + ridge), cz); for (int i = 0; i < n; i += 2) { int j = (i + 1) % n, k = (i + 2) % n; quad(top, P(e[i * 2], g * thick, e[i * 2 + 1]), P(e[j * 2], g * thick, e[j * 2 + 1]), P(e[k * 2], g * thick, e[k * 2 + 1]), m, shade); } }
        int t = tile; tile = t == LIT ? LIT : EDGE; for (int i = 0; i < n; i++) { int j = (i + 1) % n; quad(P(e[i * 2], -thick, e[i * 2 + 1]), P(e[j * 2], -thick, e[j * 2 + 1]), P(e[j * 2], thick, e[j * 2 + 1]), P(e[i * 2], thick, e[i * 2 + 1]), m, shade * 1.06f); } tile = t;
    }
    /** a leaf folded along its rib */
    private void leaf(Vector3f a, Vector3f b, float w, float shade) {
        Vector3f t = v(b).sub(a); float L = t.length(); if (L < .02f) return; Vector3f sd = side(t), n = v(sd).cross(t).normalize(); if (n.y < 0) n.negate(); w *= s; Vector3f m = mix(a, b, .55f).fma(-.10f * L, n);
        quad(a, mix(a, b, .42f).fma(w * .5f, sd).fma(w * .16f, n), b, m, null, shade); quad(a, mix(a, b, .42f).fma(-w * .5f, sd).fma(w * .16f, n), b, m, null, shade * .9f);
    }
    /** round, with a waist: radii at even steps along Z */
    private void lathe(float cx, float cy, float z0, float z1, int sides, float shade, float... r) {
        Vector3f[] lo = null; Vector3f pm = null; for (int i = 0; i < r.length; i++) { float z = Mth.lerp((float) i / (r.length - 1), z0, z1); Vector3f[] hi = new Vector3f[sides]; Vector3f m = P(cx, cy, z);
            for (int j = 0; j < sides; j++) { float a = j * Mth.TWO_PI / sides; hi[j] = P(cx + Mth.cos(a) * r[i], cy + Mth.sin(a) * r[i], z); } if (lo != null) for (int j = 0; j < sides; j++) { int k = (j + 1) % sides; quad(lo[j], lo[k], hi[k], hi[j], mix(pm, m, .5f), shade); } lo = hi; pm = m; }
    }

    // ---------------------------------------------------------------- the 32 bodies, each about one block long from its foot (z = 0) to its tip (z = 1)
    private void body(MixParts.Body b, int k, boolean small) {
        if (used > MAX_QUADS - 70) return;                                // a whole piece or none
        float a = age * .1f + k * 1.7f;
        if (b == MixParts.Body.EYE) face(v(o).fma(.5f * s, Z).negate(), .75f);                               // an eye follows whoever looks at it
        else if ((b == MixParts.Body.BEAST || b == MixParts.Body.SKULL) && Z.y > .6f) { Vector3f w = v(Z.x, 0, Z.z); if (w.lengthSquared() < .04f) w = v(-o.x, 0, -o.z); o.y += .28f * s; face(w, .92f); }   // a head on the ground looks outward, not at the sky
        switch (b) {
            case TONGUE -> { for (int j = 0; j < (small ? 2 : 4); j++) { float q = j * 2.1f + k, r = j == 0 ? 0 : .20f, L = j == 0 ? 1.05f : .62f + .12f * Mth.sin(age * .5f + j); float w = j == 0 ? .25f : .15f; final int J = j;
                tube(t -> P(r * Mth.cos(q) * (1 + t * .4f) + .15f * t * Mth.sin(t * 5 - age * .55f + J), r * Mth.sin(q) * (1 + t * .4f) + .12f * t * Mth.cos(t * 4 - age * .5f + J), L * t), 4, 4, w, .01f, 1, j == 0 ? .92f : 1.12f); } }
            case ORB -> { ball(0, 0, .5f, .34f, a, 1); if (!small) { float w = .52f + .03f * Mth.sin(age * .3f); for (int j = 0; j < 6; j++) { float q = j * Mth.PI / 3 - a * 1.6f; box(w * Mth.cos(q), w * Mth.sin(q), .5f + (j % 2 == 0 ? .16f : -.16f), .045f, .16f, .14f, q, .2f, .85f); } } }
            case ROCK -> { box(0, 0, .42f, .30f, .27f, .32f, k, .35f, 1); box(.22f, .10f, .30f, .20f, .18f, .20f, k + .8f, -.4f, .88f); if (!small) { box(-.20f, .12f, .55f, .19f, .16f, .22f, k + 2, .5f, 1.08f); box(.04f, -.22f, .62f, .15f, .17f, .16f, k + 1.3f, -.3f, .95f); } }
            case DROPLET -> { float q = .02f * Mth.sin(age * .5f + k); lathe(0, 0, 0, 1, small ? 5 : 6, 1, .02f, .26f + q, .34f - q, .28f, .15f, .06f, .01f); if (!small) for (int j = 0; j < 4; j++) { float e = j * 1.57f + a; lathe(.44f * Mth.cos(e), .44f * Mth.sin(e), .1f + .15f * j, .38f + .15f * j, 4, 1.1f, .01f, .10f, .07f, .01f); } }
            case SHARD -> { for (int j = 0; j < (small ? 1 : 3); j++) { Vector3f ox = v(X), oy = v(Y); float q = j * 2.1f + a * .5f; X.set(ox).mul(Mth.cos(q)).fma(Mth.sin(q), oy); Y.set(oy).mul(Mth.cos(q)).fma(-Mth.sin(q), ox); float d = j == 0 ? 0 : .16f;
                plate(.045f, .03f, 1 + .06f * j, d + .02f, .45f, d - .06f, 0, d + .16f, .22f, d + .20f, .62f, d + .03f, j == 0 ? 1.08f : .85f, d - .13f, .70f, d - .20f, .30f); X.set(ox); Y.set(oy); } }
            case PUFF -> { ball(0, 0, .5f, .30f + .02f * Mth.sin(a * 2), .4f, 1); for (int j = 0; j < (small ? 2 : 4); j++) { float q = j * 1.6f + a * .3f; ball(.28f * Mth.cos(q), .28f * Mth.sin(q), .36f + .12f * (j % 3), .20f + .03f * Mth.sin(a * 3 + j), q, .94f + .05f * j); } }
            case BLADE -> { for (int g = -1; g <= 1; g += 2) for (int f = -1; f <= 1; f += 2) { quad(P(0, f * .045f, .28f), P(g * .105f, 0, .28f), P(g * .085f, 0, .86f), P(0, f * .035f, .86f), P(0, 0, .5f), 1.08f); quad(P(0, f * .035f, .86f), P(g * .085f, 0, .86f), P(0, 0, 1.12f), P(0, 0, 1.12f), P(0, 0, .9f), 1.14f); }
                box(0, 0, .25f, .20f, .055f, .04f, 0, 0, .85f); box(0, 0, .12f, .035f, .035f, .10f, 0, 0, .6f); if (!small) { box(0, 0, 0, .06f, .06f, .04f, .78f, 0, .9f); box(-.19f, 0, .29f, .03f, .06f, .05f, 0, 0, .95f); box(.19f, 0, .29f, .03f, .06f, .05f, 0, 0, .95f); } }
            case CRESCENT -> { int n = small ? 4 : 7; Vector3f[] m = new Vector3f[n + 1]; Vector3f[][] e = new Vector3f[n + 1][4]; for (int i = 0; i <= n; i++) { float q = (i / (float) n - .5f) * 2.7f, w = .17f * Mth.cos(q * 1.12f), c = Mth.cos(q), d = Mth.sin(q); m[i] = P(.62f * d, 0, .72f * c + .05f); e[i][0] = P(.62f * d + w * d, 0, .72f * c + w * 1.4f * c + .05f); e[i][1] = P(.62f * d, .05f * Math.max(0, w * 6), .72f * c + .05f); e[i][2] = P(.62f * d - w * d, 0, .72f * c - w * c + .05f); e[i][3] = P(.62f * d, -.05f * Math.max(0, w * 6), .72f * c + .05f); }
                for (int i = 0; i < n; i++) for (int j = 0; j < 4; j++) { int q = (j + 1) % 4; quad(e[i][j], e[i][q], e[i + 1][q], e[i + 1][j], mix(m[i], m[i + 1], .5f), j == 0 || j == 3 ? 1.15f : .95f); } }
            case STAR -> { float r = .52f; float[] e = new float[20]; for (int i = 0; i < 10; i++) { float q = i * Mth.PI / 5, w = i % 2 == 0 ? r : r * .44f; e[i * 2] = Mth.sin(q) * w; e[i * 2 + 1] = .5f + Mth.cos(q) * w; } plate(.05f, .12f, 1.08f, 0, .5f, e); }
            case FLAKE -> { for (int j = 0; j < 3; j++) { float q = j * Mth.PI / 3, c = Mth.cos(q), d = Mth.sin(q); bar(P(-.5f * d, 0, .5f - .5f * c), P(.5f * d, 0, .5f + .5f * c), .045f, .045f, 4, 1.1f); if (!small) for (int g = -1; g <= 1; g += 2) for (int f = -1; f <= 1; f += 2) bar(P(.28f * d * g, 0, .5f + .28f * c * g), P(.44f * Mth.sin(q + .5f * f) * g, 0, .5f + .44f * Mth.cos(q + .5f * f) * g), .032f, .026f, 4, 1.15f); } ball(0, 0, .5f, .09f, a, 1.1f); }
            case LEAF -> { tube(t -> P(.06f * Mth.sin(t * 5), .04f * Mth.cos(t * 5), t * .8f), 3, 4, .045f, .025f, 1, .8f); for (int j = 0; j < (small ? 3 : 7); j++) { float q = j * 2.4f, z = .12f + .11f * j, w = .10f * Mth.sin(age * .15f + j); leaf(P(0, 0, z), P(.46f * Mth.cos(q + w), .46f * Mth.sin(q + w), z + .26f), .26f, 1 + .03f * j); } }
            case BLOSSOM -> { ball(0, 0, .42f, .09f, a, 1.3f); for (int j = 0; j < 5; j++) { float q = j * 1.2566f + a * .3f; petal(P(0, 0, .38f), P(.50f * Mth.cos(q), .50f * Mth.sin(q), .60f), .50f, 1.12f); } if (!small) for (int j = 0; j < 5; j++) { float q = j * 1.2566f + .63f + a * .3f; petal(P(0, 0, .30f), P(.64f * Mth.cos(q), .64f * Mth.sin(q), .36f), .58f, .92f); } }
            case BOLT -> { int st = (int) (age / 2); for (int j = 0; j < (small ? 1 : 3); j++) { final int J = j; float q = j * 2.1f; tube(t -> { float f = Mth.sin(t * Mth.PI), n = J == 0 ? 0 : t * .5f; int i = Math.round(t * 5); return P((ElementFx.hash(seed + st, i, 7 + J + k * 5) - .5f) * .62f * f + n * Mth.cos(q), (ElementFx.hash(seed + st, i, 27 + J + k * 5) - .5f) * .62f * f + n * Mth.sin(q), J == 0 ? t * 1.15f : .25f + t * .55f); }, 5, 4, j == 0 ? .085f : .05f, j == 0 ? .03f : .01f, 1, 1.2f); } }
            case RIBBON -> tube(t -> P(.27f * Mth.sin(t * 7 - age * .3f + k) * (.4f + t * .6f), .24f * Mth.cos(t * 7 - age * .3f + k) * (.4f + t * .6f), t * 1.1f), small ? 6 : 10, 4, .17f, .05f, .22f, 1);
            case RING -> { hoop(P(0, 0, .5f), X, Z, .46f, .46f, .065f, small ? 8 : 12, 1); if (!small) { float q = a * .7f; hoop(P(0, 0, .5f), v(X).mul(Mth.cos(q)).fma(Mth.sin(q), Y), v(Y).mul(.8f).fma(.6f, Z).normalize(), .33f, .33f, .045f, 10, 1.1f); } }
            case CLOCK -> { hoop(P(0, 0, .5f), X, Z, .46f, .46f, .06f, small ? 8 : 12, 1); for (int j = 0; j < 2; j++) { float q = a * (j == 0 ? 2.2f : .5f), L = j == 0 ? .40f : .27f; bar(P(-.08f * Mth.sin(q), 0, .5f - .08f * Mth.cos(q)), P(L * Mth.sin(q), 0, .5f + L * Mth.cos(q)), .045f, .012f, 4, 1.25f); } ball(0, 0, .5f, .07f, 0, 1.1f); if (!small) for (int j = 0; j < 4; j++) { float q = j * Mth.HALF_PI; box(.36f * Mth.sin(q), 0, .5f + .36f * Mth.cos(q), .03f, .03f, .03f, 0, 0, 1.2f); } }
            case CRYSTAL -> { for (int j = 0; j < (small ? 1 : 4); j++) { float q = j * 2.1f + k, l = j == 0 ? 0 : .34f, r = j == 0 ? .19f : .12f, L = j == 0 ? 1.1f : .62f + .1f * (j % 2); Vector3f f = P(.12f * Mth.cos(q) * Math.min(1, j), .12f * Mth.sin(q) * Math.min(1, j), 0), m = P((.12f + l * .75f) * Mth.cos(q) * Math.min(1, j), (.12f + l * .75f) * Mth.sin(q) * Math.min(1, j), L * .72f), t = P((.12f + l) * Mth.cos(q) * Math.min(1, j), (.12f + l) * Mth.sin(q) * Math.min(1, j), L); bar(f, m, r * .85f, r, 6, 1); bar(m, t, r, .01f, 6, 1.12f); } }
            case FIST -> { box(0, 0, .42f, .26f, .13f, .24f, 0, 0, 1); for (int j = 0; j < 4; j++) { float e = .025f * (j == 1 || j == 2 ? 1 : 0); box(-.195f + .13f * j, .02f, .73f + e, .054f, .12f, .10f, 0, 0, 1.12f); box(-.195f + .13f * j, .18f, .62f + e, .054f, .055f, .15f, 0, 0, j % 2 == 0 ? 1.0f : .84f); if (!small) box(-.195f + .13f * j, .20f, .40f, .050f, .05f, .07f, 0, 0, .74f); } box(.05f, .27f, .47f, .19f, .05f, .055f, 0, 0, 1.15f); if (!small) { box(0, 0, .08f, .17f, .10f, .14f, 0, 0, .78f); box(0, 0, .12f, .21f, .14f, .045f, 0, 0, 1.1f); } }
            case BEAST -> { float j = .16f + .14f * Mth.sin(age * .6f + k); box(0, 0, .33f, .27f, .24f, .20f, 0, 0, 1); box(0, -.02f, .10f, .20f, .19f, .08f, 0, 0, .85f); box(0, -.03f, .66f, .14f, .10f, .20f, 0, .08f, 1.1f); { int t = tile, cc = col; tile = EDGE; col = 0xFF1A1218; box(0, .05f, .87f, .055f, .04f, .02f, 0, 0, .7f); tile = t; col = cc; } box(0, .19f, .52f, .20f, .035f, .06f, 0, 0, .8f); box(0, -.17f - j * .5f, .60f, .14f, .045f, .20f, 0, -j * 1.6f, .88f); for (int g = -1; g <= 1; g += 2) { bar(P(g * .19f, .20f, .20f), P(g * .27f, .50f, .10f), .10f, .01f, 4, .95f); bar(P(g * .10f, -.10f, .82f), P(g * .10f, -.25f, .84f), .035f, .004f, 4, 1.6f); if (!small) { bar(P(g * .08f, -.10f - j, .72f), P(g * .08f, .03f - j, .76f), .03f, .004f, 4, 1.6f); eyeLight(P(g * .17f, .13f, .57f), .06f); } } }
            case SKULL -> { ball(0, .06f, .42f, .31f, 0, 1.12f); box(0, -.20f, .56f, .17f, .10f, .13f, 0, .15f, 1.08f); int t = tile, cc = col; tile = EDGE; col = 0xFF14101C; for (int g = -1; g <= 1; g += 2) { box(g * .13f, .05f, .72f, .075f, .075f, .02f, 0, 0, .6f); eyeLight(P(g * .13f, .05f, .76f), .05f); } box(0, -.07f, .735f, .025f, .04f, .01f, 0, 0, .6f); col = cc; for (int j = 0; j < 4; j++) box(-.105f + .07f * j, -.31f, .64f, .024f, .05f, .02f, 0, 0, 1.25f); tile = t; }
            case SPIKE -> { for (int j = 0; j < (small ? 1 : 4); j++) { float q = j * 2.1f + k, l = j == 0 ? .04f : .30f, L = j == 0 ? 1.15f : .66f, r = j == 0 ? .19f : .12f; tube(t -> P(l * t * t * Mth.cos(q) + (j0(q, r) * .8f), l * t * t * Mth.sin(q), L * t), 3, 4, r, .01f, 1, 1); } }
            case GEAR -> { lathe(0, 0, .40f, .60f, 8, 1, .01f, .34f, .34f, .01f); for (int j = 0; j < 8; j++) { float q = j * Mth.PI / 4 + a; box(.40f * Mth.cos(q), .40f * Mth.sin(q), .5f, .09f, .055f, .085f, q, 0, 1.05f); } box(0, 0, .5f, .09f, .09f, .18f, a, 0, .75f); }
            case THREAD -> { for (int j = 0; j < (small ? 2 : 4); j++) { float q = j * Mth.HALF_PI + age * .12f; tube(t -> P(.24f * Mth.sin(t * Mth.PI) * Mth.cos(q + t * 9), .24f * Mth.sin(t * Mth.PI) * Mth.sin(q + t * 9), t * 1.1f), small ? 5 : 8, 3, .035f, .035f, 1, 1.1f); } ball(0, 0, .02f, .09f, a, 1); ball(0, 0, 1.08f, .09f, a, 1); }
            case VINE -> { for (int j = 0; j < 2; j++) { float q = j * Mth.PI + k; tube(t -> P(.15f * Mth.cos(q + t * 7), .15f * Mth.sin(q + t * 7), t * 1.1f), small ? 5 : 8, 4, .095f, .045f, 1, 1 - .1f * j); } for (int j = 0; j < (small ? 2 : 5); j++) { float q = j * 2.2f, z = .15f + .19f * j; bar(P(.15f * Mth.cos(q), .15f * Mth.sin(q), z), P(.42f * Mth.cos(q), .42f * Mth.sin(q), z + .12f), .06f, .004f, 4, 1.2f); } }
            case DICE -> { float c = .29f; box(0, 0, .5f, c, c, c, 0, 0, 1); int t = tile, cc = col; tile = EDGE; int[][] pip = {{0}, {-1, 1}, {-2, 0, 2}, {-1, 1, -3, 3}, {-1, 1, -3, 3, 0}, {-1, 1, -3, 3, -4, 4}}; col = 0xFFFFFFFF; for (int f = 0; f < 6; f++) for (int d : pip[f]) { float x = (d == 0 ? 0 : d > 0 ? 1 : -1) * .15f, y = Math.abs(d) == 1 ? x : Math.abs(d) == 2 ? x : Math.abs(d) == 3 ? -x : 0, g = f % 2 == 0 ? c : -c, e = .038f; float l = g * 1.03f, z = .5f + y; Vector3f in = P(0, 0, .5f); if (small) e *= 1.3f; if (f < 2) quad(P(l, x - e, z - e), P(l, x + e, z - e), P(l, x + e, z + e), P(l, x - e, z + e), in, 1.3f); else if (f < 4) quad(P(x - e, l, z - e), P(x + e, l, z - e), P(x + e, l, z + e), P(x - e, l, z + e), in, 1.3f); else quad(P(x - e, y - e, .5f + l), P(x + e, y - e, .5f + l), P(x + e, y + e, .5f + l), P(x - e, y + e, .5f + l), in, 1.3f); } tile = t; col = cc; }
            case EYE -> { int t = tile, c = col, d = dark; float open = Mth.sin(age * .23f + k * 2) > -.86f ? 1 : .12f; paint(EYE, 0xFFFFF6EE); ball(0, 0, .5f, .36f, 0, 1.15f); paint(IRIS, c); lathe(0, 0, .82f, .90f, 8, 1.15f, .21f, .17f, .01f); paint(EDGE, 0xFF120A18); box(0, 0, .905f, .035f, .13f, .012f, 0, 0, .8f);
                tile = t; col = VfxVertexBuffer.lerpColor(c, 0xFF1A1024, .62f); dark = VfxVertexBuffer.lerpColor(col, 0xFF000000, .5f); for (int g = -1; g <= 1; g += 2) { float w = open * .22f + .04f; box(0, g * (w + .06f), .62f, .37f, .08f, .30f, 0, g * -.28f * open, .95f); } if (!small) for (int j = 0; j < 5; j++) bar(P(-.24f + .12f * j, open * .22f + .15f, .86f), P(-.34f + .17f * j, open * .22f + .35f, 1), .03f, .004f, 4, .8f); col = c; dark = d; }
            case WALL -> { for (int j = 0; j < (small ? 3 : 5); j++) { float x = (j - (small ? 1 : 2)) * .22f; box(x, .02f * (j % 2), .42f + .05f * (j % 2), .095f, .09f, .42f + .05f * (j % 2), 0, 0, 1 - .05f * (j % 2)); bar(P(x, .02f * (j % 2), .84f + .10f * (j % 2)), P(x, .02f * (j % 2), 1.0f + .10f * (j % 2)), .12f, .01f, 4, 1.08f); } box(0, .09f, .28f, small ? .34f : .56f, .03f, .05f, 0, 0, .8f); box(0, .09f, .66f, small ? .34f : .56f, .03f, .05f, 0, 0, .8f); }
            case KEY -> { hoop(P(0, 0, .20f), X, Z, .20f, .20f, .06f, 8, 1); bar(P(0, 0, .38f), P(0, 0, 1.1f), .055f, .055f, 6, 1.05f); box(.13f, 0, 1.0f, .10f, .035f, .045f, 0, 0, 1); box(.11f, 0, .84f, .08f, .035f, .04f, 0, 0, 1); if (!small) { box(0, 0, .42f, .09f, .09f, .035f, .78f, 0, 1.1f); ball(0, 0, .20f, .07f, a, 1.3f); } }
            case CHAIN -> { int n = small ? 2 : 4; for (int j = 0; j < n; j++) { Vector3f w = j % 2 == 0 ? X : Y; hoop(P(0, 0, .16f + .27f * j), w, Z, .13f, .20f, .05f, 6, 1); } }
            case BUBBLE -> { float r = .40f + .02f * Mth.sin(a * 3); hoop(P(0, 0, .5f), X, Y, r, r, .03f, 10, 1.1f); hoop(P(0, 0, .5f), X, Z, r, r, .03f, 10, 1.1f); if (!small) { hoop(P(0, 0, .5f), Y, Z, r, r, .03f, 10, 1.1f); for (int j = 0; j < 4; j++) { float q = j * 1.57f + .78f; box(r * .72f * Mth.cos(q), r * .72f * Mth.sin(q), j % 2 == 0 ? .74f : .26f, .02f, .11f, .11f, q, 0, 1.15f); } } }
            case NOTE -> { for (int j = 0; j < (small ? 1 : 2); j++) { float x = (j - (small ? 0 : .5f)) * .44f; box(x - .07f, 0, .16f, .15f, .06f, .10f, 0, 0, 1); bar(P(x + .05f, 0, .18f), P(x + .05f, 0, .95f), .035f, .035f, 4, 1); } if (small) box(.13f, 0, .82f, .09f, .03f, .10f, 0, 0, 1.05f); else { box(.05f, 0, .95f, .26f, .04f, .06f, 0, 0, 1.05f); box(.05f, 0, .78f, .23f, .04f, .045f, 0, 0, 1.05f); } }
            case FEATHER -> { for (int j = 0; j < (small ? 1 : 3); j++) { float b0 = (j - (small ? 0 : 1)) * .5f; Path q = t -> P(b0 * t + .10f * t * t, .05f * Mth.sin(t * 3 + a), t * 1.1f); tube(q, 3, 4, .03f, .01f, 1, 1.2f); for (int i = 0; i < 4; i++) for (int g = -1; g <= 1; g += 2) { float z = .22f + .2f * i, w = (.22f - .03f * i) * g; Vector3f p = q.at(z), e = q.at(z + .24f); quad(p, v(p).fma(w * s, X).fma(.14f * s, Z).fma(.05f * s, Y), v(e).fma(w * .8f * s, X).fma(.12f * s, Z).fma(.05f * s, Y), e, null, 1 + .04f * i); } } }
        }
    }
    /** turns the piece round its own middle until it looks along w; how = 0..1 */
    private void face(Vector3f w, float how) {
        if (w.lengthSquared() < 1e-4f) return; Vector3f c = v(o).fma(.5f * s, Z); w.normalize(); Z.lerp(w, how); if (Z.lengthSquared() < 1e-3f) Z.set(w); Z.normalize();
        X.set(side(Z)); Y.set(v(X).cross(Z)); if (Y.y < 0) { Y.negate(); X.negate(); } o.set(c).fma(-.5f * s, Z);
    }
    /** a round petal with a notch, cupped a little */
    private void petal(Vector3f a, Vector3f b, float w, float shade) {
        Vector3f t = v(b).sub(a), sd = side(t), n = v(sd).cross(t).normalize(); if (n.y < 0) n.negate(); w *= s; float L = t.length(); Vector3f notch = mix(a, b, .86f);
        for (int g = -1; g <= 1; g += 2) quad(a, mix(a, b, .58f).fma(g * w * .56f, sd).fma(.10f * L, n), v(b).fma(g * w * .26f, sd).fma(.05f * L, n), notch, null, g > 0 ? shade : shade * .92f);
    }
    private static float j0(float q, float r) { return r < .15f ? .22f * Mth.cos(q) : 0; }
    private void eyeLight(Vector3f p, float r) { light(FLASH, p, r * 5 * s, 0, al(VfxVertexBuffer.lerpColor(followCol, WHITE, .4f), .95f)); }

    /** the small pieces a surface sheds or bears */
    private void bit(MixParts.Surface u, Vector3f p, Vector3f ax, float size, float roll) {
        if (size < .02f) return; frame(p, ax, size, roll);
        switch (u) {
            case THORNS, BRISTLE -> bar(P(0, 0, 0), P(0, 0, 1.2f), .22f, .01f, 4, 1.1f);
            case FROST -> { bar(P(0, 0, 0), P(0, 0, .7f), .16f, .18f, 6, 1.1f); bar(P(0, 0, .7f), P(0, 0, 1.1f), .18f, .01f, 6, 1.2f); }
            case CRACKS, RUNES -> { int t = tile; tile = LIT; box(0, 0, .4f, .20f, .20f, .20f, roll, roll, 1.2f); tile = t; }
            case SPARKS -> { int t = tile; tile = LIT; bar(P(0, 0, 0), P(.12f, 0, .6f), .07f, .05f, 4, 1.2f); bar(P(.12f, 0, .6f), P(-.05f, 0, 1.2f), .05f, .01f, 4, 1.2f); tile = t; }
            case GLINT -> { bar(P(0, 0, .5f), P(0, 0, 1.2f), .24f, .01f, 4, 1.2f); bar(P(0, 0, .5f), P(0, 0, -.2f), .24f, .01f, 4, 1); }
            case SMOKE -> ball(0, 0, .4f, .40f, roll, .8f);
            case DRIPS, INK, VEINS -> lathe(0, 0, 0, 1, 5, 1.05f, .01f, .24f, .26f, .12f, .01f);
            case PETALS -> petal(P(0, 0, 0), P(0, 0, 1), .8f, 1.1f);
            case MOSS -> leaf(P(0, 0, 0), P(0, 0, 1), .7f, 1.1f);
            case SCALES, RUST, PLAIN -> plate(.05f, .04f, 1.05f, 0, .5f, -.28f, .1f, .28f, .1f, .34f, .6f, 0, 1, -.34f, .6f);
            case STITCH -> hoop(P(0, 0, .5f), X, Z, .34f, .42f, .10f, 6, 1.05f);
        }
    }

    // ---------------------------------------------------------------- light, the only flat part
    private void light(int cell, Vector3f c, float size, float roll, int col) {
        size = Math.min(size, c.length() * 1.1f); if ((col >>> 24) < 3) return; float cs = Mth.cos(roll), sn = Mth.sin(roll); Vector3f x = v(ctx.camRight).mul(cs).fma(sn, ctx.camUp).mul(size / 2), y = v(ctx.camUp).mul(cs).fma(-sn, ctx.camRight).mul(size / 2);
        lightQ(cell, v(c).sub(x).sub(y), v(c).add(x).sub(y), v(c).add(x).add(y), v(c).sub(x).add(y), col);
    }
    private void lightQ(int cell, Vector3f a, Vector3f b, Vector3f c, Vector3f d, int col) { float x = (cell % 2) * .5f + .002f, y = (cell / 2) * .5f + .002f; buf.quad(LIGHTS, VfxBlend.ADD, a, b, c, d, x, y, x + .496f, y + .496f, col, col); }
    private void flat(int cell, Vector3f c, Vector3f n, float r, float spin, int col) { if ((col >>> 24) < 3) return; VfxPose p = VfxPose.facing(c, n).spin(spin); lightQ(cell, p.point(-r, -r), p.point(r, -r), p.point(r, r), p.point(-r, r), col); }
    private void glow(Vector3f c, float r, int col, float k) { if (k > .01f) buf.billboard(ctx, GLOW, VfxBlend.ADD, c, r, 0, al(col, k)); }
    private void ground(Vector3f c, float r, float spin, float k) { if (k <= .01f) return; buf.plane(GLOW, VfxBlend.ADD, VfxPose.ground(v(c).add(0, .05f, 0)), r * 1.2f, al(followCol, .45f * k)); buf.plane(RUNES, VfxBlend.ADD, VfxPose.ground(v(c).add(0, .06f, 0)).spin(spin), r, al(leadCol, .85f * k)); }

    // ---------------------------------------------------------------- two magics, one thing
    /** Long thin bodies carry the other magic as a crown on their tip, the others wear it as a collar round their foot. */
    private static boolean thin(MixParts.Body b) { return switch (b) { case THREAD, VINE, RIBBON, CHAIN, BOLT, LEAF, DROPLET, TONGUE -> true; default -> false; }; }

    /** The leader's body with the follower growing out of it. foot, axis, size, grown = 0..1, k = which one, small = far or many. */
    private void grown(Vector3f foot, Vector3f axis, float size, float grown, float roll, int k, boolean small) {
        float g = back(grown); if (g < .04f) return;
        small |= size / Math.max(1, foot.length()) < .09f || used > MAX_QUADS * .42f;
        MixParts.Surface face = follow == null ? lead.surface() : follow.surface();
        frame(foot, axis, size * g, roll); paint(lead.surface().ordinal(), leadCol); body(lead.body(), k, small);
        float f = back(grown * 2 - .8f); if (f < .05f || used > MAX_QUADS * .80f) return;
        boolean crown = thin(lead.body()); int n = small ? 2 : 3; Vector3f tip = P(0, 0, .92f), ax = v(Z); Vector3f[] at = new Vector3f[n], out = new Vector3f[n];
        for (int j = 0; j < n; j++) { float a = j * Mth.TWO_PI / n + .5f; at[j] = P(.17f * Mth.cos(a), .17f * Mth.sin(a), crown ? .40f : .16f); out[j] = v(X).mul(Mth.cos(a)).fma(Mth.sin(a), Y).fma(crown ? .9f : .62f, Z); }
        if (follow != null) {
            if (crown) { frame(tip, ax, size * .56f * f, roll); paint(face.ordinal(), followCol); body(follow.body(), k, small); }
            for (int j = 0; j < n; j++) if (crown) { paint(EDGE, followCol); bit(face, at[j], out[j], size * .24f * f, k + j); } else { frame(at[j], out[j], size * .44f * f, k + j); paint(face.ordinal(), followCol); body(follow.body(), k + j, true); }
        } else for (int j = 0; j < n; j++) { paint(EDGE, followCol); bit(lead.surface(), at[j], out[j], size * .34f * f, k + j); }
    }

    /** The spine that holds an effect together: a cane of the leader with a strand of the follower wound round it. */
    private void braid(Path f, int n, float r0, float r1, float turns) {
        if (used > MAX_QUADS * .8f) return; s = 1; Z.set(f.at(1)).sub(f.at(0)); if (Z.lengthSquared() < 1e-5f) Z.set(1, 0, 0); Z.normalize(); X.set(side(Z)); Y.set(v(Z).cross(X)); Vector3f x = v(X), y = v(Y);
        paint(lead.surface().ordinal(), leadCol); tube(f, n, 4, r0, r1, 1, .95f); paint(follow == null ? EDGE : follow.surface().ordinal(), followCol);
        tube(t -> { float a = t * turns * Mth.TWO_PI - age * .25f, q = Mth.lerp(t, r0, r1) * 1.9f; return f.at(t).fma(Mth.cos(a) * q, x).fma(Mth.sin(a) * q, y); }, n + n / 2, 3, r0 * .55f, r1 * .55f, 1, 1.1f);
    }

    /** Pieces of both thrown out of a point: t = 0..1 of their life. */
    private void burst(Vector3f c, float t, float r, float size, int n, Vector3f push) {
        if (t <= 0 || t >= 1) return; float e = cub(t), z = sm((1 - t) * 2.2f); MixParts.Surface u = follow == null ? lead.surface() : follow.surface();
        for (int i = 0; i < n; i++) { float a = Mth.TWO_PI * (i + h(i, 40)) / n, up = .2f + .9f * h(i, 41); Vector3f d = v(Mth.cos(a), up, Mth.sin(a)), p = v(c).fma(r * e * (.5f + .6f * h(i, 42)), d).add(0, -1.6f * t * t * r * .5f, 0); if (push != null) p.fma(e, push);
            boolean mine = i % 3 == 0; paint(EDGE, mine ? leadCol : followCol); bit(mine ? lead.surface() : u, p, v(Mth.cos(a + age * .3f), Mth.sin(age * .4f + i), Mth.sin(a + age * .3f)), size * z * (.7f + .5f * h(i, 43)), age * .3f + i); }
    }
    /** The hit: first the follower strikes outward as bodies of its own, then light and pieces. */
    private void hit(Vector3f c, float t, float r) {
        if (t <= 0 || t >= 1) return; float e = 1 - t, g = cub(t * 2);
        for (int i = 0; i < 6; i++) { float a = i * Mth.PI / 3 + h(i, 50), y = h(i, 51) * 1.1f - .2f; Vector3f d = v(Mth.cos(a), y, Mth.sin(a)).normalize(); frame(v(c).fma(r * .45f * g, d), d, r * .62f * g * sm(e * 2.4f), i); paint(EDGE, followCol); if (follow != null) body(follow.body(), i, true); else bit(lead.surface(), v(o), d, s, i); }
        light(FLASH, c, r * (2.4f + 1.8f * cub(t * 2)), .4f, al(VfxVertexBuffer.lerpColor(WHITE, followCol, cl(t * 3)), sm(e * 1.3f))); light(RING, c, r * (1 + 2.8f * cub(t)), 0, al(leadCol, e)); glow(c, r * 2.6f, followCol, .5f * e * e); burst(c, t, r * 1.5f, r * .34f, 8, null);
    }

    /** What the leader's motion does to its i-th body at a place: moves p, returns the extra roll. */
    private float move(Vector3f p, Vector3f along, Vector3f across, int i, float amount) {
        float t = age * .22f + i * 1.3f;
        switch (lead.motion()) {
            case RISES -> p.add(0, amount * (.35f * cl(age / D) * 2 + .10f * Mth.sin(t * 2)), 0);
            case BURSTS -> p.fma(amount * .4f * back(age / 7f), across);
            case CRAWLS -> { p.add(0, -amount * .25f, 0); p.fma(amount * .35f * Mth.sin(t * 2.4f), across); }
            case SWEEPS -> p.fma(amount * .8f * Mth.sin(t * .8f), across);
            case DARTS -> p.fma(amount * .5f * (float) Math.floor(2 * Mth.sin(t * 1.5f)) * .5f, along);
            case WHIPS -> { p.fma(amount * .55f * Mth.sin(t * 2), across); p.add(0, amount * .3f * Mth.cos(t * 2), 0); }
            case DRIFTS -> p.add(amount * .25f * Mth.sin(t * .7f), amount * .25f * Mth.cos(t * .6f), 0);
            case FALLS -> p.add(0, amount * 1.8f * (1 - cub(age / 9f + i * .02f)), 0);
            case SPIRALS -> { p.fma(amount * .5f * Mth.cos(t * 2.2f), across); p.add(0, amount * .5f * Mth.sin(t * 2.2f), 0); return t * 2; }
            case ORBITS -> { p.fma(amount * .4f * Mth.cos(t * 1.4f), across); p.fma(amount * .4f * Mth.sin(t * 1.4f), along); return t; }
            case PULSES -> { return 0; }
        }
        return 0;
    }
    private float pulse(int i) { return lead.motion() == MixParts.Motion.PULSES ? 1 + .16f * Mth.sin(age * .8f - i) : 1; }

    // ---------------------------------------------------------------- the spells
    void render(VfxInstance inst, VfxRenderContext c, VfxVertexBuffer b) {
        ctx = c; buf = b; seed = inst.seed; age = inst.ageTicks(c.partialTick); D = Math.max(8, inst.duration); used = 0;
        MixParts.Magic m0 = MixParts.of(seed, 0), m1 = MixParts.of(seed, 1); boolean first = m1 == null || MixParts.firstLeads(m0, m1);
        lead = first ? m0 : m1; follow = first ? m1 : m0; leadCol = lead.color(); followCol = follow != null ? follow.color() : VfxVertexBuffer.lerpColor(leadCol, WHITE, .5f);
        Vector3f F = c.rel(inst.from(c)), T = c.rel(inst.to(c)); int fl = (int) (seed & 0xFF); if (inst.shape == VfxShape.MIX_BEAM && F.lengthSquared() < 2.6f) F.fma(.38f, c.camRight).fma(-.42f, c.camUp);   // the caster's own view: it leaves the hand, not the eyes
        switch (inst.shape) {
            case MIX_BEAM -> { if ((fl & 8) != 0) ball(F, T, inst.power); else if ((fl & 16) != 0) screw(F, T, inst.power); else lance(F, T, inst.power); }
            case MIX_NOVA -> nova(F, inst.power);
            case MIX_WAVE -> wave(F, T, inst.power);
            case MIX_RAIN -> rain(F, T, inst.power);
            default -> { }
        }
    }

    /** how far the leader's motion bends the spine of a flying effect */
    private float bend() { return switch (lead.motion()) { case WHIPS -> .55f; case SPIRALS, ORBITS -> .42f; case CRAWLS, DRIFTS -> .32f; case SWEEPS -> .38f; case DARTS, FALLS -> .06f; default -> .18f; }; }

    /** Lance: a braided spine shoots out, bodies grow out of it, the biggest is its head. */
    private void lance(Vector3f F, Vector3f T, float p) {
        Vector3f d = v(T).sub(F), n = v(d).normalize(), x = side(n), y = v(x).cross(n); float L = d.length(), go = cub(age / 5f), end = cl((age - D + 5) / 5f), k = 1 - end, b = bend() * p; float lo = end * end * .9f;
        Path f = t -> { float z = Mth.lerp(t, lo * go, go), w = z * L * .75f - age * .35f, q = b * Mth.sin(Mth.PI * cl(z * 1.05f)); return v(F).fma(z * L, n).fma(q * Mth.sin(w), x).fma(q * Mth.cos(w) * .7f - .10f * p * z, y); };
        braid(f, 16, .03f * p * k + .01f, .17f * p * k + .02f, L * .45f);
        for (int i = 0; i < 5; i++) { float at = (i + 1) / 6f, z = Mth.lerp(at, lo * go, go), g = cl((go - at) * 5 + .4f) * sm(k * 1.6f); if (z > go || g < .03f) continue; float a = i * 2.4f + seedTurn(); Vector3f o = v(x).mul(Mth.cos(a)).fma(Mth.sin(a), y), q = f.at(at); grown(q, v(n).mul(.75f).fma(.8f, o), p * (.80f + .13f * i) * pulse(i), g, a, i, i < 4); }
        Vector3f head = f.at(1); grown(v(head).fma(-.5f * p, n), n, 2.1f * p * pulse(7), cl(.55f + age / 9f) * sm(k * 1.8f), age * .12f, 7, false);
        if (age < 9) { light(FLASH, head, 3.2f * p, age, al(followCol, 1 - age / 9)); light(FLASH, F, 1.4f * p, 0, al(WHITE, 1 - age / 6)); } glow(head, 2.0f * p, followCol, .35f * k);
        hit(T, (age - 4) / 10f, 1.15f * p);
    }
    /** a flying body starts small in front of the caster's own eyes and has its full size a few blocks on */
    private static float room(Vector3f c) { return .12f + .88f * sm((c.length() - 1) / 4.5f); }
    private float seedTurn() { return h(3, 70) * Mth.TWO_PI; }

    /** Orb: one big slow body, bodies of the other magic turning round it on a track, a braid behind it. */
    private void ball(Vector3f F, Vector3f T, float p) {
        Vector3f d = v(T).sub(F), n = v(d).normalize(), x = side(n), y = v(x).cross(n); float t = age / D, k = sm((D - age) / 4), L = d.length(), size = 1.15f * p * pulse(0) * k * room(v(F).fma(t, d)), tail = Math.min(t, 2.2f * p / L), b = .5f * bend() * p; Vector3f c = v(F).fma(t, d); if (size < .05f) return;
        final float thick = p * k * room(c); braid(q -> { float z = Mth.lerp(q, t - tail, t), w = z * L * 1.1f, r = b * (1 - q) + .02f; return v(F).fma(z, d).fma(r * Mth.sin(w), x).fma(r * Mth.cos(w), y); }, 10, .02f * p, .14f * thick, 2);
        grown(v(c).fma(-size * .45f, n), n, size, cl(.3f + age / 6f), age * .10f, 0, false);
        Vector3f up = v(y).mul(.9f).fma(.45f, n).normalize(), ax = v(up).cross(x).normalize(); s = 1; Z.set(up); X.set(x); Y.set(ax); paint(EDGE, followCol); hoop(c, x, ax, size * .66f, size * .66f, .020f * p, 14, 1.15f);
        for (int i = 0; i < 4; i++) { float a = i * Mth.HALF_PI + age * .30f; Vector3f o = v(x).mul(Mth.cos(a)).fma(Mth.sin(a), ax), q = v(c).fma(size * .56f, o); if (follow != null) { frame(q, o, size * .32f, a); paint(follow.surface().ordinal(), followCol); body(follow.body(), i, true); } else bit(lead.surface(), q, o, size * .30f, a); }
        glow(c, 1.5f * p, followCol, .38f * k); light(FLASH, v(c).fma(-.75f * size / Math.max(1, c.length()), c), size * (1.5f + .25f * Mth.sin(age * .7f)), age * .05f, al(followCol, .55f * k)); if (age < 7) light(FLASH, F, 1.6f * p, 0, al(WHITE, 1 - age / 7));
    }

    /** Spiral: three of these fly at once, each a turning head on a corkscrew braid. */
    private void screw(Vector3f F, Vector3f T, float p) {
        Vector3f d = v(T).sub(F), n = v(d).normalize(), x = side(n), y = v(x).cross(n); float t = age / D, k = sm((D - age) / 4), L = d.length(), tail = Math.min(t, 4.2f * p / L), size = 1.9f * p * k * room(v(F).fma(t, d)); Vector3f c = v(F).fma(t, d); if (size < .05f) return;
        final float wide = room(c); Path f = q -> { float z = Mth.lerp(q, t - tail, t), w = z * L * 1.7f, r = .52f * p * k * sm((1 - q) * 3) * wide; return v(F).fma(z, d).fma(r * Mth.cos(w), x).fma(r * Mth.sin(w), y); };
        float thick = p * k * room(c); braid(f, 18, .015f * p, .13f * thick, 3); for (int i = 1; i < 4; i++) { float a = i * 2.1f + age * .2f; Vector3f o = v(x).mul(Mth.cos(a)).fma(Mth.sin(a), y); grown(f.at(i / 4f), v(o).fma(-.5f, n), .62f * thick, 1, a, i, true); }
        grown(v(c).fma(-size * .5f, n), n, size, cl(.3f + age / 5f), age * .40f, 0, false); glow(c, 1.3f * p, followCol, .45f * k);
    }

    /** Nova: a crown of bodies breaks out of the ground on a braided ring, the other magic stands between them. from = the middle on the ground, power = radius. */
    private void nova(Vector3f F, float R) {
        boolean own = F.x * F.x + F.z * F.z < 1.2f && F.y < 0 && F.y > -2.6f; float end = cl((age - D + 9) / 9f), k = 1 - end; int N = 7; float turn = seedTurn() + (lead.motion() == MixParts.Motion.ORBITS || lead.motion() == MixParts.Motion.SPIRALS ? age * .05f : lead.motion() == MixParts.Motion.SWEEPS ? .35f * Mth.sin(age * .2f) : 0), ring = R * .60f * back((age + 1) / 6f), z = sm(k * 2);
        s = 1; if (z > .05f) { final float rr = ring; braid(t -> { float a = t * Mth.TWO_PI, q = rr * (1 + .05f * Mth.sin(a * 7)); return v(F).add(Mth.cos(a) * q, .10f + .05f * R * Math.abs(Mth.sin(a * 3.5f)), Mth.sin(a) * q); }, 28, .035f * R * z, .035f * R * z, 14); }
        for (int i = 0; i < N; i++) { float a = i * Mth.TWO_PI / N + turn, g = cl((age - 2) / 6f) * sm(k * 2.4f - .2f); Vector3f o = v(Mth.cos(a), 0, Mth.sin(a)), w = v(-Mth.sin(a), 0, Mth.cos(a)), f = v(F).fma(ring, o); float y = f.y; move(f, o, w, i, .05f * R); f.y = lead.motion() == MixParts.Motion.FALLS ? Math.max(y - .05f, f.y) : y - .05f; grown(f, v(o).mul(.50f).add(0, 1, 0), R * (i % 2 == 0 ? .40f : .33f) * pulse(i), g, a, i + 1, i % 2 == 1); }
        for (int i = 0; i < N; i++) { float a = (i + .5f) * Mth.TWO_PI / N + turn, g = back((age - 6) / 5f) * sm(k * 2); if (g < .04f) continue; Vector3f o = v(Mth.cos(a), 0, Mth.sin(a)), f = v(F).fma(R * .84f, o), w = v(o).mul(.9f).add(0, 1, 0); if (follow != null) { frame(f, w, R * .22f * g, a); paint(follow.surface().ordinal(), followCol); body(follow.body(), i, true); } else { paint(EDGE, followCol); bit(lead.surface(), f, w, R * .18f * g, i); } }
        if (!own) grown(v(F).add(0, -.05f, 0), v(.05f * Mth.sin(age * .2f), 1, .05f * Mth.cos(age * .2f)), .55f * R * pulse(0), cl(age / 7f) * sm(k * 2), age * .03f, 0, false);
        ground(F, R * back(age / 8f), age * .02f, k); float t = age / 11; if (t < 1) { flat(RING, v(F).add(0, .12f, 0), UP, R * 1.25f * cub(t), 0, al(followCol, 1 - t)); flat(RING, v(F).add(0, .10f, 0), UP, R * .9f * cub(t), 0, al(WHITE, 1 - t)); if (!own) light(FLASH, v(F).add(0, .1f * R, 0), R * 1.1f * (1 - t * .5f), .3f, al(VfxVertexBuffer.lerpColor(WHITE, followCol, t), sm(1 - t))); }
        burst(v(F).add(0, .2f, 0), (age - 2) / 16f, R * .75f, R * .075f, 10, null);
    }

    /** Wave: three rows break out of the ground one after the other, each wider and taller, each on its own braid. from = the eyes. */
    private void wave(Vector3f F, Vector3f T, float p) {
        Vector3f d = v(T).sub(F), n = v(d).normalize(), x = side(n), y = v(x).cross(n); float L = d.length(), t = age / D; boolean level = Math.abs(n.y) < .5f; Vector3f B = level ? v(F).add(0, -1.6f, 0) : v(F).fma(-.8f, y), up = level ? v(UP) : y, on = level ? v(n.x, 0, n.z).normalize() : n;
        for (int r = 0; r < 3; r++) {
            float dist = L * (.26f + .30f * r), born = 1.5f + r * 2.6f, g = cl((age - born) / 4f) * sm((D - age) / (5f - r)), wide = dist * .62f; if (g < .03f) continue; int c = r == 2 ? 4 : 3;
            Path f = q -> { float u = q * 2 - 1; return v(B).fma(dist * (1 - .22f * u * u), on).fma(u * wide, x).fma(.10f + .12f * Mth.sin(q * 9 + age * .3f) * bend(), up); }; braid(f, 10 + 2 * r, .10f * p * g, .10f * p * g, 2 + r);
            for (int i = 0; i < c; i++) { float q = c == 1 ? .5f : i / (c - 1f), u = q * 2 - 1; Vector3f f0 = f.at(q); move(f0, on, x, r * 5 + i, .12f * p); f0.fma(-.15f, up); grown(f0, v(on).mul(.62f).fma(1, up).fma(u * .35f, x), p * (1.35f + .45f * r) * (1 - .22f * u * u) * pulse(i), cl(g * 1.3f - .1f * Math.abs(u)), i + r, r * 5 + i, r < 2 || i % 2 == 1); }
        }
        flat(SLASH, v(B).fma(L * cub(t * 1.6f) * .8f, on).fma(.5f, up), up, L * .5f * cub(t * 1.6f), 0, al(followCol, .7f * (1 - t))); burst(v(B).fma(L * cub(t * 1.4f), on), (age - 2) / (D - 3), 2.4f * p, .30f * p, 9, v(on).mul(1.5f)); if (age < 6) light(FLASH, F, 2.0f * p, .2f, al(WHITE, 1 - age / 6));
    }

    /** Rain: one body falls, sticks, and the other magic breaks out of it. from = above, to = the ground. */
    private void rain(Vector3f F, Vector3f T, float p) {
        float t = cl(age / 5f), k = sm((D - age) / 5f), size = 1.35f * p; Vector3f c = v(F).lerp(T, t * t), d = v(T).sub(F).normalize(); boolean many = false;
        if (t < 1) { grown(v(c).fma(-size, d), d, size, .75f, age * .3f, 0, many); for (int i = 1; i < 4; i++) { paint(EDGE, i % 2 == 0 ? leadCol : followCol); bit(i % 2 == 0 || follow == null ? lead.surface() : follow.surface(), v(c).fma(-size * (1 + .5f * i), d).add(h(i, 5) * .5f - .25f, 0, h(i, 6) * .5f - .25f), v(d).negate(), .30f * p, age + i); } flat(RING, v(c).fma(-size, d), d, .6f * p, 0, al(followCol, .8f)); return; }
        float since = age - 5; Vector3f lean = v(h(0, 8) * .4f - .2f, 1, h(0, 9) * .4f - .2f); grown(v(T).add(0, -.12f, 0), lean, size * k * pulse(0), .75f, 1, 0, many);
        for (int i = 0; i < 4; i++) { float a = i * Mth.HALF_PI + h(1, 7) * 6, g = back((since - i % 2) / 4f) * k; if (g < .04f) continue; Vector3f q = v(Mth.cos(a), .75f, Mth.sin(a)), f = v(T).add(Mth.cos(a) * .22f * p, 0, Mth.sin(a) * .22f * p); paint(EDGE, followCol); if (follow != null) { frame(f, q, .55f * p * g, i); body(follow.body(), i, true); } else bit(lead.surface(), f, q, .42f * p * g, i); }
        float e = since / 9; if (e < 1) { flat(RING, v(T).add(0, .08f, 0), UP, 1.5f * p * cub(e), 0, al(followCol, 1 - e)); light(FLASH, v(T).add(0, .4f * p, 0), 2.2f * p * (1 - e * .5f), i0(), al(WHITE, sm(1 - e))); burst(v(T).add(0, .2f, 0), Math.max(.01f, e), 1.2f * p, .24f * p, 6, null); }
    }
    private float i0() { return h(1, 9) * 3; }
}
