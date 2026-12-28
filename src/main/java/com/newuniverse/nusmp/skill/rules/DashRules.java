package com.newuniverse.nusmp.skill.rules;

/** Where the feet land after a dash to the point looked at. Pure, tested by DashRulesTest. */
public final class DashRules {
    private DashRules() {}

    /** The look ray starts at the eyes: feet go that much lower than the hit, but looking down at the ground never goes under it. */
    public static double footY(double hitY, double eyeHeight, double feetY) { return Math.max(hitY - eyeHeight, Math.min(hitY, feetY)); }
}
