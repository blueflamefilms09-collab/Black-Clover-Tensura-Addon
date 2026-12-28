package com.newuniverse.nusmp.modeladder;

import com.newuniverse.nusmp.skill.summon.hell.HellRules;

/**
 * Why: the mode ladder (Normal -> Trial -> Purgatory -> Abyss -> Hell) in plain numbers, without Minecraft classes, so it can be tested on its own. Each step makes foes hit harder and the player's
 * hits weaker, gives more drops and a longer weakness after death, and slows EP growth at the start of the step but speeds it up at its end. Hell reuses the Summoner's {@link HellRules} curve
 * (slow start, no last level). Nothing here ever takes EP away: growth is a factor on future gains only. Pure.
 * <p>Since 7.62.0 (owner) there are three difficulties instead of five steps: Normal, Extra, and then Hell or Heaven. Hell is the harder one with the better drops and the growth that never ends; Heaven
 * hits less hard, grows steadily and has no weakness after death, but gives fewer drops and a death costs half of its bar. The five old steps stay in the code ({@code threeModes = false}); a player on
 * Trial, Purgatory or Abyss counts as Extra. New numbers come in slowly over {@link #EASE_MS}, so nobody is hit by a new difficulty from one second to the next.
 */
public final class LadderRules {
    private LadderRules() {}

    public static final int NORMAL = 0, TRIAL = 1, PURGATORY = 2, ABYSS = 3, HELL = 4, TOP = HELL, EXTRA = 5, HEAVEN = 6;   // saved numbers: append only
    private static final String[] NAMES = {"Normal", "Trial", "Purgatory", "Abyss", "Hell", "Extra", "Heaven"};
    private static final double[] TAKEN = {1.0, 1.25, 1.5, 2.0, 2.5, 1.5, 1.75};
    private static final double[] DEALT = {1.0, 0.9, 0.8, 0.7, 0.6, 0.85, 0.75};
    private static final double[] GROW_LOW = {1.0, 0.8, 0.6, 0.4, 0.2, 0.8, 1.0};
    private static final double[] GROW_HIGH = {1.0, 1.2, 1.4, 1.6, 1.5, 1.3, 1.3};
    private static final double[] DROPS = {0.0, 0.25, 0.5, 0.75, 1.0, 0.5, 0.25};
    private static final int[] WEAK_SECONDS = {0, 30, 60, 90, 120, 45, 0};
    /** Points to fill the bar of a step (Normal has none; Hell uses HellRules levels and never ends). */
    private static final double[] NEED = {0, 3000, 9000, 25000, 0, 9000, 25000};
    /** A boss gives the trial seal when its EP is at least this share of the player's. */
    public static final double SEAL_EP_SHARE = 0.5;
    public static final long DOWN_COOLDOWN_MS = 24L * 60 * 60 * 1000;
    /** How long the numbers of a new difficulty take to come in. */
    public static final long EASE_MS = 20L * 60 * 1000;

    public static int clamp(int step) { return step < NORMAL ? NORMAL : step > HEAVEN ? HELL : step; }

    /** How high a difficulty is (for {@code maxStep} and "is there a higher one"): Extra counts as the first step, Heaven as high as Hell. */
    public static int height(int step) { return clamp(step) == EXTRA ? TRIAL : clamp(step) == HEAVEN ? HELL : clamp(step); }

    /** The same place on the other ladder: the five steps become the three difficulties, or back. */
    public static int as(int step, boolean three) {
        int s = clamp(step);
        if (three) return s == TRIAL || s == PURGATORY || s == ABYSS ? EXTRA : s;
        return s == EXTRA ? PURGATORY : s == HEAVEN ? HELL : s;
    }

    /** The old step whose rewards a difficulty gets where something else in the mod asks for a step 0..4. */
    public static int reward(int step) { return as(step, false); }

    /** The step above, or -1. Three difficulties: from Extra the player chooses Hell or Heaven. */
    public static int above(int step, boolean three, boolean heaven) {
        if (height(step) >= TOP) return -1;
        return !three ? clamp(step) + 1 : clamp(step) == NORMAL ? EXTRA : heaven ? HEAVEN : HELL;
    }

    /** The step below (Normal stays Normal). */
    public static int below(int step) { return height(step) >= TOP && clamp(step) == HEAVEN ? EXTRA : clamp(step) == EXTRA ? NORMAL : Math.max(NORMAL, clamp(step) - 1); }

    /**
     * Where a player belongs who holds skills that need a difficulty (three difficulties only): a Hell or Heaven skill puts them there (the one they are on already wins, Hell before Heaven), an Extra
     * skill lifts them to Extra. Never lower than where they are, never above {@code maxStep}.
     */
    public static int pushed(int step, boolean extra, boolean hell, boolean heaven, int maxStep) {
        if (height(step) >= TOP) return step;
        if ((hell || heaven) && maxStep >= TOP) return hell ? HELL : HEAVEN;
        return (extra || hell || heaven) && step == NORMAL && maxStep > NORMAL ? EXTRA : step;
    }

    /** From 0 (just entered) to 1 (the full numbers). */
    static double ease(State s, long now) { return s.since() <= 0 ? 1 : Math.max(0, Math.min(1, (now - s.since()) / (double) EASE_MS)); }
    /** {@link #taken(int)} while the new numbers come in. */
    public static double taken(State s, long now) { return taken(s.from()) + (taken(s.step()) - taken(s.from())) * ease(s, now); }
    /** {@link #dealt(int)} while the new numbers come in. */
    public static double dealt(State s, long now) { return dealt(s.from()) + (dealt(s.step()) - dealt(s.from())) * ease(s, now); }

    /** A fresh start on another step. The numbers come in slowly only on the way up. */
    public static State enter(State s, int step, long now) {
        boolean up = height(step) > height(s.step());
        return new State(step, 1, 0, false, s.lastDown(), up ? s.step() : step, up ? now : 0);
    }

    /** What a death costs: on Heaven half of the bar, elsewhere nothing. */
    public static State death(State s) { return s.step() == HEAVEN ? s.with(s.level(), s.points() / 2) : s; }
    public static String name(int step) { return NAMES[clamp(step)]; }
    /** The step whose name or number is given, or -1. */
    public static int parse(String s) {
        if (s == null) return -1;
        for (int i = 0; i < NAMES.length; i++) if (NAMES[i].equalsIgnoreCase(s.trim()) || String.valueOf(i).equals(s.trim())) return i;
        return -1;
    }
    /** Factor on the damage a non-player foe deals to the player. */
    public static double taken(int step) { return TAKEN[clamp(step)]; }
    /** Factor on the damage the player deals to a non-player foe. */
    public static double dealt(int step) { return DEALT[clamp(step)]; }
    /** Chance (0..1) that a kill's stackable drops are given twice. */
    public static double dropChance(int step) { return DROPS[clamp(step)]; }
    public static int weakSeconds(int step) { return WEAK_SECONDS[clamp(step)]; }

    /** The saved state of one player. level is only used on Hell (HellRules level); seal = a strong enough boss was beaten on this step; lastDown = ms of the last step down; from/since = the step before and when this one began. */
    public record State(int step, int level, double points, boolean seal, long lastDown, int from, long since) {
        public State(int step, int level, double points, boolean seal, long lastDown) { this(step, level, points, seal, lastDown, step, 0); }
        State with(int level, double points) { return new State(step, level, points, seal, lastDown, from, since); }
        State sealed(boolean on) { return new State(step, level, points, on, lastDown, from, since); }
        public static final State FRESH = new State(NORMAL, 1, 0, false, 0);
        public State { step = clamp(step); from = clamp(from); level = Math.max(1, level); points = Double.isFinite(points) ? Math.max(0, points) : 0; }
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
        if (s.step() == HELL) { HellRules.State h = HellRules.add(new HellRules.State(s.level(), s.points()), points); return s.with(h.level(), h.points()); }
        return s.with(s.level(), Math.min(NEED[s.step()], s.points() + points));
    }

    /** Does beating this foe give the trial seal (a boss with at least half of the player's EP, while a higher step exists)? */
    public static boolean earnsSeal(State s, boolean boss, double foeEp, double ownEp) {
        return boss && height(s.step()) < TOP && !s.seal() && foeEp > 0 && foeEp >= SEAL_EP_SHARE * Math.max(1, ownEp);
    }

    public static boolean canClimb(State s, int maxStep) { return s.seal() && height(s.step()) < Math.min(TOP, clamp(maxStep)); }
    /** The four difficulties in the order the hall shows them. */
    public static final int[] DOORS = {NORMAL, EXTRA, HELL, HEAVEN};
    /** May a player go from where they are to difficulty {@code to} now (three difficulties)? "open", "here", or why not: "top" the server's limit, "seal" no boss beaten yet, "step" not the next one, "wait" stepped down less than a day ago. */
    public static String door(State s, int to, int maxStep, long now) {
        if (to == s.step()) return "here";
        if (height(to) > height(s.step())) return height(s.step()) >= Math.min(TOP, clamp(maxStep)) ? "top" : above(s.step(), true, to == HEAVEN) != to ? "step" : s.seal() ? "open" : "seal";
        return height(to) == height(s.step()) || below(s.step()) != to ? "step" : downWait(s, now) > 0 ? "wait" : "open";
    }
    public static State climb(State s) { return new State(s.step() + 1, 1, 0, false, s.lastDown()); }

    /** Milliseconds until a step down is allowed (0 = now). */
    public static long downWait(State s, long now) { return s.lastDown() <= 0 ? 0 : Math.max(0, s.lastDown() + DOWN_COOLDOWN_MS - now); }
    public static boolean canDown(State s, long now) { return s.step() > NORMAL && downWait(s, now) == 0; }
    /** One step down: the progress of the step left behind is lost, EP is not touched. */
    public static State down(State s, long now) { return new State(below(s.step()), 1, 0, false, now); }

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
