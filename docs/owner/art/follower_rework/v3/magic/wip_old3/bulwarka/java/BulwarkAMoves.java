package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The Last Bulwark's first nine newer attacks: fortress stone, black iron, oak and red banners ({@link BulwarkAModels}, from Blender) that are set up, thrown and let down again; dust, warm light and his signs flow round them.
 * The poses are in docs/owner/art/follower_rework/last_bulwark/effects/bulwark_*.py; the moments here follow them. Render thread only, nothing is allocated while drawing.
 */
final class BulwarkAMoves {
    private BulwarkAMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("bulwark_gate_slam", "bulwark_bannerfall", "bulwark_sigil_wall", "bulwark_rubble_quake", "bulwark_bash", "bulwark_bannerstorm", "bulwark_siege_breaker", "bulwark_rampart", "bulwark_retaliation_pulse");
    private static final int WHITE = 0xFFFFFFFF, GOLD = 0xFFFFC23E, AMBER = 0xFFE08A1C, PALE = 0xFFFFE9A8, DEEP = 0xFF7A3E08, DUST = 0xFF978B7A, STONE = 0xFF7C756B, SOIL = 0xFF5E4630, SMUDGE = 0xFF4A443E;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);
        switch (move) {
            case "bulwark_gate_slam" -> gate(m, t);
            case "bulwark_bannerfall" -> banner(m, t);
            case "bulwark_sigil_wall" -> wall(m, t);
            case "bulwark_rubble_quake" -> quake(m, t);
            case "bulwark_bash" -> ram(m, t);
            case "bulwark_bannerstorm" -> storm(m, t);
            case "bulwark_siege_breaker" -> siege(m, t);
            case "bulwark_rampart" -> rampart(m, t);
            case "bulwark_retaliation_pulse" -> retaliate(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small parts all of them use
    /** The way a thing is turned: side, up and front, set by {@link #turn} or {@link #along}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** Yaw to his left (+x), pitch = the nose goes up, roll round the way it looks. */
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
    /** A solid thing as it is turned now. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, 0, WHITE); }
    /** {@code hot} 0..1 = how far it has turned to {@code light}. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float hot, int light) {
        if (scale > 0.01f) Props.thing(m, KIT_BULWARKA, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, -99, 99, 1f, hot, light, 0);
    }
    /** Overshoots a little, then settles. */
    private static float back(float x) { x = clamp(x) - 1; return 1 + 2.4f * x * x * x + 1.4f * x * x; }
    private static float square(float x) { x = clamp(x); return x * x; }
    /** A shake that dies away after a blow {@code q} ticks ago. */
    private static float shake(float q) { return q <= 0 ? 0 : sin(q * 2.3f) * (float) Math.exp(-q * 0.33f); }
    /** 0..1: you look out of the eyes of the one who casts it. */
    private static float own(MagicMesh m) { return 1 - smooth((len(m.eye(0), m.eye(1) - 1.6f, m.eye(2)) - 0.9f) / 0.9f); }
    /** A heap of dust that swells, drifts and thins out. */
    private static void puff(MagicMesh m, float x, float y, float z, float r, float life, int argb, float strength) {
        if (life <= 0 || life >= 1) return;
        m.sprite(SMOKE, false, x, y + 0.55f * r * life, z, r * (0.45f + 0.75f * ease(life)), life * 1.1f + x * 3 + z, alpha(argb, clamp(strength * 1.12f * clamp(life * 9) * Math.min(1, 1.7f * (1 - life)))));
    }
    /** Dust pressed outward along the ground all round a place, {@code q} ticks ago. */
    private static void roll(MagicMesh m, int n, float x, float z, float from, float to, float r, float q, float last, int salt, float strength) {
        if (q <= 0 || q >= last * 1.35f) return;
        for (int i = 0, all = m.some(n, Math.min(n, 5)); i < all; i++) {
            float a = TAU * (i + 0.6f * rnd(i, salt)) / all, life = q / (last * (0.75f + 0.6f * rnd(i, salt + 1))), d = mix(from, to * (0.8f + 0.3f * rnd(i, salt + 2)), ease(life));
            puff(m, x + sin(a) * d, 0.10f + 0.25f * r, z + cos(a) * d, r * (0.7f + 0.6f * rnd(i, salt + 3)), life, i % 3 == 0 ? STONE : DUST, strength);
        }
    }
    private static float hx, hy, hz;
    /** Clods or stones thrown up all round a place: {@code n} of them, {@code q} ticks ago. */
    private static void burst(MagicMesh m, Props.Model d, int n, int salt, float x, float y, float z, float r, float out, float up, float scale, float q, float life) {
        if (q <= 0 || q >= life) return;
        for (int i = 0, all = m.some(n, Math.min(n, 3)); i < all; i++) {
            float a = TAU * (i + 0.7f * rnd(i, salt)) / all, v = out * (0.55f + 0.7f * rnd(i, salt + 1)), rise = up * (0.65f + 0.6f * rnd(i, salt + 2)), h = y + rise * q - 0.034f * q * q;
            if (h < -0.15f) continue;
            turn(a, q * (0.12f + 0.16f * rnd(i, salt + 3)), q * 0.1f + i); put(m, d, x + sin(a) * (r + v * q), h, z + cos(a) * (r + v * q), scale * (0.6f + 0.7f * rnd(i, salt + 4)) * clamp((life - q) / 5));
        }
    }
    /** A crack in the ground from {@code r0} outward: a dark gap with a gold vein in it; {@code grown} 0..1 of its length is open, {@code shut} 0..1 closes it. */
    private static void crack(MagicMesh m, float x, float z, float a, float r0, float length, float wide, int salt, float grown, float shut, float glow) {
        if (grown <= 0.02f || shut >= 1) return;
        int n = 6; wide *= 1 - shut;
        for (int lay = 0; lay < 2; lay++) {
            float y = lay == 0 ? 0.03f : 0.06f, w = lay == 0 ? wide : wide * 0.42f * glow;
            if (w < 0.01f) continue;
            float u = lay == 0 ? 0.965f : 0.68f, v = lay == 0 ? 0.70f : 0.42f; int col = lay == 0 ? 0xFF6A5A50 : blend(AMBER, 0xFFFFF0C0, 0.75f * glow);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, d = r0 + length * f * grown, g = a + 0.55f * (rnd(i, salt) - 0.5f) * Math.min(1, 1.6f / Math.max(0.6f, d)) * (i == 0 ? 0 : 1), h = w * (1 - f * 0.92f) * (0.7f + 0.6f * rnd(i, salt + 1)), cx = x + sin(g) * d, cz = z + cos(g) * d;
                m.node(cx + cos(a) * h, y, cz - sin(a) * h, u, v + 0.02f * f, col); m.node(cx - cos(a) * h, y, cz + sin(a) * h, u + 0.02f, v + 0.02f * f, col);
            }
            m.net(KIT_BULWARKA, false, 2);
        }
    }
    /** A pool of warm light on the ground. */
    private static void pool(MagicMesh m, float x, float z, float r, int argb, float on) { if (on > 0.02f) m.sign(SOFT, true, x, 0.05f, z, 0, 1, 0, r, 0, alpha(argb, on)); }

    // ------------------------------------------------------------------ cloth: a flat model whose knots are bent by the wind before they are drawn
    private static final float[] c = new float[12], w = new float[12];
    /** The model's x runs along the side axis, its y along the up axis, and the wind lifts it along the front axis. {@code free} 0..1: how loose the ends are; {@code open} 0..1 = how much of its height hangs down; {@code tail}: the loose end is out at +x (a flag), else at the foot. */
    private static void cloth(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float open, float free, float t, float phase, boolean tail, float shade) {
        for (int i = 0; i < d.faces; i++) {
            for (int k = 0; k < 4; k++) {
                float a = d.at[i * 12 + k * 3], b = d.at[i * 12 + k * 3 + 1], loose = tail ? a / 2.9f : -b / 3.6f, wave, slope;
                if (tail) { float g = a * 2.5f - t * 1.25f + b * 0.7f + phase; wave = 0.30f * free * loose * sin(g) + 0.12f * free * loose * sin(g * 2.1f + 1); slope = cos(g) * free; b -= 0.16f * loose * a * (1 - 0.6f * free); a *= 1 - 0.07f * free * loose; }
                else { float g = -b * 1.7f - t * 0.33f + a * 0.5f + phase; wave = 0.26f * free * loose * sin(g) + 0.07f * sin(a * 5.2f + 0.8f) * (0.4f + loose); slope = cos(g) * free * 0.8f + 0.6f * cos(a * 5.2f + 0.8f); if (open < 1) { wave += 0.16f * (1 - open) * sin(b * 9); b *= open; } }
                float px = a * scale, py = b * scale, pz = wave * scale; int o = k * 3;
                w[o] = x + sx * px + ux * py + fx * pz; w[o + 1] = y + sy * px + uy * py + fy * pz; w[o + 2] = z + sz * px + uz * py + fz * pz; c[k] = shade * (0.96f + 0.20f * slope);
            }
            for (int j = 0; j < 4; j++) { int k = j == 2 ? 3 : j == 3 ? 2 : j, g = Math.min(255, (int) (236 * c[k])); m.node(w[k * 3], w[k * 3 + 1], w[k * 3 + 2], d.uv[i * 8 + k * 2], d.uv[i * 8 + k * 2 + 1], 0xFA000000 | g << 16 | g << 8 | g); }
            m.net(KIT_BULWARKA, false, 2);
        }
    }

    // ------------------------------------------------------------------ 1. Gate Slam: a castle gate in its torn piece of wall comes out of the ground round him, both leaves swung back; they are thrown shut and the whole gate forward onto the foes, dust shoots out of the gap, two bars fall into their hooks
    private static void gate(MagicMesh m, float t) {
        if (t >= 40) return;
        float up = back((t - 0.3f) / 5.5f), hit = square((t - 8.6f) / 3.4f), q = t - 12, down = square((t - 27) / 12f), z = mix(1.25f, 3.15f, hit) + 0.10f * shake(q), y = -4.6f * (1 - up) - 4.9f * down - 2.7f * own(m) * smooth((t - 17) / 6f), side = 2.24f;
        float wide = (1.35f + 0.42f * smooth((t - 4.5f) / 4f) + 0.03f * sin(t * 2.2f) * clamp((t - 4) / 2f)) * (1 - hit) + 0.05f * Math.abs(shake(q)), tilt = -0.03f * shake(q);
        if (y > -4.6f) for (int s = -1; s <= 1; s += 2) {
            turn(s < 0 ? 0 : PI, s < 0 ? tilt : -tilt, 0); put(m, BulwarkAModels.JAMB, s * side, y, z, 1);
            turn(s < 0 ? wide : PI - wide, s < 0 ? tilt : -tilt, 0); put(m, BulwarkAModels.GATELEAF, s * side, y, z, 1);
            // a knocker on either face; the blow makes it jump
            float nx = s * side + sx * 1.72f, nz = z + sz * 1.72f, jump = 0.9f * Math.abs(shake(q * 0.8f)) + 0.35f * hit * (1 - clamp(q));
            for (int f = -1; f <= 1; f += 2) {
                float ox = nx + fx * 0.20f * f, oz = nz + fz * 0.20f * f, a = sx, b = sz, e = fx, g = fz;
                if (f < 0) { sx = -a; sz = -b; fx = -e; fz = -g; }
                ring(m, ox, y + 2.18f, oz, jump); sx = a; sz = b; fx = e; fz = g;
            }
        }
        // the bars: from above into the hooks, one on each face
        for (int f = 0; f < 2; f++) {
            float d = square((t - 13f - 2.2f * f) / 3.6f), land = t - 16.6f - 2.2f * f;
            if (t < 13 + 2.2f * f) continue;
            turn(0, 0, 0.16f * (1 - d) * (f == 0 ? 1 : -1) + 0.03f * shake(land)); put(m, BulwarkAModels.GATEBAR, 0, y + mix(5.2f, 1.20f, d) + 0.05f * Math.abs(shake(land)), z + (f == 0 ? 0.27f : -0.27f), 1);
            for (int s = -1; s <= 1; s += 2) puff(m, s * 1.4f, 1.2f + y, z + (f == 0 ? 0.5f : -0.5f), 0.45f, land / 8f, DUST, 0.7f);
        }
        // earth where the wall breaks out and ploughs on
        burst(m, BulwarkAModels.CLOD, 9, 3, 0, 0, 1.25f, 2.3f, 0.07f, 0.28f, 1.3f, t - 1, 15); roll(m, 9, 0, 1.25f, 2.2f, 3.0f, 0.75f, t - 1, 14, 5, 0.75f);
        if (hit > 0 && t < 38) for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 4; i++) { turn(s * (0.3f + 0.2f * i), -0.35f, s * 0.3f); float g = back((t - 9.5f - i * 0.6f) / 3f) * (1 - smooth((t - 30) / 6f)); put(m, i % 2 == 0 ? BulwarkAModels.TURF : BulwarkAModels.CLOD, s * (1.75f + 0.45f * i), 0.16f * g, z + 0.55f - 0.12f * i, (i % 2 == 0 ? 0.85f : 1.7f) * g); }
        // the slam: air and dust pressed out of the closing gap and from under the leaves
        if (q > -1.5f && q < 16) {
            for (int i = 0, n = m.some(16, 7); i < n; i++) { float g = (i + 0.5f) / n, h = 0.3f + 3.1f * g, v = 0.55f + 0.5f * rnd(i, 7), l = q / (10f + 5 * rnd(i, 8)); puff(m, (rnd(i, 9) - 0.5f) * (0.5f + 0.32f * Math.max(0, q)), h, z + 0.4f + 2.9f * v * ease(l), 0.62f + 0.3f * rnd(i, 3), l, i % 3 == 0 ? STONE : DUST, 0.95f); }
            for (int i = 0, n = m.some(10, 5); i < n; i++) { float g = (i + 0.5f) / n * 2 - 1, l = q / (11f + 4 * rnd(i, 18)); puff(m, g * 2.7f, 0.25f, z + 0.4f + 2.0f * ease(l), 0.72f, l, DUST, 0.9f); }
            float f = clamp(1 - Math.max(0, q) / 5f) * clamp(q + 1.5f);
            for (int i = 0; i < 7 && f > 0; i++) {                              // the light of his chest shines through the gap and is cut off
                float h = 0.55f + 0.48f * i, l = (0.9f + 0.7f * rnd(i, 4)) * (1 + 0.35f * Math.max(0, q));
                m.streak(SOFT, false, 0, h, z + 0.25f, (rnd(i, 5) - 0.5f) * 0.9f, (rnd(i, 6) - 0.5f) * 0.5f, l * 1.1f, 0.24f * f, alpha(AMBER, 0.7f * f), alpha(DEEP, 0)); m.streak(SOFT, true, 0, h, z + 0.25f, (rnd(i, 5) - 0.5f) * 0.9f, (rnd(i, 6) - 0.5f) * 0.5f, l, 0.12f * f + 0.02f, alpha(PALE, f), alpha(GOLD, 0));
            }
            if (f > 0) m.light(0, 1.9f, z + 0.35f, 1.5f, GOLD, 0.55f * f);
        }
        roll(m, 10, 0, 3.15f, 2.4f, 3.3f, 0.7f, t - 28.5f, 13, 25, 0.7f);
    }
    /** The ring knocker as it is turned now; {@code jump} = how far the ring has swung out. */
    private static void ring(MagicMesh m, float x, float y, float z, float jump) {
        float co = cos(jump), si = sin(jump), a = ux, b = uy, d = uz, e = fx, f = fy, g = fz;
        Props.thing(m, KIT_BULWARKA, BulwarkAModels.KNOCKER, x, y, z, ux, uy, uz, sx, sy, sz, 1.15f, 0.045f, 99, 1, 0, WHITE, 0);
        ux = a * co - e * si; uy = b * co - f * si; uz = d * co - g * si; fx = e * co + a * si; fy = f * co + b * si; fz = g * co + d * si;
        Props.thing(m, KIT_BULWARKA, BulwarkAModels.KNOCKER, x + e * 0.12f, y + f * 0.12f, z + g * 0.12f, ux, uy, uz, sx, sy, sz, 1.15f, -9, 0.045f, 1, 0, WHITE, 0);
        ux = a; uy = b; uz = d; fx = e; fy = f; fz = g;
    }

    // ------------------------------------------------------------------ 2. Bannerfall: the war standard falls out of the sky beside him and drives into the stones, its heavy cloth drops open, and iron of light lies down on the shoulders of everyone who stands with him
    private static final float BX = 1.03f, BZ = 0.30f;
    private static final float[] MATES = {3, 0, 2, -3, 0, 2.5f};
    private static void banner(MagicMesh m, float t) {
        if (t >= 58) return;
        float fall = (float) Math.pow(clamp((t - 3f) / 13f), 1.3), q = t - 16, shut = smooth((t - 47) / 5f), down = square((t - 50.5f) / 7f), y = 13f * (1 - fall) - 7.6f * down, open = 0.10f + 0.90f * back((t - 14.8f) / 5f) * (1 - shut), wob = 0.05f * shake(q * 0.8f);
        // the spot waits for it: a shadow that gathers and warm light from above
        float wait = smooth(t / 5f) * (1 - smooth(q / 5f));
        m.sign(SOFT, false, BX, 0.04f, BZ, 0, 1, 0, 0.7f + 0.9f * fall, 0, alpha(0xFF14100C, 0.75f * wait)); pool(m, BX, BZ, 2.6f, GOLD, 0.45f * wait);
        for (int i = 0; i < 4 && wait > 0.02f; i++) {
            float a = i * TAU / 4 + 0.3f, r = 0.22f; for (int k = 0; k <= 5; k++) { float g = k / 5f; m.point(BX + sin(a) * r * (1 - 0.3f * g), 0.05f + 11f * g, BZ + cos(a) * r * (1 - 0.3f * g), 0.55f + 0.35f * g, alpha(i % 2 == 0 ? AMBER : GOLD, 0.42f * wait * (1 - g) * clamp(g * 6 + 0.3f))); } m.ribbon(i % 2 == 0 ? SOFT : RIBBON, true, i % 2 == 0 ? 0.01f : 0.8f, i % 2 == 0 ? 0.49f : t * 0.06f + i * 0.37f);
        }
        if (t > 3 && y > -7.5f) {
            turn(0, wob, wob * 0.7f); put(m, BulwarkAModels.STANDARD, BX, y, BZ, 1);
            float tx = BX + ux * 5.66f + fx * 0.24f, ty = y + uy * 5.66f, tz = BZ + uz * 5.66f + fz * 0.24f; cloth(m, BulwarkAModels.GATECLOTH, tx, ty, tz, 0.92f, open, clamp(q / 6f), t, 0, false, 1);
            if (fall < 1) for (int i = 0; i < 6; i++) {                               // what it drags down out of the sky
                float a = i * TAU / 6, r = i % 2 == 0 ? 0.35f : 1.2f, l = (2.5f + 3.5f * rnd(i, 2)) * clamp((t - 4) / 5f); m.streak(SOFT, i % 2 == 0, BX + sin(a) * r, y + 5.8f - (i % 3), BZ + cos(a) * r * 0.5f, 0, l, 0, 0.26f, alpha(i % 2 == 0 ? GOLD : 0xFF9A1C22, 0.9f), alpha(AMBER, 0));
            }
        }
        // the stones it is driven through
        if (q > 0) for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.35f, g = back(q / 3.2f + 0.1f) * (1 - smooth((t - 49 - i * 0.5f) / 6f)), r = 0.62f + 0.10f * (i % 2); if (g < 0.02f) continue;
            turn(a, -0.42f * g - 0.12f * (i % 3), 0.2f * (i % 2 == 0 ? 1 : -1)); put(m, i % 3 == 0 ? BulwarkAModels.PAVE1 : i % 3 == 1 ? BulwarkAModels.PAVE2 : BulwarkAModels.PAVE0, BX + sin(a) * r, -0.32f + 0.30f * g, BZ + cos(a) * r, 0.72f);
        }
        for (int i = 0; i < 5; i++) crack(m, BX, BZ, i * TAU / 5 + 0.7f, 0.9f, 1.5f + 0.9f * rnd(i, 6), 0.13f, 30 + i, ease(q / 4f), smooth((t - 44) / 10f), 1 - 0.6f * smooth((q - 4) / 14f));
        burst(m, BulwarkAModels.CLOD, 10, 3, BX, 0, BZ, 0.5f, 0.10f, 0.34f, 1.2f, q, 17); burst(m, BulwarkAModels.ROCK1, 5, 9, BX, 0, BZ, 0.5f, 0.09f, 0.30f, 0.45f, q, 18); roll(m, 13, BX, BZ, 0.6f, 3.0f, 0.95f, q, 14, 11, 0.95f);
        // it flows from the cloth to every shoulder and hardens there
        float on = smooth((t - 25) / 3.5f) * (1 - smooth((t - 49) / 6f)); int n = m.places < 0 ? 2 : Math.min(m.places, 6);
        for (int i = -1; i < n; i++) {
            float x = i < 0 ? 0 : m.places < 0 ? MATES[i * 3] : m.place[i * 3], h = i < 0 ? 0 : m.places < 0 ? MATES[i * 3 + 1] : m.place[i * 3 + 1], z = i < 0 ? 0 : m.places < 0 ? MATES[i * 3 + 2] : m.place[i * 3 + 2], go = clamp((t - 18.5f - 0.5f * (i + 1)) / 7f), set = back((t - 23.5f - 0.5f * (i + 1)) / 5f), left = span(t, 18.5f, 21, 25, 30);
            if (left > 0.02f) for (int s = -1; s <= 1; s += 2) {
                for (int k = 0; k <= 10; k++) { float g = k / 10f * go, e = 1 - g; m.point(e * e * (BX + s * 0.7f) + 2 * e * g * mix(BX, x, 0.5f) + g * g * (x + s * 0.34f), e * e * 4.4f + 2 * e * g * (4.6f + h) + g * g * (h + 1.55f), e * e * (BZ + 0.15f) + 2 * e * g * (mix(BZ, z, 0.5f) + 0.6f) + g * g * z, 0.10f + 0.20f * sin(PI * k / 10f), alpha(s > 0 ? GOLD : AMBER, left * clamp(k * 0.35f + 0.1f))); }
                m.ribbon(SOFT, true, 0.01f, 0.49f);
            }
            if (set <= 0.02f || on <= 0.02f) continue;
            float beat = 0.5f + 0.5f * sin(t * 0.35f - i);
            for (int s = -1; s <= 1; s += 2) {
                turn(s > 0 ? 0 : PI, 0, 0); float ky = h + 1.36f + 1.1f * (1 - set) + 0.7f * smooth((t - 49) / 6f); float k = 0.95f * (0.7f + 0.3f * set) * clamp(on * 1.6f);
                put(m, BulwarkAModels.PAULDRON, x + s * 0.30f, ky + 0.06f, z, 1.12f * k, 0.38f + 0.12f * beat, 0xFFFFCB55);
                m.halo(x + s * 0.55f, ky + 0.1f, z, 0.5f, 0.85f, alpha(GOLD, 0.42f * on));
            }
            pool(m, x, z, 1.25f, GOLD, 0.34f * on);
        }
        roll(m, 8, BX, BZ, 0.5f, 1.8f, 0.6f, t - 51.5f, 6, 41, 0.7f);
    }

    // ------------------------------------------------------------------ 3. Sigil Wall: six iron panels slide out of the ground before him, close up and are bolted to each other; one after the other their signs begin to burn, and the light of them pushes everything away
    private static void wall(MagicMesh m, float t) {
        if (t >= 54) return;
        final float R = 3.05f, STEP = 0.455f;
        float shut = back((t - 8.2f) / 3.3f), sink = 0.85f * smooth((t - 20) / 6f), own = own(m), q = t - 12;
        for (int k = 0; k < 6; k++) {
            float a = (k - 2.5f) * STEP * mix(1.13f, 1, shut), r = mix(3.65f, R, shut) + 0.10f * shake(q) * (1 - 0.2f * Math.abs(k - 2.5f)), up = back((t - 0.4f - 0.95f * Math.abs(k - 2.5f)) / 5.2f), out = square((t - 43 - 0.8f * (5 - k)) / 6.5f), y = -3.1f * (1 - up) - sink - 0.75f * own - 2.4f * out, x = sin(a) * r, z = cos(a) * r;
            if (y > -3.05f) {
                turn(a, 0, 0); put(m, BulwarkAModels.PANEL, x, y, z, 1.04f);
                sign(m, k, x, y, z, a, t, q, out);
            }
            float e = t - 0.6f - 0.95f * Math.abs(k - 2.5f);                       // sods and dust at its foot
            for (int s = -1; s <= 1; s += 2) puff(m, x + cos(a) * 0.4f * s, 0.15f, z - sin(a) * 0.4f * s + 0.1f, 0.70f, e / 12f, DUST, 0.85f);
            if (e > 0 && t < 52) { float g = back(e / 4f) * (1 - smooth((t - 45) / 6f)); turn(a + 0.5f, -0.40f, 0.1f * k); put(m, BulwarkAModels.TURF, x + sin(a) * 0.36f + cos(a) * 0.35f, 0.14f, z + cos(a) * 0.36f - sin(a) * 0.35f, 1.0f * g); turn(a + 2.5f, 0.35f, 0.4f); put(m, BulwarkAModels.CLOD, x + sin(a) * 0.45f - cos(a) * 0.3f, 0.05f, z + cos(a) * 0.45f + sin(a) * 0.3f, 1.5f * g); }
            if (k < 5) {                                                         // the bolt across the joint
                float b = a + STEP * 0.5f, g = square((t - 10.4f - 0.35f * k) / 1.6f), bx = sin(b) * (r + 0.02f), bz = cos(b) * (r + 0.02f); if (t < 9.5f || y < -2.9f) continue;
                turn(b, 0, 0); for (int h = 0; h < 2; h++) { float by = y + (h == 0 ? 0.58f : 2.24f), off = -1.0f * (1 - g); put(m, BulwarkAModels.WALLBOLT, bx + sx * off + fx * 0.19f, by, bz + sz * off + fz * 0.19f, 1.0f * clamp((t - 9.5f) * 1.5f)); }
                float f = clamp(1 - Math.abs(t - 12.2f - 0.35f * k) / 2.2f); if (f > 0) m.sprite(SPARK, true, bx + fx * 0.4f, y + 2.24f, bz + fz * 0.4f, 0.45f * f, t + k, alpha(PALE, f));
            }
        }
        // the shove
        if (q > 0 && q < 13) for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = ((i + 0.5f) / n - 0.5f) * 2.9f, l = q / (9f + 4 * rnd(i, 3)), r = 3.4f + 2.0f * ease(l); puff(m, sin(a) * r, 0.3f, cos(a) * r, 0.85f, l, i % 2 == 0 ? DUST : STONE, 0.85f); }
        for (int i = 0; i < 6; i++) { float a = (i - 2.5f) * STEP; puff(m, sin(a) * R, 0.2f, cos(a) * R, 0.65f, (t - 44 - 0.8f * (5 - i)) / 9f, DUST, 0.75f); }
    }
    /** The sign of panel {@code k}: engraved, then burning; at the shove a copy of it runs outward and burns away. */
    private static void sign(MagicMesh m, int k, float x, float y, float z, float a, float t, float q, float out) {
        float on = smooth((t - 6.6f - 0.95f * k) / 2f) * (1 - smooth((t - 41 - 0.8f * (5 - k)) / 5f)), flash = clamp(1 - Math.abs(t - 8.4f - 0.95f * k) / 2.2f) + clamp(1 - Math.abs(q) / 3.5f), cy = y + 1.4625f * 1.04f, beat = 0.86f + 0.14f * sin(t * 0.4f - k * 0.9f);
        panel(m, k, x + sin(a) * 0.235f, cy, z + cos(a) * 0.235f, a, 0.47f, false, 0xFF5E3C10, 0.9f * (1 - out));
        if (on > 0.02f) { panel(m, k, x + sin(a) * 0.25f, cy, z + cos(a) * 0.25f, a, 0.48f, false, GOLD, on * beat); panel(m, k, x + sin(a) * 0.27f, cy, z + cos(a) * 0.27f, a, 0.49f, true, blend(GOLD, 0xFFFFF2C8, 0.5f * clamp(flash)), on * (0.55f + 0.45f * clamp(flash))); m.halo(x + sin(a) * 0.4f, cy, z + cos(a) * 0.4f, 0.05f, 0.95f + 0.3f * clamp(flash), alpha(AMBER, (0.30f + 0.35f * clamp(flash)) * on)); }
        if (q > 0 && q < 8.5f) { float l = q / 8.5f, r = 0.4f + 2.2f * ease(l), h = 0.55f + 0.55f * ease(l); panel(m, k, x + sin(a) * r, cy + 0.1f * l, z + cos(a) * r, a, h, false, AMBER, (1 - l) * 0.95f); panel(m, k, x + sin(a) * (r + 0.02f), cy + 0.1f * l, z + cos(a) * (r + 0.02f), a, h, true, GOLD, 1 - l); }
    }
    private static void panel(MagicMesh m, int k, float x, float y, float z, float a, float half, boolean light, int argb, float on) {
        if (on < 0.02f) return;
        int col = alpha(argb, clamp(on)); float u = (k % 3 * 85 + 0.5f) / 256f, v = (k / 3 * 85 + 0.5f) / 256f, e = 84f / 256f, cx = cos(a) * half, cz = -sin(a) * half;
        // seen from outside his left (+x) is on the right
        m.node(x - cx, y + half, z - cz, u, v, col); m.node(x + cx, y + half, z + cz, u + e, v, col); m.node(x - cx, y - half, z - cz, u, v + e, col); m.node(x + cx, y - half, z + cz, u + e, v + e, col); m.net(SIGN_BULWARKA, light, 2);
    }

    // ------------------------------------------------------------------ 4. Rubble Quake: the ground trembles, he stamps, and in three broken circles paving stones, blocks and boulders jump out of the earth, hang there for a breath and come down again
    private static void quake(MagicMesh m, float t) {
        if (t >= 50) return;
        float q = t - 15.6f, shiver = smooth(t / 10f) * (1 - clamp(q + 1));
        // before: small stones hop, gold light gathers in the cracks under the lifted foot
        if (shiver > 0.02f) for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * 2.4f, r = 0.8f + 3.6f * rnd(i, 1), h = Math.abs(sin(t * (0.9f + 0.4f * rnd(i, 2)) + i)) * (0.12f + 0.32f * smooth(t / 14f)); turn(a, t * 0.3f + i, i); put(m, i % 3 == 0 ? BulwarkAModels.ROCK1 : BulwarkAModels.CLOD, sin(a) * r, 0.05f + h * shiver, cos(a) * r, (i % 3 == 0 ? 0.34f : 1.0f) * clamp(shiver * 2)); }
        float shut = smooth((t - 38) / 11f), glow = q < 0 ? 0.6f * smooth((t - 4) / 9f) : 1 - 0.75f * smooth((q - 12) / 14f);
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.25f * (rnd(i, 4) - 0.5f), g = q < 0 ? 0.13f * smooth((t - 4) / 9f) : 0.13f + 0.87f * ease((q - 0.1f * (i % 3)) / 5.5f); crack(m, 0, 0, a, 0.25f, 5.6f * (0.82f + 0.22f * rnd(i, 5)), 0.24f, 60 + 3 * i, g, shut, glow); if (i % 2 == 0 && q > 2) { float d = 2.3f; crack(m, sin(a) * d, cos(a) * d, a + (i % 4 == 0 ? 0.75f : -0.75f), 0, 2.4f, 0.15f, 95 + i, ease((q - 2) / 4f), shut, glow); } }
        float f = clamp(1 - q / 4f) * clamp(q + 0.5f); if (f > 0) { pool(m, 0, 0, 3.2f, GOLD, 0.8f * f); m.light(0, 0.4f, 0, 1.6f, GOLD, 0.7f * f); }
        // the stones
        for (int ring = 0; ring < 3; ring++) {
            int n = ring == 0 ? 6 : ring == 1 ? 7 : 10; float r = ring == 0 ? 2.05f : ring == 1 ? 3.85f : 5.55f;
            for (int i = 0; i < n; i++) {
                int id = ring * 11 + i; float from = 15.0f + ring * 0.75f + 0.8f * rnd(id, 1), g = (t - from) / 3.9f, drop = 29.5f + ring * 0.6f + 1.5f * rnd(id, 2), e = (t - drop) / 3.4f, big = (ring == 0 ? 0.62f : 0.92f) + 0.55f * rnd(id, 3) + 0.12f * ring, top = 0.35f + 0.65f * ring + (0.8f + 0.5f * ring) * rnd(id, 4), a = TAU * (i + 0.5f * (ring & 1) + 0.38f * (rnd(id, 5) - 0.5f)) / n, d = r + 0.35f * (rnd(id, 6) - 0.5f);
                if (g <= 0) continue;
                float h = e <= 0 ? top * ease(g) + 0.10f * sin((t - from) * 0.45f + id) * clamp(g - 0.6f) : top * (1 - square(e)), after = t - drop - 3.4f, sink = smooth((t - 40 - 3 * rnd(id, 7)) / 6f), lie = after > 0 ? 1 : 0; h = Math.max(h, -0.05f) + 0.10f - 1.4f * sink;
                float spin = (0.9f + 0.8f * rnd(id, 8)) * ease(g * 0.45f), tiltA = (rnd(id, 9) - 0.5f) * 1.5f * ease(g * 0.6f) * (after > 0 ? 0.55f : 1 - 0.45f * clamp(e)), tiltB = (rnd(id, 10) - 0.5f) * 1.3f * ease(g * 0.6f) * (1 - 0.5f * clamp(e));
                turn(a + spin, tiltA, tiltB); int kind = (id * 5 + ring) % 6;
                Props.Model d_ = kind == 0 ? BulwarkAModels.PAVE0 : kind == 1 ? BulwarkAModels.ROCK0 : kind == 2 ? BulwarkAModels.PAVE1 : kind == 3 ? BulwarkAModels.CUTSTONE : kind == 4 ? BulwarkAModels.PAVE2 : BulwarkAModels.ROCK1;
                put(m, d_, sin(a) * d, h, cos(a) * d, big * (kind == 5 ? 1.25f : kind == 1 ? 0.8f : 1) * clamp(g * 4));
                puff(m, sin(a) * d, 0.2f, cos(a) * d, 0.75f, (t - from) / 11f, SOIL, 0.8f); puff(m, sin(a) * d, 0.2f, cos(a) * d, 1.0f, after / 11f + 0.02f, id % 2 == 0 ? DUST : STONE, 0.95f * (after > 0 ? 1 : 0));
                if (g < 3 && e < 0 && m.detail() > 0.6f && id % 2 == 0) for (int k = 0; k < 2; k++) { float z = frac(g * 0.5f + 0.5f * k), y = h * (1 - z); turn(id + k, t * 0.4f, k); put(m, BulwarkAModels.CLOD, sin(a) * d + 0.3f * (k - 0.5f), Math.max(0, y - 0.2f), cos(a) * d + 0.2f * (0.5f - k), 0.8f * (1 - z) * clamp(3 - g)); }      // earth crumbles off it
            }
        }
        roll(m, 14, 0, 0, 0.6f, 4.4f, 1.0f, q, 12, 21, 0.8f); burst(m, BulwarkAModels.CLOD, 10, 31, 0, 0, 0, 0.5f, 0.15f, 0.30f, 1.2f, q, 16);
    }

    // ------------------------------------------------------------------ 5. Bulwark Bash: a ram is built round his shield: a merloned piece of wall with an iron beak, timber cheeks, logs to roll on. It thunders down the lane and ploughs up the sod
    private static final float RUN = 8;
    private static float ran(float t) { float u = 1 - clamp((t - 6.2f) / 11); return RUN * (1 - u * u); }
    private static void ram(MagicMesh m, float t) {
        if (t >= 38) return;
        float b = ran(t), own = own(m), up = back((t - 0.4f) / 5.4f), run = span(t, 5.8f, 7.5f, 14.5f, 18), stop = t - 17, down = square((t - 26) / 11f), z = 1.35f + 1.5f * own - 0.45f * span(t, 3.5f, 5.8f, 6, 8) + 0.05f * shake(stop), y = -3.4f * (1 - up) - 3.6f * down - 1.75f * own + 0.05f * Math.abs(sin(t * 1.7f)) * run;
        // the lane it leaves behind: two furrows, sods turned over beside them
        float head = b, from = -b;
        if (t > 6) {
            float shut = smooth((t - 27) / 10f);
            for (int s = -1; s <= 1; s += 2) for (int i = 0; i <= 8; i++) { float zz = mix(from, z - 0.3f, i / 8f), h = 0.30f * (1 - shut) * clamp(i * 0.7f + 0.15f) * (0.8f + 0.35f * rnd(i, 5)); int col = 0xFFC8A890; m.node(s * 1.42f + h, 0.03f, zz, 0.45f + (i % 2) * 0.2f, 0.27f, col); m.node(s * 1.42f - h, 0.03f, zz, 0.45f + (i % 2) * 0.2f, 0.36f, col); if (i == 8) m.net(KIT_BULWARKA, false, 2); }
            for (int i = 0, n = m.some(20, 10); i < n; i++) {
                int s = i % 2 == 0 ? 1 : -1; float d = 0.6f + (RUN + 0.8f) * i / n, q = t - 6.2f - 11 * (1 - (float) Math.sqrt(Math.max(0, 1 - Math.min(1, Math.max(0, d - 1.2f) / RUN)))), zz = d - b; if (q <= 0) continue;
                float g = clamp(q / 4.5f), out = smooth((t - 27 - 5 * rnd(i, 3)) / 5f), x = s * (1.55f + 0.95f * ease(g)); turn(i * 1.3f, (1 - g) * 3.4f * s + 0.35f, s * (0.35f + 2.6f * (1 - g))); put(m, i % 3 == 2 ? BulwarkAModels.CLOD : BulwarkAModels.TURF, x, 0.95f * sin(PI * g) + 0.12f - 0.5f * out, zz, (i % 3 == 2 ? 1.9f : 1.05f) * (0.75f + 0.5f * rnd(i, 4)) * (1 - out));
                puff(m, s * 1.7f, 0.35f, zz, 1.05f, q / 13f, i % 3 == 0 ? STONE : DUST, 0.95f);
            }
        }
        if (y > -3.3f) {
            turn(0.02f * sin(t * 1.3f) * run, -0.05f * run + 0.10f * span(t, 16.5f, 18.2f, 18.6f, 22), 0.02f * sin(t * 1.9f) * run); put(m, BulwarkAModels.RAM, 0, y, z, 1);
            for (int i = 0; i < 2; i++) { turn(0, -(b + z) / 0.31f, 0); put(m, BulwarkAModels.ROLLER, 0, Math.max(y + 0.31f, -0.4f - 3 * down) - (i == 0 && own > 0.5f ? 1 : 0), z + (i == 0 ? -0.05f : -1.95f), 1); }
        }
        // building it: dust at its foot; running: the air that breaks at the beak
        for (int i = 0; i < 8; i++) puff(m, (i / 7f - 0.5f) * 3.2f, 0.2f, z + (i % 2 == 0 ? 0.5f : -1.2f), 0.75f, (t - 0.8f - 0.2f * i) / 10f, DUST, 0.85f);
        burst(m, BulwarkAModels.CLOD, 7, 3, 0, 0, 1.3f, 1.3f, 0.06f, 0.25f, 1.2f, t - 0.8f, 13);
        if (run > 0.02f) for (int j = 0; j < 8; j++) {
            float a = TAU * (j + 0.5f) / 8, r1 = 1.5f + 0.35f * (j % 2); if (own > 0.5f && j % 2 == 0) continue;
            for (int k = 0; k <= 6; k++) { float g = k / 6f; m.point(cos(a) * (0.12f + r1 * (float) Math.sqrt(g)), Math.max(0.12f, 1.55f + y + sin(a) * (0.12f + r1 * (float) Math.sqrt(g))), z + 3.05f - 3.6f * g * (0.55f + 0.45f * g), 0.08f + 0.24f * sin(PI * g), alpha(j % 2 == 0 ? 0xFFE6DCC4 : DUST, 0.6f * run * sin(PI * clamp(g + 0.10f)))); }
            m.ribbon(SOFT, false, 0.01f, 0.49f);
        }
        float hit = clamp(1 - Math.abs(t - 8.4f) / 3f); if (hit > 0) { m.light(0, 1.5f + y, z + 3.0f, 1.3f, GOLD, 0.75f * hit); for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.2f, l = 0.7f + 0.8f * rnd(i, 4); m.streak(SOFT, true, cos(a) * 0.25f, 1.5f + sin(a) * 0.25f, z + 3.0f, cos(a) * l, sin(a) * l, -0.5f, 0.11f * hit, alpha(PALE, hit), alpha(AMBER, 0)); } }
        roll(m, 12, 0, z + 0.6f, 1.2f, 2.8f, 0.95f, stop - 0.5f, 11, 17, 0.9f); roll(m, 8, 0, z, 1.0f, 2.0f, 0.75f, t - 28, 9, 23, 0.8f);
    }

    // ------------------------------------------------------------------ 6. Bannerstorm: seven lances with torn field signs shoot out of the ground, race round him in a storm of dust, and drive themselves in all round, leaning outward
    private static void storm(MagicMesh m, float t) {
        if (t >= 62) return;
        float race = clamp((t - 5.5f) / 14.5f), angle = 8.0f * race * race * (3 - 2 * race) * (0.5f + 0.5f * race), wild = span(t, 6, 11, 19, 27), q = t - 20, plant = clamp(q + 0.6f);
        for (int k = 0; k < 7; k++) {
            float rise = ease((t - 0.5f - 0.75f * k) / 5f), a = TAU * k / 7 + 0.3f + angle, r = 1.75f + 5.15f * smooth((t - 7) / 12.5f), out = smooth((t - 50 - 0.8f * k) / 7f), swing = square((t - 16.8f) / 3.2f), bob = 0.35f * sin(t * 0.55f + k * 1.9f) * wild * (1 - swing);
            if (rise <= 0) continue;
            float y = mix(-6.4f, 1.15f, rise) + bob; y = mix(y, 0.05f + 0.03f * shake(q), swing) - 6.6f * out;
            float back = 0.30f * wild * (1 - swing), lean = mix(0.10f + 0.10f * wild, 0.34f + 0.03f * shake(q), swing), sa = sin(a), ca = cos(a), dx = sa * lean - ca * back, dz = ca * lean + sa * back; along(dx, 1, dz, 0);
            float lx = ux, ly = uy, lz = uz, x = sa * r, z = ca * r; put(m, BulwarkAModels.LANCE, x, y, z, 1.08f);
            // the cloth streams away from where the lance is going; planted, the last of the storm still blows it round
            float wx = mix(-ca, -ca * 0.93f + sa * 0.36f, swing), wz = mix(sa, sa * 0.93f + ca * 0.36f, swing), dot = wx * lx + wz * lz; wx -= dot * lx; float wy = -dot * ly; wz -= dot * lz; float l = len(wx, wy, wz);
            sx = wx / l; sy = wy / l; sz = wz / l; ux = lx; uy = ly; uz = lz; fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux;
            cloth(m, flag(k), x + lx * 5.18f, y + ly * 5.18f, z + lz * 5.18f, 1.10f * clamp(rise * 1.3f), 1, 0.65f + 0.6f * wild, t * (0.8f + 0.25f * wild), k * 1.7f, true, 1);
            // dust it drags round, in long torn bands
            if (wild > 0.02f && t < 27) for (int i = 0; i < 7; i++) {
                float g = (i + 0.5f) / 7, h = a - (0.06f + 0.95f * g) * (0.35f + 0.65f * wild), d = r * (0.94f + 0.14f * rnd(i + 7 * k, 3)); m.sprite(SMOKE, false, sin(h) * d, 0.35f + 1.9f * g * rnd(i + 7 * k, 4) + 0.2f * sin(t * 0.7f + i), cos(h) * d, 0.95f + 0.75f * g, k + i - t * 0.12f, alpha(i % 3 == 0 ? SMUDGE : i % 3 == 1 ? DUST : SOIL, 0.92f * wild * (1 - g * g)));
            }
            puff(m, sin(TAU * k / 7 + 0.3f) * 1.75f, 0.2f, cos(TAU * k / 7 + 0.3f) * 1.75f, 0.75f, (t - 0.8f - 0.75f * k) / 10f, SOIL, 0.85f);
            if (q > 0) { for (int i = 0; i < 3; i++) { float g = i * TAU / 3 + k; puff(m, x + sin(g) * 0.5f, 0.25f, z + cos(g) * 0.5f, 1.05f, q / (12f + i), i == 0 ? SOIL : DUST, 0.95f); turn(g, -0.4f, 0.3f); put(m, i == 0 ? BulwarkAModels.TURF : BulwarkAModels.CLOD, x + sin(g) * 0.36f, 0.14f, z + cos(g) * 0.36f, (i == 0 ? 0.9f : 1.7f) * back(q / 3f) * (1 - out)); } }
            burst(m, BulwarkAModels.CLOD, 3, 40 + k, x, 0, z, 0.3f, 0.07f, 0.28f, 1.2f, q, 15); puff(m, x, 0.2f, z, 0.8f, (t - 51 - 0.8f * k) / 9f, SOIL, 0.8f);
        }
        // the eye of the storm: loose dust that turns with it and is thrown out at the end
        for (int i = 0, n = m.some(30, 12); i < n && t > 5; i++) {
            float f = frac(rnd(i, 1) + t * 0.045f), a = rnd(i, 2) * TAU + angle * (0.75f + 0.3f * rnd(i, 3)), r = (1.8f + 4.6f * rnd(i, 4)) * (0.45f + 0.55f * smooth((t - 6) / 12f)) + 0.32f * Math.max(0, q) * (1 - 0.02f * Math.min(20, Math.max(0, q))); m.sprite(SMOKE, false, sin(a) * r, 0.3f + 2.6f * f * (0.3f + 0.7f * rnd(i, 5)), cos(a) * r, 0.9f + 0.9f * f, a + f * 2, alpha(i % 3 == 0 ? STONE : DUST, 0.8f * wild * sin(PI * f)));
        }
        roll(m, 20, 0, 0, 6.5f, 11.4f, 1.35f, q, 13, 51, 0.9f);
    }
    private static Props.Model flag(int k) { return switch (k) { case 0 -> BulwarkAModels.FLAG3; case 1 -> BulwarkAModels.FLAG1; case 2 -> BulwarkAModels.FLAG2; case 3 -> BulwarkAModels.FLAG6; case 4 -> BulwarkAModels.FLAG4; case 5 -> BulwarkAModels.FLAG5; default -> BulwarkAModels.FLAG0; }; }

    // ------------------------------------------------------------------ 7. Siege Breaker: a trebuchet stands up behind him; the beam with the great maul is drawn back, creaks, and swings over him together with his own blow: a crater with a rim of tilted slabs
    private static void siege(MagicMesh m, float t) {
        if (t >= 54) return;
        final float Z = -2.4f, S = 1.18f, PY = 4.2f * S, ARM = 5.25f * S; float up = back((t - 0.4f) / 6f), draw = smooth((t - 5) / 7.5f), go = square((t - 16.2f) / 5.8f), q = t - 22, down = square((t - 40) / 12f), y = -5.6f * (1 - up) - 6.5f * down - 2.3f * own(m) * smooth((t - 24) / 5f), creak = 0.02f * sin(t * 2.4f) * draw * (1 - clamp(go * 5));
        float ang = mix(-0.15f, -2.12f, draw) + creak - 0.09f * smooth((t - 13.5f) / 2.7f); ang = mix(ang, 2.17f, go) - 0.10f * Math.abs(shake(q * 0.8f)); float dy = cos(ang), dz = sin(ang), hitZ = Z + sin(2.17f) * ARM;
        if (y > -6.4f) {
            for (int s = -1; s <= 1; s += 2) { turn(s > 0 ? 0 : PI, 0, 0); put(m, BulwarkAModels.TRESTLE, s * 1.42f, y, Z, S); }
            ux = 0; uy = dy; uz = dz; sx = 1; sy = 0; sz = 0; fx = 0; fy = -dz; fz = dy; put(m, BulwarkAModels.BEAM, 0, y + PY, Z, S);
            float hy = y + PY + dy * ARM, hz = Z + dz * ARM; put(m, BulwarkAModels.MAULHEAD, 0, hy, hz, 1.22f);
            float swing = 0.5f * sin(clamp((t - 17) / 5f) * PI) + 0.25f * shake(q * 0.45f); turn(0, swing, 0); put(m, BulwarkAModels.WEIGHT, 0, y + PY - dy * 1.85f * S, Z - dz * 1.85f * S, S * 0.82f);
            if (go > 0.02f && q < 2.5f) for (int j = 0; j < 3; j++) {                // the sweep of the head: heavy air
                float o = (j - 1) * 0.75f, on = clamp(go * 4) * clamp(1 - q / 2.5f); for (int i = 0; i <= 12; i++) { float g = i / 12f, e = ang - g * 1.7f * go; m.point(o * (1 + 0.2f * g), Math.max(0.1f, y + PY + cos(e) * (ARM + 0.3f * (j % 2))), Z + sin(e) * (ARM + 0.3f * (j % 2)), 0.35f + 0.65f * (1 - g), alpha(j == 1 ? 0xFFE0D2B4 : DUST, on * 0.75f * (1 - g) * clamp(g * 9 + 0.1f))); } m.ribbon(SOFT, false, 0.01f, 0.49f);
            }
        }
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9; puff(m, sin(a) * 1.7f, 0.2f, Z + cos(a) * 2.2f, 0.8f, (t - 0.6f - 0.25f * i) / 11f, DUST, 0.85f); puff(m, sin(a) * 1.6f, 0.2f, Z + cos(a) * 2.0f, 0.85f, (t - 42 - 0.3f * i) / 10f, DUST, 0.8f); }
        burst(m, BulwarkAModels.CLOD, 8, 3, 0, 0, Z, 1.8f, 0.05f, 0.24f, 1.2f, t - 0.6f, 14);
        if (q <= 0) return;
        // the crater: slabs of paving stand up round it, tips outward
        float shut = smooth((t - 43) / 10f);
        for (int i = 0; i < 11; i++) {
            float a = TAU * (i + 0.4f * rnd(i, 1)) / 11, r = 1.75f + 0.35f * rnd(i, 2), g = back((q - 0.25f * (i % 3)) / 3f), s = 1.05f + 0.45f * rnd(i, 3), h = -0.55f + 0.62f * g - 1.9f * smooth((t - 42 - 4 * rnd(i, 4)) / 8f); if (g <= 0.02f) continue;
            turn(a, 0.32f + 0.60f * g + 0.25f * (rnd(i, 5) - 0.5f), 0.35f * (rnd(i, 6) - 0.5f)); put(m, i % 2 == 0 ? BulwarkAModels.SLAB0 : BulwarkAModels.SLAB1, sin(a) * r, h, hitZ + cos(a) * r, s);
        }
        m.sign(SOFT, false, 0, 0.04f, hitZ, 0, 1, 0, 2.7f, 0, alpha(0xFF1E140C, 0.9f * (1 - shut) * clamp(q)));
        for (int i = 0; i < 11; i++) crack(m, 0, hitZ, i * TAU / 11 + 0.2f, 1.7f, 2.3f + 1.7f * rnd(i, 7), 0.26f, 130 + 2 * i, ease(q / 4.5f), shut, 1 - 0.75f * smooth((q - 5) / 12f));
        for (int i = 0; i < 8; i++) {                                           // boulders hop out and roll until they lie
            float a = TAU * (i + 0.6f * rnd(i, 11)) / 8 + 0.4f, g = clamp(q / (13 + 5 * rnd(i, 12))), d = 1.6f + (2.0f + 1.6f * rnd(i, 13)) * ease(g), hop = 1.7f * (1 - g) * (1 - g) * Math.abs(sin(g * PI * 3)), s = (i % 2 == 0 ? 0.62f : 0.9f) * (0.8f + 0.5f * rnd(i, 14)); turn(a, -d * 1.9f, 0); put(m, i % 2 == 0 ? BulwarkAModels.ROCK0 : BulwarkAModels.ROCK1, sin(a) * d, 0.26f + hop - 1.1f * shut, hitZ + cos(a) * d, s * clamp(q));
        }
        burst(m, BulwarkAModels.CLOD, 14, 21, 0, 0.2f, hitZ, 0.9f, 0.13f, 0.44f, 1.5f, q, 20); roll(m, 18, 0, hitZ, 1.0f, 4.6f, 1.25f, q, 14, 27, 0.95f);
        for (int i = 0; i < 6; i++) { float a = i * 1.05f; puff(m, sin(a) * 0.8f, 0.8f + 0.12f * q * (1 + rnd(i, 3)), hitZ + cos(a) * 0.8f, 1.3f, q / (12f + 2 * i), i % 2 == 0 ? SOIL : DUST, 0.95f); }
        float f = clamp(1 - q / 4.5f); if (f > 0) { m.light(0, 0.7f, hitZ, 2.4f, GOLD, 0.6f * f); for (int i = 0; i < 12; i++) { float a = i * TAU / 12 + 0.1f, l = (1.4f + 1.5f * rnd(i, 4)) * (0.6f + 0.2f * q); m.streak(SOFT, true, sin(a) * 0.9f, 0.4f, hitZ + cos(a) * 0.9f, sin(a) * l, 0.8f * l * rnd(i, 5) + 0.2f, cos(a) * l, 0.17f * f + 0.02f, alpha(PALE, f), alpha(AMBER, 0)); } }
    }

    // ------------------------------------------------------------------ 8. Rampart: twelve iron scales slide up out of the ground and bend inward to a dome, a crown of merlons falls on top and holds them; a lantern burns inside, every second scale moves aside, and at the end all sinks back
    private static final float DOME = 4.6f, HIGH = 4.35f;
    private static void rampart(MagicMesh m, float t) {
        if (t >= 62) return;
        final float S = 1.12f; float q = t - 17.6f, aside = smooth((t - 20.5f) / 6f), shudder = 0.012f * shake(q);
        for (int k = 0; k < 12; k++) {
            boolean moves = (k & 1) == 1; float g = back2((t - 0.6f - 0.55f * ((k * 5) % 12)) / 9.5f) * (1 - smooth((t - 48.5f - 0.35f * ((k * 7) % 12)) / 9f)), yaw = TAU * (k + 1) / 12 + (moves ? -aside * TAU / 12 * 0.97f : 0) + shudder;
            if (g > 0.01f) scale(m, yaw, g, S * (moves ? 1 - 0.045f * smooth((t - 19) / 2.5f) : 1), 0.45f + 0.55f * smooth((t - 14) / 5f) * (0.8f + 0.2f * sin(t * 0.3f + k)));
            float a = TAU * k / 12, r = DOME * S + 0.35f; puff(m, sin(a) * r, 0.2f, cos(a) * r, 0.9f, (t - 0.8f - 0.55f * ((k * 5) % 12)) / 12f, k % 2 == 0 ? SOIL : DUST, 0.9f); puff(m, sin(a) * r, 0.2f, cos(a) * r, 0.8f, (t - 53 - 0.2f * k) / 9f, DUST, 0.8f);
        }
        // the crown falls and locks it
        float fall = square((t - 11.5f) / 6.1f), low = square((t - 47.5f) / 7f), cy = mix(15f, 3.92f * S, fall) + 0.08f * Math.abs(shake(q)) - 6f * low;
        if (t > 11 && cy > -1.2f) {
            turn(0.2f * (1 - fall), 0.05f * (1 - fall) * sin(t), 0); put(m, BulwarkAModels.CROWN, 0, cy, 0, 1.29f * S);
            float sway = 0.10f * sin(t * 0.22f) + 0.25f * shake(q * 0.35f); turn(0, sway, 0.4f * sway); float ly = cy + 0.05f; if (t > 17 && ly > 0) put(m, BulwarkAModels.LANTERN, 0, ly - 0.15f, 0, 1.25f);
            if (fall < 1) for (int i = 0; i < 8; i++) { float a = i * TAU / 8, l = 1.4f + 2.2f * rnd(i, 1); m.streak(STREAK, i % 2 == 0, sin(a) * 2.8f, cy + 0.9f, cos(a) * 2.8f, 0, l, 0, 0.18f, alpha(i % 2 == 0 ? GOLD : DUST, 0.8f), alpha(AMBER, 0)); }
        }
        // the lantern's light: a warm heart, a pool on the grass, bands of it out through the gaps
        float lit = smooth((t - 17.5f) / 5f) * (1 - smooth((t - 47) / 5f)), ly = Math.max(1, cy - 0.9f);
        if (lit > 0.02f) {
            m.sprite(SOFT, true, 0, ly, 0, 1.5f + 0.1f * sin(t * 0.7f), 0, alpha(AMBER, 0.55f * lit)); m.sprite(SOFT, true, 0, ly, 0, 0.55f, 0, alpha(PALE, 0.8f * lit)); pool(m, 0, 0, 4.7f, GOLD, 0.50f * lit);
            for (int k = 0; k < 6; k++) {
                float a = TAU * k / 6, on = lit * aside * (0.8f + 0.2f * sin(t * 0.25f + k * 1.3f)); if (on < 0.03f) continue;
                for (int i = 0; i <= 5; i++) { float g = i / 5f, r = 1.2f + 6.2f * g, h = 0.10f + 1.4f * g; m.node(sin(a) * r + cos(a) * h, 0.07f, cos(a) * r - sin(a) * h, 0.12f, 0.5f - 0.45f * g, alpha(GOLD, on * 0.75f * (1 - g))); m.node(sin(a) * r, 0.07f, cos(a) * r, 0.5f, 0.5f - 0.45f * g, alpha(PALE, on * 0.75f * (1 - g))); m.node(sin(a) * r - cos(a) * h, 0.07f, cos(a) * r + sin(a) * h, 0.88f, 0.5f - 0.45f * g, alpha(GOLD, on * 0.75f * (1 - g))); }
                m.net(SOFT, true, 3);
            }
            for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = frac(rnd(i, 1) + t * 0.02f), a = i * 2.4f + t * 0.02f, r = 0.7f + 3.0f * rnd(i, 2); m.sprite(SPARK, true, sin(a) * r, 0.3f + 3.2f * f, cos(a) * r, 0.12f, a, alpha(GOLD, lit * sin(PI * f))); }
        }
        if (q > 0 && q < 7) { float f = 1 - q / 7f; for (int i = 0; i < 12; i++) { float a = TAU * (i + 0.5f) / 12, r = 2.9f * S; m.streak(SOFT, true, sin(a) * r, cy + 0.15f, cos(a) * r, sin(a) * (0.5f + 0.25f * q), 0.25f, cos(a) * (0.5f + 0.25f * q), 0.14f * f, alpha(PALE, f), alpha(AMBER, 0)); puff(m, sin(a) * r, cy + 0.2f, cos(a) * r, 0.7f, q / 9f, DUST, 0.8f); } }
    }
    private static float back2(float x) { x = clamp(x); return x < 1 ? smooth(x) : 1; }
    /** One scale of the dome turned to {@code yaw}, {@code g} 0..1 of the way up: every knot slides along the round of the dome, so the iron bends inward as it climbs. {@code warm} = how much the rivets glow. */
    private static void scale(MagicMesh m, float yaw, float g, float size, float warm) {
        Props.Model d = BulwarkAModels.SCALE; float off = (1 - g) * 4.4f, ca = cos(yaw), sa = sin(yaw);
        for (int i = 0; i < d.faces; i++) {
            float top = -9;
            for (int k = 0; k < 12; k += 3) {
                float x = d.at[i * 12 + k], y = d.at[i * 12 + k + 1], z = d.at[i * 12 + k + 2], r = (float) Math.sqrt(x * x + z * z), n = y - off, s = (r + round(n) - round(y)) / Math.max(0.01f, r) * size; x *= s; z *= s; w[k] = x * ca + z * sa; w[k + 1] = n * size; w[k + 2] = z * ca - x * sa; top = Math.max(top, w[k + 1]);
            }
            if (top < -0.05f) continue;
            float px = w[6] - w[0], py = w[7] - w[1], pz = w[8] - w[2], vx = w[9] - w[3], vy = w[10] - w[4], vz = w[11] - w[5], nx = py * vz - pz * vy, ny = pz * vx - px * vz, nz = px * vy - py * vx, l = len(nx, ny, nz); nx /= l; ny /= l; nz /= l;
            if (nx * (m.eye(0) - w[0]) + ny * (m.eye(1) - w[1]) + nz * (m.eye(2) - w[2]) <= 0) continue;
            boolean gem = (d.kind[i] & 7) == 2; float lit = gem ? 0.35f + 0.65f * warm : 0.84f + 0.22f * ny + 0.17f * (nx * 0.55f - nz * 0.83f);
            boolean inside = nx * w[0] + nz * w[2] < 0;
            for (int j = 0; j < 4; j++) { int k = j == 2 ? 3 : j == 3 ? 2 : j, col = d.col[i * 4 + k]; if (inside) col = blend(col, 0xFFFFC070, 0.2f + 0.6f * warm); m.node(w[k * 3], w[k * 3 + 1], w[k * 3 + 2], d.uv[i * 8 + k * 2], d.uv[i * 8 + k * 2 + 1], 0xFA000000 | Math.min(255, (int) ((col >> 16 & 255) * lit)) << 16 | Math.min(255, (int) ((col >> 8 & 255) * lit)) << 8 | Math.min(255, (int) ((col & 255) * lit))); }
            m.net(KIT_BULWARKA, false, 2);
        }
    }
    /** How far the dome stands off its middle at a height. */
    private static float round(float y) { y = Math.max(0, y) / (HIGH + 0.55f); return DOME * (float) Math.sqrt(Math.max(0.02f, 1 - y * y)); }

    // ------------------------------------------------------------------ 9. Retaliation Pulse: every blow he took hangs in the air round him as a weapon of gold light, stuck in a shield nobody sees; they shiver, turn round and fly out on all sides
    private static final int BLOWS = 14;
    private static void retaliate(MagicMesh m, float t) {
        if (t >= 50) return;
        float q = t - 17.6f, turn = smooth((t - 10.5f) / 5f), fly = clamp(q / 7.5f), tense = smooth((t - 9) / 7f) * (1 - clamp(q)), CY = 1.25f;
        for (int k = 0; k < BLOWS; k++) {
            int ring = k < 9 ? 0 : 1; int in = ring == 0 ? 9 : 5, no = ring == 0 ? k : k - 9; if (m.detail() < 0.6f && k % 2 == 1) continue;
            float a = TAU * (no + 0.5f * ring + 0.24f * (rnd(k, 1) - 0.5f)) / in, e = (ring == 0 ? 0.04f : 0.72f) + 0.16f * (rnd(k, 2) - 0.5f), ox = sin(a) * cos(e), oy = sin(e), oz = cos(a) * cos(e), at = 0.6f + 8.2f * rnd(k, 3), come = clamp((t - at) / 2.2f), stuck = t - at - 2.2f; int kind = (k * 7 + ring) % 3;
            if (come <= 0) continue;
            float R = 1.80f + 0.10f * ring, x, y, z, th = PI * turn, dirx, diry, dirz, fade = smooth((t - 31 - 8 * rnd(k, 5)) / 9f); if (fade >= 1) continue;
            // the weapon's own y axis (from the point to the pommel): outward while it is stuck, inward when it flies
            float tx = cos(a), tz = -sin(a), c0 = cos(th), s0 = sin(th); dirx = ox * c0 + tx * s0; diry = oy * c0; dirz = oz * c0 + tz * s0; float n = len(dirx, diry, dirz); dirx /= n; diry /= n; dirz /= n;
            if (fly <= 0) {
                float r = R + 4.6f * (1 - ease(come)) + 0.05f * shake(stuck * 1.6f) + 0.035f * sin(t * 3.1f + k * 2) * tense, mid = 1.15f; x = ox * (r + mid * turn * 1.1f); y = CY + oy * (r + mid * turn * 1.1f); z = oz * (r + mid * turn * 1.1f);
            } else {
                float g = 1 - (1 - fly) * (1 - fly), end = 7.9f - 1.3f * rnd(k, 6), r = mix(R + 1.27f, end, g), h = CY + oy * (R + 1.27f), arc = ring == 0 ? 0.25f : 0.9f; float land = ring == 0 ? 0.10f : 0.12f; x = sin(a) * mix(cos(e) * (R + 1.27f), end, g); z = cos(a) * mix(cos(e) * (R + 1.27f), end, g); y = mix(h, land, g * g) + arc * sin(PI * g);
                float vy = mix(oy, -0.62f, clamp(fly * 1.5f)); dirx = -sin(a); diry = -vy; dirz = -cos(a); n = len(dirx, diry, dirz); dirx /= n; diry /= n; dirz /= n;
                if (fly < 1) {                                              // the way it goes, in gold with a dark hem
                    float l = 4.4f * sin(PI * clamp(fly * 0.8f + 0.2f)); m.streak(SOFT, false, x + dirx * 0.8f, y + diry * 0.8f, z + dirz * 0.8f, dirx * l, diry * l, dirz * l, 0.42f, alpha(AMBER, 0.9f), alpha(DEEP, 0)); m.streak(SOFT, true, x, y, z, dirx * l, diry * l, dirz * l, 0.16f, PALE, alpha(GOLD, 0));
                } else puff(m, x, 0.2f, z, 0.6f, (q - 7.5f) / 10f, DUST, 0.7f);
            }
            along(dirx, diry, dirz, k * 1.3f); float s = (kind == 0 ? 0.95f : kind == 1 ? 0.86f : 1.0f) , glow = 0.50f + 0.12f * sin(t * 0.5f + k) + 0.35f * clamp(1 - Math.abs(q) / 3f) + 0.3f * clamp(1 - stuck / 3f) * (stuck > 0 ? 1 : 0); y -= 1.8f * fade * fade;
            put(m, kind == 0 ? BulwarkAModels.BROKENSWORD : kind == 1 ? BulwarkAModels.WARAX : BulwarkAModels.ARROW, x, y, z, s * clamp(come * 3), clamp(0.18f + glow), 0xFFFFB52E);
            m.halo(x + dirx * 0.9f, y + diry * 0.9f, z + dirz * 0.9f, 0.4f, 0.85f, alpha(AMBER, 0.38f * (1 - fade) * come));
            // where it stopped the unseen shield shows for a moment, and again when all are thrown back
            float rip = stuck > -0.3f ? clamp(1 - Math.abs(stuck - 1) / 4f) : 0; rip = Math.max(rip, 0.55f * tense); if (rip > 0.03f && fly <= 0) plate(m, ox, oy, oz, CY, R - 0.03f, 0.55f + 0.25f * clamp(stuck / 4f), rip);
        }
        if (q > -1 && q < 9) { float f = clamp(q + 1) * clamp(1 - q / 9f); m.light(0, CY, 0, 2.2f, GOLD, 0.5f * f); pool(m, 0, 0, 1.6f + 0.75f * Math.max(0, q), GOLD, 0.6f * f); }
        roll(m, 16, 0, 0, 1.0f, 7.4f, 0.9f, q, 11, 71, 0.75f);
    }
    /** A curved piece of the unseen shield round a place on it, brightest at its rim. */
    private static void plate(MagicMesh m, float ox, float oy, float oz, float cy, float r, float half, float on) {
        along(ox, oy, oz, 0.5f);
        for (int j = 0; j <= 8; j++) { float g = TAU * j / 8, a = cos(g), b = sin(g); for (int i = 0; i < 3; i++) { float h = half * (i == 0 ? 0.15f : i == 1 ? 0.78f : 1f), x = ox * r + (sx * a + fx * b) * h, y = oy * r + (sy * a + fy * b) * h, z = oz * r + (sz * a + fz * b) * h, l = r / len(x, y, z); m.node(x * l, cy + y * l, z * l, 0.5f, 0.5f, i == 1 ? alpha(GOLD, 0.55f * on) : i == 0 ? alpha(GOLD, 0.12f * on) : alpha(AMBER, 0)); } }
        m.net(SOFT, true, 3);
    }
}
