package com.newuniverse.nusmp.skill.neworder;

import java.util.EnumSet;
import java.util.Set;

/**
 * New Order and Themis as plain numbers (docs/new_order.md): which rules exist, their size, when they open, how long they stand and rest. Pure (no game class), so the tests can read it.
 * The ordinal of a rule is its skill mode, its row in the effect texture and part of the effect packet: append new rules at the end, never reorder.
 */
public final class OrderRules {
    private OrderRules() {}

    /** Seconds 0 = until dropped. {@code secondsFull} counts at 100 % mastery, in between it grows evenly. {@code opens} = the mastery percent that opens it (in the skill it belongs to). */
    public enum Rule {
        BODY("Body", true, false, 0, 0, 0, 10, "my body is strong"),
        WEAPON("Weapon", true, false, 50, 0, 0, 10, "my blade strikes twice"),
        GIANT("Giant", true, false, 25, 0, 0, 20, "the air is a manifestation of myself"),
        VACUUM("Vacuum", true, false, 0, 15, 45, 20, "there is no air here"),
        BIND("Bind", true, false, 0, 6, 6, 20, "you shall not move"),
        VOLLEY("Volley", true, false, 50, 15, 30, 15, "every shot obeys me"),
        CATCH("Catch", true, false, 75, 2, 2, 15, "this shot is mine"),
        WALL("Wall", true, false, 50, 12, 30, 20, "the air is a wall"),
        REBEL("Rebel", true, false, 0, 0, 0, 0, "no thief may hold this"),
        HAZARD("Hazard", false, false, 0, 0, 0, 10, "this shall not harm me"),
        FOOTING("Footing", false, false, 0, 0, 0, 5, "the air is a floor"),
        SLICK("Slick", false, false, 0, 15, 30, 15, "the ground has no grip"),
        SHOVE("Shove", false, false, 25, 0, 0, 12, "the air shall push"),
        HEAL_CUT("Heal Cut", false, false, 25, 15, 30, 15, "you shall heal less"),
        WORLD("World of Order", true, true, 0, 45, 120, 180, "this place has one rule"),
        GRAVITY("Gravity", true, true, 50, 10, 20, 25, "all things are heavy"),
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

    /** Rebel needs no seal, no key and no price: whoever holds the skill has it. It keeps its mode number, because the numbers never move. */
    /** Client: what the game rule animeMultiverseOwnRingsFirstPerson last said. */
    public static volatile boolean ownRingsSeen;

    public static boolean passive(Rule r) { return r == Rule.REBEL; }

    /** The rules a New Order can hold (its modes); Themis has all of them. */
    public static final int NEW_ORDER_MODES = Rule.WORLD.ordinal();

    /** One short line for the wheel. */
    public static String about(Rule r) {
        return switch (r) {
            case BODY -> "Your body is strong, tough, swift or mending.";
            case WEAPON -> "Flag swords circle you and fight for you.";
            case GIANT -> "Your own giant of air strikes as you do.";
            case VACUUM -> "A dome where you decide what the air does.";
            case BIND -> "Chains hold them to the ground.";
            case VOLLEY -> "The shots you fire chase your target.";
            case CATCH -> "Stops the next enemy shot, sends it back.";
            case WALL -> "The air in front of you is hard.";
            case REBEL -> "Always active. A thief loses every skill.";
            case HAZARD -> "Fire, frost or water cannot hurt you.";
            case FOOTING -> "Walk, run and jump on air and water.";
            case SLICK -> "Foes slip on the wet ground and fall.";
            case SHOVE -> "The air throws foes back.";
            case HEAL_CUT -> "Its wounds stay open: less health, less healing.";
            case WORLD -> "One thing is forbidden here.";
            case GRAVITY -> "Foes are slow and nobody flies.";
            case SANCTUARY -> "You and your friends heal and are harder to hurt.";
            case REFUSE -> "The next bad effect is turned away.";
        };
    }

    /** What the rule gives, in plain words: the English behind {@code anime_multiverse.neworder.gives.<id>[.<shape>]}. Its numbers come from {@link #numbers}. */
    public static String gives(Rule r, int shape) {
        return switch (r) {
            case BODY -> switch (BodyShape.values()[shape]) {
                case STRONG -> "+%s and +%s%% melee damage";
                case TOUGH -> "+%s armor, +%s toughness, %s%% less damage taken";
                case SWIFT -> "+%s%% speed and no fall damage";
                case MEND -> "heals %s%% of your health every %s s";
            };
            case WEAPON -> "%s flag swords circle you and strike foes within %s blocks, each hit %s%% of your weapon's damage";
            case GIANT -> "swing at a spot up to %s blocks away: 1 s later its fist strikes there with your own blow, your weapon and your active effects";
            case VACUUM -> switch (shape) {
                case AIRLESS -> "%s blocks round the spot: after 2 s every foe that breathes chokes: damage, Wither and Nausea. Never you";
                case POISON -> "%s blocks round the spot: after 2 s every foe is poisoned, body and magicule, and loses health. Never you";
                case NO_HEALING -> "%s blocks round the spot: no foe inside can heal at all";
                default -> "%s blocks round the spot: no foe inside can heal, and half of what they would heal goes to you";
            };
            case BIND -> "chained to the ground at most 5 s (a player 3 s, a boss 1 s): cannot walk, jump, fly or cast";
            case VOLLEY -> "shoot: up to %s of your shots chase the foe you look at";
            case CATCH -> "stops the next enemy shot that comes near and throws it back";
            case WALL -> "a wall %s blocks wide and %s high: stops foes and shots";
            case REBEL -> "always active: nobody can take this skill. A thief is hurt and loses every skill until they give it back";
            case HAZARD -> switch (shape) { case 0 -> "no damage from fire and lava"; case 1 -> "no damage from freezing"; default -> "no damage from drowning"; };
            case FOOTING -> "walk off an edge and the air carries you; jump again in the air to climb; sneak to come down. No fall damage";
            case SLICK -> "%s blocks round the spot: foes are slow, slide away and fall over";
            case SHOVE -> "throws back up to %s foes within %s blocks in front of you";
            case HEAL_CUT -> "cuts its health by %s%% (a boss: %s%%) and it heals %s%% less";
            case WORLD -> switch (shape) { case WARPING -> "foes here cannot warp away the first time they try"; case CASTING -> "foes here are hurt, slowed and silenced when they use a skill"; default -> "foes here are hurt, slowed and weakened when they strike"; };
            case GRAVITY -> "%s blocks round this place: foes are slow and cannot fly. They can still jump";
            case SANCTUARY -> "up to %s of you and your friends within %s blocks: Regeneration, Resistance and %s%% less damage";
            case REFUSE -> "stops the next bad effect, once every %s s";
        };
    }

    /** The numbers of {@link #gives}, in its order. {@code bodyPower} and {@code gear} are the server's settings. */
    public static Object[] numbers(Rule r, int shape, boolean themis, double mastery, double bodyPower, boolean gear) {
        return switch (r) {
            case BODY -> {
                BodyShape b = BodyShape.values()[shape];
                long share = Math.round(body(b, themis, mastery) * bodyPower * 100);
                double g = gear ? bodyPower : 0;
                yield switch (b) {
                    case STRONG -> new Object[]{Math.round(sword(themis, mastery) * g), share};
                    case TOUGH -> new Object[]{Math.round(armour(themis, mastery) * g), Math.round(toughness(themis, mastery) * g), share};
                    case SWIFT -> new Object[]{share};
                    case MEND -> new Object[]{share, MEND_TICKS / 20};
                };
            }
            case WEAPON -> new Object[]{swordCount(themis, mastery), (int) SWORD_REACH, Math.round(swordShare(themis, mastery) * 100)};
            case GIANT -> new Object[]{(int) GIANT_REACH};
            case VACUUM -> new Object[]{(int) Math.round(vacuumRadius(themis, mastery))};
            case VOLLEY -> new Object[]{VOLLEY_SHOTS};
            case WALL -> new Object[]{(int) (WALL_HALF_WIDTH * 2), (int) WALL_HEIGHT};
            case SLICK -> new Object[]{(int) SLICK_RADIUS};
            case SHOVE -> new Object[]{SHOVE_FOES, (int) SHOVE_REACH};
            case HEAL_CUT -> new Object[]{Math.round(healthCut(themis, mastery, false) * 100), Math.round(healthCut(themis, mastery, true) * 100), Math.round((1 - HEAL_LEFT) * 100)};
            case GRAVITY -> new Object[]{(int) GRAVITY_RADIUS};
            case SANCTUARY -> new Object[]{SANCTUARY_ALLIES, (int) SANCTUARY_RADIUS, Math.round(SANCTUARY_CUT * 100)};
            case REFUSE -> new Object[]{REFUSE_EVERY_TICKS / 20};
            default -> new Object[0];
        };
    }

    // ------------------------------------------------------------------ the flag swords of the Weapon rule
    public static final double SWORD_REACH = 4;
    /** 1 when the rule opens, 2 from 75 %, 3 mastered, 5 in Themis. */
    public static int swordCount(boolean themis, double mastery) { return themis ? 5 : mastery >= 1.0 ? 3 : mastery >= 0.75 ? 2 : 1; }
    /** Each sword's blow as a share of the named weapon's damage. */
    public static double swordShare(boolean themis, double mastery) { return themis ? 0.30 : mastery >= 1.0 ? 0.25 : 0.20; }
    /** 45 s when the rule opens (50 %), 60 s mastered, 90 s in Themis. */
    public static int swordTicks(boolean themis, double mastery) { return themis ? 1800 : (int) Math.round(900 + 300 * Math.max(0, Math.min(1, (mastery - 0.5) * 2))); }
    /** Ticks between two blows, so each sword strikes about once a second and they take turns. */
    public static int swordGap(int swords) { return Math.max(1, (20 + swords - 1) / Math.max(1, swords)); }

    /** The words spoken for this shape. */
    public static String spoken(Rule r, int shape) {
        return switch (r) {
            case BODY -> new String[]{r.spoken, "my body is steel", "my body is wind", "my body mends itself"}[shape];
            case VACUUM -> new String[]{r.spoken, "this air is poison", "no wound closes here", "every healing here is mine"}[shape];
            case WORLD -> new String[]{"no one may warp here", "no one may cast here", "no one may strike here"}[shape];
            default -> r.spoken;
        };
    }

    /** The rules whose words change with their shape. */
    public static boolean manyWords(Rule r) { return r == Rule.BODY || r == Rule.VACUUM || r == Rule.WORLD; }

    /** The row of the writing sheet: the first rows are the rules in their order, the words of the other shapes follow from 18 on. */
    public static int row(Rule r, int shape) {
        return switch (r) {
            case BODY -> shape == 0 ? r.ordinal() : 17 + shape;
            case WORLD -> 21 + shape;
            case VACUUM -> shape == 0 ? r.ordinal() : 23 + shape;
            case GIANT -> 27;
            default -> r.ordinal();
        };
    }

    /** The tail of a language key for this shape: {@code .<shape>}, or nothing for a rule without shapes. */
    public static String tail(Rule r, int shape) {
        String[] all = shapes(r);
        return all.length == 0 ? "" : "." + all[shape].toLowerCase(java.util.Locale.ROOT).replace(' ', '_');
    }

    /** Would dropping the rule in this seal make room for {@code wanted}? A great rule never sits in a small seal. */
    public static boolean frees(Rule wanted, int slot) { return slot < GREAT_SLOTS || !wanted.great; }

    public enum BodyShape { STRONG, TOUGH, SWIFT, MEND }

    /** What a tap turns through (at most four: two bits of the effect packet): the four Bodies, the hazard to be safe from, what the air of a Vacuum does, the one ban of the World. */
    public static String[] shapes(Rule r) {
        return switch (r) {
            case BODY -> new String[]{"Strong", "Tough", "Swift", "Mend"};
            case HAZARD -> new String[]{"Fire", "Freezing", "Drowning"};
            case VACUUM -> new String[]{"Airless", "Poison", "No Healing", "Stolen Healing"};
            case WORLD -> new String[]{"No Warping", "No Casting", "No Striking"};
            default -> new String[0];
        };
    }

    public static final int AIRLESS = 0, POISON = 1, NO_HEALING = 2, STOLEN_HEALING = 3;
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
    public static final double MAX_CUT = 0.40, SANCTUARY_CUT = 0.10, STOLEN_SHARE = 0.5, HEAL_LEFT = 0.60, THEMIS_STRONG = 0.50;
    public static double left(double tough, boolean sanctuary) { return 1.0 - Math.min(MAX_CUT, Math.max(0, tough) + (sanctuary ? SANCTUARY_CUT : 0)); }

    public static final int GIANT_WARN_TICKS = 20, GIANT_EVERY_TICKS = 60, ECHO_GAP_TICKS = 10, WARN_TICKS = 40, PUNISH_GAP_TICKS = 60, FREE_WARP_TICKS = 200, REFUSE_EVERY_TICKS = 400, WORN_TICKS = 100, SLIP_TICKS = 40;
    public static final double GIANT_REACH = 12, GIANT_HIT = 3, SLICK_RADIUS = 5, GRAVITY_RADIUS = 10, SANCTUARY_RADIUS = 16, SHOVE_REACH = 7, SHOT_REACH = 6, SHOT_MAX_SIZE = 3, WALL_HALF_WIDTH = 2.5, WALL_HEIGHT = 3, WALL_AHEAD = 2.5;
    public static final int SHOVE_FOES = 6, VOLLEY_SHOTS = 8, JOINED_SHOTS = 3, SANCTUARY_ALLIES = 8;
    /** Sanctuary: how long its two effects last and when they are given again. Gravity: a foe with this much free air under it is not just jumping. */
    public static final int BLESS_TICKS = 120, BLESS_RENEW_TICKS = 20;
    public static final double JUMP_ROOM = 2.5;

    /** The World grows to twice its setting at 100 % mastery, never past 48 blocks (as far as one scan for foes reaches). */
    public static double worldRadius(double configured, double mastery) { return Math.min(48, configured * (1 + Math.max(0, Math.min(1, mastery)))); }

    /** Where a straight step from a to b passes through a wall: the distance along the wall from its middle, or NaN. The wall stands at (wx, wz) and looks along the unit vector (nx, nz). */
    public static double crosses(double ax, double az, double bx, double bz, double wx, double wz, double nx, double nz) {
        double da = (ax - wx) * nx + (az - wz) * nz, db = (bx - wx) * nx + (bz - wz) * nz;
        if (da * db > 0 || da == db) return Double.NaN;
        double t = da / (da - db), x = ax + (bx - ax) * t - wx, z = az + (bz - az) * t - wz;
        return -x * nz + z * nx;
    }

    public static final int SPEAK_TICKS = 20, HEAR_BLOCKS = 24, GREAT_SLOTS = 2, SMALL_SLOTS = 2;
    public static final double TOUCH = 4.0, VACUUM_RANGE = 12.0, BIND_MOVED = 0.6;
    public static final int VACUUM_GRACE_TICKS = 40, CATCH_WAIT_TICKS = 200, BIND_HOLD_TICKS = 60, MEND_TICKS = 400;
    public static final double VACUUM_RAW = 2.0;

    private static final double[][] BODY = {{0.20, 0.25, 0.30, 0.40}, {0.15, 0.20, 0.25, 0.30}, {0.15, 0.20, 0.25, 0.30}, {0.06, 0.07, 0.08, 0.10}};
    private static final int[] SLOT_REST = {8, 6, 5, 4};

    public static Rule rule(int mode) {
        Rule[] all = Rule.values();
        return mode >= 0 && mode < all.length ? all[mode] : Rule.BODY;
    }

    /** The share of its full health the target of a Heal Cut loses while the rule stands. */
    private static final double[] HEALTH_CUT = {0.15, 0.20, 0.25, 0.30};
    public static double healthCut(boolean themis, double mastery, boolean boss) { return boss ? 0.05 : HEALTH_CUT[themis ? 3 : step(mastery)]; }

    /** Footing lets a full master (and Themis) fly. */
    public static boolean flies(boolean themis, double mastery) { return themis || mastery >= 1.0; }

    /** 0..3 for 0 / 25 / 50 / 75 % mastery. */
    public static int step(double mastery) { return mastery >= 0.75 ? 3 : mastery >= 0.5 ? 2 : mastery >= 0.25 ? 1 : 0; }

    /** May this rule be set? Themis opens every rule of New Order from the start and its own ones by its mastery. */
    public static boolean open(Rule r, boolean themis, double mastery) {
        if (!BUILT.contains(r) || passive(r) || (r.themis && !themis)) return false;
        return (themis && !r.themis) || mastery * 100.0 + 1.0e-6 >= r.opens;
    }

    /** The next open rule on the wheel from {@code mode}; {@code mode} itself when nothing else is open. */
    public static int nextKey(int mode, boolean back, boolean themis, double mastery) {       // mode 0 = the Rule Wheel, mode m = rule m - 1
        int n = (themis ? Rule.values().length : NEW_ORDER_MODES) + 1;
        for (int i = 1; i <= n; i++) {
            int m = Math.floorMod(mode + (back ? -i : i), n);
            if (m == 0 || open(rule(m - 1), themis, mastery)) return m;
        }
        return mode;
    }

    public static int next(int mode, boolean back, boolean themis, double mastery) {
        int n = themis ? Rule.values().length : NEW_ORDER_MODES;
        for (int i = 1; i <= n; i++) {
            int m = Math.floorMod(mode + (back ? -i : i), n);
            if (open(rule(m), themis, mastery)) return m;
        }
        return mode;
    }

    public static double body(BodyShape s, double mastery) { return BODY[s.ordinal()][step(mastery)]; }

    /** The share a Body gives. Themis keeps the full numbers of the mastered New Order it grew from. */
    public static double body(BodyShape s, boolean themis, double mastery) { return themis && s == BodyShape.STRONG ? THEMIS_STRONG : body(s, themis ? 1.0 : mastery); }

    /**
     * The gear a Body is worth: iron, netherite, mithril (Tensura's Holy Armaments), adamantite, Hihi'irokane; one step per 25 % mastery, the last at 100 % and in Themis. The numbers are the bonus of that sword and
     * the sum of that full suit, read from Tensura's own tiers and armour materials.
     */
    private static final int[] SWORD = {5, 7, 22, 46, 76}, ARMOUR = {15, 20, 32, 48, 56}, TOUGHNESS = {0, 12, 20, 32, 40};
    private static final double[] STEADY = {0, 0.4, 1, 1, 1};
    public static int gear(boolean themis, double mastery) { return themis || mastery >= 1.0 ? 4 : step(mastery); }
    public static int sword(boolean themis, double mastery) { return SWORD[gear(themis, mastery)]; }
    public static int armour(boolean themis, double mastery) { return ARMOUR[gear(themis, mastery)]; }
    public static int toughness(boolean themis, double mastery) { return TOUGHNESS[gear(themis, mastery)]; }
    public static double steady(boolean themis, double mastery) { return STEADY[gear(themis, mastery)]; }

    public static int slotRestTicks(double mastery) { return SLOT_REST[step(mastery)] * 20; }

    public static int smallSlots(boolean themis, double mastery) { return !themis ? 0 : mastery >= 0.5 ? 2 : 1; }

    /** Ticks the rule stands; 0 = until dropped. The rules that grow with mastery stand a third longer than a mastered New Order's in Themis. A target without a single name holds it half as long. */
    public static int ticks(Rule r, boolean themis, double mastery, boolean noSingleName) {
        double grown = themis && !r.themis ? 4 / 3.0 : Math.max(0, Math.min(1, mastery));
        int t = (int) Math.round((r.seconds + (r.secondsFull - r.seconds) * Math.min(1, grown)) * (grown > 1 && r.secondsFull > r.seconds ? grown : 1) * 20);
        return noSingleName ? t / 2 : t;
    }

    public static double flat(Rule r) { return r == Rule.WORLD ? 7000 : r.great ? 800 : 300; }

    /** Magicule per second while the rule stands. */
    public static double upkeep(Rule r, double maxMagicule) {
        double max = Double.isFinite(maxMagicule) ? Math.max(0.0, maxMagicule) : 0.0;
        if (r == Rule.WORLD) return Math.max(20.0, max * 0.0050);
        return r.great ? Math.max(4.0, max * 0.0020) : Math.max(2.0, max * 0.0008);
    }

    /** 8 blocks, 16 at 100 % mastery, 24 in Themis. */
    public static double vacuumRadius(boolean themis, double mastery) { return themis ? 24 : 8 + 8 * Math.max(0, Math.min(1, mastery)); }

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
    public static final int FX_START = 0, FX_END = 1, FX_HIT = 2, FX_SPEAK = 3, FX_HOLD = 4, FX_STAY = 5;

    public static long fxSeed(long key, Rule r, int phase) { return (key << 8) | (r.ordinal() << 3) | (phase & 7); }
    public static int fxPhase(long seed) { return (int) (seed & 7); }
    public static Rule fxRule(long seed) { return rule((int) (seed >> 3) & 31); }
    public static long fxKey(long seed) { return seed >>> 8; }
    /** The shape rides in the two lowest bits of the key. */
    public static long shaped(long key, int shape) { return key & ~3L | shape & 3; }
    public static int fxShape(long seed) { return (int) (seed >>> 8) & 3; }
    /** The rules whose look is sent again while they stand: what you wear, and the places and wounds that last. */
    public static boolean stays(Rule r) { return switch (r) { case BIND, VOLLEY, CATCH, REBEL, SHOVE -> false; default -> true; }; }

    /** Gold = great, teal = small, violet = Themis; the air and frost rules are blue so they read as air. */
    public static int colour(Rule r) {
        return switch (r) {
            case WEAPON, GIANT, VACUUM, WALL -> 0xFF8FC8FF;
            default -> r.themis ? 0xFFB98CFF : r.great ? 0xFFFFC74A : 0xFF5FE0DC;
        };
    }
}
