package com.newuniverse.nusmp.skill.summon.grimoire;

import java.util.List;

/** Everything the grimoire screen shows, filled by the server. The client never works anything out itself. Types: 0 insect, 1 beast, 2 bird, 3 grass, 4 stone, 5 fish, 6 spirit, 7 dragon, 8 angel, 9 god. Ranks: 0 H .. 8 S. */
public record GrimoireView(boolean ultimate, float mastery, int slots, int step, int spirit, int spiritMax, double mp, double mpMax, int field, int fieldMax, int order, Hell hell,
                           List<Card> cards, List<Unit> army, List<Offer> offers, List<Line> blessings, List<Line> passives, List<Line> arts, List<String> found) {
    public static final String[] TYPES = {"insect", "beast", "bird", "grass", "stone", "fish", "spirit", "dragon", "angel", "god"};
    public static final String RANKS = "HGFEDCBAS";

    /** Hell Mode. level 0 = switched off on this server. part = way to the next level 0..1, growth = how fast EP and mastery grow now in % of normal, power = strength of the followers in %. */
    public record Hell(int level, float part, int growth, int power) {}
    /** One kind of follower in the book. nick = the name its owner gave it, or empty. count = cards owned, out = how many of them stand in the world, plus = strengthening level, awaken = seconds until its big move is ready. */
    public record Card(String id, String nick, int type, int rank, int count, int out, int plus, int stars, double hp, double hit, int awaken) {}
    /** One follower in the world. command: 0 none, 1 soldier, 2 general, 3 king. part = health 0..1. */
    public record Unit(int entity, String id, String nick, int type, int rank, int command, float part, int awaken) {}
    /** A card that can be made. stones = magic stones needed, have = magic stones owned. known false = only its shape is shown. ok false = not possible now. */
    public record Offer(String id, int type, int rank, double cost, int stones, int have, boolean known, boolean ok) {}
    /** A blessing, passive or God art. state: 0 locked, 1 open or off, 2 on. part = 0..1 (blessing: share of the top value; art: Spirit Power / its cost), value = the text on the right, secs = seconds to wait. */
    public record Line(String id, int state, float part, String value, int secs) {}

    /** What a click asks for. The server checks every one again. a, b = ids, n = number. RENAME: a = follower, b = new name, empty = the old name again. SPLIT: a = a named fusion. */
    public static final int OPEN = 0, SUMMON = 1, RECALL = 2, AWAKEN = 3, STRENGTHEN = 4, COMMAND = 5, CREATE = 6, FUSE = 7, ORDER = 8, PASSIVE = 9, ART = 10, RENAME = 11, SPLIT = 12, DISCARD = 13, KINDS = 14;

    /** Named fusions are secrets. found (above) = the results this player has made at least once, saved for ever. Named fusions: first, second, result. They need exactly these two cards, whatever their rank. Both cards sleep inside, and Split gives them back. */
    public static final String[][] NAMED = {{"dradra", "vaelith", "ignivael"}, {"ellie", "okiyosan", "lilien"}, {"hayate", "cerorin", "fenrath"}, {"genbu", "orochi", "genrochi"}, {"merus", "gurahan", "cinder_seraph"}, {"rocanel", "mira", "miracanel"}, {"quatro", "zephyrine", "solwing"}, {"hatch", "griff", "vespergriff"}};
    /** What these two become, or null. The order does not matter. */
    public static String named(String a, String b) { for (String[] n : NAMED) if (n[0].equals(a) && n[1].equals(b) || n[0].equals(b) && n[1].equals(a)) return n[2]; return null; }
    /** The two cards that sleep inside a named fusion, or null. */
    public static String[] parts(String id) { for (String[] n : NAMED) if (n[2].equals(id)) return new String[]{n[0], n[1]}; return null; }

    /** The longest name a player may give. */
    public static final int NAME = 20;
    /** Makes a typed name safe: no formatting signs, no line breaks, no invisible letters, at most NAME letters. The server calls it again on everything it gets. */
    public static String cleanName(String s) {
        StringBuilder o = new StringBuilder();
        s.codePoints().filter(c -> c != '\u00a7' && switch (Character.getType(c)) { case Character.CONTROL, Character.FORMAT, Character.PRIVATE_USE, Character.SURROGATE, Character.UNASSIGNED, Character.LINE_SEPARATOR, Character.PARAGRAPH_SEPARATOR -> false; default -> true; }).forEach(o::appendCodePoint);
        String c = o.toString().strip().replaceAll("\\s+", " "); return c.codePointCount(0, c.length()) <= NAME ? c : c.substring(0, c.offsetByCodePoints(0, NAME)).strip();
    }

    private static final int[][] RECIPES = {{0, 1, 2}, {0, 2, 3}, {2, 3, 4}, {3, 4, 5}, {5, 2, 6}, {4, 6, 7}, {7, 6, 8}, {8, 7, 9}};
    /** The type two types make (chapter 876), or -1. Server and client ask the same table. */
    public static int fuse(int a, int b) { for (int[] r : RECIPES) if (r[0] == a && r[1] == b || r[0] == b && r[1] == a) return r[2]; return -1; }
}
