package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Worn pieces of magic modelled in Blender after the anime (tools/blender/magic_wear.py): the forearm fin of Slash Magic, Thunder God's Gloves and Boots.
 * In the frame of the limb: its end at 0, the body up along y, the front along z, outwards = side * x. Read once, nothing is made per frame.
 */
public final class MagicWear {
    private static final MagicWear FIN = new MagicWear("slash_blade", 0, 0, 0);
    static final MagicWear GLOVE = new MagicWear("thunder_glove", 90, 0.13f, 0.32f), BOOT = new MagicWear("thunder_boot", 0, 0.16f, 0.46f);
    private static final int GREEN = 0xFF4DFF5C, BLUE = 0xFF43CBFF, DEEP = 0xFF1466DE, WHITE = 0xFFF8FEFF, ICE_BLUE = 0xFF9DEBFF;

    private final String name;
    private final float tx, tz, room, top;
    float[] at;
    private int[] tone;
    byte[] kind;

    /** degrees: from the outside of the limb round to its front. room: how much wider than modelled it is worn up to the height top, so that the second layer of a skin (a quarter pixel off the limb) stays inside. */
    private MagicWear(String name, float degrees, float room, float top) { this.name = name; this.room = room; this.top = top; tx = (float) Math.cos(Math.toRadians(degrees)); tz = (float) Math.sin(Math.toRadians(degrees)); }

    void read() {
        float[] p = new float[0]; int[] c = new int[0]; byte[] k = new byte[0];
        try (InputStream in = MagicWear.class.getResourceAsStream("/assets/anime_multiverse/magic_wear/" + name + ".txt")) {
            String[] rows = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)).lines().toArray(String[]::new);
            p = new float[rows.length * 12]; c = new int[rows.length * 4]; k = new byte[rows.length];
            for (int i = 0; i < rows.length; i++) {
                String[] s = rows[i].split(" "); k[i] = (byte) s[0].charAt(0);
                for (int v = 0; v < 4; v++) {
                    float x = Float.parseFloat(s[1 + v * 4]), z = Float.parseFloat(s[3 + v * 4]); boolean turn = k[i] == 'L' || k[i] == 'V';
                    p[i * 12 + v * 3] = turn ? x * tx - z * tz : x; p[i * 12 + v * 3 + 1] = Float.parseFloat(s[2 + v * 4]); p[i * 12 + v * 3 + 2] = turn ? x * tz + z * tx : z; c[i * 4 + v] = 0xFF000000 | Integer.parseInt(s[4 + v * 4], 16);
                }
            }
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(MagicWear.class).warn("worn magic {} could not be read, it is not drawn", name, e);
            p = new float[0]; c = new int[0]; k = new byte[0];
        }
        tone = c; kind = k; fit(p); at = p;
    }

    private void fit(float[] p) {
        for (int i = 0; room > 0 && i < p.length; i += 3) {
            float y = p[i + 1], f = room * smooth((y + 0.04f) / 0.06f) * (1 - smooth((y - top) / 0.1f)); p[i] *= 1 + f;
            if (this != BOOT) { p[i + 2] *= 1 + f; continue; }
            p[i + 2] *= 1 + f * smooth((y - 0.08f) / 0.04f);                                                      // the toe keeps its length
            if (p[i] < -0.12f) p[i + 2] *= 0.985f;                                                                // two boots side by side never lie in one plane
            if (y < 0.03f) p[i + 1] = y - 0.024f;                                                                 // the sole goes under the sole of the shoe
        }
    }

    /** Forearm Blades: a green scythe slides out along the outside of each forearm, sharp on its front; a gleam runs down it. */
    public static void fin(MagicMesh m, float t, float dur, int side) {
        float left = 1 - smooth((t - dur + 8) / 8); if (left < 0.03f) return;
        MagicWear f = FIN; if (f.at == null) f.read();
        float grow = ease(t / 7f) * (0.35f + 0.65f * left), run = 0.75f - frac(t * 0.022f + (side > 0 ? 0.3f : 0)) * 1.8f;
        for (int i = 0; i < f.kind.length; i++) {
            for (int w = 0; w < 4; w++) {
                int v = w < 2 ? w : 5 - w; float x = f.at[i * 12 + v * 3], y = f.at[i * 12 + v * 3 + 1], z = f.at[i * 12 + v * 3 + 2];       // the corners go round the face, a net wants two rows
                int c = blend(f.tone[i * 4 + v], 0xFFFFFFFF, 0.6f * clamp(1 - Math.abs(y - run) * 9));
                m.node(x * side, 0.58f + (y - 0.58f) * grow, z * grow, 0.5f, 0.5f, alpha(c, left));
            }
            m.net(MOON, false, 2);
        }
        m.light(side * 0.17f, 0.10f, 0.06f, 0.36f, GREEN, 0.30f * left * (0.85f + 0.15f * sin(t * 0.35f)));
    }

    public static void glove(MagicMesh m, float t, float dur, int side) { thunder(m, GLOVE, t, dur, side); }
    public static void boot(MagicMesh m, float t, float dur, int side) { thunder(m, BOOT, t, dur, side); }

    /** A body of lightning: white hot where it faces you, electric blue where it turns away, never still, with bolts that run down it into every claw. */
    private static void thunder(MagicMesh m, MagicWear p, float t, float dur, int side) {
        float on = smooth((t + 1) / 4) * (1 - smooth((t - dur + 6) / 6)); if (on < 0.03f) return;
        if (p.at == null) p.read();
        int beat = (int) (t / 2), slow = (int) (t / 3); float flash = rnd(beat, 9) > 0.86f ? 0.5f : 0;
        for (int i = 0; i < p.kind.length; i++) {
            int o = i * 12; if (p.kind[i] != 'L') continue;
            float ax = p.at[o + 6] - p.at[o], ay = p.at[o + 7] - p.at[o + 1], az = p.at[o + 8] - p.at[o + 2], bx = p.at[o + 9] - p.at[o + 3], by = p.at[o + 10] - p.at[o + 4], bz = p.at[o + 11] - p.at[o + 5];
            float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = Math.max(1e-7f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz));
            float cx = (p.at[o] + p.at[o + 6]) / 2, cy = (p.at[o + 1] + p.at[o + 7]) / 2, cz = (p.at[o + 2] + p.at[o + 8]) / 2, ex = m.eye(0) * side - cx, ey = m.eye(1) - cy, ez = m.eye(2) - cz;
            float face = (nx * ex + ny * ey + nz * ez) / (l * Math.max(1e-4f, (float) Math.sqrt(ex * ex + ey * ey + ez * ez))); if (face < -0.02f) continue;       // the far side is not drawn: light does not stack up
            for (int w = 0; w < 4; w++) {
                int v = w < 2 ? w : 5 - w; float x = p.at[o + v * 3], y = p.at[o + v * 3 + 1], z = p.at[o + v * 3 + 2];
                float wave = Math.abs(sin(y * 21 + x * 13 - z * 15 + t * 0.6f + 2.6f * sin(z * 17 + x * 11 - y * 6 - t * 0.27f))), hot = clamp(0.16f + face * 0.30f + 0.72f * wave * wave * wave + flash);              // white hot currents run through blue
                int c = hot < 0.5f ? blend(DEEP, BLUE, hot * 2) : hot < 0.72f ? blend(BLUE, ICE_BLUE, (hot - 0.5f) * 4.5f) : blend(ICE_BLUE, WHITE, (hot - 0.72f) * 5);
                float shake = 0.006f * (rnd(beat * 13 + (int) (x * 400) + (int) (y * 900), 3) - 0.5f) * 2;                                                                                  // the rim trembles
                m.node((x + shake) * side, y + shake, z - shake, 0.5f, 0.5f, alpha(c, on * (0.66f + 0.32f * hot)));
            }
            m.net(SOFT, false, 2);
        }
        for (int i = 0; i < p.kind.length; i++) {
            if (p.kind[i] != 'V') continue;
            int o = i * 12, s = slow * 7 + i * 31 + (side > 0 ? 900 : 0); float w = (p.tone[i * 4] & 0xFFFFFF) / 100f; if (rnd(s, 6) < 0.22f) continue;
            int n = m.some(9, 4);
            for (int layer = 0; layer < 3; layer++) {                                                                    // blue halo, blue line, white core
                for (int j = 0; j <= n; j++) {
                    float g = 3f * j / n; int a = Math.min(2, (int) g); float u = g - a, q = j == 0 || j == n ? 0 : 0.030f; int k = o + a * 3;
                    m.point((mix(p.at[k], p.at[k + 3], u) + (rnd(j, s) - 0.5f) * 2 * q) * side, mix(p.at[k + 1], p.at[k + 4], u) + (rnd(j, s + 1) - 0.5f) * q, mix(p.at[k + 2], p.at[k + 5], u) + (rnd(j, s + 2) - 0.5f) * 2 * q, w * (layer == 0 ? 0.050f : layer == 1 ? 0.013f : 0.006f) * (0.7f + 0.6f * rnd(j, s + 4)), alpha(layer == 2 ? 0xFFFFFFFF : layer == 1 ? DEEP : BLUE, on * (layer == 0 ? 0.40f : 1)));
                }
                m.ribbon(SOFT, layer == 0, 0, 0.5f);
            }
        }
        for (int i = 0, n = m.some(4, 1), rows = p.kind.length; i < n; i++) {                                            // sparks that jump off the surface and are gone
            float b = t / 4f + i * 0.31f; int s = (int) b * 11 + i * 17 + (side > 0 ? 500 : 0), o = (int) (rnd(s, 1) * (rows - 1)) * 12; float x = p.at[o], y = p.at[o + 1], z = p.at[o + 2], l = Math.max(0.05f, (float) Math.sqrt(x * x + z * z)), f = frac(b), r = 0.07f + 0.10f * rnd(s, 2);
            FlowSolids.arc(m, x * side, y, z, (x + x / l * r) * side, y + (rnd(s, 3) - 0.3f) * 0.22f, z + z / l * r, 5, 0.035f, 0.0055f, s, clamp(f * 5), on * clamp(3 - f * 3.2f), DEEP, BLUE, WHITE);
        }
        m.light(0, p == BOOT ? 0.24f : 0.16f, 0, 0.36f, BLUE, (0.26f + 0.2f * flash) * on);
    }
}
