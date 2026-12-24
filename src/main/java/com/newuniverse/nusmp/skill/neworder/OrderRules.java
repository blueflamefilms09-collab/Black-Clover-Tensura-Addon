package com.newuniverse.nusmp.skill.neworder;

import java.util.EnumSet;
import java.util.Set;

/**
 * New Order and Themis as plain numbers (docs/new_order.md): which rules exist, their size, when they open, how long they stand and rest. Pure (no game class), so the tests can read it.
 * The ordinal of a rule is its skill mode, its row in the effect texture and part of the effect packet: append new rules at the end, never reorder.
 */
public final class OrderRules {
    private OrderRules() {}

    /** Seconds 0 = until dropped. {@code secondsFull} counts at 100 % mastery. {@code opens} = the mastery percent that opens it (in the skill it belongs to). */
    public enum Rule {
        BODY("Body", true, false, 0, 0, 0, 10, "my body is strong"),
        WEAPON("Weapon", true, false, 50, 0, 0, 10, "my blade strikes twice"),
        GIANT("Giant", true, false, 25, 20, 20, 20, "the air is my giant"),
        VACUUM("Vacuum", true, false, 0, 6, 8, 20, "there is no air here"),
        BIND("Bind", true, false, 0, 6, 6, 20, "you shall not move"),
        VOLLEY("Volley", true, false, 50, 0, 0, 15, "every shot obeys me"),
        CATCH("Catch", true, false, 75, 2, 2, 15, "this shot is mine"),
        WALL("Wall", true, false, 50, 6, 6, 20, "the air is a wall"),
        REBEL("Rebel", true, false, 75, 0, 0, 300, "no thief may hold this"),
        HAZARD("Hazard", false, false, 0, 0, 0, 10, "this shall not harm me"),
        FOOTING("Footing", false, false, 0, 0, 0, 5, "the air is a floor"),
        SLICK("Slick", false, false, 0, 8, 8, 15, "the ground has no grip"),
        SHOVE("Shove", false, false, 25, 0, 0, 12, "the air shall push"),
        HEAL_CUT("Heal Cut", false, false, 25, 6, 8, 15, "you shall heal less"),
        WORLD("World of Order", true, true, 0, 20, 30, 180, "this place has one rule"),
        GRAVITY("Gravity", true, true, 50, 8, 8, 25, "all things are heavy"),
        SANCTUARY("Sanctuary", false, true, 0, 0, 0, 15, "my friends are safe"),
        REFUSE("Refuse", false, true, 0, 0, 0, 20, "I refuse this");

        public final String title, spoken;
        public final boolean great, themis;
        public final int opens, seconds, secondsFull, wait;

        Rule(String title, boolean great, boolean themis, int opens, int seconds, int secondsFull, int wait, String spoken) {
            this.title = title; this.great = great; this.themis = themis; this.opens = opens;
            this.seconds = seconds; this.secondsFull = secondsFull; this.wait = wait; this.spoken = spoken;
        }

        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    /** The rules that are finished. A rule that is not in here is on no wheel and cannot be set. */
    public static final Set<Rule> BUILT = EnumSet.allOf(Rule.class);

    /** The rules a New Order can hold (its modes); Themis has all of them. */
    public static final int NEW_ORDER_MODES = Rule.WORLD.ordinal();

    /** One short line for the wheel. */
    public static String about(Rule r) {
        return switch (r) {
            case BODY -> "Your body is strong, tough, swift or mending.";
            case WEAPON -> "Every blow strikes a second time.";
            case GIANT -> "An air giant copies your swing.";
            case VACUUM -> "A place without air. Fires go out.";
            case BIND -> "If they move, they are held.";
            case VOLLEY -> "Your shots turn to your target.";
            case CATCH -> "Stop one shot and send it back.";
            case WALL -> "The air in front of you is hard.";
            case REBEL -> "A thief of this skill is thrown back.";
            case HAZARD -> "Fire, frost or water cannot hurt you.";
            case FOOTING -> "Walk on air and on water.";
            case SLICK -> "The ground there has no grip.";
            case SHOVE -> "The air throws foes back.";
            case HEAL_CUT -> "It heals only a little more than half.";
            case WORLD -> "One thing is forbidden here.";
            case GRAVITY -> "Foes are heavy. Flyers fall.";
            case SANCTUARY -> "Your friends take less damage.";
            case REFUSE -> "The next bad effect is turned away.";
        };
    }

    public enum BodyShape { STRONG, TOUGH, SWIFT, MEND }

    /** What a tap turns through: the four Bodies, the hazard to be safe from, the one ban of the World. */
    public static String[] shapes(Rule r) {
        return switch (r) {
            case BODY -> new String[]{"Strong", "Tough", "Swift", "Mend"};
            case HAZARD -> new String[]{"Fire", "Freezing", "Drowning"};
            case WORLD -> new String[]{"No Warping", "No Casting", "No Striking"};
            default -> new String[0];
        };
    }

    public static final int WARPING = 0, CASTING = 1, STRIKING = 2;

    /** The bans of the World open one after another: no warping from the start, no casting at 25 %, no striking at 50 %. */
    public static boolean shapeOpen(Rule r, int shape, double mastery) { return r != Rule.WORLD || step(mastery) >= shape; }

    /** The next open shape after {@code shape}. */
    public static int nextShape(Rule r, int shape, double mastery) {
        int n = shapes(r).length;
        for (int i = 1; i <= n; i++) if (shapeOpen(r, (shape + i) % n, mastery)) return (shape + i) % n;
        return 0;
    }

    /** Raw damage before the balance law: New Order, and what Themis makes of it. */
    public static double raw(Rule r, boolean themis) {
        return switch (r) {
            case GIANT -> themis ? 15 : 10;
            case VACUUM -> themis ? 3 : 2;
            case WEAPON -> themis ? 2.2 : 1.5;
            case REBEL -> themis ? 18 : 12;
            case WORLD -> 8;
            default -> 0;
        };
    }

    /** All damage cuts of this skill together never pass this. */
    public static final double MAX_CUT = 0.40, SANCTUARY_CUT = 0.10, HEAL_LEFT = 0.60, THEMIS_STRONG = 0.50;
    public static double left(double tough, boolean sanctuary) { return 1.0 - Math.min(MAX_CUT, Math.max(0, tough) + (sanctuary ? SANCTUARY_CUT : 0)); }

    public static final int GIANT_WARN_TICKS = 20, GIANT_EVERY_TICKS = 60, ECHO_GAP_TICKS = 10, FOOTING_TICKS = 120, WARN_TICKS = 40, PUNISH_GAP_TICKS = 60, FREE_WARP_TICKS = 200, REFUSE_EVERY_TICKS = 400,
            REBEL_QUIET_TICKS = 6000;
    public static final double GIANT_REACH = 12, GIANT_HIT = 3, SLICK_RADIUS = 5, GRAVITY_RADIUS = 10, SANCTUARY_RADIUS = 16, SHOVE_REACH = 7, SHOT_REACH = 6, SHOT_MAX_SIZE = 3, WALL_HALF_WIDTH = 2.5, WALL_HEIGHT = 3, WALL_AHEAD = 2.5;
    public static final int SHOVE_FOES = 6, VOLLEY_SHOTS = 8, JOINED_SHOTS = 3, SANCTUARY_ALLIES = 8;

    /** A radius with the 25 % milestone of an Ultimate. */
    public static double worldRadius(double configured, double mastery) { return configured * (mastery >= 0.25 ? 1.2 : 1.0); }

    /** Where a straight step from a to b passes through a wall: the distance along the wall from its middle, or NaN. The wall stands at (wx, wz) and looks along the unit vector (nx, nz). */
    public static double crosses(double ax, double az, double bx, double bz, double wx, double wz, double nx, double nz) {
        double da = (ax - wx) * nx + (az - wz) * nz, db = (bx - wx) * nx + (bz - wz) * nz;
        if (da * db > 0 || da == db) return Double.NaN;
        double t = da / (da - db), x = ax + (bx - ax) * t - wx, z = az + (bz - az) * t - wz;
        return -x * nz + z * nx;
    }

    public static final int SPEAK_TICKS = 20, HEAR_BLOCKS = 24, GREAT_SLOTS = 2, SMALL_SLOTS = 2;
    public static final double TOUCH = 4.0, VACUUM_RANGE = 12.0, BIND_MOVED = 0.6;
    public static final int VACUUM_GRACE_TICKS = 40, BIND_HOLD_TICKS = 60, MEND_TICKS = 400;
    public static final double VACUUM_RAW = 2.0;

    private static final double[][] BODY = {{0.20, 0.25, 0.30, 0.40}, {0.15, 0.20, 0.25, 0.30}, {0.15, 0.20, 0.25, 0.30}, {0.06, 0.07, 0.08, 0.10}};
    private static final int[] SLOT_REST = {8, 6, 5, 4};

    public static Rule rule(int mode) {
        Rule[] all = Rule.values();
        return mode >= 0 && mode < all.length ? all[mode] : Rule.BODY;
    }

    /** 0..3 for 0 / 25 / 50 / 75 % mastery. */
    public static int step(double mastery) { return mastery >= 0.75 ? 3 : mastery >= 0.5 ? 2 : mastery >= 0.25 ? 1 : 0; }

    /** May this rule be set? Themis opens every rule of New Order from the start and its own ones by its mastery. */
    public static boolean open(Rule r, boolean themis, double mastery) {
        if (!BUILT.contains(r) || (r.themis && !themis)) return false;
        return (themis && !r.themis) || mastery * 100.0 + 1.0e-6 >= r.opens;
    }

    /** The next open rule on the wheel from {@code mode}; {@code mode} itself when nothing else is open. */
    public static int next(int mode, boolean back, boolean themis, double mastery) {
        int n = themis ? Rule.values().length : NEW_ORDER_MODES;
        for (int i = 1; i <= n; i++) {
            int m = Math.floorMod(mode + (back ? -i : i), n);
            if (open(rule(m), themis, mastery)) return m;
        }
        return mode;
    }

    public static double body(BodyShape s, double mastery) { return BODY[s.ordinal()][step(mastery)]; }

    public static int slotRestTicks(double mastery) { return SLOT_REST[step(mastery)] * 20; }

    public static int smallSlots(boolean themis, double mastery) { return !themis ? 0 : mastery >= 0.5 ? 2 : 1; }

    /** Ticks the rule stands; 0 = until dropped. A target without a single name holds it half as long. */
    public static int ticks(Rule r, double mastery, boolean noSingleName) {
        int t = (mastery >= 1.0 ? r.secondsFull : r.seconds) * 20;
        return noSingleName ? t / 2 : t;
    }

    public static double flat(Rule r) { return r == Rule.WORLD ? 7000 : r.great ? 800 : 300; }

    /** Magicule per second while the rule stands. */
    public static double upkeep(Rule r, double maxMagicule) {
        double max = Double.isFinite(maxMagicule) ? Math.max(0.0, maxMagicule) : 0.0;
        if (r == Rule.WORLD) return Math.max(20.0, max * 0.0050);
        return r.great ? Math.max(4.0, max * 0.0020) : Math.max(2.0, max * 0.0008);
    }

    public static double vacuumRadius(double mastery) { return mastery >= 1.0 ? 8.0 : 6.0; }

    /**
     * Which slot a rule goes into: 0 / 1 = great, 2 / 3 = small; -1 = every fitting slot holds a rule, -2 = a fitting slot is free but still rests. {@code taken} and {@code restUntil} have four entries.
     * A small rule takes a small slot when the skill has one, else a great one.
     */
    public static int slot(Rule r, boolean[] taken, long[] restUntil, long now, int smallSlots) {
        boolean resting = false;
        for (int pass = r.great || smallSlots == 0 ? 1 : 0; pass < 2; pass++) {
            int from = pass == 0 ? GREAT_SLOTS : 0, count = pass == 0 ? Math.min(smallSlots, SMALL_SLOTS) : GREAT_SLOTS;
            for (int i = from; i < from + count; i++) {
                if (taken[i]) continue;
                if (now >= restUntil[i]) return i;
                resting = true;
            }
        }
        return resting ? -2 : -1;
    }

    // ------------------------------------------------------------------ the effect packet: rule and phase ride in the low bits of the seed
    public static final int FX_START = 0, FX_END = 1, FX_HIT = 2, FX_SPEAK = 3;

    public static long fxSeed(long key, Rule r, int phase) { return (key << 8) | (r.ordinal() << 3) | (phase & 7); }
    public static int fxPhase(long seed) { return (int) (seed & 7); }
    public static Rule fxRule(long seed) { return rule((int) (seed >> 3) & 31); }
    public static long fxKey(long seed) { return seed >>> 8; }

    /** Gold = great, teal = small, violet = Themis; the air and frost rules are blue so they read as air. */
    public static int colour(Rule r) {
        return switch (r) {
            case WEAPON, GIANT, VACUUM, WALL -> 0xFF8FC8FF;
            default -> r.themis ? 0xFFB98CFF : r.great ? 0xFFFFC74A : 0xFF5FE0DC;
        };
    }
}
