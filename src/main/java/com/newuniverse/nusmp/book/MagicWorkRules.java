package com.newuniverse.nusmp.book;

/** The numbers of {@link MagicWorkConfig}, without Minecraft: they wait for the owner's yes and are listed for them in docs/owner/grimoires/cotton_food_functions.md. Ticks; shares of the most mana one can have. */
public final class MagicWorkRules {
    private MagicWorkRules() {}

    /** Pages whose text gets a line more while their magic's switch is on ({@code anime_multiverse.page_work.<book>.<page>}). */
    public static final java.util.Set<String> PAGES = java.util.Set.of(
            "book_cotton/sheep_cook", "book_cotton/cotton_candy_snack", "book_cotton/sleeping_sheep_strike", "book_cotton/drowsy_wool_mist", "book_cotton/sleepy_sheep_parade", "book_cotton/ultimate_cotton",
            "book_cotton/cotton_ball_toss", "book_cotton/wool_volley",
            "book_food/glutton_s_banquet", "book_cotton/gluttons_banquet", "book_food/restoring_plate", "book_food/starving_rush", "book_food/fork_skewer", "book_food/carving_cleave", "book_food/food_strike",
            "book_food/pie_barrage", "book_food/ultimate_food",
            "book_blood/puppet_bloodflow", "book_blood/scaffold_of_fresh_blood", "book_blood/curse_breaking_blood_cocoon");

    /** The switch a page asks, or "". */
    public static String magic(String book, String page) {
        return switch (book) {
            case "book_cotton" -> page.equals("gluttons_banquet") || page.equals("gourmets_bite") ? "food" : "cotton";      // the two food pages of the cotton book
            case "book_food" -> "food";
            case "book_blood" -> "blood";
            default -> "";
        };
    }

    // ---------------------------------------------------------------- Cotton
    /** A plate of Sheep Cook and of Cotton Candy Snack. */
    public static final double PLATE_MANA = 0.10, SNACK_MANA = 0.02;
    /** Sheep that carry at once for one cast, and how far their friend may have walked meanwhile. */
    public static final int CARRIERS = 8;
    public static final double CARRY_REACH = 16;
    public static final int WOOL_HOLD = 30, WOOL_REST = 100, SLEEP_REST = 200;

    /** How long a page puts to sleep at most (the law of control cuts it: players 3 s, bosses 1 s, less when repeated), 0 = it does not. */
    public static int sleep(String page) {
        return switch (page) {
            case "sleeping_sheep_strike", "drowsy_wool_mist" -> 60;
            case "sleepy_sheep_parade" -> 80;
            case "ultimate_cotton" -> 100;
            default -> 0;
        };
    }

    /** The sleep comes this long after the page's LAST hit: a hit wakes, so a page that hits often must be over first. */
    public static int drowsy(String page) {
        return switch (page) { case "ultimate_cotton" -> 15; case "sleepy_sheep_parade" -> 30; default -> 5; };
    }

    public static boolean sticks(String page) { return page.equals("cotton_ball_toss") || page.equals("wool_volley"); }

    /** May it be put to sleep (or held) again? {@code rest} is when its rest ends. */
    public static boolean rested(long now, long rest) { return now >= rest; }

    // ---------------------------------------------------------------- Food
    /** A flying spell the banquet swallows, one the fork or the knife spears, one in the Ultimate, and a friend's warm plate. */
    public static final double BANQUET_MANA = 0.05, SPEARED_MANA = 0.03, FEAST_MANA = 0.05, WARM_PLATE_MANA = 0.03;
    public static final float BITE_HEAL = 2f, SERVED_BACK = 4f, FED_PIES = 1.3f;
    /** A meal: it lasts this long after the last bite, gives mana for so many spells, and so many can be served back. Fork and knife spear at most so many in one cast. */
    public static final int FED = 300, PAID_SPELLS = 6, STOCK = 3, CUTLERY = 3, FEAST_SPELLS = 6;

    /** How many of {@code n} more spells give mana when {@code paid} did in this meal. */
    public static int pays(int paid, int n) { return Math.max(0, Math.min(n, PAID_SPELLS - paid)); }

    /** The share of the FOE's mana a hit of the page takes. */
    public static double bite(String page) {
        return switch (page) { case "starving_rush" -> 0.03; case "fork_skewer", "carving_cleave" -> 0.02; default -> 0; };
    }

    // ---------------------------------------------------------------- Blood
    /** A puppet: at most so long (players: the law of control says 60), a step in blocks a tick, a blow every beat on somebody within reach, the caster at most so far away. */
    public static final int PUPPET_MAX = 60, PUPPET_BEAT = 20;
    public static final double PUPPET_STEP = 0.18, PUPPET_REACH = 2.5, PUPPET_LEASH = 20;
    public static final float PUPPET_BLOW = 4f;
    /** The net: as long as its drawing stands, held for so long, so many foes in one cast. */
    public static final int NET_TICKS = 100, NET_HOLD = 60, NET_FOES = 6;
    public static final double COCOON_REACH = 16;
    public static final float COCOON_HEAL = 0.25f;

    /** What sets a puppet free at once. */
    public static boolean free(boolean inWater, boolean antiMagic, double far, boolean seen) { return inWater || antiMagic || far > PUPPET_LEASH || !seen; }
}
