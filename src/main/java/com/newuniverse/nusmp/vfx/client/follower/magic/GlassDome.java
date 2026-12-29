package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * A ball of glass that stands in the ground, for every dome of the followers' magic: its far wall from within, a thin near wall that is clear in the middle and bright toward its outline, two window lights, light that wanders in the glass,
 * and a band of runes that orbits it. All of it is curved surface, cut along the exact outline of the ball, so it is round from every side; from inside it is the whole sky.
 * It shuts from the top down ({@code low}) and opens from the top down ({@code top}); both are heights as angles from its middle, {@link #base} is the ground.
 * One for each move, made once: {@link #look} every frame, then {@link #wall}, your own clouds in it, {@link #ribbon} (far half), your own stars, {@link #hem}, {@link #glass}, {@link #ribbon} (near half). Render thread only, nothing is allocated per frame.
 * All faces with the same picture are drawn together, when the first of them comes. So every other magic picture that lies behind the band (clouds, flames) must come before the first {@link #ribbon}, or by day it covers the near runes.
 * Most faces: wall 264, hem 78, glass 405, ribbon 113 for both halves.
 */
final class GlassDome {
    private static final float TAU = 6.2832f, PI = 3.1416f, UP = PI / 2;
    /** Where the rings of the rim lie on the disc you see (1 = its outline), and how bright each is. */
    private static final float[][] RIM_AT = {{1f, 0.93f, 0.70f}, {1f, 0.975f, 0.90f, 0.70f}}, RIM = {{1f, 0.32f, 0f}, {1f, 0.55f, 0.20f, 0f}};

    /** The rows of a burning edge: over it, on it, and into the wall. */
    private static final float[] HEM = {-0.055f, 0.01f, 0.10f, 0.26f};

    /** The height of its middle over the ground, its radius, and the angle at which it goes into the ground. */
    final float mid, r, base;
    /** The colours of the far wall at the ground, its clouds and at the top (their alpha counts); of the glass, of its lights, and of the runes. */
    private final int foot, veil, crown, glass, shine, runes;
    /** How far open: see {@link #look}. */
    float low, top;
    /** The eye as if the ball were one of radius 1 round 0,0,0; its distance; and the place in hand ({@link #on}). */
    float ex, ey, ez, away;
    final float[] p = new float[3];
    private final float[] f = new float[10];
    /** The outline you see is cut into this many pieces, counted from its lowest point; the first one that stands over the ground. Wall, rim and line share these corners, so they are one and the same circle. */
    private int sides, first;

    GlassDome(float mid, float r, int foot, int veil, int crown, int glass, int shine, int runes) {
        this.mid = mid; this.r = r; this.base = (float) -Math.asin(mid / r);
        this.foot = foot; this.veil = veil; this.crown = crown; this.glass = glass; this.shine = shine; this.runes = runes;
    }

    /** Every frame first: it is there from {@code low} up to {@code top}. {@code shut} 0..1 brings it down from its highest point, {@code gone} 0..1 opens it again from there. */
    void look(MagicMesh m, float shut, float gone) {
        ex = m.eye(0) / r; ey = (m.eye(1) - mid) / r; ez = m.eye(2) / r;
        away = (float) Math.sqrt(ex * ex + ey * ey + ez * ez);
        low = mix(UP, base, shut); top = mix(UP, base, gone);
        m.facing(0, mid, 0, f);
        sides = m.some(44, 32) & ~3; first = 0;
        if (outside()) while (first < sides / 2 && edge(first) < base + 0.01f) first++;
    }
    /** The height, as an angle, of a corner of the outline; it grows from the lowest (0) to the highest (half of {@link #sides}). */
    private float edge(int k) { float c = 1 / away; return (float) Math.asin(bound(f[1] * c - f[7] * (float) Math.sqrt(1 - c * c) * cos(TAU * k / sides))); }

    boolean outside() { return away > 1; }
    boolean there() { return low < UP - 0.03f && top > base + 0.02f; }

    /** Takes the place at these angles in hand. */
    void on(float az, float el) { float c = cos(el); p[0] = cos(az) * c; p[1] = sin(el); p[2] = sin(az) * c; }
    float x(float k) { return p[0] * r * k; }
    float y(float k) { return Math.max(0.02f, mid + p[1] * r * k); }
    float z(float k) { return p[2] * r * k; }
    /** The height of the place in hand as an angle. */
    float el() { return (float) Math.asin(bound(p[1])); }
    /** 1 = you look at the inside of the wall there (the far wall), 0 = at its outside (the near wall). */
    float far() { return smooth((1 - p[0] * ex - p[1] * ey - p[2] * ez) / 0.12f); }
    /** The wall right before your eyes shows less of what burns and moves in it, or that would fill the picture. */
    private float near() { float x = p[0] - ex, y = p[1] - ey, z = p[2] - ez; return smooth(((float) Math.sqrt(x * x + y * y + z * z) * r - 1.5f) / 13); }
    /** From outside: 0 at the outline, 1 in the middle of the near wall, which has to stay clear. */
    private float front() { return smooth(1.6f * (p[0] * ex + p[1] * ey + p[2] * ez - 1) / (away - 1)); }
    /** How much of the wall is there at this height. */
    float there(float el, float soft) { return smooth((el - low) / soft + (low < base + 0.02f ? 1 : 0)) * smooth((top - el) / soft + (top > UP - 0.02f ? 1 : 0)); }

    /** The far wall, seen from within; from inside the whole ball. */
    void wall(MagicMesh m, float strength) {
        boolean out = outside();
        float a = out ? (float) Math.acos(1 / away) : 0, peak = out ? (float) Math.asin(bound(ey / away)) + a : UP;
        boolean over = peak > UP;                                              // you see over its highest point: everything above is near wall
        if (over) peak = PI - peak;
        int half = sides / 2, start = first == 0 ? 3 : 1, rows = out ? start + (half - first) / 2 : m.some(12, 7), more = out && !over ? 2 : 0, across = m.some(out ? 14 : 22, 12);
        for (int i = 0; i <= rows + more; i++) {
            float el = hold(i > rows ? mix(peak, UP, (i - rows) / (float) more) : !out ? mix(base, peak, i / (float) rows) : i >= start ? edge(half - 2 * (rows - i)) : mix(base, edge(half - 2 * (rows - start)), i / (float) start)), cut = out ? cut(el) : 0, here = strength * (el <= low ? 1 - smooth((low - base) * 8) : el >= top ? 1 - smooth((UP - top) * 8) : 1);      // its open edges melt away under the flames
            for (int k = 0; k <= across; k++) {
                float az = phi() + mix(cut, TAU - cut, k / (float) across), cloud = 0.5f + 0.5f * sin(az * 2 + 1.3f * sin(el * 3 + az) + 0.8f);
                on(az, el);
                m.node(x(1), y(1), z(1), 0.5f, 0.5f, alpha(blend(blend(foot, veil, cloud * 0.7f), crown, smooth((el - base) / 1.25f)), here));
            }
        }
        m.net(SOFT, false, across + 1);
    }

    /** The glass in front: the rim that grows toward the outline, the lights in the glass, and the two window lights. From inside only the lights in the glass, very faint. */
    void glass(MagicMesh m, float t, float strength) {
        boolean out = outside();
        float close = out ? smooth((away - 1) / 0.12f) : 0;
        lights(m, t, strength * (out ? 0.75f : 0.36f));
        if (!out) return;
        int from = Math.max(0, first - 1), to = sides - from;                  // the rest of it lies under the ground
        for (int o = 0; o < 2; o++) {                                          // its colour, then its light
            for (int i = 0; i < RIM[o].length; i++) for (int k = from; k <= to; k++) {
                float b = RIM[o][i], on = disc(RIM_AT[o][i], TAU * k / sides - UP) * strength;
                m.node(x(1), mid + p[1] * r, z(1), o == 0 ? 0.5f : 3f * k / sides + t * 0.004f, o == 0 ? 0.5f : i * 0.2f, alpha(o == 0 ? glass : blend(glass, shine, b), on * b * (o == 0 ? 0.72f : 0.62f)));
            }
            m.net(SOFT, o == 1, to - from + 1);
        }
        for (int way = -1; way < 2; way += 2) {                                // the line on it, up either side to the top, in pieces half as long: it hides the corners of the rest
            for (int k = from * 2; k <= sides; k++) { float w = way * PI * k / sides - UP, on = disc(1, w) * strength; m.point(x(1), mid + p[1] * r, z(1), 0.075f, alpha(shine, on * (0.62f + 0.28f * cos(2 * w - 4.6f)))); }
            m.ribbon(RIBBON, true, 2.5f, t * 0.01f);
        }
        window(m, 0.66f, 0.87f, 1.85f, 2.85f, 0.75f * close * strength);
        window(m, 0.80f, 0.93f, -1.02f, -0.50f, 0.50f * close * strength);
    }

    /** Light that wanders in the glass as it does on the bottom of a clear sea: thin threads, wider where they bend, that cross and part again. */
    private void lights(MagicMesh m, float t, float strength) {
        for (int i = 0, n = m.some(5, 3); i < n; i++) {
            boolean up = i % 3 == 2;                                           // two run round, one climbs
            float a = i * 2.4f + t * (0.010f + 0.004f * (i % 2)) * (i % 2 == 0 ? 1 : -1), h = up ? 0 : base + 0.5f + 0.24f * i;
            for (int q = 0; q <= 17; q++) {
                float g = q / 17f, wave = sin(g * 5 + i * 1.7f + t * 0.045f) + 0.4f * sin(g * 7 - i - t * 0.03f);
                if (up) on(a + 0.16f * wave, mix(base + 0.1f, 1.25f, g)); else on(a + 1.8f * g, h + 0.23f * wave);
                float see = strength * near() * there(el(), 0.2f) * sin(PI * g) * (outside() ? 0.45f + 0.55f * (1 - far()) - 0.85f * front() : 0.75f), wide = 0.5f + 0.5f * sin(g * 7 + i * 2 + t * 0.06f);
                m.point(x(0.995f), y(0.995f), z(0.995f), 0.09f + 0.20f * wide * wide, alpha(blend(shine, glass, wide), see * (0.9f - 0.55f * wide)));
            }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
    }

    /** A soft bright window mirrored in the glass, bent as the ball is. It keeps its place on the disc you see. */
    private void window(MagicMesh m, float in, float out, float from, float to, float strength) {
        if (strength <= 0) return;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 2; i++) for (int k = 0; k <= 7; k++) {
                float on = disc(mix(in, out, i / 2f), mix(from, to, k / 7f)) * strength * smooth((el() - base) / 0.3f);
                m.node(x(1), mid + p[1] * r, z(1), k / 7f, i / 2f, alpha(shine, on * (o == 0 ? 0.6f : 0.8f)));
            }
            m.net(SOFT, o == 1, 8);
        }
    }

    /** The burning edge of what is there: {@code upper} the one it opens with, else the one it shuts with. All the way round the ball. */
    void hem(MagicMesh m, float t, boolean upper, int hot, int warm, int cool, float strength) {
        float at = upper ? top : low, dir = upper ? -1 : 1;
        strength *= smooth((UP - at) / 0.12f) * smooth((at - base) / 0.14f);
        if (strength <= 0) return;
        int n = m.some(26, 18);
        for (int k = 0; k <= n; k++) for (int q = 0; q < 4; q++) {
            on(TAU * k / n, Math.max(base, Math.min(UP, at + dir * HEM[q])));
            m.node(x(0.995f), y(0.995f), z(0.995f), 8f * k / n, HEM[q] * 2.4f + t * 0.03f, alpha(q < 2 ? hot : q == 2 ? warm : cool, strength * near() * (0.45f + 0.55f * far()) * (q == 1 ? 0.9f : q == 2 ? 0.68f : 0)));
        }
        m.net(FLAME, true, 4);
    }

    /** One half of the band of runes that orbits it: the far one, behind the ball, or the near one. Its middle hangs {@code up} over the ball's; it leans by {@code lean}, turns by {@code spin}, is written round once by {@code pen} and burns away as {@code left} falls. */
    void ribbon(MagicMesh m, boolean front, float up, float wide, float half, float lean, float turn, float spin, float pen, float left) {
        if (pen <= 0 || left <= 0) return;
        float ca = cos(turn), sa = sin(turn), cl = cos(lean), sl = sin(lean), R = r * wide, h0 = mid + up;
        int n = m.some(56, 32), rep = Math.max(1, Math.round(TAU * R / (16 * half)));
        for (int o = front ? 0 : 1; o < 2; o++) {                              // a breath of dark under the near half, so it can be read by day
            for (int k = 0; k <= n; k++) {
                float w = TAU * k / n, c = cos(w), s = sin(w), there = clamp((pen * 1.1f - k / (float) n) * 10) * clamp(k * 9f / n + smooth((pen - 0.8f) * 5)) * left;
                float ox = c * ca - s * cl * sa, oy = s * sl, oz = c * sa + s * cl * ca, nx = sl * sa, ny = cl, nz = -sl * ca;      // outward, and across the band
                float side = (ox * ex + oy * ey + oz * ez) / away, mine = smooth((front ? side : -side) * 9 + 0.5f), l, hid = front ? 0.8f : 0.45f;
                float dx = (ox * wide - ex) * r, dy = (oy * wide - ey) * r + up, dz = (oz * wide - ez) * r;
                l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (!front && outside()) {                                      // dimmed where the night in the ball stands before it
                    float px = oy * ez - oz * ey, py = oz * ex - ox * ez, pz = ox * ey - oy * ex, by = (float) Math.sqrt(px * px + py * py + pz * pz) * wide * r / l;
                    hid = mix(0.85f, 0.26f, smooth((1.02f - by) / 0.06f));
                }
                if (front) {                                                    // right before your eyes it would hide the field, and in front of the caster, who stands in the middle, the caster
                    float cx = -ex * r, cy = 1.4f - mid - ey * r, cz = -ez * r, px = dy * cz - dz * cy, py = dz * cx - dx * cz, pz = dx * cy - dy * cx;
                    mine *= (0.12f + 0.88f * smooth((l - 6) / 15)) * (0.10f + 0.90f * smooth(((float) Math.sqrt(px * px + py * py + pz * pz) / l - 1.2f) / 2.4f));
                }
                float lit = hid * mine;                                        // dimmed by colour first: a low alpha would burn the fine lines of the runes to dots
                int ink = o == 0 ? alpha(foot, there * mine * 0.42f) : alpha(blend(foot | 0xFF000000, runes, lit), there * smooth(lit * 5) * (0.6f + 0.4f * lit));
                for (int q = 0; q < 2; q++) {
                    float h = q == 0 ? half : -half;
                    m.node(ox * R + nx * h, h0 + oy * R + ny * h, oz * R + nz * h, o == 0 ? 0.5f : rep * k / (float) n + spin, o == 0 ? 0.5f : q, ink);
                }
            }
            m.net(o == 0 ? SOFT : STAR_RUNES, o == 1, 2);
        }
        if (pen >= 1) return;                                                  // the star that writes it
        float w = TAU * pen, c = cos(w), s = sin(w), ox = c * ca - s * cl * sa, oy = s * sl, oz = c * sa + s * cl * ca;
        if (ox * ex + oy * ey + oz * ez >= 0 == front) m.sprite(SPARK, true, ox * R, h0 + oy * R, oz * R, half * 1.7f * smooth((1 - pen) * 8), 0, shine);
    }

    // ------------------------------------------------------------------ what the parts share
    /** Takes the place in hand that you see at this part of the disc (0 its middle, 1 its outline) in this direction of your view (0 right, a quarter turn = up). Gives how much of the wall is there; under the ground there is none. */
    private float disc(float part, float w) {
        float b = (float) Math.atan(part / Math.sqrt(Math.max(1e-4f, away * away - 1))), a = (float) Math.asin(Math.min(1, away * sin(b))) - b, c = cos(a), s = sin(a), u = cos(w) * s, v = sin(w) * s;
        for (int i = 0; i < 3; i++) p[i] = f[i] * c + f[3 + i] * u + f[6 + i] * v;
        float el = el();
        return el < base - 0.25f ? 0 : there(Math.max(base, el), 0.10f);
    }
    private float phi() { return (float) Math.atan2(ez, ex); }
    private float hold(float el) { return Math.max(low, Math.min(top, el)); }
    /** How far round to each side of you the near wall reaches at this height. */
    private float cut(float el) {
        float c = (float) Math.sqrt(ex * ex + ez * ez) * cos(el), d = 1 - sin(el) * ey;
        return d >= c ? 0 : d <= -c ? PI : (float) Math.acos(d / c);
    }
    private static float bound(float x) { return Math.max(-1, Math.min(1, x)); }
}
