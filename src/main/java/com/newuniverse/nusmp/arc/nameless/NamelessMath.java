package com.newuniverse.nusmp.arc.nameless;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * Why: the rules of Nameless, King of the Dead (the Lich of "Reincarnated as a Sword" season 2) that need no game types, in one pure class so they are unit tested without a running
 * game: the four phases, the Untouchable lock (what breaks it, the stun after it), the poise bar (hits fill it, a break opens a long riposte window), the threat table that picks whom he
 * fights (bounded, per player UUID), the Grudge Pool arithmetic, the Last Grudge blast (never a one-hit kill on a full-health player or on a player standing in a light), the summon
 * cap and the timing jitter that stops his rhythm from being learned. Nothing here allocates per tick except the small maps, which are capped.
 *
 * <p>Souls-like standard of this boss (owner: "AAA, Elden Ring"): every dangerous move is telegraphed, aimed at a spot that locks for the last {@link #FREEZE} ticks of the wind-up, lands
 * on a fixed tick, and leaves him open for a recovery window; heavy hits cost a lot (default 50 percent of a player's health at most), so a mistake is punished and a dodge is rewarded.</p>
 */
public final class NamelessMath {
    private NamelessMath() {}

    // ================================================================ ids and phases
    public static final int P_UNTOUCHABLE = 0, P_KING = 1, P_GRUDGE = 2, P_LAST = 3, PHASES = 4;
    public static final String[] PHASE_NAMES = {"The Untouchable", "King of the Dead", "The Great Grudge", "Last Grudge"};

    /** The last ticks of a telegraph in which the aimed spot no longer follows the target. */
    public static final int FREEZE = 10;

    /**
     * The phase for a health share. Phase 1 holds while the lock is up (his health cannot drop anyway), phase 2 runs from the lock's break down to 50 percent, phase 3 below that, phase 4 is the
     * Last Grudge (only entered by {@link Last}). A phase never goes back.
     */
    public static int phaseOf(float healthShare, boolean lockUp, boolean lastGrudge, int current) {
        int want;
        if (lastGrudge) want = P_LAST;
        else if (lockUp) want = P_UNTOUCHABLE;
        else if (healthShare > 0.5f) want = P_KING;
        else want = P_GRUDGE;
        return Math.max(Math.max(0, Math.min(PHASES - 1, current)), want);
    }

    // ================================================================ the move book (ids are never renamed, new ones are appended)
    public static final String BONE_FIST = "bone_fist", CHAIN_LASH = "chain_lash", HELL_BLAST = "hell_blast", VENOM_BULLET = "venom_bullet", GRAVITY = "gravity_pressure",
            OVERLORD = "overlord_undead", TERROR = "terror", SPACE_STEP = "space_step";
    /** Piece 2 (appended): the moves of the King of the Dead phase and of the Great Grudge. */
    public static final String CURSE_WORD = "curse_word", FOUR_ELEMENTS = "four_elements", DARK_SPEARS = "dark_spears", GRUDGE_SCYTHE = "grudge_scythe", SOUL_DRAIN = "soul_drain",
            NETHERWORLD = "netherworld_gate", GREAT_SPHERE = "great_grudge_sphere", DEFILEMENT = "law_of_defilement";
    public static final List<String> BOOK = List.of(BONE_FIST, CHAIN_LASH, HELL_BLAST, VENOM_BULLET, GRAVITY, OVERLORD, TERROR, SPACE_STEP,
            CURSE_WORD, FOUR_ELEMENTS, DARK_SPEARS, GRUDGE_SCYTHE, SOUL_DRAIN, NETHERWORLD, GREAT_SPHERE, DEFILEMENT);

    /** The phase from which a move may be used (the first phase of the spec's table; later moves are appended with their own). */
    public static int openingPhase(String id) {
        return switch (id) {
            case BONE_FIST, CHAIN_LASH, HELL_BLAST, VENOM_BULLET, GRAVITY, OVERLORD, TERROR, SPACE_STEP -> P_UNTOUCHABLE;
            case CURSE_WORD, FOUR_ELEMENTS, DARK_SPEARS, GRUDGE_SCYTHE, SOUL_DRAIN, NETHERWORLD -> P_KING;
            case GREAT_SPHERE, DEFILEMENT -> P_GRUDGE;
            default -> P_UNTOUCHABLE;
        };
    }

    /** Moves that reach far (used when someone keeps out of melee: see {@link Habit}). */
    public static boolean ranged(String id) {
        return HELL_BLAST.equals(id) || VENOM_BULLET.equals(id) || TERROR.equals(id) || SPACE_STEP.equals(id) || DARK_SPEARS.equals(id) || SOUL_DRAIN.equals(id) || FOUR_ELEMENTS.equals(id) || CURSE_WORD.equals(id);
    }

    // ================================================================ hits
    /** One hit on a player never takes more than this share of their maximum health. */
    public static float capHit(float dealt, float victimMaxHealth, double share) {
        if (!(dealt > 0f)) return 0f;
        float cap = (float) (Math.max(1f, victimMaxHealth) * Math.max(0.05, Math.min(0.95, share)));
        return Math.min(dealt, cap);
    }

    // ================================================================ the Untouchable lock
    public enum Cause { STEAL, FURNACE, TIMEOUT, ADMIN }

    /** Stun after the lock breaks (5 s) and the shortest time the fight can go before the safety net breaks the lock. */
    public static final int STUN_TICKS = 100;

    /** The Untouchable state: every attack passes through him until something breaks it; the break stuns him. */
    public static final class Lock {
        private boolean up = true;
        private long stunUntil;
        private Cause cause;

        public boolean up() { return up; }

        public Cause cause() { return cause; }

        public boolean stunned(long now) { return stunUntil > now; }

        public long stunUntil() { return stunUntil; }

        /** Breaks the lock. False if it was already broken (a second cause changes nothing, there is one stun per fight). */
        public boolean breakIt(Cause c, long now) {
            if (!up) return false;
            up = false;
            cause = c;
            stunUntil = now + STUN_TICKS;
            return true;
        }

        public void reset() {
            up = true;
            stunUntil = 0L;
            cause = null;
        }

        /** Loads a saved state (a restart in the middle of a fight). */
        public void restore(boolean wasUp, long stunLeft, long now) {
            up = wasUp;
            stunUntil = stunLeft > 0 ? now + stunLeft : 0L;
        }
    }

    /** The grudge furnace: three cores; breaking the third breaks the lock. A core counts once however often it is reported. */
    public static final class Furnace {
        public static final int CORES = 3;
        private final boolean[] broken = new boolean[CORES];

        public int brokenCount() {
            int n = 0;
            for (boolean b : broken) if (b) n++;
            return n;
        }

        /** Marks a core (0..2) broken; true when this call broke the last one. */
        public boolean breakCore(int index) {
            if (index < 0 || index >= CORES || broken[index]) return false;
            broken[index] = true;
            return brokenCount() == CORES;
        }

        public boolean allBroken() { return brokenCount() == CORES; }

        public void reset() { java.util.Arrays.fill(broken, false); }
    }

    /** The safety net (until the furnace exists as a room): the lock breaks by itself after this many fight ticks when the setting is above 0. */
    public static boolean autoBreakDue(long fightTicks, int seconds, boolean lockUp) { return lockUp && seconds > 0 && fightTicks >= seconds * 20L; }

    // ================================================================ poise
    /**
     * The poise bar: hits fill it, a full bar breaks his guard (a stagger: he starts nothing and takes extra damage), and for a while after a break he cannot be staggered again, so a group
     * cannot lock him down for ever. He has armour of poise while winding up a heavy move (a hit then adds nothing), so he is only staggered between moves, as in the games he is built after.
     */
    public static final class Poise {
        public static final int REGEN_DELAY = 80, IMMUNE_TICKS = 240;
        private final float max;
        private float value;
        private long lastHit, immuneUntil;

        public Poise(float max) { this.max = Math.max(1f, max); }

        public float value() { return value; }

        public float max() { return max; }

        /** The share filled, 0..1. */
        public float share() { return value / max; }

        public boolean immune(long now) { return immuneUntil > now; }

        /** A hit of poise damage. True if it broke the guard. */
        public boolean hit(float amount, long now, boolean hyperArmor) {
            lastHit = now;
            if (hyperArmor || immune(now) || !(amount > 0f)) return false;
            value += amount;
            if (value < max) return false;
            value = 0f;
            immuneUntil = now + IMMUNE_TICKS;
            return true;
        }

        /** Per-tick recovery: after a quiet spell the bar drains. */
        public void tick(long now) {
            if (value > 0f && now - lastHit > REGEN_DELAY) value = Math.max(0f, value - max * 0.01f);
        }

        public void reset() {
            value = 0f;
            lastHit = 0L;
            immuneUntil = 0L;
        }
    }

    /** Poise damage of a hit: a share of the damage plus a flat amount for a heavy blow (a charged or two-handed hit counts double). */
    public static float poiseOf(float damage, boolean heavy) { return Math.max(0f, damage) * (heavy ? 1.0f : 0.5f) + (heavy ? 6f : 0f); }

    /** Extra damage while he is staggered or stunned (the riposte). */
    public static final float RIPOSTE = 1.5f;

    // ================================================================ the threat table (who he fights)
    public static final int MAX_TRACKED = 8;

    /** A bounded, decaying record of who hurt him how much (UUIDs only, never an entity), used to choose his target. */
    public static final class Threat {
        private final Map<UUID, double[]> map = new HashMap<>();      // value, last tick

        public int size() { return map.size(); }

        public void add(UUID id, double amount, long now) {
            if (id == null || !(amount > 0.0)) return;
            double[] cur = map.get(id);
            if (cur == null) {
                if (map.size() >= MAX_TRACKED) evictLowest();
                cur = new double[]{0.0, now};
                map.put(id, cur);
            }
            cur[0] = decayed(cur, now) + amount;
            cur[1] = now;
        }

        private static double decayed(double[] c, long now) { return c[0] * Math.pow(0.995, Math.max(0, now - (long) c[1]) / 20.0); }

        private void evictLowest() {
            UUID low = null;
            double lowest = Double.MAX_VALUE;
            for (Map.Entry<UUID, double[]> e : map.entrySet()) if (e.getValue()[0] < lowest) { lowest = e.getValue()[0]; low = e.getKey(); }
            if (low != null) map.remove(low);
        }

        public double of(UUID id, long now) {
            double[] c = map.get(id);
            return c == null ? 0.0 : decayed(c, now);
        }

        /** The most threatening player that {@code valid} accepts (null when none). */
        public UUID top(Predicate<UUID> valid, long now) {
            UUID best = null;
            double bv = -1.0;
            for (UUID id : map.keySet()) {
                if (!valid.test(id)) continue;
                double v = decayed(map.get(id), now);
                if (v > bv) { bv = v; best = id; }
            }
            return best;
        }

        public void forget(UUID id) { map.remove(id); }

        public void clear() { map.clear(); }
    }

    /**
     * Habits he reacts to (anti-cheese, smart): a player who stays far away (kiting), who stays out of his sight (hugging a pillar) or who is the only one close. Counts ticks; the boss asks
     * what to do. Pure state, reset at the start of a fight.
     */
    public static final class Habit {
        public static final int KITE_TICKS = 80, HIDE_TICKS = 100;
        private int far, hidden;

        public void observe(double distance, boolean visible) {
            far = distance > 14.0 ? Math.min(400, far + 1) : 0;
            hidden = visible ? 0 : Math.min(400, hidden + 1);
        }

        public boolean kiting() { return far >= KITE_TICKS; }

        public boolean hiding() { return hidden >= HIDE_TICKS; }

        public void reset() {
            far = 0;
            hidden = 0;
        }
    }

    /** A random delay on top of a base, so the rhythm of his attacks cannot be memorised (0 spread = none). */
    public static int jitter(Random rng, int base, int spread) { return Math.max(0, base) + (spread <= 0 ? 0 : rng.nextInt(spread + 1)); }

    /** The same with any source of a random int below a bound (the game's RandomSource is not a java.util.Random). */
    public static int jitter(int base, int spread, java.util.function.IntUnaryOperator below) { return Math.max(0, base) + (spread <= 0 ? 0 : below.applyAsInt(spread + 1)); }

    // ================================================================ the Grudge Pool
    public static final int GRUDGE_MAX = 10, WISP_MAX = 12, WISP_TICKS = 160;

    /** Grudge after he inhales {@code wisps} wisps; {@code furnaceBroken} halves what he gains. Never above {@link #GRUDGE_MAX}. */
    public static int grudgeAfter(int current, int wisps, boolean furnaceBroken) {
        int gain = furnaceBroken ? wisps / 2 : wisps;
        return Math.max(0, Math.min(GRUDGE_MAX, current + Math.max(0, gain)));
    }

    /** +4 percent damage per Grudge. */
    public static float grudgeFactor(int grudge) { return 1.0f + 0.04f * Math.max(0, Math.min(GRUDGE_MAX, grudge)); }

    // ================================================================ summons
    public static final int UNDEAD_MAX = 10;

    /** How many undead one summoning calls: 4 plus 1 per extra player, never above the cap with those already standing. */
    public static int summonCount(int players, int alive, int cap) {
        int want = 4 + Math.max(0, players - 1);
        return Math.max(0, Math.min(want, Math.max(0, Math.min(UNDEAD_MAX, cap)) - Math.max(0, alive)));
    }

    // ================================================================ the Last Grudge
    public static final int LAST_TICKS = 240;           // 12 s
    public static final float LAST_SHARE = 0.80f;       // outside a light the blast takes 80 percent of a player's maximum health

    /** Lights: at least three, and enough seats (three each) for every player. */
    public static int lights(int players) { return Math.max(3, (Math.max(1, players) + 2) / 3); }

    /** A light protects up to three players; the extra lights appear for bigger groups. */
    public static int lightSeats(int lights) { return lights * 3; }

    /** The blast on one player: 0 inside a light; outside it takes 80 percent of the maximum, but never kills a player who was at full health. */
    public static float lastBlast(float health, float maxHealth, boolean inLight) {
        if (inLight || !(maxHealth > 0f)) return 0f;
        float hit = maxHealth * LAST_SHARE;
        boolean full = health >= maxHealth - 0.01f;
        return full ? Math.min(hit, Math.max(0f, health - 1f)) : hit;
    }

    // ================================================================ Last Grudge entry
    /** Tracks the Last Grudge sequence: entered once when a blow would kill him, runs {@link #LAST_TICKS}, then ends. */
    public static final class Last {
        private boolean used;
        private long start = -1;

        public boolean used() { return used; }

        public boolean active(long now) { return start >= 0 && now - start < LAST_TICKS; }

        public boolean due(long now) { return start >= 0 && now - start >= LAST_TICKS && used; }

        /** Starts the sequence if it was never used. */
        public boolean begin(long now) {
            if (used) return false;
            used = true;
            start = now;
            return true;
        }

        public long started() { return start; }

        public void reset() {
            used = false;
            start = -1;
        }

        public void restore(boolean wasUsed, long startedAt) {
            used = wasUsed;
            start = startedAt;
        }
    }

    /** A damage that would take him to 0 is turned into one that leaves 1 health the first time (the Last Grudge begins instead of his death); false when he is already past it. */
    public static float beforeDeath(float health, float amount, Last last, long now, boolean lastGrudgeEnabled) {
        if (!lastGrudgeEnabled || amount < health || last.used()) return amount;
        last.begin(now);
        return Math.max(0f, health - 1f);
    }

    /** Wisps and undead lists are small; a helper for tests and for the entity to trim a list to its cap. */
    public static <T> List<T> trim(List<T> list, int cap) { return list.size() <= cap ? list : new ArrayList<>(list.subList(list.size() - cap, list.size())); }

    // ================================================================ Mind Reading (phase 2): he dodges the kind of attack you use most
    public static final int K_MELEE = 0, K_RANGED = 1, K_MAGIC = 2, K_FIRE = 3, K_OTHER = 4, KINDS = 5;
    public static final int READ_EVERY = 400, DODGE_TICKS = 120;

    /** The kind of an attack from what the game says about it (pure: the boss passes the facts). */
    public static int kindOf(boolean fire, boolean projectile, boolean magic, boolean meleeByEntity) {
        if (fire) return K_FIRE;
        if (projectile) return K_RANGED;
        if (magic) return K_MAGIC;
        return meleeByEntity ? K_MELEE : K_OTHER;
    }

    /**
     * Counts the kinds of attack he has taken; every {@link #READ_EVERY} ticks he reads the most used kind and dodges it for {@link #DODGE_TICKS} (a red eye over his hand shows which). A kind used
     * fewer than three times is not read, so one stray blow does not switch him on. The counts restart after each reading, so the players can change what they use and he must read again.
     */
    public static final class Reader {
        private final int[] counts = new int[KINDS];
        private long nextRead = READ_EVERY, dodgeUntil;
        private int dodging = -1;

        public void record(int kind) { if (kind >= 0 && kind < KINDS) counts[kind]++; }

        /** Called every second or so: returns the kind he has just started to dodge, or -1. */
        public int tick(long now) {
            if (now < nextRead) return -1;
            nextRead = now + READ_EVERY;
            int best = -1, bv = 2;
            for (int k = 0; k < KINDS; k++) if (counts[k] > bv) { bv = counts[k]; best = k; }
            java.util.Arrays.fill(counts, 0);
            if (best < 0) return -1;
            dodging = best;
            dodgeUntil = now + DODGE_TICKS;
            return best;
        }

        public boolean dodges(int kind, long now) { return dodging == kind && now < dodgeUntil; }

        public int dodging(long now) { return now < dodgeUntil ? dodging : -1; }

        public void reset() {
            java.util.Arrays.fill(counts, 0);
            nextRead = READ_EVERY;
            dodgeUntil = 0L;
            dodging = -1;
        }
    }

    // ================================================================ the Grudge Pool wisps (effect only, no entity): a wisp is a point that lives 8 s and dies when a player walks into it
    public static final double WISP_TOUCH = 1.6;

    public static final class Wisps {
        private final double[][] at = new double[WISP_MAX][4];       // x, y, z, expiry tick
        private int n;

        public int count() { return n; }

        /** Adds a wisp; the oldest goes when twelve stand. */
        public void add(double x, double y, double z, long now) {
            if (n == WISP_MAX) { System.arraycopy(at, 1, at, 0, WISP_MAX - 1); n--; }
            at[n][0] = x; at[n][1] = y; at[n][2] = z; at[n][3] = now + WISP_TICKS;
            n++;
        }

        /** Drops the expired ones; returns how many went. */
        public int expire(long now) {
            int out = 0;
            for (int i = n - 1; i >= 0; i--) if (at[i][3] <= now) { remove(i); out++; }
            return out;
        }

        /** A player at (x, y, z) touches the wisps: those within {@link #WISP_TOUCH} are destroyed; returns how many. */
        public int touch(double x, double y, double z) {
            int out = 0;
            for (int i = n - 1; i >= 0; i--) {
                double dx = at[i][0] - x, dy = at[i][1] - y, dz = at[i][2] - z;
                if (dx * dx + dy * dy + dz * dz <= WISP_TOUCH * WISP_TOUCH) { remove(i); out++; }
            }
            return out;
        }

        /** He inhales them all: returns how many, and none are left. */
        public int takeAll() {
            int c = n;
            n = 0;
            return c;
        }

        public double[] get(int i) { return at[i]; }

        public void clear() { n = 0; }

        private void remove(int i) {
            System.arraycopy(at, i + 1, at, i, n - i - 1);
            n--;
        }
    }

    /** The inhale of the Grudge Pool: every 10 s, from phase 2, when at least one wisp stands (a 1.5 s warning comes first). */
    public static final int INHALE_EVERY = 200, INHALE_WARN = 30;

    public static boolean inhaleDue(long now, long lastInhale, int wisps, int phase) { return phase >= P_KING && wisps > 0 && now - lastInhale >= INHALE_EVERY; }

    // ================================================================ Curse Word: "Kneel" or "Silence"; the word is shown first, then judged 1 s later
    public static final int WORD_KNEEL = 0, WORD_SILENCE = 1;

    public static int pickWord(int roll) { return Math.floorMod(roll, 2) == 0 ? WORD_KNEEL : WORD_SILENCE; }

    /** Kneel: crouching is the answer. Silence: standing still is. A player who gets it wrong is judged. */
    public static boolean cursed(int word, boolean sneaking, double horizontalSpeedSqr) {
        return word == WORD_KNEEL ? !sneaking : horizontalSpeedSqr > 0.0009;
    }

    // ================================================================ the Great Grudge Sphere: it falls after 5 s unless the players land six blows on him (the stand-in for hitting its rings)
    public static final int SPHERE_TICKS = 100, SPHERE_HITS = 6;

    public static final class Sphere {
        private long until = -1;
        private int hits;

        public boolean up(long now) { return until >= 0 && now < until; }

        public void begin(long now) {
            until = now + SPHERE_TICKS;
            hits = 0;
        }

        /** A blow on him while the sphere charges. True when it was the sixth (the sphere breaks). */
        public boolean hit(long now) {
            if (!up(now)) return false;
            hits++;
            if (hits < SPHERE_HITS) return false;
            until = -1;
            return true;
        }

        /** The sphere has run its time without breaking: it falls (once). */
        public boolean falls(long now) {
            if (until < 0 || now < until) return false;
            until = -1;
            return true;
        }

        public int hits() { return hits; }

        public void reset() {
            until = -1;
            hits = 0;
        }
    }
}
