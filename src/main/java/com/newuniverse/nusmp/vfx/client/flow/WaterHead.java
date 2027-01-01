package com.newuniverse.nusmp.vfx.client.flow;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** A head of running water with a jaw, modelled in Blender: its colour is worked out from how each point is seen, its skin flows. Read once; nothing is allocated while it is drawn. */
final class WaterHead {
    private static final float[] Q = new float[20], N = new float[12];
    private static final int[] C = new int[4];
    private static final float[] EYE = new float[6];
    private static final int[] seen = new int[2];
    private final float[] at; private final int[] joint, kind; private final int faces; private float px, py, pz, nod, open, roll;

    WaterHead(String name) {
        List<float[]> f = new ArrayList<>();
        try (InputStream in = WaterHead.class.getResourceAsStream("/assets/anime_multiverse/paint_figures/" + name + ".txt")) {
            for (String row : new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)).lines().toList()) {
                String[] s = row.split(" "); if (s[0].equals("b")) { if (s[1].equals("jaw")) { px = Float.parseFloat(s[3]); py = Float.parseFloat(s[4]); pz = Float.parseFloat(s[5]); } continue; }
                float[] v = new float[s.length - 1]; for (int i = 0; i < v.length; i++) v[i] = Float.parseFloat(s[i + 1]); f.add(v);
            }
        } catch (Exception e) { org.slf4j.LoggerFactory.getLogger(WaterHead.class).warn("water head {} could not be read, it is not drawn", name, e); f.clear(); }
        faces = f.size(); at = new float[faces * 24]; joint = new int[faces]; kind = new int[faces];
        for (int i = 0; i < faces; i++) { joint[i] = (int) f.get(i)[0]; kind[i] = (int) f.get(i)[1]; System.arraycopy(f.get(i), 2, at, i * 24, 24); }
    }

    /** How far the head nods and the jaw hangs open. Call before {@link #draw}. */
    void pose(float nod, float open) { this.nod = nod; this.open = open; }
    /** Turned round its own length (radians). */
    void roll(float roll) { this.roll = roll; }

    /** At x, y, z, {@code size} blocks for a point, turned by {@code yaw} (its front is +z), tipped by {@code tip}. sag 0..1: it loses its form and runs down. time moves the skin. tone is multiplied in. */
    void draw(MagicMesh m, float x, float y, float z, float size, float yaw, float tip, float sag, float time, int tone) {
        if (size < 1e-4f || sag >= 1) return;
        float c = cos(yaw), s = sin(yaw), ct = cos(tip + nod), st = sin(tip + nod), co = cos(open), so = sin(open), cr = cos(roll), sr = sin(roll);
        for (int i = 0; i < 6; i++) EYE[i] = 0; seen[0] = seen[1] = 0;
        for (int i = 0; i < faces; i++) {
            int o = i * 24, w = kind[i];
            for (int k = 0; k < 4; k++) {
                int v = o + k * 6; float a = at[v], b = at[v + 1], d = at[v + 2], n = at[v + 3], p = at[v + 4], q = at[v + 5];
                float ripple = w == 0 ? 0.55f * sin(d * 0.35f + time * 0.55f + a * 0.2f) + 0.35f * sin(b * 0.5f - time * 0.7f) : w == 1 ? 0.25f * sin(d * 0.35f + time * 0.55f) : 0;
                a += n * ripple; b += p * ripple; d += q * ripple;
                if (joint[i] == 1) { float B = b - py, D = d - pz; b = py + B * co - D * so; d = pz + B * so + D * co; float P = p; p = P * co - q * so; q = P * so + q * co; }
                if (sag > 0) { float run = sag * sag * 24; b = b * (1 - 0.75f * sag) - run; a *= 1 + 0.5f * sag; }
                if (roll != 0) { float A = a, P = n; a = A * cr - b * sr; b = A * sr + b * cr; n = P * cr - p * sr; p = P * sr + p * cr; }
                float Y = b * ct - d * st, Z = b * st + d * ct, ny = p * ct - q * st, nz = p * st + q * ct;
                Q[k * 5] = x + (a * c + Z * s) * size; Q[k * 5 + 1] = y + Y * size; Q[k * 5 + 2] = z + (-a * s + Z * c) * size; N[k * 3] = n * c + nz * s; N[k * 3 + 1] = ny; N[k * 3 + 2] = -n * s + nz * c;
            }
            for (int k = 0; k < 4; k++) {
                int e = k * 5, n = k * 3; if (w == 2 || w == 3) { C[k] = w == 2 ? 0xFFF0FFFF : 0xFF020A28; Q[e + 3] = Q[e + 4] = 0.4f; if (w == 2) { int side = at[o] < 0 ? 0 : 3; EYE[side] += Q[e]; EYE[side + 1] += Q[e + 1]; EYE[side + 2] += Q[e + 2]; seen[side / 3]++; } continue; }
                WaterSpells.look(m, Q[e], Q[e + 1], Q[e + 2], N[n], N[n + 1], N[n + 2], w == 4 ? 0.85f : w == 1 ? 0.30f : spray(at[o + k * 6 + 1], at[o + k * 6 + 2], joint[i] == 1), (at[o + k * 6 + 2] * 0.16f + at[o + k * 6 + 1] * 0.10f) + time * 0.45f); Q[e + 3] = WaterSpells.AU; Q[e + 4] = WaterSpells.AV; C[k] = tone == -1 ? WaterSpells.shade(1) : mul(WaterSpells.shade(1), tone);
            }
            m.face(w == 2 || w == 3 ? MOON : WaterSpells.KIT, false, Q, C);
        }
        for (int i = 0; i < 2; i++) if (seen[i] > 0) { float X = EYE[i * 3] / seen[i], Y = EYE[i * 3 + 1] / seen[i], Z = EYE[i * 3 + 2] / seen[i], a = m.eye(0) - X, b = m.eye(1) - Y, d = m.eye(2) - Z, l = 2.5f * size / Math.max(1e-3f, WaterSpells.len(a, b, d)); m.sprite(SOFT, true, X + a * l, Y + b * l, Z + d * l, size * 11, 0, 0xB06FD8FF); m.sprite(SOFT, true, X + a * l, Y + b * l, Z + d * l, size * 5, 0, 0xD0F0FFFF); }
    }
    /** White water where it breaks: along the jaws and on top of the crest (y, z in points of the model). */
    private static float spray(float y, float z, boolean jaw) { float a = jaw ? 1 - Math.abs(y + 12.5f) / 2.5f : 1 - Math.abs(y + 8.5f) / 2.6f; return Math.max(z > 6 ? 0.62f * Math.max(0, a) : 0, 0.45f * Math.min(1, Math.max(0, (y - 17) / 9))); }
    private static int mul(int a, int b) { return 0xFF000000 | (a >> 16 & 255) * (b >> 16 & 255) / 255 << 16 | (a >> 8 & 255) * (b >> 8 & 255) / 255 << 8 | (a & 255) * (b & 255) / 255; }
}
