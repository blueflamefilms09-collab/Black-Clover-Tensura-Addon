package com.newuniverse.nusmp.vfx.client.flow;

/**
 * A drawing asks for the screen in two colours ({@link MagicArt#colours}, played by {@link ColourSwitch}): from tick {@code at} of the drawing, for {@code ticks} (at most {@link #MOST}), everything dark in
 * {@code dark} and everything light in {@code light} (0xRRGGBB). One soft wave: in within two ticks, out over the second half. No Minecraft here: tested without the game.
 */
record ScreenColours(float at, int ticks, int dark, int light) {
    static final int MOST = 22, IN = 2, PAUSE = 60;
    static final double REACH = 24;

    ScreenColours { ticks = Math.max(8, Math.min(MOST, ticks)); }

    /** How much of the screen has turned, 0 to 1, {@code t} ticks after the start: up once, down once. */
    float strength(float t) {
        if (t <= 0 || t >= ticks) return 0;
        float hold = Math.max(IN, ticks * 0.45f), k = t < IN ? t / IN : t <= hold ? 1 : (ticks - t) / (ticks - hold);
        return k * k * (3 - 2 * k);
    }

    /** Whether it may start: the caster or the foe within {@link #REACH} blocks, and three seconds since the last one began (so two never meet). */
    static boolean may(double toCaster, double toFoe, long sinceLast) { return Math.min(toCaster, toFoe) <= REACH && sinceLast >= PAUSE; }
}
