package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Magma Magic, one drawing for every spell: heavy molten rock with a black crust that cracks and glows, obsidian and slag as pixel blocks. */
final class MagmaSpells extends MagicArt {
    private static final String[] PAGES = {"magma_bullet", "magma_pool", "eruption", "lava_lance", "volcanic_bomb", "ember_splash", "lava_whip", "molten_stride", "obsidian_crust",
            "magma_geyser", "slag_shower", "molten_fist", "lava_flow", "pyroclastic_surge", "supervolcano"};
    private static final int ROCK = 0xFF1E1513, CRUST = 0xFF4E3630, ASH = 0xFF83726D, SOOT = 0xFF2E2826, GLOW = 0xFFFF8A24, WHITE = 0xFFFFF3C8;
    private static final int BLOCK = 0, OBS = 1, STONE = 2, LAVA = 3, SLAG = 4, SLAB = 5;

    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure RUBBLE = new PaintFigure("magma_rubble", KIT), BOMB = new PaintFigure("magma_bomb", KIT), LANCE = new PaintFigure("magma_lance", KIT),
            FIST = new PaintFigure("magma_fist", KIT), CONE = new PaintFigure("magma_cone", KIT), SHARD = new PaintFigure("magma_shard", KIT);

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    /** One block of {@code kind}, {@code s} blocks wide, tumbled. */
    private static void chunk(MagicMesh m, int kind, float x, float y, float z, float s, float rx, float ry) {
        if (s < 0.04f) return;
        PaintFigure.rest(); PaintFigure.bend(kind, rx, ry, 0); RUBBLE.part(m, kind, x, y, z, s / 8);
    }
    /** A thin broken slab of crust lying flat, {@code s} blocks wide, turned by {@code turn}: what a splat cools to. */
    private static void slab(MagicMesh m, float x, float y, float z, float s, float turn) { chunk(m, SLAB, x, y, z, s, 0, turn); }
    /** A whole figure at x, y, z. */
    private static void figure(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float roll) {
        if (size < 0.002f) return;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll); f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, 0xFFFFFFFF);
    }

    /** A rope of magma through the first n points of X, Y, Z with the half widths W: hot inside, dark skins drifting on it. */
    private static void rope(MagicMesh m, int n, int sides, float hot0, float hot1, float t) {
        for (int i = 0; i < n; i++) {
            int p = Math.max(0, i - 1), q = Math.min(n - 1, i + 1); axes(X[q] - X[p], Y[q] - Y[p], Z[q] - Z[p]); float f = i / (n - 1f);
            for (int k = 0; k <= sides; k++) { float a = k % sides * TAU / sides, c = cos(a), s = sin(a), ny = F[4] * c + F[7] * s, w = W[i] * (1 + 0.18f * sin(a * 2 + i * 1.7f - t * 0.5f)); boolean skin = rnd(i * 7 + k % sides + (int) (t * 0.25f) * 3, 11) < 0.24f;
                m.node(X[i] + (F[3] * c + F[6] * s) * w, Y[i] + ny * w, Z[i] + (F[5] * c + F[8] * s) * w, 0.4f, 0.4f, skin ? shade(ROCK, CRUST, F[3] * c + F[6] * s, ny, F[5] * c + F[8] * s) : heat(mix(hot0, hot1, f) - 0.11f + 0.19f * sin(i * 1.9f + k * 2.3f - t * 0.45f) + 0.10f * ny)); }
        }
        m.net(MOON, false, sides + 1);
    }

    private static final float[] RX = new float[24 * 8], RY = new float[24 * 8], RZ = new float[24 * 8], C = new float[3];
    /** A faceted pillar or lash through the first n points of X, Y, Z: flat burning faces, each mostly covered by a black crust plate, so the gaps read as bright cracks. */
    private static void crag(MagicMesh m, int n, int sides, float hot0, float hot1, float t) {
        for (int i = 0; i < n; i++) {
            int p = Math.max(0, i - 1), q = Math.min(n - 1, i + 1); axes(X[q] - X[p], Y[q] - Y[p], Z[q] - Z[p]);
            for (int k = 0; k < sides; k++) { float a = (k + 0.45f * (i % 2)) * TAU / sides, c = cos(a), d = sin(a), w = W[i] * (0.72f + 0.6f * rnd(i * 13 + k, 7)); int o = i * sides + k;
                RX[o] = X[i] + (F[3] * c + F[6] * d) * w; RY[o] = Y[i] + (F[4] * c + F[7] * d) * w; RZ[o] = Z[i] + (F[5] * c + F[8] * d) * w; }
        }
        for (int i = 0; i + 1 < n; i++) for (int k = 0; k < sides; k++) {
            int a = i * sides + k, b = i * sides + (k + 1) % sides, c = a + sides, d = b + sides;
            C[0] = (RX[a] + RX[b] + RX[c] + RX[d]) / 4; C[1] = (RY[a] + RY[b] + RY[c] + RY[d]) / 4; C[2] = (RZ[a] + RZ[b] + RZ[c] + RZ[d]) / 4;
            float nx = C[0] - (X[i] + X[i + 1]) / 2, ny = C[1] - (Y[i] + Y[i + 1]) / 2, nz = C[2] - (Z[i] + Z[i + 1]) / 2, l = Math.max(1e-4f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l;
            if (nx * (m.eye(0) - C[0]) + ny * (m.eye(1) - C[1]) + nz * (m.eye(2) - C[2]) < 0) continue;
            int hot = heat(mix(hot0, hot1, i / (n - 1f)) + 0.22f * (rnd(a + (int) (t * 0.4f) * 5, 3) - 0.4f));
            quadAt(m, a, b, c, d, 0, 0, 0, 0, hot);
            if (rnd(a, 11) < 0.7f) quadAt(m, a, b, c, d, 0.17f + 0.1f * rnd(a, 12), nx * 0.05f, ny * 0.05f, nz * 0.05f, shade(ROCK, CRUST, nx, ny, nz));
        }
    }
    /** One flat face between four of crag's corners, drawn in toward the middle C by {@code in} and lifted by ox, oy, oz. */
    private static void quadAt(MagicMesh m, int a, int b, int c, int d, float in, float ox, float oy, float oz, int col) {
        for (int e = 0; e < 4; e++) { int o = e == 0 ? a : e == 1 ? b : e == 2 ? c : d; m.node(mix(RX[o], C[0], in) + ox, mix(RY[o], C[1], in) + oy, mix(RZ[o], C[2], in) + oz, 0.4f, 0.4f, col); }
        m.net(MOON, false, 2);
    }

    /** A broken plate of crust lying on a surface that looks along n: dark on top, glowing along its edge. 12 faces. */
    private static void plate(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float thick, int seed, float hot) {
        if (r < 0.03f) return;
        axes(nx, ny, nz); float l = Math.max(1e-4f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l;
        for (int row = 0; row < 3; row++) for (int k = 0; k <= 6; k++) { float a = k % 6 * TAU / 6 + seed, q = r * (row == 0 ? 0 : row == 1 ? 0.80f : 1) * (0.78f + 0.44f * rnd(k % 6, seed)), u = cos(a) * q, v = sin(a) * q, up = row == 2 ? 0 : thick * (row == 0 ? 1.15f : 1); m.node(x + F[3] * u + F[6] * v + nx * up, y + F[4] * u + F[7] * v + ny * up, z + F[5] * u + F[8] * v + nz * up, 0.4f, 0.4f, row == 2 ? heat(0.45f + 0.35f * hot) : blend(shade(ROCK, CRUST, nx + 0.4f * u / r, ny, nz + 0.4f * v / r), heat(0.35f), hot * 0.3f)); }
        m.net(MOON, false, 7);
    }

    /** A drop, drawn out along the way it goes. */
    private static void drop(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float r, float hot) {
        if (r < 0.015f) return;
        float l = Math.max(0.01f, len(vx, vy, vz)), k = r * 3.4f / l;
        point3(m, x - vx * k, y - vy * k, z - vz * k, vx * k, vy * k, vz * k, r, r * 0.05f, 0.78f, 1, 5, 0, heat(Math.min(0.5f, hot - 0.34f)), heat(Math.min(0.68f, hot - 0.08f)), 1);
    }

    /** The colour of a lake of it at x, z: slow plates of black crust with glowing seams between. */
    private static int melt(float x, float z, float flow, float hot, float cool) {
        float w = sin(x * 2.1f - flow + 1.6f * sin(z * 1.3f + flow * 0.4f)) * sin(z * 2.3f + 1.4f * sin(x * 1.2f - flow * 0.6f));
        return w > 0.22f ? blend(ROCK, CRUST, (w - 0.22f) * 1.6f) : heat(hot - 0.26f * w + 0.3f * Math.max(0, w - 0.08f) + 0.16f * Math.max(0, 0.2f - Math.abs(w)) - cool);
    }

    /** A round lake of magma on the ground, radius r at height y. */
    private static void lake(MagicMesh m, float cx, float y, float cz, float r, float t, float cool) {
        if (r < 0.1f) return;
        int n = m.some(32, 14), rows = m.some(7, 4);
        for (int j = 0; j <= rows; j++) for (int i = 0; i <= n; i++) {
            float f = j / (float) rows, a = i % n * TAU / n, q = r * f * (1 + (j == rows ? 0.14f * (rnd(i % n, 5) - 0.4f) : 0)), x = cos(a) * q, z = sin(a) * q;
            m.node(cx + x, y + 0.03f * sin(x * 2 + z * 3 + t * 0.2f), cz + z, 0.4f, 0.4f, j == rows ? blend(ROCK, heat(0.45f - cool), 0.5f) : melt(x, z, t * 0.07f, 0.68f, cool));
        }
        m.net(MOON, false, n + 1);
    }

    /** Dark smoke that rises and swells: k 0..1 its life. */
    private static void smoke(MagicMesh m, float x, float y, float z, float r, float k, float thick, int seed, float t) {
        if (k <= 0 || k >= 1) return;
        puff(m, x, y, z, r * (0.55f + 0.6f * k), SOOT, ASH, thick * smooth(k * 6) * (1 - smooth((k - 0.4f) / 0.6f)), seed, t);
    }

    /** A ring along the ground: hot edge, black behind it. */
    private static void shock(MagicMesh m, float x, float y, float z, float r, float e) {
        if (e <= 0 || e >= 1) return;
        ripple(m, x, y + 0.1f, z, 0, 1, 0, r, e, GLOW);
        ripple(m, x, y + 0.06f, z, 0, 1, 0, r * 0.82f, e, 0xFF160E0C);
    }

    /** Spurts that leap from a point and fall over, each a string of fat drops led by a block of lava: e 0..1, reach in blocks, high how far they climb. */
    private static void crown(MagicMesh m, float x, float y, float z, float reach, float high, float e, int many, int salt, float wide) {
        if (e <= 0 || e >= 1) return;
        float g = ease(e * 1.8f), left = 1 - smooth((e - 0.55f) / 0.45f); if (left < 0.04f) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float a = i * TAU / n + rnd(i, salt), ca = cos(a), sa = sin(a), far = reach * (0.55f + 0.55f * rnd(i, salt + 1)), top = high * (0.6f + 0.6f * rnd(i, salt + 2));
            for (int j = 0; j < 5; j++) { float f = g * (0.2f + 0.2f * j), q = far * f, r = wide * left * (0.32f + 0.1f * j) * (0.7f + 0.6f * rnd(i * 5 + j, salt + 3));
                float px = x + ca * q, py = y + top * (3.2f * f - 2.9f * f * f) - high * e * e * f * 0.8f, pz = z + sa * q;
                drop(m, px, py, pz, ca * far, top * (3.2f - 5.8f * f) - high * e * e * 0.8f, sa * far, r, 0.84f - 0.35f * e + 0.03f * j);
                if (j == 4 || j == 2 && i % 2 == 0) chunk(m, j == 4 && i % 2 == 0 ? BLOCK : LAVA, px, py, pz, wide * (j == 4 ? 2.3f : 1.6f) * left, e * 9 + i, i + e * 6); }
        }
    }

    /** The head of a jet: a big burning block with smaller ones tumbling round it, in place of a smooth ball. */
    private static void gout(MagicMesh m, float x, float y, float z, float s, int seed, float t) {
        if (s < 0.06f) return;
        chunk(m, BLOCK, x, y, z, s, t * 0.23f + seed, t * 0.17f);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + t * 0.14f + seed; chunk(m, i % 2 == 0 ? LAVA : STONE, x + cos(a) * s * 0.72f, y + s * 0.45f * sin(i * 2.4f + t * 0.3f), z + sin(a) * s * 0.72f, s * (i % 2 == 0 ? 0.55f : 0.42f), t * 0.4f + i, i + t * 0.3f); }
    }

    /** A boiling clot of ash: crumpled, patched light and dark, with fire in the cracks on its underside. 24 faces. */
    private static void ash(MagicMesh m, float x, float y, float z, float r, float hot, int seed) {
        if (r < 0.02f) return;
        axes(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z); float l = Math.max(1e-4f, len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z)), tx = (m.eye(0) - x) / l, ty = (m.eye(1) - y) / l, tz = (m.eye(2) - z) / l;
        for (int row = 0; row < 4; row++) for (int k = 0; k <= 8; k++) {
            int c = k % 8 * 7 + row * 3 + seed * 13; float a = k % 8 * TAU / 8 + seed, q = row == 0 ? 0 : row == 1 ? 0.55f : row == 2 ? 0.92f : 1, o = (float) Math.sqrt(1 - q * q),
                    w = r * (row == 0 ? 1.1f : 0.78f + 0.5f * rnd(c, 4)), u = cos(a) * q, v = sin(a) * q, dx = F[3] * u + F[6] * v + tx * o, dy = F[4] * u + F[7] * v + ty * o, dz = F[5] * u + F[8] * v + tz * o;
            boolean fire = hot > 0.05f && dy < 0.25f && rnd(c, 9) < 0.3f;
            m.node(x + dx * w, y + dy * w, z + dz * w, 0.4f, 0.4f, fire ? heat(0.3f + hot * (0.5f + rnd(c, 5))) : blend(0xFF15100F, rnd(c, 6) < 0.4f ? 0xFF8E7C72 : 0xFF4E423D, clamp(0.45f + 0.62f * dy + 0.3f * (rnd(c, 7) - 0.5f))));
        }
        m.net(MOON, false, 9);
    }

    /** Blocks thrown out of a point that fall to the ground {@code floorY} and lie there: e 0..1. */
    private static void debris(MagicMesh m, float x, float y, float z, float floorY, float reach, float high, float e, int many, int salt, float s) {
        if (e <= 0 || e >= 1) return;
        float left = 1 - smooth((e - 0.75f) / 0.25f);
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float a = i * 2.39996f + salt, far = reach * (0.35f + 0.65f * rnd(i, salt)), k = Math.min(1, e * (1.2f + 0.5f * rnd(i, salt + 1))), q = far * k,
                    py = y + high * (0.5f + rnd(i, salt + 2)) * 3.4f * k * (1 - k) - (y - floorY) * k * k;
            chunk(m, rnd(i, salt + 3) < 0.4f ? STONE : rnd(i, salt + 3) < 0.75f ? BLOCK : LAVA, x + cos(a) * q, Math.max(floorY + s * 0.25f, py), z + sin(a) * q, s * (0.6f + 0.7f * rnd(i, salt + 4)) * left, k < 1 ? e * 11 + i : i, k < 1 ? e * 7 + i * 2 : i * 2);
        }
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> bullet(m, t, dur, len, p);
            case 3 -> lance(m, t, dur, len, p);
            case 4 -> bombFlight(m, t, dur, len, p);
            case 6 -> whip(m, t, dur, len, p);
            case 7 -> stride(m, t, dur, len, p);
            case 10 -> slag(m, t, dur, len, p);
            case 11 -> fist(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    /** Magma Bullet: a spinning magma block in a corkscrew of melt, two shards of obsidian circling it; it leaves through a ring of spatter. */
    private static void bullet(MagicMesh m, float t, float dur, float len, float p) {
        float e = clamp(t / dur), x = 1.4f + (len - 1.4f) * e, grow = ease(t / 2) * (1 - smooth((t - dur + 1.5f) / 1.5f));
        float a = t / 9; if (a < 1) { ripple(m, 1.6f, 0, 0, 1, 0, 0, 1.9f * p, a, GLOW); for (int i = 0, n = m.some(14, 8); i < n; i++) { float b = i * TAU / n, q = p * (0.5f + 1.5f * ease(a)) * (0.7f + 0.5f * rnd(i, 1)); drop(m, 1.6f + a * (1 + rnd(i, 2)), sin(b) * q - a * a, cos(b) * q, 0.5f, sin(b), cos(b), 0.12f * p * (1 - a), 0.8f); } }
        chunk(m, BLOCK, x, 0, 0, 1.3f * p * grow, t * 0.5f, t * 0.33f);
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = (i + 0.5f) / n, k = (t - dur * f * 0.95f) / 7; if (k <= 0 || k >= 1) continue; float side = i % 2 == 0 ? 1 : -1, z = side * p * (0.5f + 1.5f * ease(k)) * (0.6f + 0.6f * rnd(i, 7)), y = 0.3f + 1.4f * k - 2.6f * k * k + 0.4f * rnd(i, 8); drop(m, len * f, y, z, 0.3f, 1.4f - 5.2f * k, side, 0.17f * p * (1 - 0.6f * k), 0.85f - 0.3f * k); if (i % 4 == 1) chunk(m, STONE, len * f, y - 0.3f, z * 0.8f, 0.3f * p * (1 - k), k * 9, i); }
        for (int i = 0; i < 2; i++) { float b = t * 0.8f + i * PI; chunk(m, i == 0 ? OBS : STONE, x - 0.45f, cos(b) * 1.5f * p, sin(b) * 1.5f * p, 0.62f * p * grow, t * 0.9f, i); }
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float at = 2.0f + (len - 2.0f) * i / n, born = dur * (at - 1.4f) / (len - 1.4f), age = t - born; if (age <= 0) continue;
            float b = i * 1.9f, q = p * (0.5f + 1.5f * ease(age / 9)), left = 1 - smooth((t - dur + 4) / 4); if (at >= x) continue; drop(m, at, sin(b) * q - 0.012f * age * age, cos(b) * q, 0.7f, sin(b), cos(b), 0.18f * p * left, 0.85f - 0.02f * age); if (i % 2 == 0) chunk(m, i % 4 == 0 ? LAVA : BLOCK, at - 0.3f, sin(b) * q * 1.1f - 0.012f * age * age, cos(b) * q * 1.1f, 0.3f * p * left, age * 0.5f, i); }
        float back = Math.min(x - 1.2f, 5.5f);
        if (back > 0.3f) for (int c = 0; c < 2; c++) { for (int i = 0; i < 14; i++) { float f = i / 13f, b = c * PI + f * 7 - t * 0.8f, q = p * 0.62f * (1 - 0.45f * f); X[i] = x - back * (1 - f); Y[i] = cos(b) * q; Z[i] = sin(b) * q; W[i] = p * (0.03f + 0.24f * f * f) * grow; } rope(m, 14, 5, 0.42f, 0.86f, t); }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = (i + 0.5f) / n, k = (t - dur * f) / 8; if (k > 0 && k < 1) { drop(m, len * f, -0.3f - 1.6f * k * k, (rnd(i, 2) - 0.5f) * 1.3f, 0.2f, -1, 0, 0.09f * p * (1 - k), 0.75f - 0.4f * k); smoke(m, len * f, 0.3f + k, (rnd(i, 5) - 0.5f) * 1.2f, 0.45f, k, 0.5f, i, t); } }
        if (grow > 0.1f) m.halo(x, 0, 0, 0.8f, 1.5f * p * grow, alpha(GLOW, 0.45f));
    }

    /** Lava Lance: a long pixel lance of molten rock with obsidian wings, wound in two streams of melt, leaving a ring of fire-red heat at each length. */
    private static void lance(MagicMesh m, float t, float dur, float len, float p) {
        float e = clamp(t / (dur - 2)), x = 3.2f + (len - 3.2f) * e, grow = ease(t / 2.5f) * (1 - smooth((t - dur + 2) / 2)), s = 0.16f * p * grow;
        figure(m, LANCE, x - 28 * s, 0, 0, s, PI / 2, 0, t * 0.55f);
        float tail = x - 45 * s, back = Math.min(x - 1.2f, 9);
        for (int c = 0; c < 2; c++) { for (int i = 0; i < 18; i++) { float f = i / 17f, b = c * PI + f * 9 - t * 0.7f, q = p * (1.55f - 0.95f * f) * (0.4f + 0.6f * f); X[i] = x - back * (1 - f) - 1.2f * f; Y[i] = cos(b) * q; Z[i] = sin(b) * q; W[i] = p * (0.04f + 0.25f * f) * grow; } if (back > 1) rope(m, 18, 5, 0.3f, 0.82f, t); }
        float wake = Math.min(x - 2, 12);
        if (wake > 1) for (int side = -1; side <= 1; side += 2) { for (int i = 0; i < 14; i++) { float f = i / 13f; X[i] = x - 0.8f - wake * f; Y[i] = 0.15f * sin(f * 9 - t * 0.6f) - 0.5f * f * f; Z[i] = side * p * (0.3f + 2.5f * (float) Math.sqrt(f)); W[i] = p * (0.1f + 0.22f * sin(PI * Math.min(1, 0.15f + 0.85f * f))) * (i == 13 ? 0.15f : 1) * grow; } rope(m, 14, 5, 0.86f, 0.42f, t + side);
            for (int i = 2; i < 13; i += 3) { float f = i / 13f; drop(m, X[i], Y[i] + 0.2f, Z[i] + side * 0.3f, 0.8f, -0.2f, -side * 0.5f, 0.13f * p * grow * (1 - f * 0.5f), 0.8f); } }
        for (int i = 0, n = m.some(3, 2); i < n; i++) { float at = 2.0f + i * 3.6f, k = (t - (at - 2) / len * dur) / 7; if (at < len) { ripple(m, at, 0, 0, 1, 0, 0, (2.1f - 0.2f * i) * p, k, GLOW); if (k > 0 && k < 1) for (int j = 0; j < 8; j++) { float b = j * TAU / 8 + i, q = (0.5f + 1.7f * ease(k)) * p; drop(m, at, sin(b) * q - 0.6f * k * k, cos(b) * q, 0.6f, sin(b), cos(b), 0.15f * (1 - k) * p, 0.85f - 0.3f * k); } } }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float k = frac(t * 0.13f + rnd(i, 3)), bx = tail - rnd(i, 4) * 3; if (bx > 1.5f && grow > 0.2f) chunk(m, i % 2 == 0 ? STONE : LAVA, bx - k * 2, (rnd(i, 6) - 0.5f) * 1.7f - k, (rnd(i, 7) - 0.5f) * 1.7f, 0.2f * (1 - k), k * 8, i); }
        float end = (t - dur + 4) / 4; if (end > 0) crown(m, len, 0, 0, 1.6f * p, 1.0f, end * 0.9f, 7, 4, 0.2f * p);
        if (grow > 0.1f) m.halo(x - 8 * s, 0, 0, 0.8f, 2.0f * grow, alpha(GLOW, 0.45f));
    }

    /** Volcanic Bomb: a great lumpy rock of magma lobbed in an arc, tumbling, with a fat tail of black smoke and cinders. */
    private static void bombFlight(MagicMesh m, float t, float dur, float len, float p) {
        float e = clamp(t / dur), grow = ease(t / 3), high = Math.min(2.0f, len * 0.08f), x = 2.2f + (len - 2.2f) * e, y = high * sin(PI * e);
        float a = t / 8; for (int i = 0, n = m.some(10, 6); i < n; i++) { float f = (i + 0.5f) / n, k = (t - dur * f) / 8, side = i % 2 == 0 ? 1 : -1; if (k > 0 && k < 1) chunk(m, i % 3 == 0 ? BLOCK : STONE, len * f, high * sin(PI * f) + 0.3f - 2.2f * k * k, side * (0.6f + 1.4f * k), 0.36f * (1 - 0.6f * k), k * 8, i); }
        if (a < 1) { ripple(m, 2.0f, 0.2f, 0, 1, 0.3f, 0, 2.3f, a, GLOW); for (int i = 0, n = m.some(6, 4); i < n; i++) { float b = i * TAU / n; smoke(m, 2 + 0.6f * a, sin(b) * 1.3f * ease(a), cos(b) * 1.3f * ease(a), 0.6f, a, 0.55f, i, t); } }
        PaintFigure.rest(); PaintFigure.bend(0, t * 0.31f, t * 0.22f, t * 0.17f); BOMB.draw(m, x, y, 0, 0.18f * grow, 0, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        for (int i = 0, n = m.some(20, 10); i < n; i++) { float f = (i + 0.5f) / n, bx = 2.2f + (len - 2.2f) * f, k = (t - dur * f - 1) / 18; if (k <= 0) continue;
            smoke(m, bx, high * sin(PI * f) + 1.3f * k + 0.35f * sin(i * 2.4f), (i % 2 == 0 ? 1 : -1) * (0.8f + 1.4f * k), 0.65f + 0.7f * k, 0.12f + 0.8f * k, 0.8f * (1 - smooth((t - dur + 5) / 5)), i, t); }
        float back = Math.min(x - 1.8f, 3.5f);
        if (back > 0.4f) { for (int i = 0; i < 9; i++) { float f = i / 8f, bx = x - back * (1 - f); X[i] = bx; Y[i] = high * sin(PI * clamp((bx - 2.2f) / (len - 2.2f))) + 0.1f * sin(i * 2 - t); Z[i] = 0.1f * sin(i * 1.4f - t * 0.6f); W[i] = 0.04f + 0.55f * f * f * f * grow; } rope(m, 9, 6, 0.45f, 0.78f, t); }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float k = frac(t * 0.11f + rnd(i, 1)), bx = x - 0.5f - k * 4; if (bx > 1.5f) drop(m, bx, y + (rnd(i, 2) - 0.5f) * 1.6f - k * 1.2f, (rnd(i, 3) - 0.5f) * 2.0f, 1, 0.3f, 0, 0.09f * (1 - k), 0.85f - 0.3f * k); }
        for (int side = -1; side <= 1; side += 2) { for (int i = 0; i < 9; i++) { float f = i / 8f, bx = Math.max(1.6f, x - 3.2f * (1 - f)); X[i] = bx; Y[i] = high * sin(PI * clamp((bx - 2.2f) / (len - 2.2f))) - 0.35f; Z[i] = side * (1.0f + 1.1f * (1 - f) + 0.2f * sin(i * 1.7f - t * 0.7f)); W[i] = (0.02f + 0.24f * f * f) * grow; } if (x > 3) { rope(m, 9, 5, 0.5f, 0.85f, t + side); chunk(m, LAVA, x, y - 0.35f, side * 1.0f, 0.48f * grow, t * 0.7f, side + t * 0.4f); } }
        m.halo(x, y, 0, 1.3f, 2.5f * grow, alpha(GLOW, 0.5f));
    }

    /** Ember Splash: a hand-flung fan of molten blobs, wide and low, that slap down as glowing splats and go black. */
    private static void splash(MagicMesh m, float t, float dur, float len, float p) {                           // stands on the ground: y = 0
        float a = t / 8;
        if (a < 1) { float r = 0.9f + 2.4f * ease(a); for (int i = 0; i < 17; i++) { float f = i / 16f, b = (f - 0.5f) * 1.9f; X[i] = 0.5f + cos(b) * r + 0.05f * sin(i * 2.7f); Y[i] = 0.83f + 0.45f * sin(PI * f) - 0.5f * a + 0.04f * sin(i * 1.9f + t); Z[i] = sin(b) * r; W[i] = (0.04f + 0.3f * sin(PI * f) * (0.7f + 0.6f * rnd(i, 2))) * (1 - a) * p * 0.8f; } rope(m, 17, 5, 0.68f, 0.68f, t); }
        for (int i = 0, n = m.some(22, 12); i < n; i++) {
            float wait = 4 * rnd(i, 1), k = (t - wait) / (7 + 3 * rnd(i, 2)), b = (i / (n - 1f) - 0.5f) * 1.95f + 0.1f * (rnd(i, 3) - 0.5f), far = len * (0.5f + 0.55f * rnd(i, 4)), up = 0.5f + 1.3f * rnd(i, 5);
            if (k <= 0) continue;
            float c = Math.min(1, k), q = 0.8f + (far - 0.8f) * c, x = cos(b) * q, z = sin(b) * q, y = 0.02f + 1.08f * (1 - c * c) + up * 3 * c * (1 - c);
            if (k < 1) { float vy = -2.16f * c + up * 3 * (1 - 2 * c); drop(m, x, y, z, cos(b) * (far - 0.8f), vy, sin(b) * (far - 0.8f), (0.13f + 0.1f * rnd(i, 6)) * p, 0.74f); if (i % 3 == 0) chunk(m, LAVA, x, y, z, 0.3f * p, t * 0.8f + i, i); }
            else { float since = (t - wait - 9) / (dur - wait - 9), left = 1 - smooth((since - 0.55f) / 0.45f); slab(m, x, 0.05f + 0.004f * i, z, (0.6f + 0.45f * rnd(i, 7)) * p * ease((k - 1) * 4) * left, i * 1.7f); if (k < 1.7f) { float c2 = (k - 1) / 0.7f; if (i % 4 == 0) crown(m, x, 0.05f, z, 0.5f * p, 0.6f, c2, 4, i, 0.08f * p); else for (int j = 0; j < 2; j++) drop(m, x + (j - 0.5f) * c2 * 0.7f, 0.1f + 1.6f * c2 * (1 - c2), z + (j - 0.5f) * c2 * 0.5f, j - 0.5f, 1 - 2 * c2, 0, 0.08f * p * (1 - c2), 0.75f); } }
            if (i % 5 == 0 && k > 1) smoke(m, x, 0.4f + (k - 1) * 0.5f, z, 0.35f, (k - 1) / 1.2f, 0.45f, i, t);
        }
    }

    /** Lava Whip: a thick lash of liquid rock that swings out wide from the right hand and cracks nine blocks ahead. */
    private static void whip(MagicMesh m, float t, float dur, float len, float p) {
        float out = ease(t / (0.38f * dur)), crack = clamp((t - 0.38f * dur) / (0.62f * dur)), left = 1 - smooth((crack - 0.6f) / 0.4f), s = smooth(t / (0.42f * dur));
        float tx = 1.4f + (len - 1.4f) * out, tz = 3.2f * (1 - s) * (1 - s * 0.3f), ty = -0.4f + 1.1f * sin(PI * s) - 0.45f * s;
        int n = 24;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), wave = sin(f * 8.2f - t * 0.9f) * sin(PI * f) * (1.9f * (1 - 0.6f * smooth(crack * 2.5f)) + 0.15f), curl = cos(f * 11f - t * 1.1f) * sin(PI * f) * (0.75f - 0.5f * smooth(crack * 2.5f));
            X[i] = mix(1.35f, tx, f); Y[i] = mix(-0.75f, ty, f) + 0.7f * sin(PI * f) * (1 - crack) + curl - 0.55f * crack * sin(PI * f); Z[i] = mix(0.75f, tz, f) + wave;
            W[i] = p * left * (i == n - 1 ? 0.04f : (0.32f - 0.22f * f) * (1 + 0.3f * sin(i * 2.4f - t)) * (0.5f + 0.5f * smooth(f * 5))); }
        if (left > 0.05f) { for (int i = 0; i < n; i++) W[i] *= 1.15f; crag(m, n, 6, 0.66f, 0.86f, t);
            for (int i = 2; i < n - 1; i += 3) chunk(m, i % 2 == 0 ? OBS : STONE, X[i], Y[i] + W[i] * 0.7f, Z[i], (0.2f + W[i] * 0.7f) * left, i + t * 0.2f, i * 2);
            for (int i = 3; i < n; i += 2) { float k = frac(t * 0.12f + rnd(i, 2)); drop(m, X[i], Y[i] - k * k * 1.2f, Z[i], 0, -1, 0, 0.08f * p * (1 - k) * left, 0.75f); } }
        if (crack <= 0) return;
        float ty2 = -0.85f;
        ripple(m, len, ty2 + 0.2f, 0, 1, 0, 0, 2.3f * p, crack * 1.6f, GLOW); ripple(m, len, ty2 + 0.2f, 0, 0, 1, 0, 1.9f * p, crack * 1.4f, WHITE);
        crown(m, len, ty2, 0, 1.9f * p, 1.7f, crack, 8, 3, 0.2f * p);
        debris(m, len, ty2, 0, -1.6f, 2.0f * p, 1.0f, crack, 9, 2, 0.34f);
        m.light(len, ty2 + 0.3f, 0, 1.8f * p, GLOW, clamp(1 - crack * 3));
        for (int i = 0; i < 3; i++) smoke(m, len - 0.5f + i * 0.5f, ty2 + 0.4f + crack, (i - 1) * 0.8f, 0.7f, crack * 1.2f, 0.55f, i, t);
    }

    /** Molten Stride: two slabs of obsidian ride a slick of magma, throwing up wings of melt on both sides; behind them the slick crusts over. */
    private static void stride(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 9), x = len * go, floor = -0.97f, cool = 0.5f * smooth((t - 12) / (dur - 16)), gone = smooth((t - dur + 8) / 8), wide = 1.05f * p * (1 - 0.6f * gone);
        int n = m.some(22, 10);
        for (int j = 0; j <= 4; j++) for (int i = 0; i <= n; i++) { float f = i / (float) n, u = j / 2f - 1, px = -0.3f + (x + 0.9f) * f, z = u * wide * (0.35f + 0.65f * smooth(f * 4)) * (1 - 0.7f * smooth((f - 0.86f) / 0.14f)) * (1 + 0.22f * sin(f * 17 + j));
            m.node(px, floor + 0.05f + (j == 0 || j == 4 ? -0.03f : 0.06f) - 0.4f * gone, z, 0.4f, 0.4f, j == 0 || j == 4 ? blend(ROCK, heat(0.45f - cool), 0.4f) : melt(px, z, t * 0.2f, 0.72f, cool)); }
        m.net(MOON, false, n + 1);
        for (int i = 0, k = m.some(12, 6); i < k; i++) { float f = (i + 0.5f) / k, px = len * f, born = 9 * f * f, g = ease((t - born - 7) / 8) * (1 - gone); if (px < x) slab(m, px, floor + 0.14f, (rnd(i, 1) - 0.5f) * wide * 1.3f, 0.75f * g, i * 1.9f); }
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 5; i++) {
            float f = (i + 0.4f) / 5, born = 2 + 6 * f * f, k = (t - born) / 12; if (k <= 0 || k >= 1) continue;
            float bx = len * f, high = (0.7f + 0.9f * f) * (1 - 0.35f * smooth((f - 0.7f) * 4)), g = ease(k * 2);
            for (int j = 0; j < 8; j++) { float a = j / 7f * g; X[j] = bx - 1.1f * a - 0.6f * k; Y[j] = floor + high * (3.3f * a - 3.0f * a * a) * (1 - k * k); Z[j] = side * (0.55f + 2.0f * a * (0.6f + 0.4f * f)); W[j] = p * 0.3f * (1 - k) * (j == 7 ? 0.35f : j == 6 ? 1.0f : 1 - 0.1f * j); }
            rope(m, 8, 5, 0.85f - 0.3f * k, 0.7f - 0.2f * k, t + i);
            drop(m, X[7] - 0.3f, Y[7] - k, Z[7] + side * 0.4f * k, -0.5f, -k, side, 0.12f * (1 - k), 0.8f);
        }
        float ride = 1 - smooth((t - 11) / 5);
        for (int side = -1; side <= 1; side += 2) plate(m, x + 0.25f, floor + 0.3f, side * 0.34f, -0.25f, 1, 0, 0.55f * ride * p, 0.14f, 3 + side, 0.1f);
        float a = (t - 8) / 14; if (a > 0 && a < 1) { shock(m, len, floor, 0, 2.6f * p, a); crown(m, len + 1.3f, floor, 0, 1.6f, 0.45f, a, 6, 7, 0.14f); }
        for (int i = 0, k = m.some(10, 5); i < k; i++) { float f = (i + 0.5f) / k, born = 9 * f * f; smoke(m, len * f, floor + 0.3f + (t - born) * 0.04f, (rnd(i, 9) - 0.5f) * 1.6f, 0.55f, (t - born - 4) / (dur - born - 6), 0.45f, i, t); }
        m.halo(x, floor + 0.3f, 0, 0.5f, 1.4f, alpha(GLOW, 0.4f * ride));
    }

    /** Slag Shower: a dull grey clot of slag, seamed with a few embers, that tumbles out trailing ash (five are sent in a fan). */
    private static void slag(MagicMesh m, float t, float dur, float len, float p) {
        float e = clamp(t / dur), x = 1.4f + (len - 1.4f) * e, grow = ease(t / 2) * (1 - smooth((t - dur + 1.5f) / 1.5f)), s = Math.max(1.0f, p);
        float y = 0.5f * sin(PI * e);
        chunk(m, SLAG, x, y, 0, 1.5f * s * grow, t * 0.43f, t * 0.61f);
        chunk(m, LAVA, x + 0.25f, y - 0.2f, 0, 1.0f * grow, t * 0.61f, t * 0.43f);
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + t * 0.6f; point3(m, x, y + cos(a) * 0.5f, sin(a) * 0.5f, -0.5f, cos(a) * 0.9f, sin(a) * 0.9f, 0.3f * grow, 0.26f * grow, 0.3f, 0.7f, 4, t, 0xFF262120, 0xFF9A8A82, 1); }
        if (t < 7) { ripple(m, 1.7f, 0, 0, 1, 0, 0, 1.6f, t / 7, GLOW); for (int i = 0; i < 8; i++) { float a = i * TAU / 8, q = 0.5f + 1.3f * ease(t / 7); chunk(m, SLAG, 1.7f, sin(a) * q, cos(a) * q, 0.34f * (1 - t / 7), t + i, i); } }
        m.halo(x, y, 0, 0.9f, 1.8f * grow, alpha(GLOW, 0.5f));
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = (i + 0.5f) / n, at = 2 + (len - 2) * f, age = t - dur * f * 0.95f, side = i % 2 == 0 ? 1 : -1; if (age <= 0) continue; float k = age / 14, fade = 1 - smooth((t - dur + 4) / 4);
            puff(m, at, 0.3f * k, side * (0.5f + 1.4f * ease(k)), 0.45f + 0.6f * Math.min(1, k), 0xFF1F1B1A, 0xFF857870, 0.95f * fade * (1 - 0.45f * Math.min(1, k)), i, t); drop(m, at, 0.3f - 2.2f * k * k, side * (0.3f + 1.0f * ease(k)), 0.4f, -k, side, 0.14f * fade, 0.8f); chunk(m, SLAG, at, 0.2f - 1.5f * k * k, side * (0.5f + 1.5f * ease(k)), 0.55f * fade * (1 - 0.3f * Math.min(1, k)), age * 0.6f, i); }
        for (int i = 0; i < 3; i++) { float back = 0.6f + i * 0.55f, a = t * 0.5f + i * 2.1f; if (x - back > 1.2f) chunk(m, SLAG, x - back, y + cos(a) * 0.45f, sin(a) * 0.45f, (0.42f - 0.09f * i) * grow, t + i, i * 2); }
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float back = 0.5f + i * 0.6f; if (x - back > 1.5f) puff(m, x - back, y + 0.12f * i * sin(i * 2.4f) * 0.6f, 0.14f * sin(i * 3.1f), 0.28f + 0.055f * i, 0xFF4A4644, 0xFFB0A49E, 0.75f * grow * (1 - i / 10f), i, t); }
        float back = Math.min(x - 1.2f, 2.6f); if (back > 0.3f) { for (int i = 0; i < 8; i++) { float f = i / 7f; X[i] = x - back * (1 - f); Y[i] = y - 0.3f * (1 - f) - 0.1f; Z[i] = 0.08f * sin(i * 1.8f - t); W[i] = (0.02f + 0.16f * f * f) * grow; } rope(m, 8, 5, 0.35f, 0.66f, t); }
    }

    /** Molten Fist: a great blocky fist of cooled rock, its knuckles white-hot, punching out from beside the right shoulder through rings of heat. */
    private static void fist(MagicMesh m, float t, float dur, float len, float p) {
        float wind = smooth(t / 3), e = ease((t - 2) / 5), gone = smooth((t - dur + 6) / 6), x = mix(1.9f, len, e), z = mix(1.5f, 0.05f, e), y = mix(-0.75f, -0.25f, e);
        float s = 0.1f * (p / 0.875f) * (0.5f + 0.5f * wind) * (1 + 0.25f * e) * (1 - gone);
        figure(m, FIST, x, y, z, s, PI / 2 + 0.22f * (1 - e), 0, -0.6f * (1 - e));
        m.halo(x + 8 * s, y, z, 0.6f, 1.6f * (1 - gone), alpha(GLOW, 0.6f * wind));
        if (e > 0.05f && gone < 0.7f) for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.8f; for (int j = 0; j < 8; j++) { float f = j / 7f, q = 0.85f - 0.25f * (1 - f); X[j] = x - 2.6f * (1 - f) * e; Y[j] = y + cos(a + f * 1.2f) * q; Z[j] = z + sin(a + f * 1.2f) * q; W[j] = 0.16f * f * (1 - gone); } rope(m, 8, 5, 0.5f, 0.95f, t); }
        for (int i = 0; i < 2; i++) { float k = (t - 3 - i * 2.5f) / 8; ripple(m, mix(1.9f, len, 0.35f + 0.4f * i), mix(-0.7f, -0.25f, 0.6f), mix(1.0f, 0.1f, 0.6f), 1, 0.1f, -0.15f, 1.5f + 0.5f * i, k, i == 0 ? GLOW : WHITE); }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float k = frac(t * 0.09f + rnd(i, 3)), a = i * 2.4f; if (t > 3) drop(m, x - 0.4f - 1.5f * k, y + cos(a) * 0.9f - k * k, z + sin(a) * 0.9f, -1, -k, 0, 0.09f * (1 - k) * (1 - gone), 0.9f - 0.3f * k); }
    }

    /** Pyroclastic Surge: a tumbling wall of hot ash that rolls out low and wide, orange in its belly, with rocks bouncing in it. */
    private static void surge(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / 17), front = 1.8f + (len - 1.8f) * go, gone = smooth((t - dur + 14) / 14), floor = 0;
        int n = m.some(28, 16);
        float fire = 1 - gone, open = smooth(t / 4);
        for (int c = 0; c < 5; c++) { float side = (c - 2) / 2f; for (int i = 0; i < 7; i++) { float f = i / 6f, x = 1.2f + (front - 0.6f - 1.2f * rnd(c, 16) - 1.2f) * f, z = side * (0.4f + 0.55f * (x - 1.2f)) + ((i % 2 == 0 ? 0.4f : -0.4f) + rnd(c * 7 + i, 17) - 0.5f) * smooth(f * 3); X[i] = x; Y[i] = floor + 0.04f; Z[i] = z; W[i] = (0.03f + 0.15f * rnd(c * 7 + i, 18)) * (i == 6 ? 0.1f : 1) * fire * open; } if (fire > 0.05f) crag(m, 7, 3, 0.56f, 0.7f, t); }
        for (int i = 0, k = m.some(6, 3); i < k; i++) { int beat = (int) (t / 3) + i * 7; float side = (rnd(beat, 19) - 0.5f) * 1.8f, x = front - 0.4f - 2.2f * rnd(beat, 20), z = side * (0.4f + 0.55f * (x - 1.2f)); if (t > 6 && gone < 0.5f) arc(m, x, floor + 2.0f + rnd(beat, 21), z, x + 0.8f * (rnd(beat, 22) - 0.5f), floor + 3.4f + rnd(beat, 23), z + 1.6f * (rnd(beat, 24) - 0.5f), 6, 0.45f, 0.11f, beat, 1, 1, 0xFFB8340C, GLOW, WHITE); }
        for (int i = 0; i < 13; i++) { float side = (i - 6) / 6f, x = front + 0.35f - 0.9f * side * side + 0.35f * rnd(i, 12), z = side * (0.4f + 0.62f * (front - 1.2f)), high = (i % 2 == 0 ? 1.9f : 1.1f) * (0.75f + 0.35f * sin(t * 0.9f + i * 2.1f)) * fire * smooth(t / 6);
            if (high > 0.1f) { point3(m, x, floor, z, 0.55f * high, high, side * 0.25f, 0.32f, 0.24f, 0.28f, 0.75f, 4, i + t * 0.1f, heat(0.42f), heat(0.64f), 1); point3(m, x + 0.12f, floor, z, 0.3f * high, high * 0.55f, 0, 0.2f, 0.18f, 0.3f, 0.75f, 4, i - t * 0.1f, heat(0.72f), heat(0.92f), 1); } }
        for (int i = 0, k = m.some(9, 5); i < k; i++) { float side = (i - (k - 1) / 2f) / (k / 2f) * 0.85f, up = smooth((t - 5 - rnd(i, 13) * 4) / 7) * fire; if (up < 0.05f) continue; ash(m, front - 0.5f - 0.6f * side * side, floor + (1.7f + 1.3f * rnd(i, 14)) * up + 0.15f * sin(t * 0.3f + i), side * (0.3f + 0.55f * (front - 1.2f)), (0.65f + 0.3f * rnd(i, 15)) * up, 0.4f - 0.2f * clamp(t / dur), i + 60 + (int) (t * 0.2f) * 41); }
        for (int i = 0; i < n; i++) {
            float lane = rnd(i, 1), f = (i + 0.5f) / n, born = 9 * (1 - f) * rnd(i, 2), k = clamp((t - born) / 9); if (k <= 0) continue;
            float x = 1.8f + (front - 1.8f) * (0.25f + 0.75f * f) * (0.85f + 0.15f * rnd(i, 3)), half = 0.5f + 0.58f * (x - 1.5f), z = (frac(i * 0.618f) * 2 - 1) * half,
                    r = (0.25f + 0.07f * (x - 1.5f) + 0.22f * lane) * ease(k) * (1 - 0.65f * gone), roll = t * 0.28f + i * 1.7f;
            float y = floor + r * (0.55f + 0.35f * Math.abs(sin(roll))) + gone * (0.4f + lane);
            ash(m, x + 0.15f * cos(roll), y, z + 0.1f * sin(roll), r * 1.05f, (i % 3 == 0 ? 0.5f : 0.22f) - 0.2f * clamp(t / dur), i + (int) (t * 0.2f) * 41);
            puff(m, x - 0.2f, y + r * 0.9f, z, r * 1.45f, 0xFF1A1514, 0xFFA08C82, 0.8f * (1 - gone), i + 7, t);
            if (i % 3 == 0) puff(m, x + 0.4f * r, y + r * (1.4f + 0.5f * sin(roll)), z + r * 0.9f * sin(i * 2.4f), r * 0.9f, 0xFF262020, 0xFFBCAAA0, 0.75f * (1 - gone), i + 31, t);
            if (i % 5 == 2) chunk(m, i % 2 == 0 ? STONE : BLOCK, x + 0.5f * r, y + r * 0.9f, z - 0.4f * r, 0.75f * r, roll, i);
        }
        for (int i = 0, k = m.some(18, 8); i < k; i++) { float c = (t - 1 - 6 * rnd(i, 4)) / 20; if (c <= 0 || c >= 1) continue; float x = 1.8f + (len - 0.8f) * ease(c) * (0.5f + 0.5f * rnd(i, 5)), z = (rnd(i, 6) * 2 - 1) * (0.4f + 0.55f * (x - 1.5f)); chunk(m, i % 3 == 0 ? BLOCK : i % 3 == 1 ? STONE : LAVA, x, floor + 0.2f + Math.abs(sin(c * 9 + i)) * (1 - c) * 1.1f, z, 0.34f * (1 - 0.6f * c), c * 14 + i, i); }
        for (int i = 0, k = m.some(18, 8); i < k; i++) { float c = frac(t * 0.07f + rnd(i, 8)), x = 2.2f + (front - 2) * rnd(i, 9), z = (rnd(i, 10) * 2 - 1) * (0.4f + 0.5f * (x - 1.5f)); if (t > 4) drop(m, x, floor + 0.3f + c * 2.2f, z, 0.6f, 1, 0, 0.06f * (1 - c) * (1 - gone), 0.85f); }
        float a = t / 10; if (a < 1) { ripple(m, 1.8f, 0.7f, 0, 1, 0, 0, 1.6f, a, GLOW); }
        for (int i = 0; i < 3; i++) m.halo(front - 0.5f, floor + 0.6f, (i - 1) * (0.45f * front - 0.4f), 0.8f, 1.5f, alpha(GLOW, 0.3f * (1 - gone) * smooth(t / 5)));
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 1 -> pool(m, t, dur, r);
            case 2 -> eruption(m, t, dur);
            case 5 -> splash(m, t, dur, r * 4, r);                                                   // a cone's power is a quarter of its reach
            case 13 -> surge(m, t, dur, r * 4);
            case 8 -> crust(m, t, dur);
            case 12 -> flow(m, t, dur);
            case 14 -> supervolcano(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Magma Pool: a lake of magma inside a ring of black blocks, rafts of magma block turning on it, bubbles that swell and spit. */
    private static void pool(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 9), left = 1 - smooth((t - dur + 12) / 12);
        lake(m, 0, 0.1f - 0.4f * (1 - left), 0, r * (0.2f + 0.78f * in), t, 0.45f * (1 - left));
        for (int i = 0, k = m.some(22, 12); i < k; i++) { float a = (i + 0.4f * rnd(i, 2)) * TAU / k, g = ease((t - 2 - 4 * rnd(i, 3)) / 6) * left, s = 0.62f + 0.34f * rnd(i, 4); chunk(m, i % 4 == 0 ? OBS : STONE, cos(a) * r, s * (0.25f + 0.2f * rnd(i, 6)) - s * (1 - g), sin(a) * r, s * (0.5f + 0.5f * g), 0.3f * (rnd(i, 7) - 0.5f), -a + 0.3f * rnd(i, 8)); }
        for (int i = 0, k = m.some(8, 5); i < k; i++) { float q = r * (0.3f + 0.55f * rnd(i, 1)), a = i * 2.4f + t * 0.018f, g = ease((t - 5 - i) / 8) * left, s = 0.45f + 0.35f * rnd(i, 5); chunk(m, BLOCK, cos(a) * q, 0.1f + 0.05f * sin(t * 0.11f + i * 2) - s * (1 - g) * 0.7f - s * 0.16f, sin(a) * q, s * g, 0.14f * sin(t * 0.07f + i), i + t * 0.01f); }
        for (int i = 0, k = m.some(5, 3); i < k; i++) {                                                                           // spouts: a bubble swells, bursts, throws magma high
            float c = t / 24f + i / 5f, f = frac(c); int o = (int) c * 5 + i; float a = o * 2.4f, q = r * (i == 0 ? 0.1f : 0.35f + 0.45f * rnd(o, 6)), x = cos(a) * q, z = sin(a) * q; if (in * left < 0.85f) continue;
            if (f < 0.45f) lump(m, x, 0.12f, z, 0.55f * smooth(f / 0.45f), 0.68f, ASH, i, t);
            else crown(m, x, 0.15f, z, 1.0f, 2.4f, (f - 0.45f) / 0.55f, 5, o, 0.18f);
        }
        for (int i = 0, k = m.some(9, 4); i < k; i++) { float f = frac(t * 0.02f + rnd(i, 8)), a = i * 2.4f, q = r * (0.3f + 0.6f * rnd(i, 9)); smoke(m, cos(a) * q, 0.4f + 2.4f * f, sin(a) * q, 0.7f, f, 0.45f * in * left, i, t); }
        float o = t / 14; if (o < 1) { shock(m, 0, 0.1f, 0, r * 1.3f, o); crown(m, 0, 0.2f, 0, r * 0.7f, 2.2f, o, 8, 1, 0.24f); }
        m.halo(0, 0.5f, 0, 0.8f, r * 0.9f, alpha(GLOW, 0.3f * in * left));
    }

    /** Eruption: four small volcanoes break out of the ground one after another down the line, each bigger, each shooting its own column. */
    private static void eruption(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 7) / 7);
        for (int o = -1; o <= 1; o += 2) { int n = 12; float reach = 1.2f + 9.4f * ease(t / 7); for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = 1.0f + (reach - 1) * f; Y[i] = 0.05f; Z[i] = o * (0.18f + 0.45f * rnd(i, o + 3)) * (i % 2 == 0 ? 1 : 0.3f); W[i] = 0.13f * left * (0.4f + 0.6f * f); } rope(m, n, 4, 0.6f, 0.85f, t); }
        for (int i = 0; i < 4; i++) {
            float born = 1 + i * 2.6f, up = ease((t - born) / 4), x = 2.4f + i * 2.6f, s = (0.056f + 0.015f * i) * (0.6f + 0.4f * up), high = 20 * s, z = i == 3 ? 0 : i % 2 == 0 ? 0.95f : -0.95f; if (up <= 0) continue;
            figure(m, CONE, x, -high * (1 - up) - high * (1 - left), z, s, i * 0.7f, 0, 0);
            float k = (t - born - 2) / (dur - born - 3); if (k <= 0) continue;
            float jet = ease(k * 4) * (1 - smooth((k - 0.45f) / 0.4f)), top = high * left, reach = (2.2f + 1.0f * i) * jet;
            if (jet > 0.04f) { for (int j = 0; j < 8; j++) { float f = j / 7f; X[j] = x + 0.14f * sin(j * 1.9f - t) * f; Y[j] = top - 0.2f + reach * f; Z[j] = z + 0.14f * cos(j * 1.6f - t) * f; W[j] = (0.3f + 0.08f * i) * jet * (j == 7 ? 0.6f : 1 + 0.35f * sin(j * 2.3f - t * 0.8f)); } crag(m, 8, 6, 0.9f, 0.68f, t); gout(m, x, top + reach, z, (0.8f + 0.22f * i) * jet, i, t); }
            crown(m, x, top + reach * 0.85f, z, 1.1f + 0.3f * i, 0.7f + 0.2f * i, (k - 0.08f) * 1.2f, 4, i, 0.15f + 0.02f * i);
            debris(m, x, top + 0.3f, z, 0, 1.6f + 0.3f * i, 1.0f + 0.3f * i, k, 4, i * 3, 0.36f + 0.06f * i);
            smoke(m, x, top + reach + 0.5f + k, z, 0.7f + 0.2f * i, k * 1.1f, 0.7f, i, t);
            shock(m, x, 0, z, 1.8f + 0.3f * i, (t - born) / 9);
        }
    }

    /** Obsidian Crust: blades of black glass burst up and clap shut on the body, leaving a shell of plates and a slow circle of shards; it shatters at the end. */
    private static void crust(MagicMesh m, float t, float dur) {
        float end = smooth((t - dur + 16) / 16);
        float a = t / 18;
        if (a < 1) {                                                                                                            // the clap
            float up = ease(t / 6), in = smooth((t - 9) / 9), q = 2.1f - 1.7f * in, s = 0.062f * up * (1 - 0.8f * in);
            for (int i = 0; i < 9; i++) { float b = i * TAU / 9 + 0.3f; figure(m, SHARD, cos(b) * q, -22 * s * (1 - up) + 0.5f * in, sin(b) * q, s * (i % 2 == 0 ? 1 : 0.75f), PI / 2 - b, 0, 0.6f * in * (i % 2 == 0 ? 1 : -1)); }
            shock(m, 0, 0, 0, 3.0f, a);
        }
        float worn = smooth((t - 12) / 6) * (1 - end);
        if (worn > 0.02f) {
            for (int i = 0, n = m.some(12, 8); i < n; i++) { float b = i * TAU / n + 0.25f, y = 0.28f + 0.95f * frac(i * 0.382f); chunk(m, i % 4 == 3 ? BLOCK : OBS, cos(b) * 0.46f, y, sin(b) * 0.46f, 0.27f * worn, 0.25f * sin(i), -b); }
            for (int i = 0; i < 5; i++) { float b = i * TAU / 5 + t * 0.045f, y = 0.12f + 0.14f * sin(t * 0.09f + i * 1.9f); figure(m, SHARD, cos(b) * 1.35f, y, sin(b) * 1.35f, 0.045f * worn, PI / 2 - b, 0, 0.14f * sin(t * 0.05f + i)); drop(m, cos(b) * 1.35f, y - 0.02f, sin(b) * 1.35f, 0, -1, 0, 0.06f * worn, 0.75f); }
            for (int i = 0; i < 7; i++) { float b = i * TAU / 7; slab(m, cos(b) * 1.05f, 0.05f, sin(b) * 1.05f, 0.8f * worn, b); }
        }
        float c = (t - 16) / 10; if (c > 0 && c < 1) { ripple(m, 0, 0.9f, 0, 0, 1, 0, 1.7f, c, 0xFF8A62C8); m.halo(0, 0.9f, 0, 0.9f, 1.3f, alpha(0xFF6A3AA8, 0.7f * (1 - c))); }
        if (end > 0) debris(m, 0, 0.8f, 0, 0, 2.0f, 0.5f, end, 14, 5, 0.3f);
    }

    /** Lava Flow: the ground splits into two broken banks and a river of magma pushes down between them with rafts of crust riding on it. */
    private static void flow(MagicMesh m, float t, float dur) {
        float front = 1.2f + 13 * ease(t / 18), left = 1 - smooth((t - dur + 14) / 14), cool = 0.5f * (1 - left);
        int n = m.some(36, 18);
        for (int j = 0; j <= 6; j++) for (int i = 0; i <= n; i++) { float f = i / (float) n, x = 1 + (front - 1) * f, u = j / 3f - 1, half = 1.4f * (0.3f + 0.7f * smooth((x - 1) / 2.5f)) * (1 - 0.5f * smooth((x - front + 1.2f) / 1.2f)), z = u * half + 0.12f * sin(x * 2.3f);
            m.node(x, 0.1f + 0.12f * (1 - u * u) + 0.04f * sin(x * 3 - t * 0.5f) - 0.4f * (1 - left), z, 0.4f, 0.4f, j == 0 || j == 6 ? blend(ROCK, heat(0.5f - cool), 0.45f) : melt(x, z, t * 0.22f, 0.70f, cool)); }
        m.net(MOON, false, n + 1);
        for (int side = -1; side <= 1; side += 2) for (int i = 0, k = m.some(13, 8); i < k; i++) { float x = 1.6f + 12.6f * i / (k - 1f), born = 18 * (1 - (float) Math.cbrt(1 - clamp((x - 1.2f) / 13.01f))), g = ease((t - born) / 4) * left, s = 0.55f + 0.45f * rnd(i, side + 2);
            if (g > 0.05f) chunk(m, rnd(i, side + 5) < 0.3f ? OBS : STONE, x + 0.3f * (rnd(i, side + 6) - 0.5f), s * 0.3f - s * (1 - g), side * (1.55f + 0.2f * rnd(i, side + 3)) + 0.12f * sin(x * 2.3f), s * g, side * 0.45f, i * 1.3f); }
        for (int i = 0, k = m.some(10, 5); i < k; i++) { float x = 1.5f + frac(rnd(i, 1) + t * 0.016f) * 12.5f, z = (rnd(i, 2) - 0.5f) * 1.5f, s = 0.3f + 0.25f * rnd(i, 3); if (x < front - 0.6f) { if (i % 3 == 0) chunk(m, BLOCK, x, 0.12f, z, s * 1.3f * left, 0.2f * sin(t * 0.1f + i), i + t * 0.02f); else plate(m, x, 0.3f - 0.4f * (1 - left), z, 0.12f * sin(t * 0.1f + i), 1, 0.1f, s * left, 0.09f, i, 0.3f); } }
        float push = 1 - smooth((t - 20) / 8);
        if (push > 0.05f && t < 28) { for (int i = 0; i < 9; i++) { float u = i / 4f - 1; X[i] = front - 0.7f * u * u; Y[i] = 0.35f + 0.35f * (1 - u * u) + 0.12f * sin(i * 2 + t); Z[i] = u * 1.3f; W[i] = (0.12f + 0.32f * (1 - u * u)) * push; } rope(m, 9, 6, 0.85f, 0.85f, t); crown(m, front, 0.3f, 0, 1.3f, 1.3f, frac(t / 7f), 5, (int) (t / 7), 0.14f * push); }
        for (int i = 0; i < 8; i++) { float x = 2.6f + i * 1.45f, c = (t - 4 - i * 2.2f) / 15; int side = i % 2 == 0 ? 1 : -1; if (c <= 0 || c >= 1) continue; for (int j = 0; j < 7; j++) { float f = j / 6f * ease(c * 2); X[j] = x + 0.9f * f; Y[j] = 0.2f + 2.6f * (2.6f * f - 2.2f * f * f) * (1 - c * c); Z[j] = side * (0.8f + 1.8f * f); W[j] = (j == 6 ? 0.1f : 0.34f - 0.03f * j) * (1 - c); } rope(m, 7, 5, 0.8f - 0.3f * c, 0.66f - 0.2f * c, t + i); }
        for (int i = 0, k = m.some(9, 4); i < k; i++) { float f = frac(t * 0.022f + rnd(i, 8)), x = 2 + 11.5f * rnd(i, 9); if (x < front) smoke(m, x, 0.5f + 1.8f * f, (rnd(i, 10) - 0.5f) * 2, 0.7f, f, 0.45f * left, i, t); }
        for (int i = 0; i < 4; i++) { float x = 3 + i * 3.2f; if (x < front) m.halo(x, 0.35f, 0, 0.6f, 1.5f, alpha(GLOW, 0.3f * left)); }
    }

    /** Supervolcano: fissures split the land all round, slabs of ground heave up, a wall of magma stands out of the ring and runs outward while bombs rain. */
    private static void supervolcano(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 12) / 12), crack = ease(t / 7);
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.2f; for (int j = 0; j < 7; j++) { float f = j / 6f, q = 1.1f + (r - 1.1f) * f * crack, b = a + (j % 2 == 0 ? 0.09f : -0.09f) * (j == 0 ? 0 : 1); X[j] = cos(b) * q; Y[j] = 0.02f; Z[j] = sin(b) * q; W[j] = (0.06f + 0.24f * sin(PI * Math.min(1, f * 0.9f + 0.05f))) * left; } crag(m, 7, 4, 0.66f, 0.56f, t); }
        for (int i = 0, n = m.some(9, 6); i < n; i++) {                                                                           // the land itself stands up, tipped outward
            float a = i * TAU / n + 0.55f, up = ease((t - 4 - i % 3) / 7) * left, s = 1.0f + 0.45f * rnd(i, 3), q = r * 0.84f + 0.4f * up; if (up < 0.05f) continue;
            float x = cos(a) * q, z = sin(a) * q;
            chunk(m, i % 3 == 0 ? OBS : STONE, x, s * 0.34f - s * 0.85f * (1 - up), z, s * (0.55f + 0.45f * up), 0.5f, PI / 2 - a);
            chunk(m, BLOCK, cos(a + 0.2f) * (q - 0.9f), 0.2f - 0.8f * (1 - up), sin(a + 0.2f) * (q - 0.9f), 0.5f * up, 0.35f, i);
        }
        float e = (t - 6) / (dur - 8);
        if (e > 0 && e < 1) {
            float hi = 2.1f * ease(e * 4) * (1 - smooth((e - 0.45f) / 0.55f)), q = r * (0.66f + 0.34f * ease(e * 1.3f));
            int n = m.some(48, 24);
            for (int j = 0; j <= 2; j++) for (int i = 0; i <= n; i++) { float a = i % n * TAU / n, w = q + (j - 1) * 0.8f * (1 + 0.4f * rnd(i % n, 6 + j));      // the fissure ring itself, open and boiling
                m.node(cos(a) * w, j == 1 ? 0.35f + 0.25f * sin(i * 1.7f + t * 0.4f) : 0.04f, sin(a) * w, 0.4f, 0.4f, j == 1 ? melt(cos(a) * w, sin(a) * w, t * 0.3f, 0.74f, 0.4f * e) : blend(ROCK, heat(0.45f - 0.3f * e), 0.6f)); }
            m.net(MOON, false, n + 1);
            for (int i = 0, k = m.some(14, 8); i < k; i++) {                                                                  // the jets that stand out of it
                float a = i * TAU / k + 0.1f + 0.12f * rnd(i, 3), tall = hi * (i % 2 == 0 ? 0.6f + 0.3f * rnd(i, 4) : 0.95f + 0.45f * rnd(i, 5)); if (tall < 0.15f) continue;
                for (int j = 0; j < 7; j++) { float f = j / 6f, w = q + 0.9f * f * f; X[j] = cos(a + 0.008f * sin(j * 2 - t * 0.6f)) * w; Y[j] = tall * f; Z[j] = sin(a + 0.008f * sin(j * 2 - t * 0.6f)) * w; W[j] = (j == 6 ? 0.18f : 0.68f - 0.42f * f + 0.1f * sin(j * 2.4f - t * 0.9f + i)) * (1 - 0.6f * e); }
                crag(m, 7, 5, 0.88f - 0.3f * e, 0.68f - 0.25f * e, t);
                chunk(m, i % 2 == 0 ? STONE : BLOCK, cos(a) * (q + 1.1f), tall + 0.3f + 0.5f * e, sin(a) * (q + 1.1f), 0.4f * (1 - e), t * 0.2f + i, i);
            }
            shock(m, 0, 0.05f, 0, r * 1.15f, e * 1.4f);
        }
        for (int i = 0, n = m.some(4, 3); i < n; i++) {                                                                           // bombs out of the sky
            float k = (t - 8 - i * 4.5f) / 18; if (k <= 0) continue; float a = i * 2.4f + 0.4f, q = r * (0.45f + 0.5f * rnd(i, 9)), x = cos(a) * q, z = sin(a) * q;
            if (k < 1) { float c = 1 - k, y = 0.3f + 7.5f * c * (1 - 0.2f * c) * Math.min(1, k * 8), px = x * (0.55f + 0.45f * k), pz = z * (0.55f + 0.45f * k); PaintFigure.rest(); PaintFigure.bend(0, t * 0.3f + i, t * 0.2f, i); BOMB.draw(m, px, y, pz, 0.075f, 0, 0, -99, 99, 0.1f, 0xFFFFFFFF); smoke(m, px * 0.95f, y + 0.9f, pz * 0.95f, 0.6f, 0.3f, 0.6f, i, t); }
            else { crown(m, x, 0.1f, z, 1.6f, 1.2f, (k - 1) * 1.6f, 4, i, 0.2f); shock(m, x, 0, z, 2.0f, (k - 1) * 1.8f); }
        }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float f = frac(t * 0.018f + rnd(i, 10)), a = i * 2.4f, q = r * (0.65f + 0.35f * rnd(i, 11)); smoke(m, cos(a) * q, 2.6f + 3.0f * f, sin(a) * q, 1.0f, f, 0.45f * left * smooth((t - 8) / 8), i, t); }
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 4 -> bombBlast(m, t, dur, p);
            case 9 -> geyser(m, t, dur, p);
            case 10 -> slagHit(m, t, dur, p);
            case 11 -> fistHit(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Volcanic Bomb bursting: the rock flies apart in blocks, a wide crown of magma leaps out and a pillar of black smoke climbs. */
    private static void bombBlast(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), r = 3.0f * p, floor = -1;
        lump(m, 0, 0, 0, r * 0.5f * ease(e * 6) * (1 - smooth((e - 0.15f) / 0.4f)), 0.9f - e, ASH, 3, t);
        crown(m, 0, -0.5f, 0, r, r * 0.9f, e * 1.1f, 11, 2, 0.4f);
        debris(m, 0, 0, 0, floor, r * 1.15f, r * 0.55f, e, 18, 4, 0.55f);
        shock(m, 0, floor, 0, r * 1.25f, e * 1.7f);
        float spread = ease(e * 2.2f);
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * 2.4f, q = r * (0.2f + 0.7f * rnd(i, 1)) * spread; slab(m, cos(a) * q, floor + 0.07f + 0.004f * i, sin(a) * q, 0.95f * p * spread * (1 - smooth((e - 0.7f) / 0.3f)), a); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float k = e * 1.15f - 0.04f * i, a = i * 2.4f; smoke(m, cos(a) * 0.35f * r * k, 0.2f + r * 1.15f * k * (0.3f + 0.1f * i), sin(a) * 0.35f * r * k, r * (0.28f + 0.03f * i), k, 0.85f, i, t); }
        m.light(0, 0, 0, r * 0.9f, GLOW, clamp(1 - e * 3.5f));
        sparks(m, 0, 0, 0, r * 1.2f, e * 1.5f, 20, 5, WHITE, 0xFFD8480C);
    }

    /** Magma Geyser: the ground bursts into one tall fat column of magma that lifts, mushrooms and rains back, with small spouts all round. */
    private static void geyser(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), up = ease(t / 6), down = smooth((e - 0.62f) / 0.38f), floor = -0.98f, r = 3.0f * p, high = 6.6f * p / 1.33f * up * (1 - 0.85f * down);
        lake(m, 0, floor + 0.05f - 0.4f * down, 0, r * 0.95f * ease(t / 5), t, 0.5f * down);
        for (int i = 0, n = m.some(11, 8); i < n; i++) { float a = i * TAU / n, g = ease((t - rnd(i, 1) * 3) / 4) * (1 - down), s = 0.75f + 0.4f * rnd(i, 2); chunk(m, i % 3 == 0 ? OBS : STONE, cos(a) * 1.45f, floor + s * 0.3f * g - s * 0.6f * (1 - g), sin(a) * 1.45f, s * g, 0.55f, PI / 2 - a); }
        if (high > 0.3f) {
            for (int i = 0; i < 14; i++) { float f = i / 13f; X[i] = 0.14f * sin(i * 1.3f - t * 0.55f) * f; Y[i] = floor + high * f; Z[i] = 0.14f * cos(i * 1.7f - t * 0.55f) * f; W[i] = (0.98f - 0.4f * f + 0.34f * smooth((f - 0.72f) / 0.2f) + 0.14f * sin(i * 2.1f - t * 0.9f)) * (1 - 0.75f * down) * (i == 13 ? 0.6f : 1); }
            crag(m, 14, 9, 0.8f, 0.62f, t);
            for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(i * 0.19f + t * 0.06f), a = i * 2.4f, q = 0.95f - 0.35f * f; chunk(m, i % 2 == 0 ? BLOCK : STONE, cos(a) * q, floor + high * f, sin(a) * q, (0.3f + 0.2f * rnd(i, 3)) * (1 - down), t * 0.3f + i, -a); }
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(i * 0.137f + t * 0.045f), a = i * 2.4f + t * 0.03f, q = (1.05f - 0.42f * f) * (1 - 0.75f * down), ca = cos(a), sa = sin(a);
                if (ca * (m.eye(0)) + sa * (m.eye(2)) > -1) plate(m, ca * q, floor + high * f, sa * q, ca, 0.15f, sa, (0.34f + 0.3f * rnd(i, 6)) * (1 - down) * smooth(f * 6), 0.12f, i, 0.4f); }
            gout(m, 0, floor + high, 0, 1.7f * p / 1.33f * (1 - down), 5, t);
            crown(m, 0, floor + high, 0, r * 0.8f, 1.1f, (e - 0.1f) * 1.3f, 8, 1, 0.3f);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n + 0.4f, k = (t - 2 - i % 3 * 2) / (dur * 0.7f); if (k <= 0 || k >= 1) continue; float x = cos(a) * r * 0.78f, z = sin(a) * r * 0.78f, h = 2.4f * ease(k * 4) * (1 - smooth((k - 0.4f) / 0.6f));
            for (int j = 0; j < 5; j++) { float f = frac(j / 5f + t * 0.07f); drop(m, x + 0.1f * sin(j * 2.1f), floor + h * f, z + 0.1f * cos(j * 1.7f), 0, 1, 0, 0.3f * (1 - 0.5f * f) * (1 - k), 0.82f - 0.2f * f); }
            chunk(m, LAVA, x, floor + h, z, 0.5f * (1 - k), t * 0.3f + i, i);
            for (int j = 0; j < 3; j++) { float b = j * TAU / 3 + i, c = frac(k * 2.5f + j * 0.33f); drop(m, x + cos(b) * 0.8f * c, floor + h + 0.9f * c * (1 - c) - 0.8f * c * c, z + sin(b) * 0.8f * c, cos(b), 1 - 3 * c, sin(b), 0.15f * (1 - c) * (1 - k), 0.8f); } }
        debris(m, 0, floor + 2.0f, 0, floor, r * 1.1f, 2.2f, e, 12, 8, 0.45f);
        shock(m, 0, floor, 0, r * 1.3f, e * 2.2f);
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float k = e * 1.2f - 0.06f * i, a = i * 2.4f; smoke(m, cos(a) * (0.6f + k), floor + high + 0.6f + 1.8f * k, sin(a) * (0.6f + k), 1.0f, k, 0.6f, i, t); }
        m.halo(0, floor + 1.5f, 0, 1.4f, r, alpha(GLOW, 0.35f * (1 - down)));
    }

    /** Slag Shower landing: the clot smashes into grey shards, leaves a hot puddle that crusts over and coughs up ash. */
    private static void slagHit(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), r = 3.4f * Math.max(0.7f, p), floor = -0.95f, left = 1 - smooth((e - 0.7f) / 0.3f);
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * 2.4f, k = Math.min(1, e * 1.8f), q = r * (0.45f + 0.55f * rnd(i, 1)) * ease(k); chunk(m, SLAG, cos(a) * q, Math.max(floor + 0.15f, r * (0.5f + 0.5f * rnd(i, 2)) * 3.8f * k * (1 - k) - 0.95f * k * k), sin(a) * q, (0.42f + 0.34f * rnd(i, 3)) * left, k * 9 + i, i); }
        lake(m, 0, floor + 0.04f, 0, r * 0.7f * ease(e * 5) * left, t, 0.55f * e);
        float jut = ease(e * 7) * left;                                                                                          // slag jumps up in jagged grey spikes, hot at the root
        if (jut > 0.05f) for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.3f, q = i == 0 ? 0 : 0.65f + 0.5f * rnd(i, 7), high = (i == 0 ? 3.2f : 1.3f + 1.3f * rnd(i, 8)) * jut, lean = i == 0 ? 0 : 0.35f, ca = cos(a), sa = sin(a);
            point3(m, ca * q, floor, sa * q, ca * lean * high, high, sa * lean * high, 0.36f, 0.3f, 0.25f, 0.8f, 5, a, 0xFF231D1C, 0xFF94847B, 1);
            point3(m, ca * q * 1.25f, floor, sa * q * 1.25f, ca * lean * high * 0.5f, high * 0.45f, sa * lean * high * 0.5f, 0.2f, 0.2f, 0.3f, 0.8f, 4, a + 1, heat(0.55f), heat(0.85f - 0.4f * e), 1); }
        crown(m, 0, -0.6f, 0, r * 0.75f, 2.6f, e * 1.4f, 7, 3, 0.26f);
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * 2.4f, k = e * 1.1f - 0.03f * i; if (k > 0) puff(m, cos(a) * r * 0.55f * k, -0.2f + 2.6f * k * (0.5f + rnd(i, 4)), sin(a) * r * 0.55f * k, r * (0.22f + 0.3f * k), 0xFF1F1B1A, 0xFF857870, 0.85f * (1 - smooth((k - 0.35f) / 0.65f)), i, t); }
        m.light(0, 0, 0, r * 0.6f, GLOW, clamp(1 - e * 4));
    }

    /** Molten Fist landing: a white-hot hit, rings stood up across the way of the blow and magma and rock hurled on forward. */
    private static void fistHit(MagicMesh m, float t, float dur, float p) {
        float wait = 4, e = clamp((t - wait) / (dur - wait)), r = 2.5f * p; if (t < wait) return;
        lump(m, 0.2f, -0.1f, 0, 1.0f * p * ease(e * 6) * (1 - smooth(e / 0.45f)), 0.92f - e, ASH, 7, t); shock(m, 0.5f, -0.95f, 0, r * 1.2f, e * 1.5f);
        crown(m, 0.3f, -0.2f, 0, r * 0.9f, 1.3f, e * 1.3f, 7, 9, 0.22f * p);
        ripple(m, 0, -0.1f, 0, 1, 0, 0, r, e * 1.3f, WHITE); ripple(m, 0.7f, -0.1f, 0, 1, 0, 0, r * 1.35f, e * 1.2f - 0.1f, GLOW);
        m.light(0, -0.1f, 0, 1.6f * p, GLOW, clamp(1 - e * 3));
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                                                                           // the blow goes on: a cone of gouts forward
            float a = i * TAU / n, g = ease(e * 2), q = r * (0.5f + 0.5f * rnd(i, 1)) * g, x = (1.2f + 1.6f * rnd(i, 2)) * g * p; if (e > 0.85f) break;
            for (int j = 0; j < 4; j++) { float f = 0.4f + 0.2f * j; drop(m, x * f, -0.1f + sin(a) * q * f - 0.9f * e * e * f, cos(a) * q * f, x, sin(a) * q - 1.8f * e * e, cos(a) * q, (0.11f + 0.05f * j) * p * (1 - e), 0.95f - 0.45f * e); }
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * 2.4f, k = ease(e * 1.5f), q = r * 0.9f * rnd(i, 3); chunk(m, i % 2 == 0 ? BLOCK : STONE, k * (1 + 2.2f * rnd(i, 4)) * p, Math.max(-1.45f, sin(a) * q * k - 1.4f * e * e), cos(a) * q * k, 0.34f * (1 - e * e), e * 9 + i, i); }
        for (int i = 0; i < 4; i++) smoke(m, 0.4f + e, -0.2f + 0.4f * i * e, (i - 1.5f) * 0.7f * e, 0.7f, e * 1.1f, 0.6f, i, t);
    }
}
