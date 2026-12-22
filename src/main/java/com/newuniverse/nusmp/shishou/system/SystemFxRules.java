package com.newuniverse.nusmp.shishou.system;

/**
 * Why (owner, lane shinso-ui, item 4): every System cast has its OWN effect, drawn by its own small routine (not a reused effect of the mod; the Time Magic effects are untouched). This is the pure table: which shape each cast
 * draws, its two colours, how long it lives and how big it is, and the hard budget: at most {@link #MAX_LIVE} effects alive on a client, at most {@link #MAX_QUADS} quads each, nothing farther than {@link #RANGE} blocks, a
 * life of at most {@link #MAX_LIFE} ticks, and the server sends at most one small packet per cast (to players within {@link #RANGE} blocks only). The client file draws the shapes; this file has no game classes and a test pins
 * that every cast has a style and no two casts share a shape.
 */
public final class SystemFxRules {
    private SystemFxRules() {}

    public static final int MAX_LIVE = 24, MAX_QUADS = 20, RANGE = 48, MAX_LIFE = 60;

    /** The shapes, one per cast (a test keeps them one-to-one). Append only. */
    public enum Shape { RING_BURST, CONVERGE, SLIT, BLADE, LANCE, SHELL, RIPPLE, FLASH_LINE, SCAN, ORBITS, BLADES_SPIN, GHOSTS, MOTE_SPIRAL, STREAKS, EYE, DOME }

    public record Style(Shape shape, int colourA, int colourB, int life, float size) {}

    private static final Style[] STYLES = new Style[SystemCastRules.Cast.values().length];

    static {
        put(SystemCastRules.Cast.INFERNO_BURST, Shape.RING_BURST, 0xFFC93C, 0xFF6A1F, 26, 7f);
        put(SystemCastRules.Cast.CONVERGENCE, Shape.CONVERGE, 0xFFF4C2, 0xFFD36B, 22, 9f);
        put(SystemCastRules.Cast.DIMENSION_JUMP, Shape.SLIT, 0x9FE8FF, 0x4F7BFF, 18, 2.2f);
        put(SystemCastRules.Cast.DIMENSION_SWORD, Shape.BLADE, 0xFFFFFF, 0x8FD8FF, 44, 16f);
        put(SystemCastRules.Cast.CORE_PIERCE, Shape.LANCE, 0xFFFFFF, 0xFFE9A8, 12, 24f);
        put(SystemCastRules.Cast.GUARDIAN_ARMOUR, Shape.SHELL, 0xFFD700, 0xFFF4C2, 40, 1.6f);
        put(SystemCastRules.Cast.QUICK_ZONE, Shape.RIPPLE, 0x9FB3C8, 0xDDE8F5, 40, 12f);
        put(SystemCastRules.Cast.FINISHING_FLASH, Shape.FLASH_LINE, 0xFFFFFF, 0xFFF4C2, 24, 30f);
        put(SystemCastRules.Cast.SENSORY, Shape.SCAN, 0x7FE9FF, 0xFFFFFF, 30, 3f);
        put(SystemCastRules.Cast.PARALLEL_THOUGHT, Shape.ORBITS, 0x9FD8FF, 0xFFFFFF, 44, 1.8f);
        put(SystemCastRules.Cast.FORM_CHANGE, Shape.BLADES_SPIN, 0xFFE9A8, 0xC9A6FF, 30, 2.4f);
        put(SystemCastRules.Cast.MANA_DOPPELGANGER, Shape.GHOSTS, 0xB6F2FF, 0xFFFFFF, 28, 3f);
        put(SystemCastRules.Cast.SKILL_TAKER, Shape.MOTE_SPIRAL, 0xFFD98A, 0xC9A6FF, 36, 6f);
        put(SystemCastRules.Cast.HIGH_SPEED_THOUGHT, Shape.STREAKS, 0xB6F2FF, 0x7FA8FF, 24, 8f);
        put(SystemCastRules.Cast.HEAVENLY_EYE, Shape.EYE, 0xFFFFFF, 0xC8CED6, 36, 6f);
        put(SystemCastRules.Cast.SLOW_SHIELD, Shape.DOME, 0x9FD8FF, 0xFFFFFF, 50, 6f);
    }

    private static void put(SystemCastRules.Cast c, Shape s, int a, int b, int life, float size) { STYLES[c.ordinal()] = new Style(s, a, b, Math.min(MAX_LIFE, life), size); }

    /** The style of a cast index, or null for an index without one (a cast added later without a style draws nothing). */
    public static Style style(int cast) { return cast >= 0 && cast < STYLES.length ? STYLES[cast] : null; }

    /** The eased progress 0..1 of an effect of {@code life} ticks at {@code age} ticks (clamped). */
    public static float progress(float age, int life) { return life <= 0 ? 1f : Math.max(0f, Math.min(1f, age / life)); }

    /** The fade of an effect: quick in, slow out; 1 in the middle, 0 at both ends. */
    public static float fade(float p) { return Math.max(0f, Math.min(1f, Math.min(p * 6f, (1f - p) * 1.6f))); }
}
