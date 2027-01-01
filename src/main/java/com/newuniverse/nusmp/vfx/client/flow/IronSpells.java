package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Iron Magic: everything is forged, heavy and riveted. It comes glowing out of the fire, cools to grey, hits like a hammer and ends as scrap. */
final class IronSpells extends MagicArt {
    private static final String[] PAGES = {"iron_strike", "iron_bullet", "iron_shrapnel", "iron_sword_rain", "iron_shackles", "iron_charge", "iron_fist", "iron_wall", "immovable_guardian_deity", "rust_field", "iron_god_of_war", "iron_anvil", "iron_filings", "magnetic_pull", "iron_curtain", "ultimate_iron"};
    private static final int STRIKE = 0, BULLET = 1, SHRAPNEL = 2, RAIN = 3, SHACKLES = 4, CHARGE = 5, FIST = 6, WALL = 7, BELL = 8, RUST = 9, WAR = 10, ANVIL = 11, FILINGS = 12, PULL = 13, CURTAIN = 14, ULTIMATE = 15;
    @Override String[] pages() { return PAGES; }
    @Override float blow(int spell, float dur) { return switch (spell) { case BELL -> dur > 100 ? 4 : -1; case WAR -> dur > 100 ? 8 : -1; case ANVIL -> dur > 40 ? 0.01f : -1; case ULTIMATE -> dur > 160 ? 170 : -1; default -> -1; }; }
    static float dark(float t, float hit, float most) { float e = t - hit; return e < 0 || e > 8 ? 0 : most * smooth(e / 1.2f) * (1 - smooth((e - 2.5f) / 5.5f)); }
    static final int IRON = 0xFFC2CAD6, DARK = 0xFF7C8592, EARTH = 0xFF9A7A58, DUST = 0xB0A09888, SMOG = 0xA0565860, HOT = 0xFFFF9A3A, EDGE = 0xFFF4F8FF;
    /** Tiles of the picture. */
    static final int PLATE = 0, HAMMERED = 1, RIVETS = 2, FLAKES = 3, LEATHER = 4, CAST = 5, MAIL = 6, SOIL = 7;
    // ------------------------------------------------------------------ small things
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int WHITE = 0xFFFFFFFF;
    static final int KIT = picture("magic_kit_iron");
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
    static void at(int i, float x, float y, float z) { X[i] = x; Y[i] = y; Z[i] = z; }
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
    /** A pointed blade along the frame, foot at x y z: flat body with a ridge. */
    static void sword(MagicMesh m, float x, float y, float z, float l, float w, int tile, int hilt, int id, int tint, int wood) {
        body(4, tile); float th = w * 0.28f; diamond(0, w * 0.8f, th); diamond(l * 0.12f, w, th); diamond(l * 0.82f, w * 0.86f, th * 0.9f); diamond(l, 0, 0); done(m, x, y, z, id, tint); if (hilt < 0) return;
        float g = w * 0.42f; box(m, x, y, z, g * 0.7f, w * 2.3f, g, hilt, id + 1, shade(tint, 0.82f)); body(4, hilt); ring(-w * 3.4f, g * 0.55f, g * 0.55f); ring(-g * 0.7f, g * 0.6f, g * 0.6f); done(m, x, y, z, id + 2, wood); float p = w * 3.6f; box(m, x - dx * p, y - dy * p, z - dz * p, g * 0.8f, g, g, hilt, id + 3, shade(tint, 0.82f));
    }
    /** A ring whose corners lie on the side and the thickness axes (a ridge down the middle) instead of between them. */
    static void diamond(float d, float s, float n) { turnK = true; ring(d, s, n); }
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
    /** A chain from a to b that hangs through by {@code sag}: links, every second one turned. {@code from..to}: the part of it that is there. */
    static void chain(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float sag, float s, float from, float to, int tile, int tint) {
        float L = len(bx - ax, by - ay, bz - az); int n = Math.max(2, Math.min(m.some(18, 6), Math.round(L / (s * 2.1f)))); float w = ink, half = L / n * 0.62f, u = Math.min(s, half) * 0.24f; ink = w * 0.6f; int c = crest; crest = 0;
        for (int i = 0; i < n; i++) {
            float f = (i + 0.5f) / n; if (f < from || f > to) continue; float x = ax + (bx - ax) * f, y = ay + (by - ay) * f - sag * 4 * f * (1 - f), z = az + (bz - az) * f; aim(bx - ax, by - ay - sag * 4 * (1 - 2 * f), bz - az, i % 2 * 1.5708f);
            if (i % 2 == 1 || m.detail() < 0.6f) { box(m, x, y, z, half, s * 0.55f, u, tile, i, tint); continue; }
            for (int k = -1; k <= 1; k += 2) { float o = k * s * 0.42f; box(m, x + sx * o, y + sy * o, z + sz * o, half, u, u, tile, i + 40, tint); }
        }
        ink = w; crest = c;
    }
    /** A round plate standing across D: a hoop, a shield, a cuff. */
    static void disc(MagicMesh m, float x, float y, float z, float r, float half, int sides, int tile, int id, int tint) { body(sides, tile); ring(-half, r, r); ring(half, r, r); done(m, x, y, z, id, tint); }
    /** Slabs of the ground heaved up in a ring, leaning outward. */
    static void slabs(MagicMesh m, float x, float z, float r, float e, float stay, int many, float size, int tile, int salt, int tint) {
        if (e < 0 || e > stay) return; float k = pop(e / 2.5f) * (1 - smooth((e - stay * 0.75f) / (stay * 0.25f))); if (k < 0.03f) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float a = TAU * (i + 0.6f * rnd(i, salt)) / n, s = size * (0.6f + 0.6f * rnd(i, salt + 1)), c = cos(a), o = sin(a); aim(c * 0.75f, 0.85f, o * 0.75f, 0.2f * (rnd(i, salt + 2) - 0.5f)); jag = 0.18f; body(4, tile); ring(-s, s * 0.8f, s * 0.22f); ring(s * 0.75f, s * 0.6f, s * 0.16f); done(m, x + c * r, G + s * (0.75f * k - 0.55f), z + o * r, salt + i, tint); jag = 0; }
    }
    /** Every drawing starts with cool, polished iron. */
    private static void cool(float ground) { G = ground; gloss = 0.75f; heat = 0; jag = 0; ink = 0.018f; crest = EDGE; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        cool(-1.5f);
        switch (spell) {
            case STRIKE -> strike(m, t, len);
            case BULLET -> bullet(m, t, len);
            case SHRAPNEL -> shrapnel(m, t, dur, len);
            case RAIN -> falling(m, t, len);
            case SHACKLES -> thrown(m, t, dur, len);
            case CHARGE -> { G = -0.97f; charge(m, t, dur, len); }
            case ANVIL -> drop(m, t, len);
            case FILINGS -> filings(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        cool(0.03f);
        switch (spell) {
            case RAIN -> armoury(m, t, dur, r);
            case SHACKLES -> shackles(m, t, dur, r);
            case WALL -> wall(m, t, dur, r);
            case BELL -> { bell(m, t, dur, r); OwnEye.calm(m, t, dur); }
            case RUST -> rust(m, t, dur, r);
            case WAR -> war(m, t, dur, r);
            case ANVIL -> shadow(m, t, dur, r);
            case PULL -> pull(m, t, dur, r);
            case CURTAIN -> { curtain(m, t, dur, r); OwnEye.calm(m, t, dur); }
            case ULTIMATE -> ultimate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        cool(-0.97f);
        switch (spell) {
            case STRIKE -> struck(m, t, dur);
            case BULLET -> peel(m, t, dur, p);
            case RAIN -> planted(m, t, dur);
            case FIST -> fists(m, t, dur);
            case RUST -> { ringDust(m, 0, 0, 2.2f * p, t, dur, 12, 0xC0A85A30, 3); pieces(m, 0, G + 0.2f, 0, t, dur, 14, 1.2f * p, 0.35f, 0.16f, 2, FLAKES, 5, WHITE); }
            case WAR -> { float w = Math.min(1.6f, p); ringDust(m, 0, 0, 2.6f * w, t, dur, 16, DUST, 4); slabs(m, 0, 0, 2.3f * w, t, dur, 11, 0.55f, SOIL, 6, EARTH); pieces(m, 0, G + 0.1f, 0, t, dur, 12, 1.3f * w, 0.5f, 0.2f, 0, SOIL, 8, EARTH); scar(m, 0, 0, 2.6f * w, 0.8f * (1 - smooth((t - dur + 5) / 5)), 2, 0xFF2A2018); }
            case ANVIL -> landed(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }
    // ------------------------------------------------------------------ Iron Strike
    /** A glowing billet is drawn out into a spike and thrown; it cools on its way and sheds scale. */
    private static void strike(MagicMesh m, float t, float len) {
        float head = Math.min(len, 0.9f + 1.6f * t), at = 1 - smooth(head / 6), y = -0.20f * at, z = 0.28f * at, L = 0.7f + 1.7f * ease(t / 2.4f); sparks(m, 0.8f, -0.3f, 0.34f, t, 7, 12, 0.10f, 0.10f, 3, HOT); if (head >= len) return;
        heat = 1 - smooth((t - 0.4f) / 5); aim(1, 0, 0, t * 0.5f); float w = (0.10f + 0.14f / (0.4f + L)) * (own(m, 0, 0) ? 0.35f + 0.65f * smooth((t - 0.6f) / 2.4f) : 1), lo = head - L; spike(m, lo, y, z, L, w, PLATE, 1, IRON);
        for (int i = 0; i < 5; i++) { float s = 0.25f + 0.55f * i, x = lo - s, g = t - s / 1.6f; if (x > 0.5f && g > 0) m.sprite(SMOKE, false, x, y + 0.03f * i, z, 0.10f + 0.05f * i, i + t * 0.1f, alpha(SMOG, 0.55f * (1 - i / 5f))); }
        if (heat > 0.05f) beam(m, lo - 1.2f, y, z, lo + L * 0.6f, y, z, 0.02f, 0.22f, alpha(0xFFFF7A20, 0.5f * heat)); sparks(m, lo, y, z, (t * 1.0f) % 3, 3, 5, 0.09f, 0.08f, (int) (t / 3) + 7, HOT);
    }
    /** A forged spike along the frame: butt, collar, four-sided shaft. */
    static void spike(MagicMesh m, float x, float y, float z, float L, float w, int tile, int id, int tint) {
        body(4, tile); ring(0, w * 0.55f, w * 0.55f); ring(L * 0.10f, w * 0.75f, w * 0.75f); ring(L * 0.12f, w * 1.45f, w * 1.45f); ring(L * 0.20f, w * 1.45f, w * 1.45f); ring(L * 0.22f, w, w); ring(L * 0.72f, w * 0.72f, w * 0.72f); ring(L, 0, 0); done(m, x, y, z, id, tint);
    }
    /** It is stuck, rings, tips over and falls to scrap. */
    private static void struck(MagicMesh m, float t, float dur) {
        float fall = dur * 0.55f, e = t - fall, q = 0.10f * sin(t * 3) * (float) Math.exp(-t / 3); flash(m, -0.3f, 0.1f, 0, 0.8f, t, 3, 0xC0FFC070); sparks(m, -0.35f, 0.1f, 0, t, 12, 20, 0.22f, 0.20f, 5, HOT); ringDust(m, 0, 0, 0.8f, t, 9, 8, DUST, 4);
        heat = 0.5f * (1 - smooth(t / 5)); if (e < 1) { float d = Math.max(0, e) * 0.6f; aim(1, -0.22f + q - d, 0.05f, 0.4f); spike(m, -1.75f, 0.35f, -0.05f, 2.1f, 0.13f, PLATE, 2, IRON); } else { heat = 0; pieces(m, -0.9f, 0.0f, 0, e - 1, dur - fall - 1, 7, 0.35f, 0.18f, 0.26f, 1, PLATE, 6, IRON); }
        pieces(m, 0, -0.1f, 0, t, dur, 8, 0.9f, 0.4f, 0.10f, 2, HAMMERED, 9, DARK);
    }
    // ------------------------------------------------------------------ Iron Bullet
    /** A casing closes round the arm, is torn loose by the thrust and flies turning like a shell. */
    private static void bullet(MagicMesh m, float t, float len) {
        float on = 0.7f, head = Math.min(len, 1.75f + 1.8f * Math.max(0, t - on * 0.3f)), at = 1 - smooth((head - 1.7f) / 6), y = -0.30f * at, z = 0.34f * at, e = t - on;
        if (e >= 0) { flash(m, 1.2f, -0.3f, 0.34f, 0.7f, e, 2.5f, 0xB0FFB060); for (int i = 0; i < m.some(8, 4); i++) { float a = TAU * i / 8, q = e / 9; if (q < 1) { float d = 0.35f + 0.8f * ease(q); m.sprite(SMOKE, false, 1.1f - 0.5f * q, -0.30f + sin(a) * d, 0.34f + cos(a) * d, 0.18f + 0.22f * q, a + t * 0.05f, alpha(SMOG, 0.7f * (1 - q))); } } pieces(m, 1.0f, -0.35f, 0.34f, e, 13, 5, 0.6f, 0.22f, 0.13f, 2, RIVETS, 21, IRON); }
        if (head >= len) return; float R = 0.34f * (0.75f + 0.25f * ease(t / 0.7f)), x = head - 1.0f; aim(1, 0, 0, t * 0.55f); heat = 0.35f * (1 - smooth(e / 5)); shell(m, x, y, z, R, 3);
        for (int i = 0; i < 6; i++) { float X = x - 1.0f - i * 0.62f; if (X < 0.9f) break; float a = t * 0.55f - i * 0.75f, d = 0.10f + 0.05f * i; m.sprite(SMOKE, false, X, y + sin(a) * d, z + cos(a) * d, 0.20f + 0.05f * i, a, alpha(SMOG, 0.6f * (1 - i / 6f))); }
        if (e > 0) for (int i = 0; i < 3; i++) { float a = t * 0.55f + TAU * i / 3; m.streak(STREAK, false, x - 0.6f, y + sin(a) * R * 1.25f, z + cos(a) * R * 1.25f, -1.8f, 0, 0, 0.05f, 0, 0x90E8EEF6); }
    }
    /** The casing: riveted drum, two bands, a blunt nose. */
    private static void shell(MagicMesh m, float x, float y, float z, float R, int id) {
        body(8, CAST); ring(-R * 2.3f, R * 0.7f, R * 0.7f); tl = PLATE; ring(-R * 2.1f, R * 1.12f, R * 1.12f); ring(-R * 1.75f, R * 1.12f, R * 1.12f); tl = RIVETS; ring(-R * 1.7f, R * 0.92f, R * 0.92f); tl = PLATE; ring(R * 0.7f, R * 0.92f, R * 0.92f); ring(R * 0.75f, R * 1.08f, R * 1.08f); tl = HAMMERED; ring(R * 1.15f, R * 1.08f, R * 1.08f); ring(R * 2.1f, R * 0.68f, R * 0.68f); ring(R * 2.75f, R * 0.18f, R * 0.18f); done(m, x, y, z, id, IRON);
    }
    /** It bursts: the drum peels open into six strips, plates and sparks fly, the ground is torn. */
    private static void peel(MagicMesh m, float t, float dur, float p) {
        float w = Math.max(0.5f, p), k = ease(t / 3), gone = 1 - smooth((t - 6) / 5); flash(m, 0, 0.1f, 0, 1.6f * w, t, 4, 0xD0FFB458); sparks(m, 0, 0.1f, 0, t, 14, 30, 0.42f * w, 0.34f, 5, HOT); ringDust(m, 0, 0, 2.0f * w, t, 14, 16, DUST, 4); scar(m, 0, 0, 1.9f * w, 0.85f * (1 - smooth((t - dur + 5) / 5)), 1, 0xFF241C16); heat = 0.8f * (1 - smooth(t / 7));
        if (gone > 0.05f) for (int i = 0; i < 6; i++) { float a = TAU * i / 6, c = cos(a), s = sin(a), o = 0.25f + 0.7f * k * w; aim(c * (0.3f + 0.9f * k), 1.1f - 0.9f * k, s * (0.3f + 0.9f * k), 0); body(4, HAMMERED); ring(0, 0.30f * w * gone, 0.05f); ring(0.5f * w, 0.26f * w * gone, 0.04f, 0, -0.16f * k); ring(1.0f * w * (0.5f + 0.5f * gone), 0.12f * w * gone, 0.02f, 0, -0.45f * k); done(m, c * o * 0.5f, 0.0f, s * o * 0.5f, i, IRON); }
        heat *= 0.7f; pieces(m, 0, 0.1f, 0, t, dur, 18, 1.5f * w, 0.55f, 0.22f, 2, RIVETS, 31, IRON); pieces(m, 0, G + 0.1f, 0, t, dur, 10, 1.1f * w, 0.5f, 0.17f, 0, SOIL, 37, EARTH);
        for (int i = 0; i < m.some(7, 3); i++) { float a = TAU * i / 7 + 0.4f, q = t / dur, d = 1.0f * w * ease(t / 8); m.sprite(SMOKE, false, cos(a) * d, 0.1f + 0.9f * q, sin(a) * d, (0.35f + 0.5f * q) * w, a + t * 0.02f, alpha(SMOG, 0.75f * (1 - q))); }
    }
    // ------------------------------------------------------------------ Iron Shrapnel
    /** An iron fist of heavy blocks; the frame must point along the arm. s = half its width. */
    static void fist(MagicMesh m, float x, float y, float z, float s, int id, int tint) {
        float ax = dx, ay = dy, az = dz, bx = sx, by = sy, bz = sz, cx = nx, cy = ny, cz = nz; box(m, x, y, z, s * 0.75f, s, s * 0.8f, RIVETS, id, tint);
        for (int i = 0; i < 4; i++) { float o = (i - 1.5f) * s * 0.5f, f = s * 0.95f; box(m, x + ax * f + bx * o + cx * s * 0.2f, y + ay * f + by * o + cy * s * 0.2f, z + az * f + bz * o + cz * s * 0.2f, s * 0.3f, s * 0.22f, s * 0.55f, HAMMERED, id + 2 + i, tint); }
        float f = s * 0.35f; box(m, x + ax * f + bx * s * 1.1f - cx * s * 0.3f, y + ay * f + by * s * 1.1f - cy * s * 0.3f, z + az * f + bz * s * 1.1f - cz * s * 0.3f, s * 0.5f, s * 0.2f, s * 0.3f, HAMMERED, id + 8, tint);
        f = -s * 1.1f; box(m, x + ax * f, y + ay * f, z + az * f, s * 0.38f, s * 1.12f, s * 0.95f, CAST, id + 9, shade(tint, 0.8f));
    }
    /** The fist grows before the mage, cracks and goes off like a shotgun. */
    private static void shrapnel(MagicMesh m, float t, float dur, float len) {
        float hit = 1.6f, e = t - hit, x = 1.75f, y = -0.42f, z = 0.10f; heat = 0.9f * smooth((t - 0.6f) / 1); if (e < 0) { aim(1, 0.1f, -0.03f, 0); fist(m, x - 0.35f * (1 - ease(t / 1.2f)), y, z, 0.36f * pop(t / 1.1f), 4, IRON); return; }
        flash(m, x, y, z, 0.9f, e, 2.5f, 0xC8FFB868); heat = 0.8f * (1 - smooth(e / 4)); float w = ink; ink = 0.012f; crest = 0;
        for (int i = 0, n = m.some(34, 14); i < n; i++) {
            float a = 2.4f * i, o = 0.62f * (float) Math.sqrt((i + 0.5f) / n), v = 1.25f + 0.5f * rnd(i, 3), far = (len - x) * (0.80f + 0.30f * rnd(i, 4)) , d = Math.min(far, v * e), up = o * sin(a) * 0.55f + 0.05f, sd = o * cos(a), f = d / Math.max(0.1f, len - x), late = Math.max(0, e - far / v), Y0 = y + up * d - 0.006f * e * e - 0.05f * late * late, gone = 1 - smooth((e - 7 - 3 * rnd(i, 6)) / 3); if (Y0 < G + 0.05f) Y0 = G + 0.05f; if (gone < 0.03f) continue;
            if (d < far) aim(1, up - 0.012f * e, sd, i + e * 0.6f); else aim(cos(i), -0.6f, sin(i), i); float L = (0.20f + 0.22f * rnd(i, 5)) * gone * Math.min(1, far(m, x + d, Y0, z + sd * d) / 2.6f); body(4, i % 3 == 0 ? RIVETS : PLATE); ring(-L, 0, 0); ring(-L * 0.1f, L * 0.32f, L * 0.18f); ring(L * 1.3f, 0, 0); done(m, x + d, Y0, z + sd * d, i, IRON);
            if (d < far && i % 2 == 0) m.streak(STREAK, true, x + d, Y0, z + sd * d, -1.1f, -up * 1.1f, -sd * 1.1f, 0.05f, 0, alpha(0xFFFFA848, 0.8f * (1 - smooth(e / 5))));
        }
        ink = w; for (int i = 0; i < m.some(8, 4); i++) { float a = TAU * i / 8, q = e / 9, d = 0.3f + 1.0f * ease(q); if (q < 1) m.sprite(SMOKE, false, x + 0.5f + 1.6f * q * rnd(i, 8), y + sin(a) * d * 0.7f, z + cos(a) * d, 0.22f + 0.3f * q, a, alpha(SMOG, 0.6f * (1 - q))); }
    }
    // ------------------------------------------------------------------ Iron Sword Rain
    /** Eight swords hang in a ring over the field, points down, and leave it one by one (2, 5, 8 ... like the falling ones). */
    private static void armoury(MagicMesh m, float t, float dur, float r) {
        for (int i = 0; i < 8; i++) {
            float off = 2 + 3 * i, in = pop((t - 0.12f * i) / 1.6f); if (in <= 0 || t > off + 1.2f) continue; float a = TAU * i / 8 + 0.02f * t, q = Math.max(0, t - off), s = 1 + 0.25f * (r / 4 - 1), X0 = cos(a) * r * 0.72f, Z0 = sin(a) * r * 0.72f, Y0 = 8.6f + 0.12f * sin(t * 0.7f + i) + (q > 0 ? 0.5f * q : 0);
            heat = 0.9f * (1 - smooth(t / 5)); aim(0, -1, 0, a + 0.4f); great(m, X0, Y0, Z0, 2.3f * s * in * (1 - smooth(q / 1.2f)), 0.21f * s, i);
        }
        ringDust(m, 0, 0, r * 0.8f, t - 8, 16, 14, DUST, 4);
    }
    private static void great(MagicMesh m, float x, float y, float z, float L, float w, int id) { if (L > 0.1f) sword(m, x, y, z, L, w, PLATE, HAMMERED, id * 5, IRON, 0xFF8A5A3A); }
    /** One falls: here +x is down. */
    private static void falling(MagicMesh m, float t, float len) {
        float f = clamp(t / 5), tip = len * (0.12f + 0.88f * f * f); if (t >= 5.2f) return; aim(1, 0, 0, 0.6f); great(m, tip - 2.3f, 0, 0, 2.3f, 0.21f, 3);
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.5f; m.streak(STREAK, false, tip - 1.2f, sin(a) * 0.3f, cos(a) * 0.3f, -2.6f * f, 0, 0, 0.045f, 0, alpha(0xE0EEF3FA, f)); }
    }
    /** It stands in the ground, trembles, leans and breaks. */
    private static void planted(MagicMesh m, float t, float dur) {
        float q = 0.16f * sin(t * 2.7f) * (float) Math.exp(-t / 4), end = dur - 13, e = t - end; ringDust(m, 0, 0, 0.8f, t, 9, 8, DUST, 4); pieces(m, 0, G + 0.05f, 0, t, 16, 8, 0.7f, 0.42f, 0.13f, 0, SOIL, 5, EARTH); sparks(m, 0, G + 0.1f, 0, t, 7, 8, 0.12f, 0.2f, 6, HOT); scar(m, 0, 0, 0.8f, 0.8f * (1 - smooth((t - end) / 8)), 3, 0xFF241C16);
        if (e < 0) { aim(0.12f + q, -1, 0.10f, 0.6f); great(m, -0.17f - q, G + 1.75f, -0.15f, 2.2f, 0.21f, 4); } else pieces(m, 0, G + 1.0f, 0, e, 13, 7, 0.4f, 0.2f, 0.27f, 1, PLATE, 7, IRON);
    }
    // ------------------------------------------------------------------ Iron Shackles
    /** Two chains with open cuffs are flung out of the hand. */
    private static void thrown(MagicMesh m, float t, float dur, float len) {
        float f = clamp(t / 3), out = 1 - smooth((t - 4.5f) / 3); if (out <= 0) return; for (int k = -1; k <= 1; k += 2) { float hx = 0.7f + (len - 0.7f) * f, bow = k * 0.9f * sin(PI * Math.min(1, f)) * 0.5f + k * 0.35f * f; chain(m, 0.8f, -0.36f, 0.33f, hx, 0.05f * k, bow, 0.35f * (1 - f) + 0.8f * (1 - out), 0.11f, 1 - out, 1, PLATE, IRON); if (t < 3.4f) { aim(1, 0, 0, t * 0.5f + k); disc(m, hx, 0.05f * k, bow, 0.24f, 0.07f, 8, RIVETS, 5, IRON); } }
    }
    /** Cuffs snap shut on wrists and ankles, four stakes drive in and draw the chains tight; at the end the links fall. */
    private static void shackles(MagicMesh m, float t, float dur, float r) {
        float s = r / 1.6f, end = dur - 7, e = t - end, shut = clamp((t - 2.0f) / 0.8f), live = e < 0 ? 1 : 1 - smooth(e / 6); sparks(m, 0, 0.8f * s, 0, t - 2.8f, 9, 18, 0.16f, 0.12f, 4, HOT);
        for (int i = 0; i < 4; i++) {
            boolean arm = i < 2; float k = i % 2 * 2 - 1, cy = (arm ? 0.82f : 0.17f) * s, cz = (arm ? 0.38f : 0.14f) * s, R = (arm ? 0.21f : 0.20f) * s, a = (arm ? 0.62f : 2.4f) * k, sx0 = cos(a) * r * 1.05f, sz0 = sin(a) * r * 1.05f, down = ease((t - 2.4f - 0.3f * i) / 1.2f), fall = e > 0 ? Math.min(cy - 0.08f, 0.05f * e * e) : 0, tug = 0.05f * sin(t * 1.7f + i) * (float) Math.exp(-((t + i * 5) % 22) / 5);
            up(0); float open = (1 - shut) * 0.45f * s; for (int h = -1; h <= 1; h += 2) { body(8, RIVETS); ring(-0.09f * s, R * 0.55f, R * 1.02f); ring(0.09f * s, R * 0.55f, R * 1.02f); if (live > 0.1f && t > 1.4f) done(m, h * (R * 0.5f + open), cy - fall, cz * k, i * 3 + h, shade(IRON, 0.9f)); }
            if (t > 2) box(m, 0, cy - fall, cz * k + k * R * 1.3f, 0.06f * s, 0.07f * s, 0.06f * s, PLATE, i, IRON);
            if (down > 0) { aim(cos(a) * -0.25f, -1, sin(a) * -0.25f, 0.3f); float L = 0.95f * s; spike(m, sx0, 0.72f * s + 2.2f * (1 - down) - (1 - live) * 0.9f, sz0, L, 0.09f * s, CAST, 60 + i, DARK); }
            if (down >= 1) { float n = ease((t - 4.2f) / 1.0f); if (e < 0) chain(m, sx0, 0.55f * s, sz0, 0, cy, cz * k + k * R * 1.3f, 0.35f * s * (1 - n) + tug, 0.085f * s, 0, n, PLATE, IRON); else pieces(m, sx0 * 0.5f, 0.4f * s, sz0 * 0.5f, e, 7, 5, 0.3f, 0.12f, 0.11f, 2, PLATE, i * 7, IRON); }
            if (down >= 1) ringDust(m, sx0, sz0, 0.35f * s, t - 3.6f - 0.3f * i, 7, 5, DUST, i);
        }
    }
    // ------------------------------------------------------------------ Iron Charge
    /** A cannonball as high as a man rolls the way in three ticks, ploughs the ground and springs open round the mage. */
    private static void charge(MagicMesh m, float t, float dur, float len) {
        float go = 2.8f, x = len * clamp(t / go), e = t - go, R = 0.98f;
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = (i + 0.5f) / n, b = t - go * f; if (b < 0) continue; float gone = 1 - smooth((b - dur * 0.45f) / (dur * 0.35f)); if (gone < 0.05f) continue; for (int k = -1; k <= 1; k += 2) { float s = (0.20f + 0.12f * rnd(i, 3 + k)) * gone * pop(b / 1.5f); aim(-0.5f, 0.8f, 0.7f * k, i); jag = 0.2f; body(4, SOIL); ring(-s, s, s * 0.6f); ring(s, s * 0.7f, s * 0.4f); done(m, f * len, G + s * 0.5f, k * (0.55f + 0.15f * rnd(i, 5)), i * 3 + k, EARTH); jag = 0; } dust(m, f * len, G + 0.3f + 0.05f * b, 0.6f * (rnd(i, 6) - 0.5f), 0.35f + 0.05f * b, i, DUST, 0.7f * gone * (1 - b / dur)); }
        if (e < 0) {
            aim(0.0001f, 0, 1, x / R); float g = x / R; dx = 0; dy = 0; dz = 1; sx = cos(g); sy = -sin(g); sz = 0; nx = dy * sz - dz * sy; ny = dz * sx - dx * sz; nz = dx * sy - dy * sx; body(8, HAMMERED); ring(-R, R * 0.42f, R * 0.42f); ring(-R * 0.72f, R * 0.78f, R * 0.78f); tl = RIVETS; ring(-R * 0.25f, R, R); tl = HAMMERED; ring(R * 0.25f, R, R); ring(R * 0.72f, R * 0.78f, R * 0.78f); ring(R, R * 0.42f, R * 0.42f); if (!(own(m, len, 0) && x > len - 2.2f)) done(m, x, G + R, 0, 3, IRON);
            for (int i = 0; i < 5; i++) { float a = -0.4f + 0.95f * i; m.streak(STREAK, false, x - 0.8f, G + R + sin(a) * R * 0.95f, cos(a) * R * 0.95f, -2.8f, 0, 0, 0.06f, 0, 0xA0E8EEF6); } sparks(m, x, G + 0.1f, 0, (t * 1.0f) % 1.4f, 3, 6, 0.2f, 0.15f, (int) t + 5, HOT);
        } else { flash(m, len + 0.6f, 0, 0, 0.8f, e, 2, 0x90FFD8A0); ringDust(m, len, 0, 1.3f, e, 9, 12, DUST, 7); sparks(m, len + 0.7f, G + 0.3f, 0, e, 7, 14, 0.25f, 0.2f, 8, HOT); pieces(m, len + 0.5f, 0.1f, 0, e, dur - go, 11, 1.4f, 0.32f, 0.34f, 2, RIVETS, 9, IRON); }
    }
    // ------------------------------------------------------------------ Iron Fist
    /** Two fists as big as a chest are riveted together before the mage and knocked against each other; then three plates circle the hips for as long as it lasts. */
    private static void fists(MagicMesh m, float t, float dur) {
        float hit = 9, e = t - hit; heat = 0.85f * (1 - smooth(t / 7));
        if (t < 18) { float gone = 1 - smooth((t - 13) / 4), gap = t < 6 ? 0.80f : t < hit ? 0.80f + 0.35f * smooth((t - 6) / 2) - 0.80f * smooth((t - 8) / 1) : 0.36f + 0.14f * ease(e / 3); for (int k = -1; k <= 1; k += 2) { float s = 0.31f * pop((t - 0.8f) / 3) * gone; if (s < 0.02f) continue; aim(0.35f, 0.05f, -k, k > 0 ? 3.14f : 0); fist(m, 1.15f, 0.24f, k * gap, s, 10 + k, IRON); } }
        for (int i = 0; i < m.some(12, 6) && t < 5; i++) { float a = 2.4f * i, q = clamp(t / 4 - 0.03f * i), d = 1.5f * (1 - smooth(q)); aim(cos(a), sin(a), 0.3f, t); if (q < 0.97f) box(m, 1.05f + 0.3f * cos(a) * d, 0.1f + sin(a) * d * 0.7f, (i % 2 * 2 - 1) * 0.75f + cos(a) * d, 0.12f, 0.10f, 0.03f, RIVETS, i, IRON); }
        if (e >= 0) { flash(m, 1.1f, 0.05f, 0, 0.7f, e, 3, 0xD0FFD090); sparks(m, 1.1f, 0.05f, 0, e, 13, 26, 0.24f, 0.22f, 6, HOT); }
        heat = 0; float in = ease((t - 14) / 4) * (1 - smooth((t - dur + 4) / 4)); if (in > 0.03f) for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + t * 0.09f, R = 0.85f, c = cos(a), s = sin(a); aim(-s, 0.12f * sin(t * 0.13f + i), c, 0); box(m, c * R, -0.42f + 0.05f * sin(t * 0.11f + 2 * i), s * R, 0.15f * in, 0.05f, 0.05f, HAMMERED, i, IRON); for (int k = -1; k <= 1; k += 2) box(m, c * R + dx * k * 0.10f, -0.42f + 0.05f * sin(t * 0.11f + 2 * i) + 0.10f * in, s * R + dz * k * 0.10f, 0.06f * in, 0.05f, 0.05f, RIVETS, i + 9, IRON); }
        if (t > dur - 4) pieces(m, 0, -0.4f, 0, t - dur + 4, 4, 6, 0.6f, 0.1f, 0.1f, 2, RIVETS, 4, IRON);
    }
    // ------------------------------------------------------------------ Iron Wall
    /** A gate of riveted slabs shoots out of the ground, ribs and spikes on it; at the end it goes down again. */
    private static void wall(MagicMesh m, float t, float dur, float r) {
        float u = ease(t / 2.6f) * (1 - smooth((t - dur + 9) / 8)), H = 3.15f; if (u <= 0.01f) return; ringDust(m, 0, 0, 1.6f, t, 12, 14, DUST, 4); ringDust(m, 0, 0, 1.5f, t - dur + 9, 9, 12, DUST, 8); heat = 0.55f * (1 - smooth(t / 9)); pieces(m, 0, G, 0, t, 16, 14, 1.1f, 0.5f, 0.17f, 0, SOIL, 3, EARTH); DENSE = 1.1f;
        for (int i = 0; i < 4; i++) { float z = (i - 1.5f) * 1.03f, k = ease((t - 0.35f * Math.abs(i - 1.5f)) / 2.4f) * u, h = H * k + 0.12f * (i % 2); up(0); body(4, RIVETS); ring(0, 0.64f, 0.52f); ring(h * 0.34f, 0.64f, 0.52f); tl = HAMMERED; ring(h * 0.36f, 0.60f, 0.52f); tl = RIVETS; ring(h * 0.66f, 0.60f, 0.52f); ring(h * 0.68f, 0.64f, 0.52f); ring(h, 0.64f, 0.52f); done(m, 0, G, z, i * 7, shade(IRON, 0.88f + 0.1f * (i % 2))); for (int s = -1; s <= 1; s++) { body(4, PLATE); ring(0, 0.16f, 0.12f); ring(0.5f * k, 0, 0); done(m, 0, G + h, z + s * 0.33f, i * 3 + s, IRON); } }
        for (int k = -1; k <= 1; k += 2) { up(0); body(4, CAST); ring(0, 0.85f, 0.20f); ring(H * 0.8f * u, 0.70f, 0.18f); ring(H * 1.08f * u, 0.30f, 0.16f); done(m, 0, G, k * 2.18f, 50 + k, DARK); aim(0, 0, 1, 0); box(m, 0.70f * k, G + H * 0.35f * u, 0, 2.05f, 0.09f, 0.14f, CAST, 60 + k, DARK); box(m, 0.70f * k, G + H * 0.67f * u, 0, 2.05f, 0.09f, 0.14f, CAST, 64 + k, DARK); }
        DENSE = 0.7f;
    }
    // ------------------------------------------------------------------ Immovable Guardian Deity
    /** Profile of the bell: heights and widths. The carved figure of the original is left out; it carries plain bands and knobs. */
    private static final float[] BH = {0, 0.30f, 0.42f, 0.95f, 1.75f, 1.90f, 2.10f, 2.25f, 3.05f, 3.55f, 3.85f, 3.98f}, BW = {1.0f, 0.98f, 0.90f, 0.80f, 0.71f, 0.75f, 0.75f, 0.69f, 0.62f, 0.50f, 0.30f, 0.12f};
    private static final int[] BT = {PLATE, PLATE, RIVETS, HAMMERED, PLATE, PLATE, PLATE, HAMMERED, HAMMERED, HAMMERED, CAST, CAST};
    /** It comes down over the mage with a blow, stands, then lifts and hangs over them and tolls once a second; at the end it cracks and falls in plates. */
    private static void bell(MagicMesh m, float t, float dur, float r) {
        float hit = 4, end = dur - 10, e = t - hit, k = r / 3.5f, lift = 2.35f * smooth((t - 16) / 10), y = G + (t < hit ? 9 * (1 - (t / hit) * (t / hit)) : lift + 0.25f * Math.abs(sin(e * 2)) * (float) Math.exp(-e / 2)), toll = (t - 40) % 20; boolean in = len(m.eye(0), 0, m.eye(2)) < r * 0.95f; DENSE = 1.2f;
        if (e >= 0) { ringDust(m, 0, 0, r, e, 14, 22, DUST, 4); pieces(m, 0, G + 0.05f, 0, e, 16, 12, r * 0.4f, 0.4f, 0.2f, 0, SOIL, 5, EARTH); sparks(m, r * 0.7f, G + 0.1f, 0, e, 8, 8, 0.2f, 0.2f, 6, HOT); }
        if (t < end) {
            float sway = t > 40 ? 0.045f * sin(toll * 0.9f) * (float) Math.exp(-toll / 7) : 0; aim(sway, 1, 0, 0); if (!in || t > hit + 1) { body(12, PLATE); for (int i = 0; i < 12; i++) { tl = BT[i]; ring(BH[i] * k * 1.12f, BW[i] * r, BW[i] * r); } done(m, 0, y, 0, 3, IRON); }
            if (m.eye(1) < y) { body(12, CAST); aim(sway, 1, 0, 0); ring(3.4f * k, 0.3f * r, 0.3f * r); ring(2.2f * k, 0.62f * r, 0.62f * r); ring(0.9f * k, 0.74f * r, 0.74f * r); ring(0, 0.99f * r, 0.99f * r); inside(m, 0, y, 0, 5, DARK); aim(-sway * 5, -1, 0, 0); body(6, CAST); ring(-3.0f * k, 0.05f, 0.05f); ring(-1.1f * k, 0.07f, 0.07f); ring(-0.9f * k, 0.30f * k, 0.30f * k); ring(-0.4f * k, 0.38f * k, 0.38f * k); ring(-0.1f * k, 0.12f, 0.12f); done(m, 0, y, 0, 6, IRON); }
            aim(sway, 1, 0, 0); if (!in) { for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = TAU * i / n; float R = r * 0.655f, h = 2.65f * k * 1.12f; aim(cos(a), 0.12f, sin(a), 0); body(4, PLATE); ring(0, 0.20f * k, 0.20f * k); ring(0.22f * k, 0.07f * k, 0.07f * k); done(m, cos(a) * R, y + h, sin(a) * R, i, IRON); } aim(0, 0, 1, 0); disc(m, 0, y + 4.75f * k, 0, 0.42f * k, 0.13f * k, 8, PLATE, 9, IRON); }
            if (t > 40) for (int i = 0; i < 2; i++) { float q = (toll - 3 * i) / 14; if (q > 0 && q < 1) hoop(m, 0, G + (lift + 0.3f) * (1 - ease(q)) + 0.04f, 0, r * (0.95f + 0.35f * q), 0.05f * (1 - q) + 0.01f, alpha(0xFFD8E0EC, 0.45f * (1 - q))); }
        } else { pieces(m, 0, y + 1.6f, 0, t - end, dur - end, 34, r * 0.75f, 0.2f, 0.5f * k, 2, HAMMERED, 11, IRON); sparks(m, 0, y + 1.5f, 0, t - end, 8, 16, 0.4f, 0.2f, 8, HOT); }
        DENSE = 0.7f;
    }
    /** The inner side of a hollow body: only its walls, no lids. */
    private static void inside(MagicMesh m, float x, float y, float z, int id, int tint) { float w = ink; ink = 0; float g = gloss; gloss = 0.3f; hollow = true; done(m, x, y, z, id, tint); hollow = false; ink = w; gloss = g; }
    /** A level hoop of light, thin. */
    static void hoop(MagicMesh m, float x, float y, float z, float r, float half, int c) { for (int i = 0, n = m.some(24, 12); i <= n; i++) { float a = TAU * i / n; m.point(x + cos(a) * r, y, z + sin(a) * r, Math.min(half, 0.012f * far(m, x + cos(a) * r, y, z + sin(a) * r)), c); } m.ribbon(SOFT, true, 0, 0.5f); }
    // ------------------------------------------------------------------ Rust Field
    /** Old iron comes up out of the ground and rots before your eyes; the rust creeps outward and peels off in flakes. */
    private static void rust(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 8) / 8), wide = ease(t / 12); gloss = 0.15f; crest = 0; ink = 0.014f;
        for (int i = 0, n = m.some(64, 26); i < n; i++) { float f = (float) Math.sqrt((i + 0.5f) / n), a = 2.4f * i, k = pop((wide - f * 0.8f) * 4) * out; if (k < 0.04f) continue; float s = r * 0.13f * (0.7f + 0.6f * rnd(i, 2)) * k, X0 = cos(a) * f * r * 0.96f, Z0 = sin(a) * f * r * 0.96f, curl = 0.10f + 0.12f * rnd(i, 3); aim(cos(a * 3), curl, sin(a * 3), curl); jag = 0.35f; body(5, FLAKES); ring(-0.015f, s, s); ring(0.02f, s * 0.9f, s * 0.9f); float ax = dx, ay = dy, az = dz; dx = nx; dy = Math.max(0.6f, Math.abs(ny)); dz = nz; up(i); dy = 1; sy = curl; done(m, X0, G + 0.03f + 0.05f * rnd(i, 4), Z0, i, shade(WHITE, 0.55f + 0.45f * rnd(i, 5))); jag = 0; }
        for (int i = 0; i < 7; i++) {
            float a = TAU * (i + 0.5f * rnd(i, 7)) / 7, R = r * (0.40f + 0.42f * rnd(i, 8)), born = 1 + 0.8f * i, u = pop((t - born) / 3), eat = smooth((t - 14 - 5 * i) / 70), e = t - (dur - 34 + 3.2f * i); if (u <= 0) continue; float h = (1.5f + 1.5f * rnd(i, 9)), X0 = cos(a) * R, Z0 = sin(a) * R, w = 0.17f * (1 - 0.45f * eat);
            if (e < 0) { aim(0.45f * cos(a * 2.3f), 1, 0.45f * sin(a * 2.3f), a); jag = 0.10f + 0.35f * eat; int c = blend(IRON, 0xFFD07038, eat), tile = eat > 0.35f ? FLAKES : RIVETS; float b = -0.4f - h * (1 - Math.min(1, u)); body(4, tile); ring(b, w, w * 0.45f); ring(b + h * 0.4f + 0.2f, w * (1 - 0.3f * eat), w * 0.4f); ring(b + h * 0.75f + 0.3f, w * (1 - 0.5f * eat), w * 0.4f); ring(b + h + 0.4f, w * (1 - 0.4f * eat), w * 0.3f); done(m, X0, G, Z0, i * 3, c); for (int k = -1; k <= 1; k += 2) { body(4, tile); ring(b, w * 0.35f, w * 1.0f, k * w, 0); ring(b + h * (1 - 0.35f * eat * (k + 1)) + 0.3f, w * 0.28f, w * 0.8f, k * w, 0); done(m, X0, G, Z0, i * 3 + k, shade(c, 0.85f)); } jag = 0; ringDust(m, X0, Z0, 0.35f, t - born, 8, 5, 0xB0A87850, i); }
            else pieces(m, X0, G + h * 0.6f, Z0, e, 20, 6, 0.5f, 0.12f, 0.22f, 2, FLAKES, i * 9, WHITE);
        }
        for (int i = 0, n = m.some(30, 10); i < n; i++) { float life = 34, b = (t + i * life / n) % life, q = b / life; if (t < b) continue; float a = 2.4f * i + 0.03f * b, R = r * (0.25f + 0.7f * rnd(i, 12)), s = 0.075f * sin(PI * q) * out * debris(m, cos(a) * R, 2.6f * q, sin(a) * R); if (s < 0.01f) continue; aim(cos(b * 0.3f + i), sin(b * 0.21f + i), sin(b * 0.3f), b * 0.2f); box(m, cos(a) * R, G + 0.1f + 2.6f * q, sin(a) * R, s, s * 0.8f, s * 0.15f, FLAKES, i, WHITE); }
        for (int i = 0; i < m.some(12, 5); i++) { float b = (t + i * 5) % 40, q = b / 40, a = 2.4f * i, R = r * (0.3f + 0.6f * rnd(i, 14)); if (t > b) dust(m, cos(a) * R + q, G + 0.3f + 0.7f * q, sin(a) * R, 0.5f + 0.7f * q, i, 0x90A8602C, 0.6f * sin(PI * q) * out); }
    }
    // ------------------------------------------------------------------ Iron God of War
    /** A block of the giant: middle, half sizes (forward, up, side). It flies in from outside at the start and drops off at the end. */
    private static void part(MagicMesh m, float x, float y, float z, float a, float b, float c, int tile, int id, int tint, float t, float end) {
        float in = ease((t - 0.35f * (id % 9)) / 4), e = t - end - 0.25f * (id % 7); if (in <= 0.02f) return; float o = 1 - in, g = e > 0 ? e : 0; x += x * o * 1.6f + (e > 0 ? 0.10f * g * (rnd(id, 5) - 0.5f) : 0); z += z * o * 1.6f + (z > 0 ? 0.12f : -0.12f) * g; y += o * 1.2f - 0.07f * g * g; float k = in * (1 - smooth((g - 7) / 4)); if (k < 0.04f || y < G - b) return; dx = 0; dy = 1; dz = 0; float w = g * 0.12f * (rnd(id, 6) - 0.5f); sx = cos(w); sy = sin(w); sz = 0; dx = -sin(w); dy = cos(w); nx = 0; ny = 0; nz = -1; nx = dy * sz - dz * sy; ny = dz * sx - dx * sz; nz = dx * sy - dy * sx; box(m, x, Math.max(y, G + 0.1f), z, b * k, a * k, c * k, tile, id, tint);
    }
    /** The war god stands over the mage, seven blocks tall, and stamps once a second. The mage stands between its feet. */
    private static void war(MagicMesh m, float t, float dur, float r) {
        float end = dur - 14, s = r / 5, beat = t % 20, foot = t < 16 ? 0 : beat > 12 ? smooth((beat - 12) / 6) * (beat > 18.8f ? 1 - smooth((beat - 18.8f) / 1.2f) : 1) : 0; boolean left = (int) (t / 20) % 2 == 0; float bob = 0.05f * sin(t * 0.16f), hit = t < 16 ? 0 : (float) Math.exp(-beat / 3) * 0.12f; ink = 0.03f; DENSE = 1.3f; heat = 0.8f * (1 - smooth((t - 3) / 9)); float ly = G;
        for (int k = -1; k <= 1; k += 2) {
            float up = k < 0 == left ? foot * 0.75f * s : 0, z = 1.25f * k * s, fx0 = -0.35f * s + up * 0.4f; int n = k < 0 ? 0 : 40;
            part(m, fx0 + 0.35f * s, ly + 0.24f * s + up, z, 0.85f * s, 0.24f * s, 0.48f * s, HAMMERED, n + 1, IRON, t, end); part(m, fx0, ly + 1.15f * s + up, z, 0.42f * s, 0.75f * s, 0.40f * s, RIVETS, n + 2, IRON, t, end); part(m, fx0 + 0.28f * s, ly + 1.95f * s + up, z, 0.36f * s, 0.28f * s, 0.40f * s, PLATE, n + 3, IRON, t, end); part(m, fx0, ly + 2.55f * s + up * 0.6f, z * 0.88f, 0.42f * s, 0.55f * s, 0.44f * s, CAST, n + 4, DARK, t, end);
            float sw = k > 0 ? -0.6f * hit : hit, ax = -0.2f * s, az = 1.95f * k * s; part(m, -0.35f * s, ly + 5.35f * s + bob, 1.72f * k * s, 0.72f * s, 0.34f * s, 0.62f * s, HAMMERED, n + 5, IRON, t, end); part(m, -0.35f * s, ly + 5.78f * s + bob, 1.85f * k * s, 0.5f * s, 0.12f * s, 0.42f * s, PLATE, n + 6, IRON, t, end); part(m, ax, ly + 4.55f * s + bob, az, 0.34f * s, 0.6f * s, 0.34f * s, CAST, n + 7, DARK, t, end);
            part(m, ax + 0.55f * s, ly + 3.75f * s + bob + sw, az, 0.75f * s, 0.36f * s, 0.38f * s, RIVETS, n + 8, IRON, t, end); part(m, ax + 1.45f * s, ly + 3.75f * s + bob + sw, az, 0.32f * s, 0.38f * s, 0.42f * s, HAMMERED, n + 9, IRON, t, end); part(m, 0.25f * s, ly + 2.7f * s + bob, 0.62f * k * s, 0.10f * s, 0.5f * s, 0.5f * s, RIVETS, n + 10, IRON, t, end);
        }
        part(m, -0.4f * s, ly + 3.2f * s + bob, 0, 0.55f * s, 0.32f * s, 1.05f * s, CAST, 21, DARK, t, end); part(m, -0.4f * s, ly + 4.5f * s + bob, 0, 0.78f * s, 1.0f * s, 1.30f * s, RIVETS, 22, IRON, t, end); part(m, 0.42f * s, ly + 4.75f * s + bob, 0, 0.12f * s, 0.6f * s, 0.95f * s, HAMMERED, 23, IRON, t, end);
        float hy = ly + 6.15f * s + bob; part(m, -0.35f * s, hy, 0, 0.55f * s, 0.55f * s, 0.55f * s, HAMMERED, 24, IRON, t, end); part(m, -0.35f * s, hy + 0.72f * s, 0, 0.75f * s, 0.26f * s, 0.10f * s, CAST, 25, 0xFFB04838, t, end); part(m, 0.24f * s, hy + 0.12f * s, 0, 0.05f * s, 0.10f * s, 0.46f * s, CAST, 26, 0xFF20242C, t, end); for (int k = -1; k <= 1; k += 2) part(m, -0.3f * s, hy + 0.35f * s, 0.68f * k * s, 0.12f * s, 0.42f * s, 0.12f * s, PLATE, 27 + k, IRON, t, end);
        if (t > 6 && t < end) for (int k = -1; k <= 1; k += 2) { m.sprite(SOFT, true, 0.34f * s, hy + 0.12f * s, 0.22f * k * s, 0.20f * s, 0, 0xFFFF8A30); m.sprite(SOFT, true, 0.35f * s, hy + 0.12f * s, 0.22f * k * s, 0.09f * s, 0, 0xFFFFF2C0); }
        if (t < end + 3) { heat = 0; float chop = t < 16 ? 0 : beat < 3 ? 1 : beat > 16.5f ? smooth((beat - 16.5f) / 3.5f) : 1 - smooth((beat - 3) / 8), an = 0.05f + 2.02f * chop - 0.35f * smooth((beat - 11) / 4) * (1 - smooth((beat - 16) / 2)) * (t < 16 ? 0 : 1); aim(sin(an), cos(an), 0, 0); float mx = 1.30f * s, my = ly + 3.75f * s + bob - 0.6f * hit, mz = 1.95f * s, in = ease((t - 4) / 4); if (in > 0.05f) { body(6, LEATHER); ring(-1.9f * s, 0.10f * s, 0.10f * s); ring(2.2f * s * in, 0.10f * s, 0.10f * s); done(m, mx, my, mz, 70, 0xFFA07850); body(8, HAMMERED); float q = 2.1f * s * in; ring(q, 0.34f * s, 0.34f * s); tl = RIVETS; ring(q + 0.2f * s, 0.62f * s, 0.62f * s); tl = HAMMERED; ring(q + 0.95f * s, 0.62f * s, 0.62f * s); ring(q + 1.15f * s, 0.34f * s, 0.34f * s); ring(q + 1.55f * s, 0, 0); done(m, mx, my, mz, 71, IRON); } }
        ringDust(m, 0, 0, r * 0.6f, t - end - 6, 8, 14, DUST, 9); DENSE = 0.7f;
    }
    // ------------------------------------------------------------------ Colossus Anvil
    /** An anvil on the frame (D up), foot at x y z; s = half its length. */
    static void anvil(MagicMesh m, float x, float y, float z, float s, int id, int tint) {
        float ax = dx, ay = dy, az = dz, bx = sx, by = sy, bz = sz; DENSE = s * 0.5f; body(4, HAMMERED); ring(0, 0.78f * s, 0.52f * s); ring(0.18f * s, 0.78f * s, 0.52f * s); tl = CAST; ring(0.32f * s, 0.46f * s, 0.32f * s); ring(0.56f * s, 0.42f * s, 0.28f * s); tl = RIVETS; ring(0.74f * s, 0.80f * s, 0.40f * s); tl = PLATE; ring(1.10f * s, 0.86f * s, 0.42f * s); ring(1.16f * s, 0.82f * s, 0.38f * s); done(m, x, y, z, id, tint);
        float h = 0.94f * s, X0 = x + ax * h + bx * 0.84f * s, Y0 = y + ay * h + by * 0.84f * s, Z0 = z + az * h + bz * 0.84f * s; aim(bx, by, bz, 0); body(6, PLATE); ring(0, 0.18f * s, 0.18f * s); ring(0.32f * s, 0.15f * s, 0.15f * s); ring(0.72f * s, 0.02f * s, 0.02f * s); done(m, X0, Y0, Z0, id + 1, tint);
        X0 = x + ax * h - bx * 0.86f * s; Y0 = y + ay * h - by * 0.86f * s; Z0 = z + az * h - bz * 0.86f * s; aim(-bx, -by, -bz, 0); body(4, PLATE); ring(0, 0.16f * s, 0.34f * s); ring(0.36f * s, 0.11f * s, 0.30f * s); done(m, X0, Y0, Z0, id + 2, tint); DENSE = 0.7f;
    }
    /** It falls: here +x is down. */
    private static void drop(MagicMesh m, float t, float len) {
        float f = clamp(t / 20), S = 2.9f, x = len * f * f; if (t >= 20) return; ink = 0.045f; heat = 0.75f * (1 - smooth(t / 14)); dx = -1; dy = 0; dz = 0; sx = 0; sy = 0; sz = 1; nx = 0; ny = 1; nz = 0; anvil(m, x, 0, 0, S * pop(t / 3), 5, IRON);
        for (int i = 0; i < m.some(10, 5); i++) { float a = TAU * i / 10, d = S * (0.75f + 0.25f * rnd(i, 3)); m.streak(STREAK, false, x - S * 0.9f, sin(a) * d * 0.55f, cos(a) * d, -5.5f * f, 0, 0, 0.12f, 0, alpha(0xC0E8EEF6, f)); m.sprite(SMOKE, false, x - S * 1.3f - 1.1f * i * f, sin(a) * d * 0.4f, cos(a) * d * 0.6f, 0.7f + 0.08f * i, a + t * 0.03f, alpha(SMOG, 0.55f * f)); }
    }
    /** Under it the ground feels it coming: its shadow, pebbles that jump, dust driven outward. */
    private static void shadow(MagicMesh m, float t, float dur, float r) {
        float f = clamp(t / 20); if (t > 20) return; m.sign(SOFT, false, 0, G + 0.03f, 0, 0, 1, 0, r * (0.35f + 0.55f * f), 0, alpha(0xFF101014, 0.55f * f)); ink = 0.012f; crest = 0; gloss = 0;
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float a = 2.4f * i, R = r * (float) Math.sqrt((i + 0.5f) / n), h = 0.5f * f * Math.abs(sin(t * (0.9f + 0.4f * rnd(i, 3)) + i)); aim(cos(t * 0.4f + i), 0.4f, sin(i), t * 0.2f); lump(m, cos(a) * R, G + 0.08f + h, sin(a) * R, 0.11f * (0.6f + 0.8f * rnd(i, 4)) * clamp(t / 3), SOIL, i, EARTH); } ringDust(m, 0, 0, r, t - 11, 14, 14, DUST, 5);
    }
    /** It lies in its crater, rings, then the weight breaks it. */
    private static void landed(MagicMesh m, float t, float dur, float p) {
        float r = 2.4f * p, S = 2.9f, end = dur - 24, e = t - end, q = 0.05f * sin(t * 2.4f) * (float) Math.exp(-t / 4); ink = 0.045f; ringDust(m, 0, 0, r * 0.8f, t, 18, 26, DUST, 4); flash(m, 0, G + 0.6f, 0, r * 0.6f, t, 3, 0xA0FFD8A0); sparks(m, 0, G + 0.3f, 0, t, 14, 26, 0.6f, 0.5f, 6, HOT); float a0 = 0.8f * (1 - smooth((t - dur + 8) / 8)); scar(m, 0, 0, r * 1.05f, a0, 2, 0xFF1C1612); gloss = 0; crest = 0; slabs(m, 0, 0, r * 0.72f, t, dur, 13, 0.9f, SOIL, 6, EARTH); pieces(m, 0, G + 0.2f, 0, t, 30, 16, r * 0.42f, 0.7f, 0.36f, 0, SOIL, 8, EARTH); gloss = 0.75f; crest = EDGE;
        if (e < 0) { aim(q, 1, 0.10f + q, 0.35f); anvil(m, 0, G - 0.35f, 0, S, 5, IRON); } else { sparks(m, 0, G + 1.6f, 0, e, 9, 14, 0.3f, 0.2f, 9, HOT); ringDust(m, 0, 0, r * 0.5f, e, 14, 14, DUST, 12); ink = 0.03f; pieces(m, 0, G + 1.7f, 0, e, 24, 22, r * 0.36f, 0.22f, 0.55f, 3, HAMMERED, 13, IRON); }
    }
    // ------------------------------------------------------------------ Iron Filings
    /** A gust of filings that lies along the lines of a magnet: every needle points where the field points. */
    private static void filings(MagicMesh m, float t, float dur, float len) {
        float at = 1.0f; for (int i = 0, n = m.some(330, 110); i < n; i++) {
            float lane = i % 11, side = (lane - 5) / 5, born = 0.03f * (i / 11) * 330f / n, e = t - born; if (e < 0) continue; float v = 0.75f + 0.35f * rnd(i, 2), s = v * e, f = s / len; if (f > 1.15f) continue; float w = side * (0.10f + 0.62f * len * 0.5f * f * (1.25f - 0.75f * f)), up = (rnd(i, 3) - 0.5f) * (0.2f + 0.30f * len * f) + 0.25f * sin(f * 5 + lane), k = 1 - smooth((f - 0.75f) / 0.4f), x = at + s, y = -0.35f * (1 - smooth(f * 2)) + up, z = 0.2f * (1 - smooth(f * 2)) + w + 0.10f * (rnd(i, 4) - 0.5f); if (y < G + 0.03f) y = G + 0.03f;
            float g = side * 0.62f * (1.25f - 1.5f * f), l = (0.10f + 0.10f * rnd(i, 5)) * k, h = 1 / len(1, 0.35f * cos(f * 5 + lane), g), near = Math.min(1, far(m, x, y, z) / 2.5f); l *= near; line(m, x - l * h, y - l * h * 0.35f * cos(f * 5 + lane), z - l * h * g, x + l * h, y + l * h * 0.35f * cos(f * 5 + lane), z + l * h * g, 0.018f * near * k, 0.006f, PLAIN, PLAIN, PLAIN, PLAIN, i % 4 == 0 ? 0xFFE4EAF2 : i % 4 == 1 ? 0xFF8A929E : 0xFF3A404A);
        }
        for (int i = 0; i < m.some(14, 6); i++) { float e = t - 0.6f * i * 0.7f, q = e / 9; if (q <= 0 || q >= 1) continue; float x = at + 0.6f + len * 0.85f * ease(q); m.sprite(SMOKE, false, x, -0.2f + 0.4f * (rnd(i, 7) - 0.5f), (rnd(i, 8) - 0.5f) * 1.1f * q * len * 0.5f, 0.25f + 0.65f * q, i, alpha(0xFF6A707A, 0.42f * sin(PI * q))); }
        crest = 0; ink = 0.01f; for (int i = 0, n = m.some(14, 6); i < n; i++) { float e = t - 0.3f * i, f = 0.95f * e / len; if (e < 0 || f > 1.1f) continue; float a = 2.4f * i, x = at + f * len, y = -0.2f + sin(a) * 0.22f * f * len, z = cos(a) * 0.30f * f * len; aim(1, 0.2f * sin(a), 0.4f * cos(a), e); float s = 0.09f * (1 - smooth((f - 0.8f) * 3)) * debris(m, x, y, z); if (s > 0.01f) lump(m, x, Math.max(y, G + 0.1f), z, s, CAST, i, DARK); }
    }
    // ------------------------------------------------------------------ Magnetic Pull
    /** A lodestone breaks out of the ground, filings stand up on it along its field, and scrap from all round is torn towards it. */
    private static void pull(MagicMesh m, float t, float dur, float r) {
        float u = pop(t / 3) * (1 - smooth((t - dur + 5) / 5)), y = G + 1.15f, S = 0.62f; ringDust(m, 0, 0, 0.9f, t, 10, 10, DUST, 4); pieces(m, 0, G + 0.1f, 0, t, 16, 10, 0.9f, 0.5f, 0.15f, 0, SOIL, 3, EARTH); if (u > 0.05f) { gloss = 0.5f; aim(0.10f, 1, 0.06f, t * 0.10f); jag = 0.16f; body(6, CAST); ring(-1.5f * S * u, 0.15f * S, 0.15f * S); ring(-0.55f * S * u, 0.85f * S * u, 0.80f * S * u); ring(0.35f * S * u, 1.0f * S * u, 0.95f * S * u); ring(1.05f * S * u, 0.55f * S * u, 0.55f * S * u); ring(1.4f * S * u, 0.12f * S, 0.12f * S); done(m, 0, y, 0, 3, 0xFF59606E); jag = 0; gloss = 0.75f; }
        for (int i = 0, n = m.some(150, 50); i < n; i++) { float a = 2.4f * i, c = 1 - 2 * (i + 0.5f) / n, s = (float) Math.sqrt(1 - c * c), l = (0.20f + 0.32f * Math.abs(c) + 0.06f * sin(t * 1.3f + i)) * u, R = S * 0.92f * u, bend = 0.45f * s * Math.signum(c); float ox = cos(a) * s, oz = sin(a) * s; line(m, ox * R, y + c * R * 1.2f, oz * R, ox * (R + l * (1 + bend)), y + c * (R * 1.2f + l * 1.3f) - bend * l * 0.6f, oz * (R + l * (1 + bend)), 0.016f, 0.004f, PLAIN, PLAIN, PLAIN, PLAIN, i % 3 == 0 ? 0xFFDDE4EE : 0xFF343A44); }
        for (int k = 0; k < m.some(9, 5); k++) { float a = TAU * k / 9 + 0.12f, c = cos(a), s = sin(a); for (int j = 0; j < 9; j++) { float q = frac((t * 0.055f + j / 9f)), g = PI * (1 - q), R = r * 0.95f * 0.5f * (1 + cos(PI - g)), h = (0.25f + 0.36f * r) * sin(g) * (k % 2 == 0 ? 1 : 0.55f) + 1.0f * smooth((q - 0.55f) / 0.45f), q2 = q + 0.045f, g2 = PI * (1 - q2), R2 = r * 0.95f * 0.5f * (1 + cos(PI - g2)), h2 = (0.25f + 0.36f * r) * sin(g2) * (k % 2 == 0 ? 1 : 0.55f) + 1.0f * smooth((q2 - 0.55f) / 0.45f); if (R < 0.6f || q2 > 1) continue; line(m, c * R, G + h, s * R, c * R2, G + h2, s * R2, 0.022f * u, 0.010f * u, PLAIN, PLAIN, PLAIN, PLAIN, j % 2 == 0 ? 0xFFC8D0DC : 0xFF4A505C); } }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float a = 2.4f * i, b = rnd(i, 5) * 9, q = clamp((t - b) / 7), R = r * (1 - q * q) + 0.62f * q * q, h = 0.12f + 1.1f * q * q * (0.5f + rnd(i, 6)) + 0.6f * sin(PI * q) * rnd(i, 7), s = 0.17f * (0.7f + 0.6f * rnd(i, 8)) * clamp((t - b + 3) / 2) * u; if (s < 0.02f) continue; float X0 = cos(a + 0.5f * q) * R, Z0 = sin(a + 0.5f * q) * R; aim(-cos(a), 0.3f, -sin(a), q < 1 ? t * 0.5f : i); if (i % 3 == 0) spike(m, X0, G + h, Z0, s * 3, s * 0.45f, PLATE, i, IRON); else box(m, X0, G + h, Z0, s * 1.3f, s, s * 0.25f, i % 3 == 1 ? RIVETS : FLAKES, i, i % 3 == 1 ? IRON : WHITE); if (q > 0.98f && t - b < 9.5f) sparks(m, X0, G + h, Z0, t - b - 7, 3, 4, 0.10f, 0.08f, i, HOT); }
        scar(m, 0, 0, 1.3f, 0.7f * u, 4, 0xFF241C16);
    }
    // ------------------------------------------------------------------ Iron Curtain
    /** Mail falls from an iron hoop in heavy folds. The mage behind it sees only its lower half. */
    private static void curtain(MagicMesh m, float t, float dur, float r) {
        boolean me = own(m, 0, 0); float R = Math.min(2.2f, r), top = me ? 0.95f : 2.75f, down = ease((t - 1.2f) / 3), end = dur - 11, e = t - end; float up = ease(t / 1.4f); ringDust(m, 0, 0, R, t - 3.6f, 10, 14, DUST, 4); if (e > 0) { pieces(m, 0, G + top * 0.7f, 0, e, 11, 26, R * 0.8f, 0.1f, 0.18f, 2, MAIL, 5, IRON); if (e > 2) return; }
        int n = 18, rows = m.detail() > 0.5f ? 5 : 2; gloss = 0.25f; DENSE = 0.55f;
        for (int i = 0; i < n; i++) {
            float a = TAU * i / n, b = TAU * (i + 1) / n, ra = R * (i % 2 == 0 ? 1.06f : 0.84f), rb = R * (i % 2 == 1 ? 1.06f : 0.84f); for (int j = 0; j < rows; j++) { float f = j / (float) rows, g = (j + 1f) / rows; if (f > down) break; g = Math.min(g, down); wave(0, a, ra, top, f, t, i); wave(1, b, rb, top, f, t, i + 1); wave(2, b, rb, top, g, t, i + 1); wave(3, a, ra, top, g, t, i); skin(m, MAIL, i * 7 + j, j == rows - 1 ? DARK : IRON); }
            wave(0, a, ra, top, down, t, i); wave(1, b, rb, top, down, t, i + 1); line(m, X[0], Y[0], Z[0], X[1], Y[1], Z[1], 0.03f, 0.03f, PLAIN, PLAIN, PLAIN, PLAIN, line);
        }
        gloss = 0.75f; DENSE = 0.7f; heat = 0.5f * (1 - smooth(t / 6)); for (int i = 0; i < 9; i++) { float a = TAU * (i + 0.5f) / 9; aim(-sin(a), 0, cos(a), 0); box(m, cos(a) * R * 1.01f, G + top + 0.05f, sin(a) * R * 1.01f, R * 0.36f * up, 0.09f, 0.10f, RIVETS, i, IRON); if (!me) { aim(cos(a), 0.5f, sin(a), 0); body(4, PLATE); ring(0, 0.09f, 0.09f); ring(0.30f * up, 0, 0); done(m, cos(a) * R * 1.05f, G + top + 0.08f, sin(a) * R * 1.05f, i + 20, IRON); } }
    }
    /** A corner of the mail: it hangs from the hoop, swings a little and lies up on the ground. */
    private static void wave(int k, float a, float R, float top, float f, float t, int i) { float w = 0.07f * f * sin(t * 0.13f + (i % 18) * 1.4f + f * 2) + 0.05f * f; at(k, cos(a) * (R + w), G + 0.02f + top * (1 - f), sin(a) * (R + w)); }
    // ------------------------------------------------------------------ Ultimate: Meteor Anvil
    /** The hammer of the forge; the frame points along the handle to the head, which strikes sideways (S). */
    private static void hammer(MagicMesh m, float x, float y, float z, float s, int id) {
        float bx = sx, by = sy, bz = sz, X0 = x + dx * s * 2.6f, Y0 = y + dy * s * 2.6f, Z0 = z + dz * s * 2.6f; float h = heat; heat = 0; body(6, LEATHER); ring(0, 0.13f * s, 0.13f * s); ring(2.6f * s, 0.11f * s, 0.11f * s); done(m, x, y, z, id, 0xFFA07850); aim(bx, by, bz, 0); DENSE = s * 0.4f; body(4, HAMMERED); ring(-0.95f * s, 0.36f * s, 0.36f * s); ring(-0.80f * s, 0.46f * s, 0.46f * s); tl = RIVETS; ring(-0.45f * s, 0.46f * s, 0.46f * s); tl = CAST; ring(-0.40f * s, 0.38f * s, 0.38f * s); tl = RIVETS; ring(0.40f * s, 0.38f * s, 0.38f * s); ring(0.45f * s, 0.46f * s, 0.46f * s); tl = HAMMERED; ring(0.80f * s, 0.46f * s, 0.46f * s); ring(0.95f * s, 0.36f * s, 0.36f * s); done(m, X0, Y0, Z0, id + 1, IRON); DENSE = 0.7f; heat = h;
    }
    /** Ore rises from the field and melts together before the mage; two hammers forge it to an anvil; it is flung up, falls at 170 like a meteor, and the hammers strike it at 180 and 190. */
    private static void ultimate(MagicMesh m, float t, float dur, float r) {
        float S = r * 0.33f, H = 4.4f, O = r * 0.86f, hit = 170, e = t - hit, up = smooth((t - 142) / 13), drop = clamp((t - 160) / 10), made = smooth((t - 60) / 70), melt = ease((t - 6) / 50), low = G - 0.10f * S, y = e < 0 ? drop > 0 ? mix(24, low, drop * drop) : G + H + 20 * up * up : low; ink = 0.04f; float out = t - 212;
        if (t < 70) for (int i = 0, n = m.some(44, 16); i < n; i++) { float b = 1.2f * i, q = (t - b) / 16; if (q < 0 || q > 1) continue; float a = 2.4f * i, R = r * (0.45f + 0.55f * rnd(i, 3)), g = q * q, X0 = mix(cos(a) * R, O, g), Z0 = mix(sin(a) * R, 0, g), Y0 = G + (H + S * 0.6f) * g + 0.8f * sin(PI * q), s = 0.38f * (0.6f + 0.7f * rnd(i, 4)) * clamp(q * 8) * debris(m, X0, Y0, Z0); heat = 0.9f * smooth((q - 0.3f) / 0.6f); if (s < 0.03f) continue; aim(cos(t * 0.2f + i), 0.5f, sin(i), t * 0.15f); lump(m, X0, Y0, Z0, s, CAST, i, DARK); if (i % 3 == 0 && q < 0.2f) ringDust(m, cos(a) * R, sin(a) * R, 0.6f, t - b, 7, 5, DUST, i); }
        if (e < 0) {
            float ring = 0; for (int i = 0; i < 5; i++) { float b = t - 74 - 14 * i; if (b >= 0 && b < 10) ring = (float) Math.exp(-b / 3); } heat = Math.min(1, 0.85f + 0.25f * ring) * (1 - 0.2f * smooth((t - 145) / 20)); glow = blend(0xFFFF7A1E, 0xFFFFC060, ring);
            if (made < 0.5f) { float R = S * 0.80f * melt * (1 - 0.35f * made); aim(0.1f, 1, 0, t * 0.03f); jag = 0.14f; body(8, CAST); ring(-R * 0.95f, R * 0.4f, R * 0.4f); ring(-R * 0.45f, R * 0.95f, R * 0.95f); ring(R * 0.35f, R, R); ring(R * 0.92f, R * 0.45f, R * 0.45f); if (R > 0.1f) done(m, O, y + S * 0.6f, 0, 5, 0xFFE0C0A0); jag = 0; } else { up(1.5708f); anvil(m, O, y, 0, S * (0.75f + 0.25f * smooth((made - 0.5f) * 2)), 6, 0xFFE8D0B8); }
            m.sprite(SOFT, true, O, y + S * 0.6f, 0, S * (1.7f + 0.4f * ring) * melt, 0, alpha(0xFFFF6A18, 0.40f)); for (int i = 0; i < 5; i++) { float b = t - 74 - 14 * i; sparks(m, O, G + H + S * 1.2f, 0, b, 16, 30, 0.55f, 0.35f, 30 + i, HOT); flash(m, O, G + H + S * 1.2f, 0, S * 0.8f, b, 3, 0xC0FFE0A8); }
            if (drop > 0) for (int i = 0, n = m.some(18, 8); i < n; i++) { float a = TAU * i / n, d = S * (0.5f + 0.4f * rnd(i, 5)), v = 2 + 6 * drop; m.streak(FLAME, true, O + cos(a) * d * 0.7f, y + S * 0.5f, sin(a) * d, 0, v * (0.6f + 0.5f * rnd(i, 6)), 0, 0.75f, 0x00FF3A08, 0xE0FF9A38); }
            m.sign(SOFT, true, O, G + 0.03f, 0, 0, 1, 0, r * (0.35f + 0.25f * melt), 0, alpha(0xFFFF6A20, (0.22f * melt + 0.30f * drop) * (1 - 0.7f * up + 0.7f * drop))); if (drop > 0) ringDust(m, O, 0, r * 0.4f, 8 * drop, 9, 16, DUST, 12);
        } else {
            float sink = -0.10f * (t > 180 ? 1 : 0) - 0.10f * (t > 190 ? 1 : 0); heat = 0.85f * (1 - smooth(e / 45)); for (int i = 0; i < 3; i++) { float b = e - 10 * i; flash(m, O, G + 1 + (i > 0 ? S : 0), 0, r * 0.4f, b, 3.5f, 0xB0FFD090); sparks(m, O, G + 0.5f + (i > 0 ? S : 0), 0, b, 17, 34, 0.95f, 0.6f, 50 + i, HOT); ringDust(m, O * 0.5f, 0, r * (0.75f + 0.15f * i), b, 18, 22, DUST, 60 + i); }
            if (out < 0) { aim(0.05f, 1, 0.04f, 1.5708f); up(1.5708f); anvil(m, O, y + sink * S, 0, S, 6, blend(0xFFE8D0B8, IRON, smooth(e / 40))); } else { pieces(m, O, G + S * 0.8f, 0, out, dur - 212, 28, r * 0.30f, 0.3f, S * 0.24f, 3, HAMMERED, 13, IRON); ringDust(m, O, 0, r * 0.35f, out, 16, 16, DUST, 15); }
            heat = 0; gloss = 0; crest = 0; slabs(m, O, 0, r * 0.42f, e, dur - hit, 13, 1.0f, SOIL, 6, EARTH); slabs(m, 0, 0, r * 0.95f, e - 10, dur - hit - 10, 16, 0.8f, SOIL, 9, EARTH); pieces(m, O, G + 0.2f, 0, e, 40, 18, r * 0.36f, 0.85f, 0.42f, 0, SOIL, 8, EARTH); scar(m, O, 0, r * 0.6f, 0.85f * (1 - smooth((t - dur + 10) / 10)), 2, 0xFF1C1612); gloss = 0.75f; crest = EDGE;
        }
        if (t > 58 && t < 208) for (int k = -1; k <= 1; k += 2) {
            float in = smooth((t - 58) / 10) * (1 - smooth((t - 198) / 8)), swing = 1; int nth = k < 0 ? 0 : 1; if (t < 160) { for (int i = nth; i < 5; i += 2) { float b = t - 74 - 14 * i; swing = Math.min(swing, b < 0 ? smooth(-b / 3.2f) : smooth(b / 11)); } } else { float b = t - (k < 0 ? 180 : 190); swing = Math.min(1, b < 0 ? smooth(-b / 3.0f) : smooth(b / 9)); }
            float s = S * 0.62f * in; if (s < 0.1f) continue; float top = (t < 160 ? G + H : mix(G + H, low, smooth((t - 160) / 9))) + S * 1.18f + 0.46f * s, ang = 1.25f * swing, ca = cos(ang), sa = sin(ang); dx = 0; dy = sa; dz = -k * ca; sx = 0; sy = -ca; sz = -k * sa; nx = dy * sz - dz * sy; ny = dz * sx - dx * sz; nz = dx * sy - dy * sx; heat = 0; hammer(m, O, top + 0.5f * s, k * s * 2.6f + k * 0.2f * S, s, 80 + nth * 4);
        }
        glow = 0xFFFF8A2A;
    }
}
