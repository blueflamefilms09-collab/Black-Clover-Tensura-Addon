package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.FenrirAModels.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.FenrirAModels2.*;

/**
 * Nine of Fenrir's attacks: the five of Chain-Breaker's Rage and four more. Links of Gleipnir, the wolf's heads and paws, ice, crag and ghost wolves are solid ({@link FenrirAModels}, from Blender); breath, lightning and northern light are drawn.
 * The poses are in docs/owner/art/follower_rework/fenrir/effects; the moments here follow them. Render thread only, nothing is allocated while drawing.
 */
final class FenrirAMoves {
    private FenrirAMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("gleipnir_snap", "gleipnir_lightning_maw", "gleipnir_glacial_claw", "gleipnir_aurora_howl", "gleipnir_fang_storm", "gleipnir_chain_lash", "gleipnir_rending_pounce", "gleipnir_frost_howl", "gleipnir_storm_fang");
    private static final int WHITE = 0xFFFFFFFF, CREAM = 0xFFFFF4D0, GOLD = 0xFFFFC44A, AMBER = 0xFFFF9A2C, BRONZE = 0xFF6E3F10, BLUE = 0xFF58B8FF, SKY = 0xFFB8E4FF, DEEP = 0xFF163C8C, INK = 0xFF0C1838, CLOUDY = 0xFF46508C, DUST = 0xFFA89888, EARTH = 0xFF6A4E38, FROST = 0xFFE2F2FF, GREEN = 0xFF4CF0A8, TEAL = 0xFF1C8C94, VIOLET = 0xFF8A5CF0, BLOOD = 0xFFC01428, WINE = 0xFF3A0612;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "gleipnir_snap" -> snap(m, t);
            case "gleipnir_lightning_maw" -> maw(m, t);
            case "gleipnir_glacial_claw" -> glacial(m, t);
            case "gleipnir_aurora_howl" -> aurora(m, t);
            case "gleipnir_fang_storm" -> storm(m, t);
            case "gleipnir_chain_lash" -> lash(m, t);
            case "gleipnir_rending_pounce" -> pounce(m, t);
            case "gleipnir_frost_howl" -> frost(m, t);
            case "gleipnir_storm_fang" -> fang(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small parts all of them use
    /** The way a thing is turned: side, up and front, set by {@link #turn}, {@link #hang} and {@link #reach}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float x = a, z = -b, vx = fy * z, vy = fz * x - fx * z, vz = -fy * x, p = cos(roll), q = sin(roll);
        sx = x * p + vx * q; sy = vy * q; sz = z * p + vz * q; ux = vx * p - x * q; uy = vy * p; uz = vz * p - z * q;
    }
    /** Its own y axis along d, its x axis as near to a as it can, turned round d by roll. */
    private static void hang(float dx, float dy, float dz, float ax, float ay, float az, float roll) {
        float l = 1 / Math.max(1e-4f, len(dx, dy, dz)); ux = dx * l; uy = dy * l; uz = dz * l;
        float k = ax * ux + ay * uy + az * uz, x = ax - ux * k, y = ay - uy * k, z = az - uz * k; l = len(x, y, z);
        if (l < 0.02f) { x = uy; y = uz; z = ux; k = x * ux + y * uy + z * uz; x -= ux * k; y -= uy * k; z -= uz * k; l = Math.max(1e-4f, len(x, y, z)); }
        x /= l; y /= l; z /= l; float vx = y * uz - z * uy, vy = z * ux - x * uz, vz = x * uy - y * ux, p = cos(roll), q = sin(roll);
        sx = x * p + vx * q; sy = y * p + vy * q; sz = z * p + vz * q; fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux;
    }
    /** Its front along d, its back as near to a as it can. */
    private static void reach(float dx, float dy, float dz, float ax, float ay, float az) {
        hang(dx, dy, dz, ax, ay, az, 0); float x = ux, y = uy, z = uz, a = sx, b = sy, c = sz;      // now a is up, x is front
        fx = x; fy = y; fz = z; ux = a; uy = b; uz = c; sx = uy * fz - uz * fy; sy = uz * fx - ux * fz; sz = ux * fy - uy * fx;
    }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float hot, int light, float gone) {
        if (scale > 0.02f) Props.thing(m, KIT_FENRIRA, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, -99, 99, 0.9f, hot, light, gone <= 0 ? 0 : 0.45f + 0.55f * clamp(gone));
    }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float a, float b, float c, float scale, float hot, int light, float gone) {
        put(m, d, x + (sx * a + ux * b + fx * c) * scale, y + (sy * a + uy * b + fy * c) * scale, z + (sz * a + uz * b + fz * c) * scale, scale, hot, light, gone);
    }
    /** A head and the jaw that hangs from it, the mouth open by an angle. */
    private static void beast(MagicMesh m, Props.Model head, Props.Model jaw, float x, float y, float z, float yaw, float pitch, float roll, float scale, float open, float hot, int light, float gone) {
        turn(yaw, pitch, roll); put(m, head, x, y, z, scale, hot, light, gone);
        float jx = x + (ux * -0.22f + fx * 0.22f) * scale, jy = y + (uy * -0.22f + fy * 0.22f) * scale, jz = z + (uz * -0.22f + fz * 0.22f) * scale;
        turn(yaw, pitch - open, roll); put(m, jaw, jx, jy, jz, scale, hot, light, gone); turn(yaw, pitch, roll);
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }

    /** Where a fist is and where its arm points: the poses' tables, written by fenrir/effects/fenrira.py. */
    private static float hx, hy, hz, ax, ay, az;
    private static void fist(float[] f, float t) {
        int n = f.length / 6; float k = Math.max(0, Math.min(n - 1.001f, t)); int i = (int) k; k -= i; i *= 6;
        hx = mix(f[i], f[i + 6], k); hy = mix(f[i + 1], f[i + 7], k); hz = mix(f[i + 2], f[i + 8], k); ax = mix(f[i + 3], f[i + 9], k); ay = mix(f[i + 4], f[i + 10], k); az = mix(f[i + 5], f[i + 11], k);
    }

    /** A puff: soft, see-through, slowly turning; every second one has a haze round it, so that many melt into one. */
    private static void puff(MagicMesh m, int k, float t, float x, float y, float z, float half, int argb, float on) {
        if (on <= 0.02f) return;
        y = Math.max(y, half * 0.8f); on = Math.min(1, on * 1.3f);
        if (k % 2 == 0) m.sprite(SOFT, false, x, y, z, half * 1.6f, 0, alpha(blend(argb, INK, 0.15f), 0.45f * on));
        m.sprite(SMOKE, false, x, y, z, half * 1.25f, k * 1.9f + t * (k % 2 == 0 ? 0.03f : -0.025f), alpha(argb, on));
    }
    /** Dust that rolls out low over the ground from a place; e 0..1. */
    private static void roll(MagicMesh m, float t, int salt, float x, float z, float from, float far, float high, int many, float e, int argb, float on) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float a = TAU * i / n + rnd(i, salt), q = from + (far - from) * ease(e) * (0.6f + 0.5f * rnd(i, salt + 1)); puff(m, i, t, x + cos(a) * q, 0.1f + high * e * rnd(i, salt + 2), z + sin(a) * q, 0.18f + (0.35f + 0.3f * rnd(i, salt + 3)) * high * (0.4f + e), blend(argb, EARTH, 0.25f * rnd(i, salt + 4)), on * 0.7f * (1 - e) * clamp(e * 9)); }
    }
    /** Solid pieces thrown up from a place; they turn over and fall. */
    private static void debris(MagicMesh m, Props.Model d, int salt, float x, float y, float z, float wide, float far, float up, float size, int many, float e) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < many; i++) {
            float a = i * 2.4f + salt, q = 0.35f + 0.65f * rnd(i, salt), r = wide * rnd(i, salt + 5) + far * q * e, h = y * (1 - e * e) + up * (0.5f + 0.5f * rnd(i, salt + 1)) * 4 * e * (1 - e), s = size * (0.6f + 0.6f * rnd(i, salt + 2)) * clamp((1 - e) * 4);
            turn(a + e * 5, e * 7 * (rnd(i, salt + 3) - 0.3f), i); put(m, d, x + cos(a) * r, Math.max(0.05f, h), z + sin(a) * r, s, 0, 0, 0);
        }
    }
    /** Sparks that fly off a point and fall. */
    private static void sparks(MagicMesh m, int n, int salt, float x, float y, float z, float far, float up, float e, int warm, int head) {
        if (e <= 0 || e >= 1) return;
        float left = 1 - e;
        for (int i = 0; i < n; i++) {
            float a = i * 2.4f + salt, q = 0.35f + 0.65f * rnd(i, salt), d = far * q * ease(e), h = up * (0.4f + 0.6f * rnd(i, salt + 1)), c = cos(a), s = sin(a), dv = h * (1 - 2 * e) * 0.5f;
            m.streak(SPARK, true, x + c * d, Math.max(0.05f, y + h * 4 * e * (1 - e)), z + s * d, c * 0.5f * left * q, dv, s * 0.5f * left * q, 0.13f * left + 0.04f, alpha(warm, 0.8f * left), alpha(head, left));
        }
    }
    /** A bolt from one place to another: a dark blue body, light in it and a white-gold core, with side branches that end in the air. Its course changes every {@code beat}. */
    private static void bolt(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, int seed, float amp, float half, float on, int body, int core, int branches) {
        if (on <= 0.02f) return;
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, l = Math.max(0.05f, len(dx, dy, dz)); hang(dx, dy, dz, 0.3f, 1, 0.2f, 0);
        float s0 = sx, s1 = sy, s2 = sz, f0 = fx, f1 = fy, f2 = fz; int n = Math.max(7, Math.min(20, (int) (l * 2.4f)));
        for (int k = 0; k < 3; k++) {
            for (int i = 0; i <= n; i++) {
                float p = i / (float) n, e = amp * Math.min(1, Math.min(p, 1 - p) * 5), a = jag(p, l, seed) * e, b = jag(p, l, seed + 40) * e, w = half * (0.75f + 0.5f * rnd(i, seed + 7)) * (0.45f + 0.55f * Math.min(1, (1 - p) * 4)) * (k == 0 ? 2.1f : k == 1 ? 1.15f : 0.42f);
                m.point(x0 + dx * p + s0 * a + f0 * b, y0 + dy * p + s1 * a + f1 * b, z0 + dz * p + s2 * a + f2 * b, w, k == 0 ? alpha(blend(body, INK, 0.45f), 0.55f * on) : k == 1 ? alpha(body, 0.85f * on) : alpha(core, on));
            }
            m.ribbon(RIBBON, k > 0, 1, 0);
        }
        for (int j = 0; j < branches; j++) {
            float p = 0.12f + 0.74f * (j + rnd(j, seed + 3)) / branches, e = amp * Math.min(1, Math.min(p, 1 - p) * 5), a = jag(p, l, seed) * e, b = jag(p, l, seed + 40) * e, g = TAU * rnd(j, seed + 9), q = (0.5f + 0.7f * rnd(j, seed + 11)) * Math.min(1.7f, l * 0.35f), cg = cos(g), sg = sin(g);
            float bx = x0 + dx * p + s0 * a + f0 * b, by = y0 + dy * p + s1 * a + f1 * b, bz = z0 + dz * p + s2 * a + f2 * b;
            for (int k = 0; k < 2; k++) {
                for (int i = 0; i <= 5; i++) { float r = i / 5f, c = q * r, o = (rnd(i + j * 7, seed + 13) - 0.5f) * 0.5f * q * r, v = q * 0.9f * r * (1 - 0.35f * r); m.point(bx + (s0 * cg + f0 * sg) * v + (s0 * -sg + f0 * cg) * o + dx / l * c, by + (s1 * cg + f1 * sg) * v + (s1 * -sg + f1 * cg) * o + dy / l * c, bz + (s2 * cg + f2 * sg) * v + (s2 * -sg + f2 * cg) * o + dz / l * c, half * (1 - r * 0.85f) * (k == 0 ? 0.95f : 0.30f), alpha(k == 0 ? body : core, (k == 0 ? 0.7f : 1) * on)); }
                m.ribbon(RIBBON, true, 1, 0);
            }
        }
    }
    /** The course of a bolt: a slow bend and fine kinks on it. */
    private static float jag(float p, float l, int seed) { float s = p * l * 0.55f; int i = (int) s; float k = s - i, q = p * l * 1.7f; int j = (int) q; return mix(rnd(i, seed), rnd(i + 1, seed), smooth(k)) * 2 - 1 + 0.55f * (mix(rnd(j, seed + 20), rnd(j + 1, seed + 20), q - j) * 2 - 1); }
    /** A value that slides through moments: rows of tick, 0 = softly or 1 = like a blow, value. */
    private static float key(float t, float[] k) {
        if (t <= k[0]) return k[2];
        for (int i = 3; i < k.length; i += 3) if (t < k[i]) { float f = (t - k[i - 3]) / (k[i] - k[i - 3]); f = k[i + 1] > 0 ? (float) Math.pow(clamp(f), 2.4) : smooth(f); return mix(k[i - 1], k[i + 2], f); }
        return k[k.length - 1];
    }
    private static int grey(float k) { int v = Math.max(0, Math.min(255, (int) (255 * k))); return 0xFF000000 | v << 16 | v << 8 | v; }
    /** A furrow torn into the ground from one place to another: banks of earth with turf on them and the dark cut between; it closes again as {@code on} goes to 0. */
    private static void furrow(MagicMesh m, float x0, float z0, float x1, float z1, float half, float on, int salt) {
        float dx = x1 - x0, dz = z1 - z0, l = (float) Math.sqrt(dx * dx + dz * dz);
        if (l < 0.1f || on <= 0.02f) return;
        float a = dz / l, b = -dx / l; int n = Math.max(2, Math.min(14, Math.round(l / (half * 1.5f))));
        for (int i = 0; i < n; i++) {
            for (int e = 0; e < 2; e++) {
                int k = i + e; float p = k / (float) n, end = Math.min(1, Math.min(p * n, (1 - p) * n) * 0.55f + 0.12f), o = (rnd(k, salt + 2) - 0.5f) * half * 0.55f, x = x0 + dx * p + a * o, z = z0 + dz * p + b * o, h = half * 0.34f * on * end, v = (192 + ((i & 1) == e ? 1 : 63)) / 256f, w = half * on * end * (0.75f + 0.75f * rnd(k, salt)), u = half * on * end * (0.75f + 0.75f * rnd(k, salt + 1));
                m.node(x + a * w, 0.012f, z + b * w, 1 / 256f, v, grey(0.9f)); m.node(x + a * half * 0.42f * on * end, h * (0.3f + 1.3f * rnd(k, salt + 3)) + 0.02f, z + b * half * 0.42f * on * end, 15 / 256f, v, grey(1.15f)); m.node(x, 0.022f, z, 32 / 256f, v, grey(0.35f));
                m.node(x - a * half * 0.42f * on * end, h * (0.3f + 1.3f * rnd(k, salt + 4)) + 0.02f, z - b * half * 0.42f * on * end, 49 / 256f, v, grey(1.15f)); m.node(x - a * u, 0.012f, z - b * u, 63 / 256f, v, grey(0.9f));
            }
            m.net(KIT_FENRIRA, false, 5);
        }
    }

    // ------------------------------------------------------------------ Gleipnir Snap
    private static final float[] SNAP_R = {-0.43f, 0.81f, 0.25f, -0.14f, -0.90f, 0.40f, -0.45f, 0.81f, 0.24f, -0.17f, -0.90f, 0.39f, -0.50f, 0.79f, 0.22f, -0.25f, -0.90f, 0.35f, -0.56f, 0.78f, 0.19f, -0.36f, -0.88f, 0.30f, -0.62f, 0.77f, 0.16f, -0.46f, -0.85f, 0.25f, -0.67f, 0.77f, 0.13f, -0.53f, -0.82f, 0.22f, -0.69f, 0.78f, 0.12f, -0.56f, -0.80f, 0.20f, -0.72f, 0.81f, 0.13f, -0.61f, -0.77f, 0.21f, -0.77f, 0.88f, 0.13f, -0.69f, -0.69f, 0.21f, -0.79f, 0.92f, 0.13f, -0.73f, -0.65f, 0.21f, -0.80f, 0.94f, 0.15f, -0.75f, -0.62f, 0.25f, -0.81f, 0.94f, 0.12f, -0.76f, -0.62f, 0.20f, -0.82f, 0.96f, 0.15f, -0.77f, -0.59f, 0.24f, -0.83f, 0.96f, 0.12f, -0.79f, -0.59f, 0.19f, -0.84f, 0.98f, 0.14f, -0.80f, -0.56f, 0.22f, -0.84f, 0.98f, 0.11f, -0.81f, -0.55f, 0.18f, -0.85f, 1.00f, 0.13f, -0.83f, -0.52f, 0.21f, -0.96f, 1.38f, 0.02f, -1.00f, -0.05f, 0.03f, -0.96f, 1.49f, -0.03f, -1.00f, 0.08f, -0.05f, -0.96f, 1.49f, -0.03f, -0.99f, 0.09f, -0.05f, -0.96f, 1.49f, -0.03f, -1.00f, 0.08f, -0.05f, -0.96f, 1.48f, -0.03f, -1.00f, 0.07f, -0.04f, -0.96f, 1.47f, -0.02f, -1.00f, 0.05f, -0.03f, -0.96f, 1.46f, -0.01f, -1.00f, 0.04f, -0.02f, -0.96f, 1.45f, -0.01f, -1.00f, 0.02f, -0.01f, -0.96f, 1.43f, 0.00f, -1.00f, -0.00f, 0.00f, -0.96f, 1.42f, 0.01f, -1.00f, -0.02f, 0.01f, -0.96f, 1.42f, 0.01f, -1.00f, -0.03f, 0.02f, -0.96f, 1.42f, 0.01f, -1.00f, -0.03f, 0.02f, -0.96f, 1.40f, 0.02f, -1.00f, -0.06f, 0.03f, -0.95f, 1.34f, 0.05f, -0.99f, -0.14f, 0.08f, -0.93f, 1.27f, 0.09f, -0.96f, -0.25f, 0.14f, -0.90f, 1.18f, 0.13f, -0.90f, -0.38f, 0.21f, -0.84f, 1.08f, 0.17f, -0.81f, -0.52f, 0.28f, -0.77f, 1.00f, 0.21f, -0.69f, -0.64f, 0.33f, -0.69f, 0.93f, 0.23f, -0.57f, -0.73f, 0.37f, -0.62f, 0.89f, 0.25f, -0.46f, -0.80f, 0.40f, -0.57f, 0.86f, 0.25f, -0.37f, -0.83f, 0.41f, -0.55f, 0.85f, 0.26f, -0.34f, -0.84f, 0.41f, -0.55f, 0.85f, 0.26f, -0.34f, -0.85f, 0.41f, -0.54f, 0.85f, 0.26f, -0.32f, -0.85f, 0.41f, -0.53f, 0.84f, 0.26f, -0.30f, -0.86f, 0.41f, -0.51f, 0.84f, 0.25f, -0.27f, -0.87f, 0.41f, -0.49f, 0.83f, 0.25f, -0.24f, -0.88f, 0.41f, -0.47f, 0.82f, 0.25f, -0.21f, -0.89f, 0.41f, -0.45f, 0.82f, 0.25f, -0.18f, -0.89f, 0.41f, -0.44f, 0.82f, 0.25f, -0.16f, -0.90f, 0.40f, -0.43f, 0.81f, 0.25f, -0.14f, -0.90f, 0.40f, -0.43f, 0.81f, 0.25f, -0.14f, -0.90f, 0.40f}, SNAP_L = {0.43f, 0.78f, 0.15f, 0.14f, -0.96f, 0.24f, 0.45f, 0.78f, 0.15f, 0.17f, -0.96f, 0.24f, 0.50f, 0.77f, 0.15f, 0.25f, -0.94f, 0.23f, 0.56f, 0.76f, 0.14f, 0.36f, -0.91f, 0.23f, 0.62f, 0.77f, 0.13f, 0.46f, -0.86f, 0.22f, 0.67f, 0.77f, 0.13f, 0.53f, -0.82f, 0.20f, 0.69f, 0.78f, 0.12f, 0.56f, -0.80f, 0.20f, 0.72f, 0.81f, 0.14f, 0.61f, -0.76f, 0.22f, 0.77f, 0.89f, 0.15f, 0.69f, -0.68f, 0.25f, 0.79f, 0.93f, 0.16f, 0.73f, -0.63f, 0.25f, 0.80f, 0.93f, 0.13f, 0.75f, -0.63f, 0.21f, 0.81f, 0.95f, 0.15f, 0.76f, -0.60f, 0.24f, 0.82f, 0.95f, 0.12f, 0.77f, -0.60f, 0.20f, 0.83f, 0.97f, 0.14f, 0.79f, -0.57f, 0.23f, 0.84f, 0.97f, 0.11f, 0.80f, -0.57f, 0.19f, 0.84f, 0.99f, 0.14f, 0.81f, -0.54f, 0.22f, 0.85f, 0.99f, 0.11f, 0.83f, -0.54f, 0.17f, 0.96f, 1.38f, 0.02f, 1.00f, -0.05f, 0.03f, 0.96f, 1.49f, -0.03f, 1.00f, 0.08f, -0.05f, 0.96f, 1.49f, -0.03f, 0.99f, 0.09f, -0.05f, 0.96f, 1.49f, -0.03f, 1.00f, 0.08f, -0.05f, 0.96f, 1.48f, -0.03f, 1.00f, 0.07f, -0.04f, 0.96f, 1.47f, -0.02f, 1.00f, 0.05f, -0.03f, 0.96f, 1.46f, -0.01f, 1.00f, 0.04f, -0.02f, 0.96f, 1.45f, -0.01f, 1.00f, 0.02f, -0.01f, 0.96f, 1.43f, 0.00f, 1.00f, -0.00f, 0.00f, 0.96f, 1.42f, 0.01f, 1.00f, -0.02f, 0.01f, 0.96f, 1.42f, 0.01f, 1.00f, -0.03f, 0.02f, 0.96f, 1.42f, 0.01f, 1.00f, -0.03f, 0.02f, 0.96f, 1.40f, 0.02f, 1.00f, -0.06f, 0.03f, 0.95f, 1.34f, 0.05f, 0.99f, -0.14f, 0.08f, 0.93f, 1.26f, 0.08f, 0.96f, -0.25f, 0.13f, 0.90f, 1.17f, 0.12f, 0.90f, -0.39f, 0.19f, 0.84f, 1.07f, 0.15f, 0.81f, -0.54f, 0.24f, 0.77f, 0.98f, 0.17f, 0.69f, -0.67f, 0.27f, 0.69f, 0.91f, 0.18f, 0.57f, -0.77f, 0.29f, 0.62f, 0.86f, 0.18f, 0.46f, -0.84f, 0.29f, 0.57f, 0.83f, 0.18f, 0.37f, -0.88f, 0.29f, 0.55f, 0.82f, 0.18f, 0.34f, -0.89f, 0.29f, 0.55f, 0.82f, 0.18f, 0.34f, -0.90f, 0.29f, 0.54f, 0.82f, 0.18f, 0.32f, -0.90f, 0.29f, 0.53f, 0.81f, 0.17f, 0.30f, -0.91f, 0.28f, 0.51f, 0.80f, 0.17f, 0.27f, -0.92f, 0.27f, 0.49f, 0.80f, 0.17f, 0.24f, -0.93f, 0.27f, 0.47f, 0.79f, 0.16f, 0.21f, -0.94f, 0.26f, 0.45f, 0.79f, 0.16f, 0.18f, -0.95f, 0.25f, 0.44f, 0.78f, 0.15f, 0.16f, -0.96f, 0.25f, 0.43f, 0.78f, 0.15f, 0.14f, -0.96f, 0.24f, 0.43f, 0.78f, 0.15f, 0.14f, -0.96f, 0.24f};
    /** The course of a chain: five knots and 40 places along it with how far they are. */
    private static final float[] KNOT = new float[18], WAY = new float[41 * 4];
    private static float qx, qy, qz, dx, dy, dz;
    private static void knot(int i, float x, float y, float z) { KNOT[i * 3] = x; KNOT[i * 3 + 1] = y; KNOT[i * 3 + 2] = z; }
    private static float lay(int n) {
        float sum = 0;
        for (int i = 0; i <= 40; i++) {
            float p = i / 40f * (n - 1), k; int a = Math.min(n - 2, (int) p); k = p - a;
            for (int j = 0; j < 3; j++) { float p0 = KNOT[Math.max(0, a - 1) * 3 + j], p1 = KNOT[a * 3 + j], p2 = KNOT[(a + 1) * 3 + j], p3 = KNOT[Math.min(n - 1, a + 2) * 3 + j]; WAY[i * 4 + j] = 0.5f * (2 * p1 + (p2 - p0) * k + (2 * p0 - 5 * p1 + 4 * p2 - p3) * k * k + (3 * p1 - p0 - 3 * p2 + p3) * k * k * k); }
            if (i > 0) sum += len(WAY[i * 4] - WAY[i * 4 - 4], WAY[i * 4 + 1] - WAY[i * 4 - 3], WAY[i * 4 + 2] - WAY[i * 4 - 2]);
            WAY[i * 4 + 3] = sum;
        }
        return sum;
    }
    private static void along(float s) {
        int i = 1; while (i < 40 && WAY[i * 4 + 3] < s) i++;
        float a = WAY[i * 4 - 1], k = clamp((s - a) / Math.max(1e-4f, WAY[i * 4 + 3] - a)); dx = WAY[i * 4] - WAY[i * 4 - 4]; dy = WAY[i * 4 + 1] - WAY[i * 4 - 3]; dz = WAY[i * 4 + 2] - WAY[i * 4 - 2];
        qx = WAY[i * 4 - 4] + dx * k; qy = WAY[i * 4 - 3] + dy * k; qz = WAY[i * 4 - 2] + dz * k;
    }
    /** Chains wind out of the ground, round his wrists and over his chest and pull him down; he strains, link after link glows white and cracks, and all of it bursts: the big links fly outwards and plough into the earth. */
    private static void snap(MagicMesh m, float t) {
        if (t < 17) for (int c = 0; c < 4; c++) {
            int s = c % 2 == 0 ? 1 : -1; float shake = t > 8 ? 0.02f * sin(t * 5.1f + c * 2) * clamp((t - 8) / 6) : 0, pull = clamp((t - 7) / 10), l, gx, gz;
            if (c < 2) {                                                              // from the ground to the wrist, round the arm, over the chest to the other shoulder
                fist(s > 0 ? SNAP_L : SNAP_R, t); gx = s * 1.75f; gz = 0.9f; knot(0, gx, -0.3f, gz); knot(1, hx + s * 0.10f - ax * 0.05f, hy - 0.04f + shake, hz + 0.16f); knot(2, hx - ax * 0.30f, hy - ay * 0.30f + 0.20f, hz - 0.18f); knot(3, s * 0.18f, 0.98f, 0.36f); knot(4, -s * 0.36f, 1.40f + shake, 0.14f); knot(5, -s * 0.34f, 1.10f, -0.34f); l = lay(6);
            } else { gx = s * 1.0f; gz = -1.7f; knot(0, gx, -0.3f, gz); knot(1, s * 0.48f, 1.25f + shake, -0.34f); knot(2, s * 0.42f, 1.46f, 0.10f); knot(3, -s * 0.06f, 0.92f, 0.38f); knot(4, -s * 0.38f, 0.72f + shake, 0.10f); knot(5, -s * 0.25f, 0.80f, -0.32f); l = lay(6); }
            float far = l * smooth((t - 0.6f - 0.5f * c) / 6.6f), step = 0.300f; int n = (int) (l / step);
            for (int i = 0; i < n; i++) {
                float a = far - (l - i * step - 0.1f);                                    // the head of the chain runs ahead, its links follow it out of the ground
                float p = i * step + 0.1f - (l - far); if (p < 0) continue;
                along(p); if (qy < -0.25f) continue;
                float order = 8.5f + 7.5f * frac((i * 5 + c * 3) * 0.1383f), hot = smooth((t - order) / 1.8f), beat = hot * (0.72f + 0.10f * sin(t * 1.7f + i)); hang(dx, dy, dz, 0.9f, 0.1f, 0.4f, (i & 1) * PI / 2 + 0.3f);
                put(m, HEAVY, qx, qy, qz, 0.44f * (1 + 0.10f * hot * pull), beat, blend(GOLD, CREAM, hot * pull), 0); if (hot > 0.05f && (i & 1) == 0) m.sprite(SOFT, true, qx, qy, qz, 0.26f + 0.10f * pull, 0, alpha(AMBER, 0.75f * hot));
                float e = (t - order - 0.8f) / 3f; if (e > 0 && e < 1 && (i + c) % 3 == 0) { sparks(m, 3, i + c * 20, qx, qy, qz, 0.7f, 0.25f, e, AMBER, CREAM); m.sprite(SPARK, true, qx, qy, qz, 0.34f * (1 - e), i, alpha(CREAM, 1 - e)); }
            }
            float open = clamp((t - 0.5f * c) / 2) * clamp((17.5f - t) / 1);
            if (t < 7 + c) debris(m, CLOD, 60 + c, gx, 0.1f, gz, 0.2f, 0.8f, 0.45f, 0.75f, 4, clamp((t - 0.3f - 0.5f * c) / 7)); 
            puff(m, c, t, gx, 0.12f, gz, 0.34f, DUST, 0.6f * open * clamp((9 - t) / 3));
        }
        if (t >= 8 && t < 17.6f) { float g = clamp((t - 9) / 8); m.sprite(SOFT, true, 0, 1.15f, 0.35f, 0.5f + 1.1f * g, 0, alpha(AMBER, 0.42f * g)); }
        if (t < 17 || t >= 47) return;
        float u = t - 17, gone = clamp((t - 38) / 9);
        for (int i = 0; i < 20; i++) {                                                  // each flies in its own bow, strikes, ploughs on a little and stays
            float a = TAU * (i + 0.5f * rnd(i, 3)) / 20, far = i % 3 == 0 ? 3.4f + 1.0f * rnd(i, 4) : 5.2f + 2.4f * rnd(i, 4), air = 5.5f + 0.45f * far + 1.5f * rnd(i, 5), e = clamp(u / air), slide = 0.5f + 0.8f * rnd(i, 6), k = e < 1 ? 0 : ease((u - air) / 5), r = 0.5f + (far - 0.5f) * e + slide * k, c = cos(a), s = sin(a), up = 0.35f + 2.6f * rnd(i, 7), h = (0.45f + 1.2f * rnd(i, 11)) * (1 - e) + up * 4 * e * (1 - e), size = (0.80f + 0.40f * rnd(i, 8)) * clamp(0.45f + u / 3);
            float x = c * r, z = s * r, roll = e < 1 ? u * (0.75f + 0.5f * rnd(i, 9)) : air * (0.75f + 0.5f * rnd(i, 9)) + k * 0.5f, heat = clamp(1.05f - u / 13);
            float tilt = e < 1 ? roll : mix(roll % TAU, 0.75f + 0.5f * rnd(i, 10), k); hang(-c * sin(tilt), cos(tilt), -s * sin(tilt), -s, 0.2f, c, i * 0.7f + (e < 1 ? u * 0.4f * (rnd(i, 12) - 0.5f) : air * 0.4f * (rnd(i, 12) - 0.5f)));
            put(m, i % 3 == 1 ? HEAVY : BURST, x, h + (e < 1 ? 0 : size * 0.20f * k - 1.1f * size * gone * gone), z, size, heat * 0.85f, blend(AMBER, CREAM, clamp(1 - u / 5)), 0);
            if (e < 1 && u > 0.3f) m.streak(SPARK, true, x - c * 0.55f, h, z - s * 0.55f, c * 0.75f, (up * (1 - 2 * e)) * 0.5f, s * 0.75f, 0.24f * size, alpha(AMBER, 0), alpha(GOLD, 0.7f * heat));
            if (e >= 1) { furrow(m, c * (far - 0.4f), s * (far - 0.4f), c * (r + 0.15f), s * (r + 0.15f), 0.62f * size, clamp((u - air) / 1.5f) * (1 - gone), i); debris(m, CLOD, i * 7, x, 0.1f, z, 0.1f, 0.9f, 0.7f, 0.85f, i % 2 == 0 ? 3 : 2, (u - air) / 9); puff(m, i, t, x, 0.25f, z, 0.35f + 0.05f * (u - air), DUST, 0.75f * clamp(1 - (u - air) / 8)); }
        }
        if (u < 7) {
            float e = u / 7, b = (1 - e) * (1 - e); m.sprite(SOFT, true, 0, 1.2f, 0.1f, 1.0f + 1.6f * ease(e), 0, alpha(AMBER, 0.75f * b));
            for (int i = 0; i < 18; i++) { float a = i * 2.4f, v = (rnd(i, 21) - 0.35f) * 1.1f, r = 0.4f + 4.4f * ease(e) * (0.6f + 0.4f * rnd(i, 22)), q = 0.35f + 1.0f * (1 - e); m.streak(SPARK, true, cos(a) * r, 1.2f + v * r * 0.6f, sin(a) * r, cos(a) * q, v * q * 0.6f, sin(a) * q, 0.16f * (1 - e) + 0.03f, alpha(AMBER, 0), alpha(i % 3 == 0 ? CREAM : GOLD, 1 - e)); }
        }
        roll(m, t, 31, 0, 0, 0.6f, 5.6f, 0.9f, 16, u / 15, DUST, 1);
    }

    // ------------------------------------------------------------------ Lightning Maw
    private static final float[] MAW_OPEN = {8, 0, 0.05f, 13, 0, 0.30f, 17.6f, 0, 0.42f, 20, 1, 0.98f, 35, 0, 0.90f, 39, 0, 0.12f}, MAW_Z = {4, 0, 2.7f, 16.5f, 0, 2.3f, 20, 1, 3.2f, 24, 0, 3.0f, 52, 0, 3.0f};
    /** Thunderclouds draw together above him into the head of a great wolf; its jaw opens, light heaps up in its throat, and then the stream of lightning comes out of it down the whole line. */
    private static void maw(MagicMesh m, float t) {
        float form = smooth((t - 3) / 9), off = smooth((t - 38) / 12), z = key(t, MAW_Z), y = 3.35f + 0.07f * sin(t * 0.4f) + 0.5f * off, open = key(t, MAW_OPEN), fire = clamp((t - 19.2f) / 1.6f) * clamp((37 - t) / 4), kick = fire * 0.03f * sin(t * 6.1f), size = 1.22f * (0.35f + 0.65f * form) * (1 + 0.25f * off), pitch = -0.10f + 0.22f * smooth((t - 9) / 7) * (1 - smooth((t - 17.4f) / 2.6f)) + kick;
        int beat = (int) (t / 1.5f);
        for (int i = 0, n = m.some(20, 12); i < n; i++) {                                // the clouds: they come from all sides, hang behind the head as its body and blow away
            float a = i * 2.4f, in = smooth((t - 0.4f - 5 * rnd(i, 1)) / 7), r = mix(3.4f, 0.55f + 0.75f * rnd(i, 2), in) + 1.8f * off * (0.5f + rnd(i, 3)), g = a + (1 - in) * 1.4f + t * 0.01f, back = mix(-1.1f - 1.5f * rnd(i, 4), 0.9f - 2.2f * rnd(i, 4), off);
            puff(m, i, t, cos(g) * r, y + sin(g) * r * 0.75f + 0.1f, z + back * in, 0.40f + 0.32f * rnd(i, 5) + 0.35f * off, blend(CLOUDY, i % 3 == 0 ? INK : 0xFF7C8CC8, 0.35f + 0.3f * rnd(i, 6)), clamp(t / 4) * (1 - smooth((t - 45) / 6.5f)) * 0.85f);
        }
        if (t > 3 && t < 51) {
            float glow = clamp((t - 12) / 7) * clamp((40 - t) / 5); beast(m, STORM_HEAD, STORM_JAW, 0, y, z, 0, pitch, 0.02f * sin(t * 0.7f), size, open, 0.30f * (1 - form), BLUE, Math.max(1 - form, off));
            float tx = fx * 0.75f * size - ux * 0.32f * size, ty = y + (fy * 0.75f - uy * 0.32f) * size, tz = z + (fz * 0.75f - uz * 0.32f) * size;
            for (int s = -1; s <= 1; s += 2) m.sprite(SOFT, true, sx * 0.46f * s * size + (ux * 0.21f + fx * 0.68f) * size, y + (sy * 0.46f * s + uy * 0.21f + fy * 0.68f) * size, z + (sz * 0.46f * s + uz * 0.21f + fz * 0.68f) * size, 0.34f, 0, alpha(BLUE, 0.7f * form * (1 - off)));
            if (glow > 0) {
                m.sprite(SOFT, true, tx, ty, tz, (0.40f + 0.75f * glow) * size, 0, alpha(BLUE, 0.75f * glow)); m.sprite(SOFT, true, tx, ty, tz, (0.18f + 0.34f * glow) * size, 0, alpha(GOLD, 0.9f * glow));
                for (int i = 0; i < 4 && t < 20; i++) { float a = TAU * rnd(i + beat * 5, 8), r = 1.5f; bolt(m, tx + cos(a) * r * 0.55f, ty + sin(a) * r * 0.35f, tz + 0.9f * rnd(i + beat, 9), tx, ty, tz, 100 + i + beat * 7, 0.22f, 0.07f, glow, BLUE, CREAM, 0); }      // it gathers from the fangs into the throat
            }
            if (fire > 0) {
                float reach = 14.2f * ease((t - 19.2f) / 2.4f), x1 = 0, y1 = 1.0f, thick = fire * (0.92f + 0.08f * sin(t * 2.3f)), ex = 0, ey = mix(ty, y1, reach / 14.2f), ez = tz + (reach - tz) * 1f; if (ez < tz + 0.4f) ez = tz + 0.4f;
                for (int k = 0; k < 3; k++) {                                              // the thick of it: a dark blue mantle, blue light, a pale golden heart that swells and runs forward
                    for (int i = 0; i <= 16; i++) { float p = i / 16f, w = (0.30f + 0.62f * smooth(p * 3.2f)) * (1 + 0.16f * sin(p * 21 - t * 2.4f) + 0.10f * sin(p * 37 - t * 3.7f)) * (1 - 0.35f * smooth((p - 0.86f) / 0.14f)), o = 0.09f * sin(p * 13 - t * 1.9f); m.point(o, mix(ty, ey, p) + 0.07f * sin(p * 17 - t * 2.2f), mix(tz, ez, p), w * thick * (k == 0 ? 1.35f : k == 1 ? 0.85f : 0.24f), k == 0 ? alpha(DEEP, 0.72f * fire) : k == 1 ? alpha(0xFF2E8CF0, 0.65f * fire) : alpha(0xFFFFE08C, 0.85f * fire)); }
                    m.ribbon(k == 0 ? RIBBON : STREAK, k > 0, k == 0 ? 1 : 3, -t * 0.22f);
                }
                for (int i = 0; i < 3; i++) bolt(m, tx, ty, tz, (rnd(i + beat * 3, 12) - 0.5f) * 1.6f, ey - 0.4f + 0.9f * rnd(i + beat * 3, 13), ez, 300 + i * 11 + beat * 5, 0.80f, 0.085f, fire, i == 1 ? GOLD : BLUE, WHITE, 4);
                for (int i = 0; i < 5; i++) { float q = tz + (ez - tz) * (0.25f + 0.75f * rnd(i + beat * 9, 14)), s = rnd(i + beat, 15) < 0.5f ? -1 : 1; bolt(m, 0, mix(ty, ey, (q - tz) / Math.max(1, ez - tz)), q, s * (0.6f + 1.0f * rnd(i, beat)), 0.04f, q + 0.8f, 500 + i * 5 + beat * 3, 0.3f, 0.05f, fire, BLUE, CREAM, 1); }
                m.sprite(SOFT, true, ex, ey, ez, 1.3f * thick, 0, alpha(BLUE, 0.7f * fire)); m.sprite(SPARK, true, ex, ey, ez, 0.9f * thick, beat * 1.3f, alpha(CREAM, 0.8f * fire));
            }
        }
        float after = (t - 21) / 24;
        if (after > 0 && after < 1) for (int i = 0, n = m.some(14, 8); i < n; i++) { float q = 3.5f + 10.3f * i / n, e = clamp((t - 21 - i * 0.25f) / 18); puff(m, i, t, (rnd(i, 16) - 0.5f) * 1.6f, 0.2f + 0.9f * e, q, 0.28f + 0.4f * e, blend(0xFF5A5866, DUST, rnd(i, 17)), 0.6f * clamp(e * 8) * (1 - e)); }
        for (int k = 0; k < 4; k++) debris(m, CLOD, 80 + k, 0, 0.05f, 5 + k * 2.8f, 0.4f, 1.5f, 1.0f, 0.9f, 4, clamp((t - 21 - k * 0.8f) / 11));
    }

    // ------------------------------------------------------------------ Glacial Claw Swipe
    private static final float[] CLAW_R = {-0.43f, 0.81f, 0.25f, -0.14f, -0.90f, 0.40f, -0.46f, 0.85f, 0.30f, -0.19f, -0.85f, 0.49f, -0.54f, 0.96f, 0.41f, -0.32f, -0.67f, 0.67f, -0.64f, 1.15f, 0.49f, -0.49f, -0.37f, 0.79f, -0.74f, 1.35f, 0.47f, -0.65f, -0.04f, 0.76f, -0.82f, 1.49f, 0.37f, -0.78f, 0.19f, 0.60f, -0.87f, 1.55f, 0.27f, -0.86f, 0.27f, 0.44f, -0.89f, 1.55f, 0.23f, -0.88f, 0.29f, 0.37f, -0.88f, 1.56f, 0.25f, -0.87f, 0.30f, 0.40f, -0.83f, 1.56f, 0.33f, -0.79f, 0.31f, 0.53f, -0.71f, 1.50f, 0.48f, -0.59f, 0.24f, 0.77f, -0.45f, 1.30f, 0.61f, -0.18f, -0.05f, 0.98f, -0.07f, 1.00f, 0.47f, 0.44f, -0.48f, 0.76f, -0.08f, 1.00f, 0.48f, 0.42f, -0.48f, 0.77f, -0.14f, 1.00f, 0.51f, 0.33f, -0.47f, 0.82f, -0.25f, 1.03f, 0.55f, 0.14f, -0.43f, 0.89f, -0.45f, 1.09f, 0.57f, -0.17f, -0.34f, 0.93f, -0.47f, 1.54f, 0.58f, -0.21f, 0.28f, 0.94f, -0.51f, 2.03f, 0.20f, -0.27f, 0.91f, 0.32f, -0.51f, 2.03f, 0.19f, -0.27f, 0.91f, 0.30f, -0.45f, 1.45f, 0.60f, -0.18f, 0.19f, 0.97f, -0.41f, 0.87f, 0.50f, -0.11f, -0.59f, 0.80f, -0.41f, 0.87f, 0.49f, -0.11f, -0.60f, 0.79f, -0.41f, 0.88f, 0.48f, -0.12f, -0.61f, 0.78f, -0.42f, 0.88f, 0.48f, -0.12f, -0.63f, 0.77f, -0.42f, 0.88f, 0.47f, -0.13f, -0.65f, 0.75f, -0.42f, 0.88f, 0.46f, -0.14f, -0.66f, 0.74f, -0.43f, 0.88f, 0.46f, -0.14f, -0.66f, 0.74f, -0.43f, 0.88f, 0.45f, -0.14f, -0.67f, 0.73f, -0.43f, 0.87f, 0.44f, -0.14f, -0.69f, 0.71f, -0.43f, 0.87f, 0.42f, -0.14f, -0.72f, 0.68f, -0.43f, 0.85f, 0.40f, -0.14f, -0.75f, 0.65f, -0.43f, 0.84f, 0.37f, -0.14f, -0.78f, 0.60f, -0.43f, 0.83f, 0.35f, -0.14f, -0.82f, 0.56f, -0.43f, 0.83f, 0.32f, -0.14f, -0.85f, 0.51f, -0.43f, 0.82f, 0.29f, -0.14f, -0.87f, 0.47f, -0.43f, 0.82f, 0.27f, -0.14f, -0.89f, 0.44f, -0.43f, 0.81f, 0.26f, -0.14f, -0.90f, 0.41f, -0.43f, 0.81f, 0.25f, -0.14f, -0.90f, 0.40f}, CLAW_L = {0.43f, 0.78f, 0.15f, 0.14f, -0.96f, 0.24f, 0.43f, 0.78f, 0.15f, 0.15f, -0.96f, 0.24f, 0.45f, 0.79f, 0.16f, 0.18f, -0.95f, 0.26f, 0.48f, 0.79f, 0.17f, 0.22f, -0.94f, 0.27f, 0.50f, 0.81f, 0.18f, 0.26f, -0.92f, 0.29f, 0.53f, 0.82f, 0.19f, 0.30f, -0.90f, 0.31f, 0.55f, 0.82f, 0.20f, 0.33f, -0.89f, 0.32f, 0.55f, 0.83f, 0.20f, 0.34f, -0.88f, 0.32f, 0.56f, 0.84f, 0.22f, 0.36f, -0.87f, 0.35f, 0.59f, 0.88f, 0.28f, 0.41f, -0.79f, 0.46f, 0.66f, 0.99f, 0.39f, 0.52f, -0.58f, 0.63f, 0.76f, 1.20f, 0.44f, 0.67f, -0.21f, 0.71f, 0.87f, 1.42f, 0.30f, 0.85f, 0.20f, 0.49f, 0.85f, 1.42f, 0.33f, 0.82f, 0.20f, 0.54f, 0.76f, 1.39f, 0.45f, 0.68f, 0.15f, 0.72f, 0.52f, 1.24f, 0.59f, 0.29f, -0.08f, 0.95f, 0.09f, 0.99f, 0.48f, -0.41f, -0.48f, 0.77f, 0.24f, 1.46f, 0.60f, -0.16f, 0.16f, 0.97f, 0.48f, 2.03f, 0.21f, 0.23f, 0.91f, 0.34f, 0.51f, 2.03f, 0.19f, 0.27f, 0.91f, 0.30f, 0.45f, 1.45f, 0.60f, 0.18f, 0.19f, 0.97f, 0.41f, 0.87f, 0.50f, 0.11f, -0.59f, 0.80f, 0.41f, 0.86f, 0.48f, 0.11f, -0.61f, 0.78f, 0.42f, 0.85f, 0.47f, 0.13f, -0.65f, 0.75f, 0.43f, 0.84f, 0.44f, 0.14f, -0.69f, 0.71f, 0.44f, 0.83f, 0.42f, 0.16f, -0.72f, 0.67f, 0.45f, 0.83f, 0.40f, 0.17f, -0.75f, 0.64f, 0.45f, 0.83f, 0.39f, 0.17f, -0.75f, 0.63f, 0.45f, 0.82f, 0.39f, 0.17f, -0.76f, 0.63f, 0.45f, 0.82f, 0.37f, 0.17f, -0.78f, 0.60f, 0.44f, 0.81f, 0.35f, 0.17f, -0.81f, 0.57f, 0.44f, 0.80f, 0.33f, 0.16f, -0.83f, 0.53f, 0.44f, 0.79f, 0.29f, 0.16f, -0.87f, 0.48f, 0.44f, 0.79f, 0.26f, 0.15f, -0.89f, 0.42f, 0.43f, 0.78f, 0.23f, 0.15f, -0.92f, 0.37f, 0.43f, 0.78f, 0.20f, 0.15f, -0.94f, 0.32f, 0.43f, 0.78f, 0.17f, 0.14f, -0.95f, 0.28f, 0.43f, 0.78f, 0.15f, 0.14f, -0.96f, 0.25f, 0.43f, 0.78f, 0.15f, 0.14f, -0.96f, 0.24f};
    /** Per claw: the tick it stands, where, how it is turned, its size, and which way the swipe goes. */
    private static final float[] CLAWS = {12, -1.75f, 3.5f, -0.50f, 1.05f, 1, 16, 1.75f, 3.7f, 0.50f, 1.0f, -1, 20, 0.05f, 4.7f, 0.0f, 1.28f, 0};
    /** Three swipes; each pulls one great curved claw of ice out of the ground, a fan before him. They stand, crack through, and come down as splinters. */
    private static void glacial(MagicMesh m, float t) {
        for (int c = 0; c < 3; c++) {
            float hit = CLAWS[c * 6], x = CLAWS[c * 6 + 1], z = CLAWS[c * 6 + 2], yaw = CLAWS[c * 6 + 3], size = CLAWS[c * 6 + 4], way = CLAWS[c * 6 + 5], u = t - hit, up = clamp((u + 1.4f) / 2.4f), rise = 1 - (1 - up) * (1 - up) * (1 - up), over = 1 + 0.10f * sin(clamp(u / 3) * PI), fall = 28.5f + c * 1.2f, crack = clamp((t - fall + 5) / 5); int k = c * 100;
            Props.Model d = c == 0 ? CLAW_A : c == 1 ? CLAW_B : CLAW_C; float high = (c == 0 ? 3.3f : c == 1 ? 3.9f : 3.0f) * size, bow = c == 2 ? 0.80f : 0.6f;
            float w = clamp((t - hit + 3.4f) / 3.2f), wo = clamp((hit + 6 - t) / 6);                      // the swipe: four pale edges with a dark blue back that follow the hand
            if (w > 0 && wo > 0) for (int j = 0; j < 4; j++) for (int b = 0; b < 2; b++) {
                for (int i = 0; i <= 12; i++) { float p = Math.max(0, w - 0.75f * (1 - i / 12f)), a, q = 1.9f + 0.22f * j, X, Y, Z; if (way != 0) { a = way * mix(-1.25f, 1.15f, p); X = sin(a) * q; Y = mix(2.5f, 0.75f, p) - 0.24f * j; Z = 0.2f + cos(a) * q; } else { a = mix(2.1f, -0.25f, p); X = (j - 1.5f) * 0.36f; Y = 1.0f + sin(a) * 1.75f; Z = 0.5f + cos(a) * 1.9f; } m.point(X, Y, Z, (b == 0 ? 0.17f : 0.075f) * sin(PI * clamp(i / 12f * 0.96f + 0.03f)) * (0.6f + 0.4f * wo), alpha(b == 0 ? DEEP : i > 8 ? WHITE : SKY, (b == 0 ? 0.85f : 1) * wo * smooth(i / 6f))); }
                m.ribbon(RIBBON, b == 1, 1, 0);
            }
            if (up <= 0) continue;
            if (t < fall) {
                turn(yaw, 0.03f * sin(t * 9) * crack * crack, 0); put(m, d, x, -high * (1 - rise) - 0.05f, z, size * over, 0.55f * clamp(1 - u / 5) + 0.35f * crack * crack, FROST, 0);
                for (int i = 0; i < 5; i++) { float q = 1.0f + 0.75f * i, e = clamp((u - 0.6f - i * 0.55f) / 1.8f), g = yaw * (1 + 0.12f * i) + (i % 2 == 0 ? 0.12f : -0.12f); if (z + q > 7.4f) break; turn(g + i, 0.35f * (rnd(i, k) - 0.5f), 0.3f); put(m, SPLINTER, x + sin(g) * q, -0.2f + 0.45f * ease(e), z + cos(g) * q, (1.9f - 0.22f * i) * ease(e), 0.3f * (1 - e), WHITE, 0); }      // the frost runs on in small spikes
                for (int i = 0; i < 5 && crack > 0; i++) { float f = 0.15f + 0.16f * i, q = bow * high * (float) Math.pow(f, 2.1); m.sprite(CRACK, true, x + sin(yaw) * q, high * f, z + cos(yaw) * q, 0.42f * crack * size, i * 2, alpha(WHITE, 0.8f * crack)); }
            } else {
                float e = (t - fall) / (37.5f - fall); if (e >= 1) continue;
                for (int i = 0, n = m.some(24, 14); i < n; i++) { float f = (i + 0.5f) / n, g = i * 2.4f, q = bow * high * (float) Math.pow(f, 2.1) + (1 - f) * 0.4f * cos(g), fly = e * (0.6f + 0.8f * rnd(i, k + 1)), Y = high * f + 0.5f * e - 7.5f * e * e * (0.7f + 0.5f * rnd(i, k + 2)); turn(g, i + e * 8 * (rnd(i, k + 3) - 0.5f), g); put(m, SPLINTER, x + sin(yaw) * q + sin(g) * (0.25f + fly), Math.max(0.06f, Y), z + cos(yaw) * q + cos(g) * (0.25f + fly), (1.35f - 0.7f * f) * (1 - smooth((e - 0.55f) / 0.45f)), 0.25f, WHITE, 0); }
                roll(m, t, k + 7, x, z, 0.2f, 1.7f, 0.8f, 8, e, FROST, 0.9f);
                if (e < 0.35f) m.sprite(SOFT, true, x, high * 0.5f, z, 1.2f, 0, alpha(SKY, 0.6f * (1 - e / 0.35f)));
            }
            roll(m, t, k + 5, x, z, 0.3f, 1.9f, 0.55f, 9, u / 12, SKY, 1); debris(m, CLOD, k + 9, x, 0.1f, z, 0.4f, 1.6f, 1.1f, 0.9f, 5, u / 10); debris(m, SPLINTER, k + 11, x, 0.3f, z, 0.3f, 1.7f, 1.5f, 0.6f, 6, u / 11);
        }
    }

    // ------------------------------------------------------------------ Aurora Howl
    private static final float[] LEDGE = {0, 0, 0, 2, 0, -0.06f, 11, 0, 1.32f, 52, 0, 1.32f, 61, 0, 0}, ALLIES = {3.2f, 1.6f, -3.0f, 2.4f, 0.8f, -3.4f};
    /** A crag lifts him towards the sky, he howls, and the northern light pours down in long folds. In it four ghost wolves come running, and leap into the friends. */
    private static void aurora(MagicMesh m, float t) {
        float k = smooth((t - 0.5f) / 9.5f) * (1 - 0.55f * smooth((t - 53) / 8)), lift = key(t, LEDGE);
        if (k > 0.03f && t < 62) { turn(0, 0, 0); put(m, CRAG, 0, lift - 2.07f * k - (t > 52 ? 0.4f * smooth((t - 52) / 8) * 2 : 0), 0, k, 0, 0, 0); }
        debris(m, CLOD, 5, 0, 0.1f, 0, 1.2f, 1.6f, 0.7f, 1.1f, 12, (t - 1) / 13); roll(m, t, 6, 0, 0, 0.9f, 2.4f, 0.5f, 10, (t - 1) / 14, DUST, 0.9f); roll(m, t, 8, 0, 0, 0.8f, 2.2f, 0.4f, 9, (t - 52) / 11, DUST, 0.8f);
        float moon = clamp((t - 6) / 8) * clamp((60 - t) / 12); m.sprite(SOFT, true, 0, lift + 1.4f, -0.2f, 1.5f, 0, alpha(0xFF8CB4E8, 0.30f * moon));
        float call = (t - 16) / 20;                                                         // the howl goes up as breath
        if (call > 0 && call < 1) for (int i = 0; i < 9; i++) { float e = frac(call * 2.2f + i / 9f), on = clamp(call * 6) * clamp((1 - call) * 4); puff(m, i, t, (rnd(i, 3) - 0.5f) * 1.3f * e, lift + 1.95f + 2.8f * e, 0.35f + 0.7f * e, 0.12f + 0.45f * e, blend(FROST, GREEN, 0.4f * e), 0.55f * on * (1 - e) * clamp(e * 6)); }
        float down = smooth((t - 12) / 9), out = 1 - smooth((t - 50) / 13);
        if (down > 0 && out > 0) for (int c = 0; c < 5; c++) {                             // five curtains round about, each a long way of folds; dark teal behind, so that they also stand before a bright sky
            float a0 = c * TAU / 5 + 0.7f, r = 6.6f + 1.9f * (c % 2), low = mix(10.5f, 4.1f + 0.9f * rnd(c, 1), down) + 2.0f * (1 - out), high = mix(2.5f, 7.0f + 1.6f * rnd(c, 2), down); int n = 20;
            for (int b = 0; b < 3; b++) {                                                  // behind it the dark, then green, and above that the violet hem
                for (int i = 0; i <= n; i++) {
                    float p = i / (float) n * 2 - 1, a = a0 + p * 0.80f, fold = 0.60f * sin(p * 7 + t * 0.10f + c) + 0.30f * sin(p * 17 - t * 0.13f + c * 2), q = r + fold, edge = smooth((1 - Math.abs(p)) * 1.8f), hang = low + 0.7f * sin(p * 4 + c + t * 0.05f), hh = high * (0.80f + 0.20f * sin(p * 5 + c * 3 + t * 0.08f)) * (b == 1 ? 0.40f : 0.5f) * 1.1f, ray = 0.75f + 0.25f * sin(p * 14 - t * 0.3f);
                    m.point(sin(a) * q, hang + hh + (b == 2 ? 0.22f * high : 0), cos(a) * q, hh, b == 0 ? alpha(0xFF103C5C, 0.85f * edge * down * out) : b == 1 ? alpha(0xFF24C878, 0.68f * ray * edge * down * out) : alpha(blend(VIOLET, 0xFFB03CC0, 0.5f + 0.5f * sin(p * 6 + c)), 0.50f * ray * edge * down * out));
                }
                m.blade(AURORA, b > 0, 1.0f, c * 0.37f + t * 0.006f + (b == 0 ? 0.04f : 0), 0, 1, 0);
            }
        }
        if (down > 0 && out > 0) m.sign(SOFT, true, 0, 0.06f, 0, 0, 1, 0, 8.5f, 0, alpha(0xFF1C9C6C, 0.42f * down * out));
        int many = m.places < 0 ? 3 : m.places;
        for (int i = 0; i < 4; i++) {
            float from = 16.8f + 2.2f * i, to = 24 + 3 * i, p = (t - from) / (to - from), x1 = 0, z1 = 0; if (many > 0) { int j = i % many; x1 = m.places < 0 ? ALLIES[j * 2] : m.place[j * 3]; z1 = m.places < 0 ? ALLIES[j * 2 + 1] : m.place[j * 3 + 2]; }
            float y1 = many > 0 ? 0 : lift;
            if (p > 0 && p < 1) {                                                          // down out of the light in a wide bow, then the leap
                ghostAt(i, p, x1, y1, z1); float x = qx, y = qy, z = qz; ghostAt(i, Math.min(1.02f, p + 0.04f), x1, y1, z1); float a = qx - x, b = qy - y, c = qz - z, leap = smooth((p - 0.62f) / 0.2f), run = t * 1.15f + i, bob = (1 - leap) * 0.10f * sin(run * 2); reach(a, b * 0.75f, c, 0, 1, 0);
                float s = 1.25f, gone = Math.max(1 - clamp(p * 5), clamp((p - 0.90f) / 0.10f)), hot = 0.26f + 0.5f * gone; float sax = sx, say = sy, saz = sz, uax = ux, uay = uy, uaz = uz, fax = fx, fay = fy, faz = fz;
                put(m, GHOST, x, y + bob, z, s, hot, 0xFFC8FFE8, gone); m.sprite(SOFT, true, x + uax * 1.1f, y + uay * 1.1f + 0.05f, z + uaz * 1.1f, 1.45f, 0, alpha(GREEN, 0.38f * clamp(p * 5) * (1 - clamp((p - 0.95f) / 0.05f))));
                for (int l = 0; l < 4; l++) { boolean fore = l < 2; float g = mix(0.85f * sin(run * 2 + (fore ? 0 : 2.4f) + (l & 1) * 0.55f), fore ? 1.15f : -1.05f, leap), cg = cos(g), sg = sin(g), o = (l & 1) == 0 ? 0.15f : -0.15f, h = fore ? 0.80f : 0.84f, f = fore ? 0.36f : -0.60f, X = x + (sax * o + uax * h + fax * f) * s, Y = y + bob + (say * o + uay * h + fay * f) * s, Z = z + (saz * o + uaz * h + faz * f) * s;
                    sx = sax; sy = say; sz = saz; ux = uax * cg - fax * sg; uy = uay * cg - fay * sg; uz = uaz * cg - faz * sg; put(m, fore ? LEG_FORE : LEG_HIND, X, Y, Z, s, hot, 0xFFC8FFE8, gone); }
                for (int b2 = 0; b2 < 2; b2++) { for (int j = 0; j <= 9; j++) { float q = Math.max(0, p - 0.045f * j); ghostAt(i, q, x1, y1, z1); m.point(qx, qy + 0.95f, qz, (b2 == 0 ? 0.55f : 0.34f) * (1 - j / 10f), alpha(b2 == 0 ? TEAL : GREEN, (b2 == 0 ? 0.55f : 0.8f) * (1 - j / 9f) * clamp(p * 4))); } m.ribbon(b2 == 0 ? SMOKE : LICK, b2 == 1, 1.5f, t * 0.03f); }
            }
            float in = t - to; if (in > -0.5f && in < 26) {                                  // it is in him now: light runs up his body, sparks of it rise, and his feet stand in a glow
                float e = clamp((in + 0.5f) / 26), on = clamp(in + 0.5f) * (1 - e); m.sprite(SOFT, true, x1, y1 + 1.0f, z1, 0.8f + 0.7f * clamp(1 - in / 5), 0, alpha(GREEN, 0.50f * on * (0.6f + 0.4f * clamp(1 - in / 5))));
                for (int j = 0; j < 7; j++) { float f = frac(in * 0.055f + j / 7f), g = j * 2.4f + f * 2.5f; m.streak(LICK, true, x1 + cos(g) * 0.48f, y1 + 0.1f + 2.1f * f, z1 + sin(g) * 0.48f, 0, 0.32f, 0, 0.13f, alpha(TEAL, 0), alpha(j % 3 == 0 ? CREAM : GREEN, on * sin(PI * f))); }
                sparks(m, 6, i + 40, x1, y1 + 1, z1, 1.1f, 0.5f, in / 9, GREEN, WHITE);
            }
        }
    }
    /** The way of a ghost wolf from its curtain down to a friend. */
    private static void ghostAt(int i, float p, float x1, float y1, float z1) {
        float a = i * TAU / 5 * 1.5f + 0.9f, b = (float) Math.atan2(x1, z1), l = (float) Math.sqrt(x1 * x1 + z1 * z1), d = b - a; while (d > PI) d -= TAU; while (d < -PI) d += TAU; if (Math.abs(d) < 0.8f) d += d < 0 ? -1.2f : 1.2f; a = b - d;
        float e = p * (0.75f + 0.25f * p), g = mix(a, b, e), r = mix(7.6f, l, smooth(e)), h = p < 0.62f ? mix(4.6f, 0.25f, smooth(p / 0.62f)) : 0.25f + 1.0f * 4 * ((p - 0.62f) / 0.38f) * (1 - (p - 0.62f) / 0.38f) * 0.75f; qx = sin(g) * r; qz = cos(g) * r; qy = y1 + h;
    }

    // ------------------------------------------------------------------ Fang Storm
    private static final float LEAP = 13;
    /** Where wolf {@code i} of the pack is at a moment: {@link #qx} and its fellows are the middle of its chest; gives back how far it is through its leap, 0 to 1. Every second one is up while its neighbours touch down. */
    private static float pack(int i, float t) {
        float a = 0.155f * (t - 3) + 1.2f * smooth((t - 3) / 14) + 2.4f * smooth((t - 12) / 26) + i * TAU / 6, p = frac(t / LEAP + i * 0.5f + (i % 3) * 0.11f), r = mix(1.5f, 3.35f, smooth((t - 2.5f) / 5.5f)) + 1.1f * smooth((t - 32) / 9) + 0.18f * sin(i * 2.6f + t * 0.21f);
        qx = sin(a) * r; qz = cos(a) * r; qy = 0.74f + (0.95f + 0.25f * (i % 3)) * 4 * p * (1 - p); return p;
    }
    private static float ex(float k) { return fx * k; }
    private static float ez(float k) { return fz * k; }
    private static float clampTo(float v, float most) { return Math.max(-most, Math.min(most, v)); }
    /** One snow wolf, its chest at x y z: {@code look} turns its head to its left, {@code swing} brings its forelegs forward, {@code fold} bends them. */
    private static void wolf(MagicMesh m, float x, float y, float z, float yaw, float pitch, float roll, float s, float look, float open, float swing, float fold, float hot, float gone) {
        turn(yaw, pitch, roll); put(m, WOLF_TRUNK, x, y, z, s, hot, 0xFFF4F8FF, gone);
        float hx = x + (ux * 0.60f + fx * 0.90f) * s, hy = y + (uy * 0.60f + fy * 0.90f) * s, hz = z + (uz * 0.60f + fz * 0.90f) * s;
        for (int l = -1; l <= 1; l += 2) {
            float g = swing + 0.22f * l, k = g - fold * (l < 0 ? 1 : 0.7f); turn(yaw, pitch, roll); float X = x + (sx * 0.25f * l + ux * -0.20f + fx * 0.10f) * s, Y = y + (sy * 0.25f * l + uy * -0.20f + fy * 0.10f) * s, Z = z + (sz * 0.25f * l + uz * -0.20f + fz * 0.10f) * s;
            turn(yaw, pitch + g, roll); put(m, WOLF_ARM, X, Y, Z, s, hot, 0xFFF4F8FF, gone); X += (ux * -0.50f + fx * -0.05f) * s; Y += (uy * -0.50f + fy * -0.05f) * s; Z += (uz * -0.50f + fz * -0.05f) * s; turn(yaw, pitch + k, roll); put(m, WOLF_SHIN, X, Y, Z, s, hot, 0xFFF4F8FF, gone);
        }
        yaw += look; pitch = pitch * 0.4f + 0.35f * open - 0.12f; turn(yaw, pitch, roll); put(m, WOLF_HEAD, hx, hy, hz, s * 1.12f, hot, 0xFFF4F8FF, gone * gone * gone);
        hx += (ux * -0.13f + fx * 0.10f) * s * 1.12f; hy += (uy * -0.13f + fy * 0.10f) * s * 1.12f; hz += (uz * -0.13f + fz * 0.10f) * s * 1.12f; turn(yaw, pitch - open, roll); put(m, WOLF_JAW, hx, hy, hz, s * 1.12f, hot, 0xFFF4F8FF, gone * gone * gone); turn(yaw, pitch, roll);
    }

    /** Six snow wolves leap round him one behind the other, some up while others touch down; each turns its head outward at the top of its leap and snaps. Behind the ribs they are not wolf any more but blown snow; where they land the turf flies. */
    private static void storm(MagicMesh m, float t) {
        float in = smooth((t - 2.5f) / 5.5f), out = smooth((t - 32) / 9), spin = 0.155f * (t - 3) + 1.2f * smooth((t - 3) / 14) + 2.4f * smooth((t - 12) / 26);
        if (t > 2.5f && t < 42) for (int i = 0; i < 6; i++) {
            float p = pack(i, t), x = qx, y = qy, z = qz; pack(i, t + 0.4f); float dx = qx - x, dy = qy - y, dz = qz - z, yaw = (float) Math.atan2(dx, dz), pitch = clampTo((float) Math.atan2(dy, len(dx, 0, dz)), 0.62f), s = 0.98f * (0.35f + 0.65f * in), gone = Math.max(clamp(1 - (t - 2.5f) / 5), out);
            float bite = smooth((p - 0.22f) / 0.22f) * (1 - smooth((p - 0.66f) / 0.16f)), shut = clamp((p - 0.52f) / 0.07f), open = 0.12f + 0.72f * bite * (1 - shut), up = 4 * p * (1 - p);
            wolf(m, x, y, z, yaw - 0.30f - 0.25f * bite, pitch, -0.14f, s, -0.75f * bite, open, mix(-0.45f, 1.15f, smooth((p - 0.12f) / 0.55f)) * (p > 0.9f ? 1 - 0.9f * smooth((p - 0.9f) / 0.1f) : 1), 1.5f * up * (1 - smooth((p - 0.35f) / 0.35f)), 0.24f + 0.4f * gone, gone);
            if (shut > 0.9f && p < 0.72f && t > 7 && t < 34) { float e = (p - 0.58f) / 0.14f; m.sprite(SPARK, true, x + ex(1.7f) * s, y + 0.62f, z + ez(1.7f) * s, 0.5f * (1 - e), i, alpha(WHITE, 1 - e)); }
            // behind the ribs: the haunch and the tail are snow that the wind pulls out along its way
            float on = in * clamp((1 - out) * 2.2f);
            for (int o = 0; o < 2; o++) { for (int j = 0; j <= 7; j++) { float f = j / 7f; pack(i, Math.max(2.5f, t - 0.35f - 4.2f * f)); m.point(qx, qy + 0.03f + 0.12f * sin(f * 6 - t * 0.7f + i) * f, qz, (o == 0 ? 0.42f : 0.30f) * s * (j == 0 ? 0.3f : 1 - 0.75f * f) + 0.02f, alpha(o == 0 ? 0xFF7F96CC : FROST, on * (1 - f * f) * (o == 0 ? 0.85f : 1))); } m.ribbon(o == 0 ? SMOKE : FLAME, false, 1.2f, t * 0.10f + i * 0.3f); }
            for (int j = 0; j < 4; j++) { pack(i, Math.max(2.5f, t - 0.70f - 0.75f * j)); puff(m, i * 4 + j, t, qx + 0.10f * sin(j * 2.4f + i), qy - 0.02f + 0.08f * j * rnd(i, j), qz + 0.10f * cos(j * 2.4f + i), (0.46f - 0.075f * j) * s, j % 2 == 0 ? FROST : 0xFFB4C8EC, on * (0.95f - 0.18f * j)); }
            float e = (p + 0.02f) / 0.42f; if (e < 1 && t > 7 && t < 36) { pack(i, t - p * LEAP); debris(m, CLOD, i * 9, qx, 0.05f, qz, 0.2f, 1.1f, 0.8f, 1.0f, 3, e); puff(m, i, t, qx, 0.2f, qz, 0.25f + 0.5f * e, DUST, 0.7f * (1 - e)); }
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * 2.4f + spin * 0.9f, f = frac(t * 0.045f + rnd(i, 1)), q = 2.0f + 1.6f * rnd(i, 2) + 0.7f * f; puff(m, i, t, sin(a) * q, 0.15f + 0.5f * f, cos(a) * q, 0.25f + 0.3f * f, i % 3 == 0 ? DUST : FROST, 0.5f * in * (1 - out) * sin(PI * f)); }
        if (t > 6 && t < 43) for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.4f, on = smooth((t - 7 - i) / 4) * (1 - smooth((t - 34) / 8)), b = a + 0.62f; furrow(m, sin(a) * 2.9f, cos(a) * 2.9f, sin(b) * 3.4f, cos(b) * 3.4f, 0.26f, on, i + 70); }
        roll(m, t, 77, 0, 0, 1.5f, 3.6f, 0.8f, 12, (t - 33) / 10, FROST, 0.9f);
    }

    // ------------------------------------------------------------------ Chain Lash
    private static final float[] LASH = {0.43f, 0.78f, 0.15f, 0.14f, -0.96f, 0.24f, 0.44f, 0.89f, 0.37f, 0.16f, -0.79f, 0.59f, 0.46f, 1.38f, 0.61f, 0.20f, -0.00f, 0.98f, 0.49f, 1.90f, 0.31f, 0.24f, 0.83f, 0.50f, 0.51f, 1.98f, -0.10f, 0.27f, 0.95f, -0.16f, 0.51f, 1.97f, -0.16f, 0.27f, 0.93f, -0.26f, 0.50f, 1.98f, -0.08f, 0.26f, 0.96f, -0.13f, 0.48f, 1.96f, 0.12f, 0.23f, 0.96f, 0.19f, 0.44f, 1.76f, 0.43f, 0.16f, 0.69f, 0.70f, 0.38f, 1.21f, 0.62f, 0.07f, -0.10f, 0.99f, 0.37f, 1.10f, 0.60f, 0.05f, -0.26f, 0.96f, 0.36f, 1.00f, 0.57f, 0.03f, -0.41f, 0.91f, 0.36f, 1.00f, 0.56f, 0.03f, -0.41f, 0.91f, 0.36f, 1.00f, 0.56f, 0.03f, -0.43f, 0.90f, 0.36f, 1.00f, 0.56f, 0.03f, -0.44f, 0.90f, 0.38f, 0.96f, 0.53f, 0.06f, -0.51f, 0.86f, 0.42f, 0.87f, 0.46f, 0.13f, -0.66f, 0.74f, 0.47f, 0.79f, 0.35f, 0.21f, -0.80f, 0.57f, 0.51f, 0.75f, 0.25f, 0.28f, -0.87f, 0.40f, 0.53f, 0.74f, 0.20f, 0.31f, -0.89f, 0.33f, 0.54f, 0.73f, 0.16f, 0.32f, -0.91f, 0.25f, 0.55f, 0.73f, 0.05f, 0.33f, -0.94f, 0.07f, 0.56f, 0.75f, -0.09f, 0.35f, -0.93f, -0.14f, 0.57f, 0.80f, -0.19f, 0.37f, -0.88f, -0.31f, 0.57f, 0.82f, -0.23f, 0.37f, -0.85f, -0.38f, 0.56f, 0.81f, -0.21f, 0.36f, -0.87f, -0.34f, 0.54f, 0.78f, -0.14f, 0.32f, -0.92f, -0.23f, 0.50f, 0.76f, -0.05f, 0.26f, -0.96f, -0.08f, 0.46f, 0.76f, 0.04f, 0.20f, -0.98f, 0.07f, 0.44f, 0.77f, 0.12f, 0.16f, -0.97f, 0.19f, 0.43f, 0.78f, 0.15f, 0.14f, -0.96f, 0.24f};
    private static final float[] LONG = {0.4f, 0, 0, 4.6f, 0, 4.6f, 9, 0, 7.5f, 14, 0, 7.5f, 25, 0, 0};
    /** Where the chain is, s blocks from the fist: it trails behind him, then one loop runs through it from the fist to the tip, it cracks, sinks and is hauled in over the ground. */
    private static void whip(float t, float s, float l) {
        float y0 = Math.max(0.09f, hy - 0.05f * s - 0.115f * s * s), z0 = hz - 0.05f - 0.86f * s, x = hx * (1 + 0.10f * s), q = clamp((t - 5.0f) / 5.0f), a = q * q * (1.6f - 0.6f * q) * l, r = 0.95f * (1 - q) + 0.10f, y1, z1, bend = PI * r, fly = smooth((t - 4.2f) / 1.6f), lie = smooth((t - 10.6f) / 3.4f);
        if (s <= a) { z1 = hz + s; y1 = hy + (1.15f - hy) * s / 7.5f; } else { float base = hy + (1.15f - hy) * a / 7.5f; if (s < a + bend) { float g = (s - a) / r; z1 = hz + a + sin(g) * r; y1 = base + r - cos(g) * r; } else { float o = s - a - bend; z1 = hz + a - o; y1 = base + 2 * r + 0.10f * o - 0.05f * o * o; } }
        y1 = Math.max(0.09f, y1);
        float d = Math.max(0, 1 - s / 2.6f), y2 = Math.max(0.10f, hy * d * d + 0.05f) + 0.10f * Math.max(0, sin(s * 2.2f + t * 1.1f)) * clamp((17 - t) / 4) * clamp(s / 3), z2 = hz + s;
        qx = mix(x, hx * (1 - clamp(s / 6)), fly); qy = mix(mix(y0, y1, fly), y2, lie); qz = mix(mix(z0, z1, fly), z2, lie);
    }
    /** The snapped chain of Gleipnir as a whip: thrown over the shoulder, one real curve through all its links, a crack at the tip, and the open shackle ploughs back through the grass. */
    private static void lash(MagicMesh m, float t) {
        float l = key(t, LONG), step = 0.375f, scale = 0.55f, show = clamp((t - 0.4f) / 1.5f) * clamp((26.5f - t) / 1.5f), heat = 0.5f * clamp(1 - Math.abs(t - 9.8f) / 3.5f);
        float close = clamp((30 - t) / 5); if (t > 14) { fist(LASH, t); furrow(m, 0, 7.8f, 0, Math.max(1.3f, hz + l + 0.2f), 0.55f, close, 3); }
        if (t > 6 && t < 12.5f) for (int b = 0; b < 2; b++) {                                 // the light the tip leaves in the air
            for (int i = 0; i <= 16; i++) { float at = Math.max(5.8f, Math.min(10.3f, t) - i * 0.19f); fist(LASH, at); whip(at, key(at, LONG), key(at, LONG)); m.point(qx, qy, qz, (b == 0 ? 0.32f : 0.12f) * (1 - i / 17f), alpha(b == 0 ? 0xFFC06A14 : GOLD, (b == 0 ? 0.55f : 0.65f) * (1 - i / 16f) * (1 - i / 16f) * clamp((12.5f - t) / 2.2f))); }
            m.ribbon(RIBBON, b == 1, 1, 0);
        }
        if (show > 0) {
            fist(LASH, t); int n = (int) Math.ceil(l / step);
            for (int i = 0; i <= n; i++) {
                float s = l - i * step; if (s < 0.02f) break;
                whip(t, s - 0.06f, l); float x = qx, y = qy, z = qz; whip(t, s + 0.06f, l); x = (x + qx) / 2; y = (y + qy) / 2; float a = qx - x, b = qy - y, c = qz - z; z = (z + qz) / 2; hang(a, b, c, 1, 0, 0, (i & 1) * PI / 2 + 0.25f);
                float hot = heat * clamp(1.2f - i * 0.12f); if (i == 0) { hang(-a, -b, -c, 1, 0, 0, t > 12 ? 1.1f : 0.4f); put(m, SHACKLE, x, y + (t > 12 ? 0.12f : 0), z, 0.95f * show, hot, CREAM, 0); } else put(m, i % 6 == 3 ? TORN : LINK, x, y, z, scale * show * clamp(s * 6), hot, GOLD, 0);
            }
            whip(t, l, l);
        }
        float u = t - 9.6f;
        if (u > 0 && u < 5) { float e = u / 5, b = (1 - e) * (1 - e); fist(LASH, 10); whip(10, 7.5f, 7.5f); float x = qx, y = qy, z = qz + 0.4f; m.sprite(SOFT, true, x, y, z, 1.4f, 0, alpha(AMBER, 0.7f * b)); m.sprite(SPARK, true, x, y, z, 1.5f * (1 - 0.6f * e), 0.4f, alpha(CREAM, b)); m.sprite(SPARK, true, x, y, z, 1.0f * (1 - 0.5f * e), 1.2f, alpha(WHITE, b)); for (int i = 0; i < 12; i++) { float a = i * 2.4f, v = rnd(i, 5) * 1.4f - 0.5f, r = 0.3f + 1.9f * ease(e) * (0.6f + 0.4f * rnd(i, 6)); m.streak(SPARK, true, x + cos(a) * r, y + v * r, z + sin(a) * r * 0.8f, cos(a) * 0.5f, v * 0.5f, sin(a) * 0.4f, 0.10f, alpha(AMBER, 0), alpha(CREAM, 1 - e)); } }
        sparks(m, 10, 9, 0, 1.0f, 7.9f, 1.9f, 0.7f, u / 8, AMBER, CREAM);
        for (int k = 0; k < 4; k++) roll(m, t, 11 + k, 0, 2.4f + k * 1.6f, 0.1f, 0.9f, 0.45f, 5, (t - 12.2f - 0.3f * k) / 9, DUST, 0.9f);      // it falls into the grass
        debris(m, CLOD, 21, 0, 0.1f, 7.6f, 0.3f, 1.5f, 1.1f, 1.0f, 8, (t - 11.5f) / 9);
        if (t > 14 && t < 27) for (int i = 0; i < 12; i++) { float born = 14.3f + i * 0.72f, e = (t - born) / 5.5f; if (e <= 0 || e >= 1) continue; fist(LASH, born); float z = hz + key(born, LONG); if (z < 1.3f) continue; float s = i % 2 == 0 ? 1 : -1; turn(i * 2.4f + e * 4, e * 6, i); put(m, CLOD, s * (0.25f + 0.9f * e), 0.1f + 2.6f * e * (1 - e), z - 0.4f * e, (0.8f + 0.5f * rnd(i, 4)) * clamp((1 - e) * 4), 0, 0, 0); puff(m, i, t, s * 0.4f * e, 0.2f + 0.3f * e, z, 0.2f + 0.3f * e, DUST, 0.7f * (1 - e)); }
    }

    // ------------------------------------------------------------------ Rending Pounce
    private static final float[] POUNCE_R = {-0.43f, 0.81f, 0.25f, -0.14f, -0.90f, 0.40f, -0.46f, 0.82f, 0.27f, -0.20f, -0.88f, 0.44f, -0.54f, 0.84f, 0.31f, -0.33f, -0.80f, 0.50f, -0.62f, 0.87f, 0.34f, -0.45f, -0.71f, 0.54f, -0.65f, 0.88f, 0.35f, -0.50f, -0.66f, 0.56f, -0.65f, 0.81f, 0.27f, -0.49f, -0.75f, 0.44f, -0.63f, 0.70f, 0.07f, -0.47f, -0.87f, 0.11f, -0.62f, 0.68f, -0.17f, -0.45f, -0.85f, -0.27f, -0.61f, 0.72f, -0.32f, -0.44f, -0.73f, -0.52f, -0.54f, 1.58f, 0.57f, -0.33f, -0.24f, 0.91f, -0.49f, 2.65f, 0.25f, -0.25f, 0.88f, 0.41f, -0.49f, 2.71f, 0.24f, -0.24f, 0.89f, 0.38f, -0.47f, 2.82f, 0.29f, -0.21f, 0.86f, 0.47f, -0.47f, 2.84f, 0.31f, -0.21f, 0.84f, 0.50f, -0.46f, 2.63f, 0.41f, -0.19f, 0.72f, 0.67f, -0.44f, 2.01f, 0.59f, -0.16f, 0.28f, 0.95f, -0.40f, 0.86f, 0.49f, -0.10f, -0.61f, 0.78f, -0.41f, 0.85f, 0.48f, -0.11f, -0.62f, 0.78f, -0.41f, 0.84f, 0.47f, -0.12f, -0.63f, 0.77f, -0.42f, 0.83f, 0.46f, -0.13f, -0.65f, 0.75f, -0.43f, 0.82f, 0.45f, -0.15f, -0.67f, 0.73f, -0.44f, 0.81f, 0.44f, -0.16f, -0.69f, 0.71f, -0.45f, 0.80f, 0.43f, -0.17f, -0.70f, 0.69f, -0.45f, 0.80f, 0.42f, -0.17f, -0.71f, 0.68f, -0.45f, 0.80f, 0.42f, -0.17f, -0.72f, 0.68f, -0.44f, 0.79f, 0.40f, -0.17f, -0.74f, 0.65f, -0.44f, 0.79f, 0.38f, -0.16f, -0.77f, 0.62f, -0.44f, 0.80f, 0.36f, -0.16f, -0.80f, 0.58f, -0.44f, 0.80f, 0.33f, -0.15f, -0.83f, 0.53f, -0.43f, 0.80f, 0.30f, -0.15f, -0.86f, 0.48f, -0.43f, 0.81f, 0.27f, -0.14f, -0.89f, 0.44f, -0.43f, 0.81f, 0.26f, -0.14f, -0.90f, 0.41f, -0.43f, 0.81f, 0.25f, -0.14f, -0.90f, 0.40f}, POUNCE_L = {0.43f, 0.78f, 0.15f, 0.14f, -0.96f, 0.24f, 0.46f, 0.78f, 0.19f, 0.20f, -0.93f, 0.30f, 0.54f, 0.81f, 0.27f, 0.33f, -0.84f, 0.43f, 0.62f, 0.86f, 0.33f, 0.45f, -0.72f, 0.52f, 0.65f, 0.88f, 0.35f, 0.50f, -0.66f, 0.56f, 0.65f, 0.81f, 0.27f, 0.49f, -0.75f, 0.44f, 0.63f, 0.70f, 0.07f, 0.47f, -0.87f, 0.11f, 0.62f, 0.68f, -0.17f, 0.45f, -0.85f, -0.27f, 0.61f, 0.72f, -0.32f, 0.44f, -0.73f, -0.52f, 0.54f, 1.58f, 0.57f, 0.33f, -0.24f, 0.91f, 0.49f, 2.65f, 0.25f, 0.25f, 0.88f, 0.41f, 0.49f, 2.71f, 0.24f, 0.24f, 0.89f, 0.38f, 0.47f, 2.82f, 0.29f, 0.21f, 0.86f, 0.47f, 0.47f, 2.84f, 0.31f, 0.21f, 0.84f, 0.50f, 0.46f, 2.63f, 0.41f, 0.19f, 0.72f, 0.67f, 0.44f, 2.01f, 0.59f, 0.16f, 0.28f, 0.95f, 0.40f, 0.86f, 0.49f, 0.10f, -0.61f, 0.78f, 0.41f, 0.85f, 0.48f, 0.11f, -0.62f, 0.78f, 0.41f, 0.84f, 0.47f, 0.12f, -0.63f, 0.77f, 0.42f, 0.83f, 0.46f, 0.13f, -0.65f, 0.75f, 0.43f, 0.82f, 0.45f, 0.15f, -0.67f, 0.73f, 0.44f, 0.81f, 0.44f, 0.16f, -0.69f, 0.71f, 0.45f, 0.80f, 0.43f, 0.17f, -0.70f, 0.69f, 0.45f, 0.80f, 0.42f, 0.17f, -0.71f, 0.68f, 0.45f, 0.79f, 0.42f, 0.17f, -0.72f, 0.67f, 0.44f, 0.79f, 0.39f, 0.17f, -0.75f, 0.64f, 0.44f, 0.78f, 0.36f, 0.16f, -0.80f, 0.58f, 0.44f, 0.77f, 0.32f, 0.16f, -0.84f, 0.52f, 0.44f, 0.77f, 0.27f, 0.15f, -0.88f, 0.44f, 0.43f, 0.77f, 0.23f, 0.15f, -0.92f, 0.37f, 0.43f, 0.77f, 0.19f, 0.14f, -0.94f, 0.30f, 0.43f, 0.78f, 0.16f, 0.14f, -0.96f, 0.26f, 0.43f, 0.78f, 0.15f, 0.14f, -0.96f, 0.24f};
    /** How far the caster has gone: this picture moves with him, what stays behind has to be drawn that much further back. */
    private static float ran(float t) { float u = 1 - clamp((t - 9.5f) / 8); return 10 * (1 - u * u); }
    /** The wolf's forepaws close over his arms, he leaps, and they come down through everything: four curved wounds stay in the air and in the ground, red deep inside. */
    private static void pounce(MagicMesh m, float t) {
        float in = smooth((t - 2) / 5), out = smooth((t - 21.5f) / 5), back = ran(t), size = 0.80f * (0.35f + 0.65f * in) * (1 + 0.22f * span(t, 9.5f, 13, 15, 20));
        if (t > 2 && out < 1) for (int s = -1; s <= 1; s += 2) {
            fist(s > 0 ? POUNCE_L : POUNCE_R, t); reach(ax, ay, az, 0, Math.max(0.05f, az) + 0.1f, -ay * 0.9f - 0.2f); float g = 0.10f * size;
            put(m, PAW, hx + s * 0.10f + ax * g, hy + ay * g, hz + az * g, size, 0.75f * (1 - in) + 0.5f * out, SKY, Math.max(1 - in, out));
            float bx = hx, by = hy, bz = hz; if (in < 1 || out > 0) for (int i = 0; i < 6; i++) { float a = i * 2.4f + t * 0.4f, r = 0.3f + 1.3f * (1 - in) + 0.8f * out; m.streak(LICK, true, bx + cos(a) * r, by + sin(a) * r * 0.8f + 0.2f * out, bz + sin(a * 1.7f) * r, -cos(a) * 0.3f, -sin(a) * 0.3f, 0.1f, 0.16f, alpha(BLUE, 0), alpha(FROST, in * (1 - out) * 0.9f + 0.4f * clamp(t - 2) * (1 - in))); }
            if (t > 9.5f && t < 18) for (int b = 0; b < 2; b++) { for (int i = 0; i <= 8; i++) { float at = Math.max(9.3f, t - i * 0.42f); fist(s > 0 ? POUNCE_L : POUNCE_R, at); m.point(hx + s * 0.15f + ax * 0.5f, hy + ay * 0.5f, hz + az * 0.5f + ran(at) - back, (b == 0 ? 0.42f : 0.20f) * (1 - i / 9f), alpha(b == 0 ? 0xFF5C6CA8 : FROST, (b == 0 ? 0.55f : 0.7f) * (1 - i / 8f) * clamp((18 - t) / 2))); } m.ribbon(SMOKE, b == 1, 1.5f, 0); }
        }
        debris(m, CLOD, 13, 0, 0.1f, -0.4f - back, 0.4f, 1.6f, 0.9f, 1.0f, 9, (t - 9.3f) / 9); roll(m, t, 14, 0, -0.4f - back, 0.2f, 1.6f, 0.6f, 9, (t - 9.3f) / 12, DUST, 1);
        float cut = clamp((t - 12.6f) / 3.6f), heal = 1 - smooth((t - 25) / 6.5f);
        if (cut > 0 && heal > 0) for (int c = 0; c < 4; c++) {
            float side = (c - 1.5f) * 0.62f, sign = side < 0 ? -1 : 1, reachTo = 11.4f - 0.35f * Math.abs(c - 1.5f);
            for (int b = 0; b < 3; b++) {                                                    // through the air: from high over the foe down to the ground
                int n = 8; for (int i = 0; i <= n; i++) { float p = i / (float) n * Math.min(1, cut * 1.6f), a = p * 1.55f, x = side * (0.72f + 0.55f * sin(p * PI * 0.85f)), y = 0.05f + 2.75f * cos(a), z = 6.1f + 3.1f * sin(a) - back; m.point(x, y, z, (b == 0 ? 0.24f : b == 1 ? 0.125f : 0.045f) * (float) Math.pow(sin(PI * clamp(i / (float) n * 0.94f + 0.04f)), 0.7) * (0.55f + 0.45f * heal), alpha(b == 0 ? 0xFF26030C : b == 1 ? 0xFF9C0C1E : 0xFFFF5A3C, (b == 0 ? 1 : b == 1 ? 0.85f : 0.55f) * heal * (b == 0 ? 1 : 0.55f + 0.45f * clamp((20 - t) / 5)))); }
                m.ribbon(RIBBON, b > 0, 1, 0);
            }
            float far = clamp((cut - 0.45f) / 0.55f), z0 = 8.3f, z1 = mix(z0, reachTo, far), mid = side * 1.15f; if (far <= 0) continue;      // and on through the ground, in a bow
            for (int i = 0; i < 2; i++) { float p = i / 2f, q = (i + 1) / 2f; furrow(m, side * 1.02f + sign * 0.30f * sin(p * PI * far), mix(z0, z1, p) - back, side * 1.02f + sign * 0.30f * sin(q * PI * far), mix(z0, z1, q) - back, 0.36f, heal, c * 5 + i); }
            for (int b = 0; b < 2; b++) { for (int i = 0; i <= 8; i++) { float p = i / 8f; m.point(side * 1.02f + sign * 0.30f * sin(p * PI * far), 0.065f, mix(z0 + 0.1f, z1 - 0.1f, p) - back, (b == 0 ? 0.20f : 0.07f) * sin(PI * clamp(p * 0.9f + 0.05f)), alpha(b == 0 ? BLOOD : 0xFFFF7A50, heal * (0.8f + 0.2f * sin(t * 0.7f + i + c)))); } m.blade(RIBBON, true, 1, 0, 1, 0, 0); }
        }
        debris(m, CLOD, 23, 0, 0.1f, 9.6f - back, 1.0f, 2.0f, 1.5f, 1.3f, 6, (t - 15) / 12); roll(m, t, 24, 0, 9.8f - back, 0.4f, 2.6f, 0.8f, 8, (t - 15) / 13, DUST, 1);
        float u = (t - 15) / 5; if (u > 0 && u < 1) { m.sprite(SOFT, true, 0, 0.7f, 10.2f - back, 1.7f, 0, alpha(BLOOD, 0.8f * (1 - u))); sparks(m, 10, 25, 0, 0.5f, 10.2f - back, 2.2f, 0.8f, u, BLOOD, 0xFFFFC0A0); }
    }

    // ------------------------------------------------------------------ Frost Howl
    /** He draws the cold in, throws his head back and howls; the breath falls, the ground freezes outwards, and behind the frost the ice stands up in crooked waves with fur of rime on their crests, one ring behind the other. */
    private static void frost(MagicMesh m, float t) {
        if (t > 0.5f && t < 11) for (int i = 0; i < 26; i++) { float f = frac(t * 0.10f + rnd(i, 1)), a = i * 2.4f + 1.6f * f, r = 4.2f * (1 - f) * (1 - f) + 0.15f, on = clamp((t - 0.5f) / 2) * clamp((10.5f - t) / 2) * sin(PI * f); puff(m, i, t, sin(a) * r, 0.25f + 1.25f * f * f, cos(a) * r + 0.45f * f, 0.38f * (1 - 0.65f * f), blend(FROST, 0xFF7CA8E0, rnd(i, 2)), 0.75f * on); if (i % 2 == 0) m.streak(SMOKE, false, sin(a) * r, 0.35f + 1.1f * f, cos(a) * r + 0.4f * f, -sin(a) * 0.6f, 0.2f, -cos(a) * 0.6f, 0.24f * (1 - 0.6f * f), alpha(0xFF8CB8E8, 0), alpha(FROST, 0.8f * on)); }
        float call = clamp((t - 9.5f) / 2) * clamp((31 - t) / 7);
        if (call > 0) for (int i = 0, n = m.some(28, 18); i < n; i++) {                        // the breath: it shoots up, bends over on all sides and comes down
            float f = frac(t * 0.050f + i * 0.618f), a = TAU * rnd(i, 4), r = 0.10f + 4.4f * f * f, h = 2.0f + 3.2f * sin(PI * clamp(f * 0.86f)) - 0.9f * f; if (t - 9.5f < f / 0.050f * 0.45f) continue; float up = 1.5f * cos(PI * clamp(f * 0.86f)), v = 0.25f + 1.5f * f, on = call * sin(PI * clamp(f * 0.93f + 0.07f)); int c = blend(0xFFC4E0FF, 0xFF3E74BC, rnd(i, 2)); puff(m, i, t, sin(a) * r, h, cos(a) * r + 0.35f, 0.22f + 0.78f * f, c, 0.75f * on); m.streak(SMOKE, false, sin(a) * r, h, cos(a) * r + 0.35f, sin(a) * v * 1.6f, up * 1.3f, cos(a) * v * 1.6f, 0.30f + 1.0f * f, alpha(c, 0.5f * on), alpha(c, on));
        }
        float ice = ease((t - 10.5f) / 8), thaw = smooth((t - 43.5f) / 6);
        if (ice > 0 && thaw < 1) {                                                          // the frozen ground: a jagged sheet
            for (int j = 0; j <= 4; j++) for (int i = 0; i <= 28; i++) { float a = TAU * i / 28, edge = (0.80f + 0.32f * rnd(i % 28, 3)) * 10 * ice * (1 - 0.9f * thaw), r = j == 4 ? edge : Math.min(edge, 2.4f * j) * (j == 0 ? 0 : 1), x = sin(a) * r, z = cos(a) * r; m.node(x, 0.035f - 0.028f * j / 4f, z, (49 + 62 * tri(x * 0.21f + 0.3f)) / 256f, (97 + 46 * tri(z * 0.21f + x * 0.05f)) / 256f, j == 4 ? 0xFFFFFFFF : grey(0.70f + 0.30f * rnd(i % 28 + j * 29, 4))); }
            m.net(KIT_FENRIRA, false, 29); m.sign(SOFT, false, 0, 0.055f, 0, 0, 1, 0, 11.5f * ice * (1 - thaw), 0, alpha(0xFFB4DCF8, 0.60f));
        }
        for (int g = 0, k = 0; g < 3; g++) {
            int n = g == 0 ? 4 : g == 1 ? 6 : 8; float r = g == 0 ? 2.9f : g == 1 ? 5.5f : 8.4f, at = 12.6f + g * 1.9f;
            for (int i = 0; i < n; i++, k++) {
                float a = TAU * (i + 0.5f * g + 0.35f * (rnd(k, 5) - 0.5f)) / n + 0.45f, q = r + 0.8f * (rnd(k, 6) - 0.5f), u = t - at - 1.2f * rnd(k, 7), e = clamp(u / 3.2f), rise = 1 - (1 - e) * (1 - e) * (1 - e), sink = clamp((t - 39.5f - 3 * rnd(k, 8)) / 5.5f), size = (g == 0 ? 0.72f : g == 1 ? 0.88f : 1.0f) * (0.88f + 0.25f * rnd(k, 9)), x = sin(a) * q, z = cos(a) * q; if (e <= 0 || sink >= 1) continue;
                Props.Model d = (k + g) % 3 == 0 ? WAVE_A : (k + g) % 3 == 1 ? WAVE_B : WAVE_C; turn(a + 0.5f * (rnd(k, 10) - 0.5f), 0.22f * (1 - rise) - 0.35f * sink, 0.16f * (rnd(k, 11) - 0.5f)); put(m, d, x, -3.2f * size * (1 - rise) - 3.0f * size * sink * sink, z, size * (1 + 0.06f * sin(PI * clamp(u / 5))), 0.35f * clamp(1 - u / 6), FROST, 0);
                if (u < 8) puff(m, k, t, x + sin(a) * 0.5f, 0.2f + 0.05f * u, z + cos(a) * 0.5f, 0.35f + 0.08f * u, FROST, 0.75f * clamp(u * 2) * (1 - u / 8)); if (k % 2 == 0) debris(m, SPLINTER, k, x, 0.2f, z, 0.4f, 1.0f, 1.3f, 0.7f, 2, u / 9);
                if (sink > 0) { debris(m, SPLINTER, k + 50, x, 1.0f * size, z, 0.5f, 0.8f, 0.7f, 1.0f, 2, (t - 39.5f - 3 * rnd(k, 8)) / 7); puff(m, k, t, x, 0.3f, z, 0.6f, FROST, 0.7f * sin(PI * sink)); }
            }
        }
        float flash = (t - 9.8f) / 6; if (flash > 0 && flash < 1) m.sprite(SOFT, true, 0, 2.1f, 0.5f, 0.9f + 1.2f * flash, 0, alpha(BLUE, 0.6f * (1 - flash)));
    }
    private static float tri(float x) { float f = x - (float) Math.floor(x); return f < 0.5f ? f * 2 : 2 - f * 2; }

    // ------------------------------------------------------------------ Storm Fang
    private static final float[] FOES = {-1.9f, 6.4f, 2.3f, 8.2f, -0.6f, 11.2f};
    private static float foeX(MagicMesh m, int i) { return m.places > 0 ? m.place[i % m.places * 3] : FOES[i * 2]; }
    private static float foeZ(MagicMesh m, int i) { return m.places > 0 ? m.place[i % m.places * 3 + 2] : FOES[i * 2 + 1]; }
    private static float foeY(MagicMesh m, int i) { return m.places > 0 ? m.place[i % m.places * 3 + 1] : 0; }
    /** Thundercloud draws together over the first foe into a pair of wolf's jaws with teeth of lightning; they gape, snap shut, turn into a bolt that leaps to the next, and gape again there. Three bites. */
    private static void fang(MagicMesh m, float t) {
        int k = t < 15.4f ? 0 : t < 20.4f ? 1 : 2, beat = (int) (t / 1.4f); float hit = 14 + 5 * k, x = foeX(m, k), z = foeZ(m, k), y = foeY(m, k) + 1.05f, x0 = k == 0 ? 0 : foeX(m, k - 1), z0 = k == 0 ? 0 : foeZ(m, k - 1), yaw = (float) Math.atan2(x - x0, z - z0);
        if (Math.abs(x - x0) + Math.abs(z - z0) < 0.05f) yaw = 0;
        float born = k == 0 ? smooth((t - 3) / 7) : smooth((t - hit + 3.6f) / 1.5f), last = k == 2 ? smooth((t - 27) / 11) : 0, open = t < hit - 1.5f ? mix(0.25f, 0.80f, k == 0 ? smooth((t - 6) / 6) : born) : t < hit ? mix(0.80f, 0.02f, (float) Math.pow((t - hit + 1.5f) / 1.5f, 2.2)) : 0.02f + 0.05f * sin((t - hit) * 4) * clamp(1 - (t - hit) / 3) + 0.25f * last, size = 1.18f * (0.45f + 0.55f * born) * (1 + 0.2f * last), u = t - hit;
        turn(yaw, 0, 0); float cx = fx, cz = fz, wx = sx, wz = sz, bx = x - cx * 1.25f * size, bz = z - cz * 1.25f * size, leap = k < 2 ? clamp((t - hit - 0.6f) / 0.9f) : 0;
        if (k == 0) for (int i = 0, n = m.some(18, 10); i < n; i++) {                             // the storm gathers over the prey
            float in = smooth((t - 0.5f - 4 * rnd(i, 1)) / 7.5f), a = i * 2.4f + 1.8f * (1 - in), r = mix(3.4f, 0.8f, in); puff(m, i, t, x + cos(a) * r, y + 0.55f + 0.9f * (rnd(i, 2) - 0.3f), z + sin(a) * r, 0.38f + 0.3f * rnd(i, 3), blend(CLOUDY, i % 2 == 0 ? INK : 0xFF8090CC, 0.4f), clamp((t - 0.5f) / 3) * (1 - smooth((t - 7 - 2 * rnd(i, 4)) / 4)));
        }
        float hot = Math.max(0.6f * (1 - born), leap), gone = Math.max(1 - born, last);
        if (t > 3 && leap < 1 && last < 1) {
            turn(yaw, open * 0.95f, 0); put(m, MAW_UP, bx, y + 0.10f, bz, size, hot, BLUE, gone); turn(yaw, -open * 0.75f, 0); put(m, MAW_LOW, bx, y - 0.08f, bz, size, hot, BLUE, gone);
            for (int i = 0; i < 9; i++) { float s = i % 2 == 0 ? 1 : -1, b = -0.5f - 0.5f * rnd(i, 5), w = 0.45f * s * rnd(i, 6); puff(m, i, t + k * 9, bx + cx * b + wx * w, y + 0.7f * (rnd(i, 7) - 0.45f) + 0.6f * last, bz + cz * b + wz * w, 0.42f + 0.25f * rnd(i, 8) + 0.4f * last, blend(CLOUDY, i % 3 == 0 ? 0xFF8C9CD8 : INK, 0.45f), born * (1 - last) * (1 - leap) * 0.9f); }      // where the neck would be it is only cloud
            if (u < 0) for (int i = 0; i < 3; i++) { float w = (i - 1) * 0.42f * size, f = (1.0f + 0.5f * rnd(i + beat, 9)) * size, h = f * sin(open * 0.95f), o = f * sin(open * 0.75f); if (rnd(i + beat * 3, 10) < 0.3f) continue; bolt(m, bx + cx * f + wx * w, y + h + 0.1f, bz + cz * f + wz * w, bx + cx * f + wx * w * 0.8f, y - o, bz + cz * f + wz * w * 0.8f, i + beat * 7, 0.2f, 0.055f, born * clamp((hit - t) / 1.2f), BLUE, CREAM, 1); }
        }
        for (int j = 0; j < 3; j++) {                                                         // each bite: a flash between the teeth, arcs, scorched earth
            float v = t - 14 - 5 * j; if (v < 0 || v > 14) continue; float X = foeX(m, j), Z = foeZ(m, j), Y = foeY(m, j) + 1.05f, e = clamp(v / 5), b = (1 - e) * (1 - e);
            if (v < 5) { m.sprite(SOFT, true, X, Y, Z, 1.9f, 0, alpha(BLUE, 0.7f * b)); m.sprite(SPARK, true, X, Y, Z, 1.6f * (1 - 0.5f * e), j, alpha(CREAM, b)); for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + j, r = 1.3f + 0.9f * rnd(i, j); bolt(m, X, Y, Z, X + cos(a) * r, 0.05f + 1.2f * (i & 1) * rnd(i, 3), Z + sin(a) * r, i * 3 + j * 40 + beat, 0.25f, 0.06f, 1 - e, i % 2 == 0 ? GOLD : BLUE, WHITE, 1); } }
            sparks(m, 9, j * 9, X, Y, Z, 2.0f, 0.7f, v / 8, GOLD, WHITE); roll(m, t, j * 13, X, Z, 0.3f, 1.8f, 0.6f, 7, v / 13, 0xFF6A6C80, 0.9f); debris(m, CLOD, j * 17, X, 0.1f, Z, 0.3f, 1.4f, 1.1f, 0.9f, 5, v / 11);
        }
        for (int j = 0; j < 2; j++) { float v = t - 14.9f - 5 * j, on = clamp(v / 0.5f) * clamp((3.6f - v) / 1.8f); if (on <= 0) continue; float p = clamp(v / 1.1f), X = foeX(m, j), Z = foeZ(m, j), X1 = mix(X, foeX(m, j + 1), p), Z1 = mix(Z, foeZ(m, j + 1), p); bolt(m, X, foeY(m, j) + 1.2f, Z, X1, foeY(m, j + 1) + 1.4f, Z1, 900 + j * 3 + beat, 0.75f, 0.14f, on, BLUE, CREAM, 5); }
        if (last > 0 && last < 1) for (int i = 0; i < 4; i++) if (rnd(i + beat * 5, 12) < 0.45f) bolt(m, bx + cx * 0.5f * i, y + 0.3f, bz + cz * 0.5f * i, bx + cx * (0.5f * i + 0.7f), y + 0.9f + last, bz + cz * (0.5f * i + 0.7f), i + beat, 0.2f, 0.045f, 1 - last, BLUE, CREAM, 0);
    }
}
