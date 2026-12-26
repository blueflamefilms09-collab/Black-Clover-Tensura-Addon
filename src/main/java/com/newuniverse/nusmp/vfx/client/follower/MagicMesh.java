package com.newuniverse.nusmp.vfx.client.follower;

/**
 * Flowing magic: see-through textured faces laid over the solid shapes of {@link FollowerFxMesh}. Four shapes make everything: a sprite, a ribbon, a turned body (beam, cone, shell, shock wave) and a flat sign.
 * The picture in a texture is a height map; the alpha of a corner says how much of it is still there, so edges burn away instead of ending in a straight line (shaders/core/follower_magic.fsh).
 * Same frame as the solids: the caster at 0,0,0 looking along +z. No allocation per frame, no Minecraft class is named (tests and tools/followers/film run it). Render thread only.
 */
public final class MagicMesh {
    public static final int MAX_QUADS = 2600;
    /** The pictures, textures/particle/magic_*.png. {@link #SOFT} is the plain round light and is not burnt away; {@link #MOON} and {@link #MOON_FACE} are firm surfaces ({@link #firm}): drawn first and hide what is behind them. */
    public static final int FLAME = 0, STREAK = 1, RIBBON = 2, SMOKE = 3, LICK = 4, SPARK = 5, SOFT = 6, SIGN_SUN = 7, SIGN_DRAGON = 8, SIGN_TREE = 9, SIGN_SKY = 10, SIGN_LOTUS = 11, CRACK = 12, LEAF = 13, MOON = 14, MOON_FACE = 15;
    public static final String[] NAMES = {"magic_flame", "magic_streak", "magic_ribbon", "magic_smoke", "magic_lick", "magic_spark", "glow_soft", "magic_sign_sun", "magic_sign_dragon", "magic_sign_tree", "magic_sign_sky", "magic_sign_lotus", "magic_crack", "magic_leaf", "magic_moon", "magic_moon_face"};
    /** How a turned body is lit: evenly, brightest where it faces you (a beam), only along its outline (a bubble, a hologram), or by the lamp of {@link #lamp}. */
    public static final int EVEN = 0, CORE = 1, RIM = 2, LAMP = 3;
    /** The firm pictures: drawn first, without light, and they hide what is behind them. */
    public static boolean firm(int tex) { return tex == MOON || tex == MOON_FACE; }
    private static final int POINTS = 65;
    private static final float TAU = (float) (Math.PI * 2);

    public final float[] pos = new float[MAX_QUADS * 12], uv = new float[MAX_QUADS * 8];
    public final int[] col = new int[MAX_QUADS * 4];
    public final byte[] tex = new byte[MAX_QUADS];
    public final boolean[] add = new boolean[MAX_QUADS];
    private int count;
    /** Where the entities of the cast stand (x, y, z each): foes, or allies of a healing move. -1 of them: a picture without a game, the move uses its own examples. */
    public final float[] place = new float[FollowerFxMesh.MARKS * 3];
    public int places = -1;

    private float ex, ey, ez, rx, ry, rz, ux, uy, uz, fade, detail;
    private float target, rigid, dist, rise;
    /** The points of the next ribbon (x, y, z, half width, colour), or the rings of the next turned body (how far along its axis, radius, colour). */
    private final float[] px = new float[POINTS], py = new float[POINTS], pz = new float[POINTS], pw = new float[POINTS];
    private final int[] pc = new int[POINTS];
    private int points, shadow;
    private float lampX, lampY, lampZ, lampEdge;
    private final float[] row = new float[4 * 2 * POINTS];
    private final float[] ring = new float[4 * 1200];
    private final int[] ringCol = new int[1200];
    private final float[] fr = new float[9], w = new float[12];

    public int quads() { return count; }

    /** The eye and the directions of the screen in the caster's frame. {@code detail} 1 near, less far away. */
    public MagicMesh begin(float eyeX, float eyeY, float eyeZ, float rightX, float rightY, float rightZ, float upX, float upY, float upZ, float fade, float detail) {
        ex = eyeX; ey = eyeY; ez = eyeZ; rx = rightX; ry = rightY; rz = rightZ; ux = upX; uy = upY; uz = upZ;
        this.fade = clamp(fade); this.detail = clamp(detail);
        count = points = 0;
        target = 0;
        return this;
    }

    /** Stretches the picture's distance to the real one, as {@link FollowerFxMesh} does with the solids. */
    public void reach(float target, float rigid, float dist, float rise) { this.target = target; this.rigid = rigid; this.dist = dist; this.rise = rise; }

    /** Fewer pieces far away, never under {@code least}. */
    public int some(int n, int least) { return Math.max(least, Math.round(n * detail)); }

    // ------------------------------------------------------------------ shapes
    /** A picture that always faces you. */
    public void sprite(int t, boolean light, float x, float y, float z, float half, float turn, int argb) {
        if (half <= 0.004f || argb >>> 24 < 3) return;
        float c = cos(turn) * half, s = sin(turn) * half;
        float ax = rx * c + ux * s, ay = ry * c + uy * s, az = rz * c + uz * s, bx = ux * c - rx * s, by = uy * c - ry * s, bz = uz * c - rz * s;
        warp(x, y, z);
        x = w[0]; y = w[1]; z = w[2];
        raw(t, light, x - ax - bx, y - ay - by, z - az - bz, x + ax - bx, y + ay - by, z + az - bz, x + ax + bx, y + ay + by, z + az + bz, x - ax + bx, y - ay + by, z - az + bz, 0, 1, 1, 1, 1, 0, 0, 0, argb, argb, argb, argb);
    }

    /** A flame, a spark or a drop drawn out along a direction, still facing you. */
    public void streak(int t, boolean light, float x, float y, float z, float dx, float dy, float dz, float half, int tail, int head) {
        point(x, y, z, half, tail);
        point(x + dx, y + dy, z + dz, half, head);
        ribbon(t, light, 1f, 0f);
    }

    public void point(float x, float y, float z, float half, int argb) {
        if (points >= POINTS) return;
        px[points] = x; py[points] = y; pz[points] = z; pw[points] = half; pc[points++] = argb;
    }

    /** A band through the points given, turned to you all along; the picture runs {@code repeat} times over it and slides by {@code scroll}. */
    public void ribbon(int t, boolean light, float repeat, float scroll) { band(t, light, repeat, scroll, 0, 0, 0, false); }

    /** The same band, but standing in the world: its width lies along the direction given (petals, wings, leaves). */
    public void blade(int t, boolean light, float repeat, float scroll, float sx, float sy, float sz) { band(t, light, repeat, scroll, sx, sy, sz, true); }

    private void band(int t, boolean light, float repeat, float scroll, float sx, float sy, float sz, boolean fixed) {
        int n = points;
        points = 0;
        if (n < 2) return;
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1);
            float dx = px[b] - px[a], dy = py[b] - py[a], dz = pz[b] - pz[a], x = sx, y = sy, z = sz;
            if (!fixed) {
                float vx = ex - px[i], vy = ey - py[i], vz = ez - pz[i];
                x = dy * vz - dz * vy; y = dz * vx - dx * vz; z = dx * vy - dy * vx;
            }
            float l = Math.max(1e-5f, len(x, y, z)), k = pw[i] / l;
            put(row, i * 8, px[i] - x * k, py[i] - y * k, pz[i] - z * k);
            put(row, i * 8 + 4, px[i] + x * k, py[i] + y * k, pz[i] + z * k);
        }
        for (int i = 0; i + 1 < n; i++) {
            float v0 = scroll + repeat * i / (n - 1), v1 = scroll + repeat * (i + 1) / (n - 1);
            int p = i * 8, q = p + 8;
            quad(t, light, row, p, row, p + 4, row, q + 4, row, q, 0, v0, 1, v0, 1, v1, 0, v1, pc[i], pc[i], pc[i + 1], pc[i + 1]);
        }
    }

    public void ring(float along, float radius, int argb) { point(along, radius, 0, 0, argb); }

    /**
     * A body turned round an axis through the rings given: a beam, a cone of fire, a bubble, a shock wave. The picture goes {@code around} times round it and {@code repeat} times along it,
     * slides by {@code scroll} and leans by {@code lean} turns (so it winds).
     */
    public void turned(int t, boolean light, float x, float y, float z, float nx, float ny, float nz, int sides, float around, float repeat, float scroll, float spin, float lean, int look) {
        int n = points;
        points = 0;
        if (n < 2) return;
        frame(nx, ny, nz);
        int s = sides <= 6 ? sides : Math.max(6, Math.round(sides * (0.5f + 0.5f * detail)));
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1);
            float da = px[b] - px[a], dr = py[b] - py[a], l = Math.max(1e-5f, (float) Math.sqrt(da * da + dr * dr)), out = da / l, up = -dr / l;
            for (int k = 0; k <= s; k++) {
                float g = TAU * k / s, c = cos(g), d = sin(g), ox = fr[3] * c + fr[6] * d, oy = fr[4] * c + fr[7] * d, oz = fr[5] * c + fr[8] * d;
                float X = x + fr[0] * px[i] + ox * py[i], Y = y + fr[1] * px[i] + oy * py[i], Z = z + fr[2] * px[i] + oz * py[i];
                int o = i * (s + 1) + k;
                if (o * 4 + 3 >= ring.length) return;
                put(ring, o * 4, X, Y, Z);
                float seen = 1f;
                if (look == CORE || look == RIM) {
                    float vx = ex - X, vy = ey - Y, vz = ez - Z, f = Math.abs((ox * out + fr[0] * up) * vx + (oy * out + fr[1] * up) * vy + (oz * out + fr[2] * up) * vz) / Math.max(1e-4f, len(vx, vy, vz));
                    seen = look == CORE ? Math.min(1f, f * 1.25f) : (1f - f) * (1f - f) * 0.92f + 0.08f;
                }
                if (look == LAMP) ringCol[o] = blend(shadow, pc[i], ((ox * out + fr[0] * up) * lampX + (oy * out + fr[1] * up) * lampY + (oz * out + fr[2] * up) * lampZ - lampEdge) * 5f + 0.5f);
                else ringCol[o] = alpha(pc[i], seen);
            }
        }
        for (int i = 0; i + 1 < n; i++) {
            float v0 = scroll + repeat * i / (n - 1), v1 = scroll + repeat * (i + 1) / (n - 1), l0 = spin + lean * i / (n - 1), l1 = spin + lean * (i + 1) / (n - 1);
            for (int k = 0; k < s; k++) {
                int p = i * (s + 1) + k, q = p + s + 1;
                if ((ringCol[p] >>> 24) + (ringCol[p + 1] >>> 24) + (ringCol[q] >>> 24) + (ringCol[q + 1] >>> 24) < 6) continue;
                float u0 = around * k / s, u1 = around * (k + 1) / s;
                quad(t, light, ring, p * 4, ring, p * 4 + 4, ring, q * 4 + 4, ring, q * 4, u0 + l0, v0, u1 + l0, v0, u1 + l1, v1, u0 + l1, v1, ringCol[p], ringCol[p + 1], ringCol[q + 1], ringCol[q]);
            }
        }
    }

    /** A whole picture lying flat across a direction: a rune circle, a crack in the ground. */
    public void sign(int t, boolean light, float x, float y, float z, float nx, float ny, float nz, float half, float turn, int argb) {
        if (half <= 0.01f || argb >>> 24 < 3) return;
        frame(nx, ny, nz);
        for (int k = 0; k < 4; k++) {
            float g = turn + TAU * (k + 0.5f) / 4, c = cos(g) * half * 1.41421f, d = sin(g) * half * 1.41421f;
            put(row, k * 4, x + fr[3] * c + fr[6] * d, y + fr[4] * c + fr[7] * d, z + fr[5] * c + fr[8] * d);
        }
        quad(t, light, row, 0, row, 4, row, 8, row, 12, 0, 0, 1, 0, 1, 1, 0, 1, argb, argb, argb, argb);
    }

    private final float[] net = new float[4 * 640], netUv = new float[2 * 640];
    private final int[] netCol = new int[640];
    private int nodes;

    /** One knot of the next net, row by row. */
    public void node(float x, float y, float z, float u, float v, int argb) {
        if (nodes >= netCol.length) return;
        put(net, nodes * 4, x, y, z);
        netUv[nodes * 2] = u; netUv[nodes * 2 + 1] = v; netCol[nodes++] = argb;
    }

    /** A free surface through the knots given, {@code across} of them in every row: a curtain, the lit part of a moon, a shadow on the ground. */
    public void net(int t, boolean light, int across) {
        int n = nodes / across;
        nodes = 0;
        for (int i = 0; i + 1 < n; i++) for (int k = 0; k + 1 < across; k++) {
            int a = i * across + k, b = a + 1, c = b + across, d = a + across;
            if ((netCol[a] >>> 24) + (netCol[b] >>> 24) + (netCol[c] >>> 24) + (netCol[d] >>> 24) < 6) continue;
            quad(t, light, net, a * 4, net, b * 4, net, c * 4, net, d * 4, netUv[a * 2], netUv[a * 2 + 1], netUv[b * 2], netUv[b * 2 + 1], netUv[c * 2], netUv[c * 2 + 1], netUv[d * 2], netUv[d * 2 + 1], netCol[a], netCol[b], netCol[c], netCol[d]);
        }
    }

    /** How you see a place: the direction from it to your eye (0-2), your right (3-5, always level) and up (6-8) there, and how far off you are (9). */
    public void facing(float x, float y, float z, float[] out) {
        float dx = ex - x, dy = ey - y, dz = ez - z, l = Math.max(1e-3f, len(dx, dy, dz)), h = (float) Math.sqrt(dx * dx + dz * dz);
        dx /= l; dy /= l; dz /= l;
        float ax = h < 1e-3f ? 1 : dz * l / h, az = h < 1e-3f ? 0 : -dx * l / h;
        out[0] = dx; out[1] = dy; out[2] = dz; out[3] = ax; out[4] = 0; out[5] = az;
        out[6] = dy * az; out[7] = dz * ax - dx * az; out[8] = -dy * ax; out[9] = l;
    }

    // ------------------------------------------------------------------ ready-made parts
    /** A bubble with a glowing outline. */
    public void shell(int t, boolean light, float x, float y, float z, float r, float spin, int argb, int look) {
        for (int i = 0; i <= 8; i++) { float g = (float) Math.PI * i / 8; ring(-cos(g) * r, Math.max(0.001f, sin(g) * r), argb); }
        turned(t, light, x, y, z, 0, 1, 0, 14, 2, 1.5f, spin * 0.5f, spin, 0, look);
    }

    /** A plain round ball standing upright (poles up and down). With {@link #MOON} it is firm and hides what is behind it: moons, black suns, seeds. */
    public void globe(int tex, boolean light, float x, float y, float z, float r, float spin, int argb, int look) {
        for (int i = 0; i <= 5; i++) { float g = 3.1416f * i / 5; ring(-cos(g) * r, Math.max(0.001f, sin(g) * r), argb); }
        turned(tex, light, x, y, z, 0, 1, 0, light ? 10 : 12, 2, 1, 0, spin, 0, look);
    }

    /** The light for {@link #LAMP}: where it comes from, where its edge lies (-1 all lit .. 1 all dark) and the colour of the dark side. */
    public void lamp(float x, float y, float z, float edge, int dark) { float l = Math.max(1e-5f, len(x, y, z)); lampX = x / l; lampY = y / l; lampZ = z / l; lampEdge = edge; shadow = dark; }

    /** A see-through crystal: four or five long faces, brightest along its edges, from a foot to a point. */
    public void shard(float x, float y, float z, float dx, float dy, float dz, float half, float turn, int argb) {
        float l = len(dx, dy, dz);
        for (int k = 0; k < 2; k++) {
            ring(0, half * 0.55f, alpha(argb, k == 0 ? 0.75f : 0.35f)); ring(l * 0.3f, half, argb); ring(l * 0.72f, half * 0.72f, argb); ring(l, 0.002f, alpha(blend(argb, 0xFFFFFFFF, 0.5f), 1));
            turned(k == 0 ? STREAK : FLAME, k == 1, x, y, z, dx, dy, dz, 5, 1, 0.8f, turn * 0.37f, turn, 0.1f, k == 0 ? EVEN : RIM);
        }
    }

    /** A wave running outward in the plane across a direction; {@code open} 0..1 from birth to gone. */
    public void wave(float x, float y, float z, float nx, float ny, float nz, float r, float open, int argb) {
        float o = 1 - (1 - open) * (1 - open), out = r * o, in = out * (0.45f + 0.5f * open);
        ring(0, in, alpha(argb, 0));
        ring(0.05f * r, in + (out - in) * 0.6f, alpha(argb, 1 - open * open));
        ring(0, out, alpha(argb, 0.15f * (1 - open)));
        turned(FLAME, true, x, y, z, nx, ny, nz, 22, 5, 0.6f, -open * 0.7f, 0, 0, EVEN);
    }

    /** Soft light: a tight white-hot spot in a wide coloured one. */
    public void light(float x, float y, float z, float r, int argb, float strength) {
        sprite(SOFT, true, x, y, z, r, 0, alpha(argb, 0.45f * strength));
        sprite(SOFT, true, x, y, z, r * 0.45f, 0, alpha(blend(argb, 0xFFFFFFFF, 0.6f), 0.9f * strength));
    }

    /** Soft light behind a firm body: pushed away from the eye by {@code back}, so the body never cuts it in half. */
    public void halo(float x, float y, float z, float back, float half, int argb) {
        float dx = x - ex, dy = y - ey, dz = z - ez, l = Math.max(0.01f, len(dx, dy, dz)), k = back / l;
        sprite(SOFT, true, x + dx * k, y + dy * k, z + dz * k, half * (1 + k), 0, argb);
    }

    // ------------------------------------------------------------------ numbers
    public static float clamp(float x) { return Math.max(0f, Math.min(1f, x)); }
    public static float smooth(float x) { x = clamp(x); return x * x * (3 - 2 * x); }
    public static float ease(float x) { x = 1 - clamp(x); return 1 - x * x * x; }
    /** Up and down again between two moments, with soft ends. */
    public static float span(float t, float from, float full, float until, float gone) { return smooth((t - from) / Math.max(0.01f, full - from)) * (1 - smooth((t - until) / Math.max(0.01f, gone - until))); }
    public static float rnd(int n, int salt) { float x = (float) Math.sin(n * 12.9898 + salt * 78.233) * 43758.547f; return x - (float) Math.floor(x); }
    public static float frac(float x) { return x - (float) Math.floor(x); }
    public static float sin(float x) { return (float) Math.sin(x); }
    public static float cos(float x) { return (float) Math.cos(x); }
    public static float mix(float a, float b, float k) { return a + (b - a) * k; }
    public static int alpha(int argb, float k) { return Math.max(0, Math.min(255, (int) ((argb >>> 24) * k))) << 24 | argb & 0xFFFFFF; }
    public static int blend(int a, int b, float k) {
        int out = 0;
        for (int s = 24; s >= 0; s -= 8) { int x = a >>> s & 255; out |= (int) (x + ((b >>> s & 255) - x) * clamp(k)) << s; }
        return out;
    }

    // ------------------------------------------------------------------ inside
    private void frame(float x, float y, float z) {
        float l = Math.max(1e-6f, len(x, y, z));
        x /= l; y /= l; z /= l;
        float ax = z, ay = 0, az = -x;
        if (Math.abs(y) > 0.95f) { ax = 1; ay = -x / y; az = 0; }
        l = len(ax, ay, az);
        ax /= l; ay /= l; az /= l;
        fr[0] = x; fr[1] = y; fr[2] = z; fr[3] = ax; fr[4] = ay; fr[5] = az;
        fr[6] = y * az - z * ay; fr[7] = z * ax - x * az; fr[8] = x * ay - y * ax;
    }

    private void warp(float x, float y, float z) {
        w[0] = x; w[1] = y; w[2] = z;
        if (z <= 0f) return;
        if (target > 0f) {
            float room = Math.max(target - rigid, 1.6f);
            w[1] = y + rise * clamp(z / room);
            w[2] = z + (dist - target) * clamp((z - 1f) / (room - 1f));
        } else if (rise != 0f) w[1] = y + rise * z / Math.max(1f, dist);
    }

    private void put(float[] to, int at, float x, float y, float z) { warp(x, y, z); to[at] = w[0]; to[at + 1] = w[1]; to[at + 2] = w[2]; }

    private void quad(int t, boolean light, float[] a, int i, float[] b, int j, float[] c, int k, float[] d, int l, float u0, float v0, float u1, float v1, float u2, float v2, float u3, float v3, int c0, int c1, int c2, int c3) {
        raw(t, light, a[i], a[i + 1], a[i + 2], b[j], b[j + 1], b[j + 2], c[k], c[k + 1], c[k + 2], d[l], d[l + 1], d[l + 2], u0, v0, u1, v1, u2, v2, u3, v3, c0, c1, c2, c3);
    }

    private void raw(int t, boolean light, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3,
                     float u0, float v0, float u1, float v1, float u2, float v2, float u3, float v3, int c0, int c1, int c2, int c3) {
        if (count >= MAX_QUADS) return;
        int p = count * 12, q = count * 8, c = count * 4;
        pos[p] = x0; pos[p + 1] = y0; pos[p + 2] = z0; pos[p + 3] = x1; pos[p + 4] = y1; pos[p + 5] = z1; pos[p + 6] = x2; pos[p + 7] = y2; pos[p + 8] = z2; pos[p + 9] = x3; pos[p + 10] = y3; pos[p + 11] = z3;
        uv[q] = u0; uv[q + 1] = v0; uv[q + 2] = u1; uv[q + 3] = v1; uv[q + 4] = u2; uv[q + 5] = v2; uv[q + 6] = u3; uv[q + 7] = v3;
        col[c] = alpha(c0, fade); col[c + 1] = alpha(c1, fade); col[c + 2] = alpha(c2, fade); col[c + 3] = alpha(c3, fade);
        tex[count] = (byte) t; add[count++] = light;
    }

    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
}
