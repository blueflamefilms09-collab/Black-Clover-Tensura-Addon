package com.newuniverse.nusmp.realm.fight;

/** Why (5.44.0): the numbers of the Witch Queen's fight (docs/design/witches_forest), pure so a test pins them. */
public final class WitchFightRules {
    private WitchFightRules() {}

    public static final int MOVE_GAP_TICKS = 160, WARN_TICKS = 40, SHIELD_GAP_TICKS = 120, MAX_TARGETS = 8;
    public static final double RANGE = 40.0, SCYTHE_REACH = 5.0, SCAFFOLD_RADIUS = 12.0, RELEASE_RADIUS = 8.0;
    public static final float SCYTHE = 18f, SCAFFOLD = 6f, PUPPET_LASH = 8f, RELEASE = 12f;

    /** A hit never takes more than 60% of the victim's maximum health. */
    public static float damage(float base, float victimMax) { return Math.max(1f, Math.min(base, victimMax * 0.6f)); }

    /** Water weakens blood: a wet victim takes half. */
    public static float wet(float amount, boolean wet) { return wet ? amount * 0.5f : amount; }

    /** 5.49.0: the Queen concedes when her health falls below this part, and stops fighting (her health is held at 5% and her AI is off); the players' last blow kills her, so her drops and quest credit still apply. */
    public static final double YIELD_BELOW = 0.12;

    public static boolean releaseDue(double ratio, boolean used) { return !used && ratio < 0.5; }

    public static boolean cocoonDue(double ratio, boolean used) { return !used && ratio < 0.3; }

    /** The cocoon heals a quarter; only 8% when somebody fighting her is wet (water magic). */
    public static float cocoonHeal(float max, boolean anyWet) { return max * (anyWet ? 0.08f : 0.25f); }
}
