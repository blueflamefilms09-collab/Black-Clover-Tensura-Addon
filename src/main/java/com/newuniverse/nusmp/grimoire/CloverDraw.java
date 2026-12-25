package com.newuniverse.nusmp.grimoire;

import com.newuniverse.nusmp.relics.ExSingularity;

/**
 * What one clover grimoire is made of on one frame, as plain vertices: the boards, the pages that are turning, the spell circle that stands round the open book and the magic's own signs drifting up past it. The game
 * and the preview tool draw exactly this. Nothing is allocated per frame; one instance per thread. Worst case per open book: {@link #MAX_QUADS} quads. Pure: no game classes.
 */
public final class CloverDraw {
    /** What a vertex belongs to: the solid book, the lights cut from the same picture, the soft halo with its own picture, the circling stars, the dark (the halo's picture in black). */
    public enum Layer { BOOK, LIGHT, HALO, STAR, SMOKE, EMBER }

    @FunctionalInterface
    public interface Sink {
        /** Four calls make a quad. {@code alpha} is 1 for the book. */
        void vertex(Layer layer, float x, float y, float z, float u, float v, float nx, float ny, float nz, float alpha);
    }

    public static final int MAX_QUADS = 730, RING = 10, STARS = 8, FAINT_STARS = 3, PUFFS = 14, TONES = 3, GLOW = 20;
    public static final float RADIUS = 13.4f, RADIUS_SELF = 11.2f, HALO = 1.2f;

    private final CloverPose.Turn turn = new CloverPose.Turn(), tmp = new CloverPose.Turn();
    private final float[] leaf = new float[4 * (CloverPose.SEGMENTS + 1)], p = new float[2], star = new float[4];

    /** How far the metal of a redrawn cover stands up from its leather, and in how many layers that is drawn. */
    static final float RAISED = .26f;
    static final int LAYERS = 4;

    /** Which book: its shape, its leaves with their place on the cover and their size, and whether the metal is raised. */
    public record Front(String body, String emblem, float dx, float dy, float size, boolean raised) {
        public Front(String body, String emblem) { this(body, emblem, 0, 0, 1, false); }

        /** For a slot, some 48 dots wide: a raised line would be thinner than a dot, and nobody could count the leaves if they were not bigger. */
        public Front slot() { return new Front(body, emblem, dx, dy, size * 1.5f, false); }
    }

    /** The closed book of an item. */
    public static void closed(Sink out, CloverMesh mesh, Front f) {
        CloverPose.Turn still = new CloverPose.Turn();
        part(out, mesh.part(f.body + ".closed"), still, 1, 0);
        emblem(out, mesh, f, still);
        raised(out, mesh, f, still, true); raised(out, mesh, f, still, false);
    }

    /** The book at any opening (0 closed as the item, 1 open, a little more on the way). */
    public void book(Sink out, CloverMesh mesh, Front f, float open) {
        CloverMesh.Body b = mesh.body(f.body);
        part(out, mesh.part(f.body + ".left"), CloverPose.half(turn, tmp, b, true, open), 1, 0);
        emblem(out, mesh, f, turn);
        raised(out, mesh, f, turn, true);
        part(out, mesh.part(f.body + ".right"), CloverPose.half(turn, tmp, b, false, open), 1, 0);
        raised(out, mesh, f, turn, false);
        part(out, mesh.part(f.body + ".spine"), CloverPose.spine(turn, tmp, b, open), CloverPose.press(b, open), 0);
    }

    private static void emblem(Sink out, CloverMesh mesh, Front f, CloverPose.Turn t) {
        if (f.size <= 0) return;
        CloverMesh.Body b = mesh.body(f.body);
        float[] q = mesh.part("emblem." + f.emblem);
        float lift = 8 + b.gap() + b.board() - .02f;
        for (int i = 0; i < q.length; i += CloverMesh.STRIDE) {
            float nx = t.c * q[i + 20] + t.s * q[i + 22], nz = t.c * q[i + 22] - t.s * q[i + 20];
            for (int k = i; k < i + 20; k += 5) {
                float x = 8 + f.dx + (q[k] - 8) * f.size, z = lift + q[k + 2] + (f.raised && q[k + 2] > .03f ? RAISED : 0);      // over the metal it may lie on
                out.vertex(Layer.BOOK, t.x(x, z), 8 + f.dy + (q[k + 1] - 8) * f.size, t.z(x, z), q[k + 3], q[k + 4], nx, q[i + 21], nz, 1);
            }
        }
    }

    /** The metal of one cover, cut out of the picture and laid over the leather a few times, the lower ones in shade: chains, bands and vines stand up from the book. */
    private static void raised(Sink out, CloverMesh mesh, Front f, CloverPose.Turn t, boolean front) {
        if (!f.raised) return;
        CloverMesh.Body b = mesh.body(f.body);
        int[] r = front ? CloverPainter.RAISED_FRONT : CloverPainter.RAISED_BACK;
        float side = front ? 1 : -1, face = b.gap() + b.board();
        for (int l = 1; l <= LAYERS; l++) {
            float z = 8 + side * (face + RAISED * l / LAYERS);
            boolean top = l == LAYERS;
            float nx = top ? t.s * side : 0, ny = top ? 0 : -1, nz = top ? t.c * side : 0;
            for (int k = 0; k < 4; k++) {
                boolean right = (k == 1 || k == 2) == front, up = k > 1;
                float x = 8 + (right ? b.hw() : -b.hw());
                out.vertex(Layer.BOOK, t.x(x, z), 8 + (up ? b.hh() : -b.hh()), t.z(x, z), u(r, right == front ? 1 : 0), v(r, up ? 1 : 0), nx, ny, nz, 1);
            }
        }
    }

    /**
     * The light of the magic on a book's outline: a band that is brightest at the rim and gone {@code wide} further out, behind the book: {@code away} is the side of the closed book the viewer does not see (1 front, -1 back). {@link #GLOW} quads; {@code open} 0 = the closed book.
     */
    public void glow(Sink out, CloverMesh.Body b, float open, int away, float wide, float alpha) {
        if (alpha <= .01f) return;
        boolean flat = open <= .02f;
        float w = (flat ? b.hw() : 2 * b.hw() * .97f) - .3f, h = b.hh() - .3f, mid = flat ? 8 - .2f : 8;
        int n = GLOW, side = n / 4;
        for (int i = 0; i < n; i++) for (int k = 0; k < 4; k++) {
            int j = i + (k == 1 || k == 2 ? 1 : 0);
            boolean far = k > 1;
            int q = j / side % 4, c = j % side;                                     // each corner is a fan, the last step runs along the side to the next one
            double a = Math.PI / 2 * (q + c / (double) (side - 1));
            float sx = q == 0 || q == 3 ? 1 : -1, sy = q < 2 ? 1 : -1, d = far ? wide : 0;
            float x = mid + sx * w + (float) Math.cos(a) * d, y = 8 + sy * h + (float) Math.sin(a) * d, z = 8 + away * (b.gap() + b.board());
            if (!flat) { CloverPose.behind(p, tmp, b, open, x < 8, Math.abs(x - 8)); z = p[1]; }
            out.vertex(Layer.EMBER, x, y, z, .5f, .5f, 0, 1, 0, far ? 0 : alpha);
        }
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
     * The spell circle of the sigil magics: a flat ring that stands behind the open book. The halo (every book) is a soft glow bent like the book, between its pages and its boards, so it hides neither.
     * @param spin degrees, {@code radius} model units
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
        if (layer == Layer.LIGHT) { p[0] = 8 + (float) x * radius; p[1] = 12.6f; }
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

    /**
     * A place in the air round the book, never over it: on its outline (as wide as the open book for {@code k} 1, the closed one for .6), pushed {@code gap} outwards.
     * Leaves x and y in {@link #p}.
     */
    private void around(float a, float k, float gap) {
        float c = (float) Math.cos(a), n = (float) Math.sin(a), w = 10.8f * k, h = 8, to = 1 / Math.max(Math.abs(c) / w, Math.abs(n) / h);
        p[0] = 8 + c * (to + gap); p[1] = 8 + n * (to + gap);
    }

    /**
     * The stars that circle a book, twinkling like the shards round Shishou's blade ({@link ExSingularity#shard}). They come in {@link #TONES} tones of the magic's colour, one call each.
     * @param k how wide they circle (1 = the open book)
     */
    public void stars(Sink out, int count, int tone, int seed, float time, float k, float alpha) { stars(out, count, tone, seed, time, k, alpha, 1, .35f, 1, 2); }

    /** {@code big} = the size of a star, {@code low} = how much of it is left at its dimmest, {@code part} = the size of this card within the star, {@code planes} 1 or 2 cards. */
    private void stars(Sink out, int count, int tone, int seed, float time, float k, float alpha, float big, float low, float part, int planes) {
        if (alpha <= .01f) return;
        for (int i = tone; i < count; i += TONES) {
            ExSingularity.shard(i, count, (time + (seed & 1023)) * .6f, 1, star);
            float h = big * (.7f + 1.2f * star[3]) * (.6f + .4f * k);
            around((float) Math.atan2(star[2], star[0]), k, h + 3 * star[1]);
            h *= part;
            float w = h * .8f;
            for (int plane = 0; plane < planes; plane++) card(out, Layer.STAR, p[0], p[1], 9, plane == 0 ? w : 0, plane == 0 ? 0 : w, h, alpha * (low + (1 - low) * star[3]));
        }
    }

    /** The same stars bright enough for daylight (the redrawn grimoires): bigger, never dim, one call per layer: 0 a soft glow (the cloud picture), 1 the star, 2 its white heart. */
    public void brightStars(Sink out, int layer, int count, int tone, int seed, float time, float k, float alpha) {
        stars(out, count, tone, seed, time, k, layer == 0 ? alpha * .5f : alpha, 1.5f, .6f, layer == 0 ? .8f : layer == 1 ? 1 : .6f, layer == 0 ? 1 : 2);
    }

    /**
     * The dark round a devil's book: a wreath of soft black puffs that stands in the plane of the book, so it only shows past its outline, and thins out upwards and outwards.
     * {@code k} as for the stars; {@code embers} = only the few that glow.
     */
    public void smoke(Sink out, CloverMesh.Body b, float open, int count, int seed, float time, float k, float alpha, boolean embers) {
        if (alpha <= .01f) return;
        for (int i = embers ? 1 : 0; i < count; i += embers ? 4 : 1) {
            float t = rnd(seed, i + 300) + time * (.004f + .002f * rnd(seed, i + 320)), u = t - (float) Math.floor(t), a = 6.283f * (i + .4f * rnd(seed, i + 340)) / count + time * .005f;
            float h = (4.4f + 3.6f * u) * (.4f + .6f * k) * (embers ? .6f : 1), fade = alpha * (float) Math.sin(Math.PI * u) * (embers ? .5f : .85f);
            around(a, k, .12f * h + 1.2f * u);
            float x = p[0], y = p[1] + (p[1] > 8 ? 1.6f * u : 0), z = 8;
            if (k >= 1) { CloverPose.behind(p, tmp, b, open, x < 8, Math.abs(x - 8)); z = p[1]; }
            card(out, embers ? Layer.EMBER : Layer.SMOKE, x, y, z, h, 0, h, fade);
        }
    }

    private static void card(Sink out, Layer layer, float x, float y, float z, float ax, float az, float h, float alpha) {
        out.vertex(layer, x - ax, y - h, z - az, 0, 1, 0, 1, 0, alpha); out.vertex(layer, x + ax, y - h, z + az, 1, 1, 0, 1, 0, alpha);
        out.vertex(layer, x + ax, y + h, z + az, 1, 0, 0, 1, 0, alpha); out.vertex(layer, x - ax, y + h, z - az, 0, 0, 0, 1, 0, alpha);
    }

    private static float rnd(int seed, int i) {
        int h = (seed ^ i * 0x9E3779B1) * 0x85EBCA77;
        h = (h ^ h >>> 13) * 0xC2B2AE3D;
        return ((h ^ h >>> 16) & 0xFFFF) / 65536f;
    }

    private static float u(int[] r, float u) { return (r[0] + .5f + u * (r[2] - 1)) / CloverPainter.W; }

    /** {@code v} counts upwards. */
    private static float v(int[] r, float v) { return (r[1] + .5f + (1 - v) * (r[3] - 1)) / CloverPainter.TALL; }
}
