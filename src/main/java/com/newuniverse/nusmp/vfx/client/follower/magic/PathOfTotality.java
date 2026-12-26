package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Path of Totality: a black sun with its burning corona, five moons that leave its crown and line up, the gathering light, the eclipse beam through the moons and the small eclipse it ends in. */
final class PathOfTotality {
    private static final int GOLD = 0xFFFFB03A, FIRE = 0xFFFF6A1E, ROSE = 0xFFFF7FA8, NIGHT = 0xFF1A0A2C, VIOLET = 0xFF7A3CFF, PALE = 0xFFFFE9C0;
    private static final float SX = 0, SY = 3.7f, SZ = -2.3f, R = 2.7f, LX = -0.36f, LY = 1.95f, FROM = 0.45f, END = 11.5f, SHOT = 36;

    private PathOfTotality() {}

    static void draw(MagicMesh m, float t) {
        sun(m, t);
        moons(m, t);
        crystals(m, t);
        gather(m, t);
        beam(m, t);
        end(m, t);
        dust(m, t);
    }

    private static void sun(MagicMesh m, float t) {
        float up = ease(t / 15), y = SY - 6.4f * (1 - up), on = span(t, 3, 14, 57, 63), out = clamp((t - 50) / 12);
        if (on <= 0) return;
        float beat = 1 + 0.04f * sin(t * 0.5f), r = R * (1 + 0.12f * sin(3.14f * out)) * (1 - out * out * out);     // at the end it closes like an eye
        m.halo(SX, y, SZ, 3.5f, 7f * beat, alpha(FIRE, 0.4f * on));
        m.ring(0, 0.01f, alpha(0xFF050208, on)); m.ring(0, r * 0.5f, alpha(0xFF050208, on)); m.ring(0, r * 0.93f, alpha(0xFF0C0412, on));
        m.turned(MOON, false, SX, y, SZ - 0.1f, 0, 0, 1, 30, 2, 1, 0, 0, 0, EVEN);
        for (int k = 0; k < 2; k++) {                                   // violet weather drifting over the black
            m.ring(0, r * 0.35f, alpha(VIOLET, 0)); m.ring(0, r * 0.75f, alpha(k == 0 ? VIOLET : FIRE, 0.42f * on)); m.ring(0, r * 0.95f, alpha(k == 0 ? ROSE : GOLD, 0.62f * on));
            m.turned(FLAME, true, SX, y, SZ, 0, 0, 1, 24, 3 + k, 0.7f, t * 0.012f, k == 0 ? t * 0.007f : -t * 0.01f, 0.35f, EVEN);
        }
        m.ring(0, r * 0.9f, alpha(GOLD, 0.35f * on)); m.ring(0.06f, r * 0.955f, alpha(PALE, on)); m.ring(0, r * 1.02f, alpha(GOLD, 0.4f * on));
        m.turned(STREAK, true, SX, y, SZ, 0, 0, 1, 30, 4, 0.5f, t * 0.03f, t * 0.01f, 0.05f, EVEN);
        for (int k = 0; k < 2; k++) {
            m.ring(0, r * 0.93f, alpha(k == 0 ? PALE : GOLD, 0.8f * on));
            m.ring(0, r * 1.14f * beat, alpha(GOLD, 0.68f * on));
            m.ring(0, r * (1.42f + 0.1f * k) * beat, alpha(FIRE, 0.45f * on));
            m.ring(0, r * (1.95f + 0.25f * k) * beat, alpha(ROSE, 0.04f * on));
            m.turned(FLAME, true, SX, y, SZ - 0.15f - 0.25f * k, 0, 0, 1, 26, 5 + k, 0.9f, -t * (0.028f - 0.01f * k), t * (k == 0 ? 0.004f : -0.005f), k == 0 ? 0.12f : -0.2f, EVEN);
        }
        for (int i = 0; i < 9; i++) {                                   // long rays of the corona, slowly turning
            float a = i * 0.698f + t * 0.006f, l = r * (1.7f + 0.8f * rnd(i, 1) + 0.15f * sin(t * 0.21f + i * 2)), c = cos(a), s = sin(a);
            m.point(SX + c * r * 0.95f, y + s * r * 0.95f, SZ - 0.2f, 0.55f, alpha(PALE, 0.6f * on));
            m.point(SX + c * l, y + s * l, SZ - 0.2f, 0.12f, alpha(FIRE, 0.1f * on));
            m.ribbon(RIBBON, true, 0.6f, -t * 0.03f);
        }
        m.light(SX + cos(2.2f) * r * 0.96f, y + sin(2.2f) * r * 0.96f, SZ + 0.2f, 1.6f, GOLD, on * span(t, 12, 20, 34, 38));      // the last bead of sunlight
    }

    private static void moons(MagicMesh m, float t) {
        for (int i = 0; i < 5; i++) {
            float z = 2.4f + 1.8f * i, born = ease((t - 7 - 1.6f * i) / 6), hit = clamp((t - SHOT - 0.4f - z * 0.42f) / 9);
            if (born <= 0 || hit >= 1) continue;
            float go = smooth((t - 20 - i * 0.9f) / 9), a = 3.1416f * (0.5f + (2 - i) * 0.19f), w = sin(3.1416f * go);
            float x = mix(cos(a) * (R + 1.25f), LX, go), y = mix(SY + sin(a) * (R + 1.25f), LY, go) + 1.5f * w, q = mix(SZ + 0.5f, z, go), r = (0.5f + 0.1f * go) * born * (1 + 0.06f * i) * (1 + 0.5f * hit), left = 1 - hit;
            if (go > 0 && go < 1) {                                     // it draws a tail of silver light as it flies down
                for (int k = 0; k <= 8; k++) {
                    float g = clamp(go - k * 0.045f), v = sin(3.1416f * g);
                    m.point(mix(cos(a) * (R + 1.25f), LX, g), mix(SY + sin(a) * (R + 1.25f), LY, g) + 1.5f * v, mix(SZ + 0.5f, z, g), r * 0.8f * (1 - k / 8f), alpha(blend(PALE, VIOLET, k / 8f), 0.75f * (1 - k / 8f)));
                }
                m.ribbon(RIBBON, true, 1, -t * 0.08f);
            }
            float turn = t * 0.03f + i, edge = 1.05f - 0.525f * i;       // new moon to full moon
            m.lamp(cos(0.35f), 0.35f, 0.5f, edge, alpha(0xFF241636, left));
            m.halo(x, y, q, r * 1.1f, r * 2.1f, alpha(i % 2 == 0 ? 0xFFA98BFF : GOLD, 0.45f * left * born));
            if (hit <= 0) m.globe(MOON, false, x, y, q, r, turn, 0xFFE9DCD0, LAMP);
            else m.shell(FLAME, true, x, y, q, r * (1 + 0.5f * hit), -t * 0.05f, alpha(i % 2 == 0 ? VIOLET : ROSE, left), RIM);      // the beam goes through: only its glowing shell is left, and it bursts
            m.globe(FLAME, true, x, y, q, r * 1.12f, -turn, alpha(i % 2 == 0 ? 0xFFB79CFF : GOLD, left), RIM);
            m.sign(SIGN_SUN, true, x, y, q, 0, 0, 1, r * (1.75f + 0.1f * sin(t * 0.2f + i)) * smooth(go * 1.5f - 0.4f), turn, alpha(GOLD, 0.8f * left));
        }
    }

    /** Crystal grows on both sides of the path, lights up as the beam goes by and burns away. */
    private static void crystals(MagicMesh m, float t) {
        for (int k = 0; k < 12; k++) {
            int s = k % 2 == 0 ? 1 : -1, i = k / 2;
            float z = 1.6f + i * 1.7f + 0.5f * rnd(k, 1), g = ease((t - 24 - i * 1.1f) / 7), gone = smooth((t - 50 - i) / 9), lit = span(t, SHOT + z * 0.4f - 1, SHOT + z * 0.4f + 1, 46, 54);
            if (g <= 0 || gone >= 1) continue;
            float h = (0.6f + 0.95f * rnd(k, 5)) * g, x = LX + s * (1.25f + 0.55f * rnd(k, 6)), lean = s * (0.18f + 0.3f * rnd(k, 7));
            int c = blend(blend(0xFF6A3CE0, 0xFFFF6FB0, rnd(k, 8)), GOLD, lit * 0.8f);
            m.shard(x, -0.02f, z, sin(lean) * h, cos(lean) * h, (rnd(k, 9) - 0.5f) * 0.3f, 0.15f + 0.1f * rnd(k, 10), k * 0.13f, alpha(c, 1 - gone));
            if (lit > 0) m.sprite(SOFT, true, x, h * 0.5f, z, h * 1.1f, 0, alpha(c, 0.35f * lit));
        }
    }

    private static void gather(MagicMesh m, float t) {
        float on = span(t, 22, 34, 50, 57);
        if (on <= 0) return;
        float open = ease((t - 22) / 9);
        m.sign(SIGN_SUN, true, LX, LY, FROM + 0.55f, 0, 0, 1, 1.45f * open, t * 0.05f, alpha(GOLD, on));
        m.sign(SIGN_SUN, true, LX, LY, FROM + 0.95f, 0, 0, 1, 0.8f * open, -t * 0.09f, alpha(ROSE, 0.8f * on));
        float charge = smooth((t - 24) / 12) * (1 - smooth((t - SHOT) / 3));
        if (charge > 0) for (int i = 0; i < 9; i++) {                      // the light of the sun is drawn down to the sceptre in threads
            float a = i * 0.698f + 0.3f, bx = SX + cos(a) * R, by = SY + sin(a) * R, k = frac(t * 0.045f + rnd(i, 2));
            for (int q = 0; q <= 8; q++) {
                float f = q / 8f, g = f * f * (3 - 2 * f), w = sin(f * 3.1416f), h = clamp(1 - Math.abs(f - k * 1.3f) * 2.6f);
                m.point(mix(bx, LX, g) + sin(f * 5 + i * 2 + t * 0.1f) * 0.5f * w, mix(by, LY, g) + cos(f * 4 + i + t * 0.08f) * 0.45f * w, mix(SZ, FROM, f), 0.05f + 0.13f * w, alpha(blend(GOLD, PALE, f), charge * (0.3f + 0.7f * h)));
            }
            m.ribbon(RIBBON, true, 1.2f, -t * 0.09f);
        }
        float ball = (0.12f + 0.34f * charge) * (1 + 0.08f * sin(t * 2.1f));
        if (charge > 0.02f) {
            m.light(LX, LY, FROM, ball * 4.5f, GOLD, charge);
            m.shell(FLAME, true, LX, LY, FROM, ball * 1.5f, t * 0.06f, alpha(GOLD, charge), RIM);
            m.shell(FLAME, false, LX, LY, FROM, ball, -t * 0.05f, alpha(NIGHT, charge), CORE);
        }
    }

    private static void beam(MagicMesh m, float t) {
        float run = ease((t - SHOT) / 5), left = 1 - smooth((t - 49) / 9);
        if (run <= 0 || left <= 0) return;
        float z1 = mix(FROM + 0.2f, END, run), thick = (0.8f + 0.2f * sin(t * 1.7f)) * (0.35f + 0.65f * left), kick = 1 + 0.8f * (1 - clamp((t - SHOT) / 5));
        // the dark round it, seen as torn smoke; then the fire; then a thin white heart
        body(m, FLAME, false, z1, 1.2f * thick * kick, alpha(NIGHT, 0.7f * left), alpha(0xFF3A1470, 0.5f * left), 2, 2.4f, -t * 0.11f, t * 0.02f, 1.1f, EVEN);
        body(m, FLAME, true, z1, 0.95f * thick * kick, alpha(FIRE, 0.5f * left), alpha(ROSE, 0.42f * left), 2, 3f, -t * 0.17f, -t * 0.03f, 1.6f, EVEN);
        body(m, STREAK, true, z1, 0.55f * thick * kick, alpha(FIRE, 0.62f * left), alpha(GOLD, 0.55f * left), 1, 2f, -t * 0.22f, t * 0.02f, 0.9f, CORE);
        body(m, STREAK, true, z1, 0.22f * thick, alpha(PALE, left), alpha(PALE, left), 1, 2f, -t * 0.3f, 0, 0.3f, EVEN);
        for (int q = 0; q <= 4; q++) m.point(LX, LY, mix(FROM - 0.6f, z1 + 0.6f, q / 4f), 1.6f * thick, alpha(FIRE, 0.2f * left));
        m.ribbon(SOFT, true, 1, 0);
        for (int k = 0; k < 3; k++) {                                       // three ribbons of light wind round it
            int n = m.some(26, 12);
            for (int q = 0; q <= n; q++) {
                float f = q / (float) n, a = k * 2.094f + f * 11 - t * 0.34f, r = (0.62f + 0.35f * f + 0.1f * sin(f * 9 + t * 0.3f)) * thick * kick;
                m.point(LX + cos(a) * r, LY + sin(a) * r, mix(FROM + 0.3f, z1, f), 0.07f + 0.06f * sin(f * 3.14f), alpha(k == 0 ? ROSE : k == 1 ? VIOLET : GOLD, 0.8f * left * clamp((1.05f - f) * 6)));
            }
            m.ribbon(RIBBON, true, 3f, -t * 0.2f);
        }
        for (int i = 0; i < 5; i++) {                                       // each moon it goes through throws a wave and a turning sign
            float z = 2.4f + 1.8f * i, e = (t - SHOT - 0.4f - z * 0.42f) / 11;
            if (e <= 0 || e >= 1) continue;
            m.wave(LX, LY, z, 0, 0, 1, 1.7f + 0.22f * i, e, i % 2 == 0 ? GOLD : ROSE);
            m.sign(SIGN_SUN, true, LX, LY, z, 0, 0, 1, (0.9f + 0.14f * i) * (0.6f + 0.4f * ease(e * 3)), t * 0.08f * (i % 2 == 0 ? 1 : -1), alpha(PALE, (1 - e) * 0.95f));
        }
        for (int i = 0, n = m.some(34, 12); i < n; i++) {                   // sparks torn off and carried along
            float k = frac(rnd(i, 3) + t * (0.05f + 0.05f * rnd(i, 4))), a = rnd(i, 5) * 6.283f + t * 0.1f, r = 0.45f + k * 0.9f * rnd(i, 6), z = mix(FROM, END, k);
            if (z > z1) continue;
            float s = (0.05f + 0.07f * rnd(i, 7)) * (1 - k * 0.5f);
            m.streak(SPARK, true, LX + cos(a) * r, LY + sin(a) * r, z, cos(a) * 0.1f, sin(a) * 0.1f, 0.65f, s, alpha(FIRE, left * 0.5f), alpha(PALE, left * (1 - k * k)));
        }
    }

    private static void body(MagicMesh m, int tex, boolean light, float z1, float r, int near, int far, float around, float repeat, float scroll, float spin, float lean, int look) {
        float l = z1 - FROM;
        for (int i = 0; i <= 9; i++) {
            float f = i / 9f, open = 0.35f + 0.65f * smooth(f * 5), tip = f > 0.93f ? 0.55f : 1;
            m.ring(f * l, r * open * (1 + 0.25f * f) * tip, alpha(blend(near, far, f), f < 0.01f || f > 0.99f ? 0.35f : 1));
        }
        m.turned(tex, light, LX, LY, FROM, 0, 0, 1, 12, around, repeat, scroll, spin, lean, look);
    }

    /** Where it strikes a small eclipse opens: a black ball with a burning rim, that swells, tears open and falls to embers. */
    private static void end(MagicMesh m, float t) {
        float e = (t - 41) / 24;
        if (e <= 0 || e >= 1) return;
        float grow = ease(e * 2.6f), shut = clamp((e - 0.55f) / 0.4f), r = (0.4f + 1.35f * grow) * (1 - shut * shut * shut), on = 1 - smooth((e - 0.85f) / 0.12f);
        m.halo(LX, LY, END, r * 1.3f, r * 3.2f, alpha(FIRE, 0.6f * on));
        if (e < 0.22f) { float f = 1 - e / 0.22f; m.sprite(SPARK, true, LX, LY, END, 3.4f * f + 0.8f, 0.4f, alpha(PALE, f)); m.halo(LX, LY, END, 1.5f, 3f, alpha(GOLD, 0.7f * f)); }
        if (shut > 0) { float f = sin(3.1416f * smooth(shut)); m.sprite(SPARK, true, LX, LY, END, 2.6f * f, 0.2f, alpha(PALE, f)); m.halo(LX, LY, END, 0, 1.4f * f, alpha(VIOLET, 0.8f * f)); }
        m.globe(MOON, false, LX, LY, END, r, t * 0.03f, alpha(0xFF090310, on), EVEN);
        m.shell(FLAME, true, LX, LY, END, r * 1.02f, t * 0.02f, alpha(VIOLET, 0.38f * on), EVEN);
        m.shell(FLAME, true, LX, LY, END, r * 1.12f, -t * 0.05f, alpha(GOLD, on), RIM);
        m.shell(FLAME, true, LX, LY, END, r * 1.35f, t * 0.04f, alpha(FIRE, on * 0.9f), RIM);
        for (int k = 0; k < 3; k++) {
            float w = clamp((t - 41.5f - k * 3.2f) / 13);
            if (w > 0 && w < 1) m.wave(LX, k == 0 ? 0.12f : LY, END, k == 1 ? 0.5f : 0, 1, k == 2 ? 0.6f : 0, 5.2f - k * 0.7f, w, k == 1 ? ROSE : GOLD);
        }
        for (int i = 0, n = m.some(24, 10); i < n; i++) {                    // tongues of the corona lash out and curl back
            float a = rnd(i, 11) * 6.283f, b = (rnd(i, 12) - 0.35f) * 2.2f, l = (0.7f + 1.3f * rnd(i, 13)) * grow * (1 - shut), cx = cos(a) * cos(b), cy = sin(b), cz = sin(a) * cos(b), s = 0.5f + rnd(i, 14);
            for (int q = 0; q <= 5; q++) {
                float f = q / 5f, g = r * 0.9f + l * f, bend = f * f * (0.7f + 0.8f * sin(t * 0.14f * s + i));
                m.point(LX + cx * g - cz * bend, LY + cy * g + f * f * 0.5f, END + cz * g + cx * bend, 0.3f * (1 - f * 0.9f), alpha(blend(PALE, i % 3 == 0 ? ROSE : FIRE, f * 1.6f), on * (1 - f * 0.75f)));
            }
            m.ribbon(FLAME, true, 0.8f, -t * 0.07f + i * 0.3f);
        }
        for (int i = 0, n = m.some(44, 16); i < n; i++) {                   // embers and black ash
            float a = rnd(i, 21) * 6.283f, up = rnd(i, 22), v = 1.2f + 3.6f * rnd(i, 23), k = ease(e * 1.15f), x = LX + cos(a) * v * k, z = END + sin(a) * v * k, y = LY + (up * 3.4f - 0.7f) * k - 2.6f * e * e * rnd(i, 24);
            if (y < 0.05f) y = 0.05f;
            if (i % 4 == 0) m.sprite(SMOKE, false, x, y, z, 0.35f + 0.6f * e, i + t * 0.03f, alpha(NIGHT, 0.8f * (1 - e)));
            else m.sprite(SPARK, true, x, y, z, (0.1f + 0.14f * rnd(i, 25)) * (1 - e * 0.6f), i, alpha(i % 3 == 0 ? PALE : GOLD, (1 - e) * (0.6f + 0.4f * sin(t * 0.9f + i))));
        }
        m.sign(CRACK, true, LX, 0.06f, END, 0, 1, 0, 3.4f * grow, 0.4f, alpha(FIRE, 1 - smooth((e - 0.3f) / 0.7f)));
    }

    /** Light and dust along the ground under the beam. */
    private static void dust(MagicMesh m, float t) {
        float run = ease((t - SHOT) / 5), left = 1 - smooth((t - 48) / 12);
        if (run <= 0 || left <= 0) return;
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 7; i++) {
            float z = 1.6f + i * 1.5f, e = clamp((t - SHOT - z * 0.4f) / 16);
            if (e > 0 && e < 1) m.sprite(SMOKE, false, LX + s * (0.5f + 1.5f * ease(e)), 0.25f + 0.5f * e, z, 0.4f + 0.7f * e, i + s * t * 0.02f, alpha(0xFF5A3A5E, 0.55f * (1 - e)));
        }
        m.point(LX, 0.05f, FROM + 0.6f, 0.9f, alpha(FIRE, 0));
        m.point(LX, 0.05f, mix(FROM + 0.7f, END, run) * 0.6f, 1.3f, alpha(GOLD, 0.5f * left));
        m.point(LX, 0.05f, mix(FROM + 0.8f, END, run), 1.3f, alpha(FIRE, 0.4f * left));
        m.blade(SOFT, true, 0, 0.5f, 1, 0, 0);
    }
}
