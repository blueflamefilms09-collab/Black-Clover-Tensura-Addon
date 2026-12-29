package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Corundum Magic: ruby and sapphire, hard and heavy. Cut six-sided gems with bright edges; raw lavender stone under them; they shatter into chips. */
final class CorundumSpells extends MagicArt {
    private static final String[] PAGES = {"corundum_strike", "ruby_shards", "sapphire_lance", "corundum_fracture", "hard_blast", "corundum_rush", "gem_wall", "gem_armour", "corundum_bastion", "ideal_closer", "star_corundum", "ideal_closer_fist", "ruby_flare", "sapphire_salve", "gem_plate_armour", "ultimate_corundum"};
    private static final int STRIKE = 0, SHARDS = 1, LANCE = 2, FRACTURE = 3, BLAST = 4, RUSH = 5, WALL = 6, ARMOUR = 7, BASTION = 8, CLOSER = 9, STAR = 10, FIST = 11, FLARE = 12, SALVE = 13, PLATE_ARMOUR = 14, ULTIMATE = 15;
    @Override String[] pages() { return PAGES; }
    @Override boolean turns(int spell) { return spell == CLOSER || spell == ARMOUR || spell == PLATE_ARMOUR; }
    @Override float blow(int spell, float dur) { return switch (spell) { case FIST -> dur == 40 ? 2 : -1; case STAR -> -1; case ULTIMATE -> dur > 160 ? 130 : -1; default -> -1; }; }
    static float dark(float t, float hit, float most) { float e = t - hit; return e < 0 || e > 8 ? 0 : most * smooth(e / 1.2f) * (1 - smooth((e - 2.5f) / 5.5f)); }
    static final int RUBY = 0xFFF03458, DEEPR = 0xFFA81034, PINK = 0xFFFF8AA0, SAPPHIRE = 0xFF3C74F0, DEEPS = 0xFF1C38A0, SKY = 0xFF8CB8FF, LAVENDER = 0xFFB486C8, ROCKC = 0xFFB0A0A8, DUST = 0xB0B89AA8, GLINT = 0xFFFFF0F6;
    static final int FACET = 0, TABLE = 1, STARS = 2, HOST = 3;
    // ------------------------------------------------------------------ small things
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int WHITE = 0xFFFFFFFF;
    static final int KIT = picture("magic_kit_corundum");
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
    private static void cool(float ground) { G = ground; gloss = 0.9f; heat = 0; jag = 0; ink = 0.022f; line = 0xFF2A0414; crest = GLINT; DENSE = 0.7f; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        cool(-1.5f);
        switch (spell) {
            case STRIKE -> strike(m, t, len);
            case SHARDS -> shards(m, t, len);
            case LANCE -> lance(m, t, dur, len);
            case FRACTURE -> wedge(m, t, len);
            case RUSH -> { G = -0.98f; int q = m.quads(); rush(m, t, dur, len); OwnEye.ahead(m, q, len, 1.6f); }
            case FIST -> drive(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        cool(0.03f);
        switch (spell) {
            case BLAST -> blast(m, t, dur, r);
            case WALL -> wall(m, t, dur);
            case CLOSER -> closer(m, t, dur);
            case ARMOUR -> { G = -0.97f; facets(m, t, dur); }
            case BASTION -> bastion(m, t, dur, r);
            case STAR -> star(m, t, dur, r);
            case FIST -> shock(m, t, dur, r);
            case FLARE -> flare(m, t, dur, r);
            case SALVE -> salve(m, t, dur, r);
            case ULTIMATE -> ultimate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        cool(-0.97f);
        switch (spell) {
            case STRIKE -> impact(m, t, dur, 1.3f, RUBY);
            case SHARDS -> impact(m, t, dur, 1.0f, RUBY);
            case FRACTURE -> crack(m, t, dur, p);
            case BASTION -> pulse(m, t, dur, p);
            case CLOSER -> { if (dur >= 30) gather(m, t, dur, 1.4f, LAVENDER); else impact(m, t, dur, 0.8f, RUBY); }
            case FIST -> { if (dur == 40) punch(m, t, dur); else gather(m, t, dur, 0.9f, p > 0 ? RUBY : SAPPHIRE); }
            case PLATE_ARMOUR -> plate(m, t, dur);
            default -> { return false; }
        }
        return true;
    }
    // ------------------------------------------------------------------ parts
    /** A cut six-sided crystal from base b along (ux,uy,uz): waist, table, point. */
    static void gem(MagicMesh m, float bx, float by, float bz, float ux, float uy, float uz, float L, float w, int id, int tint) {
        if (L < 0.03f || w < 0.004f) return; aim(ux, uy, uz, id * 0.7f); body(6, FACET); ring(0, 0, 0); ring(L * 0.16f, w, w); tl = TABLE; ring(L * 0.68f, w * 0.92f, w * 0.92f); tl = FACET; ring(L, 0, 0); done(m, bx, by, bz, id, tint);
    }
    /** A cluster of gems standing on a point, deep ones low, a tall bright one in the middle. */
    static void cluster(MagicMesh m, float x, float y, float z, float s, int n, int id, int tint, int low) {
        gem(m, x, y, z, 0.06f, 1, 0.04f, s, s * 0.17f, id, tint); for (int i = 0; i < n; i++) { float a = 2.4f * i + id, o = 0.5f + 0.4f * rnd(i, id); gem(m, x + cos(a) * s * 0.16f, y, z + sin(a) * s * 0.16f, cos(a) * o, 1, sin(a) * o, s * (0.4f + 0.3f * rnd(i, 3)), s * 0.11f, id + 1 + i, i % 2 == 0 ? low : tint); }
    }
    static void glint(MagicMesh m, float x, float y, float z, float s, float e, float life) { if (e < 0 || e > life) return; float k = sin(PI * e / life), r = s * k; m.streak(STREAK, true, x - r, y, z, 2 * r, 0, 0, 0.02f * s + 0.01f, 0, alpha(GLINT, k)); m.streak(STREAK, true, x, y - r, z, 0, 2 * r, 0, 0.02f * s + 0.01f, 0, alpha(GLINT, k)); m.sprite(SOFT, true, x, y, z, r * 0.5f, 0, alpha(GLINT, 0.6f * k)); }
    static void chips(MagicMesh m, float x, float y, float z, float e, float stay, int many, float wide, float up, float size, int salt, int tint) { float c = crest; pieces(m, x, y, z, e, stay, many, wide, up, size, 1, FACET, salt, tint); }
    static void ringFlash(MagicMesh m, float t, float r, int c) { float q = t / 12; if (q < 0 || q >= 1) return; float o = 0.3f + r * ease(q); for (int i = 0; i <= 30; i++) { float a = TAU * i / 30, x = cos(a) * o, z = sin(a) * o; m.point(x, G + 0.3f, z, Math.min(0.16f, 0.016f * far(m, x, G + 0.3f, z)), alpha(c, 0.85f * (1 - q))); } m.ribbon(SOFT, true, 0, 0.5f); }
    private static void impact(MagicMesh m, float t, float dur, float s, int tint) {
        flash(m, 0, 0, 0, 0.8f * s, t, 3, 0xC0FFB0C0); glint(m, 0, 0.1f, 0, 1.2f * s, t, 7); chips(m, 0, 0, 0, t, dur, 12, 1.1f * s, 0.3f, 0.14f * s, 7, tint);
        float grow = pop(t / 2.5f) * (1 - smooth((t - dur * 0.6f) / (dur * 0.4f))); if (grow > 0.03f) for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.4f; gem(m, 0, 0, 0, cos(a) * 0.8f, (i % 3 - 1) * 0.7f + 0.2f, sin(a), (0.5f + 0.3f * rnd(i, 2)) * s * grow, 0.10f * s * grow, 30 + i, i % 2 == 0 ? tint : DEEPR); }
        ringDust(m, 0, 0, 1.1f * s, t, 10, 8, DUST, 3);
    }
    // ------------------------------------------------------------------ Corundum Strike
    /** One big rough ruby, spinning on its long axis, raw lavender stone still round its foot. */
    private static void strike(MagicMesh m, float t, float len) {
        float head = Math.min(len, 1.0f + 1.6f * t), at = 1 - smooth(head / 6), s = own(m, 0, 0) ? 0.35f + 0.65f * smooth(t / 3) : 1, y = -0.2f * at, z = 0.28f * at; if (head >= len) return;
        aim(1, 0, 0, t * 0.6f); float L = 1.15f * s; gem(m, head - L, y, z, 1, 0.03f * sin(t), 0, L, 0.24f * s, 1, RUBY); for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.6f; gem(m, head - L * 0.9f, y + sin(a) * 0.12f * s, z + cos(a) * 0.12f * s, 0.8f, sin(a) * 0.55f, cos(a) * 0.55f, 0.5f * s, 0.10f * s, 3 + i, i % 2 == 0 ? LAVENDER : DEEPR); }
        beam(m, head - 3.0f, y, z, head - L, y, z, 0.01f, 0.16f * s, alpha(PINK, 0.55f)); glint(m, head - 0.3f, y + 0.22f * s, z, 0.5f * s, t % 6, 4);
        for (int i = 0; i < 7; i++) { float X = head - L - 0.45f * i; if (X < 0.9f) break; m.sprite(SPARK, true, X, y + 0.14f * sin(2.4f * i + t), z + 0.14f * cos(2.4f * i), 0.09f, t + i, alpha(PINK, 0.85f - 0.11f * i)); }
    }
    // ------------------------------------------------------------------ Ruby Shards
    /** One of three: a slim red dagger of ruby with two barbs, ember-hot at the point. */
    private static void shards(MagicMesh m, float t, float len) {
        float head = Math.min(len, 1.0f + 1.7f * t), at = 1 - smooth(head / 6), s = own(m, 0, 0) ? 0.35f + 0.65f * smooth(t / 3) : 1, y = -0.22f * at, z = 0.30f * at; if (head >= len) return;
        aim(1, 0, 0, t); gem(m, head - 0.95f * s, y, z, 1, 0, 0, 0.95f * s, 0.12f * s, 1, RUBY); for (int k = -1; k <= 1; k += 2) gem(m, head - 0.62f * s, y, z, -0.55f, k * 0.45f * cos(t), k * 0.45f * sin(t), 0.42f * s, 0.07f * s, 3 + k, DEEPR);
        m.sprite(FLAME, true, head, y, z, 0.16f * s, t * 0.5f, 0xC0FF7040); beam(m, head - 2.6f, y, z, head - 0.8f * s, y, z, 0.01f, 0.10f * s, alpha(0xFFFF5030, 0.7f));
        for (int i = 0; i < 6; i++) { float X = head - 1.0f - 0.4f * i; if (X < 0.9f) break; m.sprite(SPARK, true, X, y + 0.12f * sin(2.4f * i + t), z + 0.12f * cos(2.4f * i + t), 0.08f, t + i, alpha(0xFFFF8040, 0.85f - 0.13f * i)); }
    }
    // ------------------------------------------------------------------ Sapphire Lance
    /** A lance of sapphire that grows from the hand to the far end at once, holds, then breaks into its lengths. */
    private static void lance(MagicMesh m, float t, float dur, float len) {
        float reach = len * ease(t / 3), e = t - dur * 0.55f, x0 = 1.0f; if (e < 0) {
            int n = 7; float seg = (len - x0) / n; for (int i = 0; i < n; i++) { float a = x0 + i * seg; if (a > reach) break; float k = (1 - 0.3f * i / n) * (own(m, 0, 0) ? 0.35f + 0.65f * smooth(a / 6) : 1), at = 1 - smooth(a / 10); float L = Math.min(seg * 1.35f, reach - a + 0.3f); gem(m, a - 0.2f, -0.45f * at, 0.5f * at, 1, 0.02f * at, -0.02f * at, L, 0.12f * k, 2 + i, i % 2 == 0 ? SAPPHIRE : SKY); if (i % 2 == 0) for (int s = -1; s <= 1; s += 2) gem(m, a + 0.2f, -0.45f * at, 0.5f * at, 0.7f, s * 0.6f, s * 0.35f, 0.38f * k, 0.06f, 20 + i + s, DEEPS); }
            gem(m, reach - 0.3f, 0, 0, 1, 0, 0, 1.2f, 0.26f, 1, SAPPHIRE); glint(m, reach, 0, 0, 1.0f, t - 2, 6); beam(m, x0, -0.45f, 0.5f, reach, 0, 0, 0.03f, 0.05f, alpha(SKY, 0.6f));
        } else { float stay = dur - dur * 0.55f; for (int i = 0; i < 7; i++) chips(m, x0 + (len - x0) * (i + 0.5f) / 7, -0.1f, 0.05f, e, stay, 4, 0.5f, 0.1f, 0.13f, 7 + i, i % 2 == 0 ? SAPPHIRE : SKY); }
        flash(m, len, 0, 0, 0.9f, t - 3, 4, 0xC0A0C8FF); for (int i = 0; i < 6; i++) { float a = TAU * i / 6; if (t > 3 && t < 11) gem(m, len, 0, 0, -0.2f, sin(a), cos(a), 0.9f * pop((t - 3) / 2) * (1 - smooth((t - 8) / 3)), 0.09f, 40 + i, SKY); }
    }
    // ------------------------------------------------------------------ Corundum Fracture
    /** A squat dense wedge of stone and gem that bores ahead. */
    private static void wedge(MagicMesh m, float t, float len) {
        float head = Math.min(len, 1.2f + 1.5f * t), at = 1 - smooth(head / 6), s = own(m, 0, 0) ? 0.35f + 0.65f * smooth(t / 3) : 1, y = -0.25f * at, z = 0.30f * at; if (head >= len) return;
        aim(1, 0, 0, t * 0.9f); body(4, HOST); ring(-0.7f * s, 0.14f * s, 0.14f * s); ring(-0.45f * s, 0.36f * s, 0.36f * s); tl = FACET; ring(0.25f * s, 0, 0); done(m, head - 0.25f * s, y, z, 1, LAVENDER);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.9f; gem(m, head - 0.6f * s, y + sin(a) * 0.2f * s, z + cos(a) * 0.2f * s, 0.55f, sin(a), cos(a), 0.55f * s, 0.11f * s, 3 + i, i % 2 == 0 ? RUBY : SAPPHIRE); }
        for (int i = 0; i < 6; i++) { float X = head - 0.8f - 0.5f * i; if (X < 0.9f) break; chips(m, X, y, z, 2 + i, 12, 1, 0.3f, 0.05f, 0.10f * s, 40 + i, LAVENDER); }
    }
    /** Where it breaks: cracks of light run through a splitting block of gem. */
    private static void crack(MagicMesh m, float t, float dur, float p) {
        float k = ease(t / 3), gone = 1 - smooth((t - dur + 6) / 6); flash(m, 0, 0, 0, 1.0f, t, 3, 0xC8FFC0D8); ringFlash(m, t, 1.6f, PINK); if (gone < 0.04f) return;
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.3f, u = (i % 2 == 0 ? 0.55f : -0.35f), d = 0.15f + 0.55f * k; gem(m, cos(a) * d, u * d, sin(a) * d, cos(a), u, sin(a), 0.55f * gone, 0.19f * gone, 1 + i, i % 3 == 0 ? LAVENDER : i % 3 == 1 ? RUBY : SAPPHIRE); beam(m, 0, 0, 0, cos(a) * (d + 0.3f), u * d, sin(a) * (d + 0.3f), 0.05f, 0.005f, alpha(GLINT, 0.9f * (1 - smooth((t - 4) / 8)))); }
        chips(m, 0, 0, 0, t - 3, dur - 3, 14, 1.3f, 0.3f, 0.11f, 9, LAVENDER); ringDust(m, 0, 0, 1.3f, t, 12, 10, DUST, 4);
    }
    // ------------------------------------------------------------------ Hard Blast
    /** Six-sided columns of gem burst out of the ground in two rings, outward leaning, then crumble. */
    private static void blast(MagicMesh m, float t, float dur, float r) {
        float R = r * 1.0f, gone = 1 - smooth((t - dur + 9) / 8), e = t - dur + 9; flash(m, 0, 0.9f, 0, 1.2f, t, 3, 0xA0FFC0D0); ringFlash(m, t, R * 1.1f, PINK); ringDust(m, 0, 0, R, t, dur * 0.6f, 22, DUST, 4); scar(m, 0, 0, R, 0.7f * gone, 2, 0xFF2A0C14);
        for (int ring = 0; ring < 2; ring++) { int n = ring == 0 ? 8 : 12; float d = R * (ring == 0 ? 0.42f : 0.82f), k = pop((t - 1 - 2.5f * ring) / 3); if (k <= 0) continue; for (int i = 0; i < n; i++) { float a = TAU * (i + 0.5f * ring) / n, x = cos(a) * d, z = sin(a) * d, h = (ring == 0 ? 1.0f : 1.9f) * (0.75f + 0.5f * rnd(i, ring)) * k * (0.3f + 0.7f * gone); if (far(m, x, 0.8f, z) < 1.6f) continue; gem(m, x, G - 0.15f, z, cos(a) * 0.55f, 1, sin(a) * 0.55f, h * 1.35f, 0.20f + 0.05f * ring, ring * 20 + i, i % 3 == 0 ? SAPPHIRE : i % 3 == 1 ? RUBY : LAVENDER); if (i % 3 == 0) glint(m, x * 1.2f, G + h, z * 1.2f, 0.6f, t - 5 - i, 6); } }
        pieces(m, 0, G + 0.1f, 0, t, 24, 14, R * 0.7f, 0.5f, 0.16f, 0, HOST, 5, ROCKC); if (e > 0) chips(m, 0, G + 0.8f, 0, e, 9, 20, R * 0.6f, 0.2f, 0.2f, 11, RUBY);
    }
    // ------------------------------------------------------------------ Corundum Rush
    /** A charge: a wedge of gem in front of the runner, and behind them gems sprouting in their footsteps. */
    private static void rush(MagicMesh m, float t, float dur, float len) {
        float x = len * ease(t / 6), gone = 1 - smooth((t - dur * 0.5f) / (dur * 0.5f));
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float d = len * (i + 0.3f) / n; if (x < d) break; float born = t - 6 * d / len; for (int s = -1; s <= 1; s += 2) gem(m, d, -1.5f, s * (0.55f + 0.25f * rnd(i, 4 + s)), 0.45f, 1, s * 0.5f, (0.5f + 0.45f * rnd(i, 2 + s)) * pop(born / 2) * gone, 0.11f * gone, i * 3 + s, i % 3 == 0 ? SAPPHIRE : RUBY); dust(m, d, -1.2f, 0, 0.6f, i, DUST, 0.5f * gone); }
        for (int s = -1; s <= 1; s += 2) { beam(m, 0.5f, -0.6f, s * 0.7f, x, -0.6f, s * 0.5f, 0.01f, 0.13f, alpha(PINK, 0.7f * gone)); if (gone > 0.05f) for (int i = 0; i < 3; i++) gem(m, x + 0.4f - 0.55f * i, -0.9f + 0.1f * i, s * (0.35f + 0.28f * i), 0.9f, 0.25f, s * 0.35f, 1.0f * gone, 0.14f * gone, 40 + i + s * 5, i == 1 ? SAPPHIRE : RUBY); }
        glint(m, x + 0.8f, -0.7f, 0, 0.8f, t - 5, 7); chips(m, x, -0.7f, 0, t - 6, dur - 6, 12, 1.2f, 0.3f, 0.12f, 6, RUBY);
    }
    // ------------------------------------------------------------------ Gem Wall
    /** Prismatic columns rise one beside another across the way, raw stone at the foot. */
    private static void wall(MagicMesh m, float t, float dur) {
        float gone = 1 - smooth((t - dur + 10) / 9), e = t - dur + 10; DENSE = 1.0f;
        for (int i = 0; i < 7; i++) { float z = -2.1f + 0.7f * i, k = pop((t - Math.abs(i - 3) * 0.9f) / 3) * gone, h = (3.1f + 0.5f * rnd(i, 7) - 0.12f * Math.abs(i - 3)) * k; if (h < 0.05f) continue; int c = i % 3 == 0 ? RUBY : i % 3 == 1 ? DEEPR : SAPPHIRE; gem(m, 0, -0.5f * k, z, 0, 1, (i - 3) * 0.02f, h + 0.5f, 0.40f, 1 + i, c); gem(m, 0.35f * (i % 2 * 2 - 1), 0, z + 0.3f, 0.3f * (i % 2 * 2 - 1), 1, 0.1f, h * 0.45f, 0.17f, 20 + i, LAVENDER); if (i % 2 == 0) glint(m, 0.45f, h * 0.7f, z, 0.6f, t - 6 - i * 1.5f, 7); }
        DENSE = 0.7f; ringDust(m, 0, 0, 2.6f, t, 14, 14, DUST, 3); pieces(m, 0, 0.1f, 0, t, 20, 10, 1.6f, 0.4f, 0.16f, 0, HOST, 4, ROCKC); if (e > 0) for (int i = 0; i < 4; i++) chips(m, 0, 1.0f, -1.6f + 1.1f * i, e, 10, 7, 0.7f, 0.15f, 0.2f, 9 + i, i % 2 == 0 ? RUBY : SAPPHIRE);
    }
    // ------------------------------------------------------------------ Gem Armour
    /** Plates of cut gem fly in to the skin, set with a flash, and twinkle before they sink in. */
    private static final float[] PY_A = {0.35f, 0.35f, -0.05f, -0.45f, -0.45f, 0.75f, 0.75f, -0.75f}, PZ_A = {-0.38f, 0.38f, 0, -0.16f, 0.16f, -0.22f, 0.22f, 0};
    private static void facets(MagicMesh m, float t, float dur) {
        boolean me = own(m, 0, 0); float gone = 1 - smooth((t - 22) / 6); ringFlash(m, t - 6, 1.5f, PINK); if (gone < 0.04f) return;
        for (int i = 0; i < 8; i++) { float k = ease((t - 0.5f * i) / 6), a = 2.4f * i + (1 - k) * 3, d = 0.30f + (1 - k) * 1.8f, x = cos(a) * (1 - k) * 1.8f + (i == 2 ? 0.28f : 0.0f), z = PZ_A[i] + sin(a) * (1 - k) * 1.8f, y = PY_A[i]; if (k <= 0 || me && (i >= 5 || i == 2) || me && far(m, x, y, z) < 0.9f) continue; aim(0, 1, 0, a); gem(m, x, y - 0.18f, z, 0, 1, 0, 0.36f * gone, (me ? 0.05f : 0.12f) * gone, 1 + i, i % 3 == 0 ? SAPPHIRE : RUBY); glint(m, x, y + 0.1f, z, 0.35f, t - 8 - i, 7); }
        for (int i = 0; i < 10; i++) { float a = TAU * i / 10 + t * 0.15f, R = 0.7f; m.sprite(SPARK, true, cos(a) * R, -0.6f + 1.3f * ((t * 0.06f + i * 0.1f) % 1), sin(a) * R, me ? 0.03f : 0.07f, t * 0.3f + i, alpha(PINK, 0.85f * gone)); }
    }
    private static void plate(MagicMesh m, float t, float dur) { facets(m, t, dur); flash(m, 0.3f, 0, 0, 0.8f, t - 6, 4, own(m, 0, 0) ? 0x30FFB0C8 : 0x90FFB0C8); chips(m, 0, 0.2f, 0, t - 22, dur - 22, 10, 0.9f, 0.2f, 0.08f, 3, SAPPHIRE); ringDust(m, 0, 0, 1.2f, t, 10, 10, DUST, 3); }
    // ------------------------------------------------------------------ Corundum Bastion
    /** A low crown of gem pillars stands round the ground; inside them small ruby teeth. */
    private static void bastion(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 12) / 11), e = t - dur + 12; scar(m, 0, 0, r * 0.95f, 0.5f * gone, 2, 0xFF2A0C14); ringDust(m, 0, 0, r, t, 16, 22, DUST, 3);
        for (int i = 0; i < 12; i++) { float a = TAU * i / 12, k = pop((t - 0.5f * i) / 3) * gone, x = cos(a) * r, z = sin(a) * r, h = (i % 2 == 0 ? 1.9f : 1.2f) * k; if (h < 0.05f || far(m, x, 1, z) < 1.5f) continue; int c = i % 4 == 0 ? RUBY : i % 4 == 2 ? SAPPHIRE : LAVENDER; gem(m, x, G - 0.1f, z, -cos(a) * 0.12f, 1, -sin(a) * 0.12f, h * 1.15f, 0.26f, 1 + i, c); for (int s = -1; s <= 1; s += 2) gem(m, x - sin(a) * 0.3f * s, G, z + cos(a) * 0.3f * s, cos(a) * 0.35f - sin(a) * 0.3f * s, 1, sin(a) * 0.35f + cos(a) * 0.3f * s, h * 0.55f, 0.13f, 20 + i * 2 + s, DEEPR); if (i % 3 == 0) glint(m, x, G + h, z, 0.6f, (t + 11 * i) % 40, 7); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = 2.4f * i, q = (t * 0.02f + rnd(i, 2)) % 1, d = r * 0.85f * (float) Math.sqrt(rnd(i, 5)); m.sprite(SPARK, true, cos(a) * d, G + 0.1f + 1.6f * q, sin(a) * d, 0.10f * (1 - q), i + t * 0.1f, alpha(PINK, 0.85f * gone * (1 - q))); }
        if (e > 0) for (int i = 0; i < 4; i++) { float a = TAU * i / 4; chips(m, cos(a) * r, G + 0.6f, sin(a) * r, e, 12, 7, 0.8f, 0.2f, 0.18f, 9 + i, i % 2 == 0 ? RUBY : SAPPHIRE); }
    }
    private static void pulse(MagicMesh m, float t, float dur, float p) { G = -0.97f; float r = 4 * p; ringFlash(m, t, r, PINK); ringDust(m, 0, 0, r, t, 14, 16, DUST, 4); for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.5f, k = pop(t / 3) * (1 - smooth((t - 9) / 8)); gem(m, cos(a) * r * 0.5f, G, sin(a) * r * 0.5f, cos(a) * 0.3f, 1, sin(a) * 0.3f, 1.1f * k, 0.14f * k, 30 + i, i % 2 == 0 ? RUBY : DEEPR); } }
    // ------------------------------------------------------------------ Ideal Closer
    /** The canon suit: the caster stands inside a greater body of corundum with its own legs, arms and a Y-shaped opening for eyes and mouth. In the caster's own view only the arms. */
    static void suit(MagicMesh m, float grow, float step, float punch, float gone) {
        boolean me = own(m, 0, 0); DENSE = 1.0f; float g = gone; int A = 0xFFE87898, B = DEEPR;
        for (int s = -1; s <= 1; s += 2) { float a = step * s * 0.25f;
            if (grow > 0.02f) { block(m, a * 0.5f + 0.12f, 0.22f, s * 0.52f, 0.34f * g, 0.22f * g, 0.27f * g, B, 1 + s); block(m, a * 0.25f, 0.72f, s * 0.52f, 0.24f * g, 0.34f * g * clamp(grow * 5), 0.22f * g, A, 4 + s); gem(m, a * 0.25f + 0.2f, 0.7f, s * 0.52f, 0.8f, 0.6f, s * 0.2f, 0.45f * g * clamp(grow * 3), 0.11f, 7 + s, RUBY); }
            if (grow > 0.55f && !me) { block(m, -0.05f, 2.45f, s * 0.95f, 0.36f * g, 0.32f * g, 0.34f * g, A, 20 + s); for (int k = 0; k < 3; k++) gem(m, -0.05f, 2.6f, s * 1.0f, -0.2f + 0.2f * k, 1, s * (0.25f + 0.3f * k), (0.55f - 0.12f * k) * g, 0.12f, 30 + k + s * 5, k == 1 ? SAPPHIRE : RUBY); }
            if (grow > 0.7f) { float fx = punch * (s > 0 ? 1 : 0), up = me ? 0.55f : 0; float ax = 0.15f + fx * 0.6f, wide = me ? 1.35f : 1.22f;
                if (!me) block(m, ax * 0.4f, 1.95f, s * (wide - 0.05f), 0.22f * g, 0.36f * g, 0.22f * g, B, 40 + s);
                block(m, ax + (me ? 0.75f : 0), 1.30f + fx * 0.55f - up, s * wide, 0.34f * g, 0.34f * g, 0.27f * g, A, 43 + s); block(m, ax + 0.42f + (me ? 0.75f : 0) + fx * 0.35f, 1.20f + fx * 0.7f - up, s * wide, 0.26f * g, 0.31f * g, 0.30f * g, B, 46 + s);
                for (int k = -1; k <= 1; k++) gem(m, ax + 0.6f + (me ? 0.75f : 0) + fx * 0.35f, 1.20f + fx * 0.7f - up + k * 0.18f, s * wide, 1, k * 0.15f, 0, 0.42f * g, 0.10f, 50 + k + s * 4, RUBY); gem(m, ax + (me ? 0.75f : 0), 1.55f - up + fx * 0.5f, s * wide, -0.3f, 1, s * 0.3f, 0.45f * g, 0.11f, 60 + s, SAPPHIRE); } }
        if (grow > 0.3f && !me) block(m, -0.05f, 1.28f, 0, 0.34f * g, 0.24f * g, 0.52f * g, B, 10);
        if (grow > 0.45f && !me) { block(m, -0.42f, 2.05f, 0, 0.20f * g, 0.55f * g, 0.70f * g, A, 11); for (int k = -1; k <= 1; k += 2) { block(m, 0.34f, 2.18f, k * 0.45f, 0.10f * g, 0.34f * g, 0.25f * g, A, 12 + k); } gem(m, 0.46f, 1.6f, 0, 0.12f, 1, 0, 0.75f * g, 0.20f * g, 15, RUBY); }
        if (grow > 0.85f && !me) { // head, open in a Y over the caster's own face
            float hy = 3.12f; block(m, 0.06f, hy - 0.02f, 0, 0.14f * g, 0.34f * g, 0.34f * g, 0xFF2A0A14, 90); for (int k = -1; k <= 1; k += 2) { block(m, 0.22f, hy + 0.08f, k * 0.36f, 0.20f * g, 0.36f * g, 0.13f * g, A, 70 + k); block(m, 0.22f, hy - 0.22f, k * 0.17f, 0.20f * g, 0.14f * g, 0.08f * g, B, 73 + k); } block(m, -0.22f, hy + 0.08f, 0, 0.22f * g, 0.38f * g, 0.46f * g, A, 76); block(m, 0.12f, hy + 0.42f, 0, 0.30f * g, 0.09f * g, 0.46f * g, B, 77); for (int k = -2; k <= 2; k++) gem(m, 0, hy + 0.45f, k * 0.17f, -0.15f, 1, k * 0.22f, (0.7f - 0.14f * Math.abs(k)) * g, 0.09f, 80 + k, RUBY); }
        DENSE = 0.7f;
    }
    static void block(MagicMesh m, float x, float y, float z, float a, float b, float c, int tint, int id) { aim(1, 0, 0, 0); box(m, x, y, z, a, b, c, id % 3 == 0 ? TABLE : FACET, id, tint); }
    private static void closer(MagicMesh m, float t, float dur) {
        float grow = clamp(t / 16), gone = 1 - smooth((t - dur + 14) / 12), e = t - dur + 14; if (e > 0) { chips(m, 0, 1.6f, 0, e, 14, 26, 1.3f, 0.25f, 0.3f, 4, LAVENDER); chips(m, 0, 0.7f, 0, e, 14, 12, 0.9f, 0.1f, 0.25f, 14, RUBY); }
        if (gone > 0.05f) suit(m, grow, t > 24 ? sin(t * 0.22f) : 0, t > 24 && t % 20 < 6 ? sin(PI * (t % 20) / 6) : 0, pop(Math.min(1, t / 6 + 0.3f)) * gone);
        ringDust(m, 0, 0, 1.8f, t, 14, 14, DUST, 3); glint(m, 0.6f, 2.1f, 0, 0.9f, (t - 18) % 45, 9);
    }
    private static void gather(MagicMesh m, float t, float dur, float s, int tint) {
        float q = clamp(t / 16); for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = 2.4f * i, k = 1 - ease(q * (0.8f + 0.4f * rnd(i, 1))), d = 0.4f + 2.2f * k * s, x = cos(a + k * 2) * d, z = sin(a + k * 2) * d, y = -0.9f + 1.9f * rnd(i, 2) * (1 - k * 0.4f); if (q >= 1 || far(m, x, y, z) < 1.2f) continue; aim(0, 1, 0, a); gem(m, x, y, z, -cos(a) * k, 1, -sin(a) * k, 0.34f * s * clamp(t / 3), 0.08f * s, 1 + i, i % 3 == 0 ? RUBY : tint); }
        flash(m, 0, 0.1f, 0, 1.0f * s, t - 15, 4, own(m, 0, 0) ? 0x30FFC0D8 : 0x80FFC0D8); ringFlash(m, t - 14, 1.6f * s, PINK); ringDust(m, 0, 0, 1.2f, t, 12, 10, DUST, 4);
    }
    // ------------------------------------------------------------------ Star Corundum
    /** A great blue cabochon rises over the ground with its six-rayed star; calm light falls in the ring. */
    private static void star(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 14), gone = 1 - smooth((t - dur + 12) / 11), y = 0.6f + 3.2f * up, R = 1.0f * pop(t / 8) * gone, turn = t * 0.035f; scar(m, 0, 0, 1.4f, 0.4f * gone, 2, 0xFF101C40);
        if (R > 0.05f) { up(turn); body(12, TABLE); ring(-R * 0.45f, R * 0.35f, R * 0.35f); ring(-R * 0.2f, R * 0.85f, R * 0.85f); ring(0, R, R); tl = STARS; ring(R * 0.45f, R * 0.82f, R * 0.82f); ring(R * 0.7f, R * 0.45f, R * 0.45f); ring(R * 0.8f, 0, 0); gloss = 1; done(m, 0, y, 0, 1, SAPPHIRE); gloss = 0.9f; }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + turn, c = cos(a), s = sin(a); beam(m, c * R * 0.8f, y + R * 0.45f, s * R * 0.8f, c * r * 0.85f * up, y + 0.5f, s * r * 0.85f * up, 0.10f, 0.005f, alpha(SKY, 0.8f * gone)); gem(m, c * 1.7f * up, y - 0.3f, s * 1.7f * up, c * 0.2f, 1, s * 0.2f, 0.6f * gone, 0.12f, 3 + i, i % 2 == 0 ? SKY : SAPPHIRE); beam(m, c * r * 0.6f * up, y, s * r * 0.6f * up, c * r * 0.6f * up, G, s * r * 0.6f * up, 0.02f, 0.22f, alpha(SKY, 0.28f * gone)); }
        glint(m, 0, y + R * 0.8f, 0, 2.0f, t - 14, 14); ringFlash(m, t - 14, r, SKY); ringFlash(m, t - 34, r, SKY);
        for (int i = 0, n = m.some(36, 16); i < n; i++) { float a = 2.4f * i, q = (t * 0.022f + rnd(i, 2)) % 1, d = r * (float) Math.sqrt((i + 0.5f) / n); m.sprite(i % 3 == 0 ? SPARK : SOFT, true, cos(a) * d, y * (1 - q), sin(a) * d, 0.09f, i + t * 0.1f, alpha(SKY, 0.9f * gone * smooth(t / 8) * sin(PI * q))); }
    }
    // ------------------------------------------------------------------ Ideal Closer Fist
    private static void drive(MagicMesh m, float t, float dur, float len) { if (t > dur) return; beam(m, 0.8f, -0.4f, 0.3f, len, 0, 0, 0.02f, 0.3f * (1 - t / dur), alpha(PINK, 0.8f * (1 - t / dur))); for (int i = 0; i < 4; i++) glint(m, 1.5f + (len - 1.5f) * i / 4, 0, 0, 0.5f, t - i, 5); chips(m, len, 0, 0, t - 2, dur - 2, 8, 0.8f, 0.2f, 0.12f, 6, RUBY); }
    /** The drawn blow: a cart-sized fist of gem drives in from the side and strikes. */
    private static void punch(MagicMesh m, float t, float dur) {
        float hit = 3, q = ease(t / hit), back = smooth((t - 8) / 8), gone = 1 - smooth((t - 12) / 7), z = 3.4f * (1 - q) + 1.0f + 1.0f * back;
        if (gone > 0.05f) { float k = gone; block(m, 0, 0.1f, z, 0.52f * k, 0.46f * k, 0.40f * k, LAVENDER, 1); for (int i = -1; i <= 1; i++) { block(m, i * 0.34f, 0.32f, z - 0.45f, 0.15f * k, 0.17f * k, 0.16f * k, DEEPR, 4 + i); gem(m, i * 0.34f, 0.3f, z - 0.5f, 0, 0.1f, -1, 0.5f * k, 0.13f * k, 10 + i, RUBY); } block(m, 0.62f, -0.05f, z - 0.1f, 0.14f * k, 0.22f * k, 0.3f * k, DEEPR, 14); block(m, 0, 0.1f, z + 0.66f, 0.36f * k, 0.32f * k, 0.28f * k, DEEPR, 15); gem(m, 0, 0.1f, z + 0.9f, 0, 0, 1, 1.0f * k, 0.3f * k, 16, SAPPHIRE); for (int s = -1; s <= 1; s += 2) m.streak(STREAK, true, s * 0.5f, 0.1f, z + 1.0f, 0, 0, 1.6f * (1 - q), 0.10f, 0, alpha(PINK, 0.8f)); }
        float e = t - hit; if (e >= 0) { flash(m, 0, 0.1f, 0.4f, 1.3f, e, 3, 0xC8FFC0D0); glint(m, 0, 0.1f, 0.4f, 2.0f, e, 8); ringFlash(m, e, 2.4f, PINK); chips(m, 0, 0.1f, 0.3f, e, dur - hit, 18, 2.0f, 0.4f, 0.17f, 5, RUBY); ringDust(m, 0, 0, 2.0f, e, 14, 16, DUST, 3); }
    }
    private static void shock(MagicMesh m, float t, float dur, float r) { ringFlash(m, t, r, PINK); ringDust(m, 0, 0, r, t, dur * 0.7f, 18, DUST, 3); scar(m, 0, 0, r * 0.8f, 0.7f * (1 - smooth((t - dur + 7) / 7)), 2, 0xFF2A0C14); float k = pop(t / 3) * (1 - smooth((t - dur + 9) / 8)); for (int i = 0; i < 10; i++) { float a = TAU * i / 10; gem(m, cos(a) * r * 0.55f, G, sin(a) * r * 0.55f, cos(a) * 0.8f, 0.8f, sin(a) * 0.8f, 0.9f * k, 0.14f * k, 30 + i, i % 2 == 0 ? RUBY : DEEPR); } }
    // ------------------------------------------------------------------ Ruby Flare
    /** A round red flash: a ruby rosette opens at the chest, a ring of fire-red petals rolls out. */
    private static void flare(MagicMesh m, float t, float dur, float r) {
        float k = pop(t / 3) * (1 - smooth((t - dur + 8) / 7)), e = t - 3, o = ease(t / 10); flash(m, 0, 1.0f, 0, 1.6f, t, 4, 0xB0FF5060); ringFlash(m, t, r, 0xFFFF4060); ringFlash(m, t - 3, r * 0.7f, 0xFFFF9050);
        for (int i = 0, n = 12; i < n; i++) { float a = TAU * i / n + t * 0.06f, d = 0.45f + (r - 0.8f) * o; if (k > 0.04f) gem(m, cos(a) * d, G + 0.85f + 0.2f * (i % 2), sin(a) * d, cos(a), 0.12f * (i % 2 * 2 - 1), sin(a), 0.85f * k, 0.15f * k, 1 + i, i % 2 == 0 ? RUBY : DEEPR); }
        for (int i = 0, n = m.some(22, 10); i < n; i++) { float a = 2.4f * i, q = clamp((t - rnd(i, 1) * 4) / (dur * 0.7f)), d = r * ease(q) * (0.5f + 0.5f * rnd(i, 3)); if (q <= 0 || q >= 1) continue; m.sprite(FLAME, true, cos(a) * d, G + 0.5f + 1.0f * q * rnd(i, 2), sin(a) * d, 0.26f * (1 - q), a, alpha(0xFFFF5838, 0.9f * (1 - q))); }
        scar(m, 0, 0, r * 0.7f, 0.5f * (1 - smooth((t - dur + 8) / 8)), 2, 0xFF30100C); chips(m, 0, 1.0f, 0, e, dur - 3, 10, r * 0.8f, 0.25f, 0.10f, 3, RUBY);
    }
    // ------------------------------------------------------------------ Sapphire Salve
    /** Still blue water of light spreads; little sapphires rise in it and turn to drops upward. */
    private static void salve(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 9) / 8), R = Math.min(r, 8);
        for (int j = 0; j < 3; j++) { float q = (t - 6 * j) / 20; if (q <= 0 || q >= 1) continue; float o = 0.4f + R * ease(q); for (int i = 0; i <= 36; i++) { float a = TAU * i / 36, x = cos(a) * o, z = sin(a) * o; m.point(x, G + 0.08f, z, Math.min(0.14f, 0.014f * far(m, x, G, z)), alpha(SKY, 0.85f * (1 - q))); } m.ribbon(SOFT, true, 0, 0.5f); }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = 2.4f * i, d = R * 0.85f * (float) Math.sqrt((i + 0.5f) / n) + 0.6f, q = clamp((t - 1.0f * i) / 22); if (q <= 0 || q >= 1) continue; float x = cos(a) * d, z = sin(a) * d, y = G + 0.1f + 1.9f * q; if (far(m, x, y, z) < 1.4f) continue; gem(m, x, y - 0.22f, z, 0, 1, 0, 0.44f * sin(PI * q) * gone, 0.11f, 1 + i, i % 2 == 0 ? SAPPHIRE : SKY); m.streak(STREAK, true, x, y - 0.25f, z, 0, -0.6f, 0, 0.03f, 0, alpha(SKY, 0.7f * sin(PI * q))); glint(m, x, y + 0.3f, z, 0.3f, t - 1.0f * i - 8, 6); }
        m.sign(SOFT, true, 0, G + 0.05f, 0, 0, 1, 0, R * ease(t / 10), 0, alpha(0xFF4080FF, 0.18f * gone));
    }
    // ------------------------------------------------------------------ Ultimate: Ruby Sun Cutter
    /** A ruby sun builds high over the field (0..130); it looses cutting rays of gem light that sweep round at 130, 140, 150, and gems spring where they cut; then it splits. */
    private static void ultimate(MagicMesh m, float t, float dur, float r) {
        float grow = ease(t / 110), H = G + 5.4f, SX = r * 0.72f, R = 0.4f + 1.9f * grow, e = t - 130, out = t - 168; ink = 0.05f;
        for (int i = 0, n = m.some(24, 12); i < n; i++) { float q = (t - 3.5f * i) / 40; if (q <= 0 || q >= 1 || t > 125) continue; float a = 2.4f * i, d = r * (0.4f + 0.5f * rnd(i, 3)) * (1 - q), x = mix(cos(a) * d, SX, q), z = sin(a + q * 2) * d, y = mix(G, H, ease(q)); if (far(m, x, y, z) < 1.5f) continue; gem(m, x, y, z, -x * 0.1f, 1, -z * 0.1f, 0.9f * clamp(q * 5), 0.17f, 1 + i, i % 3 == 0 ? LAVENDER : RUBY); }
        if (out < 0) { up(t * 0.05f); body(10, FACET); ring(-R, 0, 0); ring(-R * 0.62f, R * 0.78f, R * 0.78f); tl = TABLE; ring(0, R, R); tl = FACET; ring(R * 0.62f, R * 0.78f, R * 0.78f); ring(R, 0, 0); heat = 0.25f + 0.15f * sin(t * 0.3f); done(m, SX, H, 0, 40, RUBY); heat = 0;
            for (int i = 0; i < 10; i++) { float a = TAU * i / 10 - t * 0.02f, L = (1.2f + (i % 2) * 0.7f) * grow; gem(m, SX + cos(a) * R * 1.15f, H, sin(a) * R * 1.15f, cos(a), 0.05f, sin(a), L, 0.22f * grow, 50 + i, i % 2 == 0 ? DEEPR : RUBY); }
            glint(m, SX, H, 0, 5 * grow, (t - 40) % 30, 12); m.sprite(SOFT, true, SX, H, 0, R * 1.8f, 0, alpha(0xFFFF4060, 0.25f * grow)); }
        else { chips(m, SX, H, 0, out, dur - 168, 30, r * 0.45f, 0.1f, 0.6f, 6, RUBY); chips(m, SX, H - 1, 0, out, dur - 168, 16, r * 0.25f, 0.05f, 0.4f, 16, LAVENDER); }
        if (t < 130) m.sign(SOFT, true, 0, G + 0.03f, 0, 0, 1, 0, r * smooth(t / 40), 0, alpha(0xFFFF3050, 0.10f + 0.12f * smooth((t - 90) / 30)));
        for (int k = 0; k < 3; k++) { float b = e - 10 * k; if (b < 0 || b > 16) continue; float q = b / 16, o = r * (k == 0 ? 0.45f : k == 1 ? 0.72f : 0.97f); for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.35f * k + q * 0.9f, x = cos(a) * o, z = sin(a) * o, w = 0.35f * (1 - q); beam(m, SX, H, 0, x, G, z, 0.02f + w * 0.3f, w, alpha(0xFFFF3058, 0.9f * (1 - q))); beam(m, SX, H, 0, x, G, z, 0.01f, w * 0.35f, alpha(GLINT, 1 - q)); flash(m, x, G + 0.3f, z, 1.0f, b, 4, 0xC0FF7090); } ringFlash(m, b, o * 1.1f, PINK); }
        if (e >= 0) { float gone = 1 - smooth((t - dur + 12) / 11); for (int k = 0; k < 3; k++) { float b = e - 10 * k; if (b < 1) continue; float o = r * (k == 0 ? 0.45f : k == 1 ? 0.72f : 0.97f), g = pop(b / 3) * gone; for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.35f * k + 0.45f, x = cos(a) * o, z = sin(a) * o; if (far(m, x, 1, z) < 1.8f) continue; cluster(m, x, G - 0.1f, z, (1.6f + 0.6f * k) * g, 2, 100 + k * 40 + i * 4, RUBY, DEEPR); } ringDust(m, 0, 0, o, b, 16, 14, DUST, 60 + k); } scar(m, 0, 0, r * 0.95f, 0.75f * gone, 2, 0xFF200810); }
    }
}
