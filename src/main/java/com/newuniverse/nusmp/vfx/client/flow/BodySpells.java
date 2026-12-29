package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.Veil.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Body Magic: the body itself is the weapon. Every hit has its own shape (fist, palm, knee, shoulder, finger, foot) and the force of it is seen going through the one it strikes. */
final class BodySpells extends MagicArt {
    private static final String[] PAGES = {"body_strike", "bullet_fist", "rapid_barrage", "body_compression", "tendon_sever", "hardened_frame", "tissue_mend", "leg_spring", "quake_stomp", "titan_form", "flesh_regrowth", "shoulder_tackle", "pressure_point_jab", "adrenaline_surge", "second_wind", "titan_shockwave", "ultimate_body"};
    private static final int STRIKE = 0, BULLET = 1, BARRAGE = 2, COMPRESS = 3, TENDON = 4, FRAME = 5, MEND = 6, LEAP = 7, STOMP = 8, TITAN = 9, REGROW = 10, TACKLE = 11, JAB = 12, SURGE = 13, WIND = 14, SHOCK = 15, ULTIMATE = 16;
    @Override String[] pages() { return PAGES; }
    @Override float blow(int spell, float dur) { return spell == ULTIMATE && dur > 180 ? 130 : -1; }
    @Override boolean turns(int spell) { return spell == FRAME || spell == SURGE; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        n = 0; G = -1.5f; switch (spell) { case STRIKE -> strike(m, t, dur, len); case BULLET -> bullet(m, t, dur, len); case BARRAGE -> barrage(m, t, dur, len); case COMPRESS -> compress(m, t, dur, len, p); case TENDON -> tendon(m, t, dur, len); case TACKLE -> tackle(m, t, dur, len); case JAB -> jab(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        n = 0; G = 0; switch (spell) { case FRAME -> { frame(m, t, dur); OwnEye.calm(m, t, dur); } case MEND -> mend(m, t, dur, r); case LEAP -> landing(m, t, dur, r); case STOMP -> stomp(m, t, dur, r); case TITAN -> { titan(m, t, dur); OwnEye.calm(m, t, dur); } case REGROW -> regrow(m, t, dur, r); case SURGE -> { surge(m, t, dur); OwnEye.calm(m, t, dur); } case WIND -> { wind(m, t, dur, r); OwnEye.calm(m, t, dur); } case SHOCK -> slam(m, t, dur, r); case ULTIMATE -> overdrive(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        n = 0; G = -0.95f; float k = Math.max(0.8f, Math.min(1.5f, p * 0.6f)); switch (spell) { case STRIKE -> fistThrough(m, t, dur, k); case BULLET -> drilled(m, t, dur, k); case BARRAGE -> beaten(m, t, dur, k); case COMPRESS -> round(m, t, dur, p); case TENDON -> snapped(m, t, dur); case JAB -> pressed(m, t, dur); case MEND, REGROW -> healed(m, t, dur); case LEAP -> sprung(m, t, dur); case STOMP -> tossed(m, t, dur); default -> { return false; } } return true;
    }

    // ------------------------------------------------------------------ what this magic is made of
    private static final int KIT = picture("magic_kit_body"), WHITE = 0xFFFFFFFF, BLOOD = 0xFF7A120E, RED = 0xFFE83A28, AMBER = 0xFFFFA63C, HOT = 0xFFFFF2D0, AIR = 0xFFEAF2F8, SLATE = 0xFF5C6E82, DUST = 0xFFB49A7C, BONE = 0xFFF4E8CE, SKIN = 0xFFFFC79A, SHADE = 0xFF9A3422, LIFE = 0xFF52E070, LEAF = 0xFF0C5A2C, DEW = 0xFFE6FFD8;
    private static final float HY = -0.34f, HZ = 0.36f;
    /** Height of the ground in the frame that is drawn. */
    private static float G;
    private static final PaintFigure FIST = figure("body_fist"), ARMS = figure("body_arms"), POINT = figure("body_point"), LEG = figure("body_leg"), HEART = figure("body_heart"), BARREL = figure("body_barrel"), PLATE = figure("body_plate"), RAM = figure("body_ram");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }
    private static float lamp(float nx, float ny, float nz) { return 0.60f + 0.50f * clamp(0.42f - 0.30f * nx + 0.66f * ny + 0.28f * nz); }
    /** A figure from Blender: its left side along X, its height along Y, its front along X x Y, each side lit as it turns to the sky. Bends set before are used and cleared. */
    private static void place(MagicMesh m, PaintFigure f, float x, float y, float z, float Xx, float Xy, float Xz, float Yx, float Yy, float Yz, float size, int tone) {
        float Zx = Xy * Yz - Xz * Yy, Zy = Xz * Yx - Xx * Yz, Zz = Xx * Yy - Xy * Yx; int from = m.quads(); f.draw(m, 0, 0, 0, size, 0, 0, -99, 99, 1, tone); PaintFigure.rest();
        for (int p = from * 12; p < m.quads() * 12; p += 3) { float a = m.pos[p], b = m.pos[p + 1], c = m.pos[p + 2]; m.pos[p] = x + Xx * a + Yx * b + Zx * c; m.pos[p + 1] = y + Xy * a + Yy * b + Zy * c; m.pos[p + 2] = z + Xz * a + Yz * b + Zz * c; }
        lit(m, from);
    }
    private static void lit(MagicMesh m, int from) {
        for (int i = from; i < m.quads(); i++) { int p = i * 12; float ax = m.pos[p + 3] - m.pos[p], ay = m.pos[p + 4] - m.pos[p + 1], az = m.pos[p + 5] - m.pos[p + 2], bx = m.pos[p + 9] - m.pos[p], by = m.pos[p + 10] - m.pos[p + 1], bz = m.pos[p + 11] - m.pos[p + 2], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = 1 / Math.max(1e-9f, far(nx, ny, nz)); if (nx * (m.eye(0) - m.pos[p]) + ny * (m.eye(1) - m.pos[p + 1]) + nz * (m.eye(2) - m.pos[p + 2]) < 0) l = -l;
            float k = lamp(nx * l, ny * l, nz * l); for (int c = i * 4; c < i * 4 + 4; c++) m.col[c] = shade(m.col[c], k); }
    }
    /** The figure with its front along d; {@code roll} turns it round that line. */
    private static void aim(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float roll, float size, int tone) {
        float l = 1 / Math.max(1e-4f, far(dx, dy, dz)); dx *= l; dy *= l; dz *= l; boolean steep = Math.abs(dy) > 0.95f; float ux = steep ? 1 : 0, uy = steep ? 0 : 1, k = ux * dx + uy * dy; ux -= dx * k; uy -= dy * k; float uz = -dz * k; l = 1 / far(ux, uy, uz); ux *= l; uy *= l; uz *= l;
        float sx = uy * dz - uz * dy, sy = uz * dx - ux * dz, sz = ux * dy - uy * dx, c = cos(roll), s = sin(roll), Yx = ux * c + sx * s, Yy = uy * c + sy * s, Yz = uz * c + sz * s; place(m, f, x, y, z, Yy * dz - Yz * dy, Yz * dx - Yx * dz, Yx * dy - Yy * dx, Yx, Yy, Yz, size, tone);
    }
    /** Limbs of the magic itself: warm flesh of light, nearly firm. */
    private static void flesh(float k) { body(SHADE, SKIN, 0.94f * k, -99, -98); }
    /** A bent knee that drives along d: thigh and shin, the kneecap ahead. */
    private static void knee(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float s) { float yaw = (float) Math.atan2(dz, dx); limb(m, x - dx * 1.0f * s, y - dy * 1.0f * s - 0.12f * s, z - dz * 1.0f * s, dx, dy + 0.12f, dz, 1.0f * s, 0.24f * s, 0.24f * s, yaw); limb(m, x - dx * 0.16f * s, y + 0.06f * s, z - dz * 0.16f * s, -dx * 0.45f, -1, -dz * 0.45f, 0.95f * s, 0.20f * s, 0.20f * s, yaw); limb(m, x - dx * 0.05f * s, y, z - dz * 0.05f * s, dx, dy, dz, 0.17f * s, 0.15f * s, 0.17f * s, yaw); }
    /** The force that goes through: a cone of pressed air that opens along d behind the one who is struck. {@code q} 0..1. */
    private static void force(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float q, float l, float w, int deep, int main, int salt) {
        if (q <= 0 || q >= 1) return; axes(dx, dy, dz); float ax = UX, ay = UY, az = UZ, bx = VX, by = VY, bz = VZ, k = 1 - smooth((q - 0.35f) / 0.65f), a0 = ease(q * 2.2f), tail = smooth((q - 0.25f) / 0.75f); int s = m.some(18, 10);
        for (int j = 0; j < 5; j++) for (int i = 0; i <= s; i++) { float f = mix(tail * 0.7f, 1, j / 4f) * a0, a = TAU * (i % s) / s, u = rnd(i % s, salt), r = w * (0.16f + 0.84f * (float) Math.pow(f, 0.7)) * (0.85f + 0.3f * u), d = l * f * (0.85f + 0.3f * u), X = x + dx * d + (ax * cos(a) + bx * sin(a)) * r, Y = y + dy * d + (ay * cos(a) + by * sin(a)) * r, Z = z + dz * d + (az * cos(a) + bz * sin(a)) * r; m.node(X, Y, Z, 0.5f, 0.5f, alpha(j < 2 ? main : i % 2 == 0 ? AIR : deep, near(m, X, Y, Z) * k * (j == 0 || j == 4 ? 0 : (i % 2 == 0 ? 0.62f : 0.25f)))); }
        m.net(SOFT, false, s + 1);
        for (int i = 0, c = m.some(7, 5); i < c; i++) { float a = TAU * (i + rnd(i, salt + 3)) / c, r = w * (0.35f + 0.5f * rnd(i, salt + 4)), f1 = a0 * (0.8f + 0.5f * rnd(i, salt + 5)), f0 = f1 * (0.25f + 0.7f * tail); n = 0; for (int j = 0; j <= 6; j++) { float f = mix(f0, f1, j / 6f), R = r * f, b = a + f * 0.7f; to(x + dx * l * f + (ax * cos(b) + bx * sin(b)) * R, y + dy * l * f + (ay * cos(b) + by * sin(b)) * R, z + dz * l * f + (az * cos(b) + bz * sin(b)) * R, 0.09f * w * (0.3f + 0.7f * j / 6f)); } flow(m, deep, main, HOT, 0, k, 0); }
    }
    /** A muscle of light from one place to another, bowed; {@code k} how strong. */
    private static void sinew(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float bx, float by, float bz, float upto, float w, boolean red, float k, float t) { if (upto < 0.03f) return; n = 0; for (int i = 0; i <= 14; i++) { float g = i / 14f, f = g * upto, b = sin(PI * f); to(mix(x0, x1, f) + bx * b, mix(y0, y1, f) + by * b, mix(z0, z1, f) + bz * b, w * (0.4f + 0.6f * sin(PI * clamp(0.1f + 0.85f * g)))); } flow(m, BLOOD, red ? RED : AMBER, HOT, 0.8f * k, k, -t * 0.12f); }
    /** Light that winds up round somebody. */
    private static void coil(MagicMesh m, float y0, float y1, float r0, float r1, float a0, float turn, float w, float from, float upto, int deep, int main, int core, float k, float t) { if (upto - from < 0.03f) return; n = 0; for (int i = 0; i <= 18; i++) { float g = i / 18f, f = mix(from, upto, g), a = a0 + f * turn, r = mix(r0, r1, f); to(cos(a) * r, mix(y0, y1, f), sin(a) * r, w * (0.2f + 0.8f * g)); } flow(m, deep, main, core, 0, k, -t * 0.1f); }
    private static void dust(MagicMesh m, float x, float y, float z, float r, float k, int i, float t) { mist(m, x, y, z, r, i % 3 == 0 ? 0xFFD8C8B0 : DUST, 0.8f * k, i, t); }
    /** Dust that is driven outward over the ground. */
    private static void puffs(MagicMesh m, float x, float z, float r, float e, float life, int many, float size, int salt, float t) { if (e <= 0 || e >= life) return; float q = e / life; for (int i = 0, c = m.some(many, many / 2); i < c; i++) { float a = TAU * (i + rnd(i, salt)) / c, d = r * (0.3f + 0.7f * ease(q * 1.6f)) * (0.8f + 0.3f * rnd(i, salt + 1)); dust(m, x + cos(a) * d, G + 0.2f + 0.7f * q * rnd(i, salt + 2), z + sin(a) * d, size * (0.6f + 0.8f * q), 1 - q, i, t); } }
    /** Clods of the ground on their throw. */
    private static void clods(MagicMesh m, float x, float z, float e, float life, int many, float out, float up, float size, int salt) { if (e <= 0 || e >= life) return; for (int i = 0, c = m.some(many, many / 2); i < c; i++) { float a = TAU * (i + rnd(i, salt)) / c, q = Math.min(1, e / (life * (0.6f + 0.2f * rnd(i, salt + 1)))), d = out * (0.35f + 0.65f * rnd(i, salt + 2)) * (0.3f + 0.7f * q), h = up * (0.4f + 0.6f * rnd(i, salt + 3)) * 4 * q * (1 - q), s = size * (0.6f + 0.6f * rnd(i, salt + 4)) * (1 - smooth((e / life - 0.8f) * 5)); block(m, KIT, x + cos(a) * d, G + h + s * 0.7f, z + sin(a) * d, s, a + q * 2, q * 5, i % 3 == 0 ? STONE : EARTH, i % 3 == 0 ? STONE : SOD); } }
    /** The ground split open, light of the blow glowing in the cracks. */
    private static void cracks(MagicMesh m, float x, float z, float r, float e, float k, int arms, int salt) { if (e <= 0 || k < 0.02f) return; for (int i = 0; i < arms; i++) for (int l = 0; l < 2; l++) { float a = TAU * (i + 0.7f * rnd(i, salt)) / arms, d = r * (0.5f + 0.6f * rnd(i, salt + 1)) * ease(e / 4), X0 = x, Z0 = z; for (int j = 0; j <= 5; j++) { float w = (l == 0 ? 0.20f : 0.05f) * (1 - j / 5f) * (0.6f + 0.1f * r), c = cos(a), s = sin(a); int col = l == 0 ? 0xFF2A1408 : blend(AMBER, HOT, 0.4f); for (int o = -1; o < 2; o++) m.node(X0 - s * w * o, G + 0.02f + 0.01f * l, Z0 + c * w * o, 0.5f, 0.5f, alpha(col, near(m, X0, G, Z0) * k * (o == 0 ? 0.95f : l == 0 ? 0.25f : 0))); float b = a + (rnd(i * 6 + j, salt + 2) - 0.5f) * 1.3f; X0 += cos(b) * d / 5; Z0 += sin(b) * d / 5; } m.net(SOFT, false, 3); } }
    /** Green lights of life that rise. */
    private static void motes(MagicMesh m, float r0, float r1, float y0, float y1, int many, float k, float t, int salt) { for (int i = 0, c = m.some(many, many / 2); i < c; i++) { float q = frac(t * 0.03f + rnd(i, salt)), a = TAU * rnd(i, salt + 1) + q, d = mix(r0, r1, rnd(i, salt + 2)); glow(m, cos(a) * d, mix(y0, y1, q), sin(a) * d, 0.14f + 0.12f * rnd(i, salt + 3), i % 3 == 0 ? AMBER : LIFE, k * sin(PI * q)); } }

    // ------------------------------------------------------------------ the hits
    /** Titan Strike, the FIST: it leaves the hand and grows until it is as big as a man. */
    private static void strike(MagicMesh m, float t, float dur, float len) {
        float k = 1 - smooth((t - dur * 0.8f) / (dur * 0.2f)), L = Math.max(5, len), f = ease(clamp((t + 0.5f) / (dur * 0.7f))), x = mix(2.0f, L, f), g = clamp(f * 1.6f), y = mix(-0.6f, -0.1f, g), z = mix(0.6f, 0, g); aim(m, FIST, x, y, z, 1, 0, 0, 0.15f * sin(t * 0.3f), (0.024f + 0.082f * g) * k, WHITE);
        for (int s = 0; s < 4; s++) { n = 0; for (int i = 0; i <= 12; i++) { float q = i / 12f, X = mix(Math.max(1.3f, x - 6.5f), x - 0.8f * g, q), w = smooth(X / L * 2.5f), a = s * TAU / 4 + X * 0.55f, r = 0.75f * g * (0.4f + 0.6f * q); to(X, mix(HY, -0.1f, w) + cos(a) * r, mix(HZ, 0, w) + sin(a) * r, 0.05f + 0.20f * q * g); } flow(m, BLOOD, s % 2 == 0 ? RED : AMBER, HOT, 0, k, -t * 0.12f); }
        for (int i = 1; i < 6; i++) { float X = x - 1.0f - i * 0.8f; if (X > 2) dust(m, X, -0.9f + 0.2f * i, 0.6f * (i % 2 * 2 - 1), 0.4f, 0.5f * k, i, t); }
    }
    /** What it does: the fist's own force goes on through the body and comes out behind it, still a fist. */
    private static void fistThrough(MagicMesh m, float t, float dur, float s) {
        float q = clamp((t + 1) / dur), k = 1 - smooth((q - 0.45f) / 0.5f), x = mix(-0.3f, 3.0f * s, ease(q * 1.5f)); aim(m, FIST, x, 0.1f, 0, 1, 0, 0, 0, (0.055f + 0.05f * q) * s * k, WHITE); force(m, -0.1f, 0.1f, 0, 1, 0, 0, q, 4.0f * s, 1.5f * s, BLOOD, AMBER, 11);
        sparks(m, -0.3f, 0.1f, 0, -0.6f, 0.4f, 0, t + 1, dur * 0.7f, 20, 1.5f * s, 0.08f, HOT, RED, 5); puffs(m, 0.4f, 0, 1.8f * s, t + 1, dur, 9, 0.5f, 7, t); glow(m, -0.2f, 0.1f, 0, 1.5f * s, AMBER, 1 - clamp(t / 4));
    }
    /** Bullet Fist, the whole BODY: one arm ahead, the rest of it drawn out like a shot behind it. */
    private static void bullet(MagicMesh m, float t, float dur, float len) {
        float k = 1 - smooth((t - dur * 0.78f) / (dur * 0.22f)), L = Math.max(5, len), f = ease(clamp((t + 0.5f) / (dur * 0.75f))), x = mix(2.1f, L, f), g = clamp(f * 2); aim(m, FIST, x, -0.35f, 0.45f * (1 - g), 1, 0, 0, t * 0.5f, (0.024f + 0.034f * g) * k, WHITE);
        for (int i = 0; i < 3; i++) { flesh(k * (0.75f - 0.22f * i) * g); float X = x - 1.3f - 0.75f * i; limb(m, X, -0.35f, 0.45f * (1 - g), 1, 0, 0, 1.0f, 0.13f + 0.06f * i, 0.13f + 0.05f * i, 0); }
        int s = m.some(16, 10); for (int j = 0; j < 5; j++) for (int i = 0; i <= s; i++) { float a = TAU * (i % s) / s + t * 0.4f, d = j * j * 0.17f, r = (0.12f + 0.34f * j) * g, X = x + 0.75f - d, Y = -0.35f + cos(a) * r, Z = 0.45f * (1 - g) + sin(a) * r; m.node(X, Y, Z, 0.5f, 0.5f, alpha(j < 2 ? HOT : AIR, near(m, X, Y, Z) * k * (j == 0 || j == 4 ? 0 : i % 2 == 0 ? 0.50f : 0.12f))); } m.net(SOFT, false, s + 1);
        for (int e = 0; e < 3; e++) { n = 0; for (int i = 0; i <= 14; i++) { float q = i / 14f, X = mix(Math.max(1.5f, x - 5), x - 0.4f, q), a = X * 2.2f + e * TAU / 3, r = 0.62f * g * (1 - 0.5f * q); to(X, -0.35f + cos(a) * r, sin(a) * r, 0.03f + 0.12f * q); } flow(m, SLATE, e == 0 ? RED : AIR, HOT, 0, 0.9f * k, -t * 0.12f); }
        for (int i = 0; i < 6; i++) { float X = mix(2.0f, x, i / 6f); dust(m, X, G + 0.3f, 0.7f * (i % 2 * 2 - 1), 0.42f, 0.7f * k * clamp(1.2f - (x - X) / 4), i, t); }
    }
    /** It bores through: a screw of air out of the back. */
    private static void drilled(MagicMesh m, float t, float dur, float s) {
        float q = clamp((t + 1) / dur), k = 1 - smooth((q - 0.4f) / 0.6f), f1 = ease(q * 2), f0 = smooth((q - 0.25f) / 0.8f) * 0.8f; for (int e = 0; e < 4; e++) { n = 0; for (int i = 0; i <= 18; i++) { float f = mix(f0, f1, i / 18f), a = f * 9 + e * TAU / 4 - t * 0.3f, r = (0.12f + 1.0f * f) * s; to(4.2f * f * s, 0.1f + cos(a) * r, sin(a) * r, (0.05f + 0.16f * i / 18f) * s); } flow(m, e % 2 == 0 ? BLOOD : SLATE, e % 2 == 0 ? RED : AIR, HOT, 0, k, -t * 0.1f); }
        flesh(k * 0.9f); limb(m, 0.3f + 3.0f * f1 * s - 1.2f, 0.1f, 0, 1, 0, 0, 1.2f, 0.16f * s, 0.16f * s, 0); aim(m, FIST, 0.3f + 3.0f * f1 * s, 0.1f, 0, 1, 0, 0, t * 0.6f, 0.05f * s * k, WHITE); sparks(m, -0.2f, 0.1f, 0, -0.8f, 0, 0, t + 1, dur * 0.6f, 18, 1.3f * s, 0.07f, HOT, AMBER, 9); glow(m, 0, 0.1f, 0, 1.3f * s, HOT, 1 - clamp(t / 4));
    }
    /** Rapid Barrage: FIST, PALM, ELBOW, KNEE and a last great fist, each from its own side. */
    private static void barrage(MagicMesh m, float t, float dur, float len) {
        float L = Math.max(3, Math.min(len, 6)); for (int i = 0; i < 5; i++) { float e = t + 1 - i * dur * 0.17f, life = dur * 0.36f; if (e < 0 || e > life) continue; float q = ease(e / (life * 0.6f)), k = 1 - smooth((e / life - 0.65f) / 0.35f), side = i % 2 == 0 ? 1 : -1, z0 = side * 1.1f, y0 = i == 3 ? -1.2f : -0.35f + 0.15f * i, x = mix(1.9f, L - 0.3f, q), y = mix(y0, i == 3 ? -0.5f : 0.05f, q), z = mix(z0, side * 0.12f, q), dz = -side * 0.35f, dy = i == 3 ? 0.35f : 0; flesh(k);
            switch (i) { case 0 -> aim(m, FIST, x, y, z, 1, dy, dz, side * 0.3f, 0.040f * k, WHITE); case 1 -> hand(m, x - 0.4f, y, z, 1, 0.1f, dz, 1.15f, 0.1f, 0.9f); case 2 -> { limb(m, x - 1.0f, y - 0.35f, z + side * 0.5f, 1, 0.35f, -side * 0.5f, 1.15f, 0.19f, 0.19f, 0); limb(m, x, y, z, -0.5f, 0.2f, -side * 1, 0.95f, 0.17f, 0.17f, 0); } case 3 -> knee(m, x, y, z, 1, dy, dz, 1.05f); default -> aim(m, FIST, x, y, z, 1, 0, dz * 0.4f, 0, 0.075f * k, WHITE); }
            sinew(m, 1.9f, y0, z0, x - 0.5f, y, z, 0, 0, side * 0.25f, 1, i == 4 ? 0.17f : 0.10f, i % 2 == 0, 0.85f * k, t); }
    }
    /** The marks: one after the other they land on the body, each pressing out on the other side. */
    private static void beaten(MagicMesh m, float t, float dur, float s) {
        for (int i = 0; i < 5; i++) { float e = t + 1 - i * dur * 0.10f, q = e / (dur * (i == 4 ? 0.6f : 0.42f)), side = i % 2 == 0 ? 1 : -1, y = i == 3 ? -0.45f : i == 1 ? 0.55f : 0.15f * (i - 1), dz = -side * (i == 4 ? 0 : 0.75f), l = 1 / far(1, 0, dz), big = (i == 4 ? 1.35f : 0.75f) * s; if (q <= 0 || q >= 1) continue; force(m, 0, y, side * 0.1f, l, i == 3 ? 0.4f : 0, dz * l, q, 2.0f * big, 0.85f * big, i % 2 == 0 ? BLOOD : SLATE, i % 2 == 0 ? RED : AMBER, 20 + i * 7); float k = 1 - smooth((q - 0.3f) / 0.5f), x = -0.95f * s + 0.5f * ease(q * 4); flesh(k); if (i == 1) hand(m, x * l, y, -x * dz * l * -1, l, 0, dz * l, 0.85f * s, 0.05f, 0); else if (i == 3) knee(m, x * l, y - 0.1f, x * dz * l, l, 0.3f, dz * l, 0.75f * s); else aim(m, FIST, x * l, y, x * dz * l, l, 0, dz * l, 0, (i == 4 ? 0.055f : 0.033f) * s * k, WHITE); glow(m, 0, y, 0, 0.8f * big, HOT, 1 - clamp(q * 4)); }
        sparks(m, 0, 0.1f, 0, 0.5f, 0.3f, 0, t - dur * 0.35f, dur * 0.6f, 18, 1.4f * s, 0.07f, HOT, RED, 13);
    }
    /** Body Compression: the forearm folds into a barrel, everything round it is pressed into one round and leaves it. */
    private static void compress(MagicMesh m, float t, float dur, float len, float p) {
        float k = 1 - smooth((t - dur * 0.8f) / (dur * 0.2f)), L = Math.max(6, len), shot = dur * 0.22f, kick = t > shot ? 0.2f * (1 - clamp((t - shot) / 4)) : 0; aim(m, BARREL, 1.95f - kick, -0.72f, 0.75f, 1, 0.05f, -0.06f, 0, 0.021f * ease((t + 2) / 4) * k, WHITE); float in = clamp((t + 1) / shot);
        if (in < 1) for (int i = 0; i < 10; i++) { float a = TAU * i / 10 + in * 2, d = 1.1f * (1 - in) * (0.7f + 0.5f * rnd(i, 1)); spark(m, 2.75f, -0.65f + sin(a) * d, 0.7f + cos(a) * d, 0, -sin(a) * 0.25f, -cos(a) * 0.25f, 0.06f, i % 2 == 0 ? RED : AMBER, in); }
        glow(m, 2.8f, -0.66f, 0.7f, 0.5f, AMBER, in < 1 ? in : 1 - clamp((t - shot) / 4)); float f = clamp((t - shot) / (dur * 0.35f)); if (f <= 0) return; float x = mix(2.8f, L, f), w = smooth(f * 1.6f), y = mix(-0.65f, 0, w), z = mix(0.7f, 0, w), s = 0.8f + 0.3f * clamp(p - 0.5f);
        if (f < 1) { glow(m, x, y, z, 0.62f * s, RED, 1); glow(m, x, y, z, 0.34f * s, HOT, 1); } n = 0; for (int i = 0; i <= 12; i++) { float q = mix(Math.max(0, f - 0.45f), f, i / 12f), v = smooth(q * 1.6f); to(mix(2.8f, L, q), mix(-0.65f, 0, v), mix(0.7f, 0, v), (0.05f + 0.22f * i / 12f) * s); } flow(m, BLOOD, AMBER, HOT, 0, k * (1 - clamp((t - dur * 0.55f) / (dur * 0.4f))), -t * 0.15f);
    }
    /** The round lets go: first it draws in, then everything that was pressed into it comes out at once. */
    private static void round(MagicMesh m, float t, float dur, float p) {
        float s = Math.max(0.8f, Math.min(1.5f, p)), q = clamp((t + 1) / dur), o = ease((q - 0.08f) * 2.2f), k = 1 - smooth((q - 0.35f) / 0.6f); glow(m, 0, 0.1f, 0, 1.7f * s * (1 - q), HOT, 1 - smooth(q * 2.5f)); for (int i = 0, c = m.some(14, 9); i < c; i++) { float a = i * 2.4f, h = 1 - 2 * (i + 0.5f) / c, w = (float) Math.sqrt(1 - h * h), d = 1.35f * s * o * (0.75f + 0.4f * rnd(i, 2)); mist(m, cos(a) * w * d, 0.1f + h * d * 0.85f, sin(a) * w * d, (0.35f + 0.35f * q) * s, i % 3 == 0 ? 0xFFFFE0A8 : i % 3 == 1 ? RED : 0xFFB05A38, 0.9f * k, i, t); }
        force(m, 0, 0.1f, 0, 1, 0, 0, q, 2.6f * s, 0.9f * s, BLOOD, AMBER, 33); sparks(m, 0, 0.1f, 0, 0, 0.3f, 0, t, dur * 0.8f, 26, 2.2f * s, 0.08f, HOT, RED, 6);
    }
    /** Tendon Sever, the EDGE OF THE HAND: a flat chop that runs low over the ground. */
    private static void tendon(MagicMesh m, float t, float dur, float len) {
        float k = 1 - smooth((t - dur * 0.75f) / (dur * 0.25f)), L = Math.max(4, len), f = ease(clamp((t + 0.5f) / (dur * 0.6f))), x = mix(2.0f, L, f), y = mix(-0.6f, -0.85f, f); flesh(1 - smooth((t - dur * 0.3f) / (dur * 0.35f))); hand(m, 2.15f, -0.75f, mix(0.95f, -0.35f, ease(t / (dur * 0.3f))), 1, 0, -0.25f, 0.8f, 0, 0.35f);
        for (int l = 0; l < 2; l++) { n = 0; for (int i = 0; i <= 16; i++) { float o = i / 8f - 1; to(x - 0.9f * o * o - l * 0.55f, y, o * (0.8f + 0.55f * f), (l == 0 ? 0.17f : 0.26f) * (float) Math.pow(1 - o * o, 0.8)); } flow(m, l == 0 ? BLOOD : SLATE, l == 0 ? RED : AIR, WHITE, k * (l == 0 ? 1 : 0.45f), k * (l == 0 ? 1 : 0.45f), -t * 0.1f); }
        for (int i = 0; i < 5; i++) { float X = mix(2.2f, x, i / 5f); spark(m, X, G + 0.05f, 0.5f * (i % 2 * 2 - 1), -0.4f, 0.25f, 0, 0.06f, BONE, k * 0.7f); }
    }
    /** Behind the knees the cords give: they spring apart and curl up. */
    private static void snapped(MagicMesh m, float t, float dur) {
        float q = clamp((t + 1) / dur), k = 1 - smooth((q - 0.6f) / 0.4f), g = ease((q - 0.12f) * 2.4f); for (int l = 0; l < 2; l++) { float e = clamp((q - 0.06f * l) * 6), d = 1 - smooth((q - 0.2f) / 0.35f); n = 0; for (int i = 0; i <= 12; i++) { float o = (i / 6f - 1) * e; to(-0.15f, -0.5f + o * 0.35f * (l * 2 - 1), o * 1.15f, 0.12f * (float) Math.sqrt(Math.max(0, 1 - (i / 6f - 1) * (i / 6f - 1)))); } flow(m, BLOOD, WHITE, WHITE, d, d, 0); }
        for (int i = 0; i < 6; i++) { float side = i % 3 - 1, up = i < 3 ? 1 : -1; n = 0; for (int j = 0; j <= 12; j++) { float f = j / 12f, a = f * 5.5f * g; float r = 0.32f * f * g; to(-0.1f + side * 0.1f - 0.55f * g * f + r * sin(a), -0.5f + up * (0.06f + 0.42f * f + 0.12f * g) - up * r * (1 - cos(a)), side * 0.28f + side * 0.35f * g * f, 0.065f * (1.1f - f * 0.5f)); } flow(m, BLOOD, i % 2 == 0 ? RED : BONE, HOT, k, k, 0); }
        sparks(m, -0.1f, -0.5f, 0, -0.4f, 0.1f, 0, t + 1, dur * 0.6f, 16, 1.0f, 0.05f, HOT, RED, 4);
    }
    /** Shoulder Tackle, the SHOULDER: a wall of pressed air rides before it, the ground is ploughed up. */
    private static void tackle(MagicMesh m, float t, float dur, float len) {
        float k = 1 - smooth((t - dur * 0.78f) / (dur * 0.22f)), L = Math.max(4, len), f = ease(clamp((t + 0.5f) / (dur * 0.75f))), x = mix(2.2f, L, f), g = clamp(f * 2); aim(m, RAM, x, -0.75f, 0, 1, 0, 0, 0, (0.022f + 0.022f * g) * k, WHITE); int s = m.some(14, 8);
        for (int j = 0; j < 5; j++) for (int i = 0; i <= s; i++) { float o = i * 2f / s - 1, v = j / 4f, X = x + 1.15f - 1.1f * o * o - 0.35f * (v - 0.35f) * (v - 0.35f) * 4, Y = G + 0.05f + 1.9f * v * (1 - 0.25f * o * o), Z = o * 1.45f; m.node(X, Y, Z, 0.5f, 0.5f, alpha(j < 2 ? AMBER : AIR, near(m, X, Y, Z) * k * g * (1 - o * o) * (j == 4 ? 0 : i % 2 == 0 ? 0.5f : 0.22f))); } m.net(SOFT, false, s + 1);
        for (int e = -1; e < 2; e += 2) { for (int l = 0; l < 2; l++) { n = 0; for (int i = 0; i <= 10; i++) { float q = i / 10f, X = mix(Math.max(1.6f, x - 3.5f), x + 0.3f, q); to(X, -1.0f + 0.65f * l, e * (1.4f - 0.55f * q), 0.03f + 0.15f * q); } flow(m, BLOOD, l == 0 ? RED : AMBER, HOT, 0, k, -t * 0.12f); } for (int i = 0; i < 4; i++) { float X = x - 0.4f - 0.75f * i; if (X > 1.8f) { dust(m, X, G + 0.3f + 0.1f * i, e * (0.8f + 0.2f * i), 0.4f + 0.08f * i, 0.85f * k, i, t); block(m, KIT, X, G + 0.25f + 0.5f * sin(i * 1.3f + t * 0.4f) * 0.5f + 0.2f, e * (1.0f + 0.18f * i), 0.15f * k, X + t * 0.2f, t * 0.3f + i, i % 2 == 0 ? STONE : EARTH, SOD); } } }
    }
    /** Pressure Point Jab, one FINGER: a needle of force, no thicker than a thread. */
    private static void jab(MagicMesh m, float t, float dur, float len) {
        float k = 1 - smooth((t - dur * 0.72f) / (dur * 0.28f)), L = Math.max(2.5f, Math.min(len, 5)), f = ease(clamp((t - dur * 0.08f) / (dur * 0.3f))), x = mix(2.0f, Math.max(2.2f, L - 0.7f), f); aim(m, POINT, x, mix(-0.7f, -0.1f, f), mix(0.65f, 0.06f, f), 1, 0.02f, -0.05f, 0, 0.034f * ease((t + 2) / 4) * k, WHITE);
        for (int s = 0; s < 3; s++) { n = 0; for (int i = 0; i <= 10; i++) { float q = i / 10f, a = q * 5 + s * TAU / 3 + t * 0.3f, r = 0.22f * (1 - q); to(mix(1.5f, x + 0.45f, q), mix(mix(HY, -0.1f, q), mix(-0.7f, -0.1f, f), 1 - f) + sin(a) * r, mix(HZ, 0.05f, q) + cos(a) * r + 0.3f * (1 - f), 0.02f + 0.05f * q); } flow(m, BLOOD, s == 0 ? RED : AMBER, HOT, 0, 0.8f * k * f, -t * 0.2f); }
        spark(m, x + 0.4f, -0.1f, 0.03f, L - x + 0.6f, 0.05f, 0, 0.05f, HOT, f * k); glow(m, x + 0.55f, -0.1f, 0.03f, 0.35f, HOT, f * k);
    }
    /** From the one point it runs through every nerve; then the body locks. */
    private static void pressed(MagicMesh m, float t, float dur) {
        float q = clamp((t + 1) / dur), g = ease(q * 2.4f), k = 1 - smooth((q - 0.6f) / 0.4f), beat = 0.65f + 0.35f * sin(t * 1.4f); glow(m, -0.2f, 0.3f, 0, 0.8f, AMBER, k * beat);
        for (int i = 0; i < 9; i++) { n = 0; float a = TAU * i / 9 + 0.3f, y = 0.3f, z = 0, x = -0.22f; to(x, y, z, 0.075f); for (int j = 1; j <= 7; j++) { float b = a + (rnd(i * 9 + j, 3) - 0.5f) * 1.5f, d = 0.17f * g; y += sin(b) * d * (sin(b) < 0 ? 1.3f : 0.75f); z += cos(b) * d * 0.7f; to(x + 0.06f * j * g, y, z, 0.07f * (1 - j / 9f)); } flow(m, BLOOD, i % 2 == 0 ? RED : AMBER, HOT, k, k * beat, -t * 0.2f); }
        force(m, 0.1f, 0.3f, 0, 1, 0, 0, q, 1.9f, 0.4f, BLOOD, HOT, 41); sparks(m, -0.2f, 0.3f, 0, -1, 0, 0, t + 1, dur * 0.4f, 10, 0.8f, 0.05f, HOT, AMBER, 8);
    }
    /** Hardened Frame: plates of bone rise and lock round the body; the wearer sees them close in at both sides. */
    private static void frame(MagicMesh m, float t, float dur) {
        float out = 1 - smooth((t - dur + 7) / 7); boolean own = own(m);
        if (own) for (int s = -1; s < 2; s += 2) for (int i = 0; i < 2; i++) { float e = ease(clamp((t - i * 2 + 1) / 7)), a = s * (0.70f + 0.62f * i + 0.35f * (1 - e)), d = 2.9f, c = cos(a), z = sin(a); aim(m, PLATE, c * d, 0.62f + 0.25f * e, z * d, -c, 0, -z, 0, 0.052f * e * out, WHITE); float lock = clamp((t - 7) / 3); glow(m, c * 2.8f, 1.5f, z * 2.8f, 0.5f, HOT, lock * (1 - clamp((t - 10) / 5)) * out); sinew(m, cos(s * 0.62f) * 2.8f, 0.25f, sin(s * 0.62f) * 2.8f, cos(s * 0.70f) * 2.8f, 2.75f, sin(s * 0.70f) * 2.8f, 0, 0, s * 0.12f, e, 0.10f, true, 0.7f * out, t); }
        else for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.35f, c = cos(a), s = sin(a), e = ease(clamp((t + 1 - i) / 7)), d = 0.72f + 0.9f * (1 - ease(clamp((t - 3) / 7))); aim(m, PLATE, c * d, 0.35f + 0.6f * e, s * d, c, 0, s, 0, 0.058f * e * out, WHITE); glow(m, c * 0.9f, 1.1f, s * 0.9f, 0.45f, HOT, clamp((t - 7 - i * 0.5f) / 2) * (1 - clamp((t - 10 - i * 0.5f) / 4))); }
        for (int i = 0; i < 3; i++) coil(m, 0.1f, 2.1f, 1.3f, 0.75f, TAU * i / 3, 5, 0.13f, clamp((t - 8) / 14), clamp((t + 1) / 11), BLOOD, i == 0 ? BONE : RED, HOT, out, t); clods(m, 0, 0, t + 1, 18, 10, own ? 2.6f : 1.4f, 0.8f, 0.13f, 4); puffs(m, 0, 0, own ? 3.0f : 1.7f, t + 1, 18, 10, 0.45f, 5, t);
    }
    /** Tissue Mend: the ground breathes green, threads of flesh and light knit upwards, a heart beats. */
    private static void mend(MagicMesh m, float t, float dur, float r) {
        float k = smooth((t + 2) / 4) * (1 - smooth((t - dur + 8) / 8)), R = Math.max(3.2f, Math.min(5, r)); boolean own = own(m); heart(m, own ? 3.2f : 0, own ? 2.75f : 2.75f, own, own ? 0.018f : 0.026f, k, t); swell(m, 0, 0, 0, R * ease((t + 1) / 9), 0.9f, 0.18f, LEAF, DEW, 0.75f * k, 3); if (t > 8) swell(m, 0, 0, 0, R * 0.95f * frac((t - 8) / 16), 0.7f, 0.15f, LEAF, LIFE, 0.6f * k * (1 - frac((t - 8) / 16)), 5);
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.3f, g = clamp((t + 1 - i) / 13), d = R * 0.85f; n = 0; for (int j = 0; j <= 14; j++) { float f = clamp(g * 1.5f - 0.5f * (1 - j / 14f)) , b = a + f * 1.2f, q = mix(d, 0.75f, f); to(cos(b) * q, 0.15f + 1.7f * f * f + 0.2f * sin(f * 9 + i), sin(b) * q, 0.04f + 0.09f * j / 14f); } flow(m, i % 2 == 0 ? LEAF : BLOOD, i % 2 == 0 ? LIFE : 0xFFFF8A6A, DEW, 0, k * (1 - smooth((g - 0.9f) * 6) * 0.7f), -t * 0.1f); }
        motes(m, own ? 2.4f : 0.6f, R * 0.9f, 0.1f, 2.6f, 22, k, t, 6);
    }
    private static void heart(MagicMesh m, float x, float y, boolean own, float size, float k, float t) { float beat = 1 + 0.16f * Math.max(0, sin(t * 0.55f)); aim(m, HEART, x, y, 0, own ? -1 : m.eye(0) - x, 0, own ? 0 : m.eye(2), 0, size * beat * k, WHITE); glow(m, x, y + size * 6, 0, size * 26 * beat, RED, 0.35f * k); }
    private static void healed(MagicMesh m, float t, float dur) {
        float q = clamp((t + 1) / dur), k = 1 - smooth((q - 0.6f) / 0.4f); for (int i = 0; i < 4; i++) coil(m, -0.95f, 1.15f, 0.85f, 0.45f, TAU * i / 4 + t * 0.1f, 5, 0.12f, clamp(q * 1.8f - 0.75f), clamp(q * 1.8f), i % 2 == 0 ? LEAF : BLOOD, i % 2 == 0 ? LIFE : 0xFFFF8A6A, DEW, k, t); pool(m, 0, -0.95f, 0, 1.2f * ease(q * 3), LEAF, LIFE, 0.75f * k, t, 4); motes(m, 0.5f, own(m) ? 2.6f : 1.0f, -0.8f, 1.6f, 14, k, t, 8);
        if (own(m)) edges(m, 0.62f, t, LEAF, LIFE, LEAF, LIFE, DEW, 0.6f * k * smooth(q * 5), 3);
    }
    /** Leg Spring, the push off: two legs of light stamp down and throw the ground away below them. */
    private static void sprung(MagicMesh m, float t, float dur) {
        float q = clamp((t + 1) / dur), k = 1 - smooth((q - 0.4f) / 0.6f), g = ease(q * 3); if (!own(m)) { flesh(0.8f * k); for (int s = -1; s < 2; s += 2) { limb(m, 0, 0.35f + 0.5f * g, s * 0.3f, 0.35f * (1 - g), -1, 0, 0.75f, 0.2f, 0.2f, 0); limb(m, 0.2f * (1 - g), -0.35f + 0.45f * g, s * 0.3f, -0.35f * (1 - g), -1, 0, 0.7f, 0.17f, 0.17f, 0); limb(m, -0.1f, -0.9f + 0.4f * g, s * 0.3f, 1, 0, 0, 0.42f, 0.17f, 0.1f, 0); } }
        force(m, 0, -0.9f, 0, 0, 1, 0, q, 2.4f, 1.0f, SLATE, AMBER, 51); swell(m, 0, -0.95f, 0, 2.6f * ease(q * 1.5f), 0.6f, 0.4f * (1 - q), DUST, BONE, 0.85f * k, 4); puffs(m, 0, 0, 2.4f, t + 1, dur, 12, 0.5f, 3, t); clods(m, 0, 0, t + 1, dur, 9, 2.4f, 1.0f, 0.14f, 6);
    }
    /** The landing: the foot comes down, the ground jumps up round it. */
    private static void landing(MagicMesh m, float t, float dur, float r) {
        float R = Math.max(3, Math.min(4.5f, r)), fall = clamp((t + 1) / 4), e = t - 2.5f, k = 1 - smooth((t - dur * 0.55f) / (dur * 0.45f)); boolean own = own(m); place(m, LEG, own ? 3.1f : 0.7f, 2.6f * (1 - fall * fall), own ? 2.2f : 0.55f, 0, 0, 1, 0, 1, 0, 0.05f * (1 - ease(clamp((t - 14) / 6))), WHITE);
        if (e <= 0) return; cracks(m, 0, 0, R * 0.9f, e, k, 9, 5); swell(m, 0, 0, 0, R * ease(e / 13), 0.75f, 0.75f * (1 - smooth(e / 18)), DUST, BONE, 0.95f * (1 - smooth((e - 8) / 14)), 4); standing(m, R * 0.42f, e, dur - 5, 9, 0.30f, 3); clods(m, 0, 0, e, dur * 0.7f, 12, R, 1.5f, 0.17f, 7); puffs(m, 0, 0, R, e, dur * 0.7f, 14, 0.6f, 8, t);
    }
    /** Blocks of turf that are heaved up in a ring and sink back. */
    private static void standing(MagicMesh m, float r, float e, float life, int many, float size, int salt) { if (e <= 0 || e >= life) return; for (int i = 0, c = m.some(many, many / 2 + 1); i < c; i++) { float a = TAU * (i + 0.4f * rnd(i, salt)) / c, up = ease(e / 3) * (1 - smooth((e - life * 0.6f) / (life * 0.4f))), d = r * (0.9f + 0.25f * rnd(i, salt + 1)), s = size * (0.75f + 0.5f * rnd(i, salt + 2)); block(m, KIT, cos(a) * d, s * (1.1f * up - 1), sin(a) * d, s, a, 0.55f * up, EARTH, SOD); } }
    /** Quake Stomp, the FOOT: three times the earth answers, each time farther out. */
    private static void stomp(MagicMesh m, float t, float dur, float r) {
        float R = Math.max(3.5f, Math.min(6, r)), fall = clamp((t + 1) / 4); boolean own = own(m); place(m, LEG, own ? 3.0f : 0.9f, 2.2f * (1 - fall * fall), own ? 1.9f : 0.3f, 0, 0, 1, 0, 1, 0, 0.055f * (1 - ease(clamp((t - 15) / 6))), WHITE); cracks(m, 0, 0, R, t - 2, 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)), 10, 9);
        for (int i = 0; i < 3; i++) { float e = t - 2 - i * 4, d = R * (0.35f + 0.32f * i); if (e <= 0) continue; swell(m, 0, 0, 0, d * (0.75f + 0.25f * ease(e / 6)), 0.6f, 0.55f * sin(PI * clamp(e / 12)), DUST, i == 1 ? AMBER : BONE, 0.9f * (1 - smooth((e - 4) / 10)), i * 3); standing(m, d, e, 17, 6 + 3 * i, 0.32f, i * 5); puffs(m, 0, 0, d * 1.15f, e, 16, 6 + 2 * i, 0.5f, i * 7, t); }
    }
    private static void tossed(MagicMesh m, float t, float dur) { float q = clamp((t + 1) / dur); force(m, 0, -0.95f, 0, 0, 1, 0, q, 2.2f, 0.7f, 0xFF5A4030, AMBER, 61); clods(m, 0, 0, t + 1, dur, 9, 1.3f, 1.7f, 0.17f, 4); puffs(m, 0, 0, 1.4f, t + 1, dur, 9, 0.5f, 2, t); }
    /** Titan Form: two giant arms swell out of the shoulders and flex, steam and red heat rising. */
    private static void titan(MagicMesh m, float t, float dur) {
        float out = 1 - smooth((t - dur + 9) / 9); boolean own = own(m); float grow = ease(clamp((t + 1) / 10)) * out, flex = ease(clamp((t - 10) / 8)); arms(mix(10, 62, flex), mix(-30, -8, flex)); place(m, ARMS, own ? 3.6f : 0, own ? 0.45f : 1.5f, 0, 0, 0, 1, 0, 1, 0, (own ? 0.06f : 0.075f) * grow, WHITE);
        if (own) edges(m, 1.5f, t, BLOOD, RED, BLOOD, AMBER, HOT, 0.65f * grow, 2); else for (int i = 0; i < 4; i++) { float q = frac(t / 22 + i * 0.25f); coil(m, 0.05f, 2.6f, 1.15f, 0.6f, TAU * i / 4, 4, 0.18f, clamp(q * 1.5f - 0.5f), clamp(q * 1.5f), BLOOD, i % 2 == 0 ? RED : AMBER, HOT, out * grow, t); }
        pool(m, 0, 0, 0, 2.6f * grow, BLOOD, AMBER, 0.6f * out, t, 6); for (int i = 0, c = m.some(14, 8); i < c; i++) { float q = frac(t * 0.03f + rnd(i, 1)), a = TAU * rnd(i, 2), d = own ? 2.7f : 0.9f + 0.4f * q; mist(m, cos(a) * d, 0.4f + 2.6f * q, sin(a) * d, 0.35f + 0.3f * q, i % 3 == 0 ? 0xFFFFB090 : AIR, 0.6f * grow * sin(PI * q), i, t); } if (t > 14) swell(m, 0, 0, 0, 3.2f * ease((t - 14) / 12), 0.6f, 0.3f, DUST, BONE, 0.8f * (1 - clamp((t - 14) / 14)), 2);
    }
    private static void arms(float fore, float upper) { ARMS.bend(2, 0, 0, fore); ARMS.bend(4, 0, 0, -fore); ARMS.bend(1, 0, 0, upper); ARMS.bend(3, 0, 0, -upper); }
    /** Flesh Regrowth: cords of muscle climb out of the ground and weave themselves shut round a great heart. */
    private static void regrow(MagicMesh m, float t, float dur, float r) {
        float k = 1 - smooth((t - dur + 9) / 9), R = Math.max(4, Math.min(7, r * 0.8f)); boolean own = own(m); heart(m, own ? 3.6f : 0, own ? 3.1f : 3.0f, own, (own ? 0.026f : 0.045f) * ease(clamp((t - 5) / 8)), k, t); pool(m, 0, 0, 0, R * 0.55f * ease((t + 1) / 10), BLOOD, 0xFFFF7A5A, 0.7f * k, t, 8); swell(m, 0, 0, 0, R * ease((t - 8) / 14), 0.9f, 0.2f, LEAF, DEW, 0.75f * k * smooth((t - 8) / 4), 6);
        for (int i = 0, c = m.some(9, 6); i < c; i++) { float a = TAU * i / c, g = ease(clamp((t + 1 - i * 0.7f) / 15)), w = i % 2 * 2 - 1; n = 0; for (int j = 0; j <= 16; j++) { float f = g * j / 16f, b = a + w * f * 2.2f, d = (own ? 2.9f : 1.7f) * (1 - 0.62f * f * f) * (own ? 1.15f : 1) + 0.1f; to(cos(b) * d, 0.05f + (own ? 0.95f : 2.6f) * f, sin(b) * d, 0.17f * (1 - 0.55f * j / 16f)); } flow(m, BLOOD, i % 3 == 0 ? 0xFFFF9A7A : RED, HOT, 0.9f * k, k, -t * 0.08f); }
        motes(m, own ? 2.5f : 1.0f, R * 0.85f, 0.1f, 3.0f, 24, k * smooth((t - 6) / 6), t, 9);
    }
    /** Adrenaline Surge: the heart hammers, heat races up the body, likenesses of the next step run ahead of it. */
    private static void surge(MagicMesh m, float t, float dur) {
        float k = smooth((t + 2) / 4) * (1 - smooth((t - dur + 9) / 9)), beat = 0.6f + 0.4f * Math.max(0, sin(t * 0.9f)); if (own(m)) { edges(m, 1.5f, t * 2.2f, BLOOD, RED, BLOOD, AMBER, HOT, 0.9f * k * beat, 5); return; } heart(m, 0, 2.45f, false, 0.022f, k, t * 1.6f);
        for (int i = 0; i < 3; i++) { float q = frac(t / 15 + i / 3f); body(BLOOD, AMBER, 0.45f * k * (1 - q), 0, 0.3f); person(m, -0.25f - 1.3f * q, 0, 0, 0, 1.04f, t * 0.5f + i, 0); } for (int i = 0; i < 6; i++) { float q = frac(t / 11 + i / 6f); coil(m, 0.05f, 2.3f, 0.75f, 0.5f, TAU * i / 6, 2.4f, 0.11f, clamp(q * 1.6f - 0.6f), clamp(q * 1.6f), BLOOD, i % 2 == 0 ? RED : AMBER, HOT, k, t); }
        pool(m, 0, 0, 0, 1.4f * (0.9f + 0.1f * beat), BLOOD, RED, 0.7f * k, t, 3);
    }
    /** Second Wind: a deep breath: green wind climbs round everyone and carries the sickness off. */
    private static void wind(MagicMesh m, float t, float dur, float r) {
        float k = 1 - smooth((t - dur + 9) / 9), R = Math.max(3.2f, Math.min(4.5f, r)); boolean own = own(m); swell(m, 0, 0, 0, R * ease((t + 1) / 12), 0.8f, 0.25f, LEAF, DEW, 0.7f * k, 3);
        for (int i = 0, c = m.some(8, 6); i < c; i++) { float g = clamp((t + 1 - i * 1.6f) / 18), w = i % 2 == 0 ? 1 : 0.75f; coil(m, 0.1f, own ? 1.15f : 3.4f, (own ? 2.6f : 0.9f) * w, R * w * 0.85f, TAU * i / c + t * 0.12f, 5, 0.17f, clamp(g * 1.6f - 0.6f), clamp(g * 1.6f), i % 3 == 2 ? SLATE : LEAF, i % 3 == 2 ? AIR : 0xFF7CEBA0, WHITE, k, t); } if (own) edges(m, 1.5f, t, LEAF, 0xFF7CEBA0, SLATE, AIR, WHITE, 0.6f * k * smooth(t / 5), 7);
        for (int i = 0, c = m.some(12, 7); i < c; i++) { float q = clamp((t - 1 - rnd(i, 1) * 6) / 18), a = TAU * rnd(i, 2) + q * 2.5f, d = (own ? 2.4f : 0.6f) + R * 0.8f * q; if (q > 0 && q < 1) mist(m, cos(a) * d, 0.5f + 2.4f * q, sin(a) * d, 0.36f + 0.25f * q, i % 2 == 0 ? 0xFF6A4A8A : 0xFF7A8A3A, 0.8f * (1 - q), i, t); } motes(m, own ? 2.4f : 0.5f, R * 0.8f, 0.1f, 2.6f, 14, k, t, 4);
    }
    /** Titan Shockwave, BOTH FISTS from above: they strike the ground and the ground rolls away from them. */
    private static void slam(MagicMesh m, float t, float dur, float r) {
        float R = Math.max(4, Math.min(6, r)), fall = clamp((t + 1) / 5), up = clamp((t - 15) / 8), e = t - 4; boolean own = own(m); float x = own ? 4.2f : 1.4f; for (int s = -1; s < 2; s += 2) { float z = s * (own ? 1.7f : 0.85f), y = mix(3.6f, own ? 0.4f : 0.6f, fall * fall) + up * 1.4f; aim(m, FIST, x, y, z, 0.12f, -1, -s * 0.1f, 0, (own ? 0.046f : 0.085f) * ease((t + 2) / 3) * (1 - up), WHITE); if (e < 6) sinew(m, x, y + 2.2f, z * 1.3f, x, y + 0.6f, z, 0, 0, s * 0.2f, 1, 0.24f, s < 0, 1 - clamp(e / 6), t); }
        if (e <= 0) return; float k = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)); cracks(m, own ? 3.0f : 1.4f, 0, R * 0.8f, e, k, 10, 3); swell(m, 0, 0, 0, R * ease(e / 14), 1.0f, 1.1f * (1 - smooth(e / 20)), DUST, BONE, 0.95f * (1 - smooth((e - 9) / 14)), 4); swell(m, 0, 0, 0, R * 0.6f * ease((e - 4) / 14), 0.7f, 0.6f, BLOOD, AMBER, 0.8f * smooth((e - 4) / 2) * (1 - smooth((e - 10) / 12)), 8); standing(m, R * 0.55f, e, dur - 7, 10, 0.36f, 12); clods(m, own ? 3.0f : 1.4f, 0, e, dur * 0.7f, 14, 3.2f, 2.0f, 0.18f, 2); puffs(m, 0, 0, R, e, dur * 0.7f, 14, 0.7f, 6, t); glow(m, x, 0.4f, 0, 2.2f, AMBER, 1 - clamp(e / 4));
    }
    /** Overdrive Apex: 0-30 cords of muscle run over the ground to the caster; 30-96 the titan's arms swell and rise, the ground floats; 100-130 everything holds still; 130 both fists come down; from 180 on it falls back. */
    private static void overdrive(MagicMesh m, float t, float dur, float r) {
        float after = t - 130, k = 1 - smooth((t - dur + 30) / 28), tm = t < 100 ? t : t < 130 ? 100 : t - 30, R = Math.max(6, r * 0.6f), grow = ease(clamp((t - 26) / 55)) * k, blow = ease(clamp((after + 1) / 5)); boolean own = own(m);
        for (int i = 0; i < 9; i++) { float a = TAU * i / 9 + 0.25f, g = ease(clamp((t + 1 - i) / 26)); n = 0; for (int j = 0; j <= 16; j++) { float f = g * j / 16f, b = a + 0.5f * sin(f * 5 + i), d = mix(R * 1.25f, own ? 2.6f : 0.6f, f); to(cos(b) * d, 0.12f + 0.12f * sin(f * 12 - tm * 0.2f + i), sin(b) * d, 0.26f * (0.5f + 0.5f * f)); } flow(m, BLOOD, i % 3 == 0 ? AMBER : RED, HOT, 0.5f * k, k, -tm * 0.1f); } cracks(m, 0, 0, R * 1.1f, t - 8, 0.9f * k, 10, 2); pool(m, 0, 0, 0, R * 0.7f * ease(clamp((t - 10) / 40)), BLOOD, RED, 0.6f * k, tm, 5);
        if (grow > 0.02f) { arms(mix(mix(20, 70, grow), -5, blow), mix(-10, -35, blow)); place(m, ARMS, own ? 7.0f : 0, (own ? 2.6f : 3.4f) - blow * 2.2f, 0, 0, 0, 1, 0, 1, 0, (own ? 0.075f : 0.13f) * grow, WHITE); }
        for (int i = 0, c = m.some(14, 9); i < c && after < 0; i++) { float a = TAU * rnd(i, 1), d = Math.max(own ? 3.4f : 1.5f, R * (0.3f + 0.8f * rnd(i, 2))), up = ease(clamp((t - 36 - rnd(i, 3) * 30) / 30)); if (up > 0) block(m, KIT, cos(a) * d, up * (0.6f + 2.4f * rnd(i, 4)) + 0.1f * sin(tm * 0.1f + i), sin(a) * d, up * (0.22f + 0.26f * rnd(i, 5)), a + tm * 0.02f, tm * 0.015f + i, i % 3 == 0 ? STONE : EARTH, i % 3 == 0 ? STONE : SOD); }
        if (t > 30 && after < 0) for (int i = 0; i < 5; i++) { float q = frac(tm / 30 + i * 0.2f); coil(m, 0.1f, own ? 1.2f : 6, R * 0.5f, own ? R * 0.45f : 1.3f, TAU * i / 5 + tm * 0.03f, 5, 0.30f, clamp(q * 1.5f - 0.5f), clamp(q * 1.5f), BLOOD, i % 2 == 0 ? AMBER : RED, HOT, k * smooth((t - 30) / 20), tm); }
        if (after < 0) return; for (int i = 0; i < 3; i++) { float e = after - 3 - 8 * i, q = clamp(e / 24); if (e > 0) swell(m, 0, 0, 0, r * ease(q * 1.2f), 1.7f, (2.3f - 0.6f * i) * (1 - q), i == 1 ? BLOOD : DUST, i == 1 ? AMBER : BONE, 0.95f * (1 - smooth((q - 0.4f) / 0.6f)), i * 4); }
        float e = after - 3; force(m, 0, 0.2f, 0, 0, 1, 0, clamp(e / 26), r * 0.55f, r * 0.45f, BLOOD, AMBER, 71); clods(m, 0, 0, e, 44, 24, r * 0.8f, 5, 0.45f, 9); standing(m, R * 0.8f, e, 50, 12, 0.6f, 4); puffs(m, 0, 0, r * 0.9f, e, 40, 16, 1.5f, 3, t); sparks(m, 0, 1.2f, 0, 0, 0.6f, 0, e, 30, 30, r * 0.4f, 0.16f, HOT, RED, 8); glow(m, 0, own ? 3.5f : 1.5f, 0, 5, HOT, 1 - clamp(e / 5));
    }
}
