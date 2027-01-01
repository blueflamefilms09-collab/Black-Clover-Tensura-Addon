package com.newuniverse.nusmp.spirithold;

import java.util.Set;

/** Why (owner): the spells and the summon of an elemental spirit belong only to who really holds that spirit. Pure rules, no Minecraft types. */
public final class SpiritHoldRules {
    private SpiritHoldRules() {}

    public static final double SCROLL_CHANCE = 0.10;

    /** The four elemental spirits: the name of {@code SpiritSlots}, the Tensura element, the grimoire, and the pages of that grimoire that are the spirit's own. */
    public enum Spirit {
        SALAMANDER("Salamander", "FLAME", "book_fire", Set.of("salamanders_breath")),
        UNDINE("Undine", "WATER", "book_water", Set.of()),
        SYLPH("Sylph", "WIND", "book_wind", Set.of("spirit_storm", "spirit_of_zephyr", "sylphs_breath", "spirits_hushed_dance", "liable_tempest", "spirit_of_boreas", "spirit_of_euros", "spirit_of_notos",
                "saint_spirit_of_zephyr")),
        GNOME("Gnome", "EARTH", "book_earth", Set.of());

        public final String title, element, book;
        public final Set<String> pages;

        Spirit(String title, String element, String book, Set<String> pages) {
            this.title = title;
            this.element = element;
            this.book = book;
            this.pages = pages;
        }

        public String scrollId() { return "spirit_scroll_" + title.toLowerCase(java.util.Locale.ROOT); }
    }

    public static Spirit byName(String name) {
        for (Spirit s : Spirit.values()) if (s.title.equalsIgnoreCase(name)) return s;
        return null;
    }

    public static Spirit ofBook(String bookPath) {
        for (Spirit s : Spirit.values()) if (s.book.equals(bookPath)) return s;
        return null;
    }

    /** The spirit a grimoire page belongs to, or null for an ordinary page. */
    public static Spirit ofPage(String bookPath, String pageId) {
        Spirit s = ofBook(bookPath);
        return s != null && s.pages.contains(pageId) ? s : null;
    }

    /** A spirit chooses one mage: the slot decides, and only a free slot leaves it to the bond on record or to a Tensura spirit of that element. */
    public static boolean held(boolean slotMine, boolean slotTaken, boolean bondOnRecord, boolean tensuraSpirit) {
        return slotMine || !slotTaken && (bondOnRecord || tensuraSpirit);
    }

    /** One roll for a cleared dungeon: the scroll's spirit, or null. {@code which} picks among the four with equal chance. */
    public static Spirit drop(double roll, double chance, int which) {
        return roll < chance ? Spirit.values()[Math.floorMod(which, Spirit.values().length)] : null;
    }
}
