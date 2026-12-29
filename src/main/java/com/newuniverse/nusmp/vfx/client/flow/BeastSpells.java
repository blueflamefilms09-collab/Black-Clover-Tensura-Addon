package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Beast Magic: dense mana that takes the shape of an animal's limbs round the caster's own. Tawny gold fur in torn layers over a dark violet ground, claws and horn of ivory. No fire, no gore. */
final class BeastSpells extends MagicArt {
    private static final String[] PAGES = {"bear_claw", "holy_howling", "cheetah_charge", "holy_hunting", "bogeyman", "lions_roar",
        "beast_charge", "beast_form", "feral_claws", "pack_hunt", "tiger_pounce", "hawk_eye", "spirit_beast_summon", "primal_beast_form", "ultimate_beast"};
    private static final int BEAR = 0, HOWL = 1, CHEETAH = 2, HUNT = 3, BOGEY = 4, ROAR = 5;
    static final int WHITE = 0xFFFFFFFF, INK = 0xFF1A0E24, DUST = 0xFF8E7F70, MUD = 0xFF5A4238;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_beast");
    /** The ground in the frame being drawn. */
    static float G = -1.5f;
    static final PaintFigure PAW = new PaintFigure("beast_paw", KIT), SAINT = new PaintFigure("beast_saint", KIT), LEG = new PaintFigure("beast_leg", KIT),
        MASK = new PaintFigure("beast_mask", KIT), SICKLE = new PaintFigure("beast_sickle", KIT), BOGE = new PaintFigure("beast_bogey", KIT), BARM = new PaintFigure("beast_barm", KIT), MAW = new PaintFigure("beast_maw", KIT);
    @Override String[] pages() { return PAGES; }
    /** How far into its movement a drawing starts: the pose is already struck, so that the blow falls one or two ticks after the damage. */
    private static final float[] AHEAD = {1.3f, 1.8f, 0, 1.2f, 3.5f, 1.4f};
    private final BeastMore more = new BeastMore();
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        if (spell > ROAR) return more.cast(m, spell - ROAR - 1, t, dur, len, p); G = -1.5f; float a = t; t += AHEAD[spell]; dur += AHEAD[spell];
        switch (spell) { case BEAR -> bear(m, t, dur, len); case HOWL -> howl(m, t, dur, len); case CHEETAH -> { G = -1; cheetah(m, t, dur, len); } case HUNT -> { G = -1; hunt(m, t, dur, len); } case ROAR -> roar(m, t, dur, len); default -> { return false; } }
        if (spell == BEAR || spell == HOWL || spell == ROAR) foes(m, a, 1.5f, 0.45f, 1.05f, spell == BEAR ? GASH : -1, spell == HOWL ? PALE : GOLD); return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        if (spell > ROAR) return more.zone(m, spell - ROAR - 1, t, dur, r); G = 0.03f; float a = AHEAD[spell];
        switch (spell) { case BOGEY -> { bogey(m, t + a, dur + a, r); foes(m, t, 1.6f, 0, 9, -1, NIGHT); } case CHEETAH -> legs(m, t, dur); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { return spell > ROAR && more.burst(m, spell - ROAR - 1, t, dur, p); }
    /** The cheetah's legs are worn: they turn with the body. So are the form, the hawk's brow and the primal maw. */
    @Override boolean turns(int spell) { return spell == CHEETAH || spell > ROAR && more.turns(spell - ROAR - 1); }
    @Override boolean caster(int spell) { return spell > ROAR && more.caster(spell - ROAR - 1); }
    @Override float seek(int spell, int part, float size) { return switch (spell) { case BEAR -> 4; case HOWL -> 10; case ROAR -> 7; case BOGEY -> size; case CHEETAH, HUNT -> 0; default -> more.seek(spell - ROAR - 1, part, size); }; }
    @Override float blow(int spell, float dur) { return spell > ROAR ? more.blow(spell - ROAR - 1, dur) : spell == CHEETAH ? -1 : 1.5f; }
    /** On whoever was struck, as far as the beast reaches: short gashes across, fur that flies, dust at their feet; nothing out of a body. {@code slow} ticks for each block of way, {@code wide} half the opening of the cone. */
    static void foes(MagicMesh m, float t, float hit, float slow, float wide, int pic, int fur) {
        for (int i = 0, k = Math.min(SITE.foes, 4); i < k; i++) { if (SITE.friend[i]) continue; float x = SITE.x[i], z = SITE.z[i], d = (float) Math.sqrt(x * x + z * z); if (wide < 4 && (x < 0 || Math.abs(Math.atan2(z, x)) > wide)) continue; struck(m, x, SITE.y[i] + 0.55f * SITE.high[i], z, SITE.high[i] / 2, t - hit - Math.min(4, slow * Math.max(0, d - 2)), pic, fur, i); }
    }
    /** One of them: {@code y} the middle of the body, {@code s} its size (1 = as high as a player). */
    static void struck(MagicMesh m, float x, float y, float z, float s, float e, int pic, int fur, int salt) {
        if (e < -0.4f || e > 13) return; float a = m.eye(0) - x, b = m.eye(2) - z, l = 1 / Math.max(0.1f, (float) Math.sqrt(a * a + b * b)); a *= l; b *= l;
        if (pic >= 0 && e < 9) for (int i = 0; i < 3; i++) { float o = (i - 1) * 0.30f, go = ease((e + 0.5f) / 1.3f); for (int k = 0; k <= 5; k++) { float f = k / 5f * go, w = (0.62f - 1.25f * f - o * 0.6f) * s, out = (0.42f + 0.16f * sin(PI * f)) * s; to(x + a * out - b * w, y + (0.72f - 1.35f * f + o * 0.6f) * s, z + b * out + a * w, 0.11f * s * sin(PI * (0.08f + 0.84f * f))); } stroke(m, pic, clamp((e - 2.5f) / 6), WHITE); }
        tufts(m, x + a * 0.3f, y, z + b * 0.3f, e, 13, 8, 1.2f * s, 0.32f, fur, 91 + salt); ringDust(m, x, z, 0.7f * s, e, 9, 5, 93 + salt);
    }

    // ------------------------------------------------------------------ fur, strokes, pieces
    static final int GOLD = 0, UNDER = 1, PALE = 2, NIGHT = 3, GASH = 0, HOLY = 1, ROARS = 2;
    static final float WU = 443.5f / 512, WV = 451.5f / 512;
    private static final float[] SEE = new float[10], Q = new float[20]; private static final int[] C = new int[4];
    static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }
    /** The caster's own eyes see it: the parts round the head are left out and the edges of the view get theirs. */
    static boolean own(MagicMesh m, float x, float z) { return Math.abs(m.eye(0) - x) < 0.7f && Math.abs(m.eye(2) - z) < 0.6f; }
    /** One torn tuft: root at x y z, along d (any length), bending down by {@code droop}; flat to the eye, its tips broken. */
    static void lock(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float len, float w, float droop, int kind, int tone) {
        if (len < 0.02f) return; float l = 1 / Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); dx *= l; dy *= l; dz *= l;
        for (int k = 0; k <= 2; k++) { float f = k / 2f, X = x + dx * len * f, Y = Math.max(G + 0.01f, y + dy * len * f - droop * len * f * f), Z = z + dz * len * f, ty = dy - 2 * droop * f, vx = m.eye(0) - X, vy = m.eye(1) - Y, vz = m.eye(2) - Z, sx = ty * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - ty * vx, q = 0.5f * w * (1 + 0.25f * f) / Math.max(1e-4f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz)), v = (447.5f - 63 * f) / 512;
            m.node(X - sx * q, Y - sy * q, Z - sz * q, (32 * kind + 0.5f) / 512, v, tone); m.node(X + sx * q, Y + sy * q, Z + sz * q, (32 * kind + 31.5f) / 512, v, tone); }
        m.net(KIT, false, 2);
    }
    /** A pelt round a limb from a to b: rows of tufts, the front ones over the ones behind, dark underneath and light on top, all combed back towards a and lifted by {@code lift}. */
    static void pelt(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float r0, float r1, int rows, int per, float len, int kind, float lift, float t) {
        float dx = bx - ax, dy = by - ay, dz = bz - az, l = 1 / Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); dx *= l; dy *= l; dz *= l; float h = Math.max(1e-3f, (float) Math.sqrt(dx * dx + dz * dz)), sx = h < 0.01f ? 1 : -dz / h, sz = h < 0.01f ? 0 : dx / h, ux = -dy * sz, uy = dx * sz - dz * sx, uz = dy * sx; if (uy < 0) { ux = -ux; uy = -uy; uz = -uz; }
        for (int i = 0; i < rows; i++) for (int k = 0; k < per; k++) { float f = (i + 0.5f) / rows, a = TAU * (k + 0.5f * (i % 2) + 0.35f * (rnd(i * 9 + k, 3) - 0.5f)) / per, c = cos(a), s = sin(a), r = mix(r0, r1, f), ox = sx * c + ux * s, oy = uy * s, oz = sz * c + uz * s, up = lift * (0.8f + 0.5f * rnd(i * 9 + k, 5)) + 0.10f * sin(t * 0.55f + i * 1.3f + k);
            lock(m, ax + (bx - ax) * f + ox * r, ay + (by - ay) * f + oy * r, az + (bz - az) * f + oz * r, -dx + ox * up, -dy + oy * up, -dz + oz * up, len * (0.75f + 0.5f * rnd(i * 9 + k, 4)), len * 0.62f, 0.12f, (i + k) % 3 == 0 && kind == GOLD ? UNDER : kind, shade(WHITE, s > 0 ? 1 : 0.72f)); }
    }
    private static final int MOST = 40;
    static final float[] PX = new float[MOST], PY = new float[MOST], PZ = new float[MOST], PW = new float[MOST]; private static int n;
    static void to(float x, float y, float z, float w) { if (n < MOST) { PX[n] = x; PY[n] = y; PZ[n] = z; PW[n++] = Math.max(0, w); } }
    /** A dry torn stroke through the points given, its torn end last; {@code eat} 0..1 breaks it off from its start. */
    static void stroke(MagicMesh m, int pic, float eat, int tone) {
        int c = n; n = 0; if (c < 2 || eat >= 1) return; int from = Math.min(c - 2, (int) (eat * c));
        for (int i = from; i < c; i++) { int a = Math.max(0, i - 1), b = Math.min(c - 1, i + 1); float dx = PX[b] - PX[a], dy = PY[b] - PY[a], dz = PZ[b] - PZ[a], vx = m.eye(0) - PX[i], vy = m.eye(1) - PY[i], vz = m.eye(2) - PZ[i], sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx, q = PW[i] * (i == from && from > 0 ? 0.3f : 1) / Math.max(1e-4f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz)), u = (132 * pic + 0.5f + 127 * i / (c - 1f)) / 512;
            m.node(PX[i] - sx * q, PY[i] - sy * q, PZ[i] - sz * q, u, 450.5f / 512, tone); m.node(PX[i] + sx * q, PY[i] + sy * q, PZ[i] + sz * q, u, 481.5f / 512, tone); }
        m.net(KIT, false, 2);
    }
    /** A figure from Blender, its front along F, its top towards U, each side lit as it turns to the sky; bends set before are used and cleared. {@code flip} -1 mirrors it. */
    static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float fx, float fy, float fz, float ux, float uy, float uz, float size, float flip) {
        float l = 1 / Math.max(1e-4f, (float) Math.sqrt(fx * fx + fy * fy + fz * fz)); fx *= l; fy *= l; fz *= l; float Xx = uy * fz - uz * fy, Xy = uz * fx - ux * fz, Xz = ux * fy - uy * fx; l = 1 / Math.max(1e-4f, (float) Math.sqrt(Xx * Xx + Xy * Xy + Xz * Xz)); Xx *= l; Xy *= l; Xz *= l;
        float Yx = fy * Xz - fz * Xy, Yy = fz * Xx - fx * Xz, Yz = fx * Xy - fy * Xx; int from = m.quads(); f.draw(m, 0, 0, 0, size, 0, 0, -99, 99, 1, WHITE); PaintFigure.rest();
        for (int p = from * 12; p < m.quads() * 12; p += 3) { float a = m.pos[p] * flip, b = m.pos[p + 1], c = m.pos[p + 2]; m.pos[p] = x + Xx * a + Yx * b + fx * c; m.pos[p + 1] = y + Xy * a + Yy * b + fy * c; m.pos[p + 2] = z + Xz * a + Yz * b + fz * c; }
        for (int i = from; i < m.quads(); i++) { int p = i * 12; float ax = m.pos[p + 3] - m.pos[p], ay = m.pos[p + 4] - m.pos[p + 1], az = m.pos[p + 5] - m.pos[p + 2], bx = m.pos[p + 9] - m.pos[p], by = m.pos[p + 10] - m.pos[p + 1], bz = m.pos[p + 11] - m.pos[p + 2], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx; l = 1 / Math.max(1e-9f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz)); if (nx * (m.eye(0) - m.pos[p]) + ny * (m.eye(1) - m.pos[p + 1]) + nz * (m.eye(2) - m.pos[p + 2]) < 0) l = -l;
            float k = 0.66f + 0.46f * clamp(0.42f - 0.30f * nx * l + 0.66f * ny * l + 0.28f * nz * l); for (int c = i * 4; c < i * 4 + 4; c++) m.col[c] = shade(m.col[c], k); }
    }
    /** It comes apart into what it is made of: everything drawn since {@code from} breaks into its boxes and tufts, which are thrown a little, turn, get small and are gone. {@code k} 0 whole .. 1 gone; run backwards it is how the shape draws together. */
    static void tear(MagicMesh m, int from, float k, float wx, float wy, float wz) {
        if (k <= 0) return; if (k > 1) k = 1;
        for (int i = from, g = 0; i < m.quads(); i += 5, g++) { int a = i * 12, b = Math.min(m.quads(), i + 5) * 12; float cx = 0, cy = 0, cz = 0, c = (b - a) / 3f; for (int p = a; p < b; p += 3) { cx += m.pos[p]; cy += m.pos[p + 1]; cz += m.pos[p + 2]; } cx /= c; cy /= c; cz /= c;
            float q = clamp((k - 0.45f * rnd(g, 61)) / 0.55f); if (q <= 0) continue; float s = 1 - q * q, u = q * (0.6f + 0.8f * rnd(g, 62)), co = cos(q * 2.4f * (rnd(g, 63) - 0.5f) * 2), si = sin(q * 2.4f * (rnd(g, 63) - 0.5f) * 2), mx = wx * u + 0.7f * u * (rnd(g, 64) - 0.5f), my = wy * u + 0.9f * u - 1.5f * u * u, mz = wz * u + 0.7f * u * (rnd(g, 65) - 0.5f);
            for (int p = a; p < b; p += 3) { float x = m.pos[p] - cx, y = m.pos[p + 1] - cy, z = m.pos[p + 2] - cz; m.pos[p] = cx + mx + (x * co - y * si) * s; m.pos[p + 1] = Math.max(G + 0.02f, cy + my + (x * si + y * co) * s); m.pos[p + 2] = cz + mz + z * s; } }
    }
    static void dust(MagicMesh m, float x, float y, float z, float half, int i, float left) { m.sprite(SMOKE, false, x, y, z, half, i * 1.7f, alpha(blend(DUST, MUD, rnd(i, 9)), left)); }
    static void ringDust(MagicMesh m, float x, float z, float r, float e, float life, int many, int salt) { for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = e / (life * (0.7f + 0.3f * rnd(i, salt))); if (q >= 1 || q < 0) continue; float a = TAU * (i + rnd(i, salt + 1)) / k, d = r * (0.6f + 0.6f * ease(q)); dust(m, x + cos(a) * d, G + 0.15f + 0.5f * q, z + sin(a) * d, r * (0.12f + 0.20f * q), i, 0.7f * (1 - q)); } }
    /** Clods of earth with a green side, thrown up, falling, rolling out. */
    static void clods(MagicMesh m, float x, float z, float dx, float dz, float far, float up, float size, float e, float life, int many, int salt) {
        if (e < 0 || e > life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = 2.4f * (rnd(i, salt) - 0.5f) + (dx == 0 && dz == 0 ? TAU * i / k : (float) Math.atan2(dz, dx)), T = 5 + 4 * rnd(i, salt + 1), q = Math.min(1.25f, e / T), d = far * (0.35f + 0.65f * rnd(i, salt + 2)) * q, s = size * (0.5f + rnd(i, salt + 3)) * (1 - smooth((e - life * 0.65f) / (life * 0.35f))), y = Math.max(G + s * 0.5f, G + up * (0.5f + 0.7f * rnd(i, salt + 4)) * 4 * q * (1 - q) + s * 0.5f), g = q < 1 ? e * 0.5f + i : i, X = x + cos(a) * d, Z = z + sin(a) * d, c = cos(g) * s * 0.5f, o = sin(g) * s * 0.5f;
            cube(m, X, y, Z, c, o, s * 0.5f, i % 3 == 0 ? 0xFF5E8A3A : 0xFF6E4E34); }
    }
    static void cube(MagicMesh m, float x, float y, float z, float c, float o, float h, int col) {
        for (int j = 0; j < 5; j++) { for (int k = 0; k < 4; k++) { float a = k == 1 || k == 2 ? 1 : -1, b = k > 1 ? 1 : -1, p = j == 0 ? a : j == 1 ? 1 : j == 2 ? -a : j == 3 ? -1 : a, q = j == 0 ? b : j == 1 ? a : j == 2 ? 1 : j == 3 ? -a : -1, v = j == 0 ? 1 : b; Q[k * 5] = x + p * c - q * o; Q[k * 5 + 1] = y + v * h; Q[k * 5 + 2] = z + p * o + q * c; Q[k * 5 + 3] = WU; Q[k * 5 + 4] = WV; C[k] = shade(col, j == 0 ? 1.15f : 0.62f + 0.12f * j); } m.face(KIT, false, Q, C); }
    }
    /** Four furrows torn into the ground, side by side, from x0 z0 to x1 z1: earth, dark in the middle. */
    static void furrows(MagicMesh m, float x0, float z0, float x1, float z1, int many, float gap, float w, float go, float left) {
        if (go <= 0.02f || left <= 0) return; float dx = x1 - x0, dz = z1 - z0, l = 1 / Math.max(1e-3f, (float) Math.sqrt(dx * dx + dz * dz)), sx = -dz * l, sz = dx * l;
        for (int i = 0; i < many; i++) { float o = (i - (many - 1) / 2f) * gap, at = 0.10f * rnd(i, 71); for (int pass = 0; pass < 2; pass++) { for (int k = 0; k <= 5; k++) { float f = at + (1 - at - 0.12f * rnd(i, 72)) * go * k / 5f, q = w * (pass == 0 ? 1.7f : 0.8f) * left * (k == 0 || k == 5 ? 0.1f : 0.8f + 0.4f * rnd(i * 6 + k, 73)), b = o + 0.05f * sin(k * 2.2f + i); m.node(x0 + dx * f + sx * (b - q), G + 0.008f + 0.004f * pass, z0 + dz * f + sz * (b - q), WU, WV, pass == 0 ? 0xFF6E4E34 : 0xFF24161E); m.node(x0 + dx * f + sx * (b + q), G + 0.008f + 0.004f * pass, z0 + dz * f + sz * (b + q), WU, WV, pass == 0 ? 0xFF6E4E34 : 0xFF24161E); } m.net(KIT, false, 2); } }
    }
    /** Loose tufts of fur that drift off, fall and lie. */
    static void tufts(MagicMesh m, float x, float y, float z, float e, float life, int many, float far, float size, int kind, int salt) {
        if (e < 0 || e > life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * (i + rnd(i, salt)) / k, q = e / life, d = far * (0.4f + 0.6f * rnd(i, salt + 1)) * ease(q * 1.6f), h = y + (0.9f * rnd(i, salt + 2)) * ease(q * 3) - 0.055f * e * e * (0.5f + 0.5f * rnd(i, salt + 3)) * 0.5f, s = size * (0.6f + 0.8f * rnd(i, salt + 4)) * (1 - smooth((q - 0.6f) / 0.4f)), g = e * 0.35f * (rnd(i, salt + 5) - 0.5f) * 2 + i; lock(m, x + cos(a) * d, Math.max(G + 0.05f, h), z + sin(a) * d, cos(a) * cos(g), sin(g), sin(a) * cos(g), s, s * 0.52f, 0.1f, kind + 4, WHITE); }
    }
    static float key(float t, float t0, float a, float t1, float b, float t2, float c) { return t < t1 ? mix(a, b, smooth((t - t0) / (t1 - t0))) : mix(b, c, smooth((t - t1) / (t2 - t1))); }

    // ------------------------------------------------------------------ Bear Claw
    private static final float[] D = new float[3];
    /** Where the right arm points (as the pose of the player): thrown back over the shoulder, torn down across the front. */
    private static void swipe(float t) { float a = smooth(t / 1.5f), b = ease((t - 1.9f) / 1.5f), c = smooth((t - 9) / 8); D[0] = mix(mix(mix(0.35f, -0.30f, a), 0.95f, b), 0.35f, c); D[1] = mix(mix(mix(-0.5f, 0.80f, a), -0.42f, b), -0.85f, c) + 0.55f * sin(PI * clamp(b)) * (b < 1 ? 1 : 0); D[2] = mix(mix(mix(0.45f, 0.62f, a), -0.30f, b), 0.12f, c); }
    /** Both forearms are a bear's: the left one claws into the ground to brace, the right one is thrown back and torn down across the front; four gashes stand in the air where the claws went, and the ground is ripped on. */
    private static void bear(MagicMesh m, float t, float dur, float len) {
        float grow = ease((t + 0.6f) / 1.8f), end = clamp((t - 9.5f) / 7.5f), hit = t - 2.7f; boolean mine = own(m, 0, 0);
        for (int s = 1; s >= -1; s -= 2) {
            float x, y, z, size; if (s > 0) { swipe(t); size = (0.040f + 0.017f * ease((t - 1.6f) / 1.4f)) * mix(0.55f, 1, grow); } else { float k = ease((t + 0.3f) / 1.6f); D[0] = 0.72f; D[1] = mix(-0.2f, -0.86f, k); D[2] = -0.52f; size = 0.040f * mix(0.5f, 1, grow); }
            x = D[0] * 0.30f; y = -0.10f + D[1] * 0.30f; z = s * 0.40f + D[2] * 0.30f; if (mine) { size *= 0.62f; if (s > 0) { float a = ease((t - 1.9f) / 1.5f), b = smooth((t - 4.2f) / 2.5f); x = mix(0.95f, 0.85f, b); y = mix(mix(0.40f, -0.42f, a), -0.78f, b); z = mix(mix(1.35f, 0.62f, a), 1.02f, b); D[0] = mix(D[0], 0.95f, b); D[1] = mix(D[1], 0.18f, b); D[2] = mix(D[2], -0.35f, b); } else { x = 0.95f; y = -0.62f; z = -1.05f; D[1] = -0.25f; D[2] = 0.15f; } } int from = m.quads();
            float open = s > 0 ? key(t, 0, 0.1f, 1.6f, -0.35f, 3.2f, 0.45f) : 0.35f; PaintFigure.rest(); PaintFigure.bend(1, s > 0 ? key(t, 0, 0, 1.6f, -0.45f, 3.0f, 0.30f) : -0.35f, 0, 0); PaintFigure.bend(2, open, 0, 0);
            float ux = -D[1] * D[0] * 0.8f + (s > 0 ? 0 : 0.5f), uy = 1, uz = s * 0.45f; fig(m, PAW, x, y, z, D[0], D[1], D[2], ux, uy, uz, size, s);
            float l = 17 * size, b = mine ? 0.45f : 0; pelt(m, x + D[0] * l * b, y + D[1] * l * b, z + D[2] * l * b, x + D[0] * l, y + D[1] * l, z + D[2] * l, 5.5f * size, 7.0f * size, mine ? 2 : 4, 7, 9 * size, GOLD, 0.42f, t);
            if (t < 2) tear(m, from, 1 - grow, -0.8f, -0.4f, s * 0.9f); tear(m, from, end, -0.3f, 0.2f, s * 0.5f);
        }
        // four gashes, a little apart, each bent like the way of a claw
        if (hit > -0.6f && t < 13) { float go = ease((hit + 0.6f) / 1.3f), eat = clamp((t - 5.5f) / 6.5f); for (int i = 0; i < 4; i++) { float o = (i - 1.5f) * 0.42f, big = i == 1 || i == 2 ? 1 : 0.78f; for (int k = 0; k <= 9; k++) { float f = k / 9f * go, a = -1.15f + 2.3f * f; to(1.35f + 1.55f * cos(a * 0.9f) + 0.10f * i, 0.15f - 1.35f * sin(a) * big + o * 0.75f, -1.45f * sin(a) * big - o * 0.9f, 0.20f * big * (float) Math.pow(sin(PI * clamp(0.06f + 0.9f * f)), 0.7)); } stroke(m, GASH, eat, WHITE); } }
        furrows(m, 2.2f, 0.1f, 4.6f, -1.5f, 4, 0.30f, 0.055f, ease(hit / 2.5f), 1 - smooth((t - dur + 5) / 5)); clods(m, 2.6f, -0.3f, 0.8f, -0.5f, 2.6f, 1.0f, 0.24f, hit, 12, 9, 81); ringDust(m, 2.6f, -0.5f, 0.9f, hit, 9, 7, 83);
        furrows(m, 0.75f, -0.85f, 1.25f, -1.1f, 3, 0.14f, 0.03f, ease((t - 0.8f) / 1), 1 - smooth((t - dur + 5) / 5)); clods(m, 0.95f, -0.95f, 0, 0, 0.7f, 0.5f, 0.13f, t - 1, 9, 5, 85);
        tufts(m, 2.2f, -0.3f, -0.4f, hit, 13, 12, 1.7f, 0.34f, GOLD, 87);
    }

    // ------------------------------------------------------------------ Holy Howling
    private static final float[] HX = {0.25f, 0.45f, 0.45f, 0.65f, 0.65f}, HY = {1.75f, 1.05f, 1.05f, -0.15f, -0.15f}, HZ = {0, 1.35f, -1.35f, 1.75f, -1.75f}, OX = {1.75f, 1.75f, 1.75f, 1.7f, 1.7f}, OY = {1.02f, 0.62f, 0.62f, -0.42f, -0.42f}, OZ = {0, 1.38f, -1.38f, 1.36f, -1.36f};
    /** Five pale heads of one beast rise on maned necks out of the caster's back, rear up together and howl: the sound goes out as torn arcs along the ground, higher to the sides, and rips up the turf. */
    private static void howl(MagicMesh m, float t, float dur, float len) {
        float up = ease((t + 0.4f) / 2.4f), rear = span(t, 0, 2, 2.6f, 3.8f), wail = span(t, 2.9f, 4, 14, 18), end = clamp((t - dur + 9) / 9), hit = t - 3.2f; boolean mine = own(m, 0, 0); int from = m.quads();
        for (int i = 0; i < 5; i++) { int s = i % 2 == 1 ? 1 : -1; float sway = 0.05f * sin(t * 0.9f + i * 1.7f), shake = wail * 0.022f * sin(t * 4.1f + i), k = up * (0.85f + 0.15f * smooth((t - 0.3f * i) / 2)), x = (mine ? OX[i] : HX[i]) - 0.42f * rear + 0.16f * wail, y = (mine ? OY[i] : HY[i]) + 0.28f * rear + sway * 0.5f + shake, z = (mine ? OZ[i] : HZ[i]) * (1 + 0.06f * wail) + sway, rx = mine ? 0.9f : -0.18f, ry = mine ? y - 1.0f : -0.35f, rz = mine ? z * 1.5f : z * 0.12f, aim = 0.85f * rear + 0.16f * wail + (i == 0 ? 0 : i < 3 ? 0.05f : 0.16f); x = mix(rx, x, k); y = mix(ry, y, k); z = mix(rz, z, k);
            // the neck: bent out from the back, a mane along it
            float mx = mix(rx, x, 0.45f) - 0.42f, my = mix(ry, y, 0.55f) + 0.12f, mz = mix(rz, z, 0.62f) * 1.12f; float X0 = rx, Y0 = ry, Z0 = rz; if (!mine) for (int j = 1; j <= 3; j++) { float f = j / 3f, a = (1 - f) * (1 - f), b = 2 * f * (1 - f), c = f * f, X = rx * a + mx * b + x * c, Y = ry * a + my * b + y * c, Z = rz * a + mz * b + z * c; pelt(m, X0, Y0, Z0, X, Y, Z, 0.20f + 0.02f * j, 0.22f + 0.02f * j, 2, 6, 0.40f, PALE, 0.28f, t + i); X0 = X; Y0 = Y; Z0 = Z; }
            PaintFigure.rest(); PaintFigure.bend(1, 0.10f + 0.62f * wail + 0.05f * sin(t * 3 + i), 0, 0); fig(m, SAINT, x, y, z, 1, aim, (i == 0 ? 0 : s * (i < 3 ? 0.20f : 0.24f)) * (mine ? -0.4f : 1), 0, 1, s * (i == 0 ? 0 : 0.18f), (mine ? 0.046f : 0.066f) * mix(0.5f, 1, k) * (i == 0 ? 1.12f : 1), 1); }
        if (t < 2.4f) tear(m, from, 0.9f * (1 - up), -0.4f, -0.8f, 0); tear(m, from, end, 0.5f, 0.2f, 0);
        // the howl: arcs one behind the other, torn into pieces, low in front and standing up at the sides
        for (int w = 0; w < 5; w++) { float e = hit - 1.9f * w, f = clamp(e / 7.5f), R = 1.3f + (len - 1.0f) * (1 - (1 - f) * (1 - f)); if (e <= 0 || f >= 1) continue; float big = 0.6f + 0.9f * f, eat = clamp((f - 0.55f) / 0.45f);
            for (int s = 0; s < 6; s++) { float a0 = -1.12f + 2.24f * s / 6 + 0.06f * sin(w * 2.1f + s), jag = 0.35f * (rnd(s + 7 * w, 121) - 0.5f); for (int k = 0; k <= 4; k++) { float q = k / 4f, a = a0 + 0.43f * (s < 3 ? 1 - q : q), side = Math.abs(sin(a)), r = R + jag + 0.12f * sin(a * 9 + w * 2 + t * 0.7f); to(cos(a) * r, G + 0.30f + 0.12f * big + (0.25f + 1.75f * big) * side * side * side + 0.09f * sin(a * 13 + w + t), sin(a) * r, 0.40f * big * (0.4f + 0.6f * sin(PI * (0.15f + 0.8f * q))) * (0.6f + 0.6f * side)); } stroke(m, HOLY, eat * (0.8f + 0.4f * rnd(s, 122)), WHITE); }
            for (int s = 0; s < 4; s++) { float a0 = -1.05f + 0.56f * s + 0.12f * rnd(s + 5 * w, 126); for (int k = 0; k <= 3; k++) { float q = k / 3f, a = a0 + 0.40f * (s < 2 ? 1 - q : q), side = Math.abs(sin(a)), r = R - 0.25f + 0.10f * sin(a * 11 + t); to(cos(a) * r, G + 0.55f + 0.50f * big + (0.25f + 1.75f * big) * side * side * side + 0.10f * sin(a * 15 + w - t), sin(a) * r, 0.24f * big * sin(PI * (0.12f + 0.8f * q))); } stroke(m, HOLY, eat, WHITE); }
            for (int s = 0; s < 6; s++) { float a = -1.0f + 2.0f * (s + rnd(s + w * 6, 123)) / 6; if (e < 7) dust(m, cos(a) * R, G + 0.2f, sin(a) * R, 0.30f + 0.12f * e, s + w, 0.5f * (1 - e / 7)); } }
        for (int i = 0; i < 5; i++) { float a = -0.86f + 0.43f * i; furrows(m, cos(a) * 1.8f, sin(a) * 1.8f, cos(a) * (len - 0.5f - (i % 2)), sin(a) * (len - 0.5f - (i % 2)), 2, 0.42f, 0.07f, ease(hit / 5), 1 - smooth((t - dur + 5) / 5)); clods(m, cos(a) * 3.4f, sin(a) * 3.4f, cos(a), sin(a), 5, 1.3f, 0.25f, hit - 1.5f, 13, 4, 124 + i); }
        tufts(m, 0.6f, 0.4f, 0, hit, 14, 10, 2.2f, 0.36f, PALE, 131);
    }

    // ------------------------------------------------------------------ Cheetah Charge
    /** What is left of the rush: long torn streaks at the height of the knees, the prints of three bounds with thrown turf, and at each a pair of the hind legs that is already coming apart. */
    private static void cheetah(MagicMesh m, float t, float dur, float len) {
        boolean mine = own(m, len, 0); float left = 1 - smooth((t - dur + 6) / 6);
        for (int i = 0; i < 6; i++) { int s = i % 2 == 0 ? 1 : -1; float go = ease((t + 0.6f - 0.15f * i) / 2.4f), z = s * (mine ? 1.15f + 0.12f * (i / 2) : 0.34f + 0.20f * (i / 2)), y = mine ? -0.05f + 0.55f * (i / 2) + 0.12f * s : -0.60f + 0.38f * (i / 2) + 0.12f * s; if (go <= 0) continue; for (int k = 0; k <= 9; k++) { float f = 1 - k / 9f * go; to(mix(len * 0.10f * i, len, f) + (mine ? 2.3f : 0.1f), y + 0.20f * sin(f * 11 + i * 2) * (1 - 0.6f * f), z + 0.16f * sin(f * 8 + i), (0.24f - 0.025f * i) * (0.35f + 0.65f * f) * (0.75f + 0.35f * sin(f * 9 + i))); } stroke(m, GASH, clamp((t - 3.5f - 0.5f * i) / 9), WHITE); }
        for (int b = 0; b < 3; b++) { float x = len * (0.10f + 0.29f * b), e = t - 0.35f - 0.55f * b; if (e < 0) continue; int from = m.quads(); float k = clamp((e - 0.8f) / 5); if (k < 1) for (int s = -1; s <= 1; s += 2) { PaintFigure.rest(); float kick = 0.9f - 0.25f * (s > 0 ? 1 : 0); PaintFigure.bend(0, kick, 0, 0); PaintFigure.bend(1, 0.35f, 0, 0); PaintFigure.bend(2, -0.5f, 0, 0); fig(m, LEG, x + 0.5f, G + 1.12f, s * 0.24f, 1, 0, 0, 0, 1, 0, 0.056f, s); } tear(m, from, k, -0.9f, 0.1f, 0);
            for (int s = -1; s <= 1; s += 2) { furrows(m, x + 0.1f, s * 0.24f, x - 0.75f, s * 0.30f, 3, 0.10f, 0.03f, ease(e), left); } clods(m, x, 0, -1, 0, 1.7f, 0.9f, 0.19f, e, 12, 7, 141 + b); ringDust(m, x - 0.3f, 0, 0.6f, e, 9, 5, 145 + b); }
        // the stop: a skid
        float e = t - 2; furrows(m, len - 1.1f, 0.22f, len + 0.35f, 0.26f, 3, 0.10f, 0.03f, ease(e / 1.5f), left); furrows(m, len - 0.9f, -0.22f, len + 0.5f, -0.26f, 3, 0.10f, 0.03f, ease(e / 1.5f), left); clods(m, len + 0.3f, 0, 1, 0, 1.5f, 0.6f, 0.17f, e, 11, 7, 150); ringDust(m, len + 0.2f, 0, 0.8f, e, 10, 7, 152);
    }
    /** Worn: a cheetah's hind legs round the caster's own, always on the spring, and the long ringed tail that keeps the balance. */
    private static void legs(MagicMesh m, float t, float dur) {
        float knit = ease((t + 0.8f) / 2), end = clamp((t - dur + 8) / 8), land = span(t, 0, 1, 2, 6), beat = t * 0.85f, run = smooth((t - 6) / 5); boolean mine = own(m, 0, 0); int from = m.quads();
        for (int s = -1; s <= 1; s += 2) { float a = sin(beat + (s > 0 ? 0 : PI)), b = sin(beat + (s > 0 ? 0 : PI) + 1.1f), th = mix(s > 0 ? -0.55f : 0.25f, -0.18f - 0.62f * a, run), sh = mix(0.30f, 0.20f + 0.45f * Math.max(0, b), run), x = 0, y = G + 0.86f + (mine ? 0.18f : 0), z = s * 0.170f; if (mine) { x = 0.75f + 0.30f * a * run; z = s * 0.72f; y = G + 1.24f + 0.10f * a * run; th = 0.1f; sh = 0.2f + 0.2f * b * run; }
            PaintFigure.rest(); PaintFigure.bend(0, th, 0, 0); PaintFigure.bend(1, sh, 0, 0); PaintFigure.bend(2, -0.35f - 0.35f * b * run, 0, 0); if (mine) fig(m, LEG, x, y, z, 0.35f, 1, 0, -1, 0.35f, 0, 0.030f * mix(0.6f, 1, knit), s); else fig(m, LEG, x, y, z, 1, 0, 0, 0, 1, 0, 0.0415f * mix(0.6f, 1, knit), s); if (!mine) for (int k = 0; k < 6; k++) lock(m, -0.05f + 0.04f * (k % 3), y + 0.04f - 0.07f * (k / 3) - 0.10f * (k % 3), z + s * (0.10f + 0.05f * (k / 3)), -0.8f, -0.45f - 0.2f * (k % 2), s * 0.35f, 0.30f, 0.20f, 0.1f, k % 2 == 0 ? GOLD : UNDER, WHITE); }
        if (!mine) { float X0 = -0.10f, Y0 = G + 0.80f, Z0 = 0; for (int k = 1; k <= 7; k++) { float f = k / 7f, X = -0.10f - 1.15f * f * knit, Y = G + 0.80f + 0.40f * sin(f * 3.4f) - 0.30f * f + 0.25f * land * f, Z = 0.55f * f * sin(t * 0.42f - f * 2.2f); pelt(m, X0, Y0, Z0, X, Y, Z, 0.055f, 0.055f, 2, 4, 0.24f, k == 4 || k > 5 ? NIGHT : GOLD, 0.18f, 0); lock(m, X0, Y0, Z0, X - X0, Y - Y0, Z - Z0, k == 7 ? 0.45f : 0.30f, 0.16f, 0, k == 4 || k > 5 ? NIGHT : UNDER, WHITE); X0 = X; Y0 = Y; Z0 = Z; } }
        tear(m, from, t < 1.4f ? 1 - knit : 0, -0.6f, 0, 0); tear(m, from, end, -0.7f, 0, 0);
        if (run > 0.5f && end == 0) { float q = (beat % PI) / PI; dust(m, -0.35f - 0.5f * q, G + 0.10f + 0.2f * q, 0.12f, 0.10f + 0.2f * q, (int) (beat / PI), 0.45f * (1 - q)); }
    }

    // ------------------------------------------------------------------ Holy Hunting
    private static float hx, hz;
    /** The way of the hunt: up from the start, once round the prey, and out behind it. {@code f} 0..1. */
    private static void way(float f, float len) { float X = Math.max(1.5f, len - 1.8f), R = 1.9f; if (f < 0.35f) { float q = f / 0.35f; hx = mix(0, X - R * 0.2f, q); hz = R * smooth(q) * 1.0f; } else { float a = PI / 2 - (f - 0.35f) / 0.65f * (PI * 2 - PI / 2 + 0.0f); hx = X + cos(a) * R * (f > 0.9f ? 1 : 1) * 0.98f; hz = sin(a) * R; } }
    /** A pale hunter races once round its prey, seen only where it checks for an opening, and strikes one single time as it is through; the caster stands behind the prey in the hunter's mask, the long sickle claw still out. */
    private static void hunt(MagicMesh m, float t, float dur, float len) {
        boolean mine = own(m, len, 0); float X = Math.max(1.5f, len - 1.8f), run = clamp((t + 0.4f) / 2.6f), left = 1 - smooth((t - dur + 6) / 6), blow = t - 2.6f, end = clamp((t - dur + 9) / 8);
        for (int l = 0; l < 2; l++) { for (int k = 0; k <= 17; k++) { float f = k / 17f * run; way(f, len); float o = 0.16f * (l - 1); to(hx * (1 + 0) + o * 0.8f, G + 0.22f + 0.50f * l + 0.10f * sin(f * 19 + l), hz * (1 + 0.10f * (l - 1)), (0.26f - 0.09f * l) * (0.35f + 0.65f * k / 17f) * (0.8f + 0.3f * sin(k * 1.9f + l))); } stroke(m, HOLY, clamp((t - 3 - l) / 7), WHITE); }
        for (int k = 0; k < 8; k++) { float f = (k + 0.5f) / 8, e = t - 2.6f * f + 0.4f; if (e < 0) continue; way(f, len); float x = hx, z = hz; way(f - 0.03f, len); furrows(m, hx, hz, hx + (x - hx) * 4, hz + (z - hz) * 4, 3, 0.10f, 0.03f, 1, left); if (k % 2 == 0) clods(m, x, z, 0, 0, 0.9f, 0.6f, 0.15f, e, 10, 4, 161 + k); if (e < 7) dust(m, x, G + 0.2f + 0.05f * e, z, 0.25f + 0.06f * e, k, 0.5f * (1 - e / 7)); }
        // where it checks: twice, a mask and two claws, gone again
        for (int i = 0; i < 2; i++) { float f = i == 0 ? 0.35f : 0.70f, e = t - 2.6f * f + 0.6f, k = clamp((e - 1.2f) / 4); if (e < 0 || k >= 1) continue; way(f, len); float dx = X - hx, dz = -hz, q = 1 / Math.max(0.1f, (float) Math.sqrt(dx * dx + dz * dz)); dx *= q; dz *= q; int from = m.quads(); fig(m, MASK, hx, G + 0.85f, hz, dx, 0, dz, 0, 1, 0, 0.060f, 1); for (int s = -1; s <= 1; s += 2) fig(m, SICKLE, hx + dx * 0.1f - dz * 0.35f * s, G + 0.75f, hz + dz * 0.1f + dx * 0.35f * s, dx - dz * 0.3f * s, s > 0 ? 0.35f : -0.45f, dz + dx * 0.3f * s, 0, 1, 0, 0.026f, s); for (int j = 0; j < 9; j++) lock(m, hx - dx * 0.2f, G + 0.95f - 0.09f * j, hz - dz * 0.2f, -dx + 0.5f * sin(j * 2.3f) * dz, 0.25f, -dz - 0.5f * sin(j * 2.3f) * dx, 0.75f, 0.34f, 0.35f, j % 3 == 0 ? UNDER : PALE, WHITE); tear(m, from, k, dx * -0.6f, 0.1f, dz * -0.6f); }
        // the one blow: a single great gash through the prey
        if (blow > -0.3f) { float go = ease((blow + 0.3f) / 1.1f), eat = clamp((blow - 3) / 6); for (int l = 0; l < 2; l++) { for (int k = 0; k <= 11; k++) { float f = k / 11f * go, a = -1.25f + 2.5f * f; to(X + 0.55f + 0.75f * cos(a) - 1.0f * l * 0.12f, 0.35f + (0.95f * sin(a) + 0.15f) * (l == 0 ? 1 : 0.86f), 1.75f * sin(a) * (l == 0 ? 1 : 0.86f), (l == 0 ? 0.34f : 0.10f) * (float) Math.pow(sin(PI * clamp(0.05f + 0.9f * f)), 0.8)); } stroke(m, l == 0 ? HOLY : GASH, eat, WHITE); } tufts(m, X, 0.3f, 0, blow, 13, 12, 1.8f, 0.34f, PALE, 171); ringDust(m, X, 0, 0.9f, blow, 9, 7, 173); }
        // worn at the end of the way
        int from = m.quads(); float k = ease((t + 0.3f) / 1.8f), c = ease((t - 2.2f) / 1.4f), dx = mix(-0.35f, 0.92f, c), dy = mix(0.45f, 0.05f, c), dz = mix(0.85f, -0.62f, c); if (t > 9) { float q = smooth((t - 9) / 6); dx = mix(dx, 0.5f, q); dy = mix(dy, -0.7f, q); dz = mix(dz, 0.2f, q); }
        if (mine) { fig(m, SICKLE, len + 0.45f + 0.3f * dx, 0.24f + 0.3f * dy, 0.62f + 0.3f * dz, dx, dy, dz + 0.25f, 0, 1, 0.5f, 0.030f, 1); for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 4; j++) lock(m, len + 1.5f, 0.55f + 1.05f - 0.24f * j, s * (1.05f + 0.10f * j), -0.2f, -0.6f, -s * 0.55f, 0.5f, 0.32f, 0.2f, j % 3 == 1 ? UNDER : PALE, WHITE); }
        else { fig(m, MASK, len + 0.02f, G + 1.50f, 0, 1, -0.10f, 0, 0, 1, 0, 0.066f, 1); fig(m, SICKLE, len + 0.22f * dx, G + 1.42f + 0.22f * dy, 0.37f + 0.22f * dz, dx, dy, dz, 0.2f, 1, 0.3f, 0.036f, 1); for (int j = 0; j < 12; j++) lock(m, len - 0.14f, G + 1.48f - 0.10f * (j / 3), 0.16f * (j % 3 - 1), -0.8f, -0.25f - 0.2f * (j / 3) + 0.1f * sin(t * 0.7f + j), 0.5f * (j % 3 - 1), 0.62f, 0.30f, 0.3f, j % 4 == 0 ? UNDER : PALE, WHITE); }
        if (t < 1.6f) tear(m, from, 1 - k, -0.8f, 0, 0); tear(m, from, end, -0.5f, 0.2f, 0);
    }

    // ------------------------------------------------------------------ Bogeyman
    /** The thing children are told about: a heap of night-dark hair grows up behind the caster, bends over with a wide crooked grin, and slams two long arms down at either side. Its hair creeps over the ground to the rim. */
    private static void bogey(MagicMesh m, float t, float dur, float r) {
        boolean mine = own(m, 0, 0); float up = ease((t + 0.3f) / 4), slam = t < 4.2f ? 0 : ease((t - 4.2f) / 1.3f), hit = t - 5.0f, sink = smooth((t - dur + 9) / 9), size = 0.078f, lean = 0.10f + 0.22f * slam - 0.14f * span(t, 2, 4, 4.2f, 5.5f), left = 1 - smooth((t - dur + 5) / 5);
        // its shadow, with fingers of hair at the rim
        float R = r * (0.28f + 0.72f * ease(hit > 0 ? 0.35f + hit / 5 : t / 14)) * left; int S = m.some(36, 20); for (int i = 0; i < 3; i++) for (int k = 0; k <= S; k++) { float a = TAU * (k % S) / S, out = i == 2 ? 1 + (k % 2 == 0 ? 0.10f : -0.10f) + 0.07f * sin(a * 5 + 1) : i == 1 ? 0.62f : 0; m.node(cos(a) * R * out, G + 0.006f, sin(a) * R * out, WU, WV, i == 0 ? 0xFF1C1030 : i == 1 ? 0xFF140A22 : INK); } if (R > 0.05f) m.net(KIT, false, S + 1);
        int from = m.quads(); if (!mine) { PaintFigure.rest(); PaintFigure.bend(0, lean, 0, 0.03f * sin(t * 0.5f)); PaintFigure.bend(1, 0.10f + 0.20f * slam, 0.05f * sin(t * 0.7f), 0.07f * sin(t * 0.33f)); PaintFigure.bend(2, 0.55f * span(t, 2.6f, 4.6f, 9, 14), 0, 0); fig(m, BOGE, -1.15f - 0.1f * slam, G + 0.95f - 4.4f * (1 - up) - 4.9f * sink, 0, 1, 0, 0, 0, 1, 0, size, 1);
            for (int k = 0; k < 21; k++) { float a = TAU * (k + rnd(k, 181)) / 21, row = k % 3, rr = 0.95f + 0.35f * row; lock(m, -1.4f + cos(a) * rr * 0.8f, G + (3.1f - 0.80f * row) * up - 3.7f * sink, sin(a) * rr * 1.25f, cos(a) * 0.35f, -1, sin(a) * 0.35f, 1.5f, 0.62f, -0.05f + 0.05f * sin(t * 0.6f + k), NIGHT, shade(WHITE, 0.9f + 0.35f * rnd(k, 182))); } }
        for (int s = -1; s <= 1; s += 2) { float lift = 1 - slam, late = s > 0 ? 0 : 0.0f, sx = mine ? 0.35f : -0.75f, sy = G + (mine ? 2.15f : 3.35f) * up - 4.0f * sink, sz = s * (mine ? 2.1f : 1.55f), dx = mix(0.30f, 0.82f, slam), dy = mix(1.0f, mine ? -0.48f : -0.66f, slam) - 0.3f * late, dz = s * mix(0.45f, mine ? 0.10f : 0.34f, slam); PaintFigure.rest(); PaintFigure.bend(1, mix(0.95f, 0.10f, slam), 0, 0); PaintFigure.bend(2, mix(0.5f, 0.30f, slam) + (hit > 0 ? 0.25f * smooth(hit / 5) : 0), 0, 0); fig(m, BARM, sx, sy, sz, dx, dy, dz, -dy * 0.6f, 1, s * 0.2f, mine ? 0.062f : 0.068f, s);
            float hx1 = sx + dx * 3.6f, hz1 = sz + dz * 3.6f; if (hit > 0) { ringDust(m, hx1, hz1, 1.0f, hit, 10, 7, 184 + s); clods(m, hx1, hz1, 0, 0, 1.6f, 1.1f, 0.24f, hit, 13, 7, 187 + s); furrows(m, hx1 + 0.4f, hz1, hx1 - 0.7f, hz1 * 0.85f, 3, 0.30f, 0.06f, ease((hit - 1) / 6), left); } }
        if (mine) for (int k = 0; k < 14; k++) { float f = (k + 0.5f) / 14 * 2 - 1, side = Math.abs(f); lock(m, 1.6f, G + 1.62f + 1.02f + 0.10f * sin(k * 2.7f) + 1.2f * (1 - up) + 1.4f * sink - 0.15f * side, f * 1.75f, 0, -1, 0, 0.38f + 0.75f * side * side + 0.10f * rnd(k, 183), 0.36f, 0.02f * sin(t * 0.7f + k), NIGHT, WHITE); }
        if (t > dur - 9) tear(m, from, clamp((t - dur + 8) / 8), 0, -0.6f, 0);
        // hair stands up along the rim, bends inward and lies down again
        if (hit > -0.5f) for (int k = 0, c = m.some(30, 16); k < c; k++) { float a = TAU * (k + 0.5f * rnd(k, 190)) / c, e = hit - 1.2f * rnd(k, 191), h = (0.8f + 0.9f * rnd(k, 192)) * ease(e / 3) * (1 - smooth((t - dur + 9) / 7)); if (h > 0.03f) lock(m, cos(a) * R * 0.96f, G - 0.04f, sin(a) * R * 0.96f, -cos(a) * 0.35f + 0.15f * sin(t * 0.5f + k), 1, -sin(a) * 0.35f, h, 0.55f, 0.12f, NIGHT, WHITE); }
        tufts(m, 1.8f, G + 0.8f, 0, hit, 14, 12, 3.4f, 0.42f, NIGHT, 194);
    }

    // ------------------------------------------------------------------ Lion's Roar
    /** A great maw stands open round the caster, who shouts out of the middle of it: the mana goes out in one hard blast of long torn strokes, hollow in the middle, and ploughs up the ground. */
    private static void roar(MagicMesh m, float t, float dur, float len) {
        float up = ease((t + 0.4f) / 2.0f), wide = key(t, 0, 0.15f, 2.4f, 0.55f, 3.4f, 1), shut = own(m, 0, 0) ? 0 : smooth((t - 13) / 5), end = clamp((t - dur + 8) / 8), hit = t - 2.8f, shake = hit > 0 && hit < 11 ? 0.03f * (1 - hit / 11) * sin(t * 4.7f) : 0; boolean mine = own(m, 0, 0); int from = m.quads(); wide *= 1 - 0.55f * shut; if (mine) wide += 1.5f * smooth((t - 12) / 6); float back = 0.25f * span(t, 0, 2, 2.4f, 3.2f);
        PaintFigure.rest(); PaintFigure.bend(1, -0.50f * wide + shake, 0, 0); PaintFigure.bend(2, 0.42f * wide - shake, 0, 0); if (!mine || t < 18) fig(m, MAW, -0.55f - back + (mine ? 0.45f : 0), 0.02f, 0, 1, 0.04f, 0, 0, 1, 0, 0.070f * mix(0.6f, 1, up), 1);
        if (!mine) for (int k = 0; k < 36; k++) { int ring = k / 18; float a = PI * (k % 18 + 0.5f - 0.4f * ring) / 18, c = cos(a), s = sin(a), far = 0.9f + 0.55f * (k % 2); lock(m, -0.62f - 0.50f * ring - back, 0.35f + (0.85f - 0.12f * ring) * s, (1.05f - 0.15f * ring) * c, -0.75f, 0.75f * s + 0.10f * sin(t * 0.8f + k) + 0.25f * wide, 1.0f * c, far, 0.52f, 0.18f, k % 3 == 1 ? UNDER : GOLD, WHITE); }
        if (t < 2) tear(m, from, 1 - up, -0.7f, 0, 0); tear(m, from, end, 0.4f, 0.2f, 0);
        // breath drawn in, then the blast
        if (t < 3) for (int i = 0; i < 7; i++) { float a = TAU * i / 7 + 0.4f, f = 1 - clamp(t / 2.8f); for (int k = 0; k <= 3; k++) { float q = clamp(f + 0.16f * k); to(0.6f + 3.2f * q, 0.05f + sin(a) * (0.35f + 1.2f * q), cos(a) * (0.35f + 1.4f * q), 0.045f * sin(PI * (0.15f + 0.7f * k / 3f))); } stroke(m, ROARS, 0, WHITE); }
        if (hit > 0 && t < 17) { float go = ease(hit / 2.2f), eat = clamp((hit - 5) / 7); for (int l = 0; l < 2; l++) for (int i = 0; i < 9; i++) { float a = TAU * (i + 0.5f * l) / 9 + 0.10f * sin(t * 0.8f + i), r1 = (l == 0 ? 1.75f : 1.15f) * (0.85f + 0.3f * rnd(i, 201 + l)), L = len * (l == 0 ? 0.92f : 1.05f) * (0.85f + 0.2f * rnd(i, 203 + l)); for (int k = 0; k <= 7; k++) { float f = k / 7f * go, r = 0.42f + (r1 - 0.42f) * (float) Math.pow(f, 0.75) + 0.07f * sin(f * 12 - t * 1.6f + i); to(1.0f + (L - 1.0f) * f, Math.max(G + 0.05f, 0.02f - 0.35f * f + sin(a) * r), cos(a) * r, (l == 0 ? 0.27f : 0.15f) * (0.25f + 1.25f * (float) Math.pow(sin(PI * clamp(0.10f + 0.88f * k / 7f)), 0.8)) * (mine ? 0.38f : 1)); } stroke(m, l == 0 ? ROARS : GASH, eat * (0.8f + 0.4f * rnd(i, 205)), WHITE); } }
        for (int s = -1; s <= 1; s += 2) furrows(m, 1.4f, s * 0.35f, len + 0.4f, s * 1.45f, 3, 0.30f, 0.08f, ease(hit / 3), 1 - smooth((t - dur + 5) / 5)); clods(m, len * 0.5f, 0, 1, 0, 4.5f, 1.4f, 0.27f, hit - 0.8f, 14, 12, 207); for (int i = 0; i < 4; i++) ringDust(m, 1.8f + (len - 1.8f) * i / 3, 0, 0.8f + 0.25f * i, hit - 0.5f * i, 9, 5, 209 + i);
        tufts(m, mine ? 3.6f : 1.4f, 0.3f, 0, hit, 13, 10, 2.0f, 0.36f, GOLD, 214);
    }
}
