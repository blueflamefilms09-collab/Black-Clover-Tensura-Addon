package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Sword Rain: a royal seal is written into the sky and his crown stands up out of it in lines of light. Twelve small seals open round it and a throne sword slides out of each, one by one; in three beats they shoot down,
 * then the crown itself comes down over them and bursts into a ring of lilies. The swords are the throne swords of {@link Props}; the baked file holds only the pose.
 */
final class SwordRain {
    private static final int HOT = 0xFFFFF0E4, PALE = 0xFFFFDFA6, GOLD = 0xFFFFB648, AMBER = 0xFFE07A22, VEIN = 0xFFFF1C26, BLOOD = 0xFFC80A18, WINE = 0xFF5E0A26, NIGHT = 0xFF14040C;
    private static final float TAU = 6.2832f, R = 12, CZ = 13, HIGH = 10, SEAT = 3.75f, LEAN = 0.36f, FALL = 60, HIT = 69, SUNK = 1.05f;
    /** Parts of the crown picture: lilies over the band (point to foot), and the band of swords and thorns. */
    private static final float TIP = 0.008f, FOOT = 0.622f, TOP = 0.67f, LOW = 0.99f;
    /** Where the seal is now: its middle and the sine and cosine of its lean. Render thread only, set at the start of a frame. */
    private static float gy, gs, gc;

    private SwordRain() {}

    static void draw(MagicMesh m, float t) {
        if (t >= 90) return;
        float fall = clamp((t - FALL) / (HIT - FALL)), lean = LEAN * (1 - smooth(fall * 1.3f));
        gy = mix(HIGH, 0.35f, fall * fall); gs = sin(lean); gc = cos(lean);
        court(m, t);
        call(m, t);
        if (t < HIT + 1) seal(m, t, fall);
        for (int k = 0; k < 12; k++) sword(m, t, k);
        if (t > HIT - 0.5f) burst(m, t);
    }

    /** A place over the seal: x and z in it, h up its axis. */
    private static float Y(float z, float h) { return gy - gs * z + gc * h; }
    private static float Z(float z, float h) { return CZ + gc * z + gs * h; }

    /** A band of the crown picture round the axis, from one ring to another; {@code pen} 0..1 writes it round the circle, both ways from the front. */
    private static void band(MagicMesh m, boolean light, int sides, int tiles, float turn, float r0, float h0, float v0, int c0, float r1, float h1, float v1, int c1, float bow, float pen) {
        int n = m.some(sides, 18);
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, a = TAU * f, c = cos(a), s = sin(a), on = clamp((pen * 1.15f - Math.abs(f * 2 - 1)) * 7);
            for (int k = 0; k <= 2; k++) {
                float g = k / 2f, r = mix(r0, r1, g) + (k == 1 ? bow : 0), h = mix(h0, h1, g);
                m.node(c * r, Y(s * r, h), Z(s * r, h), f * tiles + turn * tiles / TAU, mix(v0, v1, g), alpha(blend(c0, c1, g), on));
            }
        }
        m.net(CROWN, light, 3);
    }

    private static void ring(MagicMesh m, int tex, float r, float h, float half, float repeat, float scroll, int argb) {
        int n = m.some(36, 18);
        for (int q = 0; q <= n; q++) { float a = TAU * q / n, x = cos(a) * r, z = sin(a) * r; m.point(x, Y(z, h), Z(z, h), half, argb); }
        m.ribbon(tex, true, repeat, scroll);
    }

    /** The seal and the crown on it. It turns in three parts against each other. */
    private static void seal(MagicMesh m, float t, float fall) {
        float in = smooth((t - 1) / 9), pen0 = smooth((t - 1) / 8), pen1 = smooth((t - 4) / 9), pen2 = smooth((t - 8) / 11), stand = ease((t - 11) / 12), left = 1 - smooth((t - HIT + 1) / 2), beat = 0;
        for (int k = 0; k < 12; k++) beat += (1 - clamp(Math.abs(t - off(k)) / 3)) * 0.3f;
        beat = Math.min(1, beat + fall);
        float glow = in * left, breath = 1 + 0.04f * sin(t * 0.35f);
        m.sign(SOFT, false, 0, gy, CZ, 0, gc, gs, 7.6f * in, 0, alpha(NIGHT, 0.72f * glow));                                        // night behind it, so it can be read by day too
        m.sign(SOFT, true, 0, gy, CZ, 0, gc, gs, 6.4f * in, 0, alpha(BLOOD, (0.42f + 0.3f * beat) * glow));
        // the rose in the middle, the band of swords, the lilies lying outward
        band(m, true, 24, 6, t * 0.016f, 0.45f, 0, FOOT, alpha(PALE, 0.9f * glow), 2.45f, 0, TIP, alpha(VEIN, 0.85f * glow), 0, pen0);
        band(m, true, 36, 10, -t * 0.011f, 2.6f, 0.05f, LOW, alpha(AMBER, 0.8f * glow), 4.5f, 0.05f, TOP, alpha(GOLD, 0.72f * glow), 0, pen1);
        band(m, true, 48, 12, t * 0.007f, 4.55f, 0, FOOT, alpha(BLOOD, 0.8f * glow), 6.5f, -0.1f, TIP, alpha(VEIN, 0.8f * glow), 0, pen2);
        // the crown stands up from the outer ring: gold lines, a second sheet of light inside it, and its lit foot
        if (stand > 0) {
            float high = 3.1f * stand * breath;
            band(m, true, 48, 12, t * 0.007f, 4.62f, 0, FOOT, alpha(GOLD, (0.76f + 0.24f * beat) * glow * stand), 5.35f, high, TIP, alpha(GOLD, 0.85f * glow * stand), -0.28f, pen2);
            band(m, true, 36, 12, t * 0.007f + 0.2618f, 4.3f, 0.02f, FOOT, alpha(BLOOD, 0.7f * glow * stand), 4.7f, high * 0.66f, TIP, alpha(VEIN, 0.8f * glow * stand), -0.2f, pen2);
            for (int k = 0; k < 2; k++) m.ring(k * 1.9f * stand, 4.55f + 0.35f * k, alpha(BLOOD, k == 0 ? (0.4f + 0.2f * beat) * glow : 0));
            m.turned(SOFT, true, 0, gy, CZ, 0, gc, gs, 32, 0, 0, 0.5f, 0.5f, 0, EVEN);
        }
        ring(m, SOFT, 4.58f, 0, 0.5f, 0, 0.5f, alpha(BLOOD, 0.4f * glow * pen2));
        for (int i = 0; i < 12; i++) {                                        // the stones of the crown: a spark on every lily
            float a = TAU * (i + 0.5f) / 12 - t * 0.007f, x = cos(a), z = sin(a), h = 3.1f * stand * breath + 0.05f, tw = 0.75f + 0.25f * sin(t * 0.3f + i * 2.1f), s = 5.35f;
            m.sprite(SPARK, true, x * s, Y(z * s, h), Z(z * s, h), 0.42f * tw * stand, 0, alpha(i % 3 == 0 ? HOT : GOLD, glow * tw));
        }
        for (int s = -1; s <= 1; s += 2) {                                     // the two pens that write it
            float w = 1 - pen2; if (t < 8 || w <= 0) break;
            float a = 3.1416f + s * 3.1416f * pen2, x = cos(a) * 5.5f, z = sin(a) * 5.5f; m.sprite(SPARK, true, x, Y(z, 0), Z(z, 0), 0.9f, 0, alpha(HOT, 1)); m.light(x, Y(z, 0), Z(z, 0), 1.1f, VEIN, 0.8f);
        }
        float heart = glow * (0.8f + 0.2f * sin(t * 0.5f) + 0.6f * beat) * (1 - 0.65f * fall);
        m.light(0, Y(0, -0.1f), Z(0, -0.1f), 1.7f * heart, VEIN, Math.min(1, heart)); m.sprite(SPARK, true, 0, Y(0, -0.15f), Z(0, -0.15f), 1.5f * heart, 0.785f, alpha(PALE, glow));
        if (fall > 0) for (int i = 0; i < 24; i++) {                          // it drags its light behind it
            float a = TAU * i / 24, x = cos(a) * 5, z = sin(a) * 5, l = (HIGH - gy) * (0.35f + 0.4f * rnd(i, 5)) + 1.5f, y = Y(z, 0.6f), w = Z(z, 0.6f);
            m.streak(i % 2 == 0 ? RIBBON : SOFT, true, x, y + l, w, 0, -l, 0, i % 2 == 0 ? 0.14f : 0.4f, alpha(BLOOD, 0), alpha(i % 4 == 0 ? GOLD : VEIN, (i % 2 == 0 ? 0.9f : 0.5f) * smooth(fall * 4) * left));
        }
    }

    /** A thread of light goes up from his raised hand and writes the seal. */
    private static void call(MagicMesh m, float t) {
        if (t >= 22) return;
        for (int k = 0; k < 3; k++) {
            float head = smooth((t - 1 - k * 1.2f) / 7), tail = smooth((t - 8 - k * 2) / 9);
            if (head <= 0 || tail >= 1) continue;
            for (int q = 0; q <= 14; q++) {
                float f = mix(tail, head, q / 14f), a = k * 2.094f + f * 5 + t * 0.12f, w = 0.9f * sin(3.1416f * f);
                m.point(mix(0.42f, 0, f) + cos(a) * w, mix(2.05f, HIGH - 0.2f, f) + 2.2f * sin(3.1416f * f) * 0.5f, 0.3f + (CZ - 0.3f) * f * f * (1.6f - 0.6f * f) + sin(a) * w * 0.5f, (0.03f + 0.13f * f) * (k == 0 ? 1.3f : 0.9f), alpha(k == 0 ? PALE : k == 1 ? VEIN : BLOOD, sin(3.1416f * q / 14f) * 0.95f));
            }
            m.ribbon(RIBBON, true, 2, -t * 0.1f);
        }
        float on = span(t, 0, 3, 9, 16);
        m.light(0.42f, 2.1f, 0.25f, 0.8f * on, VEIN, on);
    }

    // ------------------------------------------------------------------ the swords
    /** The sword itself: it slides out of its seal as far as {@code out}, waits, draws back a little, shoots down along its line, stands in the ground, and burns away when the crown has landed. */
    private static void blade(MagicMesh m, float t, int k) {
        float born = 5 + 1.9f * k, off = off(k), u = clamp((t - 71 - k * 5 % 12 * 0.5f) / 10);
        if (t <= born || u >= 1) return;
        float ca = cos(angle(k)), sa = sin(angle(k)), x0 = ca * SEAT, y0 = HIGH - sin(LEAN) * sa * SEAT, z0 = CZ + cos(LEAN) * sa * SEAT, dx = ca * far(k) - x0, dy = -y0, dz = CZ + sa * far(k) - z0, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), f = clamp((t - off) / 9), long_ = k % 4 == 0 ? 5.2f : 4.6f;
        dx /= l; dy /= l; dz /= l; f *= f;
        float wait = long_ * (0.70f * ease((t - born) / 8) - 0.10f * ease((t - off + 5) / 4)), tip = mix(wait, l + SUNK, f), sx = -sa - dx * (-sa * dx + ca * dz), sy = -dy * (-sa * dx + ca * dz), sz = ca - dz * (-sa * dx + ca * dz), sl = (float) Math.sqrt(sx * sx + sy * sy + sz * sz);
        m.hold(CZ);
        Props.sword(m, t, k, x0 + dx * tip, y0 + dy * tip, z0 + dz * tip, -dx, -dy, -dz, sx / sl, sy / sl, sz / sl, long_, tip >= long_ ? 99 : tip, u);
        m.hold(-1);
    }

    /** When sword k leaves its seal; it lands nine ticks later. */
    private static float off(int k) { return 27 + (k % 3) * 9 + (k / 3) * 0.9f; }
    private static float angle(int k) { return 1.07f + k * 2.618f; }
    private static float far(int k) { return k % 2 == 1 ? 6.6f + (k * 5 % 12) * 0.24f : 1.5f + (k * 5 % 12) * 0.2f; }

    private static void sword(MagicMesh m, float t, int k) {
        blade(m, t, k);
        float born = 3.5f + 1.9f * k, off = off(k), a = angle(k), ca = cos(a), sa = sin(a), s0 = sin(LEAN), c0 = cos(LEAN);
        float x0 = ca * SEAT, y0 = HIGH - s0 * sa * SEAT, z0 = CZ + c0 * sa * SEAT, x1 = ca * far(k), z1 = CZ + sa * far(k), dx = x1 - x0, dy = -y0, dz = z1 - z0, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= l; dy /= l; dz /= l;
        float open = ease((t - born) / 6), shut = smooth((t - off - 5) / 6), seal = open * (1 - shut), f = clamp((t - off) / 9);
        if (seal > 0 && t < HIT) {                                               // its own small seal, across the way it will go
            float r = 0.95f * (0.5f + 0.5f * open) * (1 + 0.5f * shut), px = dz, pz = -dx, pl = (float) Math.sqrt(px * px + pz * pz), kick = 1 - clamp(Math.abs(t - off - 1) / 3);
            px /= pl; pz /= pl;
            float qx = dy * pz, qy = dz * px - dx * pz, qz = -dy * px;
            for (int o = 0; o < 2; o++) {
                int n = 12;
                for (int i = 0; i <= n; i++) {
                    float g = TAU * i / n, c = cos(g), d = sin(g), on = seal;
                    for (int e = 0; e < 2; e++) { float w = r * (o == 0 ? e == 0 ? 0.55f : 1 : e == 0 ? 1 : 1.55f), u = o == 0 ? 0 : -0.12f * e; m.node(x0 + (px * c + qx * d) * w + dx * u, y0 + qy * d * w + dy * u, z0 + (pz * c + qz * d) * w + dz * u, i * (o == 0 ? 4 : 6) / (float) n + t * (o == 0 ? 0.03f : -0.02f), o == 0 ? e == 0 ? LOW : TOP : e == 0 ? FOOT : TIP, alpha(o == 0 ? PALE : e == 0 ? GOLD : VEIN, on)); }
                }
                m.net(CROWN, true, 2);
            }
            m.light(x0 + dx * 0.1f, y0 + dy * 0.1f, z0 + dz * 0.1f, (0.8f + 1.3f * kick) * seal, k % 2 == 0 ? VEIN : AMBER, seal * (0.55f + 0.45f * kick));
        }
        if (t > off - 9 && t < off + 9.5f) {                                      // a small court of thorns shows where it will fall
            float in = ease((t - off + 9) / 6), out = clamp((t - off - 8.5f)), g0 = 0.85f * in, on = in * (1 - out);
            for (int i = 0; i <= 14; i++) { float g = TAU * i / 14, c = cos(g), d = sin(g); m.node(x1 + c * g0 * 0.45f, 0.06f, z1 + d * g0 * 0.45f, i * 5 / 14f - t * 0.04f, LOW, alpha(VEIN, on)); m.node(x1 + c * g0, 0.06f, z1 + d * g0, i * 5 / 14f - t * 0.04f, TOP, alpha(BLOOD, on)); }
            m.net(CROWN, true, 2);
            m.sign(SOFT, true, x1, 0.05f, z1, 0, 1, 0, 1.2f * in, 0, alpha(BLOOD, 0.5f * on));
        }
        float e = t - off;
        if (e > 0 && e < 20) {                                                    // the light it leaves behind
            float way = f * f, back = l * way - 2.2f, start = l * smooth((e - 7) / 11), left = 1 - smooth((e - 9) / 9);
            if (back > start) for (int o = 0; o < 3; o++) {
                for (int q = 0; q <= 8; q++) {
                    float g = q / 8f, d = mix(start, back + (o == 0 ? 0.8f : 0), g), curl = o == 2 ? 0.28f * (1 - 0.5f * g) : 0, w = d * 1.1f + t * 0.25f;
                    m.point(x0 + dx * d + cos(w) * curl, y0 + dy * d, z0 + dz * d + sin(w) * curl, (o == 0 ? 0.42f : o == 1 ? 0.13f : 0.07f) * (0.2f + 0.8f * g) * (0.6f + 0.4f * left), alpha(o == 0 ? blend(WINE, VEIN, g) : o == 1 ? blend(VEIN, HOT, g) : GOLD, left * (q == 0 ? 0 : 0.35f + 0.6f * g)));
                }
                m.ribbon(o == 0 ? FLAME : RIBBON, true, o == 0 ? 1.5f : 1, -t * 0.11f);
            }
        }
        float b = (e - 9) / 12;
        if (b <= 0 || b >= 1) return;                                             // the blow: a star, a ring of lilies on the ground, embers
        float left = 1 - b, pop = left * left * left;
        m.sprite(SPARK, true, x1, 0.9f, z1, 2.6f * pop, 0, alpha(HOT, left)); m.sprite(SOFT, true, x1, 0.6f, z1, 1.9f, 0, alpha(VEIN, 0.6f * left * left));
        m.sign(CRACK, true, x1, 0.055f, z1, 0, 1, 0, 1.7f * ease(b * 4), k, alpha(AMBER, 1 - smooth(b)));
        float r1 = 0.4f + 2.1f * ease(b);
        for (int i = 0; i <= 18; i++) { float g = TAU * i / 18, c = cos(g), d = sin(g); m.node(x1 + c * r1 * 0.55f, 0.08f, z1 + d * r1 * 0.55f, i / 3f, FOOT, alpha(GOLD, left)); m.node(x1 + c * r1, 0.08f + 0.9f * left * smooth(b * 5), z1 + d * r1, i / 3f, TIP, alpha(VEIN, left)); }
        m.net(CROWN, true, 2);
        for (int q = 0; q < 7; q++) { float w = q * 0.898f + k, r = 1.5f * ease(b) * (0.5f + 0.6f * rnd(q, k)), y = 0.1f + (5 + 4 * rnd(q, k + 9)) * b * left; m.streak(SPARK, true, x1 + cos(w) * r, y, z1 + sin(w) * r, cos(w) * 0.15f, 0.5f * (1 - 2 * b), sin(w) * 0.15f, 0.12f, alpha(BLOOD, left), alpha(q % 2 == 0 ? GOLD : HOT, left)); }
    }

    /** The court on the ground, as wide as the swords reach: one band of swords and thorns, written round once, brighter with every beat. */
    private static void court(MagicMesh m, float t) {
        float pen = smooth((t - 2) / 15), on = 1 - smooth((t - 76) / 11), beat = 0;
        for (int k = 0; k < 3; k++) { float e = t - 36 - 9 * k; if (e > -1) beat = Math.max(beat, 1 - clamp(e / 7)); }
        int n = m.some(64, 30);
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, a = TAU * f - 1.5708f, c = cos(a), s = sin(a), w = on * clamp((pen * 1.15f - Math.abs(f * 2 - 1)) * 7);
            m.node(c * (R - 1.15f), 0.05f, CZ + s * (R - 1.15f), f * 30 + t * 0.02f, LOW, alpha(blend(BLOOD, GOLD, 0.5f * beat), 0.95f * w)); m.node(c * R, 0.05f, CZ + s * R, f * 30 + t * 0.02f, TOP, alpha(blend(VEIN, PALE, beat), w));
        }
        m.net(CROWN, true, 2);
        float low = smooth((t - 6) / 14) * on;
        m.ring(0, R - 4.5f, alpha(BLOOD, 0)); m.ring(0, R - 0.4f, alpha(BLOOD, (0.3f + 0.25f * beat) * low)); m.ring(0, R + 0.5f, alpha(BLOOD, 0));
        m.turned(SOFT, true, 0, 0.04f, CZ, 0, 1, 0, 40, 0, 0, 0.5f, 0.5f, 0, EVEN);
        for (int i = 0, k = m.some(26, 10); i < k; i++) {                       // embers rise from it to the crown
            float f = frac(t * (0.012f + 0.012f * rnd(i, 1)) + rnd(i, 2)), a = rnd(i, 3) * TAU + f, r = 2 + 8.5f * rnd(i, 4), s = sin(3.1416f * f) * low * (1 - smooth((t - 60) / 8));
            m.sprite(SPARK, true, cos(a) * r * (1 - 0.35f * f), 0.2f + 8 * f, CZ + sin(a) * r * (1 - 0.35f * f), 0.13f + 0.13f * rnd(i, 5), 0, alpha(i % 3 == 0 ? GOLD : VEIN, s));
        }
    }

    /** The crown has landed: its lilies run outward to the edge as a wall of light, burn away, and sparks go up. */
    private static void burst(MagicMesh m, float t) {
        float e = clamp((t - HIT) / 19), left = 1 - e;
        if (e >= 1) return;
        float f = left * left * left;
        m.sprite(SPARK, true, 0, 0.3f + 2.7f * f, CZ, 3.6f * f, 0, alpha(GOLD, left)); m.sprite(SPARK, true, 0, 0.3f + 2.7f * f, CZ, 2.2f * f, 0.785f, alpha(PALE, left)); m.sign(SOFT, true, 0, 0.07f, CZ, 0, 1, 0, 8, 0, alpha(BLOOD, 0.8f * f));      // the star stands on the ground, it is not cut by it
        for (int k = 0; k < 2; k++) {
            float w = clamp((t - HIT - 2.5f * k) / 15), o = ease(w), r = mix(4.6f, k == 0 ? R - 0.3f : 8.6f, o), h = (k == 0 ? 3.1f : 2.3f) * (1 + 0.35f * sin(3.1416f * Math.min(1, w * 1.4f))) * (1 - 0.55f * w), on = smooth(w * 6 + (k == 0 ? 1 : 0)) * (1 - w * w);
            if (on <= 0) continue;
            int n = m.some(54, 26);
            for (int p = 0; p < 2 - k; p++) {
                for (int i = 0; i <= n; i++) { float a = TAU * i / n, c = cos(a), s = sin(a); for (int q = 0; q < 2; q++) m.node(c * (r + q * h * 0.35f), 0.05f + q * h * (p == 0 ? 1 : 0.8f), CZ + s * (r + q * h * 0.35f), p == 0 ? i * (k == 0 ? 18 : 12) / (float) n + 0.02f * t : i * 9f / n, p == 0 ? q == 0 ? FOOT : TIP : q * 0.6f - t * 0.06f, alpha(p == 0 ? q == 0 ? AMBER : GOLD : q == 0 ? VEIN : BLOOD, on * (p == 0 ? 0.85f : q == 0 ? 0.62f : 0))); }
                m.net(p == 0 ? CROWN : FLAME, true, 2);
            }
        }
        for (int k = 0; k < 2; k++) { float w = clamp((t - HIT - 3 * k) / 14); if (w <= 0 || w >= 1) continue; float r = (R + 0.5f - 3 * k) * ease(w); m.ring(0, r * 0.62f, alpha(BLOOD, 0)); m.ring(0, r * 0.94f, alpha(k == 0 ? VEIN : AMBER, 0.6f * (1 - w))); m.ring(0, r, alpha(BLOOD, 0)); m.turned(SOFT, true, 0, 0.06f, CZ, 0, 1, 0, 32, 0, 0, 0.5f, 0.5f, 0, EVEN); }
        m.sign(CRACK, true, 0, 0.06f, CZ, 0, 1, 0, 8 * ease(e * 3), 0.3f, alpha(AMBER, 1 - smooth(e * 1.15f)));
        for (int k = 0; k < 12; k++) {                                            // every sword goes up in embers from its point to its grip
            float u = (t - 71 - k * 5 % 12 * 0.5f) / 13;
            if (u <= 0 || u >= 1) continue;
            float a = angle(k), x1 = cos(a) * far(k), z1 = CZ + sin(a) * far(k), dx = cos(a) * SEAT - x1, dy = HIGH - sin(LEAN) * sin(a) * SEAT, dz = CZ + cos(LEAN) * sin(a) * SEAT - z1, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), glow = sin(3.1416f * Math.min(1, u * 1.2f));
            for (int o = 0; o < 2; o++) { for (int q = 0; q <= 4; q++) { float h = 1.15f * q, on = q == 4 ? 0 : glow; m.point(x1 + dx / l * h, dy / l * h, z1 + dz / l * h, o == 0 ? 0.7f : 0.2f, alpha(o == 0 ? AMBER : PALE, on * (o == 0 ? 0.55f : 0.5f))); } m.ribbon(SOFT, true, 0, 0.5f); }
            for (int i = 0, n = m.some(7, 3); i < n; i++) { float q = clamp(u * 1.5f - 0.5f * rnd(i, k)), h = 0.3f + 3.2f * rnd(i, k + 20) + 2.6f * q * q, w = i * 2.4f + 3 * q, d = 0.12f + 0.7f * q; m.sprite(SPARK, true, x1 + dx / l * h + cos(w) * d, dy / l * h, z1 + dz / l * h + sin(w) * d, 0.32f * sin(3.1416f * q), 0, alpha(i % 2 == 0 ? GOLD : HOT, sin(3.1416f * q))); }
        }
        for (int i = 0, n = m.some(44, 18); i < n; i++) {
            float a = i * 2.4f, r = 1 + 9 * (float) Math.sqrt(rnd(i, 41)), up = (3 + 6 * rnd(i, 42)) * ease(e * 1.1f), s = left * (0.6f + 0.4f * sin(t * 0.8f + i));
            m.streak(SPARK, true, cos(a) * r, 0.2f + up, CZ + sin(a) * r, 0, 0.9f * left + 0.1f, 0, 0.2f, alpha(BLOOD, 0.6f * s), alpha(i % 3 == 0 ? HOT : i % 3 == 1 ? GOLD : VEIN, s));
        }
    }
}
