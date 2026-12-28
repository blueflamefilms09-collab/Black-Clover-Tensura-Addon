package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.PI;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.TAU;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.len;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Air Magic, one drawing for every spell: clear heavy pressure. Glassy bodies with a slate rim and a white glint, rings of squeezed air, dust and torn ground. */
final class AirSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "air_step", "pressure_burst", "vacuum_seal",
        "air_gust_jab", "air_needles", "featherfall_gift", "air_updraft", "compression_lance", "air_pressure_wall", "pressure_rampart"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure CLOD = new PaintFigure("air_clod", KIT), FEATHER = new PaintFigure("air_feather", KIT), ARROW = new PaintFigure("air_arrow", KIT);
    private static final int SLATE = 0xFF27506E, DEEP = 0xFF4F86AE, MID = 0xFF93C6E2, PALE = 0xFFE6F8FF, WHITE = 0xFFFFFFFF, DUSTD = 0xFF8C8068, DUSTL = 0xFFF0EAD8, CRACKED = 0xFF241E16;
    private static final float[] G = new float[10];
    private static final float[] LF = {0, 0.48f, 0.72f, 0.87f, 0.97f, 1.07f};
    private static final int[] LC = {0x26E6F8FF, 0x2EE6F8FF, 0x66FFFFFF, 0x9A6FAACC, 0xE027506E, 0x0027506E};

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ the materials
    /** A hollow ball of pressed air: clear in the middle, dark where the light bends round it, a white glint. */
    private static void lens(MagicMesh m, float x, float y, float z, float r, float wobble, float t, float left) {
        if (r < 0.05f || left < 0.04f) return;
        m.facing(x, y, z, G); int n = m.some(22, 12);
        for (int k = 0; k < 6; k++) for (int i = 0; i <= n; i++) {
            float f = LF[k], a = TAU * (i % n) / n, q = f * r * (1 + wobble * sin(a * 3 + t * 0.9f) * sin(a * 2 - t * 0.6f)), o = r * 0.55f * (float) Math.sqrt(Math.max(0, 1 - f * f)), c = cos(a) * q, s = sin(a) * q;
            m.node(x + G[3] * c + G[6] * s + G[0] * o, y + G[4] * c + G[7] * s + G[1] * o, z + G[5] * c + G[8] * s + G[2] * o, 0.5f, 0.5f, alpha(LC[k], left));
        }
        m.net(SOFT, false, n + 1);
        glint(m, x, y, z, r, 1.65f, 3.05f, 0.62f, 0.20f, left); glint(m, x, y, z, r, -1.05f, -0.25f, 0.70f, 0.10f, 0.7f * left);
    }
    /** A curved streak of light on a ball, from angle a0 to a1 as you see it. */
    private static void glint(MagicMesh m, float x, float y, float z, float r, float a0, float a1, float at, float wide, float left) {
        for (int k = 0; k < 2; k++) for (int i = 0; i <= 6; i++) {
            float f = i / 6f, a = mix(a0, a1, f), bow = sin(PI * f), q = r * (at + k * wide * bow), c = cos(a) * q, s = sin(a) * q, o = r * 0.55f;
            m.node(x + G[3] * c + G[6] * s + G[0] * o, y + G[4] * c + G[7] * s + G[1] * o, z + G[5] * c + G[8] * s + G[2] * o, 0.5f, 0.5f, alpha(WHITE, left * (0.25f + 0.75f * bow)));
        }
        m.net(SOFT, false, 7);
    }
    /** A ring of squeezed air round n: clear faces and a dark outer edge, so that it has a body from every side. 80 faces. */
    private static void donut(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float th, float left) {
        if (r < 0.05f || left < 0.04f || th < 0.008f) return;
        th = Math.min(th, r * 0.45f);
        m.ring(0, r - th, alpha(PALE, 0.25f * left)); m.ring(-th, r, alpha(WHITE, 0.82f * left)); m.ring(0, r + th, alpha(SLATE, 0.92f * left)); m.ring(th, r, alpha(MID, 0.72f * left)); m.ring(0, r - th, alpha(PALE, 0.25f * left));
        m.turned(SOFT, false, x, y, z, nx, ny, nz, 20, 0, 0, 0.5f, 0.5f, 0, EVEN);
    }
    /** A flat shock ring over the ground, a white lip with a dark edge before it. */
    private static void floorRing(MagicMesh m, float x, float y, float z, float r, float w, float left) {
        if (r < 0.1f || left < 0.04f) return; int n = m.some(30, 14); w = Math.min(w, r);
        for (int k = 0; k < 4; k++) { float q = k == 0 ? r - w : k == 1 ? r - 0.34f * w : k == 2 ? r : r + 0.2f * w; int c = k == 0 ? alpha(PALE, 0) : k == 1 ? alpha(WHITE, 0.82f * left) : k == 2 ? alpha(SLATE, 0.85f * left) : alpha(SLATE, 0);
            for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n; m.node(x + cos(a) * q, y + 0.04f + (k == 1 ? 0.10f * w : 0), z + sin(a) * q, 0.5f, 0.5f, c); } }
        m.net(SOFT, false, n + 1);
    }
    /** Half a shell along n: only its outline shows, dark, with a second white one inside. */
    private static void dome(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float high, float left) {
        if (r < 0.1f || left < 0.04f) return;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 6; i++) { float a = i * PI / 12.4f; m.ring(sin(a) * high * (pass == 0 ? 1 : 0.95f), Math.max(0.01f, cos(a) * r * (pass == 0 ? 1 : 0.95f)), alpha(pass == 0 ? blend(SLATE, DEEP, i / 6f) : WHITE, left * (pass == 0 ? 0.95f : 0.75f))); }
            m.turned(SOFT, false, x, y, z, nx, ny, nz, pass == 0 ? 26 : 20, 0, 0, 0.5f, 0.5f, 0, RIM);
        }
    }
    /** A spike of pressed air from a foot along d: dark outline, pale body. */
    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float r, float left) {
        float l = len(dx, dy, dz); if (l < 0.05f || r < 0.01f || left < 0.04f) return;
        for (int pass = 0; pass < 2; pass++) {
            float k = pass == 0 ? 1 : 0.55f;
            m.ring(0, 0.01f, alpha(pass == 0 ? DEEP : PALE, 0.3f * left)); m.ring(l * 0.28f, r * k, alpha(pass == 0 ? SLATE : WHITE, left * (pass == 0 ? 0.95f : 0.85f))); m.ring(l, 0.008f, alpha(pass == 0 ? SLATE : WHITE, left));
            m.turned(SOFT, false, x, y, z, dx, dy, dz, 6, 0, 0, 0.5f, 0.5f, 0, pass == 0 ? RIM : EVEN);
        }
    }
    private static float arch; // bows the horns across the blade, so that it reads as a crescent from behind too
    /** A crescent of pressed air: its middle at c, its horns along s, its edge towards f (both unit). A wedge {@code thick} across at its blunt back, so that it shows from behind too; a white front with a dark lip. */
    private static void crescent(MagicMesh m, float cx, float cy, float cz, float fx, float fy, float fz, float sx, float sy, float sz, float half, float sweep, float deep, float thick, float left) {
        if (left < 0.04f || half < 0.1f) return; int n = m.some(16, 8); float nx = fy * sz - fz * sy, ny = fz * sx - fx * sz, nz = fx * sy - fy * sx;
        for (int side = -1; side <= 1; side += 2) {
            for (int k = 0; k < 5; k++) for (int i = 0; i <= n; i++) {
                float u = 2f * i / n - 1, round = (float) Math.pow(Math.max(0, 1 - u * u), 0.55), w = deep * round, back = -sweep * u * u, at = k == 0 ? back - w : k == 1 ? back - 0.5f * w : k == 2 ? back : k == 3 ? back + 0.11f * w + 0.02f : back + 0.22f * w + 0.04f, up = arch * (u * u - 0.4f) + side * 0.5f * thick * round * (k == 0 ? 1 : k == 1 ? 0.6f : k == 2 ? 0.08f : 0), o = u * half;
                int c = k == 0 ? alpha(SLATE, 0.85f * left) : k == 1 ? alpha(MID, 0.55f * left) : k == 2 ? alpha(WHITE, 0.98f * left) : k == 3 ? alpha(SLATE, 0.95f * left) : alpha(SLATE, 0);
                m.node(cx + fx * at + sx * o + nx * up, cy + fy * at + sy * o + ny * up, cz + fz * at + sz * o + nz * up, 0.5f, 0.5f, c);
            }
            m.net(SOFT, false, n + 1);
        }
        for (int k = 0; k < 3; k++) for (int i = 0; i <= n; i++) {                                    // the blunt back
            float u = 2f * i / n - 1, round = (float) Math.pow(Math.max(0, 1 - u * u), 0.55), at = -sweep * u * u - deep * round, up = arch * (u * u - 0.4f) + (k - 1) * 0.5f * thick * round, o = u * half;
            m.node(cx + fx * at + sx * o + nx * up, cy + fy * at + sy * o + ny * up, cz + fz * at + sz * o + nz * up, 0.5f, 0.5f, alpha(k == 1 ? PALE : SLATE, (k == 1 ? 0.35f : 0.8f) * left));
        }
        m.net(SOFT, false, n + 1);
    }
    /** A block torn out of the ground: grass, dirt or stone by i; s = blocks for a pixel (8 pixels a side). */
    private static void clod(MagicMesh m, int i, float x, float y, float z, float s, float turn) {
        if (s < 0.006f) return; int j = i % 3; PaintFigure.rest(); PaintFigure.bend(j, turn * 0.7f, turn, turn * 0.4f); CLOD.part(m, j, x, y, z, s);
    }
    private static void dust(MagicMesh m, float x, float y, float z, float r, float left, int seed, float t) { FlowSoft.puff(m, x, y, z, r, DUSTD, DUSTL, 0.92f * left, seed, t); }
    private static void crack(MagicMesh m, float x, float y, float z, float r, float turn, float left) { m.sign(CRACK, false, x, y + 0.02f, z, 0, 1, 0, r, turn, alpha(CRACKED, 0.9f * left)); }
    private static void arrow(MagicMesh m, float x, float y, float z, float yaw, float tip, float left) { if (left > 0.3f) { PaintFigure.rest(); ARROW.draw(m, x, y, z, 0.096f, yaw, tip, -99, 99, 0.1f, alpha(WHITE, clamp(left * 1.5f))); } }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float L, float p) {
        switch (spell) {
            case 0 -> bullet(m, t, dur, L, p);
            case 1 -> blade(m, t, dur, L, p);
            case 5 -> step(m, t, dur, L);
            case 8 -> jab(m, t, dur, L, p);
            case 9 -> needles(m, t, dur, L);
            case 12 -> lance(m, t, dur, L, p);
            default -> { return false; }
        }
        return true;
    }

    /** Air Bullet: a fat glass slug with a hot nose and a vapour skirt; the air it shoved aside stays behind it as widening rings. */
    private static void bullet(MagicMesh m, float t, float dur, float L, float p) {
        p = clamp(p) * 0.25f + 1.0f;
        float x = 1.1f + (L - 1.1f) * clamp(t / dur), out = 1 - smooth((t - dur + 4) / 4);
        if (t < 7) { float e = ease(t / 7); donut(m, 1.7f, 0, 0, 1, 0, 0, p * (0.45f + 1.35f * e), 0.2f * p * (1 - e * 0.7f), 1 - e * e); donut(m, 1.2f, 0, 0, 1, 0, 0, p * (0.3f + 0.65f * e), 0.12f * p, 1 - e); }
        if (t < 16) donut(m, 2.4f, 0, 0, 1, 0, 0, p * (0.8f + 2.0f * ease(t / 14)), 0.26f * p * (1 - t / 24), 1 - smooth((t - 9) / 7));      // the recoil: one wide ring that stays round you while the shot flies
        float speed = (L - 1.1f) / dur;
        for (int k = -1; k <= 1; k += 2) for (int o = 0; o < 2; o++) {                           // the wake opens to both sides like that of a boat: this is what you see round your own back
            for (int j = 0; j <= 16; j++) { float f = j / 16f, at = mix(Math.max(1.4f, x - 13 * speed), x + 0.3f, f), age = Math.max(0, (x - at) / speed), q = p * (0.6f + 2.4f * ease(age / 13) - o * 0.5f * clamp(age / 6));
                m.point(at, (o == 0 ? 0.0f : -0.55f) - 0.02f * age, k * q, (o == 0 ? 0.7f : 0.34f) * p * sin(PI * (0.22f + 0.74f * f)), alpha(blend(o == 0 ? DEEP : MID, WHITE, f * f), out * (0.55f + 0.42f * f))); }
            m.blade(SOFT, false, 0, 0.5f, 0, 0.45f, k);
        }
        for (int k = 0; k < 8; k++) {                                                        // the rings it leaves: each born as the slug goes through
            float at = 3.0f + k * Math.max(2.6f, (L - 3) / 8), born = dur * (at - 1.1f) / Math.max(1, L - 1.1f), age = t - born; if (at > L - 0.6f || age <= 0 || age > 11) continue;
            donut(m, at, 0, 0, 1, 0, 0, p * (0.65f + 1.55f * ease(age / 11)), 0.3f * p * (1 - age / 16), (1 - smooth((age - 5) / 6)) * out);
        }
        float s = p * out;
        for (int pass = 0; pass < 2; pass++) {                                               // the slug
            float k = pass == 0 ? 1 : 0.8f; int edge = pass == 0 ? SLATE : WHITE;
            m.ring(-1.45f * s, 0.02f, alpha(edge, 0.1f)); m.ring(-1.0f * s, 0.34f * s * k, alpha(edge, 0.55f)); m.ring(-0.3f * s, 0.55f * s * k, alpha(edge, 0.9f)); m.ring(0.35f * s, 0.55f * s * k, alpha(edge, 0.95f)); m.ring(0.78f * s, 0.34f * s * k, alpha(edge, 0.95f)); m.ring(0.96f * s, 0.02f, alpha(edge, 1));
            m.turned(SOFT, false, x, 0, 0, 1, 0, 0, 16, 0, 0, 0.5f, 0.5f, 0, pass == 0 ? CORE : RIM);
        }
        lens(m, x + 0.15f * s, 0, 0, 0.62f * s, 0.03f, t, 0.9f * out);
        m.sprite(SOFT, true, x + 0.55f * s, 0.12f * s, 0, 0.34f * s, 0, alpha(WHITE, 0.95f * out));
        m.ring(0.2f * s, 0.6f * s, alpha(WHITE, 0.9f * out)); m.ring(-0.5f * s, 1.0f * s, alpha(PALE, 0.62f * out)); m.ring(-1.1f * s, 1.3f * s, alpha(MID, 0)); m.turned(SMOKE, false, x, 0, 0, 1, 0, 0, 18, 3, 0.6f, -t * 0.12f, 0, 0, EVEN);   // the vapour skirt
        for (int i = 0, n = m.some(7, 4); i < n; i++) {                                      // pressure lines that wrap it
            float a = i * TAU / n + t * 0.5f, q = p * (0.82f + 0.25f * rnd(i, 1)), x0 = Math.max(1.2f, x - 3.6f * p * (0.6f + 0.4f * rnd(i, 2))), x1 = x - 0.2f; if (x1 <= x0 + 0.3f) continue;
            for (int j = 0; j <= 6; j++) { float f = j / 6f, b = a + f * 1.1f; m.point(mix(x0, x1, f), cos(b) * q * (1.15f - 0.35f * f), sin(b) * q * (1.15f - 0.35f * f), 0.075f * p * sin(PI * (0.08f + 0.86f * f)), alpha(blend(DEEP, WHITE, f), 0.95f * out)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
    }

    /** Air Blade: one wide crescent of pressed air, tipped to one side, that ploughs up the ground under it. */
    private static void blade(MagicMesh m, float t, float dur, float L, float p) {
        float x = 1.3f + (L - 0.5f) * clamp(t / dur), y = 0.1f, out = 1 - smooth((t - dur + 4) / 4), grow = ease((t + 1) / 4), c = cos(0.5f), s = sin(0.5f), half = 3.1f * grow;
        if (t < 6) { float e = ease(t / 6); donut(m, 1.8f, y, 0, 1, 0, 0, 0.5f + 1.2f * e, 0.15f * (1 - e * 0.6f), 1 - e * e); }
        if (t < 15) for (int k = 0; k < 2; k++) {                                            // the swing that threw it: a long sweep left hanging in front of you, as tilted as the blade
            for (int j = 0; j <= 16; j++) { float f = j / 16f, a = mix(-1.25f, 1.25f, f) + (k == 0 ? 0 : PI), q = 3.0f + 0.6f * ease(t / 12), v = cos(a) * q, side = sin(a) * q;
                m.point(2.2f + 0.6f * sin(PI * f), y + s * v - c * side * 0.35f, c * v + s * side * 0.35f, 0.38f * sin(PI * (0.04f + 0.92f * f)) * clamp(t * 0.5f), alpha(blend(DEEP, WHITE, f), (1 - smooth((t - 7) / 8)))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        arch = 2.2f * grow;
        crescent(m, x, y, 0, 1, 0, 0, 0, s, c, half, 1.9f * grow, 2.0f * grow, 1.8f * grow, out);
        for (int k = 1; k <= 2; k++) if (x - 1.35f * k > 1.4f) crescent(m, x - 2.0f * k, y, 0, 1, 0, 0, 0, s, c, half * (1 - 0.12f * k), 1.6f, 1.1f, 0.9f, (0.85f - 0.22f * k) * out);
        arch = 0;
        for (int k = -1; k <= 1; k += 2) {                                                   // the two horns draw their wakes
            float hz = k * c * half + s * 1.3f * grow, hy = y + k * s * half - c * 1.3f * grow;   // the arched horn tips
            for (int j = 0; j <= 7; j++) { float f = j / 7f, at = x - 1.25f * grow - 9.0f * (1 - f); m.point(Math.max(1.2f, at), hy, hz, 0.6f * f, alpha(blend(DEEP, WHITE, f * f), f * out)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0; i < 10; i++) {                                                       // dust and clods thrown up behind it
            float at = 2.4f + i * 1.75f, age = t - dur * (at - 1.3f) / Math.max(1, L - 0.5f); if (at > L + 0.5f || age <= 0 || age > 12) continue;
            crack(m, at, -1.47f, 0, 0.9f, i * 1.9f, out * (1 - age / 12));
            float z = (i % 2 == 0 ? 1 : -1) * (0.5f + 0.5f * rnd(i, 3) + age * 0.07f), e = age / 12;
            dust(m, at, -1.45f + 0.25f * e, z, 0.3f + 0.45f * e, (1 - e) * out, i, t);
            clod(m, i, at + 0.2f, -1.4f + 1.6f * sin(PI * e) * (0.4f + rnd(i, 4)), z * 1.2f, 0.035f * (1 - smooth((e - 0.7f) / 0.3f)), age * 0.5f + i);
        }
    }

    /** Air Step: a disc of air stamped behind you as a springboard, then hard six-cornered pads that pop up under each stride and ring as they are trodden. */
    private static void step(MagicMesh m, float t, float dur, float L) {
        float out = 1 - smooth((t - dur + 4) / 4), e = ease(t / 8);
        donut(m, -0.1f, -0.1f, 0, 1, 0.15f, 0, 0.45f + 1.0f * e, 0.24f * (1 - 0.6f * e), 1 - smooth((t - 3) / 4));
        floorRing(m, 0, -0.97f, 0, 0.5f + 2.2f * e, 0.8f, 1 - smooth((t - 5) / 6));
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = 1.9f + i * 2.5f / n, q = 0.4f + 1.8f * e * (0.6f + rnd(i, 1)); if (e < 0.95f) { dust(m, cos(a) * q, -0.75f, sin(a) * q, 0.25f + 0.3f * e, 1 - e, i, t); clod(m, i, cos(a) * q * 1.15f, -0.9f + 1.4f * sin(PI * e) * rnd(i, 2), sin(a) * q * 1.15f, 0.032f * (1 - e), t * 0.4f + i); } }
        for (int k = 0; k < 5; k++) {                                                        // the steps, left and right, climbing and coming down
            float f = (k + 0.6f) / 5.2f, x = L * f, y = -0.72f + 0.7f * sin(PI * f), z = k % 2 == 0 ? 1.5f : -1.5f, age = t - k * 1.1f, pop = ease(age / 3), left = smooth(age) * (1 - smooth((age - 6) / 5)) * out; if (age <= 0 || left < 0.04f) continue;
            pad(m, x, y, z, 0.95f * pop + 0.14f * sin(PI * clamp(age / 4)), left);
            float ring = clamp((age - 1) / 7); donut(m, x, y - 0.1f - 0.3f * ring, z, 0, 1, 0, 0.7f + 0.8f * ring, 0.13f * (1 - ring), (1 - ring) * out);
        }
        float head = L * ease(t / 6);
        for (int k = -1; k <= 1; k += 2) {
            for (int j = 0; j <= 9; j++) { float f = j / 9f, at = head * f; m.point(at, -0.45f + 0.35f * sin(f * 7 + k), k * (2.6f + 0.25f * sin(f * 5 + t * 0.3f)), 0.2f * sin(PI * (0.06f + 0.9f * f)), alpha(blend(DEEP, PALE, f), 0.85f * out)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        if (t > 4) { float a = clamp((t - 4) / 8); floorRing(m, L, -0.97f, 0, 0.3f + 1.8f * ease(a), 0.6f, 1 - a); for (int i = 0; i < 6; i++) { float g = i * TAU / 6, q = 0.6f + 1.2f * ease(a); dust(m, L + cos(g) * q, -0.75f, sin(g) * q, 0.2f + 0.2f * a, 1 - a, i + 9, t); } }
    }
    /** A six-cornered step of hard air lying flat: a thick dark frame, a bright inner edge, a clear middle. */
    private static void pad(MagicMesh m, float x, float y, float z, float r, float left) {
        if (r < 0.03f || left < 0.04f) return;
        for (int k = 0; k < 6; k++) { float q = r * (k == 0 ? 0.02f : k == 1 ? 0.7f : k == 2 ? 0.82f : k == 3 ? 1 : k == 4 ? 1.08f : 0.95f), h = k == 5 ? -0.2f : 0; int c = alpha(k == 0 ? PALE : k == 1 ? MID : k == 2 ? WHITE : k == 3 ? SLATE : k == 4 ? SLATE : DEEP, left * (k == 0 ? 0.5f : k == 1 ? 0.75f : 0.97f));
            for (int i = 0; i <= 6; i++) { float a = i * TAU / 6; m.node(x + cos(a) * q, y + h, z + sin(a) * q, 0.5f, 0.5f, c); } }
        m.net(SOFT, false, 7);
    }

    /** Gust Jab: a blunt fist of air punched out, three rings widening behind its face like a cone. */
    private static void jab(MagicMesh m, float t, float dur, float L, float p) {
        float go = ease(t / 6), out = 1 - smooth((t - 7) / (dur - 7)), x = 0.9f + (L - 0.9f) * go, r = 0.4f + 1.15f * go;
        for (int pass = 0; pass < 2; pass++) {
            float k = pass == 0 ? 1 : 0.82f; int col = pass == 0 ? SLATE : WHITE;
            m.ring(-1.0f * r * k, r * k, alpha(col, 0.15f * out)); m.ring(-0.42f * r, r * 0.94f * k, alpha(col, 0.75f * out)); m.ring(0, r * 0.7f * k, alpha(col, 0.85f * out)); m.ring(0.26f * r * k, r * 0.36f * k, alpha(col, 0.9f * out)); m.ring(0.36f * r * k, 0.02f, alpha(col, out));
            m.turned(SOFT, false, x, 0, 0, 1, 0, 0, 22, 0, 0, 0.5f, 0.5f, 0, RIM);
        }
        lens(m, x, 0, 0, r * 0.72f, 0.07f, t, 0.75f * out);
        for (int k = 0; k < 3; k++) { float at = 1.0f + (L - 1.3f) * k / 2.6f, age = t - k * 1.4f; if (age <= 0 || x < at + 0.1f) continue; donut(m, at, 0, 0, 1, 0, 0, (0.55f + 0.55f * k) * (0.75f + 0.45f * ease(age / 9)), 0.14f + 0.02f * k, smooth(age) * (1 - smooth((age - 6) / 6))); }
        float hit = clamp((t - 3) / 9);
        if (hit > 0 && hit < 1) for (int i = 0; i < 4; i++) {                                // the blow rings out in four curved brackets, like the lines of a drawn punch
            float a = i * PI / 2 + PI / 4, ca = cos(a), sa = sin(a), q = 2.0f + 1.2f * ease(hit);
            crescent(m, x - 0.3f, ca * q, sa * q, 0, ca, sa, 0, -sa, ca, 1.2f * (0.5f + 0.5f * ease(hit * 2)), 0.65f, 0.6f * (1 - 0.6f * hit), 0.34f, 1 - hit * hit);
        }
        for (int i = 0; i < 6; i++) {
            float at = 1.0f + i * 0.65f, age = t - i * 0.8f, e = clamp(age / 10); if (age <= 0 || e >= 1) continue; float z = (i % 2 == 0 ? 0.6f : -0.6f) * (1 + e);
            dust(m, at, -1.35f, z, 0.25f + 0.4f * e, 1 - e, i, t); clod(m, i, at + 2.0f * e, -1.35f + 1.2f * sin(PI * e), z * 1.15f, 0.032f * (1 - e * e), age * 0.6f);
        }
    }

    /** Air Needles: four long needles fan out (the drawing runs along the first of them), each with two drill rings, over one snap of air at the hand. */
    private static void needles(MagicMesh m, float t, float dur, float L) {
        float out = 1 - smooth((t - dur + 4) / 4);
        if (t < 8) { float e = ease(t / 8), ca = cos(0.178f), sa = sin(0.178f); donut(m, 1.7f * ca, 0, 1.7f * sa, ca, 0, sa, 0.5f + 1.7f * e, 0.22f * (1 - 0.6f * e), 1 - e * e); floorRing(m, 1.5f, -1.45f, 0.3f, 0.3f + 2.0f * e, 0.7f, 1 - e); }
        for (int i = 0; i < 4; i++) {
            float a = i * 0.119f, slope = i == 0 || i == 3 ? 0 : -0.06f, dx = cos(a), dy = slope, dz = sin(a), head = Math.min(L, 2.6f + 1.8f * t), long_ = Math.min(3.6f, head - 0.9f);
            float apart = (i - 1.5f) * 0.95f * (1 - 0.7f * clamp((head - 3) / (L - 3))), ox = -sin(0.178f) * apart, oz = cos(0.178f) * apart, oy = i == 0 || i == 3 ? -0.15f : 0.3f;       // apart enough to be counted from behind
            spike(m, ox + dx * (head - long_), oy + dy * (head - long_), oz + dz * (head - long_), dx * long_, dy * long_, dz * long_, 0.3f, out);
            for (int j = 0; j <= 7; j++) { float f = j / 7f, at = Math.max(1.2f, head - long_ * 0.8f - 7.0f * (1 - f)); m.point(ox + dx * at, oy + dy * at, oz + dz * at, 0.17f * f, alpha(blend(DEEP, WHITE, f), f * out)); }
            m.ribbon(SOFT, false, 0, 0.5f);
            for (int k = 0; k < 2; k++) { float at = head - long_ * (0.42f + 0.48f * k); if (at > 1.5f) donut(m, ox + dx * at, oy + dy * at, oz + dz * at, dx, dy, dz, 0.46f + 0.14f * k + 0.05f * sin(t * 1.7f + i), 0.14f, (0.95f - 0.2f * k) * out); }
            for (int k = 0; k < 3; k++) { float at = 2.8f + k * 3.6f, age = t - (at - 2.6f) / 1.8f - 1; if (at < head - long_ && age > 0 && age < 8) donut(m, ox + dx * at, oy + dy * at, oz + dz * at, dx, dy, dz, 0.3f + 0.15f * age, 0.16f, (1 - age / 8) * out); }
        }
    }

    /** Compression Lance: the air is squeezed to a point, then a needle of it runs the whole line, strung with discs of pressure. */
    private static void lance(MagicMesh m, float t, float dur, float L, float p) {
        float fade = 1 - smooth((t - 9) / (dur - 9)), go = ease((t - 2.2f) / 3), tip = 1.5f + (L - 1.5f) * go;
        if (t < 5) for (int k = 0; k < 3; k++) { float e = clamp((t - k * 0.5f) / 3.2f); if (e < 1) donut(m, 1.6f + 0.25f * k, 0, 0, 1, 0, 0, 2.0f * (1 - e) + 0.2f, 0.11f, smooth(e * 3 + 0.3f)); }
        if (t < 2.2f) { lens(m, 1.6f, 0, 0, 0.55f * smooth(t / 1.5f), 0.06f, t, 1); return; }
        float w = fade * (1 + 0.5f * (1 - smooth((t - 5) / 3)));
        for (int pass = 0; pass < 2; pass++) {                                               // the sheath and the white needle in it
            float r = (pass == 0 ? 0.30f : 0.12f) * w; int c = pass == 0 ? SLATE : WHITE;
            m.ring(0, 0.01f, alpha(c, 0.4f)); m.ring(0.7f, r, alpha(c, 0.95f * fade)); m.ring(Math.max(0.8f, tip - 2.3f), r * 1.05f, alpha(c, 0.95f * fade)); m.ring(tip - 1.1f, 0.01f, alpha(c, fade));
            m.turned(SOFT, false, 1.1f, 0, 0, 1, 0, 0, 8, 0, 0, 0.5f, 0.5f, 0, pass == 0 ? RIM : EVEN);
        }
        spike(m, tip - 1.9f, 0, 0, 2.6f, 0, 0, 0.55f * w, fade);
        for (int k = 0; k < 3; k++) {                                                        // the discs it presses out
            float at = 3.0f + k * (L - 4) / 2.5f; if (at > tip - 0.3f) continue; float age = t - 2.2f - 3 * (at - 1.5f) / Math.max(1, L - 1.5f) * 0.6f; if (age < 0) continue;
            donut(m, at, 0, 0, 1, 0, 0, 0.5f + 0.8f * ease(age / 12), 0.14f * (1 - clamp(age / 17)), (1 - smooth((age - 7) / 7)) * fade);
        }
        for (int k = 0; k < 3; k++) {                                                        // the drill: three thick vanes wound round the needle, widest at your end
            float reach = Math.min(tip - 0.6f, 9.0f), open = ease((t - 2.2f) / 5);
            for (int pass = 0; pass < 2; pass++) {
                for (int j = 0; j <= 18; j++) { float f = j / 18f, at = mix(1.5f, reach, f), a = k * TAU / 3 + f * 3.6f - t * 0.55f, q = (0.35f + 1.55f * (1 - f) * open) * (pass == 0 ? 1 : 0.93f);
                    m.point(at, cos(a) * q, sin(a) * q, (pass == 0 ? 0.27f : 0.11f) * sin(PI * (0.08f + 0.86f * f)) * (1.25f - 0.7f * f), alpha(pass == 0 ? blend(SLATE, DEEP, f) : WHITE, 0.95f * fade)); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
        if (go >= 0.98f) {
            float e = clamp((t - 4.8f) / (dur - 4.8f));
            donut(m, L, 0, 0, 1, 0, 0, 0.5f + 1.8f * ease(e), 0.22f * (1 - e * 0.7f), 1 - e * e);
            for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n, q = 0.3f + 1.6f * ease(e); spike(m, L + 0.2f, cos(a) * q * 0.4f, sin(a) * q * 0.4f, 0.55f, cos(a) * 1.5f * ease(e * 2), sin(a) * 1.5f * ease(e * 2), 0.14f * (1 - e), 1 - e); }
            lens(m, L, 0, 0, 0.4f + 1.1f * ease(e * 1.5f), 0.05f, t, 1 - smooth(e * 1.6f));
        }
    }

    // ------------------------------------------------------------------ on the ground and round a body
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 2 -> deadAir(m, t, dur, r);
            case 3 -> storm(m, t, dur);
            case 4 -> cushion(m, t, dur);
            case 6 -> swell(m, t, dur);
            case 7 -> seal(m, t, dur, r);
            case 10 -> featherfall(m, t, dur, r);
            case 11 -> updraft(m, t, dur, r);
            case 13 -> wall(m, t, dur, r);
            case 14 -> rampart(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Dead Air: a still, hollow dome. The air streams out of its crown, arrows stop dead in it and drop, dust and pebbles hang without moving. */
    private static void deadAir(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 9), out = 1 - smooth((t - dur + 10) / 10), live = in * out; if (live < 0.02f) return;
        dome(m, 0, 0, 0, 0, 1, 0, r * in, r * 0.74f * in, live);
        floorRing(m, 0, 0, 0, r * in, 0.55f, live);
        for (int k = 0; k < 2; k++) { float f = frac(t * 0.022f + k * 0.5f); floorRing(m, 0, 0.02f, 0, r * (1 - 0.85f * f), 0.5f, live * 0.8f * sin(PI * f)); }
        crack(m, 0, 0, 0, r * 0.7f * in, 0.4f, out);
        float top = r * 0.74f;
        for (int i = 0, n = m.some(6, 4); i < n; i++) {                                      // the air leaving by the crown
            float a = i * TAU / n + t * 0.02f, f0 = frac(t * 0.035f + rnd(i, 1));
            for (int j = 0; j <= 8; j++) { float f = j / 8f, u = f0 * 0.6f + f * 0.55f, q = r * 0.55f * (1 - smooth(u)) + 0.15f; m.point(cos(a + u * 2) * q, top * 0.72f + u * 2.9f, sin(a + u * 2) * q, 0.13f * sin(PI * (0.05f + 0.9f * f)), alpha(blend(DEEP, PALE, f), live * sin(PI * f0))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        donut(m, 0, top + 1.9f * in, 0, 0, 1, 0, 0.5f + 0.08f * sin(t * 0.4f), 0.11f, live * 0.9f);
        for (int i = 0, n = m.some(6, 3); i < n; i++) {                                      // arrows that lose the air under them
            float c = frac(t / 36f + i / 6f), a = i * 2.4f + 0.7f, q = r * (0.35f + 0.42f * rnd(i, 2)), ex = cos(a) * q, ez = sin(a) * q, y0 = 1.3f + 1.2f * rnd(i, 3), stop = ease(c / 0.28f), fall = smooth((c - 0.44f) / 0.26f);
            float back = 1.5f * (1 - stop), x = ex + cos(a) * back, z = ez + sin(a) * back, y = mix(y0, 0.45f, fall * fall);
            arrow(m, x, y, z, (float) Math.atan2(-cos(a), -sin(a)), fall * 1.45f, live * smooth(c * 9) * (1 - smooth((c - 0.92f) / 0.08f)));
            if (c > 0.2f && c < 0.45f) donut(m, ex, y0, ez, cos(a), 0, sin(a), 0.2f + 1.6f * (c - 0.2f), 0.05f, live * (1 - (c - 0.2f) * 4));
            if (c > 0.7f && c < 0.95f) dust(m, ex, 0.12f, ez, 0.2f + (c - 0.7f) * 0.8f, live * (0.95f - c) * 3.5f, i, t);
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * 2.39996f, q = r * 0.85f * (float) Math.sqrt((i + 0.6f) / 14), y = (0.35f + 2.2f * rnd(i, 5)) * in; clod(m, i, cos(a) * q, y, sin(a) * q, 0.017f * live * (0.6f + rnd(i, 6)), i * 1.3f + sin(t * 0.05f) * 0.06f); }
    }

    /** Air Blade Storm: five crescents whirl out from the caster to their orbit and leave the wind of it behind (the server turns them 0.14 a tick, 1.8 out, 1.3 up). */
    private static void storm(MagicMesh m, float t, float dur) {
        float out = 1 - smooth((t - dur + 12) / 12), born = ease(t / 22), rho = 1.8f * born + 1.3f * sin(PI * clamp(t / 26));
        if (t < 24) { float e = t / 24; floorRing(m, 0, 0, 0, 0.6f + 3.6f * ease(e), 1.0f, 1 - e * e); donut(m, 0, 0.3f + 1.6f * ease(e), 0, 0, 1, 0, 1.0f + 1.6f * ease(e), 0.2f * (1 - e), 1 - e); for (int i = 0; i < 9; i++) { float a = i * 0.7f, q = 0.8f + 2.8f * ease(e); dust(m, cos(a) * q, 0.25f, sin(a) * q, 0.25f + 0.35f * e, 1 - e, i, t); clod(m, i, cos(a) * q * 0.9f, 0.2f + 2.0f * sin(PI * e) * rnd(i, 1), sin(a) * q * 0.9f, 0.036f * (1 - e * e), t * 0.3f + i); } }
        float solid = 1 - smooth((t - 26) / 18), low = 0.72f + 0.58f * solid;
        for (int k = 0; k < 5; k++) {
            float a = t * 0.14f + k * TAU / 5, y = low * (0.4f + 0.6f * born) + 0.12f * sin(t * 0.2f + k), c = cos(a), s = sin(a), x = c * rho, z = s * rho, big = 0.7f + 0.3f * solid;
            crescent(m, x, y, z, -s, 0, c, c * 0.85f, 0.52f, s * 0.85f, 0.95f * big * (0.5f + 0.5f * born), 0.6f * big, 0.65f * big, 0.34f * big, out * (0.82f + 0.18f * solid));
            for (int j = 0; j <= 12; j++) { float f = j / 12f, b = a - 1.15f * (1 - f) - 0.12f, q = rho * (1 + 0.05f * sin(f * 4 + k)); m.point(cos(b) * q, y - 0.03f, sin(b) * q, (0.12f + 0.15f * solid) * f * sin(PI * (0.1f + 0.86f * f)) + 0.01f, alpha(blend(SLATE, PALE, f * f), 0.95f * out * smooth(f * 2.5f))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        floorRing(m, 0, 0, 0, rho * (1 + 0.04f * sin(t * 0.3f)), 0.35f, 0.65f * out * born);
        for (int i = 0; i < 4; i++) { float a = t * 0.11f + i * TAU / 4; dust(m, cos(a) * rho, 0.14f, sin(a) * rho, 0.24f, 0.7f * out * born, i + 20, t); }
    }

    /** Air Cushion Armour, while it lasts: a cushion of air to stand on and three small panes that circle the hips. */
    private static void cushion(MagicMesh m, float t, float dur) {
        float in = ease((t + 1) / 8), out = 1 - smooth((t - dur + 12) / 12), live = in * out; if (live < 0.03f) return;
        float breathe = sin(t * 0.22f);
        donut(m, 0, 0.14f, 0, 0, 1, 0, 0.72f + 0.05f * breathe, 0.15f - 0.02f * breathe, live);
        { float f = frac(t * 0.035f); floorRing(m, 0, 0, 0, 0.7f + 0.9f * f, 0.3f, live * 0.8f * (1 - f)); }
        for (int k = 0; k < 3; k++) { float a = t * 0.07f + k * TAU / 3; pane(m, cos(a) * 0.95f, 0.95f + 0.07f * sin(t * 0.13f + k * 2), sin(a) * 0.95f, cos(a), 0, sin(a), 0.34f, live); }
        for (int k = 0; k < 2; k++) { for (int j = 0; j <= 14; j++) { float f = j / 14f, a = t * 0.09f + k * PI + f * 3.4f; m.point(cos(a) * 0.68f, 0.2f + 1.0f * f, sin(a) * 0.68f, 0.06f * sin(PI * (0.05f + 0.9f * f)), alpha(blend(DEEP, WHITE, f), 0.8f * live)); } m.ribbon(SOFT, false, 0, 0.5f); }
    }
    /** A six-cornered pane of hard air that looks along n: dark frame, clear middle, a white slash of light. */
    private static void pane(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float left) {
        if (r < 0.03f || left < 0.04f) return;
        float l = Math.max(1e-4f, len(nx, 0, nz)), sx = -nz / l, sz = nx / l, ux = ny * sz, uy = nz * sx - nx * sz, uz = -ny * sx;
        for (int k = 0; k < 4; k++) { float q = r * (k == 0 ? 0.02f : k == 1 ? 0.8f : k == 2 ? 0.86f : 1.08f); int c = alpha(k == 0 ? PALE : k == 1 ? MID : SLATE, left * (k == 0 ? 0.30f : k == 1 ? 0.55f : k == 2 ? 0.95f : 0.85f));
            for (int i = 0; i <= 6; i++) { float a = i * TAU / 6 + PI / 6, u = cos(a) * q, v = sin(a) * q; m.node(x + sx * u + ux * v, y + uy * v, z + sz * u + uz * v, 0.5f, 0.5f, c); } }
        m.net(SOFT, false, 7);
        for (int k = 0; k < 2; k++) { float a = -0.55f + 0.22f * k, b = 0.55f - 0.22f * k; m.node(x + sx * a * r + ux * (b - 0.45f) * r, y + uy * (b - 0.45f) * r, z + sz * a * r + uz * (b - 0.45f) * r, 0.5f, 0.5f, alpha(WHITE, 0.3f * left)); m.node(x + sx * (a + 0.45f) * r + ux * (b + 0.05f) * r, y + uy * (b + 0.05f) * r, z + sz * (a + 0.45f) * r + uz * (b + 0.05f) * r, 0.5f, 0.5f, alpha(WHITE, left)); }
        m.net(SOFT, false, 2);
    }

    /** Pressure Burst, the second before: the orb swells and trembles, pulling rings, dust and ground up into it; a ring on the floor shows how far it will throw. */
    private static void swell(MagicMesh m, float t, float dur) {
        float e = clamp(t / dur), q = 0.9f + 1.5f * ease(e) + 0.05f * e * sin(t * 2.6f), y = 2.1f;
        m.ring(-q * 0.8f, 0.02f, alpha(SLATE, 0.8f)); m.ring(-q * 0.55f, q * 0.6f, alpha(DEEP, 0.72f)); m.ring(0, q * 0.82f, alpha(MID, 0.6f)); m.ring(q * 0.55f, q * 0.6f, alpha(PALE, 0.4f)); m.ring(q * 0.8f, 0.02f, alpha(WHITE, 0.5f));
        m.turned(SOFT, false, 0, y, 0, 0, 1, 0, 16, 0, 0, 0.5f, 0.5f, 0, EVEN);              // something in the middle: the air packed so tight it shows
        lens(m, 0, y, 0, q, 0.04f + 0.07f * e, t * 1.6f, 1);
        lens(m, 0, y, 0, q * 0.55f, 0.1f, -t * 2, 0.9f);
        for (int k = 0; k < 3; k++) { float a = t * (0.13f + 0.03f * k) + k * 2.1f, f = frac(t * 0.075f + k / 3f); donut(m, 0, y, 0, sin(a) * 0.8f, cos(a * 0.7f + k), cos(a) * 0.8f, q * (2.0f - 0.95f * f), 0.28f, sin(PI * f) * smooth(t / 5)); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                                     // air dragged in
            float a = i * 2.39996f, up = -0.35f + 1.5f * rnd(i, 1), f = frac(t * 0.075f + rnd(i, 2)), d = 4.2f * (1 - f) + q * 0.6f, dx = cos(a) * cos(up), dy = sin(up), dz = sin(a) * cos(up); if (y + dy * d < 0.1f) dy = -dy * 0.4f;
            m.point(dx * d, y + dy * d, dz * d, 0.03f, alpha(PALE, 0)); m.point(dx * (d - 0.6f), y + dy * (d - 0.6f), dz * (d - 0.6f), 0.11f * f + 0.03f, alpha(DEEP, 0.9f * sin(PI * f))); m.point(dx * (d - 1.1f), y + dy * (d - 1.1f), dz * (d - 1.1f), 0.015f, alpha(WHITE, sin(PI * f))); m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.39996f + e * 1.5f, f = clamp(e * 1.25f - 0.35f * rnd(i, 3)), d = mix(2.6f, q * 0.95f, f * f); clod(m, i, cos(a) * d, mix(0.2f, y - 0.2f, f * f), sin(a) * d, 0.026f * smooth(t / 4), t * 0.14f + i); }
        floorRing(m, 0, 0, 0, 4.5f * ease(t / 7), 0.35f, 0.55f + 0.35f * sin(t * 0.9f) * e);
        crack(m, 0, 0, 0, 1.0f + 1.4f * e, 1.1f, smooth(e * 2));
    }

    /** Vacuum Seal: three belts of air squeeze the one caught, a hollow bubble closes over the head and the air is sucked up out of it. */
    private static void seal(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 6), out = 1 - smooth((t - dur + 8) / 8), live = in * out, w = r / 1.3f; if (live < 0.03f) return;
        for (int k = 0; k < 3; k++) {
            float f = frac(t / 15f + k / 3f), q = w * (2.0f - 1.4f * ease(f)), y = 0.45f + 0.55f * k;
            donut(m, 0, y, 0, 0.16f * sin(k * 2.2f), 1, 0.16f * cos(k * 1.7f), q, 0.18f + 0.14f * f, live * smooth(f * 5) * (1 - smooth((f - 0.82f) / 0.18f)));
            donut(m, 0, y, 0, 0, 1, 0, 0.56f * w, 0.05f, 0.85f * live);
        }
        lens(m, 0, 1.95f, 0, (1.2f + 0.08f * sin(t * 1.9f)) * w * in, 0.14f, t, out);
        for (int i = 0, n = m.some(7, 4); i < n; i++) {                                      // the air going
            float a = i * TAU / n + t * 0.05f, f0 = frac(t * 0.06f + rnd(i, 1));
            for (int j = 0; j <= 8; j++) { float f = j / 8f, u = f0 * 0.55f + f * 0.5f, q = w * (0.35f + 1.05f * sin(PI * u * 0.75f) * (1 - u * 0.55f) + 1.3f * u * u); m.point(cos(a + u * 3.2f) * q, 1.9f + 3.5f * u, sin(a + u * 3.2f) * q, 0.34f * sin(PI * (0.05f + 0.9f * f)), alpha(blend(SLATE, WHITE, f), live * (0.35f + 0.65f * sin(PI * clamp(f0 + 0.05f))))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        donut(m, 0, 5.3f, 0, 0, 1, 0, 1.5f * w + 0.15f * sin(t * 0.8f), 0.2f, live);
        floorRing(m, 0, 0, 0, r * 1.25f * (1 - 0.3f * frac(t / 15f)), 0.4f, live);
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float f = frac(t * 0.045f + rnd(i, 3)), a = i * 2.4f + t * 0.09f, q = w * (1.5f - 1.0f * f); clod(m, i, cos(a) * q, 0.1f + 3.0f * f * f, sin(a) * q, 0.018f * live * sin(PI * f), t * 0.2f + i); }
    }

    /** Featherfall Gift: the air turns thick as down underfoot and spreads to the friends round you; white feathers come rocking down. */
    private static void featherfall(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 8), out = 1 - smooth((t - dur + 12) / 12), live = in * out; if (live < 0.02f) return;
        float e = ease(t / 20);
        floorRing(m, 0, 0, 0, r * e, 1.2f, out * (1 - 0.4f * e)); floorRing(m, 0, 0.03f, 0, r * 0.6f * ease((t - 5) / 18), 0.8f, out * 0.75f);
        for (int i = 0, n = m.some(11, 6); i < n; i++) { float a = i * TAU / n + t * 0.02f, q = 1.25f + 0.25f * (i % 2); dust2(m, cos(a) * q * in, 0.2f, sin(a) * q * in, 0.46f + 0.08f * sin(t * 0.2f + i), live, i, t); }
        donut(m, 0, 0.3f + 0.1f * sin(t * 0.2f), 0, 0, 1, 0, 1.0f * in, 0.2f, live);
        for (int i = 0, n = m.some(16, 7); i < n; i++) {
            float a = i * 2.39996f, q = 1.4f + (r * 0.58f) * (float) Math.sqrt(rnd(i, 1)), h0 = 2.4f + 2.6f * rnd(i, 2), y = h0 - t * 0.045f, sway = sin(t * 0.14f + i * 1.9f), x = cos(a) * q - sin(a) * 0.45f * sway, z = sin(a) * q + cos(a) * 0.45f * sway;
            if (y < 0.25f) y = 0.25f;
            PaintFigure.rest(); FEATHER.draw(m, x, y + 0.12f * sway * sway, z, 0.047f, i * 1.7f + t * 0.03f, 0.55f + 0.5f * sway, -99, 99, 0.1f, alpha(WHITE, clamp(live * 1.6f)));
        }
        for (int k = 0; k < 3; k++) { for (int j = 0; j <= 14; j++) { float f = j / 14f, a = k * TAU / 3 + t * 0.08f + f * 3.2f, q = 1.15f + 0.3f * f; m.point(cos(a) * q, 0.15f + 1.5f * f * in, sin(a) * q, 0.09f * sin(PI * (0.05f + 0.9f * f)), alpha(blend(DEEP, WHITE, f), 0.85f * live)); } m.ribbon(SOFT, false, 0, 0.5f); }
    }
    /** A heap of white down (air made visible, not dirt). */
    private static void dust2(MagicMesh m, float x, float y, float z, float r, float left, int seed, float t) { FlowSoft.puff(m, x, y, z, r, 0xFF9CBCD4, 0xFFFFFFFF, 0.8f * left, seed, t); }

    /** Updraft: the ground bursts and a pillar of air roars up round you, rings racing up it and blocks of earth riding it. */
    private static void updraft(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 5), out = 1 - smooth((t - dur + 9) / 9), high = 5.6f * ease(t / 9), live = in * out; if (live < 0.02f) return;
        for (int pass = 0; pass < 2; pass++) {
            float k = pass == 0 ? 1 : 0.86f; int c = pass == 0 ? SLATE : WHITE;
            m.ring(0, r * 0.68f * k * in, alpha(c, 0.6f * live)); m.ring(high * 0.2f, r * 0.46f * k * in, alpha(c, 0.22f * live)); m.ring(high * 0.6f, r * 0.45f * k * in, alpha(c, 0.18f * live)); m.ring(high, r * 0.6f * k * in, alpha(c, 0));
            m.turned(SOFT, false, 0, 0, 0, 0, 1, 0, 24, 0, 0, 0.5f, 0.5f, 0, RIM);
        }
        for (int k = 0; k < 5; k++) { float f = frac(t * 0.085f + k / 5f), y = high * f; donut(m, 0, y + 0.15f, 0, 0.1f * sin(k * 2.0f), 1, 0.1f * cos(k * 2.6f), r * (0.66f - 0.28f * sin(PI * clamp(f * 0.9f))), 0.14f * (1 - 0.6f * f), live * (1 - f * f)); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                                      // the streams that climb
            float a = i * TAU / n + t * 0.2f;
            for (int j = 0; j <= 12; j++) { float f = j / 12f, b = a + f * 2.4f, q = r * (0.5f - 0.14f * sin(PI * f)) * in; m.point(cos(b) * q, high * f, sin(b) * q, 0.17f * sin(PI * (0.05f + 0.9f * f)), alpha(blend(PALE, DEEP, frac(f * 2 - t * 0.12f + i * 0.3f)), live)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        float e = ease(t / 12);
        floorRing(m, 0, 0, 0, r * e, 0.6f, out * (1 - 0.35f * e));
        crack(m, 0, 0, 0, r * e, 0.3f, out);
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n + 0.3f, q = r * (0.5f + 0.65f * e); dust(m, cos(a) * q, 0.25f + 0.5f * e, sin(a) * q, 0.3f + 0.45f * e, (1 - smooth((t - 10) / 12)) * out, i, t); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float a = i * 2.39996f + t * 0.06f, up = t - 2.5f * rnd(i, 1), q = r * (0.35f + 0.32f * rnd(i, 2)) * (1 + 0.008f * t), y = up * (0.30f + 0.22f * rnd(i, 3)) - 0.006f * up * up; if (up <= 0 || y < 0) continue;
            clod(m, i, cos(a) * q, y + 0.2f, sin(a) * q, (0.026f + 0.02f * rnd(i, 4)) * out, t * 0.28f + i);
        }
    }

    /** Pressure Wall (turned so that +x is where you look): a bowed pane of dense air with a thick lip; arrows smack into it and spin away, and it shoves once. */
    private static void wall(MagicMesh m, float t, float dur, float w) {
        float in = ease(t / 5), out = 1 - smooth((t - dur + 8) / 8), live = in * out, high = 3.1f * in; if (live < 0.02f) return;
        int cols = m.some(16, 9), rows = m.some(9, 6);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= cols; i++) {
            float u = 2f * i / cols - 1, v = k / (float) rows, edge = Math.max(Math.abs(u), Math.abs(v * 1.12f - 0.12f)), band = 0.5f + 0.5f * sin(v * 17 - t * 0.9f + u * u * 2.5f);
            float a = 0.10f + 0.30f * band * band * band + 0.55f * smooth((edge - 0.72f) / 0.28f);
            m.node(bow(u, v), v * high * (1 - 0.12f * u * u * u * u), u * w, 0.5f, 0.5f, alpha(edge > 0.9f ? SLATE : blend(DEEP, WHITE, band * band), live * a));
        }
        m.net(SOFT, false, cols + 1);
        for (int e = 0; e < 3; e++) {                                                        // the lip and the two sides, round and thick
            int n = 12;
            for (int i = 0; i <= n; i++) { float f = i / (float) n, u = e == 0 ? 2 * f - 1 : e == 1 ? -1 : 1, v = e == 0 ? 1 : f, x = bow(u, v), y = v * high * (1 - 0.12f * u * u * u * u), th = (e == 0 ? 0.17f : 0.12f) * in; m.point(x, y, u * w, th, alpha(SLATE, live)); }
            m.ribbon(SOFT, false, 0, 0.5f);
            for (int i = 0; i <= n; i++) { float f = i / (float) n, u = e == 0 ? 2 * f - 1 : e == 1 ? -1 : 1, v = e == 0 ? 1 : f, x = bow(u, v), y = v * high * (1 - 0.12f * u * u * u * u); m.point(x - 0.05f, y, u * w, 0.07f * in, alpha(WHITE, live)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        float shove = clamp((t - 4) / 11);
        if (shove > 0 && shove < 1) for (int k = 0; k < 2; k++) { float vv = k == 0 ? 0.3f : 0.7f; for (int i = 0; i <= 12; i++) { float u = 2f * i / 12 - 1; m.point(bow(u, vv) + 2.4f * ease(shove) * (1 - 0.3f * u * u), vv * high, u * w * (1 + 0.15f * shove), 0.24f * (1 - shove) * sin(PI * (0.08f + 0.84f * i / 12f)), alpha(k == 0 ? WHITE : PALE, (1 - shove) * out)); } m.ribbon(SOFT, false, 0, 0.5f); }
        floorRing(m, 0.3f, 0, 0, w * 0.9f * ease(t / 9), 0.5f, 0.5f * (1 - smooth((t - 6) / 10)));
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float u = 2f * (i + 0.5f) / n - 1; dust(m, bow(u, 0) + 0.1f, 0.18f, u * w, 0.35f + 0.2f * sin(t * 0.3f + i), live, i, t); clod(m, i, bow(u, 0) + 0.4f + 0.3f * rnd(i, 1), 0.12f + 1.2f * sin(PI * clamp(t / 13)) * rnd(i, 2), u * w, 0.022f * out, t * 0.25f * (t < 13 ? 1 : 0) + i); }
        for (int i = 0; i < 4; i++) {                                                        // shots that meet it
            float hit = 6 + i * 3.2f, u = i == 0 ? -0.55f : i == 1 ? 0.4f : i == 2 ? -0.1f : 0.7f, v = i == 0 ? 0.55f : i == 1 ? 0.68f : i == 2 ? 0.38f : 0.5f, x = bow(u, v), y = v * 3.1f, z = u * w, age = t - hit;
            if (age < 0) arrow(m, x + 0.55f - age * 0.9f, y - age * 0.03f, z, -PI / 2, 0.05f, smooth((t + 2) / 3));
            else if (age < 9) {
                arrow(m, x + 0.5f + age * 0.17f, y + age * 0.24f - 0.022f * age * age, z + (u < 0 ? -1 : 1) * age * 0.13f, -PI / 2 + age * 0.5f, age * 0.9f, live * (1 - smooth((age - 5) / 4)));
                donut(m, x + 0.1f, y, z, 1, 0, 0, 0.18f + 0.85f * ease(age / 8), 0.09f * (1 - age / 10), (1 - age / 9) * out);
            }
        }
    }
    private static float bow(float u, float v) { return 0.7f * (1 - u * u) - 0.35f * v * v; }

    /** Pressure Rampart: a turning ring of hard air, merlon and gap, that beats outward twice a second. */
    private static void rampart(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 7), out = 1 - smooth((t - dur + 9) / 9), live = in * out; if (live < 0.02f) return;
        float beat = frac(t / 10f), kick = (1 - beat) * (1 - beat) * (t > 2 ? 1 : 0), R = r * (0.6f + 0.4f * in) + 0.16f * kick;
        for (int i = 0; i < 10; i++) {
            float a = i * TAU / 10 + t * 0.045f, tall = (i % 2 == 0 ? 2.05f : 1.3f) * in * (1 + 0.1f * kick);
            for (int k = 0; k < 5; k++) for (int j = 0; j <= 4; j++) {
                float u = j / 4f - 0.5f, b = a + u * 0.44f, v = k == 0 ? 0 : k == 1 ? 0.45f : k == 2 ? 0.86f : k == 3 ? 0.95f : 1.04f, q = R + 0.22f * v * v + 0.04f * cos(u * PI) * 3, y = v * tall * (k >= 3 ? 1 - 0.14f * u * u * 4 : 1);
                boolean side = j == 0 || j == 4;
                int c = k == 4 ? alpha(SLATE, live) : k == 3 ? alpha(WHITE, 0.95f * live) : side ? alpha(SLATE, 0.85f * live) : alpha(k == 0 ? DEEP : MID, live * (k == 0 ? 0.62f : k == 1 ? 0.26f : 0.42f));
                m.node(cos(b) * q, y, sin(b) * q, 0.5f, 0.5f, c);
            }
            m.net(SOFT, false, 5);
        }
        donut(m, 0, 0.18f, 0, 0, 1, 0, R, 0.2f * in, live);
        donut(m, 0, 0.6f * in, 0, 0, 1, 0, R * 1.02f, 0.085f, 0.85f * live);
        if (t > 1) floorRing(m, 0, 0, 0, R * (0.85f + 0.45f * ease(beat)), 0.9f, live * (1 - beat));
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = -t * 0.03f + i * TAU / n, q = R + 0.3f + 0.5f * beat; dust(m, cos(a) * q, 0.2f, sin(a) * q, 0.24f + 0.26f * beat, live * (1 - beat), i, t); }
        for (int k = 0; k < 4; k++) { for (int j = 0; j <= 12; j++) { float f = j / 12f, a = k * TAU / 4 + t * 0.16f + f * 1.1f; m.point(cos(a) * R, 0.6f + 0.35f * sin(a * 2 + k), sin(a) * R, 0.1f * f * sin(PI * (0.05f + 0.9f * f)) + 0.01f, alpha(WHITE, f * live)); } m.ribbon(SOFT, false, 0, 0.5f); }
    }

    // ------------------------------------------------------------------ hits
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> pop(m, t, dur, p);
            case 1 -> cut(m, t, dur, p);
            case 4 -> forge(m, t, dur, p);
            case 6 -> quake(m, t, dur, p);
            case 9 -> prick(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Air Bullet's hit: the ball opens; wedges of air stab out all round, two rings cross, the floor is swept. */
    private static void pop(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), o = ease(t / 8), out = 1 - smooth((e - 0.35f) / 0.65f), R = 2.4f * p;
        lens(m, 0, 0, 0, R * (0.25f + 0.72f * o), 0.09f * (1 - e), t, out * out);
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float u = 1 - 2 * (i + 0.5f) / n, a = i * 2.39996f, s = (float) Math.sqrt(1 - u * u), dx = cos(a) * s, dy = Math.abs(u) * 0.9f + u * 0.1f, dz = sin(a) * s, d = R * (0.3f + 0.75f * o), l = R * (0.75f + 0.45f * rnd(i, 1)) * (1 - e * e);
            spike(m, dx * d, dy * d, dz * d, dx * l, dy * l, dz * l, 0.2f * p * (1 - e), 1 - smooth((e - 0.3f) / 0.4f));
        }
        donut(m, 0, 0, 0, 1, 0, 0, R * (0.35f + 0.9f * ease(t / 11)), 0.24f * p * (1 - e), out);
        donut(m, 0, 0, 0, 0.25f, 1, 0.1f, R * (0.3f + 1.0f * o), 0.17f * p * (1 - e), out);
        floorRing(m, 0, -1, 0, R * 1.25f * ease(t / 12), 0.9f * p, out);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n + 0.4f, q = R * (0.4f + 0.75f * o); dust(m, cos(a) * q, -0.75f, sin(a) * q, p * (0.3f + 0.35f * e), 1 - e, i, t); clod(m, i, cos(a) * q * 0.9f, -0.9f + 2.2f * p * sin(PI * clamp(e * 1.15f)) * (0.4f + rnd(i, 2)), sin(a) * q * 0.9f, 0.036f * p * (1 - e * e * e), t * 0.35f + i); }
        m.light(0, 0, 0, 1.3f * p, PALE, clamp(1 - t / 4));
    }

    /** Where the Air Blade ends: two crossed crescents snap apart and the pressed air sighs out. */
    private static void cut(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), o = ease(t / 6), out = 1 - e * e;
        m.facing(0, 0, 0, G);
        float up = 0.9f * o;
        for (int k = -1; k <= 1; k += 2) {
            float fx = 0.71f * G[3], fy = 0.71f * k, fz = 0.71f * G[5], sx = -0.71f * k * G[3], sy = 0.71f, sz = -0.71f * k * G[5];
            float go = 1.0f * o * p;
            crescent(m, fx * go, fy * go + up, fz * go, fx, fy, fz, sx, sy, sz, 2.2f * p * (0.6f + 0.4f * o), 1.2f * p, 1.4f * p, 0.7f * p, out);
            for (int j = 0; j <= 12; j++) { float f = j / 12f, u = (2 * f - 1) * 3.2f * p * ease(t / 4);                // the cut it leaves: a long slash of each diagonal
                m.point(G[3] * u * 0.71f, k * u * 0.71f + up, G[5] * u * 0.71f, 0.38f * p * sin(PI * (0.04f + 0.92f * f)) * (1 - e), alpha(k < 0 ? WHITE : PALE, out)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        lens(m, 0, up, 0, 1.7f * p * o, 0.08f, t, 1 - smooth(e * 1.4f));
        donut(m, 0, 0, 0, 0, 1, 0, 0.5f * p + 1.7f * p * ease(e), 0.12f * p * (1 - e), 1 - e);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, q = p * (0.6f + 1.3f * o); dust(m, cos(a) * q, -0.7f, sin(a) * q, p * (0.22f + 0.25f * e), 1 - e, i, t); }
    }

    /** Air Cushion Armour going on: panes of hard air fly in and lock round the body one after another, then one breath goes over them. */
    private static void forge(MagicMesh m, float t, float dur, float p) {
        float out = 1 - smooth((t - dur + 6) / 6);
        for (int i = 0; i < 16; i++) {
            int tier = i < 6 ? 0 : i < 11 ? 1 : 2, at = tier == 0 ? i : tier == 1 ? i - 6 : i - 11, of = tier == 0 ? 6 : 5;
            float lock = 2 + i * 0.75f, e = ease((t - lock + 5) / 5); if (e <= 0) continue;
            float a = at * TAU / of + tier * 0.55f + (1 - e) * 1.8f, q = (tier == 0 ? 0.64f : tier == 1 ? 0.56f : 0.48f) + 2.0f * (1 - e), y = tier == 0 ? 0.3f : tier == 1 ? -0.17f : -0.66f;
            float flash = clamp(1 - Math.abs(t - lock - 0.8f) / 2);
            pane(m, cos(a) * q, y - (1 - e) * 0.3f, sin(a) * q, cos(a), 0, sin(a), (tier == 0 ? 0.36f : 0.3f) * (1 + 0.25f * flash), out * smooth(e * 2));
            if (flash > 0.05f) m.sprite(SOFT, true, cos(a) * q, y, sin(a) * q, 0.24f * flash, 0, alpha(WHITE, flash * out));
        }
        float b = clamp((t - 13) / 10);
        if (b > 0) { donut(m, 0, -0.95f + 2.3f * ease(b), 0, 0, 1, 0, 0.85f + 0.25f * sin(PI * b), 0.13f * (1 - b * 0.5f), (1 - b) * 1.6f); floorRing(m, 0, -1, 0, 0.5f + 2.0f * ease(b), 0.7f, 1 - b); }
        float s = clamp(t / 12);
        for (int k = 0; k < 3; k++) { for (int j = 0; j <= 12; j++) { float f = j / 12f, a = k * TAU / 3 + t * 0.35f + f * 2.8f, q = 0.75f + 1.3f * (1 - s); m.point(cos(a) * q, -1 + 2.2f * f * s, sin(a) * q, 0.09f * sin(PI * (0.05f + 0.9f * f)), alpha(blend(DEEP, WHITE, f), (1 - smooth((t - 14) / 8)))); } m.ribbon(SOFT, false, 0, 0.5f); }
    }

    /** Pressure Burst: all of it lets go at once: a shell to the edge of the reach, two rings over the floor, a wall of dust, blocks of the ground in the air. */
    private static void quake(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), o = ease(t / 9), out = 1 - smooth((e - 0.3f) / 0.7f), R = 2.5f * p, floor = -1.2f;
        m.light(0, 0, 0, 1.6f * p, PALE, clamp(1 - t / 4));
        lens(m, 0, 0, 0, R * (0.3f + 0.68f * o), 0.05f * (1 - e), t, out);
        dome(m, 0, floor, 0, 0, 1, 0, R * (0.35f + 0.75f * ease(t / 12)), R * 0.72f * o, out);
        floorRing(m, 0, floor, 0, R * 1.1f * ease(t / 11), 1.5f, out); floorRing(m, 0, floor + 0.03f, 0, R * 0.7f * ease((t - 3) / 12), 0.9f, out);
        crack(m, 0, floor, 0, R * 0.62f * o, 0.8f, 1 - smooth((e - 0.6f) / 0.4f));
        donut(m, 0, 0, 0, 0, 1, 0, R * (0.3f + 0.9f * o), 0.26f * (1 - e), out);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 0.2f, d = R * (0.2f + 0.55f * o), l = R * 0.6f * (1 - e); spike(m, cos(a) * d, 0.1f * sin(i * 2.0f), sin(a) * d, cos(a) * l, 0.14f * sin(i * 2.0f), sin(a) * l, 0.22f * (1 - e), 1 - smooth((e - 0.2f) / 0.35f)); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * TAU / n, q = R * (0.35f + 0.72f * ease(t / 13)); dust(m, cos(a) * q, floor + 0.3f + 0.8f * e, sin(a) * q, 0.4f + 0.55f * e, 1 - smooth((e - 0.45f) / 0.55f), i, t); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.39996f, q = R * (0.25f + 0.9f * e * (0.5f + rnd(i, 1))), h = (1.5f + 2.8f * rnd(i, 2)) * sin(PI * clamp(e * 1.1f)); clod(m, i, cos(a) * q, floor + 0.2f + h, sin(a) * q, (0.04f + 0.03f * rnd(i, 3)) * (1 - smooth((e - 0.8f) / 0.2f)), t * 0.3f + i); }
    }

    /** An air needle's hit: a pinned star of glass spikes and one small ring. */
    private static void prick(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), o = ease(t / 4), out = 1 - smooth((e - 0.4f) / 0.6f), R = 2.3f * p;
        for (int i = 0; i < 6; i++) {
            float u = i < 3 ? 0.6f : -0.25f, a = i * 2.1f + 0.4f, s = (float) Math.sqrt(1 - u * u), dx = cos(a) * s, dy = u, dz = sin(a) * s;
            spike(m, dx * R * 0.12f, 0.6f + dy * R * 0.12f, dz * R * 0.12f, dx * R * (0.5f + 0.7f * o), dy * R * (0.5f + 0.7f * o), dz * R * (0.5f + 0.7f * o), 0.52f * (1 - 0.6f * e), out);
        }
        donut(m, 0, 0.6f, 0, 1, 0, 0, R * (0.3f + 0.8f * o), 0.34f * (1 - e), out);
        m.light(0, 0, 0, 1.1f * p, PALE, clamp(1 - t / 4));
        floorRing(m, 0, -1, 0, 0.3f + R * ease(e * 1.6f), 0.5f, out);
        lens(m, 0, 0.6f, 0, R * 0.6f * o, 0.1f, t, 1 - smooth(e * 1.6f));
    }
}
