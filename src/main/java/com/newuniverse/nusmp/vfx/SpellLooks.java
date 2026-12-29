package com.newuniverse.nusmp.vfx;

/**
 * A spell with a drawing of its own says so in the seed of its effect (no new packet): the client draws that spell's art instead of the shared one of its shape.
 * {@code visual.flowingMagic} off = the client ignores the tag and draws the shape as before.
 */
public final class SpellLooks {
    /** Painting Magic. Append only: the client keeps one drawing for each, in this order. */
    public static final int BRUSH = 0, SPRING = 1, CAMO = 2, HEAT_ICE = 3, GIANT_ARM = 4, TEMPESTS = 5, GODS_GAME = 6, VALHALLA = 7, QUINTET = 8,
            GROUNDSWELL = 9, SIRENS = 10, LINDWORM = 11, VOUIVRE = 12, EARTH_GIANT = 13, TWILIGHT = 14, COUNT = 15;
    /** Flies from a to b, lies on the ground, bursts round a point; HIDE: this effect belongs to a drawing that is already there, so nothing of it is shown. */
    public static final int CAST = 0, ZONE = 1, BURST = 2, HIDE = 3;
    /** Added to a part: an effect the old look never had, so with the setting off nothing of it is shown. */
    public static final int EXTRA = 4;
    /** Added to a part: it is turned to where its caster looked ({@link #turn}); on a CAST: it climbs or falls to its end, but what stands in it stays upright. */
    public static final int FRONT = 8;
    /** Not a drawing: the body it follows wears cracks of light for that long ({@code SealCracks}). */
    public static final int MARK_BODY = HIDE | EXTRA | FRONT;
    /** Looks from {@link #COUNT} on are the rows of {@link SpellArts}. Layout: mark 16 bits, look 12, part 4, check 8, random 24. */
    private static final long MARK = 0x5AB1L, CHECK = 0xC7000000L;

    /** Set by the server for the time of one cast, so that the shape the spell sends through its book carries its tag. Server thread only. */
    public static long casting;

    public static long tag(int look, int part, long random) { return MARK << 48 | (long) look << 36 | (long) part << 32 | CHECK | random & 0xFFFFFFL; }

    /** The spell this effect is tagged with, or -1. */
    public static int look(long seed) {
        if (seed >>> 48 != MARK || (seed & 0xFF000000L) != CHECK) return -1;
        int l = (int) (seed >>> 36) & 4095;
        return l < COUNT + SpellArts.ROWS.size() ? l : -1;
    }

    public static int part(long seed) { return (int) (seed >>> 32) & 15; }

    /** A random number that also says where the caster looked, in steps of 1.4 degrees. */
    public static long turned(float yaw, long random) { return random & 0xFFFFL | (long) (Math.round(yaw * 256 / 360) & 255) << 16; }
    /** Radians round the upright axis that turn +x to where the caster looked. */
    public static float turn(long seed) { double yaw = (seed >>> 16 & 255) * Math.PI / 128; return (float) Math.atan2(-Math.cos(yaw), -Math.sin(yaw)); }

    /** For an effect sent as {@link #EXTRA}, whose low bits say nothing else: who cast it. */
    public static long by(int entity, long random) { return random & ~0xFFFFL | entity & 0xFFFF; }
    /** Is it this entity? Only for a seed with {@link #EXTRA}. */
    public static boolean by(long seed, int entity) { return (seed & 0xFFFF) == (entity & 0xFFFF); }

    /** Sent as the colour of a drawing that stands level but shoots where its painter looks: the degrees up + 90, then the blocks it reaches ({@code PaintLegends} reads it). */
    public static int aim(float xRot, double reach) { return Math.round(90 - Math.max(-90, Math.min(90, xRot))) | (int) Math.max(0, Math.min(255, reach)) << 8; }

    private SpellLooks() {}
}
