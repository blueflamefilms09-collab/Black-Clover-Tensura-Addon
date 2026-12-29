package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Sealing Magic as Secre Swallowtail works it (episode 118): the hands frame the foe, a clear glass cube shuts round it, tips on its corner, goes smoky and shrinks inside rings of curly signs; on a body a white-blue core sends out lines that break at right angles. Opening is the same thing backwards. */
final class SealingSpells extends MagicArt {
    private static final String[] PAGES = {"inverse_release", "seal_gate_closing", "seal_stamp", "ultimate_sealing", "seal"};
    static final int KIT = picture("magic_kit_sealing"), OWN = picture("magic_own_sealing");
    static final int WHITE = 0xFFFFFFFF;
    static final float TAU = 6.2832f, PI = 3.1416f, PX = 1f / 1024;
    private static final PaintFigure BOOK = new PaintFigure("sealing_tome", KIT);
    /** Gold and white-blue of /sealcolor: palest light, light, the deep glow behind it, clear glass, smoke in the shut cube. */
    private static final int[][] INKS = {{0xFFFFF3D6, 0xFFFFC65A, 0xFFC87410, 0xFFFFEFC8, 0xFF7E7468, 0xFF7C4E1C, 0xFFF2C25A}, {0xFFEAF3FF, 0xFF86B8FF, 0xFF2456F0, 0xFFD8E8FF, 0xFF727A90, 0xFF153A8C, 0xFF6CB4FF}};
    private static int PALE, LIGHT, GLOW, GLASS, FOG, IRON, STEEL;
    private static final float[] Q = new float[20], F = new float[10], A = new float[9];
    private static final int[] C = new int[4];
    @Override String[] pages() { return PAGES; }      // seal: the approved Seal stays, only the cracks on the body are new (SealCracks)
    /** The last crush, when everything claps together; the release lasts 55 ticks (SealCrushRules). */
    @Override float blow(int spell, float dur) { return spell == 3 && dur == 55 ? SNAP - WIND : -1; }
    /** The colour of the lines for the tint a spell is sent in. */
    static int line(int tint) { return INKS[(tint & 0xFFFFFF) == (com.newuniverse.nusmp.seal.SealTint.GOLD.argb() & 0xFFFFFF) ? 0 : 1][1]; }
    static void ink(int tint) { int[] c = INKS[(tint & 0xFFFFFF) == (com.newuniverse.nusmp.seal.SealTint.GOLD.argb() & 0xFFFFFF) ? 0 : 1]; PALE = c[0]; LIGHT = c[1]; GLOW = c[2]; GLASS = c[3]; FOG = c[4]; IRON = c[5]; STEEL = c[6]; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { ink(tint); switch (spell) { case 0 -> opening(m, t, dur, r); case 3 -> ages(m, t, dur, r); default -> { return false; } } return true; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { ink(tint); switch (spell) { case 1 -> gate(m, t, dur, len, p); case 2 -> thrown(m, t, dur, len, p); default -> { return false; } } return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { ink(tint); switch (spell) { case 0 -> freed(m, t, dur, p); case 2 -> marked(m, t, dur, p); case 3 -> shrink(m, t, dur, p); default -> { return false; } } return true; }

    // ------------------------------------------------------------------ what everything is made of
    static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    /** 0 close before the eyes .. 1 from five blocks on. */
    private static float near(MagicMesh m, float x, float y, float z) { return smooth((len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - 2) / 3); }
    /** How hard something still shakes after a blow at tick `at`. */
    private static float jolt(float t, float at, float over) { return t < at ? 0 : clamp(1 - (t - at) / over) * clamp(1 - (t - at) / over); }
    /** A flat piece of a sheet: middle, half width and half height as vectors, its place in the sheet in pixels. */
    private static void pane(MagicMesh m, int tex, boolean light, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, float u, float v, float w, float h, int col, float left) {
        if (left < 0.02f) return;
        for (int i = 0; i < 4; i++) { float a = i == 0 || i == 3 ? -1 : 1, b = i < 2 ? -1 : 1; Q[i * 5] = x + ax * a + bx * b; Q[i * 5 + 1] = y + ay * a + by * b; Q[i * 5 + 2] = z + az * a + bz * b; Q[i * 5 + 3] = (a < 0 ? u + 0.3f : u + w - 0.3f) * PX; Q[i * 5 + 4] = (b < 0 ? v + h - 0.3f : v + 0.3f) * PX; C[i] = alpha(col, left); } m.face(tex, light, Q, C);
    }
    /** A line of light that always turns to the eye: a deep glow that shows against a bright sky, on it the thin bright line. `v` = 256 even, 320 pointed at both ends. */
    private static void wire(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float w, int v, int col, float left) {
        float dx = (x1 - x0) / 2, dy = (y1 - y0) / 2, dz = (z1 - z0) / 2, x = x0 + dx, y = y0 + dy, z = z0 + dz, ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, d = len(ex, ey, ez), sx = dy * ez - dz * ey, sy = dz * ex - dx * ez, sz = dx * ey - dy * ex, l = len(sx, sy, sz); if (l < 1e-4f || left < 0.02f) return; w = Math.max(w, d * 0.0035f) / l; float g = w * 4.5f;
        pane(m, OWN, false, x, y, z, dx, dy, dz, sx * g, sy * g, sz * g, 768, v == 320 ? 320 : 288, 256, 32, GLOW, 0.62f * left); w *= 1.7f; pane(m, OWN, true, x, y, z, dx, dy, dz, sx * w, sy * w, sz * w, 768, v, 256, 32, col, left);
    }
    /** A picture that faces the eye: u = 512 a soft light, 640 a star. */
    private static void glint(MagicMesh m, float x, float y, float z, float half, float turn, int u, boolean light, int col, float left) { if (half < 0.004f || left < 0.02f) return; m.facing(x, y, z, F); float c = cos(turn) * half, s = sin(turn) * half; pane(m, OWN, light, x, y, z, F[3] * c + F[6] * s, F[7] * s, F[5] * c + F[8] * s, F[6] * c - F[3] * s, F[7] * c, F[8] * c - F[5] * s, u, 256, 128, 128, col, left); }
    /** The ball of white-blue light between the hands or on the chest. */
    private static void core(MagicMesh m, float x, float y, float z, float r, float t, float left) { if (r < 0.01f) return; glint(m, x, y, z, r * 2.6f, 0, 512, false, GLOW, 0.75f * left); glint(m, x, y, z, r * 2.0f, t * 0.05f, 640, true, LIGHT, left); glint(m, x, y, z, r * 1.5f, 0, 512, true, WHITE, left); glint(m, x, y, z, r * 0.9f, 0, 512, true, WHITE, left); }
    /** The short white strokes of a blow, in threes, thrown off a shut cube. */
    private static void dashes(MagicMesh m, float x, float y, float z, float r, float k, int n, int salt) {
        if (k <= 0 || k >= 1) return; m.facing(x, y, z, F); float o = r * (1 + 0.28f * ease(k)), l = r * 0.34f * (1 - k * 0.6f); for (int i = 0; i < n; i++) { float a = TAU * (i + 0.5f * rnd(i, salt)) / n, c = cos(a), s = sin(a), q = o * (1 + 0.18f * rnd(i, salt + 1)); for (int j = -1; j <= 1; j++) { float c0 = c * q - s * j * r * 0.034f, s0 = s * q + c * j * r * 0.034f, c1 = c0 + c * l * (1 - 0.3f * j * j), s1 = s0 + s * l * (1 - 0.3f * j * j);
            wire(m, x + F[3] * c0 + F[6] * s0, y + F[7] * s0, z + F[5] * c0 + F[8] * s0, x + F[3] * c1 + F[6] * s1, y + F[7] * s1, z + F[5] * c1 + F[8] * s1, r * 0.013f, 320, WHITE, 1 - k * k); } }
    }
    /** Three axes of a cube: turned round y, then tipped (0 flat, 0.955 stands on its corner). */
    private static void turn(float yaw, float tip, float roll) {
        float cy = cos(yaw), sy = sin(yaw), ct = cos(tip), st = sin(tip), k = PI / 4 * smooth(tip / 0.955f); for (int i = 0; i < 3; i++) { float x = i == 0 ? 1 : 0, y = i == 1 ? 1 : 0, z = i == 2 ? 1 : 0, c = cos(k + roll), s = sin(k + roll), X = x * c + z * s, Z = z * c - x * s, Y = y * ct - Z * st; Z = y * st + Z * ct; A[i * 3] = X * cy + Z * sy; A[i * 3 + 1] = Y; A[i * 3 + 2] = Z * cy - X * sy; }
    }
    /** The clear cube on the axes A: panes of glass (fog 0 clear .. 1 smoky), thin edges, the glow outside. `edge` 0..1 how far the edges have run from the corners. `crack` 0..1 how far crack sigils have run over its panes. */
    private static void cube(MagicMesh m, float x, float y, float z, float hx, float hy, float hz, float glass, float fog, float edge, float crack, float w, float left) {
        if (left < 0.02f) return;
        for (int i = 0; i < 3; i++) for (int s = -1; s <= 1; s += 2) { int j = (i + 1) % 3 * 3, k = (i + 2) % 3 * 3, o = i * 3; if (i == 0) { int q = j; j = k; k = q; } if (i == 1) { int q = j; j = k; k = q; } float h = (i == 0 ? hx : i == 1 ? hy : hz) * s, a = j == 0 ? hx : j == 3 ? hy : hz, b = k == 0 ? hx : k == 3 ? hy : hz, X = x + A[o] * h, Y = y + A[o + 1] * h, Z = z + A[o + 2] * h;
            if (glass > 0.02f) { pane(m, OWN, false, X, Y, Z, A[j] * a, A[j + 1] * a, A[j + 2] * a, A[k] * b, A[k + 1] * b, A[k + 2] * b, 514, 2, 252, 252, GLASS, glass * (1 - 0.6f * fog) * left); if (fog > 0.02f) pane(m, OWN, false, X, Y, Z, A[j] * a, A[j + 1] * a, A[j + 2] * a, A[k] * b, A[k + 1] * b, A[k + 2] * b, 770, 2, 252, 252, FOG, fog * left); }
            if (crack > 0.02f) crackle(m, X + A[o] * 0.01f * s, Y + A[o + 1] * 0.01f * s, Z + A[o + 2] * 0.01f * s, A[j] * a, A[j + 1] * a, A[j + 2] * a, A[k] * b, A[k + 1] * b, A[k + 2] * b, crack, 0.72f, left); }
        for (int i = 0; i < 3 && edge > 0.01f; i++) { int o = i * 3, j = (i + 1) % 3, k = (i + 2) % 3; float h = i == 0 ? hx : i == 1 ? hy : hz, a = j == 0 ? hx : j == 1 ? hy : hz, b = k == 0 ? hx : k == 1 ? hy : hz; for (int q = 0; q < 4; q++) { float sa = ((q & 1) == 0 ? -1 : 1) * a, sb = (q < 2 ? -1 : 1) * b, X = x + A[j * 3] * sa + A[k * 3] * sb, Y = y + A[j * 3 + 1] * sa + A[k * 3 + 1] * sb, Z = z + A[j * 3 + 2] * sa + A[k * 3 + 2] * sb;
            if (edge >= 1) wire(m, X - A[o] * h, Y - A[o + 1] * h, Z - A[o + 2] * h, X + A[o] * h, Y + A[o + 1] * h, Z + A[o + 2] * h, w, 256, PALE, left); else for (int s = -1; s <= 1; s += 2) { float e = h * (1 - edge) * s, g = h * s; wire(m, X + A[o] * g, Y + A[o + 1] * g, Z + A[o + 2] * g, X + A[o] * e, Y + A[o + 1] * e, Z + A[o + 2] * e, w, 256, PALE, left); } } }
    }
    /** Crack sigils on a flat piece, run out from its middle as far as `go` (0..1); `part` = how much of the picture the piece shows. */
    private static void crackle(MagicMesh m, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, float go, float part, float left) {
        int n = m.some(6, 3); for (int k = 0; k < 2; k++) { for (int i = 0; i <= n; i++) for (int j = 0; j <= n; j++) { float a = 2f * i / n - 1, b = 2f * j / n - 1, d = len(a, b, 0); m.node(x + ax * a + bx * b, y + ay * a + by * b, z + az * a + bz * b, (256 + 254 * part * a) * PX, (256 - 254 * part * b) * PX, alpha(k == 0 ? GLOW : blend(LIGHT, PALE, 0.5f), left * (k == 0 ? 0.8f : 1) * clamp((go * 1.75f - d) / 0.35f))); } m.net(OWN, k == 1, n + 1); }
    }
    /** Crack sigils on the ground, as far as `go` (0..1) of `r`; below 0 they run in from the rim. */
    private static void floor(MagicMesh m, float x, float y, float z, float r, float go, float left) { if (left < 0.02f) return; int n = m.some(32, 14); for (int k = 0; k < 2; k++) { for (int i = 0; i <= n; i++) for (int j = 0; j <= 5; j++) { float a = TAU * i / n, f = j / 5f, q = f * r, w = 254 * f; m.node(x + cos(a) * q, y + 0.01f * k, z + sin(a) * q, (256 + w * cos(a)) * PX, (256 + w * sin(a)) * PX, alpha(k == 0 ? GLOW : blend(LIGHT, WHITE, clamp(1 - Math.abs(go < 0 ? -go - 1 + f - 0.12f : go - f - 0.12f) / 0.3f)), left * (k == 0 ? 0.8f : 1) * clamp(((go < 0 ? -go * 1.2f - 1 + f : go * 1.2f - f)) / 0.2f))); } m.net(OWN, k == 1, 6); } }
    /** A flat ring with curly signs between two lines, on the plane of two axes u and v; `wide` = its breadth, `of` = how many times the band goes round. */
    private static void ring(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float r, float wide, int of, float turn, int col, float left) {
        if (left < 0.02f || r < 0.02f) return; int n = Math.max(6, 48 / of); for (int k = 0; k < 2; k++) for (int q = 0; q < of; q++) { for (int i = 0; i <= n; i++) for (int j = 0; j < 2; j++) { float a = turn + TAU * (q + i / (float) n) / of, c = cos(a), s = sin(a), o = r + (j == 0 ? wide : -wide) * 0.5f; m.node(x + (ux * c + vx * s) * o, y + (uy * c + vy * s) * o, z + (uz * c + vz * s) * o, (0.5f + 1023 * i / n) * PX, (j == 0 ? 512.5f : 575.5f) * PX, alpha(k == 0 ? GLOW : col, (k == 0 ? 0.85f * left : left) * near(m, x + (ux * c + vx * s) * o, y + (uy * c + vy * s) * o, z + (uz * c + vz * s) * o))); } m.net(OWN, k == 1, 2); }
    }
    /** The hands make a picture frame: an upright and a bar at the upper right, the same at the lower left, drawn as corners of light. */
    private static void frame(MagicMesh m, float x, float y, float hw, float hh, float k, float left) { for (int s = -1; s <= 1; s += 2) { wire(m, x, y + hh * s, hw * s, x, y + hh * s, hw * s - 1.25f * hw * s * k, 0.016f, 320, PALE, left); wire(m, x, y + hh * s, hw * s, x, y + hh * s - 1.25f * hh * s * k, hw * s, 0.016f, 320, PALE, left); glint(m, x, y + hh * s, hw * s, 0.16f, 0, 640, true, PALE, left); } }

    // ------------------------------------------------------------------ Sealing Stamp
    /** A small cube, shut between the hands, is thrown; it tumbles and draws its four edges behind it. */
    private static void thrown(MagicMesh m, float t, float dur, float len, float p) {
        float k = clamp((t - 0.6f) / (dur - 0.6f)), x = mix(1.5f, len - 0.35f, k), s = 0.24f * p * smooth(0.45f + t / 1.5f); frame(m, 1.7f, 0, 0.85f, 0.55f, smooth(0.5f + t), 1 - smooth((t - 1.5f) / 2.5f)); turn(t * 0.9f, 0.955f * k, t * 1.3f);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.7f, y = sin(a) * s, z = cos(a) * s; wire(m, Math.max(1.2f, x - 2.4f * smooth(t / 2)), y * 0.3f, z * 0.3f, x, y, z, 0.012f, 320, LIGHT, 0.9f); }
        core(m, x, 0, 0, s * 0.6f, t, 0.9f); cube(m, x, 0, 0, s, s, s, 0.9f, 0, 1, 0, 0.012f, 1);
    }
    /** On the foe the cube unfolds: its panes fly apart and clap on the body from four sides, and from the heart the crack sigils run out over all of it, round to the back. A second small cube shuts round the grimoire beside them, cracks on its cover. While it holds the lines breathe; in the end they run back into the heart and go out. */
    private static void marked(MagicMesh m, float t, float dur, float p) {
        float clap = 4, out = ease(t / 2.2f), in = clamp((t - 2.2f) / 1.8f); in *= in;
        if (t < clap + 3) { float d = mix(mix(0.24f, 0.95f, out), 0.14f, in), w = mix(0.24f, 0.52f, out), h = mix(0.24f, 0.95f, out), left = 1 - smooth((t - clap) / 3); for (int i = 0; i < 4; i++) { float a = i * PI / 2, c = cos(a), s = sin(a), D = d + (i % 2 == 0 ? 0 : 0.40f * in), W = i % 2 == 0 ? w : mix(w, 0.16f, in), y = mix(0.1f, 0, in); sheet(m, c * D, y, s * D, -s * W, 0, c * W, 0, h, 0, left); } }
        float beat = Math.max(jolt(t, 0, 4), jolt(t, clap, 6));
        for (int s = -1; s <= 1; s += 2) core(m, 0.17f * s, 0.12f, 0, (0.09f + 0.20f * beat + 0.02f * sin(t * 0.9f)) * (1 - smooth((t - dur + 2) / 2)), t, 1); dashes(m, 0, 0.1f, 0, 1.25f, (t - clap) / 5, 10, 3);
        // the grimoire
        float bx = -0.15f, by = 0.42f, bz = -1.15f, shut = 9, cl = clamp((t - shut + 1) / 1.6f), s = 0.030f, q = smooth((t - 1) / 2) * (1 - smooth((t - dur + 5) / 4)); cl *= cl; if (q > 0.02f) { PaintFigure.rest(); float o = mix(0.35f + 0.1f * sin(t), 1.5f, cl); PaintFigure.bend(1, 0, o, 0); PaintFigure.bend(2, 0, -o, 0); BOOK.draw(m, bx, by, bz, 1.35f * s * q, -PI / 2, 0, -99, 99, 1, WHITE);
            float e = smooth((t - 5) / 3), h = mix(0.72f, 0.52f, cl); turn(0, 0, 0); cube(m, bx, by, bz, h * mix(1, 0.75f, cl), h, h * mix(1, 0.62f, cl), 0.8f * clamp((t - 7) / 2), 0.30f * cl, e, 1.1f * smooth((t - shut - 0.5f) / 5), 0.012f, q); dashes(m, bx, by, bz, 0.62f, (t - shut - 0.4f) / 5, 8, 8); }
        motes(m, 0, 0, 0, 0.7f, t - dur + 8, 8, 14);
    }
    /** One pane of the cube on its own: glass, edges and glow. */
    private static void sheet(MagicMesh m, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, float left) {
        pane(m, OWN, false, x, y, z, ax, ay, az, bx, by, bz, 514, 2, 252, 252, GLASS, mix(0.22f, 0.85f, smooth((len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - 1.5f) / 6)) * left); for (int s = -1; s <= 1; s += 2) { wire(m, x + ax * s - bx, y + ay * s - by, z + az * s - bz, x + ax * s + bx, y + ay * s + by, z + az * s + bz, 0.014f, 256, PALE, left); wire(m, x + bx * s - ax, y + by * s - ay, z + bz * s - az, x + bx * s + ax, y + by * s + ay, z + bz * s + az, 0.014f, 256, PALE, left); }
    }
    /** What a seal leaves: small square sparks that rise and go out. u = ticks since they came loose. */
    private static void motes(MagicMesh m, float x, float y, float z, float r, float u, float over, int n) { if (u <= 0 || u >= over) return; float k = u / over; for (int i = 0, c = m.some(n, 6); i < c; i++) { float a = i * 2.4f, q = r * (0.35f + 0.65f * rnd(i, 2)) * (1 + 0.5f * k); glint(m, x + cos(a) * q, y + (rnd(i, 3) - 0.5f) * 1.8f * r + 0.9f * k * rnd(i, 4), z + sin(a) * q, 0.11f * (1 - k) + 0.03f, a, i % 3 == 0 ? 640 : 512, true, PALE, 1 - k * k); } }

    // ------------------------------------------------------------------ Closing Gate
    /** The hands frame the way ahead and push: a pane of the cube as wide as the way flies down the line, its four edges stay behind it as long lines, the ground under it cracks. At the end it stops and folds: sides, roof and back clap shut round what it caught, the cube goes smoky, shrinks and is gone. */
    private static void gate(MagicMesh m, float t, float dur, float len, float p) {
        float g = -1.46f, h = 1.12f * p, hw = 1.15f * p, y = g + h, stop = len - 2.1f, fly = clamp((t - 0.8f) / 6.2f), x = mix(1.9f, stop, fly * fly * (1.6f - 0.6f * fly)), open = smooth(0.55f + t / 1.2f), left = 1; float at = 7, clap = 10.4f;
        frame(m, 1.75f, 0, 1.15f, 0.72f, open, 1 - smooth((t - 2) / 3));
        // the long edges and the way it has gone
        float tail = 1 - smooth((t - at) / 5), from = mix(1.9f, x, smooth((t - 4) / 6)); for (int i = 0; i < 4 && tail > 0; i++) wire(m, from, y + ((i & 1) == 0 ? -h : h), i < 2 ? -hw : hw, x, y + ((i & 1) == 0 ? -h : h), i < 2 ? -hw : hw, 0.014f, 256, LIGHT, 0.85f * tail);
        float gone = 1 - smooth((t - 13) / 7); for (int i = 0; i < 5; i++) { float c = 3.0f + (stop - 1.5f) * i / 4.6f, e = clamp((x - c + 1.2f) / 2.6f); if (e > 0) floor(m, c, g + 0.03f + 0.004f * i, (i % 2 == 0 ? 0.35f : -0.35f), 1.9f, e, 0.85f * gone); }
        if (t < at) { sheet(m, x, y, 0, 0, 0, hw * open, 0, h * open, 0, 1); if (fly > 0) for (int i = 0; i < 6; i++) { float a = i * 1.05f + 0.4f; wire(m, x - 0.8f - 1.6f * rnd(i, 2), y + sin(a) * h * 0.8f, cos(a) * hw * 0.8f, x - 0.2f, y + sin(a) * h * 0.8f, cos(a) * hw * 0.8f, 0.010f, 320, PALE, 0.8f); } return; }
        // it folds round what it caught: two sides and the roof on their hinges, the back hangs on the roof
        float d = hw, c = clamp((t - at) / 2), a = PI / 2 * (c * c * (3 - 2 * c)), b = PI / 2 * smooth((t - at - 1.2f) / 2), sh = smooth((t - dur + 7) / 6.5f), fog = 0.78f * smooth((t - clap) / 6); left = 1 - smooth((t - dur + 2.5f) / 2.5f);
        if (t < clap) { sheet(m, stop, y, 0, 0, 0, hw, 0, h, 0, 1); for (int s = -1; s <= 1; s += 2) { float ux = sin(a), uz = cos(a) * s; sheet(m, stop + ux * d, y, s * hw + uz * d, ux * d, 0, uz * d, 0, h, 0, 1); } float ux = sin(a), uy = cos(a); sheet(m, stop + ux * d, y + h + uy * d, 0, 0, 0, hw, ux * d, uy * d, 0, 1); float vx = sin(a + b), vy = cos(a + b); sheet(m, stop + ux * d * 2 + vx * h, y + h + uy * d * 2 + vy * h, 0, 0, 0, hw, vx * h, vy * h, 0, 1); }
        else { float j = 1 + 0.06f * jolt(t, clap, 5) * sin(t * 5), q = (1 - 0.9f * sh) * j; turn(sh * 1.6f, 0.955f * smooth((t - dur + 9) / 6), 0); cube(m, stop + d, y + 0.25f * sh, 0, d * q, h * q, hw * q, 0.95f, fog, 1, 1.05f * smooth((t - clap - 0.5f) / 5), 0.018f, left); core(m, stop + d, y + 0.25f * sh, 0, 0.7f * jolt(t, clap, 5) + 0.4f * sh, t, left); }
        dashes(m, stop + d, y, 0, 2.0f * p, (t - clap) / 6, 14, 5); if (left < 1) glint(m, stop + d, y + 0.25f, 0, 1.6f * p * left * sh, 0.4f, 640, true, WHITE, 1); motes(m, stop + d, y, 0, 1.1f, t - dur + 6, 6, 16);
    }

    // ------------------------------------------------------------------ Inverse Release
    /** Both palms forward, a ball of light between them; from it crack sigils run over the ground to every friend, and a ring of signs turns backwards and opens. */
    private static void opening(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 9), hit = 8; core(m, 0.95f, 1.22f, 0, 0.13f * smooth(t / 3) * (1 + 0.8f * jolt(t, hit, 5)) * (1 - smooth((t - 14) / 6)), t, 1);
        floor(m, 0, 0.05f, 0, r, ease((t - 1) / 7), left * (0.75f + 0.25f * jolt(t, hit, 6))); for (int i = 0; i < 3; i++) { float o = ease((t - 2 - 2 * i) / 9); ring(m, 0, 0.09f + 0.02f * i, 0, 1, 0, 0, 0, 0, 1, r * (0.16f + (0.18f + 0.27f * i) * o), 0.42f + 0.14f * i, 1 + i, (i % 2 == 0 ? -1 : 1) * (0.9f * o + 0.03f * t) , PALE, left * smooth((t - 1 - 2 * i) / 2)); }
    }
    /** Every friend stands shut in a smoky cube of their own. A core lights on the chest, crack sigils run over the body and from there over the panes; along its edges the cube springs open, the panes fold down like the sides of a box, crack to bits of light and rise. The sigils run back into the heart. */
    private static void freed(MagicMesh m, float t, float dur, float p) {
        if (len(m.eye(0), m.eye(1) - 0.6f, m.eye(2)) < 0.9f) return; float g = -1, open = 7.5f, h = 0.98f * p, H = 1.16f * p, y = g + 0.03f + H, fall = clamp((t - open) / 5), a = 1.52f * fall * fall, gone = smooth((t - open - 4) / 6), fog = 0.52f * (1 - smooth((t - 4) / 4)), crack = smooth((t - 3) / 4.5f), w = 0.018f;
        { for (int s = -1; s <= 1; s += 2) core(m, 0.17f * s, 0.12f, 0, (0.10f + 0.24f * jolt(t, open, 7)) * smooth(0.4f + t) * (1 - smooth((t - 21) / 4)), t, 1); }
        turn(0, 0, 0); if (t < open) { float j = 0.03f * smooth((t - 4) / 3) * sin(t * 9); cube(m, j, y, 0, h, H, h, 0.9f, fog, 1, crack, w, 1); }
        else if (gone < 1) { float left = 1 - gone; for (int k = 0; k < 4; k++) { float b = k * PI / 2, nx = cos(b), nz = sin(b), ux = nx * sin(a), uy = cos(a), uz = nz * sin(a), X = nx * h + ux * H, Y = g + 0.04f + uy * H, Z = nz * h + uz * H; sheet(m, X, Y, Z, -nz * h, 0, nx * h, ux * H, uy * H, uz * H, left); crackle(m, X, Y + 0.012f, Z, -nz * h, 0, nx * h, ux * H, uy * H, uz * H, 1, 0.72f, left); }
            float up = ease(fall) * 1.3f; sheet(m, 0, g + 2 * H + up, 0, h, 0, 0, 0, 0, h, left * (1 - fall * 0.6f)); crackle(m, 0, g + 2 * H + up, 0, h, 0, 0, 0, 0, h, 1, 0.72f, left * (1 - fall * 0.6f)); }
        float k = (t - open - 3.5f) / 10; if (k > 0 && k < 1) for (int i = 0, n = m.some(26, 12); i < n; i++) { float b = i * 2.4f, q = h + 2 * H * rnd(i, 1), sp = k * 7 + i, s = 0.10f * (1 - k) * (0.6f + rnd(i, 3)), c = cos(sp) * s, d = sin(sp) * s, X = cos(b) * q, Z = sin(b) * q, Y = g + 0.1f + 1.9f * ease(k) * (0.3f + rnd(i, 2)); pane(m, OWN, false, X, Y, Z, c, d, 0, -d * 0.6f, c * 0.6f, s * 0.7f, 560, 60, 60, 60, GLASS, 1); pane(m, OWN, true, X, Y, Z, c * 1.3f, d * 1.3f, 0, -d * 0.8f, c * 0.8f, s * 0.9f, 512, 256, 128, 128, LIGHT, 1); }
        dashes(m, 0, y, 0, h * 1.5f, (t - open) / 5, 12, 4);
    }

    // ------------------------------------------------------------------ Grand Seal of Ages
    static final float WIND = 210;
    /** A crush: a jerk that goes a little too far and settles. */
    private static float jerk(float u) { return u <= 0 ? 0 : 1 - (float) Math.exp(-0.75f * u) * cos(0.9f * u); }
    /** Ticks between two crushes; the snap; the small dark cube breaks. The cast ends 55 ticks after the release (SealCrushRules). */
    static final float GAP = 20, SNAP = WIND + 46, BREAK = SNAP + 5.2f;
    /** How big whoever is caught still is: 80, 60, 40 percent after the three crushes, a boss half as much less. The first cube closes to match. `t` from the start of the wind-up. */
    static float small(float t, boolean boss) { float u = t - WIND; return 1 - (boss ? 0.1f : 0.2f) * (jerk(u) + jerk(u - GAP) + jerk(u - 2 * GAP)); }
    /** How big the cubes are: 1, then .70, .45 and .24 of the start (a boss 1, .85, .72, .60, or it would not fit). */
    private static float cubes(float t, boolean boss) { float u = t - WIND, a = jerk(u), b = jerk(u - GAP), c = jerk(u - 2 * GAP); return boss ? 1 - 0.15f * a - 0.13f * b - 0.12f * c : 1 - 0.30f * a - 0.25f * b - 0.21f * c; }
    /** Height of the middle of the cubes over the ground: they stay down round the foe, who stands on the ground all the time. `h` = half the first cube. */
    static float middle(float t, float h, boolean boss) { return h * mix(1, 0.84f, clamp(jerk(t - WIND) * 0.4f + jerk(t - WIND - GAP) * 0.3f + jerk(t - WIND - 2 * GAP) * 0.3f)) * cubes(t, boss); }
    /** The three cubes, each at its own angle; every crush gives all of them a new twist. */
    private static void stand(int i, float t) { float b = GAP, u = t - WIND, c1 = jerk(u), c2 = jerk(u - b), c3 = jerk(u - 2 * b), w = 0.012f * Math.max(0, u); if (i == 0) turn(0.7f * c1 + 0.9f * c2 + 1.3f * c3 + w, 0.955f * (0.45f * c1 + 0.55f * c2), 0); else if (i == 1) turn(1.0f - 0.8f * c2 - 1.2f * c3 - w, 0.62f - 1.0f * c2, 0.5f); else turn(2.1f + 1.1f * c3 + w, -0.75f, -0.4f); }
    private static void ages(MagicMesh m, float t, float dur, float r) { grand(m, t * WIND / dur, r, 0); }      // a shorter wind-up, or a seal that turned to another foe, closes in the time that is left
    private static void shrink(MagicMesh m, float t, float dur, float r) { grand(m, WIND + t, r, -1); }
    /** Round whoever the caster faces: corners of light close in and draw a big cube, its walls fold up out of the ground and shut, cracks run in to it, a ring of signs opens, a chain winds round. Then three crushes: each jerks everything smaller and round, the first two put one more cube, ring and chain on at a new angle (never more than three of each). The last is the hardest: cubes, rings and chains clap together and snap; a small dark cube stands for a breath and breaks into light. `h0` = half the first cube in blocks; 10 more = a boss, who shrinks half as much. */
    private static void grand(MagicMesh m, float t, float h0, float g) {
        boolean boss = h0 >= 10; if (boss) h0 -= 10;
        float b = GAP, u = t - WIND, shut = 54, end = SNAP, last = jerk(u - 2 * b), pull = clamp((t - end + 2.2f) / 2.2f), s = cubes(t, boss) * (1 - 0.45f * pull * pull), h = h0 * s, y = g + middle(t, h0, boss) * (1 - 0.45f * pull * pull), line = 0.012f * h0 * (0.35f + 0.65f * s); boolean in = Math.abs(m.eye(0)) < h * 1.1f && Math.abs(m.eye(1) - y) < h * 1.1f && Math.abs(m.eye(2)) < h * 1.1f;
        float hit = Math.max(jolt(t, shut, 9), Math.max(jolt(u, 0, 8), Math.max(jolt(u, b, 8), 1.4f * jolt(u, 2 * b, 8))));
        // cracks run in from far round it
        float fl = 0.95f * smooth((t - shut + 4) / 30), off = 1 - smooth((u - 6) / 12); if (fl > 0) floor(m, 0, g + 0.04f, 0, h0 * 2.7f, -fl, (0.6f + 0.4f * Math.max(hit, 0.5f + 0.5f * sin(t * 0.16f))) * off);
        if (t < shut + 1) {                                                    // eight corners close in and draw the edges, then the walls fold up out of the ground, last the lid
            float fly = smooth((t + 1) / 15), wide = mix(1.75f, 1, fly) * h0, edge = smooth((t - 8) / 18); turn(0, 0, 0); cube(m, 0, g + wide, 0, wide, wide, wide, 0, 0, Math.max(0.16f, edge), 0, line, smooth((t + 1) / 3)); if (t < 30) for (int i = 0; i < 8; i++) glint(m, (i & 1) == 0 ? -wide : wide, g + ((i & 2) == 0 ? 0 : 2 * wide), (i & 4) == 0 ? -wide : wide, 0.16f * h0, 0, 640, true, PALE, 1 - smooth((t - 22) / 8));
            for (int k = 0; k < 5; k++) { float v = clamp((t - 28 - 3.5f * k) / 7), f = PI / 2 * v * v * (3 - 2 * v), a = k * PI / 2, c = cos(a), d = sin(a), lay = cos(f) * h0, up = sin(f) * h0; if (v <= 0) continue; if (k < 4) sheet(m, c * (h0 + lay), g + 0.02f + up, d * (h0 + lay), -d * h0, 0, c * h0, c * lay, up, d * lay, 1); else sheet(m, -h0 + up, g + 2 * h0 + lay, 0, 0, 0, h0, up, lay, 0, 1); } return;
        }
        float q = end - t;
        if (q > 0) {
            float fog = 0.10f * smooth((t - 120) / 80) + 0.06f * jerk(u) + 0.10f * jerk(u - b) + 0.30f * last, strain = 0.006f * h * smooth((t - 178) / 30) * sin(t * 7) * (u < 0 ? 1 : 0.5f);
            for (int i = 0; i < 3; i++) { float at = u - (i - 1) * b, on = i == 0 ? 1 : smooth((at + 0.5f) / 1.5f); if (on <= 0) continue; float o = i == 0 ? 1 : mix(2.3f, i == 1 ? 1.10f : 1.20f, jerk(at)), H = h * o; stand(i, t);
                cube(m, strain, y, 0, H, H, H, in ? 0.4f : i == 0 ? 0.85f - 0.22f * jerk(u) : 0.42f, in ? 0.05f : i == 0 ? fog : 0, 1, 0, line * (i == 0 ? 1.1f : 0.8f), on);
                float grow = i == 0 ? smooth((t - 118) / 44) : smooth((at - 1) / 5), loose = i == 0 ? 1 - 0.75f * smooth((t - 186) / 22) - 0.25f * jerk(u) : 1 - jerk(at - 5); if (grow > 0) chain(m, 0, y, 0, H * 1.04f, i, grow, loose, i == 0 ? 36 : 30, Math.max(hit, 0.6f * jolt(t, 162, 12)), g + 1.0f * small(t, boss) * (boss ? 2.6f : 1));
                float ro = i == 0 ? ease((t - 70) / 26) : jerk(at - 0.5f), lean = i == 0 ? 0.22f + 0.9f * jerk(u) : i == 1 ? -1.05f + 0.6f * jerk(u - b) : 1.35f, yaw = i * 1.05f + 0.5f * jerk(u - 2 * b), cl = cos(lean), sl = sin(lean), cy = cos(yaw), sy = sin(yaw), R = h * (i == 0 ? 1.85f - 0.25f * jerk(u) : i == 1 ? 1.85f : 2.10f) * mix(1.5f, 1, ro);
                if (ro > 0) ring(m, 0, y, 0, cl * cy, sl, cl * sy, -sy, 0, cy, R, h * 0.40f + 0.05f, 2, (i % 2 == 0 ? 1 : -1) * (0.018f * t + 0.8f * (jerk(u) + jerk(u - b) + jerk(u - 2 * b))) + i, PALE, smooth(ro * 1.5f)); }
            if (!in) for (int i = 0; i < 4; i++) { float at = i == 0 ? t - shut : u - (i - 1) * b; dashes(m, 0, y, 0, h * (i == 0 ? 1.6f : 2.2f), at / 7, i == 3 ? 16 : 12, 2 + i); }
        }
        // the snap and its flash, the quiet; then only a small dark cube, which breaks at the end of the cast
        float w = t - end, z = h0 * (boss ? 0.52f : 0.17f); y = g + z * 1.05f; if (w > -2) core(m, 0, w < 0 ? g + h0 * 0.3f : y, 0, h0 * (0.10f * clamp((w + 2) / 2) * (w < 0 ? 1 : 0) + 0.55f * jolt(w, 0, 3.4f)), t, 1);
        if (w >= 0) { float open = clamp((t - BREAK) / 3.6f); turn(0.5f + 0.05f * w, 0, 0); if (open <= 0) { cube(m, 0, y, 0, z, z, z, 0.12f, 0.35f, 1, smooth((w - 1.5f) / 3.4f), line, 1); for (int i = 0; i < 3; i++) for (int d = -1; d <= 1; d += 2) { int e = i * 3, j = (i + 1) % 3 * 3, n = (i + 2) % 3 * 3; float k = 0.97f * z; pane(m, MOON, false, A[e] * k * d, y + A[e + 1] * k * d, A[e + 2] * k * d, A[j] * k, A[j + 1] * k, A[j + 2] * k, A[n] * k, A[n + 1] * k, A[n + 2] * k, 409, 409, 2, 2, blend(0xFF20263A, 0xFF4A5470, 0.33f * i), 1); } glint(m, 0, y, 0, z * 3, 0, 512, false, GLOW, 0.35f); }
            else { float o = z + 0.9f * h0 * ease(open), k = z * (1 - 0.6f * open); for (int i = 0; i < 3 && open < 1; i++) for (int d = -1; d <= 1; d += 2) { int e = i * 3, j = (i + 1) % 3 * 3, n = (i + 2) % 3 * 3; if (i == 1 && d < 0) continue; sheet(m, A[e] * o * d, y + A[e + 1] * o * d + 0.3f * open, A[e + 2] * o * d, A[j] * k, A[j + 1] * k, A[j + 2] * k, A[n] * k, A[n + 1] * k, A[n + 2] * k, 1 - open * open); } core(m, 0, y, 0, h0 * 0.30f * (1 - open) * (1 - open), t, 1); motes(m, 0, y + 0.3f, 0, 0.45f * h0, t - BREAK, 3.8f, 22); } }
    }
    /** One point of a chain that winds as a spiral round the cube on the axes A: taut it lies on the panes and bends over the edges, loose it hangs round in a wide bow. */
    private static void way(float f, float h, int i, float loose) { float a = TAU * 1.3f * f + 0.4f, c = cos(a), s = sin(a), r = h * mix(1.10f * Math.min(1.30f, 1 / Math.max(Math.abs(c), Math.abs(s))), 1.95f, loose), w = h * (1.5f * f - 0.75f) * (1 + 0.3f * loose); int o = (i + 1) % 3 * 3, j = (i + 2) % 3 * 3, k = i * 3; for (int q = 0; q < 3; q++) { W[q] = A[j + q] * c * r + A[k + q] * s * r + A[o + q] * w; W[3 + q] = A[j + q] * c + A[k + q] * s; } }
    private static final float[] W = new float[6];
    /** Where a chain would hide the foe (`foe` = height of its middle) from the eye it is left open. The second and third have finer links. */
    private static void chain(MagicMesh m, float x, float y, float z, float h, int i, float grow, float loose, int n, float hot, float foe) {
        float ex = m.eye(0), ey = m.eye(1) - foe, ez = m.eye(2), far = len(ex, ey, ez), hole = Math.min(0.62f * h, 1.7f); ex /= far; ey /= far; ez /= far;
        float pitch = h * mix(11.4f, 15.6f, loose) / n; for (int q = 0; q < n * grow; q++) { float f = (q + 0.5f) / n; way(f + 0.012f, h, i, loose); float tx = W[0], ty = W[1], tz = W[2]; way(f - 0.012f, h, i, loose); tx -= W[0]; ty -= W[1]; tz -= W[2]; float l = len(tx, ty, tz); way(f, h, i, loose);
            float px = x + W[0], py = y + W[1] - foe, pz = z + W[2], on = px * ex + py * ey + pz * ez, side = len(px - ex * on, py - ey * on, pz - ez * on), k = on < 0 ? 1 : smooth((side - hole) / (0.35f * h)); if (k < 0.12f) continue; link(m, x + W[0], y + W[1], z + W[2], tx / l, ty / l, tz / l, W[3], W[4], W[5], q % 2 == 1, i < 2, 0.68f * pitch, 0.38f * pitch * k, 0.10f * pitch * k, clamp(0.75f * hot + 1 - Math.abs(f - grow) * 9 * (grow < 1 ? 1 : 99))); }
    }
    /** A solid link as in the approved Sealing Chains, bent from a square bar, with six corners; flat on the pane or on its edge. Twelve faces, six when it looks small. */
    private static final float[] LU = {1, 0.52f, -0.52f, -1, -0.52f, 0.52f}, LV = {0, 1, 1, 0, -1, -1}, NU = {1, 0.45f, -0.45f, -1, -0.45f, 0.45f}, NV = {0, 0.9f, 0.9f, 0, -0.9f, -0.9f}, E = new float[9];
    private static void link(MagicMesh m, float x, float y, float z, float tx, float ty, float tz, float nx, float ny, float nz, boolean edge, boolean fine, float half, float wide, float bar, float hot) {
        float d = nx * tx + ny * ty + nz * tz; nx -= tx * d; ny -= ty * d; nz -= tz * d; float l = len(nx, ny, nz); if (l < 1e-4f) return; nx /= l; ny /= l; nz /= l; float bx = ty * nz - tz * ny, by = tz * nx - tx * nz, bz = tx * ny - ty * nx;
        E[0] = tx; E[1] = ty; E[2] = tz; E[3] = edge ? nx : bx; E[4] = edge ? ny : by; E[5] = edge ? nz : bz; E[6] = edge ? -bx : nx; E[7] = edge ? -by : ny; E[8] = edge ? -bz : nz; fine &= half > 0.032f * len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z);
        for (int i = 0; i < 6; i++) { int j = (i + 1) % 6; float ou = NU[i] + NU[j], ov = NV[i] + NV[j], o = len(ou, ov, 0); ou /= o; ov /= o; float cu = (LU[i] + LU[j]) * 0.5f * half, cv = (LV[i] + LV[j]) * 0.5f * wide, ex = m.eye(0) - x - E[0] * cu - E[3] * cv, ey = m.eye(1) - y - E[1] * cu - E[4] * cv, ez = m.eye(2) - z - E[2] * cu - E[5] * cv; float so = (E[0] * ou + E[3] * ov) * ex + (E[1] * ou + E[4] * ov) * ey + (E[2] * ou + E[5] * ov) * ez >= 0 ? 1 : -1, sz = E[6] * ex + E[7] * ey + E[8] * ez >= 0 ? 1 : -1;
            for (int f = fine ? 0 : 1; f < 2; f++) { float up = f == 0 ? (E[1] * ou + E[4] * ov) * so : E[7] * sz, sd = f == 0 ? (E[0] * ou + E[3] * ov) * so : E[6] * sz; int c = blend(blend(IRON, STEEL, clamp(0.45f + 0.45f * up - 0.22f * sd)), PALE, clamp(hot * 0.8f + (f == 0 && so > 0 ? 0.16f : 0)));
                for (int k = 0; k < 4; k++) { int g = k < 2 ? i : j; float e = k % 2 == 0 ? -bar : bar, n = f == 0 ? so * bar : e, w = f == 0 ? e : sz * bar, a = LU[g] * half + NU[g] * n, v = LV[g] * wide + NV[g] * n; m.node(x + E[0] * a + E[3] * v + E[6] * w, y + E[1] * a + E[4] * v + E[7] * w, z + E[2] * a + E[5] * v + E[8] * w, 0.4f, 0.4f, c); } m.net(MOON, false, 2); } }
    }

    // ------------------------------------------------------------------ the cracks on a body (SealCracks draws them)
    /** The picture: middle (the heart) and half width of its field in the sheet, and how much of the sheet one block is. */
    static final float HEART = 0.25f, FIELD = 0.25f, BLOCK = 200f / 1024;

    /** How far from the heart the cracks reach, in blocks; a short seal draws them at once. */
    static float reach(float age, int ticks) {
        float out = ticks < 30 ? smooth((age - 0.3f) / 5) : smooth((age - 7) / 8);
        return 1.35f * out * (1 - smooth((age - ticks + 9) / 7));
    }

    /**
     * The piece of one side that lies within {@code reach} of the heart, into {@code o}: how far along its width and its height it starts and ends (0..1), then its place in the sheet (u, u, v, v).
     * {@code a0}, {@code a1}, {@code b0}, {@code b1}: where the side lies across and down from the heart, in blocks. False = the cracks have not come so far.
     */
    static boolean piece(float a0, float a1, float b0, float b1, float reach, float[] o) {
        float r = Math.min(reach, FIELD / BLOCK);
        cut(a0, a1, r, o, 0); cut(b0, b1, r, o, 2);
        for (int i = 0; i < 4; i++) o[4 + i] = HEART + BLOCK * (i < 2 ? a0 + (a1 - a0) * o[i] : b0 + (b1 - b0) * o[i]);
        return o[0] < o[1] && o[2] < o[3];
    }
    private static void cut(float from, float to, float r, float[] o, int at) {
        float k0 = clamp((-r - from) / (to - from)), k1 = clamp((r - from) / (to - from));
        o[at] = Math.min(k0, k1); o[at + 1] = Math.max(k0, k1);
    }
}
