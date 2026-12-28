package com.newuniverse.nusmp.saiyan;

import java.util.Set;

/** Why: the numbers of the race skills as plain arithmetic (no Minecraft type). {@code has} = the trait skill ids the Saiyan owns; bonuses add up. */
public final class SaiyanTraits {
    private SaiyanTraits() {}

    /** A fight ends after this long without a blow. */
    public static final long FIGHT_GAP = 200;

    /** The damage factor of a Saiyan's hit. Shares are health / max health; {@code fought} = ticks the fight has lasted. */
    public static double dealt(Set<String> has, double share, boolean tougher, boolean melee, long fought) {
        double m = 1.0;
        if (has.contains("fighting_spirit")) m += 0.05;
        if (has.contains("battle_hunger") && tougher) m += 0.15;
        if (has.contains("rising_rage") && share < 0.5) m += 0.20;
        if (has.contains("kings_blow") && melee) m += 0.25;
        if (has.contains("endless_power") || has.contains("no_limit")) m += Math.min(has.contains("no_limit") ? 0.60 : 0.30, 0.05 * (fought / 200));
        if (has.contains("god_ki")) m += 0.10;
        if (has.contains("pride_of_destruction")) m += 0.60 * Math.max(0.0, Math.min(1.0, 1.0 - share));
        if (has.contains("beast_awakening") && share < 0.3) m += 0.50;
        return m;
    }

    /** The damage factor of a hit taken. */
    public static double taken(Set<String> has, double share) {
        double m = 1.0;
        if (has.contains("ape_hide")) m *= 0.85;
        if (has.contains("god_ki")) m *= 0.90;
        if (has.contains("guarded_heart")) m *= 0.90;
        if (has.contains("untapped_reserve") && share < 0.5) m *= 0.75;
        return m;
    }
}
