package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Slash Magic: mana ground to an edge. Curved blades with a real back and a white edge, thin cuts that stay open in the air for a moment before what they cut falls apart. */
final class SlashFlow implements FlowTrio {
    private static final int DEEP = 0xFF06381A, GREEN = 0xFF48FF7A, PALE = 0xFFC8FFD6, WHITE = 0xFFFFFFFF, GLASS = 0xFF1FA84C;

    /**
     * A curved blade: an arc of {@code open} half opening round the middle x, y, z in the plane of u and v (unit, u points where it flies), with a ridge on both sides. 4 faces a step.
     * {@code wide} its width at the middle, {@code thick} half the height of the ridge.
     */
    private static void crescent(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float r, float open, float wide, float thick, float left) {
        if (left < 0.03f || r < 0.03f) return;
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx; int n = m.some(16, 8);
        for (int i = 0; i <= n; i++) {
            float a = open * (2f * i / n - 1), c = cos(a), s = sin(a), ox = ux * c + vx * s, oy = uy * c + vy * s, oz = uz * c + vz * s, w = wide * (float) Math.pow(Math.max(0, cos(a / open * PI / 2)), 0.8f), h = thick * w / wide;
            for (int k = 0; k < 5; k++) { float q = k == 0 || k == 4 ? r : k == 2 ? r - w : r - 0.36f * w, up = k == 1 ? h : k == 3 ? -h : 0; int col = k == 0 || k == 4 ? WHITE : k == 2 ? alpha(DEEP, 0.55f) : alpha(shade(GLASS, PALE, nx * up + ox * 0.02f, ny * up + 0.03f, nz * up), 0.90f); m.node(x + ox * q + nx * up, y + oy * q + ny * up, z + oz * q + nz * up, 0.5f, 0.5f, alpha(col, left)); }
        }
        m.net(SOFT, false, 5);
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= n; i++) { float a = open * (2f * i / n - 1), q = r + (o == 0 ? 0 : 0.01f), f = Math.max(0.05f, cos(a / open * PI / 2)); m.point(x + (ux * cos(a) + vx * sin(a)) * q, y + (uy * cos(a) + vy * sin(a)) * q, z + (uz * cos(a) + vz * sin(a)) * q, wide * (o == 0 ? 0.42f : 0.07f) * f, alpha(o == 0 ? GREEN : WHITE, left * (o == 0 ? 0.40f : 1))); } m.ribbon(o == 0 ? SOFT : RIBBON, true, 0, 0.5f); }
    }

    /** A cut in the air: a long thin spindle of white with a green edge, from its middle along d both ways. */
    private static void cut(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float left) {
        if (left < 0.03f) return;
        for (int o = 0; o < 3; o++) { for (int i = 0; i <= 8; i++) { float f = i / 4f - 1, w = (1 - f * f); m.point(x + dx * f, y + dy * f, z + dz * f, half * w * (o == 0 ? 3.6f : o == 1 ? 1.5f : 0.65f), alpha(o == 0 ? GREEN : o == 1 ? GREEN : WHITE, left * (o == 0 ? 0.35f : 1))); } m.ribbon(o == 0 ? SOFT : RIBBON, o != 1, 0, 0.5f); }
    }

    /** Slivers of what was cut: flat, thin, turning. */
    private static void sliver(MagicMesh m, float x, float y, float z, float s, float turn, int seed, float left) {
        float a = turn + seed, c = cos(a) * s, d = sin(a) * s, e = 0.5f * s * cos(seed * 1.7f); m.point(x - c, y - d, z - e, 0.002f, alpha(PALE, left)); m.point(x, y, z, s * 0.30f, alpha(GREEN, left)); m.point(x + c, y + d, z + e, 0.002f, alpha(WHITE, left)); m.blade(SOFT, false, 0, 0.5f, -d, c, 0.6f * s);
    }

    /** Slash Wave: one great blade flies, two thinner ones close behind it at other angles; the air stays cut open along their way, and the target is cut through. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur;
        for (int k = 2; k >= 0; k--) {
            float t0 = t - k * 0.10f * dur, go = clamp(t0 / arrive), past = clamp((t0 - arrive) / (0.18f * dur)); if (t0 <= 0) continue;
            float tilt = k == 0 ? 0.42f : k == 1 ? -0.75f : 1.45f, c = cos(tilt), s = sin(tilt), big = p * (k == 0 ? 1.25f : 0.92f), grow = 0.45f + 0.55f * smooth(go * 2.5f), x = L * go + 1.1f * p * past - big * 0.75f;
            crescent(m, x, 0, 0, 1, 0, 0, 0, s, c, big * grow, 1.25f, 0.55f * big * grow, 0.13f * big, (1 - smooth(past)) * smooth(t0 * 1.2f));
            float tail = clamp((t0 - 1) / (0.75f * dur)), fade = 1 - tail; for (int e = -1; e < 2; e += 2) { for (int i = 0; i <= 8; i++) { float f = i / 8f, at = Math.max(0, x + big * grow * 0.32f - (1 - f) * Math.min(L, 4.2f * p)); m.point(at, e * s * big * grow * 0.95f * (0.55f + 0.45f * f), e * c * big * grow * 0.95f * (0.55f + 0.45f * f), 0.035f * p * f, alpha(PALE, 0.8f * f * fade * (1 - past))); } m.ribbon(RIBBON, true, 0, 0.5f); }
            float h = t0 - arrive; if (h > 0) { float e = clamp(h / (0.46f * dur)); cut(m, L, 0, 0, 0.15f * p, s * 1.7f * p * ease(e * 5), c * 1.7f * p * ease(e * 5), 0.09f * p * (1 - e), 1 - e * e); }
        }
        float x1 = L * clamp(t / arrive), shut = clamp((t - 0.25f * dur) / (0.6f * dur)); if (shut < 1) { for (int o = 0; o < 2; o++) { for (int i = 0; i <= 14; i++) { float f = i / 14f, w = sin(PI * f) * (1 - shut); m.point(x1 * f, 0.03f * p * sin(f * 21), 0, p * w * (o == 0 ? 0.13f : 0.035f), alpha(o == 0 ? GREEN : WHITE, o == 0 ? 0.45f : 0.95f)); } m.ribbon(o == 0 ? SOFT : RIBBON, true, 0, 0.5f); } }
        float h = t - arrive; if (h > 0) { float e = clamp(h / (0.55f * dur)); for (int i = 0, n = m.some(14, 6); i < n; i++) { float d = 1.7f * p * ease(e) * (0.5f + 0.7f * rnd(i, 2)); sliver(m, L + way(i, n, 0) * d, way(i, n, 1) * d - 0.9f * p * e * e, way(i, n, 2) * d, 0.20f * p, t * 0.6f, i, 1 - e * e); } m.light(L, 0, 0, 0.8f * p, GREEN, clamp(1 - e * 3)); sparks(m, L, 0, 0, 1.3f * p, e, 12, 6, WHITE, GREEN); }
    }

    /** Whirling blades: three great curved blades race round at different heights, each with its trail; the ground keeps their cuts for a while and slivers fly up. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 6), left = 1 - smooth((t - dur + 7) / 7), s = 0.42f + 0.15f * r; if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.25f, 0, alpha(DEEP, 0.50f * in * left));
        for (int k = 0; k < 3; k++) {
            float way = k == 1 ? -1 : 1, a = way * t * (0.34f - 0.04f * k) + k * 2.1f, q = r * (k == 0 ? 1 : k == 1 ? 0.78f : 0.52f) * in, y = s * (0.45f + 0.75f * k) + 0.12f * s * sin(t * 0.2f + k), tilt = 0.22f * way * (k == 2 ? 1.6f : 1), c = cos(a), d = sin(a), big = 0.95f * s, w = 1.05f;
            float ux = -d * way, uz = c * way, vx = c * cos(tilt), vy = sin(tilt), vz = d * cos(tilt); crescent(m, c * (q - 0.55f * big) - ux * big * 0.5f, y, d * (q - 0.55f * big) - uz * big * 0.5f, ux, 0, uz, vx, vy, vz, big * 1.35f, w, 0.72f * big, 0.16f * big, left);
            for (int o = 0; o < 3; o++) { float at = q - 0.55f * big + (o - 1) * big * 1.0f, back = o == 1 ? 1.9f : 1.35f; int n = m.some(18, 8); for (int i = 0; i <= n; i++) { float f = i / (float) n, b = a - way * back * (1 - f); m.point(cos(b) * at, y + (o - 1) * vy * big, sin(b) * at, s * (o == 1 ? 0.30f : 0.055f) * f, alpha(o == 1 ? GREEN : PALE, left * f * f * (o == 1 ? 0.22f : 0.9f))); } if (o == 1) m.blade(SOFT, true, 0, 0.5f, 0, 0.35f, 0.02f); else m.ribbon(RIBBON, true, 0, 0.5f); }
        }
        for (int i = 0, n = m.some(16, 7); i < n; i++) {
            float life = 20 + 6 * rnd(i, 1), at = t - 3 - 1.1f * i; if (at < 0) continue; int turn = (int) (at / life) * 29 + i; float f = at % life / life, a = turn * 2.39996f, q = r * 0.92f * (float) Math.sqrt(rnd(turn, 2)), x = cos(a) * q, z = sin(a) * q, b = a + 1.2f + rnd(turn, 3), l = s * (0.75f + 0.6f * rnd(turn, 4)) * ease(f * 7), fade = left * (1 - f);
            for (int o = 0; o < 3; o++) { float g = o == 0 ? 0.13f : o == 1 ? 0.075f : 0.022f; for (int j = 0; j <= 6; j++) { float e = j / 3f - 1, bend = 0.18f * l * (1 - e * e); m.point(x + cos(b) * l * e - sin(b) * bend, 0.06f + 0.01f * o, z + sin(b) * l * e + cos(b) * bend, s * g * (1 - e * e) + 0.001f, alpha(o == 0 ? GREEN : o == 1 ? 0xFF041A0C : WHITE, fade * (o == 0 ? 0.6f : 1))); } m.blade(o == 0 ? SOFT : RIBBON, o != 1, 0, 0.5f, -sin(b), 0, cos(b)); }
            for (int j = 0; j < 3; j++) { float v = 0.7f + 0.6f * rnd(turn + j, 5), y = s * (3.0f * v * f - 3.4f * f * f); if (y > 0) sliver(m, x + cos(a + j * 2) * s * f, y, z + sin(a + j * 2) * s * f, 0.15f * s, t * 0.5f, turn + j, left * (1 - f)); }
        }
    }

    /** A flurry: seven cuts through the middle, one after the other, each stays in the air; then all of them open at once and it falls to slivers. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), all = clamp((e - 0.50f) / 0.50f); int n = m.some(8, 5);
        for (int i = 0; i < n; i++) {
            float t0 = e - 0.05f * i; if (t0 <= 0) continue; float a = i * 2.39996f + 0.4f, tip = (rnd(i, 1) - 0.5f) * 1.7f, l = p * (1.9f + 0.5f * rnd(i, 2)) * ease(t0 / 0.05f), dx = cos(a) * cos(tip), dy = sin(tip) + 0.15f, dz = sin(a) * cos(tip), o = 0.25f * p; float x = (rnd(i, 3) - 0.5f) * o, y = (rnd(i, 4) - 0.5f) * 2.4f * o, z = (rnd(i, 5) - 0.5f) * o, apart = all > 0 ? sin(PI * Math.min(1, all * 1.6f)) : 0;
            cut(m, x, y, z, dx * l, dy * l, dz * l, p * (0.055f + 0.07f * clamp(1 - t0 / 0.08f) + 0.10f * apart), all > 0 ? 1 - smooth(all * 1.5f) : 1);
            if (t0 < 0.16f) { float f = t0 / 0.16f; crescent(m, x - dx * 0.4f * p + dx * l * (f - 0.2f), y - dy * 0.4f * p + dy * l * (f - 0.2f), z - dz * 0.4f * p + dz * l * (f - 0.2f), dx, 0, dz, -dz * 0.8f, 0.6f, dx * 0.8f, 0.95f * p, 1.0f, 0.42f * p, 0.10f * p, 1 - f); }
        }
        if (all > 0) {
            m.light(0, 0, 0, 1.6f * p, GREEN, clamp(1 - all * 3)); ripple(m, 0, 0, 0, 0.2f, 1, 0.1f, 2.6f * p, all * 1.3f, PALE); sparks(m, 0, 0, 0, 2.2f * p, all, 20, 5, WHITE, GREEN);
            for (int i = 0, c = m.some(26, 11); i < c; i++) { float d = p * (0.3f + 2.2f * ease(all) * (0.5f + 0.6f * rnd(i, 6))); sliver(m, way(i, c, 0) * d, way(i, c, 1) * d - 1.3f * p * all * all, way(i, c, 2) * d, p * (0.16f + 0.14f * rnd(i, 7)), t * 0.5f, i, 1 - all * all); }
        }
    }
}
