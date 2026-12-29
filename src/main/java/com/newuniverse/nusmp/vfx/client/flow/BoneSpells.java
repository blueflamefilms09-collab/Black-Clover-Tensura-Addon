package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Bone Magic: pale hard staves that shoot out in jerks, straight, with thick ends, throwing spurs at right angles; dark and hollow inside. Nothing bends, nothing glows; it cracks and falls in pieces. */
final class BoneSpells extends MagicArt {
    private static final String[] PAGES = {"ossuary", "demon_sword_dainsleif", "bone_spear", "spatial_rupture", "bone_armor", "rib_cage", "bone_rain",
        "bone_sprout", "bone_blade", "branching_bone", "bone_thicket", "bone_extension", "bone_wall", "splinter_burst", "bone_regrowth", "bone_forest", "bone_cage", "thousand_bone_grave", "ultimate_bone"};
    private static final int FANGS = 0, SWORD = 1, BULLETS = 2, RUPTURE = 3, ARMOUR = 4, BIND = 5, RAIN = 6;
    static final int WHITE = 0xFFFFFFFF, INK = 0xFF1E1A18, CHALK = 0xFFF4F1E8;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_bone");
    static final PaintFigure BULLET = new PaintFigure("bo_bullet", KIT), PLATE = new PaintFigure("bo_plate", KIT);
    /** Where the open palm is. */
    static final float[] hand = {0.6f, -0.2f, 0.35f};
    static float G;
    private final BoneMore more = new BoneMore();
    @Override String[] pages() { return PAGES; }
    @Override float seek(int spell, int part, float size) { return spell > RAIN ? more.seek(spell - RAIN - 1, part, size) : 0; }
    /** The plates are worn: they turn with the body. */
    @Override boolean turns(int spell) { return spell == ARMOUR; }
    @Override float blow(int spell, float dur) { return switch (spell) { case FANGS -> 2; case SWORD -> 15; default -> spell > RAIN ? more.blow(spell - RAIN - 1, dur) : -1; }; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        if (spell > RAIN) return more.cast(m, spell - RAIN - 1, t, dur, len, p); G = -1.5f; switch (spell) { case SWORD -> BoneCuts.dainsleif(m, t, dur, p); case RUPTURE -> BoneCuts.rupture(m, t, dur, len, p); case BULLETS -> bullets(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        if (spell > RAIN) return more.zone(m, spell - RAIN - 1, t, dur, r); G = 0.02f; switch (spell) { case FANGS -> fangs(m, t, dur, r); case ARMOUR -> BoneFrames.armour(m, t, dur, r); case BIND -> BoneFrames.bind(m, t, dur, r); case RAIN -> BoneFrames.rain(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        if (spell > RAIN) return more.burst(m, spell - RAIN - 1, t, dur, p); G = -0.95f; switch (spell) { case BULLETS -> bored(m, t, dur, p); case RUPTURE -> BoneCuts.passed(m, t, dur, p); default -> { return false; } } return true;
    }

    // ------------------------------------------------------------------ bone
    private static final int MOST = 8, SIDES = 6;
    private static final float[] PX = new float[MOST], PY = new float[MOST], PZ = new float[MOST], PW = new float[MOST], V = new float[MOST * SIDES * 3], Q = new float[20]; private static final int[] C = new int[4]; private static int n;
    static void to(float x, float y, float z, float w) { if (n < MOST) { PX[n] = x; PY[n] = y; PZ[n] = z; PW[n++] = Math.max(0, w); } }
    /** A stave through the points given, four flat sides, behind it a line of ink. Only the sides that look at you are drawn. */
    static void stave(MagicMesh m, int sides, int salt, int tone) {
        int c = n; n = 0; if (c < 2) return; float dx = PX[c - 1] - PX[0], dy = PY[c - 1] - PY[0], dz = PZ[c - 1] - PZ[0], l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz); if (l < 0.01f) return; dx /= l; dy /= l; dz /= l;
        float ex = Math.abs(dy) > 0.9f ? 1 : -dy * dx, ey = Math.abs(dy) > 0.9f ? 0 : 1 - dy * dy, ez = Math.abs(dy) > 0.9f ? 0 : -dy * dz, d = ex * dx + ey * dy + ez * dz; ex -= dx * d; ey -= dy * d; ez -= dz * d; float q = 1 / (float) Math.sqrt(ex * ex + ey * ey + ez * ez); ex *= q; ey *= q; ez *= q; float fx = dy * ez - dz * ey, fy = dz * ex - dx * ez, fz = dx * ey - dy * ex;
        for (int i = 0; i < c; i++) {
            for (int k = 0; k < sides; k++) { float g = TAU * (k + 0.35f + 0.3f * rnd(salt, 3)) / sides, co = cos(g) * PW[i], si = sin(g) * PW[i]; int o = (i * sides + k) * 3; V[o] = PX[i] + ex * co + fx * si; V[o + 1] = PY[i] + ey * co + fy * si; V[o + 2] = PZ[i] + ez * co + fz * si; }
            float vx = m.eye(0) - PX[i], vy = m.eye(1) - PY[i], vz = m.eye(2) - PZ[i], sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx; q = 1 / Math.max(1e-4f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz)); sx *= q; sy *= q; sz *= q; float in = Math.min(0.05f, 0.008f + 0.07f * PW[i]) * Math.min(1, PW[i] * 40), wa = 0, wb = 0;
            for (int k = 0; k < sides; k++) { int o = (i * sides + k) * 3; float h = (V[o] - PX[i]) * sx + (V[o + 1] - PY[i]) * sy + (V[o + 2] - PZ[i]) * sz; wa = Math.max(wa, h); wb = Math.max(wb, -h); }
            m.node(PX[i] - sx * (wb + in), PY[i] - sy * (wb + in), PZ[i] - sz * (wb + in), 460 / 512f, 388 / 512f, INK); m.node(PX[i] + sx * (wa + in), PY[i] + sy * (wa + in), PZ[i] + sz * (wa + in), 460 / 512f, 388 / 512f, INK);
        }
        m.net(KIT, false, 2);
        for (int i = 0; i + 1 < c; i++) { float v0 = 384.1f + 63.8f * i / (c - 1), v1 = 384.1f + 63.8f * (i + 1) / (c - 1);
            for (int k = 0; k < sides; k++) { int a = (i * sides + k) * 3, b = (i * sides + (k + 1) % sides) * 3, e = b + sides * 3, f = a + sides * 3; float ax = V[e] - V[a], ay = V[e + 1] - V[a + 1], az = V[e + 2] - V[a + 2], bx = V[f] - V[b], by = V[f + 1] - V[b + 1], bz = V[f + 2] - V[b + 2], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx; q = (float) Math.sqrt(nx * nx + ny * ny + nz * nz); if (q < 1e-6f) continue; nx /= q; ny /= q; nz /= q;
                float mx = (V[a] + V[b] + V[f] + V[e]) / 4, my = (V[a + 1] + V[b + 1] + V[f + 1] + V[e + 1]) / 4, mz = (V[a + 2] + V[b + 2] + V[f + 2] + V[e + 2]) / 4; if (nx * (mx - (PX[i] + PX[i + 1]) / 2) + ny * (my - (PY[i] + PY[i + 1]) / 2) + nz * (mz - (PZ[i] + PZ[i + 1]) / 2) < 0) { nx = -nx; ny = -ny; nz = -nz; }
                if (nx * (m.eye(0) - mx) + ny * (m.eye(1) - my) + nz * (m.eye(2) - mz) <= 0) continue;
                float li = 0.56f + 0.58f * clamp(-0.40f * nx + 0.66f * ny + 0.46f * nz + 0.34f); li = 0.10f * Math.round(li / 0.10f); int s = shade(tone, li); float u = (k * 3 + salt & 7) * 16; q(0, a, u + 0.1f, v0, s); q(1, b, u + 15.9f, v0, s); q(2, e, u + 15.9f, v1, s); q(3, f, u + 0.1f, v1, s); m.face(KIT, false, Q, C); } }
    }
    private static void q(int i, int a, float u, float v, int c) { C[i] = c; i *= 5; Q[i] = V[a]; Q[i + 1] = V[a + 1]; Q[i + 2] = V[a + 2]; Q[i + 3] = u / 512; Q[i + 4] = v / 512; }
    static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }
    /** Growing in {@code k} hard jerks. */
    static float jerk(float x, int k) { x = clamp(x) * k; float f = (float) Math.floor(x); return Math.min(1, (f + ease((x - f) * 2.4f)) / k); }

    /** One straight piece: its foot, its way, two ways across it, its length, how much of it is still there, and how long it has been lying. */
    static float bx, by, bz, dx, dy, dz, ux, uy, uz, vx, vy, vz, ln, left, down;
    /** Puts a piece where it grew, or, {@code e} ticks after it broke off, where it has fallen to. False when it has gone to dust. */
    static boolean place(float x, float y, float z, float X, float Y, float Z, float l, float w, float e, int salt) {
        float q = 1 / Math.max(1e-4f, (float) Math.sqrt(X * X + Y * Y + Z * Z)); dx = X * q; dy = Y * q; dz = Z * q; bx = x; by = y; bz = z; ln = l; left = 1; down = -1;
        if (e > 0) {
            float cx = x + dx * l / 2, cy = y + dy * l / 2, cz = z + dz * l / 2, high = Math.max(0, cy - G - w), hit = (float) Math.sqrt(high / 0.05f), a = Math.min(e, hit), s = (rnd(salt, 21) - 0.5f) * 0.10f, r = (rnd(salt, 22) - 0.5f) * 0.10f; down = e - hit; cy -= 0.05f * a * a; cx += s * a; cz += r * a; dx += s * 1.4f * a; dy -= 0.045f * a * (0.4f + rnd(salt, 23)); dz += r * 1.4f * a; if (down > 0) { dy *= 1 - ease(down / 2); left = 1 - smooth((down - 0.6f - 2 * rnd(salt, 24)) / 2.4f); cy = G + w * left; } if (left <= 0.02f) return false;
            q = 1 / Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); dx *= q; dy *= q; dz *= q; bx = cx - dx * l / 2; by = cy - dy * l / 2; bz = cz - dz * l / 2;
        }
        ux = -dz; uy = 0; uz = dx; q = (float) Math.sqrt(ux * ux + uz * uz); if (q < 0.08f) { ux = 1; uz = 0; q = 1; } ux /= q; uz /= q; vx = dy * uz; vy = dz * ux - dx * uz; vz = -dy * ux; return true;
    }
    /** The piece itself: thick at both ends, thin in the middle; while it grows, or if it is the last, it ends in a point. */
    static void run(MagicMesh m, float g, float w0, float w1, boolean tip, int salt) {
        if (g <= 0.02f) return; float l = ln * g; boolean point = tip || g < 0.999f; w0 *= left; w1 *= left; to(bx, by, bz, w0 * 1.42f); float a = Math.min(0.13f * ln, 0.3f * l); to(bx + dx * a, by + dy * a, bz + dz * a, w0 * 0.90f); if (!point) { a = l - 0.13f * ln; to(bx + dx * a, by + dy * a, bz + dz * a, w1 * 0.92f); } else if (l > 0.5f * ln) { a = l * 0.62f; to(bx + dx * a, by + dy * a, bz + dz * a, w0 * 0.86f); } to(bx + dx * l, by + dy * l, bz + dz * l, point ? 0 : w1 * 1.35f); stave(m, 4, salt, WHITE);
    }
    /** A spur at right angles from the piece, {@code f} along it, turned by {@code a}; a big one goes on along the piece again. */
    static void spur(MagicMesh m, float f, float a, float l, float w, float g, boolean hook, int salt) {
        if (g <= 0.05f) return; w *= left; float c = cos(a), s = sin(a), x = ux * c + vx * s, y = uy * c + vy * s, z = uz * c + vz * s, X = bx + dx * ln * f, Y = by + dy * ln * f, Z = bz + dz * ln * f, o = l * (hook ? 0.42f : 1) * Math.min(1, g * (hook ? 2 : 1)), k = hook ? 0.10f : 0.42f; x += dx * k; y += dy * k; z += dz * k;
        to(X, Y, Z, w); to(X + x * o, Y + y * o, Z + z * o, hook ? w * 0.95f : 0); stave(m, 4, salt, WHITE); if (hook && g > 0.5f) { X += x * o * 0.92f; Y += y * o * 0.92f; Z += z * o * 0.92f; o = l * (g - 0.5f) * 2; to(X - dx * w * 0.8f, Y - dy * w * 0.8f, Z - dz * w * 0.8f, w * 1.15f); to(X + (dx + x * 0.10f) * o, Y + (dy + y * 0.10f) * o, Z + (dz + z * 0.10f) * o, 0); stave(m, 4, salt + 1, WHITE); }
    }
    /** The broken end: a pale ring round a dark hollow. {@code f} = 0 the foot, 1 the head. */
    static void hollow(MagicMesh m, float f, float w) { w *= left * 1.15f; float s = f > 0.5f ? 1 : -1, o = 0.012f * s, X = bx + dx * (ln * f + o), Y = by + dy * (ln * f + o), Z = bz + dz * (ln * f + o); if (s * ((m.eye(0) - X) * dx + (m.eye(1) - Y) * dy + (m.eye(2) - Z) * dz) <= 0) return; pic(m, 380, 384, 16, 16, X, Y, Z, ux * w, uy * w, uz * w, vx * w, vy * w, vz * w, WHITE); }
    private static final float[] PART = {0.32f, 0.28f, 0.40f}, OFF = {0.09f, -0.10f, 0.0f};
    /** A fang: three staves end on end, each a little out of line, spurs at right angles, and the last one splits. {@code t} ticks since it began, out after {@code out}; from {@code off} on it cracks from the point down. */
    static void fang(MagicMesh m, float x, float y, float z, float ex, float ey, float ez, float w, float t, float out, float off, int spurs, int salt) {
        if (t <= 0) return; float X = ex - x, Y = ey - y, Z = ez - z, L = (float) Math.sqrt(X * X + Y * Y + Z * Z), hx = X / L, hy = Y / L, hz = Z / L, sx = -hz, sz = hx, q = (float) Math.sqrt(sx * sx + sz * sz); if (q < 0.1f) { sx = 1; sz = 0; q = 1; } sx /= q; sz /= q; float a = TAU * rnd(salt, 1), cu = cos(a), cv = sin(a), px = sx * cu + hy * sz * cv, py = (hz * sx - hx * sz) * cv, pz = sz * cu - hy * sx * cv, g = jerk(t / out, 5), from = 0;
        for (int k = 0; k < 3; k++) { float l = L * PART[k], at = from; from += PART[k]; if (g <= at) break; float o = OFF[k], gr = clamp((g - at) / PART[k]), X0 = x, Y0 = y, Z0 = z, vX = hx + px * o, vY = hy + py * o, vZ = hz + pz * o; x += vX * l * 0.985f; y += vY * l * 0.985f; z += vZ * l * 0.985f; float e = t - off - (2 - k) * 1.3f - 1.6f * rnd(salt + k, 2), w0 = w * (1 - 0.22f * k), w1 = w * (0.80f - 0.22f * k);
            if (!place(X0, Y0, Z0, vX, vY, vZ, l, w0, e, salt * 3 + k)) continue;
            run(m, gr, w0, w1, k == 2, salt + k); if (e > 0) { hollow(m, 0, w0); if (k < 2) hollow(m, 1, w1); if (e < 9) for (int i = 0; i < 2; i++) fling(m, X0 + vX * l * (0.3f + 0.5f * i), Y0 + vY * l * (0.3f + 0.5f * i), Z0 + vZ * l * (0.3f + 0.5f * i), (rnd(salt + i, 5) - 0.5f) * 0.22f, 0.10f, (rnd(salt + i, 6) - 0.5f) * 0.22f, e, 9, 0.10f + 0.35f * w, salt + i + k); }
            for (int i = 0; i < spurs; i++) { if ((i + salt) % 3 != k) continue; float f = 0.22f + 0.62f * rnd(i + k, salt), born = off < t ? 1 : ease((g - at - f * PART[k]) * 9); spur(m, f, a + 1.57f * ((i + salt) % 4), L * (0.10f + 0.10f * rnd(i, salt + 9)), w0 * 0.55f, born, i % 3 != 0, salt + i); }
            if (k == 2) { float b = clamp((gr - 0.55f) * 3); spur(m, 0.45f, a + 0.6f, l * 0.55f, w0 * 0.55f, b, true, salt + 7); spur(m, 0.36f, a + 3.7f, l * 0.34f, w0 * 0.5f, b, false, salt + 8); }
        }
    }

    // ------------------------------------------------------------------ small things
    static final float[] SEE = new float[10];
    static void pic(MagicMesh m, int u, int v, int w, int h, float x, float y, float z, float ax, float ay, float az, float cx, float cy, float cz, int tone) {
        for (int k = 0; k < 4; k++) { int i = k == 1 || k == 2 ? 1 : -1, j = k > 1 ? 1 : -1, o = k * 5; Q[o] = x + ax * i + cx * j; Q[o + 1] = y + ay * i + cy * j; Q[o + 2] = z + az * i + cz * j; Q[o + 3] = (u + (i > 0 ? w - 0.03f : 0.03f)) / 512; Q[o + 4] = (v + (j > 0 ? 0.03f : h - 0.03f)) / 512; C[k] = tone; } m.face(KIT, false, Q, C);
    }
    /** A picture that looks at you, turned by {@code a}. */
    static void card(MagicMesh m, int u, int w, int h, float x, float y, float z, float half, float tall, float a, int tone) { m.facing(x, y, z, SEE); if (SEE[9] < 0.9f + half) return; float c = cos(a), s = sin(a); pic(m, u, 384, w, h, x, y, z, (SEE[3] * c + SEE[6] * s) * half, SEE[7] * s * half, (SEE[5] * c + SEE[8] * s) * half, (SEE[6] * c - SEE[3] * s) * tall, SEE[7] * c * tall, (SEE[8] * c - SEE[5] * s) * tall, tone); }
    /** Bone dust: a small blocky puff. */
    static void dust(MagicMesh m, float x, float y, float z, float half, int i, float on) { m.facing(x, y, z, SEE); if (on > 0.05f && SEE[9] > 1.6f + 2.2f * half) card(m, 398, 16, 16, x, y, z, half * 0.85f, half * 0.85f, 1.57f * (i % 4) + 0.4f * sin(i * 2.3f), alpha(i % 3 == 0 ? 0xFFDDD4C2 : WHITE, Math.min(1, on * 1.3f))); }
    /** Dust driven out over the ground from a ring. */
    static void ring(MagicMesh m, float x, float z, float r, float half, float e, float life, int many, int salt) { for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = e / (life * (0.7f + 0.3f * rnd(i, salt))); if (q >= 1 || q <= 0) continue; float a = TAU * (i + rnd(i, salt + 1)) / k, d = r * (0.75f + 0.5f * ease(q)); dust(m, x + cos(a) * d, G + half * (0.4f + 0.8f * q), z + sin(a) * d, half * (0.55f + 0.9f * q), i + salt, 0.8f * (1 - q)); } }
    /** A splinter thrown from a place; it falls, lies and is gone. */
    static void fling(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float e, float life, float h, int i) { if (e <= 0 || e >= life + 4) return; float Y = y + vy * e - 0.035f * e * e; boolean lies = Y < G + 0.03f; int k = Math.floorMod(i, 3); h *= 1 - smooth((e - life) / 4); if (lies) { e = Math.min(e, (vy + (float) Math.sqrt(vy * vy + 0.14f * Math.max(0, y - G))) / 0.07f); Y = G + 0.03f; } card(m, 430 + 8 * k, k == 1 ? 8 : 6, k == 0 ? 24 : k == 1 ? 14 : 18, x + vx * e, Y, z + vz * e, h * (k == 0 ? 0.25f : k == 1 ? 0.55f : 0.34f), h, e * 0.55f * (i % 2 == 0 ? 1 : -1) + i * 1.9f, WHITE); }
    static void clod(MagicMesh m, float x, float y, float z, float h, float a) { if (h > 0.012f) card(m, 416, 12, 12, x, y, z, h, h, a, WHITE); }
    /** Clods of the ground thrown up round a place; they fall and lie. */
    static void clods(MagicMesh m, float x, float z, float r, float high, float size, float e, float on, int many, int salt) { if (e <= 0 || on <= 0) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * (i + rnd(i, salt + 5)) / k, T = 7 + 6 * rnd(i, salt + 6), q = e / T, d = r * (0.6f + 1.1f * rnd(i, salt + 7) * Math.min(1.1f, q)), Y = q < 1 ? 4 * q * (1 - q) * high * (0.35f + 0.65f * rnd(i, salt + 8)) : 0, h = size * (0.5f + 0.8f * rnd(i, salt + 9)) * (q < 1 ? 1 : on); clod(m, x + cos(a) * d, G + Y + h * 0.7f, z + sin(a) * d, h, e * 0.35f * clamp(1.1f - q) + i); } }
    /** The ground split: a dark crack from x, z along {@code a}. */
    static void split(MagicMesh m, float x, float z, float a, float l, float w, float up) { if (l < 0.05f) return; float c = cos(a), s = sin(a); pic(m, 380, 402, 32, 8, x + c * l / 2, G + up, z + s * l / 2, c * l / 2, 0, s * l / 2, -s * w, 0, c * w, WHITE); }
    /** One hard pull of the pen, turned to the eye, thick in its middle. */
    static void pull(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int c0, int c1) {
        for (int i = 0; i <= 2; i++) { float f = i / 2f, x = mix(x0, x1, f), y = mix(y0, y1, f), z = mix(z0, z1, f), a = x1 - x0, b = y1 - y0, c = z1 - z0, ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, X = b * ez - c * ey, Y = c * ex - a * ez, Z = a * ey - b * ex, k = (i == 1 ? half : 0) / Math.max(1e-4f, (float) Math.sqrt(X * X + Y * Y + Z * Z)); int t = blend(c0, c1, f); m.node(x - X * k, y - Y * k, z - Z * k, 0.5f, 0.5f, t); m.node(x + X * k, y + Y * k, z + Z * k, 0.5f, 0.5f, t); } m.net(SOFT, false, 2);
    }

    // ------------------------------------------------------------------ Eternal Fangs
    /** Three times the ground lets go: first low and flat over the land, then the mass, then the tall ones. No fang stands before his eyes: those ahead of him stay low. */
    private static void fangs(MagicMesh m, float t, float dur, float r) {
        for (int i = 0; i < 24; i++) {
            int wave = i * 3 / 24; float e = t - wave * 6 + 1.2f; if (e <= 0) continue; float y = 0.05f + 0.85f * (i + 0.5f) / 24, a = frac(i * 2.39996f / TAU + 0.5f) * TAU - PI, h = (float) Math.sqrt(1 - y * y), l = r * (0.7f + 0.3f * ((i * 7) % 5) / 4f), from = 1.0f + 0.7f * rnd(i, 31), b = Math.abs(a); boolean low = wave == 0 && b < 0.62f; if (!low && b < 0.62f) a = (a < 0 ? -1 : 1) * (0.62f + 0.5f * b); if (low) from = 2.4f;
            float X = cos(a) * h * l, Y = low ? 0.7f + 0.5f * rnd(i, 32) : 1 + y * l, Z = sin(a) * h * l, s = a + (i % 2 == 0 ? 0.55f : -0.55f) * (low ? 0.2f : 0.6f + 0.9f * rnd(i, 33)), x0 = cos(s) * from, z0 = sin(s) * from, off = 26 + 1.2f * wave + 3 * rnd(i, 34) - wave * 6 + 1.2f;
            fang(m, x0, G - 0.35f, z0, X, Y, Z, (0.225f + 0.085f * rnd(i, 35)) * r / 9, e, 2.4f, off, 4, 40 + i * 5); split(m, x0 - cos(a) * 0.5f, z0 - sin(a) * 0.5f, a + 0.4f * (rnd(i, 36) - 0.5f), 1.7f * ease(e / 2) * (1 - smooth((t - dur + 5) / 5)), 0.17f, 0.004f + 0.0008f * i);
            if (e < 6) { float k = ease(e / 2.2f), f = clamp((e - 1) / 2.4f); if (f < 1 && i % 2 == 0) pull(m, mix(x0, X, f * 0.9f), mix(G, Y, f * 0.9f) + 0.2f, mix(z0, Z, f * 0.9f), mix(x0, X, k), mix(G, Y, k) + 0.2f, mix(z0, Z, k), 0.05f, INK, CHALK); }
            if (i % 2 == 1) clods(m, x0, z0, 0.7f, 1.3f, 0.10f, e, 1 - smooth((t - dur + 7) / 5), 3, 60 + i);
        }
        for (int w = 0; w < 3; w++) ring(m, 0, 0, 1.7f + 0.5f * w, 0.42f, t - 6 * w + 0.6f, 9, 10, 70 + w);
        ring(m, 0, 0, r * 0.42f, 0.36f, t - 31, 10, 14, 74); ring(m, 0, 0, r * 0.72f, 0.32f, t - 33, 9, 14, 75);
    }

    // ------------------------------------------------------------------ Bone Bullets
    static final float SPEED = 2.6f; private static final float[] AY = {0.0f, 0.045f, -0.03f, 0.02f, -0.05f}, AZ = {0.0f, -0.06f, 0.05f, 0.075f, -0.035f};
    /** A short hollow barrel of staves stands before the palm and jerks back at every shot; five spinning bullets leave it, two ticks apart. With len under 5 only the barrel is drawn (then the flying bullets are the server's own). */
    private static void bullets(MagicMesh m, float t, float dur, float len) {
        float hx = hand[0] + 0.20f, hy = hand[1], hz = hand[2], up = ease((t + 1.4f) / 1.2f), kick = 0; int shot = -1; for (int k = 0; k < 5; k++) if (t >= k * 2) shot = k; if (shot >= 0) kick = (float) Math.pow(Math.max(0, 1 - (t - shot * 2) / 1.7f), 2); float X = hx - 0.14f * kick, off = t - 13;
        for (int k = 0; k < 6; k++) { float a = TAU * k / 6 + 0.3f, c = cos(a), s = sin(a), R = 0.105f + 0.02f * (k % 2), l = (0.42f + 0.10f * (k % 3)) * up, open = 0.10f + 0.30f * kick; if (!place(X - 0.05f, hy + s * R, hz + c * R, 1, s * open, c * open, l, 0.035f, off - 0.7f * k, 80 + k)) continue; to(bx, by, bz, 0.050f * left); to(bx + dx * l * 0.75f, by + dy * l * 0.75f, bz + dz * l * 0.75f, 0.040f * left); to(bx + dx * l, by + dy * l, bz + dz * l, 0); stave(m, 4, 80 + k, WHITE); if (k % 2 == 0) spur(m, 0.12f, k % 4 == 0 ? 0.8f : -2.2f, 0.22f * up, 0.030f, ease(t + 0.5f), true, 90 + k); }
        if (off < 0) { place(X + 0.02f, hy, hz, 1, 0, 0, 0.12f, 0.1f, 0, 1); hollow(m, 0, 0.13f * up); hollow(m, 1, 0.12f * up); }
        for (int k = 0; k < 5; k++) { float e = t - 2 * k; if (e < 0) continue; float x0 = X + 0.45f;
            if (e < 9) { for (int i = 0; i < 4; i++) { float a = TAU * (i + rnd(i, 100 + k)) / 4; fling(m, x0, hy, hz, 0.16f + 0.10f * rnd(i, 101 + k), sin(a) * 0.09f + 0.05f, cos(a) * 0.10f, e, 6, 0.06f, i + k); if (e < 2.2f) pull(m, x0 + 0.05f + 0.15f * e, hy + sin(a) * 0.10f, hz + cos(a) * 0.10f, x0 + 0.35f + 0.25f * e, hy + sin(a) * (0.30f + 0.08f * e), hz + cos(a) * (0.30f + 0.08f * e), 0.022f * (1 - e / 2.4f), INK, i % 2 == 0 ? CHALK : INK); } for (int i = 0; i < 2; i++) dust(m, x0 + 0.4f + (0.35f + 0.25f * i) * e, hy + 0.05f * i * e, hz + (i * 2 - 1) * 0.05f * e, 0.13f + 0.04f * e, i + k, 0.8f * (1 - e / 7)); }
            if (len < 5) continue; float gone = (len - x0) / SPEED, x = x0 + SPEED * Math.min(e, gone), y1 = 0.10f + (AY[k]) * len * 0.35f, z1 = AZ[k] * len * 0.35f, f = (x - x0) / (len - x0), y = mix(hy, y1, f), z = mix(hz, z1, f), back = Math.max(0, f - Math.min(5.6f, 2.0f * e + 0.8f) / (len - x0)); if (e > gone) back = mix(back, 1, clamp((e - gone) / 1.8f)); 
            if (e < gone) { PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 2.1f + k); BULLET.draw(m, x, y, z, 0.044f, (float) Math.atan2(len - x0, z1 - hz), -(float) Math.atan2(y1 - hy, len - x0), -99, 99, 0.1f, WHITE); }
            if (back < 0.995f) { float xb = mix(x0, len, back), yb = mix(hy, y1, back), zb = mix(hz, z1, back); pull(m, xb, yb, zb, x, y, z, 0.105f, INK, INK); pull(m, xb, yb, zb, x, y, z, 0.060f, CHALK, WHITE);
                for (int d = 0; d < 2; d++) { for (int i = 0; i <= 10; i++) { float q = i / 10f, w = t * 2.1f + k - q * 11 + PI * d, R = 0.05f + 0.15f * q; m.point(mix(x, xb, q), mix(y, yb, q) + sin(w) * R, mix(z, zb, q) + cos(w) * R, 0.016f * (1 - q) + 0.004f, d == 0 ? INK : CHALK); } m.ribbon(SOFT, false, 0, 0.5f); } }
            for (int i = m.eye(0) < 0.5f && m.eye(0) > -0.5f ? 3 : 1; i <= 3; i++) { float at = i * 0.24f, h = e - at * gone; if (h > 0 && h < 6) dust(m, mix(x0, len, at), mix(hy, y1, at), mix(hz, z1, at), 0.10f + 0.05f * h, i + k, 0.65f * (1 - h / 6)); }
        }
    }
    /** Where a bullet goes in: it bores a round hole and bursts, dry and hard, back the way it came. */
    private static void bored(MagicMesh m, float t, float dur, float p) {
        for (int i = 0, k = m.some(11, 7); i < k; i++) { float a = TAU * (i + rnd(i, 110)) / k, s = p * (0.8f + 0.6f * rnd(i, 111)); fling(m, -0.25f, 0, 0, -0.10f * s - 0.12f * rnd(i, 112), sin(a) * 0.14f * s + 0.06f, cos(a) * 0.16f * s, t + 0.6f, 8, 0.12f * s, i); if (t < 3.4f) { float r0 = 0.12f + 0.22f * t, r1 = r0 + 0.55f * s * ease((t + 0.7f) / 1.4f); pull(m, -0.25f, sin(a) * r0, cos(a) * r0, -0.25f - 0.4f * s, sin(a) * r1, cos(a) * r1, 0.045f * (1 - t / 3.4f), CHALK, i % 2 == 0 ? CHALK : INK); } }
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.5f; if (place(-0.3f, 0.05f, 0, -0.7f, sin(a), cos(a), 0.34f * p, 0.05f, t * 0.9f + 0.4f, 115 + i)) { bx -= 0.09f * Math.min(t, 7); bz += cos(a) * 0.09f * Math.min(t, 7); run(m, 1, 0.045f, 0.035f, i % 2 == 0, 115 + i); hollow(m, 0, 0.06f); } }
        for (int i = 0; i < 5; i++) { float q = t / (6 + 3 * rnd(i, 118)); if (q < 1) dust(m, -0.35f - 0.5f * ease(q), 0.5f * (rnd(i, 119) - 0.4f) * (0.4f + q) * p, 0.9f * (rnd(i, 120) - 0.5f) * (0.4f + q) * p, p * (0.13f + 0.15f * ease(q)), i, 0.85f * (1 - q)); }
    }
}
