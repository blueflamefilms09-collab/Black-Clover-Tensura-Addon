package com.newuniverse.nusmp.modeladder;

import com.newuniverse.nusmp.skill.summon.hell.HellRules;

/**
 * Why: the mode ladder (Normal -> Trial -> Purgatory -> Abyss -> Hell) in plain numbers, without Minecraft classes, so it can be tested on its own. Each step makes foes hit harder and the player's
 * hits weaker, gives more drops and a longer weakness after death, and slows EP growth at the start of the step but speeds it up at its end. Hell reuses the Summoner's {@link HellRules} curve
 * (slow start, no last level). Nothing here ever takes EP away: growth is a factor on future gains only. Pure.
 */
public final class LadderRules {
    private LadderRules() {}

    public static final int NORMAL = 0, TRIAL = 1, PURGATORY = 2, ABYSS = 3, HELL = 4, TOP = HELL;
    private static final String[] NAMES = {"Normal", "Trial", "Purgatory", "Abyss", "Hell"};
    private static final double[] TAKEN = {1.0, 1.25, 1.5, 2.0, 2.5};
    private static final double[] DEALT = {1.0, 0.9, 0.8, 0.7, 0.6};
    private static final double[] GROW_LOW = {1.0, 0.8, 0.6, 0.4, 0.2};
    private static final double[] GROW_HIGH = {1.0, 1.2, 1.4, 1.6, 1.5};
    private static final double[] DROPS = {0.0, 0.25, 0.5, 0.75, 1.0};
    private static final int[] WEAK_SECONDS = {0, 30, 60, 90, 120};
    /** Points to fill the bar of a step (Normal has none; Hell uses HellRules levels and never ends). */
    private static final double[] NEED = {0, 3000, 9000, 25000, 0};
    /** A boss gives the trial seal when its EP is at least this share of the player's. */
    public static final double SEAL_EP_SHARE = 0.5;
    public static final long DOWN_COOLDOWN_MS = 24L * 60 * 60 * 1000;

    public static int clamp(int step) { return Math.max(NORMAL, Math.min(TOP, step)); }
    public static String name(int step) { return NAMES[clamp(step)]; }
    /** The step whose name or number is given, or -1. */
    public static int parse(String s) {
        if (s == null) return -1;
        for (int i = 0; i <= TOP; i++) if (NAMES[i].equalsIgnoreCase(s.trim()) || String.valueOf(i).equals(s.trim())) return i;
        return -1;
    }
    /** Factor on the damage a non-player foe deals to the player. */
    public static double taken(int step) { return TAKEN[clamp(step)]; }
    /** Factor on the damage the player deals to a non-player foe. */
    public static double dealt(int step) { return DEALT[clamp(step)]; }
    /** Chance (0..1) that a kill's stackable drops are given twice. */
    public static double dropChance(int step) { return DROPS[clamp(step)]; }
    public static int weakSeconds(int step) { return WEAK_SECONDS[clamp(step)]; }

    /** The saved state of one player. level is only used on Hell (HellRules level); seal = a strong enough boss was beaten on this step; lastDown = ms of the last step down. */
    public record State(int step, int level, double points, boolean seal, long lastDown) {
        public static final State FRESH = new State(NORMAL, 1, 0, false, 0);
        public State { step = clamp(step); level = Math.max(1, level); points = Double.isFinite(points) ? Math.max(0, points) : 0; }
    }

    /** How full the bar of the current step is, 0..1 (Hell: the bar to the next Hell level). */
    public static double part(State s) {
        if (s.step() == NORMAL) return 1;
        if (s.step() == HELL) return Math.min(1, s.points() / HellRules.need(s.level()));
        return Math.min(1, s.points() / NEED[s.step()]);
    }

    /** Factor on EP gain: Normal 1; Trial..Abyss from GROW_LOW at an empty bar to GROW_HIGH at a full one; Hell the HellRules curve of its level. */
    public static double growth(State s) {
        if (s.step() == NORMAL) return 1;
        if (s.step() == HELL) return HellRules.growth(s.level());
        return GROW_LOW[s.step()] + (GROW_HIGH[s.step()] - GROW_LOW[s.step()]) * part(s);
    }

    /** Adds kill points to the bar (Normal keeps no bar). */
    public static State add(State s, double points) {
        if (s.step() == NORMAL || !(points > 0) || points >= 1e12) return s;
        if (s.step() == HELL) { HellRules.State h = HellRules.add(new HellRules.State(s.level(), s.points()), points); return new State(HELL, h.level(), h.points(), s.seal(), s.lastDown()); }
        return new State(s.step(), s.level(), Math.min(NEED[s.step()], s.points() + points), s.seal(), s.lastDown());
    }

    /** Does beating this foe give the trial seal (a boss with at least half of the player's EP, while a higher step exists)? */
    public static boolean earnsSeal(State s, boolean boss, double foeEp, double ownEp) {
        return boss && s.step() < TOP && !s.seal() && foeEp > 0 && foeEp >= SEAL_EP_SHARE * Math.max(1, ownEp);
    }

    public static boolean canClimb(State s, int maxStep) { return s.seal() && s.step() < Math.min(TOP, clamp(maxStep)); }
    public static State climb(State s) { return new State(s.step() + 1, 1, 0, false, s.lastDown()); }

    /** Milliseconds until a step down is allowed (0 = now). */
    public static long downWait(State s, long now) { return s.lastDown() <= 0 ? 0 : Math.max(0, s.lastDown() + DOWN_COOLDOWN_MS - now); }
    public static boolean canDown(State s, long now) { return s.step() > NORMAL && downWait(s, now) == 0; }
    /** One step down: the progress of the step left behind is lost, EP is not touched. */
    public static State down(State s, long now) { return new State(s.step() - 1, 1, 0, false, now); }

    /**
     * The amount of the ladder's ADD_MULTIPLIED_TOTAL modifier on the gain attributes. The Summoner's Hell Mode writes its own modifier (factor hell); the two must never multiply, so the total is the
     * lower of the two when the Summoner's is there, else the ladder's own factor.
     */
    public static double modifier(double ladder, boolean hasHell, double hell) {
        if (!(ladder > 0)) ladder = 1;
        if (!hasHell || !(hell > 0)) return ladder - 1;
        return Math.min(ladder, hell) / hell - 1;
    }
}
