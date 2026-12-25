package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.Set;

import static com.newuniverse.nusmp.vfx.client.layer.BriarArt.*;

/**
 * The Briar spells, one shape per spell and one packet per cast. Two looks from the same art: a red tint gives True Briar (green canes, red roses), any other tint the cursed briars
 * (pale gold canes, blue roses). from = hand or centre on the ground, to = target, power = blocks (radius) or scale, duration = life in ticks.
 * Canes, thorns, leaves and roses are real 3D models built here (4-sided canes, folded leaves, roses of 14 to 24 petals), drawn with VfxBlend.SOLID: opaque, with depth, hard pixels,
 * all from one 128 x 128 texture. Only light (rings, flashes, runes, glow) is flat and see-through. Solid things never fade, they grow thin and wither.
 */
public class BriarBloomLayer extends AbstractVfxLayer {
    private static final ResourceLocation SOLID = VfxTextures.byName("briar_solid"), FLOOR_TRUE = VfxTextures.byName("briar_floor_true"), FLOOR_BLUE = VfxTextures.byName("briar_floor_blue"), LIGHTS = VfxTextures.byName("briar_lights_px"), RUNES = VfxTextures.byName("briar_runes_px"), GLOW = VfxTextures.GLOW;
    private static final int FLASH = 0, SLASH = 1, RING = 2, SCENT = 3, WHITE = 0xFFFFFFFF;
    public static final int MAX_QUADS = 1400;

    @Override public Set<VfxShape> shapes() { return EnumSet.range(VfxShape.BLUE_ROSE_PARADISE, VfxShape.BLOOM_LAND); }
    @Override public int defaultDuration(VfxShape s) { return 40; }
    @Override public int defaultColor(VfxShape s) { return 0xFF46C8FF; }
    @Override public int hardVertexCap(VfxShape s) { return MAX_QUADS * 4; }
    @Override public int vertexBudget(VfxShape s) { return MAX_QUADS * 4; }

    // ================================================================ tools
    private interface Path { Vector3f at(float t); }
    private VfxInstance in;
    private VfxRenderContext ctx;
    private VfxVertexBuffer buf;
    private boolean tru;
    /** the eye stands where the wearer stands: their own view, where rings, crown and collar would sit in front of the lens */
    private boolean own;
    private float facing;
    private float age, D, al, dry;
    private int magic, warm;

    private static float cl(float x) { return Mth.clamp(x, 0, 1); }
    private static float sm(float x) { x = cl(x); return x * x * (3 - 2 * x); }
    private static float back(float x) { return x <= 0 ? 0 : VfxAnim.easeOutBack(cl(x)); }
    private static float cub(float x) { return VfxAnim.easeOutCubic(cl(x)); }
    private float h(int k, int salt) { return ElementFx.hash(in.seed, k, salt); }
    private static Vector3f v(Vector3f a) { return new Vector3f(a); }
    private static Vector3f v(float x, float y, float z) { return new Vector3f(x, y, z); }
    private static Vector3f mix(Vector3f a, Vector3f b, float t) { return new Vector3f(a).lerp(b, t); }
    private static Vector3f polar(Vector3f c, float a, float r, float y) { return new Vector3f(c).add(Mth.cos(a) * r, y, Mth.sin(a) * r); }
    private static int al(int c, float k) { return VfxVertexBuffer.withAlpha(c, cl(k)); }

    /** white light times shade; "dry" turns the piece brown while it withers */
    private int tint(float s, float a) {
        int r = Mth.clamp((int) (255 * s), 0, 255), g = Mth.clamp((int) (255 * s * (1 - .28f * dry)), 0, 255), b = Mth.clamp((int) (255 * s * (1 - .55f * dry)), 0, 255);
        return Mth.clamp((int) (255 * a * al), 0, 255) << 24 | r << 16 | g << 8 | b;
    }

    // ---------------------------------------------------------------- solid pieces: every face is a real face in space, lit by its own direction, drawn with depth
    private static final int BARK = 0, TWIST = 1, THORN = 2, LEAF = 3, PETAL_OUT = 4, PETAL_IN = 5, BUD = 6;
    private int skin;
    /** faces drawn so far in this effect: roses get simpler when many are already drawn, so a crowded spell never reaches MAX_QUADS */
    private int used;
    private Vector3f hub = new Vector3f();

    /** One face. in = a point on the inner side (the face is skipped when it looks away from the camera), null = seen from both sides. a b = foot, c d = tip. */
    private void quad(int tile, Vector3f a, Vector3f b, Vector3f c, Vector3f d, Vector3f in, float u0, float v0, float u1, float v1, float shade) {
        float ex = c.x - a.x, ey = c.y - a.y, ez = c.z - a.z, fx = d.x - b.x, fy = d.y - b.y, fz = d.z - b.z;
        float nx = ey * fz - ez * fy, ny = ez * fx - ex * fz, nz = ex * fy - ey * fx, l = Mth.sqrt(nx * nx + ny * ny + nz * nz); if (l < 1e-7f) return;
        float mx = (a.x + b.x + c.x + d.x) / 4, my = (a.y + b.y + c.y + d.y) / 4, mz = (a.z + b.z + c.z + d.z) / 4;
        float side = in == null ? -(nx * mx + ny * my + nz * mz) : nx * (mx - in.x) + ny * (my - in.y) + nz * (mz - in.z); if (side < 0) { nx = -nx; ny = -ny; nz = -nz; }
        if (in != null && nx * mx + ny * my + nz * mz > 0) return; used++;
        float sun = (nx * .38f + ny * .82f + nz * .42f) / l, k = shade * (.70f + .36f * Math.max(0, sun) + .20f * Math.min(0, sun)), cool = Math.min(0, sun) * -.12f;
        int r = Mth.clamp((int) (255 * k * (1 - cool)), 0, 255), g = Mth.clamp((int) (255 * k * (1 - .30f * dry)), 0, 255), bl = Mth.clamp((int) (255 * k * (1 - .55f * dry) * (1 + cool)), 0, 255), col = 0xFF000000 | r << 16 | g << 8 | bl;
        final float e = .02f; buf.quad(SOLID, VfxBlend.SOLID, a, b, c, d, (tile + Mth.lerp(u0, e, 1 - e)) / 8, (skin + Mth.lerp(v0, e, 1 - e)) / 8, (tile + Mth.lerp(u1, e, 1 - e)) / 8, (skin + Mth.lerp(v1, e, 1 - e)) / 8, col, col);
    }
    /** the 32 x 32 leaf picture with holes */
    private void quad2(Vector3f a, Vector3f b, Vector3f c, Vector3f d, float shade) { int g = Mth.clamp((int) (255 * shade * (1 - .30f * dry)), 0, 255), col = 0xFF000000 | Mth.clamp((int) (255 * shade), 0, 255) << 16 | g << 8 | Mth.clamp((int) (255 * shade * (1 - .55f * dry)), 0, 255); buf.quad(SOLID, VfxBlend.SOLID, a, b, c, d, skin * .25f + .002f, .502f, skin * .25f + .248f, .748f, col, col); }
    private static Vector3f side(Vector3f t) { Vector3f r = v(t).cross(Math.abs(t.y) > .9f * t.length() ? v(1, 0, 0) : UP); return r.normalize(); }

    /** A four-sided cane along a path. th = a thorn on every th-th piece (0 = none). */
    private void tube(Path f, float t0, float t1, int n, int tile, float w0, float w1, float shade, int th) {
        Vector3f[] p = new Vector3f[n + 1]; Vector3f[][] q = new Vector3f[n + 1][4]; for (int i = 0; i <= n; i++) p[i] = f.at(Mth.lerp((float) i / n, t0, t1));
        Vector3f r = null;
        for (int i = 0; i <= n; i++) {
            Vector3f t = v(p[Math.min(n, i + 1)]).sub(p[Math.max(0, i - 1)]); if (t.lengthSquared() < 1e-9f) t.set(0, 1, 0); t.normalize();
            if (r == null) r = side(t); else { r.fma(-r.dot(t), t); if (r.lengthSquared() < 1e-6f) r = side(t); else r.normalize(); }   // the frame is carried along, so the cane never twists by itself
            Vector3f u = v(t).cross(r); float h = Mth.lerp((float) i / n, w0, w1) * .5f; q[i][0] = v(p[i]).fma(h, r).fma(h, u); q[i][1] = v(p[i]).fma(-h, r).fma(h, u); q[i][2] = v(p[i]).fma(-h, r).fma(-h, u); q[i][3] = v(p[i]).fma(h, r).fma(-h, u);
        }
        for (int i = 0; i < n; i++) {
            Vector3f m = mix(p[i], p[i + 1], .5f); float w = Mth.lerp((i + .5f) / n, w0, w1), v0 = 1 - Mth.clamp(p[i].distance(p[i + 1]) / (w * 2 + .01f), .2f, 1);
            for (int j = 0; j < 4; j++) { int k = (j + 1) % 4; float u = (j % 2) * .5f; quad(tile, q[i][j], q[i][k], q[i + 1][k], q[i + 1][j], m, u, v0, u + .5f, 1, shade); }
            if (th > 0 && i % th == th - 1) { int j = (i * 3 + n) % 4, k = (j + 1) % 4; Vector3f o = mix(q[i][j], q[i][k], .5f).add(mix(q[i + 1][j], q[i + 1][k], .5f)).mul(.5f), out = v(o).sub(m).normalize(), al = v(p[i + 1]).sub(p[i]).normalize(); thorn(o, v(o).fma(w * 1.15f, out).fma(w * .55f, al), al, v(al).cross(out), w * .42f, shade * 1.06f); }
        }
        if (w1 > .10f) quad(tile, q[n][0], q[n][1], q[n][2], q[n][3], p[n - 1], 0, 0, .5f, .5f, shade); if (w0 > .10f) quad(tile, q[0][0], q[0][1], q[0][2], q[0][3], p[1], 0, 0, .5f, .5f, shade);
    }
    /** a small pyramid on a cane */
    private void thorn(Vector3f o, Vector3f tip, Vector3f x, Vector3f y, float h, float shade) {
        Vector3f a = v(o).fma(h, x).fma(h, y), b = v(o).fma(-h, x).fma(h, y), c = v(o).fma(-h, x).fma(-h, y), d = v(o).fma(h, x).fma(-h, y);
        quad(THORN, a, b, tip, tip, o, 0, 0, 1, 1, shade); quad(THORN, b, c, tip, tip, o, 0, 0, 1, 1, shade); quad(THORN, c, d, tip, tip, o, 0, 0, 1, 1, shade); quad(THORN, d, a, tip, tip, o, 0, 0, 1, 1, shade);
    }
    /** a big four-sided thorn in three steps, a little bent */
    private void spike(Vector3f a, Vector3f b, float w, float bend, float shade) {
        Vector3f t = v(b).sub(a); float L = t.length(); if (L < .03f || w < .02f) return; t.div(L); Vector3f r = side(t), u = v(t).cross(r); Vector3f[] lo = null; Vector3f pl = null;
        for (int i = 0; i < 3; i++) { float x = i * .38f, h = w * .5f * (1 - .36f * i); Vector3f p = v(a).fma(x * L, t).fma(bend * L * x * (1 - x) * 4, u); Vector3f[] q = {v(p).fma(h, r).fma(h, u), v(p).fma(-h, r).fma(h, u), v(p).fma(-h, r).fma(-h, u), v(p).fma(h, r).fma(-h, u)};
            if (lo != null) for (int j = 0; j < 4; j++) { int k = (j + 1) % 4; quad(THORN, lo[j], lo[k], q[k], q[j], mix(pl, p, .5f), 0, 1 - i * .36f, 1, 1.36f - i * .36f, shade); }
            if (i == 2) for (int j = 0; j < 4; j++) { int k = (j + 1) % 4; quad(THORN, q[j], q[k], b, b, p, 0, 0, 1, .28f, shade); }
            lo = q; pl = p; }
    }
    /** a leaf folded along its rib */
    private void leaf(Vector3f a, Vector3f b, float w, float shade) {
        Vector3f t = v(b).sub(a); float L = t.length(); if (L < .03f || w < .02f) return; Vector3f s = side(t), n = v(s).cross(t).normalize(); if (n.y < 0) n.negate(); Vector3f m = mix(a, b, .55f).fma(-.10f * L, n), l = mix(a, b, .42f).fma(w * .5f, s).fma(w * .16f, n), r = mix(a, b, .42f).fma(-w * .5f, s).fma(w * .16f, n);
        quad(LEAF, a, l, b, m, null, 0, 0, 1, 1, shade); quad(LEAF, a, r, b, m, null, 0, 0, 1, 1, shade * .93f);
    }
    /** a petal: foot c, first half along d0, second half along d1 (that is its curl) */
    private void petal(int tile, Vector3f c, Vector3f d0, Vector3f d1, Vector3f s, float w, float L, boolean curl, float shade) {
        Vector3f a = v(c).fma(-w * .30f, s), b = v(c).fma(w * .30f, s);
        if (!curl) { quad(tile, a, b, v(c).fma(L, d0).fma(w * .5f, s), v(c).fma(L, d0).fma(-w * .5f, s), null, 0, 0, 1, 1, shade); return; }
        Vector3f m = v(c).fma(L * .55f, d0), x = v(m).fma(-w * .5f, s), y = v(m).fma(w * .5f, s); quad(tile, a, b, y, x, null, 0, .5f, 1, 1, shade * .92f); m.fma(L * .45f, d1); quad(tile, x, y, v(m).fma(w * .40f, s), v(m).fma(-w * .40f, s), null, 0, 0, 1, .5f, shade * 1.04f);
    }
    /** a rose of real petals looking along ax; w = its width, o = how far it is open; rich = with the third ring and the curl */
    private void bloom(Vector3f c, Vector3f ax, float w, float o, boolean rich, float shade) {
        if (w < .04f) return; boolean tiny = !rich && w / Math.max(1, c.length()) < (used < 700 ? .085f : .13f); o = cl(o); Vector3f n = v(ax).normalize(), x = side(n), y = v(n).cross(x); float roll = c.x * 0 + w * 7;
        float h = w * (.34f - .10f * o), q = w * .10f; Vector3f top = v(c).fma(h, n); Vector3f[] l = new Vector3f[4], u = new Vector3f[4]; for (int j = 0; j < 4; j++) { float a = roll + j * Mth.HALF_PI; Vector3f d = v(x).mul(Mth.cos(a)).fma(Mth.sin(a), y); l[j] = v(c).fma(q * 1.5f, d); u[j] = v(top).fma(q * 1.25f, d); }
        if (!tiny) for (int j = 0; j < 4; j++) quad(PETAL_IN, l[j], l[(j + 1) % 4], u[(j + 1) % 4], u[j], c, 0, 0, 1, 1, shade); quad(BUD, u[0], u[1], u[2], u[3], c, 0, 0, 1, 1, shade * 1.06f);
        for (int k = rich ? 0 : tiny ? 2 : 1; k < 3; k++) { int m = k == 0 ? 4 : 5; float an = (k == 0 ? .10f + .35f * o : k == 1 ? .18f + .72f * o : .26f + 1.10f * o), L = w * (.34f + .07f * k), pw = w * (.34f + .08f * k), r = w * (.06f + .035f * k), a2 = Math.min(1.72f, an + .25f + .55f * o);
            for (int j = 0; j < m; j++) { float a = roll + k * .7f + j * Mth.TWO_PI / m; Vector3f d = v(x).mul(Mth.cos(a)).fma(Mth.sin(a), y), s = v(x).mul(-Mth.sin(a)).fma(Mth.cos(a), y); petal(k == 2 ? PETAL_OUT : PETAL_IN, v(c).fma(r, d), v(n).mul(Mth.cos(an)).fma(Mth.sin(an), d), v(n).mul(Mth.cos(a2)).fma(Mth.sin(a2), d), s, pw, L, rich && k > 0, shade * (.86f + .09f * k)); } }
    }
    private boolean near(Vector3f c, float w) { return w / Math.max(1, c.length()) > (used < 550 ? .11f : .36f); }
    private static float fade(float k) { return sm(k * 1.15f); }

    // ---------------------------------------------------------------- the names the spells use
    /** a cane, vine or thick bundle along a path; solid things do not turn see-through, they grow thin instead */
    private void rope(Path f, float t0, float t1, int n, float[] art, float w0, float w1, float shade, float a) {
        float k = fade(a) * fade(al); if (t1 - t0 < .01f || k < .06f) return; w0 *= k; w1 *= k;
        if (art != BUNDLE) { tube(f, t0, t1, n, art == VINE ? TWIST : BARK, w0 * .40f, w1 * .40f, shade, 2); return; }
        final float r0 = w0 * .20f, r1 = w1 * .20f; Vector3f d = v(f.at(t1)).sub(f.at(t0)); Vector3f x = side(d.lengthSquared() < 1e-6f ? UP : d), y = v(d).normalize().cross(x); float turns = Math.max(2, d.length() / Math.max(.2f, w0 + w1) * 1.6f);
        for (int j = 0; j < 3; j++) { float o = j * Mth.TWO_PI / 3; tube(t -> { float u = (t - t0) / (t1 - t0), q = Mth.lerp(u, r0, r1), an = o + u * turns * 2.2f; return f.at(t).fma(Mth.cos(an) * q, x).fma(Mth.sin(an) * q, y); }, t0, t1, n, j == 1 ? TWIST : BARK, w0 * .30f, w1 * .30f, shade * (1 - .06f * j), 3); }
    }
    private void blade(float[] art, Vector3f a, Vector3f b, float w, float bias, float shade, float k) {
        float z = fade(k) * fade(al); if (z < .06f) return; Vector3f e = mix(a, b, z);
        if (art == LEAF1) leaf(a, e, w * z, shade); else if (art == BLADE) { leafBlade(a, e, w * .62f * z, shade); } else spike(a, e, w * .40f * z, art == CLAW ? .16f : .06f, shade);
    }
    /** the head of a spear: a thick diamond, four faces to the front and four to the back */
    private void leafBlade(Vector3f a, Vector3f b, float w, float shade) {
        Vector3f t = v(b).sub(a), s = side(t), n = v(s).cross(t).normalize(), m = mix(a, b, .34f); for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) { Vector3f e = v(m).fma((i * 2 - 1) * w, s), h = v(m).fma((j * 2 - 1) * w * .30f, n); quad(THORN, h, e, b, b, m, 0, 0, 1, .8f, shade); quad(LEAF, h, e, a, a, m, 0, 0, 1, 1, shade * .9f); }
    }
    private void stand(float[] art, Vector3f base, float w, float hh, float up01, float sway, boolean flip, float bias, float shade, float k) {
        float z = fade(k) * fade(al); if (up01 < .02f || w < .05f || z < .06f) return; up01 = Math.min(up01, 1.15f) * z; w *= Math.min(1, z * 1.3f);
        if (art == SPIKE) { float a = base.x * 3 + base.z; spike(v(base).add(0, -.08f, 0), v(base).add(sway + .12f * hh * Mth.cos(a), hh * up01, .12f * hh * Mth.sin(a)), w * .62f * Math.min(1, up01 * 1.6f), .07f, shade); return; }
        if (art == SPROUT) { Vector3f t = v(base).add(sway, hh * .62f * up01, 0); tube(u -> mix(base, t, u), 0, 1, 2, TWIST, w * .12f, w * .09f, shade, 0); for (int j = 0; j < 3; j++) { float a = j * 2.1f + .4f; leaf(v(base).add(0, hh * .12f, 0), polar(base, a, w * .5f * up01, hh * .42f * up01), w * .30f, shade); } bloom(t, UP, w * .62f * up01, .12f, true, shade * 1.05f); return; }
        bush(base, w, hh * up01, sway, flip, shade);
    }
    /** leaves, two canes and one small rose */
    private void bush(Vector3f base, float w, float hh, float sway, boolean flip, float shade) {
        float o = (flip ? 1.1f : 0) + w * 5; Vector3f b = v(base).add(0, hh * .20f, 0); boolean big = w / Math.max(1, base.length()) > .16f; int n = big ? 6 : 4;
        for (int j = 0; j < 3; j++) { float a = o + j * Mth.PI / 3, lx = Mth.cos(a) * w * .5f, lz = Mth.sin(a) * w * .5f; quad2(v(base).add(-lx, 0, -lz), v(base).add(lx, 0, lz), v(base).add(lx * 1.05f + sway, hh * .92f, lz * 1.05f), v(base).add(-lx * 1.05f + sway, hh * .92f, -lz * 1.05f), shade * (.84f + .07f * j)); }
        for (int j = 0; j < n; j++) { float a = o + j * 2.4f, q = w * (.42f + .20f * ((j * 5 % 7) / 6f)), y = hh * (.45f + .55f * ((j * 3 % 7) / 6f)); leaf(polar(b, a, w * .14f, hh * .14f), polar(base, a, q, y).add(sway, 0, 0), w * .24f, shade * (.90f + .04f * j)); }
        if (flip) bloom(polar(base, o, w * .10f, hh * .74f).add(sway, 0, 0), v(Mth.cos(o) * .5f, 1, Mth.sin(o) * .5f), w * .40f, .85f, false, shade * 1.05f); else spike(polar(base, o, w * .1f, hh * .2f), polar(base, o + .3f, w * .34f, hh * 1.0f).add(sway, 0, 0), w * .11f, .15f, shade);
    }
    /** petals and leaves tumble in space; knots, buds and giant roses are models too */
    private void face(float[] art, Vector3f c, float w, float roll, float squash, float bias, float shade, float k) {
        float z = fade(k) * fade(al); if (z < .06f || art == STAR) return; w *= z;
        if (art == PETAL || art == LEAF1) { float far = c.length(); w = Math.min(w * cl((far - .4f) / 3f), far * .035f); if (w < .02f) return; float a = roll * 1.7f, e = roll * 1.1f + 1; Vector3f d = v(Mth.cos(a) * Mth.cos(e), Mth.sin(e), Mth.sin(a) * Mth.cos(e)), s = side(d), n = v(s).cross(d); if (art == LEAF1) leaf(v(c).fma(-w * .8f, d), v(c).fma(w * .8f, d), w * .9f, shade); else petal(PETAL_OUT, v(c).fma(-w * .4f, d), d, v(d).mul(.55f).fma(.83f, n), s, w * .8f, w * .9f, true, shade); return; }
        if (art == KNOT) { knot(c, w, roll, shade); return; }
        for (int i = 0; i < 4; i++) if (art == GIANTS[i]) { bloom(v(c).add(0, -.12f * w, 0), v(c).negate().normalize().mul(i > 1 ? .10f : .40f).add(0, 1, 0), w * 1.05f, .10f + .30f * i, true, shade); if (i > 0) for (int q = 0; q < 2; q++) for (int j = 0; j < 9; j++) { float a = (j + q * .5f) * .698f + .3f, an = .55f + .20f * i + .22f * q, L = (.44f + .10f * q) * w; Vector3f d = v(Mth.cos(a), 0, Mth.sin(a)), b = v(c).add(0, -.12f * w, 0).fma(.10f * w, d); petal(q == 0 ? PETAL_IN : PETAL_OUT, b, v(d).mul(Mth.sin(an)).add(0, Mth.cos(an), 0), v(d).mul(Mth.sin(an + .42f)).add(0, Mth.cos(an + .42f), 0), v(-d.z, 0, d.x), .30f * w, L, true, shade * (.98f - .05f * q)); } return; }
    }
    /** a ball of three tangled canes full of thorns */
    private void knot(Vector3f c, float w, float roll, float shade) {
        for (int j = 0; j < 3; j++) { float o = roll + j * 1.05f; Vector3f n = v(Mth.cos(o * 2) * .8f, j == 1 ? 1 : .35f, Mth.sin(o * 2 + j)).normalize(), x = side(n), y = v(n).cross(x); float r = w * (.34f - .03f * j); tube(t -> { float a = t * Mth.TWO_PI + o; return v(c).fma(Mth.cos(a) * r, x).fma(Mth.sin(a) * r, y).fma(Mth.sin(a * 3) * w * .07f, n); }, 0, 1, 8, j == 1 ? TWIST : BARK, w * .17f, w * .17f, shade * (1 - .07f * j), 2); }
    }
    /** a rose that opens with o = 0..1 and looks away from the middle of the spell */
    private void rose(Vector3f c, float w, float o, float bias, float k) {
        float z = fade(k) * fade(al); if (o <= .01f || z < .06f) return; Vector3f ax = v(c).sub(hub); ax.y *= .5f; if (ax.lengthSquared() > 1e-4f) ax.normalize(); ax.add(0, .75f, 0); w *= .88f * back(o * 2.2f) * z; bloom(v(c).fma(-.05f * w, ax), ax, w, .15f + .85f * o, near(c, w), 1.03f);
    }

    private void light(int cell, Vector3f c, float size, float roll, int col) {
        if ((col >>> 24) < 3) return; float cs = Mth.cos(roll), sn = Mth.sin(roll); Vector3f x = v(ctx.camRight).mul(cs).fma(sn, ctx.camUp).mul(size / 2), y = v(ctx.camUp).mul(cs).fma(-sn, ctx.camRight).mul(size / 2);
        lightQ(cell, v(c).sub(x).sub(y), v(c).add(x).sub(y), v(c).add(x).add(y), v(c).sub(x).add(y), col, col);
    }
    private void lightQ(int cell, Vector3f a, Vector3f b, Vector3f c, Vector3f d, int lo, int hi) {
        float x = (cell % 2) * .5f + .002f, y = (cell / 2) * .5f + .002f; buf.quad(LIGHTS, VfxBlend.ADD, a, b, c, d, x, y, x + .496f, y + .496f, lo, hi);
    }
    /** a light picture lying flat (n = its normal) */
    private void flat(int cell, Vector3f c, Vector3f n, float r, float spin, int col) {
        if ((col >>> 24) < 3) return; VfxPose p = VfxPose.facing(c, n).spin(spin); lightQ(cell, p.point(-r, -r), p.point(r, -r), p.point(r, r), p.point(-r, r), col, col);
    }
    private void ribbon(int cell, Path f, float t0, float t1, int n, float hh, int col, float a) {
        Vector3f p = f.at(t0); for (int i = 0; i < n; i++) { Vector3f q = f.at(Mth.lerp((i + 1f) / n, t0, t1)); float u0 = (i % 3) / 3f, k0 = Mth.sin(Mth.PI * i / n), k1 = Mth.sin(Mth.PI * (i + 1f) / n); int c = al(col, a * (k0 + k1) / 2); float x = (cell % 2) * .5f + .002f, y = (cell / 2) * .5f + .002f;
            if ((c >>> 24) > 2) buf.quad(LIGHTS, VfxBlend.ADD, v(p).add(0, -hh * (.3f + k0), 0), v(q).add(0, -hh * (.3f + k1), 0), v(q).add(0, hh * (.3f + k1), 0), v(p).add(0, hh * (.3f + k0), 0), x + u0 * .496f, y, x + (u0 + 1 / 3f) * .496f, y + .496f, c, c); p = q; }
    }
    private static final Vector3f UP = new Vector3f(0, 1, 0);
    private void glow(Vector3f c, float s, int col, float k) { if (k > .01f) buf.billboard(ctx, GLOW, VfxBlend.ADD, c, s, 0, al(col, k)); }
    private void pool(Vector3f c, float r, int col, float k) { if (k > .01f) buf.plane(GLOW, VfxBlend.ADD, VfxPose.ground(v(c).add(0, .05f, 0)), r, al(col, k)); }
    private void runes(Vector3f c, float r, float spin, int col, float k) { if (k > .01f) buf.plane(RUNES, VfxBlend.ADD, VfxPose.ground(v(c).add(0, .06f, 0)).spin(spin), r, al(col, k)); }

    /** petals or leaves thrown out of a point: t = 0..1 of their life */
    private void burst(float[] art, Vector3f c, int n, float t, float r, float up, float size, int salt, Vector3f push) {
        if (t <= 0 || t >= 1) return; float e = cub(t);
        for (int k = 0; k < n; k++) {
            float a = Mth.TWO_PI * (k + h(k, salt)) / n, q = r * (.45f + .55f * h(k, salt + 1)) * e, y = up * (.3f + .7f * h(k, salt + 2)) * e - 1.5f * t * t;
            Vector3f p = polar(c, a, q, y); if (push != null) p.fma(e * (.5f + h(k, salt + 3)), push);
            face(art, p, size * (.7f + .6f * h(k, salt + 4)), age * (.15f + .2f * h(k, salt + 5)) + k, .35f + .65f * Math.abs(Mth.sin(age * .25f + k * 1.7f)), 0, 1, sm((1 - t) * 3));
        }
    }
    /** petals that float slowly round a place */
    private void drift(Vector3f c, int n, float r, float height, float size, float inward, float k) {
        for (int i = 0; i < n; i++) {
            float ph = (age * (.010f + .010f * h(i, 60)) + h(i, 61)) % 1f, q = r * (.3f + .7f * h(i, 62)) * (1 - inward * ph), a = h(i, 63) * Mth.TWO_PI + age * .02f + ph * (1.5f + 3 * inward);
            face(PETAL, polar(c, a, q, .3f + ph * height), size * (.7f + .6f * h(i, 64)), age * (.05f + .08f * h(i, 65)) + i, .35f + .65f * Math.abs(Mth.sin(age * .13f + i * 1.7f)), 0, 1, k * sm(ph * 7) * sm((1 - ph) * 5));
        }
    }
    /** the hit all thorn spells share: white flash, a star of thorns that shoots out, a ring, petals and leaves */
    private void hit(Vector3f c, float t, float s, Vector3f push) {
        if (t < 0 || t >= 1) return; float o = 1 - t; s *= 1.35f;
        for (int k = 0; k < 8; k++) { float a = k * .785f + h(k, 47), y = 1.4f * h(k, 48) - .5f, g = cub(t * 2.2f); Vector3f d = v(Mth.cos(a), y, Mth.sin(a)).normalize(); blade(k % 2 == 0 ? SPIKE : CLAW, v(c).fma(s * .9f * g * t, d), v(c).fma(s * (.5f + 1.35f * g), d), .42f * s * sm(o * 2.5f), 0, 1.1f, sm(o * 3)); }
        light(RING, c, s * (.6f + 1.6f * cub(t)), 0, al(WHITE, .9f * o * o)); light(FLASH, c, s * (1.9f + 1.9f * cub(t * 2)), .4f, al(VfxVertexBuffer.lerpColor(WHITE, warm, cl(t * 3)), sm(o * 1.3f) * (t < .5f ? 1 : o * 2))); glow(c, s * 2.6f, warm, .6f * o * o);
        face(STAR, c, s * 1.7f * cub(t * 3 + .15f), age * .06f, 1, -.6f, 1.1f, sm(o * 2.2f)); light(RING, c, s * (1 + 2.6f * cub(t)), 0, al(magic, .8f * o * o));
        burst(PETAL, c, 13, t, s * 2.0f, s * 1.4f, .26f * s, 40, push); burst(LEAF1, c, 5, t, s * 1.3f, s * 1.2f, .15f * s, 50, push);
    }
    /** a coil of cane that winds up at a point (the cast), axis = where it will go */
    private void coil(Vector3f c, Vector3f axis, float t, float s) {
        if (t <= 0 || t >= 1) return; VfxPose p = VfxPose.facing(c, axis); float k = sm(t * 4) * sm((1 - t) * 5), tight = 1.25f - .85f * t;
        for (int j = 0; j < 3; j++) { float o = j * Mth.TWO_PI / 3 + age * .5f; rope(u -> { float a = o + u * 4.2f, q = s * tight * (1 - .75f * u); return p.point(Mth.cos(a) * q, Mth.sin(a) * q).fma(-s * .5f * (1 - u), p.normal()); }, 0, cl(t * 2.5f), 5, CANE, .20f * s, .11f * s, 1, k); }
        flat(RING, v(c), axis, s * 1.6f * tight, age * .1f, al(magic, k * .8f)); glow(c, s * 2.2f, magic, k * .5f);
    }

    @Override
    public void render(VfxInstance inst, VfxRenderContext c, VfxVertexBuffer b) {
        in = inst; ctx = c; buf = b; age = inst.ageTicks(c.partialTick); D = Math.max(8, inst.duration); float n = com.newuniverse.nusmp.vfx.SolidSpells.natural(inst.shape); if (n > 0) { age *= n / D; D = n; } al = 1; dry = 0;
        tru = ((inst.color >> 16) & 255) > (inst.color & 255); magic = tru ? 0xFFFF4A6E : 0xFF38D8FF; warm = tru ? 0xFFB4FF6A : 0xFFFFE070;
        Vector3f F = c.rel(inst.from(c)), T = c.rel(inst.shape == VfxShape.BLOOM_LEAP ? inst.payload.to() : inst.to(c));      // the anchor of the leap stays where it bit
        own = F.x * F.x + F.z * F.z < .25f && F.y < 0 && F.y > -2.2f; facing = inst.followYaw(c);
        float s = Math.max(.3f, inst.power); skin = tru ? 1 : 0; used = 0; hub = v(F).add(0, .4f, 0);
        switch (inst.shape) {
            case BLOOM_STRIKE -> strike(F, T, s * 1.35f); case BLOOM_LASH -> lash(F, T, s); case BLOOM_SPIKES -> spikes(F, T, s); case BLOOM_JAVELIN -> javelin(F, T, s); case BLOOM_VINES -> vines(F, T, s);
            case BLOOM_CAGE -> cage(F, s); case BLOOM_WALL -> wall(F, T, s); case BLOOM_COAT -> coat(F, s); case BLOOM_LEAP -> leap(F, T, s); case BLOOM_GARDEN -> garden(F, s);
            case BLOOM_THICKET -> thicket(F, s); case BLOOM_SCENT -> scent(F, s); case BLOOM_WHIRL -> whirl(F, s); case BLOOM_HEAL -> heal(F, s); case BLOOM_SPEAR -> spear(own ? v(T).sub(F).cross(UP).normalize().mul(1.5f).add(F).add(0, -.9f, 0).lerp(T, .22f) : F, T, own ? s : s * 1.3f);
            case BLOOM_TREE -> tree(F, s); case BLOOM_ROSES -> roses(F, s); case BLOOM_QUEEN -> queen(F, T, s); case BLOOM_SEED -> seed(F, T, s); case BLOOM_GRAB -> grab(F, s); case BLOOM_STAR_THORN -> starThorn(F, T, s); case BLOOM_LAND -> land(F, s); case BLUE_ROSE_PARADISE -> paradise(F, Math.max(2, inst.power)); default -> { }
        }
    }

    /** the ground turns to roses: a pixel picture on a slightly bowl-shaped net, solid like a block */
    private void floor(Vector3f F, float R, float k, float bowl) {
        R *= fade(k); if (R < .3f) return; final int N = 6; Vector3f[][] p = new Vector3f[N + 1][N + 1];
        for (int i = 0; i <= N; i++) for (int j = 0; j <= N; j++) { float x = i * 2f / N - 1, z = j * 2f / N - 1, q = Mth.sqrt(x * x + z * z); p[i][j] = v(F).add(x * R, .13f + .03f * Mth.sin(age * .1f - q * 6) + rim(q, bowl), z * R); }
        for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) { int c = 0xFFB8B8C4; buf.quad(tru ? FLOOR_TRUE : FLOOR_BLUE, VfxBlend.SOLID, p[i][j + 1], p[i + 1][j + 1], p[i + 1][j], p[i][j], (float) i / N, (float) j / N, (i + 1f) / N, (j + 1f) / N, c, c); }
    }
    private static float rim(float q, float bowl) { float e = Mth.clamp((q - .5f) / .5f, 0, 1.2f); return bowl * e * e; }
    /** n roses that open one after another, small in the middle where people stand */
    private void field(Vector3f F, float R, int n, float from, float k) {
        for (int i = 0; i < n; i++) { float q = .14f + .80f * Mth.sqrt((i + .5f) / n), o = cl((age - from - q * 14 - i % 4) / 9f) * k, w = (.55f + .55f * q + .25f * h(i, 90)); if (o <= .02f) continue; Vector3f c = polar(F, i * 2.39996f, q * R, .10f + .12f * w + rim(q, bowlH)); hub = v(F).add(0, -2.5f, 0); rose(c, w, o, 0, k); }
    }
    private float bowlH;

    /** Blue Rose Paradise: a giant rose opens, the ground turns to blue roses, thorn arches close over it. */
    private void paradise(Vector3f F, float R) {
        skin = 2; float end = sm((age - D + 16) / 16f), k = 1 - end, grow = cub((age - 9) / 12f); bowlH = .35f; dry = end * .4f; int ice = 0xFFD8FFFF;
        runes(F, R * 1.24f * back(age / 9f), age * .012f, magic, .95f * k); pool(F, R * 1.5f, magic, .40f * k * cl(age / 9f));
        if (age < 12) { float t = age / 12, o = 1 - t; float hot = cl(1 - age / 6f); hot *= hot; light(FLASH, v(F).add(0, 1.6f, 0), R * (1.5f + t), 0, al(WHITE, hot * 1.4f)); light(FLASH, v(F).add(0, 1.6f, 0), R * (.9f + t), .4f, al(ice, hot * 1.4f)); pool(F, R * 1.7f, WHITE, o * o); pool(F, R * 1.1f, ice, o); flat(RING, v(F).add(0, .2f, 0), UP, R * 1.6f * cub(t), 0, al(ice, o)); flat(RING, v(F).add(0, .2f, 0), UP, R * cub(t), 0, al(magic, o)); }
        if (age < 14) { float op = sm((age - 2) / 9f), w = R * .72f * back(age / 7f) * sm((14 - age) / 4f); int g = Math.min(3, (int) (op * 3.99f)); face(GIANTS[g], v(F).add(0, 3.1f + .12f * w, 0), w, 0, 1, 0, 1.06f, 1); }
        burst(PETAL, v(F).add(0, 1, 0), 22, (age - 10) / 18f, R * 1.1f, 3.2f, .46f, 40, null);
        if (grow > 0) { floor(F, R * grow, k, bowlH); }
        for (int i = 0; i < 12; i++) { float a = i * Mth.TWO_PI / 12 + .13f, g = back((age - 14 - i % 4) / 8f) * k; stand(CLUMP0, polar(F, a, R * .95f, bowlH * .75f), 1.75f * g, 1.35f * g, 1, .05f * Mth.sin(age * .1f + i), i % 2 == 0, 0, 1, 1); }
        for (int i = 0; i < 6; i++) { float a = i * Mth.TWO_PI / 6 + .5f, g = cub((age - 5 - i * 1.4f) / 18f) * (1 - .9f * end), tall = 3.9f + 1.1f * h(i, 91), tw = i % 2 == 0 ? .7f : -.7f; if (g < .03f) continue; Path f = t -> polar(F, a + tw * t * t + .05f * Mth.sin(age * .07f + t * 3), R * (1.02f - .42f * t * t), tall * Mth.sin(t * 2.15f) + bowlH * .6f);
            rope(f, 0, g, 11, i % 3 == 0 ? BUNDLE : VINE, .95f, .42f, 1.02f, k); hub = v(F).add(0, 2, 0); rose(f.at(g), 1.15f, cl((age - 20 - i * 2) / 10f), 0, k); rose(f.at(g * .55f), .85f, cl((age - 24 - i * 2) / 10f), 0, k); }
        field(F, R, 44, 10, k);
        for (int j = 0; j < 2; j++) { float ph = ((age + j * 20) % 40) / 40; flat(RING, v(F).add(0, .35f + rim(ph, bowlH), 0), UP, R * 1.05f * ph, 0, al(magic, .8f * k * grow * (1 - ph))); }
        drift(F, 20, R, 4.8f, .36f, .25f, k * grow); for (int i = 0; i < 12; i++) { float ph = (age * .012f + h(i, 5)) % 1; glow(polar(F, h(i, 6) * 6.28f, R * h(i, 7), .5f + ph * 3.4f), .16f + .16f * h(i, 8), i % 3 == 0 ? WHITE : magic, .8f * k * grow * Mth.sin(ph * Mth.PI)); }
    }

    // ================================================================ the spells
    /** Briar Strike: one thick rope punches forward, a thorny knot first. */
    private void strike(Vector3f F, Vector3f T, float s) {
        Vector3f d = v(T).sub(F), n = v(d).normalize(), side = v(n).cross(UP).normalize(), up = v(side).cross(n); float go = cub((age - 5) / 6f), end = cl((age - 14) / (D - 14)); dry = end;
        coil(F, n, age / 7f, s * .7f); if (go <= 0) return;
        Path f = t -> v(F).fma(t, d).fma(.16f * s * Mth.sin(t * 13 - age * .5f) * Mth.sin(t * Mth.PI), side).fma(.16f * s * Mth.cos(t * 13 - age * .5f) * Mth.sin(t * Mth.PI) - end * end * 1.4f * Mth.sin(t * Mth.PI), up);
        if (end < .35f) rope(f, 0, go, 10, BUNDLE, .55f * s, .95f * s, 1, 1 - end * 2.8f);
        if (end > 0) for (int j = 0; j < 3; j++) { float o = j * Mth.TWO_PI / 3; rope(t -> f.at(t).fma(end * .7f * Mth.cos(o + t * 5), side).fma(end * .7f * Mth.sin(o + t * 5) - end * end * 1.2f, up), end * .7f, 1, 8, CANE, .22f * s, .26f * s, 1 - .3f * end, sm((1 - end) * 2.5f)); }
        Vector3f head = f.at(go); face(KNOT, head, s * (1.15f + .5f * cl(1 - (age - 11) / 4f) * cl(age - 10)), age * .35f, 1, -.8f, 1.08f, sm((1 - end) * 2)); glow(head, 2.4f * s, warm, .4f * (1 - end));
        if (go < 1) { light(RING, head, 1.8f * s, 0, al(WHITE, .5f)); flat(RING, f.at(go * .75f), n, .9f * s, 0, al(warm, .7f)); }
        for (int k = 0; k < 7; k++) { float t = (k + .5f) / 7, a = cl((go - t) * 3) * cl(1 - (age - 8) / 12f); face(LEAF1, f.at(t).fma((h(k, 1) - .5f) * 2.2f * (1 - a * .4f), side).fma((h(k, 2) - .3f) * 1.4f - .03f * age, up), .20f * s, age * .3f + k, .7f, 0, 1, a); }
        hit(T, (age - 11) / 11f, 1.15f * s, v(n).mul(1.2f));
    }

    /** Thorn Lash: an S curve runs along the whip, it snaps straight, and the petals fly back to the caster. */
    private void lash(Vector3f F, Vector3f T, float s) {
        Vector3f d = v(T).sub(F), n = v(d).normalize(), side = v(n).cross(UP).normalize(), up = v(side).cross(n); float go = cub((age - 3) / 6f), snap = sm((age - 7) / 2.5f), back = sm((age - 12) / (D - 12));
        coil(F, n, age / 5f, s * .55f); if (go <= 0) return; float A = (1 - snap) * 1.5f * s + .22f * s * (1 - back), curl = back;
        Path f = t -> v(F).fma(t * (1 - .55f * curl) * (1 - .18f * (1 - snap)), d).fma(A * Mth.sin(t * 7.5f - age * .85f) * t, side).fma(A * .55f * Mth.cos(t * 7.5f - age * .85f) * t + curl * 1.3f * Mth.sin(t * 9) * t, up);
        rope(f, 0, go * (1 - .5f * back), 16, CANE, .85f * s, .48f * s, 1.05f, 1 - back); Vector3f tip = f.at(go * (1 - .5f * back)); rose(tip, 1.35f * s, 1, -.5f, 1 - back);
        Path g = t -> f.at(t).fma(.45f * s * (1 - snap), side); if (snap < 1) for (int i = 0; i < 6; i++) { Vector3f a = f.at(go * i / 6f), b = f.at(go * (i + 1) / 6f), a2 = g.at(go * i / 6f), b2 = g.at(go * (i + 1) / 6f); lightQ(SCENT, a, b, b2, a2, al(magic, .55f * i / 6f), al(warm, .55f)); }
        float c = (age - 9) / 9f; hit(T, c, 1.35f * s, v(d).mul(-.32f)); if (c > 0 && c < 1) { flat(SLASH, v(T), v(ctx.camUp).cross(ctx.camRight).negate(), 3.0f * s * cub(c * 2), 2 + c, al(WHITE, sm((1 - c) * 1.4f))); burst(PETAL, T, 8, c, .8f, .8f, .24f * s, 70, v(d).mul(-.6f)); }
    }

    /** a solid five-point star with a raised middle on both sides */
    private void star(Vector3f c, Vector3f ax, float w, float roll, float shade) {
        if (w < .04f) return; Vector3f n = v(ax).normalize(), x = side(n), y = v(n).cross(x), f = v(c).fma(w * .17f, n), b = v(c).fma(-w * .17f, n); Vector3f[] p = new Vector3f[10];
        for (int i = 0; i < 10; i++) { float a = roll + i * Mth.PI / 5, r = w * (i % 2 == 0 ? .5f : .21f); p[i] = v(c).fma(Mth.cos(a) * r, x).fma(Mth.sin(a) * r, y); }
        for (int i = 0; i < 10; i++) { int j = (i + 1) % 10; quad(PETAL_OUT, p[i], p[j], f, f, c, 0, 0, 1, .7f, shade * (i % 2 == 0 ? 1.08f : .92f)); quad(PETAL_OUT, p[i], p[j], b, b, c, 0, 0, 1, .7f, shade * (i % 2 == 0 ? 1.08f : .92f)); }
    }
    /** Mixed magic, Star + Briar: a night briar that bears stars. Stars fall round the target, each bursts into thorns, and light ties them into one shape. */
    private void starThorn(Vector3f F, Vector3f T, float s) {
        skin = 3; magic = 0xFF9C8CFF; warm = 0xFFFFE9A0; Vector3f d = v(T).sub(F), n = v(d).normalize(), up = UP; float go = cub((age - 3) / 8f), end = cl((age - D + 14) / 14f), k = 1 - end; dry = end * .4f; Vector3f G = v(T).add(0, .1f - 1.2f * s, 0);
        coil(F, n, age / 5f, s * .55f); Path f = t -> v(F).fma(t, d).add(0, (1.5f * Mth.sin(t * Mth.PI) - .35f * t) * s, 0).add(0, .10f * Mth.sin(t * 14 + age * .3f), 0);
        if (go > 0) { rope(f, 0, go, 14, BUNDLE, .80f * s, .42f * s, 1.05f, k); for (int i = 0; i < 6; i++) { float t = (i + .8f) / 6.4f, o = back((go - t) * 5) * k; if (o > .02f) star(f.at(t).add(0, .30f * s * (i % 2 == 0 ? 1 : -.6f), 0), v(.35f * Mth.sin(i * 2f), .5f, 1), .66f * s * o, age * .05f + i, 1.12f); } }
        hit(T, (age - 10) / 9f, s, null); runes(G, 2.9f * s * back((age - 10) / 8f), age * .02f, magic, .9f * k); pool(G, 3.4f * s, magic, .4f * k * cl((age - 10) / 8f));
        for (int i = 0; i < 5; i++) {
            float a = i * Mth.TWO_PI / 5 + .3f, land = 17 + i * 2, t = (age - land + 8) / 8f; Vector3f p = polar(G, a, 2.0f * s, 0); if (t <= 0) continue;
            if (t < 1) { Vector3f q = v(p).add((1 - t) * 1.6f, 5.2f * (1 - t * t) + .3f, (1 - t) * -.8f); star(q, v(Mth.cos(age * .4f), .5f, Mth.sin(age * .4f)), .95f * s, age * .5f, 1.15f); ribbon(SCENT, u -> v(q).fma(u, v(.55f, 1.8f, -.28f)), 0, 1, 4, .22f * s, warm, .9f); glow(q, 1.6f * s, warm, .7f); continue; }
            float c = (age - land) / 9f, g = back(c * 3) * k; for (int j = 0; j < 5; j++) { float e = j * Mth.TWO_PI / 5 + i; blade(SPIKE, polar(p, e, .16f * s, -.1f), polar(p, e, .62f * s, (.95f + .35f * h(j, i)) * s * g), .44f * s, 0, 1.05f, g); }
            star(v(p).add(0, (1.05f + .10f * Mth.sin(age * .15f + i)) * s * g, 0), v(ctx.camRight).cross(ctx.camUp).add(.5f * Mth.sin(age * .09f + i), .3f, 0), .70f * s * g, age * .04f, 1.15f);
            if (c < 1) { flat(RING, v(p).add(0, .1f, 0), UP, 1.9f * s * cub(c), 0, al(WHITE, 1 - c)); light(FLASH, v(p).add(0, .5f * s, 0), 2.6f * s * (1 - c), i, al(WHITE, 1 - c)); burst(PETAL, p, 5, c, 1.3f * s, 1.4f * s, .22f * s, 90 + i * 7, null); }
        }
        float tie = cl((age - 27) / 6f) * k; if (tie > 0) for (int i = 0; i < 5; i++) { Vector3f a = polar(G, i * Mth.TWO_PI / 5 + .3f, 2.0f * s, 1.05f * s), b = polar(G, (i + 2) * Mth.TWO_PI / 5 + .3f, 2.0f * s, 1.05f * s); ribbon(SCENT, u -> mix(a, b, u), 0, tie, 4, .11f * s, i % 2 == 0 ? warm : magic, .95f * k); }
        drift(G, 8, 2.4f * s, 2.4f, .2f, 0, k * cl((age - 12) / 6f));
    }

    /** Thorn Spike Row: seven giant thorns, two ticks apart, each taller than the last. */
    private void spikes(Vector3f F, Vector3f T, float s) {
        Vector3f d = v(T).sub(F); d.y = 0; float crack = cub(age / 6f); dry = cl((age - D + 12) / 14f);
        rope(t -> v(F).fma(t, d).add(.12f * Mth.sin(t * 40), .06f, .12f * Mth.cos(t * 33)), 0, crack, 8, CANE, .35f * s, .22f * s, .8f, sm((D - age) / 8));
        if (age < 9) { Vector3f p = v(F).fma(crack, d).add(0, .2f, 0); light(FLASH, p, 1.4f * s, age, al(warm, .9f)); glow(p, 2, warm, .5f); }
        for (int k = 0; k < 7; k++) {
            float t0 = 4 + k * 2, up = back((age - t0) / 4f) * (1 - sm((age - (D - 16 + k * 1.3f)) / 6f)), hh = s * (1.5f + .28f * k); Vector3f p = v(F).fma((k + .8f) / 7.2f, d).add((h(k, 1) - .5f) * .3f, 0, (h(k, 2) - .5f) * .3f);
            stand(SPIKE, p, hh * .5f * 1.15f, hh * 1.1f, up, 0, k % 2 == 1, 0, 1.04f, 1); stand(SPIKE, v(p).add(.35f * (k % 2 == 0 ? 1 : -1), 0, .3f), hh * .26f, hh * .5f, up, 0, k % 2 == 0, -.1f, .95f, 1);
            stand(CLUMPS[k % 3], v(p).add(0, -.32f * s, 0), 1.35f * s * cl(up * 2), 1.2f * s, cl(up * 2), 0, false, -.25f, .95f, 1);
            float c = (age - t0) / 8f; if (c > 0 && c < 1) { flat(RING, v(p).add(0, .08f, 0), UP, s * (.4f + 1.1f * cub(c)), 0, al(warm, .8f * (1 - c))); light(FLASH, v(p).add(0, hh * .9f * up, 0), 1.3f * s * (1 - c), k, al(WHITE, 1 - c)); burst(k % 2 == 0 ? LEAF1 : PETAL, v(p).add(0, .3f, 0), 3, c, 1.0f * s, 1.9f * s, .20f * s, 20 + k * 6, v(d).mul(.06f)); }
        }
    }

    /** Thorn Javelin: a thrown thorn sticks; 20 ticks later a ball of briar bursts out of it. */
    private void javelin(Vector3f F, Vector3f T, float s) {
        Vector3f d = v(T).sub(F), n = v(d).normalize(); float grow = back(age / 5f), go = cl((age - 6) / 6f), pop = back((age - 32) / 5f), end = cl((age - D + 10) / 10f); dry = end;
        float L = 3.3f * s * grow; Vector3f tip = v(F).fma(1.1f * s, n).lerp(v(T).fma(.25f * s, n), go), tail = v(tip).fma(-L, n); float shake = age > 12 && age < 18 ? .12f * Mth.sin(age * 4) * (18 - age) / 6 : 0; tail.add(0, shake, 0);
        blade(SPIKE, tail, tip, 1.35f * s * grow, 0, 1.05f, 1 - end); for (int k = 0; k < 2; k++) blade(LEAF1, tail, v(tail).fma(-.75f * s, n).add(0, (k * 2 - 1) * .5f * s, 0), .42f * s, 0, 1, (1 - end) * grow); rose(v(tail).fma(.25f * s, n), .5f * s, grow, -.3f, 1 - end);
        if (age < 7) { coil(F, n, age / 7f, .6f * s); } if (go > 0 && go < 1) { flat(RING, v(tip).fma(-.4f, n), n, .7f * s, 0, al(warm, .9f)); flat(RING, v(tip).fma(-1.3f, n), n, 1.0f * s, 0, al(magic, .6f)); lightQ(SCENT, v(tail).fma(-3, n).add(0, -.3f, 0), v(tail).add(0, -.3f, 0), v(tail).add(0, .3f, 0), v(tail).fma(-3, n).add(0, .3f, 0), al(WHITE, .7f), al(WHITE, .7f)); }
        float c = (age - 12) / 8f; if (c > 0 && c < 1) hit(v(T), c, .55f * s, null);
        if (age > 14 && age < 33) { float p = .5f + .5f * Mth.sin(age * age * .035f); glow(T, 1.2f + p, magic, .3f + .5f * p); light(RING, T, 2.6f * s * (1 - ((age - 14) % 6) / 6), 0, al(magic, .6f)); }
        if (pop > 0) { for (int k = 0; k < 11; k++) { float a = k * 2.4f; Vector3f o = v(Mth.cos(a), .25f + 1.0f * h(k, 3), Mth.sin(a)).normalize(); rope(t -> v(T).fma(t * 3.0f * s * pop, o).add(0, -1.5f * t * t * s, 0), 0, 1, 5, CANE, .55f * s, .18f * s, 1, 1 - end); }
            face(KNOT, T, 2.3f * s * pop, .3f, 1, -.7f, 1.05f, 1 - end); for (int k = 0; k < 4; k++) rose(polar(T, k * 1.6f + .4f, 1.0f * s, .7f * s * Mth.sin(k * 2)), .95f * s, cl((age - 35 - k) / 7), -1.2f, 1 - end); hit(T, (age - 32) / 11f, 2.0f * s, null); }
    }

    /** Creeping Vines: one crawler per foe wriggles over the ground and winds up its legs. */
    private void vines(Vector3f F, Vector3f T, float s) {
        Vector3f d = v(T).sub(F); d.y = 0; Vector3f side = v(d).cross(UP).normalize(); float go = sm(age / 14f), tie = cub((age - 13) / 7f), end = cl((age - D + 14) / 14f); dry = end; Vector3f G = v(F).add(d);
        for (int j = 0; j < 2; j++) { float o = j * 2.6f; final int J = j; Path f = t -> v(F).fma(t, d).fma((.34f * s * Mth.sin(t * 11 + o - go * 5) + (J - .5f) * .25f) * (1 - .5f * t), side).add(0, .10f + .10f * Math.max(0, Mth.sin(t * 16 - age * .7f)) * (1 - tie), 0); rope(f, 0, go, 10, j == 0 ? VINE : CANE, .50f * s, .36f * s, .95f, 1 - end); if (j == 0 && tie <= 0) { Vector3f p = f.at(go); face(SPROUT, v(p).add(0, .3f, 0), .7f * s, .3f * Mth.sin(age), 1, -.3f, 1.1f, 1); glow(p, 1.3f, magic, .6f); } }
        for (int k = 0; k < 5; k++) { float t = (k + .5f) / 5; float up = back((go - t) * 5) * (1 - end); stand(k % 2 == 0 ? SPROUT : CLUMPS[k % 3], v(F).fma(t, d).fma((k % 2 - .5f) * .8f, side).add(0, -.12f, 0), .75f * s * up, .7f * s, up, 0, false, 0, 1, 1); }
        if (tie > 0) { float r = .46f - .06f * tie + .4f * end; for (int j = 0; j < 2; j++) { float o = j * Mth.PI; rope(t -> polar(G, o + t * 11, r * s * (1 + .15f * (1 - t)), .06f + t * 1.25f * s * (1 - end)), 0, tie, 14, CANE, .34f * s, .24f * s, 1.05f, 1 - end); }
            for (int k = 0; k < 4; k++) rose(polar(G, k * 1.7f, .55f * s, .25f + .3f * k * s), .55f * s, cl((age - 20 - k * 2) / 8f), -.2f, 1 - end); stand(CLUMP0, v(G).add(0, -.35f, 0), 1.5f * s * tie, 1.35f * s, 1, 0, false, -.4f, .95f, 1 - end);
            float c = (age - 15) / 9f; if (c > 0 && c < 1) { flat(RING, v(G).add(0, .5f, 0), UP, 1.6f * (1 - cub(c)) + .4f, 0, al(magic, 1 - c)); light(FLASH, v(G).add(0, .6f, 0), 1.8f, 0, al(WHITE, 1 - c)); burst(PETAL, v(G).add(0, .6f, 0), 7, c, 1.2f, 1.3f, .22f, 40, null); } }
        pool(G, 1.8f * s, magic, .35f * tie * (1 - end));
    }

    /** Bramble Cage: eight ribs close like fingers and knot at the top. */
    private void cage(Vector3f F, float s) {
        float up = cub(age / 9f), shut = VfxAnim.easeInOutSine(cl((age - 6) / 7f)), end = cl((age - D + 12) / 12f), R = 1.35f * s, H = 2.75f * s; dry = end; al = 1 - end * end;
        runes(F, R * 1.9f * back(age / 7f), age * .02f, magic, .8f * (1 - end)); pool(F, R * 2.2f, magic, .4f * (1 - end));
        for (int k = 0; k < 8; k++) { float a = k * Mth.TWO_PI / 8, op = 1 - shut + end * 1.3f; rope(t -> polar(F, a, R * (.55f + .55f * Mth.sin(Math.min(1, t * 1.25f) * Mth.HALF_PI)) * Mth.lerp(shut * (1 - end), 1 + t * .55f, t < .45f ? 1 : Mth.sqrt(Math.max(0, 1 - (t - .45f) * (t - .45f) / .3025f))) + op * t * .5f, H * Mth.sin(t * Mth.HALF_PI) * (1 - .55f * end * t)), 0, up, 6, k % 2 == 0 ? VINE : CANE, .42f * s, .26f * s, 1, 1); }
        for (int j = 0; j < 2; j++) { final int J = j; float w = cl((age - 9 - j * 2) / 7f), y = H * (.30f + .32f * j), r = R * (1.10f - .08f * j) + end * .8f; rope(t -> polar(F, t * Mth.TWO_PI + J, r + .07f * Mth.sin(t * 25), y + .12f * Mth.sin(t * 19 + J) - end * y), 0, w, 14, CANE, .30f * s, .30f * s, 1.05f, 1); }
        for (int k = 0; k < 6; k++) stand(CLUMPS[k % 3], polar(F, k * 1.05f, R * 1.05f, -.35f), 1.2f * s * up, 1.05f * s, 1, 0, k % 2 == 0, 0, .95f, 1);
        for (int k = 0; k < 5; k++) rose(polar(F, k * 1.257f + .3f, R * 1.12f, H * (.34f + .07f * (k * 2 % 5))), .6f * s, cl((age - 14 - k * 2) / 9f), -.2f, 1);
        Vector3f top = v(F).add(0, H * .98f * (1 - end * end), 0); float k = back((age - 12) / 4f); face(KNOT, top, .95f * s * k, 0, 1, -.2f, 1.05f, 1); rose(v(top).add(0, .30f * s, 0), 1.15f * s, cl((age - 14) / 8f), -.6f, 1); hit(top, (age - 13) / 9f, .9f * s, null);
    }

    /** Bleeding Thorn Wall: a woven wall across the path (from = middle, to = straight ahead). */
    private void wall(Vector3f F, Vector3f T, float s) {
        Vector3f n = v(T).sub(F); n.y = 0; n.normalize(); Vector3f x = v(n).cross(UP).normalize(); float W = 7.4f * s, end = cl((age - D + 16) / 16f); dry = end * .8f; float fr = 1;
        java.util.function.BiFunction<Float, Float, Vector3f> at = (u, z) -> v(F).fma(u * W / 2, x).fma(z - 1.1f * u * u, n); java.util.function.Function<Float, Float> top = u -> 3.0f * s * (1.04f - .30f * u * u + .05f * Mth.sin(u * 11));
        hub = v(F).fma(-4, n);
        for (int L = 0; L < 2; L++) for (int i = 0; i < 13; i++) { float u = (i + .5f) / 13 * 2 - 1, up = Math.min(1.05f, back((age - 2 - Math.abs(u) * 6 - L) / 8f)) * (1 - sm(end * 1.6f - .5f * (1 - Math.abs(u)))); if (up < .03f) continue; float lean = (L == 0 ? .16f : -.16f) + .05f * Mth.sin(i * 5), z = (L == 0 ? -.22f : .16f); final int I = i;
            tube(t -> at.apply(Mth.clamp(u + lean * (t - .3f) * 1.6f, -1, 1), z + .14f * Mth.sin(t * 9 + I * 2)).add(0, top.apply(u) * up * t - .1f, 0), 0, 1, 5, i % 2 == 0 ? BARK : TWIST, .27f * s, .13f * s, L == 0 ? .82f : 1, 2); }
        for (int i = 0; i < 22; i++) { float u = (i * 7 % 22 + .5f) / 11 - 1, y = .12f + .80f * h(i, 12), up = back((age - 6 - Math.abs(u) * 6) / 7f) * (1 - end); if (up < .05f) continue; Vector3f p = at.apply(u, .05f).add(0, top.apply(u) * y, 0); leaf(p, v(p).fma((.45f + .2f * h(i, 13)) * up * (i % 3 == 0 ? -1 : 1), n).add((h(i, 14) - .5f) * .8f, .35f * up, 0), .60f * up, 1); }
        for (int j = 0; j < 3; j++) { final int J = j; float g = cub((age - 6 - j * 2) / 10f) * (1 - end); Path f = t -> { float u = (t * 2 - 1) * (1.04f - .05f * J); return at.apply(u, fr * (.35f + .18f * Mth.sin(t * 17 + J * 2))).add(0, (top.apply(u) * (1.02f - .33f * J) + .20f * Mth.sin(t * 14 + J * 2.3f)) * Math.min(1, 9 * Math.min(t, 1 - t) + .05f), 0); }; rope(f, .5f - g / 2, .5f + g / 2, 12, j == 0 ? BUNDLE : VINE, .62f * s, .62f * s, 1.1f, 1); }
        for (int k = 0; k < 13; k++) { float u = (k + .5f) / 13 * 2 - 1, up = back((age - 9 - Math.abs(u) * 6) / 5f) * (1 - end), y = k % 2 == 0 ? .93f : .25f + .4f * h(k, 3); Vector3f p = at.apply(u, .3f * fr).add(0, top.apply(u) * y, 0); if (up > .02f) blade(SPIKE, p, v(p).fma((k % 2 == 0 ? .35f : 1.0f) * s * up * fr, n).fma((u * .8f + (h(k, 4) - .5f) * .5f) * s * up, x).add(0, (k % 2 == 0 ? 1.15f : .65f) * s * up, 0), .62f * s, k % 2 == 0 ? .05f : -.4f, 1.12f, 1); }
        for (int k = 0; k < 9; k++) { float u = ((k + .5f) / 9 * 2 - 1) * 1.08f; stand(CLUMPS[k % 3], at.apply(u, .5f * fr).add(0, -.4f, 0), 1.9f * s * back((age - 5 - Math.abs(u) * 6) / 7f) * (1 - end * .7f), 1.6f * s, 1, .04f * Mth.sin(age * .1f + k), k % 2 == 0, -.3f, 1.05f, 1 - end); }
        for (int k = 0; k < 6; k++) { float u = (k + .5f) / 6 * 2 - 1; rose(at.apply(u, .55f * fr).add(0, top.apply(u) * (.55f + .38f * h(k, 6)), 0), 1.05f * s, cl((age - 15 - k) / 9f), -.5f, 1 - end); }
        float open = cl(1 - (age - 2) / 14f); if (open > 0) for (int k = 0; k < 5; k++) { float u = (k - 2) / 2f * cub(age / 9f); light(FLASH, at.apply(u, 0f).add(0, .4f, 0), 2.6f * s * open, k, al(warm, open)); flat(RING, at.apply(u, 0f).add(0, .1f, 0), UP, 1.4f * (1 - open), 0, al(magic, open)); }
        pool(F, W * .62f, magic, .30f * (1 - end)); for (int k = 0; k < 6; k++) { float ph = (age * .03f + h(k, 8)) % 1, u = h(k, 9) * 2 - 1; face(PETAL, at.apply(u, .6f * fr).add(0, top.apply(u) * (.9f - .85f * ph * ph), 0), .13f * s, 0, 1.5f, -.6f, .8f, sm(ph * 6) * sm((1 - ph) * 5) * (1 - end)); } drift(F, 8, W * .5f, 3, .24f, 0, 1 - end);
    }

    /** Thorn Reflect: three tilted rings of cane turn round the body (from = the feet of the wearer). */
    private void coat(Vector3f F, float s) {
        float end = cl((age - D + 14) / 14f), in01 = cl(age / 10f); dry = end;
        for (int j = 0; j < (own ? 2 : 3); j++) { float w = cub((age - j * 2) / 9f), til = (j - 1) * .5f, y = (.55f + .45f * j) * s, r = (.95f - .10f * Math.abs(j - 1) + .5f * end) * s, sp = age * (.06f + .02f * j) * (j % 2 == 0 ? 1 : -1);
            Path f = t -> { float a = t * Mth.TWO_PI + sp; return polar(F, a, r, y + Mth.cos(a - sp * .4f) * til * .55f + .05f * Mth.sin(a * 5) - end * y); }; rope(f, 0, w, 14, j == 1 ? VINE : CANE, .34f * s, .34f * s, 1.05f, 1 - end); for (int k = 0; k < 3; k++) if (w > (k + .5f) / 3) rose(f.at((k + .5f) / 3), .52f * s, cl((age - 8 - k * 2 - j * 2) / 8f), -.12f, 1 - end); }
        if (age < 14) for (int k = 0; k < 3; k++) { float o = k * 2.1f; rope(t -> polar(F, o + t * 5 + age * .1f, .62f * s, t * 1.9f * s), Math.max(0, in01 * 1.6f - .8f), cl(in01 * 1.6f), 8, CANE, .22f * s, .16f * s, 1, 1 - cl((age - 9) / 5)); }
        runes(F, 1.7f * s * back(age / 6f), age * .03f, magic, .55f * (1 - end)); pool(F, 1.9f * s, magic, .35f * (1 - end)); if (age < 12) flat(RING, v(F).add(0, .1f + 1.9f * in01, 0), UP, 1.3f * s, 0, al(magic, 1 - age / 12)); burst(LEAF1, v(F).add(0, 1, 0), 9, end, 1.3f, .4f, .2f, 40, null); drift(F, 5, 1.2f * s, 2.1f, .16f, 0, 1 - end);
    }

    /** Briar Leap: the vine stays tight between hand and anchor, goes slack on landing, and thorns kick out (from follows the player). */
    private void leap(Vector3f F, Vector3f T, float s) {
        Vector3f d = v(T).sub(F); float go = cub(age / 5f), slack = sm((age - 16) / 8f), end = cl((age - 20) / (D - 20)); float len = d.length(); dry = end * .7f; Vector3f n = v(d).normalize();
        coil(F, n, age / 5f, .5f * s); if (len > .4f) { Path f = t -> v(F).fma(t, d).add(0, -slack * Math.min(1.6f, len * .3f) * 4 * t * (1 - t) + .10f * (1 - slack) * Mth.sin(t * 20 + age * 2) * (1 - cl((age - 5) / 5f)), 0); rope(f, 0, go, 14, VINE, .42f * s, .62f * s, 1.05f, 1 - end); for (int k = 0; k < 3; k++) if (go > .3f + .25f * k) rose(f.at(.3f + .25f * k), .75f * s, 1, -.2f, 1 - end); if (age > 4 && age < 9) lightQ(SCENT, f.at(0).add(0, -.25f, 0), f.at(1).add(0, -.25f, 0), f.at(1).add(0, .25f, 0), f.at(0).add(0, .25f, 0), al(WHITE, (9 - age) / 5), al(WHITE, (9 - age) / 5)); }
        float g = back((age - 4) / 4f); face(KNOT, T, 1.05f * s * g, 0, 1, -.3f, 1.05f, 1 - end); for (int k = 0; k < 5; k++) { float a = k * Mth.TWO_PI / 5; rope(t -> polar(T, a, t * .95f * s, -.10f - .5f * t * t), 0, g, 3, CANE, .28f * s, .12f * s, 1, 1 - end); } hit(T, (age - 4) / 8f, .75f * s, null);
    }

    /** ... and where the player lands, sixteen ticks later, thorns kick out (from = their feet). */
    private void land(Vector3f F, float s) {
        float c = age / 12f; Vector3f G = v(F).add(0, .05f, 0); for (int k = 0; k < 12; k++) { float a = k * Mth.TWO_PI / 12, o = back(c * 3), q = (1.0f + .9f * o) * s; Vector3f p = polar(G, a, q, 0); blade(SPIKE, p, polar(p, a, 1.0f * s * o, 1.6f * s * o), .75f * s, 0, 1.05f, sm((1 - c) * 3)); }
            flat(RING, v(G).add(0, .1f, 0), UP, 4.6f * s * cub(c), 0, al(magic, 1 - c)); light(FLASH, v(G).add(0, .4f, 0), 5 * s * cl(1 - c * 2.2f), .3f, al(WHITE, 1 - c)); runes(G, 2.6f * s * back(c * 4), age * .05f, magic, sm((1 - c) * 2)); flat(RING, v(G).add(0, .1f, 0), UP, 3.2f * s * cub(c), 0, al(WHITE, 1 - c)); burst(PETAL, G, 18, c, 4 * s, 2.6f, .34f, 40, null); for (int k = 0; k < 6; k++) stand(CLUMPS[k % 3], polar(G, k * 1.047f, 1.5f * s, -.45f), 1.6f * s * back(c * 3) * sm((1 - c) * 4), 1.4f * s, 1, 0, k % 2 == 0, 0, 1, sm((1 - c) * 3));
    }

    /** Briar Garden: a slow whirlpool of thorn arms that turns inward. */
    private void garden(Vector3f F, float R) {
        float up = cub(age / 14f), end = sm((age - D + 16) / 16f), turn = -age * .035f - (1 - up) * 2; dry = end * .6f; float k = 1 - end; pool(F, R * 1.35f, magic, .55f * k);
        for (int j = 0; j < 7; j++) { float o = j * Mth.TWO_PI / 7 + turn; tube(t -> polar(F, o - t * 3.4f, R * (1.02f - .90f * t), .10f + .10f * Mth.sin(t * 21 + o)), 0, up, 11, j % 2 == 0 ? BARK : TWIST, .30f * k, .12f * k, .92f, 2); }
        for (int j = 0; j < 2; j++) flat(SLASH, v(F).add(0, .5f + .4f * j, 0), UP, R * (.95f - .3f * j) * up, turn * 2.4f + j * 2.5f, al(j == 0 ? magic : warm, .5f * k)); float ph = 1 - (age % 20) / 20; flat(RING, v(F).add(0, .3f, 0), UP, R * ph * 1.1f, 0, al(magic, .7f * k * Mth.sin(ph * Mth.PI)));
        for (int i = 0; i < 15; i++) { float a = i * 2.4f + turn * 1.2f, q = R * (.28f + .66f * h(i, 2)), g = back((age - 5 - q) / 6f) * k * (.75f + .25f * Mth.sin(age * .314f - q)); Vector3f p = polar(F, a, q, 0), t = polar(p, a - 2.2f, .55f * g, 1.15f * g); blade(SPIKE, p, t, .5f * g, 0, 1.05f, 1); }
        for (int i = 0; i < 12; i++) { float a = i * Mth.TWO_PI / 12 + turn, g = back((age - 8 - i % 3) / 7f) * k; stand(CLUMPS[i % 3], polar(F, a, R * .98f, -.3f), 1.5f * g, 1.3f, 1, .05f * Mth.sin(age * .1f + i), i % 2 == 0, 0, 1, 1); } for (int i = 0; i < 9; i++) rose(polar(F, i * 2.4f + turn * 1.3f, R * (.2f + .07f * i), .75f), .75f, cl((age - 14 - i * 2) / 12f), 0, k);
        for (int j = 0; j < 4; j++) { float o = j * Mth.HALF_PI + turn * 1.6f; rope(t -> polar(F, o - t * 2.6f, R * (1 - .86f * t), .35f + .55f * Mth.sin(t * Mth.PI)), 0, up, 8, VINE, .85f, .36f, 1.08f, k); } drift(F, 14, R, 2.4f, .26f, .8f, k);
    }

    /** Wild Rose Thicket: a head-high ring of rose bushes that hides whoever stands inside. */
    private void thicket(Vector3f F, float R) {
        float end = cl((age - D + 16) / 16f), k = 1 - sm(end * 1.6f - .6f); dry = sm(end * 2) * .8f; pool(F, R * 1.2f, warm, .30f * k);
        for (int j = 0; j < 2; j++) { int n = 16 - 2 * j; for (int i = 0; i < n; i++) { float a = Mth.TWO_PI * (i + .5f * j) / n, g = back((age - 2 - (i * 7 % n) * .5f - j * 3) / 9f) * k, w = (2.5f + .5f * h(i, j + 1)) * g; stand(CLUMPS[(i + j) % 3], polar(F, a, R * (1 - .13f * j), -.55f + .95f * j * g), w, (2.35f + .4f * h(i, j + 3)) * g, 1, .07f * Mth.sin(age * .09f + i), i % 2 == 0, 0, j == 0 ? 1 : .88f, 1); } }
        for (int i = 0; i < 9; i++) { float a = Mth.TWO_PI * (i + .3f) / 9, g = cub((age - 3 - i % 3 * 2) / 10f) * k; rope(t -> polar(F, a + t * .75f, R * (1.02f - .12f * Mth.sin(t * 3)), 3.3f * Mth.sin(t * 2.3f)), 0, g, 6, CANE, .40f, .18f, 1.08f, 1); rose(polar(F, a + .75f * g, R * 1.0f, 3.3f * Mth.sin(2.3f * g) + .1f), .8f, cl((age - 14 - i) / 8f) * (end > .15f ? 0 : 1), -.3f, 1); }
        for (int i = 0; i < 10; i++) rose(polar(F, i * .6283f + .2f, R * 1.10f, .8f + 1.1f * h(i, 9)), .85f, cl((age - 12 - i % 5 * 2) / 9f) * (end > .1f ? 0 : 1), -.6f, 1);
        burst(PETAL, v(F).add(0, 2.2f, 0), 26, cl((end - .08f) * 1.15f), R * 1.5f, 1.4f, .32f, 40, null); drift(F, 12, R * 1.15f, 3.6f, .24f, 0, k); float c = age / 12f; if (c < 1) flat(RING, v(F).add(0, .15f, 0), UP, R * 1.4f * cub(c), 0, al(warm, 1 - c));
    }

    /** Rose Scent: a rose opens in the hand and waves of scent roll out at head height. */
    private void scent(Vector3f F, float R) {
        float end = sm((age - D + 16) / 16f), k = 1 - end, op = sm(age / 11f); Vector3f p = v(F).add(0, 1.55f + .25f * op, 0); int pink = tru ? 0xFFFF7FB0 : 0xFF6FD0FF; int g = Math.min(3, (int) (op * 3.99f));
        face(GIANTS[g], p, 1.9f * back(age / 6f) * k, 0, 1, -.4f, 1.08f, 1); glow(p, 3.4f, pink, .5f * k); light(FLASH, p, 3.2f * cl(1 - Math.abs(age - 11) / 6f), .3f, al(WHITE, cl(1 - Math.abs(age - 11) / 6f)));
        for (int j = 0; j < 7; j++) { float o = j * Mth.TWO_PI / 7, hd = cub((age - 7 - j % 3) / 26f), tl = .55f * cl((age - 26 - j % 3 * 3) / 40f); final int J = j;
            ribbon(SCENT, t -> polar(F, o + t * 2.4f + age * .022f, .35f + R * .97f * t, 1.35f + (.45f + .5f * t) * Mth.sin(t * 7 + J * 1.9f - age * .13f) + .5f * t), tl, hd, 9, .80f, j % 2 == 0 ? pink : VfxVertexBuffer.lerpColor(pink, WHITE, .45f), .95f * k); }
        for (int j = 0; j < 9; j++) { float ph = (age * .016f + h(j, 21)) % 1; glow(polar(F, h(j, 22) * 6.28f + ph, R * h(j, 23) * op, 1.0f + 1.3f * h(j, 24)), 1.6f + 1.6f * h(j, 25), pink, .28f * k * op * Mth.sin(ph * Mth.PI)); }
        pool(F, R * 1.25f * op, pink, .55f * k); runes(F, R * back((age - 4) / 10f), age * .012f, pink, .75f * k); for (int j = 0; j < 2; j++) { float ph = ((age + j * 15) % 30) / 30; flat(RING, v(F).add(0, .12f, 0), UP, R * ph, 0, al(pink, .7f * k * (1 - ph))); } drift(F, 30, R * .9f, 3.4f, .40f, -.4f, op * k); burst(PETAL, p, 12, (age - 9) / 22f, 3, 1.2f, .28f, 40, null);
    }

    /** Briar Whirl: four whips like the arms of a pinwheel make one full turn. */
    private void whirl(Vector3f F, float R) {
        float t = cl((age - 3) / 11f), turn = Mth.TWO_PI * VfxAnim.easeInOutSine(t) * 1.15f, reach = sm(age / 6f) * (1 - sm((age - 14) / (D - 14))), k = sm((D - age) / 5f); Vector3f C = v(F).add(0, 1.0f, 0);
        for (int j = 0; j < 6; j++) { final int J = j; float o = j * Mth.TWO_PI / 6 + turn, y = j % 2 == 0 ? -.35f : .45f, r = R * (j % 2 == 0 ? 1.08f : .82f); Path f = u -> polar(C, o - u * 1.35f * (.4f + reach), .4f + (r - .4f) * u * reach, y * u + .28f * Mth.sin(u * 6 + J)); rope(f, 0, 1, 8, j % 2 == 0 ? BUNDLE : VINE, 1.0f, .50f, 1.08f, k); Vector3f tip = f.at(1); rose(tip, 1.25f, 1, -.3f, k); if (j % 2 == 0) for (int i = 1; i < 4; i++) rose(f.at(i * .24f), .6f, 1, -.2f, k); }
        light(FLASH, C, 6 * cl(1 - Math.abs(age - 7) / 5f), .2f, al(WHITE, cl(1 - Math.abs(age - 7) / 5f)));
        float w = sm(t * 5) * sm((1 - cl((age - 12) / 6f)) * 2); for (int j = 0; j < 4; j++) flat(SLASH, v(C).add(0, -.25f + .16f * j, 0), v(.10f * (j - 1.5f), 1, .08f).normalize(), R * (1.12f - .15f * j), -turn - j * Mth.HALF_PI, al(j % 2 == 0 ? WHITE : magic, w * (.95f - .12f * j)));
        float c = (age - 5) / 13f; if (c > 0 && c < 1) { flat(RING, v(F).add(0, .1f, 0), UP, R * 1.45f * cub(c), 0, al(magic, 1 - c)); burst(PETAL, C, 18, c, R * 1.5f, .9f, .30f, 40, null); burst(LEAF1, C, 12, c, R * 1.4f, 1.0f, .20f, 50, null); } pool(F, R * 1.3f, warm, .45f * w);
        if (age < 6) flat(RING, C, UP, 1.6f * (1 - age / 8f), 0, al(warm, .9f));
    }

    /** Healing Rose: one large rose opens and sends soft rings to everyone who stands by it. */
    private void heal(Vector3f F, float R) {
        float op = sm((age - 6) / 34f), born = back((age - 2) / 9f), end = sm((age - D + 18) / 18f), k = 1 - end, beat = .5f + .5f * Mth.sin(age * .314f); int soft = tru ? 0xFFFF8FB4 : 0xFF7FE4FF; Vector3f C = v(F).add(0, .75f + .35f * op, 0);
        rope(t -> v(F).add(.10f * Mth.sin(t * 4), t * (C.y - F.y), 0), 0, born, 3, VINE, .42f, .34f, 1, k); for (int j = 0; j < 6; j++) { float a = j * 1.047f + .3f; Vector3f p = polar(F, a, .15f, .08f); blade(LEAF1, p, polar(F, a, 1.25f * born, .42f + .1f * (j % 2)), .66f * born, 0, 1, k); }
        for (int j = 0; j < 5; j++) { float a = j * 1.257f; rope(t -> polar(F, a + t * 1.4f, 1.7f * t, .10f + .25f * Mth.sin(t * 6)), 0, sm((age - 6) / 16f), 5, CANE, .26f, .12f, 1, k); rose(polar(F, a + 1.4f, 1.7f, .22f), .6f, cl((age - 20 - j * 3) / 10f), 0, k); }
        float f = op * 3; int i0 = Math.min(3, (int) f), i1 = Math.min(3, i0 + 1); float w = (1.7f + .9f * op) * born * (1 + .04f * beat); face(GIANTS[i0], C, w, 0, 1, -.3f, 1.08f, k); if (f > i0) face(GIANTS[i1], C, w, 0, 1, -.32f, 1.08f, k * (f - i0));
        glow(C, 4.2f, soft, (.25f + .25f * beat) * op * k); pool(F, R * 1.15f, soft, .55f * op * k); runes(F, R * .98f * back((age - 3) / 10f), age * .01f, soft, .55f * k); for (int j = 0; j < 3; j++) { float ph = ((age + j * 14) % 42) / 42; flat(RING, v(F).add(0, .10f + .3f * ph, 0), UP, R * ph, 0, al(soft, .85f * op * k * (1 - ph))); }
        for (int j = 0; j < 18; j++) { float ph = (age * (.014f + .01f * h(j, 1)) + h(j, 2)) % 1; glow(polar(F, h(j, 3) * 6.28f + ph, R * h(j, 4), ph * 2.6f), .22f + .18f * h(j, 5), j % 3 == 0 ? WHITE : soft, .8f * op * k * Mth.sin(ph * Mth.PI)); } light(FLASH, C, 5 * cl(1 - Math.abs(age - 40) / 9f), .2f, al(WHITE, cl(1 - Math.abs(age - 40) / 9f))); drift(F, 9, R * .6f, 2.6f, .26f, 0, op * k); burst(PETAL, C, 14, cl(end), 2, 1.1f, .34f, 40, null);
    }

    /** Scarlet-Braided Beautiful Battle Spear: six strands race together into one great braid with a leaf blade, 16 blocks long. */
    private void spear(Vector3f F, Vector3f T, float s) {
        Vector3f d = v(T).sub(F), n = v(d).normalize(), side = v(n).cross(UP).normalize(), up = v(side).cross(n); float make = cl(age / 9f), go = cub((age - 9) / 6f), end = cl((age - 19) / (D - 19)); dry = end * .6f; Vector3f B = v(F).fma(-1.2f * s, n).fma(.35f * s, up);
        float L = 4.6f * s; Vector3f tip = v(B).fma(L * make, n).lerp(T, go), tail = v(B).lerp(v(F).fma(d.length() * .28f, n), go); Vector3f body = v(tip).sub(tail); float open = end * end * 1.4f;
        for (int j = 0; j < 3; j++) { float o = j * Mth.TWO_PI / 3 + age * .45f * (1 - end); rope(t -> { float a = o + t * (go > 0 ? 15 : 8), q = s * ((.26f + .10f * Mth.sin(t * Mth.PI)) + (1 - make) * 1.5f * (1 - t * .5f) + open * (1.2f - t)); return v(tail).fma(t, body).fma(Mth.cos(a) * q, side).fma(Mth.sin(a) * q - open * .8f, up); }, open * .4f, go > 0 ? .93f : .9f * sm(make * 1.6f), 15, BUNDLE, .62f * s, .62f * s, 1.03f, 1 - end); }
        for (int k = 0; k < 9; k++) { float t = .10f + .085f * k; if (make < t) continue; float a = k * 2.2f + age * .45f * (1 - end); rose(v(tail).fma(t, body).fma(Mth.cos(a) * (.52f + open) * s, side).fma(Mth.sin(a) * (.52f + open) * s, up), .82f * s, cl(make * 3 - t * 2), -.4f, 1 - end); }
        float bl = back((age - 4) / 5f); blade(BLADE, v(tip).fma(-.75f * s, n), v(tip).fma(1.9f * s * bl, n), 1.75f * s * bl, -.7f, 1.08f, 1 - end); glow(v(tip).fma(.5f, n), 4.2f * s, magic, .5f * (1 - end) * bl);
        if (age < 11) { runes(v(F).add(0, -1.45f, 0), 1.9f * s * back(age / 5f), age * .05f, magic, 1 - cl((age - 7) / 4f)); flat(RING, B, n, 2.0f * s * (1.2f - make * .8f), age * .1f, al(magic, .9f)); light(FLASH, tip, 2.6f * s * make, .3f, al(WHITE, .7f)); }
        if (go > 0 && age < 22) { float w = 1 - cl((age - 13) / 9f); for (int j = 0; j < 5; j++) flat(RING, v(F).fma(d.length() * (.18f + .19f * j) * Math.min(1, go * 1.2f), n), n, s * (.9f + .30f * j + (1 - w) * 1.3f), 0, al(j % 2 == 0 ? WHITE : magic, w * .85f)); for (int j = 0; j < 4; j++) { float a = j * Mth.HALF_PI + .5f; Vector3f o = v(side).mul(Mth.cos(a)).fma(Mth.sin(a), up).mul(.95f * s), q = v(o).normalize().mul(.45f * s); lightQ(SCENT, v(tail).add(o), v(tip).add(o), v(tip).add(o).add(q), v(tail).add(o).add(q), 0x00FFFFFF, al(WHITE, w)); } }
        hit(T, (age - 13) / 13f, 1.9f * s, v(n).mul(5)); burst(PETAL, T, 16, (age - 13) / 15f, 2.2f * s, 1.4f, .36f * s, 70, v(n).mul(4.5f));
    }

    /** Corpse-Hunting Briar Tree on one caught foe: roots, a cage of ropes, then a spire closes round it (from = its feet). */
    private void tree(Vector3f F, float s) {
        float root = cub(age / 10f), grab = cub((age - 5) / 9f), rise = cub((age - 20) / 9f), end = cl((age - D + 18) / 18f), sag = end * end; dry = end; al = sm((1 - end) * 2.2f); float shake = age > 20 && age < 34 ? .07f * Mth.sin(age * 5) : 0;
        buf.plane(GLOW, VfxBlend.ALPHA, VfxPose.ground(v(F).add(0, .04f, 0)), 3.4f * s * root, al(0xFF05060C, .85f * al)); runes(F, 2.5f * s * back(age / 8f), age * .015f, magic, .9f * al * (1 - .4f * rise));
        for (int k = 0; k < 7; k++) { float a = k * .8976f + .2f; final int J = k; rope(t -> polar(F, a + .5f * Mth.sin(t * 5 + J), 2.9f * s * t, .10f + .34f * s * Math.max(0, Mth.sin(t * 9 - age * .1f)) * (1 - t)), 0, root, 6, k % 2 == 0 ? VINE : CANE, .60f * s, .16f * s, .95f, 1); }
        for (int j = 0; j < 3; j++) { float o = j * Mth.TWO_PI / 3, H = Mth.lerp(rise, 1.7f, 3.1f) * s; rope(t -> polar(F, o + t * 7 + age * .02f, s * (Mth.lerp(rise, .62f, .85f) * (1 - .45f * t) + sag * .8f), H * t * (1 - .7f * sag)), 0, grab, 11, j == 0 ? BUNDLE : VINE, .52f * s, .32f * s, 1.05f, 1); }
        if (rise > 0) { float H = 6.6f * s * Math.min(1.04f, back(rise)) * (1 - .45f * sag); for (int j = 0; j < 6; j++) { float o = j * Mth.TWO_PI / 6; final int J = j; tube(t -> polar(F, o + t * 4.6f, s * ((1.02f + sag) * (float) Math.pow(1 - t, .75f) + .05f + .10f * Mth.sin(t * 12 + J)), H * t).add(shake * t + .8f * sag * t, 0, 0), 0, 1, 10, j % 2 == 0 ? BARK : TWIST, .46f * s * fade(al), .10f * s * fade(al), 1 - .03f * j, 2); }
            for (int k = 0; k < 6; k++) { float a = k * 1.047f + .5f, y = (2.5f + .55f * k) * s * rise; Path f = t -> polar(F, a + t * .5f, (.3f + 1.9f * Mth.sin(t * 2.0f)) * s, y + (1.3f * t - 2.6f * t * t) * s - sag * 2 * t); rope(f, 0, cub((age - 25 - k) / 8f), 5, CANE, .42f * s, .16f * s, 1.05f, 1); rose(f.at(.72f), .85f * s, cl((age - 32 - k * 2) / 9f), -.2f, 1); }
            for (int k = 0; k < 8; k++) { float a = k * Mth.TWO_PI / 8, g = back((age - 22) / 4f) * (1 - sag); blade(SPIKE, polar(F, a, 1.75f * s, .05f), polar(F, a, (1.75f - .95f * g) * s, 1.55f * g * s), .62f * s, 0, 1.05f, 1); } }
        for (int k = 0; k < 7; k++) stand(CLUMPS[k % 3], polar(F, k * .8976f, 1.35f * s, -.35f), 1.5f * s * root, 1.3f * s, 1, 0, k % 2 == 0, 0, .92f, 1); hit(v(F).add(0, 1.1f, 0), (age - 22) / 13f, 1.9f * s, null); float c = (age - 21) / 16f; if (c > 0 && c < 1) flat(RING, v(F).add(0, .12f, 0), UP, 4.2f * s * cub(c), 0, al(magic, 1 - c)); burst(LEAF1, v(F).add(0, 3.5f * s, 0), 12, cl(end * 1.1f), 2 * s, .6f, .24f, 50, null); drift(F, 9, 2.2f * s, 5 * s, .26f, 0, rise);
    }

    /** Rose Garden Bloom: the whole ground turns to roses under eight arches. */
    private void roses(Vector3f F, float R) {
        float up = cub((age - 4) / 20f), end = sm((age - D + 24) / 24f), k = 1 - end; pool(F, R * 1.5f, magic, .16f * k * cl(age / 10f)); runes(F, R * 1.12f * back(age / 10f), age * .006f, magic, .75f * k);
        floor(F, R * up, k, 0); hub = v(F).add(0, 1, 0);
        for (int i = 0; i < 8; i++) { float a = i * Mth.TWO_PI / 8 + .2f, w = .27f, g = cub((age - 12 - i * 1.6f) / 12f), fall = sm((end * 9 - i) / 2); if (g <= 0) continue; Path f = t -> { float b = a + (t * 2 - 1) * w; return polar(F, b, R * .97f, 3.9f * Mth.sqrt(Math.max(0, 1 - (t * 2 - 1) * (t * 2 - 1))) * (1 - .9f * fall)); }; rope(f, 0, g, 8, VINE, .62f, .62f, 1.05f, 1 - fall); for (int j = 0; j < 3; j++) if (g > .25f + .25f * j) rose(f.at(.25f + .25f * j), j == 1 ? 1.35f : 1.0f, cl((age - 22 - i * 1.6f - j * 2) / 9f), -.3f, 1 - fall); stand(CLUMPS[i % 3], polar(F, a - w, R * .97f, -.4f), 1.9f * g, 1.7f, 1, 0, false, -.2f, 1, 1 - fall); }
        for (int j = 0; j < 2; j++) { float ph = ((age + j * 20) % 40) / 40; flat(RING, v(F).add(0, .25f, 0), UP, R * 1.05f * ph, 0, al(magic, .7f * k * up * (1 - ph))); } drift(F, 30, R, 4.6f, .34f, .3f, k * up); float c = age / 14f; if (c < 1) light(FLASH, v(F).add(0, 1, 0), 6 * Mth.sin(c * Mth.PI), .2f, al(WHITE, 1 - c));
        field(F, R, 44, 6, k);
        for (int i = 0; i < 12; i++) { float ph = (age * .012f + h(i, 5)) % 1; glow(polar(F, h(i, 6) * 6.28f, R * h(i, 7), .3f + ph * 3), .3f + .3f * h(i, 8), i % 3 == 0 ? WHITE : magic, .7f * k * up * Mth.sin(ph * Mth.PI)); }
    }

    /** Queen of Briars: crown, leaf collar, skirt of braids and two rose whips (from = the feet of the wearer, to = where they look). */
    private void queen(Vector3f F, Vector3f T, float s) {
        Vector3f n = v(T).sub(F); n.y = 0; if (n.lengthSquared() < 1e-4f) n.set(0, 0, 1); n.normalize(); if (facing == facing) n.set(-Mth.sin(facing * Mth.DEG_TO_RAD), 0, Mth.cos(facing * Mth.DEG_TO_RAD)); Vector3f x = v(n).cross(UP); float yaw = (float) Math.atan2(n.z, n.x), w = cub((age - 3) / 14f), end = cl((age - D + 14) / 14f), k = sm((1 - end) * 2), lift = end * end * 1.6f, br = Mth.sin(age * .12f); Vector3f G = v(F).add(0, lift, 0);
        runes(F, 2.6f * s * back(age / 8f), age * .02f, magic, (.55f + .4f * cl(1 - age / 25f)) * k); runes(F, 1.5f * s * back(age / 6f), -age * .03f, warm, .5f * k); pool(F, 2.6f * s, magic, .5f * k);
        for (int L = 0; L < 3; L++) for (int j = 0; j < 9; j++) { float a = yaw + (j + .5f * (L % 2)) * Mth.TWO_PI / 9, g = back((age - 5 - (2 - L) * 3 - (j % 3)) / 9f), fl = .04f * Mth.sin(age * .1f + j * 1.3f + L); if (g < .02f) continue;
            float y0 = 1.08f - .27f * L, y1 = .72f - .33f * L, r0 = .30f + .14f * L, r1 = .56f + .22f * L + fl, sh = 1.06f - .10f * L; Vector3f si = v(-Mth.sin(a), 0, Mth.cos(a)), p0 = polar(G, a, r0 * s, y0 * s), p1 = polar(G, a, Mth.lerp(g, r0, r1) * s, Mth.lerp(g, y0, y1) * s); float w0 = (.15f + .06f * L) * s, w1 = (.25f + .09f * L) * s * g;
            Vector3f m = mix(p0, p1, .5f).add(Mth.cos(a) * .07f * s, .02f * s, Mth.sin(a) * .07f * s), a0 = v(p0).fma(-w0, si), b0 = v(p0).fma(w0, si), a1 = v(m).fma(-w1, si), b1 = v(m).fma(w1, si); w1 *= .82f; float z = fade(k); if (z < .1f) continue; p1.lerp(p0, 1 - z);
            quad(L == 1 ? PETAL_IN : PETAL_OUT, a0, b0, b1, a1, null, 0, .5f, 1, 1, sh * .95f); quad(L == 1 ? PETAL_IN : PETAL_OUT, a1, b1, v(p1).fma(w1, si), v(p1).fma(-w1, si), null, 0, .5f, 1, 0, sh * 1.03f); }
        for (int j = 0; j < 7; j++) { float a = yaw + (j + .25f) * Mth.TWO_PI / 7; Path f = t -> polar(G, a + t * .5f, (.24f + 1.10f * (float) Math.pow(t, 1.25f) * .92f) * s, (1.08f - 1.02f * t) * s); rope(f, 1 - w, 1, 4, CANE, .20f * s, .28f * s, 1.05f, k); rose(f.at(.95f), .44f * s, cl((age - 14 - j) / 7f), -.15f, k); if (j % 2 == 0) rose(f.at(.45f), .32f * s, cl((age - 18 - j) / 7f), -.2f, k); }
        for (int j = 0; j < 2; j++) { final int J = j; rope(t -> polar(G, yaw + t * Mth.TWO_PI + J * 3, .33f * s, (1.06f + .06f * Mth.sin(t * 12 + J * 3)) * s), 0, w, 8, VINE, .22f * s, .22f * s, 1.05f, k); }
        float cr = back((age - 14) / 7f) * fade(k); if (cr > .05f && !own) { tube(t -> polar(G, t * Mth.TWO_PI, .33f * s, (1.86f + .03f * Mth.sin(t * 25)) * s), 0, 1, 8, TWIST, .09f * s, .09f * s, 1.1f, 0); for (int j = 0; j < 8; j++) { float a = yaw + j * Mth.TWO_PI / 8; spike(polar(G, a, .33f * s, 1.86f * s), polar(G, a, .43f * s, (1.86f + (j % 2 == 0 ? .52f : .32f) * cr) * s), .11f * s, .08f, 1.1f); } hub = v(G).add(0, 1, 0); bloom(polar(G, yaw, .36f * s, 1.92f * s), v(n).add(0, .4f, 0), .30f * s * cr, .9f, true, 1.08f); }
        if (!own) for (int j = 0; j < 7; j++) { float u = (j - 3) / 3f, g = back((age - 10 - Math.abs(u) * 3) / 6f); Vector3f p = v(G).add(0, 1.30f * s, 0).fma(-.16f * s, n).fma(u * .30f * s, x), q = v(p).fma(-.34f * s, n).fma(u * .55f * s * g, x).add(0, (.86f - .30f * Math.abs(u)) * s * g, 0); blade(LEAF1, p, q, .40f * s * g, 0, .92f, k); }
        for (int j = 0; j < 2; j++) { float sg = j * 2 - 1; final int J = j; Path f = t -> v(G).add(0, (1.05f + .35f * Mth.sin(t * 5 + age * .13f + J) * t + .7f * t * (1 - t)) * s, 0).fma(sg * (.45f + 1.6f * t + .35f * Mth.sin(t * 6 - age * .15f)) * s, x).fma((.25f + .5f * t - 1.4f * t * t * (J == 0 ? 1 : .4f) + .4f * Mth.sin(t * 7 - age * .18f + J)) * s, n); float g = cub((age - 16 - j * 3) / 12f); rope(f, 0, g, 11, CANE, .36f * s, .22f * s, 1.08f, k); for (int i = 0; i < 4; i++) if (g > .35f + .2f * i) rose(f.at(Math.min(1, .35f + .216f * i)), (.42f + .06f * i) * s, cl((age - 24 - i * 2) / 7f), -.15f, k); }
        hit(v(G).add(0, 2.1f * s, 0), (age - 17) / 12f, 1.1f * s, null); if (age < 18) { float t = age / 18; for (int j = 0; j < 3; j++) flat(RING, v(F).add(0, .1f + 2.0f * cl(t * 1.4f - j * .15f) * s, 0), UP, (1.2f - .4f * t) * s, 0, al(magic, 1 - t)); } burst(PETAL, v(G).add(0, 1, 0), 16, end, 1.8f, 2.2f, .28f, 40, null); drift(F, 12, 1.9f * s, 2.8f, .22f, 0, k * w);
    }

    /** Sleeping Seed: it flies to its place and waits as a small glowing sprout. */
    private void seed(Vector3f F, Vector3f T, float s) {
        float go = cl(age / 9f), k = sm((D - age) / 6f), g = back((age - 9) / 8f), p = .5f + .5f * Mth.sin(age * .2f); if (go < 1) { Vector3f c = mix(F, T, go).add(0, 1.6f * 4 * go * (1 - go) * .5f, 0); face(GIANT0, c, .34f * s, age * .6f, 1, 0, 1, 1); glow(c, .9f, magic, .8f); for (int i = 1; i < 5; i++) { float t = Math.max(0, go - i * .06f); glow(mix(F, T, t).add(0, 3.2f * t * (1 - t), 0), .5f - .08f * i, magic, .5f - .1f * i); } return; }
        stand(SPROUT, v(T).add(0, -.10f, 0), .85f * s * g, .85f * s, 1, .03f * Mth.sin(age * .15f), false, 0, 1.05f + .1f * p, k); pool(T, .95f * s, magic, (.35f + .35f * p) * k); flat(RING, v(T).add(0, .08f, 0), UP, .85f * s * ((age % 30) / 30), 0, al(magic, .7f * k * (1 - (age % 30) / 30))); float c = (age - 9) / 8f; if (c < 1) { burst(LEAF1, T, 5, c, .6f, .7f, .12f, 40, null); flat(RING, v(T).add(0, .1f, 0), UP, 1.1f * c, 0, al(WHITE, 1 - c)); }
    }

    /** ... and when a foe steps near, hooked canes grab upward. */
    private void grab(Vector3f F, float s) {
        float up = back(age / 5f), shut = sm((age - 5) / 5f), end = cl((age - D + 10) / 10f); dry = end * .7f; float k = sm((1 - end) * 2);
        for (int j = 0; j < 9; j++) { float a = j * Mth.TWO_PI / 9; rope(t -> polar(F, a + t * .5f, s * (.25f + 1.15f * Mth.sin(t * 2.9f) * (1 - .30f * shut) + .55f * t * (1 - shut)), 2.5f * s * Mth.sin(t * 1.75f) * (1 - .6f * end)), 0, Math.min(1, up), 7, j % 3 == 0 ? VINE : CANE, .46f * s, .13f * s, 1.05f, k); }
        for (int j = 0; j < 10; j++) { float a = j * .628f; blade(j % 2 == 0 ? SPIKE : LEAF1, polar(F, a, .5f * s, 0), polar(F, a, 1.55f * s * up, (j % 2 == 0 ? .8f : .35f) * s * up), .42f * s, 0, 1, k); } for (int j = 0; j < 5; j++) rose(polar(F, j * 1.257f + .4f, 1.12f * s, (.8f + .28f * j) * s), .62f * s, cl((age - 9 - j) / 7f), -.3f, k); stand(CLUMP2, v(F).add(0, -.4f, 0), 1.8f * s * up, 1.5f * s, 1, 0, false, -.5f, 1, k);
        hit(v(F).add(0, .9f, 0), age / 11f, 1.6f * s, null); flat(RING, v(F).add(0, .1f, 0), UP, 3.0f * s * cub(age / 12f), 0, al(magic, 1 - age / 12)); pool(F, 2.4f * s, magic, .5f * k); drift(F, 5, 1.4f * s, 2.4f, .2f, 0, k);
    }
}
