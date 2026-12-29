package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Bronze Magic: showy, cast and engraved. Dark gold metal with bands, scrolls and studs; it rings, it struts, and it ends as broken casting. */
final class BronzeSpells extends MagicArt {
    private static final String[] PAGES = {"bronze_strike", "verdigris_spit", "bronze_shrapnel", "sekke_poison_lizard", "sekke_magnum_cannonball", "bronze_bulwark", "bronze_statue", "sekke_shooting_star", "statue_garrison", "molten_bronze", "super_sekke_magnum_cannonball", "bronze_colossus", "bronze_armour", "bronze_gong", "ultimate_bronze", "bronze_guardian"};
    private static final int STRIKE = 0, SPIT = 1, SHRAPNEL = 2, LIZARD = 3, CANNON = 4, BULWARK = 5, STATUE = 6, STAR = 7, GARRISON = 8, MOLTEN = 9, SUPER = 10, COLOSSUS = 11, ARMOUR = 12, GONG = 13, ULTIMATE = 14, GUARDIAN = 15;
    @Override String[] pages() { return PAGES; }
    @Override boolean turns(int spell) { return spell == STAR; }
    @Override float blow(int spell, float dur) { return switch (spell) { case SUPER -> dur == 30 ? 1 : -1; case COLOSSUS -> dur == 50 ? 1 : -1; case ULTIMATE -> dur > 200 ? 190 : -1; default -> -1; }; }
    static float dark(float t, float hit, float most) { float e = t - hit; return e < 0 || e > 8 ? 0 : most * smooth(e / 1.2f) * (1 - smooth((e - 2.5f) / 5.5f)); }
    static final int BRONZE = 0xFFD8A058, DEEP = 0xFF96683A, GOLD = 0xFFF0C070, EARTH = 0xFFB09070, DUST = 0xB0A89478, TARNISH = 0xB0709A7C, VENOM = 0xC07AB84A, HOT = 0xFFFFB040, EDGE = 0xFFFFF0C0;
    /** Tiles of the picture. */
    static final int PLATE = 0, BAND = 1, SCROLL = 2, STUD = 3, TARN = 4, SCALE = 5, MOLT = 6, SOIL = 7;
    // ------------------------------------------------------------------ small things
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int WHITE = 0xFFFFFFFF;
    static final int KIT = picture("magic_kit_bronze");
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
    private static void cool(float ground) { G = ground; gloss = 0.55f; heat = 0; jag = 0; ink = 0.02f; line = 0xFF261408; crest = EDGE; DENSE = 0.7f; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        cool(-1.5f);
        switch (spell) {
            case STRIKE -> strike(m, t, len);
            case SPIT -> spit(m, t, dur, len);
            case SHRAPNEL -> splinter(m, t, len);
            case LIZARD -> lizard(m, t, dur, len);
            case BULWARK -> { G = 0; bulwark(m, t, dur, len); }
            case GARRISON -> dart(m, t, dur, len);
            case SUPER -> { G = -0.97f; rolling(m, t, dur, len); }
            default -> { return false; }
        }
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        cool(0.03f);
        switch (spell) {
            case CANNON -> cannon(m, t, dur, r);
            case STAR -> bike(m, t, dur);
            case STATUE -> statue(m, t, dur, r);
            case GUARDIAN -> founding(m, t, dur, r);
            case GARRISON -> court(m, t, dur, r);
            case MOLTEN -> molten(m, t, dur, r);
            case SUPER -> slam(m, t, dur, r);
            case COLOSSUS -> stomp(m, t, dur, r);
            case ULTIMATE -> ultimate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        cool(-0.97f);
        switch (spell) {
            case STRIKE -> split(m, t, dur);
            case LIZARD -> bite(m, t, dur, p);
            case CANNON -> { ringFlash(m, t, dur, 3.6f * p); sparks(m, 0, 0.4f, 0, t, 14, 26, 0.5f, 0.4f, 4, HOT); ringDust(m, 0, 0, 3.0f * p, t, dur, 16, DUST, 3); }
            case STAR -> { if (dur > 30) { ringDust(m, 0, 0, 1.4f, t, 14, 14, DUST, 3); sparks(m, 0, 0, 0, t, 14, 24, 0.3f, 0.35f, 5, HOT); flash(m, 0, 0, 0, 1.0f, t, 4, 0xB0FFD890); } else clang(m, t, dur, 1); }
            case GARRISON -> { if (dur > 60) sentinel(m, t, dur, p); else return false; }
            case MOLTEN -> splash(m, t, dur, 1.6f * p);
            case SUPER -> { if (dur < 28) { ringFlash(m, t, dur, 2.6f); ringDust(m, 0, 0, 2.2f, t, dur, 14, DUST, 3); } else wreck(m, t, dur, p); }
            case COLOSSUS -> { if (dur > 45) giant(m, t, dur, p); else { slabs(m, 0, 0, 2.4f, t, dur, 13, 0.6f, SOIL, 6, EARTH); ringDust(m, 0, 0, 3.4f, t, dur, 20, DUST, 4); scar(m, 0, 0, 3, 0.85f * (1 - smooth((t - dur + 7) / 7)), 2, 0xFF241810); } }
            case STATUE -> gilding(m, t, dur);
            case ARMOUR -> armour(m, t, dur);
            case GONG -> gong(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }
    // ------------------------------------------------------------------ parts
    /** A cast ball with its equator band, along the frame. */
    static void orb(MagicMesh m, float x, float y, float z, float R, int sides, int id, int tint) {
        body(sides, PLATE); ring(-R, R * 0.30f, R * 0.30f); ring(-R * 0.68f, R * 0.76f, R * 0.76f); ring(-R * 0.20f, R * 0.98f, R * 0.98f); tl = SCROLL; ring(-R * 0.14f, R * 1.07f, R * 1.07f); ring(R * 0.14f, R * 1.07f, R * 1.07f); tl = PLATE; ring(R * 0.20f, R * 0.98f, R * 0.98f); ring(R * 0.68f, R * 0.76f, R * 0.76f); ring(R, R * 0.30f, R * 0.30f); done(m, x, y, z, id, tint);
    }
    /** A peak: four-sided spike out of a sphere at the direction u. */
    static void peak(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float R, float h, float w, int id, int tint) {
        if (h < 0.02f) return; aim(ux, uy, uz, id); body(4, STUD); ring(0, w, w); tl = PLATE; ring(h, 0, 0); done(m, x + dx * R, y + dy * R, z + dz * R, id, tint);
    }
    /** Great circle of straight bars: an open sphere lets the eye through. axis 0 level, 1 and 2 upright. */
    static void belt(MagicMesh m, float x, float y, float z, float R, int axis, float turn, float w, float grow, int tile, int id, int tint) {
        int n = m.detail() > 0.6f ? 18 : 12; for (int i = 0; i < n; i++) { if (i >= n * grow) break; float a = TAU * (i + 0.5f) / n, c = cos(a), s = sin(a), ct = cos(turn), st = sin(turn), ux, uy, uz, tx, ty, tz;
            if (axis == 0) { ux = c; uy = 0; uz = s; tx = -s; ty = 0; tz = c; } else { float hx = axis == 1 ? ct : -st, hz = axis == 1 ? st : ct; ux = c * hx; uy = s; uz = c * hz; tx = -s * hx; ty = c; tz = -s * hz; }
            float px = x + ux * R, py = y + uy * R, pz = z + uz * R; if (far(m, px, py, pz) < 0.55f || own(m, 0, 0) && axis != 0 && ux > 0.55f && uy < 0.35f) continue; aim(tx, ty, tz, 0); float ax = dy * uz - dz * uy, ay = dz * ux - dx * uz, az = dx * uy - dy * ux; sx = ax; sy = ay; sz = az; nx = ux; ny = uy; nz = uz; box(m, px, py, pz, R * (float) Math.tan(PI / n) * 1.03f, w, w * 0.5f, i % 3 == 0 ? STUD : tile, id + i, tint); }
    }
    static void ringFlash(MagicMesh m, float t, float dur, float r) { float q = t / Math.min(dur, 14); if (q >= 1) return; float o = 0.4f + r * ease(q); for (int i = 0; i <= 32; i++) { float a = TAU * i / 32, x = cos(a) * o, z = sin(a) * o; m.point(x, G + 0.35f, z, Math.min(0.16f, 0.016f * far(m, x, G + 0.35f, z)), alpha(0xFFFFD080, 0.85f * (1 - q))); } m.ribbon(SOFT, true, 0, 0.5f); }
    static void clang(MagicMesh m, float t, float dur, float s) { flash(m, 0, 0, 0, 0.8f * s, t, 3, 0xC0FFE0A0); sparks(m, 0, 0, 0, t, 10, 18, 0.22f, 0.2f, 5, HOT); pieces(m, 0, 0, 0, t, dur, 7, 0.6f * s, 0.25f, 0.1f * s, 2, PLATE, 9, BRONZE); }
    // ------------------------------------------------------------------ Bronze Strike
    /** An engraved ball tumbles out of the hand in a low arc. */
    private static void strike(MagicMesh m, float t, float len) {
        float head = Math.min(len, 0.9f + 1.6f * t), at = 1 - smooth(head / 6), R = 0.34f * (own(m, 0, 0) ? 0.3f + 0.7f * smooth(t / 3) : 1) * pop((t + 0.5f) / 1.2f), y = -0.22f * at + 0.45f * sin(PI * head / Math.max(1, len)), z = 0.30f * at; if (head >= len) return; float x = head - R; aim(cos(t * 0.8f), sin(t * 0.8f), 0.3f, t * 0.4f); orb(m, x, y, z, R, 8, 3, BRONZE);
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + t * 0.8f; m.streak(STREAK, false, x - 0.3f, y + sin(a) * R, z + cos(a) * R, -1.8f, 0, 0, 0.05f, 0, 0xA0FFD890); } for (int i = 0; i < 6; i++) { float X = x - 0.7f - 0.55f * i; if (X < 0.8f) break; m.sprite(SPARK, true, X, y + 0.08f * sin(2.4f * i + t), z + 0.08f * cos(2.4f * i), 0.11f, t + i, alpha(HOT, 0.85f - 0.13f * i)); }
    }
    /** It strikes: the ball parts into two engraved halves that rock on the ground, the studs fly. */
    private static void split(MagicMesh m, float t, float dur) {
        float k = ease(t / 3), gone = 1 - smooth((t - dur + 7) / 7); clang(m, t, dur, 1.5f); ringDust(m, 0, 0, 1.3f, t, 11, 10, DUST, 4); ringFlash(m, t, dur, 1.6f);
        for (int s = -1; s <= 1; s += 2) { float x = -0.1f, z = s * (0.1f + 0.75f * k), y = Math.max(G + 0.34f, 0.1f - 0.02f * t * t); if (gone < 0.05f) continue; aim(0.1f * s, 0.25f * sin(t * 0.8f) * (float) Math.exp(-t / 8), s, t * 0.05f); body(8, PLATE); ring(0, 0.40f * gone, 0.40f * gone); tl = SCROLL; ring(0.08f, 0.42f * gone, 0.42f * gone); tl = PLATE; ring(0.26f, 0.30f * gone, 0.30f * gone); ring(0.36f, 0.08f, 0.08f); done(m, x, y, z, 6 + s, BRONZE); }
        scar(m, 0, 0, 1.0f, 0.7f * gone, 1, 0xFF241810);
    }
    // ------------------------------------------------------------------ Verdigris Spit
    /** A spray of tarnished metal: gobs and flakes fan out, hiss green where they fly, and drop. */
    private static void spit(MagicMesh m, float t, float dur, float len) {
        float e = t; int n = m.some(30, 14); gloss = 0.4f; float w = ink; ink = 0.012f;
        for (int i = 0; i < n; i++) {
            float b = e - 0.15f * i; if (b < 0) continue; float a = 2.4f * i, o = 0.5f * (float) Math.sqrt((i + 0.5f) / n), v = 0.8f + 0.25f * rnd(i, 3), d = Math.min(len * (0.75f + 0.3f * rnd(i, 4)), v * b), X0 = 0.8f + d * 0.93f, Y0 = -0.36f + sin(a) * o * 0.5f * d - 0.0032f * b * b * (1 + d * 0.3f), Z0 = 0.3f * (1 - smooth(d / 3)) + cos(a) * o * d * 0.7f, gone = 1 - smooth((b - 8) / 4); if (gone < 0.04f) continue; if (Y0 < G + 0.05f) Y0 = G + 0.05f;
            float r = (0.06f + 0.10f * rnd(i, 5)) * gone * Math.min(1, far(m, X0, Y0, Z0) / 2.2f) * smooth(d / 1.5f + 0.2f); if (r < 0.02f) continue; aim(1, sin(b * 0.6f + i) * 0.4f, cos(i), b * 0.5f); if (i % 3 == 0) box(m, X0, Y0, Z0, r * 1.6f, r, r * 0.2f, TARN, i, WHITE); else lump(m, X0, Y0, Z0, r, TARN, i, i % 3 == 1 ? BRONZE : WHITE);
            if (i % 3 == 0) m.sprite(SMOKE, false, X0 - 0.4f, Y0, Z0, 0.14f + 0.03f * b, i + b * 0.1f, alpha(TARNISH, 0.55f * gone));
            if (Y0 <= G + 0.06f && i % 2 == 0) scar(m, X0, Z0, 0.3f, 0.6f * gone, i, 0xFF3A6048);
        }
        ink = w; if (t < 3) flash(m, 0.9f, -0.34f, 0.3f, 0.3f, t, 3, 0xA0B0E8A0);
    }
    // ------------------------------------------------------------------ Bronze Shrapnel
    /** One of four: a three-bladed casting fragment, spinning like a thrown star. */
    private static void splinter(MagicMesh m, float t, float len) {
        float head = Math.min(len, 1.0f + 1.5f * t), at = 1 - smooth(head / 6), y = -0.25f * at, z = 0.30f * at, s = 0.30f * (own(m, 0, 0) ? 0.35f + 0.65f * smooth(t / 2) : 1); if (head >= len) return; float x = head - s; float w = t * 2.2f;
        for (int i = 0; i < 3; i++) { float a = w + TAU * i / 3; aim(0.25f, sin(a), cos(a), 0); body(4, i == 0 ? STUD : PLATE); ring(0, s * 0.3f, s * 0.12f); ring(s * 0.55f, s * 0.36f, s * 0.08f, s * 0.08f, 0); ring(s * 1.15f, 0, 0, s * 0.3f, 0); done(m, x, y, z, i + 3, BRONZE); }
        aim(1, 0, 0, w); orb(m, x, y, z, s * 0.34f, 6, 9, DEEP); beam(m, x - 2.2f, y, z, x, y, z, 0.01f, 0.14f, alpha(HOT, 0.5f));
        for (int i = 0; i < 3; i++) { float X = x - 0.6f - 0.6f * i; if (X < 0.8f) break; m.sprite(SPARK, true, X, y + 0.1f * sin(i * 2 + t), z + 0.1f * cos(i * 2), 0.09f, t + i, alpha(HOT, 0.8f - 0.2f * i)); }
    }
    // ------------------------------------------------------------------ Sekke Poison Lizard
    /** A dark bronze lizard crawls out of the grimoire, runs along the ground with its legs working and leaps at the end. */
    private static void lizard(MagicMesh m, float t, float dur, float len) {
        float head = Math.min(len, 0.75f * t + 0.5f), born = pop((t + 0.3f) / 2.5f), leap = clamp((head - len + 2.4f) / 2.4f), arrive = smooth((t - (len - 0.5f) / 0.75f) / 2); if (arrive >= 1) return; float s = 1.6f * (own(m, 0, 0) ? 0.45f + 0.55f * smooth(head / 4) : 1) * born * (1 - arrive);
        float drop = smooth(head / 3.5f), hy = mix(-0.45f, G + 0.20f * s, drop), gy = G + 0.2f * s + hy - (G + 0.20f * s) + leap * leap * (-G - 0.6f) * 0.9f + 0.2f * sin(PI * leap);
        int seg = m.detail() > 0.6f ? 9 : 6; float px = head, py = gy, pz = 0.35f * (1 - drop); crest = 0xFFB0E870;
        for (int i = 0; i < seg; i++) {
            float back = 0.34f * i * s, d = Math.max(0.4f, head - back), sw = sin(d * 2.4f - t * 0.3f) * 0.22f * (i / (float) seg + 0.25f) * s, x = d, z = 0.35f * (1 - smooth(d / 3.5f)) + sw, y = mix(-0.45f, G + 0.20f * s, smooth(d / 3.5f)) + (gy - hy) * Math.max(0, 1 - i / 5f), r = 0.20f * s * (i == 0 ? 1 : i < 4 ? 1.1f : 1.1f * (1 - (i - 3f) / (seg - 2f)) + 0.12f);
            if (i == 0) { aim(1, leap * 0.6f * (1 - arrive), cos(d * 2.4f - t * 0.3f) * 0.2f, 0); body(4, SCALE); ring(-0.20f * s, 0.20f * s, 0.14f * s); ring(0.10f * s, 0.24f * s, 0.16f * s); ring(0.45f * s, 0.10f * s, 0.07f * s); done(m, x, y + 0.03f * s, z, 30, DEEP); box(m, x + 0.33f * s, y - 0.08f * s - 0.05f * s * Math.abs(sin(t * 0.8f)), z, 0.17f * s, 0.10f * s, 0.03f * s, SCALE, 31, shade(DEEP, 0.75f)); for (int e = -1; e <= 1; e += 2) m.sprite(SOFT, true, x + 0.20f * s, y + 0.16f * s, z + e * 0.15f * s, 0.10f * s, 0, 0xE0A8FF50); }
            else { aim(px - x, py - y, pz - z, 0); body(4, SCALE); ring(-0.20f * s, r * 0.8f, r * 0.62f); ring(0.14f * s, r, r * 0.8f); done(m, x, y, z, 32 + i, i % 2 == 0 ? DEEP : shade(DEEP, 0.85f)); if (i < seg - 2) { body(4, STUD); ring(0, 0.035f * s, 0.07f * s); ring(0.04f, 0, 0); peak(m, x, y, z, -0.3f, 1, 0, r * 0.7f, 0.17f * s, 0.05f * s, 50 + i, BRONZE); } }
            if (i == 1 || i == 4) for (int e = -1; e <= 1; e += 2) { float step = sin(t * 1.9f + (i == 1 ? 0 : PI) + (e > 0 ? PI : 0)), lx = x + step * 0.17f * s, lz = z + e * (r + 0.20f * s), ly = G + 0.04f + Math.max(0, step) * 0.10f * s + (y - G - 0.2f * s); aim(step * 0.3f, -0.15f, e, 0); box(m, (x + lx) / 2, y - 0.02f * s, (z + lz) / 2, 0.15f * s, 0.06f * s, 0.06f * s, SCALE, 60 + i + e, DEEP); box(m, lx, (y + ly) / 2 - 0.04f * s, lz, 0.05f * s, Math.max(0.03f, (y - ly) / 2), 0.05f * s, SCALE, 70 + i + e, DEEP); box(m, lx + 0.07f * s, ly, lz, 0.11f * s, 0.03f * s, 0.09f * s, STUD, 80 + i + e, BRONZE); }
            px = x; py = y; pz = z;
        }
        for (int i = 0; i < 6; i++) { float d = head - 1.0f - 0.7f * i; if (d < 1) break; m.sprite(SMOKE, false, d, G + 0.15f + 0.06f * i, sin(d * 2.4f) * 0.2f, 0.16f + 0.05f * i, i + t * 0.05f, alpha(VENOM, 0.45f * (1 - i / 6f))); if (i % 2 == 0) scar(m, d, sin(d * 3) * 0.2f, 0.22f, 0.55f, i, 0xFF39501C); }
        if (t < 8) star2(m, 0.9f, -0.45f, 0.35f, t);
    }
    /** The pages of the grimoire throw sparks as something comes out. */
    static void star2(MagicMesh m, float x, float y, float z, float t) { sparks(m, x, y, z, t, 8, 12, 0.10f, 0.10f, 7, 0xFFB8F070); flash(m, x, y, z, 0.3f, t, 3, 0xA0C0FF80); }
    /** It bites: jaws close from two sides, venom bursts and pools. */
    private static void bite(MagicMesh m, float t, float dur, float p) {
        float shut = ease(t / 3), gone = 1 - smooth((t - 8) / 4), e = t - 8; flash(m, 0, 0.2f, 0, 1.1f, t - 2.5f, 4, 0xC0C8FF80); sparks(m, 0, 0.2f, 0, t - 2.5f, 10, 14, 0.2f, 0.2f, 4, 0xFFC8F870);
        for (int s = -1; s <= 1; s += 2) { float o = s * (1.1f - 0.6f * shut) * Math.max(0.7f, p); if (gone < 0.05f) continue; aim(0, -s * 0.2f, -s, 0); body(4, SCALE); ring(-0.1f, 0.55f * gone, 0.12f); ring(0.20f, 0.45f * gone, 0.10f); done(m, 0, 0.25f, o, 40 + s, DEEP); for (int k = -2; k <= 2; k++) peak(m, k * 0.20f, 0.25f, o, 0, -s * 0.1f, -s, 0.18f, 0.28f * gone, 0.07f * gone, 90 + k + s * 5, GOLD); }
        for (int i = 0; i < m.some(12, 6); i++) { float a = 2.4f * i, q = t / dur, d = 1.3f * ease(t / 8) * (0.5f + 0.5f * rnd(i, 3)); m.sprite(SMOKE, false, cos(a) * d, -0.5f + 0.9f * q + 0.3f * rnd(i, 4), sin(a) * d, 0.3f + 0.4f * q, a, alpha(VENOM, 0.7f * (1 - q))); }
        pieces(m, 0, 0.1f, 0, e, dur - 8, 9, 0.7f, 0.2f, 0.12f, 3, SCALE, 6, DEEP); ringDust(m, 0, 0, 1.0f, t, 12, 8, TARNISH, 5); scar(m, 0, 0, 1.4f * ease(t / 6), 0.8f * (1 - smooth((t - dur + 6) / 6)), 3, 0xFF39501C);
    }
    // ------------------------------------------------------------------ Sekke Magnum Cannonball
    /** An open patterned sphere of bronze bars closes round the mage, peaks stud it, and it turns slowly; at the end it flies apart. */
    private static void cannon(MagicMesh m, float t, float dur, float r) {
        float R = 0.66f * r, end = dur - 14, e = t - end, in = ease(t / 6), turn = t * 0.045f, cy = G + 1.0f; ringDust(m, 0, 0, r, t, 14, 18, DUST, 4);
        if (e < 0) {
            belt(m, 0, own(m, 0, 0) ? G + 0.6f : cy, 0, R, 0, 0, 0.19f, t / 5, BAND, 0, BRONZE); belt(m, 0, cy, 0, R, 1, turn, 0.14f, t / 6, SCROLL, 20, BRONZE); belt(m, 0, cy, 0, R, 2, turn, 0.14f, t / 7, SCROLL, 40, DEEP); belt(m, 0, cy, 0, R, 1, turn + 0.79f, 0.08f, t / 8, BAND, 100, GOLD);
            for (int i = 0; i < 14; i++) { float u = 1 - 2 * (i + 0.5f) / 14, h = (float) Math.sqrt(1 - u * u), a = 2.4f * i + turn * 1.4f, grow = pop((t - 4 - 0.4f * i) / 3); float ux = cos(a) * h, uz = sin(a) * h; if (cy + u * R < G + 0.1f) continue; if (far(m, ux * R, cy + u * R, uz * R) < 1.2f) continue; peak(m, 0, cy, 0, ux, u, uz, R, 1.05f * r / 3.5f * grow * (1 + 0.06f * sin(t * 0.7f + i)), 0.27f, 80 + i, i % 2 == 0 ? BRONZE : GOLD); }
            if (t % 10 < 1.2f) sparks(m, R * cos(t), cy + 0.6f, R * sin(t), t % 10, 6, 6, 0.2f, 0.2f, (int) t, HOT);
        } else { pieces(m, 0, cy, 0, e, 14, 26, R * 0.45f, 0.25f, 0.28f, 2, BAND, 7, BRONZE); pieces(m, 0, cy + 0.6f, 0, e, 14, 10, R * 0.3f, 0.3f, 0.24f, 1, STUD, 21, GOLD); }
        for (int i = 0; i < m.some(12, 6); i++) { float a = TAU * i / 12 + t * 0.12f; if (t < 6 || e > 0) break; m.sprite(SPARK, true, cos(a) * r * 0.95f, G + 0.25f + 0.15f * sin(t * 0.4f + i), sin(a) * r * 0.95f, 0.10f, t * 0.3f + i, alpha(HOT, 0.7f)); }
        scar(m, 0, 0, r * 0.8f, 0.45f * (e > 0 ? 1 - smooth(e / 10) : 1), 3, 0xFF2A1C10);
    }
    // ------------------------------------------------------------------ Bronze Bulwark
    /** Engraved panels between posts, rising in turn, with a crest of points; at the end it sinks. */
    private static void bulwark(MagicMesh m, float t, float dur, float len) {
        float u = 1 - smooth((t - dur + 10) / 9), H = 3.05f; if (u <= 0.02f) return; DENSE = 1.2f; int n = 4; float w = len / n;
        for (int i = 0; i < n; i++) { float k = pop((t - 0.6f * i) / 2.6f) * u; if (k <= 0.01f) continue; float x = (i + 0.5f) * w, h = H * Math.min(1, k); aim(1, 0, 0, 0); up(0); body(4, PLATE); ring(0, w * 0.50f, 0.42f); ring(h * 0.10f, w * 0.50f, 0.42f); tl = BAND; ring(h * 0.12f, w * 0.46f, 0.34f); ring(h * 0.28f, w * 0.46f, 0.34f); tl = SCROLL; ring(h * 0.30f, w * 0.44f, 0.30f); ring(h * 0.70f, w * 0.44f, 0.30f); tl = BAND; ring(h * 0.72f, w * 0.46f, 0.34f); ring(h * 0.88f, w * 0.46f, 0.34f); tl = STUD; ring(h * 0.90f, w * 0.52f, 0.44f); ring(h, w * 0.52f, 0.44f); done(m, x, G, 0, i * 3, i % 2 == 0 ? BRONZE : shade(BRONZE, 0.9f));
            up(0); body(8, SCROLL); ring(-0.04f, 0.30f, 0.30f); ring(0.04f, 0.30f, 0.30f); if (k > 0.95f) { dx = 0; dy = 0; dz = 1; sx = 1; sy = 0; sz = 0; nx = 0; ny = 1; nz = 0; for (int s = -1; s <= 1; s += 2) done(m, x, G + h * 0.5f, s * 0.34f, 30 + i + s, GOLD); }
            for (int j = -1; j <= 1; j += 2) peak(m, x + j * w * 0.22f, G + h, 0, 0, 1, 0, 0, 0.42f * pop((t - 3 - i) / 2) * u, 0.15f, 50 + i * 2 + j, GOLD); }
        for (int i = 0; i <= n; i++) { float k = pop((t - 0.6f * i) / 2.4f) * u; if (k <= 0.01f) continue; up(0); body(4, BAND); ring(0, 0.20f, 0.56f); ring(H * 1.1f * k, 0.18f, 0.50f); done(m, i * w, G, 0, 60 + i, DEEP); up(0.78f); body(6, PLATE); float top = G + H * 1.1f * k; ring(0, 0.20f, 0.20f); ring(0.16f, 0.24f, 0.24f); ring(0.34f, 0.10f, 0.10f); ring(0.52f, 0, 0); done(m, i * w, top, 0, 70 + i, GOLD); }
        DENSE = 0.7f; for (int i = 0; i < 4; i++) { ringDust(m, (i + 0.5f) * w, 0, 0.7f, t - 0.6f * i, 10, 4, DUST, i); ringDust(m, (i + 0.5f) * w, 0, 0.7f, t - dur + 10, 9, 4, DUST, i + 9); } pieces(m, len / 2, G + 0.1f, 0, t, 18, 12, 1.4f, 0.4f, 0.15f, 0, SOIL, 3, EARTH); float sw = (t - 6) / 12; if (sw > 0 && sw < 1) beam(m, len * sw, G, 0.55f, len * sw - 0.4f, G + H, 0.55f, 0.25f, 0.25f, alpha(0xFFFFE8B0, 0.5f * sin(PI * sw)));
    }
    // ------------------------------------------------------------------ Bronze Statue
    /** The mage turns to bronze on a little pedestal: cast plates close from the feet upwards, a wreath settles; it holds, then crumbles off. */
    private static void statue(MagicMesh m, float t, float dur, float r) {
        float end = dur - 14, e = t - end, rise = ease(t / 8), own = own(m, 0, 0) ? 1 : 0;
        if (e < 0) {
            up(t * 0); body(8, BAND); ring(0, 0.95f * rise, 0.95f * rise); ring(0.10f, 0.95f * rise, 0.95f * rise); tl = PLATE; ring(0.11f, 0.78f * rise, 0.78f * rise); ring(0.17f, 0.72f * rise, 0.72f * rise); done(m, 0, G, 0, 1, DEEP);
            for (int i = 0; i < 8; i++) { float a = TAU * (i + 0.5f) / 8, k = pop((t - 1 - 0.3f * i) / 3); if (k <= 0) continue; aim(cos(a) * 0.3f, 1, sin(a) * 0.3f, 0); body(4, STUD); ring(0, 0.09f, 0.04f); ring(0.55f * k, 0, 0); done(m, cos(a) * 0.82f, G + 0.12f, sin(a) * 0.82f, 10 + i, GOLD); }
            for (int i = 0; i < 6 && own == 0; i++) { float a = TAU * i / 6 + 0.3f, k = pop((t - 2 - 0.5f * i) / 3), y = G + 0.45f + 0.26f * i; if (k <= 0) continue; float R = i < 3 ? 0.36f : 0.44f; aim(-sin(a), 0, cos(a), 0); box(m, cos(a) * R * k, y, sin(a) * R * k, 0.20f, 0.13f, 0.06f, i % 2 == 0 ? SCROLL : PLATE, 20 + i, BRONZE); aim(sin(a), 0, -cos(a), 0); box(m, -cos(a) * R * k, y + 0.13f, -sin(a) * R * k, 0.20f, 0.11f, 0.06f, i % 2 == 0 ? PLATE : BAND, 30 + i, BRONZE); }
            float crown = pop((t - 9) / 3), cy = G + 2.12f; if (crown > 0 && own == 0) for (int i = 0; i < 10; i++) { float a = TAU * i / 10 + t * 0.03f; aim(-sin(a), 0.3f, cos(a), 0.4f); box(m, cos(a) * 0.36f * crown, cy, sin(a) * 0.36f * crown, 0.11f, 0.05f, 0.015f, PLATE, 40 + i, GOLD); }
            float gl = (t % 30) / 10; if (t > 10 && gl < 1) { float y = G + 2.2f * gl; for (int i = 0; i <= 24; i++) { float a = TAU * i / 24; m.point(cos(a) * 0.62f, y, sin(a) * 0.62f, Math.min(0.05f, 0.008f * far(m, cos(a) * 0.62f, y, sin(a) * 0.62f)), alpha(0xFFFFE8A8, 0.55f * sin(PI * gl))); } m.ribbon(SOFT, true, 0, 0.5f); }
        } else { pieces(m, 0, G + 1.1f, 0, e, 14, 18, 0.9f, 0.2f, 0.18f, 2, SCROLL, 5, BRONZE); pieces(m, 0, G + 0.1f, 0, e, 14, 8, 0.8f, 0.15f, 0.2f, 3, BAND, 9, DEEP); }
        ringDust(m, 0, 0, 1.1f, t, 12, 10, DUST, 3);
    }
    private static void gilding(MagicMesh m, float t, float dur) {
        float k = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)); flash(m, 0, 0, 0, 0.9f, t, 4, 0x90FFD890); for (int i = 0; i < m.some(22, 10); i++) { float a = 2.4f * i, q = clamp((t - 0.25f * i) / 12); if (q <= 0 || q >= 1) continue; float R = 0.75f - 0.25f * q; m.streak(STREAK, true, cos(a + q * 3) * R, -0.95f + 2.0f * q, sin(a + q * 3) * R, 0, -0.35f, 0, 0.04f, 0, alpha(0xFFFFD880, 0.9f * (1 - q))); } ringFlash(m, t, 12, 1.2f * k);
    }
    // ------------------------------------------------------------------ Sekke Shooting Star
    /** The winged bronze bicycle: two ball wheels that roll, a frame between them, a winged statue of the rider at the front and great wings behind. */
    private static void bike(MagicMesh m, float t, float dur) {
        float in = ease(t / 6), gone = 1 - smooth((t - dur + 12) / 10), k = in * gone, y = own(m, 0, 0) ? G - 0.35f : G, flap = 0.28f * sin(t * 0.55f); if (k < 0.03f) { pieces(m, 0, G + 0.6f, 0, t - dur + 4, 4, 10, 0.5f, 0.1f, 0.2f, 2, BAND, 4, BRONZE); return; } DENSE = 0.8f;
        for (int s = -1; s <= 1; s += 2) { float x = s * 1.15f, R = (own(m, 0, 0) ? 0.36f : 0.56f) * k; aim(0, 0, 1, 0); float a = t * 1.1f; sx = cos(a); sy = sin(a); sz = 0; nx = dy * sz - dz * sy; ny = dz * sx - dx * sz; nz = dx * sy - dy * sx; orb(m, x, y + R, 0, R, 8, 5 + s, BRONZE); for (int i = 0; i < 4; i++) { float b = a + i * PI / 2; peak(m, x, y + R, 0, cos(b), sin(b), 0, R * 0.92f, 0.13f * k, 0.06f, 20 + i + s * 8, GOLD); } }
        aim(1, 0, 0, 0); box(m, 0, y + 0.52f * k, 0, 0.95f * k, 0.09f, 0.12f, BAND, 30, DEEP); box(m, -0.2f, y + 0.72f * k, 0, 0.30f * k, 0.20f * k, 0.07f, SCROLL, 31, BRONZE); aim(0.35f, 1, 0, 0); box(m, 0.95f, y + 0.70f * k, 0, 0.30f * k, 0.07f, 0.07f, PLATE, 32, DEEP); aim(0, 0, 1, 0); box(m, 1.05f, y + 0.98f * k, 0, 0.42f * k, 0.045f, 0.045f, PLATE, 33, GOLD);
        aim(1, 0, 0, 0); box(m, 1.45f, y + 0.55f * k, 0, 0.13f * k, 0.14f * k, 0.19f * k, SCROLL, 34, GOLD); box(m, 1.45f, y + 0.82f * k, 0, 0.11f * k, 0.11f * k, 0.11f * k, PLATE, 35, GOLD);
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) { aim(-0.55f, 0.45f - 0.3f * i + flap * 0.6f, s, 0); body(4, SCALE); ring(0, 0.02f, 0.07f * k); ring(0.22f * k, 0.02f, 0.10f * k); ring((0.62f - 0.1f * i) * k, 0.006f, 0); done(m, 1.42f, y + 0.68f * k - 0.10f * i, s * 0.18f, 40 + i + s * 4, GOLD); }
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 6; i++) { float a = -0.20f - 0.10f * i + flap, L = (1.75f - 0.17f * i) * k; aim(-0.35f - 0.17f * i, 0.62f - 0.19f * i + flap, s * 0.95f, 0); body(4, i % 2 == 0 ? SCALE : PLATE); ring(0, 0.025f, 0.13f * k); ring(L * 0.65f, 0.02f, 0.17f * k); ring(L, 0.006f, 0.02f); done(m, -0.45f - 0.08f * i, y + 0.95f * k - 0.05f * i, s * 0.28f, 50 + i + s * 8, i % 2 == 0 ? BRONZE : GOLD); }
        DENSE = 0.7f; for (int s = -1; s <= 1; s += 2) m.streak(STREAK, true, -1.3f, y + 0.3f, s * 0.3f, -2.2f, 0.1f, s * 0.2f, 0.09f, 0, alpha(HOT, 0.6f * k)); for (int i = 0; i < m.some(10, 5); i++) { float q = (t * 0.13f + i * 0.1f) % 1; m.sprite(SPARK, true, -1.1f - 2.2f * q, y + 0.12f + 0.4f * rnd(i, 3) * q, (rnd(i, 4) - 0.5f) * (0.4f + q), 0.11f * (1 - q), t + i, alpha(HOT, k * (1 - q))); }
        ringDust(m, -0.9f, 0, 0.9f, t % 9, 9, 3, DUST, (int) (t / 9));
    }
    // ------------------------------------------------------------------ Statue Garrison
    /** The court: an engraved ring of bronze on the ground, three arms of inlay. */
    private static void court(MagicMesh m, float t, float dur, float r) {
        float end = dur - 14, e = t - end, o = ease(t / 8) * (1 - smooth(e / 10)), R = 3.3f; if (o < 0.03f) return; up(0); int n = 30;
        for (int i = 0; i < n; i++) { float a = TAU * (i + 0.5f) / n; aim(-sin(a), 0, cos(a), 0); box(m, cos(a) * R * o, G + 0.02f, sin(a) * R * o, R * o * PI / n * 1.04f, 0.14f, 0.025f, i % 5 == 0 ? STUD : BAND, i, i % 5 == 0 ? GOLD : BRONZE); }
        for (int i = 0; i < 3; i++) { float a = TAU * i / 3; for (int j = 1; j < 5; j++) { aim(cos(a), 0, sin(a), 0); box(m, cos(a) * R * o * j / 5.2f, G + 0.015f, sin(a) * R * o * j / 5.2f, R * o * 0.08f, 0.06f, 0.02f, PLATE, 40 + i * 5 + j, DEEP); } }
        for (int i = 0; i < m.some(9, 5); i++) { float a = 2.4f * i + t * 0.02f, q = (t * 0.035f + rnd(i, 2)) % 1; m.sprite(SPARK, true, cos(a) * R, G + 0.1f + 1.1f * q, sin(a) * R, 0.09f * (1 - q), i + t * 0.2f, alpha(HOT, 0.8f * o * (1 - q))); } ringDust(m, 0, 0, R, t, 12, 14, DUST, 3);
    }
    /** A statue with a spear rises where the server puts it and keeps watch; at the end it breaks. */
    private static void sentinel(MagicMesh m, float t, float dur, float p) {
        float rise = ease(t / 7), end = dur - 14, e = t - end, y = G - 1.9f * (1 - rise), breathe = 0.02f * sin(t * 0.25f); heat = 0.3f * (1 - smooth(t / 14)); if (e >= 0) { pieces(m, 0, G + 1.0f, 0, e, 14, 12, 0.6f, 0.2f, 0.25f, 3, SCROLL, 6, BRONZE); pieces(m, 0, G + 0.5f, 0, e, 14, 6, 0.4f, 0.1f, 0.2f, 1, PLATE, 9, DEEP); return; }
        float yaw = (float) Math.atan2(m.eye(2), m.eye(0)) + PI / 2; up(0); float c = cos(yaw), s = sin(yaw);
        aim(c, 0, s, 0); box(m, 0, y + 0.09f, 0, 0.45f, 0.09f, 0.40f, BAND, 1, DEEP);
        for (int k = -1; k <= 1; k += 2) box(m, c * k * 0.14f, y + 0.48f, s * k * 0.14f, 0.11f, 0.30f, 0.12f, PLATE, 3 + k, BRONZE);
        box(m, 0, y + 1.06f + breathe, 0, 0.27f, 0.28f, 0.17f, SCROLL, 6, BRONZE); box(m, 0, y + 0.80f, 0, 0.28f, 0.05f, 0.19f, STUD, 7, GOLD); box(m, 0, y + 1.53f + breathe, 0, 0.17f, 0.17f, 0.17f, PLATE, 8, BRONZE); box(m, 0, y + 1.72f + breathe, 0, 0.19f, 0.04f, 0.19f, BAND, 9, GOLD); up(yaw); peak(m, 0, y + 1.74f + breathe, 0, 0, 1, 0, 0, 0.26f, 0.09f, 10, GOLD);
        for (int k = -1; k <= 1; k += 2) { aim(c, 0, s, 0); box(m, c * k * 0.40f, y + 1.27f, s * k * 0.40f, 0.13f, 0.09f, 0.17f, STUD, 12 + k, GOLD); box(m, c * k * 0.40f, y + 0.97f, s * k * 0.40f, 0.07f, 0.24f, 0.08f, PLATE, 15 + k, BRONZE); }
        float px = c * 0.56f, pz = s * 0.56f; up(yaw); body(4, PLATE); ring(0.02f, 0.035f, 0.035f); ring(2.05f, 0.035f, 0.035f); done(m, px, y, pz, 20, DEEP); body(4, STUD); ring(2.0f, 0.06f, 0.03f); ring(2.18f, 0.12f, 0.03f); ring(2.5f, 0, 0); done(m, px, y, pz, 21, GOLD);
        for (int k = -1; k <= 1; k += 2) m.sprite(SOFT, true, c * k * 0.07f - s * 0.18f, y + 1.55f, s * k * 0.07f + c * 0.18f, 0.05f, 0, alpha(0xFFFFD060, 0.9f * rise));
        heat = 0; ringDust(m, 0, 0, 0.8f, t, 9, 8, DUST, 4); pieces(m, 0, G + 0.05f, 0, t, 16, 6, 0.5f, 0.3f, 0.12f, 0, SOIL, 5, EARTH);
    }
    /** What a sentinel throws: a little javelin. */
    private static void dart(MagicMesh m, float t, float dur, float len) {
        float head = Math.min(len, 0.5f + len * t / 4); if (t > 6) return; float e = t - 4; if (e < 0) { aim(1, 0, 0, t); body(4, PLATE); ring(-1.0f, 0.02f, 0.02f); ring(-0.2f, 0.03f, 0.03f); tl = STUD; ring(-0.18f, 0.10f, 0.03f); ring(0.2f, 0, 0); done(m, head - 0.2f, 0, 0, 3, GOLD); beam(m, head - 2.2f, 0, 0, head - 0.2f, 0, 0, 0.01f, 0.09f, alpha(HOT, 0.7f)); } else sparks(m, len, 0, 0, e, 4, 8, 0.16f, 0.12f, 4, HOT);
    }
    // ------------------------------------------------------------------ Molten Bronze
    /** A pool of liquid metal: one sheet that heaves, bright in the middle, dark crust floating, bubbles bursting. */
    private static void molten(MagicMesh m, float t, float dur, float r) {
        float end = dur - 14, e = t - end, o = ease(t / 9), cool = smooth(e / 12), shrink = 1 - 0.35f * smooth((e - 6) / 8); if (o * shrink < 0.03f) return; int ar = m.detail() > 0.6f ? 22 : 14, rr = 4;
        for (int j = 0; j < rr; j++) for (int i = 0; i < ar; i++) {
            for (int k = 0; k < 4; k++) { int a = i + (k == 1 || k == 2 ? 1 : 0), b = j + (k >= 2 ? 1 : 0); float an = TAU * (a % ar) / ar, R = r * o * shrink * b / rr * (1 + 0.10f * sin(an * 3 + t * 0.08f) * (b == rr ? 1 : 0.3f)), y = G + (b == rr ? 0.02f : 0.14f + 0.07f * sin(R * 2.4f - t * 0.22f + an * 2)) * (1 - 0.5f * cool), x = cos(an) * R, z = sin(an) * R, h = 0.5f + 0.5f * sin(x * 1.3f + t * 0.11f) * cos(z * 1.5f - t * 0.09f);
                int c = blend(blend(0xFFD85810, 0xFFFFD048, clamp(h * (1.2f - b * 0.18f))), 0xFF6A4420, cool); if (b == rr) c = blend(c, 0xFF5A2408, 0.6f); at(k, x, y, z); C[k] = c; }
            float u0 = (MOLT % 8 * 16 + 0.3f + (i % 3) * 3) / 128f, v0 = (MOLT / 8 * 16 + 0.3f + j * 2) / 128f, du = 9f / 128, dv = 9f / 128; for (int k = 0; k < 4; k++) { Q[k * 5] = X[k]; Q[k * 5 + 1] = Y[k]; Q[k * 5 + 2] = Z[k]; Q[k * 5 + 3] = u0 + (k == 1 || k == 2 ? du : 0); Q[k * 5 + 4] = v0 + (k >= 2 ? dv : 0); } m.face(KIT, false, Q, C);
        }
        for (int i = 0; i < m.some(14, 7); i++) { float life = 14 + 8 * rnd(i, 1), b = (t + 30 * rnd(i, 2)) % life / life, a = 2.4f * i, d = r * o * shrink * (0.15f + 0.75f * rnd(i, 3)), R = 0.26f * (float) Math.sin(PI * Math.min(1, b * 1.15f)); if (e > 0 || t < 6) break; up(a); body(6, MOLT); ring(0, R, R); ring(R * 0.7f, R * 0.7f, R * 0.7f); ring(R * 0.95f, R * 0.15f, R * 0.15f); heat = 0.8f; gloss = 0.2f; crest = 0; done(m, cos(a) * d, G + 0.11f, sin(a) * d, i, GOLD); heat = 0; gloss = 0.55f; crest = EDGE; if (b > 0.87f) sparks(m, cos(a) * d, G + 0.3f, sin(a) * d, (b - 0.87f) * life, 3, 6, 0.14f, 0.28f, i, HOT); }
        for (int i = 0; i < m.some(9, 5); i++) { float a = 2.4f * i + 1 + t * 0.008f * (i % 2 * 2 - 1), d = r * o * shrink * (0.2f + 0.7f * rnd(i, 5)); aim(cos(a * 3), 0.05f * sin(t * 0.2f + i), sin(a * 3), 0); jag = 0.3f; box(m, cos(a) * d, G + 0.16f + 0.04f * sin(t * 0.15f + i), sin(a) * d, 0.34f, 0.24f, 0.04f, SCROLL, 100 + i, shade(DEEP, 0.7f)); jag = 0; }
        for (int i = 0; i < m.some(12, 6); i++) { float q = (t * 0.03f + rnd(i, 7)) % 1, a = 2.4f * i, d = r * 0.8f * rnd(i, 8); if (t > 4) m.sprite(FLAME, true, cos(a) * d, G + 0.3f + 1.4f * q, sin(a) * d, 0.16f * (1 - q), i, alpha(0xFFFF8020, 0.7f * (1 - q) * (1 - cool))); }
        m.sign(SOFT, true, 0, G + 0.05f, 0, 0, 1, 0, r * 1.15f * o, 0, alpha(0xFFFF8820, 0.25f * (1 - cool)));
    }
    private static void splash(MagicMesh m, float t, float dur, float r) {
        flash(m, 0, -0.5f, 0, 1.2f, t, 3, 0xC0FFC060); float w = ink; ink = 0.012f;
        for (int i = 0; i < m.some(24, 10); i++) { float a = 2.4f * i, v = 0.08f + 0.14f * rnd(i, 3), u = 0.2f + 0.35f * rnd(i, 4), y = G + 0.2f + u * t - 0.03f * t * t; if (y < G) continue; aim(cos(a) * v, u - 0.06f * t, sin(a) * v, 0); heat = 0.75f; body(4, MOLT); float s = 0.09f + 0.08f * rnd(i, 5); ring(-s * 2, 0, 0); ring(0, s, s); ring(s, 0, 0); done(m, cos(a) * v * t, y, sin(a) * v * t, i, GOLD); }
        heat = 0; ink = w; ringDust(m, 0, 0, r, t, dur, 10, 0xA0806048, 4);
    }
    // ------------------------------------------------------------------ Super Sekke Magnum Cannonball
    /** The mage is the cannonball: an open sphere of bars and peaks races forward with them, throwing up the ground. */
    private static void rolling(MagicMesh m, float t, float dur, float len) {
        float x = len * (1 - (float) Math.exp(-t / 5.0f)) / (1 - (float) Math.exp(-dur / 5.0f)), R = 1.5f, k = pop(t / 2), turn = x * 0.6f; if (k <= 0) return;
        belt(m, x, G + 1.0f, 0, R * k, 2, 0, 0.13f, 1, BAND, 0, BRONZE); belt(m, x, G + 1.0f, 0, R * k, 0, 0, 0.09f, 1, PLATE, 20, DEEP); belt(m, x, G + 1.0f, 0, R * k, 1, 1.57f, 0.09f, 1, PLATE, 40, DEEP);
        for (int i = 0; i < 12; i++) { float u = 1 - 2 * (i + 0.5f) / 12, h = (float) Math.sqrt(1 - u * u), a = 2.4f * i, ux = cos(a) * h, uy = u, uz = sin(a) * h, c = cos(turn), s = sin(turn), rx = ux * c + uy * s, ry = -ux * s + uy * c; if (far(m, x + rx * R, G + 1 + ry * R, uz * R) < 1.5f) continue; peak(m, x, G + 1.0f, 0, rx, ry, uz, R * k, 0.75f * k, 0.20f, 60 + i, GOLD); }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6; m.streak(STREAK, true, x - 1.0f, G + 1.0f + sin(a) * R, cos(a) * R, -3.5f, 0, 0, 0.09f, 0, alpha(0xFFFFC060, 0.8f)); }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float d = len * (i + 0.5f) / n, b = x - d; if (b < 0) continue; for (int s = -1; s <= 1; s += 2) { float c = clamp(1 - (t - i * 0.5f) / 14); if (c < 0.05f) continue; aim(-0.4f, 0.9f, 0.7f * s, i); jag = 0.2f; body(4, SOIL); float q = (0.22f + 0.12f * rnd(i, 3 + s)) * c; ring(-q, q, q * 0.6f); ring(q, q * 0.6f, q * 0.3f); done(m, d, G + q * 0.5f, s * (0.9f + 0.2f * rnd(i, 5)), i * 3 + s, EARTH); jag = 0; dust(m, d, G + 0.3f, s * 0.8f, 0.45f, i, DUST, 0.6f * c); } }
        sparks(m, x, G + 0.1f, 0, t % 3, 3, 12, 0.35f, 0.25f, (int) t, HOT);
    }
    private static void slam(MagicMesh m, float t, float dur, float r) {
        float e = t; slabs(m, 0, 0, r * 0.6f, t, dur, 14, 0.7f, SOIL, 6, EARTH); scar(m, 0, 0, r, 0.85f * (1 - smooth((t - dur + 7) / 7)), 2, 0xFF241810); ringDust(m, 0, 0, r, t, dur * 0.7f, 22, DUST, 4); ringFlash(m, t, 14, r * 1.1f);
        float k = pop(t / 2.5f) * (1 - smooth((t - dur + 9) / 8)); if (k > 0.03f) for (int i = 0; i < 12; i++) { float a = TAU * i / 12; aim(cos(a) * 0.9f, 0.8f, sin(a) * 0.9f, 0); body(4, STUD); ring(-0.3f, 0.22f, 0.22f); tl = PLATE; ring(1.5f * k, 0, 0); done(m, cos(a) * r * 0.55f, G, sin(a) * r * 0.55f, 80 + i, BRONZE); }
    }
    private static void wreck(MagicMesh m, float t, float dur, float p) {
        boolean me = own(m, 0, 0); if (!me) { flash(m, 0, 0.2f, 0, 2.0f, t, 4, 0xC8FFD080); sparks(m, 0, 0.2f, 0, t, 18, 30, 0.6f, 0.55f, 5, HOT); } else sparks(m, 1.6f, G + 0.2f, 0, t, 10, 14, 0.2f, 0.2f, 5, HOT); pieces(m, me ? 2.5f : 0, me ? G + 0.3f : 0.2f, 0, t, dur, 18, 3.0f * p * 0.7f, me ? 0.2f : 0.55f, me ? 0.18f : 0.30f, 2, BAND, 7, BRONZE); pieces(m, 0, G + 0.1f, 0, t, dur, 14, 2.4f, 0.7f, 0.24f, 0, SOIL, 9, EARTH);
    }
    // ------------------------------------------------------------------ Bronze Colossus (daily)
    private static void stomp(MagicMesh m, float t, float dur, float r) { slabs(m, 0, 0, r * 0.65f, t, dur, 15, 0.75f, SOIL, 6, EARTH); ringDust(m, 0, 0, r, t, dur * 0.6f, 22, DUST, 4); ringFlash(m, t, 14, r); scar(m, 0, 0, r, 0.85f * (1 - smooth((t - dur + 10) / 10)), 2, 0xFF241810); pieces(m, 0, G + 0.1f, 0, t, 28, 16, r * 0.6f, 0.6f, 0.2f, 0, SOIL, 8, EARTH); }
    /** A figure of bronze blocks, s = its unit. step lifts the right foot, chop the arm; grow builds it from the feet up. */
    static void figure(MagicMesh m, float x, float ground, float s, float grow, float step, float raise, int id) {
        float legs = ground + s * 1.0f; DENSE = 0.55f * s + 0.35f;
        for (int k = -1; k <= 1; k += 2) { float lift = k > 0 ? step * s * 0.9f : 0; if (grow < 0.02f) continue; aim(1, 0, 0, 0); box(m, x + 0.15f * s, ground + 0.16f * s + lift, k * 0.55f * s, 0.55f * s * clamp(grow * 6), 0.16f * s, 0.34f * s, BAND, id + k, DEEP); if (grow > 0.12f) box(m, x, ground + 0.82f * s + lift, k * 0.55f * s, 0.30f * s, 0.50f * s * clamp((grow - 0.12f) * 5), 0.28f * s, PLATE, id + 3 + k, BRONZE); if (grow > 0.25f) box(m, x, legs + 0.62f * s + lift * 0.5f, k * 0.50f * s, 0.34f * s, 0.34f * s, 0.32f * s, SCROLL, id + 6 + k, BRONZE); }
        if (grow > 0.38f) { box(m, x, legs + 1.15f * s, 0, 0.42f * s, 0.20f * s, 0.85f * s, STUD, id + 10, GOLD); box(m, x, legs + 1.65f * s, 0, 0.38f * s, 0.32f * s, 0.62f * s, PLATE, id + 11, BRONZE); }
        if (grow > 0.55f) { box(m, x, legs + 2.40f * s, 0, 0.50f * s, 0.45f * s, 0.98f * s, SCROLL, id + 12, BRONZE); up(0); aim(1, 0, 0, 0); box(m, x + 0.53f * s, legs + 2.40f * s, 0, 0.05f * s, 0.24f * s, 0.24f * s, STUD, id + 13, GOLD); }
        if (grow > 0.7f) for (int k = -1; k <= 1; k += 2) { float up = k > 0 ? raise : 0; aim(1, 0, 0, 0); box(m, x, legs + 2.85f * s, k * 1.35f * s, 0.55f * s, 0.30f * s, 0.45f * s, BAND, id + 20 + k, GOLD); peak(m, x, legs + 3.0f * s, k * 1.45f * s, 0, 1, k * 0.35f, 0, 0.8f * s, 0.2f * s, id + 24 + k, GOLD); float a = 0.12f + 2.6f * up, ax = sin(a), ay = -cos(a); aim(ax, ay, 0, 0); box(m, x + ax * 0.55f * s, legs + 2.7f * s + ay * 0.55f * s, k * 1.45f * s, 0.55f * s, 0.24f * s, 0.24f * s, PLATE, id + 27 + k, BRONZE); box(m, x + ax * 1.45f * s, legs + 2.7f * s + ay * 1.45f * s, k * 1.45f * s, 0.38f * s, 0.32f * s, 0.32f * s, STUD, id + 30 + k, BRONZE); box(m, x + ax * 2.0f * s, legs + 2.7f * s + ay * 2.0f * s, k * 1.45f * s, 0.24f * s, 0.36f * s, 0.36f * s, BAND, id + 33 + k, DEEP); }
        if (grow > 0.88f) { aim(1, 0, 0, 0); float hy = legs + 3.35f * s; box(m, x, hy, 0, 0.36f * s, 0.40f * s, 0.36f * s, PLATE, id + 40, BRONZE); box(m, x, hy + 0.45f * s, 0, 0.42f * s, 0.09f * s, 0.42f * s, BAND, id + 41, GOLD); for (int k = -2; k <= 2; k++) peak(m, x, hy + 0.5f * s, k * 0.17f * s, 0, 1, k * 0.12f, 0, (0.75f - 0.14f * Math.abs(k)) * s, 0.10f * s, id + 43 + k, GOLD); for (int k = -1; k <= 1; k += 2) m.sprite(SOFT, true, x + 0.40f * s, hy + 0.08f * s, k * 0.15f * s, 0.12f * s, 0, 0xF0FFD060); box(m, x + 0.37f * s, hy - 0.16f * s, 0, 0.02f * s, 0.05f * s, 0.20f * s, BAND, id + 48, DEEP); }
        DENSE = 0.7f;
    }
    /** The daily one stands behind the mage, lifts its foot and brings it down. */
    private static void giant(MagicMesh m, float t, float dur, float p) {
        float grow = clamp(t / 18), end = dur - 14, e = t - end, step = smooth((t - 20) / 8) * (1 - smooth((t - 32) / 2)), x = 8.5f, s = 1.25f * p / 1.4f; if (e >= 0) { pieces(m, x, G + 3 * s, 0, e, 14, 16, 1.6f, 0.2f, 0.5f, 3, SCROLL, 6, BRONZE); pieces(m, x, G + 5 * s, 0, e, 14, 8, 1.0f, 0.3f, 0.45f, 2, BAND, 16, GOLD); pieces(m, x, G + 1 * s, 0, e, 14, 10, 1.2f, 0.1f, 0.4f, 0, PLATE, 26, DEEP); return; }
        heat = 0.5f * (1 - smooth(t / 20)); figure(m, x, G, s, grow, step, smooth((t - 22) / 8), 10); heat = 0; ringDust(m, x, 0, 2.0f, t, 14, 14, DUST, 3); ringDust(m, x, 0.7f * s, 2.0f, t - 33, 12, 14, DUST, 8);
    }
    // ------------------------------------------------------------------ Bronze Armour
    private static final float[] ARM_Y = {0.12f, 0.55f, 0.55f, -0.62f, -0.62f, 0.95f}, ARM_Z = {0, -0.38f, 0.38f, -0.15f, 0.15f, 0};
    private static void armour(MagicMesh m, float t, float dur) {
        float e = t - dur * 0.6f, shut = smooth((t - 12) / 4); boolean me = own(m, 0, 0);
        for (int i = 0; i < 6; i++) { float q = clamp((t - 0.9f * i) / 7), k = ease(q), s = 1 - smooth((e - 2) / 6); if (q <= 0 || s < 0.05f || me && (i == 5 || i == 0)) continue; float a = 2.4f * i + (1 - k) * 4, d = (1 - k) * 2.2f, x = cos(a) * d + (i == 0 ? 0.28f : 0), z = ARM_Z[i] + sin(a) * d, y = ARM_Y[i] + (1 - k) * 0.8f; if (me && i == 0) x = 0.42f; aim(sin((1 - k) * 2), 1, 0, (1 - k) * 3); float th = me ? 0.04f : 0.09f; if (me && far(m, x, y, z) < 1.0f) continue;
            if (i == 0) box(m, x, y - (me ? 0.45f : 0), z, 0.27f * s, 0.27f * s, th, SCROLL, i, BRONZE); else if (i < 3) box(m, x, y, z * 1.08f, 0.12f * s, 0.20f * s, 0.17f * s, BAND, i, GOLD); else if (i < 5) box(m, x + 0.05f, y, z, 0.24f * s, 0.11f * s, 0.11f * s, PLATE, i, BRONZE); else { box(m, x, y - 0.02f, z, 0.07f * s, 0.21f * s, 0.21f * s, STUD, i, BRONZE); peak(m, x, y + 0.04f, z, 0, 1, 0, 0, 0.35f * s, 0.08f, 9, GOLD); }
            if (q >= 1) sparks(m, x, y, z, t - 0.9f * i - 7, 5, 5, 0.09f, 0.1f, i, HOT); }
        flash(m, 0.3f, 0, 0, 0.8f, t - 12, 4, me ? 0x40FFD890 : 0x90FFD890); if (t > 12) { ringFlash(m, t - 12, 12, 1.6f); pieces(m, 0, -0.2f, 0, e - 4, dur * 0.4f - 4, 8, 0.6f, 0.1f, 0.08f, 2, BAND, 5, GOLD); } ringDust(m, 0, 0, 1.2f, t - 12, 10, 10, DUST, 3);
    }
    // ------------------------------------------------------------------ Bronze Guardian
    /** Where the guardian's model is set down: a casting mould of bronze plates stands round it and falls open. */
    private static void founding(MagicMesh m, float t, float dur, float r) {
        float open = ease((t - 8) / 9), gone = 1 - smooth((t - dur + 8) / 8), R = 0.7f + 0.3f * r * 0.4f; if (gone < 0.03f) return;
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6, k = pop((t - 0.4f * i) / 3), tip = open * 1.45f, ux = cos(a), uz = sin(a); if (k <= 0.02f) continue; aim(ux * sin(tip), cos(tip), uz * sin(tip), 0); float h = 1.1f * k; body(4, i % 2 == 0 ? SCROLL : BAND); ring(0, 0.34f * gone, 0.07f); ring(2 * h, 0.26f * gone, 0.07f); done(m, ux * R, G + 0.05f, uz * R, i, i % 2 == 0 ? BRONZE : DEEP); }
        ringDust(m, 0, 0, r, t - 14, 14, 14, DUST, 3); sparks(m, 0, G + 1.0f, 0, t - 9, 10, 16, 0.3f, 0.25f, 6, HOT); flash(m, 0, G + 1.0f, 0, 1.0f, t - 9, 4, 0x90FFD890); scar(m, 0, 0, r * 0.7f, 0.6f * gone, 1, 0xFF2A1C10);
    }
    // ------------------------------------------------------------------ Bronze Gong
    /** A great engraved gong hangs before the mage between two posts; a beater swings in, and the note rolls out in rings. */
    private static void gong(MagicMesh m, float t, float dur, float p) {
        float hit = 6, e = t - hit, k = pop(t / 3) * (1 - smooth((t - dur + 8) / 7)), x = 3.4f, cy = 1.75f, R = 1.35f * k, shake = e > 0 ? 0.12f * sin(e * 2.8f) * (float) Math.exp(-e / 7) : 0; if (k < 0.03f) { pieces(m, x, cy, 0, t - dur + 4, 4, 10, 0.6f, 0.1f, 0.2f, 2, BAND, 4, BRONZE); return; }
        aim(1, shake, 0, 0.2f); body(12, PLATE); ring(-0.04f, R * 0.30f, R * 0.30f); ring(0.10f, R * 0.34f, R * 0.34f); done(m, x - 0.10f, cy, 0, 3, GOLD); body(12, SCROLL); ring(0, R * 0.92f, R * 0.92f); ring(0.10f, R * 0.92f, R * 0.92f); done(m, x + shake * 0.3f, cy, 0, 4, BRONZE); body(12, BAND); ring(-0.03f, R, R); ring(0.14f, R, R); hollow = true; done(m, x + shake * 0.3f, cy, 0, 5, DEEP); hollow = false;
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.39f; aim(0, sin(a), cos(a), 0); box(m, x - 0.05f, cy + sin(a) * R * 0.68f, cos(a) * R * 0.68f, 0.07f * k, 0.07f * k, 0.07f * k, STUD, 10 + i, GOLD); }
        for (int s = -1; s <= 1; s += 2) { up(0); body(4, BAND); ring(0, 0.13f, 0.13f); ring((cy + R + 0.45f - G) * k, 0.10f, 0.10f); done(m, x, G, s * (R + 0.45f), 30 + s, DEEP); peak(m, x, G + (cy + R + 0.45f - G) * k, s * (R + 0.45f), 0, 1, 0, 0, 0.35f, 0.14f, 40 + s, GOLD); wire(m, x, cy + R + 0.4f, s * (R + 0.45f), x, cy + R * 0.95f, s * R * 0.3f, 0.02f); }
        aim(0, 0, 1, 0); box(m, x, cy + R + 0.42f, 0, R + 0.5f, 0.09f, 0.09f, BAND, 33, DEEP);
        float sw = e < 0 ? smooth(t / hit) : 1 - 0.5f * smooth(e / 4), an = -1.3f + 1.55f * sw; if (e < 9) { float px = x - 2.2f, py = cy + 0.9f; aim(cos(an - 0.2f), sin(an - 0.2f), 0, 0); float L = 1.85f; box(m, px + dx * L / 2 + 0.0f, py + dy * L / 2, 0.0f, L / 2, 0.06f, 0.06f, PLATE, 50, DEEP); aim(cos(an - 0.2f), sin(an - 0.2f), 0, 0); orb(m, px + dx * L, py + dy * L, 0, 0.26f, 8, 51, GOLD); }
        if (e >= 0) { flash(m, x - 0.2f, cy, 0, 0.9f, e, 3, 0xC8FFE0A0); sparks(m, x - 0.2f, cy, 0, e, 12, 20, 0.28f, 0.2f, 5, HOT);
            for (int j = 0; j < 3; j++) { float q = (e - 2.5f * j) / 14; if (q <= 0 || q >= 1) continue; float o = 0.5f + 5f * p / 3 * ease(q); for (int i = 0; i <= 36; i++) { float a = TAU * i / 36, px = cos(a) * o, pz = sin(a) * o; m.point(px, G + 0.4f + 0.3f * j, pz, Math.min(0.12f, 0.012f * far(m, px, G + 0.4f, pz)), alpha(0xFFFFD890, 0.8f * (1 - q))); } m.ribbon(SOFT, true, 0, 0.5f); } ringDust(m, 0, 0, 5f * p / 3, e, 16, 20, DUST, 3); }
    }
    private static void wire(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float w) { line(m, ax, ay, az, bx, by, bz, w, w, PLAIN, PLAIN, PLAIN, PLAIN, 0xFF6A4420); }
    // ------------------------------------------------------------------ Colossus of the Old Age
    /** Castings fly up out of the earth and build a giant before the mage (60..150), its eyes light, it lifts its foot and stamps the field three times at 190, 200, 210; then it breaks into its parts. */
    private static void ultimate(MagicMesh m, float t, float dur, float r) {
        float x = r * 0.80f, s = r * 0.155f, e = t - 190, grow = clamp((t - 14) / 140); float out = t - 224; ink = 0.035f;
        float step = t < 160 ? 0 : t < 190 ? smooth((t - 162) / 24) * (1 - smooth((t - 188) / 2)) : t < 200 ? smooth((t - 193) / 5) * (1 - smooth((t - 198) / 2)) : t < 210 ? smooth((t - 203) / 5) * (1 - smooth((t - 208) / 2)) : 0, raise = smooth((t - 158) / 24) * (1 - smooth((t - 212) / 8));
        if (out < 0) { heat = 0.45f * (1 - smooth((grow - 0.6f) * 3)); figure(m, x, G, s, grow, step, raise, 100); heat = 0; } else { pieces(m, x, G + 3 * s, 0, out, dur - 224, 22, r * 0.4f, 0.4f, s * 0.45f, 3, SCROLL, 6, BRONZE); pieces(m, x, G + 5 * s, 0, out, dur - 224, 14, r * 0.3f, 0.5f, s * 0.4f, 2, BAND, 16, GOLD); pieces(m, x, G + 1 * s, 0, out, dur - 224, 14, r * 0.3f, 0.2f, s * 0.36f, 0, PLATE, 26, DEEP); ringDust(m, x, 0, r * 0.4f, out, 26, 16, DUST, 15); }
        if (grow < 1) for (int i = 0, n = m.some(34, 14); i < n; i++) { float b = 3.8f * i, q = (t - b) / 24; if (q < 0 || q > 1) continue; float a = 2.4f * i, R = r * (0.3f + 0.6f * rnd(i, 3)), g = q * q, X0 = mix(cos(a) * R, x, g), Z0 = mix(sin(a) * R, 0, g), Y0 = G + (4.4f * s) * grow * g + 2.2f * sin(PI * q), w = 0.34f * clamp(q * 8) * debris(m, X0, Y0, Z0); heat = 0.5f * q; if (w < 0.03f) continue; aim(cos(t * 0.2f + i), 0.5f, sin(i), t * 0.15f); box(m, X0, Y0, Z0, w, w * 0.8f, w * 0.3f, i % 2 == 0 ? SCROLL : BAND, i, BRONZE); if (q < 0.15f) ringDust(m, cos(a) * R, sin(a) * R, 0.6f, t - b, 8, 4, DUST, i); }
        heat = 0; if (t < 190) { m.sign(SOFT, true, 0, G + 0.03f, 0, 0, 1, 0, r * smooth(t / 40), 0, alpha(0xFFFFA830, 0.12f + 0.12f * smooth((t - 150) / 30))); slabs(m, x, 0, 1.9f * s, t - 14, 210, 10, 0.55f, SOIL, 6, EARTH); if (t > 160) ringDust(m, 0, 0, r * 0.3f * step, (t - 160) % 14, 14, 8, DUST, (int) t / 14); }
        for (int i = 0; i < 3; i++) { float b = e - 10 * i; if (b < 0) continue; flash(m, x, G + 0.6f, 0.55f * s, r * 0.32f, b, 4, 0xC0FFD080); sparks(m, x, G + 0.3f, 0.55f * s, b, 17, 30, 0.9f, 0.55f, 50 + i, HOT); ringDust(m, x * 0.4f, 0, r * (0.7f + 0.18f * i), b, 18, 22, DUST, 60 + i); float q = b / 14; if (q < 1) { float o = r * (0.2f + 0.85f * ease(q)); for (int k = 0; k <= 36; k++) { float a = TAU * k / 36; m.point(cos(a) * o, G + 0.5f, sin(a) * o, 0.22f, alpha(0xFFFFC060, 0.85f * (1 - q))); } m.ribbon(SOFT, true, 0, 0.5f); } }
        if (e >= 0) { heat = 0; gloss = 0; crest = 0; slabs(m, x, 0.6f * s, r * 0.35f, e, dur - 190, 13, 1.0f, SOIL, 9, EARTH); slabs(m, 0, 0, r * 0.92f, e - 10, dur - 200, 18, 0.8f, SOIL, 19, EARTH); pieces(m, 0, G + 0.1f, 0, e - 20, 40, 24, r * 0.7f, 1.0f, 0.34f, 0, SOIL, 8, EARTH); scar(m, x * 0.3f, 0, r * 0.95f, 0.85f * (1 - smooth((t - dur + 10) / 10)), 2, 0xFF1C140E); }
    }
}
