package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Ten attacks of the Starforge Artificer: smith's work done with stars. The things are real ({@link ArtificerModels}, from Blender: docs/owner/art/follower_rework/starforge_artificer/kit/make_kit.py), hot metal gets its colour from {@link #heat}.
 * {@link MagicMesh#SIGN_ARTIFICER} is a workshop drawing; only the great star opens with it. The poses are in starforge_artificer/effects/*.py. Render thread only, nothing is allocated while drawing.
 */
final class ArtificerMoves {
    private ArtificerMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("artificer_a_star_on_the_anvil", "artificer_the_bull_steps_down", "artificer_pour_the_night", "artificer_struck_while_hot", "artificer_lucky_iron", "artificer_the_quenching_trough", "artificer_drawn_wire", "artificer_pocket_observatory", "artificer_bellows_jump", "artificer_big_tongs");
    private static final int KIT = KIT_ARTIFICER, WHITE = 0xFFFFF7DC, PALE = 0xFFFFE28A, GOLD = 0xFFFFB428, ORANGE = 0xFFFF7A14, CHERRY = 0xFFD0301A, EMBER = 0xFF7A1C14, INK = 0xFF0A0E26, NIGHT = 0xFF17245A, BLUE = 0xFF2C4C9E, VIOLET = 0xFF54308C, PRINT = 0xFF1B357E;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);                                 // every one grows from nothing
        switch (move) {
            case "artificer_a_star_on_the_anvil" -> anvil(m, t);
            case "artificer_the_bull_steps_down" -> bull(m, t);
            case "artificer_pour_the_night" -> pour(m, t);
            case "artificer_struck_while_hot" -> strike(m, t);
            case "artificer_lucky_iron" -> lucky(m, t);
            case "artificer_the_quenching_trough" -> trough(m, t);
            case "artificer_drawn_wire" -> wire(m, t);
            case "artificer_pocket_observatory" -> dome(m, t);
            case "artificer_bellows_jump" -> bellows(m, t);
            case "artificer_big_tongs" -> tongs(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ tools
    /** The way a thing is turned: side, up and front. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** Yaw to their left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw), p = cos(roll), q = sin(roll); fx = b * c; fy = sin(pitch); fz = a * c;
        float vx = -fy * b, vy = fz * a + fx * b, vz = -fy * a; sx = a * p + vx * q; sy = vy * q; sz = -b * p + vz * q; ux = vx * p - a * q; uy = vy * p; uz = vz * p + b * q;
    }
    /** Its y axis along d, its front as near as can be to n. */
    private static void along(float dx, float dy, float dz, float nx, float ny, float nz) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); ux = dx / l; uy = dy / l; uz = dz / l;
        sx = uy * nz - uz * ny; sy = uz * nx - ux * nz; sz = ux * ny - uy * nx; l = Math.max(1e-5f, len(sx, sy, sz)); sx /= l; sy /= l; sz /= l;
        fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux;
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, -99, 99, 0, 0, 0); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float from, float to, float hot, int light, float gone) { if (scale > 0.01f) Props.thing(m, KIT, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, from, to, 1, hot, light, gone); }
    /** Glowing metal: 1 white-hot, 0.7 yellow, 0.5 orange, 0.3 cherry red, 0 cold and blue black. */
    private static int heat(float h) {
        h = clamp(h);
        return h > 0.8f ? blend(0xFFFFC83C, 0xFFFFF2B4, (h - 0.8f) * 5) : h > 0.55f ? blend(0xFFFF7E16, 0xFFFFC83C, (h - 0.55f) * 4) : h > 0.3f ? blend(0xFFC82A16, 0xFFFF7E16, (h - 0.3f) * 4) : blend(0xFF1C2856, 0xFFC82A16, h * h / 0.09f);
    }
    /** A thing made of the pale metal of the sheet, as hot as said. */
    private static void metal(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float h, float gone) { put(m, d, x, y, z, scale, -99, 99, mix(0.80f, 0.93f, clamp(h * 1.5f)), heat(h), gone); }

    private static float span(float t, float a, float b, float c, float d) { return MagicMesh.span(t, a, b, c, d); }
    /** Falls like something heavy: slow, then fast. */
    private static float drop(float x) { x = clamp(x); return x * x * x; }
    /** Swings in with a small overshoot. */
    private static float back(float x) { x = clamp(x) - 1; return 1 + 2.7f * x * x * x + 1.7f * x * x; }

    /** The rings given with {@link MagicMesh#ring}, in plain colours that melt into each other (the middle of the soft light has no edge). */
    private static void plain(MagicMesh m, boolean light, float x, float y, float z, float nx, float ny, float nz, int sides, int look) { m.turned(SOFT, light, x, y, z, nx, ny, nz, sides, 0, 0, 0.5f, 0.5f, 0, look); }
    /** A round star: white in the middle, then yellow, orange at the edge and a thin red one round it, so it stands out against any sky. {@code flat} 0..1 presses it like dough. */
    private static void sun(MagicMesh m, float t, float x, float y, float z, float r, float flat, float on) {
        if (r < 0.02f || on <= 0.02f) return;
        float dx = m.eye(0) - x, dy = m.eye(1) - y, dz = m.eye(2) - z, l = Math.max(0.01f, len(dx, dy, dz)), breath = 1 + 0.04f * sin(t * 0.7f); r *= breath;
        m.sprite(SOFT, false, x, y, z, r * 2.3f, 0, alpha(ORANGE, 0.55f * on)); m.halo(x, y, z, r, r * 3.4f, alpha(GOLD, 0.55f * on));
        if (flat > 0.02f) {                                                      // lies on the table: a round loaf
            float w = r * (1 + 0.75f * flat), h = r * (1 - 0.62f * flat);
            for (int i = 0; i <= 6; i++) { float g = PI * i / 6; m.ring(-cos(g) * h, Math.max(0.002f, sin(g) * w), alpha(i < 2 ? ORANGE : i < 4 ? GOLD : i < 5 ? PALE : WHITE, on)); }
            plain(m, false, x, y, z, 0, 1, 0, 14, EVEN); return;
        }
        m.ring(r * 1.0f, 0.002f, alpha(WHITE, on)); m.ring(r * 0.86f, r * 0.50f, alpha(0xFFFFF0B0, on)); m.ring(r * 0.55f, r * 0.83f, alpha(0xFFFFC438, on)); m.ring(r * 0.18f, r * 0.98f, alpha(ORANGE, on)); m.ring(0, r * 1.05f, alpha(CHERRY, 0.9f * on)); m.ring(-0.05f * r, r * 1.16f, alpha(CHERRY, 0));
        plain(m, false, x, y, z, dx / l, dy / l, dz / l, 18, EVEN);
        for (int k = 0; k < 2; k++) { m.ring(r * 0.95f, r * 0.30f, 0); m.ring(r * 0.70f, r * 0.72f, alpha(k == 0 ? ORANGE : PALE, 0.7f * on)); m.ring(r * 0.2f, r * 1.0f, alpha(ORANGE, 0.5f * on)); m.turned(FLAME, k == 1, x, y, z, dx / l, dy / l, dz / l, 14, 3, 0.6f, t * (k == 0 ? 0.03f : -0.05f), k * 0.4f + t * 0.012f, 0.3f, EVEN); }      // it boils
    }
    /** A tongue of star fire: a dark orange body and a bright vein, from its root along d, bent by b; {@code half} at its widest. */
    private static void tongue(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float bx, float by, float bz, float half, float scroll, int body, int vein, float on) {
        if (on <= 0.02f || half < 0.01f) return;
        int n = m.some(6, 4);
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= n; i++) { float f = i / (float) n, q = k == 0 ? f : f * 0.82f; m.point(x + dx * q + bx * q * q, y + dy * q + by * q * q, z + dz * q + bz * q * q, half * (k == 0 ? 1 : 0.45f) * (0.35f + 0.65f * smooth(f * 3.5f)) * (1 - 0.9f * f * f), alpha(k == 0 ? blend(vein, body, 0.4f + f) : vein, on * (1 - 0.75f * f * f * f))); }
            m.ribbon(k == 0 ? SOFT : FLAME, k == 1, k == 0 ? 0 : 0.8f, k == 0 ? 0.5f : -scroll);
        }
    }
    /** Sparks that fly off in arcs from a place: {@code e} is the time since, in ticks. Each is a bright head with an orange tail, and it hops once where {@code floor} is. */
    private static void spray(MagicMesh m, int n, int salt, float e, float life, float x, float y, float z, float speed, float up, float floor, float half) {
        if (e <= 0 || e >= life) return;
        n = m.some(n, n / 2);
        for (int i = 0; i < n; i++) {
            float a = TAU * (i + 0.7f * rnd(i, salt)) / n, v = speed * (0.55f + 0.6f * rnd(i, salt + 1)), w = up * (0.5f + 0.8f * rnd(i, salt + 2)), u = Math.max(0, e - 1.7f), on = 1 - smooth((e / life - 0.55f) / 0.45f), h = half * (0.6f + 0.7f * rnd(i, salt + 3)) * (0.4f + 0.6f * on);
            float y0 = hop(y, w, u, floor), y1 = hop(y, w, e, floor), r0 = v * drag(u), r1 = v * drag(e), c = cos(a), s = sin(a);
            m.point(x + c * r0, y0, z + s * r0, h * 0.3f, alpha(CHERRY, 0)); m.point(x + c * r1, y1, z + s * r1, h, alpha(ORANGE, on)); m.ribbon(SOFT, false, 0, 0.5f);
            m.sprite(SPARK, false, x + c * r1, y1, z + s * r1, h * 2.2f, i + e * 0.2f, alpha(i % 3 == 0 ? PALE : GOLD, on));
        }
    }
    private static float drag(float e) { return 7f * (1 - (float) Math.exp(-e / 7f)); }
    private static final float FALL = 0.045f;
    private static float hop(float y, float w, float e, float floor) {
        float p = y + w * e - FALL * e * e; if (p >= floor) return p;
        float hit = (w + (float) Math.sqrt(Math.max(0, w * w + 4 * FALL * (y - floor)))) / (2 * FALL), s = Math.max(0, e - hit), b = 0.22f; p = b * s - FALL * s * s; return floor + Math.max(0, p);
    }
    /** A slow puff with a darker foot, so it is seen on a pale sky too; {@code f} 0..1 is its life. */
    private static void puff(MagicMesh m, int k, float f, float x, float y, float z, float half, int argb, int shade, float on) {
        if (f <= 0 || f >= 1 || on <= 0.02f) return;
        float a = on * smooth(f * 6) * (1 - f * f * f), h = half * (0.45f + 0.75f * ease(f));
        m.sprite(SOFT, false, x, y - 0.12f * h, z, h * 1.7f, 0, alpha(shade, 0.62f * a)); m.sprite(k % 3 == 0 ? SMOKE : CLOUD, false, x, y + 0.08f * h, z, h, k * 1.9f + f * (k % 2 == 0 ? 0.7f : -0.7f), alpha(argb, 0.85f * a));
    }

    // ------------------------------------------------------------------ A Star on the Anvil
    private static final float AX = 0.7071f, BIG = 1.6f, TOP = 3.0f * BIG, HAM = 1.2f;
    /** How far the great hammer is lifted, 0 = it lies on the star: three blows, at 26, 38 and 49.6. */
    private static float lifted(float t) {
        float a = t < 26 ? mix(0.55f, 1.25f, smooth((t - 15) / 7)) * (1 - drop((t - 22) / 4)) : t < 38 ? 1.0f * smooth((t - 27) / 6.5f) * (1 - drop((t - 34.4f) / 3.6f)) : t < 49.6f ? 1.4f * smooth((t - 39) / 7) * (1 - drop((t - 46) / 3.6f)) : 1.3f * ease((t - 51.8f) / 4);
        return a + (t > 26 && t < 29 ? 0.10f * sin((t - 26) * 1.05f) : t > 38 && t < 41 ? 0.10f * sin((t - 38) * 1.05f) : 0);
    }
    /**
     * A workshop drawing is written into the air, and what it shows is there: an anvil as high as a house. Tongs set a small round star on it, a hammer of light strikes three times. Flat; sparks; silence, it draws in - and bursts open to a nova with new stars in its dust.
     */
    private static void anvil(MagicMesh m, float t) {
        if (t >= 98) return;
        final float cz = 8, mid = 4.1f; m.hold(cz);
        float built = smooth((t - 9) / 11), left = smooth((t - 84) / 13), blow = t < 26 ? 99 : t < 38 ? t - 26 : t < 49.6f ? t - 38 : t - 49.6f, nova = t - 52;
        if (t < 27) {                                                            // the drawing stands where the anvil will stand; blue paper behind the white lines
            float drawn = clamp(t / 13), broken = clamp((t - 18) / 9), on = smooth(t / 4) * (1 - smooth((t - 17) / 6)), r = 4.5f * ease(t / 9);
            m.ring(0, 0.01f, alpha(BLUE, 0.92f * on)); m.ring(0, r * 0.55f, alpha(PRINT, 0.94f * on)); m.ring(0, r * 0.97f, alpha(PRINT, 0.90f * on)); m.ring(0, r * 1.03f, alpha(INK, 0.75f * on)); m.ring(0, r * 1.12f, alpha(INK, 0));
            plain(m, false, 0.16f, mid, cz + 0.16f, -AX, 0, -AX, 30, EVEN);
            m.sigil(SIGN_ARTIFICER, 0, mid, cz, -AX, 0, -AX, 4.4f, PI / 1.6f + 0.9f * (1 - ease(t / 15)), 0.10f, drawn, broken, WHITE, 0xFFFFFFFF);
        }
        turn(PI / 4, 0, 0);
        if (built > 0.01f) {
            float hot = t < 60 ? 0 : 0; put(m, ArtificerModels.ANVIL, 0, 0, cz, BIG, -99, 3.05f * built, hot, GOLD, left);
            if (built < 0.99f) { float y = TOP * built, w = built < 0.2f ? 1.5f : built < 0.62f ? 0.9f : 1.9f; for (int s = -1; s <= 1; s += 2) { m.point(-sx * w * BIG + fx * 0.9f * s * BIG * 0.6f, y, cz - sz * w * BIG + fz * 0.9f * s * BIG * 0.6f, 0.13f, alpha(GOLD, 0)); m.point(fx * 0.9f * s * BIG * 0.6f, y, cz + fz * 0.9f * s * BIG * 0.6f, 0.20f, PALE); m.point(sx * w * BIG + fx * 0.9f * s * BIG * 0.6f, y, cz + sz * w * BIG + fz * 0.9f * s * BIG * 0.6f, 0.13f, alpha(GOLD, 0)); m.ribbon(SOFT, false, 0, 0.5f); } }
        }
        // the table glows where it was struck
        float warm = (t < 26 ? 0 : t < 52 ? 0.55f + 0.45f * (float) Math.exp(-blow * 0.3f) : 1 - smooth((t - 60) / 24)) * (1 - left);
        if (warm > 0.02f) { m.ring(0, 0.01f, alpha(PALE, warm)); m.ring(0, 0.5f, alpha(GOLD, warm)); m.ring(0, 0.95f, alpha(CHERRY, 0.8f * warm)); m.ring(0, 1.2f, alpha(CHERRY, 0)); plain(m, false, 0, TOP + 0.03f, cz, 0, 1, 0, 14, EVEN); }

        if (t < 52.5f && t > 14) {                                               // the star, and the tongs that bring it
            float down = smooth((t - 14) / 7), draw = smooth((t - 49.8f) / 2.4f), r = (0.95f + 0.10f * (t > 26 ? 1 : 0) + 0.14f * (t > 38 ? 1 : 0)) * smooth((t - 14) / 3) * (1 - 0.93f * draw), flat = t < 26 ? 0 : (t < 38 ? 0.55f : 0.72f) * (1 - 0.55f * smooth(blow / 9)) + 0.35f * (float) Math.exp(-blow * 0.9f), y = TOP + r * (1 - 0.62f * clamp(flat)) + 4.2f * (1 - down);
            flat = clamp(flat) * (1 - draw);
            sun(m, t, 0, y, cz, r, flat, 1);
            int n = m.some(8, 5); if (draw < 0.5f) for (int i = 0; i < n; i++) {                                  // it spits fire
                float a = i * 2.4f + 0.05f * t, q = frac(t * 0.045f + rnd(i, 3)), el = -0.15f + 1.1f * rnd(i, 5), c = cos(el) * (1 + 0.5f * flat), l = r * (0.6f + 0.9f * sin(PI * q)), dx = cos(a) * c, dy = sin(el), dz = sin(a) * c;
                tongue(m, dx * r * 0.8f, y + dy * r * 0.8f * (1 - 0.6f * flat), cz + dz * r * 0.8f, dx * l, dy * l + 0.2f, dz * l, -dz * l * 0.5f, 0.35f * l, dx * l * 0.5f, 0.22f * r * (1.2f - q), q, ORANGE, PALE, sin(PI * q));
            }
            if (draw > 0) for (int i = 0; i < m.some(14, 8); i++) {                                               // silence: all light runs back into it
                float a = i * 2.4f, el = -0.3f + 1.5f * rnd(i, 8), q = clamp(draw * 1.25f - 0.25f * rnd(i, 9)), R0 = 5.5f * (1 - q), R1 = R0 + 1.6f * (1 - q) + 0.2f, dx = cos(a) * cos(el), dy = sin(el), dz = sin(a) * cos(el);
                m.point(dx * R1, y + dy * R1, cz + dz * R1, 0.02f, alpha(ORANGE, 0)); m.point(dx * R0, y + dy * R0, cz + dz * R0, 0.11f, alpha(GOLD, sin(PI * q))); m.ribbon(SOFT, false, 0, 0.5f);
            }
            float grip = 1 - smooth((t - 20.5f) / 2), up = 5.5f * smooth((t - 21) / 4.5f);
            if (t < 26) for (int s = -1; s <= 1; s += 2) { float open = 0.10f + 0.35f * (1 - grip); turn(PI / 4 + (s < 0 ? PI : 0), 0, open); put(m, ArtificerModels.TONG, 0, y + 1.35f * 1.45f + up, cz, 1.45f, -99, 99, 0, 0, 0); }
        }
        if (t > 14.5f && t < 56) hammerOfLight(m, t, cz, nova);
        if (t > 26) {
            for (int k = 0; k < 3; k++) {                                        // the blows: a hard flash along the table, sparks over all its edges
                float e = t - (k == 0 ? 26 : k == 1 ? 38 : 49.6f); if (e <= 0 || e > 20 || k == 2 && e > 2.4f) continue;
                float f = (float) Math.exp(-e * 0.55f); int n = m.some(12, 7);
                if (f > 0.05f) for (int i = 0; i < n; i++) { float a = TAU * i / n + k, l = (1.6f + 1.1f * k) * (1.2f - f * 0.6f) * (0.7f + 0.6f * rnd(i, k)); m.streak(SOFT, false, cos(a) * 0.9f, TOP + 0.35f, cz + sin(a) * 0.9f, cos(a) * l, 0.25f * l * rnd(i, k + 4), sin(a) * l, 0.16f, alpha(PALE, f), alpha(ORANGE, 0)); }
                spray(m, k == 0 ? 16 : 24, 20 + k * 7, e, k == 0 ? 15 : 18, 0, TOP + 0.4f, cz, k == 0 ? 0.55f : 0.85f, k == 0 ? 0.42f : 0.58f, 0.1f, 0.15f);
                if (k == 1) spray(m, 16, 41, e - 2, 17, 0, TOP + 0.4f, cz, 1.15f, 0.30f, 0.1f, 0.13f);
            }
        }
        if (nova > 0) nova(m, t, nova, cz);
        m.hold(-1);
    }
    private static void hammerOfLight(MagicMesh m, float t, float cz, float nova) {
        float a = lifted(t), c = cos(a), s = sin(a), born = smooth((t - 14.5f) / 5), rest = TOP + (t < 26 ? 1.5f : t < 38 ? 0.62f : 0.45f) + 1.82f * HAM, L = 5.5f * HAM, bite = t > 26 && t < 49.6f ? 0.2f : 0;
        float px = -AX * L, py = rest - bite, pz = cz - AX * L, hx = px + AX * c * L, hy = py + s * L, hz = pz + AX * c * L;                     // the end of the haft stays, the head swings
        along(AX * c, s, AX * c, AX, 0, -AX);                                    // up = from the haft to the head; its side axis is the way it strikes
        float gone = clamp(nova / 2.6f);
        Props.thing(m, KIT, ArtificerModels.LIGHTHAMMER, hx, hy, hz, ux, uy, uz, sx, sy, sz, HAM * (0.6f + 0.4f * born), -5.6f * born, 99, 1, 0.82f, 0xFFFFB634, gone);
        if (gone < 1) { m.sprite(SOFT, false, hx, hy, hz, 0.75f * HAM, 0, alpha(ORANGE, 0.9f * born)); turn(0.8f + 0.12f * t, 0, 0.1f * t); if (gone < 0.5f) put(m, ArtificerModels.SPARK, hx, hy, hz, 0.50f * HAM * born); m.halo(hx, hy, hz, 1.2f, 3.4f, alpha(GOLD, 0.45f * born * (1 - gone))); }
        float v = lifted(t - 0.6f) - a; if (v <= 0.05f || nova > 0) return;       // the way it fell, a broad sheet of light
        int n = m.some(9, 5); float from = Math.min(1.35f, a + v * 5.5f);
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= n; i++) { float f = i / (float) n, q = mix(from, a, f), o = (k == 0 ? 1.0f : 1.02f) * L; m.point(px + AX * cos(q) * o + 0, py + sin(q) * o, pz + AX * cos(q) * o, (k == 0 ? 1.15f : 0.5f) * HAM * (0.25f + 0.75f * f), alpha(k == 0 ? ORANGE : PALE, f * f * (k == 0 ? 0.75f : 0.9f) * clamp(v * 4))); }
            m.blade(k == 0 ? SOFT : FLAME, k == 1, k == 0 ? 0 : 1.4f, k == 0 ? 0.5f : -t * 0.2f, AX, 0, -AX);
        }
    }
    /** It answers: a warm white heart, long streamers that bend, a shell of dust that goes on opening slowly, and in the dust new small stars. */
    private static void nova(MagicMesh m, float t, float e, float cz) {
        float y = TOP + 1.2f, open = ease(e / 14), end = smooth((e - 24) / 20), r = 3.0f * ease(e / 3.5f) * (1 - 0.80f * smooth((e - 4) / 18)) * (1 - smooth((e - 26) / 10));
        int n = m.some(40, 20);
        for (int i = 0; i < n; i++) {                                            // the shell: clouds of dust on a ball, shoulder to shoulder; warm where the heart shines on them, violet in long drifts
            float h = 1 - 1.30f * (i + 0.5f) / n, a = i * 2.39996f, w = (float) Math.sqrt(Math.max(0, 1 - h * h)), R = (1.4f + 5.0f * open + 0.04f * e) * (0.84f + 0.26f * rnd(i, 61)), x = cos(a) * w * R, yy = Math.max(0.6f, y + h * R * 0.92f), z = cz + sin(a) * w * R, on = smooth((e - 0.9f) / 3) * (1 - smooth((e - 14 - 16 * rnd(i, 62)) / 16)), half = (1.0f + 2.1f * open) * (0.65f + 0.6f * rnd(i, 63));
            if (on <= 0.01f) continue;
            float drift = smooth(0.5f + 0.9f * sin(x / R * 2.6f + h * 3.1f + 0.7f) * cos((z - cz) / R * 2.2f - h)); int tone = blend(0xFFF08A34, 0xFF7A48B0, drift);
            m.sprite(SOFT, false, x, yy, z, half * 1.6f, 0, alpha(blend(0xFFB84A1C, 0xFF3C2478, drift), 0.38f * on)); m.sprite(i % 2 == 0 ? CLOUD : SMOKE, false, x, yy, z, half, a + e * 0.012f * (i % 2 == 0 ? 1 : -1), alpha(tone, 0.46f * on));
        }
        n = m.some(24, 13);
        for (int i = 0; i < n; i++) {                                            // streamers
            float h = 0.98f - 1.15f * (i + 0.5f) / n, a = i * 2.39996f + 0.4f, w = (float) Math.sqrt(Math.max(0, 1 - h * h)), l = (5.5f + 3.2f * rnd(i, 71)) * ease(e / (7 + 4 * rnd(i, 72))), from = 0.92f * smooth((e - 6 - 5 * rnd(i, 73)) / 18), on = smooth(e / 1.5f) * (1 - smooth((e - 12 - 8 * rnd(i, 74)) / 12)), bend = 0.24f * (rnd(i, 75) - 0.5f) * 2, dx = cos(a) * w, dz = sin(a) * w; if (on <= 0.02f) continue;
            int s = m.some(6, 4);
            for (int k = 0; k < 2; k++) {
                for (int j = 0; j <= s; j++) { float f = j / (float) s, q = mix(from, 1, f) * l * (k == 0 ? 1 : 0.86f), b = bend * q * q / 6; m.point(dx * q - dz * b, Math.max(0.15f, y + h * q - 0.010f * q * q), cz + dz * q + dx * b, (k == 0 ? 0.52f : 0.13f) * (0.25f + 0.75f * smooth(f * 2.5f)) * (1 - 0.85f * f * f), alpha(k == 0 ? blend(0xFFFFC23C, 0xFFE8480E, f * 1.3f) : PALE, on * (k == 0 ? 1 - 0.4f * f : 0.7f * (1 - f)))); }
                m.ribbon(k == 0 ? SOFT : STREAK, k == 1, k == 0 ? 0 : 1, 0.5f);
            }
        }
        if (r > 0.05f) sun(m, t, 0, y + 0.5f * open, cz, r, 0, 1 - smooth((e - 24) / 10));
        n = e < 1.4f ? 0 : m.some(15, 9);                                        // not while the hammer is still there: too many faces at once
        for (int i = 0; i < n; i++) {                                            // new stars, still turning
            float h = 0.95f - 1.0f * (i + 0.5f) / n, a = i * 2.39996f + 1.1f, w = (float) Math.sqrt(1 - h * h), R = (1.2f + 6.0f * open + 0.05f * e) * (0.86f + 0.26f * rnd(i, 81)), x = cos(a) * w * R, yy = Math.max(0.6f, y + h * R), z = cz + sin(a) * w * R, late = e - 22 - 20 * rnd(i, 82), size = (0.26f + 0.24f * rnd(i, 83)) * back(e / 7) * (1 - smooth(late / 3));
            if (size < 0.02f) continue;
            m.sprite(SOFT, false, x, yy, z, size * 2.0f, 0, alpha(ORANGE, 0.5f)); m.halo(x, yy, z, 0.3f, size * 3, alpha(PALE, 0.6f)); turn(a + 0.07f * t, 0.3f * sin(i), 0.05f * t + i); put(m, ArtificerModels.SPARK, x, yy, z, size, -99, 99, 0.35f, PALE, 0);
        }
    }

    // ------------------------------------------------------------------ The Bull Steps Down
    /** Where the bull is: its place, its three directions, and its nineteen knots (nine rivets, then the bends of the drawing). */
    private static final float[] B = new float[12], K = new float[19 * 3];
    private static final int[][] LINES = {{4, 3, 9, 2}, {2, 10, 11, 4}, {9, 16, 0}, {9, 17, 1}, {10, 12, 5}, {10, 13, 6}, {4, 14, 7}, {4, 15, 8}, {4, 18}};
    private static final float BULL = 1.75f;
    /** A point of its body in the world, into knot {@code k}. */
    private static void knot(int k, float x, float y, float z) { for (int j = 0; j < 3; j++) K[k * 3 + j] = B[j] + (B[3 + j] * x + B[6 + j] * y + B[9 + j] * z) * BULL; }
    /** Turns the pen like the body, then by {@code a} round its side: over 0 the foot goes back, the nose goes down. */
    private static void bend(float a) {
        float c = cos(a), s = sin(a); sx = B[3]; sy = B[4]; sz = B[5];
        ux = B[6] * c + B[9] * s; uy = B[7] * c + B[10] * s; uz = B[8] * c + B[11] * s; fx = B[9] * c - B[6] * s; fy = B[10] * c - B[7] * s; fz = B[11] * c - B[8] * s;
    }
    /** One leg from its joint: the thigh swings by {@code a}, the shin folds back by {@code b}. Knots: knee and hoof. */
    private static void leg(MagicMesh m, Props.Model top, float x, float y, float z, float a, float b, int knee, int hoof, float shown) {
        float l = z > 0 ? 0.72f : 0.76f, back = z > 0 ? 0 : -0.10f; bend(a);
        float X = B[0] + (B[3] * x + B[6] * y + B[9] * z) * BULL, Y = B[1] + (B[4] * x + B[7] * y + B[10] * z) * BULL, Z = B[2] + (B[5] * x + B[8] * y + B[11] * z) * BULL;
        if (shown > 0) put(m, top, X, Y, Z, BULL, -99, 99, 0, 0, 1 - shown);
        X += (fx * back - ux * l) * BULL; Y += (fy * back - uy * l) * BULL; Z += (fz * back - uz * l) * BULL; K[knee * 3] = X; K[knee * 3 + 1] = Y; K[knee * 3 + 2] = Z;
        bend(a + b); if (shown > 0) put(m, ArtificerModels.BULL_SHIN, X, Y, Z, BULL, -99, 99, 0, 0, 1 - shown);
        K[hoof * 3] = X - ux * 0.88f * BULL; K[hoof * 3 + 1] = Y - uy * 0.88f * BULL; K[hoof * 3 + 2] = Z - uz * 0.88f * BULL;
    }
    /** The whole animal, looking along +z. {@code run} how much it gallops, {@code gait} where in the stride it is, {@code low} how far the head is down, {@code scrape} what the right fore foot does; {@code shown} 0..1 = filled with night from the rump to the horns. */
    private static void animal(MagicMesh m, float t, float x, float y, float z, float pitch, float run, float gait, float low, float scrape, float tuck, float shown) {
        turn(0, pitch, 0); B[0] = x; B[1] = y; B[2] = z; B[3] = sx; B[4] = sy; B[5] = sz; B[6] = ux; B[7] = uy; B[8] = uz; B[9] = fx; B[10] = fy; B[11] = fz;
        float at = shown * 1.9f; boolean on = shown > 0;
        if (on && at > 0) put(m, ArtificerModels.BULL_TRUNK, x, y, z, BULL, -99, 99, 0, 0, 1 - clamp(at));
        for (int s = 1; s >= -1; s -= 2) {
            float p = gait + (s > 0 ? 0 : 0.55f), f = run * 0.95f * sin(p) - 0.95f * tuck, h = run * 0.90f * sin(p + 2.7f) + 0.95f * tuck;
            leg(m, ArtificerModels.BULL_FORE, 0.44f * s, 1.62f, 0.78f, f + (s < 0 ? scrape * 0.6f : 0), run * 1.1f * Math.max(0, cos(p)) + 0.9f * tuck + (s < 0 ? 0.7f * Math.max(0, scrape) : 0), s > 0 ? 12 : 13, s > 0 ? 5 : 6, on ? clamp(at - 0.35f) : 0);
            leg(m, ArtificerModels.BULL_HIND, 0.42f * s, 1.68f, -1.12f, h, run * 0.9f * Math.max(0, cos(p + 2.7f)) + 0.15f * tuck, s > 0 ? 14 : 15, s > 0 ? 7 : 8, on ? clamp(at - 0.1f) : 0);
        }
        bend(-0.45f * run - 0.5f * tuck + 0.12f * sin(t * 0.4f)); if (on) put(m, ArtificerModels.BULL_TAIL, x + (B[6] * 2.05f - B[9] * 1.70f) * BULL, y + (B[7] * 2.05f - B[10] * 1.70f) * BULL, z + (B[8] * 2.05f - B[11] * 1.70f) * BULL, BULL, -99, 99, 0, 0, 1 - clamp(at)); knot(18, 0, 2.05f, -1.7f); for (int j = 0; j < 3; j++) K[54 + j] -= (j == 0 ? ux : j == 1 ? uy : uz) * 1.3f * BULL;
        float nx = x + (B[6] * 2.06f + B[9] * 1.52f) * BULL, ny = y + (B[7] * 2.06f + B[10] * 1.52f) * BULL, nz = z + (B[8] * 2.06f + B[11] * 1.52f) * BULL;
        knot(3, 0, 2.80f, 0.5f); knot(4, 0, 2.15f, -1.72f); knot(10, 0, 1.05f, 0.95f); knot(11, 0, 1.0f, -0.5f); bend(low + 0.05f * sin(t * 0.5f));
        if (on && at > 0.8f) { put(m, ArtificerModels.BULL_HEAD, nx, ny, nz, BULL, -99, 99, 0, 0, 1 - clamp(at - 0.8f)); put(m, ArtificerModels.BULL_HORNS, nx, ny, nz, BULL, -99, 99, 0, 0, 1 - clamp((at - 0.9f) * 1.4f)); }
        for (int k = 0; k < 6; k++) { float a = k < 2 ? (k == 0 ? 1.06f : -1.06f) : k > 3 ? (k == 4 ? 0.95f : -0.95f) : 0, b = k < 2 ? 1.16f : k == 2 ? -0.18f : k == 3 ? 0.44f : 0.42f, c = k < 2 ? 0.50f : k == 2 ? 1.12f : k == 3 ? 0.10f : 0.18f; int to = k < 3 ? k : k == 3 ? 9 : k + 12; K[to * 3] = nx + (sx * a + ux * b + fx * c) * BULL; K[to * 3 + 1] = ny + (sy * a + uy * b + fy * c) * BULL; K[to * 3 + 2] = nz + (sz * a + uz * b + fz * c) * BULL; }
        float lit = on ? clamp((at - 1.5f) * 3) : 0;
        if (lit > 0) for (int s = -1; s <= 1; s += 2) {                           // eyes like coals, light in the nostrils, a breath of sparks
            float ex = nx + (sx * 0.36f * s + ux * 0.10f + fx * 0.44f) * BULL, ey = ny + (sy * 0.36f * s + uy * 0.10f + fy * 0.44f) * BULL, ez = nz + (sz * 0.36f * s + uz * 0.10f + fz * 0.44f) * BULL, q = frac(t * 0.10f + (s > 0 ? 0.5f : 0)), ox = nx + (sx * 0.13f * s - ux * 0.14f + fx * 1.16f) * BULL, oy = ny + (sy * 0.13f * s - uy * 0.14f + fy * 1.16f) * BULL, oz = nz + (sz * 0.13f * s - uz * 0.14f + fz * 1.16f) * BULL;
            m.sprite(SOFT, false, ex, ey, ez, 0.17f, 0, alpha(ORANGE, lit)); m.sprite(SOFT, false, ex, ey, ez, 0.10f, 0, alpha(WHITE, lit)); m.sprite(SOFT, false, ox, oy, oz, 0.20f, 0, alpha(ORANGE, lit));
            tongue(m, ox, oy, oz, fx * 1.3f * q + s * 0.3f * q, fy * 1.3f * q - 0.3f * q, fz * 1.3f * q, 0, 0.6f * q, 0, 0.17f * (0.5f + q), t * 0.1f, 0xFFE8580E, PALE, lit * (1 - q));
        }
    }
    /** The star picture over the knots: lines of light as far as they are drawn ({@code drawn} 0..1), and the nine stars, each with its own hour to be there and to go. */
    private static void picture(MagicMesh m, float t, float drawn, float on, float off, float size) {
        for (int l = 0; l < LINES.length; l++) {
            int[] way = LINES[l]; float d = clamp(drawn * 2.2f - 0.15f * l), a = on * (1 - smooth((off - 0.09f * l) * 6)); if (d <= 0.01f || a <= 0.02f) continue;
            for (int k = 0; k < 2; k++) {
                for (int i = 0; i < way.length; i++) { float reach = d * (way.length - 1) - (i - 1); if (i > 0 && reach <= 0) break; float f = i == 0 ? 0 : Math.min(1, reach); int p = way[i] * 3, q = way[Math.max(0, i - 1)] * 3; m.point(mix(K[q], K[p], f), mix(K[q + 1], K[p + 1], f), mix(K[q + 2], K[p + 2], f), k == 0 ? 0.26f * size : 0.15f * size, alpha(k == 0 ? 0xFF8A3A10 : 0xFFFFDE74, a * (k == 0 ? 0.75f : 1))); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
        for (int i = 0; i < 9; i++) {
            float born = smooth(drawn * 27), a = on * (1 - smooth((off - 0.02f - 0.10f * i) * 9)), r = 0.34f * size * born * a * (1 + 0.12f * sin(t * 0.9f + i * 2)); if (r < 0.02f) continue;
            star(m, K[i * 3], K[i * 3 + 1], K[i * 3 + 2], r, 0.08f * t + i, t * 0.05f + i);
        }
    }
    private static void star(MagicMesh m, float x, float y, float z, float r, float yaw, float roll) { m.sprite(SOFT, false, x, y, z, r * 2.0f, 0, alpha(ORANGE, 0.5f)); m.halo(x, y, z, 0.3f, r * 3.2f, alpha(PALE, 0.5f)); turn(yaw, 0, roll); put(m, ArtificerModels.SPARK, x, y, z, r, -99, 99, 0.35f, PALE, 0); }

    /** Nine rivets go up and stay as stars, lines draw a bull between them, the drawing fills with night sky. It steps down, scrapes, charges the whole line; at the end it leaps and is a star picture again. */
    private static void bull(MagicMesh m, float t) {
        if (t >= 82) return;
        float down = smooth((t - 20) / 5.5f), low = 0.55f * span(t, 23, 27, 41, 46), charge = t < 28 ? 0 : (t - 28) * (t - 28) / (t - 28 + 4), run = smooth((t - 27.5f) / 2.5f), z = 5.0f + Math.min(18.5f, charge * 1.65f), late = clamp((t - 41.5f) / 9), jump = late * (2 - late), y = 3.0f * (1 - down) + 0.12f * run * (1 - jump) * Math.abs(sin(t * 0.75f)) + 3.2f * jump;
        if (t > 41.5f) z = 5 + Math.min(18.5f, 13.5f * 13.5f / 17.5f * 1.65f) + 4.6f * jump;
        float shown = t < 45 ? smooth((t - 14) / 7.5f) : 1 - smooth((t - 45) / 7), pitch = -0.20f * span(t, 20, 22, 23.5f, 26) + 0.09f * run * (1 - jump) * sin(t * 0.75f + 0.6f) + 0.42f * jump, tuck = smooth((t - 41.5f) / 6);
        animal(m, t, 0, y, z, pitch, run * (1 - tuck), t * 1.5f, low - 0.15f * jump, span(t, 22.5f, 23.6f, 24.2f, 25.4f) * -0.9f + span(t, 24.2f, 25.2f, 26, 27.5f) * 1.0f, tuck, shown > 0.002f ? shown : 0);
        for (int i = 0; i < 9; i++) {                                            // the rivets on their way
            float born = 0.8f + i * 0.85f, e = (t - born) / 4.2f; if (e <= 0 || t > 14) continue;
            float f = ease(e), hx = 0.45f, hy = 1.35f, hz = 0.45f, X = mix(hx, K[i * 3], f), Y = mix(hy, K[i * 3 + 1], f) + 1.2f * f * (1 - f), Z = mix(hz, K[i * 3 + 2], f), turned = smooth((e - 0.72f) / 0.28f);
            if (turned < 1) { turn(e * 9 + i, e * 11, 0); put(m, ArtificerModels.RIVET, X, Y, Z, 0.75f * (1 - turned) * smooth(e * 6)); }
            if (e < 1.05f) { float g = ease(e - 0.16f); m.point(mix(hx, K[i * 3], g), mix(hy, K[i * 3 + 1], g) + 1.2f * g * (1 - g), mix(hz, K[i * 3 + 2], g), 0.02f, alpha(ORANGE, 0)); m.point(X, Y, Z, 0.10f, alpha(ORANGE, 1 - 0.6f * f)); m.ribbon(SOFT, false, 0, 0.5f); }
            float ping = (e - 0.95f) / 0.8f; if (turned > 0) star(m, X, Y, Z, 0.34f * back(turned) * (1 - smooth((t - 12.8f) / 1.2f)) * (1 + 0.8f * Math.max(0, 1 - Math.abs(ping * 2 - 0.4f))), t * 0.1f, i);
        }
        if (t > 8.5f && t < 24) picture(m, t, smooth((t - 8.5f) / 8.5f), 1, clamp((t - 19) / 5) * 1.4f, 1);
        if (t > 45) picture(m, t, 1, smooth((t - 45) / 5), clamp((t - 58) / 21), 1.25f);
        // on the ground: dust at the first step, the scrape, and a burning print for every tread, that stands up as a small flame
        for (int k = 0; k < 2; k++) { float e = t - (k == 0 ? 25 : 28); if (e > 0 && e < 18) for (int i = 0; i < m.some(9, 5); i++) { float a = i * 2.4f + k, r = 0.8f + 1.9f * ease(e / 14) * (0.6f + 0.5f * rnd(i, k)); puff(m, i, e / 17 * (0.8f + 0.3f * rnd(i, 4)), cos(a) * r, 0.3f + 0.4f * rnd(i, 5) + 0.02f * e, 5.2f + sin(a) * r * 1.3f - 0.8f * k, 0.55f + 0.3f * rnd(i, 6), 0xFFD8BC94, 0xFF6A4A38, 0.7f); } }
        float went = Math.min(t, 42);
        for (int i = 0; i < 16; i++) {
            float pz = 4.6f + i * 1.22f, when = 28.6f + 0.93f * i, e = t - when; if (e <= 0 || e > 24 || when > went) continue; int s = i % 2 * 2 - 1; float on = 1 - smooth((e - 9) / 14), x = 0.75f * s;
            m.ring(0, 0.01f, alpha(PALE, on)); m.ring(0, 0.24f, alpha(ORANGE, on)); m.ring(0, 0.46f, alpha(CHERRY, 0)); plain(m, false, x, 0.04f, pz, 0, 1, 0, 7, EVEN);
            float h = 1.9f * (float) Math.exp(-e * 0.09f) * (0.8f + 0.4f * rnd(i, 7)); tongue(m, x, 0.05f, pz, 0.12f * sin(t * 0.6f + i), h, -0.35f * h, 0.1f * sin(t * 0.4f + i * 2), 0, -0.25f * h, 0.30f, t * 0.09f + i, 0xFFE4500E, PALE, on * smooth(e * 1.2f));
            if (e < 11) puff(m, i, e / 11, x * 1.5f, 0.35f + 0.05f * e, pz - 0.5f, 0.55f, 0xFFD8BC94, 0xFF6A4A38, 0.55f);
        }
        float wake = run * (1 - smooth((t - 43) / 6)) * smooth((z - 6) / 4);    // its night streams off behind it, and stars with it
        if (wake > 0.02f) for (int i = 0; i < m.some(9, 6); i++) {
            float a = PI * (i + 0.5f) / 9 * 1.2f - 0.3f, ox = cos(a) * 0.75f, oy = 2.72f + sin(a) * 1.15f, l = (4.2f + 2.6f * rnd(i, 9)) * wake; int n = m.some(6, 4);
            for (int k = 0; k < 2; k++) {
                for (int j = 0; j <= n; j++) { float f = j / (float) n; m.point(ox * (1 + 1.1f * f) + 0.25f * f * sin(f * 6 - t * 0.9f + i), y + oy * (1 - 0.1f * f) + 0.30f * f * sin(f * 5 - t * 0.7f + i * 2), z - 0.6f - l * f, (k == 0 ? 0.62f : 0.34f) * (0.55f + 0.45f * smooth(f * 4)) * (1 - f * 0.9f), alpha(k == 0 ? i % 2 == 0 ? 0xFF2A1C6A : NIGHT : i % 3 == 0 ? 0xFF7A56D8 : 0xFF3E68D0, wake * (1 - f * f) * (k == 0 ? 0.95f : 0.8f))); }
                m.ribbon(k == 0 ? SOFT : FLAME, false, k == 0 ? 0 : 0.8f, k == 0 ? 0.5f : -t * 0.10f + i * 0.3f);
            }
            if (i % 2 == 0) { float q = frac(t * 0.09f + rnd(i, 10)); m.sprite(SPARK, false, ox * (1 + q), y + oy + 0.3f * sin(i), z - 1.5f - l * q, 0.26f * (1 - q), t * 0.2f + i, alpha(PALE, wake)); }
        }
    }

    // ------------------------------------------------------------------ Pour the Night
    private static final float POT = 1.9f, HANG = 6.4f, LIP = 1.6f, STAR = 4.4f;
    private static float tri(float x) { x = x - 2 * (float) Math.floor(x / 2); return x > 1 ? 2 - x : x; }
    /** A place on the star of the sheet's night sky: both 0..1 and back. */
    private static float nightU(float x) { return 0.01f + 0.48f * tri(x); }
    private static float nightV(float x) { return 0.51f + 0.48f * tri(x); }
    /** A chain that hangs from {@code top} down to {@code low}; every second link is turned. */
    private static void chain(MagicMesh m, float x, float low, float top, float z, float size, float sway, float t) {
        float step = 0.50f * size; int n = Math.min(12, (int) Math.ceil((top - low) / step));
        for (int i = 0; i < n; i++) { float y = low + step * (i + 0.5f), a = sway * sin(t * 1.7f + i * 0.9f); turn(PI / 4 + (i % 2 == 0 ? 0 : PI / 2) + a, 0, 0.12f * a); put(m, ArtificerModels.LINK, x + 0.10f * a, y, z, size, -99, 99, 0, 0, clamp((y - top + step) / step)); }
    }
    /** A patch of real night, high up: soft and dark, with stars; no edge from any side. */
    private static void patch(MagicMesh m, float t, float x, float y, float z, float r, float on) {
        if (on <= 0.02f) return;
        for (int i = 0; i < 7; i++) { float a = i * 2.4f, q = i == 0 ? 0 : r * 0.62f; m.sprite(SOFT, false, x + cos(a) * q, y + 0.22f * r * sin(i * 1.9f), z + sin(a) * q, r * (i == 0 ? 1.25f : 0.9f), 0, alpha(i % 3 == 1 ? 0xFF2C1E66 : INK, 0.85f * on)); }
        for (int i = 0; i < m.some(10, 6); i++) { float a = i * 2.4f + 0.02f * t, q = r * (float) Math.sqrt((i + 0.5f) / 10) * 1.05f; m.sprite(SPARK, false, x + cos(a) * q, y + 0.45f * r * (rnd(i, 1) - 0.5f), z + sin(a) * q, (0.16f + 0.16f * rnd(i, 2)) * (0.8f + 0.2f * sin(t * 0.8f + i * 2)), i, alpha(i % 3 == 0 ? PALE : WHITE, on)); }
    }
    /** How far the star's edge is at this angle, 1 = its points. */
    private static float edge(float a) { float q = Math.abs(frac(a * 5 / TAU + 0.5f) - 0.5f) * 2; float A = q * PI / 5, k = 0.52f, s5 = sin(PI / 5), c5 = cos(PI / 5); return k * s5 / (sin(A) * (1 - k * c5) + k * s5 * cos(A)); }
    /**
     * Out of a patch of night a black crucible as big as a room rattles down on its chain. It tips, slowly, and a heavy stream of liquid night runs over its lip, dark blue in a white-hot skin. It strikes, spreads on thick slow edges and fills the mould of a huge star.
     * The star glows up white, sets, stands up out of its mould, rings, and goes to dust.
     */
    private static void pour(MagicMesh m, float t) {
        if (t >= 80) return;
        final float cz = 8, far = 1.24f * POT; m.hold(cz);
        float come = smooth((t - 1.5f) / 9), jolt = t > 8 && t < 20 ? 0.12f * sin((t - 9) * 1.6f) * (float) Math.exp(-(t - 9) * 0.25f) : 0, leave = smooth((t - 50) / 8), tip = 1.32f * smooth((t - 14) / 13) * (1 - smooth((t - 46) / 7)) + 0.03f * sin(t * 0.9f) * smooth((t - 8) / 4), y = HANG + 7.5f * (1 - come) + 8 * leave - jolt, px = -AX * far, pz = cz - AX * far, night = smooth(t / 5) * (1 - smooth((t - 52) / 10));
        patch(m, t, px, 11.6f, pz, 3.0f, night);
        if (leave < 1 && come > 0.01f) {
            float swing = 0.05f * sin(t * 0.35f) * come, high = 12.1f, sky = clamp((y + 4.4f - high) / 4.4f);
            if (y - 2.6f < high) {
                float ct = cos(tip), st = sin(tip); turn(PI / 4, -tip, swing);        // it turns round its two pins
                put(m, ArtificerModels.CRUCIBLE, px - ux * 1.45f * POT, y - uy * 1.45f * POT, pz - uz * 1.45f * POT, POT, -99, 99, 0, 0, sky > 0 && tip < 0.2f ? clamp(sky * 1.15f) : 0);
                float glow = smooth((t - 9) / 8) * (1 - leave);                       // light over the rim, before anything runs
                float mx = px + ux * 0.86f * POT, my = y + uy * 0.86f * POT, mz = pz + uz * 0.86f * POT;
                m.ring(0, 0.01f, alpha(BLUE, glow)); m.ring(0, 0.55f * POT, alpha(0xFF3050B8, glow)); m.ring(0, 0.88f * POT, alpha(ORANGE, glow)); m.ring(0, 1.10f * POT, alpha(PALE, glow)); plain(m, false, mx, my, mz, ux, uy, uz, 14, EVEN);
                m.halo(mx, my, mz, 0.4f, 3.6f, alpha(GOLD, 0.45f * glow));
                turn(PI / 4, 0, swing); put(m, ArtificerModels.BAIL, px, y, pz, POT, -99, (high - y) / POT, 0, 0, 0);
                if (y + 2.05f * POT < high) chain(m, px, y + 2.12f * POT, high + 0.4f, pz, 2.1f, 0.35f * (1 - come) + jolt * 2, t);
            }
        }
        float up = smooth((t - 5) / 8), sink = smooth((t - 62) / 10), wall = 0.22f * STAR; // the mould pushes up out of the ground
        turn(PI / 4, 0, 0);
        if (up > 0 && sink < 1) put(m, ArtificerModels.MOULD, 0, -1.1f * (1 - up) - 1.15f * sink, cz, STAR);
        float fall = drop((t - 24.4f) / 3.6f), tail = drop((t - 47) / 5), lz = LIP * POT, ly = 0.85f * POT, st = sin(Math.min(tip, 1.35f)), ct = cos(tip), ox = lz * ct + ly * st, oy = y + ly * ct - lz * st;
        if (fall > 0 && tail < 1) stream(m, t, px + AX * ox, oy + 0.05f, pz + AX * ox, 0, cz, 0.35f + 0.6f * smooth((t - 30) / 14), tail, fall);
        float e = t - 28, white = smooth((t - 45) / 7);
        if (e > 0 && t < 58) pool(m, t, cz, smooth(e / 13) * 0.985f, (0.10f + 0.80f * smooth((e - 1) / 15)) * wall, 1 - smooth((t - 51) / 4), white);
        if (e > 0 && e < 24) {                                                   // where it strikes: thick arms of night thrown up in a crown, hot at their skin
            int n = m.some(11, 7);
            for (int i = 0; i < n; i++) {
                float a = TAU * (i + 0.4f * rnd(i, 1)) / n, q = clamp(e / (7 + 3 * rnd(i, 2))), out = 0.7f + 3.6f * ease(q) * (0.7f + 0.5f * rnd(i, 3)), h = (2.2f + 1.6f * rnd(i, 4)) * 4 * q * (1 - q) * 0.95f, on = 1 - smooth((q - 0.8f) * 5); if (q >= 1) continue;
                float c = cos(a), s = sin(a);
                for (int k = 0; k < 3; k++) { for (int j = 0; j <= 5; j++) { float f = j / 5f, r = mix(0.5f + 0.5f * out * 0.4f, out, f); m.point(c * r, 0.35f + h * (float) Math.sin(f * 1.9f) * 0.95f, cz + s * r, (k == 0 ? 0.80f : k == 1 ? 0.66f : 0.16f) * (1 - 0.6f * f * f) * (1 - 0.4f * q), alpha(k == 0 ? ORANGE : k == 1 ? NIGHT : 0xFF6F96FF, on * (k == 2 ? 0.8f : 1))); } m.ribbon(SOFT, false, 0, 0.5f); }
                m.sprite(SOFT, false, c * out, 0.35f + h * 0.95f, cz + s * out, 0.52f * (1 - 0.3f * q), 0, alpha(NIGHT, on)); m.sprite(SPARK, false, c * (out + 0.1f), 0.45f + h, cz + s * out, 0.30f, i + t * 0.1f, alpha(PALE, on));
            }
            spray(m, 14, 91, e, 16, 0, 0.6f, cz, 0.75f, 0.42f, 0.1f, 0.14f);
        }
        if (t > 44) cast(m, t, cz, white);
        m.hold(-1);
    }
    /** The falling night, from the lip to the mould between {@code from} and {@code to} (0..1 of the way); the sky in it runs down with it. */
    private static void stream(MagicMesh m, float t, float x, float y, float z, float X, float Z, float floor, float from, float to) {
        final int S = 8; float rows = 9, flow = t * 0.62f, lo = from * rows, hi = to * rows;
        float r = lo; boolean last = false; int guard = 0;
        while (guard++ < 14) {
            float q = r / rows, g = girth(q, t), cx = wayX(x, X, q), cy = wayY(y, floor, q), c = wayX(z, Z, q), v = nightV((r - flow) * 0.2f), lean = clamp(1 - q * 4) * 1.1f;
            for (int k = 0; k <= S; k++) { float a = TAU * k / S, A = cos(a) * g, D = sin(a) * g, bright = 0.80f + 0.20f * sin(a + 0.6f); int col = blend(0xFF000000, blend(0xFFFFFFFF, 0xFFFFD9A0, clamp(0.5f - q * 4)), bright); m.node(cx + AX * A - AX * D * cos(lean), cy + D * sin(lean), c - AX * A - AX * D * cos(lean), nightU(tri(k / 4f) * 0.9f), v, col); }
            if (last) break; float next = (float) Math.floor((r - flow) + 1.0001f) + flow; if (next >= hi) { next = hi; last = true; } r = next;
        }
        m.net(KIT, false, S + 1);
        for (int w = -1; w <= 1; w += 2) for (int k = 0; k < 2; k++) {            // its skin, white hot, along both flanks
            for (int i = 0; i <= 8; i++) { float q = mix(Math.max(from, 0.06f), to, i / 8f), X0 = wayX(x, X, q), Y0 = wayY(y, floor, q), Z0 = wayX(z, Z, q), o = girth(q, t) * 0.97f * w; m.facing(X0, Y0, Z0, EYE); m.point(X0 + EYE[3] * o, Y0 + EYE[4] * o, Z0 + EYE[5] * o, k == 0 ? 0.46f : 0.17f, alpha(k == 0 ? ORANGE : PALE, k == 0 ? 0.9f : 1)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0; i < 5; i++) { float q = frac(t * 0.10f + i * 0.2f); if (q < from || q > to) continue; float a = i * 2.4f; m.facing(wayX(x, X, q), wayY(y, floor, q), wayX(z, Z, q), EYE); float o = girth(q, t) * 1.04f, w = 0.5f * girth(q, t) * sin(a); m.sprite(SPARK, false, wayX(x, X, q) + EYE[0] * o + EYE[3] * w, wayY(y, floor, q) + EYE[1] * o, wayX(z, Z, q) + EYE[2] * o + EYE[5] * w, 0.34f, a + t * 0.05f, WHITE); }
    }
    private static final float[] EYE = new float[10];
    private static float wayX(float a, float b, float q) { return mix(a, b, ease(q * 1.15f)); }
    private static float wayY(float a, float b, float q) { return mix(a, b, 0.25f * q + 0.75f * q * q); }
    private static float girth(float q, float t) { return (1.15f - 0.38f * smooth(q * 1.7f) + 0.60f * smooth((q - 0.86f) / 0.14f)) * (1 + 0.07f * sin(q * 9 - t * 1.1f)); }
    /** What lies in the mould: a heavy body with a round edge that creeps into the five points; {@code hot} 0..1 = it glows up white. */
    private static void pool(MagicMesh m, float t, float cz, float full, float high, float on, float hot) {
        if (full < 0.03f || on <= 0.02f) return;
        final int N = 20;
        for (int i = 0; i <= N; i++) {
            float a = TAU * i / N, room = edge(a) * 0.98f * STAR, r = Math.min(room, full * STAR * (0.95f + 0.06f * sin(a * 3 + t * 0.15f)) * (0.55f + 0.45f * full)), c = cos(a + 0.7854f), s = sin(a + 0.7854f);
            for (int k = 0; k < 4; k++) { float q = k == 0 ? 0 : k == 1 ? 0.55f : k == 2 ? 0.9f : 1, h = k == 3 ? 0.02f : high * (1 + (k == 0 ? 0.30f : k == 1 ? 0.18f : 0) + 0.10f * sin(a * 2 + q * 5 - t * 0.5f)) , X = s * r * q, Z = c * r * q; int col = blend(k > 1 ? 0xFFFFC98A : 0xFFFFFFFF, 0xFFFFFFFF, 0.3f); m.node(X, h, cz + Z, nightU(0.5f + X / 9 + t * 0.004f), nightV(0.5f + Z / 9), alpha(col, 1)); }
        }
        if (hot < 0.5f) m.net(KIT, false, 4); else { m.net(KIT, false, 4); }
        for (int k = 0; k < 2; k++) {                                            // the hot skin round its edge
            for (int i = 0; i <= N; i++) { float a = TAU * i / N, room = edge(a) * 0.98f * STAR, r = Math.min(room, full * STAR * (0.95f + 0.06f * sin(a * 3 + t * 0.15f)) * (0.55f + 0.45f * full)) * 0.94f; m.point(sin(a + 0.7854f) * r, high * 1.02f + 0.04f, cz + cos(a + 0.7854f) * r, k == 0 ? 0.55f : 0.22f, alpha(k == 0 ? ORANGE : PALE, on * (k == 0 ? 0.85f : 1))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        m.sprite(SOFT, true, 0, high + 0.4f, cz, 5.0f, 0, alpha(ORANGE, 0.35f * on));
    }
    /** The star that was cast: white hot in its mould, then upright, night blue inside when it has set; it rings twice and falls to dust from the top. */
    private static void cast(MagicMesh m, float t, float cz, float white) {
        float stand = back((t - 53) / 6), set = smooth((t - 57) / 7), dust = clamp((t - 68) / 11), crack = dust > 0 ? mix(1.0f, -1.0f, dust) : 9, ring = t < 60 ? 0 : (float) Math.exp(-(t - 60) * 0.20f), shake = 0.09f * ring * sin((t - 60) * 2.6f), y = mix(0.55f, 4.35f, stand) + 0.10f * sin(t * 0.2f) * stand, big = 0.92f * STAR * mix(1, 0.86f, stand) * smooth((t - 44) / 2.5f) * (1 - smooth((dust - 0.55f) / 0.33f));
        if (dust < 0.88f) {
            float p = (1 - clamp(stand)) * PI / 2; turn(PI / 4 + shake * 2, p, 0); float hot = 1 - set;
            if (hot > 0.01f || dust > 0) m.halo(0, y, cz, 1.6f, big * 1.7f, alpha(GOLD, (0.35f + 0.5f * hot * white) * (1 - dust)));
            float eaten = clamp(set * 1.02f);
            if (set > 0.01f) put(m, ArtificerModels.CASTNIGHT, 0, y, cz, big, -99, crack, 0, 0, 0);
            if (eaten < 1) { float cut = mix(1.05f, -1.05f, eaten); put(m, ArtificerModels.CAST, 0, y, cz, big * 1.012f, -99, cut, 0.72f, blend(blend(0xFFFF7A1C, 0xFFFFDC70, white), 0xFFFF6A14, set), 0); }
            if (set > 0.05f && dust < 0.9f) for (int i = 0; i < 10; i++) {       // a seam of gold round its rim
                float a = TAU * i / 10, b = TAU * (i + 1) / 10, ra = big * (i % 2 == 0 ? 1.01f : 0.46f), rb = big * (i % 2 == 0 ? 0.46f : 1.01f), top = Math.max(cos(a) * ra, cos(b) * rb) / big, on = smooth(set * 3) * clamp((crack - top) * 9 + 0.5f); if (on <= 0.02f) continue;
                m.point(sx * sin(a) * ra + ux * cos(a) * ra, y + sy * sin(a) * ra + uy * cos(a) * ra, cz + sz * sin(a) * ra + uz * cos(a) * ra, 0.13f, alpha(GOLD, on)); m.point(sx * sin(b) * rb + ux * cos(b) * rb, y + sy * sin(b) * rb + uy * cos(b) * rb, cz + sz * sin(b) * rb + uz * cos(b) * rb, 0.13f, alpha(GOLD, on)); m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
        if (dust > 0 && dust < 0.8f) {                                              // it burns down from its tip: a seam of embers where it is being eaten
            float w = big * (crack > 0.31f ? 0.33f * (1 - crack) / 0.69f : crack > 0 ? 0.95f : crack > -0.35f ? 0.52f : 0.62f), Y = y + crack * big;
            m.halo(0, Y, cz, 0.5f, w * 1.6f, alpha(GOLD, 0.6f)); for (int k = 0; k < 2; k++) { for (int i = 0; i <= 5; i++) { float q = (i / 5f * 2 - 1) * w; m.point(AX * q, Y + 0.12f * sin(i * 2.1f + t), cz - AX * q, (k == 0 ? 0.36f : 0.14f) * (i % 5 == 0 ? 0.4f : 1), alpha(k == 0 ? ORANGE : PALE, 1)); } m.ribbon(SOFT, false, 0, 0.5f); }
        }
        for (int k = 0; k < 2; k++) { float e = (t - 60 - 4 * k) / 9; if (e <= 0 || e >= 1) continue; float r = 1.5f + 5.5f * ease(e), on = 0.75f * (1 - e) * smooth(e * 5); for (int i = 0; i <= 24; i++) { float a = TAU * i / 24; m.point(AX * cos(a) * r, y + sin(a) * r, cz - AX * cos(a) * r, 0.30f * (1 - 0.5f * e), alpha(ORANGE, y + sin(a) * r < 0.1f ? 0 : on)); } m.ribbon(SOFT, false, 0, 0.5f); }
        if (t > 67.5f) for (int i = 0; i < m.some(34, 18); i++) {                // dust, and small stars in it
            float lvl = rnd(i, 21) * 2 - 1, start = 68 + 5.5f * (1 - lvl) * 0.9f, f = Math.min((t - start) / 8.5f, 1) * Math.max(1, 1 + (t - 76) * 0.12f); if (f <= 0 || f >= 1) continue; float a = i * 2.4f, wide = big * 0.62f * (1 - 0.6f * Math.abs(lvl)) * (rnd(i, 22) * 2 - 1), drift = 1.2f * f;
            float X = AX * wide + cos(a) * drift, Y = Math.max(0.1f, y + lvl * big * 0.9f - 2.4f * f * f + 0.5f * f), Z = cz - AX * wide + sin(a) * drift;
            if (i % 3 == 0) puff(m, i, f, X, Y, Z, 0.95f, i % 2 == 0 ? 0xFF8C8AE6 : 0xFFF4B858, 0xFF4A3488, 0.75f); else m.sprite(SPARK, false, X, Y, Z, (0.18f + 0.22f * rnd(i, 23)) * sin(PI * Math.min(1, f + 0.2f)), a + t * 0.1f, alpha(i % 2 == 0 ? GOLD : PALE, 1 - f * f));
        }
    }

    // ---- struck_while_hot
    /** They hold a glowing bar out with the tongs, the hammer goes up, and the blow bends it: a low wide fan of small stars shoots out under the hammer, hops once over the ground and bursts. Then the bent bar is held up and looked at. */
    private static void strike(MagicMesh m, float t) {
        if (t >= 40) return;
        float in = smooth((t - 0.8f) / 2.5f), out = smooth((t - 33) / 6), e = t - 13, hit = e > 0 ? (float) Math.exp(-e * 0.45f) : 0, look = smooth((t - 18) / 6) * (1 - out);
        float hx = 0.36f, hy = mix(mix(0.95f, 1.12f, in), 1.72f, look), hz = mix(mix(0.45f, 0.98f, in), 0.80f, look), hot = e < 0 ? 0.90f + 0.05f * sin(t * 0.8f) : Math.max(0.42f, 1 - e * 0.024f);
        // the bar runs from the tongs across the front of them; the blow folds it round the hammer
        float bent = e > 0 ? 0.95f * back(e / 2.5f) : 0, len = 0.29f, ang = mix(0.0f, 0.75f, look), X = hx, Y = hy, Z = hz + 0.34f, jolt = 0.10f * hit * sin(e * 2.6f); int n = 7;
        float tx = X, ty = Y - 0.02f, tz = Z;
        for (int s = -1; s <= 1; s += 2) { turn(PI + (s < 0 ? PI : 0), 0, 0); float open = 0.10f * s * (1 - in * 0.55f); along(0, 0.10f + 0.3f * look, -1, 0, 0, 1); float c = cos(open), q = sin(open), ax = sx * c + ux * q * s * 0, k = 0.26f; if (s < 0) { sx = -sx; sy = -sy; sz = -sz; fx = -fx; fy = -fy; fz = -fz; } put(m, ArtificerModels.TONG, tx, ty, tz - 0.06f, k * in * (1 - out)); }
        float gone = out;
        m.halo(X - 0.6f, Y, Z, 0.2f, 1.1f * in * (1 - gone), alpha(ORANGE, 0.45f * hot));
        float px = X + 0.18f, py = Y, pz = Z, a = ang; int half = n / 2;
        for (int i = 0; i < n; i++) {
            float turnBy = bent / n * (1 + 0.9f * (1 - Math.abs(i - half) / (float) half)); a += i == 0 ? 0 : -turnBy * 0.95f;
            float dx = -cos(a) * 0.78f, dy = sin(a) + jolt * (i / (float) n), dz = cos(a) * 0.62f, l = len * in * (1 - gone); along(dx, dy, dz, 0.62f, 0, 0.78f); if (l < 0.02f) break;
            float warm = clamp(hot * (0.62f + 0.30f * smooth(i / (float) (n - 1) * 2.2f)));
            put(m, ArtificerModels.BAR, px, py, pz, 0.36f, -99, 99, mix(0.84f, 0.95f, warm), heat(warm), 0); px += dx * l; py += dy * l; pz += dz * l;
        }
        if (e < -0.5f && t > 3) for (int i = 0; i < 5; i++) { float q = frac(t * 0.16f + i * 0.2f); m.sprite(SPARK, false, X - 0.5f - 0.25f * i, Y + 0.12f + 0.55f * q, Z + 0.1f, 0.10f * (1 - q), i, alpha(GOLD, 1 - q)); }   // scale floats up from it
        if (e <= 0) return;
        float bx = -0.22f, by = 1.15f, bz = 1.72f;                                 // where the hammer meets it
        if (e < 7) { float f = e / 7, r = 0.7f + 1.7f * ease(f); m.sprite(SOFT, false, bx, by, bz, r * 1.6f, 0, alpha(ORANGE, 0.9f * (1 - f))); m.sprite(SOFT, false, bx, by, bz, r * 0.8f, 0, alpha(PALE, 1 - f)); m.sprite(SPARK, false, bx, by, bz, r * 1.7f, 0.4f, alpha(WHITE, 1 - f));
            for (int i = 0; i < 7; i++) { float w = (i / 6f * 2 - 1) * 1.3f, l = (1.8f + 0.8f * rnd(i, 79)) * ease(f * 1.6f); tongue(m, bx, by, bz, sin(w) * l, 0.35f * l * (1 + rnd(i, 78)), cos(w) * l, 0, 0.3f * l, 0, 0.42f * (1 - 0.6f * f), e * 0.2f + i, 0xFFF0640E, PALE, 1 - f * f); } }
        float roll = (e - 1.5f) / 14;                                             // and the heat of the blow runs out over the ground as a fan of high flames, right through whoever stands there
        if (roll > 0 && roll < 1) for (int i = 0, w = m.some(9, 6); i < w; i++) {
            float at = ((i + 0.5f) / w * 2 - 1) * 0.85f, r = 1.9f + 4.9f * ease(roll) * (0.92f + 0.16f * rnd(i, 81)), high = (1.7f + 0.9f * rnd(i, 82)) * smooth(roll * 5) * (1 - 0.35f * roll), on = 1 - smooth((roll - 0.62f) / 0.38f), s = sin(at), c = cos(at);
            tongue(m, s * r, -0.35f, c * r, s * 0.75f, high + 0.35f, c * 0.75f, -s * 0.35f, 0.25f * high, -c * 0.35f, 0.75f + 0.55f * roll, e * 0.22f + i, 0xFFF0640E, 0xFFFFB63C, on);
            if (i % 2 == 0) m.sprite(SOFT, false, s * r, 0.25f, c * r, 1.0f, 0, alpha(ORANGE, 0.55f * on));
        }
        int k = m.some(15, 10);
        for (int i = 0; i < k; i++) {                                            // the stars: out in a fan, down, one hop, a last small burst
            float side = (i + 0.5f) / k * 2 - 1, way = side * 0.86f + 0.10f * (rnd(i, 71) - 0.5f), far = (i % 2 == 0 ? 7.1f : 5.0f) * (0.86f + 0.24f * rnd(i, 72)), start = 1.9f * rnd(i, 73), life = 10.5f + 3 * rnd(i, 74), f = (e - start) / life; if (f <= 0 || f >= 1.35f) continue;
            float s = sin(way), c = cos(way), g = 1.25f + 1.35f * rnd(i, 75), size = (i % 3 == 0 ? 0.86f : 0.60f) * (0.85f + 0.3f * rnd(i, 76)), q = Math.min(1, f);
            if (f < 1) {
                int N = 5; for (int w = 0; w < 2; w++) { for (int j = 0; j <= N; j++) { float b = Math.max(0, q - (0.36f - 0.12f * q) * (1 - j / (float) N)), r = far * run(b); m.point(bx * (1 - b) + s * r, arc(b, by, g), bz * (1 - b) + 0.5f * b + c * r, size * (w == 0 ? 0.95f : 0.45f) * (0.10f + 0.90f * j / N), alpha(w == 0 ? blend(CHERRY, ORANGE, j / (float) N) : 0xFFFFD257, j / (float) N * (1 - 0.35f * q))); } m.ribbon(SOFT, false, 0, 0.5f); }
                float r = far * run(q), x = bx * (1 - q) + s * r, y = arc(q, by, g), z = bz * (1 - q) + 0.5f * q + c * r; turn(way + e * 0.5f, 0.3f * e, i + e * 0.4f);
                m.sprite(SOFT, false, x, y, z, size * 1.5f, 0, alpha(ORANGE, 0.55f)); put(m, ArtificerModels.SPARK, x, y, z, size * (1 - 0.25f * q), -99, 99, 0.55f, 0xFFFFE27A, 0);
                float land = Math.abs(q - 0.56f) / 0.07f; if (land < 1) { m.sprite(SOFT, false, x, 0.12f, z, 0.5f * (1 - land), 0, alpha(ORANGE, 0.8f)); m.sprite(SPARK, false, x, 0.22f, z, 0.45f * (1 - land), i, alpha(PALE, 1)); }
            } else {
                float b = (f - 1) / 0.35f, x = s * far, z = 0.5f + c * far, on = 1 - b; m.sprite(SOFT, false, x, 0.45f, z, 1.6f * ease(b) + 0.4f, 0, alpha(ORANGE, 0.8f * on)); m.sprite(SPARK, false, x, 0.45f, z, 1.6f * (0.5f + 0.5f * ease(b)), i, alpha(i % 2 == 0 ? WHITE : GOLD, on));
                for (int j = 0; j < 4; j++) { float v = j * PI / 2 + i, o = 0.75f * ease(b); m.sprite(SPARK, false, x + cos(v) * o, 0.35f + 0.5f * Math.abs(sin(v)) * o + 0.2f * b, z + sin(v) * o, 0.14f * on, v, alpha(GOLD, on)); }
            }
        }
    }
    /** How far out a spark is after {@code f} of its life, and how high: thrown, one bounce at 0.56, a small hop. */
    private static float run(float f) { return f * (1.45f - 0.45f * f); }
    private static float arc(float f, float y, float up) { if (f < 0.56f) { float q = f / 0.56f; return y * (1 - q * q) + 0.12f + up * 2.2f * q * (1 - q); } float q = (f - 0.56f) / 0.44f; return 0.12f + up * 1.9f * q * (1 - q) + 0.23f * q; }
    // ---- end struck_while_hot

    // ---- lucky_iron
    private static final float[] SPOT = {-1.6f, 8.5f, 1.4f, 10, -0.5f, 12.5f, 2.2f, 13}, P = new float[3];
    /** One horseshoe, middle in x y z, on the axes of the pen; {@code shut} 0..1 = its two halves have closed round what is in it. */
    private static void shoe(MagicMesh m, float x, float y, float z, float size, float shut, float hot, float gone) {
        if (size < 0.02f || gone >= 1) return;
        float Sx = sx, Sy = sy, Sz = sz, Ux = ux, Uy = uy, Uz = uz, Fx = fx, Fy = fy, Fz = fz, X = x + ux * size, Y = y + uy * size, Z = z + uz * size;
        for (int k = 1; k >= -1; k -= 2) {
            float a = 0.52f * shut * k, c = cos(a), s = sin(a);
            ux = Ux * c + Sx * s; uy = Uy * c + Sy * s; uz = Uz * c + Sz * s; sx = (Sx * c - Ux * s) * k; sy = (Sy * c - Uy * s) * k; sz = (Sz * c - Uz * s) * k;
            metal(m, ArtificerModels.SHOE, X - ux * size, Y - uy * size, Z - uz * size, size, hot, gone);
        }
        sx = Sx; sy = Sy; sz = Sz; ux = Ux; uy = Uy; uz = Uz; fx = Fx; fy = Fy; fz = Fz;
    }
    /** Where the {@code i}th is, {@code f} 0..1 of its high lazy arc from the forge hand to the spot. */
    private static void toss(int i, float f, float x, float y, float z) { P[0] = mix(0.35f, x, f); P[1] = mix(2.0f, y, f) + (3.6f + 0.5f * (i % 2)) * 4 * f * (1 - f); P[2] = mix(0.8f, z, f); }

    /** Four horseshoes from the fingers of the forge arm, thrown high; each falls round a foe like on a peg, springs up, claps shut round it with a ping, cools from yellow over red to blue black and drops off. */
    private static void lucky(MagicMesh m, float t) {
        if (t >= 44) return;
        boolean own = m.places <= 0;
        for (int i = 0; i < 4; i++) {
            int j = own ? i : i % m.places, twin = own ? 0 : i / m.places; float x = own ? SPOT[i * 2] : m.place[j * 3], floor = own ? 0 : m.place[j * 3 + 1], z = own ? SPOT[i * 2 + 1] : m.place[j * 3 + 2];
            float go = 9.9f + 0.45f * i, land = 15 + 1.0f * i, e = t - land, hot = 0.80f - 0.80f * smooth((t - 24 - 0.5f * i) / 12), gone = smooth((t - 39.2f - 0.4f * i) / 3.4f), yaw = (i % 2 == 0 ? 1 : -1) * (1.05f + 0.15f * i), flat = PI / 2 - 0.42f, big = 1.22f - 0.10f * twin; if (gone >= 1) continue;
            if (t < go) {                                                        // on its finger; it swings with the arm, the tapped one jumps
                float in = back((t - 0.6f - 0.4f * i) / 2.6f), arm = t < 5.6f ? 0 : t < 7.8f ? smooth((t - 5.6f) / 2.2f) : 1 - drop((t - 7.8f) / 2.4f) * 1.8f, tap = i == 0 && t > 5 ? 0.5f * (float) Math.exp(-(t - 5) * 0.6f) * sin((t - 5) * 2.6f) : 0;
                float hy = 1.28f - 0.28f * arm + (arm < 0 ? -0.9f * arm : 0), hz = 0.78f - 1.15f * arm; turn(PI / 2 * 0.8f, 0.0f, 0.16f * (i - 1.5f) + tap); if (in > 0) { shoe(m, 0.12f + 0.16f * i, hy - 0.30f, hz + 0.09f * (i - 1.5f), 0.34f * in, 0, 0.92f, 0); m.halo(0.12f + 0.16f * i, hy - 0.35f, hz, 0.1f, 0.5f * in, alpha(ORANGE, 0.35f)); }
                if (i == 0 && t > 5 && t < 9) { float q = (t - 5) / 4; m.sprite(SPARK, false, 0.1f, hy - 0.45f, hz, 0.42f * (1 - q), q, alpha(WHITE, 1)); }
                continue;
            }
            if (e < 0) {
                float f = (t - go) / (land - go); toss(i, f, x, floor + 0.35f, z); float X = P[0], Y = P[1], Z = P[2];
                for (int k = 0; k < 2; k++) { for (int n = 0; n <= 7; n++) { float q = Math.max(0, f - 0.42f * (1 - n / 7f)); toss(i, q, x, floor + 0.35f, z); m.point(P[0], P[1], P[2], (k == 0 ? 0.55f : 0.24f) * (0.08f + 0.92f * n / 7), alpha(k == 0 ? blend(CHERRY, ORANGE, n / 7f) : 0xFFFFD65A, n / 7f)); } m.ribbon(SOFT, false, 0, 0.5f); }
                m.halo(X, Y, Z, 0.4f, 1.9f, alpha(ORANGE, 0.5f)); turn(yaw, flat - (1 - f) * TAU * 1.5f, 0); shoe(m, X, Y, Z, mix(0.34f, big, smooth(f * 2.2f)), 0, 0.80f, 0); continue;
            }
            // round the foe: down to the ground, up again, and shut
            float b = e / 6, Y = b < 1 ? mix(0.35f, 1.25f + 0.35f * twin, b) + 1.75f * 4 * b * (1 - b) * 0.8f : 1.25f + 0.35f * twin, shut = drop((e - 5.0f) / 1.3f), c = e - 6.3f, off = clamp((t - 35.5f - 0.5f * i) / 3.2f), rattle = (c > 0 ? 0.16f * (float) Math.exp(-c * 0.4f) * sin(c * 2.8f) : 0.22f * sin(b * 6.3f) * clamp(1 - b)) + 0.5f * off;
            Y = floor + mix(Y, 0.16f, off * off); turn(yaw, mix(flat + rattle, PI / 2, off), 0);
            m.sprite(SOFT, false, x, Y, z, 1.9f, 0, alpha(blend(CHERRY, ORANGE, hot), 0.40f * clamp(hot * 1.6f))); m.halo(x, Y, z, -0.6f, 2.3f, alpha(ORANGE, 0.5f * hot));
            shoe(m, x - ux * 0.16f, Y, z - uz * 0.16f, big, shut * (1 - off), Math.max(hot, c > 0 && c < 5 ? 1 - c * 0.12f : 0), gone);
            if (e < 9) { for (int k = 0; k < m.some(6, 4); k++) { float a = k * 1.05f + i, r = 0.8f + 1.0f * ease(e / 8); puff(m, k, e / 9, x + cos(a) * r, floor + 0.25f + 0.03f * e, z + sin(a) * r, 0.42f, 0xFFD9C09C, 0xFF7A5A44, 0.6f); } spray(m, 6, 101 + i, e, 9, x, floor + 0.2f, z, 0.30f, 0.34f, floor + 0.08f, 0.12f); }
            if (c > 0 && c < 7) {                                                // ping
                float q = c / 7, r = 0.7f + 1.5f * ease(q), X = x - ux * big * 1.0f, Z = z - uz * big * 1.0f, W = Y - uy * big; m.sprite(SOFT, false, X, W, Z, r * 0.8f, 0, alpha(ORANGE, 0.9f * (1 - q))); m.sprite(SPARK, false, X, W, Z, r, 0.2f, alpha(WHITE, 1 - q * q)); m.sprite(SPARK, false, X, W, Z, r * 0.6f, 0.98f, alpha(GOLD, 1 - q * q)); spray(m, 8, 111 + i, c, 8, X, W, Z, 0.26f, 0.42f, floor + 0.08f, 0.11f);
            }
            if (hot > 0.05f && c > 2 && t < 34) for (int k = 0; k < 3; k++) { float q = frac(t * 0.06f + k * 0.33f + i * 0.2f), a = k * 2.1f + i; tongue(m, x + cos(a) * big * 0.8f, Y, z + sin(a) * big * 0.8f, 0.1f * sin(t * 0.5f + k), 0.7f * hot + 0.2f, 0, 0, 0.2f, 0, 0.17f * (0.4f + hot), t * 0.08f + k, 0xFFE8500E, PALE, hot * (0.6f + 0.4f * sin(q * 6.3f))); }
        }
    }
    // ---- end lucky_iron

    // ---- the_quenching_trough
    /** A long oak trough bumps down, dark water with mirrored stars in it. Tongs lower a white-hot horn of star metal: thick white steam wells over the rim, rolls low over the ground and climbs in slow swelling heads with light in them; the horn comes out dark blue and shining. */
    private static void trough(MagicMesh m, float t) {
        if (t >= 58) return;
        final float cz = 8, S = 1.55f; m.hold(cz); float yaw = 0.62f;
        float fall = drop((t - 0.5f) / 4.5f), e = t - 5, bump = e > 0 ? 0.34f * (float) Math.exp(-e * 0.42f) * Math.abs(sin(e * 1.15f)) : 0, leave = smooth((t - 50) / 7), y = 9 * (1 - fall) + bump - 2.3f * leave, tilt = e > 0 ? 0.07f * (float) Math.exp(-e * 0.4f) * sin(e * 1.15f) : 0.05f;
        if (t > 0.5f && leave < 1) { turn(yaw, 0, tilt); put(m, ArtificerModels.TROUGH, 0, y, cz, S * smooth((t - 0.5f) / 1.5f)); }
        float wx = cos(yaw), wz = -sin(yaw), vx = sin(yaw), vz = cos(yaw);
        if (leave < 1) {                                                         // the water: night with stars, it slops at the bump and boils when the horn is in
            float boil = span(t, 17.5f, 20, 34, 42), level = y + 1.08f * S; int A = 8;
            for (int i = 0; i <= A; i++) for (int k = 0; k <= 2; k++) { float p = (i / (float) A * 2 - 1) * 2.12f * S, q = (k - 1) * 0.76f * S, h = 0.14f * bump * sin(p * 2 + e * 2) + boil * 0.13f * sin(p * 3.1f + k * 2 + t * 1.7f); m.node(wx * p + vx * q, level + h - (k == 1 ? 0 : 0.03f), cz + wz * p + vz * q, nightU(0.5f + p * 0.13f), nightV(0.4f + q * 0.13f + t * 0.004f), blend(0xFFFFFFFF, 0xFFFFC890, boil * 0.6f)); }
            m.net(KIT, false, 3);
            for (int i = 0; i < 5; i++) { float p = (rnd(i, 1) * 2 - 1) * 1.9f * S, q = (rnd(i, 2) * 2 - 1) * 0.5f * S; m.sprite(SPARK, false, wx * p + vx * q, level + 0.12f, cz + wz * p + vz * q, 0.26f * (0.7f + 0.3f * sin(t * 0.7f + i * 2)) * (1 - leave) * fall, i, alpha(PALE, 1)); }
        }
        if (e > 0 && e < 9) for (int i = 0; i < m.some(12, 7); i++) { float p = (i / 11f * 2 - 1) * 2.4f * S, s = i % 2 * 2 - 1, r = (1.1f + 1.3f * ease(e / 8)) * s * S; puff(m, i, e / 9, wx * p + vx * r, 0.3f + 0.03f * e, cz + wz * p + vz * r, 0.8f, 0xFFD8BE98, 0xFF76543A, 0.75f); }
        // the horn in its tongs
        float in = smooth((t - 7) / 4), dip = drop((t - 15) / 3), up = smooth((t - 36) / 8), away = smooth((t - 49) / 7), hy = mix(mix(9.5f, 4.6f, in), 0.35f, dip); hy = mix(hy, 3.4f, up) + 6.5f * away; float cold = smooth((t - 21) / 8), size = 1.75f;
        if (in > 0 && away < 1) {
            float sway = 0.05f * sin(t * 0.4f), top = hy + 2.05f * size, tx = wx * 0.62f * size, tz = wz * 0.62f * size; turn(yaw, 0.06f * sin(t * 0.3f), sway); float gone = smooth(away * 1.3f);
            if (cold < 1) { m.halo(0, hy + 1.2f * size, cz, 0.6f, 3.4f, alpha(ORANGE, 0.65f * (1 - cold))); m.sprite(SOFT, false, 0, hy + 1.1f * size, cz, 1.9f, 0, alpha(ORANGE, 0.45f * (1 - cold))); }
            if (cold < 0.98f) metal(m, ArtificerModels.HORNHOT, -0.3f * wx, hy, cz - 0.3f * wz, size, mix(0.80f, 0.28f, cold), gone); else { put(m, ArtificerModels.HORN, -0.3f * wx, hy, cz - 0.3f * wz, size, -99, 99, 0.22f, 0xFF6FA0FF, gone); float shine = smooth((t - 38) / 5) * (1 - gone); m.halo(0, hy + 1.1f * size, cz, 0.7f, 3.1f, alpha(0xFF7FA8FF, 0.75f * shine)); for (int i = 0; i < 4; i++) m.sprite(SPARK, false, wx * (0.35f * i - 0.4f), hy + (0.5f + 0.5f * i) * size, cz + wz * (0.35f * i - 0.4f) + 0.45f, 0.42f * shine * Math.max(0, sin(t * 0.45f - i * 1.1f)), 0.2f, WHITE); }
            pair(m, 0.30f * tx, top - 0.10f, cz + 0.30f * tz, yaw + PI / 2, 0, 0, 1.2f, 0.13f + 0.10f * (1 - in), 0, gone); for (int k = 0; k < 6; k += 3) thread(m, t, 0.36f, 1.55f, 0.7f, ENDS[k], ENDS[k + 1], ENDS[k + 2], 1.3f, in * (1 - gone));
            if (t < 17.5f && t > 8) for (int i = 0; i < 3; i++) { float a = i * 2.1f + t * 0.1f; tongue(m, cos(a) * 0.4f, hy + (0.7f + 0.8f * i) , cz + sin(a) * 0.4f, 0.1f, 1.0f, 0, 0.2f * sin(t * 0.5f + i), 0.4f, 0, 0.28f, t * 0.09f + i, 0xFFF0700E, PALE, in * 0.9f); }
        }
        // steam: it wells over the long sides, rolls out low, and heads climb out of the middle
        float s = t - 17.6f; if (s > 0) {
            float all = 1 - smooth((t - 44) / 13); int n = m.some(30, 16);
            for (int i = 0; i < n; i++) {
                float f = frac(rnd(i, 31) + s / 21f), born = s - f * 21; if (born < 0) { f = s / 21f * (0.55f + 0.45f * rnd(i, 32)); }
                int side = i % 2 * 2 - 1; float p = (rnd(i, 33) * 2 - 1) * 2.2f * S, out = 1.0f * S + 4.6f * ease(f * 0.9f) * (0.75f + 0.4f * rnd(i, 34)), lift = 1.35f * S * (1 - smooth(f * 3.2f)) + 0.35f + 0.9f * f, spread = 1 + 0.45f * f, x = wx * p * spread + vx * out * side, z = cz + wz * p * spread + vz * out * side, h = (0.85f + 1.15f * smooth(f * 1.6f)) * (0.8f + 0.45f * rnd(i, 35)), on = all * smooth(f * 9 + 0.15f) * (1 - smooth((f - 0.72f) / 0.28f));
                steam(m, i, x, lift + 0.35f * h, z, h, on, 0.45f * (1 - smooth(f * 2.4f)) * (1 - cold * 0.6f), t);
            }
            n = m.some(16, 9);
            for (int i = 0; i < n; i++) {                                        // the heads
                float late = 1.1f * i, u = s - late * 0.7f; if (u <= 0) continue; float f = u / (15 + 5 * rnd(i, 41)); if (f >= 1) continue; float a = i * 2.4f, r = 0.5f + 1.3f * rnd(i, 42), rise = 1.7f + 5.0f * ease(f) * (0.75f + 0.35f * rnd(i, 43)), h = 0.9f + 1.5f * smooth(f * 1.5f);
                float p = cos(a) * r * 1.6f; steam(m, i + 50, wx * p + vx * sin(a) * r * 0.7f, rise, cz + wz * p + vz * sin(a) * r * 0.7f, h, all * smooth(f * 7) * (1 - smooth((f - 0.6f) / 0.4f)), 0.75f * (1 - smooth(f * 1.7f)), t);
            }
            if (s < 9) spray(m, 14, 131, s, 9, 0, 1.2f * S, cz, 0.42f, 0.75f, 0.1f, 0.13f);
            n = m.some(18, 9);
            for (int i = 0; i < n; i++) {                                        // cold star water rains out of it
                float u = frac(rnd(i, 51) + t * 0.075f), a = i * 2.4f, r = 4.6f * (float) Math.sqrt(rnd(i, 52)), Y = 5.2f - 5.1f * u * u, on = smooth((s - 5) / 4) * all * smooth(u * 6); if (on < 0.03f) continue; float x = cos(a) * r, z = cz + sin(a) * r;
                m.point(x, Y + 0.55f * u + 0.1f, z, 0.03f, alpha(BLUE, 0)); m.point(x, Y, z, 0.09f, alpha(0xFF2C5BD0, on)); m.ribbon(SOFT, false, 0, 0.5f); m.sprite(SPARK, false, x, Y, z, 0.17f, i, alpha(0xFFD6E4FF, on)); if (u > 0.94f) m.sprite(SOFT, false, x, 0.08f, z, 0.35f, 0, alpha(0xFF5C86EA, on));
            }
        }
        m.hold(-1);
    }
    /** One head of steam: a grey-blue shade under it, the white body, and warm light inside while the metal is hot. */
    private static void steam(MagicMesh m, int i, float x, float y, float z, float h, float on, float warm, float t) {
        if (on <= 0.03f) return; y = Math.max(y, h * 0.55f);
        m.sprite(SOFT, false, x, y - 0.22f * h, z, h * 1.45f, 0, alpha(blend(0xFF5E6E96, 0xFFE07A2A, warm), 0.62f * on)); m.sprite(i % 4 == 0 ? SMOKE : CLOUD, false, x, y, z, h, i * 1.9f + t * (i % 2 == 0 ? 0.012f : -0.012f), alpha(blend(blend(0xFF94A3C6, 0xFFEEF3FF, clamp(0.15f + 0.95f * rnd(i, 167))), 0xFFFFC27A, warm), 0.80f * on));
    }
    /** A rein of warm light from the forge hand to the end of a big thing it moves; it sags and hums. */
    private static void thread(MagicMesh m, float t, float ax, float ay, float az, float bx, float by, float bz, float sag, float on) {
        if (on <= 0.02f) return;
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(mix(ax, bx, f), mix(ay, by, f) - sag * 4 * f * (1 - f) + 0.05f * sin(f * 9 - t * 1.3f), mix(az, bz, f), (k == 0 ? 0.20f : 0.075f) * (0.5f + 0.5f * f), alpha(k == 0 ? ORANGE : PALE, on * (k == 0 ? 0.75f : 1))); } m.ribbon(SOFT, false, 0, 0.5f); }
        m.sprite(SOFT, false, bx, by, bz, 0.45f, 0, alpha(GOLD, 0.8f * on)); m.sprite(SPARK, false, bx, by, bz, 0.38f, t * 0.05f, alpha(WHITE, on));
    }
    // ---- end the_quenching_trough

    // ---- drawn_wire
    private static final float HOLE = 1.15f, GATE = 2.25f, LONG = 21;
    /** Height of the drawn wire at {@code z}: it hums, sags a little, and carries the one slow wave of the pluck. */
    private static float wave(float z, float t) {
        float e = t - 19, w = (z - GATE) / LONG, hum = 0.05f * sin(z * 2.2f + t * 4.1f) * span(t, 13, 14, 16, 20) * clamp(w * 6); if (e <= 0) return HOLE + 0.10f * w + hum;
        float grown = smooth(e / 3) * (float) Math.exp(-Math.max(0, e - 4) * 0.14f), ends = clamp(w * 5) * clamp((1 - w) * 5); return HOLE + 0.10f * w + (0.55f + 0.95f * sin(z * 0.72f - e * 0.62f)) * grown * ends + hum;
    }
    /** A steel plate with one bright hole in its frame, a glowing lump behind it. Small tongs bite what sticks out and fly down the whole line with it: a wire of white light, tight and singing. Plucked once, a slow wave runs down it with a star at every knot; it cools from its end and breaks. */
    private static void wire(MagicMesh m, float t) {
        if (t >= 44) return;
        float in = back((t - 0.6f) / 3.4f), leave = smooth((t - 36) / 6), f = clamp((t - 10.6f) / 3.4f), reach = GATE + 0.45f * smooth((t - 6) / 3) + (LONG - 0.45f) * f * f * (3 - 2 * f), y = -2.4f * (1 - clamp(in)) + 0.10f * (in - clamp(in)) * 4;
        turn(0, 0, 0);
        if (in > 0.02f && leave < 1) { put(m, ArtificerModels.BENCH, 0, y - 2.4f * leave, GATE, 1); put(m, ArtificerModels.PLATE, 0, y - 2.4f * leave + HOLE, GATE, 1); }
        float used = clamp((t - 10.6f) / 5), lump = 0.47f * smooth((t - 2.6f) / 2.6f) * (1 - 0.72f * used) * (1 - smooth((t - 27) / 7)), warm = 1 - 0.7f * smooth((t - 22) / 8);
        if (lump > 0.02f) {                                                      // the lump: round and soft, drawn to a point where the hole swallows it
            float Z = GATE - 0.95f + 0.14f * used, b = 1 + 0.05f * sin(t * 0.9f); m.halo(0, HOLE, Z, 0.4f, lump * 3.4f, alpha(ORANGE, 0.7f * warm)); m.sprite(SOFT, false, 0, HOLE, Z, lump * 2.0f, 0, alpha(ORANGE, 0.6f * warm));
            for (int k = 0; k <= 5; k++) { float q = k / 5f, r = lump * b * (float) Math.sqrt(Math.max(0, 1 - (2 * q - 1) * (2 * q - 1))) * (q > 0.75f ? 0.8f : 1); m.ring(-lump * 1.05f + q * (0.95f - 0.14f * used + lump * 1.05f), Math.max(r, k == 5 ? 0.07f : 0), blend(blend(0xFFFFE488, 0xFFFF8A1E, Math.abs(q - 0.5f) * 1.5f), CHERRY, 1 - warm)); }
            m.turned(SOFT, false, 0, HOLE, Z, 0, 0, 1, 9, 0, 0, 0.5f, 0.5f, 0, EVEN);
            for (int i = 0; i < 4; i++) { float a = 0.5f + i * 0.75f; tongue(m, cos(a) * lump * 0.8f, HOLE + sin(a) * lump * 0.7f, Z, cos(a) * 0.3f, 0.6f * warm, -0.35f, 0.12f * sin(t * 0.5f + i), 0.25f, 0, 0.20f * (lump + 0.4f), t * 0.09f + i * 0.4f, 0xFFF0640E, PALE, warm); }
        }
        float glow = smooth((t - 4) / 3) * (1 - smooth((t - 32) / 4)); m.halo(0, HOLE, GATE + 0.12f, 0.1f, 1.0f * glow * (1 + f * (1 - used) * 1.5f), alpha(PALE, 1)); m.sprite(SPARK, false, 0, HOLE, GATE + 0.16f, (0.45f + 0.75f * f * (1 - smooth((t - 16) / 4))) * glow, t * 0.08f, alpha(WHITE, 1));
        if (t < 6) return;
        // the wire: orange round it, gold, white in the middle; the cold creeps back from the far end and it breaks behind itself
        float cold = t < 25 ? 9 : 1 - 1.35f * smooth((t - 25) / 10), snapped = t < 29 ? 9 : 1 - 1.05f * clamp((t - 29) / 9), last = Math.min(reach, GATE + LONG * clamp(snapped)); int n = m.some(34, 22);
        if (last > GATE + 0.1f) for (int k = 0; k < 3; k++) {
            for (int i = 0; i <= n; i++) { float w = i / (float) n, z = mix(GATE, last, w), h = clamp((cold - (z - GATE) / LONG) * 2.6f + 0.1f), hot = 0.15f + 0.8f * h; m.point(0, wave(z, t), z, k == 0 ? 0.58f * (0.45f + 0.55f * h) : k == 1 ? 0.24f : 0.11f, k == 0 ? alpha(blend(0xFF5A1A20, ORANGE, h), 0.35f + 0.45f * h) : k == 1 ? blend(0xFF26305E, heat(hot), smooth(h * 3)) : alpha(blend(CHERRY, WHITE, h * h), smooth(h * 2.2f))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        if (t < 17.5f) {                                                         // the pincers that pull it
            float open = 0.34f * (1 - smooth((t - 7.5f) / 1.5f)) + 0.6f * smooth((t - 14.2f) / 1.2f), z = Math.max(reach, GATE + 0.45f) + 1.1f * (1 - smooth((t - 5.5f) / 2.5f)) + 1.0f * smooth((t - 14.4f) / 2.5f), on = smooth((t - 5) / 1.5f) * (1 - smooth((t - 15) / 2.4f)), size = 0.62f * on;
            for (int s = 1; s >= -1; s -= 2) { sx = 0; sy = -s; sz = 0; ux = 0; uy = 0; uz = 1; fx = -s; fy = 0; fz = 0; float a = 0.10f + open * 0.6f, c = cos(a), q = sin(a), X = sx * c - ux * q, Y = sy * c - uy * q, Z = sz * c - uz * q; ux = ux * c + sx * q; uy = uy * c + sy * q; uz = uz * c + sz * q; sx = X; sy = Y; sz = Z; put(m, ArtificerModels.TONG, 0, wave(z, t), z + 0.45f * size, size); }
            if (f > 0 && f < 1) for (int i = 0; i < 7; i++) { float a = i * 0.9f, r = 0.35f + 0.1f * i % 0.3f, l = 3.6f + 1.2f * rnd(i, 1); m.point(cos(a) * r * 0.4f, wave(z, t) + sin(a) * r * 0.4f, z + 0.6f, 0.05f, alpha(PALE, 1)); m.point(cos(a) * r, wave(z, t) + sin(a) * r, z - l * 0.4f, 0.17f, alpha(GOLD, 0.9f)); m.point(cos(a) * r * 1.7f, wave(z, t) + sin(a) * r * 1.7f, z - l, 0.04f, alpha(ORANGE, 0)); m.ribbon(SOFT, false, 0, 0.5f); }
        }
        if (t > 13.5f && t < 22) for (int i = 0; i < m.some(12, 7); i++) { float e = t - 13.6f - 0.1f * i, z = GATE + LONG * (1 - (i + 0.5f) / 12); if (e > 0 && e < 6) { float q = e / 6, a = i * 2.4f; m.sprite(SPARK, false, 0.9f * q * cos(a), wave(z, t) + 0.9f * q * Math.abs(sin(a)) - 0.5f * q * q, z, 0.40f * (1 - q), a, alpha(i % 2 == 0 ? PALE : GOLD, 1)); } }
        for (int i = 0; i < 7; i++) {                                            // a star at every knot, as the wave comes by
            float z = GATE + 2.4f + i * 2.75f, e = t - 19.5f - 1.05f * i, w = (z - GATE) / LONG; if (e <= 0 || e > 11) continue; float on = smooth(e / 1.2f) * (1 - smooth((e - 5) / 6)), y0 = wave(z, t), r = 0.62f * on * (1 + 0.5f * Math.max(0, 1 - Math.abs(e - 1.4f)));
            star(m, 0, y0, z, r, 0.9f + 0.08f * t + i, 0.1f * t); m.sprite(SPARK, false, 0, y0, z, r * 2.3f, 0.1f * i, alpha(WHITE, on * (1 - smooth(e / 5)))); spray(m, 5, 141 + i, e, 8, 0, y0, z, 0.17f, 0.3f, 0.08f, 0.09f);
        }
        if (t > 29) for (int i = 0; i < 18; i++) {                               // broken pieces
            float w = 1 - (i + 0.5f) / 18, e = t - 29 - 9 * (1 - w) / 1.05f, z = GATE + LONG * w; if (e <= 0 || e > 7) continue; float Y = hop(wave(z, t - e), 0.12f + 0.1f * rnd(i, 5), e, 0.07f), a = e * (0.35f + 0.3f * rnd(i, 6)) * (Y > 0.09f ? 1 : 0), h = clamp(0.5f - e * 0.12f); along(0.35f * sin(i * 2.4f), sin(a), cos(a), 0, 1, 0.01f);
            put(m, ArtificerModels.BAR, 0.10f * e * sin(i * 2.4f), Y, z, 0.20f * (1 - smooth((e - 4.5f) / 2.5f)), -99, 99, 0.85f, heat(h), 0);
        }
    }
    // ---- end drawn_wire

    // ---- pocket_observatory
    private static final float DOME = 1.16f, LEG = 2.16f, OUT = 2.6f * DOME;
    /** One plate of the dome at compass {@code a}, swung {@code open} radians outward on the hinge at its foot. */
    private static void plate(MagicMesh m, Props.Model d, float a, float open, float y, float size) {
        turn(a, 0, 0); float X = fx * OUT * size, Z = fz * OUT * size; float c = cos(open), s = sin(open), Fx = fx, Fz = fz;
        ux = Fx * s; uy = c; uz = Fz * s; fx = Fx * c; fy = -s; fz = Fz * c; float r = 2.6f * DOME * size; put(m, d, X - fx * r, y - fy * r, Z - fz * r, DOME * size);
    }
    /** A folded copper thing, kicked: it jumps up and unfolds to a small observatory on legs over them. Curved plates swing shut to a dome, a slot opens on night and turning stars, a brass telescope comes out, turns and points; then it all folds up again. */
    private static void dome(MagicMesh m, float t) {
        if (t >= 58) return;
        float jump = smooth((t - 6.4f) / 3.2f), fold = smooth((t - 45.5f) / 7), back = smooth((t - 52.5f) / 3), gone = smooth((t - 55.5f) / 2.3f), legs = smooth((t - 8.8f) / 3) * (1 - fold), y = LEG * legs;
        float yaw = 1.25f - 1.25f * smooth((t - 25) / 5) + 0.05f * sin(t * 0.2f) * legs;
        // the folded thing: two plates like a shut clam with the cap on it
        float small = smooth((t - 0.8f) / 1.8f) * (1 - gone), pz = mix(0.95f, 0, Math.max(0, jump - back)), wide = Math.max(smooth((t - 8.6f) / 3) * (1 - fold), 0.17f * small);
        if (small <= 0) return;
        if (t < 9.5f || t > 49.8f) {
            float Y = (t < 9.5f ? 0.10f + 3.2f * jump : 0.10f + 1.3f * (1 - back) * (1 - back)), roll = t < 9.5f ? jump * 6.28f : 0, k = 0.36f * small; turn(0.5f, roll, 0); put(m, ArtificerModels.CAP, 0, Y + 0.10f, pz, 0.85f * small);
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f; turn(a, roll, 0); put(m, ArtificerModels.SLIT, -fx * 2.25f * k, Y - fy * 2.25f * k + 0.05f, pz - fz * 2.25f * k, k); }
            if (t > 6.2f && t < 11) { float e = t - 6.2f; m.sprite(SPARK, false, 0, 0.35f, 0.9f, 0.9f * (1 - e / 4.8f), e * 0.2f, alpha(WHITE, 1)); for (int i = 0; i < 5; i++) puff(m, i, e / 5, (i - 2) * 0.35f, 0.2f, 0.8f + 0.2f * e, 0.4f, 0xFFD8BE98, 0xFF76543A, 0.7f); }
            if (t < 9.5f) return;
        }
        if (wide < 0.2f) return;
        for (int i = 0; i < 4; i++) { float a = PI / 4 + i * PI / 2; turn(a, 0, 0); put(m, ArtificerModels.PILLAR, fx * OUT * 1.03f * wide, y - LEG * legs, fz * OUT * 1.03f * wide, LEG / 1.6f * Math.max(0.2f, legs)); }
        turn(yaw, 0, 0); put(m, ArtificerModels.SILL, 0, y, 0, DOME * wide);
        for (int i = 1; i < 8; i++) {                                            // the plates, one after the other, each with a small knock at the end
            int o = i < 5 ? i : 8 - i; float in = clamp((t - 10.2f - 0.55f * o) / 3.6f), shut = in * in * (3 - 2 * in), e = t - 13.8f - 0.55f * o, knock = e > 0 ? 0.10f * (float) Math.exp(-e * 0.6f) * Math.abs(sin(e * 1.6f)) : 0, open = 2.05f * (1 - shut) + knock + 2.05f * smooth((t - 45 - 0.35f * (4 - o)) / 4.5f);
            plate(m, ArtificerModels.GORE, yaw + i * PI / 4, open, y, wide);
        }
        float shut = smooth((t - 12) / 3.4f) * (1 - smooth((t - 46) / 4)), slot = smooth((t - 18) / 3.5f) * (1 - smooth((t - 42) / 3));
        for (int s = -1; s <= 1; s += 2) plate(m, ArtificerModels.SLIT, yaw + s * (0.196f + 0.375f * slot), 2.05f * (1 - shut), y, wide * (1 + 0.045f * smooth(slot * 3)));
        turn(yaw, 0, 0); put(m, ArtificerModels.CAP, 0, y + 2.74f * DOME * wide + 3.5f * smooth((t - 46) / 3) * (1 - smooth((t - 46) / 6.5f)) - 0.4f * fold, 0, DOME * Math.min(1, wide) * smooth((t - 13) / 2) * (1 - smooth((t - 49) / 3)));
        if (t > 14.6f && t < 21) { float e = t - 14.8f, Y = y + 3.6f * DOME; if (e > 0) { m.sprite(SPARK, false, 0, Y, 0, 1.5f * (1 - e / 6.2f), 0.3f, alpha(WHITE, 1)); m.halo(0, Y - 0.6f, 0, 0, 3.0f * (1 - e / 6.2f), alpha(GOLD, 0.6f)); spray(m, 14, 151, e, 7, 0, Y - 0.4f, 0, 0.42f, 0.35f, 0.1f, 0.13f); } }
        if (slot > 0.02f) {                                                      // night in the slot, its stars wander over it
            float w = 0.40f * slot, r = 2.46f * DOME; for (int i = 0; i <= 7; i++) for (int k = -1; k <= 1; k++) { float el = i / 7f * 1.36f, a = yaw + k * w, c = cos(el) * r; m.node(sin(a) * c, y + sin(el) * r * 1.06f, cos(a) * c, nightU(0.5f + k * w * 0.9f + t * 0.008f), nightV(0.2f + el * 0.6f + t * 0.003f), alpha(0xFFFFFFFF, 1)); }
            m.net(KIT, false, 3);
            for (int i = 0; i < 9; i++) { float a = (frac(rnd(i, 3) + t * 0.012f) * 2 - 1), el = 0.12f + 1.2f * rnd(i, 4), c = cos(el) * r * 1.02f, on = 1 - smooth((Math.abs(a) - 0.7f) / 0.3f); a = yaw + a * w; m.sprite(SPARK, false, sin(a) * c, y + sin(el) * r * 1.08f, cos(a) * c, (0.16f + 0.17f * rnd(i, 5)) * on * slot, i, alpha(i % 3 == 0 ? GOLD : WHITE, 1)); }
            for (int s = -1; s <= 1; s += 2) { for (int i = 0; i <= 6; i++) { float el = i / 6f * 1.34f, a = yaw + s * w, c = cos(el) * 2.66f * DOME; m.point(sin(a) * c, y + sin(el) * 2.66f * DOME * 1.06f, cos(a) * c, 0.10f, alpha(GOLD, slot)); } m.ribbon(SOFT, false, 0, 0.5f); }
        }
        float look = smooth((t - 19.5f) / 3.5f) * (1 - smooth((t - 40) / 3));
        if (look > 0.02f) {
            float nod = 0.62f - 0.50f * smooth((t - 24) / 5) + 0.20f * sin((t - 20) * 0.5f) * (1 - smooth((t - 27) / 3)), size = 1.55f, from = 0.2f + 1.75f * look; turn(yaw + 0.10f * sin((t - 20) * 0.7f) * (1 - smooth((t - 27) / 3)), nod, 0); float Y = y + 1.05f * DOME;
            put(m, ArtificerModels.SCOPE, fx * from, Y + fy * from, fz * from, size); float L = from + 1.14f * size, X = fx * L, W = Y + fy * L, Z = fz * L, seen = smooth((t - 28.5f) / 1.5f) * (1 - smooth((t - 38) / 3));
            m.sprite(SOFT, false, X, W, Z, 0.55f * look, 0, alpha(0xFF9CC2FF, 0.8f)); m.sprite(SPARK, false, X, W, Z, (0.6f + 1.5f * Math.max(0, 1 - Math.abs(t - 30) / 2.2f)) * look, t * 0.04f, alpha(WHITE, 1));
            if (seen > 0.02f) for (int k = 0; k < 2; k++) { for (int i = 0; i <= 5; i++) { float q = i / 5f, l = q * 6.5f; m.point(X + fx * l, W + fy * l, Z + fz * l, (0.22f + 0.85f * q) * (k == 0 ? 1 : 0.45f), alpha(k == 0 ? 0xFFFFB03A : PALE, seen * (1 - q) * (k == 0 ? 0.55f : 0.75f))); } m.ribbon(SOFT, false, 0, 0.5f); }
        }
    }
    // ---- end pocket_observatory

    // ---- bellows_jump
    private static final float[] EDGE = {0, 0, 0.30f, -0.05f, 0.62f, -0.60f, 0.98f, -1.35f, 1.02f, -1.95f, 0.80f, -2.55f, 0.40f, -2.88f, 0, -2.98f};
    /** A leather bellows as big as a cart draws a deep breath behind them and claps flat: a long soft blast of star fire, blue at the nozzle, white, orange at its end, carries them off. The bellows stays where it stood. */
    private static void bellows(MagicMesh m, float t) {
        if (t >= 36) return;
        final float S = 1.55f; float e = t - 9, way = e > 0 ? 7 * ease(e / 9) : 0, in = back((t - 0.5f) / 3), leave = smooth((t - 27) / 7), H = 0.52f, hz = -2.35f - way;
        float breath = 0.20f + 0.14f * smooth((t - 1) / 2) - 0.24f * span(t, 2.6f, 4, 4, 5) + 0.60f * smooth((t - 4) / 4.6f), flat = e > -0.2f ? 0.04f + 0.10f * (float) Math.exp(-e * 0.35f) * Math.abs(sin(e * 1.5f)) : breath, open = flat + 0.10f * smooth((t - 20) / 6), low = -0.07f, size = S * Math.max(0, in) * (1 - leave);
        if (size > 0.03f) {
            float kick = e > 0 ? -0.35f * (float) Math.exp(-e * 0.3f) : 0, Z = hz + kick;
            for (int k = 0; k < 2; k++) { float a = k == 0 ? open : low; turn(0, 0, k == 0 ? 0 : PI); fx = 0; fy = -sin(a); fz = cos(a); ux = 0; uy = cos(a) * (k == 0 ? 1 : -1); uz = sin(a) * (k == 0 ? 1 : -1); sx = k == 0 ? 1 : -1; sy = 0; sz = 0; put(m, ArtificerModels.BOARD, 0, H + (k == 0 ? 0.10f : -0.06f) * size, Z, size); }
            turn(0, 0, 0); put(m, ArtificerModels.NOZZLE, 0, H + 0.04f, Z + 0.25f * size, size * 1.05f, -99, 99, 0.35f * smooth((t - 6) / 3) * (1 - smooth((t - 14) / 6)), 0xFF6FA8FF, 0);
            int R = 8;                                                           // the leather between the boards: round the edge in deep folds, stretched as it fills
            for (int i = 0; i <= 14; i++) {
                int p = i < 8 ? i : 14 - i; float s = i < 8 ? 1 : -1, X = EDGE[p * 2] * s, D = EDGE[p * 2 + 1];
                for (int r = 0; r <= R; r++) { float f = r / (float) R, a = mix(low, open, f), b = r % 2 == 0 ? 0.90f : 1.08f + 0.10f * (1 - open), x = X * b, d = -0.95f + (D + 0.95f) * (r % 2 == 0 ? 0.94f : 1.05f), Y = H + (0.10f * f - 0.06f * (1 - f)) * size - sin(a) * d * size; float shade = (r % 2 == 0 ? 0.50f : 1.05f) * (0.72f + 0.30f * f); m.node(x * size, Math.max(0.02f, Y), Z + cos(a) * d * size, (97 + 46 * tri(i / 3.5f)) / 256f, (65 + 46 * tri(r * 0.5f)) / 256f, 0xFF000000 | Math.min(255, (int) (215 * shade)) << 16 | Math.min(255, (int) (150 * shade)) << 8 | Math.min(255, (int) (118 * shade))); }
            }
            m.net(KIT, false, R + 1);
            if (t > 3.6f && t < 9) for (int i = 0; i < 9; i++) {                 // the breath: star dust drawn into the valve on its back and the nozzle
                float q = frac(t * 0.17f + i / 9f), a = i * 2.4f, r = 2.3f * (1 - q) * (1 - q), up = H + sin(open) * 1.7f * size, on = smooth(q * 4) * (1 - smooth((q - 0.8f) * 5)) * smooth((t - 3.6f) / 1.2f), X = cos(a) * r, Z0 = Z - 1.6f * size + sin(a) * r;
                float q1 = Math.max(0, q - 0.22f), r1 = 2.3f * (1 - q1) * (1 - q1); m.point(cos(a + 0.6f) * r1, up + 2.6f * (1 - q1), Z - 1.6f * size + sin(a + 0.6f) * r1, 0.03f, alpha(BLUE, 0)); m.point(X, up + 2.6f * (1 - q), Z0, 0.13f, alpha(0xFF4C86F0, on)); m.ribbon(SOFT, false, 0, 0.5f); m.sprite(SPARK, false, X, up + 2.6f * (1 - q), Z0, 0.24f, a, alpha(WHITE, on));
            }
            if (e > 0 && e < 9) for (int i = 0; i < m.some(10, 6); i++) { int s = i % 2 * 2 - 1; puff(m, i, e / 9, s * (1.5f + 1.2f * ease(e / 8)), 0.35f + 0.35f * rnd(i, 1), Z - 0.7f - 0.38f * i, 0.7f, 0xFFD8BE98, 0xFF76543A, 0.75f); }
        }
        if (e <= -1.2f || t > 26) return;
        // the blast
        float mouth = hz + 1.35f * S, near = -0.35f, shot = smooth((e + 1.2f) / 1.4f), end = Math.min(near, mouth + Math.max(0.8f, near - mouth) * shot), tail = smooth((e - 6) / 8), from = mix(mouth, near, tail * 0.92f), on = shot * (1 - smooth((e - 8) / 8)), y0 = H + 0.05f, y1 = 1.05f, L = end - from; if (L < 0.05f || on < 0.02f) return;
        for (int k = 0; k < 2; k++) {                                            // its body: a long soft flame, thin and blue at the nozzle, widest behind their back
            int n = 8; for (int i = 0; i <= n; i++) { float f = i / (float) n, w = f + tail * (1 - f) * 0.6f, r = (0.30f + 1.05f * smooth(f * 1.25f)) * (1 - 0.75f * smooth((f - 0.78f) / 0.22f)) * (1 + 0.08f * sin(f * 9 - t * 1.6f)) * (k == 0 ? 1 : 0.55f); int c = k == 0 ? w < 0.35f ? blend(0xFF2F62F0, 0xFF7FB4FF, w / 0.35f) : w < 0.6f ? blend(0xFF7FB4FF, 0xFFFFC24A, (w - 0.35f) * 4) : blend(0xFFFFC24A, 0xFFF0560E, (w - 0.6f) * 2.5f) : w < 0.5f ? 0xFFEAF3FF : blend(0xFFFFFFFF, 0xFFFFDC78, (w - 0.5f) * 2); m.point(0, mix(y0, y1, f) + 0.10f * f * sin(t * 0.8f), from + L * f, r * 2.1f, alpha(c, on * 0.95f * smooth(f * 12 + 0.3f))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        int n = m.some(18, 11);
        for (int i = 0; i < n; i++) {                                            // long soft tongues all round it that lick past them
            float a = i * 2.4f, q = frac(rnd(i, 7) + t * 0.13f), f0 = q * 0.85f, l = (2.0f + 1.6f * rnd(i, 8)) * Math.min(1, L / 3), r = (0.28f + 0.85f * smooth(f0 * 1.3f)), z = from + L * f0, y = mix(y0, y1, f0), fade = on * smooth(q * 5) * (1 - smooth((q - 0.75f) * 4)), w = f0 + tail * 0.4f; int body = w < 0.3f ? 0xFF2F66F2 : w < 0.5f ? 0xFFFFB63C : 0xFFF0600E;
            tongue(m, cos(a) * r * 0.7f, Math.max(0.15f, y + sin(a) * r * 0.7f), z, cos(a) * 0.5f, sin(a) * 0.45f + 0.15f, l * 0.75f, 0.25f * sin(t * 0.6f + i), 0.35f, l * 0.25f, 0.58f * (0.6f + r * 0.5f), t * 0.12f + i * 0.3f, body, w < 0.3f ? 0xFFD8E8FF : PALE, fade);
        }
        if (e < 5 && e > -0.5f) { float q = clamp(e / 5); m.sprite(SOFT, false, 0, y0, mouth, 1.3f * (1 - 0.4f * q), 0, alpha(0xFF3F78F4, 1 - q)); m.sprite(SPARK, false, 0, y0, mouth, 1.9f * (1 - q), 0.3f, alpha(WHITE, 1 - q * q)); }
        for (int i = 0; i < m.some(12, 7); i++) { float q = frac(rnd(i, 17) + t * 0.09f), a = i * 2.4f; m.sprite(SPARK, false, cos(a) * (0.4f + 1.3f * q), 0.9f + sin(a) * (0.3f + 0.8f * q) + 0.5f * q, from + L * frac(rnd(i, 18) + 0.3f * q), 0.30f * (1 - q) * on, a, alpha(i % 3 == 0 ? 0xFFA8C8FF : i % 3 == 1 ? GOLD : WHITE, 1)); }
        if (e > 7 && e < 17) for (int i = 0; i < 8; i++) { float q = clamp((e - 7 - 0.5f * i) / 7); int s = i % 2 * 2 - 1; spray(m, 1, 171 + i, q * 6, 6, 0.3f * s, 0.1f, -0.3f - 0.35f * i, 0.2f, 0.3f, 0.06f, 0.11f); puff(m, i, q, 0.45f * s, 0.18f, -0.3f - 0.4f * i, 0.42f, 0xFFD8BE98, 0xFF76543A, 0.6f); }
    }
    // ---- end bellows_jump

    // ---- big_tongs
    private static final float GRIP = 2.05f;
    /** Where the two reins of the pair last drawn end. */
    private static final float[] ENDS = new float[6];
    /** A pair of tongs: pivot in x y z, {@code yaw} the way their flat side looks, {@code open} how far each half is swung; {@code hot} 0..1 = the jaws glow. */
    private static void pair(MagicMesh m, float x, float y, float z, float yaw, float pitch, float roll, float size, float open, float hot, float gone) {
        for (int s = 1; s >= -1; s -= 2) {
            turn(yaw, pitch, roll); float a = open, c = cos(a), q = sin(a) * s, X = sx * c - ux * q, Y = sy * c - uy * q, Z = sz * c - uz * q; ux = ux * c + sx * q; uy = uy * c + sy * q; uz = uz * c + sz * q; sx = X * s; sy = Y * s; sz = Z * s; fx *= s; fy *= s; fz *= s;
            int o = s > 0 ? 0 : 3; ENDS[o] = x + (sx * 0.875f + ux * 3.48f) * size; ENDS[o + 1] = y + (sy * 0.875f + uy * 3.48f) * size; ENDS[o + 2] = z + (sz * 0.875f + uz * 3.48f) * size;
            put(m, ArtificerModels.TONG, x, y, z, size, -99, 99, 0, 0, gone); if (hot > 0.02f) metal(m, ArtificerModels.JAW, x, y, z, size, 0.22f + 0.34f * hot, gone);
        }
    }
    /** They snap the small tongs from the belt twice, and high over the spot something very large snaps twice as well. A giant pair of blacksmith's tongs comes down open, digs its glowing jaws in left and right of the foes and closes: what is between is pressed to a glowing lump. A twist, sparks, it lets go and is pulled up. */
    private static void tongs(MagicMesh m, float t) {
        if (t >= 50) return;
        float snap = Math.max(span(t, 3.4f, 4.2f, 4.2f, 5.6f), span(t, 6.4f, 7.2f, 7.2f, 8.6f)), little = smooth((t - 0.6f) / 2) * (1 - smooth((t - 14) / 3));
        if (little > 0.02f) pair(m, 0.36f, 2.42f, 0.50f, -PI / 2 + 0.5f, 0, 0, 0.30f * little, 0.34f * (1 - snap) + 0.02f, 0.5f, 0);
        if (Math.abs(t - 4.6f) < 1.4f || Math.abs(t - 7.6f) < 1.4f) { float q = 1 - Math.min(Math.abs(t - 4.6f), Math.abs(t - 7.6f)) / 1.4f; m.sprite(SPARK, false, 0.36f, 2.0f, 0.55f, 0.55f * q, 0.3f, alpha(WHITE, 1)); }
        final float cz = 8; m.hold(cz);
        float in = smooth((t - 1.2f) / 3), fall = drop((t - 11.5f) / 5), shut = drop((t - 17) / 2.2f), e = t - 19, twist = 0.62f * smooth((t - 24) / 3.5f), free = smooth((t - 33) / 3), up = drop((t - 34.5f) / 10), yaw = PI / 2 - 0.62f + twist, big2 = Math.max(span(t, 4.4f, 5.2f, 5.2f, 6.6f), span(t, 7.4f, 8.2f, 8.2f, 9.8f)), shake = e > 0 ? 0.10f * (float) Math.exp(-e * 0.4f) * sin(e * 3) : 0;
        float open = t < 11 ? 0.52f - 0.46f * big2 : mix(mix(0.52f, 0.62f, fall), 0.10f, shut) + 0.45f * free, y = mix(9.6f + 0.5f * (1 - in), 1.62f * GRIP + 0.10f, fall) + 11 * up + shake, gone = smooth((t - 42) / 5), size = GRIP * Math.max(0.01f, in);
        if (in > 0.02f && gone < 1) {
            pair(m, 0, y, cz, yaw, 0.04f * sin(t * 0.4f), 0.05f * sin(t * 0.33f) * (1 - shut), size, open, in, gone);
            for (int k = 0; k < 6; k += 3) thread(m, t, 0.36f, 2.2f, 0.55f, ENDS[k], ENDS[k + 1], ENDS[k + 2], 1.0f, in * (1 - gone));
            for (int s = 1; s >= -1; s -= 2) {                                   // glow on the jaws, and a tail of fire from them on the way down
                float a = open + 0.1f, X = -sx * sin(a + 0.45f) * s * 1.35f * size, Z = -sz * sin(a + 0.45f) * s * 1.35f * size, Y = y - 1.15f * size; m.halo(X, Math.max(0.3f, Y), cz + Z, 0.3f, 1.9f, alpha(ORANGE, 0.65f * in * (1 - gone)));
                for (int k = 0; k < 3; k++) tongue(m, X * (0.85f + 0.12f * k), Math.max(0.2f, Y - 0.6f + 0.5f * k), cz + Z * (0.85f + 0.12f * k), 0.15f * sin(t * 0.5f + k), (0.8f + 0.3f * k) * (1 + 1.6f * span(t, 12, 14, 16, 18)), 0, 0.1f * sin(t * 0.4f + k * 2), 0.4f, 0, 0.30f, t * 0.1f + k * 0.3f, 0xFFEC5A0E, PALE, in * (1 - gone) * 0.9f);
            }
            if (big2 > 0.1f && t < 11) { m.sprite(SPARK, false, 0, y - 1.7f * size, cz, 2.4f * big2, 0.2f, alpha(WHITE, 1)); m.sprite(SOFT, false, 0, y - 1.7f * size, cz, 1.6f * big2, 0, alpha(ORANGE, 0.8f)); }
        }
        float hitDust = t - 16.4f; if (hitDust > 0 && hitDust < 12) for (int i = 0; i < m.some(14, 8); i++) { int s = i % 2 * 2 - 1; float a = i * 2.4f, r = 0.5f + 1.7f * ease(hitDust / 9) * (0.6f + 0.6f * rnd(i, 1)); turn(PI / 2 - 0.62f, 0, 0); puff(m, i, hitDust / 12, sx * 2.6f * s + cos(a) * r, 0.35f + 0.6f * rnd(i, 2) + 0.03f * hitDust, cz + sz * 2.6f * s + sin(a) * r, 0.75f + 0.3f * rnd(i, 3), 0xFFD8BE98, 0xFF76543A, 0.75f); }
        if (t > 17) {                                                            // what is between: earth and air, pressed until it glows
            float press = smooth((t - 17) / 2.4f), h = Math.max(0, 0.92f - 0.75f * smooth((t - 31) / 12)), crumble = smooth((t - 41) / 7), wide = mix(2.3f, 1.02f, press) * (1 + 0.05f * sin(t * 1.1f) * h), high = mix(0.45f, 1.42f, press) * (1 - 0.65f * crumble), Y = high * 0.92f; float l = 1 - crumble;
            if (l > 0.02f) {
                m.sprite(SOFT, false, 0, Y, cz, 3.0f, 0, alpha(blend(CHERRY, ORANGE, h), 0.55f * h * press)); m.halo(0, Y, cz, 0.9f, 4.2f * press, alpha(GOLD, 0.55f * h));
                turn(yaw + 0.3f, 0, 0); float hs = high; put3(m, ArtificerModels.LUMP, 0, Y, cz, wide * smooth((t - 17) / 1.2f) * l, hs, h);
                for (int i = 0; i < 7; i++) { float a = i * 0.9f + 0.2f * t * 0.1f, r = wide * 0.75f; tongue(m, cos(a) * r, Y + 0.5f * sin(i * 2.1f), cz + sin(a) * r, cos(a) * 0.35f, 1.5f * h * (0.7f + 0.5f * rnd(i, 4)), sin(a) * 0.35f, 0.2f * sin(t * 0.45f + i), 0.7f, 0, 0.42f, t * 0.09f + i * 0.3f, 0xFFF05A0C, PALE, press * h); }
            }
            if (e > 0 && e < 8) { float q = e / 8, r = 1.3f + 2.4f * ease(q); m.sprite(SOFT, false, 0, 1.4f, cz, r * 1.3f, 0, alpha(ORANGE, 0.85f * (1 - q))); m.sprite(SPARK, false, 0, 1.5f, cz, r * 1.25f, 0.25f, alpha(WHITE, 1 - q * q)); }
            spray(m, 20, 181, e, 14, 0, 1.5f, cz, 0.50f, 0.62f, 0.10f, 0.20f);
            for (int k = 0; k < 3; k++) spray(m, 9, 191 + k * 4, t - 24.5f - 1.3f * k, 10, 0, 1.7f, cz, 0.38f, 0.60f, 0.10f, 0.16f);
            if (t > 40) for (int i = 0; i < m.some(12, 7); i++) { float a = i * 2.4f, q = clamp((t - 40.5f - 2.5f * rnd(i, 6)) / 6.5f); if (i % 2 == 0) puff(m, i, q, cos(a) * (0.6f + q), 0.6f + 1.3f * rnd(i, 7) + 0.8f * q, cz + sin(a) * (0.6f + q), 0.9f, 0xFFB49C92, 0xFF4A2E38, 0.75f); else if (q < 1) m.sprite(SPARK, false, cos(a) * (0.7f + q), 1.4f * rnd(i, 7) + 1.5f * q, cz + sin(a) * (0.7f + q), 0.26f * sin(PI * q), a, alpha(GOLD, 1)); }
        }
        m.hold(-1);
    }
    /** Glowing metal that is wider or flatter than it was made: {@code size} across, {@code high} up. */
    private static void put3(MagicMesh m, Props.Model d, float x, float y, float z, float size, float high, float h) {
        if (size < 0.02f) return; float k = high / size; Props.thing(m, KIT, d, x, y, z, ux * k, uy * k, uz * k, sx, sy, sz, size, -99, 99, 1, 0.80f, heat(h * 0.86f), 0);
    }
    // ---- end big_tongs
}
