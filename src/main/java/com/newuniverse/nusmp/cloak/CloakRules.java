package com.newuniverse.nusmp.cloak;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/** What a player's own cloak is made of, as two numbers: the choices in one int, the 8 x 8 badge in one long (bit = row * 8 + column). Every number is a cloak once {@link #clean} has seen it. Pure. */
public final class CloakRules {
    private CloakRules() {}

    public static final int SHAPE = 0, PATTERN = 1, COLLAR = 2, CLASP = 3, CLOTH = 4, TRIM = 5, LINING = 6, THREAD = 7, UP = 8;
    private static final int[] AT = {0, 3, 5, 8, 11, 15, 19, 23, 27}, BITS = {3, 2, 3, 3, 4, 4, 4, 4, 1};
    /** The choices of the first four fields, as the files of tools/armour/older/cloak_export.py name them. */
    public static final String[][] NAMES = {{"short", "long", "two_points", "one_shoulder", "fur_mantle", "torn"}, {"plain", "woven", "stripes", "diamonds"}, {"none", "hood", "fur_hood", "fur_collar", "scarf"}, {"none", "button", "brooch", "cords", "rose"}};
    /** The dyes in the game's order. */
    public static final String[] DYES = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
    /** Eight ready badges: bull, clover, star, moon, flame, wave, rose, sword. */
    public static final long[] READY = {badge("g......g", "gg....gg", ".gggggg.", "..g..g..", "..gggg..", "...gg...", "..g..g..", "...gg..."), badge("..gg.gg.", ".gggggg.", ".gggggg.", "..gggg..", ".gg..gg.", "...gg...", "....gg..", "........"),
            badge("...gg...", "...gg...", "gggggggg", ".gggggg.", "..gggg..", ".gggggg.", ".gg..gg.", "gg....gg"), badge("..gggg..", ".ggg....", "ggg.....", "ggg.....", "ggg.....", "ggg....g", ".gggggg.", "..gggg.."),
            badge("...g....", "...gg...", "..ggg...", ".gggg.g.", ".gg.ggg.", "ggg..ggg", "gg....gg", ".gg..gg."), badge("........", "..ggg...", ".g...g..", "g..gg.g.", "g..g.g..", "g...gg.g", ".g....gg", "..gggggg"),
            badge("..gggg..", ".g....g.", "g..gg..g", "g.g.g..g", "g..gg.g.", ".g...g..", "..ggg...", "g..gg..g"), badge("......gg", ".....ggg", "....ggg.", "g..ggg..", ".gggg...", "..gg....", ".gggg...", "gg..g...")};
    /** Six finished cloaks for the creative menu and /multiverse cloak: the choices, then the ready badge (-1 none). */
    private static final int[][] SAMPLES = {{0, 0, 1, 1, 15, 14, 14, 1, 4}, {1, 3, 3, 2, 11, 0, 3, 0, 3}, {2, 1, 2, 2, 13, 4, 5, 4, 1}, {3, 0, 0, 0, 10, 6, 2, 4, -1}, {4, 2, 0, 3, 14, 4, 1, 4, 0}, {5, 0, 4, 0, 7, 8, 9, 9, 5}};
    public static final int SAMPLE_COUNT = SAMPLES.length, PLAIN = make(SAMPLES[0]);

    private static long badge(String... rows) { long b = 0; for (int i = 0; i < 64; i++) if (rows[i / 8].charAt(i % 8) != '.') b |= 1L << i; return b; }
    private static int make(int[] v) { int c = 0; for (int f = 0; f < 8; f++) c = with(c, f, v[f]); return c; }
    public static int sampleCut(int i) { return make(SAMPLES[i]); }
    public static long sampleBadge(int i) { int r = SAMPLES[i][8]; return r < 0 ? 0 : READY[r]; }

    public static int count(int field) { return field < 4 ? NAMES[field].length : field == UP ? 2 : 16; }
    public static int get(int cut, int field) { return cut >>> AT[field] & (1 << BITS[field]) - 1; }
    public static int with(int cut, int field, int value) { int m = (1 << BITS[field]) - 1 << AT[field]; return cut & ~m | value << AT[field] & m; }
    public static boolean hooded(int cut) { String c = NAMES[COLLAR][get(cut, COLLAR)]; return c.endsWith("hood"); }
    /** Whatever a client or a command sends: choices that do not exist become the first one, a hood is up only if there is one, other bits are dropped. */
    public static int clean(int cut) {
        int c = 0;
        for (int f = 0; f <= UP; f++) { int v = get(cut, f); if (v < count(f)) c = with(c, f, v); }
        return hooded(c) ? c : with(c, UP, 0);
    }
    /** The dyes a cloak needs, one of each colour in it; the thread only counts when there is a badge. */
    public static TreeSet<Integer> dyes(int cut, long badge) {
        TreeSet<Integer> s = new TreeSet<>(); for (int f = CLOTH; f <= (badge == 0 ? LINING : THREAD); f++) s.add(get(cut, f)); return s;
    }
    public static long flip(long badge) { long r = 0; for (int i = 0; i < 64; i++) if ((badge >>> i & 1) != 0) r |= 1L << i / 8 * 8 + 7 - i % 8; return r; }

    /** What sewing takes: a new cloak, or ({@code old} not null) the change of one: no wool, only the dyes and cores that were not in it. {@code back}: the cores that come out of it. */
    public record Need(int wool, int string, TreeSet<Integer> dyes, List<String> cores, List<String> back) {}
    public static Need need(int cut, long badge, List<String> cores, boolean change, int oldCut, long oldBadge, List<String> oldCores, int wool, int string) {
        TreeSet<Integer> dyes = dyes(cut, badge); List<String> in = new ArrayList<>(cores), back = new ArrayList<>();
        if (change) { dyes.removeAll(dyes(oldCut, oldBadge)); in.removeAll(oldCores); back.addAll(oldCores); back.removeAll(cores); }
        return new Need(change ? 0 : wool, string, dyes, in, back);
    }

    /** How far the lower cape hangs back while walking (radians, from the neck): never less than the heel of the leg behind, leg armour included, needs. */
    public static float lift(float swing, float amount) {
        double leg = 1.4 * amount * Math.abs(Math.cos(swing * .6662)), sin = Math.sin(leg), cos = Math.cos(leg);
        return (float) Math.max(.42 * amount, Math.atan2(13 * sin + 3 * cos - 2.4, 12 + 13 * cos - 3 * sin) * Math.min(1, amount * 8));
    }
}
