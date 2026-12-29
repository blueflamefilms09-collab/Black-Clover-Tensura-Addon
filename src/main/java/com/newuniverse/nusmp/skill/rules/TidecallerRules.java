package com.newuniverse.nusmp.skill.rules;

/**
 * Why: the numbers and tables of the Wavecaller Adept's skill set (docs/gacha/follower_skills_spec.md), Minecraft-free and testable: the six actives of Tidecaller's Dominion (the mode wheel),
 * their cost, cooldown, reach and damage, and the five passives that sit under the skill's ONE Tensura toggle. Worst case per press (rule 11): {@link #MAX_HITS} damage calls, at most
 * {@link #MAX_PACKETS} effect packets; passives: one pass a second per toggled-on player, at most {@link #SCAN_FOES} foes touched.
 */
public final class TidecallerRules {
    private TidecallerRules() {}

    public static final int LASH = 0, BARRIER = 1, DASH = 2, MAELSTROM = 3, TSUNAMI = 4, SALVO = 5, MODES = 6;
    public static final String[] IDS = {"wave_lash", "tidal_barrier", "riptide_dash", "maelstrom", "tsunami_call", "pearl_salvo"};
    public static final String[] NAMES = {"Wave Lash", "Tidal Barrier", "Riptide Dash", "Maelstrom", "Tsunami Call", "Pearl Salvo"};
    /** Flat magicule price per active (scaled by the server's adept.costScale). */
    private static final double[] COST = {120, 150, 100, 260, 380, 200};
    /** Cooldown in ticks per active. */
    private static final int[] COOLDOWN = {30, 200, 100, 300, 600, 160};
    /** Damage factor of an active against the skill's base damage (0 = no damage move). */
    private static final double[] DAMAGE = {1.0, 0.0, 0.0, 1.2, 2.4, 0.5};
    private static final double[] RANGE = {14, 4, 9, 16, 14, 18};

    public static final int MAX_HITS = 8, MAX_PACKETS = 5, SCAN_FOES = 8;
    /** Passive refresh period and effect length: the effects are always a bit longer than the period so they never flicker. */
    public static final int PASSIVE_PERIOD = 20, PASSIVE_TICKS = 60;
    public static final double AURA_RADIUS = 6.0, SIGHT_RADIUS = 16.0;

    /** Magicules the Dominion's toggle takes each second while it is on (x the server's drain setting and the cost scale); a mastered caster pays a quarter less. */
    public static final double DRAIN_PER_SECOND = 12.0;

    public static double drain(double drainScale, double costScale, boolean mastered) {
        return DRAIN_PER_SECOND * Math.max(0, drainScale) * Math.max(0, costScale) * (mastered ? 0.75 : 1.0);
    }

    public static int mode(int m) { return Math.floorMod(m, MODES); }

    public static double cost(int m, double costScale) { return COST[mode(m)] * Math.max(0, costScale); }

    public static int cooldownTicks(int m, boolean mastered) { int c = COOLDOWN[mode(m)]; return mastered ? (int) Math.round(c * 0.8) : c; }

    public static double damage(int m, double baseDamage, double damageScale, boolean mastered) {
        return Math.max(0, baseDamage) * DAMAGE[mode(m)] * Math.max(0, damageScale) * (mastered ? 1.5 : 1.0);
    }

    public static double range(int m, boolean mastered) { return RANGE[mode(m)] * (mastered ? 1.25 : 1.0); }

    /** Regeneration / Resistance level of the passives: 0 before mastery, 1 after. */
    public static int passiveAmp(boolean mastered) { return mastered ? 1 : 0; }

    /** Absorption points the Tidal Barrier gives. */
    public static float barrierAbsorb(boolean mastered) { return mastered ? 12f : 8f; }

    /** Absorption points of the Pearl Ward (the Extra skill). */
    public static float wardAbsorb(boolean mastered) { return mastered ? 16f : 10f; }

    public static int nextMode(int mode, boolean reverse) { return Math.floorMod(mode + (reverse ? -1 : 1), MODES); }
}
