package com.newuniverse.nusmp.realm;

import java.util.List;
import java.util.Locale;

/**
 * Why (5.33.0, owner: new dimensions for the Witches' Forest and the Hidden Sea Temple, reached by portals players make or by little rifts in matching biomes): the numbers and decisions of
 * the realm gates in one pure class with no Minecraft type, so every cap is written down once and tested. A realm is a permanent dimension with one place to find; a TEAR is a short-lived
 * shimmer that opens near a player in a matching biome (forest for the Witches' Forest, ocean for the Sea Temple) and leads there; a GATE is a tear a player made with a Gate Sigil on a ring
 * of frame blocks, and lasts longer. Worst case: {@link #MAX_TEARS} tears on the whole server, one roll per player per {@link #ATTEMPT_EVERY} ticks, nothing per tick.
 */
public final class RealmRules {
    private RealmRules() {}

    /** The two realms. {@code arc} and {@code boss} are the arguments of the quest book's hidden "future boss" advancement of the arc. */
    public enum Realm {
        WITCHES("witches_forest", "witch_gate_sigil", "The Witches' Forest", "witches_forest", "boss", "dark_oak_log"),
        SEA("sea_temple", "tide_gate_sigil", "The Hidden Sea Temple", "underwater_temple", "boss", "prismarine_bricks");

        private final String id, sigil, title, arc, boss, frame;

        Realm(String id, String sigil, String title, String arc, String boss, String frame) {
            this.id = id;
            this.sigil = sigil;
            this.title = title;
            this.arc = arc;
            this.boss = boss;
            this.frame = frame;
        }

        /** The dimension path and the saved id. */
        public String id() { return id; }
        /** The item id of the Gate Sigil that opens a gate to this realm. */
        public String sigil() { return sigil; }
        public String title() { return title; }
        public String arc() { return arc; }
        public String boss() { return boss; }
        /** The vanilla block the ring of a gate is made of. */
        public String frame() { return frame; }

        public static Realm byId(String id) {
            if (id == null) return null;
            String s = id.trim().toLowerCase(Locale.ROOT);
            for (Realm r : values()) if (r.id.equals(s) || r.sigil.equals(s)) return r;
            if (s.equals("witches") || s.equals("witch")) return WITCHES;
            if (s.equals("sea") || s.equals("temple")) return SEA;
            return null;
        }
    }

    // ---------------------------------------------------------------- tears
    /** Ticks a natural tear stays open, and a gate a player made. */
    public static final long TEAR_LIFE = 6000L, GATE_LIFE = 12000L;
    /** Tears alive on the whole server at once. */
    public static final int MAX_TEARS = 24;
    /** Ticks between two tear rolls for one player, the chance of one roll, and the least distance between two tears (blocks). */
    public static final long ATTEMPT_EVERY = 3600L;
    public static final double TEAR_CHANCE = 0.35;
    public static final int MIN_SPACING = 48, NEAR_MIN = 10, NEAR_MAX = 22;
    /** How near (blocks) a player must stand to a tear to be carried through it, the ticks a player rests between two crossings, and the radius in which a tear is shown. */
    public static final double ENTER_RADIUS = 1.6;
    public static final long ENTER_COOLDOWN = 100L;
    public static final int HINT_RADIUS = 48;
    /** Ticks before a realm boss that fell stands again (1 hour of game time). */
    public static final long BOSS_RESPAWN = 72000L;
    /** Ticks of Water Breathing granted to a player in the Sea Temple, refreshed once a second while they are there. */
    public static final int BREATH_TICKS = 400;

    /** Is it time for this player's roll? */
    public static boolean attemptDue(long now, long last) { return now - last >= ATTEMPT_EVERY; }

    /** Does a roll open a tear? {@code roll} is in [0,1), {@code total} the tears alive, {@code nearby} the tears within {@link #MIN_SPACING} of the player. */
    public static boolean opens(double roll, int total, int nearby) { return roll < TEAR_CHANCE && total < MAX_TEARS && nearby == 0; }

    /** The same with the server's own chance (the setting {@code tearChance}). */
    public static boolean opens(double roll, double chance, int total, int nearby) { return roll < chance && total < MAX_TEARS && nearby == 0; }

    /** 6.1.0: the same with the server's own cap on tears alive (the setting {@code maxTears}, never above {@link #MAX_TEARS}). */
    public static boolean opens(double roll, double chance, int total, int nearby, int cap) { return roll < chance && total < Math.min(Math.max(cap, 0), MAX_TEARS) && nearby == 0; }

    public static long expiry(long now, boolean gate) { return now + (gate ? GATE_LIFE : TEAR_LIFE); }

    /** The realm a biome leads to: forest to the Witches, ocean to the Sea; both: by {@code roll}; neither: null. */
    public static Realm realmFor(boolean forest, boolean ocean, double roll) {
        if (forest && ocean) return roll < 0.5 ? Realm.WITCHES : Realm.SEA;
        if (forest) return Realm.WITCHES;
        if (ocean) return Realm.SEA;
        return null;
    }

    // ---------------------------------------------------------------- the ring of a gate
    /** The eight blocks round the centre block of a gate, as {dx, dz}. */
    public static final List<int[]> RING = List.of(new int[]{-1, -1}, new int[]{0, -1}, new int[]{1, -1}, new int[]{-1, 0}, new int[]{1, 0}, new int[]{-1, 1}, new int[]{0, 1}, new int[]{1, 1});

    /** True when every ring block passes {@code isFrame}. */
    public static boolean ringComplete(java.util.function.BiPredicate<Integer, Integer> isFrame) {
        for (int[] o : RING) if (!isFrame.test(o[0], o[1])) return false;
        return true;
    }

    /** True while a tear created at {@code made} with the given life has not run out at {@code now}. */
    public static boolean alive(long now, long expires) { return now < expires; }

    /** A flat spot for a realm: the sampled heights (corners and centre) differ by at most {@code spread} and lie in [min, max]. */
    public static boolean flatEnough(int[] heights, int min, int max, int spread) {
        if (heights.length == 0) return false;
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
        for (int h : heights) {
            lo = Math.min(lo, h);
            hi = Math.max(hi, h);
        }
        return lo >= min && hi <= max && hi - lo <= spread;
    }

    /** The k-th point of a square spiral round (0,0), spaced {@code step} apart: 0 is the centre. Used to look for a good place for a realm. */
    public static int[] spiral(int k, int step) {
        if (k <= 0) return new int[]{0, 0};
        int x = 0, z = 0, dx = 1, dz = 0, seg = 1, left = 1, turns = 0;
        for (int i = 0; i < k; i++) {
            x += dx;
            z += dz;
            if (--left == 0) {
                int t = dx;
                dx = -dz;
                dz = t;
                if (++turns % 2 == 0) seg++;
                left = seg;
            }
        }
        return new int[]{x * step, z * step};
    }

    /** 5.35.0: whether a player with {@code ep} Existence Points may enter a realm that asks for {@code need} (the gate off, or need 0, lets everybody in; a NaN ep counts as 0). */
    public static boolean epOk(double ep, double need, boolean gateOn) { return !gateOn || need <= 0 || (!Double.isNaN(ep) && ep >= need); }
}
