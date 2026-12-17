package com.newuniverse.nusmp.shishou.system;

/**
 * Why (owner, lane shinso-ui, item 7): the Library has a point. Its bookshelf holds {@link #BOOKS} books; opening one shows the two skills it can teach, and STUDYING it (the server decides) may teach one of them. Every skill is a
 * small, bounded gift to the wielder's System: cheaper casts, shorter rests, more Authority from meals, or a one-time gift of Evolution points or mastery. Studying costs {@link #STUDY_COST} Evolution points and the desk rests
 * {@link #STUDY_REST_TICKS} ticks (five minutes) after each try; a try teaches with {@link #CHANCE_PERCENT} % and the {@link #PITY}th failure in a row always does, so nobody is stuck. The numbers are pure (no game
 * classes) and tested; the state is three longs in the world record ({@code libL}, {@code libR}, {@code libP}), saved with the rest of the System.
 */
public final class SystemLibraryRules {
    private SystemLibraryRules() {}

    public static final int BOOKS = 8, SKILLS_PER_BOOK = 2, STUDY_COST = 2, CHANCE_PERCENT = 50, PITY = 2;
    public static final long STUDY_REST_TICKS = 6000L;
    /** The ceilings of the sums, so the gifts stay small however many books are read. */
    public static final int MAX_COST_CUT = 25, MAX_REST_CUT = 25, MAX_AUTH_BOOST = 50;

    /** What a library skill does. COST / REST / AUTH are percentages that stack up to their ceilings; POINTS and MASTERY are paid once when the skill is learned. */
    public enum Kind { COST, REST, AUTH, POINTS, MASTERY }

    public record Skill(String name, Kind kind, int value, String text) {}

    public record Book(String id, String title, String tag, String lore, Skill a, Skill b) {
        public Skill skill(int i) { return i == 0 ? a : b; }
    }

    private static final Book[] SHELF = {
            new Book("quiet_edge", "Codex of the Quiet Edge", "EDG", "A swordsman's notes on cutting without a sound. Shishou has read it a hundred times and still finds a new margin.",
                    new Skill("Edge Memory", Kind.REST, 5, "Every cast rests 5% less."), new Skill("Honed Return", Kind.COST, 5, "Every cast costs 5% less Authority.")),
            new Book("ledger_stars", "Ledger of Stars", "STR", "Who gave what to whom, written in starlight. Whoever keeps the ledger keeps the Authority.",
                    new Skill("Star Tithe", Kind.AUTH, 10, "Meals give 10% more Authority."), new Skill("Tithe Ledger", Kind.AUTH, 10, "Meals give another 10% Authority.")),
            new Book("treatise_thought", "Treatise on Thought", "THT", "How one mind runs as two, and why the second always speaks first.",
                    new Skill("Margin Notes", Kind.REST, 5, "Every cast rests 5% less."), new Skill("Index of Minds", Kind.COST, 5, "Every cast costs 5% less Authority.")),
            new Book("folded_space", "Atlas of Folded Space", "SPC", "Maps that fold, doors that open sideways, a coastline drawn on the inside of a cuff.",
                    new Skill("Folded Margins", Kind.REST, 5, "Every cast rests 5% less."), new Skill("Pocket Map", Kind.COST, 5, "Every cast costs 5% less Authority.")),
            new Book("evolutions", "Chronicle of Evolutions", "EVO", "Every form the sword ever took, and the order she chose them in.",
                    new Skill("Foreword", Kind.POINTS, 3, "A gift of 3 Evolution points."), new Skill("Afterword", Kind.POINTS, 3, "A gift of 3 Evolution points.")),
            new Book("void_bestiary", "Bestiary of the Void", "VOD", "What lives where the record ends, drawn by someone who did not come back to correct it.",
                    new Skill("Known Enemies", Kind.MASTERY, 3, "The Shinso System mastery grows by 3%."), new Skill("Naming the Dark", Kind.AUTH, 10, "Meals give 10% more Authority.")),
            new Book("tithe_of_ash", "Tithe of Ash", "ASH", "The price of every flame, itemised. Short, bitter and very accurate.",
                    new Skill("Cheap Fire", Kind.COST, 5, "Every cast costs 5% less Authority."), new Skill("Slow Embers", Kind.REST, 5, "Every cast rests 5% less.")),
            new Book("lady_letters", "The Lady's Letters", "LAD", "Notes she left for whoever came after. They read as if she knew you would be the one.",
                    new Skill("A Kind Word", Kind.POINTS, 3, "A gift of 3 Evolution points."), new Skill("A Steady Hand", Kind.MASTERY, 3, "The Shinso System mastery grows by 3%."))};

    public static Book book(int i) { return i >= 0 && i < SHELF.length ? SHELF[i] : null; }

    /** The bit of a library skill in the learned mask: book * 2 + index. */
    public static long bit(int book, int skill) { return 1L << (book * SKILLS_PER_BOOK + skill); }

    public static boolean learned(long mask, int book, int skill) { return (mask & bit(book, skill)) != 0L; }

    public static int learnedIn(long mask, int book) { return (learned(mask, book, 0) ? 1 : 0) + (learned(mask, book, 1) ? 1 : 0); }

    public static int learnedCount(long mask) { return Long.bitCount(mask & ((1L << (BOOKS * SKILLS_PER_BOOK)) - 1L)); }

    private static int sum(long mask, Kind k) {
        int s = 0;
        for (int b = 0; b < SHELF.length; b++) for (int i = 0; i < SKILLS_PER_BOOK; i++) if (learned(mask, b, i) && SHELF[b].skill(i).kind() == k) s += SHELF[b].skill(i).value();
        return s;
    }

    /** The Authority cost of a cast after the library: cut by the learned percentages (never by more than the ceiling), never below one. */
    public static long discounted(long cost, long mask) { return Math.max(1L, cost * (100 - Math.min(MAX_COST_CUT, sum(mask, Kind.COST))) / 100L); }

    /** The factor on a cast's rest: 1 with nothing learned, down to 0.75. */
    public static double restFactor(long mask) { return (100 - Math.min(MAX_REST_CUT, sum(mask, Kind.REST))) / 100.0; }

    /** The Authority a meal gives after the library: boosted by the learned percentages, up to +50%. */
    public static long boostedGain(long gain, long mask) { return gain * (100 + Math.min(MAX_AUTH_BOOST, sum(mask, Kind.AUTH))) / 100L; }

    /** One study try. {@code roll} is 0..99 (from the server's random), {@code fails} the failures in a row so far. */
    public static boolean teaches(int roll, int fails) { return fails >= PITY || roll < CHANCE_PERCENT; }

    /** The skill a successful try teaches: the first not-yet-learned one when {@code pick} is 0, the second when 1 (falls back to the other); -1 when the book is already read through. */
    public static int pickSkill(long mask, int book, int pick) {
        boolean a = learned(mask, book, 0), b = learned(mask, book, 1);
        if (a && b) return -1;
        if (a) return 1;
        if (b) return 0;
        return pick == 0 ? 0 : 1;
    }

    /** Why a study cannot happen now (or null): the book, its rest and the points. */
    public static String refusal(int book, long mask, int points, long now, long readyAt) {
        if (book < 0 || book >= BOOKS) return "No such book.";
        if (learnedIn(mask, book) >= SKILLS_PER_BOOK) return "You have read this book through.";
        if (now < readyAt) return "The desk is resting (" + SystemRules.seconds(readyAt - now) + " s).";
        if (points < STUDY_COST) return "Studying costs " + STUDY_COST + " Evolution points (you have " + points + ").";
        return null;
    }
}
