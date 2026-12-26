package com.newuniverse.nusmp.vfx.client.layer;

import com.newuniverse.nusmp.vfx.MixParts;
import com.newuniverse.nusmp.vfx.client.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/**
 * The named spells of a mixed magic: what is seen is what the spell is called. One magic gives the idea (a thorn whip, a leaping beast, swords out of the ground), the other one is what it is made of or wears
 * (water that streams, clear ice, a clock, chains). Solid things come from BornMagicSolid; the materials (fire, water, ice, cloud, lightning) are pixel sprites and see-through faces from particle/mix_stuff.png.
 */
class BornMagicSpells extends BornMagicSolid {
    static final ResourceLocation STUFF = VfxTextures.byName("mix_stuff");
    static final int CLOUD = 16, SPLASH = 20, SPARK = 22, CLOCK = 23, HOT = 0xFFFFE7A0, STEEL = 0xFFDCE4F0, GOLD = 0xFFE8B84A, BONE = 0xFFD9D6B8, IRON = 0xFF8A8EA0, VINE = 0xFF3F7F3A, VIOLET = 0xFF8A5AE0, SOUL = 0xFF7AF0C8;
    /** what a magic is when it flows, clings or bursts */
    enum Stuff { FIRE, WATER, ICE, BOLT, STORM, GRAVITY, SOUL, TIME, STAR, THORN, EYE, CHAIN, BLADE, BEAST,
        /** any other magic (BornMagicForms): the one that gives the idea, and the partner */ OTHER_A, OTHER_B }

    static Stuff stuff(MixParts.Magic m) {
        return switch (m.id()) {
            case "FLAME" -> Stuff.FIRE; case "WATER" -> Stuff.WATER; case "ICE" -> Stuff.ICE; case "LIGHTNING" -> Stuff.BOLT; case "STORM" -> Stuff.STORM; case "GRAVITY" -> Stuff.GRAVITY; case "SOUL_CORPSE" -> Stuff.SOUL;
            case "TIME" -> Stuff.TIME; case "STAR" -> Stuff.STAR; case "BRIAR" -> Stuff.THORN; case "EYE" -> Stuff.EYE; case "CHAIN" -> Stuff.CHAIN; case "SWORD" -> Stuff.BLADE; case "BEAST" -> Stuff.BEAST; default -> null; };
    }

    boolean ice, ghost;
    /** Colours for magics that behave like fire, water or ice but are not (0 = the real thing). fluidU = the column of the tile for a liquid. */
    int fireTint, fluidTint, iceTint; float fluidU; int skin; boolean soft;
    // what BornMagicForms adds for the magics that have no Stuff of their own
    void prepare() { }
    boolean flows(Stuff m) { return false; }
    void attackOther(Vector3f F, Vector3f T, Stuff B) { }
    void areaOther(Vector3f C, float R, Stuff B) { }
    void dressOther(Stuff m, Path f, float w, float g, float len) { }
    void crestOther(Stuff m, Vector3f p, Vector3f ax, float size, float g, int k) { }
    void impactOther(Stuff m, Vector3f c, float t, float r) { }
    void escortOther(Stuff m, Path f, float head, float R, float k, float L) { }
    void roundOther(Stuff m, Vector3f C, float R, float k) { }

    // ---------------------------------------------------------------- materials
    static float rnd(int n, int salt) { return Mth.frac(Mth.sin(Math.floorMod(n, 521) * 12.9898f + salt * 78.233f) * 43758.547f); }
    float r(int n, int salt) { return rnd(n + (int) (seed & 63), salt); }

    /** Solid as before; or clear ice; or a see-through after-image. */
    @Override void quad(Vector3f a, Vector3f b, Vector3f c, Vector3f d, Vector3f in, float shade) {
        if (!ice && !ghost) { super.quad(a, b, c, d, in, shade); return; }
        Vector3f n = v(c).sub(a).cross(v(d).sub(b)), m = v(a).add(b).add(c).add(d).mul(.25f); if (n.lengthSquared() < 1e-10f || used >= MAX_QUADS) return; n.normalize(); if (in != null && n.dot(v(m).sub(in)) < 0) n.negate();
        skin++; boolean away = in != null && n.dot(m) > 0; if (away && (!ice || fluidU > 0)) return; used++; float k = shade * (.70f + .22f * n.y + .16f * n.x);
        if (ice && fluidU > 0) { int c0 = VfxVertexBuffer.lerpColor(VfxVertexBuffer.lerpColor(fluidTint, 0xFF08060E, fluidU > .8f ? .25f : .5f), VfxVertexBuffer.lerpColor(fluidTint, WHITE, .15f), cl(k * 1.1f - .12f)); float z = Mth.clamp(c.distance(a) * 13, 2, 13), u = fluidU * 256 + 2 + skin * 11 % 16, w = 97 + Mth.frac(age * .04f) * 32 + skin * 7 % 16; buf.quad(STUFF, VfxBlend.ALPHA, a, b, c, d, u / 256, w / 160, (u + z) / 256, (w + z) / 160, al(c0, .97f), al(c0, .97f)); return; }
        if (ice) { int c0 = iceTint == 0 ? VfxVertexBuffer.lerpColor(0xFF6FB4EE, WHITE, cl(k * 1.1f - .12f)) : VfxVertexBuffer.lerpColor(VfxVertexBuffer.lerpColor(iceTint, 0xFF100818, .35f), VfxVertexBuffer.lerpColor(iceTint, WHITE, .25f), cl(k * 1.1f - .12f)); float iu = iceTint == 0 ? 0 : 160 / 256f; buf.quad(STUFF, VfxBlend.ALPHA, a, b, c, d, iu + 33 / 256f, 97 / 160f, iu + 63 / 256f, 127 / 160f, al(c0, away ? .45f : 1), al(c0, away ? .45f : 1)); }
        else { int c0 = VfxVertexBuffer.lerpColor(0xFFA06414, 0xFFFFE08A, cl(k * 1.1f - .1f)); buf.quad(STUFF, VfxBlend.SOLID, a, b, c, d, 128.02f / 256, 96.02f / 160, 143.98f / 256, 111.98f / 160, c0, c0); }
    }

    void spr(int cell, VfxBlend bl, Vector3f c, float size, float roll, int col) {
        if (used >= MAX_QUADS || (col >>> 24) < 4 || size < .01f) return; used++; float cs = Mth.cos(roll) * size / 2, sn = Mth.sin(roll) * size / 2; Vector3f x = v(ctx.camRight).mul(cs).fma(sn, ctx.camUp), y = v(ctx.camUp).mul(cs).fma(-sn, ctx.camRight);
        float u = (cell % 8 * 32 + .3f) / 256, w = (cell / 8 * 32 + .3f) / 160; buf.quad(STUFF, bl, v(c).sub(x).sub(y), v(c).add(x).sub(y), v(c).add(x).add(y), v(c).sub(x).add(y), u, w, u + 31.4f / 256, w + 31.4f / 160, col, col);
    }
    /** a band of light between two points that always turns its broad side to the viewer */
    void streak(Vector3f a, Vector3f b, float w, VfxBlend bl, int ca, int cb) {
        if (used >= MAX_QUADS) return; Vector3f sd = v(b).sub(a).cross(mix(a, b, .5f)); if (sd.lengthSquared() < 1e-8f) return; used++; sd.normalize(w / 2);
        buf.quad(STUFF, bl, v(a).sub(sd), v(a).add(sd), v(b).add(sd), v(b).sub(sd), 66 / 256f, 100 / 160f, 94 / 256f, 118 / 160f, ca, cb);
    }

    /** a cut: pointed at both ends */
    void stroke(Vector3f a, Vector3f m, Vector3f b, float w, int c) { if (used >= MAX_QUADS) return; Vector3f sd = v(b).sub(a).cross(v(m)); if (sd.lengthSquared() < 1e-8f) return; used++; sd.normalize(w / 2); buf.quad(STUFF, VfxBlend.ALPHA, v(a), v(m).sub(sd), v(b), v(m).add(sd), 78 / 256f, 104 / 160f, 80 / 256f, 106 / 160f, c, c); }

    /** One billow of fire (tint 0) or of a wisp in a colour: life 0..1 */
    void billow(Vector3f c, float size, float life, int n, float k, int tint) {
        if (tint == 0) tint = fireTint;
        if (soft && tint != 0) { spr(CLOUD + Math.floorMod(n, 4), VfxBlend.ALPHA, c, size * 1.3f, (rnd(n, 8) - .5f) * .5f, al(VfxVertexBuffer.lerpColor(tint, WHITE, .25f * rnd(n, 9)), .92f * k * (life > .7f ? (1 - life) * 3.3f : 1))); return; }
        float turn = (rnd(n, 8) - .5f) * 1.6f, a = k * (life > .7f ? (1 - life) * 3.3f : 1); int f = Math.min(7, (int) (life * 8)) + (tint == 0 ? 0 : 8);
        spr(f, VfxBlend.ALPHA, c, size * 1.6f, turn, al(tint == 0 ? WHITE : tint, a)); if (life < .45f && n % 2 == 0) spr(f, VfxBlend.ADD, c, size, turn, al(tint == 0 ? HOT : tint, k * (.5f - life)));
    }
    /** Billows running along a path from tail to reach, swelling on the way; the oldest first. */
    void jet(Path f, float tail, float reach, float w0, float w1, float size, int count, float speed, float k, int tint) {
        float run = age * speed * count, part = Mth.frac(run);
        for (int i = count - 1; i >= 0; i--) {
            float t = (i + part) / count; if (t > reach || t < tail) continue; int n = Math.floorMod(Mth.floor(run) - i, 521); float w = Mth.lerp(t, w0, w1);
            billow(f.at(t).add((rnd(n, 1) - .5f) * w, (rnd(n, 2) - .5f) * w + t * t * size * .4f, (rnd(n, 3) - .5f) * w), size * (.35f + .75f * Mth.sqrt(t)) * (.7f + rnd(n, 4) * .6f), t, n, k, tint);
        }
    }
    /** Flames that lick up from a path that burns. */
    void burn(Path f, int n, float size, float k, int tint) {
        for (int i = 0; i < n; i++) { float life = Mth.frac(age * .09f + rnd(i, 21)), at = (i + rnd(i + Mth.floor(age * .09f + rnd(i, 21)) * 7, 22)) / n; billow(f.at(cl(at)).add((rnd(i, 23) - .5f) * size * .5f, size * (.15f + 1.1f * life), (rnd(i, 24) - .5f) * size * .5f), size * (1.05f - .55f * life), life, i, k, tint); }
    }
    /** Water that flows: a see-through skin with running waves. r = its radius along the way */
    interface Width { float at(float t); }
    void water(Path f, int n, Width r, float k, float len) {
        Vector3f[] lo = null; Vector3f pm = null, ref = null; float flow = Mth.frac(age * .085f) * 32;
        for (int i = 0; i <= n; i++) {
            float t = (float) i / n; Vector3f p = f.at(t), g = v(f.at(Math.min(1, t + .02f))).sub(f.at(Math.max(0, t - .02f))); if (g.lengthSquared() < 1e-9f) g.set(1, 0, 0); g.normalize(); ref = ref == null ? side(g) : ref.fma(-ref.dot(g), g).normalize(); Vector3f u = v(g).cross(ref); Vector3f[] hi = new Vector3f[6];
            for (int j = 0; j < 6; j++) { float a = j * Mth.TWO_PI / 6, q = r.at(t) * (1 + .16f * Mth.sin(t * len * 2.6f - age * .8f + j * 2.1f)); hi[j] = v(p).fma(Mth.cos(a) * q, ref).fma(Mth.sin(a) * q, u); }
            if (lo != null) for (int j = 0; j < 6; j++) { if (used >= MAX_QUADS) return; int w = (j + 1) % 6; Vector3f m = v(lo[j]).add(hi[w]).mul(.5f), out = v(m).sub(mix(pm, p, .5f)); if (out.dot(m) > 0) continue; used++; float lit = .80f + .35f * out.normalize().y; int c = al(fluidTint == 0 ? VfxVertexBuffer.lerpColor(0xFF6AA0E0, WHITE, cl(lit)) : VfxVertexBuffer.lerpColor(VfxVertexBuffer.lerpColor(fluidTint, 0xFF08060E, .45f), fluidTint, cl(lit)), fluidTint == 0 ? k : Math.min(1, k * 1.1f));
                float v0 = (96 + Mth.frac((i - 1) * .37f) * 0 + flow) / 160, v1 = v0 + 15 / 160f, u0 = fluidU + (j % 3) * 10.6f / 256, u1 = u0 + 10.4f / 256; buf.quad(STUFF, VfxBlend.ALPHA, hi[j], hi[w], lo[w], lo[j], u0, v0, u1, v1, c, c); }
            lo = hi; pm = p;
        }
    }
    void drops(Path f, int n, float wide, float size, float k) {
        for (int i = 0; i < n; i++) { float life = Mth.frac(age * .07f + rnd(i, 31)); Vector3f p = f.at(rnd(i, 32)).add((rnd(i, 33) - .5f) * wide * (1 + life * 2), wide * (1.4f * life - 2.6f * life * life), (rnd(i, 34) - .5f) * wide * (1 + life * 2)); s = 1; frame(p, UP, size * (1.2f - life) * k, 0); paint(LIT, fluidTint == 0 ? 0xFF7CC4FF : fluidU > .8f ? 0xFFFFA030 : fluidTint); box(0, 0, 0, .5f, .5f, .5f, .6f, 0, 1); }
    }
    /** a splash standing on a surface */
    void splash(Vector3f c, float size, float t, float k) { if (t <= 0 || t >= 1) return; spr(SPLASH + (t > .45f ? 1 : 0), VfxBlend.ALPHA, v(c).add(0, size * .42f * (1 - t * .4f), 0), size * (.7f + .5f * t), 0, al(fluidTint == 0 ? WHITE : fluidU > .8f ? 0xFFFF9A30 : VfxVertexBuffer.lerpColor(fluidTint, WHITE, .3f), k * sm((1 - t) * 3))); }

    /** a pointed crystal of clear ice */
    void crystal(Vector3f foot, Vector3f axis, float len, float wide) {
        Vector3f z = v(axis).normalize(), x = side(z), y = v(z).cross(x), tip = v(foot).fma(len, z), neck = v(foot).fma(len * .62f, z), in = v(foot).fma(len * .4f, z); ice = true; if (len < .02f) { ice = false; return; }
        for (int pass = 0; pass < 2; pass++) for (int j = 0; j < 4; j++) { float a = j * Mth.HALF_PI, b = a + Mth.HALF_PI; Vector3f p = v(x).mul(Mth.cos(a)).fma(Mth.sin(a), y), q = v(x).mul(Mth.cos(b)).fma(Mth.sin(b), y), out = v(p).add(q); boolean far = out.dot(v(in)) > 0; if (far != (pass == 0)) continue; float sh = j % 2 == 0 ? .82f : 1.12f;
            quad(v(foot).fma(wide * .7f, p), v(foot).fma(wide * .7f, q), v(neck).fma(wide, q), v(neck).fma(wide, p), in, sh); quad(v(neck).fma(wide, p), v(neck).fma(wide, q), tip, tip, in, sh * 1.12f); }
        ice = false;
    }
    /** crystals out of one foot */
    void shards(Vector3f foot, Vector3f axis, float size, int n, float g, int salt) {
        for (int i = 0; i < n; i++) { float a = i * 2.4f + salt, l = i == 0 ? 0 : .45f + .4f * r(i + salt, 1), q = back(g * 1.5f - i * .08f); if (q < .03f) continue; Vector3f z = v(axis).normalize(), x = side(z), y = v(z).cross(x), d = v(z).fma(l * Mth.cos(a), x).fma(l * Mth.sin(a), y); crystal(v(foot).fma(size * .12f * l, d), d, size * (i == 0 ? 1 : .5f + .3f * r(i + salt, 2)) * q, size * (i == 0 ? .17f : .12f)); }
        if (g > .6f) spr(SPARK, VfxBlend.ADD, v(foot).fma(size * .8f, v(axis).normalize()), size * .55f * Math.abs(Mth.sin(age * .35f + salt)), .4f, al(WHITE, .9f));
    }
    void mist(Vector3f c, float wide, float size, int n, float k, int col) {
        for (int i = 0; i < n; i++) { float life = Mth.frac(age * .03f + rnd(i, 41)), e = Mth.sin(Mth.PI * life) * k; Vector3f p = v(c).add((rnd(i, 42) - .5f) * wide * (1 + life), .06f * size + life * size * .5f, (rnd(i, 43) - .5f) * wide * (1 + life)); billow(p, size * (.35f + .3f * life), life * .8f, i, cl(col == SOUL ? e : e * .55f), col); }
    }

    /** Lightning: a crooked white-hot line with a coloured glow and side arms; it jumps to a new way every 2 ticks. */
    void zap(Vector3f a, Vector3f b, float w, int col, int arms, int salt) {
        int st = (int) (age / 2) * 13 + salt * 31, n = Mth.clamp((int) (v(b).sub(a).length() * 1.6f), 3, 12); Vector3f d = v(b).sub(a), z = v(d).normalize(), x = side(z), y = v(z).cross(x); float L = d.length(), amp = Math.min(.55f, .13f * L) * (w < .05f ? .8f : 1); Vector3f p = v(a);
        for (int i = 1; i <= n; i++) { float t = (float) i / n, e = i == n ? 0 : 1; Vector3f q = v(a).fma(t, d).fma((rnd(st + i, 1) - .5f) * 2 * amp * e, x).fma((rnd(st + i, 2) - .5f) * 2 * amp * e, y); streak(p, q, w * 5.5f, VfxBlend.ADD, al(col, .75f), al(col, .75f)); streak(p, q, w * 1.7f, VfxBlend.ALPHA, WHITE, WHITE); streak(p, q, w * 1.7f, VfxBlend.ALPHA, WHITE, WHITE);
            if (i <= arms && i < n) { Vector3f e1 = v(z).mul(.5f).fma(rnd(st + i, 3) * 2 - 1, x).fma(rnd(st + i, 4) * 2 - 1, y).normalize(L * .09f + .12f), m = v(q).add(e1), o2 = v(m).fma(.7f, e1).fma((rnd(st + i, 5) - .5f) * .3f, x); streak(q, m, w * 3, VfxBlend.ADD, al(col, .6f), al(col, .5f)); streak(q, m, w, VfxBlend.ALPHA, WHITE, WHITE); streak(m, o2, w * .7f, VfxBlend.ALPHA, WHITE, al(col, .3f)); }
            p = q; }
    }

    /** A heap of cloud, dark below and lit above, the far puffs first. */
    void cloud(Vector3f c, float rx, float ry, float rz, int n, float size, int low, int high, float k) {
        Vector3f[] p = new Vector3f[n]; Integer[] id = new Integer[n]; for (int i = 0; i < n; i++) { float a = i * 2.4f + age * .035f, q = Mth.sqrt((i + .5f) / n); p[i] = v(c).add(Mth.cos(a) * q * rx, (rnd(i, 51) - .5f) * 2 * ry * (1.1f - q * .7f), Mth.sin(a) * q * rz); id[i] = i; }
        java.util.Arrays.sort(id, (i, j) -> Float.compare(p[j].lengthSquared(), p[i].lengthSquared()));
        for (int i : id) { float up = cl((p[i].y - c.y) / Math.max(.05f, ry) * .5f + .5f); spr(CLOUD + i % 4, VfxBlend.ALPHA, p[i], size * (.8f + .5f * rnd(i, 52)) * k, .12f * Mth.sin(age * .1f + i), VfxVertexBuffer.lerpColor(low, high, up)); }
    }
    /** Rain: thin falling lines that burst on the ground. */
    void rain(Vector3f c, float R, float top, int n, float k, int col, boolean heavy) {
        for (int i = 0; i < n; i++) { float t = Mth.frac(age * (heavy ? .16f : .11f) + rnd(i, 61)); int turn = i + 37 * Mth.floor(age * (heavy ? .16f : .11f) + rnd(i, 61)); float a = rnd(turn, 62) * Mth.TWO_PI, q = Mth.sqrt(rnd(turn, 63)) * R; Vector3f g = v(c).add(Mth.cos(a) * q, 0, Mth.sin(a) * q); float y = top * (1 - t * 1.15f);
            if (y > 0) streak(v(g).add(.05f * y, y + .55f, 0), v(g).add(.05f * y, Math.max(0, y - .15f), 0), heavy ? .07f : .045f, VfxBlend.ALPHA, al(col, .25f * k), al(col, k)); else splash(g, heavy ? .42f : .30f, cl(-y / (top * .15f)) * .95f + .02f, k); }
    }

    // ---------------------------------------------------------------- things
    /** stands the frame at a point, looking forward, Y up */
    void pose(Vector3f p, Vector3f fwd, float size) { o.set(p); Z.set(fwd).normalize(); X.set(UP).cross(Z); if (X.lengthSquared() < 1e-4f) X.set(1, 0, 0); X.normalize(); Y.set(v(Z).cross(X)); s = size; }

    /** An eye: a ball with an iris that looks along a direction, and two lids that are shells round the ball. open 0..1 */
    void eye(Vector3f c, float r, Vector3f look, float open, int iris, int lid, boolean lashes) {
        if (r < .03f) return; pose(c, look, r); paint(EYE, 0xFFF6F0EC); int rn = r < .30f ? 5 : 7, bn = r < .30f ? 3 : 4; Vector3f[][] g = new Vector3f[3][8];
        for (int i = 0; i < 3; i++) for (int j = 0; j < 8; j++) { float a = .45f + i * .56f, q = j * Mth.PI / 4 + .39f; g[i][j] = P(Mth.sin(a) * Mth.cos(q), Mth.sin(a) * Mth.sin(q), Mth.cos(a)); }
        for (int i = 0; i < 2; i++) for (int j = 0; j < 8; j++) quad(g[i][j], g[i][(j + 1) % 8], g[i + 1][(j + 1) % 8], g[i + 1][j], c, 1.08f);
        disc(.62f, .86f, 8, IRIS, iris, 1.1f); disc(.44f, .93f, 8, IRIS, VfxVertexBuffer.lerpColor(iris, WHITE, .35f), 1.2f);
        paint(EDGE, 0xFF140A16); quad(P(0, .46f, .99f), P(.14f, 0, 1.02f), P(0, -.46f, .99f), P(-.14f, 0, 1.02f), c, .5f); paint(LIT, WHITE); quad(P(.16f, .34f, 1.01f), P(.32f, .34f, .99f), P(.32f, .18f, 1.01f), P(.16f, .18f, 1.03f), c, 1.2f);
        float up = .16f + 1.12f * open, dn = .10f + .72f * open; paint(MixParts.Surface.VEINS.ordinal(), lid);
        for (int h = -1; h <= 1; h += 2) { float e0 = h > 0 ? up : dn; e0 -= .22f * (1 - open); Vector3f[] lo = null; for (int i = 0; i <= bn; i++) { float a = Mth.lerp((float) i / bn, e0, Mth.PI) * h; Vector3f[] hi = new Vector3f[rn + 1]; for (int j = 0; j <= rn; j++) { float u = Mth.PI * j / rn, q = (i == 0 ? 1.16f : 1.10f); hi[j] = P(q * Mth.cos(u), q * Mth.sin(u) * Mth.sin(a), q * Mth.sin(u) * Mth.cos(a)); }
            if (lo != null) for (int j = 0; j < rn; j++) quad(lo[j], lo[j + 1], hi[j + 1], hi[j], c, i == 1 ? 1.12f : .92f); lo = hi; }
            Vector3f[] rim = new Vector3f[rn + 1], inn = new Vector3f[rn + 1]; for (int j = 0; j <= rn; j++) { float u = Mth.PI * j / rn, a = e0 * h; rim[j] = P(1.16f * Mth.cos(u), 1.16f * Mth.sin(u) * Mth.sin(a), 1.16f * Mth.sin(u) * Mth.cos(a)); inn[j] = P(1.02f * Mth.cos(u), 1.02f * Mth.sin(u) * Mth.sin(a), 1.02f * Mth.sin(u) * Mth.cos(a)); }
            for (int j = 0; j < rn; j++) quad(rim[j], rim[j + 1], inn[j + 1], inn[j], null, .75f);
            if (lashes) { int t = tile, cc = col; paint(EDGE, 0xFFE8C8A0); for (int j = 1; j < rn; j++) { Vector3f d = v(rim[j]).sub(c).normalize(), e = v(Y).mul(h).fma(1.1f, d); bar(rim[j], v(rim[j]).fma(r * .42f, e.normalize()), .09f, .01f, 3, 1.05f); } paint(t, cc); } }
    }
    void disc(float r, float z, int n, int tile, int col, float shade) { paint(tile, col); Vector3f m = P(0, 0, z + .05f); for (int i = 0; i < n; i += 2) { float a = i * Mth.TWO_PI / n, b = (i + 1) * Mth.TWO_PI / n, c = (i + 2) * Mth.TWO_PI / n; quad(m, P(r * Mth.cos(a), r * Mth.sin(a), z), P(r * Mth.cos(b), r * Mth.sin(b), z), P(r * Mth.cos(c), r * Mth.sin(c), z), o, shade); } }

    /** The rose of the briar, with an eye in it when the other magic is the eye. */
    void rose(Vector3f c, Vector3f look, float r, float open, boolean eye, int petals) {
        Vector3f z = v(look).normalize(), x = side(z), y = v(z).cross(x); s = 1; for (int ring = 0; ring < 2; ring++) for (int j = 0; j < 5; j++) { float a = j * 1.2566f + ring * .63f, w = (ring == 0 ? 1.95f : 1.5f) * r, l = .25f + .75f * open; Vector3f d = v(x).mul(Mth.cos(a)).fma(Mth.sin(a), y); paint(MixParts.Surface.PETALS.ordinal(), ring == 0 ? petals : VfxVertexBuffer.lerpColor(petals, WHITE, .22f)); s = 1; petal(v(c).fma(-.35f * r, z), v(c).fma(w * l, d).fma(r * (ring == 0 ? .1f : .55f) + r * (1 - l), z), 1.35f * r, 1); }
        if (eye) eye(c, r * .78f, look, open, 0xFFFF3A8A, 0xFFB0305A, false); else { paint(LIT, GOLD); frame(c, z, r, 0); ball(0, 0, 0, .34f, 0, 1); }
    }

    /** two canes wound round each other, with thorns and a few leaves */
    void cane(Path f, int n, float r0, float r1, float turns) { cane(f, n, r0, r1, turns, 2); }
    void cane(Path f, int n, float r0, float r1, float turns, int strands) {
        s = 1; Z.set(f.at(1)).sub(f.at(0)).normalize(); X.set(side(Z)); Y.set(v(Z).cross(X)); Vector3f x = v(X), y = v(Y);
        for (int k = 0; k < strands; k++) { float ph = k * Mth.PI; paint(MixParts.Surface.VEINS.ordinal(), k == 0 ? VINE : 0xFF5C8A34); Path g = t -> { float a = t * turns * Mth.TWO_PI + ph, q = Mth.lerp(t, r0, r1) * .9f; return f.at(t).fma(Mth.cos(a) * q, x).fma(Mth.sin(a) * q, y); }; tube(g, n, 4, r0, r1, 1, 1);
            for (int i = k; i < n; i += 2) { float t = (i + .5f) / n, a = i * 2.4f + ph; Vector3f p = g.at(t), d = v(x).mul(Mth.cos(a)).fma(Mth.sin(a), y).fma(.4f, Z), e = v(d).normalize(); float q = Mth.lerp(t, r0, r1); paint(EDGE, 0xFFD8C49A); bar(v(p).fma(q * .6f, e), v(p).fma(q * 3.6f, e), q * .75f, .005f, 4, 1.05f); if (i % 4 == 1) { paint(MixParts.Surface.MOSS.ordinal(), 0xFF5FA848); leaf(p, v(p).fma(-q * 5.5f, e).fma(q * 2, Z), q * 3.4f, 1); } } }
    }
    /** real links, every second one turned a quarter */
    void chain(Path f, int n, float size) {
        Vector3f p = f.at(0); for (int i = 1; i <= n; i++) { Vector3f q = f.at((float) i / n), z = v(q).sub(p); float L = z.length(); if (L < .01f) continue; z.normalize(); pose(mix(p, q, .5f), z, 1); Vector3f a = i % 2 == 0 ? v(X) : v(Y); float h = L * .66f, w = size * .5f, th = size * .15f; paint(MixParts.Surface.RUST.ordinal(), IRON);
            for (int g = -1; g <= 1; g += 2) { bar(v(o).fma(-h, z).fma(g * w, a), v(o).fma(h, z).fma(g * w, a), th, th, 3, 1); bar(v(o).fma(g * h, z).fma(-w, a), v(o).fma(g * h, z).fma(w, a), th, th, 3, 1.1f); } p = q; }
    }
    void clock(Vector3f c, Vector3f n, float r, float hour, float k) {
        if (r < .04f) return; pose(c, n, r); Vector3f a = P(-1, 1, .04f), b = P(1, 1, .04f), d = P(1, -1, .04f), e = P(-1, -1, .04f); boolean front = v(Z).dot(c) < 0; float u0 = 224.3f / 256, u1 = 255.7f / 256, w0 = 64.3f / 160, w1 = 95.7f / 160; used++;
        paint(MixParts.Surface.GLINT.ordinal(), GOLD); hoop(P(0, 0, 0), X, Y, 1.0f, 1.0f, .09f, 14, 1.05f); if (front) buf.quad(STUFF, VfxBlend.ALPHA, e, d, b, a, u0, w0, u1, w1, al(WHITE, k), al(WHITE, k)); else buf.quad(STUFF, VfxBlend.ALPHA, d, e, a, b, u0, w0, u1, w1, al(0xFF9A8868, k), al(0xFF9A8868, k));
        for (int j = 0; j < 2; j++) { float q = j == 0 ? hour * Mth.TWO_PI : hour * Mth.TWO_PI / 12, L = j == 0 ? .78f : .50f, w = j == 0 ? .055f : .085f; Vector3f z = v(X).mul(-Mth.sin(q)).fma(Mth.cos(q), Y), x = v(X).mul(-Mth.cos(q)).fma(-Mth.sin(q), Y); int cc = al(0xFF2A1810, k); used++; Vector3f m = P(0, 0, front ? .10f + .03f * j : -.05f); buf.quad(STUFF, VfxBlend.ALPHA, v(m).fma(-w * s, x).fma(-.12f * s, z), v(m).fma(w * s, x).fma(-.12f * s, z), v(m).fma(w * .3f * s, x).fma(L * s, z), v(m).fma(-w * .3f * s, x).fma(L * s, z), 78 / 256f, 104 / 160f, 80 / 256f, 106 / 160f, cc, cc); }
    }
    void blade(Vector3f hilt, Vector3f axis, float size, float roll) { frame(hilt, axis, size, roll); int g = MixParts.Surface.GLINT.ordinal(); float z0 = .24f, z1 = .84f, w = .062f, th = .020f; Vector3f in = P(0, 0, .5f);
        for (int f = -1; f <= 1; f += 2) for (int e = -1; e <= 1; e += 2) { paint(g, e > 0 ? WHITE : STEEL); quad(P(0, f * th, z0), P(e * w, 0, z0), P(e * w * .86f, 0, z1), P(0, f * th, z1), in, e > 0 ? 1.15f : .92f); quad(P(0, f * th, z1), P(e * w * .86f, 0, z1), P(0, 0, 1), P(0, 0, 1), in, e > 0 ? 1.2f : .98f); }
        paint(g, GOLD); box(0, 0, .215f, .155f, .030f, .022f, 0, 0, 1.05f); for (int e = -1; e <= 1; e += 2) box(e * .155f, 0, .235f, .022f, .034f, .038f, 0, 0, 1.15f); box(0, 0, .015f, .032f, .032f, .028f, 0, 0, 1.1f); paint(EDGE, 0xFF5A3428); box(0, 0, .115f, .022f, .022f, .080f, 0, 0, .95f); }
    void seg(float x0, float y0, float z0, float x1, float y1, float z1, float r0, float r1, float sh) { bar(P(x0, y0, z0), P(x1, y1, z1), r0, r1, 4, sh); }

    /** A wolf, built of boxes like the game's own. p = the middle of its body, run = its stride, jaw 0..1 */
    void wolf(Vector3f p, Vector3f fwd, float size, float run, float jaw, int fur, boolean tail) {
        pose(p, fwd, size); int fu = 21; paint(fu, fur); box(0, 0, -.12f, .17f, .17f, .36f, 0, 0, .95f); box(0, .04f, .24f, .22f, .23f, .22f, 0, 0, 1.05f);
        paint(fu, VfxVertexBuffer.lerpColor(fur, 0xFF2A1810, .35f)); box(0, .17f, .30f, .13f, .16f, .20f, 0, .35f, .9f); paint(fu, fur); box(0, .25f, .52f, .15f, .15f, .17f, 0, .25f, 1.08f); box(0, .23f, .78f, .085f, .065f, .15f, 0, .06f, 1.14f);
        paint(fu, VfxVertexBuffer.lerpColor(fur, WHITE, .35f)); box(0, .11f - .10f * jaw, .72f - .02f * jaw, .075f, .035f, .14f, 0, .15f + .55f * jaw, .95f);
        paint(EDGE, 0xFF161016); box(0, .28f, .93f, .04f, .03f, .015f, 0, 0, .6f); paint(EDGE, 0xFFFFF6E0); for (int g = -1; g <= 1; g += 2) { seg(g * .055f, .18f, .86f, g * .05f, .07f, .86f, .026f, .004f, 1.15f); seg(g * .055f, .15f - .12f * jaw, .80f, g * .05f, .22f - .12f * jaw, .80f, .02f, .004f, 1.1f); }
        paint(LIT, 0xFFFFC83A); for (int g = -1; g <= 1; g += 2) box(g * .09f, .31f, .685f, .032f, .022f, .012f, 0, 0, 1.2f); paint(fu, fur); for (int g = -1; g <= 1; g += 2) seg(g * .10f, .36f, .46f, g * .13f, .56f, .40f, .07f, .012f, 1);
        for (int j = 0; j < 4; j++) { boolean fr = j < 2; int g = j % 2 == 0 ? -1 : 1; float q = Mth.sin(run + (j == 1 ? .7f : j == 2 ? 3.4f : j == 3 ? 4.0f : 0)), z0 = fr ? .28f : -.36f, kn = z0 + .20f * q, fo = kn + (fr ? .22f : .12f) * q + .02f; paint(fu, fur); seg(g * .14f, -.08f, z0, g * .14f, -.32f, kn, .085f, .06f, .95f); seg(g * .14f, -.32f, kn, g * .14f, -.56f, fo, .055f, .045f, 1.02f); paint(EDGE, 0xFF3A2A22); box(g * .14f, -.58f, fo + .05f, .055f, .03f, .08f, 0, 0, .9f); }
        if (tail) { paint(fu, VfxVertexBuffer.lerpColor(fur, 0xFF2A1810, .25f)); tube(t -> P(.08f * Mth.sin(age * .5f + t * 3) * t, .08f + .20f * t, -.44f - .50f * t), 3, 4, .05f, .085f, 1, 1); }
    }
    /** An open hand of a corpse: arm, palm, fingers. curl 0 = spread, 1 = shut */
    void hand(Vector3f foot, Vector3f axis, float size, float curl, float roll, int skin) {
        frame(foot, axis, size, roll); int t = MixParts.Surface.CRACKS.ordinal(); paint(t, skin); seg(0, 0, 0, 0, 0, .42f, .085f, .065f, .9f); seg(.05f, .02f, .02f, .035f, .01f, .42f, .035f, .03f, 1.1f); box(0, 0, .52f, .135f, .055f, .12f, 0, 0, 1.05f);
        for (int j = 0; j < 4; j++) { float x = -.105f + .07f * j, sp = x * (1.7f - curl), y = .30f * curl; seg(x, 0, .62f, x + sp * .35f, y * .55f, .80f, .036f, .030f, 1); seg(x + sp * .35f, y * .55f, .80f, x + sp * .5f, y * 1.25f + .02f, .96f - .12f * curl, .030f, .008f, 1.12f); }
        seg(.12f, .01f, .47f, .24f, .06f, .60f, .038f, .030f, 1); seg(.24f, .06f, .60f, .25f - .05f * curl, .10f + .10f * curl, .74f, .030f, .008f, 1.1f);
    }
    /** A corpse that lunges: skull, ribs, two reaching arms, rags instead of legs. p = its chest */
    void corpse(Vector3f p, Vector3f fwd, float size, float reach, boolean chained) {
        pose(p, fwd, size); Vector3f x = v(X), y = v(Y), z = v(Z), q = v(p); int t = MixParts.Surface.CRACKS.ordinal();
        paint(t, BONE); tube(a -> P(0, .30f - .75f * a, .02f - .34f * a * a), 4, 4, .05f, .035f, 1, .85f); for (int j = 0; j < 4; j++) { float h = .20f - .13f * j, w = .27f - .025f * j; for (int g = -1; g <= 1; g += 2) { int G = g; tube(a -> P(G * w * Mth.sin(a * 2.7f), h - .05f * a, .16f - .20f * Mth.cos(a * 2.7f) - .13f), 3, 4, .030f, .020f, 1, 1.05f); } } seg(-.30f, .30f, .02f, .30f, .30f, .02f, .042f, .042f, 1.05f);
        for (int g = -1; g <= 1; g += 2) { Vector3f sh = v(q).fma(g * .30f * size, x).fma(.30f * size, y), el = v(q).fma(g * .40f * size, x).fma((.10f + .22f * reach) * size, y).fma((.22f + .14f * reach) * size, z), d = v(z).fma(-g * .22f, x).fma(.10f * Mth.sin(age * .5f + g), y); s = size; paint(t, BONE); bar(sh, el, .045f, .040f, 4, 1); hand(el, d, size * .82f, .15f + .75f * cl(1.2f - reach), g * .3f + 3.1f, BONE); }
        for (int j = 0; j < 5; j++) { float a = (j - 2) * .5f; Vector3f u = v(x).mul(Mth.sin(a) * .22f * size).fma(-.10f * size, y).fma(-.10f * size * Mth.cos(a), z).add(q), w = v(u).fma(-.62f * size, y).fma((-.75f - .15f * Mth.sin(age * .4f + j)) * size, z).fma(Mth.sin(a) * .30f * size, x), sd = v(x).mul(Mth.cos(a) * .13f * size).fma(-Mth.sin(a) * .10f * size, z); int c = j % 2 == 0 ? 0xFF4C6660 : 0xFF38504E; used++; buf.quad(STUFF, VfxBlend.ALPHA, v(w).fma(-1.3f, sd), v(w).fma(1.3f, sd), v(u).add(sd), v(u).sub(sd), 97 / 256f, 97 / 160f, 127 / 256f, 159 / 160f, al(c, .85f), c); }
        Vector3f hd = v(q).fma(.38f * size, y).fma(.12f * size, z); pose(hd, z, size * .62f); paint(t, 0xFFE8E4C8); int fc = followCol; followCol = SOUL; body(MixParts.Body.SKULL, 0, false); followCol = fc;
        if (chained) { chain(a -> { float w = a * Mth.TWO_PI * 1.6f; return v(q).fma(Mth.cos(w) * .36f * size, x).fma(Mth.sin(w) * .30f * size, z).fma((.20f - .44f * a) * size, y); }, 17, .12f * size); }
    }

    // ---------------------------------------------------------------- what the other magic does to a thing
    /** clothes a path in a material */
    void dress(Stuff m, Path f, float w, float g, float len) {
        if (m == Stuff.OTHER_A || m == Stuff.OTHER_B) { dressOther(m, f, w, g, len); return; }
        if (g <= .02f) return; int n = Math.max(3, Math.round(len * 1.6f));
        switch (m) {
            case FIRE -> burn(t -> f.at(t * g), n * 4, w * 3.4f, 1, 0);
            case WATER -> { water(t -> f.at(t * g), n * 2, t -> w * 1.7f, .9f, len); drops(t -> f.at(t * g), n * 2, w * 4, .07f, 1); }
            case ICE -> { for (int i = 0; i < n; i++) { float t = (i + .5f) / n; if (t < g) { float a = i * 2.4f; Vector3f z = v(f.at(Math.min(1, t + .03f))).sub(f.at(t)).normalize(), x = side(z), y = v(z).cross(x); shards(f.at(t), v(x).mul(Mth.cos(a)).fma(Mth.sin(a), y).fma(.5f, z), w * 5.2f, 3, cl((g - t) * 6), i); } } mist(f.at(g * .6f), len * .5f, w * 6, 6, 1, 0xFFE4F4FF); }
            case BOLT, STORM -> { for (int i = 0; i < 3; i++) { float a = rnd((int) (age / 2) + i * 7, 71) * .7f * g, b = Math.min(g, a + .25f + .2f * i); zap(f.at(a), f.at(b), .022f, 0xFF6AD8FF, 2, i); } if (m == Stuff.STORM) for (int i = 0; i < 2; i++) cloud(f.at(g * (.45f + .5f * i)).add(0, w * 1.6f, 0), .22f + w * 1.8f, .10f + w * .5f, .22f + w * 1.8f, 7, .26f + w * 1.4f, 0xFF3C4664, 0xFFB4C0D8, sm(g * 3)); }
            case CHAIN -> { Vector3f z = v(f.at(1)).sub(f.at(0)).normalize(), x = side(z), y = v(z).cross(x); chain(t -> { float a = t * len * 2.6f; return f.at(t * g).fma(Mth.cos(a) * w * 2.6f, x).fma(Mth.sin(a) * w * 2.6f, y); }, n * 5, w * 1.7f); }
            case STAR -> { for (int i = 0; i < n * 3; i++) { float t = rnd(i, 81) * g, tw = Mth.sin(age * .5f + i * 2); spr(SPARK, VfxBlend.ADD, f.at(t).add((rnd(i, 82) - .5f) * w * 7, (rnd(i, 83) - .5f) * w * 7, (rnd(i, 84) - .5f) * w * 7), w * 4 * Math.abs(tw), .4f * i, al(HOT, .95f)); } }
            case SOUL -> burn(t -> f.at(t * g), n * 2, w * 3, .8f, SOUL);
            case THORN -> { Vector3f z = v(f.at(1)).sub(f.at(0)).normalize(), x = side(z), y = v(z).cross(x); cane(t -> { float a = t * len * 3.4f; return f.at(t * g).fma(Mth.cos(a) * w * 2.2f, x).fma(Mth.sin(a) * w * 2.2f, y); }, Math.min(22, n * 4), w * .42f, w * .3f, 0, 1); }
            case GRAVITY -> { for (int i = 0; i < n; i++) { float t = Mth.frac((i + age * .12f) / n); if (t < g) { Vector3f c = f.at(t), z = v(f.at(Math.min(1, t + .03f))).sub(c).normalize(), x = side(z), y = v(z).cross(x); s = 1; paint(LIT, VIOLET); hoop(c, x, y, w * 4.5f, w * 4.5f, w * .35f, 10, 1); } } }
            default -> { for (int i = 1; i <= n; i++) { float t = i / (n + 1f); if (t < g) crest(m, f.at(t), v(UP), w * 5, cl((g - t) * 6), i); } }
        }
    }
    /** one thing of a magic at a place */
    void crest(Stuff m, Vector3f p, Vector3f ax, float size, float g, int k) {
        if (m == Stuff.OTHER_A || m == Stuff.OTHER_B) { crestOther(m, p, ax, size, g, k); return; }
        float q = back(g); if (q < .04f) return; Vector3f to = v(p).negate(); to.y *= .5f; to.normalize();
        switch (m) {
            case EYE -> { if (briar()) rose(p, v(ax).normalize().fma(1.1f, to), size * .5f * q, cl(g * 2 - 1) * blink(k), true, 0xFFE0709A); else eye(p, size * .46f * q, v(ax).normalize().fma(1.6f, to), cl(g * 2 - 1) * blink(k), 0xFFFF3A8A, 0xFF7A2A54, false); }
            case BEAST -> { int fc = followCol, lc = leadCol; followCol = leadCol = 0xFFB07038; frame(v(p).fma(-.35f * size, v(ax).normalize()), ax, size * 1.25f * q, 0); paint(21, 0xFFB07038); body(MixParts.Body.BEAST, k, false); followCol = fc; leadCol = lc; }
            case GRAVITY -> weight(p, size * .42f * q);
            case STORM -> cloud(p, size * .5f, size * .2f, size * .5f, 7, size * .6f, 0xFF3C4664, 0xFFB4C0D8, q);
            case THORN -> rose(p, v(ax).normalize().fma(.7f, to), size * .5f * q, g, false, 0xFFC8264A);
            case ICE -> shards(p, ax, size * 1.3f, 5, g, k);
            case FIRE -> burn(t -> v(p).add(0, t * size * .2f, 0), 7, size * .8f, q, 0);
            case SOUL -> hand(v(p).fma(-.3f * size, v(ax).normalize()), ax, size * 1.4f * q, .3f + .3f * Mth.sin(age * .3f + k), k, BONE);
            case STAR -> { frame(v(p).fma(-.5f * size * q, UP), UP, size * q, age * .2f + k); paint(LIT, HOT); body(MixParts.Body.STAR, k, true); spr(SPARK, VfxBlend.ADD, p, size * 1.8f * q, age * .05f, al(HOT, .8f)); }
            case TIME -> clock(p, to, size * .5f * q, age * .12f, 1);
            case BLADE -> blade(v(p).fma(-.4f * size, v(ax).normalize()), ax, size * 1.3f * q, k);
            case WATER -> { drops(t -> v(p), 6, size, .12f * size, q); splash(p, size * 1.6f, Mth.frac(age * .08f + k * .3f), 1); }
            case BOLT -> { for (int i = 0; i < 3; i++) zap(p, v(p).add((rnd(k * 9 + i + (int) (age / 2), 5) - .5f) * size * 2, size * (.6f + .5f * i % 1), (rnd(k * 9 + i + (int) (age / 2), 6) - .5f) * size * 2), .03f * size, 0xFF6AD8FF, 1, k + i); }
            case CHAIN -> chain(t -> { float a = t * Mth.TWO_PI; return v(p).add(Mth.cos(a) * size * .5f * q, .1f * size * Mth.sin(a * 2), Mth.sin(a) * size * .5f * q); }, 8, .22f * size);
            default -> { }
        }
    }
    boolean briar() { return stuff(lead) == Stuff.THORN || stuff(follow) == Stuff.THORN; }
    float blink(int k) { float t = Mth.frac(age * .023f + k * .37f); return t > .93f ? Math.abs(t - .965f) / .035f : 1; }

    /** what a material does where it strikes */
    void impact(Stuff m, Vector3f c, float t, float r) {
        if (m == Stuff.OTHER_A || m == Stuff.OTHER_B) { impactOther(m, c, t, r); return; }
        if (t <= 0 || t >= 1) return; float e = cub(t * 1.6f), k = 1 - t;
        switch (m) {
            case FIRE -> { for (int i = 21; i >= 0; i--) { float a = i * 2.4f, y = rnd(i, 91), q = Mth.sqrt(1 - y * y * .8f); billow(v(c).add(Mth.cos(a) * q * r * e, (y * 1.2f - .15f) * r * e + .4f * t * r, Mth.sin(a) * q * r * e), r * (.55f + .3f * rnd(i, 92)), cl(t * 1.1f + .15f * rnd(i, 93)), i, 1, 0); } }
            case WATER -> { for (int i = 0; i < 9; i++) { float a = i * Mth.TWO_PI / 9; Vector3f d = v(Mth.cos(a), 0, Mth.sin(a)); final float q = r * e; Path p = u -> v(c).fma(q * (.3f + .9f * u), d).add(0, r * (1.9f * u * e - 2.4f * u * u * t), 0); water(p, 4, u -> r * .15f * (1 - u * .8f) * k, .95f, 2); splash(p.at(1), r * .45f, cl(t * 1.1f), 1); } splash(v(c).add(0, -.5f * r, 0), r * 1.9f, t, 1); drops(u -> v(c), 14, r * 1.6f, .09f * r, k); }
            case ICE -> { for (int i = 0; i < 9; i++) { float a = i * 2.4f, y = rnd(i, 94) * 1.1f - .1f; Vector3f d = v(Mth.cos(a), y, Mth.sin(a)); crystal(v(c).fma(r * .12f, d), d, r * (.8f + .5f * rnd(i, 95)) * back(t * 5) * sm(k * 4), r * .15f); } mist(c, r * 1.4f, r, 7, k * 1.6f, 0xFFE8F6FF); }
            case BOLT, STORM -> { for (int i = 0; i < 6; i++) { float a = i * Mth.PI / 3 + (int) (age / 2); zap(c, v(c).add(Mth.cos(a) * r * 1.3f, (rnd(i + (int) age, 7) - .2f) * r, Mth.sin(a) * r * 1.3f), .035f * k * r + .008f, 0xFF6AD8FF, 2, i); } light(FLASH, c, r * 3 * k, .3f, al(WHITE, k)); if (m == Stuff.STORM) cloud(c, r * e, r * .3f, r * e, 9, r * .7f, 0xFF4A5470, 0xFFA8B4CC, sm(k * 3)); }
            case SOUL -> { for (int i = 11; i >= 0; i--) { float a = i * 2.4f; billow(v(c).add(Mth.cos(a) * r * e, r * (.3f + 1.4f * t) * rnd(i, 96), Mth.sin(a) * r * e), r * .55f, cl(t + .1f * rnd(i, 97)), i, .85f, SOUL); } }
            case GRAVITY -> { s = 1; paint(LIT, VIOLET); float q = r * 1.7f * (1 - sm(t * 1.2f)); if (q > .05f) { hoop(v(c), v(1, 0, 0), v(0, 0, 1), q, q, .035f * r, 18, 1); hoop(v(c).add(0, .25f * r, 0), v(1, 0, 0), v(0, 0, 1), q * .7f, q * .7f, .03f * r, 16, 1); } weight(c, r * .45f * back(t * 5) * sm(k * 3)); rubble(c, r * e, r * .22f * sm(k * 3), 9, -.3f * t); }
            case STAR -> { for (int i = 0; i < 16; i++) { float a = i * 2.4f, y = rnd(i, 98) * 2 - .6f; spr(SPARK, VfxBlend.ADD, v(c).add(Mth.cos(a) * r * 1.3f * e, y * r * e, Mth.sin(a) * r * 1.3f * e), r * .6f * k, i, al(HOT, 1)); } light(FLASH, c, r * 3 * k, 0, al(HOT, k)); }
            case TIME -> clock(v(c).add(0, 0, 0), v(c).negate(), r * back(t * 4) * sm(k * 3), .97f + t * .06f, 1);
            case BLADE -> { for (int i = 0; i < 6; i++) { float a = i * Mth.PI / 3 + .4f; Vector3f d = v(Mth.cos(a), .55f + .3f * (i % 2), Mth.sin(a)).normalize(); blade(v(c).fma(r * (2.1f - .85f * e), d), v(d).negate(), r * 1.35f * sm(k * 4), i); } }
            case THORN -> { for (int i = 0; i < 6; i++) { float a = i * Mth.PI / 3 + .2f; Vector3f d = v(Mth.cos(a), 0, Mth.sin(a)); final float q = r * 1.25f * back(t * 4) * sm(k * 3); if (q < .05f) continue; cane(u -> v(c).fma(q * u, d).add(0, q * (1.1f * u - 1.2f * u * u), 0), 6, .075f * r, .02f, 0, 1); } crest(Stuff.THORN, v(c).add(0, .25f * r, 0), v(UP), .9f * r, cl(t * 4) * sm(k * 3), 2); }
            case CHAIN -> { for (int j = 0; j < 2; j++) { float q = r * (1.45f - .65f * e), h = (j - .5f) * .7f * r, w = j == 0 ? .3f : -.3f; chain(u -> { float a = u * Mth.TWO_PI + age * .1f; return v(c).add(Mth.cos(a) * q, h + w * q * Mth.cos(a), Mth.sin(a) * q); }, 13, .24f * r * sm(k * 4)); } }
            case EYE -> { Vector3f p = v(c).add(0, 1.45f * r, 0); eye(p, .42f * r * back(t * 4) * sm(k * 4), v(p).negate(), sm(t * 6), 0xFFFF3A8A, 0xFF7A2A54, true); }
            case BEAST -> { claw(c, t, r * 1.2f, 0xFFFFE0B8); burst(c, t, r * 1.2f, r * .2f, 9, null); }
            default -> burst(c, t, r * 1.2f, r * .2f, 9, null);
        }
    }
    void rubble(Vector3f c, float R, float size, int n, float lift) { if (size < .02f) return; for (int i = 0; i < n; i++) { float a = i * 2.4f, q = R * (.55f + .5f * rnd(i, 99)); frame(v(c).add(Mth.cos(a) * q, lift * (.4f + rnd(i, 90)), Mth.sin(a) * q), UP, size * (.7f + .7f * rnd(i, 89)), i); paint(MixParts.Surface.CRACKS.ordinal(), i % 3 == 0 ? 0xFF6A8A4A : 0xFF8A6A4A); box(0, 0, 0, .5f, .4f, .45f, i, .4f, 1); } }
    /** ground pressed into slabs that tilt toward the middle */
    void crater(Vector3f c, float R, float g) { if (g < .03f) return; for (int i = 0; i < 12; i++) { float a = i * Mth.PI / 6, q = R * (.80f + .12f * (i % 2)); pose(v(c).add(Mth.cos(a) * q, .02f + .05f * R * g, Mth.sin(a) * q), v(-Mth.cos(a), -.55f * g, -Mth.sin(a)), R * .30f); paint(MixParts.Surface.CRACKS.ordinal(), i % 3 == 0 ? 0xFF7A5C3E : 0xFF8C6C48); box(0, 0, 0, .72f, .16f, .55f, .1f * (i % 3 - 1), 0, 1); paint(MixParts.Surface.MOSS.ordinal(), 0xFF5E8E44); box(0, .19f, 0, .72f, .05f, .55f, .1f * (i % 3 - 1), 0, 1.05f); } }

    // ---------------------------------------------------------------- the other magic as itself: beside an attack, and round an area
    /** Goes with something that flies along f. head = how far it has come, R = how thick that thing is, L = the length of the way. */
    void escort(Stuff m, Path f, float head, float R, float k, float L) {
        if (m == Stuff.OTHER_A || m == Stuff.OTHER_B) { escortOther(m, f, head, R, k, L); return; }
        if (k < .05f || head < .02f) return; Vector3f z = v(f.at(1)).sub(f.at(0)); if (z.lengthSquared() < 1e-6f) return; z.normalize(); Vector3f x = side(z), y = v(z).cross(x); int n = Math.max(3, Math.round(L * head * 1.6f));
        Path wind = t -> { float a = t * head * L * 2.2f - age * .12f; return f.at(t * head).fma(Mth.cos(a) * R, x).fma(Mth.sin(a) * R, y); };
        switch (m) {
            case FIRE -> burn(t -> f.at(t * head), n * 4, .30f + R * .6f, k, 0);
            case WATER -> { water(wind, Math.min(22, n * 2), t -> .075f * k, .95f, L); water(t -> f.at(t * head).mul(2).sub(wind.at(t)), Math.min(22, n * 2), t -> .06f * k, .95f, L); drops(wind, n * 2, .4f, .08f, k); }
            case ICE -> { for (int i = 0; i < Math.min(8, n); i++) { float t = (i + .5f) / Math.min(8, n); Vector3f p = wind.at(t), d = v(p).sub(f.at(t * head)); if (d.lengthSquared() < 1e-6f) d.set(y); shards(f.at(t * head).fma(R * .6f, v(d).normalize()), v(d).normalize().fma(.6f, z), .55f * k, 3, 1, i); } mist(f.at(head * .7f), 1.2f, .7f, 5, k, 0xFFE4F4FF); }
            case BOLT, STORM -> { for (int i = 0; i < 3; i++) { float a = rnd((int) (age / 2) + i * 7, 71) * .6f, b = Math.min(1, a + .3f + .1f * i); zap(wind.at(a), wind.at(b), .034f * k, 0xFF6AD8FF, 3, i); } if (m == Stuff.STORM) for (int i = 0; i < 3; i++) cloud(f.at(head * (.25f + .32f * i)).add(0, R + .22f, 0), .5f, .16f, .5f, 8, .52f, 0xFF3C4664, 0xFFB4C0D8, k); }
            case STAR -> { for (int i = 0; i < 5; i++) { float t = Mth.frac(i / 5f + age * .03f), a = i * 2.4f + age * .2f; crest(m, f.at(t * head).fma(Mth.cos(a) * (R + .15f), x).fma(Mth.sin(a) * (R + .15f), y), v(UP), .46f, k * sm(t * 6) * sm((1 - t) * 6), i); } }
            case SOUL -> { burn(wind, n * 2, .42f, .85f * k, SOUL); for (int g = -1; g <= 1; g += 2) hand(f.at(head).fma(g * (R + .12f), x).fma(-.35f, z), v(z).fma(-g * .18f, x), 1.05f * k, .2f + .2f * Mth.sin(age * .5f), g * .3f + 3.1f, BONE); }
            case THORN -> { cane(wind, Math.min(22, n * 3), .070f * k, .045f * k, 0, 1); for (int i = 0; i < 3; i++) crest(m, wind.at(.25f + .32f * i), v(wind.at(.25f + .32f * i)).sub(f.at((.25f + .32f * i) * head)).add(0, .01f, 0), .46f, k, i); }
            case CHAIN -> chain(wind, Math.min(46, (int) (n * 3.4f)), .20f * k);
            case BLADE -> { for (int i = 0; i < 5; i++) { float t = Math.max(0, head - .07f * i), a = i * 2.51f + age * .10f; blade(f.at(t).fma(Mth.cos(a) * (R + .22f), x).fma(Mth.sin(a) * (R + .22f), y).fma(-.8f, z), z, 1.45f * k, a); } }
            case TIME -> { for (int i = 0; i < 2; i++) { float at = .34f + .36f * i; gate(f.at(at), z, (R + .50f) * back((head - at) * 7) * k); } }
            case EYE -> { for (int i = 0; i < 3; i++) { float t = Math.max(0, head - .08f - .22f * i), a = i * 2.1f + .9f; Vector3f p = f.at(t).fma(Mth.cos(a) * (R + .26f), x).fma(Mth.sin(a) * (R + .26f), y); crest(m, p, z, .66f, k, i); } }
            case BEAST -> { Vector3f p = f.at(head).fma(.25f, z); wolf(p, z, 1.3f * k, age * .75f, .7f, 0xFFB07038, true); }
            case GRAVITY -> { s = 1; for (int i = 0; i < 4; i++) { float t = Mth.frac(i / 4f + age * .05f) * head; paint(LIT, VIOLET); hoop(f.at(t), x, y, (R + .35f) * k, (R + .35f) * k, .030f, 14, 1); } weight(f.at(head), (.20f + R * .3f) * k); }
        }
    }
    /** a dial that stands across the way: what flies goes through it */
    void gate(Vector3f c, Vector3f n, float r) {
        if (r < .06f) return; pose(c, n, 1); Vector3f x = v(X), y = v(Y); paint(MixParts.Surface.GLINT.ordinal(), GOLD); hoop(c, x, y, r, r, .055f, 16, 1.05f); hoop(c, x, y, r * .78f, r * .78f, .022f, 14, 1);
        for (int i = 0; i < 12; i++) { float a = i * Mth.PI / 6; Vector3f d = v(x).mul(Mth.cos(a)).fma(Mth.sin(a), y); bar(v(c).fma(r * (i % 3 == 0 ? .74f : .84f), d), v(c).fma(r * .97f, d), i % 3 == 0 ? .05f : .028f, i % 3 == 0 ? .05f : .028f, 3, 1.1f); }
        for (int j = 0; j < 2; j++) { float a = -age * (j == 0 ? .22f : .04f) + 1; Vector3f d = v(x).mul(Mth.cos(a)).fma(Mth.sin(a), y); paint(EDGE, 0xFFFFE8A8); bar(v(c).fma(-.12f * r, d), v(c).fma(r * (j == 0 ? .74f : .5f), d), .045f, .012f, 3, 1.1f); }
    }
    /** Stands on the ground round something, or round a whole area. */
    void round(Stuff m, Vector3f C, float R, float k) {
        if (m == Stuff.OTHER_A || m == Stuff.OTHER_B) { roundOther(m, C, R, k); return; }
        if (k < .05f) return; boolean wide = R > 2.2f; Path rim = t -> v(C).add(Mth.cos(t * Mth.TWO_PI) * R, .08f, Mth.sin(t * Mth.TWO_PI) * R);
        switch (m) {
            case FIRE -> burn(rim, wide ? 46 : 26, wide ? .62f : .5f, k, 0);
            case WATER -> { for (int i = 0; i < 2; i++) { float t = Mth.frac(age * .04f + i / 2f), q = R * (.45f + .65f * t); water(u -> v(C).add(Mth.cos(u * Mth.TWO_PI) * q, .07f, Mth.sin(u * Mth.TWO_PI) * q), wide ? 26 : 18, u -> (wide ? .15f : .11f) * k * Mth.sin(Mth.PI * t), .92f, R * 3); } for (int i = 0; i < 5; i++) splash(rim.at(Mth.frac(i * .382f + (int) (age * .08f + i * .2f) * .17f)), .8f, Mth.frac(age * .08f + i * .2f), k); }
            case ICE -> { for (int i = 0; i < 7; i++) { Vector3f p = rim.at(i / 7f + .05f), d = v(p).sub(C).normalize().mul(.45f).add(0, 1, 0); shards(p, d, (wide ? .95f : .7f) * (.8f + .4f * r(i, 17)), 3, k, i); } mist(C, R * 1.2f, wide ? 1.0f : .7f, 7, k, 0xFFE4F4FF); }
            case BOLT, STORM -> { for (int i = 0; i < 6; i++) { Vector3f a = rim.at(i / 6f), b = rim.at((i + 1) / 6f); if (rnd((int) (age / 2) + i * 3, 12) > .35f) zap(a, b, .035f * k, 0xFF6AD8FF, 3, i); if (i % 2 == (int) (age / 3) % 2) zap(a, v(C).add(0, .5f, 0), .022f * k, 0xFF6AD8FF, 1, i + 8); } if (m == Stuff.STORM) cloudRing(v(C).add(0, wide ? 2.6f : .35f, 0), R * (wide ? .8f : 1.05f), .2f, wide ? 9 : 7, wide ? .9f : .55f, k); }
            case GRAVITY -> { crater(C, R * .95f, k); s = 1; for (int i = 0; i < 3; i++) { float q = Mth.frac(age * .06f + i / 3f), e = R * (1.05f - .45f * q); paint(LIT, VIOLET); hoop(v(C).add(0, .2f + (wide ? 3 : 2) * (1 - q), 0), v(1, 0, 0), v(0, 0, 1), e, e, .035f, 18, 1); } rubble(v(C).add(0, .3f, 0), R * .8f, .20f * k, 8, .5f + .2f * Mth.sin(age * .2f)); }
            case STAR -> { for (int i = 0; i < 6; i++) crest(m, rim.at(i / 6f + age * .012f).add(0, .7f + .35f * Mth.sin(age * .15f + i), 0), v(UP), wide ? .75f : .55f, k, i); }
            case SOUL -> { for (int i = 0; i < 6; i++) { Vector3f p = rim.at(i / 6f + .08f), d = v(C).sub(p).normalize().mul(.35f).add(0, 1, 0); hand(v(p).add(0, -.3f, 0), d, (wide ? 1.5f : 1.1f) * k, .3f + .35f * Mth.sin(age * .28f + i), i * 1.9f, i % 3 == 0 ? 0xFFB8C8A0 : BONE); } mist(C, R * 1.3f, wide ? 1.0f : .7f, 8, k * 1.2f, SOUL); }
            case THORN -> { for (int i = 0; i < 6; i++) { Vector3f p = rim.at(i / 6f), d = v(p).sub(C).normalize(), w = v(-d.z, 0, d.x); float h = (wide ? 1.7f : 1.25f) * k; cane(t -> v(p).add(0, h * t, 0).fma(h * .55f * Mth.sin(t * 2.7f), w).fma(-.35f * h * t * t, d), 7, .10f * k, .03f, 0, 1); if (i % 2 == 0) crest(m, v(p).add(0, h, 0).fma(h * .23f, w).fma(-.35f * h, d), v(UP), wide ? .75f : .55f, k, i); } }
            case CHAIN -> { for (int j = 0; j < (wide ? 1 : 2); j++) { float h = wide ? .55f : .45f + .75f * j; chain(t -> { float a = t * Mth.TWO_PI + age * .03f; return v(C).add(Mth.cos(a) * R, h + .18f * Mth.sin(a * 6), Mth.sin(a) * R); }, wide ? 46 : 20, (wide ? .30f : .20f) * k); } }
            case BLADE -> { for (int i = 0; i < 7; i++) { Vector3f p = rim.at(i / 7f + .03f), d = v(p).sub(C).normalize().mul(.28f).add(0, 1, 0).normalize(); float len = (wide ? 1.9f : 1.4f); blade(v(p).fma(len * (1.05f * k - .1f), d), v(d).negate(), len, i + .4f); } }
            case TIME -> { if (wide) dial(C, R * k, age * .035f); else gate(v(C).add(0, stuff(lead) == Stuff.GRAVITY ? 1.0f : .12f, 0), v(0, 1, .01f), R * k); }
            case EYE -> { for (int i = 0; i < (wide ? 5 : 3); i++) { float a = i * Mth.TWO_PI / (wide ? 5 : 3) + age * .02f; Vector3f p = v(C).add(Mth.cos(a) * R * .85f, (wide ? 1.9f : 1.5f) + .12f * Mth.sin(age * .1f + i), Mth.sin(a) * R * .85f), in = v(C).sub(p).normalize(); crest(m, p, in, wide ? .95f : .62f, k, i); } }
            case BEAST -> { int n = wide ? 3 : 2; for (int i = 0; i < n; i++) { float a = i * Mth.TWO_PI / n + age * .085f; wolf(v(C).add(Mth.cos(a) * R, .72f, Mth.sin(a) * R), v(-Mth.sin(a), 0, Mth.cos(a)), 1.2f * k, age * .55f + i, .3f, 0xFFB07038, true); } }
        }
    }

    /** Is this a named spell of a mixed book? The server chooses that (wizard.namedMixedSpells), so visual.solidMixes does not matter here. */
    static boolean is(VfxInstance inst) { return inst.shape.ordinal() >= com.newuniverse.nusmp.vfx.VfxShape.MIX_BEAM.ordinal() && inst.shape.ordinal() <= com.newuniverse.nusmp.vfx.VfxShape.MIX_RAIN.ordinal() && (inst.seed & MixParts.NAMED) != 0 && MixParts.of(inst.seed, 0) != null && MixParts.of(inst.seed, 1) != null
            && com.newuniverse.nusmp.vfx.MixSpells.drawn(MixParts.of(inst.seed, 0).id(), MixParts.of(inst.seed, 1).id()); }

    // ---------------------------------------------------------------- the spells. a = whose idea, b = what it is made of or wears
    void named(VfxInstance inst, VfxRenderContext c, VfxVertexBuffer b) {
        start(inst, c, b); ice = false; ghost = false; MixParts.Magic m0 = MixParts.of(seed, 0), m1 = MixParts.of(seed, 1); int slot = (int) (seed & 3); boolean first = com.newuniverse.nusmp.vfx.MixSpells.firstLeads(m0.id(), m1.id(), slot); MixParts.Magic a = first ? m0 : m1, w = first ? m1 : m0; lead = a; follow = w; leadCol = a.color(); followCol = w.color();
        Vector3f F = c.rel(inst.from(c)), T = c.rel(inst.to(c)); if (slot < 2 && F.lengthSquared() < 2.6f) F.fma(.38f, c.camRight).fma(-.42f, c.camUp); Stuff A = stuff(a), B = stuff(w); if (A == null) A = Stuff.OTHER_A; if (B == null) B = Stuff.OTHER_B; prepare();
        if (slot < 2) switch (A) {
            case THORN, CHAIN -> lash(F, T, A, B); case EYE -> glare(T, B); case WATER -> javelin(F, T, B); case STAR -> shot(F, T, B); case STORM -> fork(F, T, B); case GRAVITY -> press(T, B); case BLADE -> slash(F, T, B); case BOLT -> strike(T, B);
            case BEAST, SOUL -> pounce(F, T, A, B); case TIME -> skip(T, B); case ICE -> needles(F, T, B); case FIRE -> lance(F, T, B); default -> attackOther(F, T, B);
        } else switch (A) {
            case STORM -> front(F, inst.power, B); case STAR -> fall(F, inst.power, B); case BEAST -> pack(F, inst.power, B); case GRAVITY -> well(F, inst.power, B); case TIME -> still(F, inst.power, B); case CHAIN -> net(F, inst.power, B); case OTHER_A -> areaOther(F, inst.power, B); default -> garden(F, inst.power, A, B);
        }
    }

    /** does it flow or cling (true), or is it a thing of its own (false)? */
    boolean material(Stuff m) { return switch (m) { case FIRE, WATER, ICE, BOLT, STORM, SOUL, STAR -> true; case OTHER_A, OTHER_B -> flows(m); default -> false; }; }

    /** a whip: it uncoils toward the target, cracks, and is pulled back */
    void lash(Vector3f F, Vector3f T, Stuff A, Stuff B) {
        Vector3f d = v(T).sub(F), n = v(d).normalize(), x = side(n), y = v(x).cross(n); if (y.y < 0) y.negate(); float L = d.length(), g = cub(age / 7) * (1 - sm((age - D + 6) / 6)), sw = 1 - sm((age - 2) / 6); if (g < .04f) return;
        Path f = t -> { float z = t * g; return v(F).fma(z * L, n).fma(Mth.sin(z * 5.2f - age * .75f) * (.14f + .42f * sw) * Mth.sin(Mth.PI * Math.min(1, z * .5f + .1f)), x).fma(Mth.sin(z * 7.5f - age * .9f) * (.12f + .30f * sw) * z + .75f * Mth.sin(Mth.PI * z) * (.35f + .65f * sw), y); };
        if (A == Stuff.THORN) cane(f, 18, .085f, .035f, 4); else chain(f, 26, .20f);
        float w = A == Stuff.THORN ? .075f : .09f; if (B == Stuff.EYE || B == Stuff.THORN) for (int i = 0; i < 4; i++) { float t = .22f + .19f * i; crest(B, f.at(t).add(0, .16f, 0), v(UP), .42f, cl((age - 5 - i * 1.6f) / 5) * sm((D - age) / 5), i); } else if (material(B)) { if (B != Stuff.SOUL) dress(B, f, w, 1, L * g); } else if (B != Stuff.BEAST) escort(B, f, 1, .12f, g, L * g);
        Vector3f tip = f.at(1), ax = v(tip).sub(f.at(.93f)); if (ax.lengthSquared() < 1e-6f) ax.set(n);
        if (B == Stuff.SOUL) { hand(v(tip).fma(-.15f, n), ax, 1.25f, age < 8 ? .1f : .85f, 0, BONE); burn(f, 9, .30f, .7f, SOUL); } else if (B == Stuff.BEAST || B == Stuff.BLADE) crest(B, tip, ax, B == Stuff.BLADE ? 1.3f : 1.15f, cl(age / 3) * g, 7); else if (B != Stuff.TIME && B != Stuff.GRAVITY) crest(B, tip, v(ax).fma(.3f, UP), B == Stuff.EYE ? .85f : .8f, cl(age / 5), 7);
        impact(B == Stuff.EYE && A == Stuff.THORN ? A : B, T, (age - 7) / 12, .9f);
    }

    /** an eye opens over the target, thorns (or what the other magic has) shut on it from above and below like lids */
    void glare(Vector3f T, Stuff B) {
        float g = back(age / 6) * sm((D - age) / 5), shut = sm((age - 9) / 4) * (1 - sm((age - D + 8) / 5)); Vector3f c = v(T).add(0, 2.05f, 0), to = v(c).negate(); to.y -= .6f * to.length(); eye(c, .58f * g, to, cl((age - 2) / 5) * (1 - shut * .55f), 0xFFFF3A8A, 0xFF7A2A54, true); glow(c, 2.2f, followCol, .22f * g);
        Vector3f floor = v(T).add(0, -1.15f, 0); if (age > 3) for (int j = 0; j < 8; j++) { float a = j * Mth.PI / 4 + .3f, gr = back((age - 3 - (j % 3) * .7f) / 5) * sm((D - age) / 4); if (gr < .05f) continue; Vector3f o2 = v(Mth.cos(a), 0, Mth.sin(a)), w = v(-Mth.sin(a), 0, Mth.cos(a)); Path p = t -> { float q = t * gr; return v(floor).fma(1.05f + .95f * Mth.sin(q * 2.2f) * (1 - .55f * shut) - (1.0f * shut) * q * q, o2).fma(.35f * shut * q * q, w).add(0, 2.05f * q, 0); };
            if (B == Stuff.THORN) cane(p, 9, .115f, .02f, 0, 1); else if (B == Stuff.ICE) { Vector3f b0 = p.at(0); crystal(b0, v(p.at(1)).sub(b0), v(p.at(1)).sub(b0).length(), .16f); } else if (B == Stuff.BLADE) { Vector3f t1 = p.at(1), b0 = p.at(.35f); blade(v(b0).fma(-.35f, v(t1).sub(b0)), v(t1).sub(b0), 1.7f * gr, j); } }
        if (B != Stuff.THORN && B != Stuff.ICE && B != Stuff.BLADE) round(B, floor, 1.45f - .35f * shut, back((age - 3) / 5) * sm((D - age) / 4));
        if (B != Stuff.THORN && B != Stuff.BLADE) impact(B, T, (age - 12) / 10, .9f); if (age > 11 && age < 17) light(FLASH, T, 3 * (1 - (age - 11) / 6), 0, al(followCol, .9f));
    }

    /** everything is pulled to one point: the ball hangs over the pressed ground, the other magic stands round it */
    void well(Vector3f C, float R, Stuff B) {
        float k = back(age / 8) * sm((D - age) / 8); if (k < .04f) return; weight(v(C).add(0, 2.1f, 0), .85f * k); round(Stuff.GRAVITY, C, R * .9f, k); round(B, C, R * .72f, k);
    }
    /** a zone where time stands: a dial over the whole ground, a clock over it, and the other magic hanging still */
    void still(Vector3f C, float R, Stuff B) {
        float k = back(age / 7) * sm((D - age) / 7); if (k < .04f) return; dial(C, R * .95f * k, age * .012f); Vector3f p = v(C).add(0, 2.7f, 0); clock(p, v(p).negate(), .85f * k, age * .05f, 1); round(B, C, R * .72f, k);
    }
    /** chains pulled tight across the area, from post to post */
    void net(Vector3f C, float R, Stuff B) {
        float k = back(age / 7) * sm((D - age) / 7); if (k < .04f) return; for (int i = 0; i < 6; i++) { float a = i * Mth.PI / 3, b = a + Mth.TWO_PI / 3, h = .45f + .12f * (i % 2); Vector3f p = v(C).add(Mth.cos(a) * R * .95f, h, Mth.sin(a) * R * .95f), q = v(C).add(Mth.cos(b) * R * .95f, h, Mth.sin(b) * R * .95f); paint(MixParts.Surface.RUST.ordinal(), IRON); s = 1; bar(v(p).add(0, -h, 0), v(p).add(0, .35f * k, 0), .11f * k, .07f * k, 4, 1); chain(t -> mix(p, q, t).add(0, -.18f * Mth.sin(Mth.PI * t), 0), 13, .30f * k); }
        round(B, C, R * .72f, k);
    }

    /** things break out of the ground in rings, the nearest first */
    void garden(Vector3f C, float R, Stuff A, Stuff B) {
        float end = sm((D - age) / 8); if (B == Stuff.ICE) mist(C, R * 1.05f, 1.0f, 12, end, 0xFFE4F4FF); Vector3f[] top = new Vector3f[9];
        for (int i = 0; i < 9; i++) { boolean inner = i < 3; float a = inner ? i * Mth.TWO_PI / 3 + .5f : (i - 3) * Mth.PI / 3 + .2f, q = R * (inner ? .40f : .78f) * (.92f + .16f * r(i, 11)), g = back((age - (inner ? 1 : 4) - r(i, 12) * 3) / 6) * end; Vector3f o2 = v(Mth.cos(a), 0, Mth.sin(a)), w = v(-Mth.sin(a), 0, Mth.cos(a)), f = v(C).fma(q, o2), lean = v(o2).mul(.32f).add(0, 1, 0).fma((r(i, 13) - .5f) * .5f, w); top[i] = v(f).add(0, .1f, 0); if (g < .04f) continue; float h = R * (inner ? .38f : .30f) * (.85f + .4f * r(i, 14)); rubble(f, .22f, .12f * g, 3, .05f);
            switch (A) {
                case THORN -> { Path p = t -> v(f).fma(h * t * g, v(0, 1, 0)).fma(h * .75f * g * Mth.sin(t * 2.6f), w).fma(h * .35f * t * t * g, o2); cane(p, 7, .10f, .035f, 0, 1); top[i] = p.at(1); if (B == Stuff.ICE) { shards(p.at(.5f), lean, .42f, 3, g, i); shards(top[i], v(UP), .5f, 4, g, i); } else if (B == Stuff.EYE && i % 2 == 0) crest(B, top[i], v(o2).mul(.3f).add(0, .6f, 0), .95f, cl((age - 9 - i * .6f) / 5) * end, i); else if (B != Stuff.FIRE) crest(Stuff.THORN, top[i], v(UP), .55f, g, i); else dress(B, p, .05f, g, h); }
                case BLADE -> { float len = h * 1.35f; Vector3f u = v(lean).normalize(), hilt = v(f).fma(len * (1.05f * g - .10f), u); blade(hilt, v(u).negate(), len, i + .4f); top[i] = v(hilt).fma(.05f, u); }
                case SOUL -> { hand(v(f).add(0, -.35f * h, 0), lean, h * 1.35f * g, .25f + .35f * Mth.sin(age * .28f + i), i * 1.9f, i % 3 == 0 ? 0xFFB8C8A0 : BONE); top[i] = P(0, 0, .55f); }
                default -> { crest(A, A == Stuff.ICE ? v(f) : v(f).add(0, h * (A == Stuff.EYE ? .9f : .4f), 0), lean, h * (A == Stuff.EYE ? .8f : 1), g, i); top[i] = v(f).add(0, h * .8f, 0); }
            } }
        if (B == Stuff.CHAIN && (A == Stuff.SOUL || A == Stuff.BLADE)) for (int i = 3; i < 9; i++) { Vector3f p = top[i], q = top[3 + (i - 2) % 6]; chain(t -> mix(p, q, t).add(0, -.34f * Mth.sin(Mth.PI * t), 0), 14, .17f * end); }
        if (B == Stuff.BOLT && end > .3f && age > 5) for (int i = 0; i < 9; i++) { int st = (int) (age / 2) * 5 + i * 7, p = Math.floorMod(st, 9), q = 3 + Math.floorMod(st * 3 + i, 6); if (p != q) zap(top[p], top[q], .030f, 0xFF6AD8FF, 2, i); if (i < 4) spr(SPARK, VfxBlend.ADD, top[p], .7f, i, al(0xFFBFF0FF, .9f)); }
        if (B == Stuff.FIRE) for (int i = 0; i < 9; i++) crest(B, top[i], v(UP), .7f, end, i); if (B != Stuff.FIRE && B != Stuff.BOLT && !(B == Stuff.EYE && A == Stuff.THORN) && !(B == Stuff.ICE && A == Stuff.THORN) && !(B == Stuff.CHAIN && (A == Stuff.SOUL || A == Stuff.BLADE))) round(B, C, R * .98f, back((age - 4) / 7) * end); if (A == Stuff.SOUL) mist(C, R * 1.0f, 1.1f, 10, end * 1.3f, SOUL);
    }

    /** a hard spear of water; the other magic rides in it */
    void javelin(Vector3f F, Vector3f T, Stuff B) {
        Vector3f d = v(T).sub(F), n = v(d).normalize(), x = side(n), y = v(x).cross(n); float L = d.length(), go = cl(age / 7), tail = sm((age - 5) / (D - 6)); if (tail >= .98f) return;
        Path f = t -> { float z = Mth.lerp(t, tail * go, go); return v(F).fma(z * L, n).fma(.10f * Mth.sin(z * 9 - age * .6f), x).fma(.08f * Mth.cos(z * 8 - age * .5f), y); }; float k = sm((D - age) / 5);
        if (go < 1 || age < 9) water(f, 18, t -> (.10f + .20f * sm(t * 1.3f)) * (t > .80f ? Math.max(.02f, (1 - t) * 5) : 1) * k * (1 + .0f * t), .95f, L); else water(f, 16, t -> (.10f + .16f * t) * k, .92f, L);
        for (int i = 0; i < 2; i++) { int I = i; water(t -> { float a = t * 9 - age * .55f + I * Mth.PI, q = .34f * (.4f + .6f * t) * (1 - sm(t * 6 - 5) * .9f); return f.at(t).fma(Mth.cos(a) * q, x).fma(Mth.sin(a) * q, y); }, 18, t -> .055f * k, .95f, L); } drops(f, 16, .7f, .085f, k);
        if (B == Stuff.STAR) for (int i = 0; i < 5; i++) { float t = Mth.frac(i / 5f + age * .05f), a = i * 2.4f + age * .3f; Vector3f p = f.at(t).fma(Mth.cos(a) * .42f, x).fma(Mth.sin(a) * .42f, y); crest(B, p, v(UP), .42f, k, i); } else escort(B, f, 1, .44f, k, L * go);
        impact(Stuff.WATER, T, (age - 6) / 13, 1.0f); impact(B, T, (age - 7) / 11, .9f);
    }

    /** a star that flies, with the other magic for its tail */
    void shot(Vector3f F, Vector3f T, Stuff B) {
        Vector3f d = v(T).sub(F), n = v(d).normalize(), x = side(n), y = v(x).cross(n); float L = d.length(), t = cl(age / 12), k = 1 - sm((age - 12) / 5); Vector3f c = v(F).fma(t, d);
        if (t < 1 || k > .05f) { float tl = Math.min(t, .55f); Path f = q -> { float z = t - tl * (1 - q), a = z * L * 1.6f - age * .4f; return v(F).fma(z, d).fma(.16f * Mth.cos(a) * (1 - q), x).fma(.16f * Mth.sin(a) * (1 - q), y); };
            if (B == Stuff.WATER) { water(f, 16, q -> (.03f + .26f * q) * k, .95f, L * tl); for (int i = 0; i < 2; i++) { int I = i; water(q -> { float a = q * 7 - age * .5f + I * Mth.PI, w = .42f * q; return f.at(q).fma(Mth.cos(a) * w, x).fma(Mth.sin(a) * w, y); }, 14, q -> .05f * k, .95f, L * tl); } drops(f, 18, .8f, .08f, k); } else if (material(B)) dress(B, f, .13f, 1, L * tl); else if (B == Stuff.CHAIN || B == Stuff.THORN) { if (B == Stuff.CHAIN) chain(f, Math.max(3, (int) (L * tl * 4)), .24f * k); else cane(f, 14, .03f, .10f, 3); } else escort(B, u -> v(F).fma(u, d), t, .55f, k, L); }
        if (t < 1) { Vector3f h = v(c).negate().normalize(); s = 1; frame(v(c).fma(-.62f, v(UP)), UP, 1.24f, 0); Y.set(h).fma(-h.y, UP).normalize(); X.set(v(Y).cross(Z)); float a = age * .35f; Vector3f z = v(Z).mul(Mth.cos(a)).fma(Mth.sin(a), X), xx = v(X).mul(Mth.cos(a)).fma(-Mth.sin(a), Z); Z.set(z); X.set(xx); o.set(c).fma(-.5f * s, Z); paint(MixParts.Surface.GLINT.ordinal(), 0xFFFFD85A); body(MixParts.Body.STAR, 0, false); spr(SPARK, VfxBlend.ADD, v(c).mul(.96f), 1.9f + .2f * Mth.sin(age), age * .06f, al(HOT, .55f)); glow(c, 1.6f, HOT, .35f); }
        impact(B, T, (age - 11) / 14, 1.25f); impact(Stuff.STAR, T, (age - 11) / 11, 1.1f);
    }

    /** stars drop out of the sky one after the other on an area, each landing in the other magic */
    void fall(Vector3f C, float R, Stuff B) {
        for (int i = 0; i < 9; i++) { float a = i * 2.4f + r(0, 5) * 6, q = R * Mth.sqrt((i + .4f) / 9), born = i * 2.6f, t = (age - born) / 7; if (t <= 0) continue; Vector3f g = v(C).add(Mth.cos(a) * q, .05f, Mth.sin(a) * q), top = v(g).add(-2.6f, 7.5f, 0); if (t < 1) { Vector3f c = mix(top, g, t * t * .4f + t * .6f), up = v(top).sub(g).normalize(); float sz = .62f; Path f = u -> v(c).fma(u * Math.min(2.6f, t * 5), up); if (B == Stuff.WATER) water(f, 7, u -> .16f * (1 - u), .92f, 2.6f); else if (material(B) || B == Stuff.CHAIN || B == Stuff.THORN) dress(B, f, .08f, 1, 2); else streak(v(c), f.at(1), .5f, VfxBlend.ADD, al(HOT, .8f), al(HOT, 0));
                pose(c, v(c).negate(), 1); Vector3f z = v(Y).mul(Mth.cos(age * .4f + i)).fma(Mth.sin(age * .4f + i), X), x = v(z).cross(Z), y = v(Z); Z.set(z); X.set(x); Y.set(y); s = sz; o.set(c).fma(-.5f * s, Z); paint(MixParts.Surface.GLINT.ordinal(), 0xFFFFD85A); body(MixParts.Body.STAR, i, false); spr(SPARK, VfxBlend.ADD, c, 1.3f, i, al(HOT, .8f)); } else { if (material(B)) impact(B, g, (age - born - 7) / 12, .75f); if (B != Stuff.STAR) impact(Stuff.STAR, g, (age - born - 7) / 9, material(B) ? .5f : .8f); } }
        if (!material(B)) round(B, C, R * .9f, back(age / 8) * sm((D - age) / 6)); if (B == Stuff.WATER) { float k = sm(age / 12) * sm((D - age) / 6); for (int i = 0; i < 3; i++) { float t = Mth.frac(age * .05f + i / 3f), q = R * (.25f + .85f * t); s = 1; water(u -> { float a = u * Mth.TWO_PI; return v(C).add(Mth.cos(a) * q, .06f, Mth.sin(a) * q); }, 26, u -> .13f * k * Mth.sin(Mth.PI * t), .9f, 9); } }
    }

    /** lightning thrown from the hand out of a small cloud */
    void fork(Vector3f F, Vector3f T, Stuff B) {
        float k = sm((D - age) / 5), go = cl(age / 3); Vector3f d = v(T).sub(F), tip = v(F).fma(go, d), x = side(v(d).normalize()); cloud(F, .55f, .28f, .55f, 11, .62f * room(F), 0xFF3C4664, 0xFFB4C0D8, back(age / 4) * sm((D - age) / 6));
        if (k > .1f && age < 13) { zap(F, tip, .075f * k, 0xFF4AA8FF, 6, 1); for (int i = -1; i <= 1; i += 2) zap(v(F).fma(.3f, d), v(tip).fma(i * 1.2f * go, x).add(0, .5f * i, 0), .035f * k, 0xFF4AA8FF, 3, 2 + i); }
        if (B == Stuff.GRAVITY) { for (int i = 0; i < 5; i++) { float t = Mth.frac(i / 5f + age * .09f); if (t > go || k < .05f) continue; Vector3f n = v(d).normalize(), y = v(n).cross(x); s = 1; paint(LIT, VIOLET); hoop(v(F).fma(t, d), x, y, (.62f - .36f * t) * k, (.62f - .36f * t) * k, .030f, 12, 1); } weight(v(T), .62f * back((age - 3) / 4) * sm((D - age) / 5)); } else escort(B, t -> v(F).fma(t, d), go, .42f, k, d.length());
        impact(Stuff.STORM, T, (age - 3) / 12, 1.1f); impact(B, T, (age - 4) / 14, 1.1f);
    }
    /** a ball of weight: black, a bright rim, light bent round it in rings, dust falling in */
    void weight(Vector3f c, float r) {
        if (r < .05f) return; glow(c, r * 2.6f, VIOLET, .75f); spr(8, VfxBlend.ADD, c, r * 3.1f, age * .05f, al(0xFF6A3AD0, .55f)); frame(v(c).fma(-r, UP), UP, r * 2, 0); paint(EDGE, 0xFF1A0E30); lathe(0, 0, 0, 1, 10, .55f, .02f, .31f, .45f, .5f, .45f, .31f, .02f);
        for (int i = 0; i < 3; i++) { float a = age * .10f + i * 1.05f; Vector3f u = v(Mth.cos(a), 0, Mth.sin(a)), w = v(-Mth.sin(a) * .45f, .89f, Mth.cos(a) * .45f); if (i == 0) { u.set(1, 0, 0); w.set(0, .22f, .97f); } s = 1; paint(LIT, i == 0 ? 0xFFD8B8FF : VIOLET); hoop(c, u, w, r * (1.55f + .2f * i), r * (1.55f + .2f * i), r * (i == 0 ? .055f : .030f), 18, 1); }
        for (int i = 0; i < 16; i++) { float t = Mth.frac(age * .05f + rnd(i, 25)), a = i * 2.4f, y = rnd(i, 26) * 2 - 1; Vector3f dir = v(Mth.cos(a), y, Mth.sin(a)).normalize(), p = v(c).fma(r * (3.4f - 2.4f * t), dir), q = v(c).fma(r * (3.4f - 2.4f * t) + r * .5f, dir); streak(p, q, r * .05f, VfxBlend.ADD, al(0xFFC8A0FF, Mth.sin(Mth.PI * t)), al(VIOLET, 0)); }
    }

    /** a sphere of weight comes down on the target and presses the ground in */
    void press(Vector3f T, Stuff B) {
        float g = back(age / 6) * sm((D - age) / 5), t = sm((age - 7) / 6); Vector3f floor = v(T).add(0, -1.1f, 0), c = v(floor).add(0, Mth.lerp(t * t, 4.3f, 1.35f), 0); float r = .85f * g;
        if (B == Stuff.STORM && g > .1f) { cloudRing(c, r * 1.95f, r * .62f, 22, r * 1.05f, g); } weight(c, r); if (B == Stuff.STORM && g > .4f) for (int i = 0; i < 4; i++) { float a = i * Mth.HALF_PI + (int) (age / 3); zap(v(c).add(Mth.cos(a) * r * 1.2f, -.3f * r, Mth.sin(a) * r * 1.2f), v(floor).add(Mth.cos(a) * 1.3f, .05f, Mth.sin(a) * 1.3f), .040f, 0xFF6AB8FF, 2, i); } else if (B != Stuff.STORM) round(B, floor, 2.05f, g);
        crater(floor, 2.0f, t * sm((D - age) / 5)); for (int i = 0; i < 3; i++) { float q = Mth.frac(age * .10f + i / 3f); s = 1; paint(LIT, VIOLET); if (t > .2f && g > .3f) hoop(v(floor).add(0, .15f + 2.2f * (1 - q), 0), v(1, 0, 0), v(0, 0, 1), 1.7f - .5f * q, 1.7f - .5f * q, .028f, 18, 1); } rubble(v(floor).add(0, .2f, 0), 2.3f * t, .20f * t * sm((D - age) / 5), 8, .5f * Mth.sin(Mth.PI * cl((age - 9) / 9)));
    }
    /** a belt of cloud that turns round something */
    void cloudRing(Vector3f c, float R, float h, int n, float size, float k) {
        Vector3f[] p = new Vector3f[n]; Integer[] id = new Integer[n]; for (int i = 0; i < n; i++) { float a = i * Mth.TWO_PI / n + age * .11f, q = R * (.88f + .24f * rnd(i, 53)); p[i] = v(c).add(Mth.cos(a) * q, h * (rnd(i, 54) - .5f) + .22f * R * Mth.sin(a * 1 + .6f), Mth.sin(a) * q); id[i] = i; }
        java.util.Arrays.sort(id, (i, j) -> Float.compare(p[j].lengthSquared(), p[i].lengthSquared())); for (int i : id) spr(CLOUD + i % 4, VfxBlend.ALPHA, p[i], size * (.7f + .5f * rnd(i, 55)) * k, 0, VfxVertexBuffer.lerpColor(0xFF3A4462, 0xFFB8C4DC, cl(rnd(i, 54))));
    }

    /** a rain storm that moves over an area: cloud above, rain below, lightning in it */
    void front(Vector3f C, float R, Stuff B) {
        float g = sm(age / 8), k = g * sm((D - age) / 8), top = 5.2f; Vector3f c = v(C).add(0, top, 0); if (k < .03f) return; boolean heavy = B == Stuff.GRAVITY; rain(C, R * .92f, top - .3f, heavy ? 95 : 80, k, heavy ? 0xFFC0B4FF : 0xFFB8DCFF, heavy);
        cloud(c, R * 1.05f, .62f, R * 1.05f, 46, 2.5f, heavy ? 0xFF2E2A4E : 0xFF39435E, heavy ? 0xFF9A94BC : 0xFFB4C0D6, k); int st = (int) (age / 5); if (age % 5 < 3 && k > .5f) { float a = rnd(st, 65) * Mth.TWO_PI, q = R * .7f * rnd(st, 66); Vector3f p = v(C).add(Mth.cos(a) * q, 0, Mth.sin(a) * q); zap(v(p).add(.4f, top - .4f, 0), p, .065f, 0xFF6AB8FF, 6, st); impact(Stuff.BOLT, p, .2f + (age % 5) * .1f, .6f); glow(c, R * 1.4f, 0xFF8AB8FF, .35f); }
        if (heavy) { weight(v(c).add(0, -.55f, 0), .62f * k); crater(C, R * .88f, k); rubble(v(C).add(0, .1f, 0), R * .6f, .16f * k, 7, .06f); } else round(B, C, R * .85f, k);
    }

    /** a beast (or a corpse) leaps at the target and bites; time lets its past selves hang in the air */
    void pounce(Vector3f F, Vector3f T, Stuff A, Stuff B) {
        Vector3f d = v(T).sub(F); float L = d.length(), hop = 1.0f + .05f * L; Vector3f n = v(d).normalize(), at = v(T).fma(A == Stuff.BEAST ? -1.15f : -.95f, n); Path p = t -> v(F).lerp(at, t).add(0, -.35f + hop * 4 * t * (1 - t) * .55f + .30f * t, 0);
        float t = cl((age - 1) / 11), k = sm(age / 3) * sm((D - age) / 4), bite = sm((age - 9) / 3); if (k < .03f) return; Vector3f fw = v(p.at(Math.min(1, t + .04f))).sub(p.at(t - .04f)); if (t >= 1) fw.set(n);
        if (B == Stuff.TIME) { ghost = true; for (int i = 0; i < 3; i++) { float q = .10f + .27f * i; if (q > t - .12f) break; Vector3f e = p.at(q); wolfOrCorpse(A, B, e, v(p.at(q + .04f)).sub(p.at(q - .04f)), 1.45f * sm((D - age) / 4), q * 8, .3f, 0xFFFFC850); } ghost = false; Vector3f c = v(T).add(0, 1.75f, 0); clock(c, v(c).negate(), .78f * back((age - 2) / 5) * sm((D - age) / 4), t < 1 ? .55f + .45f * t : 1.0f + (age - 12) * .004f, 1); }
        else if (B == Stuff.CHAIN) { Vector3f e = v(p.at(t)); chain(u -> mix(F, e, u).add(.0f, -.55f * Mth.sin(Mth.PI * u) * (1 - t * .6f), 0), Math.max(3, (int) (L * t * 3.4f)), .19f); }
        Vector3f c = p.at(t); wolfOrCorpse(A, B, c, fw, 1.45f * k, 1.2f + t * 5, t < .5f ? .35f + t : 1 - .75f * bite, 0xFFB07038); if (B == Stuff.FIRE) { jet(u -> p.at(Math.max(0, t - .45f * u)), 0, 1, .3f, .5f, .62f, 26, .06f, k, 0); burn(u -> v(c).add(0, .22f, 0).fma((u - .5f) * 1.5f, v(fw).normalize()), 14, .46f, k, 0); } else if (B != Stuff.TIME && B != Stuff.CHAIN) { Path w = u -> v(p.at(Math.max(0, t - .42f * (1 - u)))); if (B == Stuff.BEAST) wolf(v(c).add(0, -.55f, 0).fma(-.9f, v(fw).normalize()), fw, 1.1f * k, 1.2f + t * 5, .6f, 0xFFB07038, true); else if (B == Stuff.TIME || B == Stuff.CHAIN) { } else escort(B, w, 1, .62f, k, 3.2f); }
        if (A == Stuff.SOUL) jet(u -> p.at(Math.max(0, t - .5f * u)), 0, 1, .3f, .7f, .55f, 18, .08f, .75f * k, SOUL);
        if (age > 11) { claw(T, (age - 11) / 6, 1.1f, B == Stuff.TIME ? HOT : 0xFFD8FFF0); impact(B == Stuff.TIME ? Stuff.STAR : A == Stuff.SOUL ? Stuff.SOUL : B, T, (age - 11) / 10, .8f); }
    }
    void wolfOrCorpse(Stuff A, Stuff B, Vector3f p, Vector3f fw, float size, float run, float jaw, int col) { if (A == Stuff.BEAST) wolf(p, fw, size, run, jaw, col, true); else corpse(v(p).add(0, .15f, 0), fw, size * 1.12f, 1, B == Stuff.CHAIN); }
    /** four cuts side by side */
    void claw(Vector3f c, float t, float r, int col) {
        if (t <= 0 || t >= 1) return; Vector3f to = v(c).negate().normalize(), x = v(ctx.camRight), y = v(ctx.camUp), m = v(c).fma(.55f, to); for (int i = 0; i < 4; i++) { float o1 = (i - 1.5f) * .28f * r, a = cub(t * 2.5f), b0 = sm(t * 2 - .8f); Vector3f p0 = v(m).fma(o1 + .5f * r, x).fma(.85f * r, y), p1 = v(m).fma(o1 - .5f * r, x).fma(-.85f * r, y), q0 = mix(p0, p1, b0), q1 = mix(p0, p1, a), mid = mix(q0, q1, .5f).fma(.12f * r, x); stroke(q0, mid, q1, .20f * r, col); stroke(q0, mid, q1, .10f * r, WHITE); }
    }

    /** the blow lands late: a clock stands over the target, and when its hand reaches twelve the other magic strikes */
    void skip(Vector3f T, Stuff B) {
        float hit = 15, g = back(age / 5) * sm((D - age) / 5), t = cl(age / hit); Vector3f c = v(T).add(0, .55f, 0), to = v(T).negate(); to.y *= .3f; to.normalize(); Vector3f w = v(c).fma(-.95f, to).add(0, .35f, 0); clock(w, to, 1.55f * g, age < hit ? sm(t) : 1, 1); spr(SPARK, VfxBlend.ADD, v(w).fma(.2f, to).add(0, 1.5f * g, 0), 1.6f * sm((age - hit + 2) / 2) * sm((D - age) / 6), 0, al(HOT, 1));
        if (B == Stuff.BEAST) { float a = cl((age - hit + 5) / 6); if (a > 0) { Vector3f sd = v(UP).cross(to).normalize(), p = v(T).fma(-1.5f + .5f * a, sd).fma(.55f, to).add(0, .1f + .3f * Mth.sin(a * 3), 0); wolf(p, v(sd).fma(-.25f, to), 1.35f * back(a * 1.2f) * sm((D - age) / 4), 1.5f + a * 3, a < .7f ? 1 : .2f, 0xFFB07038, true); } } else if (age > hit) round(B, v(T).add(0, -1.15f, 0), 1.35f, back((age - hit) / 4) * sm((D - age) / 4));
        if (age > hit) { if (B == Stuff.BEAST) { claw(T, (age - hit) / 7, 1.35f, HOT); impact(Stuff.STAR, T, (age - hit) / 10, .9f); } else impact(B, T, (age - hit) / 13, 1.25f); }
    }
    /** beasts circle an area on the rim of a dial */
    void pack(Vector3f C, float R, Stuff B) {
        float g = back(age / 7) * sm((D - age) / 7); if (g < .04f) return; if (B == Stuff.TIME) { dial(C, R * .95f * g, age * .035f); } for (int i = 0; i < 4; i++) { float a = i * Mth.HALF_PI + age * .085f; Vector3f f = v(-Mth.sin(a), 0, Mth.cos(a)); if (B == Stuff.TIME) { ghost = true; float b = a - .42f; wolf(v(C).add(Mth.cos(b) * R * .78f, .80f, Mth.sin(b) * R * .78f), v(-Mth.sin(b), 0, Mth.cos(b)), 1.3f * g, age * .55f + i - 1.2f, .2f, 0xFFFFC850, true); ghost = false; } wolf(v(C).add(Mth.cos(a) * R * .78f, .80f + .08f * Mth.sin(age * .55f + i), Mth.sin(a) * R * .78f), f, 1.35f * g, age * .55f + i, .3f + .3f * Mth.sin(age * .3f + i), 0xFFB07038, true); }
        if (B == Stuff.FIRE) for (int i = 0; i < 4; i++) { float a0 = i * Mth.HALF_PI + age * .085f; burn(u -> { float a = a0 - .45f + .6f * u; return v(C).add(Mth.cos(a) * R * .78f, .55f + .65f * u, Mth.sin(a) * R * .78f); }, 16, .55f, g, 0); } else if (B != Stuff.TIME) round(B, C, R * 1.06f, g);
    }
    /** a clock lying on the ground: rim, twelve marks, two hands. All of it stands a little proud of the grass */
    void dial(Vector3f C, float R, float hour) {
        s = 1; Vector3f c = v(C).add(0, .07f, 0), x = v(1, 0, 0), z = v(0, 0, 1); paint(MixParts.Surface.GLINT.ordinal(), GOLD); hoop(c, x, z, R, R, .075f, 32, 1); hoop(c, x, z, R * .80f, R * .80f, .035f, 28, 1); for (int i = 0; i < 12; i++) { float a = i * Mth.PI / 6; Vector3f d = v(Mth.cos(a), 0, Mth.sin(a)); bar(v(c).fma(R * (i % 3 == 0 ? .82f : .87f), d), v(c).fma(R * .97f, d), i % 3 == 0 ? .085f : .045f, i % 3 == 0 ? .085f : .045f, 4, 1.1f); }
        for (int j = 0; j < 2; j++) { float a = (j == 0 ? hour : hour / 12) * Mth.TWO_PI, L = R * (j == 0 ? .76f : .5f); Vector3f d = v(Mth.cos(a), 0, Mth.sin(a)); paint(EDGE, 0xFFFFE8A8); bar(v(c).add(0, .05f, 0).fma(-.12f * R, d), v(c).add(0, .05f, 0).fma(L, d), .075f - .015f * j, .02f, 4, 1.1f); } frame(v(c), UP, .3f, 0); paint(EDGE, GOLD); ball(0, 0, .2f, .5f, 0, 1.1f);
    }

    /** a flying cut of steel, swords behind it, charged by the other magic */
    void slash(Vector3f F, Vector3f T, Stuff B) {
        Vector3f d = v(T).sub(F), n = v(d).normalize(), x = side(n), y = v(x).cross(n); if (y.y < 0) y.negate(); float t = cl(age / 9), k = sm((D - age) / 4); Vector3f[] tip = new Vector3f[5];
        for (int i = 0; i < 5; i++) { float u = (i - 2) / 2f, lag = Math.abs(u) * .13f, q = cl(t * 1.15f - lag), z = 1.45f; Vector3f c = v(F).fma(q, d).fma(u * 1.15f * sm(q * 3), v(y).mul(.8f).fma(.6f, x)), ax = v(n).fma(u * .22f * (1 - q), y); float grow = back(age / 3 - Math.abs(u) * .5f) * k; tip[i] = v(c); if (grow < .05f) continue; blade(v(c).fma(-1.1f * z, v(ax).normalize()), ax, z * grow, i * .5f + .8f); tip[i] = P(0, 0, .6f); Vector3f tl = P(0, 0, .05f), en = v(tl).fma(-1.7f * Math.min(1, q * 3) * sm((1 - q) * 5), n); streak(tl, en, .22f, VfxBlend.ADD, al(followCol, .75f), al(followCol, 0)); }
        if (B == Stuff.BOLT) { if (k > .2f) for (int i = 0; i < 4; i++) { zap(tip[i], tip[i + 1], .035f, 0xFF6AD8FF, 2, i); zap(tip[i], v(tip[i]).fma(-1.6f, n).fma((rnd(i + (int) (age / 2), 3) - .5f) * 1.2f, y), .022f, 0xFF6AD8FF, 1, 9 + i); } } else if (!material(B)) escort(B, u -> v(F).fma(u, d), t, .85f, k, d.length()); else for (int i = 0; i < 5; i += 2) { Vector3f p = tip[i]; dress(B, u -> v(p).fma(-1.6f * (1 - u), n), .09f, k, 1.6f); }
        impact(B, T, (age - 8) / 12, 1.15f); if (age > 8) claw(T, (age - 8) / 7, 1.2f, followCol);
    }
    /** one bolt out of the sky, and what it carries strikes with it */
    void strike(Vector3f T, Stuff B) {
        Vector3f floor = v(T).add(0, -1.15f, 0), top = v(floor).add(.7f, 8.5f, 0); float t = cl((age - 2) / 4), k = sm((D - age) / 6), e = t * t; cloud(v(top).add(-.4f, .1f, 0), 1.9f, .4f, 1.9f, 18, 1.5f, 0xFF3A4462, 0xFFB4C0D8, sm(age / 3) * sm((D - age) / 7));
        if (B == Stuff.BLADE) { float L = 3.4f, sink = .22f; Vector3f end = v(floor).add(0, -sink * L, 0), pt = mix(v(top), end, e); blade(v(pt).add(0, L * 1.12f, 0), v(0, -1, 0), L * sm(age / 2) * k, .5f); Vector3f h = v(pt).add(0, L * 1.1f, 0); if (k > .2f) { zap(top, h, .07f, 0xFF4AB8FF, 4, 0); if (t >= 1) for (int i = 0; i < 3; i++) zap(h, v(floor).add((rnd(i + (int) (age / 2), 4) - .5f) * .8f, .3f, (rnd(i + (int) (age / 2), 5) - .5f) * .8f), .032f, 0xFF6AD8FF, 3, 3 + i); } } else { if (k > .2f) zap(top, mix(top, floor, e), .09f, 0xFF4AB8FF, 8, 0); if (t >= 1) { round(B, floor, 1.5f, back((age - 6) / 4) * k); impact(B, v(floor).add(0, .9f, 0), (age - 6) / 13, 1.15f); } }
        if (t >= 1) { for (int i = 0; i < 7; i++) { float a = i * Mth.TWO_PI / 7 + (int) (age / 3) * .7f; if (age < D - 8) zap(v(floor).add(0, .1f, 0), v(floor).add(Mth.cos(a) * 2.1f, .06f, Mth.sin(a) * 2.1f), .032f, 0xFF6AD8FF, 2, i); } rubble(floor, 1.0f, .20f * k, 9, .35f * Mth.sin(Mth.PI * cl((age - 6) / 8))); if (age < 14) light(FLASH, v(floor).add(0, .5f, 0), 5 * (1 - (age - 6) / 8), .3f, al(0xFFD8F4FF, 1 - (age - 6) / 8)); }
    }

    /** a volley of clear ice points */
    void needles(Vector3f F, Vector3f T, Stuff B) {
        Vector3f d = v(T).sub(F), n = v(d).normalize(), x = side(n), y = v(x).cross(n); float L = d.length(); for (int i = 0; i < 9; i++) { float a = i * 2.4f, w = i == 0 ? 0 : .30f + .42f * r(i, 15), t = (age - 3 - i * .55f) / 7, g = back((age - i * .3f) / 4) * sm((D - age) / 5); if (g < .05f) continue; Vector3f off = v(x).mul(Mth.cos(a) * w).fma(Mth.sin(a) * w, y), c = v(F).fma(cl(t), d).fma(.35f + .75f * sm(t * 2), off).fma(.6f, n); boolean stuck = t >= 1; float len = 1.35f * g; crystal(v(c).fma(-len, n), n, len, .115f * g);
            if (!stuck) { streak(v(c).fma(-len * .8f, n), v(c).fma(-len - 1.4f * cl(t * 3), n), .16f, VfxBlend.ADD, al(0xFFB8E4FF, .7f), al(0xFFB8E4FF, 0)); if (B == Stuff.FIRE) burn(u -> v(c).fma(-len * (1.6f - u), n), 5, .30f, 1, 0); else if (i % 3 == 0 && material(B)) dress(B, u -> v(c).fma(-len * (1.7f - u), n), .055f, g, 1.6f); } else if (i % 2 == 0) spr(SPARK, VfxBlend.ADD, v(c).fma(-.2f, n), .6f * Math.abs(Mth.sin(age * .4f + i)), i, al(WHITE, 1)); }
        if (!material(B) && age < 13) escort(B, u -> v(F).fma(u, d), cl((age - 3) / 8), .75f, sm(age / 3) * sm((13 - age) / 2), L); impact(Stuff.ICE, T, (age - 10) / 16, 1.0f); mist(T, 1.6f, 1.1f, 6, sm((age - 9) / 4) * sm((D - age) / 6), 0xFFE8F6FF); if (B == Stuff.THORN && age > 10) for (int i = 0; i < 4; i++) { float a = i * Mth.HALF_PI + .6f, g = back((age - 10 - i * .6f) / 5) * sm((D - age) / 5); if (g < .05f) continue; Vector3f o2 = v(Mth.cos(a), 0, Mth.sin(a)); cane(u -> v(T).add(0, -1.05f, 0).fma(1.1f * (1 - u * u * .85f) * 1, o2).add(0, 2.1f * u * g, 0), 6, .06f, .025f, 2); crest(Stuff.THORN, v(T).add(0, -1.05f + 2.1f * g, 0).fma(.18f, o2), v(o2).add(0, .8f, 0), .5f, g, i); } else if (B != Stuff.THORN) impact(B, T, (age - 11) / 12, .9f);
    }
    /** a narrow jet of fire that burns through a line; the other magic goes with it */
    void lance(Vector3f F, Vector3f T, Stuff B) {
        Vector3f d = v(T).sub(F); float go = cl(age / 6) * 1.02f, tail = sm((age - D + 9) / 9); Path f = t -> v(F).fma(t, d); if (B == Stuff.BEAST) { float t = cl(age / 9); Vector3f c = v(F).fma(t * .86f, d).add(0, .55f * Mth.sin(Mth.PI * t) - .1f, 0); wolf(c, d, 1.5f * sm(age / 2) * sm((D - age) / 5), 1.2f + t * 5, t < .8f ? 1 : .3f, 0xFFFF8A2A, false); jet(f, tail, Math.min(go, t), .25f, .55f, .70f, 60, .10f, 1, 0); burn(u -> v(c).add(0, .18f, 0).fma((u - .55f) * 1.5f / d.length(), d), 16, .52f, sm((D - age) / 5), 0); }
        else { jet(f, tail, go, .08f, .7f, .85f, 90, .085f, 1, 0); escort(B, f, Math.min(1, go), .62f, sm((D - age) / 6), d.length()); if (B != Stuff.TIME) impact(B, v(T).fma(-.4f, v(d).normalize()), (age - 8) / 14, 1.1f); }
        impact(Stuff.FIRE, T, (age - 7) / 15, 1.35f); glow(T, 2.4f, 0xFFFF8A20, .4f * sm((age - 6) / 3) * sm((D - age) / 6));
    }
}
