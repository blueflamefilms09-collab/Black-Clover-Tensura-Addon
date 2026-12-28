package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import com.newuniverse.nusmp.vfx.client.flow.FlowParts;
import com.newuniverse.nusmp.vfx.client.flow.FlowSolids;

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
    /** A vine of bare iron through the points of {@link #link}: the mirror metal of the grimoires (sky above, dark horizon) on the bark of the sheet. */
    private static void iron(MagicMesh m, int sides, float on) {
        int n = links;
        links = 0;
        if (n < 2 || on <= 0) return;
        float ax = 0.31f, ay = 0.2f, az = 0.93f, run = 0;
        for (int i = 0; i < n; i++) {
            int p = Math.max(0, i - 1), q = Math.min(n - 1, i + 1);
            float dx = vx[q] - vx[p], dy = vy[q] - vy[p], dz = vz[q] - vz[p], l = 1 / Math.max(1e-5f, len(dx, dy, dz)), k;
            dx *= l; dy *= l; dz *= l; k = ax * dx + ay * dy + az * dz; ax -= dx * k; ay -= dy * k; az -= dz * k;
            l = 1 / Math.max(1e-5f, len(ax, ay, az)); ax *= l; ay *= l; az *= l;
            float bx = dy * az - dz * ay, by = dz * ax - dx * az, bz = dx * ay - dy * ax;
            if (i > 0) run += len(vx[i] - vx[i - 1], vy[i] - vy[i - 1], vz[i] - vz[i - 1]);
            for (int s = 0; s <= sides; s++) {
                float g = TAU * s / sides, c = cos(g), d = sin(g), nx = ax * c + bx * d, ny = ay * c + by * d, nz = az * c + bz * d, x = vx[i] + nx * vr[i], y = vy[i] + ny * vr[i], z = vz[i] + nz * vr[i];
                m.node(x, y, z, 0.004f + 0.242f * s / sides, 0.5f - 0.2422f * tri(run * 1.6f), alpha(blend(0xFF5E6B70, blend(FlowSolids.silver(m, x, y, z, nx, ny, nz, 1), 0xFFFFFFFF, 0.35f), 0.35f + 0.65f * clamp(0.5f + 0.6f * ny + 0.3f * nx)), on));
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

    // ------------------------------------------------------------------ the sword
    // <swords.py>
    private static final short[] IN_RIPOSTE = {-27, 93, 31, -12, 44, 89, -41, 98, 43, -4, 33, 94, -55, 113, 56, 9, 15, 99, -55, 119, 59, 11, 10, 99, -38, 134, 70, 9, 10, 99, -24, 148, 67, 7, 10, 99, -42, 130, 69, 9, 0, 100, -57, 118, 56, 12, -10, 99, -42, 115, 67, 9, -13, 99, -24, 116, 70, 7, -16, 99, -42, 115, 67, 9, -7, 99, -57, 118, 56, 12, 2, 99, -42, 116, 69, 9, 2, 100, -23, 121, 72, 7, 2, 100, -23, 121, 72, 7, 2, 100, -23, 122, 72, 7, 3, 100, -23, 122, 72, 7, 3, 100, -23, 122, 71, 7, 4, 100, -25, 118, 70, 5, 7, 100, -27, 112, 67, 2, 14, 99, -28, 106, 60, -2, 22, 98, -29, 100, 51, -6, 30, 95, -28, 96, 42, -9, 38, 92, -27, 93, 34, -11, 42, 90, -27, 93, 31, -12, 44, 89};
    private static final short[] IN_BASKET = {-27, 93, 31, -12, 44, 89, -28, 95, 35, -11, 50, 86, -32, 104, 44, -8, 65, 76, -35, 117, 53, -4, 82, 57, -37, 132, 57, 1, 94, 34, -38, 144, 58, 5, 99, 16, -39, 148, 57, 6, 99, 10, -39, 148, 57, 6, 99, 10, -39, 148, 57, 6, 99, 10, -39, 148, 57, 6, 99, 10, -40, 143, 58, 6, 99, 8, -43, 133, 58, 5, 100, 6, -44, 127, 58, 5, 100, 4, -44, 127, 58, 5, 100, 4, -44, 127, 58, 5, 100, 4, -44, 127, 58, 5, 100, 4, -44, 127, 58, 5, 100, 4, -44, 127, 58, 5, 100, 4, -44, 127, 58, 5, 100, 4, -44, 127, 58, 5, 100, 4, -44, 127, 58, 5, 100, 4};
    private static final short[] IN_GARDEN = {-27, 93, 31, -12, 44, 89, -29, 103, 46, -6, 29, 96, -28, 124, 60, 5, 5, 100, -27, 127, 61, 6, 2, 100, -27, 127, 61, 6, 2, 100, -41, 124, 58, -10, 4, 99, -70, 121, 36, -53, 10, 84, -80, 125, 17, -71, 12, 69, -81, 125, 15, -76, 13, 64};
    private static final short[] IN_CREEPING = {-27, 93, 31, -12, 44, 89, -31, 103, 43, -10, 31, 95, -36, 134, 56, -4, -6, 100, -39, 165, 48, 3, -44, 90, -40, 175, 39, 5, -57, 82, -35, 139, 57, 4, -82, 57, -28, 86, 54, 2, -98, 17, -28, 84, 53, 2, -99, 16, -28, 84, 53, 2, -99, 16};
    private static final short[] IN_WREATH = {-27, 93, 31, -12, 44, 89, -23, 95, 30, 9, 42, 90, -14, 99, 27, 64, 26, 72, -4, 104, 23, 91, 8, 41, -4, 105, 24, 93, 5, 37, -15, 104, 30, 88, 6, 48, -33, 106, 36, 63, 8, 77, -52, 110, 39, -26, 8, 96, -68, 116, 35, -77, 4, 63, -76, 120, 30, -88, 2, 47, -78, 122, 27, -91, 2, 42, -78, 122, 27, -91, 2, 42, -78, 122, 27, -91, 2, 42};
    private static final short[] IN_IRON = {-27, 93, 31, -12, 44, 89, -31, 94, 36, -10, 41, 91, -41, 99, 46, -4, 32, 95, -51, 108, 55, 4, 21, 98, -56, 118, 59, 11, 10, 99, -58, 123, 58, 15, 3, 99, -59, 124, 58, 16, 2, 99, -59, 124, 58, 16, 2, 99, -48, 121, 67, 13, 3, 99, -28, 122, 72, 8, 5, 100, -23, 122, 71, 7, 5, 100, -23, 122, 71, 7, 5, 100, -23, 122, 71, 7, 5, 100, -23, 122, 71, 7, 5, 100, -23, 122, 71, 7, 5, 100, -23, 122, 71, 7, 6, 100, -23, 122, 71, 7, 6, 100, -23, 123, 71, 7, 6, 100, -23, 123, 71, 7, 6, 100, -23, 123, 71, 7, 6, 100, -23, 123, 71, 7, 7, 100};
    // </swords.py>
    /** The fist and the way the blade points at this moment, and two directions across the blade (u, v). */
    private static float hx, hy, hz, dx, dy, dz, ux, uy, uz, wx, wy, wz;
    private static final float POINT = 1.80f, GUARD = 0.20f;

    /** Looks up the sword; {@code spin} = how far the whole body has turned on the spot (degrees). */
    private static void sword(short[] in, float t, float spin) {
        int last = in.length / 6 - 1, a = Math.max(0, Math.min(last, (int) t)), b = Math.min(last, a + 1);
        float k = clamp(t - a), c = cos(spin * 0.0174533f), s = sin(spin * 0.0174533f), x = in(in, a, b, 0, k), z = in(in, a, b, 2, k);
        hx = x * c + z * s; hy = in(in, a, b, 1, k); hz = z * c - x * s;
        x = in(in, a, b, 3, k); dy = in(in, a, b, 4, k); z = in(in, a, b, 5, k);
        dx = x * c + z * s; dz = z * c - x * s;
        float l = 1 / Math.max(1e-4f, len(dx, dy, dz)); dx *= l; dy *= l; dz *= l;
        FlowParts.axes(dx, dy, dz);
        ux = FlowParts.F[3]; uy = FlowParts.F[4]; uz = FlowParts.F[5]; wx = FlowParts.F[6]; wy = FlowParts.F[7]; wz = FlowParts.F[8];
    }
    private static float in(short[] in, int a, int b, int i, float k) { return mix(in[a * 6 + i], in[b * 6 + i], k) * 0.01f; }

    /** Light that runs down the blade from the guard to the point: {@code e} 0..1 its way, a sheen stays behind it. */
    private static void sheen(MagicMesh m, float e, float on, int col) {
        if (e <= 0 || on <= 0) return;
        for (int k = 0; k < 2; k++) {
            for (int q = 0; q <= 8; q++) { float f = q / 8f, l = mix(GUARD, POINT, f), a = clamp(1 - Math.abs(f - e) * 5) + (f < e ? 0.45f : 0); m.point(hx + dx * l, hy + dy * l, hz + dz * l, (k == 0 ? 0.15f : 0.045f) * (1 - 0.6f * f) * (0.6f + 0.6f * clamp(a)), alpha(k == 0 ? col : WHITE, on * clamp(a) * (k == 0 ? 0.8f : 1))); }
            m.ribbon(k == 0 ? FLAME : SOFT, true, k == 0 ? 1.2f : 0, k == 0 ? -e : 0.5f);
        }
        float l = mix(GUARD, POINT, clamp(e)), at = e < 1 ? 1 : clamp(2 - e);
        m.sprite(SPARK, true, hx + dx * l, hy + dy * l, hz + dz * l, 0.27f * on * at, 0.2f, alpha(PALE, on * at));
    }

    // ------------------------------------------------------------------ Iron Bloom
    /** Where the rose stands, and the way it looks: up and a little back to the one who made it. */
    private static final float BX = 0, BY = 2.45f, BZ = 8.05f, NY = 0.90f, NZ = -0.436f;
    /** Its five rings of petals from the heart outward: how many, how far each opens, how large, how far from the middle. */
    private static final int[] PETALS = {3, 4, 5, 5, 6};
    private static final float[] OPEN = {0.10f, 0.34f, 0.64f, 0.93f, 1.20f}, SIZE = {1.74f, 1.92f, 2.18f, 2.25f, 2.58f}, FROM = {0.145f, 0.22f, 0.29f, 0.35f, 0.39f};

    /** The thrust sends a bud of iron along a line of light; on the spot it opens petal by petal, red-hot at the rims, bursts its heat out as petals of light, cools to steel and comes apart; one leaf stays in the air a little longer. */
    private static void ironBloom(MagicMesh m, float t) {
        if (t >= 70) return;
        m.hold(1); gather(m, t); m.hold(-1);
        thrustLine(m, t);
        m.hold(8);
        float gone = smooth((t - 47) / 12);
        m.sigil(SIGN_IRONVINE, BX, 0.06f, 8, 0, 1, 0, 4.4f, 0.012f * t, 0.05f, clamp((t - 0.5f) / 11), gone, alpha(MINT, 0.95f), alpha(blend(PALE, GLOWING, 0.75f * span(t, 10, 20, 26, 40)), 0.95f));
        if (t > 9) { stem(m, t); rose(m, t); }
        if (t > 21) heat(m, t);
        if (t > 45) lastLeaf(m, t);
        m.hold(-1);
    }

    /** The sword is drawn back: a sheen runs down it and threads of light come in from the foe's side, straight to its point. */
    private static void gather(MagicMesh m, float t) {
        if (t > 11) return;
        sword(IN_IRON, t, 0);
        float x = hx + dx * POINT, y = hy + dy * POINT, z = hz + dz * POINT;
        for (int i = 0; i < 14; i++) {
            float e = (t - 0.6f - i * 0.33f) / 4.8f;
            if (e <= 0 || e >= 1) continue;
            float a = i * 2.4f, far = 1.5f + 0.5f * rnd(i, 1), ox = cos(a) * far, oy = sin(a) * far * 0.8f, oz = 0.5f + 0.9f * rnd(i, 2);
            for (int q = 0; q <= 7; q++) { float g = clamp(e * 1.75f - q * 0.11f), r = 1 - g * g, sag = 0.32f * sin(3.1416f * g) * (i % 2 == 0 ? 1 : -1); m.point(x + (ox - oy * sag) * r, Math.max(0.1f, y + (oy + ox * sag) * r), z + oz * r, 0.045f * (1 - q / 7f) * clamp(q + 0.2f), alpha(i % 2 == 0 ? TEAL : MINT, sin(3.14f * e) * (1 - q / 8f))); }
            m.ribbon(RIBBON, true, 0.7f, -t * 0.05f);
        }
        float on = smooth((t - 1) / 5) * (1 - smooth((t - 8.5f) / 2));
        m.light(x, y, z, 0.55f * on, MINT, 0.8f * on); m.sprite(SPARK, true, x, y, z, 0.34f * on, t * 0.05f, alpha(PALE, on));
    }

    /** The lunge: one straight lance of light from the point of the sword to the spot. */
    private static void thrustLine(MagicMesh m, float t) {
        float e = t - 8.2f, left = (1 - smooth((t - 13) / 8)) * mix(0.45f, 1, beside(m, -0.12f, 1.4f));
        if (e <= 0 || left <= 0) return;
        sword(IN_IRON, t, 0);
        float head = clamp(e / 2.6f), sx = hx + dx * 1.72f, sy = hy + dy * 1.72f, sz = hz + dz * 1.72f;
        for (int k = 0; k < 3; k++) {
            for (int q = 0; q <= 10; q++) { float f = q / 10f * head; m.point(mix(sx, BX, f), mix(sy, BY + 0.2f, f), mix(sz, BZ, f), (k == 0 ? 0.34f : k == 1 ? 0.085f : 0.03f) * (0.35f + 0.65f * sin(3.1f * q / 10f + 0.05f)) * (0.4f + 0.6f * left), alpha(k == 0 ? TEAL : k == 1 ? MINT : WHITE, left * (k == 0 ? 0.7f : k == 1 ? 0.55f : 0.9f))); }
            m.ribbon(k == 0 ? FLAME : k == 1 ? RIBBON : SOFT, true, k == 0 ? 3 : k == 1 ? 2 : 0, k == 2 ? 0.5f : -t * 0.15f);
        }
        float x = mix(sx, BX, head), y = mix(sy, BY + 0.2f, head), z = mix(sz, BZ, head), on = 1 - smooth((t - 11) / 3);
        m.sprite(SPARK, true, x, y, z, 0.6f * on, 0, alpha(PALE, on)); m.light(x, y, z, 0.9f, MINT, 0.7f * on);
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
        for (int q = 0; q <= 9; q++) { float f = q / 9f * up; link(stemX(f), stemY(f) - 0.05f, stemZ(f), (0.20f - 0.065f * f) * (q == 9 && up < 1 ? 0.3f : 1) * (1 - 0.7f * end)); }
        vine(m, 6, hot, 1 - end * end);
        for (int s = 0; s < 2; s++) {                                           // two thinner shoots climb round it
            for (int q = 0; q <= 14; q++) { float f = q / 14f * clamp(up * 1.1f - 0.1f) * 0.93f, a = f * 9 + s * 3.14f, r = 0.25f + 0.36f * (1 - f) * (1 - f); link(stemX(f) + cos(a) * r, stemY(f) - 0.04f, stemZ(f) + sin(a) * r, 0.062f * (1 - 0.5f * f) * (1 - 0.7f * end)); }
            vine(m, 4, hot, 1 - end * end);
        }
        for (int i = 0; i < 5; i++) {
            float a = TAU * (i + 0.5f) / 5, ox = cos(a), q = sin(a), o = ease((t - 12 - 0.3f * i) / 7);
            if (t > 11) lean(m, IronvineModels.LEAF, BX + ox * 0.10f, BY - NZ * q * 0.10f - 0.10f, BZ + NY * q * 0.10f + 0.04f, 0, NY, NZ, ox, -NZ * q, NY * q, mix(0.1f, 1.95f, o), 1.38f * mix(0.4f, 1, o), 0, Math.max(hot * 0.5f, end), end > 0 ? PALE : RED, end * end);
        }
        for (int i = 0; i < 4; i++) {
            float a = 0.6f + i * 1.7f, o = ease((t - 11 - i) / 6), ox = cos(a), oz = sin(a);
            if (o > 0) lean(m, IronvineModels.LEAF, stemX(0) + ox * 0.15f, 0.04f, stemZ(0) + oz * 0.15f, 0, 1, 0, ox, 0, oz, mix(0.2f, 1.12f + 0.12f * (i % 2), o), (1.50f + 0.35f * (i % 2)) * o, 0, end, PALE, end * end);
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
        m.wave(BX, 0.10f, 8, 0, 1, 0, 5.0f, clamp(e * 1.25f), EMBER); m.wave(BX, 0.14f, 8, 0, 1, 0, 3.6f, clamp(e * 1.25f - 0.12f), MINT);
        float fast = clamp(e * 2.4f), thin = (1 - fast) * (1 - fast);
        for (int i = 0, n = m.some(16, 9); i < n && thin > 0; i++) {              // needles of light, all ways at once
            float a = TAU * i / n + 0.3f * rnd(i, 9), up = 0.10f + 1.05f * rnd(i, 10), c = cos(up), ox = cos(a) * c, oy = sin(up), oz = sin(a) * c, r = 0.9f + 3.4f * ease(fast), l = 2.4f * (1 - 0.6f * fast);
for (int q = 0; q <= 3; q++) { float g = q / 3f, b = r - l * (1 - g); m.point(BX + ox * b, cy + oy * b, cz + oz * b, q == 1 ? 0.03f : q == 2 ? 0.055f : 0.002f, alpha(blend(EMBER, i % 3 == 0 ? WHITE : GLOWING, g), thin * g)); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
        float grown = ease(e * 2.8f), out = 1 - smooth((e - 0.25f) / 0.75f);
        for (int ring = 0; ring < 2; ring++) for (int i = 0; i < 7; i++) {         // a second rose, of light alone, opens out of the iron one: seven wide petals low, seven steep ones over them; it grows past it and thins out
            float a = TAU * (i + 0.5f * ring) / 7 + 0.25f * e * (ring == 0 ? 1 : -1), ox = cos(a), oz = sin(a), up = (ring == 0 ? 0.75f : 1.20f) - 0.45f * grown, l = (ring == 0 ? 2.9f : 2.6f) * (0.35f + 0.65f * grown), r0 = (ring == 0 ? 0.45f : 0.20f) + (ring == 0 ? 1.7f : 1.1f) * grown * grown, y0 = cy - 0.15f + 0.9f * grown * grown, w = (ring == 0 ? 0.85f : 0.70f) * (0.4f + 0.6f * grown);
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
        float e = clamp((t - 45) / 14), on = smooth((t - 45) / 3), end = smooth((t - 56) / 5), s = sin(e * 11), x = 0.35f + 0.55f * s * (1 - e * 0.5f), y = 0.07f + 3.1f * (1 - e) * (1 + 0.06f * cos(e * 22)), z = 7.5f + 0.3f * cos(e * 7), roll = 0.75f * cos(e * 11) * (1 - e * e);
        if (end >= 1) return;
        float cr = cos(roll), sr = sin(roll), h = 1.05f * on;
        Props.thing(m, KIT_IRONVINE, IronvineModels.LEAF, x - 0.5f * cr, y - 0.5f * sr, z, cr, sr, 0, 0, 0, 1, h, -9, 99, 0, end, PALE, end * end);
        m.sprite(SOFT, true, x, y, z, 0.55f, 0, alpha(MINT, 0.35f * on * (1 - end)));
    }

    // ------------------------------------------------------------------ Thorn Riposte
    /** Where the three points are when they are out (x, y), how the thrusts climb over the lane, and when they land. */
    private static final float[] TX = {-0.11f, -0.12f, -0.11f}, TY = {1.66f, 0.88f, 1.25f}, RISE = {0.075f, -0.05f, 0.012f}, HIT = {5, 9, 13};

    /** Light runs down the blade and thorns of steel fold out behind it, like on the stem of a rose; then three thrusts: high, low, middle. Each is a straight lance of light with thorns along it, and a star where it ends. */
    private static void riposte(MagicMesh m, float t) {
        if (t >= 24) return;
        sword(IN_RIPOSTE, t, 0);
        sheen(m, (t - 0.2f) / 3.4f, 1 - smooth((t - 4) / 1.5f), MINT); sheen(m, (t - 6) / 1.8f, 1 - smooth((t - 8) / 1.5f), MINT); sheen(m, (t - 10) / 1.8f, 1 - smooth((t - 12) / 1.5f), MINT);
        for (int i = 0; i < 14; i++) {                                            // the thorns on the blade: they lie on it, then rise, one after another from the guard to the point
            float f = i / 13f, out = ease((t - 0.5f - 2.5f * f) / 1.4f), in = smooth((t - 15 - 2.5f * (1 - f)) / 3), l = mix(0.40f, 1.62f, f), a = i * 1.5708f + 0.785f, c = cos(a), s = sin(a), jolt = 0.12f * (span(t, 4.6f, 5, 5, 7) + span(t, 8.6f, 9, 9, 11) + span(t, 12.6f, 13, 13, 15));
            if (out <= 0 || in >= 1) continue;
            lean(m, IronvineModels.THORN, hx + dx * l, hy + dy * l, hz + dz * l, dx, dy, dz, ux * c + wx * s, uy * c + wy * s, uz * c + wz * s, 1.0f * out * (1 - in) + jolt, (1.05f - 0.35f * f) * out * (1 - in), 0, 0.55f * (1 - smooth((t - 1.5f - 2.5f * f) / 3)) + 3 * jolt, PALE, 0);
        }
        for (int i = 0; i < 3; i++) {
            float e = t - HIT[i] + 1.3f, life = i == 2 ? 10 : 6.5f;
            if (e <= 0 || e >= life) continue;
            float u = e / life, left = 1 - u * u, dim = beside(m, TX[i], TY[i]), head = clamp(e / 1.5f), end = i == 2 ? 7.0f : 6.3f, z0 = mix(2.35f, 4.2f, smooth((u - 0.25f) / 0.75f)), z1 = mix(2.6f, end, ease(head)), big = i == 2 ? 1.25f : 1;
            for (int k = 0; k < 3; k++) {                                         // the lance: thick a third of the way, a hair at both ends
                for (int q = 0; q <= 8; q++) { float f = q / 8f, z = mix(z0, z1, f), r = (float) Math.pow(Math.max(0, sin(3.1416f * (0.04f + 0.96f * (float) Math.pow(f, 0.7)))), 0.8) * (k == 0 ? 0.27f : k == 1 ? 0.075f : 0.028f) * big * (0.35f + 0.65f * left); m.point(tx(i, z), ty(i, z), z, r + 0.006f, alpha(k == 0 ? TEAL : k == 1 ? MINT : WHITE, left * dim * (k == 0 ? 0.65f : k == 1 ? 0.55f : 0.9f))); }
                m.ribbon(k == 0 ? FLAME : k == 1 ? RIBBON : SOFT, true, k == 0 ? 2.5f : k == 1 ? 1.5f : 0, k == 2 ? 0.5f : -t * 0.22f);
            }
            for (int q = 0; q < 12; q++) {                                        // thorns stand up along it behind the head, then let go of it
                float z = 2.6f + 0.34f * q, o = ease((e - 0.8f - 0.10f * q) / 1.3f), a = q * 1.5708f + 0.785f, c = cos(a), s = sin(a), l = o * (1 - smooth((u - 0.5f) / 0.5f)), off = 0.03f + 0.22f * smooth((u - 0.35f) / 0.65f);
                if (l <= 0.02f || z > z1) continue;
                lean(m, IronvineModels.THORN, tx(i, z) + c * off, ty(i, z) + s * off, z, 0, 0, 1, c, s, 0, 0.30f + 0.65f * o, 1.25f * l * big, 0, 0.35f + 0.6f * u, PALE, 0);
            }
            float x = tx(i, end), y = ty(i, end), star = mix(0.5f, 1, dim) * clamp((e - 1.1f) / 0.6f) * (1 - smooth((e - 1.6f) / (life - 2.5f)));
            if (star > 0) {
                float go = clamp((e - 1.2f) / (life - 1.8f));
                m.halo(x, y, end, 0.4f, 1.0f * big, alpha(TEAL, 0.55f * star));
                m.sprite(SPARK, true, x, y, end, 0.95f * big * star, 0.3f * i, alpha(WHITE, star)); m.sprite(SPARK, true, x, y, end, 0.6f * big * star, 0.785f + 0.3f * i, alpha(MINT, star));
                for (int q = 0; q < 9; q++) { float a = q * 0.698f + i, c = cos(a), s = sin(a), r = (0.15f + 1.0f * ease(go)) * big, l = 0.45f * (1 - 0.5f * go); m.streak(SPARK, true, x + c * r, y + s * r - 0.4f * go * go, end - 0.2f * go, c * l, s * l, -0.1f, 0.10f, alpha(TEAL, 0), alpha(PALE, 1 - go)); }
            }
        }
    }
    /** How much of a line of light along the lane to draw: whoever looks along it (its own caster) sees all of it on one spot, so less there. */
    private static float beside(MagicMesh m, float x, float y) { float a = m.eye(0) - x, b = m.eye(1) - y; return mix(0.22f, 1, smooth((float) Math.sqrt(a * a + b * b) / Math.max(1, 5 - m.eye(2)) / 0.7f)); }
    private static float tx(int i, float z) { return TX[i] + 0.045f * (z - 2.5f); }
    private static float ty(int i, float z) { return TY[i] + RISE[i] * (z - 2.5f); }

    // ------------------------------------------------------------------ Basket Guard
    private static final int CANES = 5;
    /** They cross at every multiple of this height; leaves sit on the first, third and fourth of them. */
    private static final float CROSS = 0.15f;
    private static final int[] ROW = {1, 3, 4};
    /** The outline of the basket: how wide it is at the height f (0 the ground, 1 the knot over the head). */
    private static float wide(float f, float open) { return 0.98f + 0.62f * sin(3.1416f * Math.min(1, f * 0.93f + 0.06f)) - 0.86f * smooth((f - 0.62f) / 0.38f) + open * (0.25f + 1.75f * f * f); }
    private static float tall(float f, float open) { return 2.78f * f * (1 - 0.30f * open * f); }

    /** How much of a vine is lead: from the guard of the sword up to the knot over the head. */
    private static final float LEAD = 0.34f;

    /** Vines of iron shoot out of the ring guard of the sword, rise over the head like a fountain and come down on all sides, half of them winding one way and half the other: the same guard, woven round the one who holds it. Where they cross a leaf of steel opens. They let go of the sword and root; at the end the basket springs open like a flower and sinks. */
    private static void basket(MagicMesh m, float t) {
        if (t >= 44) return;
        float open = ease((t - 34) / 7), spring = open + 0.10f * sin(3.1416f * clamp((t - 34) / 7)) * (t > 34 ? 1 : 0), end = smooth((t - 36.5f) / 7), tight = 1 - 0.035f * span(t, 11, 12, 12.5f, 16);
        sword(IN_BASKET, t, 0);
        float gx = hx + dx * GUARD, gy = hy + dy * GUARD, gz = hz + dz * GUARD, let = smooth((t - 12.5f) / 3.5f);
        float bud0 = span(t, 0.2f, 2.5f, 5, 9);
        m.light(gx, gy, gz, 0.6f * bud0, MINT, 0.7f * bud0);
        for (int i = 0; i < 6; i++) {                                             // the ring itself wakes: short shoots stand up from it before the vines go
            float a = i * 1.047f, up = ease((t - 0.3f - 0.25f * i) / 2.2f) * (1 - smooth((t - 7.5f) / 3)), c = cos(a), s = sin(a), ox = ux * c + wx * s, oy = uy * c + wy * s, oz = uz * c + wz * s;
            if (up > 0.02f) lean(m, IronvineModels.LEAF, gx + ox * 0.19f, gy + oy * 0.19f, gz + oz * 0.19f, dx, dy, dz, ox, oy, oz, 0.35f + 0.6f * up, 0.44f * up, 0, 0.35f * bud0, PALE, 0);
        }
        for (int s = 0; s < 2; s++) for (int i = 0; i < CANES; i++) {
            float up = clamp((t - 1.4f - 0.22f * i - 0.12f * s) / 8.6f), a0 = cane(s, i, 1);
            up = mix(up, smooth(up), 0.5f);
            if (up <= 0 || end >= 1) continue;
            float from = LEAD * let, px = cos(a0) * wide(1, spring), py = tall(1, spring), pz = sin(a0) * wide(1, spring), out = 0.35f + 0.25f * rnd(i, s);
            if (up <= from + 0.01f) continue;
            for (int q = 0; q <= 16; q++) {
                float g = mix(from, up, q / 16f), thin = (q == 16 && up < 1 ? 0.3f : 1) * (1 - 0.8f * end);
                if (g < LEAD) {                                                   // out of the guard, up and over
                    float f = g / LEAD, k = 1 - f, b0 = k * k * k, b1 = 3 * k * k * f, b2 = 3 * k * f * f, b3 = f * f * f;
                    link(b0 * gx + b1 * (gx + cos(a0) * out - 0.10f) + b2 * (px - cos(a0) * 0.30f) + b3 * px, b0 * gy + b1 * (gy + 0.75f) + b2 * (py + 0.42f) + b3 * py, b0 * gz + b1 * (gz + sin(a0) * out + 0.12f) + b2 * (pz - sin(a0) * 0.30f) + b3 * pz, (0.028f + 0.014f * f) * thin * (1 - 0.9f * let * k));
                } else { float f = 1 - (g - LEAD) / (1 - LEAD), a = cane(s, i, f * (1 - 0.45f * open)), r = wide(f, spring) * tight + weave(f, s) * 0.055f; link(cos(a) * r, tall(f, spring) - 0.9f * end * end, sin(a) * r, (0.060f - 0.018f * f) * thin); }
            }
            int n = links - 1; float ex = vx[n], ey = vy[n], ez = vz[n];
            for (int q = 6; q < 15 && end < 0.7f; q += 4) {                       // thorns, as on the guard
                float a = q * 2.4f + i, c = cos(a), d = sin(a), y = 0.35f, l = 0.17f * (1 - end) * clamp((n - q) * 0.5f);
                if (l > 0.02f) FlowParts.thorn(m, vx[q], vy[q], vz[q], c * l, y * l, d * l, 0.036f, 0xFF2A4644, 0xFFC4DCD6);
            }
            iron(m, 3, 1 - end);
            if (up < 1) m.sprite(SOFT, true, ex, ey, ez, 0.13f, 0, alpha(MINT, 0.9f));
            float land = (t - 10 - 0.22f * i - 0.12f * s) / 6;                    // it goes into the earth
            if (land > 0 && land < 1 && (s == 0 || i == 0)) { float a = cane(s, i, 0), r = wide(0, 0), h = 0.30f * sin(3.1416f * land); Props.thing(m, KIT_IRONVINE, IronvineModels.CLOD, cos(a) * (r + 0.14f), h - 0.10f, sin(a) * (r + 0.14f), 0, 1, 0, sin(a), 0, -cos(a), 0.8f * (1 - land), -9, 99, 0, 0, PALE, 0); }
        }
        for (int row = 1; row <= 3; row++) for (int i = 0; i < CANES; i++) {      // the leaves at the crossings, from the top down, as the vines pass
            float f = ROW[row - 1] * CROSS, a = cane(0, i, f * (1 - 0.45f * open)), in = clamp((t - 7.4f - 1.6f * (3 - row) - 0.3f * i) / 3), r = wide(f, spring) * tight + 0.05f, c = cos(a), d = sin(a), pop = ease(in) + 0.25f * sin(3.1416f * in) * (1 - in);
            if (in <= 0 || end >= 1) continue;
            float flash = span(t, 11.2f, 12.2f, 12.5f, 17);
            lean(m, IronvineModels.LEAF, c * r, tall(f, spring) - 0.9f * end * end, d * r, 0, 1, 0, c, 0, d, 0.30f + 0.35f * pop + 0.4f * spring, (d > 0.7f && row < 3 ? 0.30f : 0.58f) * pop, 0, Math.max(0.75f * flash, end), PALE, end * end);
            float glint = 1 - Math.abs(frac((t - 13) * 0.045f - i / (float) CANES - row * 0.1f) - 0.5f) * 14;                 // a glint goes round it while it stands
            if (flash > 0.02f || glint > 0) m.sprite(SPARK, true, c * (r + 0.12f), tall(f, spring) + 0.12f, d * (r + 0.12f), 0.22f * Math.max(flash, t > 13 && t < 34 ? glint * 0.8f : 0), 0.2f, alpha(WHITE, 0.95f));
        }
        float bud = ease((t - 5.5f) / 3.5f) * (1 - smooth((t - 33.5f) / 2.5f));
        if (bud > 0) Props.thing(m, KIT_IRONVINE, IronvineModels.RIVET, 0, tall(1, 0) - 0.10f, 0, 0, 0, 1, -1, 0, 0, 1.15f * bud, -9, 99, 0, 0.7f * span(t, 11, 12, 12.5f, 17), PALE, 0);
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

    /** The ground opens in three lines across the path and bars of iron grow out of it like shoots; they bend into arches and diamonds fill them from below: three panels of a garden trellis. The blade goes through each, a bright cut runs over it and its diamonds fall apart. It is drawn round the runner, so the panels come towards them. */
    private static void trellis(MagicMesh m, float t) {
        if (t >= 30) return;
        float run = ran(t);
        float kick = (t - 6.6f) / 6;
        if (kick > 0 && kick < 1) for (int i = 0; i < 6; i++) { float a = -2.6f + 0.42f * i, v = 0.5f + 0.9f * rnd(i, 3), y = 1.5f * kick - 1.7f * kick * kick; if (y > -0.05f) Props.thing(m, KIT_IRONVINE, IronvineModels.CLOD, cos(a) * v * kick * 1.6f, y, sin(a) * v * kick * 1.6f - run, cos(i + 5 * kick), sin(i + 5 * kick), 0, -sin(i + 5 * kick), cos(i + 5 * kick), 0, 0.7f * (1 - 0.5f * kick), -9, 99, 0, 0, PALE, 0); }      // the foot pushes off
        float wind = span(t, 7, 8.5f, 14, 20);
        if (wind > 0) for (int i = 0; i < 7; i++) {                              // the air behind them, drawn out straight
            float a = i * 0.898f + 0.4f, w0 = 0.42f + 0.22f * (i % 3), l = Math.min(run, 3.2f + 1.6f * rnd(i, 1));
            for (int q = 0; q <= 5; q++) { float f = q / 5f; m.point(cos(a) * w0, 1.05f + sin(a) * w0 * 1.2f, 0.4f - l * f, 0.07f * (1 - 0.7f * f), alpha(i % 3 == 0 ? STEEL : i % 3 == 1 ? MINT : TEAL, 0.8f * wind * (1 - f) * clamp(f * 6 + 0.15f))); }
            m.ribbon(RIBBON, true, 1.5f, -t * 0.14f);
        }
        float tip = span(t, 7.5f, 8.5f, 14, 16) * beside(m, -0.1f, 1.35f);
        if (tip > 0) { m.sprite(SPARK, true, -0.10f, 1.35f, 2.5f, 0.6f * Math.min(1, tip * 1.5f), 0.1f * t, alpha(PALE, tip)); for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 2; k++) { for (int q = 0; q <= 6; q++) { float f = q / 6f; m.point(-0.10f + s * 0.95f * (float) Math.pow(f, 0.7) * (k == 0 ? 1 : 0.35f), 1.35f + (k == 0 ? 0 : s) * 0.95f * (float) Math.pow(f, 0.7), 2.55f - 2.1f * f, 0.075f * (1 - f) + 0.01f, alpha(k == 0 ? PALE : MINT, tip * (1 - f))); } m.ribbon(RIBBON, true, 1, -t * 0.2f); } }
        for (int p = 0; p < 3; p++) {
            float z = PANEL[p] - run, t0 = 0.3f + 0.9f * p, up = smooth((t - t0 - 1.0f) / 4.2f), e = t - THROUGH[p], rise = 3.12f * up, burn = clamp((e - 3) / 8), soil = ease((t - t0) / 2.2f) * (1 - burn);
            if (soil <= 0 || burn >= 1) continue;
            for (int i = 0; i < 6; i++) {                                       // the soil bursts along a line and lies open at the foot of the bars
                float x = -1.25f + 0.5f * i, o = ease((t - t0 - 0.25f * Math.abs(i - 2.5f)) / 2) * (1 - burn), side = i % 2 == 0 ? 0.13f : -0.13f, l = side > 0 ? 0.42f : -0.42f, c = (float) Math.sqrt(1 - l * l);
                if (o > 0.02f) Props.thing(m, KIT_IRONVINE, IronvineModels.CLOD, x, -0.12f + 0.15f * o + 0.10f * sin(3.1416f * clamp((t - t0) / 4)), z + side, 0, c, l, 1, 0, 0, 1.05f * o, -9, 99, 0, 0, PALE, 0);
            }
            float crack = span(t, t0, t0 + 1.8f, t0 + 4, t0 + 7);
            if (crack > 0) for (int k = 0; k < 2; k++) {
                for (int q = 0; q <= 8; q++) { float f = q / 4f - 1; m.point(1.45f * soil * f, 0.07f, z + 0.05f * sin(q * 2.3f + p), (k == 0 ? 0.24f : 0.05f) * (1 - f * f) + 0.004f, alpha(k == 0 ? MINT : WHITE, crack)); }
                m.blade(k == 0 ? FLAME : SOFT, true, k == 0 ? 2 : 0, k == 0 ? -t * 0.06f : 0.5f, 0, 0, 1);
            }
            if (up > 0) Props.thing(m, KIT_IRONVINE, IronvineModels.FRAME, 0, 0, z, 0, 1, 0, 1, 0, 0, 1, -9, up < 1 ? rise : 99, 0, Math.max(0.55f * span(e, -0.6f, 0.2f, 1, 4), burn), PALE, burn);
            for (int i = 0; i < 9; i++) cell(m, p, i, e, up >= 1 ? 1 : ease((rise - 0.45f - 0.75f * (i / 3)) / 0.75f), z);
            float shoot = span(t, t0 + 1, t0 + 2, t0 + 4, t0 + 6.5f);
            if (shoot > 0) for (int s = -1; s <= 1; s += 2) { float x = s * 1.05f, top = Math.min(rise, 2.35f); for (int q = 0; q <= 5; q++) { float f = q / 5f; m.point(x, top * f, z, 0.09f * (float) Math.sqrt(Math.max(0, f * (1.04f - f) * 4)) + 0.004f, alpha(MINT, shoot * f)); } m.ribbon(RIBBON, true, 1.5f, -t * 0.12f); }
            float cut = clamp((e + 0.5f) / 1.0f), fade = 1 - smooth((e - 0.6f) / 6);
            if (cut > 0 && fade > 0) for (int k = 0; k < 2; k++) for (int c = 0; c < 2; c++) {          // the cut: two crossing strokes
                for (int q = 0; q <= 7; q++) { float f = q / 7f * cut, x = mix(-1.35f, 1.35f, f) * (c == 0 ? 1 : -1); m.point(x, 0.55f + 1.95f * f + 0.22f * sin(3.1416f * f), z + 0.06f, (k == 0 ? 0.17f : 0.045f) * sin(3.1416f * (0.04f + 0.92f * f)) * (0.4f + 0.6f * fade), alpha(k == 0 ? MINT : WHITE, fade)); }
                m.ribbon(RIBBON, true, 1.4f, -t * 0.1f);
            }
        }
    }

    /** One diamond of a panel; cut loose, it is thrown aside, turns over, falls and goes out as light. */
    private static void cell(MagicMesh m, int p, int i, float e, float in, float z) {
        int c = i % 3 - 1, r = i / 3;
        float x = 0.67f * c, y = 0.47f + 0.80f * r;
        float u = clamp((e - 0.1f - 0.12f * r) / 13), s = u * 13;
        if (u >= 1) return;
        if (u <= 0) { if (in > 0.02f) Props.thing(m, KIT_IRONVINE, IronvineModels.CELL, x, y - 0.35f * (1 - in), z, 0, 1, 0, 1, 0, 0, in, -9, 99, 0, 0.7f * (1 - in), PALE, 0); return; }
        float vx = 0.10f * c + 0.09f * (rnd(i, p) - 0.5f), vy = 0.10f + 0.09f * rnd(i, p + 4), vz = 0.10f + 0.10f * rnd(i, p + 8), g = 0.030f, px = x + vx * s, py = Math.max(0.12f, y + vy * s - g * s * s), pz = z + vz * s;
        float a = (rnd(i, p + 12) - 0.5f) * 0.55f * s, b = (0.10f + 0.14f * rnd(i, p + 16)) * s, ca = cos(a), sa = sin(a), cb = cos(b), sb = sin(b);
        Props.thing(m, KIT_IRONVINE, IronvineModels.CELL, px, py, pz, -sa * cb, ca * cb, sb, ca, sa, 0, 1 - 0.25f * u, -9, 99, 0, clamp(0.25f + u * 1.1f), PALE, u * u);
        m.sprite(SPARK, true, px, py, pz, 0.35f * (1 - u), a, alpha(MINT, 0.8f * (1 - u)));
    }

    // ------------------------------------------------------------------ Garden Shears
    private static final float SY = 1.28f, SZ = 1.75f;
    /** A bud closes round the blade of the sword and swells; a seam of light runs down it and it splits into two leaf blades as long as a man, with a flower for a rivet and five small leaves folded back. They open slowly and wide, and snap shut; the cut goes on through the air. */
    private static void shears(MagicMesh m, float t) {
        if (t >= 34) return;
        float grow = ease((t - 0.3f) / 4.6f), wide = -0.055f + 0.955f * smooth((t - 4.6f) / 5.6f), shut = clamp((t - 10.8f) / 1.2f), open = mix(wide, -0.055f, shut * shut) + 0.035f * sin((t - 12) * 2.1f) * (t > 12 ? (float) Math.exp(-(t - 12) * 0.45f) : 0), gone = clamp((t - 21) / 11);
        float roll = -0.52f, nx = -sin(roll), ny = cos(roll);                      // the plane of the cut leans a little, so it is seen from the hand and from the side
        sword(IN_GARDEN, t, 0);
        float free = smooth((t - 4.2f) / 2.6f), CX = mix(hx + dx * 0.62f, 0, free), CY = mix(hy + dy * 0.62f, SY, free), CZ = mix(hz + dz * 0.62f, SZ, free);      // it leaves the sword as it splits
        if (grow > 0 && gone < 1) {
            for (int s = -1; s <= 1; s += 2) {
                float a = open * s, dx = -sin(a) * ny, dy = -sin(a) * -nx, dz = cos(a), lift = 0.035f * s;      // s = 1 opens to the right hand
                float sx = dy * 0 - dz * ny, sy = dz * nx - dx * 0, sz = dx * ny - dy * nx;
                float hot = Math.max(1 - smooth((t - 2) / 5), Math.max(0.55f * span(t, 11, 12, 12.6f, 18), gone * 1.6f));
                Props.thing(m, KIT_IRONVINE, s > 0 ? IronvineModels.SHEAR_R : IronvineModels.SHEAR_L, CX + nx * lift, CY + ny * lift, CZ, dx, dy, dz, sx, sy, sz, 1.16f * grow, -1.7f * smooth((t - 4.8f) / 3) - 0.02f, 99, 0, hot, PALE, gone * gone);
            }
            Props.thing(m, KIT_IRONVINE, IronvineModels.RIVET, CX, CY, CZ, 0, 0, 1, -ny, nx, 0, 1.15f * grow, -9, 99, 0, gone, PALE, gone * gone);
            for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + 0.3f, back = smooth((t - 4.4f - 0.25f * i) / 3); lean(m, IronvineModels.LEAF, CX, CY, CZ - 0.05f, 0, 0, 1, cos(a), sin(a), 0, mix(0.13f, 2.15f, back), 0.95f * grow, 0, Math.max(0.5f * (1 - smooth((t - 2) / 3)), gone), PALE, gone * gone); }      // the leaves of the bud lie on it and fold back
        }
        float seam = span(t, 2.8f, 4.6f, 5.5f, 8.5f);
        if (seam > 0) for (int k = 0; k < 2; k++) {                               // the seam it splits along
            for (int q = 0; q <= 8; q++) { float f = q / 8f, l = 3.35f * f * smooth((t - 2.6f) / 2); m.point(CX, CY + 0.10f, CZ + l, (k == 0 ? 0.17f : 0.035f) * sin(3.1416f * (0.04f + 0.92f * f)) * seam, alpha(k == 0 ? TEAL : PALE, seam)); }
            m.ribbon(k == 0 ? FLAME : SOFT, true, k == 0 ? 2 : 0, k == 0 ? -t * 0.15f : 0.5f);
        }
        float glint = smooth((t - 6) / 3) * (1 - shut);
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

    /** A sheen gathers at the point, the blade goes into the ground and splits it; a furrow runs off to every foe, the earth thrown up on both sides with an iron runner in it, the ground swells and cracks under them, and below every foe a slender twisted spike shoots up and puts out its leaves. */
    private static void runner(MagicMesh m, float t) {
        if (t >= 46) return;
        float stab = (t - 5.6f) / 8, gash = 0.8f * smooth((t - 0.4f) / 2) * (1 - smooth((t - 5) / 2)) + span(t, 5.4f, 6.6f, 14, 26), shut = smooth((t - 33) / 8);
        if (gash > 0) m.sign(CRACK, true, EX, 0.05f, EZ, 0, 1, 0, 1.0f * ease((t - 0.4f) / 3.5f) + 0.15f * ease((t - 5.4f) / 3), 0.5f, alpha(blend(MINT, PALE, clamp((t - 4) / 2)), 0.9f * clamp(gash)));
        if (t > 0.6f) for (int i = 0; i < 7; i++) {                              // clods stand round the blade like a molehill
            float a = i * 0.898f + 0.2f, o = (0.62f * ease((t - 0.6f - 0.35f * i) / 2.2f) + 0.38f * ease((t - 5.4f - 0.1f * i) / 1.6f)) * (1 - shut), c = cos(a), s = sin(a), hop = 0.45f * sin(3.1416f * clamp((t - 5.5f) / 4)) * rnd(i, 2) + (t < 5.5f ? 0.035f * Math.abs(sin(t * 4 + i * 1.7f)) * smooth((t - 1) / 3) : 0);
            float split = smooth((t - 5.2f) / 1), heap = mix(0.32f * rnd(i, 5), 0.17f + 0.16f * o, split);      // first a heap, then the blade parts it
            if (o > 0.02f) Props.thing(m, KIT_IRONVINE, IronvineModels.CLOD, EX + c * heap, -0.10f + 0.13f * o + hop + 0.16f * (0.34f - heap) * (1 - split) * 3 * o, EZ + s * heap, c * 0.5f, 0.866f, s * 0.5f, s, 0, -c, (0.9f + 0.75f * (1 - split)) * o, -9, 99, 0, 0, PALE, 0);
        }
        if (stab > 0 && stab < 1) m.sprite(SPARK, true, EX, 0.12f, EZ, 0.7f * (1 - stab) * (1 - stab), 0, alpha(PALE, 1 - stab));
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
        for (int q = 0, c = Math.max(8, m.some(18, 8)); q <= c; q++) {            // the furrow: earth thrown up to both sides of a dark cut
            float f = q / (float) c * head, b = creep(f) * side, late = (head - f) * l, up = smooth(late * 1.1f + 0.05f) * (1 - 0.25f * smooth(late * 0.3f)) * (1 - end) * clamp(f * 10 + 0.25f), x0 = EX + dx * f + sx * b, z0 = EZ + dz * f + sz * b;
            for (int k = 0; k < 7; k++) { float v = k / 3f - 1, h = k == 3 ? 0.02f : k == 2 || k == 4 ? 0.12f : k == 1 || k == 5 ? 0.09f + 0.11f * rnd(q * 7 + k, i + 9) : 0, w = (0.34f + 0.16f * rnd(q * 3 + (k < 3 ? 0 : 1), i + 21)) * v * (0.35f + 0.65f * up); m.node(x0 + sx * w, y * f + 0.015f + h * up, z0 + sz * w, 0.379f + 0.117f * k / 6, 0.254f + 0.117f * tri(f * l * 1.7f), alpha(k == 3 ? 0xFF55504C : k == 2 || k == 4 ? 0xFF8C8680 : blend(0xFFC8C0B8, 0xFFFFFFFF, rnd(q * 7 + k, 3)), k == 0 || k == 6 ? 0.55f * up : up > 0.02f ? 1 : 0)); }
        }
        m.net(KIT_IRONVINE, false, 7);
        for (int k = 0; k < 2; k++) {                                            // light in it, running ahead
            for (int q = 0; q <= 10; q++) { float f = head * q / 10f, b = creep(f) * side; m.point(EX + dx * f + sx * b, y * f + 0.07f, EZ + dz * f + sz * b, k == 0 ? 0.30f : 0.028f, alpha(k == 0 ? TEAL : PALE, (1 - end) * (k == 0 ? 0.55f : 0.7f) * (head < 1 ? 0.25f + 0.75f * (float) Math.pow(q / 10f, 2) : 1 - 0.75f * smooth((t - 14) / 8)))); }
            m.ribbon(k == 0 ? FLAME : RIBBON, true, l * 0.5f, -t * 0.1f);
        }
        for (int q = 0, c = m.some(Math.min(6, (int) (l * 1.2f)), 5); q < c; q++) {      // the earth lifts over it and sinks back
            float f = (q + 0.6f) / c, late = (head - f) * 9, b = creep(f) * side + (q % 2 == 0 ? 0.16f : -0.16f), up = smooth(late * 1.6f) * (1 - 0.55f * smooth(late * 0.25f)) * (1 - end), a = q * 2.1f + i, r = 0.28f * up, ca = cos(a), sa = sin(a), tip = (q % 2 == 0 ? 0.45f : -0.45f);
            if (up <= 0.02f) continue;
            float ux = sx * tip, uz = sz * tip, uy = (float) Math.sqrt(1 - tip * tip), hx = ca, hz = sa, hy = -(ux * ca + uz * sa) / uy, hl = 1 / len(hx, hy, hz);
            Props.thing(m, KIT_IRONVINE, IronvineModels.CLOD, EX + dx * f + sx * b, y * f - 0.13f + 0.17f * up, EZ + dz * f + sz * b, ux, uy, uz, hx * hl, hy * hl, hz * hl, 0.75f + 1.1f * r, -9, 99, 0, 0, PALE, 0);
        }
        if (head < 1) m.sprite(SPARK, true, EX + dx * head + sx * creep(head) * side, y * head + 0.14f, EZ + dz * head + sz * creep(head) * side, 0.26f, t * 0.2f, alpha(PALE, 1));
        float swell = smooth((t - 9) / 4) * (1 - smooth((t - 34) / 8)), glow = span(t, 9.5f, 12.8f, 14, 22);      // the ground swells under them and cracks
        if (glow > 0) m.sign(CRACK, true, x, y + 0.06f, z, 0, 1, 0, 1.0f * smooth((t - 9) / 3.5f), i * 1.3f, alpha(PALE, glow));
        if (swell > 0.02f) for (int q = 0; q < 5; q++) { float a = q * 1.257f + i, c = cos(a), s = sin(a), r = 0.24f + 0.16f * swell + 0.12f * smooth((t - 13.2f) / 1.5f); Props.thing(m, KIT_IRONVINE, IronvineModels.CLOD, x + c * r, y - 0.13f + 0.20f * swell + (t < 13.4f ? 0.015f * sin(t * 5 + q) * swell : 0), z + s * r, c * 0.42f, 0.9075f, s * 0.42f, s, 0, -c, 1.0f * swell, -9, 99, 0, 0, PALE, 0); }
        float e = t - 13.2f;
        if (e <= 0) return;
        float up = ease(e / 2.2f), over = 1 + 0.08f * sin(3.1416f * clamp(e / 4)), sink = 3.6f * end * end, big = (i == 0 ? 1.5f : 1.36f) * over, turn = 2.2f * (1 - ease(e / 7)) + i * 1.3f, h = 2.35f * big * (up - 1) - sink, f = clamp(1 - e / 9), lx = 0.13f * (i - 1) + (i == 1 ? 0.06f : 0), ly = (float) Math.sqrt(1 - lx * lx);
        float c = cos(turn), s = sin(turn);                                       // it screws itself up out of the ground
        Props.thing(m, KIT_IRONVINE, IronvineModels.SPIKE, x + lx * h, y + h, z, lx, ly, 0, c * ly, -c * lx, s, big, -h / big, 99, 0, 0.8f * f * f, PALE, 0);
        if (f > 0) {
            for (int k = 0; k < 2; k++) m.streak(k == 0 ? FLAME : RIBBON, true, x, y + 0.05f, z, lx * 3.6f, 3.7f * up, 0, (k == 0 ? 0.50f : 0.05f) * f, alpha(k == 0 ? TEAL : WHITE, f), alpha(MINT, 0));
            m.sprite(SPARK, true, x + lx * 3.2f, y + 3.3f * up, z, 0.5f * f * f, 0, alpha(PALE, f)); 
            for (int q = 0; q < 3; q++) { float a = q * 2.094f + i, r = 0.2f + 0.16f * e, w = y + 0.25f + 0.34f * e - 0.045f * e * e; if (w > y) Props.thing(m, KIT_IRONVINE, IronvineModels.CLOD, x + cos(a) * r, w, z + sin(a) * r, cos(a + e * 0.4f), sin(a + e * 0.4f), 0, -sin(a + e * 0.4f), cos(a + e * 0.4f), 0, 0.62f * clamp(f * 3), -9, 99, 0, 0, PALE, 0); }
        }
    }
    private static float creep(float f) { return sin(f * 8.5f) * sin(3.1416f * f); }

    // ------------------------------------------------------------------ Wreath of Blades
    /** How far out the wreath is. */
    private static float reach(float t) { return t < 19 ? mix(0.75f, 4.0f, ease((t - 4) / 5.2f)) : mix(4.0f, 1.15f, smooth((t - 19) / 9)); }

    /** Leaves of steel stand up all along the blade; in one turn on the spot it throws them off, one after another from the point to the guard, and each finds its place in a wide laurel wreath that closes behind the sweep. It stands still while its leaves flash one after another, and comes home turning the other way; it closes round them and burns away leaf by leaf. */
    private static void wreath(MagicMesh m, float t) {
        if (t >= 42) return;
        float grow = smooth((t - 4.5f) / 3), r = reach(t), y = 1.02f + 0.10f * sin(t * 0.25f) * clamp((t - 9) / 3) + 0.35f * smooth((t - 25) / 7), home = smooth((t - 19) / 3) * (1 - smooth((t - 25.5f) / 4.5f));
        float turn = 0.70f + 0.02f * t - 5.2f * smooth((t - 19) / 9.5f), end = clamp((t - 30) / 11), size = grow * mix(0.36f, 1.0f, smooth((r - 0.7f) / 3.2f)), speed = home;
        int n = 15;
        sword(IN_WREATH, t, whirl(t));
        float shut = clamp((t - 4.8f) / 4.7f);
        if (end < 1 && shut > 0) {
            for (int q = 0; q <= 26; q++) { float a = turn - TAU * shut * q / 26; link(cos(a) * r, y + 0.03f * size * sin(a * n), sin(a) * r, 0.055f * size * (1 - end) * (shut < 1 ? clamp((26 - q) * 0.25f + 0.1f) : 1) + 0.004f); }
            iron(m, 4, 1 - end);
        }
        for (int i = 0; i < n * 2; i++) {
            int k = i / 2, s = i % 2 == 0 ? 1 : -1;
            float free = 3.5f + 4.4f * (k + 0.25f * (s + 1)) / n, go = clamp((t - free) / 2.1f);
            if (go < 1 && !peel(m, t, i, k, s, n, turn, y, free, go)) continue;
            float a = turn - TAU * (k + 0.5f - 0.25f * s) / n, u = clamp((t - 30 - 5.5f * k / n) / 5), c = cos(a), d = sin(a);
            if (u >= 1) continue;
            float flash = 1 - clamp(Math.abs(t - 10.2f - 6.2f * k / n) / 1.5f), fall = 0.5f * u * u;      // they flash one after the other, all the way round
            float px = c * r, pz = d * r, tx = -d, tz = c, ox = c * (s > 0 ? 0.85f : -0.30f), oy = s > 0 ? 0.18f : 0.55f, oz = d * (s > 0 ? 0.85f : -0.30f);      // each leaf lies along the wreath and spreads out (one outward, one up and in)
            float ux = tx * 0.80f + ox * 0.6f, uy = oy * 0.6f, uz = tz * 0.80f + oz * 0.6f, l = 1 / len(ux, uy, uz); ux *= l; uy *= l; uz *= l;
            float sx = uz, sy = 0, sz = -ux, sl = 1 / Math.max(1e-4f, len(sx, sy, sz)); sx *= sl; sz *= sl;
            Props.thing(m, KIT_IRONVINE, IronvineModels.LEAF, px, y - fall, pz, ux, uy, uz, sx, sy, sz, (1.22f + 0.25f * flash) * size * (1 - 0.3f * u), -9, 99, 0, Math.max(Math.max(0.85f * flash, 0.35f * speed), u * 1.4f), PALE, u * u);
            if (s > 0 && flash > 0) m.sprite(SPARK, true, px + ux * 0.6f + ox * 0.2f, y + 0.12f, pz + uz * 0.6f + oz * 0.2f, 0.6f * flash, 0.2f, alpha(PALE, flash));
            if (s > 0 && u > 0) m.sprite(SPARK, true, px, y + 0.7f * u, pz, 0.4f * sin(3.1416f * u), 0, alpha(MINT, 1 - u));
        }
        sweep(m, t);
        if (speed > 0.02f) {                                                       // what it cuts: light drawn out behind the turning leaves
            float way = 1;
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

    /** How far the body has turned on the spot, as in wreath_of_blades.py (degrees). */
    private static float whirl(float t) { return -20 * smooth(t / 3.5f) + 380 * smooth((t - 3.5f) / 6.5f) - 360 * smooth((t - 18.3f) / 7.2f); }

    /** A leaf before it has its place in the wreath: it sprouts on the blade, is thrown off and flies on round the way the blade turns. True once it has arrived. */
    private static boolean peel(MagicMesh m, float t, int i, int k, int s, int n, float turn, float y, float free, float go) {
        if (go >= 1) return true;
        float born = ease((t - 0.3f - 1.9f * (1 - k / (n - 1f))) / 1.3f), l = 1.66f - 1.24f * (k + 0.25f * (s + 1)) / n;
        if (born <= 0) return false;
        sword(IN_WREATH, Math.min(t, free), whirl(Math.min(t, free)));
        float px = hx + dx * l, py = hy + dy * l, pz = hz + dz * l, sy = s * (0.9f + 0.1f * (i % 3)), ox = wx * sy, oy = wy * sy, oz = wz * sy;      // they stand on both edges, like on a sprig
        if (go <= 0) { lean(m, IronvineModels.LEAF, px, py, pz, dx, dy, dz, ox, oy, oz, 0.25f + 0.45f * born, 0.46f * born, 0, Math.max(0.8f * (1 - smooth((t - 1) / 3)), 0.8f * clamp(1 - (free - t) * 1.2f)), PALE, 0); return false; }
        float a0 = (float) Math.atan2(pz, px), a1 = turn - TAU * (k + 0.5f - 0.25f * s) / n, d = frac((a0 - a1) / TAU) * TAU, r0 = (float) Math.sqrt(px * px + pz * pz);
        if (d > 5.6f) d -= TAU;
        for (int q = 0; q <= 7; q++) { float g = ease(Math.max(0, go * (1 - q * 0.10f) - 0.03f)), a = a1 + d * (1 - g), r = mix(r0, 4, g); m.point(cos(a) * r, mix(py, y, g), sin(a) * r, 0.085f * sin(3.1416f * (0.03f + 0.94f * (float) Math.sqrt(q / 7f))), alpha(q < 3 ? PALE : MINT, 0.85f * (1 - go * go) * (1 - q / 7f))); }
        m.ribbon(RIBBON, true, 0.8f, -t * 0.1f);
        float g = ease(go), a = a1 + d * (1 - g), r = mix(r0, 4, g), c = cos(a), z = sin(a), roll = 6.3f * go * (1 - go);
        lean(m, IronvineModels.LEAF, c * r, mix(py, y, g), z * r, z * 0.8f + c * 0.6f, 0, -c * 0.8f + z * 0.6f, cos(roll) * (z * 0.6f - c * 0.8f), sin(roll), cos(roll) * (-c * 0.6f - z * 0.8f), 0.2f, mix(0.46f, 1.22f, g), 0, 0.75f * (1 - g), PALE, 0);
        return false;
    }

    /** The light the blade leaves behind it in its turn. */
    private static void sweep(MagicMesh m, float t) {
        float on = span(t, 3.8f, 5, 8.5f, 11.5f) + span(t, 18.8f, 20.5f, 23.5f, 26.5f);
        if (on <= 0) return;
        for (int k = 0; k < 3; k++) {
            for (int q = 0; q <= 12; q++) { float f = q / 12f, b = t - 2.4f * f, l = k == 0 ? 1.35f : k == 1 ? 1.72f : 1.80f, o = 0.25f * f; sword(IN_WREATH, b, whirl(b)); m.point(hx + dx * (l + o), hy + dy * l, hz + dz * (l + o), (k == 0 ? 0.42f : k == 1 ? 0.13f : 0.04f) * (1 - f) + 0.004f, alpha(k == 0 ? TEAL : k == 1 ? MINT : WHITE, on * (1 - f) * clamp(f * 5 + 0.3f))); }
            m.ribbon(k == 0 ? FLAME : k == 1 ? RIBBON : SOFT, true, k == 2 ? 0 : 1.2f, k == 2 ? 0.5f : -t * 0.1f);
        }
    }
}
