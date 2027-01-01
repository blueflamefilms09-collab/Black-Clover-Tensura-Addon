package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Transmutation Magic: one substance becomes another while you watch. Stone turns to brass and to jade; for Flowering everything turns to flowers, for Quagmire the ground turns to sand. */
final class TransmutationFlow implements FlowTrio {
    static final int METAL = 0, FLOWERS = 1, SAND = 2;
    private static final int[] DARK = {0xFF3E3C46, 0xFF7C4A10, 0xFF157A74, 0xFF343A4A}, LIGHT = {0xFFA5A2AE, 0xFFFFE394, 0xFFB4FFF0, 0xFFDDE4F2};
    private static final int STONE = 0, BRASS = 1, JADE = 2, IRON = 3, TEAL = 0xFF7AF0D8, GOLD = 0xFFFFD36A, ROSE = 0xFFFF9AD0, WHITE = 0xFFFFFFFF, DUNE = 0xFF9C6F35, DUST = 0xFFF4DCA2;
    private final int look;
    TransmutationFlow(int look) { this.look = look; }

    /** A lump of matter on its way from one substance to the next: {@code stage} 0 stone, 1 brass, 2 jade; it flashes at the change. */
    private static void lump(MagicMesh m, float x, float y, float z, float half, float turn, float stage) {
        int a = Math.min(1, (int) stage); float k = smooth((stage - a - 0.3f) / 0.4f), hot = 1 - Math.abs(2 * k - 1);
        stone(m, x, y, z, half * (1 + 0.25f * hot), turn, turn * 0.6f, blend(blend(DARK[a], DARK[a + 1], k), WHITE, 0.35f * hot), blend(blend(LIGHT[a], LIGHT[a + 1], k), WHITE, 0.6f * hot));
    }

    /** An open flower that looks along n: five cupped petals round a yellow heart. 12 faces. */
    private static void flower(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float s, float turn, int petal, float left) {
        if (s < 0.02f || left < 0.04f) return;
        axes(nx, ny, nz); int deep = blend(petal, 0xFF8A1F5E, 0.55f);
        for (int i = 0; i < 5; i++) {
            float a = turn + TAU * i / 5, w = 0.52f;
            for (int k = 0; k < 6; k++) { int row = k / 2; float g = a + (k % 2 == 0 ? -w : w) * (row == 0 ? 0.35f : row == 1 ? 1 : 0.45f), q = s * (row == 0 ? 0.14f : row == 1 ? 0.62f : 1f), h = s * (row == 0 ? 0 : row == 1 ? 0.10f : 0.34f); m.node(x + (F[3] * cos(g) + F[6] * sin(g)) * q + F[0] * h, y + (F[4] * cos(g) + F[7] * sin(g)) * q + F[1] * h, z + (F[5] * cos(g) + F[8] * sin(g)) * q + F[2] * h, 0.4f, 0.4f, alpha(row == 0 ? deep : row == 1 ? blend(petal, k % 2 == 0 ? WHITE : deep, 0.22f) : blend(petal, WHITE, 0.55f), left)); }
            m.net(MOON, false, 2);
        }
        m.orb(MOON, false, x + F[0] * 0.08f * s, y + F[1] * 0.08f * s, z + F[2] * 0.08f * s, 0.17f * s, 0, alpha(GOLD, left), EVEN, 5);
    }

    private static void petals(MagicMesh m, float reach, float high, float t, int many, float left) {
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float f = frac(t * 0.012f + rnd(i, 3)), a = i * 2.4f + f * 2, q = reach * (0.35f + 0.75f * rnd(i, 4)), b = t * 0.14f + i, s = 0.13f, x = cos(a) * q, y = high * (1 - f), z = sin(a) * q; int c = alpha(blend(ROSE, WHITE, 0.6f * rnd(i, 5)), left * sin(PI * f));
            float ux = cos(b) * s, uy = 0.5f * s * sin(b * 1.7f), uz = sin(b) * s; m.node(x - ux, y - uy, z - uz, 0.4f, 0.4f, c); m.node(x - uz * 0.5f, y + s * 0.4f, z + ux * 0.5f, 0.4f, 0.4f, c); m.node(x + uz * 0.5f, y - s * 0.4f, z - ux * 0.5f, 0.4f, 0.4f, c); m.node(x + ux, y + uy, z + uz, 0.4f, 0.4f, c); m.net(MOON, false, 2);
        }
    }

    /** The alchemist's ring: a metal hoop with six studs that turns. */
    private static void ringOf(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float turn, int kind, float left) {
        if (r < 0.05f || left < 0.04f) return;
        float b = Math.min(0.055f, 0.045f * r + 0.012f); hoop(m, x, y, z, nx, ny, nz, r, b * 0.7f, b, turn, 32, DARK[kind], LIGHT[kind], left);
        axes(nx, ny, nz); float ax = F[0], ay = F[1], az = F[2], bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8];
        for (int i = 0; i < 6; i++) { float a = turn + i * TAU / 6, c = cos(a), d = sin(a), ox = bx * c + cx * d, oy = by * c + cy * d, oz = bz * c + cz * d, q = r, s = b * 2.1f, tx = cx * c - bx * d, ty = cy * c - by * d, tz = cz * c - bz * d; box(m, x + ox * q, y + oy * q, z + oz * q, (ox + tx) * 0.7f * s, (oy + ty) * 0.7f * s, (oz + tz) * 0.7f * s, (ox - tx) * 0.7f * s, (oy - ty) * 0.7f * s, (oz - tz) * 0.7f * s, ax * s * 0.8f, ay * s * 0.8f, az * s * 0.8f, DARK[kind == BRASS ? JADE : BRASS], LIGHT[kind == BRASS ? JADE : BRASS], left); }
    }

    /** Matter that changes on the way: rough stone leaves the ring at the hand, runs through brass, arrives as jade and springs up as iron. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.55f * dur, h = t - arrive, left = 1 - smooth((t - 0.8f * dur) / (0.2f * dur)), hold = clamp(h / (dur - arrive)); if (left <= 0) return;
        float open = ease(t / 3) * (1 - smooth((t - 0.5f * dur) / 4)); ringOf(m, 0.30f * p, 0, 0, 1, 0, 0, 0.62f * p * open, t * 0.22f, BRASS, left); ringOf(m, 0.62f * p, 0, 0, 1, 0, 0, 0.40f * p * open, -t * 0.3f, JADE, left);
        for (int i = 0, n = m.some(17, 8); i < n; i++) {
            float back = (i / (float) n) * 0.30f * dur, go = clamp((t - back) / arrive), x = L * go, a = i * 2.4f + t * 0.5f, q = p * (0.05f + 0.030f * i) * (1 - 0.5f * go); if (go <= 0 || go >= 1) continue;
            lump(m, x, cos(a) * q, sin(a) * q, p * (0.20f - 0.0075f * i) * smooth(go * 8), t * 0.4f + i, 2.2f * go);
        }
        for (int o = 0; o < 2; o++) { float go = clamp(t / arrive); if (h > 3) break; for (int i = 0; i <= 14; i++) { float f = i / 14f, x = L * go - 2.6f * p * (1 - f), a = f * 7 + t * 0.7f + o * PI, q = 0.34f * p * sin(PI * f); if (x < 0) x = 0; m.point(x, cos(a) * q, sin(a) * q, 0.045f * p * sin(PI * f), alpha(o == 0 ? GOLD : TEAL, 0.9f)); } m.ribbon(RIBBON, true, 1, -t * 0.1f); }
        if (h < 0) { m.halo(L * t / arrive, 0, 0, 0.4f, 0.75f * p, alpha(TEAL, 0.6f)); return; }
        for (int i = 0, n = m.some(11, 6); i < n; i++) { float x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2), g = ease(hold * 4 - 0.05f * i) * (0.8f + 0.4f * rnd(i, 2)), s = 1.15f * p * g; if (g > 0.03f) point3(m, L + x * 0.12f * p, y * 0.12f * p, z * 0.12f * p, x * s, y * s, z * s, 0.10f * p, 0.09f * p, 0.25f, 1, 4, i, DARK[i % 3 == 0 ? BRASS : IRON], LIGHT[i % 3 == 0 ? BRASS : IRON], left); }
        m.light(L, 0, 0, 0.9f * p, TEAL, clamp(1 - hold * 2.4f)); ripple(m, L, 0, 0, 1, 0, 0, 1.5f * p, hold * 1.8f, GOLD); sparks(m, L, 0, 0, 1.3f * p, hold * 1.3f, 16, 2, WHITE, TEAL);
    }

    /** The ground laid open as plates that flip over in waves from the middle, and lie there as another substance each time. */
    private void plates(MagicMesh m, float t, float r, float in, float left) {
        int rows = m.some(100, 20) < 45 ? 2 : 3; float s = r / (rows + 0.55f) / 1.732f, half = 0.045f + 0.012f * r;
        for (int a = -rows; a <= rows; a++) for (int b = Math.max(-rows, -a - rows); b <= Math.min(rows, -a + rows); b++) {
            float x = s * 1.732f * (a + b * 0.5f), z = s * 1.5f * b, q = len(x, 0, z), at = t - 2 - 9 * q / r, wave = at / 34, go = smooth(frac(Math.max(0, wave)) * 3.6f), g = PI * go; int now = at < 0 ? STONE : (int) wave % 3, next = at < 0 ? STONE : (now + 1) % 3;
            if (at < 0) g = 0; boolean over = g > PI / 2; int kind = over ? next : now; float ax = q < 0.01f ? 1 : z / q, az = q < 0.01f ? 0 : -x / q, lift = s * 0.95f * sin(g) + half * (0.7f + 0.3f * rnd(a + 7 * b, 1)), c = cos(g), d = sin(g), hot = d * 0.4f, sz = s * 0.94f * in * left;
            // the plate's own axes: the hinge (ax, 0, az), across it (-az c, d, ax c), and its face
            float bx = -az * c, by = d, bz = ax * c, nx = az * d * (over ? -1 : 1), ny = Math.abs(c), nz = -ax * d * (over ? -1 : 1); int col = alpha(blend(shade(DARK[kind], LIGHT[kind], nx, ny, nz), WHITE, hot + 0.12f * rnd(a * 5 + b, 2)), 1), rim = alpha(blend(DARK[kind], LIGHT[kind], 0.25f), 1);
            if (sz < 0.03f) continue;
            for (int k = 0; k < 2; k++) { for (int e = 0; e < 4; e++) { int v = k == 0 ? HEX[e] : HEX[4 + e]; float u = cos(v * TAU / 6 + PI / 6) * sz, w = sin(v * TAU / 6 + PI / 6) * sz; float shine = clamp(1 - 2.6f * Math.abs(frac((x + z + ax * u + az * u + bx * w + bz * w) / (2.6f * r) - t * 0.022f) - 0.5f)); m.node(x + ax * u + bx * w, lift + by * w, z + az * u + bz * w, 0.4f, 0.4f, blend(blend(col, DARK[kind], 0.30f - 0.22f * u / sz - 0.1f * w / sz) | 0xFF000000, WHITE, kind == STONE ? 0 : 0.75f * shine * shine) | 0xFF000000); } m.net(MOON, false, 2); }
            for (int v = 0; v <= 6; v++) { float u = cos(v * TAU / 6 + PI / 6) * sz, w = sin(v * TAU / 6 + PI / 6) * sz, px = x + ax * u + bx * w, py = lift + by * w, pz = z + az * u + bz * w; m.node(px, py, pz, 0.4f, 0.4f, rim); m.node(px - nx * half, py - ny * half, pz - nz * half, 0.4f, 0.4f, rim); }
            m.net(MOON, false, 2);
        }
    }
    private static final int[] HEX = {0, 1, 3, 2, 3, 4, 0, 5};

    /** A bowl of running sand that turns inward. */
    private static void sand(MagicMesh m, float t, float r, float in, float left) {
        int n = Math.max(12, m.some(34, 14)), rows = 9;
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float f = k / (float) rows, a = TAU * i / n, b = a + 1.6f * (1 - f) + t * 0.035f, wave = sin(b * 5 + f * 16 + t * 0.22f), up = 0.05f + r * (0.13f * (float) Math.pow(f, 1.6f) * (f > 0.86f ? 1 - (f - 0.86f) * 6.6f : 1) + 0.020f * wave * f) * in, q = r * 1.06f * f * in;
            m.node(cos(a) * q, Math.max(0.02f, up), sin(a) * q, 0.4f, 0.4f, alpha(blend(DUNE, DUST, clamp(0.42f + 0.38f * wave + 0.25f * f - 0.35f * (1 - f) * (1 - f))), left));
        }
        m.net(MOON, false, n + 1);
        for (int i = 0, s = m.some(14, 6); i < s; i++) { float f = frac(t * 0.011f + i * 0.618f), a = i * 2.4f - t * 0.035f - f * 2.5f, q = r * (1 - 0.85f * f), g = sin(PI * f); lump(m, cos(a) * q, 0.06f + 0.10f * r * (1 - f) - 0.06f * f, sin(a) * q, 0.05f * (1 + 0.4f * r) * g * left, i + t * 0.05f, 0.1f); }
        for (int i = 0, s = m.some(16, 6); i < s; i++) { float a = i * 2.4f - t * 0.05f, q = r * (0.75f + 0.35f * rnd(i, 3)); m.sprite(CLOUD, false, cos(a) * q, 0.25f + 0.08f * r, sin(a) * q, 0.35f + 0.14f * r, a, alpha(DUST, 0.20f * in * left)); }
    }

    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 9), left = 1 - smooth((t - dur + 11) / 10), s = 0.5f + 0.12f * r; if (left <= 0) return;
        if (look == SAND) sand(m, t, r, in, left);
        else if (look == FLOWERS) {
            for (int i = 0, n = m.some(38, 12); i < n; i++) { float f = (float) Math.sqrt((i + 0.6f) / n), a = i * 2.39996f, g = ease((t - 1 - 12 * f) / 8) * left, x = cos(a) * r * f, z = sin(a) * r * f, h = (0.22f + 0.30f * rnd(i, 1)) * s * 1.5f * g, b = 0.10f * sin(t * 0.09f + i); if (g < 0.04f) continue; for (int k = 0; k < 3; k++) { X[k] = x + b * k * 0.5f; Y[k] = h * k / 2f; Z[k] = z; W[k] = 0.022f * s; } stem(m, 3, 3, 0xFF1F5A34, 0xFF7ED98A, 0, 0, 0); flower(m, x + b, h, z, 0.35f * cos(a + i), 1, 0.35f * sin(a + i), (0.26f + 0.12f * rnd(i, 2)) * s * 1.35f * g, i, i % 3 == 0 ? 0xFFFFF0F7 : i % 3 == 1 ? ROSE : 0xFFFF6FB4, 1); }
            petals(m, r, 2.6f * s, t, 26, left);
        } else {
            plates(m, t, r, in, left);
            for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n + 0.2f, g = ease((t - 8 - i) / 6) * left, h = s * (1.0f + 0.7f * rnd(i, 4)) * g; if (g > 0.04f) point3(m, cos(a) * r, -0.05f, sin(a) * r, cos(a) * 0.30f * h, h, sin(a) * 0.30f * h, 0.17f * s, 0.16f * s, 0.12f, 1, 4, a, DARK[IRON], LIGHT[IRON], 1); }
        }
        float up = (look == SAND ? 0.9f : 1.35f) * s, w = 0.10f * sin(t * 0.08f);
        if (look != SAND) ringOf(m, 0, up, 0, w, 1, 0.12f * cos(t * 0.08f), r * 0.78f * in, t * 0.035f, BRASS, left);
        ringOf(m, 0, up + (look == SAND ? 0.4f : 0.75f) * s, 0, -0.18f * cos(t * 0.07f), 1, 0.18f * sin(t * 0.07f), r * 0.42f * in, -t * 0.06f, look == FLOWERS ? BRASS : JADE, left);
        for (int i = 0, n = m.some(16, 6); i < n; i++) { float f = frac(t * 0.018f + i * 0.618f), a = i * 2.4f; m.sprite(SPARK, true, cos(a) * r * 0.8f, 2.2f * s * f, sin(a) * r * 0.8f, 0.09f * s, a, alpha(look == FLOWERS ? ROSE : i % 2 == 0 ? GOLD : TEAL, sin(PI * f) * left)); }
    }

    /** What stood there comes apart into lumps, and every lump is something else before it lands. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.68f) / 0.32f), out = ease(e * 1.5f); int tone = look == FLOWERS ? ROSE : look == SAND ? DUST : TEAL;
        m.light(0, 0, 0, 1.5f * p, tone, clamp(1 - e * 3.4f));
        if (look == FLOWERS) { for (int i = 0, n = m.some(22, 9); i < n; i++) { float x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2), d = p * (0.4f + 1.3f * rnd(i, 1)) * out, g = ease(e * 5 - 1.2f * rnd(i, 2)); flower(m, x * d, y * d + 0.3f * p * out - 0.9f * p * e * e, z * d, x + 0.3f * sin(t * 0.2f + i), y + 0.4f, z, p * (0.26f + 0.16f * rnd(i, 3)) * g * (0.4f + 0.6f * left), t * 0.08f + i, i % 3 == 0 ? 0xFFFFF0F7 : i % 3 == 1 ? ROSE : 0xFFFF6FB4, 1); } petals(m, 1.7f * p, 1.9f * p, t * 2.4f, 24, left); }
        else {
            for (int i = 0, n = m.some(26, 10); i < n; i++) { float x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2), d = p * (0.45f + 1.25f * rnd(i, 1)) * out, s = p * (0.09f + 0.10f * rnd(i, 3)) * left; int k = look == SAND ? 0 : 1; if (s < 0.01f) continue; if (k == 0) stone(m, x * d, y * d + 0.7f * p * out - 1.7f * p * e * e, z * d, s, t * 0.2f + i, i, DUNE, DUST); else lump(m, x * d, y * d + 0.6f * p * out - 1.3f * p * e * e, z * d, s, t * 0.2f + i, 2.6f * e + 0.5f * (y + 1) / 2 - 0.2f); }
            if (look == METAL) for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n, g = ease(e * 5 - 0.08f * i) * (1 - smooth((e - 0.72f) / 0.28f)), h = p * (1.25f + 0.4f * rnd(i, 5)) * g; if (g > 0.04f) point3(m, cos(a) * 0.45f * p, -0.85f * p, sin(a) * 0.45f * p, cos(a) * 0.75f * h, h, sin(a) * 0.75f * h, 0.13f * p, 0.12f * p, 0.15f, 1, 4, a, DARK[IRON], LIGHT[IRON], 1); }
            else for (int i = 0, n = m.some(20, 8); i < n; i++) { float a = i * 2.4f, q = p * (0.3f + 1.4f * ease(e)) * (0.6f + 0.6f * rnd(i, 7)); m.sprite(CLOUD, false, cos(a) * q, p * (-0.5f + 1.1f * e * rnd(i, 8)), sin(a) * q, p * (0.45f + 0.5f * e), a, alpha(i % 2 == 0 ? DUST : DUNE, 0.55f * smooth(e * 8) * left)); }
        }
        m.halo(0, 0.2f * p, 0, 0.3f, 2.2f * p, alpha(tone, 0.55f * smooth(e * 8) * left)); swirl(m, -0.9f * p, 3.1f * p * out, 0.6f * p, 1.7f * p, 3, t * 0.25f, 0.19f * p, tone, look == METAL ? GOLD : WHITE, left);
        ringOf(m, 0, 0, 0, 0.35f, 1, 0.2f, p * 1.7f * out, t * 0.15f, BRASS, left); if (look != SAND) ringOf(m, 0, 0.1f * p, 0, -0.5f, 1, 0.3f, p * 1.15f * out, -t * 0.2f, look == FLOWERS ? BRASS : JADE, left);
        ripple(m, 0, -0.85f * p, 0, 0, 1, 0, 2.6f * p, e * 1.8f, tone); sparks(m, 0, 0, 0, 2f * p, e * 1.4f, 22, 5, WHITE, tone);
    }
}
