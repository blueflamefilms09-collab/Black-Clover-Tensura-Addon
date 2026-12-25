package com.newuniverse.nusmp.shishou;

import java.util.List;

/**
 * Why (owner, 7.x): the skill-crystal system. Crystals that drop (Tensura's low, medium and high magic crystals and this mod's Mana Core) have a LOW chance to carry a skill, and a rare "crystal bearer" mob (like an
 * Apotheosis affixed mob: it glows) always drops one. Only Shishou's wielder can absorb it: the skill becomes one of the sword's Borrowed skills (cast with the sword's mana). Pure numbers, no game classes. Chances
 * are per crystal dropped, scaled by the server setting {@code crystalSkillPercent} (100 = as listed, 0 = off).
 */
public final class SkillCrystalRules {
    private SkillCrystalRules() {}

    public static final String TAG = "NuSkillCrystal";                 // the entry idx in the crystal's custom data
    public static final String BEARER_TAG = "NuCrystalBearer";         // on a mob that was marked at spawn
    public static final int DEFAULT_BEARER_PERMILLE = 20;               // 2 % of hostile mobs are crystal bearers

    /** Percent chance that a dropped crystal of this grade (1 low, 2 medium, 3 high, 4 Mana Core) carries a skill. */
    public static double chancePercent(int grade) {
        return switch (grade) { case 1 -> 3.0; case 2 -> 6.0; case 3 -> 12.0; case 4 -> 25.0; default -> 0.0; };
    }

    /** Does this roll (0 to 1) carry a skill: the chance scaled by the setting, never above 100 %. */
    public static boolean carries(int grade, int scalePercent, double roll) {
        double p = Math.min(100.0, chancePercent(grade) * Math.max(0, scalePercent) / 100.0);
        return p > 0.0 && roll >= 0.0 && roll * 100.0 < p;
    }

    /** Is this roll (0 to 1) a crystal bearer, given a chance in thousandths. */
    public static boolean bearer(int permille, double roll) { return permille > 0 && roll >= 0.0 && roll * 1000.0 < permille; }

    /** The weight of a table entry for the pick: Skill Eater's own chance when it has one, else 5. */
    public static int weight(boolean stealable, int percent) { return stealable ? Math.max(1, percent) : 5; }

    /** Picks an index by weight (roll 0 to 1); -1 for an empty list. */
    public static int pick(List<Integer> weights, double roll) {
        long total = 0;
        for (int w : weights) total += Math.max(0, w);
        if (total <= 0) return -1;
        double r = Math.max(0.0, Math.min(0.999999, roll)) * total;
        for (int i = 0; i < weights.size(); i++) { r -= Math.max(0, weights.get(i)); if (r < 0) return i; }
        return weights.size() - 1;
    }
}
