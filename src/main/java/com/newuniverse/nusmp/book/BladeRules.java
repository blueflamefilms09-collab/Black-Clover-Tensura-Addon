package com.newuniverse.nusmp.book;

import java.util.Map;

/** Why: which pages wait for a blade, and for which one ({@link BladeNeeds}), without the game. Books and pages by registry path and page id. */
public final class BladeRules {
    private BladeRules() {}

    public enum Need {
        DWELLER("Demon-Dweller Sword"), DESTROYER("Demon-Destroyer Sword"), SLASHER("Demon-Slasher Katana");

        public final String title;
        Need(String title) { this.title = title; }
    }

    /** Asta's pages that are named after a later sword. The Demon-Slayer is the sword every Anti-Magic grimoire starts with, so its page (Black Divider) waits for nothing. */
    static final Map<String, Need> ANTI_MAGIC = Map.of("demon_slayer_slash", Need.DWELLER, "dweller_flight", Need.DWELLER, "causality_break", Need.DESTROYER,
            "infinite_slash", Need.SLASHER, "infinite_slash_equinox", Need.SLASHER);

    /** The page a new Anti-Magic holder starts with besides the first one: the first page belongs to the Demon-Dweller, and without a usable page the grimoire could never be mastered. */
    public static final String FIRST_PAGE = "black_divider";

    /** Null = the page waits for no blade. */
    public static Need of(String book, String page) { return "book_anti_magic".equals(book) ? ANTI_MAGIC.get(page) : null; }

    /** Do the later swords still come with full mastery? Yes with the rule off, and while no dungeon chance is set: otherwise nobody could ever get them. */
    public static boolean byMastery(boolean on, double chance) { return !on || chance <= 0; }

    /** The next sword a cleared dungeon would bring, in the order of the story; null when none is missing or the roll fails. */
    public static Need drop(double roll, double chance, java.util.Set<Need> missing) {
        if (roll >= chance) return null;
        for (Need n : Need.values()) if (missing.contains(n)) return n;
        return null;
    }
}
