package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Crystal Magic: clear optical quartz, pale ice-blue and lilac with hard white edges; long six-sided points; light splits into colours on it. */
final class CrystalSpells extends MagicArt {
    private static final String[] PAGES = {"crystal_strike", "crystal_shards", "prism_beam", "shatter_burst", "crystal_cage", "prism_step", "crystal_scope", "crystal_armor", "crystal_garden", "prism_dome", "grand_prism", "crystal_resonance", "refraction_veil", "geode_trap", "crystal_tide", "ultimate_crystal"};
    private static final int STRIKE = 0, SHARDS = 1, BEAM = 2, SHATTER = 3, CAGE = 4, STEP = 5, SCOPE = 6, ARMOUR = 7, GARDEN = 8, DOME = 9, CANNON = 10, RESONANCE = 11, VEIL = 12, GEODE = 13, TIDE = 14, ULTIMATE = 15;
    @Override String[] pages() { return PAGES; }
    @Override boolean turns(int spell) { return spell == SCOPE || spell == ARMOUR; }
    @Override float blow(int spell, float dur) { return switch (spell) { case CANNON -> dur == 18 ? 1 : -1; case ULTIMATE -> dur > 170 ? 150 : -1; default -> -1; }; }
    static float dark(float t, float hit, float most) { float e = t - hit; return e < 0 || e > 8 ? 0 : most * smooth(e / 1.2f) * (1 - smooth((e - 2.5f) / 5.5f)); }
    static final int CLEAR = 0xFFE4F8FF, AQUA = 0xFF90DCF0, LILAC = 0xFFC8B0F4, DEEP = 0xFF5C98C8, ROCKC = 0xFF9A98A4, DUST = 0xB0A8B4C0, GLINT = 0xFFFFFFFF, LIGHT = 0xFFB8ECFF;
    private static final int[] HUE = {0xFFFF8090, 0xFFFFD070, 0xFF90FFA0, 0xFF80D0FF, 0xFFC090FF};
    static final int FACET = 0, TABLE = 1, STARS = 2, HOST = 3;
    // ------------------------------------------------------------------ small things
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int WHITE = 0xFFFFFFFF;
    static final int KIT = picture("magic_kit_crystal");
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
    private static void cool(float ground) { G = ground; gloss = 1; heat = 0; jag = 0; ink = 0.016f; line = 0xFF1C4860; crest = GLINT; DENSE = 0.7f; }
    // ------------------------------------------------------------------ parts
    /** A cut six-sided crystal from base b along (ux,uy,uz): waist, table, point. */
    static void gem(MagicMesh m, float bx, float by, float bz, float ux, float uy, float uz, float L, float w, int id, int tint) {
        if (L < 0.03f || w < 0.004f) return; aim(ux, uy, uz, id * 0.7f); body(6, FACET); ring(0, 0, 0); ring(L * 0.08f, w * 0.8f, w * 0.8f); tl = TABLE; ring(L * 0.76f, w, w); tl = FACET; ring(L, 0, 0); done(m, bx, by, bz, id, tint);
    }
    static void glint(MagicMesh m, float x, float y, float z, float s, float e, float life) { if (e < 0 || e > life) return; float k = sin(PI * e / life), r = s * k; m.streak(STREAK, true, x - r, y, z, 2 * r, 0, 0, 0.02f * s + 0.01f, 0, alpha(GLINT, k)); m.streak(STREAK, true, x, y - r, z, 0, 2 * r, 0, 0.02f * s + 0.01f, 0, alpha(GLINT, k)); m.sprite(SOFT, true, x, y, z, r * 0.5f, 0, alpha(GLINT, 0.6f * k)); }
    static void chips(MagicMesh m, float x, float y, float z, float e, float stay, int many, float wide, float up, float size, int salt, int tint) { pieces(m, x, y, z, e, stay, many, wide, up, size, 1, FACET, salt, tint); }
    static void ringFlash(MagicMesh m, float t, float r, int c) { float q = t / 12; if (q < 0 || q >= 1) return; float o = 0.3f + r * ease(q); for (int i = 0; i <= 30; i++) { float a = TAU * i / 30, x = cos(a) * o, z = sin(a) * o; m.point(x, G + 0.3f, z, Math.min(0.16f, 0.016f * far(m, x, G + 0.3f, z)), alpha(c, 0.85f * (1 - q))); } m.ribbon(SOFT, true, 0, 0.5f); }
    private static void impact(MagicMesh m, float t, float dur, float s, int tint) {
        flash(m, 0, 0, 0, 0.8f * s, t, 3, 0xC0D0F4FF); glint(m, 0, 0.1f, 0, 1.2f * s, t, 7); chips(m, 0, 0, 0, t, dur, 12, 1.1f * s, 0.3f, 0.14f * s, 7, tint);
        float grow = pop(t / 2.5f) * (1 - smooth((t - dur * 0.6f) / (dur * 0.4f))); if (grow > 0.03f) for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.4f; gem(m, 0, 0, 0, cos(a) * 0.8f, (i % 3 - 1) * 0.7f + 0.2f, sin(a), (0.5f + 0.3f * rnd(i, 2)) * s * grow, 0.10f * s * grow, 30 + i, i % 2 == 0 ? tint : DEEP); }
        ringDust(m, 0, 0, 1.1f * s, t, 10, 8, DUST, 3);
    }
    /** Glints in the seven colours, as light leaves a prism. */
    static void rainbow(MagicMesh m, float x, float y, float z, float e, float life, float s) { if (e < 0 || e > life) return; float k = sin(PI * e / life); for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + 0.6f, d = s * (0.4f + 0.6f * e / life); beam(m, x, y, z, x + cos(a) * d * 0.3f, y + sin(a) * d, z + cos(a) * d, 0.04f * s * k, 0.002f, alpha(HUE[i], 0.85f * k)); } }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        cool(-1.5f);
        switch (spell) {
            case STRIKE -> strike(m, t, len);
            case SHARDS -> shards(m, t, len);
            case BEAM -> beamShot(m, t, dur, len);
            case SHATTER -> seed(m, t, dur, len);
            case CAGE -> seed(m, t, dur, len);
            case STEP -> { step(m, t, dur, len); OwnEye.ahead(m, 0, len, 1.6f); }
            case CANNON -> cannon(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        cool(0.03f);
        switch (spell) {
            case CAGE -> cage(m, t, dur, r);
            case SCOPE -> { G = -1.6f; scope(m, t, dur); }

            case ARMOUR -> { G = -0.97f; armour(m, t, dur); }
            case GARDEN -> garden(m, t, dur, r);
            case DOME -> dome(m, t, dur, r);
            case CANNON -> charge(m, t, dur);
            case RESONANCE -> resonance(m, t, dur, r);
            case VEIL -> veil(m, t, dur);
            case GEODE -> bud(m, t, dur, r);
            case TIDE -> tide(m, t, dur);
            case ULTIMATE -> ultimate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        cool(-0.97f);
        switch (spell) {
            case STRIKE, SHARDS -> impact(m, t, dur, spell == STRIKE ? 1.3f : 0.9f, CLEAR);
            case BEAM -> { impact(m, t, dur, 0.7f * Math.max(0.8f, p), AQUA); rainbow(m, 0, 0, 0, t, 10, 1.6f); }
            case SHATTER -> crust(m, t, dur, p);
            case GARDEN -> { ringFlash(m, t, 3.6f, LIGHT); for (int i = 0; i < 6; i++) { float a = TAU * i / 6; glint(m, cos(a) * 2.6f, -0.2f + 0.5f * (i % 2), sin(a) * 2.6f, 0.6f, t - i, 8); } }
            case DOME -> { impact(m, t, dur, 0.7f, LILAC); ringFlash(m, t, 1.0f, LIGHT); }
            case CANNON -> { if (dur > 24) { impact(m, t, dur, 2.0f, CLEAR); ringFlash(m, t, 3.2f, LIGHT); ringDust(m, 0, 0, 3, t, 16, 18, DUST, 3); } else impact(m, t, dur, 0.9f, AQUA); rainbow(m, 0, 0, 0, t, 14, 2.6f * p); }
            case RESONANCE -> ring(m, t, dur, p);
            case GEODE -> open(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }
    // ------------------------------------------------------------------ Crystal Strike
    /** One long quartz spear, turning on its axis, two short brothers beside its root. */
    private static void strike(MagicMesh m, float t, float len) {
        float head = Math.min(len, 1.0f + 1.6f * t), at = 1 - smooth(head / 8), s = own(m, 0, 0) ? 0.35f + 0.65f * smooth(t / 3) : 1, y = -0.35f * at, z = 0.38f * at; if (head >= len) return;
        float L = 1.9f * s; gem(m, head - L, y, z, 1, 0, 0, L, 0.15f * s, 1, CLEAR); for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + t * 0.7f; gem(m, head - L, y + sin(a) * 0.14f * s, z + cos(a) * 0.14f * s, 1, sin(a) * 0.18f, cos(a) * 0.18f, 0.8f * s, 0.07f * s, 3 + i, i % 2 == 0 ? AQUA : LILAC); }
        beam(m, head - 3.6f, y, z, head - L, y, z, 0.01f, 0.13f * s, alpha(LIGHT, 0.6f)); glint(m, head - 0.1f, y, z, 0.55f * s, t % 6, 4); for (int i = 0; i < 6; i++) { float X = head - L - 0.4f * i; if (X < 0.9f) break; m.sprite(SPARK, true, X, y + 0.14f * sin(2.4f * i + t), z + 0.14f * cos(2.4f * i), 0.09f, t + i, alpha(HUE[i % 5], 0.9f - 0.13f * i)); }
    }
    /** One of five splinters: a thin double-pointed quartz with its own colour. */
    private static void shards(MagicMesh m, float t, float len) {
        float head = Math.min(len, 1.0f + 1.5f * t), at = 1 - smooth(head / 8), s = own(m, 0, 0) ? 0.35f + 0.65f * smooth(t / 3) : 1, y = -0.3f * at, z = 0.34f * at; if (head >= len) return;
        aim(1, 0, 0, t * 1.4f); body(6, FACET); ring(-0.85f * s, 0, 0); ring(-0.45f * s, 0.09f * s, 0.09f * s); tl = TABLE; ring(-0.2f * s, 0.08f * s, 0.08f * s); tl = FACET; ring(0.1f * s, 0, 0); done(m, head - 0.1f * s, y, z, 1, AQUA);
        beam(m, head - 2.2f, y, z, head - 0.8f * s, y, z, 0.01f, 0.07f * s, alpha(HUE[(int) (len * 7 + 3) % 5], 0.75f)); glint(m, head - 0.4f * s, y, z, 0.35f * s, t % 5, 3);
    }
    // ------------------------------------------------------------------ Prism Beam
    /** White light down a thread of small prisms; where it ends it splits into colours. */
    private static void beamShot(MagicMesh m, float t, float dur, float len) {
        float reach = len * ease(t / 2), k = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)), x0 = 0.9f; if (k < 0.03f || reach <= x0) return;
        beam(m, x0, -0.4f, 0.4f, reach, 0, 0, 0.05f * k, 0.22f * k, alpha(LIGHT, 0.75f)); beam(m, x0, -0.4f, 0.4f, reach, 0, 0, 0.02f * k, 0.07f * k, alpha(GLINT, 0.95f));
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float f = (i + 0.7f) / (n + 0.5f), x = x0 + (len - x0) * f; if (x > reach) break; float y = -0.4f * (1 - f), z = 0.4f * (1 - f), a = i * 2.4f + t * 0.3f; gem(m, x, y - 0.13f * k, z, 0.2f * cos(a), 1, 0.2f * sin(a), 0.26f * k, 0.07f * k, 1 + i, i % 2 == 0 ? AQUA : LILAC); }
        gem(m, reach, -0.3f * k, 0, 0, 1, 0, 0.6f * k, 0.18f * k, 20, CLEAR); for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + 1.2f; beam(m, reach, 0, 0, reach + 0.8f, sin(a) * 0.9f * k, cos(a) * 0.9f * k, 0.08f * k, 0.002f, alpha(HUE[i], 0.85f * k)); }
        glint(m, reach, 0, 0, 1.0f, t - 1, 8);
    }
    /** A small crystal flung to where the crust will grow or the cage close. */
    private static void seed(MagicMesh m, float t, float dur, float len) {
        float q = clamp(t / Math.max(3, dur * 0.7f)); if (q >= 1) return; float x = 0.9f + (len - 0.9f) * q, at = 1 - q, y = -0.35f * at + 0.4f * sin(PI * q), z = 0.35f * at, s = own(m, 0, 0) ? 0.4f + 0.6f * smooth(t / 3) : 1;
        gem(m, x - 0.25f * s, y, z, 1, 0.5f * cos(t * 0.8f), 0.5f * sin(t * 0.8f), 0.5f * s, 0.11f * s, 1, LILAC); glint(m, x, y, z, 0.4f * s, t % 5, 3); for (int i = 1; i < 5; i++) { float X = x - 0.35f * i; if (X < 0.9f) break; m.sprite(SPARK, true, X, y + 0.06f * sin(i + t), z + 0.06f * cos(i * 2), 0.08f, t + i, alpha(HUE[i], 0.8f - 0.16f * i)); }
    }
    // ------------------------------------------------------------------ Shatter Burst
    /** Crystal crusts over the foe from the inside out, holds a blink, then bursts. */
    private static void crust(MagicMesh m, float t, float dur, float p) {
        float grow = pop(t / 5), e = t - 8; if (e < 0) { for (int i = 0; i < 12; i++) { float u = 1 - 2 * (i + 0.5f) / 12, h = (float) Math.sqrt(1 - u * u), a = 2.4f * i; gem(m, 0, 0, 0, cos(a) * h, u, sin(a) * h, (0.8f + 0.4f * rnd(i, 1)) * grow * p, 0.18f * grow, 1 + i, i % 3 == 0 ? AQUA : i % 3 == 1 ? LILAC : CLEAR); } return; }
        flash(m, 0, 0, 0, 1.6f * p, e, 3, 0xD0E8FCFF); chips(m, 0, 0, 0, e, dur - 8, 26, 2.2f * p, 0.35f, 0.2f, 3, AQUA); chips(m, 0, 0, 0, e, dur - 8, 10, 1.4f * p, 0.5f, 0.14f, 13, LILAC); ringFlash(m, e, 2.4f * p, LIGHT); rainbow(m, 0, 0, 0, e, 10, 2.0f * p); ringDust(m, 0, 0, 1.8f, e, 12, 10, DUST, 4);
    }
    // ------------------------------------------------------------------ Crystal Cage
    /** Long prisms rise round the foe and lean in until their points meet overhead. */
    private static void cage(MagicMesh m, float t, float dur, float r) {
        float R = 0.55f * r, gone = 1 - smooth((t - dur + 7) / 6), e = t - dur + 7; if (e > 0) { chips(m, 0, 1.0f, 0, e, 12, 22, R * 1.4f, 0.25f, 0.2f, 3, AQUA); }
        if (gone < 0.05f) return; for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.39f, k = pop((t - 0.4f * i) / 4) * gone, lean = 0.20f + 0.24f * ease((t - 5) / 6), x = cos(a) * R, z = sin(a) * R; if (k < 0.02f || far(m, x, 1.3f, z) < 1.2f) continue; gem(m, x, G - 0.1f, z, -cos(a) * lean, 1, -sin(a) * lean, 2.7f * k, 0.13f, 1 + i, i % 2 == 0 ? AQUA : CLEAR); gem(m, x, G, z, cos(a) * 0.45f, 1, sin(a) * 0.45f, 0.7f * k, 0.10f, 20 + i, LILAC); }
        glint(m, 0, 2.5f, 0, 1.2f, t - 9, 8); scar(m, 0, 0, R * 1.2f, 0.5f * gone, 1, 0xFF103048); ringDust(m, 0, 0, R, t, 10, 10, DUST, 4);
    }
    // ------------------------------------------------------------------ Prism Step
    /** The path of the step: light bent in a zigzag between little prisms, a ghost outline where the foot left. */
    private static void step(MagicMesh m, float t, float dur, float len) {
        float k = 1 - smooth((t - 4) / (dur - 4)); if (k < 0.03f) return; int n = 5; float px = 0.6f, py = -0.8f, pz = 0;
        for (int i = 1; i <= n; i++) { float x = len * i / n, z = i == n ? 0 : (i % 2 == 0 ? -0.9f : 0.9f), y = -0.8f; beam(m, px, py, pz, x, y, z, 0.05f * k, 0.12f * k, alpha(LIGHT, 0.85f * k)); beam(m, px, py + 0.1f, pz, x, y + 0.1f, z, 0.01f, 0.04f * k, alpha(HUE[i % 5], k)); if (i < n) { float g = pop((t - i) / 2) * k; gem(m, x, -1.5f, z * 1.15f, 0.1f * (i % 2 * 2 - 1), 1, z * 0.1f, 1.3f * g, 0.14f * g, 1 + i, i % 2 == 0 ? AQUA : LILAC); gem(m, x + 0.2f, -1.5f, z * 1.3f, 0.3f, 1, z * 0.4f, 0.6f * g, 0.08f * g, 20 + i, CLEAR); glint(m, x, y, z, 0.6f * k, t - i, 7); } px = x; py = y; pz = z; }
        flash(m, len, -0.5f, 0, 0.8f, t - 3, 4, own(m, len, 0) ? 0x30D0F4FF : 0x90D0F4FF); chips(m, 0.8f, -0.6f, 0, t, dur, 8, 0.7f, 0.1f, 0.11f, 5, CLEAR);
    }
    // ------------------------------------------------------------------ Crystal Scope
    /** The canon helm: a band of crystal round the head, two telescopes over the eyes, a strap with a little mouthpiece. The caster sees only the rims at the edge of sight. */
    private static void scope(MagicMesh m, float t, float dur) {
        float g = pop(t / 6) * (1 - smooth((t - dur + 6) / 5)); if (g < 0.03f) return; boolean me = own(m, 0, 0); DENSE = 1.2f;
        if (!me) { for (int i = 0; i < 12; i++) { float a = TAU * i / 12; if (cos(a) > 0.9f) continue; aim(-sin(a), 0, cos(a), 0); box(m, cos(a) * 0.36f * g, 0.14f, sin(a) * 0.36f * g, 0.10f * g, 0.06f, 0.035f, i % 2 == 0 ? TABLE : FACET, 1 + i, AQUA); }
            gem(m, 0, 0.2f, 0, -0.1f, 1, 0, 0.55f * g, 0.14f * g, 20, LILAC); for (int s = -1; s <= 1; s += 2) { gem(m, -0.05f, 0.18f, s * 0.18f, -0.25f, 1, s * 0.5f, 0.36f * g, 0.08f * g, 22 + s, CLEAR); aim(1, 0, 0, 0); body(8, TABLE); ring(0.30f, 0.11f * g, 0.11f * g); ring(0.55f, 0.11f * g, 0.11f * g); tl = FACET; ring(0.56f, 0.14f * g, 0.14f * g); ring(0.72f, 0.14f * g, 0.14f * g); done(m, 0, 0.06f, s * 0.16f, 30 + s, DEEP); m.sprite(SOFT, true, 0.76f, 0.06f, s * 0.16f, 0.13f * g, 0, alpha(LIGHT, 0.9f)); glint(m, 0.77f, 0.06f, s * 0.16f, 0.4f, (t + 9 * s + 40) % 40, 8); }
            beam(m, 0, 0.0f, 0.34f, 0.34f, -0.24f, 0.08f, 0.02f, 0.02f, alpha(DEEP, 0.9f)); gem(m, 0.34f, -0.26f, 0.08f, 1, 0, -0.4f, 0.14f * g, 0.045f, 40, LILAC); }
        else if (t < 40) for (int s = -1; s <= 1; s += 2) glint(m, 1.0f, -0.3f, s * 0.8f, 0.14f, (t + 9 * s + 40) % 20, 10);
        DENSE = 0.7f; flash(m, 0.5f, 0.05f, 0, 0.5f, t - 3, 5, me ? 0x18D0F4FF : 0x90D0F4FF);
    }
    // ------------------------------------------------------------------ Crystal Armor
    private static final float[] AY = {0.35f, 0.35f, -0.05f, -0.45f, -0.45f, 0.75f, 0.75f, -0.75f}, AZ = {-0.40f, 0.40f, 0, -0.17f, 0.17f, -0.30f, 0.30f, 0};
    private static void armour(MagicMesh m, float t, float dur) {
        boolean me = own(m, 0, 0); float gone = 1 - smooth((t - dur + 6) / 5); ringFlash(m, t - 6, 1.6f, LIGHT); if (gone < 0.04f) return;
        for (int i = 0; i < 8; i++) { float k = ease((t - 0.5f * i) / 6), a = 2.4f * i + (1 - k) * 3, x = cos(a) * (1 - k) * 1.8f + (i == 2 ? 0.28f : 0), z = AZ[i] + sin(a) * (1 - k) * 1.8f, y = AY[i]; if (k <= 0 || me && (i >= 5 || i == 2) || me && far(m, x, y, z) < 0.9f) continue; boolean sh = i == 5 || i == 6; gem(m, x, y - 0.2f, z, 0, 1, sh ? z : 0, (sh ? 0.65f : 0.46f) * gone, (me ? 0.045f : 0.15f) * gone, 1 + i, i % 3 == 0 ? LILAC : AQUA); glint(m, x, y + 0.1f, z, 0.4f, t - 8 - i, 7); }
        for (int i = 0; i < 10; i++) { float a = TAU * i / 10 + t * 0.15f; m.sprite(SPARK, true, cos(a) * 0.75f, -0.6f + 1.3f * ((t * 0.06f + i * 0.1f) % 1), sin(a) * 0.75f, me ? 0.03f : 0.07f, t * 0.3f + i, alpha(HUE[i % 5], 0.85f * gone)); }
    }
    // ------------------------------------------------------------------ Crystal Garden
    /** Flower-like clusters of crystal sprout all over the ground, one after another, and close with a chime of glints. */
    private static void garden(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 10) / 9), e = t - dur + 10; scar(m, 0, 0, r * 0.9f, 0.35f * gone, 2, 0xFF103048); ringFlash(m, t, r, LIGHT);
        for (int i = 0, n = m.some(12, 8); i < n; i++) { float a = 2.4f * i, d = r * 0.92f * (float) Math.sqrt((i + 0.6f) / n), x = cos(a) * d, z = sin(a) * d, k = pop((t - 1.3f * i) / 5) * gone; if (k < 0.02f || far(m, x, 0.7f, z) < 1.8f) continue; int c = i % 3 == 0 ? AQUA : i % 3 == 1 ? LILAC : CLEAR;
            gem(m, x, G, z, 0.03f, 1, 0, (0.9f + 0.5f * rnd(i, 1)) * k, 0.13f * k, i * 7, c); for (int j = 0; j < 4; j++) { float b = TAU * j / 4 + i; gem(m, x, G, z, cos(b) * 0.9f, 0.75f, sin(b) * 0.9f, 0.55f * k, 0.09f * k, i * 7 + j + 1, j % 2 == 0 ? c : DEEP); } glint(m, x, G + 1.2f * k, z, 0.5f, (t + 17 * i) % 34, 7); if (e > 0) chips(m, x, G + 0.4f, z, e, 9, 3, 0.5f, 0.15f, 0.12f, i, c); }
    }
    // ------------------------------------------------------------------ Prism Dome
    /** A faceted dome of ribs and clear points round its foot; a ring of light climbs it; at the end it breaks. */
    private static void dome(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 10), gone = 1 - smooth((t - dur + 9) / 8), e = t - dur + 9; scar(m, 0, 0, r, 0.35f * gone, 1, 0xFF103048); boolean me = own(m, 0, 0);
        if (e > 0) for (int i = 0; i < 6; i++) { float a = TAU * i / 6; chips(m, cos(a) * r * 0.7f, G + r * 0.45f, sin(a) * r * 0.7f, e, 9, 8, r * 0.35f, 0.1f, 0.25f, 3 + i, i % 2 == 0 ? AQUA : LILAC); }
        if (gone < 0.05f) return; int n = 8;
        for (int i = 0; i < n; i++) { float a = TAU * i / n, c = cos(a), s = sin(a), px = c * r, py = G, pz = s * r; for (int j = 1; j <= 5; j++) { float b = PI / 2 * j / 5.4f, x = c * cos(b) * r, y = G + sin(b) * r, z = s * cos(b) * r; if (b / (PI / 2) > up) break; line(m, px, py, pz, x, y, z, 0.09f * gone, 0.09f * gone, PLAIN, PLAIN, PLAIN, PLAIN, alpha(j % 2 == 0 ? CLEAR : AQUA, 0.9f)); if (far(m, x, y, z) > 2 && j % 2 == 1) gem(m, x, y - 0.14f, z, x * 0.1f, 1, z * 0.1f, 0.28f * gone, 0.07f * gone, i * 5 + j, j % 2 == 0 ? LILAC : AQUA); px = x; py = y; pz = z; }
            gem(m, c * r, G - 0.1f, s * r, c * 0.25f, 1, s * 0.25f, 1.2f * pop((t - i * 0.5f) / 4) * gone, 0.18f, 60 + i, i % 2 == 0 ? CLEAR : LILAC); }
        for (int j = 0; j < 2; j++) { float q = ((t + 16 * j) % 32) / 32, b = q * 1.5f, o = cos(b) * r, y = G + sin(b) * r; if (up < 1) break; for (int i = 0; i <= 30; i++) { float a = TAU * i / 30, x = cos(a) * o, z = sin(a) * o; m.point(x, y, z, Math.min(0.08f, 0.01f * far(m, x, y, z)), alpha(LIGHT, 0.7f * (1 - q) * gone)); } m.ribbon(SOFT, true, 0, 0.5f); }
        gem(m, 0, G + r * 0.98f, 0, 0, 1, 0, 0.9f * up * gone, 0.22f * up, 90, CLEAR); glint(m, 0, G + r + 0.6f, 0, 1.4f, (t + 5) % 30, 9);
    }
    // ------------------------------------------------------------------ Grand Prism Cannon
    /** One great gem forms before the mage and fills with light (the charge); small ones circle it. */
    private static void charge(MagicMesh m, float t, float dur) {
        float g = pop(t / 8) * (1 - smooth((t - 18) / 5)), x = 2.6f, y = own(m, 0, 0) ? 1.35f : 1.9f; if (g < 0.03f) return; if (own(m, 0, 0)) g *= 0.65f;
        aim(1, 0, 0, t * 0.35f); body(8, FACET); ring(-0.55f * g, 0, 0); ring(-0.15f * g, 0.46f * g, 0.46f * g); tl = TABLE; ring(0.35f * g, 0.38f * g, 0.38f * g); tl = FACET; ring(0.9f * g, 0, 0); heat = 0; done(m, x, y, 0, 1, CLEAR);
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + t * 0.3f, R = 1.0f - 0.35f * smooth((t - 10) / 8); gem(m, x - 0.1f, y + sin(a) * R, cos(a) * R, 1, -sin(a) * 0.2f, -cos(a) * 0.2f, 0.55f * g, 0.10f * g, 3 + i, i % 2 == 0 ? AQUA : LILAC); beam(m, x, y + sin(a) * R, cos(a) * R, x + 0.6f, y, 0, 0.01f, 0.04f, alpha(HUE[i % 5], 0.8f * smooth(t / 12))); }
        m.sprite(SOFT, true, x, y, 0, 0.9f * g * smooth((t - 6) / 14), 0, alpha(LIGHT, 0.55f));
    }
    /** The wide beam: white heart, a pale sheath, colours at its skin, shards carried along. */
    private static void cannon(MagicMesh m, float t, float dur, float len) {
        float reach = len * ease(t / 3), k = (1 - smooth((t - dur * 0.6f) / (dur * 0.4f))), x0 = 1.2f; if (k < 0.03f || reach <= x0) return; float y = own(m, 0, 0) ? -0.75f : 0;
        beam(m, x0, y, 0, reach, y * 0.2f, 0, 0.35f * k, 1.0f * k, alpha(LIGHT, 0.5f)); beam(m, x0, y, 0, reach, y * 0.2f, 0, 0.16f * k, 0.45f * k, alpha(GLINT, 0.9f));
        for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + t * 0.4f; beam(m, x0, y + sin(a) * 0.3f * k, cos(a) * 0.3f * k, reach, sin(a) * 1.1f * k, cos(a) * 1.1f * k, 0.03f, 0.12f * k, alpha(HUE[i], 0.8f * k)); }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = (t * 0.11f + i / (float) n) % 1, x = x0 + (len - x0) * f; if (x > reach) continue; float a = 2.4f * i + t * 0.2f, R = (0.5f + 0.8f * f) * k; gem(m, x, y * (1 - f) + sin(a) * R, cos(a) * R, 1, 0, 0, 0.7f * k, 0.09f * k, 1 + i, i % 2 == 0 ? AQUA : CLEAR); }
        flash(m, x0, y, 0, 0.9f, t, 4, own(m, 0, 0) ? 0x40E0F8FF : 0xC0E0F8FF);
    }
    // ------------------------------------------------------------------ Crystal Resonance
    /** Tuning stones stand in a ring and hum: rings of glint roll out from the middle and each stone answers. */
    private static void resonance(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 9) / 8), R = Math.min(r, 10);
        for (int i = 0; i < 10; i++) { float a = TAU * i / 10, k = pop((t - 0.6f * i) / 5) * gone, x = cos(a) * R * 0.6f, z = sin(a) * R * 0.6f, y = 0.5f + 0.25f * sin(t * 0.25f + i); if (k < 0.02f || far(m, x, y + 0.6f, z) < 1.6f) continue; aim(0, 1, 0, t * 0.12f + i); body(6, FACET); ring(0, 0, 0); ring(0.45f, 0.30f * k, 0.30f * k); tl = TABLE; ring(1.5f * k, 0.25f * k, 0.25f * k); tl = FACET; ring(2.0f * k, 0, 0); done(m, x, y, z, 1 + i, i % 2 == 0 ? AQUA : LILAC); glint(m, x, y + 1.1f, z, 0.8f, (t + 3 * i) % 20, 7); beam(m, 0, 1.0f, 0, x, y + 0.7f, z, 0.005f, 0.035f, alpha(HUE[i % 5], 0.6f * k * (0.5f + 0.5f * sin(t * 0.5f + i)))); }
        for (int j = 0; j < 4; j++) { float q = (t - 8 * j) / 22; if (q <= 0 || q >= 1) continue; float o = 0.5f + R * ease(q); for (int i = 0; i <= 36; i++) { float a = TAU * i / 36, x = cos(a) * o, z = sin(a) * o; m.point(x, G + 0.6f, z, Math.min(0.12f, 0.012f * far(m, x, G + 0.6f, z)), alpha(j % 2 == 0 ? LIGHT : LILAC, 0.85f * (1 - q))); } m.ribbon(SOFT, true, 0, 0.5f); }
    }
    private static void ring(MagicMesh m, float t, float dur, float p) { ringFlash(m, t, 2.0f * p, LIGHT); ringFlash(m, t - 3, 1.4f * p, LILAC); rainbow(m, 0, 0.6f, 0, t, 12, 1.4f * p); }
    // ------------------------------------------------------------------ Refraction Veil
    /** Where the mage stood, a false self of thin standing prisms; it shimmers, splits into colours and is gone. */
    private static void veil(MagicMesh m, float t, float dur) {
        float g = pop(t / 4), k = 1 - smooth((t - dur * 0.5f) / (dur * 0.5f)); if (k < 0.03f) return;
        for (int i = 0; i < 9; i++) { float a = TAU * i / 9 + t * 0.05f, R = 0.45f + 0.5f * (1 - k), h = (1.0f + 0.7f * rnd(i, 2)) * g * k, x = cos(a) * R, z = sin(a) * R; if (far(m, x, 1, z) < 1.1f) continue; gem(m, x, G + 0.1f + 0.4f * rnd(i, 3) + 0.8f * (1 - k) * rnd(i, 4), z, 0.05f * cos(a), 1, 0.05f * sin(a), h, 0.075f, 1 + i, i % 3 == 0 ? LILAC : i % 3 == 1 ? AQUA : CLEAR); if (i % 2 == 0) m.streak(STREAK, true, x * 1.25f, G, z * 1.25f, 0, 2.0f * g, 0, 0.05f, 0, alpha(HUE[i % 5], 0.7f * k * (0.5f + 0.5f * sin(t * 0.9f + i)))); }
        ringFlash(m, t, 1.6f, LIGHT); glint(m, 0, 1.7f, 0, 1.0f, t - 4, 8);
    }
    // ------------------------------------------------------------------ Geode Trap
    /** A dull rock bud pushes up where the trap will spring, seams glowing. */
    private static void bud(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 8), gone = 1 - smooth((t - dur + 4) / 4); if (gone < 0.05f) return; float s = 0.8f * pop(t / 6) * gone, shake = t > dur - 10 ? 0.05f * sin(t * 3) : 0;
        up(0.3f); body(6, HOST); int c = crest; crest = 0; gloss = 0.2f; ring(-0.2f * s, 0.55f * s, 0.55f * s); ring(0.3f * s, 0.75f * s, 0.75f * s); ring(0.85f * s, 0.45f * s, 0.45f * s); ring(1.05f * s, 0, 0); done(m, shake, G - 0.5f * (1 - up), 0, 1, ROCKC); crest = c; gloss = 1;
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.3f; beam(m, shake + cos(a) * 0.7f * s, G + 0.3f * s, sin(a) * 0.7f * s, shake, G + 1.05f * s, 0, 0.02f, 0.02f, alpha(LILAC, smooth((t - 8) / 8) * gone)); }
        ringFlash(m, t, r * 0.8f, LILAC); ringDust(m, 0, 0, 1.2f, t, 10, 10, DUST, 3); pieces(m, 0, G, 0, t, 14, 8, 0.8f, 0.3f, 0.12f, 0, HOST, 6, ROCKC);
    }
    /** It cracks open: halves of rock fall away, a fist of violet points stands inside and stabs outward. */
    private static void open(MagicMesh m, float t, float dur, float p) {
        float grow = pop(t / 3), gone = 1 - smooth((t - dur + 7) / 6); G = -0.97f; flash(m, 0, -0.2f, 0, 1.2f, t, 3, 0xC8E0D0FF); ringFlash(m, t, 3.0f * p, LILAC); pieces(m, 0, G + 0.5f, 0, t, dur, 10, 1.8f * p, 0.35f, 0.28f, 2, HOST, 6, ROCKC);
        if (gone > 0.05f) for (int i = 0; i < 11; i++) { float u = i == 0 ? 1 : 0.15f + 0.8f * rnd(i, 1), h = (float) Math.sqrt(Math.max(0, 1 - u * u)), a = 2.4f * i; gem(m, 0, G, 0, cos(a) * h, u, sin(a) * h, (1.4f + 0.7f * rnd(i, 2)) * grow * gone * Math.max(0.8f, p), 0.18f * grow * gone, 1 + i, i % 3 == 0 ? CLEAR : LILAC); }
        rainbow(m, 0, 0.3f, 0, t, 10, 1.6f); ringDust(m, 0, 0, 2.0f, t, 12, 12, DUST, 4);
    }
    // ------------------------------------------------------------------ Crystal Tide
    /** A wave of crystal runs along the ground: rows of points rise in turn, the earlier ones already sinking. */
    private static void tide(MagicMesh m, float t, float dur) {
        for (int i = 0; i < 12; i++) { float born = 1.1f * i, age = t - born; if (age < 0) break; float k = pop(age / 3) * (1 - smooth((age - 12) / 8)), x = 1.4f + 1.3f * i, w = 0.7f + 0.11f * i; if (k < 0.04f) continue;
            for (int j = -1; j <= 1; j++) { float z = j * w * 0.9f + 0.2f * (rnd(i, j + 3) - 0.5f), h = (j == 0 ? 1.0f : 1.5f) * (0.55f + 0.07f * i) * (0.8f + 0.4f * rnd(i, j + 5)); if (far(m, x, 0.5f, z) < 1.8f) continue; gem(m, x, G - 0.1f, z, 0.55f, 1, j * 0.35f, h * k, 0.16f * k + 0.04f, i * 4 + j + 1, (i + j) % 3 == 0 ? LILAC : (i + j) % 3 == 1 ? CLEAR : AQUA); }
            dust(m, x + 0.4f, G + 0.2f, 0, 0.5f, i, DUST, 0.6f * k); if (i % 3 == 0) glint(m, x, G + 1.4f, 0, 0.6f, age, 8); }
    }
    // ------------------------------------------------------------------ Ultimate: Prism Cathedral
    /** Great pillars rise in a ring and bend into arches over the field (0..140); the light gathers in the keystone and falls three times at 150, 160, 170; then the cathedral rains down as glass. */
    private static void ultimate(MagicMesh m, float t, float dur, float r) {
        float e = t - 150, out = t - 186, H = 10.5f; ink = 0.045f;
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.3f, c = cos(a), s = sin(a), R = r * 0.86f, k = ease((t - 6 - 6 * i) / 40); if (k <= 0 || out > 0) continue; float x = c * R, z = s * R; if (far(m, x, 2, z) < 2) continue;
            gem(m, x, G - 0.3f, z, -c * 0.06f, 1, -s * 0.06f, 6.0f * k, 0.55f, 1 + i, i % 2 == 0 ? AQUA : CLEAR); for (int q = -1; q <= 1; q += 2) if (i % 2 == 0) gem(m, x - s * q * 0.7f, G - 0.1f, z + c * q * 0.7f, c * 0.3f, 1, s * 0.3f, 2.2f * k, 0.25f, 30 + i * 2 + q, LILAC);
            float arch = ease((t - 70 - 4 * i) / 30); if (arch > 0) { float px = x * 0.94f, py = G + 5.2f, pz = z * 0.94f; for (int j = 1; j <= 3; j++) { float q = j / 3.0f; if (q > arch) break; float rr = R * 0.94f * (1 - q), y = G + 5.2f + (H - 5.2f) * sin(q * PI / 2); float nx1 = c * rr, nz1 = s * rr, ux = nx1 - px, uy = y - py, uz = nz1 - pz, L = len(ux, uy, uz); if (far(m, nx1, y, nz1) > 2) gem(m, px, py, pz, ux, uy, uz, L * 1.12f, 0.36f - 0.07f * j, 50 + i * 6 + j, j % 2 == 0 ? CLEAR : AQUA); px = nx1; py = y; pz = nz1; } } }
        float key = pop((t - 110) / 20); if (out < 0 && key > 0) { up(t * 0.04f); body(8, FACET); ring(-1.6f * key, 0, 0); ring(0, 1.1f * key, 1.1f * key); tl = TABLE; ring(0.8f * key, 0.8f * key, 0.8f * key); ring(1.5f * key, 0, 0); done(m, 0, G + H, 0, 99, LILAC); m.sprite(SOFT, true, 0, G + H, 0, 2.6f * key, 0, alpha(LIGHT, 0.35f + 0.15f * sin(t * 0.4f))); rainbow(m, 0, G + H, 0, (t - 120) % 14, 12, 3.0f); }
        if (t < 150) m.sign(SOFT, true, 0, G + 0.03f, 0, 0, 1, 0, r * smooth(t / 40), 0, alpha(LIGHT, 0.10f + 0.10f * smooth((t - 110) / 30)));
        for (int k = 0; k < 3; k++) { float b = e - 10 * k; if (b < 0 || b > 16) continue; float q = b / 16, o = r * (k == 0 ? 0.3f : k == 1 ? 0.62f : 0.9f); for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.4f * k, x = cos(a) * o, z = sin(a) * o; beam(m, 0, G + H, 0, x, G, z, 0.3f * (1 - q), 0.5f * (1 - q), alpha(HUE[(i + k) % 5], 0.55f * (1 - q))); beam(m, 0, G + H, 0, x, G, z, 0.1f * (1 - q), 0.16f * (1 - q), alpha(GLINT, 1 - q)); gem(m, x, G - 0.1f, z, cos(a) * 0.3f, 1, sin(a) * 0.3f, 1.8f * pop(b / 3) * (1 - q * 0.6f), 0.24f, 200 + k * 10 + i, CLEAR); } ringFlash(m, b, o * 1.15f, LIGHT); ringDust(m, 0, 0, o, b, 16, 14, DUST, 60 + k); }
        if (e >= 0) scar(m, 0, 0, r * 0.9f, 0.55f * (1 - smooth((t - dur + 12) / 11)), 2, 0xFF103048);
        if (out >= 0) { for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.3f; chips(m, cos(a) * r * 0.82f, G + 3.0f, sin(a) * r * 0.82f, out, dur - 186, 6, r * 0.22f, 0.15f, 0.55f, 3 + i, i % 2 == 0 ? AQUA : CLEAR); chips(m, cos(a) * r * 0.4f, G + 8.5f, sin(a) * r * 0.4f, out, dur - 186, 3, r * 0.2f, 0.0f, 0.4f, 23 + i, LILAC); } chips(m, 0, G + H, 0, out, dur - 186, 20, r * 0.4f, 0.1f, 0.6f, 43, CLEAR); }
    }
}
