package com.newuniverse.nusmp.skill.rules;

/**
 * Why: Wave Lash (Wavecaller Adept, docs/gacha/follower_skills_spec.md) is the prototype active of the follower skills: a whip of water that strikes what you look at. Its numbers live here,
 * Minecraft-free and testable. Worst case per cast (rule 11): one target + splash capped at {@link #MAX_TARGETS}, one effect packet to players within 96 blocks.
 */
public final class WaveLashRules {
    private WaveLashRules() {}

    /** Hard cap on creatures hit by one cast (the target and its splash together). */
    public static final int MAX_TARGETS = 4;

    public static double damage(double configDamage, Tier tier) { return Math.max(0, configDamage) * tier.pick(1.0, 1.5, 1.5); }

    public static double range(Tier tier) { return tier.pick(14.0, 18.0, 18.0); }

    /** Blocks around the impact that the splash reaches. */
    public static double splashRadius(Tier tier) { return tier.pick(2.0, 2.5, 2.5); }

    /** Share of the damage the splash does to creatures next to the target. */
    public static double splashShare() { return 0.5; }

    /** Ticks of Slowness the soaked target keeps. */
    public static int soakTicks(Tier tier) { return tier.pick(40, 60, 60); }

    /** How hard the lash throws the target back along the whip (blocks per tick of velocity), small so it never launches anyone. */
    public static double knockback(Tier tier) { return tier.pick(0.35, 0.5, 0.5); }

    /** Mastery earned per cast: only a lash that hit something teaches. */
    public static int masteryGain(boolean hit) { return hit ? 1 : 0; }
}
