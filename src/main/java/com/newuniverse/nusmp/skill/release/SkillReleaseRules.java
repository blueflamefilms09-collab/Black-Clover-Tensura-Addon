package com.newuniverse.nusmp.skill.release;

/**
 * Why (owner, 7.x): a way for a player to let go of one of this mod's skills, for a lot of stellar gold coins (the shop lady the owner is adding calls {@link SkillRelease}, and so does the command). Pure price rules,
 * in bronze coins (a stellar gold coin is 1,000,000 bronze, see {@code elite.hub.CoinKind}). Dear on purpose but not cruel: a Common skill 1 stellar coin, Extra 2, Unique 5, Ultimate 12, scaled by the server setting
 * {@code skillRelease.priceScalePercent} (100 = as listed, 0 = free, the feature itself is switchable with {@code skillRelease.enabled}).
 */
public final class SkillReleaseRules {
    private SkillReleaseRules() {}

    public static final long STELLAR = 1_000_000L;

    /** @param tier 0 common (and anything unknown), 1 extra, 2 unique, 3 ultimate */
    public static long priceBronze(int tier, int scalePercent) {
        long stellar = switch (tier) { case 1 -> 2L; case 2 -> 5L; case 3 -> 12L; default -> 1L; };
        return stellar * STELLAR * Math.max(0, Math.min(1000, scalePercent)) / 100L;
    }

    /** Skills that cannot be let go while their owner still holds the thing that gives them (the Shinso System follows the sword). */
    public static boolean blocked(String skillPath, boolean holdsSword) {
        return holdsSword && (skillPath.equals("shinso_system") || skillPath.equals("system_lady"));
    }
}
