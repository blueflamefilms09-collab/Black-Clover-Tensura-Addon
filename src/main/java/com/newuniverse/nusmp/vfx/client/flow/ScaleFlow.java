package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Scale Magic as Damnatio Kira casts it: golden balance scales held by a ring, shallow pans on three chains, weights that decide how heavy and how strong a thing is. */
final class ScaleFlow implements FlowTrio {
    private static final int GOLDD = 0xFF6E4A14, GOLD = 0xFFD9A93A, PALE = 0xFFFFE9A6, SHINE = 0xFFFFFBE0, WHITE = 0xFFFFFFFF, VOIDD = 0xFF2E7A38, VOIDG = 0xFF5CE07A;

    /** A turned gold body standing along +y: pairs of (height, radius) in units of s; the bands get lighter and darker so it reads as polished metal. */
    private static void lathe(MagicMesh m, float x, float y, float z, float s, float[] p, int sides, float left) {
        for (int i = 0; i < p.length; i += 2) { int k = i / 2 % 3; m.ring(p[i] * s, Math.max(0.001f, p[i + 1] * s), alpha(k == 0 ? GOLDD : k == 1 ? GOLD : PALE, left)); }
        m.turned(MOON, false, x, y, z, 0, 1, 0, sides, 0, 0, 0, 0, 0, EVEN);
    }

    private static final float[] DISH = {-0.16f, 0.001f, -0.15f, 0.45f, -0.11f, 0.75f, -0.04f, 0.95f, 0.03f, 1.02f, 0.02f, 0.93f, -0.06f, 0.6f, -0.08f, 0.001f};
    // a shop weight: straight sides, a short neck, a knob
    private static final float[] WEIGHT = {0, 0.001f, 0, 0.33f, 0.05f, 0.36f, 0.50f, 0.36f, 0.55f, 0.32f, 0.56f, 0.09f, 0.66f, 0.07f, 0.71f, 0.15f, 0.82f, 0.15f, 0.86f, 0.001f};

    private static void weight(MagicMesh m, float x, float y, float z, float s, float left) { if (s > 0.03f && left > 0.04f) lathe(m, x, y, z, s, WEIGHT, m.some(10, 6), left); }

    /** A thick gold piece from one point to another, widest in the middle. */
    private static void rod(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float r, float left) {
        point3(m, x0, y0, z0, x1 - x0, y1 - y0, z1 - z0, r, r * 0.75f, 0.55f, 1, 6, 0, GOLDD, PALE, left);
    }

    /**
     * One balance. The pivot at x,y,z, the beam {@code b} to each side along (ax,0,az), tipped by {@code tip} radians; {@code drop} chain length. {@code up} 0..1 how far it has appeared.
     * Fills {@code out} with the two pans' middles (x,y,z each).
     */
    private static void balance(MagicMesh m, float x, float y, float z, float ax, float az, float b, float drop, float tip, float up, boolean winged, float[] out) {
        if (up < 0.03f) return;
        float ux = -az, uz = ax;                                     // the way it faces
        float s = b * up;
        lathe(m, x, y, z, s, new float[]{-0.12f, 0.001f, -0.1f, 0.07f, -0.02f, 0.11f, 0.06f, 0.05f, 0.34f, 0.04f, 0.4f, 0.07f, 0.44f, 0.001f}, m.some(10, 6), 1);
        hoop(m, x, y + 0.56f * s, z, ux, 0, uz, 0.15f * s, 0.028f * s, 0.028f * s, 0, 16, GOLDD, PALE, 1);
        hoop(m, x, y, z, ux, 0, uz, 0.14f * s, 0.035f * s, 0.035f * s, 0, 16, GOLDD, SHINE, 1);
        m.light(x + ux * 0.05f, y, z + uz * 0.05f, 0.14f * s, PALE, 0.8f);
        for (int side = -1; side <= 1; side += 2) {
            float c = cos(tip), h = sin(tip) * side, ex = x + ax * side * s * c, ey = y + s * h, ez = z + az * side * s * c;
            // the beam swells out of the middle, dips and curls up at its end
            float mx = x + ax * side * s * 0.52f * c, my = y + s * h * 0.52f - 0.07f * s, mz = z + az * side * s * 0.52f * c;
            rod(m, x, y, z, mx, my, mz, 0.075f * s, 1); rod(m, mx, my, mz, ex, ey, ez, 0.05f * s, 1);
            hoop(m, ex, ey + 0.055f * s, ez, ux, 0, uz, 0.065f * s, 0.022f * s, 0.022f * s, 0, 10, GOLDD, PALE, 1);
            hoop(m, mx, my + 0.11f * s, mz, ux, 0, uz, 0.07f * s, 0.018f * s, 0.018f * s, 0, 10, GOLDD, PALE, 1);
            float px = ex, py = ey - drop * up, pz = ez, r = 0.42f * s;
            for (int k = 0; k < 3; k++) { float a = TAU * k / 3 + 0.5f, qx = px + cos(a) * r, qz = pz + sin(a) * r;
                X[0] = ex; Y[0] = ey; Z[0] = ez; X[1] = qx; Y[1] = py + 0.02f * s; Z[1] = qz; chain(m, 2, 0.20f * b, 9, GOLDD, GOLD, PALE, 1, 0.15f, 1); }
            lathe(m, px, py, pz, r, DISH, m.some(14, 8), 1);
            hoop(m, px, py + 0.02f * r, pz, 0, 1, 0, r, 0.045f * r, 0.035f * r, 0, 16, GOLDD, SHINE, 1);
            int o = side < 0 ? 0 : 3; out[o] = px; out[o + 1] = py; out[o + 2] = pz;
        }
        if (winged) for (int side = -1; side <= 1; side += 2) for (int f = 0; f < 6; f++) {
            float a = 0.15f + 0.19f * f, len = s * (0.75f - 0.07f * f), bx = x + ax * side * s * 0.14f, by = y + 0.03f * s * f, bz = z + az * side * s * 0.14f;
            point3(m, bx, by, bz, ax * side * cos(a) * len, sin(a) * len + 0.02f * s, az * side * cos(a) * len, 0.085f * s, 0.02f * s, 0.6f, 0.25f, 4, 0, GOLDD, SHINE, 1);
        }
    }

    /** A light weighed in a pan: white for his own side, green-black for what is being judged. */
    private static void orb(MagicMesh m, float x, float y, float z, float r, boolean dark, float left) {
        if (r < 0.02f) return;
        m.orb(MOON, false, x, y, z, r, 0.4f, alpha(dark ? VOIDD : PALE, left), EVEN, m.some(10, 6));
        m.light(x, y, z, 2.6f * r, dark ? VOIDG : WHITE, 0.9f * left);
    }

    private static final float[] PANS = new float[6];

    /** Scale Regulate: a balance hangs from his raised hand; he sets a weight in one pan, the other rises, and over the foe the same weight comes down inside a closing ring. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        if (p < 1.2f) { thrown(m, t, dur, L, p); return; }               // a volley: one weight a shot, never a row of balances in the face
        if (dur <= 12) { slide(m, t, dur, L); return; }
        float up = ease(t / (0.16f * dur)), fall = clamp((t - 0.2f * dur) / (0.3f * dur)), h = clamp((t - 0.5f * dur) / (0.5f * dur)), left = 1 - smooth((h - 0.6f) / 0.4f);
        float tip = 0.34f * ease(fall * 1.3f) * (1 + 0.25f * sin(h * 18) * (1 - h)) - 0.05f * sin(t * 0.25f) * (1 - fall), q = Math.min(p, 1.2f), s = 0.75f * q * left;
        balance(m, 2.4f, 0.9f, 1.4f, 0.6f, 0.8f, s, 0.75f * q, -tip, up, false, PANS);       // out to the side and small enough to see past
        if (up > 0.6f && left > 0.05f) {
            orb(m, PANS[0], PANS[1] + 0.12f * p, PANS[2], 0.09f * p, false, left);
            orb(m, PANS[3], PANS[4] + 0.12f * p, PANS[5], 0.09f * p, true, left);
            weight(m, PANS[3], PANS[4] - 0.03f * p + 0.9f * (1 - fall * fall), PANS[5], 0.36f * p, left);
        }
        if (fall > 0) {
            float high = 2.5f - 1.9f * fall * fall, hit = clamp(h * 4), ws = 0.7f * q * (1 - smooth((h - 0.65f) / 0.3f));
            weight(m, L, h > 0 ? 0.6f - 0.25f * ease(hit) : high, 0, ws, 1);
            hoop(m, L, -0.85f, 0, 0, 1, 0, 1.5f - 0.75f * ease(fall + h), 0.05f, 0.05f, t * 0.05f, 28, GOLDD, SHINE, left);
            hoop(m, L, 0.0f, 0, 0, 1, 0, 1.0f - 0.4f * ease(fall + h), 0.028f, 0.028f, -t * 0.08f, 24, GOLDD, PALE, left * fall);
            if (h > 0) { ripple(m, L, -0.85f, 0, 0, 1, 0, 2.4f, h * 1.6f, PALE); m.light(L, 0.5f, 0, 0.9f, PALE, 1 - hit); }
        }
    }

    /** One small weight of a volley: it flies spinning, a thread of gold light behind it, and lands with a ring. */
    private static void thrown(MagicMesh m, float t, float dur, float L, float p) {
        float go = clamp(t / (0.8f * dur)), h = clamp((t - 0.8f * dur) / (0.2f * dur)), x = L * go, y = 0.45f * sin(PI * go);
        weight(m, x, y - 0.2f * p, 0, 0.55f * p * (1 - h), 1);
        m.streak(SOFT, true, x, y, 0, -Math.min(x, 2.2f), 0, 0, 0.09f * p, alpha(PALE, 0.8f * (1 - h)), alpha(GOLD, 0));
        hoop(m, x, y, 0, 1, 0, 0, 0.3f * p, 0.02f * p, 0.02f * p, t * 0.4f, 14, GOLDD, SHINE, 1 - h);
        if (h > 0) ripple(m, L, 0, 0, 1, 0, 0, 1.2f * p, h, PALE);
    }

    /** Stepping off the scale: without weight he slides, gold rings left standing where he passed. */
    private static void slide(MagicMesh m, float t, float dur, float L) {
        for (int i = 0; i < 4; i++) { float at = i / 3f, a = clamp((t - at * 0.4f * dur) / 3f) * (1 - clamp((t - 0.55f * dur - at * 0.4f * dur) / (0.4f * dur)));
            hoop(m, L * at, 0, 0, 1, 0, 0, 0.55f + 0.15f * i, 0.025f, 0.025f, 0, 18, GOLDD, PALE, a); }
    }

    /** Counterweight: two rings turn round him and small weights hang about his body, making him as heavy as he likes. */
    @Override public void armour(MagicMesh m, float t, float dur, float p) {
        float a = smooth(t / 5) * (1 - smooth((t - dur + 8) / 8)); if (a < 0.04f) return;
        hoop(m, 0, 0.15f * p, 0, 0.25f * sin(t * 0.07f), 1, 0.25f * cos(t * 0.07f), 0.75f * p * ease(t / 8), 0.022f * p, 0.022f * p, t * 0.04f, 28, GOLDD, SHINE, a);
        hoop(m, 0, -0.55f * p, 0, 0, 1, 0, 0.62f * p * ease(t / 8), 0.018f * p, 0.018f * p, -t * 0.05f, 24, GOLDD, PALE, a);
        for (int i = 0; i < 4; i++) { float w = t * 0.09f + i * TAU / 4; weight(m, 0.75f * p * cos(w), (-0.35f + 0.12f * sin(t * 0.13f + i)) * p, 0.75f * p * sin(w), 0.28f * p * a, 1); }
    }

    /** Scale Dominate: a great winged balance stands over the ground, its pans swinging low on long chains; everything under it is being weighed. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 14), over = smooth((t - dur + 14) / 14), left = 1 - over, tip = 0.20f * sin(t * 0.085f) * smooth((t - 14) / 10);
        float b = 0.82f * r, y = 1.05f * r + 0.9f;
        balance(m, 0, y, 0, 1, 0, b * left, 0.62f * r, tip, up, true, PANS);
        if (up > 0.7f && left > 0.1f) {
            weight(m, PANS[0], PANS[1] - 0.03f * r, PANS[2], 0.34f * r * left, left);
            orb(m, PANS[3], PANS[4] + 0.12f * r, PANS[5], 0.09f * r, true, left);
        }
        float g = ease(t / 10) * left;
        hoop(m, 0, 0.04f, 0, 0, 1, 0, r * ease(t / 12), 0.04f, 0.04f, t * 0.02f, 32, GOLDD, PALE, g);
        hoop(m, 0, 0.04f, 0, 0, 1, 0, 0.62f * r * ease(t / 12), 0.022f, 0.022f, -t * 0.03f, 24, GOLDD, GOLD, g);
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float f = frac(t * 0.035f + rnd(i, 3)), a = i * TAU / n + 0.3f, q = r * 0.85f;
            weight(m, q * cos(a), (1 - f * f) * 1.6f + 0.02f, q * sin(a), 0.22f * smooth(f * 6) * (1 - smooth((f - 0.85f) * 7)) * left, 1); }
        m.light(0, y, 0, 0.5f * r, PALE, 0.5f * up * left);
    }

    /** Scale Weigh: weights of every size drop out of the air and ring on the ground, gold rings running from each. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.65f) / 0.35f), main = clamp(e / 0.28f);
        weight(m, 0, -0.9f + 3.0f * (1 - main * main), 0, 0.8f * Math.min(p, 2.2f) * left, 1);       // the middle one is big, not a wall
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.4f, q = p * (1.2f + 0.5f * rnd(i, 2)), k = clamp((e - 0.05f - 0.04f * i) / 0.26f); if (k <= 0) continue;
            weight(m, q * cos(a), -0.9f + 2.6f * (1 - k * k), q * sin(a), (0.55f + 0.3f * rnd(i, 4)) * p * left, 1);
            if (k >= 1) ripple(m, q * cos(a), -0.88f, q * sin(a), 0, 1, 0, 0.8f * p, clamp((e - 0.31f - 0.04f * i) / 0.3f), GOLD); }
        if (main >= 1) { ripple(m, 0, -0.88f, 0, 0, 1, 0, 2.8f * p, clamp((e - 0.28f) / 0.35f), PALE); m.light(0, -0.4f, 0, 1.4f * p, PALE, clamp(1 - (e - 0.28f) * 5));
            for (int i = 0, n = m.some(14, 6); i < n; i++) { float a = i * 2.4f, k = clamp((e - 0.28f) * 2.5f), q = p * (0.6f + 1.4f * rnd(i, 7)) * ease(k);
                if (k < 1) stone(m, q * cos(a), -0.9f + 1.4f * rnd(i, 8) * sin(k * PI), q * sin(a), 0.09f * p * (1 - k), k * 6 + i, 0.4f, GOLDD, PALE); } }
    }
}
