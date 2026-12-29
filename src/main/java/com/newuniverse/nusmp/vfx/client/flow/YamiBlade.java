package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.YamiInk.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Yami's second set of pages: the blade that grows, the wild cuts, the cloak, the afterimage, the cross. */
final class YamiBlade {
    private YamiBlade() {}
    /** The tick of the hit, page by page; OFF = where the cloak is taken off again. */
    static final float BLADE = 14, DEEP_CUT = 13.2f, CLOAK = 7, OFF = 44, AFTER = 5, CROSS_A = 4.6f, CROSS = 9;
    /** The six wild cuts: when, which way through the picture, how far beside the line of sight. */
    static final float[] WHEN = {4, 7, 10, 13, 16, 19}, ROLL = {2.75f, 0.32f, -2.25f, 0.98f, -0.85f, -1.72f}, ASIDE = {0.10f, -0.26f, 0.32f, -0.40f, 0.20f, 0};

    private static float hx() { return YamiHand.hand[0]; } private static float hy() { return YamiHand.hand[1] - 1.5f; } private static float hz() { return YamiHand.hand[2]; }
    private static float hump(float x) { return x <= 0 || x >= 1 ? 0 : sin(3.1416f * x); }

    /** One standing cut: a crescent across the way, outside one clean sharp edge, inside torn and burning. x = how far off, h = half its length, bow = how far it is bent. */
    static void wing(MagicMesh m, float t, float x, float h, float bow, float fat, float hook, float open, float left, float fire, int flames, int salt) {
        if (left <= 0.02f || open <= 0) return; int n = m.some(22, 14);
        for (int o = 0; o < 3; o++) { for (int i = 0; i <= n; i++) { float s = 2f * i / n - 1, w = mix(-h, s * h, open), q = Math.max(0, 1 - s * s), rim = (float) Math.pow(q, 0.85f), out = bow * q - (o == 0 ? 0.085f : o == 1 ? 0.035f : 0) * (0.3f + rim) * left, in = bow * q + fat * rim * left * (0.65f + 0.65f * rnd(i, salt)) + (o == 0 ? 0.07f * rim * left : 0), X = x - hook * s * s - 0.03f * o; set(m, X, w, out, 0.5f, 0.5f, edge(o)); set(m, X - 0.35f * fat * rim, w, in, 0.5f, 0.5f, edge(o)); } m.net(SOFT, false, 2); }
        for (int o = 0; o < 2; o++) for (int i = 0, c = m.some(flames, flames / 2); i < c; i++) {
            float s = 1.8f * frac(i * 0.618f + 0.15f * rnd(i, salt + 1)) - 0.9f, q0 = 1 - s * s, big = rnd(i, salt + 2) * rnd(i, salt + 3), l = fire * (0.35f + 2.6f * big) * (0.4f + 0.6f * q0) * open * (0.88f + 0.14f * sin(t * 1.3f + i * 2.1f)), half0 = left * (0.10f + 0.20f * l) * (0.4f + 0.6f * q0), X = x - hook * s * s - 0.2f * fat, d0 = bow * q0 + fat * q0 * 0.5f * left;
            for (int q = 0; q <= 5; q++) { float f = q / 5f, half = half0 * (1 - f) * (1 + 0.9f * f) + (o == 0 ? 0.045f * (1 - 0.6f * f) * left : 0), d = d0 + left * l * (0.62f * f - 0.30f * f * f) + 0.08f * l * f * sin(4 * f - t * 0.9f + i), w = s * h * open + 0.75f * l * f * f; set(m, X - 0.7f * l * f, w - half, d - half * 0.3f, 0.5f, 0.5f, o == 0 ? GLOW : BLACK); set(m, X - 0.7f * l * f, w + half * 0.6f, d + half * 0.6f, 0.5f, 0.5f, o == 0 ? GLOW : BLACK); } m.net(SOFT, false, 2); }
    }
    /** A point of a cut; what would go into the ground lies on it. */
    private static void set(MagicMesh m, float x, float w, float d, float a, float b, int c) { float y = ly * w + ny * d, z = lz * w + nz * d; m.node(x * cos(YAW) - z * sin(YAW), Math.max(FLOOR, y), x * sin(YAW) + z * cos(YAW), a, b, c); }
    /** What is left of such a cut: it comes apart along its length and falls. e = ticks since. */
    static void crumbs(MagicMesh m, float e, float x, float h, float v, int many, int salt) {
        float k = e / 11; if (k <= 0 || k >= 1) return; for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float s = 2 * rnd(i, salt) - 1, a = TAU * rnd(i, salt + 1), u = v * (0.4f + rnd(i, salt + 2)); if (ly * s * h < FLOOR) continue; put(x + u * e * 0.8f, s * h, 0); drop(m, px, Math.max(FLOOR, py + sin(a) * u * e - 0.022f * e * e), pz + cos(a) * u * e, (0.04f + 0.10f * rnd(i, salt + 3)) * (1 - 0.5f * k), sin(a) - 0.10f * e, cos(a), 1 - smooth((k - 0.6f) / 0.4f)); }
    }
    private static final float[] S = new float[3];
    /** The dark that makes the sword longer: from the guard on, L blocks, one clean edge, the back of it torn. sgn = which side is the edge. */
    static void blade(MagicMesh m, float t, float L, float wide, float torn, float sgn, float fire, int flames, int salt) {
        if (L < 0.1f) return; float[] d = YamiHand.dir; int n = m.some(16, 10);
        for (int o = 0; o < 3; o++) { for (int i = 0; i <= n; i++) { float f = i / (float) n, prof = smooth(f * 5 + 0.25f) * (float) Math.pow(1 - f * f * f, 0.8f); at(m, L * f, f, L); float D = len(m.eye(0) - px, m.eye(1) - py, m.eye(2) - pz), w = Math.min(wide, 0.085f * D) * prof, g = (o == 0 ? 0.040f : o == 1 ? 0.014f : 0) * Math.min(1, D / 2) * (0.2f + prof), a = sgn * (w + g), b = -sgn * (w * (1 - torn + 2 * torn * rnd(i, salt)) + (o == 0 ? g : 0));
                m.node(px + S[0] * a, Math.max(FLOOR, py + S[1] * a), pz + S[2] * a, 0.5f, 0.5f, edge(o)); m.node(px + S[0] * b, Math.max(FLOOR, py + S[1] * b), pz + S[2] * b, 0.5f, 0.5f, edge(o)); } m.net(SOFT, false, 2); }
        for (int o = 0; o < 2; o++) for (int i = 0, c = m.some(flames, flames / 2); i < c; i++) { float f = 0.12f + 0.80f * frac(i * 0.618f + 0.1f * rnd(i, salt + 1)); at(m, L * f, f, L); float x = px, y = py, z = pz, near = Math.min(1, len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) / 2.5f), l = fire * near * (0.25f + 1.3f * rnd(i, salt + 2) * rnd(i, salt + 3)) * (0.85f + 0.2f * sin(t * 1.1f + i * 2)), b = -sgn * wide * near * 0.6f, u = -sgn * l * 0.55f;
            for (int q = 0; q <= 5; q++) { float g = q / 5f, wave = 0.10f * l * sin(g * 5 - t * 0.9f + i); pt(x + S[0] * (b + u * g) - d[0] * l * g * 0.8f, Math.max(FLOOR, y + S[1] * (b + u * g) - d[1] * l * g * 0.8f + 0.35f * l * g * g + wave * g), z + S[2] * (b + u * g) - d[2] * l * g * 0.8f, (0.05f + 0.13f * l) * near * (1 - g) * (1 + g) + (o == 0 ? 0.022f * near : 0), o == 0 ? GLOW : BLACK); } hard(m); }
    }
    /** A place on that blade, and its flat side as the viewer sees it. */
    private static void at(MagicMesh m, float l, float f, float L) {
        float[] d = YamiHand.dir; px = hx() + d[0] * l; py = hy() + d[1] * l + 0.05f * L * f * f; pz = hz() + d[2] * l; float ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - pz; S[0] = d[1] * ez - d[2] * ey; S[1] = d[2] * ex - d[0] * ez; S[2] = d[0] * ey - d[1] * ex; float k = Math.max(1e-3f, len(S[0], S[1], S[2])); S[0] /= k; S[1] /= k; S[2] /= k; k = Math.min(0.08f, 0.10f * len(ex, ey, ez)) / Math.max(0.01f, len(ex, ey, ez)); px += ex * k; py += ey * k; pz += ez * k;
    }

    // ------------------------------------------------------------------ Black Blade
    /** The sword lies across before him; his left palm strokes along it from the guard to the point, and where the palm has been the steel is black. At the point he throws the hand open and the dark shoots on, far past the steel. One level cut from left to right to try it: the air stays open, the grass lies down in a half circle. The blade stays long. */
    static void black(MagicMesh m, float t, float dur, float len, float p) {
        float stroke = clamp((t - 4.4f) / 4.8f), out = ease((t - 9.6f) / 1.4f), u = t - BLADE, L = YamiHand.LONG * 1.03f * stroke + (3.1f - 0.89f) * out;
        if (t > 3 && t < 10.5f) { float k = smooth((t - 3) / 1.5f) * (1 - smooth((t - 9.4f) / 1)), l = YamiHand.LONG * stroke, x = hx() + YamiHand.dir[0] * l, y = hy() + YamiHand.dir[1] * l, z = hz() + YamiHand.dir[2] * l; pull(m, x, y, z, 2.6f, t * 1.4f, 18, k, 401, FLOOR);
            for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = 2.2f * (rnd(i, 402) - 0.5f), s = 0.62f * k * (0.35f + 0.9f * rnd(i, 403)) * Math.min(1, 0.25f + stroke * 1.4f), g = 0.05f * (i % 3 - 1); tongue(m, x, y + 0.035f + g, z, -YamiHand.dir[0] * s, -YamiHand.dir[1] * s + 0.24f * s + g, -YamiHand.dir[2] * s, 0.05f * a, (0.007f + 0.011f * rnd(i, 404)) * (o == 0 ? 1.4f : 1) * k, t, i, o == 0 ? GLOW : BLACK, 1); } }
        if (stroke > 0) blade(m, t, L * (1 + 0.06f * hump(out)), 0.105f, 0.45f, 1, 0.35f + 0.75f * out * (0.45f + 0.55f * (float) Math.exp(-Math.max(0, u - 1) * 0.12f)), 12, 405);
        if (t > 9.6f && t < 20) crumbTip(m, t - 9.6f);
        way(0.05f); sweep(m, u + 0.6f, -1.95f, 1.75f, 3.6f, 0.85f, -0.22f); if (u <= 0) return;
        float gone = 1 - smooth((u - 1.4f) / 3.2f); wing(m, t, 3.3f + 0.35f * u, 4.4f, -0.30f, 0.80f, 2.4f, ease(u / 0.7f), gone, 0.55f, 14, 410);
        crumbs(m, u - 1.6f, 3.2f, 3.8f, 0.10f, 22, 415);
        float lay = clamp(u / 2.2f), left = 1 - smooth((t - dur + 6) / 6);       // where it went by: the grass cut in a half circle, one ragged stroke, turf hanging over
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 26; i++) { float f = i / 26f, a = mix(-1.5f, mix(-1.5f, 1.45f, lay), f), w = (0.05f + 0.17f * rnd(i, 420)) * smooth(f * 7) * smooth((1 - f) * 5) * left + (o == 0 ? 0.04f * left : 0), r = 3.5f + 0.25f * (rnd(i, 421) - 0.5f); m.node(cos(a) * (r - w), FLOOR - 0.02f + 0.004f * o, sin(a) * (r - w), 0.5f, 0.5f, o == 0 ? DEEP : BLACK); m.node(cos(a) * (r + w), FLOOR - 0.02f + 0.004f * o, sin(a) * (r + w), 0.5f, 0.5f, o == 0 ? DEEP : BLACK); } m.net(SOFT, false, 2); }
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float a = mix(-1.45f, 1.4f, i / (float) n), v = u - 2.2f * i / n, fly = Math.max(0, v), s = 0.05f + 0.07f * rnd(i, 422), y = Math.max(FLOOR + s * 0.6f, FLOOR + (0.12f + 0.12f * rnd(i, 423)) * fly - 0.022f * fly * fly), r = 3.5f + 0.14f * Math.min(fly, 8) * rnd(i, 424); if (v > 0) clod(m, cos(a) * r, y, sin(a) * r, s, y > FLOOR + s ? fly * 0.5f + i : i, i % 3 == 0 ? EARTH : TURF, left); }
        dust(m, u - 0.4f, 9, 2.2f, FLOOR, 0, 2.6f, 0.7f, 8, 426);
    }
    private static void crumbTip(MagicMesh m, float e) { for (int i = 0, n = m.some(14, 7); i < n; i++) { float k = e / 9, v = 0.08f + 0.20f * rnd(i, 431), a = TAU * rnd(i, 432); if (k >= 1) return; float[] d = YamiHand.dir; float s = 1.2f + 1.6f * rnd(i, 433); drop(m, hx() + 0.4f + s * 0.5f + cos(a) * v * e * 0.5f, Math.max(FLOOR, 0.1f + sin(a) * v * e - 0.02f * e * e), hz() - s * 0.7f + cos(a) * v * e, 0.03f + 0.05f * rnd(i, 434), sin(a) - 0.1f * e, cos(a), 1 - k); } }

    // ------------------------------------------------------------------ Avidya Wild Slash
    /** No plan at all: six cuts as fast as he can swing, every one another way, and each throws a black crescent. They fly fanned out; for a moment the whole picture is full of them. */
    static void wild(MagicMesh m, float t, float dur, float len, float p) {
        for (int c = 0; c < 6; c++) {
            float u = t - WHEN[c], end = u - 9; way(ROLL[c]); sweep(m, u + 0.5f, -1.7f, 1.25f, 2.2f, 0.62f, -0.05f); if (u <= 0) continue;
            YAW = ASIDE[c]; float x = 1.3f + 1.2f * Math.min(u, 10) + 0.4f * ease(clamp((u - 10) / 3)), left = 1 - smooth(end / 3), h = p * (1.7f + 1.1f * ease(u / 6)) * (c == 5 ? 1.35f : 0.85f + 0.3f * rnd(c, 440));
            if (left > 0) { wing(m, t, x, h, -p * (0.45f + 0.5f * ease(u / 4)), p * (0.65f + 0.25f * rnd(c, 441)), p * (0.3f + 1.1f * ease(u / 3)), ease(u / 0.8f), left, p * 0.62f, u < 1 ? 5 : 8, 442 + 10 * c); for (int i = 0; i < 2; i++) hair(m, x - 0.5f, -h * 0.4f - h * i * 0.5f, h * 1.25f, 0.3f + 0.35f * i, 0.035f, -0.6f, i == 0 ? GLOW : BLACK, 0, left); }
            crumbs(m, end, x, h * 0.9f, 0.13f, 9, 443 + 10 * c); YAW = 0;
            float g = 1 - smooth((t - dur + 5) / 5); thrown(m, u, 1.1f + 0.4f * rnd(c, 444), 0.9f * (rnd(c, 445) - 0.5f), 0.13f, 0.4f, 4, 446 + 10 * c, g);
        }
        dust(m, t - WHEN[0], 9, 0.8f, FLOOR, 0, 2.0f, 0.7f, 5, 510); dust(m, t - WHEN[5], 10, 1.0f, FLOOR, 0, 2.6f, 0.9f, 7, 511);
        float u = t - WHEN[5]; split(m, u - 0.8f, 1.2f, 1.6f, 11, 0, 0.15f * p, 14, 0, 0, smooth((u - 12) / 6), 1 - smooth((t - dur + 5) / 5), 512);
    }

    // ------------------------------------------------------------------ Dark Cloak
    /** A strip of torn ink that winds up from A to B; go 0..1 how far its head is, tail how much of it hangs behind. ra, rb = how far it lies off the middle, sideways and to the front. */
    static void wrap(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float ra, float rb, float go, float tail, float turns, float wide, int salt, float t, float left) {
        float head = go * (1 + tail), foot = head - tail; if (head <= 0 || foot >= 1 || left <= 0) return; foot = Math.max(0, foot); head = Math.min(1, head);
        float dx = bx - ax, dy = by - ay, dz = bz - az, l = Math.max(1e-3f, len(dx, dy, dz)), sx = YamiHand.across[0], sz = YamiHand.across[2], k = (sx * dx + sz * dz) / l; sx -= dx / l * k; float sy = -dy / l * k; sz -= dz / l * k; k = Math.max(0.05f, len(sx, sy, sz)); sx /= k; sy /= k; sz /= k; float fx = (dy * sz - dz * sy) / l, fy = (dz * sx - dx * sz) / l, fz = (dx * sy - dy * sx) / l;
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 11; i++) { float f = mix(foot, head, i / 11f), a = TAU * (turns * f + rnd(1, salt)), c = cos(a), s = sin(a), w = wide * left * (0.45f + 0.9f * rnd(i, salt + 1)) * hump(0.04f + 0.93f * i / 11f) + (o == 0 ? 0.018f : 0), out = 1 + 0.10f * rnd(i, salt + 2) + 0.05f * sin(t * 0.5f + i); pt(ax + dx * f + (sx * c * ra + fx * s * rb) * out, Math.max(FLOOR, ay + dy * f + (sy * c * ra + fy * s * rb) * out), az + dz * f + (sz * c * ra + fz * s * rb) * out, w, o == 0 ? GLOW : BLACK); } hard(m); }
    }
    /** He drives the sword into the ground before him with both hands. Black ink wells up round the steel, runs over the grass to his feet and climbs him in torn strips: legs, body, arms, head. Where it has closed it is the armour. Then he pulls the sword out and shreds hang from the shoulders and the hem. Taken off, it tears again and runs back into the blade. */
    static void cloak(MagicMesh m, float t, float dur, float len, float p) {
        float u = t - CLOAK, off = t - OFF, x = hx() + 0.9f * YamiHand.dir[0], z = hz() + 0.9f * YamiHand.dir[2]; float[] nk = YamiHand.neck, hp = YamiHand.hips, A = YamiHand.across; boolean own = Math.abs(m.eye(0)) + Math.abs(m.eye(2)) < 0.6f;
        if (t > 3.5f && u < 0) pull(m, x, FLOOR + 0.3f, z, 3, t * 1.4f, 18, smooth((t - 3.5f) / 1.5f), 521, FLOOR);
        if (u <= 0) return;
        float well = ease(u / 3) * (1 - smooth((u - 13) / 5)), X = 0.62f, Z = 0.10f;      // the puddle: spilt, not round, with long runs towards his feet
        if (well > 0.02f) { for (int o = 0; o < 2; o++) { int n = m.some(30, 18); for (int i = 0; i <= n; i++) { int j = i % n; float a = TAU * i / n, r = well * (0.45f + 0.75f * rnd(j, 522) * rnd(j, 523) + 0.45f * Math.max(0, -cos(a))) + (o == 0 ? 0.06f : 0); m.node(X, FLOOR + 0.006f * o, Z, 0.5f, 0.5f, o == 0 ? GLOW : BLACK); m.node(X + cos(a) * r, FLOOR + 0.006f * o, Z + sin(a) * r, 0.5f, 0.5f, o == 0 ? GLOW : BLACK); } m.net(SOFT, false, 2); }
            for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = TAU * (i + rnd(i, 524)) / n, l = (0.5f + 1.1f * rnd(i, 525)) * well * hump(clamp(u / 9) * 0.85f + 0.1f); tongue(m, x + 0.1f * cos(a), FLOOR, z + 0.1f * sin(a), cos(a) * l * 0.45f, l, sin(a) * l * 0.45f, 0.25f * l, (0.05f + 0.07f * rnd(i, 526)) * (o == 0 ? 1.35f : 1), t, i, o == 0 ? GLOW : BLACK, 1); } }
        thrown(m, u, X, Z, 0.10f, 0.1f, 9, 527, 1 - smooth((t - 30) / 6)); dust(m, u, 8, X, FLOOR, Z, 1.6f, 0.5f, 6, 528);
        for (int pass = 0; pass < 2; pass++) {                                             // 0 = up over him, 1 = off him again, the other way round
            float v = pass == 0 ? u - 1.5f : off; if (v <= 0 || v > 17) continue;
            for (int i = 0, n = m.some(4, 3); i < n; i++) for (int s = -1; s <= 1; s += 2) {
                float g = pass == 0 ? clamp((v - 0.5f * i) / 6) : 1 - clamp((v - 5 - 0.4f * i) / 5), sg = pass == 0 ? 1 : 1, leg = s > 0 ? YamiHand.legF : -YamiHand.legB, hx0 = A[2] * 0f + hp[0], hz0 = s * 0.125f, a = pass == 0 ? g : g; int id = 530 + pass * 60 + i * 4 + (s > 0 ? 0 : 2);
                if (!own) wrap(m, hx0 + 0.75f * sin(leg), FLOOR, hz0, hx0, hp[1] - 1.5f, hz0, 0.21f, 0.21f, a, 1.1f, 0.8f + 0.7f * rnd(i, id), 0.10f, id, t, 1);
                float[] S0 = s > 0 ? YamiHand.right : YamiHand.left, R = s > 0 ? YamiHand.armR : YamiHand.armL; float g2 = pass == 0 ? clamp((v - 5.5f - 0.5f * i) / 5) : 1 - clamp((v - 1.5f - 0.4f * i) / 5), hxE = S0[0] + R[0] * 0.72f, hyE = S0[1] + R[1] * 0.72f - 1.5f, hzE = S0[2] + R[2] * 0.72f;
                if (own) { float[] H = YamiHand.hand, d = YamiHand.dir; float b = s > 0 ? 0.15f : 0.32f; hxE = H[0] - d[0] * b; hyE = H[1] - d[1] * b - 1.5f; hzE = H[2] - d[2] * b; if (pass == 0 || g2 > 0) wrap(m, hxE, hyE, hzE, mix(hxE, -0.35f, 0.7f), mix(hyE, -0.88f, 0.7f), mix(hzE, s * 0.52f, 0.7f), 0.115f, 0.115f, pass == 0 ? clamp((v - 1 - 0.6f * i) / 7) : g2, 1.9f, 2.2f + 0.8f * rnd(i, id), 0.055f, id + 1, t, 1); }
                else wrap(m, S0[0], S0[1] - 1.5f, S0[2], hxE, hyE, hzE, 0.21f, 0.21f, g2, 1.0f, 0.7f + 0.8f * rnd(i, id + 1), 0.09f, id + 1, t, 1);
            }
            if (!own) for (int i = 0, n = m.some(7, 4); i < n; i++) { float g = pass == 0 ? clamp((v - 3 - 0.45f * i) / 6) : 1 - clamp((v - 3 - 0.35f * i) / 5); wrap(m, hp[0], hp[1] - 1.5f, 0, nk[0], nk[1] - 1.5f, 0, 0.36f, 0.25f, g, 1.1f, (i % 2 == 0 ? 1 : -1) * (0.5f + 0.8f * rnd(i, 581 + pass)), 0.13f, 582 + pass * 20 + i, t, 1); }
            if (!own) for (int i = 0, n = m.some(4, 2); i < n; i++) { float g = pass == 0 ? clamp((v - 8 - 0.5f * i) / 4) : 1 - clamp((v - 0.5f * i) / 4); wrap(m, nk[0], nk[1] - 1.5f, 0, nk[0] + 0.1f, nk[1] - 0.94f, 0, 0.36f, 0.36f, g, 0.9f, 0.8f, 0.10f, 640 + pass * 10 + i, t, 1); }
            if (own && pass == 0) for (int o = 0; o < 2; o++) for (int i = 0; i < 6; i++) { float k = smooth((v - 8.5f - 0.4f * rnd(i, 645)) / 2.5f) * (1 - smooth((v - 13) / 3)), w = 0.62f * (i / 2.5f - 1); if (k <= 0) continue; for (int q = 0; q <= 5; q++) { float f = q / 5f; pt(0.62f, m.eye(1) + 0.46f - (0.17f + 0.20f * rnd(i, 646)) * k * f, w + 0.05f * f, (0.06f + 0.03f * rnd(i, 647)) * (1 - f * f) + (o == 0 ? 0.008f : 0), o == 0 ? GLOW : BLACK); } hard(m); }     // from his own eyes: the rim of the hood comes down for a moment
        }
        float worn = smooth((u - 14) / 4) * (1 - smooth((off - 1) / 5)); if (worn > 0.02f && !own) for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(15, 8); i < n; i++) {     // shreds that never quite dry: from the shoulders, the forearms, the hem
            int w = i % 3, s = i % 2 * 2 - 1; float[] S0 = s > 0 ? YamiHand.right : YamiHand.left, R = s > 0 ? YamiHand.armR : YamiHand.armL; float e = 0.35f + 0.30f * rnd(i, 651), x0 = w == 0 ? S0[0] - 0.08f : w == 1 ? S0[0] + R[0] * e - 0.10f : hp[0] - 0.18f, y0 = w == 0 ? S0[1] - 1.44f : w == 1 ? S0[1] + R[1] * e - 1.5f : hp[1] - 1.48f, z0 = w == 0 ? S0[2] + s * 0.1f : w == 1 ? S0[2] + R[2] * e : 0.30f * (2 * rnd(i, 652) - 1), l = worn * (0.30f + 0.50f * rnd(i, 653)) * (w == 2 ? 1.35f : 1); tongue(m, x0, y0, z0, -l * 0.75f, w == 2 ? -l * 0.7f : -l * 0.25f, s * l * 0.2f, 0.18f * sin(t * 0.25f + i), (0.045f + 0.045f * rnd(i, 654)) * (o == 0 ? 1.4f : 1), t * 0.5f, i, o == 0 ? GLOW : BLACK, 1); }
        if (own && u > 9 && off < 5) for (int i = 0; i < 6; i++) { float[] H = YamiHand.hand, d = YamiHand.dir; if (i % 2 == 1 && u > 15) continue; float g = 0.55f + 0.05f * sin(t * 0.2f + i * 2); wrap(m, H[0] - d[0] * (0.15f + 0.17f * (i % 2)), H[1] - d[1] * (0.15f + 0.17f * (i % 2)) - 1.5f, H[2] - d[2] * (0.15f + 0.17f * (i % 2)), mix(H[0], -0.35f, 0.6f), mix(H[1] - 1.5f, -0.88f, 0.6f), mix(H[2], i % 2 == 0 ? 0.52f : -0.52f, 0.6f), 0.115f, 0.115f, g, 0.9f, 1.8f + 0.25f * i, 0.055f, 680 + i, t, smooth((u - 9) / 3) * (1 - smooth(off / 5))); }     // and it stays on his forearm
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float q = u - 17 - 0.4f * rnd(i, 661), a = TAU * rnd(i, 662), v = 0.05f + 0.15f * rnd(i, 663), k = q / 9; if (k <= 0 || k >= 1) continue; drop(m, cos(a) * (0.35f + v * q), Math.max(FLOOR, -1.0f + 1.6f * rnd(i, 664) + 0.05f * q - 0.018f * q * q), sin(a) * (0.35f + v * q), 0.03f + 0.045f * rnd(i, 665), -0.12f * q, sin(a), 1 - smooth((k - 0.6f) / 0.4f)); }     // the cape opens, what is still wet flies off
        if (off > 0) pull(m, hx() + YamiHand.dir[0] * 0.5f, hy() + YamiHand.dir[1] * 0.5f, hz() + YamiHand.dir[2] * 0.5f, 1.7f, t, 14, smooth(off / 2) * (1 - smooth((off - 8) / 3)), 670, FLOOR);
    }

    // ------------------------------------------------------------------ Deep Black Blade
    /** The same dark, but he does not call it, he digs it up: the point drags behind him through the grass and the black under it runs into the steel until the sword is longer than two men and as broad as a door, its back broken. Then both hands, from the ground upwards: the earth opens in one line and the cut stands as high as a house. Afterwards it lies on his shoulder. */
    static void deep(MagicMesh m, float t, float dur, float len, float p) {
        float grow = ease((t - 4.6f) / 7), u = t - DEEP_CUT, L = YamiHand.LONG + (4.9f - YamiHand.LONG) * grow, load = smooth((t - 4) / 2) * (1 - smooth((t - DEEP_CUT + 1) / 1)); float[] d = YamiHand.dir;
        if (load > 0) for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(24, 12); i < n; i++) { float f = 0.25f + 0.75f * rnd(i, 701), q = frac(t * 0.11f + rnd(i, 702)), a = TAU * rnd(i, 703), l = L * f; drawn(m, hx() + d[0] * l, Math.max(FLOOR + 0.05f, hy() + d[1] * l), hz() + d[2] * l, a, 0, 1.0f + 1.8f * rnd(i, 704), 1.0f, q, 0.5f, (0.05f + 0.09f * rnd(i, 705)) * (o == 0 ? 1.35f : 1), alpha(o == 0 ? GLOW : BLACK, load * smooth((1 - q) * 6)), FLOOR); }     // roots of ink out of the ground
        if (load > 0) for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(26, 13); i < n; i++) { float q = frac(t * 0.085f + rnd(i, 745)), side = 4.4f * (rnd(i, 746) - 0.5f), far = 3 + 6 * rnd(i, 747), l = 1.2f + 1.6f * rnd(i, 748); for (int j = 0; j <= 7; j++) { float f = j / 7f, x = far * (1 - q) - l * f + 0.2f, w = side * (0.25f + 0.75f * clamp(x / 6)) + 0.35f * sin(x * 1.7f + i) * (rnd(i, 749) - 0.3f); m.node(x, FLOOR - 0.01f + 0.005f * o, w - load * hump(0.05f + 0.9f * f) * (0.05f + 0.08f * rnd(i + j, 750) + (o == 0 ? 0.03f : 0)), 0.5f, 0.5f, alpha(o == 0 ? GLOW : BLACK, load * smooth((1 - q) * 5) * smooth(q * 6))); m.node(x, FLOOR - 0.01f + 0.005f * o, w + load * hump(0.05f + 0.9f * f) * (0.05f + 0.08f * rnd(i + j, 751) + (o == 0 ? 0.03f : 0)), 0.5f, 0.5f, alpha(o == 0 ? GLOW : BLACK, load * smooth((1 - q) * 5) * smooth(q * 6))); } m.net(SOFT, false, 2); }     // the black runs through the grass, past his feet, to the point of the sword
        if (t > 4) blade(m, t, L, mix(0.05f, 0.27f, grow), 0.75f, -1, (0.4f + 0.9f * grow) * (u < 0 ? 0.6f : 0.55f + 0.6f * (float) Math.exp(-u * 0.1f)), 16, 706);
        way(1.5708f); sweep(m, u + 0.5f, -1.75f, 1.5f, 4.6f, 1.15f, 0.1f); if (u <= 0) return;
        float gone = 1 - smooth((u - 2.6f) / 4.5f); wing(m, t, 3.6f + 0.5f * u, 4.9f, -0.16f, 0.62f, 1.7f, ease(u / 0.9f), gone, 1.05f, 20, 710); YAW = 0; wing(m, t, 3.62f + 0.5f * u, 4.8f, -0.05f, -0.42f, 1.7f, ease(u / 0.9f), gone, -0.8f, 12, 716);
        crumbs(m, u - 3.2f, 5, 4.6f, 0.13f, 34, 720);
        float left = 1 - smooth((t - dur + 6) / 6); split(m, u, 5, 0.9f, 8.6f, 0, 0.34f, 22, 14, 1 - smooth((u - 5) / 6), smooth((u - 14) / 8) * 0.5f, left, 725);
        thrown(m, u, 1.8f, 0, 0.26f, 0.5f, 16, 730, left); thrown(m, u - 0.6f, 4.4f, 0, 0.32f, 0.4f, 14, 735, left); dust(m, u, 11, 1.6f, FLOOR, 0, 2.8f, 1.1f, 8, 740); dust(m, u - 0.6f, 11, 5, FLOOR, 0, 3.0f, 1.3f, 8, 742);
    }

    // ------------------------------------------------------------------ Afterimage
    /** Someone cut out of black paper, standing as he stood at tick tp. k = 1 whole, 0 = fallen apart. */
    private static void shade(MagicMesh m, float x, float tp, float k, float t, int salt) {
        if (k <= 0.02f) return; YamiHand.pose("dark_cloaked_afterimage", tp, false); float[] nk = YamiHand.neck, hp = YamiHand.hips, A = YamiHand.across, hd = YamiHand.hand, d = YamiHand.dir; float rag = 1 - k;
        for (int o = 0; o < 2; o++) { float g = o == 0 ? 0.035f : 0; int c = o == 0 ? GLOW : BLACK;
            bone(m, x + nk[0], nk[1] - 1.5f, 0, x + hp[0], hp[1] - 1.55f, 0, 0.26f, g, k, c, salt, t); bone(m, x + nk[0] + 0.02f, nk[1] - 0.96f, 0, x + nk[0], nk[1] - 1.40f, 0, 0.185f, g, k, c, salt + 1, t);
            for (int s = -1; s <= 1; s += 2) { float[] S0 = s > 0 ? YamiHand.right : YamiHand.left, R = s > 0 ? YamiHand.armR : YamiHand.armL; float leg = s > 0 ? YamiHand.legF : -YamiHand.legB; bone(m, x + S0[0], S0[1] - 1.44f, S0[2], x + S0[0] + R[0] * 0.75f, S0[1] + R[1] * 0.75f - 1.5f, S0[2] + R[2] * 0.75f, 0.10f, g, k, c, salt + 2 + s, t); bone(m, x + hp[0], hp[1] - 1.5f, s * 0.12f, x + hp[0] + 0.78f * sin(leg), Math.max(FLOOR, hp[1] - 1.5f - 0.75f * cos(leg)), s * 0.14f, 0.115f, g, k, c, salt + 6 + s, t); }
            bone(m, x + hd[0], hd[1] - 1.5f, hd[2], x + hd[0] + d[0] * 0.95f, hd[1] + d[1] * 0.95f - 1.5f, hd[2] + d[2] * 0.95f, 0.035f, g * 0.6f, k, c, salt + 9, t);
            for (int i = 0, n = m.some(9, 5); i < n; i++) { float h = rnd(i, salt + 10), l = (0.35f + 0.8f * rnd(i, salt + 11)) * (0.6f + 0.7f * rag); tongue(m, x + mix(hp[0], nk[0], h) - 0.05f, mix(hp[1] - 0.45f, nk[1] + 0.2f, h) - 1.5f, 0.25f * (2 * rnd(i, salt + 12) - 1), -l, 0.25f * l + 0.3f * rag, 0.1f, 0.15f, (0.045f + 0.06f * rnd(i, salt + 13)) * (o == 0 ? 1.4f : 1) * Math.min(1, k * 1.6f), t, i, c, 1); } }
    }
    private static void bone(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float w, float g, float k, int c, int salt, float t) { for (int i = 0; i <= 6; i++) { float f = i / 6f, bite = 1 - (1 - k) * 1.5f * rnd(i, salt + 20); pt(mix(ax, bx, f), mix(ay, by, f), mix(az, bz, f), Math.max(0, (w * (0.88f + 0.24f * rnd(i, salt + 21)) + g) * clamp(bite)), c); } hard(m); }
    /** The sword turned round in his fist, the blade along the forearm. He goes low, and what runs is he; what stays is black: three of him along the way, each caught in another moment of the same cut. One after another they finish it, late, and fall to pieces. */
    static void after(MagicMesh m, float t, float dur, float len, float p) {
        float u = t - AFTER, now = t; if (t < 5) { float k = smooth((t - 1.5f) / 1.5f) * (1 - smooth((t - 4.2f) / 0.8f)); pull(m, 0, -0.7f, 0, 3, t * 1.5f, 16, k, 751, FLOOR); }
        float run = ease((t - 4.4f) / 1.0f), stop = Math.abs(m.eye(2)) < 0.4f ? m.eye(0) - 0.6f : 99; if (t <= 4.4f) return;
        float rag = 1 - smooth((u - 0.4f) / 3.4f); for (int o = 0; o < 2 && rag > 0; o++) for (int i = 0, n = m.some(16, 8); i < n; i++) { float h = 0.15f + 1.6f * rnd(i, 752), s1 = Math.min(stop, len * run * (0.55f + 0.45f * rnd(i, 753))), s0 = Math.max(0, s1 - (1.4f + 2.6f * rnd(i, 754)) * rag), z = 0.7f * (rnd(i, 755) - 0.5f); for (int q = 0; q <= 6; q++) { float f = q / 6f; pt(mix(s0, s1, f), FLOOR + h + 0.05f * sin(f * 5 + i), z, (0.05f + 0.11f * rnd(i, 756)) * rag * (o == 0 ? 1.35f : 1) * hump(0.05f + 0.9f * f * f), o == 0 ? GLOW : BLACK); } hard(m); }
        for (int i = 0; i < 3; i++) { float x = len * (0.02f + 0.31f * i), born = i == 0 ? 4.55f : i == 1 ? 4.95f : 5.1f, late = AFTER + 3.2f + 2.4f * i, c = t - late; if (t < born || stop < 99 && x > m.eye(0) - 0.8f) continue; shade(m, x, mix(3.6f + 0.5f * i, 6.2f, ease((c + 0.6f) / 1.2f)), 1 - smooth((c - 1.6f) / 4.2f), t, 760 + 40 * i);
            way(2.92f); if (c > 0 && c < 4) wing(m, t, x + 0.95f, 1.75f, -0.18f, 0.30f, 0.9f, ease(c / 0.6f), 1 - smooth((c - 0.8f) / 2.6f), 0.35f, 6, 770 + 40 * i); crumbs(m, c - 2, x, 0.8f, 0.10f, 12, 775 + 40 * i);
            for (int o = 0; o < 2 && c > 0.5f && c < 8; o++) for (int j = 0, n = m.some(8, 4); j < n; j++) { float v = 1.7f + 1.0f * rnd(j, 776 + 40 * i), a = TAU * rnd(j, 777 + 40 * i), e = c - 0.5f, s = x + 0.8f + v * e, d = 0.55f + 0.09f * e, l = 1.2f + 1.8f * rnd(j, 778 + 40 * i); for (int q = 0; q <= 5; q++) { float f = q / 5f; pt(s - l * f, Math.max(FLOOR, sin(a) * d - 0.022f * e * e), cos(a) * d, (0.015f + 0.05f * rnd(j, 779)) * hump(0.05f + 0.93f * (float) Math.sqrt(f)) * (1 - smooth((e - 4) / 3.5f)) * (o == 0 ? 1.4f : 1), o == 0 ? GLOW : BLACK); } hard(m); } }     // what the late cut throws, past him and on

        if (stop < 99 && u > -0.6f) {     // from his own eyes: the world runs past at the edges, and one of the three overtakes him
            float ex = m.eye(0), fast = smooth((u + 0.6f) / 0.6f) * (1 - smooth((u - 4.5f) / 3)); for (int o = 0; o < 2 && fast > 0; o++) for (int i = 0, n = m.some(22, 11); i < n; i++) { float a = TAU * (i + rnd(i, 1201)) / n, q = frac(t * 0.23f + rnd(i, 1202)), R = 0.95f + 0.75f * rnd(i, 1203), x = 7 * (1 - q) + 0.8f, l = 1.0f + 1.8f * rnd(i, 1204); for (int j = 0; j <= 5; j++) { float f = j / 5f; pt(ex + x + l * f, Math.max(FLOOR, 0.1f + sin(a) * R * 0.75f), cos(a) * R * 1.35f, (0.012f + 0.035f * rnd(i, 1205)) * hump(0.05f + 0.9f * f) * fast * smooth(q * 6) * smooth((1 - q) * 6) * (o == 0 ? 1.5f : 1), o == 0 ? GLOW : BLACK); } hard(m); }
            float o1 = (t - 7.3f) / 4.6f; if (o1 > 0 && o1 < 1.5f) { float x = ex + 0.4f + 6.6f * o1 * (0.55f + 0.45f * o1), z = -1.45f - 0.2f * o1; int q0 = m.quads(); shade(m, x, 5.4f, 1 - smooth((o1 - 0.95f) / 0.5f), t, 1210); for (int i = q0 * 12; i < m.quads() * 12; i += 3) m.pos[i + 2] += z; for (int o = 0; o < 2; o++) for (int i = 0; i < 6; i++) { float h = 0.2f + 1.5f * rnd(i, 1220), l = 1.2f + 2.4f * rnd(i, 1221); for (int j = 0; j <= 6; j++) { float f = j / 6f; pt(x - l * f, FLOOR + h, z + 0.3f * (rnd(i, 1222) - 0.5f), (0.03f + 0.07f * rnd(i, 1223)) * hump(0.05f + 0.9f * f) * (1 - smooth((o1 - 0.8f) / 0.6f)) * (o == 0 ? 1.4f : 1), o == 0 ? GLOW : BLACK); } hard(m); } } }
        YamiHand.pose("dark_cloaked_afterimage", now, false);
        way(2.92f); if (u > 0) { wing(m, t, len + 2.2f + 0.8f * u, 3.6f, -0.34f, 0.80f, 1.5f, ease(u / 0.7f), 1 - smooth((u - 1.0f) / 2.8f), 0.6f, 12, 780); for (int o = stop < 99 ? 3 : 0; o < 3; o++) { float g = smooth(u / 0.5f) * (1 - smooth((u - 6) / 4)); for (int q = 0; q <= 12; q++) { float f = q / 12f; pt(len * f * run, -0.38f + 0.12f * sin(f * 4), 0.42f - 0.5f * f * f, ((0.02f + 0.05f * rnd(q, 781)) * hump(0.03f + 0.94f * f) + (o == 0 ? 0.03f : o == 1 ? 0.012f : 0)) * g, edge(o)); } hard(m); } }     // the way of the blade itself
        float left = 1 - smooth((t - dur + 5) / 5); thrown(m, u, 0.2f, 0, 0.16f, -0.5f, 8, 785, left); thrown(m, u, len, 0, 0.13f, 0.6f, 7, 790, left); dust(m, u + 0.4f, 8, 0, FLOOR, 0, 1.8f, 0.7f, 6, 795); dust(m, u, 8, len, FLOOR, 0, 2.0f, 0.7f, 6, 797);
    }

    // ------------------------------------------------------------------ Crossing Slash
    /** Down from the upper left; he goes with it, once round on his heel; down from the upper right. The first cut is still standing when the second goes through it. Where they cross the air gives way: both are torn open from the middle and thrown forward in pieces. */
    static void cross(MagicMesh m, float t, float dur, float len, float p) {
        float u = t - CROSS, apart = smooth((u - 2.6f) / 3.4f), x = 3.0f + 0.10f * Math.max(0, t - CROSS_A) + 1.6f * apart, h = 3.7f;
        for (int c = 0; c < 2; c++) { float v = c == 0 ? t - CROSS_A : u, left = 1 - smooth((u - 3.6f) / 3.4f); way(c == 0 ? -0.72f : 3.86f); sweep(m, v + 0.5f, -1.75f, 1.3f, 2.5f, 0.75f, 0); if (v <= 0) continue;
            float swell = 1 + 0.45f * (u > 0 ? (float) Math.exp(-u * 0.6f) : 0); wing(m, t, x - 0.06f * c, h * (1 + 0.15f * apart), -0.20f, 0.52f * swell * (c == 0 && u < 0 ? 0.7f : 1), 1.9f, ease(v / 0.8f), left, 0.75f * swell, c == 0 && u < 0 ? 9 : 16, 801 + 10 * c); crumbs(m, u - 3, x, h, 0.17f, 24, 803 + 10 * c); thrown(m, v, 1.5f, c == 0 ? 1.7f : -1.7f, 0.16f, 0.4f, 7, 806 + 10 * c, 1 - smooth((t - dur + 5) / 5)); dust(m, v, 9, 1.4f, FLOOR, c == 0 ? 1.4f : -1.4f, 1.6f, 0.7f, 5, 808 + 10 * c); }
        if (u <= 0) return; float rip = ease(u / 0.9f), fly = Math.max(0, u - 1.2f), gone = 1 - smooth((u - 3) / 4);     // where they cross the air bursts: heavy splinters, no two alike, away along the four arms, and the middle is free again
        for (int o = 0; o < 2 && gone > 0; o++) for (int i = 0, n = m.some(16, 8); i < n; i++) { float arm = i % 4 * 1.5708f + 0.79f, a = arm + 0.95f * (rnd(i, 823) - 0.5f), l = rip * (0.35f + 2.3f * rnd(i, 824) * rnd(i, 825)), d = 0.12f + 0.42f * fly * (0.5f + rnd(i, 826)), w = (0.025f + 0.055f * l * rnd(i, 827)) * gone * (o == 0 ? 1.30f : 1); for (int q = 0; q <= 5; q++) { float f = q / 5f, r = d + l * f, A = a + 0.30f * (rnd(i, 828) - 0.5f) * f; pt(x - 0.25f + 0.6f * l * f + 0.25f * fly * rnd(i, 829), Math.max(FLOOR, sin(A) * r - 0.02f * fly * fly), cos(A) * r, w * (1 - f) * (1 + 1.5f * f), o == 0 ? GLOW : BLACK); } hard(m); }
        float left = 1 - smooth((t - dur + 5) / 5); split(m, u - 0.3f, 4, 1.8f, 6.2f, 0, 0.20f, 12, 8, 1 - smooth((u - 6) / 5), smooth((u - 13) / 6) * 0.5f, left, 830); thrown(m, u, 3, 0, 0.24f, 0.6f, 14, 835, left); dust(m, u, 10, 3, FLOOR, 0, 2.8f, 1.0f, 8, 840);
    }
}
