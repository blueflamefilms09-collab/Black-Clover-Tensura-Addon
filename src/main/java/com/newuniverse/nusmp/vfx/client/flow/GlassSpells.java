package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Glass Magic: every spell is glass you can see through, cut to edges, and every spell ends as glass does: it cracks and falls to pieces. */
final class GlassSpells extends MagicArt {
    private static final String[] PAGES = {"glass_strike", "shard_volley", "glass_lance", "verre_epee", "pane_step", "verre_detection", "prism_barrier", "glass_shatter", "shard_rain", "verre_fleur", "le_chateau_de_verre", "crystal_carapace", "lens_flare", "glass_wall", "stained_glass_field", "ultimate_glass"};
    private static final int STRIKE = 0, VOLLEY = 1, LANCE = 2, EPEE = 3, STEP = 4, DETECT = 5, BARRIER = 6, SHATTER = 7, RAIN = 8, FLEUR = 9, CHATEAU = 10, CARAPACE = 11, FLARE = 12, WALL = 13, STAINED = 14, ULTIMATE = 15;
    @Override String[] pages() { return PAGES; }
    @Override float blow(int spell, float dur) { return switch (spell) { case SHATTER -> 3; case FLEUR -> 16; case FLARE -> 7; case ULTIMATE -> dur > 160 ? 140 : -1; default -> -1; }; }
    @Override float lift(int spell) { return 1; }
    static float dark(float t, float hit, float most) { float e = t - hit; return e < 0 || e > 8 ? 0 : most * smooth(e / 1.2f) * (1 - smooth((e - 2.5f) / 5.5f)); }
    /** The glass itself: clear with a breath of green. */
    static final int CLEAR = 0xFFD4FBF4, TEAL = 0xFF9FF0E6, DUST = 0xC8EAF7F5, GLINT = 0xFFF2FFFE;
    // ------------------------------------------------------------------ small things
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int WHITE = 0xFFFFFFFF;
    static final int KIT = picture("magic_kit_glass");
    static final int OWN = picture("magic_own_glass");
    /** Height of the ground in the frame that is being drawn. */
    static float G = -1.5f;
    static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    /** 0 to 1 with a small overshoot: what shoots out and settles. */
    static float pop(float e) { return e <= 0 ? 0 : e < 1 ? 1.14f * ease(e) : 1 + 0.14f * (1 - smooth(e - 1)); }
    static boolean own(MagicMesh m, float x, float z) { return Math.abs(m.eye(0) - x) < 0.7f && Math.abs(m.eye(2) - z) < 0.6f; }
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
    /** Corner i of the piece at x y z in the frame D S N. */
    static void put(int i, float x, float y, float z, float d, float s, float n) { X[i] = x + dx * d + sx * s + nx * n; Y[i] = y + dy * d + sy * s + ny * n; Z[i] = z + dz * d + sz * s + nz * n; }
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
    // ------------------------------------------------------------------ glass
    /** The picture of the glass (OWN) is a tile of streaks: what is mirrored in it. A face takes the piece of it that its turn to the eye shows, so the light wanders over it as you or it moves. */
    static void glass(MagicMesh m, int a, int b, int c, int d, int tint) {
        float lit = sun(m, a, b, c, d); int hue = lit < 0.5f ? blend(shade(tint, 0.62f), tint, lit * 2) : blend(tint, WHITE, (lit - 0.5f) * 0.9f); hue = alpha(hue, 0.955f + 0.045f * (1 - seen));
        for (int k = 0; k < 4; k++) {
            int i = k == 0 ? a : k == 1 ? b : k == 2 ? c : d; float vx = m.eye(0) - X[i], vy = m.eye(1) - Y[i], vz = m.eye(2) - Z[i], l = 1 / Math.max(1e-4f, len(vx, vy, vz)), w = 2 * (fx * vx + fy * vy + fz * vz) * l, rx = w * fx - vx * l, ry = w * fy - vy * l, rz = w * fz - vz * l;
            q(k, X[i], Y[i], Z[i], 0.45f * rx + 0.38f * rz + 0.16f * X[i] + 0.13f * Z[i], 0.42f * ry + 0.12f * rx - 0.15f * Y[i], hue);
        }
        m.face(OWN, false, Q, C);
    }
    /** The broken side of the glass: green, thick, full of chips. */
    static void side(MagicMesh m, int a, int b, int c, int d, int tint, int id) {
        float k = 0.72f + 0.55f * sun(m, a, b, c, d), u = (16 + 16 * (id & 1)) / 128f, v = 16 * (id >> 1 & 1) / 128f; int t = shade(tint, k);
        q(0, X[a], Y[a], Z[a], u, v, t); q(1, X[b], Y[b], Z[b], u + 0.12f, v, t); q(2, X[c], Y[c], Z[c], u + 0.12f, v + 0.12f, t); q(3, X[d], Y[d], Z[d], u, v + 0.12f, t); m.face(KIT, false, Q, C);
    }
    /** A cut edge from corner a to b: dark, bright, dark. */
    static void edge(MagicMesh m, int a, int b, float w, int tint) { line(m, X[a], Y[a], Z[a], X[b], Y[b], Z[b], w, w, 0.5f / 128, 11.5f / 128, 0.02f + 0.1f * (a % 5), 0.12f + 0.1f * (a % 5), tint); }
    /** A splinter so small that only its light counts: one bright face. */
    static void sliver(MagicMesh m, float x, float y, float z, float l, float w, int id, int tint) {
        if (l < 0.012f) return; put(0, x, y, z, -0.5f * l, 0.1f * w, 0); put(1, x, y, z, -0.1f * l, -w * 0.5f, 0); put(2, x, y, z, 0.5f * l, 0, 0); put(3, x, y, z, 0.1f * l, w * 0.5f, 0);
        float k = 0.55f + 0.75f * sun(m, 0, 1, 2, 3), u = (48 + 16 * (id & 3)) / 128f; int t = shade(tint, k); q(0, X[0], Y[0], Z[0], u + 0.004f, 0.12f, t); q(1, X[1], Y[1], Z[1], u + 0.004f, 0.004f, t); q(2, X[2], Y[2], Z[2], u + 0.12f, 0.004f, t); q(3, X[3], Y[3], Z[3], u + 0.12f, 0.12f, t); m.face(KIT, false, Q, C);
    }
    /** A broken piece of a pane, in the frame D S N round x y z: five corners, never the same. {@code level} 0 a sliver, 1 a flat piece with cut edges, 2 as thick as it is. */
    static void shard(MagicMesh m, float x, float y, float z, float l, float w, int id, int level, int tint) {
        if (l < 0.02f) return; if (level == 0) { sliver(m, x, y, z, l, w, id, tint); return; }
        float h = level == 2 ? 0.055f * w + 0.012f : 0, a = 0.10f * rnd(id, 1), b = 0.16f * rnd(id, 2), c = 0.2f * rnd(id, 3);
        for (int s = 0; s < (level == 2 ? 2 : 1); s++) { float n = s == 0 ? h : -h; int o = 5 * s; put(o, x, y, z, (-0.5f + a) * l, -0.34f * w, n); put(o + 1, x, y, z, (-0.16f + b) * l, -0.5f * w, n); put(o + 2, x, y, z, 0.5f * l, (0.18f - c) * w, n); put(o + 3, x, y, z, (0.02f + b) * l, 0.5f * w, n); put(o + 4, x, y, z, (-0.42f + c) * l, 0.36f * w, n); }
        for (int s = level == 2 ? 1 : 0; s >= 0; s--) { int o = 5 * s; glass(m, o, o + 1, o + 2, o + 3, tint); glass(m, o, o + 3, o + 4, o, tint); }
        if (level == 2) for (int k = 0; k < 5; k++) side(m, k, (k + 1) % 5, 5 + (k + 1) % 5, 5 + k, tint, id + k);
        float e = 0.010f + 0.020f * w; for (int k = 0; k < 5; k++) edge(m, k, (k + 1) % 5, e, tint);
    }
    /** A grown blade of glass, foot at x y z in the frame D S N: four long faces that meet in sharp edges, a bend of {@code bow} towards N. */
    static void blade(MagicMesh m, float x, float y, float z, float l, float w, float bow, int id, int tint) {
        if (l < 0.03f || w < 0.004f) return; float w0 = w * 0.62f, mid = 0.34f + 0.12f * rnd(id, 5), b1 = bow * mid * mid * l, b2 = bow * l;
        for (int k = 0; k < 4; k++) { float s = k == 1 ? 1 : k == 3 ? -1 : 0, n = k == 0 ? 0.36f : k == 2 ? -0.36f : 0; put(k, x, y, z, 0, s * w0, n * w0); put(4 + k, x, y, z, l * mid, s * w, n * w + b1); }
        put(8, x, y, z, l, 0, b2); for (int k = 0; k < 4; k++) { int j = (k + 1) & 3; glass(m, k, j, 4 + j, 4 + k, tint); glass(m, 4 + k, 4 + j, 8, 8, tint); }
        float e = 0.012f + 0.045f * w; for (int k = 0; k < 4; k++) { float h = k % 2 == 0 ? e * 0.7f : e; line(m, X[k], Y[k], Z[k], X[4 + k], Y[4 + k], Z[4 + k], h * 0.7f, h, 0.5f / 128, 11.5f / 128, 0.02f, 0.4f, tint); line(m, X[4 + k], Y[4 + k], Z[4 + k], X[8], Y[8], Z[8], h, 0.002f, 0.5f / 128, 11.5f / 128, 0.4f, 0.8f, tint); }
    }
    /** Splinters thrown out from a place: they fly, turn, bounce once, lie and are gone. */
    static void splinters(MagicMesh m, float x, float y, float z, float e, float stay, int many, float wide, float up, float size, int level, int salt, int tint) {
        if (e < 0 || e > stay) return;
        for (int i = 0, k = m.some(many, many / 2); i < k; i++) {
            float a = TAU * (i + rnd(i, salt)) / k, T = 5 + 5 * rnd(i, salt + 1), q = e / T, d = wide * (0.35f + 0.65f * rnd(i, salt + 2)) * (q < 1 ? q : 1 + 0.25f * ease((e - T) / 6)), h = up * (0.3f + 0.7f * rnd(i, salt + 3)), Y0 = q < 1 ? y + 4 * h * q * (1 - q) + (G + 0.05f - y) * q * q : G + 0.05f + (q < 1.5f ? 0.2f * h * sin((q - 1) * 2 * PI) : 0);
            float X0 = x + cos(a) * d, Z0 = z + sin(a) * d, end = 1 - smooth((e - stay * (0.65f + 0.35f * rnd(i, salt + 4)) + 3) / 3), l = size * (0.5f + 0.9f * rnd(i, salt + 5)) * end * debris(m, X0, Y0, Z0), g = q < 1.5f ? e * (0.5f + 0.7f * rnd(i, salt + 6)) + i : i;
            if (q < 1.5f) aim(cos(a) * cos(g), sin(g), sin(a) * cos(g), g * 0.7f); else aim(cos(a + i), 0.12f, sin(a + i), 0.2f); shard(m, X0, Math.max(G + 0.03f, Y0), Z0, l, l * (0.35f + 0.25f * rnd(i, salt + 7)), i + salt, level, tint);
        }
    }
    // ------------------------------------------------------------------ a pane that cracks and falls in pieces
    /** Colours for the next pane's pieces (null = its tint), and the only ring of it that is drawn (-1 = all). */
    static final int LEAD = 0xFF6A727C;
    static int[] hues; static int only = -1;
    /** How far the next pane's rim bends along its push side (0 = flat). */
    static float bend;
    static final float[] RIM = {0, 0.20f, 0.46f, 0.74f, 1};
    static float bx, by, bz, hx, hy, hz;
    /** The pane's own two directions: across b and up h, unit vectors. */
    static void plane(float ax, float ay, float az, float ux, float uy, float uz) { bx = ax; by = ay; bz = az; hx = ux; hy = uy; hz = uz; }
    /** How far the outline lies in the direction a: {@code box} above 0 a rectangle W x H, else a torn round disc. */
    static float reach(float a, float W, float H, boolean box, int salt) { if (!box) return W * (0.80f + 0.28f * rnd(Math.round(a * 100), salt)); return Math.min(W / Math.max(1e-3f, Math.abs(cos(a))), H / Math.max(1e-3f, Math.abs(sin(a)))); }
    /** Coloured glass: the colour lies flat in the piece, the light goes over it. */
    static void stain(MagicMesh m, int c) { c = alpha(shade(c, 0.70f + 0.45f * sun(m, 0, 1, 2, 3)), 0.80f); for (int k = 0; k < 4; k++) q(k, X[k], Y[k], Z[k], 0.5f, 0.5f, c); m.face(SOFT, false, Q, C); }
    /** One pane round x y z: whole, then webbed by cracks from its middle ({@code crack} 0..1), then ({@code e} above 0) in pieces that fly along the push and fall. */
    static void pane(MagicMesh m, float x, float y, float z, float W, float H, boolean box, int sectors, int rings, float crack, float e, float px, float py, float pz, float spread, float stay, int salt, int tint) {
        float Nx = by * hz - bz * hy, Ny = bz * hx - bx * hz, Nz = bx * hy - by * hx; if (e > stay) return; float corner = (float) Math.atan2(H, W); if (box) sectors = 8;
        for (int r = 4 - rings; r < 4; r++) if (only < 0 || only == r) for (int s = 0; s < sectors; s++) {
            for (int k = 0; k < 4; k++) {
                int j = (s + (k == 1 || k == 2 ? 1 : 0)) % sectors, i = k < 2 ? r : r + 1; float f = r == 4 - rings && k < 2 ? 0.02f : RIM[i], a = box ? (j & 1) == 0 ? j * PI / 4 : j == 1 ? corner : j == 3 ? PI - corner : j == 5 ? PI + corner : TAU - corner : TAU * (j + 0.5f * (rnd(j, salt) - 0.5f)) / sectors; if (i < 4) { f *= 0.86f + 0.28f * rnd(j * 7 + i, salt + 1); a += 0.12f * (rnd(j * 5 + i, salt + 2) - 0.5f); }
                float d = f * reach(a, W, H, box, salt + 9), u = cos(a) * d, v = sin(a) * d; at(k, u, v, bend == 0 ? 0 : bend * f * f);
            }
            float cx = (X[0] + X[1] + X[2] + X[3]) / 4, cy = (Y[0] + Y[1] + Y[2] + Y[3]) / 4, cz = (Z[0] + Z[1] + Z[2] + Z[3]) / 4; int id = r * 31 + s * 7 + salt; float g = e - (only < 0 ? 0.7f * (r - 4 + rings) : 0) - 0.8f * rnd(id, 3), spin = 0, far = 1, ox = 0, oy = 0, oz = 0, T = 0;
            if (g > 0) {
                float v = 0.6f + 0.8f * rnd(id, 4), w = spread * (0.4f + 0.9f * rnd(id, 5)) / Math.max(0.2f, len(cx, cy, 0.3f)), drag = 9 * (1 - (float) Math.exp(-g / 9)); ox = px * v * drag + (bx * cx + hx * cy) * w * drag; oy = py * v * drag + (by * cx + hy * cy) * w * drag - 0.030f * g * g; oz = pz * v * drag + (bz * cx + hz * cy) * w * drag;
                spin = g * (0.12f + 0.32f * rnd(id, 6)) * (rnd(id, 7) < 0.5f ? -1 : 1); far = 1 - smooth((e - stay * (0.66f + 0.34f * rnd(id, 8)) + 3) / 3); if (far < 0.03f) continue;
            }
            float c = cos(spin), n = sin(spin), ax = cos(id), ay = sin(id), mx = x + bx * cx + hx * cy + Nx * cz + ox, my = y + by * cx + hy * cy + Ny * cz + oy, mz = z + bz * cx + hz * cy + Nz * cz + oz; if (g > 0 && my < G + 0.06f) { my = G + 0.06f + 0.02f * rnd(id, 9); c = 0.05f; n = 1; far *= 1 - 0.3f * smooth(g / 20); } if (g > 0) far *= debris(m, mx, my, mz);
            for (int k = 0; k < 4; k++) {
                float u = (X[k] - cx) * far, v = (Y[k] - cy) * far, d = u * ax + v * ay, o = v * ax - u * ay, uu = ax * d - ay * o * c, vv = ay * d + ax * o * c, w = o * n + (Z[k] - cz) * far;
                if (g > 0 && my < G + 0.1f) { at(k, mx + u, my, mz + v); continue; } at(k, mx + bx * uu + hx * vv + Nx * w, my + by * uu + hy * vv + Ny * w, mz + bz * uu + hz * vv + Nz * w);
            }
            if (hues != null) stain(m, hues[(int) (rnd(id, 11) * hues.length)]); glass(m, 0, 1, 2, 3, tint); if (hues != null) tint = LEAD; float E = 0.008f + 0.010f * Math.max(W, H);
            if (g > 0) for (int k = 0; k < 4; k++) edge(m, k, (k + 1) & 3, E * far, tint);
            else { if (r == 3) edge(m, 2, 3, E * 1.6f, tint); float web = crack * 1.25f - (r - 4 + rings) / (float) rings; if (web > 0) { int far1 = 3; line(m, X[0], Y[0], Z[0], mix(X[0], X[far1], clamp(web * rings)), mix(Y[0], Y[far1], clamp(web * rings)), mix(Z[0], Z[far1], clamp(web * rings)), E * 0.75f, E * 0.5f, 0.5f / 128, 11.5f / 128, 0.1f, 0.5f, tint); if (r > 4 - rings && rnd(id, 10) < 0.8f) edge(m, 0, 1, E * 0.6f, tint); } }
        }
    }
    /** What the caster sees of his own hands' work: tall splinters stand up at both lower corners of the view for a moment. */
    static void corners(MagicMesh m, float t, float k, int tint) {
        if (k <= 0.02f) return; for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) { float h = (0.86f - 0.24f * i) * k; aim(0.25f, 1, -s * (0.10f + 0.28f * i), 0.6f * i + s); blade(m, 1.5f + 0.12f * i, -1.0f, s * (1.36f - 0.24f * i), h, 0.10f - 0.014f * i, 0.05f, i + s, tint); }
    }
    /** A spectrum thrown by the glass: six thin strips side by side, opening from a point. */
    static final int[] BOW = {0xFFFF5A5A, 0xFFFFB04A, 0xFFFFF27A, 0xFF6CF08A, 0xFF58B8FF, 0xFFB07CFF};
    static void spectrum(MagicMesh m, float x, float y, float z, float l, float open, float w, float k) {
        if (k <= 0.02f) return; for (int i = 0; i < 6; i++) { float o = (i - 2.5f) / 5 * open, X1 = x + dx * l + sx * o, Y1 = y + dy * l + sy * o, Z1 = z + dz * l + sz * o; beam(m, x + sx * o * 0.08f, y + sy * o * 0.08f, z + sz * o * 0.08f, X1, Y1, Z1, w * 0.25f, w, alpha(BOW[i], k)); }
    }
    /** A blade that has broken: five pieces that keep its place for a blink, then fly and fall. */
    static void broken(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float l, float w, float e, float stay, int id, int tint) {
        float L = len(vx, vy, vz); vx /= L; vy /= L; vz /= L;
        for (int i = 0; i < 4; i++) {
            float f = (i + 0.5f) / 4, a = TAU * rnd(id, i + 20), T = 7 + 4 * rnd(id, i + 24), h = 0.5f + 0.9f * rnd(id, i + 28), X0 = x + vx * l * f, Y0 = y + vy * l * f, Z0 = z + vz * l * f, o = 1.5f * (1 - (float) Math.exp(-e / 7)) * (0.4f + rnd(id, i + 32)); X0 += cos(a) * o; Z0 += sin(a) * o; float drop = 0.045f * e * e; Y0 = Math.max(G + 0.05f, Y0 + h * e * 0.12f - drop);
            float left = 1 - smooth((e - stay * (0.7f + 0.3f * rnd(id, i + 36)) + 3) / 3), s = l / 4 * 1.25f * left * debris(m, X0, Y0, Z0), g = e * (0.12f + 0.2f * rnd(id, i + 40)); boolean lies = Y0 < G + 0.06f; if (lies) aim(cos(a), 0.08f, sin(a), 0.15f); else aim(vx + cos(a) * sin(g), vy * cos(g) + 0.01f, vz + sin(a) * sin(g), g + i);
            shard(m, X0, Y0, Z0, s, w * 1.7f * left * (1 - 0.55f * f), id * 5 + i, m.detail() < 0.4f ? 0 : 1, tint);
        }
    }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.5f;
        switch (spell) {
            case STRIKE -> strike(m, t, len);
            case VOLLEY -> volley(m, t, len);
            case LANCE -> lance(m, t, len);
            case STEP -> step(m, t, dur, len);
            case WALL -> wall(m, t, dur, len);
            case FLEUR, CHATEAU, DETECT, RAIN, SHATTER, STAINED, ULTIMATE -> corners(m, t, pop((t - 0.2f) / 2.2f) * (1 - smooth((t - 8) / 5)), CLEAR);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        G = 0.03f;
        switch (spell) {
            case EPEE -> court(m, t, dur);
            case DETECT -> detection(m, t, dur, r);
            case FLEUR -> fleur(m, t, dur, r);
            case CHATEAU -> chateau(m, t, dur, r);
            case BARRIER -> barrier(m, t, dur, r);
            case SHATTER -> shatter(m, t, dur, r);
            case RAIN -> rain(m, t, dur, r);
            case CARAPACE -> carapace(m, t, dur, r);
            case STAINED -> stained(m, t, dur, r);
            case ULTIMATE -> ultimate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        G = -0.97f;
        switch (spell) {
            case EPEE -> epee(m, t, dur);
            case DETECT -> found(m, t, dur);
            case STRIKE -> hit(m, t, dur, 1.15f * Math.min(1.6f, p + 0.4f), 16, 3);
            case VOLLEY -> stuck(m, t, dur, p);
            case LANCE -> split(m, t, dur);
            case STEP -> hit(m, t, dur, 0.55f, 7, 8);
            case BARRIER -> { if (p > 0.8f) splinters(m, 0, 0.3f, 0, t, dur, 16, 2.6f, 1.1f, 0.24f, 0, 11, CLEAR); else hit(m, t, dur, 0.52f, 8, 11); }
            case SHATTER -> cuts(m, t, dur, p);
            case FLARE -> flare(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }
    // ------------------------------------------------------------------ Verre Fleur
    /** Three waves of blades rise and lean out into one flower of glass, taller than a house door; it stands a breath and breaks from the tips down. */
    private static void fleur(MagicMesh m, float t, float dur, float r) {
        plane(1, 0, 0, 0, 0, 1); float fall = dur - 14; if (t < fall + 1) { float open = r * 1.02f * ease(t / 14); pane(m, 0, G + 0.01f, 0, open, open, false, m.some(12, 7), 2, 1, 0, 0, 0, 0, 0, 9, 31, TEAL); }
        for (int w = 0; w < 3; w++) {
            float at = w * 8, e = t - at, R = r * (w == 0 ? 0.10f : w == 1 ? 0.26f : 0.42f), lean = w == 0 ? 0.16f : w == 1 ? 0.50f : 0.86f, L = r * (w == 0 ? 1.06f : w == 1 ? 0.98f : 0.84f), W = r * (w == 0 ? 0.13f : w == 1 ? 0.17f : 0.155f); int n = m.some(w == 0 ? 6 : w == 1 ? 9 : 12, w == 0 ? 4 : 6);
            if (e <= 0) continue; ringDust(m, 0, 0, R + 0.5f, e, 8, 12, DUST, 40 + w);
            for (int i = 0; i < n; i++) {
                int id = w * 20 + i; float a = TAU * (i + 0.5f * (w % 2) + 0.12f * (rnd(id, 50) - 0.5f)) / n, u = pop((e - 0.8f * rnd(id, 51)) / 3.2f), l = L * (0.82f + 0.36f * rnd(id, 52)) * u, th = lean * (0.55f + 0.45f * Math.min(1, u)) + 0.10f * (rnd(id, 53) - 0.5f), br = t - fall - (2 - w) * 1.2f - 1.5f * rnd(id, 54), dxx = cos(a) * sin(th), dyy = cos(th), dzz = sin(a) * sin(th), x = cos(a) * R, z = sin(a) * R;
                if (br > 0) { broken(m, x, G, z, dxx, dyy, dzz, l, W, br, dur - (t - br), id, CLEAR); continue; }
                aim(dxx, dyy, dzz, 0); blade(m, x, G - 0.1f, z, l, W, w == 0 ? 0.06f : 0.26f + 0.12f * w, id, w == 1 ? TEAL : CLEAR);
                if (i % 2 == 0) { aim(cos(a + 0.3f) * sin(th + 0.45f), cos(th + 0.45f), sin(a + 0.3f) * sin(th + 0.45f), 0.4f); blade(m, cos(a + 0.25f) * R * 1.3f, G - 0.1f, sin(a + 0.25f) * R * 1.3f, l * 0.42f, W * 0.55f, 0.1f, id + 70, CLEAR); }
            }
            splinters(m, 0, G + 0.2f, 0, e, 13, 10, R + 2.4f, 1.6f, 0.30f, 0, 60 + w, CLEAR);
        }
        float s = t - 18; if (s > 0 && s < 8) m.sprite(SPARK, true, 0, r * 0.98f, 0, 1.5f * sin(PI * s / 8), 0.4f + s * 0.05f, GLINT);
        if (t > fall) splinters(m, 0, r * 0.5f, 0, t - fall, 14, 26, r * 1.1f, 1.2f, 0.34f, 0, 77, CLEAR);
    }
    // ------------------------------------------------------------------ Verre Epee
    /** The blade grows out of the hand piece by piece, a light runs up it, and it is swung clear once. */
    private static void epee(MagicMesh m, float t, float dur) {
        boolean me = own(m, 0, 0); float turn = smooth((t - 9) / 4), hx = me ? 1.15f : 0.62f, hy = me ? -0.30f : 0.18f, hz = me ? 0.74f : 0.42f, a = mix(1.15f, 0.55f, turn), b = mix(0.42f, 0.10f, turn), L = 2.5f, grow = t / 7; float ux = cos(a) * cos(b), uy = sin(a), uz = cos(a) * sin(b), over = t - (dur - 8);
        if (over > 0) { broken(m, hx, hy, hz, ux, uy, uz, L, 0.13f, over, 8, 5, CLEAR); splinters(m, hx + ux, hy + uy, hz + uz, over, 8, 10, 1.2f, 0.5f, 0.16f, 0, 12, CLEAR); return; }
        for (int i = 0; i < 4; i++) { float f = clamp((grow - i * 0.18f) / 0.3f); if (f <= 0) continue; float o = (1 - ease(f)) * 0.9f, w = 0.125f - 0.012f * i; aim(ux, uy, uz, 0.3f + (1 - f) * 2); segment(m, hx + ux * (0.16f + i * 0.62f + o) + sy * o * 0.5f, hy + uy * (0.16f + i * 0.62f + o), hz + uz * (0.16f + i * 0.62f + o), 0.62f, w, i == 3 ? 0.01f : w - 0.012f, CLEAR); }
        aim(uy, -ux * 0.9f, 0.35f, 0.4f); blade(m, hx + ux * 0.14f, hy + uy * 0.14f, hz + uz * 0.14f, 0.36f * pop(t / 3), 0.05f, 0.1f, 1, TEAL); aim(-uy, ux * 0.9f, -0.35f, 0.4f); blade(m, hx + ux * 0.14f, hy + uy * 0.14f, hz + uz * 0.14f, 0.36f * pop(t / 3), 0.05f, 0.1f, 2, TEAL);
        aim(-ux, -uy, -uz, 0.4f); blade(m, hx + ux * 0.1f, hy + uy * 0.1f, hz + uz * 0.1f, 0.32f, 0.045f, 0, 3, TEAL);
        float g = clamp((t - 6) / 4); if (t > 6 && g < 1) m.sprite(SPARK, true, hx + ux * L * g, hy + uy * L * g, hz + uz * L * g, 0.35f * sin(PI * g), 0.3f, GLINT);
        splinters(m, hx, hy, hz, t, 10, 12, 1.3f, 0.7f, 0.11f, 0, 21, CLEAR);
    }
    /** One length of a sword: a flat six-sided bar, w wide at its foot and w2 at its head. */
    private static void segment(MagicMesh m, float x, float y, float z, float l, float w, float w2, int tint) {
        for (int k = 0; k < 4; k++) { float s = k == 1 ? 1 : k == 3 ? -1 : 0, n = k == 0 ? 0.24f : k == 2 ? -0.24f : 0; put(k, x, y, z, 0, s * w, n * w); put(4 + k, x, y, z, l, s * w2, n * w2); }
        for (int k = 0; k < 4; k++) { int j = (k + 1) & 3; glass(m, k, j, 4 + j, 4 + k, tint); } for (int k = 0; k < 4; k++) line(m, X[k], Y[k], Z[k], X[4 + k], Y[4 + k], Z[4 + k], 0.007f, 0.007f, 0.5f / 128, 11.5f / 128, 0.02f, 0.3f, tint);
        side(m, 0, 1, 2, 3, tint, 1);
    }
    /** While the blade is held: three thin swords of glass go round the caster, point down, low enough not to stand in the view. */
    private static void court(MagicMesh m, float t, float dur) {
        float in = pop((t - 4) / 5), out = 1 - smooth((t - dur + 6) / 6), k = own(m, 0, 0) ? 0.75f : 1; for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + t * 0.045f, R = 1.25f, y = (0.85f + 0.08f * sin(t * 0.11f + i * 2)) * k; if (t > dur - 7) { broken(m, cos(a) * R, y, sin(a) * R, 0, -1, 0, 0.9f, 0.07f, t - dur + 7, 7, i, CLEAR); continue; } aim(0.12f * cos(a), -1, 0.12f * sin(a), a * 2 + t * 0.03f); blade(m, cos(a) * R, y, sin(a) * R, 0.8f * k * in * out, 0.075f, 0, i, CLEAR); aim(-0.12f * cos(a), 1, -0.12f * sin(a), a * 2 + t * 0.03f); blade(m, cos(a) * R, y, sin(a) * R, 0.24f * k * in * out, 0.075f, 0, i + 4, TEAL); }
    }
    // ------------------------------------------------------------------ Verre Detection
    /** Tall panes stand up round the area; a ray of light leaves the book, is thrown from pane to pane and lights the floor where it goes. */
    private static void detection(MagicMesh m, float t, float dur, float r) {
        int n = 9; float R = r * 0.84f, H = Math.min(3.6f, 1.2f + r * 0.16f), fall = dur - 11;
        for (int i = 0; i < n; i++) {
            float a = TAU * (i + 0.5f) / n, u = pop((t - 0.7f * i % 4) / 4), x = cos(a) * R, z = sin(a) * R, y = H * (1.15f * u - 0.95f) + 0.35f; plane(-sin(a + 0.35f), 0, cos(a + 0.35f), 0.10f * cos(a), 0.995f, 0.10f * sin(a)); float hit = 7 + ((i * 4) % n) * 2.1f;
            pane(m, x, y, z, H * 0.48f, H * 0.95f, true, 8, 2, clamp((t - hit) / 3) * 0.8f, t - fall - 0.4f * i, -cos(a) * 0.05f, 0.04f, -sin(a) * 0.05f, 0.06f, 11, i * 3, i % 3 == 1 ? TEAL : CLEAR);
            if (t < 5) dust(m, x, 0.3f, z, 0.9f * u, i, DUST, 0.6f * (1 - t / 5));
        }
        for (int j = 0; j < n; j++) { float at = 5 + j * 2.1f, e = t - at; if (e < 0 || e > 14) continue; float a = TAU * ((j * 4) % n + 0.5f) / n, b = TAU * (((j + 1) * 4) % n + 0.5f) / n, f = clamp(e / 2.1f), ax = cos(a) * R, az = sin(a) * R, bx1 = mix(ax, cos(b) * R, f), bz1 = mix(az, sin(b) * R, f), y = 0.7f, w = 0.055f * (1 - smooth((e - 3) / 11));
            beam(m, ax, y, az, bx1, y, bz1, w * 3, w * 3, 0x70BFFFF4); beam(m, ax, y, az, bx1, y, bz1, w, w, 0xFFFFFFFF); m.point(ax, G + 0.02f, az, w * 9, 0x50BFFFF4); m.point(bx1, G + 0.02f, bz1, w * 9, 0x50BFFFF4); m.blade(SOFT, true, 0, 0.5f, -(bz1 - az), 0, bx1 - ax);
            if (f < 1) m.sprite(SPARK, true, bx1, y, bz1, 0.7f, t, GLINT); else if (e < 6) { aim(-bx1, 0.3f, -bz1 + 0.6f * bx1, 0); spectrum(m, bx1, y, bz1, r * 0.35f, r * 0.10f, 0.10f, 0.5f * (1 - (e - 2.1f) / 4)); } }
        splinters(m, 0, 1, 0, t, 12, 14, 2.4f, 1, 0.18f, 0, 9, CLEAR);
    }
    /** Whoever is found stands between two panes of glass; the light catches in them. */
    private static void found(MagicMesh m, float t, float dur) {
        float in = pop(t / 3), fall = t - (dur - 8); for (int s = -1; s <= 1; s += 2) { plane(0.35f * s, 0, 0.93f, 0, 1, 0); pane(m, 0.75f * s, 0.05f, 0, 0.62f * in, 1.05f * in, true, 8, 2, clamp((t - 3) / 5), fall, 0.06f * s, 0.05f, 0, 0.08f, 8, 5 + s, s < 0 ? TEAL : CLEAR); }
        m.sprite(SPARK, true, 0, 1.35f, 0, 0.55f * sin(PI * clamp(t / 9)), 0.4f, GLINT);
    }
    // ------------------------------------------------------------------ Le Chateau de Verre
    /** A keep of glass: seven towers with pointed roofs, walls between them, open to the front; flowers of glass float over the walls. */
    private static void chateau(MagicMesh m, float t, float dur, float r) {
        int n = 7; float fall = dur - 14, H = 3.1f;
        for (int i = 0; i < n; i++) {
            float a = TAU * (i + 0.5f) / n, x = cos(a) * r * 1.06f, z = sin(a) * r * 1.06f, u = pop((t - i % 4) / 6), e = t - fall - 0.7f * (i * 3 % n), h = (H + (i % 2 == 0 ? 1.6f : 0.8f)) * u, w = 0.62f; if (t < 9) dust(m, x, 0.4f, z, 1.5f * u, i, DUST, 0.7f * (1 - t / 9));
            if (e > 0) { broken(m, x, G, z, 0.01f, 1, 0, h, 0.45f, e, 14, i, CLEAR); broken(m, x, G + h, z, 0.01f, 1, 0, 1.8f, 0.4f, e, 14, i + 20, TEAL); continue; } tower(m, x, z, h, w, a, i, i % 2 == 0 ? CLEAR : TEAL);
        }
        for (int i = 0; i < n; i++) { if (i == n - 1) continue; float a = TAU * (i + 1f) / n, half = r * 1.06f * sin(PI / n) - 0.6f, R = r * 1.06f * cos(PI / n), u = pop((t - 2 - i % 3) / 6), e = t - fall - 1 - 0.6f * (i * 2 % n), h = H * 0.5f; plane(-sin(a), 0, cos(a), 0, 1, 0);
            pane(m, cos(a) * R, h * (2 * u - 1), sin(a) * R, half, h, true, 8, 2, 0.75f * clamp(u), e, cos(a) * 0.03f, 0, sin(a) * 0.03f, 0.05f, 13, i * 5, CLEAR);
            if (e <= 0 && u > 0.5f) for (int k = -1; k <= 1; k++) { float q = k * half * 0.62f; aim(0, 1, 0, a); blade(m, cos(a) * R - sin(a) * q, h * 2 * u - 0.05f, sin(a) * R + cos(a) * q, 0.62f * u, 0.12f, 0, i * 3 + k, TEAL); } }
        for (int i = 0; i < 5; i++) { float a = TAU * (i + 1f) / 7 + 0.03f * sin(t * 0.03f), u = pop((t - 10 - 2 * i) / 6), y = H + 2.7f + 0.22f * sin(t * 0.07f + i * 1.7f), e = t - fall - 2 - i, x = cos(a) * r, z = sin(a) * r; if (u <= 0) continue; if (e > 0) { splinters(m, x, y, z, e, 11, 9, 1.8f, 0.6f, 0.35f, 1, i, CLEAR); continue; } bloom(m, x, y, z, 1.15f * u, t * 0.03f + i, i, i % 2 == 0 ? CLEAR : TEAL); }
        float s = frac(t / 34); if (t > 20 && t < fall) { float a = TAU * (0.5f + (int) (t / 34) * 3 % n) / n; m.sprite(SPARK, true, cos(a) * r * 1.06f, H * 0.5f + s * 4.5f, sin(a) * r * 1.06f, 0.8f * sin(PI * s), 0.3f, GLINT); }
    }
    /** A six-sided tower with a sill and a pointed roof. */
    private static void tower(MagicMesh m, float x, float z, float h, float w, float turn, int id, int tint) {
        for (int k = 0; k < 6; k++) { float a = turn + TAU * k / 6; at(k, x + cos(a) * w, G, z + sin(a) * w); at(6 + k, x + cos(a) * w * 0.86f, G + h, z + sin(a) * w * 0.86f); at(12 + k, x + cos(a) * w * 1.18f, G + h + 0.22f, z + sin(a) * w * 1.18f); } at(18, x, G + h + 2.0f, z);
        for (int k = 0; k < 6; k++) { int j = (k + 1) % 6; glass(m, k, j, 6 + j, 6 + k, tint); side(m, 6 + k, 6 + j, 12 + j, 12 + k, tint, k + id); glass(m, 12 + k, 12 + j, 18, 18, TEAL); edge(m, k, 6 + k, 0.035f, tint); edge(m, 12 + k, 18, 0.032f, tint); edge(m, 12 + k, 12 + j, 0.03f, tint); }
    }
    /** An open flower of glass, seen from below: five broad petals and three small ones. */
    private static void bloom(MagicMesh m, float x, float y, float z, float s, float turn, int id, int tint) {
        for (int i = 0; i < 6; i++) { float a = turn + TAU * i / 6; aim(cos(a) * 0.86f, 0.5f, sin(a) * 0.86f, 0); blade(m, x, y, z, s, s * 0.26f, 0.22f, i, tint); } for (int i = 0; i < 3; i++) { float a = -turn + TAU * i / 3; aim(cos(a) * 0.35f, 0.93f, sin(a) * 0.35f, 0); blade(m, x, y, z, s * 0.6f, s * 0.13f, 0.1f, i + 6, TEAL); }
        aim(0, -1, 0, turn); blade(m, x, y + 0.05f, z, s * 0.55f, s * 0.09f, 0, 9, TEAL);
    }
    // ------------------------------------------------------------------ the thrown ones
    /** One great splinter, as long as a man, turning on its way; smaller ones are torn along and drop out of its wake. */
    private static void strike(MagicMesh m, float t, float len) {
        float head = Math.min(len, 0.6f + 1.6f * t), in = clamp(t / 1.6f), roll = t * 0.32f, L = 2.8f * (0.4f + 0.6f * ease(in)), y = -0.22f * (1 - smooth(head / 6)), z = 0.30f * (1 - smooth(head / 6)); if (head < len) {
            aim(1, 0, 0, roll); float lo = Math.max(0.2f, head - L); blade(m, lo, y, z, head - lo, 0.32f, 0, 1, CLEAR); aim(1, 0.02f, 0, roll + 0.7f); blade(m, lo - 0.2f, y, z, (head - lo) * 0.62f, 0.15f, 0.03f, 2, TEAL);
            for (int i = 0, n = m.some(9, 4); i < n; i++) { float a = i * 2.4f + roll, R = 0.24f + 0.5f * (1 - in) + 0.10f * rnd(i, 4), x = head - 0.8f - 0.42f * i * in; if (x < 0.8f) continue; aim(1, 0.3f * sin(a), 0.3f * cos(a), a); shard(m, x, y + cos(a) * R, z + sin(a) * R, 0.42f - 0.02f * i, 0.13f, i, 1, i % 2 == 0 ? CLEAR : TEAL); }
            beam(m, Math.max(0.8f, head - 7), y, z, head - 1.5f, y, z, 0.01f, 0.07f, 0x90E8FFFB); }
        wake(m, t, len, 1.6f, 0.9f, 8, 1);
        splinters(m, 1.6f, -0.7f, 0.5f, t, 9, 8, 0.9f, 0.5f, 0.13f, 0, 3, CLEAR);
    }
    /** What drops out of the wake of a thrown thing: a splinter every {@code every} blocks, falls, lies, is gone. */
    private static void wake(MagicMesh m, float t, float len, float speed, float every, float stay, int salt) {
        for (int i = 2; i < 34; i++) { float x = i * every, e = t - x / speed; if (e < 0.5f || e > stay || x > len) continue; float s = rnd(i, salt) - 0.5f, y = Math.max(G + 0.04f, -0.05f * e * e - 0.05f * e), l = (0.16f + 0.16f * rnd(i, salt + 1)) * (1 - smooth((e - stay + 3) / 3)) * debris(m, x, y, 0); if (y > G + 0.05f) aim(cos(e * 0.6f + i), sin(e * 0.6f + i), s, i + e * 0.4f); else aim(cos(i), 0.1f, sin(i), 0.2f); sliver(m, x + 0.10f * e, y, s * 0.24f * e, l, l * 0.45f, i, CLEAR); }
    }
    /** The hit: a disc of glass stands in the air where it struck, a star of cracks runs through it, and it flies back in pieces. */
    private static void hit(MagicMesh m, float t, float dur, float R, int many, int salt) {
        plane(0, 0, 1, 0.12f, 0.99f, 0); float e = t - 1.8f; pane(m, -0.35f, 0.1f, 0, R * (0.35f + 0.65f * ease(t / 1.4f)), R, false, m.some(9, 6), 3, clamp(t / 1.5f), e, -0.16f, 0.10f, 0, 0.13f, dur - 1.8f, salt, CLEAR);
        flash(m, -0.4f, 0.1f, 0, R * 0.8f, t, 2.4f, 0xE0E8FFFC); splinters(m, -0.4f, 0.1f, 0, t - 1.4f, dur - 2, many, R * 2.0f, 0.9f, 0.30f, 1, salt + 1, CLEAR);
        ringDust(m, 0, 0, R * 0.9f, t - 1.5f, 9, 8, DUST, salt);
    }
    /** One knife of the fan. */
    private static void volley(MagicMesh m, float t, float len) {
        float head = Math.min(len, 0.5f + 1.7f * t), y = -0.20f * (1 - smooth(head / 5)); if (head < len) { aim(1, 0, 0, t * 0.9f); blade(m, Math.max(0.2f, head - 1.15f), y, 0, head - Math.max(0.2f, head - 1.15f), 0.15f, 0, 3, CLEAR); beam(m, Math.max(0.6f, head - 3.4f), y, 0, head - 0.8f, y, 0, 0.004f, 0.05f, 0x90E8FFFB);
            for (int i = 0; i < 3; i++) { float x = head - 1.4f - 0.5f * i, a = i * 2.1f + t; if (x < 0.8f) continue; aim(1, 0.4f * sin(a), 0.4f * cos(a), a); sliver(m, x, y + 0.13f * cos(a), 0.13f * sin(a), 0.24f, 0.09f, i, TEAL); } } wake(m, t, len, 1.7f, 2.2f, 7, 5);
    }
    /** Three pieces of the knife stay stuck for a breath, the rest springs off. */
    private static void stuck(MagicMesh m, float t, float dur, float p) {
        float out = 1 - smooth((t - dur + 4) / 4), k = pop(t / 1.5f); if (t < dur) for (int i = 0; i < 4; i++) { float a = i * 1.7f + 0.5f; aim(-1, 0.55f * sin(a), 0.7f * cos(a), a); blade(m, -0.05f, 0.1f + 0.10f * sin(a), 0.10f * cos(a), (0.75f - 0.10f * i) * k * out, 0.095f * out, 0, i, i == 1 ? TEAL : CLEAR); }
        splinters(m, -0.3f, 0.1f, 0, t, dur, 7, 1.1f, 0.6f, 0.17f, 1, 14, CLEAR); flash(m, -0.3f, 0.1f, 0, 0.4f, t, 1.8f, 0xC0E8FFFC);
    }
    /** A lance five blocks long and hardly thicker than a finger; it runs through ring after ring of glass, and each breaks behind it. */
    private static void lance(MagicMesh m, float t, float len) {
        float head = Math.min(len, 1.2f + 2.2f * t), lo = Math.max(0.5f, head - 5.6f), y = -0.20f * (1 - smooth(lo / 5)), z = 0.26f * (1 - smooth(lo / 5)); if (head < len) { float yh = -0.20f * (1 - smooth(head / 5)), zh = 0.26f * (1 - smooth(head / 5)); aim(head - lo, yh - y, zh - z, 0.4f); blade(m, lo, y, z, head - lo, 0.135f, 0, 1, CLEAR); float X0 = mix(lo, head, 0.36f), Y0 = mix(y, yh, 0.36f), Z0 = mix(z, zh, 0.36f);
            for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.4f; aim(-1, 0.42f * cos(a), 0.42f * sin(a), 0); blade(m, X0, Y0, Z0, 0.75f, 0.055f, 0, i, TEAL); } if (head > 4) m.sprite(SPARK, true, head, yh, zh, 0.5f, 0.5f, GLINT); }
        for (int i = 0; i < 5; i++) { float x = 3.2f + i * 3.6f + i * i * 0.35f, e = t - (x - 1.2f) / 2.2f; if (x > len - 0.8f || e < -1.6f || e > 11) continue; float R = (0.55f + 0.07f * i) * pop((e + 1.6f) / 1.4f); plane(0, 0, 1, 0, 1, 0); pane(m, x, 0, 0, R, R, false, m.some(7, 5), 1, 1, e, 0.10f, 0.04f, 0, 0.16f, 11, i * 9, i % 2 == 0 ? TEAL : CLEAR); }
        wake(m, t, len, 2.2f, 1.7f, 8, 9);
    }
    /** The lance splits along its length: four long strips peel away from the line. */
    private static void split(MagicMesh m, float t, float dur) {
        float in = pop(t / 1.2f), e = t - 5; for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + 0.3f, o = 0.10f + 0.34f * ease(t / 6); float x = -1, y = o * cos(a) * 1.2f + 0.12f, z = o * sin(a) * 1.2f; if (e > 0) broken(m, 0, 0.1f, 0, x, y, z, 2.7f, 0.10f, e, dur - 5, i, CLEAR); else { aim(x, y, z, a); blade(m, 0.2f, 0.1f, 0, 2.7f * in, 0.12f, 0.06f, i, i % 2 == 0 ? CLEAR : TEAL); } }
        flash(m, -0.2f, 0.1f, 0, 0.9f, t, 2.5f, 0xE0E8FFFC); splinters(m, 0, 0.1f, 0, t, dur, 14, 2.1f, 1, 0.26f, 1, 31, CLEAR); ringDust(m, 0, 0, 1.1f, t - 1, 9, 8, DUST, 32);
    }
    // ------------------------------------------------------------------ Pane Step
    /** In through one pane, out of another: both burst the way he went, and between them stand thin panes, each cut through a moment later. */
    private static void step(MagicMesh m, float t, float dur, float len) {
        G = -0.97f; for (int i = 0, n = 6; i < n; i++) { float f = i / (n - 1f), last = i == n - 1 ? 1 : 0, x = 0.35f + (len - 0.35f) * f + 1.1f * last, big = i == 0 || i == n - 1 ? 1 : 0.72f, at = 0.6f + 2.4f * f, e = t - at; plane(0.05f * (i % 2 * 2 - 1), 0, 1, 0, 1, 0); pane(m, x, G + 1.12f * big, 0, 0.72f * big, 1.12f * big * pop((t + 0.6f) / 1.2f), true, 8, i == 0 || i == n - 1 ? 3 : 2, clamp(t / at), e, 0.24f + 0.16f * last, 0.05f, 0, 0.09f, dur - at, i * 7, i % 2 == 0 ? CLEAR : TEAL); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = (i + 0.5f) / n, e = t - 0.4f - 2.2f * f; if (e < 0 || e > 7) continue; float a = i * 2.4f; aim(1, 0.12f * sin(a), 0.12f * cos(a), a); shard(m, 0.4f + len * f + 0.25f * e, 0.15f + 0.55f * sin(a), 0.5f * cos(a), 0.8f * (1 - smooth((e - 3) / 4)) * debris(m, len * f, 0, 0), 0.12f, i, 1, CLEAR); }
        beam(m, 0.4f, 0.1f, 0, len * clamp(t / 2.4f), 0.1f, 0, 0.02f, 0.07f, alpha(0xD0F2FFFE, 1 - smooth((t - 2) / 4))); ringDust(m, len, 0, 0.8f, t - 2.6f, 8, 8, DUST, 5); ringDust(m, 0.3f, 0, 0.8f, t - 0.5f, 8, 8, DUST, 6);
    }
    // ------------------------------------------------------------------ Prism Barrier
    /** Six panes go round the caster on the slant; sunlight breaks in each and lays its colours on the ground. */
    private static void barrier(MagicMesh m, float t, float dur, float r) {
        boolean me = own(m, 0, 0); float fall = dur - 9, R = r * 0.72f; for (int i = 0; i < 6; i++) {
            float a = TAU * i / 6 + t * 0.035f, u = pop((t - i * 0.6f) / 4), c = cos(a), s = sin(a), y = (me ? 0.80f : 1.12f) + 0.07f * sin(t * 0.09f + i * 2), W = me ? 0.46f : 0.70f, o = (1 - ease((t - i * 0.6f) / 4)) * 1.6f; plane(-s, 0, c, -0.20f * c, 0.98f, -0.20f * s); float x = c * (R + o), z = s * (R + o);
            pane(m, x, y, z, W * u, W * 1.35f * u, false, 6, 2, 0.45f, t - fall - 0.5f * i, c * 0.08f, 0.05f, s * 0.08f, 0.08f, 9, 13 + i, i % 2 == 0 ? CLEAR : TEAL);
            if (t > 6 && t < fall) { float k = 0.55f * smooth((t - 6) / 6) * (0.75f + 0.25f * sin(t * 0.13f + i)); for (int j = 0; j < 6; j++) { float q = (j - 2.5f) * 0.14f, x0 = c * (R + 0.35f) - s * q * 0.6f, z0 = s * (R + 0.35f) + c * q * 0.6f, x1 = c * (R + 1.35f) - s * q * 1.7f, z1 = s * (R + 1.35f) + c * q * 1.7f; m.point(x0, G + 0.02f, z0, 0.06f, alpha(BOW[j], k)); m.point(x1, G + 0.02f, z1, 0.15f, alpha(BOW[j], k * 0.15f)); m.blade(SOFT, true, 0, 0.5f, -s, 0, c); } } }
        splinters(m, 0, 1, 0, t, 10, 12, 2.2f, 0.8f, 0.2f, 0, 51, CLEAR); if (t < 8) ringDust(m, 0, 0, R, t, 8, 10, DUST, 52);
    }
    // ------------------------------------------------------------------ Glass Shatter
    /** One note, and the whole floor is glass: cracks run to its rim, slanted planes of broken light stand up along them, then all of it bursts upward at once. */
    private static void shatter(MagicMesh m, float t, float dur, float r) {
        float e = t - 3; plane(1, 0, 0, 0, 0, 1); pane(m, 0, G + 0.02f, 0, r * (0.25f + 0.75f * ease(t / 2)), r * 1, false, m.some(13, 8), 4, clamp(t / 2.6f), e, 0, 0.30f, 0, 0.05f, dur - 3, 61, TEAL);
        for (int i = 0, n = m.some(15, 8); i < n; i++) { float a = TAU * (i + 0.6f * rnd(i, 62)) / n, R = r * (0.22f + 0.66f * rnd(i, 63)), h = (1.6f + 1.9f * rnd(i, 64)) * pop((t - 0.5f - R / r) / 1.4f), x = cos(a) * R, z = sin(a) * R, X1 = 0.45f * (rnd(i, 65) - 0.5f), Z1 = 0.45f * (rnd(i, 66) - 0.5f); if (h <= 0) continue; if (e > 0) broken(m, x, G, z, X1, 1, Z1, h, 0.34f, e, dur - 3, i, CLEAR); else { aim(X1, 1, Z1, a); blade(m, x, G - 0.1f, z, h, 0.34f, 0, i, CLEAR); } }
        flash(m, 0, 0.8f, 0, r * 0.35f, t - 2.7f, 3, 0xD0ECFFFD); ringDust(m, 0, 0, r * 0.85f, e, 12, 20, DUST, 67); splinters(m, 0, 0.6f, 0, e, dur - 3, 34, r, 2.6f, 0.42f, 1, 68, CLEAR);
        if (t > 1 && t < 5) m.sprite(SPARK, true, 0, 1, 0, 2.6f * sin(PI * (t - 1) / 4), 0.4f, GLINT);
    }
    /** The cuts in a body open: long splinters stand out of it on all sides for a blink and break. */
    private static void cuts(MagicMesh m, float t, float dur, float p) {
        float e = t - 4; int n = m.some(10, 6); for (int i = 0; i < n; i++) { float a = i * 2.4f, h = -0.5f + 1.4f * i / n, x = cos(a), z = sin(a), l = (0.9f + 0.6f * rnd(i, 71)) * (0.6f + p * 0.6f) * pop((t - 2.6f) / 1); if (l <= 0) continue; if (e > 0) broken(m, x * 0.25f, h, z * 0.25f, x, 0.5f * h, z, l, 0.09f, e, dur - 4, i, CLEAR); else { aim(x, 0.5f * h, z, a); blade(m, x * 0.2f, h, z * 0.2f, l, 0.11f, 0, i, i % 3 == 0 ? TEAL : CLEAR); } }
        flash(m, 0, 0.2f, 0, 0.8f, t - 2.6f, 2, 0xC0ECFFFD); splinters(m, 0, 0.3f, 0, e, dur - 4, 8, 1.8f, 0.8f, 0.2f, 0, 72, CLEAR);
    }
    // ------------------------------------------------------------------ Shard Rain
    /** A ceiling of glass closes over the place, cracked through; blade after blade breaks out of it, stands in the ground and splinters. */
    private static void rain(MagicMesh m, float t, float dur, float r) {
        float H = 7.6f, fall = dur - 14, in = ease(t / 4); plane(1, 0, 0, 0, 0, 1); bend = 1.5f; pane(m, 0, H, 0, r * 1.12f * in, r * 1.12f, false, m.some(12, 7), 4, smooth(t / 9), t - fall, 0, -0.16f, 0, 0.03f, 14, 81, TEAL); bend = 0;
        for (int w = Math.max(1, (int) ((t - 24) / 5)); w * 5 < Math.min(t + 5, fall); w++) for (int i = 0; i < 4; i++) {
            int id = w * 4 + i; float land = w * 5 + 1.2f * i * 0.8f + 1.5f, e = t - land, a = TAU * (i / 4f + rnd(id, 82) * 0.25f) + w, R = r * (0.15f + 0.80f * rnd(id, 83)), x = cos(a) * R, z = sin(a) * R, l = 1.9f + 1.1f * rnd(id, 84), w0 = 0.30f + 0.12f * rnd(id, 85), tx = 0.22f * (rnd(id, 86) - 0.5f), tz = 0.22f * (rnd(id, 87) - 0.5f); if (e < -4.5f || e > 20) continue;
            float up = e < 0 ? (H - l) * (1 - (e + 4.5f) * (e + 4.5f) / 20.25f) : 0; if (e > 11) { broken(m, x, G, z, tx, 1, tz, l * 0.8f, w0, e - 11, 9, id, CLEAR); continue; }
            aim(-tx, -1, -tz, a + (e < 0 ? e * 0.3f : 0)); blade(m, x + tx * l, up + l * 0.82f, z + tz * l, l, w0, 0, id, i % 2 == 0 ? CLEAR : TEAL); if (e < 0) beam(m, x + tx * l, up + l, z + tz * l, x + tx * l, Math.min(H, up + l + 2.5f), z + tz * l, 0.06f, 0.005f, 0x90E8FFFB); else splinters(m, x, G + 0.15f, z, e, 9, 5, 0.9f, 0.6f, 0.17f, 0, id + 90, CLEAR); if (e > 0 && e < 6) dust(m, x, 0.3f, z, 0.4f + 0.12f * e, id, DUST, 0.5f * (1 - e / 6)); }
    }
    // ------------------------------------------------------------------ Crystal Carapace
    /** Blades spring up on all sides and close over the caster in a pointed shell; it bursts at once, and its largest pieces stay and go round low. */
    private static void carapace(MagicMesh m, float t, float dur, float r) {
        float open = t - 3.4f, H = 2.9f; int n = 11; if (t < 16) for (int i = 0; i < n; i++) { float a = TAU * i / n, R = 1.15f + 0.9f * (1 - ease(t / 2.2f)), x = cos(a), z = sin(a), l = (H - 0.7f * (i % 2)) * pop((t + 0.6f) / 1.8f), in = 0.33f; if (open > 0) broken(m, x * (R + ease(open / 6) * r * 0.6f), G, z * (R + ease(open / 6) * r * 0.6f), x * 0.5f, 1, z * 0.5f, l, 0.40f, open, 12, i, CLEAR); else { aim(-x * in, 1, -z * in, 0); blade(m, x * R, G - 0.1f, z * R, l, 0.42f, 0.04f, i, i % 2 == 0 ? CLEAR : TEAL); } }
        splinters(m, 0, 1.2f, 0, open, 15, 24, r * 1.5f, 1.4f, 0.36f, 1, 101, CLEAR); ringDust(m, 0, 0, r, open, 11, 16, DUST, 102); flash(m, 0, 1.1f, 0, 1.6f, open + 0.3f, 2.4f, 0xD0ECFFFD);
        boolean me = own(m, 0, 0); float u = pop((t - 7) / 6), fall = t - dur + 9; if (u > 0) for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + t * 0.03f, y = (me ? 0.40f : 0.72f) + 0.10f * sin(t * 0.08f + i * 1.9f), k = me ? 0.75f : 1, R = r * 0.58f; if (fall > 0) { broken(m, cos(a) * R, y - 0.5f, sin(a) * R, 0, 1, 0, 1.1f * k, 0.22f, fall, 9, i, CLEAR); continue; } aim(0.25f * cos(a), 1, 0.25f * sin(a), 0.5f * sin(t * 0.05f + i)); shard(m, cos(a) * R, y, sin(a) * R, 1.25f * k * u, 0.62f * k * u, i, 2, i % 2 == 0 ? CLEAR : TEAL); }
    }
    // ------------------------------------------------------------------ Lens Flare
    /** A burning glass as wide as two arms gathers the daylight; at the seventh tick it lets go: a glare, rays in all colours over the ground, and the lens cracks. */
    private static void flare(MagicMesh m, float t, float dur, float p) {
        boolean me = own(m, 0, 0); float x = me ? 2.6f : 2.0f, y = 0.65f, R = (me ? 0.95f : 1.15f) * pop(t / 3), near = me ? 0.42f : 1, e = t - 9, g = t - 7; plane(0, 0, 1, 0, 1, 0);
        if (e < 0) { int S = m.some(14, 8); for (int side = 0; side < 2; side++) for (int j = 0; j < 3; j++) for (int k = 0; k < S; k++) { for (int c = 0; c < 4; c++) { float q = (j + (c > 1 ? 1 : 0)) / 3f, a = TAU * (k + (c == 1 || c == 2 ? 1 : 0)) / S; at(c, x + (side * 2 - 1) * 0.34f * (1 - q * q) * R, y + cos(a) * R * Math.max(0.01f, q), z(a) * R * Math.max(0.01f, q)); } glass(m, 0, 1, 2, 3, side == 0 ? TEAL : CLEAR); if (j == 2 && side == 0) edge(m, 2, 3, 0.045f, WHITE); } }
        else pane(m, x, y, 0, R, R, false, m.some(10, 7), 3, 1, e, 0.10f, 0.06f, 0, 0.10f, dur - 9, 111, CLEAR);
        if (t < 8) for (int i = 0; i < 7; i++) { float a = TAU * i / 7 + 0.3f, k = smooth((t - 1) / 3) * (1 - smooth((t - 6) / 2)), f = frac(t * 0.22f + i * 0.37f), X0 = x - 2.6f, d = 1.9f; beam(m, X0 + 1.2f * f, y + cos(a) * d * (1.15f - 0.6f * f), sin(a) * d * (1.15f - 0.6f * f), x, y + cos(a) * R * 0.5f, sin(a) * R * 0.5f, 0.01f, 0.06f, alpha(0xE0FFFBE0, k)); }
        if (g > 0) { float k = 1 - smooth((g - 1.5f) / 7), L = 2.6f + 2.4f * ease(g / 2.5f); m.light(x + 0.4f, y, 0, 1.7f * near * (0.7f + 0.3f * k), 0xF0FFFDF0, k); m.sprite(SPARK, true, x + 0.4f, y, 0, 2.8f * near * k, 0.2f + 0.03f * t, 0xFFFFFFFF);
            for (int i = 0; i < 7; i++) { float a = -1.25f + 2.5f * i / 6; aim(cos(a), -0.30f, sin(a), 0); spectrum(m, x + 0.2f, y, 0, L, 0.9f, 0.13f, 0.75f * k); } ringDust(m, x, 0, 1.4f, g, 8, 8, DUST, 112); }
    }
    static float z(float a) { return sin(a); }
    // ------------------------------------------------------------------ Glass Wall
    /** Splinters rise and close into one great pane, held by two buttresses and a crest; a light wanders through it until it falls. */
    private static void wall(MagicMesh m, float t, float dur, float len) {
        G = 0.03f; float mid = len / 2, half = len / 2 + 0.12f, H = 1.62f, e = t - dur + 11, u = pop(t / 4); for (int s = -1; s <= 1; s += 2) { plane(1, 0, 0, 0, 1, 0); pane(m, mid, H * (2 * u - 1), 0.56f * s, half, H, true, 8, 3, 0.55f * smooth((t - 4) / 6) + 0.45f * smooth((t - dur + 30) / 18), e - (s + 1) * 0.6f, 0, 0.02f, 0.06f * s, 0.05f, 11, 121 + s, s < 0 ? CLEAR : TEAL); }
        for (int i = 0; i < 9; i++) { boolean post = i < 4; float x = post ? (i < 2 ? -0.22f : len + 0.22f) : mid + (i - 6) * half * 0.42f, z = post ? (i % 2 * 2 - 1) * 0.42f : 0, l = (post ? 3.7f - 0.7f * (i % 2) : 1.0f - 0.16f * Math.abs(i - 6)) * pop((t - (post ? i * 0.5f : 3 + Math.abs(i - 6))) / 3), y = post ? G - 0.1f : H * 2 - 0.05f; if (l <= 0) continue; if (e > 0) { broken(m, x, y, z, 0, 1, 0.02f, l, 0.26f, e, 11, i, CLEAR); continue; } aim(post ? (i < 2 ? -0.10f : 0.10f) : 0.09f * (i - 6), 1, post ? 0.10f * (i % 2 * 2 - 1) : 0, post ? 0.6f : 0); blade(m, x, y, z, l, post ? 0.28f : 0.20f, 0, i, i % 2 == 0 ? CLEAR : TEAL); }
        splinters(m, mid, 0.2f, 0, t, 12, 14, half + 1.2f, 1.1f, 0.26f, 1, 124, CLEAR); for (int i = 0; i < 5 && t < 9; i++) dust(m, len * i / 4f, 0.35f, 0, 0.5f + 0.09f * t, i, DUST, 0.6f * (1 - t / 9));
        float g = frac(t / 40); if (t > 6 && e < 0 && g < 0.35f) { g /= 0.35f; m.sprite(SPARK, true, len * g, 0.5f + 2.3f * g, m.eye(2) > 0 ? 0.62f : -0.62f, 0.55f * sin(PI * g), 0.4f, GLINT); }
    }
    // ------------------------------------------------------------------ Stained Glass Field
    static final int[] WARM = {0xFFFF6A5A, 0xFFFFC24A, 0xFFFFF0B0, 0xFFE0508A, 0xFFFF9440}, COOL = {0xFF4A8CFF, 0xFF58E0D0, 0xFFB08CFF, 0xFFD0F4FF, 0xFF3CC47A};
    /** Seven tall panes of coloured glass lean in round the place; the light falls through them and paints the floor, and the painted light turns. */
    private static void stained(MagicMesh m, float t, float dur, float r) {
        int n = 7; float R = r * 1.0f, H = 2.0f, fall = dur - 12; for (int i = 0; i < n; i++) { float a = TAU * i / n, c = cos(a), s = sin(a), u = pop((t - i * 0.7f) / 4), e = t - fall - 0.7f * (i * 3 % n); int[] set = i % 2 == 0 ? WARM : COOL; plane(-s, 0, c, -0.16f * c, 0.985f, -0.16f * s);
            hues = set; pane(m, c * R, G + H * (2 * u - 1), s * R, 1.05f, H, true, 8, 4, 1, e, -c * 0.03f, 0.03f, -s * 0.03f, 0.06f, 12, 131 + i, CLEAR); hues = null; if (t < 7) dust(m, c * R, 0.3f, s * R, 0.8f + 0.08f * t, i, DUST, 0.6f * (1 - t / 7));
            if (e < 0 && t > 5) { float k = smooth((t - 5) / 5) * (0.8f + 0.2f * sin(t * 0.63f)); for (int j = 0; j < 4; j++) { float q = (j - 1.5f) * 0.46f, w = 0.05f * sin(t * 0.05f + i + j), x0 = c * R * 0.93f - s * q, z0 = s * R * 0.93f + c * q, x1 = c * R * 0.28f - s * (q * 0.8f + w), z1 = s * R * 0.28f + c * (q * 0.8f + w); int col = set[(i + j) % 5]; m.point(x0, G + 0.02f, z0, 0.25f, alpha(col, 0.85f * k)); m.point(x1, G + 0.02f, z1, 0.20f, alpha(col, 0.05f * k)); m.blade(SOFT, true, 0, 0.5f, -s, 0, c); if (j % 3 == 0) beam(m, c * R * 0.97f - s * q, 2.7f, s * R * 0.97f + c * q, c * R * 0.45f - s * q, G, s * R * 0.45f + c * q, 0.22f, 0.32f, alpha(col, 0.30f * k)); } } }
        float beat = t % 10; if (t > 8 && t < fall) splinters(m, 0, 1.2f, 0, beat, 9, 10, r * 0.8f, 0.8f, 0.2f, 1, 141 + (int) (t / 10), TEAL);
    }
    // ------------------------------------------------------------------ Shattered Sky
    /** The sky itself turns to glass, wider than the field. It cracks from its middle, long before it falls; at each of the three blows a ring of it breaks out and comes down in blades as long as houses. */
    private static void ultimate(MagicMesh m, float t, float dur, float r) {
        float H = 12.5f, in = smooth(t / 70), crack = smooth((t - 55) / 80); plane(1, 0, 0, 0, 0, 1); int S = m.some(14, 9); float shake = t > 125 && t < 140 ? 0.06f * sin(t * 2.6f) : 0;
        for (int k = 0; k < 4; k++) { float at = k == 3 ? 140 : k == 2 ? 150 : 160, grow = clamp(in * 4 - k); if (grow <= 0) continue; only = k; bend = 5.5f; pane(m, 0, H + shake - 0.4f * (3 - k) + 3 * (1 - grow), 0, r * 1.1f * (0.9f + 0.1f * grow), r * 1.1f, false, S, 4, crack, t - at, 0, -0.24f, 0, 0.012f, 26, 151, k % 2 == 0 ? CLEAR : TEAL); } only = -1; bend = 0;
        if (t > 20 && t < 140) for (int i = 0; i < 6; i++) { float a = i * 2.4f + 0.4f, R = r * (0.35f + 0.08f * i), k = smooth((t - 20 - i * 8) / 20) * (1 - smooth((t - 132) / 8)) * 0.22f; beam(m, cos(a) * R * 0.8f, H - 2, sin(a) * R * 0.8f, cos(a) * R, 0, sin(a) * R, 0.3f, 0.7f, alpha(0xFFD8FFF6, k)); m.sign(SOFT, true, cos(a) * R, G + 0.02f, sin(a) * R, 0, 1, 0, 1.6f, 0, alpha(0xFFD8FFF6, k)); }
        for (int i = 0; i < 14 && t > 60 && t < 140; i++) { float e = (t - 60 + i * 3.7f) % 26, y = H - 1 - 0.05f * e * e; int id = i + 14 * (int) ((t - 60 + i * 3.7f) / 26); float a = id * 2.4f, R = r * (0.2f + 0.75f * rnd(id, 152)); if (y < 0.1f) continue; aim(cos(a + e * 0.3f), sin(e * 0.3f), sin(a), e * 0.2f); shard(m, cos(a) * R, y, sin(a) * R, 0.55f, 0.3f, id, 1, CLEAR); }
        for (int b = 0; b < 3; b++) { float at = 140 + 10 * b; if (t < at - 6 || t > at + 48) continue; int n = m.some(9, 5); for (int i = 0; i < n; i++) { int id = b * 9 + i; float a = TAU * (i + 0.33f * b + 0.3f * rnd(id, 153)) / n, R = r * (b == 0 ? 0.82f : b == 1 ? 0.56f : 0.33f) * (0.88f + 0.24f * rnd(id, 154)), l = (5.2f + 3.2f * rnd(id, 155)) * (b == 0 ? 1.2f : 1), w = 0.85f + 0.35f * rnd(id, 156), e = t - at - 1.2f * rnd(id, 157), x = cos(a) * R, z = sin(a) * R, tx = 0.40f * (rnd(id, 158) - 0.5f) + 0.12f * cos(a), tz = 0.40f * (rnd(id, 159) - 0.5f) + 0.12f * sin(a); if (e < -5) continue; float up = e < 0 ? (H - l * 0.5f) * (1 - (e + 5) * (e + 5) / 25) : 0, gone = e - 26 - 6 * rnd(id, 160);
                if (gone > 0) { if (gone < 14) broken(m, x, G, z, tx, 1, tz, l * 0.8f, w, gone, 14, id, CLEAR); continue; } aim(-tx, -1, -tz, a); blade(m, x + tx * l * 0.8f, up + l * 0.80f, z + tz * l * 0.8f, l, w, 0, id, i % 2 == 0 ? CLEAR : TEAL); aim(-tx, -1, -tz, a); if (e < 0) beam(m, x + tx * l, up + l, z + tz * l, x + tx * l, up + l + 4, z + tz * l, 0.2f, 0.01f, 0x80E8FFFB); if (e > 0 && e < 9) { for (int j = 0; j < 2; j++) dust(m, x + (j - 0.5f) * w * 2, 0.4f + 0.06f * e, z, 0.8f + 0.2f * e, id + j, DUST, 0.7f * (1 - e / 9)); splinters(m, x, 0.3f, z, e, 9, 4, 2, 1.2f, 0.34f, 1, id, CLEAR); } }
            ringDust(m, 0, 0, r * (0.85f - 0.25f * b), t - at, 14, 16, DUST, 165 + b); }
    }
}
