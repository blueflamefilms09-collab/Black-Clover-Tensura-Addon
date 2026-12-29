package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Copper Magic: warm orange metal, wound, plated and wired; the current always runs along a piece of copper. It ages to green and ends as scrap. */
final class CopperSpells extends MagicArt {
    private static final String[] PAGES = {"copper_strike", "conduction_arc", "red_shine_mace", "copper_wire_bind", "verdigris_blight", "rail_dash", "galvanic_edge", "copper_plating", "copper_bulwark", "conduction_field", "copper_tempest", "plating_restoration", "spark_coil", "voltaic_pulse", "lightning_rod", "ultimate_copper"};
    private static final int STRIKE = 0, HOP = 1, MACE = 2, BIND = 3, BLIGHT = 4, RAIL = 5, EDGED = 6, PLATING = 7, BULWARK = 8, FIELD = 9, TEMPEST = 10, RESTORE = 11, SPARK = 12, PULSE = 13, ROD = 14, ULTIMATE = 15;
    @Override String[] pages() { return PAGES; }
    @Override float blow(int spell, float dur) { return switch (spell) { case MACE -> dur > 20 && dur < 30 ? 0.01f : -1; case TEMPEST -> dur > 90 ? 40 : -1; case ULTIMATE -> dur > 150 ? 120 : -1; default -> -1; }; }
    static float dark(float t, float hit, float most) { float e = t - hit; return e < 0 || e > 8 ? 0 : most * smooth(e / 1.2f) * (1 - smooth((e - 2.5f) / 5.5f)); }
    static final int COPPER = 0xFFE8874A, DEEP = 0xFFA8562E, GREEN = 0xFF7CC8AE, EARTH = 0xFFB09478, DUST = 0xB0A89880, VERDI = 0xB06FBFA0, HOT = 0xFFFFA048, EDGE = 0xFFFFE6C4;
    /** Tiles of the picture. */
    static final int PLATE = 0, HAMMERED = 1, RIVETS = 2, PATINA = 3, WOUND = 4, NATIVE = 5, CUT = 6, SOIL = 7, AGED = 8;
    // ------------------------------------------------------------------ small things
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int WHITE = 0xFFFFFFFF;
    static final int KIT = picture("magic_kit_copper");
    /** Height of the ground in the frame that is being drawn. */
    static float G = -1.5f;
    static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    /** 0 to 1 with a small overshoot: what shoots out and settles. */
    static float pop(float e) { return e <= 0 ? 0 : e < 1 ? 1.14f * ease(e) : 1 + 0.14f * (1 - smooth(e - 1)); }
    static boolean own(MagicMesh m, float x, float z) { return Math.abs(m.eye(0) - x) < 0.7f && Math.abs(m.eye(2) - z) < 0.6f; }
    static float far(MagicMesh m, float x, float y, float z) { return len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z); }
    static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }
    static void dust(MagicMesh m, float x, float y, float z, float half, int i, int c, float left) { m.sprite(SMOKE, false, x, y, z, half, i * 1.7f, alpha(c, left)); }
    static void ringDust(MagicMesh m, float x, float z, float r, float e, float life, int many, int c, int salt) {
        for (int i = 0, k = m.some(many, many / 2); i < k; i++) {
            float q = e / (life * (0.7f + 0.3f * rnd(i, salt))); if (q >= 1 || q < 0) continue;
            float a = TAU * (i + rnd(i, salt + 1)) / k, d = r * (0.6f + 0.6f * ease(q));
            dust(m, x + cos(a) * d, G + 0.15f + 0.5f * q, z + sin(a) * d, r * (0.12f + 0.20f * q), i, c, 0.6f * (1 - q));
        }
    }
    /** A flash: a tight white spot in a wide one, gone after {@code life}. */
    static void flash(MagicMesh m, float x, float y, float z, float r, float e, float life, int c) { if (e >= 0 && e < life) m.light(x, y, z, r * (0.6f + 0.6f * ease(e / life)), c, 1 - smooth(e / life)); }
    /** A soft strip of light from a to b, turned to the eye. */
    static void beam(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float wa, float wb, int c) {
        if (c >>> 24 < 4) return; m.point(ax, ay, az, wa, c); m.point((ax + bx) / 2, (ay + by) / 2, (az + bz) / 2, (wa + wb) / 2, c); m.point(bx, by, bz, wb, c); m.ribbon(SOFT, true, 0, 0.5f);
    }
    // ------------------------------------------------------------------ the frame of a piece: forward D, sideways S, thickness N
    static float dx, dy, dz, sx, sy, sz, nx, ny, nz;
    /** Sets the frame along d; the side lies as level as it can and is then turned round d. */
    static void aim(float x, float y, float z, float turn) {
        float l = 1 / Math.max(1e-6f, len(x, y, z)); dx = x * l; dy = y * l; dz = z * l;
        float h = (float) Math.sqrt(dx * dx + dz * dz), ax = h < 0.02f ? 0 : -dz / h, az = h < 0.02f ? 1 : dx / h, bx = -dy * az, by = dx * az - dz * ax, bz = dy * ax;
        by = dz * ax - dx * az; bx = dy * az; bz = -dy * ax; float c = cos(turn), s = sin(turn);
        sx = ax * c + bx * s; sy = by * s; sz = az * c + bz * s; nx = dy * sz - dz * sy; ny = dz * sx - dx * sz; nz = dx * sy - dy * sx;
    }
    // ------------------------------------------------------------------ corners and faces
    static final float[] X = new float[24], Y = new float[24], Z = new float[24];
    static final float[] Q = new float[20];
    static final int[] C = new int[4];
    /** A strip from corner a to corner b turned to the eye, with the picture's columns u0..u1 across it. It never gets thinner than a line on the screen, nor thicker than a finger's breadth of it. */
    static void line(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float wa, float wb, float u0, float u1, float v0, float v1, int tint) {
        float ex = bx - ax, ey = by - ay, ez = bz - az, vx = m.eye(0) - ax, vy = m.eye(1) - ay, vz = m.eye(2) - az, x = ey * vz - ez * vy, y = ez * vx - ex * vz, z = ex * vy - ey * vx, l = len(x, y, z);
        if (l < 1e-6f) return; l = 1 / l; x *= l; y *= l; z *= l; float thin = len(vx, vy, vz), most = 0.0085f * thin; thin *= 0.0011f; if (wa > 0) wa = held(wa, thin, most); if (wb > 0) wb = held(wb, thin, most);
        q(0, ax - x * wa, ay - y * wa, az - z * wa, u0, v0, tint); q(1, ax + x * wa, ay + y * wa, az + z * wa, u1, v0, tint); q(2, bx + x * wb, by + y * wb, bz + z * wb, u1, v1, tint); q(3, bx - x * wb, by - y * wb, bz - z * wb, u0, v1, tint);
        m.face(KIT, false, Q, C);
    }
    static float held(float x, float lo, float hi) { return Math.max(lo, Math.min(hi, x)); }
    static void q(int k, float x, float y, float z, float u, float v, int c) { k *= 5; Q[k] = x; Q[k + 1] = y; Q[k + 2] = z; Q[k + 3] = u; Q[k + 4] = v; C[k / 5] = c; }
    /** How the sun falls on the face of the corners a b c d, 0 dark .. 1 bright; the normal always looks at the eye. */
    static float fx, fy, fz, seen;
    static float sun(MagicMesh m, int a, int b, int c, int d) {
        float ax = X[c] - X[a], ay = Y[c] - Y[a], az = Z[c] - Z[a], bx = X[d] - X[b], by = Y[d] - Y[b], bz = Z[d] - Z[b]; fx = ay * bz - az * by; fy = az * bx - ax * bz; fz = ax * by - ay * bx; float l = 1 / Math.max(1e-9f, len(fx, fy, fz)); fx *= l; fy *= l; fz *= l;
        float vx = m.eye(0) - X[a], vy = m.eye(1) - Y[a], vz = m.eye(2) - Z[a], v = 1 / Math.max(1e-5f, len(vx, vy, vz)); seen = (fx * vx + fy * vy + fz * vz) * v; if (seen < 0) { seen = -seen; fx = -fx; fy = -fy; fz = -fz; }
        return clamp(0.45f - 0.32f * fx + 0.50f * fy + 0.22f * fz);
    }
    // ------------------------------------------------------------------ solid bodies: rings of corners along D, shaded face by face, with an ink outline
    /** Texel of plain white in the picture, for outlines. */
    static final float PLAIN = 126f / 128;
    static final float[] RD = new float[16], RS = new float[16], RN = new float[16], OS = new float[16], ON = new float[16], PX = new float[256], PY = new float[256], PZ = new float[256];
    static final boolean[] VIS = new boolean[256];
    static final int[] TL = new int[16];
    static int rings, K, tl;
    /** 0 stone .. 1 polished metal; how far it glows (0..1) and in which colour; how rough the corners are; the ink. */
    static float gloss, heat, jag, ink = 0.018f; static int glow = 0xFFFF8A2A, line = 0xFF14161C, crest = 0;
    static void body(int sides, int tile) { K = sides; tl = tile; rings = 0; }
    static void ring(float d, float s, float n) { ring(d, s, n, 0, 0); }
    static void ring(float d, float s, float n, float os, float on) { RD[rings] = d; RS[rings] = s; RN[rings] = n; OS[rings] = os; ON[rings] = on; TL[rings] = tl; rings++; }
    /** One corner's tone: metal mirrors sky, a dark band at the horizon and the ground; stone takes the sun flat. */
    static int tone(MagicMesh m, int k, float sunk, int tint) {
        float l = sunk; if (gloss > 0) {
            float vx = m.eye(0) - X[k], vy = m.eye(1) - Y[k], vz = m.eye(2) - Z[k], v = 1 / Math.max(1e-5f, len(vx, vy, vz)); vx *= v; vy *= v; vz *= v; float d = 2 * (vx * fx + vy * fy + vz * fz), rx = d * fx - vx, ry = d * fy - vy, rz = d * fz - vz;
            float g = ry > 0.05f ? 0.55f + 0.45f * ry : ry > -0.10f ? 0.16f : 0.30f - 0.12f * ry, s = clamp((-0.5f * rx + 0.75f * ry + 0.43f * rz - 0.80f) * 7); l = mix(l, clamp(0.35f * l + 0.65f * g + 0.8f * s), gloss);
        }
        tint = shade(tint, 0.34f + 0.86f * l); return heat <= 0 ? tint : blend(shade(tint, 1 - 0.45f * clamp(heat * 2)), shade(blend(0xFF9A2208, glow, clamp(heat * 1.25f)), 0.8f + 0.5f * l), clamp(heat * 1.9f));
    }
    /** The face of the corners 0 1 2 3 with a tile of the picture (8 in a row, 16 texels each, 16 texels to {@code DENSE} blocks). */
    static float DENSE = 0.7f;
    static void skin(MagicMesh m, int tile, int id, int tint) {
        float k = sun(m, 0, 1, 2, 3), U = len(X[1] - X[0], Y[1] - Y[0], Z[1] - Z[0]), U2 = len(X[2] - X[3], Y[2] - Y[3], Z[2] - Z[3]), V = len(X[3] - X[0], Y[3] - Y[0], Z[3] - Z[0]); U = Math.max(U, U2);
        float u = clamp(U / DENSE) * 15.6f, v = clamp(V / DENSE) * 15.6f, u0 = (tile % 8 * 16 + 0.2f + (15.6f - u) * rnd(id, 5)) / 128, v0 = (tile / 8 * 16 + 0.2f + (15.6f - v) * rnd(id, 6)) / 128; u /= 128; v /= 128;
        q(0, X[0], Y[0], Z[0], u0, v0, tone(m, 0, k, tint)); q(1, X[1], Y[1], Z[1], u0 + u, v0, tone(m, 1, k, tint)); q(2, X[2], Y[2], Z[2], u0 + u, v0 + v, tone(m, 2, k, tint)); q(3, X[3], Y[3], Z[3], u0, v0 + v, tone(m, 3, k, tint)); m.face(KIT, false, Q, C);
    }
    static void stroke(MagicMesh m, int a, int b, float w, int c) { line(m, PX[a], PY[a], PZ[a], PX[b], PY[b], PZ[b], w, w, PLAIN, PLAIN, PLAIN, PLAIN, c); }
    static boolean turnedTo(MagicMesh m, int a, int b, int c, int d) {
        float ax = PX[c] - PX[a], ay = PY[c] - PY[a], az = PZ[c] - PZ[a], bx = PX[d] - PX[b], by = PY[d] - PY[b], bz = PZ[d] - PZ[b];
        return (ay * bz - az * by) * (m.eye(0) - PX[a]) + (az * bx - ax * bz) * (m.eye(1) - PY[a]) + (ax * by - ay * bx) * (m.eye(2) - PZ[a]) > 0;
    }
    static void take(int k, int p) { X[k] = PX[p]; Y[k] = PY[p]; Z[k] = PZ[p]; }
    static void cap(MagicMesh m, int l, boolean end, int id, int tint) {
        if (RS[l] < 1e-3f || RN[l] < 1e-3f) return; int o = l * K;
        for (int i = 1; i + 1 < K; i += 2) { take(0, o); take(1, o + (end ? i : (K - i) % K)); take(2, o + (end ? i + 1 : K - i - 1)); int j = Math.min(i + 2, K - 1); take(3, o + (end ? j : K - j)); skin(m, TL[end ? l - 1 : 0], id + i, tint); }
    }
    /** Draws the body that was laid down, at x y z in the frame D S N. */
    static void done(MagicMesh m, float x, float y, float z, int id, int tint) {
        float f = 1 / cos(PI / K); int R = rings; boolean edgeOn = turnK; turnK = false;
        for (int l = 0; l < R; l++) for (int i = 0; i < K; i++) {
            float a = TAU * (i + (edgeOn ? 0 : 0.5f)) / K, g = (edgeOn ? 1 : f) * (jag > 0 ? 1 - jag * rnd(l * 31 + i, id + 3) : 1), s = OS[l] + cos(a) * g * RS[l], n = ON[l] + sin(a) * g * RN[l], d = RD[l] + (jag > 0 ? jag * Math.min(RS[l], RN[l]) * (rnd(l * 17 + i, id + 9) - 0.5f) : 0); int p = l * K + i;
            PX[p] = x + dx * d + sx * s + nx * n; PY[p] = y + dy * d + sy * s + ny * n; PZ[p] = z + dz * d + sz * s + nz * n;
        }
        for (int l = 0; l + 1 < R; l++) for (int i = 0; i < K; i++) {
            int a = l * K + i, b = l * K + (i + 1) % K, c = b + K, d = a + K; if (!(VIS[a] = turnedTo(m, a, b, c, d))) continue; take(0, a); take(1, b); take(2, c); take(3, d); skin(m, TL[l], id * 13 + a, tint);
        }
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, along = ex * dx + ey * dy + ez * dz; boolean low = !hollow && along < RD[0] && RS[0] > 1e-3f, high = !hollow && along > RD[R - 1] && RS[R - 1] > 1e-3f;
        if (low) cap(m, 0, false, id, tint); if (high) cap(m, R - 1, true, id + 7, tint);
        if (ink <= 0 || m.detail() < 0.4f) return; boolean fine = crest != 0 && m.detail() > 0.7f; int dark = heat > 0 ? blend(line, 0xFF5A1604, clamp(heat)) : line, lit = heat > 0 ? blend(crest, 0xFFFFE8A0, clamp(heat)) : crest;
        for (int l = 0; l < R; l++) for (int i = 0; i < K; i++) {
            int p = l * K + i, before = l * K + (i + K - 1) % K, next = l * K + (i + 1) % K;
            if (l + 1 < R) { if (VIS[p] != VIS[before]) stroke(m, p, p + K, ink, dark); else if (fine && VIS[p] && K < 7) stroke(m, p, p + K, ink * 0.45f, lit); }
            if (RS[l] < 1e-3f) continue; boolean a = l == 0 ? low : VIS[p - K], b = l == R - 1 ? high : VIS[p]; if (a != b) stroke(m, p, next, ink, dark); else if (fine && a && l > 0 && l < R - 1) stroke(m, p, next, ink * 0.4f, lit);
        }
    }
    /** A block, half sizes a (along D) b c, middle at x y z. */
    static void box(MagicMesh m, float x, float y, float z, float a, float b, float c, int tile, int id, int tint) { if (a < 1e-3f) return; body(4, tile); ring(-a, b, c); ring(a, b, c); done(m, x, y, z, id, tint); }
    /** Upright frame, turned by yaw. */
    static void up(float yaw) { dx = 0; dy = 1; dz = 0; sx = cos(yaw); sy = 0; sz = sin(yaw); nx = dy * sz - dz * sy; ny = dz * sx - dx * sz; nz = dx * sy - dy * sx; }
    /** A rough lump. */
    static void lump(MagicMesh m, float x, float y, float z, float r, int tile, int id, int tint) {
        float j = jag; jag = Math.max(j, 0.28f); body(r > 0.35f ? 6 : 4, tile); if (r > 0.35f) { ring(-r * 0.85f, r * 0.5f, r * 0.45f); ring(-r * 0.2f, r, r * 0.9f); ring(r * 0.45f, r * 0.85f, r * 0.8f); ring(r * 0.9f, r * 0.4f, r * 0.4f); } else { ring(-r * 0.8f, r * 0.7f, r * 0.55f); ring(r * 0.8f, r * 0.6f, r * 0.7f); } done(m, x, y, z, id, tint); jag = j;
    }
    /** Pieces thrown from x y z: they fly, tumble, bounce once and lie until {@code stay}, then sink away. kind 0 lumps, 1 splinters, 2 plates, 3 broken blocks. */
    static void pieces(MagicMesh m, float x, float y, float z, float e, float stay, int many, float wide, float lift, float size, int kind, int tile, int salt, int tint) {
        if (e < 0 || e > stay) return; float w = ink; ink = w * 0.7f; int c = crest; crest = 0;
        for (int i = 0, n = m.some(many, many / 3 + 1); i < n; i++) {
            float a = TAU * (i + rnd(i, salt)) / n, v = wide * (0.35f + 0.65f * rnd(i, salt + 1)), u = lift * (0.45f + 0.55f * rnd(i, salt + 2)), g = 0.055f, h = y - G, land = (u + (float) Math.sqrt(u * u + 2 * g * h)) / g, r = size * (0.45f + 0.75f * rnd(i, salt + 3)), t = Math.min(e, land), far = v * 6 * (1 - (float) Math.exp(-t / 6)), py = y + u * t - g * t * t / 2, o = e - land;
            if (o > 0) { float hop = u * 0.35f + 0.08f, air = 2 * hop / g; far += v * 0.25f * clamp(o / air); py = G + Math.max(0, hop * o - g * o * o / 2); }
            float gone = 1 - smooth((e - stay * (0.7f + 0.15f * rnd(i, salt + 4))) / (stay * 0.15f)); if (gone <= 0.02f) continue; float spin = Math.min(e, land + 4) * (0.25f + 0.3f * rnd(i, salt + 5)) * (i % 2 * 2 - 1);
            aim(cos(spin + i), sin(spin * 0.8f + i * 2) * (o > 0 ? 0.25f : 1), sin(spin + i), spin); r *= gone; float X0 = x + cos(a) * far, Z0 = z + sin(a) * far; py = Math.max(py, G + r * (kind == 0 || kind == 3 ? 0.45f : 0.12f));
            if (kind == 0) lump(m, X0, py, Z0, r, tile, salt + i, tint); else if (kind == 1) { body(4, tile); ring(-r, 0, 0); ring(-r * 0.2f, r * 0.26f, r * 0.16f); ring(r * 1.2f, 0, 0); done(m, X0, py, Z0, salt + i, tint); } else if (kind == 3) { float j = jag; jag = 0.16f; box(m, X0, py, Z0, r, r * 0.8f, r * 0.62f, tile, salt + i, tint); jag = j; } else box(m, X0, py, Z0, r, r * 0.7f, r * 0.13f, tile, salt + i, tint);
        }
        ink = w; crest = c;
    }
    static boolean turnK, hollow;
    /** The torn ground: dark cracks out of x z. */
    static void scar(MagicMesh m, float x, float z, float r, float k, int salt, int c) { if (k > 0.02f) m.sign(CRACK, false, x, G + 0.02f, z, 0, 1, 0, r, salt * 1.3f, alpha(c, k)); }
    // ------------------------------------------------------------------ sparks, chain, dust of a blow
    /** Sparks struck out of x y z: they fly on an arc, stretched along their way. */
    static void sparks(MagicMesh m, float x, float y, float z, float e, float life, int many, float wide, float up, int salt, int c) {
        if (e < 0 || e > life) return;
        for (int i = 0, n = m.some(many, many / 3 + 1); i < n; i++) {
            float L = life * (0.45f + 0.55f * rnd(i, salt)); if (e > L) continue; float a = TAU * (i + rnd(i, salt + 1)) / n, v = wide * (0.3f + 0.7f * rnd(i, salt + 2)), u = up * (0.2f + 0.8f * rnd(i, salt + 3)) , q = 7 * (1 - (float) Math.exp(-e / 7)), b = (float) Math.exp(-e / 7), py = y + u * q - 0.022f * e * e; if (py < G) continue;
            float vx = cos(a) * v * b, vy = u * b - 0.044f * e, vz = sin(a) * v * b, k = 1 - smooth(e / L); m.streak(STREAK, true, x + cos(a) * v * q, py, z + sin(a) * v * q, -vx * 1.3f, -vy * 1.3f, -vz * 1.3f, 0.035f * (0.5f + k), 0, blend(c, 0xFFFFF4D0, k) & 0xFFFFFF | (int) (255 * k) << 24);
        }
    }
    /** Slabs of the ground heaved up in a ring, leaning outward. */
    static void slabs(MagicMesh m, float x, float z, float r, float e, float stay, int many, float size, int tile, int salt, int tint) {
        if (e < 0 || e > stay) return; float k = pop(e / 2.5f) * (1 - smooth((e - stay * 0.75f) / (stay * 0.25f))); if (k < 0.03f) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float a = TAU * (i + 0.6f * rnd(i, salt)) / n, s = size * (0.6f + 0.6f * rnd(i, salt + 1)), c = cos(a), o = sin(a); aim(c * 0.75f, 0.85f, o * 0.75f, 0.2f * (rnd(i, salt + 2) - 0.5f)); jag = 0.18f; body(4, tile); ring(-s, s * 0.8f, s * 0.22f); ring(s * 0.75f, s * 0.6f, s * 0.16f); done(m, x + c * r, G + s * (0.75f * k - 0.55f), z + o * r, salt + i, tint); jag = 0; }
    }
    // ------------------------------------------------------------------ current and wire
    static final int VOLT = 0xFF58D4EE;
    static final float[] AX = new float[12], AY = new float[12], AZ = new float[12];
    /** A jagged arc from a to b, white with a blue-green edge; a new {@code seed} is a new way. k = how strong, w = half its width. */
    static void arc(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float wild, float w, int seed, float k) {
        if (k < 0.05f) return; int n = m.detail() > 0.6f ? 7 : 4; float L = len(bx - ax, by - ay, bz - az); wild *= Math.min(1, L / 3);
        for (int i = 0; i <= n; i++) { float f = (float) i / n, o = i == 0 || i == n ? 0 : wild; AX[i] = ax + (bx - ax) * f + o * (rnd(i, seed) * 2 - 1); AY[i] = ay + (by - ay) * f + o * (rnd(i, seed + 31) * 2 - 1); AZ[i] = az + (bz - az) * f + o * (rnd(i, seed + 67) * 2 - 1); m.point(AX[i], AY[i], AZ[i], w * 5, alpha(VOLT, 0.55f * k)); }
        m.ribbon(SOFT, true, 0, 0.5f); int c = blend(VOLT, WHITE, 0.45f + 0.55f * k); for (int i = 0; i < n; i++) line(m, AX[i], AY[i], AZ[i], AX[i + 1], AY[i + 1], AZ[i + 1], w * k, w * k, PLAIN, PLAIN, PLAIN, PLAIN, c);
        if (n < 7) return; int j = 2 + seed % 3; float f = 0.35f * L; line(m, AX[j], AY[j], AZ[j], AX[j] + f * (rnd(5, seed) - 0.5f) + (bx - ax) * 0.12f, AY[j] + f * (rnd(6, seed) - 0.5f), AZ[j] + f * (rnd(7, seed) - 0.5f) + (bz - az) * 0.12f, w * 0.7f * k, 0, PLAIN, PLAIN, PLAIN, PLAIN, c);
    }
    /** Wire from a to b, hanging through by {@code sag}: a dark strand with a bright one in it. */
    static void wire(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float sag, float w, int tint) {
        int n = m.detail() > 0.6f ? 6 : 3; float px = ax, py = ay, pz = az; for (int i = 1; i <= n; i++) { float f = (float) i / n, x = ax + (bx - ax) * f, y = ay + (by - ay) * f - sag * 4 * f * (1 - f), z = az + (bz - az) * f; line(m, px, py, pz, x, y, z, w * 1.5f, w * 1.5f, PLAIN, PLAIN, PLAIN, PLAIN, shade(tint, 0.85f + 0.25f * (i % 2))); px = x; py = y; pz = z; }
    }
    /** Wire wound along D from x y z: length L, radius r0 to r1; {@code live}: where along it (0..1) a glint runs, below 0 none. */
    static void coil(MagicMesh m, float x, float y, float z, float L, float r0, float r1, float turns, float w, float turn, float live, int tint) {
        int n = Math.max(6, (int) (turns * (m.detail() > 0.6f ? 9 : 6))); float px = 0, py = 0, pz = 0;
        for (int i = 0; i <= n; i++) { float f = (float) i / n, a = turn + TAU * turns * f, r = mix(r0, r1, f), c = cos(a) * r, s = sin(a) * r, d = L * f, X0 = x + dx * d + sx * c + nx * s, Y0 = y + dy * d + sy * c + ny * s, Z0 = z + dz * d + sz * c + nz * s; if (i > 0) { float l = 0.55f + 0.5f * clamp(0.5f + 0.5f * (cos(a) * sy + sin(a) * ny) + 0.3f * (cos(a) * sz + sin(a) * nz)), g = live < 0 ? 0 : clamp(1 - Math.abs(f - live) * 7); line(m, px, py, pz, X0, Y0, Z0, w * 1.35f, w * 1.35f, PLAIN, PLAIN, PLAIN, PLAIN, blend(shade(tint, l * 1.15f), 0xFFE8FCFF, g)); } px = X0; py = Y0; pz = Z0; }
    }
    /** Every drawing starts with cool, polished copper. */
    private static void cool(float ground) { G = ground; gloss = 0.6f; heat = 0; jag = 0; ink = 0.018f; line = 0xFF2A120C; crest = EDGE; DENSE = 0.7f; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        cool(-1.5f);
        switch (spell) {
            case STRIKE -> strike(m, t, len);
            case HOP, BULWARK, FIELD -> hop(m, t, dur, len, spell == HOP ? 1 : 0.8f);
            case MACE -> swing(m, t, len);
            case BIND -> bind(m, t, dur, len);
            case RAIL -> { G = -0.97f; rail(m, t, dur, len); }
            case TEMPEST -> { if (len > 10) bolt(m, t, len); else hop(m, t, dur, len, 0.8f); }
            case RESTORE -> gift(m, t, dur, len);
            case SPARK -> ball(m, t, len);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        cool(0.03f);
        switch (spell) {
            case MACE -> shock(m, t, dur, r);
            case BLIGHT -> blight(m, t, dur, r);
            case BULWARK -> bulwark(m, t, dur, r);
            case FIELD -> field(m, t, dur, r);
            case TEMPEST -> tempest(m, t, dur, r);
            case RESTORE -> restore(m, t, dur, r);
            case ROD -> rod(m, t, dur, r);
            case ULTIMATE -> ultimate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        cool(-0.97f);
        switch (spell) {
            case STRIKE -> flat(m, t, dur);
            case HOP -> shocked(m, t, dur);
            case MACE -> fallen(m, t, dur, p);
            case BLIGHT -> { ringDust(m, 0, 0, 3.4f * p, t, dur, 16, VERDI, 3); pieces(m, 0, G + 0.2f, 0, t, dur, 18, 2.2f * p, 0.5f, 0.2f, 2, PATINA, 5, WHITE); flash(m, 0, G + 0.5f, 0, 1.6f * p, t, 3, 0xA080E8C8); }
            case RAIL -> { ringDust(m, 0, 0, 1.0f * p, t, dur, 12, DUST, 7); sparks(m, 0, G + 0.15f, 0, t, 10, 22, 0.28f, 0.2f, 8, HOT); star(m, 0, G + 0.12f, 0, 1.6f * p, t, 9, 6, 0.02f, 3); }
            case EDGED -> edge(m, t, dur);
            case PLATING, RESTORE -> plating(m, t, dur);
            case BULWARK -> { ringDust(m, 0, 0, 2.2f, t, dur, 14, DUST, 4); pieces(m, 0, G + 0.1f, 0, t, dur, 14, 1.6f, 0.5f, 0.17f, 0, SOIL, 5, EARTH); }
            case FIELD -> { star(m, 0, G + 0.2f, 0, 2.6f * p, t, 9, 9, 0.025f, 5); flash(m, 0, G + 0.4f, 0, 0.9f * p, t, 3, 0xB090E8FF); sparks(m, 0, G + 0.2f, 0, t, 12, 18, 0.35f, 0.35f, 6, HOT); }
            case TEMPEST -> struck(m, t, dur, p, 4.6f);
            case SPARK -> jolt(m, t, dur, p);
            case PULSE -> pulse(m, t, dur, p);
            case ROD -> struck(m, t, dur, p, 2.4f);
            default -> { return false; }
        }
        return true;
    }
    // ------------------------------------------------------------------ parts
    /** Arcs that shoot out over the ground from one spot. */
    static void star(MagicMesh m, float x, float y, float z, float r, float e, float life, int many, float w, int salt) {
        if (e < 0 || e > life) return; float k = 1 - smooth((e - life * 0.4f) / (life * 0.6f)), o = ease(e / 2); for (int i = 0, n = m.some(many, many / 2 + 1); i < n; i++) { float a = TAU * (i + rnd(i, salt)) / n, d = r * o * (0.6f + 0.4f * rnd(i, salt + (int) e)); arc(m, x, y, z, x + cos(a) * d, G + 0.06f, z + sin(a) * d, 0.45f, w, salt + i * 5 + (int) e * 11, k); }
    }
    /** A copper rod standing (frame set): foot spike, wound shaft, three collars, a ball on top. L its height. */
    static void mast(MagicMesh m, float x, float y, float z, float L, float w, float live, int id, int tint) {
        body(6, PLATE); ring(-0.12f * L, 0, 0); ring(0, w * 1.1f, w * 1.1f); tl = WOUND; ring(L * 0.03f, w, w); tl = PLATE; ring(L * 0.42f, w * 0.85f, w * 0.85f); ring(L * 0.43f, w * 1.7f, w * 1.7f); tl = WOUND; ring(L * 0.47f, w * 1.7f, w * 1.7f); tl = PLATE; ring(L * 0.48f, w * 0.8f, w * 0.8f); tl = WOUND; ring(L * 0.76f, w * 0.7f, w * 0.7f); tl = PLATE; ring(L * 0.77f, w * 1.6f, w * 1.6f); ring(L * 0.80f, w * 1.6f, w * 1.6f); ring(L * 0.81f, w * 0.55f, w * 0.55f); ring(L * 0.94f, w * 0.45f, w * 0.45f); done(m, x, y, z, id, tint);
        float h = L * 0.96f, X0 = x + dx * h, Y0 = y + dy * h, Z0 = z + dz * h; float hh = heat; heat = Math.max(heat, clamp(live) * 0.7f); body(6, HAMMERED); float R = w * 1.7f; ring(-R, R * 0.45f, R * 0.45f); ring(-R * 0.3f, R, R); ring(R * 0.4f, R * 0.95f, R * 0.95f); ring(R, R * 0.35f, R * 0.35f); done(m, X0, Y0, Z0, id + 3, tint); heat = hh;
        if (live > 0.02f) m.sprite(SOFT, true, X0, Y0, Z0, R * (2.5f + live), 0, alpha(VOLT, 0.5f * clamp(live)));
    }
    /** The big-headed polearm along the frame: end knob, wound shaft, head with four flanges and a crown. x y z = its lower end. */
    static void mace(MagicMesh m, float x, float y, float z, float L, float s, int id, int tint) {
        body(6, WOUND); ring(0, s * 0.10f, s * 0.10f); ring(L * 0.25f, s * 0.11f, s * 0.11f); tl = PLATE; ring(L * 0.26f, s * 0.19f, s * 0.19f); ring(L * 0.29f, s * 0.19f, s * 0.19f); tl = WOUND; ring(L * 0.30f, s * 0.12f, s * 0.12f); ring(L - s * 0.9f, s * 0.13f, s * 0.13f); done(m, x, y, z, id, tint); body(4, RIVETS); ring(-s * 0.18f, s * 0.05f, s * 0.05f); ring(0, s * 0.2f, s * 0.2f); ring(s * 0.14f, s * 0.1f, s * 0.1f); done(m, x, y, z, id + 1, tint);
        float h = L, X0 = x + dx * h, Y0 = y + dy * h, Z0 = z + dz * h; body(8, PLATE); ring(-s, s * 0.22f, s * 0.22f); ring(-s * 0.85f, s * 0.42f, s * 0.42f); tl = HAMMERED; ring(-s * 0.7f, s * 0.42f, s * 0.42f); ring(-s * 0.55f, s * 0.60f, s * 0.60f); tl = PLATE; ring(s * 0.45f, s * 0.72f, s * 0.72f); ring(s * 0.62f, s * 0.78f, s * 0.78f); ring(s * 0.78f, s * 0.5f, s * 0.5f); ring(s * 1.05f, 0, 0); done(m, X0, Y0, Z0, id + 2, tint);
        float ax = dx, ay = dy, az = dz, bx = sx, by = sy, bz = sz, cx = nx, cy = ny, cz = nz; for (int i = 0; i < 4; i++) { float a = i * 1.5708f + 0.78f, c = cos(a), o = sin(a), ux = bx * c + cx * o, uy = by * c + cy * o, uz = bz * c + cz * o; dx = ux; dy = uy; dz = uz; sx = ax; sy = ay; sz = az; nx = dy * sz - dz * sy; ny = dz * sx - dx * sz; nz = dx * sy - dy * sx; body(4, RIVETS); ring(s * 0.45f, s * 0.62f, s * 0.12f); ring(s * 0.95f, s * 0.42f, s * 0.09f, s * 0.06f, 0); ring(s * 1.18f, s * 0.10f, s * 0.05f, s * 0.1f, 0); done(m, X0, Y0, Z0, id + 5 + i, tint); }
        dx = ax; dy = ay; dz = az; sx = bx; sy = by; sz = bz; nx = cx; ny = cy; nz = cz;
    }
    /** A bent plate of armour or roofing, outside towards N; the corners curve back by {@code bend}. */
    static void curved(MagicMesh m, float x, float y, float z, float a, float b, float bend, int tile, int id, int tint) {
        float ax = sx, ay = sy, az = sz, cx = nx, cy = ny, cz = nz; for (int k = -1; k <= 1; k++) { float g = k * bend, c = cos(g), s = sin(g), o = k * b * 0.64f, q = -Math.abs(k) * b * 0.32f * sin(bend); sx = ax * c - cx * s; sy = ay * c - cy * s; sz = az * c - cz * s; nx = cx * c + ax * s; ny = cy * c + ay * s; nz = cz * c + az * s; box(m, x + ax * o + cx * q, y + ay * o + cy * q, z + az * o + cz * q, a, b * 0.35f, b * 0.07f + 0.012f, tile, id + k + 1, tint); }
        sx = ax; sy = ay; sz = az; nx = cx; ny = cy; nz = cz;
    }
    // ------------------------------------------------------------------ Copper Strike
    /** A lump of native copper, thrown: it turns over heavily, sheds crumbs, small arcs lick over it. */
    private static void strike(MagicMesh m, float t, float len) {
        float head = Math.min(len, 0.9f + 1.6f * t), at = 1 - smooth(head / 6), y = -0.24f * at, z = 0.30f * at, R = 0.36f * (own(m, 0, 0) ? 0.35f + 0.65f * smooth(t / 2.6f) : 1) * pop((t + 0.4f) / 1.2f); star(m, 0.75f, -0.32f, 0.34f, 0.3f, t, 4, 4, 0.006f, 2); if (head >= len) return;
        aim(cos(t * 0.7f), sin(t * 0.7f), 0.35f, t * 0.3f); float x = head - R; lump(m, x, y, z, R, NATIVE, 3, COPPER); float c = cos(t * 0.7f + 1), s = sin(t * 0.7f + 1); lump(m, x + c * R * 0.7f, y + s * R * 0.7f, z + R * 0.3f, R * 0.45f, NATIVE, 5, COPPER); lump(m, x - c * R * 0.6f, y - s * R * 0.7f, z - R * 0.4f, R * 0.5f, AGED, 7, WHITE);
        for (int i = 0; i < 7; i++) { float a = 0.35f + 0.42f * i, X = x - a * 1.6f, d = 0.16f + 0.05f * i; if (X < 0.8f) break; float g = 2.2f * i; aim(cos(g + t), sin(g), 0.4f, t); box(m, X, y + sin(g) * d - 0.02f * i * i * 0.3f, z + cos(g) * d, 0.07f, 0.055f, 0.045f, NATIVE, i, COPPER); }
        int q = (int) (t * 1.5f); arc(m, x - R * 1.1f, y + R * 0.5f, z - R * 0.5f, x + R, y - R * 0.7f, z + R * 0.6f, 0.35f, 0.012f, q * 7, 0.9f); arc(m, x - 2.2f, y, z, x - R, y + 0.1f, z, 0.35f, 0.012f, q * 5 + 1, 0.7f); for (int i = 0; i < 4; i++) { float a = 1.57f * i + 0.4f; m.streak(STREAK, false, x - 0.2f, y + sin(a) * R, z + cos(a) * R, -1.7f, 0, 0, 0.05f, 0, 0x90FFD0A0); }
    }
    /** It hits like a bell clapper: the lump is beaten to a flat cake, hangs a moment, drops and breaks. */
    private static void flat(MagicMesh m, float t, float dur) {
        float k = ease(t / 1.8f), e = t - 5, fall = e > 0 ? 0.05f * e * e : 0, Y = 0.1f - fall; boolean down = Y < G + 0.15f; flash(m, -0.35f, 0.1f, 0, 0.9f, t, 3, 0xC0FFC890); star(m, -0.3f, 0.1f, 0, 1.1f, t, 6, 6, 0.014f, 4); sparks(m, -0.4f, 0.1f, 0, t, 12, 22, 0.24f, 0.22f, 5, HOT); ringDust(m, 0, 0, 0.8f, t, 10, 8, DUST, 4);
        if (!down) { aim(1, -0.3f * clamp(e / 4), 0, e > 0 ? e * 0.08f : 0); jag = 0.16f; body(8, NATIVE); float R = mix(0.36f, 0.62f, k), h = mix(0.36f, 0.09f, k); ring(-h, R * 0.55f, R * 0.55f); ring(-h * 0.4f, R, R); ring(h * 0.5f, R * 0.95f, R * 0.95f); ring(h, R * 0.4f, R * 0.4f); done(m, -0.42f, Y, 0, 4, COPPER); jag = 0; } else pieces(m, -0.42f, G + 0.15f, 0, t - 9.6f, dur - 9.6f, 9, 0.6f, 0.2f, 0.2f, 0, NATIVE, 8, COPPER);
        pieces(m, -0.3f, 0.1f, 0, t, dur, 10, 1.0f, 0.4f, 0.11f, 0, NATIVE, 9, COPPER);
    }
    // ------------------------------------------------------------------ Conduction Arc (and every link of the other pages)
    /** The charge jumps from stud to stud: copper studs shoot out on the line, the arc zigzags over them, then they drop. */
    private static void hop(MagicMesh m, float t, float dur, float len, float s) {
        int n = Math.max(2, Math.min(6, Math.round(len / 2.4f))); float in = smooth(t / 1.2f), off = t - dur * 0.55f, k = (1 - smooth((t - dur * 0.35f) / (dur * 0.4f))) * (0.75f + 0.25f * rnd((int) (t * 2), 4)), px = 0.75f * Math.min(1, len / 4), py = -0.02f, pz = 0.30f * Math.min(1, len / 4);
        for (int i = 1; i <= n; i++) {
            float f = (float) i / n, x = i == n ? len : len * f, w = i == n ? 0 : 0.42f * s, y = w * (i % 2 * 2 - 1) * (0.6f + 0.4f * rnd(i, 3)), z = w * (rnd(i, 5) * 2 - 1); if (f > in * 1.3f) break; arc(m, px, py, pz, x, y, z, 0.24f * s, 0.030f * s, (int) (t * 2) * 13 + i, k);
            if (i < n) { float fall = off > 0 ? 0.05f * off * off : 0; aim(cos(t * 0.5f + i), sin(t * 0.5f + i), 0.5f, t * 0.4f); float r = 0.13f * s * Math.min(1, far(m, x, y, z) / 2.5f); body(6, WOUND); ring(-r * 1.5f, r * 0.25f, r * 0.25f); ring(-r * 0.7f, r, r); ring(r * 0.7f, r, r); ring(r * 1.5f, r * 0.25f, r * 0.25f); done(m, x, Math.max(G + 0.08f, y - fall), z, i, COPPER); m.sprite(SOFT, true, x, y, z, 0.45f * s, 0, alpha(VOLT, 0.6f * k)); }
            px = x; py = y; pz = z;
        }
        if (t < 3) flash(m, 0.8f * Math.min(1, len / 4), -0.1f, 0.25f, 0.3f, t, 3, 0xA0A0F0FF);
    }
    /** Two copper hoops close round the body, above and below, and the arc runs between them; then they drop. */
    private static void shocked(MagicMesh m, float t, float dur) {
        float on = pop(t / 1.6f), e = t - dur * 0.62f, k = 1 - smooth((t - dur * 0.45f) / (dur * 0.2f)); flash(m, 0, 0, 0, 0.7f, t, 2.5f, 0x90A8F0FF); up(0);
        if (e < 0) { for (int h = -1; h <= 1; h += 2) hoop(m, 0, h * 0.55f, 0, 0.52f * (1.7f - 0.7f * on), 0.055f, 9, WOUND, COPPER, t * 0.1f * h); for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + (int) (t * 1.4f) * 0.9f; arc(m, cos(a) * 0.52f, 0.55f, sin(a) * 0.52f, cos(a + 0.7f) * 0.52f, -0.55f, sin(a + 0.7f) * 0.52f, 0.32f, 0.018f, (int) (t * 2) * 7 + i, k); } }
        else for (int h = -1; h <= 1; h += 2) pieces(m, 0, h * 0.55f, 0, e, dur * 0.38f, 6, 0.35f, 0.05f, 0.11f, 2, WOUND, 5 + h, COPPER); sparks(m, 0, 0.2f, 0, t, 9, 14, 0.2f, 0.2f, 3, HOT);
    }
    /** A hoop of straight pieces lying level. */
    static void hoop(MagicMesh m, float x, float y, float z, float R, float w, int n, int tile, int tint, float turn) { for (int i = 0; i < n; i++) { float a = turn + TAU * i / n; aim(-sin(a), 0, cos(a), 0); box(m, x + cos(a) * R, y, z + sin(a) * R, R * (float) Math.tan(PI / n) * 1.02f, w * 0.6f, w, tile, i, tint); } }
    // ------------------------------------------------------------------ Red Shine Mace
    /** The mace is drawn out of glowing copper high over the mage's shoulder and swung down: its head reaches the end of the line at 9. */
    private static void swing(MagicMesh m, float t, float len) {
        if (t > 9.3f) return; float side = own(m, 0, 0) ? 1.3f : 0, s = 1.05f, L = Math.max(3.4f, Math.min(6.2f, len * 0.75f)), px = len - L, gy = -1.0f, grow = pop(t / 3), f = clamp((t - 4.5f) / 4.5f), an = 1.95f - (1.95f - 0.02f) * f * f * f; heat = 0.85f - 0.25f * f; glow = 0xFFFF6A34; if (own(m, 0, 0) && px < 1.2f) px = Math.min(px, 1.2f);
        aim(cos(an), sin(an), 0, 0); float l = L * (0.35f + 0.65f * grow), z0 = side * (1 - f); mace(m, px, gy, z0, l, s * grow, 3, COPPER); float hx = px + dx * l, hy = gy + dy * l; m.sprite(SOFT, true, hx, hy, z0, 1.9f * grow, 0, alpha(0xFFFF5A2A, 0.35f));
        for (int i = 0; i < m.some(14, 6) && t < 4.5f; i++) { float q = clamp((t - 0.15f * i) / 2.4f), a = 2.4f * i; if (q <= 0 || q >= 1) continue; float d = 2.2f * (1 - q * q); aim(cos(a), sin(a), 0.4f, t); box(m, hx + cos(a) * d, hy + sin(a) * d, sin(a * 1.7f) * d, 0.14f, 0.10f, 0.03f, PLATE, i, COPPER); }
        if (f > 0.15f) { aim(cos(an), sin(an), 0, 0); float back = 0.75f * f; for (int k = 0; k < 3; k++) { for (int i = 0; i <= 8; i++) { float a = an + back * i / 8, R = l * (0.72f + 0.16f * k); m.point(px + cos(a) * R, gy + sin(a) * R, 0, 0.16f * (1 - i / 8f), alpha(k == 1 ? 0xFFFFE0A0 : 0xFFFF7A3A, 0.7f * (1 - i / 8f))); } m.ribbon(RIBBON, true, 1, 0); } }
        sparks(m, hx, hy, 0, t % 5, 5, 8, 0.12f, 0.1f, (int) (t / 5) + 3, HOT);
    }
    /** The head stands in its crater, the shaft trembles; it cools, then the copper cracks and falls apart. */
    private static void fallen(MagicMesh m, float t, float dur, float p) {
        float s = 1.05f, end = dur * 0.58f, e = t - end, w = Math.max(1, p), q = 0.05f * sin(t * 2.6f) * (float) Math.exp(-t / 3); G = -0.97f; heat = 0.75f * (1 - smooth(t / 14)); glow = 0xFFFF6A34; flash(m, 0, G + 0.7f, 0, 2.2f, t, 4, 0xC8FFB070); sparks(m, 0, G + 0.5f, 0, t, 16, 34, 0.55f, 0.5f, 5, HOT);
        if (e < 0) { aim(1, -0.06f + q, 0, 0); mace(m, -4.6f, G + 0.62f - q * 4.6f, 0, 4.6f, s, 3, COPPER); } else { heat = 0; pieces(m, 0, G + 0.6f, 0, e, dur - end, 12, 0.9f, 0.2f, 0.34f, 3, HAMMERED, 8, COPPER); for (int i = 0; i < 4; i++) pieces(m, -1.2f - 0.9f * i, G + 0.6f, 0, e, dur - end, 3, 0.3f, 0.1f, 0.24f, 1, WOUND, 20 + i * 4, COPPER); }
    }
    /** What the blow does to the ground: slabs, crack, a ring of dust, the charge running off in it. */
    private static void shock(MagicMesh m, float t, float dur, float r) {
        gloss = 0; crest = 0; slabs(m, 0, 0, r * 0.62f, t, dur, 13, 0.62f, SOIL, 6, EARTH); pieces(m, 0, G + 0.1f, 0, t, dur, 16, r * 0.75f, 0.7f, 0.24f, 0, SOIL, 8, EARTH); scar(m, 0, 0, r, 0.85f * (1 - smooth((t - dur + 6) / 6)), 2, 0xFF241812); ringDust(m, 0, 0, r * 0.9f, t, dur * 0.8f, 18, DUST, 4); star(m, 0, G + 0.3f, 0, r, t - 1, 10, 8, 0.02f, 6);
    }
    // ------------------------------------------------------------------ Copper Wire Bind
    /** Five wires fly from the fingertips, wind round arms and body, are drawn tight, and glints of charge run along them; at the end they snap and fall in rings. */
    private static void bind(MagicMesh m, float t, float dur, float len) {
        float f = ease(t / 3), end = dur - 11, e = t - end, tight = smooth((t - 3) / 4), let = clamp((t - 8) / 3); boolean me = own(m, 0, 0);
        if (let < 1) for (int i = 0; i < 5; i++) { float o = (i - 2) * 0.5f, hx = 0.78f, hy = -0.34f + 0.03f * i, hz = 0.24f + 0.05f * i, X = hx + (len - 0.4f - hx) * f, Y = 0.75f * sin(PI * f) * (i % 2 * 2 - 1) * 0.4f + (i - 2) * 0.24f * f, Z = o * f * 0.7f; if (let > 0) { hx = mix(hx, X, let); hy = mix(hy, Y, let) - 0.3f * let; hz = mix(hz, Z, let); } wire(m, hx, hy, hz, X, Y, Z, 0.35f * (1 - tight) + 0.3f * let, 0.012f, COPPER); if (f < 1) { aim(1, 0, 0, t); box(m, X, Y, Z, 0.08f, 0.04f, 0.04f, PLATE, i, COPPER); } }
        if (t < 2.4f) return; float in = clamp((t - 2.4f) / 3); G = -0.9f;
        if (e < 0) {
            float R = mix(0.70f, 0.44f, tight) + 0.012f * sin(t * 1.9f), live = ((t - 6) % 12) / 7; up(t * 0.0f); dy = 1; coil(m, len, -0.80f, 0, 1.55f * in, R * 0.9f, R, 5.5f * in + 0.1f, 0.020f, 0.4f, t > 6 ? live : -1, COPPER); up(0.7f); coil(m, len, 0.72f, 0, -1.4f * in, R * 1.05f, R * 0.95f, 3.5f * in + 0.1f, 0.014f, 2.4f, -1, shade(COPPER, 0.8f));
            if (t > 6 && live < 1) { float y = -0.8f + 1.55f * live, a = t * 1.3f; arc(m, len + cos(a) * R, y, sin(a) * R, len + cos(a + 2) * R, y + 0.4f, sin(a + 2) * R, 0.25f, 0.014f, (int) t * 5, 0.9f); }
            for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + 0.5f, k = smooth((t - 5) / 2); wire(m, len + cos(a) * R, -0.2f, sin(a) * R, len + cos(a) * 1.15f * k, G + 0.05f, sin(a) * 1.15f * k, 0.12f * (1 - tight), 0.014f, COPPER); if (k > 0.9f) { aim(cos(a) * 0.4f, -1, sin(a) * 0.4f, 0); box(m, len + cos(a) * 1.15f, G + 0.08f, sin(a) * 1.15f, 0.14f, 0.05f, 0.05f, PLATE, i, DEEP); } }
        } else { up(0); float g = Math.min(1, e * e / 30); for (int i = 0; i < 6; i++) { float y = mix(-0.7f + 0.28f * i, G + 0.05f + 0.04f * i, g), R = 0.46f + 0.25f * g + 0.05f * (i % 2), k = 1 - smooth((e - 7) / 4); if (k > 0.05f) coil(m, len + 0.1f * g * cos(i), y, 0.1f * g * sin(i), 0.05f, R * k, R * k, 0.86f, 0.018f, i * 1.9f, -1, COPPER); } sparks(m, len, 0.1f, 0, e, 8, 12, 0.2f, 0.16f, 6, HOT); }
    }
    // ------------------------------------------------------------------ Verdigris Blight
    /** A crust of copper creeps out over the ground, bright at its rim, and turns green behind it; it swells into blisters that burst with every pulse and at last breaks up. */
    private static void blight(MagicMesh m, float t, float dur, float r) {
        float end = dur - 14, e = t - end; gloss = 0.15f; int n = m.some(64, 26);
        for (int i = 0; i < n; i++) {
            float o = (float) Math.sqrt((i + 0.6f) / n), a = 2.4f * i, d = r * o * 0.96f, b = t - 7 * o - 0.8f * rnd(i, 4); if (b < 0) continue; float s = r * 0.15f * (0.8f + 0.5f * rnd(i, 3)) * pop(b / 2.5f), age = smooth((b - 2) / 6), sink = e > 0 ? smooth((e - 6 * rnd(i, 7)) / 7) : 0; if (sink > 0.97f) continue;
            jag = 0.3f; aim(0.10f * cos(a) + 0.4f * sink * cos(i), 1, 0.10f * sin(a) + 0.4f * sink * sin(i), i); crest = age < 0.6f ? EDGE : 0xFFC8F4E0; body(5, age > 0.45f ? PATINA : NATIVE); ring(-0.05f, s, s * 0.85f); ring(0.05f + 0.10f * rnd(i, 5) * age, s * 0.72f, s * 0.6f); done(m, cos(a) * d, G + 0.03f - 0.25f * sink, sin(a) * d, i, age > 0.45f ? blend(COPPER, WHITE, smooth((age - 0.45f) * 2.4f)) : COPPER);
        }
        jag = 0; crest = 0xFFC8F4E0;
        for (int k = 0; k < 3; k++) { float at = 20 * (k + 1), b = t - at; for (int i = 0; i < 5; i++) { float a = TAU * (i + 0.37f * k) / 5 + k, d = r * (0.28f + 0.5f * rnd(i, k * 7)), x = cos(a) * d, z = sin(a) * d, g = smooth((b + 14) / 13), s = 0.42f * g; if (b < 0 && s > 0.04f) { up(a); jag = 0.12f; body(6, PATINA); ring(0, s, s); ring(s * 0.7f, s * 0.9f, s * 0.9f); ring(s * 1.25f, s * 0.35f, s * 0.35f); done(m, x, G, z, i + k * 9, blend(WHITE, 0xFFE8FFD0, g)); jag = 0; } else if (b >= 0 && b < 16) { pieces(m, x, G + 0.3f, z, b, 14, 5, 0.6f, 0.45f, 0.13f, 2, PATINA, i * 5 + k, WHITE); for (int j = 0; j < 3; j++) { float q = b / 15; m.sprite(SMOKE, false, x + 0.3f * sin(j * 2 + i) * q * 2, G + 0.4f + (0.7f + 0.3f * j) * ease(q), z + 0.3f * cos(j * 2 + i) * q * 2, 0.30f + 0.45f * q, j + t * 0.03f, alpha(VERDI, 0.75f * (1 - q))); } } } }
        for (int i = 0; i < m.some(14, 5); i++) { float q = (t * 0.022f + rnd(i, 3)) % 1, a = 2.4f * i + 0.6f * q, d = r * (0.3f + 0.65f * rnd(i, 4)); if (t > 6) m.sprite(SMOKE, false, cos(a) * d, G + 0.2f + 0.9f * q, sin(a) * d, 0.35f + 0.3f * q, i + q, alpha(VERDI, 0.30f * sin(PI * q) * (e > 0 ? 1 - smooth(e / 10) : 1))); }
        if (e > 0) pieces(m, 0, G + 0.1f, 0, e, 14, 16, r * 0.6f, 0.14f, 0.2f, 2, PATINA, 9, WHITE);
    }
    // ------------------------------------------------------------------ Rail Dash
    /** Two rails unroll from a turning roll in two and a half ticks, sleepers snap under them, the charge chases along; behind the mage it all buckles and breaks. */
    private static void rail(MagicMesh m, float t, float dur, float len) {
        float go = 2.5f, f = clamp(t / go), x = len * f, end = dur - 11, e = t - end; int n = Math.max(3, Math.round(len / 0.95f)); boolean me = own(m, len, 0);
        for (int i = 0; i < n; i++) {
            float c = (i + 0.5f) / n * len, b = t - go * c / len; if (b < 0) continue; float drop = e - 5f * (1 - (float) i / n) * 0 - 4f * i / n; if (drop > 0) { if (i % 2 == 0) pieces(m, c, G + 0.1f, 0, drop, 7, 5, 0.35f, 0.16f, 0.19f, 1, PLATE, i * 5, COPPER); continue; }
            float k = pop(b / 1.2f), hop = 0.10f * sin(PI * clamp(b / 3)); aim(0, 0, 1, 0); box(m, c, G + 0.05f + hop, 0, 0.62f * k, 0.13f, 0.05f, CUT, i, DEEP); for (int s = -1; s <= 1; s += 2) { aim(1, 0, 0, 0); body(4, PLATE); float h = len / n * 0.5f; ring(-h, 0.035f, 0.055f); ring(h, 0.035f, 0.055f); done(m, c, G + 0.15f + hop, s * 0.40f, i * 2 + s, COPPER); }
            if (i % 2 == 0) dust(m, c, G + 0.25f + 0.05f * b, 0.7f * (rnd(i, 6) * 2 - 1), 0.25f + 0.05f * b, i, DUST, 0.6f * Math.max(0, 1 - b / 10));
        }
        if (f < 1) { float R = 0.42f * (1 - 0.6f * f) + 0.1f; dx = 0; dy = 0; dz = 1; float g = x / 0.35f; sx = cos(g); sy = -sin(g); sz = 0; nx = dy * sz - dz * sy; ny = dz * sx - dx * sz; nz = dx * sy - dy * sx; body(8, WOUND); ring(-0.52f, R, R); ring(0.52f, R, R); done(m, x, G + R + 0.05f, 0, 70, COPPER); sparks(m, x, G + 0.1f, 0, t % 1.2f, 3, 8, 0.2f, 0.2f, (int) t + 4, HOT); }
        for (int s = -1; s <= 1; s += 2) { float a = Math.max(0, x - 3.2f), b = t < go ? x : len, k = t < go ? 1 : 1 - smooth((t - go) / 7); for (int i = 0; i < 3; i++) { float p = t < go ? a + (b - a) * i / 3 : len * i / 3, q = t < go ? a + (b - a) * (i + 1) / 3 : len * (i + 1) / 3; arc(m, p, G + 0.24f, s * 0.40f, q, G + 0.24f, s * 0.40f, 0.20f, 0.02f, (int) (t * 2) * 5 + i + s, k); } if (t < go) m.streak(STREAK, true, x, G + 0.9f, s * 0.35f, -2.8f, 0, 0, 0.09f, 0, 0xB0B8F0FF); }
        for (int s = -1; s <= 1; s += 2) arc(m, len + 0.8f, G + 0.1f, s * 0.4f, len + 6.5f, G + 0.1f, s * 0.9f, 0.5f, 0.03f, (int) (t * 2) * 7 + s, (1 - smooth((t - 6) / 7)) * clamp(t / go));
        if (t >= go && e < 0) for (int s = -1; s <= 1; s += 2) { float k = pop((t - go) / 2); for (int j = 0; j < 4; j++) { float a = 0.5f * j * k; aim(cos(a), sin(a), 0, 0); float X = len + 0.1f + 0.24f * j - 0.05f * j * j * k, Y = G + 0.15f + 0.06f * j * j * k; box(m, X, Y, s * 0.40f, 0.14f, 0.04f, 0.05f, PLATE, 80 + j, COPPER); } }
    }
    // ------------------------------------------------------------------ Galvanic Edge
    /** A copper spring winds itself on each forearm, balls of copper hang before the fists, and the charge leaps between them; then the springs sink in and fly off as crumbs. */
    private static void edge(MagicMesh m, float t, float dur) {
        float on = ease(t / 5), shut = smooth((t - 6) / 3), e = t - (dur - 9), k = t < 5 ? 0.5f : 1 - smooth((t - dur + 10) / 5);
        for (int s = -1; s <= 1; s += 2) {
            float y = own(m, 0, 0) ? 0.30f : 0.12f, z = 0.42f * s; if (e < 0) { aim(1, 0.10f, 0, 0); coil(m, 0.32f, y, z, 0.62f * on, mix(0.34f, 0.17f, shut), mix(0.28f, 0.14f, shut), 5 * on + 0.1f, 0.018f, t * 0.25f * s, t > 6 ? (t % 7) / 5 : -1, COPPER); aim(1, 0, 0, t * 0.1f); float r = 0.10f * pop((t - 2) / 2); body(6, HAMMERED); ring(-r, r * 0.4f, r * 0.4f); ring(-r * 0.4f, r, r); ring(r * 0.4f, r, r); ring(r, r * 0.4f, r * 0.4f); if (r > 0.01f) done(m, 1.16f, y + 0.1f, z, 5 + s, COPPER); m.sprite(SOFT, true, 1.16f, y + 0.1f, z, 0.3f, 0, alpha(VOLT, 0.45f * k)); arc(m, 0.4f, y + 0.18f, z, 1.1f, y + 0.12f, z, 0.35f, 0.010f, (int) (t * 2) * 3 + s, k); }
            else pieces(m, 0.7f, y, z, e, 9, 7, 0.45f, 0.18f, 0.08f, 2, WOUND, 6 + s, COPPER);
        }
        if (t > 4 && e < 0) { arc(m, 1.16f, 0.22f, -0.42f, 1.16f, 0.22f, 0.42f, 0.40f, 0.018f, (int) (t * 2) * 11, k); if ((int) t % 3 == 0) arc(m, 1.16f, 0.22f, -0.42f, 1.16f, 0.22f, 0.42f, 0.7f, 0.010f, (int) t * 7 + 3, k * 0.8f); } sparks(m, 1.16f, 0.2f, 0, t - 8, 10, 18, 0.18f, 0.16f, 4, HOT); flash(m, 1.16f, 0.22f, 0, 0.35f, t - 8, 2.5f, 0x90B0F0FF);
        star(m, 0, G + 0.3f, 0, 1.3f, t - 8, 8, 5, 0.014f, 9);
    }
    // ------------------------------------------------------------------ Copper Plating
    /** Twelve bent plates fly in and are welded round the body one after the other, sparks at every seam; then they shut with a clang and are pressed into the skin. */
    /** Through his own eyes the plates hang two blocks round him until they shut: nearer nothing is drawn. */
    private static void plating(MagicMesh m, float t, float dur) {
        float shut = dur * 0.55f, e = t - shut;
        for (int i = 0; i < 12; i++) {
            int row = i / 4; float at = 0.3f + 0.75f * i, q = clamp((t - at) / 3.2f), a = TAU * (i % 4 + 0.5f * (row % 2)) / 4 + 0.6f, y = (row == 0 ? -0.62f : row == 1 ? -0.12f : 0.32f); if (q <= 0) continue; float in = ease(q), R = own(m, 0, 0) ? mix(mix(3.4f, 2.1f, in), 0.44f, smooth((e + 1.5f) / 3.5f)) : mix(2.1f, 0.60f, in) - 0.16f * smooth(e / 2.5f), s = 1 - smooth((e - 3) / 3), Y = y + (1 - in) * (0.7f - 0.3f * row); if (s < 0.05f || row == 2 && cos(a) > 0.3f && q > 0.75f && own(m, 0, 0)) continue;
            up(a + 1.5708f); float g = (1 - in) * 2.5f; nx = cos(a); ny = 0; nz = sin(a); sx = -sin(a); sy = 0; sz = cos(a); dx = 0; dy = 1; dz = 0; if (g > 0.05f) { float c = cos(g), o = sin(g), ax = nx, az = nz; nx = ax * c; nz = az * c; ny = o; dx = -ax * o; dz = -az * o; dy = c; } heat = 0.7f * clamp(1 - Math.abs(t - at - 4.2f) / 2.5f) + 0.5f * clamp(1 - Math.abs(e - 1) / 2);
            curved(m, cos(a) * R, Y, sin(a) * R, 0.24f * s, 0.46f * s, 0.55f, row == 1 ? RIVETS : HAMMERED, i * 3, COPPER); if (t > at + 3) sparks(m, cos(a + 0.7f) * R, y, sin(a + 0.7f) * R, t - at - 3, 6, 6, 0.10f, 0.12f, i, HOT);
        }
        heat = 0; flash(m, 0, 0, 0, 0.9f, e, 3, 0x80FFD8A0); if (e > 0) { star(m, 0, -0.2f, 0, 1.4f, e, 7, 6, 0.014f, 5); ringDust(m, 0, 0, 0.9f, e, 10, 10, DUST, 6); pieces(m, 0, -0.1f, 0, e - 3, dur - shut - 3, 10, 0.7f, 0.12f, 0.08f, 2, PLATE, 7, COPPER); }
    }
    // ------------------------------------------------------------------ Copper Bulwark
    /** Cut blocks shoot up course by course; coils stand on top and pass the charge along the wall. */
    private static void bulwark(MagicMesh m, float t, float dur, float r) {
        float end = dur - 9, down = smooth((t - end) / 8); if (down > 0.99f) return; ringDust(m, 0, 0, 1.9f, t, 12, 16, DUST, 4); ringDust(m, 0, 0, 1.9f, t - end, 9, 14, DUST, 8); heat = 0.45f * (1 - smooth(t / 8)); DENSE = 1.06f;
        for (int row = 0; row < 3; row++) for (int i = 0; i < 5; i++) { float k = pop((t - 0.9f * row - 0.25f * Math.abs(i - 2)) / 1.8f); if (k <= 0) continue; float y = G + (row + 0.5f) * 1.03f * Math.min(1, k) + 0.05f * (k - 1) - 3.3f * down; if (y < G - 0.45f) continue; up(0); jag = 0; body(4, CUT); float h = 0.51f; ring(-h, 0.62f, 0.50f); ring(h, 0.62f, 0.50f); done(m, 0.03f * ((i + row) % 2), y, (i - 2) * 1.03f, row * 5 + i, shade(COPPER, 0.86f + 0.07f * ((i * 3 + row) % 3))); }
        float top = G + 3.09f - 3.3f * down, on = pop((t - 3.5f) / 2); heat = 0; if (top > G && on > 0) for (int i = -1; i <= 1; i++) { up(0); float z = i * 2.05f; body(6, WOUND); ring(0, 0.20f, 0.20f); ring(0.40f * on, 0.17f, 0.17f); tl = HAMMERED; ring(0.42f * on, 0.09f, 0.09f); ring(0.50f * on, 0.17f, 0.17f); ring(0.66f * on, 0.17f, 0.17f); ring(0.76f * on, 0.06f, 0.06f); done(m, 0, top, z, 60 + i * 3, COPPER); m.sprite(SOFT, true, 0, top + 0.58f * on, z, 0.45f, 0, alpha(VOLT, 0.35f)); if (i < 1 && t > 5 && down == 0) { float ph = (t + 10 * i + 10) % 20; arc(m, 0, top + 0.58f, z, 0, top + 0.58f, z + 2.05f, 0.45f, 0.022f, (int) (t * 1.5f) * 3 + i, ph < 7 ? 1 - ph / 9 : 0); } }
        for (int k = -1; k <= 1; k += 2) { up(0); float h = 3.2f * clamp(t / 3); body(4, PLATE); ring(0, 0.74f, 0.14f); ring(h - 3.3f * down * 0.95f + 0.02f, 0.68f, 0.12f); if (h - 3.3f * down > 0.1f) done(m, 0, G, k * 2.70f, 80 + k, DEEP); if (t > 5 && down == 0) { float q = (t * 0.05f + 0.5f * k) % 1; arc(m, 0.66f, G + 0.1f, k * 2.3f, 0.66f, G + 3, k * 1.2f, 0.4f, 0.014f, (int) (t * 1.5f) + k, q > 0 && q < 0.25f ? 1 - q * 4 : 0); } }
        DENSE = 0.7f;
    }
    // ------------------------------------------------------------------ Conduction Field
    /** Copper strips lock together to one great plate of tracks, eight coils stand on its rim; every second the charge breaks out of the middle and runs along the tracks. */
    private static void field(MagicMesh m, float t, float dur, float r) {
        float end = dur - 10, e = t - end, beat = t % 20, live = t > 8 && e < 0 ? 1 - smooth((beat - 1) / 9) : 0; int n = 16; up(0);
        for (int q = 0; q < 3; q++) for (int i = 0; i < n; i += q == 0 ? 2 : 1) {
            float R = r * (q == 0 ? 0.30f : q == 1 ? 0.62f : 0.94f), a = TAU * (i + 0.5f) / n * (q == 0 ? 1 : 1), k = pop((t - 1.2f * q - 0.12f * i) / 2.2f); if (q > 0 && i % 4 == (q == 1 ? 1 : 3)) continue; if (k <= 0) continue; float sink = e > 0 ? smooth((e - 0.3f * i) / 5) : 0; if (sink > 0.95f) continue;
            float lit = live * clamp(1 - Math.abs(beat * r * 0.28f - R) / (r * 0.4f)); heat = 0.55f * lit; aim(-sin(a), 0.5f * sink * (i % 2 * 2 - 1), cos(a), 0); box(m, cos(a) * R, G + 0.04f + 0.9f * (1 - Math.min(1, k)) - 0.2f * sink, sin(a) * R, R * PI / n * (q == 0 ? 1.8f : 0.98f), 0.05f, q == 2 ? 0.20f : 0.15f, q == 1 ? AGED : PLATE, q * 20 + i, q == 1 ? WHITE : COPPER);
        }
        for (int i = 0; i < 8; i++) {
            float a = TAU * i / 8, c = cos(a), s = sin(a), k = pop((t - 3 - 0.3f * i) / 2.5f), sink = e > 0 ? smooth(e / 6) : 0; if (k <= 0 || sink > 0.95f) continue; heat = 0.5f * live; aim(c, 0, s, 0); box(m, c * r * 0.5f, G + 0.03f - 0.2f * sink, s * r * 0.5f, r * 0.42f * k, 0.09f, 0.04f, PLATE, 70 + i, shade(COPPER, 0.9f)); heat = 0; up(a); float h = (0.75f + 0.15f * (i % 2)) * k * (1 - sink); body(6, WOUND); ring(0, 0.20f, 0.20f); ring(h * 0.7f, 0.15f, 0.15f); tl = HAMMERED; ring(h * 0.74f, 0.08f, 0.08f); ring(h * 0.84f, 0.16f, 0.16f); ring(h * 1.05f, 0.16f, 0.16f); ring(h * 1.18f, 0.05f, 0.05f); done(m, c * r * 0.94f, G, s * r * 0.94f, 90 + i, COPPER);
            if (live > 0.05f) { float o = Math.min(1, beat / 3); arc(m, 0, G + 0.35f, 0, c * r * 0.94f * o, G + mix(0.3f, h * 0.95f, o), s * r * 0.94f * o, 0.42f, 0.026f, (int) (t * 2) * 9 + i, live); if (beat > 2.5f) arc(m, c * r * 0.94f, G + h * 0.95f, s * r * 0.94f, cos(a + TAU / 8) * r * 0.94f, G + 0.8f, sin(a + TAU / 8) * r * 0.94f, 0.35f, 0.018f, (int) (t * 2) * 5 + i, live); m.sprite(SOFT, true, c * r * 0.94f, G + h, s * r * 0.94f, 0.5f, 0, alpha(VOLT, 0.5f * live)); }
        }
        heat = 0.4f * live; float k = pop(t / 2) * (e > 0 ? 1 - smooth(e / 6) : 1); if (k > 0.05f) { up(0); body(8, PLATE); ring(0, 0.62f * k, 0.62f * k); ring(0.10f, 0.62f * k, 0.62f * k); tl = RIVETS; ring(0.12f, 0.42f * k, 0.42f * k); ring(0.28f, 0.34f * k, 0.34f * k); done(m, 0, G, 0, 120, COPPER); }
        if (e > 0) pieces(m, 0, G + 0.2f, 0, e, 10, 20, r * 0.7f, 0.2f, 0.2f, 2, PLATE, 3, COPPER); ringDust(m, 0, 0, r * 0.8f, t, 12, 16, DUST, 5);
    }
    // ------------------------------------------------------------------ Copper Tempest
    /** A mast comes down out of the sky, wires tie it to the ground, everything loose is dragged to it; before each bolt its coils glow. */
    private static void tempest(MagicMesh m, float t, float dur, float r) {
        float H = 6.4f, hit = 3, e = t - hit, end = dur - 14, out = t - end, y = t < hit ? 14 * (1 - t / hit) : 0, next = t < 40 ? 40 - t : t < 60 ? 60 - t : t < 80 ? 80 - t : 99, live = next < 9 ? 1 - next / 9 : t >= 40 && t < 88 ? 1 - smooth((20 - next) / 8) : 0; if (t >= 80) live = 1 - smooth((t - 80) / 8);
        heat = 0.55f * live; aim(0.05f + 0.03f * sin(e * 2) * (float) Math.exp(-Math.max(0, e) / 4), 1, 0.03f, 0.3f); if (out < 0) mast(m, 0, G + y, 0, H, 0.24f, live, 4, COPPER); else for (int i = 0; i < 4; i++) pieces(m, 0, G + 0.8f + 1.4f * i, 0, out, 14, 5, 0.6f, 0.1f, 0.34f, i % 2 == 0 ? 3 : 1, WOUND, i * 6, COPPER); heat = 0;
        ringDust(m, 0, 0, r * 0.35f, e, 14, 14, DUST, 4); pieces(m, 0, G + 0.1f, 0, e, 30, 12, 1.6f, 0.6f, 0.24f, 0, SOIL, 5, EARTH); slabs(m, 0, 0, 0.95f, e, dur - hit, 8, 0.5f, SOIL, 6, EARTH); star(m, 0, G + 0.4f, 0, 2.4f, e, 8, 7, 0.02f, 3);
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.6f, R = r * 0.62f, x = cos(a) * R, z = sin(a) * R, k = pop((t - 6 - i) / 2.5f) * (out > 0 ? 1 - smooth(out / 5) : 1); if (k <= 0.03f) continue; aim(cos(a) * 0.35f, 1, sin(a) * 0.35f, 0); body(4, PLATE); ring(-0.3f, 0, 0); ring(0, 0.12f, 0.12f); tl = WOUND; ring(0.6f * k, 0.10f, 0.10f); tl = PLATE; ring(0.7f * k, 0.17f, 0.17f); ring(0.85f * k, 0.10f, 0.10f); done(m, x, G, z, 30 + i, COPPER); if (k > 0.8f && out < 0) { wire(m, 0, G + H * 0.78f, 0, x + 0.2f * cos(a), G + 0.7f, z + 0.2f * sin(a), 0.35f + 0.1f * sin(t * 0.8f + i), 0.022f, blend(COPPER, 0xFFD8FAFF, live)); if (live > 0.3f) arc(m, 0, G + H * 0.78f, 0, x, G + 0.8f, z, 0.35f, 0.018f, (int) (t * 2) * 3 + i, live); } }
        if (t > 6 && out < 4) for (int i = 0, n = m.some(26, 10); i < n; i++) { float q = (t * 0.045f + rnd(i, 3)) % 1, a = 2.4f * i + 2.2f * q * q, d = r * (1 - q * 0.9f), s = 0.14f * (0.6f + 0.8f * rnd(i, 4)) * smooth(q * 6) * (1 - smooth((q - 0.9f) * 10)), h = G + 0.15f + 1.8f * q * q * rnd(i, 5) + 0.15f * Math.abs(sin(t * 0.5f + i)); if (s < 0.02f) continue; aim(cos(t * 0.3f + i), sin(i), sin(t * 0.3f + i), t * 0.2f); if (i % 3 == 0) lump(m, cos(a) * d, h, sin(a) * d, s, SOIL, i, EARTH); else box(m, cos(a) * d, h, sin(a) * d, s, s * 0.7f, 0.02f, i % 3 == 1 ? PLATE : AGED, i, i % 3 == 1 ? COPPER : WHITE); if (i % 2 == 0) dust(m, cos(a + 0.3f) * d, G + 0.2f, sin(a + 0.3f) * d, 0.35f, i, DUST, 0.35f * sin(PI * q)); }
    }
    /** The bolt out of the sky: here +x is down. Three strands twisted together, forks beside them. */
    private static void bolt(MagicMesh m, float t, float len) {
        float k = t < 1 ? 1 : (1 - smooth((t - 2) / 5)) * (0.65f + 0.35f * ((int) (t * 1.5f) % 2)), to = len * clamp((t + 0.6f) / 0.9f) - 5.0f * clamp(t); int s = (int) (t * 1.2f) * 17; float x = 0; for (int i = 0; i < 3; i++) { float a = to * i / 3, b = to * (i + 1) / 3, y0 = i == 0 ? 0 : 0.8f * (rnd(i, s) - 0.5f), y1 = i == 2 ? 0 : 0.8f * (rnd(i + 1, s) - 0.5f), z0 = i == 0 ? 0 : 0.8f * (rnd(i, s + 3) - 0.5f), z1 = i == 2 ? 0 : 0.8f * (rnd(i + 1, s + 3) - 0.5f); arc(m, a, y0, z0, b, y1, z1, 0.45f, 0.11f, s + i, k); arc(m, a, y0, z0, b, y1, z1, 0.9f, 0.04f, s + i + 40, k * 0.8f); }
        beam(m, 0, 0, 0, to, 0, 0, 0.7f, 1.1f, alpha(VOLT, 0.4f * k));
    }
    /** The charge goes to ground: a white blow, arcs over the earth in all directions, torn slabs, drops of melted copper. {@code up} = where the metal it leapt from is. */
    private static void struck(MagicMesh m, float t, float dur, float p, float top) {
        float r = 2.5f * p; flash(m, 0, G + 0.6f, 0, r * 0.42f, t, 4, 0xC8B8F4FF); star(m, 0, G + 0.5f, 0, r, t, 13, 11, 0.032f, 5); star(m, 0, G + top, 0, r * 0.7f, t, 8, 5, 0.02f, 25); ringDust(m, 0, 0, r * 0.55f, t, dur * 0.7f, 16, DUST, 4); sparks(m, 0, G + 0.6f, 0, t, 16, 30, 0.20f * r, 0.45f, 6, HOT); scar(m, 0, 0, r * 0.62f, 0.8f * (1 - smooth((t - dur + 7) / 7)), 2, 0xFF1E1614);
        heat = 0.8f * (1 - smooth(t / 12)); pieces(m, 0, G + 0.8f, 0, t, dur, 14, r * 0.42f, 0.5f, 0.15f, 0, NATIVE, 8, COPPER); heat = 0; gloss = 0; crest = 0; pieces(m, 0, G + 0.1f, 0, t, dur, 12, r * 0.35f, 0.6f, 0.2f, 0, SOIL, 11, EARTH);
    }
    // ------------------------------------------------------------------ Plating Restoration
    /** Eight battered green plates stand in a ring; little hammers go round and beat each of them flat and bright; then they ring together and are given away in pieces. */
    private static void restore(MagicMesh m, float t, float dur, float r) {
        float R = r * 0.42f, end = dur - 14, e = t - end;
        for (int i = 0; i < 8; i++) {
            float a = TAU * i / 8 + 0.39f, c = cos(a), s = sin(a), at = 6 + 3.6f * i, b = t - at, k = pop((t - 0.25f * i) / 2.5f), fix = smooth((b - 1) / 3), ringing = b > 0 ? 0.10f * sin(b * 3) * (float) Math.exp(-b / 2.5f) : 0; if (e > 0) { if (i % 2 == 0) pieces(m, c * R, G + 1, s * R, e, 14, 8, 0.6f, 0.2f, 0.24f, 2, PLATE, i, COPPER); continue; }
            float lean = 0.28f * (1 - fix) * (i % 2 * 2 - 1) + ringing; dx = -sin(a) * lean; dy = 1; dz = cos(a) * lean; float l = 1 / len(dx, dy, dz); dx *= l; dy *= l; dz *= l; nx = c; ny = 0; nz = s; sx = dy * nz - dz * ny; sy = dz * nx - dx * nz; sz = dx * ny - dy * nx; jag = 0.34f * (1 - fix); heat = 0.6f * clamp(1 - Math.abs(b - 1) / 3); gloss = 0.1f + 0.75f * fix; float h = 0.56f; curved(m, c * R, G + h * k - 0.02f, s * R, h * k, 0.95f, 0.38f, fix > 0.5f ? HAMMERED : AGED, i * 3, fix > 0.5f ? COPPER : WHITE); jag = 0; heat = 0; gloss = 0.6f;
            if (b > -5 && b < 6) for (int j = 0; j < 1; j++) { float sw = b < 0 ? smooth(-b / 3) : smooth(b / 4), an = 1.0f * sw, pr = R + 1.05f; float in = pop((b + 5) / 2) * (1 - smooth((b - 3) / 3)), px = c * (pr + 0.2f), pz = s * (pr + 0.2f), py = G + 1.3f; dx = -c * cos(an); dy = sin(an); dz = -s * cos(an); sx = -s; sy = 0; sz = c; nx = dy * sz - dz * sy; ny = dz * sx - dx * sz; nz = dx * sy - dy * sx; if (in > 0.05f) { body(4, WOUND); ring(-0.25f, 0.045f * in, 0.045f * in); ring(0.8f * in, 0.04f * in, 0.04f * in); done(m, px, py, pz, 40, 0xFF9A6A48); float X0 = px + dx * 0.85f * in, Y0 = py + dy * 0.85f * in, Z0 = pz + dz * 0.85f * in, ax = nx, ay = ny, az = nz; nx = dx; ny = dy; nz = dz; dx = ax; dy = ay; dz = az; body(4, PLATE); ring(-0.30f * in, 0.13f * in, 0.13f * in); ring(0.30f * in, 0.13f * in, 0.13f * in); done(m, X0, Y0, Z0, 42, DEEP); } }
            sparks(m, c * (R + 0.15f), G + 1.2f, s * (R + 0.15f), b, 11, 16, 0.18f, 0.2f, i, HOT); flash(m, c * (R + 0.2f), G + 1.2f, s * (R + 0.2f), 0.4f, b, 2.5f, 0xB0FFE0B0);
        }
        float all = t - 36; if (all > 0 && all < 12) for (int k = 0; k < 2; k++) { float q = (all - 3 * k) / 8; if (q > 0 && q < 1) { float o = R + (r - R) * ease(q); for (int i = 0; i <= 32; i++) { float a = TAU * i / 32; m.point(cos(a) * o, G + 0.5f + 0.3f * k, sin(a) * o, Math.min(0.12f, 0.012f * far(m, cos(a) * o, G + 0.5f, sin(a) * o)), alpha(0xFFFFD8A0, 0.7f * (1 - q))); } m.ribbon(SOFT, true, 0, 0.5f); } } ringDust(m, 0, 0, R, t, 12, 14, DUST, 3);
    }
    /** To an ally flies a bright plate, turning. */
    private static void gift(MagicMesh m, float t, float dur, float len) { float f = smooth(t / (dur * 0.6f)), x = 0.8f + (len - 0.8f) * f, y = 0.9f * sin(PI * f) - 0.3f * (1 - f); if (f >= 1) { pieces(m, len, 0, 0, t - dur * 0.6f, dur * 0.4f, 6, 0.4f, 0.15f, 0.08f, 2, PLATE, 3, COPPER); return; } aim(cos(t * 0.6f), sin(t * 0.6f), 0.2f, 0.3f); curved(m, x, y, 0.3f * (1 - f), 0.20f, 0.36f, 0.5f, HAMMERED, 3, COPPER); for (int i = 0; i < 4; i++) m.sprite(SPARK, true, x - 0.3f * i, y - 0.05f * i, 0, 0.12f, t + i, alpha(0xFFFFD090, 0.7f - 0.15f * i)); }
    // ------------------------------------------------------------------ Spark Coil
    /** A spring of copper is pressed together before the hand, snaps open and throws a ball of sparks with a copper core. */
    private static void ball(MagicMesh m, float t, float len) {
        float head = Math.min(len, 0.9f + 1.6f * t), at = 1 - smooth(head / 7), y = -0.28f * at, z = 0.32f * at, L = t < 0.5f ? 0.12f : 0.12f + 0.5f * pop((t - 0.5f) / 0.8f) * (1 - 0.4f * smooth((t - 2) / 2)), gone = 1 - smooth((t - 5) / 3); if (gone > 0.05f) { aim(1, 0.02f, -0.02f, 0); coil(m, 0.72f, -0.36f, 0.36f, L, 0.15f * gone, 0.11f * gone, 5, 0.014f, 0, t < 4 ? t / 2 : -1, COPPER); } sparks(m, 1.1f, -0.32f, 0.35f, t, 7, 12, 0.10f, 0.12f, 3, HOT); if (head >= len) return;
        float R = 0.24f * (own(m, 0, 0) ? 0.4f + 0.6f * smooth(t / 3) : 1), x = head - R; aim(cos(t), sin(t), 0.3f, t * 0.4f); body(6, WOUND); ring(-R, R * 0.35f, R * 0.35f); ring(-R * 0.4f, R * 0.85f, R * 0.85f); tl = HAMMERED; ring(R * 0.4f, R * 0.85f, R * 0.85f); ring(R, R * 0.35f, R * 0.35f); done(m, x, y, z, 4, COPPER); m.sprite(SOFT, true, x, y, z, R * 3.4f, 0, alpha(VOLT, 0.55f)); int q = (int) (t * 2);
        for (int i = 0; i < 6; i++) { float a = 2.4f * i + q, c = cos(a), s = sin(a), u = rnd(i, q) * 2 - 1, v = R * 2.1f; arc(m, x, y, z, x + u * v, y + s * v, z + c * v, 0.7f, 0.014f, q * 7 + i, 0.95f); } for (int i = 0; i < 9; i++) { float b = 0.3f * i, X = x - 1.1f * b; if (X < 1) break; float a = 2.4f * i; m.streak(STREAK, true, X, y + sin(a) * 0.12f * (1 + b) - 0.05f * b * b, z + cos(a) * 0.12f * (1 + b), -0.5f, -0.10f * b, 0, 0.03f, 0, alpha(HOT, 0.9f - 0.09f * i)); }
    }
    /** The ball bursts: its winding springs open in all directions and the sparks rain over two blocks. */
    private static void jolt(MagicMesh m, float t, float dur, float p) {
        float r = 2.1f * p; flash(m, 0, 0.1f, 0, 1.1f, t, 3, 0xC0B0F0FF); star(m, 0, 0.1f, 0, r, t, 9, 9, 0.024f, 5); sparks(m, 0, 0.1f, 0, t, dur * 0.8f, 40, 0.20f * r, 0.32f, 5, HOT); ringDust(m, 0, 0, r * 0.6f, t, 11, 12, DUST, 4);
        float k = pop(t / 2.5f), e = t - 5; for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.3f, c = cos(a), s = sin(a), fall = e > 0 ? 0.04f * e * e : 0, Y = Math.max(G + 0.12f, 0.1f + 0.25f * k * (i % 2) - fall), d = r * 0.42f * ease(t / 5), gone = 1 - smooth((t - dur + 6) / 6); if (gone < 0.05f) continue; aim(c, 0.3f * (1 - clamp(e / 4)), s, 0); coil(m, c * d * 0.4f, Y, s * d * 0.4f, (0.25f + 0.45f * k) * gone, 0.14f * gone, 0.07f * gone, 4, 0.014f, i, t < 6 ? t / 4 : -1, COPPER); }
        scar(m, 0, 0, r * 0.6f, 0.6f * (1 - smooth((t - dur + 6) / 6)), 2, 0xFF1E1614);
    }
    // ------------------------------------------------------------------ Voltaic Pulse
    /** A hoop of copper plates springs from the mage's feet and races outward, arcs standing between its plates; at five blocks it breaks and rattles down. */
    private static void pulse(MagicMesh m, float t, float dur, float p) {
        float r = 2.5f * p, f = ease(t / 7), R = 0.7f + (r - 0.7f) * f, e = t - 8, k = 1 - smooth((t - 6) / 4); int n = 14; flash(m, 0, G + 0.3f, 0, 0.9f, t, 3, 0x90B0F0FF);
        if (e < 0) for (int i = 0; i < n; i++) { float a = TAU * i / n, c = cos(a), s = sin(a), h = 0.34f + 0.16f * sin(PI * f), y = G + h + 0.25f * sin(PI * f); heat = 0.35f * k; aim(-s, 0, c, 0.35f); box(m, c * R, y, s * R, Math.min(0.62f, R * PI / n * 0.8f), h * 0.75f, 0.05f, i % 2 == 0 ? RIVETS : HAMMERED, i, COPPER); if (m.detail() > 0.4f || i % 2 == 0) arc(m, c * R, y + h * 0.6f, s * R, cos(a + TAU / n) * R, y + h * 0.6f, sin(a + TAU / n) * R, 0.55f, 0.026f, (int) (t * 2) * 5 + i, k); if (i % 2 == 0) arc(m, c * R * 0.55f, G + 0.08f, s * R * 0.55f, c * R, y, s * R, 0.4f, 0.014f, (int) (t * 2) * 3 + i, k * 0.8f); }
        else { heat = 0; for (int i = 0; i < 7; i++) { float a = TAU * i / 7; pieces(m, cos(a) * r * 0.95f, G + 0.4f, sin(a) * r * 0.95f, e, dur - 8, 5, 0.55f, 0.28f, 0.26f, 2, RIVETS, i * 6, COPPER); } }
        ringDust(m, 0, 0, Math.max(0.6f, R * 0.9f), t, 14, 18, DUST, 4); star(m, 0, G + 0.1f, 0, r * 0.9f, t - 2, 9, 7, 0.018f, 7); sparks(m, 0, G + 0.3f, 0, t, 13, 26, 0.6f, 0.2f, 5, HOT);
    }
    // ------------------------------------------------------------------ Lightning Rod
    /** The rod is thrown in, leans and hums; its coils fill with charge, until it goes to ground at 20 and the rod bursts. */
    private static void rod(MagicMesh m, float t, float dur, float r) {
        float hit = 3.5f, e = t - hit, H = 2.9f, live = clamp((t - 5) / 15), out = t - 20, q = 0.12f * sin(e * 2.4f) * (float) Math.exp(-Math.max(0, e) / 3), f = clamp(t / hit); aim(0.22f + q, 1, 0.10f, 0.4f); heat = 0.65f * live * live;
        if (t < hit) mast(m, dx * 11 * (1 - f), G + dy * 11 * (1 - f), dz * 11 * (1 - f), H, 0.15f, 0, 4, COPPER); else if (out < 0) mast(m, 0, G, 0, H, 0.15f, live, 4, COPPER); else { heat = 0.7f * (1 - smooth(out / 8)); for (int i = 0; i < 3; i++) pieces(m, 0.2f * i, G + 0.5f + 0.9f * i, 0, out, dur - 20, 6, 1.1f, 0.3f, 0.26f, i % 2 == 0 ? 1 : 0, WOUND, i * 7, COPPER); } heat = 0;
        ringDust(m, 0, 0, 0.9f, e, 9, 10, DUST, 4); pieces(m, 0, G + 0.1f, 0, e, 18, 8, 0.8f, 0.5f, 0.15f, 0, SOIL, 5, EARTH); if (e < 0) return;
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.4f, k = ease((t - 5 - i * 0.7f) / 5), x = cos(a), z = sin(a), c = 1; if (k <= 0 || out > 6) continue; for (int j = 0; j < 4; j++) { float o = r * 0.24f * j + 0.25f, l = r * 0.115f; if (o / r > k) continue; aim(x, 0, z, 0); box(m, x * (o + l) , G + 0.03f, z * (o + l), l * 0.9f, 0.07f, 0.03f, j % 2 == 0 ? PLATE : AGED, i * 4 + j, blend(j % 2 == 0 ? COPPER : WHITE, 0xFFE0FCFF, 0.6f * live * clamp(1 - Math.abs((1 - (t % 5) / 5) * 4 - j)))); } }
        if (out < 0 && live > 0.2f) { int s = (int) (t * 1.6f); arc(m, dx * H, G + H, dz * H, 0.6f * cos(s * 2.3f), G + 0.1f, 0.6f * sin(s * 2.3f), 0.5f, 0.016f, s * 7, live); arc(m, dx * H, G + H, dz * H, dx * H + cos(s * 1.7f) * live, G + H + 0.4f, dz * H + sin(s * 1.7f) * live, 0.6f, 0.014f, s * 5, live); }
    }
    // ------------------------------------------------------------------ Conduit Overload
    /** Strips of copper grow into a net over the whole field, ten masts shoot up on its rim and are wired together; the charge climbs, and at 120, 130 and 140 the net goes off; then the masts buckle one by one. */
    private static void ultimate(MagicMesh m, float t, float dur, float r) {
        float e = t - 120, live = smooth((t - 62) / 56) * (e < 0 ? 1 : 1 - smooth((t - 146) / 10)), wave = e < 0 ? 99 : e < 10 ? e : e < 20 ? e - 10 : e < 40 ? e - 20 : 99; int n = 10; float O = r * 0.88f, H = 6.2f; DENSE = 1.4f;
        for (int i = 0; i < n; i++) {
            float a = TAU * (i + 0.5f) / n, c = cos(a), s = sin(a), at = 8 + 3.2f * i, k = pop((t - at) / 5), out = t - 152 - 1.6f * i, live2 = live * (0.75f + 0.25f * sin(t * 0.7f + i * 2)); int far = m.detail() < 0.5f ? 3 : 4; ink = 0; crest = 0;
            for (int j = 0; j < far; j++) { float o = (j + 0.55f) / far * O, b = t - 4 - 9 * o / O - i * 0.8f; if (b < 0) continue; float up = pop(b / 3), sink = smooth((t - 150 - j * 1.5f - i * 0.5f) / 12), jump = wave < 9 ? 0.5f * sin(PI * clamp((wave - o / O * 4) / 4)) : 0; if (sink > 0.96f) continue; heat = live * clamp(0.35f + 0.5f * sin(t * 0.35f - o * 0.9f)); glow = 0xFFFFC890; aim(c, 0.3f * sink, s, 0); box(m, c * o, G + 0.05f + (1 - Math.min(1, up)) * 0.8f + jump - 0.4f * sink, s * o, O / far * 0.46f * Math.min(1, up), 0.17f, 0.06f, j % 2 == 0 ? PLATE : AGED, i * 7 + j, j % 2 == 0 ? COPPER : WHITE); }
            for (int q = 0; q < 2; q++) { float R = q == 0 ? O * 0.52f : O, b = t - 14 - 10 * q - i; if (b < 0) continue; float a2 = TAU * (i + 1) / n, sink = smooth((t - 152 - i) / 12), L = R * (float) Math.tan(PI / n) * 0.94f * clamp(b / 4); if (sink > 0.96f) continue; heat = live * clamp(0.3f + 0.5f * sin(t * 0.35f - R)); aim(-sin(a2), 0.2f * sink, cos(a2), 0); box(m, cos(a2) * R * cos(PI / n), G + 0.05f - 0.4f * sink, sin(a2) * R * cos(PI / n), L, 0.06f, 0.17f, PLATE, 80 + i + q * 10, COPPER); }
            ink = 0.03f; if (k <= 0) continue; heat = 0.7f * live2 * live2; float fall = out > 0 ? 1.45f * Math.min(1, out * out / 60) : 0, tx = c * sin(fall), tz = s * sin(fall); aim(tx + 0.0001f, cos(fall), tz, 0.4f); if (out < 14) mast(m, c * O, G - H * (1 - Math.min(1, k)), s * O, H, 0.30f, live2, 20 + i * 5, COPPER); else { heat = 0; pieces(m, c * (O + H * 0.4f), G + 0.3f, s * (O + H * 0.4f), out - 14, dur - 168 - 1.6f * i + 6, 6, 1.4f, 0.2f, 0.5f, 3, WOUND, i * 3, COPPER); }
            ringDust(m, c * O, s * O, 0.9f, t - at, 12, 6, DUST, i); heat = 0; if (out > 12 && out < 26) ringDust(m, c * (O + H * 0.5f), s * (O + H * 0.5f), 1.4f, out - 12, 12, 6, DUST, i + 9);
            float a3 = TAU * (i + 1.5f) / n, wired = t - 44 - 1.5f * i, top = G + H * 0.965f; if (wired > 0 && t < 152 + 1.6f * i && i < n) { float w = clamp(wired / 5), X = mix(c * O, cos(a3) * O, w), Z = mix(s * O, sin(a3) * O, w); wire(m, c * O, top, s * O, X, top, Z, 0.8f * w, 0.05f, blend(COPPER, 0xFFE8FCFF, 0.7f * live2)); }
            if (live2 > 0.35f && t < 152) { int z = (int) (t * 1.6f); if ((z + i) % 3 == 0 || wave < 7) arc(m, c * O, top, s * O, cos(a3) * O, top, sin(a3) * O, 0.9f, 0.06f, z * 3 + i, live2); if ((z + 2 * i) % 5 == 0) arc(m, c * O, top, s * O, c * O * 0.7f, G + 0.1f, s * O * 0.7f, 0.7f, 0.04f, z * 7 + i, live2); }
            if (wave < 9) { float w = 1 - smooth((wave - 3) / 6), o = ease(wave / 2.5f); int z = (int) (t * 1.6f); arc(m, c * 1.2f, G + 0.2f, s * 1.2f, c * O * o, G + 0.3f + 0.6f * o, s * O * o, 0.9f, 0.07f, z * 5 + i, w); arc(m, c * O, top, s * O, cos(a + 1.2f) * O * 0.35f, G + 0.2f, sin(a + 1.2f) * O * 0.35f, 1.1f, 0.05f, z * 9 + i, w); }
        }
        heat = 0; DENSE = 0.7f; if (e >= 0) { for (int k = 0; k < 3; k++) { float b = e - 10 * k; ringDust(m, 0, 0, r * (0.45f + 0.22f * k), b, 18, 20, DUST, 40 + k); for (int i = 0; i < 5; i++) { float a = TAU * (i + 0.3f * k) / 5, R = r * (0.35f + 0.16f * k); flash(m, cos(a) * R, G + 0.6f, sin(a) * R, 1.8f, b - 0.5f, 3.5f, 0xB0B8F4FF); sparks(m, cos(a) * R, G + 0.3f, sin(a) * R, b - 0.5f, 15, 9, 0.45f, 0.6f, k * 5 + i, HOT); } } gloss = 0; crest = 0; pieces(m, 0, G + 0.1f, 0, e, 46, 26, r * 0.9f, 1.0f, 0.36f, 0, SOIL, 8, EARTH); scar(m, 0, 0, r * 0.95f, 0.75f * (1 - smooth((t - dur + 10) / 10)), 2, 0xFF1E1614); gloss = 0.6f; crest = EDGE; }
        else m.sign(SOFT, true, 0, G + 0.03f, 0, 0, 1, 0, r, 0, alpha(VOLT, 0.16f * live));
    }
}
