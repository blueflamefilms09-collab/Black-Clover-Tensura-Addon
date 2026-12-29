package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Light Magic, and the moonlight in it: crescents of hard light, a moon with its craters, shafts that fall from above. {@code dark} the edge that keeps it readable by day, {@code tint} its colour, {@code pale} its light. */
final class MoonlightFlow implements FlowTrio {
    private final int dark, tint, pale;
    private static final int WHITE = 0xFFFFFFFF;
    /** The moon of Karna Freese. */
    MoonlightFlow() { this(0xFF4A5CB8, 0xFFA8BCFF, 0xFFF2F6FF); }
    MoonlightFlow(int dark, int tint, int pale) { this.dark = dark; this.tint = tint; this.pale = pale; }
    static MoonlightFlow red() { return new MoonlightFlow(0xFF7A0A20, 0xFFFF5A64, 0xFFFFE6E0); }
    static MoonlightFlow gold() { return new MoonlightFlow(0xFFB06A08, 0xFFFFD450, 0xFFFFFBE0); }

    /** A crescent of hard light: sharp ends, a ridge on both faces. u is the way its back looks, v the way its horns lie. */
    private void crescent(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float r, float left) {
        if (r < 0.03f || left < 0.04f) return; float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx; int n = m.some(16, 7);
        for (int i = 0; i <= n; i++) { float a = (i * 2f / n - 1) * 1.95f, f = cos(a / 1.95f * PI / 2), c = cos(a), s = sin(a); for (int k = 0; k < 5; k++) { float q = r * (k == 0 || k == 4 ? 1 : k == 2 ? 1 - 0.58f * f : 1 - 0.26f * f), h = k == 1 ? 0.13f * r * f : k == 3 ? -0.13f * r * f : 0, e = k == 3 ? -1 : 1; int col = k == 2 ? blend(dark, tint, 0.35f + 0.4f * (1 - f)) : k == 0 || k == 4 ? WHITE : blend(shade(tint, pale, nx * e, ny * e, nz * e), WHITE, 0.25f * f); m.node(x + (ux * c + vx * s) * q + nx * h - ux * 0.55f * r, y + (uy * c + vy * s) * q + ny * h - uy * 0.55f * r, z + (uz * c + vz * s) * q + nz * h - uz * 0.55f * r, 0.4f, 0.4f, alpha(col, left)); } } m.net(MOON, false, 5);
        m.halo(x + ux * 0.2f * r, y + uy * 0.2f * r, z + uz * 0.2f * r, 0.35f * r, 1.35f * r, alpha(tint, 0.42f * left));
    }
    private static final float[] CR = {0.5f, 0.6f, 0.62f, 0.34f, -0.6f, 0.3f, 0.74f, 0.24f, 0.1f, -0.5f, 0.86f, 0.30f, 0.85f, -0.3f, 0.43f, 0.22f, -0.2f, 0.85f, 0.48f, 0.26f, -0.75f, -0.35f, 0.55f, 0.28f, 0.3f, 0.2f, -0.93f, 0.36f, -0.5f, 0.55f, -0.67f, 0.26f, 0.7f, -0.45f, -0.55f, 0.3f, -0.6f, -0.5f, -0.62f, 0.24f};
    /** A full moon with its craters. */
    private void moon(MagicMesh m, float x, float y, float z, float r, float spin, float left) {
        if (r < 0.04f || left < 0.04f) return; int n = m.some(r > 0.7f ? 34 : 22, 9), rows = m.some(r > 0.7f ? 20 : 12, 6); float cs = cos(spin), sn = sin(spin);
        for (int i = 0; i <= rows; i++) for (int k = 0; k <= n; k++) { float a = PI * i / rows, b = TAU * (k % n) / n, px = sin(a) * cos(b), py = cos(a), pz = sin(a) * sin(b), hole = 0; for (int q = 0; q < CR.length; q += 4) { float d = len(px - CR[q], py - CR[q + 1], pz - CR[q + 2]) / CR[q + 3]; if (d < 1.25f) hole = Math.max(hole, d < 0.86f ? 1 : d < 1.0f ? 0.5f : -0.5f); } float wx = px * cs + pz * sn, wz = pz * cs - px * sn, q = r * (1 - 0.035f * hole); m.node(x + wx * q, y + py * q, z + wz * q, 0.4f, 0.4f, alpha(blend(blend(shade(tint, WHITE, wx, py, wz), pale, 0.35f), hole < 0 ? WHITE : blend(dark, tint, 0.55f), Math.abs(hole) * 0.62f), left)); }
        m.net(MOON, false, n + 1); m.halo(x, y, z, 0.6f * r, 1.9f * r, alpha(tint, 0.5f * left));
    }
    /** Rays that spring from a point. */
    private void rays(MagicMesh m, float x, float y, float z, float l, int n, float turn, float left) { if (left < 0.04f) return; for (int i = 0, k = m.some(n, 5); i < k; i++) { float dx = way(i, k, 0), dy = way(i, k, 1), dz = way(i, k, 2), c = cos(turn), s = sin(turn), q = l * (0.6f + 0.6f * rnd(i, 4)), wx = dx * c + dz * s, wz = dz * c - dx * s; m.streak(SOFT, false, x + wx * q, y + dy * q, z + wz * q, -wx * q, -dy * q, -wz * q, 0.075f * l, alpha(pale, 0.95f * left), alpha(tint, 0)); } }
    /** A see-through shaft of light from a small ring above to a wide one below; open, so that you see what stands in it. */
    private void shaft(MagicMesh m, float x, float y0, float z, float r0, float y1, float r1, float left) { if (left < 0.03f) return; m.ring(0, r0, alpha(tint, 0.10f * left)); m.ring(0.35f * (y1 - y0), mix(r0, r1, 0.35f), alpha(tint, 0.26f * left)); m.ring(y1 - y0, r1, alpha(pale, 0.62f * left)); m.turned(SOFT, false, x, y0, z, 0, 1, 0, 30, 0, 0, 0.5f, 0.5f, 0, EVEN); }
    private void motes(MagicMesh m, float x, float y, float z, float r, float high, int n, float t, float left) { for (int i = 0, k = m.some(n, n / 3); i < k; i++) { float f = frac(rnd(i, 8) + t * 0.018f * (0.7f + 0.6f * rnd(i, 9))), a = i * 2.4f + 0.6f * f, q = r * (float) Math.sqrt(rnd(i, 10)); m.sprite(SPARK, false, x + cos(a) * q, y + high * f, z + sin(a) * q, 0.055f * high * (0.6f + 0.7f * rnd(i, 11)), 0, alpha(i % 2 == 0 ? WHITE : tint, left * sin(PI * f))); } }

    /** Crescent Cut: a crescent is drawn in the hand and flies, turning, with two smaller ones behind it; where it strikes, a shaft of light falls and the crescents break out to all sides. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), f = go * (0.45f + 0.55f * go), x = L * f;
        if (h < 0.22f) for (int k = 0; k < 3; k++) { float back = k == 0 ? 0 : 0.75f * p * Math.min(1, x / p), a = t * 0.42f + k * TAU / 3, side = k == 0 ? 0 : 0.38f * p, r = p * (k == 0 ? 0.62f : 0.34f) * smooth(go * 5) * (1 - smooth(h / 0.2f)), y = cos(a) * side, z = sin(a) * side; crescent(m, x - back + h * p, y, z, 1, 0, 0, 0, cos(a), sin(a), r, 1); if (h <= 0) for (int e = -1; e <= 1; e++) m.streak(SOFT, false, x - back - 0.3f * r, y + cos(a) * e * 0.8f * r, z + sin(a) * e * 0.8f * r, -Math.min(x, (e == 0 ? 3.0f : 2.1f) * p), 0, 0, (e == 0 ? 0.16f : 0.07f) * p, alpha(tint, 0), alpha(e == 0 ? tint : pale, 0.75f)); }
        if (h <= 0) return; float g = ease(h * 2.2f), gone = smooth((h - 0.55f) / 0.40f), foot = -1.0f * p; m.light(L, 0, 0, 1.3f * p, tint, clamp(1 - h * 5)); rays(m, L, 0, 0, 1.9f * p * g, 16, 0.4f * h, 1 - smooth(h * 2));
        shaft(m, L, 3.2f * p, 0, 0.16f * p, foot, 0.95f * p * g, smooth(h * 8) * (1 - gone)); motes(m, L, foot, 0, 0.8f * p, 2.2f * p, 14, t, smooth(h * 6) * (1 - gone));
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 1.4f * h, c = cos(a), d = sin(a), q = p * (0.5f + 0.95f * g), up = 0.32f * sin(i * 2.1f); crescent(m, L + c * q, up * p, d * q, c, 0.15f, d, -d * 0.35f, 1, c * 0.35f, 0.36f * p * g * (1 - gone), 1); }
    }

    /** Bewitching Moonlight: a moon hangs over the place and its light falls in a wide shaft; crescents stand round the rim and turn, thin beams come and go. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth(over), s = 0.42f + 0.15f * r, in = ease(t / 8), high = 1.9f * s + 0.42f * r; if (left * in < 0.03f) return;
        float mr = s * 0.52f * in * left; moon(m, 0, high + 0.05f * s * sin(t * 0.09f), 0, mr, t * 0.02f, 1); for (int k = 0; k < 2; k++) { float a = t * 0.045f + k * PI, c = cos(a), d = sin(a); crescent(m, c * 0.40f * s * in, high, d * 0.40f * s * in, c, 0, d, -d * 0.45f, 0.89f, c * 0.45f, 0.95f * s * in * left, 1); }
        shaft(m, 0, high - 0.35f * s, 0, 0.35f * s, 0.03f, 0.95f * r * in, left * (0.85f + 0.15f * sin(t * 0.12f)));
        int n = Math.max(6, Math.min(m.some(14, 6), Math.round(2.6f * r))); for (int i = 0; i < n; i++) { float g = ease((t - 2 - 0.5f * i) / 7) * left, a = i * TAU / n + 0.018f * t, c = cos(a), d = sin(a), up = s * (0.50f + 0.06f * sin(t * 0.14f + i * 1.9f)); crescent(m, c * 0.97f * r, up * g, d * 0.97f * r, c * 0.35f, -0.94f, d * 0.35f, -d, 0, c, 0.46f * s * g, 1); }
        for (int i = 0, k = m.some(9, 4); i < k; i++) { float life = frac(t / 34 + rnd(i, 1)), a = i * 2.4f + (float) Math.floor(t / 34 + rnd(i, 1)) * 1.7f, q = r * (0.35f + 0.5f * rnd(i, 2)), on = sin(PI * life) * left * in, x = cos(a) * q, z = sin(a) * q; m.streak(SOFT, false, x, 0.02f, z, -x * 0.75f, high * 0.95f, -z * 0.75f, 0.13f * s, alpha(tint, 0), alpha(pale, 0.7f * on)); }
        motes(m, 0, 0.05f, 0, 0.9f * r, 0.8f * high, 30, t, left * in);
    }

    /** Full Moon: the moon rises round the body, whole and white, and then lets its light go: crescents to every side, and rays between them. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), full = clamp(e / 0.26f), h = clamp((e - 0.24f) / 0.76f), foot = -0.95f * p, gone = smooth((h - 0.55f) / 0.40f); m.light(0, 0, 0, 1.6f * p, tint, h > 0 ? clamp(1 - h * 4) : 0.3f * full);
        if (e < 0.30f) { moon(m, 0, 0, 0, 1.02f * p * ease(full) * (1 - smooth((e - 0.24f) / 0.06f)), t * 0.12f, 1); rays(m, 0, 0, 0, 1.75f * p * ease(full), 12, t * 0.05f, 0.7f * full); }
        if (h <= 0) return; float g = ease(h * 1.5f); m.orb(SOFT, false, 0, 0, 0, p * (1.0f + 0.75f * g), 0, alpha(tint, 0.55f * (1 - smooth(h * 2.2f))), RIM, 22); rays(m, 0, 0, 0, 3.0f * p * g, 22, 0.3f * h, 1 - smooth(h * 1.9f)); ripple(m, 0, foot + 0.05f * p, 0, 0, 1, 0, 3.0f * p, h * 1.7f, pale);
        for (int i = 0; i < 12; i++) { boolean low = i < 8; int k = low ? i : i - 8; float a = (low ? k * TAU / 8 : k * TAU / 4 + 0.4f) + 0.5f * h, tip = low ? 0.05f : 0.85f, c = cos(a) * cos(tip), u = sin(tip), d = sin(a) * cos(tip), q = p * (0.7f + 1.75f * g), roll = k % 2 == 0 ? 0.35f : -0.35f, cr = cos(roll), sr = sin(roll), hx = -sin(a), hz = cos(a), vx = -cos(a) * sin(tip), vy = cos(tip), vz = -sin(a) * sin(tip); crescent(m, c * q, u * q, d * q, c, u, d, hx * sr + vx * cr, vy * cr, hz * sr + vz * cr, p * (low ? 0.60f : 0.44f) * smooth(h * 8) * (1 - gone), 1); m.streak(SOFT, false, c * (q - 0.2f * p), u * (q - 0.2f * p), d * (q - 0.2f * p), -c * p * 1.4f, -u * p * 1.4f, -d * p * 1.4f, 0.15f * p, alpha(tint, 0), alpha(tint, 0.7f * (1 - smooth(h * 1.8f)))); }
        motes(m, 0, foot, 0, 1.8f * p, 2.4f * p, 26, t, smooth(h * 4) * (1 - smooth((h - 0.75f) / 0.25f)));
    }
}
