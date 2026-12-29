package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.LightSpells.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Lumiere's own pages of Light Magic. He gives light: it is carried in his hands, set over his head, passed to friends; and it reaches everybody. */
final class LightLamps extends MagicArt {
    private static final String[] PAGES = {"lamp_of_avior", "avior_lamp", "protecting_light"};
    private static final PaintFigure DWELLER = new PaintFigure("light_dweller", KIT);
    private static final float[] SUN = {0, 0.62f, 0.67f, 0.70f, 0.86f};
    private static final int[] SUN_C = {WHITE, WHITE, 0xFFFFF3CF, GOLD, GOLD & 0xFFFFFF};
    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.47f; if (spell == 1) thrown(m, t, dur, len, p / 1.5f); else return false; return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        G = 0.03f; if (spell == 0) lamp(m, t, dur, r); else if (spell == 2) guard(m, t, dur, r); else return false; return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        G = -0.97f; if (spell == 1) { off(m, 0, 0, 0, t + 0.3f, dur, p); return true; } if (spell == 2) { shield(m, t, dur); return true; } return false;
    }
    /** Seen with his own eyes: the eye is where the hand frame begins. */
    private static boolean own(MagicMesh m, float up) { return Math.abs(m.eye(0)) < 0.9f && Math.abs(m.eye(1) - up) < 0.9f && Math.abs(m.eye(2)) < 0.9f; }

    /** A white sun: a clean white heart that ends in thin gold, a shine round it that falls off soon, and long thin soft rays of every length that breathe slowly. */
    private static void flare(MagicMesh m, float x, float y, float z, float r, float t, int n, float left, int salt) {
        if (r <= 0.02f || left <= 0) return; m.facing(x, y, z, SEE); final float[] at = SUN; final int[] c = SUN_C;
        m.halo(x, y, z, 0.5f * r, 2.7f * r, alpha(GLOW, 0.30f * left));
        for (int i = 0; i < n; i++) {
            float a = TAU * (i + 0.8f * rnd(i, salt)) / n + 0.01f * t * (i % 2 == 0 ? 1 : -1), q = rnd(i, salt + 1), R = r * (1.1f + 3.6f * q * q * q) * (0.92f + 0.10f * sin(t * 0.7f + i * 2)) * (0.4f + 0.6f * left), w = r * (0.05f + 0.07f * rnd(i, salt + 3)), C = cos(a), S = sin(a), b = 0.45f * r;
            for (int k = 0; k < 2; k++) { float d = k == 0 ? b : R; m.point(x + SEE[3] * C * d + SEE[6] * S * d, Math.max(G + 0.02f, y + SEE[7] * S * d), z + SEE[5] * C * d + SEE[8] * S * d, k == 0 ? w : 0.25f * w, alpha(k == 0 ? WHITE : LEMON, k == 0 ? left : 0)); } m.ribbon(SOFT, true, 0, 0.5f);
        }
        for (int i = 0; i <= 24; i++) for (int k = 0; k < 5; k++) { float a = TAU * i / 24, d = r * at[k] * (float) Math.sqrt(left); corner(m, x, y, z, cos(a) * d, sin(a) * d, 0.05f, k == 4 ? c[k] : c[k]); } m.net(SOFT, false, 5);
    }
    /** Light over the ground from one place: long soft rays that thin out. */
    private static void rays(MagicMesh m, float x, float z, float r, float on, float turn, int n, int salt) {
        if (on <= 0.01f) return;
        for (int i = 0; i < n; i++) { float a = TAU * (i + 0.7f * rnd(i, salt)) / n + turn, w = (0.45f + 0.8f * rnd(i, salt + 1)) * PI / n, R = r * (0.45f + 0.55f * rnd(i, salt + 2)); for (int q = 0; q <= 3; q++) { float f = q / 3f, d = R * f, v = w * (1 - 0.35f * f); int k = alpha(blend(HOT, LEMON, f), 0.40f * on * (1 - f) * (1 - f)), k0 = alpha(k, 0); m.node(x + cos(a - v) * d, G + 0.006f, z + sin(a - v) * d, .5f, .5f, k0); m.node(x + cos(a) * d, G + 0.006f, z + sin(a) * d, .5f, .5f, k); m.node(x + cos(a + v) * d, G + 0.006f, z + sin(a + v) * d, .5f, .5f, k0); } m.net(SOFT, true, 3); }
    }

    // ------------------------------------------------------------------ The Clover Bow: a bow taller than he is, he draws it with his whole body, steps on the arrow and is gone; the arrow is where he is
    private static final float LOOSE = 16, HITS = 20;
    private static void splash(MagicMesh m, float x, float y, float z, float r, float e, float dur, int n, int salt, int a, int b) { LightPatry.splash(m, x, y, z, r, e, dur, n, salt, a, b); }

    // ------------------------------------------------------------------ Lamp of Avior, Gloria: the light over his head swells in jerks until the world is only black and white, then it goes off
    private static final float OFF = 26;
    private static final float[] JERK = {1, 6, 10.5f, 14.5f, 18, 21, 23.5f};
    private static void lamp(MagicMesh m, float t, float dur, float r) {
        boolean own = own(m, 1.62f); float X = own ? 7.5f : 0, Y = own ? 5.0f : 4.5f, R = 0; for (int i = 0; i < JERK.length; i++) { float e = t - JERK[i]; if (e > 0) R += (0.13f + 0.035f * i) * (ease(e / 1.6f) + 0.7f * (float) Math.exp(-e * 0.8f) * smooth(e * 2)); }
        float suck = smooth((t - OFF + 2) / 1.8f), e = t - OFF; R *= 1 - 0.75f * suck; if (own) R *= 1.15f;
        if (e < 0) {
            flare(m, X, Y, 0, R, t, 30, 1, 901); float on = clamp(R * 0.9f) * (1 - 0.8f * suck); rays(m, X, 0, 9 * clamp(R + 0.2f), on, 0.35f * (int) (t * 0.5f) % 0.7f, 26, 905);
            for (int i = 0, n = m.some(30, 12); i < n; i++) { float q = frac(t * 0.11f + rnd(i, 911)), a = TAU * rnd(i, 912), d = (1 - ease(q)) * (3.5f + 3 * rnd(i, 913)); m.streak(SPARK, true, X + cos(a) * d * 0.9f, Math.max(G, Y + (rnd(i, 914) - 0.65f) * d), sin(a) * d, -cos(a) * 0.5f * q, 0, -sin(a) * 0.5f * q, 0.05f, alpha(LEMON, 0), alpha(i % 3 == 0 ? HOT : LEMON, q)); }
            for (int i = 0, n = m.some(22, 8); i < n; i++) { float a = TAU * rnd(i, 915), d = 1.5f + 6 * rnd(i, 916), h = frac(t * 0.03f + rnd(i, 917)); chip(m, cos(a) * d, G + 2.2f * h * on, sin(a) * d, 0.09f * on * (1 - h), i + t * 0.1f, i, WHITE, GOLD); }   // grit lifts off the ground
            return;
        }
        float left = 1 - smooth((e - 7) / 7); rays(m, X, 0, r * 1.05f * ease(e / 2.2f), smooth(e * 3) * (1 - smooth((e - 5) / 8)), 0, 38, 921);
        flare(m, X, Y, 0, (0.5f + 2.1f * ease(e / 1.5f)) * (1 - 0.45f * smooth(e / 9)), t, 36, left, 931);
        for (int k = 0; k < 2; k++) front(m, 0, e - 6 * k, r * (k == 0 ? 1 : 0.72f), k == 0 ? 1 : 0.55f, 941 + k * 20);
        for (int i = 0; i < 11; i++) { float a = TAU * (i + 0.7f * rnd(i, 981)) / 11, d0 = r * (0.10f + 0.25f * rnd(i, 982)), d1 = r * (0.45f + 0.5f * rnd(i, 983)); float go = ease((e - 1.2f * d0 / r) / 3), gone = smooth((e - 6) / 8); for (int o = 0; o < 2; o++) for (int q = 0; q <= 5; q++) { float f = mix(gone, go, q / 5f), d = mix(d0, d1, f), w = (o == 0 ? 0.055f : 0.034f) * (1 - gone) * (float) Math.pow(sin(PI * (0.02f + 0.96f * q / 5f)), 0.7f); if (go <= gone) break; for (int c = -1; c <= 1; c += 2) m.node(cos(a) * d - c * w * sin(a), G + 0.02f + 0.01f * o, sin(a) * d + c * w * cos(a), .5f, .5f, o == 0 ? GOLD : WHITE); if (q == 5) m.net(SOFT, false, 2); } }
        for (int i = 0, n = m.some(34, 14); i < n; i++) { float q = clamp((e - 4 - 4 * rnd(i, 991)) / 9), a = TAU * rnd(i, 992), d = 2.4f * rnd(i, 993); if (q > 0 && q < 1) chip(m, X + cos(a) * d, Math.max(G + 0.05f, Y + 1.2f * rnd(i, 994) - 5 * q * q), sin(a) * d, 0.16f * (1 - 0.6f * q), i + t * 0.3f, i, i % 3 == 0 ? SKY : WHITE, GOLD); }
    }
    /** The front of it runs over the ground: one ring of white light with a gold edge, a low soft veil that stands on it, long thin rays that shoot up out of it, dust in front. */
    private static void front(MagicMesh m, float x0, float e, float r, float high, int salt) {
        float f = ease(e / 5.5f), left = 1 - smooth((e - 1.5f) / 4.5f), R = r * f; if (e <= 0 || left <= 0) return; int c40 = 40;
        for (int o = 0; o < 2; o++) { float w = (0.16f + 0.34f * f) * left * high * (o == 0 ? 1 : 0.74f); for (int i = 0; i <= c40; i++) { float a = TAU * i / c40, d = R * (1 + 0.012f * sin(a * 5 + salt)); for (int c = -1; c <= 1; c += 2) m.node(x0 + cos(a) * (d + c * w), G + 0.02f + 0.01f * o, sin(a) * (d + c * w), .5f, .5f, o == 0 ? GOLD : WHITE); } m.net(SOFT, false, 2); }
        for (int i = 0; i <= c40; i++) { float a = TAU * i / c40, d = R * (1 + 0.012f * sin(a * 5 + salt)), h = high * (1.5f + 0.35f * sin(a * 3 + salt) + 0.25f * sin(a * 7)) * (0.5f + 0.5f * left); for (int q = 0; q < 4; q++) { float g = q / 3f; m.node(x0 + cos(a) * (d + 0.35f * h * g * g), G + 0.03f + h * g * g, sin(a) * (d + 0.35f * h * g * g), .5f, .5f, alpha(blend(WHITE, GLOW, g), left * (1 - g) * (1 - 0.6f * g))); } } m.net(SOFT, true, 4);
        for (int i = 0; i < 40; i++) { float a = TAU * (i + 0.8f * rnd(i, salt)) / 40, h = high * (1 + 4.5f * rnd(i, salt + 2) * rnd(i, salt + 3)) * left, C = cos(a), S = sin(a); m.streak(SOFT, true, x0 + C * R, G + 0.05f, S * R, C * 0.3f * h, h, S * 0.3f * h, 0.05f + 0.07f * rnd(i, salt + 4), alpha(WHITE, 0.95f * left), alpha(LEMON, 0)); }
        for (int i = 0, n = m.some(30, 12); i < n; i++) { float a = TAU * rnd(i, salt + 6), d = R * (0.85f + 0.3f * rnd(i, salt + 7)); dust(m, x0 + cos(a) * d, G + 0.3f + 0.7f * rnd(i, salt + 8), sin(a) * d, 0.4f + 0.7f * rnd(i, salt + 9), i, 0.35f * left); }
    }

    // ------------------------------------------------------------------ Lamp of Avior: the small one, set on the palm and thrown
    private static final float THROW = 8.5f, BANG = 15;
    private static void thrown(MagicMesh m, float t, float dur, float len, float p) {
        boolean own = own(m, 0); float R = 0; for (int i = 0; i < 4; i++) { float e = t - 0.5f - 1.7f * i; if (e > 0) R += 0.105f * (ease(e / 1.2f) + 0.6f * (float) Math.exp(-e * 0.9f)); }
        float f = clamp((t - THROW) / (BANG - THROW)), back = smooth((t - 5) / 2.5f) * (1 - smooth((t - THROW + 1) / 1.2f)), x = mix(own ? 1.5f : 0.5f, len, f) - (own ? 0.4f : 0.9f) * back, y = mix(own ? 0.42f : 1.2f, 0, smooth(f)) + 1.5f * sin(PI * f) * (1 - f) + 0.25f * back, z = mix(own ? 0.62f : 0.35f, 0, smooth(f));
        if (t < BANG) {
            flare(m, x, y, z, R * (1 + 0.9f * f) * (own ? mix(0.6f, 1, smooth(f * 2)) : 1), t, 22, 1, 1001); if (!own) rays(m, x, z, 3.2f * clamp(R * 3) * (1 - 0.4f * f), 0.7f * clamp(R * 3), 0, 16, 1005);
            if (f > 0) { m.facing(x, y, z, SEE); for (int i = 0; i < 9; i++) { float a = TAU * rnd(i, 1010), q = R * (0.3f + 0.6f * rnd(i, 1011)), l = Math.min(x - 1.6f, (1.2f + 3 * rnd(i, 1012)) * smooth(f * 3)); if (l > 0.4f) line(m, true, x - l, y + 0.10f * l + sin(a) * q * 1.3f, z * 1.0f + cos(a) * q * 1.3f, x - 0.05f, y + sin(a) * q * 0.7f, z + cos(a) * q * 0.7f, 0, (i % 3 == 0 ? 0.13f : 0.07f) * (own ? 0.6f : 1), alpha(GOLD, 0), i % 3 == 0 ? WHITE : LEMON, 4); } }
        } else if (dur > 20) { off(m, len, 0, 0, t - BANG, dur - BANG, p * 1.05f); }
        wind(m, t + 17 - THROW, len, MUD);
    }
    /** It goes off on what it hit: needles of light over a black flash, cut by the ground, then they snap one by one. */
    private static void off(MagicMesh m, float x, float y, float z, float e, float dur, float p) {
        if (e <= 0) return; boom(m, x, y, z, 2.8f * p, e, 820); float open = ease(e / 1.1f), left = 1 - smooth((e - 4) / 6); flare(m, x, y, z, 2.0f * p * open * (1 - 0.35f * smooth(e / 8)), e, 36, left, 1021); front(m, x, e, 6 * p, 0.7f, 1025);
        m.facing(x, y, z, SEE); for (int i = 0; i < 14; i++) { float a = TAU * (i + 0.6f * rnd(i, 1035)) / 14, l = p * (4 + 6 * rnd(i, 1036)) * ease(e / 1.6f), C = cos(a), S = Math.max(sin(a), (G - y) / l); if (left > 0) m.streak(SOFT, true, x + SEE[3] * C * l * 0.12f, y + S * l * 0.12f, z + SEE[5] * C * l * 0.12f, SEE[3] * C * l, S * l, SEE[5] * C * l, 0.13f * p * left, alpha(WHITE, left), alpha(LEMON, 0)); }   // the long clean rays of the great lamp
        rays(m, x, z, 7 * p * open, 1 - smooth((e - 3) / 6), 0, 24, 1031);
        if (e < 5) wedges(m, x, y, z, 3.4f * p, clamp(e / 5), 11, GLOW, GOLD, WHITE, 1041);
        splash(m, x, y, z, 3.1f * p, e, dur, 40, 1051, GOLD, i(e)); for (int i = 0; i < 5; i++) { float a = 1.25f * i + 0.6f * rnd(i, 1061), l = (2.1f + 1.7f * rnd(i, 1062)) * p; scar(m, x + cos(a) * 0.4f, z + sin(a) * 0.4f, x + cos(a) * l, z + sin(a) * l, 0.22f, e - 0.3f * i, 1 - smooth((e - dur + 4) / 4), 3, GOLD, 1070 + i * 11); }
    }
    private static int i(float e) { return e < 4 ? HOT : LEMON; }

    // ------------------------------------------------------------------ Demon-Dweller Sword, Protecting Light: his light is passed through his friend's sword and runs along the ground to everybody who stands with him
    private static final float RUN = 11;
    private static final float[] TO = {0, 1.15f, -1.05f, 2.5f, -2.35f};
    private static void guard(MagicMesh m, float t, float dur, float r) {
        boolean own = own(m, 1.62f); float X = own ? 4.6f : 0.30f, Y = own ? 0.85f : 1.95f, Z = own ? 1.75f : 0.42f, size = own ? 0.056f : 0.036f, tip = 49 * size, fill = smooth((t - 2) / 7), out = smooth((t - 30) / 6), show = ease(t / 3), a0 = own ? -0.16f : 0, C = cos(a0), S = sin(a0);
        if (out < 1) { sword(m, DWELLER, X, Y, Z, 0.10f, C, S, size, own ? 0.35f : 0.1f, show < 1 ? mix(tip, -18 * size, show) : out > 0 ? mix(-18 * size, tip, out) : -99, 99, 0.2f);
            if (fill > 0.02f) for (int o = 0; o < 3; o++) for (int s = -1; s <= 1; s += 2) { int n = 9; for (int q = 0; q <= n; q++) { float f = q / (float) n * fill, w = (o == 0 ? 0.10f : o == 1 ? 0.06f : 0.043f) * (1 - out) * (0.4f + 1.1f * rnd(q + s * 11 + (int) (t * 1.1f) * 13, 1101)) * (q == n || q == 0 ? 0.1f : 1) * (own ? 0.5f : 1), off = s * (own ? 0.6f : 1) * (0.24f - 0.10f * f + 0.06f * rnd(q + (int) (t * 1.1f) * 7, 1104)); PX[q] = X + 0.10f * f * tip; PY[q] = Y + f * tip * C - off * S; PZ[q] = Z + f * tip * S + off * C; PW[q] = w; } hard(m, n + 1, o == 0 ? GLOW : o == 1 ? GOLD : WHITE, o == 0 ? GLOW : o == 1 ? GOLD : WHITE); }
            float top = fill * (1 - smooth((t - RUN - 1) / 3)); if (fill > 0.8f) flare(m, X + 0.1f * tip, Y + tip * C, Z + tip * S, 0.22f * top * (t < RUN ? 1 : 1.8f), t, 16, 1, 1111); m.halo(X, Y + 0.6f * tip, Z, 0.3f, 1.3f * fill, alpha(AMBER, 0.6f * (1 - out))); }
        rays(m, 0, 0, 4.5f * fill, 0.7f * fill * (1 - smooth((t - RUN - 2) / 6)), 0, 22, 1115);
        for (int k = 0; k < TO.length; k++) {                                          // it leaps out of the point, strikes the ground and skips on in low jumps, each shorter
            float go = t - RUN - 0.5f * k, q = go / 5, far = r * (k == 0 ? 0.62f : 0.55f + 0.35f * rnd(k, 1121)), a = TO[k], left = 1 - smooth((go - 4) / 5); if (go <= 0 || left <= 0) continue; float head = Math.min(1, ease(q)), sx = X + 0.1f * tip, sy = Y + tip * C, sz = Z + tip * S, gx = cos(a) * far, gz = sin(a) * far; int n = 18;
            for (int o = 0; o < 4; o++) for (int c = 0; c < 2; c++) { if (o == 2) continue; for (int i = 0; i <= n; i++) { float f = i / (float) n * head, hop = f < 0.42f ? mix(sy, G + 0.12f, f / 0.42f) : f < 0.75f ? G + 0.12f + 0.42f * sin(PI * (f - 0.42f) / 0.33f) : G + 0.12f + 0.28f * sin(PI * (f - 0.75f) / 0.25f), off = (c == 0 ? 0 : 0.28f * sin(f * 13 + k + t * 0.5f)); PX[i] = mix(sx, gx, f) - sin(a) * off; PY[i] = hop + 0.3f * off; PZ[i] = mix(sz, gz, f) + cos(a) * off; PW[i] = (o == 0 ? 0.14f : o == 1 ? 0.075f : 0.054f) * (own ? 0.7f : 1) * (0.35f + 0.65f * smooth(f * 2)) * (c == 0 ? 1 : 0.4f) * (rnd(i + c * 20 + k * 40, 1124) < clamp((go - 4) / 4) ? 0 : 1) * left * (0.75f + 0.4f * rnd(i + c * 20 + k * 40, 1125)) * Math.min(1, 0.1f + 0.5f * Math.min(i, n - i)); } hard(m, n + 1, o == 0 ? GLOW : o == 1 ? GOLD : WHITE, o == 0 ? GLOW : o == 1 ? GOLD : WHITE); }
            for (int h = 0; h < 2; h++) { float f = h == 0 ? 0.42f : 0.75f, e = go - (h == 0 ? 1.3f : 2.4f); splash(m, mix(sx, gx, f), G, mix(sz, gz, f), 0.8f, e, 8, 8, 1130 + k * 20 + h * 9, GOLD, LEMON); }
        }
    }
    /** Round a friend: the mod's own glass dome in white and gold, closing upwards from the ground; the light that ran to them goes up over it in thin lines and stays as a slow gold band; at the end it flares and opens. */
    private static void shield(MagicMesh m, float e, float dur) {
        if (e <= 0 || e >= dur) return; float r = 1.55f, close = ease(e / 5), left = 1 - smooth((e - dur + 5) / 5), heat = Math.max(1 - smooth((e - 3) / 5), smooth((e - dur + 6) / 2)) * left; int q0 = m.quads();
        Dome.glass(m, 0.80f, r, close, 0.6f * heat, left, blend(GOLD, WHITE, 0.45f), alpha(0xFFFFF6DC, 0.10f), WHITE); for (int i = q0 * 12 + 1; i < m.quads() * 12; i += 3) m.pos[i] += G;   // the dome stands on height 0
        for (int k = 0; k < 6; k++) {                                                 // the light runs up over it from the ground to the top
            float up = clamp((e - 0.5f * k) / 6), tail = clamp((e - 6 - 0.8f * k) / 9), a0 = TAU * k / 6 + 0.35f * rnd(k, 1201); if (up <= 0 || tail >= 1) continue;
            for (int o = 0; o < 3; o++) { for (int q = 0; q <= 8; q++) { float g = mix(-0.50f, 1.45f, mix(ease(tail), ease(up), q / 8f)), a = a0 + 0.55f * (g + 0.5f) * (k % 2 == 0 ? 1 : -1), R = 1.015f * r; PX[q] = cos(a) * cos(g) * R; PY[q] = G + 0.80f + sin(g) * R; PZ[q] = sin(a) * cos(g) * R; PW[q] = (o == 0 ? 0.09f : o == 1 ? 0.034f : 0.024f) * (q == 0 || q == 8 ? 0.1f : 1); } hard(m, 9, o == 0 ? GLOW : o == 1 ? GOLD : WHITE, o == 0 ? GLOW : o == 1 ? GOLD : WHITE); }
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float q = frac(e * 0.05f + rnd(i, 1211)), a = TAU * rnd(i, 1212), R = r * (1.05f + 0.25f * q); chip(m, cos(a) * R, G + 2.4f * q, sin(a) * R, 0.05f * (1 - q) * left, i + e * 0.2f, i, WHITE, GOLD); }
        splash(m, 0, G + 0.1f, 0, 1.4f, e, 9, 12, 1221, GOLD, LEMON);
    }
}
