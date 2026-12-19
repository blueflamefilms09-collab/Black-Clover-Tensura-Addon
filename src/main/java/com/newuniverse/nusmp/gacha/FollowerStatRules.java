package com.newuniverse.nusmp.gacha;

import java.util.ArrayList;
import java.util.List;

/**
 * Why (6.49.0, owner playtest: "the Wavecaller Adept and the Void Fletcher are far too weak for their rank, they need Tensura-sized EP and health, resistances and their skills built in"): the stats of
 * a follower by its card, pure and tested. Before, the EP was the card level x 1000 CLAMPED to half the OWNER's EP (a new player's Void Fletcher had a few thousand EP) and the health was a slow logarithm
 * (about 146 for 1.5 million EP). Now (setting {@code followerStatsV2}, default on, off = the old numbers): the EP is the full card level x 1000 (a Void Fletcher has 1.5 million EP, above Shizu and a
 * Demon Lord), the health follows the square root of the EP up to the game's cap of 1024, damage likewise, armour / toughness / knockback resistance rise with the rarity, and every follower holds a
 * rarity set of Tensura's own resistance skills, nullifications and regeneration (held for real, so Tensura's Analyze shows them and its damage rules apply them). Never touches players.
 */
public final class FollowerStatRules {
    private FollowerStatRules() {}

    /** Minecraft's own cap on the max-health attribute. */
    public static final double HP_CAP = 1024.0;

    /** Tier 0..4 of a rarity: SR, SSR, SSSR, UR, SUR (anything higher counts as SUR, lower as SR). */
    public static int tier(GachaRules.Rarity r) {
        return Math.max(0, Math.min(4, r.ordinal() - GachaRules.Rarity.SR.ordinal()));
    }

    /** EP of a card: the full level x 1000 (no clamp to the owner). */
    public static double power(int level) { return Math.max(1, level) * 1000.0; }

    /** 6.77.0 (owner: higher ranks should have far more EP): the multiplier of a tier on the card's EP, SR x1 .. SUR x20. */
    private static final double[] EP_MULT = {1, 2, 4, 8, 20};
    public static double epMult(int tier) { return EP_MULT[clampTier(tier)]; }

    /** Tensura's own split: the maximum EP is the maximum magicule plus the maximum aura, half and half (EnergyHelper.setBaseMaxEP). */
    public static double maxEach(double ep) { return Math.max(1.0, ep) / 2.0; }

    public static double hp(double power, int stars) {
        return Math.min(HP_CAP, 50.0 * Math.sqrt(1.0 + power / 1000.0) * (1.0 + 0.1 * stars));
    }

    public static double damage(double power, int stars) {
        return 4.0 * Math.sqrt(1.0 + power / 1000.0) * (1.0 + 0.1 * stars);
    }

    private static final double[] ARMOR = {12, 16, 20, 25, 30};
    private static final double[] TOUGHNESS = {8, 10, 12, 16, 20};
    private static final double[] KNOCKBACK = {0.5, 0.6, 0.8, 0.9, 1.0};

    public static double armor(int tier) { return ARMOR[clampTier(tier)]; }
    public static double toughness(int tier) { return TOUGHNESS[clampTier(tier)]; }
    public static double knockback(int tier) { return KNOCKBACK[clampTier(tier)]; }

    private static int clampTier(int t) { return Math.max(0, Math.min(4, t)); }

    /** The Tensura skills (ids under {@code tensura:}) a card of this tier holds, cumulative: every higher tier keeps the lower ones. Every id is a real Tensura skill. */
    public static List<String> skills(int tier) {
        List<String> l = new ArrayList<>(List.of("physical_attack_resistance", "magic_resistance", "poison_resistance", "abnormal_condition_resistance", "pain_resistance", "self_regeneration"));
        if (tier >= 1) l.addAll(List.of("flame_attack_resistance", "cold_resistance", "electricity_resistance", "water_attack_resistance", "wind_attack_resistance", "earth_attack_resistance",
                "holy_attack_resistance", "darkness_attack_resistance", "pierce_resistance", "magic_barrier"));
        if (tier >= 2) l.addAll(List.of("physical_attack_nullification", "spiritual_attack_resistance", "gravity_attack_resistance", "spatial_attack_resistance", "paralysis_resistance", "multilayer_barrier",
                "ultraspeed_regeneration"));
        if (tier >= 3) l.addAll(List.of("magic_nullification", "flame_attack_nullification", "cold_nullification", "electricity_nullification", "poison_nullification", "pain_nullification",
                "abnormal_condition_nullification"));
        if (tier >= 4) l.addAll(List.of("infinite_regeneration", "holy_attack_nullification", "darkness_attack_nullification", "spiritual_attack_nullification", "gravity_attack_nullification",
                "spatial_attack_nullification", "pierce_nullification", "corrosion_nullification"));
        return List.copyOf(l);
    }

    /** The follower's own mod skills that are not in a kit (the Wavecaller Adept keeps a hand-written set), under {@code anime_multiverse:}. */
    public static List<String> ownSkills(String cardId) {
        return "tidecaller".equals(cardId) ? List.of("wave_lash", "pearl_ward", "tidecallers_dominion") : List.of();
    }
}
