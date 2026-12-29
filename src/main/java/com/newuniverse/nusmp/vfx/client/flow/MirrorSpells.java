package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Mirror Magic as Gauche fights with it: oval mirrors in gold-bronze frames that float beside him, and straight white rays with a lilac edge that fold sharply at every glass.
 */
final class MirrorSpells extends MagicArt {
    private static final String[] PAGES = {"reflect_ray", "reflect_refrain", "large_reflect_ray", "real_double", "double_reflect_refrain", "full_reflection", "mirrors_brigade", "reflect_iris", "mirrors_meteorite", "large_reflect_refrain"};
    private static final float TAU = 6.2832f, PI = 3.1416f; private static final int KIT = picture("magic_kit_mirror"), WHITE = 0xFFFFFFFF, LILAC = 0xFFA884FF, PALE = 0xFFDCCBFF, DEEP = 0xFF7A4CE0;
    private static float G;
    /** 0 = no bright moments (the setting for flashing effects), 1 = all of it. */
    static float GLARE = 1;
    @Override String[] pages() { return PAGES; }
    @Override boolean caster(int spell) { return spell == 3; }
    @Override boolean turns(int spell) { return spell == 5; }
    @Override float seek(int spell, int part, float size) { return spell == 5 && part == com.newuniverse.nusmp.vfx.SpellLooks.ZONE ? 14 : 0; }
    private static float ox;
    /** The tick the light strikes; the one long drawing of Reflect Ray speaks for all its rays. */
    @Override float blow(int spell, float dur) { return switch (spell) { case 0 -> dur > 20 ? 2.3f : -1; case 1 -> dur < 40 ? 2.9f : -1; case 2 -> 4.4f; case 4 -> 3; case 9 -> 4.8f; default -> -1; }; }
    private static void ground(float g) { G = g; Glass.G = g; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        ground(spell == 4 || spell == 0 && dur > 20 ? -1.47f : -1.62f); ox = spell == 0 && dur <= 20 ? 1.3f : spell == 2 ? 1.2f : 0;
        switch (spell) { case 0 -> { if (dur > 20) shoulder(m, t, dur); else shot(m, t, len, p); } case 1 -> fold(m, t, 0, 0, len); case 2 -> large(m, t, dur, len, p); case 4 -> twice(m, t, dur, len); case 5, 6 -> thrown(m, t, 0, len, p); case 7 -> gaze(m, t, dur, len); case 9 -> lane(m, t, dur, len); default -> { return false; } } return true; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { ground(0.03f); switch (spell) { case 1 -> fan(m, t, dur); case 5 -> wall(m, t, dur); case 6 -> brigade(m, t, dur, r); case 8 -> marked(m, t, dur, r); default -> { return false; } } return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { ground(spell == 1 ? -1.62f : -0.97f); switch (spell) { case 1 -> fold(m, t, -1.6f, -0.12f, 7); case 3 -> step(m, dur < 30 ? t + 9 : t, dur < 30 ? dur + 9 : dur); case 5, 6 -> thrown(m, t, 0.4f, 6, p); case 8 -> fall(m, t, p); default -> { return false; } } return true; }

    // ------------------------------------------------------------------ the mirror
    private static final int SIDES = 10; private static final float[] OVAL = new float[SIDES * 2], Q = new float[20], F = new float[10]; private static final int[] C = new int[4];
    private static float yaw, tip;
    /** Turns the glass at x, y, z so that light from a goes on to b. */
    private static void between(float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz) {
        ax -= x; ay -= y; az -= z; bx -= x; by -= y; bz -= z; float a = 1 / (float) Math.sqrt(ax * ax + ay * ay + az * az), b = 1 / (float) Math.sqrt(bx * bx + by * by + bz * bz), nx = ax * a + bx * b, ny = ay * a + by * b, nz = az * a + bz * b;
        yaw = (float) Math.atan2(nx, nz); tip = (float) Math.atan2(ny, Math.sqrt(nx * nx + nz * nz)); }
    /** The way his mirrors hang: the one side to him, the other to the foe, turned in towards the middle by {@code in}. */
    private static void show(float x, float y, float z, float eye, float in) { float l = 1 / (float) Math.sqrt(x * x + (y - eye) * (y - eye) + z * z), nx = -x * l, ny = 0.6f * (eye - y) * l, nz = -z * l - in * Math.signum(z); yaw = (float) Math.atan2(nx, nz); tip = (float) Math.atan2(ny, Math.sqrt(nx * nx + nz * nz)); }
    /** What the glass at x, y, z shows of a ray that passes before it. */
    private static void shows(MagicMesh m, float x, float y, float z, float h, float t, float x0, float y0, float z0, float x1, float y1, float z1, float w, float on) {
        if (on <= 0.02f) return; float p = h / 64; Glass.plane(x, y, z, yaw + 0.06f * sin(t * 0.13f), tip, 0); Glass.both = true; boolean seen = Glass.look(m); Glass.both = false; if (!seen) return; for (int i = 0; i < SIDES; i++) { float a = TAU * (i + 0.5f) / SIDES; Glass.IN[i * 2] = 28 * p * cos(a); Glass.IN[i * 2 + 1] = 42 * p * sin(a); } Glass.in = SIDES; Glass.lift = 0.02f;
        Glass.mirrored(m, x0, y0, z0, x1, y1, z1, 1.7f * w * on, PALE); Glass.mirrored(m, x0, y0, z0, x1, y1, z1, w * on, WHITE); }
    private static void corner(int k, float a, float b, float n, int c) { for (int i = 0; i < 3; i++) Q[k * 5 + i] = Glass.O[i] + Glass.A[i] * a + Glass.B[i] * b + Glass.N[i] * n; Q[k * 5 + 3] = Glass.WU; Q[k * 5 + 4] = Glass.WV; C[k] = c; }
    private static void uv(int k, float a, float down) { Q[k * 5 + 3] = (256 + down) / 512f; Q[k * 5 + 4] = (128 - a) / 512f; }
    private static final int FAR = 0, NEAR = 1, CLEAR = 2;
    /** One mirror, {@code h} = half its height with the frame. {@code on} 0..1: it turns out of a line of light; {@code lit}: how full of light the glass is. True = one looks into the glass and may draw what stands in it before {@link #frame}. About 24 faces, far ones 5. */
    private static boolean mirror(MagicMesh m, float x, float y, float z, float yaw, float tip, float h, float on, float lit, float t, int how) {
        px = 0; if (on <= 0.01f) return false; float o = ease(on), s = h * (0.45f + 0.55f * o); px = s / 64; thick = 5.5f * px; Glass.plane(x, y, z, yaw + 1.5f * (1 - o) + 0.06f * sin(t * 0.13f), tip, 0); Glass.both = how != CLEAR; front = Glass.look(m); Glass.both = false;
        if (on < 1) { float k = sin(PI * on); for (int i = 0; i < 2; i++) { line(m, x, y - h * 1.25f, z, x, y + h * 1.25f, z, (i == 0 ? 0.20f : 0.05f) * h * k, i == 0 ? alpha(LILAC, 0.7f) : WHITE, i == 0); } }
        if (how != FAR) for (int i = 0; i < SIDES; i++) {                          // the frame has a side of its own, as deep as a hand
            float a = TAU * i / SIDES, b = TAU * (i + 1) / SIDES, c = (a + b) / 2, u = cos(c), v = sin(c), e = 0; for (int q = 0; q < 3; q++) e += (Glass.E[q] - Glass.O[q]) * (Glass.A[q] * u + Glass.B[q] * v); if (e < 35 * px) continue;
            int top = blend(0xFF3A2A12, 0xFFC09A54, 0.5f + 0.5f * v); corner(0, 35.5f * px * cos(a), 53 * px * sin(a), thick / 2, top); corner(1, 35.5f * px * cos(a), 53 * px * sin(a), -thick / 2, blend(top, 0xFF2A1D0C, 0.5f)); corner(2, 35.5f * px * cos(b), 53 * px * sin(b), -thick / 2, C[1]); corner(3, 35.5f * px * cos(b), 53 * px * sin(b), thick / 2, top); m.face(KIT, false, Q, C); }
        for (int i = 0; i < SIDES; i++) { float a = TAU * (i + 0.5f) / SIDES; OVAL[i * 2] = 32 * px * cos(a); OVAL[i * 2 + 1] = 48 * px * sin(a); }
        light = lit; if (!front) { Glass.set(OVAL, SIDES); Glass.veil(m, alpha(PALE, 0.10f + 0.5f * lit)); return false; }
        if (how == FAR) { Glass.set(OVAL, SIDES); Glass.lay(m, 0xFFB9C7D2, 0); Glass.lift += 0.01f; } else Glass.glass(m, OVAL, SIDES, 0.13f, 0.10f); return true;
    }
    private static float px, thick, light; private static boolean front;
    /** The glint that wanders as you walk past, the light in the glass, and the frame over all. */
    private static void frame(MagicMesh m, float t, int how) {
        if (px == 0) return; if (front) { if (how != FAR) Glass.sheen(m, 60 * px, t, 1); if (light > 0.01f) { Glass.lift += 0.004f; Glass.set(OVAL, SIDES); Glass.veil(m, alpha(PALE, 0.72f * light)); Glass.lift += 0.004f; for (int i = 0; i < Glass.n; i++) { Glass.P[i * 4] *= 0.66f; Glass.P[i * 4 + 1] *= 0.70f; } Glass.veil(m, alpha(WHITE, 0.9f * light)); } }
        float n = (front ? 1 : -1) * thick * 0.55f; for (int s = -1; s < 2; s += 2) { float a = s < 0 ? -48 : 0, b = s < 0 ? 0 : 48; int hi = front ? 0xFFFFFFFF : 0xFFB8A890, lo = front ? 0xFFD8C8B0 : 0xFF8A7A66; for (int k = 0; k < 4; k++) { int j = front ? k : 3 - k; float u = j == 0 || j == 3 ? a : b, v = j < 2 ? -64 : 64; corner(k, u * px, v * px, n, v > 0 ? hi : lo); uv(k, Math.abs(u) * 0.998f + 0.04f, 64 - v * 0.999f); } m.face(KIT, false, Q, C); }
        if (front && light > 0.05f) { float d = 0.4f; m.halo(Glass.O[0], Glass.O[1], Glass.O[2], -d, 95 * px, alpha(LILAC, 0.55f * light)); }
    }
    private static void whole(MagicMesh m, float x, float y, float z, float yaw, float tip, float h, float on, float lit, float t, int how) { mirror(m, x, y, z, yaw, tip, h, on, lit, t, how); frame(m, t, how); }
    /** There from {@code from} on, away at {@code until}. */
    private static float there(float t, float from, float until) { return Math.min(clamp((t - from) / 2.2f), clamp((until - t) / 2.2f)); }

    // ------------------------------------------------------------------ the light
    /** A straight band: it swells out of a point, is broadest close behind it and grows thin on its way ({@code last} = what is left of its width at the end). */
    private static void band(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float w, float last, int c, boolean add) { for (int i = 0; i < 5; i++) { float f = i == 0 ? 0 : i == 1 ? 0.05f : i == 2 ? 0.25f : i == 3 ? 0.9f : 1, k = i == 0 ? 0.15f : i == 4 ? last * 0.4f : mix(1, last, f); m.point(mix(x0, x1, f), mix(y0, y1, f), mix(z0, z1, f), w * k, i == 0 || i == 4 ? alpha(c, 0.5f) : c); } m.ribbon(SOFT, add, 0, 0.5f); }
    private static void line(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float w, int c, boolean add) { m.point(x0, y0, z0, 0, c); m.point(mix(x0, x1, 0.5f), mix(y0, y1, 0.5f), mix(z0, z1, 0.5f), w, c); m.point(x1, y1, z1, 0, c); m.ribbon(SOFT, add, 0, 0.5f); }
    /** A ray: hard white with a lilac edge, straight, there at once; it goes by growing thin. {@code far} 0..1 how much of its way it has gone. */
    private static void ray(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float w, float on, float far, float t) {
        if (on <= 0.01f || far <= 0) return; far = Math.min(1, far); x1 = mix(x0, x1, far); y1 = mix(y0, y1, far); z1 = mix(z0, z1, far); w *= (0.35f + 0.65f * on) * (0.94f + 0.06f * sin(t * 5 + x1)); float a = Math.min(1, on * 1.6f), near = m.eye(0) - x0, up = m.eye(1) - y0, side = m.eye(2) - z0, last = far < 1 ? 0.25f : 0.55f; w = Math.min(w, 0.055f * (float) Math.sqrt(near * near + up * up + side * side));        // never broad before the eye
        band(m, x0, y0, z0, x1, y1, z1, w * 4.8f, last, alpha(DEEP, 0.34f * a), true); band(m, x0, y0, z0, x1, y1, z1, w * 3.0f, last, alpha(LILAC, 0.95f * a), false); band(m, x0, y0, z0, x1, y1, z1, w * 2.0f, last, alpha(PALE, a), false); band(m, x0, y0, z0, x1, y1, z1, w * 1.4f, last, alpha(WHITE, a), false); band(m, x0, y0, z0, x1, y1, z1, w, last, alpha(WHITE, a), false);
        if (y0 + y1 < 2 * G + 7) strip(m, x0, z0, x1, z1, 0.5f + 4 * w, alpha(PALE, 0.42f * a * lamp)); }
    private static float lamp = 1;                                                 // how much each of several rays side by side lights the ground
    /** Light cast on the ground under a ray. */
    private static void strip(MagicMesh m, float x0, float z0, float x1, float z1, float w, int c) { float dx = x1 - x0, dz = z1 - z0, l = Math.max(0.01f, (float) Math.sqrt(dx * dx + dz * dz)), u = -dz / l * w, v = dx / l * w; for (int i = 0; i < 5; i++) { float f = i / 4f, x = mix(x0, x1, f), z = mix(z0, z1, f); int k = i == 0 || i == 4 ? alpha(c, 0) : c; m.node(x - u, G + 0.03f, z - v, .5f, .5f, alpha(c, 0)); m.node(x, G + 0.03f, z, .5f, .5f, k); m.node(x + u, G + 0.03f, z + v, .5f, .5f, alpha(c, 0)); } m.net(SOFT, true, 3); }
    private static void pool(MagicMesh m, float x, float z, float r, int c) { for (int i = 0; i <= 12; i++) { float a = TAU * i / 12; m.node(x, G + 0.035f, z, .5f, .5f, c); m.node(x + r * cos(a), G + 0.035f, z + r * sin(a), .5f, .5f, alpha(c, 0)); } m.net(SOFT, true, 2); }
    /** The torn white star where light meets something, turned to the eye. */
    private static void star(MagicMesh m, float x, float y, float z, float r, int seed) {
        if (r < 0.02f) return; m.facing(x, y, z, F); for (int o = 0; o < 2; o++) { for (int i = 0; i <= 18; i++) { int q = i % 18; float a = TAU * q / 18 + seed, d = r * (o == 0 ? 1.22f : 1) * (q % 2 == 0 ? 0.42f + 0.16f * rnd(q, seed) : 0.62f + 0.55f * rnd(q, seed + 1)), u = d * cos(a), v = d * sin(a), b = 0.75f * r - 0.03f * o; m.node(x + F[0] * b, y + F[1] * b, z + F[2] * b, .5f, .5f, o == 0 ? PALE : WHITE); m.node(x + F[0] * b + F[3] * u + F[6] * v, y + F[1] * b + F[7] * v, z + F[2] * b + F[5] * u + F[8] * v, .5f, .5f, o == 0 ? PALE : WHITE); } m.net(SOFT, false, 2); } }
    /** The light folds at a glass: a short hard flash. */
    private static void flash(MagicMesh m, float x, float y, float z, float r, float e, int seed) { if (e < 0 || e > 4 || GLARE <= 0) return; float k = 1 - e / 4, ax = m.eye(0) - x, ay = m.eye(1) - y, az = m.eye(2) - z; r = Math.min(r, 0.15f * (float) Math.sqrt(ax * ax + ay * ay + az * az)); star(m, x, y, z, 0.62f * r * k * k * (0.9f + 0.2f * rnd((int) (e * 2), seed)), seed + (int) (e * 1.5f)); m.halo(x, y, z, -0.1f, 2.6f * r * k, alpha(LILAC, 0.6f * GLARE * k)); m.halo(x, y, z, -0.1f, 1.2f * r * k, alpha(WHITE, GLARE * k)); }
    /** A ray meets the foe: star, thin rays out of it, light on the ground, a burnt mark that cools, crumbs and dust. */
    private static void hit(MagicMesh m, float x, float y, float z, float p, float e, int seed) {
        if (e < 0) return; if (own(m)) x += 0.7f; float k = clamp(1 - e / 5);      // in his own view behind the foe, who stays to be seen
 if (k > 0) { flash(m, x, y, z, 1.25f * p, e, seed); pool(m, x, z, 3.2f * p, alpha(PALE, 0.9f * k)); for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = TAU * rnd(i, seed + 5), b = 0.9f * (rnd(i, seed + 6) - 0.35f), l = p * (1.4f + 1.8f * rnd(i, seed + 7)) * ease(e / 2 + 0.3f), dx = cos(a) * cos(b), dy = sin(b), dz = sin(a) * cos(b), s = 0.55f * e * p * 0.4f; line(m, x + dx * s, y + dy * s, z + dz * s, x + dx * (s + l), y + dy * (s + l), z + dz * (s + l), 0.05f * p * k, alpha(LILAC, k), false); line(m, x + dx * s, y + dy * s, z + dz * s, x + dx * (s + l), y + dy * (s + l), z + dz * (s + l), 0.025f * p * k, WHITE, false); } }
        float c = clamp(1 - e / 12); if (c <= 0) return; for (int i = 0; i <= 14; i++) { int q = i % 14; float a = TAU * q / 14, d = p * (0.55f + 0.5f * rnd(q, seed + 9)) * ease(e); m.node(x, G + 0.022f, z, .5f, .5f, alpha(0xFF1B1622, 0.75f * c)); m.node(x + d * cos(a), G + 0.022f, z + d * sin(a), .5f, .5f, alpha(0xFF1B1622, 0.15f * c)); } m.net(SOFT, false, 2); pool(m, x, z, 0.8f * p * c, alpha(LILAC, 0.8f * c));
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = TAU * rnd(i, seed + 11), v = p * (0.10f + 0.12f * rnd(i, seed + 12)), h = (0.28f + 0.2f * rnd(i, seed + 13)) * e - 0.035f * e * e, s = 0.07f * p * c; if (G + 0.1f + h < G) continue; m.sprite(SOFT, false, x + v * e * cos(a), G + 0.1f + h, z + v * e * sin(a), s, 0, i % 3 == 0 ? WHITE : 0xFF6E5A48); }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + seed, d = p * (0.4f + 1.3f * ease(e / 9)); m.sprite(SMOKE, false, x + d * cos(a), G + 0.25f + 0.05f * e, z + d * sin(a), p * (0.35f + 0.05f * e), a, alpha(0xFFB7AFA6, 0.5f * c)); } }
    /** Small sparks of light that hang round a glass. */
    private static void motes(MagicMesh m, float x, float y, float z, float r, float t, float on, int n, int seed) { for (int i = 0; i < n; i++) { float q = frac(t * 0.045f + rnd(i, seed)), a = TAU * rnd(i, seed + 1), d = r * (0.5f + 0.6f * rnd(i, seed + 2)); m.sprite(SOFT, false, x + d * cos(a), y + r * (1.2f * q - 0.6f), z + d * sin(a), 0.045f * sin(PI * q) * on, 0, i % 2 == 0 ? WHITE : LILAC); } }
    private static boolean own(MagicMesh m) { float x = m.eye(0), z = m.eye(2); return z * z < 0.1f && x < 0.3f && x > -2.4f && Math.abs(m.eye(1) - 0.12f) < 0.5f; }
    /** The light from his hand up to a mirror; in his own view it begins farther off and thinner, so that it does not lie over his eyes. */
    private static void feed(MagicMesh m, float x, float y, float z, float w, float on, float far, float t) { float k = own(m) ? 0.5f : 0; ray(m, mix(0.45f - ox, x, k), mix(-0.12f, y, k), mix(0.35f, z, k), x, y, z, w * (1 - k), on, far, t); }
    private static float grow(float t, float at, float len) { return clamp((t - at) / len); }
    private static float hold(float t, float from, float until, float gone) { return t < from ? 0 : 1 - smooth((t - until) / (gone - until)); }

    // ------------------------------------------------------------------ Reflect Ray: the mirror at his shoulder; light goes up to it from his hand and leaves it straight for the crosshair
    private static final float MX = 2.35f, MY = 0.42f, MZ = 1.35f, MH = 0.80f;
    private static void shoulder(MagicMesh m, float t, float dur) { show(MX, MY, MZ, 0.12f, 0.35f); float since = t < 2 || t > dur - 6 ? 9 : (t - 2) % 4; whole(m, MX, MY + 0.03f * sin(t * 0.2f), MZ, yaw, tip, MH, there(t, 0, dur), Math.max(t < 2 ? 0.8f * smooth(t / 2) : 0, (float) Math.exp(-0.7f * since)), t, NEAR); motes(m, MX, MY - 0.1f, MZ, 0.7f, t, there(t, 0, dur), 5, 3); }
    private static void shot(MagicMesh m, float t, float len, float p) { float x = MX - ox, y = MY - 0.12f; float on = hold(t, 0, 2, 5.5f); feed(m, x, y, MZ, 0.05f, on, grow(t, -0.4f, 0.5f), t); show(x, y, MZ, 0.12f, 0.35f); shows(m, x, y, MZ, MH, t, 0.45f, -0.12f, 0.35f, x - 0.6f, y - 0.1f, 0.8f * MZ, 0.018f, on); ray(m, x, y, MZ, len, 0, 0, 0.15f * Math.max(1, p), on, grow(t, -0.2f, 0.6f), t); flash(m, x, y, MZ, 0.62f, t, 21); hit(m, len - 0.35f, 0, 0, 0.95f * Math.max(1, p), t - 0.35f, 31); }

    // ------------------------------------------------------------------ Reflect Refrain: five mirrors stand round the edge of his view; a shot that comes runs round from glass to glass, and all five throw it back at once
    private static final float[] FAN = {3.2f, 0.98f, -1.85f, 0.80f, 3.0f, 2.45f, -1.95f, 0.86f, 3.4f, 3.25f, 0.05f, 0.78f, 3.0f, 2.40f, 2.00f, 0.86f, 3.2f, 0.95f, 1.90f, 0.80f};
    private static void fan(MagicMesh m, float t, float dur) { for (int i = 0; i < 5; i++) { float x = FAN[i * 4], y = FAN[i * 4 + 1] + 0.05f * sin(t * 0.13f + i * 2), z = FAN[i * 4 + 2]; show(x, y, z, 1.62f, i == 2 ? 0 : 0.12f); float on = there(t, 0.3f * i, dur - 0.4f * i); whole(m, x, y, z, yaw, tip, FAN[i * 4 + 3], on, 0, t, NEAR); motes(m, x, y, z, 0.7f, t + i * 5, on, 3, i * 7); } }
    private static void fold(MagicMesh m, float t, float ox, float oy, float len) {
        float on = hold(t, 0, 5, 9); for (int i = 0; i < 5; i++) { int j = (i + 1) % 5; float x = FAN[i * 4] + ox, y = FAN[i * 4 + 1] - 1.5f + oy, z = FAN[i * 4 + 2], X = FAN[j * 4] + ox, Y = FAN[j * 4 + 1] - 1.5f + oy, Z = FAN[j * 4 + 2], at = 0.3f + 0.42f * i;
            if (i == 0) ray(m, len, 0, 0, x, y, z, 0.09f, hold(t, 0, 0.8f, 2.2f), grow(t, -0.3f, 0.6f), t); ray(m, x, y, z, X, Y, Z, 0.075f, hold(t, at, 3.5f, 6), grow(t, at, 0.45f), t); flash(m, x, y, z, 0.62f, t - at, 40 + i); flash(m, x, y, z, 0.85f, t - 2.4f, 50 + i); lamp = 0.4f; ray(m, x, y, z, len, 0, 0, 0.13f, hold(t, 2.4f, 5, 8.5f), grow(t, 2.4f, 0.6f), t + i); lamp = 1;
            show(x, y, z, 0.12f - oy, i == 2 ? 0 : 0.12f); float q = clamp(t / 1.2f); shows(m, x, y, z, FAN[i * 4 + 3], t, mix(len, X, q), mix(0, Y, q), 0.6f * Z * q, mix(len, X, clamp(q + 0.3f)), mix(0, Y, clamp(q + 0.3f)), 0.6f * Z, 0.10f, hold(t, 0, 1.4f, 2.2f)); shows(m, x, y, z, FAN[i * 4 + 3], t, X, Y, Z, len, 0, 0, 0.09f, hold(t, 2.4f, 4.5f, 7.5f)); }
        hit(m, len - 0.35f, 0, 0, 1.5f, t - 2.9f, 61); }

    // ------------------------------------------------------------------ Large Reflect Ray: a mirror taller than he is, filled with light until it holds no more
    private static final float LX = 3.6f, LY = 0.65f, LZ = 2.3f;
    private static void large(MagicMesh m, float t, float dur, float len, float p) { float X = LX - ox, Y = LY - 0.12f;
        show(X, Y, LZ, 0.12f, 0.30f); float full = smooth((t - 0.8f) / 3), on = hold(t, 4, 8.5f, 13); whole(m, X, Y, LZ, yaw, tip, 1.85f, there(t, 0, dur), Math.max(t < 4 ? full : 0, on), t, NEAR);
        feed(m, X, Y, LZ, 0.07f, hold(t, 0.6f, 4, 6), grow(t, 0.6f, 0.6f), t); for (int i = 0, n = m.some(14, 7); i < n && t < 4.2f; i++) { float q = frac(t * 0.42f + rnd(i, 71)), a = TAU * rnd(i, 72), r = 2.4f * (1 - q); line(m, X, Y + r * sin(a), LZ + r * cos(a), X, Y + r * 0.78f * sin(a), LZ + r * 0.78f * cos(a), 0.05f * full, i % 2 == 0 ? WHITE : LILAC, false); }
        if (t < 3.8f) return; float far = grow(t, 3.8f, 0.7f), w = 0.24f * p; ray(m, X, Y, LZ, len, 0, 0, w, on, far, t); ray(m, len, 0, 0, len + (len - X) * 0.35f, -Y * 0.35f, -LZ * 0.35f, w * 0.8f, on, grow(t, 4.5f, 0.3f), t); flash(m, X, Y, LZ, 1.2f, t - 3.9f, 73); hit(m, len - 0.35f, 0, 0, 1.9f, t - 4.4f, 75);
        float e = t - 4.2f, c = 1 - smooth((e - 6) / 5.5f), z1 = -LZ * 0.35f; if (e < 0) return; for (int o = 0; o < 2; o++) { for (int i = 0; i <= 12; i++) { float f = i / 12f, x = mix(4, len * 1.3f, f), z = mix(LZ * 0.9f, z1, f), h = (o == 0 ? 0.42f + 0.30f * rnd(i, 77) : (0.12f + 0.10f * rnd(i, 78)) * clamp(1 - e / 8)) * sin(PI * clamp(0.06f + 0.9f * f)); int k = o == 0 ? alpha(0xFF1D1822, 0.8f * c) : e < 4 ? WHITE : blend(WHITE, LILAC, (e - 4) / 4); m.node(x, G + 0.02f + 0.01f * o, z - h, .5f, .5f, alpha(k, o == 0 ? 0.2f : 1)); m.node(x, G + 0.02f + 0.01f * o, z, .5f, .5f, k); m.node(x, G + 0.02f + 0.01f * o, z + h, .5f, .5f, alpha(k, o == 0 ? 0.2f : 1)); } m.net(SOFT, false, 3); }        // the ground under it: a burnt lane, its middle still glowing
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = rnd(i, 80), s = i % 2 == 0 ? 1 : -1, q = e / 11; if (q > 1) break; m.sprite(SMOKE, false, mix(4, len * 1.2f, f), G + 0.3f + 1.0f * q, mix(LZ, z1, f) + s * (0.5f + 1.6f * ease(q)), 0.4f + 0.9f * q, i, alpha(0xFFBDB5AE, 0.55f * (1 - q))); } }

    // ------------------------------------------------------------------ Real Double: he walks up to the glass from the other side and steps out of it
    private static void step(MagicMesh m, float t, float dur) {
        float x = 0.30f, h = 1.36f, y = G + h, walk = smooth((t - 2.6f) / 6.8f), lit = t < 9 ? 0.55f * smooth((t - 7) / 2) : (float) Math.exp(-0.5f * (t - 9)); 
        if (mirror(m, x, y, 0, -PI / 2, 0, h, there(t, 0, 16.5f), lit, t, NEAR) && t < 10) Glass.player(m, mix(-2.4f, x - 0.3f, walk), 0, 1, 0.3f, walk > 0 && walk < 1 ? 0.55f * sin(t * 1.3f) : 0, WHITE); frame(m, t, NEAR);
        float e = t - 9.2f; if (e > 0 && e < 7) { float k = 1 - e / 7; for (int i = 0; i <= 16; i++) { float a = TAU * i / 16, r = 1 + 0.35f * ease(e / 5); for (int o = 0; o < 2; o++) { float q = r * (o == 0 ? 1 : 1.10f + 0.1f * k); m.node(x - 0.1f - 0.12f * e, y + 0.98f * q * sin(a), 0.66f * q * cos(a), .5f, .5f, alpha(o == 0 ? WHITE : LILAC, o == 0 ? k : 0)); } } m.net(SOFT, false, 2); pool(m, x - 0.6f, 0, 2.4f, alpha(PALE, 0.8f * k)); }
        motes(m, x - 0.4f, y, 0, 1.1f, t, there(t, 0, dur) * (t > 9 ? 1.3f : 0.7f), 12, 90); }

    // ------------------------------------------------------------------ Double Reflect Refrain: his ray and that of his double cross from glass to glass through the foe, and once more from behind
    private static final float[] WAY = {0.22f, 2.2f, 0.7f, 0.46f, -2.4f, -0.35f, 0.72f, 2.3f, 0.9f};
    private static float wx(int i, float len) { return i == 0 ? 0.3f : i < 4 ? WAY[i * 3 - 3] * len : i == 4 || i == 7 ? len : len + 2.6f; } private static float wz(int i, int s) { return s * (i == 0 ? 0.3f : i < 4 ? WAY[i * 3 - 2] : i == 4 || i == 7 ? 0 : i == 5 ? -1.8f : 1.8f); } private static float wy(int i) { return i == 0 ? -0.15f : i < 4 ? WAY[i * 3 - 1] : i == 5 ? 0.4f : i == 6 ? 1.0f : 0; }
    private static void twice(MagicMesh m, float t, float dur, float len) {
        for (int s = -1; s < 2; s += 2) for (int i = 0; i < 7; i++) { float x = wx(i, len), y = wy(i), z = wz(i, s), X = wx(i + 1, len), Y = wy(i + 1), Z = wz(i + 1, s); if (i == 0 && s < 0 && m.places > 0) { x = m.place[0]; y = m.place[1]; z = m.place[2]; } float at = i < 4 ? 1.4f + 0.4f * i : 5.2f + 0.5f * (i - 4);
            if (i > 0 && i != 4) { show(x, y * 0.5f, z * (i < 4 ? 1.8f : 1), 0.12f, i < 4 ? 0.25f : 0); whole(m, x, y, z, yaw, tip, i < 4 ? 0.72f : 0.95f, there(t, 0.12f * i, dur - 0.5f * i), (float) Math.exp(-0.6f * Math.max(0, t - at)) * (t > at ? 1 : 0), t + i * 5, NEAR); shows(m, x, y, z, i < 4 ? 0.72f : 0.95f, t + i * 5, wx(i, len), -wy(i), -z, X, Y, -Z, 0.07f, hold(t, at, 5, 8)); flash(m, x, y, z, 0.7f, t - at, 100 + i * 2 + s); }
            if (t > at && i == 0 && own(m)) { x = mix(x, X, 0.6f); y = mix(y, Y, 0.6f); z = mix(z, Z, 0.6f); } if (t > at) ray(m, x, y, z, X, Y, Z, i == 0 ? 0.06f : 0.11f, hold(t, at, i < 4 ? 5 : 9, i < 4 ? 9 : 13), grow(t, at, 0.42f), t + i); }
        hit(m, len - 0.35f, 0, 0, 1.2f, t - 3.0f, 111); hit(m, len - 0.35f, 0, 0, 1.9f, t - 6.8f, 113); }

    // ------------------------------------------------------------------ Large Reflect Refrain: four mirrors as tall as a man along the lane, one thick ray from side to side through all of it
    private static float lz(int i) { return i == 0 || i == 5 ? 0 : i % 2 == 1 ? 2.7f : -2.7f; } private static float ly(int i) { return i == 0 || i == 5 ? 0 : i % 2 == 1 ? 0.75f : 0.15f; }
    private static void lane(MagicMesh m, float t, float dur, float len) {
        for (int i = 0; i < 5; i++) { float x = i == 0 ? 0.4f : len * 0.21f * i, y = ly(i), z = lz(i), X = i == 4 ? len : len * 0.21f * (i + 1), Y = ly(i + 1), Z = lz(i + 1), at = 1.3f + 0.7f * i;
            if (i > 0) { show(x, y * 0.5f, z * 1.8f, 0.12f, 0.25f); whole(m, x, y, z, yaw, tip, 1.45f, there(t, 0.2f * i, dur - 0.5f * i), t > at ? 0.7f * hold(t, at, 8, 12) : 0, t + i * 5, NEAR); flash(m, x, y, z, 1.1f, t - at, 190 + i); }
            if (i == 0) feed(m, X, Y, Z, 0.09f, hold(t, at, 5, 8), grow(t, at, 0.7f), t); else ray(m, x, y, z, X, Y, Z, 0.22f, hold(t, at, 8, 12.5f), grow(t, at, 0.7f), t + i); }
        hit(m, len - 0.35f, 0, 0, 2.0f, t - 4.8f, 197); }

    // ------------------------------------------------------------------ Full Reflection: one great mirror before him; from behind the glass is clear
    private static void wall(MagicMesh m, float t, float dur) { if (mirror(m, 1.9f, 1.72f, 0, PI / 2, 0, 1.95f, there(t, 0, dur), 0, t, CLEAR)) { if (SITE.foes < 0) Glass.foe(m, 8.4f, 0, PI); for (int i = 0, n = 0; i < SITE.foes && n < 3; i++) if (SITE.x[i] > 2.4f) { Glass.foe(m, SITE.x[i], SITE.z[i], SITE.turn[i]); n++; } } frame(m, t, CLEAR); motes(m, 1.9f, 1.7f, 0, 1.9f, t, there(t, 0, dur), 8, 120); }
    /** What came is thrown back the way it came, twice as strong. */
    private static void thrown(MagicMesh m, float t, float oy, float len, float p) {
        ray(m, len, oy, 0, 0.1f, oy, 0, 0.10f, hold(t, 0, 0.7f, 1.6f), grow(t, -0.3f, 0.6f), t); flash(m, 0.12f, oy - 0.25f, 0, own(m) ? 0.4f : 1.0f, t - 0.4f, 131); float e = t - 0.4f; if (e > 0 && e < 7) for (int i = 0; i <= 16; i++) { float a = TAU * i / 16, r = 0.3f + 1.5f * ease(e / 6), k = 1 - e / 7; m.node(0.08f, oy + 1.25f * r * sin(a), 0.8f * r * cos(a), .5f, .5f, alpha(WHITE, 0.9f * k)); m.node(0.08f, oy + 1.25f * (r + 0.16f * k) * sin(a), 0.8f * (r + 0.16f * k) * cos(a), .5f, .5f, alpha(LILAC, 0)); if (i == 16) m.net(SOFT, false, 2); }
        for (int i = 0; i < 5; i++) { float a = PI * (0.5f + 0.4f * i); lamp = 0.18f; ray(m, 0.1f, oy + 1.15f * sin(a), 0.70f * cos(a), len, oy, 0, 0.09f * Math.max(1, p), hold(t, 0.9f + 0.12f * i, 4, 9), grow(t, 0.9f + 0.12f * i, 0.6f), t + i); lamp = 1; }       // out of the whole pane at once, onto one place
        hit(m, len - 0.35f, oy, 0, 1.6f, t - 1.4f, 133); }

    // ------------------------------------------------------------------ MirrorSpells Brigade: a ring of standing mirrors, he in each of them, and the light goes from one to the next over his head
    private static final int RING = 9;
    private static void brigade(MagicMesh m, float t, float dur, float r) {
        for (int i = 0; i < RING; i++) { float a = TAU * (i + 0.5f) / RING, x = r * cos(a), z = r * sin(a), on = there(t, 0.35f * i, dur - 0.25f * i); if (mirror(m, x, G + 1.42f, z, (float) Math.atan2(-x, -z), 0, 1.42f, on, 0, t + i * 7, NEAR)) Glass.player(m, 0, 0, 1, 1.45f * smooth((t - 3) / 3), 0, WHITE); frame(m, t + i * 7, NEAR);
            float b = TAU * (i + 3.5f) / RING, at = 5 + 0.35f * i, beat = 0.5f + 0.5f * sin(t * 0.35f - i * 1.4f), full = 1 - smooth((t - 12) / 5), k = Math.min(clamp((t - at) / 0.3f), clamp((dur - 4 - t) / 3)); if (k > 0) ray(m, 0.97f * x, G + 2.15f, 0.97f * z, 0.97f * r * cos(b), G + 2.15f, 0.97f * r * sin(b), 0.035f + 0.06f * full + 0.02f * beat, k * mix(0.45f + 0.4f * beat, 1, full), grow(t, at, 0.5f), t + i); flash(m, 0.96f * x, G + 2.15f, 0.96f * z, 0.6f, t - at, 140 + i); } }

    // ------------------------------------------------------------------ Reflect Iris: three mirrors stand round the foe and hold him in their light. No picture was found: only what his magic is known to do
    private static void gaze(MagicMesh m, float t, float dur, float len) {
        if (len > 4) { show(MX, MY, MZ, 0.12f, 0.35f); whole(m, MX, MY, MZ, yaw, tip, MH, there(t, -1, 24), (float) Math.exp(-0.3f * t), t, NEAR); float on = hold(t, 0, 2, 5); ray(m, MX, MY, MZ, len, 0, 0, 0.09f, on, grow(t, -0.2f, 0.7f), t); flash(m, MX, MY, MZ, 0.55f, t, 150); }
        G = -0.97f; Glass.G = G; three(m, len, t, dur); }
    private static void three(MagicMesh m, float ox, float t, float dur) {
        float R = 2.1f, h = 1.25f; for (int i = 0; i < 3; i++) { float a = TAU * i / 3, b = a + TAU / 3, x = R * cos(a), z = R * sin(a), X = R * cos(b), Z = R * sin(b), on = there(t, 0.4f * i, dur - 0.4f * i), at = 2.6f + 0.6f * i, pulse = 0; for (int q = 0; q < 3; q++) { float e = t - 3.4f - 23 * q; if (e >= 0) pulse = Math.max(pulse, (float) Math.exp(-0.45f * e)); }
            if (mirror(m, ox + x, G + h, z, (float) Math.atan2(-x - 2.4f, -z), 0, h, on, 0.7f * pulse, t + i * 5, NEAR)) Glass.foe(m, ox, 0, PI); frame(m, t + i * 5, NEAR);
            float k = Math.min(clamp((t - at) / 0.4f), clamp((dur - 3 - t) / 3)); ray(m, ox + 0.96f * x, 0.2f, 0.96f * z, ox + 0.96f * X, 0.2f, 0.96f * Z, 0.05f, k * (0.55f + 0.45f * pulse), grow(t, at, 0.5f), t + i); ray(m, ox + 0.96f * x, 0.2f, 0.96f * z, ox, 0.1f, 0, 0.075f, k * pulse, 1, t); flash(m, ox + 0.94f * x, 0.2f, 0.94f * z, 0.6f, t - at, 155 + i); }
        { flash(m, ox, 0.1f, 0, 1.0f, t - 3.6f, 160); pool(m, ox, 0, 2.6f, alpha(PALE, 0.45f * there(t, 3, dur))); } }

    // ------------------------------------------------------------------ MirrorSpells Meteorite: a mirror opens high over the place, fills, and its ray comes down like a falling star. No picture was found
    private static void fall(MagicMesh m, float t, float p) {
        float x = 1.3f, y = 4.9f, z = -1.1f, e = t - 8; between(x, y, z, 5, 16, 3, 0, G, 0); float full = smooth((t - 2.5f) / 5); between(x, y, z, x, y - 1, z, 0, G, 0); whole(m, x, y, z, yaw, tip, 1.5f, there(t, 0, 20), e < 0 ? full : hold(e, 0, 1, 6), t, NEAR);
        ray(m, x, y, z, 0, G, 0, 0.17f * p, hold(e, -0.6f, 2, 6.5f), grow(e, -0.6f, 0.6f), t); flash(m, x, y - 0.2f, z, 1.3f, e + 0.6f, 170); hit(m, 0, G + 0.25f, 0, 1.0f * p, e, 171 + (int) (p * 3)); }
    private static void marked(MagicMesh m, float t, float dur, float r) { float k = there(t, 0, dur); pool(m, 0, 0, r, alpha(LILAC, 0.30f * k)); motes(m, 0, G + 1, 0, r, t, k, 12, 180); }

    // ------------------------------------------------------------------ the glass itself
    /** A flat mirror: what stands in it is worked out from where the eye stands, as painted bands of sky and ground, a ray, a plain figure. */
    private static final class Glass {
        private static final int INK = 0xFF2C333C, TINT = 0xFFC2CCD2, DEEP = 0xFF1C242C;
        static float G;
        /** The plane of the pane in hand: its middle, right, up and front, where the eye stands behind it, how far the eye is before it. */
        static final float[] O = new float[3], A = new float[3], B = new float[3], N = new float[3], V = new float[3];
        static float D, lift; static boolean both;
        private static final int MOST = 16;
        static float[] P = new float[MOST * 4], Z = new float[MOST * 4]; static int n;
        static final float[] Q = new float[20], E = new float[3]; private static final int[] C = new int[4];
        static final float WU = 443.5f / 512, WV = 451.5f / 512;

        /** A pane at x, y, z whose glass looks along yaw (0 = +z, a quarter = +x), leaning back by {@code tip}, turned in itself by {@code roll}. */
        static void plane(float x, float y, float z, float yaw, float tip, float roll) {
            float c = cos(yaw), s = sin(yaw), a = cos(tip), b = sin(tip); O[0] = x; O[1] = y; O[2] = z; N[0] = s * a; N[1] = b; N[2] = c * a;
            float C = cos(roll), S = sin(roll); for (int i = 0; i < 3; i++) { float r = i == 0 ? c : i == 1 ? 0 : -s, u = i == 0 ? -s * b : i == 1 ? a : -c * b; A[i] = r * C + u * S; B[i] = u * C - r * S; }
        }
        /** Looks into it; false = you stand behind it. */
        static boolean look(MagicMesh m) { if (both && (m.eye(0) - O[0]) * N[0] + (m.eye(1) - O[1]) * N[1] + (m.eye(2) - O[2]) * N[2] < 0) for (int i = 0; i < 3; i++) N[i] = -N[i]; for (int i = 0; i < 3; i++) E[i] = m.eye(i); D = (E[0] - O[0]) * N[0] + (E[1] - O[1]) * N[1] + (E[2] - O[2]) * N[2]; for (int i = 0; i < 3; i++) V[i] = E[i] - 2 * D * N[i]; lift = 0; return D > 0.01f; }
        static void set(float[] poly, int count) { n = count; for (int i = 0; i < n; i++) { P[i * 4] = poly[i * 2]; P[i * 4 + 1] = poly[i * 2 + 1]; P[i * 4 + 2] = WU; P[i * 4 + 3] = WV; } }
        private static final float[] F4 = new float[8];
        static void four(float a, float b, float c, float d, float e, float f, float g, float h) { F4[0] = a; F4[1] = b; F4[2] = c; F4[3] = d; F4[4] = e; F4[5] = f; F4[6] = g; F4[7] = h; set(F4, 4); }
        /** Keeps of P only where a x + b y + c is not under 0. */
        private static void cut(float a, float b, float c) {
            int k = 0; for (int i = 0; i < n; i++) { int j = (i + 1) % n; float s = a * P[i * 4] + b * P[i * 4 + 1] + c, e = a * P[j * 4] + b * P[j * 4 + 1] + c; if (s >= 0 && k < MOST) { System.arraycopy(P, i * 4, Z, k++ * 4, 4); } if ((s >= 0) != (e >= 0) && k < MOST) { float f = s / (s - e); for (int q = 0; q < 4; q++) Z[k * 4 + q] = mix(P[i * 4 + q], P[j * 4 + q], f); k++; } }
            float[] h = P; P = Z; Z = h; n = k;
        }
        /** Cuts P to the outline {@code poly}, which runs against the clock. */
        private static void within(float[] poly, int count) { for (int i = 0; i < count && n > 2; i++) { int j = (i + 1) % count; float ax = poly[i * 2], ay = poly[i * 2 + 1], dx = poly[j * 2] - ax, dy = poly[j * 2 + 1] - ay; cut(-dy, dx, dy * ax - dx * ay); } }
        /** Lays P on the pane, {@code tone} multiplied in; tone 0 = the world mirrored there. */
        static void lay(MagicMesh m, int tone, float dim) {
            for (int i = 1; i + 1 < n; i += 2) {
                for (int k = 0; k < 4; k++) { int j = k == 0 ? 0 : Math.min(n - 1, i + k - 1), o = j * 4; float a = P[o], b = P[o + 1]; for (int q = 0; q < 3; q++) Q[k * 5 + q] = O[q] + A[q] * a + B[q] * b + N[q] * lift; Q[k * 5 + 3] = P[o + 2]; Q[k * 5 + 4] = P[o + 3]; C[k] = tone != 0 ? tone : world(Q[k * 5] - V[0], Q[k * 5 + 1] - V[1], Q[k * 5 + 2] - V[2], dim); }
                m.face(sheet, false, Q, C);
            }
        }
        private static int sheet = KIT; private static final float[] AT = {-1, -0.42f, -0.12f, -0.012f, 0.012f, 0.16f, 0.45f, 1}; private static final int[] SEEN = {0xFF46663A, 0xFF5E8448, 0xFF86A46C, 0xFF5B7560, 0xFFEFEAFB, 0xFFB4C6F2, 0xFF7698E2, 0xFF4C6CC4};
        /** What lies in that direction: grass, a dark line of land, pale air, blue. The silver behind the glass makes it a little cooler than it is. */
        private static int world(float x, float y, float z, float dim) { float e = y / Math.max(1e-4f, (float) Math.sqrt(x * x + y * y + z * z)); int i = 1; while (i < AT.length - 1 && e > AT[i]) i++; int c = blend(SEEN[i - 1], SEEN[i], (e - AT[i - 1]) / (AT[i] - AT[i - 1])); return blend(blend(c, TINT, 0.22f), DEEP, dim); }
        private static final float[] H = {-99, 0, 0, 0, 0, 0, 0, 99}, BAND = {0, -0.50f, -0.13f, -0.013f, 0.013f, 0.17f, 0.52f, 0};
        /** Glass with an outline ({@code poly}, against the clock round 0,0): a ground edge that catches light, then the mirrored world in bands. */
        static boolean glass(MagicMesh m, float[] poly, int count, float edge, float dim) {
            if (!look(m)) return false;
            if (edge > 0) { set(poly, count); lay(m, blend(0xFFF4F1FF, INK, dim * 0.8f), 0); lift = 0.012f; for (int i = 0; i < count * 2; i++) IN[i] = poly[i] * (1 - edge); } else System.arraycopy(poly, 0, IN, 0, count * 2);
            in = count; float w = Math.max(0.4f, D), base = V[1] - O[1];
            float[] h = H; for (int i = 1; i < 7; i++) h[i] = BAND[i] * w;
            for (int i = 0; i + 1 < h.length; i++) { set(IN, count); cut(A[1], B[1], -base - h[i]); if (n > 2) cut(-A[1], -B[1], base + h[i + 1]); if (n > 2) lay(m, 0, dim); }
            lift += 0.006f; return true;
        }
        static final float[] IN = new float[MOST * 2]; static int in;
        /** Where the mirror image of a place is seen on the pane: into P as corner {@code k}. False = it lies behind the glass. */
        private static boolean seen(int k, float x, float y, float z, float u, float v) {
            float d = (x - O[0]) * N[0] + (y - O[1]) * N[1] + (z - O[2]) * N[2]; if (d < 0.02f) return false; float s = D / (D + d), X = E[0] + (x - 2 * d * N[0] - E[0]) * s - O[0], Y = E[1] + (y - 2 * d * N[1] - E[1]) * s - O[1], W = E[2] + (z - 2 * d * N[2] - E[2]) * s - O[2];
            P[k * 4] = X * A[0] + Y * A[1] + W * A[2]; P[k * 4 + 1] = X * B[0] + Y * B[1] + W * B[2]; P[k * 4 + 2] = u; P[k * 4 + 3] = v; return true;
        }
        /** A line of light, mirrored in the pane. */
        static void mirrored(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int c) {
            if (!seen(0, x0, y0, z0, WU, WV) || !seen(1, x1, y1, z1, WU, WV)) return; float a = P[0], b = P[1], c1 = P[4], d = P[5], l = (float) Math.sqrt((c1 - a) * (c1 - a) + (d - b) * (d - b)) + 1e-4f, u = -(d - b) / l * half, v = (c1 - a) / l * half;
            four(a - u, b - v, c1 - u, d - v, c1 + u, d + v, a + u, b + v); within(IN, in); if (n > 2) lay(m, c, 0); lift += 0.003f;
        }
        /** Broad light slides over the glass as you walk past it. */
        static void sheen(MagicMesh m, float size, float t, float left) {
            float at = ((E[0] - O[0]) * A[0] + (E[1] - O[1]) * A[1] + (E[2] - O[2]) * A[2]) * 0.55f + ((E[0] - O[0]) * B[0] + (E[1] - O[1]) * B[1] + (E[2] - O[2]) * B[2]) * 0.3f, s = (frac(at / (size * 3.4f) + 0.35f + t * 0.004f) - 0.5f) * size * 3.4f; lift += 0.004f;
            for (int o = 0; o < 2; o++) { float c = s + (o == 0 ? 0 : size * 0.30f), h = size * (o == 0 ? 0.11f : 0.035f); set(IN, in); cut(0.8f, 0.6f, -c + h); if (n > 2) cut(-0.8f, -0.6f, c + h); if (n < 3) continue; for (int i = 1; i + 1 < n; i += 2) { for (int k = 0; k < 4; k++) { int q = (k == 0 ? 0 : Math.min(n - 1, i + k - 1)) * 4; float a = P[q], b = P[q + 1]; Q[k * 5] = O[0] + A[0] * a + B[0] * b + N[0] * lift; Q[k * 5 + 1] = O[1] + A[1] * a + B[1] * b + N[1] * lift; Q[k * 5 + 2] = O[2] + A[2] * a + B[2] * b + N[2] * lift; Q[k * 5 + 3] = Q[k * 5 + 4] = 0.5f; C[k] = alpha(WHITE, 0.42f * left); } m.face(SOFT, false, Q, C); } }
        }

        // ------------------------------------------------------------------ the plain player, mirrored
        private static final float[] K = new float[24], SD = new float[3], FW = new float[3]; private static final int[][] SIDES = {{1, 0, 2, 3}, {4, 5, 7, 6}, {5, 1, 3, 7}, {0, 4, 6, 2}, {5, 4, 0, 1}, {3, 2, 6, 7}};
        /** One box of the caster's skin, w x h x d pixels at u, v ({@code more} wider all round for the outer layer), hung at x, y, z along {@code down}, seen in the pane. */
        private static void part(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float sx, float sz, int w, int h, int d, int u, int v, int tone, float more) {
            float px = 0.0586f, dot = dx * sx + dz * sz; SD[0] = sx - dx * dot; SD[1] = -dy * dot; SD[2] = sz - dz * dot; float l = (float) Math.sqrt(SD[0] * SD[0] + SD[1] * SD[1] + SD[2] * SD[2]); for (int i = 0; i < 3; i++) SD[i] /= l;
            FW[0] = dy * SD[2] - dz * SD[1]; FW[1] = dz * SD[0] - dx * SD[2]; FW[2] = dx * SD[1] - dy * SD[0]; if (head != 0) { float c = cos(head), q = sin(head), X = dx; around(SD, c, q); around(FW, c, q); dx = X * c - dz * q; dz = X * q + dz * c; X = x - HX; float W = z - HZ; x = HX + X * c - W * q; z = HZ + X * q + W * c; }
            for (int i = 0; i < 8; i++) { float a = (w + 2 * more) * px * ((i & 1) == 0 ? -0.5f : 0.5f), b = px * ((i & 2) == 0 ? -more : h + more), c = (d + 2 * more) * px * ((i & 4) == 0 ? -0.5f : 0.5f); K[i * 3] = x + SD[0] * a + dx * b + FW[0] * c; K[i * 3 + 1] = y + SD[1] * a + dy * b + FW[1] * c; K[i * 3 + 2] = z + SD[2] * a + dz * b + FW[2] * c; }
            for (int j = 0; j < 6; j++) {
                float s = j == 0 ? -1 : 1; float[] o = j < 2 ? FW : j < 4 ? SD : null; if (j == 0) s = -1; if (j == 2) s = 1; if (j == 3) s = -1; if (j == 1) s = 1;
                float nx = o == null ? (j == 4 ? -dx : dx) : o[0] * s, ny = o == null ? (j == 4 ? -dy : dy) : o[1] * s, nz = o == null ? (j == 4 ? -dz : dz) : o[2] * s; int c0 = SIDES[j][0] * 3; if ((V[0] - K[c0]) * nx + (V[1] - K[c0 + 1]) * ny + (V[2] - K[c0 + 2]) * nz <= 0) continue;
                int ru = j == 0 ? u + d : j == 1 ? u + d + w + d : j == 2 ? u : j == 3 ? u + d + w : j == 4 ? u + d : u + d + w, rv = j < 4 ? v + d : v, rw = j < 2 || j > 3 ? w : d, rh = j < 4 ? h : d; boolean ok = true;
                for (int k = 0; k < 4; k++) { int q = SIDES[j][k] * 3; ok &= seen(k, K[q], K[q + 1], K[q + 2], (ru + (k == 1 || k == 2 ? rw - 0.02f : 0.02f)) / 64f, (rv + (k > 1 ? rh - 0.02f : 0.02f)) / 64f); } if (!ok) continue;
                if (flat) for (int k = 0; k < 4; k++) { P[k * 4 + 2] = WU; P[k * 4 + 3] = WV; } n = 4; float t0 = j == 0 ? 1 : j == 4 ? 1 : 0.78f; int c = blend(INK, tone, t0); if (turnedOver()) flip(); within(IN, in); if (n > 2) { lay(m, c, 0); }
            }
            lift += 0.0015f;
        }
        private static boolean flat; private static float head, HX, HZ; private static final int[] FOE = {0xFF7A6040, 0xFF9A7B4C, 0xFFC9A66B};
        private static void around(float[] v, float c, float s) { float x = v[0]; v[0] = x * c - v[2] * s; v[2] = x * s + v[2] * c; }
        /** The foe, in his own plain colours, looking along {@code turn}. */
        static void foe(MagicMesh m, float x, float z, float turn) { flat = true; facing(m, x, z, turn, 0.15f, 0, WHITE); flat = false; }
        private static void facing(MagicMesh m, float x, float z, float turn, float arm, float walk, int tone) { head = turn; HX = x; HZ = z; player(m, x, z, 1, arm, walk, tone); head = 0; }
        private static boolean turnedOver() { float a = 0; for (int i = 0; i < n; i++) { int j = (i + 1) % n; a += P[i * 4] * P[j * 4 + 1] - P[j * 4] * P[i * 4 + 1]; } return a < 0; }
        private static void flip() { for (int i = 0; i < n / 2; i++) for (int q = 0; q < 4; q++) { float h = P[i * 4 + q]; P[i * 4 + q] = P[(n - 1 - i) * 4 + q]; P[(n - 1 - i) * 4 + q] = h; } }
        /** He stands with his feet at x, z, looks along +x ({@code way} 1) or -x, his right arm raised by {@code arm}, his step {@code walk}. */
        static void player(MagicMesh m, float x, float z, float way, float arm, float walk, int tone) {
            float s = 0.0586f, h = G + 24 * s, bob = 0; float ax = way * sin(arm), ay = -cos(arm);
            int arms = !flat && SITE.caster && SITE.slim ? 3 : 4; if (!flat) sheet = CasterDouble.SKIN;
            for (int o = 0; o < (flat ? 1 : 2); o++) { float e = o * 0.25f; boolean b = o == 0; part(m, x + way * 0.02f, G + 12 * s, z + way * 2 * s, way * sin(walk), -cos(walk), 0, 0, way, 4, 12, 4, 0, b ? 16 : 32, flat ? FOE[0] : tone, e); part(m, x - way * 0.02f, G + 12 * s, z - way * 2 * s, -way * sin(walk), -cos(walk), 0, 0, way, 4, 12, 4, b ? 16 : 0, 48, flat ? FOE[0] : tone, e);
                part(m, x, h, z - way * 6 * s, way * sin(-walk * 0.7f), -cos(walk * 0.7f), 0, 0, way, arms, 12, 4, b ? 32 : 48, 48, flat ? FOE[1] : tone, e); part(m, x, h, z, 0, -1, 0, 0, way, 8, 12, 4, 16, b ? 16 : 32, flat ? FOE[1] : tone, e); part(m, x, h + 8 * s, z, 0, -1, 0, 0, way, 8, 8, 8, b ? 0 : 32, 0, flat ? FOE[2] : tone, 2 * e); part(m, x, h, z + way * 6 * s, ax, ay, 0, 0, way, arms, 12, 4, 40, b ? 16 : 32, flat ? FOE[1] : tone, e); }
            sheet = KIT;
        }

        static void veil(MagicMesh m, int c) { for (int f = 1; f + 1 < n; f += 2) { for (int k = 0; k < 4; k++) { int q = (k == 0 ? 0 : Math.min(n - 1, f + k - 1)) * 4; for (int i = 0; i < 3; i++) Q[k * 5 + i] = O[i] + A[i] * P[q] + B[i] * P[q + 1] + N[i] * lift; Q[k * 5 + 3] = Q[k * 5 + 4] = 0.5f; C[k] = c; } m.face(SOFT, false, Q, C); } }
    }
}
