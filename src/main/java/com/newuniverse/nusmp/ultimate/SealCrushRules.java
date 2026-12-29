package com.newuniverse.nusmp.ultimate;

/**
 * Why: the numbers of the crushing Grand Seal of Ages (owner, 2026-12-29: a cube closes round the target the caster faces and crushes it three times), without Minecraft types so they are unit tested.
 * The table was approved by the owner: 14 blocks reach, 4 blocks round the target, 8 + 14 + 32 raw, one second apart, under 20 percent health it kills (never a boss or a player).
 */
public final class SealCrushRules {
    private SealCrushRules() {}

    public static final String PAGE = "ultimate_sealing";
    public static final double RANGE = 14.0, RADIUS = 4.0, FINISH_BELOW = 0.20, SPOT_AHEAD = 8.0;
    public static final int GAP_TICKS = 20, END_TICK = 55;
    private static final float[] RAW = {8f, 14f, 32f};
    private static final double[] SIZE = {0.8, 0.6, 0.4};

    public static double radius(double scale) { return UltimateRules.clampDouble(RADIUS * scale, 2.0, 8.0); }

    public static int tick(int crush) { return UltimateRules.clampInt(crush, 0, RAW.length - 1) * GAP_TICKS; }

    /** The raw damage of one crush, the same everywhere in the cube; the grimoire's balance law still scales and caps it. */
    public static float raw(int crush, double damageScale) {
        if (crush < 0 || crush >= RAW.length) return 0f;
        return (float) UltimateRules.clampDouble(RAW[crush] * UltimateRules.clampDouble(damageScale, 0.0, UltimateRules.MAX_SCALE), 0.0, UltimateRules.MAX_RAW);
    }

    /** What the crush adds to the body scale of a caught foe (a multiplier part: -0.2 = 80 percent of its size). A boss shrinks half as much. */
    public static double shrink(int crush, boolean boss) {
        double less = 1.0 - SIZE[UltimateRules.clampInt(crush, 0, SIZE.length - 1)];
        return -(boss ? less / 2 : less);
    }

    public static boolean finishes(int crush, double health, double maxHealth, boolean boss, boolean player) {
        return crush == RAW.length - 1 && !boss && !player && health > 0 && maxHealth > 0 && health < maxHealth * FINISH_BELOW;
    }
}
