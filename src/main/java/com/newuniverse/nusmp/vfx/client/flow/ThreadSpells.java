package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Thread Magic: many single fine threads that come out of the fingers, stand taut in the air and catch the light one after the other. Rose silk with a plum shadow; the thread of fate is red. */
final class ThreadSpells extends MagicArt {
    private static final String[] PAGES = {"rouge", "dancing_doll", "arachnes_web", "arresting_dark_weave", "dancing_doll_recall", "thread_trap", "reinforcement", "red_thread", "thread_mending", "thread_whip", "tripwire_snare", "thread_needle", "thread_cocoon", "puppet_strings", "silk_swing", "razor_weave", "stitching_threads", "thousand_threads", "thread_cage", "crimson_loom", "ultimate_thread"};
    private static final int PLUM = 0xFF3C0408, SILK = 0xFFD8101C, PEARL = 0xFFFF8E7C, DARKRED = 0xFF360307, RED = 0xFFC60E16, HOT = 0xFFFF5A44, SOIL = 0xFF4A3524, DUST = 0xFFB5A68E, PALEDUST = 0xFFD9CEB8;
    private static final float TAU = 6.2832f, PI = 3.1416f;
    /** The dry brush (own sheet, left half), the box models. */
    private static final int OWN = picture("magic_own_thread");
    /** Both arms, right and left: the end of the hand, the caster's left, up the arm, the front of the arm. */
    static final float[][][] ARM = {{{0.7f, -0.1f, 0.3f}, {0, 0, -1}, {-1, 0, 0}, {0, 1, 0}}, {{0.7f, -0.1f, -0.3f}, {0, 0, -1}, {-1, 0, 0}, {0, 1, 0}}};

    /** Both legs, right and left, in the same way: the middle of the sole, the caster's left, up the leg, its front. */
    static final float[][][] LEG = {{{0, -1.49f, 0.118f}, {0, 0, -1}, {0, 1, 0}, {1, 0, 0}}, {{0, -1.49f, -0.118f}, {0, 0, -1}, {0, 1, 0}, {1, 0, 0}}};

    @Override String[] pages() { return PAGES; }
    /** The frame of the drawings is the eye of the caster, 1.5 over the ground: what is sent from elsewhere is moved there. */
    private static void raise(MagicMesh m, float up) { for (int q = 1; q < m.quads() * 12; q += 3) m.pos[q] += up; }
    /** How far that frame lies over the one it is sent in: the eye is measured from there. */
    private static float UP;
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { if (spell != 20 && spell != 16) return false; UP = 1.5f; if (spell == 20) ultimate(m, t, dur, 8); else if (t > 0 && t < dur) quilt(m, t, dur, 9); raise(m, UP); UP = 0; return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { if (spell == 8) { UP = 0.5f; patched(m, t, dur); raise(m, UP); UP = 0; return true; } if (spell != 6 && spell != 12) return false; UP = 0.5f; if (spell == 12) cocoon(m, t, dur, 9); else if (t > 0 && t < dur) { limbs(own(m)); skin(m, t, dur, 9); forward(); } boolean me = spell == 6 && own(m); raise(m, UP); UP = 0; if (me) { OwnEye.out(m, 0, -1); OwnEye.calm(m, t, dur); } return true; }
    /** Silk Swing: the server has already put them at the far end when this is sent, so the swing itself is over in two ticks and what one sees is its trace: the rope that still hangs up there, the silk drawn along the arc. */
    private static void swung(MagicMesh m, float t, float dur, float len) {
        UP = 0.5f; float T = t < 2 ? 3 + 3.8f * t : 8.6f + t; for (int i = 0; i < 2; i++) { ARM[i][0][0] = along(T) + 0.7f; ARM[i][0][1] = rise(T) - 0.1f; }
        swingBy(m, T, dur + 9, 10); forward(); raise(m, UP); UP = 0; for (int q = 0; q < m.quads() * 12; q += 3) m.pos[q] *= len / 10; }
    /** Crimson Loom hurts at once, so the threads shoot in and are pulled tight within two and a half ticks. */
    private static void pulled(MagicMesh m, float t, float dur, float len) { loom(m, t < HIT ? 9 + (LOOMED - 9) * t / HIT : t - HIT + LOOMED, dur, len); }
    private static final float HIT = 2.5f;
    /** Whom Stitching Threads sews: the caster first, then the friends; without a game the three of the drawing. */
    private static final float[] WX = new float[4], WY = new float[4], WZ = new float[4];
    private static int sewn() { int n = 1; if (SITE.foes < 0) for (; n < 4; n++) { WX[n] = ALLY[n * 2 - 2]; WY[n] = 0; WZ[n] = ALLY[n * 2 - 1]; } for (int i = 0; i < SITE.foes && n < 4; i++) if (SITE.friend[i] && Math.hypot(SITE.x[i], SITE.z[i]) < 7) { WX[n] = SITE.x[i]; WY[n] = SITE.y[i]; WZ[n++] = SITE.z[i]; } return n; }
    @Override float seek(int spell, int part, float size) { return spell == 16 && part == 1 ? 8 : 0; }
    @Override boolean turns(int spell) { return spell == 6 || spell == 8; }
    @Override boolean caster(int spell) { return spell == 6 || spell == 16; }
    /** Reinforcement lies on the arms and legs as the wearer holds them now ({@link CasterDouble}); in the own eyes, and without a game, both arms are held forward. */
    private static void limbs(boolean own) {
        float w = SITE.caster ? cos(SITE.step * 0.6662f) * SITE.stride : 0, h = 1 - SITE.blow, low = SITE.caster && SITE.sneaks ? 0.2f : 0; h = 1 - h * h * h * h;
        for (int i = 0; i < 2; i++) { float s = i == 0 ? 1 : -1; put(LEG[i], -1.4f * s * w, -0.797f, 0.70f, 0.117f * s, true); if (own || !SITE.caster) { put(ARM[i], PI / 2, -0.1f, 0.7f, 0.3f * s, false); continue; } put(ARM[i], s * w + (i == 0 ? 1.2f * sin(h * PI) : 0) - (low > 0 ? 0.4f : 0), -0.21f - low, 0.58f, 0.352f * s, false); }
    }
    /** Both arms forward again, as every other page draws them. */
    private static void forward() { for (int i = 0; i < 2; i++) put(ARM[i], PI / 2, -0.1f, 0.7f, i == 0 ? 0.3f : -0.3f, false); }
    private static void put(float[][] o, float a, float y, float l, float z, boolean leg) { float c = cos(a), s = sin(a); o[0][0] = l * s; o[0][1] = y - l * c; o[0][2] = z; o[2][0] = -s; o[2][1] = c; o[3][0] = c; o[3][1] = s; }
    @Override float blow(int spell, float dur) { return switch (spell) { case 2 -> PULL; case 19 -> HIT; case 20 -> dur > 200 ? WOVE : -1; default -> -1; }; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { plain(m); if (t <= 0 || t >= dur) return true; switch (spell) { case 1 -> doll(m, t, dur, len); case 2 -> web(m, t, dur, len); case 3 -> weave(m, t, dur, len); case 4 -> recall(m, t, dur, len); case 5 -> trap(m, t, dur, len); case 6 -> skin(m, t, dur, len); case 7 -> single(m, t, dur, len); case 8 -> mending(m, t, dur, len); case 9 -> whip(m, t, dur, len); case 10 -> tripwire(m, t, dur, len); case 11 -> stitcher(m, t, dur, len); case 12 -> cocoon(m, t, dur, len); case 13 -> puppet(m, t, dur, len); case 14 -> { int q = m.quads(); swung(m, t, dur, len); if (OwnEye.arrived(m, len)) OwnEye.out(m, q, -1); } case 15 -> razor(m, t, dur, len); case 16 -> quilt(m, t, dur, len); case 17 -> thousand(m, t, dur, len); case 18 -> cage(m, t, dur, len); case 19 -> pulled(m, t, dur, len); case 20 -> ultimate(m, t, dur, len); default -> { return false; } } return true; }
    /** How much darker the screen goes: a quarter at most, eight ticks at the hit. */
    static float shade(float t, float hit) { return 0.24f * smooth((t - hit + 1) / 1.5f) * (1 - smooth((t - hit - 2) / 5)); }

    private static void plain(MagicMesh m) { m.sprite(SOFT, false, 0, -1.6f, 0, 0.02f, 0, 0x10000000); }
    private static void flung(MagicMesh m, float x, float y, float z, float ax, float az, float l, float up, float half, float k, int c0, int c1) {
        if (k <= 0 || k >= 1) return; int salt = (int) (x * 31 + z * 57 + l * 91) & 511; float head = ease(k * 1.7f), foot = smooth((k - 0.25f) / 0.75f) * 0.8f;
        for (int q = 0; q < 5; q++) {
            float f = mix(foot * head, head, (q + 0.8f * rnd(q, salt + 1)) / 4.6f), w = rnd(q, salt + 2), px = x + ax * l * f - az * half * 1.3f * (w - 0.5f), pz = z + az * l * f + ax * half * 1.3f * (w - 0.5f), py = y + up * f * (1.6f - f) - 0.8f * up * k * k * f;
            if (q < 3) m.sprite(q == 0 ? CLOUD : SMOKE, false, px, py + 0.9f * half * (1 + k), pz, half * (q == 0 ? 0.55f + 0.6f * w : 1.1f + 1.3f * w) * (0.5f + 1.1f * head), salt + q * 2 + (w - 0.5f) * 2 * k, alpha(blend(PALEDUST, DUST, rnd(q, salt + 3)), (q == 0 ? 0.50f : 0.95f) * smooth(k * 7) * (1 - k * k)));
            else splinter(m, px + ax * half, Math.max(y + 0.03f, py + half * w), pz + az * half, 0.05f + 0.10f * w * half * 3, salt + 6 * k, q, alpha(c0, 1 - k * k), alpha(c1, 1 - k * k));
        }
    }
    private static void splinter(MagicMesh m, float x, float y, float z, float s, float a, int i, int c0, int c1) {
        float ux = 0.6f * sin(a), uy = cos(a * 0.8f + i), uz = sin(a * 0.7f + i), vx = cos(a), vy = 0.5f * sin(a + i), vz = 0.7f * cos(a * 0.6f + i);
        m.node(x - ux * s, y - uy * s, z - uz * s, .5f, .5f, c0); m.node(x + vx * s * .32f, y + vy * s * .32f, z + vz * s * .32f, .5f, .5f, c0); m.node(x - vx * s * .24f, y - vy * s * .24f, z - vz * s * .24f, .5f, .5f, c1); m.node(x + ux * s * 1.2f, y + uy * s * 1.2f, z + uz * s * 1.2f, .5f, .5f, c0); m.net(SOFT, false, 2);
    }
    private static boolean own(MagicMesh m) { return Math.abs(m.eye(0)) < 1 && Math.abs(m.eye(2)) < 1 && Math.abs((m.eye(1) - UP)) < 1; }

    // ---- the thread itself
    private static float gx, gy, gz, pluck, swing;                                  // a finger tip; how far the next threads swing, and where in the swing they are
    private static void tip(int hand, int finger) { float[][] a = ARM[hand]; float o = (finger - 2) * 0.052f, d = finger == 0 ? 0 : 0.05f; gx = a[0][0] + a[1][0] * o - a[2][0] * d; gy = a[0][1] + a[1][1] * o - a[2][1] * d; gz = a[0][2] + a[1][2] * o - a[2][2] * d; }
    /** A line through X, Y, Z: as fine at eight blocks as at one, a dark lower lip, and one or more places where it catches the light. */
    private static void strand(MagicMesh m, int n, float w, float glints, float run, int dark, int body, int bright, boolean lip) {
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float ax = X[b] - X[a], ay = Y[b] - Y[a], az = Z[b] - Z[a], ex = m.eye(0) - X[i], ey = (m.eye(1) - UP) - Y[i], ez = m.eye(2) - Z[i], x = ay * ez - az * ey, y = az * ex - ax * ez, z = ax * ey - ay * ex, l = Math.max(1e-4f, (float) Math.sqrt(x * x + y * y + z * z)), d = (float) Math.sqrt(ex * ex + ey * ey + ez * ez), h = w * (0.0014f * Math.min(1, 0.6f * d) + 0.00125f * d) / l * (y < 0 ? -1 : 1);
            float g = 0.5f + 0.5f * cos(TAU * (glints * i / (n - 1f) - run)); g *= g; g *= g; int c = blend(body, bright, g);
            if (lip) m.node(X[i] - x * h * 1.5f, Y[i] - y * h * 1.5f, Z[i] - z * h * 1.5f, .5f, .5f, dark); m.node(X[i] - x * h * (lip ? 0.35f : 1), Y[i] - y * h * (lip ? 0.35f : 1), Z[i] - z * h * (lip ? 0.35f : 1), .5f, .5f, lip ? blend(dark, c, 0.7f) : c); m.node(X[i] + x * h, Y[i] + y * h, Z[i] + z * h, .5f, .5f, c);
        }
        m.net(SOFT, false, lip ? 3 : 2);
    }
    /** From one point to another: taut, or hanging by `sag`, or trembling as it was plucked. */
    private static void span(int n, float ax, float ay, float az, float bx, float by, float bz, float sag, int salt) {
        float px = -(bz - az), pz = bx - ax, l = Math.max(0.01f, (float) Math.sqrt(px * px + pz * pz)), s = pluck * sin(swing + salt * 1.7f); px *= s / l; pz *= s / l;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), o = sin(PI * f), y; X[i] = mix(ax, bx, f) + px * o * 0.5f; y = mix(ay, by, f) - sag * o + s * o; Y[i] = Math.max(Math.min(-1.46f, Math.min(ay, by)), y < -1.1f && o > 0 ? mix(y, -1.46f + (y < -1.82f ? 0 : (y + 1.82f) * (y + 1.82f) / 1.44f), smooth(o * 4)) : y); Z[i] = mix(az, bz, f) + pz * o * 0.5f; }
    }
    /** A lead thread: two plies laid round each other, thick enough to be read from nine blocks away; the bends between its points are rounded. */
    private static final float[] QX = new float[84], QY = new float[84], QZ = new float[84];
    private static void cord(MagicMesh m, int n, float w, float glints, float run, int dark, int body, int bright) {
        int d = n <= 24 ? m.some(2, 1) : 1, k = (n - 1) * d + 1; for (int i = 0; i < k; i++) { int j = i / d; if (i % d == 0) { QX[i] = X[j]; QY[i] = Y[j]; QZ[i] = Z[j]; } else { int a = Math.max(0, j - 1), b = Math.min(n - 1, j + 2); QX[i] = (9 * (X[j] + X[j + 1]) - X[a] - X[b]) / 16; QY[i] = (9 * (Y[j] + Y[j + 1]) - Y[a] - Y[b]) / 16; QZ[i] = (9 * (Z[j] + Z[j + 1]) - Z[a] - Z[b]) / 16; } }
        int mid = blend(dark, body, 0.80f); dark = blend(dark, body, 0.22f); for (int i = 0; i < k; i++) {
            int a = Math.max(0, i - 1), b = Math.min(k - 1, i + 1); float ax = QX[b] - QX[a], ay = QY[b] - QY[a], az = QZ[b] - QZ[a], ex = m.eye(0) - QX[i], ey = (m.eye(1) - UP) - QY[i], ez = m.eye(2) - QZ[i], x = ay * ez - az * ey, y = az * ex - ax * ez, z = ax * ey - ay * ex, l = Math.max(1e-4f, len(x, y, z)), e = len(ex, ey, ez), h = w * (0.0014f * Math.min(1, 0.6f * e) + 0.00125f * e) / l * (y < 0 ? -1 : 1) * (1 + 0.14f * sin(i * 2.2f));
            float g = 0.5f + 0.5f * cos(TAU * (glints * i / (k - 1f) - run)); g *= g; g *= g; for (int c = 0; c < 4; c++) { float o = c == 0 ? -1.22f : c == 1 ? -0.62f : c == 2 ? 0.35f : 1, s = 0.5f + 0.5f * cos(i * 1.9f + c * 1.7f); m.node(QX[i] + x * h * o, QY[i] + y * h * o, QZ[i] + z * h * o, .5f, .5f, c == 0 ? dark : c == 1 ? blend(mid, body, s) : c == 2 ? blend(body, bright, 0.18f + 0.16f * s + 0.30f * g) : blend(blend(mid, body, s), bright, 0.32f * g)); } }
        m.net(SOFT, false, 4);
    }
    /** Rose silk: a lead thread from 1.18 up, below that one of the many beside it. */
    private static void silk(MagicMesh m, int n, float w, float glints, float run) { if (w >= 1.18f) cord(m, n, w * 2.9f, glints, run, PLUM, SILK, PEARL); else strand(m, n, w * 1.2f, glints, run, PLUM, SILK, PEARL, true); }
    private static void fine(MagicMesh m, int n, float w, float glints, float run) { strand(m, n, w * 1.6f, glints, run, PLUM, 0xFFB40C16, HOT, false); }
    private static void fate(MagicMesh m, int n, float w, float glints, float run) { if (w >= 1.09f) cord(m, n, w * 1.7f, glints, run, DARKRED, RED, HOT); else strand(m, n, w * 1.2f, glints, run, DARKRED, RED, HOT, true); }
    /** A thread that has been cut: it springs back to where it is held and curls up. */
    private static void sprung(int n, float ax, float ay, float az, float bx, float by, float bz, float k, int salt) {
        float left = 1 - smooth(k), r = 0.16f * smooth(k * 3) * (1 - 0.5f * k), lx = bx - ax, lz = bz - az, l = Math.max(0.01f, (float) Math.sqrt(lx * lx + lz * lz));
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), o = 9 * f * smooth(k * 2) + salt, q = r * f; X[i] = mix(ax, bx, f * left) - lz / l * q * sin(o); Y[i] = mix(ay, by, f * left) + q * cos(o) - 0.5f * f * k * k; Z[i] = mix(az, bz, f * left) + lx / l * q * sin(o); }
    }
    /** Loops wound round an upright middle. */
    private static void wound(MagicMesh m, float x, float y, float z, float rx, float rz, float high, float on, int loops, int n, int salt, float run, boolean red) {
        for (int j = 0; j < loops; j++) { float k = clamp(on * loops - j); if (k <= 0) return; float a0 = TAU * rnd(j, salt), h = y + high * (j + 0.7f * rnd(j, salt + 1)) / loops, ta = 0.10f * (rnd(j, salt + 2) - 0.5f), tb = 0.26f * (rnd(j, salt + 3) - 0.5f), g = 1 + 0.10f * rnd(j, salt + 4);
            for (int i = 0; i < n; i++) { float a = a0 + TAU * 1.03f * k * i / (n - 1f), c = cos(a), s = sin(a); X[i] = x + rx * g * c; Z[i] = z + rz * g * s; Y[i] = h + ta * c + tb * s; } if (red) fate(m, n, 1, 1, run + rnd(j, salt + 5)); else silk(m, n, 1, 1, run + rnd(j, salt + 5)); }
    }
    private static final float[] RX = new float[24], RY = new float[24], RZ = new float[24];
    /** Three threads laid round each other along X, Y, Z. */
    private static void braid(MagicMesh m, int n, float r, float twist, float run) {
        for (int i = 0; i < n; i++) { RX[i] = X[i]; RY[i] = Y[i]; RZ[i] = Z[i]; }
        for (int c = 0; c < 3; c++) { for (int i = 0; i < n; i++) { int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = RX[b] - RX[a], dz = RZ[b] - RZ[a], l = Math.max(1e-3f, len(dx, 0, dz)), f = i / (n - 1f), w = TAU * (twist * f + c / 3f), q = r * smooth(6 * Math.min(f, 1 - f)); X[i] = RX[i] - dz / l * q * cos(w); Y[i] = RY[i] + q * sin(w); Z[i] = RZ[i] + dx / l * q * cos(w); } cord(m, n, 2.6f, 2, run + 0.33f * c, ROSEDARK, ROSE, ROSELIT); }
    }
    private static void glow(MagicMesh m, float x, float y, float z, float r, int c, float a) { if (a > 0.01f) m.sprite(SOFT, true, x, y, z, r, 0, alpha(c, a)); }

    // ---- Arachne's Web
    static final float R = 4; private static final int SPOKES = 15, RINGS = 10; static final float PULL = 14;
    private static float ang(int i) { return TAU * (i + 0.36f * (rnd(i, 11) - 0.5f)) / SPOKES; }
    /** A place in the web: spoke a (may lie between two), 0 middle .. 1 rim; flat on the ground at first, then pulled up into a bowl that is highest behind the foe. */
    private static void knot(float a, float f, float len, float up, float t) {
        float far = 0.5f + 0.5f * cos(a), r = R * (0.92f + 0.07f * sin(a * 3 + 1)), h = (0.45f + 2.7f * (float) Math.pow(far, 1.4f)) * (0.96f + 0.05f * sin(a * 7)), beat = (t - PULL) % 20, wave = t > PULL + 2 ? 0.10f * sin(9 * f + t * 2.2f) * (1 - smooth(beat / 9)) * sin(PI * f) : 0;
        gx = len + cos(a) * f * r * (1 - 0.10f * up); gz = sin(a) * f * r * (1 - 0.10f * up); gy = -1.45f + h * f * f * up + wave + 0.02f * f;
    }
    /** Arachne's Web: ten threads fly from the fingers, lie down round the foe as a wheel, the spiral runs itself in between, and then both fists pull: the rim comes up and the foe hangs in the middle of a bowl of threads. Every second a jerk runs through it. */
    private static void web(MagicMesh m, float t, float dur, float len) {
        float up = over(clamp((t - PULL) / 4)), run = t * 0.05f, end = dur - 18, beat = (t - PULL) % 20, lit = t > PULL ? 1 - smooth(beat / 10) : 0; boolean own = own(m);
        for (int h = 0; h < 2; h++) for (int j = 0; j < 5; j++) {                    // from the ten fingers to the rim
            float on = ease((t - 2.5f - 0.25f * j) / 4.5f), k = (t - 24 - 1.2f * j - 0.6f * h) / 9; if (on <= 0 || k >= 1) continue; int s = h == 0 ? 2 + j : 13 - j; tip(h, j); float ax = gx, ay = gy, az = gz; knot(ang(s % SPOKES) + (s >= SPOKES ? TAU : 0), 0.99f, len, up, t); float bx = mix(ax, gx, on), by = mix(ay, gy, on) + 0.8f * sin(PI * on) * (1 - on), bz = mix(az, gz, on);
            pluck = 0.07f * (1 - smooth((t - PULL) / 8)) * smooth((t - PULL + 1) / 1); swing = t * 2.4f; int c = k > 0 ? 11 : 9; if (k > 0) sprung(c, bx, by, bz, ax, ay, az, k, j); else span(c, ax, ay, az, bx, by, bz, 0.22f * (1 - smooth((t - PULL + 3) / 4)) * on, j); silk(m, c, 1.2f, 1.3f, run * 3 + 0.19f * j + 0.5f * h);
            if (k <= 0) { knot(ang((s + 7 * h + 1) % SPOKES) + 0.2f, 0.55f + 0.08f * j, len, up, t); span(7, ax, ay, az, mix(ax, gx, on), mix(ay, gy, on) + 0.8f * sin(PI * on) * (1 - on), mix(az, gz, on), 0.30f * (1 - smooth((t - PULL + 3) / 4)) * on, j + 5); fine(m, 7, 1, 1.7f, run * 3 + 0.31f * j); }
        }
        pluck = 0;
        for (int i = 0; i < SPOKES; i++) {                                           // the wheel
            float on = ease((t - 6 - 1.5f * rnd(i, 21)) / 4), cut = clamp((t - end - 7 * rnd(i, 22)) / 8); if (on <= 0 || cut >= 1) continue; float a = ang(i), g = 1 - cut * cut; int n = m.some(9, 6);
            for (int q = 0; q < n; q++) { float f = q / (n - 1f) * on * g; knot(a + 0.5f * cut * f * f * sin(6 * f + i), f, len, up * (1 - 0.6f * cut), t); X[q] = gx; Y[q] = gy + 0.35f * cut * f * sin(9 * f); Z[q] = gz; } silk(m, n, 1.25f, 1, -0.05f * (t - PULL) * (lit > 0 ? 1 : 0.3f) + 0.13f * i);
            if (on >= 1 && cut <= 0) { knot(a, 1, len, up, t); float rx = gx, ry = gy, rz = gz, o = 1.0f + 0.5f * rnd(i, 23), bx = len + cos(a) * (R + o), bz = sin(a) * (R + o); pluck = 0.05f * lit; swing = t * 2.6f; span(4, rx, ry, rz, bx, -1.46f, bz, 0, i); fine(m, 4, 1.1f, 1, run + 0.2f * i); pluck = 0;          // stitched into the ground
                for (int c = 0; c < 2; c++) { float d = 0.10f * (c == 0 ? 1 : -1); X[0] = bx - 0.10f; Y[0] = -1.475f; Z[0] = bz - d; X[1] = bx + 0.10f; Y[1] = -1.475f; Z[1] = bz + d; strand(m, 2, 1.4f, 1, 0, PLUM, 0xFF2A0206, SILK, false); } }
            if (i % 2 == 0) { float o = R + 1.1f; flung(m, len + cos(a) * o, -1.47f, sin(a) * o, cos(a), sin(a), 0.6f, 0.25f, 0.20f, (t - PULL - rnd(i, 24)) / 12, SOIL, DUST); }
        }
        int rings = m.some(RINGS, 5); float whole = rings * SPOKES, at = whole * smooth((t - 7) / 8);      // the spiral that runs itself in
        for (int i = 0; i < Math.min(whole, at); i++) {
            int s = i % SPOKES; float cut = clamp((t - end + 3 - 9 * rnd(i, 25)) / 4); if (cut >= 1 || rnd(i, 26) > 0.955f) continue; float f0 = level(i, rings), f1 = level(i + 1, rings), a0 = ang(s), a1 = ang((s + 1) % SPOKES) + (s == SPOKES - 1 ? TAU : 0), on = Math.min(1, at - i);
            for (int q = 0; q < 3; q++) { float g = q * 0.5f * on; knot(mix(a0, a1, g), mix(f0, f1, g) * (1 - 0.055f * sin(PI * g)), len, up, t); X[q] = gx; Y[q] = gy - 0.03f * sin(PI * g) - cut * cut * 0.8f; Z[q] = gz; } if (i % 4 == 0) silk(m, 3, 0.9f * (1 - cut), 0.5f, 0.08f * t + 0.31f * i); else fine(m, 3, 1.0f * (1 - cut), 0.5f, 0.08f * t + 0.31f * i);
            if (i >= at - 1.2f && at < whole) glow(m, gx, gy, gz, 0.30f, 0xFFFF6A50, 0.9f);
        }
        float rim = ease((t - PULL + 1) / 3); if (rim > 0) for (int s = 0; s < SPOKES; s++) {               // and a doubled edge that closes it
            float cut = clamp((t - end - 6 * rnd(s, 27)) / 4), a0 = ang(s), a1 = ang((s + 1) % SPOKES) + (s == SPOKES - 1 ? TAU : 0); if (cut >= 1) continue; for (int q = 0; q < 4; q++) { float g = q / 3f * rim; knot(mix(a0, a1, g), 0.985f - 0.035f * sin(PI * g), len, up, t); X[q] = gx; Y[q] = gy - 0.05f * sin(PI * g) - cut * cut * 0.8f; Z[q] = gz; } silk(m, 4, 1.3f * (1 - cut), 1, 0.08f * t + 0.27f * s); }
        float hold = ease((t - PULL + 2) / 3) * (1 - smooth((t - end - 3) / 7)); wound(m, len, -1.40f, 0, 0.42f, 0.44f, 1.15f, hold, 7, 11, 31, run * 2, false);                       // round the foe's legs and body
        if (hold > 0) for (int i = 0; i < 9; i++) { float a = TAU * (i + rnd(i, 41)) / 9; knot(a, 0.42f + 0.2f * rnd(i, 42), len, up, t); float bx = gx, by = gy, bz = gz; pluck = 0.05f * lit; swing = t * 2.6f; span(5, len + 0.42f * cos(a), -1.1f + 0.8f * rnd(i, 43), 0.42f * sin(a), mix(len, bx, hold), mix(-0.8f, by, hold), bz * hold, 0, i); fine(m, 5, 1.1f, 1, run * 2 + 0.3f * i); } pluck = 0;
        for (int i = 0, n = m.some(16, 8); i < n && lit > 0 && t < end; i++) { float f = 0.2f + 0.8f * rnd(i, 51), w = 1 - Math.min(1, Math.abs(f - beat / 8f) * 4); if (w > 0) { knot(ang(i * 5 % SPOKES), f, len, up, t); glow(m, gx, gy, gz, 0.16f, PEARL, w); } }
    }
    private static float level(int i, int rings) { return 0.13f + 0.86f * (float) Math.pow(i / (rings * (float) SPOKES), 0.85f); }
    /** Past the mark and back: the way a thread is pulled tight. */
    private static float over(float k) { return k <= 0 ? 0 : k >= 1 ? 1 : 1 - (1 - k) * (1 - k) * cos(k * 5); }

    // ---- Dancing Doll
    static final float TAUT = 11, LET = 66;
    /** The joints of the doll as the film's foe has them: head, hands, knees, shoulders (x ahead of the foe, y over its feet, z to the right). In the game: the same places on the hit box. */
    static final float[][] J = new float[7][3];
    static float jerk(float x) { x -= (float) Math.floor(x); return x < 0.16f ? smooth(x / 0.16f) : x < 0.5f ? 1 : x < 0.66f ? 1 - smooth((x - 0.5f) / 0.16f) : 0; }
    /** How far each arm is lifted (0 hangs .. 1 straight up), how high the feet are, how the body rocks. */
    static float lift(int side, float t) { float on = smooth((t - TAUT) / 2) * (1 - smooth((t - LET) / 3)); return on * (0.42f + 0.50f * jerk(t / 14 + 0.5f * side) - 0.05f * sin(t)); }
    static float hop(float t) { float on = smooth((t - TAUT) / 2) * (1 - smooth((t - LET - 1) / 3)); return on * (0.16f + 0.16f * Math.abs(sin(PI * t / 7))); }
    static float rock(float t) { return smooth((t - TAUT) / 2) * (1 - smooth((t - LET) / 4)) * 0.16f * (2 * jerk(t / 14) - 1); }
    static float knee(int side, float t) { return smooth((t - TAUT) / 2) * (1 - smooth((t - LET) / 3)) * jerk(t / 14 + 0.5f * side + 0.08f); }
    static void joints(float t) {
        float y = hop(t), k = rock(t); set(J[0], 0, 1.95f + y, -1.9f * k); for (int s = 0; s < 2; s++) { float e = s == 0 ? 1 : -1, a = PI * lift(s, t); set(J[3 + s], -0.20f - 0.25f * knee(s, t), 0.42f + y + 0.22f * knee(s, t), 0.13f * e - 0.4f * k); set(J[5 + s], 0, 1.45f + y, 0.38f * e - 1.4f * k); set(J[1 + s], -0.10f, 1.40f + y - 0.62f * cos(a), 0.38f * e - 1.4f * k + 0.62f * sin(a) * e); }
    }
    private static void set(float[] a, float x, float y, float z) { a[0] = x; a[1] = y; a[2] = z; }
    /** One beam of the cross over the doll: thread wound tight round nothing, in rows. */
    private static void beam(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float w, float on, int rows, int salt) {
        for (int i = 0; i < rows; i++) {
            float q = clamp(on * (rows + 4) - i) , c = -half + 2 * half * i / rows, d = -half + 2 * half * (i + 1.02f) / rows, r = w * (0.86f + 0.22f * rnd(i, salt) + (i < 2 || i > rows - 3 ? 0.35f : 0)); if (q <= 0) return; int hi = blend(SILK, PEARL, 0.35f * rnd(i, salt + 1)), lo = i % 2 == 0 ? 0xFFB00E18 : 0xFF8E0A12;
            float ux = -dz, uz = dx; boolean post = dy > 0.9f; for (int k = 0; k <= 4; k++) { float a = TAU * (k * q + 0.5f) / 4, s = sin(a) * r, o = cos(a) * r; int col = k == 0 || k == 4 ? i % 2 == 0 ? hi : SILK : k == 1 ? i % 2 == 0 ? hi : SILK : lo; if (post) { m.node(x + o, y + c, z + s, .5f, .5f, col); m.node(x + o, y + d, z + s, .5f, .5f, col); continue; } m.node(x + dx * c + ux * o, y + dy * c + s, z + dz * c + uz * o, .5f, .5f, col); m.node(x + dx * d + ux * o, y + dy * d + s, z + dz * d + uz * o, .5f, .5f, col); } m.net(SOFT, false, 2);
        }
    }
    /** Dancing Doll: ten threads leave the fingers and bite into the foe's joints; over it a cross winds itself out of thread, and from then on it hangs there: when the fingers move, the arms and knees of the foe jerk up. */
    private static void doll(MagicMesh m, float t, float dur, float len) {
        joints(t); float over = ease((t - 6) / 6), let = (t - LET) / 11, y0 = -1.5f, high = 3.25f + 0.5f * hop(t) + 0.6f * ease((t - TAUT + 1) / 2), tilt = 1.5f * rock(t), nod = 0.10f * sin(t * 0.45f), gone = clamp((t - LET - 1) / 10);
        float cx = len, cy = y0 + high, cz = -0.6f * rock(t), run = t * 0.09f; pluck = t < TAUT ? 0 : 0.09f * (1 - smooth((t - TAUT) / 7)) + 0.030f * jerk(t / 7); swing = t * 2.3f;
        for (int h = 0; h < 2; h++) for (int j = 0; j < 5; j++) {                    // fingers to the cross
            float on = ease((t - 2 - 0.35f * j - 0.2f * h) / 4.5f); if (on <= 0 || let - 0.03f * j >= 1) continue; tip(h, j); float ax = gx, ay = gy, az = gz, e = h == 0 ? 1 : -1, bx, by, bz; if (j < 3) { float o = e * (1.0f - 0.12f * j); bx = cx; by = cy + o * tilt; bz = cz + o; } else { float o = j == 3 ? 0.7f : -0.7f; bx = cx + o; by = cy + o * nod; bz = cz + 0.1f * e; }
            int first = h * 5 + j; if (t < TAUT) { float w = smooth((t - 7.5f) / 3.5f); joint(first % 7); bx = mix(len + gx, bx, w); by = mix(y0 + gy, by, w); bz = mix(gz, bz, w); }      // first straight to the foe, then lifted over it
            bx = mix(ax, bx, on); by = mix(ay, by, on); bz = mix(az, bz, on); if (let > 0.03f * j) sprung(16, ax, ay, az, bx, by, bz, let - 0.03f * j, first); else span(10, ax, ay, az, bx, by, bz, 0.35f * (1 - smooth((t - 9) / 2)), first); silk(m, let > 0.03f * j ? 16 : 10, 1.35f, 1.6f, run * 1.6f + 0.23f * first);
            if (let <= 0) { span(7, ax, ay, az, mix(bx, cx, 0.35f), by + 0.02f, mix(bz, cz, 0.35f), 0.5f * (1 - smooth((t - 9) / 2)), first + 11); fine(m, 7, 1, 2.1f, run * 2 + 0.37f * first); } }
        if (over > 0 && gone < 1) { float w = 0.085f * (1 - gone); beam(m, cx, cy - 1.6f * gone * gone, cz, 0, tilt, 1, 1.05f, w, ease((t - 8) / 5) * (1 - gone), m.some(26, 14), 61); beam(m, cx, cy + 0.02f - 1.6f * gone * gone, cz, 1, nod, 0, 0.72f, w * 0.9f, ease((t - 9.5f) / 4) * (1 - gone), m.some(18, 10), 65); }
        for (int k = 0; k < 7; k++) for (int c = 0; c < (k == 1 || k == 2 ? 2 : 1); c++) {      // the cross to the joints
            float on = ease((t - 8.5f) / 2.5f); if (on <= 0 || let >= 0.55f) continue; joint(k); float o = k == 0 ? 0 : (k % 2 == 1 ? 1 : -1) * (k < 3 ? 0.98f - 0.05f * c : k < 5 ? 0.45f : 0.62f), ax = cx + (k == 0 ? 0.05f : 0), ay = cy + o * tilt - 0.06f, az = cz + o; if (k > 2 && k < 5) { ax = cx - 0.62f; ay = cy - 0.62f * nod; az = cz + 0.03f * o; }
            float jx = len + gx + 0.03f * c, jy = y0 + gy, jz = gz + 0.05f * c; if (let > 0) sprung(12, ax, ay - 1.6f * gone * gone, az, jx, jy, jz, let * 1.8f, k); else span(6, mix(jx, ax, on), mix(jy, ay, on), mix(jz, az, on), jx, jy, jz, 0, 20 + k); silk(m, let > 0 ? 12 : 6, 1.25f, 1.1f, run * 2 + 0.4f * k); }
        pluck = 0; if (t > 6 && let < 0.3f) for (int k = 0; k < 7; k++) { joint(k); float g = 1 - smooth((t - 6.5f - 0.3f * k) / 6); glow(m, len + gx, y0 + gy, gz, 0.10f + 0.20f * g, 0xFFFF7A60, 0.35f + 0.6f * g); if (k > 0 && k < 5) wound(m, len + gx, y0 + gy - 0.05f, gz, 0.13f, 0.13f, 0.10f, ease((t - 7) / 3), 2, 7, 70 + k, run, false); }
        for (int i = 0; i < 6; i++) { float beat = TAUT + 7 * i + 3.5f; joint(3 + i % 2); flung(m, len + gx, -1.47f, gz, i % 2 == 0 ? 0.3f : -0.3f, i % 2 == 0 ? 0.9f : -0.9f, 0.7f, 0.2f, 0.20f, (t - beat) / 10, SOIL, DUST); } flung(m, len, -1.47f, 0.2f, -0.4f, 0.9f, 1.0f, 0.3f, 0.26f, (t - LET - 3) / 11, SOIL, DUST); flung(m, len, -1.47f, -0.2f, -0.4f, -0.9f, 1.0f, 0.3f, 0.26f, (t - LET - 3.5f) / 11, SOIL, DUST);
    }
    private static void joint(int k) { gx = J[k][0]; gy = J[k][1]; gz = J[k][2]; }

    // ---- Rouge
    static final float TAP = 73, HOLD = 13; private static final float PX = 0.0235f, CX = 1.15f, CY = -0.60f, SX = -0.10f, SY = -0.10f, SZ = 0.41f;
    /** The moves of the wooden man, the caster and the blow stand still while fate is changed. */
    static float still(float t) { return t < TAP + 0.6f ? t : Math.max(TAP + 0.6f, t - HOLD); }
    /** How far the whole world has turned red, 0..1: at once at the touch, and gone with a snap when the thread lies another way. */
    static float red(float t) { float k = t - TAP; return k < -0.2f ? 0 : k < HOLD ? smooth((k + 0.2f) / 0.7f) : 1 - smooth((k - HOLD) / 2.2f); }
    /** The shot of the film's foe: where it is and which way it looks. It would hit; the cat touches it; it stands in the air, is drawn back a little and given another way. */
    static void shot(float t, float len, float[] o) {
        float k = still(t) - TAP; if (k <= 0) { set3(o, 1.95f - 1.55f * k, -0.12f, 0.02f, -1, 0, 0); return; }
        if (k < 6) { float q = smooth((k - 0.6f) / 4.4f); set3(o, 1.95f + 2.4f * q, -0.12f + 0.25f * q, 0.02f - 0.3f * q, -1, 0.25f * q, -0.55f * q); return; }
        path(Math.min(1, (k - 6) / 9), o);
    }
    /** The new way of the blow, {@code q} 0..1: round the caster and into the ground behind him. */
    private static void path(float q, float[] o) { float g = 1 - q, a = g * g * g, b = 3 * g * g * q, c = 3 * g * q * q, d = q * q * q; set3(o, a * 4.35f + b * 1.8f + c * -0.5f + d * -5.5f, a * 0.13f + b * 1.0f + c * 1.2f + d * -1.30f, a * -0.28f + b * -2.2f + c * -2.8f + d * -2.4f, g * g * -2.55f + 2 * g * q * -2.3f + q * q * -5, g * g * 0.87f + 2 * g * q * 0.2f + q * q * -2.5f, g * g * -1.92f + 2 * g * q * -0.6f + q * q * 0.4f); }
    private static void set3(float[] o, float x, float y, float z, float dx, float dy, float dz) { float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz); o[0] = x; o[1] = y; o[2] = z; o[3] = dx / l; o[4] = dy / l; o[5] = dz / l; }
    static final float[] PATH = new float[6];

    // ==== Vanessa's other pages and the basic ones. Dark weave: plum cloth; everything else is rose silk. The red of fate and the cat stay with Rouge.
    private static final int NIGHT = 0xFF140203, WEFT = 0xFF6E0810, ROSE = 0xFFC8101C, ROSEDARK = 0xFF4A060C, ROSELIT = 0xFFFF9A88;
    /** How the foe of a page hangs in its threads: both arms (0 hangs .. 1 straight up), its height, its sway, both knees. */
    static final float[] HANG = new float[6];
    static void hang(String page, float t) {
        float a = 0, h = 0, r = 0, k = 0; switch (page) {
            case "dancing_doll" -> { HANG[0] = lift(0, t); HANG[1] = lift(1, t); HANG[2] = hop(t); HANG[3] = rock(t); HANG[4] = knee(0, t); HANG[5] = knee(1, t); return; }
            case "arresting_dark_weave" -> { float on = smooth((t - 13) / 1.5f) * (1 - smooth((t - 70) / 5)); r = on * 0.05f * sin(t * 1.9f) * (1 - smooth((t - 15) / 26)); }
            case "dancing_doll_recall" -> { t = pulled(t); float on = smooth((t - 7) / 2) * (1 - smooth((t - 17) / 5)); a = 0.50f * on + 0.06f * on * sin(t * 1.3f); h = 0.95f * smooth((t - 8) / 3) * (1 - smooth((t - 13) / 4)); k = 0.7f * on; r = 0.05f * on * sin(t * 0.9f); }
            case "thread_trap" -> { float q = t - CAUGHT, on = smooth(q / 1.5f) * (1 - smooth((q - 34) / 4)); HANG[0] = on * (0.62f + 0.05f * sin(1.7f * q)); HANG[1] = on * (0.36f + 0.05f * sin(1.3f * q + 1)); HANG[2] = 1.35f * over(clamp((q - 0.5f) / 5)) * (1 - smooth((q - 34) / 5)); HANG[3] = on * (0.20f + 0.07f * sin(0.5f * q) + 0.12f * sin(1.6f * q) * (1 - smooth(q / 14))); HANG[4] = on * 0.85f; HANG[5] = on * 0.25f; return; }
            case "tripwire_snare" -> { float q = t - TRIP; r = 0.34f * smooth(q / 1.6f) * (1 - smooth((q - 7) / 7)); k = 0.9f * smooth(q / 1.5f) * (1 - smooth((q - 9) / 7)); a = 0.40f * smooth(q / 2) * (1 - smooth((q - 7) / 8)); h = 0.22f * smooth(q / 1.5f) * (1 - smooth((q - 2) / 3)); }
            case "thread_needle" -> { for (int i = 0; i < 3; i++) { float q = t - NEEDLE - 7.2f * i; r += (i % 2 == 0 ? 0.12f : -0.12f) * smooth(q) * (1 - smooth((q - 1.5f) / 5)); } k = 0.25f * smooth((t - NEEDLE - 17) / 3) * (1 - smooth((t - 44) / 5)); }
            case "silk_swing" -> { return; }
            case "razor_weave" -> { float q = t - 5; r = 0.22f * smooth(q) * (1 - smooth((q - 4) / 10)); a = 0.28f * smooth(q / 1.5f) * (1 - smooth((q - 5) / 8)); k = 0.3f * smooth(q / 2) * (1 - smooth((q - 8) / 10)); }
            case "stitching_threads" -> { float on = smooth((t - 9) / 5) * (1 - smooth((t - 28) / 8)); a = 0.10f * (1 - smooth((t - 12) / 6)) + 0.16f * on; h = 0.14f * on; k = 0.22f * (1 - smooth((t - 14) / 5)); r = -0.12f * (1 - smooth((t - 12) / 6)); }
            case "thousand_threads" -> { float q = t - THOUSAND, on = smooth(q / 1.2f) * (1 - smooth((t - 45) / 4)); HANG[0] = on * (0.58f + 0.04f * sin(1.9f * q)); HANG[1] = on * (0.40f + 0.04f * sin(1.6f * q)); HANG[2] = on * (0.55f * smooth(q / 4)); HANG[3] = on * 0.10f * sin(0.5f * q); HANG[4] = on * 0.55f; HANG[5] = on * 0.15f; return; }
            case "thread_cage" -> { float q = t - CAGED - 5, on = smooth(q / 2) * (1 - smooth((t - 76) / 5)); a = 0.12f * on * (1 + 0.5f * sin(0.9f * t)) * (1 - smooth((q - 8) / 10)); r = 0.10f * on * sin(0.8f * q) * (1 - smooth((q - 4) / 24)); k = 0.25f * on; }
            case "crimson_loom" -> { float on = smooth((t - LOOMED + 0.8f) / 1.6f) * (1 - smooth((t - 84) / 5)), jar = (float) Math.exp(-0.3f * Math.max(0, t - LOOMED)); HANG[0] = on * 0.52f; HANG[1] = on * 0.36f; HANG[2] = on * (0.45f + 0.2f * jar); HANG[3] = on * 0.05f * jar * sin(3 * t); HANG[4] = on * 0.35f; HANG[5] = on * 0.15f; return; }
            case "ultimate_thread" -> { float on = smooth((t - WOVE + 0.8f) / 1.6f) * (1 - smooth((t - 196) / 5)), q = 0.10f * smooth((t - 60) / 60) * (1 - on), jar = (float) Math.exp(-0.3f * Math.max(0, t - WOVE)); HANG[0] = on * 0.60f + q; HANG[1] = on * 0.40f + q; HANG[2] = on * (0.9f + 0.3f * jar); HANG[3] = on * 0.05f * jar * sin(3 * t) + 0.3f * q * sin(0.3f * t); HANG[4] = on * 0.45f; HANG[5] = on * 0.2f; return; }
            case "puppet_strings" -> { float on = smooth((t - STRUNG) / 1.5f) * (1 - smooth((t - 62) / 2.5f)), jolt = jolt(t); HANG[0] = on * (0.16f + 0.30f * jolt); HANG[1] = on * (0.10f + 0.42f * jolt); HANG[2] = on * (0.85f + 0.35f * jolt); HANG[3] = on * 0.10f * sin(0.22f * t); HANG[4] = on * (0.20f + 0.5f * jolt); HANG[5] = on * (0.10f + 0.6f * jolt); return; }
            case "red_thread" -> { float on = smooth((t - 14) / 2) * (1 - smooth((t - 74) / 4)); r = on * 0.045f * sin(t * 1.6f); }
            case "thread_mending" -> { float on = 1 - smooth((t - 26) / 14); r = 0.09f * on; a = 0.05f * smooth((t - 34) / 8); k = 0.18f * on; }
            case "thread_whip" -> { float q = t - 8; a = 0.45f * smooth(q / 1.5f) * (1 - smooth((q - 6) / 6)); h = 0.35f * smooth(q / 2) * (1 - smooth((q - 3) / 3)); k = 0.4f * smooth(q / 2) * (1 - smooth((q - 6) / 5)); }
            default -> { } }
        HANG[0] = HANG[1] = a; HANG[2] = h; HANG[3] = r; HANG[4] = HANG[5] = k;
    }
    /** How far the foe has been moved along her look since the start. */
    static float moved(String page, float t, float len) { return switch (page) { case "thousand_threads" -> -1.6f * ease((t - THOUSAND - 2.5f) / 5); case "ultimate_thread" -> 2.4f - 2.4f * ease((t - WOVE) / 4); case "dancing_doll_recall" -> -(len - 3) * reel(t); case "thread_trap" -> 4.2f * (1 - clamp((t - 34) / (CAUGHT - 34))); case "thread_whip" -> -2.4f * ease((t - 8.5f) / 6); default -> 0; }; }
    /** The places on the foe where threads take hold, for the way it hangs now. */
    private static void posed(String page, float t) { hang(page, t); float y = HANG[2], k = HANG[3]; set(J[0], 0, 1.95f + y, -1.9f * k); for (int s = 0; s < 2; s++) { float e = s == 0 ? 1 : -1, a = PI * HANG[s]; set(J[3 + s], -0.20f - 0.25f * HANG[4 + s], 0.42f + y + 0.22f * HANG[4 + s], 0.13f * e - 0.4f * k); set(J[5 + s], 0, 1.45f + y, 0.38f * e - 1.4f * k); set(J[1 + s], -0.10f, 1.40f + y - 0.62f * cos(a), 0.38f * e - 1.4f * k + 0.62f * sin(a) * e); } }
    private static void cut(MagicMesh m, int n, float ax, float ay, float az, float bx, float by, float bz, float k, int salt, float w) { if (k >= 1) return; sprung(n, ax, ay, az, bx, by, bz, k, salt); silk(m, n, w, 1.3f, 0.1f * salt); }

    // ---- Arresting Dark Weave
    /** A strip of dark cloth that runs round an upright middle: a dark ground, and on it weft threads that show and hide by turns, as in a real weave. k = how much of the round is there, lean = how it hangs aslant. */
    private static void cloth(MagicMesh m, float x, float y, float z, float r, float high, float from, float k, float lean, int n, int rows, float run) {
        if (k <= 0.02f) return; for (int i = 0; i < n; i++) { float a = from + TAU * 1.04f * k * i / (n - 1f), c = cos(a), s = sin(a), up = y + lean * r * sin(a + from); m.node(x + c * r, up - high / 2, z + s * r, .5f, .5f, NIGHT); m.node(x + c * r, up + high / 2, z + s * r, .5f, .5f, 0xFF240306); } m.net(SOFT, false, 2);
        for (int j = 0; j < rows; j++) { float h = high * ((j + 0.5f) / rows - 0.5f); for (int i = 0; i < n; i++) { float a = from + TAU * 1.04f * k * i / (n - 1f); X[i] = x + cos(a) * (r + 0.012f); Y[i] = y + lean * r * sin(a + from) + h; Z[i] = z + sin(a) * (r + 0.012f); } strand(m, n, j == 0 || j == rows - 1 ? 1.35f : 1.0f, (n - 1) * 0.5f, 0.5f * (j % 2) + run * 0.02f, NIGHT, WEFT, j % 3 == 1 ? PEARL : SILK, false); }
    }
    /** Arresting Dark Weave: dark threads shoot low over the grass and stand up round the foe; three broad strips of dark cloth weave themselves in the air and wheel round it, wide; then she closes both fists, the strips snap shut one above the other, and guy lines nail the bundle to the ground. Only the head stays free. */
    private static void weave(MagicMesh m, float t, float dur, float len) {
        float hit = 13, loose = smooth((t - 70) / 12), run = t * 0.4f; posed("arresting_dark_weave", t); float sway = -0.9f * HANG[3];
        for (int h = 0; h < 2; h++) for (int j = 0; j < 5; j++) {                    // from the fingers to the strips
            float on = ease((t - 2.2f - 0.25f * j) / 4), off = (t - 20 - 1.3f * j - 0.6f * h) / 8; if (on <= 0 || off >= 1) continue; tip(h, j); float a = PI / 2 * (h == 0 ? 1 : -1) + 0.3f * (j - 2), r = 0.45f + 1.75f * (1 - ease((t - hit) / 2)), bx = mix(gx, len + r * cos(a), on), by = mix(gy, -1.1f + 0.28f * j, on), bz = mix(gz, r * sin(a), on);
            pluck = 0.08f * (1 - smooth((t - hit) / 6)) * smooth(t - hit + 1); swing = t * 2.2f; if (off > 0) cut(m, 12, bx, by, bz, gx, gy, gz, off, j, 1.1f); else { span(10, gx, gy, gz, bx, by, bz, 0.30f * (1 - smooth((t - hit + 2) / 2)) * on, j); cord(m, 10, 2.4f, 1.5f, t * 0.16f + 0.2f * j, NIGHT, 0xFF7C0A12, PEARL); } }
        pluck = 0; for (int i = 0; i < 3; i++) {                                      // the three strips
            float k = ease((t - 5.5f - 0.7f * i) / 5), shut = over(clamp((t - hit - 0.6f * i) / 2.5f)), r = mix(2.2f - 0.25f * i, 0.57f, shut) + 0.5f * loose * loose, way = i % 2 == 0 ? 1 : -1, y = mix(-1.05f + 0.75f * i, -1.10f + 0.42f * i, shut) - 0.5f * loose * i * 0.4f; k *= 1 - loose; float spin = way * (0.50f * Math.min(t, hit + 2) + 1.6f * i) + 0.9f * way * loose * 4;
            cloth(m, len, y, sway * i * 0.4f, r, mix(0.50f, 0.40f, shut), spin, k, 0.16f * way * (1 - 0.6f * shut) , m.some(22, 13), m.some(5, 4), way * run * (1 - shut)); }
        if (t > hit) wound(m, len, -1.35f, sway * 0.5f, 0.59f, 0.59f, 1.15f, ease((t - hit - 1) / 5) * (1 - smooth((t - 68) / 6)), 5, 11, 301, 0.05f * t, false);      // tied over it
        for (int i = 0; i < 7; i++) {                                                // the guy lines
            float a = TAU * (i + 0.4f * rnd(i, 311)) / 7, on = ease((t - hit - 1.5f - 0.35f * i) / 2.5f), off = (t - 68 - 3 * rnd(i, 312)) / 9, y = -1.1f + 0.95f * rnd(i, 313), gox = len + cos(a) * 2.3f, goz = sin(a) * 2.3f; if (on <= 0 || off >= 1) continue; float bx = len + 0.59f * cos(a), bz = 0.59f * sin(a);
            pluck = 0.05f * (1 - smooth((t - 16) / 20)); swing = t * 2.6f; if (off > 0) cut(m, 9, gox, -1.45f, goz, bx, y, bz, off, i, 1); else { span(5, bx, y, bz, mix(bx, gox, on), mix(y, -1.46f, on), mix(bz, goz, on), 0, i); cord(m, 5, 2.4f, 1.2f, 0.05f * t + 0.3f * i, NIGHT, 0xFF900C16, PEARL); if (on >= 1) stitch(m, gox, goz, 0.13f); }
            if (i % 2 == 0) flung(m, gox, -1.47f, goz, cos(a), sin(a), 0.7f, 0.3f, 0.2f, (t - hit - 3.5f - 0.35f * i) / 11, SOIL, DUST); }
        pluck = 0; float snap = (t - hit) / 5; if (snap > 0 && snap < 1) for (int i = 0; i < 2; i++) for (int j = 0; j < 9; j++) { float a = TAU * (j + rnd(j, 321 + i)) / 9, d = 0.6f + 1.2f * ease(snap); X[0] = len + cos(a) * d; Y[0] = -0.75f + 0.6f * i; Z[0] = sin(a) * d; X[1] = len + cos(a) * (d + 0.5f * (1 - snap)); Y[1] = Y[0] + 0.1f; Z[1] = sin(a) * (d + 0.5f * (1 - snap)); strand(m, 2, 1.3f * (1 - snap), 1, 0, PLUM, SILK, PEARL, false); }
    }
    /** A small cross stitch in the turf. */
    private static void stitch(MagicMesh m, float x, float z, float s) { for (int c = 0; c < 2; c++) { float d = c == 0 ? s : -s; X[0] = x - s; Y[0] = -1.475f; Z[0] = z - d; X[1] = x + s; Y[1] = -1.475f; Z[1] = z + d; strand(m, 2, 1.4f, 1, 0, PLUM, 0xFF2A0206, SILK, false); } }

    // ---- Dancing Doll: Recall
    static float reel(float t) { float k = clamp(t / 8); return k * k * (3 - 2 * k) * 0.35f + 0.65f * k; }
    /** The server pulls for eight ticks from the cast on: the strings are there within the first tick, everything after it runs with the pull. */
    static float pulled(float t) { return t < 1 ? 3 + 5 * t : t + 7; }
    /** Dancing Doll: Recall: the strings take hold, she rips both hands back, and the doll comes flying to her on ten taut strings, arms spread, feet dragging; the slack is wound in on her arms as it comes. It lands before her, and the strings fall off it in curls. */
    private static void recall(MagicMesh m, float t0, float dur, float len) {
        float t = pulled(t0); posed("dancing_doll_recall", t0); float at = len + moved("dancing_doll_recall", t0, len), y0 = -1.5f, off = (t - 20) / 16, run = t * 0.2f; swing = 2.4f * t;
        for (int h = 0; h < 2; h++) for (int j = 0; j < 5; j++) {
            float on = ease((t - 2 - 0.3f * j) / 3.5f), o = off - 0.05f * j; if (on <= 0 || o >= 1) continue; tip(h, j); joint(j == 0 ? 1 + h : j == 1 ? 5 + h : j == 2 ? 0 : j == 3 ? 3 + h : 1 + h); float jx = at + gx, jy = y0 + gy - (j == 4 ? 0.1f : 0), jz = gz; tip(h, j); pluck = t < 7.5f ? 0 : 0.07f * (1 - smooth((t - 8) / 8)); if (o > 0) cut(m, 14, gx, gy, gz, jx, jy, jz, o, h * 5 + j, 1.2f); else { span(9, gx, gy, gz, mix(gx, jx, on), mix(gy, jy, on), mix(gz, jz, on), (t < 7 ? 0.35f * (1 - smooth((t - 5.5f) / 1.5f)) : 0.25f * smooth((t - 16) / 3)) * on, h * 5 + j); silk(m, 9, 1.35f, 1.6f, -run * 1.5f + 0.23f * (h * 5 + j)); } }
        pluck = 0; if (t > 5.5f && off < 0.4f) for (int k = 0; k < 7; k++) { joint(k); float g = 1 - smooth((t - 6 - 0.2f * k) / 5); glow(m, at + gx, y0 + gy, gz, 0.10f + 0.16f * g, 0xFFFF7A60, 0.3f + 0.6f * g); wound(m, at + gx, y0 + gy - 0.05f, gz, k == 0 ? 0.28f : 0.14f, k == 0 ? 0.28f : 0.14f, 0.12f, ease((t - 5.5f) / 2), 2, 7, 330 + k, run, false); }
        float in = smooth((t - 8) / 8), out = smooth((t - 36) / 10); for (int h = 0; h < 2; h++) for (int i = 0; i < 7; i++) { float k = clamp(in * 8 - i) * (1 - clamp(out * 8 - 7 + i)); if (k > 0) sleeve(m, h, 0.10f + 0.075f * i + 0.02f * rnd(i, 341), 0.135f + 0.02f * rnd(i, 342), k, 0.05f * (rnd(i, 343) - 0.5f), 0.1f * t + 0.2f * i, 1.25f); }      // wound in on the forearms
        for (int i = 0; i < 6; i++) { float a = 0.9f * (i - 2.5f), k = (t - 8 - 0.8f * i) / 9, x0 = at + 0.4f + 0.35f * i * smooth((t - 8) / 4), l = (1.2f + rnd(i, 351)) * sin(PI * clamp((t - 8) / 10)); if (l > 0.02f) { X[0] = x0; Y[0] = y0 + 0.35f + 0.26f * i; Z[0] = 0.13f * a; X[1] = x0 + l; Y[1] = Y[0] - 0.05f; Z[1] = Z[0] * 1.2f; strand(m, 2, 0.9f, 1, 0, PLUM, SILK, PEARL, false); }       // the haste of it
            float mark = len - (len - 3) * (i + 0.5f) / 6; if (i < 5) flung(m, mark, -1.47f, i % 2 == 0 ? 0.15f : -0.15f, 0.7f, i % 2 == 0 ? 0.7f : -0.7f, 0.8f, 0.25f, 0.18f, (t - 8.5f - 1.4f * i) / 11, SOIL, DUST); if (t > 9 + 1.4f * i) for (int s = -1; s < 2; s += 2) { float e = smooth((t - 9 - 1.4f * i) / 1.5f) * (1 - smooth((t0 - dur + 9) / 7)); X[0] = mark + 0.55f; X[1] = mark - 0.35f; Y[0] = Y[1] = -1.475f; Z[0] = 0.13f * s; Z[1] = 0.13f * s + 0.03f * sin(i); strand(m, 2, 2.6f * e, 1, 0, SOIL, SOIL, 0xFF6A4E36, false); } }      // where its feet dragged
        flung(m, 3, -1.47f, 0.2f, 0.5f, 0.8f, 1.2f, 0.4f, 0.28f, (t - 16) / 12, SOIL, DUST); flung(m, 3, -1.47f, -0.2f, 0.5f, -0.8f, 1.2f, 0.4f, 0.28f, (t - 16.4f) / 12, SOIL, DUST);
    }
    /** One turn of thread round an arm, square as the arm is: up = how far from the hand, half = how far off its middle. */
    private static void sleeve(MagicMesh m, int hand, float up, float half, float k, float lean, float run, float w) {
        float[][] a = ARM[hand]; for (int i = 0; i < 6; i++) { float q = PI / 4 + TAU * 1.0f * k * i / 5f * 1.25f, c = clampIn(1.42f * cos(q), -1, 1) * half, s = clampIn(1.42f * sin(q), -1, 1) * half, u = up + lean * i / 5f; X[i] = a[0][0] + a[1][0] * c + a[2][0] * u + a[3][0] * s; Y[i] = a[0][1] + a[1][1] * c + a[2][1] * u + a[3][1] * s; Z[i] = a[0][2] + a[1][2] * c + a[2][2] * u + a[3][2] * s; } fine(m, 6, w, 1, run);
    }
    private static float clampIn(float v, float a, float b) { return Math.max(a, Math.min(b, v)); }
    /** The same round the body or a leg: x, z its middle, hx, hz half its size. */
    private static void belt(MagicMesh m, float x, float y, float z, float hx, float hz, float k, float lean, float run, float w) {
        for (int i = 0; i < 6; i++) { float q = PI / 4 + TAU * k * i / 4f * 1f; q = Math.min(q, PI / 4 + TAU * k); X[i] = x + clampIn(1.42f * cos(q), -1, 1) * hx; Y[i] = y + lean * i / 5f; Z[i] = z + clampIn(1.42f * sin(q), -1, 1) * hz; } fine(m, 6, w, 1, run);
    }

    // ---- Thread Trap Generation
    static final float CAUGHT = 58;
    /** Thread Trap Generation: single threads are nailed into the turf and run up at a slant, each at its own height and angle, each tied to one that was there before it. Then they are gone from sight; only a glint wanders along one of them now and then. When something walks in, all of them snap tight at once: every line whips up and bends in at another place, a wild tangle has arms, legs and body and hauls the foe up off its feet. */
    private static final int LINES = 18; private static final float[] FOOT = new float[LINES * 3], TIE = new float[LINES * 3];
    private static void lines(float len, float up) {
        for (int i = 0; i < LINES; i++) { float ex, ey, ez, s = i % 2 == 0 ? 1 : -1; if (i < 4) { ex = len + (i < 2 ? -0.3f : i == 2 ? 0.8f : -1.0f); ey = i < 2 ? 1.15f : i == 2 ? 0.55f : 0.1f; ez = i < 2 ? -0.9f : i == 2 ? 3.1f : -3.6f; } else { int j = (int) (rnd(i, 365) * Math.min(i, 9)) * 3; float f = 0.30f + 0.62f * rnd(i, 366); ex = mix(FOOT[j], TIE[j], f); ey = mix(FOOT[j + 1], TIE[j + 1], f); ez = mix(FOOT[j + 2], TIE[j + 2], f); }
            FOOT[i * 3] = ex + (rnd(i, 367) < 0.5f ? -1 : 1) * (0.6f + 1.9f * rnd(i, 368)); FOOT[i * 3 + 1] = -1.46f; FOOT[i * 3 + 2] = ez + s * (1.0f + 2.2f * rnd(i, 369)); TIE[i * 3] = ex; TIE[i * 3 + 1] = ey; TIE[i * 3 + 2] = ez; }
        if (up != 0) for (int i = 0; i < LINES; i++) { TIE[i * 3] = mix(TIE[i * 3], len + 1.7f * (rnd(i, 361) - 0.5f), up); TIE[i * 3 + 1] = mix(TIE[i * 3 + 1], 0.2f + 2.9f * rnd(i, 362), up); TIE[i * 3 + 2] = mix(TIE[i * 3 + 2], 2.7f * (rnd(i, 363) - 0.5f) + 0.10f * FOOT[i * 3 + 2], up); }
    }
    private static void trap(MagicMesh m, float t, float dur, float len) {
        float q = t - CAUGHT, let = (q - 33) / 11, up = q <= 0 ? 0 : over(clamp(q / 3)) * (1 - 0.5f * smooth(let)), seen = q > 0 ? 1 : 1 - 0.90f * smooth((t - 21) / 6), run = t * 0.09f; posed("thread_trap", t); if (let >= 1) return; lines(len, up);
        for (int i = 0; i < LINES; i++) { int o = i * 3; float ax = FOOT[o], az = FOOT[o + 2], kx = TIE[o], ky = TIE[o + 1], kz = TIE[o + 2], in = 3 + 0.35f * i, on = ease((t - in) / 4), rise = ease((t - in - 4) / 4);
            if (on <= 0) continue; if (on < 1 || t < in + 7) { tip(i % 2, i / 2 % 5); float off = (t - in - 4) / 3; if (off <= 0) { span(9, gx, gy, gz, mix(gx, ax, on), mix(gy, -1.45f, on), mix(gz, az, on), 0.10f * on, i); silk(m, 9, i % 3 == 0 ? 1.2f : 1, 1.4f, 3 * run + 0.2f * i); } else if (off < 1) cut(m, 10, ax, -1.45f, az, gx, gy, gz, off, i, 1); }
            if (rise <= 0) continue; if (let <= 0 && (q > 0 || t < 24)) stitch(m, ax, az, 0.08f); if (i % 3 == 0) flung(m, ax, -1.47f, az, 0.4f, i % 2 == 0 ? 0.8f : -0.8f, 0.6f, 0.3f, 0.18f, (t - in - 3.5f) / 10, SOIL, DUST);
            pluck = q > 0 ? 0.20f * (float) Math.exp(-0.16f * q) : 0; swing = 2.7f * t; if (let > 0) { cut(m, 9, ax, -1.45f, az, kx, ky, kz, let * 1.2f, i, 1.1f); continue; }
            span(5, ax, -1.46f, az, mix(ax, kx, rise), mix(-1.46f, ky, rise), mix(az, kz, rise), 0, i); if (q > 0 && i % 2 == 0) silk(m, 5, 1.35f, 1.2f, 2 * run + 0.21f * i); else if (seen > 0.99f) silk(m, 5, 1.1f, 1.2f, 2 * run + 0.21f * i); else strand(m, 5, 0.8f, 1, 0.3f * i, 0, alpha(SILK, seen), alpha(PEARL, seen), false);
            if (q > 0) { float pull = ease(q / 1.8f); joint(i % 7); float jx = len + gx, jy = -1.5f + gy - (i % 7 == 0 ? 0.45f : 0), jz = gz; span(6, kx, ky, kz, mix(kx, jx, pull), mix(ky, jy, pull), mix(kz, jz, pull), 0, i + 3); silk(m, 6, i % 3 == 0 ? 1.0f : 1.25f, 1.1f, 2 * run + 0.17f * i); if (i % 3 == 0) { int j = (i + 7) % LINES * 3; span(6, kx, ky, kz, mix(kx, TIE[j], pull), mix(ky, TIE[j + 1], pull), mix(kz, TIE[j + 2], pull), 0, i + 9); silk(m, 6, 1.0f, 1.1f, 2 * run + 0.3f * i); } } }
        pluck = 0; if (q <= 0 && t > 25) { int i = (int) (t / 7) * 5 % LINES * 3; float f = t % 7 / 7; for (int k = 0; k < 3; k++) { float g = clamp(f + 0.07f * (k - 1)); X[k] = mix(FOOT[i], TIE[i], g); Y[k] = mix(-1.46f, TIE[i + 1], g); Z[k] = mix(FOOT[i + 2], TIE[i + 2], g); } strand(m, 3, 1.6f * sin(PI * f), 0, 0.5f, 0, SILK, PEARL, false); glow(m, X[1], Y[1], Z[1], 0.10f, PEARL, sin(PI * f)); }      // the glint that wanders
        float tie = ease((t - 14) / 5); if (tie > 0) { tip(1, 4); float kx = TIE[0], ky = TIE[1], kz = TIE[2]; pluck = q > 0 ? 0.10f * (float) Math.exp(-0.15f * q) : 0; if (let > 0) cut(m, 12, gx, gy, gz, kx, ky, kz, let, 3, 0.9f); else { span(12, gx, gy, gz, mix(gx, kx, tie), mix(gy, ky, tie), mix(gz, kz, tie), q > 0 ? 0 : 0.2f, 3); if (q > 0) silk(m, 12, 1.2f, 1, 2 * run); else strand(m, 12, 0.8f, 1, run, 0, alpha(SILK, 2 * seen > 1 ? 1 : 2 * seen), alpha(PEARL, seen), false); } }      // the one that tells her
        pluck = 0; if (q > 0) { float on = ease(q / 3) * (1 - smooth(let * 2)), y0 = -1.5f + HANG[2]; for (int j = 0; j < 11; j++) { float k = clamp(on * 1.6f - 0.05f * j), a0 = TAU * rnd(j, 381), ta = 1.3f * (rnd(j, 382) - 0.5f), tb = 1.7f * (rnd(j, 383) - 0.5f), y = y0 + 0.25f + 1.35f * rnd(j, 384); if (k <= 0) continue; for (int i = 0; i < 12; i++) { float a = a0 + TAU * 1.1f * k * i / 11, c = cos(a), s = sin(a); X[i] = len + 0.36f * c; Z[i] = 0.44f * s - 1.4f * HANG[3] * (y - y0) / 1.5f; Y[i] = y + 0.36f * ta * c + 0.44f * tb * s; } silk(m, 12, j % 3 == 0 ? 1.2f : 1.0f, 1, run + 0.13f * j); }      // wild round the body, no turn like the next
            for (int j = 0; j < 7; j++) { joint(j); glow(m, len + gx, -1.5f + gy, gz, 0.30f, 0xFFFF7A60, 1 - smooth(q / 5)); } for (int s = -1; s < 2; s += 2) { flung(m, len, -1.47f, 0.2f * s, -0.7f, 0.7f * s, 1.0f, 0.6f, 0.30f, (q - 0.3f) / 13, SOIL, DUST); flung(m, len, -1.47f, 0.2f * s, 0.6f, 0.8f * s, 0.9f, 0.3f, 0.24f, (q - 38) / 11, SOIL, DUST); } }
    }

    // ---- Reinforcement and Mana Skin
    /** A place on an arm: u up from the hand, q round it, half = how far off its middle (the arm is square). */
    private static void onArm(int i, int hand, float u, float q, float half) { float[][] a = ARM[hand]; float c = clampIn(1.42f * cos(q), -1, 1) * half, s = clampIn(1.42f * sin(q), -1, 1) * half; X[i] = a[0][0] + a[1][0] * c + a[2][0] * u + a[3][0] * s; Y[i] = a[0][1] + a[1][1] * c + a[2][1] * u + a[3][1] * s; Z[i] = a[0][2] + a[1][2] * c + a[2][2] * u + a[3][2] * s; }
    /** The same on a leg (side 1 right, -1 left), u up from the sole. */
    private static void onLeg(int i, int side, float u, float q, float half) { float[][] a = LEG[side > 0 ? 0 : 1]; float c = clampIn(1.42f * cos(q), -1, 1) * half, s = -clampIn(1.42f * sin(q), -1, 1) * half; X[i] = a[0][0] + a[3][0] * c + a[2][0] * u + a[1][0] * s; Y[i] = a[0][1] + a[3][1] * c + a[2][1] * u + a[1][1] * s; Z[i] = a[0][2] + a[3][2] * c + a[2][2] * u + a[1][2] * s; }
    /** A bundle that winds aslant along a limb: a lead thread and one fine one on each side of it. limb 0, 1 arms, 2, 3 legs. tight 0 loose .. 1 sunk in. */
    private static void lace(MagicMesh m, int limb, float u0, float u1, float q0, float turns, float k, float tight, float lit, float run) {
        if (k <= 0.02f) return; float half = mix(0.18f, 0.124f, tight) + 0.008f * lit, gap = mix(0.055f, 0.026f, tight); for (int j = -1; j < 2; j++) { int n = 11; for (int i = 0; i < n; i++) { float f = i / (n - 1f) * k, u = mix(u0, u1, f) + gap * j, q = q0 + TAU * turns * f; if (limb < 2) onArm(i, limb, u, q, half); else onLeg(i, limb == 2 ? 1 : -1, u, q, half); } if (j == 0) silk(m, n, 1.2f + 0.6f * lit, 1, run); else fine(m, n, 1.1f + lit, 1, run + 0.2f * j); }
    }
    /** Reinforcement: threads whirl round her in a wide funnel, are drawn in and lie down along the muscles: close bundles crossing on forearms and shins, turn upon turn at fists and feet, laced like armour over breast and back, bare in between. Then she tightens: the bundles draw together and sink in, a light runs along them from the feet up, and they stay as faint cords that shine when they work. */
    private static void skin(MagicMesh m, float t, float dur, float len) {
        float in = smooth((t - 9) / 6), run = t * 0.1f, end = smooth((t - dur + 9) / 7), wave = (t - 17) / 7, tight = over(clamp((t - 16) / 2.5f)) * (1 - 0.25f * sin(PI * clamp((t - 36) / 8))); boolean own = own(m);
        if (in < 1) for (int i = 0, n = m.some(12, 7); i < n; i++) { float on = ease((t - 1.5f - 0.35f * i) / 5), a0 = TAU * i / n + 0.42f * t, r0 = (1.9f + 0.5f * rnd(i, 401)) * (1 - in) + 0.30f; if (on <= 0) continue; for (int q = 0; q < 14; q++) { float f = q / 13f * on, a = a0 + 3.3f * f, r = r0 * (0.75f + 0.5f * f); X[q] = cos(a) * r; Y[q] = -1.42f + (own ? 0.8f : 2.0f) * f + 0.15f * sin(a0 + 3 * f); Z[q] = sin(a) * r; } silk(m, 14, (i % 2 == 0 ? 1.3f : 1.0f) * (1 - smooth((in - 0.7f) / 0.3f)), 2, run * 3 + 0.13f * i); if (i % 3 == 0 && !own) glow(m, X[13], Y[13], Z[13], 0.10f, 0xFFFF7A60, 0.8f * (1 - in)); }
        float k = (t - 9) / 7; if (k <= 0 || end >= 1) return; k = clamp(k) * (1 - end);
        for (int l = own ? 1 : 3; l >= 0; l--) { boolean arm = l < 2; float s = l % 2 == 0 ? 1 : -1, g = lit(wave, arm ? 0.8f : 0.15f) + 0.5f * lit((t - 38) / 6, arm ? 0.2f : 0.8f);
            for (int i = 0; i < 4; i++) { float q0 = 0.6f * i; int n = 9; for (int j = 0; j < n; j++) { float f = j / (n - 1f) * k; if (arm) onArm(j, l, 0.025f + 0.038f * i + 0.02f * f, q0 + TAU * 1.05f * f, 0.127f); else onLeg(j, (int) s, 0.03f + 0.045f * i + 0.02f * f, q0 + TAU * 1.05f * f, 0.127f); } silk(m, n, i % 2 == 0 ? 1.1f + 0.5f * g : 1.0f, 1, run + 0.3f * i); }      // dense at the fist and the foot
            lace(m, l, 0.16f, arm ? 0.45f : 0.50f, PI * 0.25f, 0.85f * s, k, tight, g, run + 0.1f * l); lace(m, l, 0.16f, arm ? 0.45f : 0.50f, PI * 1.25f, -0.85f * s, k, tight, g, run + 0.1f * l + 0.4f);      // and crossing over the muscle
            if (!own) for (int j = 0; j < 3; j++) { for (int i = 0; i < 6; i++) { float f = i / 5f * k, u = mix(arm ? 0.45f : 0.50f, arm ? 0.72f : 0.74f, f), q = (arm ? PI / 2 : 0) + (j - 1) * mix(0.30f, 0.16f, tight) * (1 + 1.2f * sin(PI * f)); if (arm) onArm(i, l, u, q, 0.125f); else onLeg(i, (int) s, u, q, 0.125f); } if (j == 1) silk(m, 6, 1.2f + 0.5f * g, 1, run); else fine(m, 6, 1.1f, 1, run + 0.2f * j); } }      // one long bundle up to the shoulder and the hip
        if (own) return; float g = lit(wave, 0.5f), draw = mix(0.05f, 0.022f, tight);
        for (int b = -1; b < 2; b += 2) { float x = 0.137f * b; for (int s = -1; s < 2; s += 2) for (int j = -1; j < 2; j++) {      // over breast and back, from each shoulder to the other hip
                for (int i = 0; i < 6; i++) { float f = i / 5f * k; X[i] = x * (1 + 0.10f * sin(PI * f)); Y[i] = mix(-0.11f, -0.72f, f) + draw * j * 0.5f; Z[i] = s * mix(0.215f, -0.19f, f) + draw * j * (1 + 0.5f * sin(PI * f)) + s * 0.05f * sin(TAU * f); } if (j == 0) silk(m, 6, 1.35f + 0.6f * g, 1, run + 0.2f * s); else fine(m, 6, 1.1f + g, 1, run + 0.2f * j); }
            float w = mix(0.13f, 0.095f, tight); for (int c = 0; c < 2; c++) { for (int i = 0; i < 6; i++) { float f = i / 5f * k; X[i] = x * 1.06f; Y[i] = -0.20f - 0.42f * f; Z[i] = (i % 2 == c ? w : -w) * (0.6f + 0.8f * Math.abs(f - 0.5f)); } strand(m, 6, 1.3f + g, 1, run + 0.5f * c, PLUM, SILK, PEARL, true); } }      // and the lacing between them
        for (int i = 0; i < 2; i++) if (k > 0.9f) belt(m, 0, -0.76f + 0.035f * i, 0, 0.137f, 0.254f, 1, 0.01f, run + 0.3f * i, 1.3f + 0.5f * g);
        float ring = (t - 17) / 8; if (ring > 0 && ring < 1) for (int i = 0; i < 6; i++) { float a = TAU * (i + rnd(i, 411)) / 6; flung(m, 0.6f * cos(a), -1.47f, 0.6f * sin(a), cos(a), sin(a), 1.1f, 0.3f, 0.22f, ring * 0.95f, SOIL, DUST); }
    }
    private static float lit(float wave, float f) { return Math.max(0, 1 - Math.abs(wave - f) * 4); }

    // ---- Red Thread
    /** Red Thread: one single thread, no more. It leaves one finger, runs in two great loops round the foe, the loops draw tight, a bow ties itself, and there it stands: a hair-thin line from her finger that does not break however the foe strains. A tone redder than her silk, duller than the thread of fate. */
    private static void single(MagicMesh m, float t, float dur, float len) {
        float hit = 14, tight = over(clamp((t - hit) / 3)), let = smooth((t - 74) / 9), run = t * 0.1f; posed("red_thread", t); float sway = -1.0f * HANG[3], strain = t > hit ? (1 - let) * (0.4f + 0.6f * Math.abs(sin(t * 0.8f))) : 0; tip(0, 1); float ax = gx, ay = gy, az = gz;
        // the line
        float on = ease((t - 2) / 4); if (on <= 0) return; float bx = mix(ax, len - 0.40f, on), by = mix(ay, -0.55f, on), bz = mix(az, sway, on); if (let < 1) { pluck = 0.045f * strain * (t > hit ? 1 : 0); swing = 2.8f * t; span(24, mix(ax, ax, let), ay, az, mix(bx, ax, let), mix(by, ay, let), mix(bz, az, let), 0.35f * (1 - smooth((t - hit + 1) / 2)) + 0.5f * let, 2); braid(m, 24, 0.055f, 3.5f + 2 * let, 2.5f * run); } pluck = 0;
        // the great loops, one thread all along: they shrink onto the foe
        float go = clamp((t - 5) / 7), keep = 1 - let; int n = 38, turns = 3; float r0 = mix(2.5f, 0.42f, tight); for (int part = 0; part < 6; part++) { int c = part / 2; float wide = 1 + (1 - tight) * (0.45f * c - 0.25f) + 0.10f * c;
            for (int i = 0; i < n; i++) { float f = (part % 2 + i / (n - 1f)) / 2 * go * keep, a = PI + TAU * (turns * f + c * 0.333f * f) + 0.4f * c * f, r = r0 * wide * (1 - 0.18f * f * (1 - tight)), y = mix(-1.0f + (1.9f + 0.9f * c) * f, -1.05f + 0.13f * c + 0.85f * f, tight) + (1 - tight) * (0.55f + 0.35f * c) * sin(a * (0.5f + 0.25f * c) + 0.6f + 2.1f * c) * Math.min(1, 4 * f); y = Math.max(-1.45f, y); X[i] = len + cos(a) * r; Y[i] = y; Z[i] = sin(a) * r + sway * 0.7f; } cord(m, n, 2.9f, 5, 2 * run + 0.5f * part + 0.2f * c, ROSEDARK, ROSE, ROSELIT); }
        float bow = ease((t - hit - 1) / 4) * (1 - smooth((t - 70) / 5)); if (bow > 0.02f) for (int s = -1; s < 2; s += 2) {      // the bow in front
            for (int i = 0; i < 13; i++) { float f = i / 12f, a = TAU * f; X[i] = len - 0.46f - 0.06f * sin(PI * f); Y[i] = -0.55f + bow * (0.27f * sin(a) * (0.4f + 0.6f * f) + 0.20f * sin(PI * f)); Z[i] = sway + s * bow * 0.66f * sin(PI * f); } cord(m, 13, 2.9f, 2, run + 0.2f * s, ROSEDARK, ROSE, ROSELIT);
            span(6, len - 0.46f, -0.55f, sway, len - 0.55f, -0.55f - 0.75f * bow, sway + s * 0.24f * bow + 0.03f * sin(t * 0.7f + s), 0, 3); cord(m, 6, 2.9f, 1, run, ROSEDARK, ROSE, ROSELIT); }
        if (t > hit) { wound(m, len - 0.46f, -0.59f, sway, 0.05f, 0.06f, 0.06f, bow, 3, 7, 431, run, true); glow(m, len - 0.5f, -0.55f, sway, 0.45f, 0xFFFF9A88, 1 - smooth((t - hit - 2) / 6)); }
        for (int s = -1; s < 2; s += 2) for (int i = 0; i < 3; i++) flung(m, len, -1.47f, 0.13f * s, s * 0.6f, 0.8f * s, 0.5f, 0.2f, 0.15f, (t - hit - 1 - 17 * i) / 9, SOIL, DUST);      // it strains
    }

    // ---- Thread Magic: Mending
    /** Mending: five needles of light, each with its thread, sew through the air round the friend in wide stitches and draw close; the wound on its breast is laced up stitch by stitch and pulled shut, and a dark strand, the poison, is drawn out of it, wound up and flung away. She sews one seam on her own arm too. */
    private static void mending(MagicMesh m, float t, float dur, float len) {
        posed("thread_mending", t); float close = smooth((t - 22) / 8), end = smooth((t - dur + 14) / 11), run = t * 0.09f, face = len - 0.16f, wy = -0.42f;
        for (int j = 0; j < 5; j++) {                                                // needle and thread, in and out round the friend
            float on = ease((t - 2 - 0.7f * j) / 5), sew = clamp((t - 6 - 0.7f * j) / 18); if (on <= 0 || end >= 1) continue; tip(j % 2, j); float a0 = PI + 1.1f * (j - 2) * 0.35f, r = mix(1.35f, 0.56f, close), y0 = -1.25f + 0.40f * j; int n = 34; float sx = len + cos(a0) * r, sz = sin(a0) * r;
            if (end > 0) cut(m, 10, gx, gy, gz, sx, y0, sz, end, j, 1.1f); else { span(9, gx, gy, gz, mix(gx, sx, on), mix(gy, y0, on), mix(gz, sz, on), 0.25f * (1 - close), j); silk(m, 9, 1.25f, 1.4f, 3 * run + 0.2f * j); }
            float left = sew * (1 - smooth((t - 44) / 9)); if (left > 0.02f) { float way = j % 2 == 0 ? 1 : -1; for (int i = 0; i < n; i++) { float f = i / (n - 1f) * left, a = a0 + way * TAU * 1.5f * f; float rr = r * (1 + 0.20f * (1 - close) * sin(3 * TAU * f)); X[i] = len + cos(a) * rr; Y[i] = y0 + 0.17f * sin(3 * TAU * f + 1.6f) * (1 - 0.5f * close) + 0.05f * f; Z[i] = sin(a) * rr; } silk(m, n, 1.2f, 4, 2 * run + 0.2f * j); if (sew < 1) needle(m, X[n - 1], Y[n - 1], Z[n - 1], X[n - 1] - X[n - 2], Y[n - 1] - Y[n - 2], Z[n - 1] - Z[n - 2], 0.34f); } }
        float open = 1 - smooth((t - 26) / 9); if (open > 0.02f) { for (int i = 0; i <= 8; i++) { float f = i / 8f, h = 0.055f * open * (float) Math.sqrt(Math.max(0, sin(PI * f))) * (0.8f + 0.5f * rnd(i, 441)), y = wy + 0.27f * (f - 0.5f), z = 0.29f * (f - 0.5f); for (int c = 0; c < 4; c++) { float o = c == 0 ? -1 : c == 1 ? -0.55f : c == 2 ? 0.55f : 1; m.node(face, y - o * h * 0.7f, z + o * h, .5f, .5f, c == 0 || c == 3 ? 0xFF2B1A14 : 0xFF0D0809); } } m.net(SOFT, false, 4); }      // the wound
        for (int i = 0; i < 6; i++) { float k = clamp((t - 14 - 2.2f * i) / 2.2f) * (1 - end), f = (i + 0.5f) / 6, y = wy + 0.27f * (f - 0.5f), z = 0.29f * (f - 0.5f), w = 0.05f + 0.10f * Math.max(open, 0.2f); if (k <= 0) continue; for (int c = 0; c < 2; c++) { float d = c == 0 ? 1 : -1, e = clamp(k * 2 - c); if (e <= 0) continue; X[0] = X[1] = face - 0.02f; Y[0] = y + 0.6f * w * d + 0.03f; Z[0] = z - w; X[1] = face - 0.02f; Y[1] = mix(Y[0], y - 0.6f * w * d, e); Z[1] = mix(Z[0], z + w, e); strand(m, 2, 1.9f, 1, 0, PLUM, SILK, PEARL, true); } if (k < 1 && t < 32) glow(m, face - 0.05f, y, z, 0.10f, 0xFFFF7A60, 1 - k); }       // laced up
        float bad = smooth((t - 18) / 12), fling = clamp((t - 34) / 10); if (bad > 0 && fling < 1) { float ex = mix(face, face - 0.9f, bad) - 0.6f * fling, ey = wy + 0.75f * bad + 1.2f * fling * (1 - 1.9f * fling), ez = 0.7f * bad + 2.6f * fling; if (fling <= 0) { for (int i = 0; i < 12; i++) { float f = i / 11f; X[i] = mix(face, ex, f); Y[i] = mix(wy, ey, f) + 0.10f * sin(9 * f - 0.6f * t) * sin(PI * f); Z[i] = mix(0, ez, f) + 0.10f * cos(7 * f - 0.5f * t) * sin(PI * f); } strand(m, 12, 2.0f, 2, -run, 0xFF0C120A, 0xFF2D3A20, 0xFF8AA05A, true); } for (int j = 0; j < 9; j++) { float r = (0.09f + 0.045f * rnd(j, 445)) * bad * (1 - fling * fling); for (int i = 0; i < 9; i++) { float q = TAU * i / 8, a = 1.3f * j + 0.5f * t, b = 0.9f * j; X[i] = ex + r * (cos(q) * cos(a) - sin(q) * sin(a) * cos(b)); Y[i] = ey + r * sin(q) * sin(b); Z[i] = ez + r * (cos(q) * sin(a) + sin(q) * cos(a) * cos(b)); } strand(m, 9, 3.0f, 1, 0.2f * j, 0xFF0C120A, 0xFF2D3A20, 0xFF8AA05A, true); } }      // the poison, wound up and thrown away
        for (int i = 0; i < 7; i++) { float k = clamp((t - 24 - 1.3f * i) / 1.3f) * (1 - end); if (k > 0) seam(m, 1, 0.12f + 0.075f * i, 0.128f, k); }      // the seam on her own arm
        float well = (t - 38) / 9; if (well > 0 && well < 1) for (int j = 0; j < 2; j++) { for (int i = 0; i < 21; i++) { float a = TAU * i / 20; X[i] = len + 0.62f * cos(a); Y[i] = -1.4f + 2.0f * ease(well) - 0.18f * j; Z[i] = 0.62f * sin(a); } silk(m, 21, 1.6f * (1 - well), 3, 0.2f * t); }      // whole again
    }
    /** Mending on oneself: four threads wind up round the body behind their needles, and in front of the caster's own eyes, low in the view, a seam closes stitch by stitch. */
    private static void patched(MagicMesh m, float t, float dur) {
        boolean own = own(m); float end = smooth((t - dur + 12) / 11), run = t * 0.08f; if (end >= 1) return;
        for (int j = 0; j < 4; j++) { float on = ease((t - 0.5f - 1.2f * j) / 8), way = j % 2 == 0 ? 1 : -1; if (on <= 0) continue; int n = 28; for (int i = 0; i < n; i++) { float f = i / (n - 1f) * on, a = TAU * j / 4 + way * TAU * 1.2f * f, r = 1.15f - 0.35f * f; X[i] = cos(a) * r; Z[i] = sin(a) * r; Y[i] = -1.40f + (own ? 0.85f : 2.1f) * f + 0.10f * sin(3 * TAU * f + j); } silk(m, n, 1.5f * (1 - end), 3, run + 0.2f * j); if (on < 1) needle(m, X[n - 1], Y[n - 1], Z[n - 1], X[n - 1] - X[n - 2], Y[n - 1] - Y[n - 2], Z[n - 1] - Z[n - 2], 0.34f); }
        if (own) { float shut = smooth((t - 6) / 10); for (int i = 0; i < 9; i++) { float k = clamp((t - 1.5f - 1.1f * i) / 1.6f) * (1 - end), z = 0.20f * (i - 4), h = mix(0.15f, 0.085f, shut); if (k <= 0) continue; for (int c = 0; c < 2; c++) { float d = c == 0 ? 1 : -1, e = clamp(k * 2 - c); if (e <= 0) continue; X[0] = X[1] = 1.25f; Y[0] = -0.50f + h * d; Z[0] = z - 0.09f; Y[1] = mix(Y[0], -0.50f - h * d, e); Z[1] = mix(Z[0], z + 0.09f, e); strand(m, 2, 2.2f, 1, 0, DARKRED, RED, HOT, true); } } }
    }
    private static void needle(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l) { float d = l / Math.max(1e-3f, len(dx, dy, dz)); m.streak(SOFT, false, x, y, z, dx * d * 0.5f, dy * d * 0.5f, dz * d * 0.5f, 0.016f, 0xFFB9A7B4, PEARL); m.streak(SOFT, false, x + dx * d * 0.5f, y + dy * d * 0.5f, z + dz * d * 0.5f, dx * d * 0.5f, dy * d * 0.5f, dz * d * 0.5f, 0.012f, PEARL, 0x40FFFFFF); glow(m, x + dx * d, y + dy * d, z + dz * d, 0.045f, PEARL, 0.9f); }
    /** One cross stitch on the front of an arm. */
    private static void seam(MagicMesh m, int hand, float up, float out, float k) { float[][] a = ARM[hand]; for (int c = 0; c < 2; c++) { float d = c == 0 ? 0.035f : -0.035f; for (int i = 0; i < 2; i++) { float s = (i == 0 ? -0.06f : -0.06f + 0.12f * k), u = up + (i == 0 ? -d : -d + 2 * d * k); X[i] = a[0][0] + a[1][0] * s + a[2][0] * u + a[3][0] * out; Y[i] = a[0][1] + a[1][1] * s + a[2][1] * u + a[3][1] * out; Z[i] = a[0][2] + a[1][2] * s + a[2][2] * u + a[3][2] * out; } strand(m, 2, 2.2f, 1, 0, PLUM, SILK, PEARL, true); } }

    // ---- Thread Whip
    /** Thread Whip: a hank of fourteen threads, twisted together at her hand and loose at the end, is thrown overhand: the bend runs out along it, the loose ends crack apart in a fan, whip round the foe, and she hauls it in. */
    private static void whip(MagicMesh m, float t, float dur, float len) {
        posed("thread_whip", t); float hit = 8, at = len + moved("thread_whip", t, len), out = ease((t - 3.2f) / 5), grip = smooth((t - hit + 0.5f) / 1.5f), let = (t - 18) / 12, run = t * 0.12f; tip(0, 2); float ax = gx, ay = gy, az = gz; if (out <= 0 || let >= 1) return;
        float l = mix(1.0f, at - 0.35f - ax, out), curl = (1 - out) * 1.0f; for (int j = 0, k = m.some(14, 8); j < k; j++) {
            float s = j - (k - 1) / 2f, fan = 0.055f * s * (1 - 0.35f * grip); int n = 15; if (let > 0) { joint(5 + j % 2); cut(m, 14, ax, ay, az, at - 0.3f, -1.0f + 0.75f * rnd(j, 471), 0.8f * (rnd(j, 472) - 0.5f), let - 0.02f * j, j, 1.1f); continue; }
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), w = f * f, bend = sin(PI * f) * (0.6f + 0.8f * f) * curl, tw = 7 * f + TAU * j / k, ra = 0.045f * (1 - w) * smooth(6 * f); X[i] = ax + l * f; Y[i] = mix(ay, -0.55f, f) + 1.25f * bend + ra * cos(tw) + (0.10f * s * w * (0.35f + 0.65f * (1 - grip))) + 0.10f * (1 - smooth((t - hit) / 7)) * grip * sin(2.5f * t + 9 * f); Z[i] = mix(az, 0, f) + ra * sin(tw) + fan * w * (j % 2 == 0 ? 1.6f : -1.2f) + 0.35f * bend; } silk(m, n, 1.7f / 1.2f * 1.17f, 1.5f, 2.5f * run + 0.11f * j); }
        float on = ease((t - hit) / 2.5f) * (1 - smooth(let * 2)); wound(m, at, -1.0f, 0, 0.42f, 0.44f, 0.75f, on, 9, 11, 451, run, false);      // the ends have it
        for (int i = 0; i < 4; i++) if (let <= 0) { float k = clamp((t - 2 - 0.5f * i) / 2); sleeve(m, 0, 0.05f + 0.05f * i, 0.133f, k, 0.03f, run + 0.2f * i, 1.2f); }      // wound once round her hand
        float crack = (t - hit) / 5; if (crack > 0 && crack < 1) for (int i = 0; i < 12; i++) { float a = TAU * (i + rnd(i, 461)) / 12, d = 0.5f + 1.3f * ease(crack), g = 0.55f * (1 - crack); X[0] = at - 0.4f; Y[0] = -0.55f + sin(a) * d; Z[0] = cos(a) * d; X[1] = X[0]; Y[1] = -0.55f + sin(a) * (d + g); Z[1] = cos(a) * (d + g); strand(m, 2, 1.5f * (1 - crack), 1, 0, PLUM, SILK, PEARL, false); }
        for (int i = 0; i < 4; i++) flung(m, len - 0.6f * i, -1.47f, i % 2 == 0 ? 0.15f : -0.15f, 0.4f, i % 2 == 0 ? 0.9f : -0.9f, 0.8f, 0.28f, 0.2f, (t - hit - 0.5f - 1.4f * i) / 11, SOIL, DUST);
    }

    // ---- Tripwire Snare
    static final float TRIP = 5;
    /** Tripwire Snare: from a low sweep of both hands seven threads shoot out over the grass like the ribs of a fan and are nailed down five blocks away; cross wires jump between them at the height of the ankles. What stands in it is tripped: the wires leap up, noose the shins and pull them out from under it. */
    private static void tripwire(MagicMesh m, float t, float dur, float len) {
        float q = t - TRIP, let = (t - dur + 13) / 11, run = t * 0.1f, wave = q > 0 ? (float) Math.exp(-0.22f * q) : 0; posed("tripwire_snare", t); if (let >= 1) return;
        for (int i = 0; i < 9; i++) { float a = (i - 4) * 0.21f, on = ease((t - 1.6f - 0.12f * Math.abs(i - 4)) / 2.6f), far = 5.2f + 0.5f * rnd(i, 501), bx = cos(a) * far, bz = sin(a) * far, gone = ease((t - 9 - 0.3f * i) / 4); if (on <= 0) continue; tip(i < 5 ? 1 : 0, i < 5 ? 4 - i : i - 4); float sx = mix(gx, 1.3f * cos(a), gone), sy = mix(gy, -1.42f, gone), sz = mix(gz, 1.3f * sin(a), gone);
            pluck = 0.10f * wave; swing = 2.8f * t; if (let > 0) { cut(m, 10, bx, -1.44f, bz, sx, sy, sz, let, i, 1.2f); continue; } span(11, sx, sy, sz, mix(sx, bx, on), mix(sy, -1.40f, on), mix(sz, bz, on), 0.05f, i); silk(m, 11, 1.3f, 1.4f, 2.5f * run + 0.17f * i); if (on >= 1) stitch(m, bx, bz, 0.13f); if (i % 2 == 0) flung(m, bx, -1.47f, bz, cos(a), sin(a), 0.7f, 0.3f, 0.2f, (t - 4.2f) / 10, SOIL, DUST); }
        for (int r = 0; r < 4; r++) { float d = 2.0f + 0.95f * r + 0.2f * rnd(r, 511), on = ease((t - 3.0f - 0.3f * r) / 1.6f), hit = Math.abs(d - len) < 0.6f ? 1 : 0.25f; if (on <= 0 || let > 0.35f) continue; for (int i = 0; i < 17; i++) { float f = i / 16f, a = mix(-0.86f, 0.86f, f * on), zig = i % 2 == 0 ? 0 : 0.10f; X[i] = cos(a) * (d - zig); Z[i] = sin(a) * (d - zig); Y[i] = -1.36f + 0.12f * (r % 2) + (i % 2 == 0 ? 0 : 0.16f) + hit * 0.75f * wave * Math.max(0, 1 - 1.6f * Math.abs(a)) + 0.05f * wave * sin(5 * f + 2.5f * t); } silk(m, 17, r % 2 == 0 ? 1.25f : 1.1f, 3, run * 2 + 0.3f * r); }
        pluck = 0; if (q > 0) { float on = ease(q / 2.2f) * (1 - smooth(let * 2)); for (int s = 0; s < 2; s++) { joint(3 + s); wound(m, len + gx, -1.5f + gy - 0.36f, gz, 0.17f, 0.17f, 0.45f, on, 4, 9, 521 + 9 * s, run, false); for (int i = 0; i < 3; i++) { float a = (s == 0 ? 0.5f : -0.5f) + 1.2f * (i - 1); joint(3 + s); pluck = 0.08f * wave; if (let <= 0) { span(5, len + gx, -1.5f + gy - 0.2f, gz, len + 1.5f * cos(a), -1.44f, gz + 1.5f * sin(a) + (s == 0 ? 0.7f : -0.7f), 0, i); silk(m, 5, 1.2f, 1, run + 0.2f * i); } } } pluck = 0;
            for (int s = -1; s < 2; s += 2) { flung(m, len, -1.47f, 0.2f * s, -0.5f, 0.8f * s, 1.1f, 0.35f, 0.28f, (q - 0.4f) / 12, SOIL, DUST); flung(m, len - 1, -1.47f, 0.8f * s, 0.6f, 0.3f * s, 0.8f, 0.3f, 0.2f, (q - 1.4f) / 11, SOIL, DUST); } glow(m, len, -1.2f, 0, 0.5f, 0xFFFF7A60, 1 - smooth(q / 5)); }
    }

    // ---- Thread Needle
    static final float NEEDLE = 7.6f;
    /** The way of the needle: s below 0 from the hand to the foe, above it in loops round and through the foe. */
    private static void way(float s, float len, float tight) { if (s <= 0) { tip(0, 1); float f = clamp(1 + s); gx = mix(gx, len, f); gy = mix(gy, -0.45f, f); gz = mix(gz, 0, f); return; } float a = s * 0.62f, r = mix(2.3f, 0.42f, tight) * sin(s); gx = len + r * cos(a); gy = -0.45f + mix(0.9f, 0.45f, tight) * sin(s) * sin(1.7f * a + 0.4f); gz = r * sin(a); }
    /** Thread Needle: a needle as long as an arm, wound out of the air between two fingers, flies off with its thread behind it, goes through the foe, comes round and goes through it twice more; then the thread is drawn tight and holds the arms to the body like a seam. */
    private static void stitcher(MagicMesh m, float t, float dur, float len) {
        posed("thread_needle", t); float s = t < NEEDLE ? -1 + (t - 2) / (NEEDLE - 2) : (t - NEEDLE) * PI / 7.2f, last = 3 * PI, tight = over(clamp((t - NEEDLE - 21.6f) / 3)), let = (t - 47) / 9, run = t * 0.1f; if (let >= 1 || t < 0.4f) return; float at = Math.min(s, last);
        if (t < 2) at = -1; float k = clamp((t - 2) / 3);
        for (int part = 0; part < 3; part++) {                                       // the thread along the way the needle took
            float a = -1 + part * (last + 1) / 3, b = Math.min(at, a + (last + 1) / 3); if (b <= a) break; int n = 24; if (let > 0) { joint(5 + part % 2); cut(m, 14, len + gx, -0.6f + 0.2f * part, gz, len - 1.5f, -1.3f, 0.8f * (part - 1), let, part, 1.3f); continue; }
            for (int i = 0; i < n; i++) { float u = mix(a, b, i / (n - 1f)); way(u, len, tight); X[i] = gx; Y[i] = gy + (u < 0 ? -0.25f * sin(PI * (u + 1) / Math.max(0.05f, Math.min(at, 0) + 1)) * (1 - smooth((t - NEEDLE) / 4)) : 0); Z[i] = gz; } pluck = 0; silk(m, n, 1.6f, 3, 2.5f * run + 0.3f * part); }
        if (t < NEEDLE + 22.5f) { way(at, len, 0); float x = gx, y = gy, z = gz; way(at + 0.06f, len, 0); float dx = gx - x, dy = gy - y, dz = gz - z; if (at >= last) { dx = 1; dy = 0.3f; dz = 0; } pin(m, x, y, z, dx, dy, dz, 1.8f * ease((t - 0.4f) / 1.8f), 0.055f, clamp((t - 0.4f) / 1.8f), 1 - smooth((t - NEEDLE - 20) / 2)); }
        for (int i = 0; i < 3; i++) { float q = t - NEEDLE - 7.2f * i; if (q > 0 && q < 6) { glow(m, len, -0.45f, 0, 0.55f, 0xFFFFA898, 1 - smooth(q / 4)); float a0 = PI * i * 0.62f; for (int j = 0; j < 7; j++) { float a = TAU * (j + rnd(j, 541 + i)) / 7, d = 0.35f + 1.0f * ease(q / 5), g = 0.4f * (1 - q / 6); X[0] = len - sin(a0) * cos(a) * d; Y[0] = -0.45f + sin(a) * d; Z[0] = cos(a0) * cos(a) * d; X[1] = len - sin(a0) * cos(a) * (d + g); Y[1] = -0.45f + sin(a) * (d + g); Z[1] = cos(a0) * cos(a) * (d + g); strand(m, 2, 2.2f * (1 - q / 6), 1, 0, PLUM, SILK, PEARL, false); } } }
        if (tight > 0 && let < 0.4f) for (int i = 0; i < 4; i++) for (int c = 0; c < 2; c++) { float y = -0.85f + 0.22f * i, d = c == 0 ? 0.08f : -0.08f, z = 0.13f; X[0] = X[1] = len - 0.17f; Y[0] = y - d; Y[1] = y + d; Z[0] = -z * tight; Z[1] = z * tight; cord(m, 2, 2.8f, 1, 0, PLUM, SILK, PEARL); }
        flung(m, len, -1.47f, 0.15f, 0.5f, 0.8f, 0.9f, 0.3f, 0.22f, (t - NEEDLE) / 11, SOIL, DUST); flung(m, len, -1.47f, -0.15f, 0.2f, -0.9f, 0.9f, 0.3f, 0.22f, (t - NEEDLE - 21) / 11, SOIL, DUST);
    }
    /** A big plain needle: a square shaft that runs to a point, a flat head with an eye. x, y, z = its eye, k = how much of it is there. */
    private static void pin(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float w, float k, float a) {
        float d = Math.max(1e-4f, len(dx, dy, dz)); dx /= d; dy /= d; dz /= d; float h = Math.max(1e-3f, (float) Math.sqrt(dx * dx + dz * dz)), sx = -dz / h, sz = dx / h, ux = -dy * dx / h, uy = h, uz = -dy * dz / h; l *= a; w *= a; if (l < 0.05f) return;
        for (int i = 0; i < 6; i++) { float f = i == 0 ? -0.02f : i == 1 ? 0.03f : i == 2 ? 0.20f : i == 3 ? 0.26f : i == 4 ? 0.72f : 1, r = w * (i == 0 ? 0.8f : i < 3 ? 1.7f : i < 5 ? 1 : 0.05f), g = w * (i < 3 ? 0.7f : i < 5 ? 1 : 0.05f); f *= k; for (int c = 0; c < 5; c++) { float p = c == 0 || c == 3 || c == 4 ? 1 : -1, q = c < 2 || c == 4 ? 1 : -1; m.node(x + dx * l * f + sx * r * p + ux * g * q, y + dy * l * f + uy * g * q, z + dz * l * f + sz * r * p + uz * g * q, .5f, .5f, c == 0 || c == 4 ? 0xFFF4F0F4 : c == 1 ? 0xFFD9CFD9 : c == 2 ? 0xFF6E6076 : 0xFFA497AA); } } m.net(SOFT, false, 5);
        for (int i = 0; i < 2; i++) { float f = i == 0 ? 0.06f : 0.17f; for (int c = 0; c < 2; c++) { float p = c == 0 ? 0.6f : -0.6f; m.node(x + dx * l * f + sx * w * p + ux * w * 0.75f, y + dy * l * f + uy * w * 0.75f, z + dz * l * f + sz * w * p + uz * w * 0.75f, .5f, .5f, 0xFF241626); } } m.net(SOFT, false, 2); glow(m, x + dx * l * k, y + dy * l * k, z + dz * l * k, 0.16f, PEARL, 0.9f);
    }

    // ---- Thread Cocoon
    private static final int MATT = 0xFF960C14, SHADOW = 0xFF36040A, PALE = 0xFFD21A22;
    /** Thread Cocoon: she draws both arms in, and threads from her fingers run round her. Layer on layer of hair-thin silk is wound at changing angles, from the ground up and thickest there, drawn tight at the foot and over the head; she is only a shadow in it. Loose ends hang out of it and prick whoever strikes her. From her own eyes a ragged window stays open. */
    private static void cocoon(MagicMesh m, float t, float dur, float len) {
        boolean own = own(m); float open = own ? 1 : 0, tight = over(clamp((t - 14) / 3)), let = clamp((t - dur + 14) / 13), run = t * 0.07f;
        for (int l = 0; l < 2; l++) veil(m, l, clamp((t - 2 - 3 * l) / 9), tight, open, let, own); for (int l = 0, k = own ? 3 : 4; l < k; l++) film(m, l, clamp((t - 2 - 2.6f * l) / 6.5f), tight, open, let, own, t);
        for (int j = 0, k = own ? 12 : 26; j < k; j++) {                                    // single threads on top, each at its own angle
            boolean up = j % 2 == 0; float on = ease((t - 2 - 0.45f * j) / 5), off = clamp(let * 1.9f - 0.9f * rnd(j, 581)); if (on <= 0 || off >= 1) continue; float h0 = 0.04f + 0.70f * rnd(j, 583) * rnd(j, 584), dh = 0.10f + 0.34f * rnd(j, 585), a0 = TAU * rnd(j, 586), n = 19; int c = 0; float was = 0;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * on * (1 - off), h = clamp(up ? h0 + dh * f : h0 + dh * (1 - f)), w = open * window(h), a = part(a0 + (j % 3 == 0 ? -1 : 1) * TAU * 0.95f * f, w), r = egg(h) * mix(1.35f, 1.015f, tight) * (1 + 0.8f * off * f); if (i > 0 && w > 0.05f && a * was < 0 && Math.abs(a) < 1.6f) { if (c > 1) hair(m, c, 1); c = 0; } was = a; X[c] = cos(a) * r; Z[c] = sin(a) * r; Y[c++] = tall(h) - 0.9f * off * f; }
            if (c > 1) hair(m, c, (0.8f + 0.5f * rnd(j, 588)) * (own ? 2.6f : 1)); }
        for (int s = 0; s < 2; s++) { float h = s == 0 ? 0.045f : 0.945f; float on = clamp((t - 14) / 3) * (1 - smooth(let * 2)); for (int j = 0; j < 5; j++) { float k = clamp(5 * on - j); if (k <= 0) break; for (int i = 0; i < 11; i++) { float a = TAU * 1.02f * k * i / 10 + j; X[i] = cos(a) * egg(h) * 1.10f; Z[i] = sin(a) * egg(h) * 1.10f; Y[i] = tall(h) + 0.022f * (j - 2) + 0.012f * sin(a + j); } hair(m, 11, 1.3f); } }      // drawn tight at the foot and over the head
        float hang = clamp((t - 15) / 5) * (1 - smooth(let * 1.6f)); if (hang > 0) for (int i = 0, k = m.some(30, 14); i < k; i++) {                // loose ends: a tuft at the top, the others out of the wall
            boolean top = i < 9; if (top && own) continue; float h = top ? 0.965f : 0.16f + 0.72f * rnd(i, 593), a = part(TAU * ((i * 0.381966f) % 1), open * (window(h) + 0.1f)), l = (top ? 0.42f : 0.26f + 0.42f * rnd(i, 594)) * hang, r = egg(h), sway = 0.10f * sin(0.13f * t + 2 * i); if (own && cos(a) > 0.4f && h > 0.5f) continue;
            for (int j = 0; j < 6; j++) { float f = j / 5f, o = r + l * (top ? 0.75f * f : 0.42f * f * (1.6f - f)), b = a + (0.5f * rnd(i, 595) + sway) * f; X[j] = cos(b) * o; Z[j] = sin(b) * o; Y[j] = tall(h) + l * (top ? 0.75f * f - 1.15f * f * f : 0.18f * f - 1.05f * f * f); } hair(m, 6, 1); }
        for (int h = 0; h < 2; h++) for (int j = 0; j < 4; j++) { float on = ease((t - 1 - 0.4f * j) / 3), off = (t - 13 - 0.6f * j) / 6; if (on <= 0 || off >= 1) continue; tip(h, j); float a = (h == 0 ? 1 : -1) * (0.7f + 0.5f * j) + 0.1f * t, bx = mix(gx, cos(a) * 1.1f, on), by = mix(gy, -1.2f + 0.6f * j, on), bz = mix(gz, sin(a) * 1.1f, on); if (off > 0) cut(m, 8, bx, by, bz, gx, gy, gz, off, j, 1); else { span(7, gx, gy, gz, bx, by, bz, 0.1f, j); silk(m, 7, 1, 1, 3 * run); } }
        for (int i = 0; i < 6; i++) { float a = TAU * (i + rnd(i, 571)) / 6; flung(m, 0.8f * cos(a), -1.47f, 0.8f * sin(a), cos(a), sin(a), 1.0f, 0.3f, 0.22f, (t - 14.5f) / 12, SOIL, DUST); }
    }
    /** Half the width of the cocoon at height h (0 foot, 1 top): a spindle, fullest a little below the middle, narrow necks. */
    private static float egg(float h) { return 0.07f + 0.80f * (float) Math.pow(Math.max(0, sin(PI * (float) Math.pow(clamp(0.02f + 0.96f * h), 0.90f))), 0.70f) * smooth(h * 8 + 0.42f) * smooth((1 - h) * 6 + 0.02f); }
    private static float tall(float h) { return -1.46f + 2.95f * h; }
    /** Half the angle that stays free in front of her eyes at this height, with a torn edge. */
    private static float window(float h) { float e = (h - 0.535f) / 0.083f; return e * e >= 1 ? 0 : (0.50f + 0.04f * sin(60 * h)) * (float) Math.sqrt(1 - e * e); }
    /** One layer of the silk: hair-thin fibres, wound at the angle of this layer, thin above and thick at the foot. */
    private static void film(MagicMesh m, int l, float on, float tight, float open, float let, boolean own, float t) {
        if (on <= 0 || let >= 1) return; int cols = own ? 18 : 16, rows = own ? 12 : 10; float lean = l == 0 ? 0.16f : l == 1 ? -0.22f : l == 2 ? 0.42f : -0.08f, puff = mix(1.30f, 1, tight) * (0.95f + 0.018f * l), slip = smooth(let * 1.5f - 0.12f * l);
        for (int i = 0; i < rows; i++) { for (int c = 0; c <= cols; c++) for (int v = 0; v < 2; v++) {
                float h = own ? near((i + v) / (float) rows) : (i + v) / (float) rows, w = c / (float) cols, a = part(0.00001f + TAU * w * 0.99998f, open * window(h)), r = egg(h) * puff * (1 + 0.035f * sin(3 * a + 5 * h + 2 * l)) * (1 + 0.25f * slip * h), y = tall(h * (1 - 0.80f * slip));
                float have = clamp((on * 1.35f - h - 0.20f * Math.abs(w - 0.5f) * (l % 2 == 0 ? 1 : -1)) * 6), light = clamp(0.52f + 0.42f * cos(a - 2.4f) * smooth(r * 2) + 0.35f * (h - 0.45f)), thick = (own ? 0.84f + 0.07f * smooth((Math.abs(a) - window(h)) * 2.5f + (window(h) > 0 ? 0 : 0.6f)) : 1 - 0.10f * h) * (own ? Math.min(1, have * 1.2f) : have) * (1 - smooth(let * 1.25f - 0.10f * l + 0.25f * (h - 0.5f)));
                m.node(cos(a) * r, y, sin(a) * r, (own ? 3 : 2) * w + 0.31f * l, h * (own ? 3 : 1.4f) + lean * (own ? 3 : 2) * w * 3 + 0.17f * l, alpha(own ? blend(0xFF5A0810, 0xFFE02028, 0.5f + 0.5f * sin(2.1f * l + 3 * a)) : inner(m, a, r) ? 0xFFD0161E : blend(SHADOW, l == 3 ? PALE : MATT, light), thick)); }
            m.net(OWN, false, 2); }
    }
    /** The body of the silk under the fibres: a dusky layer inside and a pale matt one outside, thin above, thick at the foot. */
    private static void veil(MagicMesh m, int l, float on, float tight, float open, float let, boolean own) {
        if (on <= 0 || let >= 1) return; int cols = 20, rows = own ? 14 : 12; float puff = mix(1.30f, 1, tight) * (0.91f + 0.02f * l), slip = smooth(let * 1.5f);
        for (int i = 0; i < rows; i++) { for (int c = 0; c <= cols; c++) for (int v = 0; v < 2; v++) { float h = own ? near((i + v) / (float) rows) : (i + v) / (float) rows, w = c / (float) cols, a = part(0.00001f + TAU * w * 0.99998f, open * window(h)), r = egg(h) * puff * (1 + 0.03f * sin(3 * a + 5 * h)), have = clamp((on * 1.35f - h - 0.2f * Math.abs(w - 0.5f)) * 5) * (1 - smooth(let * 1.4f + 0.3f * (h - 0.5f))), light = clamp(0.56f + 0.40f * cos(a - 2.4f) * smooth(r * 2) + 0.35f * (h - 0.45f) + 0.10f * sin(37 * h + 2 * a)), edge = open <= 0 ? 1 : smooth((Math.abs(a) - open * window(h)) * 4 + (window(h) > 0 ? 0 : 1) * 1.0f);
                m.node(cos(a) * r, tall(h * (1 - 0.80f * slip)), sin(a) * r, .5f, .5f, alpha(inner(m, a, r) ? 0xFFC8141C : l == 0 ? blend(0xFF4A060C, 0xFFB01018, light) : blend(0xFF4E070D, 0xFFD41820, light), have * (own ? 0.15f * edge : l == 0 ? 0.30f : mix(0.66f, 0.36f, smooth(h * 1.5f))))); }
            m.net(SOFT, false, 2); }
    }
    /** The far wall, seen from inside: daylight comes through it, so that she stands dark before it. */
    private static boolean inner(MagicMesh m, float a, float r) { return cos(a) * (m.eye(0) - cos(a) * r) + sin(a) * (m.eye(2) - sin(a) * r) < 0; }
    /** Rows of the wall for her own view: close together round the height of her eyes. */
    private static float near(float v) { float u = 2 * v - 1, a = Math.abs(u); return clamp(0.535f + (u < 0 ? -0.535f : 0.465f) * a * (0.36f + 0.64f * a)); }
    /** One matt hair of silk. */
    private static void hair(MagicMesh m, int n, float w) { strand(m, n, w, 1, 0.3f, SHADOW, 0xFFB40C16, 0xFFF04038, false); }
    /** Moves an angle out of the front, so that a gap of w to both sides of it stays free. */
    private static float part(float a, float w) { a -= TAU * (float) Math.floor((a + PI) / TAU); float s = a < 0 ? -1 : 1; return s * (w + Math.abs(a) * (1 - w / PI)); }
    /** One stiff thread end that runs to a point. */
    private static void splint(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float w) { float d = l / Math.max(1e-3f, len(dx, dy, dz)); for (int i = 0; i < 3; i++) { float f = i / 2f; X[i] = x + dx * d * f; Y[i] = y + dy * d * f + 0.12f * l * f * f; Z[i] = z + dz * d * f; } for (int i = 0; i < 3; i++) { float ex = m.eye(0) - X[i], ey = (m.eye(1) - UP) - Y[i], ez = m.eye(2) - Z[i], px = dy * ez - dz * ey, py = dz * ex - dx * ez, pz = dx * ey - dy * ex, h = w * (i == 0 ? 1 : i == 1 ? 0.7f : 0.04f) / Math.max(1e-3f, len(px, py, pz)); for (int c = 0; c < 3; c++) m.node(X[i] + px * h * (c - 1), Y[i] + py * h * (c - 1), Z[i] + pz * h * (c - 1), .5f, .5f, c == 0 ? PLUM : i == 2 ? PEARL : c == 1 ? 0xFFA80C16 : SILK); } m.net(SOFT, false, 3); }

    // ---- Puppet Strings
    static final float STRUNG = 12;
    static float jolt(float t) { float o = 0; for (int i = 0; i < 3; i++) { float q = t - (i == 0 ? STRUNG : i == 1 ? 30 : 46); o += smooth(q / 1.5f) * (1 - smooth((q - 2) / 5)); } return o; }
    /** Puppet Strings: one hand goes up, five threads run high into the sky and through a hoop of thread there; from the hoop seven strings drop straight down on the foe. She jerks the hand once and it is picked up like a marionette nobody is playing: head, arms and feet hang, it turns slowly in the air. Two more jerks shake it, then the strings are let go and it falls. Not the dance of Vanessa's doll: this one only hangs. */
    private static void puppet(MagicMesh m, float t, float dur, float len) {
        posed("puppet_strings", t); float up = ease((t - 2.5f) / 4.5f), down = ease((t - 6.5f) / 4), let = (t - 62) / 11, jolt = jolt(t), cx = len, cy = 4.1f + 0.45f * jolt, cz = 0, run = t * 0.09f, R = 0.62f * ease((t - 5.5f) / 3); if (let >= 1) return; swing = 2.5f * t;
        for (int j = 0; j < 5; j++) { if (up <= 0) continue; tip(0, j); float a = TAU * j / 5, bx = cx + R * cos(a), bz = cz + R * sin(a); pluck = 0.12f * jolt; if (let > 0) cut(m, 16, gx, gy, gz, bx, cy, bz, let, j, 1.4f); else { span(12, gx, gy, gz, mix(gx, bx, up), mix(gy, cy, up), mix(gz, bz, up), 0.5f * (1 - smooth((t - 9) / 3)), j); silk(m, 12, j % 2 == 0 ? 1.45f : 1.1f, 1.6f, 2.5f * run + 0.2f * j); } }
        if (R > 0.02f && let < 0.6f) for (int l = 0; l < 3; l++) { for (int i = 0; i < 21; i++) { float a = TAU * i / 20, w = 0.05f * sin(5 * a + 2.1f * l); X[i] = cx + (R + w) * cos(a) * (1 - smooth(let * 2)); Y[i] = cy + 0.05f * cos(5 * a + 2.1f * l) - 2 * Math.max(0, let) * let; Z[i] = cz + (R + w) * sin(a) * (1 - smooth(let * 2)); } silk(m, 21, 1.35f, 2, run + 0.33f * l); }      // the hoop, three threads plaited
        for (int k = 0; k < 7; k++) { if (down <= 0) continue; joint(k); float ax = cx + R * (k < 3 ? 0 : k < 5 ? -0.75f : 0.75f), az = cz + R * (k == 0 ? 0 : (k % 2 == 1 ? 1 : -1) * (k < 3 ? 1 : 0.66f)), jx = len + gx, jy = -1.5f + gy, jz = gz; pluck = 0.08f * jolt + 0.012f; if (let > 0) cut(m, 14, ax, cy - 2 * let * let, az, jx, jy, jz, let * 1.3f, k, 1.3f); else { span(9, ax, cy, az, mix(ax, jx, down), mix(cy, jy, down), mix(az, jz, down), 0, 9 + k); silk(m, 9, 1.35f, 1.3f, 2 * run + 0.4f * k); } float g = 1 - smooth((t - 10.5f - 0.2f * k) / 6); if (down >= 1 && let <= 0) { glow(m, jx, jy, jz, 0.12f + 0.2f * g, 0xFFFF7A60, 0.25f + 0.7f * g); if (k > 0 && k < 5) wound(m, jx, jy - 0.05f, jz, 0.14f, 0.14f, 0.12f, ease((t - 10) / 2), 2, 7, 581 + k, run, false); } }
        pluck = 0; for (int s = -1; s < 2; s += 2) { flung(m, len, -1.47f, 0.15f * s, 0.4f, 0.9f * s, 0.7f, 0.4f, 0.2f, (t - STRUNG) / 11, SOIL, DUST); flung(m, len, -1.47f, 0.2f * s, -0.4f, 0.9f * s, 1.1f, 0.35f, 0.28f, (t - 65) / 11, SOIL, DUST); }
        for (int i = 0; i < 5; i++) { float k = (t - STRUNG - 0.8f * i) / 12; if (k > 0 && k < 1) splinter(m, len + 0.3f * (rnd(i, 591) - 0.5f), -1.4f + HANG[2] * (1 - k) - 0.5f * k * k, 0.6f * (rnd(i, 592) - 0.5f), 0.04f, i + 6 * k, i, SOIL, SOIL); }
    }

    // ---- Silk Swing
    static float along(float t) { float k = clamp((t - 3.5f) / 7); return 10 * (0.35f * k + 0.65f * k * k * (3 - 2 * k)); }
    static float rise(float t) { return 1.7f * (float) Math.pow(Math.max(0, sin(PI * clamp((t - 3.5f) / 7))), 0.8f); }
    /** Silk Swing: a rope of three threads flies up and forward and bites into nothing: up there it splays into single threads that are lost in the sky. It snaps taut, takes her off her feet and carries her over in one swing, silk streaming from her sleeves; at the far end she lets go, the rope leaps up and coils, she lands. */
    private static void swingBy(MagicMesh m, float t, float dur, float len) {
        float ax = 6.4f, ay = 3.9f, az = 0.5f, on = ease((t - 0.8f) / 2.2f), let = (t - 9.6f) / 11, run = t * 0.16f; tip(0, 2); float hx = gx, hy = gy, hz = gz; pluck = 0.25f * (1 - smooth((t - 2.5f) / 3)); swing = 3 * t; if (on <= 0) return;
        if (let < 1) for (int j = 0; j < 3; j++) { float bx = mix(hx, ax, on), by = mix(hy, ay, on), bz = mix(hz, az, on); if (let > 0) sprung(22, ax, ay, az, hx, hy, hz, let, 3); else span(18, hx, hy, hz, bx, by, bz, 0.5f * (1 - smooth((t - 2.6f) / 1.4f)), 3); int n = let > 0 ? 22 : 18; for (int i = 0; i < n; i++) { float a = TAU * j / 3 + 1.1f * i + 6 * on; Y[i] += 0.045f * cos(a); Z[i] += 0.045f * sin(a); } silk(m, n, 1.5f, 2, 2 * run + 0.33f * j); }
        for (int j = 0; j < 9; j++) { float k = ease((t - 2.4f - 0.1f * j) / 2), a = TAU * j / 9, off = smooth((let - 0.2f) * 1.6f); if (k <= 0 || off >= 1) continue; float l = (2.6f + 1.4f * rnd(j, 601)) * k * (1 - off), dx = 0.75f + 0.3f * cos(a), dy = 0.75f + 0.45f * sin(a), dz = 0.85f * cos(a + 0.8f); for (int i = 0; i < 6; i++) { float f = i / 5f; X[i] = ax + dx * l * f; Y[i] = ay + dy * l * f - 0.15f * f * f * l; Z[i] = az + dz * l * f; } if (j % 3 == 0) silk(m, 4, 1.4f, 1, run + 0.2f * j); strand(m, 6, 1.6f * (1 - off), 1, run + 0.1f * j, 0, alpha(SILK, 0.75f * (1 - off)), alpha(PEARL, 0.8f * (1 - off)), false); }
        glow(m, ax, ay, az, 0.4f, 0xFFFF7A60, on >= 1 ? 1 - smooth((t - 3) / 5) : 0);
        for (int h = 0; h < 2; h++) for (int j = 0; j < 4; j++) { float back = 5.5f * smooth((t - 3.5f) / 3) * (1 - 0.95f * smooth((t - 11) / 7)); if (back < 0.3f) continue; tip(h, j + 1); float s = h == 0 ? 1 : -1, cx = gx - along(t), cy = gy - rise(t), cz = gz; for (int i = 0; i < 14; i++) { float f = i / 13f, u = t - back * f, w = f * (0.16f + 0.10f * j); X[i] = along(u) + cx * (1 - f) - 0.4f * f; Y[i] = Math.max(-1.44f, rise(u) + cy * (1 - 0.8f * f) + w * sin(6 * f - 1.1f * t + j) - 0.55f * f); Z[i] = cz * (1 + 0.5f * f) + s * (0.12f * j * f) + 0.7f * w * cos(5 * f - 0.9f * t + 2 * j); } silk(m, 14, j == 1 ? 1.45f : 1.0f, 1.5f, run * 2 + 0.2f * j + 0.5f * h); }      // what streams from the sleeves
        pluck = 0; for (int s = -1; s < 2; s += 2) { flung(m, 0, -1.47f, 0.25f * s, -0.9f, 0.4f * s, 1.3f, 0.45f, 0.3f, (t - 3.6f) / 12, SOIL, DUST); flung(m, 10, -1.47f, 0.25f * s, 0.8f, 0.6f * s, 1.5f, 0.4f, 0.3f, (t - 10.3f) / 13, SOIL, DUST); }
    }

    // ---- Razor Weave
    /** Razor Weave: both arms whip across each other; from both sides long threads are nailed down along the cone, and one pair after the other whips up and over and crosses above the middle, X behind X; then she tears the hands apart and all the crossings close on the foe like shears. */
    private static void razor(MagicMesh m, float t, float dur, float len) {
        float q = t - 5, shut = ease((t - 8.5f) / 2.5f), let = (t - 17) / 11, run = t * 0.14f; posed("razor_weave", t); if (let >= 1) return;
        for (int h = 0; h < 2; h++) for (int j = 0; j < 6; j++) { float s = h == 0 ? 1 : -1, tt = t - 1.8f - 0.40f * j, fx = 2.3f + 0.95f * j, fz = s * (1.75f + 0.13f * j), l = (4.3f + 0.35f * (j % 3)) * ease((t - 1 - 0.3f * j) / 2); if (l <= 0) continue; tip(h, j % 5); float hx = gx, hy = gy, hz = gz, near = Math.max(0, 1 - Math.abs(fx - len) / 2.4f), ex = 0, ey = 0, ez = 0;
            for (int two = 0; two < 2; two++) { int n = 8; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = mix(mix(2.95f, 0.98f - 0.05f * j, over(clamp((tt - 0.7f * f) / 2.6f))), 0.62f, shut), d = l * f; X[i] = fx + 0.16f * two + 0.25f * f * (two - 0.5f) + (len - 0.1f - fx) * 0.55f * near * shut * f; Y[i] = Math.max(-1.45f, -1.44f + sin(a) * d); Z[i] = fz - s * cos(a) * d; }
                ex = X[n - 1]; ey = Y[n - 1]; ez = Z[n - 1]; if (let > 0) { cut(m, 11, fx, -1.44f, fz, ex, ey, ez, let * 1.2f - 0.05f * j, j + 8 * h, two == 0 ? 1.4f : 0.9f); continue; } silk(m, n, two == 0 ? 1.5f : 1.0f, 1.6f, 2.5f * run + 0.13f * j + 0.5f * h + 0.3f * two); if (two == 0 && t < 12) glow(m, ex, ey, ez, 0.16f, PEARL, 0.8f); }
            if (let > 0) cut(m, 9, hx, hy, hz, fx, -1.44f, fz, let * 1.2f, j, 0.9f); else { pluck = 0.10f * (1 - smooth(q / 5)); swing = 3 * t; span(8, hx, hy, hz, fx, -1.44f, fz, 0, j); silk(m, 8, 1.0f, 1.3f, 2 * run + 0.2f * j); pluck = 0; } if (tt > 0.5f) stitch(m, fx, fz, 0.11f); if (j % 2 == 0) flung(m, fx, -1.47f, fz, 0.2f, -0.9f * s, 0.8f, 0.3f, 0.2f, (tt - 0.8f) / 10, SOIL, DUST); }
        if (q > 0 && q < 9) for (int j = 0; j < 7; j++) { float k = (q - 0.35f * j) / 5; if (k <= 0 || k >= 1) continue; float d = (j % 2 == 0 ? 1 : -1) * (0.25f + 0.3f * rnd(j, 621)), y = -1.2f + 1.45f * rnd(j, 622), w = 0.75f * ease(k * 3); for (int i = 0; i < 2; i++) { float e = i == 0 ? -1 : 1; X[i] = len - 0.2f; Y[i] = y + d * w * e; Z[i] = 0.5f * w * e; } strand(m, 2, 3.4f * (1 - k), 1, 0, PLUM, SILK, PEARL, true); }      // the cuts
        for (int h = 0; h < 2; h++) for (int j = 0; j < 3; j++) { float on = ease((t - 3.2f - 0.3f * j) / 2), s = h == 0 ? 1 : -1, d = 3.2f + 1.5f * j; if (on <= 0) continue; for (int i = 0; i < 6; i++) { float a = s * mix(0.85f, 0.85f - 0.5f * on, i / 5f), w = 0.05f * sin(PI * (0.05f + 0.9f * i / 5f)); m.node(cos(a) * (d - w), -1.475f, sin(a) * (d - w), .5f, .5f, 0xFF3A2A1C); m.node(cos(a) * (d + w), -1.475f, sin(a) * (d + w), .5f, .5f, 0xFF5A4430); } m.net(SOFT, false, 2); }      // where they shaved the turf
        for (int i = 0; i < 16; i++) { float k = (t - 4 - 1.5f * rnd(i, 631)) / 13, a = 1.5f * (rnd(i, 632) - 0.5f), d = 2.5f + 4 * rnd(i, 633); if (k > 0 && k < 1) splinter(m, cos(a) * d + 0.8f * k, -1.4f + 3.6f * k * (1 - k) * (0.5f + rnd(i, 634)), sin(a) * d - 1.2f * a * k, 0.06f, i + 9 * k, i, 0xFF4F7A34, 0xFF7FB04E); }
        for (int s = -1; s < 2; s += 2) flung(m, len, -1.47f, 0.2f * s, 0.7f, 0.7f * s, 1.0f, 0.3f, 0.24f, (q - 3.5f) / 11, SOIL, DUST); glow(m, len, -0.5f, 0, 0.7f, 0xFFFFA898, q > 3.5f ? 1 - smooth((q - 3.5f) / 5) : 0);
    }

    // ---- Stitching Threads
    /** Where the friends of the film stand; in the game every ally round her. */
    static final float[] ALLY = {4.4f, 0, 2.9f, -3.5f, 1.6f, 3.9f};
    private static void dash(MagicMesh m, float ax, float az, float bx, float bz, float k, float lift, float w, float run) { if (k <= 0) return; for (int i = 0; i < 3; i++) { float f = i / 2f * k; X[i] = mix(ax, bx, f); Y[i] = -1.47f + (i == 1 ? 0.05f : 0) + lift; Z[i] = mix(az, bz, f); } silk(m, 3, w, 1, run); }
    /** Stitching Threads: three needles sew a wide ring of running stitches into the ground round her and a seam to every friend in it, as if they were all one piece of cloth. Each needle hops up and sews its friend together with big crossed stitches; then she draws the thread tight: the ring puckers, all stitches light up at once, and everybody stands straight. */
    private static void quilt(MagicMesh m, float t, float dur, float len) {
        float pull = over(clamp((t - 19) / 3)), end = (t - 38) / 14, run = t * 0.1f, r = 5.6f - 0.7f * pull; posed("stitching_threads", t); float lit = 1 - smooth(Math.abs(t - 21.5f) / 5);
        int n = m.some(36, 24); for (int i = 0; i < n; i++) { float at = (t - 1.5f - 6.5f * (i % (n / 3)) / (n / 3f)) / 0.8f, gone = clamp(end * 2 - rnd(i, 641)), a = TAU * i / n, b = TAU * (i + 0.62f) / n; if (gone < 1) dash(m, cos(a) * r, sin(a) * r, cos(b) * r, sin(b) * r, clamp(at) * (1 - gone), 0.10f * pull * (i % 2) + 0.6f * gone, 1.7f + 0.6f * lit, 0.4f * i + run); }      // the ring
        for (int f = 0, c0 = sewn(); f < c0; f++) { float fx = WX[f], fz = WZ[f], l = Math.max(0.01f, (float) Math.sqrt(fx * fx + fz * fz)), nx = fx / l, nz = fz / l, y0 = -1.5f + WY[f];
            for (int i = 0; i < 5; i++) { float a = 0.8f + (l - 1.2f) * i / 5, b = a + (l - 1.2f) * 0.6f / 5; if (end < 1 && l > 1.5f) dash(m, nx * a, nz * a, nx * b, nz * b, clamp((t - 3 - 0.9f * i) / 0.8f) * (1 - smooth(end * 2)), 0.08f * pull, 1.7f + 0.6f * lit, 0.3f * i + run); }
            for (int i = 0; i < 4; i++) { float k = clamp((t - 9.5f - 1.6f * i) / 1.4f), gone = clamp(end * 1.6f - 0.15f * i); if (k <= 0 || gone >= 1 || f == 0 && own(m)) continue; float y = y0 + 1.36f - 0.19f * i, z = 0.11f * (i % 2 == 0 ? 1 : -1); for (int c = 0; c < 2; c++) for (int side = -1; side < 2; side += 2) { float kk = clamp(k * 2 - c), d = (c == 0 ? 0.10f : -0.10f) * (1 - 0.25f * pull); if (kk <= 0) continue; X[0] = X[1] = fx + side * (0.14f + 0.4f * gone); Y[0] = y - d; Z[0] = fz + z - 0.10f; Y[1] = y - d + 2 * d * kk; Z[1] = fz + z - 0.10f + 0.20f * kk; cord(m, 2, (2.9f + lit) * (1 - gone), 1, 0, PLUM, SILK, PEARL); } }      // the crossed stitches on breast and back
            float k = (t - 9) / 7; if (k > 0 && k < 1.25f) { float a = TAU * 1.5f * k, x = fx + 0.75f * cos(a), z = fz + 0.75f * sin(a), y = y0 + 0.5f + 0.9f * k; pin(m, x, y, z, -sin(a), 0.25f, cos(a), 0.6f, 0.03f, 1, 1 - smooth((k - 1) * 4)); for (int i = 0; i < 16; i++) { float b = a - 0.42f * i * Math.min(1, 2 * k); X[i] = fx + 0.75f * cos(b); Z[i] = fz + 0.75f * sin(b); Y[i] = Math.max(-1.4f, y - 0.085f * i); } silk(m, 16, 1.4f, 2, 2 * run); }
            glow(m, fx, y0 + 0.95f, fz, 1.0f, 0xFFFFC0B4, 0.75f * lit); tip(f == 1 ? 1 : 0, f + 1); float lead = ease((t - 0.8f) / 1.5f), a0 = TAU * (f + clamp((t - 1.5f) / 7.3f)) / 3, w = smooth((t - 8) / 2), nxx = mix(cos(a0) * r, fx - 0.2f, w), nzz = mix(sin(a0) * r, fz, w), ny = mix(-1.35f + 0.30f * Math.abs(sin(2.2f * t)) * (1 - w), y0 + 0.95f, w);
            if (t < 9.2f && lead >= 1) pin(m, nxx, ny, nzz, -sin(a0), -0.35f * cos(4 * t), cos(a0), 0.7f, 0.035f, 1, 1); if (end > 0) cut(m, 14, gx, gy, gz, nxx, ny, nzz, end * 1.4f, f, 1.3f); else { pluck = 0.12f * lit; swing = 2.6f * t; span(14, gx, gy, gz, mix(gx, nxx, lead), mix(gy, ny, lead), mix(gz, nzz, lead), 0.55f * (1 - pull), f); silk(m, 14, 1.5f, 2, 3 * run + 0.3f * f); pluck = 0; } }
        for (int i = 0; i < 14; i++) { float k = (t - 19 - 6 * rnd(i, 651)) / 18, a = TAU * rnd(i, 652); if (k <= 0 || k >= 1) continue; float d = 2.8f + 2.8f * rnd(i, 653), x = cos(a) * d, z = sin(a) * d, y = -1.3f + 2.4f * k; for (int c = 0; c < 2; c++) { float s = 0.09f * sin(PI * k), e = c == 0 ? s : -s; X[0] = x - s; X[1] = x + s; Y[0] = y - e; Y[1] = y + e; Z[0] = z - s; Z[1] = z + s; strand(m, 2, 2.0f, 1, 0, PLUM, SILK, SILK, true); } }      // small stitches that rise and are gone
    }

    // ---- Thousand Threads
    static final float THOUSAND = 9.5f;
    /** Thousand Threads: she throws both arms apart and the sky is full of thread: five great sheaves leave her hands, open like the fingers of a hand far above and to both sides, bend over the whole field and come down on one foe from everywhere. Then she closes her fists: all of them are straight in the same moment, and it is dragged towards her in the middle of a star of taut lines. */
    private static void thousand(MagicMesh m, float t, float dur, float len) {
        float q = t - THOUSAND, tight = over(clamp((q - 2.5f) / 2.5f)), let = (t - 45) / 14, run = t * 0.12f; posed("thousand_threads", t); float at = len + moved("thousand_threads", t, len); if (let >= 1) return; int per = m.some(10, 6);
        for (int b = 0; b < 5; b++) { float ph = (b - 2) * 0.62f, up = cos(ph), side = sin(ph) * 1.25f, k = ease((t - 1.6f - 0.35f * Math.abs(b - 2)) / 6.6f); if (k <= 0) continue; for (int j = 0; j < per; j++) { int id = b * 10 + j; float o = rnd(id, 661) - 0.5f, p = rnd(id, 662) - 0.5f; tip(b == 2 ? j % 2 : b < 2 ? 1 : 0, j % 5); float ax = gx, ay = gy, az = gz, bx, by, bz; if (j < 5) { joint((b + j * 3) % 7); bx = at + gx; by = -1.5f + gy; bz = gz; } else { float a = TAU * rnd(id, 663), d = 2.0f + 2.8f * rnd(id, 664); bx = at + d * cos(a); by = -1.45f; bz = d * sin(a); }
                boolean lead = j < 2; int n = lead ? 13 : 12; float gone = clamp(let * 1.5f - 0.4f * rnd(id, 665)); if (gone >= 1) continue; if (gone > 0) { cut(m, 12, ax, ay, az, bx, by, bz, gone, id, lead ? 1.3f : 0.9f); continue; }
                for (int i = 0; i < n; i++) { float f = i / (n - 1f) * k, h = (float) Math.pow(sin(PI * (float) Math.pow(f, 0.85f)), 0.9f), g = h * (1 - 0.985f * tight); X[i] = mix(ax, bx, f) + 1.6f * p * g; Y[i] = Math.max(-1.45f, mix(ay, by, f) + g * (5.2f * up + 1.5f * o + 0.6f) + 0.10f * tight * (1 - smooth((q - 4) / 5)) * h * sin(2.8f * t + id)); Z[i] = mix(az, bz, f) + g * (5.8f * side + 1.9f * p); }
                if (lead) silk(m, n, 1.7f, 2, 2.6f * run + 0.1f * id); else silk(m, n, 1.0f, 2, 2.6f * run + 0.1f * id); if (k < 1 && j < 6) glow(m, X[n - 1], Y[n - 1], Z[n - 1], 0.20f, PEARL, 0.8f); if (k >= 1 && j > 4) { stitch(m, bx, bz, 0.09f); if (j > 6 && q > 1) { float on = ease((q - 1) / 2.5f); joint(id % 7); span(4, bx, by, bz, mix(bx, at + gx, on), mix(by, -1.5f + gy, on), mix(bz, gz, on), 0, id); silk(m, 4, j == 7 ? 1.4f : 1.15f, 1, run + 0.1f * id); } } } }
        if (q > 0) { float on = ease(q / 3) * (1 - smooth(let * 2)); wound(m, at, -1.5f + HANG[2] + 0.25f, -1.1f * HANG[3], 0.36f, 0.42f, 1.0f, on, 8, 10, 671, run, false); glow(m, at, -0.5f, 0, 0.9f, 0xFFFFA898, 1 - smooth(q / 6)); for (int s = -1; s < 2; s += 2) { flung(m, len, -1.47f, 0.4f * s, 0.6f, 0.8f * s, 1.5f, 0.5f, 0.32f, q / 13, SOIL, DUST); flung(m, at + 0.6f, -1.47f, 0.3f * s, -0.9f, 0.4f * s, 1.3f, 0.35f, 0.26f, (q - 3) / 13, SOIL, DUST); } for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + 0.4f; flung(m, len + 2.4f * cos(a), -1.47f, 2.4f * sin(a), cos(a), sin(a), 0.8f, 0.3f, 0.2f, (q - 0.3f * i) / 11, SOIL, DUST); } }
    }

    // ---- Thread Cage
    static final float CAGED = 6;
    /** Thread Cage: her threads wind a hoop high over the foe; she brings both hands down and from the hoop straight threads drop on all sides and nail themselves into the ground, five blocks round. She turns her hands, the hoop turns with them: every thread leans, they cross, and the wide cage is wrung into an hourglass that closes round the foe at the waist. Nothing but straight taut lines. */
    private static void cage(MagicMesh m, float t, float dur, float len) {
        posed("thread_cage", t); float drop = ease((t - 3) / 3), wring = over(clamp((t - CAGED - 5) / 6)), let = (t - 78) / 14, run = t * 0.08f, top = 5.2f - 0.7f * wring, r0 = 5, r1 = 3.4f, tw = 1.95f * wring, breathe = 0.05f * wring * sin(0.35f * t); if (let >= 1) return; float fall = let > 0 ? 5.5f * let * let : 0, w = ease((t - 0.8f) / 3);
        for (int l = 0; l < 3; l++) { float gone = clamp(let * 1.3f - 0.1f * l); if (gone >= 1) continue; for (int i = 0; i < 24; i++) { float a = TAU * w * i / 23 + 2 * l, e = 0.07f * sin(6 * a + 2.1f * l); X[i] = len + (r1 + e) * cos(a) * (1 - 0.6f * gone); Z[i] = (r1 + e) * sin(a) * (1 - 0.6f * gone); Y[i] = Math.max(-1.4f, top + 0.07f * cos(6 * a + 2.1f * l) - fall); } silk(m, 24, l == 0 ? 1.7f : 1.1f, 4, run * 2 + 0.33f * l); }      // the hoop
        int n = 16; if (drop > 0) for (int fam = 0; fam < 2; fam++) for (int j = 0; j < n; j++) { float s = fam == 0 ? 1 : -1, a = TAU * (j + 0.5f * fam) / n, bx = len + r0 * cos(a), bz = r0 * sin(a), hx = len + r1 * cos(a + s * tw), hz = r1 * sin(a + s * tw); int id = fam * n + j; if (let > 0) { cut(m, 9, bx, -1.44f, bz, hx, top, hz, let * 1.25f - 0.1f * rnd(id, 681), id, 1.2f); continue; }
            int k = 8; for (int i = 0; i < k; i++) { float f = 1 - (1 - i / (k - 1f)) * drop, y = mix(-1.46f, top, f), x = mix(bx, hx, f) - len, z = mix(bz, hz, f), r = (float) Math.sqrt(x * x + z * z), c = (y + 0.25f) / 1.5f, in = wring * (float) Math.exp(-c * c) * smooth((y + 1.46f) / 0.8f), g = mix(1, Math.min(1, (0.72f + breathe) / r), in); X[i] = len + x * g; Y[i] = y; Z[i] = z * g; } if (j % 2 == 0) silk(m, k, 1.45f, 1.5f, 2 * run + 0.13f * id); else silk(m, k, 1.1f, 1.5f, 2 * run + 0.13f * id);
            if (drop >= 1) { stitch(m, bx, bz, 0.13f); if (id % 4 == 0) flung(m, bx, -1.47f, bz, cos(a), sin(a), 0.9f, 0.4f, 0.24f, (t - CAGED) / 12, SOIL, DUST); } }
        for (int j = 0; j < 10; j++) { float on = ease((t - 0.6f - 0.15f * j) / 2.6f); if (on <= 0) continue; tip(j / 5, j % 5); float a = PI + (j - 4.5f) * 0.30f + 0.8f * wring, bx = len + r1 * cos(a), bz = r1 * sin(a); pluck = 0.10f * wring * (1 - smooth((t - 14) / 8)); swing = 2.6f * t; if (let > 0) cut(m, 12, gx, gy, gz, bx, top, bz, let * 1.2f, j, 1.1f); else { span(9, gx, gy, gz, mix(gx, bx, on), mix(gy, top, on), mix(gz, bz, on), 0.4f * (1 - drop), j); silk(m, 9, j % 3 == 0 ? 1.35f : 1.0f, 1.5f, 2.5f * run + 0.2f * j); } pluck = 0; }
        if (wring > 0.3f && let < 0.5f) for (int i = 0; i < 3; i++) wound(m, len, -0.75f + 0.28f * i, 0, 0.62f, 0.66f, 0.12f, clamp((t - 14 - i) / 3) * (1 - smooth(let * 2)), 2, 14, 691 + 9 * i, run, false);      // tied off at the waist
        glow(m, len, -0.4f, 0, 1.0f, 0xFFFF7A60, wring > 0 ? 1 - smooth((t - CAGED - 6) / 6) : 0); for (int s = -1; s < 2; s += 2) flung(m, len, -1.47f, 0.2f * s, 0.2f, 0.9f * s, 1.0f, 0.3f, 0.26f, (t - CAGED - 6) / 12, SOIL, DUST);
    }

    // ---- Crimson Loom
    /** A weaver's boat: square in the middle, a point at both ends. */
    private static void boat(MagicMesh m, float x, float y, float z, float dx, float dz, float l, float w) { for (int i = 0; i < 5; i++) { float f = (i - 2) * 0.5f, r = w * (i == 2 ? 1 : i % 4 == 0 ? 0.05f : 0.8f); for (int c = 0; c < 5; c++) { float p = c == 0 || c == 3 || c == 4 ? 1 : -1, q = c < 2 || c == 4 ? 0.6f : -0.6f; m.node(x + dx * l * f - dz * r * p, y + r * q + 0.10f * w * f * f, z + dz * l * f + dx * r * p, .5f, .5f, c == 0 || c == 4 ? 0xFFF6ECEA : c == 1 ? 0xFFE0B8B0 : c == 2 ? 0xFF5A1414 : 0xFFB05048); } } m.net(SOFT, false, 5); glow(m, x + dx * l, y, z + dz * l, 0.3f, PEARL, 0.8f); }
    /** Both pages: when the threads are pulled; how long the world stands red. */
    static final float LOOMED = 21, WOVE = 160; private static final float STAND = 9;
    static final float[] CROWD = {2.2f, -4.6f, 3.4f, 4.4f, -2.0f, 5.0f};
    /** How red the world is k ticks after the pull. */
    static float world(float k) { return k < -0.2f ? 0 : k < STAND ? smooth((k + 0.2f) / 0.8f) : 1 - smooth((k - STAND) / 3); }
    /**
     * Threads of fate across the whole field, near and far, over and under each other. Every other one runs right through somebody. They come one after the other out of the ground and the sky and hang slack;
     * at the pull all of them are tight at once, black in the red world and some of them white hot; when they are let go they fall and curl.
     * k = ticks since the pull, wide = half the field, first and slow = when the first comes and how long until the last, foes = how many stand in it.
     */
    private static void fates(MagicMesh m, String page, float t, float k, float len, float wide, float first, float slow, int most, int foes, float end, int salt) {
        float red = world(k), tight = k < -1.2f ? 0 : smooth((k + 1.2f) / 1.4f), off = clamp((t - end) / 11), jar = k > 0 ? (float) Math.exp(-0.45f * k) : 0, run = t * 0.05f, away = moved(page, t, len); if (off >= 1) return;
        int dark = blend(DARKRED, 0xFF000000, red), body = blend(RED, 0xFF120002, red), hot = blend(HOT, 0xFFFF3020, red);
        for (int i = 0, n = m.some(most, most / 2); i < n; i++) {
            float on = ease((t - first - slow * (i + 0.6f * rnd(i, salt)) / most) / 5); if (on <= 0) continue; boolean through = foes == 1 ? i % 9 < 2 : i % 5 < 2; int f = i % foes; float x, y, z;
            if (through) { joint((i / 5) % 3 == 0 ? 0 : 1 + (i + i / 9) % 4); float s = f == 0 ? 0 : 1; x = len + away + (f == 0 ? 0 : CROWD[f * 2 - 2]) + gx * 0.6f; y = i % 3 == 0 ? -0.45f + HANG[2] : gy - 1.62f; z = (f == 0 ? 0 : CROWD[f * 2 - 1]) + gz * 0.6f; }
            else { x = len + wide * (2.0f * rnd(i, salt + 1) - 1.15f); y = -0.9f + 5.2f * rnd(i, salt + 2); z = wide * (2 * rnd(i, salt + 3) - 1); }
            float a = TAU * rnd(i, salt + 4), e = 0.95f * (rnd(i, salt + 5) - 0.30f), dx = cos(a) * cos(e), dy = sin(e), dz = sin(a) * cos(e), l = wide * (2.6f + 0.8f * rnd(i, salt + 6)), down = dy > 0.04f ? Math.min(l, (y + 1.46f) / dy) : l;      // one end is in the ground, or far out over the field; the other goes up into the sky
            float ox = x - m.eye(0), oy = y - (m.eye(1) - UP), oz = z - m.eye(2), q = dx * ox + dy * oy + dz * oz, gap = len(ox - q * dx, oy - q * dy, oz - q * dz), clear = smooth((gap - 0.30f) / 0.7f), close = q > l || q < -l ? 1 : mix(1.75f, 0.75f, smooth(gap / 13)); if (clear < 0.05f) continue;
            float ax = x - dx * down, ay = Math.max(-1.46f, y - dy * down), az = z - dz * down, bx = x + dx * l, by = Math.max(-1.46f, y + dy * l), bz = z + dz * l; pluck = 0.45f * jar + 0.03f * (1 - tight); swing = 2.6f * t + i; int knots = through ? 9 : 7;
            if (off > 0) { float o = clamp(off * 1.35f - 0.35f * rnd(i, salt + 7)); if (o >= 1) continue; sprung(knots, ax, ay, az, bx, by, bz, o, i); } else span(knots, ax, ay, az, mix(ax, bx, on), mix(ay, by, on), mix(az, bz, on), (0.9f + 1.1f * rnd(i, salt + 8)) * (1 - tight) * on, i);
            float w = close * clear * (i % 6 == 0 ? 3.0f : i % 6 == 3 ? 2.2f : 1.25f); if (i % 8 == 1 && red > 0.3f) strand(m, knots, w * 0.9f, 2, run * 5 + rnd(i, salt), 0xFF9A0000, 0xFFFFF4EC, 0xFFFFFFFF, true); else if (w > 2) cord(m, knots, w, 2.5f, run * 2 + rnd(i, salt), dark, body, hot); else strand(m, knots, w, 2.5f, run * 2 + rnd(i, salt), dark, body, hot, red < 0.3f); }
        pluck = 0;
        for (int f = 0; f < foes; f++) {                                              // round each of them: a few tight loops, at the pull white rings that run out
            float x = len + away + (f == 0 ? 0 : CROWD[f * 2 - 2]), z = f == 0 ? 0 : CROWD[f * 2 - 1], loops = ease((k + 7 + f) / 6) * (1 - smooth(off * 2)); wound(m, x, -1.40f + HANG[2] + 0.35f, z, mix(0.62f, 0.34f, tight), mix(0.80f, 0.46f, tight), 1.0f, loops, f == 0 ? 5 : 3, 9, salt + 11 + 7 * f, run * 2, true);
            for (int j = 0; j < (f == 0 ? 3 : 1); j++) { float ring = (k - 1.1f * j) / (6 + 2 * j); if (ring <= 0 || ring >= 1) continue; float r = 0.4f + (1.6f + 2.4f * j) * ease(ring); m.facing(x, UP - 0.3f, z, SEE); for (int i = 0; i < 25; i++) { float a = TAU * i / 24, c = cos(a) * r, d = sin(a) * r; X[i] = x + SEE[0 + 3] * c; Y[i] = Math.max(-1.45f, -0.3f + HANG[2] + d); Z[i] = z + SEE[5] * c; } strand(m, 25, (2.4f - 0.4f * j) * (1 - ring), 3, k * 0.3f, 0xFF7A0000, 0xFFFFFFFF, 0xFFFFFFFF, false); }
            glow(m, x, -0.3f + HANG[2], z, 1.0f, 0xFFFF6A50, 0.8f * jar); for (int i = 0; i < 3; i++) if (red < 0.5f) flung(m, x, -1.47f, z, cos(2.1f * i + f), sin(2.1f * i + f), 1.4f, 0.5f, 0.30f, (k - STAND - 1) / 13, SOIL, DUST); }
        // the ends she holds: from every finger of both hands to somebody or out into the field
        for (int j = 0; j < 10; j++) { float on = ease((t - first * 0.5f - 0.35f * j) / 6); if (on <= 0) continue; tip(j / 5, j % 5); float ax = gx, ay = gy, az = gz, s = j < 5 ? 1 : -1; int f = j % foes, h = 1 + (j + (j < 5 ? 0 : 1)) % 4; joint(h); float bx = len + away + (f == 0 ? 0 : CROWD[f * 2 - 2]) + gx, by = gy - 1.5f, bz = (f == 0 ? 0 : CROWD[f * 2 - 1]) + gz; if (j % 5 == 4) { bx = len + wide * 0.6f; by = 3.5f; bz = s * wide; }
            swing = 2.4f * t; pluck = 0.30f * jar; if (off > 0) { cut(m, 12, ax, ay, az, bx, by, bz, off, j, 1.2f); continue; } span(11, ax, ay, az, mix(ax, bx, on), mix(ay, by, on), mix(az, bz, on), 0.7f * (1 - tight), j); if (red > 0.3f && j % 5 == 1) strand(m, 11, 2.4f, 2, run * 5, 0xFF9A0000, 0xFFFFF4EC, 0xFFFFFFFF, true); else cord(m, 11, j % 2 == 0 ? 2.5f : 1.9f, 2, run * 4 + 0.2f * j, dark, body, hot); }
        pluck = 0;
    }
    private static final float[] SEE = new float[10];
    /** Crimson Loom: threads of fate run into the field from everywhere, through the foe and past them; she pulls once and everything stands still. */
    private static void loom(MagicMesh m, float t, float dur, float len) { posed("crimson_loom", t); fates(m, "crimson_loom", t, t - LOOMED, len, 9, 1, 15, 60, 1, 84, 701); }

    // ---- Crimson Loom of Fate, the last page
    /** Crimson Loom of Fate: for as long as the server winds it up the threads come, one by one, until the whole field hangs in them and they run through everybody in it. Then one pull: the world turns red, everybody is lifted off the ground and nothing moves any more. */
    private static void ultimate(MagicMesh m, float t, float dur, float len) { posed("ultimate_thread", t); fates(m, "ultimate_thread", t, t - WOVE, len, 13, 4, 138, 58, 4, 196, 741); }
}
