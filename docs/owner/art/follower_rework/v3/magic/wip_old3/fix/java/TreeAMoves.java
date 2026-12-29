package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The World-Tree Guardian's first ten attacks: each has a built thing of its own ({@link TreeAModels}, from Blender) that grows, bends and breaks like wood; dust, spores, water and sunlight flow round it.
 * The poses are in docs/owner/art/follower_rework/world_tree_guardian/effects/wtree_*.py; the moments here follow them. Render thread only, nothing is allocated while drawing.
 */
final class TreeAMoves {
    private TreeAMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("wtree_elderroot_fist", "wtree_rootbound_hold", "wtree_moss_mantle", "wtree_saplings_gift", "wtree_year_ring_wall", "wtree_river_cleave", "wtree_skipping_slice", "wtree_felling_blow", "wtree_root_drag", "wtree_canopy_rest");
    private static final int WHITE = 0xFFFFFFFF, GOLD = 0xFFFFD35E, AMBER = 0xFFD98A24, SAP = 0xFFC8F060, GREEN = 0xFF6CC03A, MOSS = 0xFF7D9A34, DUST = 0xFF9A7B58, EARTH = 0xFF4A3220, SHADE = 0xFF16240E, FOAM = 0xFFEAFBFF, SKY = 0xFF7CDCFA, RIVER = 0xFF2496DC, DEEP = 0xFF0E4C94;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);
        switch (move) {
            case "wtree_elderroot_fist" -> fist(m, t);
            case "wtree_rootbound_hold" -> hold(m, t);
            case "wtree_moss_mantle" -> mantle(m, t);
            case "wtree_saplings_gift" -> sapling(m, t);
            case "wtree_year_ring_wall" -> wall(m, t);
            case "wtree_river_cleave" -> river(m, t);
            case "wtree_skipping_slice" -> slices(m, t);
            case "wtree_felling_blow" -> felling(m, t);
            case "wtree_root_drag" -> drag(m, t);
            case "wtree_canopy_rest" -> canopy(m, t);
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
    /** A solid thing as it is turned now, whole. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, -99, 99, 0, WHITE, 0); }
    /** Between two of its own heights; {@code hot} 0..1 = how far it has turned to {@code light}, {@code gone} 0..1 = burnt away from the top down. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float from, float to, float hot, int light, float gone) {
        if (gone < 1 && scale > 0.01f) Props.thing(m, KIT_TREEA, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, from, to, 1f, hot, light, gone);
    }
    /** Overshoots a little, then settles. */
    private static float back(float x) { x = clamp(x) - 1; return 1 + 2.4f * x * x * x + 1.4f * x * x; }
    /** A puff of earth, spores or foam. */
    private static void puff(MagicMesh m, boolean light, float x, float y, float z, float r, float life, int argb, float strength) {
        if (life <= 0 || life >= 1) return;
        m.sprite(SMOKE, light, x, y + 0.5f * r * life, z, r * (0.45f + 0.75f * ease(life)), life * 1.1f + x * 3, alpha(argb, strength * clamp(life * 7) * (1 - life) * (1.3f - 0.5f * life)));
    }
    /** Something thrown from x y z: where it is after {@code q} ticks, 0 when it has landed. */
    private static boolean thrown(float x, float y, float z, float vx, float vy, float vz, float q) { hx = x + vx * q; hy = y + vy * q - 0.034f * q * q; hz = z + vz * q; return q > 0 && hy > -0.15f; }
    private static float hx, hy, hz;
    /** Sods and splinters thrown up all round a place: {@code n} of them, {@code q} ticks ago. */
    private static void burst(MagicMesh m, Props.Model d, int n, int salt, float x, float y, float z, float r, float out, float up, float scale, float q, float life) {
        if (q <= 0 || q >= life) return;
        for (int i = 0, all = m.some(n, Math.min(n, 3)); i < all; i++) {
            float a = TAU * (i + 0.7f * rnd(i, salt)) / all, v = out * (0.55f + 0.7f * rnd(i, salt + 1));
            if (!thrown(x + sin(a) * r, y, z + cos(a) * r, sin(a) * v, up * (0.65f + 0.6f * rnd(i, salt + 2)), cos(a) * v, q)) continue;
            turn(a, q * (0.12f + 0.16f * rnd(i, salt + 3)), q * 0.1f + i); put(m, d, hx, hy, hz, scale * (0.6f + 0.7f * rnd(i, salt + 4)) * clamp((life - q) / 5));
        }
    }

    // ------------------------------------------------------------------ wood that bends: a straight model laid along a way of points
    private static final int WAY = 24;
    private static final float[] wx = new float[WAY], wy = new float[WAY], wz = new float[WAY], ax = new float[WAY], ay = new float[WAY], az = new float[WAY], bx = new float[WAY], by = new float[WAY], bz = new float[WAY];
    private static final float[] c = new float[12], w = new float[12];
    private static int way;
    /** Adds a point of the way. */
    private static void go(float x, float y, float z) { if (way < WAY) { wx[way] = x; wy[way] = y; wz[way++] = z; } }
    /** The sides of the way, carried along it without a twist. */
    private static void sides() {
        float x = 1, y = 0, z = 0;
        for (int i = 0; i < way; i++) {
            int a = Math.max(0, i - 1), b = Math.min(way - 1, i + 1); float dx = wx[b] - wx[a], dy = wy[b] - wy[a], dz = wz[b] - wz[a], l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;
            if (i == 0 && Math.abs(dx) > 0.9f) { x = 0; z = 1; }
            float k = x * dx + y * dy + z * dz; x -= k * dx; y -= k * dy; z -= k * dz; l = len(x, y, z); x /= l; y /= l; z /= l;
            ax[i] = x; ay[i] = y; az[i] = z; bx[i] = y * dz - z * dy; by[i] = z * dx - x * dz; bz[i] = x * dy - y * dx;
        }
    }
    /** Its height along the way (0..1) and what lies beside it, as a place in {@link #w}. */
    private static void lay(int o, float s, float x, float z) {
        float f = clamp(s) * (way - 1); int i = Math.min(way - 2, (int) f); float k = f - i; if (s < 0 || s > 1) k += (s - clamp(s)) * (way - 1);
        w[o] = wx[i] + (wx[i + 1] - wx[i]) * k + mix(ax[i], ax[i + 1], clamp(k)) * x + mix(bx[i], bx[i + 1], clamp(k)) * z;
        w[o + 1] = wy[i] + (wy[i + 1] - wy[i]) * k + mix(ay[i], ay[i + 1], clamp(k)) * x + mix(by[i], by[i + 1], clamp(k)) * z;
        w[o + 2] = wz[i] + (wz[i + 1] - wz[i]) * k + mix(az[i], az[i + 1], clamp(k)) * x + mix(bz[i], bz[i + 1], clamp(k)) * z;
    }
    /**
     * A straight model bent along the way: {@code grown} 0..1 of the way is covered, its tip always ahead; {@code thick} times its thickness, and {@code swell} more towards the tip. {@code run} above 0: it reaches from the caster to a real place that may be further off, stretched evenly
     * over that many blocks.
     */
    private static void bend(MagicMesh m, Props.Model d, float grown, float thick, float swell, float roll, float run, float hot, int light, float on) {
        if (grown <= 0.02f || on <= 0) return;
        sides();
        float r = cos(roll), q = sin(roll), fat = thick * (0.35f + 0.65f * clamp(grown * 1.6f));
        for (int i = 0; i < d.faces; i++) {
            System.arraycopy(d.at, i * 12, c, 0, 12);
            float low = 9;
            for (int k = 0; k < 12; k += 3) { float s = c[k + 1] / d.high, h = fat * (1 + swell * clamp(s)); lay(k, s * grown, (c[k] * r + c[k + 2] * q) * h, (c[k + 2] * r - c[k] * q) * h); low = Math.min(low, -w[k + 1]); }
            if (low > 0.05f) continue;                                             // all of it under the ground
            if (run > 0) m.hold(1 + 0.6f * clamp(w[2] / run));
            float px = w[6] - w[0], py = w[7] - w[1], pz = w[8] - w[2], vx = w[9] - w[3], vy = w[10] - w[4], vz = w[11] - w[5], nx = py * vz - pz * vy, ny = pz * vx - px * vz, nz = px * vy - py * vx, l = len(nx, ny, nz); nx /= l; ny /= l; nz /= l;
            if (nx * (m.eye(0) - w[0]) + ny * (m.eye(1) - w[1]) + nz * (m.eye(2) - w[2]) <= 0) { if ((d.kind[i] & 7) != 4) continue; nx = -nx; ny = -ny; nz = -nz; }
            float lit = mix(0.82f + 0.15f * ny + 0.17f * (nx * 0.55f - nz * 0.83f), 1, hot);
            for (int j = 0; j < 4; j++) {
                int k = j == 2 ? 3 : j == 3 ? 2 : j, col = blend(d.col[i * 4 + k], light, hot);
                if (run > 0) m.hold(1 + 0.6f * clamp(w[k * 3 + 2] / run));
                m.node(w[k * 3], w[k * 3 + 1], w[k * 3 + 2], d.uv[i * 8 + k * 2], d.uv[i * 8 + k * 2 + 1], (int) (250 * on) << 24 | Math.min(255, (int) ((col >> 16 & 255) * lit)) << 16 | Math.min(255, (int) ((col >> 8 & 255) * lit)) << 8 | Math.min(255, (int) ((col & 255) * lit)));
            }
            m.net(KIT_TREEA, false, 2);
        }
        if (run > 0) m.hold(-1);
    }

    // ------------------------------------------------------------------ 1. Elderroot Fist: three roots tear out of the ground, twist into an arm with a wooden hand; it draws back, closes and punches
    private static void fist(MagicMesh m, float t) {
        if (t >= 40) return;
        float up = back((t - 1) / 7f), pull = smooth((t - 7) / 4f), hit = clamp((t - 11) / 3f), down = smooth((t - 25) / 13f); hit *= hit;
        float kick = t > 14 ? 0.35f * sin((t - 14) * 1.1f) * (float) Math.exp(-(t - 14) * 0.3f) : 0;
        float x = mix(-1.35f, -0.10f, hit), y = mix(mix(-3.4f, 1.75f, up), mix(2.55f, 1.70f, hit), pull) - 3.4f * down, z = mix(mix(1.5f, 0.15f, pull), 4.55f, hit) - kick - 2.2f * down, pitch = mix(1.5f, 0.12f, pull) - 0.16f * hit - 0.9f * down, shut = clamp((t - 6.5f) / 3.2f), rest = 0.20f + 0.10f * sin(t * 0.9f);
        turn(0, 0, 0); float cp = cos(pitch), sp = sin(pitch);
        // the arm: three strands wound round one curve from the ground to the wrist
        float gx = -1.25f, gz = 0.9f;
        for (int k = 0; k < 3; k++) {
            way = 0;
            for (int i = 0; i < 14; i++) {
                float s = i / 13f, a = 1 - s, b0 = a * a * a, b1 = 3 * a * a * s, b2 = 3 * a * s * s, b3 = s * s * s, g = k * TAU / 3 + s * 3.4f + 0.4f, off = (0.62f * a * a + 0.23f);
                float cx = b0 * gx + b1 * (gx - 0.1f) + b2 * x + b3 * x, cy = b0 * -0.5f + b1 * Math.max(-0.5f, y * 0.9f) + b2 * (y - sp * 1.5f) + b3 * y, cz = b0 * gz + b1 * (gz - 0.5f) + b2 * (z - cp * 1.7f) + b3 * z;
                go(cx + cos(g) * off, cy + sin(g) * off * mix(0.25f, 1, s), cz + sin(g) * off * (1 - 0.8f * s));
            }
            bend(m, TreeAModels.ROOT, 1, 1.05f, 1.0f, k * 2f, 0, 0, WHITE, 1);
        }
        float q = 1.42f; ux = 0; uy = sp; uz = cp; fx = 0; fy = -cp; fz = sp; sx = 1; sy = 0; sz = 0;
        put(m, TreeAModels.PALM, x, y, z, q);
        for (int k = 0; k < 4; k++) finger(m, x + (k - 1.5f) * 0.275f * q, y + (sp * 0.98f) * q, z + (cp * 0.98f) * q, pitch, q * (k == 0 ? 0.90f : k == 3 ? 0.86f : 1f), clamp(shut * 1.3f - 0.1f * k), rest + 0.05f * k, (k - 1.5f) * 0.22f * (1 - shut));
        thumb(m, x + 0.50f * q, y + (sp * 0.28f - cp * 0.12f) * q, z + (cp * 0.28f + sp * 0.12f) * q, pitch, q, shut);
        // earth where it breaks out, splinters where it lands
        burst(m, TreeAModels.SOD, 7, 3, gx, 0, gz, 0.6f, 0.085f, 0.27f, 0.85f, t - 1.5f, 17); burst(m, TreeAModels.CLOD, 7, 9, gx, 0, gz, 0.4f, 0.10f, 0.33f, 0.9f, t - 2.5f, 17);
        for (int i = 0; i < 6; i++) { float a = i * 1.05f; puff(m, false, gx + sin(a) * 0.9f, 0.15f, gz + cos(a) * 0.8f, 0.75f, (t - 1.5f - i * 0.5f) / 15f, DUST, 0.75f); }
        if (t < 36) for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.4f, r = 0.85f * back((t - 1) / 4f) * (1 - smooth((t - 32) / 4f)); turn(a, 0.35f, 0); put(m, TreeAModels.SOD, gx + sin(a) * r, -0.05f, gz + cos(a) * r, 0.95f * clamp(r * 1.3f)); }
        float h = t - 13.6f;
        burst(m, TreeAModels.SPLINTER, 11, 21, x, 1.45f, 6.1f, 0.35f, 0.14f, 0.20f, 1.25f, h, 14);
        if (h > 0) {
            for (int i = 0; i < 9; i++) { float a = i * TAU / 9, o = 1.1f + 1.4f * ease(h / 9); puff(m, false, x + cos(a) * o, 1.45f + sin(a) * o * 0.8f, 6.0f + 0.11f * h * (1 + 0.6f * rnd(i, 5)), 0.70f, h / (12f + 3 * rnd(i, 7)), DUST, 0.5f); }
            float f = clamp(1 - h / 4.5f);
            if (f > 0) { for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + 0.3f, r0 = 0.5f + 0.5f * h, l = (0.8f + 0.9f * rnd(i, 4)) * (0.5f + 0.35f * h); m.streak(SOFT, true, x + cos(a) * r0, 1.45f + sin(a) * r0, 6.0f, cos(a) * l, sin(a) * l, 0.5f * l, 0.16f * f + 0.02f, alpha(AMBER, 0.2f * f), alpha(GOLD, f)); } m.light(x, 1.45f, 6.15f, 1.7f, GOLD, 0.7f * f); }
        }
        if (t > 11 && t < 18) for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f, e = clamp((18 - t) / 5f) * clamp(t - 11); m.streak(SOFT, false, x + cos(a) * 0.95f, y + sin(a) * 0.85f, z - 2.6f * hit - 0.4f, 0, 0, 2.2f * hit + 0.3f, 0.07f, alpha(DUST, 0), alpha(DUST, 0.65f * e)); }      // the air it drags along
    }
    /** Three links of a finger from its knuckle, the hand pitched by {@code pitch}; {@code shut} 0..1 closes it. */
    private static void finger(MagicMesh m, float x, float y, float z, float pitch, float q, float shut, float rest, float spread) {
        float a = pitch;
        for (int k = 0; k < 3; k++) {
            a -= mix(rest, k == 0 ? 1.45f : k == 1 ? 1.62f : 1.15f, shut);
            float cp = cos(a), sp = sin(a), l = (k == 0 ? 0.55f : 0.42f) * q, lean = spread, n = len(lean, 1, 0);
            ux = lean / n; uy = sp / n; uz = cp / n; sx = 1 / n; sy = -lean * sp / n; sz = -lean * cp / n; fx = 0; fy = -cp; fz = sp;
            put(m, k == 0 ? TreeAModels.LINK : k == 1 ? TreeAModels.LINK2 : TreeAModels.TIP, x, y, z, q);
            x += ux * l; y += uy * l; z += uz * l;
        }
    }
    private static void thumb(MagicMesh m, float x, float y, float z, float pitch, float q, float shut) {
        float cp = cos(pitch), sp = sin(pitch);
        for (int k = 0; k < 2; k++) {
            float side = k == 0 ? mix(0.9f, 0.25f, shut) : mix(0.5f, -1.5f, shut), fwd = k == 0 ? mix(0.8f, 0.75f, shut) : mix(1f, 0.25f, shut), in = k == 0 ? mix(0.2f, 0.75f, shut) : mix(0.25f, 0.55f, shut);
            along(side, fwd * sp - in * cp, fwd * cp + in * sp, 0); put(m, k == 0 ? TreeAModels.LINK : TreeAModels.TIP, x, y, z, q * 1.02f); x += ux * 0.55f * q; y += uy * 0.55f * q; z += uz * 0.55f * q;
        }
    }

    // ------------------------------------------------------------------ 2. Rootbound Hold: eight roots plait themselves into a high basket with a knot on top, creak tighter twice and put out leaves
    private static final float[] CH = {-0.45f, 0.0f, 0.7f, 1.5f, 2.3f, 3.0f, 3.45f, 3.72f}, CR = {1.55f, 1.72f, 2.02f, 2.04f, 1.78f, 1.25f, 0.68f, 0.26f};
    private static float cageR(float h) { int i = 0; while (i < 6 && h > CH[i + 1]) i++; float k = smooth((h - CH[i]) / (CH[i + 1] - CH[i])); return mix(CR[i], CR[i + 1], mix(k, (h - CH[i]) / (CH[i + 1] - CH[i]), 0.6f)); }
    private static void hold(MagicMesh m, float t) {
        if (t >= 58) return;
        final float Z = 8; m.hold(Z);
        float end = smooth((t - 47) / 10f), jolt = 0.13f * (1 - back((t - 14.5f) / 3f)) - 0.07f * back((t - 24) / 3f) - 0.07f * back((t - 34) / 3f), tight = 1 + (t < 14.5f ? 0.13f : jolt), shake = t > 24 && t < 28 || t > 34 && t < 38 ? 0.03f * sin(t * 5) : 0, sink = -3.9f * end;
        for (int k = 0; k < 8; k++) {
            float way_ = k % 2 == 0 ? 1 : -1, a0 = TAU * (k / 2 + (k % 2) * 0.5f) / 4 + 0.2f, g = ease((t - 0.5f - 0.7f * (k % 4)) / 13f); way = 0;
            for (int i = 0; i < 17; i++) { float s = i / 16f, h = -0.45f + 4.15f * s, a = a0 + way_ * 1.75f * s, r = cageR(h) * tight + 0.13f * sin(s * 11.0f + (k % 2) * PI) + shake; go(sin(a) * r, h * mix(1, 0.97f, 1 - tight) + sink, Z + cos(a) * r); }
            bend(m, TreeAModels.ROOT, g, 0.86f, 0.55f, k, 0, 0, WHITE, 1);
        }
        for (int k = 0; k < 2; k++) {                                              // two withies woven round it
            float h = k == 0 ? 0.95f : 2.15f, g = smooth((t - 7 - 3 * k) / 8f); way = 0;
            for (int i = 0; i < 22; i++) { float s = i / 21f, a = 1.3f + 2.4f * k + (k == 0 ? 1 : -1) * s * (TAU + 0.25f), r = cageR(h) * tight + 0.12f * sin(a * 4 + k * PI); go(sin(a) * r, h + 0.10f * sin(a * 3) + 0.10f * s + sink, Z + cos(a) * r); }
            bend(m, TreeAModels.ROOT, g, 0.52f, 0.9f, 0, 0, 0, WHITE, 1);
        }
        turn(0.4f + 0.12f * jolt, 0, 0); float kn = back((t - 12) / 4f); if (t > 12) put(m, TreeAModels.KNOT, 0, 3.42f + 0.6f * jolt + sink, Z, 1.15f * kn);
        // sods round its feet
        for (int k = 0; k < 8; k++) { float a = TAU * k / 8 + 0.2f, r = 2.05f, s = back((t - 1 - 0.4f * k) / 5f) * (1 - end); if (t > 1 + 0.4f * k) { turn(a, 0.4f, 0); put(m, TreeAModels.SOD, sin(a) * r, -0.06f, Z + cos(a) * r, 1.05f * s); } }
        burst(m, TreeAModels.CLOD, 8, 31, 0, 0, Z, 1.7f, 0.05f, 0.26f, 0.8f, t - 2, 16);
        for (int b = 0; b < 4; b++) { float q = t - (b == 0 ? 2 : b == 1 ? 14.5f : b == 2 ? 24 : 34); for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + b; puff(m, false, sin(a) * 2.1f, 0.2f + (b > 0 ? 1.2f * rnd(i, b) : 0), Z + cos(a) * 2.1f, b == 0 ? 0.9f : 0.65f, (q - 0.3f * i) / 13f, DUST, 0.7f); } if (b > 0) burst(m, TreeAModels.SPLINTER, 5, 40 + b, 0, 1.9f, Z, 1.8f, 0.05f, 0.14f, 0.8f, q, 11); }
        // at last it puts out leaves
        for (int i = 0; i < 26; i++) {
            float s = back((t - 36 - 0.3f * i) / 5f) * (1 - end); if (t < 36 + 0.3f * i || s <= 0) continue;
            float h = 0.6f + 2.8f * ((i * 0.618f) % 1f), a = i * 2.39996f, r = cageR(h) * tight + 0.12f; along(sin(a), 0.75f, cos(a), i); put(m, TreeAModels.LEAF, sin(a) * r, h + sink, Z + cos(a) * r, (0.45f + 0.3f * rnd(i, 47)) * s, -99, 99, 0.2f, SAP, 0);
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ 3. Moss Mantle: moss creeps in over the ground and grows up to a shaggy cloak; he shakes himself, and spores and dew fly
    private static void mantle(MagicMesh m, float t) {
        if (t >= 54) return;
        float up = 2.35f * smooth((t - 1.5f) / 10.5f), q = t - 13, wag = q > 0 ? (float) Math.exp(-q * 0.19f) : 0, yaw = 0.42f * sin(q * 1.15f) * wag * clamp(q), off = smooth((t - 43) / 10f), flare = 1.04f + 0.13f * wag * clamp(q) * Math.abs(cos(q * 1.15f)) + 0.012f * sin(t * 0.22f);
        turn(yaw, 0, 0.05f * sin(q * 1.15f + 1) * wag * clamp(q));
        for (int i = 0; i < 16; i++) {                                             // it creeps in from all sides
            float a = i * 2.39996f, r = mix(2.6f + rnd(i, 1), 0.95f, smooth((t - 0.2f * i) / 8f)), s = clamp(t / 3f) * (1 - smooth((t - 9 - 0.2f * i) / 4f)); if (s > 0) { float x = sin(a) * r, z = cos(a) * r; turn(a, 0, 0); put(m, TreeAModels.TUFT, x, 0.05f + 0.05f * sin(t + i), z, 1.5f * s); }
        }
        turn(yaw, 0, 0.05f * sin(q * 1.15f + 1) * wag * clamp(q)); put(m, TreeAModels.MANTLE, 0, -2.3f * off, 0, flare, 2.3f * off / flare, up, 0, WHITE, 0);
        if (t > 2 && t < 13) for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.35f, h = Math.min(1.9f, up); m.sprite(SOFT, true, sin(a) * 0.95f, h, cos(a) * 0.85f, 0.26f, 0, alpha(SAP, 0.55f * clamp((13 - t) / 3f))); }      // the growing edge
        for (int i = 0; i < 10; i++) { float a = i * TAU / 10; puff(m, false, sin(a) * 1.15f, 0.12f, cos(a) * 1.1f, 0.6f, (t - 1 - 0.4f * i) / 14f, MOSS, 0.7f); }
        // the shake
        if (q > 0.5f) {
            float e = q - 0.5f;
            for (int i = 0, n = m.some(18, 8); i < n; i++) {
                float a = i * 2.39996f, h = 0.7f + 1.0f * rnd(i, 2), v = 0.13f + 0.09f * rnd(i, 3), late = 3.5f * rnd(i, 4), p = e - late; if (!thrown(sin(a), h, cos(a), sin(a) * v, 0.17f + 0.08f * rnd(i, 5), cos(a) * v, p)) continue;
                float on = clamp((17 - p) / 5f), vy = 0.17f + 0.08f * rnd(i, 5) - 0.068f * p; if (on <= 0) continue;
                m.streak(LICK, false, hx - sin(a) * v * 2.2f, hy - vy * 2.2f, hz - cos(a) * v * 2.2f, sin(a) * v * 2.6f, vy * 2.6f, cos(a) * v * 2.6f, 0.115f, alpha(RIVER, 0.5f * on), alpha(SKY, on)); if (i % 2 == 0) m.sprite(SPARK, true, hx, hy, hz, 0.16f, i, alpha(FOAM, 0.9f * on));
            }
            burst(m, TreeAModels.TUFT, 8, 51, 0, 1.0f, 0, 0.95f, 0.13f, 0.16f, 1.15f, e, 17);
            for (int i = 0; i < 16; i++) { float a = i * TAU / 16 + 0.2f, r = 1.1f + 2.1f * ease(e / 13); puff(m, false, sin(a) * r, 0.75f + 0.7f * rnd(i, 6), cos(a) * r, 0.85f, (e - rnd(i, 7) * 2) / 15f, i % 3 == 0 ? GOLD : MOSS, 0.62f); }
            for (int i = 0, n = m.some(22, 8); i < n; i++) { float a = i * 2.39996f, r = 1.0f + (1.1f + 1.4f * rnd(i, 8)) * ease(e / 22), life = clamp(e / 3) * clamp((30 - e) / 9f); if (life > 0) m.sprite(SOFT, true, sin(a) * r, 0.5f + 1.6f * rnd(i, 9) + 0.25f * sin(t * 0.13f + i), cos(a) * r, 0.085f, 0, alpha(i % 2 == 0 ? GOLD : SAP, life)); }      // spores that hang in the air
        }
    }

    // ------------------------------------------------------------------ 4. Sapling's Gift: a sprout, a young tree, a tree in blossom; an apple of golden light falls to every ally and opens
    private static final float[] KIN = {0, 0, 3f, 2f, -3f, 2.5f, 1.2f, -3.2f};
    private static void sapling(MagicMesh m, float t) {
        if (t >= 58) return;
        final float X = -2.35f, Z = 0.6f; float gone = smooth((t - 46) / 11f), hot = 0.75f * smooth((t - 43) / 8f);
        turn(0.3f, 0, 0.03f * sin(t * 0.2f));
        if (t < 8.5f) put(m, TreeAModels.SPROUT, X, -0.75f * (1 - back((t - 0.8f) / 3f)), Z, 1.05f + 0.9f * smooth((t - 3) / 5f));
        if (t > 7 && t < 13) put(m, TreeAModels.YOUNG, X, 0, Z, mix(0.45f, 1.45f, smooth((t - 7) / 6f)));
        if (t >= 12) put(m, TreeAModels.TREE, X, 0, Z, mix(0.50f, 1f, back((t - 12) / 6f)) * (1 + 0.012f * sin(t * 0.3f)), -99, 99, hot, 0xFFDFF5A0, gone);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5, s = back((t - 0.5f) / 3f) * (1 - smooth((t - 48) / 6f)), r = 0.28f + 0.42f * smooth((t - 3) / 12f); turn(a, 0.45f, 0); put(m, TreeAModels.SOD, X + sin(a) * r, -0.10f, Z + cos(a) * r, 0.7f * s); }
        burst(m, TreeAModels.CLOD, 6, 61, X, 0, Z, 0.2f, 0.06f, 0.2f, 0.7f, t - 1, 12);
        for (int i = 0; i < 6; i++) puff(m, false, X + 0.5f * sin(i), 0.1f, Z + 0.5f * cos(i), 0.5f, (t - 1 - 0.5f * i) / 12f, DUST, 0.6f);
        // light that rises through the wood while it grows
        if (t > 2 && t < 22) for (int k = 0; k < 3; k++) { float on = clamp((t - 2) / 4f) * clamp((22 - t) / 5f), high = mix(0.6f, 3.6f, smooth((t - 4) / 13f)); for (int i = 0; i <= 8; i++) { float s = i / 8f, a = k * TAU / 3 + s * 2.2f + t * 0.10f, r = 0.30f + 0.75f * s * s * high / 3.6f; m.point(X + sin(a) * r, 0.1f + s * high, Z + cos(a) * r, 0.06f + 0.04f * s, alpha(k == 1 ? AMBER : GREEN, 0.7f * on * sin(PI * clamp(0.08f + s * 0.92f)))); } m.ribbon(RIBBON, true, 1.2f, -t * 0.09f); }
        // the gifts
        int n = m.places < 0 ? 4 : Math.min(8, m.places + 1);                       // the caster's own is the first
        for (int k = 0; k < n; k++) {
            boolean own = k == 0; int p = k - 1; float ex = own ? 0 : m.places < 0 ? KIN[k * 2] : m.place[p * 3], ey = own || m.places < 0 ? 0 : m.place[p * 3 + 1], ez = own ? 0 : m.places < 0 ? KIN[k * 2 + 1] : m.place[p * 3 + 2];
            float a = k * TAU / Math.max(3, n) + 0.9f, bx_ = X + sin(a) * 1.45f, by_ = 2.15f + 0.25f * (k % 2), bz_ = Z + cos(a) * 1.45f, ripe = back((t - 15 - 0.3f * k) / 3.5f), fall = clamp((t - 19.5f - 0.5f * k) / 7f), open = clamp((t - 26.5f - 0.5f * k) / 13f);
            float top = ey + 2.35f; float x = mix(bx_, ex, smooth(fall)), z = mix(bz_, ez, smooth(fall)), y = mix(by_, top, fall) + 1.25f * 4 * fall * (1 - fall);
            if (t > 15 + 0.3f * k && open <= 0) {
                m.halo(x, y, z, 0.25f, 0.85f * ripe, alpha(GOLD, 0.55f)); turn(a + t * 0.05f, 0, 0.2f * sin(t * 0.3f + k)); put(m, TreeAModels.APPLE, x, y, z, 1.55f * ripe, -99, 99, 0.18f, 0xFFFFF0B0, 0);
                if (fall > 0) { for (int i = 0; i <= 6; i++) { float s = Math.max(0, fall - 0.055f * i); m.point(mix(bx_, ex, smooth(s)), mix(by_, top, s) + 5f * s * (1 - s), mix(bz_, ez, smooth(s)), 0.16f * (1 - i / 7f), alpha(GOLD, 0.8f * (1 - i / 6f))); } m.ribbon(RIBBON, true, 1, -t * 0.1f); }
            }
            if (open > 0 && open < 1) {                                             // it opens like a flower, and green light sinks down over them
                float on = clamp(open * 6) * (1 - open); for (int i = 0; i < 5; i++) { float g = i * TAU / 5 + open * 0.6f, tilt = 1.3f * ease(open * 3); along(sin(g) * sin(tilt), cos(tilt), cos(g) * sin(tilt), 0); put(m, TreeAModels.LEAF, ex, top - 0.1f - 0.4f * open, ez, 0.62f * ease(open * 5) * (1 - smooth((open - 0.7f) / 0.3f)), -99, 99, 0.55f, 0xFFFFE27A, 0); }
                m.light(ex, top - 0.4f * open, ez, 0.75f, GOLD, 0.9f * on);
                for (int k2 = 0; k2 < 3; k2++) { for (int i = 0; i <= 6; i++) { float s = i / 6f, g = k2 * TAU / 3 + s * 2.4f + t * 0.12f; m.point(ex + sin(g) * (0.25f + 0.40f * s), top - 0.15f - s * 2.1f * ease(open * 2.2f), ez + cos(g) * (0.25f + 0.40f * s), 0.11f, alpha(k2 == 0 ? GOLD : GREEN, 1.25f * on * (1 - 0.7f * s))); } m.ribbon(RIBBON, true, 1, t * 0.08f); }
                for (int i = 0; i < 5; i++) { float g = i * 2.4f + k, r = 0.55f; m.sprite(SPARK, true, ex + sin(g) * r, ey + 0.3f + 1.8f * frac(open * 1.4f + i * 0.21f), ez + cos(g) * r, 0.15f, i, alpha(SAP, on * 1.2f)); }
            }
        }
        if (t > 17) for (int i = 0, all = m.some(9, 4); i < all; i++) { float s = frac((t - 17) * 0.022f + rnd(i, 71)), a = i * 2.4f, r = 1.0f + 1.0f * rnd(i, 72), on = clamp(s * 6) * clamp((1 - s) * 6) * (1 - gone); turn(t * 0.1f + i, 0.8f + 0.7f * sin(t * 0.17f + i), t * 0.07f); put(m, TreeAModels.FLOWER, X + sin(a + t * 0.02f) * r, 3.2f * (1 - s), Z + cos(a + t * 0.02f) * r, 0.55f * on); }      // blossoms that sink
    }

    // ------------------------------------------------------------------ 5. Year-Ring Wall: a slice of the World-Tree stands up, two more beside it; their rings turn against each other like a lock and click fast
    private static void wall(MagicMesh m, float t) {
        if (t >= 66) return;
        final float R = 1.93f, Q = 0.95f; float end = smooth((t - 53) / 12f), lock = t - 18, push = lock > 0 ? 0.55f * clamp(lock / 1.5f) * (float) Math.exp(-lock * 0.13f) : 0;
        for (int k = 0; k < 3; k++) {
            float late = k == 0 ? 0 : 2.5f + k * 0.8f, yaw = k == 0 ? 0 : k == 1 ? 1.24f : -1.24f, q = t - late, lie = 1.5708f * (1 - back((q - 1.5f) / 6.5f)), dx = sin(yaw), dz = cos(yaw), far = 2.35f + push, rise = clamp(q / 1.8f), d = far + sin(lie) * R * Q, y = cos(lie) * R * Q - 0.45f * (1 - rise) + 0.12f - 4.3f * end;
            if (q <= 0) continue;
            for (int i = 0; i < 4; i++) {
                float a = i == 0 ? 0 : i == 1 ? 2.3f * (1 - turned(t - k * 0.5f, 7, 12.5f)) : i == 2 ? -3.1f * (1 - turned(t - k * 0.5f, 8, 15.2f)) : 4.4f * (1 - turned(t - k * 0.3f, 9, 18));
                turn(yaw, -lie, -a + (i == 0 ? 0.12f * end : 0)); float hot = lock > 0 && i > 0 ? 0.45f * (float) Math.exp(-lock * 0.28f) : 0; put(m, i == 0 ? TreeAModels.SLABRIM : i == 1 ? TreeAModels.SLABA : i == 2 ? TreeAModels.SLABB : TreeAModels.SLABC, dx * d, y, dz * d, Q, -99, 99, hot, 0xFFFFE9A0, 0);
            }
            // at every click a spark runs along the notch; at the last one the river stands in one line from bottom to top
            for (int c_ = 0; c_ < 3; c_++) { float at = t - k * (c_ == 2 ? 0.3f : 0.5f) - (c_ == 0 ? 12.5f : c_ == 1 ? 15.2f : 18), r = c_ == 0 ? 1.3f : c_ == 1 ? 0.85f : 0.3f; if (at > 0 && at < 5) for (int s = -1; s <= 1; s += 2) for (int f = -1; f <= 1; f += 2) m.sprite(SPARK, true, dx * (d + 0.33f * f), y + r * s, dz * (d + 0.33f * f), 0.6f * (1 - at / 5), at * 0.3f, alpha(GOLD, 1 - at / 5)); }
            if (lock > 0 && t < 58) for (int f = -1; f <= 1; f += 2) {
                float on = 0.55f * (0.45f + 0.75f * (float) Math.exp(-lock * 0.16f) + 0.08f * sin(t * 0.5f)) * (1 - smooth((t - 50) / 6f)), z = d + 0.36f * f; for (int i = 0; i <= 6; i++) { float s = i / 6f; m.point(dx * z, y + (2 * s - 1) * 1.86f * Q, dz * z, 0.17f, alpha(RIVER, on * clamp(sin(PI * s) * 3 + 0.25f))); } m.ribbon(RIBBON, true, 1.5f, -t * 0.08f);
            }
            burst(m, TreeAModels.CLOD, 5, 81 + k, dx * 2.4f, 0, dz * 2.4f, 1.0f, 0.05f, 0.18f, 0.8f, q - 1, 12);
            for (int i = 0; i < 5; i++) { float s = (i - 2) * 0.75f; puff(m, false, dx * 2.5f + dz * s, 0.12f, dz * 2.5f - dx * s, 0.75f, (q - 5 - 0.3f * i) / 13f, DUST, 0.75f); puff(m, false, dx * 2.5f + dz * s, 0.1f, dz * 2.5f - dx * s, 0.75f, (t - 54 - i * 0.4f) / 11f, DUST, 0.6f); }
            if (lock > 0) {                                                         // the last click shoves
                for (int i = 0; i < 6; i++) { float s = (i - 2.5f) * 0.62f, o = 2.8f + 2.6f * ease(lock / 12); puff(m, false, dx * o + dz * s * (o / 2.8f), 0.35f + 0.9f * rnd(i, 3), dz * o - dx * s * (o / 2.8f), 0.85f, (lock - 0.4f * rnd(i, 4)) / 13f, 0xFFD8BE8A, 0.85f); }
                if (lock < 9) for (int i = 0, n = m.some(7, 4); i < n; i++) { float s = (i - (n - 1) / 2f) * 0.55f, h = 0.4f + 2.6f * rnd(i, 9 + k), o = 2.8f + 0.42f * lock, on = clamp((9 - lock) / 5f); m.streak(SOFT, true, dx * (o - 0.9f) + dz * s, h, dz * (o - 0.9f) - dx * s, dx * 1.2f, 0, dz * 1.2f, 0.12f, alpha(AMBER, 0), alpha(GOLD, 0.9f * on)); }
                burst(m, TreeAModels.SPLINTER, 5, 91 + k, dx * 2.8f, 1.2f, dz * 2.8f, 0.8f, 0.10f, 0.14f, 1f, lock, 13);
            }
        }
    }
    /** A ring of the lock: turns from {@code a} on, faster in the middle, runs a hair too far and falls into its notch at {@code b}. */
    private static float turned(float t, float a, float b) { float s = clamp((t - a) / (b - a)); return t >= b ? 1 + 0.05f * sin((t - b) * 2.6f) * (float) Math.exp(-(t - b) * 1.1f) : 1.03f * smooth(s) - 0.03f * s; }

    // ------------------------------------------------------------------ 6. River Cleave: the river leaves the shield, rears up as a blade of water and runs down the line; fish leap, a stream bed stays
    /** The wave: painted water that swells and leans as it runs, with streams of light sliding up over it and white fingers of foam along its edge. */
    private static void flow(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float tall, float t, float on) {
        if (on <= 0.02f) return;
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i < d.faces; i++) {
            boolean foam = d.part[i] == 1; if (foam && pass == 1) continue;
            System.arraycopy(d.at, i * 12, c, 0, 12);
            for (int k = 0; k < 12; k += 3) { float h = c[k + 1] / d.high; w[k] = x + (c[k] * (1 + 0.10f * sin(c[k + 2] * 2.6f + h * 3 - t * 1.1f)) + 0.09f * sin(h * 4 + c[k + 2] * 1.4f - t * 0.8f) * h) * scale; w[k + 1] = y + (c[k + 1] + 0.05f * sin(c[k + 2] * 3 - t * 1.3f)) * scale * tall; w[k + 2] = z + c[k + 2] * scale; }
            float px = w[6] - w[0], py = w[7] - w[1], pz = w[8] - w[2], vx = w[9] - w[3], vy = w[10] - w[4], vz = w[11] - w[5], nx = py * vz - pz * vy, ny = pz * vx - px * vz, nz = px * vy - py * vx, l = len(nx, ny, nz), ex = m.eye(0) - w[0], ey = m.eye(1) - w[1], ez = m.eye(2) - w[2], f = (nx * ex + ny * ey + nz * ez) / l / len(ex, ey, ez);
            if (f <= 0) continue;
            float lit = 0.86f + 0.16f * ny / l + 0.12f * nx / l;
            for (int j = 0; j < 4; j++) {
                int k = j == 2 ? 3 : j == 3 ? 2 : j; float h = clamp(c[k * 3 + 1] / d.high); int col = blend(foam ? 0xFFF4FCFF : blend(0xFF3E78B0, WHITE, smooth(h * 1.5f)), 0xFF000000, 1 - clamp(lit));
                if (pass == 0) m.node(w[k * 3], w[k * 3 + 1], w[k * 3 + 2], d.uv[i * 8 + k * 2], d.uv[i * 8 + k * 2 + 1], alpha(col, on * (foam ? 1 : 0.95f)));
                else m.node(w[k * 3], w[k * 3 + 1], w[k * 3 + 2], c[k * 3 + 2] * 0.22f + 0.3f - h * 0.2f, h * 0.55f - t * 0.06f, alpha(SKY, on * (0.18f + 0.34f * h)));
            }
            m.net(pass == 0 ? KIT_TREEA : FLAME, pass == 1, 2);
        }
    }
    private static void river(MagicMesh m, float t) {
        if (t >= 48) return;
        final float L = 22.5f, X = 0.35f; float head = 2.1f + (L - 2.1f) * clamp((t - 12) / 6.5f), on = 1 - smooth((t - 20) / 5f), dry = 1 - smooth((t - 36) / 11f);
        // it runs out over the rim of the shield and gathers before him
        if (t > 1 && t < 19) for (int k = 0; k < 5; k++) {
            float run = smooth((t - 1 - 0.4f * k) / 6f), let = smooth((t - 12) / 6f); if (run <= let) continue;
            for (int i = 0; i <= 10; i++) { float s = mix(let, run, i / 10f), side = (k - 2) * 0.20f, bow = sin(PI * Math.min(1, s * 1.15f)); m.point(X + 0.25f * (1 - s) + side * (0.5f + 0.9f * s) + 0.06f * sin(s * 9 - t * 0.8f + k), mix(1.72f, 0.10f, s * s) + 0.42f * bow * (1 - s * 0.6f), mix(0.85f, 2.5f, s), 0.22f + 0.08f * bow, alpha(k % 2 == 0 ? RIVER : SKY, (k % 2 == 0 ? 1 : 0.4f) * clamp((14.5f - t) / 2.5f) * clamp(i * 0.5f) * clamp((10 - i) * 0.6f + 0.3f))); }
            m.ribbon(RIBBON, k % 2 != 0, 1.6f, -t * 0.14f);
        }
        float well = smooth((t - 5) / 8f) * on;
        if (well > 0) for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.12f, z = t < 12 ? 2.2f : head; m.sprite(SMOKE, false, X + sin(a) * 0.75f, 0.20f, z + cos(a) * 0.9f, 0.45f * well, a, alpha(FOAM, 0.65f * well)); }
        // the blade itself
        float tall = back((t - 8.5f) / 4.5f) * mix(1, 0.25f, smooth((t - 19.5f) / 4f));
        if (t > 8.5f) flow(m, TreeAModels.CREST, X, 0.0f, head, 1.12f, Math.max(0.05f, tall), t, on * clamp((t - 8.5f) / 2));
        if (t > 9 && on > 0) {
            for (int i = 0, n = m.some(12, 6); i < n; i++) { float s = (i + 0.5f) / n, side = i % 2 == 0 ? 1 : -1, w_ = frac(t * 0.11f + rnd(i, 3)); puff(m, false, X + side * (0.55f + 1.2f * w_), 0.15f + 0.5f * w_, head + 2.6f - 5.4f * s, 0.70f, 0.05f + 0.93f * w_, i % 3 == 0 ? SKY : FOAM, 0.95f * on * clamp(tall)); }          // spray thrown to both sides
            for (int i = 0; i < 6; i++) { float w_ = frac(t * 0.16f + i / 6f); puff(m, false, X + 0.25f * sin(i * 2.4f), (3.15f - 1.1f * w_ * w_) * 1.12f * tall, head + (1.3f + 1.5f * w_) * 1.12f, 0.42f, 0.08f + 0.9f * w_, FOAM, on * clamp(tall)); }          // foam that breaks off the lip
            if (t > 13) for (int i = 0, n = m.some(10, 5); i < n; i++) { float w_ = frac(t * 0.13f + rnd(i, 13)), side = i % 2 == 0 ? 1 : -1, x = X + side * (0.5f + 1.7f * w_), y = 0.4f + 2.0f * w_ * (1.25f - w_) * 1.6f, z = head + 2.0f - 4 * rnd(i, 14) - 1.5f * w_; m.streak(LICK, false, x, y, z, side * 0.22f, 0.30f * (0.6f - w_), -0.25f, 0.085f, alpha(RIVER, 0.4f), alpha(SKY, on * clamp((1 - w_) * 4))); }
        }
        // two fish leap out of it
        if (t > 11 && t < 31) for (int k = 0; k < 2; k++) {
            float u = (t - 12 - 4.5f * k) / 11f; if (u <= 0 || u >= 1) continue;
            float side = k == 0 ? 1 : -1, x = X + side * (0.55f + 1.15f * u), y = 0.2f + 9.2f * u * (1 - u), z = 3.0f + 5.5f * k + (k == 0 ? 11 : 10) * u, s = 1.55f * clamp(u * 8) * clamp((1 - u) * 8), swim = 0.35f * sin(t * 1.7f + k), pitch = (float) Math.atan2(9.2f * (1 - 2 * u), 10.5f);
            turn(side * 0.15f + 0.4f * swim, pitch, side * 0.5f); put(m, TreeAModels.FISH, x, y, z, s); float bx_ = x - fx * 0.50f * s, by_ = y - fy * 0.50f * s, bz_ = z - fz * 0.50f * s; turn(side * 0.15f - 1.2f * swim, pitch, side * 0.5f); put(m, TreeAModels.FISHTAIL, bx_, by_, bz_, s); m.sprite(SPARK, true, x, y + 0.2f, z, 0.35f, t * 0.1f, alpha(FOAM, 0.6f * clamp(sin(u * 14))));
        }
        // the bed it leaves
        if (t > 12 && dry > 0) {
            float far = Math.min(L, head + 1.2f); int n = 11;
            for (int layer = 0; layer < 2; layer++) {
                for (int i = 0; i <= n; i++) { float z = 1.4f + (far - 1.4f) * i / n, half = (layer == 0 ? 0.95f : 0.62f) * (1 + 0.16f * sin(z * 1.7f)) * clamp((z - 1.0f) * 1.2f) * clamp((L + 0.4f - z) * 0.9f), mid = X + 0.16f * sin(z * 0.9f), e = clamp(i * 0.8f) * clamp((n - i) * 0.8f + 0.1f); for (int j = -1; j <= 1; j++) m.node(mid + j * half, layer == 0 ? 0.025f : 0.045f, z, 0.5f + 0.42f * j, z * 0.16f - t * 0.05f * layer, alpha(layer == 0 ? j == 0 ? DEEP : EARTH : j == 0 ? RIVER : DEEP, dry * e * (layer == 0 ? 0.96f : 0.75f))); }
                m.net(layer == 0 ? SOFT : FLAME, layer == 1, 3);
            }
            for (int i = 0, all = m.some(18, 9); i < all; i++) { float z = 2.4f + (L - 3) * (i + 0.5f * rnd(i, 5)) / all, side = i % 2 == 0 ? 1 : -1, s = back((head - 2.4f - z) / 2f) * dry; if (head - 2.4f <= z || s <= 0) continue; turn(i * 1.3f, 0, 0); put(m, TreeAModels.PEBBLE, X + side * (0.80f + 0.32f * rnd(i, 6)), 0.03f, z, (0.8f + 0.7f * rnd(i, 7)) * s); }
            for (int i = 0; i < 9; i++) { float z = 3.4f + (L - 5) * i / 9f, side = i % 2 == 0 ? -1 : 1, s = back((head - 3 - z) / 4f) * dry; if (head - 3 <= z || s <= 0) continue; turn(i * 0.9f, 0, 0.05f * sin(t * 0.22f + i)); put(m, TreeAModels.REEDS, X + side * (1.18f + 0.25f * rnd(i, 8)), 0, z, (0.85f + 0.35f * rnd(i, 9)) * s); }
        }
    }

    // ------------------------------------------------------------------ 7. Skipping Slice: four thin slices of wood skip twice over the ground like flat stones, every skip a ripple of year rings, and cut into the foes
    private static final float[] PREY = {-2.6f, 9.5f, 1.2f, 11.5f, 3.4f, 8.6f, -0.6f, 13f};
    private static void slices(MagicMesh m, float t) {
        if (t >= 42) return;
        int n = m.places < 0 ? 4 : m.places == 0 ? 0 : Math.min(4, m.places);
        for (int k = 0; k < 4; k++) {
            float land = 14 + 4 * k, start = land - 9.5f, q = t - start; int p = n == 0 ? k : k % n;
            float ex = m.places > 0 ? m.place[p * 3] : PREY[p * 2], ey = m.places > 0 ? m.place[p * 3 + 1] : 0, ez = m.places > 0 ? m.place[p * 3 + 2] : PREY[p * 2 + 1], x0 = 0.55f, y0 = 1.15f, z0 = 0.95f, dx = ex - x0, dz = ez - z0, l = len(dx, 0, dz), side = k % 2 == 0 ? 1 : -1;
            // it slides out of the shield's rings first, and turns there
            float peel = clamp((t - start + 4.5f) / 4.5f);
            if (q <= 0) { if (peel <= 0) continue; turn((float) Math.atan2(dx, dz) * smooth(peel), 0.5f * smooth(peel), t * 0.55f); put(m, TreeAModels.SLICE, x0 + 0.1f, y0 + 0.75f * smooth(peel), z0 - 0.15f + 0.35f * smooth(peel), 0.55f + 0.75f * smooth(peel), -99, 99, 0.5f * (1 - peel), GOLD, 0); continue; }
            float u = q / 9.5f;
            if (u < 1) {
                float curve = side * 1.1f * sin(PI * u), nx = dz / l, nz = -dx / l; place(u, y0 + 0.75f, ey); float x = x0 + dx * u + nx * curve, z = z0 + dz * u + nz * curve, y = hy;
                lean(dx / l, dz / l, 0.95f * side, q * 1.05f); put(m, TreeAModels.SLICE, x, y, z, 1.3f);
                for (int i = 0; i <= 8; i++) { float s = Math.max(0, u - 0.032f * i), cv = side * 1.1f * sin(PI * s); place(s, y0 + 0.75f, ey); m.point(x0 + dx * s + nx * cv, hy, z0 + dz * s + nz * cv, 0.42f * (1 - i / 9f), alpha(i < 3 ? GOLD : AMBER, 0.85f * (1 - i / 8f))); } m.ribbon(RIBBON, true, 1.2f, -t * 0.12f);
            } else if (t < land + 11) {                                             // it stays stuck in the foe
                float e = t - land, drop = smooth((e - 6) / 5f); lean(dx / l, dz / l, 0.95f * side, 9.98f + 0.25f * sin(e * 2.4f) * (float) Math.exp(-e * 0.4f)); put(m, TreeAModels.SLICE, ex - dx / l * 0.22f, ey + 1.15f, ez - dz / l * 0.22f, 1.3f * (1 - drop));
                burst(m, TreeAModels.SPLINTER, 8, 101 + k, ex, ey + 1.15f, ez, 0.2f, 0.11f, 0.16f, 1.1f, e, 12); if (e < 5) { m.light(ex, ey + 1.15f, ez, 0.9f, GOLD, 0.8f * (1 - e / 5)); for (int s = -1; s <= 1; s += 2) m.streak(SOFT, true, ex, ey + 1.15f, ez, s * dz / l * (1.1f + 0.2f * e), 0.8f * side * s, -s * dx / l * (1.1f + 0.2f * e), 0.13f * (1 - e / 5), WHITE, alpha(GOLD, 0)); }
            }
            for (int j = 0; j < 2; j++) {                                          // the two skips
                float at = j == 0 ? 0.36f : 0.70f, e = q - at * 9.5f, cv = side * 1.1f * sin(PI * at); if (e <= 0 || e >= 15) continue;
                float x = x0 + dx * at + dz / l * cv, z = z0 + dz * at - dx / l * cv, y = ey * at + 0.05f, on = clamp((15 - e) / 8f);
                for (int r = 0, all = m.some(3, 2); r < all; r++) { float rad = 0.35f + 0.42f * r + (0.75f + 0.2f * r) * ease((e - r * 1.4f) / 11); if (e < r * 1.4f) break; float w_ = 0.17f - 0.03f * r; m.ring(0, rad - w_, alpha(EARTH, 0)); m.ring(0.03f, rad, alpha(r == 1 ? AMBER : GOLD, on)); m.ring(0, rad + w_, alpha(EARTH, 0.55f * on)); m.turned(RIBBON, false, x, y, z, 0, 1, 0, m.some(14, 9), 4, 0.5f, 0.25f, r, 0, EVEN); }
                burst(m, TreeAModels.CLOD, 4, 111 + k * 2 + j, x, y, z, 0.25f, 0.06f, 0.19f, 0.55f, e, 11); for (int i = 0; i < 4; i++) puff(m, false, x + 0.4f * sin(i * 1.6f), y, z + 0.4f * cos(i * 1.6f), 0.42f, e / 10f, DUST, 0.7f);
            }
        }
    }
    /** How high a skipping slice is at a share of its way. */
    private static void place(float u, float y0, float ey) { float a = 0.36f, b = 0.70f, g = 0.24f; hy = u < a ? mix(y0, g, (u / a) * (u / a)) : u < b ? g + 1.15f * 4 * (u - a) * (b - u) / ((b - a) * (b - a)) : g + (1.15f - g) * (u - b) / (1 - b) + 0.5f * 4 * (u - b) * (1 - u) / ((1 - b) * (1 - b)); hy += ey * u; }
    /** The slice flat on its way, leaning over to one side, spun by {@code spin}. */
    private static void lean(float dx, float dz, float roll, float spin) {
        float s = sin(roll), c_ = cos(roll); fx = dz * s; fy = c_; fz = -dx * s; float ax_ = dx, ay_ = 0, az_ = dz, bx_ = fy * az_ - fz * ay_, by_ = fz * ax_ - fx * az_, bz_ = fx * ay_ - fy * ax_, p = cos(spin), q = sin(spin);
        sx = ax_ * p + bx_ * q; sy = ay_ * p + by_ * q; sz = az_ * p + bz_ * q; ux = fy * sz - fz * sy; uy = fz * sx - fx * sz; uz = fx * sy - fy * sx;
    }

    // ------------------------------------------------------------------ 8. Felling Blow: a hewn trunk rises behind him, creaks, tips, and comes down beside the shield; the ground leaps in a low wave of sods
    private static void felling(MagicMesh m, float t) {
        if (t >= 58) return;
        final float X = 1.75f, Z = -2.3f; float up = back((t - 0.5f) / 8f), e = t - 24, tip = t < 24 ? 0.07f * smooth((t - 9) / 3f) + 0.05f * smooth((t - 12.5f) / 1.5f) + 1.40f * (float) Math.pow(clamp((t - 13) / 11f), 2.6) : 1.52f - 0.10f * Math.abs(sin(e * 0.75f)) * (float) Math.exp(-e * 0.32f), sink = 1.9f * smooth((t - 43) / 14f), creak = t > 9 && t < 14 ? 0.012f * sin(t * 6) : 0;
        turn(0, 0, 0); put(m, TreeAModels.STUMP, X, -1.1f * (1 - up) - sink * 0.7f, Z, 1.0f);
        float y = 0.72f - 7.4f * (1 - up) - sink, z = Z + 0.30f * smooth(tip);          // the hinge
        ux = creak; uy = cos(tip); uz = sin(tip); sx = 1; sy = 0; sz = 0; fx = 0; fy = -uz; fz = uy; put(m, TreeAModels.TRUNK, X, y + 0.10f * sin(tip), z, 1.02f, -99, 99, 0, WHITE, 0);
        burst(m, TreeAModels.SOD, 7, 121, X, 0, Z, 0.9f, 0.06f, 0.22f, 0.8f, t - 1, 14); for (int i = 0; i < 7; i++) { float a = i * 0.9f; puff(m, false, X + 1.1f * sin(a), 0.15f, Z + 1.0f * cos(a), 0.9f, (t - 1 - 0.6f * i) / 15f, DUST, 0.75f); }
        burst(m, TreeAModels.SPLINTER, 6, 131, X, 0.8f, Z + 0.3f, 0.35f, 0.05f, 0.13f, 1.1f, t - 9.5f, 11); burst(m, TreeAModels.SPLINTER, 8, 141, X, 0.8f, Z + 0.4f, 0.35f, 0.09f, 0.2f, 1.3f, t - 14, 13);
        if (t > 12 && t < 26) for (int i = 0, n = m.some(10, 5); i < n; i++) { float q = t - 12 - 0.8f * i; if (q <= 0) continue; float s = 2.5f + 3.8f * rnd(i, 3), a = tip * 0.8f, on = clamp(q) * clamp((13 - q) / 4f); turn(i + t * 0.2f, t * 0.17f + i, i); put(m, TreeAModels.LEAF, X + (rnd(i, 4) - 0.5f) * 2, 0.7f + s * cos(a) - 0.05f * q, Z + s * sin(a) - 0.7f - 0.05f * q, 0.6f * on); }
        if (e <= 0) return;
        for (int r = 0; r < 2; r++) for (int i = 0, n = m.some(r == 0 ? 13 : 17, 8); i < n; i++) {                       // the wave of sods: two rows, one after the other
            float a = TAU * (i + 0.5f * r + 0.3f * rnd(i, r)) / n, rad = 2.5f + 2.2f * r, q = e - 1.2f - 2.6f * r - rnd(i, 5), hop = q > 0 && q < 9 ? sin(PI * q / 9) : 0, there = clamp(q) * (1 - smooth((t - 46) / 8f)); if (there <= 0) continue;
            turn(a, 0.55f * (q < 9 ? hop : 0) + 0.3f, 0.3f * rnd(i, 6)); put(m, TreeAModels.SOD, sin(a) * (rad + 0.05f * Math.min(q, 9)), -0.04f + (0.75f - 0.15f * r) * hop, cos(a) * (rad + 0.05f * Math.min(q, 9)), (1.35f + 0.4f * rnd(i, 7)) * there);
        }
        for (int i = 0; i < 14; i++) { float a = i * TAU / 14, o = 1.4f + 4.4f * ease(e / 13); puff(m, false, sin(a) * o, 0.25f, cos(a) * o, 1.15f, (e - rnd(i, 8)) / 15f, DUST, 0.9f); }
        for (int i = 0; i < 6; i++) { float s = 0.6f + 1.0f * i; puff(m, false, X + (i % 2 == 0 ? 0.8f : -0.8f), 0.2f, Z + 1.2f + s, 0.95f, (e - 0.2f * i) / 14f, DUST, 0.95f); }
        burst(m, TreeAModels.SPLINTER, 8, 151, X, 0.4f, 2.0f, 0.8f, 0.11f, 0.22f, 1.2f, e, 13);
        if (e < 24) for (int i = 0, n = m.some(16, 7); i < n; i++) { float a = i * 2.39996f + e * 0.10f, r = 1.2f + 3.2f * rnd(i, 9), h = (1.0f + 2.3f * rnd(i, 10)) * sin(PI * clamp(e / 24)) + 0.1f, on = clamp(e / 2) * clamp((24 - e) / 5f); turn(a, 0.6f + sin(t * 0.3f + i), t * 0.2f); put(m, TreeAModels.LEAF, X * 0.5f + sin(a) * r, h, 0.9f + cos(a) * r, 0.75f * on); }
        if (e < 5) m.light(X, 0.4f, 0.9f, 2.0f, 0xFFFFE0A0, 0.55f * (1 - e / 5));
    }

    // ------------------------------------------------------------------ 9. Root Drag: many roots, middle and thin, run like ropes under the turf from his feet; the turf bulges and cracks over them, only their hooked ends come out behind the foes, bite, and haul them together
    /** Where each root comes up round the spot (0 = behind it), how far out, how high it rises, and how it winds. The first five are the middle ones, the others are thin. */
    private static final float[] ENDS = {0.28f, 4.0f, 1.00f, 0.4f, -0.52f, 4.5f, 0.75f, 2.1f, 1.02f, 3.8f, 0.85f, 3.3f, -1.18f, 4.1f, 1.05f, 1.2f, 1.72f, 3.7f, 0.70f, 5.0f, -1.85f, 3.9f, 0.80f, 0.1f,
        -0.12f, 4.7f, 0.60f, 2.7f, 0.68f, 4.5f, 0.55f, 4.4f, -0.86f, 3.6f, 0.65f, 0.9f, 1.38f, 4.4f, 0.50f, 1.9f, -1.50f, 4.6f, 0.60f, 5.6f, 2.15f, 3.9f, 0.45f, 3.0f, -2.25f, 4.0f, 0.50f, 4.0f};
    private static final int MIDDLE = 5, ALL = 9;
    private static final float[] kx = new float[6], ky = new float[6], kz = new float[6];
    /** How far the root {@code k} sticks out of the ground at {@code s} of its way: below 0 the turf bulges over it. */
    private static float bare(int k, float s, float t) { return sin(s * 13 + ENDS[k * 4 + 3] * 2 - t * 0.16f); }
    /** The way of the root {@code k} when its end is {@code r} times as far out as at first; {@code up} 0..1 its end has risen, {@code bite} 0..1 it has come down on the foes. */
    private static void root(int k, float t, float r, float up, float bite) {
        final float Z = 8; float a = ENDS[k * 4], out = ENDS[k * 4 + 1] * r, h = ENDS[k * 4 + 2], w = ENDS[k * 4 + 3], s = a > 0 ? 1 : -1, wide = s * (Math.abs(sin(a)) * ENDS[k * 4 + 1] * 0.75f + 1.3f) * mix(0.60f, 1, clamp(r)), deep = k < MIDDLE ? 0.02f : 0.0f;
        kx[0] = s * (0.15f + 0.10f * (k % 4)); ky[0] = -0.30f; kz[0] = 0.25f + 0.08f * (k % 3); kx[1] = wide * 0.40f + 0.25f * sin(w); ky[1] = deep; kz[1] = 2.2f; kx[2] = wide * 0.85f + 0.5f * sin(w * 1.7f); ky[2] = deep; kz[2] = 4.4f;
        kx[3] = mix(wide, sin(a) * (out + 0.6f), 0.55f) + 0.3f * sin(w); ky[3] = deep; kz[3] = Z + Math.min(-1.4f * r, cos(a) * out * 0.5f - 1.2f); kx[4] = sin(a) * (out + 0.75f) + 0.3f * s; ky[4] = deep; kz[4] = Z + cos(a) * (out + 0.75f) - 0.4f; kx[5] = sin(a) * (out + 0.35f); ky[5] = 0.10f; kz[5] = Z + cos(a) * (out + 0.35f);
        way = 0;
        for (int i = 0; i < 19; i++) {
            float f = i / 18f * 5, u; int j = Math.min(4, (int) f); u = f - j; int p = Math.max(0, j - 1), q = Math.min(5, j + 2); float u2 = u * u, u3 = u2 * u, A = -0.5f * u3 + u2 - 0.5f * u, B = 1.5f * u3 - 2.5f * u2 + 1, C = -1.5f * u3 + 2 * u2 + 0.5f * u, D = 0.5f * u3 - 0.5f * u2;
            float bow = (k < MIDDLE ? 0.42f : 0.62f) * sin(PI * i / 18f) * sin(i * 0.75f - t * 0.10f + w), g = i / 23f;
            go(bow + kx[p] * A + kx[j] * B + kx[j + 1] * C + kx[q] * D, ky[p] * A + ky[j] * B + ky[j + 1] * C + ky[q] * D + (i > 1 ? 0.20f * Math.max(-0.7f, bare(k, g, t)) - 0.03f : 0), kz[p] * A + kz[j] * B + kz[j + 1] * C + kz[q] * D);
        }
        // the end: out of the ground, over, and down on the ankles
        float dx = -sin(a), dz = -cos(a), x = kx[5], z = kz[5], H = h * up;
        go(x + dx * 0.10f, 0.45f * H, z + dz * 0.10f); go(x + dx * 0.28f + 0.10f * sin(w), 0.85f * H, z + dz * 0.28f); go(x + dx * 0.58f, H * (1 - 0.12f * bite), z + dz * 0.58f); go(x + dx * 0.88f, H * (0.88f - 0.42f * bite), z + dz * 0.88f - 0.05f * sin(w)); go(x + dx * 1.05f, H * (0.62f - 0.50f * bite), z + dz * 1.05f);
    }
    private static void drag(MagicMesh m, float t) {
        if (t >= 56) return;
        final float Z = 8, RUN = 5; float haul = smooth((t - 18.5f) / 11f), r = mix(1, 0.32f, haul), end = smooth((t - 41) / 14f), bite = smooth((t - 15.5f) / 2.5f), calm = t < 18 ? t : 18 + (t - 18) * 0.4f;
        for (int k = 0; k < ALL; k++) {
            boolean mid = k < MIDDLE; float late = mid ? 0.35f * k : 0.8f + 0.3f * (k - MIDDLE), g = clamp((t - 0.5f - late) / (14.5f - late)); g = mix(g, smooth(g), 0.5f) * (1 - end); if (g <= 0.02f) continue;
            float up = smooth((t - 11.5f - late * 0.4f) / 4) * (haul > 0 && haul < 1 ? 1 + 0.05f * sin(t * 3 + k) : 1); root(k, calm, r, up, bite);
            bend(m, mid ? TreeAModels2.RUNNER : TreeAModels2.THREAD, g, mid ? 1.15f - 0.09f * (k * 2 % 5) : 1, 0.55f, ENDS[k * 4 + 3], RUN, 0, WHITE, 1);
            // the turf bulges where the root runs below it, and breaks open
            if (mid) {
                final int N = 10;
                for (int i = 0; i < N; i++) {
                    float s = 0.03f + 0.75f * i / (N - 1), born = smooth((g - s) * 14), high = born * clamp(0.62f - 0.75f * bare(k, s, calm)) * (1 - end) * (i == 0 || i == N - 1 ? 0 : 1), fat = 0.30f + 0.36f * high; lay(0, s, 0, 0); lay(3, s + 0.02f, 0, 0); m.hold(1 + 0.6f * clamp(w[2] / RUN));
                    float dx = w[3] - w[0], dz = w[5] - w[2], l = Math.max(1e-3f, len(dx, dz, 0)), x = w[0], z = w[2]; dx /= l; dz /= l;
                    for (int j = 0; j < 4; j++) { float q = j < 2 ? -1 : 1, o = q * (j == 0 || j == 3 ? fat : 0.13f) * (1 + 0.18f * sin(i * 2.7f + j * 1.9f + k)), y = j == 0 || j == 3 ? -0.04f : 0.56f * high * (1 + 0.12f * sin(i * 3.1f + k)) - 0.04f;
                        m.node(x + dz * o, y, z - dx * o, (64.5f + 47f * (j == 0 ? 0 : j == 1 ? 0.36f : j == 2 ? 0.64f : 1)) / 256f, (204.5f + 47f * (i % 2)) / 256f, j == 0 ? 0xFF8EA07C : j == 3 ? 0xFFC4D0B0 : 0xFFF0F0E8); }
                }
                m.net(KIT_TREEA, false, 4); m.hold(-1);
            }
            if (g < 0.98f && t < 16) { lay(0, g, 0, 0); m.hold(1 + 0.6f * clamp(w[2] / RUN)); for (int i = 0; i < (mid ? 2 : 1); i++) { turn(i * 2 + t * 0.2f, 0.3f, 0); put(m, TreeAModels.CLOD, w[0] + 0.3f * sin(i * 2.1f + t * 0.7f), 0.12f + 0.14f * Math.abs(sin(t * 0.9f + i)), w[2] + 0.3f * cos(i * 2.1f + t * 0.7f), 0.8f); } puff(m, false, w[0], 0.12f, w[2], 0.5f, 0.35f, DUST, 0.7f); m.hold(-1); }
            // where its end breaks out, and the furrow it hauls
            m.hold(Z); float a = ENDS[k * 4], o = ENDS[k * 4 + 1] + 0.35f, x1 = sin(a) * (o - ENDS[k * 4 + 1] * (1 - r)), z1 = Z + cos(a) * (o - ENDS[k * 4 + 1] * (1 - r)), q = t - 11.5f - late * 0.4f;
            puff(m, false, x1, 0.2f, z1, mid ? 0.8f : 0.5f, q / 11, DUST, 0.75f); if (q > 0 && end < 1) for (int i = 0; i < (mid ? 3 : 1); i++) { float b = a + i * 2.1f + k; turn(b, 0.35f, 0.2f); put(m, i == 0 ? TreeAModels.SOD : TreeAModels.CLOD, x1 + sin(b) * 0.30f, 0.02f, z1 + cos(b) * 0.30f, (i == 0 ? 0.62f : 0.95f) * smooth(q / 2) * (1 - end)); }
            if (mid && t > 18.5f && end < 1) {
                float x0 = sin(a) * o, z0 = Z + cos(a) * o, on = clamp((t - 18.5f) / 2) * (1 - end), px = cos(a), pz = -sin(a);
                for (int i = 0; i <= 4; i++) { float s = i / 4f, h = 0.46f * (1 + 0.2f * sin(i * 2.7f + k)) * clamp(i * 0.7f + 0.2f); for (int j = -1; j <= 1; j++) m.node(mix(x0, x1, s) + px * h * j, 0.03f, mix(z0, z1, s) + pz * h * j, 0.5f + 0.44f * j, 0.5f, alpha(EARTH, j == 0 ? 0.75f * on : 0)); } m.net(SOFT, false, 3);
                burst(m, TreeAModels.CLOD, 1, 161 + k, x1, 0, z1, 0.3f, 0.05f, 0.16f, 0.6f, frac((t - 18) / 6f) * 6 * (t < 26 ? 1 : 0), 6);
            }
            m.hold(-1);
        }
        m.hold(Z);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8, q = t - 27; puff(m, false, sin(a) * (0.7f + 0.8f * ease(q / 9)), 0.35f, Z + cos(a) * (0.7f + 0.8f * ease(q / 9)), 0.95f, q / 14f, DUST, 0.85f); }
        burst(m, TreeAModels.SOD, 4, 171, 0, 0, Z, 0.8f, 0.07f, 0.22f, 0.8f, t - 27.5f, 14); m.hold(-1);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f, s = back((t - 0.5f) / 3f) * (1 - end); turn(a, 0.35f, 0); put(m, TreeAModels.SOD, sin(a) * 0.95f, -0.08f, 0.35f + cos(a) * 0.75f, 0.75f * s); }
    }
    // ------------------------------------------------------------------ 10. Canopy Rest: two boughs bend over the group and grow a roof of leaves with a swing and a nest; the sun falls through in flecks and leaves sink onto the shoulders
    private static final float[] CL = {0, 0.4f, 5.25f, 1.45f,  2.0f, 1.6f, 4.85f, 1.2f,  -2.0f, 1.8f, 4.95f, 1.25f,  0.2f, 3.1f, 4.75f, 1.2f,  -3.5f, 0.1f, 4.45f, 1.15f,  3.5f, 0.0f, 4.5f, 1.15f,  1.9f, -1.8f, 4.75f, 1.25f,  -1.9f, -1.6f, 4.7f, 1.2f,  0.1f, -2.9f, 4.5f, 1.05f,  3.3f, 3.0f, 4.15f, 1.0f,  -3.4f, 3.0f, 4.2f, 1.05f,  0, 1.2f, 5.85f, 1.05f};
    private static void canopy(MagicMesh m, float t) {
        if (t >= 66) return;
        float end = smooth((t - 53) / 12f), hot = 0.6f * smooth((t - 50) / 9f), sway = 0.05f * sin(t * 0.13f);
        for (int k = 0; k < 2; k++) {
            float s = k == 0 ? 1 : -1; way = 0;
            for (int i = 0; i < 16; i++) { float u = i / 15f, a = 1 - u, b0 = a * a * a, b1 = 3 * a * a * u, b2 = 3 * a * u * u, b3 = u * u * u; go(s * (b0 * 3.9f + b1 * 5.2f + b2 * 1.4f - b3 * 2.6f) + sway * u * 3, b0 * -0.6f + b1 * 3.4f + b2 * 6.2f + b3 * 4.3f, b0 * -2.0f + b1 * -1.9f + b2 * (0.6f - 1.0f * s) + b3 * (1.6f - 1.4f * s)); }
            bend(m, TreeAModels.BOUGH, ease((t - 0.5f - k) / 14f) * (1 - 0.98f * end), 1.15f, 0.5f, k, 0, 0, WHITE, 1);
            for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.6f, g = back((t - 0.5f - k) / 4f) * (1 - end); turn(a, 0.4f, 0); put(m, TreeAModels.SOD, s * 3.9f + 0.55f * sin(a), -0.06f, -2.0f + 0.55f * cos(a), 0.95f * g); puff(m, false, s * 3.9f + 0.7f * sin(a), 0.1f, -2.0f + 0.7f * cos(a), 0.7f, (t - 1 - k - 0.4f * i) / 13f, DUST, 0.7f); }
        }
        for (int i = 0; i < 12; i++) {
            float g = t - 6.5f - 0.65f * i, s = back(g / 5.5f) * (1 - smooth((t - 53 - 0.4f * i) / 7f)); if (g <= 0 || s <= 0) continue;
            turn(i * 1.1f + sway, 0.10f * cos(i), 0.08f * sin(t * 0.11f + i)); put(m, TreeAModels.CLUMP, CL[i * 4] + sway * 2, CL[i * 4 + 2] - 0.35f * (1 - clamp(g / 5.5f)) + 0.04f * sin(t * 0.15f + i), CL[i * 4 + 1], CL[i * 4 + 3] * 1.06f * s, -99, 99, hot, 0xFFE4F59A, 0);
        }
        float ripe = back((t - 13) / 5f) * (1 - smooth((t - 52) / 6f)), swing = 0.34f * sin((t - 13) * 0.17f);
        if (t > 13 && ripe > 0) { ux = 0; uy = cos(swing); uz = sin(swing); sx = cos(0.25f); sy = sin(0.25f) * uz; sz = -sin(0.25f) * uy; float l = len(sx, sy, sz); sx /= l; sy /= l; sz /= l; fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux; put(m, TreeAModels.SWING, -2.35f - ux * 3.2f, 4.15f - 3.2f * uy * ripe, 1.7f - uz * 3.2f, 1.6f * ripe); }
        if (t > 14 && ripe > 0) { turn(0.4f, 0, 0.08f); put(m, TreeAModels.NEST, 3.25f, 3.66f, -1.25f, 1.5f * ripe); }
        // the sun through the leaves: slanting shafts, and flecks that wander over the ground
        float sun = smooth((t - 16) / 7f) * (1 - smooth((t - 50) / 9f));
        if (sun > 0) {
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.7f, r = 1.5f + 1.2f * (i % 2); m.streak(SOFT, true, sin(a) * r, -0.3f, 0.7f + cos(a) * r, 0.9f, 4.7f, -0.6f, 0.55f + 0.15f * (i % 3), alpha(0xFFFFE27A, sun * (0.36f + 0.12f * sin(t * 0.13f + i * 2))), alpha(0xFFFFF0B0, sun * 0.30f)); }
            for (int i = 0, n = m.some(18, 9); i < n; i++) { float a = i * 2.39996f, r = 0.6f + 4.2f * (float) Math.sqrt((i + 0.5f) / n), on = sun * (0.55f + 0.3f * sin(t * 0.16f + i * 1.7f)); m.sign(SOFT, true, sin(a) * r + 0.22f * sin(t * 0.09f + i), 0.05f, 0.4f + cos(a) * r + 0.18f * cos(t * 0.08f + i), 0, 1, 0, 0.30f + 0.38f * rnd(i, 4), i, alpha(i % 3 == 0 ? 0xFFFFF2B8 : 0xFFE8F080, on)); }
            m.sign(SOFT, false, 0, 0.03f, 0.4f, 0, 1, 0, 6.2f, 0, alpha(SHADE, 0.55f * sun));          // the shade of the roof
        }
        // a leaf comes down for each of them and lies down on the shoulder as green light
        int n = m.places < 0 ? 4 : Math.min(8, m.places + 1);
        for (int k = 0; k < n; k++) {
            boolean own = k == 0; int p = k - 1; float ex = own ? 0 : m.places < 0 ? KIN[k * 2] * 0.85f : m.place[p * 3], ey = own || m.places < 0 ? 0 : m.place[p * 3 + 1], ez = own ? 0 : m.places < 0 ? KIN[k * 2 + 1] * 0.75f : m.place[p * 3 + 2];
            for (int i = 0; i < 2; i++) {
                float s = clamp((t - 16 - 1.2f * k - 3 * i) / 13f), side = i == 0 ? 0.42f : -0.42f, rest = t - 29 - 1.2f * k - 3 * i; if (s <= 0 || rest > 18) continue;
                float x = ex + side + 0.55f * sin(s * 8 + k) * (1 - s), y = mix(4.3f, ey + 1.58f, s), z = ez + 0.45f * cos(s * 7 + k) * (1 - s), on = clamp((18 - rest) / 7f); turn(k + 2 * sin(s * 7), 1.35f - 0.5f * cos(s * 9) * (1 - s), 0.3f); put(m, TreeAModels.LEAF, x, y, z - 0.2f, 0.85f * on, -99, 99, 0.75f * smooth(rest / 5f), 0xFFC8FF70, 0);
                if (rest > 0) { m.sprite(SOFT, true, x, y, z, 0.55f, 0, alpha(GREEN, 0.75f * on * clamp(rest / 4))); for (int j = 0; j <= 5; j++) { float f = j / 5f, g = f * 3.6f + i * PI + t * 0.05f; m.point(ex + sin(g) * 0.52f, ey + 1.5f - 1.35f * f * smooth(rest / 8f), ez + cos(g) * 0.42f, 0.10f, alpha(GREEN, 0.8f * on * clamp(rest / 4) * (1 - 0.6f * f))); } m.ribbon(RIBBON, true, 1, t * 0.05f); }
            }
        }
        if (t > 15) for (int i = 0, all = m.some(8, 4); i < all; i++) { float s = frac((t - 15) * 0.017f + rnd(i, 81)), a = i * 2.4f, r = 1.0f + 3.0f * rnd(i, 82), on = clamp(s * 6) * clamp((1 - s) * 8) * (1 - end); turn(i + t * 0.05f, 1.2f + 0.8f * sin(t * 0.14f + i), t * 0.06f); put(m, TreeAModels.LEAF, sin(a) * r + 0.4f * sin(t * 0.1f + i), 4.2f * (1 - s), 0.4f + cos(a) * r, 0.62f * on); }
    }
}
