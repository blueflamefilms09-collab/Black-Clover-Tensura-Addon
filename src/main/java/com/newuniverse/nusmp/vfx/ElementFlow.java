package com.newuniverse.nusmp.vfx;

import java.util.EnumSet;
import java.util.Set;

import static com.newuniverse.nusmp.vfx.VfxShape.*;

/**
 * Sand, Mist, Magma, Explosion, Storm, Steel and Sword Magic: their books borrowed the general fire, wind, thread and glow shapes. Now each has an attack, an area and an impact of its own, picked by how the spell is sent, so no page
 * had to change. The shape a page asked for travels in the seed: {@code visual.flowingMagic} off plays exactly that one. Pure: no Minecraft class.
 */
public final class ElementFlow {
    private ElementFlow() {}

    public static final int ATTACK = 0, AREA = 1, IMPACT = 2;
    private static final String[] MAGICS = {"SAND", "MIST", "MAGMA", "EXPLOSION", "STORM", "STEEL", "SWORD"};
    private static final VfxShape[] OWN = {SAND_FX1, SAND_FX2, SAND_FX3, MIST_FX1, MIST_FX2, MIST_FX3, MAGMA_FX1, MAGMA_FX2, MAGMA_FX3, EXPLOSION_FX1, EXPLOSION_FX2, EXPLOSION_FX3, STORM_FX1, STORM_FX2, STORM_FX3, STEEL_FX1, STEEL_FX2, STEEL_FX3, SWORD_FX1, SWORD_FX2, SWORD_FX3};
    /** Played with the setting off when nothing else was asked for (a command, a page that names the new shape). */
    private static final VfxShape[] BEFORE = {SAND_MAGIC, SAND_MAGIC, SAND_MAGIC, MIST_MAGIC, MIST_MAGIC, MIST_MAGIC, FLAME_TRAIL, FLAME_EXPLOSION, FIRE_WILD, FLAME_TRAIL, FLAME_EXPLOSION, MAGIC_CIRCLE_EXPLOSION, STORM_FRONT, STORM_CLOUD, STORM_FALL, THREAD_LINE, EARTHFAM_ZONE, EARTHFAM_BURST, WIND_SLASH, WEAPON_CONSTRUCTS, WIND_RING};
    /** What the first five books borrowed. Anything else they send (a magic circle, a bolt from the sky, a healing ring) stays what it is. */
    private static final Set<VfxShape> BORROWED = EnumSet.of(SAND_MAGIC, MIST_MAGIC, FLAME_TRAIL, FLAME_EXPLOSION, MAGIC_CIRCLE_EXPLOSION, FIRE_PILLAR, FIRE_WILD, FIRE_BURST, EARTH_SPIKES, WIND_RING, WIND_SLASH, FX_WIND_GUST,
            LIGHTNING_SPEAR, STORM_FRONT, STORM_CLOUD, STORM_FALL, WATER_RING, WATER_SPLASH, MIRROR_PANE);
    private static final Set<VfxShape> STEEL = EnumSet.of(THREAD_LINE, WEAPON_CONSTRUCTS, EARTHFAM_CAST, EARTHFAM_ZONE, EARTHFAM_BURST, EARTH_SPIKES);
    private static final Set<VfxShape> SWORD = EnumSet.of(WIND_SLASH, WIND_RING, WEAPON_CONSTRUCTS, KOTO_SWORDS);
    private static final long MARK = 1L << 40;

    private static int index(String magic) { for (int i = 0; i < MAGICS.length; i++) if (MAGICS[i].equals(magic)) return i; return -1; }
    private static int index(VfxShape s) { for (int i = 0; i < OWN.length; i++) if (OWN[i] == s) return i; return -1; }

    /** One of the shapes that play an older one with the setting off ({@link #before}). */
    public static boolean owns(VfxShape s) { return index(s) >= 0; }

    /** The attack, area or impact of a magic; null for every magic but the seven. */
    public static VfxShape of(String magic, int part) { int i = index(magic); return i < 0 ? null : OWN[i * 3 + part]; }

    /** Which of the three a borrowed shape becomes. {@code still}: it stands where it is sent instead of going somewhere; {@code self}: on its caster. -1 = the shape stays as it is. */
    public static int part(String magic, VfxShape s, boolean still, boolean self) {
        if (index(magic) < 0) return -1;
        if (index(s) >= 0) return index(s) % 3;
        if (magic.equals("STEEL")) return !STEEL.contains(s) ? -1 : !still ? ATTACK : self || s == EARTHFAM_ZONE ? AREA : IMPACT;                 // round yourself: the castle wall; the coffin shuts on others
        if (magic.equals("SWORD")) return !SWORD.contains(s) ? -1 : !still ? ATTACK : s == WEAPON_CONSTRUCTS ? AREA : IMPACT;
        if (!BORROWED.contains(s)) return -1;
        if (s == MIRROR_PANE) return AREA;                                                                                                    // a decoy
        if (!still) return s != EARTH_SPIKES ? ATTACK : magic.equals("MAGMA") ? IMPACT : AREA;                                                // Eruption: a volcano on the line; a raised wall: an area
        return magic.equals("MIST") || magic.equals("SAND") && self ? AREA : IMPACT;                                                          // a veil round its caster is no hand that grabs
    }

    /** What the client has to know to play the older look: the shape, and for a field every how many ticks it was sent again (0 = once). */
    public static long seed(VfxShape before, int every) { return MARK | (long) Math.min(255, every) << 16 | before.ordinal(); }
    public static VfxShape before(VfxShape own, long seed) { return seed >> 40 == 1 ? byId((int) (seed & 0xFFFF)) : BEFORE[index(own)]; }
    public static int every(long seed) { return seed >> 40 == 1 ? (int) (seed >> 16 & 255) : 0; }
}
