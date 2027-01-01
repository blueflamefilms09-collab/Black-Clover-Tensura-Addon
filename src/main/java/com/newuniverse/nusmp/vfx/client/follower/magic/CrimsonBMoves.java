package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Nine attacks of the Crimson Sovereign: royal things of black steel, old gold, ermine and velvet built solid ({@link CrimsonBModels}, from Blender), and his ruby: thick, slow, like molten glass with a dark edge.
 * The poses are in docs/owner/art/follower_rework/crimson_sovereign/effects; the moments here follow them. Render thread only, nothing is allocated while drawing.
 */
final class CrimsonBMoves {
    private CrimsonBMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("sovereign_crown_storm", "sovereign_blade_throne", "sovereign_throne_impact", "sovereign_last_command",
            "sovereign_blood_tithe", "sovereign_thousand_cut", "sovereign_blood_banner", "sovereign_red_moon_slash", "sovereign_subjugation_order");
    private static final int WHITE = 0xFFFFFFFF, RUBY = 0xFFC01428, DEEP = 0xFF4A0412, INK = 0xFF8E0A1C, BLOOD = 0xFF92081A, ROSE = 0xFFFF7468, GOLD = 0xFFF2BE4C, WARM = 0xFFFFE6A8, EARTH = 0xFF7E6A64, SOIL = 0xFF33211F;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "sovereign_crown_storm" -> crownStorm(m, t);
            case "sovereign_blade_throne" -> bladeThrone(m, t);
            case "sovereign_throne_impact" -> throneImpact(m, t);
            case "sovereign_last_command" -> lastCommand(m, t);
            case "sovereign_blood_tithe" -> bloodTithe(m, t);
            case "sovereign_thousand_cut" -> thousandCut(m, t);
            case "sovereign_blood_banner" -> bloodBanner(m, t);
            case "sovereign_red_moon_slash" -> redMoonSlash(m, t);
            case "sovereign_subjugation_order" -> subjugationOrder(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small parts all of them use
    /** The way a thing is turned: side, up and front, set by {@link #turn}, {@link #lean} or {@link #along}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float x = a, z = -b, vx = fy * z, vy = fz * x - fx * z, vz = -fy * x, p = cos(roll), q = sin(roll);
        sx = x * p + vx * q; sy = vy * q; sz = z * p + vz * q; ux = vx * p - x * q; uy = vy * p; uz = vz * p - z * q;
    }
    /** What stands there leans over by {@code a} towards the direction dx, dz (length 1), after it was turned by yaw. */
    private static void lean(float yaw, float dx, float dz, float a) {
        float c = cos(a), s = sin(a), x = cos(yaw), z = -sin(yaw), d = x * dx + z * dz;
        ux = dx * s; uy = c; uz = dz * s; sx = x + dx * d * (c - 1); sy = -d * s; sz = z + dz * d * (c - 1);
        fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux;
    }
    /** Its y axis lies along the direction given, its front looks as near as it can to hx hy hz; then it rolls round its y axis. */
    private static void along(float x, float y, float z, float hx, float hy, float hz, float roll) {
        float l = 1 / Math.max(1e-5f, (float) Math.sqrt(x * x + y * y + z * z)); ux = x * l; uy = y * l; uz = z * l;
        float d = hx * ux + hy * uy + hz * uz; hx -= ux * d; hy -= uy * d; hz -= uz * d; l = 1 / Math.max(1e-5f, (float) Math.sqrt(hx * hx + hy * hy + hz * hz)); hx *= l; hy *= l; hz *= l;
        float ax = uy * hz - uz * hy, ay = uz * hx - ux * hz, az = ux * hy - uy * hx, c = cos(roll), s = sin(roll);
        sx = ax * c + hx * s; sy = ay * c + hy * s; sz = az * c + hz * s; fx = hx * c - ax * s; fy = hy * c - ay * s; fz = hz * c - az * s;
    }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, 0, 0, 0); }
    /** A solid thing, turned as set before; what lies under the ground is cut off as far as it stands upright. {@code hot} 0..1 = turned to light, {@code gone} 0..1 = burnt away from the top down. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float hot, int light, float gone) {
        if (scale <= 0.01f || y + d.high * scale < 0 && uy > 0.8f) return;
        Props.thing(m, KIT_CRIMSONB, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, uy > 0.8f ? -y / (scale * uy) : -99, 99, 1, hot, light, gone);
    }
    /** A place given in the frame of a thing at x y z. */
    private static float ax, ay, az;
    private static void on(float x, float y, float z, float a, float b, float c) { ax = x + sx * a + ux * b + fx * c; ay = y + sy * a + uy * b + fy * c; az = z + sz * a + uz * b + fz * c; }

    /** A blow: slow to start, fast where it lands. */
    private static float pull(float v) { return (float) Math.pow(clamp(v), 2.4); }
    /** A little too far, then home. */
    private static float back(float v) { v = clamp(v) - 1; return 1 + 2.4f * v * v * v + 1.4f * v * v; }
    /** What a thing has turned at tick t when it starts to turn between a and b (1 a tick from then on). */
    private static float spun(float t, float a, float b) { float u = clamp((t - a) / (b - a)); return (b - a) * (u * u * u - u * u * u * u / 2) + Math.max(0, t - b); }
    private static float fold(float v) { v = Math.abs(v) % 2; return v > 1 ? 2 - v : v; }

    /** His own drawings in the free corners of the sign: two banks of mist, molten ruby, a torn veil. */
    private static final int MIST = 0, MIST2 = 1, FLOW = 2, VEIL = 3;
    private static final float[] see = new float[10];
    private static float cu(int c, float u) { return (c < 2 ? 0.8f + 34.4f * u : 220.8f + 34.4f * u) / 256f; }
    private static float cv(int c, float v) { return (c == MIST || c == FLOW ? 0.8f + 34.4f * v : 220.8f + 34.4f * v) / 256f; }
    /** One bank of thick mist that faces you: its colour above and below. */
    private static void mist(MagicMesh m, int k, float x, float y, float z, float wide, float high, float turn, int top, int low, float on) {
        if (on <= 0.02f || wide < 0.03f) return;
        m.facing(x, y, z, see); float near = clamp((see[9] / Math.max(wide, high) - 1.1f) / 2); on *= near; if (on <= 0.02f) return;
        float c = cos(turn), s = sin(turn); int cell = k & 1;
        for (int i = 0; i < 4; i++) {
            float a = (i % 2 == 0 ? -1 : 1) * wide, b = (i < 2 ? -1 : 1) * high, p = a * c - b * s, q = a * s + b * c;
            m.node(x + see[3] * p + see[6] * q, y + see[7] * q, z + see[5] * p + see[8] * q, cu(cell, i % 2), cv(cell, i < 2 ? 1 : 0), alpha(blend(low, top, 0.5f + 0.5f * q / Math.max(wide, high)), on));
        }
        m.net(SIGN_CRIMSONB, false, 2);
    }
    /** A ring of mist banks round a place, {@code r} away. */
    private static void banks(MagicMesh m, int salt, float t, float x, float z, float r, float size, int many, float on, int top, int low) {
        if (on <= 0.02f) return;
        for (int i = 0, n = m.some(many, Math.max(3, many / 2)); i < n; i++) { float a = TAU * (i + 0.5f * rnd(i, salt)) / n + salt, s = size * (0.75f + 0.5f * rnd(i, salt + 1)), q = r * (0.9f + 0.2f * rnd(i, salt + 2)); mist(m, i, x + sin(a) * q, s * 0.62f, z + cos(a) * q, s * 1.15f, s * 0.9f, 0.3f * sin(a + t * 0.03f), top, low, on); }
    }
    /** A wall of his ruby that runs outward: round x z, radius r, from its foot to h; thick below, thin and bright at its upper edge, which leans out. */
    private static void wall(MagicMesh m, float t, float x, float z, float r, float h, float on, int body, int edge, int sides) {
        if (on <= 0.02f || h < 0.03f) return;
        int n = Math.max(12, Math.round(sides * (0.5f + 0.5f * m.detail())));
        for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) {
            float a = TAU * i / n, w = 1 + 0.16f * sin(a * 5 + t * 0.3f) + 0.10f * sin(a * 9 - t * 0.2f), q = r + (j == 0 ? -0.5f : j == 1 ? 0 : j == 2 ? 0.22f : 0.5f) * Math.min(1.4f, h * 0.5f), y = j == 0 ? 0.03f : h * w * (j == 1 ? 0.45f : j == 2 ? 0.82f : 1);
            m.node(x + sin(a) * q, y, z + cos(a) * q, cu(FLOW, fold(i * 6f / n)), cv(FLOW, 0.03f + 0.31f * j), alpha(blend(j < 2 ? blend(DEEP, BLOOD, 0.4f + 0.6f * j) : j == 2 ? body : edge, 0xFF120002, 0.42f), on * (j == 0 ? 0.72f : j == 3 ? 0.36f : 0.70f)));
        }
        m.net(SIGN_CRIMSONB, false, n + 1);
    }
    /** Pieces thrown up from a ring round x z that turn over, fall and lie. */
    private static void fling(MagicMesh m, Props.Model a, Props.Model b, int salt, float x, float y, float z, float wide, float far, float up, float size, int many, float e) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < many; i++) {
            float g = i * 2.4f + salt, q = 0.3f + 0.7f * rnd(i, salt), d = wide * (0.5f + 0.5f * rnd(i, salt + 5)) + far * q * ease(e * 1.3f), f = Math.min(1, e * 1.5f), h = y * (1 - f * f) + up * (0.35f + 0.65f * rnd(i, salt + 1)) * 4 * f * (1 - f), s = size * (0.55f + 0.7f * rnd(i, salt + 2)) * clamp((1 - e) * 4) * clamp(e * 12);
            turn(g + 3 * f, 7 * f * (rnd(i, salt + 3) - 0.3f), i); put(m, i % 2 == 0 ? a : b, x + cos(g) * d, Math.max(0.15f * s, h), z + sin(g) * d, s);
        }
    }
    /** Ruby light that stands behind or on something: a full body of its colour, a hot heart on it. */
    private static void glow(MagicMesh m, float x, float y, float z, float r, float on) {
        if (on <= 0.02f) return;
        m.sprite(SOFT, false, x, y, z, r, 0, alpha(0xFFE01C30, 0.70f * on)); m.sprite(SOFT, true, x, y, z, r * 0.6f, 0, alpha(0xFFFF9080, 0.55f * on));
    }
    /** A cut that stays in the air: a crescent of ruby glass, thick in the middle, with bright edges. Its middle at x y z, it runs along a (its chord) and bulges to b. */
    private static void cut(MagicMesh m, float x, float y, float z, float a0, float a1, float a2, float b0, float b1, float b2, float half, float wide, float from, float to, float on) {
        if (on <= 0.02f || to - from < 0.02f) return;
        int n = 6;
        for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) {
            float u = mix(from, to, i / (float) n) * 2 - 1, k = 1 - u * u, bow = half * 0.42f * k + (j - 1) * wide * k * 0.5f, p = u * half; boolean mid = j == 1;
            m.node(x + a0 * p + b0 * bow, y + a1 * p + b1 * bow, z + a2 * p + b2 * bow, 0.5f, 0.5f, alpha(mid ? RUBY : j == 2 ? 0xFFFFA890 : DEEP, on * (mid ? 0.92f : j == 2 ? 0.95f : 0.85f)));
        }
        m.net(SOFT, false, n + 1);
    }

    // ------------------------------------------------------------------ Crown Storm
    private static final Props.Model[] PRONG = {CrimsonBModels.STORM0, CrimsonBModels.STORM1, CrimsonBModels.STORM2};
    /** The three rows: how long the prong is while the crown is a crown and when it is open (parts of its own width of 3), and how steep it stands then. */
    private static final float[] SHORT = {0.80f, 0.62f, 0.95f}, LONG = {9.0f, 6.9f, 5.0f}, STEEP = {0.05f, 0.30f, 0.66f};

    /** A crown lifts off his head and grows as wide as a wagon. Its prongs unfold and are blades, three rows, each another form; it starts to turn like a heavy carousel, comes down round him and opens: twelve blocks wide, mowing. Every blade leaves its cut in the air; then it closes and sits down on his head, a little crooked. */
    private static void crownStorm(MagicMesh m, float t) {
        if (t <= 0 || t >= 90) return;
        float grow = smooth((t - 3) / 11), home = smooth((t - 66) / 15), open = pull((t - 25.5f) / 6.5f) * (1 - smooth((t - 57) / 9)), over = t > 32 && t < 40 ? 0.05f * sin((t - 32) * 0.8f) * (1 - (t - 32) / 8) : 0; open += over;
        float big = mix(mix(0.335f, 3f, back(grow)), 0.345f, home), y = 1.95f + 2.35f * smooth((t - 2) / 12) - 3.75f * pull((t - 25) / 7) + 3.3f * smooth((t - 57) / 9) - 1.83f * smooth((t - 69) / 13) + 0.10f * sin(t * 0.22f) * grow * (1 - home), gone = clamp((t - 84) / 5.5f), spin = 0.205f * (spun(t, 7, 31) - spun(t, 55, 74));
        float wob = 0.05f * sin(t * 0.17f) * (1 - open) * grow, sit = 0.16f * home;
        // the wall it pushes out, dust under the lowest row
        float hit = (t - 31.4f) / 11; if (hit > 0 && hit < 1) { wall(m, t, 0, 0, mix(3.5f, 12.4f, ease(hit)), 2.9f * (1 - 0.75f * hit), (1 - hit * hit) * clamp(hit * 12), BLOOD, 0xFFC02834, 34); banks(m, 3, t, 0, 0, mix(4, 11.5f, ease(hit)), 1.25f, 12, (1 - hit) * 0.9f, EARTH, SOIL); }
        // the cuts: where a blade has passed
        for (int i = 0; i < 12; i++) {
            float at = 35 + 1.7f * i, u = (t - at) / 3, off = clamp((t - 64 - 1.3f * (i % 6)) / 10); if (u <= 0 || off >= 1) continue;
            float a = i * 2.4f + 0.5f, r = 5.2f + 5.0f * rnd(i, 41), h = 1.0f + 3.1f * rnd(i, 42), tip = (rnd(i, 43) - 0.5f) * 1.5f, half = 1.9f + 1.0f * rnd(i, 44), tx = cos(a), tz = -sin(a), c = cos(tip), s = sin(tip);
            cut(m, sin(a) * r, h - 0.9f * off * off, cos(a) * r, tx * c, s, tz * c, sin(a), 0.25f, cos(a), half, 0.62f * (1 - 0.6f * off), 0, clamp(u), clamp(u * 2) * (1 - off * off));
        }
        // the band
        if (gone < 1) { turn(spin, wob, wob * 0.7f + sit); put(m, CrimsonBModels.CROWN, 0.02f * sit, y, 0.02f, big, 0, 0, gone); }
        // the rows
        float wind = span(t, 26, 31.5f, 56, 63);
        for (int row = 0; row < 3; row++) {
            float out = back(clamp((t - 8 - 2.6f * row) / 7)) * (1 - 0.55f * home), len = mix(SHORT[row] * big, LONG[row], open) * out, up = mix(1.36f - 0.12f * row + 0.10f * smooth((t - 20) / 5) * (1 - open), STEEP[row], open) + 0.05f * open * sin(t * 0.5f + row), roll = 0.55f * open, ce = cos(up), se = sin(up); if (len < 0.02f || gone >= 1) continue;
            for (int k = 0; k < 12; k++) {
                if (row > 0 && k % 2 == 1 && open < 0.02f && big < 1) continue;                                   // a small crown has fewer
                float a = spin + TAU * (k + (row == 1 ? 0.5f : row == 2 ? 0.25f : 0)) / 12, ca = cos(a), sa = sin(a), r = big * (1.0f - 0.05f * row), dy = y + 0.10f * big * (1 - open) + 0.22f * row * open;
                float px = sa * r, pz = ca * r, py = dy + (sit > 0 ? -sit * sa * r : 0), dx = sa * ce, dz = ca * ce;
                along(dx, se, dz, -sa * se, ce, -ca * se, roll); put(m, PRONG[row], px, py, pz, len, 0, 0, gone);
                if (wind > 0.02f && row == 0) {                                                          // the red wind it draws behind it
                    int n = 5; float w = 0.46f;
                    for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) {
                        float g = a - w * i / n, f = len * (j == 0 ? 0.42f : j == 1 ? 0.76f : 1.0f - 0.05f * i / n), q = r + f * ce, lift = dy + f * se + (0.16f + 0.85f * i / n) * (j * 0.5f + 0.35f), on = wind * clamp(i * 1.6f / n + 0.25f) * (1 - (float) i / n) * 1.5f;
                        m.node(sin(g) * q, lift, cos(g) * q, cu(FLOW, 0.04f + 0.92f * i / n), cv(FLOW, 0.1f + 0.4f * j), alpha(j == 2 ? blend(RUBY, ROSE, 0.25f) : j == 1 ? BLOOD : DEEP, Math.min(0.74f, on) * (j == 0 ? 0.5f : 1)));
                    }
                    m.net(SIGN_CRIMSONB, false, n + 1);
                }
            }
        }
        float ping = span(t, 80.5f, 82.5f, 83, 88); if (ping > 0) { m.sprite(SOFT, false, 0, 2.05f, 0.1f, 0.8f, 0, alpha(GOLD, 0.6f * ping)); m.sprite(SPARK, true, -0.18f, 2.12f, 0.34f, 0.6f * ping, t * 0.1f, alpha(WARM, ping)); }
    }

    // ------------------------------------------------------------------ Blade Throne
    /** How high the throne stands; the pose file sits him down by the same numbers. */
    private static float throne(float t) { return -8.6f * (1 - smooth((t - 12) / 18)) - 8.6f * pull((t - 78) / 13); }
    /** A sigil in ink: it lies on the ground, written ring by ring, and is drunk up again from the middle. */
    private static void ink(MagicMesh m, float R, float drawn, float dry) {
        int n = 24; float pool = clamp(drawn * 1.4f) * (1 - dry); if (pool <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, R * 1.25f, 0, alpha(DEEP, 0.62f * pool));
        for (int zone = 0; zone < 3; zone++) {
            float r0 = zone == 0 ? 0.805f : zone == 1 ? 0.595f : 0.001f, r1 = zone == 0 ? 1 : zone == 1 ? 0.805f : 0.595f, pen = clamp(drawn * 1.55f - 0.27f * zone) * 1.2f, way = zone == 1 ? -1 : 1;
            for (int j = 0; j < 2; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n * way + PI, r = j == 0 ? r0 : r1, w = zone == 2 ? clamp((pen - 0.35f + 0.5f * (1 - Math.abs(cos(a / 2)))) * 2) : clamp((pen - i / (float) n) * 6); m.node(sin(a) * r * R, 0.07f + 0.02f * zone, cos(a) * r * R, 0.5f - 0.5f * sin(a) * r, 0.5f + 0.5f * cos(a) * r, alpha(blend(0xFFE01830, 0xFFFF5040, 0.4f * zone), w * clamp((1 - dry) * 1.6f - 0.6f * (1 - r)))); }
            m.net(SIGN_CRIMSONB, false, n + 1);
            if (pen > 0 && pen < 1.05f && zone < 2) { float a = TAU * Math.min(1, pen) * way + PI, r = (r0 + r1) / 2 * R; glow(m, sin(a) * r, 0.15f, cos(a) * r, 0.55f, 0.9f); }
        }
        m.sigil(SIGN_CRIMSONB, 0, 0.12f, 0, 0, 1, 0, R, 0, 0.02f, drawn, dry, alpha(ROSE, 0.6f), alpha(GOLD, 0.5f));
    }
    /** The nine veins: how one of them runs, {@code f} 0..1 from the throne to the edge of the field. */
    private static float vx, vz;
    private static void vein(int k, float f, float turnTo) { float r = 1.9f + 10.1f * f, a = TAU * k / 9 + 0.35f + 0.42f * sin(f * 5.2f + k * 1.9f) * f + turnTo; vx = sin(a) * r; vz = cos(a) * r; }
    private static final float[] THORNS = {0.30f, 0.62f, 0.93f, 0.45f, 0.80f};

    /** His sigil writes itself in ruby ink. The throne climbs out of it under him: dozens of swords grown together, lion feet, red cushions; he sits down on it as it comes, the sword over his knees, the cheek on his fist. From its foot a net of ruby veins runs out under the foes, thorns with the points of swords grow from it, and the veins drink: beat after beat runs home to the heart over his head. */
    private static void bladeThrone(MagicMesh m, float t) {
        if (t <= 0 || t >= 94) return;
        float y = throne(t), stand = smooth((t - 24) / 6) * (1 - smooth((t - 78) / 8));
        ink(m, 4.4f, clamp((t - 1) / 14), smooth((t - 27) / 13));
        float veil = span(t, 14, 19, 24, 33); if (veil > 0) wall(m, t, 0, 0, 3.9f + 0.4f * veil, 1.9f * veil, veil * 0.9f, INK, RUBY, 26);
        if (y > -8.5f) { float shake = t < 30 ? 0.03f * sin(t * 2.9f) : 0; turn(0.01f * shake, 0, shake * 0.3f); put(m, CrimsonBModels.THRONE, shake, y, 0, 1); }
        float thud = (t - 28.5f) / 13; if (thud > 0 && thud < 1) banks(m, 5, t, 0, 0, 2.9f + 2.2f * ease(thud), 1.15f, 10, (1 - thud) * clamp(thud * 9), EARTH, SOIL);
        float sunk = (t - 79) / 14; if (sunk > 0 && sunk < 1) banks(m, 6, t, 0, 0, 2.3f + 1.3f * sunk, 1.2f, 9, span(t, 79, 83, 87, 93.5f), EARTH, SOIL);
        // the veins
        float run = ease((t - 28) / 13), dry = smooth((t - 78) / 11), beat = t * 0.115f;
        if (run > 0 && dry < 1) for (int k = 0; k < 9; k++) {
            int n = m.some(8, 5); float wide = 0.34f;
            for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) {
                float f = run * i / n; vein(k, f, 0); float x = vx, z = vz; vein(k, f + 0.03f, 0); float dx = vx - x, dz = vz - z, l = 1 / Math.max(1e-4f, (float) Math.sqrt(dx * dx + dz * dz)), w = wide * (1.15f - 0.75f * f) * (j - 1) * (i == n ? 0.1f : 1), p = frac(f * 1.6f + beat + k * 0.13f), hot = j == 1 ? clamp(1 - Math.abs(p - 0.5f) * 5) : 0;
                m.node(x - dz * l * w, j == 1 ? 0.17f + 0.10f * hot : 0.03f, z + dx * l * w, cu(FLOW, 0.1f + 0.4f * j), cv(FLOW, fold(i * 0.7f) * 0.96f + 0.02f), alpha(j == 1 ? blend(0xFFA60A1C, 0xFFFF7050, hot) : 0xFF30020A, (1 - dry) * (j == 1 ? 0.76f : 0.92f)));
            }
            m.net(SIGN_CRIMSONB, false, n + 1);
        }
        // the thorns: some along every vein, the first three round the foe itself when there is one
        boolean foe = m.places > 0; int many = 14;
        for (int i = 0; i < many; i++) {
            float x, z, a; int k = i * 2 % 9; float f = THORNS[i % 5] + 0.03f * (i % 3);
            if (foe && i < 3) { a = TAU * i / 3 + 0.5f; x = m.place[0] + sin(a) * 1.15f; z = m.place[2] + cos(a) * 1.15f; a += PI; f = 0.35f; }
            else { vein(k, f, 0); x = vx; z = vz; a = i * 2.1f; if (foe && Math.abs(x - m.place[0]) + Math.abs(z - m.place[2]) < 1.6f) continue; }
            float u = clamp((t - 29 - 11 * f - 0.6f * (i % 3)) / 6), down = smooth((t - 75 - 4 * rnd(i, 7)) / 9), s = (0.95f + 0.55f * rnd(i, 8)) * (0.7f + 0.3f * back(u)); if (u <= 0 || down >= 1) continue;
            float h = 3.3f * s; turn(a + 0.6f * (1 - u), 0.05f * sin(t * 0.13f + i) * stand, 0.05f * cos(t * 0.11f + i) * stand); put(m, i % 3 == 1 ? CrimsonBModels.THORN1 : CrimsonBModels.THORN0, x, -h * (1 - back(u)) - h * down, z, s);
            if (u < 1) mist(m, i, x, 0.35f, z, 0.8f, 0.55f, 0, EARTH, SOIL, clamp(u * 6) * (1 - u));
        }
        // the heart over his head drinks
        float hy = 5.06f + y, on = span(t, 27, 31, 74, 81), b = frac(beat + 0.5f), thump = (float) Math.exp(-b * 5) + 0.5f * (float) Math.exp(-frac(b + 0.78f) * 6);
        if (on > 0) { glow(m, 0, hy, -0.12f, 1.1f + 0.7f * thump, on * (0.35f + 0.65f * thump)); m.sprite(SPARK, true, 0.1f, hy + 0.12f, -0.05f, 0.5f + 0.7f * thump, t * 0.05f, alpha(0xFFFFC0B0, on * 0.8f)); }
    }

    // ------------------------------------------------------------------ Throne Impact
    private static final float AT = 8, KING = 0.9f;
    private static void piece(MagicMesh m, Props.Model d, float x, float y, float z, float gone) { put(m, d, x, y, z, KING, 0, 0, gone); }

    /** A shadow with a crown grows on the spot, earth trickles down from above. A dead king of stone, sitting on his throne of swords, sinks through a hole in the clouds, turns to face the one who called him, and falls: slabs of meadow stand up all round, a red wall runs out. He opens his eyes for one moment, red; he closes them, and cracks from the crown down. */
    private static void throneImpact(MagicMesh m, float t) {
        if (t <= 0 || t >= 88) return;
        m.hold(AT);
        float slow = smooth((t - 7) / 18), fall = pull((t - 24.5f) / 9.5f), y = 18f - 7.0f * slow - 11.2f * fall + (t > 34 && t < 40 ? 0.35f * sin((t - 34) / 6 * PI) * (1 - (t - 34) / 8) : 0), yaw = PI - 0.95f + 0.8f * (1 - smooth((t - 9) / 20)), near = clamp(1 - y / 17);
        // the shadow, with a crown
        float dark = clamp((t - 1) / 6) * (1 - smooth((t - 33) / 4)), R = 2.2f + 2.6f * near;
        if (dark > 0) {
            m.sign(SOFT, false, 0, 0.03f, AT, 0, 1, 0, R * 1.75f, 0, alpha(0xFF160408, dark * (0.65f + 0.3f * near)));
            for (int j = 0; j < 2; j++) for (int i = 0; i <= 10; i++) { float x = (i / 5f - 1) * R * (j == 0 ? 0.86f : 1.06f), z = R * (j == 0 ? -0.78f : i % 2 == 0 ? (i == 4 || i == 6 ? 0.95f : i == 0 || i == 10 ? 0.62f : 0.78f) : i == 5 ? 1.25f : -0.02f); if (j == 1 && i == 5) z = R * 0.10f; m.node(-x, 0.06f, AT + z, 0.5f, 0.5f, alpha(0xFF0C0206, dark * (0.62f + 0.33f * near))); }
            m.net(SOFT, false, 11);
        }
        // the clouds he comes through, and what he drags down with him
        float sky = span(t, 0.5f, 7, 30, 46), hole = 1.4f + 2.4f * smooth((t - 6) / 12);
        if (sky > 0) for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = TAU * i / n + 0.012f * t, r = hole + 1.6f * (i % 3) * 0.7f, s = 1.9f + 0.8f * rnd(i, 21), c = 12.6f + 0.9f * sin(i * 2.1f) - 1.6f * pull((t - 25) / 9) * (i % 2); mist(m, i, sin(a) * r * 1.3f, c, AT + cos(a) * r * 1.3f, s * 1.35f, s * 0.85f, 0.15f * sin(a), 0xFF0C0407, 0xFF96241A, sky); }
        float trail = span(t, 24, 28, 33, 39); if (trail > 0) for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * 2.4f, r = 1.7f + 0.8f * rnd(i, 25); m.point(sin(a) * r, y + 8 + 5.5f * fall, AT + cos(a) * r, 0.55f, alpha(0xFF3A2026, 0)); m.point(sin(a) * r * 0.9f, y + 6 + 2 * fall, AT + cos(a) * r * 0.9f, 0.6f, alpha(0xFF4A2A2E, trail * 0.7f)); m.point(sin(a) * r * 0.8f, y + 3, AT + cos(a) * r * 0.8f, 0.35f, alpha(0xFF6A2A28, trail * 0.4f)); m.ribbon(SMOKE, false, 1, t * 0.1f + i); }
        // earth that trickles from his plinth
        float crumbs = span(t, 9, 14, 24, 29); if (crumbs > 0) for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * 2.4f, r = 1.0f + 2.0f * rnd(i, 27), e = frac(t * 0.07f + rnd(i, 28)), h = y * (1 - e * e); turn(a + t * 0.3f, t * 0.4f + i, 0); put(m, i % 2 == 0 ? CrimsonBModels.ROCK0 : CrimsonBModels.ROCK1, sin(a) * r, h, AT + cos(a) * r, 0.34f * crumbs * clamp((1 - e) * 5)); }
        // the landing
        float hit = (t - 33.7f) / 13;
        if (hit > 0) {
            if (hit < 1) { wall(m, t, 0, AT, mix(3.4f, 8.6f, ease(hit)), 4.0f * (1 - 0.8f * hit) * clamp(hit * 9), 1 - hit * hit, BLOOD, 0xFFC02834, 32); banks(m, 9, t, 0, AT, mix(3.6f, 8.0f, ease(hit)), 1.75f, 13, (1 - hit) * 0.95f, EARTH, SOIL); fling(m, CrimsonBModels.ROCK0, CrimsonBModels.SLAB1, 3, 0, 0.3f, AT, 3.4f, 4.6f, 5.5f, 0.75f, m.some(9, 5), hit * 0.8f); }
            float sink = smooth((t - 74) / 11);
            for (int i = 0; i < 18; i++) {                                         // two rings of torn meadow that stand up and stay
                boolean outer = i >= 10; int k = outer ? i - 10 : i; float a = TAU * (k + (outer ? 0.4f : 0.1f) + 0.3f * rnd(i, 31)) / (outer ? 8 : 10), late = outer ? 1.6f : 0, u = back(clamp((t - 33.8f - late) / 4)), r = outer ? 6.1f + 0.5f * rnd(i, 32) : 4.25f, s = (outer ? 1.25f : 1.75f) * (0.85f + 0.4f * rnd(i, 33)); if (u <= 0 || sink >= 1) continue;
                lean(a + 0.4f * (rnd(i, 34) - 0.5f), sin(a), cos(a), outer ? (0.30f + 0.2f * rnd(i, 35)) * u : (i % 3 == 1 ? 0.8f : -0.95f - 0.25f * rnd(i, 35)) * u); float lift = (outer ? 0.32f : 0.95f) * u - 1.9f * sink;
                put(m, i % 3 == 0 ? CrimsonBModels.SLAB0 : i % 3 == 1 ? CrimsonBModels.SLAB1 : CrimsonBModels.SLAB2, sin(a) * r, lift, AT + cos(a) * r, s);
            }
        }
        if (t < 7 || y > 17.8f) { m.hold(-1); return; }
        // the king: whole until tick 60, then piece by piece
        float shake = t > 57 && t < 66 ? 0.035f * sin(t * 3.1f) * smooth((t - 57) / 3) : 0, headOff = clamp((t - 62) / 9), backOff = clamp((t - 65) / 11), bodyOff = smooth((t - 67) / 10), lapOff = smooth((t - 71) / 10), baseOff = smooth((t - 74) / 11), cx = shake, S = KING;
        turn(yaw, 0, shake); float bx = sin(yaw), bz = cos(yaw);
        if (baseOff < 1) piece(m, CrimsonBModels.KING_BASE, cx, y - 1.4f * baseOff * baseOff, AT, baseOff);
        if (lapOff < 1) piece(m, CrimsonBModels.KING_LAP, cx, y - 0.6f * lapOff, AT, lapOff);
        if (bodyOff < 1) { lean(yaw, bx, bz, 0.22f * bodyOff); piece(m, CrimsonBModels.KING_BODY, cx, y - 0.8f * bodyOff, AT, bodyOff); }
        if (backOff < 1) { lean(yaw, -bx, -bz, 1.25f * backOff * backOff * backOff); piece(m, CrimsonBModels.KING_BACK, cx - bx * 0.8f * backOff * backOff, y, AT - bz * 0.8f * backOff * backOff, smooth((t - 70) / 7)); }
        if (headOff < 1) {                                                          // the head rolls off his shoulder
            float g = headOff * headOff, q = 1.9f * g; lean(yaw, bz, -bx, q); float px = cx - bx * 0.45f * S + bz * 3.4f * g, py = y + (7.4f - 6.0f * g * g) * S + 0.7f * sin(headOff * PI) * 0.4f, pz = AT - bz * 0.45f * S - bx * 3.4f * g;
            on(px, py, pz, 0, -7.4f * S, 0.45f * S); piece(m, CrimsonBModels.KING_HEAD, ax, ay, az, smooth((t - 68) / 3));
            float look = span(t, 42.5f, 45, 54, 57.5f);
            if (look > 0) {
                float hx = ax, hy = ay, hz = az; Props.thing(m, KIT_CRIMSONB, CrimsonBModels.KING_EYES, hx, hy, hz, ux, uy, uz, sx, sy, sz, S, -99, 99, 1, 0.25f * look, 0xFFFF4038, 1 - clamp(look * 1.2f));
                for (int s = -1; s < 2; s += 2) { on(hx, hy, hz, 0.30f * s * S, 8.57f * S, 0.75f * S); glow(m, ax, ay, az, 0.72f, look * 0.8f); }
            }
        }
        // ruby light in the cracks, from the crown down, and what falls
        for (int i = 0; i < 5; i++) { float e = span(t, 57.5f + 2.2f * i, 60 + 2.2f * i, 63 + 2.4f * i, 69 + 2.6f * i), h = (9.0f - 1.8f * i) * S, a = yaw + 0.7f * sin(i * 2.3f); if (e > 0) for (int s = 0; s < 2; s++) { float q = a + s * PI, r = i < 1 ? 0.9f : i < 3 ? 1.5f : 2.3f; m.point(sin(q - 0.7f) * r, h + 0.55f, AT + cos(q - 0.7f) * r, 0.05f, alpha(0xFFFF6048, e)); m.point(sin(q - 0.2f) * r * 1.1f, h - 0.1f, AT + cos(q - 0.2f) * r * 1.1f, 0.17f, alpha(0xFFFF6048, e)); m.point(sin(q + 0.1f) * r * 1.1f, h - 0.5f, AT + cos(q + 0.1f) * r * 1.1f, 0.12f, alpha(0xFFFF6048, e)); m.point(sin(q + 0.6f) * r, h - 1.3f, AT + cos(q + 0.6f) * r, 0.03f, alpha(0xFFFF6048, e)); m.ribbon(SOFT, false, 0, 0.5f); } }
        fling(m, CrimsonBModels.ROCK0, CrimsonBModels.ROCK1, 11, 0, 7.5f, AT, 1.0f, 2.6f, 0.6f, 0.7f, m.some(8, 4), (t - 64) / 16); fling(m, CrimsonBModels.ROCK1, CrimsonBModels.ROCK0, 17, 0, 4.0f, AT, 1.8f, 2.8f, 0.8f, 0.85f, m.some(8, 4), (t - 70) / 15);
        float end = span(t, 65, 72, 78, 87.5f); banks(m, 13, t, 0, AT, 2.6f + 0.05f * (t - 65), 1.7f, 10, end * 0.9f, EARTH, SOIL);
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Last Command
    private static final Props.Model[] HELMS = {CrimsonBModels.HELM0, CrimsonBModels.HELM1, CrimsonBModels.HELM2, CrimsonBModels.HELM3, CrimsonBModels.HELM4};
    private static final float[] c4 = new float[12];
    private static final int[] q4 = new int[4];
    /** What a corner of the lion is made of, by the cell it was painted with: gold eyes, pale teeth, a black nose, the light in its throat; the rest is ruby. */
    private static int stuff(float u, float v) { u *= 256; v *= 256; return v > 90 && v < 130 && u > 47 && u < 81 ? GOLD : u > 239 && v > 159 ? 0xFFFFF0E4 : v > 159 && v < 177 && u > 207 && u < 225 ? 0xFFFF8060 : v > 159 && v < 177 && u > 191 && u < 209 ? 0xFF20040A : v < 129 ? 0xFF9E0E22 : 0xFFE0283A; }
    /** A solid model drawn as thick ruby glass: deep where you look into it, bright along its outline, see-through as a whole; turned as set before. */
    private static void glass(MagicMesh m, Props.Model d, float x, float y, float z, float s, float on) {
        if (on <= 0.02f) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int i = 0; i < d.faces; i++) {
            for (int k = 0; k < 4; k++) { int a = i * 12 + k * 3; float p = d.at[a] * s, q = d.at[a + 1] * s, r = d.at[a + 2] * s; c4[k * 3] = x + sx * p + ux * q + fx * r; c4[k * 3 + 1] = y + sy * p + uy * q + fy * r; c4[k * 3 + 2] = z + sz * p + uz * q + fz * r; }
            float a0 = c4[6] - c4[0], a1 = c4[7] - c4[1], a2 = c4[8] - c4[2], b0 = c4[9] - c4[3], b1 = c4[10] - c4[4], b2 = c4[11] - c4[5], nx = a1 * b2 - a2 * b1, ny = a2 * b0 - a0 * b2, nz = a0 * b1 - a1 * b0, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (l < 1e-7f) continue; nx /= l; ny /= l; nz /= l;
            float vx = ex - c4[0], vy = ey - c4[1], vz = ez - c4[2], v = nx * vx + ny * vy + nz * vz; if (v <= 0) continue; v /= (float) Math.sqrt(vx * vx + vy * vy + vz * vz);
            int base = stuff((d.uv[i * 8] + d.uv[i * 8 + 4]) / 2, (d.uv[i * 8 + 1] + d.uv[i * 8 + 5]) / 2); boolean own = base == GOLD || base == 0xFFFFF0E4 || base == 0xFF20040A || base == 0xFFFF8060; float lit = own ? 1 : 0.62f + 0.30f * ny + 0.22f * (nx * 0.55f - nz * 0.83f), rim = own ? 0 : (1 - v) * (1 - v) * 0.75f; if (base == 0xFFFF8060) for (int k = 0; k < 4; k++) q4[k] = alpha(blend(0xFFFF8A58, 0xFF5A0612, clamp(d.at[i * 12 + k * 3 + 2] * 1.5f - 0.15f)), on);
            else for (int k = 0; k < 4; k++) { float ao = (d.col[i * 4 + k] >> 16 & 255) / 255f * lit; int c = blend(blend(DEEP, base, own ? 1 : clamp(ao * 1.15f)), 0xFFFFB090, clamp(rim + (own ? 0 : Math.max(0, ao - 0.85f)))); q4[k] = alpha(c, on * (own ? 1 : 0.95f)); }
            m.node(c4[0], c4[1], c4[2], 0.5f, 0.5f, q4[0]); m.node(c4[3], c4[4], c4[5], 0.5f, 0.5f, q4[1]); m.node(c4[9], c4[10], c4[11], 0.5f, 0.5f, q4[3]); m.node(c4[6], c4[7], c4[8], 0.5f, 0.5f, q4[2]);
            m.net(SOFT, false, 2);
        }
    }
    /** From the black red of an edge through ruby to the light on a bevel. */
    private static int ruby(float k) { return k < 0.45f ? blend(0xFF1E0208, 0xFF8E0618, k / 0.45f) : k < 0.80f ? blend(0xFF8E0618, 0xFFF0283C, (k - 0.45f) / 0.35f) : blend(0xFFF0283C, 0xFFFFEAE4, (k - 0.80f) / 0.20f); }
    /** A cut stone, deep ruby glass: first the facets of its far side, a light in its middle ({@code core}), then the near side, which lets them through; every facet with its dark bevel. Turned as set before. */
    private static void gem(MagicMesh m, Props.Model d, float x, float y, float z, float s, float core, float on) {
        if (on <= 0.02f) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int side = core > 0 ? 0 : 1; side < 2; side++) {
            for (int i = 0; i < d.faces; i++) {
                float shade = (d.col[i * 4] >> 16 & 255) / 255f + (d.col[i * 4 + 1] >> 16 & 255) / 255f + (d.col[i * 4 + 2] >> 16 & 255) / 255f; if (side == 0 && shade < 0.55f) continue;
                for (int k = 0; k < 4; k++) { int a = i * 12 + k * 3; float p = d.at[a] * s, q = d.at[a + 1] * s, r = d.at[a + 2] * s; c4[k * 3] = x + sx * p + ux * q + fx * r; c4[k * 3 + 1] = y + sy * p + uy * q + fy * r; c4[k * 3 + 2] = z + sz * p + uz * q + fz * r; }
                float a0 = c4[6] - c4[0], a1 = c4[7] - c4[1], a2 = c4[8] - c4[2], b0 = c4[9] - c4[3], b1 = c4[10] - c4[4], b2 = c4[11] - c4[5], nx = a1 * b2 - a2 * b1, ny = a2 * b0 - a0 * b2, nz = a0 * b1 - a1 * b0, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz); if (l < 1e-7f) continue;
                float v = nx * (ex - c4[0]) + ny * (ey - c4[1]) + nz * (ez - c4[2]); if (v <= 0 == (side == 1)) continue;
                float h = Math.max(0, (nx * 0.35f + ny * 0.72f + nz * 0.60f) / l), own = 0.86f + 0.22f * h * h;
                for (int k = 0; k < 4; k++) { float c = (d.col[i * 4 + k] >> 16 & 255) / 255f; q4[k] = core <= 0 ? alpha(ruby(c * own), on * 0.90f) : side == 0 ? alpha(ruby(c * 0.62f), on * 0.95f) : alpha(ruby(c * own), on * (c < 0.21f ? 0.92f : c > 0.79f ? 0.95f : 0.66f)); }
                m.node(c4[0], c4[1], c4[2], 0.5f, 0.5f, q4[0]); m.node(c4[3], c4[4], c4[5], 0.5f, 0.5f, q4[1]); m.node(c4[9], c4[10], c4[11], 0.5f, 0.5f, q4[3]); m.node(c4[6], c4[7], c4[8], 0.5f, 0.5f, q4[2]);
                m.net(SOFT, false, 2);
            }
            if (side == 0 && core > 0.02f) { m.sprite(SOFT, false, x, y, z, 1.15f * s, 0, alpha(0xFFFF2A38, 0.85f * core * on)); m.sprite(SOFT, true, x, y, z, 0.62f * s, 0, alpha(0xFFFFB070, 0.75f * core * on)); }
        }
    }
    /** The long cloak of one guard: from the shoulders at height {@code top} to the hem; {@code wide} how far the hem spreads, {@code blow} how far it is blown back. */
    private static void cloak(MagicMesh m, float t, int id, float x, float z, float yaw, float top, float wide, float blow, float on) {
        if (on <= 0.02f) return;
        int n = id < 4 ? 6 : 4, h1 = id < 4 ? 3 : 2;
        for (int j = 0; j <= h1; j++) for (int i = 0; i <= n; i++) {
            float f = j / (float) h1, a = yaw + PI + (i / (float) n - 0.5f) * (4.7f + 1.2f * clamp((wide - 0.66f) * 2)), r = mix(0.50f, wide, (float) Math.pow(f, 0.8)) + (0.07f * (i % 2 == 0 ? 1 : -1) + 0.05f * sin(t * 0.35f + i * 1.3f + id)) * f, h = Math.max(0.03f, top * (1 - f)), k = blow * f * f;
            m.node(x + sin(a) * r - sin(yaw) * k, h + 0.35f * k, z + cos(a) * r * 0.85f - cos(yaw) * k, (112.5f + 47f * i / n) / 256f, (160.5f + 63f * f) / 256f, alpha(blend(0xFFFFFFFF, 0xFF8A7078, i % 2 == 0 ? 0 : 0.8f), on));
        }
        m.net(KIT_CRIMSONB, false, n + 1);
    }

    /** He breaks his own decree staff over the knee. Behind him on both sides red cloaks lift off the ground: his guards kneel, stand up, five each side in a wedge, every helmet another one; they draw, one stamp, one shout. It has the face of a lion: it gathers over the king, opens its jaws and rolls over the field. Then they kneel again and are only empty cloaks that fall. */
    private static void lastCommand(MagicMesh m, float t) {
        if (t <= 0 || t >= 90) return;
        // the staff
        float show = back((t - 1) / 4), broke = clamp((t - 9.3f) / 13);
        if (t < 23) for (int s = 0; s < 2; s++) {
            float a = mix(0.96f, 1.30f, smooth((t - 4) / 3)), hx = 0.26f, hy = 1.42f, hz = 0.55f; if (t > 7) { float u = pull((t - 7) / 2.3f); hy = mix(1.58f, 1.02f, u); hz = mix(0.45f, 0.52f, u); }
            if (broke <= 0) { along(s == 0 ? 1 : -1, 0.04f * (s == 0 ? 1 : -1), 0, 0, 0, 1, 0); put(m, CrimsonBModels.STAFF, hx, hy, hz, 0.95f * show); }
            else { float g = broke, d = (s == 0 ? 1 : -1); along(d * cos(4.5f * g), sin(4.5f * g) + 0.05f, 0.4f * g, 0, 0, 1, 0); put(m, CrimsonBModels.STAFF, hx + d * 1.5f * g, Math.max(0.06f, 1.02f + 1.9f * g - 4.6f * g * g), hz + 0.7f * g, 0.95f, 0, 0, clamp((g - 0.7f) / 0.3f)); }
        }
        float snap = span(t, 9, 9.8f, 10.5f, 16); if (snap > 0) { glow(m, 0.26f, 1.05f, 0.55f, 0.95f, snap); m.sprite(SPARK, true, 0.26f, 1.05f, 0.6f, 0.9f * snap, 0.4f, alpha(WARM, snap)); }
        // the shout: it gathers over the king from every visor, and rolls away
        float lionOn = span(t, 21, 29, 43, 57), roll = smooth((t - 29) / 27), ls = mix(0.9f, 2.75f, smooth((t - 20) / 9.5f)) + 0.9f * roll, lx = 0, ly = 5.75f - 1.9f * roll + 0.10f * sin(t * 0.5f), lz = 0.7f - 1.1f * span(t, 25, 28, 28.5f, 31) + 10.3f * roll + 1.6f * smooth((t - 28.5f) / 3);
        // the guards
        for (int k = 0; k < 10; k++) {
            int i = k / 2; float s = k % 2 == 0 ? 1 : -1, d = 0.9f * i, S = 1.12f, x = s * (2.25f + 1.5f * i), z = -0.6f - 1.45f * i, r1 = smooth((t - 4 - d) / 7), r2 = smooth((t - 14 - 0.7f * d) / 8), dn = smooth((t - 60 - 0.5f * d) / 9), e = clamp((t - 71 - 0.8f * d) / 7), fade = clamp((t - 82) / 7.5f);
            if (r1 <= 0 || fade >= 1) continue;
            float up = r2 * (1 - dn), stamp = span(t, 26.2f, 27.6f, 27.7f, 28.4f), y = (-1.15f * (1 - up) - 1.75f * (1 - r1)) * S + 0.10f * stamp, yaw = 0, gust = span(t, 29, 31, 50, 58), top = Math.max(0.12f, (2.52f * S + y) * (1 - 0.93f * smooth(e)));
            cloak(m, t, k, x, z, yaw, top, mix(1.15f, 0.66f, up) + 0.35f * smooth(e), 0.75f * gust, 1 - fade);
            turn(yaw, -0.10f * gust, 0); if (e < 0.95f) put(m, k < 4 ? CrimsonBModels.GUARD : CrimsonBModels.FAR, x, y, z, S, 0, 0, clamp(e * 1.6f));
            // the helmet; at the end it drops into the empty cloak and rolls over
            float drop = clamp((t - 73 - 0.8f * d) / 6), hy = y + 2.74f * S; if (drop > 0) { float g = drop * drop; hy = mix(hy, 0.30f, g) + (drop > 0.8f ? 0.10f * sin((drop - 0.8f) * 5 * PI) : 0); turn(yaw + 0.5f * s * g, -0.5f * g, 1.1f * s * g); } else turn(yaw, (0.10f - 0.42f * (1 - up)) + 0.20f * span(t, 28, 30, 44, 52), 0);
            put(m, HELMS[(i + (k % 2 == 0 ? 0 : 2)) % 5], x + 0.25f * s * drop, hy, z + 0.25f * drop, S, 0, 0, fade);
            if (e >= 1 || r1 < 0.6f) continue;
            // arm and sword: planted in front while they kneel, drawn upright, thrust out at the shout
            float draw = smooth((t - 20 - 0.4f * d) / 4), cry = pull((t - 27.8f) / 2.2f) * (1 - smooth((t - 52 - 0.4f * d) / 7)), a = mix(mix(0.72f, 1.05f, draw), 2.15f, cry), shx = x - 0.62f * S, shy = y + 2.32f * S; a = mix(a, 0.72f, dn);
            turn(yaw, 0, 0); along(0, cos(a), -sin(a), 0, sin(a), cos(a), 0); put(m, k < 4 ? CrimsonBModels.GUARD_ARM : CrimsonBModels.FAR_ARM, shx, shy, z, S, 0, 0, clamp(e * 1.6f));
            float px = shx, py = shy - cos(a) * 0.98f * S, pz = z + sin(a) * 0.98f * S, pitch = mix(mix(-PI / 2, PI / 2 + 0.05f, draw * (1 - dn)), 0.95f, cry * (1 - dn)); along(0, sin(pitch), cos(pitch), 0, cos(pitch), -sin(pitch), 0); put(m, k < 4 ? CrimsonBModels.GUARD_SWORD : CrimsonBModels.FAR_SWORD, px, py, pz, S * 0.95f, 0, 0, clamp(e * 1.6f));
            // the voice out of the visor
            float voice = span(t, 21 + 0.3f * d, 25, 30, 35); if (voice > 0) { float vy = y + 3.05f * S, vz0 = z + 0.4f; m.point(x, vy, vz0, 0.10f, alpha(ROSE, voice * 0.8f)); m.point(mix(x, lx, 0.35f), mix(vy, ly, 0.45f) + 0.6f, mix(vz0, lz, 0.25f), 0.42f, alpha(RUBY, voice * 0.75f)); m.point(mix(x, lx, 0.75f), mix(vy, ly, 0.85f) + 0.5f, mix(vz0, lz, 0.65f) - 0.8f, 0.55f, alpha(RUBY, voice * 0.7f)); m.point(lx, ly, lz - 1.0f, 0.25f, alpha(DEEP, 0)); m.ribbon(RIBBON, false, 1, -t * 0.09f + k); }
        }
        float dust = (t - 27.6f) / 9; if (dust > 0 && dust < 1) for (int i = 0; i < 10; i++) { float s = i % 2 == 0 ? 1 : -1, d = i / 2; mist(m, i, s * (2.25f + 1.5f * d), 0.35f, -0.1f - 1.45f * d, 0.7f + 0.8f * dust, 0.45f + 0.4f * dust, 0, EARTH, SOIL, (1 - dust) * clamp(dust * 8) * 0.9f); }
        for (int i = 0; i < 2; i++) { float e = (t - 29.6f - 9 * i) / 13; if (e > 0 && e < 1) wall(m, t + 7 * i, 0, 0, mix(2.0f, 12.2f, 1 - (1 - e) * (1 - e)), (2.3f - 0.5f * i) * (1 - 0.7f * e) * clamp(e * 6), (1 - e * e) * (0.95f - 0.2f * i), BLOOD, 0xFFC02834, 18); }
        if (lionOn > 0) {
            float jaws = mix(0.10f, 0.78f, back((t - 28) / 3.5f)) + 0.05f * sin(t * 1.3f), nod = 0.16f * span(t, 24, 28, 28.5f, 32);
            turn(0.05f * sin(t * 0.2f), nod + 0.10f, 0); on(lx, ly, lz, 0, -0.16f * ls, 0.12f * ls); float jx = ax, jy = ay, jz = az; glow(m, lx, ly - 0.1f * ls, lz + 0.35f * ls, 0.8f * ls, lionOn * 0.8f);
            glass(m, CrimsonBModels.LION, lx, ly, lz, ls, lionOn); turn(0.05f * sin(t * 0.2f), nod + 0.10f - jaws, 0); glass(m, CrimsonBModels.LION_JAW, jx, jy, jz, ls, lionOn);
        }
    }

    // ------------------------------------------------------------------ a thick stream of molten ruby
    private static final float[] way = new float[3 * 16];
    /** Lays the way of an arch: from a to b, {@code high} over the straight line in its middle, only its part from {@code from} to {@code to}. */
    private static void arch(float ax, float ay, float az, float bx, float by, float bz, float high, float from, float to, int n) {
        for (int i = 0; i <= n; i++) { float u = mix(from, to, i / (float) n); way[i * 3] = mix(ax, bx, u); way[i * 3 + 1] = mix(ay, by, u) + high * 4 * u * (1 - u); way[i * 3 + 2] = mix(az, bz, u); }
    }
    /** The stream along the way: dark at its edges, bright in the middle, a hot place runs along it; w0 and w1 = half its width at both ends (0 = drawn out to a point). */
    private static void stream(MagicMesh m, int n, float w0, float w1, float swell, int body, int heart, float hot, float on) {
        if (on <= 0.02f) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) {
            int a = Math.max(0, i - 1) * 3, b = Math.min(n, i + 1) * 3, c = i * 3; float dx = way[b] - way[a], dy = way[b + 1] - way[a + 1], dz = way[b + 2] - way[a + 2], vx = ex - way[c], vy = ey - way[c + 1], vz = ez - way[c + 2], px = dy * vz - dz * vy, py = dz * vx - dx * vz, pz = dx * vy - dy * vx, l = 1 / Math.max(1e-4f, (float) Math.sqrt(px * px + py * py + pz * pz)), f = i / (float) n, w = (mix(w0, w1, f) + swell * sin(f * PI)) * (1 + 0.16f * sin(f * 11 - hot * 30)) * (j - 1), k = clamp(1 - Math.abs(frac(hot) * 1.3f - 0.15f - f) * 5);
            m.node(way[c] + px * l * w, way[c + 1] + py * l * w, way[c + 2] + pz * l * w, 0.5f, 0.5f, alpha(j == 1 ? blend(body, heart, 0.35f + 0.65f * k) : DEEP, on * (j == 1 ? 0.98f : 0.88f)));
        }
        m.net(SOFT, false, n + 1);
    }

    /** Liquid that is drawn along the way: a thin thread with swellings that run from its start to its end, each with light on it; wide where it leaves the ground. */
    private static void flow(MagicMesh m, int n, float wide, float run, boolean torn, boolean tip) {
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) {
            int a = Math.max(0, i - 1) * 3, b = Math.min(n, i + 1) * 3, c = i * 3; float dx = way[b] - way[a], dy = way[b + 1] - way[a + 1], dz = way[b + 2] - way[a + 2], vx = ex - way[c], vy = ey - way[c + 1], vz = ez - way[c + 2], px = dy * vz - dz * vy, py = dz * vx - dx * vz, pz = dx * vy - dy * vx, l = 1 / Math.max(1e-4f, (float) Math.sqrt(px * px + py * py + pz * pz)), f = i / (float) n;
            float swell = 0.5f + 0.5f * sin(TAU * (f * 2.1f - run)), foot = torn ? 0 : (float) Math.exp(-f * 22), w = (i == 0 && torn || i == n && tip ? 0.02f : wide * (0.50f + 0.95f * swell * swell + 0.9f * foot)) * (j - 1);
            m.node(way[c] + px * l * w, way[c + 1] + py * l * w, way[c + 2] + pz * l * w, 0.5f, 0.5f, alpha(j == 1 ? blend(0xFF72040F, 0xFFFF7A50, swell * swell * swell) : 0xFF4A0410, j == 1 ? 1 : 0.92f));
        }
        m.net(SOFT, false, n + 1);
    }

    // ------------------------------------------------------------------ Blood Tithe
    /** He holds out an empty goblet. The old collecting chest jumps open before him, the goblet settles in it and grows; from the ground in a ring of eight blocks thick ruby rises in arches and falls into it, until it is a giant cup with carved lions, full to the rim; it runs over, and gold-red wine runs out to the friends. */
    private static void bloodTithe(MagicMesh m, float t) {
        if (t <= 0 || t >= 56) return;
        float cz = 2.3f, jump = clamp((t - 5) / 4.5f), y = -1.3f + 1.3f * back(jump) + 1.1f * sin(jump * PI), sink = smooth((t - 48) / 7), lid = 1.95f * back((t - 9.5f) / 3.5f) * (1 - smooth((t - 45) / 4)), knock = t > 9.5f && t < 14 ? 0.06f * sin((t - 9.5f) * 2.2f) * (1 - (t - 9.5f) / 4.5f) : 0;
        if (t > 5) {
            turn(0, 0, knock); put(m, CrimsonBModels.CHEST, 0, y - 1.35f * sink, cz, 1.12f); on(0, y - 1.35f * sink, cz, 0, 1.03f * 1.12f, -0.66f * 1.12f); float hx = ax, hy = ay, hz = az; turn(0, lid, knock); put(m, CrimsonBModels.CHEST_LID, hx, hy, hz, 1.12f);
            float d = (t - 9) / 8; if (d > 0 && d < 1) banks(m, 21, t, 0, cz, 1.3f + ease(d), 0.75f, 8, (1 - d) * clamp(d * 8) * 0.9f, EARTH, SOIL);
            if (sink > 0) banks(m, 22, t, 0, cz, 1.2f + 0.4f * sink, 0.7f, 7, span(t, 48, 50, 52, 55.5f) * 0.9f, EARTH, SOIL);
        }
        // the cup: in his hand, over the chest, giant, and home again
        float go = smooth((t - 8.5f) / 5), home = smooth((t - 43) / 6), k = go * (1 - home), full = smooth((t - 17) / 13) * (1 - smooth((t - 41) / 4)), S = mix(0.44f, 1.15f + 2.75f * smooth((t - 12) / 17), k) * back(t / 3) * (1 - smooth((t - 51.5f) / 3.5f)), swell = 1 + 0.04f * sin(t * 1.1f) * full;
        float cx = mix(0.31f, 0, k), cy = mix(1.36f, 0.98f, k) + 1.1f * sin(k * PI), gz = mix(0.62f, cz, k); S *= swell;
        turn(0.5f * go + 0.9f * smooth((t - 12) / 30), 0, 0); put(m, CrimsonBModels.CUP, cx, cy, gz, S);
        if (full > 0.02f) {                                                          // the wine in it, domed a little when it is full
            int n = 12; float r = 0.355f * S, h = cy + S * (0.72f + 0.29f * full);
            for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = r * j / 2; m.node(cx + sin(a) * q, h + (0.05f * S * (1 - j * j / 4f)) * full + 0.03f * sin(a * 3 + t * 0.6f) * j, gz + cos(a) * q, cu(FLOW, 0.5f + 0.45f * sin(a) * j / 2), cv(FLOW, 0.5f + 0.45f * cos(a) * j / 2), alpha(j == 2 ? 0xFFC83028 : BLOOD, 0.85f)); }
            m.net(SIGN_CRIMSONB, false, n + 1);
        }
        // the tithe: it wells up in the ring and rises
        float well = span(t, 13.5f, 18, 19, 30); if (well > 0) wall(m, t, 0, 0, 8.0f, 1.1f * well, well * 0.8f, 0xFF700614, 0xFF9A1420, 22);
        for (int i = 0; i < 10; i++) {
            float late = 0.5f * (i * 7 % 10), a = TAU * (i + 0.3f + 0.35f * rnd(i, 57)) / 10, u = smooth((t - 15.5f - late) / 8), v = smooth((t - 29 - late * 0.8f) / 9); if (u <= 0.01f || v >= 0.99f) continue;
            float r = 8.0f * (0.93f + 0.1f * rnd(i, 51)); arch(sin(a) * r, 0, cos(a) * r, cx + sin(a) * 0.12f * S, cy + S * 0.95f, gz + cos(a) * 0.12f * S, 2.0f + 2.6f * rnd(i, 52), v, u, 12); for (int j = 1; j < 12; j++) { float w = 0.34f * sin(j * (0.45f + 0.35f * rnd(i, 54)) - t * 0.38f + i * 2.3f) * sin(j / 12f * PI); way[j * 3] += cos(a) * w; way[j * 3 + 1] += 0.6f * w; way[j * 3 + 2] -= sin(a) * w; }
            flow(m, 12, (0.10f + 0.09f * rnd(i, 53)) * (1 - 0.7f * v), t * 0.115f + i * 0.37f, v > 0, u < 1);
            if (v < 0.4f) mist(m, i, sin(a) * r, 0.30f, cos(a) * r, 0.75f, 0.45f, 0, 0xFFB01828, 0xFF3A0410, clamp(u * 4) * (1 - v * 2.5f));
        }
        // it runs over: down the sides of cup and chest, along the ground to the friends
        float pour = smooth((t - 28) / 7), dry = smooth((t - 38) / 6), top = cy + S, R = 0.42f * S;
        if (pour > 0.01f && dry < 0.99f) {                                           // a skirt of wine over the rim, in tongues of different length
            int n = 20; for (int j = 0; j < 5; j++) for (int i = 0; i <= n; i++) {
                int q = i % n, z = q % 4; float a = TAU * i / n + (z == 1 ? 0.05f : z == 3 ? -0.05f : 0) * (j - 1.5f), tongue = z == 0 ? 0.10f : (z == 2 ? 1f : 0.80f) * (0.55f + 0.45f * rnd(q / 4, 55)), low = pour * tongue * (top - 0.6f), f = mix(dry * 0.95f, 1, j / 4f), r = R * (j == 0 ? 0.92f : 1.03f) + (z == 2 ? 0.14f : 0.04f) * (0.5f + f);
                m.node(cx + sin(a) * r, j == 0 && dry < 0.05f ? top + 0.05f : top + 0.05f - low * f, gz + cos(a) * r, 0.5f, 0.5f, alpha(blend(z == 0 ? 0xFF5A0610 : z == 2 ? 0xFFB8181E : 0xFF7E0A16, 0xFFFFA040, j == 0 ? 0.45f : z == 2 ? 0.30f * clamp(1 - Math.abs(frac(t * 0.10f + rnd(q / 4, 56)) * 1.4f - 0.2f - f) * 3.5f) : 0), (1 - dry * dry) * (z == 0 && j > 1 ? 0 : 0.96f)));
            }
            m.net(SOFT, false, n + 1);
        }
        for (int i = 0; i < 6; i++) {
            float late = 0.7f * i, a = TAU * i / 6 + 0.45f, sa = sin(a), ca = cos(a);
            float g = smooth((t - 31.5f - late) / 8), w = smooth((t - 42 - late * 0.4f) / 7); if (g <= 0.01f || w >= 0.99f) continue;
            int n = 7; for (int s = 0; s < 3; s++) for (int j = 0; j <= n; j++) {
                float f = mix(w, g, j / (float) n), r = 0.42f * S + 0.7f + 5.2f * f, b = a + 0.30f * sin(f * 5 + i * 2), x = cx + sin(b) * r, z = gz + cos(b) * r, e = 0.34f * (1.35f - 0.6f * f) * (j == n || j == 0 && w > 0 ? 0.15f : 1) * (s - 1), h = clamp(1 - Math.abs(frac(t * 0.09f + i * 0.31f) - f) * 5);
                m.node(x + ca * e, s == 1 ? 0.16f : 0.03f, z - sa * e, 0.5f, 0.5f, alpha(s == 1 ? blend(0xFFD8402A, 0xFFFFD468, 0.35f + 0.65f * h) : 0xFF6A0A14, s == 1 ? 1 : 0.92f));
            }
            m.net(SOFT, false, n + 1);
        }
        float gleam = span(t, 27, 30, 40, 44); if (gleam > 0) { m.sprite(SOFT, false, cx, cy + S * 1.05f, gz, 1.0f * S * 0.6f, 0, alpha(GOLD, 0.45f * gleam)); m.sprite(SPARK, true, cx + 0.3f * S, cy + S, gz + 0.3f * S, 0.9f * gleam, t * 0.06f, alpha(WARM, gleam)); }
    }

    // ------------------------------------------------------------------ Thousand Cut
    private static final Props.Model[] STONE = {CrimsonBModels.RUBY_ROUGH, CrimsonBModels.RUBY0, CrimsonBModels.RUBY1, CrimsonBModels.RUBY2, CrimsonBModels.RUBY3, CrimsonBModels.RUBY4, CrimsonBModels.RUBY5, CrimsonBModels.RUBY6, CrimsonBModels.RUBY7, CrimsonBModels.RUBY8, CrimsonBModels.RUBY9, CrimsonBModels.RUBY10, CrimsonBModels.RUBY11};
    private static final Props.Model[] SLICE = {CrimsonBModels.SLICE0, CrimsonBModels.SLICE1, CrimsonBModels.SLICE2, CrimsonBModels.SLICE3, CrimsonBModels.SLICE4, CrimsonBModels.SLICE5, CrimsonBModels.SLICE6, CrimsonBModels.SLICE7, CrimsonBModels.SLICE8, CrimsonBModels.SLICE9, CrimsonBModels.SLICE10, CrimsonBModels.SLICE11};
    /** Where each piece sat in the stone and which way it falls (printed by crimsonb_kit.py). */
    private static final float[] CUT = {1.02f, 0.61f, 1.21f, 0.67f, 0.63f, 0.39f, -1.03f, -0.79f, -0.84f, -0.65f, -0.66f, -0.38f, 0.61f, 0.62f, -1.69f, 0.00f, 0.63f, -0.78f, 0.69f, -0.92f, 1.02f, 0.00f, -0.66f, 0.75f, -1.21f, 0.67f, 1.15f, -0.67f, 0.63f, 0.39f, 1.45f, -0.55f, -0.46f, 0.65f, -0.66f, -0.38f, 1.57f, 0.79f, -0.90f, 0.67f, 0.63f, -0.39f, -1.07f, -0.52f, 0.65f, -0.65f, -0.66f, 0.38f, -0.02f, 0.79f, 1.80f, 0.00f, 0.63f, 0.78f, 0.06f, -0.51f, -1.43f, 0.00f, -0.66f, -0.75f, -1.26f, 0.71f, -0.76f, -0.67f, 0.63f, -0.39f, 1.25f, -0.47f, 0.72f, 0.65f, -0.66f, 0.38f};

    /** The sword goes home into its sheath; click; nothing. Then a rough ruby stands round the foe, half as high again, and twelve thin flashes cut twelve facets on it; the slices slide off, thick and dark, and lie there. For a moment a perfectly cut stone stands in the light; then it bursts. */
    private static void thousandCut(MagicMesh m, float t) {
        if (t <= 0 || t >= 46) return;
        // the sheath at his hip
        float there = smooth((t - 0.5f) / 3) * (1 - smooth((t - 38) / 6)); if (there > 0) { along(-0.34f, 0.34f, 0.88f, 0, 0.9f, -0.35f, 0); Props.thing(m, KIT_CRIMSONB, CrimsonBModels.SHEATH, 0.08f + 0.034f, 1.05f - 0.034f, 0.25f - 0.088f, ux, uy, uz, sx, sy, sz, 1.02f, -1.4f * there, 99, 1, 0, 0, 0); }
        float click = span(t, 10, 10.6f, 11, 15); if (click > 0) { m.sprite(SOFT, false, 0.12f, 1.02f, 0.2f, 0.45f, 0, alpha(0xFFFFC060, 0.7f * click)); m.sprite(SPARK, true, 0.12f, 1.02f, 0.22f, 1.0f * click, 0.4f, alpha(WHITE, click)); }
        boolean foe = m.places > 0; float x = foe ? m.place[0] : 0, z = foe ? m.place[2] : 4.4f, S = 0.92f, y = 1.70f, grow = back((t - 10.8f) / 1.8f), n = (t - 12.2f) / 0.82f, burst = (t - 24.2f) / 9, yaw = 0.35f + 0.10f * smooth((t - 22) / 3); int cut = Math.max(0, Math.min(12, (int) Math.floor(n + 1)));
        if (n < 0) cut = 0;
        turn(yaw, 0, 0); float ox = sx, oz = sz, px = fx, pz = fz;
        if (t > 10.8f && burst <= 0) {
            float hum = t > 22.8f ? 0.02f * sin(t * 9) : 0, press = n > 0 && cut <= 12 && n < 12.5f ? 0.04f * (1 - frac(n)) : 0;
            float heart = cut == 12 ? smooth((t - 21.6f) / 1.2f) : 0; if (heart > 0) glow(m, x, y, z, 2.0f, 0.55f * heart);
            turn(yaw, 0, hum + press * (cut % 2 == 0 ? 1 : -1)); gem(m, STONE[cut], x, y - 1.70f * (1 - grow), z, S * (0.25f + 0.75f * grow), 0.35f + 0.035f * cut + 0.4f * heart, 1);
            if (grow < 1.2f && t < 14) banks(m, 31, t, x, z, 1.5f, 0.6f, 7, span(t, 10.9f, 11.6f, 12, 14) * 0.9f, EARTH, SOIL);
            if (heart > 0) { m.facing(x, y, z, see); m.sprite(SPARK, true, x + 0.75f * see[3] + 0.3f, y + 1.0f, z + 0.75f * see[5], 0.8f * heart, 0.2f + t * 0.05f, alpha(0xFFFFE0D8, heart)); m.sprite(SPARK, true, x - 1.5f * see[3], y + 0.15f, z - 1.5f * see[5], 0.5f * heart, 0.9f, alpha(0xFFFFE0D8, heart)); }
        }
        // the flashes and what they cut off
        for (int i = 0; i < 12; i++) {
            float e = t - 12.2f - 0.82f * i; if (e <= 0) break;
            int o = i * 6; float nx = CUT[o + 3], ny = CUT[o + 4], nz = CUT[o + 5], wx = ox * nx + px * nz, wz = oz * nx + pz * nz, mx = x + (ox * CUT[o] + px * CUT[o + 2]) * S, my = y + CUT[o + 1] * S, mz = z + (oz * CUT[o] + pz * CUT[o + 2]) * S;
            float f = e / 4.6f; if (f < 1) {                                       // the flash: long, thin and straight, it lies in the cut and stands out of the stone on both sides
                float h = (float) Math.sqrt(wx * wx + wz * wz), tx = wz / h, tz = -wx / h, vx = -ny * tz, vy = tz * wx - tx * wz, vz = ny * tx, tilt = (i % 3 - 1) * 0.75f + 0.25f, c = cos(tilt), q = sin(tilt), dx = tx * c + vx * q, dy = vy * q, dz = tz * c + vz * q, cx = mix(mx, x, 0.25f) + wx * 0.12f, cy = mix(my, y, 0.25f) + ny * 0.12f, cz = mix(mz, z, 0.25f) + wz * 0.12f;
                m.facing(cx, cy, cz, see); float near = 0.9f, bx = m.eye(0) - cx, by = m.eye(1) - cy, bz = m.eye(2) - cz, bl = near / Math.max(1, (float) Math.sqrt(bx * bx + by * by + bz * bz)); cx += bx * bl; cy += by * bl; cz += bz * bl;       // a little nearer to you than the stone
                float a = -3.7f + 7.4f * clamp((f - 0.45f) * 1.6f), b = -3.7f + 7.4f * clamp(f * 6), on = 1 - f * f, mid = (a + b) / 2, w = 0.5f + 0.5f * on;
                for (int k = 0; k < 2; k++) { for (int j = 0; j < 4; j++) { float g = j == 0 ? a : j == 3 ? b : mix(a, b, j == 1 ? 0.3f : 0.7f); m.point(cx + dx * g, cy + dy * g, cz + dz * g, (j % 3 == 0 ? 0.01f : k == 0 ? 0.30f : 0.10f) * w, alpha(k == 0 ? 0xFFE00A20 : 0xFFFFF4EC, k == 0 ? on * 0.85f : on)); } m.ribbon(SOFT, false, 0, 0.5f); }
                float hot = clamp(1 - f * 2.4f); m.sprite(SPARK, true, cx, cy, cz, 0.8f * hot, i, alpha(0xFFFFD8C8, hot));
            }
            float off = clamp(e / 6), lie = clamp((e - 5.5f) / 3), s = S * (1 - 0.55f * off), g = Math.min(1, e / 6.5f), dist = 0.12f + 2.6f * ease(g), hy = Math.max(0.22f, my + ny * 0.35f * g + 1.0f * g - (my + 1.0f + 0.35f * ny) * g * g * g); if (lie >= 1) continue;
            turn(yaw + 0.6f * g * (i % 2 == 0 ? 1 : -1), 1.4f * g * (i % 3 - 1), 1.1f * g * (i % 2 == 0 ? 1 : -1)); gem(m, SLICE[i], mx + wx * dist, hy, mz + wz * dist, s, 0, 1 - lie);
        }
        // it bursts
        if (burst > 0 && burst < 1) {
            float e = ease(burst), on = 1 - burst; glow(m, x, y, z, 2.0f + 2.6f * e, on * on); m.sprite(SPARK, true, x, y, z, 2.6f * on * on, 0.3f, alpha(0xFFFFE0D8, on));
            for (int i = 0, k = m.some(14, 9); i < k; i++) { float a = i * 2.4f, h = 1 - 2 * (i + 0.5f) / k, r = (float) Math.sqrt(1 - h * h), d = 0.9f + 3.7f * e * (0.6f + 0.5f * rnd(i, 61)); along(sin(a) * r, h + 0.15f, cos(a) * r, 0, 0.3f, 1, i + 3 * burst); gem(m, SLICE[i % 12], x + sin(a) * r * d, Math.max(0.15f, y + h * d * 0.9f - 2.6f * burst * burst), z + cos(a) * r * d, 0.52f * clamp(on * 2.2f) * (0.6f + 0.5f * rnd(i, 62)), 0, 1); }
            wall(m, t, x, z, 0.8f + 3.2f * e, 1.5f * (1 - 0.7f * burst), on, BLOOD, 0xFFC02834, 22); banks(m, 33, t, x, z, 0.9f + 2.2f * e, 0.95f, 9, on * 0.85f, EARTH, SOIL);
        }
    }

    // ------------------------------------------------------------------ Blood Banner
    private static final float[] DRUMS = {19.6f, 21.6f, 27.6f, 29.6f, 35.6f, 37.6f, 43.6f, 45.6f, 51.6f, 53.6f};
    /** The frame stands behind him, turned a little to his left, so that its cloth is seen from the side too: a place in it, in the world. */
    private static final float BACK = -2.3f, FACE = 0.48f, FC = 0.887f, FS = 0.462f;
    private static float hx(float x, float z) { return x * FC + z * FS; }
    private static float hz(float x, float z) { return BACK - x * FS + z * FC; }
    /** His fist strikes his breastplate twice. A black frame with gold spears and two war drums rises behind him; its crimson cloth falls with a slap: a crown embroidered in gold, fringe, a wave that never stops. The drums beat by themselves, a quick double beat, and each beat runs as a red pulse into the arms of him and his friends. */
    private static void bloodBanner(MagicMesh m, float t) {
        if (t <= 0 || t >= 66) return;
        float bz = BACK, y = -8.2f * (1 - back((t - 4) / 10)) - 8.4f * pull((t - 57) / 8.5f), sway = 0.012f * sin(t * 0.21f), fist = Math.max(span(t, 3.8f, 4.2f, 4.4f, 6.5f), span(t, 7.4f, 7.8f, 8, 10.5f));
        if (fist > 0) { glow(m, 0, 1.12f, 0.36f, 0.62f, fist); m.sprite(SPARK, true, 0, 1.12f, 0.42f, 0.8f * fist, t, alpha(WARM, fist)); }
        float last = -9; for (float d : DRUMS) if (t >= d) last = d; float hit = (float) Math.exp(-(t - last) * 0.9f);
        if (y > -8.1f) {
            turn(FACE, sway, 0); put(m, CrimsonBModels.FRAME, 0, y, bz, 1);
            for (int s = -1; s < 2; s += 2) {
                float dx = hx(3.05f * s, 0.05f), dy = 3.45f + y, dz = hz(3.05f * s, 0.05f), sw = 0.07f * sin(t * 0.31f + s) + 0.10f * hit * s; turn(FACE - 0.42f * s, 0, sw); put(m, CrimsonBModels.DRUM, dx, dy, dz, 0.98f + 0.05f * hit); float nx = fx, nz = fz;
                for (int k = 0; k < 2; k++) { float next = 9; for (int i = k; i < 10; i += 2) if (DRUMS[i] > t - 2) { next = DRUMS[i] - t; break; } float up = next > 0 ? smooth(Math.min(1, next / 2.4f)) : smooth(-next / 2), a = -0.15f + 1.15f * up, vis = span(t, 14, 17, 55, 58), o = k == 0 ? -0.62f : 0.62f, in = 0.55f + 0.2f * (1 - up); along(-o * 0.55f * nz - nx * in, -cos(a) * 0.75f + sin(a) * 0.9f, o * 0.55f * nx - nz * in, 0, 0, 1, 0); put(m, CrimsonBModels.STICK, dx + o * nz + nx * 1.5f, dy + 0.95f + 0.45f * up, dz - o * nx + nz * 1.5f, 0.98f * vis); }
                if (last > 0 && y > -1) {                                          // the beat: a ring of ruby that leaves the skin
                    float e = (t - last) / 4.2f; if (e < 1) { int n = 14; float r = 0.8f + 0.9f * ease(e), cx = dx + nx * (0.7f + 1.3f * e), cz = dz + nz * (0.7f + 1.3f * e); for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = r + (j - 1) * 0.42f * (1 - e * 0.5f); m.node(cx + cos(a) * q * nz, dy + sin(a) * q, cz - cos(a) * q * nx, 0.5f, 0.5f, alpha(j == 1 ? 0xFFE8303C : BLOOD, (1 - e * e) * (j == 1 ? 0.95f : 0.45f))); } m.net(SOFT, false, n + 1); }
                }
            }
        }
        // the cloth
        float len = 3.95f * (0.05f + 0.95f * pull((t - 13.5f) / 4.5f)), slap = t > 18 ? (float) Math.exp(-(t - 18) * 0.22f) : 0, bar = 6.45f + y, over = clamp((t - 57) / 8); int nx = 8, ny = 9;
        if (t > 10 && bar > 0.1f) {
            for (int j = 0; j <= ny; j++) for (int i = 0; i <= nx; i++) {
                float u = i / (float) nx, v = j / (float) ny, w = 1.66f * (1 - 0.05f * v), a = v * v * (0.20f + 0.55f * slap) + 0.05f * v, ph = t * 0.24f - v * 4.2f + u * 2.4f, zz = 0.24f + a * sin(ph) + 0.10f * v * sin(u * 9 + t * 0.1f) + 0.5f * slap * v * v * cos((t - 18) * 0.9f), lift = 0.10f * v * slap * sin((t - 18) * 1.1f), dip = 0.10f * v * cos(ph), light = 0.5f + 0.5f * cos(ph + 0.6f);
                m.node(hx((1 - 2 * u) * w, zz), Math.max(0.03f + 0.02f * u, bar - len * v + lift + dip), hz((1 - 2 * u) * w, zz), (0.6f + 70.8f * u) / 256f, (0.6f + 94.8f * v) / 256f, blend(0xFFB89098, 0xFFFFFFFF, light));
            }
            m.net(KIT_CRIMSONB, false, nx + 1);
            float fy = bar - len; if (fy > 0.3f) { for (int j = 0; j < 2; j++) for (int i = 0; i <= nx; i++) { float u = i / (float) nx, a = 0.25f + 0.55f * slap, ph = t * 0.24f - 4.2f + u * 2.4f, zz = 0.24f + a * sin(ph) + 0.10f * sin(u * 9 + t * 0.1f) + 0.5f * slap * cos((t - 18) * 0.9f); float q = zz + 0.12f * j * sin(ph - 0.6f); m.node(hx((1 - 2 * u) * 1.58f, q), fy + 0.10f * slap * sin((t - 18) * 1.1f) + 0.10f * cos(ph) - 0.55f * j + 0.03f, hz((1 - 2 * u) * 1.58f, q), (48.6f + 62.8f * u) / 256f, (144.5f + 15f * j) / 256f, WHITE); } m.net(KIT_CRIMSONB, false, nx + 1); }
        }
        float drop = (t - 17.8f) / 8; if (drop > 0 && drop < 1) { banks(m, 41, t, 0, bz, 1.6f + 2.6f * ease(drop), 1.0f, 11, (1 - drop) * clamp(drop * 9) * 0.9f, EARTH, SOIL); }
        float rise = span(t, 4, 6, 12, 17); if (rise > 0) for (int s = -1; s < 2; s += 2) for (int i = 0; i < 3; i++) mist(m, i, hx(2.15f * s + 0.5f * (i - 1), 0.4f * (i - 1)), 0.4f, hz(2.15f * s + 0.5f * (i - 1), 0.4f * (i - 1)), 0.9f, 0.6f, 0, EARTH, SOIL, rise * 0.9f);
        // the pulses into the arms
        int friends = m.places > 0 ? Math.min(m.places, 6) : 0;
        for (int b = 0; b < 10; b += 2) {
            float e = (t - DRUMS[b]) / 8.5f; if (e <= 0 || e >= 1) continue;
            for (int k = -1; k < friends; k++) for (int s = -1; s < 2; s += 2) {
                if (k >= 0 && s != (m.place[k * 3] < 0 ? -1 : 1) && friends > 2) continue;
                float gx = k < 0 ? 0.42f * s : m.place[k * 3] + 0.3f * s, gy = (k < 0 ? 1.1f : m.place[k * 3 + 1] + 1.15f), gz = k < 0 ? 0 : m.place[k * 3 + 2], u = clamp(ease(e * 1.35f) * 1.35f), v = clamp((u - 0.55f) / 0.45f);
                if (v < 0.98f) { arch(hx(3.05f * s, 0.85f), 3.45f, hz(3.05f * s, 0.85f), gx, gy, gz, k < 0 ? 0.7f : 1.5f, v, Math.min(1, u), 7); stream(m, 7, 0.05f, 0.26f, 0.12f, 0xFFC01024, 0xFFFF7058, u, 1); }
                float in = span(e, 0.5f, 0.62f, 0.66f, 1); if (in > 0) for (int h = -1; h < 2; h += 2) { float hx = (k < 0 ? 0 : m.place[k * 3]) + 0.42f * h; m.sprite(SOFT, false, hx, gy - 0.1f, gz, 0.60f, 0, alpha(0xFFE01C30, 0.9f * in)); m.sprite(SPARK, true, hx, gy - 0.1f, gz, 0.30f * in, t * 0.2f, alpha(0xFFFFC0A0, in)); }
            }
        }
    }

    // ------------------------------------------------------------------ Red Moon Slash
    /** The sword lies level before him and a red moon stands in its steel. It slides out, thin as a coin, gets its body, hangs before him as big as a house door; he cuts straight down through it: the front half flies down the lane, a bowl with a razor rim, and ploughs it; the rear half, its cut glowing, goes down behind him like a moon that sets. */
    private static void redMoonSlash(MagicMesh m, float t) {
        if (t <= 0 || t >= 58) return;
        float up = smooth((t - 4) / 11), x = mix(0.18f, 0, up), y = mix(1.30f, 3.35f, up) + 0.06f * sin(t * 0.4f), z = mix(0.60f, 3.5f, up), R = 0.12f + 2.45f * smooth((t - 3) / 13.5f), body = smooth((t - 8) / 3.5f);
        if (t < 19.4f) {
            float on = clamp((t - 1) / 3), yaw = -0.5f + 0.06f * t; glow(m, x, y, z, R * 1.25f, 0.5f * on);
            if (body < 1) {                                                         // the coin with its gold rim
                int n = 16; float r = R * on; for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = r * (j == 0 ? 0.001f : j == 1 ? 0.88f : j == 2 ? 0.9f : 1.04f); m.node(x + sin(a) * q, y + cos(a) * q, z, (j < 2 ? 120 + 22 * sin(a) * j : 56 + 6 * sin(a)) / 256f, (j < 2 ? 24 - 22 * cos(a) * j : 104 + 4 * j) / 256f, WHITE); } m.net(KIT_CRIMSONB, false, n + 1);
            }
            if (body > 0) { turn(yaw, 0.15f, 0.1f); put(m, CrimsonBModels.MOON, x, y, z, R * (0.5f + 0.5f * body)); rim(m, x, y, z, R * 1.0f, 0.10f * R, body); }
            if (t < 11) { float s = span(t, 1, 3, 6, 11); m.point(-0.2f, 1.28f, 0.55f, 0.02f, alpha(0xFFE01C30, s)); m.point(0.3f, 1.30f, 0.60f, 0.10f, alpha(0xFFFF5048, s)); m.point(0.95f, 1.33f, 0.68f, 0.02f, alpha(0xFFE01C30, s)); m.ribbon(SOFT, false, 0, 0.5f); }
        }
        // the cut
        float cutAt = (t - 19.0f) / 5; if (cutAt > 0 && cutAt < 1) { float on = 1 - cutAt * cutAt; cut(m, 0, 3.0f, 3.0f, 0, 1, 0.12f, 0, -0.1f, 1, 5.2f, 1.7f * on, 1 - clamp(cutAt * 6), 1, on); glow(m, 0, 3.2f, 3.6f, 2.6f * on + 1, 0.35f * on); }
        // the front half
        float fly = clamp((t - 19.4f) / 13), gone = smooth((t - 34) / 7);
        if (t >= 19.4f && gone < 1) {
            float f = 0.25f * fly + 0.75f * fly * fly * (1.6f - 0.6f * fly), cz = 3.5f + 14.3f * f, cy = mix(3.35f, 3.30f, smooth(fly * 2)), s = 2.62f + 0.95f * smooth(fly * 2), roll = 0.42f * smooth(fly * 3), bz = cz;
            turn(0, 0.03f * sin(t), roll); on(0, cy, cz, 0, 0, -0.70f * s); glow(m, ax, ay, az, 1.5f * s * (0.6f + 0.4f * fly), 0.5f * (1 - gone) * clamp(fly * 5));
            put(m, CrimsonBModels.CRESCENT, 0, cy, cz, s, 0, 0, gone);
            int n = 10; float len = 0.75f * smooth(fly * 2.5f), soft = (1 - gone) * clamp(fly * 4);                  // red light that trails off its back
            for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float a = (i * 2f / n - 1) * 1.75f, k = (float) Math.sqrt(Math.max(0, 1 - (i * 2f / n - 1) * (i * 2f / n - 1))), q = 1.03f * s; on(0, cy, cz, 0, sin(a) * q * (1 - 0.06f * j), -cos(a) * q - len * j * k * s * 0.5f); m.node(ax, Math.max(0.05f, ay), az, 0.5f, 0.5f, alpha(j == 0 ? 0xFFFF4030 : 0xFFB01020, soft * (j == 0 ? 0.80f : j == 1 ? 0.30f : 0))); }
            m.net(SOFT, false, n + 1);
            if (fly < 1) for (int i = 0; i < 6; i++) { float s0 = i % 2 == 0 ? 1 : -1, back = 0.5f * i; if (bz - back > 2.4f) mist(m, i, s0 * (0.7f + 0.35f * i), 0.5f + 0.1f * i, bz + 1.6f - back, 1.1f, 0.8f, 0.2f * s0, EARTH, SOIL, clamp(fly * 6) * (1 - fly * fly) * 0.9f); }
        }
        // the furrow: slabs of meadow stand up on both sides as it passes
        for (int i = 0; i < 14; i++) {
            float s = i % 2 == 0 ? 1 : -1, d = 3.8f + 1.95f * (i / 2) + 0.8f * rnd(i, 71), at = 20.6f + 12.5f * smooth((d - 2.5f) / 17) + 0.4f, u = back((t - at) / 3), sink = smooth((t - 45 - 0.35f * i) / 8); if (t < at || sink >= 1) continue;
            lean(rnd(i, 72) * 6, s, 0, (0.55f + 0.45f * rnd(i, 73)) * u); put(m, i % 3 == 0 ? CrimsonBModels.SLAB0 : i % 3 == 1 ? CrimsonBModels.SLAB1 : CrimsonBModels.SLAB2, s * (1.55f + 0.5f * rnd(i, 74)), 0.62f * u - 1.6f * sink, d, 0.72f + 0.5f * rnd(i, 75));
        }
        float trench = clamp((t - 21) / 12), heal = smooth((t - 44) / 9); if (trench > 0 && heal < 1) { int n = 9; for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float u = trench * i / n; m.node((j - 1) * 1.45f * (i == 0 || i == n ? 0.2f : 1 + 0.12f * sin(i * 2.7f)), j == 1 ? 0.05f : 0.04f, 3.2f + 15f * u, 0.5f, 0.5f, alpha(j == 1 ? blend(0xFF4A0A10, 0xFFE83028, clamp(1 - (t - 21 - 12 * u) / 14)) : 0xFF2A140E, (1 - heal) * (j == 1 ? 0.95f : 0.6f))); } m.net(SOFT, false, n + 1); }
        // the rear half sets behind him
        float set = clamp((t - 19.4f) / 30); if (t >= 19.4f && set < 1) { float g = ease(set * 1.25f), rz = mix(3.4f, -4.6f, g), ry = 3.35f + 2.6f * sin(Math.min(1, g * 1.05f) * PI) * (1 - 0.35f * g) - 6.2f * smooth((t - 32) / 16); turn(0, 0.25f - 0.5f * g, 0.12f * sin(t * 0.1f)); put(m, CrimsonBModels.MOON_REAR, 0, ry, rz, 2.57f * (1 - 0.42f * set)); on(0, ry, rz, 0, 0, 0.1f); if (ry > -1) glow(m, ax, ay, az, 1.7f, 0.45f * (1 - g)); }
        float dusk = span(t, 38, 42, 45, 50); if (dusk > 0) banks(m, 45, t, 0, -4.5f, 2.2f, 1.0f, 8, dusk * 0.85f, EARTH, SOIL);
    }
    /** The gold rim of the moon: a thin band that always stands round its outline. */
    private static void rim(MagicMesh m, float x, float y, float z, float r, float w, float on) {
        m.facing(x, y, z, see); int n = 20; float d = Math.max(r * 1.1f, see[9]), rr = r * d / (float) Math.sqrt(Math.max(0.01f, d * d - r * r));
        for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = rr + (j - 1) * w, p = cos(a) * q, v = sin(a) * q; m.node(x + see[3] * p + see[6] * v, y + see[7] * v, z + see[5] * p + see[8] * v, 0.5f, 0.5f, alpha(j == 0 ? 0xFFB06A18 : j == 1 ? 0xFFFFD060 : 0xFFE84020, on * (j == 2 ? 0.05f : 0.95f))); }
        m.net(SOFT, false, n + 1);
    }

    // ------------------------------------------------------------------ Subjugation Order
    private static final float[] CURL = {1.55f, 1.62f, 1.50f, 0.03f};
    /** One great gauntlet: the frame is set by {@link #along} (y = where the fingers point, z = the palm); {@code open} 0 = one finger points, 1 = the hand is flat, {@code grip} bends all fingers a little more. */
    private static void gauntlet(MagicMesh m, float x, float y, float z, float S, float open, float grip, float gone) {
        float ax0 = sx, ay0 = sy, az0 = sz, bx = ux, by = uy, bz = uz, cx = fx, cy = fy, cz = fz; put(m, CrimsonBModels.HAND, x, y, z, S, 0, 0, gone);
        for (int i = 0; i < 4; i++) {
            float w = (i - 1.5f), bend = mix(CURL[i], 0.05f - 0.42f * open + 0.03f * i, open) + grip, sp = w * 0.10f * open, L = i == 2 ? 1.08f : i == 0 ? 0.86f : 1, k = 0.41f * w, px = x + (ax0 * k + bx * 1.50f) * S, py = y + (ay0 * k + by * 1.50f) * S, pz = z + (az0 * k + bz * 1.50f) * S;
            for (int j = 0; j < 3; j++) {
                float a = bend * (j == 0 ? 1 : j == 1 ? (open > 0.5f ? 0.2f : 1.05f) : 0.5f) + (j == 0 ? 0 : 0); if (j > 0) a += angle; angle = a; float c = cos(a), s = sin(a), dx = bx * c + cx * s + ax0 * sp, dy = by * c + cy * s + ay0 * sp, dz = bz * c + cz * s + az0 * sp; along(dx, dy, dz, cx * c - bx * s, cy * c - by * s, cz * c - bz * s, 0);
                float q = S * L; put(m, j == 0 ? CrimsonBModels.BONE0 : j == 1 ? CrimsonBModels.BONE1 : CrimsonBModels.BONE2, px, py, pz, q, 0, 0, gone); if (i == 1 && j == 0) put(m, CrimsonBModels.RING, px, py, pz, q, 0, 0, gone);
                float l = (j == 0 ? 0.70f : 0.50f) * q; px += ux * l; py += uy * l; pz += uz * l;
            }
        }
        float t0 = mix(0.95f, 0.15f, open) + grip; float px = x + (ax0 * 0.80f + bx * 0.72f + cx * 0.05f) * S, py = y + (ay0 * 0.80f + by * 0.72f + cy * 0.05f) * S, pz = z + (az0 * 0.80f + bz * 0.72f + cz * 0.05f) * S;
        for (int j = 0; j < 2; j++) { float a = mix(0.85f, 0.15f, 1 - open) - 0.25f * j, c = cos(a), s = sin(a), f = t0 * (0.7f + 0.5f * j), dx = ax0 * s + bx * c, dy = ay0 * s + by * c, dz = az0 * s + bz * c, e = cos(f), g = sin(f); along(dx * e + cx * g, dy * e + cy * g, dz * e + cz * g, cx * e - dx * g + ax0, cy * e - dy * g + ay0, cz * e - dz * g + az0, 0); put(m, j == 0 ? CrimsonBModels.BONE1 : CrimsonBModels.BONE2, px, py, pz, S * 1.18f, 0, 0, gone); px += ux * 0.60f * S; py += uy * 0.60f * S; pz += uz * 0.60f * S; }
    }
    private static float angle;

    /** How high the pane of air lies at x z: it is pressed in under the palm. */
    private static float dent(float x, float z, float lift, float press, float hz) { return Math.max(0.12f, lift - 0.5f * press * (float) Math.exp(-(x * x + (z - hz) * (z - hz)) / 9)); }

    /** He lifts one finger. Out of a dark cloud comes a gauntlet as big as a gate, black steel, ermine at its cuff, a signet on it; it points down, opens, turns its palm to the ground and presses, without haste: the air under it is a heavy pane of dark red, it sinks to the knees of everyone, the grass lies down under it. When it lets go, his seal is burnt into the meadow. */
    private static void subjugationOrder(MagicMesh m, float t) {
        if (t <= 0 || t >= 58) return;
        float come = smooth((t - 1) / 7), open = smooth((t - 8.5f) / 4.5f), press = pull((t - 11.5f) / 6.5f), leave = pull((t - 42) / 12), bounce = t > 18 ? 0.28f * (float) Math.exp(-(t - 18) * 0.35f) * sin((t - 18) * 1.1f) : 0, heavy = span(t, 18, 20, 36, 42), S = 1.55f, hz = 4.9f;
        float air = mix(5.4f, 0.72f, press) + 0.7f * bounce + 0.05f * sin(t * 0.5f) * heavy, q = 1.02f * open, hy = 13.6f - 5.4f * come + (t > 6 && t < 10 ? -0.35f * sin((t - 6) / 4 * PI) : 0), wristY = mix(hy, mix(8.7f, 3.45f, press), open) + bounce + 10 * leave, wristZ = mix(hz, hz - 2.1f, open), yaw = 0.95f * (1 - open);
        // the pane of air
        float pane = smooth((t - 11.2f) / 2) * (1 - smooth((t - 40) / 6)), lift = air + 1.2f * smooth((t - 40) / 6);
        if (pane > 0) {
            int n = 20; float R = 12f * smooth((t - 9.5f) / 5.5f);
            for (int j = 0; j < 5; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, r = R * (j == 0 ? 0.001f : j == 1 ? 0.3f : j == 2 ? 0.6f : j == 3 ? 0.84f : 1f), x = sin(a) * r, z = cos(a) * r; m.node(x, dent(x, z, lift, press, hz), z, 0.5f, 0.5f, alpha(j < 2 ? 0xFF780A1A : 0xFF5A0614, pane * (j == 4 ? 0 : j == 3 ? 0.46f : 0.62f))); }
            m.net(SOFT, false, n + 1);
            for (int k = 0; k < 3; k++) {                                            // slow ripples that run out from under the palm
                float e = frac((t - 12) * 0.028f + k / 3f), q0 = 1.6f + 13.5f * e, w = 0.55f + 0.5f * e, on2 = pane * clamp(e * 6) * (1 - e) * press;
                if (on2 > 0.02f) { for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, r = q0 + (j - 1) * w, x = sin(a) * r, z = hz + cos(a) * r, edge = clamp((R - (float) Math.sqrt(x * x + z * z)) / 2.5f); m.node(x, dent(x, z, lift, press, hz) + (j == 1 ? 0.16f * (1 - e) + 0.03f : 0.02f), z, 0.5f, 0.5f, alpha(j == 1 ? 0xFFE8384A : j == 0 ? 0xFF3A0410 : 0xFF8A0C1E, on2 * edge * (j == 1 ? 0.95f : j == 0 ? 0.5f : 0))); } m.net(SOFT, false, n + 1); }
            }
        }
        // the grass that lies down under it
        float stand = span(t, 5, 9, 46, 55); if (stand > 0) for (int i = 0, n = m.some(30, 16); i < n; i++) {
            float a = i * 2.4f, r = 2.2f + 9.2f * (float) Math.sqrt((i + 0.5f) / n), x = sin(a) * r, z = cos(a) * r, h = 0.85f * stand * (0.8f + 0.5f * rnd(i, 81)), down = clamp((h + 1.4f - air) / (h + 0.5f)) * (1 - smooth((t - 41) / 5)) * pane, c = cos(1.52f * down), s = sin(1.52f * down), y0 = 0.02f, from = Math.max(0.5f, (float) Math.sqrt(x * x + (z - hz) * (z - hz))), lx = x / from * s * h, lz = (z - hz) / from * s * h, wave = 0.06f * sin(t * 0.3f + i) * (1 - down);
            for (int k = 0; k < 3; k++) { float b = a + i + k * 2.1f, e = (0.30f + 0.12f * k) * h, gx = sin(b), gz = cos(b), q0 = 0.055f, bx = x + gx * 0.10f, bz = z + gz * 0.10f; for (int j = 0; j < 3; j++) { float f = j / 2f, f2 = f * f, wx = bx + gx * e * f2 * c + lx * f + wave * f2, wz = bz + gz * e * f2 * c + lz * f, wy = y0 + h * f * (1 - 0.10f * k) * c + 0.05f * f, w2 = q0 * (1 - 0.85f * f); int g0 = j == 0 ? 0xFF2E4A1C : j == 1 ? 0xFF56862C : 0xFF9CC44C; m.node(wx - gz * w2, wy, wz + gx * w2, 0.5f, 0.5f, g0); m.node(wx + gz * w2, wy, wz - gx * w2, 0.5f, 0.5f, g0); } m.net(SOFT, false, 2); }
        }
        // the hand
        float away = smooth((t - 44) / 10);
        if (t < 54) {
            float c = cos(q), s = sin(q), e = cos(yaw), g = sin(yaw); along(s * g, -c, s * e, -c * g, -s, -c * e, 0); gauntlet(m, 0, wristY, wristZ, S, open, 0.05f * sin(t * 0.7f) * heavy + 0.25f * span(t, 40, 44, 46, 54), 0);
            float px = -s * g * 4.9f, py = c * 4.9f, pz = -s * e * 4.9f, cloud = span(t, 0.5f, 5, 46, 54); for (int i = 0; i < 7; i++) { float a = i * 0.9f, r = i == 0 ? 0 : 1.7f; mist(m, i, px + sin(a) * r * 1.2f, wristY + py + cos(a) * r * 0.7f, wristZ + pz + 0.5f * (i % 3 - 1), 2.0f, 1.45f, 0.2f * sin(i), 0xFF8A3040, 0xFF22060E, cloud * 0.95f); }
        }
        // it lands: a wave runs out under the pane
        float hit = (t - 17.6f) / 11; if (hit > 0 && hit < 1) { wall(m, t, 0, 0, mix(2.5f, 12.2f, ease(hit)), 1.7f * (1 - 0.7f * hit) * clamp(hit * 9), 1 - hit * hit, BLOOD, 0xFFC02834, 20); banks(m, 51, t, 0, hz, mix(2, 5.5f, ease(hit)), 1.1f, 10, (1 - hit) * 0.9f, EARTH, SOIL); }
        // the seal
        float mark = smooth((t - 20) / 4) * (1 - smooth((t - 51) / 6)), burn = span(t, 20, 23, 44, 54); if (mark > 0) { m.sign(SOFT, false, 0, 0.05f, hz, 0, 1, 0, 3.1f, 0, alpha(0xFF1A0408, 0.8f * mark)); int n = 20; for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, h = j == 0 ? 0.001f : j == 1 ? 2.1f : 2.45f; if (j < 2) m.node(sin(a) * h, 0.10f, hz + cos(a) * h, (24 - 22.6f * j * sin(a)) / 256f, (216 - 22.6f * j * cos(a)) / 256f, alpha(blend(0xFF8A4038, WHITE, burn), mark)); } m.net(KIT_CRIMSONB, false, n + 1); if (burn > 0) m.sprite(SOFT, false, 0, 0.6f, hz, 2.0f, 0, alpha(0xFFE02030, 0.25f * burn)); }
    }
}
