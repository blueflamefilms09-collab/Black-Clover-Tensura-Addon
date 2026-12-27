package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Steel Magic, after Klaus Lunettes: forged steel. A fluted lance as big as a man that spins and drills, a castle wall of riveted plates, a coffin of armour that shuts. */
final class SteelFlow implements FlowTrio {
    private static final int DARK = 0xFF232A35, LIGHT = 0xFFC2CEDB, MID = 0xFF5A6675, RIVET = 0xFFF4F8FC, HOT = 0xFFFFC878, HOT1 = 0xFFFF7A2A;

    /** The lance from its foot along d: a smooth dark cone, and two ribs of bright steel wound round it to the point. */
    private static void drill(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float turn, float turns, float left) {
        axes(dx, dy, dz); int n = m.some(turns > 4 ? 7 : 4, 2), sides = m.some(turns > 4 ? 9 : 7, 4), k = m.some(turns > 4 ? 26 : 18, 7);
        for (int i = turns > 4 ? -1 : 0; i <= n; i++) for (int s = 0; s <= sides; s++) { float f = Math.max(0, i) / (float) n, a = s % sides * TAU / sides, r = i < 0 ? 0 : half * cone(f), c = cos(a), d = sin(a), nx = F[3] * c + F[6] * d, ny = F[4] * c + F[7] * d, nz = F[5] * c + F[8] * d; m.node(x + dx * f + nx * r, y + dy * f + ny * r, z + dz * f + nz * r, 0.4f, 0.4f, alpha(blend(DARK, shade(DARK, LIGHT, nx, ny, nz), 0.72f), left)); }
        m.net(MOON, false, sides + 1);
        for (int w = 0; w < 2; w++) {
            for (int i = 0; i <= k; i++) { float g = i / (float) k * 0.97f; for (int e = 0; e < 3; e++) { float f = g + (e - 1) * 0.034f, a = TAU * (g * turns + turn) + w * PI, r = half * (e == 1 ? cone(g) * 1.24f + 0.02f : cone(f) * 0.98f), c = cos(a), d = sin(a), nx = F[3] * c + F[6] * d, ny = F[4] * c + F[7] * d, nz = F[5] * c + F[8] * d; m.node(x + dx * f + nx * r, y + dy * f + ny * r, z + dz * f + nz * r, 0.4f, 0.4f, alpha(e == 1 ? blend(shade(MID, LIGHT, nx, ny, nz), RIVET, 0.45f) : blend(DARK, shade(DARK, LIGHT, nx, ny, nz), e == 0 ? 0.35f : 0.9f), left)); } }
            m.net(MOON, false, 3);
        }
    }
    private static float cone(float f) { return f < 0.05f ? 0.80f + 4 * f : f >= 1 ? 0 : (float) Math.pow(1 - (f - 0.05f) / 0.95f, 0.80f); }
    /** A curved plate of armour: a piece of a ring of radius q from angle a0 to a1, from y0 to y1, with a bright edge and rivets. */
    private static void plate(MagicMesh m, float cx, float cz, float q, float a0, float a1, float y0, float y1, float lean, float thick, int rivets, float left) {
        int n = m.some(5, 2);
        for (int side = 0; side < 2; side++) { for (int i = 0; i <= n; i++) for (int k = 0; k < 2; k++) { float a = mix(a0, a1, i / (float) n), w = (q + (side == 0 ? thick : 0)) + (k == 0 ? 0 : lean), s = side == 0 ? 1 : -1; m.node(cx + cos(a) * w, k == 0 ? y0 : y1, cz + sin(a) * w, 0.4f, 0.4f, alpha(blend(shade(DARK, LIGHT, cos(a) * s, 0.15f, sin(a) * s), DARK, k == 0 ? 0.30f : 0), left)); } m.net(MOON, false, 2); }
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= n; i++) for (int o = 0; o < 2; o++) { float a = mix(a0, a1, i / (float) n), w = q + (o == 0 ? -0.25f * thick : 1.35f * thick) + (k == 0 ? 0 : lean), y = k == 0 ? y0 : y1; m.node(cx + cos(a) * w, y + (o == 0 ? 0 : -0.05f * (y1 - y0) * (k == 0 ? -1 : 1)), cz + sin(a) * w, 0.4f, 0.4f, alpha(k == 0 ? MID : RIVET, left)); } m.net(MOON, false, 2); }
        for (int e = 0; e < 2; e++) { float a = e == 0 ? a0 : a1, w = q + thick * 0.5f, b = thick * 0.85f; box(m, cx + cos(a) * (w + lean / 2), (y0 + y1) / 2, cz + sin(a) * (w + lean / 2), cos(a) * b, 0, sin(a) * b, cos(a) * lean / 2, (y1 - y0) / 2 * 1.04f, sin(a) * lean / 2, -sin(a) * b * 0.8f, 0, cos(a) * b * 0.8f, DARK, LIGHT, left); }
        for (int i = 0, u = m.some(rivets, 0); i < u; i++) for (int k = 0; k < 2; k++) { float a = mix(a0, a1, (i + 0.5f) / rivets), f = k == 0 ? 0.14f : 0.86f, w = q + thick + lean * f; heap(m, cx + cos(a) * w, mix(y0, y1, f), cz + sin(a) * w, thick * 0.55f, 1, MID, RIVET, i); }
    }
    /** Sparks as off a grindstone: short hot lines that fly and fall. */
    private static void grind(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float size, float t, int many, int salt, float on) {
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float f = frac(t * 0.11f + rnd(i, salt)), a = i * 2.4f + salt, w = 0.45f + 0.5f * rnd(i, salt + 1), dx = vx + cos(a) * w, dy = vy + sin(a) * w * 0.8f - 1.1f * f, dz = vz + sin(a * 1.7f) * w, d = size * f; m.streak(SOFT, false, x + dx * d, y + dy * d + 0.3f * d, z + dz * d, -dx * 0.22f * size, -dy * 0.22f * size, -dz * 0.22f * size, 0.045f * size, alpha(blend(0xFFFFF2C8, HOT1, f), on * (1 - f)), alpha(HOT1, 0)); }
    }

    /** Violent Rotating Lance: the great lance winds up, steel rings turn round it, it flies and drills into the target in a rain of sparks. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), l = Math.min(2.6f * p, 0.55f * L + 0.4f) * ease(t / 3), left = 1 - smooth((h - 0.70f) / 0.25f), head = L * go * (0.55f + 0.45f * go) + 0.55f * p * smooth(h * 2.2f), turn = t * 0.13f;
        if (left > 0.03f) {
            drill(m, head - l, 0, 0, l, 0, 0, 0.44f * p, turn, 5, left); hoop(m, head - l * 0.94f, 0, 0, 1, 0, 0, 0.44f * p, 0.055f * p, 0.09f * p, t * 0.4f, m.some(14, 8), DARK, LIGHT, left);
            for (int i = 0; i < 3; i++) { float a = t * 0.35f + i * 2.1f, k = 0.22f + 0.24f * i; hoop(m, head - l * (1 - k), 0, 0, 1, 0.22f * cos(a), 0.22f * sin(a), p * (0.74f - 0.13f * i) * (1 + 0.5f * smooth((h - 0.55f) * 3)), 0.022f * p, 0.05f * p, a, m.some(18, 9), MID, RIVET, left); }
            for (int c = 0; c < 3; c++) { float a = c * TAU / 3 + t * 0.8f; for (int i = 0; i < 9; i++) { float f = i / 8f; m.point(Math.max(0.2f, head - l * 0.9f - 2.2f * p * (1 - f)), cos(a - f * 3) * 0.42f * p * (0.4f + 0.6f * f), sin(a - f * 3) * 0.42f * p * (0.4f + 0.6f * f), 0.05f * p * f, alpha(LIGHT, 0.55f * f * (1 - smooth(h * 4)))); } m.ribbon(RIBBON, false, 1, 0.5f); }
        }
        if (h <= 0) return;
        grind(m, L, 0, 0, -0.9f, 0.25f, 0, 1.7f * p, t, 40, 3, 1 - smooth((h - 0.55f) / 0.25f)); m.light(L, 0, 0, 0.9f * p, HOT, clamp(1.1f - h * 1.7f) * (0.75f + 0.25f * sin(t * 2.3f)));
        for (int i = 0, k = m.some(10, 5); i < k; i++) { float a = i * TAU / k, d = p * (0.4f + rnd(i, 8)) * ease(h * 1.4f); rock(m, L - 0.35f * d, cos(a) * d + 0.5f * p * h - 2.2f * p * h * h, sin(a) * d, p * 0.10f * (1 - h * h), i + h * 8, DARK, LIGHT); }
        ripple(m, L, 0, 0, 1, 0, 0, 1.5f * p, h * 2.4f, RIVET);
    }

    /** Steel Castle's Armored Wall: riveted plates rise out of the ground side by side and close a ring, lances planted between them; at the end they sink back. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 8), s = 0.42f + 0.15f * r; int n = Math.max(5, Math.min(8, Math.round(3.4f + 0.7f * r))); boolean fine = m.some(4, 1) > 2;
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n, half = TAU / n * 0.36f, g = ease((t - 0.7f * i) / 7) * left, hi = s * (1.25f + (i % 2) * 0.22f), y0 = -hi + (hi) * g; if (g < 0.03f) continue; float low = Math.max(0, y0), jolt = 0.05f * s * Math.max(0, 1 - Math.abs(t - 0.7f * i - 8) / 2);
            plate(m, 0, 0, r * 0.97f, a - half, a + half, low - 0.02f, Math.max(low + 0.02f, y0 + hi + jolt), 0.14f * s, 0.07f * s, 2, 1);
            if (g > 0.5f && fine) for (int c = 0; c < 3; c++) { float o = a + half * (c - 1) * 0.72f, w = r * 0.97f + 0.17f * s, y = y0 + hi + jolt + 0.09f * s; box(m, cos(o) * w, y, sin(o) * w, cos(o) * 0.055f * s, 0, sin(o) * 0.055f * s, 0, 0.10f * s, 0, -sin(o) * half * 0.20f * r, 0, cos(o) * half * 0.20f * r, DARK, LIGHT, 1); }
            if (g > 0.2f && fine) for (int c = 0; c < 2; c++) { float o = a + half * (c * 0.8f - 0.4f), w = r * 0.97f + 0.12f * s; box(m, cos(o) * w, Math.max(low, y0) + (y0 + hi - low) * 0.5f, sin(o) * w, cos(o) * 0.05f * s, 0, sin(o) * 0.05f * s, cos(o) * 0.05f * s, (y0 + hi - low) * 0.47f, sin(o) * 0.05f * s, -sin(o) * 0.055f * s, 0, cos(o) * 0.055f * s, DARK, MID, 1); }
            float b = a + TAU / n / 2, k = ease((t - 4 - 0.7f * i) / 6) * left, q = r * 0.97f, l = s * (2.1f + 0.25f * (i % 3)) * k; if (k > 0.03f) { drill(m, cos(b) * q, -0.05f, sin(b) * q, cos(b) * 0.12f * l, l, sin(b) * 0.12f * l, 0.17f * s, 0.05f * Math.min(t, 16), 4, 1); hoop(m, cos(b) * q, 0.10f * s, sin(b) * q, 0, 1, 0, 0.19f * s, 0.035f * s, 0.05f * s, b, m.some(8, 4), DARK, LIGHT, 1); }
            float e = clamp((t - 0.7f * i) / 12); if (e > 0 && e < 1) for (int c = 0; c < 2; c++) { float o = a + half * (c * 1.6f - 0.8f); puff(m, cos(o) * r, 0.12f * s, sin(o) * r, s * (0.25f + 0.35f * e), 0xFF6F675C, 0xFFCFC6B8, 0.5f * (1 - e), i + c, t); }
        }
        float shine = frac(t / 34f) * 1.4f - 0.2f;                                                                         // a glint runs along the steel
        for (int i = 0; i < 3; i++) { float a = shine * TAU + i * 0.13f; m.sprite(SPARK, true, cos(a) * r * 1.02f, s * (0.5f + 0.35f * i), sin(a) * r * 1.02f, 0.40f * s * left * smooth((t - 14) / 6) * (1 - 0.25f * i), t * 0.05f, RIVET); }
    }

    /** Solid Pacification Tool: two halves of a steel coffin slam shut round the target, bands lock it, it holds; then the bands snap and it falls open. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), shut = e < 0.18f ? (float) Math.pow(e / 0.18f, 2.2f) : 1, open = ease((e - 0.70f) / 0.22f), left = 1 - smooth((e - 0.80f) / 0.18f), foot = -0.95f * p, gap = p * (1.7f * (1 - shut) + 1.2f * open), q = 0.62f * p, grow = smooth(e * 14);
        if (left > 0.03f) for (int side = 0; side < 2; side++) {
            float a = side * PI, c = cos(a), x = c * gap, drop = -0.25f * p * open * open;
            for (int row = 0; row < 4; row++) { float w = q * (row == 0 ? 0.80f : row == 1 ? 0.84f : row == 2 ? 0.94f : 1.04f), y0 = foot + p * (0.02f + 0.37f * row) + drop, y1 = y0 + (row == 3 ? 0.30f : 0.36f) * p; plate(m, x, 0, w, a - PI / 2 * 0.985f, a + PI / 2 * 0.985f, y0, y1, row == 3 ? -0.24f * p : 0.07f * p, 0.055f * p, row == 1 || row == 2 ? 5 : 3, left * grow); }
            for (int k = 0; k < 3; k++) { float w = p * (0.80f - 0.05f * k), y = foot + p * (1.24f - 0.17f * k) + drop, o = p * (0.30f - 0.04f * k); box(m, x + c * w, y, 0, c * 0.10f * p, -0.07f * p, 0, c * 0.05f * p, 0.09f * p, 0, 0, 0, o, DARK, k == 0 ? RIVET : LIGHT, left * grow); }        // shoulder plates
            box(m, x + c * (q + 0.02f * p), foot + 0.55f * p + drop, 0, c * 0.05f * p, 0, 0, 0, 0.50f * p, 0, 0, 0, 0.07f * p, DARK, MID, left * grow);
        }
        for (int i = 0; i < 2; i++) { float g = ease((e - 0.20f - 0.05f * i) / 0.07f), off = clamp((e - 0.66f - 0.02f * i) / 0.30f), y = foot + p * (0.36f + 0.46f * i); if (g > 0.02f && off < 1) hoop(m, 0, y - 1.2f * p * off * off, 0, 0.25f * off * (i - 1), 1, 0.3f * off, p * (0.67f + 0.05f * i + 0.9f * (1 - g) + 1.3f * off), 0.04f * p, 0.06f * p, 0, m.some(20, 10), DARK, LIGHT, g * (1 - smooth((off - 0.7f) / 0.3f))); }
        float hit = clamp((e - 0.18f) / 0.30f); if (hit > 0 && hit < 1) { for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 3; i++) grind(m, 0, foot + p * (0.5f + 0.5f * i), side * 0.64f * p, 0, 0.3f, side * 0.8f, 1.1f * p, t, 8, i + side + 5, 1 - hit); m.light(0, 0.1f * p, 0, 1.3f * p, HOT, clamp(1 - hit * 3)); ripple(m, 0, foot + 0.06f * p, 0, 0, 1, 0, 2.0f * p, hit * 1.3f, LIGHT); }
        for (int i = 0, k = m.some(8, 4); i < k; i++) { float a = i * TAU / k, o = e < 0.6f ? hit : clamp((e - 0.76f) / 0.24f); puff(m, cos(a) * p * (0.9f + 0.9f * o), foot + 0.15f * p, sin(a) * p * (0.9f + 0.9f * o), p * (0.25f + 0.25f * o), 0xFF6F675C, 0xFFCFC6B8, 0.5f * (o <= 0 ? 0 : 1 - o), i, t); }
    }
}
