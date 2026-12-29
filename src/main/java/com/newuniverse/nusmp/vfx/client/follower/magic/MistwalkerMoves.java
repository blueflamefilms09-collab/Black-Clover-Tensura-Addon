package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import com.newuniverse.nusmp.vfx.client.flow.FlowParts;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.W;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.X;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.Y;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.Z;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** The magic of the Mistwalker Ranger: fog, rain and one silver light. Everything flows but the reeds and the heron ({@link MistwalkerModels}, made in Blender). */
final class MistwalkerMoves {
    private MistwalkerMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("mistwalker_fogline_shot", "mistwalker_rain_bolt", "mistwalker_fog_bank", "mistwalker_curtain_of_rain", "mistwalker_reed_step", "mistwalker_three_drops", "mistwalker_heron_strike");

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "mistwalker_fogline_shot" -> fogline(m, t);
            case "mistwalker_rain_bolt" -> rainBolt(m, t);
            case "mistwalker_fog_bank" -> fogBank(m, t);
            case "mistwalker_curtain_of_rain" -> curtain(m, t);
            case "mistwalker_reed_step" -> reedStep(m, t);
            case "mistwalker_three_drops" -> threeDrops(m, t);
            case "mistwalker_heron_strike" -> heron(m, t);
            default -> { return false; }
        }
        return true;
    }

    private static final int SILVER = 0xFFF0F6FF, PALE = 0xFFB9D6EE, BLUE = 0xFF5F98CC, DEEP = 0xFF2F5478, FOG = 0xFFA9B8C6, DIM = 0xFF75879A, REED = 0xFF9CC48A;
    private static final float TAU = 6.2832f, PI = 3.1416f;
    private static final float[] f = new float[10];

    // ------------------------------------------------------------------ small parts
    /** The rings on water from the corner of the sign, on a face: its middle, its half width and its half height as directions. */
    private static void pic(MagicMesh m, boolean light, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, int argb) {
        if (argb >>> 24 < 3) return;
        float u0 = 0.5f / 256, u1 = u0 + 33f / 256, v0 = 0.5f / 256, v1 = 33.5f / 256;
        m.node(x - ax + bx, y - ay + by, z - az + bz, u0, v0, argb); m.node(x + ax + bx, y + ay + by, z + az + bz, u1, v0, argb);
        m.node(x - ax - bx, y - ay - by, z - az - bz, u0, v1, argb); m.node(x + ax - bx, y + ay - by, z + az - bz, u1, v1, argb);
        m.net(SIGN_MISTWALKER, light, 2);
    }

    /** Rings on the ground where a drop fell, {@code u} 0..1 from birth to gone. */
    private static void ripple(MagicMesh m, float x, float z, float r, float u, int argb) {
        if (u <= 0 || u >= 1) return;
        float w = r * (0.25f + 0.75f * ease(u));
        pic(m, true, x, 0.05f, z, w, 0, 0, 0, 0, w, alpha(argb, (1 - u) * 0.95f));
    }

    /** A round drop of water in the air. */
    private static void blob(MagicMesh m, float x, float y, float z, float r) {
        for (int i = 4; i >= 0; i--) { float g = 0.3927f * i; m.ring(cos(g) * r, Math.max(0.001f, sin(g) * r), i == 4 ? SILVER : i == 3 ? PALE : i == 2 ? BLUE : blend(DEEP, BLUE, 0.5f)); }
        m.turned(MOON, false, x, y, z, m.eye(0) - x, m.eye(1) - y, m.eye(2) - z, 12, 2, 1, 0, 0, 0, EVEN);
        m.facing(x, y, z, f); m.sprite(SOFT, true, x + f[0] * r - f[3] * r * 0.3f, y + f[1] * r + r * 0.35f, z + f[2] * r - f[5] * r * 0.3f, r * 0.5f, 0, SILVER);
    }

    /** A line of rain. */
    private static void rain(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float on, boolean light) {
        m.streak(SOFT, light, x - dx * 1.3f, y - dy * 1.3f, z - dz * 1.3f, dx * 1.6f, dy * 1.6f, dz * 1.6f, half * 1.9f, alpha(light ? PALE : DIM, on), alpha(light ? SILVER : PALE, on));
    }

    private static void fog(MagicMesh m, float x, float y, float z, float r, int argb, float on) { m.sprite(SOFT, false, x, y, z, r, 0, alpha(argb, on)); }

    /** A line round a circle that stands across +z, from {@code a} on, {@code part} of the way round. */
    private static void hoop(MagicMesh m, int tex, float x, float y, float z, float r, float half, float a, float part, int n, int argb) {
        if (part <= 0.01f || r <= 0.01f) return;
        for (int i = 0; i <= n; i++) { float g = a + TAU * part * i / n; m.point(x + cos(g) * r, y + sin(g) * r, z, half, argb); }
        m.ribbon(tex, true, 5 * part, a * 0.3f);
    }

    /** A line round a circle on the water. */
    private static void pond(MagicMesh m, float x, float y, float z, float r, float half, int n, int argb) {
        if (r <= 0.02f || argb >>> 24 < 4) return;
        for (int i = 0; i <= n; i++) { float g = TAU * i / n; m.point(x + cos(g) * r, y, z + sin(g) * r, half, argb); }
        m.blade(RIBBON, true, 4, r * 0.3f, 0.001f, 0, 0);
    }

    /** Water thrown up in a ring: a thin wall that leans out and falls. */
    private static void crown(MagicMesh m, float x, float z, float r, float high, float u, int sides) {
        if (u <= 0 || u >= 1) return;
        float up = 4 * u * (1 - u) * high, out = r * (0.35f + 0.65f * ease(u)), on = 1 - u * u;
        for (int k = 0; k < 2; k++) {                                            // a clear sheet, and the light in it
            m.ring(0, out * 0.86f, alpha(BLUE, 0.10f * on)); m.ring(up * 0.45f, out * 0.96f, alpha(k == 0 ? BLUE : PALE, 0.42f * on)); m.ring(up * 0.85f, out * 1.15f, alpha(PALE, 0.50f * on)); m.ring(up, out * 1.30f, alpha(SILVER, 0));
            m.turned(FLAME, k == 1, x, 0.03f, z, 0, 1, 0, sides, 3, 0.55f, -u * 0.5f, 0.17f * k, 0, EVEN);
        }
        for (int i = 0; i < sides; i++) {                                        // its rim breaks up into beads
            float a = TAU * (i + 0.6f * rnd(i, 51)) / sides, h = up * (0.80f + 0.35f * rnd(i, 52)), w = out * (1.16f + 0.10f * rnd(i, 53)), s = Math.min(0.10f, 0.12f * high);
            m.streak(LICK, i % 2 == 0, x + cos(a) * w, 0.03f + h, z + sin(a) * w, cos(a) * s * 0.7f, s * 1.6f * (1 - 1.6f * u), sin(a) * s * 0.7f, s * 0.7f, alpha(PALE, 0.7f * on), alpha(SILVER, on));
        }
    }

    /** Drops flung out of a place and falling again, {@code u} ticks after the splash. */
    private static void spray(MagicMesh m, float x, float y, float z, int n, float wide, float high, float u, int salt) {
        if (u <= 0) return;
        for (int i = 0; i < n; i++) {
            float a = i * 2.4f + salt, v = wide * (0.5f + 0.5f * rnd(i, salt)), w = high * (0.55f + 0.45f * rnd(i, salt + 1)), g = 0.075f, h = y + w * u - 0.5f * g * u * u;
            if (h < 0.03f) { float hit = (w + (float) Math.sqrt(w * w + 2 * g * y)) / g; ripple(m, x + cos(a) * v * hit, z + sin(a) * v * hit, 0.34f, (u - hit) / 7, PALE); continue; }
            float vy = w - g * u;
            m.streak(LICK, i % 2 == 0, x + cos(a) * v * u, h, z + sin(a) * v * u, cos(a) * v * 1.6f, vy * 1.6f, sin(a) * v * 1.6f, 0.075f, alpha(BLUE, 0.8f), alpha(i % 2 == 0 ? SILVER : PALE, 1));
        }
    }

    /** What water mirrors where its surface looks along n: the dark ground, a white rim of sky, blue above; and a hard shine. */
    private static int mirror(MagicMesh m, float x, float y, float z, float nx, float ny, float nz) {
        float k = clamp(0.5f + 0.5f * ny) * 8; int i = Math.min(7, (int) k), c = blend(MIRROR[i], MIRROR[i + 1], k - i);
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, l = Math.max(1e-4f, FlowParts.len(vx, vy, vz)); vx /= l; vy /= l; vz /= l; float rim = 1 - Math.abs(nx * vx + ny * vy + nz * vz); vx += 0.36f; vy += 0.86f; vz += 0.36f; l = Math.max(1e-4f, FlowParts.len(vx, vy, vz));
        float s = Math.max(0, (nx * vx + ny * vy + nz * vz) / l); s *= s; s *= s; s *= s; s *= s;
        return blend(blend(c, 0xFFE9F6FF, 0.55f * rim * rim), 0xFFFFFFFF, s) | 0xFF000000;
    }
    /** A rope of water through the first n points of X, Y, Z with the half widths W (FlowWet.rope with a mirror for a skin). */
    private static void stream(MagicMesh m, int n, int sides) {
        float px = 0.31f, py = 0.2f, pz = 0.93f; sides = m.some(sides, 4);
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, FlowParts.len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, FlowParts.len(px, py, pz)); px /= l; py /= l; pz /= l; float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px, lean = l < 1e-4f ? 0 : (W[a] - W[b]) / Math.max(0.05f, 0.05f + FlowParts.len(X[b] - X[a], Y[b] - Y[a], Z[b] - Z[a]));
            for (int s = 0; s <= sides; s++) { float g = TAU * s / sides, c = cos(g), e = sin(g), nx = px * c + qx * e, ny = py * c + qy * e, nz = pz * c + qz * e, x = X[i] + nx * W[i], y = Y[i] + ny * W[i], z = Z[i] + nz * W[i]; m.node(x, y, z, 0.4f, 0.4f, mirror(m, x, y, z, nx + dx * lean, ny + dy * lean, nz + dz * lean)); }
        }
        m.net(MOON, false, sides + 1);
    }
    /** Light that runs over the rope laid last: a thin net of it on the side you look at. */
    private static void glint(MagicMesh m, int n, float repeat, float scroll, float on) {
        for (int i = 0; i < n; i++) { float ex = m.eye(0) - X[i], ey = m.eye(1) - Y[i], ez = m.eye(2) - Z[i], k = W[i] * 1.03f / Math.max(0.1f, FlowParts.len(ex, ey, ez)); m.point(X[i] + ex * k, Y[i] + ey * k, Z[i] + ez * k, W[i] * 0.86f, alpha(i % 2 == 0 ? PALE : BLUE, on * smooth(W[i] / 0.05f))); }
        m.ribbon(FLAME, true, repeat, scroll);
    }
    private static void at(int i, float x, float y, float z, float w) { X[i] = x; Y[i] = y; Z[i] = z; W[i] = w; }

    // ------------------------------------------------------------------ Fogline Shot
    private static final float FX = -0.054f, FY = 1.207f, FZ = 1.21f, FAR = 24.6f;

    /** All the fog there is lies down in one line at the height of the eye. One bolt, and the weather opens along it like a cut; for a moment it rains out of it. */
    private static void fogline(MagicMesh m, float t) {
        if (t >= 70) return;
        gather(m, t);
        sight(m, t);
        cut(m, t);
        float u = (t - 25) / 1.8f;                                               // the bolt
        if (u > 0 && u < 2.2f) {
            float z = mix(FZ, FAR, clamp(u)), z0 = mix(FZ, FAR, clamp(u - 0.95f)), on = 1 - smooth((u - 1.1f) / 1.1f);
m.streak(SOFT, true, FX, FY, z0, 0, 0, z - z0 + 0.5f, 0.75f, alpha(BLUE, 0.8f * on), alpha(PALE, 0.9f * on));
            for (int q = 0; q <= 14; q++) { float s = q / 14f; m.point(FX, FY, mix(z0, z, s), 0.02f + 0.15f * sin(PI * (float) Math.pow(s, 2.2f)), alpha(SILVER, on * smooth(s * 1.6f))); }      // the bolt: a lance of light, thin at both ends
            m.ribbon(SOFT, true, 0, 0.5f);
            m.sprite(SPARK, true, FX, FY, z, 1.5f * on, 0, alpha(SILVER, on)); m.light(FX, FY, z, 0.9f, PALE, on);
        }
        float hit = clamp((t - 25) / 7);                                          // the string: a ring of mist blown off the muzzle
        if (hit > 0 && hit < 1) { m.light(FX, FY, FZ + 0.2f, 0.9f * (1 - hit), PALE, 1 - hit); m.wave(FX, FY, FZ + 0.6f, 0, 0, 1, 2.1f, hit, PALE); }
    }

    /** Long strands of fog over the whole field sink into the one line. */
    private static void gather(MagicMesh m, float t) {
        float leave = 1 - smooth((t - 25) / 3);
        if (leave <= 0) return;
        for (int i = 0, n = m.some(44, 18); i < n; i++) {                        // the heaps
            float s = (i + 0.5f) / n, g = smooth((t - 3 - 6 * rnd(i, 1)) / 14), w = 1 - g, a = i * 2.4f + 0.05f * t, r = (1.6f + 2.7f * rnd(i, 2)) * w, z = 1.8f + 22 * frac(s * 7.03f) + 0.03f * t;
            float on = smooth((t - 1.5f * rnd(i, 3)) / 5) * smooth(w * 2.6f), big = 0.3f + (1.6f + 1.2f * rnd(i, 4)) * w;
            fog(m, FX + cos(a) * r, Math.max(0.62f * big, FY + sin(a) * r * 0.55f), z, big, i % 3 == 0 ? DIM : FOG, 0.60f * on);
        }
        for (int i = 0, n = m.some(20, 10); i < n; i++) {
            float g = smooth((t - 2 - 7 * rnd(i, 5)) / (13 + 3 * rnd(i, 6))), w = 1 - g, a = i * 2.4f + 0.07f * t + 2.2f * g, r = (1.1f + 2.9f * rnd(i, 7)) * w, z0 = 1.6f + 13 * rnd(i, 8), l = mix(7, FAR - z0, g * 0.6f), on = smooth((t - 2 * rnd(i, 9)) / 6) * leave * (0.35f + 0.65f * w) * smooth((26 - t) / 6);
            float lx = 0, ly = 0, lz = 0;
            for (int q = 0; q <= 16; q++) {
                float k = q / 16f, z = z0 + l * k, b = a + 0.55f * sin(k * 5 + i) * w, wave = 0.35f * sin(z * 0.9f - t * 0.16f + i * 2) * w;
                float px = FX + cos(b) * r, py = Math.max(0.12f, FY + (sin(b) * r + wave) * 0.6f), ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - z, gx = px - lx, gy = py - ly, gz = z - lz, cx = gy * ez - gz * ey, cy = gz * ex - gx * ez, cz = gx * ey - gy * ex, seen = smooth((float) Math.sqrt((cx * cx + cy * cy + cz * cz) / ((ex * ex + ey * ey + ez * ez) * (gx * gx + gy * gy + gz * gz) + 1e-4f)) * 3.2f - (i % 3 == 0 ? 0.6f : 1.5f)); lx = px; ly = py; lz = z;      // a band seen along its length is only a hook: it goes
                m.point(px, py, z, (i % 3 == 0 ? 0.02f + 0.08f * w : 0.05f + (0.55f + 0.45f * rnd(i, 10)) * w) * sin(PI * clamp(0.08f + 0.84f * k)), alpha(i % 3 == 0 ? PALE : i % 3 == 1 ? 0xFFD3DEE8 : FOG, on * seen * sin(PI * k) * (i % 3 == 0 ? 0.7f : 0.62f)));
            }
            m.ribbon(i % 3 == 0 ? RIBBON : SOFT, i % 3 == 0, i % 3 == 0 ? 2 : 0, i % 3 == 0 ? -t * 0.03f : 0.5f);
        }
        float line = smooth((t - 9) / 12), hush = smooth((t - 19) / 3);               // the line itself: it writes itself from both ends, trembles, and is still
        if (line <= 0) return;
        for (int k = 0; k < 2; k++) {
            for (int q = 0; q <= 40; q++) {
                float s = q / 40f, z = mix(FZ + 0.15f, FAR, s), on = clamp((line * 0.62f - Math.min(s, 1 - s)) * 7) * leave;
                m.point(FX, FY + 0.05f * (1 - hush) * sin(z * 2.1f + t * 1.3f), z, k == 0 ? 0.13f - 0.06f * hush : 0.028f + 0.012f * hush, alpha(k == 0 ? BLUE : SILVER, on * (k == 0 ? 0.55f : 1)));
            }
            m.ribbon(k == 0 ? SOFT : RIBBON, true, k == 0 ? 0 : 8, k == 0 ? 0.5f : t * 0.05f);
        }
        for (int i = 0, n = m.some(16, 6); i < n; i++) {                         // pearls run down it into the bow
            float v = frac(rnd(i, 11) + t * 0.035f), z = mix(FAR, FZ, v);
            m.streak(SPARK, true, FX, FY, z, 0, 0, -0.9f, 0.10f, 0, alpha(SILVER, line * leave * sin(PI * v)));
        }
        m.light(FX, FY, FZ + 0.1f, 0.15f + 0.35f * line, PALE, line * leave);
    }

    /** The rain sign round the muzzle and the ring they aim through: it closes until it is as small as an eye. */
    private static void sight(MagicMesh m, float t) {
        float blown = clamp((t - 25.5f) / 11), on = 1 - blown;
        if (blown >= 1) return;
        m.sigil(SIGN_MISTWALKER, FX, FY, FZ + 0.35f, 0, 0, 1, 1.12f + 0.5f * blown, 0.028f * t, 0.20f, clamp((t - 1) / 17), blown, BLUE, SILVER);
        float close = smooth((t - 12) / 11), r = mix(1.75f, 0.42f, close) + 2.2f * ease(blown), draw = clamp((t - 7) / 8), a = -0.05f * t, z = FZ + 1.15f + 0.9f * close;
        hoop(m, RIBBON, FX, FY, z, r, 0.036f, a, draw, 36, alpha(SILVER, on)); hoop(m, SOFT, FX, FY, z, r, 0.15f, a, draw, 24, alpha(BLUE, 0.45f * on));
        for (int k = 0; k < 4; k++) {                                            // its four hairs point inward
            float g = a + TAU * k / 4, w = clamp(draw * 4 - k) * (0.30f + 0.25f * (1 - close)) ;
            m.streak(RIBBON, true, FX + cos(g) * r, FY + sin(g) * r, z, -cos(g) * w, -sin(g) * w, 0, 0.035f, alpha(PALE, on * draw), alpha(SILVER, on * draw));
        }
        for (int k = 0; k < 3; k++) {                                            // three drops hang from it and go round the other way
            float g = 0.09f * t + TAU * k / 3, w = r + 0.30f; m.streak(LICK, true, FX + cos(g) * (w + 0.13f), FY + sin(g) * (w + 0.13f), z, -cos(g) * 0.26f, -sin(g) * 0.26f, 0, 0.09f, alpha(BLUE, draw * on), alpha(SILVER, draw * on));
        }
    }

    private static final float CX = 0.74f, CY = 0.67f, LIFT = 0.62f;
    /** How far the cut is open at a place of it (0..1 along the line). */
    private static float open(float s, float t) {
        float o = ease((t - 26 - 1.4f * s) / 9) * (1 - smooth((t - 50 - 3 * s) / 12));
        return o * (float) Math.pow(Math.max(0, sin(PI * (float) Math.pow(clamp(s), 0.8f))), 0.85f) * (1.28f + 0.09f * sin(s * 13 + 0.10f * t) + 0.05f * sin(s * 23 - 0.07f * t));
    }

    /** The weather split lengthwise: two lips of fog roll back, behind them hangs another, darker sky, and its rain falls out. The cut leans over, so that it is an open thing from every side. */
    private static void cut(MagicMesh m, float t) {
        if (t <= 26) return;
        float end = 1 - smooth((t - 56) / 12), z0 = 2.4f, l = FAR - z0;
        int n = m.some(30, 16);
        for (int k = 0; k < 2; k++) {                                            // the sky behind it
            for (int i = 0; i <= n; i++) {
                float s = i / (float) n, o = open(s, t), z = z0 + l * s, on = clamp(o * 2.2f) * end, mid = FY + LIFT * o;
                for (int j = 0; j < 5; j++) { float h = (j - 2) / 2f, deep = 0.17f * o * (1 - h * h); m.node(FX + CX * o * h - CY * deep, mid + CY * o * h + CX * deep, z, k == 0 ? z / 7 - t * 0.006f : z * 1.15f, k == 0 ? 0.5f + 0.40f * h : 0.4f * h * o + t * 0.09f, alpha(k == 0 ? blend(DEEP, BLUE, 0.35f + 0.3f * h) : PALE, on * (k == 0 ? 0.94f - 0.30f * h * h : 0.20f * (1 - 0.8f * h * h)))); }
            }
            m.net(k == 0 ? MILKY : STREAK, k == 1, 5);
        }
        for (int side = -1; side <= 1; side += 2) for (int k = 0; k < 3; k++) {  // the lips: rolled fog, a fringe that curls away, a silver edge
            for (int i = 0; i <= 36; i++) {
                float s = i / 36f, o = open(s, t), z = z0 + l * s, out = o + (k == 1 ? 0.20f + 0.12f * sin(z * 0.75f - t * 0.12f * side) + 0.25f * smooth((t - 48) / 10) : 0), roll = k == 1 ? 0.10f * sin(z * 0.95f + t * 0.14f) : 0, on = clamp(o * 3) * end * clamp(Math.min(s, 1 - s) * 14);
                m.point(FX + CX * out * side - CY * roll, FY + LIFT * o + CY * out * side + CX * roll, z, k == 0 ? 0.10f + 0.24f * o : k == 1 ? 0.07f + 0.13f * o : 0.030f, alpha(k == 0 ? FOG : k == 1 ? PALE : SILVER, on * (k == 0 ? 0.52f : k == 1 ? 0.30f * (1 - smooth((t - 48) / 7)) : 0.85f)));
            }
            m.ribbon(RIBBON, k == 2, k == 2 ? 9 : 7, side * t * (0.02f + 0.02f * k));
        }
        for (int i = 0, d = m.some(34, 14); i < d; i++) {                        // the fog heaped up on both lips drifts along them
            float s = 0.05f + 0.90f * frac((i + 0.5f) / d + 0.0011f * t), o = open(s, t), side = i % 2 == 0 ? 1 : -1, out = o + 0.10f + 0.05f * sin(t * 0.09f + i * 2);
            if (o > 0.15f) fog(m, FX + CX * out * side, FY + LIFT * o + CY * out * side, z0 + l * s, (0.45f + 0.40f * rnd(i, 34)) * (0.4f + 0.6f * o), i % 3 == 0 ? DIM : FOG, 0.62f * end * smooth(o * 1.6f - 0.2f));
        }
        for (int i = 0, d = m.some(110, 36); i < d; i++) {                        // its rain
            float s = 0.04f + 0.92f * rnd(i, 21), o = open(s, t), v = t * (0.085f + 0.03f * rnd(i, 22)) + rnd(i, 23), p = frac(v), turn = (float) Math.floor(v), h = 2 * rnd(i, 24 + (int) turn % 7) - 1, z = z0 + l * s;
            float x = FX + CX * h * o * 0.85f, top = FY + LIFT * o + CY * h * o * 0.85f, on = clamp(o * 2 - 0.35f) * end;
            if (on <= 0) continue;
            float fall = p / 0.62f;
            if (fall < 1) { float y = top * (1 - fall * fall); rain(m, x, y, z, 0, -0.24f - 0.70f * fall * Math.min(1, top), 0, 0.026f, on * clamp(fall * 5), i % 4 != 0); }
            else ripple(m, x, z, 0.34f + 0.22f * rnd(i, 25), (p - 0.62f) / 0.38f, i % 3 == 0 ? SILVER : PALE);
        }
        for (int i = 0, d = m.some(14, 6); i < d; i++) {                         // when it closes the fog goes up
            float q = clamp((t - 46 - 6 * rnd(i, 31)) / 15); if (q <= 0 || q >= 1) continue;
            fog(m, FX + (rnd(i, 32) - 0.5f) * 2.6f, FY + 0.2f + 2.1f * q, z0 + l * (i + rnd(i, 33)) / d, 0.8f + 0.7f * rnd(i, 35) + 1.5f * q, i % 3 == 0 ? DIM : FOG, 0.34f * sin(PI * q));
        }
    }

    // ------------------------------------------------------------------ Rain-Soaked Bolt
    private static final float BY = 1.517f, WAVE = 1.8f;
    /** Where the crossbow is on its way to the shoulder, ticks 0 to 5 (effects/rain_bolt.py): the middle of the grip, then what a hundred units up, ahead and to its side are. */
    private static final float[][] HELD = {
        {-0.119f, 1.218f, 0.331f, 0.065f, 1.517f, 0.231f, 0.418f, -0.240f, 1.458f, 1.476f, 0.001f, -0.423f}, {-0.102f, 1.230f, 0.333f, 0.050f, 1.522f, 0.196f, 0.355f, -0.203f, 1.480f, 1.493f, -0.003f, -0.359f},
        {-0.081f, 1.341f, 0.345f, 0.024f, 1.531f, 0.118f, 0.213f, -0.120f, 1.516f, 1.521f, -0.008f, -0.214f}, {-0.064f, 1.425f, 0.333f, 0.006f, 1.535f, 0.037f, 0.067f, -0.037f, 1.534f, 1.534f, -0.004f, -0.067f},
        {-0.054f, 1.413f, 0.331f, 0f, 1.536f, 0f, 0f, 0f, 1.536f, 1.536f, 0f, 0f}, {-0.054f, 1.413f, 0.331f, 0f, 1.536f, 0f, 0f, 0f, 1.536f, 1.536f, 0f, 0f}};
    /** The curve of one limb of the bow, from its horn to the stock: up, ahead, to the side. */
    private static final float[] LIMB = {7.8f, 40, 37, 8.0f, 41.5f, 31, 7.4f, 44.5f, 24, 6.6f, 46.2f, 16, 6.8f, 46.6f, 9, 8.2f, 46, 3.4f, 8.4f, 47, 0};
    private static final float[] on = new float[3];

    /** A place on the crossbow at tick t, in blocks, into {@link #on}. */
    private static void held(float t, float up, float ahead, float side) {
        int i = (int) Math.max(0, Math.min(4, t)); float k = clamp(t - i); float[] a = HELD[i], b = HELD[i + 1];
        for (int q = 0; q < 3; q++) on[q] = mix(a[q], b[q], k) + 0.01f * (up * mix(a[3 + q], b[3 + q], k) + ahead * mix(a[6 + q], b[6 + q], k) + side * mix(a[9 + q], b[9 + q], k));
    }

    /** The rain on the bow runs down both limbs and out along the bolt, and gathers at its point in one heavy drop. The shot tears it open; the bolt drags the water behind it, one thick shining rope that ties itself off into drops, and they fall. */
    private static void rainBolt(MagicMesh m, float t) {
        if (t >= 32) return;
        if (t <= 5) { load(m, t); return; }
        float front = 18 * clamp((t - 5) / 2.1f), melt = smooth((t - 10) / 7), broke = t - 17.4f, on = 1 - clamp((t - 7.4f) / 2.5f);
        float burst = (t - 5) / 7;                                                // the drop is torn open: fingers of water fly forward and out, thin away and fall
        if (burst < 1) for (int k = 0; k < 9; k++) {
            float a = TAU * (k + 0.5f * rnd(k, 51)) / 9, v = 0.10f + 0.07f * rnd(k, 52), z = 0.10f + 0.16f * rnd(k, 53), c = cos(a), e = sin(a);
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 4; i >= 0; i--) { float u = (t - 5) * (0.45f + 0.55f * i / 4f), d = v * u * (1 - 0.045f * u); m.point(FX + c * d, BY + e * d - 0.012f * u * u, FZ + 0.1f + z * u, (pass == 0 ? 0.13f : 0.09f) * (float) Math.sqrt(1 - burst), alpha(pass == 0 ? blend(BLUE, PALE, 0.4f) : SILVER, pass == 0 ? 0.95f : 0.75f)); }
                m.ribbon(LICK, pass == 1, 1, 0);
            }
        }
        if (broke < 0) for (int part = 0; part < 2; part++) {                    // the rope of water, in two lengths: eight rings to a bead, so its necks close exactly
            for (int i = 0; i <= 37; i++) {
                float z = 9 * part + 9f * i / 37, age = t - 5 - 2.1f * z / 18, tail = 0.06f + 0.94f * smooth((z - 2.2f * clamp((t - 8) / 6)) / 2.6f), head = clamp((18 - z) / 1.3f), swell = age <= 0 ? 0 : 0.05f + 0.15f * ease(age / 6);
                float wild = 0.82f + 0.24f * sin(z * 2.3f - t * 0.75f) + 0.20f * sin(z * 5.1f + t * 0.5f) + 0.10f * sin(z * 8.3f - t), sag = 0.10f * melt * sin(z * 0.9f + 1) + 0.035f * sin(z * 1.4f - t * 0.6f) * clamp(age / 3);
                at(i, FX + 0.05f * sin(z * 1.1f + t * 0.45f) * clamp(age / 3), BY - sag, FZ + 0.3f + Math.min(z, front), Math.max(0.003f, swell * tail * (float) Math.sqrt(head) * mix(wild, 1.30f * Math.abs(sin(PI * z / WAVE)), melt)));
            }
            stream(m, 38, 8); glint(m, 38, 5, -t * 0.09f, 0.42f);
        }
        for (int i = 0, n = m.some(26, 10); i < n && t < 17; i++) {              // drops it loses on the way
            float z = 0.6f + 17 * rnd(i, 31), u = t - 5 - 2.1f * z / 18 - 2.5f * rnd(i, 34); if (u <= 0) continue;
            float a = i * 2.4f, v = 0.045f + 0.05f * rnd(i, 32), y = BY + (0.05f + 0.05f * sin(a)) * u - 0.020f * u * u; if (y < 0.05f) { if (y > -0.5f) ripple(m, FX + cos(a) * v * u, FZ + z, 0.26f, (0.05f - y) / 0.55f, PALE); continue; }
            m.streak(LICK, true, FX + cos(a) * v * u, y, FZ + z + 0.10f * u, cos(a) * v, 0.05f - 0.04f * u, 0.20f, 0.05f, alpha(BLUE, 0.8f), alpha(SILVER, 1));
        }
        for (int i = 0, n = m.some(12, 6); i < n && t < 16; i++) { float z = 18 * (i + 0.5f) / n, u = t - 5 - 2.1f * z / 18; if (u > 0) fog(m, FX, BY, FZ + z, 0.35f + 0.06f * u, FOG, 0.34f * (1 - smooth(u / 9))); }     // fine spray hangs along it
        if (t < 10) { m.streak(SOFT, true, FX, BY, FZ + front * 0.55f, 0, 0, front * 0.45f + 0.4f, 0.34f, alpha(BLUE, 0), alpha(PALE, on)); if (t < 7.4f) { shaft(m, FX, BY + 0.01f, FZ + 0.35f + front, 0, 0, 1, 1); m.sprite(SPARK, true, FX, BY, FZ + 0.5f + front, 0.7f * on, 0, alpha(SILVER, on)); } }
        for (int i = 0; i < 10; i++) {                                           // the row of drops falls, the first ones first
            float z = FZ + 0.3f + WAVE * (i + 0.5f), u = broke - 0.18f * i, r = 0.19f + 0.09f * rnd(i, 9);
            if (broke < 0) break;
            float y = BY - 0.055f * Math.max(0, u) * Math.max(0, u);
            if (y > 0.1f) blob(m, FX, y, z, r * (1 + 0.10f * sin(u * 1.6f + i) * clamp(1 - u * 0.12f)));
            else { float late = u - (float) Math.sqrt((BY - 0.1f) / 0.055f); ripple(m, FX, z, 0.72f, late / 6.5f, SILVER); if (late < 4) crown(m, FX, z, 0.26f, 0.36f, late / 4, 6); }
        }
    }

    /** A bolt with its point at a place. */
    private static void shaft(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float size) {
        if (size <= 0) return;
        at(0, x - 0.62f * dx, y - 0.62f * dy, z - 0.62f * dz, 0.016f * size); at(1, x - 0.16f * dx, y - 0.16f * dy, z - 0.16f * dz, 0.016f * size); FlowParts.stem(m, 2, 4, 0xFF4A3024, 0xFFC19A72, 0, 0, 0);
        at(0, x - 0.20f * dx, y - 0.20f * dy, z - 0.20f * dz, 0.012f * size); at(1, x - 0.14f * dx, y - 0.14f * dy, z - 0.14f * dz, 0.045f * size); at(2, x, y, z, 0.002f * size); FlowParts.stem(m, 3, 4, 0xFF57637C, 0xFFDFE8F4, 0, 0, 0);
    }

    private static void load(MagicMesh m, float t) {
        float run = clamp(t / 2.0f), out = clamp((t - 1.3f) / 1.5f), grow = smooth((t - 1.6f) / 3.2f), gone = clamp((t - 5) / 0.4f);
        held(t, 8.2f, 60, 0); float px = on[0], py = on[1], pz = on[2]; held(t, 8.2f, 20, 0); float l = (float) Math.sqrt((px - on[0]) * (px - on[0]) + (py - on[1]) * (py - on[1]) + (pz - on[2]) * (pz - on[2])); shaft(m, px, py, pz, (px - on[0]) / l, (py - on[1]) / l, (pz - on[2]) / l, smooth(t / 0.8f));
        if (gone < 1) {
            for (int s = -1; s <= 1; s += 2) {                                   // down both limbs
                for (int i = 0; i < 13; i++) { float k = 6 * run * i / 12f; int a = Math.min(5, (int) k); float q = k - a; a *= 3; held(t, mix(LIMB[a], LIMB[a + 3], q), mix(LIMB[a + 1], LIMB[a + 4], q), s * mix(LIMB[a + 2], LIMB[a + 5], q)); float wave = 0.5f + 0.5f * sin(i * 1.5f - t * 3.2f + s); at(i, on[0], on[1], on[2], (i == 0 ? 0.004f : i == 12 ? 0.034f * (1 - out) + 0.018f : 0.013f + 0.020f * wave) * (1 - 0.7f * gone)); }
                if (run > 0.02f) stream(m, 13, 5);
                for (int i = 0; i < 5; i++) {                                    // it drips from the bow
                    float v = t * 0.55f - 0.25f - 0.33f * i - 0.1f * s, f = v < 0 ? -1 : v % 1.6f; if (f < 0 || f > 1) continue; int a = (1 + (i * 2 + (s > 0 ? 1 : 0)) % 5) * 3; held(t, LIMB[a] - 9, LIMB[a + 1], s * LIMB[a + 2]); float y = on[1] * (1 - f * f); m.streak(LICK, true, on[0], y + 0.05f, on[2], 0, -0.07f - 0.20f * f, 0, 0.032f, alpha(BLUE, 0.9f), alpha(SILVER, 1)); }
            }
            if (out > 0.02f) { for (int i = 0; i < 6; i++) { float k = out * i / 5; held(t, mix(8.4f, 8.6f, k), mix(47, 60, k), 0); at(i, on[0], on[1], on[2], 0.026f + 0.012f * sin(i * 2 - t * 3)); } stream(m, 6, 5); }
        }
        if (grow > 0) { float r = (0.03f + 0.17f * grow) * (1 - gone), shake = 0.018f * grow * sin(t * 5); bead(m, px + shake, py - 0.6f * r, pz + 0.04f, 0, 0, 1, r, 0, 0.10f * grow * sin(t * 4), 1); m.halo(px, py, pz, 0.3f, 0.55f * grow, alpha(BLUE, 0.35f * (1 - gone))); }
        for (int i = 0; i < 12; i++) { float v = t * 0.42f + rnd(i, 41), p = v - (float) Math.floor(v), a = i * 2.4f, r = 0.75f * (float) Math.sqrt(rnd(i, 42)); rain(m, px + cos(a) * r, py + 1.5f * (1 - p), pz - 0.35f + sin(a) * r, 0, -0.28f, 0, 0.016f, smooth(t) * clamp(p * 5) * clamp((1 - p) * 5) * (1 - gone), true); }     // it rains on this one place
    }


    // ------------------------------------------------------------------ Fog Bank
    private static final int SHELL = 72, INNER = 30, PUFFS = SHELL + INNER;
    private static final float[] puff = new float[PUFFS * 6];
    private static final int[] order = new int[PUFFS];

    /** They breathe in, and breathe out fog: it pours from the scarf to the ground, rolls over the grass to the spot and heaps up there, higher than a man. It lies in thick heads round everyone in it (never through them, so no edge is seen on a body) and turns slowly; a few dim lights are lost in it. */
    private static void fogBank(MagicMesh m, float t) {
        if (t >= 62) return;
        final float Z = 8;
        breath(m, t);
        float go = smooth((t - 43) / 18);
        m.hold(Z);
        int n = m.some(SHELL, 30), all = n + m.some(INNER, 10);
        for (int i = 0; i < all; i++) {
            boolean shell = i < n; float q = shell ? (i + 0.5f) / n : (i - n + 0.5f) / (all - n), a = i * 2.4f + t * (shell ? 0.009f : -0.014f), x, z, high, big, low = 1 - q;
            if (shell) { big = 1.25f + 0.55f * rnd(i, 3); float up = 0.05f + 1.3f * q * q, d = 4.3f * cos(Math.min(1.5f, up)) + 0.35f * rnd(i, 2); x = cos(a) * d; z = sin(a) * d; high = 0.75f + 1.75f * sin(up) + 0.35f * rnd(i, 7); }      // heads of fog over a dome
            else { float d = 3.2f * (float) Math.sqrt(q); big = 2.0f; x = cos(a) * d; z = sin(a) * d; high = 1.0f + 1.1f * rnd(i, 2); }                                                                                                // the haze inside: large and faint
            float late = 6.2f + 4.6f * clamp((z + 4.2f) / 8.4f) + 2.0f * (high / 3.3f) + 1.0f * rnd(i, 1), in = ease((t - late) / 6.5f), roll = 1 - in;                                                                                 // the near side first: it comes from them
            x *= 0.45f + 0.55f * in; z = mix(Math.min(z, -3.2f), z, in); high = mix(0.55f * big, high, smooth(in * 1.15f)) + 0.09f * sin(t * 0.10f + i) - 0.9f * go * (high > 1.6f ? 1 : 0.3f);
            x *= 1 + 0.30f * go; z *= 1 + 0.30f * go;
            int p = i * 6; puff[p] = x; puff[p + 1] = Math.max(0.55f * big, high); puff[p + 2] = Z + z; puff[p + 3] = big * (0.55f + 0.45f * in) * (1 + 0.25f * go); puff[p + 4] = smooth((t - late + 1.5f) / 4) * (1 - smooth(go * 1.6f - 0.6f * rnd(i, 4)));
            float ex = m.eye(0) - x, ey = m.eye(1) - puff[p + 1], ez = m.eye(2) - Z - z; puff[p + 5] = ex * ex + ey * ey + ez * ez;
            int k = i; while (k > 0 && puff[order[k - 1] * 6 + 5] < puff[p + 5]) { order[k] = order[k - 1]; k--; } order[k] = i;                       // far to near
        }
        for (int i = 0; i < 18; i++) {                                           // the layer that lies on the ground
            float a = i * 2.4f - 0.012f * t, d = 4.6f * (float) Math.sqrt((i + 0.5f) / 18), z = sin(a) * d, late = 5.5f + 4.5f * clamp((z + 4.4f) / 8.8f), in = ease((t - late) / 6);
            m.sign(SOFT, false, cos(a) * d * (0.4f + 0.6f * in), 0.08f + 0.05f * i, Z + mix(-4, z, in), 0, 1, 0, 2.9f, i, alpha(i % 2 == 0 ? DIM : FOG, 0.62f * smooth((t - late) / 4) * (1 - go)));
        }
        for (int i = 0; i < 14; i++) { float a = i * 0.45f + 0.006f * t, late = 6 + 5 * (0.5f + 0.5f * sin(a)), in = ease((t - late) / 8), d = 3.4f + 2.2f * in + 0.5f * rnd(i, 26); m.sign(SOFT, false, cos(a) * d, 0.10f + 0.03f * i, Z + sin(a) * d, 0, 1, 0, 2.5f, i, alpha(i % 2 == 0 ? DIM : FOG, 0.60f * in * (1 - go))); }      // its skirt creeps out over the grass
        float mx = m.eye(0), my = m.eye(1) - 1.2f, mz = m.eye(2) - Z, mid = (float) Math.sqrt(mx * mx + my * my + mz * mz);                 // once it stands it thins, most on the side of who looks on: what is in it stays to be seen
        for (int j = 0; j < all; j++) {
            int i = order[j], p = i * 6; float y = puff[p + 1], on = puff[p + 4] * mix(1, mix(0.46f, 0.80f, smooth(((float) Math.sqrt(puff[p + 5]) - mid + 2) / 4)), smooth((t - 14) / 9)), lit = clamp((y - 0.5f) / 2.6f);
            int c = blend(blend(0xFF96A5B5, FOG, lit * 1.5f), 0xFFEAF1F7, clamp(lit * 1.5f - 0.5f) * (0.45f + 0.55f * rnd(i, 8)));
            if (i >= n) { fog(m, puff[p], y, puff[p + 2], puff[p + 3], c, 0.34f * on); continue; }
            
            m.sprite(CLOUD, false, puff[p], y, puff[p + 2], puff[p + 3] * 1.12f, i * 1.7f + 0.012f * t * (i % 2 == 0 ? 1 : -1), alpha(c, 0.50f * on * smooth((y - 0.35f) / 0.7f)));
            m.facing(puff[p], y, puff[p + 2], f); fog(m, puff[p] + f[0] * 0.3f, y - 0.10f, puff[p + 2] + f[2] * 0.3f, puff[p + 3] * 1.55f, blend(c, FOG, 0.45f), 0.27f * on);     // and a soft veil before it, so no head has a rim
        }
        for (int k = 0; k < 7; k++) {                                            // slow bands turn in it
            float r = 1.4f + 0.55f * k, y = 0.45f + 0.24f * ((k * 3) % 7), a = k * 2.1f + t * (0.034f - 0.003f * k), on = smooth((t - 13 - k) / 8) * (1 - go);
            for (int q = 0; q <= 12; q++) { float s = q / 12f, g = a + 2.3f * s, w = r + 0.25f * sin(s * 5 + k); float ex = m.eye(0) - cos(g) * w, ez = m.eye(2) - Z - sin(g) * w, flat = Math.abs(ex * cos(g) + ez * sin(g)) / (float) Math.sqrt(ex * ex + ez * ez + 0.01f); m.point(cos(g) * w, y + 0.16f * sin(s * 6 + t * 0.07f + k), Z + sin(g) * w, 0.30f + 0.55f * sin(PI * s), alpha(k % 2 == 0 ? 0xFFD3DEE8 : DIM, 0.38f * on * smooth(flat * 2.2f - 0.3f) * sin(PI * s))); }
            m.blade(SOFT, false, 0, 0.5f, 0, 1, 0);
        }
        for (int k = 0; k < 5; k++) {                                            // lanterns nobody carries
            float a = k * 1.257f + t * 0.022f * (k % 2 == 0 ? 1 : -1), r = 1.2f + 0.65f * k + 0.7f * sin(t * 0.05f + k * 2), y = 0.85f + 0.35f * sin(t * 0.07f + k * 1.7f) + 0.15f * k, on = smooth((t - 15 - 2.5f * k) / 9) * (1 - smooth((t - 45 - k) / 9)) * (0.72f + 0.28f * sin(t * 0.21f + k * 2.3f));
            float lx = cos(a) * r, lz = Z + sin(a) * r; m.facing(lx, y, lz, f); on *= smooth((f[0] * cos(a) + f[2] * sin(a)) * 2 + 0.6f); lx += 1.7f * f[0]; lz += 1.7f * f[2];                                 // held a little before the bodies, so none cuts it
            m.sprite(SOFT, true, lx, y, lz, 1.0f, 0, alpha(k % 2 == 0 ? BLUE : 0xFF8FB7A0, 0.30f * on)); m.sprite(SOFT, true, lx, y, lz, 0.20f, 0, alpha(PALE, 0.30f * on));
        }
        m.hold(-1);
    }

    /** What comes out of the scarf: a thin thread is drawn in first, then the long breath falls, touches the ground and runs ahead, wider and wider. */
    private static void breath(MagicMesh m, float t) {
        final float MX = 0.02f, MY = 1.50f, MZ = 0.42f;
        if (t < 4.5f) for (int i = 0; i < 7; i++) {                              // in
            float v = clamp((t - 0.35f * i) / 2.6f), a = i * 2.4f; if (v <= 0 || v >= 1) continue;
            for (int q = 0; q <= 8; q++) { float k = clamp(v * 1.25f - 0.25f * q / 8f), far = (1 - k) * (1 - k); m.point(MX + 0.9f * cos(a) * far, MY + (0.35f + 0.5f * sin(a)) * far * (1 - 0.4f * far), MZ + 1.35f * far, 0.10f * sin(PI * q / 8f), alpha(0xFFDCE6EE, 0.75f * sin(PI * v) * sin(PI * q / 8f))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        if (t < 3.6f || t > 27) return;
        for (int pass = 0; pass < 2; pass++) for (int i = 0, n = m.some(64, 26); i < n; i++) {      // out; the haze first, so that it always lies behind the heads
            float s = (i + 0.5f) / n, b = 3.8f + 11 * s, v = (t - b) / (8.5f + 3 * rnd(i, 21)); if (v <= 0 || v >= 1) continue;
            float go = 1 - (1 - v) * (1 - v), z = MZ + 5.2f * go, fall = smooth((z - MZ - 0.25f) / 2.3f), wide = 0.10f + 1.5f * smooth((z - 1.4f) / 5), a = i * 2.4f + 1.3f * v, big = 0.13f + 0.62f * smooth((z - MZ) / 2.4f) + 0.45f * smooth((z - 3) / 5);
            float x = MX + cos(a) * wide * (0.5f + 0.5f * rnd(i, 22)), y = mix(MY, 0.52f * big + 0.30f * rnd(i, 23), fall) + 0.10f * sin(a) * (1 - fall), on = smooth(v * 12) * (1 - smooth((v - 0.72f) / 0.28f)) * (1 - smooth((t - 12) / 6));      // gone before the bank thins
            if (pass == 0) fog(m, x, y, z, big * 1.25f, i % 3 == 0 ? DIM : FOG, 0.40f * on);
            else m.sprite(CLOUD, false, x, y, z, big, i + 0.10f * t, alpha(blend(FOG, 0xFFEAF1F7, 0.3f + 0.7f * rnd(i, 24) * (1 - 0.5f * fall)), 0.80f * on));
        }
    }

    // ------------------------------------------------------------------ Curtain of Rain
    /** The ticks the first drops land: on the hat, beside them, on the hat ... */
    private static final float[] FIRST = {1.9f, 3.9f, 5.4f, 6.5f, 7.3f, 7.9f, 8.4f, 8.8f, 9.2f, 9.5f, 9.8f, 10.1f};
    /** One drop falls on the hat. Another. They come faster and faster under a cloud that thickens over one person alone, until it pours round them in a curtain; at the end it is drawn aside. */
    private static void curtain(MagicMesh m, float t) {
        if (t >= 50) return;
        final float TOP = 3.05f, R = 1.34f;
        float part = smooth((t - 33) / 10), gone = smooth((t - 39) / 10), front = clamp((t - 7.8f) / 3.6f), end = 1 - gone;
        for (int i = 0; i < 26; i++) {                                           // the cloud
            float d = R * 1.12f * (float) Math.sqrt((i + 0.4f) / 26), a = i * 2.4f + 0.016f * t, on = smooth((t - 0.22f * i) / 5) * end, big = (0.52f + 0.30f * rnd(i, 1)) * (0.5f + 0.5f * on), y = TOP + 0.20f + 0.20f * rnd(i, 6) * (1.3f - d / R) + 0.05f * sin(t * 0.1f + i);
            fog(m, cos(a) * d, y, sin(a) * d, big * 1.3f, DIM, 0.42f * on); m.sprite(CLOUD, false, cos(a) * d, y, sin(a) * d, big, i * 1.3f + 0.01f * t, alpha(blend(0xFF5E7186, 0xFFD5E0EA, 0.75f * rnd(i, 9)), 0.62f * on));
        }
        for (int i = 0; i < FIRST.length; i++) {                                 // the first drops, each a little sooner after the last
            float u = t - FIRST[i], a = i * 2.4f + 0.7f, d = i % 2 == 0 ? 0.18f + 0.48f * rnd(i, 61) : 0.95f + 0.45f * rnd(i, 61), x = cos(a) * d, z = sin(a) * d, to = i % 2 == 0 ? 2.30f - 0.55f * d : 0.05f, v = (u + 1.9f) / 1.9f;
            if (u <= 0 && v > 0) { float y = mix(TOP + 0.1f, to, v * v), l = 0.05f + 0.26f * v; m.streak(LICK, true, x, y + l, z, 0, -l, 0, 0.055f, alpha(BLUE, 0.7f), alpha(SILVER, 1)); m.sprite(SOFT, true, x, y + 0.03f, z, 0.11f, 0, alpha(PALE, 0.8f)); }
            else if (u > 0 && u < 6) {
                if (i % 2 == 1) { crown(m, x, z, 0.20f, 0.30f, u / 3.5f, 6); ripple(m, x, z, 0.30f, u / 6, alpha(PALE, 0.55f)); }
                else for (int q = 0; q < 6; q++) { float g = q * 1.05f + i, w = d + 0.10f * u * cos(g), y = to + 0.10f * u - 0.028f * u * u; if (u < 4.5f) m.streak(LICK, true, x + cos(g) * 0.075f * u, y, z + sin(g) * 0.075f * u, cos(g) * 0.05f, 0.09f - 0.05f * u, sin(g) * 0.05f, 0.032f, alpha(BLUE, 0.8f), alpha(SILVER, 1)); }
            }
        }
        if (front > 0) for (int k = 0; k < 2; k++) {                             // the sheet of rain: two halves, their folds close up when it parts
            int n = m.some(36, 24) / 2 * 2;
            for (int j = 0; j <= 5; j++) for (int i = 0; i <= n; i++) {
                float c = i / (float) n, q = c <= 0.5f ? c * 2 : 2 - c * 2, side = c <= 0.5f ? 1 : -1, g = PI * mix(q, 0.36f + 0.24f * q, part), h = j < 2 ? j * 0.12f : 0.12f + 0.22f * (j - 1), y = TOP * (1 - h), r = R * (1 + 0.05f * h + (0.018f + 0.075f * part) * sin(c * 88) + 0.02f * sin(c * 25 + t * 0.12f)) + 0.06f * k;
                float on = clamp((front * 1.15f - h) * 6) * end * (1 - 0.72f * part) * (k == 0 ? 0.46f : 0.40f) * smooth(h * 5) * (0.75f + 0.25f * sin(PI * h)) * (0.85f + 0.15f * sin(c * 63 + 2 * k));
                m.node(sin(g) * r * side, y, cos(g) * r, c * 15 + 0.37f * k, y * 0.35f + t * (0.13f + 0.05f * k), alpha(k == 0 ? blend(BLUE, FOG, 0.45f) : PALE, on));
            }
            m.net(STREAK, k == 1, n + 1);
        }
        for (int i = 0, n = m.some(60, 24); i < n; i++) {                        // drops in it, and rings on the ground
            float v = t * 0.105f + rnd(i, 2), p = frac(v), g = PI * mix(rnd(i, 3), 0.36f + 0.24f * rnd(i, 3), part) * (i % 2 == 0 ? 1 : -1), r = R * (0.95f + 0.13f * rnd(i, 4)), on = smooth((t - 8.5f - 3 * rnd(i, 5)) / 2) * end;
            if (p < 0.7f) rain(m, sin(g) * r, TOP * (1 - p / 0.7f), cos(g) * r, 0, -0.42f, 0, 0.022f, on * clamp((p - 0.13f) * 12), i % 5 != 0); else if (t > 9) ripple(m, sin(g) * r, cos(g) * r, 0.36f, (p - 0.7f) / 0.3f, alpha(PALE, on));
        }
        for (int i = 0; i <= 5; i++) { float h = i / 5f; m.ring(0.05f + 1.75f * h, 0.42f + 0.14f * sin(PI * h) + 0.30f * smooth((h - 0.72f) / 0.2f) * (1 - smooth((h - 0.93f) / 0.07f)), alpha(PALE, 0.62f * smooth((t - 9) / 5) * end * sin(PI * clamp(0.1f + 0.8f * h)))); }
        m.turned(FLAME, true, 0, 0, 0, 0, 1, 0, 14, 2, 1.2f, t * 0.03f, t * 0.01f, 0.2f, RIM);                                                     // their outline swims
        for (int i = 0; i < 20; i++) {                                           // the brim: drops run off it all the time, and one whole ring of them when it is pulled down
            float a = TAU * i / 20, u = t - 11 - 0.4f * rnd(i, 7);
            if (u > 0 && u < 16) { float v = 0.085f, y = 1.74f + 0.06f * u - 0.0165f * u * u, r = 0.76f + v * u; if (y > 0.05f) m.streak(LICK, true, cos(a) * r, y, sin(a) * r, cos(a) * 0.13f, 0.12f - 0.07f * u, sin(a) * 0.13f, 0.042f, alpha(BLUE, 0.9f), alpha(SILVER, 1)); else ripple(m, cos(a) * r, sin(a) * r, 0.32f, (u - 12.2f) / 4, PALE); }
            float p = frac(t * 0.06f + rnd(i, 8)) * 1.5f;
            if (i % 2 == 0 && p < 1 && t > 9) m.streak(LICK, true, cos(a + 0.15f) * 0.75f, 1.74f * (1 - p * p), sin(a + 0.15f) * 0.75f, 0, -0.06f - 0.22f * p, 0, 0.038f, alpha(BLUE, 0.7f * end), alpha(SILVER, 0.9f * end * smooth((t - 9) / 3)));
        }
    }

    // ------------------------------------------------------------------ Reed Step
    /** How far they have run after t ticks: the picture runs with them, so what stands on the ground goes back. */
    private static float ran(float t) { float u = clamp((t - 11) / 5); return 0.62f * Math.min(t, 11) + 1.55f * (1 - (1 - u) * (1 - u)); }

    /** The print of a boot, pressed into the ground: water wells up in it ({@code fill}), swells over its edge and becomes a puddle ({@code over}), and dries again ({@code dry}). */
    private static void print(MagicMesh m, float x, float z, float side, float fill, float over, float dry, float t, int salt) {
        if (dry >= 1) return;
        final int rows = m.some(8, 6), across = 4;
        for (int pass = 0; pass < 2; pass++) {                                    // the dark hollow, then the water in it
            float k = pass == 0 ? 1.10f * clamp(fill * 6) : fill * (1 + 0.75f * over) * (1 - dry), h = pass == 0 ? 0.018f : 0.022f + 0.045f * fill * (1 - 0.4f * over) * (1 - dry); if (k <= 0.03f || pass == 0 && over > 0.35f) continue;
            for (int i = 0; i <= rows; i++) for (int j = 0; j <= across; j++) {
                float v = -cos(PI * i / rows), c = 2f * j / across - 1, end = (float) Math.sqrt(Math.max(0, 1 - v * v)), sole = 0.115f + 0.045f * v + 0.030f * cos(v * 5.2f - 1.0f), wide = mix(sole * (float) Math.pow(end, 0.55f), 0.24f * end * (1 + 0.20f * sin(v * 4 + salt)), over), wave = 0.22f * sin(v * 7 - t * 0.9f + salt) + 0.18f * sin(c * 5 + t * 0.8f);
                float px = x + side * 0.02f * v + c * wide * k * (1 + 0.5f * over), pz = z + v * 0.33f * k, up = h * (1 - 0.7f * Math.max(c * c, v * v)); m.node(px, pass == 0 ? h : 0.012f + up, pz, 0.4f, 0.4f, pass == 0 ? 0xFF0F1A20 : blend(mirror(m, px, up, pz, 0.7f * c + wave, 0.95f, 0.7f * v + 0.5f * wave), 0xFF16324A, 0.30f + 0.35f * Math.max(c * c, v * v)));
            }
            m.net(MOON, false, across + 1);
        }
    }

    /** Every footprint they leave fills with water and runs over; beside three of them reeds and cattails shoot up out of it and bow in the wind of the run. */
    private static void reedStep(MagicMesh m, float t) {
        if (t >= 30) return;
        { float z = -0.05f - ran(t), dry = smooth((t - 15) / 8); print(m, 0.16f, z, 1, smooth((t - 0.2f) / 2.2f), smooth((t - 2.6f) / 5), dry, t, 7); print(m, -0.17f, z - 0.34f, -1, smooth((t - 0.9f) / 2.4f), smooth((t - 3.6f) / 5), dry, t, 8); }      // where they stood
        for (int k = 0; k < 3; k++) {
            float at = 2 + 3.2f * k, z = 0.3f + ran(at) - ran(t), u = t - at, x = k % 2 == 0 ? 0.12f : -0.12f, end = 1 - smooth((t - 19 - k) / 8);
            if (u > 0) {                                                         // the water opens
                print(m, x, z, k % 2 == 0 ? 1 : -1, smooth(u / 2.2f), smooth((u - 1.6f) / 5), smooth((t - 18 - k) / 8), t, k);
                for (int j = 0; j < 3; j++) { float v = u / 9 - 0.42f * j - 0.2f; if (v > 0 && v < 1) ripple(m, x + 0.42f * sin(j * 2.4f + k), z + 0.5f * cos(j * 2.4f + k), 0.30f, v, PALE); }      // what splashed over falls back
                crown(m, x, z, 0.5f, 0.42f, u / 5, 6); spray(m, x, 0.05f, z, 7, 0.10f, 0.40f, u, 40 + k);
            }
            for (int s = -1; s <= 1; s += 2) {
                boolean tall = (s > 0) == (k % 2 == 0); float up = u + 1.8f - (tall ? 0 : 0.7f), rise = ease(up / 4.5f), side = tall ? 0.98f : 0.86f, h = tall ? 2.55f : 1.95f, big = tall ? 0.94f : 0.98f, px = s * side + x, pz = z + (tall ? 0.25f : -0.3f) + 0.1f * k;
                if (up <= 0 || end <= 0) continue;
                float pass = up - 3.4f, wind = pass <= 0 ? -0.16f * smooth(up / 3) : 0.62f * (float) Math.exp(-pass * 0.13f) * sin(clamp(pass / 2.2f) * 1.571f + Math.max(0, pass - 2.2f) * 0.62f), out = 0.16f * s * (0.4f + 0.6f * (float) Math.exp(-Math.max(0, pass) * 0.15f));
                float a = sin(out), c = sin(wind), b = (float) Math.sqrt(Math.max(0.1f, 1 - a * a - c * c)), g = k * 2.1f + s, sx = cos(g), sz = sin(g), dot = sx * a + sz * c, qx = sx - dot * a, qy = -dot * b, qz = sz - dot * c, l = (float) Math.sqrt(qx * qx + qy * qy + qz * qz), low = (1 - rise) * h + (1 - end) * h * 0.35f;
                Props.thing(m, KIT_MISTWALKER, tall ? MistwalkerModels.REEDS : MistwalkerModels.REEDS_LOW, px - a * low * big, -b * low * big, pz - c * low * big, a, b, c, qx / l, qy / l, qz / l, big, low, 9, 1, 0.55f * (1 - end), REED, 1 - end);
                float dip = clamp(up / 7); if (dip < 1) spray(m, px, 0.05f, pz, 3, 0.05f, 0.30f, up, 70 + k + s);
            }
        }
        float blow = smooth(t / 3) * (1 - smooth((t - 10) / 6));                  // the slipstream
        if (blow > 0) for (int i = 0; i < 9; i++) {
            float v = frac(t * 0.075f + rnd(i, 5)), side = i % 2 == 0 ? 1 : -1, x = side * (0.42f + 0.55f * rnd(i, 6)), y = (i % 3 == 0 ? 0.75f : 0.25f) + (i % 3 == 0 ? 1.1f : 1.6f) * rnd(i, 7);
            for (int q = 0; q <= 9; q++) { float s = q / 9f, z = 2.6f - 7.2f * v - 2.6f * s; m.point(x + side * 0.16f * sin(z * 1.2f + i), y + 0.12f * sin(z * 1.6f + 2 * i), z, (i % 3 == 0 ? 0.045f : 0.22f) * sin(PI * s), alpha(i % 3 == 0 ? SILVER : i % 3 == 1 ? FOG : PALE, (i % 3 == 0 ? 0.8f : 0.45f) * blow * sin(PI * s) * sin(PI * v))); }
            m.ribbon(i % 3 == 0 ? RIBBON : SOFT, i % 3 != 1, i % 3 == 0 ? 1.2f : 0, i % 3 == 0 ? -t * 0.05f : 0.5f);
        }
    }

    // ------------------------------------------------------------------ Three Drops
    /** Where they fall in a picture without a game: x, z. */
    private static final float[] FOES = {-4, 10.5f, 0, 12, 4, 10};

    /** A place on the bowed hat, {@code a} round it from the front and {@code k} from its point (0) to its brim (1), into {@link #on} (effects/three_drops.py: how far the head is bowed). */
    private static void hat(float t, float a, float k) {
        float nod = t < 3 ? 27 * smooth(t / 3) + 4 * (1 - smooth(t / 3)) : t < 6.5f ? 27 + 3 * smooth((t - 3) / 3.5f) : 30 * (1 - smooth((t - 6.5f) / 3.5f)), low = t < 3 ? 0.03f * smooth(t / 3) : t < 6.5f ? 0.03f : 0.03f * (1 - smooth((t - 6.5f) / 3.5f));
        float r = 13.9f * k, x = sin(a) * r, y = -6.0f * k, z = cos(a) * r - 0.6f, b = 0.14f, yy = y * cos(b) + z * sin(b) + 14.6f, zz = z * cos(b) - y * sin(b); yy += 0.10f * x; b = nod * PI / 180;
        on[0] = x / 16; on[1] = 1.5f - low + (yy * cos(b) - zz * sin(b)) / 16; on[2] = (zz * cos(b) + yy * sin(b)) / 16;
    }

    /** They bow the head: the rain that lay on the hat runs to the brim and hangs there in three drops. The head comes up, the drops stay in the air, swell till they are as big as a head and mirror the sky; they tremble, stretch and are bolts. */
    private static void threeDrops(MagicMesh m, float t) {
        if (t >= 40) return;
        for (int i = 0; i < 3; i++) {
            float hx = (1 - i) * 0.98f, hy = i == 1 ? 2.32f : 1.86f, hz = i == 1 ? 1.75f : 1.45f, tx, ty, tz, a = (1 - i) * 0.55f, start = 0.5f * i;
            if (m.places > 0) { int p = i % m.places * 3; tx = m.place[p]; ty = m.place[p + 1] + 1.1f; tz = m.place[p + 2]; } else { tx = FOES[(2 - i) * 2]; ty = 1.1f; tz = FOES[(2 - i) * 2 + 1]; }
            float dx = tx - hx, dy = ty - hy, dz = tz - hz, l = Math.max(0.5f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)), go = 10.4f + 0.4f * i;
            dx /= l; dy /= l; dz /= l;
            float run = clamp((t - start) / 2.4f), dry = smooth((t - start - 4.2f) / 2.4f), free = smooth((t - 5.6f - 0.3f * i) / 3.6f), born = 0.42f * smooth((t - start - 1.6f) / 3.2f) + 0.58f * smooth((t - 5.8f) / 3), pull = smooth((t - go + 2.2f) / 2.6f), fly = clamp((t - go) / (13 - go));
            fly *= 0.35f + 0.65f * fly;
            if (run > 0.02f && dry < 1) {                                        // the runs of water on the straw
                for (int q = 0; q < 10; q++) { float k = mix(0.12f + 0.88f * dry, 0.12f + 0.88f * run, q / 9f); hat(t, a + 0.24f * sin(k * 7 + i * 2) * (1 - k), k); at(q, on[0], on[1] + 0.035f, on[2], (q == 0 ? 0.01f : 0.026f + 0.016f * sin(q * 1.7f - t * 2.4f + i)) * (1 - 0.6f * dry)); }
                stream(m, 10, 4);
            }
            hat(Math.min(t, 6), a, 1); float bx = on[0], by = on[1], bz = on[2];
            if (free > 0 && free < 0.5f) {                                       // the last thread between brim and drop
                hat(t, a, 1); float ex = mix(bx, hx, free), ey = mix(by - 0.15f, hy, free), ez = mix(bz, hz, free); for (int q = 0; q < 6; q++) { float k = q / 5f; at(q, mix(on[0], ex, k), mix(on[1], ey, k) - 0.05f * sin(PI * k), mix(on[2], ez, k), 0.030f * (1 - 2 * free) + 0.02f * (k - 0.5f) * (k - 0.5f)); } stream(m, 6, 4);
            }
            if (born > 0.02f && t < 13) {
                float shake = smooth((t - 6.5f) / 2.5f) * (1 - pull), wob = 0.12f * shake * sin(t * 2.4f + i * 2) + 0.05f * sin(t * 1.3f + i) * born, size = 0.36f * born, x = mix(bx, hx, free) + dx * l * fly, y = mix(by - 0.9f * size, hy, free) + 0.05f * sin(t * 0.35f + i) * free + dy * l * fly, z = mix(bz, hz, free) + dz * l * fly;
                bead(m, x, y, z, dx, dy, dz, size, pull, wob, born);
            }
            if (t > 2.5f && t < 7) for (int q = 0; q < 2; q++) { float v = (t - 2.6f - 1.1f * q - 0.35f * i) / 1.5f; if (v > 0 && v < 1) { hat(t, a + (q == 0 ? 0.28f : -0.25f), 1); m.streak(LICK, true, on[0], on[1] * (1 - v * v) + 0.05f, on[2], 0, -0.08f - 0.16f * v, 0, 0.036f, alpha(BLUE, 0.9f), alpha(SILVER, 1)); } }      // smaller ones drip beside them
            float left = clamp((t - go) / 15);
            if (t > go && left < 1) {                                             // what stays: a ring in the air, and the way it went
                frame(dx, dy, dz);
                for (int q = 0; q < 6; q++) {                                    // what the shot tore off: beads that hang a moment and fall
                    float w = t - go, g = q * 2.4f, v = 0.035f + 0.045f * rnd(q, 90 + i), c = cos(g) * v * w * (1 - 0.03f * w), e = sin(g) * v * w * (1 - 0.03f * w), px = hx + f[0] * c + f[3] * e + dx * 0.06f * w, py = hy + f[1] * c + f[4] * e + 0.02f * w - 0.016f * w * w, pz = hz + f[2] * c + f[5] * e + dz * 0.06f * w, fall = 0.02f - 0.032f * w;
                    if (py > 0.05f) m.streak(LICK, q % 2 == 0, px, py, pz, (f[0] * cos(g) + f[3] * sin(g)) * v, fall * 0.8f - 0.03f, (f[2] * cos(g) + f[5] * sin(g)) * v, 0.05f, alpha(BLUE, 0.9f), alpha(SILVER, 1)); else if (py > -0.8f) ripple(m, px, pz, 0.28f, (0.05f - py) / 0.85f, PALE);
                }
                float gone = clamp((t - go - 2.2f) / 6), thin = 1 - 0.55f * gone;
                if (gone < 1) {
                    for (int q = 0; q <= 11; q++) { float s = mix(gone, 1, q / 11f) * fly, w = 0.05f * sin(s * 14 - t * 0.5f + i) * (1.2f - thin), neck = mix(1, 1.5f * Math.abs(sin(s * 25)), 1 - thin); at(q, hx + dx * l * s + f[0] * w, hy + dy * l * s + f[1] * w - 0.8f * (1 - thin) * (1 - thin), hz + dz * l * s + f[2] * w, 0.095f * (0.80f + 0.30f * sin(s * 31 + t * 0.9f)) * (float) Math.sqrt(thin) * neck * smooth(q / 4f)); }
                    stream(m, 12, 5); glint(m, 12, 4, -t * 0.12f, 0.5f);
                }
                for (int q = 0; q < 9; q++) {                                    // it comes apart from the bow on: round drops that fall
                    float s = (q + 0.3f + 0.4f * rnd(q, 95 + i)) / 9, w = t - go - 2.2f - 6 * s; if (w <= 0 || s > fly) continue;
                    float px = hx + dx * l * s, pz = hz + dz * l * s, top = hy + dy * l * s, py = top - 0.030f * w * w; if (py < 0.05f) { if (q % 3 == i) ripple(m, px, pz, 0.40f, (w - (float) Math.sqrt(Math.max(0, top - 0.05f) / 0.030f)) / 5, PALE); continue; }
                    m.streak(LICK, q % 2 == 0, px, py + 0.10f, pz, 0, -0.16f - 0.03f * w, 0, 0.075f, alpha(BLUE, 0.9f), alpha(SILVER, 1));
                }
            }
            float u = t - 13;
            if (u > 0 && u < 20) {                                               // it bursts on the foe
                float o = clamp(u / 7), gy = Math.max(0, ty - 1.1f);
                if (o < 1) { m.light(tx, ty, tz, 1.1f * (1 - o), PALE, 1 - o); m.wave(tx - dx * 0.3f, ty, tz - dz * 0.3f, dx, dy, dz, 0.85f, o, PALE); m.sprite(SPARK, true, tx, ty, tz, 1.2f * (1 - o), 0, alpha(SILVER, 1 - o)); }
                if (gy < 0.6f) { crown(m, tx, tz, 0.95f, 0.8f, u / 9, 12); if (u < 12) pond(m, tx, 0.05f, tz, 0.3f + 1.3f * ease(u / 12), 0.06f, 20, alpha(PALE, 1 - u / 12)); }
                spray(m, tx, ty, tz, 9, 0.12f, 0.30f, u, 60 + i);
            }
        }
        float click = clamp((t - 11) / 4); if (click > 0 && click < 1) { m.light(FX, 1.567f, 1.25f, 0.55f * (1 - click), PALE, 1 - click); }
    }

    /** Two directions across a third, into {@link #f} 0-5. */
    private static void frame(float dx, float dy, float dz) {
        float h = Math.max(1e-3f, (float) Math.sqrt(dx * dx + dz * dz));
        f[0] = dz / h; f[1] = 0; f[2] = -dx / h; f[3] = dy * f[2]; f[4] = dz * f[0] - dx * f[2]; f[5] = -dy * f[0];
    }

    private static final int[] MIRROR = {0xFF1B2C38, 0xFF2A4450, 0xFF4B6A78, 0xFFE9F3FA, 0xFFB4D2EA, 0xFF7FAEDB, 0xFF5688C2, 0xFF3D6CA8, 0xFF325C96};

    /** The drop: a firm mirror (the ground below, a white rim of sky, blue above) that is drawn out along its way, with a bright skin. */
    private static void bead(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float r, float pull, float wob, float on) {
        if (r < 0.02f) return;
        float ax = dx * pull, ay = mix(1, dy, pull), az = dz * pull, l = Math.max(0.05f, (float) Math.sqrt(ax * ax + ay * ay + az * az)), thin = (1 - 0.52f * pull) * (1 - wob * 0.6f), tail = (1 + 2.6f * pull) * (1 + wob), head = (1 + 0.7f * pull) * (1 + wob);
        ax /= l; ay /= l; az /= l;
        for (int k = 0; k < 2; k++) {
            float more = k == 0 ? 1 : 1.07f;
            for (int i = 0; i <= 8; i++) {
                float g = PI * i / 8, c = -cos(g), w = sin(g), tip = pull < 0.02f ? w * (1 - 0.20f * clamp(c) * clamp(c)) : w * mix(1, c < 0 ? 1 - 0.55f * c * c : 1, pull);      // hanging it is a little pointed on top; flying it has a tail
                m.ring(c * r * (c < 0 ? tail : head) * more, Math.max(0.002f, tip * r * thin * more), k == 0 ? alpha(blend(MIRROR[i], i > 4 ? PALE : BLUE, 0.45f * pull), 1) : alpha(blend(PALE, SILVER, i / 8f), 0.75f * on));
            }
            m.turned(k == 0 ? MOON : FLAME, k == 1, x, y, z, ax, ay, az, 12, 2, 1, 0, 0.3f, 0, k == 0 ? EVEN : RIM);
        }
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, d = Math.max(0.1f, (float) Math.sqrt(ex * ex + ey * ey + ez * ez)); m.facing(x, y, z, f);
        float gx = x + ex / d * r * 1.08f + (f[3] * -0.40f + f[6] * 0.42f) * r, gy = y + ey / d * r * 1.08f + f[7] * 0.42f * r, gz = z + ez / d * r * 1.08f + (f[5] * -0.40f + f[8] * 0.42f) * r;
        m.sprite(SOFT, true, gx, gy, gz, r * 0.55f, 0, alpha(SILVER, on * (1 - 0.4f * pull))); m.halo(x, y, z, r * 1.2f, r * 2.3f, alpha(BLUE, 0.32f * on));
    }

    // ------------------------------------------------------------------ Heron Strike
    private static final float HZ = 8, HS = 1.12f, AX = 1.30f, AZ = 2.20f, HIP = 1.55f;
    /** The bird's own forward and side in the caster's frame, where it stands, how high it has risen, how far its body leans over. */
    private static float hfx, hfz, hy, lean;

    /** From the bird's own frame (forward, up) to the caster's: y and z of the body when it leans round its hips. */
    private static float by(float y, float z) { return hy + HS * (HIP + (y - HIP) * cos(lean) - z * sin(lean)); }
    private static float bz(float y, float z) { return HS * (z * cos(lean) + (y - HIP) * sin(lean)); }

    /** Water spreads over the ground, and under it the long shadow of a bird glides away from their feet with mist in its wake. Where it stops the water swells, and a grey heron of mist, twice as tall as a man, stands up out of it, looks round, and stabs down once. Then it opens its wings and goes up as mist. */
    private static void heron(MagicMesh m, float t) {
        if (t >= 52) return;
        m.hold(HZ);
        float open = ease((t - 0.5f) / 8), dry = smooth((t - 38) / 12), wet = 1 - dry;
        for (int k = 0; k < 9; k++) { glide(k / 9f); m.sign(SOFT, false, on[0], 0.012f + 0.002f * k, on[2], 0, 1, 0, (1.15f + 0.10f * k) * smooth((t - 0.6f * k + 1) / 3), k, alpha(0xFF3F6D96, 0.62f * smooth((t - 0.6f * k) / 2) * (1 - smooth((t - 11 - 0.5f * k) / 9)))); }      // the wet way there
        for (int k = 0; k < 2; k++) m.sign(SOFT, false, 0, 0.035f + 0.008f * k, HZ, 0, 1, 0, (4.9f - 0.9f * k) * open, k, alpha(k == 0 ? DEEP : 0xFF16293C, 0.75f * wet * open));
        int n0 = m.some(30, 16);
        for (int q = 0; q <= 4; q++) for (int k = 0; k <= n0; k++) {             // the pool: dark and still, with an edge like spilt water, and slow light on it
            float a = TAU * k / n0, r = 3.05f * open * (1 + 0.10f * sin(3 * a + 1) + 0.07f * sin(5 * a - 0.03f * t) + 0.04f * sin(8 * a + 2)) * (q == 4 ? 1.04f : q == 3 ? 0.90f : q / 3.5f), w = 0.5f + 0.5f * sin(a * 2 + q * 1.9f + 0.10f * t);
            m.node(cos(a) * r, 0.058f, HZ + sin(a) * r, 0.5f, 0.5f, q == 4 ? alpha(BLUE, 0) : alpha(q == 3 ? blend(DEEP, PALE, 0.7f * w * w) : blend(0xFF10202F, 0xFF3E6C95, 0.55f * w * w), (q == 3 ? 0.75f : 0.55f) * wet * open));
        }
        m.net(SOFT, false, n0 + 1);
        if (t < 13) shadow(m, t);
        for (int k = 0; k < 4; k++) { float since = k % 2 == 0 ? 20 : 11, u = (t - since) / 15 + k * 0.25f; if (u < 0.25f * k + 0.01f) continue; u = frac(u); float z0 = k % 2 == 0 ? 0 : AZ, x0 = k % 2 == 0 ? 0 : AX; pond(m, x0, 0.07f, HZ + z0, 0.2f + (k % 2 == 0 ? 2.3f : 0.9f) * u, 0.045f, k % 2 == 0 ? 22 : 14, alpha(PALE, (k % 2 == 0 ? 0.8f : 0.5f) * smooth((t - since) / 3) * wet * (1 - u))); }

        float d = (float) Math.sqrt(AX * AX + AZ * AZ); hfx = -AX / d; hfz = -AZ / d;
        float rise = ease((t - 7) / 8.5f), back = smooth((t - 15.5f) / 2.6f), stab = clamp((t - 18.2f) / 1.8f), heave = smooth((t - 23) / 6), wing = smooth((t - 26) / 7), gone = smooth((t - 33.5f) / 4.5f);
        stab = stab * stab * (1 - heave); back *= 1 - clamp((t - 18.2f) / 1.4f);
        hy = -4.9f * (1 - rise) + 1.5f * smooth((t - 29) / 18); lean = -0.10f * back + 0.42f * stab - 0.16f * wing;
        if (rise > 0 && gone < 1) bird(m, t, rise, back, stab, wing, gone);

        if (t > 7 && t < 20) {                                                   // the water it breaks, and what runs off it
            crown(m, AX, HZ + AZ, 0.85f, 0.95f, (t - 7.6f) / 7, 12);
            for (int i = 0, n = m.some(20, 8); i < n; i++) { float a = i * 2.4f, w = (t - 9 - 6 * rnd(i, 62)) / 3.2f, h = (0.9f + 2.6f * rnd(i, 63)) * rise, q = 0.10f + 0.42f * rnd(i, 64), y = h * (1 - w * w); if (w > 0 && w < 1) m.streak(LICK, true, AX + cos(a) * q, y + 0.12f, HZ + AZ + sin(a) * q, 0, -0.12f - 0.22f * w, 0, 0.05f, alpha(BLUE, 0.9f), alpha(SILVER, 1)); }
        }
        float u = t - 20;                                                        // the stab
        if (u > 0) {
            crown(m, 0, HZ, 1.7f, 1.7f, u / 11, 20); crown(m, 0, HZ, 0.8f, 2.4f, (u - 1) / 8, 12); spray(m, 0, 0.1f, HZ, m.some(26, 12), 0.17f, 0.62f, u, 80);
            float o = clamp(u / 9); if (o < 1) { m.light(0, 0.35f, HZ, 1.9f * (1 - o), PALE, 1 - o); m.wave(0, 0.1f, HZ, 0, 1, 0, 3.3f, o, SILVER); }
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                         // mist: round its legs first, later all of it goes up
            float a = i * 2.4f + 0.03f * t, up = smooth((t - 30 - 5 * rnd(i, 1)) / 16), on = smooth((t - 7 - 4 * rnd(i, 2)) / 6) * (1 - smooth((t - 38 - 8 * rnd(i, 3)) / 6)), r = 0.5f + 1.7f * rnd(i, 4);
            fog(m, AX * 0.75f + cos(a) * r, 0.62f + 0.35f * rnd(i, 5) + 4.6f * up * (0.5f + 0.5f * rnd(i, 6)), HZ + AZ * 0.75f + sin(a) * r, 0.75f + 0.5f * rnd(i, 7) + 0.7f * up, i % 3 == 0 ? DIM : FOG, 0.38f * on);
        }
        float veil = smooth((t - 29.5f) / 5), rising = clamp((t - 35) / 16), sx = hfz, sz = -hfx;
        if (veil > 0) for (int i = 0, n = m.some(46, 20); i < n; i++) {          // it turns to mist where it stands: neck, body and both wings; then the mist goes up, the head first
            float k = rnd(i, 11), q = i % 3 == 0 ? 0 : (i % 3 == 1 ? 1 : -1) * (0.35f + 2.35f * k), high = i % 3 == 0 ? 1.0f + 3.3f * k : 2.75f - 0.10f * q * q, ahead = i % 3 == 0 ? mix(-0.55f, 0.80f, smooth(k * 2.2f)) : 0.15f;
            float go = smooth(rising * 1.5f - 0.5f * (1 - high / 4.3f) * rnd(i, 12)), turn = 0.9f * go * (1 + 0.4f * rnd(i, 13)), c = cos(turn), s = sin(turn), wx = sx * q + hfx * ahead, wz = sz * q + hfz * ahead, near = 1 - 0.45f * go, px = AX + (wx * c - wz * s) * near, py = hy + HS * high + 2.4f * go, pz = HZ + AZ + (wx * s + wz * c) * near; m.facing(px, py, pz, f);
            fog(m, px + f[0] * 0.45f, py + f[1] * 0.45f, pz + f[2] * 0.45f, (i % 3 == 0 ? 0.70f : 0.62f) + 0.25f * rnd(i, 14) + 0.75f * go, i % 4 == 0 ? DIM : i % 4 == 1 ? 0xFFDCE6EE : FOG, 0.55f * veil * (1 - smooth(rising * 1.35f - 0.35f * rnd(i, 15))));
        }
        m.hold(-1);
    }

    /** The way of the shadow under the water, from their feet (0) round to where the heron stands (1): the place into {@link #on}[0] and [2]. */
    private static void glide(float k) {
        float q = 1 - k; on[0] = -0.35f * q * q * q - 3 * 1.9f * q * q * k - 3 * 2.3f * q * k * k + AX * k * k * k; on[2] = 1.3f * q * q * q + 3 * 3.6f * q * q * k + 3 * 8.6f * q * k * k + (HZ + AZ) * k * k * k;
    }

    /** A bird as only its shadow shows it: long beak and neck, slow wings, legs trailing. It bends along its way, with two lines of wake and low mist after it. */
    private static void shadow(MagicMesh m, float t) {
        float way = smooth((t - 0.2f) / 8.2f), here = smooth(t / 1.6f) * (1 - smooth((t - 9) / 3)), in = smooth((t - 7) / 2.5f), beat = sin(t * 0.75f), px = 0, pz = 0;
        final int rows = 18, across = 8;
        for (int i = 0; i <= rows; i++) {                                        // from the beak to the feet
            float s = i / (float) rows, k = clamp(way + 0.20f * (0.45f - s) * (1 - in)); glide(k); float x = on[0], z = on[2]; glide(Math.min(1, k + 0.02f)); float dx = on[0] - x, dz = on[2] - z; glide(Math.max(0, k - 0.02f)); dx += x - on[0]; dz += z - on[2]; float l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dz * dz)); dx /= l; dz /= l;
            float body = 0.09f + 0.07f * smooth((s - 0.10f) / 0.05f) + 0.26f * smooth((s - 0.32f) / 0.12f) * (1 - smooth((s - 0.60f) / 0.15f)) - 0.03f * smooth((s - 0.16f) / 0.06f), w0 = (s - 0.45f) / 0.13f, w = (float) Math.sqrt(Math.max(0, 1 - w0 * w0)), wing = w * (1.75f + 0.40f * beat), back = 1.5f * (0.45f - s) * (way > 0.985f ? 1 - in : 0);
            float wide = mix(Math.max(body, wing), 0.62f * (float) Math.sqrt(Math.max(0, 1 - (2 * s - 1) * (2 * s - 1))), in); back = mix(back, 0.62f * (1 - 2 * s), in);
            for (int j = 0; j <= across; j++) { float c = 2f * j / across - 1, sweep = (0.95f * Math.abs(c) * (1 - Math.abs(c)) - 0.55f * c * c * Math.abs(c) * (1 + 0.5f * beat)) * w * (1 - in); m.node(x + dz * c * wide + dx * (sweep + back), 0.085f, z - dx * c * wide + dz * (sweep + back), 0.5f, 0.5f, alpha(0xFF050B14, 0.78f * here * (j == 0 || j == across ? 0 : j == 1 || j == across - 1 ? 0.75f : 1) * (i == 0 || i == rows ? 0 : 1))); }
        }
        m.net(SOFT, false, across + 1);
        for (int e = -1; e <= 1; e += 2) {                                       // the wake
            for (int i = 0; i <= 14; i++) { float s = i / 14f, span = Math.min(0.46f, way + 0.07f), k = way + 0.07f - span * s; glide(k); float x = on[0], z = on[2]; glide(k + 0.02f); float dx = on[0] - x, dz = on[2] - z, l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dz * dz)), w = e * (0.08f + 2.9f * span * s + 0.05f * sin(s * 9 - t)); m.point(x + dz / l * w, 0.095f, z - dx / l * w, 0.035f + 0.05f * s, alpha(PALE, 0.62f * here * (1 - in) * (1 - s) * smooth(s * 4) * smooth(way * 5))); }
            m.ribbon(RIBBON, true, 2, -t * 0.05f);
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) {                        // the mist
            float k = (i + 0.5f) / n, late = (t - 0.6f - 7.2f * k) / 8; if (late <= 0 || late >= 1) continue; glide(k * 0.98f); float a = i * 2.4f, q = 0.25f + 0.55f * rnd(i, 66);
            fog(m, on[0] + cos(a) * q, 0.34f + 0.35f * late, on[2] + sin(a) * q, 0.55f + 0.55f * late, i % 2 == 0 ? FOG : DIM, 0.42f * smooth(late * 5) * (1 - late));
fog(m, on[0] - cos(a) * q, 0.24f + 0.10f * late, on[2] - sin(a) * q, 0.38f + 0.40f * late, 0xFFD5E0EA, 0.40f * smooth(late * 5) * (1 - late));
        }
    }

    private static void bird(MagicMesh m, float t, float rise, float back, float stab, float wing, float gone) {
        float sx = hfz, sz = -hfx, clip = Math.max(-9, -hy / HS), pale = 0.27f + 0.5f * gone, uy = cos(lean), uz = sin(lean);
        float ox = AX + hfx * (bz(0, 0)), oy = by(0, 0), oz = HZ + AZ + hfz * bz(0, 0);
        Props.thing(m, KIT_MISTWALKER, MistwalkerModels.LEGS, AX, hy, HZ + AZ, 0, 1, 0, sx, 0, sz, HS, clip, 9, 1, pale, PALE, clamp(gone * 2));
        Props.thing(m, KIT_MISTWALKER, MistwalkerModels.BODY, ox, oy, oz, hfx * uz, uy, hfz * uz, sx, 0, sz, HS, rise < 1 ? clip : -9, 9, 1, pale, PALE, clamp(gone * 1.5f));
        // the neck: an S at rest, drawn back before the stab, one long line down in it
        float b0y = by(2.46f, 0.52f), b0z = bz(2.46f, 0.52f), wait = t * 0.10f, nod = 0.03f * sin(wait);
        float c1y = hy + HS * mix(mix(2.72f, 2.62f, back), 2.30f, stab), c1z = HS * mix(mix(1.62f, 1.70f, back), 1.75f, stab), c2y = hy + HS * mix(mix(3.02f, 3.30f, back), 1.95f, stab), c2z = HS * mix(mix(-0.25f, -0.95f, back), 2.10f, stab), ey = hy + HS * mix(mix(3.78f + nod, 3.62f, back), 1.18f, stab), ez = HS * mix(mix(0.66f, 0.10f, back), 1.92f, stab);
        int rows = 11, round = 7; float gn = clamp(gone * 1.35f);
        for (int i = 0; i <= rows; i++) {
            float k = i / (float) rows, q = 1 - k, y = q * q * q * b0y + 3 * q * q * k * c1y + 3 * q * k * k * c2y + k * k * k * ey, z = q * q * q * b0z + 3 * q * q * k * c1z + 3 * q * k * k * c2z + k * k * k * ez;
            float ty = 3 * (q * q * (c1y - b0y) + 2 * q * k * (c2y - c1y) + k * k * (ey - c2y)), tz = 3 * (q * q * (c1z - b0z) + 2 * q * k * (c2z - c1z) + k * k * (ez - c2z)), l = Math.max(1e-3f, (float) Math.sqrt(ty * ty + tz * tz)), ny = -tz / l, nz = ty / l, r = HS * (0.165f - 0.115f * smooth(k * 1.7f) + 0.045f * smooth((k - 0.72f) / 0.28f));
            for (int j = 0; j <= round; j++) {
                float g = TAU * j / round, c = -cos(g), s = sin(g), n1 = c * nz, wx = sx * s + hfx * n1, wy = c * ny, wz = sz * s + hfz * n1, lit = 0.80f + 0.15f * wy + 0.17f * (wx * 0.55f - wz * 0.83f);
                int col = blend(blend(0xFF000000, 0xFFFFFFFF, lit), PALE, pale);
                m.node(AX + hfx * z + wx * r, Math.max(0.02f, y + wy * r), HZ + AZ + hfz * z + wz * r, 0.5f + 0.5f * (j / (float) round) * 0.99f + 0.002f, 0.004f + 0.24f * k, alpha(col, clamp(2.3f * (1 - gn) - 1.2f * k)));
            }
        }
        m.net(KIT_MISTWALKER, false, round + 1);
        // the head looks to one side, then to the other, then straight down its beak
        float look = 0.75f * sin(clamp((t - 12.5f) / 4.5f) * TAU) * (1 - back) * (1 - stab), down = mix(mix(0.10f, 0.32f, back), 1.22f, stab), cd = cos(down), sd = sin(down), c = cos(look), s = sin(look), fx = hfx * c + sx * s, fz = hfz * c + sz * s, qx = fz, qz = -fx;
        Props.thing(m, KIT_MISTWALKER, MistwalkerModels.HEAD, AX + hfx * ez, ey, HZ + AZ + hfz * ez, fx * sd, cd, fz * sd, qx, 0, qz, HS, rise < 1 ? -ey / HS : -9, 9, 1, pale, PALE, clamp(gone * 1.5f));
        if (wing <= 0) return;
        float beat = 0.55f * sin((t - 27) * 0.30f) * wing, spread = mix(1.25f, 0.10f, wing), size = HS * (0.45f + 0.55f * wing);
        for (int k = 1; k >= -1; k -= 2) {                                       // the wings come round from behind and beat once, slowly
            float sw = sin(spread), cw = cos(spread), rb = 0.45f * (1 - wing) + 0.30f - beat, cr = cos(rb), sr = sin(rb), wx = (sx * k * cw - hfx * sw), wz = (sz * k * cw - hfz * sw);
            float px = wx * cr, py = sr, pz = wz * cr, vx = -wx * sr, vy = cr, vz = -wz * sr, bY = by(2.40f, 0.12f), bZ = bz(2.40f, 0.12f);
            Props.thing(m, KIT_MISTWALKER, k > 0 ? MistwalkerModels.WING_L : MistwalkerModels.WING_R, AX + hfx * bZ + sx * 0.22f * k, bY, HZ + AZ + hfz * bZ + sz * 0.22f * k, vx, vy, vz, px * k, py * k, pz * k, size, -9, 9, 1, pale, PALE, clamp(gone * 1.8f));
        }
    }
}
