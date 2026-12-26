package com.newuniverse.nusmp.grimoire;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The clover grimoires (docs/owner/grimoires/LANE_NOTES.md, {@code visual.cloverGrimoires}): which design a book wears. Every magic has a sheet of its own (textures/grimoire_clover/&lt;name&gt;.png: cover, back, two pages,
 * spine, spell circle, painted by tools/blender/grimoire_designs.py), a kind of book (body) and a leather; a few named owners who share their magic with somebody have a sheet for themselves. Pure: no game classes.
 */
public record CloverDesign(String name, String body, String leather, boolean great, boolean own, int cover, int metal, int second, int third, int fourth, int fifth, int emblem, float dx, float dy, float size) {
    static final String RESOURCE = "/assets/anime_multiverse/grimoire_clover/designs.txt";
    private static volatile Map<String, CloverDesign> all;

    /** True while this book wears its redrawn cover: one great picture round the emblem. */
    boolean redrawn() { return (great || own) && BookPalette.fitted; }

    /** The same with another second colour. */
    CloverDesign inlaid(int colour) { return new CloverDesign(name, body, leather, great, own, cover, metal, colour, third, fourth, fifth, emblem, dx, dy, size); }

    /** The sheet this book is painted from (textures/grimoire_clover/&lt;sheet&gt;.png); all but the {@code own} ones keep the sheet of before (cover and pages) in old/. */
    public String sheet() { return own || BookPalette.fitted ? name : "old/" + name; }

    /** The magics that are written in sigils (owner): only their open books stand in a spell circle. */
    private static final java.util.Set<String> SIGILS = java.util.Set.of("sealing", "time", "curse_warding");

    public static boolean sigil(BookLook look) {
        String[] parents = FusionDesign.parents(look.fusion());
        return SIGILS.contains(look.magic().toLowerCase(Locale.ROOT)) || parents != null && (SIGILS.contains(parents[0].toLowerCase(Locale.ROOT)) || SIGILS.contains(parents[1].toLowerCase(Locale.ROOT)));
    }

    /** Every design by name; empty if the file is missing (then the books keep the look of before). */
    public static Map<String, CloverDesign> all() {
        Map<String, CloverDesign> m = all;
        if (m != null) return m;
        m = new HashMap<>();
        try (InputStream in = CloverDesign.class.getResourceAsStream(RESOURCE)) {
            if (in != null) {
                BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                for (String line; (line = r.readLine()) != null; ) {
                    String[] t = line.strip().split("\\s+");
                    if (t.length >= 3 && !t[0].startsWith("#")) m.put(t[0], new CloverDesign(t[0], t[1], t[2], t.length > 3 && t[3].equals("great"), t.length > 3 && t[3].equals("own"), rgb(t, 4), rgb(t, 5), rgb(t, 6), rgb(t, 7), rgb(t, 8), rgb(t, 9), rgb(t, 10), num(t, 11, 0), num(t, 12, 0), num(t, 13, 1)));
                }
            }
        } catch (IOException broken) {
            m.clear();
        }
        return all = m;
    }

    private static int rgb(String[] t, int i) { return t.length > i && !t[i].equals("-") ? Integer.parseInt(t[i], 16) : -1; }

    private static float num(String[] t, int i, float or) { return t.length > i ? Float.parseFloat(t[i]) : or; }

    /** The front of a book in this design: where its leaves lie (some owners' are small or off the middle, {@code size} 0 = that book has none) and whether its metal stands up from the leather. */
    public CloverDraw.Front front(String body, String emblem) {
        boolean now = redrawn();
        return new CloverDraw.Front(body, emblem, now ? dx : 0, now ? dy : 0, now ? size : 1, now);
    }

    /** The book of a named owner that was drawn after their own (canon_&lt;id&gt; in designs.txt: with its leather, metal and second colour), or null; {@code own} ones have no older sheet and go with {@code visual.greatCovers}. */
    static CloverDesign ofOwner(CanonBook canon) {
        CloverDesign d = canon == null ? null : all().get("canon_" + canon.id().toLowerCase(Locale.ROOT));
        return d == null || d.own && !BookPalette.fitted ? null : d;
    }

    /** The design of a magic, or null. */
    public static CloverDesign ofMagic(String magic) { return magic == null ? null : all().get(magic.toLowerCase(Locale.ROOT)); }

    /** The design of a book: its owner's own sheet, else its magic's (a fused book: a new one made of its two parents', {@link CoverMaker}). Null = none, draw the look of before. */
    public static CloverDesign of(BookLook look) {
        if (look.canon() != null) {
            CloverDesign own = ofOwner(look.canon());
            if (own != null) return own;
            if (look.magic().isEmpty()) return ofMagic(look.canon().magic);
        }
        String[] parents = FusionDesign.pair(look.fusion());
        CloverDesign lead = ofMagic(parents == null ? look.magic() : parents[0]);
        return parents == null || lead == null || !BookPalette.fitted || ofMagic(parents[1]) == null ? lead : CoverMaker.design(lead, parents);
    }

    /** The second parent's design of a fused book (its other half), or null. */
    public static CloverDesign second(BookLook look) {
        String[] parents = look.canon() != null ? null : FusionDesign.pair(look.fusion());
        return parents == null ? null : ofMagic(parents[1]);
    }
}
