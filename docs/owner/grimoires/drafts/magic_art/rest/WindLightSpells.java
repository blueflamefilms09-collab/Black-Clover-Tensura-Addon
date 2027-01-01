package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The later pages of Wind Magic (pale green-white wind with a dark teal body) and of Light and Moonlight Magic (golden-white solid light, dawn colours, blue moonlight).
 * Casts look along +x from the hand (ground 1.5 below), areas lie on y 0 round the middle, hits are round the middle of a body.
 */
final class WindLightSpells extends MagicArt {
    private static final String[] PAGES = {"gust_lane", "slicing_wind_emperor_gale", "slicing_wind_emperor_mountain_retreat", "slicing_wind_emperor_whirlwind", "killing_kakara_blade",
            "piercing_tornado_needle", "cutting_breeze", "thiefs_wind_cloud", "wind_veil", "photon_lance", "radiant_flare", "radiant_ward", "dawn_beam", "protecting_light", "karna_moon_trap"};
    private static final float PI = (float) Math.PI, TAU = PI * 2;
    private static final int EDGE = 0xFFF6FFF9, PALE = 0xFFC4F6DC, MINT = 0xFF74E2AE, GREEN = 0xFF2FB07E, DEEP = 0xFF146650, DARK = 0xFF0A3C32;
    private static final int GOLD = 0xFFFFB81C, AMBER = 0xFFE08808, LEMON = 0xFFFFE458, WARM = 0xFFFFF3A0, WHITE = 0xFFFFFFFF, GLOW = 0xFFFFD040, ROSE = 0xFFFF6E8C, DUSK = 0xFF9A3A78, ORANGE = 0xFFFF9438;
    private static final int MDARK = 0xFF34449E, MTINT = 0xFF8FA6FF, MPALE = 0xFFF2F6FF, NIGHT = 0xFF121A48;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure GALE = new PaintFigure("rest_gale", KIT), CLOUD = new PaintFigure("rest_cloud", KIT), ARROW = new PaintFigure("rest_arrow", KIT), HEART = new PaintFigure("rest_heart", KIT),
            DWELLER = new PaintFigure("rest_dweller", KIT), SHIELD = new PaintFigure("rest_shield", KIT);
    /** The points of the next band: place, half width, how much is left. */
    private static final float[] SX = new float[48], SY = new float[48], SZ = new float[48], SW = new float[48], SA = new float[48];
    private static final float[] G = new float[10];

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> lane(m, t, dur, len, p);
            case 1 -> plunge(m, t, dur, len, p);
            case 2 -> breaker(m, t, dur, len, p);
            case 3 -> swing(m, t, dur, len, p);
            case 4 -> kakara(m, t, dur, len, p);
            case 5 -> needle(m, t, dur, len, p);
            case 6 -> breeze(m, t, dur, len, p);
            case 7 -> cloud(m, t, dur, len, p);
            case 9 -> photon(m, t, dur, len, p);
            case 12 -> dawn(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 8 -> veil(m, t, dur, r);
            case 10 -> flare(m, t, dur, r);
            case 11 -> ward(m, t, dur, r);
            case 13 -> protect(m, t, dur, r);
            case 14 -> trapArmed(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 9 -> photonHit(m, t, dur, p);
            case 13 -> shields(m, t, dur, p);
            case 14 -> trapShut(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ================================================================ shared pieces
    private static float env(float t, float in, float dur, float out) { return smooth(t / in) * (1 - smooth((t - dur + out) / out)); }
    private static float back(float x) { x = clamp(x) - 1; return 1 + x * x * (2.7f * x + 1.7f); }

    private static void set(int i, float x, float y, float z, float w, float a) { SX[i] = x; SY[i] = y; SZ[i] = z; SW[i] = w; SA[i] = a; }

    /**
     * A band of wind or light through the first n points: a clear edge, a body, a lit edge. {@code mode} 0 its width stands upright,
     * 1 turned to the eye, 2 flat on the ground away from the middle, 3 flat across the way ahead.
     */
    private static void strip(MagicMesh m, int n, int mode, int dark, int body, int lit, float left) {
        if (left < 0.03f) return;
        for (int i = 0; i < n; i++) {
            float wx = 0, wy = 1, wz = 0;
            if (mode == 1) {
                int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = SX[b] - SX[a], dy = SY[b] - SY[a], dz = SZ[b] - SZ[a];
                m.facing(SX[i], SY[i], SZ[i], G);
                wx = dy * G[2] - dz * G[1]; wy = dz * G[0] - dx * G[2]; wz = dx * G[1] - dy * G[0];
                float l = Math.max(1e-5f, len(wx, wy, wz)); wx /= l; wy /= l; wz /= l;
            } else if (mode == 2) { float l = Math.max(1e-4f, len(SX[i], 0, SZ[i])); wx = SX[i] / l; wy = 0; wz = SZ[i] / l; }
            else if (mode == 3) { wy = 0; wz = 1; }
            float w = SW[i], a = left * SA[i];
            m.node(SX[i] - wx * w, SY[i] - wy * w, SZ[i] - wz * w, .5f, .5f, alpha(dark, a * 0.05f));
            m.node(SX[i] - wx * w * 0.2f, SY[i] - wy * w * 0.2f, SZ[i] - wz * w * 0.2f, .5f, .5f, alpha(dark, a * 0.9f));
            m.node(SX[i] + wx * w * 0.55f, SY[i] + wy * w * 0.55f, SZ[i] + wz * w * 0.55f, .5f, .5f, alpha(body, a));
            m.node(SX[i] + wx * w, SY[i] + wy * w, SZ[i] + wz * w, .5f, .5f, alpha(lit, a));
        }
        m.net(SOFT, false, 4);
    }

    /** A thin bright thread through the same points. */
    private static void thread(MagicMesh m, int n, float lift, float half, int argb, float left) {
        for (int i = 0; i < n; i++) m.point(SX[i], SY[i] + SW[i] * lift, SZ[i], half * SA[i], alpha(argb, left * SA[i]));
        m.ribbon(RIBBON, true, 1, 0.1f);
    }

    /**
     * A curved sword cut: its middle at c, running along a, bowed towards s, {@code wide} at the middle and sharp at both ends.
     * The white edge leads on the bowed side.
     */
    private static void slash(MagicMesh m, float cx, float cy, float cz, float ax, float ay, float az, float sx, float sy, float sz, float length, float bow, float wide, float left, int edge, int pale, int body, int deep) {
        if (left < 0.03f || length < 0.05f) return;
        int n = m.some(10, 6);
        for (int i = 0; i <= n; i++) {
            float u = i / (float) n - 0.5f, b = bow * (1 - 4 * u * u), w = wide * (float) Math.pow(Math.max(0, cos(u * PI)), 0.8f);
            for (int k = 0; k < 4; k++) {
                float q = b + w * (k == 0 ? 0.5f : k == 1 ? 0.28f : k == 2 ? -0.1f : -0.5f);
                m.node(cx + ax * u * length + sx * q, cy + ay * u * length + sy * q, cz + az * u * length + sz * q, .5f, .5f, alpha(k == 0 ? edge : k == 1 ? pale : k == 2 ? body : deep, left * (k == 3 ? 0.65f : 1)));
            }
        }
        m.net(SOFT, false, 4);
    }

    /** A six-cornered frame of light across the direction n (the hexagon of a lens flash). */
    private static void hex(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float bar, float turn, int body, int lit, float left) {
        if (left < 0.04f || r < 0.05f) return;
        float l = 1 / Math.max(1e-5f, len(nx, ny, nz)); nx *= l; ny *= l; nz *= l;
        float ux = nz, uy = 0, uz = -nx; if (Math.abs(ny) > 0.95f) { ux = 1; uz = 0; uy = -nx / ny; }
        l = 1 / len(ux, uy, uz); ux *= l; uy *= l; uz *= l;
        float vx = ny * uz - nz * uy, vy = nz * ux - nx * uz, vz = nx * uy - ny * ux;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 6; i++) {
                float a = turn + TAU * (i % 6) / 6, c = cos(a), s = sin(a), dx = ux * c + vx * s, dy = uy * c + vy * s, dz = uz * c + vz * s;
                for (int k = 0; k < 3; k++) {
                    float q = r + (k - 1) * bar * (pass == 0 ? 2.2f : 0.9f);
                    m.node(x + dx * q, y + dy * q, z + dz * q, .5f, .5f, alpha(k == 1 ? (pass == 0 ? body : lit) : body, left * (k == 1 ? (pass == 0 ? 0.85f : 1) : 0)));
                }
            }
            m.net(SOFT, pass == 1, 3);
        }
    }

    /** A flat ring on the ground with a soft edge. */
    private static void disc(MagicMesh m, float x, float y, float z, float in, float out, int inner, int rim, float left) {
        if (left < 0.03f || out < 0.05f) return;
        m.ring(0, Math.max(0.01f, in), alpha(inner, 0)); m.ring(0, mix(in, out, 0.8f), alpha(inner, left)); m.ring(0, out, alpha(rim, left)); m.ring(0, out * 1.04f, alpha(rim, 0));
        m.turned(SOFT, false, x, y, z, 0, 1, 0, 30, 0, 0, 0.5f, 0.5f, 0, EVEN);
    }

    /** A cube of torn-up ground, tumbling. */
    private static void clod(MagicMesh m, float x, float y, float z, float s, float a, int dark, int light, float left) {
        if (s < 0.02f) return;
        float c = cos(a) * s, d = sin(a) * s, e = cos(a * 0.6f), f = sin(a * 0.6f);
        box(m, x, y, z, c, d * e, d * f, -d, c * e, c * f, 0, -s * f, s * e, dark, light, left);
    }

    /** A star of glint: two crossed sparks and a white heart. */
    private static void glint(MagicMesh m, float x, float y, float z, float r, float turn, int col, float left) {
        if (left < 0.04f || r < 0.03f) return;
        m.sprite(SOFT, true, x, y, z, r * 0.7f, 0, alpha(col, 0.8f * left)); m.sprite(SPARK, true, x, y, z, r, turn, alpha(WHITE, left)); m.sprite(SPARK, true, x, y, z, r * 0.6f, turn + 0.78f, alpha(col, left));
    }

    // ================================================================ Gust Lane: a corridor of gale, two walls, arrows on the ground that point the way, arches over it
    private static void lane(MagicMesh m, float t, float dur, float len, float p) {
        float left = env(t, 1.5f, dur, 8), head = Math.min(len, 1.6f + 2.2f * t), W = 1.5f * p, ground = -0.95f;
        if (head < 2) return;
        for (int s = -1; s <= 1; s += 2) {
            for (int k = 0; k < 3; k++) {      // the walls: three streams one over another that race down the lane and curl out at its mouth
                int n = m.some(22, 12);
                for (int i = 0; i < n; i++) {
                    float f = i / (n - 1f), x = 1.5f + (head - 1.5f) * f, curl = smooth((f - 0.82f) / 0.18f), wave = sin(x * 1.5f - t * 1.3f + k * 2.1f);
                    set(i, x - curl * curl * 0.5f, ground + 0.3f + 0.72f * k + 0.1f * wave + curl * 0.45f, s * (W + 0.14f * wave + curl * curl * 1.0f), (0.33f - 0.05f * k) * p * (0.55f + 0.45f * sin(PI * clamp(f * 0.9f + 0.06f))), smooth(f * 5) * (0.72f + 0.28f * sin(x * 1.1f - t * 1.7f + k * 2)));
                }
                strip(m, n, 0, DARK, k == 1 ? MINT : GREEN, k == 1 ? EDGE : PALE, left);
                if (k != 1) thread(m, n, 0.9f, 0.05f, EDGE, left * 0.9f);
            }
            int n = m.some(16, 8);      // its footing, a dark line on the ground
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = 1.4f + (head - 1.4f) * f; set(i, x, ground, s * (W + 0.05f), 0.16f, smooth(f * 4) * (1 - 0.5f * f)); }
            strip(m, n, 3, DARK, DEEP, MINT, left);
        }
        for (int i = 0; i < 4; i++) {      // the way: great pointers on the ground that run forward
            float f = frac(i / 4f + t * 0.075f), x = 1.4f + (len - 2.2f) * f;
            if (x + 0.9f > head) continue;
            float a = left * sin(PI * clamp(f * 0.9f + 0.05f));
            for (int s = -1; s <= 1; s += 2) {
                m.node(x, ground + 0.03f, s * W * 0.72f, .5f, .5f, alpha(MINT, a * 0.3f)); m.node(x + 0.95f, ground + 0.03f, 0, .5f, .5f, alpha(EDGE, a));
                m.node(x - 0.55f, ground + 0.03f, s * W * 0.72f, .5f, .5f, alpha(GREEN, a * 0.2f)); m.node(x + 0.3f, ground + 0.03f, 0, .5f, .5f, alpha(MINT, a));
                m.net(SOFT, false, 2);
            }
        }
        for (int i = 0; i < 3; i++) {      // the arches of the corridor, carried along it
            float f = frac(i / 3f + t * 0.06f), x = 2.4f + (len - 2.4f) * f;
            if (x > head) continue;
            int n = m.some(18, 10);
            for (int j = 0; j < n; j++) { float g = j / (n - 1f), a = PI * g; set(j, x - 0.5f * sin(a), ground + 0.1f + 3.4f * p * sin(a), W * 1.15f * cos(a), 0.26f * p * sin(PI * clamp(0.1f + 0.8f * g)), smooth(g * 6) * smooth((1 - g) * 6)); }
            strip(m, n, 1, DEEP, MINT, EDGE, left * sin(PI * clamp(f * 0.85f + 0.08f)));
        }
        for (int i = 0; i < 4; i++) {      // arrows caught in it snap in two and are carried off
            float f = frac(t * 0.045f + i * 0.27f), x = 2.2f + (len - 2.4f) * f, z = (rnd(i, 1) - 0.5f) * W * 1.3f, y = -0.1f + 0.8f * rnd(i, 2), split = 0.12f + smooth(f * 2) * 0.55f, a = t * 0.7f + i * 2;
            if (x > head) continue;
            for (int h = 0; h < 2; h++) {
                PaintFigure.rest(); PaintFigure.bend(h, a * (h == 0 ? 1 : -1.3f), 1.2f + 0.6f * sin(a), 0.4f * a);
                ARROW.part(m, h, x + (h == 0 ? split : -split), y + (h == 0 ? 0.3f : -0.2f) * split, z + (h == 0 ? 0.3f : -0.3f) * split, 0.058f * p * smooth(f * 8) * (1 - smooth((t - dur + 6) / 6)));
            }
        }
        for (int i = 0, n = m.some(22, 10); i < n; i++) { float f = frac(t * 0.13f + rnd(i, 3)), x = 1.6f + (head - 1.6f) * f, z = (rnd(i, 4) - 0.5f) * 2 * W, y = ground + 2.1f * rnd(i, 5); m.streak(RIBBON, true, x - 1.6f * f, y, z, 1.6f * f, 0, 0, 0.055f, alpha(MINT, 0), alpha(EDGE, left * sin(PI * f))); }
        m.wave(2.2f, -0.1f, 0, 1, 0, 0, 2.2f * p, clamp(t / 7), EDGE);
        m.wave(head - 0.3f, -0.1f, 0, 1, 0, 0, 2.0f * p, clamp((t - 4) / 9), PALE);
    }

    // ================================================================ Gale: a plunge behind a sword of wind, a great pointed shock of air round it
    private static void plunge(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 5), head = mix(2.4f, len, go), left = env(t, 1, dur, 7), tail = Math.max(1.3f, head - 4.8f - 0.1f * t), y = -0.25f, spin = t * 1.1f;
        // the rings of air it breaks through, left standing on its way
        for (int i = 0; i < 4; i++) {
            float x = 1.8f + (len - 2.4f) * i / 3.6f, born = 5 * (1 - (float) Math.cbrt(1 - clamp((x - 2.4f) / Math.max(1, len - 2.4f)))), o = clamp((t - born) / 11);
            if (t < born || o >= 1) continue;
            float R = (1.0f + 1.5f * ease(o)) * p; int n = m.some(24, 12);
            for (int j = 0; j < n; j++) { float a = TAU * j / (n - 1); set(j, x - 0.25f * o, y + sin(a) * R, cos(a) * R, 0.26f * p * (1 - 0.6f * o), 1); }
            strip(m, n, 1, DARK, i % 2 == 0 ? MINT : GREEN, EDGE, left * (1 - o * o));
        }
        // the point of air: a sheath that opens backward from the tip, and four streams wound round it
        for (int layer = 0; layer < 2; layer++) {
            float R = (layer == 0 ? 1.45f : 0.85f) * p, tip = head + (layer == 0 ? 1.6f : 0.9f), foot = layer == 0 ? tail : mix(tail, head, 0.35f);
            for (int i = 0; i <= 8; i++) { float f = i / 8f; m.ring((tip - foot) * f, Math.max(0.02f, R * (float) Math.pow(1 - f, 0.62f) * (0.85f + 0.15f * smooth(f * 4))), alpha(blend(layer == 0 ? GREEN : MINT, EDGE, f * f), left * smooth(f * 3) * (layer == 0 ? 0.42f : 0.3f))); }
            m.turned(SOFT, false, foot, y, 0, 1, 0, 0, 24, 0, 0, 0.5f, 0.5f, 0, RIM);
        }
        for (int b = 0; b < 4; b++) {
            int n = m.some(18, 10);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(head + 1.5f, tail - 0.4f, f), R = 1.55f * p * (float) Math.pow(f, 0.62f), a = b * PI / 2 + f * 3.6f + spin; set(i, x, y + sin(a) * R, cos(a) * R, 0.24f * p * sin(PI * clamp(f * 0.85f + 0.08f)), smooth((1 - f) * 3)); }
            strip(m, n, 1, DEEP, b % 2 == 0 ? PALE : MINT, EDGE, left);
        }
        // the sword of wind it is all behind: a stick for a grip, a great blade
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0.75f + 0.5f * (1 - go));
        GALE.draw(m, Math.max(2.2f, head - 2.4f), y, 0, 0.108f * p * ease(0.5f + t / 3), PI / 2, 0, -99, 99, 0.1f, alpha(WHITE, left));
        m.halo(head + 1.0f, y, 0, 0.5f, 1.4f * p, alpha(MINT, 0.4f * left));
        // the launch: two great sheets of wind thrown off to the sides
        if (t < 10) for (int s = -1; s <= 1; s += 2) slash(m, 2.4f + t * 0.16f, -0.1f, s * (1.5f + 0.16f * t) * p, -0.75f, 0.45f * s * s, s * 0.45f, 0.4f, 0.2f, s, 4.0f * p * ease((t + 1) / 3), 0.8f, 0.7f * p, 1 - smooth((t - 4) / 6), EDGE, PALE, MINT, DEEP);
        // the mass of wind that goes on into what it strikes
        float hit = t - 4;
        if (hit > 0) {
            float o = ease(hit / 7), e = left * (1 - smooth((hit - 4) / 9));
            for (int i = 0, n = m.some(9, 6); i < n; i++) {
                float a = i * TAU / n + 0.3f, c = cos(a), s = sin(a), q = 0.5f + 2.0f * o * p;
                slash(m, len + 0.3f + 1.6f * o, y + s * q, c * q, 0, c, -s, 1, s * 0.5f, c * 0.5f, 1.6f * p, 0.55f, 0.4f * p * (1 - 0.6f * o), e, EDGE, PALE, MINT, GREEN);
            }
            m.wave(len + 0.4f, y, 0, 1, 0, 0, 3.0f * p, clamp(hit / 10), EDGE);
        }
        // the furrow it ploughs
        for (int i = 0, n = m.some(18, 8); i < n; i++) {
            float at = rnd(i, 7), x = mix(2.2f, len, at), born = 5 * (1 - (float) Math.cbrt(1 - at)), a = t - born, f = a / 12;
            if (a < 0 || f >= 1) continue;
            float z = (i % 2 == 0 ? 1 : -1) * (0.5f + 1.1f * rnd(i, 8) + 0.5f * f);
            if (i % 3 == 0) m.sprite(SMOKE, false, x, -1.25f + 0.4f * f, z, 0.35f + 0.5f * f, i, alpha(0xFFDCEFE2, 0.6f * (1 - f) * left));
            else clod(m, x, -1.3f + 2.2f * f * (1 - f) * (0.7f + rnd(i, 9)), z, 0.11f * (1 - 0.5f * f), a * 0.5f + i, i % 3 == 1 ? 0xFF4A2F1A : 0xFF2F5A22, i % 3 == 1 ? 0xFFA87A4C : 0xFF7CC04A, left * (1 - f * f));
        }
    }

    // ================================================================ Mountain Retreat: one rolling breaker of wind, taller than a man, that throws all before it
    private static final float[] WQ = {-1.7f, -0.95f, -0.3f, 0.35f, 0.85f, 1.05f, 0.85f}, WH = {0f, 0.34f, 0.72f, 1.0f, 0.97f, 0.74f, 0.55f};
    private static void breaker(MagicMesh m, float t, float dur, float len, float p) {
        float left = env(t, 1.5f, dur, 8), ground = -1.45f, arc = 1.08f;
        for (int w = 1; w >= 0; w--) {
            float u = t - w * 4.5f, go = ease(u / 11), R = 1.5f + (len - 1.6f - w * 1.1f) * go, H = (w == 0 ? 2.9f : 1.8f) * p * smooth(0.25f + u / 6) * (1 - 0.55f * smooth((u - 11) / 8));
            if (u < 0) continue;
            float e = left * (1 - smooth((u - 13) / 7));
            int n = m.some(w == 0 ? 26 : 18, 12);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = arc * (2 * f - 1), taper = (float) Math.pow(Math.max(0, sin(PI * clamp(0.04f + 0.92f * f))), 0.45f), ragged = 1 + 0.13f * sin(f * 23 - t * 0.9f + w) + 0.08f * sin(f * 41 + t);
                for (int j = 0; j < WQ.length; j++) {
                    float q = Math.max(0.6f, R + WQ[j] * p * (0.55f + 0.45f * go)), y = ground + WH[j] * H * taper * (j > 2 ? ragged : 1);
                    int c = j == 0 ? alpha(DARK, 0.25f) : j == 1 ? DARK : j == 2 ? DEEP : j == 3 ? GREEN : j == 4 ? MINT : j == 5 ? EDGE : alpha(PALE, 0.55f);
                    m.node(cos(a) * q, y, sin(a) * q, .5f, .5f, alpha(c, e * (j == 1 || j == 2 ? 0.66f : j == 3 || j == 4 ? 0.74f : 1) * smooth(f * 6) * smooth((1 - f) * 6)));
                }
            }
            m.net(SOFT, false, WQ.length);
            for (int i = 0; i <= n; i++) {      // the white lip
                float f = i / (float) n, a = arc * (2 * f - 1), taper = (float) Math.pow(Math.max(0, sin(PI * clamp(0.04f + 0.92f * f))), 0.45f), q = R + WQ[5] * p * (0.55f + 0.45f * go);
                m.point(cos(a) * q, ground + WH[5] * H * taper * (1 + 0.13f * sin(f * 23 - t * 0.9f + w) + 0.08f * sin(f * 41 + t)) + 0.04f, sin(a) * q, 0.09f * p * taper, alpha(WHITE, e));
            }
            m.ribbon(RIBBON, true, 2, -t * 0.1f);
        }
        float go = ease(t / 11), R = 1.5f + (len - 1.6f) * go, H0 = 2.9f * p * smooth(0.25f + t / 6) * (1 - 0.55f * smooth((t - 11) / 8)), e0 = left * (1 - smooth((t - 13) / 7));
        for (int i = 0, n = m.some(18, 10); i < n; i++) {      // streaks that run up its back to the lip
            float f = (i + 0.5f) / n, a = arc * (2 * f - 1), taper = (float) Math.pow(Math.max(0, sin(PI * clamp(0.04f + 0.92f * f))), 0.45f), c = cos(a), sn = sin(a), run = frac(t * 0.09f + rnd(i, 9));
            for (int j = 0; j < 6; j++) { float g = clamp(run * 0.7f + j * 0.1f), at = 1 + 3.99f * g; int k = (int) at; float u = at - k, q = Math.max(0.6f, R + mix(WQ[k], WQ[k + 1], u) * p * (0.55f + 0.45f * go)) - 0.06f; m.point(c * q, ground + mix(WH[k], WH[k + 1], u) * H0 * taper + 0.07f, sn * q, 0.075f * p * sin(PI * (j + 0.5f) / 6), alpha(i % 3 == 0 ? WHITE : PALE, e0 * sin(PI * (j + 0.5f) / 6))); }
            m.ribbon(RIBBON, true, 1, 0.1f);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {      // curls of wind thrown off the crest
            float a = arc * 0.92f * (2 * (i + 0.5f) / n - 1), f = frac(t * 0.075f + rnd(i, 1)), q = R + 0.4f + 1.4f * f;
            float c = cos(a), s = sin(a), turn = f * 4 + i;
            slash(m, c * q, ground + (1.7f + 1.3f * sin(PI * f) * rnd(i, 2)) * p * go, s * q, -s * cos(turn), sin(turn), c * cos(turn), c, 0.3f, s, 1.1f * p, 0.45f, 0.26f * p, left * sin(PI * f) * go, EDGE, PALE, MINT, GREEN);
        }
        for (int i = 0, n = m.some(30, 14); i < n; i++) {      // turf and soil torn up and thrown far
            float a = arc * (2 * rnd(i, 3) - 1), born = 1 + 7 * rnd(i, 4), v = t - born, f = v / 14;
            if (v < 0 || f >= 1) continue;
            float q = 1.5f + (len - 1.6f) * ease(born / 11) + 0.6f + f * (1.5f + 2 * rnd(i, 5)), y = ground + 0.2f + (2.2f + 2.6f * rnd(i, 6)) * f * (1.15f - f) * 1.7f;
            clod(m, cos(a) * q, y, sin(a) * q, (0.1f + 0.1f * rnd(i, 7)) * p, v * 0.45f + i, i % 3 == 0 ? 0xFF2F5A22 : 0xFF4A2F1A, i % 3 == 0 ? 0xFF86C84E : 0xFFAE7E50, left * (1 - smooth((f - 0.75f) * 4)));
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = arc * (2 * (i + 0.5f) / n - 1), q = R - 1.3f; if (q > 1.8f) m.sprite(SMOKE, false, cos(a) * q, ground + 0.35f, sin(a) * q, (0.4f + 0.6f * go) * p, i + t * 0.05f, alpha(0xFFDCEFE2, 0.55f * left * (1 - smooth((t - 10) / 10)))); }
        m.wave(0, ground + 0.08f, 0, 0, 1, 0, len * 1.05f, clamp(t / 13), alpha(PALE, 0.45f));
    }

    // ================================================================ Whirlwind: the swung sword sends four small whirls, one for each limb
    private static void whirl(MagicMesh m, float x, float y, float z, float ax, float ay, float az, float r, float deep, float spin, float left) {
        if (left < 0.04f || r < 0.03f) return;
        float l = 1 / Math.max(1e-5f, len(ax, ay, az)); ax *= l; ay *= l; az *= l;
        float ux = az, uy = 0, uz = -ax; if (Math.abs(ay) > 0.95f) { ux = 1; uz = 0; }
        l = 1 / Math.max(1e-5f, len(ux, uy, uz)); ux *= l; uz *= l;
        float vx = ay * uz - az * uy, vy = az * ux - ax * uz, vz = ax * uy - ay * ux;
        for (int k = 0; k < 3; k++) {      // three hoops of wind, wider away from the limb
            float h = deep * (k - 0.6f) * 0.55f, q = r * (0.8f + 0.25f * k); int n = m.some(16, 9);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = spin * (1 + 0.15f * k) + k * 2.2f + f * TAU * 0.82f, c = cos(a) * q, s = sin(a) * q; set(i, x + ax * h + ux * c + vx * s, y + ay * h + uy * c + vy * s, z + az * h + uz * c + vz * s, r * 0.3f * f * (i == n - 1 ? 0.15f : 1), smooth(f * 2)); }
            strip(m, n, 1, DARK, k == 1 ? MINT : GREEN, EDGE, left);
        }
    }
    private static void swing(MagicMesh m, float t, float dur, float len, float p) {
        if (t > 6) {      // they take hold, and rise with the foe while it floats
            float a = t - 6, lift = a < 30 ? 0.042f * a : Math.max(0, 1.26f - 0.04f * (a - 30) * (a - 30));
            limbs(m, a, dur - 6, p, len, lift);
        }
        float left = env(t, 1, Math.min(dur, 12), 3), sw = ease(t / 3);
        // the stroke of the sword beside you
        slash(m, 2.0f, 0.0f, 0, 0, -0.5f, 0.866f, 1, 0.1f, 0, 3.6f * p * sw, 0.9f, 0.6f * p, left * (1 - smooth((t - 3) / 5)), EDGE, PALE, MINT, DEEP);
        if (left < 0.03f) return;
        float go = smooth(t / 8.5f);
        for (int i = 0; i < 4; i++) {
            float sz = i % 2 == 0 ? 1 : -1, sy = i < 2 ? 1 : -1, x = mix(1.8f, len, go), bow = sin(PI * go), z = sz * (1.2f + 1.2f * bow) * p * mix(1, 0.55f, go), y = sy * (0.75f + 0.5f * bow) * p * mix(1, 0.7f, go);
            whirl(m, x, y, z, 1, 0, 0, 0.72f * p * ease((t + 1) / 3), 0.8f, t * 1.4f + i, left);
            int n = m.some(10, 6);
            for (int j = 0; j < n; j++) { float g = j / (n - 1f), back = go * (1 - g) * 0.45f, gg = Math.max(0, go - back), b = sin(PI * gg); set(j, mix(1.8f, len, gg), sy * (0.5f + 0.5f * b) * p * mix(1, 0.7f, gg), sz * (0.9f + 1.2f * b) * p * mix(1, 0.6f, gg), 0.3f * p * g, g); }
            strip(m, n, 1, DEEP, MINT, EDGE, left);
        }
    }
    /** Where each limb is held (up, side) and where its whirlwind pulls to (up, side): wrists then ankles. */
    private static final float[] LIMB = {0.4f, 0.42f, 1.35f, 2.35f, 0.4f, -0.42f, 1.35f, -2.35f, -0.55f, 0.24f, -0.8f, 2.2f, -0.55f, -0.24f, -0.8f, -2.2f};
    private static void limbs(MagicMesh m, float t, float dur, float p, float x, float lift) {
        float left = env(t, 2, dur, 10), ground = -1.05f;
        for (int i = 0; i < 4; i++) {
            float y = LIMB[i * 4] * p + lift, z = LIMB[i * 4 + 1] * p, ay = LIMB[i * 4 + 2] * p + lift, az = LIMB[i * 4 + 3] * p, grow = back((t - i * 1.2f) / 7), spin = t * 0.85f * (i % 2 == 0 ? 1 : -1) + i * 1.7f;
            if (grow <= 0) continue;
            float strain = 0.07f * sin(t * 0.9f + i * 2), dy = (ay - y) * grow, dz = (az - z) * grow, long_ = Math.max(1e-4f, len(0, dy, dz)), ey = dy / long_, ez = dz / long_;
            y += strain * ey; z += strain * ez;
            // a whirlwind lying outward from the limb: its point grips, its mouth pulls away
            for (int k = 0; k <= 8; k++) { float h = k / 8f; m.ring(long_ * h, (0.1f + 0.52f * h * (float) Math.sqrt(h)) * p, alpha(blend(GREEN, DARK, h), left * 0.55f * (1 - 0.75f * smooth((h - 0.65f) * 2.9f)))); }
            m.turned(SOFT, false, x, y, z, 0, ey, ez, 11, 0, 0, 0.5f, 0.5f, 0, EVEN);
            for (int b = 0, nb = m.some(5, 4); b < nb; b++) {
                float h = (b + 0.7f) / nb, q = (0.15f + 0.6f * h * (float) Math.sqrt(h)) * p; int n = m.some(14, 8);
                for (int k = 0; k < n; k++) {
                    float f = k / (n - 1f), a = b * 2.4f - spin * 1.2f + f * 4.3f, at = long_ * clamp(h + 0.1f * (f - 0.5f)), u = cos(a) * q, v = sin(a) * q;      // two sides of the axis: x, and (y,z) turned a quarter
                    set(k, x + u, y + ey * at - ez * v, z + ez * at + ey * v, (0.06f + 0.12f * h) * p * sin(PI * clamp(f * 0.88f + 0.08f)), 1);
                }
                strip(m, n, 1, DARK, b % 2 == 0 ? MINT : GREEN, b % 2 == 0 ? EDGE : PALE, left);
            }
            // the cuff that shuts round the limb
            float shut = back((t - 3 - i * 1.2f) / 6), open = 1 + 1.6f * (1 - ease((t - 3 - i * 1.2f) / 6));
            if (shut > 0) {
                float q = 0.27f * p * open; int n = m.some(18, 10);
                for (int k = 0; k < n; k++) { float a = TAU * k / (n - 1) + spin, u = cos(a) * q, v = sin(a) * q; set(k, x + u, y - ez * v, z + ey * v, 0.1f * p, 1); }
                strip(m, n, 1, DARK, PALE, WHITE, left * clamp(shut));
            }
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(t * 0.045f + rnd(i, 1)), a = i * 2.4f, q = (0.35f + 0.4f * rnd(i, 2)) * p; m.streak(RIBBON, true, x + cos(a) * q, ground + 2.6f * f * p, sin(a) * q, 0, 0.8f, 0, 0.045f, alpha(MINT, 0), alpha(EDGE, left * sin(PI * f))); }
        disc(m, x, ground + 0.04f, 0, 0.5f * p, 1.1f * p * ease(t / 8), DEEP, MINT, 0.6f * left);
        if (t < 12) m.wave(x, ground + 0.1f, 0, 0, 1, 0, 2.8f * p, t / 12, PALE);
    }

    // ================================================================ Killing Kakara Blade: wind streams from head, arms and legs as you fly past; blades cut from every angle
    private static final float[] TAILS = {0.5f, 0f, -0.1f, 0.85f, -0.1f, -0.85f, -0.9f, 0.4f, -0.9f, -0.4f};
    private static void kakara(MagicMesh m, float t, float dur, float len, float p) {
        float left = env(t, 1, dur, 5), head = mix(1.6f, len, ease(t / 4));
        for (int k = 0; k < 5; k++) {      // the five streams of the flight
            int n = m.some(16, 9); float tail = mix(1.0f, len * 0.75f, smooth((t - 3) / 9));
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), x = mix(tail, head, f), flow = sin(x * 1.3f - t * 1.2f + k * 1.7f) * (1 - f);
                set(i, x, TAILS[k * 2] * p + 0.22f * flow, TAILS[k * 2 + 1] * p * (1.25f - 0.25f * f) + 0.2f * flow, 0.22f * p * f * (i == n - 1 ? 0.1f : 1), smooth(f * 1.8f));
            }
            strip(m, n, 1, DARK, k == 0 ? PALE : MINT, EDGE, left * (1 - smooth((t - 8) / 5)));
        }
        if (t < 9) for (int s = -1; s <= 1; s += 2) slash(m, 2.2f + 0.4f * s + t * 0.15f, -0.2f, 0, 0, s * 0.62f, 0.78f, 0.25f, 0.78f, -s * 0.62f, 4.6f * p * ease((t + 0.7f) / 2.5f), 0.8f, 0.55f * p, 1 - smooth((t - 4) / 5), EDGE, PALE, MINT, DARK);
        for (int s = 0; s < 3; s++) {      // the three places where the blades fall on what is passed
            float x = len * (0.36f + 0.28f * s), born = 1.5f + 2.2f * s, age = t - born;
            if (age < 0) continue;
            float left_ = left * (1 - smooth((age - 8) / 5)), fly = smooth((age - 8) / 6);
            for (int b = 0; b < 4; b++) {
                float a = b * PI / 4 + s * 0.55f + (b % 2 == 0 ? 0.15f : -0.2f), u = age - b * 0.7f;
                if (u < 0) continue;
                float draw = ease(u / 2.2f), c = cos(a), sn = sin(a), tilt = (b % 2 == 0 ? 0.55f : -0.55f), flip = b % 2 == 0 ? 1 : -1;
                float cx = x + (b - 1.5f) * 0.25f + fly * 1.5f * flip, cy = -0.15f + 0.2f * (rnd(s * 4 + b, 1) - 0.5f), cz = 0.25f * (rnd(s * 4 + b, 2) - 0.5f);
                float L = (4.4f + 0.7f * rnd(s * 4 + b, 3)) * p * draw, l = 1 / len(tilt, sn, c);
                slash(m, cx, cy, cz, tilt * l, sn * l, c * l, 0.35f, c * flip, -sn * flip, L, 0.7f * p, 0.8f * p * (1 - 0.5f * fly), left_ * (0.5f + 0.5f * draw), EDGE, PALE, b % 2 == 0 ? MINT : GREEN, DARK);
                if (u < 3) glint(m, cx + tilt * l * L * 0.5f, cy + sn * l * L * 0.5f, cz + c * l * L * 0.5f, 0.5f * p, u, MINT, left * (1 - u / 3));
            }
            m.wave(x, -0.15f, 0, 1, 0, 0, 2.2f * p, clamp(age / 8), PALE);
            for (int i = 0, n = m.some(7, 4); i < n; i++) {      // splinters of blade flung out
                float a = i * TAU / n + s, f = age / 9;
                if (f >= 1) continue;
                float q = (0.6f + 1.9f * ease(f)) * p, c = cos(a), sn = sin(a);
                point3(m, x + (rnd(i, s) - 0.5f) * 1.2f, -0.15f + sn * q, c * q, 0.1f, sn * 0.55f * (1 - f) + 0.05f, c * 0.55f * (1 - f) + 0.05f, 0.07f * (1 - f), 0.04f, 0.3f, 0.4f, 3, a, GREEN, EDGE, left);
            }
        }
    }

    // ================================================================ Piercing Tornado Needle: one long needle of hardened wind that bores through everything; a little tornado where it stops
    private static void needle(MagicMesh m, float t, float dur, float len, float p) {
        float head = Math.min(len + 0.6f, 3.0f + 3.6f * t), left = env(t, 1, dur, 6), gone = smooth((t - 7) / 4), spin = t * 1.5f;
        float sl = 1 / Math.max(3, len - 2), zk = 1.6f * p * sl, yk = 0.9f * p * sl;      // the line runs in from beside the shoulder to the aim
        // the muzzle: three arms of wind wound tight into the needle's root
        float wind = 1 - smooth((t - 4) / 6);
        if (wind > 0.03f) for (int i = 0; i < 3; i++) {
            int n = m.some(22, 12); float R = (2.5f - 1.3f * ease(t / 8)) * p * ease((t + 1) / 2);
            for (int j = 0; j < n; j++) { float f = j / (n - 1f), a = i * TAU / 3 + f * 3.6f + spin * 0.45f, q = R * (1 - 0.85f * f); set(j, 2.1f + 0.8f * f, -0.2f + yk * (len - 2.5f) + sin(a) * q, zk * (len - 2.5f) + cos(a) * q, 0.3f * p * sin(PI * clamp(0.12f + 0.8f * f)), 1); }
            strip(m, n, 1, DARK, MINT, EDGE, left * wind);
        }
        // the needle: a sharp point, a slim body, the eye at its end
        float nx = head, back = Math.min(5.5f, head - 1.2f), a = left * (1 - gone), mid = nx - back * 0.45f, ahead = back * 0.45f + 0.9f, rear = back * 0.55f;
        if (a > 0.03f && back > 0.3f) {
            float my = -0.2f + yk * Math.max(0, len - mid), mz = zk * Math.max(0, len - mid);
            point3(m, mid, my, mz, ahead, -yk * ahead, -zk * ahead, 0.28f * p, 0.24f * p, 0.15f, 1, 6, spin, GREEN, EDGE, a);
            point3(m, mid, my, mz, -rear, yk * rear, zk * rear, 0.24f * p, 0.24f * p, 0.2f, 1, 6, spin, DEEP, PALE, a);
            float ex = nx - back - 0.3f, ey = -0.2f + yk * Math.max(0, len - ex), ez = zk * Math.max(0, len - ex);
            for (int plane = 0; plane < 2; plane++) { int n = m.some(16, 10); for (int j = 0; j < n; j++) { float g = TAU * j / (n - 1); set(j, ex + cos(g) * 0.55f, ey + (plane == 0 ? sin(g) * 0.28f : 0), ez + (plane == 1 ? sin(g) * 0.28f : 0), 0.07f * p, 1); } strip(m, n, 1, DEEP, PALE, EDGE, a); }
            float hy = -0.2f + yk * Math.max(0, len - head), hz = zk * Math.max(0, len - head), from = Math.max(1.6f, head - 8);
            m.halo(head, hy, hz, 0.3f, 0.8f * p, alpha(PALE, 0.6f * a));
            m.streak(SOFT, true, from, -0.2f + yk * Math.max(0, len - from), zk * Math.max(0, len - from), head - from, -yk * (head - from), -zk * (head - from), 0.12f * p, alpha(MINT, 0), alpha(EDGE, 0.9f * a));
        }
        // the drill: three threads of wind wound tight at the point and opening behind
        for (int k = 0; k < 3; k++) {
            float tail = Math.max(1.8f, head - 9.5f), front = head + 0.3f; int n = m.some(36, 18);
            if (front - tail < 0.6f) continue;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(front, tail, f), R = (0.14f + 2.1f * (float) Math.sqrt(f)) * p, g = k * TAU / 3 + x * 1.7f - spin, far = Math.max(0, len - x); set(i, x, -0.2f + yk * far + sin(g) * R, zk * far + cos(g) * R, 0.36f * p * sin(PI * clamp(f * 0.9f + 0.05f)), 1); }
            strip(m, n, 1, DARK, GREEN, k == 0 ? EDGE : PALE, left * (1 - smooth((t - 11) / 8)));
        }
        // the bore it leaves: rings that widen after it has gone by
        for (int i = 0; i < 6; i++) {
            float x = 4.0f + (len - 4.5f) * i / 5.4f, born = (x - 3.0f) / 3.6f, o = clamp((t - born) / 18), far = Math.max(0, len - x);
            if (t < born || o >= 1) continue;
            for (int k = 0; k < 2; k++) { int n = m.some(12, 7); float R = (1.8f + 1.4f * ease(o)) * p; for (int j = 0; j < n; j++) { float f = j / (n - 1f), g = k * PI + i * 1.1f + t * 0.35f + f * 2.3f, q = R * (0.75f + 0.25f * f); set(j, x, -0.2f + yk * far + sin(g) * q, zk * far + cos(g) * q, 0.45f * p * f * (j == n - 1 ? 0.3f : 1), smooth(f * 2)); } strip(m, n, 1, DARK, i % 2 == 0 ? MINT : GREEN, EDGE, left * (1 - o * o)); }
        }
        // the little tornado that stands where it ends
        float u = t - 4.5f;
        if (u > 0) {
            float grow = back(u / 5), high = 3.9f * p * ease(u / 6), e = left, x = len;
            for (int i = 0; i <= 8; i++) { float h = i / 8f; m.ring(high * h, (0.18f + 1.15f * h * h) * p * grow, alpha(blend(DARK, GREEN, h), 0.75f * e * (1 - 0.7f * smooth((h - 0.7f) * 3.4f)))); }
            m.turned(SOFT, false, x, -1.45f, 0, 0, 1, 0, 14, 0, 0, 0.5f, 0.5f, 0, EVEN);
            for (int b = 0, nb = m.some(8, 5); b < nb; b++) {
                float h = (b + 0.5f) / nb, R = (0.22f + 1.22f * h * h) * p * grow; int n = m.some(14, 8);
                for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = b * 2.4f + u * 0.9f + f * 4.2f; set(i, x + cos(g) * R, -1.45f + high * clamp(h + 0.12f * (f - 0.5f)), sin(g) * R, (0.1f + 0.18f * h) * p * sin(PI * clamp(f * 0.9f + 0.05f)), 1); }
                strip(m, n, 0, DARK, b % 2 == 0 ? GREEN : MINT, b % 2 == 0 ? PALE : EDGE, e);
            }
        }
    }

    // ================================================================ Cutting Breeze: three slim crescents lying flat, fanned out, each with the curl of a breeze behind it
    private static void breeze(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.min(len, 2.2f + 1.8f * t), left = env(t, 0.8f, dur, 3);
        for (int k = -1; k <= 1; k++) {
            float z = k * (1.9f + 0.12f * x) * p, y = -0.2f + (k == 0 ? 0.95f : -0.1f), born = back((t + 1.2f) / 3), turn = k * 0.3f, roll = k == 0 ? 0.45f : -k * 1.0f;
            float fx = cos(turn), fz = sin(turn), sx = -fz * cos(roll), sy = sin(roll), sz = fx * cos(roll), nx = -sy * fz, ny = sz * fx - sx * fz, nz = sy * fx, R = 2.1f * p * born;
            int n = m.some(18, 10);
            for (int i = 0; i <= n; i++) {      // the blade: a sickle with a ridge, white at its edge, dark behind
                float u = i / (float) n, th = 3.0f * (u - 0.5f), c = cos(th), sn = sin(th), f = (float) Math.pow(Math.max(0, sin(PI * u)), 0.8f), w = 1.3f * p * f;
                for (int j = 0; j < 5; j++) {
                    float q = R - w * (j == 0 || j == 4 ? 0 : j == 2 ? 1 : 0.34f), h = (j == 1 ? 0.17f : j == 3 ? -0.17f : 0) * p * f;
                    if (j == 4) q = R - w * 0.02f;
                    m.node(x - fx * R + (fx * c + sx * sn) * q + nx * h, y + sy * sn * q + ny * h, z - fz * R + (fz * c + sz * sn) * q + nz * h, .5f, .5f, alpha(j == 0 || j == 4 ? WHITE : j == 2 ? DARK : j == 1 ? MINT : GREEN, left));
                }
            }
            m.net(SOFT, false, 5);
            m.halo(x - fx * 0.3f, y, z, 0.3f, 1.1f * p * born, alpha(MINT, 0.3f * left));
            // behind it the breeze: a waving line that ends in a curl
            int c = m.some(30, 18); float lead = x - 0.7f * p, run = Math.min(3.8f * p, lead - 1.4f);
            if (run < 0.4f) continue;
            for (int i = 0; i < c; i++) {
                float f = i / (c - 1f), wave = sin(f * 5.5f + k * 2 - t * 0.5f) * 0.22f * p, bx = lead - run * Math.min(1, f / 0.6f), by = y + wave, bz = z - (k * 0.07f) * run * f;
                if (f > 0.6f) { float g = (f - 0.6f) / 0.4f * TAU * 0.95f, q = 0.62f * p * (1 - 0.55f * (f - 0.6f) / 0.4f), cx = lead - run, side = k == 0 ? 1 : k; bx = cx - sin(g) * q; by = y + sin(3.3f + k * 2 - t * 0.5f) * 0.22f * p + q * (1 - cos(g)) * 0.75f; bz = z - (k * 0.07f) * run * 0.6f + side * q * (1 - cos(g)) * 0.55f; }
                set(i, bx, by, bz, 0.34f * p * (1 - 0.6f * f), 1 - 0.45f * f);
            }
            strip(m, c, 1, DARK, MINT, EDGE, left);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {      // leaves tumbling along
            float f = frac(t * 0.08f + rnd(i, 1)), at = x - 4.5f * f, a = i * 2.4f + t * 0.5f, q = (0.9f + 1.4f * f) * p;
            if (at < 2) continue;
            int col = alpha(i % 2 == 0 ? 0xFFB9E84A : 0xFF4FA23A, left * (1 - f * f));
            m.streak(LEAF, false, at, sin(a) * q * 0.6f - 0.2f, cos(a) * q, 0.42f * cos(a * 2), 0.22f * sin(a), 0.42f * sin(a * 2), 0.2f, col, col);
        }
        if (t < 12) for (int k = -1; k <= 1; k += 2) slash(m, 2.6f + 0.25f * t, 0.5f, k * (2.4f + 0.12f * t) * p, 0.15f, 1, k * 0.25f, 0.2f, -k * 0.2f, k, 4.6f * p * ease((t + 1) / 3), 1.1f, 0.85f * p, 1 - smooth((t - 6) / 6), EDGE, PALE, MINT, GREEN);
    }

    // ================================================================ Thief's Wind Cloud: the streams are gathered into one puffy cloud that carries you off
    private static void cloud(MagicMesh m, float t, float dur, float len, float p) {
        float go = smooth((t - 3) / 7), x = len * go, out = smooth((t - dur + 9) / 9), grow = back(t / 5) * (1 - 0.35f * out), y = -1.3f + 0.07f * sin(t * 0.35f), left = 1 - out;
        // the streams that are called together
        float gather = env(t, 1, 12, 6);
        if (gather > 0.03f) for (int k = 0; k < 6; k++) {
            int n = m.some(16, 9);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * TAU / 6 + f * 3.0f + t * 0.35f, q = (3.6f - 2.8f * f) * (1 - 0.35f * smooth(t / 6)) * p; set(i, x * f * f + cos(a) * q, y + (k % 2 == 0 ? 1.0f : -0.1f) * (1 - f) + 0.1f, sin(a) * q, 0.22f * p * f, smooth(f * 2.2f)); }
            strip(m, n, 1, DARK, k % 2 == 0 ? MINT : GREEN, EDGE, gather);
        }
        if (t < 16) for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n, o = ease(t / 14), q = (0.8f + 2.0f * o) * p; m.sprite(SMOKE, false, cos(a) * q, -1.25f + 0.3f * o, sin(a) * q, (0.35f + 0.35f * o) * p, a, alpha(0xFFE8FFF4, 0.85f * (1 - t / 16))); }
        PaintFigure.rest();
        CLOUD.draw(m, x, y, 0, 0.066f * p * grow, PI / 2, 0.05f * sin(t * 0.3f) - 0.12f * go * (1 - go) * 4, -99, 99, 0.1f, alpha(WHITE, left));
        m.halo(x, y, 0, 0.8f, 2.2f * p * grow, alpha(MINT, 0.3f * left));
        // the wind that turns under it and the curls it sheds
        for (int k = 0; k < 2; k++) {
            int n = m.some(20, 12); float R = (1.55f + 0.25f * k) * p * grow;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * PI + t * (0.3f + 0.08f * k) + f * 4.4f; set(i, x + cos(a) * R, y - 0.12f - 0.1f * k, sin(a) * R, 0.17f * f * (i == n - 1 ? 0.2f : 1), smooth(f * 2)); }
            strip(m, n, 2, DEEP, MINT, EDGE, left);
        }
        // the trail of the ride
        float trail = left * (1 - smooth((t - 22) / 14));
        if (x > 2 && trail > 0.03f) for (int k = -1; k <= 1; k++) {
            int n = m.some(18, 10); float tail = x * smooth((t - 14) / 20);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = mix(tail, x - 1.2f, f), w = sin(at * 1.2f - t * 0.8f + k * 2); set(i, at, y + 0.4f + (k == 0 ? 0 : 1.1f) * (1 - f * 0.5f) + 0.14f * w, k * (2.6f - f) * p + 0.14f * w, (0.9f - 0.15f * Math.abs(k)) * p * (0.5f + 0.5f * f), smooth(f * 6 + 0.3f)); }
            strip(m, n, k == 0 ? 1 : 0, DARK, k == 0 ? PALE : MINT, EDGE, trail);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {      // puffs that break away, more as it comes apart
            float f = frac(t * 0.035f + rnd(i, 1)), a = i * 2.4f, q = (0.9f + 1.0f * f + 1.4f * out) * p;
            m.sprite(SMOKE, false, x + cos(a) * q - 1.2f * f * go, y - 0.1f + 0.35f * f, sin(a) * q * 0.8f, (0.2f + 0.3f * f + 0.35f * out) * p, a, alpha(0xFFE8FFF4, (1 - f) * 0.8f * env(t, 4, dur, 4)));
        }
        m.wave(0, -1.4f, 0, 0, 1, 0, 2.6f * p, clamp((t - 3) / 10), PALE);
    }

    // ================================================================ Wind Veil: a long sheer veil of wind that falls from the shoulders and billows, small blades at its hem
    private static void veil(MagicMesh m, float t, float dur, float r) {
        float left = env(t, 4, dur, 14), in = ease(t / 12), k = r;
        int cols = m.some(34, 20), rows = 7;
        for (int layer = 0; layer < 2; layer++) {
            for (int i = 0; i <= cols; i++) {
                float f = i / (float) cols, a = 0.62f + (TAU - 1.24f) * f, fold = sin(a * 9 + t * 0.14f * (layer == 0 ? 1 : -1) + layer * 2), lift = 0.14f * sin(a * 4 - t * 0.19f + layer);
                float side = smooth(f * 7) * smooth((1 - f) * 7), behind = Math.max(0, -cos(a));
                for (int j = 0; j <= rows; j++) {
                    float h = j / (float) rows, q = (0.5f + 0.2f * layer + (0.55f + 0.5f * behind) * h * h + 0.13f * fold * h) * k * in, y = 1.5f - (1.38f - lift * 1.6f * h - 0.3f * behind * h * h) * h * in;
                    int c = j == rows ? EDGE : j == 0 ? PALE : blend(fold > 0 ? PALE : GREEN, layer == 0 ? MINT : DEEP, 0.45f);
                    float al = j == rows ? 0.9f : j == 0 ? 0.55f : (0.2f + 0.24f * h + 0.16f * Math.max(0, fold)) * (layer == 0 ? 1 : 0.7f);
                    m.node(cos(a) * q - 0.25f * behind * h * h * k, y, sin(a) * q, .5f, .5f, alpha(c, al * left * side));
                }
            }
            m.net(SOFT, false, rows + 1);
        }
        for (int s = 0; s < 4; s++) {      // the bright seams that run down it
            float a = 0.9f + (TAU - 1.8f) * s / 3f;
            for (int j = 0; j <= 8; j++) { float h = j / 8f, fold = sin(a * 9 + t * 0.14f), behind = Math.max(0, -cos(a)), q = (0.5f + (0.55f + 0.5f * behind) * h * h + 0.13f * fold * h) * k * in; m.point(cos(a) * q - 0.25f * behind * h * h * k, 1.5f - (1.38f - 0.14f * sin(a * 4 - t * 0.19f) * 1.6f * h - 0.3f * behind * h * h) * h * in, sin(a) * q, 0.035f * (1 - 0.4f * h), alpha(EDGE, left * 0.85f)); }
            m.ribbon(RIBBON, true, 1, -t * 0.05f);
        }
        for (int i = 0; i < 6; i++) {      // the blades that cut whoever strikes
            float a = i * TAU / 6 + t * 0.11f, c = cos(a), s = sin(a), q = 1.45f * k * in, y = 0.55f + 0.22f * sin(t * 0.13f + i * 2);
            slash(m, c * q, y, s * q, -s, 0.22f * (i % 2 == 0 ? 1 : -1), c, c, 0, s, 0.8f * k, 0.24f, 0.2f * k, left, EDGE, PALE, MINT, DARK);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.022f + rnd(i, 1)), a = i * 2.4f - t * 0.04f, q = (0.9f + 0.5f * rnd(i, 2)) * k; m.streak(RIBBON, true, cos(a) * q, 0.1f + 2.0f * f, sin(a) * q, 0, 0.5f, 0, 0.035f, alpha(MINT, 0), alpha(EDGE, left * sin(PI * f))); }
        disc(m, 0, 0.05f, 0, 0.5f * k, 1.35f * k * in, DEEP, MINT, 0.55f * left);
        if (t < 30) for (int i = 0; i < 3; i++) {      // the wind drawing itself round you
            int n = m.some(20, 12); float e = 1 - smooth((t - 10) / 18), spin = t * 0.32f + i * TAU / 3, up = ease(t / 18);
            for (int j = 0; j < n; j++) { float f = j / (n - 1f), a = spin + f * 3.6f, q = (2.4f - 1.5f * up) * k; set(j, cos(a) * q, 0.2f + 0.5f * i + 0.4f * f, sin(a) * q, 0.3f * f * (j == n - 1 ? 0.2f : 1), smooth(f * 2)); }
            strip(m, n, 0, DARK, MINT, EDGE, e);
        }
    }

    // ================================================================ Photon Lance: a needle of light in one flash; six-sided rings of glare hang where it passed
    private static void photon(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.min(len - 0.2f, Math.max(2.6f, 0.8f + 1.6f * t)), left = env(t, 0.8f, dur, 3);
        float sl = 1 / Math.max(3, len - 2), zk = 1.3f * p * sl, yk = 0.75f * p * sl, y = -0.2f + yk * (len - 2), z = zk * (len - 2);      // fired from beside the shoulder
        // the flash at the hand: wide, six-sided, gone at once
        float o = clamp(t / 7);
        if (o < 1) {
            hex(m, 2.05f, y, z, 1, 0, 0, (0.3f + 0.8f * ease(o)) * p, (0.14f + 0.35f * ease(o)) * p, PI / 6, GOLD, WARM, 0.75f * (1 - o));      // a filled pane of glare
            hex(m, 2.0f, y, z, 1, 0, 0, (0.6f + 1.9f * ease(o)) * p, 0.26f * p * (1 - o), PI / 6, GOLD, WARM, 1 - o * o);
            hex(m, 2.15f, y, z, 1, 0, 0, (0.3f + 0.8f * ease(o)) * p, 0.08f * p * (1 - o), 0, AMBER, WHITE, 1 - o * o);
            m.streak(SOFT, true, 2.0f, y, z - 2.6f * p * (1 - o * 0.5f), 0, 0, 5.2f * p * (1 - o * 0.5f), 0.09f * p * (1 - o), alpha(GLOW, 0), alpha(GLOW, 0));
            for (int s = -1; s <= 1; s += 2) m.streak(SOFT, false, 2.0f, y, z, 0, 0, s * 2.6f * p, 0.13f * p * (1 - o), alpha(WHITE, 1 - o), alpha(GOLD, 0));
            glint(m, 2.0f, y, z, 1.4f * p * (1 - o), t * 0.2f, GLOW, 1);
        }
        // the trail: a hard straight line, gold round white
        float tail = Math.max(1.9f, x - 9), ty = -0.2f + yk * (len - tail), tz = zk * (len - tail), gy = -0.2f + yk * (len - x), gz = zk * (len - x);
        float run = Math.max(0, x - tail - 1.5f);
        m.streak(SOFT, false, tail, ty, tz, run, -yk * run, -zk * run, 0.9f * p, alpha(AMBER, 0), alpha(GOLD, 0.85f * left));
        m.streak(SOFT, true, tail, ty, tz, run + 0.5f, -yk * (run + 0.5f), -zk * (run + 0.5f), 0.32f * p, alpha(GLOW, 0), alpha(WHITE, left));
        // the needle itself
        float cx = x - 0.9f, cy = -0.2f + yk * (len - cx), cz = zk * (len - cx), fore = 2.6f * p, aft = Math.min(2.8f, x - 1.3f) * p;
        point3(m, cx, cy, cz, fore, -yk * fore, -zk * fore, 0.55f * p, 0.45f * p, 0.18f, 1, 4, PI / 4 + t * 0.3f, AMBER, WHITE, left);
        point3(m, cx, cy, cz, -aft, yk * aft, zk * aft, 0.45f * p, 0.45f * p, 0.1f, 1, 4, PI / 4 + t * 0.3f, AMBER, LEMON, left);
        hex(m, cx, cy, cz, 1, -yk, -zk, 1.25f * p, 0.22f * p, t * 0.5f, GOLD, WHITE, left);
        m.halo(x + 0.4f, gy, gz, 0.3f, 1.0f * p, alpha(GLOW, 0.75f * left));
        // the frames of glare it leaves standing
        for (int i = 0; i < 4; i++) {
            float at = 4.6f + (len - 5.6f) * i / 3.2f, born = (at - 0.8f) / 1.6f, a = clamp((t - born) / 8);
            if (t < born || a >= 1 || at > len) continue;
            hex(m, at, -0.2f + yk * (len - at), zk * (len - at), 1, -yk, -zk, (1.4f + 0.8f * ease(a) - 0.08f * i) * p, 0.26f * p * (1 - 0.6f * a), PI / 6 * i + a, GOLD, WARM, (1 - a) * left);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.12f + rnd(i, 1)), at = x - 6 * f, g = i * 2.4f; if (at > 2) m.sprite(SPARK, true, at, -0.2f + yk * (len - at) + sin(g) * (0.3f + 0.7f * f), zk * (len - at) + cos(g) * (0.3f + 0.7f * f), 0.13f * p * (1 - f), g, alpha(WARM, left)); }
    }
    private static void photonHit(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - dur * 0.55f) / (dur * 0.45f)), pop = back(t / 3.5f), thin = 1 - smooth((t - 3) / (dur - 4));
        // the needle stands through what it struck
        float L = 2.3f * p * ease(0.4f + t / 4);
        point3(m, -0.2f, 0, 0, L, 0, 0, 0.19f * p * left, 0.16f * p * left, 0.25f, 1, 4, PI / 4, AMBER, WHITE, left);
        point3(m, -0.2f, 0, 0, -L, 0, 0, 0.17f * p * left, 0.16f * p * left, 0.15f, 1, 4, PI / 4, AMBER, LEMON, left);
        // one flash: a tall line and a wide one, as a lens sees it
        for (int s = -1; s <= 1; s += 2) {
            point3(m, 0, 0, 0, 0, s * (s > 0 ? 3.0f : 1.0f) * p * pop, 0, 0.17f * p * thin, 0.12f * p * thin, 0.12f, 0.5f, 4, 0, AMBER, WHITE, thin);
            point3(m, 0, 0, 0, 0, 0, s * 2.7f * p * pop, 0.14f * p * thin, 0.1f * p * thin, 0.12f, 0.5f, 4, 0, AMBER, WARM, thin);
            m.streak(SOFT, true, 0, 0, 0, 0, s * (s > 0 ? 3.6f : 1.1f) * p * pop, 0, 0.3f * p * thin, alpha(WHITE, thin), alpha(GLOW, 0));
            m.streak(SOFT, true, 0, 0, 0, 0, 0, s * 3.4f * p * pop, 0.22f * p * thin, alpha(WHITE, thin), alpha(GLOW, 0));
        }
        // three six-sided rings that open one after another
        for (int i = 0; i < 3; i++) {
            float a = clamp((t - i * 2.2f) / (dur - 6));
            if (t < i * 2.2f || a >= 1) continue;
            hex(m, 0.25f * (i - 1), 0, 0, 1, 0, 0, (0.55f + (1.9f - 0.3f * i) * ease(a)) * p, 0.34f * p * (1 - 0.6f * a), PI / 6 * i + a * 0.6f, i == 1 ? AMBER : GOLD, i == 1 ? WHITE : WARM, 1 - a * a);
        }
        hex(m, 0, -0.95f, 0, 0, 1, 0, (0.6f + 1.7f * ease(t / 9)) * p, 0.3f * p, PI / 6, GOLD, WARM, left);
        glint(m, 0, 0, 0, 1.8f * p * (1 - smooth(t / (dur * 0.6f))), t * 0.1f, GLOW, 1);
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * 2.4f, f = ease(t / dur), q = (0.3f + 2.2f * f) * p, v = (rnd(i, 1) - 0.4f) * 1.6f; m.sprite(SPARK, true, sin(a * 1.7f) * q * 0.5f, v * q * 0.6f, cos(a) * q, 0.16f * p * (1 - f), a, alpha(WARM, left)); }
    }

    // ================================================================ Radiant Flare: you burst into a sun: a great sunburst lies round your feet, one flares over you, a fence of light runs out
    private static void flare(MagicMesh m, float t, float dur, float r) {
        float left = env(t, 1, dur, 9), pop = back(t / 4), run = ease(t / 8);
        // the sunburst on the ground: sixteen rays, long and short, to the edge of the hurt
        for (int i = 0, n = 16; i < n; i++) {
            float a = i * TAU / n + 0.05f * t * 0.3f, L = (i % 2 == 0 ? 1.0f : 0.66f) * r * pop, c = cos(a), s = sin(a);
            point3(m, c * 0.9f, 0.1f, s * 0.9f, c * (L - 0.9f), i % 2 == 0 ? 0.28f : 0.12f, s * (L - 0.9f), (i % 2 == 0 ? 0.44f : 0.34f), 0.2f, 0.22f, 0.16f, 4, PI / 4, AMBER, i % 2 == 0 ? WHITE : LEMON, left);
            if (i % 2 == 0) m.streak(SOFT, true, c * 1.0f, 0.2f, s * 1.0f, c * (L - 0.6f), 0.25f, s * (L - 0.6f), 0.3f, alpha(WARM, left), alpha(GLOW, 0));
        }
        disc(m, 0, 0.06f, 0, 0.45f, 1.25f * pop, GOLD, WHITE, left);
        // the flash itself: a shell of glare that opens to five blocks and is gone
        float o = clamp(t / 9);
        if (o < 1) { m.shell(SOFT, false, 0, 0.6f, 0, 0.8f + r * ease(o), t * 0.1f, alpha(WARM, (1 - o) * 0.95f), RIM); m.shell(SOFT, true, 0, 0.6f, 0, 0.5f + r * 0.75f * ease(o), -t * 0.1f, alpha(GLOW, (1 - o) * 0.7f), RIM); }
        // the fence of light that runs out over the ring
        float q = 1.4f + (r - 1.4f) * run, e = left * (1 - smooth((t - 10) / 10));
        for (int i = 0, n = m.some(20, 12); i < n; i++) {
            float a = i * TAU / n + 0.16f, c = cos(a) * q, s = sin(a) * q, h = (i % 2 == 0 ? 2.5f : 1.5f) * (0.5f + 0.5f * run);
            m.streak(SOFT, false, c, 0.05f, s, 0, h, 0, 0.2f, alpha(GOLD, e), alpha(AMBER, 0));
            m.streak(SOFT, true, c, 0.05f, s, 0, h * 0.8f, 0, 0.075f, alpha(WHITE, e), alpha(GLOW, 0));
        }
        ripple(m, 0, 0.14f, 0, 0, 1, 0, r, clamp(t / 10), WARM);
        ripple(m, 0, 0.18f, 0, 0, 1, 0, r, clamp((t - 6) / 10), GLOW);
        // the sun over your head, turned to whoever looks
        float sy = 3.3f, R = 0.62f * pop * (1 - 0.4f * smooth((t - 14) / 10));
        m.facing(0, sy, 0, G);
        for (int i = 0; i < 12; i++) {
            float a = i * TAU / 12 + t * 0.07f, c = cos(a), s = sin(a), dx = G[3] * c + G[6] * s, dy = G[7] * s, dz = G[5] * c + G[8] * s, L = (i % 2 == 0 ? 1.9f : 1.15f) * pop;
            point3(m, dx * R * 0.9f, sy + dy * R * 0.9f, dz * R * 0.9f, dx * L, dy * L, dz * L, i % 2 == 0 ? 0.2f : 0.15f, 0.13f, 0.12f, 0.35f, 4, 0.6f, AMBER, i % 2 == 0 ? WHITE : LEMON, left);
        }
        m.orb(MOON, false, 0, sy, 0, R, 0, alpha(WARM, left), EVEN, 14);
        m.orb(MOON, false, G[0] * R * 0.5f, sy + G[1] * R * 0.5f, G[2] * R * 0.5f, R * 0.62f, 0, alpha(WHITE, left), EVEN, 12);
        m.halo(0, sy, 0, 0.8f, 2.2f * pop, alpha(GLOW, 0.8f * left));
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n + 0.4f, d = 1.6f + (r - 1.6f) * run; glint(m, cos(a) * d, 1.0f + 0.8f * (i % 2), sin(a) * d, 0.55f * (1 - smooth((t - 6) / 12)), t * 0.2f + i, GLOW, left); }
    }

    // ================================================================ Radiant Ward: a skin of six-sided plates of light locks round your body; two golden hearts over you
    private static void ward(MagicMesh m, float t, float dur, float r) {
        float left = env(t, 1.5f, dur, 14), turn = t * 0.025f, R = 0.72f;
        for (int row = 0; row < 3; row++) for (int i = 0; i < 8; i++) {
            int id = row * 8 + i; float born = rnd(id, 1) * 4 + row, go = back((t - born) / 7);
            if (t < born) continue;
            float a = i * TAU / 8 + (row % 2) * PI / 8 + turn, c = cos(a), s = sin(a), far = 1 + 2.2f * (1 - ease((t - born) / 7)), q = R * far, y = 0.28f + 0.46f * row + (1 - clamp(go)) * (row - 1) * 0.7f;
            float wave = Math.max(0, 1 - Math.abs(frac(t / 30f) * 4 - row - 0.4f) * 1.6f);      // a gleam that climbs the skin
            float near = clamp(0.5f + 0.5f * (c * m.eye(0) + s * m.eye(2)) / Math.max(0.1f, len(m.eye(0), 0, m.eye(2))));
            float tx = -s, tz = c, half = 0.26f;
            for (int k = 0; k <= 6; k++) {      // the plate: a faint pane
                float g = PI / 6 + TAU * (k % 6) / 6, u = cos(g) * half, v = sin(g) * half;
                m.node(c * q, y, s * q, .5f, .5f, alpha(WARM, left * (0.1f + 0.45f * wave)));
                m.node(c * q + tx * u, y + v, s * q + tz * u, .5f, .5f, alpha(GOLD, left * (0.45f - 0.22f * near + 0.3f * wave)));
            }
            m.net(SOFT, false, 2);
            hex(m, c * q * 1.01f, y, s * q * 1.01f, c, 0, s, half * 0.98f, 0.027f, PI / 6, GOLD, blend(LEMON, WHITE, wave), left * (1 - 0.25f * near));
        }
        if (t > 8 && t < 22) { float o = (t - 8) / 14; m.wave(0, 0.75f, 0, 0, 1, 0, 2.6f, o, WARM); m.halo(0, 0.8f, 0, 0, 1.6f, alpha(WARM, 0.7f * (1 - o))); }
        disc(m, 0, 0.05f, 0, 0.55f, 1.25f * ease(t / 8), AMBER, LEMON, 0.8f * left);
        hoop(m, 0, 0.08f, 0, 0, 1, 0, 1.0f * ease(t / 8), 0.05f, 0.04f, turn, 24, AMBER, LEMON, left);
        // the two hearts of absorption
        for (int k = -1; k <= 1; k += 2) {
            float born = 8 + k * 1.5f, pop = back((t - born) / 7), beat = 1 + 0.12f * Math.max(0, sin(t * 0.4f + k)), a = t * 0.05f + k * PI / 2;
            if (t < born) continue;
            float x = cos(a) * 0.62f, z = sin(a) * 0.62f, y = 2.25f + 0.07f * sin(t * 0.17f + k);
            m.facing(x, y, z, G);
            PaintFigure.rest();
            HEART.draw(m, x, y, z, 0.034f * pop * beat, (float) Math.atan2(G[0], G[2]), 0, -99, 99, 0.1f, alpha(WHITE, left));
            m.halo(x, y, z, 0.4f, 0.65f, alpha(GLOW, 0.55f * left));
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.02f + rnd(i, 3)), a = i * 2.4f, q = 0.9f + 0.3f * rnd(i, 4); m.sprite(SPARK, true, cos(a) * q, 0.1f + 1.9f * f, sin(a) * q, 0.11f * sin(PI * f), a, alpha(WARM, left)); }
    }

    // ================================================================ Dawn Beam: the sun comes up at your hand and lays a flat band of morning across the field
    private static void dawn(MagicMesh m, float t, float dur, float len, float p) {
        float left = env(t, 1.2f, dur, 7), head = Math.min(len, 2.0f + 4.5f * t), W = 1.25f * p * ease(t / 2.5f) * (1 - 0.45f * smooth((t - 9) / 9)), up = back(t / 5), y = -0.35f;
        // the half sun rising round the hand, with its rays
        float sx = 2.5f, sy = -1.45f + 0.15f * up, R = 1.4f * p * up;
        for (int i = 0; i < 9; i++) {
            float a = PI * (i + 0.5f) / 9, c = cos(a), s = sin(a), L = (i % 2 == 0 ? 1.55f : 0.95f) * p * up * (i == 4 ? 0.55f : 1);
            point3(m, sx, sy + s * R * 1.08f, c * R * 1.08f, 0, s * L, c * L, 0.16f * p, 0.13f * p, 0.1f, 0.3f, 4, 0.6f, i % 2 == 0 ? AMBER : ROSE, i % 2 == 0 ? WARM : 0xFFFFC0A0, left);
        }
        for (int pass = 0; pass < 2; pass++) {      // its face: rose at the rim, gold, white at the heart
            int n = m.some(20, 12);
            for (int i = 0; i <= n; i++) {
                float a = PI * i / n, c = cos(a), s = sin(a);
                for (int j = 0; j < 5; j++) {
                    float q = R * (j == 0 ? 0.2f : j == 1 ? 0.55f : j == 2 ? 0.78f : j == 3 ? 1.0f : 1.14f);
                    m.node(sx + pass * 0.03f, sy + s * q, c * q, .5f, .5f, alpha(j == 0 ? WHITE : j == 1 ? WARM : j == 2 ? GLOW : j == 3 ? ORANGE : ROSE, left * (pass == 0 ? (j == 4 ? 0 : 0.78f) : (j < 2 ? 0.55f : 0))));
                }
            }
            m.net(SOFT, pass == 1, 5);
        }
        // the band of morning: rose outermost, then orange, gold and white, lying flat like a horizon
        for (int k = 0; k < 4; k++) {
            float w = W * (k == 0 ? 1.3f : k == 1 ? 0.92f : k == 2 ? 0.58f : 0.24f), yy = y + 0.035f * k;
            int c = k == 0 ? ROSE : k == 1 ? ORANGE : k == 2 ? GLOW : WHITE, edge = k == 0 ? DUSK : k == 1 ? ROSE : k == 2 ? ORANGE : WARM;
            int n = m.some(18, 10);
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), x = mix(2.0f, head, f), open = 0.35f + 0.65f * smooth(f * 3.5f), point = 1 - smooth((x - head + 1.6f) / 1.6f) * 0.85f, ripple = 1 + 0.07f * sin(x * 1.4f - t * 1.6f + k);
                for (int j = -2; j <= 2; j++) m.node(x, yy - (j == 0 ? 0 : 0.01f), j * 0.5f * w * open * point * ripple, .5f, .5f, alpha(j == 0 ? c : Math.abs(j) == 1 ? blend(c, edge, 0.35f) : edge, left * (Math.abs(j) == 2 ? 0 : 1)));
            }
            m.net(SOFT, false, 5);
        }
        // the sky that opens above it: rose over orange over gold
        { int n = m.some(20, 10);
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), x = mix(2.2f, head, f), h = (0.55f + 0.75f * smooth(f * 2) + 0.14f * sin(x * 1.1f - t * 0.9f)) * p * up, a = left * smooth(f * 5) * smooth((1 - f) * 6);
                m.node(x, y, 0, .5f, .5f, alpha(GLOW, a * 0.85f)); m.node(x, y + h * 0.4f, 0, .5f, .5f, alpha(ORANGE, a * 0.6f)); m.node(x, y + h * 0.75f, 0, .5f, .5f, alpha(ROSE, a * 0.42f)); m.node(x, y + h, 0, .5f, .5f, alpha(DUSK, 0));
            }
            m.net(SOFT, false, 4);
        }
        // from the side it is a bar of sunlight with a white heart
        m.streak(SOFT, false, 1.9f, y, 0, head - 1.9f, 0, 0, 0.62f * W, alpha(ORANGE, left), alpha(ORANGE, left));
        m.streak(SOFT, false, 1.9f, y + 0.05f, 0, head - 1.9f, 0, 0, 0.36f * W, alpha(GLOW, left), alpha(GLOW, left));
        m.streak(SOFT, true, 1.9f, y + 0.1f, 0, head - 1.9f, 0, 0, 0.22f * W, alpha(WHITE, left), alpha(WHITE, left));
        // shafts of morning light that stand up out of it
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float at = 3.2f + (len - 3.6f) * i / (n - 1f), born = (at - 2) / 4.5f, a = ease((t - born) / 4);
            if (t < born || at > head) continue;
            float z = (i % 2 == 0 ? 1 : -1) * W * (0.55f + 0.3f * rnd(i, 1)), h = (2.2f + 1.6f * rnd(i, 2)) * p * a, e = left * (1 - smooth((t - born - 7) / 8));
            m.streak(SOFT, false, at, y, z, 0.5f, h, z * 0.55f, 0.46f * p, alpha(i % 3 == 0 ? ROSE : i % 3 == 1 ? ORANGE : GLOW, e), alpha(ORANGE, 0));
            m.streak(SOFT, true, at, y, z, 0.35f, h * 0.7f, z * 0.4f, 0.15f * p, alpha(WHITE, e), alpha(GLOW, 0));
        }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float f = frac(t * 0.05f + rnd(i, 3)), at = 2.5f + (head - 2.5f) * rnd(i, 4), z = (rnd(i, 5) - 0.5f) * 3.0f * W; m.sprite(SPARK, true, at, y + 2.0f * f, z, 0.14f * p * sin(PI * f), i + t * 0.1f, alpha(i % 2 == 0 ? WARM : 0xFFFFB0C0, left)); }
        float hit = t - (len - 2) / 4.5f;
        if (hit > 0) { float a = clamp(hit / 9); glint(m, len, y, 0, 1.7f * p * (1 - a), hit * 0.15f, ORANGE, left); ripple(m, len, y, 0, 1, 0, 0, 2.2f * p, a, 0xFFFFA070); ripple(m, len, -1.4f, 0, 0, 1, 0, 2.4f * p, a, WARM); }
    }

    // ================================================================ Protecting Light: the Demon-Dweller Sword rises over you and passes the light on in six streams
    private static void protect(MagicMesh m, float t, float dur, float r) {
        float left = env(t, 2, dur, 10), rise = back(t / 9), sy = 2.3f + 0.3f * rise;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.05f);
        DWELLER.draw(m, 0, sy, 0, 0.05f * (0.5f + 0.5f * clamp(rise)), 0, -PI / 2, -99, 99, 0.1f, alpha(WHITE, left));
        float tip = sy + 2.3f;
        m.halo(0, sy + 1.6f, 0, 0.4f, 1.6f, alpha(GLOW, 0.6f * left));
        glint(m, 0, tip + 0.2f, 0, 1.3f * ease((t - 3) / 4) * (1 + 0.15f * sin(t * 0.8f)), t * 0.06f, GLOW, left);
        for (int s = 0; s < 2; s++) {      // light climbing the blade
            int n = m.some(22, 12);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * ease(t / 9), a = s * PI + f * 10 - t * 0.45f, q = 0.6f * (1 - 0.65f * f); set(i, cos(a) * q, 1.9f + (tip - 1.9f) * f, sin(a) * q, 0.11f * sin(PI * clamp(f * 0.9f + 0.05f)), 1); }
            strip(m, n, 1, AMBER, GLOW, WHITE, left);
        }
        // six streams that leap from the point and come down out at the edge of the gift
        float fly = ease((t - 6) / 9);
        if (fly > 0.02f) for (int k = 0; k < 6; k++) {
            float a = k * TAU / 6 + 0.3f, c = cos(a), s = sin(a), e = left * (1 - smooth((t - 24) / 12));
            int n = m.some(22, 12);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * fly, q = r * f, y = tip * (1 - f * f) + 2.4f * sin(PI * f) * (1 - 0.4f * f) + 0.1f; set(i, c * q, y, s * q, (0.1f + 0.24f * (i / (n - 1f))) * sin(PI * clamp(0.08f + 0.86f * i / (n - 1f))) + 0.04f, smooth(f * 5)); }
            strip(m, n, 1, AMBER, GOLD, WHITE, e);
            thread(m, n, 0.3f, 0.06f, WHITE, e);
            float land = t - 15;
            if (land > 0) { glint(m, c * r, 0.5f, s * r, 0.9f * (1 - smooth(land / 14)), land * 0.2f, GLOW, left); ripple(m, c * r, 0.12f, s * r, 0, 1, 0, 1.6f, land / 12, WARM); }
        }
        float o = ease(t / 14);
        hoop(m, 0, 0.1f, 0, 0, 1, 0, r * o, 0.09f, 0.05f, t * 0.02f, 40, AMBER, LEMON, left);
        disc(m, 0, 0.06f, 0, r * o * 0.82f, r * o, AMBER, GOLD, 0.45f * left);
        ripple(m, 0, 0.2f, 0, 0, 1, 0, r * 1.05f, clamp((t - 8) / 18), WHITE);
        for (int i = 0, n = m.some(20, 10); i < n; i++) { float f = frac(t * 0.02f + rnd(i, 1)), a = i * 2.4f, q = r * (float) Math.sqrt(rnd(i, 2)) * o; if (q > 1.2f) m.streak(SOFT, true, cos(a) * q, 0.1f + 2.5f * f, sin(a) * q, 0, 0.6f, 0, 0.05f, alpha(GLOW, 0), alpha(WARM, left * sin(PI * f))); }
    }
    private static void shields(MagicMesh m, float t, float dur, float p) {
        float left = env(t, 1.5f, dur, 12), come = ease(t / 9), ground = -1.0f;
        // the light that reaches this one
        if (t < 16) { float e = 1 - smooth((t - 6) / 10); m.streak(SOFT, false, 0, ground, 0, 0, 6, 0, 0.75f * p, alpha(GOLD, 0.6f * e), alpha(AMBER, 0)); m.streak(SOFT, true, 0, ground, 0, 0, 5, 0, 0.2f * p, alpha(WHITE, e), alpha(GLOW, 0)); }
        for (int k = 0; k < 3; k++) {      // three shields that circle
            float a = k * TAU / 3 + t * 0.09f, q = (1.2f + 1.4f * (1 - come)) * p, x = cos(a) * q, z = sin(a) * q, y = -0.05f + 0.07f * sin(t * 0.21f + k * 2) + 1.6f * (1 - come);
            PaintFigure.rest();
            SHIELD.draw(m, x, y, z, 0.058f * p * back((t - k) / 7), (float) Math.atan2(cos(a), sin(a)), 0, -99, 99, 0.1f, alpha(WHITE, left));
            m.halo(x, y, z, 0.3f, 0.7f * p, alpha(GLOW, 0.45f * left));
            int n = m.some(10, 6);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = a - 0.35f - 1.2f * (1 - f); set(i, cos(g) * q, y - 0.1f, sin(g) * q, 0.09f * p * f, f); }
            strip(m, n, 0, AMBER, GOLD, WARM, left * 0.8f);
        }
        for (int i = 0; i < 3; i++) {      // quickened: arrowheads of light that climb from the feet
            float f = frac(t * 0.05f + i / 3f), y = ground + 2.6f * f * p, e = left * sin(PI * f);
            m.facing(0, y, 0, G);
            for (int s = -1; s <= 1; s += 2) for (int side = -1; side <= 1; side += 2) {
                float ox = G[3] * side * 1.55f * p, oz = G[5] * side * 1.55f * p;
                m.node(ox, y + 0.3f, oz, .5f, .5f, alpha(WHITE, e)); m.node(ox + G[3] * s * 0.34f, y - 0.02f, oz + G[5] * s * 0.34f, .5f, .5f, alpha(GOLD, e * 0.8f));
                m.node(ox, y + 0.06f, oz, .5f, .5f, alpha(LEMON, e)); m.node(ox + G[3] * s * 0.34f, y - 0.22f, oz + G[5] * s * 0.34f, .5f, .5f, alpha(AMBER, e * 0.5f));
                m.net(SOFT, false, 2);
            }
        }
        disc(m, 0, ground + 0.04f, 0, 0.6f * p, 1.35f * p * come, AMBER, LEMON, 0.7f * left);
        ripple(m, 0, ground + 0.1f, 0, 0, 1, 0, 2.4f * p, t / 14, WARM);
    }

    // ================================================================ Moon Trap: a pool of moonlight with a crescent in it and fangs round its rim; then two jaws snap shut
    /** A flat crescent of moonlight lying on the ground, its back towards (ux, uz). */
    private static void moonMark(MagicMesh m, float x, float y, float z, float ux, float uz, float r, float left) {
        int n = m.some(16, 9);
        for (int i = 0; i <= n; i++) {
            float a = (i * 2f / n - 1) * 2.1f, c = cos(a), s = sin(a), f = cos(a / 2.1f * PI / 2);
            for (int j = 0; j < 3; j++) { float q = r * (1 - 0.34f * j * f), shift = r * 0.11f * j * f; m.node(x + (ux * c - uz * s) * q + ux * shift * 0.4f, y, z + (uz * c + ux * s) * q + uz * shift * 0.4f, .4f, .4f, alpha(j == 0 ? MPALE : j == 1 ? MTINT : MDARK, left)); }
        }
        m.net(MOON, false, 3);
    }
    private static void trapArmed(MagicMesh m, float t, float dur, float r) {
        float left = env(t, 2, dur, 12), in = back(t / 10), R = r * in, breathe = 0.5f + 0.5f * sin(t * 0.16f);
        disc(m, 0, 0.03f, 0, 0.05f, R * 0.98f, NIGHT, MDARK, 0.62f * left);
        hoop(m, 0, 0.07f, 0, 0, 1, 0, R, 0.07f, 0.04f, t * 0.01f, 32, MDARK, MPALE, left);
        hoop(m, 0, 0.06f, 0, 0, 1, 0, R * 0.62f, 0.03f, 0.02f, -t * 0.02f, 24, MDARK, MTINT, left);
        float a = t * 0.035f;
        moonMark(m, 0, 0.09f, 0, cos(a), sin(a), R * 0.46f, left);
        // the fangs that lie in wait, leaning in from the rim, in two rows
        for (int i = 0, n = 14; i < n; i++) {
            float g = TAU * (i + 0.5f) / n, c = cos(g), s = sin(g), h = (0.85f + 0.3f * (i % 2)) * in;
            point3(m, c * R * 0.95f, 0.08f, s * R * 0.95f, -c * h * 0.55f, h * 0.72f, -s * h * 0.55f, 0.15f, 0.14f, 0.1f, 0.55f, 4, g, MDARK, MPALE, left);
        }
        // a sickle moon hanging over the middle
        float up = 3.6f + 0.12f * sin(t * 0.13f);
        for (int i = -1; i <= 1; i++) m.streak(SOFT, true, i * 0.45f, 0.1f, i * 0.3f, 0, up - 0.6f, 0, (i == 0 ? 0.5f : 0.16f) * in, alpha(MTINT, 0.5f * left), alpha(MPALE, 0.2f * left));
        m.facing(0, up, 0, G);
        for (int i = 0, n = m.some(16, 9); i <= n; i++) {
            float g = (i * 2f / n - 1) * 2.1f, f = cos(g / 2.1f * PI / 2), c = cos(g), sn = sin(g);
            for (int j = 0; j < 3; j++) { float q = 1.35f * in * (1 - 0.5f * j * f), u = c * q + 0.37f * j * f * in; m.node(G[3] * u + G[6] * sn * q, up + G[7] * sn * q, G[5] * u + G[8] * sn * q, .4f, .4f, alpha(j == 0 ? MPALE : j == 1 ? MTINT : MDARK, left)); }
        }
        m.net(MOON, false, 3);
        m.halo(0, up, 0, 0.6f, 2.2f * in, alpha(MTINT, 0.4f * left));
        // the two hinges: what will snap
        for (int s = -1; s <= 1; s += 2) box(m, s * R, 0.14f, 0, 0.2f, 0, 0, 0, 0.14f, 0, 0, 0, 0.3f, MDARK, MTINT, left);
        ripple(m, 0, 0.12f, 0, 0, 1, 0, R * 1.05f, frac(t / 26f), MTINT);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.018f + rnd(i, 1)), g = i * 2.4f, q = R * 0.85f * (float) Math.sqrt(rnd(i, 2)); m.sprite(SPARK, true, cos(g) * q, 0.1f + 1.3f * f, sin(g) * q, 0.11f * sin(PI * f), g, alpha(MPALE, left)); }
        m.halo(0, 0.2f, 0, 0, R * 0.7f, alpha(MTINT, (0.18f + 0.18f * breathe) * left));
    }
    private static void trapShut(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - dur + 8) / 8), ground = -1.0f, R = 2.25f * p, snap = back(t / 4.5f), shut = 0.12f + 1.08f * snap, hx = 0.707f, hz = 0.707f;      // the hinge line, on a slant to the look
        for (int s = -1; s <= 1; s += 2) {
            float cp = cos(shut), sp = sin(shut);
            // the jaw: a flat iron-blue band hinged on the ground, a pale rim outside
            int n = m.some(22, 12);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = PI * f, w = 0.3f * p;
                for (int j = 0; j < 4; j++) {
                    float q = R + (j == 0 ? 0.07f : j == 1 ? 0 : j == 2 ? -w * 0.55f : -w), along = q * cos(a), o = Math.max(0, q * sin(a)), side = s * o * cp;
                    m.node(along * hx - side * hz, ground + o * sp, along * hz + side * hx, .4f, .4f, alpha(j == 0 ? MPALE : j == 1 ? MDARK : j == 2 ? MDARK : NIGHT, left));
                }
            }
            m.net(MOON, false, 4);
            // its teeth: long white fangs standing straight out of the band towards the other jaw
            for (int i = 0; i < 7; i++) {
                float a = PI * (i + 0.75f + 0.25f * s) / 8.0f, q = R - 0.14f * p, along = q * cos(a), o = q * sin(a), side = s * o * cp, x = along * hx - side * hz, y = ground + o * sp, z = along * hz + side * hx;
                float h = (0.8f + 0.45f * sin(a)) * p * (i % 2 == 0 ? 1.15f : 0.8f), iy = cp * h, iside = -s * sp * h;      // square to the band
                point3(m, x, y, z, -iside * hz, iy, iside * hx, 0.24f * p, 0.14f * p, 0.04f, 0.15f, 4, a, MTINT, WHITE, left);
            }
            box(m, s * R * hx, ground + 0.16f, s * R * hz, 0.22f * hx, 0, 0.22f * hz, 0, 0.16f, 0, -0.3f * hz, 0, 0.3f * hx, MDARK, MTINT, left);
        }
        disc(m, 0, ground + 0.03f, 0, 0.05f, R, NIGHT, MDARK, 0.6f * left);
        hoop(m, 0, ground + 0.07f, 0, 0, 1, 0, R, 0.07f, 0.04f, 0, 32, MDARK, MPALE, left);
        float c = t - 3.5f;
        if (c > 0) {      // the clap, and the cords of moonlight that hold on
            float o = clamp(c / 9);
            glint(m, 0, ground + R * 0.95f, 0, 1.6f * p * (1 - o), c * 0.2f, MTINT, left);
            ripple(m, 0, ground + 0.12f, 0, 0, 1, 0, 3.5f, o, MPALE);
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.4f, q = R * (0.2f + 1.0f * ease(o)) * (0.6f + 0.6f * rnd(i, 1)), y = ground + R * 0.9f * (1 - o * o * rnd(i, 2)); m.sprite(SPARK, true, cos(a) * q * 0.7f, y + sin(a) * 0.4f, sin(a) * q * 0.35f, 0.2f * p * (1 - o), a, alpha(MPALE, left)); }
            for (int k = 0; k < 3; k++) {
                int n = m.some(20, 12); float y = ground + (0.25f + 0.55f * k) * p, q = (0.85f - 0.08f * k) * p * (1 + 0.8f * (1 - ease(c / 5)));
                for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = t * (k % 2 == 0 ? 0.3f : -0.3f) + k * 2 + f * TAU; set(i, cos(a) * q, y + 0.22f * sin(a) * (k % 2 == 0 ? 1 : -1), sin(a) * q, 0.09f * p, 1); }
                strip(m, n, 1, NIGHT, MTINT, MPALE, left * smooth(c / 3));
            }
            m.halo(0, ground + 1.2f * p, 0, 0, 2.2f * p, alpha(MTINT, 0.6f * (1 - o) * left));
        }
    }
}
