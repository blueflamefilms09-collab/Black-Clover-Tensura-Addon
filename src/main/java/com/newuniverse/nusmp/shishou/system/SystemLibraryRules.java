package com.newuniverse.nusmp.shishou.system;

/**
 * Why (owner, lane shinso-ui, item 7): the Library has a point. Its bookshelf holds {@link #BOOKS} books; opening one shows the two skills it can teach, and STUDYING it (the server decides) may teach one of them. Every skill is a
 * small, bounded gift to the wielder's System: cheaper casts, shorter rests, more Authority from meals, or a one-time gift of Evolution points or mastery. Studying costs {@link #STUDY_COST} Evolution points and the desk rests
 * {@link #STUDY_REST_TICKS} ticks (five minutes) after each try; a try teaches with {@link #CHANCE_PERCENT} % and the {@link #PITY}th failure in a row always does, so nobody is stuck. The numbers are pure (no game
 * classes) and tested; the state is three longs in the world record ({@code libL}, {@code libR}, {@code libP}), saved with the rest of the System.
 */
public final class SystemLibraryRules {
    private SystemLibraryRules() {}

    public static final int BOOKS = 28, SKILLS_PER_BOOK = 2, STUDY_COST = 2, CHANCE_PERCENT = 50, PITY = 2;
    public static final long STUDY_REST_TICKS = 6000L;
    /** The ceilings of the sums, so the gifts stay small however many books are read. */
    public static final int MAX_COST_CUT = 25, MAX_REST_CUT = 25, MAX_AUTH_BOOST = 50, MAX_DAMAGE_BOOST = 30, MAX_GUARD_BOOST = 25;

    /** What a library skill does. COST / REST / AUTH are percentages that stack up to their ceilings; POINTS and MASTERY are paid once when the skill is learned. */
    public enum Kind { COST, REST, AUTH, POINTS, MASTERY, DAMAGE, GUARD }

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
                    new Skill("A Kind Word", Kind.POINTS, 3, "A gift of 3 Evolution points."), new Skill("A Steady Hand", Kind.MASTERY, 3, "The Shinso System mastery grows by 3%.")),
            // shinso rework (owner, 2026-12-19): twenty more books, appended (bits are positions: never reorder)
            new Book("keen_edges", "Primer of Keen Edges", "KEN", "How to put an edge on a thing that has none. The margins are all wrong and all useful.",
                    new Skill("Sharpened Casts", Kind.DAMAGE, 5, "Every cast hits 5% harder."), new Skill("Steady Draw", Kind.REST, 5, "Every cast rests 5% less.")),
            new Book("duelling_ledger", "Duelling Ledger", "DUL", "Forty duels, each with the moment it was won written beside it.",
                    new Skill("Winning Beat", Kind.DAMAGE, 5, "Every cast hits 5% harder."), new Skill("Patience", Kind.COST, 5, "Every cast costs 5% less Authority.")),
            new Book("war_of_thirty", "The War of Thirty Casts", "WAR", "One long battle told cast by cast. The author kept the count.",
                    new Skill("Opening Volley", Kind.DAMAGE, 5, "Every cast hits 5% harder."), new Skill("Last Word", Kind.MASTERY, 3, "The Shinso System mastery grows by 3%.")),
            new Book("bulwark_manual", "Bulwark Manual", "BUL", "A builder's guide to walls that forgive mistakes.",
                    new Skill("Forgiving Walls", Kind.GUARD, 5, "Forecast predicts 5% more hits."), new Skill("Well-laid Stone", Kind.COST, 5, "Every cast costs 5% less Authority.")),
            new Book("book_of_shields", "Book of Shields", "SHI", "Every shield ever raised, ranked by how often it was dented.",
                    new Skill("Raised in Time", Kind.GUARD, 5, "Forecast predicts 5% more hits."), new Skill("Dented, Not Broken", Kind.REST, 5, "Every cast rests 5% less.")),
            new Book("quiet_guard", "The Quiet Guard", "QGU", "About the ones who stand watch and are never thanked.",
                    new Skill("Watchful Eye", Kind.GUARD, 5, "Forecast predicts 5% more hits."), new Skill("Thanks, Late", Kind.POINTS, 2, "A gift of 2 Evolution points.")),
            new Book("aegis_atlas", "Atlas of Aegises", "AEG", "Maps of places where nothing could get through.",
                    new Skill("Closed Gate", Kind.GUARD, 5, "Forecast predicts 5% more hits."), new Skill("Held Line", Kind.DAMAGE, 5, "Every cast hits 5% harder.")),
            new Book("flame_grammar", "Grammar of Flame", "FLM", "Verbs, nouns and the long word for 'too much fire'.",
                    new Skill("Clean Burn", Kind.DAMAGE, 5, "Every cast hits 5% harder."), new Skill("Small Embers", Kind.COST, 5, "Every cast costs 5% less Authority.")),
            new Book("tide_and_gale", "Tide and Gale", "TID", "Water and wind argued in the margins. Wind usually won.",
                    new Skill("Fair Wind", Kind.REST, 5, "Every cast rests 5% less."), new Skill("Rising Tide", Kind.DAMAGE, 5, "Every cast hits 5% harder.")),
            new Book("lexicon_of_light", "Lexicon of Light", "LEX", "A dictionary for a language that is mostly brightness.",
                    new Skill("Bright Word", Kind.DAMAGE, 5, "Every cast hits 5% harder."), new Skill("Plain Speech", Kind.MASTERY, 3, "The Shinso System mastery grows by 3%.")),
            new Book("chain_of_skills", "The Chain of Skills", "CHN", "Skills that lead to skills that lead to skills. Do not start at the end.",
                    new Skill("First Link", Kind.COST, 5, "Every cast costs 5% less Authority."), new Skill("Second Link", Kind.REST, 5, "Every cast rests 5% less.")),
            new Book("borrowed_hands", "Borrowed Hands", "BOR", "Who may lend a skill, who may borrow it, and what it costs the lender.",
                    new Skill("Open Palm", Kind.AUTH, 10, "Meals give 10% more Authority."), new Skill("Fair Loan", Kind.POINTS, 2, "A gift of 2 Evolution points.")),
            new Book("tithe_book", "The Tithe Book", "TIT", "Authority is earned, spent, forgiven. In that order.",
                    new Skill("Rounded Sums", Kind.AUTH, 10, "Meals give 10% more Authority."), new Skill("Forgiven Debt", Kind.COST, 5, "Every cast costs 5% less Authority.")),
            new Book("ladys_accounts", "The Lady's Accounts", "ACC", "Neat columns in her handwriting. She was never once short.",
                    new Skill("Balanced Books", Kind.AUTH, 10, "Meals give 10% more Authority."), new Skill("Spare Change", Kind.POINTS, 2, "A gift of 2 Evolution points.")),
            new Book("ranks_and_stones", "Ranks and Stones", "RNK", "Stone value, rank, points. A table you could live by.",
                    new Skill("Stone Sense", Kind.MASTERY, 3, "The Shinso System mastery grows by 3%."), new Skill("Rank Notes", Kind.POINTS, 2, "A gift of 2 Evolution points.")),
            new Book("second_form", "On the Second Form", "SEC", "Every skill that ever became something more, and what it gave up.",
                    new Skill("Becoming", Kind.MASTERY, 3, "The Shinso System mastery grows by 3%."), new Skill("Giving Up", Kind.COST, 5, "Every cast costs 5% less Authority.")),
            new Book("forms_of_steel", "Forms of Steel", "FOS", "A swordsmith's catalogue: every shape a blade can hold.",
                    new Skill("Held Shape", Kind.REST, 5, "Every cast rests 5% less."), new Skill("Honest Metal", Kind.DAMAGE, 5, "Every cast hits 5% harder.")),
            new Book("katana_notes", "Notes on the Katana", "KAT", "Slimmer, curved, single-edged. The notes say 'quicker', underlined twice.",
                    new Skill("Quick Draw", Kind.REST, 5, "Every cast rests 5% less."), new Skill("Clean Cut", Kind.DAMAGE, 5, "Every cast hits 5% harder.")),
            new Book("spear_and_reach", "The Spear and Its Reach", "SPR", "Why distance is a kind of armour.",
                    new Skill("Long Reach", Kind.DAMAGE, 5, "Every cast hits 5% harder."), new Skill("Safe Distance", Kind.GUARD, 5, "Forecast predicts 5% more hits.")),
            new Book("worn_as_armour", "Worn as Armour", "WRN", "A chapter on being worn, written by something that enjoyed it.",
                    new Skill("Plate and Seam", Kind.GUARD, 5, "Forecast predicts 5% more hits."), new Skill("Cat-eared Joke", Kind.MASTERY, 3, "The Shinso System mastery grows by 3%."))};

    /** The shelf layout: seven rows of four, one concept per row (display order; a book's id and bits never move). */
    public static final String[] ROWS = {"Combat", "Defence", "Magic", "Skills", "Authority", "Evolution", "Forms"};
    public static final int[] LAYOUT = {0, 8, 9, 10, 11, 12, 13, 14, 6, 15, 16, 17, 2, 3, 18, 19, 1, 7, 20, 21, 4, 5, 22, 23, 24, 25, 26, 27};
    public static final int PER_ROW = 4;

    public static Book book(int i) { return i >= 0 && i < SHELF.length ? SHELF[i] : null; }

    /** The bit of a library skill in the learned mask: book * 2 + index. */
    public static long bit(int book, int skill) { return 1L << (book * SKILLS_PER_BOOK + skill); }

    public static boolean learned(long mask, int book, int skill) { return (mask & bit(book, skill)) != 0L; }

    public static int learnedIn(long mask, int book) { return (learned(mask, book, 0) ? 1 : 0) + (learned(mask, book, 1) ? 1 : 0); }

    public static int learnedCount(long mask) { return Long.bitCount(mask & ((1L << (BOOKS * SKILLS_PER_BOOK)) - 1L)); }

    /** Cast damage bonus (percent, up to {@link #MAX_DAMAGE_BOOST}) and the Forecast bonus (percent points, up to {@link #MAX_GUARD_BOOST}) the learned skills give. */
    public static int damageBoost(long mask, int[] xp) { return Math.min(MAX_DAMAGE_BOOST, sum(mask, xp, Kind.DAMAGE)); }

    public static int guardBoost(long mask, int[] xp) { return Math.min(MAX_GUARD_BOOST, sum(mask, xp, Kind.GUARD)); }

    public static int damageBoost(long mask) { return Math.min(MAX_DAMAGE_BOOST, sum(mask, Kind.DAMAGE)); }

    public static int guardBoost(long mask) { return Math.min(MAX_GUARD_BOOST, sum(mask, Kind.GUARD)); }

    /** XP (owner, 2026-12-19): every learned skill levels up. XP 0..{@link #MAX_XP}; a point of Evolution puts {@link #XP_PER_POINT} in; a study teaches level 1 (XP {@link #THRESH}[0]); the effect of a skill is its value times its level (the ceilings above still hold). */
    public static final int XP_PER_POINT = 5, MAX_XP = 150, MAX_LEVEL = 5, SKILLS = BOOKS * SKILLS_PER_BOOK;
    public static final int[] THRESH = {10, 30, 60, 100, 150};

    /** The level of a skill with this much XP (0 = not learned yet). */
    public static int levelOf(int xp) { int l = 0; for (int t : THRESH) if (xp >= t) l++; return l; }

    /** XP the next level needs (the max when at the top). */
    public static int nextAt(int xp) { for (int t : THRESH) if (xp < t) return t; return MAX_XP; }

    public static int skillIndex(int book, int skill) { return book * SKILLS_PER_BOOK + skill; }

    /** The level of skill {@code idx} for a learned mask and an XP table (a missing table or a missing entry = level 1 for a learned skill). */
    public static int levelAt(long mask, int[] xp, int idx) {
        if (idx < 0 || idx >= SKILLS || (mask >>> idx & 1L) == 0L) return 0;
        return Math.max(1, xp == null || idx >= xp.length ? 1 : levelOf(xp[idx]));
    }

    private static int sum(long mask, Kind k) { return sum(mask, null, k); }

    private static int sum(long mask, int[] xp, Kind k) {
        int s = 0;
        for (int b = 0; b < SHELF.length; b++) for (int i = 0; i < SKILLS_PER_BOOK; i++) if (learned(mask, b, i) && SHELF[b].skill(i).kind() == k) s += SHELF[b].skill(i).value() * levelAt(mask, xp, skillIndex(b, i));
        return s;
    }

    /** The Authority cost of a cast after the library: cut by the learned percentages (never by more than the ceiling), never below one. */
    public static long discounted(long cost, long mask, int[] xp) { return Math.max(1L, cost * (100 - Math.min(MAX_COST_CUT, sum(mask, xp, Kind.COST))) / 100L); }

    public static long discounted(long cost, long mask) { return Math.max(1L, cost * (100 - Math.min(MAX_COST_CUT, sum(mask, Kind.COST))) / 100L); }

    /** The factor on a cast's rest: 1 with nothing learned, down to 0.75. */
    public static double restFactor(long mask, int[] xp) { return (100 - Math.min(MAX_REST_CUT, sum(mask, xp, Kind.REST))) / 100.0; }

    public static double restFactor(long mask) { return (100 - Math.min(MAX_REST_CUT, sum(mask, Kind.REST))) / 100.0; }

    /** The Authority a meal gives after the library: boosted by the learned percentages, up to +50%. */
    public static long boostedGain(long gain, long mask, int[] xp) { return gain * (100 + Math.min(MAX_AUTH_BOOST, sum(mask, xp, Kind.AUTH))) / 100L; }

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
