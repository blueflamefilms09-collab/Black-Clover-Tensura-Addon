package com.newuniverse.nusmp.souls;

/**
 * How good a fighter is. The intelligence is the same code for everybody; a weak fighter only reacts later, defends less and learns slower.
 * @param reaction ticks between something happening and the fighter knowing it (a human needs about 5). Never 0: that is input reading and feels like cheating
 * @param defend   0-1, chance to answer an attack it saw with a dodge or a guard (stamina lowers it)
 * @param punish   0-1, how hard it goes for a healing or recovering target
 * @param learn    0-1, how fast it adapts to the target's habits
 * @param sharp    0-1, how often it takes the best move instead of merely a good one
 * @param chain    attacks in a row before it must give the player room
 * @param rest     ticks of that room: the player's turn. Never 0
 */
public record SoulsProfile(int reaction, double defend, double punish, double learn, double sharp, int chain, int rest) {
    public SoulsProfile {
        reaction = Math.max(5, reaction); chain = Math.max(1, chain); rest = Math.max(12, rest);
        defend = c(defend); punish = c(punish); learn = c(learn); sharp = c(sharp);
    }
    private static double c(double v) { return Math.max(0, Math.min(1, v)); }
    public static final SoulsProfile GRUNT = new SoulsProfile(14, .12, .25, .15, .35, 2, 45);
    public static final SoulsProfile KNIGHT = new SoulsProfile(10, .30, .50, .35, .60, 3, 34);
    public static final SoulsProfile CAPTAIN = new SoulsProfile(8, .45, .70, .55, .75, 4, 28);
    public static final SoulsProfile BOSS = new SoulsProfile(7, .40, .80, .75, .85, 4, 26);
    public static final SoulsProfile LEGEND = new SoulsProfile(6, .55, .90, .90, .92, 5, 22);
    /** The next form of a boss: a little faster and longer strings, still readable. */
    public SoulsProfile enraged() { return new SoulsProfile(reaction - 1, defend + .05, punish + .1, learn + .05, sharp + .05, chain + 1, rest - 5); }
}
