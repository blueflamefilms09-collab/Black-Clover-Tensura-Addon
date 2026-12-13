package com.newuniverse.nusmp.skill;

/**
 * Pure rules of the Sage-Forge Hammer pair (no Minecraft types, so ForgeRulesTest runs without a game).
 * Why two skills: the hammer's power costs two Ultimate slots. Lord of the Forge is the real skill; Forge Anvil is an empty
 * Ultimate that only holds the second slot. Lord of the Forge refuses every mode while Forge Anvil is missing.
 */
public final class ForgeRules {
    private ForgeRules() {}

    public enum Verdict { OK, NO_HAMMER, NOT_OWNER, NO_ANVIL }

    /** In order: the anvil is checked first (it is the slot rule), then the hammer, then the hammer's owner. */
    public static Verdict canUse(boolean hasAnvilSkill, boolean holdingHammer, boolean ownsHammer) {
        if (!hasAnvilSkill) return Verdict.NO_ANVIL;
        if (!holdingHammer) return Verdict.NO_HAMMER;
        if (!ownsHammer) return Verdict.NOT_OWNER;
        return Verdict.OK;
    }

    // modes, in the order the skill cycles them
    /** 5.78.0 (owner): Synthesis & Separation is no longer a mode of the hammer; {@link #SYNTHESIS} stays only as a retired number (99), the live modes are 0..4. */
    public static final int VAULT = 0, REFORGE = 1, REFINE = 2, ENGRAVE = 3, SEPARATE = 4, MODES = 5, SYNTHESIS = 99;

    /** Base cooldown in ticks (before the class milestone x0.75). Enchanting modes are the long ones, as asked. */
    public static int cooldownTicks(int mode) {
        return switch (mode) {
            case VAULT -> 0;                 // storage + crafting grid + instant smelt (Godly Craftsman: no cooldown either)
            case REFORGE -> 60 * 20;         // 1 min   (Degenerate: no cooldown; raised for a weapon-bound skill)
            case REFINE -> 2 * 60 * 20;      // 2 min
            case SYNTHESIS -> 15 * 60 * 20;  // 15 min  enchant merge / strip (Degenerate's anvil + grindstone)
            case ENGRAVE -> 45 * 60 * 20;    // 45 min  enchant library + engravings (Godly Craftsman)
            case SEPARATE -> 20 * 20;        // 20 s    ore separation / self-cleanse (Degenerate: 5 s)
            default -> 0;
        };
    }

    /** Flat MP price per mode (BalanceLaw may raise it for the class). */
    public static double mpCost(int mode) {
        return switch (mode) {
            case VAULT -> 0;
            case REFORGE -> 500;
            case REFINE -> 1_000;
            case SYNTHESIS -> 5_000;
            case ENGRAVE -> 10_000;
            case SEPARATE -> 300;
            default -> 0;
        };
    }

    /** Mastery shortens the cooldown linearly to 70 % of the base at full mastery (frac 0..1). */
    public static int masteredTicks(int baseTicks, double masteryFrac) {
        double f = Math.max(0.0, Math.min(1.0, masteryFrac));
        return (int) Math.round(baseTicks * (1.0 - 0.30 * f));
    }

    /** Ore separation drops: x2 (Raphael Wisdom gives x3; the hammer stays one step below a true Ultimate fusion). */
    public static int separateMultiplier(boolean mastered) { return mastered ? 3 : 2; }

    public static int nextMode(int mode, boolean reverse) {
        return reverse ? (mode == 0 ? MODES - 1 : mode - 1) : (mode == MODES - 1 ? 0 : mode + 1);
    }

    /** Max enchant level above vanilla max for Synthesis and Engrave (Degenerate and Godly Craftsman both use 2). */
    public static final int BONUS_LEVELS = 2;
    /** Chance per engraving applied to also get a curse engraving (Godly Craftsman: 3 %). */
    public static final float CURSE_CHANCE = 0.03f;
}
