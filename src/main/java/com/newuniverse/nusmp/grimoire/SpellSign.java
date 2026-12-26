package com.newuniverse.nusmp.grimoire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;

/**
 * The picture of a spell that has none of its own ({@code visual.spellPages}): a shape (tools/grimoire_revamp/spell_pages/motifs.py), dressed in what its magic is made of: something grows from its outline
 * (flames, thorns, drips, ...) and a grain runs through its colour (waves, cracks, scales, ...). grimoire_pages/pages.txt says which shape a spell has and what each magic is made of. In the book of a mixed magic
 * the second magic does the growing. The same spell always gets the same picture. Pure: no game classes.
 */
public final class SpellSign {
    private SpellSign() {}

    /** What a magic is made of: what grows from the outline, and the grain. */
    public record Stuff(String mark, String grain) {}

    /** How far the marks may reach past the shape's picture, and the clear ring round a shape in it (export.py HALO). */
    static final int PAD = 18, HALO = 6;
    static final List<String> MARKS = List.of("flame", "drop", "frost", "spike", "thorn", "leaf", "petal", "bolt", "puff", "scale", "fur", "drip", "rune", "glint", "stitch", "grit", "bubble", "note", "feather", "shard",
            "chip", "link", "ray", "root", "eye", "blot", "curl", "echo", "none");
    static final List<String> GRAINS = List.of("waves", "wood", "facets", "dots", "cracks", "scales", "weave", "veins", "bricks", "stars", "swirl", "fur", "rings", "net", "links", "marble", "lines", "hex", "none");

    /** grimoire_pages/pages.txt: {@code = MAGIC mark grain}, {@code * page shape} for the pages every book has, {@code MAGIC page shape}. */
    public static final class Index {
        private final Map<String, Stuff> stuff = new HashMap<>();
        private final Map<String, String> shapes = new HashMap<>();

        public Index(List<String> lines) {
            for (String line : lines) {
                String[] t = line.strip().split(" ");
                if (t[0].isEmpty() || t[0].startsWith("#")) continue;
                if (t[0].equals("=")) stuff.put(t[1], new Stuff(t[2], t[3]));
                else shapes.put(t[0] + "/" + t[1], t[2]);
            }
        }

        /** The name of the shape's picture in grimoire_pages/sign, or null: this spell has the book's common pages. */
        public String shape(String magic, String page) {
            String own = shapes.get(magic + "/" + page);
            return !stuff.containsKey(magic) ? null : own != null ? own : shapes.get("*/" + page);
        }

        public Stuff stuff(String magic) { return stuff.getOrDefault(magic, new Stuff("none", "none")); }
        public Map<String, String> shapes() { return Collections.unmodifiableMap(shapes); }
        public Map<String, Stuff> stuffs() { return Collections.unmodifiableMap(stuff); }
    }

    /** The picture of a spell: its file in grimoire_pages, and what it wears (null: it stays as it is). */
    public record Plan(String file, Stuff stuff, boolean mixed) {}

    /** The spell's own picture if somebody drew one, else its shape; in a mixed book the other magic grows out of either. Null: the spell has neither. */
    public static Plan plan(Index index, BookLook look, String page, Predicate<String> there) {
        String magic = look.magic(), own = magic.toLowerCase(Locale.ROOT) + "/" + page, shape = index.shape(magic, page), other = null;
        String[] parents = look.canon() != null ? null : FusionDesign.pair(look.fusion());
        if (parents != null) other = parents[0].equals(magic) ? parents[1] : parents[0];
        boolean drawn = there.test(own);
        if (!drawn && shape == null) return null;
        Stuff stuff = index.stuff(magic);
        if (other != null) stuff = new Stuff(index.stuff(other).mark, drawn ? "none" : stuff.grain);
        return new Plan(drawn ? own : "sign/" + shape, drawn && other == null ? null : stuff, other != null);
    }

    /** The finished picture of a plan. */
    public static byte[] picture(Plan plan, byte[] levels, String page) { return plan.stuff == null ? levels : dress(levels, plan.stuff, page.hashCode(), plan.mixed); }

    /** @param pic a square of levels ({@link SpellPage#level}) ; the result is {@link #PAD} dots bigger on each side
     *  @param mixed what grows has the other magic's colour */
    public static byte[] dress(byte[] pic, Stuff stuff, int seed, boolean mixed) {
        int n = (int) Math.round(Math.sqrt(pic.length)), w = n + 2 * PAD;
        byte[] out = new byte[w * w];
        for (int y = 0; y < n; y++) System.arraycopy(pic, y * n, out, (y + PAD) * w + PAD, n);
        int[] deep = depth(out, w);
        Grain grain = new Grain(stuff.grain, seed);
        if (!stuff.grain.equals("none")) for (int y = 0; y < w; y++) for (int x = 0; x < w; x++) {
            int i = y * w + x, v = out[i];
            if ((v == 3 || v == 5 || v == 6) && grain.at(x, y)) out[i] = (byte) (v == 3 ? 5 : 3);
        }
        if (!stuff.mark.equals("none")) new Growth(w, deep, seed).grow(stuff.mark, out, mixed);
        return out;
    }

    /** How deep each dot lies in the picture: 0 outside, up to {@link #HALO} in the clear ring, more in the shape. */
    private static int[] depth(byte[] m, int w) {
        int[] d = new int[m.length];
        for (int y = 1; y < w - 1; y++) for (int x = 1; x < w - 1; x++) { int i = y * w + x; if (m[i] != 0) d[i] = 1 + Math.min(Math.min(d[i - 1], d[i - w]), Math.min(d[i - w - 1], d[i - w + 1])); }
        for (int y = w - 2; y > 0; y--) for (int x = w - 2; x > 0; x--) { int i = y * w + x; if (m[i] != 0) d[i] = Math.min(d[i], 1 + Math.min(Math.min(d[i + 1], d[i + w]), Math.min(d[i + w + 1], d[i + w - 1]))); }
        return d;
    }

    /** The marks round a shape: they come out from behind it, on a clear ring of their own. */
    private static final class Growth {
        private static final float BIG = 1.25f;
        private static final byte INK = 1, WASH = 3, DIM = 5, LIT = 6, PAPER = 2;
        private final int w;
        private final int[] deep;
        private final Random random;
        private final byte[] layer;
        private float x, y, nx, ny, side;
        private boolean outline;

        Growth(int w, int[] deep, int seed) { this.w = w; this.deep = deep; random = new Random(seed * 31L + 7); layer = new byte[w * w]; }

        void grow(String kind, byte[] out, boolean mixed) {
            List<Integer> rim = new ArrayList<>();
            for (int i = w + 1; i < w * w - w - 1; i++) if (deep[i] == HALO + 1) rim.add(i);
            Collections.shuffle(rim, random);
            List<float[]> spots = new ArrayList<>();
            int gap = gap(kind);
            for (int i : rim) {
                if (spots.size() >= 40) break;
                float px = i % w, py = i / w, gx = 0, gy = 0;
                boolean free = true;
                for (float[] s : spots) free &= Math.hypot(s[0] - px, s[1] - py) >= gap;
                if (!free) continue;
                for (int b = -7; b <= 7; b++) for (int a = -7; a <= 7; a++) { int k = (int) (py + b) * w + (int) px + a; if (py + b >= 0 && py + b < w && px + a >= 0 && px + a < w && deep[k] <= HALO) { gx += a; gy += b; } }
                float l = (float) Math.hypot(gx, gy);
                if (l < 40) continue;                                                              // a slit or a thin line: no side is outside
                gx /= l; gy /= l;
                if (kind.equals("drip") && gy < .25f) continue;
                int ox = Math.round(px + gx * 15), oy = Math.round(py + gy * 15), in = Math.round(py - gy * 8) * w + Math.round(px - gx * 8);
                if (ox < 0 || oy < 0 || ox >= w || oy >= w || deep[oy * w + ox] > 0 || deep[in] < HALO + 5) continue;            // another part of the shape is in the way, or this one is too small
                spots.add(new float[]{px, py, gx, gy, random.nextBoolean() ? 1 : -1, .8f + .4f * random.nextFloat()});
            }
            for (int k = 0; k < spots.size(); k++) for (int pass = 0; pass < 2; pass++) {
                float[] s = spots.get(k);
                x = s[0]; y = s[1]; nx = s[2]; ny = s[3]; side = s[4]; outline = pass == 0;
                mark(kind, s[5], k);
            }
            for (int i = 0; i < layer.length; i++) if (layer[i] != 0 && deep[i] <= HALO) for (int b = -4; b <= 4; b++) for (int a = -4; a <= 4; a++) {
                int X = i % w + a, Y = i / w + b;
                if (a * a + b * b <= 18 && X >= 0 && Y >= 0 && X < w && Y < w && out[Y * w + X] == 0) out[Y * w + X] = SpellPage.WIPE;
            }
            for (int i = 0; i < layer.length; i++) if (layer[i] != 0 && deep[i] <= HALO) out[i] = (byte) (layer[i] + (!mixed ? 0 : layer[i] == WASH ? 1 : layer[i] == DIM ? 4 : layer[i] == LIT ? 2 : 0));      // the washes 4, 9 and 8 of CloverPainter.page
        }

        private static int gap(String kind) {
            return switch (kind) { case "fur", "scale", "stitch", "grit" -> 20; case "flame", "thorn", "spike", "ray", "drip", "shard" -> 27; case "eye", "rune", "note", "petal", "glint" -> 48; default -> 36; };
        }

        private void disc(float cx, float cy, float r, int v) {
            for (int j = Math.max(0, (int) (cy - r)); j <= Math.min(w - 1, cy + r); j++) for (int i = Math.max(0, (int) (cx - r)); i <= Math.min(w - 1, cx + r); i++)
                if ((i - cx) * (i - cx) + (j - cy) * (j - cy) <= r * r) layer[j * w + i] = (byte) v;
        }

        /** A stroke from {@code t} dots out and {@code s} dots aside, r wide at both ends; in colour it gets a line of ink round it. */
        private void line(float t0, float s0, float t1, float s1, float r0, float r1, int v) {
            float add = outline && v != INK ? 1.9f : 0;
            int n = 1 + Math.round((float) Math.hypot(t1 - t0, s1 - s0) * 1.5f);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, t = t0 + (t1 - t0) * f, s = (s0 + (s1 - s0) * f) * side;
                disc(x + (nx * t - ny * s) * BIG, y + (ny * t + nx * s) * BIG, Math.max(.7f, (r0 + (r1 - r0) * f) * BIG) + add, add > 0 ? INK : v);
            }
        }

        private void dot(float t, float s, float r, int v) { line(t, s, t, s, r, r, v); }

        private void mark(String kind, float z, int k) {
            int tone = k % 3 == 0 ? LIT : k % 3 == 1 ? WASH : DIM;
            switch (kind) {
                case "flame" -> { line(-3, 0, 8 * z, 2, 5.5f, 3, tone); line(8 * z, 2, 16 * z, -2, 3, .5f, tone); if (!outline) line(0, 0, 7 * z, 1.5f, 2, .8f, PAPER); }
                case "drop" -> { line(9, 0, 9, 0, 3.4f * z, 3.4f * z, tone); line(9, 0, 16 * z, 0, 3 * z, .4f, tone); }
                case "frost" -> { for (int i = 0; i < 3; i++) { double a = Math.PI * i / 3; float c = 7 * z * (float) Math.cos(a), d = 7 * z * (float) Math.sin(a); line(9 - c, -d, 9 + c, d, 1.1f, 1.1f, INK); } }
                case "spike" -> line(-3, 0, 16 * z, 0, 5, .4f, tone);
                case "thorn" -> line(-3, -2, 13 * z, 6, 5, .4f, tone);
                case "leaf" -> { line(0, 0, 7 * z, 2, 1.4f, 4.2f * z, tone); line(7 * z, 2, 15 * z, 5, 4.2f * z, .5f, tone); if (!outline) line(1, 0, 13 * z, 4, .8f, .6f, INK); }
                case "petal" -> { for (int i = 0; i < 5; i++) { double a = Math.PI * 2 * i / 5; float c = 4.4f * z * (float) Math.cos(a), d = 4.4f * z * (float) Math.sin(a); dot(9 + c, d, 3 * z, i % 2 == 0 ? LIT : WASH); } if (!outline) dot(9, 0, 1.6f, INK); }
                case "bolt" -> { line(1, 0, 7 * z, 5, 2.6f, 1.8f, tone); line(7 * z, 5, 8 * z, -3, 1.8f, 1.8f, tone); line(8 * z, -3, 16 * z, 2, 1.8f, .4f, tone); }
                case "puff" -> { dot(1, -6 * z, 4.4f * z, tone); dot(1, 6 * z, 4.8f * z, tone); dot(5, 0, 6.6f * z, tone); if (!outline) dot(6.5f, -1.5f, 3 * z, tone == LIT ? PAPER : LIT); }
                case "scale" -> line(-2, 0, 6 * z, 0, 7, 2, tone);
                case "fur" -> { for (int i = -1; i <= 1; i++) line(-1, i * 4, 10 * z - Math.abs(i) * 3, i * 6 + 2, 1.7f, .5f, INK); }
                case "drip" -> { nx = 0; ny = 1; line(-3, 0, 5 + 7 * z, 0, 4, 2, WASH); dot(6 + 7 * z, 0, 3.4f, WASH); if (!outline) dot(5 + 7 * z, -1, 1, PAPER); }
                case "rune" -> { float o = k % 2 == 0 ? 4 : -4; x += nx * 10; y += ny * 10; nx = 0; ny = -1; line(-7, 0, 7, 0, 1, 1, INK); line(6, 0, 2, o, 1, 1, INK); if (k % 3 > 0) line(-1, 0, -5, o, 1, 1, INK); else line(-6, 0, -2, -o, 1, 1, INK); }
                case "glint" -> { for (int i = 0; i < 4; i++) { float a = i % 2 == 0 ? 0 : i == 1 ? 1 : -1, b = i % 2 == 1 ? 0 : i == 0 ? 1 : -1; line(10, 0, 10 + b * 7 * z, a * 7 * z, 2.2f, .4f, PAPER); } }
                case "stitch" -> { line(-6, -1, 7, 1, 1.2f, 1.2f, INK); dot(7, 1, 1.7f, INK); }
                case "grit" -> { dot(4, -3, 1.6f * z, INK); dot(8, 3, 1.3f * z, INK); dot(12, -1, 1, INK); }
                case "bubble" -> { float r = (k % 2 == 0 ? 4.6f : 3) * z; dot(8, 0, r, k % 3 == 0 ? PAPER : LIT); if (!outline) dot(9.4f, -1.4f, 1.2f, PAPER); }
                case "note" -> { dot(6, 0, 2.6f, INK); nx = 0; ny = -1; float up = 11; line(0, 3, up, 3, 1, 1, INK); line(up, 3, up - 4, 8, 1.3f, .7f, INK); }
                case "feather" -> { line(-2, 0, 8 * z, 1, 3.4f, 4, tone); line(8 * z, 1, 18 * z, 5, 4, .5f, tone); if (!outline) line(0, 0, 14 * z, 3, .8f, .6f, INK); }
                case "shard" -> { line(-2, 0, 14 * z, 2, 4.4f, .4f, LIT); if (!outline) line(0, -1.6f, 11 * z, .8f, 1.7f, .4f, DIM); }
                case "chip" -> { line(7, -2, 9, 3, 3.4f * z, 2.6f * z, tone); if (k % 2 == 0) dot(14, -4, 1.4f, INK); }
                case "link" -> { dot(6, 0, 5.4f * z, tone); if (!outline) { dot(6, 0, 3.2f * z, INK); dot(6, 0, 1.8f * z, PAPER); } }
                case "ray" -> line(5, 0, 16 * z, 0, 1.9f, .4f, tone);
                case "root" -> { line(-2, 0, 6, 3, 2.6f, 1.8f, INK); line(6, 3, 14 * z, -1, 1.8f, .5f, INK); line(6, 3, 10, 9, 1.4f, .5f, INK); }
                case "eye" -> { dot(9, 0, 4.8f * z, PAPER); if (!outline) dot(9, 0, 2.2f, INK); }
                case "blot" -> { dot(3, 0, 4 * z, INK); dot(10, 3, 2.2f * z, INK); dot(15, 0, 1.2f, INK); }
                case "curl" -> { for (int i = 0; i < 26; i++) { double a = Math.PI + i * .27; float r = 7 - i * .22f; dot(7 + r * (float) Math.cos(a), r * (float) Math.sin(a), 1.1f, INK); } }
                case "echo" -> { for (int i = -4; i <= 4; i++) { double a = i * .16; dot(9 * (float) Math.cos(a) - 1, 13 * (float) Math.sin(a), 1.2f, INK); dot(15 * (float) Math.cos(a) - 1, 18 * (float) Math.sin(a), 1, INK); } }
                default -> throw new IllegalArgumentException(kind);
            }
        }
    }

    /** The lines of a grain: one step lighter or darker than the colour under them. */
    private static final class Grain {
        private final String kind;
        private final int seed;
        private final float turn;

        Grain(String kind, int seed) { this.kind = kind; this.seed = seed; turn = (seed >>> 3 & 7) * .8f; }

        private float rnd(int a, int b, int c) { int h = (a * 374761393 + b * 668265263 + c * 1274126177) ^ seed; h = (h ^ h >>> 13) * 1274126177; return ((h ^ h >>> 16) & 0xFFFF) / 65536f; }

        /** How much nearer the nearest of scattered points is than the next one, in dots; {@code g} = how far they lie apart. */
        private float border(float x, float y, float g) {
            int cx = (int) Math.floor(x / g), cy = (int) Math.floor(y / g);
            float a = 1e9f, b = 1e9f;
            for (int j = cy - 1; j <= cy + 1; j++) for (int i = cx - 1; i <= cx + 1; i++) {
                float d = (float) Math.hypot((i + .1f + .8f * rnd(i, j, 1)) * g - x, (j + .1f + .8f * rnd(i, j, 2)) * g - y);
                if (d < a) { b = a; a = d; } else if (d < b) b = d;
            }
            return b - a;
        }

        private static float mod(float v, float m) { float r = v % m; return r < 0 ? r + m : r; }

        boolean at(int x, int y) {
            double p = turn;
            return switch (kind) {
                case "waves" -> mod(y + 4 * (float) Math.sin(x * .21 + p), 13) < 2;
                case "wood" -> mod(x + 6 * (float) Math.sin(y * .045 + p) + 2 * (float) Math.sin(y * .13), 9) < 1.7f;
                case "facets" -> border(x, y, 34) < 1.8f;
                case "dots" -> { int i = Math.floorDiv(x, 13), j = Math.floorDiv(y, 13); yield Math.hypot(x - (i + .25 + .5 * rnd(i, j, 1)) * 13, y - (j + .25 + .5 * rnd(i, j, 2)) * 13) < 1.3 + 1.5 * rnd(i, j, 3); }
                case "cracks" -> border(x + 5 * (float) Math.sin(y * .17 + p), y + 5 * (float) Math.sin(x * .19), 38) < 2.2f && rnd(x / 40, y / 40, 5) > .2f;
                case "scales" -> { int j = Math.floorDiv(y, 9); float cx = mod(x + j % 2 * 8, 16) - 8, cy = mod(y, 9); yield Math.abs(Math.hypot(cx, cy) - 8.4) < 1.1; }
                case "weave" -> { boolean up = (Math.floorDiv(x, 8) + Math.floorDiv(y, 8)) % 2 == 0; yield up ? mod(x, 4) < 1.4f : mod(y, 4) < 1.4f; }
                case "veins" -> { float X = x + 7 * (float) Math.sin(y * .10 + p), Y = y + 7 * (float) Math.sin(x * .09); yield border(X, Y, 27) < 1.5f; }
                case "bricks" -> { int j = Math.floorDiv(y, 12); yield mod(y, 12) < 1.7f || mod(x + j % 2 * 11, 22) < 1.7f; }
                case "stars" -> { int i = Math.floorDiv(x, 24), j = Math.floorDiv(y, 24); double a = Math.abs(x - (i + .3 + .4 * rnd(i, j, 1)) * 24), b = Math.abs(y - (j + .3 + .4 * rnd(i, j, 2)) * 24); yield Math.sqrt(a) + Math.sqrt(b) < 1.7 + .9 * rnd(i, j, 3); }
                case "swirl" -> { int i = Math.floorDiv(x, 36), j = Math.floorDiv(y, 36); double a = x - (i + .5) * 36, b = y - (j + .5) * 36, r = Math.hypot(a, b); yield r < 16 && Math.sin(Math.atan2(b, a) * (rnd(i, j, 1) > .5 ? 1 : -1) + r * .62 + p) > .82; }
                case "fur" -> { int i = Math.floorDiv(x + y / 5, 7); float s = mod(y + 17 * rnd(i, 0, 1), 17); yield s < 10 && mod(x + y / 5f, 7) < 1.8f - s * .1f; }
                case "rings" -> mod((float) Math.hypot(x - 60 - 20 * p, y - 90), 12) < 1.8f;
                case "net" -> mod(x + y, 15) < 1.6f || mod(x - y, 15) < 1.6f;
                case "links" -> { int j = Math.floorDiv(y, 14); double d = Math.hypot((mod(x + j % 2 * 8, 16) - 8) * .75, mod(y, 14) - 7); yield d > 3.6 && d < 5.2; }
                case "marble" -> Math.abs(Math.sin(x * .05 + p + 2.2 * Math.sin(y * .045) + Math.sin((x + y) * .035))) < .09;
                case "lines" -> mod(x + y * .4f, 11) < 1.7f;
                case "hex" -> { double a = 18; int j = (int) Math.round(y / (a * .866)); float X = mod((float) (x + (j % 2 == 0 ? 0 : a / 2)), (float) a) - (float) a / 2; double Y = y - j * a * .866; yield Math.max(Math.abs(X), Math.abs(X) * .5 + Math.abs(Y) * .866) > a / 2 - 1; }
                default -> throw new IllegalArgumentException(kind);
            };
        }
    }

    /** All the kinds there are, for the test and the tools. */
    static boolean known(Stuff s) { return MARKS.contains(s.mark) && GRAINS.contains(s.grain); }
}
