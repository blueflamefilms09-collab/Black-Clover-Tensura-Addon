package com.newuniverse.nusmp.thread;

import java.util.Set;
import java.util.UUID;

/** Why: the numbers of Rouge's unlock (the Witch Queen's favour), pure so the owner's 15% and 30% and the cap on fighters are tests. */
public final class RougeRules {
    private RougeRules() {}

    public static final double CHANCE = 0.15, CHANCE_VANESSA = 0.30;

    public static double chance(boolean vanessa, double normal, double forVanessa) { return Math.max(0.0, Math.min(1.0, vanessa ? forVanessa : normal)); }

    /** {@code roll} is in [0, 1): a chance of 0 never wins, a chance of 1 always does. */
    public static boolean wins(double roll, double chance) { return roll < chance; }

    /** Notes a fighter of this fight; at most {@code cap} different ones. */
    public static void join(Set<UUID> fighters, UUID who, int cap) {
        if (who != null && fighters.size() < cap) fighters.add(who);
    }
}
