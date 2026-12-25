package com.newuniverse.nusmp.skill.hchh;

/** Body heat of Half-Cold Half-Hot (docs/owner/mha/half_cold_half_hot, BALANCE.md), pure numbers: -100 cold, 0 even, +100 hot. */
public final class HeatRules {
    private HeatRules() {}

    public static final int EVEN = 0, COOL = 1, COLD = 2, LIMIT = 3;
    public static final int ICE = -1, FIRE = 1;
    public static final int FX_FLAME = 0, FX_JET = 1, FX_GRIP = 2, FX_FROST = 3, FX_WARM = 4, FX_STEAM = 5;

    public static float clamp(float h) { return Math.max(-100f, Math.min(100f, h)); }

    public static int zone(float h) {
        float a = Math.abs(h);
        return a <= 25 ? EVEN : a <= 60 ? COOL : a <= 85 ? COLD : LIMIT;
    }

    /** True when a move of this side is used against the other side's overuse: +25% and the bar goes back twice as far. */
    public static boolean rebound(float h, int side) { return zone(h) >= COLD && Math.signum(h) != side; }

    /** How strong a move of this side is at this heat. */
    public static float power(float h, int side) {
        if (rebound(h, side)) return 1.25f;
        int z = zone(h);
        if (z == EVEN) return 1.1f;
        if (z >= COLD) return z == COLD ? 0.85f : 0.6f;          // the overused side
        return 1f;
    }

    public static float cost(float h, int side) { return zone(h) >= COLD && Math.signum(h) == side ? 1.2f : 1f; }

    /** Rests are 15% shorter while even. */
    public static int rest(float h, int ticks) { return zone(h) == EVEN ? Math.round(ticks * 0.85f) : ticks; }

    /** The bar after a move that pushes it {@code amount} (a positive size) toward its side. */
    public static float push(float h, int side, float amount) { return clamp(h + side * amount * (rebound(h, side) ? 2 : 1)); }

    public static float drift(float h, float target, float step) { return h > target ? Math.max(target, h - step) : Math.min(target, h + step); }
}
