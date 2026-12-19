package com.newuniverse.nusmp.skill.summon.hell;

/** Hell Mode in plain numbers, without Minecraft classes. Slow at the start, no last level, strongest at the end. Nothing here ever takes EP away. */
public final class HellRules {
    private HellRules() {}
    public static final int CLEAR = 100;

    /** Factor on EP gain and on the mastery of the Summoner skill: 0.20 at level 1, 1.0 at about level 73, 1.5 from level 100 on. */
    public static double growth(int level) { return .2 + 1.3 * Math.pow(Math.min(1, Math.max(0, level - 1) / (double) (CLEAR - 1)), 1.5); }
    /** Factor on the followers' damage and health: 0.70 at level 1, 1.25 at level 100, then a little more with every level, for ever. */
    public static double power(int level) { return level <= CLEAR ? .7 + .55 * Math.max(0, level - 1) / (CLEAR - 1) : 1.25 + .2 * Math.log(level / (double) CLEAR); }
    /** Hell points from this level to the next. */
    public static double need(int level) { return 30 * Math.pow(Math.max(1, level), 1.1); }
    /** Hell points for one kill by the player or a follower. A weak foe gives almost nothing, so a mob farm does not help; a boss counts 20 times. */
    public static double points(double foeEp, double ownEp, boolean boss) {
        if (!(foeEp > 0)) return 0;
        return 10 * Math.max(.05, Math.min(5, Math.sqrt(foeEp / Math.max(1, ownEp)))) * (boss ? 20 : 1);
    }
    /** For players who had the skill before Hell Mode came: they begin further up, so nobody becomes weaker by the update. mastery 0..1. */
    public static int startLevel(double mastery, boolean ultimate) { double m = Math.max(0, Math.min(1, mastery)); return ultimate ? 60 + (int) Math.round(40 * m) : m <= 0 ? 1 : 10 + (int) Math.round(45 * m); }
    /** Adds points and climbs as many levels as they are worth. */
    public static State add(State s, double points) {
        int l = Math.max(1, s.level); double p = Math.max(0, s.points) + (points > 0 && points < 1e12 ? points : 0);
        while (p >= need(l) && l < 1_000_000) p -= need(l++);
        return new State(l, p);
    }
    public record State(int level, double points) { public float part() { return (float) Math.min(1, points / need(level)); } }
}
