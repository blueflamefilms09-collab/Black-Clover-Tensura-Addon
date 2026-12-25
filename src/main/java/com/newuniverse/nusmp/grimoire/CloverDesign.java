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
public record CloverDesign(String name, String body, String leather, boolean great) {
    static final String RESOURCE = "/assets/anime_multiverse/grimoire_clover/designs.txt";
    private static volatile Map<String, CloverDesign> all;

    /** True while this book wears its redrawn cover: one great picture round the emblem. */
    boolean redrawn() { return great && BookPalette.fitted; }

    /** The sheet this book is painted from (textures/grimoire_clover/&lt;sheet&gt;.png); a redrawn cover keeps the one of before in old/. */
    public String sheet() { return great && !BookPalette.fitted ? "old/" + name : name; }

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
                    if (t.length >= 3 && !t[0].startsWith("#")) m.put(t[0], new CloverDesign(t[0], t[1], t[2], t.length > 3 && t[3].equals("great")));
                }
            }
        } catch (IOException broken) {
            m.clear();
        }
        return all = m;
    }

    /** The design of a magic, or null. */
    public static CloverDesign ofMagic(String magic) { return magic == null ? null : all().get(magic.toLowerCase(Locale.ROOT)); }

    /** The design of a book: its owner's own sheet, else its magic's (a fused book: the first parent's). Null = none, draw the look of before. */
    public static CloverDesign of(BookLook look) {
        if (look.canon() != null) {
            CloverDesign own = all().get("canon_" + look.canon().id().toLowerCase(Locale.ROOT));
            if (own != null) return own;
            if (look.magic().isEmpty()) return ofMagic(look.canon().magic);
        }
        String[] parents = FusionDesign.parents(look.fusion());
        return ofMagic(parents == null ? look.magic() : parents[0]);
    }

    /** The second parent's design of a fused book (its other half), or null. */
    public static CloverDesign second(BookLook look) {
        String[] parents = look.canon() != null ? null : FusionDesign.parents(look.fusion());
        return parents == null ? null : ofMagic(parents[1]);
    }
}
