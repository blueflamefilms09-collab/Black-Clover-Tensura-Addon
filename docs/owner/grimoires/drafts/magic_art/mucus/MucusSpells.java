package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Mucus Magic: thick yellow-green goo that sticks, drips and pulls threads. Glossy solid lumps, stringy threads with beads, popping bubbles. */
final class MucusSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "mucus_construct", "smother", "absorption_wall",
        "sticky_trail", "mucus_burst", "mucus_spit", "mucus_siphon", "mucus_cocoon", "glob_slam", "mucus_whirl"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure SNAIL = new PaintFigure("mucus_snail", KIT);
    private static final int LOW = 0xFF2F4804, HIGH = 0xFFD0E222, GLOSS = 0xFFFFFFE4, DEEP = 0xFF2C3D04, PALE = 0xFFEDFF8C, MOTE = 0xFFC4F8FF;
    private static final float[] E = new float[10];

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ the goo itself
    private static void dye() { FlowWet.dye(LOW, HIGH, GLOSS); }

    private static final float[] GP = new float[3 * 11 * 11], GN = new float[3 * 11 * 11], FQ = new float[20];
    private static final int[] FC = new int[4];

    /** One flat face between four stored points: one tone for the face, darker along its lower edge, so the goo shows its cuts and its wet shine. */
    private static void facet(MagicMesh m, int a, int b, int c, int d, int odd, float left) {
        float x = (GP[a] + GP[b] + GP[c] + GP[d]) / 4, y = (GP[a + 1] + GP[b + 1] + GP[c + 1] + GP[d + 1]) / 4, z = (GP[a + 2] + GP[b + 2] + GP[c + 2] + GP[d + 2]) / 4;
        int col = wet(m, x, y, z, GN[a] + GN[b] + GN[c] + GN[d], GN[a + 1] + GN[b + 1] + GN[c + 1] + GN[d + 1], GN[a + 2] + GN[b + 2] + GN[c + 2] + GN[d + 2], left);
        col = blend(col, odd == 0 ? PALE & 0x00FFFFFF | col & 0xFF000000 : DEEP & 0x00FFFFFF | col & 0xFF000000, odd == 0 ? 0.12f : 0.16f);
        int low = blend(col, DEEP & 0x00FFFFFF | col & 0xFF000000, 0.34f);
        put(0, a, low); put(1, b, low); put(2, c, col); put(3, d, col);
        m.face(MOON, false, FQ, FC);
    }
    private static void put(int k, int o, int colour) { FQ[k * 5] = GP[o]; FQ[k * 5 + 1] = GP[o + 1]; FQ[k * 5 + 2] = GP[o + 2]; FQ[k * 5 + 3] = 0.4f; FQ[k * 5 + 4] = 0.4f; FC[k] = colour; }

    private static void glob(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float r, float out, float t, int seed, int sides, float left) {
        if (r < 0.015f || left < 0.04f) return;
        axes(vx, vy, vz); int n = Math.min(m.some(sides, 5), r > 0.5f ? 9 : 7), rows = Math.max(4, n * 2 / 3);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float a = PI * k / rows, b = TAU * (i % n) / n + (k % 2) * 0.35f, c = -cos(a), q = sin(a), wob = 1 + (0.17f * sin(b * 2 + t * 0.7f + seed) + 0.13f * sin(k * 4.1f + (i % n) * 2.3f + seed)) * q, u = cos(b) * q, w = sin(b) * q, f = c * (c < 0 ? 1 + out : 1 - 0.12f * out);
            float ox = F[0] * f + (F[3] * u + F[6] * w), oy = F[1] * f + (F[4] * u + F[7] * w), oz = F[2] * f + (F[5] * u + F[8] * w); int o = (k * (n + 1) + i) * 3;
            GN[o] = ox; GN[o + 1] = oy; GN[o + 2] = oz; GP[o] = x + ox * r * wob; GP[o + 1] = y + oy * r * wob; GP[o + 2] = z + oz * r * wob;
        }
        for (int k = 0; k < rows; k++) for (int i = 0; i < n; i++) { int a = (k * (n + 1) + i) * 3, d = a + (n + 1) * 3; facet(m, a, a + 3, d + 3, d, (i + k) % 2, left); }
    }

    private static void rope(MagicMesh m, int n, int sides, float left) {
        float px = 0.31f, py = 0.2f, pz = 0.93f; sides = Math.min(5, m.some(sides, 4));
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l; float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
            int now = (i & 1) * (sides + 1) * 3, was = (sides + 1) * 3 - now;
            for (int s = 0; s <= sides; s++) { float g = TAU * s / sides + i * 0.22f, c = cos(g), e = sin(g), nx = px * c + qx * e, ny = py * c + qy * e, nz = pz * c + qz * e; int o = now + s * 3; GN[o] = nx; GN[o + 1] = ny; GN[o + 2] = nz; GP[o] = X[i] + nx * W[i]; GP[o + 1] = Y[i] + ny * W[i]; GP[o + 2] = Z[i] + nz * W[i]; }
            if (i > 0) for (int s = 0; s < sides; s++) facet(m, was + s * 3, was + s * 3 + 3, now + s * 3 + 3, now + s * 3, (i + s) % 2, left);
        }
    }

    /** A lump drawn out along v. */
    private static void lump(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float r, float out, float t, int seed, int sides) {
        glob(m, x, y, z, vx, vy, vz, r, out, t, seed, sides, 1);
        if (r > 0.5f) for (int i = 0; i < 3; i++) {                                     // clots caught inside it, two dark and one pale
            float a = seed * 2.1f + i * 2.3f + t * 0.06f, b = sin(seed + i * 1.9f) * 0.8f, q = r * 0.82f;
            FlowWet.dye(i == 2 ? HIGH : 0xFF182400, i == 2 ? PALE : LOW, GLOSS);
            glob(m, x + cos(a) * cos(b) * q, y + sin(b) * q, z + sin(a) * cos(b) * q, 0, 1, 0, r * (i == 2 ? 0.26f : 0.36f), 0.1f, t, seed + i, 5, 1);
            dye();
        }
        if (r > 0.21f) glint(m, x, y, z, r);
    }

    /** The wet shine on a lump: a hard white spot up and to one side, a small one under it. */
    private static void glint(MagicMesh m, float x, float y, float z, float r) {
        m.facing(x, y, z, E);
        float gx = -E[3] * 0.4f + E[6] * 0.55f + E[0] * 0.98f, gy = -E[4] * 0.4f + E[7] * 0.55f + E[1] * 0.98f, gz = -E[5] * 0.4f + E[8] * 0.55f + E[2] * 0.98f;
        m.sprite(SOFT, false, x + gx * r, y + gy * r, z + gz * r, r * 0.34f, 0, 0xF0FFFFFF);
        if (r > 0.3f) m.sprite(SPARK, true, x + gx * r * 1.08f, y + gy * r * 1.08f, z + gz * r * 1.08f, r * 0.55f, 0.4f, 0xE0FFFFFF);
        m.sprite(SOFT, false, x + gx * r + E[3] * r * 0.34f, y + gy * r - r * 0.24f, z + gz * r + E[5] * r * 0.34f, r * 0.15f, 0, 0xD0FFFFF0);
    }

    /** A round drop. */
    private static void drop(MagicMesh m, float x, float y, float z, float r, float t, int seed) { glob(m, x, y, z, 0, -1, 0, r, 0.25f, t, seed, 7, 1); }

    /** A string of mucus from a to b: thick at its ends, hair thin in the middle, sagging, with a bead that runs along it. */
    private static void thread(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float sag, float w, float t, int seed) {
        if (w < 0.008f) return;
        int n = 9;
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), c = 2 * f - 1;
            X[i] = mix(ax, bx, f); Y[i] = mix(ay, by, f) - sag * 4 * f * (1 - f); Z[i] = mix(az, bz, f); W[i] = w * (0.28f + 0.95f * c * c * c * c);
        }
        rope(m, n, 4, 1);
        float f = frac(t * 0.045f + seed * 0.37f);
        drop(m, mix(ax, bx, f), mix(ay, by, f) - sag * 4 * f * (1 - f) - w * 0.6f, mix(az, bz, f), w * 1.35f, t, seed);
    }

    /** A drip that stretches downwards with a fat end. */
    private static void drip(MagicMesh m, float x, float y, float z, float len, float r, float t, int seed) {
        if (r < 0.01f) return;
        float l = len * (0.55f + 0.45f * frac(t * 0.035f + seed * 0.29f));
        for (int i = 0; i < 6; i++) { float f = i / 5f; X[i] = x; Y[i] = y - l * f; Z[i] = z; W[i] = r * (i == 0 ? 0.95f : i == 1 ? 0.45f : i == 2 ? 0.28f : i == 3 ? 0.32f : i == 4 ? 0.62f : 0.1f); }
        rope(m, 6, 5, 1);
        lump(m, x, y - l * 0.86f, z, 0, -1, 0, r * 0.72f, 0.35f, t, seed, 6);
    }

    /** A thick splotch on a floor at height y: a wavy rim that stands up and catches the light, a darker middle. */
    private static void puddle(MagicMesh m, float cx, float y, float cz, float r, float thick, float t, int seed, int sides, int deep) {
        if (r < 0.05f) return;
        int n = m.some(sides, 10);
        for (int k = 0; k <= 4; k++) for (int i = 0; i <= n; i++) {
            float a = (i % n) * TAU / n, wave = 1 + 0.15f * sin(a * 3 + seed * 1.7f) + 0.09f * sin(a * 7 - seed + t * 0.07f);
            float q = k == 0 ? 0 : k == 1 ? 0.55f : k == 2 ? 0.80f : k == 3 ? 0.93f : 1, h = k == 0 ? 0.07f : k == 1 ? 0.05f : k == 2 ? 0.17f : k == 3 ? 0.14f : 0.012f;
            float c = cos(a), s = sin(a), px = cx + c * q * r * wave, pz = cz + s * q * r * wave, py = y + h * thick;
            float out = k == 2 ? -0.65f : k == 3 ? 0.45f : k == 4 ? 0.9f : 0.06f * sin(a * 5 + seed), up = k == 2 || k == 3 ? 0.75f : 1;
            int col = wet(m, px, py, pz, c * out, up, s * out, 1);
            if (k < 2) col = blend(col, deep, 0.45f);
            if (k == 4) col = blend(col, DEEP, 0.35f);
            m.node(px, py, pz, 0.4f, 0.4f, col);
        }
        m.net(MOON, false, n + 1);
        for (int j = 0, many = r > 0.7f ? m.some(r > 2 ? 9 : 4, 2) : 0; j < many; j++) {      // long wet shines and dark clots on it
            float a = seed * 1.3f + j * 2.4f, q = r * (j % 3 == 2 ? 0.45f : 0.68f), w = Math.min(0.11f, 0.05f * r) + 0.02f;
            if (j % 4 == 3) { glob(m, cx + cos(a + 1) * q * 0.8f, y + 0.05f * thick, cz + sin(a + 1) * q * 0.8f, 0, 1, 0, w * 2.4f, -0.3f, t, j, 6, 1); continue; }
            for (int i = 0; i < 5; i++) { float b = a + (i - 2) * 0.11f; m.point(cx + cos(b) * q, y + 0.19f * thick, cz + sin(b) * q, w * (i == 0 || i == 4 ? 0.15f : 1), 0xD8FFFFE8); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
    }

    /** A bubble of mucus: a thin skin, thick at its rim, with a glint. */
    private static void bubble(MagicMesh m, float x, float y, float z, float r, float t, int seed, float left) {
        if (r < 0.04f || left < 0.05f) return;
        m.facing(x, y, z, E);
        int n = m.some(12, 7);
        for (int row = 0; row < 4; row++) for (int k = 0; k <= n; k++) {
            float a = (k % n) * TAU / n, q = row == 0 ? 0 : row == 1 ? 0.6f : row == 2 ? 0.86f : 1, o = (float) Math.sqrt(1 - q * q), wob = r * (1 + 0.06f * sin(a * 3 + t * 0.4f + seed)), c = cos(a) * q * wob, s = sin(a) * q * wob;
            int col = row == 3 ? 0xFF4F6C04 : row == 2 ? 0xFFD6EC2C : blend(HIGH, PALE, 0.4f);
            m.node(x + E[3] * c + E[6] * s + E[0] * o * r, y + E[4] * c + E[7] * s + E[1] * o * r, z + E[5] * c + E[8] * s + E[2] * o * r, 0.5f, 0.5f, alpha(col, left * (row == 0 ? 0.30f : row == 1 ? 0.45f : row == 2 ? 0.85f : 1)));
        }
        m.net(SOFT, false, n + 1);
        float gx = -E[3] * 0.38f + E[6] * 0.46f + E[0] * 0.95f, gy = -E[4] * 0.38f + E[7] * 0.46f + E[1] * 0.95f, gz = -E[5] * 0.38f + E[8] * 0.46f + E[2] * 0.95f;
        m.sprite(SOFT, false, x + gx * r, y + gy * r, z + gz * r, r * 0.34f, 0, alpha(0xFFFFFFFF, left));
    }

    /** A speck of stolen magic. */
    private static void mote(MagicMesh m, float x, float y, float z, float r) {
        m.sprite(SOFT, false, x, y, z, r * 1.9f, 0, 0xB02FA8C8);
        m.sprite(SOFT, true, x, y, z, r * 1.2f, 0, MOTE);
        m.sprite(SPARK, true, x, y, z, r * 1.8f, x * 3 + z, 0xD0FFFFFF);
    }

    /** What welled up under the caster's feet when he opened the page. */
    private static void flourish(MagicMesh m, float t) {
        float a = ease(t / 6) * (1 - smooth((t - 14) / 8));
        if (a < 0.02f) return;
        dye();
        puddle(m, 0, 0.01f, 0, 1.25f * a, 1, t, 4, 20, LOW);
        for (int i = 0; i < 6; i++) {
            float g = i * TAU / 6 + 0.4f, h = a * (0.45f + 0.35f * rnd(i, 3)) * sin(PI * clamp((t - i * 0.6f) / 14));
            if (h < 0.05f) continue;
            lump(m, cos(g) * 1.1f, h * 0.55f, sin(g) * 1.1f, 0, -1, 0, 0.12f, 1.6f * h, t, i, 6);
        }
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        dye();
        switch (spell) {
            case 0 -> shot(m, t, dur, len, clamp(p) * 0.2f + 0.95f);
            case 1 -> tendril(m, t, dur, len);
            case 2 -> lob(m, t, dur, len);
            case 6 -> sheet(m, t, dur, len);
            case 9 -> drift(m, t, dur, len);
            case 10 -> spit(m, t, dur, len);
            case 11 -> siphon(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Mucus Shot: a fat snot blob fired like a slingshot, two strings stretching back to both sides until they snap. */
    private static void shot(MagicMesh m, float t, float dur, float len, float s) {
        float hx = len * clamp(t / dur), grow = smooth((hx - 0.1f) / 3.0f), r = 0.95f * s * grow, y = 0.08f * sin(t * 1.7f), snap = dur * 0.72f;
        float fade = 1 - smooth((t - dur + 2) / 2);
        r *= fade;
        float back = Math.max(0.6f, hx - 6.5f);                                          // the tail of goo it drags
        if (hx > back + 0.8f) {
            for (int i = 0; i < 12; i++) { float f = i / 11f; X[i] = mix(back, hx - r * 0.7f, f); Y[i] = y - 0.5f * (1 - f) * (1 - f) + 0.2f * (1 - f) * sin(f * 9 - t * 1.5f); Z[i] = 0.3f * (1 - f) * sin(f * 7 + t); W[i] = r * (0.15f + 0.6f * f + 0.14f * sin(i * 2.1f - t)); }
            rope(m, 12, 6, 1);
        }
        lump(m, hx, y, 0, 1, 0, 0, r, 0.55f, t, 1, 16);
        for (int i = 0; i < 6; i++) {                                                   // the lumps that make it snot and no ball
            float a = i * TAU / 6 + t * 0.35f, b = -0.35f + 0.5f * rnd(i, 5);
            lump(m, hx + b * r * 1.5f, y + sin(a) * r * 0.85f, cos(a) * r * 0.85f, 1, sin(a) * 0.4f, cos(a) * 0.4f, r * (0.32f + 0.2f * rnd(i, 2)), 0.5f, t, i + 3, 8);
        }
        bubble(m, hx + r * 0.6f, y + r * 0.7f, -r * 0.55f, r * 0.34f, t, 2, fade);
        float old = clamp((t - snap) / 6);
        for (int side = -1; side <= 1; side += 2) {
            float ax = 0.9f, ay = -0.25f, az = side * 2.5f, hz = side * r * 0.5f;
            if (t < snap) thread(m, ax, ay, az, hx - r * 0.5f, y, hz, 0.12f, 0.15f, t, side + 3);
            else if (old < 1) {                                                         // snapped: both ends spring back and droop
                float sx = len * snap / dur * 0.6f;
                thread(m, ax, ay, az, mix(ax, sx, 0.55f * (1 - old)), ay - 1.0f * old, mix(az, hz, 0.55f * (1 - old)), 0.5f * old, 0.11f * (1 - old), t, side + 3);
                thread(m, hx - r * 0.6f, y, 0, hx - r - 2.6f * (1 - old), y - 0.9f * old, side * 0.9f, 0.3f * old, 0.09f * (1 - old), t, side + 8);
            }
            lump(m, ax, ay - 0.6f * old, az, 0, -1, 0, 0.27f * (1 - old), 0.5f, t, side + 5, 8);
        }
        if (t < 11) {                                                                   // the splash off the hand, wide to both sides
            float e = ease(t / 7), k = 1 - smooth((t - 6) / 5);
            for (int i = 0; i < 11; i++) {
                float a = i * TAU / 11 + 0.3f, rr = (0.6f + 2.2f * e) * (0.8f + 0.3f * rnd(i, 7)), cy = sin(a) * rr * 0.7f - 0.02f * t * t * 0.4f, cz = cos(a) * rr;
                lump(m, 1.5f + e * 0.8f, cy, cz, 0.4f, sin(a), cos(a), 0.23f * k, 1.4f, t, i, 7);
            }
        }
        for (int i = 1, n = m.some(10, 5); i <= n; i++) {                               // what it sheds on the way
            float f = i / (n + 1f), age = t - dur * f;
            if (age <= 0) continue;
            float z = (i % 2 == 0 ? 1 : -1) * (0.7f + 0.9f * rnd(i, 8)) * ease(age / 5), dy = -0.2f - 0.022f * age * age, k = fade * (1 - clamp(age / 22));
            if (dy > -1.45f) lump(m, len * f, dy, z, 0.2f, -1, 0, 0.3f * k, 0.9f, t, i, 7);
            else puddle(m, len * f, -1.49f, z, 0.7f * k, 0.8f, t, i, 12, LOW);
        }
    }

    /** Mucus Tendril: a thick tentacle of goo swings out from the side, lashes across the line and hauls back. */
    private static void tendril(MagicMesh m, float t, float dur, float len) {
        float k = t / dur, grow = ease(k / 0.3f), back = smooth((k - 0.72f) / 0.28f), bow = mix(3.6f, -2.0f, smooth((k - 0.18f) / 0.45f)), thick = 1 - smooth((k - 0.82f) / 0.18f);
        float upTo = grow * (1 - 0.72f * back);
        int n = 22;
        for (int i = 0; i < n; i++) {
            float f = upTo * i / (n - 1f), hump = sin(PI * f);
            X[i] = mix(0.9f, len, f);
            Y[i] = mix(-1.3f, -0.35f, f) + 0.55f * hump + 0.16f * sin(f * 11 - t * 1.4f);
            Z[i] = mix(1.7f, 0, f) + bow * hump * (0.5f + 0.5f * f) + 0.14f * sin(f * 8 + t * 1.1f);
            W[i] = thick * (mix(0.5f, 0.2f, i / (n - 1f)) + 0.12f * sin(i * 1.35f - t * 1.3f));
        }
        rope(m, n, 9, 1);
        float tx = X[n - 1], ty = Y[n - 1], tz = Z[n - 1], dx = tx - X[n - 3], dy = ty - Y[n - 3], dz = tz - Z[n - 3], l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        for (int i = 3; i < n - 2; i += 2) {                                            // suckers along it, and strings that hang off
            float x = X[i], y = Y[i], z = Z[i], w = W[i];
            drop(m, x, y - w * 0.95f, z, w * 0.45f, t, i);
            if (i % 6 == 3) drip(m, x, y - w * 0.6f, z, 1.5f * thick, 0.2f, t, i);
            if (i % 6 == 5 && y > -0.9f) thread(m, x, y, z, x - 0.8f, -1.45f, z * 1.15f, 0.25f, 0.11f * thick * (1 - back), t, i);
        }
        lump(m, tx + dx * 0.25f, ty + dy * 0.25f, tz + dz * 0.25f, dx, dy, dz, 0.55f * thick, 0.35f, t, 2, 14);                 // the club at its end, with three hooked lobes
        for (int i = 0; i < 3; i++) {
            float a = i * TAU / 3 + 0.5f, uy = sin(a), uz = cos(a);
            lump(m, tx + dx * 0.55f, ty + uy * 0.42f * thick, tz + uz * 0.42f * thick, dx, uy * 0.8f, uz * 0.8f, 0.22f * thick, 0.9f, t, i, 7);
        }
        lump(m, 0.9f, -1.35f, 1.7f, 0, 1, 0, 0.45f * thick * grow, 0.4f, t, 9, 9);
        if (back > 0 && back < 1) for (int i = 0; i < 4; i++) {                         // what it rips loose flies back to the caster
            float f = clamp(1 - back + 0.1f * i), a = i * 1.7f;
            lump(m, mix(1.2f, len, f), -0.3f + sin(a) * 0.7f, cos(a) * 1.0f, -1, 0, 0, 0.16f, 1.8f, t, i + 4, 6);
        }
    }

    /** Sticky Field's throw: a heavy glob lobbed high, three smaller ones winding round it on strings. */
    private static void lob(MagicMesh m, float t, float dur, float len) {
        float k = clamp(t / (dur - 1)), x = len * k, y = 2.2f * sin(PI * k) - 0.5f * k, grow = smooth((x - 0.2f) / 3), fade = 1 - smooth((t - dur + 1.5f) / 1.5f);
        lump(m, x, y, 0, 1, 0.7f * cos(PI * k), 0, (1.15f + x / 18) * grow * fade, 0.45f, t, 3, 15);
        if (x > 2) {
            for (int i = 0; i < 12; i++) { float f = Math.max(0, k - 0.45f) + Math.min(k, 0.45f) * i / 11f; X[i] = len * f; Y[i] = 2.2f * sin(PI * f) - 0.5f * f; Z[i] = 0; W[i] = (0.03f + 0.5f * i * i / 121f) * fade; }
            rope(m, 12, 6, 1);
        }
        for (int i = 0; i < 3; i++) {
            float a = i * TAU / 3 + t * 0.85f, rr = (2.0f + x / 14) * sin(PI * Math.min(0.8f, k * 0.9f + 0.1f)), ox = x - 0.5f - 0.3f * i, oy = y + sin(a) * rr, oz = cos(a) * rr;
            lump(m, ox, oy, oz, 1, -sin(a) * 0.6f, -cos(a) * 0.6f, (0.45f + x / 40) * grow * fade, 0.9f, t, i, 9);
            thread(m, x - 0.2f, y, 0, ox, oy, oz, 0.1f, 0.075f * grow * fade, t, i);
        }
        for (int i = 1; i <= 7; i++) {
            float f = k - i * 0.07f;
            if (f <= 0) continue;
            float fx = len * f, fy = 2.2f * sin(PI * f) - 0.5f * f - 0.11f * i * i * 0.3f;
            lump(m, fx, fy, (i % 2 == 0 ? 0.35f : -0.35f), 1, 0.4f, 0, 0.2f * (1 - i / 8f) * fade * smooth((fx - 0.5f) / 2), 1.1f, t, i, 6);
        }
    }

    /** Smother's throw: a torn blanket of mucus that opens wide and folds its corners forward round the foe. */
    private static void sheet(MagicMesh m, float t, float dur, float len) {
        float k = clamp(t / (dur - 1)), x = 1.6f + (len - 1.6f) * k * k * (3 - 2 * k), open = 0.35f + 1.95f * sin(PI * Math.min(0.92f, k * 1.05f)), cup = smooth((k - 0.45f) / 0.5f), fade = 1 - smooth((t - dur + 1) / 1);
        int n = 6;
        for (int j = 0; j <= n; j++) for (int i = 0; i <= n; i++) {
            float u = 2f * i / n - 1, v = 2f * j / n - 1, far = (u * u + v * v) * 0.5f, ragged = 1 + 0.16f * sin(i * 2.7f + j * 4.1f);
            float px = x - 0.55f * open * far * (1 - cup) + 0.95f * far * cup * open + 0.14f * sin(u * 4 + v * 3 + t * 1.4f), py = v * open * ragged * (1 - 0.3f * far), pz = u * open * ragged * (1 - 0.3f * far);
            int col = blend(wet(m, px, py, pz, -1, 0.5f + v * 0.8f + 0.5f * sin(u * 5 + t), u * 0.8f + 0.5f * sin(v * 5 - t), 1), HIGH, 0.25f);
            m.node(px, py, pz, 0.5f, 0.5f, alpha(col, fade * (far > 0.75f ? 0.75f : 0.97f - 0.2f * ((i + j) % 2))));
        }
        m.net(SOFT, false, n + 1);
        for (int i = 0; i < 5; i++) {                                                   // wet shines and clots on it
            float u = (rnd(i, 111) - 0.5f) * 1.2f, v = (rnd(i, 112) - 0.3f) * 1.1f, px = x - 0.12f;
            if (i < 2) lump(m, px, v * open * 0.8f, u * open * 0.8f, 1, 0, 0, 0.24f * fade, -0.1f, t, i, 8);
            thread(m, px, v * open * 0.7f + 0.1f, u * open * 0.7f, px, v * open * 0.7f - 0.3f * open * 0.5f, u * open * 0.7f + 0.1f, 0, 0.05f * fade, t, i);
            m.sprite(SOFT, false, px - 0.1f, v * open * 0.6f, u * open * 0.6f, 0.11f, 0, alpha(0xFFFFFFFF, fade));
        }
        for (int i = 0; i < 4; i++) {
            float u = i % 2 == 0 ? -1 : 1, v = i < 2 ? -1 : 1, px = x - 0.55f * open * (1 - cup) + 0.95f * cup * open, py = v * open * 0.75f, pz = u * open * 0.75f;
            thread(m, x, 0, 0, px, py, pz, -0.05f * v, 0.14f * fade, t, i + 2);                 // the thick ribs of it
            lump(m, px, py, pz, 1, v * 0.3f, u * 0.3f, 0.3f * fade, 0.5f, t, i, 8);
            thread(m, 0.8f, -0.7f, u * 0.9f, px, py, pz, 0.35f, 0.06f * fade, t, i + 7);
        }
        lump(m, x + 0.1f, 0, 0, 1, 0, 0, 0.5f * fade * smooth(x / 2.5f), 0.3f, t, 8, 11);
    }

    /** Bubble Burst's cast: a swarm of bubbles wobbling out to the mark. */
    private static void drift(MagicMesh m, float t, float dur, float len) {
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float k = clamp((t - i * 0.55f) / (dur - 6)), side = (i % 2 == 0 ? 1 : -1) * (0.6f + 1.7f * rnd(i, 3));
            if (k <= 0 || t > dur - 0.5f) continue;
            float x = 0.9f + (len - 0.9f) * k, y = -0.3f + (rnd(i, 5) - 0.3f) * 2.2f * sin(PI * k) + 0.18f * sin(t * 0.8f + i * 2), z = side * sin(PI * (0.12f + 0.76f * k)) + 0.2f * sin(t * 0.6f + i);
            bubble(m, x, y, z, (0.36f + 0.42f * rnd(i, 7)) * smooth(x / 2), t, i, 1);
        }
    }

    /** Mucus Spit: a wide fan of gobs, strings still hanging from the mouth, small splats where they land. */
    private static void spit(MagicMesh m, float t, float dur, float len) {
        float fade = 1 - smooth((t - dur + 4) / 4);
        for (int i = 0, n = m.some(30, 14); i < n; i++) {
            float age = t - 3.5f * rnd(i, 1);
            if (age <= 0) continue;
            float az = (i / (n - 1f) - 0.5f) * 1.9f + 0.12f * (rnd(i, 2) - 0.5f), el = (rnd(i, 3) - 0.42f) * 0.42f, far = len * (0.62f + 0.45f * rnd(i, 4)), k = ease(age / 8);
            float x = cos(az) * far * k + 0.5f, z = sin(az) * far * k, y = sin(el) * far * k - 0.012f * age * age, r = (i % 9 == 0 ? 0.42f : 0.1f + 0.14f * rnd(i, 6)) * smooth((x + Math.abs(z)) / 2.2f) * fade;
            if (y > -1.4f) {
                lump(m, x, y, z, cos(az), sin(el) - 0.2f * age / 8, sin(az), r, 2.6f * (1 - k) + 1.1f, t, i, 8);
                if (i % 3 == 1 && k < 0.96f) thread(m, 0.9f, -0.45f, az * 0.5f, x, y, z, 0.3f * k, 0.16f * (1 - 0.6f * k), t, i);
            } else puddle(m, x, -1.49f, z, (0.5f + 0.45f * rnd(i, 6)) * fade, 1, t, i, 11, LOW);
        }
        if (t < 10) {                                                                   // strings of spit stretched in a wide mouth at the hand
            float o = ease(t / 4), g = 1 - smooth((t - 6) / 4);
            for (int i = -2; i <= 2; i++) if (i != 0) thread(m, 1.3f, 0.55f * o, i * 0.55f * o, 1.3f, -0.75f * o, i * 0.55f * o, 0, 0.09f * g, t, i + 4);
            thread(m, 1.3f, 0.55f * o, -1.25f * o, 1.3f, 0.55f * o, 1.25f * o, 0.2f, 0.11f * g, t, 1);
            thread(m, 1.3f, -0.75f * o, -1.25f * o, 1.3f, -0.75f * o, 1.25f * o, 0.15f, 0.11f * g, t, 2);
        }
    }

    /** Siphoning Mucus: a sucking sac with open lips, drawing a long hose behind it through which the stolen magic crawls home. */
    private static void siphon(MagicMesh m, float t, float dur, float len) {
        float hx = len * clamp(t / dur), grow = smooth((hx - 0.2f) / 3), fade = 1 - smooth((t - dur + 2) / 2);
        int n = 34;
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), bulge = Math.max(0, sin(i * 0.95f + t * 1.25f)); bulge *= bulge * bulge;
            X[i] = mix(0.9f, hx, f);
            Z[i] = 0.9f * (1 - f) + 1.9f * sin(PI * f) * Math.min(1, hx / 8);
            Y[i] = -0.75f * (1 - f) - 0.45f * sin(PI * f) + 0.12f * sin(f * 9 - t * 0.6f) * f;
            W[i] = (0.36f + 0.36f * bulge) * fade * smooth((X[i] - 0.2f) / 1.5f) * (1 + X[i] / 30);
        }
        rope(m, n, 6, 1);
        float r = (1.05f + hx / 22) * grow * fade * (1 + 0.14f * sin(t * 1.6f));
        lump(m, hx, 0, 0, 1, 0, 0, r, 0.6f, t, 4, 13);
        for (int i = 0; i < 4; i++) {                                                   // four lips that gape forwards
            float a = i * TAU / 4 + 0.79f + t * 0.12f, open = 0.95f + 0.35f * sin(t * 1.3f);
            for (int q = 0; q < 5; q++) { float f = q / 4f; X[q] = hx + 1.35f * f * grow; Y[q] = sin(a) * open * sin(PI * 0.75f * f) * grow; Z[q] = cos(a) * open * sin(PI * 0.75f * f) * grow; W[q] = 0.22f * (1 - 0.75f * f) * fade; }
            rope(m, 5, 6, 1);
            drop(m, X[4], Y[4], Z[4], 0.1f * grow * fade, t, i);
        }
        for (int i = 0; i < 5; i++) {
            float f = 1 - frac(t * 0.07f + i * 0.2f);
            if (hx * f < 2.0f) continue;
            mote(m, mix(0.9f, hx, f), -0.75f * (1 - f) - 0.45f * sin(PI * f) + 0.45f, 0.9f * (1 - f) + 1.9f * sin(PI * f) * Math.min(1, hx / 8), 0.3f * fade);
        }
        float k = ease(t / 5) * (1 - smooth((t - 14) / 8));                             // the coil where the hose leaves the hand
        if (k > 0.05f) {
            for (int q = 0; q < 20; q++) { float a = q * TAU * 1.6f / 19 + t * 0.25f, rr = 0.55f + 0.035f * q; X[q] = 1.0f + 0.02f * q; Y[q] = -0.5f + sin(a) * rr * k; Z[q] = 0.95f + cos(a) * rr * k; W[q] = 0.11f * k * (1 - q / 24f); }
            rope(m, 20, 5, 1);
        }
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        dye();
        if (dur <= 22 || (spell == 7 && r < 2)) { flourish(m, t); return true; }           // the ring the book opens round the caster's feet
        float a = ease(t / 8), k = 1 - smooth((t - dur + 12) / 12);
        if (a * k < 0.02f) return true;
        switch (spell) {
            case 2 -> field(m, t, r, a, k);
            case 3 -> slick(m, t, r, a, k);
            case 7 -> wall(m, t, dur, ease(t / 9), k);
            case 8 -> trail(m, t, r, a, k);
            case 9 -> swarm(m, t, r, a, k);
            case 14 -> whirl(m, t, r, ease(t / 6), 1 - smooth((t - dur + 7) / 7));
            default -> { return false; }
        }
        return true;
    }

    /** Sticky Field: a wide swamp of goo with six dripping posts, webbed together by strings, and stolen magic rising out of it. */
    private static void field(MagicMesh m, float t, float r, float a, float k) {
        float wide = r * a * k;
        puddle(m, 0, 0.01f, 0, wide, 1.3f, t, 2, 28, LOW);
        puddle(m, r * 0.22f, 0.07f, -r * 0.18f, wide * 0.45f, 1.1f, t, 7, 14, DEEP);
        int posts = 6;
        float high = 2.0f * ease((t - 3) / 12) * k;
        if (high > 0.05f) for (int i = 0; i < posts; i++) {
            float g = i * TAU / posts + 0.26f, h = high * (0.8f + 0.4f * rnd(i, 3)), x = cos(g) * r * 0.82f, z = sin(g) * r * 0.82f, lean = 0.18f * sin(t * 0.09f + i);
            for (int q = 0; q < 6; q++) { float f = q / 5f; X[q] = x + lean * f * f; Y[q] = h * f; Z[q] = z + lean * f * f * 0.5f; W[q] = (q == 0 ? 0.55f : q == 1 ? 0.30f : q == 2 ? 0.17f : q == 3 ? 0.15f : q == 4 ? 0.2f : 0.3f) * k; }
            rope(m, 6, 6, 1);
            lump(m, x + lean, h + 0.05f, z + lean * 0.5f, 0, -1, 0, 0.33f * k, 0.25f, t, i, 9);
            float g2 = (i + 1) * TAU / posts + 0.26f, h2 = high * (0.8f + 0.4f * rnd((i + 1) % posts, 3)), x2 = cos(g2) * r * 0.82f, z2 = sin(g2) * r * 0.82f;
            thread(m, x + lean, h * 0.95f, z, x2, h2 * 0.95f, z2, 0.75f * high / 2, 0.09f * k, t, i);
            thread(m, x + lean * 0.5f, h * 0.65f, z, cos(g + 0.5f) * r * 0.2f, 0.08f, sin(g + 0.5f) * r * 0.2f, 0.25f, 0.075f * k, t, i + 9);
            if (i % 2 == 0) drip(m, x + lean + 0.25f, h, z, 0.8f, 0.11f * k, t, i);
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) {
            float c = frac(t * 0.035f + rnd(i, 11)), g = rnd(i, 12) * TAU, q = (float) Math.sqrt(rnd(i, 13)) * r * 0.75f * a;
            if (c < 0.85f) bubble(m, cos(g) * q, 0.1f + 0.22f * c, sin(g) * q, (0.1f + 0.3f * c) * k, t, i, k);
            else for (int d = 0; d < 4; d++) { float e = (c - 0.85f) / 0.15f, da = d * TAU / 4; drop(m, cos(g) * q + cos(da) * 0.55f * e, 0.3f + 0.3f * e, sin(g) * q + sin(da) * 0.55f * e, 0.08f * (1 - e) * k, t, d); }
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float c = frac(t * 0.025f + rnd(i, 21)), g = rnd(i, 22) * TAU + t * 0.04f, q = (float) Math.sqrt(rnd(i, 23)) * r * 0.7f * (1 - 0.5f * c);
            mote(m, cos(g) * q, 0.25f + 2.4f * c, sin(g) * q, 0.12f * sin(PI * c) * k * a);
        }
    }

    /** What Engulfing Tide leaves: a thin slick with strings still standing up out of it. */
    private static void slick(MagicMesh m, float t, float r, float a, float k) {
        for (int i = 0; i < 7; i++) {
            float g = i * TAU / 7 + 0.9f, q = i == 0 ? 0 : r * (i % 2 == 0 ? 0.72f : 0.45f);
            puddle(m, cos(g) * q, 0.012f + 0.002f * i, sin(g) * q, (i == 0 ? 0.34f * r : (0.2f + 0.12f * rnd(i, 34)) * r) * (0.6f + 0.4f * a) * k, 1, t, i + 9, 11, i % 3 == 0 ? DEEP : LOW);
        }
        for (int i = 0, n = m.some(8, 5); i < n; i++) {
            float g = i * TAU / n + 0.2f, q = r * (i % 2 == 0 ? 0.72f : 0.42f), x = cos(g) * q, z = sin(g) * q, h = (1.1f + 0.8f * rnd(i, 4)) * ease((t - 8) / 14) * k;
            if (h < 0.05f) continue;
            thread(m, x, 0.08f, z, x + cos(g + 1.6f) * 0.9f, h, z + sin(g + 1.6f) * 0.9f, -0.15f, 0.12f * k, t, i);
            thread(m, x + cos(g + 1.6f) * 0.9f, h, z + sin(g + 1.6f) * 0.9f, x + cos(g + 1.6f) * 1.8f, 0.08f, z + sin(g + 1.6f) * 1.8f, -0.1f, 0.10f * k, t, i + 3);
            drip(m, x + cos(g + 1.6f) * 0.9f, h, z + sin(g + 1.6f) * 0.9f, h * 0.7f, 0.11f * k, t, i);
        }
        for (int i = 0; i < 5; i++) { float c = frac(t * 0.04f + rnd(i, 31)), g = rnd(i, 32) * TAU, q = (0.3f + 0.6f * rnd(i, 33)) * r; bubble(m, cos(g) * q, 0.12f + 0.3f * c, sin(g) * q, (0.12f + 0.24f * c) * k, t, i, k * (1 - smooth((c - 0.85f) / 0.15f))); }
    }

    /** Absorption Wall: a thick dripping curtain that swallows arrows and drinks the magic of whoever stands beyond it. */
    private static void wall(MagicMesh m, float t, float dur, float up, float k) {
        float high = 3.15f * up * (0.25f + 0.75f * k), half = 2.75f, thick = 0.62f;
        if (high < 0.05f) return;
        int cols = m.some(18, 10), rows = 6;
        for (int side = -1; side <= 1; side += 2) {
            for (int j = 0; j <= rows; j++) for (int i = 0; i <= cols; i++) {
                float u = 2f * i / cols - 1, v = j / (float) rows, z = u * half * (1 + 0.04f * sin(v * 9 + t * 0.2f)), y = v * high * (1 + 0.07f * sin(i * 1.7f + t * 0.13f) * v);
                float wave = sin(z * 2.6f + y * 1.3f - t * 0.17f * side) * 0.5f + sin(z * 1.1f - y * 3.1f + t * 0.11f) * 0.5f, x = side * (thick + 0.14f * wave + 0.22f * (1 - v) * (1 - v)) * (1 - 0.5f * smooth((Math.abs(u) - 0.8f) / 0.2f));
                int col = wet(m, x, y, z, side, -0.6f * cos(z * 1.3f + y * 3 + t * 0.1f), 0.7f * cos(z * 2.6f + y * 1.3f - t * 0.17f * side), 1);
                m.node(x, y, z, 0.5f, 0.5f, alpha(col, k * (j == rows || i == 0 || i == cols ? 0.95f : 0.55f + 0.2f * wave)));
            }
            m.net(SOFT, false, cols + 1);
        }
        for (int i = 0; i < 24; i++) { float u = i / 23f * 2 - 1; X[i] = 0; Z[i] = u * half; Y[i] = high * (1 + 0.07f * sin(u * half * 2.6f + t * 0.13f)); W[i] = (0.42f + 0.1f * sin(i * 1.9f + t * 0.2f)) * k * (i == 0 || i == 23 ? 0.5f : 1); }
        rope(m, 24, 9, 1);
        for (int side = -1; side <= 1; side += 2) {
            for (int q = 0; q < 8; q++) { float f = q / 7f; X[q] = 0; Z[q] = side * half * (1 + 0.05f * sin(q * 2.1f)); Y[q] = high * f; W[q] = (0.42f - 0.2f * sin(PI * f)) * k; }
            rope(m, 8, 7, 1);
        }
        for (int i = 0; i < 9; i++) {
            float z = (i / 8f * 2 - 1) * half * 0.92f, side = i % 2 == 0 ? -1 : 1;
            drip(m, side * 0.42f, high, z, high * (0.3f + 0.45f * rnd(i, 4)), 0.2f * k, t * 0.7f, i);
            lump(m, side * (0.55f + 0.2f * rnd(i, 6)), 0.12f, z + 0.2f, side, 0, 0.3f, (0.26f + 0.18f * rnd(i, 7)) * k * up, 0.35f, t * 0.3f, i, 8);
        }
        for (int i = 0; i < 3; i++) puddle(m, 0, 0.01f, (i - 1) * 2.0f, 1.35f * up * k, 1, t, i + 2, 16, LOW);
        for (int i = 0; i < 4; i++) {                                                   // arrows that fly in from beyond, stick and sink away
            float c = frac(t * 0.028f + i * 0.27f), z = (rnd(i, 41) - 0.5f) * half * 1.5f, y = high * (0.28f + 0.5f * rnd(i, 42)), x = c < 0.18f ? mix(5.5f, 0.75f, c / 0.18f) : mix(0.75f, -0.1f, (c - 0.18f) / 0.82f);
            if (t > dur - 14) continue;
            box(m, x + 0.4f, y, z, 0.55f, 0, 0, 0, 0.05f, 0, 0, 0, 0.05f, 0xFF4A3216, 0xFFB08A50, 1);
            box(m, x + 0.9f, y, z, 0.14f, 0, 0, 0, 0.17f, 0, 0, 0, 0.025f, 0xFF9AA0A8, 0xFFF4F6FA, 1);
            box(m, x + 0.9f, y, z, 0.14f, 0, 0, 0, 0.025f, 0, 0, 0, 0.17f, 0xFF9AA0A8, 0xFFF4F6FA, 1);
            if (c > 0.16f && c < 0.45f) {                                               // the ripple where it went in
                float e = (c - 0.16f) / 0.29f;
                for (int q = 0; q <= 14; q++) { float g = q * TAU / 14; m.point(thick + 0.28f, y + sin(g) * (0.15f + 0.9f * e), z + cos(g) * (0.15f + 0.9f * e), 0.09f * (1 - e), alpha(PALE, 1 - e * 0.5f)); }
                m.ribbon(RIBBON, false, 1, 0);
            }
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {
            float c = frac(t * 0.04f + rnd(i, 51)), z = (rnd(i, 52) - 0.5f) * 5.0f, x = mix(4.0f, 0.7f, c * c);
            mote(m, x, 0.7f + 1.8f * rnd(i, 53), z * (1 - 0.3f * c), 0.13f * sin(PI * c) * k * up);
        }
    }

    /** Sticky Trail: one gluey footprint patch, strings pulled up where a foot came loose. */
    private static void trail(MagicMesh m, float t, float r, float a, float k) {
        float s = r / 2;
        puddle(m, 0, 0.015f, 0, 1.75f * s * a * k, 1.1f, t, 5, 18, LOW);
        for (int i = 0; i < 2; i++) puddle(m, (i == 0 ? -0.45f : 0.5f) * s, 0.09f, (i == 0 ? -0.55f : 0.55f) * s, 0.55f * s * a * k, 1.2f, t, i + 8, 11, DEEP);
        float snap = smooth((t - 34) / 8);
        for (int i = 0; i < 4; i++) {
            float g = i * TAU / 4 + 0.6f, q = 1.15f * s, x = cos(g) * q, z = sin(g) * q, h = (1.05f + 0.55f * rnd(i, 4)) * ease((t - i) / 10) * k;
            if (snap < 1) { float top = h * (1 - 0.75f * snap); thread(m, x, 0.1f, z, x * 0.45f, top, z * 0.45f, -0.1f * (1 - snap) + 0.2f * snap, 0.11f * k, t, i); drop(m, x * 0.45f, top, z * 0.45f, 0.15f * k, t, i); }
            else lump(m, x * 0.45f, 0.14f, z * 0.45f, 0, -1, 0, 0.17f * k, 0.1f, t, i, 7);
        }
        for (int i = 0; i < 3; i++) { float c = frac(t * 0.05f + i * 0.33f), g = i * 2.3f + 1; bubble(m, cos(g) * 0.7f * s, 0.14f + 0.2f * c, sin(g) * 0.7f * s, (0.08f + 0.2f * c) * k * a, t, i, k * (1 - smooth((c - 0.85f) / 0.15f))); }
    }

    /** Bubble Burst's mark: bubbles hovering over the ground they will burst on. */
    private static void swarm(MagicMesh m, float t, float r, float a, float k) {
        for (int i = 0, n = m.some(11, 6); i < n; i++) {
            float g = i * 2.4f + t * 0.012f, q = r * (float) Math.sqrt((i + 0.5f) / n) * 0.95f, y = (0.6f + 2.2f * rnd(i, 3)) + 0.22f * sin(t * 0.17f + i * 1.9f), leave = 1 - smooth((t - 14 - 5 * i) / 6);
            float x = cos(g) * q, z = sin(g) * q, rr = (0.3f + 0.36f * rnd(i, 5)) * ease((t - i * 0.7f) / 7);
            bubble(m, x, y, z, rr, t, i, k * (0.35f + 0.65f * leave));
            drip(m, x, y - rr * 0.9f, z, 0.55f, 0.075f * leave * k, t, i);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float g = i * TAU / n + 0.1f * sin(i * 4.0f);
            puddle(m, cos(g) * r * a, 0.012f, sin(g) * r * a, (0.3f + 0.45f * rnd(i, 6)) * k, 1.4f, t, i, 9, LOW);
        }
    }

    /** Mucus Whirlpool: four thick arms of goo winding inwards, a twisting spout in the middle, gobs dragged round. */
    private static void whirl(MagicMesh m, float t, float r, float a, float k) {
        float turn = -t * 0.3f, wide = r * a;
        if (k < 0.02f) return;
        puddle(m, 0, 0.012f, 0, wide * k, 0.7f, t, 3, 40, DEEP);
        for (int arm = 0; arm < 4; arm++) {
            int n = 26;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), q = wide * (1 - 0.92f * f), g = arm * TAU / 4 + f * 4.4f + turn;
                X[i] = cos(g) * q; Z[i] = sin(g) * q; Y[i] = 0.12f + (0.45f * sin(PI * f) * (1 + sin(arm * 2 + f * 9 - t * 0.4f)) * 0.7f + 1.15f * f * f * f) * a;
                W[i] = (0.06f + 0.42f * sin(PI * Math.min(1, f * 0.9f + 0.05f))) * k * (r / 5);
            }
            rope(m, n, 7, 1);
            float g = arm * TAU / 4 + 1.5f + turn, q = wide * 0.68f;
            drip(m, cos(g) * q, 0.55f, sin(g) * q, 0.4f, 0.09f * k, t, arm);
        }
        for (int strand = 0; strand < 3; strand++) {
            int n = 14;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), g = strand * TAU / 3 + f * 6.5f - t * 0.55f, q = (0.18f + 0.75f * f * f) * (r / 5);
                X[i] = cos(g) * q; Z[i] = sin(g) * q; Y[i] = 0.3f + 4.0f * f * a * k; W[i] = (0.36f - 0.27f * f) * k * (r / 5);
            }
            rope(m, n, 6, 1);
            drop(m, X[n - 1], Y[n - 1], Z[n - 1], 0.22f * k, t, strand);
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float c = frac(rnd(i, 61) + t * 0.035f), q = wide * (1.05f - c), g = rnd(i, 62) * TAU - t * (0.18f + 0.35f * c);
            lump(m, cos(g) * q, 0.45f + 0.8f * sin(PI * c) * rnd(i, 63), sin(g) * q, sin(g) - 0.4f * cos(g), 0, -cos(g) - 0.4f * sin(g), (0.14f + 0.2f * rnd(i, 64)) * k * sin(PI * c), 1.4f, t, i, 7);
        }
        for (int i = 0; i < 6; i++) { float g = i * TAU / 6 - t * 0.2f; bubble(m, cos(g) * wide * 0.8f, 0.22f, sin(g) * wide * 0.8f, 0.24f * k, t, i, k); }
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        dye();
        switch (spell) {
            case 0 -> splash(m, t, dur, 1.05f + 1.75f * p);
            case 1 -> bands(m, t, dur);
            case 3 -> tide(m, t, dur, 4.375f * p);
            case 4 -> coat(m, t, dur);
            case 5 -> snail(m, t, dur);
            case 6 -> smothered(m, t, dur, p);
            case 9 -> pop(m, t, dur, p);
            case 11 -> latch(m, t, dur);
            case 12 -> cocoon(m, t, dur);
            case 13 -> slam(m, t, dur, 3 * p);
            default -> { return false; }
        }
        return true;
    }

    /** The shot's hit: a torn crown of goo leaps up, the foe is strung to the ground. */
    private static void splash(MagicMesh m, float t, float dur, float r) {
        float e = t / dur, k = 1 - smooth((e - 0.68f) / 0.32f), o = ease(t / 4);
        for (int i = 0; i < 9; i++) {
            float g = i * TAU / 9 + 0.2f, far = r * (i % 2 == 0 ? 1.45f : 0.95f) * o, top = (i % 2 == 0 ? 1.9f : 3.0f) * sin(PI * clamp(0.12f + e * 0.8f));
            for (int q = 0; q < 8; q++) { float f = q / 7f; X[q] = cos(g) * far * f; Z[q] = sin(g) * far * f; Y[q] = -0.95f + top * sin(f * 2.0f); W[q] = (0.3f - 0.22f * f) * k; }
            rope(m, 8, 6, 1);
            lump(m, X[7], Y[7], Z[7], cos(g), -0.4f + (1 - e), sin(g), (0.22f + 0.1f * rnd(i, 70)) * k, 0.7f, t, i, 8);
        }
        puddle(m, 0, -0.985f, 0, r * 1.15f * o * k, 1.2f, t, 6, 26, DEEP);
        lump(m, 0, 0.15f, 0, 0, 1, 0, (0.45f + 0.5f * o) * (1 - smooth((t - 3) / 6)), 0.2f, t, 2, 12);
        for (int i = 0; i < 5; i++) {
            float g = i * TAU / 5 + 0.7f, x = cos(g) * r * 0.95f * o, z = sin(g) * r * 0.95f * o, y = 0.55f - 0.18f * i, loose = smooth((e - 0.5f - 0.06f * i) / 0.2f);
            thread(m, cos(g) * 0.3f, y - 0.9f * loose, sin(g) * 0.3f, x, -0.9f, z, 0.25f * o + 0.4f * loose, 0.12f * k * (1 - loose), t, i);
        }
        for (int i = 0, n = m.some(11, 6); i < n; i++) {
            float g = rnd(i, 71) * TAU, q = r * (0.4f + 0.9f * rnd(i, 72)) * ease(t / 9), y = -0.3f + (3.6f * rnd(i, 73) + 1.2f) * (t / dur) * 1.6f - 6.5f * e * e;
            if (y > -0.95f) lump(m, cos(g) * q, y, sin(g) * q, cos(g) * 0.5f, 1 - 3 * e, sin(g) * 0.5f, (0.17f + 0.2f * rnd(i, 74)) * k, 1.0f, t, i, 7);
        }
    }

    /** The tendril's hit: three bands of goo snap round the foe and strings haul it back towards the caster (-x). */
    private static void bands(MagicMesh m, float t, float dur) {
        float o = ease(t / 5), k = 1 - smooth((t - dur + 5) / 5);
        for (int j = 0; j < 3; j++) {
            float y = -0.6f + 0.55f * j, r = mix(2.6f - 0.3f * j, 0.62f, o) + 0.08f * sin(t * 1.3f + j);
            int n = m.some(17, 12);
            for (int i = 0; i < n; i++) {
                float g = i * TAU / (n - 1) + j * 2.1f + t * 0.2f * (j == 1 ? -1 : 1);
                X[i] = cos(g) * r; Z[i] = sin(g) * r; Y[i] = y + 0.14f * sin(g * 2 + j); W[i] = (0.17f + 0.07f * sin(i * 1.5f + j)) * k;
            }
            rope(m, n, 6, 1);
            drip(m, -r * 0.7f, y - 0.05f, r * 0.7f * (j == 1 ? -1 : 1), 0.6f, 0.1f * k, t, j);
        }
        for (int s = -1; s <= 1; s += 2) {                                               // two ends whip up over its head
            float top = 2.6f * o * (1 - 0.4f * smooth((t - 9) / 8));
            for (int q = 0; q < 8; q++) { float f = q / 7f; X[q] = -0.3f * f; Z[q] = s * (0.65f + 1.7f * sin(PI * f * 0.8f) - 0.3f * f); Y[q] = -0.3f + top * f; W[q] = (0.2f - 0.14f * f) * k; }
            rope(m, 8, 5, 1);
            lump(m, X[7], Y[7], Z[7], 0, 1, s * 0.4f, 0.24f * k * o, 0.6f, t, s + 2, 8);
        }
        float reach = 3.6f * o * (1 - 0.45f * smooth((t - 8) / 8));
        for (int i = -1; i <= 1; i++) {
            thread(m, -0.5f, 0.05f + 0.45f * i, i * 0.35f, -reach, -0.55f + 0.2f * i, i * 2.3f, 0.12f, 0.13f * k, t * 2, i + 3);
            lump(m, -reach, -0.55f + 0.2f * i, i * 2.3f, -1, 0, i * 0.3f, 0.34f * k * o, 1.1f, t, i + 2, 8);
        }
        puddle(m, -0.3f, -0.985f, 0, 2.1f * o * k, 1.2f, t, 4, 16, LOW);
        for (int i = 0; i < 4; i++) { float g = i * TAU / 4, q = 0.6f + 1.5f * o; drop(m, cos(g) * q, 0.9f + sin(PI * clamp(t / 10)) * 0.5f - 0.02f * t * t * (i % 2 + 1) * 0.5f, sin(g) * q, 0.13f * k, t, i); }
    }

    /** Engulfing Tide: a breaking wave of mucus, taller than a man, rolls out in a ring. */
    private static void tide(MagicMesh m, float t, float dur, float r) {
        float o = ease(t / (dur * 0.62f)), at = 2.2f + (r - 2.2f) * o, high = 1.05f * ease(t / 5) * (1 - 0.92f * smooth((t - dur * 0.55f) / (dur * 0.43f))), k = 1 - smooth((t - dur + 7) / 7);
        int cols = m.some(44, 28);
        for (int j = 0; j <= 6; j++) for (int i = 0; i <= cols; i++) {
            float g = (i % cols) * TAU / cols, tooth = sin(g * 9 + t * 0.35f), swell = 1 + 0.17f * sin(g * 5 - t * 0.2f) + 0.08f * tooth;
            float dr = j == 0 ? -1.5f : j == 1 ? -0.65f : j == 2 ? -0.2f : j == 3 ? 0.3f : j == 4 ? 0.85f : j == 5 ? 1.05f : 0.75f;
            float h = j == 0 ? 0 : j == 1 ? 0.38f : j == 2 ? 0.82f : j == 3 ? 1.06f : j == 4 ? 0.94f : j == 5 ? 0.66f - 0.14f * tooth : 0.52f;
            float nr = j <= 1 ? -0.8f : j == 2 ? -0.5f : j == 3 ? 0.1f : j == 4 ? 0.8f : j == 5 ? 1 : -0.4f, ny = j <= 1 ? 0.6f : j == 2 ? 0.85f : j == 3 ? 1 : j == 4 ? 0.7f : j == 5 ? 0.1f : -0.8f;
            float q = at + dr * 0.72f * (0.6f + 0.4f * high / 1.5f), x = cos(g) * q, z = sin(g) * q, y = -0.98f + h * high * swell * (j >= 3 && j <= 5 && i % 4 == 0 ? 0.62f : 1);
            int col = wet(m, x, y, z, cos(g) * nr + 0.25f * cos(g * 7), ny, sin(g) * nr + 0.25f * sin(g * 7), 1);
            if (j == 0) col = blend(col, DEEP, 0.4f);
            if ((j == 1 || j == 2) && i % 3 == 0) col = blend(col, DEEP, 0.55f);                                  // streaks down its belly
            if (j == 3 || j == 5) col = blend(col, i % 2 == 0 ? 0xFFFFFFE0 : LOW, j == 3 ? 0.45f + 0.3f * tooth : 0.4f);             // foam on the lip
            m.node(x, y, z, 0.4f, 0.4f, alpha(col, k));
        }
        m.net(MOON, false, cols + 1);
        for (int i = 0; i < 7; i++) { float g = i * TAU / 7 + 0.5f, q = at * (0.45f + 0.3f * rnd(i, 88)); puddle(m, cos(g) * q, -0.985f + 0.002f * i, sin(g) * q, (0.35f + 0.55f * rnd(i, 89)) * k, 1, t, i, 11, LOW); }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float g = i * TAU / n + 0.13f, c = frac(t * 0.07f + rnd(i, 81)), q = at + 0.9f + 0.7f * c, x = cos(g) * q, z = sin(g) * q, y = -0.98f + high * (1.1f + 0.35f * rnd(i, 82)) - 2.6f * c * c;
            if (y > -0.9f) lump(m, x, y, z, cos(g), 0.6f - 2 * c, sin(g), (0.14f + 0.14f * rnd(i, 83)) * k, 0.9f, t, i, 7);
        }
        for (int i = 0; i < 11; i++) { float g = i * TAU / 11 + 0.4f; if (high > 0.4f) drip(m, cos(g) * (at + 0.8f), -0.98f + high * 0.74f, sin(g) * (at + 0.8f), high * 0.6f, 0.19f * k, t, i); }
        for (int i = 0; i < 7; i++) { float g = i * TAU / 7 + t * 0.03f; bubble(m, cos(g) * (at - 0.1f + 0.5f * rnd(i, 85)), -0.98f + high * (1.0f + 0.25f * rnd(i, 86)), sin(g) * (at - 0.1f + 0.5f * rnd(i, 85)), 0.16f + 0.2f * rnd(i, 87), t, i, k * high / 1.05f); }
    }

    /** Mucus Armor: goo crawls up the body into a thick collar, belt and boots, with two heavy sashes of it sliding round. */
    private static void coat(MagicMesh m, float t, float dur) {
        float up = ease(t / 10), k = 1 - smooth((t - dur + 10) / 10);
        puddle(m, 0, -0.985f, 0, (0.95f + 1.0f * (1 - smooth((t - 8) / 14))) * ease(t / 4) * k, 1, t, 2, 24, LOW);
        if (t < 16) for (int i = 0; i < 8; i++) {                                        // the climb
            float g = i * TAU / 8, gone = smooth((t - 9) / 7);
            for (int q = 0; q < 7; q++) { float f = q / 6f * up, rr = mix(1.9f, 0.36f, f); X[q] = cos(g + f) * rr; Z[q] = sin(g + f) * rr; Y[q] = -0.95f + 1.4f * f + 0.6f * sin(PI * f); W[q] = (0.2f - 0.1f * f) * (1 - gone); }
            rope(m, 7, 6, 1);
            drop(m, X[6], Y[6], Z[6], 0.22f * (1 - gone), t, i);
        }
        float on = smooth((t - 5) / 7) * k;
        if (on < 0.02f) return;
        for (int i = 0; i < 21; i++) { float g = i * TAU / 20; X[i] = cos(g) * 0.48f; Z[i] = sin(g) * 0.48f; Y[i] = 0.08f + 0.07f * sin(g * 4 + t * 0.12f); W[i] = (0.22f + 0.07f * sin(g * 5 - t * 0.2f)) * on; }   // the collar
        rope(m, 21, 8, 1);
        for (int i = 0; i < 4; i++) {
            float g = i * TAU / 4 + t * 0.02f;
            lump(m, cos(g) * 0.66f, 0.08f, sin(g) * 0.66f, cos(g), -0.7f, sin(g), 0.3f * on, 0.6f, t, i, 9);
            drip(m, cos(g + 0.8f) * 0.62f, 0.02f, sin(g + 0.8f) * 0.62f, 0.75f, 0.11f * on, t, i);
        }
        for (int band = 0; band < 2; band++) {
            int n = 17;
            for (int i = 0; i < n; i++) { float g = i * TAU / (n - 1) + t * (band == 0 ? 0.04f : -0.05f); X[i] = cos(g) * 0.45f; Z[i] = sin(g) * 0.45f; Y[i] = (band == 0 ? -0.22f : -0.62f) + 0.07f * sin(g * 3 + t * 0.15f); W[i] = (band == 0 ? 0.16f : 0.12f) * on; }
            rope(m, n, 7, 1);
        }
        for (int i = 0; i < 4; i++) { float g = i * TAU / 4 + 0.6f; lump(m, cos(g) * 0.33f, -0.84f, sin(g) * 0.33f, 0, -1, 0, 0.24f * on, 0.3f, t * 0.4f, i, 8); }
        for (int i = 0; i < 4; i++) shield(m, i * PI / 2 + t * 0.07f, on);
        if (len(m.eye(0), m.eye(1) - 0.62f, m.eye(2)) > 1.2f) {                         // a helm for everyone else to see; never over your own eyes
            for (int i = 0; i < 6; i++) { float f = i / 5f; X[i] = 0; Z[i] = 0; Y[i] = 0.62f + 0.62f * f; W[i] = (i == 0 ? 0.44f : i == 1 ? 0.46f : i == 2 ? 0.42f : i == 3 ? 0.33f : i == 4 ? 0.2f : 0.03f) * on; }
            rope(m, 6, 5, 1);
            for (int i = 0; i < 7; i++) { float f = i / 6f; X[i] = mix(0.46f, -0.5f, f); Z[i] = 0; Y[i] = 0.95f + 0.5f * sin(PI * f); W[i] = (0.03f + 0.11f * sin(PI * f)) * on; }   // its crest
            rope(m, 7, 4, 1);
        }
        for (int i = 0; i < 3; i++) { float g = -t * 0.06f + i * TAU / 3; bubble(m, cos(g) * 1.3f, -0.35f + 0.75f * sin(t * 0.07f + i * 2), sin(g) * 1.3f, 0.17f * on, t, i, on); }
    }

    /** A heater shield of hardened goo facing out at angle g: a raised boss, five cut faces and a pale thick rim. */
    private static void shield(MagicMesh m, float g, float on) {
        float cx = cos(g), cz = sin(g), R = 1.22f, y = -0.22f;
        for (int i = 0; i < 5; i++) {
            int j = (i + 1) % 5;
            at(0, i, cx, cz, R, y, on); at(3, j, cx, cz, R, y, on);
            GP[3] = cx * (R + 0.24f * on); GP[4] = y + 0.06f; GP[5] = cz * (R + 0.24f * on); GP[6] = GP[3]; GP[7] = GP[4]; GP[8] = GP[5];
            for (int o = 0; o < 12; o += 3) { float u = o == 3 || o == 6 ? 0 : (GP[o + 2] * cx - GP[o] * cz), v = o == 3 || o == 6 ? 0 : GP[o + 1] - y; GN[o] = cx - cz * u * 1.4f; GN[o + 1] = v * 1.4f + 0.2f; GN[o + 2] = cz + cx * u * 1.4f; }
            facet(m, 0, 3, 6, 9, i % 2, 1);
        }
        for (int i = 0; i <= 5; i++) { int j = i % 5; X[i] = cx * R - cz * SW[j] * on; Y[i] = y + SH[j] * on; Z[i] = cz * R + cx * SW[j] * on; W[i] = 0.085f * on; }
        FlowWet.dye(HIGH, PALE, GLOSS); rope(m, 6, 4, 1); dye();
    }
    private static final float[] SW = {-0.44f, 0.44f, 0.42f, 0, -0.42f}, SH = {0.5f, 0.5f, -0.05f, -0.68f, -0.05f};
    private static void at(int k, int i, float cx, float cz, float R, float y, float on) { int o = k * 3; GP[o] = cx * R - cz * SW[i] * on; GP[o + 1] = y + SH[i] * on; GP[o + 2] = cz * R + cx * SW[i] * on; }

    /** Mucus Construct: the great mucus snail heaves up out of a pool, waves its eye stalks and settles into the mound. */
    private static void snail(MagicMesh m, float t, float dur) {
        float rise = ease(t / 11), sink = smooth((t - dur + 12) / 12), k = 1 - smooth((t - dur + 5) / 5);
        puddle(m, 0, -0.985f, 0, 3.1f * ease(t / 5) * k, 1.3f, t, 5, 36, DEEP);
        float y = -1 - 2.6f * (1 - rise) - 2.6f * sink, yaw = -0.62f, squash = sin(PI * clamp((t - 9) / 9));
        PaintFigure.rest();
        float pop = ease((t - 8) / 6);
        PaintFigure.bend(1, 0.12f * sin(t * 0.3f) - 0.15f * squash, 0, 0);
        PaintFigure.bend(2, 0.25f * sin(t * 0.45f), 0, -0.55f + 0.85f * pop + 0.14f * sin(t * 0.55f));
        PaintFigure.bend(3, 0.25f * sin(t * 0.45f + 2), 0, 0.55f - 0.85f * pop + 0.14f * sin(t * 0.55f + 1.7f));
        SNAIL.draw(m, 0, y + 0.02f, 0, 0.108f, yaw, 0, -1.02f - y, 99, 0.04f, 0xFFFFFFFF);
        float burst = clamp(t / 14);
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                                  // goo thrown up as it breaks the surface
            float g = i * TAU / n + 0.2f, q = 1.0f + 2.0f * burst, h = (1.6f + 1.7f * rnd(i, 91)) * sin(PI * burst);
            if (burst < 1) lump(m, cos(g) * q, -0.9f + h, sin(g) * q, cos(g) * 0.4f, 1 - 2 * burst, sin(g) * 0.4f, 0.24f * (1 - 0.7f * burst), 1.0f, t, i, 8);
        }
        for (int i = 0; i < 7; i++) {
            float g = i * TAU / 7, x = cos(g) * 2.3f, z = sin(g) * 2.3f;
            thread(m, x, -0.9f, z, x * 0.3f, -1 + (1.6f + 0.6f * rnd(i, 92)) * rise * (1 - sink), z * 0.3f, 0.35f, 0.12f * k * (1 - smooth((t - 20) / 8)), t, i);
        }
        for (int i = 0; i < 6; i++) { float c = frac(t * 0.06f + i * 0.17f), g = i * TAU / 6 + 0.5f; bubble(m, cos(g) * 2.1f, -0.85f + 0.3f * c, sin(g) * 2.1f, (0.12f + 0.3f * c) * k, t, i, k * (1 - smooth((c - 0.85f) / 0.15f))); }
    }

    /** Smother: goo crawls up over one foe and closes above its head; its breath escapes in bubbles. */
    private static void smothered(MagicMesh m, float t, float dur, float p) {
        float s = 0.85f + 0.15f * p, up = ease(t / 9), slump = smooth((t - dur + 7) / 7), k = 1 - smooth((t - dur + 4) / 4);
        float rx = 1.08f * s * (1 + 0.45f * slump), foot = -0.98f, high = 2.6f * s * (1 - 0.78f * slump), breathe = 1 + 0.05f * sin(t * 0.45f);
        puddle(m, 0, -0.985f, 0, 2.1f * s * ease(t / 6) * k, 1.4f, t, 3, 30, DEEP);
        int cols = m.some(18, 10), rows = 8;
        for (int j = 0; j <= rows; j++) for (int i = 0; i <= cols; i++) {
            float g = (i % cols) * TAU / cols, v = Math.min(up, j / (float) rows), edge = up < 1 ? 0.16f * sin(g * 4 + 1) * sin(PI * up) : 0;
            float vv = clamp(v + edge * (v > up - 0.02f ? 1 : 0)), belly = (float) Math.sqrt(Math.max(0, 1 - vv * vv * vv * vv)), lumpy = 1 + 0.14f * sin(g * 3 + vv * 7 - t * 0.12f) + 0.08f * sin(g * 7 - vv * 11 + t * 0.2f);
            float q = rx * (0.12f + 0.88f * belly + 0.3f * (1 - vv) * (1 - vv)) * lumpy * breathe, x = cos(g) * q, z = sin(g) * q, y = foot + high * vv;
            int col = wet(m, x, y, z, cos(g) * belly + 0.3f * cos(g * 3 + vv * 7), vv * vv, sin(g) * belly + 0.3f * sin(g * 3 + vv * 7), 1);
            m.node(x, y, z, 0.5f, 0.5f, alpha(col, k * (vv < 0.25f ? 0.96f : vv > 0.86f ? 0.92f : 0.74f + 0.14f * sin(g * 3 + vv * 7 - t * 0.12f))));
        }
        m.net(SOFT, false, cols + 1);
        for (int i = 0; i < 5; i++) {                                                    // thick ropes of it over the top
            float g = i * TAU / 5 + 0.3f;
            for (int q = 0; q < 9; q++) { float v = up * q / 8f, belly = (float) Math.sqrt(Math.max(0, 1 - v * v * v * v)), rr = rx * (0.14f + 0.9f * belly + 0.3f * (1 - v) * (1 - v)) * 1.06f * breathe, gg = g + v * 1.3f; X[q] = cos(gg) * rr; Z[q] = sin(gg) * rr; Y[q] = foot + high * v * 1.01f; W[q] = (0.19f - 0.09f * v) * k * s; }
            rope(m, 9, 6, 1);
            drip(m, cos(g + 0.9f) * rx * 1.0f, foot + high * 0.7f * up, sin(g + 0.9f) * rx * 1.0f, 0.7f, 0.12f * k, t, i);
        }
        float cap = smooth((t - 7) / 4) * k;
        lump(m, 0, foot + high * 1.02f, 0, 0, 1, 0, 0.5f * s * cap, 0.15f * sin(t * 0.3f), t, 5, 12);
        if (t > 10 && slump < 0.3f) for (int i = 0; i < 2; i++) {
            float c = frac(t * 0.055f + i * 0.5f), g = i * 3.1f + (float) Math.floor(t * 0.055f + i * 0.5f) * 2;
            if (c < 0.8f) bubble(m, cos(g) * 0.45f * c, foot + high + 0.25f + 0.95f * c, sin(g) * 0.45f * c, (0.14f + 0.3f * c) * s, t, i, k);
            else for (int d = 0; d < 5; d++) { float e = (c - 0.8f) / 0.2f, a = d * TAU / 5; drop(m, cos(g) * 0.36f + cos(a) * 0.7f * e, foot + high + 1.0f + sin(a) * 0.4f * e, sin(g) * 0.36f + sin(a) * 0.7f * e, 0.09f * (1 - e), t, d); }
        }
        for (int i = 0; i < 4; i++) {                                                    // arms that reach up outside and curl over
            float g = i * TAU / 4 + 1.57f, curl = 0.25f * sin(t * 0.2f + i);
            for (int q = 0; q < 10; q++) { float f = q / 9f * up, rr = s * (1.85f - 0.2f * f - 1.3f * f * f) + 0.3f * slump; X[q] = cos(g + curl * f) * rr; Z[q] = sin(g + curl * f) * rr; Y[q] = foot + high * 0.9f * sin(f * 2.1f) * (1 - 0.3f * slump); W[q] = (0.27f - 0.18f * f) * k * s; }
            rope(m, 10, 6, 1);
            lump(m, X[9], Y[9], Z[9], -cos(g), -0.7f, -sin(g), 0.23f * s * k * up, 0.7f, t, i, 8);
            thread(m, X[5], Y[5], Z[5], cos(g) * rx * 0.85f, foot + high * 0.45f, sin(g) * rx * 0.85f, 0.2f, 0.09f * k, t, i);
        }
    }

    /** One bubble of the Bubble Burst: it swells, pops and throws its skin and drops all round. */
    private static void pop(MagicMesh m, float t, float dur, float p) {
        float s = 0.55f + 0.65f * p, k = 1 - smooth((t - dur + 7) / 7), at = 5;
        if (t < at) { float r = 1.15f * s * ease(t / at) * (1 + 0.07f * sin(t * 4)); bubble(m, 0, 0.25f, 0, r, t * 3, 1, 1); bubble(m, 0.3f * r, 0.25f + 0.75f * r, -0.4f * r, r * 0.3f, t, 4, 1); return; }
        float e = (t - at) / (dur - at), o = ease((t - at) / 7);
        for (int q = 0; q < 6; q++) {                                                    // the torn skin
            float g = q * TAU / 6 + 0.3f, tip = (q % 3 - 1) * 0.7f, rr = s * (1.2f + 2.2f * o);
            for (int i = 0; i < 6; i++) { float a = g - 0.38f + 0.76f * i / 5, b = tip + 0.3f * sin(PI * i / 5f); X[i] = cos(a) * cos(b) * rr; Y[i] = Math.max(-0.95f, 0.25f + sin(b) * rr * 0.8f - 0.9f * e * e); Z[i] = sin(a) * cos(b) * rr; W[i] = 0.17f * s * (1 - smooth(e * 1.7f)) * sin(PI * (0.12f + 0.76f * i / 5f)); }
            if (e < 0.55f) rope(m, 6, 5, 1);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float g = i * TAU / n * 3 + 0.2f, b = (rnd(i, 95) - 0.35f) * 2, rr = s * (1.2f + 2.8f * o) * (0.7f + 0.45f * rnd(i, 96)), y = 0.25f + sin(b) * rr * 0.8f - 2.4f * e * e;
            if (y > -0.95f) lump(m, cos(g) * cos(b) * rr, y, sin(g) * cos(b) * rr, cos(g), sin(b) - 2 * e, sin(g), (0.14f + 0.13f * rnd(i, 97)) * k * s, 1.3f * (1 - o) + 0.2f, t, i, 7);
        }
        puddle(m, 0, -0.985f, 0, 2.8f * s * o * k, 1, t, 7, 24, LOW);
        for (int i = 0; i < 3; i++) { float g = i * TAU / 3 + 1, q = 0.9f * s; thread(m, cos(g) * q, -0.9f, sin(g) * q, cos(g + 1) * q * 0.4f, 0.7f * o - 0.8f * e, sin(g + 1) * q * 0.4f, 0.1f, 0.1f * (1 - smooth(e * 1.5f)), t, i); }
    }

    /** Siphoning Mucus' hit: a sac latches on with suckers, pulses, and pumps the stolen magic back towards the caster (-x). */
    private static void latch(MagicMesh m, float t, float dur) {
        float o = ease(t / 4), k = 1 - smooth((t - dur + 5) / 5), beat = 1 + 0.2f * sin(t * 1.5f);
        lump(m, -0.3f, 1.35f, 0, -1, -0.4f, 0, 0.72f * o * k * beat, 0.35f, t, 2, 14);
        for (int i = 0; i < 7; i++) {
            float g = i * TAU / 7 + 0.2f, from = mix(3.2f, 2.4f, o);
            for (int q = 0; q < 8; q++) {
                float f = q / 7f, a = g + f * 0.5f, rr = mix(from, 0.34f, f * f) * (0.9f + 0.1f * beat);
                X[q] = -0.3f + 0.3f * f; Y[q] = mix(0.3f + sin(a) * rr, 1.35f, f * f * f); Z[q] = cos(a) * rr; W[q] = (0.11f + 0.11f * f) * k * o;
                if (Y[q] < -0.9f) Y[q] = -0.9f;
            }
            rope(m, 8, 6, 1);
            float a0 = g; drop(m, -0.3f, Math.max(-0.9f, 0.3f + sin(a0) * from), cos(a0) * from, 0.22f * k * o, t, i);
        }
        float reach = 5.5f * o;
        for (int i = 0; i < 22; i++) { float f = i / 21f, bulge = Math.max(0, sin(i * 1.1f + t * 1.6f)); bulge *= bulge * bulge; X[i] = -0.6f - reach * f; Y[i] = 1.35f - 1.1f * f + 0.3f * sin(PI * f); Z[i] = 0.7f * sin(PI * f); W[i] = (0.1f + 0.17f * bulge) * k * (1 - 0.6f * f); }
        rope(m, 22, 6, 1);
        for (int i = 0; i < 6; i++) {
            float f = frac(t * 0.09f + i / 6f);
            mote(m, -0.6f - reach * f, 1.75f - 1.1f * f + 0.3f * sin(PI * f) + 0.1f * sin(i * 3f), 0.7f * sin(PI * f), 0.3f * k * o * (1 - 0.4f * f));
        }
        puddle(m, 0, -0.985f, 0, 1.6f * o * k, 1, t, 9, 20, LOW);
    }

    /** Mucus Cocoon: ropes of goo wind round the body into a plump cocoon, moored to the ground by strings. */
    private static void cocoon(MagicMesh m, float t, float dur) {
        float wind = ease(t / 16), k = 1 - smooth((t - dur + 9) / 9), slump = smooth((t - dur + 9) / 9), breathe = 1 + 0.035f * sin(t * 0.18f);
        float foot = -0.98f, high = 2.55f * (1 - 0.7f * slump), wide = 0.92f * (1 + 0.5f * slump);
        puddle(m, 0, -0.985f, 0, 1.75f * ease(t / 6) * k, 1.2f, t, 1, 28, LOW);
        int cols = m.some(16, 10);
        for (int j = 0; j <= 8; j++) for (int i = 0; i <= cols; i++) {
            float g = (i % cols) * TAU / cols, v = Math.min(wind, j / 8f), q = wide * egg(v) * breathe * (1 + 0.08f * sin(g * 3 + v * 14) + 0.05f * sin(g * 7 - v * 9)), x = cos(g) * q, z = sin(g) * q, y = foot + high * v;
            int col = wet(m, x, y, z, cos(g) + 0.35f * cos(g * 3 + v * 14), (v - 0.5f) * 1.6f + 0.8f * cos(g * 3 + v * 14), sin(g) + 0.35f * sin(g * 3 + v * 14), 1);
            if (sin(g * 3 + v * 14) < -0.55f) col = blend(col, DEEP, 0.45f);                 // the folds between the wraps
            m.node(x, y, z, 0.5f, 0.5f, alpha(col, k * (v < 0.3f ? 0.96f : 0.86f * face(v))));
        }
        m.net(SOFT, false, cols + 1);
        for (int s = 0; s < 4; s++) {
            int n = 22; float way = s % 2 == 0 ? 1 : -1;
            for (int i = 0; i < n; i++) {
                float v = i / (n - 1f) * wind, g = s * TAU / 4 + way * v * 5.2f + t * 0.012f * way, q = wide * egg(v) * breathe * 1.04f;
                X[i] = cos(g) * q; Z[i] = sin(g) * q; Y[i] = foot + high * v; W[i] = (0.1f + 0.045f * sin(i * 1.3f + s)) * k * (0.35f + 0.65f * face(v));
            }
            rope(m, n, 5, 1);
        }
        float knot = smooth((t - 12) / 6) * k;
        lump(m, 0, foot + high * 1.0f, 0, 0, 1, 0, 0.3f * knot, 0.8f, t, 3, 10);
        for (int i = 0; i < 5; i++) {
            float g = i * TAU / 5 + 0.4f;
            thread(m, cos(g) * 1.9f, -0.92f, sin(g) * 1.9f, cos(g) * wide * egg(0.66f), foot + high * 0.66f, sin(g) * wide * egg(0.66f), 0.2f, 0.11f * knot, t, i);
            lump(m, cos(g) * 1.9f, -0.9f, sin(g) * 1.9f, 0, 1, 0, 0.2f * knot, 0.1f, t * 0.3f, i, 7);
            drip(m, cos(g + 0.6f) * wide * egg(0.4f) * 1.06f, foot + high * 0.42f, sin(g + 0.6f) * wide * egg(0.4f) * 1.06f, 0.55f, 0.11f * knot, t, i);
        }
    }
    private static float face(float v) { return clamp(Math.abs(v - 0.63f) / 0.16f - 0.15f); }
    private static float egg(float v) { return 0.55f + 0.5f * sin(PI * clamp(v * 0.9f + 0.03f)) - 0.45f * v * v * v * v; }

    /** Glob Slam: a house-high glob falls on the mark and bursts into a slumping mound with long fingers of goo. */
    private static void slam(MagicMesh m, float t, float dur, float r) {
        float fall = clamp(t / 4), k = 1 - smooth((t - dur + 7) / 7);
        if (t < 4.5f) {
            float y = -0.2f + 8.5f * (1 - fall * fall);
            lump(m, 0, y, 0, 0, -1, 0, 1.75f, 0.5f, t, 7, 20);
            for (int i = 0; i < 7; i++) { float g = i * TAU / 7; lump(m, cos(g) * 1.4f, y + 0.4f * sin(i * 2.0f), sin(g) * 1.4f, 0, -1, 0, 0.55f, 0.6f, t, i, 9); }
            for (int i = 0; i < 4; i++) drip(m, cos(i * 1.6f) * 0.8f, y + 4.2f, sin(i * 1.6f) * 0.8f, 2.6f, 0.32f, t, i);
            for (int i = 0; i < 12; i++) { float g = i * TAU / 12; drop(m, cos(g) * r * 0.85f, -0.95f, sin(g) * r * 0.85f, 0.12f + 0.12f * fall, t, i); }   // its shadow of drips
            return;
        }
        float age = t - 3.6f, o = ease(age / 6), squat = 1.55f * (float) Math.exp(-age * 0.11f) * (1 + 0.35f * sin(age * 1.1f) * (float) Math.exp(-age * 0.2f)) * k;
        int cols = m.some(30, 16);
        for (int j = 0; j <= 5; j++) for (int i = 0; i <= cols; i++) {
            float g = (i % cols) * TAU / cols, v = j / 5f, lobe = 1 + 0.24f * sin(g * 6 + 1) * v * v + 0.1f * sin(g * 11), q = r * 0.78f * o * lobe * v, x = cos(g) * q, z = sin(g) * q;
            float y = -0.97f + squat * (float) Math.sqrt(Math.max(0, 1 - v * v)) * (1 + 0.3f * sin(g * 4 + v * 8) + 0.16f * sin(g * 9 - v * 13)) + 0.04f + 0.28f * sin(PI * v) * o;
            int col = wet(m, x, y, z, cos(g) * v * 1.2f + 0.25f * cos(g * 6), 1.1f - v * 0.5f, sin(g) * v * 1.2f + 0.25f * sin(g * 6), 1);
            if (j == 5 || (j + i) % 5 == 0) col = blend(col, DEEP, 0.4f);
            m.node(x, y, z, 0.4f, 0.4f, alpha(col, k));
        }
        m.net(MOON, false, cols + 1);
        for (int i = 0; i < 7; i++) { float g = i * TAU / 7 + 0.9f, v = i % 2 == 0 ? 0.35f : 0.62f; lump(m, cos(g) * r * 0.78f * o * v, -0.9f + squat * (float) Math.sqrt(1 - v * v), sin(g) * r * 0.78f * o * v, 0, 1, 0, (0.3f + 0.18f * rnd(i, 105)) * k, -0.15f, t, i, 9); }
        for (int i = 0; i < 9; i++) {                                                    // fingers thrown out along the ground
            float g = i * TAU / 9 + 0.35f, far = r * (0.95f + 0.22f * rnd(i, 101)) * o;
            for (int q = 0; q < 7; q++) { float f = q / 6f, gg = g + 0.16f * sin(f * 5 + i); X[q] = cos(gg) * far * (0.4f + 0.6f * f); Z[q] = sin(gg) * far * (0.4f + 0.6f * f); Y[q] = -0.9f + 0.6f * sin(PI * f) * (1 - smooth(age / 10)); W[q] = (0.36f - 0.22f * sin(PI * 0.85f * f)) * k; }
            rope(m, 7, 7, 1);
            lump(m, X[6], -0.86f, Z[6], cos(g), 0, sin(g), 0.36f * k, 0.3f, t, i, 8);
        }
        float e = clamp(age / 15);
        for (int i = 0, n = m.some(10, 5); i < n; i++) {                                 // gobs flung high, trailing strings back to the mound
            float g = i * TAU / n + 0.1f, q = r * (0.35f + 0.65f * rnd(i, 102)) * ease(age / 11), y = -0.7f + (3.0f + 3.2f * rnd(i, 103)) * sin(PI * e);
            if (e >= 1) continue;
            lump(m, cos(g) * q, y, sin(g) * q, cos(g) * 0.4f, 1 - 2 * e, sin(g) * 0.4f, (0.3f + 0.25f * rnd(i, 104)) * k, 0.8f, t, i, 8);
            if (i % 2 == 0) thread(m, cos(g) * q * 0.25f, -0.97f + squat * 0.9f, sin(g) * q * 0.25f, cos(g) * q, y, sin(g) * q, 0.3f, 0.14f * (1 - e), t, i);
        }
        puddle(m, 0, -0.988f, 0, r * o * k, 0.8f, t, 4, 34, DEEP);
    }
}
