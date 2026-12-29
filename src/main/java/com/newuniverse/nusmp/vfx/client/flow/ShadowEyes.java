package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.ShadowSpells.*;
import static com.newuniverse.nusmp.vfx.client.flow.ShadowNacht.*;
import static com.newuniverse.nusmp.vfx.client.flow.ShadowPlain.f;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Shadow Magic, the smaller pages. Nacht's, with the devils in them. */
final class ShadowEyes {
    private ShadowEyes() {}
    private static final PaintFigure[] KID = {f("sh_kid0"), f("sh_kid1"), f("sh_kid2"), f("sh_kid3")};
    private static final PaintFigure TOE = f("sh_toe");
    private static final int LEAF = 0xFFA6F06A;
    private static final float PI = 3.1416f;

    /** A hand: grip 0 = open and spread, 1 = closed. */
    private static void hand(MagicMesh m, float x, float y, float z, float S, float yaw, float tip, float grip, float shiver) {
        int first = m.quads(); PaintFigure.rest(); PaintFigure.bend(0, 0.22f * grip, 0, 0); PaintFigure.bend(1, 0.55f * grip - 0.12f * (1 - grip) + shiver, 0, 0);
        for (int k = 0; k < 4; k++) { PaintFigure.bend(2 + 2 * k, -0.25f + 0.95f * grip, 0, (1.5f - k) * 0.17f * (1 - grip)); PaintFigure.bend(3 + 2 * k, 0.15f + 0.95f * grip, 0, 0); } PaintFigure.bend(10, 0.7f * grip, 0, -0.35f * (1 - grip));
        HAND.draw(m, x, y, z, S, yaw, tip, -99, 99, 0.1f, 0xFFFFFFFF); under(m, first, 0);
    }
    /** A strip through the dots of the ground helper's kind, but free in the air: from a to b, wide w, with one pale side above. */
    private static void band(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float w) { for (int o = 0; o < 2; o++) { float e = o == 0 ? 0.025f : 0; int c = o == 0 ? PALE : INK; for (int i = 0; i < 2; i++) { float x = i == 0 ? x0 : x1, y = i == 0 ? y0 : y1, z = i == 0 ? z0 : z1; m.node(x, y - w, z, 0.5f, 0.5f, c); m.node(x, y + w + e, z, 0.5f, 0.5f, c); } m.net(SOFT, false, 2); } }

    // ------------------------------------------------------------------ Dark Garden Invitation
    /** The same flower at both ends: six great hands stand up out of the ground like petals and shut over a shadow standing there, which sinks; when they open again one flower is empty and in the other one stands the traveller. Small hands grow round it like a garden. */
    static void garden(MagicMesh m, float t, float dur, float r) {
        float k0 = r / 1.4f, rise = ease((t - 0.3f) / 3.6f), shut = smooth((t - 3.5f) / 3) * (1 - clamp((t - 11.5f) / 2.2f)), out = smooth((t - 23) / 6), spring = t > 11.5f ? 0.12f * (float) Math.exp(-(t - 11.5f) * 0.3f) * sin((t - 11.5f) * 1.5f) : 0; int first = m.quads();
        patch(m, 0, 0.012f, 0, 2.5f * k0 * ease(t / 4) * (1 - smooth((t - 24) / 6)), 151);
        smoke(m, 0, 0, 0, 1.5f * k0, 2.4f, t, m.some(14, 6), smooth(t / 4) * (1 - smooth((t - 22) / 7)), 0xFF5C86C8, 401);
        if (t < 7) { PaintFigure.rest(); PaintFigure.bend(2, 0, 0, 0.12f); PaintFigure.bend(3, 0, 0, -0.12f); MAN.draw(m, 0, 0.02f - 2.1f * smooth((t - 2.5f) / 4), 0, 0.0625f, UP, 0, -99, 99, 0.1f, 0xFFFFFFFF); under(m, first, 0); }
        for (int k = 0; k < 6; k++) {
            float a = UP + TAU * (k + 0.5f) / 6, sway = 0.05f * sin(t * 0.35f + 2 * k), tip = mix(-UP, mix(-1.02f + sway, 0.10f, shut) - spring, rise); tip = mix(tip, -UP, out);
            hand(m, sin(a) * 1.18f * k0, 0.03f, cos(a) * 1.18f * k0, 0.066f * k0 * (0.3f + 0.7f * rise) * (1 - smooth((t - 25.5f) / 4.5f)), a + PI, tip, mix(0.05f, 1, shut) * (1 - out), 0.04f * shut * sin(t * 2.6f + k));
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) {                                 // the garden: small ones, waving
            float a = TAU * (i + 0.6f * rnd(i, 152)) / n, D = (2.2f + 1.5f * rnd(i, 153)) * k0, b = t - 4 - 3.5f * rnd(i, 154), g = ease(b / 3), gone = smooth((t - 21 - 3 * rnd(i, 155)) / 4), v = sin(t * 0.5f + 3 * i); if (b <= 0 || gone >= 1) continue;
            patch(m, sin(a) * D, 0.011f, cos(a) * D, 0.34f * g * (1 - gone), 156 + i); hand(m, sin(a) * D, 0.02f, cos(a) * D, (0.020f + 0.014f * rnd(i, 157)) * k0, a + PI + 0.5f * v, mix(-UP, -0.15f + 0.22f * v, g * (1 - gone)), 0.28f + 0.22f * v, 0);
        }
        hop(m, t - 0.6f, 0, 0, 0, 2.1f, 0.4f, m.some(7, 4), 158);
        float q = t - 11.5f; if (q > 0 && q < 10) for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = TAU * rnd(i, 159), D = 0.9f + 1.9f * rnd(i, 160) * ease(q / 6); scrap(m, cos(a) * D, Math.max(0.04f, 0.9f + 1.5f * rnd(i, 161) + 0.14f * q - 0.045f * q * q), sin(a) * D, (0.12f + 0.16f * rnd(i, 162)) * (1 - smooth((q - 5) / 5)), i + q * 0.3f, i + q * 0.4f); }
    }

    // ------------------------------------------------------------------ Walgner's Call
    /** The rooster shoots up behind the caster, throws its head back and crows four times: each call runs over the ground as a torn crown of paper, as far as it can be heard. */
    static void crow(MagicMesh m, float t, float dur, float r) {
        float G = -0.965f, up = clamp(t / 1.8f), down = smooth((t - 14) / 7), jaw = 0; int first = m.quads(); boolean own = len(m.eye(0), m.eye(1) - 0.62f, m.eye(2)) < 0.8f; up = 1 - (1 - up) * (1 - up) * (1 - up) * cos(up * 3.8f);
        for (int i = 0; i < 4; i++) { float q = t - 1.2f - 2.6f * i; if (q > 0) jaw = Math.max(jaw, (i == 3 ? 1.25f : 1) * smooth(q / 0.7f) * (1 - smooth((q - 1.2f) / (i == 3 ? 5 : 1.3f)))); }
        if (!own) { devil(m, 3, -0.85f, G + 0.04f, 0, 0.066f * (1 - 0.4f * down), UP, -(1 - up) - 0.16f * jaw - down, 1.0f + 0.9f * jaw * up, 0.15f, 2.1f * jaw); under(m, first, G); }
        smoke(m, -0.6f, G, 0, 1.3f, 3.6f, t, m.some(14, 6), smooth(t / 2) * (1 - smooth((t - 14) / 6)), GLINT[3], 431);
        patch(m, 0, G + 0.012f, 0, 1.5f * smooth(t / 2) * (1 - smooth((t - 17) / 6)), 171);
        for (int i = 0; i < 4; i++) {
            float q = t - 1.2f - 2.6f * i, big = i == 3 ? 1.35f : 1, D = 0.7f + (r - 0.7f) * ease(q / 6.5f), h = (0.80f * big) * (1 - smooth((q - 3) / 5)); if (q <= 0 || h < 0.02f) continue;
            for (int o = 0; o < 2; o++) { for (int k = 0; k <= 28; k++) { int j = k % 28; float a = TAU * (j + 0.3f * rnd(j, 172 + i)) / 28, d = D * (0.94f + 0.12f * rnd(j, 176 + i)), y = h * (j % 2 == 0 ? 0.10f : 0.55f + 0.7f * rnd(j, 180 + i)) + (o == 0 ? 0.035f : 0), e = d + 0.35f * y; m.node(cos(a) * d, G + 0.01f, sin(a) * d, 0.5f, 0.5f, o == 0 ? PALE : INK); m.node(cos(a) * e - (o == 0 ? 0.03f : 0), G + 0.01f + y, sin(a) * e - (o == 0 ? 0.03f : 0), 0.5f, 0.5f, o == 0 ? PALE : INK); } m.net(SOFT, false, 2); }
        }
        hop(m, t - 1.4f, 0, G, 0, 3.4f, 0.6f, m.some(10, 5), 184);
        for (int i = 0, n = m.some(12, 6); i < n && t > 1.4f; i++) { float b = clamp((t - 1.4f - 4 * rnd(i, 185)) / 16), a = TAU * rnd(i, 186), D = 1 + 2.6f * rnd(i, 187) * ease(b * 2); if (b <= 0 || own && cos(a) > 0.6f) continue; feather(m, cos(a) * D, G + 0.03f + 2.6f * (1 - b) * smooth(b * 5), sin(a) * D, 0.40f * smooth(b * 6) * smooth((1 - b) * 5), a + 0.7f * sin(b * 12 + i), 0.7f * cos(b * 12 + i)); }
    }
    /** On everyone who heard it: the rooster's foot comes up out of their own shadow and holds them. */
    static void foot(MagicMesh m, float t, float dur, float r) {
        float S = 0.052f * r, in = clamp(t / 2.4f), off = smooth((t - dur + 5) / 5), grip = in * in * (1 - off); patch(m, 0, 0.012f, 0, 1.05f * r * smooth(t / 1.5f) * (1 - off), 191);
        for (int k = 0; k < 4; k++) {
            float a = k == 3 ? PI : (k - 1) * 0.85f, sq = grip > 0.98f ? 0.03f * sin(t * 1.7f + k) : 0; if (k != 1) knife(m, 0, 0.018f, 0, a, 0.2f, 0.2f + 1.5f * r * smooth(t / 1.5f) * (1 - off), 0.16f * r, 0.12f); int first = m.quads();
            PaintFigure.rest(); PaintFigure.bend(0, mix(-0.5f, 0.12f, grip), 0, 0); PaintFigure.bend(1, mix(0.1f, 0.62f, grip) + sq, 0, 0); PaintFigure.bend(2, mix(0.1f, 0.85f, grip) + sq, 0, 0); PaintFigure.bend(3, mix(0.1f, 0.75f, grip), 0, 0);
            TOE.draw(m, cos(a) * 0.86f * r, 0.02f - 1.2f * r * (1 - ease(t / 1.6f)) - 1.6f * r * off, sin(a) * 0.86f * r, S, UP - a + PI, 0, -99, 99, 0.1f, 0xFFFFFFFF); under(m, first, 0);
        }
        hop(m, t - 1.6f, 0, 0, 0, 1.2f * r, 0.35f, 3, 192);
    }

    // ------------------------------------------------------------------ Second Sight
    /** One eye cut out of paper: middle c, half width w along u, half height h along v, n = the way it looks. open 0..1, look -1..1; lash = spikes on the upper lid; both = seen from behind too. */
    private static void eye(MagicMesh m, float cx, float cy, float cz, float ux, float uz, float vx, float vy, float vz, float w, float h, float open, float look, float lash, int n, boolean both) {
        if (w < 0.03f) return; float nx = uz * vy, ny = -(uz * vx - ux * vz), nz = -ux * vy;
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= n; i++) { float u = -1 + 2f * i / n, H = lid(u), top = h * (1.16f * H + 0.10f) + (i % 2 == 1 && i > 1 && i < n - 1 ? lash * h * H : 0) + (o == 0 ? 0.03f + 0.03f * h : 0), low = h * (1.10f * H + 0.06f), x = u * w * 1.16f - (o == 0 ? 0.03f : 0), e = (o - 1) * 0.006f; m.node(cx + ux * x + vx * top + nx * e, cy + vy * top + ny * e, cz + uz * x + vz * top + nz * e, 0.5f, 0.5f, o == 0 ? PALE : INK); m.node(cx + ux * x - vx * low + nx * e, cy - vy * low + ny * e, cz + uz * x - vz * low + nz * e, 0.5f, 0.5f, o == 0 ? PALE : INK); } m.net(SOFT, false, 2); }
        if (open < 0.03f) return; float R = h * 0.82f, off = look * w * 0.42f;
        for (int s = both ? -1 : 1; s <= 1; s += 2) for (int l = 0; l < 4; l++) {     // the ground of the eye, the iris in two steps, the slit
            int c = l == 0 ? 0xFF2C3B22 : l == 1 ? 0xFF6FB53E : l == 2 ? LEAF : INK, k = l == 0 ? n : l == 3 ? 2 : 6; float rx = l == 0 ? w : l == 1 ? R : l == 2 ? R * 0.72f : R * 0.17f, ry = l == 0 ? 9 : l == 1 ? R : l == 2 ? R * 0.72f : R * 0.86f, e = s * (0.010f + 0.008f * l);
            for (int i = 0; i <= k; i++) { float q = -1 + 2f * i / k, x = q * rx + (l == 0 ? 0 : off), H = open * h * lid(Math.max(-1, Math.min(1, x / w))), y = Math.min(H, ry * (l == 3 ? 1 - Math.abs(q) : (float) Math.sqrt(Math.max(0, 1 - q * q)))); m.node(cx + ux * x + vx * y + nx * e, cy + vy * y + ny * e, cz + uz * x + vz * y + nz * e, 0.5f, 0.5f, c); m.node(cx + ux * x - vx * y + nx * e, cy - vy * y + ny * e, cz + uz * x - vz * y + nz * e, 0.5f, 0.5f, c); } m.net(SOFT, false, 2); }
    }
    private static float lid(float u) { return (float) Math.pow(Math.max(0, 1 - u * u), 0.8); }
    /** The caster's shadow stands up behind them like a banner and opens one great cat's eye over their head; then every bit of shadow in the grass round about opens an eye of its own, further and further out, and all of them look about. */
    static void sight(MagicMesh m, float t, float dur, float r) {
        float up = clamp((t - 1.5f) / 5), end = t - (dur - 14), fall = clamp((end - 3) / 6), Y = 3.75f; boolean own = len(m.eye(0), m.eye(1) - 1.6f, m.eye(2)) < 0.7f; up = 1 - (1 - up) * (1 - up) * (1 - up) * cos(up * 3.2f); fall *= fall; up *= 1 - fall;
        float open = smooth((t - 9) / 2.2f) * (1 - 0.95f * (smooth((t - 25) / 1.2f) - smooth((t - 26.6f) / 1.4f))) * (1 - smooth(end / 2.5f)), look = 0.8f * (smooth((t - 13) / 2) - 2 * smooth((t - 19) / 2) + 1.7f * smooth((t - 29) / 2.5f) - 0.7f * smooth((t - 38) / 3));
        patch(m, 0, 0.012f, 0, 1.5f * smooth(t / 3) * (1 - smooth((end - 6) / 7)), 201);
        smoke(m, -0.4f, 0, 0, 1.1f, 3.6f, t, own ? 0 : m.some(14, 6), smooth(t / 4) * (1 - smooth(end / 8)), GLINT[2], 441);
        if (!own && up > 0.02f) {
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= 6; i++) { float f = i / 6f, y = (Y - 0.4f) * f * up, w = 0.10f + 0.42f * (1 - f) * (1 - f) + 0.30f * f * f + (o == 0 ? 0.035f : 0), x = -0.55f - 0.35f * sin(PI * f), z = 0.10f * sin(f * 5 + t * 0.2f); int c = o == 0 ? PALE : INK; m.node(x + (o - 1) * 0.006f, 0.02f + y, z - w, 0.5f, 0.5f, c); m.node(x + (o - 1) * 0.006f, 0.02f + y, z + w - (o == 0 ? 0.035f : 0), 0.5f, 0.5f, c); } m.net(SOFT, false, 2); }
            eye(m, -0.55f, Math.max(0.1f, Y * up), 0, 0, 1, 0, 1, 0, 2.15f * smooth((t - 2.5f) / 4) * (1 - 0.6f * fall), 0.92f * smooth((t - 3.5f) / 4) * (1 - 0.6f * fall), open, look, 0.42f + 0.05f * sin(t * 0.5f), 18, true);
        }
        for (int i = 0, n = m.some(22, 10); i < n; i++) {
            float D = 1.9f + (1.75f * r - 1.9f) * (float) Math.sqrt((i + 0.5f) / n), a = i * 2.39996f + 0.7f * rnd(i, 202), b = t - 8 - D * 1.15f, op = smooth(b / 2) * (1 - smooth((end + D * 0.5f - 3) / 2)), s = (0.50f + 0.42f * rnd(i, 203)) * smooth((b + 2.5f) / 2.5f) * (1 - smooth((end + D * 0.5f - 4) / 4)); if (s < 0.05f) continue; if (frac(t * 0.021f + rnd(i, 204)) > 0.96f) op *= 0.1f;
            float c = cos(a), z = sin(a); eye(m, c * D, 0.025f + 0.001f * i, z * D, -z, c, c, 0.12f, z, s, 0.50f * s, op, 0.8f * sin(t * 0.16f + 2 * i), 0.55f, 6, false);
        }
        if (own && t > 2 && t < 12) {                                                  // in your own eyes: one slow blink, and the ground is full of eyes
            float shutIt = smooth((t - 3) / 3) * (1 - smooth((t - 8) / 3)), h = mix(1.0f, 0.02f, shutIt); for (int s = -1; s <= 1; s += 2) for (int o = 0; o < 2; o++) { for (int i = 0; i <= 12; i++) { float u = -1 + i / 6f, y = s * (h * (1.15f - 0.55f * u * u) + 0.05f * rnd(i, 205) - (o == 0 ? 0.016f : 0)); m.node(0.9f + 0.004f * o - 0.008f, 1.62f + y, u * 1.5f, 0.5f, 0.5f, o == 0 ? LEAF : INK); m.node(0.9f + 0.004f * o - 0.008f, 1.62f + s * 1.6f, u * 1.5f, 0.5f, 0.5f, o == 0 ? LEAF : INK); } m.net(SOFT, false, 2); }
        }
    }

    // ------------------------------------------------------------------ Dark Hunting Ground
    /** The ground round the caster turns into a hunting ground at night. Four hounds run round its edge as flat shadows; every twenty ticks they jump up out of the ground, tear through the middle from all four sides and dive again, while Gimodelo looks in over the wall. */
    static void hunt(MagicMesh m, float t, float dur, float r) {
        float close = ease(t / 9), end = t - (dur - 9), out = smooth((end - 2) / 7), hit = (t + 10) % 20 - 10; field(m, 0.97f * r * ease(t / 7) * (1 - out)); patch(m, 0, 0.022f, 0, 1.1f * smooth(t / 4) * (1 - out), 210);
        gloom(m, 0, 0, 0, 1.0f * r, t, close * (1 - out), m.some(18, 10)); smoke(m, cos(0.62f) * 1.12f * r, 0, sin(0.62f) * 1.12f * r, 0.26f * r, 0.7f * r, t, m.some(14, 6), smooth((t - 5) / 6) * (1 - out), GLINT[0], 421);
        float wood = ease((t - 2) / 8) * (1 - out); if (wood > 0.03f) for (int o = 0; o < 2; o++) { int n = 62; for (int i = 0; i <= n; i++) { int j = i % n; float a = TAU * (j + 0.4f * rnd(j, 215)) / n, D = 0.955f * r, y = wood * (j % 2 == 0 ? 0.25f + 0.5f * rnd(j, 216) : 0.10f * r + 0.24f * r * rnd(j, 216) * rnd(j, 217)) * (a < 0.9f && a > 0.3f ? 0.6f : 1) + (o == 0 ? 0.045f : 0), q = D - 0.05f * y; int c = o == 0 ? PALE : INK; m.node(cos(a) * D, 0.01f, sin(a) * D, 0.5f, 0.5f, c); m.node(cos(a) * q - (o == 0 ? 0.03f : 0), y, sin(a) * q - (o == 0 ? 0.03f : 0), 0.5f, 0.5f, c); } m.net(SOFT, false, 2); }     // the wood round the ground, cut from paper
        for (int i = 0; i < 9 && wood > 0.5f; i++) { float a = TAU * (i + 0.7f * rnd(i, 218)) / 9 + 0.9f, D = 0.93f * r, y = 0.55f + 0.9f * rnd(i, 219), b = clamp(sin(t * 0.13f + 4 * i) * 4) * (1 - out) * 0.09f; if (b < 0.01f) continue; for (int e = -1; e <= 1; e += 2) { float c = a + e * 0.032f, w = 0.021f; m.node(cos(c - w) * D, y - e * 0.05f, sin(c - w) * D, 0.5f, 0.5f, 0xFF8AD8FF); m.node(cos(c) * D, y - b, sin(c) * D, 0.5f, 0.5f, 0xFF8AD8FF); m.node(cos(c) * D, y + b, sin(c) * D, 0.5f, 0.5f, 0xFF8AD8FF); m.node(cos(c + w) * D, y + e * 0.05f, sin(c + w) * D, 0.5f, 0.5f, 0xFF8AD8FF); m.net(SOFT, false, 2); } }
        float g = clamp((t - 6) / 7), a0 = 0.62f; g = 1 - (1 - g) * (1 - g) * (1 - g) * cos(g * 3.4f); int first = m.quads(); float lean = 0.12f + 0.04f * sin(t * 0.12f) + (t > 12 && hit > -4 && hit < 6 ? 0.10f * smooth((hit + 4) / 3) * (1 - smooth(hit / 6)) : 0), bark = t > 12 ? smooth((hit + 4) / 3) * (1 - smooth((hit - 1) / 4)) : 0;
        if (t > 6 && end < 7) { devil(m, 0, cos(a0) * 1.12f * r, 0.04f, sin(a0) * 1.12f * r, 0.0165f * r, (float) Math.atan2(-cos(a0), -sin(a0)), mix(-1, lean, g) - 1.1f * out, 0.9f + 0.3f * bark, 0.55f + 0.5f * bark, 0.2f + bark); under(m, first, 0); }
        for (int i = 0; i < 4; i++) {
            int c = (int) Math.floor((t + 10) / 20); float q = t - 20 * c, A = i * UP + 0.45f + c * (PI - 0.35f + 1.2f), E = A + PI - 0.35f, x, z, yaw, lie = 1, y = 0, D = 0.84f * r; if (c == 0) { q = Math.max(q, 5.1f); E = A + PI - 0.35f; }
            if (Math.abs(q) < 5 && end < 0) { float f = (q + 5) / 10, x0 = cos(A) * D, z0 = sin(A) * D, x1 = cos(E) * D, z1 = sin(E) * D; f = f * f * (3 - 2 * f); x = mix(x0, x1, f); z = mix(z0, z1, f); float px = -(z1 - z0), pz = x1 - x0, l = (i % 2 == 0 ? 3.3f : 2.5f) / len(px, 0, pz) * sin(PI * f); x += px * l; z += pz * l; yaw = (float) Math.atan2(x1 - x0, z1 - z0); y = 1.25f * sin(PI * f); lie = 1 - smooth(f * 7) * smooth((1 - f) * 7); }
            else { float a = q > 0 ? E + 1.2f * (q - 5) / 10 : A - 1.2f * (-5 - q) / 10; x = cos(a) * D; z = sin(a) * D; yaw = -a; }
            float S = 0.088f * smooth((t - 3 - i) / 3) * (1 - smooth((end - 1) / 5)); if (S > 0.005f) { int f0 = m.quads(); hound(m, x, z, S, yaw, lie, t * 1.25f + 1.7f * i, 0.55f * (1 - lie)); if (y > 0) for (int k = f0 * 12 + 1; k < m.quads() * 12; k += 3) m.pos[k] += y; }
            if (t > 12 && end < 0) rip(m, hit + 1.2f - 0.5f * i, i, 0.26f * r);
        }
        if (t > 12) { float n = t % 20; if (n < 9 && end < 0) hop(m, n, 0, 0, 0, 0.42f * r, 0.5f, m.some(8, 4), 211); }
        if (end > 0.3f && end < 9) for (int i = 0, n = m.some(26, 12); i < n; i++) { float a = TAU * rnd(i, 212), b = 1.35f * rnd(i, 213), q = end - 0.3f, D = r * cos(b) * (1 + 0.03f * q), y = Math.max(0.04f, 0.18f * r + r * sin(b) * 0.95f - 0.075f * q * q - 0.1f * q); scrap(m, cos(a) * D, y, sin(a) * D, (0.3f + 0.45f * rnd(i, 214)) * (1 - smooth((q - 4) / 4.5f)), i + 0.3f * q, i + 0.4f * q); }
    }
    /** Three torn strokes in the air where a hound went through, breast high. */
    private static void rip(MagicMesh m, float q, int i, float D) {
        if (q <= 0 || q > 7) return; float far = ease(q / 1.8f), thin = 1 - smooth((q - 2) / 5), a = i * UP + 1.1f, c = cos(a), s = sin(a);
        for (int k = 0; k < 3; k++) for (int o = 0; o < 2; o++) { for (int j = 0; j <= 5; j++) { float f = j / 5f * far, u = -1.3f + 2.6f * f, y = 2.0f - 0.33f * k - 1.1f * f + 0.25f * sin(3 * f), w = (0.10f - 0.02f * k) * sin(PI * j / 5f) * thin, e = o == 0 ? 0.03f * thin * sin(PI * j / 5f) : 0, B = D + 0.25f * u * u; int col = o == 0 ? PALE : INK; m.node(c * B - s * u, y - w, s * B + c * u, 0.5f, 0.5f, col); m.node(c * B - s * u, y + w + e, s * B + c * u, 0.5f, 0.5f, col); } m.net(SOFT, false, 2); }
    }

    // ------------------------------------------------------------------ Kids' Playground
    /** Eight little shadows with their devils' ears hop up out of the ground and dance round the one in the middle, each with a ribbon in its hand. The ribbons wind them up like a maypole; then the children lean back and pull, and will not let go. */
    static void kids(MagicMesh m, float t, float dur, float r) {
        float end = t - (dur - 11), run = clamp((t - 3) / 13), spin = 5.2f * (run - 0.5f * run * run) * 2, R = mix(0.86f, 0.52f, smooth(run)) * r, tight = smooth((t - 15) / 1.6f), wind = smooth(run) * (1 - smooth(end / 2)), coil = mix(1.05f, 0.56f, tight), tug = t > 16 && end < 0 ? sin(clamp(((t - 16) % 9) / 4) * PI) : 0;
        patch(m, 0xFF0D0D15, 0, 0.012f, 0, 1.08f * r * ease(t / 4) * (1 - smooth((end - 3) / 8)), 221);
        gloom(m, 0, 0, 0, 1.0f * r, t, 0.8f * smooth(t / 6) * (1 - smooth(end / 8)), m.some(10, 6)); smoke(m, 0, 0, 0, 0.8f * r, 2.2f, t, m.some(12, 6), smooth(t / 5) * (1 - smooth(end / 8)), 0xFF5C86C8, 411);
        if (wind > 0.02f) for (int s = 0; s < 2; s++) for (int o = 0; o < 2; o++) { int n = 26; for (int i = 0; i <= n; i++) { float f = i / (float) n, a = s * PI + f * wind * TAU * 2.1f + spin, y = 0.35f + 1.45f * f * wind + 0.04f * sin(9 * f + s), w = 0.085f + 0.02f * sin(5 * f + s), q = coil * (1 - 0.18f * Math.abs(f - 0.5f)) * (1 - 0.05f * tug) + 0.02f * s, e = o == 0 ? 0.03f : 0; int c = o == 0 ? PALE : INK; m.node(cos(a) * (q - o * -0.004f), y - w, sin(a) * q, 0.5f, 0.5f, c); m.node(cos(a) * q, y + w + e, sin(a) * q, 0.5f, 0.5f, c); } m.net(SOFT, false, 2); }
        for (int k = 0, n = m.some(8, 6); k < n; k++) {
            float a = TAU * k / n + spin, b = clamp((t - 0.4f - 0.28f * k) / 3), away = ease((end - 0.6f * rnd(k, 222)) / 7), lie = clamp((end - 3 - 2 * rnd(k, 223)) / 3), D = R + 0.05f * r * tug + 0.55f * r * away, x = cos(a) * D, z = sin(a) * D, step = t * 1.7f + 1.3f * k, w = sin(step) * (t < 16 || end > 0 ? 1 : 0), y = (b < 1 ? 0.75f * sin(PI * b) : 0) + 0.09f * Math.abs(w); if (b <= 0) continue;
            float S = 0.060f * (0.85f + 0.3f * rnd(k, 224)) * ease(b * 1.6f) * (1 - smooth((lie - 0.5f) * 2)), yaw = mix(UP - a - UP, UP - a + PI, tight * (end > 0 ? 0 : 1)); if (end > 0) yaw = UP - a; float pull = tight * (end > 0 ? 0 : 1);
            PaintFigure.rest(); PaintFigure.bend(1, 0.1f * w, 0, 0.16f * sin(t * 0.8f + k)); PaintFigure.bend(2, -1.35f * pull + 0.9f * w * (1 - pull), 0, 0.5f * (1 - pull)); PaintFigure.bend(3, -1.35f * pull - (1 - pull) * 1.2f, 0, -0.25f * (1 - pull)); PaintFigure.bend(4, 0.8f * w - 0.35f * pull, 0, 0); PaintFigure.bend(5, -0.8f * w - 0.55f * pull, 0, 0);
            int first = m.quads(); KID[k % 4].draw(m, x, 0.03f + y, z, S, yaw, -(0.38f + 0.12f * tug) * pull + lie * UP, -99, 99, 0.1f, 0xFFFFFFFF); under(m, first, 0);
            if (wind > 0.05f && end < 1) band(m, cos(a) * (D - 0.3f), 0.03f + y + 12.5f * S, sin(a) * (D - 0.3f), cos(a + 0.5f) * coil, 0.55f + 1.1f * rnd(k, 225) * wind, sin(a + 0.5f) * coil, 0.028f);
        }
        hop(m, t - 0.5f, 0, 0, 0, 0.8f * r, 0.45f, m.some(8, 4), 226);
        if (end > 0 && end < 9) for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = TAU * rnd(i, 227), D = 0.6f + 1.3f * rnd(i, 228) * ease(end / 5); scrap(m, cos(a) * D, Math.max(0.04f, 0.4f + 1.5f * rnd(i, 229) - 0.03f * end * end), sin(a) * D, (0.10f + 0.13f * rnd(i, 230)) * (1 - smooth((end - 4) / 5)), i + end * 0.3f, i + end * 0.4f); }
    }

    /** In your own eyes: you come up out of the ground, its torn edge sinks past you. */
    static void lip(MagicMesh m, float len, float G, float y) { for (int o = 0; o < 2; o++) { for (int i = 0; i <= 14; i++) { float a = TAU * i / 14, c = len + cos(a) * 0.7f, z = sin(a) * 0.7f, e = y + 0.35f * rnd(i % 14, 70) * (i % 2 == 0 ? 1 : 0.3f) + (o == 0 ? 0.035f : 0); m.node(c, G - 1, z, 0.5f, 0.5f, o == 0 ? PALE : INK); m.node(c, e, z, 0.5f, 0.5f, o == 0 ? PALE : INK); } m.net(SOFT, false, 2); } }
}
