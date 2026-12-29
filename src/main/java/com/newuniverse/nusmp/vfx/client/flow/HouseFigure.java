package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** A jointed figure like {@link PaintFigure} whose parts can also stand away from their place and turn there on their own: a house that takes itself apart and puts itself together. Render thread only, nothing is allocated while it is drawn. */
final class HouseFigure {
    private static final int JOINTS = 20;
    private static final float[] Q = new float[20], M = new float[JOINTS * 12], L = new float[12], S = new float[12]; private static final int[] C = new int[4];
    /** For every joint: its turn (goes on to what hangs on it); then only its own: how far it stands off (pixels), its own turn round its own middle, its size (0 = not there). */
    static final float[] RX = new float[JOINTS], RY = new float[JOINTS], RZ = new float[JOINTS], OX = new float[JOINTS], OY = new float[JOINTS], OZ = new float[JOINTS], SX = new float[JOINTS], SY = new float[JOINTS], SZ = new float[JOINTS], K = new float[JOINTS];
    final int faces, joints; private final float[] at, pivot, mid; private final int[] joint, parent; private final int sheet;
    HouseFigure(String name, int sheet) {
        this.sheet = sheet; List<float[]> f = new ArrayList<>(), b = new ArrayList<>();
        try (InputStream in = HouseFigure.class.getResourceAsStream("/assets/anime_multiverse/paint_figures/" + name + ".txt")) {
            for (String row : new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)).lines().toList()) { String[] s = row.split(" "); boolean bone = s[0].equals("b"); int skip = bone ? 2 : 1; float[] v = new float[s.length - skip]; for (int i = 0; i < v.length; i++) v[i] = Float.parseFloat(s[i + skip]); (bone ? b : f).add(v); }
        } catch (Exception e) { org.slf4j.LoggerFactory.getLogger(HouseFigure.class).warn("figure {} could not be read, it is not drawn", name, e); f.clear(); }
        faces = f.size(); joints = Math.min(JOINTS, b.size()); at = new float[faces * 20]; joint = new int[faces]; parent = new int[joints]; pivot = new float[joints * 3]; mid = new float[joints * 3]; int[] n = new int[joints];
        for (int i = 0; i < joints; i++) { parent[i] = (int) b.get(i)[0]; System.arraycopy(b.get(i), 1, pivot, i * 3, 3); }
        for (int i = 0; i < faces; i++) { int j = joint[i] = (int) f.get(i)[0]; System.arraycopy(f.get(i), 1, at, i * 20, 20); for (int k = 0; k < 4; k++) { n[j]++; for (int c = 0; c < 3; c++) mid[j * 3 + c] += at[i * 20 + k * 5 + c]; } }
        for (int j = 0; j < joints; j++) for (int c = 0; c < 3; c++) mid[j * 3 + c] /= Math.max(1, n[j]);
    }
    static void rest() { for (int i = 0; i < JOINTS; i++) { RX[i] = RY[i] = RZ[i] = OX[i] = OY[i] = OZ[i] = SX[i] = SY[i] = SZ[i] = 0; K[i] = 1; } }
    static void bend(int j, float x, float y, float z) { RX[j] = x; RY[j] = y; RZ[j] = z; }
    private static void turn(float[] m, float x, float y, float z) { float a = cos(x), b = sin(x), c = cos(y), d = sin(y), e = cos(z), f = sin(z); m[0] = e * c; m[1] = e * d * b - f * a; m[2] = e * d * a + f * b; m[4] = f * c; m[5] = f * d * b + e * a; m[6] = f * d * a - e * b; m[8] = -d; m[9] = c * b; m[10] = c * a; }
    private void about(float x, float y, float z) { for (int r = 0; r < 3; r++) L[r * 4 + 3] = (r == 0 ? x : r == 1 ? y : z) - L[r * 4] * x - L[r * 4 + 1] * y - L[r * 4 + 2] * z; }
    /** Its zero stands at x, y, z; {@code size} blocks a pixel. First rolled round its own front, then tipped, then turned (its front is +z; yaw 1.57 looks along +x). {@code floor}: what lies lower than this (blocks, world) is not drawn. */
    void draw(MagicMesh m, float x, float y, float z, float size, float yaw, float tip, float roll, float floor, int tone) {
        for (int j = 0; j < joints; j++) {
            int o = j * 12, p = j * 3; turn(L, RX[j], RY[j], RZ[j]); about(pivot[p], pivot[p + 1], pivot[p + 2]);
            if (parent[j] < 0) { System.arraycopy(L, 0, M, o, 12); continue; }
            int q = parent[j] * 12; for (int r = 0; r < 12; r += 4) for (int c = 0; c < 4; c++) M[o + r + c] = M[q + r] * L[c] + M[q + r + 1] * L[4 + c] + M[q + r + 2] * L[8 + c] + (c == 3 ? M[q + r + 3] : 0);
        }
        float cy = cos(yaw), sy = sin(yaw), ct = cos(tip), st = sin(tip), cr = cos(roll), sr = sin(roll); int now = -1;
        for (int i = 0; i < faces; i++) {
            int j = joint[i], o = j * 12, p = j * 3; if (K[j] < 0.02f) continue; if (now != j) { now = j; turn(S, SX[j], SY[j], SZ[j]); } boolean seen = false; boolean own = SX[j] != 0 || SY[j] != 0 || SZ[j] != 0 || K[j] != 1;
            for (int k = 0; k < 4; k++) {
                int v = i * 20 + k * 5; float a = at[v], b = at[v + 1], d = at[v + 2];
                if (own) { float e = (a - mid[p]) * K[j], f = (b - mid[p + 1]) * K[j], g = (d - mid[p + 2]) * K[j]; a = mid[p] + S[0] * e + S[1] * f + S[2] * g; b = mid[p + 1] + S[4] * e + S[5] * f + S[6] * g; d = mid[p + 2] + S[8] * e + S[9] * f + S[10] * g; }
                float X = (M[o] * a + M[o + 1] * b + M[o + 2] * d + M[o + 3] + OX[j]) * size, Y = (M[o + 4] * a + M[o + 5] * b + M[o + 6] * d + M[o + 7] + OY[j]) * size, Z = (M[o + 8] * a + M[o + 9] * b + M[o + 10] * d + M[o + 11] + OZ[j]) * size;
                float X1 = X * cr - Y * sr, Y1 = X * sr + Y * cr, Y2 = Y1 * ct - Z * st, Z2 = Y1 * st + Z * ct, h = y + Y2; seen |= h > floor;
                Q[k * 5] = x + X1 * cy + Z2 * sy; Q[k * 5 + 1] = Math.max(floor, h); Q[k * 5 + 2] = z - X1 * sy + Z2 * cy; Q[k * 5 + 3] = at[v + 3]; Q[k * 5 + 4] = at[v + 4]; C[k] = tone;
            }
            if (seen) m.face(sheet, false, Q, C);
        }
    }
    /** One loose piece with its middle at x, y, z. */
    void piece(MagicMesh m, int j, float x, float y, float z, float size, float a, float b, float c, float floor) {
        turn(S, a, b, c); for (int i = 0; i < faces; i++) { if (joint[i] != j) continue; boolean seen = false; for (int k = 0; k < 4; k++) { int v = i * 20 + k * 5, p = j * 3; float e = (at[v] - mid[p]) * size, f = (at[v + 1] - mid[p + 1]) * size, g = (at[v + 2] - mid[p + 2]) * size, h = y + S[4] * e + S[5] * f + S[6] * g; seen |= h > floor; Q[k * 5] = x + S[0] * e + S[1] * f + S[2] * g; Q[k * 5 + 1] = Math.max(h, floor); Q[k * 5 + 2] = z + S[8] * e + S[9] * f + S[10] * g; Q[k * 5 + 3] = at[v + 3]; Q[k * 5 + 4] = at[v + 4]; C[k] = -1; } if (seen) m.face(sheet, false, Q, C); }
    }
    /** Where a joint's own middle was when it was last drawn with the same poses (figure pixels, not turned): for smoke, fists, beams. Call after {@link #draw}. */
    static void spot(HouseFigure f, int j, float a, float b, float c, float[] out) { int o = j * 12; for (int r = 0; r < 3; r++) out[r] = M[o + r * 4] * a + M[o + r * 4 + 1] * b + M[o + r * 4 + 2] * c + M[o + r * 4 + 3]; }
}
