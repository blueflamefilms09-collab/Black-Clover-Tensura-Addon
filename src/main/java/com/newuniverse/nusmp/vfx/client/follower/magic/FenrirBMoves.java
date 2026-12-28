package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Fenrir's second ten attacks (Wolf of the Final Winter, Gleipnir Breaks, Ragnarok Howl): each has a built thing of its own ({@link FenrirBModels}, from Blender) that stands in snow, wind and pale gold lightning.
 * The poses are in docs/owner/art/follower_rework/fenrir/effects/gleipnir_*.py; the moments here follow them. Render thread only, nothing is allocated while drawing.
 */
final class FenrirBMoves {
    private FenrirBMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("gleipnir_gjallar_howl", "gleipnir_iron_fang_bite", "gleipnir_skolls_chase", "gleipnir_ice_spear_rain", "gleipnir_chain_web", "gleipnir_chain_snap_nova", "gleipnir_fenrir_unleashed", "gleipnir_storm_and_blizzard", "gleipnir_ragnarok_bolts", "gleipnir_world_ending_howl");
    private static final int WHITE = 0xFFFFFFFF, SNOW = 0xFFE6F1FF, HAZE = 0xFFA9C4EC, ICE = 0xFF5CD6FF, BLUE = 0xFF2E86E0, DEEP = 0xFF173E8C, NIGHT = 0xFF0C1532, CREAM = 0xFFFFF4CC, GOLD = 0xFFFFD470, AMBER = 0xFFE8952A, EMBER = 0xFFF2701C, RED = 0xFFE0203A, BLOOD = 0xFF7C0A22, EARTH = 0xFF5C4A48;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);
        switch (move) {
            case "gleipnir_gjallar_howl" -> gjallar(m, t);
            case "gleipnir_iron_fang_bite" -> bite(m, t);
            case "gleipnir_skolls_chase" -> skoll(m, t);
            case "gleipnir_ice_spear_rain" -> spears(m, t);
            case "gleipnir_chain_web" -> web(m, t);
            case "gleipnir_chain_snap_nova" -> snap(m, t);
            case "gleipnir_fenrir_unleashed" -> unleashed(m, t);
            case "gleipnir_storm_and_blizzard" -> storm(m, t);
            case "gleipnir_ragnarok_bolts" -> bolts(m, t);
            case "gleipnir_world_ending_howl" -> worldEnd(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small parts all of them use
    /** The way a thing is turned: side, up and front, set by {@link #turn} or {@link #along}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float x = a, z = -b, vx = fy * z, vy = fz * x - fx * z, vz = -fy * x, p = cos(roll), q = sin(roll);
        sx = x * p + vx * q; sy = vy * q; sz = z * p + vz * q; ux = vx * p - x * q; uy = vy * p; uz = vz * p - z * q;
    }
    /** Its own y axis along a direction, turned round it by {@code roll}. */
    private static void along(float dx, float dy, float dz, float roll) {
        float l = len(dx, dy, dz); ux = dx / l; uy = dy / l; uz = dz / l;
        float ax = Math.abs(uy) > 0.98f ? 1 : uz, ay = 0, az = Math.abs(uy) > 0.98f ? 0 : -ux, k = ax * ux + az * uz; ax -= k * ux; ay -= k * uy; az -= k * uz; l = len(ax, ay, az); ax /= l; ay /= l; az /= l;
        float bx = ay * uz - az * uy, by = az * ux - ax * uz, bz = ax * uy - ay * ux, c = cos(roll), s = sin(roll);
        sx = ax * c + bx * s; sy = ay * c + by * s; sz = az * c + bz * s; fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux;
    }
    private static float len(float x, float y, float z) { return Math.max(1e-5f, (float) Math.sqrt(x * x + y * y + z * z)); }
    /** A place {@code a b c} of the thing that stands at x y z, on one axis. */
    private static float px(float x, float a, float b, float c) { return x + sx * a + ux * b + fx * c; }
    private static float py(float y, float a, float b, float c) { return y + sy * a + uy * b + fy * c; }
    private static float pz(float z, float a, float b, float c) { return z + sz * a + uz * b + fz * c; }
    /** A solid thing as it is turned now; {@code hot} 0..1 = how far it has turned to {@code light}, {@code gone} 0..1 = burnt away from the top down. What lies under the ground is cut off as far as it stands upright. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float hot, int light, float gone) {
        if (gone >= 1 || y + d.high * scale < 0 && uy > 0.8f) return;
        Props.thing(m, KIT_FENRIRB, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, uy > 0.8f ? -y / (scale * uy) : -99, 99, 0.85f, hot, light, gone);
    }

    private static final float[] c = new float[12], w = new float[12], seen = new float[4];
    /** The same shape as a spirit: no surface of its own, only light and flowing snow on it, strongest along its outline. {@code far} = how much of it is there at the back (its z) against the front. */
    private static void spirit(MagicMesh m, Props.Model d, float x, float y, float z, float scale, int tex, boolean light, float size, float flow, int core, int rim, float on) {
        if (on <= 0.02f) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int i = 0; i < d.faces; i++) {
            System.arraycopy(d.at, i * 12, c, 0, 12);
            for (int k = 0; k < 12; k += 3) { w[k] = x + (sx * c[k] + ux * c[k + 1] + fx * c[k + 2]) * scale; w[k + 1] = y + (sy * c[k] + uy * c[k + 1] + fy * c[k + 2]) * scale; w[k + 2] = z + (sz * c[k] + uz * c[k + 1] + fz * c[k + 2]) * scale; }
            float ax = w[6] - w[0], ay = w[7] - w[1], az = w[8] - w[2], bx = w[9] - w[3], by = w[10] - w[4], bz = w[11] - w[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = len(nx, ny, nz);
            nx /= l; ny /= l; nz /= l;
            float vx = ex - w[0], vy = ey - w[1], vz = ez - w[2], f = (nx * vx + ny * vy + nz * vz) / len(vx, vy, vz);
            if (f <= 0) continue;
            float edge = (1 - f) * (1 - f), lit = 0.5f + 0.5f * ny; int col = blend(core, rim, clamp(edge * 1.3f + 0.25f * lit));
            for (int k = 0; k < 4; k++) seen[k] = on * (0.62f + 0.38f * edge);
            for (int k = 0; k < 4; k++) { int o = (k == 2 ? 3 : k == 3 ? 2 : k) * 3; m.node(w[o], w[o + 1], w[o + 2], tex == SOFT ? 0.5f : (c[o + 1] * 0.8f + c[o] * 0.5f) * size + 0.37f, tex == SOFT ? 0.5f : c[o + 2] * size * 0.6f + flow, alpha(col, seen[k])); }
            m.net(tex, light, 2);
        }
    }

    /** A puff of snow or dust: soft, see-through, slowly turning; every second one has a haze round it, so that many of them melt into one. */
    private static void puff(MagicMesh m, int k, float t, float x, float y, float z, float half, int argb, float on) {
        if (on <= 0.02f) return;
        half *= 1.5f; y = Math.max(y, half * 0.95f);
        if (k % 2 == 0) m.sprite(SOFT, false, x, y, z, half * 1.5f, 0, alpha(blend(argb, DEEP, 0.22f), 0.55f * on));
        on = clamp(on * 1.3f); m.sprite(SMOKE, false, x, y, z, half * (0.35f + 0.65f * on), k * 1.9f + t * (k % 2 == 0 ? 0.03f : -0.025f), alpha(argb, 0.80f + 0.20f * on));      // it shrinks away; a thin one would break into crumbs
    }
    /** Snow that rolls out low over the ground from a place; {@code e} 0..1. */
    private static void roll(MagicMesh m, float t, int salt, float x, float z, float from, float far, float high, int many, float e, int argb) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float a = TAU * i / n + rnd(i, salt), q = from + (far - from) * ease(e) * (0.7f + 0.4f * rnd(i, salt + 1)); puff(m, i, t, x + cos(a) * q, 0.12f + high * e * rnd(i, salt + 2), z + sin(a) * q, 0.20f + (0.35f + 0.3f * rnd(i, salt + 3)) * high * (0.4f + e), blend(argb, HAZE, 0.5f * rnd(i, salt + 4)), 0.8f * (1 - e) * clamp(e * 9)); }
    }
    /** Sparks that fly off a point and fall. */
    private static void sparks(MagicMesh m, int n, int salt, float x, float y, float z, float far, float up, float e, int warm) {
        if (e <= 0 || e >= 1) return;
        float left = 1 - e;
        for (int i = 0; i < n; i++) {
            float a = i * 2.4f + salt, q = 0.35f + 0.65f * rnd(i, salt), d = far * q * ease(e), h = up * (0.4f + 0.6f * rnd(i, salt + 1)), ca = cos(a), sa = sin(a), dv = h * (1 - 2 * e) * 0.35f;
            m.streak(SPARK, true, x + ca * d, Math.max(0.05f, y + h * 4 * e * (1 - e) - y * e * e), z + sa * d, ca * 0.35f * left * q, dv, sa * 0.35f * left * q, 0.11f * left + 0.03f, alpha(warm, 0.7f * left), alpha(i % 3 == 0 ? CREAM : warm, left));
        }
    }
    /** Splinters of ice thrown up from a place. */
    private static void splinters(MagicMesh m, int n, int salt, float x, float y, float z, float far, float up, float size, float e) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < n; i++) { float a = i * 2.4f + salt, q = 0.4f + 0.6f * rnd(i, salt), d = far * q * ease(e); turn(a + e * 6, e * 9 * (rnd(i, salt + 3) - 0.3f), i); put(m, FenrirBModels.HAIL, x + cos(a) * d, Math.max(0.05f, y * (1 - e * e) + up * (0.5f + 0.5f * rnd(i, salt + 1)) * 4 * e * (1 - e)), z + sin(a) * d, size * (0.6f + 0.6f * rnd(i, salt + 2)) * clamp((1 - e) * 4), 0, 0, 0); }
    }
    /** Pale gold lightning between two places: it wanders, is new every two ticks, thick where it starts; dark blue behind it, so that it is seen by day too. */
    private static void arc(MagicMesh m, float t, int salt, float x0, float y0, float z0, float x1, float y1, float z1, float half, float wild, float on, int fork) {
        if (on <= 0.03f) return;
        int k = salt + (int) (t / 2) * 13, n = 10; float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, l = len(dx, dy, dz), ax = Math.abs(dy) > 0.9f * l ? 1 : -dz / l, az = Math.abs(dy) > 0.9f * l ? 0 : dx / l, bx = dy * az / l, by = (dz * ax - dx * az) / l, bz = -dy * ax / l;
        for (int o = 0; o < 3; o++) {
            for (int q = 0; q <= n; q++) {
                float f = q / (float) n, b = wild * sin(PI * f), p = b * (sin(f * 7 + k) * 0.5f + (rnd(q, k) - 0.5f) * 1.1f), r = b * (cos(f * 6 + k * 1.7f) * 0.5f + (rnd(q, k + 5) - 0.5f) * 1.1f);
                m.point(x0 + dx * f + ax * p + bx * r, y0 + dy * f + by * r, z0 + dz * f + az * p + bz * r, half * (1.15f - 0.55f * f) * (o == 0 ? 5 : o == 1 ? 3.2f : 1), alpha(o == 0 ? DEEP : o == 1 ? AMBER : CREAM, on * (o == 0 ? 0.55f : o == 1 ? 0.55f : 1) * (q == 0 || q == n ? 0.4f : 1)));
            }
            m.ribbon(SOFT, o > 0, 0, 0.5f);
        }
        for (int i = 0; i < fork; i++) {
            float f = 0.25f + 0.5f * rnd(i, k + 7), g = 0.18f * l, vx = dx / l * 0.6f + ax * (rnd(i, k + 8) - 0.5f) * 1.8f, vy = dy / l * 0.6f + (rnd(i, k + 9) - 0.6f), vz = dz / l * 0.6f + az * (rnd(i, k + 8) - 0.5f) * 1.8f;
            for (int q = 0; q <= 4; q++) { float u = q / 4f; m.point(x0 + dx * f + vx * g * u + 0.12f * wild * (rnd(q, k + i) - 0.5f), y0 + dy * f + vy * g * u + 0.2f * wild * (rnd(q, k + i + 3) - 0.5f), z0 + dz * f + vz * g * u, half * 0.9f * (1 - u) + 0.01f, alpha(GOLD, on * (1 - u * 0.6f))); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
    }
    /** A value that slides through moments: rows of tick, 0 = softly or 1 = like a blow, value. */
    private static float key(float t, float[] k) {
        if (t <= k[0]) return k[2];
        for (int i = 3; i < k.length; i += 3) if (t < k[i]) { float f = (t - k[i - 3]) / (k[i] - k[i - 3]); f = k[i + 1] > 0 ? (float) Math.pow(clamp(f), 2.2) : smooth(f); return mix(k[i - 1], k[i + 2], f); }
        return k[k.length - 1];
    }
    /** Something that comes up and shoots a little past its end. */
    private static float back(float x) { x = clamp(x) - 1; return 1 + 2.4f * x * x * x + 1.4f * x * x; }
    /** Where entity {@code k} of the cast stands, on one axis; without a game the examples. */
    private static float spot(MagicMesh m, float[] own, int k, int axis) { return m.places > 0 ? m.place[k % m.places * 3 + axis] : axis == 1 ? 0 : own[k % (own.length / 2) * 2 + axis / 2]; }
    /** A wolf's head and its jaw, open by {@code open} radians; the middle of the skull at x y z, turned as {@link #turn} says. {@code size} = how much smaller than the plain head the model was made. */
    private static void head(MagicMesh m, Props.Model skull, Props.Model jaw, float x, float y, float z, float yaw, float pitch, float roll, float size, float scale, float open, float hot, int light, float gone) {
        turn(yaw, pitch, roll); put(m, skull, x, y, z, scale, hot, light, gone);
        float k = size * scale, jx = px(x, 0, -0.27f * k, 0.22f * k), jy = py(y, 0, -0.27f * k, 0.22f * k), jz = pz(z, 0, -0.27f * k, 0.22f * k);
        hinge(open); put(m, jaw, jx, jy, jz, scale, hot, light, gone); hinge(-open);
    }
    /** Turns what is turned already nose down, round its own side. */
    private static void hinge(float a) { float co = cos(a), si = sin(a), x = ux * co + fx * si, y = uy * co + fy * si, z = uz * co + fz * si; fx = fx * co - ux * si; fy = fy * co - uy * si; fz = fz * co - uz * si; ux = x; uy = y; uz = z; }

    // ------------------------------------------------------------------ Gjallar Howl
    private static final float[] HORN_UP = {0.5f, 0, -4.4f, 8, 0, 0.12f, 9.5f, 0, 0, 43, 0, 0, 52, 1, -4.6f};
    private static final float HX = 0.0f, HY = 1.70f, HZ = 0.95f, HYAW = 0.30f, HS = 1.35f;

    /** Out of the snow at his side comes Gjallarhorn on its post. He draws breath, and howls into it: twice a wall of pressed snow and air bursts out of its mouth, comes down and rolls out over everybody. */
    private static void gjallar(MagicMesh m, float t) {
        if (t >= 54) return;
        float up = key(t, HORN_UP), blow = Math.max(span(t, 13.6f, 14.6f, 17, 22), span(t, 25.6f, 26.6f, 29, 35)), shake = 0.018f * blow * sin(t * 7), in = span(t, 7.5f, 11, 13, 14.4f) + 0.8f * span(t, 21.5f, 23.5f, 25, 26.2f);
        turn(HYAW, 0, 0); float bx = px(HX, 0, 0, 1.42f * HS), bz = pz(HZ, 0, 0, 1.42f * HS); put(m, FenrirBModels.POST, bx, up - 0.78f, bz, 0.88f, 0, 0, 0);
        turn(HYAW, -0.10f + shake + 0.05f * blow, shake); put(m, FenrirBModels.HORN, HX, HY + up, HZ, HS, 0.16f * blow, ICE, 0);
        float mx = px(HX, 0, 1.08f * HS, 3.94f * HS), my = py(HY + up, 0, 1.08f * HS, 3.94f * HS), mz = pz(HZ, 0, 1.08f * HS, 3.94f * HS), dx = ux * 0.67f + fx * 0.74f, dy = uy * 0.67f + fy * 0.74f, dz = uz * 0.67f + fz * 0.74f;
        // turf and snow where it comes up and where it goes down
        roll(m, t, 3, bx, bz, 0.4f, 1.7f, 0.7f, 12, (t - 1.5f) / 9, SNOW); roll(m, t, 5, bx, bz, 0.4f, 1.6f, 0.6f, 10, (t - 44.5f) / 8, SNOW);
        splinters(m, 6, 4, bx, 0, bz, 1.2f, 0.7f, 0.6f, (t - 1.5f) / 8);
        // the breath he takes: snow from everywhere bends in to him
        if (in > 0) for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float a = TAU * i / n, e = frac(t * 0.13f + rnd(i, 8)), r0 = 4.4f + rnd(i, 9);
            for (int q = 0; q <= 5; q++) { float f = clamp(e + q * 0.055f), r = r0 * (1 - f) * (1 - f) + 0.25f, g = a + 0.7f * f; m.point(cos(g) * r - 0.1f, 0.35f + 1.25f * f + 0.5f * rnd(i, 10) * (1 - f), sin(g) * r - 0.1f, 0.06f + 0.15f * q / 5f, alpha(q < 3 ? HAZE : WHITE, in * (0.2f + 0.8f * q / 5f) * sin(PI * clamp(e * 1.1f)) * (q == 0 ? 0 : 1))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        // the light deep in the horn, and what bursts out of its mouth
        m.light(px(HX, 0, 0.75f * HS, 3.6f * HS), py(HY + up, 0, 0.75f * HS, 3.6f * HS), pz(HZ, 0, 0.75f * HS, 3.6f * HS), 1.2f, ICE, 0.9f * Math.max(blow, 0.5f * span(t, 9, 13, 14, 15)));
        for (int h = 0; h < 2; h++) {
            float at = h == 0 ? 14 : 26, e = (t - at) / 7;
            if (e > 0 && e < 1) {                                                // the cone of pressed air: three open funnels that follow each other out of the mouth
                for (int j = 0; j < 2; j++) { float f = clamp(e * 1.4f - 0.24f * j); if (f <= 0 || f >= 1) continue; float z = 3.4f * ease(f), r = 1.15f + 2.2f * f, on = sin(PI * f); for (int o = 0; o < 2; o++) { float a = on * (o == 0 ? 0.42f : 1); int body = o == 0 ? HAZE : SNOW; ring(m, z * 0.35f, r * 0.62f, body, 0); ring(m, z * 0.75f, r * 0.90f, body, 0.75f * a); ring(m, z, r, o == 0 ? HAZE : WHITE, a); ring(m, z * 0.94f, r * 1.13f, HAZE, 0); m.turned(o == 0 ? SOFT : FLAME, false, mx, my, mz, dx, dy, dz, 16, o == 0 ? 0 : 4, o == 0 ? 0 : 1.1f, o == 0 ? 0.5f : -f * 0.7f + j * 0.3f, t * 0.03f, 0, EVEN); } }
                for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = clamp(e * 1.25f - 0.25f * rnd(i, 31 + h)), a = i * 2.4f, r = (0.3f + 0.6f * rnd(i, 32)) * (1 + 2.4f * f), z = 4.6f * ease(f) * (0.6f + 0.5f * rnd(i, 33)); if (f <= 0 || f >= 1) continue; float ox = cos(a) * r, oy = sin(a) * r; puff(m, i, t, mx + dx * z + ox, my + dy * z + oy * 0.6f - 3.2f * f * f, mz + dz * z + oy * 0.5f, 0.35f + 0.75f * f, i % 3 == 0 ? HAZE : SNOW, 0.85f * (1 - f) * clamp(f * 8)); }
            }
            wall(m, t, 40 + h * 7, (t - at - 1) / (h == 0 ? 13.5f : 15), h == 0 ? 1.55f : 2.1f, 1.7f, h);
        }
    }
    private static void ring(MagicMesh m, float along, float r, int argb, float on) { m.ring(along, r, alpha(argb, on)); }
    /** A wall of pressed snow that rolls out over the field to 12 blocks, steep in front, with a crest that breaks forward and torn powder over it. */
    private static void wall(MagicMesh m, float t, int salt, float e, float high, float cz, int h) {
        if (e <= 0 || e >= 1) return;
        float r = 1.2f + 11.3f * (0.35f * e + 0.65f * ease(e * 0.9f) / 0.999f), on = clamp(e * 7) * (1 - smooth((e - 0.62f) / 0.38f)), H = high * (0.55f + 0.45f * sin(PI * clamp(e * 1.15f))), z = cz * (1 - e), roll = t * 0.045f;
        int n = m.some(26, 16);
        for (int o = 0; o < 2; o++) {
            for (int j = 0; j < 6; j++) for (int i = 0; i <= n; i++) {
                float a = TAU * i / n, lump = 1 + 0.20f * sin(a * 5 + salt) + 0.13f * sin(a * 9 - t * 0.25f + salt), y = PROFILE[j * 2 + 1] * H * lump, x = r + (PROFILE[j * 2] + (o == 1 ? 0.05f : 0)) * H * 0.95f;
                m.node(cos(a) * x, 0.02f + y, z + sin(a) * x, o == 0 ? 0.5f : 6 * i / (float) n, o == 0 ? 0.5f : j * 0.30f - roll * 2.2f, alpha(o == 1 ? j < 2 ? HAZE : SNOW : blend(blend(BLUE, HAZE, 0.35f), HAZE, j / 4f), on * FULL[j] * (o == 0 ? 0.88f : 0.72f)));
            }
            m.net(o == 0 ? SOFT : FLAME, false, n + 1);
        }
        for (int i = 0, k = m.some(28, 12); i < k; i++) { float a = i * 2.4f + salt, f = frac(rnd(i, salt) + t * 0.09f); puff(m, i, t, cos(a) * (r + H * (0.5f - 1.5f * f)), H * (0.85f + 0.5f * f), z + sin(a) * (r + H * (0.5f - 1.5f * f)), (0.30f + 0.45f * f) * H * 0.62f, SNOW, 0.75f * on * (1 - f) * clamp(f * 6)); }
    }
    /** The cut through the wall: outwards and up, from its front foot over the crest to its long back; and how much of each row is there. */
    private static final float[] PROFILE = {0.30f, 0, 0.42f, 0.50f, 0.62f, 0.92f, 0.20f, 1.05f, -0.75f, 0.62f, -2.1f, 0.02f}, FULL = {0.9f, 1, 1, 0.95f, 0.55f, 0};

    // ------------------------------------------------------------------ Iron-Fang Bite
    private static final float[] JAW_OVER = {0, 0, 0.10f, 3.2f, 0, 0.16f, 6.2f, 0, 1.02f, 9.6f, 0, 1.16f, 12, 1, 0.33f, 13, 0, 0.42f, 14.5f, 0, 0.34f, 23, 0, 0.36f, 27, 0, 0.75f, 33, 0, 0.8f}, JAW_UNDER = {0, 0, -0.05f, 3.2f, 0, -0.05f, 6.2f, 0, -0.30f, 9.6f, 0, -0.34f, 12, 1, 0.24f, 14, 0, 0.20f, 23, 0, 0.2f, 27, 0, 0, 33, 0, 0};
    private static final float[] JAW_UP = {0, 0, -2.2f, 3.6f, 0, 0.62f, 9.6f, 0, 0.58f, 12, 1, 0.98f, 23, 0, 0.98f, 33, 1, -1.8f};
    private static final float BZ = 1.75f, PREY = 3.5f;

    /** An iron wolf's jaw comes up round the prey and stands open under and over it, frost dripping from its teeth. It slams shut in a shower of sparks and worries what it holds; red life runs out of the bite back to him. */
    private static void bite(MagicMesh m, float t) {
        if (t >= 34) return;
        float y = key(t, JAW_UP), over = key(t, JAW_OVER), under = key(t, JAW_UNDER), worry = span(t, 13, 14, 20, 23) * 0.10f * sin(t * 1.9f), tremble = 0.012f * span(t, 6, 9, 10, 11) * sin(t * 6), hot = 0.55f * clamp(1 - Math.abs(t - 12.2f) / 2.2f), gone = clamp((t - 25) / 8);
        turn(worry, over + tremble, worry * 0.6f); put(m, FenrirBModels.JAWUP, 0, y, BZ, 1.22f, hot, GOLD, gone);
        float nx = px(0, 0, 0.7f * 1.22f, 0.9f * 1.22f), ny = py(y, 0, 0.7f * 1.22f, 0.9f * 1.22f), nz = pz(BZ, 0, 0.7f * 1.22f, 0.9f * 1.22f), lx = sx * 0.55f, ly = sy * 0.55f, lz = sz * 0.55f, eye = span(t, 3, 6, 22, 27), tx = px(0, 0, -0.2f, 2.7f), ty = py(y, 0, -0.2f, 2.7f), tz = pz(BZ, 0, -0.2f, 2.7f);
        turn(worry, under - tremble, worry * 0.6f); put(m, FenrirBModels.JAWLOW, 0, y, BZ, 1.22f, hot, GOLD, gone);
        for (int s = -1; s <= 1; s += 2) { m.sprite(SOFT, true, nx + lx * s, ny + ly * s, nz + lz * s, 0.55f, 0, alpha(ICE, 0.8f * eye)); for (int q = 0; q <= 4; q++) { float f = q / 4f; m.point(nx + lx * s * (1 + 0.5f * f), ny + 0.03f + 0.35f * f + 0.05f * sin(t * 0.6f + q), nz + lz * s - 0.9f * f, 0.13f * (1 - f) + 0.01f, alpha(blend(WHITE, BLUE, f), eye * (1 - f))); } m.ribbon(RIBBON, true, 1, -t * 0.1f); }
        roll(m, t, 11, 0, BZ + 0.8f, 0.8f, 2.6f, 0.6f, 14, (t - 1) / 9, SNOW); splinters(m, 7, 12, 0, 0, BZ + 1, 1.8f, 0.8f, 0.6f, (t - 1) / 8);
        // cold breath runs down between the teeth while it stands open
        float wait = span(t, 5, 7, 10.5f, 12);
        for (int i = 0, n = m.some(12, 7); i < n && wait > 0; i++) { float f = frac(t * 0.10f + rnd(i, 13)); puff(m, i, t, (rnd(i, 14) - 0.5f) * 1.7f, mix(ty, 0.3f, f), mix(tz, PREY, 0.3f + 0.4f * f) - 0.6f * rnd(i, 15), 0.16f + 0.26f * f, blend(ICE, SNOW, 0.75f), 0.55f * wait * sin(PI * f)); }
        // the slam
        float e = (t - 11.8f) / 9;
        if (e > 0 && e < 1) {
            m.light(0, 1.15f, PREY + 0.3f, 2.0f, GOLD, 1.0f * (1 - e) * (1 - e));
            for (int s = -1; s <= 1; s += 2) { sparks(m, m.some(16, 9), 17 + s, s * 0.9f, 1.15f, PREY - 0.2f, 2.6f, 0.9f, e, s > 0 ? GOLD : AMBER); }
            for (int i = 0; i < 9; i++) { float a = -0.3f + 3.7f * i / 8, k = ease(e * 1.4f); m.streak(SOFT, true, cos(a) * (0.9f + 1.0f * k), 1.15f + 0.3f * sin(i * 2.1f), PREY + sin(a) * (0.6f + 1.2f * k) - 0.3f, cos(a) * 0.9f, 0.15f, sin(a) * 0.9f, 0.14f * (1 - e), alpha(AMBER, 0), alpha(CREAM, 1 - e)); }
            roll(m, t, 19, 0, PREY, 0.7f, 2.8f, 0.5f, 12, e, SNOW);
        }
        // the thread of life
        float draw = clamp((t - 13.2f) / 5), end = clamp((t - 24) / 7), on = span(t, 13.2f, 14.5f, 25, 31.5f);
        if (on > 0) {
            for (int j = 0; j < 3; j++) for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 12; q++) { float f = q / 12f, z = mix(PREY - 0.3f, 0.30f, f), k = sin(PI * f), a = t * 0.24f - f * 5 + j * 2.1f; m.point((j - 1) * 1.75f * k + 0.16f * k * cos(a), 1.15f + (j == 1 ? 2.1f : 0.45f) * k + 0.16f * k * sin(a), z, (o == 0 ? 0.30f : 0.10f) * (0.5f + 0.5f * sin(f * 9 - t * 0.9f + j)) + 0.02f, alpha(o == 0 ? BLOOD : j == 0 ? 0xFFFF8A78 : RED, on * clamp((draw * 1.15f - f) * 8) * clamp((f - end * 1.1f + 0.1f) * 8) * (o == 0 ? 0.75f : 1))); }
                m.ribbon(o == 0 ? SOFT : RIBBON, o == 1, o == 0 ? 0 : 1.5f, o == 0 ? 0.5f : -t * 0.12f);
            }
            float in = clamp((t - 17) / 3) * on; m.sprite(SOFT, false, 0, 1.2f, 0.42f, 0.55f, 0, alpha(BLOOD, 0.5f * in)); m.light(0, 1.2f, 0.42f, 0.55f + 0.1f * sin(t * 0.9f), RED, 0.7f * in);
            for (int i = 0; i < 9; i++) { float f = frac(t * 0.13f + rnd(i, 21)), a = i * 2.4f; m.streak(SOFT, false, cos(a) * 0.45f * (0.6f + f), 1.2f - 1.15f * f * f, PREY + sin(a) * 0.45f * (0.6f + f), 0, 0.10f, 0, 0.055f, alpha(RED, 0.9f * on * (1 - f)), alpha(BLOOD, on * (1 - f))); }
        }
    }

    // ------------------------------------------------------------------ Skoll's Chase
    private static final float RUN = 17.6f;
    /** How far they have run by tick t; what stands in the world is drawn that much nearer. */
    private static float ran(float t) { float u = 1 - clamp((t - 6.5f) / 10); return RUN * (1 - (float) Math.pow(u, 1.7)); }
    private static float past(float z) { return 6.5f + 10 * (1 - (float) Math.pow(clamp(1 - z / RUN), 1 / 1.7)); }
    private static final Props.Model[] RIME = {FenrirBModels.RIME0, FenrirBModels.RIME1, FenrirBModels.RIME2};

    /** Skoll, who hunts the sun, comes out of the snow at his side and shakes himself. Then both run: the great wolf at full stretch beside him, and behind them the ground breaks open into a crooked line of ice blades with lightning running along it. At the end the wolf leaps on alone and is sparks. */
    private static void skoll(MagicMesh m, float t) {
        if (t >= 34) return;
        float b = ran(t), speed = span(t, 6, 7.5f, 14, 18);
        // the track
        for (int k = 0; k < 10; k++) {
            float z = 0.9f + 1.75f * k, at = past(z + 1.1f), g = back((t - at) / 2.6f), sink = smooth((t - 21 - 0.45f * k) / 5); if (t < at || sink >= 1) continue;
            float s = k % 2 == 0 ? 1 : -1, x = track(z) + s * 0.14f; turn(0.35f * s * rnd(k, 51), 0, 0.22f * s); put(m, RIME[k % 3], x, -1.6f * sink - 0.25f * (1 - g), z - b, (1.25f + 0.45f * rnd(k, 52)) * g, 0.5f * clamp(1 - (t - at) / 4), GOLD, 0);
            float e = (t - at) / 6; if (e > 0 && e < 1) for (int i = 0; i < 2; i++) puff(m, i + k, t, x + (i * 2 - 1) * (0.3f + 0.7f * e), 0.2f + 0.4f * e, z - b, 0.22f + 0.4f * e, SNOW, 0.7f * (1 - e));
        }
        float till = Math.min(RUN + 0.4f, b + 0.2f), on = clamp((t - 7) / 1.5f) * (1 - smooth((t - 22) / 7));
        if (on > 0) {
            for (int o = 0; o < 2; o++) { for (int q = 0; q <= 16; q++) { float z = mix(0.6f, till, q / 16f); m.point(track(z), 0.05f, z - b, o == 0 ? 0.75f : 0.24f, alpha(o == 0 ? DEEP : ICE, on * (o == 0 ? 0.65f : 0.8f) * (q == 0 || q == 16 ? 0.1f : 1))); } m.blade(SOFT, o == 1, 0, 0.5f, 1, 0, 0); }
            for (int i = 0; i < 2; i++) { float f = frac(t * 0.11f + i * 0.5f), z0 = mix(0.8f, till, f), z1 = Math.min(till, z0 + 4.2f); if (z1 - z0 > 0.8f) arc(m, t, i * 7, track(z0), 0.75f, z0 - b, track(z1), 0.55f, z1 - b, 0.055f, 0.55f, on * sin(PI * f), 1); }
        }
        // the wolf
        float born = ease((t - 0.5f) / 4.5f), leap = clamp((t - 16) / 7), gone = clamp((t - 18.5f) / 5), x = 1.55f, z = -0.2f + 0.7f * smooth((t - 6) / 4) + 5.6f * leap, shiver = span(t, 3, 3.8f, 4.6f, 5.6f) * sin(t * 4.2f), phase = (t - 6.2f) * 0.98f, lift = speed > 0 ? 0.13f * speed * sin(phase * 2 + 0.6f) : 0;
        if (born > 0.02f && gone < 1) {
            float y = 1.42f - 1.7f * (1 - born) - 0.12f * span(t, 4, 5.8f, 6, 7.2f) + lift + 1.7f * sin(PI * 0.62f * leap), pitch = 0.10f * sin(phase + 1) * speed + 0.32f * (leap > 0 ? cos(PI * leap) * sin(PI * Math.min(1, leap * 3) / 2) : 0), stretch = Math.max(speed, leap > 0 ? 1 - 0.4f * leap : 0);
            runner(m, x, y, z, pitch, 0.10f * shiver, 1.12f, phase, stretch, 0.30f + 0.18f * speed, gone * 0.9f, GOLD, gone);
            m.sprite(SOFT, false, x, 0.05f, z, 1.2f, 0, alpha(NIGHT, 0.35f * born * (1 - gone)));
        }
        roll(m, t, 55, x, -0.2f, 0.4f, 1.9f, 0.8f, 14, (t - 0.3f) / 8, SNOW);
        // the sun's fire in its fur, torn back by the run; and wind over both of them
        float fire = span(t, 5, 7.5f, 17, 22);
        if (fire > 0) for (int j = 0; j < 7; j++) { float s = j % 2 == 0 ? 1 : -1, y0 = 1.35f + 0.22f * j * 0.6f; for (int q = 0; q <= 7; q++) { float f = q / 7f; m.point(x + s * (0.30f + 0.10f * j * 0.3f) + 0.16f * sin(t * 0.8f - f * 5 + j), y0 + 0.30f * f + 0.12f * sin(t * 0.9f + j * 2 - f * 6), z + 0.9f - 0.28f * j - 2.9f * f * (0.5f + 0.5f * speed), 0.17f * (1 - f) + 0.02f, alpha(blend(GOLD, EMBER, f * 1.2f), 0.75f * fire * (1 - f) * clamp(f * 6))); } m.ribbon(FLAME, true, 1.1f, t * 0.16f + j * 0.3f); }
        if (speed > 0) for (int j = 0; j < 8; j++) { float a = -0.5f + 4.1f * j / 7, r = 1.0f + 0.35f * rnd(j, 56), f0 = frac(t * 0.21f + rnd(j, 57)); for (int q = 0; q <= 5; q++) { float f = q / 5f; m.point(0.3f + cos(a) * r * 1.1f, 1.0f + sin(a) * r * 0.9f, 2.2f - 5.5f * f0 - 1.9f * f, 0.05f * sin(PI * f) + 0.008f, alpha(j % 3 == 0 ? GOLD : SNOW, 0.8f * speed * sin(PI * f) * sin(PI * f0))); } m.ribbon(SOFT, false, 0, 0.5f); }
        if (leap > 0.1f) sparks(m, m.some(26, 14), 58, x, 2.4f, z + 1, 2.4f, 0.8f, (t - 18.5f) / 10, GOLD);
    }
    private static float track(float z) { return 0.45f + 0.42f * sin(z * 0.85f) + 0.16f * sin(z * 2.1f + 1); }

    /** Skoll at full gallop: {@code phase} of the run, {@code stretch} 0 = he stands .. 1 = his legs reach as far as they go. x y z is the middle of his chest. */
    private static void runner(MagicMesh m, float x, float y, float z, float pitch, float roll, float s, float phase, float stretch, float open, float hot, int light, float gone) {
        turn(roll * 0.5f, pitch, roll); put(m, FenrirBModels.SKOLLTRUNK, x, y, z, s, hot, light, gone);
        for (int k = 0; k < 4; k++) {
            boolean front = k < 2; float q = k % 2 == 0 ? 1 : -1, lag = (front ? 0 : 2.5f) + (k % 2 == 0 ? 0 : 0.55f), a = stretch * (front ? 0.95f : 0.85f) * sin(phase + lag) + (front ? 0.05f : -0.05f), fold = stretch * 0.95f * clamp(0.5f + 0.7f * cos(phase + lag)), knee = front ? -fold : fold * 0.8f - 0.25f * stretch;
            turn(roll * 0.5f, pitch, roll); float hx = px(x, q * 0.30f * s, -0.18f * s, (front ? 0.42f : -1.22f) * s), hy = py(y, q * 0.30f * s, -0.18f * s, (front ? 0.42f : -1.22f) * s), hz = pz(z, q * 0.30f * s, -0.18f * s, (front ? 0.42f : -1.22f) * s);
            turn(0, pitch + a, 0); put(m, front ? FenrirBModels.SKOLLARM : FenrirBModels.SKOLLTHIGH, hx, hy, hz, s, hot, light, gone);
            float down = front ? 0.62f : 0.60f, fore = front ? 0 : 0.12f, kx = px(hx, 0, -down * s, fore * s), ky = py(hy, 0, -down * s, fore * s), kz = pz(hz, 0, -down * s, fore * s);
            turn(0, pitch + a + knee, 0); put(m, front ? FenrirBModels.SKOLLSHIN : FenrirBModels.SKOLLHOCK, kx, ky, kz, s, hot, light, gone);
        }
        turn(roll * 0.5f, pitch, roll); float nx = px(x, 0, 0.56f * s, 1.24f * s), ny = py(y, 0, 0.56f * s, 1.24f * s), nz = pz(z, 0, 0.56f * s, 1.24f * s), tx = px(x, 0, 0.05f * s, -1.55f * s), ty = py(y, 0, 0.05f * s, -1.55f * s), tz = pz(z, 0, 0.05f * s, -1.55f * s);
        turn(0.12f * sin(phase), pitch * 0.3f + mix(-0.95f, 0.12f, stretch) + 0.14f * stretch * sin(phase + 0.8f), 0); put(m, FenrirBModels.SKOLLTAIL, tx, ty, tz, s, hot, light, gone);
        head(m, FenrirBModels.SKOLLHEAD, FenrirBModels.SKOLLJAW, nx, ny, nz, roll * 1.5f, pitch * 0.4f - 0.06f + 0.05f * sin(phase), roll * 2, 0.62f, s, open, hot, light, gone);
        for (int q = -1; q <= 1; q += 2) { float k = 0.62f * s, ex = px(nx, q * 0.30f * k, 0.25f * k, 0.60f * k), ey = py(ny, q * 0.30f * k, 0.25f * k, 0.60f * k), ez = pz(nz, q * 0.30f * k, 0.25f * k, 0.60f * k); m.sprite(SOFT, true, ex, ey, ez, 0.26f * s, 0, alpha(AMBER, 0.85f * (1 - gone))); for (int i = 0; i <= 4; i++) { float f = i / 4f; m.point(ex, ey + 0.10f * f, ez - 1.0f * f * (0.3f + 0.7f * stretch), 0.055f * (1 - f) + 0.005f, alpha(blend(CREAM, EMBER, f), (1 - gone) * (1 - f))); } m.ribbon(SOFT, true, 0, 0.5f); }
    }

    // ------------------------------------------------------------------ Ice Spear Rain
    private static final float[] SHOT = {20, 23, 26, 29, 32, 35}, PREY4 = {1.2f, 10.5f, -3.6f, 12.5f, 4.4f, 13.5f, -1.2f, 15.5f};
    private static final int[] WHO = {2, 1, 0, 3, 2, 1};

    /** Behind him six forged spears push up out of the ground in a fan, their cloths frozen stiff. They lift, tilt and take aim; then they go one after the other, and stand where they struck. */
    private static void spears(MagicMesh m, float t) {
        if (t >= 56) return;
        for (int k = 0; k < 6; k++) {
            float f = (k - 2.5f) / 2.5f, from = 1 + 1.1f * (k % 2 == 0 ? k / 2 : 5 - k / 2), hit = SHOT[k], go = hit - 4.2f, up = back((t - from) / 5.5f), free = smooth((t - 9.5f - 0.3f * k) / 4), aim = smooth((t - 12 - 0.4f * k) / 4), left = 1 - smooth((t - 46 - 0.8f * k) / 5.5f);
            if (t <= from || left <= 0) continue;
            int who = m.places > 0 ? k : WHO[k]; float sideX = 0.55f * sin(k * 2.4f + 0.8f), sideZ = 0.42f * cos(k * 2.4f), qx = spot(m, PREY4, who, 0) + sideX, qy = spot(m, PREY4, who, 1), qz = spot(m, PREY4, who, 2) + sideZ;
            float x0 = 2.9f * f, z0 = -1.55f + 0.75f * f * f, y0 = mix(-3.9f, -0.55f, up) + 1.75f * free + 0.06f * sin(t * 0.3f + k) * free, lx = 0.30f * f, ly = 1, lz = -0.06f;
            // where its middle hangs when it aims, and which way
            float mx = x0 + lx * 1.8f, my = y0 + 1.8f, mz = z0, dx = qx - mx, dy = qy + 1.0f - my, dz = qz - mz, l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;
            float vx = mix(lx, dx, aim), vy = mix(ly, dy, aim) + 0.25f * sin(PI * aim), vz = mix(lz, dz, aim), draw = 0.55f * smooth((t - go + 2.4f) / 2) * clamp((go - t) * 4 + 1), hot = 0;
            if (t < go) { along(vx, vy, vz, 0.35f * f + 0.3f); put(m, FenrirBModels.SPEAR, mx - ux * (1.8f + draw), my - uy * (1.8f + draw), mz - uz * (1.8f + draw), 1, 0.25f * span(t, go - 3, go - 0.5f, go, go + 1), ICE, 0); }
            else {
                float e = clamp((t - go) / 4.2f), g = e * e * 0.35f + e * 0.65f, bend = 1.1f * sin(PI * g), ex = 0.16f * f, ey = -0.86f, ez = 0.48f, tipX = qx, tipY = qy - 0.55f, tipZ = qz, tx = mix(mx + dx * 1.9f, tipX, g), ty = mix(my + dy * 1.9f, tipY, g * g * 0.5f + g * 0.5f) + bend * 0.4f, tz = mix(mz + dz * 1.9f, tipZ, g), turn = smooth(g * 1.2f - 0.2f), quiver = e >= 1 ? 0.05f * sin((t - hit) * 3.4f) * (float) Math.exp(-(t - hit) * 0.35f) : 0;
                along(mix(dx, ex, turn) + quiver, mix(dy, ey, turn), mix(dz, ez, turn), 0.35f * f + 0.3f); put(m, FenrirBModels.SPEAR, tx - ux * 3.7f, ty - uy * 3.7f, tz - uz * 3.7f, 1, 0.6f * clamp(1 - (t - hit) / 5) * clamp(e * 3), 0xFFBFF0FF, 1 - left);
                if (e < 1 || t < hit + 4) for (int o = 0; o < 3; o++) { for (int q = 0; q <= 8; q++) { float b = q / 8f, h = clamp(g - 0.42f * b), hx = mix(mx, tipX - ex * 1.8f, h), hy = mix(my, tipY + 1.5f, h * h * 0.5f + h * 0.5f) + 0.44f * sin(PI * h), hz = mix(mz, tipZ - ez * 1.8f, h); m.point(hx, hy, hz, (o == 0 ? 0.42f : o == 1 ? 0.24f : 0.07f) * (1 - b) + 0.01f, alpha(o == 0 ? BLUE : o == 1 ? ICE : WHITE, (1 - b) * (o == 0 ? 0.5f : 0.8f) * (1 - smooth((t - hit) / 4)))); } m.ribbon(o == 1 ? FLAME : SOFT, o > 0, o == 1 ? 1.2f : 0, o == 1 ? t * 0.2f : 0.5f); }
            }
            // earth and snow where it comes up
            roll(m, t, 60 + k, x0, z0, 0.15f, 0.9f, 0.45f, 5, (t - from) / 7, SNOW);
            float burst = (t - hit) / 9;
            if (burst > 0 && burst < 1) {
                splinters(m, 5, 70 + k, qx, qy + 0.1f, qz, 1.5f, 0.75f, 0.75f, burst); m.light(qx, qy + 0.4f, qz, 1.3f, ICE, (1 - burst) * (1 - burst)); roll(m, t, 80 + k, qx, qz, 0.2f, 1.7f, 0.8f, 7, burst, SNOW);
                for (int i = 0; i < 6; i++) { float a = i * 1.05f + k, r = 0.25f + 1.1f * ease(burst * 1.5f); m.streak(SOFT, false, qx + cos(a) * r * 0.5f, qy + 0.1f + 0.5f * burst, qz + sin(a) * r * 0.5f, cos(a) * 0.55f, 0.75f * (1 - burst), sin(a) * 0.55f, 0.16f * (1 - burst), alpha(BLUE, 0.4f * (1 - burst)), alpha(SNOW, 1 - burst)); }
            }
            // rime that spreads round the foot of it while it stands
            float rime = clamp((t - hit) / 5) * left; if (rime > 0) m.sign(RIME_, false, qx, qy + 0.04f + 0.004f * k, qz, 0, 1, 0, 1.05f * ease(rime), k, alpha(SNOW, 0.85f * rime));
        }
        float cold = span(t, 3, 9, 16, 34);
        for (int i = 0, n = m.some(16, 8); i < n && cold > 0; i++) { float e = frac(t * 0.05f + rnd(i, 91)); puff(m, i, t, (rnd(i, 92) - 0.5f) * 6.6f, 0.1f + 0.7f * e, -1.4f - 0.8f * rnd(i, 93), 0.26f + 0.4f * e, HAZE, 0.5f * cold * sin(PI * e)); }
    }
    /** One arm of a snow crystal, laid flat, makes the frost on the ground. */
    private static final int RIME_ = MagicMesh.CRACK;

    // ------------------------------------------------------------------ Chain Web
    private static final float WZ = 8, WR = 3.55f;
    /** Four carved stakes with wolves' heads shoot up round the place. Each spits a golden chain that bites into the foot of the stake across; the four cross over whoever stands there, pull tight, and hum. */
    private static void web(MagicMesh m, float t) {
        if (t >= 58) return;
        m.hold(WZ);
        float off = clamp((t - 48) / 8), tight = smooth((t - 14.5f) / 2.5f), hum = span(t, 16, 19, 46, 50), jolt = 0.10f * (float) Math.exp(-Math.max(0, t - 16) * 0.4f) * sin(t * 4.5f) * (t > 15.5f ? 1 : 0);
        for (int k = 0; k < 4; k++) {
            float a = TAU * (k + 0.5f) / 4 + 0.12f, x = cos(a) * WR, z = WZ + sin(a) * WR, from = 1 + 1.2f * k, up = back((t - from) / 4.5f), y = -3.6f * (1 - up) - 3.7f * smooth((off - 0.25f * rnd(k, 95)) * 1.5f), yaw = (float) Math.atan2(-cos(a), -sin(a));
            if (t > from) { turn(yaw, 0.03f * hum * sin(t * 0.8f + k) - 0.06f * tight * (1 - off), 0); put(m, FenrirBModels.STAKE, x, y, z, 1.12f, 0.5f * span(t, 9.5f, 10.5f, 11, 14), GOLD, 0); }
            for (int s = -1; s <= 1; s += 2) { float ex = px(x, s * 0.23f, 3.18f, 0.60f), ey = py(y, s * 0.23f, 3.18f, 0.60f), ez = pz(z, s * 0.23f, 3.18f, 0.60f); if (ey > 0.1f && t > from) m.sprite(SOFT, true, ex, ey, ez, 0.26f, 0, alpha(ICE, 0.85f * clamp((t - from - 3) / 3) * (1 - off))); }
            roll(m, t, 100 + k, x, z, 0.4f, 1.6f, 0.7f, 8, (t - from) / 8, k % 2 == 0 ? SNOW : HAZE); roll(m, t, 110 + k, x, z, 0.4f, 1.4f, 0.5f, 6, (t - 50) / 7.5f, SNOW);
            // the chain: from the jaws, over the middle, down to the foot of the stake across
            float grow = clamp((t - 9.5f - 0.4f * k) / 5.2f), hx = x - cos(a) * 0.95f, hy = 2.80f, hz = z - sin(a) * 0.95f, gx = -cos(a) * (WR - 0.5f), gz = WZ - sin(a) * (WR - 0.5f), side = (k - 1.5f) * 0.18f; if (grow <= 0 || off >= 1) continue;
            int n = 6;
            for (int i = 0; i < n; i++) {
                float f = (i + 0.35f) / n; if (f > grow * 1.02f) break;
                float sag = mix(0.9f, 0.10f, tight), wave = (1 - tight) * 0.6f * sin(f * 9 - t * 1.3f + k), drop = smooth(off * 1.6f - 0.3f * rnd(i, 96)), f0 = f - 0.03f, f1 = f + 0.03f;
                float qx = mix(hx, gx, f) - sin(a) * (side + wave * 0.5f), qz = mix(hz, gz, f) + cos(a) * (side + wave * 0.5f), qy = mix(hy, 0.32f, f) + 0.55f * sin(PI * f) * (1 - sag) + wave + jolt * sin(PI * f) + 0.02f * hum * sin(t * 2.6f + i), slope = (0.32f - hy) + 0.55f * PI * cos(PI * f) * (1 - sag);
                qy = Math.max(0.22f, qy * (1 - drop) + 0.2f * drop);
                along(gx - hx, slope * (1 - drop), gz - hz, (i % 2 == 0 ? 0.78f : -0.78f)); float lit = Math.max(0.6f * clamp(1 - Math.abs(t - 16.5f) / 2.5f), 0.35f * hum * (float) Math.pow(0.5f + 0.5f * sin(t * 0.42f - i * 0.9f + k), 5));
                put(m, FenrirBModels.LINK, qx - ux * 0.02f, qy, qz - uz * 0.02f, 2.2f, lit, CREAM, off <= 0 ? 0 : clamp(off * 1.5f - 0.4f * rnd(i, 97) - 0.1f));
            }
            if (grow > 0.98f) { float e = (t - 14.8f - 0.4f * k) / 7; sparks(m, 8, 120 + k, gx, 0.3f, gz, 1.3f, 0.7f, e, GOLD); if (e > 0 && e < 1) m.light(gx, 0.4f, gz, 0.9f, GOLD, 1 - e); }
            else m.light(mix(hx, gx, grow), mix(hy, 0.4f, grow), mix(hz, gz, grow), 0.5f, GOLD, 0.8f);
            // what the chain hums: a thread of light along it
            if (hum > 0) { for (int q = 0; q <= 8; q++) { float f = q / 8f; m.point(mix(hx, gx, f) - sin(a) * side, mix(hy, 0.32f, f) + 0.50f * sin(PI * f) + 0.10f * sin(PI * f) * sin(t * 2.2f + f * 12), mix(hz, gz, f) + cos(a) * side, 0.20f, alpha(GOLD, 0.5f * hum * (0.4f + 0.6f * sin(f * 8 - t * 0.6f + k)) * (q == 0 || q == 8 ? 0 : 1))); } m.ribbon(SOFT, true, 0, 0.5f); }
        }
        float shut = (t - 15.8f) / 9; roll(m, t, 130, 0, WZ, 0.4f, 3.2f, 0.5f, 14, shut, SNOW); if (shut > 0 && shut < 1) m.light(0, 1.6f, WZ, 2.0f, GOLD, 0.8f * (1 - shut) * (1 - shut));
        m.sprite(SOFT, false, 0, 0.8f, WZ, 1.7f, 0, alpha(DEEP, 0.28f * hum));
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Chain Snap Nova
    private static final int LINKS = 27;
    private static final float[] LOOP = {0, 0, 9.0f, 13, 0, 9.0f, 24, 0, 7.6f, 30, 0, 7.4f};

    /** Gleipnir itself, links as big as a man, creeps out of the ground and lies round the whole field. It is drawn tight, its front bends in to the last link before his claws. That one glows white, cracks and breaks, and the whole loop is flung outward and up. */
    private static void snap(MagicMesh m, float t) {
        if (t >= 72) return;
        float e = Math.max(0, t - 30), r = key(t, LOOP), pull = smooth((t - 12) / 11), strain = span(t, 18, 27, 29.5f, 30.2f), left = 1 - smooth((t - 56) / 14);
        for (int i = 0; i < LINKS; i++) {
            float o = (i + 1 - (LINKS + 1) / 2f) / ((LINKS + 1) / 2f), a = o * PI, late = Math.abs(1 - Math.abs(o)) * 9, g = back((t - 0.5f - late) / 4); if (t < 0.5f + late) continue;      // 0 = behind him, +-1 = the front; it comes up behind him first and closes in front
            a = PI * (0.5f + o * (1 - 0.018f)) + PI; float x = shapeX(a, r, pull), z = shapeZ(a, r, pull), x1 = shapeX(a + 0.03f, r, pull), z1 = shapeZ(a + 0.03f, r, pull), y = mix(0.42f, 1.05f + 0.16f * sin(i * 1.7f) * (1 - pull), pull) - 1.5f * (1 - clamp(g)) + 0.05f * strain * sin(t * 5 + i * 2), tx = x1 - x, tz = z1 - z, l = len(tx, 0, tz), wild = rnd(i, 141);
            if (e <= 0) along(tx, 0.06f * sin(i * 2.3f), tz, i % 2 == 0 ? 0.35f : 0.35f + PI / 2);
            else {                                                               // torn loose: it flies out, tumbles, comes down far away
                float f = clamp(e / 26), d = len(x, 0, z), out = 7.5f * ease(e / 24) * (0.8f + 0.5f * wild); x += x / d * out; z += z / d * out; y = Math.max(0.35f, 1.05f + (2.6f + 2.6f * wild) * 4 * f * (1 - f) * 0.95f);
                float sp = f < 1 ? e * (0.16f + 0.12f * wild) : 26 * (0.16f + 0.12f * wild), c0 = cos(sp), s0 = sin(sp) * (1 - 0.85f * smooth((f - 0.75f) * 4)); along(tx / l * c0 + x / d * s0 * 0.7f, s0 * (0.6f + wild), tz / l * c0 + z / d * s0 * 0.7f, (i % 2 == 0 ? 0.35f : 1.92f) + sp * 0.6f);
            }
            put(m, FenrirBModels.GREATLINK, x, y, z, 0.93f * clamp(g * 1.2f), Math.max(0.35f * strain * (float) Math.pow(0.5f + 0.5f * sin(t * 1.1f - Math.abs(o) * 14), 3), 0.75f * clamp(1 - e / 6) * (e > 0 ? 1 : 0)), CREAM, 1 - left);
            float b = (t - 0.5f - late) / 7; if (b > 0 && b < 1 && i % 2 == 0) for (int q = 0; q < 2; q++) puff(m, i + q, t, x + (rnd(q, i) - 0.5f) * 1.2f, 0.2f + 0.5f * b, z + (rnd(q, i + 1) - 0.5f) * 1.2f, 0.35f + 0.5f * b, SNOW, 0.7f * (1 - b));
        }
        // the last link, before his claws
        float g = back((t - 10.5f) / 4), hot = smooth((t - 17) / 11), lx = shapeX(PI / 2, r, pull), lz = shapeZ(PI / 2, r, pull), ly = mix(0.42f, 1.15f, pull) + 0.03f * strain * sin(t * 6);
        if (t > 10.5f && e <= 0) {
            along(1, 0, 0, 0.35f); put(m, FenrirBModels.GREATLINK, lx, ly, lz, 1.10f * clamp(g), 0.92f * hot, 0xFFFFFCEC, 0);
            m.halo(lx, ly, lz, 0.9f, 1.4f + 1.4f * hot, alpha(AMBER, 0.75f * hot)); spirit(m, FenrirBModels.GREATLINK, lx, ly, lz, 1.13f, SOFT, true, 1, 0, 0xFFFFD890, WHITE, 1.1f * hot * hot);
            for (int i = 0; i < 7; i++) { float a = i * 0.9f + 0.2f, k = smooth((t - 20 - i * 0.9f) / 3), l = 0.7f + 1.1f * rnd(i, 143); if (k <= 0) continue; for (int o = 0; o < 2; o++) { m.point(lx + cos(a) * 0.25f, ly + sin(a) * 0.35f, lz, 0.02f, alpha(GOLD, 0)); m.point(lx + cos(a) * (0.25f + l * 0.4f * k), ly + sin(a) * (0.35f + l * 0.4f * k), lz, o == 0 ? 0.22f : 0.06f, alpha(o == 0 ? AMBER : CREAM, k * (o == 0 ? 0.6f : 1))); m.point(lx + cos(a) * (0.3f + l * k), ly + sin(a) * (0.4f + l * k), lz, 0.01f, alpha(GOLD, 0)); m.ribbon(SOFT, true, 0, 0.5f); } }
            for (int i = 0; i < 2; i++) if (strain > 0) arc(m, t, 145 + i * 9, lx, ly, lz, shapeX(PI / 2 + (i * 2 - 1) * 0.55f, r, pull), 1.2f, shapeZ(PI / 2 + (i * 2 - 1) * 0.55f, r, pull), 0.06f, 0.5f, strain, 1);
        }
        if (e > 0) {
            float f = clamp(e / 20);
            for (int s = -1; s <= 1; s += 2) { float x = lx + s * (0.35f + 4.2f * ease(f)), y = Math.max(0.35f, ly + 2.6f * 4 * f * (1 - f) * 0.9f - 0.6f * f), z = lz + 1.4f * ease(f); along(-s * cos(e * 0.30f), sin(e * 0.30f) * 0.9f * (1 - smooth(f * 3 - 2)), 0.2f, 0.35f + e * 0.12f); put(m, FenrirBModels.HALFLINK, x, y, z, 1.10f, 0.95f * (1 - smooth(e / 16)), CREAM, 1 - left); spirit(m, FenrirBModels.HALFLINK, x, y, z, 1.12f, SOFT, true, 1, 0, 0xFFFFC870, WHITE, 1.1f * (1 - smooth(e / 14))); if (e < 14) m.light(x, y, z, 0.9f, GOLD, 1 - e / 14); }
            float k = e / 10; if (k < 1) { m.light(lx, ly, lz, 3.4f, GOLD, (1 - k) * (1 - k)); for (int i = 0; i < 14; i++) { float a = TAU * i / 14 + 0.2f * rnd(i, 151), q = ease(k); m.streak(SOFT, true, lx + cos(a) * (0.5f + 3.4f * q), ly + sin(a) * (0.4f + 2.3f * q) * 0.8f + 0.3f, lz + 0.6f * q, cos(a) * 1.7f, sin(a) * 1.2f, 0.2f, 0.26f * (1 - k), alpha(AMBER, 0), alpha(CREAM, 1 - k)); } }
            sparks(m, m.some(34, 18), 152, lx, ly, lz, 5.5f, 1.3f, e / 15, GOLD);
            burst(m, t, e / 17);
        }
    }
    /** The loop round the field; {@code pull} draws its front in to the place before his claws. */
    private static float shapeX(float a, float r, float pull) { return cos(a) * r * (1 - 0.10f * pull * front(a)); }
    private static float shapeZ(float a, float r, float pull) { return sin(a) * r - pull * front(a) * (r - 2.7f); }
    private static float front(float a) { float d = (float) Math.atan2(cos(a), sin(a)); return (float) Math.exp(-d * d * 3.2f); }
    /** What the breaking chain throws before it: a low golden wall of snow and light. */
    private static void burst(MagicMesh m, float t, float e) {
        if (e <= 0 || e >= 1) return;
        float r = 2 + 10.5f * ease(e), on = clamp(e * 8) * (1 - e) * (1 - e) * 1.6f, h = 1.5f * (1 - 0.5f * e); int n = m.some(30, 18);
        for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, k = 1 + 0.35f * sin(a * 7 + 1) + 0.2f * sin(a * 13 + t * 0.4f); m.node(cos(a) * (r - (j == 0 ? 2.6f : j == 1 ? 0.7f : j == 2 ? 0 : 0.35f)), 0.03f + (j == 0 ? 0 : j == 1 ? 0.25f : j == 2 ? 0.55f : 1.1f) * h * k, sin(a) * (r - (j == 0 ? 2.6f : j == 1 ? 0.7f : j == 2 ? 0 : 0.35f)), 8 * i / (float) n, j * 0.30f - e, alpha(j < 2 ? AMBER : j == 2 ? GOLD : AMBER, clamp(on) * (j == 0 || j == 3 ? 0 : 1))); }
        m.net(FLAME, false, n + 1);
        for (int i = 0, k = m.some(26, 12); i < k; i++) { float a = TAU * i / k + rnd(i, 155); puff(m, i, t, cos(a) * r * (0.80f + 0.2f * rnd(i, 156)), 0.3f + 0.8f * e * rnd(i, 157), sin(a) * r * (0.80f + 0.2f * rnd(i, 156)), 0.45f + 0.75f * e, blend(SNOW, GOLD, 0.25f * rnd(i, 158)), 0.75f * (1 - e)); }
    }

    // ------------------------------------------------------------------ Fenrir Unleashed
    private static final float[] KIN = {3.0f, 2.4f, -3.2f, 1.6f, -1.2f, -3.6f};
    private static final float[] GATE = {0.3f, 0, -5.9f, 9, 0, 0.1f, 10.5f, 0, 0}, FALL = {16.5f, 0, 0, 18, 0, 0.10f, 23, 1, 1.50f, 24.2f, 0, 1.40f, 25.6f, 0, 1.50f, 60, 0, 1.50f};

    /** The collar that held him stands round him like a gate, golden, full of runes, its thorns turned inwards. It cracks at the foot, both halves fall away, and out of it runs what it held: Fenrir, all wind and snow, once round and through his friends, and away into the sky. */
    private static void unleashed(MagicMesh m, float t) {
        if (t >= 60) return;
        float y = key(t, GATE), fall = key(t, FALL), strain = span(t, 10, 15, 16.5f, 18), left = 1 - clamp((t - 42) / 12), hot = 0.8f * span(t, 13, 16.5f, 17.5f, 24), zz = -0.35f;
        for (int s = -1; s <= 1; s += 2) {
            // a half stands on its foot, slides apart from the other and falls flat: his left one forward, his right one back
            float a = fall + 0.02f * strain * sin(t * 7 + s), l = s * (0.18f * smooth(fall * 2) + 0.012f * strain * sin(t * 6 + s)), k = (float) Math.sqrt(1 + l * l); ux = l / k; uy = cos(a) / k; uz = s * sin(a) / k;
            sx = s * uy; sy = -s * ux; sz = 0; k = len(sx, sy, 0); if (uy < 0.2f) { sx = s; sy = 0; sz = -s * ux / uz; k = len(sx, 0, sz); } sx /= k; sy /= k; sz /= k;
            float foot = 0.34f * smooth(fall * 1.5f), x = s * (0.10f + 0.95f * smooth(fall * 1.6f));
            if (y > -5.8f && left > 0) Props.thing(m, KIT_FENRIRB, FenrirBModels.COLLAR, x, y + foot, zz, ux, uy, uz, sx, sy, sz, 1, uy > 0.9f ? -y : -99, 99, 0.9f, hot, CREAM, 1 - left);
            float e = (t - 22.6f) / 10; if (e > 0 && e < 1) { for (int i = 0; i < 7; i++) puff(m, i, t, s * (1 + 3 * sin(0.45f * i) + ease(e)), 0.2f + 0.6f * e, zz + s * (0.4f + 0.8f * i + 0.5f * ease(e)), 0.35f + 0.65f * e, SNOW, 0.8f * (1 - e)); sparks(m, 7, 160 + s, s * 2.6f, 0.2f, zz + s * 4, 1.8f, 0.7f, e, GOLD); }
        }
        roll(m, t, 162, 0, zz, 0.8f, 2.4f, 0.6f, 14, (t - 0.5f) / 10, SNOW);
        if (strain > 0 || hot > 0) { m.light(0, 0.35f, zz, 1.2f, GOLD, Math.max(strain, hot)); for (int s = -1; s <= 1; s += 2) arc(m, t, 163 + s, 0, 0.2f, zz, s * 2.2f, 1.2f, zz + 0.32f, 0.05f, 0.5f, 0.9f * strain, 1); }
        // the free one
        float run = clamp((t - 17.5f) / 34), on = span(t, 17.5f, 20, 47, 54);
        if (on > 0) {
            float u = 0.3f * smooth(run * 3) * run + run * 0.7f / 1f; way(run); float x = W[0], yy = W[1], z = W[2]; way(Math.min(1, run + 0.012f)); float dx = W[0] - x, dy = W[1] - yy, dz = W[2] - z, yaw = (float) Math.atan2(dx, dz), pitch = (float) Math.asin(dy / len(dx, dy, dz)) * 0.8f, phase = t * 0.88f, scale = 1.22f * mix(0.55f, 1, smooth((t - 17.5f) / 4));
            float shift = -0.06f * t;
            for (int o = 0; o < 2; o++) free(m, x, yy, z, yaw, pitch, scale, phase, o == 0 ? SOFT : FLAME, false, shift, o == 0 ? 0xFF1F4C9C : 0xFF7FB0EC, o == 0 ? 0xFF6FA4E8 : WHITE, o == 0 ? 0.90f * on : 0.80f * on);
            // the wind he is made of: long veils that stream off his back and keep to his road
            for (int j = 0; j < 4; j++) for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 8; q++) { float f = q / 8f, back = run - 0.20f * f - 0.012f; way(Math.max(0, back)); float h = 0.35f + 0.58f * j, wob = 0.22f * f * sin(t * 0.5f + j * 1.7f - f * 7); m.point(W[0] * (1 + 0.06f * wob) + 0.35f * wob, W[1] - 0.75f + h + wob, W[2] * (1 + 0.06f * wob), (o == 0 ? 0.38f : 0.11f) * (0.35f + 0.65f * sin(PI * clamp(f * 1.2f))) * (1 - 0.6f * f), alpha(o == 0 ? j % 3 == 0 ? BLUE : HAZE : WHITE, back <= 0 ? 0 : on * (1 - f) * clamp(f * 7) * (o == 0 ? 0.8f : 0.7f))); }
                m.ribbon(o == 0 ? RIBBON : SOFT, false, o == 0 ? 1.6f : 0, o == 0 ? t * 0.10f + j * 0.3f : 0.5f);
            }
            for (int i = 0, n = m.some(9, 5); i < n; i++) { float f = rnd(i, 165) * 0.16f; way(Math.max(0, run - f)); puff(m, i, t, W[0] + (rnd(i, 166) - 0.5f) * 1.2f, W[1] - 1.1f + 0.5f * rnd(i, 167), W[2] + (rnd(i, 168) - 0.5f) * 1.2f, 0.30f + 2.2f * f, SNOW, on * 0.75f * (1 - f / 0.16f)); }
        }
        // the speed he leaves with everyone he runs through: wind that stands behind the heels
        for (int p = 0, n = m.places < 0 ? 1 + KIN.length / 2 : 1 + Math.min(4, m.places); p < n; p++) {
            float x = p == 0 ? 0 : spot(m, KIN, p - 1, 0), yy = p == 0 ? 0 : spot(m, KIN, p - 1, 1), z = p == 0 ? 0 : spot(m, KIN, p - 1, 2), a = (float) Math.atan2(z, x), at = p == 0 ? 20 : 19 + 24 * frac((a - 1.2f) / TAU + 1), g = span(t, at, at + 3, 50, 58); if (g <= 0) continue;
            for (int j = 0; j < (p == 0 ? 3 : 2); j++) for (int s = -1; s <= 1; s += 2) { for (int q = 0; q <= 3; q++) { float f = q / 3f; m.point(x + s * (0.30f + 0.22f * j * f), yy + 0.12f + 0.34f * j + 0.25f * f * f, z - 0.15f - (0.9f + 0.25f * j) * f - 0.12f * sin(t * 0.7f + j + f * 4), 0.13f * (1 - f) + 0.01f, alpha(j == 1 ? WHITE : ICE, 0.85f * g * (1 - f) * clamp(f * 5 + 0.2f))); } m.ribbon(FLAME, j != 1, 1, t * 0.14f + j * 0.3f); }
        }
    }
    private static final float[] W = new float[3];
    /** His road, {@code u} 0..1: out of the gate to the front, once round the friends, then up and away. */
    private static void way(float u) {
        float a = 1.2f + TAU * 1.05f * smooth(u * 0.5f + 0.25f) * 1.45f - 1.42f, r = 4.3f * smooth(u * 3.4f), up = smooth((u - 0.72f) / 0.34f);
        a = 1.25f + 6.9f * u; W[0] = cos(a) * r * (1 + 0.5f * up); W[2] = sin(a) * r * (1 + 0.5f * up); W[1] = 1.55f + 0.22f * sin(u * 40) + 6.5f * up * up;
    }
    /** The free Fenrir at full gallop, drawn as a spirit; the middle of his chest is at x y z. */
    private static void free(MagicMesh m, float x, float y, float z, float yaw, float pitch, float s, float phase, int tex, boolean light, float flow, int core, int rim, float on) {
        turn(yaw, pitch, 0); spirit(m, FenrirBModels.FREETRUNK, x, y, z, s, tex, light, 0.5f, flow, core, rim, on);
        for (int k = 0; k < 4 && tex != SOFT; k++) {
            boolean front = k < 2; float q = k % 2 == 0 ? 1 : -1, lag = (front ? 0 : 2.5f) + (k % 2 == 0 ? 0 : 0.55f), a = 1.0f * sin(phase + lag) + (front ? 0.15f : -0.15f), fold = 1.0f * clamp(0.5f + 0.7f * cos(phase + lag));
            turn(yaw, pitch, 0); float hx = px(x, q * 0.30f * s, -0.2f * s, (front ? 0.45f : -1.55f) * s), hy = py(y, q * 0.30f * s, -0.2f * s, (front ? 0.45f : -1.55f) * s), hz = pz(z, q * 0.30f * s, -0.2f * s, (front ? 0.45f : -1.55f) * s);
            turn(yaw, pitch + a, 0); spirit(m, FenrirBModels.FREETHIGH, hx, hy, hz, s, SOFT, light, 0.5f, flow, core, rim, on); float kx = px(hx, 0, -0.84f * s, 0), ky = py(hy, 0, -0.84f * s, 0), kz = pz(hz, 0, -0.84f * s, 0);
            turn(yaw, pitch + a + (front ? -fold : fold * 0.7f - 0.3f), 0); spirit(m, FenrirBModels.FREESHIN, kx, ky, kz, s, SOFT, light, 0.5f, flow, core, rim, on);
        }
        turn(yaw, pitch, 0); float nx = px(x, 0, 0.72f * s, 1.62f * s), ny = py(y, 0, 0.72f * s, 1.62f * s), nz = pz(z, 0, 0.72f * s, 1.62f * s), k = 0.78f * s;
        turn(yaw, pitch * 0.6f - 0.04f + 0.05f * sin(phase), 0); spirit(m, FenrirBModels.FREEHEAD, nx, ny, nz, s, tex, light, 0.5f, flow, core, rim, on); float jx = px(nx, 0, -0.27f * k, 0.22f * k), jy = py(ny, 0, -0.27f * k, 0.22f * k), jz = pz(nz, 0, -0.27f * k, 0.22f * k);
        if (tex != SOFT) for (int q = -1; q <= 1; q += 2) { float ex = px(nx, q * 0.30f * k, 0.24f * k, 0.60f * k), ey = py(ny, q * 0.30f * k, 0.24f * k, 0.60f * k), ez = pz(nz, q * 0.30f * k, 0.24f * k, 0.60f * k); m.sprite(SOFT, false, ex, ey, ez, 0.24f * s, 0, alpha(NIGHT, on)); m.sprite(SOFT, true, ex, ey, ez, 0.34f * s, 0, alpha(ICE, on * 1.6f)); m.sprite(SPARK, true, ex, ey, ez, 0.22f * s, 0.3f, alpha(WHITE, on * 1.8f)); }
        if (tex == SOFT) return; hinge(0.42f); spirit(m, FenrirBModels.FREEJAW, jx, jy, jz, s, SOFT, light, 0.5f, flow, core, rim, on);
    }

    // ------------------------------------------------------------------ Storm and Blizzard
    private static final float SR = 5.4f, SY = 7.6f;
    private static final float[] STRIKE = {20, 25, 30, 35}, DRIFT = {3.4f, 2.2f, -2.8f, 3.8f, -4.6f, -1.6f, 1.2f, -4.4f, 5.4f, -2.6f, -1.0f, 6.6f, 7.0f, 3.4f};

    /** Two wolves in the sky, one a heap of thunder, one of driven snow, hunt each other round the field. The dark one opens its jaws and lightning comes down, stroke after stroke; then the white one breathes, and snow and hail bury the ground in drifts. */
    private static void storm(MagicMesh m, float t) {
        if (t >= 86) return;
        float in = smooth((t - 1) / 11), out = smooth((t - 70) / 14), on = in * (1 - out), turn = 0.5f + 0.048f * t;
        for (int w_ = 0; w_ < 2; w_++) {
            boolean dark = w_ == 0; float a = turn + (dark ? 0 : PI), breath = dark ? span(t, 14, 18, 36, 41) : span(t, 36, 42, 63, 68), r = SR + 2.5f * out, x = cos(a) * r, z = sin(a) * r, y = SY + 3.2f * (1 - in) + 2.5f * out + 0.25f * sin(t * 0.13f + w_ * 2), yaw = (float) Math.atan2(-sin(a) - 0.75f * cos(a), cos(a) - 0.75f * sin(a)), scale = 2.35f * (0.55f + 0.45f * in), pitch = -0.42f - 0.38f * breath;
            // the cloud it comes out of: heaps behind the neck, and a long tail that lies in its road
            for (int i = 0, n = m.some(22, 14); i < n; i++) {
                float f = i / (float) n, b = a - 0.16f - 1.85f * f, q = r + (rnd(i, 171 + w_) - 0.5f) * 1.7f * (1 - 0.4f * f), h = (2.3f - 1.35f * f) * (0.8f + 0.35f * rnd(i, 172)), lit = dark ? 0.6f * (float) Math.pow(Math.max(0, sin(t * 0.9f + i * 2.3f)), 9) : 0; int col = dark ? blend(blend(0xFF2A3764, 0xFF5E74AE, rnd(i, 173)), 0xFFDCE6FF, lit) : blend(HAZE, WHITE, 0.3f + 0.7f * rnd(i, 173));
boolean neck = i < 11; float g = i * 2.4f; if (neck) { b = a - 0.15f - 0.05f * i; q = r + 1.4f * cos(g); h = 1.25f + 0.5f * rnd(i, 172); }      // the first ones lie round its neck, so that no rock looks out
                if (neck && dark) { turn(yaw, pitch, 0); float d = 2.3f + 0.24f * i, k = 1.0f * cos(g), v = 1.0f * sin(g); m.sprite(CLOUD, false, x - fx * d + sx * k + ux * v, y - fy * d + uy * v, z - fz * d + sz * k + uz * v, h, i * 1.3f + t * 0.012f, alpha(col, on * (1 - 0.65f * f))); continue; }      // straight behind the mane, never before the face
                m.sprite(CLOUD, false, cos(b) * q, y + (neck ? 0.5f + (dark ? 1.2f : 1.25f) * sin(g) : 0.6f + (rnd(i, 174) - 0.4f) * 1.5f), sin(b) * q, h, i * 1.3f + t * 0.012f, alpha(col, on * (1 - 0.65f * f)));
            }
            for (int j = 0; j < 4; j++) { for (int q = 0; q <= 10; q++) { float f = q / 10f, b = a - (dark ? 0.52f : 0.15f) - 2.3f * f, h = r + (dark ? 2.5f * (1 - f) * (1 - f) : 0) + (j - 1.5f) * 0.75f + 0.3f * sin(f * 6 + t * 0.2f + j); m.point(cos(b) * h, y + 1.0f - 0.45f * j + 0.35f * sin(f * 5 - t * 0.25f + j * 2), sin(b) * h, (0.62f - 0.40f * f) * (dark ? 1 : 0.8f), alpha(dark ? blend(0xFF3A4C86, NIGHT, f) : blend(WHITE, HAZE, f), on * (1 - f) * clamp(f * 8 + 0.2f))); } m.ribbon(dark ? RIBBON : FLAME, false, 2.2f, t * (dark ? 0.03f : 0.09f) + j * 0.3f); }
            head(m, dark ? FenrirBModels2.STORM_HEAD2 : FenrirBModels.SNOWHEAD, dark ? FenrirBModels2.STORM_JAW2 : FenrirBModels.SNOWJAW, x, y, z, yaw, pitch, dark ? 0.10f : -0.10f, 1, scale, 0.18f + 0.62f * breath, dark && nearStrike(t) > 0 ? 0.35f * nearStrike(t) : 0, dark ? 0xFFBFD0FF : WHITE, Math.max(1 - in * 1.02f, out));
            hinge(0); turn(yaw, pitch, dark ? 0.10f : -0.10f);
            for (int s = -1; s <= 1; s += 2) { float o = (dark ? 0.37f : 0.31f) * s * scale, f = (dark ? 0.68f : 0.60f) * scale, ex = px(x, o, 0.26f * scale, f), ey = py(y, o, 0.26f * scale, f), ez = pz(z, o, 0.26f * scale, f); m.sprite(SOFT, true, ex, ey, ez, 0.75f, 0, alpha(dark ? AMBER : ICE, on)); }
            float mx = px(x, 0, -0.35f * scale, 0.85f * scale), my = py(y, 0, -0.35f * scale, 0.85f * scale), mz = pz(z, 0, -0.35f * scale, 0.85f * scale);
            if (breath > 0) { m.light(mx, my, mz, 1.5f, dark ? GOLD : ICE, 0.9f * breath); if (dark) thunder(m, t, mx, my, mz, breath); else blizzard(m, t, mx, my, mz, breath); }
        }
        // the ground: drifts that grow while the white one breathes, and sink at the end
        for (int k = 0; k < DRIFT.length / 2; k++) { float g = smooth((t - 41 - 2.3f * k) / 11) * (1 - smooth((t - 72 - k) / 9)); if (g <= 0) continue; turn(k * 1.9f, 0, 0); float s = 1.15f + 0.35f * rnd(k, 176); Props.thing(m, KIT_FENRIRB, k % 2 == 0 ? FenrirBModels.DRIFT1 : FenrirBModels.DRIFT0, DRIFT[k * 2], -0.95f * s * (1 - g) + 0.02f, DRIFT[k * 2 + 1], 0, 1, 0, sx, 0, sz, s, 0.95f * (1 - g), 99, 0.8f, 0, 0, 0); }
        float white = span(t, 40, 54, 70, 84); if (white > 0) for (int o = 0; o < 2; o++) { for (int j = 0; j < 3; j++) for (int i = 0; i <= 20; i++) { float a = TAU * i / 20, r = j == 0 ? 0.01f : j == 1 ? 7.5f : 11.5f * (0.92f + 0.08f * sin(a * 5)); m.node(cos(a) * r, 0.03f + 0.02f * o, sin(a) * r, o == 0 ? 0.5f : cos(a) * r * 0.16f, o == 0 ? 0.5f : sin(a) * r * 0.16f, alpha(o == 0 ? HAZE : SNOW, white * (j == 2 ? 0 : 0.9f))); } m.net(o == 0 ? SOFT : FLAME, false, 21); }
    }
    private static float nearStrike(float t) { float o = 0; for (float s : STRIKE) if (t >= s - 0.6f) o = Math.max(o, 1 - (t - s + 0.6f) / 3.5f); return clamp(o); }
    /** What the dark wolf breathes: rain that slants down out of its jaws, and four strokes of lightning that fork into the ground. */
    private static void thunder(MagicMesh m, float t, float x, float y, float z, float on) {
        for (int i = 0, n = m.some(22, 10); i < n; i++) { float f = frac(t * 0.10f + rnd(i, 181)), a = i * 2.4f, r = 4.6f * (float) Math.sqrt(rnd(i, 182)), gx = cos(a) * r, gz = sin(a) * r, hx = mix(x, gx, f), hy = mix(y, 0, f), hz = mix(z, gz, f), k = 0.13f; m.streak(SOFT, false, hx, hy, hz, (gx - x) * k, -y * k, (gz - z) * k, 0.045f, alpha(BLUE, 0), alpha(HAZE, 0.85f * on * clamp(f * 5) * clamp((1 - f) * 5))); }
        for (int s = 0; s < STRIKE.length; s++) {
            float e = (t - STRIKE[s] + 1) / 7; if (e <= 0 || e >= 1) continue;
            float a = 1.1f + 2.2f * s, r = 2.4f + 2.2f * rnd(s, 183), gx = cos(a) * r, gz = sin(a) * r, k = e < 0.14f ? e / 0.14f : 1 - (e - 0.14f) / 0.86f;
            arc(m, t, 184 + s * 11, x, y, z, gx, 0.05f, gz, 0.20f, 1.5f, k, 3); m.light(gx, 0.5f, gz, 2.2f, GOLD, k); sparks(m, 9, 190 + s, gx, 0.1f, gz, 2.2f, 0.9f, e, GOLD); m.sign(CRACK, true, gx, 0.05f, gz, 0, 1, 0, 1.7f * ease(e * 3), s, alpha(GOLD, k)); m.sign(SOFT, false, gx, 0.04f, gz, 0, 1, 0, 1.8f, 0, alpha(NIGHT, 0.6f * k));
        }
    }
    /** What the white wolf breathes: broad sheets of snow that come down in a bow and sweep over the field, with hail in them. */
    private static void blizzard(MagicMesh m, float t, float x, float y, float z, float on) {
        for (int j = 0, n = m.some(9, 6); j < n; j++) for (int o = 0; o < 2; o++) {
            float a = (j / (float) n - 0.5f) * 2.5f, d = len(x, 0, z), ix = -x / d, iz = -z / d, wx = ix * cos(a) - iz * sin(a), wz = iz * cos(a) + ix * sin(a), far = 9 + 3 * rnd(j, 191);
            for (int q = 0; q <= 10; q++) { float f = q / 10f, g = smooth(f * 1.15f), l = far * f, h = y * (1 - g) + 0.6f * g + 0.4f * sin(f * 7 - t * 0.5f + j) * f; m.point(x + wx * l, Math.max(0.35f, h), z + wz * l, (0.35f + 1.35f * smooth(f * 1.4f)) * (o == 0 ? 1 : 0.55f), alpha(o == 0 ? blend(BLUE, HAZE, 0.75f) : WHITE, on * (o == 0 ? 0.85f : 0.9f) * clamp(f * 8 + 0.3f) * smooth((1 - f) * 2.2f) * (0.55f + 0.45f * sin(f * 6 - t * 0.55f + j * 2)))); }
            m.ribbon(o == 0 ? RIBBON : STREAK, false, 2.4f, -t * 0.12f + j * 0.37f);
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float f = frac(t * 0.055f + rnd(i, 192)), a = i * 2.4f, r = 7.5f * (float) Math.sqrt(rnd(i, 193)), gx = cos(a) * r, gz = sin(a) * r; if (i < 12) { turn(t + i, t * 0.7f + i, 0); put(m, FenrirBModels.HAIL, mix(x, gx, smooth(f * 1.2f)), Math.max(0.1f, y * (1 - f * f)), mix(z, gz, smooth(f * 1.2f)), 1.1f * on * clamp(f * 6) * (0.7f + 0.6f * rnd(i, 194)), 0, 0, 0); } else puff(m, i, t, gx * (0.6f + 0.6f * f), 0.3f + 0.9f * f, gz * (0.6f + 0.6f * f), 0.6f + 0.9f * f, SNOW, 0.65f * on * sin(PI * f)); }
    }

    // ------------------------------------------------------------------ Ragnarok Bolts
    private static final float KY = 9.6f, KZ = 4.5f;
    private static final float[] FALLS = {18, 22, 26.5f, 31, 35, 39.5f, 44, 48}, DOOMED = {1.4f, 7.5f, -4.4f, 10, 4.8f, 11.5f, -0.8f, 14.5f};
    private static final Props.Model[] SKY = {FenrirBModels.SKY0, FenrirBModels.SKY1, FenrirBModels.SKY2, FenrirBModels.SKY3, FenrirBModels.SKY4, FenrirBModels.SKY5, FenrirBModels.SKY6, FenrirBModels.SKY7, FenrirBModels.SKY8};
    private static final float[] mids = new float[SKY.length * 2];
    static { for (int i = 0; i < SKY.length; i++) { float x = 0, z = 0; for (int k = 0; k < SKY[i].faces * 4; k++) { x += SKY[i].at[k * 3]; z += SKY[i].at[k * 3 + 2]; } mids[i * 2] = x / (SKY[i].faces * 4); mids[i * 2 + 1] = z / (SKY[i].faces * 4); } }

    /** The night over the field freezes into one sheet, and it cracks: gold light stands in the gaps, the pieces drift apart. Through them come the broken spears of Asgard one after the other, each with its lightning, and stay sticking in the ground beside whom they struck. */
    private static void bolts(MagicMesh m, float t) {
        if (t >= 70) return;
        float in = ease((t - 0.5f) / 7), crack = smooth((t - 6) / 7), open = smooth((t - 12) / 6), out = smooth((t - 55) / 13), beat = 0; for (float f : FALLS) if (t > f - 2.6f) beat = Math.max(beat, 1 - (t - f + 2.6f) / 4.5f); beat = clamp(beat);
        if (in > 0) {
            if (open > 0 || crack > 0) { float g = crack * (1 - out); m.sign(SOFT, true, 0, KY + 0.75f, KZ, 0, 1, 0, 7.4f, 0, alpha(AMBER, 0.75f * g * open)); m.sign(SOFT, true, 0, KY + 0.6f, KZ, 0, 1, 0, 4.4f, 0, alpha(CREAM, (0.35f + 0.6f * beat) * g * open)); }
            for (int i = 0; i < SKY.length; i++) {
                float mx = mids[i * 2], mz = mids[i * 2 + 1], d = len(mx, 0, mz), away = i == 0 ? 0 : (0.10f + 0.16f * rnd(i, 201)) * open + 0.5f * out, tilt = (0.05f + 0.10f * rnd(i, 202)) * open + 0.5f * out, rise = i == 0 ? 0.9f * open + 0.4f * beat : 0.5f * open * rnd(i, 203), k = in * (1 - 0.25f * out);
                ux = mx / d * sin(tilt) * (i == 0 ? 0.3f : -1); uz = mz / d * sin(tilt) * (i == 0 ? 0.3f : -1); uy = (float) Math.sqrt(1 - ux * ux - uz * uz); sx = uy; sy = -ux; sz = 0; float l = len(sx, sy, 0); sx /= l; sy /= l; fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux;
                float cx = mx * (1 + away) * k, cz = mz * (1 + away) * k, qx = -(sx * mx + fx * mz) * k, qy = -(sy * mx + fy * mz) * k, qz = -(sz * mx + fz * mz) * k;
                put(m, SKY[i], cx + qx, KY + rise + 3.5f * (1 - in) + qy + 1.5f * out, KZ + cz + qz, k, 0.10f * beat, GOLD, Math.max(clamp(1 - in * 1.6f), out));
            }
            // the night round the sheet: it has no hard edge, it lies in cloud
            for (int i = 0, n = m.some(18, 11); i < n; i++) { float a = TAU * i / n, r = 7.6f + 0.9f * rnd(i, 205) + 1.6f * out; m.sprite(CLOUD, false, cos(a) * r, KY + 0.1f + 0.9f * rnd(i, 206) + 3.5f * (1 - in), KZ + sin(a) * r, 2.3f + 0.9f * rnd(i, 207), i * 1.7f + t * 0.01f, alpha(blend(0xFF141E44, 0xFF33457F, rnd(i, 208)), 0.95f * in * (1 - out))); }
            // the cracks: light that runs out from the middle along the seams, and hangs down through them in veils
            for (int i = 0; i < 9 && crack > 0; i++) { float a = TAU * i / 9 + 0.35f * sin(i * 1.7f) + 0.2f, reach = 6.6f * crack, on = crack * (1 - out) * (0.65f + 0.35f * sin(t * 0.4f + i)); for (int o = 0; o < 3; o++) { for (int q = 0; q <= 6; q++) { float f = q / 6f, r = 0.6f + reach * f, b = a + 0.10f * sin(f * 7 + i * 2); m.point(cos(b) * r, KY - 0.46f, KZ + sin(b) * r, (o == 0 ? 0.55f : o == 1 ? 0.24f : 0.07f) * (0.4f + 0.6f * open) * (1 - 0.7f * f), alpha(o == 0 ? AMBER : o == 1 ? GOLD : WHITE, on * (o == 0 ? 0.55f : 1) * (q == 6 ? 0 : 1))); } m.ribbon(SOFT, true, 0, 0.5f); } }
        }
        for (int k = 0; k < 8; k++) {
            float hit = FALLS[k], go = hit - 2.6f; if (t < go - 2) continue; int who = m.places > 0 ? k : k % 4; float a = k * 2.4f + 0.6f, off = k < 4 ? 0.55f : 0.85f, qx = spot(m, DOOMED, who, 0) + off * cos(a), qy = spot(m, DOOMED, who, 1), qz = spot(m, DOOMED, who, 2) + off * sin(a), px0 = qx * 0.35f, pz0 = KZ + (qz - KZ) * 0.35f, py0 = KY + 0.6f;
            float dx = qx - px0, dy = qy - py0, dz = qz - pz0, l = len(dx, dy, dz), e = clamp((t - go) / 2.6f), g = e * e, since = t - hit, left = 1 - smooth((t - Math.min(60, hit + 23)) / 7), sink = 0.35f;
            if (t < go) { m.light(px0, py0 - 0.9f, pz0, 1.4f, GOLD, 1 - (go - t) / 2); continue; }
            if (left <= 0) continue;
            float tx = mix(px0, qx + dx / l * sink, g), ty = mix(py0, qy + dy / l * sink, g), tz = mix(pz0, qz + dz / l * sink, g), q0 = since > 0 ? 0.05f * sin(since * 3.6f) * (float) Math.exp(-since * 0.4f) : 0;
            along(-dx / l + q0, -dy / l, -dz / l, k * 1.1f); put(m, FenrirBModels.ASGARD, tx, ty, tz, 1.25f, 0.75f * clamp(1 - since / 6), CREAM, 1 - left);
            float flash = since < 0 ? e : 1 - since / 5; arc(m, t, 210 + k * 7, px0, py0, pz0, px(tx, 0, 4.9f, 0), py(ty, 0, 4.9f, 0), pz(tz, 0, 4.9f, 0), 0.17f, 1.0f, clamp(flash), 2);
            if (since > 0) {
                float b = since / 9; if (b < 1) { m.light(qx, qy + 0.5f, qz, 2.4f, GOLD, (1 - b) * (1 - b)); sparks(m, 10, 220 + k, qx, qy + 0.1f, qz, 2.4f, 1.0f, b, GOLD); roll(m, t, 230 + k, qx, qz, 0.2f, 1.9f, 0.7f, 6, b, HAZE); m.sign(CRACK, true, qx, qy + 0.05f, qz, 0, 1, 0, 1.6f * ease(b * 4), k, alpha(GOLD, 1 - b)); }
                float crawl = left * clamp(since / 2); for (int i = 0; i < 2 && crawl > 0.05f; i++) { float u0 = rnd(i + (int) (t / 3) * 3, 240 + k); if (rnd(i + (int) (t / 3) * 5, 241 + k) < 0.45f) continue; for (int q = 0; q <= 6; q++) { float f = q / 6f, h = 0.7f + 3.5f * clamp(u0 * 0.6f + 0.5f * f), c0 = t * 0.6f + f * 5 + i * 3; m.point(px(tx, 0.24f * cos(c0), h, 0.24f * sin(c0)), py(ty, 0.24f * cos(c0), h, 0.24f * sin(c0)), pz(tz, 0.24f * cos(c0), h, 0.24f * sin(c0)), 0.055f * sin(PI * f) + 0.01f, alpha(i == 0 ? CREAM : GOLD, crawl)); } m.ribbon(SOFT, true, 0, 0.5f); }
            }
        }
    }

    // ------------------------------------------------------------------ World-Ending Howl
    private static final float[] END_Y = {1, 0, -11.5f, 17, 0, 5.9f, 20, 0, 5.7f, 31, 0, 6.6f, 35.5f, 1, 5.7f, 40, 0, 5.8f, 70, 0, 6.2f, 90, 0, 6.6f}, END_PITCH = {1, 0, 0.55f, 17, 0, 0.0f, 20, 0, 0.02f, 31, 0, 0.42f, 35.5f, 1, -0.12f, 48, 0, -0.04f, 62, 0, 0.10f, 90, 0, 0.35f}, END_JAW = {17, 0, 0.12f, 24, 0, 0.40f, 31, 0, 0.48f, 35.5f, 1, 0.92f, 56, 0, 0.86f, 64, 0, 0.2f};
    private static final Props.Model[] PLATE = {FenrirBModels.PLATE0, FenrirBModels.PLATE1, FenrirBModels.PLATE2};
    private static final float[] ROW = {3.1f, 5.6f, 8.2f, 10.8f}; private static final int[] MANY = {5, 7, 10, 12};
    private static final float ES = 6.4f, EZ = -10.4f;

    /** Behind him the last wolf rises like a range of mountains: night, stars and frost. It lifts its head and breathes in, and everything leans towards it. Then the howl: the ground breaks into plates of ice that stand up in widening rows and are thrown out. The wolf goes back into the night star by star. */
    private static void worldEnd(MagicMesh m, float t) {
        if (t >= 90) return;
        float y = key(t, END_Y), pitch = key(t, END_PITCH), jaw = key(t, END_JAW), gone = smooth((t - 66) / 23), howl = span(t, 34.5f, 36, 52, 62), in = span(t, 19, 23, 31, 34.5f), shake = 0.012f * howl * sin(t * 5), lean = 0.9f * smooth((t - 32) / 3.5f) * (1 - smooth((t - 60) / 20));
        // the night it stands in
        float away = len(m.eye(0), m.eye(1) - y, m.eye(2) - EZ), near = m.eye(2) < EZ ? 1 - smooth((away - 30) / 8) : 1 - smooth((away - 6) / 4), dark = span(t, 1, 14, 66, 88) * (1 - near); gone = Math.max(gone, near);      // whoever stands inside it or close behind it looks through it: it must not wall off the fight

        for (int i = 0, n = m.some(16, 9); i < n; i++) { float a = PI * (i + 0.5f) / n, r = 7.6f + 1.8f * rnd(i, 251); m.sprite(CLOUD, false, cos(a) * r * 1.15f, y - 1.6f + sin(a) * r * 0.80f, EZ - 5.0f, 3.6f + 1.2f * rnd(i, 252), i + t * 0.008f, alpha(blend(NIGHT, DEEP, 0.38f * rnd(i, 253)), 0.85f * dark)); }
        head(m, FenrirBModels.WORLDHEAD, FenrirBModels.WORLDJAW, shake, y, EZ + lean, shake, pitch, shake, 1, ES, jaw, 0.10f * howl, ICE, gone);
        turn(shake, pitch, shake); float eye = span(t, 9, 16, 66, 78) * (1 - near);
        for (int s = -1; s <= 1; s += 2) { float ex = px(0, s * 0.30f * ES, 0.25f * ES, 0.62f * ES), ey = py(y, s * 0.30f * ES, 0.25f * ES, 0.62f * ES), ez = pz(EZ + lean, s * 0.30f * ES, 0.25f * ES, 0.62f * ES); m.sprite(SOFT, true, ex, ey, ez, 2.0f, 0, alpha(ICE, 0.75f * eye)); for (int q = 0; q <= 6; q++) { float f = q / 6f; m.point(ex + s * 1.7f * f, ey + 1.5f * f * f + 0.2f * sin(t * 0.3f + f * 5), ez - 2.6f * f, 0.55f * (1 - f) + 0.02f, alpha(blend(WHITE, BLUE, f * 1.2f), 0.85f * eye * (1 - f) * clamp(f * 6))); } m.ribbon(AURORA, true, 1, t * 0.03f); }
        float mx = px(0, 0, -0.30f * ES, 1.0f * ES), my = py(y, 0, -0.30f * ES, 1.0f * ES), mz = pz(EZ + lean, 0, -0.30f * ES, 1.0f * ES);
        // snow that pours off it as it rises
        float shed = span(t, 3, 7, 16, 22); for (int i = 0, n = m.some(20, 10); i < n && shed > 0; i++) { float f = frac(t * 0.06f + rnd(i, 255)), a = PI * rnd(i, 256); puff(m, i, t, cos(a) * 6.5f, 0.6f + 3.5f * (1 - f) * sin(a), EZ + 2.6f + 2.4f * f, 0.8f + 1.1f * f, SNOW, 0.8f * shed * sin(PI * f)); }
        // the breath in: long veils of snow and stars from the whole field into its mouth
        if (in > 0) for (int i = 0, n = m.some(22, 12); i < n; i++) { float a = -0.35f + (PI + 0.7f) * (i + 0.5f) / n, r = 7.5f + 4 * rnd(i, 258), e = frac(t * 0.075f + rnd(i, 259)), gx = cos(a) * r, gz = sin(a) * r * 0.95f; for (int q = 0; q <= 7; q++) { float f = clamp(e + 0.05f * q), g = f * f; m.point(mix(gx, mx, g) + 0.35f * sin(f * 8 + i), mix(0.35f + 0.8f * rnd(i, 260), my, smooth(g)) + 0.5f * sin(PI * f), mix(gz, mz, g), (0.10f + 0.30f * q / 7f) * (1 - 0.4f * f), alpha(q < 4 ? HAZE : i % 4 == 0 ? GOLD : WHITE, in * q / 7f * sin(PI * clamp(e * 1.15f)))); } m.ribbon(SOFT, false, 0, 0.5f); }
        m.light(mx, my, mz - 1.2f, 2.2f + 1.4f * howl, ICE, Math.max(0.8f * in, howl * (0.75f + 0.25f * sin(t * 2.3f))));
        // the howl itself: broad bands of cold light that leave the mouth and go out over everybody
        for (int h = 0; h < 4; h++) { float e = (t - 35 - 3.6f * h) / 13; if (e <= 0 || e >= 1) continue; float r = 1.4f + 13.5f * ease(e * 0.8f) , on = clamp(e * 7) * (1 - e) * 1.15f; int n = 14; for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) { float a = -0.55f + (PI + 1.1f) * i / n, rr = r + (j == 0 ? -1.7f : j == 1 ? -0.4f : j == 2 ? 0 : 0.25f), top = mix(my, 1.3f, smooth(e * 1.6f)) + (j - 1.2f) * (0.7f + 0.4f * e) + 0.25f * sin(a * 6 + t * 0.4f + h); m.node(cos(a) * rr * 1.02f, Math.max(0.1f, top), mix(mz, 0, smooth(e * 1.5f)) + sin(a) * rr, 5 * i / (float) n + h * 0.3f, j * 0.33f - t * 0.04f, alpha(j < 2 ? BLUE : j == 2 ? WHITE : ICE, on * (j == 0 || j == 3 ? 0 : 1) * (i == 0 || i == n ? 0 : 1))); } m.net(FLAME, false, n + 1); }
        // the plates
        for (int w_ = 0; w_ < 4; w_++) {
            float at = 35.6f + 2.6f * w_, e = t - at; if (e <= 0) continue; int n = MANY[w_];
            for (int k = 0; k < n; k++) {
                float a = TAU * (k + 0.5f * (w_ % 2)) / n + 0.35f, wild = rnd(k, 261 + w_), g = ease(e / 4.5f), f = clamp((e - 5 - 2 * wild) / 15), tilt = 0.30f + (0.72f + 0.35f * wild) * g + 2.6f * f * (0.5f + wild), out = ROW[w_] - 0.7f + 4.2f * ease(f) * (0.6f + 0.6f * wild), h = 0.20f * g + (1.0f + 1.7f * wild) * 4 * f * (1 - f) - 1.6f * f * f, on = 1 - smooth((f - 0.62f) / 0.38f); if (on <= 0.02f) continue;
                turn(PI / 2 - a, tilt, (wild - 0.5f) * 0.6f); put(m, PLATE[(k + w_) % 3], cos(a) * out, h - 0.15f, sin(a) * out, (0.55f + 0.45f * g) * (0.80f + 0.09f * w_) * on, 0.35f * clamp(1 - e / 5), ICE, 0);
            }
            roll(m, t, 270 + w_, 0, 0, ROW[w_] - 0.5f, ROW[w_] + 2.4f, 1.1f, 9 + 2 * w_, e / 12, SNOW);
        }
        // stars that stay in the air when it is gone
        for (int i = 0, n = m.some(26, 14); i < n && gone > 0; i++) { float a = i * 2.4f, r = 6.5f * (float) Math.sqrt(rnd(i, 281)), g = span(t, 66 + 9 * rnd(i, 282), 72 + 9 * rnd(i, 282), 78, 89); m.sprite(SPARK, true, cos(a) * r * 1.2f, 5.4f + sin(a) * r * 0.85f + 0.06f * (t - 66), EZ + 2 - 3 * rnd(i, 283), 0.20f + 0.32f * rnd(i, 284), i, alpha(i % 4 == 0 ? GOLD : i % 3 == 0 ? ICE : WHITE, g)); }
    }
}
