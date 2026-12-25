package com.newuniverse.nusmp.grimoire;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The two open pages of one spell ({@code visual.spellPages}): on the left its picture, on the right its name in fine handwriting over the notes. Built from the magic's empty pages, the picture of the spell and the
 * letters, all drawn by tools/grimoire_revamp/spell_pages. In a devil's book nobody can read the name. Everything is levels like a design sheet ({@link CloverPainter#level}); {@link CloverPainter#pages} makes
 * the paper of it. Pure: no game classes.
 */
public final class SpellPage {
    private SpellPage() {}

    /** Dots a unit (the book's own picture has 2), and the size of both pages together. */
    public static final int S = 4, W = 192 * S, H = 128 * S;
    private static final int PAGE = W / 2;
    /** In a spell's picture: nothing of the empty page shows here. */
    static final byte WIPE = 7;
    /** The first of the 26 signs nobody can read. */
    private static final int DEVIL = 0xE000;

    /** The level a dot of a picture stands for. */
    public static byte level(int grey) { return grey == 200 ? WIPE : CloverPainter.level(grey); }

    /** The handwriting: one grey picture, and in {@code table} a line for each sign: its code, where it is, its size, where it starts from the pen, how far the pen moves on. The first line is the size of the letters. */
    public static final class Letters {
        private final byte[] grey;
        private final int width;
        private final float size;
        private final Map<Integer, int[]> signs = new HashMap<>();

        public Letters(byte[] grey, int width, List<String> table) {
            this.grey = grey; this.width = width; size = Float.parseFloat(table.get(0).trim());
            for (String line : table.subList(1, table.size())) {
                if (line.isBlank()) continue;
                String[] p = line.trim().split(" ");
                int[] v = new int[7];
                for (int i = 0; i < 7; i++) v[i] = Integer.parseInt(p[i + 1]);
                signs.put(Integer.parseInt(p[0]), v);
            }
        }

        public boolean knows(int c) { return signs.containsKey(c); }

        private int[] sign(int c) { int[] s = signs.get(c); return s == null ? signs.get((int) ' ') : s; }

        float length(String t) { float x = 0; for (int i = 0; i < t.length(); i++) x += sign(t.charAt(i))[6]; return x / size; }

        /** Writes {@code t} with its middle at (cx, cy), {@code px} dots big. */
        private void write(byte[] out, String t, float cx, float cy, float px) {
            float k = px / size, x = cx - length(t) * px / 2;
            for (int i = 0; i < t.length(); i++) {
                int[] g = sign(t.charAt(i));
                float x0 = x + g[4] * k, y0 = cy + g[5] * k;
                for (int y = (int) y0; y <= y0 + g[3] * k; y++) for (int px0 = (int) x0; px0 <= x0 + g[2] * k; px0++)
                    if (px0 >= PAGE && px0 < W && y >= 0 && y < H && ink(g, (px0 - x0) / k, (y - y0) / k, 1 / k) > .43f) out[y * W + px0] = 1;
                x += g[6] * k;
            }
        }

        /** How much ink lies in a square of {@code d} dots of the picture. */
        private float ink(int[] g, float x, float y, float d) {
            int n = 0, sum = 0;
            for (int j = (int) Math.floor(y); j < y + d; j++) for (int i = (int) Math.floor(x); i < x + d; i++, n++)
                if (i >= 0 && j >= 0 && i < g[2] && j < g[3]) sum += grey[(g[1] + j) * width + g[0] + i] & 255;
            return n == 0 ? 0 : sum / 255f / n;
        }
    }

    /** One line, or two about as long as each other. */
    static String[] lines(String title, Letters letters) {
        if (letters.length(title) * 62 <= PAGE * .74f) return new String[]{title};
        int best = -1;
        float most = Float.MAX_VALUE;
        for (int i = title.indexOf(' '); i > 0; i = title.indexOf(' ', i + 1)) {
            float l = Math.max(letters.length(title.substring(0, i)), letters.length(title.substring(i + 1)));
            if (l < most) { most = l; best = i; }
        }
        return best < 0 ? new String[]{title} : new String[]{title.substring(0, best), title.substring(best + 1)};
    }

    /** The same name in signs nobody can read; always the same ones for the same name, and never more than fit in big ones. */
    static String devil(String title) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < Math.min(12, title.length()); i++) b.append(Character.isLetterOrDigit(title.charAt(i)) ? (char) (DEVIL + (title.charAt(i) * 11 + i * 5) % 26) : ' ');
        return b.toString();
    }

    /**
     * @param blank  the magic's empty pages, {@link #W} x {@link #H} levels
     * @param pic    the picture of the spell, a square of levels ({@link #WIPE} = clean paper)
     */
    public static byte[] compose(byte[] blank, byte[] pic, Letters letters, String title, boolean devil) {
        byte[] out = blank.clone();
        int n = (int) Math.round(Math.sqrt(pic.length)), x0 = (PAGE - n) / 2, y0 = Math.round(H * .47f - n / 2f);
        for (int i = 0; i < pic.length; i++) if (pic[i] != 0) out[(y0 + i / n) * W + x0 + i % n] = pic[i] == WIPE ? 0 : pic[i];

        String[] text = lines(title, letters);
        float px = text.length == 1 ? 62 : 50, lead = px * .98f, top = 52;
        for (String t : text) px = Math.min(px, PAGE * .72f / letters.length(t));
        if (devil) for (int i = 0; i < text.length; i++) text[i] = devil(text[i]);
        int foot = Math.round(top + lead * text.length + 12);
        notes(out, foot + 24, title.hashCode());
        for (int i = 0; i < text.length; i++) letters.write(out, text[i], PAGE * 1.5f, top + lead * (i + .5f), devil ? Math.min(px, PAGE * .76f / letters.length(text[i])) : px);
        for (int x = Math.round(PAGE * 1.24f); x < PAGE * 1.76f; x++) out[foot * W + x] = out[(foot + 1) * W + x] = 1;
        for (int y = -7; y <= 7; y++) for (int x = -12; x <= 12; x++) if (Math.abs(x) / 12.6f + Math.abs(y) / 7f <= 1) out[(foot + y) * W + PAGE * 3 / 2 + x] = 1;
        return out;
    }

    /** Makes room for the name above row {@code from}, and brings the lines of the notes below it into this spell's own order. */
    private static void notes(byte[] out, int from, int seed) {
        List<int[]> rows = new ArrayList<>();
        int start = -1, y = 0;
        for (; y < H; y++) {
            boolean ink = false;
            for (int x = PAGE; x < W && !ink; x++) ink = out[y * W + x] == 1;
            if (ink && start < 0) start = y;
            if (!ink && start >= 0) {
                if (start >= from && y <= H * .86f) rows.add(new int[]{start, y});
                else for (int i = start; i < y; i++) for (int x = PAGE; x < W; x++) if (out[i * W + x] == 1) out[i * W + x] = 0;
                start = -1;
            }
        }
        if (rows.size() < 2) return;
        boolean[] ink = new boolean[W * H];
        for (int[] r : rows) for (int i = r[0] * W; i < r[1] * W; i++) if (i % W >= PAGE && out[i] == 1) { ink[i] = true; out[i] = 0; }
        List<int[]> order = new ArrayList<>(rows);
        java.util.Collections.shuffle(order, new java.util.Random(seed));
        int at = rows.get(0)[0];
        for (int k = 0; k < order.size(); k++) {
            int[] r = order.get(k);
            for (int i = r[0]; i < r[1]; i++, at++) for (int x = PAGE; x < W; x++) if (ink[i * W + x] && at < H) out[at * W + x] = 1;
            if (k + 1 < rows.size()) at += rows.get(k + 1)[0] - rows.get(k)[1];
        }
    }
}
