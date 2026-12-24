package com.newuniverse.nusmp.grimoire;

/**
 * What one clover grimoire is made of on one frame, as plain vertices: the boards, the pages that are turning, the spell circle that stands round the open book and the magic's own signs drifting up past it. The game
 * and the preview tool draw exactly this. Nothing is allocated per frame; one instance per thread. Worst case per open book: {@link #MAX_QUADS} quads. Pure: no game classes.
 */
public final class CloverDraw {
    /** What a vertex belongs to: the solid book, the lights cut from the same picture, the soft halo with its own picture. */
    public enum Layer { BOOK, LIGHT, HALO }

    @FunctionalInterface
    public interface Sink {
        /** Four calls make a quad. {@code alpha} is 1 for the book. */
        void vertex(Layer layer, float x, float y, float z, float u, float v, float nx, float ny, float nz, float alpha);
    }

    public static final int MAX_QUADS = 700, MOTES = 18, MOTES_SELF = 6, RING = 10;
    public static final float RADIUS = 13.4f, RADIUS_SELF = 11.2f, HALO = 1.2f;

    private final CloverPose.Turn turn = new CloverPose.Turn(), tmp = new CloverPose.Turn();
    private final float[] leaf = new float[4 * (CloverPose.SEGMENTS + 1)], p = new float[2];

    /** The closed book of an item. */
    public static void closed(Sink out, CloverMesh mesh, String body, String emblem) {
        CloverPose.Turn still = new CloverPose.Turn();
        part(out, mesh.part(body + ".closed"), still, 1, 0);
        emblem(out, mesh, body, emblem, still);
    }

    /** The book at any opening (0 closed as the item, 1 open, a little more on the way). */
    public void book(Sink out, CloverMesh mesh, String body, String emblem, float open) {
        CloverMesh.Body b = mesh.body(body);
        part(out, mesh.part(body + ".left"), CloverPose.half(turn, tmp, b, true, open), 1, 0);
        emblem(out, mesh, body, emblem, turn);
        part(out, mesh.part(body + ".right"), CloverPose.half(turn, tmp, b, false, open), 1, 0);
        part(out, mesh.part(body + ".spine"), CloverPose.spine(turn, tmp, b, open), CloverPose.press(b, open), 0);
    }

    private static void emblem(Sink out, CloverMesh mesh, String body, String emblem, CloverPose.Turn t) {
        CloverMesh.Body b = mesh.body(body);
        part(out, mesh.part("emblem." + emblem), t, 1, 8 + b.gap() + b.board() - .02f);
    }

    private static void part(Sink out, float[] q, CloverPose.Turn t, float press, float lift) {
        for (int i = 0; i < q.length; i += CloverMesh.STRIDE) {
            float nx = t.c * q[i + 20] + t.s * q[i + 22], nz = t.c * q[i + 22] - t.s * q[i + 20], ny = q[i + 21];
            for (int k = i; k < i + 20; k += 5) {
                float x = q[k], z = 8 + (q[k + 2] + lift - 8) * press;
                out.vertex(Layer.BOOK, t.x(x, z), q[k + 1], t.z(x, z), q[k + 3], q[k + 4], nx, ny, nz, 1);
            }
        }
    }

    /** One turning page, {@code t} 0 .. 1 from the reader's right to the left. */
    public void leaf(Sink out, CloverMesh.Body b, float open, float t) {
        if (t <= 0 || t >= 1) return;
        CloverPose.leaf(leaf, tmp, b, open, t);
        float y0 = 8 - b.hh() + .5f, y1 = 8 + b.hh() - .5f;
        int n = CloverPose.SEGMENTS;
        for (int face = 0; face < 2; face++) {
            int[] r = face == 0 ? CloverPainter.PAGE_R : CloverPainter.PAGE_L;
            for (int j = 0; j < n; j++) {
                int i = 2 * (j + face * (n + 1));
                float x0 = leaf[i], z0 = leaf[i + 1], x1 = leaf[i + 2], z1 = leaf[i + 3], l = (float) Math.sqrt((x1 - x0) * (x1 - x0) + (z1 - z0) * (z1 - z0)) + 1e-6f;
                float side = face == 0 ? 1 : -1, nx = side * (z1 - z0) / l, nz = -side * (x1 - x0) / l;
                nx = -nx * .6f; nz = -nz * .6f;                                                     // paper looks up into the light, like the pages of the mesh
                float a = j / (float) n, c = (j + 1) / (float) n, u0 = u(r, face == 0 ? a : 1 - a), u1 = u(r, face == 0 ? c : 1 - c), v0 = v(r, 0), v1 = v(r, 1);
                out.vertex(Layer.BOOK, x0, y0, z0, u0, v0, nx, .8f, nz, 1); out.vertex(Layer.BOOK, x1, y0, z1, u1, v0, nx, .8f, nz, 1);
                out.vertex(Layer.BOOK, x1, y1, z1, u1, v1, nx, .8f, nz, 1); out.vertex(Layer.BOOK, x0, y1, z0, u0, v1, nx, .8f, nz, 1);
            }
        }
    }

    /**
     * The spell circle: a ring bent like the open book, standing between the pages and the boards, so it shows round the book from both sides and hides neither.
     * @param spin degrees, {@code radius} model units; the halo is the same shape, softer and wider
     */
    public void circle(Sink out, Layer layer, CloverMesh.Body b, float open, float radius, float inner, float spin, float alpha) {
        if (alpha <= .01f || radius < .1f) return;
        for (int side = 0; side < 2; side++) for (int k = 0; k < RING; k++) {
            double a0 = -Math.PI / 2 + Math.PI * k / RING, a1 = -Math.PI / 2 + Math.PI * (k + 1) / RING;
            ring(out, layer, b, open, side == 0, radius, a0, 1, spin, alpha); ring(out, layer, b, open, side == 0, radius, a1, 1, spin, alpha);
            ring(out, layer, b, open, side == 0, radius, a1, inner, spin, alpha); ring(out, layer, b, open, side == 0, radius, a0, inner, spin, alpha);
        }
    }

    private void ring(Sink out, Layer layer, CloverMesh.Body b, float open, boolean front, float radius, double a, float k, float spin, float alpha) {
        float r = (float) Math.cos(a) * k, y = (float) Math.sin(a) * k;
        CloverPose.behind(p, tmp, b, open, front, r * radius);
        double s = Math.toRadians(spin), x = front ? -r : r, c = Math.cos(s), n = Math.sin(s);
        float u = (float) (x * c - y * n) * .49f + .5f, v = (float) (x * n + y * c) * .49f + .5f;
        out.vertex(layer, p[0], 8 + y * radius, p[1], layer == Layer.HALO ? u : u(CloverPainter.CIRCLE, u), layer == Layer.HALO ? 1 - v : v(CloverPainter.CIRCLE, v), 0, 1, 0, alpha);
    }

    /** The whole circle flat over the pages, its middle sign too: the flash of a cast. */
    public void flash(Sink out, float size, float spin, float alpha) {
        if (alpha <= .01f) return;
        double s = Math.toRadians(spin);
        float c = (float) Math.cos(s) * size, n = (float) Math.sin(s) * size;
        for (int k = 0; k < 4; k++) {
            float x = k == 0 || k == 3 ? -1 : 1, y = k < 2 ? -1 : 1;
            out.vertex(Layer.LIGHT, 8 + x * c - y * n, 8 + x * n + y * c, 3.4f, u(CloverPainter.CIRCLE, x < 0 ? 1 : 0), v(CloverPainter.CIRCLE, y < 0 ? 0 : 1), 0, 1, 0, alpha);
        }
    }

    /** The magic's own signs rising round the book, always behind its pages, so the reader's text stays clear. {@code time} in ticks; {@code gather} 0 .. 1 how much of them is there. */
    public void motes(Sink out, int seed, int count, float time, float gather) {
        if (gather <= .01f) return;
        for (int i = 0; i < count; i++) {
            float h = rnd(seed, i), speed = .012f + .008f * rnd(seed, i + 50), t = h + time * speed, u = t - (float) Math.floor(t);
            float a = 6.283f * rnd(seed, i + 100) + time * .03f + u * 1.5f, r = (6 + 6.5f * rnd(seed, i + 150)) * (.62f + .5f * u);
            float z = (.75f + .85f * rnd(seed, i + 200)) * (float) Math.sin(Math.PI * u) * gather, x = 8 + r * (float) Math.cos(a), y = -1 + 20 * u, w = 9 + r * .7f * Math.abs((float) Math.sin(a)), roll = (rnd(seed, i + 250) - .5f) * time * .09f + 6 * h;
            float c = (float) Math.cos(roll) * z, n = (float) Math.sin(roll) * z, cx = i % 2 == 0 ? .92f : .38f, cz = i % 2 == 0 ? .38f : -.92f;      // two ways of facing, so some are always seen
            for (int k = 0; k < 4; k++) {
                float sx = k == 0 || k == 3 ? -1 : 1, sy = k < 2 ? -1 : 1, px = sx * c - sy * n, py = sx * n + sy * c;
                out.vertex(Layer.LIGHT, x + px * cx, y + py, w + px * cz, u(CloverPainter.MOTE, sx < 0 ? 0 : 1), v(CloverPainter.MOTE, sy < 0 ? 0 : 1), 0, 1, 0, .85f * gather);
            }
        }
    }

    private static float rnd(int seed, int i) {
        int h = (seed ^ i * 0x9E3779B1) * 0x85EBCA77;
        h = (h ^ h >>> 13) * 0xC2B2AE3D;
        return ((h ^ h >>> 16) & 0xFFFF) / 65536f;
    }

    private static float u(int[] r, float u) { return (r[0] + .5f + u * (r[2] - 1)) / CloverPainter.W; }

    /** {@code v} counts upwards. */
    private static float v(int[] r, float v) { return (r[1] + .5f + (1 - v) * (r[3] - 1)) / CloverPainter.H; }
}
