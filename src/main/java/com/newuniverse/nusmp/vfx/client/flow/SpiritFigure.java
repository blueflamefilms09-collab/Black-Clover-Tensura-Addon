package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Armour of condensed wind (Yuno's five forms, {@link SpiritForms}), modelled in Blender and read once from paint_figures: faces in pixels on the joints of a body, brighter the more they turn away from the eye, with a wave of light that climbs through them.
 * The joints are set from outside, from the player model as the game has posed it. Render thread only; nothing is made while it is drawn.
 */
final class SpiritFigure {
    static final int HIP = 0, CHEST = 1, HEAD = 2, ARM_R = 3, ARM_L = 4, LEG_R = 5, LEG_L = 6, CAPE = 7, HEM = 8, WING = 9, JOINTS = 13;
    /** Where each joint is now: 3 x 4 numbers each, from the place as modelled to the place as posed, both in pixels with the feet at 0, the front at +z and the left at +x. */
    static final float[] AT = new float[JOINTS * 12];
    private static final float[] Q = new float[20], L = new float[12], W = new float[4];
    private static final int[] C = new int[4];

    final int faces;
    private final float[] at, pivot;
    private final int[] joint;

    SpiritFigure(String name) {
        List<float[]> f = new ArrayList<>(), b = new ArrayList<>();
        try (InputStream in = SpiritFigure.class.getResourceAsStream("/assets/anime_multiverse/paint_figures/" + name + ".txt")) {
            for (String row : new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)).lines().toList()) {
                String[] s = row.split(" "); boolean bone = s[0].equals("b"); int skip = bone ? 2 : 1; float[] v = new float[s.length - skip];
                for (int i = 0; i < v.length; i++) v[i] = Float.parseFloat(s[i + skip]);
                (bone ? b : f).add(v);
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(SpiritFigure.class).warn("spirit form {} could not be read, it is not drawn", name, e);
            f.clear(); b.clear();
        }
        faces = f.size(); at = new float[faces * 20]; joint = new int[faces]; pivot = new float[JOINTS * 3];
        for (int i = 0; i < faces; i++) { joint[i] = Math.min(JOINTS - 1, (int) f.get(i)[0]); System.arraycopy(f.get(i), 1, at, i * 20, 20); }
        for (int i = 0; i < Math.min(JOINTS, b.size()); i++) System.arraycopy(b.get(i), 1, pivot, i * 3, 3);
    }

    /** A rotation Rz * Ry * Rx, as the game turns its model parts. */
    static void turn(float[] m, int o, float x, float y, float z) {
        float a = cos(x), b = sin(x), c = cos(y), d = sin(y), e = cos(z), f = sin(z);
        m[o] = e * c; m[o + 1] = e * d * b - f * a; m[o + 2] = e * d * a + f * b; m[o + 4] = f * c; m[o + 5] = f * d * b + e * a; m[o + 6] = f * d * a - e * b; m[o + 8] = -d; m[o + 9] = c * b; m[o + 10] = c * a;
    }

    /** Joint j: what was modelled round the place rx, ry, rz now hangs at x, y, z, turned. */
    static void set(int j, float rx, float ry, float rz, float x, float y, float z, float ax, float ay, float az) {
        int o = j * 12; turn(AT, o, ax, ay, az);
        AT[o + 3] = x - AT[o] * rx - AT[o + 1] * ry - AT[o + 2] * rz; AT[o + 7] = y - AT[o + 4] * rx - AT[o + 5] * ry - AT[o + 6] * rz; AT[o + 11] = z - AT[o + 8] * rx - AT[o + 9] * ry - AT[o + 10] * rz;
    }

    /** Joint j hangs on joint {@code on}, turned round its own pivot. */
    void hang(int j, int on, float ax, float ay, float az) {
        float px = pivot[j * 3], py = pivot[j * 3 + 1], pz = pivot[j * 3 + 2]; int o = j * 12, q = on * 12; turn(L, 0, ax, ay, az);
        for (int r = 0; r < 12; r += 4) L[r + 3] = pivot[j * 3 + r / 4] - L[r] * px - L[r + 1] * py - L[r + 2] * pz;
        for (int r = 0; r < 12; r += 4) for (int c = 0; c < 4; c++) AT[o + r + c] = AT[q + r] * L[c] + AT[q + r + 1] * L[4 + c] + AT[q + r + 2] * L[8 + c] + (c == 3 ? AT[q + r + 3] : 0);
    }

    /** All of it ({@code only} -1), or what hangs on one joint, or everything on the joint {@code all} (crowns). Heights in blocks: only what lies between {@code from} and {@code to}. In the frame of the spells: x ahead, y up, z to the right. */
    void draw(MagicMesh m, int sheet, int only, int all, float from, float to, float beat, float glow, int deep) {
        for (int i = 0; i < faces; i++) {
            if (only >= 0 && joint[i] != only) continue;
            int o = (all >= 0 ? all : joint[i]) * 12; boolean seen = false;
            for (int k = 0; k < 4; k++) {
                int v = i * 20 + k * 5; float a = at[v], b = at[v + 1], d = at[v + 2], y = (AT[o + 4] * a + AT[o + 5] * b + AT[o + 6] * d + AT[o + 7]) / 16;
                Q[k * 5] = (AT[o + 8] * a + AT[o + 9] * b + AT[o + 10] * d + AT[o + 11]) / 16; Q[k * 5 + 1] = y; Q[k * 5 + 2] = -(AT[o] * a + AT[o + 1] * b + AT[o + 2] * d + AT[o + 3]) / 16; Q[k * 5 + 3] = at[v + 3]; Q[k * 5 + 4] = at[v + 4];
                W[k] = clamp((to - y) / 0.3f) * clamp((y - from) / 0.3f); seen |= W[k] > 0.1f;
            }
            if (!seen) continue;
            float ax = Q[5] - Q[0], ay = Q[6] - Q[1], az = Q[7] - Q[2], bx = Q[10] - Q[0], by = Q[11] - Q[1], bz = Q[12] - Q[2], dx = Q[15] - Q[0], dy = Q[16] - Q[1], dz = Q[17] - Q[2];
            float nx = ay * bz - az * by + by * dz - bz * dy, ny = az * bx - ax * bz + bz * dx - bx * dz, nz = ax * by - ay * bx + bx * dy - by * dx, vx = m.eye(0) - (Q[0] + Q[10]) / 2, vy = m.eye(1) - (Q[1] + Q[11]) / 2, vz = m.eye(2) - (Q[2] + Q[12]) / 2;
            float look = (nx * vx + ny * vy + nz * vz) / Math.max(1e-9f, len(nx, ny, nz) * len(vx, vy, vz)); if (look < -0.02f) continue;       // the far side of a body is not drawn
            float edge = 1 - Math.abs(look); edge *= edge;
            for (int k = 0; k < 4; k++) C[k] = alpha(blend(blend(deep, 0xFFFFFFFF, clamp(glow * (0.62f + 0.30f * (0.5f + 0.5f * sin(Q[k * 5 + 1] * 5 - beat))))), 0xFFFFFFFF, edge), W[k]);
            m.face(sheet, false, Q, C);
        }
    }
    private static float len(float a, float b, float c) { return (float) Math.sqrt(a * a + b * b + c * c); }
}
