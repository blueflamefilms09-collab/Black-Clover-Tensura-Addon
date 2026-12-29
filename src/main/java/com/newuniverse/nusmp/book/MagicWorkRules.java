package com.newuniverse.nusmp.book;

/** The numbers of {@link MagicWorkConfig}, without Minecraft: they wait for the owner's yes and are listed for them in docs/owner/grimoires/cotton_food_functions.md. Ticks; shares of the most mana one can have. */
public final class MagicWorkRules {
    private MagicWorkRules() {}

    /** Pages whose text gets a line more while their magic's switch is on ({@code anime_multiverse.page_work.<book>.<page>}). */
    public static final java.util.Set<String> PAGES = java.util.Set.of(
            "book_cotton/sheep_cook", "book_cotton/cotton_candy_snack", "book_cotton/sleeping_sheep_strike", "book_cotton/drowsy_wool_mist", "book_cotton/sleepy_sheep_parade", "book_cotton/ultimate_cotton",
            "book_cotton/cotton_ball_toss", "book_cotton/wool_volley");

    /** The switch a page asks, or "". */
    public static String magic(String book, String page) { return book.equals("book_cotton") ? "cotton" : ""; }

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
}
