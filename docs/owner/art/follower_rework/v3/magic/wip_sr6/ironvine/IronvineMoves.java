package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The magic of the Ironvine Duelist: iron that grows. What is iron is really built (Blender: {@link IronvineModels}, vines: {@link #vine}) and stands in pale, flowing light; what comes out of the forge glows at its edges and cools.
 * Nothing is allocated while drawing, nothing is kept from one cast to the next. Render thread only.
 */
final class IronvineMoves {
    private static final int WHITE = 0xFFF4FFFA, PALE = 0xFFCFEFE2, MINT = 0xFF8FD8C0, TEAL = 0xFF3FA08C, DEEP = 0xFF1E5F58, STEEL = 0xFFB9C9DC, EMBER = 0xFFFF7A2A, GLOWING = 0xFFFFC27A, RED = 0xFFFF4E1C;
    private static final float TAU = 6.2832f;

    private IronvineMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("ironvine_riposte", "ironvine_basket_guard", "ironvine_trellis_step", "ironvine_garden_shears", "ironvine_creeping_runner", "ironvine_wreath_of_blades", "ironvine_iron_bloom");

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "ironvine_riposte" -> riposte(m, t);
            case "ironvine_basket_guard" -> basket(m, t);
            case "ironvine_trellis_step" -> trellis(m, t);
            case "ironvine_garden_shears" -> shears(m, t);
            case "ironvine_creeping_runner" -> runner(m, t);
            case "ironvine_wreath_of_blades" -> wreath(m, t);
            case "ironvine_iron_bloom" -> ironBloom(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ iron
    private static final float[] vx = new float[40], vy = new float[40], vz = new float[40], vr = new float[40];
    private static int links;

    /** The next point of an iron vine and how thick it is there. */
    private static void link(float x, float y, float z, float r) { if (links < vx.length) { vx[links] = x; vy[links] = y; vz[links] = z; vr[links++] = r; } }

    /** A round iron vine through the points of {@link #link}, painted with the bark of the sheet; {@code heat} 0..1 = how red-hot, {@code on} 0..1 = how much is left. */
    private static void vine(MagicMesh m, int sides, float heat, float on) {
        int n = links;
        links = 0;
        if (n < 2 || on <= 0) return;
        float ax = 0, ay = 0, az = 0, run = 0;
        for (int i = 0; i < n; i++) {
            int p = Math.max(0, i - 1), q = Math.min(n - 1, i + 1);
            float dx = vx[q] - vx[p], dy = vy[q] - vy[p], dz = vz[q] - vz[p], l = 1 / Math.max(1e-5f, len(dx, dy, dz));
            dx *= l; dy *= l; dz *= l;
            if (i == 0) { if (Math.abs(dy) < 0.9f) { ax = -dz; ay = 0; az = dx; } else { ax = 1; ay = 0; az = 0; } }
            float k = ax * dx + ay * dy + az * dz;
            ax -= dx * k; ay -= dy * k; az -= dz * k;
            l = 1 / Math.max(1e-5f, len(ax, ay, az)); ax *= l; ay *= l; az *= l;
            float bx = dy * az - dz * ay, by = dz * ax - dx * az, bz = dx * ay - dy * ax;
            if (i > 0) run += len(vx[i] - vx[i - 1], vy[i] - vy[i - 1], vz[i] - vz[i - 1]);
            float v = 0.375f - 0.2422f * tri(run * 1.6f);                    // up and down the bark, so it never leaves its place on the sheet
            for (int s = 0; s <= sides; s++) {
                float g = TAU * s / sides, c = cos(g), d = sin(g), nx = ax * c + bx * d, ny = ay * c + by * d, nz = az * c + bz * d, lit = 0.80f + 0.20f * ny + 0.19f * (nx * 0.55f - nz * 0.83f);
                int col = blend(0xFFFFFFFF, 0xFFFF7030, heat);
                m.node(vx[i] + nx * vr[i], vy[i] + ny * vr[i], vz[i] + nz * vr[i], 0.004f + 0.242f * s / sides, 0.125f + v, shade(col, mix(lit, 1.15f, heat), 0.98f * on));
            }
        }
        m.net(KIT_IRONVINE, false, sides + 1);
    }
    private static float tri(float x) { x = frac(x * 0.5f) * 2; return x < 1 ? x : 2 - x; }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static int shade(int c, float k, float on) { return (int) (255 * clamp(on)) << 24 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }

    /** A model that leans out of an axis: {@code n} the axis, {@code o} the way out at right angles to it, {@code tilt} how far it leans (0 = along the axis). Its front looks outward. */
    private static void lean(MagicMesh m, Props.Model d, float x, float y, float z, float nx, float ny, float nz, float ox, float oy, float oz, float tilt, float scale, float shine, float turned, int light, float gone) {
        float c = cos(tilt), s = sin(tilt);
        Props.thing(m, KIT_IRONVINE, d, x, y, z, nx * c + ox * s, ny * c + oy * s, nz * c + oz * s, ny * oz - nz * oy, nz * ox - nx * oz, nx * oy - ny * ox, scale, -9, 99, shine, turned, light, gone);
    }

    // ------------------------------------------------------------------ Iron Bloom
    /** Where the rose stands, and the way it looks: up and a little back to the one who made it. */
    private static final float BX = 0, BY = 1.72f, BZ = 8.05f, NY = 0.90f, NZ = -0.436f;
    /** Its five rings of petals from the heart outward: how many, how far each opens, how large, how far from the middle. */
    private static final int[] PETALS = {3, 4, 5, 5, 6};
    private static final float[] OPEN = {0.10f, 0.34f, 0.64f, 0.93f, 1.20f}, SIZE = {1.20f, 1.32f, 1.50f, 1.55f, 1.78f}, FROM = {0.10f, 0.15f, 0.20f, 0.24f, 0.27f};

    /** The thrust sends a bud of iron along a line of light; on the spot it opens petal by petal, red-hot at the rims, bursts its heat out as petals of light, cools to steel and comes apart; one leaf stays in the air a little longer. */
    private static void ironBloom(MagicMesh m, float t) {
        if (t >= 70) return;
        thrustLine(m, t);
        m.hold(8);
        float gone = smooth((t - 47) / 12);
        m.sigil(SIGN_IRONVINE, BX, 0.06f, 8, 0, 1, 0, 3.7f, 0.012f * t, 0.05f, clamp((t - 0.5f) / 11), gone, alpha(MINT, 0.95f), alpha(blend(PALE, GLOWING, 0.75f * span(t, 10, 20, 26, 40)), 0.95f));
        if (t > 9) { stem(m, t); rose(m, t); }
        if (t > 21) heat(m, t);
        if (t > 45) lastLeaf(m, t);
        m.hold(-1);
    }

    /** Threads of light gather at the point of the sword, a small sigil hangs before it; the lunge drives through it and the line runs to the spot with a vine of light round it. */
    private static void thrustLine(MagicMesh m, float t) {
        float x = -0.20f, y = 1.28f;
        m.sigil(SIGN_IRONVINE, x, y, 2.15f, 0.05f, 0, 1, 0.72f, -0.05f * t, 0.05f, clamp((t - 0.5f) / 5.5f), clamp((t - 8.5f) / 6), alpha(MINT, 0.9f), alpha(PALE, 0.9f));
        for (int i = 0; i < 7; i++) {
            float e = (t - 0.5f - i * 0.7f) / 5;
            if (e <= 0 || e >= 1) continue;
            for (int q = 0; q <= 6; q++) { float g = clamp(e * 1.25f - q * 0.05f), r = 1.7f * (1 - g) * (1 - g), a = i * 2.4f + 3.6f * g; m.point(x + cos(a) * r, y + sin(a) * r, 2.3f - 1.3f * (1 - g) * rnd(i, 1), 0.075f * (1 - q / 6f), alpha(i % 2 == 0 ? MINT : PALE, sin(3.14f * e) * (1 - q / 8f))); }
            m.ribbon(RIBBON, true, 0.7f, -t * 0.05f);
        }
        float e = t - 8.2f, left = (1 - smooth((t - 13) / 8)) * mix(0.45f, 1, beside(m, -0.12f, 1.4f));
        if (e <= 0 || left <= 0) return;
        float head = clamp(e / 2.6f), sx = -0.24f, sy = 1.24f;
        for (int k = 0; k < 2; k++) {
            for (int q = 0; q <= 10; q++) { float f = q / 10f * head; m.point(mix(sx, BX, f), mix(sy, BY + 0.2f, f), mix(1, BZ, f), (k == 0 ? 0.30f : 0.07f) * (0.35f + 0.65f * sin(3.1f * q / 10f + 0.05f)), alpha(k == 0 ? TEAL : WHITE, left * (k == 0 ? 0.7f : 1))); }
            m.ribbon(k == 0 ? FLAME : RIBBON, true, k == 0 ? 3 : 2, -t * 0.15f);
        }
        for (int s = 0; s < 2; s++) {                                          // two tendrils wind along it and open behind its head
            for (int q = 0, n = m.some(34, 16); q <= n; q++) { float f = q / (float) n * head, old = clamp((e - f * 2.6f) / 9), a = f * 10 + s * 3.14f - t * 0.12f, r = 0.10f + 0.26f * ease(old); m.point(mix(sx, BX, f) + cos(a) * r, mix(sy, BY + 0.2f, f) + sin(a) * r, mix(1, BZ, f), 0.06f, alpha(s == 0 ? MINT : STEEL, left * (1 - 0.4f * old))); }
            m.ribbon(RIBBON, true, 5, 0);
        }
        float hx = mix(sx, BX, head), hy = mix(sy, BY + 0.2f, head), hz = mix(1, BZ, head), on = 1 - smooth((t - 11) / 3);
        m.sprite(SPARK, true, hx, hy, hz, 1.1f * on, 0, alpha(PALE, on)); m.light(hx, hy, hz, 0.9f, MINT, 0.7f * on);
    }

    /** The jolt that goes through the iron when the heat leaves it. */
    private static float burst(float t) { return span(t, 21.2f, 22.2f, 22.6f, 30); }
    private static float loose(float t, int k, int i) { return clamp((t - 44 - (4 - k) * 1.5f - 1.6f * rnd(i, k + 3)) / 9); }

    private static void rose(MagicMesh m, float t) {
        float born = ease((t - 10) / 4.5f), warm = smooth((t - 9.5f) / 2) * (1 - smooth((t - 25) / 15)), hum = 1 + 0.02f * sin(t * 1.7f) * warm + 0.05f * burst(t);
        if (born <= 0) return;
        for (int k = 0; k < 5; k++) {
            float o = clamp((t - 13.2f - (4 - k) * 0.9f) / 8.5f), open = o >= 1 ? 1 : mix(smooth(o), ease(o), 0.4f) + 0.07f * sin(3.1416f * o) * o, tilt = mix(-0.02f - 0.055f * k, OPEN[k], open), size = SIZE[k] * (0.32f + 0.68f * born) * mix(0.80f - 0.02f * k, 1, open) * hum, from = FROM[k] * (0.35f + 0.65f * born) * mix(0.75f, 1, open);
            Props.Model d = k == 0 ? IronvineModels.PETAL_HEART : k < 3 ? IronvineModels.PETAL_INNER : IronvineModels.PETAL_OUTER;
            for (int i = 0; i < PETALS[k]; i++) {
                float u = loose(t, k, i);
                if (u >= 1) continue;
                float a = TAU * (i + 0.5f * (k % 2)) / PETALS[k] + k * 0.4f + 0.5f * (1 - open) * (k % 2 == 0 ? 1 : -1), ox = cos(a), q = sin(a), oy = -NZ * q, oz = NY * q, off = from + 0.40f * ease(u), up = 0.05f * k * -1 + 0.25f * u;      // o lies across the way it looks
                lean(m, d, BX + ox * off, BY + NY * up + oy * off, BZ + NZ * up + oz * off, 0, NY, NZ, ox, oy, oz, tilt + 0.16f * u + 0.05f * k * burst(t), size * (1 - 0.12f * u), 0.74f * warm * clamp(1 - u * 2), Math.max(0.62f * warm * (1 - 0.10f * k), clamp(u * 1.6f)), u > 0 ? PALE : RED, u * u);
            }
        }
        float in = warm * smooth((t - 14) / 6);
        m.light(BX, BY + NY * 0.75f, BZ + NZ * 0.75f, 1.5f, EMBER, 0.75f * in);
        for (int i = 0, n = m.some(16, 7); i < n; i++) {                         // sparks of the forge rise out of it while it is hot
            float e = frac(t / 13 + rnd(i, 1)), a = i * 2.4f + e, r = 0.3f + 1.2f * rnd(i, 2) + 0.4f * e;
            m.sprite(SPARK, true, BX + cos(a) * r, BY + 0.5f + 2.3f * e, BZ + sin(a) * r, 0.16f * sin(3.1416f * e), 0, alpha(i % 3 == 0 ? GLOWING : EMBER, warm * clamp((t - 13) / 4)));
        }
    }

    /** The iron stem with its thorns, the five leaves under the flower, two that lie on the ground. */
    private static void stem(MagicMesh m, float t) {
        float up = ease((t - 9) / 4.5f), end = smooth((t - 53) / 8), hot = 0.7f * smooth(up) * (1 - smooth((t - 16) / 12));
        if (end >= 1) return;
        for (int q = 0; q <= 9; q++) { float f = q / 9f * up; link(stemX(f), stemY(f) - 0.05f, stemZ(f), (0.135f - 0.045f * f) * (q == 9 && up < 1 ? 0.3f : 1) * (1 - 0.7f * end)); }
        vine(m, 6, hot, 1 - end * end);
        for (int s = 0; s < 2; s++) {                                           // two thinner shoots climb round it
            for (int q = 0; q <= 14; q++) { float f = q / 14f * clamp(up * 1.1f - 0.1f) * 0.93f, a = f * 9 + s * 3.14f, r = 0.17f + 0.28f * (1 - f) * (1 - f); link(stemX(f) + cos(a) * r, stemY(f) - 0.04f, stemZ(f) + sin(a) * r, 0.045f * (1 - 0.5f * f) * (1 - 0.7f * end)); }
            vine(m, 4, hot, 1 - end * end);
        }
        for (int i = 0; i < 5; i++) {
            float a = TAU * (i + 0.5f) / 5, ox = cos(a), q = sin(a), o = ease((t - 12 - 0.3f * i) / 7);
            if (t > 11) lean(m, IronvineModels.LEAF, BX + ox * 0.10f, BY - NZ * q * 0.10f - 0.10f, BZ + NY * q * 0.10f + 0.04f, 0, NY, NZ, ox, -NZ * q, NY * q, mix(0.1f, 1.95f, o), 0.95f * mix(0.4f, 1, o), 0, Math.max(hot * 0.5f, end), end > 0 ? PALE : RED, end * end);
        }
        for (int i = 0; i < 4; i++) {
            float a = 0.6f + i * 1.7f, o = ease((t - 11 - i) / 6), ox = cos(a), oz = sin(a);
            if (o > 0) lean(m, IronvineModels.LEAF, stemX(0) + ox * 0.15f, 0.04f, stemZ(0) + oz * 0.15f, 0, 1, 0, ox, 0, oz, mix(0.2f, 1.12f + 0.12f * (i % 2), o), (1.05f + 0.25f * (i % 2)) * o, 0, end, PALE, end * end);
        }
    }
    private static float stemX(float f) { return BX + 0.34f * sin(3.1416f * f) * (1 - f) + 0.10f * (1 - f); }
    private static float stemY(float f) { return BY * (1 - (1 - f) * (1 - f) * 0.35f - (1 - f) * 0.65f); }
    private static float stemZ(float f) { return BZ + 0.85f * (1 - f) * (1 - f) + 0.10f * sin(3.1416f * f); }

    /** Full bloom: the heat leaves the iron as a ring of petals of light that open wide, turn over and burn away; a wave on the ground shows how far it cuts. */
    private static void heat(MagicMesh m, float t) {
        float e = (t - 21) / 17;
        if (e <= 0 || e >= 1) return;
        float f = (1 - e) * (1 - e), cy = BY + 0.55f, cz = BZ - 0.25f;
        m.halo(BX, cy + 0.4f, cz, 0.8f, 3.4f, alpha(EMBER, 0.55f * f * f)); m.light(BX, cy + 0.35f, cz, 0.9f, GLOWING, 0.8f * f * f);
        m.wave(BX, 0.10f, 8, 0, 1, 0, 4.3f, clamp(e * 1.25f), EMBER); m.wave(BX, 0.14f, 8, 0, 1, 0, 3.6f, clamp(e * 1.25f - 0.12f), MINT);
        float fast = clamp(e * 2.4f), thin = (1 - fast) * (1 - fast);
        for (int i = 0, n = m.some(16, 9); i < n && thin > 0; i++) {              // needles of light, all ways at once
            float a = TAU * i / n + 0.3f * rnd(i, 9), up = 0.10f + 1.05f * rnd(i, 10), c = cos(up), ox = cos(a) * c, oy = sin(up), oz = sin(a) * c, r = 0.9f + 3.4f * ease(fast), l = 2.4f * (1 - 0.6f * fast);
for (int q = 0; q <= 3; q++) { float g = q / 3f, b = r - l * (1 - g); m.point(BX + ox * b, cy + oy * b, cz + oz * b, q == 1 ? 0.03f : q == 2 ? 0.055f : 0.002f, alpha(blend(EMBER, i % 3 == 0 ? WHITE : GLOWING, g), thin * g)); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
        float grown = ease(e * 2.8f), out = 1 - smooth((e - 0.25f) / 0.75f);
        for (int ring = 0; ring < 2; ring++) for (int i = 0; i < 7; i++) {         // a second rose, of light alone, opens out of the iron one: seven wide petals low, seven steep ones over them; it grows past it and thins out
            float a = TAU * (i + 0.5f * ring) / 7 + 0.25f * e * (ring == 0 ? 1 : -1), ox = cos(a), oz = sin(a), up = (ring == 0 ? 0.75f : 1.20f) - 0.45f * grown, l = (ring == 0 ? 2.3f : 2.0f) * (0.35f + 0.65f * grown), r0 = (ring == 0 ? 0.45f : 0.20f) + (ring == 0 ? 1.7f : 1.1f) * grown * grown, y0 = cy - 0.15f + 0.9f * grown * grown, w = (ring == 0 ? 0.62f : 0.50f) * (0.4f + 0.6f * grown);
            for (int k = 0; k < 2; k++) {
                float x = r0, y = y0;
                for (int q = 0; q <= 6; q++) {
                    float g = q / 6f, bend = up - (ring == 0 ? 1.0f : 0.45f) * g * g, fat = (float) Math.pow(Math.max(0, sin(3.1416f * (0.03f + 0.967f * (float) Math.pow(g, 1.25)))), 0.7);
                    m.point(BX + ox * x, y, cz + oz * x, w * (k == 0 ? 1 : 0.9f) * fat + 0.004f, alpha(k == 0 ? blend(RED, GLOWING, g * g) : EMBER, out * (k == 0 ? 0.45f + 0.5f * g : 0.75f)));
                    x += cos(bend) * l / 6; y += sin(bend) * l / 6;
                }
                m.blade(k == 0 ? RIBBON : SOFT, k == 0, k == 0 ? 0.6f : 0, k == 0 ? 0.1f * i : 0.5f, -oz, 0, ox);
            }
        }
    }

    /** What is left when the rose is gone: every petal leaves a breath of light, and one leaf of iron sways down. */
    private static void lastLeaf(MagicMesh m, float t) {
        for (int k = 1; k < 5; k++) for (int i = 0; i < PETALS[k]; i++) {
            float u = loose(t, k, i);
            if (u <= 0.15f || u >= 1) continue;
            float a = TAU * (i + 0.5f * (k % 2)) / PETALS[k] + k * 0.4f, r = FROM[k] + 0.6f + 1.9f * ease(u), on = sin(3.1416f * u);
            for (int q = 0; q <= 6; q++) { float g = q / 6f, b = a + 0.9f * g, s = r - 0.35f * g; m.point(BX + cos(b) * s, BY + 0.4f + 0.7f * u + 0.5f * g * g - NZ * sin(b) * s * 0.4f, BZ + sin(b) * s, 0.055f * (1 - g) * clamp(g * 5 + 0.05f), alpha(k % 2 == 0 ? MINT : PALE, on * (1 - g) * 0.8f)); }
            m.ribbon(RIBBON, true, 0.8f, t * 0.05f);
        }
        float e = clamp((t - 47) / 17), on = smooth((t - 45) / 3), end = smooth((t - 64) / 5.5f), s = sin(e * 11), x = 0.35f + 0.55f * s * (1 - e * 0.5f), y = 0.07f + 3.1f * (1 - e) * (1 + 0.06f * cos(e * 22)), z = 7.5f + 0.3f * cos(e * 7), roll = 0.75f * cos(e * 11) * (1 - e * e);
        if (end >= 1) return;
        float cr = cos(roll), sr = sin(roll), h = 1.05f * on;
        Props.thing(m, KIT_IRONVINE, IronvineModels.LEAF, x - 0.5f * cr, y - 0.5f * sr, z, cr, sr, 0, 0, 0, 1, h, -9, 99, 0, end, PALE, end * end);
        m.sprite(SOFT, true, x, y, z, 0.55f, 0, alpha(MINT, 0.35f * on * (1 - end)));
    }

    // ------------------------------------------------------------------ Thorn Riposte
    /** Where the three points are when they are out (x, y), how the thrusts climb over the lane, and when they land. */
    private static final float[] TX = {-0.11f, -0.12f, -0.11f}, TY = {1.66f, 0.88f, 1.25f}, RISE = {0.075f, -0.05f, 0.012f}, HIT = {5, 9, 13};

    /** Three thrusts through one small sigil: high, low, middle. Each is a needle of light with a tendril wound round it, thorns that spring out of the tendril, and a star where it ends. */
    private static void riposte(MagicMesh m, float t) {
        if (t >= 24) return;
        m.sigil(SIGN_IRONVINE, -0.12f, 1.27f, 2.75f, 0, 0, 1, 0.78f + 0.05f * span(t, 4, 5, 5, 7) + 0.05f * span(t, 8, 9, 9, 11) + 0.09f * span(t, 12, 13, 13, 15), 0.07f * t, 0.06f, clamp(t / 4.2f), clamp((t - 14) / 7), alpha(MINT, 0.9f), alpha(PALE, 0.9f));
        for (int i = 0; i < 3; i++) {
            float e = t - HIT[i] + 1.3f, life = i == 2 ? 10 : 6.5f;
            if (e <= 0 || e >= life) continue;
            float u = e / life, left = 1 - u * u, dim = beside(m, TX[i], TY[i]), head = clamp(e / 1.5f), end = i == 2 ? 7.0f : 6.3f, z0 = mix(1.1f, 3.6f, smooth((u - 0.25f) / 0.75f)), z1 = mix(1.6f, end, ease(head)), big = i == 2 ? 1.25f : 1;
            for (int k = 0; k < 3; k++) {                                         // the needle: thick a third of the way, a hair at both ends
                for (int q = 0; q <= 8; q++) { float f = q / 8f, z = mix(z0, z1, f), r = (float) Math.pow(Math.max(0, sin(3.1416f * (0.04f + 0.96f * (float) Math.pow(f, 0.7)))), 0.8) * (k == 0 ? 0.24f : k == 1 ? 0.07f : 0.03f) * big * (0.35f + 0.65f * left); m.point(tx(i, z), ty(i, z), z, r + 0.006f, alpha(k == 0 ? TEAL : k == 1 ? STEEL : WHITE, left * dim * (k == 0 ? 0.65f : 1))); }
                m.ribbon(k == 0 ? FLAME : k == 1 ? RIBBON : SOFT, true, k == 0 ? 2.5f : k == 1 ? 1.5f : 0, k == 2 ? 0.5f : -t * 0.22f);
            }
            int n = m.some(40, 18);
            for (int s = 0; s < 2; s++) {                                         // the tendril; it opens as it dies
                for (int q = 0; q <= n; q++) { float f = q / (float) n, z = mix(1.5f, z1, f), a = z * 3.3f * (i == 1 ? -1 : 1) + 3.14f * s, r = big * (0.10f + 0.05f * sin(3.14f * f) + 0.24f * ease(u) * f); m.point(tx(i, z) + cos(a) * r, ty(i, z) + sin(a) * r, z, s == 0 ? 0.034f : 0.022f, alpha(s == 0 ? MINT : STEEL, left * Math.min(1, dim * 1.8f) * clamp((1 - f) * 8 + 0.3f))); }
                m.ribbon(RIBBON, true, 5, 0);
            }
            for (int q = 0; q < 9; q++) {                                         // thorns, one after another behind the head
                float z = 2.0f + 0.5f * q, o = clamp((e - 0.9f - 0.13f * q) / 1.4f), a = z * 3.3f * (i == 1 ? -1 : 1), r = big * 0.14f, l = 0.30f * o * (1 - smooth((u - 0.55f) / 0.45f));
                if (l <= 0.01f || z > z1) continue;
                float cx = cos(a), cy = sin(a), gx = tx(i, z) + cx * (r + 0.24f * ease(u) * q / 9f), gy = ty(i, z) + cy * (r + 0.24f * ease(u) * q / 9f);
                Props.thing(m, KIT_IRONVINE, IronvineModels.THORN, gx, gy, z, cx * 0.8f, cy * 0.8f, 0.6f, -cx * 0.6f, -cy * 0.6f, 0.8f, l * 3.6f, -9, 99, 0, 0.45f + 0.5f * u, PALE, 0);
            }
            float x = tx(i, end), y = ty(i, end), star = mix(0.5f, 1, dim) * clamp((e - 1.1f) / 0.6f) * (1 - smooth((e - 1.6f) / (life - 2.5f)));
            if (star > 0) {
                float go = clamp((e - 1.2f) / (life - 1.8f));
                m.halo(x, y, end, 0.4f, 1.0f * big, alpha(TEAL, 0.55f * star));
                m.sprite(SPARK, true, x, y, end, 0.95f * big * star, 0.3f * i, alpha(WHITE, star)); m.sprite(SPARK, true, x, y, end, 0.6f * big * star, 0.785f + 0.3f * i, alpha(MINT, star));
                hoop(m, x, y, end, (0.15f + 0.75f * ease(go)) * big, 0.045f * clamp(go * 5) * (1 - go), alpha(MINT, 1 - go));
                for (int q = 0; q < 6; q++) { float a = q * 1.047f + i, c = cos(a), s = sin(a), r = (0.2f + 0.8f * ease(go)) * big; m.streak(SPARK, true, x + c * r, y + s * r - 0.4f * go * go, end - 0.2f * go, c * 0.3f, s * 0.3f, -0.1f, 0.10f, alpha(TEAL, 0), alpha(PALE, 1 - go)); }
            }
        }
    }
    /** How much of a line of light along the lane to draw: whoever looks along it (its own caster) sees all of it on one spot, so less there. */
    private static float beside(MagicMesh m, float x, float y) { float a = m.eye(0) - x, b = m.eye(1) - y; return mix(0.22f, 1, smooth((float) Math.sqrt(a * a + b * b) / Math.max(1, 5 - m.eye(2)) / 0.7f)); }
    private static float tx(int i, float z) { return TX[i] + 0.045f * (z - 2.5f); }
    private static float ty(int i, float z) { return TY[i] + RISE[i] * (z - 2.5f); }

    /** A thin ring standing across the lane. */
    private static void hoop(MagicMesh m, float x, float y, float z, float r, float half, int argb) {
        for (int q = 0, n = m.some(20, 12); q <= n; q++) { float a = TAU * q / n; m.point(x + cos(a) * r, y + sin(a) * r, z, half, argb); }
        m.ribbon(RIBBON, true, 3, 0);
    }

    // ------------------------------------------------------------------ Basket Guard
    private static final int CANES = 5;
    /** They cross at every multiple of this height; leaves sit on the first, third and fourth of them. */
    private static final float CROSS = 0.15f;
    private static final int[] ROW = {1, 3, 4};
    /** The outline of the basket: how wide it is at the height f (0 the ground, 1 the knot over the head). */
    private static float wide(float f, float open) { return 0.98f + 0.62f * sin(3.1416f * Math.min(1, f * 0.93f + 0.06f)) - 0.86f * smooth((f - 0.62f) / 0.38f) + open * (0.25f + 1.75f * f * f); }
    private static float tall(float f, float open) { return 2.78f * f * (1 - 0.30f * open * f); }

    /** Vines of iron come out of the ground in a circle, half of them winding one way and half the other, and weave the ring guard of the sword round the one who holds it. Where they cross a leaf of steel opens. At the end it springs open like a flower and sinks. */
    private static void basket(MagicMesh m, float t) {
        if (t >= 44) return;
        float open = ease((t - 34) / 7), spring = open + 0.10f * sin(3.1416f * clamp((t - 34) / 7)) * (t > 34 ? 1 : 0), end = smooth((t - 36.5f) / 7), tight = 1 - 0.035f * span(t, 11, 12, 12.5f, 16);
        m.sigil(SIGN_IRONVINE, 0, 0.05f, 0, 0, 1, 0, 1.95f, 0.02f * t, 0.04f, clamp(t / 7), clamp((t - 33) / 9), alpha(MINT, 0.9f), alpha(PALE, 0.8f));
        for (int s = 0; s < 2; s++) for (int i = 0; i < CANES; i++) {
            float up = ease((t - 1.2f - 0.55f * i - 0.3f * s) / 8.5f);
            if (up <= 0 || end >= 1) continue;
            for (int q = 0; q <= 16; q++) { float f = q / 16f * up, a = cane(s, i, f * (1 - 0.45f * open)), r = wide(f, spring) * tight + weave(f, s) * 0.055f; link(cos(a) * r, tall(f, spring) - 0.9f * end * end, sin(a) * r, (0.066f - 0.028f * f) * (q == 16 && up < 1 ? 0.4f : 1) * (1 - 0.8f * end)); }
            vine(m, 3, 0, 1 - end);
            if (up < 1) { float a = cane(s, i, up), r = wide(up, 0); m.sprite(SPARK, true, cos(a) * r, tall(up, 0), sin(a) * r, 0.30f, 0, alpha(PALE, 1 - up * up * up)); }
        }
        for (int row = 1; row <= 3; row++) for (int i = 0; i < CANES; i++) {      // the leaves at the crossings, row by row
            float f = ROW[row - 1] * CROSS, a = cane(0, i, f * (1 - 0.45f * open)), in = clamp((t - 7.6f - 1.5f * row - 0.35f * i) / 3), r = wide(f, spring) * tight + 0.05f, c = cos(a), d = sin(a), pop = ease(in) + 0.25f * sin(3.1416f * in) * (1 - in);
            if (in <= 0 || end >= 1) continue;
            float flash = span(t, 11.2f, 12.2f, 12.5f, 17);
            lean(m, IronvineModels.LEAF, c * r, tall(f, spring) - 0.9f * end * end, d * r, 0, 1, 0, c, 0, d, 0.30f + 0.35f * pop + 0.4f * spring, 0.58f * pop, 0, Math.max(0.75f * flash, end), PALE, end * end);
            float glint = 1 - Math.abs(frac((t - 13) * 0.045f - i / (float) CANES - row * 0.1f) - 0.5f) * 14;                 // a glint goes round it while it stands
            if (flash > 0.02f || glint > 0) m.sprite(SPARK, true, c * (r + 0.12f), tall(f, spring) + 0.12f, d * (r + 0.12f), 0.30f * Math.max(flash, t > 13 && t < 34 ? glint * 0.8f : 0), 0.2f, alpha(WHITE, 0.95f));
        }
        float bud = ease((t - 9) / 3.5f) * (1 - smooth((t - 33.5f) / 2.5f));
        if (bud > 0) Props.thing(m, KIT_IRONVINE, IronvineModels.RIVET, 0, tall(1, 0) - 0.10f, 0, 0, 0, 1, -1, 0, 0, 1.15f * bud, -9, 99, 0, 0.7f * span(t, 11, 12, 12.5f, 17), PALE, 0);
        float knot = span(t, 8, 12, 33, 36), lap = t * 0.05f;
        if (knot > 0) for (int k = 0; k < 2; k++) {                               // two threads of light run through the weave
            for (int q = 0, n = m.some(26, 14); q <= n; q++) { float f = q / (float) n, a = lap * (k == 0 ? 1 : -1) * 2 + f * 6.6f * (k == 0 ? 1 : -1), h = 0.08f + 0.80f * f; m.point(cos(a) * (wide(h, 0) + 0.02f), tall(h, 0), sin(a) * (wide(h, 0) + 0.02f), 0.022f * sin(3.1416f * f) + 0.002f, alpha(k == 0 ? MINT : PALE, 0.8f * knot * sin(3.1416f * f))); }
            m.ribbon(RIBBON, true, 3, t * 0.08f);
        }
        float hit = (t - 11.6f) / 8;
        if (hit > 0 && hit < 1) m.wave(0, 0.08f, 0, 0, 1, 0, 2.9f, hit, MINT);         // it shuts: what stands beside it is pushed off
        float go = (t - 34.2f) / 8;
        if (go > 0 && go < 1) for (int i = 0; i < 12; i++) { float a = TAU * i / 12, r = 1.5f + 1.9f * ease(go), y = 2.0f - 1.2f * go; m.streak(SPARK, true, cos(a) * r, y, sin(a) * r, cos(a) * 0.5f, -0.25f, sin(a) * 0.5f, 0.12f, alpha(TEAL, 0), alpha(i % 2 == 0 ? MINT : WHITE, 1 - go)); }
    }
    private static float cane(int s, int i, float f) { return TAU * i / CANES + (s == 0 ? 1 : -1) * f * TAU * 0.5f * 1.3333f; }
    /** Over one, under the next. */
    private static float weave(float f, int s) { return cos(f * 3.1416f / CROSS) * (s == 0 ? 1 : -1); }

    // ------------------------------------------------------------------ Trellis Step
    private static final float[] PANEL = {2.3f, 4.7f, 7.1f}, THROUGH = {8.3f, 9.9f, 12.25f};
    /** How far they have run. */
    private static float ran(float t) { float u = 1 - clamp((t - 7) / 9); return 8.6f * (1 - u * u); }

    /** Three panels of a garden trellis shoot up on the path; the blade goes through each, a bright cut runs over it and its diamonds fall apart. It is drawn round the runner, so the panels come towards them. */
    private static void trellis(MagicMesh m, float t) {
        if (t >= 30) return;
        float run = ran(t);
        m.sigil(SIGN_IRONVINE, 0, 0.05f, -run, 0, 1, 0, 1.15f, 0.05f * t, 0.04f, clamp(t / 6), clamp((t - 7.5f) / 9), alpha(MINT, 0.9f), alpha(PALE, 0.9f));
        float wind = span(t, 7, 8.5f, 14, 20);
        if (wind > 0) for (int i = 0; i < 6; i++) {                              // the air behind them, drawn out in long soft tendrils
            float a = i * 1.047f + 0.4f, w0 = 0.45f + 0.25f * (i % 2);
            for (int q = 0; q <= 9; q++) { float f = q / 9f, b = a + 2.2f * f - t * 0.12f; m.point(cos(b) * w0 * (1 + 0.6f * f), 1.05f + sin(b) * w0 * 1.1f, 0.7f - (0.6f + Math.min(run, 4.6f)) * f, 0.09f * (1 - 0.6f * f), alpha(i % 3 == 0 ? STEEL : i % 3 == 1 ? MINT : TEAL, wind * (1 - f) * clamp(f * 6 + 0.15f))); }
            m.ribbon(RIBBON, true, 2, -t * 0.14f);
        }
        float tip = span(t, 7.5f, 8.5f, 14, 16) * beside(m, -0.1f, 1.35f);
        if (tip > 0) { m.sprite(SPARK, true, -0.10f, 1.35f, 2.5f, 0.6f * Math.min(1, tip * 1.5f), 0.1f * t, alpha(PALE, tip)); for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 2; k++) { for (int q = 0; q <= 6; q++) { float f = q / 6f; m.point(-0.10f + s * 0.95f * (float) Math.pow(f, 0.7) * (k == 0 ? 1 : 0.35f), 1.35f + (k == 0 ? 0 : s) * 0.95f * (float) Math.pow(f, 0.7), 2.55f - 2.1f * f, 0.075f * (1 - f) + 0.01f, alpha(k == 0 ? PALE : MINT, tip * (1 - f))); } m.ribbon(RIBBON, true, 1, -t * 0.2f); } }
        for (int p = 0; p < 3; p++) {
            float z = PANEL[p] - run, up = ease((t - 1.6f - 1.1f * p) / 4), e = t - THROUGH[p], rise = 3.05f * (up + 0.05f * sin(3.1416f * up) - 1), burn = clamp((e - 3) / 8);
            if (up <= 0 || burn >= 1) continue;
            Props.thing(m, KIT_IRONVINE, IronvineModels.FRAME, 0, rise, z, 0, 1, 0, 1, 0, 0, 1, -rise, 99, 0, Math.max(0.55f * span(e, -0.6f, 0.2f, 1, 4), burn), PALE, burn);
            for (int i = 0; i < 9; i++) cell(m, p, i, e, rise, z);
            float shoot = span(t, 1.6f + 1.1f * p, 3 + 1.1f * p, 4 + 1.1f * p, 8 + 1.1f * p);
            if (shoot > 0) for (int s = -1; s <= 1; s++) { float x = s * 1.05f; m.streak(FLAME, true, x, 0, z, 0, 2.6f * up, 0, 0.13f, alpha(MINT, 0.9f * shoot), alpha(PALE, 0)); }
            float cut = clamp((e + 0.5f) / 1.0f), fade = 1 - smooth((e - 0.6f) / 6);
            if (cut > 0 && fade > 0) for (int k = 0; k < 2; k++) for (int c = 0; c < 2; c++) {          // the cut: two crossing strokes
                for (int q = 0; q <= 7; q++) { float f = q / 7f * cut, x = mix(-1.35f, 1.35f, f) * (c == 0 ? 1 : -1); m.point(x, 0.55f + 1.95f * f + 0.22f * sin(3.1416f * f), z + 0.06f, (k == 0 ? 0.17f : 0.045f) * sin(3.1416f * (0.04f + 0.92f * f)) * (0.4f + 0.6f * fade), alpha(k == 0 ? MINT : WHITE, fade)); }
                m.ribbon(RIBBON, true, 1.4f, -t * 0.1f);
            }
        }
    }

    /** One diamond of a panel; cut loose, it is thrown aside, turns over, falls and goes out as light. */
    private static void cell(MagicMesh m, int p, int i, float e, float rise, float z) {
        int c = i % 3 - 1, r = i / 3;
        float x = 0.67f * c, y = 0.47f + 0.80f * r;
        float u = clamp((e - 0.1f - 0.12f * r) / 13), s = u * 13;
        if (u >= 1) return;
        if (u <= 0) { Props.thing(m, KIT_IRONVINE, IronvineModels.CELL, x, y + rise, z, 0, 1, 0, 1, 0, 0, 1, -y - rise, 99, 0, 0, PALE, 0); return; }
        float vx = 0.10f * c + 0.09f * (rnd(i, p) - 0.5f), vy = 0.10f + 0.09f * rnd(i, p + 4), vz = 0.10f + 0.10f * rnd(i, p + 8), g = 0.030f, px = x + vx * s, py = Math.max(0.12f, y + vy * s - g * s * s), pz = z + vz * s;
        float a = (rnd(i, p + 12) - 0.5f) * 0.55f * s, b = (0.10f + 0.14f * rnd(i, p + 16)) * s, ca = cos(a), sa = sin(a), cb = cos(b), sb = sin(b);
        Props.thing(m, KIT_IRONVINE, IronvineModels.CELL, px, py, pz, -sa * cb, ca * cb, sb, ca, sa, 0, 1 - 0.25f * u, -9, 99, 0, clamp(0.25f + u * 1.1f), PALE, u * u);
        m.sprite(SPARK, true, px, py, pz, 0.35f * (1 - u), a, alpha(MINT, 0.8f * (1 - u)));
    }

    // ------------------------------------------------------------------ Garden Shears
    private static final float SY = 1.28f, SZ = 1.75f;
    /** Two leaf blades as long as a man on one flower for a rivet: they grow out of a sigil, open slowly and wide, and snap shut; the cut goes on through the air. */
    private static void shears(MagicMesh m, float t) {
        if (t >= 34) return;
        float grow = ease((t - 0.8f) / 5), wide = 0.10f + 0.80f * smooth((t - 3) / 7.2f), shut = clamp((t - 10.8f) / 1.2f), open = mix(wide, -0.055f, shut * shut) + 0.035f * sin((t - 12) * 2.1f) * (t > 12 ? (float) Math.exp(-(t - 12) * 0.45f) : 0), gone = clamp((t - 21) / 11);
        float roll = -0.52f, nx = -sin(roll), ny = cos(roll);                      // the plane of the cut leans a little, so it is seen from the hand and from the side
        m.sigil(SIGN_IRONVINE, 0, SY - 0.10f, SZ, nx, ny, 0, 1.25f, 0.06f * t, 0.05f, clamp(t / 6), clamp((t - 11.6f) / 8), alpha(MINT, 0.9f), alpha(PALE, 0.85f));
        if (grow > 0 && gone < 1) {
            for (int s = -1; s <= 1; s += 2) {
                float a = open * s, dx = -sin(a) * ny, dy = -sin(a) * -nx, dz = cos(a), lift = 0.035f * s;      // s = 1 opens to the right hand
                float sx = dy * 0 - dz * ny, sy = dz * nx - dx * 0, sz = dx * ny - dy * nx;
                float hot = Math.max(1 - smooth((t - 2) / 5), Math.max(0.55f * span(t, 11, 12, 12.6f, 18), gone * 1.6f));
                Props.thing(m, KIT_IRONVINE, s > 0 ? IronvineModels.SHEAR_R : IronvineModels.SHEAR_L, nx * lift, SY + ny * lift, SZ, dx, dy, dz, sx, sy, sz, 1.16f * grow, -9, 99, 0, hot, PALE, gone * gone);
            }
            Props.thing(m, KIT_IRONVINE, IronvineModels.RIVET, 0, SY, SZ, 0, 0, 1, -ny, nx, 0, 1.15f * grow, -9, 99, 0, gone, PALE, gone * gone);
        }
        float glint = smooth((t - 5) / 4) * (1 - shut);
        if (glint > 0) for (int s = -1; s <= 1; s += 2) {                          // light runs up both edges while they open
            for (int q = 0; q <= 6; q++) { float f = q / 6f, l = 0.25f + 2.9f * f, a = open * s; m.point(-sin(a) * l * ny, SY + sin(a) * l * nx + 0.03f, SZ + cos(a) * l, 0.075f, alpha(WHITE, glint * clamp(1 - Math.abs(f - frac(t * 0.13f) * 1.3f) * 4))); }
            m.ribbon(RIBBON, true, 1, 0);
        }
        float swing = (t - 10.8f) / 7;
        if (swing > 0 && swing < 1) for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 3; k++) {      // the way of the two points: broad arcs that end on the blades
            float l = 3.15f - 0.55f * k, way = clamp((0.90f - open) / 0.90f), old = (1 - swing) * (1 - swing);
            for (int q = 0; q <= 9; q++) { float f = q / 9f, a = s * mix(0.90f, open, f), r = l * (1 + 0.06f * swing); m.point(-sin(a) * r * ny, SY + sin(a) * r * nx, SZ + cos(a) * r, (0.30f - 0.07f * k) * way * f * clamp((1 - f) * 4 + 0.05f) + 0.004f, alpha(k == 0 ? TEAL : k == 1 ? MINT : STEEL, old * way * f)); }
            m.ribbon(k == 0 ? FLAME : RIBBON, true, 1.3f, t * 0.05f + k * 0.3f);
        }
        float e = (t - 11.7f) / 11;
        if (e <= 0 || e >= 1) return;
        float f0 = (1 - e) * (1 - e);
        float far = 1.6f + 4.4f * ease(e * 2.2f), z = SZ + 0.6f;                   // the cut itself: one bright line along the middle, crossed by a second
        for (int k = 0; k < 2; k++) { for (int q = 0; q <= 8; q++) { float f = q / 8f; m.point(0, SY + 0.05f * sin(3.1416f * f), mix(z, z + far - 1.4f, f), (k == 0 ? 0.26f : 0.06f) * sin(3.1416f * (0.03f + 0.94f * f)) * (0.3f + 0.7f * f0), alpha(k == 0 ? MINT : WHITE, 1 - e * e)); } m.ribbon(k == 0 ? FLAME : RIBBON, true, 2, -t * 0.1f); }
        float bx = SZ + 2.7f, hx = 1.35f * ease(e * 3);
        for (int k = 0; k < 2; k++) { for (int q = 0; q <= 8; q++) { float f = q / 4f - 1; m.point(hx * f * nx * 0.9f, SY + hx * f * ny * 0.9f, bx, (k == 0 ? 0.17f : 0.045f) * (1 - f * f) * (0.3f + 0.7f * f0) + 0.005f, alpha(k == 0 ? MINT : WHITE, 1 - e * e)); } m.ribbon(RIBBON, true, 1.6f, t * 0.1f); }
        m.sprite(SPARK, true, 0, SY, bx, 1.35f * f0 * f0 * smooth(e * 14), 0.3f, alpha(PALE, f0)); m.halo(0, SY, bx, 0.5f, 1.5f, alpha(TEAL, 0.5f * f0));
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                            // clippings
            float a = rnd(i, 1) * TAU, s = 11 * e, v = 0.10f + 0.10f * rnd(i, 2), x = cos(a) * v * s, y = SY + (0.12f + 0.10f * rnd(i, 3)) * s - 0.022f * s * s, zz = bx - 0.9f + 1.8f * rnd(i, 4) + sin(a) * v * s * 0.6f, b = i + s * 0.35f, cb = cos(b), sb = sin(b);
            Props.thing(m, KIT_IRONVINE, IronvineModels.LEAF, x, Math.max(0.06f, y), zz, cb, sb * 0.8f, sb * 0.6f, -sb, cb * 0.8f, cb * 0.6f, 0.26f, -9, 99, 0, e, PALE, e * e);
        }
    }

    // ------------------------------------------------------------------ Creeping Runner
    private static final float[] EXAMPLE = {0, 0, 8.4f, -2.7f, 0, 6.6f, 2.5f, 0, 7.2f};
    private static final float EX = -0.26f, EZ = 0.95f;

    /** The blade is in the ground; from it iron runners creep off under the surface, the earth lifts and settles over them, and below every foe a slender twisted spike shoots up and puts out its leaves. */
    private static void runner(MagicMesh m, float t) {
        if (t >= 46) return;
        m.sigil(SIGN_IRONVINE, EX, 0.05f, EZ - 0.1f, 0, 1, 0, 1.05f, 0.04f * t, 0.04f, clamp((t - 2) / 5), clamp((t - 30) / 9), alpha(MINT, 0.9f), alpha(PALE, 0.9f));
        float stab = (t - 5.6f) / 8;
        if (stab > 0 && stab < 1) { m.wave(EX, 0.08f, EZ - 0.1f, 0, 1, 0, 1.5f, stab, MINT); m.sprite(SPARK, true, EX, 0.12f, EZ - 0.1f, 1.1f * (1 - stab) * (1 - stab), 0, alpha(WHITE, 1 - stab)); }
        int n = m.places < 0 ? 3 : Math.min(3, m.places);
        if (n == 0) { spike(m, t, 0, 0, 0, 4.5f); return; }                       // nobody there: one comes up in front of them
        for (int i = 0; i < n; i++) if (m.places < 0) spike(m, t, i, EXAMPLE[i * 3], EXAMPLE[i * 3 + 1], EXAMPLE[i * 3 + 2]); else spike(m, t, i, m.place[i * 3], m.place[i * 3 + 1], m.place[i * 3 + 2]);
    }

    private static void spike(MagicMesh m, float t, int i, float x, float y, float z) {
        float dx = x - EX, dz = z - EZ, l = Math.max(0.5f, (float) Math.sqrt(dx * dx + dz * dz)), sx = -dz / l, sz = dx / l, head = clamp((t - 6.2f) / 7.2f), end = smooth((t - 35) / 9.5f), side = (i % 2 == 0 ? 1 : -1) * 0.13f * Math.min(l, 5);
        head = mix(head, head * head, 0.35f);
        if (head <= 0 || end >= 1) return;
        int n = 12;
        for (int q = 0; q <= n; q++) { float f = q / (float) n * head, b = creep(f) * side, h = 0.035f + 0.10f * sin(f * l * 1.2f + i) * clamp(f * 8); link(EX + dx * f + sx * b, y * f + h - 0.12f * end, EZ + dz * f + sz * b, (0.075f - 0.02f * f) * (q == n ? 0.4f : 1) * (1 - 0.6f * end)); }
        vine(m, 3, 0, 1 - end);
        for (int k = 0; k < 2; k++) {                                            // light under the ground, running ahead
            for (int q = 0; q <= 10; q++) { float f = head * q / 10f, b = creep(f) * side; m.point(EX + dx * f + sx * b, y * f + 0.07f, EZ + dz * f + sz * b, k == 0 ? 0.30f : 0.028f, alpha(k == 0 ? TEAL : PALE, (1 - end) * (k == 0 ? 0.55f : 0.9f) * (head < 1 ? 0.25f + 0.75f * (float) Math.pow(q / 10f, 2) : 1 - 0.75f * smooth((t - 14) / 8)))); }
            m.ribbon(k == 0 ? FLAME : RIBBON, true, l * 0.5f, -t * 0.1f);
        }
        for (int q = 0, c = m.some(Math.min(8, (int) (l * 1.2f)), 5); q < c; q++) {      // the earth lifts over it and sinks back
            float f = (q + 0.6f) / c, late = (head - f) * 9, b = creep(f) * side + (q % 2 == 0 ? 0.16f : -0.16f), up = smooth(late * 1.6f) * (1 - 0.55f * smooth(late * 0.25f)) * (1 - end), a = q * 2.1f + i, r = 0.28f * up, ca = cos(a), sa = sin(a), tip = (q % 2 == 0 ? 0.45f : -0.45f);
            if (up <= 0.02f) continue;
            float ux = sx * tip, uz = sz * tip, uy = (float) Math.sqrt(1 - tip * tip), hx = ca, hz = sa, hy = -(ux * ca + uz * sa) / uy, hl = 1 / len(hx, hy, hz);
            Props.thing(m, KIT_IRONVINE, IronvineModels.CLOD, EX + dx * f + sx * b, y * f - 0.13f + 0.17f * up, EZ + dz * f + sz * b, ux, uy, uz, hx * hl, hy * hl, hz * hl, 0.75f + 1.1f * r, -9, 99, 0, 0, PALE, 0);
        }
        if (head < 1) m.sprite(SPARK, true, EX + dx * head + sx * creep(head) * side, y * head + 0.14f, EZ + dz * head + sz * creep(head) * side, 0.45f, t * 0.2f, alpha(PALE, 1));
        m.sigil(SIGN_IRONVINE, x, y + 0.05f, z, 0, 1, 0, 0.85f, 0.08f * t + i, 0.03f, clamp((t - 8.5f) / 4.5f), clamp((t - 14) / 9), alpha(MINT, 0.9f), alpha(PALE, 0.9f));
        float e = t - 13.2f;
        if (e <= 0) return;
        float up = ease(e / 2.2f), over = 1 + 0.08f * sin(3.1416f * clamp(e / 4)), sink = 3.6f * end * end, big = (i == 0 ? 1.5f : 1.36f) * over, turn = 2.2f * (1 - ease(e / 7)) + i * 1.3f, h = 2.35f * big * (up - 1) - sink, f = clamp(1 - e / 9), lx = 0.13f * (i - 1) + (i == 1 ? 0.06f : 0), ly = (float) Math.sqrt(1 - lx * lx);
        float c = cos(turn), s = sin(turn);                                       // it screws itself up out of the ground
        Props.thing(m, KIT_IRONVINE, IronvineModels.SPIKE, x + lx * h, y + h, z, lx, ly, 0, c * ly, -c * lx, s, big, -h / big, 99, 0, 0.8f * f * f, PALE, 0);
        if (f > 0) {
            for (int k = 0; k < 2; k++) m.streak(k == 0 ? FLAME : RIBBON, true, x, y + 0.05f, z, lx * 3.6f, 3.7f * up, 0, (k == 0 ? 0.50f : 0.05f) * f, alpha(k == 0 ? TEAL : WHITE, f), alpha(MINT, 0));
            m.sprite(SPARK, true, x + lx * 3.2f, y + 3.3f * up, z, 1.2f * f * f, 0, alpha(WHITE, f)); m.wave(x, y + 0.09f, z, 0, 1, 0, 1.5f, 1 - f, MINT);
            for (int q = 0; q < 3; q++) { float a = q * 2.094f + i, r = 0.2f + 0.16f * e, w = y + 0.25f + 0.34f * e - 0.045f * e * e; if (w > y) Props.thing(m, KIT_IRONVINE, IronvineModels.CLOD, x + cos(a) * r, w, z + sin(a) * r, cos(a + e * 0.4f), sin(a + e * 0.4f), 0, -sin(a + e * 0.4f), cos(a + e * 0.4f), 0, 0.62f * clamp(f * 3), -9, 99, 0, 0, PALE, 0); }
        }
        for (int q = 0; q < 2 && end < 1; q++) {                                  // tendrils of light climb it and stay a while
            for (int k = 0; k <= 10; k++) { float g = k / 10f * up, a = g * 7 + q * 3.14f + t * 0.05f, r = 0.46f * (1 - 0.75f * g); m.point(x + cos(a) * r + lx * 3.2f * g, y + 3.2f * g - sink, z + sin(a) * r, 0.022f, alpha(q == 0 ? MINT : TEAL, (1 - end) * (1 - smooth(e / 13)))); }
            m.ribbon(RIBBON, true, 3, -t * 0.06f);
        }
    }
    private static float creep(float f) { return sin(f * 8.5f) * sin(3.1416f * f); }

    // ------------------------------------------------------------------ Wreath of Blades
    /** How far out the wreath is. */
    private static float reach(float t) { return t < 19 ? mix(0.75f, 4.0f, ease((t - 4) / 5.2f)) : mix(4.0f, 1.15f, smooth((t - 19) / 9)); }

    /** A laurel wreath of steel leaves flies out from the waist, stands still while its leaves flash one after another, and comes home turning the other way; it closes round them and burns away leaf by leaf. */
    private static void wreath(MagicMesh m, float t) {
        if (t >= 42) return;
        float grow = ease((t - 1) / 4), r = reach(t), y = 1.02f + 0.10f * sin(t * 0.25f) * clamp((t - 9) / 3) + 0.35f * smooth((t - 25) / 7), out = 1 - ease((t - 4) / 7), home = smooth((t - 19) / 3) * (1 - smooth((t - 25.5f) / 4.5f));
        float turn = 4.6f * ease((t - 3) / 8) + 0.02f * t - 5.2f * smooth((t - 19) / 9.5f), end = clamp((t - 30) / 11), size = grow * mix(0.36f, 1.0f, smooth((r - 0.7f) / 3.2f)), speed = Math.max(out * clamp((t - 3) / 2), home);
        m.sigil(SIGN_IRONVINE, 0, 0.05f, 0, 0, 1, 0, 4.1f, 0.016f * t, 0.03f, clamp(t / 7.5f), clamp((t - 25) / 10), alpha(TEAL, 0.75f), 0);
        if (grow <= 0) return;
        int n = 15;
        if (end < 1) {
            for (int q = 0; q <= 26; q++) { float a = turn + TAU * q / 26; link(cos(a) * r, y + 0.03f * size * sin(a * n), sin(a) * r, 0.055f * size * (1 - end) + 0.004f); }
            vine(m, 4, 0, 1 - end);
        }
        for (int i = 0; i < n * 2; i++) {
            int k = i / 2, s = i % 2 == 0 ? 1 : -1;
            float a = turn + TAU * (k + 0.25f * s) / n, u = clamp((t - 30 - 5.5f * k / n) / 5), c = cos(a), d = sin(a);
            if (u >= 1) continue;
            float flash = 1 - clamp(Math.abs(t - 10.2f - 6.2f * k / n) / 1.5f), fall = 0.5f * u * u;      // they flash one after the other, all the way round
            float px = c * r, pz = d * r, tx = -d, tz = c, ox = c * (s > 0 ? 0.85f : -0.30f), oy = s > 0 ? 0.18f : 0.55f, oz = d * (s > 0 ? 0.85f : -0.30f);      // each leaf lies along the wreath and spreads out (one outward, one up and in)
            float ux = tx * 0.80f + ox * 0.6f, uy = oy * 0.6f, uz = tz * 0.80f + oz * 0.6f, l = 1 / len(ux, uy, uz); ux *= l; uy *= l; uz *= l;
            float sx = uz, sy = 0, sz = -ux, sl = 1 / Math.max(1e-4f, len(sx, sy, sz)); sx *= sl; sz *= sl;
            Props.thing(m, KIT_IRONVINE, IronvineModels.LEAF, px, y - fall, pz, ux, uy, uz, sx, sy, sz, (1.22f + 0.25f * flash) * size * (1 - 0.3f * u), -9, 99, 0, Math.max(Math.max(0.85f * flash, 0.35f * speed), u * 1.4f), PALE, u * u);
            if (s > 0 && flash > 0) m.sprite(SPARK, true, px + ux * 0.6f + ox * 0.2f, y + 0.12f, pz + uz * 0.6f + oz * 0.2f, 1.15f * flash, 0.2f, alpha(WHITE, flash));
            if (s > 0 && u > 0) m.sprite(SPARK, true, px, y + 0.7f * u, pz, 0.4f * sin(3.1416f * u), 0, alpha(MINT, 1 - u));
        }
        if (speed > 0.02f) {                                                       // what it cuts: light drawn out behind the turning leaves
            float way = home > 0.02f ? 1 : -1;
            for (int b = 0; b < 5; b++) for (int k = 0; k < 2; k++) {
                float a0 = turn + TAU * b / 5;
                for (int q = 0; q <= 8; q++) { float f = q / 8f, a = a0 + way * f * 1.05f, w = Math.max(0.5f, k == 0 ? reach(t - 1.1f * f) : r * 1.0f); m.point(cos(a) * (w + 0.35f * size), y + 0.05f, sin(a) * (w + 0.35f * size), (k == 0 ? 0.30f : 0.06f) * size * (1 - f) * clamp(f * 4 + 0.05f) + 0.005f, alpha(k == 0 ? TEAL : WHITE, speed * (1 - f))); }
                m.ribbon(k == 0 ? FLAME : RIBBON, true, 1.2f, t * 0.06f + b * 0.3f);
            }
        }
        float stop = (t - 8.6f) / 9, back = (t - 23.2f) / 8;
        if (stop > 0 && stop < 1) m.wave(0, 0.9f, 0, 0, 1, 0, 4.7f, 0.55f + 0.45f * stop, alpha(MINT, 0.8f));
        if (back > 0 && back < 1) { m.wave(0, 0.08f, 0, 0, 1, 0, 2.6f, back, MINT); m.sprite(SOFT, true, 0, 1.1f, 0, 2.0f, 0, alpha(TEAL, 0.5f * (1 - back))); }
    }
}
