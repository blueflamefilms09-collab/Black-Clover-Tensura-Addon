package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.EclipseBModels.*;

/**
 * The magic of the Eclipse Queen, second half: the domain of her court, the Keeper of the Phases and her two Ultimates. Every attack has its own solid thing ({@link EclipseBModels} from Blender) with light, water or fire that flows round it.
 * Only Crownlight Sentence opens with a sigil. Nothing is allocated while drawing. Render thread only.
 */
final class EclipseBMoves {
    private static final int WHITE = 0xFFFFFFFF, CREAM = 0xFFFFF0CC, GOLD = 0xFFFFBE46, FIRE = 0xFFFF7A1E, RED = 0xFFB02A08, SOOT = 0xFF2A0C08, NIGHT = 0xFF0A0716, PALE = 0xFFDCE8FF, MOONLIT = 0xFF9FC0F4, SEA = 0xFF4E78C0, DUST = 0xFFE6E0DC, SHADE = 0xFF8C8894;
    private static final int KIT = KIT_ECLIPSEB;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    private EclipseBMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("totality_noon_without_sun", "totality_halfway_mirror", "totality_moonrise_steps", "totality_pale_tide_mending", "totality_gilded_orrery", "totality_the_moon_comes_down",
            "totality_crownlight_sentence", "totality_coronal_throne", "totality_diamond_ring", "totality_day_given_back", "totality_two_skies_collide");

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "totality_noon_without_sun" -> noon(m, t);
            case "totality_halfway_mirror" -> mirror(m, t);
            case "totality_moonrise_steps" -> steps(m, t);
            case "totality_pale_tide_mending" -> tide(m, t);
            case "totality_gilded_orrery" -> orrery(m, t);
            case "totality_the_moon_comes_down" -> moon(m, t);
            case "totality_crownlight_sentence" -> sentence(m, t);
            case "totality_coronal_throne" -> throne(m, t);
            case "totality_diamond_ring" -> ring(m, t);
            case "totality_day_given_back" -> day(m, t);
            case "totality_two_skies_collide" -> skies(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ what all of them are made of
    private static final float[] V = new float[10], W = new float[12], P = new float[3];
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    /** A model that stands upright; its x axis points {@code turn} round (0 = along +x, a quarter = along -z). */
    private static void stand(MagicMesh m, Props.Model d, float x, float y, float z, float turn, float scale, float hot, int light, float gone) { Props.thing(m, KIT, d, x, y, z, 0, 1, 0, cos(turn), 0, -sin(turn), scale, -99, 99, 1, hot, light, gone); }
    /** The same, but nothing of it shows under the ground. */
    private static void rise(MagicMesh m, Props.Model d, float x, float y, float z, float turn, float scale, float hot, int light, float gone) { Props.thing(m, KIT, d, x, y, z, 0, 1, 0, cos(turn), 0, -sin(turn), scale, -y / scale, 99, 1, hot, light, gone); }
    /** A model turned round three axes, one after the other: its own y, then z (it tips to the side), then the world's y. */
    private static void tip(MagicMesh m, Props.Model d, float x, float y, float z, float own, float lean, float turn, float scale, float hot, int light, float gone) {
        float co = cos(own), so = sin(own), cl = cos(lean), sl = sin(lean), ct = cos(turn), st = sin(turn), ax = co * cl, ay = co * sl, az = -so, ux = -sl, uy = cl;
        Props.thing(m, KIT, d, x, y, z, ux * ct, uy, -ux * st, ax * ct + az * st, ay, -ax * st + az * ct, scale, -99, 99, 1, hot, light, gone);
    }
    /** A model whose front looks at whoever watches, rolled by {@code roll}. */
    private static void toEye(MagicMesh m, Props.Model d, float x, float y, float z, float roll, float scale, float hot, int light, float gone) {
        m.facing(x, y, z, V);
        float c = cos(roll), s = sin(roll);
        Props.thing(m, KIT, d, x, y, z, V[6] * c - V[3] * s, V[7] * c - V[4] * s, V[8] * c - V[5] * s, V[3] * c + V[6] * s, V[4] * c + V[7] * s, V[5] * c + V[8] * s, scale, -99, 99, 1, hot, light, gone);
    }
    /** The model as clear water or light: every face is see-through in {@code body}, with {@code rim} light where it turns away from you. */
    private static void clear(MagicMesh m, Props.Model d, float x, float y, float z, float turn, float wide, float high, int body, int rim, float left) {
        if (left <= 0.01f || wide <= 0.01f) return;
        float c = cos(turn) * wide, s = sin(turn) * wide;
        for (int i = 0; i < d.faces; i++) {
            for (int k = 0; k < 4; k++) { float px = d.at[i * 12 + k * 3], py = d.at[i * 12 + k * 3 + 1], pz = d.at[i * 12 + k * 3 + 2]; W[k * 3] = x + c * px + s * pz; W[k * 3 + 1] = y + high * py; W[k * 3 + 2] = z - s * px + c * pz; }
            float ax = W[6] - W[0], ay = W[7] - W[1], az = W[8] - W[2], bx = W[9] - W[3], by = W[10] - W[4], bz = W[11] - W[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = len(nx, ny, nz);
            if (l < 1e-7f) continue;
            float vx = m.eye(0) - W[0], vy = m.eye(1) - W[1], vz = m.eye(2) - W[2], f = (nx * vx + ny * vy + nz * vz) / (l * Math.max(1e-3f, len(vx, vy, vz)));
            if (f <= 0) continue;
            int col = alpha(blend(body, rim, clamp(1.1f * (1 - f) * (1 - f) + 0.35f * Math.max(0, ny / l))), left * clamp(0.50f + 0.5f * (1 - f)));
            for (int j = 0; j < 4; j++) { int k = j < 2 ? j : 5 - j; m.node(W[k * 3], W[k * 3 + 1], W[k * 3 + 2], 0.5f, 0.5f, col); }
            m.net(SOFT, false, 2);
        }
    }
    /** A coordinate of the k-th friend or foe: the game's, or the example's. */
    private static float spot(MagicMesh m, float[] own, int k, int axis) { return m.places < 0 ? own[k * 3 + axis] : m.place[k * 3 + axis]; }
    private static int spots(MagicMesh m, float[] own) { return m.places < 0 ? own.length / 3 : Math.min(4, m.places); }
    /** Too far, then back: how a heavy thing comes to rest. */
    private static float settle(float x) { x = clamp(x) - 1; return 1 + 2.4f * x * x * x + 1.4f * x * x; }
    private static float fall(float x) { x = clamp(x); return x * x * x; }
    private static void puff(MagicMesh m, int k, float x, float y, float z, float half, float turn, int argb, float on) { if (on > 0.01f) m.sprite(k % 2 == 0 ? SMOKE : CLOUD, false, x, y, z, half, turn, alpha(argb, on)); }
    private static void haze(MagicMesh m, float x, float y, float z, float half, int argb, float on) { if (on > 0.01f) m.sprite(SOFT, false, x, y, z, half, 0, alpha(argb, on)); }
    /** A round face turned to whoever watches (it can fade, which the firm moon cannot). */
    private static void disc(MagicMesh m, float x, float y, float z, float r, int in, int out) {
        m.facing(x, y, z, V2);
        for (int j = 0; j < 2; j++) for (int k = 0; k <= 24; k++) { float g = TAU * k / 24, c = cos(g) * r * j, s = sin(g) * r * j; m.node(x + V2[3] * c + V2[6] * s, y + V2[4] * c + V2[7] * s, z + V2[5] * c + V2[8] * s, 0.5f, 0.5f, j == 0 ? in : out); }
        m.net(SOFT, false, 25);
    }
    /** Darkness without an outline, behind a thing. */
    private static void dark(MagicMesh m, float x, float y, float z, float back, float half, int argb) { m.facing(x, y, z, V2); m.sprite(SOFT, false, x - V2[0] * back, y - V2[1] * back, z - V2[2] * back, half, 0, argb); }
    private static final float[] V2 = new float[10];
    /** Dust that rolls away from a foot on the ground. {@code e} 0..1. */
    private static void dust(MagicMesh m, float x, float z, float r0, float r1, float half, float e, int n, int salt, int argb, float on) {
        if (e <= 0 || e >= 1) return;
        n = m.some(n, 3);
        for (int k = 0; k < n; k++) {
            float g = TAU * (k + 0.6f * rnd(k, salt)) / n, r = mix(r0, r1 * (0.75f + 0.4f * rnd(k, salt + 1)), ease(e)), h = half * (0.95f + 0.6f * rnd(k, salt + 2)) * (0.5f + 0.8f * ease(e));
            puff(m, k, x + cos(g) * r, h * 0.55f + 0.5f * half * e, z + sin(g) * r, h, g + e, argb, on * (1 - e) * clamp(e * 9));
        }
    }
    /** Little lights that lift from a place. {@code e} 0..1. */
    private static void motes(MagicMesh m, float x, float y, float z, float reach, float up, float e, int n, int salt, int argb) {
        if (e <= 0 || e >= 1) return;
        n = m.some(n, 2);
        for (int k = 0; k < n; k++) {
            float q = clamp(e * 1.5f - 0.5f * rnd(k, salt)), g = TAU * rnd(k, salt + 1) + q, r = reach * (0.3f + 0.7f * rnd(k, salt + 2));
            if (q > 0 && q < 1) m.sprite(SPARK, true, x + cos(g) * r, y + up * q, z + sin(g) * r, 0.16f * sin(PI * q) + 0.03f, 0, alpha(argb, sin(PI * q)));
        }
    }
    /** A tongue of fire: a dark body behind the light, so it also shows against a bright sky. */
    private static void tongue(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float on) {
        if (on <= 0.02f) return;
        m.streak(LICK, false, x, y, z, dx * 1.08f, dy * 1.08f, dz * 1.08f, half * 1.25f, alpha(RED, on), alpha(0xFFE0480C, on));
        m.streak(LICK, true, x, y, z, dx * 0.82f, dy * 0.82f, dz * 0.82f, half * 0.75f, alpha(GOLD, 0.8f * on), alpha(FIRE, 0.8f * on));
    }

    /** A shaft of light with a soft body and a few threads in it, never white through and through; it begins and ends in nothing. */
    private static void shaft(MagicMesh m, float t, float x0, float y0, float z0, float x1, float y1, float z1, float w0, float w1, int body, int core, float on) {
        if (on <= 0.02f) return;
        for (int l = 0; l < (w1 > 2 ? 2 : 3); l++) {
            float w = l == 0 ? 1.5f : l == 1 ? 0.8f : 0.62f, a = l == 0 ? 0.80f : l == 1 ? 0.42f : 0.28f;
            int c = l == 0 ? body : core;
            m.point(x0, y0, z0, w0 * w, alpha(c, 0)); m.point(mix(x0, x1, 0.25f), mix(y0, y1, 0.25f), mix(z0, z1, 0.25f), mix(w0, w1, 0.25f) * w, alpha(c, 0.75f * a * on)); m.point(mix(x0, x1, 0.8f), mix(y0, y1, 0.8f), mix(z0, z1, 0.8f), mix(w0, w1, 0.8f) * w, alpha(c, a * on)); m.point(x1, y1, z1, w1 * w, alpha(c, 0.85f * a * on));
            m.ribbon(l == 2 ? STREAK : SOFT, l > 0, l == 2 ? 0.8f : 0, l == 2 ? -t * 0.02f : 0.5f);
        }
    }

    // ------------------------------------------------------------------ Noon Without Sun: twelve obelisks, dusk between them, a bitten sun, and its light falls through the gaps (90 ticks, lands at 28)
    private static void noon(MagicMesh m, float t) {
        final float R = 11.2f;
        float end = smooth((t - 74) / 14), on = smooth((t - 5) / 18) * (1 - smooth((t - 70) / 17));
        if (on > 0.01f) {                                                        // the sky: only the far inner side of it, so it is soft at every edge and never hides what stands in it
            int n = 28;
            for (int i = 0; i <= 6; i++) {
                float e = 1.45f * i / 6, c = cos(e) * 13.4f, y = sin(e) * 11.6f;
                int col = i < 3 ? blend(0xFFD0682C, 0xFF8A3C52, i / 3f) : blend(0xFF8A3C52, 0xFF16204E, (i - 3) / 3f);
                for (int k = 0; k <= n; k++) {
                    float g = TAU * k / n, x = cos(g) * c, z = sin(g) * c, vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, f = -(x * vx + y * 0.6f * vy + z * vz) / (13.4f * Math.max(0.01f, len(vx, vy, vz)));
                    m.node(x, y, z, 0.5f, 0.5f, alpha(col, on * 0.92f * smooth(f * 1.6f) * (i == 0 ? 0.55f : 1)));
                }
            }
            m.net(SOFT, false, n + 1);
        }
        for (int k = 0; k < 12; k++) {
            float g = TAU * (k + 0.5f) / 12, x = cos(g) * R, z = sin(g) * R, s = 1.12f, late = 1.0f * ((k * 5) % 12) * 0.6f, up = settle((t - 2 - late) / 11) * (1 - fall((t - 74 - late * 0.6f) / 12));
            if (up > 0.01f) rise(m, OBELISK, x, 5.8f * s * (up - 1), z, -g, s, 0, WHITE, 0);
            float d = (t - 2 - late) / 14, sh = smooth((t - 12 - 0.3f * k) / 14) * (1 - end);
            if (d > 0 && d < 1) for (int j = 0; j < 2; j++) puff(m, k + j, x + 0.9f * (j - 0.5f) * sin(g), 0.4f + 0.3f * d, z - 0.9f * (j - 0.5f) * cos(g), 0.65f + 0.7f * d, k + d, SHADE, 0.7f * (1 - d) * clamp(d * 8));
            if (sh > 0.01f) {                                                    // its long shadow lies towards the middle
                float ax = -sin(g), az = cos(g), a = R - 0.6f, b = R - 0.6f - 8.2f * sh;
                m.node(cos(g) * a - ax * 0.62f, 0.03f, sin(g) * a - az * 0.62f, 0.5f, 0.5f, alpha(NIGHT, 0.82f * sh)); m.node(cos(g) * a + ax * 0.62f, 0.03f, sin(g) * a + az * 0.62f, 0.5f, 0.5f, alpha(NIGHT, 0.82f * sh));
                m.node(cos(g) * b - ax * 0.40f, 0.03f, sin(g) * b - az * 0.40f, 0.5f, 0.5f, alpha(NIGHT, 0.5f * sh)); m.node(cos(g) * b + ax * 0.40f, 0.03f, sin(g) * b + az * 0.40f, 0.5f, 0.5f, alpha(NIGHT, 0.5f * sh));
                m.net(SOFT, false, 2);
                m.node(cos(g) * b - ax * 0.40f, 0.03f, sin(g) * b - az * 0.40f, 0.5f, 0.5f, alpha(NIGHT, 0.5f * sh)); m.node(cos(g) * b + ax * 0.40f, 0.03f, sin(g) * b + az * 0.40f, 0.5f, 0.5f, alpha(NIGHT, 0.5f * sh));
                m.node(cos(g) * (b - 1), 0.03f, sin(g) * (b - 1), 0.5f, 0.5f, 0); m.node(cos(g) * (b - 1), 0.03f, sin(g) * (b - 1), 0.5f, 0.5f, 0);
                m.net(SOFT, false, 2);
            }
        }
        float sun = settle((t - 6) / 16) * (1 - smooth((t - 72) / 14)), sy = 9.2f + 0.3f * sin(t * 0.05f);
        if (sun > 0.01f) {
            m.halo(0, sy, 0, 2, 4.6f * sun, alpha(0xFFFF8A30, 0.55f)); toEye(m, SUNBITE, 0, sy, 0, 0.10f * sin(t * 0.06f), 2.1f * sun, 0.12f, GOLD, 0);
        }
        float down = fall((t - 22) / 6), hold = 1 - smooth((t - 44) / 26);
        if (down > 0) for (int k = 0; k < 12; k++) {                            // the falling light: slanted bars between the stones
            float g = TAU * k / 12, r1 = 3.4f + 3.6f * (k * 5 % 12) / 11f, x0 = cos(g) * 12.2f, z0 = sin(g) * 12.2f, x1 = cos(g) * r1, z1 = sin(g) * r1, y0 = 8.6f, q = down, w = 0.42f + 0.16f * (k % 3), a = hold * (0.65f + 0.35f * clamp(1 - (t - 28) / 10));
            shaft(m, t, x0, y0, z0, mix(x0, x1, q), y0 * (1 - q) + 0.03f, mix(z0, z1, q), w, w * 1.3f, 0xFFE87A24, 0xFFFFD08A, a);
            if (q >= 1) { m.sign(SOFT, false, x1, 0.05f, z1, 0, 1, 0, 1.5f, 0, alpha(0xFFFFB04A, a)); float e = (t - 28) / 12; if (e < 1) { puff(m, k, x1, 0.3f + 0.6f * e, z1, 0.5f + 0.7f * e, k, 0xFFFFC27A, 0.8f * (1 - e)); m.sprite(SPARK, true, x1, 0.4f, z1, 1.2f * (1 - e), 0, CREAM); } }
        }
    }

    // ------------------------------------------------------------------ Halfway Mirror: half a moon opens like a fan before her; moonlight is pushed out of the glass (54 ticks, lands at 14)
    private static void mirror(MagicMesh m, float t) {      // seen through the caster's own eyes it stands to the side, so that the foe stays in view
        final float S = 0.90f, X = Math.abs(m.eye(0)) < 0.6f && Math.abs(m.eye(2)) < 0.6f ? 0.30f : -0.55f, Y = 2.24f * 0.90f, Z = 1.75f;
        float up = settle(t / 7) * (1 - fall((t - 46) / 8)), sink = 4.3f * S * (up - 1), open = settle((t - 3) / 8) * (1 - smooth((t - 40) / 8));
        if (up <= 0) return;
        rise(m, POST, X, Y + sink, Z, 0, S, 0, WHITE, 0);
        float kick = t < 14 ? 0 : 0.10f * sin((t - 14) * 1.1f) * (1 - clamp((t - 14) / 12));
        for (int i = 0; i < 5; i++) {
            float a = -i * PI / 5 * (1 - open), z = Z + 0.05f * i * (1 - open) + kick, c = cos(a), s = sin(a);
            Props.thing(m, KIT, LEAFS[i], X, Y + sink, z, -s, c, 0, c, s, 0, S * (0.35f + 0.65f * clamp(t / 5)), -99, 99, 1, 0.45f * clamp((t - 10) / 4) * (1 - clamp((t - 15) / 7)), 0xFFF4FAFF, 0);
        }
        float seen = open * clamp((t - 7) / 4);
        if (seen > 0.05f) {                                                      // light that runs over the glass
            float g = -1.45f + 2.9f * frac(t * 0.045f), r = 1.12f * S;
            m.point(X + 0.05f, Y + sink, Z + 0.10f, 0.05f, 0); m.point(X + cos(g) * r * 0.55f, Y + sink + sin(g) * r * 0.55f, Z + 0.11f, 0.16f, alpha(WHITE, 0.6f * seen)); m.point(X + cos(g) * r, Y + sink + sin(g) * r, Z + 0.10f, 0.22f, 0); m.ribbon(RIBBON, true, 1, 0);
        }
        float f = clamp((t - 10) / 4) * (1 - clamp((t - 15) / 9));
        if (f > 0.01f) for (int l = 0; l < 2; l++) {                             // a flash along the rim of the half moon
            for (int k = 0; k <= 16; k++) { float q = k / 16f, g = -PI / 2 + PI * q, w = clamp(1.4f - Math.abs(q - clamp((t - 10) / 5)) * 2.2f); m.point(X + cos(g) * 1.42f * S, Y + sin(g) * 1.42f * S, Z + 0.12f, l == 0 ? 0.26f : 0.12f, alpha(l == 0 ? MOONLIT : WHITE, f * w)); }
            m.ribbon(l == 0 ? SOFT : RIBBON, l == 1, l == 0 ? 0 : 2, 0.5f);
        }
        for (int w = 0; w < 3; w++) {                                            // the push: half moons of light that swell out of the glass
            float e = (t - 13 - 3.2f * w) / 13;
            if (e <= 0 || e >= 1) continue;
            float o = ease(e), z = Z + 0.2f + 3.1f * o, r = S * (1.25f + 0.9f * o), a = (1 - e) * clamp(e * 8);
            for (int j = 0; j < 5; j++) for (int k = 0; k <= 12; k++) {
                float g = -PI / 2 + PI * k / 12, q = j == 0 ? 0 : j == 1 ? 0.70f : j == 2 ? 0.88f : j == 3 ? 0.95f : 1.05f;
                m.node(X + 0.05f + cos(g) * r * q, Math.max(0.05f, Y + sin(g) * r * q), z + 0.35f - 0.75f * q * q, 0.5f, 0.5f, alpha(j == 3 ? WHITE : j == 2 ? 0xFF6E9CF0 : 0xFF4F7FDC, a * smooth(cos(g) * 1.7f) * (j == 0 ? 0.10f : j == 1 ? 0.45f : j == 2 ? 0.80f : j == 3 ? 1 : 0)));
            }
            m.net(SOFT, false, 13);
        }
        float e = (t - 14) / 16;
        if (e > 0 && e < 1) for (int k = 0; k < m.some(9, 4); k++) { float s = (k - 4) / 4f, o = ease(e); puff(m, k, s * (1.2f + 1.6f * o), 0.3f + 0.35f * o, Z + 0.3f + (2.9f - 0.8f * s * s) * o, 0.35f + 0.5f * o, k + e, DUST, 0.75f * (1 - e) * clamp(e * 9)); }
    }

    // ------------------------------------------------------------------ Moonrise Steps: stones with the faces of the moon rise like stairs under every ally (58 ticks, lands at 16)
    private static final float[] WALKERS = {2.6f, 0, 2.2f, -3.2f, 0, 1.2f, 0.9f, 0, -3.4f};
    private static void steps(MagicMesh m, float t) {
        int n = spots(m, WALKERS);
        for (int a = -1; a < n; a++) {
            float x = a < 0 ? 0 : spot(m, WALKERS, a, 0), y = a < 0 ? 0 : spot(m, WALKERS, a, 1), z = a < 0 ? 0 : spot(m, WALKERS, a, 2), g = a < 0 || len(x, 0, z) < 0.8f ? 1.35f + 2.1f * (a + 1) : (float) Math.atan2(z, x) + 0.45f, dx = cos(g), dz = sin(g), wait = 1.5f * (a + 1);
            float lay = clamp((t - 2 - wait) / 16), off = 1 - smooth((t - 44) / 12);
            if (lay > 0 && off > 0) for (int l = 0; l < 2; l++) {                // the silver track
                for (int k = 0; k <= 8; k++) { float q = k / 8f, d = -2.0f + 7.6f * q, s = 0.22f * sin(d * 1.4f + t * 0.07f), on = clamp((lay * 1.25f - q) * 5) * off * Math.min(1, 4 * Math.min(q, 1 - q)); track(m, x + dx * d - dz * s, y + 0.05f + 0.03f * l, z + dz * d + dx * s, -dz, dx, l == 0 ? 1.15f : 0.8f, q, t, alpha(l == 0 ? 0xFF6E90DC : 0xFFF0F6FF, on * (l == 0 ? 0.75f : 0.95f)), k == 8, l); }
            }
            for (int k = 0; k < 5; k++) {
                float d = -1.55f + 1.55f * k, high = k < 2 ? 0.10f : 0.10f + 0.62f * (k - 1), born = settle((t - 2 - wait - 2.6f * k) / 8), back = smooth((t - 32 - wait * 0.5f - 3.6f * k) / 8), h = born * (1 - back), bob = k < 2 ? 0 : 0.04f * sin(t * 0.16f + k);
                if (h <= 0.01f) continue;
                float px = x + dx * d, pz = z + dz * d, py = y + mix(-0.55f, high + bob, h);
                Props.thing(m, KIT, STONES[k], px, py, pz, 0, 1, 0, -dz, 0, dx, 1.38f, k < 2 ? -0.42f : (y - py) / 1.38f, 99, 1, 0.55f * clamp(1 - (t - 2 - wait - 2.6f * k) / 7), PALE, 0);
                if (k > 1) { m.sign(SOFT, false, px, y + 0.03f, pz, 0, 1, 0, 0.7f, 0, alpha(NIGHT, 0.5f * h)); float beam = h * 0.7f; m.point(px, y + 0.02f, pz, 0.95f, alpha(MOONLIT, 0.35f * beam)); m.point(px, py - 0.30f, pz, 0.80f, alpha(PALE, beam)); m.ribbon(SOFT, false, 0, 0.5f); }
                float e = (t - 3 - wait - 2.6f * k) / 12;
                if (e > 0 && e < 1) for (int j = 0; j < 2; j++) puff(m, j, px + 0.6f * (j * 2 - 1) * dz, y + 0.2f + 0.2f * e, pz - 0.6f * (j * 2 - 1) * dx, 0.25f + 0.45f * e, k + e, PALE, 0.55f * (1 - e));
            }
            motes(m, x, y + 0.1f, z, 0.6f, 1.9f, (t - 14 - wait) / 34, 6, 20 + a, PALE);
        }
    }
    private static void track(MagicMesh m, float x, float y, float z, float ax, float az, float w, float q, float t, int c, boolean last, int l) {
        for (int j = 0; j < 3; j++) { float s = j - 1; m.node(x + ax * s * w, y, z + az * s * w, 0.5f + 0.5f * s, l == 0 ? 0.5f : 1.6f * q - t * 0.03f, j == 1 ? c : alpha(c, l == 0 ? 0.15f : 0)); }
        if (last) m.net(l == 0 ? SOFT : RIBBON, false, 3);
    }

    // ------------------------------------------------------------------ Pale Tide Mending: moon water runs over the rim of a silver crescent and stands chest-high round every ally (66 ticks, lands at 20)
    private static final float[] SICK = {3.6f, 0, 3.4f, -4.0f, 0, 2.6f, 1.6f, 0, -4.4f};
    private static void tide(MagicMesh m, float t) {
        final float BZ = 1.95f, S = 1.25f;
        float up = settle(t / 8), off = 1 - smooth((t - 50) / 14), fill = smooth((t - 5) / 9), run = ease((t - 13) / 20), sink = 1.35f * S * (fall((t - 54) / 11));
        rise(m, BASIN, 0, 1.6f * S * (up - 1) - sink, BZ, 0, S, 0, WHITE, 0);
        if (fill > 0 && off > 0) {
            float y = mix(0.62f, 1.03f, fill) * S - sink;
            for (int k = 0; k <= 14; k++) { float g = -2.35f + 4.7f * k / 14, w = 1.05f - 0.60f * (float) Math.pow(Math.max(0.01f, cos(g * 0.56f)), 0.8), r = 1.04f; for (int j = 0; j < 2; j++) { float q = (j == 0 ? r : w + 0.02f) * S; m.node(sin(g) * q, y + 0.03f * sin(t * 0.3f + k * 1.3f + j), BZ - cos(g) * q, 0.5f, 0.5f, alpha(j == 0 ? PALE : 0xFF86ACEC, 0.95f * off)); } }
            m.net(SOFT, false, 2);
            float spill = clamp((t - 11) / 5) * off * (1 - smooth((t - 44) / 9));
            if (spill > 0) for (int l = 0; l < 2; l++) {                         // over the rim
                for (int j = 0; j < 4; j++) for (int k = 0; k <= 12; k++) {
                    float g = -2.3f + 4.6f * k / 12, q = j / 3f, r = (1.10f + 0.10f * sin(q * PI * 0.5f) + 0.38f * q * q) * S, drop = clamp(spill * 1.6f - 0.3f * rnd(k, 7)) * q;
                    m.node(sin(g) * r, Math.max(0.06f, y + 0.02f - (y) * drop * drop - (j == 0 ? 0 : 0.03f)), BZ - cos(g) * r, k * 0.34f, q * 0.7f - t * 0.06f, alpha(l == 0 ? 0xFF7FA6E8 : WHITE, spill * (l == 0 ? 0.62f : 0.60f)));
                }
                m.net(l == 0 ? SOFT : STREAK, false, 13);
            }
        }
        if (run > 0 && off > 0) {                                                // the tide on the ground, in long uneven lines
            float R = 7.6f * run;
            int n = 26;
            for (int l = 0; l < 2; l++) {
                for (int i = l; i <= 5; i++) for (int k = 0; k <= n; k++) {
                    float g = TAU * k / n, q = i / 5f, wob = 1 + 0.07f * sin(g * 3 + 1) + 0.04f * sin(g * 5 + t * 0.05f), r = (0.9f + (R - 0.9f) * q) * wob, y = 0.07f + 0.05f * l + 0.13f * sin(r * 2.1f - t * 0.28f + sin(g * 2)) * q * (1 - q * 0.4f);
                    m.node(cos(g) * r, Math.max(0.05f, y + 0.06f), BZ * (1 - q) + sin(g) * r, l == 0 ? 0.5f : r * 0.11f + 0.07f * sin(g * 3) + 0.04f * sin(g * 7) - t * 0.010f, l == 0 ? 0.5f : k * 0.25f, alpha(l == 0 ? blend(SEA, MOONLIT, q) : WHITE, off * (i == 5 ? 0 : i == 4 && l == 0 ? 0.90f : l == 0 ? 0.88f : 0.62f * smooth(0.45f + 0.55f * sin(g * 4 + i * 2.4f)))));
                }
                m.net(l == 0 ? SOFT : STREAK, false, n + 1);
            }
        }
        int n = spots(m, SICK);
        for (int a = -1; a < n; a++) {
            float x = a < 0 ? 0 : spot(m, SICK, a, 0), y = a < 0 ? 0 : spot(m, SICK, a, 1), z = a < 0 ? 0 : spot(m, SICK, a, 2), when = 17 + 0.9f * len(x, 0, z), h = ease((t - when) / 10) * off;
            if (h > 0.01f && a >= 0) {                                           // it lifts to their chest
                for (int l = 0; l < (n > 3 ? 1 : 2); l++) {
                    m.ring(0, 1.45f, alpha(l == 0 ? SEA : WHITE, 0)); m.ring(0.22f * h, 1.10f, alpha(l == 0 ? SEA : WHITE, 0.55f * h)); m.ring(0.80f * h, 0.86f, alpha(l == 0 ? MOONLIT : WHITE, 0.55f * h)); m.ring(1.22f * h, 0.80f, alpha(WHITE, 0.95f * h)); m.ring(1.30f * h, 0.62f, alpha(WHITE, 0));
                    m.turned(l == 0 ? SOFT : STREAK, false, x, y + 0.05f, z, 0, 1, 0, l == 0 ? 9 : 7, l == 0 ? 0 : 3, l == 0 ? 0 : 0.8f, l == 0 ? 0.5f : -t * 0.03f, l == 0 ? 0.5f : t * 0.01f, 0.1f, l == 0 ? EVEN : RIM);
                }
                motes(m, x, y + 0.9f, z, 0.7f, 1.5f, (t - when - 3) / 30, 5, 40 + a, PALE);
            }
            if (a >= 0) jelly(m, t, a, x + 0.95f * cos(a * 2.1f + 0.5f), y, z + 0.95f * sin(a * 2.1f + 0.5f), when + 1, 0.95f);
        }
        if (n < 4) jelly(m, t, 5, 1.55f, 0.7f, BZ + 0.2f, 15, 1.05f);
        if (n < 3) jelly(m, t, 6, -1.1f, 0.8f, BZ + 0.4f, 18, 0.85f);
    }
    /** A moon jellyfish swims up in short pulses. */
    private static void jelly(MagicMesh m, float t, int k, float x, float y, float z, float from, float size) {
        float e = clamp((t - from) / (64 - from)), on = clamp((t - from) / 6) * (1 - smooth((t - 54) / 10));
        if (on <= 0.02f) return;
        float beat = sin(t * 0.42f + k * 1.7f), wide = size * (1 + 0.13f * beat), high = size * (1 - 0.13f * beat), py = y + 0.55f + 1.9f * ease(e) + 0.10f * sin(t * 0.42f + k * 1.7f - 1), px = x + 0.18f * sin(t * 0.06f + k), pz = z + 0.18f * cos(t * 0.05f + k);
        tip(m, TENTS, px, py, pz, k, 0.12f * sin(t * 0.12f + k), 0, size, 0, WHITE, 1 - on);
        clear(m, BELL, px, py, pz, k, wide, high, 0xFF7FA8F0, WHITE, 0.92f * on);
    }

    // ------------------------------------------------------------------ Gilded Orrery: a golden model of the sky unfolds from her palm, speeds up and slings its four moons (62 ticks, lands from 20 to 34)
    private static final float[] TARGETS = {-2.4f, 0, 9.0f, 0.4f, 0, 11.0f, 2.8f, 0, 9.4f, -0.6f, 0, 7.6f}, LET = {13, 17.5f, 22, 26.5f}, HITS = {20, 25, 30, 34}, REACH = {1.05f, 1.32f, 0.92f, 1.2f}, HANG = {1.02f, 1.22f, 1.44f, 1.60f}, FAT = {1.35f, 1.6f, 1.25f, 1.5f};
    private static final int[] TAIL = {0xFFB8B4C8, 0xFF7CC8F0, 0xFFE8702C, 0xFFF0A830};
    private static float spun(float t, int k) { float s = Math.min(t, 30); return 0.0105f * s * s * (1 - 0.12f * k) + 0.05f * t + Math.max(0, t - 30) * (0.40f - 0.0065f * Math.min(30, t - 30)) + k * 1.65f; }
    private static void orrery(MagicMesh m, float t) {
        final float BX = 1.85f, BZ = 1.40f, S = 1.85f;
        float grow = settle((t - 1) / 10), fold = smooth((t - 47) / 12), s = S * mix(0.10f, 1, grow) * (1 - 0.92f * fold), k0 = ease((t - 1) / 10) * (1 - fold), x = mix(0.42f, BX, k0), y = mix(1.15f, 0, k0), z = mix(0.55f, BZ, k0), un = smooth((t - 5) / 8) * (1 - fold);
        if (t <= 0 || fold >= 1) return;
        stand(m, ORPOST, x, y, z, 0.3f, s, 0, WHITE, 0);
        float w = spun(t, 0);
        Props.thing(m, KIT, COG, x, y + 0.74f * s, z, 0, 1, 0, cos(w), 0, -sin(w), 0.52f * s, -99, 99, 1, 0, WHITE, 0);
        Props.thing(m, KIT, COG, x + 0.62f * s, y + 0.70f * s, z + 0.25f * s, 0, 1, 0, cos(-1.7f * w), 0, sin(1.7f * w), 0.26f * s, -99, 99, 1, 0, WHITE, 0);
        Props.thing(m, KIT, COG, x - 0.10f * s, y + 0.62f * s, z - 0.66f * s, 0, 1, 0, cos(-1.3f * w), 0, sin(1.3f * w), 0.30f * s, -99, 99, 1, 0, WHITE, 0);
        stand(m, OSUN, x, y + 1.86f * s, z, w * 0.4f, 0.92f * s, 0.15f, GOLD, 0); m.halo(x, y + 1.86f * s, z, 0.8f, 1.0f * s, alpha(FIRE, 0.45f));
        int n = Math.max(1, spots(m, TARGETS));
        for (int k = 0; k < 4; k++) {
            float g = spun(t, k), lift = 1.35f * (1 - un), c = cos(lift), v = sin(lift), len = s * REACH[k] * mix(0.4f, 1, un), hy = y + HANG[k] * s;
            Props.thing(m, KIT, ARM, x, hy, z, -cos(g) * v, c, sin(g) * v, cos(g) * c, v, -sin(g) * c, len, -99, 99, 1, 0, WHITE, 0);
            float r = FAT[k] * s / S * 1.12f, up = 0.42f * len + 0.22f * r;
            if (t < LET[k]) {
                float mx = x + cos(g) * (c * len) - cos(g) * v * up, my = hy + v * len + c * up, mz = z - sin(g) * (c * len) + sin(g) * v * up;
                stand(m, MOONS[k], mx, my, mz, g * 2, r, 0.5f * clamp((t - LET[k] + 3) / 3), CREAM, 0);
                if (un > 0.7f) { for (int j = 0; j <= 6; j++) { float b = g - 0.16f * j * clamp(t / 18); m.point(x + cos(b) * len, hy + up, z - sin(b) * len, 0.16f * r * (1 - j / 7f), alpha(TAIL[k], 0.8f * (1 - j / 6f) * clamp((t - 9) / 5))); } m.ribbon(RIBBON, false, 1, -t * 0.05f); }
            } else {
                float g0 = spun(LET[k], k), sx = x + cos(g0) * len, sy = hy + up, sz = z - sin(g0) * len, fx = spot(m, TARGETS, k % n, 0), fy = spot(m, TARGETS, k % n, 1) + 1.1f, fz = spot(m, TARGETS, k % n, 2), q = (t - LET[k]) / (HITS[k] - LET[k]), bend = 1.8f * (k % 2 == 0 ? 1 : -1);
                if (m.places == 0) { fx = TARGETS[k * 3]; fy = 1.1f; fz = TARGETS[k * 3 + 2]; }
                if (q < 1) {
                    for (int j = 0; j <= 10; j++) { float b = clamp(q - 0.045f * j); throwAt(b, sx, sy, sz, fx, fy, fz, bend); m.point(P[0], P[1], P[2], 0.40f * (1 - j / 11f), alpha(TAIL[k], 1 - j / 10f)); } m.ribbon(RIBBON, false, 1.2f, -t * 0.08f);
                    for (int j = 0; j <= 6; j++) { float b = clamp(q - 0.03f * j); throwAt(b, sx, sy, sz, fx, fy, fz, bend); m.point(P[0], P[1], P[2], 0.17f * (1 - j / 7f), alpha(CREAM, 0.9f * (1 - j / 6f))); } m.ribbon(STREAK, true, 1, -t * 0.1f);
                    throwAt(q, sx, sy, sz, fx, fy, fz, bend); stand(m, MOONS[k], P[0], P[1], P[2], g0 + q * 7, r * (1 + 0.7f * q), 0.1f, CREAM, 0);
                } else {
                    float e = (t - HITS[k]) / 14;
                    if (e < 1) {
                        for (int j = 0; j < 5; j++) { float a = TAU * j / 5 + k, o = ease(e); tip(m, j % 2 == 0 ? CHUNK0 : CHUNK1, fx + cos(a) * (0.3f + 1.3f * o), fy + 0.5f + (1.5f + 0.5f * (j % 2)) * o - 2.9f * e * e, fz + sin(a) * (0.3f + 1.3f * o), a + 5 * e, 4 * e + j, 0, 0.42f * (1 - 0.7f * e), 0.55f * (1 - e), TAIL[k], 0); }
                        dust(m, fx, fz, 0.2f, 1.7f, 0.7f, e, 6, k, blend(TAIL[k], DUST, 0.5f), 0.9f); m.light(fx, fy, fz, 1.5f * (1 - e * 0.4f), TAIL[k], (1 - e) * (1 - e));
                        m.sprite(SPARK, true, fx, fy, fz, 1.7f * (1 - e) * clamp(e * 9 + 0.4f), 0.3f * k, alpha(CREAM, 1 - e));
                    }
                }
            }
        }
        motes(m, x, y + 0.2f, z, 0.9f, 2.2f, t / 16, 8, 3, GOLD);
    }
    private static void throwAt(float q, float x, float y, float z, float fx, float fy, float fz, float bend) { float s = sin(PI * q); P[0] = mix(x, fx, q) + bend * s; P[1] = mix(y, fy, q * q) + 0.8f * s; P[2] = mix(z, fz, q); }

    // ------------------------------------------------------------------ The Moon Comes Down: the little moon from her palm grows with every heartbeat and comes down on the spot (74 ticks, lands at 34)
    private static void moon(MagicMesh m, float t) {
        final float Z = 8, BIG = 3.9f;
        float go = smooth((t - 4) / 13), down = clamp((t - 24) / 10), beat = (float) Math.pow(Math.max(0, sin(t * 0.75f)), 3) * (1 - clamp((t - 23) / 3)), r = mix(0.17f + 0.10f * clamp(t / 4), BIG, (float) Math.pow(clamp((t - 6) / 19), 1.7)) * (1 + 0.10f * beat), x = mix(0.42f, 0, go), y = mix(1.35f + 0.3f * clamp(t / 5), 9.4f, go), z = mix(0.6f, Z, go), hit = t - 34;
        y = mix(y, BIG * 0.52f, down * down * (0.4f + 0.6f * down));
        float gone = smooth((t - 52) / 17);
        m.hold(Math.max(1, z));
        if (t > 0 && gone < 1) {
            float jolt = hit > 0 ? 0.12f * sin(hit * 2.4f) * (1 - clamp(hit / 8)) : 0;
            if (hit < 0) m.halo(x, y, z, r * 1.1f, r * (1.75f + 0.35f * beat), alpha(MOONLIT, 0.55f));
            Props.thing(m, KIT, BIGMOON, x + jolt, y - 1.4f * gone, z, 0.10f, 0.995f, 0, 0.995f * cos(-0.6f + t * 0.012f), -0.10f * cos(-0.6f + t * 0.012f), -sin(-0.6f + t * 0.012f), r, -(y - 1.4f * gone) / r, 99, 1, 0.25f * beat + 0.6f * gone, 0xFFFFF6E4, gone * 0.98f);
        }
        if (t > 0 && t < 20) motes(m, x, y - r, z, 0.3f + r * 0.6f, 1.2f, frac(t / 10), 6, 5, PALE);
        float shade = smooth((t - 12) / 14) * (1 - smooth((t - 50) / 14));
        if (shade > 0) { float s = BIG * mix(2.1f, 1.35f, down); m.sign(SOFT, false, 0, 0.04f, Z, 0, 1, 0, s * 1.15f, 0, alpha(NIGHT, shade)); m.sign(SOFT, false, 0, 0.05f, Z, 0, 1, 0, s, 0, alpha(NIGHT, 0.8f * shade)); }
        if (hit > 0) {
            float o = settle(hit / 5), left = 1 - fall((t - 54) / 14);
            m.sign(CRACK, false, 0, 0.06f, Z, 0, 1, 0, 7.2f * ease(hit / 6), 0.4f, alpha(NIGHT, left)); m.sign(CRACK, true, 0, 0.07f, Z, 0, 1, 0, 6.4f * ease(hit / 6), 0.4f, alpha(GOLD, left * (1 - clamp(hit / 24))));
            if (left > 0) for (int k = 0; k < 12; k++) {                          // the ground bends in: its edge breaks up and leans outward
                float g = TAU * (k + 0.3f * rnd(k, 9)) / 12, q = 3.55f + 0.35f * rnd(k, 8), s = 1.5f + 0.5f * rnd(k, 7); Props.thing(m, KIT, k % 2 == 0 ? CHUNK0 : CHUNK1, cos(g) * q, 0.10f + s * 0.5f * (o - 1) - 1.2f * (1 - left), Z + sin(g) * q, cos(g) * 0.6f, 0.8f, sin(g) * 0.6f, -sin(g), 0, cos(g), s, -99, 99, 1, 0, WHITE, 0);
            }
            float e = hit / 26;
            if (e < 1) for (int k = 0; k < 9; k++) { float g = TAU * (k + 0.5f * rnd(k, 4)) / 9, q = 2.6f + (2.6f + 2.2f * rnd(k, 5)) * e, h = (9 + 5 * rnd(k, 6)) * e - 15 * e * e; if (h > -0.6f) tip(m, k % 2 == 0 ? CHUNK1 : CHUNK0, cos(g) * q, 0.6f + h, Z + sin(g) * q, 6 * e + k, 5 * e + k, g, (0.8f + 0.7f * rnd(k, 2)) * (1 - 0.35f * e), 0, WHITE, 0); }
            dust(m, 0, Z, 3.0f, 7.4f, 1.8f, hit / 30, 16, 1, DUST, 0.95f); dust(m, 0, Z, 2.4f, 4.4f, 1.5f, hit / 22, 10, 5, WHITE, 0.9f);
            if (hit < 16) for (int k = 0; k < 9; k++) { float g = TAU * (k + 0.3f + 0.4f * rnd(k, 12)) / 9, q = ease(hit / 14), l = (2.6f + 2.2f * rnd(k, 11)) * q, a = 1 - hit / 16; m.point(cos(g) * 3.4f, 0.1f, Z + sin(g) * 3.4f, 0.9f, alpha(SHADE, a)); m.point(cos(g) * (3.6f + 0.4f * l), 0.5f * l, Z + sin(g) * (3.6f + 0.4f * l), 1.2f, alpha(DUST, a)); m.point(cos(g) * (3.8f + 0.8f * l), l, Z + sin(g) * (3.8f + 0.8f * l), 1.0f, alpha(DUST, 0)); m.ribbon(SMOKE, false, 1, 0); }
        }
        if (gone > 0 && gone < 1) motes(m, 0, 0.8f, Z, 3.6f, 4.5f, gone, 20, 8, CREAM);
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Crownlight Sentence, ULTIMATE: her crown stands giant above her and its eight rays break off and strike as spears (76 ticks, lands at 26)
    private static void sentence(MagicMesh m, float t) {
        final float CY = 5.1f, S = 2.25f, L = 1.28f;
        float rise = smooth((t - 9) / 9), born = smooth((t - 9) / 8), off = smooth((t - 58) / 15), g0 = PI / 2 * rise;
        if (t < 40) m.sign(SOFT, false, 0, mix(2.0f, CY - 0.9f, rise), mix(-1.1f, 0, rise), 0, sin(g0), cos(g0), mix(3.7f, 5.4f, rise), 0, alpha(0xFF2A1208, 0.95f * clamp(t / 10) * (1 - clamp((t - 27) / 10))));      // dark behind the lines, for a bright day
        if (t < 40) m.sigil(SIGN_ECLIPSEB, 0, mix(2.0f, CY - 0.9f, rise), mix(-1.1f, 0, rise), 0, sin(g0), cos(g0), mix(2.1f, 3.3f, rise), 0.03f * t, 0.16f, clamp(t / 10), clamp((t - 27) / 10), 0xFFFFA83A, 0xFFFFE2A0);
        float bob = 0.10f * sin(t * 0.12f), tremble = t > 14 && t < 28 ? 0.03f * sin(t * 3.1f) : 0;
        if (born > 0 && off < 1) {
            Props.thing(m, KIT, CROWNLET, tremble, CY + bob + 1.2f * off, 0, 0, 1, 0, cos(0.15f), 0, -sin(0.15f), S * mix(0.75f, 1, born), -99, 99, 1, 0.85f * (1 - born) + 0.8f * off, 0xFFFFD880, Math.max(1 - born * 1.05f, off));
            m.halo(0, CY + 0.6f, 0, 2.6f, 3.6f, alpha(FIRE, 0.32f * born * (1 - off)));
        }
        for (int k = 0; k < 8; k++) {
            int order = k * 3 % 8;
            float g = TAU * k / 8 + 0.15f, dx = cos(g), dz = sin(g), far = k % 2 == 0 ? 5.0f : 8.4f, cut = 14 + 0.75f * order, strike = 23.2f + 0.7f * order, q = clamp((t - cut) / (strike - cut)), hit = t - strike;
            if (born <= 0) continue;
            float x, y, z, lean;                                                 // lean: 0 = its point up, half a turn = its point down
            if (q <= 0) { x = dx * 0.98f * S; z = dz * 0.98f * S; y = CY + bob + 0.10f * S + 3.35f * L; lean = 0.06f; }
            else { float o = smooth(q * 1.7f), f = fall((q - 0.55f) / 0.45f); x = dx * mix(mix(0.98f * S, far * 0.72f, o), far, f); z = dz * mix(mix(0.98f * S, far * 0.72f, o), far, f); y = mix(mix(CY + 0.1f * S + 3.35f * L, CY + 2.0f, o), -0.35f, f); lean = mix(0.06f, PI - 0.24f, o); }
            // the model's y axis runs from the point to the butt
            float ux = -sin(lean) * dx, uy = -cos(lean), uz = -sin(lean) * dz, shake = hit > 0 ? 0.10f * sin(hit * 2.6f) * (1 - clamp(hit / 9)) : 0;
            Props.thing(m, KIT, RAY, x + shake * dz, y, z - shake * dx, ux, uy, uz, -dz, 0, dx, L, -99, 99, 1, Math.max(0.85f * (1 - born), Math.max(0.35f * q * (1 - clamp(hit / 14)), 0.8f * off)), 0xFFFFD070, Math.max(1 - born * 1.05f, off));
            if (q > 0.5f && hit < 4) { m.point(x + ux * 1.5f, y + uy * 1.5f, z + uz * 1.5f, 0.5f, alpha(FIRE, 0)); m.point(x + ux * 4.2f, y + uy * 4.2f, z + uz * 4.2f, 0.55f, alpha(FIRE, 0.9f)); m.point(x + ux * 8, y + uy * 8, z + uz * 8, 0.12f, alpha(FIRE, 0)); m.ribbon(RIBBON, false, 1.3f, t * 0.12f); }
            if (hit > 0 && hit < 44) {                                           // the shaft of light it leaves standing, and the cut in the ground from her to it
                float a = clamp(hit / 1.5f) * (1 - smooth((hit - 14) / 28)), w = 0.55f + 0.5f * (1 - clamp(hit / 6));
                shaft(m, t, x, 10.5f, z, x, 0.02f, z, w * 0.8f, w * 1.1f, 0xFFF08A20, 0xFFFFDC90, a);
                float c = clamp(hit / 4), e = hit / 13;
                m.node(dx * 1.2f - dz * 0.05f, 0.05f, dz * 1.2f + dx * 0.05f, 0, 0, alpha(FIRE, 0)); m.node(dx * 1.2f + dz * 0.05f, 0.05f, dz * 1.2f - dx * 0.05f, 1, 0, alpha(FIRE, 0));
                m.node(dx * far * (1 - 0.6f * c) - dz * 0.5f, 0.05f, dz * far * (1 - 0.6f * c) + dx * 0.5f, 0, 0.5f, alpha(FIRE, a)); m.node(dx * far * (1 - 0.6f * c) + dz * 0.5f, 0.05f, dz * far * (1 - 0.6f * c) - dx * 0.5f, 1, 0.5f, alpha(FIRE, a));
                m.node(dx * far - dz * 0.8f, 0.05f, dz * far + dx * 0.8f, 0, 1, alpha(GOLD, a)); m.node(dx * far + dz * 0.8f, 0.05f, dz * far - dx * 0.8f, 1, 1, alpha(GOLD, a)); m.net(RIBBON, false, 2);
                if (e < 1) { dust(m, x, z, 0.3f, 1.7f, 0.65f, e, 5, k, 0xFFD8A868, 0.8f); m.sprite(SPARK, true, x, 0.6f, z, 2.0f * (1 - e), 0.4f, alpha(CREAM, 1 - e)); }
            }
            float h = settle((t - 27 - 0.6f * k) / 7) * (1 - smooth((t - 52 - k) / 10));
            if (h > 0.01f) {                                                     // between the spears a burning letter stands up
                float a = g + TAU / 16, r = 6.3f, lx = cos(a) * r, lz = sin(a) * r, ly = 0.35f + 0.10f * sin(t * 0.13f + k), s = 2.1f * h;
                m.facing(lx, 1, lz, V); m.halo(lx, ly + 0.8f, lz, 0.5f, 1.35f * h, alpha(FIRE, 0.55f));
                Props.thing(m, KIT, GLYPHS[k % 4], lx, ly, lz, 0, 1, 0, V[3], 0, V[5], s, -99, 99, 1, 0, GOLD, 0);
                for (int j = 0; j < 3; j++) { float b = frac(t * 0.07f + 0.37f * j + 0.2f * k); tongue(m, lx + V[3] * (j - 1) * 0.42f, 0.02f, lz + V[5] * (j - 1) * 0.42f, 0.10f * (j - 1), 0.55f + 0.7f * b, 0, 0.24f, h * (1 - b)); }
            }
        }
    }

    // ------------------------------------------------------------------ Coronal Throne, ULTIMATE: a black throne with a burning eclipse for its back rises behind her, fire curtains close, the steps breathe fire (84 ticks, lands at 22)
    private static void throne(MagicMesh m, float t) {
        final float Z = -2.1f, S = 1.22f, H = 5.6f * 1.22f;
        float up = settle((t - 1) / 16), off = fall((t - 70) / 13), y = H * (up - 1) - H * off, on = clamp((t - 8) / 10) * (1 - smooth((t - 66) / 12)), cy = 3.35f * S + y, cz = Z - 0.55f * S, veil = 1 - 0.7f * smooth((-m.eye(2) - 2.5f) / 2) * smooth((3.5f - Math.abs(m.eye(0)) + 0.35f * Math.abs(m.eye(2))) / 2);      // from behind the fire thins, so the throne and what stands before it can be seen
        if (up <= 0) return;
        rise(m, THRONE, 0, y, Z, 0, S, 0, WHITE, 0);
        if (t < 20) dust(m, 0, Z, 1.8f, 3.4f, 0.9f, t / 20, 12, 3, SHADE, 0.85f);
        if (on > 0) {                                                            // the corona burns round the eclipse, in the plane of the back
            for (int l = 0; l < 2; l++) {
                int n = 26;
                for (int j = 0; j < 4; j++) for (int k = 0; k <= n; k++) {
                    float g = TAU * k / n, wild = 0.5f + 0.3f * sin(g * 5 + t * 0.19f) + 0.2f * sin(g * 9 - t * 0.27f), r = S * (1.02f + (j / 3f) * (0.75f + 0.75f * wild) * (l == 0 ? 1.25f : 0.38f));
                    m.node(cos(g) * r, Math.max(0.05f, cy + sin(g) * r), cz + (l == 0 ? -0.17f : 0.17f) * S, k * 6f / n, j * 0.42f - t * 0.045f, alpha(l == 0 ? j == 0 ? 0xFFF0701A : RED : j < 2 ? GOLD : FIRE, on * (j == 3 ? 0 : j == 2 ? 0.7f : 1) * veil * (l == 0 ? 0.9f : 0.75f)));
                }
                m.net(FLAME, l == 1, n + 1);
            }
            m.halo(0, cy, cz, 1.5f, 3.6f, alpha(0xFFE05A14, 0.40f * on));
        }
        float draw = smooth((t - 6) / 15) * (1 - smooth((t - 64) / 12));
        if (draw > 0) for (int side = -1; side <= 1; side += 2) for (int l = 0; l < 2; l++) {      // the curtains of fire: they come from behind and close along both sides
            int n = 9;
            for (int j = 0; j < 5; j++) for (int k = 0; k <= n; k++) {
                float q = k / (float) n, h = j / 4f, g = mix(-2.55f, -2.55f + 2.75f * draw, q), r = 2.95f + 0.16f * sin(q * 17 + t * 0.16f + h) + 0.10f * h, tall = (3.3f + 0.45f * sin(q * 9 + t * 0.21f)) * (0.55f + 0.45f * draw) * (l == 0 ? 1.08f : 0.9f);
                float edge = Math.min(1, 6 * Math.min(q + 0.02f, 1.02f - q));
                m.node(side * sin(-g * 0.62f + 0.1f) * r * 1.05f, 0.02f + h * tall, -0.55f - cos(-g * 0.62f + 0.1f) * r * (g < 0 ? 0.95f : 1), q * 2.6f + 0.1f * sin(h * 4 + t * 0.1f), h * 0.9f + t * 0.055f, alpha(l == 0 ? blend(0xFFF06A14, RED, h) : blend(CREAM, FIRE, h * 1.5f), draw * veil * edge * (l == 0 ? 1 - 0.75f * h * h * h : (1 - h) * 0.85f)));
            }
            m.net(FLAME, l == 1, n + 1);
        }
        float b = (t - 20) / 15;
        if (b > 0 && b < 1) {                                                    // the breath from the steps: a low wall of fire that rolls out
            float o = ease(b), a = (1 - b * b) * clamp(b * 8), r = 1.6f + 3.6f * o, h = 1.7f * sin(PI * clamp(0.18f + 0.82f * b)) + 0.2f;
            for (int l = 0; l < 2; l++) {
                int n = 24;
                for (int j = 0; j < 4; j++) for (int k = 0; k <= n; k++) {
                    float g = -0.65f + (PI + 1.3f) * k / n, q = j / 3f, w = 1 + 0.05f * sin(g * 6 + t * 0.4f), high = h * (0.85f + 0.25f * sin(g * 7 + t * 0.5f) + 0.15f * sin(g * 13 - t * 0.3f)), R = (r + 0.75f * q * q - (l == 0 ? 0.12f : 0)) * w;
                    m.node(cos(g) * R, 0.03f + high * q * (l == 0 ? 1.25f : 0.8f), -0.4f + sin(g) * R, k * 9f / n, q * 0.8f + t * 0.08f, alpha(l == 0 ? blend(0xFFF87A18, RED, q) : blend(GOLD, FIRE, q * 1.4f), a * (l == 0 ? 1 - 0.85f * q * q : 0.75f * (1 - q)) * Math.min(1, 6 * Math.min(k, n - k) / (float) n)));
                }
                m.net(FLAME, l == 1, n + 1);
            }
            for (int k = 0; k < m.some(20, 9); k++) { float g = -0.55f + (PI + 1.1f) * (k + 0.5f * rnd(k, 2)) / 20, q = r * (0.92f + 0.2f * rnd(k, 3)), u = 0.7f + 0.6f * rnd(k, 5); tongue(m, cos(g) * q, 0.02f, -0.4f + sin(g) * q, cos(g) * 1.1f * u, h * (0.8f + 0.7f * rnd(k, 4)), sin(g) * 1.1f * u, 0.45f * u, 0.62f * a); }
        }
        for (int s = -1; s <= 1 && on > 0; s += 2) for (int k = 0; k < 2; k++) { float q = frac(t * 0.06f + 0.5f * k + 0.25f * s); tongue(m, s * 0.86f * S, Math.max(0.1f, 3.30f * S + y), cz, 0.12f * s * sin(t * 0.2f), 0.5f + 0.9f * q, 0, 0.30f, on * (1 - q)); }
        motes(m, 0, 0.3f, -0.8f, 3.0f, 4.0f, frac(t / 27) * (t < 78 && t > 8 ? 1 : 0), 10, (int) (t / 27), GOLD);
    }

    // ------------------------------------------------------------------ Diamond Ring, ULTIMATE: a giant ring turns its one stone downward, the last of the sun gathers in it and falls as one ray (70 ticks, lands at 30)
    private static void ring(MagicMesh m, float t) {
        final float Z = 8, CY = 7.3f, S = 2.45f;
        m.hold(Z);
        float born = ease((t - 1) / 11), off = smooth((t - 48) / 18), roll = PI + 2.3f * (1 - smooth((t - 3) / 20)) + 0.03f * sin(t * 0.1f), y = CY + 2.2f * (1 - born) + 0.08f * sin(t * 0.09f) + (t > 30 ? 0.35f * sin((t - 30) * 0.5f) * (1 - clamp((t - 30) / 12)) : 0), hit = t - 30, R = S * 0.93f;
        if (born <= 0) { m.hold(-1); return; }
        m.facing(0, y, Z, V);
        float hx = V[3], hz = V[5], l = Math.max(1e-3f, len(hx, 0, hz)), c = cos(roll), s = sin(roll), yaw = 0.45f * (1 - smooth((t - 3) / 20)); hx /= l; hz /= l;
        float ax = hx * cos(yaw) - hz * sin(yaw), az = hz * cos(yaw) + hx * sin(yaw), sx = -s * ax, sy = c, sz = -s * az;      // where the stone points
        float dark = smooth((t - 5) / 8) * (1 - off), slide = 1 - smooth((t - 6) / 19), glow = smooth((t - 6) / 12) * (1 - off), bx = V[0], by = V[1], bz = V[2];
        if (dark > 0.02f) {                                                      // inside the ring: the black moon, and behind it the sun, until only its burning edge is left
            float ox = 1.75f * R * slide, sr = R * 0.99f;
            m.halo(hx * ox * 0.6f, y + 0.5f * ox, Z + hz * ox * 0.6f, 3.2f, R * 1.95f, alpha(0xFFFF9A34, 0.55f * glow));
            float px = hx * ox * 0.85f - bx * 1.5f, py = y + ox * 0.55f - by * 1.5f, pz = Z + hz * ox * 0.85f - bz * 1.5f;
            if (slide > 0.02f) disc(m, px, py, pz, sr, alpha(0xFFFFF4C8, smooth((t - 5) / 6)), alpha(0xFFFFB03A, smooth((t - 5) / 6)));
            if (dark > 0.98f) m.orb(MOON, false, 0, y, Z, R, 0, 0xFF0C0914, EVEN, 24); else disc(m, 0, y, Z, R, alpha(0xFF0C0914, dark), alpha(0xFF1A0E14, dark));
            for (int q = 0; q < 2; q++) {
                int n = 28;
                for (int j = 0; j < 3; j++) for (int k = 0; k <= n; k++) { float g = TAU * k / n, w = 1 + (j / 2f) * (0.22f + 0.07f * sin(g * 5 + t * 0.12f) + 0.06f * sin(g * 8 - t * 0.17f)) * (q == 0 ? 1.7f : 0.8f), r = R * (0.95f + 0.24f * (j > 0 ? 1 : 0)) * w; m.node(hx * cos(g) * r + V[6] * sin(g) * r - bx * 0.6f, y + V[7] * sin(g) * r - by * 0.6f, Z + hz * cos(g) * r + V[8] * sin(g) * r - bz * 0.6f, k * 7f / n, j * 0.5f - t * 0.03f, alpha(q == 0 ? FIRE : CREAM, glow * (j == 2 ? 0 : 1) * (q == 0 ? 0.9f : 0.7f))); }
                m.net(FLAME, q == 1, n + 1);
            }
        }
        float fade = Math.max(1 - born * 1.05f, off), heat = 0.75f * (1 - born) + 0.7f * off + 0.2f * clamp((t - 22) / 7) * (1 - clamp(hit / 14));
        Props.thing(m, KIT, BAND, 0, y, Z, sx, sy, sz, c * ax, s, c * az, S, -99, 99, 1, heat, CREAM, fade);
        Props.thing(m, KIT, DIAMOND, 0, y, Z, sx, sy, sz, c * ax, s, c * az, S, -99, 99, 1, Math.max(heat, 0.5f * clamp((t - 20) / 8) * (1 - clamp(hit / 14))), WHITE, fade);
        float gx = sx * 1.5f * S, gy = y + sy * 1.5f * S, gz = Z + sz * 1.5f * S, bead = (float) Math.pow(clamp((t - 12) / 16), 1.8) * (1 - smooth((hit - 2) / 14));
        if (bead > 0.01f) { m.sprite(SPARK, true, gx, gy, gz, 5.2f * bead * (1 + 0.08f * sin(t * 1.7f)), 0, WHITE); m.sprite(SPARK, true, gx, gy, gz, 2.9f * bead, PI / 4, CREAM); m.halo(gx, gy, gz, 1.2f, 2.6f * bead, alpha(0xFFFF9A30, 0.6f)); m.light(gx, gy, gz, 1.3f * bead, GOLD, 1); }
        if (t > 14 && t < 30) for (int k = 0; k < 6; k++) { float g = TAU * k / 6 + 0.4f, q = frac(t * 0.075f + k * 0.31f), r = R * 1.08f, w = -PI / 2 + PI * (k % 2 == 0 ? 1 : -1) * (1 - q); m.point(hx * cos(w) * r - bx * -0.7f, y + sin(w) * r + by * 0.7f, Z + hz * cos(w) * r + bz * 0.7f, 0.16f * q, alpha(CREAM, q)); w += (k % 2 == 0 ? 0.35f : -0.35f); m.point(hx * cos(w) * r + bx * 0.7f, y + sin(w) * r + by * 0.7f, Z + hz * cos(w) * r + bz * 0.7f, 0.02f, 0); m.ribbon(RIBBON, true, 1, 0); }
        float ray = clamp((t - 28.4f) / 1.6f), a = ray * (1 - smooth((hit - 6) / 16));
        if (a > 0.01f) {
            float low = mix(gy, 0, ray), w = 0.35f + 0.55f * (1 - clamp(hit / 7));
            shaft(m, t, gx, gy + 0.4f, gz, 0, low, Z, w * 0.7f, w * 1.1f, 0xFFF08A24, CREAM, a);
            m.point(gx, gy, gz, w * 0.16f, alpha(WHITE, a)); m.point(0, low, Z, w * 0.30f, alpha(WHITE, a)); m.ribbon(SOFT, false, 0, 0.5f);
        }
        if (hit > 0 && hit < 34) {                                               // the wide star on the ground: eight long blades of light that stand up from it
            float o = ease(hit / 6), f = 1 - smooth((hit - 5) / 27);
            for (int k = 0; k < 8; k++) {
                float g = TAU * k / 8 + 0.2f, r = (k % 2 == 0 ? 8.8f : 5.4f) * o, w = (k % 2 == 0 ? 1.0f : 0.75f), h = (k % 2 == 0 ? 2.6f : 1.8f) * f * clamp(hit / 3), dx = cos(g), dz = sin(g);
                m.node(-dz * w, 0.05f, Z + dx * w, 0.5f, 0.5f, alpha(GOLD, f)); m.node(dz * w, 0.05f, Z - dx * w, 0.5f, 0.5f, alpha(GOLD, f)); m.node(dx * r, 0.05f, Z + dz * r, 0.5f, 0.5f, alpha(0xFFF07A1C, 0.25f * f)); m.node(dx * r, 0.05f, Z + dz * r, 0.5f, 0.5f, alpha(0xFFF07A1C, 0.25f * f)); m.net(SOFT, false, 2);
                for (int q = 0; q < 2; q++) { for (int j = 0; j <= 4; j++) { float d = r * j / 4f, up = h * (1 - j / 4f) * (1 - j / 4f) + 0.05f; m.node(dx * d, 0.03f, Z + dz * d, j * 0.4f - t * 0.06f, 0.02f, alpha(q == 0 ? 0xFFF59A30 : WHITE, f * (1 - 0.15f * j))); m.node(dx * d, 0.03f + up * (q == 0 ? 1.15f : 0.8f), Z + dz * d, j * 0.4f - t * 0.06f, 0.9f, alpha(q == 0 ? 0xFFF59A30 : WHITE, 0)); } m.net(q == 0 ? SOFT : FLAME, q == 1, 2); }
            }
            float e = hit / 12; if (e < 1) { m.sprite(SPARK, true, 0, 1.0f, Z, 5.0f * (1 - e) + 0.5f, 0, alpha(CREAM, 1 - e)); m.light(0, 0.8f, Z, 2.6f, GOLD, 0.6f * (1 - e)); }
            dust(m, 0, Z, 1.0f, 7.5f, 1.1f, hit / 24, 14, 2, 0xFFFFE2B0, 0.85f); motes(m, 0, 0.2f, Z, 6, 3.4f, hit / 34, 18, 6, CREAM);
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Day Given Back, ULTIMATE: a painted night door in the ceiling of the dark swings open and lets the noon out (78 ticks, lands at 26)
    private static final float[] DARKENED = {4.6f, 0, 3.6f, -4.8f, 0, 2.6f, 1.6f, 0, -5.4f};
    private static void day(MagicMesh m, float t) {
        final float Y = 7.4f, TILT = 1.02f;
        float born = ease((t - 1) / 10), off = smooth((t - 60) / 16), open = smooth((t - 11) / 14) * (1 - smooth((t - 58) / 12)), warm = clamp((t - 14) / 11) * (1 - smooth((t - 56) / 14)), jolt = t > 25 && t < 34 ? 0.05f * sin((t - 25) * 1.7f) : 0;
        if (born <= 0) return;
        m.facing(0, Y, 0, V);
        // the hatch leans a little toward whoever watches, so its painting is seen from the ground; x along your right
        float h = Math.max(1e-3f, len(V[3], 0, V[5])), hx = V[3] / h, hz = V[5] / h, fx = -hz, fz = hx, ct = cos(TILT), st = sin(TILT);      // f = toward the eye (level)
        if (V[0] * fx + V[2] * fz < 0) { fx = -fx; fz = -fz; }
        float ux = -fx * st, uy = ct, uz = -fz * st, s = 1.12f * mix(0.55f, 1, born), y = Y + 1.0f * (1 - born), fade = Math.max(1 - born * 1.05f, off), heat = 0.6f * (1 - born) + 0.7f * off;
        for (int k = 0; k < 6; k++) { float g = TAU * k / 6 + 0.02f * t, r = 2.6f, a = cos(g) * r * 1.25f, b = sin(g) * r; dark(m, hx * a - fx * ct * b, y + st * b, hz * a - fz * ct * b, 1.6f, 4.6f, alpha(0xFF0C0E34, 0.55f * born * (1 - off) * (1 - 0.6f * warm))); }      // the dark it stands in
        if (warm > 0) {                                                          // the noon behind it
            float zx = fx * ct, zy = -st * -1 * -1, zz = fz * ct;
            for (int i = 0; i < 2; i++) for (int k = 0; k < 2; k++) { float a = (k * 2 - 1) * 2.3f * s, b = (i * 2 - 1) * 2.45f * s; m.node(hx * a - fx * ct * b + ux * 0.2f, y + st * b * -1 * -1 * -1 + uy * 0.2f, hz * a - fz * ct * b + uz * 0.2f, (k * 63 + 0.5f) / 256f, (63.5f - i * 63) / 256f, alpha(WHITE, 1 - 0.0f * zx * zy * zz)); }
            m.net(KIT, false, 2);
        }
        Props.thing(m, KIT, HATCH, 0, y, 0, ux, uy, uz, hx, 0, hz, s, -99, 99, 1, heat, CREAM, fade);
        for (int side = -1; side <= 1; side += 2) {                              // side 1: the hinge on your left, x runs to the middle
            float a = 2.05f * open + jolt * side, c = cos(a), n = sin(a), dx = hx * side * c - ux * n, dy = -uy * n, dz = hz * side * c - uz * n, wx = ux * c + hx * side * n, wy = uy * c, wz = uz * c + hz * side * n, px = -hx * side * 2.28f * s + ux * 0.10f * s, pz = -hz * side * 2.28f * s + uz * 0.10f * s;
            Props.thing(m, KIT, WINGDOOR, px, y + uy * 0.10f * s, pz, wx, wy, wz, dx, dy, dz, s, -99, 99, 1, heat, CREAM, fade);
        }
        if (warm > 0.01f) {
            shaft(m, t, 0, y, 0, 0, 0.05f, 0, 2.0f, 3.0f, 0xFFFFC04E, 0xFFFFE2A0, 0.55f * warm);           // the warm light that pours out
            m.sign(SOFT, false, 0, 0.05f, 0, 0, 1, 0, 4.2f, 0, alpha(0xFFFFCC66, 0.75f * warm));
            for (int k = 0; k < 4; k++) {                                        // white clouds roll over the sill
                float e = clamp((t - 16 - 2 * k) / 40), w = k == 0 ? -1 : k == 1 ? -0.52f : k == 2 ? 0.60f : 1, o = ease(e) * 1.2f, cs = (k % 3 == 0 ? 1.1f : 0.85f) * smooth((t - 16 - 2 * k) / 9) * (1 - smooth((t - 58) / 13));
                if (cs > 0.02f) stand(m, CLOUDS, hx * w * (2.4f + 2.4f * o) + fx * (1.4f + 0.7f * o * (k % 2)), y - 0.75f - 0.55f * o + 0.35f * (k % 2), hz * w * (2.4f + 2.4f * o) + fz * (1.4f + 0.7f * o * (k % 2)), (float) Math.atan2(-hz, hx) + 0.5f * k, 0.72f * cs, 0.6f, 0xFFFFFCF4, 0);
                if (cs > 0.02f) for (int j = 0; j < 4; j++) { float w0 = w * (2.4f + 2.4f * o) + (j - 1.5f) * 0.50f * cs, f0 = 1.4f + 0.7f * o * (k % 2); puff(m, 1, hx * w0 + fx * (f0 + 0.6f), y - 0.75f - 0.55f * o + 0.35f * (k % 2) + (j % 2 == 0 ? -0.12f : 0.24f) * cs, hz * w0 + fz * (f0 + 0.6f), 0.68f * cs, j + 0.02f * t, j % 2 == 0 ? 0xFFFFF0D8 : 0xFFFFFFFF, 0.9f); }
            }
        }
        int n = spots(m, DARKENED);
        for (int a = -1; a < n; a++) {                                           // a shaft of daylight on every ally
            float x = a < 0 ? 0 : spot(m, DARKENED, a, 0), fy = a < 0 ? 0 : spot(m, DARKENED, a, 1), z = a < 0 ? 0 : spot(m, DARKENED, a, 2), q = smooth((t - 20 - (a + 1)) / 5), on = q * (1 - smooth((t - 56) / 13));
            if (on <= 0.01f) continue;
            if (a >= 0) shaft(m, t, x * 0.10f, y - 0.3f, z * 0.10f, mix(x * 0.1f, x, q), mix(y - 0.3f, fy + 0.05f, q), mix(z * 0.1f, z, q), 0.45f, 1.0f, 0xFFFFB63E, 0xFFFFEFC0, on);
            m.sign(SOFT, false, x, fy + 0.06f, z, 0, 1, 0, 1.7f, 0, alpha(0xFFFFD87A, 0.95f * on)); motes(m, x, fy + 0.1f, z, 0.8f, 2.4f, (t - 24 - a) / 32, 6, 60 + a, CREAM);
        }
        for (int k = 0; k < 3; k++) {                                            // three doves of light fly out of it and circle down
            float e = (t - 19 - 3 * k) / 46; if (e <= 0 || e >= 1) continue;
            dove(m, k, e); float x = P[0], py = P[1], z = P[2]; dove(m, k, e + 0.01f);
            float dx = P[0] - x, dy = P[1] - py, dz = P[2] - z, l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float g = Math.max(1e-3f, len(dx, 0, dz)), bx = dz / g, bz = -dx / g, vx = dy * bz, vy = dz * bx - dx * bz, vz = -dy * bx, sc = 1.35f * clamp(e * 7) * (1 - smooth((e - 0.88f) / 0.12f)), beat = 0.55f * sin(t * 0.95f + 2 * k) + 0.15f;      // side = up x forward
            m.halo(x, py, z, 0.6f, 1.1f * sc, alpha(0xFFFFC860, 0.6f));
            Props.thing(m, KIT, DOVE, x, py, z, vx, vy, vz, bx, 0, bz, sc, -99, 99, 1, 0.5f, WHITE, 0);
            for (int w = -1; w <= 1; w += 2) { float c = cos(beat), v = sin(beat) * w; Props.thing(m, KIT, w > 0 ? WING_L : WING_R, x + vx * 0.10f * sc, py + vy * 0.10f * sc, z + vz * 0.10f * sc, vx * c - bx * v, vy * c, vz * c - bz * v, bx * c + vx * v, vy * v, bz * c + vz * v, sc, -99, 99, 1, 0.5f, WHITE, 0); }
            for (int j = 0; j <= 7; j++) { dove(m, k, Math.max(0, e - 0.022f * j)); m.point(P[0], P[1] - 0.05f, P[2], 0.20f * (1 - j / 8f), alpha(0xFFFFDC90, 0.8f * (1 - j / 7f))); } m.ribbon(RIBBON, false, 1, -t * 0.04f);
        }
    }
    private static void dove(MagicMesh m, int k, float e) { float g = 2.1f * k + 0.6f + 4.4f * e, r = 1.0f + 4.6f * ease(e); P[0] = cos(g) * r; P[1] = 6.6f - 3.6f * smooth(e * 1.2f) + 0.35f * sin(e * 14 + k) + 0.5f * k; P[2] = sin(g) * r; }

    // ------------------------------------------------------------------ Two Skies Collide, ULTIMATE: half a day and half a night stand up, twisted like the halves of a yin and yang, and slam together (84 ticks, lands at 34)
    /** Which way they come from (a third of the way between the caster's side and his front), so that from behind, from the side and from between both are seen. */
    private static final float NX = 0.8290f, NZ = 0.5592f;
    /** A point of a half as eclipseb_fix2.py shapes it: {@code e} its height as an angle, {@code a} the way round (a quarter to each side is the seam), {@code r} how far out, {@code gap} from the spot. */
    private static void dome(int side, float e, float a, float r, float gap) {
        a += 0.7f * (sin(e) - 0.5f); float x = side * (gap + cos(a) * cos(e) * r), z = side * sin(a) * cos(e) * r; P[0] = x * NX - z * NZ; P[1] = Math.max(0.05f, sin(e) * r * 1.04f); P[2] = 8 + x * NZ + z * NX;
    }
    private static final float[] EYE = new float[10];
    private static final int[] DAYSKY = {0xFFFFF3D2, 0xFFBFE4FF, 0xFF62B4F6, 0xFF2A7FE0, 0xFF1C5FC4}, NIGHTSKY = {0xFF9A4FC0, 0xFF55349E, 0xFF2A2478, 0xFF141650, 0xFF0A0B30};
    /** One half of the dome as a clear sky you can look through: its colours run from the horizon to the top, it is thicker along its outline, and it carries its own clouds, or its stars and the milky way. At most 340 faces with its edge. */
    private static void sky(MagicMesh m, float t, int side, float gap, float y, float r, float on, float lit, float late) {
        if (on <= 0.02f) return;
        final float HALF = PI / 2; int[] c = side < 0 ? DAYSKY : NIGHTSKY; int E = 8, A = m.some(14, 8);
        for (int l = 0; l < 2; l++) {                                            // the body, then the light along its outline
            for (int i = 0; i <= E; i++) for (int k = 0; k <= A; k++) {
                float e = HALF * i / E, g = 4f * i / E, a = -HALF + PI * k / A; int q = Math.min(3, (int) g); dome(side, e, a, r, gap); float X = P[0], Y = P[1] + y, Z = P[2], ox = X - side * gap * NX, oz = Z - 8 - side * gap * NZ, oy = P[1], vx = m.eye(0) - X, vy = m.eye(1) - Y, vz = m.eye(2) - Z;
                float f = Math.abs(ox * vx + oy * vy + oz * vz) / Math.max(0.01f, r * (float) Math.sqrt(vx * vx + vy * vy + vz * vz)), rim = (1 - Math.min(1, f)) * (1 - Math.min(1, f)), low = clamp(Y / 0.5f);
                m.node(X, Math.max(0.02f, Y), Z, 0.5f, 0.5f, l == 0 ? alpha(blend(c[q], c[q + 1], g - q), on * low * (0.66f + 0.30f * rim)) : alpha(side < 0 ? 0xFFCFEFFF : 0xFFA98CFF, on * low * (0.75f * rim + 0.10f * lit)));
            }
            m.net(SOFT, l == 1, A + 1);
        }
        for (int l = 0; l < 2; l++) {                                            // the cut edge glows
            for (int k = 0; k <= 24; k++) { float g = k / 12f - 1; dome(side, HALF * (1 - Math.abs(g)), g < 0 ? -HALF : HALF, r, gap); m.point(P[0], Math.max(0.05f, P[1] + y), P[2], l == 0 ? 0.30f : 0.09f, alpha(l == 0 ? side < 0 ? 0xFFFFC65A : 0xFF7F6CFF : WHITE, on * (l == 0 ? 0.6f : 0.95f))); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
        if (side < 0) for (int k = 0, n = m.some(9, 5); k < n; k++) {            // heaps of cloud sail over the day
            float a = -1.35f + 2.7f * frac(rnd(k, 51) + t * 0.0035f), e = 0.22f + 0.75f * rnd(k, 52), end = clamp((1.35f - Math.abs(a)) * 4), h = (0.75f + 0.55f * rnd(k, 53)) * smooth((t - late - 3 - k * 0.4f) / 6); dome(side, e, a, r * 1.02f, gap);
            float X = P[0], Y = P[1] + y, Z = P[2]; for (int j = -1; j < 2; j++) { dome(side, e - 0.03f * Math.abs(j), a + 0.13f * j, r * 1.02f, gap); m.sprite(CLOUD, false, P[0], P[1] + y - 0.12f, P[2], h * (j == 0 ? 1f : 0.72f), j * 0.3f, alpha(0xFF9CC4EC, 0.5f * on * end)); m.sprite(CLOUD, false, P[0], P[1] + y, P[2], h * (j == 0 ? 0.95f : 0.66f), j * 0.3f, alpha(WHITE, on * end)); }
        } else {
            for (int l = 0; l < 2; l++) { for (int k = 0; k <= 14; k++) { float s = k / 14f; dome(side, 0.10f + 1.05f * sin(PI * s * 0.93f), -1.30f + 2.5f * s, r * 1.01f, gap); m.point(P[0], P[1] + y, P[2], (l == 0 ? 1.15f : 0.75f) * (0.5f + 0.5f * sin(PI * s)), alpha(l == 0 ? 0xFF7C5CE0 : 0xFFE6D8FF, on * sin(PI * s) * (l == 0 ? 0.55f : 0.9f))); } m.ribbon(l == 0 ? SOFT : MILKY, true, l == 0 ? 0 : 1, l == 0 ? 0.5f : 0.1f); }
            for (int k = 0, n = m.some(26, 12); k < n; k++) { float a = -1.45f + 2.9f * rnd(k, 54), e = 0.10f + 1.25f * rnd(k, 55), tw = 0.55f + 0.45f * sin(t * 0.35f + k * 2.1f); dome(side, e, a, r * 1.02f, gap); m.sprite(SPARK, true, P[0], P[1] + y, P[2], (0.22f + 0.38f * rnd(k, 56)) * (0.7f + 0.5f * tw), k, alpha(k % 4 == 0 ? CREAM : PALE, on * tw * smooth((t - late - 2 - k * 0.25f) / 4))); }
        }
    }
    private static void skies(MagicMesh m, float t) {
        final float Z = 8, R = 6.0f, H = 9.2f, HALF = PI / 2;
        m.hold(Z);
        float back = smooth((t - 16) / 7), rush = fall((t - 23) / 11), hit = t - 34, gap = (8.4f + 1.5f * back) * (1 - rush), grind = hit > 0 ? 1 - smooth((hit - 14) / 6) : 0, gone = smooth((t - 58) / 21);
        if (hit > 0) gap = 0.35f * sin(PI * clamp(hit / 5)) * (1 - clamp(hit / 7));
        for (int side = -1; side <= 1; side += 2) {
            float late = side < 0 ? 0.8f : 3.6f, up = settle((t - late) / 12.5f), glow = smooth((t - late) / 7) * (1 - smooth((t - 33) / 6));
            if (t <= late || gone >= 1) continue;
            float x = side * gap, y = H * (up - 1), lean = side * (0.20f * back * (1 - rush) - 0.05f * grind * sin(t * 1.1f)), wob = grind * 0.05f * side * sin(t * 0.9f), c = cos(lean), s = sin(lean), ca = cos(wob), sa = -sin(wob);
            // the light of its hour lies on the grass before it, as far as the middle: noon here, night there
            for (int j = 0; j < 2; j++) m.sign(SOFT, false, side * (gap * 0.55f + 1.2f) * NX, 0.04f + 0.01f * j, Z + side * (gap * 0.55f + 1.2f) * NZ, 0, 1, 0, 6.6f - 1.4f * j, 0.4f, alpha(side < 0 ? j == 0 ? 0xFFFFD25A : 0xFFFFF0B0 : j == 0 ? 0xFF120A3C : 0xFF1C1464, (side < 0 ? 0.70f : 0.90f) * glow));
            sky(m, t, side, gap, y, R, clamp(up * 1.2f) * (1 - gone), glow + 0.8f * grind, late);
            dome(side, 0.98f, 0, R * 1.14f, gap); float shine = span(t, late + 9, late + 13, 30, 38) + 0.5f * grind;                       // its sun, its moon
            if (up > 0.2f && gone < 1) {                                          // the sun of the one half, the moon of the other: both stand on the sky's skin, high up
                float X = P[0], Y0 = P[1] + y, Z0 = P[2], on = smooth((up - 0.2f) / 0.5f) * (1 - gone);
                m.halo(X, Y0, Z0, 0.8f, side < 0 ? 4.2f : 3.2f, alpha(side < 0 ? 0xFFFFB43A : 0xFF8FA8FF, (0.45f + 0.4f * shine) * on));
                if (side < 0) { m.facing(X, Y0, Z0, EYE); for (int k = 0; k < 14; k++) { float a = k * 0.4488f + t * 0.015f, l = (k % 2 == 0 ? 2.5f : 1.8f) * (1 + 0.12f * sin(t * 0.3f + k)) * on, u = cos(a), v = sin(a), gx = EYE[3] * u + EYE[6] * v, gy = EYE[7] * v, gz = EYE[5] * u + EYE[8] * v; m.streak(STREAK, true, X + gx * 0.6f, Y0 + gy * 0.6f, Z0 + gz * 0.6f, gx * l, gy * l, gz * l, 0.42f, alpha(0xFFFFD070, 0.95f * on), alpha(0xFFFF9A2A, 0)); } m.sprite(SOFT, false, X, Y0, Z0, 1.15f, 0, alpha(0xFFFFC23C, on)); m.sprite(SOFT, true, X, Y0, Z0, 1.05f, 0, alpha(CREAM, on)); m.sprite(SOFT, true, X, Y0, Z0, 0.6f, 0, alpha(WHITE, on)); }
                else { m.facing(X, Y0, Z0, EYE); m.lamp(EYE[3] * 0.92f + EYE[0] * 0.10f, 0.35f, EYE[5] * 0.92f + EYE[2] * 0.10f, 0.12f, 0xFF2B2866); m.orb(MOON, false, X, Y0, Z0, 1.05f * on, 0.4f, 0xFFF4F1FF, LAMP, 16); }
                m.sprite(SPARK, true, X, Y0, Z0, 3.0f * span(t, late + 10, late + 13, late + 14, late + 19), 0.2f, side < 0 ? CREAM : PALE);
            }
            if (t < late + 17) dust(m, (x + side * 2.5f) * NX, Z + (x + side * 2.5f) * NZ, 2.0f, 5.6f, 1.1f, (t - late) / 17, 10, side + 3, side < 0 ? 0xFFE8CFA0 : SHADE, 0.8f);
            for (int k = 0, n = m.some(9, 5); k < n && t < 34; k++) {             // small clouds drift out of the day, stars out of the night, faster when they rush
                float q = frac(t * 0.03f + rnd(k, 21) + side), d = side * (gap + 2.0f - 4.5f * q), w = (rnd(k, 22) - 0.5f) * 8.5f, h = 0.9f + 4.6f * rnd(k, 23), on = sin(PI * q) * smooth((t - late - 7) / 6) * (1 - rush);
                float px = d * NX - w * NZ, pz = Z + d * NZ + w * NX; if (side < 0) m.sprite(CLOUD, false, px, h, pz, 0.75f + 0.5f * rnd(k, 24), k, alpha(WHITE, 0.92f * on)); else { m.sprite(SOFT, false, px, h, pz, 0.55f, 0, alpha(0xFF1A1050, 0.85f * on)); m.sprite(SPARK, true, px, h, pz, 0.45f + 0.35f * rnd(k, 24), k, alpha(k % 3 == 0 ? CREAM : PALE, on)); }
            }
            float split = clamp((t - 47) / 9) * (1 - gone);
            if (split > 0) for (int k = 0; k < 6; k++) {                         // cracks run from the seam over both skies, in long soft bends
                float e0 = 0.22f + 0.36f * (k % 3), from = k < 3 ? -HALF : HALF;
                for (int j = 0; j <= 6; j++) { float q = Math.min(j / 6f, split); dome(side, e0 + 0.16f * sin(q * 3.4f + k * 2.3f), from * (1 - 0.72f * q), R * 1.02f, gap); m.point(P[0], P[1], P[2], 0.34f * (1 - j / 6f) + 0.02f, alpha(side < 0 ? 0xFFFFE08A : 0xFFFF9CD0, 1)); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
        float pull = clamp((t - 20) / 6) * (1 - clamp((t - 34) / 3));
        if (pull > 0) for (int k = 0; k < m.some(16, 8); k++) {                  // everything between is dragged to the seam: long folds of dust and light over the ground
            float q = frac(t * 0.075f + rnd(k, 1)), side = k % 2 == 0 ? -1 : 1, w = (rnd(k, 2) - 0.5f) * 9.5f, d = side * mix(gap * 0.6f + 2.6f, 0.2f, q * q), a = pull * sin(PI * q);
            for (int j = 0; j <= 4; j++) { float e = d + side * j * 1.1f, v = w + 0.1f * j; m.point(e * NX - v * NZ, 0.45f + 0.9f * rnd(k, 3) + 0.20f * sin(j * 1.3f + t * 0.3f + k), Z + e * NZ + v * NX, 0.50f * (1 - j / 5f) + 0.05f, alpha(side < 0 ? 0xFFFFC46A : 0xFF6A58D8, a * (1 - j / 4f))); }
            m.ribbon(RIBBON, false, 1, -t * 0.05f);
        }
        if (hit > 0 && grind + 1 - gone > 0.02f) {                               // the seam burns with the colours of dawn, winding over the dome from one foot to the other
            float a = Math.max(grind, 0.6f * (1 - gone)) * clamp(hit);
            for (int l = 0; l < 3; l++) {
                for (int k = 0; k <= 24; k++) { float g = k / 12f - 1, w = 1 + 0.22f * sin(k * 0.9f + t * 0.9f); dome(1, HALF * (1 - Math.abs(g)), g < 0 ? -HALF : HALF, R * (1.02f + 0.01f * l), 0.10f * sin(k * 0.8f + t * 0.7f) * grind); m.point(P[0], P[1], P[2], (l == 0 ? 0.85f : l == 1 ? 0.42f : 0.13f) * w * (0.35f + 0.65f * grind), alpha(l == 0 ? 0xFFFF6A5A : l == 1 ? 0xFFFFB648 : 0xFFFFE9A8, a * (l == 2 ? 0.8f : 1))); }
                m.ribbon(l < 2 ? SOFT : RIBBON, l == 2, l < 2 ? 0 : 5, l < 2 ? 0.5f : t * 0.10f);
            }
            for (int k = 0; k < m.some(18, 9) && grind > 0; k++) {               // sparks that the edges strike from each other
                float q = frac(t * 0.10f + rnd(k, 4)), g = 2 * rnd(k + 17 * (int) (t * 0.10f + rnd(k, 4)), 5) - 1, on = grind * (1 - q * q) * clamp(q * 8); dome(1, HALF * (1 - Math.abs(g)) * 0.94f + 0.05f, g < 0 ? -HALF : HALF, 1, 0);
                float ox = P[0], oy = P[1], oz = P[2] - Z, r = R * (1.03f + 0.36f * q), side = (k % 2 == 0 ? -1 : 1) * 1.6f * q, x = ox * r + side * NX, y = oy * r - 1.4f * q * q, z = Z + oz * r + side * NZ, vx = ox * 0.8f + 0.4f * side * NX, vy = oy * 0.6f - 0.9f * q, vz = oz * 0.8f + 0.4f * side * NZ; int c = alpha(k % 3 == 0 ? 0xFFFF7A70 : 0xFFFFC04A, on);
                m.point(x, y, z, 0.05f, alpha(c, 0)); m.point(x + vx * 0.7f, y + vy * 0.7f, z + vz * 0.7f, 0.17f, c); m.point(x + vx, y + vy, z + vz, 0.04f, alpha(c, 0)); m.ribbon(SOFT, false, 0, 0.5f);
            }
            float e = hit / 22;
            if (e < 1) { dust(m, 0, Z, 5.8f, 10.6f, 1.25f, e, 22, 9, 0xFFE8CBA6, 0.75f); m.light(NZ * R * 1.1f, 1.2f, Z - NX * R * 1.1f, 2.4f, 0xFFFFA050, 0.8f * (1 - e)); m.sprite(SPARK, true, 0, R * 1.08f, Z, 4.6f * (1 - e), 0, alpha(CREAM, 1 - e)); }
        }
        if (gone > 0 && gone < 1) motes(m, 0, 1.0f, Z, 6, 5.0f, gone, 26, 12, 0xFFFFD8A0);
        m.hold(-1);
    }
}
