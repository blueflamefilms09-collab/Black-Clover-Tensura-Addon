package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The seven attacks of the Hearthguard Squire: everything that belongs to a hearth, built solid ({@link HearthguardModels}, from Blender) and set in flowing fire, smoke and lamp light.
 * The poses are in docs/owner/art/follower_rework/hearthguard/effects; the moments here follow them. Render thread only, nothing is allocated while drawing.
 */
final class HearthguardMoves {
    private HearthguardMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("hearthguard_open_grate", "hearthguard_brick_by_brick", "hearthguard_coal_scuttle", "hearthguard_mind_the_door", "hearthguard_chimney_smoke", "hearthguard_red_poker", "hearthguard_fireside_stand");
    private static final int CREAM = 0xFFFFF0CC, GOLD = 0xFFFFC05A, AMBER = 0xFFFF9430, ORANGE = 0xFFFF6A1C, RED = 0xFFD83A14, BRICK = 0xFFB04A30, SOOT = 0xFF4A3E3E, ASH = 0xFF8A7E7A, DUST = 0xFFB08A74;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "hearthguard_fireside_stand" -> stand(m, t);
            case "hearthguard_open_grate" -> grate(m, t);
            case "hearthguard_brick_by_brick" -> bricks(m, t);
            case "hearthguard_coal_scuttle" -> scuttle(m, t);
            case "hearthguard_mind_the_door" -> door(m, t);
            case "hearthguard_chimney_smoke" -> chimney(m, t);
            case "hearthguard_red_poker" -> poker(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small parts all of them use
    /** A solid thing upright, turned by {@code yaw}. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float yaw, float scale, float from, float shine, float hot, int light, float gone) {
        Props.thing(m, KIT_HEARTHGUARD, d, x, y, z, 0, 1, 0, cos(yaw), 0, -sin(yaw), scale, from, 99, shine, hot, light, gone);
    }

    /** A straight line of light: a white-hot core in a soft one. */
    private static void line(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int argb, float on) {
        if (on <= 0.01f) return;
        m.point(x0, y0, z0, half * 4.5f, alpha(argb, 0.26f * on)); m.point(x1, y1, z1, half * 4.5f, alpha(argb, 0.26f * on)); m.ribbon(SOFT, true, 0, 0.5f);
        m.point(x0, y0, z0, half, alpha(blend(argb, CREAM, 0.6f), 0.95f * on)); m.point(x1, y1, z1, half, alpha(blend(argb, CREAM, 0.6f), 0.95f * on)); m.ribbon(SOFT, true, 0, 0.5f);
    }

    // ------------------------------------------------------------------ the fire of Half-Cold Half-Hot, with that skill's own numbers (HchhLayer)
    private static final int HOT = 0xFFFFE7A0;

    /** One billow of it. {@code n} keeps its tilt, {@code life} 0..1 picks its picture; every second young one has a white-hot heart. */
    private static void fire(MagicMesh m, int n, float life, float x, float y, float z, float size, float on) {
        if (life < 0 || life >= 1 || on <= 0.02f) return;
        float turn = (rnd(n, 8) - 0.5f) * 1.6f; y = Math.max(y, size * 0.55f);          // the ground must not cut it off flat
        m.billow(HCHH_FIRE, false, x, y, z, size * 0.85f, turn, 8, life, alpha(0xFFFFFFFF, on * clamp(life * 14) * (life > 0.7f ? (1 - life) * 3 : 1)));
        if (life < 0.4f && n % 2 == 0) m.billow(HCHH_FIRE, true, x, y, z, size * 0.5f, turn, 8, life, alpha(HOT, on * (0.4f - life)));
    }

    /** A dense stream that swells from a tight white throat into a rolling wall. {@code reached} 0..1 is how far its front has run, {@code closed} how far its end has followed; {@code lift} is how much it rises on its way. */
    private static void blast(MagicMesh m, float t, float x, float y, float z, float dx, float dy, float dz, float length, float spread, float grown, float lift, float speed, int count, float reached, float closed, float on) {
        if (reached <= 0 || closed >= 1) return;
        float run = t * speed * count, part = frac(run);
        for (int i = count - 1; i >= 0; i--) {
            float f = (i + part) / count; if (f > reached || f < closed) continue;
            int n = Math.floorMod((int) Math.floor(run) - i, 521); float wide = 0.1f + f * spread;
            fire(m, n, f, x + dx * f * length + (rnd(n, 1) - 0.5f) * wide, Math.max(0.15f, y + dy * f * length + (rnd(n, 2) - 0.5f) * wide + f * f * lift), z + dz * f * length + (rnd(n, 3) - 0.5f) * wide, (0.2f + grown * (float) Math.sqrt(f)) * (0.7f + rnd(n, 4) * 0.6f), on);
        }
    }

    /** A living flame that stands on a point: a few small billows that rise out of each other. */
    private static void flame(MagicMesh m, float t, int k, float x, float y, float z, float high, float on) {
        if (on <= 0.02f || high <= 0.02f) return;
        for (int i = 0; i < 5; i++) { float f = frac(t * 0.075f + i * 0.2f + rnd(k, 5)); fire(m, k * 5 + i, f, x + 0.10f * high * sin(t * 0.3f + i * 2 + k) * f, y + high * (0.16f + 0.72f * f), z, high * 0.52f * (1 - 0.5f * f), on); }
    }

    /** A hedge of fire along a line, as that skill's wall of flames: billows that rise from it and grow small. */
    private static void wall(MagicMesh m, float t, int k, float x0, float y0, float z0, float x1, float y1, float z1, float high, float on) {
        if (on <= 0.02f || high <= 0.02f) return;
        float long_ = (float) Math.sqrt((x1 - x0) * (x1 - x0) + (z1 - z0) * (z1 - z0));
        for (int i = 0, n = m.some(Math.min(44, 4 + Math.round(long_ * 2.6f / high)), 4); i < n; i++) {
            float f = (i + 0.2f + 0.6f * rnd(i, k)) / n, up = frac(rnd(i, k + 3) + t * 0.07f), end = 0.5f + 0.5f * Math.min(1, 5 * Math.min(f, 1 - f));
            fire(m, i + 31 * k, up, mix(x0, x1, f), mix(y0, y1, f) + high * end * (0.12f + 0.75f * up), mix(z0, z1, f), 0.72f * high * end * (1 - 0.4f * up), on);
        }
    }

    /** One great fire on a round of ground: tall in the middle. */
    private static void pyre(MagicMesh m, float t, int k, float x, float z, float r, float high, int count, float on) {
        if (on <= 0.02f) return;
        for (int i = 0, n = m.some(count, count / 2); i < n; i++) {
            float up = frac(rnd(i, k + 3) + t * 0.07f), q = (float) Math.sqrt((i + 0.5f) / n), a = i * 2.4f + k, d = r * q * (1 - 0.5f * up);
            fire(m, i + 7 * k, up, x + cos(a) * d, 0.18f + high * (1 - 0.55f * q) * up, z + sin(a) * d, (0.30f + 0.32f * high) * (1 - 0.4f * up), on);
        }
    }

    /** Row {@code t} of a table that holds {@code w} numbers a tick, into {@link #G}. */
    private static void row(float[] k, int w, float t) {
        float f = Math.max(0, Math.min(t, k.length / w - 1.001f)); int a = (int) f * w; f = frac(f);
        for (int i = 0; i < w; i++) G[i] = mix(k[a + i], k[a + w + i], f);
    }
    private static final float[] G = new float[9];

    /** A puff of smoke or dust: soft, see-through, slowly turning. Every second one has a soft haze round it, so that many of them melt into one smoke. */
    private static void puff(MagicMesh m, int k, float t, float x, float y, float z, float half, int argb, float on) {
        m.sprite(SMOKE, false, x, y, z, half, k * 1.9f + t * (k % 2 == 0 ? 0.03f : -0.025f), alpha(argb, on));
        if (k % 2 == 0) m.sprite(SOFT, false, x, y, z, half * 1.45f, 0, alpha(argb, 0.60f * on));
    }

    /** Sparks that fly off a point and fall; {@code e} 0..1. */
    private static void sparks(MagicMesh m, int n, int salt, float x, float y, float z, float far, float up, float e) {
        if (e <= 0 || e >= 1) return;
        float left = 1 - e;
        for (int i = 0; i < n; i++) {
            float a = i * 2.4f + salt, q = 0.35f + 0.65f * rnd(i, salt), d = far * q * ease(e), h = up * (0.4f + 0.6f * rnd(i, salt + 1)), c = cos(a), s = sin(a), v = h * 4 * e * (1 - e) + 0.05f, dv = h * (1 - 2 * e) * 0.35f;
            m.streak(SPARK, true, x + c * d, y + v, z + s * d, c * 0.35f * left * q, dv, s * 0.35f * left * q, 0.10f * left + 0.02f, alpha(ORANGE, 0.7f * left), alpha(i % 3 == 0 ? CREAM : GOLD, left));
        }
    }

    /** A value that slides through moments: rows of tick, 0 = softly or 1 = like a blow, value. The same sums as at() in hg.py. */
    private static float key(float t, float[] k) {
        if (t <= k[0]) return k[2];
        for (int i = 3; i < k.length; i += 3) if (t < k[i]) { float f = (t - k[i - 3]) / (k[i] - k[i - 3]); f = k[i + 1] > 0 ? (float) Math.pow(clamp(f), 2.2) : smooth(f); return mix(k[i - 1], k[i + 2], f); }
        return k[k.length - 1];
    }

    /** The middle of the shield's hearth sill, the way out of the hearth and the way up, tick by tick in open_grate.py (9 numbers a tick). */
    private static final float[] SILL = {0.702f, 0.554f, 0.756f, 0.174f, 0f, 0.985f, 0f, 1f, 0f, 0.549f, 0.547f, 0.831f, 0.113f, 0.012f, 0.994f, 0.001f, 1f, -0.012f, 0.293f, 0.537f, 0.881f, 0.018f, 0.031f, 0.999f, 0.005f, 1f, -0.031f, 0.249f, 0.525f, 0.892f, 0f, 0.05f, 0.999f, 0.009f, 0.999f, -0.05f, 0.276f, 0.485f, 0.937f, 0.001f, 0.121f, 0.993f, 0.021f, 0.992f, -0.121f, 0.272f, 0.491f, 0.93f, 0.001f, 0.111f, 0.994f, 0.019f, 0.994f, -0.111f, 0.242f, 0.535f, 0.881f, 0f, 0.034f, 0.999f, 0.006f, 0.999f, -0.034f, 0.266f, 0.495f, 0.939f, 0.001f, 0.123f, 0.992f, 0.022f, 0.992f, -0.123f, 0.295f, 0.454f, 1.002f, 0.005f, 0.234f, 0.972f, 0.041f, 0.971f, -0.234f, 0.26f, 0.52f, 1.007f, 0.004f, 0.219f, 0.976f, 0.039f, 0.975f, -0.219f, 0.175f, 0.686f, 0.978f, 0.003f, 0.176f, 0.984f, 0.031f, 0.984f, -0.176f, 0.184f, 0.653f, 1.007f, 0.004f, 0.213f, 0.977f, 0.038f, 0.976f, -0.213f, 0.191f, 0.631f, 1.026f, 0.005f, 0.238f, 0.971f, 0.042f, 0.97f, -0.238f, 0.191f, 0.632f, 1.025f, 0.005f, 0.237f, 0.972f, 0.042f, 0.971f, -0.237f, 0.191f, 0.634f, 1.022f, 0.005f, 0.233f, 0.972f, 0.041f, 0.972f, -0.233f, 0.192f, 0.636f, 1.019f, 0.005f, 0.228f, 0.974f, 0.04f, 0.973f, -0.228f, 0.193f, 0.639f, 1.014f, 0.004f, 0.222f, 0.975f, 0.039f, 0.974f, -0.222f, 0.193f, 0.642f, 1.01f, 0.004f, 0.215f, 0.977f, 0.038f, 0.976f, -0.215f, 0.194f, 0.645f, 1.006f, 0.004f, 0.21f, 0.978f, 0.037f, 0.977f, -0.21f, 0.194f, 0.647f, 1.004f, 0.004f, 0.206f, 0.979f, 0.036f, 0.978f, -0.206f, 0.195f, 0.648f, 1.003f, 0.004f, 0.205f, 0.979f, 0.036f, 0.978f, -0.205f, 0.202f, 0.641f, 0.997f, 0.003f, 0.195f, 0.981f, 0.034f, 0.98f, -0.195f, 0.219f, 0.625f, 0.981f, 0.003f, 0.17f, 0.985f, 0.03f, 0.985f, -0.17f, 0.242f, 0.605f, 0.959f, 0.002f, 0.137f, 0.991f, 0.024f, 0.99f, -0.137f, 0.265f, 0.586f, 0.936f, 0.001f, 0.104f, 0.995f, 0.018f, 0.994f, -0.104f, 0.283f, 0.571f, 0.918f, 0.001f, 0.079f, 0.997f, 0.014f, 0.997f, -0.079f, 0.29f, 0.566f, 0.911f, 0f, 0.069f, 0.998f, 0.012f, 0.998f, -0.069f, 0.305f, 0.565f, 0.909f, 0.006f, 0.066f, 0.998f, 0.011f, 0.998f, -0.066f, 0.345f, 0.564f, 0.904f, 0.022f, 0.06f, 0.998f, 0.009f, 0.998f, -0.06f, 0.403f, 0.562f, 0.892f, 0.045f, 0.051f, 0.998f, 0.007f, 0.999f, -0.051f, 0.471f, 0.561f, 0.873f, 0.073f, 0.04f, 0.997f, 0.004f, 0.999f, -0.04f, 0.54f, 0.559f, 0.847f, 0.102f, 0.029f, 0.994f, 0.002f, 1f, -0.029f, 0.603f, 0.557f, 0.817f, 0.129f, 0.018f, 0.991f, 0.001f, 1f, -0.018f, 0.655f, 0.556f, 0.787f, 0.152f, 0.009f, 0.988f, 0f, 1f, -0.009f, 0.689f, 0.555f, 0.765f, 0.168f, 0.002f, 0.986f, 0f, 1f, -0.002f, 0.702f, 0.554f, 0.756f, 0.174f, 0f, 0.985f, 0f, 1f, 0f, 0.702f, 0.554f, 0.756f, 0.174f, 0f, 0.985f, 0f, 1f, 0f};
    /** The middle of the hammer's head in brick_by_brick.py, tick 0 to 12 (3 numbers every half tick). */
    private static final float[] HEAD = {-0.559f, 2.213f, 0.652f, -0.535f, 2.321f, 0.598f, -0.472f, 2.559f, 0.394f, -0.4f, 2.758f, 0.033f, -0.357f, 2.816f, -0.322f, -0.349f, 2.815f, -0.431f, -0.39f, 2.91f, -0.021f, -0.488f, 2.507f, 1.142f, -0.475f, 0.364f, 1.425f, -0.475f, 0.365f, 1.426f, -0.475f, 0.368f, 1.426f, -0.475f, 0.373f, 1.428f, -0.475f, 0.378f, 1.429f, -0.475f, 0.383f, 1.429f, -0.475f, 0.387f, 1.43f, -0.475f, 0.389f, 1.43f, -0.481f, 0.441f, 1.458f, -0.507f, 0.712f, 1.57f, -0.552f, 1.279f, 1.645f, -0.577f, 2.099f, 1.389f, -0.571f, 2.284f, 1.252f, -0.563f, 2.345f, 1.199f, -0.552f, 2.427f, 1.118f, -0.538f, 2.511f, 1.02f, -0.524f, 2.58f, 0.924f};
    /** Where the scuttle hangs on the shaft in coal_scuttle.py (3 numbers every half tick). */
    private static final float[] HOOK = {-0.576f, 1.818f, 0.557f, -0.592f, 1.793f, 0.694f, -0.604f, 1.671f, 0.964f, -0.586f, 1.476f, 1.164f, -0.569f, 1.371f, 1.224f, -0.569f, 1.374f, 1.224f, -0.569f, 1.382f, 1.224f, -0.569f, 1.392f, 1.224f, -0.569f, 1.403f, 1.224f, -0.569f, 1.411f, 1.223f, -0.569f, 1.414f, 1.223f, -0.581f, 1.309f, 1.206f, -0.6f, 1.115f, 1.148f, -0.608f, 0.992f, 1.092f, -0.603f, 1.058f, 1.116f, -0.562f, 1.423f, 1.181f, -0.444f, 2.126f, 0.962f, -0.444f, 2.136f, 0.955f, -0.442f, 2.16f, 0.939f, -0.441f, 2.19f, 0.917f, -0.439f, 2.22f, 0.894f, -0.438f, 2.243f, 0.876f, -0.438f, 2.252f, 0.868f, -0.439f, 2.245f, 0.874f, -0.444f, 2.226f, 0.892f, -0.451f, 2.197f, 0.918f, -0.46f, 2.159f, 0.95f, -0.472f, 2.113f, 0.984f, -0.484f, 2.06f, 1.019f, -0.497f, 2.004f, 1.052f, -0.511f, 1.946f, 1.082f, -0.524f, 1.888f, 1.107f, -0.535f, 1.835f, 1.127f, -0.545f, 1.788f, 1.141f, -0.553f, 1.751f, 1.152f, -0.558f, 1.727f, 1.158f, -0.56f, 1.718f, 1.16f, -0.56f, 1.719f, 1.159f, -0.559f, 1.72f, 1.157f, -0.559f, 1.722f, 1.154f, -0.558f, 1.725f, 1.151f, -0.558f, 1.728f, 1.147f, -0.557f, 1.731f, 1.142f, -0.557f, 1.734f, 1.138f, -0.556f, 1.737f, 1.134f, -0.556f, 1.74f, 1.13f, -0.555f, 1.742f, 1.127f, -0.555f, 1.743f, 1.125f, -0.555f, 1.743f, 1.124f, -0.555f, 1.744f, 1.122f, -0.557f, 1.747f, 1.116f, -0.559f, 1.751f, 1.106f, -0.562f, 1.757f, 1.092f, -0.565f, 1.764f, 1.075f, -0.569f, 1.771f, 1.055f, -0.573f, 1.779f, 1.031f, -0.576f, 1.786f, 1.004f, -0.58f, 1.794f, 0.975f, -0.583f, 1.801f, 0.943f, -0.585f, 1.807f, 0.909f, -0.587f, 1.812f, 0.874f, -0.588f, 1.817f, 0.837f, -0.588f, 1.82f, 0.8f, -0.588f, 1.822f, 0.763f, -0.587f, 1.824f, 0.727f};
    /** The right fist in red_poker.py (3 numbers every half tick). */
    private static final float[] FIST = {-0.61f, 1.06f, 0.373f, -0.642f, 1.065f, 0.354f, -0.71f, 1.08f, 0.3f, -0.771f, 1.099f, 0.229f, -0.804f, 1.112f, 0.177f, -0.805f, 1.114f, 0.177f, -0.792f, 1.114f, 0.21f, -0.772f, 1.115f, 0.252f, -0.752f, 1.117f, 0.286f, -0.746f, 1.118f, 0.297f, -0.753f, 1.117f, 0.286f, -0.764f, 1.116f, 0.267f, -0.773f, 1.115f, 0.249f, -0.77f, 1.104f, 0.246f, -0.603f, 0.878f, 0.189f, -0.505f, 0.792f, -0.113f, -0.509f, 0.807f, -0.178f, -0.43f, 0.755f, 0.1f, -0.415f, 1.227f, 0.56f, -0.415f, 1.226f, 0.56f, -0.415f, 1.225f, 0.56f, -0.415f, 1.224f, 0.56f, -0.415f, 1.223f, 0.56f, -0.415f, 1.22f, 0.559f, -0.415f, 1.218f, 0.559f, -0.415f, 1.216f, 0.559f, -0.415f, 1.213f, 0.558f, -0.415f, 1.21f, 0.558f, -0.415f, 1.207f, 0.558f, -0.415f, 1.204f, 0.557f, -0.415f, 1.201f, 0.557f, -0.415f, 1.199f, 0.556f, -0.415f, 1.196f, 0.556f, -0.415f, 1.194f, 0.556f, -0.415f, 1.192f, 0.555f, -0.415f, 1.19f, 0.555f, -0.415f, 1.189f, 0.555f, -0.415f, 1.188f, 0.555f, -0.415f, 1.188f, 0.555f, -0.418f, 1.187f, 0.554f, -0.427f, 1.186f, 0.551f, -0.44f, 1.183f, 0.546f, -0.457f, 1.18f, 0.54f, -0.476f, 1.177f, 0.531f, -0.497f, 1.173f, 0.521f, -0.518f, 1.169f, 0.509f, -0.538f, 1.166f, 0.496f, -0.558f, 1.163f, 0.483f, -0.574f, 1.161f, 0.469f, -0.588f, 1.159f, 0.457f, -0.599f, 1.158f, 0.447f, -0.606f, 1.157f, 0.441f, -0.608f, 1.157f, 0.438f, -0.609f, 1.154f, 0.437f, -0.609f, 1.146f, 0.433f, -0.609f, 1.135f, 0.426f, -0.61f, 1.121f, 0.418f};
    /** The shield's hearth in red_poker.py, as SILL (9 numbers a tick). */
    private static final float[] FORGE = {0.702f, 0.554f, 0.756f, 0.174f, 0f, 0.985f, 0f, 1f, 0f, 0.603f, 0.547f, 0.802f, -0.259f, 0.045f, 0.965f, 0.019f, 0.999f, -0.041f, 0.456f, 0.541f, 0.801f, -0.723f, 0.101f, 0.684f, 0.085f, 0.995f, -0.056f, 0.45f, 0.54f, 0.799f, -0.739f, 0.103f, 0.666f, 0.089f, 0.995f, -0.055f, 0.45f, 0.54f, 0.799f, -0.739f, 0.103f, 0.666f, 0.089f, 0.995f, -0.055f, 0.45f, 0.54f, 0.799f, -0.739f, 0.103f, 0.666f, 0.089f, 0.995f, -0.055f, 0.45f, 0.54f, 0.799f, -0.739f, 0.103f, 0.666f, 0.089f, 0.995f, -0.055f, 0.615f, 0.522f, 0.778f, -0.424f, 0.062f, 0.903f, 0.037f, 0.998f, -0.052f, 0.84f, 0.493f, 0.653f, 0.174f, 0f, 0.985f, 0f, 1f, 0f, 0.97f, 0.394f, 0.464f, 0.174f, 0f, 0.985f, 0f, 1f, 0f};

    // ------------------------------------------------------------------ Open the Grate
    private static final float FAN = 0.50f;

    /** The wings of the little grate swing open, the coals behind it breathe in twice and brighten, then the fire rolls out over the ground as from a furnace; what stays are glowing lines of soot. */
    private static void grate(MagicMesh m, float t) {
        if (t >= 36) return;
        row(SILL, 9, t);
        float sx = G[0], sy = G[1], sz = G[2], ox = G[3], oy = G[4], oz = G[5], ux = G[6], uy = G[7], uz = G[8], rx = uy * oz - uz * oy, ry = uz * ox - ux * oz, rz = ux * oy - uy * ox;
        float x = sx + ux * 0.27f, y = sy + uy * 0.27f, z = sz + uz * 0.27f;                              // the middle of the hearth
        float open = 0.35f * smooth((t - 1.8f) / 1.7f) + 0.65f * smooth((t - 4.6f) / 1.6f), shut = smooth((t - 25) / 3), in = Math.max(span(t, 2.6f, 3.8f, 4.5f, 5.4f), span(t, 5.8f, 7.4f, 8.6f, 9.2f)), glow = (0.25f * smooth(t / 3) + 0.45f * smooth((t - 4) / 2) + 0.5f * smooth((t - 6.5f) / 2)) * (0.72f + 0.28f * in) * (1 - smooth((t - 21) / 7)), left = 1 - smooth((t - 28.7f) / 0.8f);
        soot(m, t, 1.3f + 4.6f * ease((t - 9) / 13));
        m.halo(x, y, z, 0.05f, 0.85f * glow + 0.2f * in, alpha(ORANGE, 0.75f * glow));
        m.light(x + ox * 0.06f, y + oy * 0.06f, z + oz * 0.06f, 0.34f + 0.18f * in, blend(ORANGE, GOLD, glow), 0.75f * glow);
        if (left > 0 && t > 0.6f) for (int s = -1; s <= 1; s += 2) {                                      // the wings: iron, red where the heat touches them
            float a = 0.06f + 2.15f * open * (1 - shut) + 0.05f * sin(t * 1.9f) * in, c = cos(a), d = sin(a);
            Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.GRATE, sx - s * 0.285f * rx + ox * 0.03f, sy - s * 0.285f * ry + oy * 0.03f, sz - s * 0.285f * rz + oz * 0.03f, ux, uy, uz, s * c * rx + d * ox, s * c * ry + d * oy, s * c * rz + d * oz, 1, -9, 9, 1, Math.max(1 - smooth((t - 0.6f) / 2), 0.95f * clamp(glow * 1.3f)), blend(ORANGE, AMBER, in), 1 - left);
        }
        if (in > 0) {                                                               // it draws breath: air, sparks and thin smoke go in from all sides, straight at the coals
            for (int i = 0, n = m.some(16, 8); i < n; i++) {
                float f = frac(t * 0.24f + rnd(i, 1)), a = i * 2.4f, q = (0.55f + 0.75f * rnd(i, 2)) * (1 - f), bx = x + (rx * cos(a) + ux * sin(a)) * q + ox * (0.9f + rnd(i, 3)) * (1 - f), by = Math.max(0.1f, y + (ry * cos(a) + uy * sin(a)) * q + oy * (1 - f)), bz = z + (rz * cos(a) + uz * sin(a)) * q + oz * (0.9f + rnd(i, 3)) * (1 - f);
                m.streak(i % 3 == 0 ? SOFT : SPARK, true, bx, by, bz, (x - bx) * 0.38f, (y - by) * 0.38f, (z - bz) * 0.38f, i % 3 == 0 ? 0.03f : 0.05f, alpha(RED, 0), alpha(i % 2 == 0 ? GOLD : AMBER, in * sin(PI * f)));
            }
            for (int i = 0; i < 5; i++) { float f = frac(t * 0.17f + i * 0.2f), a = i * 1.26f + 0.5f, q = 0.9f * (1 - f); m.sprite(SMOKE, false, x + rx * cos(a) * q + ox * 1.2f * (1 - f), Math.max(0.2f, y + uy * sin(a) * q), z + oz * 1.2f * (1 - f), 0.10f + 0.24f * (1 - f), i + t * 0.05f, alpha(ASH, 0.40f * in * sin(PI * f))); }
        }
        if (t > 2 && t < 26) blast(m, t, x - ox * 0.05f, y - 0.12f, z - oz * 0.02f, ox * 0.4f, 0.6f, oz * 0.4f, 0.62f, 0.45f, 0.30f, 0, 0.09f, m.some(16, 8), 1, 0, clamp(glow * 1.4f) * smooth((t - 4) / 2.6f) * (1 - 0.6f * in));      // the coals' own little fire: it lies down while it breathes in
        if (t <= 9 || t >= 32) return;
        float on = 1 - smooth((t - 24) / 7);
        blast(m, t, x, y, z, 0.02f, -0.035f, 1, 5.7f, 2.3f, 1.5f, 0.35f, 0.075f, m.some(118, 44), (t - 9) * 0.40f, (t - 18.5f) * 0.09f, on);
        float far = 1.2f + 4.5f * ease((t - 9) / 6), roll = smooth((t - 10) / 2) * (1 - smooth((t - 21) / 7));
        for (int i = 0, n = m.some(54, 22); i < n; i++) {                           // where it arrives it stands up and rolls: that skill's wall of flames
            float a = (rnd(i, 1) - 0.5f) * 2.1f * FAN, up = frac(rnd(i, 3) + t * 0.07f), R = far * (i % 3 == 0 ? 0.35f + 0.6f * rnd(i, 2) : 0.86f + 0.17f * rnd(i, 2)) + 0.35f * up;
            fire(m, i, up, sin(a) * R, 0.25f + up * (i % 3 == 0 ? 0.9f : 1.7f), cos(a) * R, 1.05f * (1 - 0.4f * up), roll);
        }
        m.light(x + ox * 0.15f, y, z + oz * 0.15f, 0.8f, ORANGE, clamp(1 - (t - 17) / 5));
        for (int i = 0, n = m.some(18, 8); i < n; i++) {                            // embers over it
            float f = frac(rnd(i, 11) + t * 0.04f), b = clamp((t - 10) / 3) * (1 - smooth((t - 26) / 6)); m.sprite(SPARK, true, x + (rnd(i, 12) - 0.5f) * 4 * f, y + 0.3f + 1.5f * f + (rnd(i, 13) - 0.5f) * f, z + 5.4f * f, 0.13f * (1 - 0.6f * f), i, alpha(HOT, b * (1 - f)));
        }
    }

    /** Lines of soot that the wave leaves, still glowing in their middle. */
    private static void soot(MagicMesh m, float t, float front) {
        float dark = smooth((t - 11) / 5) * (1 - smooth((t - 28) / 8)), hot = smooth((t - 11) / 4) * (1 - smooth((t - 26) / 9.5f)) * 0.95f;
        if (dark <= 0) return;
        for (int i = 0; i < 8; i++) for (int o = 0; o < 2; o++) {
            float a0 = (i / 3.5f - 1) * FAN * 0.92f, end = Math.min(front, 4.4f + 1.3f * rnd(i, 31));
            for (int q = 0; q <= 10; q++) { float f = q / 10f, R = 1.7f + 0.6f * rnd(i, 32) + (end - 1.7f) * f, a = a0 + 0.075f * sin(R * 1.25f + i * 2); m.point(sin(a) * R, o == 0 ? 0.03f : 0.045f, cos(a) * R, (o == 0 ? 0.30f : 0.12f) * (0.45f + 0.55f * sin(PI * (0.06f + 0.90f * f))), o == 0 ? alpha(0xFF2A2022, 0.62f * dark * sin(PI * (0.05f + 0.93f * f))) : alpha(blend(ORANGE, AMBER, f), 1.05f * hot * sin(PI * (0.05f + 0.93f * f)) * (0.75f + 0.25f * sin(t * 0.5f + q + i)))); }
            m.blade(SOFT, o == 1, 0, 0.5f, cos(a0), 0, -sin(a0));
        }
    }

    // ------------------------------------------------------------------ Brick by Brick
    /** The ring: how many, how wide, the angle under the hammer, and the ticks between one brick and the next. */
    private static final int RING = 20; private static final float RR = 3.75f, HIT = -0.32f, NEXT = 0.40f;

    /** The i-th crack: from under the hammer to the ground where two of the bricks lie; {@code f} 0..1 of its way. */
    private static void crack(int i, float f) {
        float a = HIT - TAU * (i * 2 + 0.5f) / RING, ex = sin(a) * RR, ez = cos(a) * RR, dx = ex + 0.475f, dz = ez - 1.62f, l = (float) Math.sqrt(dx * dx + dz * dz), q = f * 6, k = frac(q), b0 = bend(i, (int) q), b1 = bend(i, (int) q + 1), off = mix(b0, b1, k) * Math.min(1, l * 0.4f);
        P[0] = -0.475f + dx * f - dz / l * off; P[2] = 1.62f + dz * f + dx / l * off;
    }
    private static float bend(int i, int q) { return q <= 0 || q >= 6 ? 0 : (rnd(i * 7 + q, 81) - 0.5f) * 0.85f; }

    /** One hard knock: glowing cracks run from the hammer under everything to where the bricks lie and the ground there gets hot; with the hammer wrenched up again they climb out one after the other all the way round, hang while the mortar between them glows, and fall to dust in the same order. */
    private static void bricks(MagicMesh m, float t) {
        if (t >= 34) return;
        if (t < 4.6f) { row(HEAD, 3, 2 * t); float on = smooth(t / 2.2f) * (1 - smooth((t - 4) / 0.6f)); m.light(G[0], G[1], G[2], 0.62f, ORANGE, 0.7f * on); for (int i = 0; i < 3; i++) flame(m, t, i, G[0] + (i - 1) * 0.05f, G[1] - 0.1f, G[2] + (i - 1) * 0.3f, 0.55f, on); }
        if (t > 4) {
            float x = -0.475f, z = 1.5f, f = clamp(1 - (t - 4) / 5);
            if (f > 0) m.light(x, 0.2f, z, 1.3f * f, AMBER, f);
            sparks(m, m.some(16, 8), 7, x, 0.1f, z, 1.8f, 1.5f, (t - 4) / 9);
            for (int i = 0; i < 7; i++) { float e = (t - 4) / 10; if (e < 1) puff(m, i, t, x + cos(i * 0.9f) * 1.3f * ease(e), 0.2f + 0.35f * e, z + sin(i * 0.9f) * 1.3f * ease(e), 0.22f + 0.5f * e, DUST, 0.65f * (1 - e)); }
            float run = ease((t - 4) / 5.2f), cool = 1 - smooth((t - 12) / 8), beat = 0.85f + 0.15f * sin(t * 1.3f);
            if (cool > 0) for (int i = 0; i < RING / 2; i++) for (int o = 0; o < 3; o++) {          // a dark rift, its glowing bottom, and the light that comes out of it
                for (int q = 0; q <= 9; q++) { float g = q / 9f * run, w = (o == 0 ? 0.125f : o == 1 ? 0.060f : 0.42f) * (0.45f + 0.55f * (1 - q / 9f)); crack(i, g); m.point(P[0], 0.03f + 0.012f * o, P[2], w, o == 0 ? alpha(0xFF241A1A, 0.85f * cool) : alpha(o == 1 ? blend(HOT, AMBER, g) : ORANGE, (o == 1 ? 1 : 0.42f) * cool * beat)); }
                m.blade(SOFT, o > 0, 0, 0.5f, cos(HIT - TAU * (i * 2 + 0.5f) / RING), 0, -sin(HIT - TAU * (i * 2 + 0.5f) / RING));
            }
            if (t < 13) for (int i = 0, n = m.some(84, 36); i < n; i++) {            // small fire licks out of them, all along
                float g = 0.04f + 0.90f * (float) Math.pow(frac(i * 0.618f), 1.7), e = clamp((run - g) * 5) * (1 - smooth((t - 9) / 4)), up = frac(rnd(i, 3) + t * 0.09f); if (e <= 0) continue;
                crack(i % 10, g); fire(m, i, up, P[0], 0.06f + (0.72f - 0.45f * g) * up, P[2], (0.50f - 0.24f * g) * (0.75f + 0.4f * rnd(i, 84)) * (1 - 0.5f * up), e);
            }
        }
        if (t > 8.5f && t < 28) for (int i = 0, n = m.some(72, 32); i < n; i++) {     // fire comes up with them, high where they jump out, low behind
            float q = i * RING / (float) n, b = t - 9 - q * NEXT + 0.4f; if (b <= 0) continue;
            float a = HIT - TAU * q / RING, jump = clamp(b / 1.5f) * (1 - smooth((b - 2) / 6)), low = smooth(b / 3) * (1 - smooth((t - 18.5f - q * 0.2f) / 6)), h = 1.3f * jump + 0.55f * low, up = frac(rnd(i, 3) + t * 0.075f), R = RR + 0.22f * (rnd(i, 6) - 0.5f);
            fire(m, i, up, sin(a) * R, 0.10f + h * up, cos(a) * R, (0.42f + 0.40f * jump) * (1 - 0.4f * up), Math.min(1, jump + low));
        }
        for (int i = 0; i < RING; i++) {
            float b = t - 9 - i * NEXT, fall = t - 19.4f - i * NEXT * 0.65f, a = HIT - TAU * i / RING, c = sin(a), s = cos(a), x = c * RR, z = s * RR;
            float warm = smooth((t - 6.5f - 0.10f * i) / 2.5f) * (1 - smooth((b - 5) / 7));
            if (warm > 0) { m.sign(SOFT, true, x, 0.05f, z, 0, 1, 0, 0.62f, 0, alpha(ORANGE, 0.75f * warm)); if (b < 1) Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.BRICK, x, -0.13f + 0.09f * warm + 0.015f * sin(t * 4 + i), z, 0, 1, 0, s, 0, -c, 1.25f, -9, 9, 1, 0.75f * warm, AMBER, 1 - clamp(warm * 3)); }      // its back shows in the ground and rattles
            if (b <= 0) continue;
            float jump = b < 5 ? 1.45f * back(b / 5) : 1.45f + 0.05f * sin(t * 0.35f + i), hang = fall <= 0 ? jump : jump - 0.085f * fall * fall * 1.7f, land = 3.05f, heat = 0.70f * clamp(1 - b / 9) + 0.22f;
            if (b < 7) { float e = b / 7; for (int k = 0; k < 2; k++) puff(m, i + k, t, x + (k - 0.5f) * 0.7f * s * ease(e), 0.15f + 0.4f * e, z - (k - 0.5f) * 0.7f * c * ease(e), 0.22f + 0.40f * e, DUST, 0.8f * (1 - e * e)); }
            if (fall < land) {
                float th = (1 - ease(b / 6)) * 4.5f + (fall > 0 ? fall * 0.35f * (i % 2 == 0 ? 1 : -1) : 0), ct = cos(th), st = sin(th);
                Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.BRICK, x, Math.max(0.15f, hang), z, c * st, ct, s * st, s, 0, -c, 1.25f, -9, 9, 1, heat * 0.8f, AMBER, 0);
                float next = b - NEXT, on = clamp((next - 3) / 3) * (1 - clamp((fall + 1.5f) / 1.5f));          // the mortar to the brick before it
                if (i > 0 && on > 0) { float a1 = a + TAU / RING, y1 = 1.45f + 0.05f * sin(t * 0.35f + i - 1), u = 0.33f, v = 0.67f, X = sin(a1) * RR, Z = cos(a1) * RR; line(m, mix(x, X, u), mix(hang, y1, u), mix(z, Z, u), mix(x, X, v), mix(hang, y1, v), mix(z, Z, v), 0.055f, AMBER, on * (0.7f + 0.3f * sin(t * 0.8f - i * 0.9f))); }
                if (on > 0) m.sprite(SOFT, true, x, hang, z, 0.62f, 0, alpha(ORANGE, 0.30f * on));
            } else {                                                              // it breaks
                float e = (fall - land) / 6; if (e >= 1) continue;
                for (int k = 0; k < 3; k++) { float g = k * 2.1f + i, d = 0.55f * ease(e), y = 0.08f + 0.9f * e * (1 - e) * 1.6f; if (e < 0.75f) Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.BRICK, x + cos(g) * d, y, z + sin(g) * d, sin(e * 7 + k), cos(e * 7 + k), 0, cos(e * 7 + k), -sin(e * 7 + k), 0, 0.42f * (1 - e), -9, 9, 1, 0.3f * (1 - e), AMBER, 0); }
                for (int k = 0; k < 4; k++) { float g = k * 1.57f + i * 2.4f, d = (0.25f + 0.55f * rnd(i * 4 + k, 85)) * ease(e); puff(m, i * 4 + k, t, x + cos(g) * d, 0.12f + 0.55f * e * rnd(i * 4 + k, 86), z + sin(g) * d, 0.14f + 0.34f * e, blend(DUST, ASH, 0.45f), 0.62f * (1 - e) * (1 - e)); }
            }
        }
    }
    /** Up, a little too far, and back. */
    private static float back(float x) { x = clamp(x) - 1; return 1 + 2.4f * x * x * x + 1.4f * x * x; }

    // ------------------------------------------------------------------ Coal Scuttle
    private static final float[] S_SWING = {0, 0, 0, 2, 0, 0.05f, 5, 0, 0, 6.6f, 0, -0.75f, 8.3f, 1, 1.25f, 11, 0, 0.35f, 14, 0, -0.32f, 18, 0, 0.16f, 22, 0, -0.06f, 25, 0, 0};
    private static final int COALS = 7; private static final float CZ = 8;
    private static final float[] P = new float[3];

    /** Seven coals: out of the scuttle at tick 8, one bounce, then each goes off at its own place from tick 14 on. */
    private static void coal(int i, float t, float sx, float sy, float sz) {
        float a = i * TAU / 6 + 0.9f * (rnd(i, 42) - 0.5f), r = i == 0 ? 0 : 1.35f + 0.85f * rnd(i, 43), ex = cos(a) * r, ez = CZ + sin(a) * r, bx = ex * 0.55f + 0.25f * sin(i * 3f), bz = ez - 1.15f, go = 8 + 0.12f * i, hop = 11.3f + 0.15f * i, end = 14 + 0.75f * i;
        if (t < hop) { float f = clamp((t - go) / (hop - go)); P[0] = mix(sx, bx, f); P[1] = mix(sy, 0.16f, f) + (2.5f + 0.7f * rnd(i, 41)) * 4 * f * (1 - f) * 0.62f; P[2] = mix(sz, bz, f); }
        else { float f = clamp((t - hop) / (end - hop)); P[0] = mix(bx, ex, f); P[1] = 0.16f + (0.75f + 0.12f * i) * 4 * f * (1 - f); P[2] = mix(bz, ez, f); }
    }

    /** The scuttle is held out; one after another the black coals hop out of it, catch fire in the air and drop back until it blazes. Then it is swung: seven burning coals fly, bounce once, and go off one by one into one great fire. */
    private static void scuttle(MagicMesh m, float t) {
        if (t >= 40) return;
        row(HOOK, 3, 2 * t);
        float sw = key(t, S_SWING), in = smooth(t / 1.6f), gone = clamp((t - 25) / 6), hx = G[0], hy = G[1], hz = G[2], cs = cos(sw), sn = sin(sw), mx = hx, my = hy - 0.45f * cs, mz = hz + 0.45f * sn + 0.12f, blaze = 0;
        if (in > 0 && gone < 1) Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.SCUTTLE, hx, hy, hz, 0, cs, -sn, 1, 0, 0, 0.95f * (0.6f + 0.4f * in), -9, 9, 1, 1 - in, AMBER, gone);
        if (t < 8.6f) for (int i = 0; i < COALS; i++) {
            float go = 1.0f + 0.55f * i, f = (t - go) / 2.4f, a = i * 0.9f, r = i == 0 ? 0 : 0.17f, d = 0.44f - 0.05f * (i % 2), up = f > 0 && f < 1 ? 0.95f * 4 * f * (1 - f) : 0, lit = smooth((f - 0.35f) / 0.3f), out = f > 0 && f < 1 ? (i % 2 == 0 ? -0.42f : 0.36f) * sin(PI * f) : 0, x = hx + cos(a) * r + out, y = hy - d * cs + up, z = hz + sin(a) * r + d * sn + 0.04f, w = t * (up > 0 ? 0.8f : 0) + i, on = 1 - smooth((t - 7.8f) / 0.8f);
            blaze += lit * on / COALS; if (on <= 0) continue;
            Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.COAL, x, y, z, 0, cos(w), sin(w), 1, 0, 0, (0.72f + 0.25f * Math.min(1, up)) * in, -9, 9, 0.45f * lit, lit > 0 ? 0.62f * lit : 0.82f, lit > 0 ? ORANGE : 0xFF1C1718, 0);
            if (lit > 0) { m.sprite(SOFT, true, x, y, z, 0.36f, 0, alpha(ORANGE, 0.6f * lit * on)); if (f < 1.3f) flame(m, t, i, x, y - 0.06f, z, 0.50f, lit * on * (1 - smooth((f - 1) / 0.3f))); }
            float flash = 1 - Math.abs(f - 0.5f) * 5; if (flash > 0) { m.light(x, y, z, 0.42f * flash, AMBER, flash); m.sprite(SPARK, true, x, y, z, 0.45f * flash, i, alpha(HOT, flash)); }
        }
        if (t < 12) { float on = Math.max(blaze, in * smooth((t - 6) / 2) * (1 - smooth((t - 8) / 4))); m.light(mx, my, mz, 0.65f, ORANGE, 0.8f * on); for (int i = 0; i < 3; i++) flame(m, t, i + 9, mx + (i - 1) * 0.15f, my - 0.05f, mz, (0.55f + 0.15f * (i % 2)) * on, on); }
        float aim = span(t, 3, 8, 13, 17);
        if (aim > 0) { m.hold(CZ); for (int i = 0; i < COALS; i++) { float on = aim * smooth((t - 3 - 0.55f * i) / 1.6f); if (on <= 0) continue; coal(i, 99, 0, 0, 0); m.sign(SOFT, true, P[0], 0.05f, P[2], 0, 1, 0, 0.5f + 0.25f * on, 0, alpha(ORANGE, 0.60f * on)); } m.hold(-1); }      // the ground gets warm where they will go off
        for (int i = 0; i < COALS; i++) {
            float go = 8 + 0.12f * i, end = 14 + 0.75f * i;
            if (t > go && t < end + 7) {
                                float hopped = 11.3f + 0.15f * i, last = Math.min(t, hopped), first = Math.max(go, t - 7);      // the tail: one arc of smoke up to where it bounces, it spreads and thins out
                if (last > first + 0.2f) {
                    for (int q = 0; q <= 8; q++) { float f = q / 8f, w = mix(first, last, f), old = t - w; coal(i, w, mx, my, mz); m.point(P[0] + 0.06f * sin(w * 2 + i) * old, P[1] + 0.07f * old, P[2], 0.07f + 0.055f * old, alpha(blend(SOOT, ASH, 0.5f + 0.4f * rnd(i, 45)), 0.62f * Math.min(1, f * 4) * Math.min(1, (1 - f) * 8) * (1 - old / 7))); }
                    m.ribbon(SOFT, false, 0, 0.5f);
                }
                if (t < end) { for (int q = 0; q <= 5; q++) { float f = q / 5f; coal(i, Math.max(go, t - 1.7f * (1 - f)), mx, my, mz); m.point(P[0], P[1], P[2], 0.02f + 0.15f * f, alpha(blend(RED, GOLD, f), 0.9f * f)); } m.ribbon(SOFT, true, 0, 0.5f); }
                if (t < end) { coal(i, t, mx, my, mz); float a = t * 0.9f + i; m.hold(P[2]); Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.COAL, P[0], P[1], P[2], 0, cos(a), sin(a), 1, 0, 0, 1.15f, -9, 9, 0.42f, 0.55f, ORANGE, 0); m.sprite(SOFT, true, P[0], P[1], P[2], 0.55f, 0, alpha(ORANGE, 0.70f)); m.hold(-1); }
                float hop = 11.3f + 0.15f * i, b = (t - hop) / 5; if (b > 0 && b < 1) { m.hold(CZ); coal(i, hop, mx, my, mz); if (i % 2 == 0) m.sign(SOFT, true, P[0], 0.05f, P[2], 0, 1, 0, 0.8f, 0, alpha(ORANGE, 0.8f * (1 - b))); sparks(m, 4, i, P[0], 0.1f, P[2], 0.7f, 0.6f, b); m.hold(-1); }
            }
            if (t >= end) burst(m, t, t - end, i);
        }
        if (t > 15) {                                                             // the one fire they become
            m.hold(CZ); float on = smooth((t - 15) / 4) * (1 - smooth((t - 30) / 9)), h = 2.6f * (0.35f + 0.65f * smooth((t - 15) / 6)) * (1 - 0.5f * smooth((t - 28) / 11));
            m.sprite(SOFT, true, 0, 0.9f, CZ, 3.0f, 0, alpha(ORANGE, 0.28f * on)); m.sign(SOFT, true, 0, 0.05f, CZ, 0, 1, 0, 3.4f, 0, alpha(ORANGE, 0.55f * on));
            for (int i = 0, n = m.some(12, 7); i < n; i++) { float f = frac(t * 0.035f + i / (float) n); puff(m, i, t, (0.25f + 0.5f * f) * sin(i * 2.4f) + 0.25f * f, h * 0.75f + 2.0f * f, CZ + (0.25f + 0.5f * f) * cos(i * 2.4f), 0.45f + 0.75f * f, blend(SOOT, ASH, 0.4f * f), 0.85f * on * sin(PI * f)); }
            pyre(m, t, 2, 0, CZ, 1.9f, h * 1.25f, 96, on);
            for (int i = 0; i < 12; i++) { float f = frac(rnd(i, 46) + t * 0.05f); m.sprite(SPARK, true, 1.4f * sin(i * 2.4f + f), 0.6f + 3.4f * f, CZ + 1.2f * cos(i * 2.4f), 0.12f * (1 - f) + 0.03f, i, alpha(HOT, on * sin(PI * f))); }
            m.hold(-1);
        }
    }

    private static void burst(MagicMesh m, float t, float s, int i) {
        coal(i, 99, 0, 0, 0);
        float x = P[0], z = P[2], e = s / 8; if (e >= 1) return;
        m.hold(CZ);
        float f = (1 - e) * (1 - e); m.light(x, 0.45f, z, 1.1f * f + 0.1f, ORANGE, f); sparks(m, m.some(4, 3), i * 3, x, 0.2f, z, 1.5f, 1.4f, e);
        for (int k = 0, n = m.some(16, 8); k < n; k++) {                           // it goes off like that skill's blast, all ways and up
            float a = k * 2.4f + i, q = 0.35f + 0.65f * rnd(k, i + 60), d = 0.95f * ease(e) * q; fire(m, k + 17 * i, clamp(e * (0.75f + 0.35f * rnd(k, 61))), x + cos(a) * d, 0.25f + (1.35f - 0.7f * q) * ease(e), z + sin(a) * d, (0.35f + 0.62f * ease(e * 1.6f)) * (0.8f + 0.4f * rnd(k, 62)), 1);
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Mind the Door
    private static final float DX = 0.10f, DZ = 1.42f, DS = 0.92f;
    private static final Props.Model[] BOARDS = {HearthguardModels.BOARD0, HearthguardModels.BOARD1, HearthguardModels.BOARD2, HearthguardModels.BOARD3};
    /** Where each board lies before it comes, and in which order they come. */
    private static final float[] FROM = {-1.75f, 0.9f, -1.35f, 2.6f, 1.65f, 2.4f, 2.05f, 0.7f}; private static final int[] TURN = {0, 2, 1, 3};

    /** Four loose boards lie left and right, spring up and slap together before the shield, frame and bands clap round them: a whole house door. Flames stream back round its edges while they run, and at the end it slams down flat and goes up in sparks. */
    private static void door(MagicMesh m, float t) {
        if (t >= 30) return;
        float run = smooth((t - 5) / 2.5f) * (1 - smooth((t - 17) / 2.5f)), fall = clamp((t - 17.5f) / 3.2f), th = 1.571f * (float) Math.pow(fall, 2.4), after = t - 20.7f, gone = clamp((after - 1.5f) / 6);
        if (after > 0 && after < 3) th -= 0.10f * sin(PI * after / 3);
        float dy = 0.02f + 0.10f * (th / 1.571f), ct = cos(th), st = sin(th), jolt = 0;
        for (int k = 0; k < 4; k++) {
            float go = 1.2f + 0.75f * TURN[k], u = clamp((t - go) / 2.3f), e = (float) Math.pow(u, 1.6), l = 1 - e, own = (k - 1.5f) * 0.41f, there = clamp(t / 1.3f);
            if (u < 1) {                                                          // each about its own middle: from flat on the ground through a high turn to its place
                float lift = 1.25f * sin(PI * u), cx = mix(FROM[k * 2], DX + own * DS, smooth(e)), cz = mix(FROM[k * 2 + 1], DZ, smooth(e)), cy = mix(0.10f, 1.15f * DS, e) + lift * l, side = k < 2 ? 1 : -1, a = 1.571f * l, b = side * (0.5f * l + 5.2f * u * l), ca = cos(a), sa = sin(a), cb = cos(b), sb = sin(b);
                float ux = sa * sb, uy = ca, uz = sa * cb, rx = cb, rz = -sb, ox = cx - (rx * own + ux * 1.15f) * DS, oy = cy - uy * 1.15f * DS, oz = cz - (rz * own + uz * 1.15f) * DS;
                Props.thing(m, KIT_HEARTHGUARD, BOARDS[k], ox, oy, oz, ux, uy, uz, rx, 0, rz, DS, -9, 9, 0.4f, Math.max(1 - smooth(t / 2.2f), 0.25f * u), AMBER, 1 - there);
                if (t < 3) m.sign(SOFT, true, FROM[k * 2], 0.04f, FROM[k * 2 + 1], 0, 1, 0, 1.0f, 0, alpha(ORANGE, 0.6f * there * (1 - smooth((t - 1.5f) / 1.5f)) * l));
                for (int i = 0; i < 3 && u > 0; i++) puff(m, i + k, t, FROM[k * 2] + (i - 1) * 0.45f, 0.15f + 0.3f * u, FROM[k * 2 + 1] + 0.3f * (i % 2), 0.25f + 0.3f * u, DUST, 0.55f * (1 - u));
            } else {
                if (gone < 1) Props.thing(m, KIT_HEARTHGUARD, BOARDS[k], DX, dy, DZ, 0, ct, st, 1, 0, 0, DS, -9, 9, 0.40f, Math.max(0.55f * (1 - smooth((t - go - 2.3f) / 3)), gone * 0.8f), AMBER, gone);
                float hit = (t - go - 2.3f) / 4; if (hit < 1) { sparks(m, 5, k + 3, DX + own * DS, 0.3f, DZ + 0.1f, 0.8f, 1.1f, hit); jolt = Math.max(jolt, 1 - hit * 2); }
            }
        }
        float clap = clamp((t - 5.0f) / 1.3f);                                      // the frame, the window, the bands: from before it, a size too big, on to the boards
        if (clap > 0 && gone < 1) { float l = 1 - clap * clap, s = DS * (1 + 0.28f * l); Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.DOORFIT, DX, dy - 0.3f * l, DZ + 0.75f * l, 0, ct, st, 1, 0, 0, s, -9, 9, 0.40f, Math.max(1 - smooth((t - 5.4f) / 3), gone * 0.8f), AMBER, Math.max(gone, 1 - clamp(clap * 2.5f))); }
        if (t > 6.2f && t < 11) { float e = (t - 6.2f) / 4.5f; for (int s = -1; s <= 1; s += 2) { sparks(m, 6, 5 + s, DX + s * 0.75f, 0.45f, DZ + 0.12f, 1.0f, 0.9f, e); sparks(m, 6, 8 + s, DX + s * 0.7f, 1.35f, DZ + 0.12f, 1.0f, 0.8f, e); } }
        if (jolt > 0) m.sprite(SOFT, true, DX, 1.2f, DZ + 0.2f, 1.2f, 0, alpha(ORANGE, 0.28f * jolt));
        if (fall <= 0) { float on = smooth((t - 6) / 1.5f); m.light(DX, 2.02f * DS, DZ + 0.16f, 0.5f, AMBER, 0.55f * on); m.light(DX, 2.02f * DS, DZ - 0.16f, 0.4f, AMBER, 0.35f * on); }
        if (run > 0) {
            for (int i = 0, n = m.some(84, 36); i < n; i++) {                       // the fire of the hearth runs back round its edge, thickest over the top: they can still be seen behind it
                float g = (i + 0.5f) / n, a = i % 4 == 0 ? -0.35f + (PI + 0.70f) * rnd(i, 51) : 0.45f + (PI - 0.90f) * g, f = frac(rnd(i, 3) + t * 0.095f), r = 1 + 0.10f * f, y = sin(a) > 0 ? 1.62f + sin(a) * 1.05f * r : 1.62f + sin(a) * 3.6f;
                fire(m, i, f, DX + cos(a) * 0.92f * r * DS, Math.max(0.15f, y * DS + (y > 1.7f ? 0.12f + 0.50f * f : 0.35f * f * f)), DZ + 0.02f - (i % 4 == 0 ? 0.45f : 1.9f) * f * run, (0.42f + 0.28f * f) * (i % 4 == 0 ? 0.75f : 1) * (y > 1.7f ? 0.78f : 1), run);
            }
            for (int s = -1; s <= 1; s += 2) blast(m, t + s, DX + s * 0.70f, 0.18f, DZ - 0.1f, 0.05f * s, 0, -1, 2.6f, 0.3f, 0.42f, 0.1f, 0.10f, m.some(14, 7), 1, 0, run);
            for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(t * 0.14f + rnd(i, 53)), x = DX + (rnd(i, 54) * 2 - 1) * 0.8f; m.streak(SPARK, true, x * (1 + 0.6f * f), 0.08f + 0.8f * f * (1 - f) * (1 + rnd(i, 55)), DZ - 2.4f * f, 0, 0.05f, 0.45f, 0.07f, alpha(ORANGE, 0), alpha(GOLD, run * (1 - f))); }
        }
        if (after > 0) {
            float e = after / 9, cz = DZ + 1.35f * DS;
            float f = clamp(1 - after / 4); if (f > 0) m.sign(SOFT, true, DX, 0.05f, cz, 0, 1, 0, 2.4f, 0, alpha(AMBER, 0.8f * f));
            if (e < 1) for (int i = 0; i < 14; i++) { float a = i * TAU / 14, x = cos(a), z = sin(a), o = 0.4f + 0.9f * ease(e); puff(m, i, t, DX + x * (0.8f + o), 0.12f + 0.4f * e, cz + z * (1.25f + o * 0.7f), 0.28f + 0.5f * e, DUST, 0.7f * (1 - e)); }
            for (int i = 0, n = m.some(30, 14); i < n; i++) {                       // it goes up in sparks
                float g = (after - 1.5f - 4 * rnd(i, 57)) / 4.5f; if (g <= 0 || g >= 1) continue;
                float x = DX + (rnd(i, 58) * 2 - 1) * 0.8f, z = DZ + 2.5f * rnd(i, 59); m.streak(SPARK, true, x + 0.2f * sin(g * 5 + i), 0.15f + 2.0f * g, z, 0, 0.32f * (1 - g), 0, 0.10f * (1 - g) + 0.02f, alpha(ORANGE, 0.6f * (1 - g)), alpha(i % 3 == 0 ? CREAM : GOLD, 1 - g));
            }
            float burn = sin(PI * clamp((after - 0.5f) / 8)); for (int i = -1; i <= 1; i++) wall(m, t, i, DX + i * 0.72f, 0.10f, DZ + 0.05f, DX + i * 0.62f, 0.10f, DZ + 2.45f - 0.3f * i * i, i == 0 ? 0.95f : 0.75f, burn);
        }
    }

    // ------------------------------------------------------------------ Chimney Smoke
    private static final int COURSES = 11; private static final float KZ = 8, TOP = COURSES * 0.30f + 1.24f;

    /** How crooked it is, course by course. */
    private static float bendX(float i) { return 0.20f * sin(i * 0.52f) + 0.018f * i; }
    private static float bendZ(float i) { return 0.13f * sin(i * 0.71f + 0.9f) - 0.10f; }

    /** The ground breaks open: slabs of earth ride up on a swelling back, glow between them, then the chimney shoves them over and they lie round its foot until it sinks again. */
    private static void heave(MagicMesh m, float t) {
        float swell = smooth((t - 0.2f) / 4.2f), burst = ease((t - 4.2f) / 5), sink = smooth((t - 46) / 10), hot = smooth((t - 1) / 3) * (1 - smooth((t - 9) / 6)); if (sink >= 1) return;
        if (hot > 0) { m.sign(SOFT, true, 0, 0.05f, KZ, 0, 1, 0, 2.3f * swell, 0, alpha(ORANGE, 0.95f * hot)); m.sprite(SOFT, true, 0, 0.45f * swell, KZ, 1.35f * swell, 0, alpha(AMBER, 0.60f * hot)); }
        if (hot > 0) for (int i = 0; i < 9; i++) { float a = i * 2.4f, r = 0.25f + 0.13f * i; flame(m, t, i, cos(a) * r, 0.65f * swell * (float) Math.exp(-0.75 * r * r), KZ + sin(a) * r, 0.62f, hot * smooth((t - 2 - 0.15f * i) / 1.5f)); }
        for (int i = 0; i < 26; i++) {
            float a = i * 2.39996f, r = 0.36f * (float) Math.sqrt(i + 0.4f), c = cos(a), s = sin(a), shake = 0.03f * sin(t * 3.1f + i * 2) * swell * (1 - burst), far = r + burst * (r < 1.15f ? 1.25f + 0.9f * rnd(i, 91) : 0.35f), up = 0.85f * swell * (float) Math.exp(-0.75 * r * r) * (1 - burst) + (r < 1.15f ? 1.5f * burst * (1 - burst) * (1 + rnd(i, 92)) : 0);
            float half = 0.21f + 0.17f * rnd(i, 93), tip = 0.9f * r * swell * (float) Math.exp(-0.75 * r * r) + burst * (0.18f + 0.38f * rnd(i, 94)) * (r < 1.15f ? 1 + 5 * (1 - burst) : 1), out = smooth(t * 1.2f - 0.6f * r), thick = 0.10f + 0.07f * rnd(i, 96);
            if (out > 0) clod(m, i, c * far, 0.02f + thick * out + up + shake + 0.5f * half * sin(tip) * burst - 0.42f * sink, KZ + s * far, c, s, tip, half * out, thick);
        }
    }

    private static final float[] TOP5 = new float[15], LOW5 = new float[15];
    private static final int[] FACE5 = {0, 1, 4, 2, 3, 3};

    /** A broken plate of earth with five uneven corners, painted with the earth of the sheet, tipped by {@code tip} away from the middle (c, s). At most 7 faces. */
    private static void clod(MagicMesh m, int n, float x, float y, float z, float c, float s, float tip, float half, float thick) {
        float ct = cos(tip), st = sin(tip), nx = c * st, ny = ct, nz = s * st, U = 224 / 256f, V = 96 / 128f, tone = 0.88f + 0.22f * rnd(n, 97);
        for (int k = 0; k < 5; k++) {
            float a = (k + 0.55f * rnd(n * 5 + k, 98)) * TAU / 5, d = half * (0.95f + 0.45f * rnd(n * 5 + k, 99)), u = cos(a) * d, v = sin(a) * d;
            for (int e = 0; e < 2; e++) {
                float[] o = e == 0 ? LOW5 : TOP5; float q = e == 0 ? 0.80f : 1, h = e == 0 ? -thick : thick;
                o[k * 3] = x + (-s * u + c * ct * v) * q + nx * h; o[k * 3 + 1] = y - st * v * q + ny * h; o[k * 3 + 2] = z + (c * u + s * ct * v) * q + nz * h;
            }
        }
        if (nx * (m.eye(0) - TOP5[0]) + ny * (m.eye(1) - TOP5[1]) + nz * (m.eye(2) - TOP5[2]) > 0) {
            for (int k : FACE5) { float a = k * TAU / 5 + n; m.node(TOP5[k * 3], TOP5[k * 3 + 1], TOP5[k * 3 + 2], U + (16 + 14 * cos(a)) / 256f, V + (16 + 14 * sin(a)) / 128f, blend(0xFF000000, 0xFFFFFFFF, tone + 0.14f * ny)); }
        } else for (int k : FACE5) { float a = k * TAU / 5 + n; m.node(LOW5[k * 3], LOW5[k * 3 + 1], LOW5[k * 3 + 2], U + (16 + 14 * cos(a)) / 256f, V + (16 + 14 * sin(a)) / 128f, blend(0xFF000000, 0xFFFFFFFF, 0.55f * tone)); }
        m.net(KIT_HEARTHGUARD, false, 2);
        for (int k = 0; k < 5; k++) {
            int a = k * 3, b = (k + 1) % 5 * 3; float ex = TOP5[b] - TOP5[a], ey = TOP5[b + 1] - TOP5[a + 1], ez = TOP5[b + 2] - TOP5[a + 2], px = ny * ez - nz * ey, py = nz * ex - nx * ez, pz = nx * ey - ny * ex;
            float mx = (TOP5[a] + TOP5[b]) / 2 - x - nx * thick, my = (TOP5[a + 1] + TOP5[b + 1]) / 2 - y - ny * thick, mz = (TOP5[a + 2] + TOP5[b + 2]) / 2 - z - nz * thick; if (px * mx + py * my + pz * mz < 0) { px = -px; py = -py; pz = -pz; }
            if (px * (m.eye(0) - TOP5[a]) + py * (m.eye(1) - TOP5[a + 1]) + pz * (m.eye(2) - TOP5[a + 2]) <= 0) continue;
            float l = (float) Math.sqrt(px * px + py * py + pz * pz), w = 6 + 16 * half, u0 = U + (1 + (n * 5 + k) % 9) / 256f; int hi = blend(0xFF000000, 0xFFFFFFFF, tone * (0.72f + 0.16f * py / l + 0.14f * (px * 0.55f - pz * 0.83f) / l)), low = blend(0xFF000000, hi, 0.62f);
            m.node(TOP5[a], TOP5[a + 1], TOP5[a + 2], u0, V + 1 / 128f, hi); m.node(TOP5[b], TOP5[b + 1], TOP5[b + 2], u0 + w / 256f, V + 1 / 128f, hi);
            m.node(LOW5[a], LOW5[a + 1], LOW5[a + 2], u0, V + 8 / 128f, low); m.node(LOW5[b], LOW5[b + 1], LOW5[b + 2], u0 + w / 256f, V + 8 / 128f, low);
            m.net(KIT_HEARTHGUARD, false, 2);
        }
    }

    /** The ground swells, its slabs lift with fire in the joints and are pushed aside, and a crooked chimney climbs out of it course by course; heavy smoke wells over its rim, runs down it and rolls out flat with a warm light in it; then the chimney sinks again. */
    private static void chimney(MagicMesh m, float t) {
        if (t >= 60) return;
        m.hold(KZ);
        float sunk = TOP * (float) Math.pow(clamp((t - 45) / 12), 1.7), back = smooth((t - 45) / 11), on = smooth((t - 12.5f) / 6) * (1 - smooth((t - 50) / 7)), dig = Math.max(span(t, 3, 5, 11, 15), span(t, 45, 47, 55, 59));
        heave(m, t);
        for (int i = 0; i <= COURSES; i++) {
            float b = (t - 4.4f - i * 0.66f) / 2.4f; if (b <= 0) break;
            float y = i * 0.30f - 0.42f * (1 - back(b)) - sunk, s = 0.86f + 0.14f * smooth(b), yaw = 0.11f * sin(i * 1.3f) + (1 - smooth(b)) * 0.7f, hot = 0.75f * (1 - smooth((b - 0.4f) / 1.8f)); if (y + (i == COURSES ? 1.3f : 0.3f) <= 0) continue;
            put(m, i == COURSES ? HearthguardModels.POT : HearthguardModels.COURSE, bendX(i), y, KZ + bendZ(i), yaw + (i == COURSES ? 0.06f : (i * 3 % 4) * 1.5708f), s, Math.max(-9, -y / s), 1, hot, AMBER, 0);
            if (b < 1.6f) { float g = clamp(b / 1.6f); for (int k = 0; k < 4; k++) puff(m, i + k, t, bendX(i) + cos(k * 1.57f + 0.8f) * (0.75f + 0.45f * g), Math.max(0.1f, y + 0.1f), KZ + bendZ(i) + sin(k * 1.57f + 0.8f) * (0.75f + 0.45f * g), 0.16f + 0.22f * g, DUST, 0.7f * (1 - g)); }
        }
        if (dig > 0) for (int i = 0; i < 10; i++) { float f = frac(t * 0.08f + rnd(i, 61)), a = i * TAU / 10; puff(m, i, t, cos(a) * (0.8f + 0.7f * f), 0.12f + 0.45f * f, KZ + sin(a) * (0.8f + 0.7f * f), 0.28f + 0.4f * f, DUST, 0.6f * dig * sin(PI * f)); }
        if (t > 12) {
            float mouth = TOP - sunk, bx = bendX(COURSES), bz = KZ + bendZ(COURSES), far = (t - 12.5f) / 15;
            if (mouth > 0.4f) { m.sprite(SOFT, true, bx, mouth, bz, 0.85f, 0, alpha(ORANGE, 0.75f * smooth((t - 12) / 2) * (1 - smooth((t - 44) / 5)))); }
            float wide = 5.0f * ease(far) * (1 - 0.82f * back), thick = 1 - 0.5f * back;
            // the light inside the bank: under the smoke, so it shines through its thin places
            for (int i = 0; i < 6; i++) { float a = i * 2.1f + t * 0.012f, r = i == 0 ? 0 : 1.1f + 0.42f * i, g = clamp(wide - r); m.sign(SOFT, true, cos(a) * r, 0.16f, KZ + sin(a) * r, 0, 1, 0, 1.9f, 0, alpha(i % 2 == 0 ? ORANGE : AMBER, 0.65f * on * g * (0.78f + 0.22f * sin(t * 0.21f + i * 1.9f)))); }
            for (int o = 0; o < 2; o++) {                                          // the bank itself: two slow lumpy skins, flat in the middle and rolled over at the rim
                for (int r = 0; r <= 6; r++) for (int q = 0; q <= 20; q++) {
                    float f = r / 6f, a = q * TAU / 20, R = wide * (0.12f + 0.88f * (float) Math.sqrt(f)) * (1 + 0.07f * sin(a * 3 + o * 2 + t * 0.03f) * f), y = (0.42f + 0.30f * o + 0.20f * sin(a * 4 + R * 2.2f - t * 0.10f + o * 2) + 0.12f * sin(a * 7 - R * 1.5f + t * 0.06f)) * (float) Math.sqrt(Math.max(0, 1 - f * f * 0.98f)) * thick * Math.min(1, wide * 0.4f);
                    m.node(cos(a) * R, 0.06f + Math.max(0, y), KZ + sin(a) * R, q / 20f * 5, R * 0.34f - t * 0.018f * (1 + o), alpha(blend(SOOT, ASH, 0.10f + 0.30f * o + 0.15f * sin(a * 2 + r)), on * (o == 0 ? 1 : 0.86f) * (r == 6 || r == 0 ? 0 : r == 1 ? 0.35f : r == 5 ? 0.6f : 1)));
                }
                m.net(SMOKE, false, 21);
            }
            int n = m.some(30, 14);
            for (int i = 0; i < n; i++) {                                          // and what curls up out of it, most of it at the rolling edge
                float r = (0.35f + 0.60f * (float) Math.sqrt((i + 0.5f) / n)) * wide, a = i * 2.4f + t * 0.010f, s = (0.75f + 0.45f * rnd(i, 63)) * (1 - 0.3f * back);
                puff(m, i, t * 1.6f, cos(a) * r, 0.15f + (0.62f * s + 0.12f * sin(t * 0.09f + i)) * thick, KZ + sin(a) * r, s, blend(SOOT, ASH, 0.10f + 0.40f * rnd(i, 65)), 0.92f * on * clamp(wide * 1.5f - 0.6f));
            }
            n = m.some(54, 24);
            for (int i = 0; i < n; i++) {                                          // what wells over the rim and runs down the bricks
                float f = frac(t * 0.030f + i / (float) n), a = i * 2.4f, r, y; if (f > far * 1.25f + 0.05f) continue;
                if (f < 0.18f) { float g = f / 0.18f; r = 0.12f + 0.42f * g; y = mouth - 0.1f + 0.62f * sin(g * 2.2f); } else { float g = (f - 0.18f) / 0.82f; r = 0.54f + 0.50f * g + 1.3f * g * g * g; y = mix(mouth + 0.40f, 0.45f, g * g * 0.55f + g * 0.45f); }
                float cx = mix(0, bx, clamp(y / TOP)); puff(m, i, t * 2, cx + cos(a) * r, Math.max(0.3f, y), KZ + sin(a) * r + (bz - KZ) * clamp(y / TOP), (0.42f + 0.50f * f) * (1 - 0.3f * back), blend(SOOT, ASH, 0.15f + 0.35f * rnd(i, 66)), 0.92f * on * clamp(f * 12) * clamp((1 - f) * 5));
            }
            for (int i = 0, k = m.some(9, 4); i < k; i++) { float f = frac(t * 0.028f + rnd(i, 67)), a = i * 2.4f, r = 0.5f + 3 * rnd(i, 68); m.sprite(SPARK, true, cos(a) * r, 0.4f + 1.9f * f, KZ + sin(a) * r, 0.12f, 0, alpha(GOLD, on * clamp(far * 2 - 0.6f) * sin(PI * f))); }
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Red Poker
    private static final float[] K_LONG = {0, 0, 0.18f, 1.2f, 0, 0.19f, 2.6f, 0, 0.23f, 6.3f, 0, 0.23f, 7.8f, 0, 0.60f, 9, 1, 1.30f, 11, 0, 1.24f, 19, 0, 1.20f, 26, 0, 0.18f}, K_UP = {0, 0, 40, 6.3f, 0, 20, 7.8f, 0, 3, 9, 1, -1, 19, 0, 0, 26, 0, 86};

    /** The hammer melts into a poker; its point is put into the fire of the shield and goes from black to red to yellow there. Drawn back it grows as long as seven men are wide, stabs through everything on the line and leaves a burning stripe. */
    private static void poker(MagicMesh m, float t) {
        if (t >= 32) return;
        row(FORGE, 9, t);
        float fx = G[0] + G[6] * 0.22f + G[3] * 0.02f, fy = G[1] + G[7] * 0.22f + 0.02f, fz = G[2] + G[8] * 0.22f + G[5] * 0.02f, ox = G[3], oy = G[4], oz = G[5];
        row(FIST, 3, 2 * t);
        float hx = G[0], hy = G[1], hz = G[2], k = key(t, K_LONG), e = key(t, K_UP) * PI / 180, grip = 6.05f, there = clamp((t - 0.9f) / 0.9f) * (1 - clamp((t - 25) / 1.4f)), away = smooth((t - 6.2f) / 1.4f), poke = smooth((t - 1.4f) / 1.4f) * (1 - away);
        float ax = fx + 0.05f * sin(t * 1.7f) - hx, ay = fy + 0.03f * sin(t * 2.3f) - hy, az = fz - hz, al = (float) Math.sqrt(ax * ax + ay * ay + az * az);
        float dx = mix(0.02f, ax / al, poke), dy = mix(sin(e), ay / al, poke), dz = mix(cos(e), az / al, poke), dl = (float) Math.sqrt(dx * dx + dy * dy + dz * dz); dx /= dl; dy /= dl; dz /= dl; k = mix(k, al / grip, poke);
        float tx = hx + dx * grip * k, ty = hy + dy * grip * k, tz = hz + dz * grip * k, sl = Math.max(0.01f, (float) Math.sqrt(dx * dx + dz * dz)), qx = -dx * dy / sl, qy = sl, qz = -dz * dy / sl;      // the poker's own up
        float slim = 0.62f / k, heat = smooth((t - 2.2f) / 5) * (1 - 0.9f * smooth((t - 15) / 10)), pale = Math.max(1 - smooth((t - 1.0f) / 1.3f), smooth((t - 22) / 3)), forge = smooth((t - 1.6f) / 1.6f) * (1 - smooth((t - 6.4f) / 1.4f)), tail = Math.min(1, k / 0.62f);
        if (forge > 0) {                                                            // the hearth of the shield roars round the point
            m.halo(fx, fy, fz, 0.05f, 0.95f, alpha(ORANGE, 0.7f * forge)); m.light(fx, fy, fz, 0.30f, AMBER, 0.45f * forge);
            blast(m, t, fx - ox * 0.10f, fy - 0.16f, fz - oz * 0.10f, ox * 0.10f, 1, oz * 0.10f, 0.62f, 0.34f, 0.20f, 0, 0.09f, m.some(26, 12), smooth((t - 1.6f) / 2.4f), clamp((t - 6.6f) / 1.6f), forge);
            for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.10f + rnd(i, 71)); m.streak(SPARK, true, fx + ox * f + 0.5f * (rnd(i, 72) - 0.5f) * f, fy + 0.95f * f - 0.35f * f * f, fz + oz * f + 0.5f * (rnd(i, 73) - 0.5f) * f, ox * 0.12f, 0.16f * (1 - f), oz * 0.12f, 0.045f, alpha(ORANGE, 0), alpha(HOT, forge * (1 - f))); }
        }
        if (there > 0) {
            for (int i = 0; i < 8; i++) {                                          // eight lengths of it, each as hot as it is by now
                float a = i * 0.5f, b = i < 7 ? a + 0.5f : 6.1f, h = clamp(heat * 1.75f - (i + 0.5f) * 0.14f), c = Math.max(h, pale); int glow = pale > h ? GOLD : h < 0.5f ? blend(0xFFA01808, ORANGE, h * 2) : blend(ORANGE, 0xFFFFD860, h * 2 - 1);
                Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.POKER, tx, ty, tz, -dx, -dy, -dz, -qx * slim, -qy * slim, -qz * slim, k, i == 0 ? -9 : a, b, 1, 0.94f * clamp(c * 1.5f), glow, 0);
            }
            float hk = Math.min(k, 0.60f), hs = -0.62f / hk, hb = 6.1f * (k - hk);      // the curled end does not grow with it, or it would come out of the cape behind them
            Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.POKER, tx - dx * hb, ty - dy * hb, tz - dz * hb, -dx, -dy, -dz, qx * hs, qy * hs, qz * hs, hk, 6.1f, 9, 1, 0.94f * clamp(pale * 1.5f), GOLD, 0);
            for (int q = 0; q <= 9; q++) { float y = q * 0.62f, h = clamp(heat * 1.75f - y * 0.27f); m.ring(-y * k, 0.115f * tail * (q == 0 ? 0.35f : 1), alpha(blend(RED, blend(AMBER, CREAM, clamp(h * 2.5f - 1.6f)), clamp(h * 1.5f)), 0.40f * Math.min(1, h * 1.8f) * there)); }
            m.turned(SOFT, true, tx, ty, tz, dx, dy, dz, 8, 0, 0, 0.5f, 0.5f, 0, EVEN);          // the iron itself glows, white at the point and red toward the hand
            float l = 3.6f * k * clamp(heat * 1.3f);
            if (l > 0.1f) { m.point(tx + 0.12f * dx, ty + 0.12f * dy, tz + 0.12f * dz, 0.30f * tail, alpha(AMBER, 0.50f * heat)); m.point(tx - dx * l * 0.5f, ty - dy * l * 0.5f, tz - dz * l * 0.5f, 0.34f * tail, alpha(ORANGE, 0.28f * heat)); m.point(tx - dx * l, ty - dy * l, tz - dz * l, 0.24f * tail, alpha(RED, 0)); m.ribbon(SOFT, true, 0, 0.5f); m.light(tx, ty, tz, 0.45f * heat, AMBER, 0.85f * heat); }
        }
        float swap = Math.max(1 - Math.abs(t - 1.2f) / 1.2f, 1 - Math.abs(t - 26) / 2.4f);
        if (swap > 0) { m.light(hx, hy + 0.35f, hz + 0.1f, 0.95f * swap, AMBER, swap); m.sprite(SPARK, true, hx, hy + 0.4f, hz + 0.1f, 0.9f * swap, t * 0.1f, alpha(GOLD, swap)); }
        if (t < 8.2f) return;
        // the stab: that skill's blast, held narrow, straight down the line past the point
        float s = t - 8.2f, y = 1.24f, x = -0.36f;      // the fire waits until the iron is level
        blast(m, t, x, y, 0.9f, 0, 0, 1, 8.2f, 0.75f, 0.80f, 0.12f, 0.085f, m.some(125, 50), (s - 0.55f) * 2.6f, (t - 10.5f) * 0.11f, 1 - smooth((t - 15) / 5));
        float star = clamp(1 - (s - 0.8f) / 5); if (s > 0.8f && star > 0) { m.sprite(SPARK, true, x, y, 9.0f, 0.95f * star, 0.3f, alpha(GOLD, 0.8f * star)); m.light(x, y, 9.0f, 0.95f * star, ORANGE, 0.8f * star); sparks(m, m.some(12, 6), 9, x, y - 0.1f, 8.9f, 1.4f, 0.8f, (s - 0.8f) / 7); }
        // the stripe that stays: in the air, wavering, and on the ground under it
        float stay = smooth((s - 1) / 2) * (1 - smooth((t - 21) / 10)), bare = 0.30f + 0.70f * smooth((t - 17) / 6);      // while the iron is still there the stripe is only its shimmer
        if (stay <= 0) return;
        for (int o = 0; o < 3; o++) {
            for (int q = 0; q <= 16; q++) { float f = q / 16f, z = 1.5f + 7.4f * f, thin = sin(PI * (0.04f + 0.92f * f)); m.point(x + 0.05f * sin(z * 1.8f + t * 0.35f) * o, y + 0.06f * sin(z * 1.3f - t * 0.28f) + 0.25f * smooth((t - 16) / 14), z, (o == 0 ? 0.42f : o == 1 ? 0.17f : 0.035f) * (0.4f + 0.6f * thin), alpha(o == 0 ? ORANGE : o == 1 ? AMBER : CREAM, stay * bare * thin * (o == 0 ? 0.34f : o == 1 ? 0.92f : 0.80f * (1 - smooth((t - 20) / 7))))); }
            m.ribbon(o == 1 ? RIBBON : SOFT, true, o == 1 ? 3 : 0, o == 1 ? -t * 0.045f : 0.5f);
        }
        float up = 0.25f * smooth((t - 16) / 14); wall(m, t, 1, x, y + up, 1.7f, x, y + up, 8.9f, 0.62f * stay, stay);
        for (int o = 0; o < 2; o++) {
            for (int q = 0; q <= 10; q++) { float f = q / 10f, z = 1.4f + 7.5f * f, thin = sin(PI * (0.05f + 0.9f * f)); m.point(x + 0.07f * sin(z * 2.1f), o == 0 ? 0.03f : 0.05f, z, o == 0 ? 0.42f * thin + 0.05f : 0.24f * thin + 0.02f, o == 0 ? alpha(0xFF2A2022, 0.75f * stay) : alpha(ORANGE, 0.90f * stay)); }
            m.blade(o == 0 ? RIBBON : SOFT, o == 1, o == 0 ? 3 : 0, o == 0 ? 0 : 0.5f, 1, 0, 0);
        }
        wall(m, t, 4, x - 0.05f, 0.03f, 1.5f, x + 0.05f, 0.03f, 5.6f, 0.55f * stay, stay); wall(m, t, 7, x + 0.05f, 0.03f, 4.6f, x - 0.02f, 0.03f, 8.9f, 0.60f * stay, stay);
    }

    // ------------------------------------------------------------------ Fireside Stand
    /** The house of light: half its width, its back and its front, the height of the eaves. The fireplace stands at its back wall. */
    private static final float HX = 4.1f, BACK = -3.5f, FRONT = 4.3f, EAVE = 2.3f, HZ = -2.95f, HS = 1.04f;
    private static final float[] FRIENDS = {0, 0, 2.4f, 1.8f, -2.6f, 1.2f, -1.5f, 3.0f};

    private static void stand(MagicMesh m, float t) {
        if (t >= 70) return;
        float end = smooth((t - 56) / 13), lit = smooth((t - 21.5f) / 3) * (1 - smooth((t - 55) / 7));
        // the circle of the hearth writes itself on the ground from where the shield was set down
        m.sigil(SIGN_HEARTHGUARD, 0, 0.06f, 0.2f, 0, -1, 0, 4.7f, 1.9635f + 0.5f * (1 - smooth(t / 24)), -0.03f, smooth((t - 4) / 16), smooth((t - 57) / 12), alpha(ORANGE, 0.86f - 0.24f * lit), alpha(GOLD, 0.66f - 0.20f * lit));
        if (t > 7.6f && t < 17) { m.wave(0, 0.1f, 1.0f, 0, 1, 0, 1.7f, (t - 7.6f) / 6, ORANGE); }
        // the floor in the light of the fire
        if (lit > 0) { m.ring(0, 0.3f, alpha(AMBER, 0.20f * lit)); m.ring(0, 3.6f, alpha(ORANGE, 0.17f * lit)); m.ring(0, 5.6f, alpha(RED, 0)); m.turned(SOFT, true, 0, 0.045f, 0, 0, 1, 0, 22, 0, 0, 0.5f, 0.5f, 0, EVEN); }
        hearth(m, t, lit);
        house(m, t, end);
        if (t > 21.6f) {
            m.wave(-0.55f, 0.12f, 1.75f, 0, 1, 0, 4.6f, (t - 21.6f) / 6.5f, AMBER);
            sparks(m, m.some(18, 8), 3, -0.55f, 0.1f, 1.75f, 2.2f, 1.6f, (t - 21.6f) / 11);
            float f = clamp(1 - (t - 21.6f) / 5); if (f > 0) m.light(-0.55f, 0.3f, 1.75f, 1.3f * f, AMBER, f);
        }
        // a flame for every friend: it leaves the hearth on a thread of light and settles over them
        int n = m.places < 0 ? FRIENDS.length / 2 : m.places + 1;
        for (int i = 0; i < n; i++) {
            float x = 0, y = 0, z = 0;
            if (i > 0) if (m.places < 0) { x = FRIENDS[i * 2]; z = FRIENDS[i * 2 + 1]; } else { x = m.place[i * 3 - 3]; y = m.place[i * 3 - 2]; z = m.place[i * 3 - 1]; }
            friend(m, t - 1.1f * i, i, x, y, z);
        }
    }

    private static void friend(MagicMesh m, float t, int i, float x, float y, float z) {
        float go = (t - 22) / 8, on = smooth((t - 28) / 3) * (1 - smooth((t - 59 + i) / 6)), sx = 0, sy = 1.0f, sz = HZ + 0.4f, top = y + 2.62f + (i == 0 ? 0.55f : 0);
        if (go > 0 && go < 1.35f) {
            for (int q = 0; q <= 8; q++) {
                float f = q / 8f, v = clamp(ease(clamp(go)) - 0.45f * (1 - f) * (1 - clamp((go - 0.8f) / 0.5f))), h = 1 - v;
                m.point(sx + (x - sx) * v + 0.5f * sin(v * PI) * (i % 2 == 0 ? 1 : -1), sy + (top - sy) * v + 1.5f * v * h * 2, sz + (z - sz) * v, 0.01f + 0.06f * f, alpha(blend(ORANGE, GOLD, f), f * clamp(5.4f - 4 * go)));
            }
            m.ribbon(SOFT, true, 0, 0.5f);
            float v = ease(clamp(go)), h = 1 - v, fly = clamp(go * 6) * (1 - smooth((t - 28.5f) / 2.5f)); flame(m, t, i, sx + (x - sx) * v + 0.5f * sin(v * PI) * (i % 2 == 0 ? 1 : -1), sy + (top - sy) * v + 3 * v * h - 0.12f, sz + (z - sz) * v, 0.40f, fly);
        }
        if (on <= 0) return;
        float bob = 0.05f * sin(t * 0.2f + i), drop = 0.35f * (1 - smooth((t - 28) / 5));
        flame(m, t, i, x, top + bob + drop - 0.1f, z, 0.78f * on, on);
        m.sprite(SOFT, true, x, top + bob + drop + 0.16f, z, 0.95f, 0, alpha(AMBER, 0.42f * on));
        // warm light that goes slowly up round them
        for (int k = 0; k < 2; k++) { float f = frac(t * 0.03f + k * 0.5f + i * 0.2f), a = sin(PI * f) * on; m.ring(-0.30f, 0.60f, alpha(ORANGE, 0)); m.ring(0, 0.62f, alpha(GOLD, 0.55f * a)); m.ring(0.08f, 0.62f, alpha(AMBER, 0)); m.turned(SOFT, true, x, y + 0.2f + 1.6f * f, z, 0, 1, 0, 10, 0, 0, 0.5f, 0.5f, 0, EVEN); }
    }

    /** The fireplace that comes out of the ground behind them, its fire, the kettle and the smoke over the roof. */
    private static void hearth(MagicMesh m, float t, float lit) {
        float up = ease((t - 6) / 15), down = smooth((t - 58) / 11), high = 4.66f * HS, sunk = high * (1 - up * (1 - down)), y = -sunk;
        if (t <= 6 || down >= 1) return;
        put(m, HearthguardModels.FIREPLACE, 0, y, HZ, 0, HS, sunk / HS, 1, 0, 0, 0);
        float dig = Math.max(span(t, 6, 8, 18, 22), span(t, 57, 59, 65, 69));
        if (dig > 0) for (int i = 0, n = m.some(14, 8); i < n; i++) { float f = frac(t * 0.07f + rnd(i, 5)), a = TAU * i / n, c = cos(a), s = sin(a), r = 1.1f + 0.7f * f; puff(m, i, t, c * r * 1.7f, 0.15f + 0.5f * f, HZ + 0.1f + s * r * 1.15f, 0.35f + 0.5f * f, DUST, 0.5f * dig * sin(PI * f)); }
        float gone = 1 - down * 4;
        if (gone <= 0) return;
        float swing = 0.10f * sin(t * 0.28f) * clamp((t - 12) / 4) * (1 + 1.4f * clamp(1 - Math.abs(t - 24) / 5)), hook = 1.66f * HS + y;
        if (hook > 0.9f) Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.KETTLE, 0, hook, HZ + 0.02f, sin(swing), cos(swing), 0, cos(swing), -sin(swing), 0, 0.72f, -99, 99, 1, 0, 0, 0);
        float fire = 0.25f * smooth((t - 14) / 6) + 0.75f * lit, fz = HZ - 0.18f, fy = y + 0.52f;
        if (fy < 0.1f) return;
        m.sprite(SOFT, true, 0, fy + 0.35f, HZ + 0.05f, 1.25f, 0, alpha(ORANGE, 0.55f * fire));
        for (int i = 0; i < 6; i++) flame(m, t * 1.2f, i * 3 + 1, (i - 2.5f) * 0.235f, fy + 0.10f * (i % 2), fz + 0.16f * (i % 2), (i % 2 == 0 ? 0.62f : 0.92f) * (0.35f + 0.65f * fire) * (0.92f + 0.12f * sin(t * 0.5f + i * 2)), clamp(fire * 1.3f));
        for (int k = -1; k <= 1; k += 2) flame(m, t, 7 + k, k * 1.45f * HS, y + 2.52f * HS, HZ + 0.2f * HS, 0.26f, lit);
        if (lit > 0) {                                                             // the light that falls out of it over the hearthstone, and sparks that climb
            for (int q = 0; q <= 3; q++) { float f = q / 3f, w = 0.8f + 1.9f * f, l = (1 - f) * lit * (0.9f + 0.1f * sin(t * 0.7f)); m.node(-w, 0.08f + 0.17f * (1 - f), HZ + 0.4f + 3.2f * f, 0.5f, 0.5f, 0); m.node(-w * 0.4f, 0.08f + 0.17f * (1 - f), HZ + 0.4f + 3.2f * f, 0.5f, 0.5f, alpha(AMBER, 0.55f * l)); m.node(w * 0.4f, 0.08f + 0.17f * (1 - f), HZ + 0.4f + 3.2f * f, 0.5f, 0.5f, alpha(AMBER, 0.55f * l)); m.node(w, 0.08f + 0.17f * (1 - f), HZ + 0.4f + 3.2f * f, 0.5f, 0.5f, 0); }
            m.net(SOFT, true, 4);
            for (int i = 0, n = m.some(9, 4); i < n; i++) { float f = frac(t * 0.035f + rnd(i, 8)); m.sprite(SPARK, true, 0.9f * (rnd(i, 9) - 0.5f) + 0.25f * sin(t * 0.15f + i), 0.8f + 1.9f * f, HZ + 0.35f + 1.1f * f * rnd(i, 10), 0.11f * (1 - f) + 0.03f, 0, alpha(i % 2 == 0 ? GOLD : AMBER, lit * sin(PI * f))); }
            for (int k = 0; k < 2; k++) {                                          // steam from the spout
                for (int q = 0; q <= 6; q++) { float f = q / 6f; m.point(0.43f + 0.10f * f + 0.10f * sin(f * 5 - t * 0.22f + k * 2) * f, hook - 0.42f + 0.85f * f, HZ + 0.12f + 0.35f * f, 0.03f + 0.09f * f, alpha(CREAM, 0.55f * lit * sin(PI * (0.1f + 0.85f * f)))); }
                m.ribbon(RIBBON, false, 1, -t * 0.05f - 0.4f * k);
            }
        }
        if (y > -0.2f) for (int i = 0, n = m.some(9, 5); i < n; i++) {              // smoke over the roof
            float f = frac(t * 0.022f + i / (float) n), on = clamp((t - 20 - 16 * f) / 6) * sin(PI * Math.min(1, 0.12f + f)) * (1 - smooth((t - 55) / 9));
            puff(m, i, t, 0.5f * sin(f * 5 + 1) * f + 0.9f * f * f, high + 0.1f + 2.3f * f, HZ - 0.5f - 0.3f * f, 0.32f + 0.62f * f, ASH, 0.95f * on);
        }
    }

    /** The room of light: posts and walls grow from the ground, the two halves of the roof lean in and close softly over everyone; at the end it goes up in motes. */
    private static void house(MagicMesh m, float t, float end) {
        float wall = smooth((t - 12) / 9), roof = smooth((t - 17) / 9), on = clamp((t - 12) / 4) * (1 - end), beat = 1 + 0.55f * clamp(1 - Math.abs(t - 24.5f) / 4);
        if (wall <= 0 || on <= 0) return;
        float h = EAVE * wall, len = 4.64f * smooth((t - 17) / 6), a = mix(1.85f, 0.489f, roof), dx = cos(a) * len, dy = sin(a) * len, lift = 0.7f * end;
        int frame = blend(AMBER, GOLD, 0.5f);
        for (int s = -1; s <= 1; s += 2) {
            float x = s * HX, tx = x - s * dx, ty = h + dy + lift;
            // the wall is a curtain of lamp light: slow soft folds, strongest at the ground
            for (int r = 0; r <= 3; r++) for (int q = 0; q <= 14; q++) { float f = r / 3f, g = q / 14f; m.node(x, f * h + lift, mix(BACK, FRONT, g), 0.5f, 0.5f, alpha(blend(ORANGE, GOLD, f), on * beat * fold(t, q, s) * (r == 0 ? 0.50f : r == 1 ? 0.26f : r == 2 ? 0.17f : 0.26f))); }
            m.net(SOFT, true, 15);
            if (len > 0.05f) {                                                     // its half of the roof
                for (int r = 0; r <= 3; r++) for (int q = 0; q <= 14; q++) { float f = r / 3f, g = q / 14f; m.node(x - s * dx * f, h + dy * f + lift, mix(BACK, FRONT, g), 0.5f, 0.5f, alpha(blend(ORANGE, GOLD, f), on * beat * fold(t + 9, q, -s) * (r == 0 ? 0.26f : r == 1 ? 0.15f : r == 2 ? 0.20f : 0.42f))); }
                m.net(SOFT, true, 15);
                for (int k = 0; k < 2; k++) line(m, x + s * dx * 0.07f, h - dy * 0.07f + lift, k == 0 ? BACK : FRONT, tx, ty, k == 0 ? BACK : FRONT, 0.040f, frame, on);
                for (int k = 1; k < 4; k++) line(m, x - s * dx * k / 4, h + dy * k / 4 + lift, BACK, x - s * dx * k / 4, h + dy * k / 4 + lift, FRONT, 0.012f, AMBER, 0.55f * on);
                line(m, tx, ty, BACK, tx, ty, FRONT, 0.034f, frame, on);
            }
            for (int k = 0; k < 2; k++) line(m, x, lift, k == 0 ? BACK : FRONT, x, h + lift, k == 0 ? BACK : FRONT, 0.045f, frame, on);
            line(m, x, h + lift, BACK, x, h + lift, FRONT, 0.034f, frame, on); line(m, x, 0.06f + lift, BACK, x, 0.06f + lift, FRONT, 0.034f, frame, on);
            float w = smooth((t - 19 - s) / 5);
            if (w > 0) for (int k = 0; k < 2; k++) window(m, x, 1.32f + lift, k == 0 ? -1.15f : 2.15f, w * on * beat);
        }
        for (int k = 0; k < 2; k++) {                                              // the two gable ends
            float z = k == 0 ? BACK : FRONT;
            line(m, -HX, h + lift, z, HX, h + lift, z, 0.028f, frame, 0.9f * on);
            line(m, -HX, 0.06f + lift, z, k == 0 ? HX : -1.05f, 0.06f + lift, z, 0.028f, frame, on); if (k == 1) line(m, 1.05f, 0.06f + lift, z, HX, 0.06f + lift, z, 0.028f, frame, on);
            float g = smooth((t - 23) / 4) * on;
            if (g > 0) { line(m, -HX * 0.36f, EAVE + 1.4f + lift, z, HX * 0.36f, EAVE + 1.4f + lift, z, 0.018f, AMBER, 0.8f * g); for (int s = -1; s <= 1; s += 2) line(m, s * HX * 0.60f, EAVE + lift, z, s * HX * 0.22f, EAVE + 1.4f + lift, z, 0.018f, AMBER, 0.8f * g); }
            if (g > 0) {                                                           // lamp light in the gable, open where the door is
                for (int r = 0; r <= 4; r++) for (int q = 0; q <= 8; q++) {
                    float f = r / 4f, u = q / 4f - 1, y = f < 0.5f ? f * 2 * EAVE : EAVE + (f - 0.5f) * 2 * 2.18f, half = HX * (f < 0.5f ? 1 : 2 - 2 * f); boolean gap = k == 1 && r < 3 && Math.abs(u) < 0.3f;
                    m.node(u * half, 0.06f + y + lift, z, 0.5f, 0.5f, alpha(blend(ORANGE, GOLD, f), gap ? 0 : g * beat * fold(t, q, k * 2 - 1) * (k == 0 ? 0.42f : 0.26f) * (r == 0 ? 1.4f : r == 4 ? 1.2f : 0.7f)));
                }
                m.net(SOFT, true, 9);
            }
            if (k == 1 && g > 0) {                                                 // an open door to the front, a round window over it
                for (int o = 0; o < 2; o++) { for (int q = 0; q <= 12; q++) { float f = q / 12f, b = PI * clamp((f - 0.22f) / 0.56f), py = f < 0.22f ? 1.35f * f / 0.22f : f > 0.78f ? 1.35f * (1 - f) / 0.22f : 1.35f + 0.8f * sin(b); m.point(-1.05f * cos(b), 0.06f + py + lift, z, o == 0 ? 0.15f : 0.034f, alpha(o == 0 ? AMBER : CREAM, (o == 0 ? 0.26f : 0.9f) * g)); } m.ribbon(SOFT, true, 0, 0.5f); }
                m.ring(0, 0.02f, alpha(AMBER, 0.34f * g)); m.ring(0, 0.36f, alpha(AMBER, 0.22f * g)); m.ring(0, 0.385f, alpha(CREAM, 0.8f * g)); m.ring(0, 0.41f, alpha(AMBER, 0.2f * g)); m.ring(0, 0.52f, alpha(AMBER, 0)); m.turned(SOFT, true, 0, EAVE + 0.72f + lift, z, 0, 0, 1, 14, 0, 0, 0.5f, 0.5f, 0, EVEN);
            }
        }
        for (int i = 0, n = m.some(26, 10); i < n; i++) {                          // motes: few while it stands, many when it goes
            float f = frac(t * 0.018f + rnd(i, 21)), q = i % 3 == 0 ? 0.6f * on * roof : 1.0f * sin(PI * end), x = (rnd(i, 22) * 2 - 1) * HX, z = mix(BACK, FRONT, rnd(i, 23)); if (i % 2 == 0) x = Math.signum(x) * HX;
            m.sprite(SPARK, true, x, 0.3f + 3.6f * f + 1.2f * end, z, 0.09f + 0.10f * rnd(i, 24), 0, alpha(i % 4 == 0 ? CREAM : GOLD, q * sin(PI * f)));
        }
    }

    private static float fold(float t, int q, int s) { return 0.78f + 0.30f * sin(q * 1.35f + t * 0.10f * s) + 0.16f * sin(q * 2.9f - t * 0.07f); }

    /** A window in a side wall with lamp light in it. */
    private static void window(MagicMesh m, float x, float y, float z, float on) {
        if (on <= 0.02f) return;
        on = Math.min(1, on);
        for (int r = 0; r <= 2; r++) for (int q = 0; q <= 2; q++) m.node(x, y + (r - 1) * 0.55f, z + (q - 1) * 0.46f, 0.5f, 0.5f, alpha(r == 1 && q == 1 ? CREAM : AMBER, (r == 1 && q == 1 ? 0.55f : 0.32f) * on));
        m.net(SOFT, true, 3);
        for (int s = -1; s <= 1; s++) { line(m, x, y - 0.55f, z + s * 0.46f, x, y + 0.55f, z + s * 0.46f, s == 0 ? 0.014f : 0.024f, GOLD, on); line(m, x, y + s * 0.55f, z - 0.46f, x, y + s * 0.55f, z + 0.46f, s == 0 ? 0.014f : 0.024f, GOLD, on); }
    }
}
