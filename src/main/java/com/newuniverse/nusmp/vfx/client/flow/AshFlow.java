package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Ash Magic: what a fire leaves. Rolling ash with the last glow in its folds, flakes that burn at their edges, and the charred branches of the ash tree that spring up like a trap. */
final class AshFlow implements FlowTrio {
    private static final int SOOT = 0xFF2B282C, ASH = 0xFF9A959A, PALE = 0xFFDEDADB, FIRE = 0xFFFF6A22, HOT = 0xFFFFD98A, CHAR = 0xFF120E10, BARK = 0xFF5B5254;

    /** A billow of ash: a dark core with bulges, in whose folds {@code hot} 0..1 still glows, wrapped in soft ash that is dark below and pale on the side of the light. */
    private static void puff(MagicMesh m, float x, float y, float z, float r, float roll, int seed, float hot, int sides, float left) {
        if (r < 0.02f || left < 0.04f) return;
        int n = m.some(sides, 5), rows = Math.max(4, n * 2 / 3); hot = clamp(hot);
        for (int i = 0; i < 3; i++) { float a = roll * 0.6f + seed + i * 2.1f; m.sprite(CLOUD, false, x + 0.42f * r * cos(a), y - 0.30f * r + 0.12f * r * i, z + 0.42f * r * sin(a), r * 1.30f, a, alpha(blend(SOOT, ASH, 0.55f), 0.80f * left)); }
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float a = PI * k / rows, b = TAU * (i % n) / n, c = -cos(a), s = sin(a), u = cos(b) * s, w = sin(b) * s, q = roll + seed;
            float f = 0.5f + 0.5f * sin(4.3f * u + 2.9f * c + q) * sin(4.6f * w - 2.3f * c + 0.8f * q + seed), g = 1 - (1 - f) * (1 - f), o = 0.62f * r * (0.62f + 0.42f * g);
            int col = shade(blend(SOOT, ASH, 0.35f * g), blend(ASH, PALE, 0.8f * g), u, c + 0.1f, w);
            m.node(x + u * o, y + c * o, z + w * o, 0.4f, 0.4f, alpha(blend(col, blend(FIRE, HOT, clamp(0.8f - 3 * g)), hot * clamp(1.3f - 2.2f * g)), left));
        }
        m.net(MOON, false, n + 1);
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, l = Math.max(1e-4f, len(vx, vy, vz)), near = 0.50f * r / l;          // soft billows on the side you see, so that no edge of the core shows
        axes(vx, vy, vz);
        for (int i = 0; i < 6; i++) { float a = roll * 0.5f + seed * 1.7f + i * 1.05f, d = (i == 0 ? 0.1f : 0.62f) * r, c = cos(a) * d, e = sin(a) * d, up = (F[4] * c + F[7] * e) / r; m.sprite(CLOUD, false, x + vx * near + F[3] * c + F[6] * e, y + vy * near + F[4] * c + F[7] * e, z + vz * near + F[5] * c + F[8] * e, r * (0.78f + 0.10f * (i % 3)), a * 1.3f, alpha(blend(blend(SOOT, ASH, 0.75f), PALE, clamp(0.45f + 0.75f * up)), (0.80f - 0.50f * hot) * left)); }
    }

    /** A burnt flake that tumbles, its rim still glowing. */
    private static void flake(MagicMesh m, float x, float y, float z, float s, float spin, float hot, float left) {
        if (s < 0.008f || left < 0.04f) return;
        float a = cos(spin) * s, b = sin(spin) * s, c = 0.75f * s * sin(spin * 1.3f), l = 0.5f + 0.5f * sin(spin * 1.7f); int in = alpha(blend(SOOT, PALE, 0.35f + 0.5f * l), left), rim = alpha(blend(blend(SOOT, ASH, l), FIRE, hot), left);
        m.node(x - a, y - c, z - b, 0.4f, 0.4f, rim); m.node(x - b * 0.6f, y + s * 0.35f, z + a * 0.6f, 0.4f, 0.4f, in); m.node(x + b * 0.7f, y + s * 0.15f, z - a * 0.7f, 0.4f, 0.4f, in); m.node(x + a, y + c, z + b, 0.4f, 0.4f, rim); m.net(MOON, false, 2);
    }

    /** A charred branch of the ash tree from a foot at x, y, z: it grows by {@code g} 0..1, leans towards {@code in} (the way to the middle is -cos a, -sin a) and forks; embers sit in its tips. */
    private static void branch(MagicMesh m, float x, float y, float z, float a, float high, float in, float half, float g, int seed, float hot, float left) {
        if (g < 0.03f || left < 0.04f) return;
        float c = -cos(a), s = -sin(a); int n = 8;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f) * g, w = 0.13f * high * sin(f * 8 + seed) * f; X[i] = x + c * in * f * f - s * w; Z[i] = z + s * in * f * f + c * w; Y[i] = y + high * (f - 0.22f * f * f); W[i] = half * left * (1.02f - i / (n - 1f)) * (0.4f + 0.6f * g); }
        float bx = X[3], by = Y[3], bz = Z[3], cx = X[5], cy = Y[5], cz = Z[5], tx = X[n - 1], ty = Y[n - 1], tz = Z[n - 1];
        stem(m, n, 6, CHAR, BARK, FIRE, 0, 0);
        for (int k = 0; k < 3; k++) {
            float o = clamp(g * 2.4f - 0.9f - 0.3f * k) * left, side = k % 2 == 0 ? 1 : -1, l = high * (0.36f - 0.05f * k) * o, px = k < 2 ? bx : cx, py = k < 2 ? by : cy, pz = k < 2 ? bz : cz; if (o < 0.05f) continue;
            float dx = (-s * side * 0.75f + c * 0.35f) * l, dy = l * (0.65f + 0.2f * k), dz = (c * side * 0.75f + s * 0.35f) * l; thorn(m, px, py, pz, dx, dy, dz, half * (0.62f - 0.1f * k) * o, CHAR, BARK);
            if (hot > 0.05f) m.light(px + dx, py + dy, pz + dz, 1.7f * half, FIRE, 0.9f * hot * o);
        }
        if (hot > 0.05f) m.light(tx, ty, tz, 2.2f * half, HOT, hot * g);
    }

    /** Ash Bullets: a coal that burns inside flies out, rolling ash and flakes behind it; it bursts on what it hits and a cloud of ash swells up and smothers it. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), x = L * go, h = clamp((t - arrive) / (dur - arrive)), left = 1 - smooth((h - 0.62f) / 0.38f); if (left <= 0) return;
        int trail = m.some(Math.max(4, Math.min(12, Math.round(L / (0.62f * p)))), 4);
        for (int i = 0; i < trail; i++) {                                                       // what rolls off it: swells, greys, sinks
            float f = (i + 0.35f) / trail, age = (t - arrive * f) / (0.60f * dur); if (f > go || age <= 0 || age >= 1) continue;
            float g = ease(age * 2.2f), r = p * (0.13f + 0.20f * g) * (0.75f + 0.5f * rnd(i, 1)) * (1 - smooth((age - 0.45f) / 0.55f)) * smooth(L * f / (0.8f * p));
            puff(m, L * f + 0.25f * p * g, p * ((rnd(i, 2) - 0.5f) * 0.30f + 0.14f * g), p * (rnd(i, 3) - 0.5f) * 0.36f, r, t * 0.12f, i * 3, 0.8f * (1 - age * 2.4f), 11, 1);
        }
        for (int i = 0, n = m.some(22, 8); i < n; i++) { float f = (i + 0.5f) / n, age = (t - arrive * f) / (0.62f * dur); if (f > go || age <= 0 || age >= 1) continue; flake(m, L * f + 0.4f * p * age, p * ((rnd(i, 4) - 0.5f) * 0.9f + 0.25f * age - 0.75f * age * age), p * (rnd(i, 5) - 0.5f) * (0.7f + age), p * 0.075f * (1 - 0.6f * age), i + t * 0.45f, 1 - age, 1 - smooth((age - 0.7f) / 0.3f)); }
        if (h <= 0) {
            float r = 0.25f * p * smooth(t / 2.5f); puff(m, x, 0, 0, r, t * 0.9f, 5, 1.6f, 15, 1); m.halo(x, 0, 0, 0.6f * r, 2.9f * r, alpha(FIRE, 0.75f));
            for (int k = 0, n = m.some(5, 3); k < n; k++) { float a = k * TAU / n + t * 0.5f; m.streak(FLAME, true, x + 0.1f * p, cos(a) * 0.14f * p, sin(a) * 0.14f * p, -0.9f * p * Math.min(1, go * 3), 0.10f * p * cos(a), 0.10f * p * sin(a), 0.11f * p, alpha(HOT, 0.8f), alpha(FIRE, 0)); }
        } else {
            m.light(L, 0, 0, 1.3f * p, HOT, clamp(1 - h * 5));
            for (int i = 0, n = m.some(10, 6); i < n; i++) { float g = ease(h * 2.2f), d = p * 0.62f * g * (0.7f + 0.5f * rnd(i, 6)), r = p * (0.20f + 0.26f * g) * (0.8f + 0.4f * rnd(i, 7)) * left; puff(m, L + way(i, n, 0) * d * 0.8f, way(i, n, 1) * d + 0.35f * p * h, way(i, n, 2) * d, r, t * 0.10f, i * 5, 1.5f * (1 - h * 2.2f), 12, 1); }
            for (int i = 0, n = m.some(26, 9); i < n; i++) { float d = p * (0.4f + 1.5f * ease(h) * (0.6f + 0.6f * rnd(i, 8))); flake(m, L + way(i, n, 0) * d, way(i, n, 1) * d + 0.3f * p * h - 1.2f * p * h * h, way(i, n, 2) * d, p * 0.085f, i + t * 0.4f, 1 - h * 1.4f, left); }
            sparks(m, L, 0, 0, 1.5f * p, h * 1.3f, 16, 3, HOT, FIRE);
        }
    }

    /** How high the ash lies at f 0..1 from the middle: a heap round the rim and long ridges that wind inwards. */
    private static float height(float f, float a, float t, float s) { return s * (0.42f * smooth((f - 0.56f) / 0.27f) * (1 - smooth((f - 0.85f) / 0.15f)) * (0.8f + 0.2f * sin(a * 5 + 1)) + 0.15f * smooth(f * 4) * (1 - 0.45f * f) * (float) Math.sqrt(Math.abs(sin(a * 4 + f * 5.5f + t * 0.03f + 0.35f * sin(a * 3 + f * 9))))) * (f > 0.99f ? 0 : 1); }

    /** Smoldering Ground: ash lies knee-deep in ridges that wind in towards the middle, embers breathe in the furrows, and burnt branches stand up round the rim and lean in. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 10), left = 1 - smooth((t - dur + 9) / 9), s = 0.42f + 0.15f * r, live = in * left; if (left <= 0) return;
        int n = m.some(60, 20), rows = m.some(100, 20) < 45 ? 8 : 14;
        if (left > 0.03f) for (int half = 0; half < 2; half++) { for (int k = half * rows / 2; k <= (half + 1) * rows / 2; k++) for (int i = 0; i <= n; i++) {     // two nets: one holds 640 points
            float f = k / (float) rows, a = TAU * (i % n) / n, q = r * 1.12f * f * (1 + 0.05f * sin(a * 3 + 1) + 0.03f * sin(a * 8)) * in, y = height(f, a, t, s), d = 0.03f, w = 0.05f, out = -(height(Math.min(0.98f, f + d), a, t, s) - height(Math.max(0, f - d), a, t, s)) / (2 * d * r) * 1.5f, round = -(height(f, a + w, t, s) - height(f, a - w, t, s)) / (2 * w * Math.max(0.1f, r * f)) * 1.5f, c = cos(a), e = sin(a), l = len(out, 1, round);
            float low = clamp(1.15f - y / (0.10f * s)) * smooth(f * 7) * smooth((0.86f - f) * 9), breath = 0.55f + 0.45f * sin(t * 0.13f + a * 3 + f * 5); int col = shade(SOOT, blend(ASH, PALE, 0.55f), (c * out - e * round) / l, 1 / l, (e * out + c * round) / l);
            m.node(cos(a) * q, 0.03f + Math.max(0, y) * live, sin(a) * q, 0.4f, 0.4f, blend(blend(col, SOOT, 0.30f * rnd(i % n * 31 + k, 9)), blend(FIRE, HOT, 0.55f * breath * low), low * (0.45f + 0.55f * breath) * live) | 0xFF000000);
        } m.net(MOON, false, n + 1); }
        for (int i = 0, b = m.some(22, 9); i < b; i++) { float a = i * TAU / b, q = r * (1.13f + 0.05f * sin(i * 2.3f)); m.sprite(CLOUD, false, cos(a) * q, s * (0.20f + 0.05f * sin(t * 0.08f + i)), sin(a) * q, s * (0.42f + 0.16f * rnd(i, 9)), i + t * 0.01f, alpha(blend(ASH, PALE, rnd(i, 10)), 0.62f * live)); }
        for (int i = 0, b = m.some(9, 6); i < b; i++) { float a = i * TAU / b + 0.35f * (rnd(i, 1) - 0.5f), q = r * (0.90f + 0.08f * rnd(i, 2)), g = ease((t - 3 - 6 * rnd(i, 3)) / 9); branch(m, cos(a) * q, 0.05f, sin(a) * q, a + 0.10f * sin(t * 0.09f + i), s * (1.45f + 0.75f * rnd(i, 4)), 0.55f * s, 0.10f * s, g, i, 0.55f + 0.45f * sin(t * 0.17f + i * 2), left); }
        for (int i = 0, b = m.some(9, 4); i < b; i++) { float f = frac(t * 0.012f + i / (float) b), a = i * 2.4f - f * 2.6f, q = r * (0.98f - 0.62f * f); puff(m, cos(a) * q, s * (0.16f + 0.10f * sin(f * 9 + i)), sin(a) * q, s * 0.40f * sin(PI * clamp(f * 1.02f)) * live * (0.7f + 0.6f * rnd(i, 5)), -t * 0.09f, i * 4, 0.35f, 10, 1); }
        for (int i = 0, b = m.some(34, 10); i < b; i++) { float f = frac(t * (0.010f + 0.008f * rnd(i, 6)) + rnd(i, 7)), a = i * 2.4f + f * 2.2f, q = r * (0.30f + 0.68f * rnd(i, 8)); boolean ember = i % 3 == 0; float y = s * 2.3f * f, k = smooth(f * 6) * (1 - smooth((f - 0.65f) / 0.35f)) * live; if (ember) m.light(cos(a) * q, y, sin(a) * q, s * 0.085f, HOT, k); else flake(m, cos(a) * q, y, sin(a) * q, s * 0.085f, i + t * 0.2f, 1 - f, k); }
    }

    /** Pitfall: charred branches shoot out of the ground and close over what stands there; a blast of ash rolls out from under it, and then the branches fall to flakes. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f * p, grab = ease(e * 4.2f), left = 1 - smooth((e - 0.66f) / 0.30f), b = clamp((e - 0.14f) / 0.86f);
        for (int i = 0, n = m.some(8, 6); i < n; i++) { float a = i * TAU / n + 0.3f * (rnd(i, 1) - 0.5f), q = p * 1.05f; branch(m, cos(a) * q, foot, sin(a) * q, a, p * (2.1f + 0.5f * rnd(i, 2)), p * (0.25f + 0.65f * smooth((e - 0.08f) / 0.14f)), 0.10f * p, clamp(grab * (1.1f - 0.2f * rnd(i, 3))) * (0.12f + 0.88f * left), i, clamp(1.4f - e * 1.6f), clamp(left * 4)); }
        if (b > 0) {
            m.light(0, foot + 0.4f * p, 0, 1.7f * p, HOT, clamp(1 - b * 5));
            for (int i = 0, n = m.some(13, 7); i < n; i++) { float g = ease(b * 1.9f), a = i * 2.4f, d = p * (0.55f + 1.15f * g * (0.75f + 0.35f * rnd(i, 4))), r = p * (0.16f + 0.27f * g) * (0.8f + 0.45f * rnd(i, 5)) * (1 - smooth((b - 0.42f) / 0.50f)); puff(m, cos(a) * d, foot + r * 0.7f + 0.35f * p * g * rnd(i, 6), sin(a) * d, r, t * 0.11f, i * 5, 1.5f * (1 - b * 2.6f), 11, 1); }
            for (int i = 0, n = m.some(36, 12); i < n; i++) { float a = i * 2.4f + b, v = 0.5f + 0.7f * rnd(i, 7), d = p * (0.3f + 1.7f * v * ease(b)), y = Math.max(foot + 0.05f * p, foot + p * (0.4f + 4.6f * v * b - 4.6f * b * b)); flake(m, cos(a) * d, y, sin(a) * d, p * 0.09f, i + t * 0.35f, 1 - b * 1.5f, 1 - smooth((b - 0.75f) / 0.25f)); }
            sparks(m, 0, foot + 0.4f * p, 0, 2.0f * p, b * 1.4f, 20, 5, HOT, FIRE);
        }
    }
}
