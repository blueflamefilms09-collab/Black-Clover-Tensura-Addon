package com.newuniverse.nusmp.vfx.client.flow;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** A jointed figure of Painting Magic, modelled in Blender ({@code tools/blender/painting_spells.py}), read once. Render thread only; nothing is allocated while it is drawn. */
final class PaintFigure {
    static final PaintFigure WAR_GOD = new PaintFigure("wargod"), CLOUD_GOD = new PaintFigure("cloudgod"), FIST = new PaintFigure("earthfist"), RUBBLE = new PaintFigure("rubble"), SWORD = new PaintFigure("lightsword"),
        NECK = new PaintFigure("lindneck", KIT_PAINTING_TWO), COIL = new PaintFigure("lindcoil", KIT_PAINTING_TWO), VOUIVRE = new PaintFigure("vouivre", KIT_PAINTING_TWO), EARTH_GIANT = new PaintFigure("earthgiant", KIT_PAINTING_TWO),
        SWELL = new PaintFigure("swell", KIT_PAINTING_TWO), RIDER = new PaintFigure("rider", KIT_PAINTING_TWO), SIREN = new PaintFigure("siren", KIT_PAINTING_TWO), HALL = new PaintFigure("hall", KIT_PAINTING_TWO), MAIDEN = new PaintFigure("maiden", KIT_PAINTING_TWO);
    private static final float[] Q = new float[20];
    private static final int[] C = new int[4];
    private static final int JOINTS = 16;
    /** 3 x 4 for each joint. */
    private static final float[] M = new float[JOINTS * 12], L = new float[12];
    private static final float[] RX = new float[JOINTS], RY = new float[JOINTS], RZ = new float[JOINTS];

    final int faces, joints;
    private final float[] at, pivot;
    private final int[] joint, parent;

    private final int sheet;

    private PaintFigure(String name) { this(name, KIT_PAINTING); }
    private PaintFigure(String name, int sheet) {
        this.sheet = sheet;
        List<float[]> f = new ArrayList<>(), b = new ArrayList<>();
        try (InputStream in = PaintFigure.class.getResourceAsStream("/assets/anime_multiverse/paint_figures/" + name + ".txt")) {
            for (String row : new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)).lines().toList()) {
                String[] s = row.split(" "); boolean bone = s[0].equals("b"); int skip = bone ? 2 : 1; float[] v = new float[s.length - skip];
                for (int i = 0; i < v.length; i++) v[i] = Float.parseFloat(s[i + skip]);
                (bone ? b : f).add(v);
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(PaintFigure.class).warn("painted figure {} could not be read, it is not drawn", name, e);
            f.clear();
        }
        faces = f.size(); joints = Math.min(JOINTS, b.size()); at = new float[faces * 20]; joint = new int[faces]; parent = new int[joints]; pivot = new float[joints * 3];
        for (int i = 0; i < faces; i++) { joint[i] = (int) f.get(i)[0]; System.arraycopy(f.get(i), 1, at, i * 20, 20); }
        for (int i = 0; i < joints; i++) { parent[i] = (int) b.get(i)[0]; System.arraycopy(b.get(i), 1, pivot, i * 3, 3); }
    }

    /** Every joint straight again. Call before {@link #bend}. */
    static void rest() { for (int i = 0; i < JOINTS; i++) RX[i] = RY[i] = RZ[i] = 0; }
    static void bend(int joint, float x, float y, float z) { RX[joint] = x; RY[joint] = y; RZ[joint] = z; }

    private static void turn(float[] m, int o, float x, float y, float z) {      // Rz * Ry * Rx
        float a = cos(x), b = sin(x), c = cos(y), d = sin(y), e = cos(z), f = sin(z);
        m[o] = e * c; m[o + 1] = e * d * b - f * a; m[o + 2] = e * d * a + f * b; m[o + 4] = f * c; m[o + 5] = f * d * b + e * a; m[o + 6] = f * d * a - e * b; m[o + 8] = -d; m[o + 9] = c * b; m[o + 10] = c * a;
    }

    /**
     * Draws it with its foot at x, y, z, {@code size} blocks for a pixel, turned by {@code yaw} (its front is +z), then tipped by {@code tip} round x.
     * {@code from} .. {@code to}: only what lies between these heights (blocks over y) is painted; the edge frays over {@code soft} blocks. {@code tone} is multiplied in.
     */
    void draw(MagicMesh m, float x, float y, float z, float size, float yaw, float tip, float from, float to, float soft, int tone) {
        for (int j = 0; j < joints; j++) {
            int o = j * 12, p = j * 3; float px = pivot[p], py = pivot[p + 1], pz = pivot[p + 2];
            turn(L, 0, RX[j], RY[j], RZ[j]);
            for (int r = 0; r < 12; r += 4) L[r + 3] = pivot[p + r / 4] - L[r] * px - L[r + 1] * py - L[r + 2] * pz;
            if (parent[j] < 0) { System.arraycopy(L, 0, M, o, 12); continue; }
            int q = parent[j] * 12;
            for (int r = 0; r < 12; r += 4) for (int c = 0; c < 4; c++) M[o + r + c] = M[q + r] * L[c] + M[q + r + 1] * L[4 + c] + M[q + r + 2] * L[8 + c] + (c == 3 ? M[q + r + 3] : 0);
        }
        float c = cos(yaw), s = sin(yaw), ct = cos(tip), st = sin(tip);
        for (int i = 0; i < faces; i++) {
            int o = joint[i] * 12; boolean seen = false;
            for (int k = 0; k < 4; k++) {
                int v = i * 20 + k * 5; float a = at[v], b = at[v + 1], d = at[v + 2];
                float X = (M[o] * a + M[o + 1] * b + M[o + 2] * d + M[o + 3]) * size, Y = (M[o + 4] * a + M[o + 5] * b + M[o + 6] * d + M[o + 7]) * size, Z = (M[o + 8] * a + M[o + 9] * b + M[o + 10] * d + M[o + 11]) * size;
                float Y2 = Y * ct - Z * st, Z2 = Y * st + Z * ct, left = clamp((to - Y2) / soft) * clamp((Y2 - from) / soft);
                Q[k * 5] = x + X * c + Z2 * s; Q[k * 5 + 1] = y + Y2; Q[k * 5 + 2] = z - X * s + Z2 * c; Q[k * 5 + 3] = at[v + 3]; Q[k * 5 + 4] = at[v + 4];
                C[k] = alpha(tone, left); seen |= left > 0;
            }
            if (seen) m.face(sheet, false, Q, C);
        }
    }
    /** Only what hangs on one joint, turned as {@link #bend} says: a chunk of rubble. */
    void part(MagicMesh m, int only, float x, float y, float z, float size) {
        turn(L, 0, RX[only], RY[only], RZ[only]);
        for (int i = 0; i < faces; i++) {
            if (joint[i] != only) continue;
            for (int k = 0; k < 4; k++) {
                int v = i * 20 + k * 5; float a = at[v] * size, b = at[v + 1] * size, d = at[v + 2] * size;
                Q[k * 5] = x + L[0] * a + L[1] * b + L[2] * d; Q[k * 5 + 1] = y + L[4] * a + L[5] * b + L[6] * d; Q[k * 5 + 2] = z + L[8] * a + L[9] * b + L[10] * d; Q[k * 5 + 3] = at[v + 3]; Q[k * 5 + 4] = at[v + 4]; C[k] = 0xFFFFFFFF;
            }
            m.face(sheet, false, Q, C);
        }
    }
}
