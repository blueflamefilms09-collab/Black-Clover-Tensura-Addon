package com.newuniverse.nusmp.grimoire;

/**
 * Paints the one picture a clover grimoire is drawn with: the book's own colours (leather, metal, emblem, glow, from {@link BookLook}) laid into the design sheet of its magic. Grain, stains, stamped relief,
 * worn rims and paper are arithmetic, so one 5 KB sheet serves every cover, fusion and owner. Pure: ints in, ints out (ARGB); the client uploads the result once per look.
 */
public final class CloverPainter {
    private CloverPainter() {}

    public static final int W = 256, H = 448;
    /** Regions x, y, w, h; the same numbers as in grimoire_designs.py and grimoire_clover.py. */
    static final int[] FRONT = {0, 0, 128, 160}, BACK = {128, 0, 128, 160}, PAGE_L = {0, 160, 96, 128}, PAGE_R = {96, 160, 96, 128}, SPINE = {192, 160, 40, 160},
            EDGE = {232, 160, 24, 48}, METAL = {232, 208, 24, 32}, EMBLEM = {232, 240, 24, 32}, PLAIN = {232, 272, 24, 48}, CIRCLE = {0, 320, 128, 128}, MOTE = {128, 320, 24, 24};

    /** How a leather is made: strength of the stains, strength of the grain, size of the big and the small stains. */
    private record Leather(float stain, float grain, int big, int small) {}

    private static Leather leather(String kind) {
        return switch (kind) {
            case "scorched" -> new Leather(.46f, .10f, 22, 6);
            case "stone" -> new Leather(.30f, .16f, 12, 4);
            case "silk" -> new Leather(.10f, .03f, 24, 9);
            case "frost" -> new Leather(.20f, .05f, 16, 5);
            case "metal" -> new Leather(.14f, .03f, 26, 8);
            case "cloud" -> new Leather(.50f, .03f, 30, 13);
            case "night" -> new Leather(.36f, .06f, 24, 8);
            case "moss" -> new Leather(.36f, .08f, 18, 6);
            case "blotch" -> new Leather(.24f, .05f, 17, 9);
            case "hide" -> new Leather(.32f, .12f, 11, 3);
            case "shell" -> new Leather(.40f, .07f, 14, 5);
            case "ruin" -> new Leather(.75f, .14f, 20, 7);
            default -> new Leather(.22f, .07f, 20, 7);                 // calf
        };
    }

    /**
     * @param a     the design sheet: {@link #W} x {@link #H} levels (0 nothing, 1 engraving or ink, 2 ruling, 3 sunk)
     * @param b     the second parent's sheet of a fused book, or null: it takes the lower right half of the covers and the right page
     */
    public static int[] paint(byte[] a, byte[] b, BookLook look, CloverDesign design, CloverDesign second) {
        int[] out = new int[W * H];
        int seed = design.name().hashCode();
        String[] parents = b == null ? null : FusionDesign.parents(look.fusion());
        int coverA = parents == null ? look.coverColor() : shift(BookPalette.cover(parents[0]), look, parents), coverB = parents == null ? coverA : shift(BookPalette.cover(parents[1]), look, parents);
        boolean ruin = design.leather().equals("ruin");
        cover(out, a, b, FRONT, look, design, second, coverA, coverB, seed);
        cover(out, a, b, BACK, look, design, second, coverB, coverA, seed + 1);
        cover(out, a, null, SPINE, look, design, null, parents == null ? coverA : BookPalette.mix(coverA, coverB, .5f), coverA, seed + 2);
        boolean dark = ruin || look.emblem().equals("FIVE_LEAF") || look.emblem().equals("BLACK_MAGIC");
        page(out, a, PAGE_L, look, coverA, dark, seed + 3);
        page(out, b == null ? a : b, PAGE_R, look, coverB, dark, seed + 4);
        int paper = paper(dark);
        for (int y = 0; y < EDGE[3]; y++) for (int x = 0; x < EDGE[2]; x++)
            put(out, EDGE, x, y, mul(paper, .60f + .13f * (y % 4 < 2 ? 1 : 0) + .16f * noise(seed + 5, x * .35f, y) + (y % 8 == 0 ? -.14f : 0)));
        int metal = metal(look, coverA), emblem = lum(look.emblemColor()) < .16f ? BookPalette.mix(look.emblemColor(), 0x7A6C66, .24f) : look.emblemColor();      // pure black would swallow the shape of its leaves
        for (int y = 0; y < METAL[3]; y++) for (int x = 0; x < METAL[2]; x++) {
            put(out, METAL, x, y, mul(metal, .86f + .22f * noise(seed + 6, x / 5f, y / 5f) + .06f * (hash(seed, x, y) - .5f)));
            put(out, EMBLEM, x, y, mul(emblem, 1.12f - .26f * y / EMBLEM[3] + .10f * (noise(seed + 7, x / 4f, y / 4f) - .5f)));
        }
        Leather plain = leather(design.leather());
        for (int y = 0; y < PLAIN[3]; y++) for (int x = 0; x < PLAIN[2]; x++) put(out, PLAIN, x, y, mul(coverA, .74f * grain(plain, design.leather(), seed + 8, x, y)));
        int light = BookPalette.mix(0xFFFFFF, look.glowColor(), .72f);
        for (int[] r : new int[][]{CIRCLE, MOTE}) for (int y = 0; y < r[3]; y++) for (int x = 0; x < r[2]; x++)
            if (a[(r[1] + y) * W + r[0] + x] != 0) out[(r[1] + y) * W + r[0] + x] = 0xFF000000 | light;
        return out;
    }

    /** A parent's leather, made as dark or as pale as the whole book's is (forbidden, black and god-tier covers, the owner's shade). */
    private static int shift(int parent, BookLook look, String[] parents) {
        float plain = lum(BookPalette.mix(BookPalette.cover(parents[0]), BookPalette.cover(parents[1]), .5f));
        float k = Math.max(.25f, Math.min(1.6f, lum(look.coverColor()) / Math.max(.02f, plain)));
        return look.emblem().equals("GOD_TIER") ? BookPalette.mix(parent, look.coverColor(), .6f) : mul(parent, k) & 0xFFFFFF;
    }

    /** The metal, moved away from the leather when the two would read as one. */
    private static int metal(BookLook look, int cover) {
        float m = lum(look.trimColor()), c = lum(cover);
        if (Math.abs(m - c) >= .20f) return look.trimColor();
        return c < .55f ? BookPalette.mix(look.trimColor(), 0xFFFFFF, Math.min(.75f, .28f + (c + .20f - m) * 1.2f)) : BookPalette.mix(mul(look.trimColor(), Math.max(.25f, (c - .34f) / Math.max(.05f, m))) & 0xFFFFFF, 0x9A6E22, .72f);     // pale on pale: old gold
    }

    private static int paper(boolean dark) { return dark ? 0x8A7B6C : 0xEFE2C2; }

    private static float grain(Leather l, String kind, int seed, int x, int y) {
        float n = noise(seed, x / (float) l.big, y / (float) l.big) * .58f + noise(seed + 31, x / (float) l.small, y / (float) l.small) * .42f;
        float v = .86f + (Math.round(n * 7) / 7f - .5f) * l.stain + (hash(seed + 7, x, y) - .5f) * l.grain;
        switch (kind) {
            case "silk", "night" -> { if ((x + y) % 4 == 0) v -= .04f; }
            case "metal" -> v += .07f * (hash(seed + 3, 0, y) - .5f) + .05f * (float) Math.sin((x + y) * .09f);
            case "frost" -> { if (noise(seed + 5, (x + y) / 5f, (x - y) / 21f) > .66f) v += .13f; }
            case "stone" -> { if (hash(seed + 9, x / 2, y / 2) > .94f) v -= .16f; }
            case "blotch" -> { if (n > .57f) v *= .76f; else if (n < .36f) v *= 1.14f; }
            case "scorched" -> { if (n > .60f) v *= .56f; }
            case "moss" -> { if (n > .58f) v *= .72f; }
            case "hide" -> { if (hash(seed + 9, x, y / 3) > .90f) v -= .12f; }
            case "shell" -> v += .08f * (float) Math.sin(y * .55f + 3 * n);
            case "ruin" -> { if (n > .56f) v *= .50f; else if (n < .38f) v *= 1.45f; }
            default -> { }
        }
        return Math.max(.12f, Math.min(1.25f, v));
    }

    private static void cover(int[] out, byte[] a, byte[] b, int[] r, BookLook look, CloverDesign da, CloverDesign db, int ca, int cb, int seed) {
        int w = r[2], h = r[3];
        Leather la = leather(da.leather()), lb = db == null ? la : leather(db.leather());
        int ma = metal(look, ca), mb = db == null ? ma : metal(look, cb);
        boolean ruin = da.leather().equals("ruin"), darkEmblem = lum(look.emblemColor()) < .16f, spine = r == SPINE;
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            float seam = db == null ? -9 : (x - w / 2f) / w + (y - h / 2f) / h;              // the fused book's halves meet on the diagonal
            boolean two = seam > 0;
            byte[] m = two ? b : a;
            int base = two ? cb : ca, metal = two ? mb : ma, k = level(m, r, x, y);
            float g = grain(two ? lb : la, two ? db.leather() : da.leather(), seed, x, y);
            int edge = Math.min(Math.min(x, w - 1 - x), Math.min(y, h - 1 - y));
            if (!spine) g *= edge < 2 ? .70f : edge < 5 ? .90f : 1;
            int c = mul(base, g);
            if ((two ? db : da).leather().equals("night")) c = BookPalette.mix(c, look.glowColor(), Math.max(0, noise(seed + 41, x / 30f, y / 30f) - .52f) * .55f);
            float rx = (x + .5f - w / 2f) / w * 10.8f, ry = (y + .5f - h / 2f) / h * 13.6f, rad = (float) Math.sqrt(rx * rx + ry * ry);
            if (ruin) {                                                                       // scratches show pale beside their cut; the leather is rubbed bare round the black clover
                if (k == 3) c = mul(base, .30f);
                else if (level(m, r, x - 1, y - 1) == 3) c = mul(base, 1.7f);
                if (r == FRONT && rad < 2.35f + (noise(seed + 43, x / 9f, y / 9f) - .5f) * 1.1f) c = BookPalette.mix(c, 0x9A8470, .62f);
            } else if (k == 1) {
                boolean lit = level(m, r, x - 1, y - 1) != 1, under = level(m, r, x + 1, y + 1) != 1;
                c = mul(metal, .90f + .16f * noise(seed + 44, x / 6f, y / 6f) + (lit ? .16f : 0) - (under ? .20f : 0));
            } else {
                if (k == 3) c = darkEmblem && r == FRONT ? BookPalette.mix(c, 0xB8A488, .55f) : mul(c, .56f);
                else if (level(m, r, x + 2, y) == 3 || level(m, r, x, y + 2) == 3) c = mul(c, .8f);
                if (k == 0 && darkEmblem && r == FRONT && rad < 1.8f) c = BookPalette.mix(c, 0xB8A488, .55f);      // a black emblem needs pale ground
                if (level(m, r, x - 1, y - 1) == 1) c = mul(c, .58f);                          // the stamp's own shadow
            }
            if (db != null && Math.abs(seam) < .016f) c = mul(ma, seam < 0 ? 1.12f : .80f);
            put(out, r, x, y, c);
        }
    }

    private static void page(int[] out, byte[] m, int[] r, BookLook look, int cover, boolean dark, int seed) {
        int w = r[2], h = r[3], paper = paper(dark), deep = mul(cover, .55f) & 0xFFFFFF;
        int ink = dark ? 0x1C0A0C : BookPalette.mix(0x2E1D14, deep, .35f), rule = dark ? BookPalette.mix(0x3A2422, look.glowColor(), .30f) : BookPalette.mix(0x8A6238, mul(cover, .8f) & 0xFFFFFF, .55f);
        boolean left = r == PAGE_L;
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            float n = noise(seed, x / 17f, y / 17f) * .6f + noise(seed + 3, x / 5f, y / 5f) * .4f;
            int edge = Math.min(Math.min(y, h - 1 - y), left ? x : w - 1 - x), gutter = left ? w - 1 - x : x;
            float g = .90f + .16f * n + (hash(seed, x, y) - .5f) * .04f;
            if (edge < 7) g *= .84f + .16f * edge / 7f + .05f * (n - .5f);
            if (gutter < 10) g *= .70f + .03f * gutter;
            int c = mul(paper, g);
            if (dark && n > .60f) c = mul(c, .66f);
            int k = level(m, r, x, y);
            if (k == 1) c = left && !dark ? BookPalette.mix(c, BookPalette.mix(ink, mul(look.glowColor(), .55f) & 0xFFFFFF, .45f), .90f) : BookPalette.mix(c, ink, .86f + .1f * (n - .5f));
            else if (k == 2) c = BookPalette.mix(c, rule, .85f);
            put(out, r, x, y, c);
        }
    }

    /** The parts of a book in the hand that shine: the emblem, the paper and its edges. */
    public static boolean glows(float u, float v) {
        float x = u * W, y = v * H;
        return in(EMBLEM, x, y) || in(EDGE, x, y) || in(PAGE_L, x, y) || in(PAGE_R, x, y);
    }

    private static boolean in(int[] r, float x, float y) { return x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3]; }

    // ---- small arithmetic
    private static int level(byte[] m, int[] r, int x, int y) { return x < 0 || y < 0 || x >= r[2] || y >= r[3] ? 0 : m[(r[1] + y) * W + r[0] + x]; }

    private static void put(int[] out, int[] r, int x, int y, int rgb) { out[(r[1] + y) * W + r[0] + x] = 0xFF000000 | rgb; }

    private static int mul(int c, float k) {
        int r = Math.max(0, Math.min(255, (int) ((c >> 16 & 255) * k + .5f))), g = Math.max(0, Math.min(255, (int) ((c >> 8 & 255) * k + .5f))), b = Math.max(0, Math.min(255, (int) ((c & 255) * k + .5f)));
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    static float lum(int c) { return ((c >> 16 & 255) * .30f + (c >> 8 & 255) * .59f + (c & 255) * .11f) / 255f; }

    private static float hash(int seed, int x, int y) {
        int h = seed * 0x9E3779B1 + x * 0x85EBCA77 + y * 0xC2B2AE3D;
        h = (h ^ h >>> 15) * 0x2C1B3C6D;
        h = (h ^ h >>> 12) * 0x297A2D39;
        return ((h ^ h >>> 15) & 0xFFFF) / 65535f;
    }

    private static float noise(int seed, float x, float y) {
        int ix = (int) Math.floor(x), iy = (int) Math.floor(y);
        float fx = x - ix, fy = y - iy;
        fx = fx * fx * (3 - 2 * fx); fy = fy * fy * (3 - 2 * fy);
        float a = hash(seed, ix, iy), b = hash(seed, ix + 1, iy), c = hash(seed, ix, iy + 1), d = hash(seed, ix + 1, iy + 1);
        return (a + (b - a) * fx) * (1 - fy) + (c + (d - c) * fx) * fy;
    }
}
