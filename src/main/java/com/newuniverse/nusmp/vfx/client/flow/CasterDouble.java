package com.newuniverse.nusmp.vfx.client.flow;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

/** A second caster: their own skin and the pose they hold now ({@link CastSite}), six boxes, at most 18 faces and 18 more for the outer layer. Ask for it with {@link MagicArt#caster}; without a game a plain grey figure stands there. */
final class CasterDouble {
    private CasterDouble() {}

    /** The skin of the caster: {@link FlowDraw} puts the real one in its place. A whole skin, 64 x 64. */
    static final int SKIN = picture("magic_kit_skin");
    static final int HEAD = 1, TRUNK = 2, RIGHT_ARM = 4, LEFT_ARM = 8, RIGHT_LEG = 16, LEFT_LEG = 32, ALL = 63;
    private static final float PX = 0.9375f / 16;
    /** One box each: u, v, u and v of the outer layer, width, height, depth, joint (to the right, up), what hangs over the joint; pixels. */
    private static final int[][] BOX = {{0, 0, 32, 0, 8, 8, 8, 0, 24, 8}, {16, 16, 16, 32, 8, 12, 4, 0, 24, 0}, {40, 16, 40, 32, 4, 12, 4, 6, 22, 2}, {32, 48, 48, 48, 4, 12, 4, -6, 22, 2}, {0, 16, 0, 32, 4, 12, 4, 2, 12, 0}, {16, 48, 0, 48, 4, 12, 4, -2, 12, 0}};
    private static final int[][] SIDE = {{1, 0, 2, 3}, {4, 5, 7, 6}, {5, 1, 3, 7}, {0, 4, 6, 2}, {5, 4, 0, 1}, {3, 2, 6, 7}};
    private static final float[] K = new float[24], Q = new float[20];
    private static final int[] C = new int[4];

    /** Feet at x, y, z, looking along {@code turn}; {@code tone} is multiplied in (white = as they are), {@code parts} which boxes. */
    static void draw(MagicMesh m, float x, float y, float z, float turn, int tone, int parts, boolean outer) {
        for (int i = 0; i < 6; i++) if ((parts >> i & 1) != 0) { box(m, i, x, y, z, turn, tone, 0); if (outer) box(m, i, x, y, z, turn, tone, i == 0 ? 0.5f : 0.25f); }
    }
    /** How far a limb is swung forward, as the game does it. */
    private static float swing(int i) {
        CastSite s = MagicArt.SITE; if (!s.caster) return 0;
        float a = s.step * 0.6662f, f = s.blow, h = 1 - f; h = 1 - h * h * h * h;
        return switch (i) { case 0 -> -s.nod; case 2 -> cos(a) * s.stride + sin(h * PI) * 1.2f + (s.sneaks ? -0.4f : 0); case 3 -> -cos(a) * s.stride + (s.sneaks ? -0.4f : 0); case 4 -> -cos(a) * 1.4f * s.stride; case 5 -> cos(a) * 1.4f * s.stride; default -> s.sneaks ? -0.5f : 0; };
    }
    private static void box(MagicMesh m, int i, float x, float y, float z, float turn, int tone, float more) {
        int[] b = BOX[i]; CastSite s = MagicArt.SITE; boolean slim = s.caster && s.slim && (i == 2 || i == 3), down = s.caster && s.sneaks;
        float w = slim ? 3 : b[4], h = b[5], d = b[6], a = swing(i), ca = cos(a), sa = sin(a), side = slim ? b[7] * 5.5f / 6 : b[7], up = b[8] - (down && i < 4 ? 3.2f : 0), back = down && i > 3 ? -4 : 0;
        float yaw = turn + (i == 0 && s.caster ? s.head : 0), c = cos(yaw), q = sin(yaw);
        for (int k = 0; k < 8; k++) {
            float r = (k & 1) == 0 ? -w / 2 - more : w / 2 + more, u = (k & 2) == 0 ? b[9] + more : b[9] - h - more, f = (k & 4) == 0 ? d / 2 + more : -d / 2 - more;
            float F = f * ca - u * sa + back, U = f * sa + u * ca + up, R = r + side;
            K[k * 3] = x + (c * F - q * R) * PX; K[k * 3 + 1] = y + U * PX; K[k * 3 + 2] = z + (q * F + c * R) * PX;
        }
        // corners: 1 = to their right, 2 = below, 4 = behind; the skin's first side is their right one
        int u0 = more > 0 ? b[2] : b[0], v0 = more > 0 ? b[3] : b[1];
        for (int j = 0; j < 6; j++) {
            int[] o = SIDE[j]; int p = o[0] * 3, e = o[1] * 3, g = o[2] * 3;
            float ax = K[e] - K[p], ay = K[e + 1] - K[p + 1], az = K[e + 2] - K[p + 2], bx = K[g] - K[e], by = K[g + 1] - K[e + 1], bz = K[g + 2] - K[e + 2], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
            if ((m.eye(0) - K[p]) * nx + (m.eye(1) - K[p + 1]) * ny + (m.eye(2) - K[p + 2]) * nz >= 0) continue;
            float ru = j == 0 ? u0 + d : j == 1 ? u0 + d + w + d : j == 2 ? u0 : j == 3 ? u0 + d + w : j == 4 ? u0 + d : u0 + d + w, rv = v0 + (j < 4 ? d : 0), rw = j < 2 || j > 3 ? w : d, rh = j < 4 ? h : d;
            int col = blend(0xFF000000, tone, j == 0 || j == 4 ? 1 : j == 5 ? 0.6f : 0.84f);
            for (int k = 0; k < 4; k++) { int n = o[k] * 3; Q[k * 5] = K[n]; Q[k * 5 + 1] = K[n + 1]; Q[k * 5 + 2] = K[n + 2]; Q[k * 5 + 3] = (ru + (k == 1 || k == 2 ? rw - 0.02f : 0.02f)) / 64; Q[k * 5 + 4] = (rv + (k > 1 ? rh - 0.02f : 0.02f)) / 64; C[k] = col; }
            m.face(SKIN, false, Q, C);
        }
    }
}
