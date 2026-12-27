package com.newuniverse.nusmp.grimoire;

/**
 * Paints the one picture a clover grimoire is drawn with: the book's own colours (leather, metal, emblem, glow, from {@link BookLook}) laid into the design sheet of its magic. Grain, stains, stamped relief,
 * worn rims and paper are arithmetic, so one 5 KB sheet serves every cover, fusion and owner. Pure: ints in, ints out (ARGB); the client uploads the result once per look.
 */
public final class CloverPainter {
    private CloverPainter() {}

    /** A design sheet is W x H; the painted picture has {@link #TALL} rows: below the sheet's own lie the metal of both covers once more, cut out, for the raised layers. */
    public static final int W = 256, H = 448, TALL = 608;
    /** Regions x, y, w, h; the same numbers as in grimoire_designs.py and grimoire_clover.py. */
    static final int[] FRONT = {0, 0, 128, 160}, BACK = {128, 0, 128, 160}, PAGE_L = {0, 160, 96, 128}, PAGE_R = {96, 160, 96, 128}, SPINE = {192, 160, 40, 160},
            EDGE = {232, 160, 24, 48}, METAL = {232, 208, 24, 32}, EMBLEM = {232, 240, 24, 32}, PLAIN = {232, 272, 24, 48}, CIRCLE = {0, 320, 128, 128}, MOTE = {128, 320, 24, 24}, RAISED_FRONT = {0, 448, 128, 160}, RAISED_BACK = {128, 448, 128, 160};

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
            case "soot" -> new Leather(.80f, .12f, 26, 8);
            default -> new Leather(.22f, .07f, 20, 7);                 // calf
        };
    }

    /**
     * @param a     the design sheet: {@link #W} x {@link #H} levels, or twice that size each way (then the picture comes out twice as fine) (0 nothing, 1 engraving or ink, 2 ruling or the second colour, 3 sunk; on a named owner's cover 4 to 6 are the third to fifth colour, on a left page 3 and 4 the washes, 5 the shaded and 6 the lit wash)
     * @param b     the second parent's sheet of a fused book, or null: it takes the lower right half of the covers and the right page
     */
    public static int[] paint(byte[] a, byte[] b, BookLook look, CloverDesign design, CloverDesign second) { return paint(a, b, look, design, second, BookMake.NONE); }

    /** @param make the owner's own making and treatment of the book */
    public static int[] paint(byte[] a, byte[] b, BookLook look, CloverDesign design, CloverDesign second, BookMake make) {
        int s = scale(a);
        if (b != null && scale(b) != s) b = s == 1 ? half(b) : twice(b);
        int[] out = new int[W * s * TALL * s];
        int seed = design.name().hashCode() + Math.max(0, make.roll()) * 977;
        String[] parents = b == null ? null : FusionDesign.pair(look.fusion());
        int coverA = parents == null ? look.coverColor() : shift(BookPalette.bookCover(parents[0]), look, parents), coverB = parents == null ? coverA : shift(BookPalette.bookCover(parents[1]), look, parents);
        byte[] covers = a, coversB = b;
        if (parents != null && BookPalette.fitted) {                                                  // a mixed magic has a cover and a sign of its own
            if (design.great() && !SymbolMaker.empty(a, s) && !SymbolMaker.empty(b, s)) {
                covers = CoverMaker.sheet(a, b, parents, lum(look.emblemColor()) < .16f); coversB = null; coverA = coverB = shift(design.cover(), look, parents); second = null;
                design = design.inlaid(shift(design.second(), look, parents));
            }
            a = SymbolMaker.page(a, b, parents[0], parents[1]);
        }
        boolean ruin = make.leather(design).equals("ruin"), devil = devil(look);
        BookMake.Harm harmA = BookMake.harm(design, devil), harmB = second == null || b == null ? harmA : BookMake.harm(second, devil);
        cover(out, s, covers, coversB, FRONT, look, design, second, coverA, coverB, seed, make);
        cover(out, s, covers, coversB, BACK, look, design, second, coverB, coverA, seed + 1, make);
        cover(out, s, covers, null, SPINE, look, design, null, parents == null || coversB == null ? coverA : BookPalette.mix(coverA, coverB, .5f), coverA, seed + 2, make);
        boolean dark = dark(look, design, make);
        page(out, s, a, PAGE_L, true, look, coverA, dark, seed + 3, make, harmA);
        page(out, s, b == null ? a : b, PAGE_R, false, look, coverB, dark, seed + 4, make, harmB);
        int paper = paper(dark);
        for (int py = 0; py < EDGE[3] * s; py++) for (int px = 0; px < EDGE[2] * s; px++) {
            float x = px / (float) s, y = py / (float) s;
            int c = make.gilt() && noise(seed + 11, x / 4f, y / 3f) > (make.wear() < 2 ? -1 : .30f + .12f * make.wear()) ? 0xE9BE58 : make.wear() >= 2 ? BookPalette.mix(paper, harmA == BookMake.Harm.SINGED ? 0x2A1A10 : 0x9A7848, make.wear() == 3 ? .55f : .28f) : paper;
            put(out, s, EDGE, px, py, mul(c, .60f + .13f * (y % 4 < 2 ? 1 : 0) + .16f * noise(seed + 5, x * .35f, y) + (y % 8 == 0 ? -.14f : 0)));
        }
        int metal = finish(metal(look, coverA, design), coverA, make), emblem = lum(look.emblemColor()) < .16f ? BookPalette.mix(look.emblemColor(), 0x7A6C66, .24f) : look.emblemColor();      // pure black would swallow the shape of its leaves
        for (int py = 0; py < METAL[3] * s; py++) for (int px = 0; px < METAL[2] * s; px++) {
            float x = px / (float) s, y = py / (float) s;
            put(out, s, METAL, px, py, mul(make.wear() >= 2 && noise(seed + 12, x / 4f, y / 4f) > .78f - .12f * make.wear() ? BookPalette.mix(metal, 0x5A3218, .6f) : metal, .86f + .22f * noise(seed + 6, x / 5f, y / 5f) + .06f * (hash(seed, px, py) - .5f)));
            put(out, s, EMBLEM, px, py, mul(emblem, 1.12f - .26f * y / EMBLEM[3] + .10f * (noise(seed + 7, x / 4f, y / 4f) - .5f)));
        }
        String kind = make.leather(design);
        Leather plain = leather(kind);
        for (int y = 0; y < PLAIN[3] * s; y++) for (int x = 0; x < PLAIN[2] * s; x++) put(out, s, PLAIN, x, y, mul(coverA, .74f * grain(plain, kind, seed + 8, x, y, s)));
        int light = BookPalette.mix(0xFFFFFF, look.glowColor(), .72f);
        for (int[] r : new int[][]{CIRCLE, MOTE}) for (int y = 0; y < r[3] * s; y++) for (int x = 0; x < r[2] * s; x++)
            if (level(a, s, r, x, y) != 0) put(out, s, r, x, y, light);
        return out;
    }

    static boolean devil(BookLook look) { return BookMake.rank(look.emblem()) == 5; }

    /** The metal a class can pay for: a peasant's stamp is pressed in without gold, a king's is polished. */
    private static int finish(int metal, int cover, BookMake make) {
        return switch (make.social()) {
            case 0 -> BookPalette.mix(metal, 0xFFE9A8, .22f);
            case 3 -> make.grade() > 0 ? metal : BookPalette.mix(metal, mul(cover, lum(cover) < .35f ? 1.5f : .6f) & 0xFFFFFF, .42f);
            default -> metal;
        };
    }

    /** How far a place is gone: above 0 it is damaged, 1 and more is the worst; the damage eats in from the edges, and in a ruined book in spots too. */
    private static float gone(BookMake make, int seed, float x, float y, int w, int h) {
        if (make.wear() < 1) return -9;
        float reach = make.wear() == 1 ? 5 : make.wear() == 2 ? 15 : 29, n = noise(seed + 61, x / 12f, y / 12f) * .62f + noise(seed + 62, x / 4f, y / 4f) * .38f;
        float ex = Math.min(x, w - 1 - x), ey = Math.min(y, h - 1 - y), e = Math.min(ex, ey) + .22f * Math.min(18, Math.max(ex, ey)) - 4;
        float d = (reach * n * 1.55f - e) / (reach * .45f);
        return make.wear() == 3 ? Math.max(d, (noise(seed + 63, x / 15f, y / 15f) - .77f) * 7) : d;
    }

    /** The mark the magic left at a place that is {@code d} gone. */
    private static int harm(int c, BookMake.Harm harm, float d, int seed, float x, float y, int glow, boolean paper) {
        float n = noise(seed + 71, x / 3f, y / 3f), vein = Math.abs(noise(seed + 72, x / 9f, y / 9f) - .5f);
        switch (harm) {
            case SINGED -> {
                if (d > .42f) return mul(0x1B1310, .75f + .6f * n) & 0xFFFFFF;
                if (d > .30f) return BookPalette.mix(0x5A2A10, 0xF0781E, n > .55f ? .85f : .15f);              // the line where it still glows
                if (d > 0) return BookPalette.mix(c, 0x4A2712, .45f + 1.2f * d);
                return d > -.7f ? BookPalette.mix(c, 0x6B3E1C, .34f * (d + .7f)) : c;
            }
            case SOAKED -> {
                if (d > -.02f && d < .10f) return mul(c, .62f) & 0xFFFFFF;                                                // the tide line
                return d > 0 ? BookPalette.mix(mul(c, paper ? .86f : 1.10f) & 0xFFFFFF, paper ? 0x9DAFA6 : 0x9FB4B8, .24f + .14f * n) : c;
            }
            case RIMED -> {
                if (d > 0 && vein < .035f) return 0x6FA6C4;
                return d > 0 ? BookPalette.mix(c, n > .6f ? 0xFFFFFF : 0xCFE8F6, Math.min(.88f, .42f + .5f * d)) : d > -.4f && n > .70f ? BookPalette.mix(c, 0xE8F6FF, .55f) : c;
            }
            case MOSSY -> { return d > 0 && n > .30f ? BookPalette.mix(c, n > .62f ? 0x7E9A3A : 0x46602A, .78f) : d > 0 ? mul(c, .6f) : c; }
            case RUSTED -> { return d > 0 ? BookPalette.mix(c, n > .58f ? 0xB5622A : n > .36f ? 0x7A3A18 : 0x4A2412, paper ? .42f : .80f) : d > -.5f && n > .74f ? BookPalette.mix(c, 0x8A4A20, .6f) : c; }
            case CRACKED -> {
                if (d > -.9f && vein < .016f + .012f * Math.max(0, d)) return paper ? 0x2A1814 : BookPalette.mix(0x0A0606, glow, .80f);
                return d > -.9f && vein < .05f ? mul(c, .55f) : d > .2f ? mul(c, .60f + .3f * n) : c;
            }
            default -> {
                if (paper) return d > 0 ? BookPalette.mix(c, 0x9A7444, .30f + .25f * n) : c;
                return d > .12f ? BookPalette.mix(c, 0xB99468, .42f + .3f * n) : d > 0 ? mul(c, .62f) : c;                 // bare hide, and the dark lip of what is left
            }
        }
    }

    /** A parent's leather, made as dark or as pale as the whole book's is (forbidden, black and god-tier covers, the owner's shade). */
    private static int shift(int parent, BookLook look, String[] parents) {
        float plain = lum(BookPalette.mix(BookPalette.bookCover(parents[0]), BookPalette.bookCover(parents[1]), .5f));
        float k = Math.max(.25f, Math.min(1.6f, lum(look.coverColor()) / Math.max(.02f, plain)));
        return look.emblem().equals("GOD_TIER") ? BookPalette.mix(parent, look.coverColor(), .6f) : mul(parent, k) & 0xFFFFFF;
    }

    /** The metal, moved away from the leather when the two would read as one; a redrawn cover or a fitting colour gets a paler one, so its picture stands out on mid-tone leather too. */
    private static int metal(BookLook look, int cover, CloverDesign design) {
        if (design.metal() >= 0 && BookPalette.fitted) return look.trimColor();                 // seen on the owner's own book
        float m = lum(look.trimColor()), c = lum(cover);
        if (Math.abs(m - c) >= .20f) return look.trimColor();
        if (c < .74f && (design.redrawn() || BookPalette.fits(design.name().toUpperCase(java.util.Locale.ROOT)))) return BookPalette.mix(look.trimColor(), 0xFFFBEE, Math.min(.85f, .45f + (c + .20f - m) * 1.2f));
        return c < .55f ? BookPalette.mix(look.trimColor(), 0xFFFFFF, Math.min(.75f, .28f + (c + .20f - m) * 1.2f)) : BookPalette.mix(mul(look.trimColor(), Math.max(.25f, (c - .34f) / Math.max(.05f, m))) & 0xFFFFFF, 0x9A6E22, .72f);     // pale on pale: old gold
    }

    private static int paper(boolean dark) { return dark ? 0x8A7B6C : 0xEFE2C2; }

    private static float grain(Leather l, String kind, int seed, int px, int py, int s) {
        float fx = px / (float) s, fy = py / (float) s;
        int x = px / s, y = py / s;
        float n = noise(seed, fx / l.big, fy / l.big) * .58f + noise(seed + 31, fx / l.small, fy / l.small) * .42f;
        float v = .86f + (Math.round(n * 7) / 7f - .5f) * l.stain + (hash(seed + 7, px, py) - .5f) * l.grain;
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
            case "soot" -> { float d = noise(seed + 17, fx / 34f, fy / 34f) * .5f + noise(seed + 18, fx / 13f, fy / 13f) * .3f + noise(seed + 19, fx / 5f, fy / 5f) * .2f; v = .20f + 1.05f * Math.max(0, Math.min(1, (d - .28f) / .50f)) + (hash(seed + 7, px, py) - .5f) * .14f; }      // clouds of grime
            case "ruin" -> { if (n > .56f) v *= .50f; else if (n < .38f) v *= 1.45f; }
            default -> { }
        }
        return Math.max(.12f, Math.min(1.25f, v));
    }

    private static void cover(int[] out, int s, byte[] a, byte[] b, int[] r, BookLook look, CloverDesign da, CloverDesign db, int ca, int cb, int seed, BookMake make) {
        int w = r[2], h = r[3];
        String ka = make.leather(da), kb = db == null ? ka : make.leather(db);
        Leather la = leather(ka), lb = leather(kb);
        int ma = finish(metal(look, ca, da), ca, make), mb = db == null ? ma : finish(metal(look, cb, db), cb, make);
        BookMake.Harm harmA = BookMake.harm(da, devil(look)), harmB = db == null ? harmA : BookMake.harm(db, devil(look));
        String body = make.body(da);
        boolean ruin = ka.equals("ruin"), whole = make.whole(da), darkEmblem = lum(look.emblemColor()) < .16f, spine = r == SPINE;
        for (int py = 0; py < h * s; py++) for (int px = 0; px < w * s; px++) {
            float x = px / (float) s, y = py / (float) s;
            float seam = db == null ? -9 : (x - w / 2f) / w + (y - h / 2f) / h;              // the fused book's halves meet on the diagonal
            boolean two = seam > 0;
            byte[] m = two ? b : a;
            int base = two ? cb : ca, metal = two ? mb : ma, k = level(m, s, r, px, py);
            if (whole && k == 3) k = 0;                                                      // its scratches are not there yet
            if (k == 1 && make.wear() >= 2 && noise(seed + 64, x / 6f, y / 6f) > .86f - .12f * make.wear()) { k = 0; base = mul(base, .80f) & 0xFFFFFF; }      // rubbed off
            float g = grain(two ? lb : la, two ? kb : ka, seed, px, py, s);
            int edge = Math.min(Math.min(px, w * s - 1 - px), Math.min(py, h * s - 1 - py)) / s;
            if (!spine) g *= edge < 2 ? .70f : edge < 5 ? .90f : 1;
            if (da.redrawn() && db == null && k != 1 && lum(k == 2 ? da.second() : k == 4 ? da.third() : k == 5 ? da.fourth() : k == 6 ? da.fifth() : base) > .70f) g = 1.02f - (1.02f - g) * .55f;      // white leather stays white
            int c = mul(base, g);
            if ((two ? kb : ka).equals("night")) c = BookPalette.mix(c, look.glowColor(), Math.max(0, noise(seed + 41, x / 30f, y / 30f) - .52f) * .55f);
            if (ka.equals("soot") && !spine) c = BookPalette.mix(c, 0x7A6650, Math.max(0, 1 - (float) Math.hypot(x - w / 2f, y - h / 2f) / 44) * .45f);      // the grime is paler round the leaves
            float rx = (x + .5f / s - w / 2f) / w * 10.8f, ry = (y + .5f / s - h / 2f) / h * 13.6f, rad = (float) Math.sqrt(rx * rx + ry * ry);
            if (ruin) {                                                                       // scratches show pale beside their cut; the leather is rubbed bare round the black clover
                if (k == 3) c = mul(base, .30f);
                else if (level(m, s, r, px - 1 * s, py - 1 * s) == 3) c = mul(base, 1.7f);
                if (r == FRONT && rad < 2.6f + (noise(seed + 43, x / 9f, y / 9f) - .5f) * 1.1f) c = da.cover() < 0 ? BookPalette.mix(c, 0xC4AE90, .80f) : BookPalette.mix(c, 0xA88860, .72f);
            } else if (k == 1) {
                boolean lit = level(m, s, r, px - 1 * s, py - 1 * s) != 1, under = level(m, s, r, px + 1 * s, py + 1 * s) != 1;
                c = mul(metal, .90f + .16f * noise(seed + 44, x / 6f, y / 6f) + (lit ? .16f : 0) - (under ? .20f : 0));
            } else {
                if (k == 2 || k > 3) {                                                          // a named owner's cover has up to four more colours, each with a lit and a shaded rim
                    int more = k == 2 ? da.second() : k == 4 ? da.third() : k == 5 ? da.fourth() : da.fifth();
                    c = mul(more >= 0 ? more : base, g * (level(m, s, r, px - 1, py - 1) != k ? 1.14f : level(m, s, r, px + 1, py + 1) != k ? .84f : 1));
                }
                if (!whole && k == 3) c = darkEmblem && r == FRONT && da.cover() < 0 ? BookPalette.mix(c, 0xB8A488, .55f) : mul(c, .56f);
                else if (level(m, s, r, px + 2 * s, py) == 3 || level(m, s, r, px, py + 2 * s) == 3) c = mul(c, .8f);
                if (k == 0 && darkEmblem && r == FRONT && rad < 1.8f && da.cover() < 0) c = BookPalette.mix(c, 0xC4AE90, .75f);      // a black emblem needs pale ground
                if (level(m, s, r, px - 1 * s, py - 1 * s) == 1) c = mul(c, .58f);                          // the stamp's own shadow
            }
            if (db != null && Math.abs(seam) < .016f) c = mul(ma, seam < 0 ? 1.12f : .80f);
            if (make.rim() && !spine && (edge == 1 || edge == 2)) c = mul(0xF0C860, edge == 1 ? 1.05f : .82f);
            float gone = gone(make, seed, x, y, w, h);
            if (gone > -1) c = harm(c, two ? harmB : harmA, gone, seed, x, y, look.glowColor(), false);
            put(out, s, r, px, py, c);
            if (k == 1 && !spine && !cutOff(body, (r == FRONT ? w * s - px : px + 1) / (float) (w * s), Math.min(py + 1, h * s - py) / (float) (h * s))) put(out, s, r == FRONT ? RAISED_FRONT : RAISED_BACK, px, py, c);
        }
    }

    /** Whether a dot of the cover lies beyond the cut corners of the board, where raised metal would hang in the air. {@code x}, {@code y}: from the outer edge and from the nearer end, as shares of the board. */
    private static boolean cutOff(String body, float x, float y) {
        float cut = switch (body) { case "crystal" -> 1.7f; case "silk" -> 1; case "bone" -> .7f; default -> 0; };      // SHAPE in grimoire_designs.py
        if (cut == 0) return false;
        CloverMesh.Body b = CloverMesh.get().body(body);
        float p = x * 2 * b.hw(), q = y * 2 * b.hh(), slope = body.equals("crystal") ? 1 : 7 / 3f;
        return p + slope * q < cut || q + slope * p < cut;
    }

    private static boolean dark(BookLook look, CloverDesign design, BookMake make) { return !make.clean() && (make.leather(design).equals("ruin") || look.emblem().equals("FIVE_LEAF") || look.emblem().equals("BLACK_MAGIC")); }

    /** The two pages of one spell ({@link SpellPage#compose}), {@link SpellPage#W} x {@link SpellPage#H}, on the paper this book has. */
    public static int[] pages(byte[] sheet, BookLook look, CloverDesign design, BookMake make) {
        int s = SpellPage.S, w = SpellPage.W, h = SpellPage.H, seed = design.name().hashCode() + Math.max(0, make.roll()) * 977;
        String[] parents = FusionDesign.pair(look.fusion());
        int cover = parents == null ? look.coverColor() : shift(design.cover(), look, parents);
        byte[] m = new byte[W * s * h];
        for (int y = 0; y < h; y++) System.arraycopy(sheet, y * w, m, y * W * s, w);
        int[] wide = new int[m.length], out = new int[w * h];
        page(wide, s, m, new int[]{0, 0, 96, 128}, true, look, cover, dark(look, design, make), seed + 3, make, BookMake.harm(design, devil(look)));
        page(wide, s, m, new int[]{96, 0, 96, 128}, false, look, cover, dark(look, design, make), seed + 4, make, BookMake.harm(design, devil(look)));
        for (int y = 0; y < h; y++) System.arraycopy(wide, y * W * s, out, y * w, w);
        return out;
    }

    /** Which page a dot of the book's picture is on: 1 the left one, 2 the right one, 0 neither. */
    public static int side(float u, float v) {
        float x = u * W, y = v * TALL;
        return in(PAGE_L, x, y) ? 1 : in(PAGE_R, x, y) ? 2 : 0;
    }

    /** The same dot in the picture of {@link #pages}. */
    public static float pageU(float u) { return u * W / 192f; }
    public static float pageV(float v) { return (v * TALL - PAGE_L[1]) / PAGE_L[3]; }

    private static void page(int[] out, int s, byte[] m, int[] r, boolean left, BookLook look, int cover, boolean dark, int seed, BookMake make, BookMake.Harm harm) {
        int w = r[2], h = r[3], paper = make.wear() == 0 && !dark ? 0xF7EED6 : make.wear() >= 2 && !dark ? BookPalette.mix(paper(false), 0xC49A5C, .14f * make.wear()) : dark && s > 1 ? 0xA39281 : paper(dark), deep = mul(cover, .55f) & 0xFFFFFF;
        int ink = dark ? 0x1C0A0C : BookPalette.mix(0x2E1D14, deep, .35f), rule = dark ? BookPalette.mix(0x3A2422, look.glowColor(), .30f) : BookPalette.mix(0x8A6238, mul(cover, .8f) & 0xFFFFFF, .55f);
        String[] parents = FusionDesign.pair(look.fusion());
        int washA = parents == null ? look.glowColor() : BookPalette.bookGlow(parents[0]), washB = parents == null ? washA : BookPalette.bookGlow(parents[1]);
        if (s > 1 && parents != null && look.magic().equals(parents[1])) { int a = washA; washA = washB; washB = a; }      // a spell has its own magic's colour first
        for (int py = 0; py < h * s; py++) for (int px = 0; px < w * s; px++) {
            float x = px / (float) s, y = py / (float) s;
            float n = noise(seed, x / 17f, y / 17f) * .6f + noise(seed + 3, x / 5f, y / 5f) * .4f;
            float edge = Math.min(Math.min(y, h - 1 - y), left ? x : w - 1 - x), gutter = left ? w - 1 - x : x;
            float g = .90f + .16f * n + (hash(seed, px, py) - .5f) * .04f;
            if (edge < 7) g *= .84f + .16f * edge / 7f + .05f * (n - .5f);
            if (gutter < 10) g *= .70f + .03f * gutter;
            int c = mul(paper, g);
            if (dark && n > .60f) c = mul(c, s == 1 ? .66f : .84f - .18f * Math.max(0, 1 - edge / 16));        // the stains of a devil's book keep off the writing of a spell
            int k = level(m, s, r, px, py);
            if (k == 1) c = left && !dark ? BookPalette.mix(c, BookPalette.mix(ink, mul(look.glowColor(), .55f) & 0xFFFFFF, .45f), .90f) : BookPalette.mix(c, ink, .86f + .1f * (n - .5f));
            else if (k == 2) c = BookPalette.mix(c, rule, .85f);
            else if (k >= 5) c = k % 2 == 1 ? BookPalette.mix(c, mul(k == 5 ? washA : washB, .52f) & 0xFFFFFF, dark ? .55f : .74f) : BookPalette.mix(c, k == 6 ? washA : washB, dark ? .16f : .24f);
            else if (k >= 3) c = BookPalette.mix(c, k == 3 ? washA : washB, (dark ? .46f : .58f) + .34f * (noise(seed + 9, x / 9f, y / 7f) - .5f));      // watercolour, thicker in places
            float gone = gone(make, seed + 5, x, y, w, h) - (make.wear() == 1 ? .8f : .35f);      // the boards keep the worst from the pages
            if (gone > -1) c = harm(c, harm, gone, seed, x, y, look.glowColor(), true);
            put(out, s, r, px, py, c);
        }
    }

    /** The parts of a book in the hand that shine: the emblem, the paper and its edges. */
    public static boolean glows(float u, float v) {
        float x = u * W, y = v * TALL;
        return in(EMBLEM, x, y) || in(EDGE, x, y) || in(PAGE_L, x, y) || in(PAGE_R, x, y);
    }

    private static boolean in(int[] r, float x, float y) { return x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3]; }

    // ---- small arithmetic
    private static int level(byte[] m, int s, int[] r, int x, int y) { return x < 0 || y < 0 || x >= r[2] * s || y >= r[3] * s ? 0 : m[(r[1] * s + y) * W * s + r[0] * s + x]; }

    /** The level a dot of a sheet's PNG stands for. */
    public static byte level(int grey) { return (byte) (grey % 85 == 0 ? grey / 85 : grey < 45 ? 4 : grey < 85 ? 5 : 6); }

    /** How fine a sheet is: 1 = {@link #W} x {@link #H}, 2 = twice that each way; 0 = neither. */
    public static int scale(byte[] sheet) { return sheet.length == W * H ? 1 : sheet.length == W * H * 4 ? 2 : 0; }

    /** A fine sheet at the old size, for the books beyond the first ones on a full server: of four dots the level most of them have, drawn before empty. */
    public static byte[] half(byte[] fine) {
        byte[] out = new byte[W * H];
        for (int i = 0; i < out.length; i++) {
            int o = i / W * 2 * W * 2 + i % W * 2, best = 0;
            int[] n = new int[7];
            for (int q : new int[]{o, o + 1, o + W * 2, o + W * 2 + 1}) n[fine[q]]++;
            for (int l = 1; l < 7; l++) if (n[l] >= 2 && n[l] >= n[best]) best = l;
            out[i] = (byte) best;
        }
        return out;
    }

    private static byte[] twice(byte[] coarse) {
        byte[] out = new byte[W * H * 4];
        for (int i = 0; i < out.length; i++) out[i] = coarse[i / (W * 2) / 2 * W + i % (W * 2) / 2];
        return out;
    }

    /** The picture at half its size, for a book that is small on the screen: the mean of every four dots, clear ones left out of the colour. */
    public static int[] smaller(int[] px, int w) {
        int nw = w / 2, nh = px.length / w / 2;
        int[] out = new int[nw * nh];
        for (int i = 0; i < out.length; i++) {
            int o = i / nw * 2 * w + i % nw * 2, a = 0, r = 0, g = 0, b = 0;
            for (int q = 0; q < 4; q++) {
                int c = px[o + (q & 1) + (q >> 1) * w], k = c >>> 24;
                a += k; r += (c >> 16 & 255) * k; g += (c >> 8 & 255) * k; b += (c & 255) * k;
            }
            boolean cut = i / nw >= nh * H / TALL;                                          // what is cut out stays cut out: a dot is there or it is not
            out[i] = a == 0 || cut && a < 510 ? 0 : (cut ? 255 : (a + 2) / 4) << 24 | (r + a / 2) / a << 16 | (g + a / 2) / a << 8 | (b + a / 2) / a;
        }
        return out;
    }

    private static void put(int[] out, int s, int[] r, int x, int y, int rgb) { out[(r[1] * s + y) * W * s + r[0] * s + x] = 0xFF000000 | rgb; }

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
