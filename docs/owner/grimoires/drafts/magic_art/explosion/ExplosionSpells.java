package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Explosion Magic, one drawing for every page: the charges are objects (bombs, kegs, shells, plates), what they do is pressure, a short flash, shock rings, fire that folds into smoke, and thrown ground. */
final class ExplosionSpells extends MagicArt {
    private static final String[] PAGES = {"burst_shot", "chain_detonation", "grand_explosion", "heat_sphere", "blast_step", "flash_bang", "powder_burst", "delayed_charge", "shockwave_ring", "cluster_bomb",
        "blast_ward", "blast_leap", "carpet_blast", "volatile_ground", "megaton_crater"};
    private static final int KIT = NAMES.length - 1, SMOKE_PIC = MagicMesh.SMOKE;
    private static final PaintFigure BOMB = new PaintFigure("explosion_bomb", KIT), KEG = new PaintFigure("explosion_keg", KIT), CHARGE = new PaintFigure("explosion_charge", KIT), SHELL_BOMB = new PaintFigure("explosion_shell", KIT),
        DROP = new PaintFigure("explosion_drop", KIT), CANISTER = new PaintFigure("explosion_canister", KIT), PLATE = new PaintFigure("explosion_plate", KIT), CLOD = new PaintFigure("explosion_clod", KIT);
    private static final int SHELL = 0xFF3A2620, METAL = 0xFFB56A3A, SMOKE = 0xFF9A8E88, DARK = 0xFF4B423F, FIRE = 0xFFFFA136, WHITE = 0xFFFFF4CC, HOT = 0xFFF26412, RED = 0xFF9E2208, GOLD = 0xFFFFCE4A, SOOT = 0xFF1C1412;

    @Override String[] pages() { return PAGES; }

    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip) {
        if (size < 0.004f) return; PaintFigure.rest(); f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, 0xFFFFFFFF);
    }

    // ------------------------------------------------------------------ shared pieces
    /** The twelve corners and twenty faces of a cut ball. */
    private static final float[][] CORNER = {{-.526f, .851f, 0}, {.526f, .851f, 0}, {-.526f, -.851f, 0}, {.526f, -.851f, 0}, {0, -.526f, .851f}, {0, .526f, .851f}, {0, -.526f, -.851f}, {0, .526f, -.851f}, {.851f, 0, -.526f}, {.851f, 0, .526f}, {-.851f, 0, -.526f}, {-.851f, 0, .526f}};
    private static final int[][] TRI = {{0, 11, 5}, {0, 5, 1}, {0, 1, 7}, {0, 7, 10}, {0, 10, 11}, {1, 5, 9}, {5, 11, 4}, {11, 10, 2}, {10, 7, 6}, {7, 1, 8}, {3, 9, 4}, {3, 4, 2}, {3, 2, 6}, {3, 6, 8}, {3, 8, 9}, {4, 9, 5}, {2, 4, 11}, {6, 2, 10}, {8, 6, 7}, {9, 8, 1}};
    private static final float[] VX = new float[12], VY = new float[12], VZ = new float[12];
    /** A faceted fireball: burning flat faces, each under a dark shell plate that leaves bright cracks round it; as {@code hot} falls the shell closes and turns to smoke colour. At most 24 faces when small, 72 when big. */
    private static void ball(MagicMesh m, float x, float y, float z, float r, float hot, int smoke, int seed, float t) {
        if (r < 0.02f) return;
        float a = seed * 1.7f + t * 0.07f, ca = cos(a), sa = sin(a), b = seed * 0.9f + t * 0.05f, cb = cos(b), sb = sin(b);
        for (int i = 0; i < 12; i++) { float w = r * (0.68f + 0.68f * rnd(i + seed * 17, 3)), px = CORNER[i][0] * ca - CORNER[i][2] * sa, pz = CORNER[i][0] * sa + CORNER[i][2] * ca, py = CORNER[i][1] * cb - pz * sb; pz = CORNER[i][1] * sb + pz * cb;
            VX[i] = x + px * w; VY[i] = y + py * w; VZ[i] = z + pz * w; }
        for (int f = 0; f < 20; f++) {
            int i = TRI[f][0], j = TRI[f][1], k = TRI[f][2];
            float cx = (VX[i] + VX[j] + VX[k]) / 3, cy = (VY[i] + VY[j] + VY[k]) / 3, cz = (VZ[i] + VZ[j] + VZ[k]) / 3, nx = cx - x, ny = cy - y, nz = cz - z;
            if (nx * (m.eye(0) - cx) + ny * (m.eye(1) - cy) + nz * (m.eye(2) - cz) <= 0) continue;
            if (r < 0.95f) { facet(m, x, y, z, r, VX[i], VY[i], VZ[i], VX[j], VY[j], VZ[j], VX[k], VY[k], VZ[k], hot, smoke, f + seed * 29); continue; }
            float w = 0.9f + 0.36f * rnd(f + seed * 23, 4), mx = x + nx * w, my = y + ny * w, mz = z + nz * w;          // a big ball: each face crumples round a knob of its own
            for (int e = 0; e < 3; e++) { int u = TRI[f][e], v = TRI[f][(e + 1) % 3]; facet(m, x, y, z, r, VX[u], VY[u], VZ[u], VX[v], VY[v], VZ[v], mx, my, mz, hot, smoke, f * 3 + e + seed * 29); }
        }
    }
    /** One three cornered face of a fireball: burning, and most often under a ragged dark plate that leaves bright cracks. */
    private static void facet(MagicMesh m, float x, float y, float z, float r, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float hot, int smoke, int seed) {
        float gx = (ax + bx + cx) / 3, gy = (ay + by + cy) / 3, gz = (az + bz + cz) / 3, nx = gx - x, ny = gy - y, nz = gz - z, l = Math.max(1e-4f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz)); nx /= l; ny /= l; nz /= l;
        int glow = hot < 0.1f ? blend(SOOT, smoke, clamp(0.45f + 0.55f * ny)) : heat(Math.min(0.82f, hot + 0.3f * (rnd(seed, 5) - 0.35f)));
        three(m, ax, ay, az, bx, by, bz, cx, cy, cz, glow);
        if (hot < 0.1f || rnd(seed, 8) > 1.15f - hot * 0.6f) return;
        float i = 0.08f + 0.3f * rnd(seed, 9), j = 0.08f + 0.3f * rnd(seed, 10), k = 0.08f + 0.3f * rnd(seed, 11), o = r * 0.05f;
        three(m, mix(ax, gx, i) + nx * o, mix(ay, gy, i) + ny * o, mix(az, gz, i) + nz * o, mix(bx, gx, j) + nx * o, mix(by, gy, j) + ny * o, mix(bz, gz, j) + nz * o, mix(cx, gx, k) + nx * o, mix(cy, gy, k) + ny * o, mix(cz, gz, k) + nz * o,
                shade(0xFF140907, blend(0xFF7E240A, smoke, clamp(1 - hot * 1.6f)), nx, ny, nz));
    }
    private static void three(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, int col) {
        m.node(ax, ay, az, 0.4f, 0.4f, col); m.node(bx, by, bz, 0.4f, 0.4f, col); m.node(cx, cy, cz, 0.4f, 0.4f, col); m.node(cx, cy, cz, 0.4f, 0.4f, col);
        m.net(MOON, false, 2);
    }

    /** A boiling fireball that folds into smoke, {@code e} 0..1; {@code up} 1 = it sits on the ground and goes upwards. About 30 faces a lump and 16 a puff. */
    private static void fire(MagicMesh m, float x, float y, float z, float r, float e, int lumps, float up, int seed, float t) {
        if (e <= 0 || e >= 1) return;
        float open = ease(e * 3.4f), hot = 1.05f - 1.6f * e, gone = smooth((e - 0.34f) / 0.34f);
        if (e < 0.42f) for (int i = 0, n = Math.min(12, lumps + 3); i < n; i++) { float wx = way(i, n, 0), wy = way(i, n, 1), wz = way(i, n, 2), a = r * 0.55f * open, l = r * (0.45f + 0.55f * rnd(i, seed + 7)) * open * (1 - e / 0.42f); if (up > 0) wy = Math.abs(wy); point3(m, x + wx * a, y + wy * a + r * 0.4f * up * e, z + wz * a, wx * l, wy * l, wz * l, r * 0.15f * (1 - e / 0.42f), 0, 0.2f, 1, 4, i + seed, HOT, GOLD, 1); }
        if (gone < 1) for (int i = 0; i < lumps; i++) { float wx = way(i, lumps, 0), wy = way(i, lumps, 1), wz = way(i, lumps, 2), d = r * 0.70f * open * (0.7f + 0.45f * rnd(i, seed)) * (1 - 0.4f * gone); if (up > 0) wy = Math.abs(wy) * 1.1f; ball(m, x + wx * d, y + wy * d + r * 0.5f * up * e, z + wz * d, r * (0.26f + 0.22f * rnd(i, seed + 1)) * open * (1 - gone * gone), hot + 0.5f * (rnd(i, seed + 2) - 0.6f), SMOKE, i + seed, t); }
        float c = clamp((e - 0.12f) / 0.88f);
        for (int i = 0, n = Math.max(3, lumps * 3 / 5); i < n; i++) { float a = i * 2.4f + seed, d = r * (0.4f + 0.5f * rnd(i, seed + 3)) * (0.7f + 0.55f * e); puff(m, x + cos(a) * d, y + r * (way(i, n, 1) * 0.5f * (1 - up) + up * (0.1f + 0.8f * rnd(i, seed + 4))) + r * 0.7f * e, z + sin(a) * d, r * (0.40f + 0.34f * c), DARK, SMOKE, 0.82f * smooth(c * 4) * (1 - smooth((c - 0.4f) / 0.6f)), i + seed, t); }
        if (e < 0.16f) m.light(x, y + 0.3f * r * up, z, r * 1.3f, WHITE, 0.8f * (1 - e / 0.16f));
    }

    /** A ring of pressure across n: a dark rim behind an orange and a white edge, so it reads by day. */
    private static void shock(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float e) {
        if (e <= 0 || e >= 1) return;
        ripple(m, x, y, z, nx, ny, nz, r * 1.06f, e, 0xFF5A2A14); ripple(m, x, y, z, nx, ny, nz, r, e, FIRE); ripple(m, x, y, z, nx, ny, nz, r * 0.88f, e, WHITE);
    }

    /** A star of solid spikes that shoots out and breaks off its middle: the force of a bang. {@code low} -1 = all round, 0 = only upwards and level. 12 faces a spike. */
    private static void burstStar(MagicMesh m, float x, float y, float z, float r, float e, int n, float low, int dark, int light, int seed) {
        if (e <= 0 || e >= 1) return;
        float out = ease(e * 2.2f), in = smooth((e - 0.15f) / 0.85f);
        for (int i = 0; i < n; i++) {
            float wx = way(i, n, 0), wy = way(i, n, 1), wz = way(i, n, 2); if (low >= 0) wy = Math.abs(wy) * 0.9f - low;
            float l = r * (0.65f + 0.55f * rnd(i, seed)), a = l * in * 0.95f, b = l * out - a; if (b < 0.05f) continue;
            point3(m, x + wx * a, y + wy * a, z + wz * a, wx * b, wy * b, wz * b, r * 0.085f * (1 - in), 0, 0.3f, 1, 4, i, dark, light, 1);
        }
    }

    /** Torn blocks of ground and stones thrown from a point, falling to {@code floor}. About 30 faces a block, 20 a stone. */
    private static void thrown(MagicMesh m, float x, float y, float z, float reach, float high, float e, int n, float size, float floor, int seed) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < n; i++) {
            float a = i * 2.39996f + seed, v = 0.55f + 0.65f * rnd(i, seed), q = reach * v * ease(e * 1.25f), h = y + high * (0.5f + rnd(i, seed + 2)) * 4 * e * (1 - 0.95f * e) - (y - floor) * e * e, s = size * (0.6f + 0.6f * rnd(i, seed + 1)) * (1 - smooth((e - 0.8f) / 0.2f));
            if (h < floor) h = floor;
            if (i % 3 == 0) fig(m, CLOD, x + cos(a) * q, h, z + sin(a) * q, s * 0.11f, a, e * 7 + i);
            else rock(m, x + cos(a) * q, h, z + sin(a) * q, s * 0.42f, i + e * 9, SHELL, e < 0.3f ? blend(0xFFFF9A3C, 0xFF8A766C, e / 0.3f) : 0xFF8A766C);
        }
    }

    /** A low wall of compressed air and dust at radius q. {@code n} + 1 knots round, 3 high. */
    private static void wall(MagicMesh m, float q, float foot, float high, int low, int top, float thick, int n) {
        if (thick < 0.03f) return;
        for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) {
            float a = i * TAU / n, f = j / 3f, k = q * (1 + 0.09f * sin(f * PI) + 0.03f * sin(a * 7));
            m.node(cos(a) * k, foot + high * f, sin(a) * k, 0.5f, 0.5f, alpha(j < 2 ? low : top, thick * (j == 0 ? 0.7f : j == 1 ? 0.75f : j == 2 ? 0.5f : 0)));
        }
        m.net(SOFT, false, n + 1);
    }

    /** Burnt ground: a soft black disk, and cracks that glow and go out. */
    private static void scorch(MagicMesh m, float x, float y, float z, float r, float glow, float left) {
        if (left < 0.03f) return;
        m.sign(SOFT, false, x, y, z, 0, 1, 0, r * 1.25f, 0, alpha(SOOT, 0.82f * left));
        m.sign(CRACK, false, x, y + 0.02f, z, 0, 1, 0, r, x + z, alpha(blend(SOOT, HOT, glow), left));
    }

    /** The charge the magic is known by: a burning core in two crossed brass hoops. */
    private static void core(MagicMesh m, float x, float y, float z, float r, float turn, float beat) {
        if (r < 0.015f) return; ball(m, x, y, z, r * (0.78f + 0.14f * beat), 0.62f + 0.38f * beat, SMOKE, 1, turn * 3);
        for (int i = 0; i < 2; i++) { float a = turn + i * PI / 2; hoop(m, x, y, z, cos(a), 0.35f, sin(a), r * 1.12f, r * 0.10f, r * 0.18f, turn, 8, SHELL, blend(METAL, FIRE, beat), 1); }
        m.halo(x, y, z, r, r * (1.6f + 1.0f * beat), alpha(FIRE, 0.4f + 0.3f * beat));
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> burstShot(m, t, dur, len, p);
            case 2 -> grandCast(m, t, dur, len);
            case 3 -> heatCast(m, t, dur, len, p);
            case 4 -> blastStep(m, t, dur, len);
            case 6 -> powder(m, t, dur, len);
            case 9 -> clusterCast(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Burst Shot: a brass-hooped charge kicked forward by its own back-blasts; each leaves a ring of powder smoke hanging wide in the air; it goes off where it ends. It flies 1.6 blocks a tick, like the server's bolt. */
    private static void burstShot(MagicMesh m, float t, float dur, float len, float p) {
        float ta = clamp(len / 1.6f / (dur - 18)) * (dur - 18), go = clamp(t / ta), x = len * go, h = (t - ta) / (dur - ta);
        if (t < ta) {
            core(m, Math.max(0.7f, x), 0, 0, 0.8f * p * ease((t + 1) / 3f), t * 0.7f, 0.5f + 0.5f * sin(t * 2.4f));
            for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4, l = Math.min(x, 2.2f); point3(m, x - 0.5f, cos(a) * 0.55f * p, sin(a) * 0.55f * p, -l, cos(a) * 1.1f * p, sin(a) * 1.1f * p, 0.2f * p, 0, 0.15f, 0.4f, 4, a, HOT, GOLD, 1); }
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.6f, l = Math.min(x, 5.5f); m.streak(STREAK, true, x, cos(a) * 0.65f * p, sin(a) * 0.65f * p, -l, cos(a) * 0.9f * p, sin(a) * 0.9f * p, 0.13f * p, alpha(WHITE, 0.95f), alpha(HOT, 0)); }
        }
        burstStar(m, 1.5f, 0, 0, 2.5f * p, t / 8f, 12, -1, HOT, WHITE, 3);
        for (int i = 0; i < 4; i++) {
            float at = 1.7f + i * (len - 2) * 0.25f, born = at / 1.6f, e = (t - born) / 16; if (at > len - 0.6f || e <= 0 || e >= 1) continue;
            float r = (1.0f + 1.6f * ease(e) - 0.08f * i) * p, thin = 1 - smooth((e - 0.4f) / 0.6f);
            hoop(m, at, 0, 0, 1, 0, 0, r, 0.09f * thin, 0.09f * thin, i + t * 0.05f, 20, RED, e < 0.3f ? GOLD : FIRE, 1);
            ripple(m, at, 0, 0, 1, 0, 0, r * 1.35f, e, WHITE);
            for (int k = 0, n = m.some(5, 3); k < n; k++) { float a = k * TAU / n + i * 0.8f; puff(m, at - 0.2f, cos(a) * r, sin(a) * r, 0.42f * p * (0.7f + e), DARK, 0xFFC9B6A6, 0.75f * thin, i * 7 + k, t); }
        }
        if (h > 0) {
            fire(m, len, 0, 0, 2.8f * p, h, m.some(11, 6), 0, 40, t);
            burstStar(m, len, 0, 0, 3.8f * p, h * 1.8f, 14, -1, HOT, GOLD, 9);
            thrown(m, len, 0, 0, 3.4f * p, 1.1f, h, m.some(9, 4), 0.65f, -1.6f, 3);
            shock(m, len, 0, 0, 1, 0, 0, 3.6f * p, h * 1.6f);
        }
    }

    /** Grand Explosion, in flight: a great boiling ball inside three turning rings, a winding tail of fire and smoke behind it. One block a tick, like the server's bolt. */
    private static void grandCast(MagicMesh m, float t, float dur, float len) {
        float x = 0.8f + (len - 0.8f) * clamp(t / dur), in = ease((t + 1) / 6f), left = 1 - smooth((t - dur + 3) / 3), r = 1.2f * in * left;
        ball(m, x, 0, 0, r, 0.80f, SMOKE, 3, t);
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float a = i * 2.4f + t * 0.5f; ball(m, x + way(i, n, 0) * 0.65f * r, way(i, n, 1) * 0.75f * r + 0.1f * sin(a), way(i, n, 2) * 0.75f * r, r * 0.48f, 0.66f + 0.25f * sin(a * 2), SMOKE, i, t * 2); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + t * 0.4f, l = r * (0.9f + 0.7f * frac(t * 0.21f + i * 0.37f)); point3(m, x, cos(a) * r * 0.7f, sin(a) * r * 0.7f, -l, cos(a) * l * 0.8f, sin(a) * l * 0.8f, r * 0.2f, 0, 0.2f, 1, 4, i, HOT, GOLD, 1); }
        for (int k = 0; k < 3; k++) { float a = t * (0.34f + 0.06f * k) + k * 2.1f; hoop(m, x, 0, 0, 0.55f + 0.45f * cos(a), sin(a), cos(a * 0.8f + k), r * (1.8f + 0.24f * k), r * 0.09f, r * 0.13f, t * 0.2f, 20, SHELL, k == 1 ? GOLD : METAL, 1); }
        m.halo(x, 0, 0, r, r * 2.8f, alpha(HOT, 0.55f * left));
        for (int i = 1, n = m.some(10, 5); i <= n; i++) {
            float bx = x - i * 1.1f; if (bx < 1.6f) break; float a = i * 0.9f - t * 0.45f, q = 0.7f + 0.13f * i, s = r * (0.55f - 0.035f * i);
            for (int k = 0; k < 2; k++) ball(m, bx, sin(a + k * PI) * q, cos(a + k * PI) * q, s, 0.74f - 0.06f * i, SMOKE, i * 3 + k, t);
            if (i % 2 == 0) puff(m, bx, sin(a + 1.6f) * q, cos(a + 1.6f) * q, s * 1.8f, DARK, SMOKE, 0.6f * left, i, t);
        }
        for (int i = 0; i < 4; i++) {
            float born = 1 + i * 7, e = (t - born) / 14; if (e <= 0 || e >= 1) continue;
            float rr = 1.4f + 1.7f * ease(e), thin = (1 - smooth((e - 0.4f) / 0.6f)) * left;
            hoop(m, 1.6f + born, 0, 0, 1, 0, 0, rr, 0.1f * thin, 0.1f * thin, i, 24, RED, e < 0.3f ? GOLD : FIRE, 1);
            shock(m, 1.6f + born, 0, 0, 1, 0, 0, rr * 1.25f, e * 1.4f);
        }
        float g = 1 - clamp(t / 8);
        if (g > 0) { for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n, q = 0.8f + 2.6f * g; m.streak(STREAK, true, 1.6f, cos(a) * q, sin(a) * q, 0.5f, -cos(a) * 1.1f * g, -sin(a) * 1.1f * g, 0.13f, alpha(HOT, 0), alpha(GOLD, g + 0.2f)); }
            burstStar(m, 1.6f, 0, 0, 2.8f, t / 8f, 12, -1, HOT, WHITE, 7); }
    }

    /** Heat Sphere, in flight (1.2 blocks a tick): a white-gold faceted ball of pure heat in a cage of thin rings, two broad bands of heat winding behind it; at the end it swells into a ribbed dome of heat and goes out. No smoke. */
    private static void heatCast(MagicMesh m, float t, float dur, float len, float p) {
        float ta = clamp(len / 1.2f / (dur - 18)) * (dur - 18), x = len * clamp(t / ta), h = (t - ta) / (dur - ta), in = ease((t + 1) / 4f);
        if (h <= 0) {
            float r = 0.85f * p * in, cx = Math.max(0.9f, x);
            m.lamp(-0.4f, 0.7f, 0.6f, -0.3f, 0xFFF26412); m.globe(MOON, false, cx, 0, 0, r, t * 0.11f, 0xFFFFE27A, LAMP);
            m.light(cx, 0, 0, r * 1.4f, WHITE, 0.55f); m.halo(cx, 0, 0, r, r * 2.6f, alpha(0xFFFF8A10, 0.55f));
            for (int k = 0; k < 3; k++) { float a = t * 0.5f + k * PI / 3; hoop(m, cx, 0, 0, k == 0 ? cos(a) : 0.25f, k == 1 ? cos(a) : sin(a), k == 2 ? cos(a) : sin(a * 0.7f), r * (1.6f + 0.14f * k), r * 0.07f, r * 0.07f, a, 20, 0xFFC2400C, 0xFFFFCE4A, 1); }
            for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n - t * 0.25f, q = r * (2.3f + 0.6f * sin(t + i * 2)); point3(m, cx, cos(a) * r * 1.1f, sin(a) * r * 1.1f, -0.4f, cos(a) * (q - r), sin(a) * (q - r), r * 0.15f, 0, 0.2f, 1, 4, i, 0xFFF26412, 0xFFFFE27A, 1); }
            float back = Math.min(x - 1.3f, 11);
            if (back > 0.3f) for (int s = 0; s < 2; s++) { for (int i = 0; i <= 22; i++) { float f = i / 22f, a = s * PI + (x - back * f) * 0.75f - t * 0.35f, q = (1.1f + 1.1f * f) * p; m.point(x - back * f, cos(a) * q, sin(a) * q, 0.36f * p * (1 - 0.7f * f), alpha(blend(0xFFFFE27A, 0xFFF26412, f * 1.4f), 1 - f * f * f)); } m.ribbon(RIBBON, false, 2, t * 0.2f); }
            for (int i = 0; i < 4; i++) { float born = 1 + i * 4, e = (t - born) / 14; if (e <= 0 || e >= 1) continue; float rr = (1.0f + 1.5f * ease(e)) * p, thin = 1 - smooth((e - 0.5f) / 0.5f); hoop(m, born * 1.2f + 0.6f, 0, 0, 1, 0, 0, rr, 0.06f * thin, 0.06f * thin, i, 24, 0xFFE8701C, 0xFFFFE27A, 1); ripple(m, born * 1.2f + 0.6f, 0, 0, 1, 0, 0, rr * 1.3f, e, 0xFFFFB83C); }
        } else if (h < 1) {
            float open = ease(h * 2.4f), shut = smooth((h - 0.62f) / 0.38f), r = 3.0f * p * open * (1 - 0.85f * shut);
            m.lamp(-0.4f, 0.7f, 0.6f, -0.2f, 0xFFF26412); m.globe(MOON, false, len, 0, 0, r * 0.34f * (1 + 0.1f * sin(t * 3)), t * 0.1f, 0xFFFFF0A8, LAMP);
            m.shell(SOFT, false, len, 0, 0, r, t * 0.05f, alpha(0xFFFFA828, 0.55f * (1 - shut)), RIM);
            for (int k = 0; k < 4; k++) { float a = k * PI / 4 + t * 0.09f; hoop(m, len, 0, 0, cos(a), 0, sin(a), r, 0.09f * p, 0.09f * p, t * 0.1f, 24, 0xFFC2400C, 0xFFFFCE4A, 1); }
            hoop(m, len, 0, 0, 0, 1, 0, r * 1.03f, 0.14f * p, 0.12f * p, -t * 0.2f, 28, 0xFFF26412, 0xFFFFE27A, 1);
            if (h < 0.3f) m.light(len, 0, 0, 2.0f * p, WHITE, 1 - h / 0.3f);
            burstStar(m, len, 0, 0, 4.2f * p, h * 1.3f, 16, -1, 0xFFF26412, 0xFFFFE27A, 4);
            sparks(m, len, 0, 0, 3.6f * p, h, m.some(20, 8), 7, WHITE, HOT); shock(m, len, 0, 0, 0, 1, 0, 3.6f * p, h * 1.6f);
        }
    }

    /** Blast Step: a charge goes off at the heels, and the way ahead is a row of pressure rings with burnt steps under it. */
    private static void blastStep(MagicMesh m, float t, float dur, float len) {
        float e = t / dur, left = 1 - smooth((t - dur + 6) / 6);
        fire(m, 0, -0.55f, 0, 1.25f, e * 1.1f, m.some(9, 5), 1, 5, t);
        if (e < 0.7f) for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n, o = ease(e * 3), in = smooth(e / 0.7f); float dy = 0.25f + 0.9f * Math.abs(cos(a)), dz = 1.3f * sin(a); point3(m, -0.2f - 1.4f * in, -0.8f + dy * in, dz * in, -2.0f * o * (1 - 0.6f * in), dy * o, dz * o, 0.17f * (1 - in), 0, 0.3f, 1, 4, i, HOT, GOLD, 1); }
        thrown(m, 0, -0.6f, 0, 2.2f, 0.9f, e * 1.05f, m.some(8, 4), 0.55f, -0.95f, 8);
        shock(m, 0, -0.9f, 0, 0, 1, 0, 2.4f, t / 9);
        int n = Math.max(3, Math.min(6, (int) (len / 1.3f)));
        for (int i = 0; i < n; i++) {
            float x = len * (i + 0.7f) / (n + 0.4f), born = 0.5f + i * 0.8f, k = (t - born) / 11; if (k <= 0 || k >= 1) continue;
            float r = 1.15f + 0.75f * ease(k) - 0.07f * i;
            hoop(m, x, 0, 0, 1, 0, 0, r, 0.11f * (1 - k), 0.07f * (1 - k), i * 0.5f, 20, RED, k < 0.4f ? WHITE : FIRE, 1);
            ripple(m, x, 0, 0, 1, 0, 0, r * 1.25f, k, WHITE);
            for (int j = 0; j < 3; j++) { float a = j * TAU / 3 + i; puff(m, x - 0.3f, -0.8f + 0.2f * j, (j - 1) * 0.7f, 0.45f * (0.5f + k), DARK, 0xFFC9B6A6, 0.55f * (1 - k), i * 3 + j, t); }
        }
        for (int i = 0; i < 5; i++) { float a = i * 1.3f - 2.6f, x = len * ease(t / 6); m.streak(STREAK, true, Math.max(0.2f, x - 4), sin(a) * 1.0f - 0.1f, cos(a * 2) * 1.0f, Math.min(x, 4), 0, 0, 0.07f * left, alpha(HOT, 0), alpha(WHITE, left * (1 - e))); }
        for (int i = 0; i < 6; i++) { float x = len * (i + 0.3f) / 6; if (t > i * 0.7f) scorch(m, x, -0.97f, i % 2 == 0 ? 0.28f : -0.28f, 0.45f, 1 - e * 1.4f, left); }
    }

    /** Powder Burst: black powder is flung out in a cone, a dozen small bangs go off in it, and the black smoke of it rolls on. */
    private static void powder(MagicMesh m, float t, float dur, float len) {
        float e = t / dur, run = ease(t / 9f), left = 1 - smooth((e - 0.6f) / 0.4f);
        for (int i = 0, n = m.some(58, 24); i < n; i++) {                     // the grains
            float u = 0.25f + 0.75f * rnd(i, 1), a = i * 2.39996f, q = (float) Math.sqrt(rnd(i, 2)) * 0.62f, x = 0.9f + (len - 0.6f) * u * ease(t / (6 + 6 * rnd(i, 3))), d = q * x;
            if (e < 0.85f) rock(m, x, cos(a) * d * 0.55f - 0.9f * e * e - 0.15f, sin(a) * d, (0.07f + 0.09f * rnd(i, 4)) * left, i + t * 0.6f, 0xFF120C0C, i % 7 == 0 && e < 0.4f ? HOT : 0xFF4A3C38);
        }
        for (int i = 0, n = m.some(13, 7); i < n; i++) {                      // the bangs, one after another, further and wider
            float u = (i + 0.5f) / n, x = 1.5f + (len - 1.5f) * u, a = i * 2.39996f, d = x * 0.55f * (0.35f + 0.65f * rnd(i, 5)), y = cos(a) * d * 0.45f, z = sin(a) * d, born = u * 7, k = (t - born) / 7;
            burstStar(m, x, y, z, 0.55f + 0.55f * u, k, 8, -1, RED, i % 2 == 0 ? GOLD : FIRE, i);
            if (k > 0 && k < 0.5f) ball(m, x, y, z, (0.22f + 0.18f * u) * ease(k * 4) * (1 - k * 2), 0.9f - k, SMOKE, i, t);
            float s = (t - born - 2) / (dur - born - 2);
            if (s > 0 && s < 1) { float g = (0.14f + 0.2f * u) * ease(s * 3) * (1 - smooth((s - 0.45f) / 0.55f)); for (int j = 0; j < 2; j++) heap(m, x + 0.6f * s + (j - 0.5f) * s, y + 0.5f * s + (j - 0.5f) * 0.7f, z * (1 + 0.15f * s) + (j - 0.5f) * 0.5f, g * (1 - 0.3f * j), 0.8f, 0xFF140E0E, 0xFF5C4E4A, i + j * 7);
                if (s < 0.75f && frac(t * 0.23f + i * 0.37f) < 0.35f) { m.light(x + 0.7f * s, y + 0.3f, z, 0.45f, GOLD, 0.9f); sparks(m, x + 0.7f * s, y + 0.3f, z, 0.9f, frac(t * 0.29f + i * 0.2f), 6, i + (int) t, WHITE, HOT); } puff(m, x, y + 0.3f, z, (0.6f + 0.6f * u) * (0.6f + s), 0xFF1A1414, 0xFF6A5C58, 0.7f * (1 - s), i + 20, t); }
        }
        for (int i = 0; i < 3; i++) { float x = 1.6f + i * (len - 2) / 2.5f; shock(m, x, 0, 0, 1, 0, 0, 0.55f * x + 0.5f, (t - i * 2) / 10f); }
    }

    /** Cluster Bomb, one of four: a black iron bomb tumbles out with its fuse spitting, a ring of smoke where it left the hand and a thread of fire and smoke behind it. 1.8 blocks a tick. */
    private static void clusterCast(MagicMesh m, float t, float dur, float len) {
        float x = 0.9f + (len - 0.9f) * clamp(t / dur), in = ease((t + 1) / 3f), y = 1.7f * sin(PI * clamp(t / dur));
        fig(m, BOMB, x, y, 0, 0.2f * in, t * 0.5f, t * 0.7f);
        burstStar(m, 1.6f, 0, 0, 2.2f, t / 6f, 10, -1, HOT, GOLD, 4);
        float fx = x - 0.3f, fy = y + 1.2f * cos(t * 0.7f), fz = 0.9f * sin(t * 0.7f);
        m.light(fx, fy, fz, 0.8f, GOLD, 0.95f); sparks(m, fx, fy, fz, 1.5f, frac(t * 0.34f), 8, (int) t, WHITE, HOT);
        m.halo(x, y, 0, 0.8f, 1.7f * in, alpha(HOT, 0.55f));
        for (int i = 1; i < 4; i++) if (x - 1.0f * i > 1.4f) ball(m, x - 1.0f * i, y - 0.06f * i, 0, (0.5f - 0.1f * i) * in, 0.95f - 0.18f * i, SMOKE, i, t);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.5f, l = Math.min(x - 0.9f, 2.4f); if (l > 0.3f) point3(m, x - 0.3f, y + cos(a) * 0.5f, sin(a) * 0.5f, -l, cos(a) * 0.9f, sin(a) * 0.9f, 0.24f * in, 0, 0.15f, 0.5f, 4, a, HOT, GOLD, 1); }
        float back = Math.min(x - 0.9f, 7);
        if (back > 0.3f) { for (int i = 0; i <= 10; i++) { float f = i / 10f; m.point(x - 0.6f - back * f, y + 0.15f * sin(f * 7 + t), 0.15f * cos(f * 6), 0.65f * (1 - f) + 0.04f, alpha(blend(GOLD, HOT, f * 2), 1 - f)); } m.ribbon(FLAME, false, 1.5f, t * 0.15f);
            for (int i = 1; i < 5; i++) puff(m, x - back * i / 4.2f, y - 0.05f * i, 0, 0.25f + 0.13f * i, DARK, 0xFFC9B6A6, 0.65f * (1 - i / 5f), i, t); }
        float k = t / 9f; if (k < 1) hoop(m, 1.4f, 0, 0, 1, 0, 0, 0.8f + 1.6f * ease(k), 0.16f * (1 - k), 0.14f * (1 - k), 0, 20, RED, GOLD, 1);
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 1 -> chain(m, t, dur, r);
            case 7 -> charge(m, t, dur, r);
            case 10 -> ward(m, t, dur, r);
            case 12 -> carpet(m, t, dur);
            case 13 -> volatileGround(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    private static float kegX(int i, float r) { return cos(i * TAU / 4 + 0.6f) * r * 0.62f; }
    private static float kegZ(int i, float r) { return sin(i * TAU / 4 + 0.6f) * r * 0.62f; }

    /** Chain Detonation: four powder kegs tied by one burning fuse; one goes up at each of the server's pulses (ticks 0, 10, 20, 30) and sets off the next. */
    private static void chain(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 8) / 8), k = r / 4;
        for (int i = 0; i < 4; i++) {
            float x = kegX(i, r), z = kegZ(i, r), when = 1.5f + i * 10, since = t - when;
            if (since < 0) {
                float soon = clamp(1 + since / 10), shake = soon * soon * 0.07f * sin(t * 4);
                fig(m, KEG, x + shake, 0, z, 0.115f * k * ease((t + 1) / 3f) * (1 + 0.12f * soon * soon), i * 1.3f, 0);
                float top = 2.3f * k;
                m.light(x, top, z, (0.3f + 0.35f * soon) * k, GOLD, 0.9f); sparks(m, x, top, z, 0.8f * k, frac(t * 0.3f + i * 0.4f), 8, i + (int) t, WHITE, HOT);
            } else {
                scorch(m, x, 0.03f + 0.004f * i, z, 1.3f * k, 1 - since / 16, left);
                float e = since / 19;
                fire(m, x, 0.4f * k, z, 2.5f * k, e, m.some(8, 4), 1, i * 9, t);
                for (int q = 0; q < 3; q++) { float g = clamp((e - 0.1f) * 1.3f); puff(m, x + 0.3f * sin(q * 2.4f + i), (1.6f + 1.3f * q) * k + 1.6f * k * g, z + 0.3f * cos(q * 2.4f), (0.6f + 0.25f * q) * k * (0.6f + g), DARK, SMOKE, 0.8f * smooth(g * 4) * (1 - smooth((g - 0.5f) / 0.5f)), i + q, t); }
                burstStar(m, x, 0.6f * k, z, 3.8f * k, since / 9, 12, 0, HOT, GOLD, i);
                thrown(m, x, 0.5f, z, 2.3f * k, 1.6f * k, since / 17, m.some(7, 3), 0.6f, 0.05f, i * 3);
                shock(m, x, 0.1f, z, 0, 1, 0, 2.4f * k, since / 10);
                if (since < 10) wall(m, r * ease(since / 8), 0, 0.55f * k, 0xFFE8CDB0, WHITE, 0.55f * (1 - since / 10), m.some(22, 12));      // every pulse hits the whole field
            }
            int j = (i + 1) % 4; if (j == 0) continue;                        // the fuse to the next keg, and the fire running along it
            float x1 = kegX(j, r), z1 = kegZ(j, r), burn = clamp((t - when) / 8.5f);
            if (burn < 1 && since < 9) {
                for (int q = 0; q < 8; q++) { float g = mix(burn, 1, q / 7f); X[q] = mix(x, x1, g) + 0.25f * k * sin(g * 11 + i) * sin(g * PI); Y[q] = 0.11f; Z[q] = mix(z, z1, g) + 0.25f * k * cos(g * 9 + i) * sin(g * PI); W[q] = 0.085f * k * ease(t / 3f); }
                stem(m, 8, 4, 0xFF4A2A18, 0xFFB08050, FIRE, 0, t);
                if (since > 0) { m.light(X[0], 0.3f, Z[0], 0.55f * k, WHITE, 1); burstStar(m, X[0], 0.2f, Z[0], 0.7f * k, frac(t * 0.33f), 7, 0, HOT, WHITE, i); }
            }
        }
    }

    /** Delayed Charge: a bundle of powder sticks with a timer drops where it was aimed; a ring of twelve lamps counts the two seconds down, a warning beam stands over it and the beeps come faster. */
    private static void charge(MagicMesh m, float t, float dur, float r) {
        float fall = 1 - ease(t / 4f), e = clamp(t / dur), soon = e * e, beat = 0.5f + 0.5f * sin(e * e * 62);
        scorch(m, 0, 0.02f, 0, 1.3f, 0, 0.6f);
        fig(m, CHARGE, 0.07f * soon * sin(t * 5), 3 * fall * fall, 0, 0.15f * (1 + 0.14f * soon * beat), -PI / 2, 0);
        float top = 3.25f + 3 * fall * fall;
        m.light(0, top, 0, 0.6f + 0.7f * beat * (0.4f + soon), beat > 0.6f ? GOLD : HOT, 0.95f);
        sparks(m, 0, top, 0, 1.3f, frac(t * 0.28f), 9, (int) t, WHITE, HOT);
        m.streak(STREAK, false, 0, top, 0, 0, 3.4f * ease(t / 5f), 0, 0.22f + 0.14f * beat, alpha(HOT, 0.9f), alpha(GOLD, 0));
        for (int i = 0; i < 2; i++) { float k = frac(t * (0.06f + 0.1f * e) + i * 0.5f), q = 2.2f * (1 - k) + 0.35f; hoop(m, 0, top + 0.6f + i * 0.9f, 0, 0, 1, 0, q, 0.08f * k, 0.06f * k, t * 0.2f, 20, RED, GOLD, 1); }
        shock(m, 0, 0.08f, 0, 0, 1, 0, 2.6f, t / 7f);
        int n = 12, lit = n - (int) (e * n);
        for (int i = 0; i < n; i++) {
            float a = -i * TAU / n - PI / 2, x = cos(a) * r, z = sin(a) * r, in = ease((t + 1 - i * 0.25f) / 4f); boolean on = i < lit;
            box(m, x, 0.18f * in, z, cos(a) * 0.18f * in, 0, sin(a) * 0.18f * in, 0, 0.18f * in, 0, -sin(a) * 0.5f * in, 0, cos(a) * 0.5f * in, on ? HOT : 0xFF140E0E, on ? GOLD : 0xFF4A3C38, 1);
            if (on) { m.light(x, 0.5f, z, 0.45f * in, FIRE, 0.7f); point3(m, x, 0.3f, z, 0, (i == lit - 1 ? 2.0f : 1.1f) * in, 0, 0.15f, 0, 0.25f, 1, 4, i, HOT, GOLD, 1); }
        }
        for (int i = 0; i < 4; i++) { float born = dur * (i == 0 ? 0.3f : i == 1 ? 0.55f : i == 2 ? 0.74f : 0.88f), k = (t - born) / 8; if (k > 0 && k < 1) { float q = r * (1 - ease(k)) + 0.6f; hoop(m, 0, 0.1f, 0, 0, 1, 0, q, 0.1f, 0.07f, t * 0.2f, 28, RED, FIRE, 1); } }
        if (e > 0.82f) burstStar(m, 0, 1.6f, 0, 3.4f, frac((e - 0.82f) * 11), 12, 0, HOT, WHITE, (int) t);
    }

    /** Blast Ward: five reactive plates, a red charge brick on each, fly in and turn round the body, a spark jumping from one to the next. */
    private static void ward(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 8f), left = 1 - smooth((t - dur + 10) / 10), q = (1.28f + 2.2f * (1 - in)) * r, spin = t * 0.055f;
        int n = 5;
        for (int i = 0; i < n; i++) {
            float a = spin + i * TAU / n, x = cos(a) * q, z = sin(a) * q, y = 1.0f + 0.1f * sin(t * 0.13f + i * 1.9f) - 0.8f * (1 - left), beat = clamp(1 - frac(t / 24f - i / (float) n) * 5);
            fig(m, PLATE, x, y, z, 0.058f * in * (1 + 0.12f * beat) * (0.3f + 0.7f * left), PI / 2 - a, 0);
            m.halo(x, y, z, 0.45f, 0.75f, alpha(HOT, (0.3f + 0.45f * beat) * left));
            float b = a + TAU / n; if (t > 6 && left > 0.5f) arc(m, cos(a + 0.33f) * q, y, sin(a + 0.33f) * q, cos(b - 0.33f) * q, 1.0f, sin(b - 0.33f) * q, 6, 0.22f, 0.028f, (int) (t * 0.5f) + i, 1, 0.55f + 0.45f * beat, HOT, FIRE, WHITE);
        }
        hoop(m, 0, 0.07f, 0, 0, 1, 0, 1.4f * r, 0.06f, 0.04f, -t * 0.05f, 24, RED, FIRE, in * left);
        if (t < 16) { shock(m, 0, 0.1f, 0, 0, 1, 0, 2.6f, (t - 6) / 10f); burstStar(m, 0, 1.0f, 0, 2.6f, (t - 6) / 9f, 10, -1, HOT, GOLD, 2); }
        if (t > dur - 10) burstStar(m, 0, 0.6f, 0, 2.2f, (t - dur + 10) / 10f, 10, 0, HOT, GOLD, 5);
    }

    /** Carpet Blast: the zone is turned, +x is ahead. Five finned bombs come in on slants, from the left and the right in turn, onto red marks three blocks apart, and meet the ground as the server's blasts go off (ticks 1, 5, 10, 15, 20). */
    private static void carpet(MagicMesh m, float t, float dur) {
        for (int i = 0; i < 5; i++) {
            float x = 3 + 3 * i, hit = Math.max(2f, i * 5), gone = t - hit, side = i % 2 == 0 ? 1 : -1;
            if (gone >= 0) { scorch(m, x, 0.03f + 0.004f * i, 0, 1.6f, 1 - gone / 14, 1 - smooth((t - dur + 8) / 8)); continue; }
            float k = ease((t + 1) / 3f), q = 1.6f - 0.5f * clamp(1 + gone / 12);
            hoop(m, x, 0.09f, 0, 0, 1, 0, q * k, 0.11f, 0.06f, t * 0.3f, 20, RED, HOT, 1);
            for (int j = 0; j < 4; j++) { float a = j * PI / 2; point3(m, x + cos(a) * q * 1.5f * k, 0.11f, sin(a) * q * 1.5f * k, -cos(a) * 0.95f * k, 0, -sin(a) * 0.95f * k, 0.2f, 0.16f, 0.1f, 0.2f, 4, 0, RED, FIRE, 1); }
            m.streak(STREAK, false, x, 0, 0, 0, 3.2f * k, 0, 0.14f, alpha(0xFFE8301C, 0.9f), alpha(HOT, 0));
            float y = 0.3f - gone * 0.62f, z = side * y * 0.55f; if (y > 10) continue;
            fig(m, DROP, x, y, z, 0.11f, i * 0.7f, -side * 0.5f);
            m.halo(x, y + 1.0f, z + side * 0.5f, 0.8f, 1.5f, alpha(HOT, 0.55f));
            for (int j = 0; j < 3; j++) { float a = j * TAU / 3 + i; m.streak(STREAK, true, x + 0.3f * cos(a), y + 1.8f + 3.4f, z + side * (0.9f + 1.8f) + 0.3f * sin(a), 0, -3.4f, -side * 1.8f, 0.11f, alpha(HOT, 0), alpha(WHITE, 0.95f)); }
            for (int j = 1; j < 4; j++) puff(m, x, y + 1.9f + 1.0f * j, z + side * (1.0f + 0.55f * j), 0.3f + 0.13f * j, DARK, 0xFFC9B6A6, 0.7f * (1 - j / 4f), i * 5 + j, t);
        }
    }

    /** Volatile Ground: the ground turns to black powder, banked at its edge and split by glowing seams; every 25 ticks it all goes up in spouts. */
    private static void volatileGround(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 6f), left = 1 - smooth((t - dur + 10) / 10), beat = frac(t / 25f), since = beat * 25; int wave = (int) (t / 25);
        m.sign(SOFT, false, 0, 0.02f, 0, 0, 1, 0, r * 1.2f * in, 0, alpha(0xFF100A0A, 0.8f * left));
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * 2.39996f, q = r * 0.78f * (float) Math.sqrt((i + 0.4f) / n); m.sign(CRACK, false, cos(a) * q, 0.04f + 0.003f * i, sin(a) * q, 0, 1, 0, r * 0.34f * in, a, alpha(blend(RED, GOLD, smooth((beat - 0.55f) / 0.45f) + (since < 4 ? 1 - since / 4 : 0)), left)); }
        for (int i = 0, n = m.some(26, 14); i < n; i++) { float a = i * TAU / n, q = r * (0.98f + 0.04f * sin(i * 5)); heap(m, cos(a) * q, 0.08f, sin(a) * q, 0.34f * in * left, 0.7f, 0xFF140E0E, 0xFF5C4E4A, i); }
        for (int i = 0, n = m.some(44, 18); i < n; i++) { float a = i * 2.39996f, q = r * 0.95f * (float) Math.sqrt((i + 0.5f) / n), hop = Math.abs(sin(t * (0.3f + 0.2f * rnd(i, 1)) + i)) * beat * beat * 0.9f; rock(m, cos(a) * q, 0.1f + hop, sin(a) * q, (0.09f + 0.09f * rnd(i, 2)) * in * left, i + t * 0.2f, 0xFF120C0C, i % 5 == 0 ? HOT : 0xFF5A4A44); }
        if (t < dur - 6) {
            for (int i = 0, n = m.some(9, 5); i < n; i++) {
                float a = i * 2.39996f + wave * 1.9f, q = r * 0.88f * (float) Math.sqrt((i + 0.35f) / n), x = cos(a) * q, z = sin(a) * q, k = (since - 2.5f * rnd(i, wave)) / 15;
                if (k <= 0 || k >= 1) continue;
                float up = ease(k * 3), h = (2.8f + 1.8f * rnd(i, wave + 3)) * up, s = 1 - smooth((k - 0.35f) / 0.65f);
                point3(m, x, 0, z, 0.15f * sin(i), h, 0.15f * cos(i), 0.45f * s, 0.34f * s, 0.25f, 1, 5, i, RED, GOLD, 1);
                for (int j = 0; j < 3; j++) { float b = j * TAU / 3 + i; point3(m, x, 0, z, cos(b) * 0.9f * up, h * 0.55f, sin(b) * 0.9f * up, 0.17f * s, 0.12f * s, 0.3f, 1, 4, j, SOOT, HOT, 1); }
                ball(m, x, h * 0.75f, z, 0.7f * up * s, 0.95f - k, SMOKE, i, t);
                puff(m, x, h + 0.4f * k, z, 0.5f + 0.6f * k, 0xFF1A1414, 0xFF6A5C58, 0.8f * s, i, t);
            }
            shock(m, 0, 0.1f, 0, 0, 1, 0, r * 1.02f, since / 9);
            if (since < 9) wall(m, r * ease(since / 8), 0, 0.6f, 0xFF9A7A66, 0xFFE8CDB0, 0.6f * (1 - since / 9), m.some(26, 14));
        }
    }

    // ------------------------------------------------------------------ hits
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 2 -> grand(m, t, dur, p);
            case 5 -> flash(m, t, dur, p);
            case 7 -> chargeBlast(m, t, dur, p);
            case 8 -> shockwave(m, t, dur, p);
            case 9 -> clusterBlast(m, t, dur, p);
            case 11 -> leap(m, t, dur, p);
            case 12 -> carpetBlast(m, t, dur, p);
            case 14 -> megaton(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Grand Explosion, the hit: a mushroom of fire. A flash and a star, a stem that climbs, a rolling cap, a skirt of pressure along the ground. {@code p} 2 = five blocks. */
    private static void grand(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f, rise = ease(e * 2.1f), cool = smooth((e - 0.42f) / 0.46f), gone = smooth((e - 0.68f) / 0.3f), hot = 1.0f - 1.25f * e;
        burstStar(m, 0, 0.3f * p, 0, 3.6f * p, t / 10f, 16, -1, HOT, WHITE, 1);
        if (t < 6) m.light(0, 0.5f * p, 0, 2.6f * p, WHITE, 1 - t / 6);
        float high = foot + p * (0.7f + 2.5f * rise);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float f = (i + 0.3f) / n, a = i * 2.4f + t * 0.12f, q = p * (0.16f + 0.22f * (1 - f) * (1 - f)); ball(m, cos(a) * q * 0.6f, mix(foot, high, f), sin(a) * q * 0.6f, p * (0.42f + 0.2f * (1 - f) * (1 - f)) * ease(e * 5) * (1 - gone), hot - 0.1f * f + 0.1f * sin(a), SMOKE, i, t); }
        float roll = t * 0.14f, big = p * (0.45f + 1.0f * ease(e * 2.4f));
        for (int i = 0, n = m.some(11, 6); i < n; i++) {                       // the cap: a ring of lumps that rolls outward and under
            float a = i * TAU / n, w = roll + i * 1.7f, q = big * (1 + 0.14f * cos(w)), y = high + p * 0.18f * sin(w);
            if (gone < 1) ball(m, cos(a) * q, y, sin(a) * q, p * (0.56f + 0.1f * rnd(i, 3)) * ease(e * 4) * (1 - gone), hot + 0.16f * sin(w), SMOKE, i + 20, t);
            puff(m, cos(a + 0.3f) * q * 1.1f, y + p * 0.5f * cool, sin(a + 0.3f) * q * 1.1f, p * (0.5f + 0.35f * cool), DARK, SMOKE, 0.85f * cool * (1 - smooth((e - 0.82f) / 0.18f)), i, t);
        }
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 1; ball(m, i == 0 ? 0 : cos(a) * big * 0.5f, high + p * (i == 0 ? 0.55f : 0.34f), i == 0 ? 0 : sin(a) * big * 0.5f, p * (i == 0 ? 0.85f : 0.66f) * ease(e * 4) * (1 - gone), hot + 0.08f, SMOKE, i + 40, t); }
        float run = ease(e * 2.4f), thick = 1 - smooth((e - 0.14f) / 0.5f);
        wall(m, p * (0.6f + 2.2f * run), foot, p * 0.55f, 0xFFE8CDB0, WHITE, thick, m.some(26, 14));
        hoop(m, 0, mix(foot, high, 0.55f), 0, 0, 1, 0, p * (0.7f + 1.3f * ease(e * 3)), p * 0.06f * (1 - e), p * 0.05f, t * 0.1f, 24, 0xFFE8CDB0, WHITE, 1 - smooth((e - 0.2f) / 0.3f));
        shock(m, 0, foot + 0.1f, 0, 0, 1, 0, 3.0f * p, e * 2.3f);
        scorch(m, 0, foot + 0.04f, 0, 1.9f * p, 1 - e * 1.6f, ease(e * 8) * (1 - smooth((e - 0.8f) / 0.2f)));
        thrown(m, 0, foot + 0.3f, 0, 2.5f * p, 1.1f * p, e * 1.35f, m.some(14, 6), 0.55f * p, foot, 11);
    }

    /** Flash Bang: a flash canister pops over the head into a star of white spikes; glints of blindness spin where the foes are. {@code p} 1.6 = four blocks. */
    private static void flash(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, R = 2.5f * p, y = 1.75f;
        if (t < 3.5f) { fig(m, CANISTER, 0, y, 0, 0.075f * ease((t + 1) / 2f) * (1 + 0.5f * smooth((t - 1.5f) / 2)), t * 0.3f, 0.2f); m.halo(0, y, 0, 0.6f, 1.2f, alpha(GOLD, 0.6f)); return; }
        float k = (t - 3.5f) / (dur - 3.5f), out = ease(k * 3), left = 1 - smooth((k - 0.3f) / 0.5f);
        if (k < 0.3f) m.light(0, y, 0, 1.7f, 0xFFFFFFFF, 1 - k / 0.3f);
        for (int i = 0, n = m.some(16, 10); i < n; i++) {                      // the star: long white blades, short ones between
            float a = i * TAU / n, l = R * (i % 2 == 0 ? 1f : 0.58f) * out, s = i % 2 == 0 ? 0.2f : 0.13f, up = i % 4 == 0 ? 0.05f : i % 4 == 2 ? 0.34f : 0.18f, from = 0.3f + R * 0.55f * smooth((k - 0.2f) / 0.7f);
            if (l - from > 0.1f) point3(m, cos(a) * from, y + up * from, sin(a) * from, cos(a) * (l - from), up * (l - from) - 0.25f * k, sin(a) * (l - from), s * left, 0, 0.25f, 0.45f, 4, a, 0xFFFFB428, 0xFFFFFFF0, 1);
        }
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.4f; float l = R * 0.55f * out; point3(m, cos(a) * 0.2f, y + 0.3f, sin(a) * 0.2f, cos(a) * l * 0.5f, l * 0.8f, sin(a) * l * 0.5f, 0.15f * left, 0, 0.25f, 1, 4, i, 0xFFFFB428, 0xFFFFFFF0, 1); }
        hoop(m, 0, y, 0, 0, 1, 0, 0.3f + R * 0.75f * ease(k * 2), 0.09f * (1 - k), 0.05f, 0, 28, 0xFFFFCE4A, 0xFFFFFFF0, left);
        shock(m, 0, -0.85f, 0, 0, 1, 0, R * 1.05f, k * 1.7f);
        wall(m, R * ease(k * 2.2f), -0.9f, 0.9f, 0xFFFFF4CC, 0xFFFFFFFF, 0.55f * (1 - smooth(k * 2)), m.some(24, 14));
        for (int i = 0, n = m.some(8, 5); i < n; i++) {                        // the glints: four-pointed stars that turn over the dazzled
            float a = i * TAU / n + 0.3f, q = R * (0.66f + 0.24f * rnd(i, 4)) * out, gy = 0.55f + 0.4f * sin(i * 2.7f), s = (0.55f + 0.2f * sin(t * 1.3f + i * 2)) * ease(k * 4) * (1 - smooth((k - 0.7f) / 0.3f)), gx = cos(a) * q, gz = sin(a) * q;
            for (int j = 0; j < 4; j++) { float b = j * PI / 2 + t * 0.25f + i; point3(m, gx, gy, gz, -sin(a) * cos(b) * s, sin(b) * s, cos(a) * cos(b) * s, 0.09f * s * 1.6f, 0.09f * s * 1.6f, 0.15f, 1, 4, 0, 0xFFFFC846, 0xFFFFFFF0, 1); }
            m.light(gx, gy, gz, s * 0.6f, 0xFFFFF4CC, 0.8f);
        }
    }

    /** Delayed Charge, the blast: a pillar of fire straight up, jets along the ground, the sticks' straps and the ground thrown out. {@code p} 1.8 = four and a half blocks. */
    private static void chargeBlast(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f, up = ease(e * 3.6f), thin = smooth((e - 0.18f) / 0.5f), R = 2.5f * p;
        if (t < 5) m.light(0, 0.6f, 0, 1.6f * p, WHITE, 1 - t / 5);
        float high = 4.0f * p * up;
        if (thin < 1) {
            for (int i = 0; i < 7; i++) { float a = i * TAU / 7, q = (i == 0 ? 0 : 0.55f) * p, h = high * (i == 0 ? 1 : 0.45f + 0.35f * rnd(i, 2)), s = (i == 0 ? 0.55f : 0.3f) * p * (1 - thin); point3(m, cos(a) * q * 0.6f, foot, sin(a) * q * 0.6f, cos(a) * q * 0.7f, h, sin(a) * q * 0.7f, s, s * 0.9f, 0.2f, 1, 6, a + t * 0.2f, i == 0 ? HOT : RED, i == 0 ? WHITE : GOLD, 1); }
        }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float f = (i + 0.5f) / n, a = i * 2.4f; ball(m, cos(a) * 0.3f * p, foot + high * f, sin(a) * 0.3f * p, p * (0.3f + 0.3f * f * f) * ease(e * 5) * (1 - smooth((e - 0.35f) / 0.4f)), 1.0f - 1.3f * e, SMOKE, i, t);
            puff(m, cos(a) * 0.45f * p, foot + high * f + p * e, sin(a) * 0.45f * p, p * (0.35f + 0.4f * e), DARK, SMOKE, 0.85f * smooth((e - 0.2f) / 0.2f) * (1 - smooth((e - 0.6f) / 0.4f)), i + 9, t); }
        float run = ease(e * 4), fold = smooth((e - 0.16f) / 0.34f);
        if (fold < 1) for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + PI / 8, from = R * 0.75f * fold, to = R * run; if (to - from > 0.1f) point3(m, cos(a) * from, foot + 0.2f, sin(a) * from, cos(a) * (to - from), 0.35f, sin(a) * (to - from), 0.34f * p * (1 - fold), 0, 0.3f, 0.7f, 5, i, HOT, GOLD, 1); }
        for (int i = 0, n = m.some(5, 4); i < n; i++) { float a = i * TAU / n, q = R * 0.8f * run; fire(m, cos(a) * q, foot + 0.2f, sin(a) * q, 0.55f * p, (e - 0.1f) * 1.5f, 2, 1, i * 7, t); }
        shock(m, 0, foot + 0.1f, 0, 0, 1, 0, R * 1.1f, e * 2.4f);
        wall(m, R * ease(e * 3), foot, 0.7f, 0xFFE8CDB0, WHITE, 0.6f * (1 - smooth(e * 3)), m.some(24, 14));
        hoop(m, 0, foot + high * 0.55f, 0, 0, 1, 0, p * (0.5f + 1.0f * ease(e * 2.5f)), 0.09f * p * (1 - e), 0.05f * p, t * 0.2f, 24, RED, FIRE, 1 - smooth((e - 0.25f) / 0.35f));
        scorch(m, 0, foot + 0.04f, 0, 1.7f * p, 1 - e * 1.6f, 1 - smooth((e - 0.75f) / 0.25f));
        thrown(m, 0, foot + 0.3f, 0, R, 1.2f * p, e * 1.3f, m.some(14, 6), 0.45f * p, foot, 23);
    }

    /** Shockwave Ring: no fire at all, only pressure. A stamp on the ground, two white walls of air racing out, and the ground itself lifted as they pass. {@code p} 2.4 = six blocks. */
    private static void shockwave(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f, R = 2.5f * p, left = 1 - smooth((e - 0.6f) / 0.4f);
        float a1 = ease(t / 11f), a2 = ease((t - 4) / 12f);
        wall(m, 1.1f + (R - 1.1f) * a1, foot, 1.5f * (1 - 0.4f * a1), 0xFFC6D4EA, 0xFFFFFFFF, 1 - smooth((t - 9) / 11), m.some(34, 18));
        hoop(m, 0, foot + 0.3f, 0, 0, 1, 0, 1.1f + (R - 1.1f) * a1, 0.2f * (1 - a1 * 0.6f), 0.14f, t * 0.1f, 36, 0xFF8FA2C4, 0xFFFFFFFF, 1 - smooth((t - 12) / 8));
        if (t > 4) { wall(m, 1.0f + (R - 1.6f) * a2, foot, 0.9f, 0xFFD8CBB8, 0xFFFFFFFF, 0.85f * (1 - smooth((t - 13) / 10)), m.some(28, 16)); hoop(m, 0, foot + 0.15f, 0, 0, 1, 0, 1.0f + (R - 1.6f) * a2, 0.12f, 0.08f, 0, 32, 0xFF7A6654, 0xFFE8D8C0, 1 - smooth((t - 16) / 8)); }
        for (int i = 0, n = m.some(18, 10); i < n; i++) {                      // ground torn up where the wave has just been
            float a = i * TAU / n + 0.2f, q = R * (i % 2 == 0 ? 0.86f : 0.6f), born = 11f * (q / R) * 0.55f, k = (t - born) / (dur - born); if (k <= 0 || k >= 1) continue;
            float h = foot + 0.2f + (1.1f + 0.7f * rnd(i, 1)) * sin(PI * clamp(k * 1.15f)), d = q + 0.9f * ease(k);
            fig(m, CLOD, cos(a) * d, h, sin(a) * d, (0.075f + 0.03f * rnd(i, 2)) * ease(k * 6) * (1 - smooth((k - 0.8f) / 0.2f)), a, k * 4 + i);
            puff(m, cos(a) * d, foot + 0.3f, sin(a) * d, 0.55f + 0.4f * k, 0xFF8A7866, 0xFFE8DCC8, 0.6f * (1 - smooth((k - 0.2f) / 0.5f)), i, t);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n, q = R * a1; m.streak(STREAK, false, cos(a) * q * 0.55f, foot + 0.6f + 0.5f * rnd(i, 3), sin(a) * q * 0.55f, cos(a) * q * 0.45f, 0, sin(a) * q * 0.45f, 0.08f, alpha(0xFFFFFFFF, 0), alpha(0xFFFFFFFF, 1 - smooth((t - 6) / 8))); }
        if (t < 14) for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 0.3f, q = 0.8f + 1.7f * ease(t / 9f); puff(m, cos(a) * q, foot + 0.25f + 0.04f * t, sin(a) * q, 0.4f + 0.05f * t, 0xFF8A7866, 0xFFEADCC4, 0.85f * (1 - smooth((t - 5) / 9)), i + 30, t); }
        m.sign(CRACK, false, 0, foot + 0.05f, 0, 0, 1, 0, 2.6f * ease(t / 3f), 0.3f, alpha(0xFF1C1412, left));
        m.sign(CRACK, false, 0, foot + 0.07f, 0, 0, 1, 0, 1.9f * ease(t / 3f), 2.0f, alpha(0xFF2A1A14, left));
    }

    /** Cluster Bomb, the hit: the casing splits and throws five bomblets that hop out and burst one after another. {@code p} 1.6 = four blocks. Light: up to four of these run at once. */
    private static void clusterBlast(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), R = 2.5f * p, k0 = t / 13f;
        burstStar(m, 0, 0.2f, 0, 2.3f * p, t / 8f, 10, -1, HOT, GOLD, 6);
        if (t < 4) m.light(0, 0.2f, 0, 1.3f * p, WHITE, 1 - t / 4);
        if (k0 < 1) for (int i = 0; i < 3; i++) { float b = i * TAU / 3, up = 2.8f * p * ease(k0 * 3) * (i == 0 ? 1 : 0.65f); point3(m, 0, -0.8f, 0, i == 0 ? 0 : cos(b) * 0.9f * p, up, i == 0 ? 0 : sin(b) * 0.9f * p, 0.34f * p * (1 - k0), 0.2f * p * (1 - k0), 0.25f, 1, 5, i, RED, GOLD, 1); }
        if (k0 < 1) for (int i = 0; i < 3; i++) ball(m, way(i, 3, 0) * 0.7f * p * ease(k0 * 3), way(i, 3, 1) * 0.4f * p + 0.8f * ease(k0), way(i, 3, 2) * 0.7f * p * ease(k0 * 3), 0.75f * p * ease(k0 * 4) * (1 - k0 * k0), 1.0f - 1.2f * k0, SMOKE, i + 2, t);
        for (int i = 0; i < 5; i++) {
            float a = i * TAU / 5 + 0.5f, when = 4 + (i * 3 % 5) * 2f, k = t / when, q = R * 0.72f * clamp(k), y = -0.6f * clamp(k) + 2.3f * p * sin(PI * clamp(k)) * (i % 2 == 0 ? 1 : 0.6f) + (i % 2 == 0 ? 1.0f : 0.2f) * p * clamp(k), x = cos(a) * q, z = sin(a) * q;
            if (k < 1) { fig(m, BOMB, x, y, z, 0.085f * p, a, t * 0.9f + i); m.light(x, y + 0.4f, z, 0.35f, GOLD, 0.9f); continue; }
            float s = (t - when) / (dur - when), r = 1.25f * p * ease(s * 4), high = (i % 2 == 0 ? 1.4f : 0.2f) * p;
            if (s < 0.6f) { for (int j = 0; j < 3; j++) { float b = j * TAU / 3 + i; ball(m, x + 0.55f * r * cos(b), -0.5f + high + 0.9f * s + 0.3f * r * j, z + 0.55f * r * sin(b), r * (0.72f - 0.1f * j) * (1 - s / 0.6f * s / 0.6f), 0.95f - 1.4f * s - 0.25f * j, SMOKE, i * 11 + j, t); } if (s < 0.15f) m.light(x, -0.4f, z, 1.1f * p, WHITE, 1 - s / 0.15f); }
            burstStar(m, x, -0.5f + high, z, 2.3f * p, s * 2.2f, 8, high > p ? -1 : 0, HOT, WHITE, i);
            puff(m, x, -0.2f + 2.2f * p * s, z, (0.4f + 0.6f * s) * p, DARK, SMOKE, 0.85f * smooth(s * 4) * (1 - smooth((s - 0.45f) / 0.55f)), i, t);
            float ring = s * 2.2f; if (ring < 1) hoop(m, x, -0.8f, z, 0, 1, 0, 0.3f + 1.3f * p * ease(ring), 0.07f * (1 - ring), 0.05f, 0, 14, RED, GOLD, 1);
        }
        shock(m, 0, -0.9f, 0, 0, 1, 0, R * 1.05f, e * 2);
    }

    /** Blast Leap: the ground goes off under the feet; a ring runs out, and a column of jet rings and fire climbs after the caster. {@code p} 1.4 = three and a half blocks. */
    private static void leap(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f, R = 2.5f * p, left = 1 - smooth((e - 0.7f) / 0.3f);
        scorch(m, 0, foot + 0.04f, 0, 1.8f * p, 1 - e * 1.5f, left);
        shock(m, 0, foot + 0.12f, 0, 0, 1, 0, R * 1.1f, e * 2.2f);
        wall(m, R * ease(t / 8f), foot, 0.8f, 0xFFE8CDB0, WHITE, 0.6f * (1 - smooth(t / 11f)), m.some(24, 14));
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * TAU / n, q = R * 0.55f * ease(e * 3), thin = smooth((e - 0.15f) / 0.35f); if (thin < 1) point3(m, cos(a) * q * 0.55f, foot, sin(a) * q * 0.55f, cos(a) * q * 0.75f, 1.7f * p * ease(e * 4), sin(a) * q * 0.75f, 0.24f * p * (1 - thin), 0.14f * p * (1 - thin), 0.25f, 1, 4, i, HOT, GOLD, 1);
            if (i % 2 == 0) fire(m, cos(a) * q, foot + 0.15f, sin(a) * q, 0.7f * p, e * 1.3f, 2, 1, i * 5, t); }
        for (int i = 0; i < 6; i++) {                                          // the jet rings: each higher, each a little later
            float k = (t - i * 1.1f) / 13; if (k <= 0 || k >= 1) continue;
            float y = foot + 0.3f + i * 0.95f + 1.0f * ease(k), r = (1.55f - 0.14f * i) * (0.6f + 0.6f * ease(k));
            hoop(m, 0, y, 0, 0, 1, 0, r, 0.15f * (1 - k), 0.08f * (1 - k), i + t * 0.1f, 24, RED, k < 0.45f ? GOLD : HOT, 1);
            ripple(m, 0, y, 0, 0, 1, 0, r * 1.4f, k, WHITE);
        }
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5, go = ease(t / 7f); m.streak(STREAK, true, cos(a) * 0.9f, foot, sin(a) * 0.9f, cos(a) * 0.2f, 5.5f * go, sin(a) * 0.2f, 0.16f * (1 - smooth((e - 0.2f) / 0.4f)), alpha(HOT, 0.2f), alpha(WHITE, 1 - smooth((e - 0.2f) / 0.4f))); }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * 2.4f, q = 0.9f + 1.4f * ease(e) * rnd(i, 4); puff(m, cos(a) * q, foot + 0.3f + 0.6f * e * rnd(i, 5), sin(a) * q, 0.45f + 0.6f * e, DARK, 0xFFC9B6A6, 0.75f * ease(e * 6) * left, i, t); }
        thrown(m, 0, foot + 0.2f, 0, R * 1.1f, 0.8f, e * 1.3f, m.some(9, 6), 0.65f, foot, 31);
    }

    /** One blast of the Carpet: a tall splash of dirt and fire, narrow at the foot and open at the top. {@code p} 1.3 = three blocks. */
    private static void carpetBlast(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f, up = ease(e * 3), thin = smooth((e - 0.2f) / 0.5f);
        if (t < 4) m.light(0, 0.2f, 0, 1.4f * p, WHITE, 1 - t / 4);
        for (int i = 0; i < 7; i++) {                                          // the splash: a crown of blades leaning out
            float a = i * TAU / 7 + 0.3f, lean = i == 0 ? 0 : 0.85f, h = (i == 0 ? 4.2f : 2.2f + 1.1f * rnd(i, 1)) * p * up, s = (i == 0 ? 0.5f : 0.34f) * p * (1 - thin);
            if (thin < 1) point3(m, cos(a) * 0.3f * lean * p, foot, sin(a) * 0.3f * lean * p, cos(a) * lean * 1.5f * p * up, h, sin(a) * lean * 1.5f * p * up, s, s * 0.7f, 0.3f, 1, 5, a, i % 2 == 0 ? RED : SOOT, i % 2 == 0 ? GOLD : HOT, 1);
        }
        fire(m, 0, foot + 0.4f, 0, 1.6f * p, e * 1.15f, m.some(8, 4), 1, 13, t);
        for (int i = 0; i < 5; i++) { float f = (i + 0.5f) / 5; puff(m, sin(i * 2.4f) * 0.3f * p, foot + p * (0.6f + 3.2f * f * up) + e, cos(i * 2.4f) * 0.3f * p, p * (0.35f + 0.35f * f) * (0.7f + e), 0xFF1E1614, SMOKE, 0.85f * smooth((e - 0.1f) / 0.2f) * (1 - smooth((e - 0.6f) / 0.4f)), i, t); }
        shock(m, 0, foot + 0.1f, 0, 0, 1, 0, 2.5f * p, e * 2.4f);
        thrown(m, 0, foot + 0.3f, 0, 1.9f * p, 1.5f * p, e * 1.15f, m.some(10, 5), 0.6f * p, foot, 41);
    }

    /** Megaton Crater: a great warhead comes down nose first, and where it was there is a dome of fire, a column into the sky and a crater with its rim of broken ground standing up. {@code p} 2.8 = seven blocks. */
    private static void megaton(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f, R = 2.5f * p, land = 3.5f;
        m.sign(SOFT, false, 0, foot + 0.02f, 0, 0, 1, 0, R * (t < land ? 0.4f : 1.05f), 0, alpha(SOOT, (t < land ? 0.5f : 0.85f) * (1 - smooth((e - 0.85f) / 0.15f))));
        if (t < land) {
            float k = t / land, y = foot + 7 * (1 - k * k);
            fig(m, SHELL_BOMB, 0, y, 0, 0.11f, t * 0.2f, 0);
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6; m.streak(STREAK, true, cos(a) * 1.0f, y + 6.5f, sin(a) * 1.0f, 0, -4.5f, 0, 0.12f, alpha(HOT, 0), alpha(WHITE, 0.9f)); }
            hoop(m, 0, foot + 0.1f, 0, 0, 1, 0, R * (1 - 0.6f * k), 0.12f, 0.08f, 0, 40, RED, HOT, 1);
            return;
        }
        float k = (t - land) / (dur - land), s = t - land, out = ease(s / 9f), gone = smooth((k - 0.34f) / 0.34f);
        if (s < 7) m.light(0, 0.8f, 0, 0.75f * R, WHITE, 1 - s / 7);
        // the column into the sky
        float thin = smooth((k - 0.08f) / 0.35f), high = R * 1.9f * ease(s / 6f);
        if (thin < 1) { point3(m, 0, foot, 0, 0, high, 0, p * 0.5f * (1 - thin), p * 0.45f * (1 - thin), 0.12f, 1, 8, t * 0.3f, GOLD, WHITE, 1); for (int i = 0; i < 3; i++) hoop(m, 0, foot + high * (0.3f + 0.22f * i), 0, 0, 1, 0, p * (0.7f - 0.12f * i + 0.5f * ease(k * 4)), 0.14f * (1 - thin), 0.08f, t * 0.2f + i, 24, HOT, GOLD, 1); }
        // the dome
        for (int i = 0, n = m.some(14, 9); i < n; i++) {
            float u = (i + 0.5f) / n, up = u * 0.92f, q = (float) Math.sqrt(1 - up * up), a = i * 2.39996f, d = R * 0.52f * out;
            if (gone < 1) ball(m, cos(a) * q * d, foot + up * d * 0.95f + 0.6f * s / 20, sin(a) * q * d, p * (0.44f + 0.27f * rnd(i, 1)) * ease(s / 5f) * (1 - gone), 1.02f - 1.35f * k + 0.45f * (rnd(i, 2) - 0.6f), SMOKE, i, t);
            if (i % 3 != 0) puff(m, cos(a) * q * d * 1.15f, foot + up * d + R * 0.34f * smooth((k - 0.3f) / 0.7f), sin(a) * q * d * 1.15f, p * (0.5f + 0.4f * k), DARK, SMOKE, 0.82f * smooth((k - 0.25f) / 0.2f) * (1 - smooth((k - 0.68f) / 0.32f)), i, t);
        }
        float shellR = R * ease(s / 13f);
        m.shell(SOFT, false, 0, foot, 0, shellR, t * 0.04f, alpha(0xFFFFB45A, 0.5f * (1 - smooth(s / 14f))), RIM);
        hoop(m, 0, foot + 0.2f, 0, 0, 1, 0, R * ease(s / 10f), 0.22f * (1 - k), 0.18f * (1 - k), t * 0.1f, 40, RED, k < 0.12f ? WHITE : FIRE, 1 - smooth((k - 0.2f) / 0.2f));
        wall(m, R * 1.08f * ease(s / 11f), foot, 1.5f, 0xFFE8CDB0, WHITE, 0.7f * (1 - smooth(s / 16f)), m.some(36, 18));
        shock(m, 0, foot + 0.15f, 0, 0, 1, 0, R * 1.3f, s / 14);
        // the crater: glowing seams and a rim of broken ground standing up, then sinking
        float cool = 1 - smooth((k - 0.45f) / 0.5f), stand = ease(s / 6f) * (1 - smooth((k - 0.82f) / 0.18f));
        m.sign(CRACK, false, 0, foot + 0.05f, 0, 0, 1, 0, R * 0.95f * out, 0.4f, alpha(blend(SOOT, GOLD, cool), 1 - smooth((k - 0.85f) / 0.15f)));
        m.sign(CRACK, false, 0, foot + 0.07f, 0, 0, 1, 0, R * 0.62f * out, 2.6f, alpha(blend(SOOT, HOT, cool), 1 - smooth((k - 0.85f) / 0.15f)));
        for (int i = 0, n = m.some(13, 9); i < n; i++) {
            float a = i * TAU / n, q = R * (0.78f + 0.08f * rnd(i, 4)) * out, h = 0.7f + 0.55f * rnd(i, 5);
            fig(m, CLOD, cos(a) * q, foot + h * stand * 0.9f - 0.3f, sin(a) * q, (0.14f + 0.05f * rnd(i, 6)) * ease(s / 3f) * (0.35f + 0.65f * stand), PI / 2 - a, 0.55f + 0.3f * rnd(i, 7));
            point3(m, cos(a + 0.2f) * q * 0.96f, foot - 0.1f, sin(a + 0.2f) * q * 0.96f, cos(a + 0.2f) * 0.7f, (1.0f + 1.1f * rnd(i, 8)) * stand, sin(a + 0.2f) * 0.7f, 0.34f * stand, 0.3f * stand, 0.2f, 0.7f, 5, i, 0xFF201614, blend(0xFF6A544A, HOT, cool * 0.7f), 1);
        }
        thrown(m, 0, foot + 0.5f, 0, R * 1.05f, p * 1.3f, k * 1.7f, m.some(11, 6), 0.3f * p, foot, 53);
    }
}
