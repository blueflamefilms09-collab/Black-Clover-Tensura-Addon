package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The newer attacks of the Clockwork Golem: brass, steel and dark wood really built ({@link ClockAModels}, from Blender), set in steam, sparks and lamp light. Gears that touch turn against each other, tooth in gap.
 * The poses are in docs/owner/art/follower_rework/clockwork/effects; the moments here follow them. Render thread only, nothing is allocated while drawing.
 */
final class ClockAMoves {
    private ClockAMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("piston_punch", "steam_vent_burst", "clock_face_ram", "gear_barrage", "overclock", "titans_descent", "winding_wall");
    private static final int CREAM = 0xFFFFF0CC, GOLD = 0xFFFFC65A, AMBER = 0xFFFF9A24, EMBER = 0xFFE8561A, RUST = 0xFF8A3A14, STEAM = 0xFFF8F6F2, COOL = 0xFF8C98A6, DUST = 0xFFB8A48C, EARTH = 0xFF7A624A, SHADE = 0xFF1C1614;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "piston_punch" -> piston(m, t);
            case "steam_vent_burst" -> vents(m, t);
            case "clock_face_ram" -> ram(m, t);
            case "gear_barrage" -> barrage(m, t);
            case "overclock" -> overclock(m, t);
            case "titans_descent" -> tower(m, t);
            case "winding_wall" -> wall(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small parts all of them use
    /** The way a thing is turned: side, up and front, set by {@link #turn} or {@link #wheel}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float x = a, z = -b, vx = fy * z, vy = fz * x - fx * z, vz = -fy * x, p = cos(roll), q = sin(roll);
        sx = x * p + vx * q; sy = vy * q; sz = z * p + vz * q; ux = vx * p - x * q; uy = vy * p; uz = vz * p - z * q;
    }
    /** Lays the model's own y axis along the way it looks now and its upper side (-z) up: for the piston's parts, keys and nozzles. */
    private static void level() { float x = ux, y = uy, z = uz; ux = fx; uy = fy; uz = fz; fx = -x; fy = -y; fz = -z; }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float hot, int light) { Props.thing(m, KIT_CLOCK, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, -99, 99, 1, hot, light, 0); }
    /** The same, moved by a place in its own directions. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float a, float b, float c, float scale, float hot, int light) {
        put(m, d, x + (sx * a + ux * b + fx * c) * scale, y + (sy * a + uy * b + fy * c) * scale, z + (sz * a + uz * b + fz * c) * scale, scale, hot, light);
    }

    /** A heap of steam: a cool shaded body and a bright crown on it, so that many of them stand as one rolling cloud and are seen against a pale sky too. */
    private static void steam(MagicMesh m, int k, float t, float x, float y, float z, float half, float on) {
        if (on <= 0.03f || half < 0.02f) return;
        on = Math.min(1, on); y = Math.max(y, half * 0.98f);
        float g = k * 2.1f + t * (k % 2 == 0 ? 0.025f : -0.02f);
        m.sprite(CLOUD, false, x, y - half * 0.14f, z, half * 1.22f, g, alpha(COOL, 0.85f * on));
        m.sprite(CLOUD, false, x, y + half * 0.12f, z, half * 0.98f, g + 1.3f, alpha(STEAM, on));
    }
    /** Dust near the ground. */
    private static void dust(MagicMesh m, int k, float t, float x, float y, float z, float half, int argb, float on) {
        if (on <= 0.03f) return;
        y = Math.max(y, half * 0.7f);
        m.sprite(k % 3 == 0 ? SMOKE : CLOUD, false, x, y, z, half * 1.15f, k * 1.9f + t * 0.03f, alpha(argb, on));
    }
    /** A jet out of a nozzle: a cone that is dense at the mouth and frays; {@code on} how strong it blows. */
    private static void jet(MagicMesh m, float t, float x, float y, float z, float dx, float dy, float dz, float r0, float r1, float length, float on) {
        if (on <= 0.03f) return;
        for (int i = 0; i <= 2; i++) { float f = i / 2f; m.ring(length * f, r0 + (r1 - r0) * (float) Math.pow(f, 0.8), alpha(blend(STEAM, COOL, 0.35f * f), on * (1 - 0.95f * f * f))); }
        m.turned(SMOKE, false, x, y, z, dx, dy, dz, 5, 2, 0.8f, -t * 0.35f, t * 0.05f, 0.12f, EVEN);
    }
    /** Sparks that fly off a point, mostly along a direction, and fall. */
    private static void sparks(MagicMesh m, int n, int salt, float x, float y, float z, float dx, float dy, float dz, float far, float e) {
        if (e <= 0 || e >= 1) return;
        float left = 1 - e;
        for (int i = 0; i < n; i++) {
            float a = i * 2.4f + salt, q = 0.35f + 0.65f * rnd(i, salt), h = rnd(i, salt + 1) * 2 - 1, r = (float) Math.sqrt(1 - h * h) * 0.75f, vx = (dx + cos(a) * r) * far * q, vy = (dy + h * 0.6f + 0.35f) * far * q, vz = (dz + sin(a) * r) * far * q, o = ease(e), Y = y + vy * o - far * 0.9f * e * e;
            if (Y < 0.03f) Y = 0.03f;
            float s = 0.16f * left + 0.03f, ty = vy * (1 - e) - far * 1.1f * e;
            m.streak(SPARK, true, x + vx * o, Y, z + vz * o, vx * s, ty * s, vz * s, 0.05f + 0.10f * left, alpha(EMBER, 0.75f * left), alpha(i % 3 == 0 ? CREAM : GOLD, left));
        }
    }
    /** A thin ray of light that flies off, pointed at both ends. */
    private static void ray(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float on) {
        if (on <= 0.03f) return;
        m.streak(SPARK, true, x, y, z, dx, dy, dz, half * 1.5f, alpha(AMBER, on), alpha(CREAM, on)); m.streak(SOFT, true, x - dx * 0.2f, y - dy * 0.2f, z - dz * 0.2f, dx * 1.4f, dy * 1.4f, dz * 1.4f, half * 1.1f, alpha(EMBER, 0.6f * on), alpha(AMBER, 0.6f * on));
    }
    /** Pieces that are thrown up, turn over and fall. */
    private static void rubble(MagicMesh m, int salt, float x, float y, float z, float wide, float far, float up, float size, int many, float e) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < many; i++) {
            float a = i * 2.4f + salt, q = 0.35f + 0.65f * rnd(i, salt), d = wide + far * q * e, h = y * (1 - e * e) + up * (0.5f + 0.5f * rnd(i, salt + 1)) * 4 * e * (1 - e), s = size * (0.6f + 0.7f * rnd(i, salt + 2)) * clamp((1 - e) * 4);
            turn(a + e * 5, e * 8 * (rnd(i, salt + 3) - 0.3f), i); put(m, i % 2 == 0 ? ClockAModels.RUBBLE0 : ClockAModels.RUBBLE1, x + cos(a) * d, Math.max(0.08f, h), z + sin(a) * d, s, 0, 0);
        }
    }
    /** Short curved lines of light behind the teeth of a wheel that spins fast; {@code r} their distance from its middle, in the plane {@link #turn} left (side and up). */
    private static void whir(MagicMesh m, float x, float y, float z, float r, float spin, int arcs, float width, int argb) {
        if (argb >>> 24 < 4) return;
        for (int k = 0; k < arcs; k++) {
            for (int i = 0; i <= 5; i++) { float g = spin + TAU * k / arcs - 1.15f * (1 - i / 5f), c = cos(g) * r, s = sin(g) * r; m.point(x + sx * c + ux * s, y + sy * c + uy * s, z + sz * c + uz * s, width * (0.25f + 0.75f * i / 5f), alpha(argb, i / 5f)); }
            m.ribbon(RIBBON, true, 0.7f, spin * 0.2f);
        }
    }
    /** A value that slides through moments: rows of tick, 0 = softly or 1 = like a blow, value. */
    private static float key(float t, float[] k) {
        if (t <= k[0]) return k[2];
        for (int i = 3; i < k.length; i += 3) if (t < k[i]) { float f = (t - k[i - 3]) / (k[i] - k[i - 3]); f = k[i + 1] > 0 ? (float) Math.pow(clamp(f), 2.2) : smooth(f); return mix(k[i - 1], k[i + 2], f); }
        return k[k.length - 1];
    }
    /** Clockwork: whole steps, each done in the first part of its time, with a little rock back. */
    private static float tick(float x) { float n = (float) Math.floor(x), f = clamp((x - n) * 2.4f); return n + f + 0.10f * sin(f * PI) * (f > 0.5f ? 1 : 0.4f); }

    // ------------------------------------------------------------------ Piston Punch
    private static final float[] HOME = {0, 0, -1.25f, 4, 0, -0.12f, 9.5f, 0, -0.50f, 12, 1, 0.18f, 14, 0, -0.10f, 17, 0, -0.02f, 27, 0, -0.06f, 34.5f, 0, -1.35f};
    private static final float[] SIZE = {0, 0, 0, 3.5f, 0, 1, 28, 0, 1, 35, 0, 0};
    private static final float[] REACH = {4, 0, 0.0f, 9.5f, 0, -0.10f, 12, 1, 2.25f, 13.2f, 0, 2.05f, 14.6f, 0, 2.20f, 18, 0, 2.18f, 28, 0, 0.0f};

    /** A riveted steam piston as thick as its body slides out over the right arm, is drawn back while the pressure climbs behind its sight glass, and fires a fist of brass; the air before it is pressed flat, then the cylinder breathes out and slides home. */
    private static void piston(MagicMesh m, float t) {
        float s = 0.86f * key(t, SIZE), z = key(t, HOME), out = key(t, REACH); if (s < 0.02f || t >= 35) return;
        final float X = -0.66f, Y = 1.28f; float press = span(t, 3, 9.5f, 10.5f, 13), mouth = z + 1.62f * s, shake = press * 0.018f * sin(t * 9);
        turn(0, 0, 0); level();
        put(m, ClockAModels.BARREL, X + shake, Y, z, s, 0, 0);
        // the fist's cuff stands in the mouth at rest; the thin rod slides out of the thick one
        float foot = mouth + 0.30f * s + out * (s / 0.86f), first = Math.min(1.45f * s, foot - mouth);
        if (out > 0.02f) { Props.thing(m, KIT_CLOCK, ClockAModels.ROD, X, Y, mouth + first - 0.10f * s, 0, 0, 1, 1, 0, 0, s, -(first + 0.05f) / s, 9, 1, 0, 0, 0); Props.thing(m, KIT_CLOCK, ClockAModels.RODTHIN, X, Y, foot - 0.30f * s, 0, 0, 1, 1, 0, 0, s, -(foot - mouth - first + 0.1f) / s, 9, 1, 0, 0, 0); }
        put(m, ClockAModels.FIST, X + shake, Y, foot, s, 0.25f * span(t, 11.2f, 12, 12.4f, 15), GOLD);
        // the valve wheel is opened while it loads, and spins loose at the shot
        float spin = t < 11 ? 0.10f * t * t * 0.6f : 7.3f + (t - 11) * 0.9f * (1 - clamp((t - 11) / 30)); ux = 0; uy = 0; uz = 0;
        turn(spin, 0, 0); float a = sx, b = sy, c = sz, d = fx, e = fy, f = fz; Props.thing(m, KIT_CLOCK, ClockAModels.WHEEL, X, Y + 0.76f * s, z + 0.52f * s, d, e, f, a, b, c, s * 1.15f, -99, 99, 1, 0, 0, 0);
        // the pressure behind the glass, and steam that hisses out of the pipes
        for (int q = -1; q <= 1; q += 2) m.halo(X + q * 0.50f * s, Y, z + 1.13f * s, 0.02f, 0.5f * s, alpha(AMBER, 0.85f * press));
        float hiss = 0.35f * span(t, 4, 7, 9.5f, 10.5f), blow = Math.max(hiss, span(t, 11.5f, 12.6f, 17, 27));
        for (int q = -1; q <= 1; q += 2) {
            float vx = X + q * 0.74f * s, vz = z - 0.10f * s;
            jet(m, t, vx, Y, vz, q * 0.55f, 0.25f, -1, 0.10f, 0.16f + 0.30f * blow, 0.5f + 1.3f * blow, blow);
            for (int i = 0, n = m.some(9, 5); i < n; i++) { float g = frac(t * 0.075f + i / (float) n + 0.2f * q), born = t - g / 0.075f; float on = born < 4 || born > 25 ? 0 : born < 11 ? 0.45f : 1; steam(m, i, t, vx + q * (0.25f + 1.0f * g) * (0.5f + 0.5f * on), Y + 0.15f + 0.9f * g * g + 0.25f * (rnd(i, 3) - 0.5f), vz - (0.35f + 1.7f * g) * (0.4f + 0.6f * on), (0.20f + 0.75f * g) * (0.55f + 0.45f * on), on * 0.95f * (1 - g) * clamp(g * 9) * clamp((35 - t) / 5)); }
        }
        press(m, t, X, Y, foot + 1.08f * s);
    }
    /** The air before the fist: a hard dome that is pushed flat and wide against the foes, streaks bent back round it, dust driven along the ground. */
    private static void press(MagicMesh m, float t, float X, float Y, float tip) {
        float e = clamp((t - 10.6f) / 9.5f); if (e <= 0 || e >= 1) return;
        float o = ease(e), wide = 0.35f + 1.85f * o, deep = 0.75f * (1 - 0.75f * smooth(e * 2.2f)), on = clamp(e * 7) * (1 - e) * (1 - 0.3f * e), z = tip + 0.10f + 0.95f * ease(clamp((t - 12) / 8)), x = X * (1 - o * 0.6f);
        for (int i = 0, n = m.some(15, 9); i < n; i++) { float a = TAU * i / n + 0.35f * rnd(i, 21), q = wide * (0.40f + 0.52f * rnd(i, 22)), h = Y + sin(a) * q; if (h > 0) steam(m, i, t, x + cos(a) * q, h, z - deep * 0.55f - 0.35f * o * rnd(i, 23), 0.16f + 0.40f * o, 1.2f * on); }
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= 5; i++) { float f = i / 5f; m.ring(-deep * f * f + 0.07f * k, Math.max(0.01f, wide * f * (1 + 0.06f * k)), alpha(k == 0 ? COOL : STEAM, on * (k == 0 ? 0.85f : 0.95f) * (0.18f + 0.82f * f * f) * (i == 5 ? 0.0f : 1))); }
            m.turned(k == 0 ? CLOUD : SMOKE, false, x, Y, z, 0, 0, 1, 14, k == 0 ? 3 : 4, 1.1f, -o * 0.8f, 0, 0, EVEN);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                              // the squeezed air runs out along the dome and is torn back
            float a = TAU * i / n + 0.2f * rnd(i, 4), r0 = wide * (0.55f + 0.25f * rnd(i, 5)), c = cos(a), d = sin(a), l = 0.9f + 0.8f * rnd(i, 6);
            for (int j = 0; j <= 6; j++) { float f = j / 6f, r = r0 + l * 0.62f * (float) Math.sqrt(f); m.point(x + c * r, Math.max(0.05f, Y + d * r), z - deep * 0.6f - l * f * 1.1f, 0.21f * sin(PI * clamp(f * 0.9f + 0.06f)), alpha(blend(STEAM, COOL, f), on * (1 - f))); }
            m.ribbon(SOFT, false, 1, 0);
        }
        if (t < 16) { float g = 1 - clamp((t - 11.6f) / 3.5f); m.light(X, Y, tip + 0.05f, 0.95f, GOLD, 0.8f * g * clamp((t - 11.4f) * 2)); }
        sparks(m, m.some(12, 6), 5, X, Y, tip, 0, 0, 0.5f, 1.7f, (t - 11.8f) / 8);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float g = clamp((t - 11.8f - 0.3f * (i % 3)) / 11), q = i / (n - 1f) - 0.5f; if (g > 0 && g < 1) dust(m, i, t, X * 0.5f + q * (2.2f + 2.6f * ease(g)), 0.15f + 0.4f * g, tip - 0.4f + 2.0f * ease(g) * (1 - q * q * 1.6f), 0.25f + 0.5f * g, blend(DUST, EARTH, 0.4f * rnd(i, 9)), 0.75f * (1 - g) * clamp(g * 8)); }
    }

    // ------------------------------------------------------------------ Steam Vent Burst
    private static final float BLOW = 16;
    /** Eight brass vents turn up out of the ground and out of its shoulders, the flaps rattle, a gauge behind it runs into the red; then all of them blow, and thick banks of steam roll outwards. */
    private static void vents(MagicMesh m, float t) {
        if (t >= 49.5f) return;
        float press = smooth((t - 5) / 10) * (1 - smooth((t - BLOW) / 9)), gone = smooth((t - 38) / 10);
        // the gauge: up on its stem behind the head, seen from before and behind
        float gy = -4.4f * (1 - ease((t - 1) / 6)) - 4.4f * gone, needle = t < BLOW ? 2.35f - 4.35f * smooth((t - 4) / 11) : -2.0f + 4.35f * ease((t - BLOW) / 12), shiver = 0.10f * press * sin(t * 5.3f);
        if (gy > -4.3f) { turn(0.35f, 0, 0.05f * press * sin(t * 3.7f)); put(m, ClockAModels.GAUGE, 0, gy, -1.15f, 1.55f, 0, 0); float x = ux * 3.1f, y = gy + uy * 3.1f, z = -1.15f + uz * 3.1f, c = cos(needle + shiver), side = (m.eye(0) - x) * fx + (m.eye(2) - z) * fz < 0 ? -1 : 1, d = sin(needle + shiver), px = ux, py = uy, pz = uz; sx *= side; sy *= side; sz *= side; ux = px * c - sx * d; uy = py * c - sy * d; uz = pz * c - sz * d; sx = sx * c + px * d; sy = sy * c + py * d; sz = sz * c + pz * d; put(m, ClockAModels.NEEDLE, x, y, z, 1.55f, 0, 0); m.halo(x, y, z, 0.5f, 1.7f, alpha(EMBER, 0.55f * press * (0.7f + 0.3f * sin(t * 1.9f)))); }
        for (int i = 0; i < 8; i++) {
            boolean high = i >= 6; float at = high ? (i == 6 ? PI / 2 : -PI / 2) : TAU * (i + 0.5f) / 6, up = ease((t - 0.5f - 0.7f * (i % 6)) / 6.5f) * (1 - smooth((t - 37 - 0.6f * (i % 6)) / 9)); if (up <= 0.01f) continue;
            float yaw = at + (high ? 0 : 2.4f * (1 - up)), jolt = t > BLOW ? 0.16f * (float) Math.exp(-(t - BLOW) * 0.35f) * cos((t - BLOW) * 1.9f) : 0.02f * press * sin(t * 6.1f + i * 2), s = high ? 0.62f * up : 1.0f, r = high ? 0.40f : 1.50f - jolt, x = sin(at) * r, z = cos(at) * r - (high ? 0.12f : 0), y = high ? 1.32f : -1.95f * (1 - up);
            turn(yaw, 0, 0); put(m, ClockAModels.VENT, x, y, z, s, 0.10f * press, EMBER);
            float open = t < BLOW ? 0.05f + press * 0.30f * Math.abs(sin(t * 2.3f + i * 1.7f)) : mix(0.35f, 2.05f + 0.10f * sin(t * 3 + i), ease((t - BLOW) / 1.6f)) * (1 - smooth((t - 30) / 5)), hx = x + (ux * 1.57f + fx * 0.90f) * s, hy = y + (uy * 1.57f + fy * 0.90f) * s, hz = z + (uz * 1.57f + fz * 0.90f) * s, dx = fx, dz = fz, mx = x + (ux * 1.16f + fx * 0.85f) * s, my = y + 1.16f * s, mz = z + (uz * 1.16f + fz * 0.85f) * s;
            turn(yaw, 0, 0); float cu = cos(open), su = sin(open), qx = ux * cu - fx * su, qy = uy * cu - fy * su, qz = uz * cu - fz * su; fx = fx * cu + ux * su; fy = fy * cu + uy * su; fz = fz * cu + uz * su; ux = qx; uy = qy; uz = qz; put(m, ClockAModels.FLAP, hx, hy, hz, s, 0, 0);
            // before: spurts past the rattling flap
            float leak = press * clamp((BLOW + 0.5f - t) * 2);
            if (leak > 0.05f) for (int k = 0; k < 2; k++) { float g = frac(t * 0.16f + k * 0.5f + i * 0.37f); steam(m, k + i, t, mx + dx * (0.1f + 0.7f * g), my - 0.1f + 0.35f * g, mz + dz * (0.1f + 0.7f * g), (0.14f + 0.34f * g) * (high ? 0.7f : 1), 0.95f * leak * (1 - g) * clamp(g * 8)); }
            // the blast, dense at the mouth, and the bank it feeds
            float blast = clamp((t - BLOW) * 1.6f) * (1 - smooth((t - 25) / 6));
            jet(m, t + i, mx, my, mz, dx, high ? 0.32f : -0.10f, dz, 0.30f * s, high ? 0.55f : 0.85f, high ? 1.9f : 2.3f, blast);
            for (int k = 0, n = m.some(high ? 4 : 6, 3); k < n; k++) {
                float born = BLOW - 0.4f + 0.85f * k, life = 20 + 5 * rnd(k, i), e = (t - born) / life; if (e <= 0 || e >= 1) continue;
                float o = ease(e * 1.15f), side = (rnd(k, i + 20) - 0.5f) * (0.5f + 1.9f * o), q = (high ? 0.9f : 0.75f) + (high ? 2.9f : 3.4f) * o * (0.62f + 0.38f * rnd(k, i + 30)), h = high ? my + 0.3f + 0.9f * o - 0.5f * o * o : mix(my, 0.35f + 1.0f * rnd(k, i + 40), clamp(o * 1.6f)) + 0.55f * e * e, half = (high ? 0.30f : 0.40f) + (0.75f + 0.35f * rnd(k, i + 50)) * o;
                steam(m, k + i, t, mx + dx * q + dz * side, h, mz + dz * q - dx * side, half, (1 - e * e) * clamp(e * 12) * clamp((49.5f - t) / 5));
            }
        }
    }

    // ------------------------------------------------------------------ Clock-Face Ram
    private static final float[] GROW = {1, 0, 0.30f, 4.5f, 0, 1, 29, 0, 1, 36.5f, 0, 0.28f};
    private static final float[] BUTT = {4, 0, 0, 6.2f, 0, -0.35f, 8, 1, 0.40f, 9.6f, 0, -0.18f, 12, 0, 0.06f, 15, 0, 0, 24, 0, 0, 27, 0, 0.12f, 30, 0, 0};
    /** The shield grows into a siege ram: a great clock dial with a bronze ram's head on a cart. The hands race, the wheels spark, it butts whatever stands in the lane, brakes in steam and is its shield again. */
    private static void ram(MagicMesh m, float t) {
        if (t < 1 || t >= 37) return;
        float g = key(t, GROW), k = clamp((g - 0.28f) / 0.72f), s = 0.90f * g, butt = key(t, BUTT), rush = span(t, 3, 6, 15, 26), jolt = t > 8 ? (float) Math.exp(-(t - 8) * 0.4f) * sin((t - 8) * 2.4f) : 0, x = 0.80f * (1 - k), y = 0.62f * (1 - k), z = mix(0.55f, 1.95f, k) + butt;
        float roll = 0.95f * (t < 4 ? 0 : t < 16 ? t - 4 : 12 + 11 * ease((t - 16) / 13) * 0.42f), bump = rush * 0.035f * Math.abs(sin(t * 1.9f)), pitch = -0.10f * butt * 2 + 0.06f * jolt;
        turn(0.5f * (1 - k), pitch, 0.03f * rush * sin(t * 1.3f)); y += bump; float hit = span(t, 7.4f, 8, 8.6f, 12);
        Props.thing(m, KIT_CLOCK, ClockAModels.RAM, x, y, z, ux, uy, uz, sx, sy, sz, s, -99, 99, 1, 0.30f * hit, GOLD, 0);
        // the hands race round behind the head; at the blow they stand on twelve
        float race = t < 8 ? -(8 - t) * (8 - t) * 0.42f : -(t - 8) * 0.55f * clamp((t - 10) / 5) * (1 - 0.4f * clamp((t - 20) / 10)), cx = ux, cy = uy, cz = uz, ax = sx, ay = sy, az = sz;
        for (int i = 0; i < 2; i++) { float a = i == 0 ? race : race / 12, c = cos(a), d = sin(a), o = (i == 0 ? 0.20f : 0.16f) * s; Props.thing(m, KIT_CLOCK, i == 0 ? ClockAModels.MINUTE : ClockAModels.HOUR, x + (cx * 1.52f) * s + fx * o, y + (cy * 1.52f) * s + fy * o, z + (cz * 1.52f) * s + fz * o, cx * c - ax * d, cy * c - ay * d, cz * c - az * d, ax * c + cx * d, ay * c + cy * d, az * c + cz * d, s * 1.05f, -99, 99, 1, 0, 0, 0); }
        for (int e = -1; e <= 1; e += 2) m.halo(x + (ax * e * 0.36f + cx * 1.66f + fx * 0.93f) * s, y + (ay * e * 0.36f + cy * 1.66f + fy * 0.93f) * s, z + (az * e * 0.36f + cz * 1.66f + fz * 0.93f) * s, -0.05f, 0.34f * s, alpha(AMBER, (0.45f + 0.5f * hit) * k));
        // four wheels
        float px = x, pz = z, py = y;
        for (int i = 0; i < 4; i++) { int e = i % 2 == 0 ? 1 : -1; float wz = i < 2 ? -0.10f : -0.90f, c = cos(roll), d = sin(roll), wx = px + (ax * e * 1.46f + fx * wz) * s, wy = Math.max(0.52f * s, py + 0.52f * s), w = pz + (az * e * 1.46f + fz * wz) * s; Props.thing(m, KIT_CLOCK, ClockAModels.CARTWHEEL, wx, wy, w, 0, c, d, 1, 0, 0, s, -99, 99, 1, 0, 0, 0); }
        // sparks and earth from the wheels, all of it goes backwards
        for (int q = -1; q <= 1; q += 2) {
            float wx = q * 1.46f * s;
            if (k > 0.8f) for (int i = 0, n = m.some(6, 3); i < n; i++) { float e = frac(t * 0.17f + i / (float) n + 0.3f * q); float on = rush * (1 - e); m.streak(SPARK, true, wx + q * 0.35f * e, 0.08f + 0.85f * e * (1 - e) * (0.5f + rnd(i, 7)), z - 0.3f - 2.6f * e, q * 0.06f, 0.10f - 0.25f * e, -0.50f, 0.10f * on + 0.02f, alpha(EMBER, 0.3f * on), alpha(i % 2 == 0 ? CREAM : GOLD, on)); }
            for (int i = 0, n = m.some(8, 4); i < n; i++) { float e = frac(t * 0.09f + i / (float) n); dust(m, i, t, wx + q * 0.4f * e, 0.15f + 0.5f * e, z - 0.6f - 3.6f * e, 0.24f + 0.62f * e, blend(DUST, EARTH, 0.5f * rnd(i, 8)), 0.95f * rush * (1 - e) * clamp(e * 7)); }
            // the wind of it: two broad bands that peel off the dial's rim
            for (int h = 0; h < 2; h++) {
                float Y = 0.75f + 1.45f * h, len = 4.6f * rush;
                for (int b = 0; b < 2; b++) { for (int i = 0; i <= 7; i++) { float f = i / 7f; m.point(q * (1.28f + 0.35f * f) * s, Y + 0.16f * sin(f * 6 - t * 0.9f + h) * f, z - 0.1f - len * f, (b == 0 ? 0.24f : 0.13f) * (1 - f * 0.7f), alpha(b == 0 ? RUST : GOLD, (b == 0 ? 0.55f : 0.9f) * rush * (1 - f) * clamp(f * 6))); } m.ribbon(RIBBON, b == 1, 1.2f, -t * 0.22f); }
            }
        }
        // the blow: the horns bite, dust and broken light are thrown to both sides
        float e = (t - 7.8f) / 9, Z = 1.95f + 0.40f + 1.42f * 0.90f;
        if (e > 0 && e < 1) {
            m.light(0, 1.45f, Z, 1.35f, GOLD, 0.95f * (1 - clamp(e * 2.6f)));
            sparks(m, m.some(22, 10), 12, 0, 1.4f, Z, 0, 0.1f, 0.35f, 2.6f, e);
            for (int q = -1; q <= 1; q += 2) for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = 0.25f + 1.25f * i / n, o = ease(e); dust(m, i, t, q * sin(a) * (0.5f + 2.3f * o), 0.35f + 1.0f * rnd(i, 14) * (0.5f + o), Z - 0.25f + cos(a) * 1.1f * o, 0.35f + 0.65f * o, blend(DUST, STEAM, 0.35f * rnd(i, 15)), (1 - e) * clamp(e * 9)); }
            for (int i = 0; i < 10; i++) { float a = PI * (i + 0.5f) / 10 - PI / 2 + 0.2f * (rnd(i, 16) - 0.5f), o = ease(e), r = 0.5f + 1.5f * o, c = sin(a), d = 0.35f * cos(i * 2.4f), l = 0.75f * (1 - e), h = 0.75f * cos(a * 2 + i) + d; ray(m, c * r, 1.4f + h * r * 0.75f, Z + 0.25f * o - 0.15f * r, c * l * 1.7f, h * l * 1.3f, -0.4f * l, 0.10f, 1 - e); }
        }
        // it brakes: the boiler lets go of what is left
        for (int q = -1; q <= 1; q += 2) for (int i = 0, n = m.some(6, 3); i < n; i++) { float h = (t - 21 - 0.8f * i) / 12; if (h > 0 && h < 1) steam(m, i, t, q * (1.1f + 0.9f * h + 0.2f * rnd(i, 17)), 0.4f + 0.9f * h, 1.3f - 0.8f * rnd(i, 18) - 0.8f * h, 0.20f + 0.45f * h, 0.85f * (1 - h) * clamp(h * 8)); }
    }

    // ------------------------------------------------------------------ Gear Barrage
    private static final float[] FOES = {-4.2f, 9.5f, -1.4f, 12, 1.6f, 10.5f, 4.4f, 12.5f}, AHEAD = {-2.4f, 9, -0.8f, 10.5f, 0.8f, 9.5f, 2.4f, 10.8f};
    /** Where each gear springs out of the golem, where it hangs, and how big it is. */
    private static final float[] JOINT = {-0.50f, 1.50f, 0, 0, 1.10f, -0.45f, -0.55f, 0.95f, 0.1f, 0.50f, 1.50f, 0}, HANG = {-2.15f, 2.45f, 0.35f, -0.85f, 3.75f, 0.2f, 0.95f, 3.65f, 0.2f, 2.25f, 2.40f, 0.35f}, BIG = {1.55f, 1.65f, 1.60f, 1.55f};
    /** Four gears of four kinds jump out of its joints, hang and spin up until they whistle; one after the other drops to the ground, rolls, bounces and bites into a foe. */
    private static void barrage(MagicMesh m, float t) {
        int own = m.places < 0 ? 1 : m.places == 0 ? 2 : 0;
        for (int i = 0; i < 4; i++) {
            float hit = 14 + 4 * i, go = hit - 7.5f, X, Y, Z;
            if (own > 0) { float[] f = own == 1 ? FOES : AHEAD; X = f[i * 2]; Y = 0; Z = f[i * 2 + 1]; } else { int j = i % m.places; X = m.place[j * 3]; Y = m.place[j * 3 + 1]; Z = m.place[j * 3 + 2]; }
            float hx = HANG[i * 3], hy = HANG[i * 3 + 1], hz = HANG[i * 3 + 2], len = (float) Math.sqrt((X - hx) * (X - hx) + (Z - hz) * (Z - hz)), yaw = (float) Math.atan2(X - hx, Z - hz), stop = Math.max(0.3f, 1 - 0.75f / Math.max(1, len)), size = BIG[i], R = 0.62f * size, out = ease((t - 0.6f * i) / 5.5f), end = clamp((t - hit - 9 - 0.4f * i) / 9);
            if (out <= 0 || end >= 1) continue;
            float x, y, z, spin, face, lay = 0, fast = 0.95f;
            if (t < go) {                                                             // out of the joint in a leap, then it hangs and spins up
                float w = clamp((t - 0.6f * i) / (go - 0.6f * i)), q = sin(PI * clamp(out)) * 0.45f; x = mix(JOINT[i * 3], hx, out); y = mix(JOINT[i * 3 + 1], hy, out) + q + 0.04f * sin(t * 1.7f + i); z = mix(JOINT[i * 3 + 2], hz, out); spin = 0.6f * (t - 0.6f * i) * (0.25f + 0.75f * w); face = yaw + (i < 2 ? 0.95f : -0.95f) * (1 - smooth((t - go + 2) / 2)); fast *= w;
            } else if (t < hit) {
                float f = (t - go) / (hit - go), p = f * f * (1.6f - 0.6f * f) * stop; x = mix(hx, X, p); z = mix(hz, Z, p); float b = f < 0.38f ? hy - (hy - R) * (f / 0.38f) * (f / 0.38f) : f < 0.70f ? R + 0.85f * 4 * ((f - 0.38f) / 0.32f) * (1 - (f - 0.38f) / 0.32f) : R + (0.45f + 0.4f) * (f - 0.70f) / 0.30f; y = b + Y * f; spin = 0.6f * (go - 0.6f * i) + len * p / R; face = yaw;
                for (int k = 0; k < 2; k++) { float b2 = k == 0 ? 0.38f : 0.70f, e = (f - b2) * (hit - go) / 5, g = b2 * b2 * (1.6f - 0.6f * b2) * stop; if (e > 0 && e < 1) { m.light(mix(hx, X, g), Y + 0.12f, mix(hz, Z, g), 0.7f, AMBER, 0.9f * (1 - e)); sparks(m, 8, 7 + i * 5 + k, mix(hx, X, g), Y + 0.1f, mix(hz, Z, g), sin(yaw) * 0.5f, 0.5f, cos(yaw) * 0.5f, 1.3f, e); } }
                for (int b2 = 0; b2 < 2; b2++) { for (int j = 0; j <= 6; j++) { float g = clamp(f - 0.17f * j / 6f), p2 = g * g * (1.6f - 0.6f * g) * stop, by = g < 0.38f ? hy - (hy - R) * (g / 0.38f) * (g / 0.38f) : g < 0.70f ? R + 3.4f * ((g - 0.38f) / 0.32f) * (1 - (g - 0.38f) / 0.32f) : R + 0.85f * (g - 0.70f) / 0.30f; m.point(mix(hx, X, p2), by + Y * g, mix(hz, Z, p2), (b2 == 0 ? 0.50f : 0.26f) * R * (1.1f - j / 6f), alpha(b2 == 0 ? RUST : GOLD, (b2 == 0 ? 0.55f : 0.85f) * (1 - j / 6f))); } m.ribbon(RIBBON, b2 == 1, 1, -t * 0.3f); }
            } else {                                                                  // it bites, grinds, runs down, tips over
                float w = (t - hit) / 9; x = mix(hx, X, stop); z = mix(hz, Z, stop); y = Y + mix(R + 0.85f, R, smooth((w - 0.5f) * 1.6f)); spin = 0.6f * (go - 0.6f * i) + len * stop / R + 5.5f * ease(w * 0.8f); face = yaw; fast *= 1 - clamp(w); lay = 1.45f * end * end * (i % 2 == 0 ? 1 : -1); y = mix(y, 0.12f, end * end);
                float shake = (1 - clamp(w)) * 0.05f; x += shake * sin(t * 7.1f); y += shake * sin(t * 8.7f);
                if (w < 1) { float bx = x + sin(yaw) * R, bz = z + cos(yaw) * R; for (int k = 0; k < 5; k++) { float a = -0.35f + k * 0.42f, q = 0.3f + 0.9f * ease(w * 1.6f), l = 0.8f * (1 - clamp(w * 1.6f)); ray(m, bx + cos(yaw) * (k % 2 - 0.5f) * 0.6f * q - sin(yaw) * cos(a) * q, y + sin(a + 0.4f) * q, bz - sin(yaw) * (k % 2 - 0.5f) * 0.6f * q - cos(yaw) * cos(a) * q, -sin(yaw) * cos(a) * l, sin(a + 0.4f) * l, -cos(yaw) * cos(a) * l, 0.14f, 1 - clamp(w * 1.6f)); } m.light(bx, y, bz, 0.75f + 0.6f * clamp(1 - w * 5), GOLD, 0.95f * (1 - w)); for (int k = 0; k < 2; k++) sparks(m, m.some(12, 5), 20 + i * 3 + k * 40, bx, y, bz, -sin(yaw) * 0.5f, 0.75f, -cos(yaw) * 0.5f, 3.0f, k == 0 ? w * 1.25f : frac(w * 2.2f + 0.4f) * (w < 0.8f ? 1 : 0)); }
            }
            // stands on its edge and looks along the way: its axis lies across
            turn(face + PI / 2, 0, 0); float bx = sx, by = sy, bz = sz;
            if (lay != 0) { float c = cos(lay), d = sin(lay), ox = fx, oz = fz; fx = ox * c; fy = d; fz = oz * c; ux = -ox * d; uy = c; uz = -oz * d; sx = bx; sy = by; sz = bz; }
            float c = cos(-spin), d = sin(-spin), kx = ux, ky = uy, kz = uz, s = size * (0.25f + 0.75f * clamp(out * 1.3f)) * (1 - smooth((end - 0.6f) / 0.4f)), qx = sx, qy = sy, qz = sz;
            // front of the turned frame is -side of the way, so rolling forward is a turn the other way round
            Props.thing(m, KIT_CLOCK, i == 0 ? ClockAModels.GEAR_A : i == 1 ? ClockAModels.GEAR_B : i == 2 ? ClockAModels.GEAR_C : ClockAModels.GEAR_D, x, y, z, kx * c - qx * d, ky * c - qy * d, kz * c - qz * d, qx * c + kx * d, qy * c + ky * d, qz * c + kz * d, s, -99, 99, 1, 0.22f * fast * clamp((t - go) / 2 + 0.6f), AMBER, 0);
            if (t < hit + 6) whir(m, x, y, z, 0.70f * s, spin * 1.1f, 3, 0.10f, alpha(GOLD, 0.9f * fast * fast));
            if (t > go + 2 && t < hit + 2) for (int k = 0; k < 4; k++) { float e = frac(t * 0.13f + k * 0.25f), q = clamp((t - go - 2 - e * 4) / (hit - go)) * stop; if (q > 0.05f) dust(m, k, t, mix(hx, X, q), 0.12f + 0.35f * e, mix(hz, Z, q), 0.18f + 0.35f * e, DUST, 0.7f * (1 - e)); }
            if (out < 1) { float e = clamp((t - 0.6f * i) / 6); for (int k = 0; k < 3; k++) steam(m, k + i, t, JOINT[i * 3] * (1.3f + 0.7f * e) + 0.25f * (rnd(k, i) - 0.5f), JOINT[i * 3 + 1] + 0.4f * e + 0.2f * (rnd(k, i + 5) - 0.5f), JOINT[i * 3 + 2] + 0.2f * (rnd(k, i + 9) - 0.5f), 0.12f + 0.25f * e, 0.85f * (1 - e)); }
        }
    }

    // ------------------------------------------------------------------ Overclock
    private static final float[] FRIENDS = {3.2f, 1.6f, -3.2f, 1.2f, 0.6f, 4.2f};
    /** How far the train has run at a moment: it starts lazily, doubles again and again, races, and is let run down. */
    private static float run(float t) { float a = Math.min(t, 24), o = 0.02f * a + 0.00062f * a * a * a; if (t > 24) { float v = 0.02f + 0.00186f * 576, b = Math.min(t, 50) - 24; o += v * b; if (t > 50) { float d = Math.min(12, t - 50); o += v * (d - d * d / 24); } } return o; }
    /** Its housing opens like a watch: a frame with the great wheel and two pinions behind it, two doors with the escapement and the balance wheel. They run faster and faster until they glow; keys of the same brass wind up every ally. */
    private static void overclock(MagicMesh m, float t) {
        if (t >= 61.5f) return;
        final float S = 1.22f, BZ = -0.95f;
        float up = ease(t / 6), away = smooth((t - 53) / 8), s = S * up * (1 - away), open = ease((t - 4) / 7) * (1 - smooth((t - 50) / 7)), run = run(t), heat = 0.42f * smooth((t - 12) / 9) * (1 - smooth((t - 44) / 9)), tremble = heat * 0.03f * sin(t * 5.1f), y0 = 0.02f; if (s < 0.02f) return;
        turn(0, 0, 0); put(m, ClockAModels.HOUSING, tremble, y0, BZ, s, 0.4f * heat, AMBER);
        float gx = 0, gy = y0 + 2.12f * s, r = 0.915f + 0.475f, pg = run * 2;                          // 18 teeth drive 9: twice as fast, the other way round
        gear(m, ClockAModels.GREAT, gx + tremble, gy, BZ, 0, run, s, heat);
        for (int e = -1; e <= 1; e += 2) { float a = e > 0 ? -0.95f : PI + 0.95f, x = gx + cos(a) * r * s * 0.99f, y = gy + sin(a) * r * s * 0.99f; gear(m, ClockAModels.PINION, x, y, BZ, 0, mesh(a, run, 18, 9), s, heat); }
        // the doors: from flat behind the frame out to both sides, their inner side to the front
        for (int e = -1; e <= 1; e += 2) {
            float b = mix(-1.45f, 0.62f, open), dx = e * cos(b), dz = sin(b), hx = e * 1.36f * s, ds = s * 0.98f, w = 1.24f * ds; sx = e * dx > 0 && e < 0 ? -dx : dx; sx = e > 0 ? dx : -dx; sy = 0; sz = e > 0 ? dz : -dz; ux = 0; uy = 1; uz = 0; fx = -sz; fy = 0; fz = sx;
            float ox = hx + (e > 0 ? 0 : dx * w), oz = BZ + (e > 0 ? 0 : dz * w), mx = hx + dx * w * 0.5f, mz = BZ + dz * w * 0.5f, yaw = (float) Math.atan2(fx, fz); put(m, ClockAModels.DOOR, ox, y0, oz, ds, 0.4f * heat, AMBER);
            if (open < 0.05f) continue;
            if (e < 0) {                                                                // the balance swings to and fro, a pinion under it
                float q = 1.9f * sin(run * 1.4f); gear(m, ClockAModels.BALANCE, mx, y0 + 1.58f * s, mz, yaw, q, s * 0.98f, heat); gear(m, ClockAModels.PINION, mx, y0 + 0.62f * s, mz, yaw, -run * 2 + 0.3f, s * 0.80f, heat);
            } else {                                                                    // the escape wheel goes tooth by tooth, its anchor rocks over it
                float q = tick(run * 12 / TAU) * TAU / 12; gear(m, ClockAModels.ESCAPE, mx, y0 + 1.10f * s, mz, yaw, -q, s * 1.02f, heat); gear(m, ClockAModels.ANCHOR, mx, y0 + 1.86f * s, mz, yaw, 0.17f * sin(run * 12), s * 1.05f, heat);
            }
        }
        // speed: light drawn off the teeth, heat that rises, steam from the hinges
        float glow = heat / 0.42f; turn(0, 0, 0); whir(m, gx, gy, BZ + 0.12f, 1.06f * s, run, 3, 0.17f, alpha(AMBER, 0.95f * glow)); whir(m, gx, gy, BZ - 0.12f, 0.72f * s, run + 0.5f, 2, 0.11f, alpha(EMBER, 0.8f * glow)); m.halo(gx, gy, BZ, 0.7f, 2.3f * s, alpha(EMBER, 0.42f * glow));
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float e = frac(t * 0.055f + i / (float) n), a = rnd(i, 1) * PI, x = cos(a) * 1.35f * s, y = gy + sin(a) * 1.0f * s; m.streak(SOFT, true, x + 0.1f * sin(t * 0.3f + i), y + 1.4f * e, BZ + 0.3f * (rnd(i, 2) - 0.5f), 0, 0.32f, 0, 0.09f, alpha(EMBER, 0.6f * glow * sin(PI * e)), alpha(GOLD, 0.9f * glow * sin(PI * e))); }
        for (int e = -1; e <= 1; e += 2) { float a = e > 0 ? -0.95f : PI + 0.95f; if (glow > 0.2f) sparks(m, 4, 40 + e + (int) (t / 4) % 5, gx + cos(a) * 1.10f * s, gy + sin(a) * 1.10f * s, BZ + 0.1f, e * 0.5f, 0.2f, 0.6f, 0.9f, frac(t / 4)); }
        for (int q = -1; q <= 1; q += 2) for (int i = 0, n = m.some(4, 3); i < n; i++) { float e = frac(t * 0.05f + i / (float) n + 0.1f * q), on = span(t, 3, 6, 46, 54); steam(m, i, t, q * (1.40f + 1.0f * e) * S, 0.4f + 0.55f * e + 0.3f * rnd(i, 4), BZ - 0.4f - 0.8f * e, 0.18f + 0.45f * e, 0.8f * on * (1 - e) * clamp(e * 8)); }
        // the beat goes over: a key flies to every ally, clicks on at 20 and turns with every tooth
        int n = m.places < 0 ? 3 : Math.min(4, m.places);
        for (int i = 0; i < n; i++) {
            float X = m.places < 0 ? FRIENDS[i * 2] : m.place[i * 3], Y = m.places < 0 ? 0 : m.place[i * 3 + 1], Z = m.places < 0 ? FRIENDS[i * 2 + 1] : m.place[i * 3 + 2], f = smooth((t - 11) / 9), end = smooth((t - 54) / 6); if (f <= 0 || end >= 1) continue;
            float bx = X, by = Y + 1.18f, bz = Z - 0.34f, qx = mix(0, bx, f), qy = mix(gy, by, f) + 1.5f * 4 * f * (1 - f) * 0.6f, qz = mix(BZ, bz - 0.6f * (1 - clamp((t - 18.5f) / 1.5f)), f), on = clamp((t - 11) / 3) * (1 - end), wind = tick(Math.max(0, t - 20) * 0.42f) * PI / 4 + (1 - f) * 7;
            turn(PI, 0, wind); level(); put(m, ClockAModels.KEY, qx, qy, qz, 1.18f * on, 0.55f * span(t, 18.5f, 20, 21, 26) + 0.25f * glow, AMBER);
            if (f < 1) { for (int j = 0; j <= 7; j++) { float g = f * (1 - 0.45f * j / 7f); m.point(mix(0, bx, g), mix(gy, by, g) + 3.6f * g * (1 - g), mix(BZ, bz, g), 0.17f * sin(PI * clamp((j + 0.4f) / 7.4f)), alpha(blend(CREAM, AMBER, j / 7f), 0.9f * on * (1 - j / 7f))); } m.ribbon(RIBBON, true, 1, -t * 0.2f); }
            float c = t - 20; if (c > 0 && c < 7) { m.light(bx, by, bz - 0.35f, 0.75f, AMBER, 0.95f * (1 - c / 7)); sparks(m, 5, 60 + i, bx, by, bz - 0.2f, 0, 0.2f, -0.6f, 0.9f, c / 7); }
            float strong = span(t, 20, 24, 48, 56);                                     // strength: warm light climbs up the ally from the ground
            if (strong > 0.05f) { m.halo(X, Y + 0.9f, Z, 0.4f, 1.15f, alpha(AMBER, 0.38f * strong)); for (int k = 0; k < 4; k++) { float e = frac(t * 0.045f + k / 4f), a = k * 2.4f + i, w = 0.50f + 0.12f * (k % 2); m.streak(SOFT, true, X + cos(a) * w, Y + 0.25f + 1.5f * e, Z + sin(a) * w, 0, 0.34f, 0, 0.10f, alpha(AMBER, 0.6f * strong * sin(PI * e)), alpha(GOLD, strong * sin(PI * e))); } }
        }
    }
    /** A wheel of a train in a plate that looks to {@code yaw}: {@code spin} counted from its side to its upper side. */
    private static void gear(MagicMesh m, Props.Model d, float x, float y, float z, float yaw, float spin, float scale, float hot) {
        float c = cos(spin), s = sin(spin), a = cos(yaw), b = -sin(yaw); Props.thing(m, KIT_CLOCK, d, x, y, z, -a * s, c, -b * s, a * c, s, b * c, scale, -99, 99, 1, hot, AMBER, 0);
    }
    /** How far a wheel of {@code n2} teeth must be turned to sit tooth in gap with one of {@code n1} that is turned by {@code spin}, when it lies from it in the direction {@code a}. */
    private static float mesh(float a, float spin, int n1, int n2) { return ((a - spin) * n1 - PI) / n2 + a + PI; }

    // ------------------------------------------------------------------ Titan's Descent
    private static final float TZ = 8, LAND = 34, TS = 0.86f;
    private static final float[] DROP = {8, 0, 8.6f, 24, 0, 8.6f, 27.5f, 0, 9.5f, LAND, 1, -0.30f, 35.2f, 0, 0.05f, 37, 0, -0.22f, 63, 0, -0.22f, 66, 0, -0.45f, 80.5f, 0, -12.8f};
    /** Its clock sigil draws itself on the marked ground and a shadow gathers in it. High above, the tower comes out of the steam from the spire down. It hangs, ticks to twelve, falls and slams in upright: the dials crack, the bell clangs, stones and gears fly. Then it sinks away. */
    private static void tower(MagicMesh m, float t) {
        if (t >= 82) return;
        m.hold(TZ);
        float cut = smooth(t / 21), broken = clamp((t - LAND) / 13), y = key(t, DROP), out = smooth((t - 8) / 15), beat = 0.85f + 0.15f * sin(t * 0.5f), near = clamp((t - 27.5f) / 6.5f), boom = t - LAND;
        // the sigil and the shadow in it
        float dark = 0.80f * smooth((t - 9) / 14) * (1 - smooth((t - 70) / 10)); 
        m.sign(SOFT, false, 0, 0.03f, TZ, 0, -1, 0, 3.8f + 1.0f * smooth((t - 9) / 15) + 1.2f * near, 0.4f, alpha(0xFF08060A, dark * 1.2f));
        if (cut > 0 && broken < 1) { m.sign(SIGN_CLOCK, false, 0, 0.045f, TZ, 0, -1, 0, 6.25f, PI, alpha(RUST, 0.75f * smooth((t - 24) / 4) * (1 - broken))); m.sigil(SIGN_CLOCK, 0, 0.07f, TZ, 0, -1, 0, 6.2f, 0.022f * Math.min(0, t - 25), -0.012f, cut, broken, alpha(blend(AMBER, CREAM, 0.6f * near), beat), alpha(blend(GOLD, CREAM, 0.3f + 0.5f * near), beat)); }
        if (t < 8) { m.hold(-1); return; }
        // the tower: built from the spire down out of a bank of steam that thins away under it
        float sway = 0.018f * sin(t * 0.8f) * out * (1 - near), jolt = boom > 0 ? (float) Math.exp(-boom * 0.28f) * sin(boom * 2.1f) : 0, lean = sway + 0.030f * jolt + (boom > 0 ? 0.028f * smooth(boom / 6) : 0) + 0.05f * smooth((t - 66) / 14), yaw = 0.42f, high = 14.5f, from = high * (1 - out) - 0.01f, hot = 0.22f * near * (1 - clamp(boom / 5)), top = y + high * TS;
        if (top > 0 && y < 9.6f) {
            turn(yaw, 0, lean); float cutLow = Math.max(from, -y / TS - 0.3f); Props.thing(m, KIT_CLOCK, ClockAModels.TOWER, 0, y, TZ, ux, uy, uz, sx, sy, sz, TS, cutLow, 99, 1, hot, AMBER, 0);
            float ring = t < LAND ? 0.05f * sin(t * 0.5f) : 0.62f * (float) Math.exp(-boom * 0.055f) * sin(boom * 0.62f), by = 8.95f; float px = ux, py = uy, pz = uz, ax = sx, ay = sy, az = sz, gx = fx, gy = fy, gz = fz;
            if (from < 7.8f && y + 9 * TS > 0) { float c = cos(ring), s = sin(ring); Props.thing(m, KIT_CLOCK, ClockAModels.BELL, px * by * TS - (px * c - ax * s) * 1.08f * TS * 1.15f, y + py * by * TS - (py * c - ay * s) * 1.08f * TS * 1.15f, TZ + pz * by * TS - (pz * c - az * s) * 1.08f * TS * 1.15f, px * c - ax * s, py * c - ay * s, pz * c - az * s, ax * c + px * s, ay * c + py * s, az * c + pz * s, TS * 1.15f, -99, 99, 1, 0.35f * clamp(1 - Math.abs(boom - 2) / 6), GOLD, 0); }
            // four dials: the hands run to twelve and stand there when it lands; then the glass is cracked
            if (from < 4.4f && y + 6.5f * TS > 0) for (int q = 0; q < 4; q++) {
                float a = q * PI / 2, c = cos(a), s = sin(a), nx = gx * c + ax * s, ny = gy * c + ay * s, nz = gz * c + az * s, tx = ax * c - gx * s, ty = ay * c - gy * s, tz = az * c - gz * s, x = px * 5.44f * TS + nx * 1.70f * TS, h = y + py * 5.44f * TS + ny * 1.70f * TS, z = TZ + pz * 5.44f * TS + nz * 1.70f * TS; if ((m.eye(0) - x) * nx + (m.eye(1) - h) * ny + (m.eye(2) - z) * nz <= 0) continue;
                float w = t < LAND ? tick((LAND - t) * 0.8f) * TAU / 24 : 0;
                for (int k = 0; k < 2; k++) { float g = k == 0 ? -w : -w * 0.35f, u = cos(g), v = sin(g), o = 0.05f + 0.04f * (1 - k); Props.thing(m, KIT_CLOCK, k == 0 ? ClockAModels.MINUTE : ClockAModels.HOUR, x + nx * o, h + ny * o, z + nz * o, px * u - tx * v, py * u - ty * v, pz * u - tz * v, tx * u + px * v, ty * u + py * v, tz * u + pz * v, TS * 0.98f, -99, 99, 1, 0, 0, 0); }
                float lit = span(t, 26, LAND, LAND + 6, 52); m.halo(x + nx * 0.3f, h, z + nz * 0.3f, 0, 1.9f * TS, alpha(AMBER, 0.45f * lit));
                if (boom > 0) { float k = ease(boom / 2.5f), half = 1.12f * TS * k; crack(m, x + nx * 0.03f, h + ny * 0.03f, z + nz * 0.03f, tx, ty, tz, px, py, pz, half, q * 1.3f, SHADE); }
            }
        }
        float veil = span(t, 7, 11, 21, 27); for (int i = 0, n = m.some(20, 10); i < n && veil > 0.03f; i++) { float a = i * 2.4f + t * 0.02f, q = 0.5f + 2.3f * (float) Math.sqrt((i + 0.5f) / n), h = 8.6f + from * TS + 0.5f * sin(i * 1.7f + t * 0.1f); steam(m, i, t, cos(a) * q, h, TZ + sin(a) * q, 0.75f + 0.55f * rnd(i, 3), 0.85f * veil); }
        for (int i = 0, n = m.some(9, 5); i < n && near > 0 && t < LAND + 1.5f; i++) {     // the air it tears down with it
            float a = TAU * i / n + 0.4f, c = cos(a), s = sin(a), q = 2.15f + 0.3f * rnd(i, 5); for (int b = 0; b < 2; b++) { for (int j = 0; j <= 4; j++) { float f = j / 4f; m.point(c * (q + 0.35f * f), Math.max(0.1f, y + 0.6f) + (2 + 6 * near) * f, TZ + s * (q + 0.35f * f), (b == 0 ? 0.26f : 0.13f) * (1 - f * 0.7f), alpha(b == 0 ? RUST : GOLD, (b == 0 ? 0.5f : 0.9f) * near * (1 - f))); } m.ribbon(RIBBON, b == 1, 1.2f, t * 0.3f); }
        }
        if (boom > 0) slam(m, t, boom);
        float sink = clamp((t - 64) / 17);                                                // it goes under in rolling dust
        for (int i = 0, n = m.some(16, 8); i < n && sink > 0 && sink < 1; i++) { float e = frac(t * 0.07f + i * 0.618f), a = i * 2.4f, q = 2.0f + 1.5f * e; dust(m, i, t, cos(a) * q, 0.25f + 0.7f * e, TZ + sin(a) * q, 0.45f + 0.6f * e, blend(DUST, EARTH, 0.6f * rnd(i, 6)), 0.9f * sin(PI * sink) * (1 - e) * clamp(e * 7)); }
        m.hold(-1);
    }
    /** A star of cracks that lies in a surface: side and up of it are given. */
    private static void crack(MagicMesh m, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, float half, float turn, int argb) {
        float c = cos(turn) * half, s = sin(turn) * half;
        for (int k = 0; k < 4; k++) { float u = k % 2 == 0 ? -1 : 1, v = k < 2 ? -1 : 1, p = u * c - v * s, q = u * s + v * c; m.node(x + ax * p + bx * q, y + ay * p + by * q, z + az * p + bz * q, 0.5f + 0.5f * u, 0.5f - 0.5f * v, argb); }
        m.net(CRACK, false, 2);
    }
    /** The moment the tower stands: light in the torn ground, a wall of dust, stones, gears, and the voice of the bell. */
    private static void slam(MagicMesh m, float t, float boom) {
        float k = ease(boom / 3), burn = 1 - smooth((boom - 3) / 22);
        if (boom < 40) { float on = 1 - smooth((boom - 26) / 13); for (int i = 0; i < 2; i++) { m.sign(CRACK, false, 0, 0.06f + 0.01f * i, TZ, 0, -1, 0, (i == 0 ? 7.2f : 5.2f) * k, 0.5f + i * 1.1f, alpha(SHADE, on)); m.sign(CRACK, true, 0, 0.08f + 0.01f * i, TZ, 0, -1, 0, (i == 0 ? 7.2f : 5.2f) * k, 0.5f + i * 1.1f, alpha(AMBER, burn)); } }
        m.light(0, 0.6f, TZ, 4.2f, GOLD, 0.7f * (1 - clamp(boom / 4)));
        float e = clamp(boom / 20);
        for (int i = 0, n = m.some(44, 18); i < n && e < 1; i++) { float a = TAU * i / n + 0.3f * rnd(i, 7), o = ease(e), q = 2.3f + 4.9f * o * (0.75f + 0.3f * rnd(i, 8)); dust(m, i, t, cos(a) * q, 0.35f + 1.5f * rnd(i, 9) * sin(PI * clamp(e * 0.9f + 0.1f)), TZ + sin(a) * q, 0.75f + 1.25f * o, blend(DUST, EARTH, 0.6f * rnd(i, 10)), (1 - e) * clamp(boom * 1.2f)); }
        rubble(m, 4, 0, 0, TZ, 1.9f, 5.2f, 1.7f, 1.5f, 14, boom / 17); rubble(m, 9, 0, 5.8f, TZ, 1.5f, 3.8f, 0.5f, 1.1f, 8, boom / 14);
        for (int i = 0; i < 5; i++) {                                                      // gears that burst out from behind the dials
            float g = clamp(boom / (18 + 2 * i)); if (g >= 1) break; float a = i * 1.257f + 0.5f, q = 1.7f + (3.6f + 1.5f * rnd(i, 11)) * g, h = 4.7f * (1 - g * g) + (1.4f + rnd(i, 12)) * 4 * g * (1 - g), s = clamp((1 - g) * 5) * clamp(boom); turn(a + g * 4, g * 7 * (i % 2 == 0 ? 1 : -1), g * 9);
            put(m, i == 0 ? ClockAModels.GEAR_A : i == 1 ? ClockAModels.GEAR_C : i == 2 ? ClockAModels.PINION : i == 3 ? ClockAModels.GEAR_B : ClockAModels.ESCAPE, cos(a) * q, Math.max(0.3f, h), TZ + sin(a) * q, 0.95f * s, 0, 0);
        }
        sparks(m, m.some(20, 10), 31, 0, 0.5f, TZ, 0, 0.5f, 0, 4.6f, boom / 13);
        for (int i = 0; i < 4; i++) {                                                      // every clang: light bursts out of the four openings of the belfry
            float g = (boom - 1.2f - 5.1f * i) / 5, on = (1 - g) * (1 - 0.18f * i), h = 8.0f * TS - 0.2f; if (g <= 0 || g >= 1) continue; m.halo(0, h, TZ, 0.6f, 3.4f + g, alpha(GOLD, 0.75f * on));
            for (int j = 0; j < 12; j++) { float a = 0.42f + (j / 3) * PI / 2 + (j % 3 - 1) * 0.30f, c = sin(a), d = cos(a), q = 1.35f + 1.3f * ease(g), l = 1.0f * (1 - 0.5f * g); ray(m, c * q, h + (j % 3 == 1 ? 0.25f : -0.05f) * q, TZ + d * q, c * l * 1.6f, (j % 3 == 1 ? 0.4f : -0.08f) * l, d * l * 1.6f, 0.17f, on); }
        }
    }

    // ------------------------------------------------------------------ Winding Wall
    /** Half of the wheels are big with twelve teeth, half small with eight; the line between two middles leans by TILT, which makes the ring of twelve close tooth in gap. */
    private static final float TILT = PI / 20, PITCH = 2.005f, RING = PITCH * cos(TILT) / (2 * sin(PI / 12)), HIGH = 1.40f, LOW = HIGH - PITCH * sin(TILT);
    /** How far the wall is wound at a moment: five clicks of the key, then locked; at the end it runs down backwards. */
    private static float wound(float t) { float step = TAU / 24; if (t < 9) return -5 * step; if (t < 20) return (Math.min(5, tick((t - 9) / 2.1f)) - 5) * step; if (t < 57) { float e = t - 20; return 0.05f * (float) Math.exp(-e * 0.6f) * sin(e * 2.6f); } float e = t - 57; return -0.012f * e * e; }
    /** Twelve great gears rise on edge round it and close to a wall; two keys wind them tight, click by click; they lock with a thud and hold; what runs against them is thrown back. At the end the wall runs down backwards and sinks. */
    private static void wall(MagicMesh m, float t) {
        if (t >= 75.5f) return;
        float spin = wound(t), lock = t - 20, flash = lock > 0 ? (float) Math.exp(-lock * 0.22f) : 0, winding = span(t, 8, 10, 18, 20.5f), hold = span(t, 18, 21, 56, 60);
        for (int i = 0; i < 12; i++) {
            boolean big = i % 2 == 0; float at = TAU * i / 12, c = cos(at), s = sin(at), n = ((i * 5) % 12) / 12f, up = ease((t - 0.5f - 3.5f * n) / 5.5f), down = smooth((t - 62 - 3 * n) / 9.5f), y = (big ? HIGH : LOW) - 3.0f * (1 - up) - 3.0f * down, x = s * RING, z = c * RING; if (up <= 0 || down >= 1) continue;
            float jolt = lock > 0 && lock < 8 ? 0.05f * flash * sin(lock * 3 + i) : 0, turn = big ? spin : mesh(-TILT, spin, 12, 8);
            gear(m, big ? ClockAModels.WALL_BIG : ClockAModels.WALL_SMALL, x, y + jolt, z, at, turn, 1, 0.40f * flash);
            // lamp light in the hubs while it holds
            float lamp = hold * (0.55f + 0.25f * sin(t * 0.22f - i * 0.52f)) + 0.5f * flash; m.halo(x, y, z, -0.30f, 0.62f, alpha(AMBER, clamp(lamp) * (1 - down)));
            if (t < 12) { float e = (t - 1 - 3.5f * n) / 9; if (e > 0 && e < 1) for (int k = 0; k < 2; k++) dust(m, k + i, t, x + c * (k - 0.5f) * 1.4f + s * 0.3f * e, 0.15f + 0.5f * e, z - s * (k - 0.5f) * 1.4f + c * 0.3f * e, 0.3f + 0.45f * e, blend(DUST, EARTH, 0.5f * rnd(i, k)), 0.75f * (1 - e) * clamp(e * 7)); }
            if (t > 62) { float e = frac(t * 0.08f + n); dust(m, i, t, x + s * 0.5f * e, 0.15f + 0.4f * e, z + c * 0.5f * e, 0.35f + 0.45f * e, DUST, 0.75f * span(t, 62, 65, 70, 75) * (1 - e) * clamp(e * 7)); }
            // where the teeth meet: they grind while it is wound, and flash when it locks
            float b = at + TAU / 24, qx = sin(b) * RING * cos(PI / 12), qz = cos(b) * RING * cos(PI / 12), qy = (HIGH + LOW) / 2;
            if (winding > 0.05f && up >= 0.98f) { float e = frac((t - 9) / 2.1f); if (t > 9 && t < 19.6f && i % 3 == (int) ((t - 9) / 2.1f) % 3) sparks(m, 5, i * 5 + (int) ((t - 9) / 2.1f), qx, qy, qz, sin(b) * 0.5f, 0.3f, cos(b) * 0.5f, 0.9f, e); }
            if (lock > 0 && lock < 9) { float e = lock / 9; m.light(qx, qy, qz, 0.85f, GOLD, 0.95f * (1 - e) * (1 - e)); sparks(m, m.some(5, 3), 70 + i, qx, qy, qz, sin(b) * 0.7f, 0.3f, cos(b) * 0.7f, 1.3f, e); }
        }
        // the two keys: they go in, wind, and stay in the lock until the wall runs down
        for (int k = 0; k < 2; k++) {
            float at = k == 0 ? TAU / 6 : TAU / 6 + PI, in = smooth((t - 5) / 3.5f), out = smooth((t - 63) / 5), s = 1.0f * clamp((t - 4) / 2.5f) * (1 - out), r = RING + 0.10f + 0.45f * (1 - in), x = sin(at) * r, z = cos(at) * r; if (s <= 0.02f) continue;
            float hit = t > 9 && t < 20 ? 1 - clamp(frac((t - 9) / 2.1f) * 2) : 0; turn(at, 0, PI / 2 - spin * 3); level(); put(m, ClockAModels.BIGKEY, x, HIGH, z, s, 0.30f * hit + 0.4f * flash, GOLD);
            if (hit > 0) m.light(x + sin(at) * 0.25f, HIGH, z + cos(at) * 0.25f, 0.8f, AMBER, 0.8f * hit);
        }
        // the thud: dust jumps out from under the whole wall, and a band of lamp light runs up through the wheels
        float e = lock / 13; for (int i = 0, n = m.some(34, 14); i < n && e > 0 && e < 1; i++) { float a = TAU * (i + rnd(i, 6)) / n, q = RING + 0.1f + 2.2f * ease(e) * (0.45f + 0.55f * rnd(i, 3)); dust(m, i, t, sin(a) * q, 0.2f + 0.7f * e * rnd(i, 4), cos(a) * q, 0.40f + (0.6f + 0.7f * rnd(i, 7)) * e, blend(DUST, STEAM, 0.3f * rnd(i, 5)), 0.9f * (1 - e) * clamp(e * 9)); }
        // foes rebound: the lit teeth throw the blow back out
        for (int k = 0; k < 4; k++) { float g = (t - 27 - 8 * k) / 9; if (g <= 0 || g >= 1) continue; float a = k * 2.3f + 0.6f, x = sin(a) * (RING + 0.25f), z = cos(a) * (RING + 0.25f), y = 1.3f; m.light(x, y, z, 0.95f, GOLD, 0.95f * (1 - clamp(g * 2.2f))); sparks(m, 9, 90 + k, x, y, z, sin(a) * 0.9f, 0.25f, cos(a) * 0.9f, 1.6f, g);
            for (int i = 0; i < 7; i++) { float w = (i - 3) * 0.33f, o = ease(g), q = 0.3f + 1.6f * o, l = 0.6f * (1 - g), dx = sin(a + w), dz = cos(a + w), h = 0.45f * sin(i * 2.4f); ray(m, x + dx * q, y + h * q, z + dz * q, dx * l * 1.6f, h * l * 1.6f, dz * l * 1.6f, 0.11f, 1 - g); } }
    }
}
