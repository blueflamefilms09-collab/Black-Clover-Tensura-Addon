package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Ten attacks of Heavenpiercer: feathers, birds and falconry gear really built ({@link PiercerAModels}, from Blender: docs/owner/art/follower_rework/heavenpiercer/kit/piercera_kit.py), set in sky-blue wind and white-gold light.
 * The light brushes are the four fields of {@link MagicMesh#SIGN_PIERCERA}: plumage, breeze, threads of wind, a gleam. The poses are in heavenpiercer/effects/heavenpiercer_*.py. Render thread only, nothing is allocated while drawing.
 */
final class PiercerAMoves {
    private PiercerAMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("heavenpiercer_white_shaft", "heavenpiercer_covey_of_quills", "heavenpiercer_updraft_vault", "heavenpiercer_pinion_screen", "heavenpiercer_stooping_talon",
            "heavenpiercer_moulting_gale", "heavenpiercer_jesses_of_light", "heavenpiercer_circling_hunt", "heavenpiercer_pinned_shadow", "heavenpiercer_preening_calm");
    private static final int WHITE = 0xFFFFFFFF, CREAM = 0xFFFFF3D0, SUN = 0xFFFFDF86, GOLD = 0xFFF3B93C, AMBER = 0xFFD98A1E, BRONZE = 0xFF8A5520, SKY = 0xFF8CC8F8, BLUE = 0xFF3F8AD8, DEEP = 0xFF1E4C94, DUST = 0xFFC9BC98, SHADE = 0xFF6F6654, GRASS = 0xFF4E8A22, DARK = 0xFF2C5614, INK = 0xFF0A0E1E;
    private static final float TAU = 6.2832f, PI = 3.1416f;
    private static final int KIT = KIT_PIERCERA, BRUSH = SIGN_PIERCERA;

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);                                                                        // every one grows from nothing
        switch (move) {
            case "heavenpiercer_white_shaft" -> shaft(m, t);
            case "heavenpiercer_covey_of_quills" -> covey(m, t);
            case "heavenpiercer_updraft_vault" -> vault(m, t);
            case "heavenpiercer_pinion_screen" -> screen(m, t);
            case "heavenpiercer_stooping_talon" -> talon(m, t);
            case "heavenpiercer_moulting_gale" -> gale(m, t);
            case "heavenpiercer_jesses_of_light" -> jesses(m, t);
            case "heavenpiercer_circling_hunt" -> hunt(m, t);
            case "heavenpiercer_pinned_shadow" -> pinned(m, t);
            case "heavenpiercer_preening_calm" -> calm(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small parts all of them use
    /** The way a thing is turned: side, up and front, set by {@link #turn} or {@link #aim}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks (+ = its left side goes up). */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float x = a, z = -b, vx = fy * z, vy = fz * x - fx * z, vz = -fy * x, p = cos(roll), q = sin(roll);
        sx = x * p + vx * q; sy = vy * q; sz = z * p + vz * q; ux = vx * p - x * q; uy = vy * p; uz = vz * p - z * q;
    }
    /** Its y axis along the direction given, rolled round it. */
    private static void aim(float dx, float dy, float dz, float roll) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); ux = dx / l; uy = dy / l; uz = dz / l;
        float ax = uz, ay = 0, az = -ux; if (Math.abs(uy) > 0.97f) { ax = 1; ay = -ux / uy; az = 0; }
        l = len(ax, ay, az); ax /= l; ay /= l; az /= l;
        float bx = uy * az - uz * ay, by = uz * ax - ux * az, bz = ux * ay - uy * ax, c = cos(roll), s = sin(roll); sx = ax * c + bx * s; sy = ay * c + by * s; sz = az * c + bz * s; front();
    }
    private static void front() { fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux; }
    /** On from where it is turned: its side towards its up. */
    private static void rollOn(float g) { float c = cos(g), s = sin(g), a = sx * c + ux * s, b = sy * c + uy * s, d = sz * c + uz * s; ux = ux * c - sx * s; uy = uy * c - sy * s; uz = uz * c - sz * s; sx = a; sy = b; sz = d; }
    /** On from where it is turned: its side towards its front. */
    private static void yawOn(float g) { float c = cos(g), s = sin(g), a = sx * c + fx * s, b = sy * c + fy * s, d = sz * c + fz * s; fx = fx * c - sx * s; fy = fy * c - sy * s; fz = fz * c - sz * s; sx = a; sy = b; sz = d; }
    /** On from where it is turned: its up towards its front. */
    private static void nodOn(float g) { float c = cos(g), s = sin(g), a = ux * c + fx * s, b = uy * c + fy * s, d = uz * c + fz * s; fx = fx * c - ux * s; fy = fy * c - uy * s; fz = fz * c - uz * s; ux = a; uy = b; uz = d; }
    private static final float[] KEEP = new float[18];
    private static void keep(int k) { k *= 9; KEEP[k] = sx; KEEP[k + 1] = sy; KEEP[k + 2] = sz; KEEP[k + 3] = ux; KEEP[k + 4] = uy; KEEP[k + 5] = uz; KEEP[k + 6] = fx; KEEP[k + 7] = fy; KEEP[k + 8] = fz; }
    private static void back(int k) { k *= 9; sx = KEEP[k]; sy = KEEP[k + 1]; sz = KEEP[k + 2]; ux = KEEP[k + 3]; uy = KEEP[k + 4]; uz = KEEP[k + 5]; fx = KEEP[k + 6]; fy = KEEP[k + 7]; fz = KEEP[k + 8]; }
    private static final float[] V = new float[3];
    /** A place of the thing as it is turned now, in the world: {@link #V}. */
    private static void at(float x, float y, float z, float a, float b, float c) { V[0] = x + sx * a + ux * b + fx * c; V[1] = y + sy * a + uy * b + fy * c; V[2] = z + sz * a + uz * b + fz * c; }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float s, float hot, int light, float gone) { Props.thing(m, KIT, d, x, y, z, ux, uy, uz, sx, sy, sz, s, -99, 99, 1, hot, light, gone); }

    /** The way of a band: place, half width, colour. */
    private static final float[] WX = new float[24], WY = new float[24], WZ = new float[24], WH = new float[24];
    private static final int[] WC = new int[24];
    private static void way(int i, float x, float y, float z, float half, int argb) { WX[i] = x; WY[i] = y; WZ[i] = z; WH[i] = half; WC[i] = argb; }
    private static final int WIND = 0, GLEAM = 1;
    /** A band of one long brush through {@link #way}, turned to the eye; {@code v0}..{@code v1} = how it runs along it. */
    private static void band(MagicMesh m, int field, boolean light, int n, float v0, float v1) {
        float u0 = field == WIND ? 0.502f : 0.753f, u1 = field == WIND ? 0.747f : 0.997f;
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = WX[b] - WX[a], dy = WY[b] - WY[a], dz = WZ[b] - WZ[a], ex = m.eye(0) - WX[i], ey = m.eye(1) - WY[i], ez = m.eye(2) - WZ[i], nx = dy * ez - dz * ey, ny = dz * ex - dx * ez, nz = dx * ey - dy * ex, k = WH[i] / Math.max(1e-4f, len(nx, ny, nz)), v = mix(v0, v1, i / (float) (n - 1));
            m.node(WX[i] - nx * k, WY[i] - ny * k, WZ[i] - nz * k, u0, v, WC[i]); m.node(WX[i] + nx * k, WY[i] + ny * k, WZ[i] + nz * k, u1, v, WC[i]);
        }
        m.net(BRUSH, light, 2);
    }
    /** The same way once more with other widths and colour: a dark body under the light, so wind and light are seen on a pale sky. */
    private static void under(MagicMesh m, int n, float wide, int argb, float on) {
        for (int i = 0; i < n; i++) m.point(WX[i], WY[i], WZ[i], WH[i] * wide, alpha(argb, on * (WC[i] >>> 24) / 255f));
        m.ribbon(SOFT, false, 1, 0);
    }
    /** One gust: a blue body with white threads that run along it. */
    private static void gust(MagicMesh m, int n, float run, float repeat, float on) { under(m, n, 1.75f, BLUE, 0.85f * on); for (int i = 0; i < n; i++) WC[i] = alpha(WC[i], Math.min(1, 0.68f * on)); band(m, WIND, true, n, run, run + repeat); }
    /** Seen through their own eyes: what stands round them must not blind them. */
    private static boolean within(MagicMesh m) { return len(m.eye(0), m.eye(1) - 1.6f, m.eye(2)) < 1.3f; }
    /** Dust or a bit of cloud: a slow puff with a dark foot, so it is seen against a pale sky too. {@code f} 0..1 is its life. */
    private static void puff(MagicMesh m, int k, float f, float x, float y, float z, float half, int argb, float on) {
        if (f <= 0 || f >= 1 || on <= 0.02f) return;
        float a = on * smooth(f * 7) * (1 - f * f), h = half * (0.45f + 0.75f * ease(f)), g = k * 1.9f + f * (k % 2 == 0 ? 0.6f : -0.6f); h *= 0.75f + 0.5f * rnd(k, 77); y = Math.max(y, h * 1.15f); m.sprite(SMOKE, false, x, y - h * 0.10f, z, h * 1.45f, g, alpha(blend(argb, argb == DUST ? SHADE : DEEP, 0.35f), 0.95f * a)); m.sprite(k % 2 == 0 ? CLOUD : SMOKE, false, x + 0.25f * h, y + h * 0.15f, z, h * 0.95f, g + 1.4f, alpha(argb, 0.80f * a));
    }
    /** Bits thrown up from a place that fall back; {@code e} 0..1. */
    private static void thrown(MagicMesh m, Props.Model d, int n, int salt, float x, float y, float z, float far, float up, float size, float e) {
        if (e <= 0 || e >= 1) return;
        n = m.some(n, 2);
        for (int i = 0; i < n; i++) { float a = i * 2.4f + salt, r = far * (0.35f + 0.65f * rnd(i, salt)) * ease(e * 1.1f), h = up * (0.5f + 0.5f * rnd(i, salt + 1)) * 4 * e * (1 - e); turn(a + e * 5, e * 7 + i, i); put(m, d, x + cos(a) * r, y + h, z + sin(a) * r, size * (0.7f + 0.6f * rnd(i, salt + 2)) * clamp((1 - e) * 5), 0, 0, 0); }
    }
    private static void sparks(MagicMesh m, int n, int salt, float x, float y, float z, float far, float e) {
        if (e <= 0 || e >= 1) return;
        n = m.some(n, n / 2); float o = ease(e), left = 1 - e;
        for (int i = 0; i < n; i++) { float a = i * 2.4f + salt, h = rnd(i, salt) * 1.6f - 0.5f, r = far * (0.45f + 0.55f * rnd(i, salt + 1)) * o; m.sprite(SPARK, true, x + cos(a) * r, Math.max(0.08f, y + h * r - 0.8f * far * e * e), z + sin(a) * r, (0.14f + 0.18f * rnd(i, salt + 2)) * (0.4f + 0.6f * left), a, alpha(i % 3 == 0 ? CREAM : GOLD, left)); }
    }
    /** Blades of grass that the air presses over: from their foot along the way it blows, {@code flat} 0 upright .. 1 lying. */
    private static void grass(MagicMesh m, float x, float z, float ox, float oz, float flat, float high, int k, float on) {
        if (on <= 0.02f) return;
        float g = 1.35f * flat, c = cos(g) * high * on, s = sin(g) * high * on; int tint = k % 3 == 0 ? 0xFFD0E8A8 : k % 3 == 1 ? 0xFFB0CC88 : 0xFF90B068;
        for (int i = 0; i < 3; i++) { float q = i / 2f, w = i == 0 ? 0.075f : i == 1 ? 0.06f : 0.008f, a = s * q * (0.55f + 0.45f * q), b = c * q * (1.3f - 0.3f * q) + 0.02f * i, v = 0.665f - 0.09f * q; m.node(x + ox * a - oz * w, b, z + oz * a + ox * w, 0.80f, v, tint); m.node(x + ox * a + oz * w, b, z + oz * a - ox * w, 0.84f, v, tint); }
        m.net(KIT, false, 2);
    }
    /** A furrow torn into the ground: turf on both banks, dark earth between. {@code on} 1..0 closes it again. */
    private static void furrow(MagicMesh m, float x0, float z0, float x1, float z1, float half, float on, int salt) {
        float dx = x1 - x0, dz = z1 - z0, l = len(dx, 0, dz); if (l < 0.15f || on <= 0.02f) return;
        float a = dz / l, b = -dx / l; int n = Math.max(2, Math.min(8, Math.round(l / (half * 1.6f))));
        for (int i = 0; i <= n; i++) {
            float p = i / (float) n, w = half * on * Math.min(1, Math.min(p, 1 - p) * n * 0.6f + 0.12f), o = (rnd(i, salt) - 0.5f) * half * 0.4f, x = x0 + dx * p + a * o, z = z0 + dz * p + b * o, h = w * (0.5f + 0.5f * rnd(i, salt + 1)), k = w * (0.5f + 0.5f * rnd(i, salt + 2)), v = (i & 1) == 0 ? 0.70f : 0.80f;
            m.node(x + a * w * 1.5f, 0.02f, z + b * w * 1.5f, 0.79f, v - 0.12f, 0xFFDDE8D0); m.node(x + a * w * 0.7f, h, z + b * w * 0.7f, 0.86f, v - 0.12f, 0xFFFFFFFF); m.node(x, 0.03f, z, 0.19f, v + 0.05f, 0xFF4A3A34); m.node(x - a * w * 0.7f, k, z - b * w * 0.7f, 0.80f, v - 0.12f, 0xFFFFFFFF); m.node(x - a * w * 1.5f, 0.02f, z - b * w * 1.5f, 0.87f, v - 0.12f, 0xFFDDE8D0);
        }
        m.net(KIT, false, 5);
    }
    /** A feather that rocks down through the air: {@code f} 0..1 from where it broke loose to the ground. */
    private static void falling(MagicMesh m, Props.Model d, int k, float f, float x, float y, float z, float s, float hot) {
        if (f <= 0 || f >= 1) return;
        float w = sin(f * 9 + k * 1.7f), y1 = Math.max(0.12f, y * (1 - f * (0.6f + 0.4f * f))); aim(cos(k * 2.1f) + 0.5f * w, 0.35f * w, sin(k * 2.1f), 1.3f + 0.5f * w); put(m, d, x + 0.45f * w * cos(k), y1, z + 0.45f * w * sin(k), s * clamp(f * 8), hot, CREAM, smooth((f - 0.8f) / 0.2f));
    }

    // ------------------------------------------------------------------ White Shaft
    /** A long arrow with an eagle's beak for a point: the air before it opens in a slit, it goes through, the slit runs along with it, the grass lies down left and right of its way and feathers of light come down. */
    private static void shaft(MagicMesh m, float t) {
        if (t >= 38) return;
        float draw = smooth((t - 4) / 6), X = mix(0.289f, 0.409f, draw), Y = 1.474f, u = t - 12.2f, there = 1.35f + 5.1f * Math.max(0, u), s = 0.80f, z, fade = 1 - smooth((t - 25) / 11);
        float open = smooth((t - 4.5f) / 6) * (1 - smooth((t - 13) / 3)), tail = u < 0 ? 0 : Math.min(24, there - 1.2f);
        if (open > 0.02f) for (int k = 0; k < 3; k++) {                                                  // the slit: a narrow bright cut in blue air, upright before the point
            float h = (k == 0 ? 1.45f : k == 1 ? 1.25f : 1.05f) * open, w = (k == 0 ? 0.42f : k == 1 ? 0.20f : 0.08f) * (0.4f + 0.6f * open) * (1 + 0.05f * sin(t * 1.3f));
            for (int i = 0; i < 7; i++) { float q = i / 3f - 1; way(i, X + 0.05f * sin(q * 4 + 1), Y + q * h, 3.75f, w, alpha(k == 0 ? DEEP : k == 1 ? GOLD : CREAM, k == 0 ? 0.95f * open : open)); }
            band(m, GLEAM, k > 0, 7, 0, 1);
        }
        if (tail > 1) {
            float close = 1 - smooth((t - 17) / 9), a = 2.2f; for (int k = 0; k < 2; k++) {      // it is torn on behind the arrow and heals
                for (int i = 0; i < 14; i++) { float q = i / 13f; way(i, X, Y + 0.06f * sin(q * 14), mix(a, tail, q), (k == 0 ? 0.62f : 0.15f) * (0.25f + 0.75f * close), alpha(k == 0 ? WHITE : SUN, smooth(close * 1.5f) * smooth(q * 5) * (k == 0 ? 1 : 0.9f))); }
                if (k == 0) gust(m, 14, -t * 0.1f, 2.6f, 1.4f); else band(m, GLEAM, true, 14, 0, 1);
            }
        }
        if (u < 5.2f) {                                                                                  // the arrow
            if (u < 0) { z = mix(0.341f, 0.096f, draw) + 1.70f * s; aim(0, 0, 1, PI + 0.02f * sin(t * 2.5f) * draw); Props.thing(m, KIT, PiercerAModels.SHAFT, X, Y, z, ux, uy, uz, sx, sy, sz, s, -9, mix(-1.75f, 1.9f, ease(t / 5)), 1, 0.65f * (1 - smooth((t - 2) / 5)), CREAM, 0); }
            else { s = mix(0.80f, 1.75f, smooth(u / 1.3f)); z = there; aim(0, 0, 1, PI + u * 0.55f); put(m, PiercerAModels.SHAFT, X, Y, z, s, 0.10f, CREAM, smooth((u - 4.2f))); }
            float tip = z + 1.8f * s; m.halo(X, Y, tip, 0.4f, 0.7f + 0.9f * clamp(u + 0.2f), alpha(SUN, 0.75f * smooth(t / 6) * (1 - smooth(u - 4.2f))));
            if (u > 0.3f) for (int k = 0; k < 6; k++) {                                                  // the air parts at the beak
                float g = k * TAU / 6 + 0.5f, c = cos(g), d = sin(g); for (int i = 0; i < 6; i++) { float q = i / 5f; way(i, X + c * 0.95f * q * (0.6f + 0.4f * q), Math.max(0.1f, Y + d * 0.95f * q * (0.6f + 0.4f * q)), tip + 0.25f - 4.2f * q, 0.05f + 0.24f * q, alpha(k % 2 == 0 ? WHITE : SKY, (1 - q) * (1 - smooth(u - 4)))); }
                under(m, 6, 1.1f, BLUE, 0.8f); band(m, WIND, true, 6, -t * 0.2f, 0.7f - t * 0.2f);
            }
        }
        for (int i = 0, n = m.some(22, 12); i < n; i++) for (int e = -1; e <= 1; e += 2) {               // the grass
            float gz = 2.4f + 21.5f * i / n + 0.35f * rnd(i, e + 3), w = t - 12.2f - (gz - 3) / 5.1f; if (w <= 0) continue;
            float flat = ease(w / 2.5f) * (1 - 0.55f * smooth((w - 9) / 12)); grass(m, X + e * (0.22f + 0.20f * rnd(i, e + 5)), gz, e, 0.3f, flat, 0.75f + 0.35f * rnd(i, e + 7), i, smooth(w) * fade);
        }
        for (int i = 0; i < 6; i++) { float gz = 3.5f + 3.6f * i, w = t - 12.4f - (gz - 3) / 5.1f; puff(m, i, w / 12, X + (i % 2 == 0 ? 0.8f : -0.8f) * (0.4f + w * 0.10f), 0.3f, gz, 0.75f, DUST, 0.7f); }
        for (int i = 0; i < 10; i++) { float gz = 3.0f + 2.1f * i, w = t - 12.6f - (gz - 3) / 5.1f; falling(m, PiercerAModels.LIGHTF, i, w / (15 + 5 * rnd(i, 4)), X + (rnd(i, 1) - 0.5f) * 1.5f, 1.9f + 0.8f * rnd(i, 2), gz, 0.95f, 0.22f); }
    }

    // ------------------------------------------------------------------ Covey of Quills
    private static final float[] FOES = {-3.4f, 0, 8, -1.1f, 0, 10.4f, 1.7f, 0, 9, 4, 0, 7.2f};
    private static final float[] LANDS = {16, 19, 22.5f, 26};
    /** A partridge of folded quills: {@code flap} lifts its wings, {@code fold} lays them back along it. */
    private static void bird(MagicMesh m, float x, float y, float z, float yaw, float pitch, float roll, float s, float flap, float fold, float hot, float gone) {
        turn(yaw, pitch, roll); keep(0); put(m, PiercerAModels.BIRD, x, y, z, s, hot, CREAM, gone);
        for (int e = 1; e >= -1; e -= 2) { back(0); at(x, y, z, e * 0.17f * s, 0.10f * s, 0.12f * s); rollOn(e * flap); yawOn(-e * fold); put(m, e > 0 ? PiercerAModels.BIRDWINGL : PiercerAModels.BIRDWINGR, V[0], V[1], V[2], s * 1.25f, hot, CREAM, gone); }
    }
    private static void flight(int i, float f, float tx, float ty, float tz) {
        float o = i - 1.5f, g = 1 - f, cx = tx * 0.55f + o * 2.6f, cy = 4.6f + 0.7f * (i % 2), cz = tz * 0.42f;
        V[0] = g * g * (0.41f + o * 0.15f) + 2 * g * f * cx + f * f * tx; V[1] = g * g * 1.75f + 2 * g * f * cy + f * f * ty; V[2] = g * g * 1.1f + 2 * g * f * cz + f * f * tz;
    }
    /** Four partridges folded out of quills burst whirring from the string, spread, each finds its foe, closes its wings and strikes as an arrow; the barbs fly. */
    private static void covey(MagicMesh m, float t) {
        if (t >= 44) return;
        int n = m.places > 0 ? Math.min(4, m.places) : 4; boolean own = m.places <= 0; float draw = smooth((t - 4) / 5);
        for (int i = 0; i < 4; i++) {
            int j = i % n * 3; float tx = own ? FOES[j] : m.place[j], ty = (own ? 0 : m.place[j + 1]) + 1.15f, tz = own ? FOES[j + 2] : m.place[j + 2], go = 10 + i * 0.35f, land = LANDS[i], f = clamp((t - go) / (land - go));
            if (t < go) {                                                                                // they lie on the string one beside the other and ruffle
                float in = ease((t - 0.6f * i) / 5), z0 = 0.35f + 0.34f + 0.42f * (i / 2) * 1.6f - 0.25f * draw, side = (i % 2 == 0 ? -0.13f : 0.13f); if (in <= 0) continue;
                bird(m, mix(0.29f, 0.41f, draw) + side, 1.56f + 0.10f * (i / 2) + 0.03f * sin(t * 3 + i), z0 + 0.25f, 0.04f * sin(t * 2.3f + i * 2), 0.26f, 0.2f * side, 0.62f * in, 0.25f + 0.14f * sin(t * 4 + i * 1.7f), 1.15f, 0.45f * (1 - in), 0); continue;
            }
            float e = f * (0.62f + 0.38f * f);
            if (f < 1) {
                flight(i, e, tx, ty, tz); float x = V[0], y = V[1], z = V[2]; flight(i, Math.min(1.02f, e + 0.03f), tx, ty, tz); float dx = V[0] - x, dy = V[1] - y, dz = V[2] - z, dive = smooth((f - 0.66f) / 0.16f), s = mix(0.62f, 1.45f, smooth((t - go) / 3)), yaw = (float) Math.atan2(dx, dz), pitch = (float) Math.atan2(dy, len(dx, 0, dz));
                for (int k = 0; k < 7; k++) { float q = k / 6f; flight(i, Math.max(0, e - 0.24f * (1 - q)), tx, ty, tz); way(k, V[0], V[1], V[2], s * (0.10f + 0.20f * q), alpha(CREAM, q * smooth((t - go) / 2))); } under(m, 7, 1.3f, 0xFFA8642C, 0.75f); band(m, WIND, true, 7, -t * 0.15f, 0.6f - t * 0.15f);
                bird(m, x, y, z, yaw, pitch * mix(0.55f, 1, dive), 0.25f * (i - 1.5f) * (1 - dive), s, mix(0.15f + 1.0f * sin(t * 2.9f + i * 1.9f), 0.12f, dive), 1.25f * dive, 0.12f * dive, 0);
            } else {
                float w = t - land, g = w / 13; m.sprite(SPARK, true, tx, ty, tz, 1.5f * (1 - clamp(w / 5)), 0.5f, alpha(SUN, 1 - clamp(w / 5))); m.halo(tx, ty, tz, 0.3f, 1.2f, alpha(GOLD, 0.7f * (1 - clamp(w / 6)))); puff(m, i, w / 10, tx, ty, tz, 1.0f, 0xFFF0DDB4, 0.8f);
                if (g < 1) for (int k = 0, c = m.some(11, 6); k < c; k++) { float a = k * 2.4f + i, h = rnd(k, i) * 1.5f - 0.35f, r = (0.4f + 1.5f * rnd(k, i + 4)) * ease(g * 1.4f); aim(cos(a), h + 0.7f - 2.2f * g, sin(a), k + g * 4); put(m, PiercerAModels.BARB, tx + cos(a) * r, Math.max(0.1f, ty + h * r * 0.8f + 0.5f * g - 2.0f * g * g), tz + sin(a) * r, 1.05f, 0, 0, smooth((g - 0.7f) / 0.3f)); }
            }
        }
        float r = t - 10; if (r > 0 && r < 11) { for (int k = 0; k < 6; k++) { float a = k * 2.4f, q = ease(r / 9); aim(cos(a), 0.5f - r * 0.12f, sin(a), k + r * 0.4f); put(m, PiercerAModels.BARB, 0.41f + cos(a) * 1.1f * q, 1.7f + 0.6f * sin(k * 2f) * q - 1.3f * (r / 11) * (r / 11), 1.1f + sin(a) * 0.9f * q, 0.8f, 0, 0, smooth((r - 7) / 4)); } puff(m, 1, r / 9, 0.41f, 1.6f, 1.2f, 0.8f, 0xFFF0DDB4, 0.6f); }
    }

    // ------------------------------------------------------------------ Updraft Vault
    /** How far and how high they have flown: the picture moves with them, what stays behind is drawn that much further back. The lift is the one in heavenpiercer_updraft_vault.py. */
    private static float ran(float t) { float f = 1 - clamp((t - 6.5f) / 9.5f); return 11 * (1 - f * f); }
    private static float lift(float t) { return t <= 6 || t >= 17 ? 0 : 1.55f * (float) Math.pow(sin(PI * (t - 6) / 11), 0.8); }
    /** A tall column of wind lifts them; two great blue pinions press down once under their feet and fold; wisps follow the leap, and where they land the grass is blown flat. */
    private static void vault(MagicMesh m, float t) {
        if (t >= 36) return;
        float gone = ran(t), y = lift(t), up = smooth((t - 0.5f) / 6), out = 1 - smooth((t - 13) / 9), high = 7.2f * ease((t - 0.5f) / 7);
        if (out > 0) {
            for (int k = 0, n = m.some(8, 5); k < n; k++) {                                              // the column: broad threads of wind that climb, each with its own bow
                float a = k * TAU / n, r = 0.75f + 0.25f * (k % 3); for (int i = 0; i < 10; i++) { float q = i / 9f, w = a + 0.55f * sin(q * 3 + k) + t * 0.05f, b = r * (1.25f - 0.55f * sin(PI * Math.min(1, q * 1.15f)) + 0.55f * q * q); way(i, cos(w) * b, 0.05f + high * q, sin(w) * b - gone, 0.42f + 0.34f * q, alpha(k % 3 == 0 ? 0xFFD8EEFF : WHITE, up * out * smooth(q * 6) * (1 - q * q) * 0.95f)); }
                gust(m, 10, t * 0.13f + k * 0.3f, -1.1f, within(m) ? 0.5f : 1.35f);
            }
            for (int k = 0, n = m.some(16, 8); k < n; k++) { float q = frac(t * 0.055f + k * 0.0625f), a = k * 2.4f + t * 0.35f, r = 0.7f + 0.8f * rnd(k, 2) + 0.4f * q; turn(a, t * 0.5f + k, t * 0.3f + k * 2); put(m, PiercerAModels.LEAF, cos(a) * r, 0.1f + q * high, sin(a) * r - gone, 1.5f * up * out * smooth(q * 8) * smooth((1 - q) * 5), 0, 0, 0); }
            for (int k = 0; k < 7; k++) { float q = frac(t * 0.08f + k / 7f), a = k * 0.9f; puff(m, k, q, cos(a) * (1.7f - 0.9f * q), 0.2f + 1.3f * q, sin(a) * (1.7f - 0.9f * q) - gone, 0.75f, DUST, 0.75f * up * out); }
        }
        float in = ease((t - 1) / 4), fold = smooth((t - 11) / 5), off = smooth((t - 14) / 4), s = 1.18f * (0.25f + 0.75f * in);
        if (t > 1 && off < 1) {                                                                          // the pinions: raised, then one long stroke down
            float g1 = mix(0.62f * smooth((t - 1) / 4), -0.62f, smooth((t - 5.8f) / 3)), g2 = mix(0.35f, -0.35f, smooth((t - 6.6f) / 3.2f)) + 0.45f * span(t, 5.8f, 7, 7.5f, 9);
            for (int e = 1; e >= -1; e -= 2) {
                turn(0, 0.10f, 0); float x = e * 0.22f, py = y + 0.34f, z = -0.05f; rollOn(e * g1); yawOn(-e * 1.05f * fold); put(m, e > 0 ? PiercerAModels.PINIONL : PiercerAModels.PINIONR, x, py, z, s, 0.5f * (1 - in), WHITE, Math.max(1 - in, off));
                at(x, py, z, e * 1.35f * s, 0, 0.12f * s); rollOn(e * g2); yawOn(-e * 0.8f * fold); put(m, e > 0 ? PiercerAModels.HANDL : PiercerAModels.HANDR, V[0], V[1], V[2], s, 0.5f * (1 - in), WHITE, Math.max(1 - in, off));
                float beat = span(t, 6.2f, 8, 9, 14); if (beat > 0.02f) for (int k = 0; k < 2; k++) { for (int i = 0; i < 6; i++) { float q = i / 5f; way(i, e * (1.2f + 1.5f * k) * (1 + 0.15f * q), y - 0.1f + 1.7f * (1 - q) * 0.55f - 0.4f * q + 0.1f, -0.7f - 0.5f * k + 0.3f * q - (gone - ran(t - 2 * (1 - q))) * 0.3f, 0.25f + 0.2f * q, alpha(WHITE, beat * sin(PI * q))); } gust(m, 6, -t * 0.2f, 0.6f, 1); }
            }
        }
        float fly = smooth((t - 7) / 3) * (1 - smooth((t - 18) / 8));
        if (fly > 0.02f) for (int k = 0; k < 5; k++) {                                                    // wisps that hang in the way they took
            float a = k * TAU / 5; for (int i = 0; i < 12; i++) { float q = i / 11f, b = Math.max(6.5f, Math.min(t, 16.5f) - 7.5f * (1 - q)), r = 0.30f + 0.45f * (1 - q); way(i, cos(a + q * 1.6f) * r, Math.max(0.15f, lift(b) + 0.75f + sin(a + q * 1.6f) * r), ran(b) - gone - 0.35f, 0.14f + 0.30f * q * (1.2f - q), alpha(k % 2 == 0 ? WHITE : SKY, fly * smooth(q * 3) * (1 - 0.4f * q))); }
            gust(m, 12, -t * 0.12f + k * 0.2f, 0.9f, 1.4f);
        }
        float w = t - 16.5f; if (w > 0) {                                                                 // down
            float o = ease(w / 7), on = 1 - smooth((w - 9) / 10);
            for (int k = 0, n = m.some(34, 16); k < n; k++) { float a = k * 2.4f, r = 0.6f + 2.6f * (float) Math.sqrt((k + 0.5f) / n), hit = smooth((o * 3.6f - r) * 2.5f); grass(m, cos(a) * r, sin(a) * r, cos(a), sin(a), hit * (1 - 0.6f * smooth((w - 7) / 9)), 0.55f + 0.35f * rnd(k, 3), k, on * hit); }
            for (int k = 0; k < 9; k++) { float a = k * TAU / 9 + 0.2f, r = 0.5f + 2.5f * o; puff(m, k, w / 13, cos(a) * r, 0.25f, sin(a) * r, 0.85f, DUST, 0.85f); }
            thrown(m, PiercerAModels.LEAF, 9, 5, 0, 0.2f, 0, 2.6f, 1.3f, 1.6f, w / 15); thrown(m, PiercerAModels.CLOD, 7, 11, 0, 0, 0, 2.0f, 0.9f, 0.9f, w / 10);
        }
    }

    // ------------------------------------------------------------------ Pinion Screen
    /** Nine barred eagle feathers as tall as a gate plant themselves one after the other in a bow before them, vane over vane; blows make them swing; then all of them flick outward and are gone. */
    private static void screen(MagicMesh m, float t) {
        if (t >= 54) return;
        boolean inside = within(m); float s = inside ? 0.40f : 0.84f, all = 1 - smooth((t - 45) / 6), hold = smooth((t - 12) / 4) * (1 - smooth((t - 41) / 3));      // through their own eyes the screen is only breast-high
        for (int i = 0; i < 9; i++) {
            float a = 1.36f - 0.34f * i, land = 3.5f + i * 0.95f, f = clamp((t - land + 3.5f) / 3.5f), w = t - land, ca = cos(a), sa = sin(a), r = 2.35f + 0.13f * (i % 2); if (f <= 0) continue;
            float hit1 = 0.42f * (float) Math.exp(-Math.abs(i - 3) * 0.7f) * wob(t - 21), hit2 = 0.42f * (float) Math.exp(-Math.abs(i - 6) * 0.7f) * wob(t - 31), gale = 0.20f * span(t, 13, 14.5f, 15, 20), fl = t - 44 - 0.35f * Math.abs(i - 4), flick = fl > 0 ? 1.5f * smooth(fl / 5) - 0.22f * span(t, 42, 44, 44, 46) : -0.22f * span(t, 41, 44, 44.2f, 45);
            float lean = 0.13f + (w > 0 ? 0.14f * (float) Math.exp(-w * 0.35f) * sin(w * 1.9f) : 0) - hit1 - hit2 + gale + flick + 0.02f * sin(t * 0.2f + i), c = cos(lean), n = sin(lean), y = 6.5f * (1 - f * f) + (fl > 0 ? 0.9f * smooth(fl / 6) : 0), out = r + (fl > 0 ? 1.7f * smooth(fl / 6) : 0), tw = 0.10f * (i % 2 == 0 ? 1 : -1);
            ux = sa * n; uy = c; uz = ca * n; sx = cos(a + tw); sy = 0; sz = -sin(a + tw); float d = sx * ux + sz * uz; sx -= ux * d; sy -= uy * d; sz -= uz * d; d = len(sx, sy, sz); sx /= d; sy /= d; sz /= d; front();
            put(m, i % 2 == 0 ? PiercerAModels.PLUME : PiercerAModels.PLUME2, sa * out, y, ca * out, s, 0.35f * (1 - f) + 0.55f * clamp(fl / 6), CREAM, smooth((fl - 3) / 4.5f));
            if (w < 0) { for (int k = 0; k < 4; k++) way(k, sa * out, y + 1.2f + 1.5f * k, ca * out, 0.42f, alpha(WHITE, (1 - k / 3f) * f)); gust(m, 4, t * 0.2f, 0.5f, 1); }
            else { thrown(m, PiercerAModels.CLOD, 3, i * 5, sa * r, 0.05f, ca * r, 0.7f, 0.7f, 0.75f, w / 8); if (i % 2 == 0) puff(m, i, w / 10, sa * r, 0.2f, ca * r, 0.6f, DUST, 0.7f); }
            if (i < 8 && hold > 0.02f && !inside) for (int k = 0; k < 2; k++) {                          // light stands in the gaps between them
                float b = a - 0.17f, q = 0.75f + 0.25f * sin(t * 0.35f + i * 1.3f); for (int j = 0; j < 4; j++) { float h = j / 3f, o = r - 0.22f + 0.35f * h * s; way(j, sin(b) * o, 0.15f + 2.7f * s * h, cos(b) * o, k == 0 ? 0.22f : 0.08f, alpha(k == 0 ? GOLD : CREAM, hold * q)); } band(m, GLEAM, true, 4, 0, 1);
            }
        }
        for (int e = 0; e < 2; e++) {                                                                     // two blows against it
            float w = t - (e == 0 ? 21 : 31), a = 1.36f - 0.34f * (e == 0 ? 3 : 6), x = sin(a) * 2.65f, z = cos(a) * 2.65f, y = inside ? 0.8f : 1.5f; if (w <= 0 || w > 12) continue;
            m.sprite(SPARK, true, x, y, z, 1.3f * (1 - clamp(w / 5)), 0.6f, alpha(SUN, 1 - clamp(w / 5))); sparks(m, 9, 3 + e, x, y, z, 1.4f, w / 9); for (int k = 0; k < 3; k++) falling(m, PiercerAModels.RAZOR, k + e * 3, w / 12, x + 0.3f * (k - 1), y + 0.2f * k, z + 0.25f, 0.55f, 0);
        }
        float p = t - 13.5f; if (p > 0) for (int k = 0, n = m.some(26, 13); k < n; k++) { float a = 1.35f - 2.7f * (k + 0.5f * rnd(k, 1)) / n, r = 2.95f + 1.3f * rnd(k, 2); grass(m, sin(a) * r, cos(a) * r, sin(a), cos(a), ease((p - r + 2.9f) / 3) * (0.55f + 0.45f * (1 - smooth((p - 5) / 7))), 0.55f + 0.35f * rnd(k, 3), k, smooth(p) * all); }      // the shove lays the grass over
    }
    /** A stroke that dies away. */
    private static float wob(float w) { return w <= 0 ? 0 : (float) Math.exp(-w * 0.28f) * cos(w * 1.1f) * smooth(w * 1.5f); }

    // ------------------------------------------------------------------ Stooping Talon
    /** The four toes: which way they point. */
    private static final float[] TOES = {0.95f, 0, -0.95f, PI};
    /** An eagle's foot, the ball of it at x y z: {@code grip} 0 = spread wide, 1 = closed. */
    /** How high the clouds of {@link #talon} lie: what is above them of the leg is not seen. */
    private static final float SKYLINE = 10.6f;
    private static void foot(MagicMesh m, float x, float y, float z, float s, float yaw, float grip, float tip, float hot, float gone) {
        turn(yaw, tip, 0); keep(0); Props.thing(m, KIT, PiercerAModels2.LEG, x, y, z, ux, uy, uz, sx, sy, sz, s, -99, (SKYLINE + 0.9f - y) / s, 1, hot, CREAM, gone); put(m, PiercerAModels.BALL, x, y, z, s, hot, CREAM, gone);
        for (int i = 0; i < 4; i++) {
            float e1 = mix(0.02f, -0.62f, grip), e2 = mix(-0.55f, -1.28f, grip), e3 = mix(-0.95f, -1.75f, grip), a = TOES[i], q = i == 3 ? 0.90f : 1; back(0); yawOn(-a);      // front = the way the toe points
            keep(1); at(x, y, z, 0, -0.04f * s, 0.32f * s); float px = V[0], py = V[1], pz = V[2]; toe(e1); put(m, PiercerAModels.TOE, px, py, pz, s * q, hot, CREAM, gone); px += ux * 0.92f * s * q; py += uy * 0.92f * s * q; pz += uz * 0.92f * s * q;
            back(1); toe(e2); put(m, PiercerAModels.TOE2, px, py, pz, s * q, hot, CREAM, gone); px += ux * 0.74f * s * q; py += uy * 0.74f * s * q; pz += uz * 0.74f * s * q; back(1); toe(e3); put(m, PiercerAModels.CLAW, px, py, pz, s * q, hot, CREAM, gone);
        }
    }
    /** From a thing whose front is the way out: its up now points out and {@code e} above the level, its front to the sky. */
    private static void toe(float e) { nodOn(PI / 2 - e); sx = -sx; sy = -sy; sz = -sz; fx = -fx; fy = -fy; fz = -fz; }
    /** A shadow grows on the grass; one gigantic eagle's foot stoops out of the sky, spreads, slams down and closes round the spot: four furrows. */
    private static void talon(MagicMesh m, float t) {
        if (t >= 50) return;
        m.hold(8); float fall = clamp((t - 7) / 11.5f), lift = smooth((t - 38) / 11), near = smooth((t - 1) / 17) * (1 - lift), S = 1.72f, y = mix(17, 2.62f, fall * fall) + 9 * lift * lift + (t > 18.5f ? 0.25f * (float) Math.exp(-(t - 18.5f) * 0.5f) * sin((t - 18.5f) * 2) : 0);
        float grip = mix(0.75f, 0, smooth((t - 9) / 6)); if (t > 18.5f) grip = 0.70f * smooth((t - 18.8f) / 5) + 0.05f * sin(t * 0.7f) * span(t, 23, 26, 32, 36); if (t > 34) grip = mix(0.70f, 0.30f, smooth((t - 35) / 5)); float in = smooth((t - 4) / 5), gone = Math.max(0, smooth((t - 42) / 7.5f));
        m.sign(SOFT, false, 0, 0.05f, 8, 0, 1, 0, 1.4f + 3.6f * near, 0, alpha(0xFF0C1A10, 0.80f * near)); m.sign(SOFT, false, 0, 0.06f, 8, 0, 1, 0, 0.8f + 2.2f * near, 0, alpha(0xFF08120C, 0.7f * near));
        if (t > 3) foot(m, 0, y, 8, S * (0.55f + 0.45f * in), 0.42f, grip, 0.10f * (1 - fall) - 0.16f * lift, 0.5f * (1 - in), Math.max(1 - in, gone));
        // a bank of clouds gathers over the spot, wide and flat, and turns round a bright opening; the foot comes out of it
        float bank = smooth((t - 0.5f) / 7) * (1 - smooth((t - 41) / 8)); m.sprite(SOFT, true, 0, SKYLINE, 8, 3.6f * bank, 0, alpha(SUN, 0.55f * bank));
        for (int k = 0, n = m.some(17, 11); k < n; k++) { boolean in1 = k % 3 == 0; float a = k * 2.39996f + t * (in1 ? 0.05f : 0.03f), r = (in1 ? 2.1f : 3.3f + 1.9f * rnd(k, 31)) * (1.6f - 0.6f * bank), h = SKYLINE - (in1 ? 0.05f : 0.25f) + 0.35f * sin(k * 1.7f); puff(m, k, 0.25f + 0.08f * sin(t * 0.12f + k), cos(a) * r, h, 8 + sin(a) * r, in1 ? 1.05f : 1.45f, in1 ? 0xFFFFF4DC : 0xFFDCE6F6, 0.95f * bank); }
        if (t > 7 && t < 21) for (int k = 0; k < 5; k++) { float a = k * TAU / 5, r = 1.5f + 1.2f * (k % 2); for (int i = 0; i < 5; i++) { float q = i / 4f; way(i, cos(a) * r * (1 - 0.3f * q), y + 0.4f + 5.5f * q, 8 + sin(a) * r * (1 - 0.3f * q), 0.32f, alpha(WHITE, sin(PI * Math.min(1, q + 0.12f)) * fall * (1 - smooth((t - 18.5f) / 2.5f)))); } gust(m, 5, t * 0.25f + k * 0.2f, 0.7f, 1); }
        float w = t - 18.5f; if (w <= 0) { m.hold(-1); return; }
        float close = 1 - smooth((t - 41) / 7), drag = smooth((t - 19) / 6);
        for (int i = 0; i < 4; i++) { float a = 0.42f + TOES[i], r0 = i == 3 ? 3.7f : 4.1f, r1 = mix(r0 - 0.3f, 1.7f, drag); furrow(m, sin(a) * r0, 8 + cos(a) * r0, sin(a) * r1, 8 + cos(a) * r1, 0.55f, close * clamp(w), i * 7); thrown(m, PiercerAModels.CLOD, 4, i * 3 + 1, sin(a) * 3.1f, 0.1f, 8 + cos(a) * 3.1f, 1.5f, 1.7f, 1.5f, w / 13); }
        for (int k = 0; k < 9; k++) { float a = k * TAU / 9, r = 2.2f + 2.6f * ease(w / 12); puff(m, k, (w - 0.2f * (k % 3)) / 15, cos(a) * r, 0.35f, 8 + sin(a) * r, 1.15f, DUST, 0.9f); }
        for (int k = 0, n = m.some(14, 9); k < n; k++) { float a = k * 2.4f, r = 3.2f + 1.4f * rnd(k, 1); grass(m, cos(a) * r, 8 + sin(a) * r, cos(a), sin(a), ease(w / 4) * (1 - 0.5f * smooth((w - 8) / 8)), 0.7f + 0.3f * rnd(k, 2), k, close); }
        for (int k = 0; k < 5; k++) falling(m, PiercerAModels.RAZOR, k, (w - k) / 24, cos(k * 1.3f) * 1.8f, 5.0f, 8 + sin(k * 1.3f) * 1.8f, 0.95f, 0);
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Moulting Gale
    /** A model of wind (its colours are its normals): a soft blue body that is thicker along its outline, and the plumage drawn on it in white. {@code foot} = below this height it fades away. */
    private static void wind(MagicMesh m, Props.Model d, float x, float y, float z, float s, float foot, float on, int body, int edge, int light) {
        if (on <= 0.02f) return;
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i < d.faces; i++) {
            boolean seen = false;
            for (int k = 0; k < 4; k++) {
                int c = d.col[i * 4 + k], p = i * 12 + k * 3; float a = d.at[p] * s, b = d.at[p + 1] * s, g = d.at[p + 2] * s, X = x + sx * a + ux * b + fx * g, Y = y + sy * a + uy * b + fy * g, Z = z + sz * a + uz * b + fz * g, na = (c >> 16 & 255) / 127.5f - 1, nb = (c >> 8 & 255) / 127.5f - 1, nc = (c & 255) / 127.5f - 1;
                float nx = sx * na + ux * nb + fx * nc, ny = sy * na + uy * nb + fy * nc, nz = sz * na + uz * nb + fz * nc, vx = m.eye(0) - X, vy = m.eye(1) - Y, vz = m.eye(2) - Z, f = (nx * vx + ny * vy + nz * vz) / Math.max(1e-3f, len(vx, vy, vz)); boolean near = f > (pass == 0 ? -0.04f : 0.10f);
                float rim = (1 - Math.abs(f)) * (1 - Math.abs(f)), low = smooth((d.at[p + 1] - foot) * 1.1f) * on; f = pass == 0 ? 0.74f + 0.26f * rim : 0.50f + 0.20f * rim;
                seen |= near && low > 0.03f; WX[k] = X; WY[k] = Y; WZ[k] = Z; WH[k] = f * low; WC[k] = pass == 0 ? blend(blend(body, edge, rim), WHITE, 0.30f * Math.max(0, ny)) : light;
            }
            if (!seen) continue;
            for (int j = 0; j < 4; j++) { int k = j == 2 ? 3 : j == 3 ? 2 : j; m.node(WX[k], WY[k], WZ[k], pass == 0 ? 0.5f : d.uv[i * 8 + k * 2], pass == 0 ? 0.5f : d.uv[i * 8 + k * 2 + 1], alpha(WC[k], WH[k])); }
            m.net(pass == 0 ? SOFT : BRUSH, pass == 1, 2);
        }
    }
    /** An eagle of wind, only head and shoulders, rises behind them, leans over and shrieks: long bands of gale roll out of its beak and carry razor feathers that cut everything before them. */
    private static void gale(MagicMesh m, float t) {
        if (t >= 44) return;
        float in = smooth((t - 0.5f) / 8), out = smooth((t - 29) / 11), rear = span(t, 5, 10, 11, 14), cry = smooth((t - 11.5f) / 2.5f) * (1 - smooth((t - 26) / 6)), on = in * (1 - out), S = 2.05f * (0.72f + 0.28f * in) * (1 + 0.12f * out), x = 0, y = 3.05f + 0.4f * rear - 2.4f * (1 - in), z = -2.95f - 0.55f * rear + 0.75f * cry, nod = 0.30f * rear - 0.16f * cry + 0.03f * sin(t * 1.7f) * cry;
        for (int k = 0; k < 5 && in < 1; k++) { float a = k * 1.25f + 0.4f; for (int i = 0; i < 8; i++) { float q = i / 7f; way(i, cos(a) * (3.4f - 2.2f * q), 0.2f + 3.6f * q * in, -2.2f + sin(a) * (2.4f - 1.4f * q), 0.35f, alpha(WHITE, sin(PI * q) * in * (1 - in) * 4)); } gust(m, 8, -t * 0.12f, 0.8f, 1); }      // the air gathers from the grass
        turn(0, nod, 0); keep(0); wind(m, PiercerAModels.WINDEAGLE, x, y, z, S, -1.35f, on, 0xFF3E86D6, 0xFF173F86, 0xFFA9D4F6);
        wind(m, PiercerAModels.WINDBEAK, x, y, z, S, -9, on, 0xFFF3B93C, 0xFF9A5A10, CREAM); at(x, y, z, 0, 1.20f * S, 0.74f * S); float jx = V[0], jy = V[1], jz = V[2]; nodOn(0.62f * cry); at(jx, jy, jz, 0, -1.20f * S, -0.74f * S); wind(m, PiercerAModels.WINDJAW, V[0], V[1], V[2], S, -9, on, 0xFFE0A030, 0xFF8A4E10, CREAM); back(0);
        for (int e = -1; e <= 1; e += 2) {                                                              // the eyes under dark brows
            at(x, y, z, e * 0.56f * S, 1.52f * S, 0.70f * S); float a = V[0], b = V[1], c = V[2]; m.sprite(SOFT, false, a, b, c, 0.38f, 0, alpha(0xFF2A1404, on)); m.sprite(SOFT, true, a, b, c, 0.24f, 0, alpha(GOLD, on)); m.sprite(SPARK, true, a, b, c, 0.42f + 0.25f * cry, 0.3f * e, alpha(SUN, on));
            at(x, y, z, e * 0.26f * S, 1.54f * S, 0.98f * S); float p = V[0], q = V[1], r = V[2]; at(x, y, z, e * 0.66f * S, 1.70f * S, 0.56f * S); m.streak(SMOKE, false, p, q, r, V[0] - p, V[1] - q, V[2] - r, 0.20f, alpha(INK, on), alpha(DEEP, 0.8f * on));
        }
        at(x, y, z, 0, 1.18f * S, 1.30f * S); float bx = V[0], by = V[1], bz = V[2], blow = clamp((t - 12) / 4.5f), end = smooth((t - 26) / 8);
        if (blow > 0 && end < 1) {                                                                       // the gale: three round hulls of wind, one in the other, that wind out of the beak and open into the cone
            float far = 12.5f * blow, near = 9.0f * end, clear = within(m) ? 0.45f : 1, dy = 1.35f - by, dz = 12 - bz, l = len(0, dy, dz);
            for (int k = 0; k < 4; k++) {
                float wide = k == 0 ? 1 : k == 1 ? 0.94f : k == 2 ? 0.66f : 0.36f; int c = k == 0 ? 0xFF2F78CC : k == 1 ? 0xFF9CD0FF : k == 2 ? SKY : 0xFFE4F3FF;
                for (int i = 0; i <= 8; i++) { float q = i / 8f, r = mix(near, far, q), f = r / 12.5f; m.ring(r, wide * (0.22f + 0.9f * f + 3.3f * f * f) * (1 + 0.05f * sin(r * 0.9f - t * 0.9f + k)), alpha(c, (k == 0 ? 0.42f : k == 3 ? 0.16f : 0.22f) * (1.5f - 0.7f * f) * smooth(q * 6) * smooth((1 - q) * 3) * (1 - end) * clear)); }
                m.turned(k == 0 ? SOFT : k == 2 ? STREAK : RIBBON, k > 0, bx, by, bz, 0, dy / l, dz / l, 18, k == 0 ? 0 : 3, k == 0 ? 0 : 1.1f, k == 0 ? 0.5f : -t * (0.07f + 0.02f * k), k == 0 ? 0.5f : t * 0.03f, k == 0 ? 0 : 0.45f, EVEN);
            }
            for (int k = 0, n = m.some(7, 4); k < n; k++) { float a0 = k * TAU / n; for (int i = 0; i <= 18; i++) { float q = i / 18f, r = mix(near, far, q), f = r / 12.5f, a = a0 + 3.4f * f - t * 0.16f, R = 1.03f * (0.22f + 0.9f * f + 3.3f * f * f), x1 = cos(a) * R, y1 = sin(a) * R; m.point(bx + x1, Math.max(0.12f, by + dy / l * r + y1 * dz / l), bz + dz / l * r - y1 * dy / l, 0.05f + 0.13f * f, alpha(k % 3 == 1 ? 0xFFBFE4FF : WHITE, sin(PI * q) * (1 - end) * clear)); } m.ribbon(SOFT, true, 0, 0.5f); }
        }
        for (int k = 0, n = m.some(12, 9); k < n; k++) {                                                 // the feathers, edge first
            float u = (t - 12.6f - k * 0.62f) / 7.5f; if (u <= 0 || u >= 1) continue; float a = (rnd(k, 1) - 0.5f) * 0.85f, h = 0.7f + 1.7f * rnd(k, 2), r = 11.6f * u, X = bx + sin(a) * r, Y = mix(by, h, smooth(u * 2.4f)), Z = bz + cos(a) * r, g = smooth((u - 0.88f) / 0.12f);
            for (int i = 0; i < 3; i++) { float q = i / 2f; way(i, X - sin(a) * 2.1f * (1 - q), Y + 0.25f * (by - h) * (1 - q) * (1 - smooth(u * 2.4f)), Z - cos(a) * 2.1f * (1 - q), 0.13f * q + 0.02f, alpha(CREAM, q * (1 - g))); } under(m, 3, 1.2f, BRONZE, 0.8f);
            aim(sin(a), -0.10f, cos(a), k * 1.3f + t * 0.35f); put(m, PiercerAModels.RAZOR, X, Y, Z, 1.55f * smooth(u * 9), 0, 0, g);
        }
        for (int k = 0, n = m.some(8, 6); k < n; k++) { float a = (rnd(k, 5) - 0.5f) * 0.85f, r = 2 + 9.5f * rnd(k, 6), w = t - 12 - r * 0.32f; grass(m, sin(a) * r, cos(a) * r, sin(a), cos(a), 0.85f + 0.15f * sin(t * 1.4f + k), 0.6f + 0.4f * rnd(k, 7), k, smooth(w / 1.5f) * (1 - smooth((t - 29) / 9))); }
        for (int k = 0; k < 4; k++) { float q = frac((t - 13) * 0.06f + k / 4f), a = (k - 1.5f) * 0.13f, r = 3 + 8 * q; puff(m, k, q, sin(a) * r, 0.3f + 0.4f * q, cos(a) * r, 0.9f, DUST, 0.7f * smooth((t - 13) / 2) * (1 - smooth((t - 27) / 5))); }
    }

    // ------------------------------------------------------------------ Jesses of Light
    /** A band of leather through {@link #way} (half width WH): broad side, back and both edges. */
    private static void strap(MagicMesh m, int n, float thick, float hot, float on) {
        if (on <= 0.02f) return;
        for (int side = 0; side < 4; side++) {
            for (int i = 0; i < n; i++) {
                int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = WX[b] - WX[a], dy = WY[b] - WY[a], dz = WZ[b] - WZ[a], l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l; float nx = -dz, nz = dx, k = Math.max(1e-4f, len(nx, 0, nz)); nx /= k; nz /= k; float vx = -nz * dy, vy = nz * dx - nx * dz, vz = nx * dy;      // n = level, across the band; v = along its width
                float p = side == 0 || side == 3 ? 1 : -1, q = side < 2 ? 1 : -1, p2 = side < 2 ? -p : p, q2 = side < 2 ? q : -q; if (side == 1) { p = 1; q = -1; p2 = -1; q2 = -1; } if (side == 2) { p = 1; q = 1; p2 = 1; q2 = -1; } if (side == 3) { p = -1; q = 1; p2 = -1; q2 = -1; }
                float v = (i & 1) == 0 ? 0.38f : 0.615f, u0 = side < 2 ? 0.909f : 0.92f, u1 = side < 2 ? 0.965f : 0.93f; int c = alpha(blend(side == 0 ? 0xFFFFFFFF : side == 1 ? 0xFFE8DCD8 : 0xFF9A7A74, CREAM, hot), on);
                m.node(WX[i] + vx * WH[i] * p + nx * thick * q, WY[i] + vy * WH[i] * p, WZ[i] + vz * WH[i] * p + nz * thick * q, u0, v, c); m.node(WX[i] + vx * WH[i] * p2 + nx * thick * q2, WY[i] + vy * WH[i] * p2, WZ[i] + vz * WH[i] * p2 + nz * thick * q2, u1, v, c);
            }
            m.net(KIT, false, 2);
        }
    }
    /** The falconer's gauntlet, its wrist at x y z, knuckles along {@code up}: {@code curl} closes the fingers. */
    private static void glove(MagicMesh m, float x, float y, float z, float s, float curl, float hot, float gone) {
        keep(0); put(m, PiercerAModels.GLOVE, x, y, z, s, hot, CREAM, gone);
        for (int i = 0; i < 5; i++) {
            back(0); float c = curl * (i == 4 ? 0.8f : 1), px, py, pz, q = i == 4 ? 1.05f : i == 0 || i == 3 ? 0.95f : 1.08f; if (i == 4) { at(x, y, z, 0.33f * s, 0.10f * s, -0.04f * s); rollOn(-0.75f + 0.35f * curl); } else { at(x, y, z, (-0.255f + 0.17f * i) * s, 0.54f * s, 0.01f * s); rollOn((1.5f - i) * 0.10f * (1 - curl)); }
            px = V[0]; py = V[1]; pz = V[2]; nodOn(-c * 1.35f); put(m, PiercerAModels.FINGER, px, py, pz, s * q, hot, CREAM, gone); px += ux * 0.36f * s * q; py += uy * 0.36f * s * q; pz += uz * 0.36f * s * q; nodOn(-c * 1.45f - 0.08f); put(m, PiercerAModels.FINGERTIP, px, py, pz, s * q, hot, CREAM, gone);
        }
        back(0);
    }
    /** A falconer's gauntlet over them throws two leather straps with bells; they go once round the foe's arms, the buckle shuts, and it is hauled in. */
    private static void jesses(MagicMesh m, float t) {
        if (t >= 52) return;
        float ey = m.eye(1), ez = m.eye(2); m.hold(8); float D = Math.max(3, 8 + ez - m.eye(2)), rise = ey - m.eye(1); m.hold(0);                                  // true to scale from the glove to the real foe
        float in = ease((t - 0.5f) / 5), gone = smooth((t - 42) / 9), thro = smooth((t - 8) / 4), haul = smooth((t - 20) / 11), fly = clamp((t - 9.5f) / 6), tight = smooth((t - 16) / 3), s = 1.35f * (0.4f + 0.6f * in);
        float p = mix(1.35f, 0.05f, thro) - 0.35f * span(t, 3, 7, 8, 10) * -1 - 0.10f * haul, gx = 0.05f, gy = 3.45f + 1.0f * (1 - thro) - 0.15f * haul, gz = 0.2f + 0.75f * thro - 1.35f * haul;
        float fd = mix(D, 3.1f, haul), fy0 = rise * (1 - haul), curl = mix(0.75f, 0.12f, span(t, 7, 9.5f, 12.5f, 16.5f)); aim(0, sin(p), cos(p), PI); at(gx, gy, gz, 0, 0.75f * s, -0.20f * s); float hx = V[0], hy = V[1], hz = V[2]; glove(m, gx, gy, gz, s, curl, 0.45f * (1 - in), Math.max(1 - in, gone));
        m.halo(gx, gy, gz, 1.0f, 2.2f, alpha(GOLD, 0.55f * in * (1 - gone)));
        float f = ease(fly), on = clamp((t - 7) / 2) * (1 - gone), kick = span(t, 15.5f, 17, 17.2f, 21);
        for (int e = -1; e <= 1 && on > 0; e += 2) {
            float x1 = e * 0.44f, y1 = fy0 + 1.30f, l = 0; int n = 14; for (int i = 0; i < n; i++) {
                float q = i / (n - 1f), loose = (1 - tight) * (0.3f + 0.7f * fly), X = mix(hx, x1, q), Y = mix(hy, y1, q), Z = mix(hz, fd - 0.10f, q);
                if (fly < 1) { float r = q * f; X = mix(hx, x1, r) + e * 1.1f * sin(PI * r); Y = mix(hy, y1, r) + 1.2f * sin(PI * r) * (1 - 0.4f * f) - 1.5f * (1 - f) * q; Z = mix(hz, fd + 0.3f, r); }
                float b = 4 * q * (1 - q); way(i, X + e * 0.35f * b * loose + 0.12f * b * loose * sin(q * 9 - t * 0.9f + e), Y - 0.55f * b * loose + 0.22f * b * loose * sin(q * 7 - t * 0.8f) + 0.03f * kick * sin(q * 20 + t * 5), Z, 0.12f, WHITE);
            }
            float bx = WX[8], by = WY[8], bz = WZ[8]; strap(m, n, 0.035f, 0.5f * kick, on); aim(0.35f * sin(t * 0.9f + e), 1, 0.3f * sin(t * 0.7f), 0); put(m, PiercerAModels.BELL, bx, by - 0.27f, bz, 1.25f, 0.3f * kick, CREAM, gone);
        }
        float wrap = smooth((t - 14.8f) / 3.4f); if (wrap > 0.02f) {                                       // once round the arms, twice laid
            for (int k = 0; k < 2; k++) { int n = 13; for (int i = 0; i < n; i++) { float a = -PI / 2 + (k == 0 ? 1 : -1) * TAU * wrap * i / (n - 1f), r = 0.60f - 0.06f * tight; way(i, cos(a) * r, fy0 + 1.36f - 0.34f * k + 0.05f * sin(a * 2 + k), fd + sin(a) * r * 0.72f, 0.125f, WHITE); } strap(m, n, 0.04f, 0.5f * kick, on); }
            float shut = ease((t - 16.5f) / 2), sw = 0.5f * sin((t - 17) * 0.9f) * (float) Math.exp(-Math.max(0, t - 17) * 0.05f); turn(PI, 0, 0); put(m, PiercerAModels.BUCKLE, 0, fy0 + 1.19f, fd - 0.48f - 0.8f * (1 - shut), 1.35f * wrap, 0.6f * kick, CREAM, gone);
            for (int e = -1; e <= 1; e += 2) { aim(sw + 0.15f * e, -1, 0.25f * sw, 0); ux = -ux; uy = -uy; uz = -uz; sx = -sx; sy = -sy; sz = -sz; put(m, PiercerAModels.BELL, e * 0.30f - sw * 0.25f, fy0 + 0.72f, fd - 0.55f, 1.35f * wrap, 0.3f * kick, CREAM, gone); }
            m.sprite(SPARK, true, 0, fy0 + 1.2f, fd - 0.65f, 1.4f * kick, 0.4f, alpha(SUN, kick)); sparks(m, 10, 4, 0, fy0 + 1.2f, fd - 0.4f, 1.6f, (t - 16) / 10);
        }
        if (haul > 0 && haul < 1) for (int k = 0; k < 6; k++) { float q = frac(k / 6f + t * 0.09f); puff(m, k, q, (k % 2 == 0 ? 0.35f : -0.35f) * (1 + q), 0.25f + 0.3f * q, fd + 0.4f + 2.2f * q, 0.65f, DUST, 0.85f * sin(PI * haul)); }
        if (haul > 0) for (int e = -1; e <= 1; e += 2) furrow(m, e * 0.22f, Math.min(D, 14), e * 0.22f, fd, 0.20f, 1 - smooth((t - 34) / 9), 3 + e);
    }

    // ------------------------------------------------------------------ Circling Hunt
    private static void hawk(int i, float t) {
        float u = clamp((t - 3) / 23), late = Math.max(0, t - 26), a = i * TAU / 3 + 0.6f + TAU * 1.15f * (0.25f * u + 0.75f * smooth(u)) + 0.075f * late, r = mix(0.9f, 5.6f + 0.5f * (i % 2), ease((t - 3) / 8)) + 0.10f * late; V[0] = sin(a) * r; V[2] = cos(a) * r; V[1] = mix(2.6f, 1.35f + 1.0f * i, smooth((t - 3) / 7)) + 0.25f * sin(t * 0.3f + i * 2) + 0.030f * late * late;
    }
    /** Three hooded falcons of white-gold light start from the raised arm and race once round, banked hard with claws out; each tears a long curved cut into the air; then they climb away. */
    private static void hunt(MagicMesh m, float t) {
        if (t >= 50) return;
        float in = smooth((t - 1.5f) / 4), out = smooth((t - 38) / 11);
        for (int i = 0; i < 3; i++) {
            float cut = smooth((t - 8) / 4) * (1 - smooth((t - 27) / 7)); if (cut > 0.02f) for (int k = 0; k < 3; k++) {      // the tear: three claws side by side
                int n = 13; for (int j = 0; j < n; j++) { float q = j / (n - 1f), e = (k - 1) * 0.27f * (0.4f + 0.6f * q); hawk(i, Math.max(7, t - 0.4f - 2.5f * (1 - q))); float back = 1 - q, l = 1 + e / 5.6f - 0.30f * back * back; way(j, V[0] * l, V[1] - 0.60f + e + (i == 1 ? -1.1f : 1.3f) * back * back, V[2] * l, (k == 1 ? 0.17f : 0.12f) * (0.35f + 0.65f * sin(PI * Math.min(1, q * 1.15f))), alpha(k == 1 ? SUN : GOLD, cut)); }
                if (k == 0) under(m, n, 4.2f, BRONZE, 0.9f); band(m, GLEAM, true, n, 0, 0.90f);
            }
            hawk(i, t); float x = V[0], y = V[1], z = V[2]; hawk(i, t + 0.3f); float dx = V[0] - x, dy = V[1] - y, dz = V[2] - z, race = smooth((t - 7) / 4) * (1 - smooth((t - 24) / 6)), strike = span(t, 14, 17, 19, 23), flap = mix(0.55f * sin(t * 1.25f + i * 2.1f) + 0.15f, 0.22f + 0.10f * sin(t * 1.6f + i), race), s = 1.85f * (0.3f + 0.7f * in) * (1 - 0.35f * out);
            turn((float) Math.atan2(dx, dz), (float) Math.atan2(dy, len(dx, 0, dz)) * 0.8f + 0.16f * strike, -0.95f * race); keep(0); float off = Math.max(1 - in, out); put(m, PiercerAModels.FALCON, x, y, z, s, 0.10f + 0.4f * off, CREAM, off);
            for (int e = 1; e >= -1; e -= 2) { back(0); at(x, y, z, e * 0.18f * s, 0.07f * s, 0.14f * s); rollOn(e * flap); yawOn(-e * 0.35f * race); put(m, e > 0 ? PiercerAModels.FALCONWINGL : PiercerAModels.FALCONWINGR, V[0], V[1], V[2], s, 0.10f + 0.4f * off, CREAM, off); }
            m.halo(x, y, z, 0.8f, 1.9f, alpha(SUN, 0.45f * (1 - off)));
        }
        float w = t - 17.5f; if (w > 0) {
            for (int k = 0; k < 9; k++) { float a = k * TAU / 9; puff(m, k, (w - 0.3f * (k % 3)) / 13, sin(a) * (5.6f + 0.12f * w), 0.3f, cos(a) * (5.6f + 0.12f * w), 0.95f, DUST, 0.75f); } for (int k = 0; k < 9; k++) { float a = k * 2.4f; falling(m, PiercerAModels.LIGHTF, k, (w - 0.8f * k) / 20, sin(a) * 4.8f, 2.8f, cos(a) * 4.8f, 1.1f, 0.15f); }
            for (int k = 0, n = m.some(16, 8); k < n; k++) { float a = k * TAU / n, r = 5.2f + 0.7f * rnd(k, 2); grass(m, sin(a) * r, cos(a) * r, cos(a), -sin(a), ease(w / 4), 0.6f + 0.3f * rnd(k, 3), k, 1 - smooth((w - 8) / 9)); }
        }
    }

    // ------------------------------------------------------------------ Pinned Shadow
    /** The three shadows, side by side as one sun throws them, so no two cross: where their feet are (from the middle), which way they fall, how large they are. */
    private static final float[] SHADOWS = {0.1f, -0.7f, 0.5f, 1.95f, 3.7f, -3.0f, 0.5f, 1.75f, -3.6f, 0.9f, 0.5f, 1.8f};
    /** Hand, hand, foot, foot. */
    private static final float[] PINS = {-1.04f, 1.47f, 1.04f, 1.47f, 0.42f, 0.02f, -0.42f, 0.02f};
    /** The shadow of a man as a dark body: it lies on the ground from its feet on, and between the nails it rears up by {@code rears}. */
    private static void shade(MagicMesh m, float x, float z, float yaw, float s, float grow, float rears, float twist, float on) {
        Props.Model d = PiercerAModels.SHADE; float dx = sin(yaw), dz = cos(yaw), ax = dz, az = -dx;
        for (int i = 0; i < d.faces; i++) {
            for (int k = 0; k < 4; k++) {
                int p = i * 12 + k * 3; float a = d.at[p], b = d.at[p + 1], c = d.at[p + 2], arm = clamp(1 - Math.abs(a) / 1.02f), h = rears * (float) Math.pow(arm, 0.8) * smooth((b - 0.25f) / 1.15f) * (0.75f + 0.35f * smooth((b - 1.2f) / 0.7f)), lean = twist * h; b = b * grow * 1.22f - 0.30f * h;
                WX[k] = x + (ax * (a + lean) + dx * b) * s; WZ[k] = z + (az * (a + lean) + dz * b) * s; WY[k] = 0.03f + (c * (0.35f + 0.65f * grow) + h) * s; float l = 0.95f + 0.9f * h + 0.5f * c; WC[k] = (int) (255 * on) << 24 | Math.min(255, (int) (190 * l)) << 16 | Math.min(255, (int) (196 * l)) << 8 | Math.min(255, (int) (235 * l));
            }
            for (int j = 0; j < 4; j++) { int k = j == 2 ? 3 : j == 3 ? 2 : j; m.node(WX[k], WY[k], WZ[k], d.uv[i * 8 + k * 2], d.uv[i * 8 + k * 2 + 1], WC[k]); }
            m.net(KIT, false, 2);
        }
    }
    /** The shadows of the foes stretch out long and black, black iron arrows drop from the sky and nail them down at hands and foot, and the shadows rear up against the nails. */
    private static void pinned(MagicMesh m, float t) {
        if (t >= 58) return;
        m.hold(8); float out = smooth((t - 48) / 9), all = smooth((t - 1) / 8) * (1 - out);
        float u = t - 9; if (u > 0 && u < 4) { m.hold(-1); aim(0, 0.82f, 0.57f, 0); float r = 1 + 6.5f * u; put(m, PiercerAModels2.NAIL, 0.43f, 1.8f + 0.82f * r, 0.3f + 0.57f * r, 0.45f, 0.2f, CREAM, smooth(u - 3)); m.hold(8); }
        m.sign(SOFT, false, 0, 0.03f, 8, 0, 1, 0, 6.6f, 0.4f, alpha(0xFF10182A, 0.55f * all));
        for (int i = 0; i < 3; i++) {
            float x = SHADOWS[i * 4], z = 8 + SHADOWS[i * 4 + 1], yaw = SHADOWS[i * 4 + 2], s = SHADOWS[i * 4 + 3], grow = ease((t - 1.5f - i * 0.7f) / 9) * (1 - 0.85f * out); if (grow <= 0.02f || out >= 1) continue;
            float fight = span(t, 18.5f + i, 23 + i, 42, 49), rears = fight * (0.62f + 0.16f * sin(t * 0.55f + i * 1.9f) + 0.07f * sin(t * 1.7f + i)), tw = 0.35f * sin(t * 0.42f + i * 2.3f); shade(m, x, z, yaw, s, grow, rears, tw, 1);
            float dx = sin(yaw), dz = cos(yaw);
            for (int k = 0; k < 4; k++) {
                float land = 13.6f + i * 1.4f + k * 0.5f, f = clamp((t - land + 4) / 4), w = t - land, a = PINS[k * 2], b = PINS[k * 2 + 1] * 1.22f, X = x + (dz * a + dx * b) * s, Z = z + (-dx * a + dz * b) * s, lean = 0.10f + 0.12f * rnd(i, k), la = i * 2 + k * 2.1f; if (f <= 0) continue;
                float shake = w > 0 ? 0.16f * (float) Math.exp(-w * 0.35f) * sin(w * 2.6f) + 0.035f * fight * sin(t * 1.9f + i + k) : 0, off = smooth((t - 47 - i * 0.5f) / 8); aim(cos(la) * lean + shake, 1, sin(la) * lean - 0.3f * (1 - f), i + k); float y = 15 * (1 - f) + (w > 0 ? -0.42f : 0); put(m, PiercerAModels2.NAIL, X - ux * 0.15f, y, Z - uz * 0.15f, 1.12f, 0.22f, WHITE, off);
                if (w < 0 && f > 0.05f) { for (int j = 0; j < 4; j++) way(j, X, y + 2.4f + 1.7f * j, Z, 0.15f, alpha(CREAM, 0.8f * (1 - j / 3f))); under(m, 4, 2.0f, INK, 0.8f); band(m, GLEAM, true, 4, 0.3f, 1); }
                else if (w < 10) { if (k == 0) thrown(m, PiercerAModels.CLOD, 2, i * 5 + k, X, 0.05f, Z, 0.8f, 0.9f, 0.8f, w / 8); if (k == 0 && i % 2 == 0) puff(m, i, w / 10, X, 0.2f, Z, 0.75f, DUST, 0.7f); m.sprite(SPARK, true, X, 0.35f, Z, 0.8f * (1 - clamp(w / 4)), k, alpha(CREAM, 1 - clamp(w / 4))); }
            }
            for (int k = 0; k < 2; k++) { float q = frac(t * 0.05f + k * 0.5f + i * 0.23f), b = 0.6f + 0.9f * k; m.sprite(SMOKE, false, x + dx * b * s + 0.3f * sin(k * 3 + i), 0.25f + 0.9f * q + rears, z + dz * b * s, 0.45f + 0.5f * q, q * 2 + k, alpha(INK, 0.7f * sin(PI * q) * all)); }
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Preening Calm
    private static final float[] FRIENDS = {2.6f, 0, 1.6f, 1.4f, 0, -1.5f, -2.4f, 0, 2.2f};
    /** A great white eagle settles beside them, lays one wing over the group and preens it; down drifts from the wing, and each flake lights a warm place on a friend. */
    private static void calm(MagicMesh m, float t) {
        if (t >= 62) return;
        float in = smooth(t / 7), out = smooth((t - 52) / 9.5f), gone = Math.max(1 - in, out), S = 1.62f, ex = -2.55f, ey = 1.6f * (1 - ease(t / 9)) + 1.2f * out * out, ez = -1.35f, yaw = 0.30f, hot = 0.28f + 0.5f * gone, breath = 1 + 0.012f * sin(t * 0.22f);
        turn(yaw, 0, 0); keep(1); put(m, PiercerAModels.EAGLE, ex, ey, ez, S * breath, hot, WHITE, gone); at(ex, ey, ez, 0, 2.44f * S, 0.12f * S); float hx = V[0], hy = V[1], hz = V[2];
        float look = 0.45f * sin(t * 0.12f) * (1 - smooth((t - 18) / 5)), preen = span(t, 21, 27, 43, 49), nib = preen * 0.10f * sin(t * 1.5f); yawOn(-(look + 1.18f * preen)); float dip = -0.10f - 0.50f * preen + nib + 0.25f * span(t, 48, 52, 56, 61); nodOn(-dip); put(m, PiercerAModels.EAGLEHEAD, hx, hy, hz, S * 1.02f, hot, WHITE, gone);
        // the wing: lifted, spread, laid over them like a roof
        float open = smooth((t - 7) / 9) * (1 - smooth((t - 48) / 9)), high = 0.55f * span(t, 7, 12, 13, 19), w1 = mix(-1.25f, 0.10f, open) + high + 0.03f * sin(t * 0.2f), w2 = mix(-0.25f, -0.24f, open) - 0.35f * high + 0.03f * sin(t * 0.2f + 1); back(1); at(ex, ey, ez, 0.60f * S, 1.90f * S, 0.12f * S); float wx = V[0], wy = V[1], wz = V[2];
        rollOn(w1); yawOn(mix(-1.0f, 0.10f, open)); nodOn(-0.62f * open); put(m, PiercerAModels.ROOF, wx, wy, wz, S * 0.98f, hot, WHITE, gone); at(wx, wy, wz, 1.50f * S * 0.98f, 0, 0.12f * S); rollOn(w2); yawOn(mix(-1.5f, 0.06f, open)); put(m, PiercerAModels.ROOFHAND, V[0], V[1], V[2], S * 0.98f, hot, WHITE, gone);
        m.halo(ex, 2.6f, ez, 2.2f, 4.2f, alpha(SUN, 0.42f * (1 - gone)));
        float warm = smooth((t - 17) / 6) * (1 - smooth((t - 50) / 10)); m.sign(SOFT, true, 0.4f, 0.05f, 0.3f, 0, 1, 0, 5.6f, 0, alpha(0xFFE0A848, 0.55f * warm));
        int n = m.places > 0 ? Math.min(4, m.places) : m.places == 0 ? 0 : 3;
        for (int i = 0; i <= n; i++) {                                                                     // the caster and up to four friends
            int j = (i - 1) * 3; float x = i == 0 ? 0 : m.places > 0 ? m.place[j] : FRIENDS[j], y = i == 0 ? 0 : m.places > 0 ? m.place[j + 1] : 0, z = i == 0 ? 0 : m.places > 0 ? m.place[j + 2] : FRIENDS[j + 2], land = 20 + i * 2.2f, f = (t - land + 11) / 11, w = t - land;
            if (f > 0 && f < 1) { float g = sin(f * 7 + i * 2) * 0.35f * (1 - f); turn(t * 0.08f + i, 0.3f * sin(t * 0.25f + i), 0.4f * sin(t * 0.2f + i * 2)); put(m, PiercerAModels.FLAKE, x + g, y + mix(4.3f, 1.35f, f), z + g * 0.6f, 1.9f * smooth(f * 5), 0.4f, WHITE, 0); m.halo(x + g, y + mix(4.3f, 1.35f, f), z + g * 0.6f, 0.2f, 0.7f, alpha(SUN, 0.5f)); }
            if (w > 0 && w < 30) { float on = smooth(w / 2) * (1 - smooth((w - 14) / 14)); m.sprite(SOFT, true, x, y + 1.25f, z, 0.9f + 0.35f * ease(w / 6), 0, alpha(GOLD, 0.75f * on)); m.sprite(SOFT, true, x, y + 1.25f, z, 0.42f, 0, alpha(CREAM, 0.8f * on)); m.sign(SOFT, true, x, y + 0.06f, z, 0, 1, 0, 1.5f, 0, alpha(GOLD, 0.8f * on));
                for (int k = 0; k < 4; k++) { float q = frac(w * 0.045f + k / 4f), a = k * 1.57f + i + q; m.streak(LICK, true, x + cos(a) * 0.55f, y + 0.2f + 1.7f * q, z + sin(a) * 0.55f, 0, 0.40f, 0, 0.13f, alpha(GOLD, 0), alpha(CREAM, on * sin(PI * q))); } }
        }
        for (int w = 0; w < 2; w++) {                                                                      // the quiet breath: it goes out over the whole seven blocks, and warm light rises where it was
            float f = (t - 20 - 13 * w) / 16; if (f <= 0 || f >= 1) continue; float r = 0.6f + 6.4f * ease(f), on = smooth(f * 6) * (1 - f);
            for (int p = 0; p < 3; p++) { for (int i = 0; i <= 36; i++) { float a = TAU * i / 36, q = r - 0.35f * p; m.point(cos(a) * q, 0.08f + 0.10f * (2 - p) * sin(PI * f), sin(a) * q, p == 0 ? 0.10f : p == 1 ? 0.45f : 0.80f, alpha(p == 0 ? CREAM : p == 1 ? GOLD : SUN, on * (p == 0 ? 1 : p == 1 ? 0.6f : 0.30f))); } m.blade(SOFT, true, 0, 0.5f, 0, 1, 0); }
            for (int i = 0, c = m.some(18, 9); i < c; i++) { float a = i * 2.39996f + w, q = r * (0.55f + 0.42f * rnd(i, 91)), up = 0.2f + 1.5f * f * rnd(i, 92); m.streak(LICK, true, cos(a) * q, up, sin(a) * q, 0.1f * cos(a), 0.55f, 0.1f * sin(a), 0.12f, alpha(GOLD, 0), alpha(CREAM, 0.9f * on)); }
        }
        for (int k = 0, c = m.some(13, 7); k < c; k++) { float f = (t - 16 - k * 1.7f) / 19, a = k * 2.4f, r = 0.6f + 2.6f * rnd(k, 1); if (f <= 0 || f >= 1) continue; float g = 0.4f * sin(f * 8 + k); turn(a + f * 2, g, g * 1.4f); put(m, PiercerAModels.FLAKE, 0.7f + cos(a) * r + g, Math.max(0.1f, 3.6f * (1 - f)), sin(a) * r * 0.8f - 0.2f + g * 0.5f, 0.95f * smooth(f * 6) * smooth((1 - f) * 7), 0.45f, WHITE, 0); }
    }
}
