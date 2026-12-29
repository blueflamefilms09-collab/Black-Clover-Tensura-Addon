package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** What Curse Magic is drawn with: a handwriting nobody can read, burnt into whatever it touches. Dark wine in the middle, a dirty yellow line where it is still eating, grey when it is done; and the bruise round it. */
final class CurseInk {
    private CurseInk() {}
    static final int CHAR = 0xFF1C080C, WINE = 0xFF560F20, PLUM = 0xFF5B3744, OCHRE = 0xFF96792A, YELLOW = 0xFFD2B24A, PALE = 0xFFF1E6B0, GREY = 0xFF8F887C, ASH = 0xFFBDB5A4, SALLOW = 0xFFB9A77C, STRAW = 0xFF93853F;
    static final float TAU = 6.2832f;
    /** Everything is worked out with the feet at 0; the middle of a cast lies 1.5 higher, so there all points go down by that much. */
    static float DROP;
    static void n(MagicMesh m, float x, float y, float z, int c) { m.node(x, y + DROP, z, .5f, .5f, c); }
    static float ex(MagicMesh m) { return m.eye(0); } static float ey(MagicMesh m) { return m.eye(1) - DROP; } static float ez(MagicMesh m) { return m.eye(2); }
    static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }

    /** Nine signs of our own, made of open bows, waves, chevrons and drops only: strokes as x, y pairs (x -.5 to .5, y 0 to 1, tails hang below). They belong to no alphabet. No stroke may cross or meet another one: so no cross, no hooked cross, no rune, no star, no sickle can come out. */
    static final float[][][] ABC = {
        {{-.42f, .5f, -.18f, .92f, .18f, .92f, .44f, .54f}, {.42f, .2f, .16f, -.18f, -.18f, -.18f, -.42f, .16f}, {-.06f, .52f, .06f, .22f}},
        {{.12f, 1.02f, -.12f, .74f, .12f, .42f, -.12f, .1f, .1f, -.22f}, {-.42f, .44f, -.4f, .18f}, {.42f, .8f, .4f, .54f}},
        {{-.44f, 1, -.02f, .62f, .42f, .98f}, {-.3f, .46f, 0, .14f, .32f, .44f}, {-.02f, -.02f, .02f, -.24f}},
        {{-.46f, .4f, -.24f, .9f, .22f, .92f, .46f, .44f}, {-.24f, .3f, 0, .58f, .24f, .3f}, {-.24f, .04f, -.2f, -.2f}, {.24f, .04f, .22f, -.2f}},
        {{-.46f, .36f, -.22f, .3f}, {-.36f, .82f, -.16f, .52f}, {.02f, 1.02f, 0, .62f}, {.38f, .8f, .18f, .5f}, {.48f, .34f, .24f, .28f}, {-.32f, -.02f, .02f, -.2f, .34f, -.04f}},
        {{-.46f, 1, -.16f, .72f, .2f, .74f, .46f, 1}, {-.3f, .4f, -.26f, .1f}, {0, .44f, .02f, .14f}, {.32f, .42f, .28f, .12f}, {-.14f, -.02f, -.12f, -.24f}, {.18f, -.02f, .16f, -.24f}},
        {{-.22f, .98f, -.46f, .42f, -.22f, -.16f}, {.22f, -.16f, .46f, .4f, .22f, .98f}, {-.02f, .82f, .02f, .52f}, {.02f, .24f, -.02f, -.06f}},
        {{-.46f, .74f, -.16f, .98f, .14f, .76f, .46f, .98f}, {.46f, .04f, .16f, -.18f, -.14f, .04f, -.46f, -.18f}, {-.12f, .48f, .12f, .4f}},
        {{-.46f, 1, -.2f, .42f, -.46f, -.16f}, {-.08f, .8f, .12f, .42f, -.08f, .06f}, {.28f, .62f, .42f, .42f, .28f, .24f}}};
    /** The page the next letters are written on: a point, the way of the line, up, and out of the page. */
    static float ox, oy, oz, ux, uy, uz, vx, vy, vz, nx, ny, nz;
    static void page(float x, float y, float z, float a, float b, float c, float d, float e, float f) { ox = x; oy = y; oz = z; ux = a; uy = b; uz = c; vx = d; vy = e; vz = f; nx = uy * vz - uz * vy; ny = uz * vx - ux * vz; nz = ux * vy - uy * vx; }
    /** The skin of one part of a body: face 0 front, 1 back, 2 right, 3 left; a across -.5 to .5, b down 0 to 1. */
    static void skin(CurseBody.Man b, int part, int face, float a, float d, float lift) {
        float[] P = b.at[part], D = b.down[part], S = b.side[part], Z = b.size[part]; float fx = S[1] * D[2] - S[2] * D[1], fy = S[2] * D[0] - S[0] * D[2], fz = S[0] * D[1] - S[1] * D[0], g = face == 0 || face == 2 ? 1 : -1, w, out; float qx, qy, qz, rx, ry, rz;
        if (face < 2) { qx = fx * g; qy = fy * g; qz = fz * g; out = Z[2] * .5f; w = Z[0]; rx = -S[0] * g; ry = -S[1] * g; rz = -S[2] * g; } else { qx = S[0] * g; qy = S[1] * g; qz = S[2] * g; out = Z[0] * .5f; w = Z[2]; rx = fx * g; ry = fy * g; rz = fz * g; }
        out += lift; page(P[0] + D[0] * d * Z[1] + qx * out + rx * a * w, P[1] + D[1] * d * Z[1] + qy * out + ry * a * w, P[2] + D[2] * d * Z[1] + qz * out + rz * a * w, rx, ry, rz, -D[0], -D[1], -D[2]);
    }
    private static final float[] W = new float[16]; private static int w;
    /** One stroke on the page: it bites in thick and runs out dry. grow 0..1; thick in letters. */
    static void stroke(MagicMesh m, float[] p, float s, float thick, float grow, float lift, int argb, int seed, float edge) {
        int k = p.length / 2; if (grow <= .02f) return; float end = grow * (k - 1);
        for (int i = 0; i < k; i++) { float g = Math.min(i, end); int a = Math.min(k - 2, (int) g); float f = g - a, x = mix(p[a * 2], p[a * 2 + 2], f), y = mix(p[a * 2 + 1], p[a * 2 + 3], f), dx = p[a * 2 + 2] - p[a * 2], dy = p[a * 2 + 3] - p[a * 2 + 1], l = Math.max(.01f, len(dx, dy, 0)), h = thick * (i == 0 ? .75f : i == k - 1 ? .10f : 1.15f - .45f * i / (k - 1)) * (.75f + .5f * rnd(seed + i, 31)) + edge * (i == k - 1 ? .3f : 1); dx = dx / l * h; dy = dy / l * h;
            for (int j = -1; j <= 1; j += 2) { float X = (x - dy * j) * s + (edge > 0 ? -.35f * edge * s : 0), Y = (y + dx * j) * s + (edge > 0 ? .55f * edge * s : 0); n(m, ox + ux * X + vx * Y + nx * lift, oy + uy * X + vy * Y + ny * lift, oz + uz * X + vz * Y + nz * lift, argb); }
            if (i >= end) break; }
        m.net(SOFT, false, 2);
    }
    /** A letter burnt in: grow = how much of it is written, heat 1 = it is just eating in, 0 = cold and grey. two = with its edge. */
    /** (with several of these spells about, only every fifth letter keeps its gold rim) */
    static void letter(MagicMesh m, int which, float s, float grow, float heat, boolean two) {
        float[][] L = ABC[Math.floorMod(which * 7 + which / 9, 9)]; int k = L.length; if (which % 5 != 0 && m.some(100, 0) < 75) two = false; for (int o = two ? 0 : 1; o < 2; o++) for (int i = 0; i < k; i++) { float g = clamp(grow * k - i); if (g > 0) stroke(m, L[i], s, .085f, g, o * .004f, o == 0 ? heat > .5f ? blend(OCHRE, PALE, heat * 2 - 1) : blend(GREY, OCHRE, heat * 2) : blend(CHAR, WINE, .25f + .75f * heat), which * 5 + i, o == 0 ? .055f : 0); }
    }
    /** A bruise on the page: three torn blots in each other, yellow, plum, wine. r in blocks. */
    static void bruise(MagicMesh m, float r, float tall, int seed, float lift, int last) { for (int o = 0; o < last; o++) { int k = 9; float R = r * (o == 0 ? 1 : o == 1 ? .74f : .42f); int c = o == 0 ? OCHRE : o == 1 ? PLUM : WINE; for (int i = 0; i <= k; i++) { float a = TAU * i / k, q = R * (.62f + .55f * rnd(i % k + o * 3, seed)), X = cos(a) * q, Y = sin(a) * q * tall, L = lift + o * .002f; n(m, ox + nx * L, oy + ny * L, oz + nz * L, c); n(m, ox + ux * X + vx * Y + nx * L, oy + uy * X + vy * Y + ny * L, oz + uz * X + vz * Y + nz * L, c); } m.net(SOFT, false, 2); } }

    /** A long line that always shows its flat side; points first, then hard(). */
    private static final float[] D = new float[24 * 4]; private static final int[] DC = new int[24]; private static int dots;
    static void pt(float x, float y, float z, float half, int c) { D[dots * 4] = x; D[dots * 4 + 1] = y; D[dots * 4 + 2] = z; D[dots * 4 + 3] = half; DC[dots++] = c; }
    static void hard(MagicMesh m) {
        for (int i = 0; i < dots; i++) { int a = Math.max(0, i - 1) * 4, b = Math.min(dots - 1, i + 1) * 4, c = i * 4; float tx = D[b] - D[a], ty = D[b + 1] - D[a + 1], tz = D[b + 2] - D[a + 2], x = ex(m) - D[c], y = ey(m) - D[c + 1], z = ez(m) - D[c + 2], X = ty * z - tz * y, Y = tz * x - tx * z, Z = tx * y - ty * x, l = D[c + 3] / Math.max(1e-4f, len(X, Y, Z)); n(m, D[c] - X * l, D[c + 1] - Y * l, D[c + 2] - Z * l, DC[i]); n(m, D[c] + X * l, D[c + 1] + Y * l, D[c + 2] + Z * l, DC[i]); }
        m.net(SOFT, false, 2); dots = 0;
    }
    /** A scab: a small torn piece of written skin, falling and turning. */
    static void scab(MagicMesh m, float x, float y, float z, float s, float a, int i) {
        float ca = cos(a) * s, sa = sin(a) * s, cb = cos(a * .63f + i), sb = sin(a * .63f + i); int c = i % 3 == 0 ? SALLOW : i % 3 == 1 ? WINE : GREY; float k = .55f + .45f * Math.abs(cb); c = blend(0xFF000000, c, k);
        n(m, x - ca, y - sa * sb, z - sa * cb, c); n(m, x + sa * .7f, y - ca * sb * .7f + cb * s * .5f, z - ca * cb * .7f, c); n(m, x - sa * .5f, y - cb * s * .6f, z + ca * cb * .6f, c); n(m, x + ca * 1.1f, y + sa * sb, z + sa * cb, c); m.net(SOFT, false, 2);
    }
    /** The ground itself changes its colour: squares of the grass picture, a sixteenth or two wide, laid on the block's own grid. k 0 = the middle of the bruise, 1 = its last sick straw. */
    static void pixel(MagicMesh m, float x, float z, float g, float k, int id, float h) { ground(m, x, z, g, k < .36f ? rnd(id, 57) < .5f ? WINE : 0xFF34121A : k < .62f ? rnd(id, 57) < .5f ? 0xFF523440 : 0xFF3E2B2E : k < .84f ? rnd(id, 57) < .5f ? 0xFF63552A : 0xFF7A6A30 : rnd(id, 57) < .5f ? 0xFF6E7A36 : 0xFF5C7030, id, h); }
    static void ground(MagicMesh m, float x, float z, float g, int c, int id, float h) {
        float X = (float) Math.floor(x / .125f) * .125f, Z = (float) Math.floor(z / .125f) * .125f, y = .008f + h + .0006f * (id % 17);
        n(m, X, y, Z, c); n(m, X + g, y, Z, c); n(m, X, y, Z + g, c); n(m, X + g, y, Z + g, c); m.net(SOFT, false, 2);
    }
    /** A crumb: a small square that looks at you, the way the game throws its own. */
    static void bit(MagicMesh m, float x, float y, float z, float s, int c) { float a = ex(m) - x, b = ez(m) - z, l = Math.max(.01f, len(a, 0, b)), X = b / l * s, Z = -a / l * s; n(m, x - X, y - s, z - Z, c); n(m, x + X, y - s, z + Z, c); n(m, x - X, y + s, z - Z, c); n(m, x + X, y + s, z + Z, c); m.net(SOFT, false, 2); }
    static void smoke(MagicMesh m, float x, float y, float z, float s, float turn, float k, int c) { if (k > 0 && k < 1) m.sprite(CLOUD, false, x, y + DROP, z, s, turn, alpha(c, .5f * sin(3.1416f * k))); }
    /** A torn flat rag of fume, clearly see-through: it lies almost level, one long side a little higher. Sick yellow-grey on the high side, violet underneath. (x, y, z) its middle, a the way it goes, l and w in blocks, bend = how far it curves, tilt = how much higher the one side is. */
    static void wisp(MagicMesh m, float x, float y, float z, float a, float l, float w, float bend, float tilt, float k, int high, int low, int seed) {
        if (k <= .02f) return; final int K = 6; float X = x - cos(a) * l * .5f, Z = z - sin(a) * l * .5f, h = a - bend * .5f;
        for (int i = 0; i <= K; i++) { float f = i / (float) K, b = h + bend * f, W = w * (.45f + .75f * rnd(seed + i, 71)) * (float) Math.sqrt(sin(3.1416f * (.06f + .88f * f))), end = smooth(f * 3.2f) * smooth((1 - f) * 2.6f), ca = cos(b), sa = sin(b);
            for (int j = 0; j < 4; j++) { float q = j / 1.5f - 1, s = q * W * (.7f + .6f * rnd(seed + i * 5 + j, 72)); n(m, X - sa * s, Math.max(.03f, y + tilt * q * (.6f + .8f * rnd(seed + i, 73)) + .05f * sin(f * 7 + seed)), Z + ca * s, alpha(blend(low, high, clamp(.66f + .75f * q + .5f * (rnd(seed + i * 3 + j, 74) - .5f))), k * end * (j == 0 || j == 3 ? 0 : .75f + .5f * rnd(seed + i * 7 + j, 75)))); }
            X += ca * l / K; Z += sa * l / K; }
        m.net(SOFT, false, 3);
    }
    /** Colour runs out of a body: grey pixels in its own grid come over the skin, from one height outwards. No wound, no blood; it is only faded. */
    static void faded(MagicMesh m, CurseBody.Man b, float reach, float fromY, float left, int salt) {
        if (b.none) return;
        for (int part = 0; part < 6; part++) for (int face = 0; face < 4; face++) { float[] Z = b.size[part]; float wide = face < 2 ? Z[0] : Z[2]; int cols = Math.max(1, Math.round(wide / .165f)), rows = Math.round(Z[1] / .165f);
            for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) { int id = part * 91 + face * 37 + r * 11 + c + salt; if (rnd(id, 80) > .84f || rnd(id, 81) > left) continue; skin(b, part, face, (c + .5f) / cols - .5f, (r + .5f) / rows, .006f); if (reach < Math.abs(oy - fromY) + (face == 0 ? 0 : .3f) + .35f * rnd(id, 82)) continue;
                float w = wide / cols * .5f, h = Z[1] / rows * .5f; int g = rnd(id, 83) < .4f ? GREY : rnd(id, 83) < .75f ? 0xFF7B766C : ASH; for (int k = 0; k < 4; k++) { float X = (k & 1) == 0 ? -w : w, Y = k < 2 ? -h : h; n(m, ox + ux * X + vx * Y, oy + uy * X + vy * Y, oz + uz * X + vz * Y, g); } m.net(SOFT, false, 2); } }
    }
}
