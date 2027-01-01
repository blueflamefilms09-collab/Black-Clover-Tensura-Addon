package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Briar done with Eye: thorny stems break out of the ground round the field, in the middle grows a bud; its petals fold back and an eye looks out. Its look goes round over the field, the eyes on the stems open too; at the end the petals fold round the eye again. */
final class WatchingGarden {
    private static final int WHITE = 0xFFFFF4E4, AMBER = 0xFFFFB02E, ROSE = 0xFFFF4A7A, WINE = 0xFF8E1440, VIOLET = 0xFFB46CFF, LEAFY = 0xFF6FCB4E, STEM = 0xFF3F7A3A, DARK = 0xFF0F2618, NIGHT = 0xFF0C1610;
    private static final float R = 4.4f, EYE_Y = 3.15f, ER = 1.2f;

    private static final int VINES = 8;

    static void draw(MagicMesh m, float t) {
        float end = smooth((t - 46) / 12);
        if (t < 0 || end >= 1) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, R * 1.35f, 0, alpha(NIGHT, 0.75f * smooth(t / 6) * (1 - end)));
        m.sigil(SIGIL_THORN, 0, 0.06f, 0, 0, 1, 0, R * 1.05f, t * 0.005f, 0.03f, clamp(t / 10), smooth((t - 45) / 12), alpha(LEAFY, 0.62f), alpha(ROSE, 0.75f));
        for (int i = 0; i < VINES; i++) vine(m, t, i, end);
        for (int i = 0; i < 3; i++) stalk(m, t, i, end);
        flower(m, t, end);
        look(m, t);
        dust(m, t, end);
    }

    /** Where the eye looks: it searches the field to both sides of whoever watches it, and stops at each hit. */
    private static float way(MagicMesh m, float t) { return (float) Math.atan2(m.eye(2), m.eye(0)) - 0.1f - 0.75f * smooth((t - 12) / 7) + 1.35f * smooth((t - 22) / 6) - 0.5f * smooth((t - 29) / 3); }

    /** One stem of the hedge: out of the ground on the rim, up in a bow, the tip rolled in like a young fern, an eye on every second one. At the last hit it whips inward. */
    private static void vine(MagicMesh m, float t, int i, float end) {
        float grow = ease((t - 0.5f - 0.4f * i) / 10) * (1 - 0.98f * smooth((t - 45 - 0.4f * i) / 9)), a = TAU * (i + 0.35f * rnd(i, 4)) / VINES + 0.62f, high = 3.3f + 1.7f * rnd(i, 1), lash = span(t, 28.5f, 32, 33, 40), sway = sin(t * 0.13f + i * 1.9f);
        if (grow < 0.04f) return;
        int n = 14; float side = i % 2 == 0 ? 1 : -1, roll = 4.2f + 1.6f * rnd(i, 2), lean = 1.15f + 0.35f * rnd(i, 3);
        float r = R * (0.80f + 0.2f * rnd(i, 5)), y = -0.15f, ang = lean, b = a, step = high * 1.45f * grow / (n - 1);     // it is laid piece by piece: the angle it climbs at grows slowly, then rolls up
        for (int q = 0; q < n; q++) {
            float f = q / (n - 1f), s = step * (1.25f - 0.75f * f);
            X[q] = cos(b) * r; Y[q] = Math.max(q == 0 ? -0.2f : 0.12f, y); Z[q] = sin(b) * r; W[q] = 0.19f * (1 - 0.74f * f) * Math.min(1, grow * 2);
            r += cos(ang) * s; y += sin(ang) * s; b += side * 0.05f * (0.7f * sin(f * 5 + i) + sway * 0.5f * f);
            ang = lean + (0.75f * f + roll * f * f * f) * (1 - 0.62f * lash) + 1.35f * lash * (float) Math.sqrt(f) + 0.12f * sway * f;
        }
        float tx = X[n - 1], ty = Y[n - 1], tz = Z[n - 1], hx = X[n - 2], hy = Y[n - 2], hz = Z[n - 2];
        for (int q = 1; q < n - 3; q += 10 / m.some(10, 2)) {                                         // thorns, first: the stem uses the same points
            float g = q * 2.4f + i, dx = X[q + 1] - X[q - 1], dy = Y[q + 1] - Y[q - 1], dz = Z[q + 1] - Z[q - 1], ux = cos(b + 1.57f) * cos(g) - cos(b) * sin(g) * 0.8f, uy = 0.65f * sin(g), uz = sin(b + 1.57f) * cos(g) - sin(b) * sin(g) * 0.8f, k = (ux * dx + uy * dy + uz * dz) / Math.max(1e-4f, dx * dx + dy * dy + dz * dz);
            ux -= dx * k; uy -= dy * k; uz -= dz * k; float l = Math.max(0.05f, len(ux, uy, uz)), s = (0.30f - 0.12f * q / n) * Math.min(1, grow * 1.4f), w = W[q] * 0.7f;
            ux /= l; uy /= l; uz /= l; thorn(m, X[q] + ux * w, Y[q] + uy * w, Z[q] + uz * w, ux * s + dx * 0.25f, uy * s + dy * 0.25f, uz * s + dz * 0.25f, 0.055f, 0xFF5A1430, 0xFFE8A0A0);
        }
        stem(m, n, 5, DARK, STEM, LEAFY, 0.45f * (1 - end) * (0.5f + 0.5f * span(t, 27, 32, 33, 40)), t);
        for (int q = 3; q < n - 2; q += 3 * (m.some(4, 1) > 1 ? 1 : 2)) {                                       // leaves
            float g = i + q * 1.7f, c = cos(g), s = sin(g), z = 0.55f * Math.min(1, grow * 1.2f);
            for (int k = 0; k <= 3; k++) { float f = k / 3f; m.point(X[q] + c * z * f, Y[q] + z * (0.45f * f - 0.55f * f * f), Z[q] + s * z * f, 0.2f * sin(PI * (0.08f + 0.9f * f)), blend(0xFF2C6A2A, LEAFY, f)); }
            m.blade(LEAF, false, -1, 1, -s, 0.25f, c);
        }
        float open = smooth((t - 13 - i * 0.6f) / 3) * (1 - smooth((t - 42) / 4));
        if (i % 2 == 0 && i < m.some(VINES, 2) && open > 0.02f && grow > 0.6f) {
            m.halo(tx, ty, tz, 0.3f, 0.75f, alpha(ROSE, 0.5f * open));
            eye(m, tx, ty, tz, 0.27f * open, m.eye(0) - tx + 2.5f * sin(t * 0.17f + i), m.eye(1) - ty - 1.5f, m.eye(2) - tz + 2.5f * cos(t * 0.13f + i), 0.35f, AMBER, WINE, 0, t, true);
        }
    }

    /** Three stems wound round each other carry the flower. */
    private static void stalk(MagicMesh m, float t, int i, float end) {
        float grow = ease((t - 1) / 9) * (1 - smooth((t - 47) / 8)), top = (EYE_Y - ER * 0.95f) * grow;
        if (grow < 0.05f) return;
        int n = 9;
        for (int q = 0; q < n; q++) { float f = q / (n - 1f), a = TAU * i / 3 + f * 5.2f, r = 0.62f * (1 - f) * (1 - f) + 0.16f; X[q] = cos(a) * r; Y[q] = -0.1f + (top + 0.1f) * f; Z[q] = sin(a) * r; W[q] = 0.17f - 0.05f * f; }
        for (int q = 1; q < n - 1; q += 2) { float a = TAU * i / 3 + q / (n - 1f) * 5.2f; thorn(m, X[q] + cos(a) * 0.1f, Y[q], Z[q] + sin(a) * 0.1f, cos(a) * 0.26f, 0.12f, sin(a) * 0.26f, 0.05f, 0xFF5A1430, 0xFFE8A0A0); }
        stem(m, n, 5, DARK, STEM, LEAFY, 0.5f * (1 - end), t);
    }

    /** The bud and the eye in it. The petals are laid from the foot of the ball: shut, they bend round it to the top; open, they fall back like those of a rose. */
    private static void flower(MagicMesh m, float t, float end) {
        float grow = ease((t - 4) / 7) * (1 - smooth((t - 48) / 8)), open = smooth((t - 9.5f) / 6) * (1 - smooth((t - 40) / 6)), y0 = EYE_Y - ER * 1.02f - (1 - ease((t - 1) / 9)) * 1.7f, r = ER * grow, foot = y0 + r * 1.02f, cy = foot + 0.68f * r * open, w = way(m, t);
        if (r < 0.05f) return;
        float dx = cos(w), dz = sin(w), dy = -0.12f, wide = clamp(0.5f + 0.35f * sin(t * 0.21f) - 0.6f * span(t, 18, 20, 21, 25) - 0.6f * span(t, 30, 32, 34, 39));
        m.halo(0, cy, 0, 0.9f, 2.9f * grow, alpha(ROSE, 0.45f * open)); m.halo(0, cy, 0, 0.8f, 1.9f * grow, alpha(AMBER, 0.35f * open));
        if (open > 0.02f) {
            eye(m, 0, cy, 0, r * 0.97f, dx, dy, dz, wide, AMBER, WINE, 0.8f, t, false);
            for (int k = 0; k < 7; k++) {                                            // fine red veins that run in from the back of the ball
                float a = TAU * k / 7 + 0.3f; axis(dx, dy, dz);
                for (int q = 0; q <= 4; q++) { float g = 1.75f - 0.19f * q, b = a + 0.16f * sin(q * 2.1f + k), c = sin(g) * r * 0.99f, u = cos(g) * r * 0.99f; m.point(A[0] * u + (A[3] * cos(b) + A[6] * sin(b)) * c, cy + A[1] * u + (A[4] * cos(b) + A[7] * sin(b)) * c, A[2] * u + (A[5] * cos(b) + A[8] * sin(b)) * c, 0.035f * (1 - q / 5f), 0xFFC03048); }
                m.ribbon(RIBBON, false, 1, 0);
            }
        }
        for (int layer = 0; layer < 2; layer++) for (int i = 0; i < 5; i++) {
            float a = TAU * (i + 0.5f * layer) / 5 + 0.3f, o = open * (layer == 0 ? 1 : 0.94f), l = r * (layer == 0 ? 3.0f : 2.75f), k = r * (layer == 0 ? 1.10f : 1.05f), c = cos(a), s = sin(a), wind = 0.05f * sin(t * 0.17f + i * 2 + layer);
            int rows = 8, across = 5;
            for (int pass = 0; pass < (layer == 0 ? m.some(2, 1) : 1); pass++) {
                float x = 0, y = foot - k, g = 0;
                for (int q = 0; q < rows; q++) {
                    float f = q / (rows - 1f), half = r * (layer == 0 ? 0.86f : 0.78f) * (float) Math.pow(sin(PI * (0.06f + 0.90f * f)), 0.8) * (1 - 0.25f * f);
                    float nx = -sin(g), ny = cos(g);                                 // inward side
                    for (int p = 0; p < across; p++) {
                        float v = p / (across - 1f) * 2 - 1, cup = (1 - v * v) * -0.10f * r + (Math.abs(v) > 0.9f ? 0.05f * r * o : 0), out = x + nx * cup * -1, up = y + ny * cup * -1, b = v * half;
                        float shut = Math.max(0.15f, out), t2 = b / Math.max(shut, half * 0.9f), X = cos(a + t2) * out * (1 - o * 0.35f) + (c * out - s * b) * o * 0.35f, Z = sin(a + t2) * out * (1 - o * 0.35f) + (s * out + c * b) * o * 0.35f;
                        if (out < 0.25f * r) { X = c * out - s * b * (out / (0.25f * r)); Z = s * out + c * b * (out / (0.25f * r)); }
                        int base = blend(0xFF3A0A1E, layer == 0 ? 0xFFB01E4E : 0xFFD8406E, clamp(0.15f + 0.8f * f)), col = pass == 0 ? shade(blend(base, 0xFF12060E, 0.55f), blend(base, 0xFFFFC0C8, 0.18f + (Math.abs(v) > 0.9f ? 0.35f : 0)), c * nx * -1, 0.5f + 0.5f * ny, s * nx * -1) : alpha(blend(ROSE, AMBER, f), (0.35f + 0.4f * o) * (1 - end) * (0.3f + 0.7f * f));
                        m.node(X * 1f, up + (pass == 1 ? 0.012f : 0), Z * 1f, pass == 0 ? p * 0.25f : p / (across - 1f), pass == 0 ? f : 1 - f, col);
                    }
                    float d = l / (rows - 1); g = mix(2.95f * (f + 0.04f), (layer == 0 ? 0.52f : 0.85f) * (float) Math.sin(Math.min(1, f * 1.9f) * 1.57f) - (layer == 0 ? 1.35f : 1.2f) * smooth((f - 0.45f) / 0.55f) + wind, o); x += cos(g) * d; y += sin(g) * d;
                }
                m.net(pass == 0 ? MOON : LEAF, pass == 1, across);
            }
        }
    }
    private static final float[] A = new float[9];
    private static void axis(float x, float y, float z) { float l = len(x, y, z), h = (float) Math.sqrt(x * x + z * z); A[0] = x / l; A[1] = y / l; A[2] = z / l; A[3] = z / h; A[4] = 0; A[5] = -x / h; A[6] = A[1] * A[5]; A[7] = A[2] * A[3] - A[0] * A[5]; A[8] = -A[1] * A[3]; }

    /** The look itself: a cone of light from the pupil to the ground with an eye of light where it falls, and a ring that runs out at every hit. */
    private static void look(MagicMesh m, float t) {
        float on = span(t, 13, 16, 38, 42), w = way(m, t), dx = cos(w), dz = sin(w), far = 3.3f, x = dx * far, z = dz * far;
        if (on > 0) {
            float sx = dx * ER * 0.95f, sy = EYE_Y + 0.68f, sz = dz * ER * 0.95f, ax = x - sx, ay = 0.05f - sy, az = z - sz, l = len(ax, ay, az), hot = 1 + 0.8f * span(t, 18.5f, 20, 21, 25) + span(t, 30.5f, 32, 33, 38);
            for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 4; q++) { float f = q / 4f; m.ring(l * f, (o == 0 ? 0.16f + 1.05f * f : 0.08f + 0.5f * f), alpha(blend(o == 0 ? ROSE : AMBER, WHITE, 0.3f * (1 - f)), on * Math.min(1, 0.5f * hot) * (0.85f - 0.5f * f))); }
                m.turned(STREAK, true, sx, sy, sz, ax, ay, az, 14, 2, 0.5f, -t * 0.02f, t * 0.01f * (o == 0 ? 1 : -1), 0.05f, CORE);
            }
            m.sign(SOFT, true, x, 0.07f, z, 0, 1, 0, 2.0f * on, 0, alpha(AMBER, 0.6f * on * Math.min(1.4f, hot))); m.sign(SIGIL_THORN, true, x, 0.09f, z, 0, 1, 0, 1.25f * on, -w + t * 0.01f, alpha(ROSE, on));
        }
        for (int k = 0; k < 3; k++) {
            float h = t - (k == 0 ? 8 : k == 1 ? 20 : 32);
            if (h < 0 || h > 12) continue;
            float e = h / 12;
            m.wave(0, 0.15f, 0, 0, 1, 0, R * 1.35f, e, k == 0 ? LEAFY : ROSE); if (k > 0) { m.wave(0, EYE_Y + 0.75f, 0, 0, 1, 0, 3.4f, e, AMBER); m.sprite(SPARK, true, dx * 1.1f, EYE_Y + 0.68f, dz * 1.1f, 2.6f * (1 - e) * (1 - e), 0, alpha(WHITE, 1 - e)); }
            for (int i = 0, n = m.some(14, 7); i < n; i++) {                         // thorns shoot up under the feet
                float a = i * 2.4f + k, r = R * (0.25f + 0.65f * (float) Math.sqrt(rnd(i, 5 + k))), up = ease(h / 2.5f) * (1 - smooth((h - 7) / 5)), l = (0.55f + 0.55f * rnd(i, 8)) * up;
                if (l > 0.05f) thorn(m, cos(a) * r, 0, sin(a) * r, cos(a) * 0.25f * l, l, sin(a) * 0.25f * l, 0.1f, 0xFF2A4A20, 0xFFE8B0A0);
            }
        }
    }

    /** Petals and pollen in the air. */
    private static void dust(MagicMesh m, float t, float end) {
        float on = smooth((t - 10) / 6) * (1 - end);
        for (int i = 0, n = m.some(26, 10); i < n && on > 0; i++) {
            float k = frac(rnd(i, 61) + t * (0.010f + 0.008f * rnd(i, 62))), a = i * 2.4f + t * 0.02f, r = 0.8f + 3.6f * rnd(i, 63), x = cos(a) * r + 0.3f * sin(t * 0.1f + i), y = 3.6f * (i % 3 == 0 ? 1 - k : k), z = sin(a) * r;
            if (i % 3 == 0) m.sprite(LICK, false, x, y, z, 0.13f, t * 0.09f + i, alpha(ROSE, on * sin(PI * k))); else m.sprite(SPARK, true, x, y, z, 0.1f + 0.14f * rnd(i, 64), 0, alpha(i % 3 == 1 ? AMBER : LEAFY, on * sin(PI * k)));
        }
    }
}
