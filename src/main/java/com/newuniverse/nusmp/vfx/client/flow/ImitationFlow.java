package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Copy Magic: it has hardly any spells of its own. The hand lies on an open book, the writing runs out of it into a second one, and that is all; what is thrown is plain, a line of writing that has become hard. {@code glow} is the magic that is being copied. */
final class ImitationFlow implements FlowTrio {
    private static final int SILD = 0xFF3C4A78, SIL = 0xFFF0F5FF, PAPERD = 0xFFA88A58, PAPER = 0xFFFFF6DC, INK = 0xFF35265C;
    private final int glow;
    ImitationFlow() { this(0xFF8FA8FF); }
    ImitationFlow(int glow) { this.glow = glow | 0xFF000000; }

    /** A page: its middle, the way it looks (n), its up (u), half its width and height, how far it curls and how much is written. */
    private void page(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float ux, float uy, float uz, float wide, float high, float curl, float written, int salt) {
        if (high < 0.03f) return; float sx = uy * nz - uz * ny, sy = uz * nx - ux * nz, sz = ux * ny - uy * nx, side = nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) >= 0 ? 1 : -1; int rows = m.some(6, 2);
        for (int i = 0; i <= rows; i++) for (int k = 0; k < 3; k++) { float f = i * 2f / rows - 1, e = k - 1, b = curl * (f * f - 0.3f) * high + 0.10f * wide * e * e, tilt = -2 * curl * f; int c = blend(blend(PAPER, shade(PAPERD, PAPER, side * (nx + ux * tilt), side * (ny + uy * tilt), side * (nz + uz * tilt)), 0.62f), PAPERD, (k == 1 ? 0 : 0.25f) + (i == 0 || i == rows ? 0.2f : 0)); m.node(x + sx * e * wide - ux * f * high + nx * b, y + sy * e * wide - uy * f * high + ny * b, z + sz * e * wide - uz * f * high + nz * b, 0.4f, 0.4f, c); } m.net(MOON, false, 3);
        for (int i = 0, n = m.some(7, 2); i < n; i++) { float f = -0.72f + 1.45f * i / n, go = clamp(written * n - i); if (go < 0.05f) continue; float b = curl * (f * f - 0.3f) * high + 0.03f * high * side + 0.02f * side, from = -0.74f, to = mix(from, 0.74f - 0.5f * (i % 3 == 2 ? 1 : 0.3f * rnd(i, salt)), go), h = 0.036f * high; for (int k = 0; k < 4; k++) { float e = k % 2 == 0 ? from : to, g = f + (k < 2 ? -h : h) / high, q = b + 0.10f * wide * e * e; m.node(x + sx * e * wide - ux * g * high + nx * q, y + sy * e * wide - uy * g * high + ny * q, z + sz * e * wide - uz * g * high + nz * q, 0.4f, 0.4f, go < 1 && k % 2 == 1 ? glow : INK); } m.net(MOON, false, 2); }
    }

    /** An open book at x, y, z: two pages in a V round the spine, a cover under them; it looks along n, the top of its pages lies along u. {@code left}, {@code right} how much is written on each page. */
    private void book(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float ux, float uy, float uz, float s, float open, float left, float right, int cover) {
        if (s < 0.04f) return; float sx = uy * nz - uz * ny, sy = uz * nx - ux * nz, sz = ux * ny - uy * nx, a = mix(1.45f, 0.30f, open), c = cos(a), d = sin(a);
        for (int e = -1; e < 2; e += 2) {
            float px = sx * e * c + nx * d, py = sy * e * c + ny * d, pz = sz * e * c + nz * d, qx = nx * c - sx * e * d, qy = ny * c - sy * e * d, qz = nz * c - sz * e * d, w = 0.40f * s, hx = x + px * w, hy = y + py * w, hz = z + pz * w;
            box(m, hx - qx * 0.05f * s, hy - qy * 0.05f * s, hz - qz * 0.05f * s, px * 0.44f * s, py * 0.44f * s, pz * 0.44f * s, ux * 0.60f * s, uy * 0.60f * s, uz * 0.60f * s, qx * 0.025f * s, qy * 0.025f * s, qz * 0.025f * s, blend(cover, 0xFF000000, 0.55f), cover, 1);
            box(m, hx - qx * 0.005f * s, hy - qy * 0.005f * s, hz - qz * 0.005f * s, px * 0.39f * s, py * 0.39f * s, pz * 0.39f * s, ux * 0.54f * s, uy * 0.54f * s, uz * 0.54f * s, qx * 0.025f * s, qy * 0.025f * s, qz * 0.025f * s, PAPERD, PAPER, 1);
            page(m, hx + qx * 0.04f * s, hy + qy * 0.04f * s, hz + qz * 0.04f * s, qx, qy, qz, ux, uy, uz, 0.38f * s, 0.53f * s, 0.02f, e < 0 ? left : right, 3 + e);
        }
    }

    /** Lines of writing that fly from a to b in a low arc, letter after letter; {@code g} 0..1. */
    private void script(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float high, float s, float g, int many) {
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float f = clamp(g * 1.9f - 0.9f * i / n), o = (rnd(i, 4) - 0.5f) * 0.34f * s, in = smooth(Math.min(f, 1 - f) * 7); if (f <= 0 || f >= 1) continue; float x = mix(ax, bx, f), y = mix(ay, by, f) + high * 4 * f * (1 - f) * (0.75f + 0.5f * rnd(i, 5)) + o * in, z = mix(az, bz, f) + 0.30f * s * (rnd(i, 6) - 0.5f) * in, h = s * 0.013f * in, l = s * (0.022f + 0.045f * rnd(i, 2)) * in, a = 0.5f * sin(i * 2.4f + g * 9); box(m, x, y, z, l * cos(a), l * sin(a), 0, -h * sin(a), h * cos(a), 0, 0, 0, 0.008f * s, INK, INK, 1); if (i % 3 == 0) m.light(x, y, z, 0.09f * s, glow, 0.8f * in); }
    }

    /** Echo Bolt: the page before the hand is written on, one line of the writing tears loose, straightens into a plain bolt and flies; an echo of it follows, paler. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, up = ease(t / (0.10f * dur)), h = clamp((t - arrive) / (dur - arrive)), gone = smooth((h - 0.30f) / 0.40f), s = 0.85f * p * up * (1 - gone);
        page(m, 0.35f * p, 0, 0, 1, 0, 0, 0, 1, 0, 0.42f * s, 0.58f * s, 0.10f + 0.04f * sin(t * 0.5f), clamp(t / (0.14f * dur)), 1); if (gone < 1) m.light(0.40f * p, 0, 0, 0.55f * p, glow, 0.5f * (1 - gone));
        for (int k = 0; k < 2; k++) {
            float go = clamp((t - (0.12f + 0.12f * k) * dur) / (0.30f * dur)), e = clamp((t - (0.42f + 0.12f * k) * dur) / (0.30f * dur)); if (go <= 0) continue; float x = mix(0.45f * p, L, go * (0.7f + 0.3f * go)), l = Math.min(0.95f * p, x) * (1 - 0.15f * k), y = 0.16f * p * k, fade = k == 0 ? 1 : 0.6f;
            if (e <= 0) { point3(m, x - l, y, 0, l, 0, 0, 0.075f * p, 0.03f * p, 0.72f, 0.8f, 6, t * 0.2f, blend(INK, glow, 0.5f), blend(glow, SIL, 0.75f), 1); m.point(Math.max(0.4f * p, x - 2.4f * p), y, 0, 0.01f, alpha(glow, 0)); m.point(x - 0.2f * p, y, 0, 0.13f * p, alpha(glow, 0.8f * fade)); m.ribbon(SOFT, true, 1, 0); m.halo(x - 0.2f * p, y, 0, 0.2f, 0.45f * p, alpha(glow, 0.6f * fade)); for (int i = 0, n = m.some(8, 3); i < n; i++) { float q = x - l - 0.22f * p * i, a = i * 2.1f + t * 0.5f; if (q > 0.45f * p) box(m, q, y + 0.12f * p * cos(a), 0.12f * p * sin(a), 0.05f * p, 0, 0, 0, 0.022f * p, 0, 0, 0, 0.01f * p, INK, glow, 1); } }
            else if (e < 1) { m.light(L, y, 0, 0.7f * p, glow, (1 - e) * fade); ripple(m, L, y, 0, 1, 0, 0, 1.1f * p, e, glow); for (int i = 0, n = m.some(10, 4); i < n; i++) { float d = p * ease(e) * (0.4f + 0.5f * rnd(i, k)), q = p * 0.05f * (1 - e); box(m, L + way(i, n, 0) * d, y + way(i, n, 1) * d - 0.5f * p * e * e, way(i, n, 2) * d, q * 1.6f, 0, 0, 0, q * 0.7f, 0, 0, 0, q * 0.3f, INK, glow, 1); } }
        }
    }

    /** Pages stand round the caster like a paper screen and turn slowly; whatever is cast in there writes itself down on one after the other. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 10) / 10), left = 1 - smooth(over), s = 0.42f + 0.15f * r; int n = Math.max(7, Math.min(12, Math.round(r * 2.5f)));
        for (int i = 0; i < n; i++) { float a = i * TAU / n + t * 0.010f, g = ease((t - 0.6f * i) / 6) * left, c = cos(a), d = sin(a), y = s * (0.95f + 0.07f * sin(t * 0.11f + i * 1.7f)), w = clamp(frac(t * 0.012f - i / (float) n) * 3.2f), turn = 0.25f * sin(t * 0.06f + i), nx = -c * cos(turn) + d * sin(turn), nz = -d * cos(turn) - c * sin(turn); page(m, c * r * 0.93f, y, d * r * 0.93f, nx, 0, nz, 0, 1, 0, 0.48f * s * g, 0.68f * s * g, 0.09f + 0.04f * sin(t * 0.15f + i), w, i); if (w > 0.02f && w < 1) m.light(c * r * 0.90f, y + s * (0.5f - w), d * r * 0.90f, 0.32f * s, glow, 0.7f * g); }
        for (int i = 0; i < 3; i++) { float f = frac(t * 0.012f + i / 3f), a = t * 0.010f + (float) Math.floor(t * 0.012f + i / 3f) * 2.4f + i, g = smooth(f * 3); script(m, 0, 0.9f, 0, cos(a) * r * 0.88f, s * 1.1f, sin(a) * r * 0.88f, 0.5f * s, s, over > 0 ? 0 : f, 24); }
        hoop(m, 0, 0.03f * s, 0, 0, 1, 0, r, 0.03f * s, 0.025f * s, 0, 36, INK, glow, smooth(t / 7) * left);
    }

    /** Copy: a grimoire opens, the hand lies on it; a second one, still empty, slides out of its side; the writing runs over from page to page, both flash once, and both close. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), open = ease(e * 6) * (1 - smooth((e - 0.74f) / 0.18f)), s = 0.98f * p * smooth(e * 10) * (1 - smooth((e - 0.86f) / 0.14f)), out = ease((e - 0.14f) / 0.18f), run = clamp((e - 0.30f) / 0.34f), done = clamp(1 - Math.abs(e - 0.68f) * 14), x = 0.86f * p * out, y = 0.35f * p + 0.04f * p * sin(t * 0.3f);
        float nx = 0.12f, ny = 0.72f, nz = 0.68f, ux = 0, uy = 0.6867f, uz = -0.727f; int own = 0xFF6B4A34, copy = blend(glow, SIL, 0.25f);
        book(m, -x, y, 0, nx, ny, nz, ux, uy, uz, s, open, 1, 1, own); if (out > 0.02f) book(m, x, y, 0, nx, ny, nz, ux, uy, uz, s * out, open, clamp(run * 2.2f - 0.2f), clamp(run * 2.2f - 1.1f), copy);
        script(m, -x, y + 0.15f * p, 0.10f * p, x, y + 0.15f * p, 0.10f * p, 0.42f * p, p, run, 60); if (done > 0) { m.light(-x, y + 0.1f * p, 0.1f * p, 0.8f * p, glow, 0.7f * done); m.light(x, y + 0.1f * p, 0.1f * p, 0.8f * p, glow, done); }
        for (int k = 0; k < 2; k++) m.halo(k == 0 ? -x : x, y, 0, 0.3f * p, 0.95f * p, alpha(glow, 0.35f * open * (k == 0 ? 1 : out)));
    }
}
