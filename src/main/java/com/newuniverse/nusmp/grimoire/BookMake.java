package com.newuniverse.nusmp.grimoire;

/**
 * How one owner's clover grimoire was made and how it was treated, so two books of the same magic differ: the owner's class and the rarity decide the shape and the finish, the class and the owner's own roll
 * decide the condition, and the magic decides what the damage looks like (fire is singed, ice rimed, a devil's book cracked). Looks only. Pure: no game classes.
 *
 * @param wear   0 pristine, 1 handled, 2 worn, 3 ruined; -1 = the design as it is drawn (named owners' books, books nobody owns)
 * @param grade  0 common .. 3 legendary: rare covers and rare magics
 * @param social 0 royalty, 1 noble, 2 commoner, 3 peasant; -1 = nobody
 * @param roll   0..15, the owner's own variation of the shape and the damage
 */
public record BookMake(int wear, int grade, int social, int roll) {
    public static final BookMake NONE = new BookMake(-1, 0, -1, 0);

    /** Chance in percent of pristine, handled and worn (the rest is ruined), by class. */
    private static final int[][] CONDITION = {{70, 24, 6}, {45, 34, 16}, {25, 38, 27}, {8, 24, 40}};
    /** A devil's book may look brand new or tattered whoever owns it. */
    private static final int[] DEVIL = {30, 18, 22};
    private static final String[][] SHAPES = {{"", "plate", "plate", "tall"}, {"", "", "tall", "plate"}, {"", "", "", "bound"}, {"", "", "cord", "bark"}};

    /** How strong the air round a book is, by its cover: 3 = a faint breath of light, 4 (four leaves, two spades, two hearts, five sides, god-tier) = circling stars, 5 = a devil's dark. */
    public static int rank(String cover) {
        return switch (cover) {
            case "FOUR_LEAF", "DOUBLE_SPADE", "TWO_HEART", "FIVE_SIDED", "GOD_TIER" -> 4;
            case "FIVE_LEAF", "TRIPLE_SPADE", "BLACK_MAGIC" -> 5;
            default -> 3;
        };
    }

    /** What a magic does to its book. */
    enum Harm { SINGED, SOAKED, RIMED, MOSSY, RUSTED, CRACKED, SCUFFED }

    /**
     * @param social the class (0..3, anything else = commoner), {@code forced} a condition set by an admin or -1
     * @param seed   the owner's seed (0 = no variation, the design as drawn)
     */
    public static BookMake of(int social, int forced, int seed, String magic, int tier, boolean devil, boolean legendary, boolean rareMagic) {
        if (seed == 0 && forced < 0) return NONE;
        int s = social < 0 || social > 3 ? 2 : social, h = (seed ^ magic.hashCode() * 0x9E3779B1) * 0x85EBCA77;
        h = (h ^ h >>> 15) * 0x2C1B3C6D;
        h ^= h >>> 13;
        int grade = Math.min(3, (legendary ? 2 : tier >= 4 ? 1 : 0) + (rareMagic ? 1 : 0)), p = (h >>> 8 & 0xFFFF) % 100, wear = 0;
        int[] odds = devil ? DEVIL : CONDITION[s];
        while (wear < 3 && (p -= odds[wear]) >= 0) wear++;
        if (legendary && !devil) wear = Math.min(1, wear);                                   // a book of legend does not fall apart
        return new BookMake(forced < 0 ? wear : Math.min(3, forced), grade, s, h & 15);
    }

    /** The body (shape) of this book. */
    public String body(CloverDesign d) {
        if (wear < 0) return d.body();
        if (wear == 3) return "torn";
        String own = d.body().equals("torn") ? "bound" : d.body();                          // a design that is drawn torn has a whole book too
        if (grade >= 2 && social != 3) return "plate";                                      // the rarest are bound in metal corners
        String s = SHAPES[social][roll & 3];
        return s.isEmpty() ? own : s;
    }

    /** A ruin that was never ruined: smooth leather. */
    String leather(CloverDesign d) { return whole(d) ? "calf" : d.leather(); }

    boolean whole(CloverDesign d) { return clean() && d.leather().equals("ruin"); }

    boolean clean() { return wear == 0 || wear == 1; }

    /** Gold on the edges of the pages. */
    boolean gilt() { return social == 0 || grade >= 1; }

    /** A gold line round the covers. */
    boolean rim() { return social == 0 && grade >= 1 || grade >= 2; }

    static Harm harm(CloverDesign d, boolean devil) {
        if (devil) return Harm.CRACKED;
        return switch (d.name()) {
            case "flame", "explosion", "magma", "ash", "smoke", "lightning", "food", "light" -> Harm.SINGED;
            case "water", "demon_water", "storm", "bubble", "mist", "gel", "mucus", "mud", "vortex", "painting", "black_oil", "poison", "blood" -> Harm.SOAKED;
            default -> switch (d.leather()) {
                case "scorched" -> Harm.SINGED;
                case "frost" -> Harm.RIMED;
                case "moss" -> Harm.MOSSY;
                case "metal" -> Harm.RUSTED;
                case "night", "ruin", "stone" -> Harm.CRACKED;
                default -> d.body().equals("plate") ? Harm.RUSTED : d.body().equals("bark") ? Harm.MOSSY : Harm.SCUFFED;
            };
        };
    }
}
