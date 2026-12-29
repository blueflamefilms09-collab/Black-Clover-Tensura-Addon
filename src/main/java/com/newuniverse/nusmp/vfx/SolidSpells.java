package com.newuniverse.nusmp.vfx;

import java.util.List;

import static com.newuniverse.nusmp.vfx.VfxShape.*;

/**
 * The spells drawn as real 3D models ({@code visual.solidSpells}, a CLIENT setting, default on). The server sends one shape per spell either way; with the setting off the client plays the flat pieces that spell
 * was made of before, from the table here. Pure: no Minecraft class; only the client reads the switch.
 */
public final class SolidSpells {
    private SolidSpells() {}

    private static volatile boolean on = true;

    public static boolean on() { return on; }

    /** Written by the client config only. */
    public static void set(boolean value) { on = value; }

    private static volatile boolean mixes = true;

    /** {@code visual.solidMixes}: a wizard's own spells and mixed magics as 3D bodies (MIX_BEAM .. MIX_RAIN). */
    public static boolean mixes() { return mixes; }

    /** Written by the client config only. */
    public static void setMixes(boolean value) { mixes = value; }

    private static volatile boolean flowing = true;

    /** {@code visual.flowingMagic}: Time, Sealing, Chain, Dark, Lightning, Mercury, Crystal, Memory, Soul, Soul Corpse, Song, Sound, Transmutation, Modification, Mud, Nail, Shakudo, Scale, Spike, Gravity, Slash, Spatial, Blood, Air, Black Oil, Briar, Bubble, Copper, Painting, Sand, Mist, Magma, Explosion, Storm, Ice, Plant, Steel, Smoke, Snow, Glass, Fungus, Key, Gel, Iron, Sword, Mirror, Earth, Poison and Shadow Magic and three named mixed spells as flowing magic (client.flow). */
    public static boolean flowing() { return flowing; }

    /** Written by the client config only. */
    public static void setFlowing(boolean value) { flowing = value; }

    /** What hangs at the end of a chain: sent as the seed of CHAIN_FX1 (a random seed is never this small). */
    public static final int CHAIN_VIPER = 1, CHAIN_BALL = 2, CHAIN_DART = 3;
    /** Seed of MERCURY_FX1: the body that flies is a Silver Blade of its own, only its liquid tail is drawn. */
    public static final int MERCURY_BLADE = 1;

    /** An area that is built up once and stands: a field sends it once for its whole time, not again at every pulse. */
    public static boolean stands(VfxShape s) { return s == CHAIN_FX2 || s == DARKFX_ZONE || s == LIGHTNINGFX_ZONE || s == MERCURY_FX2 || s == CRYSTAL_FX2
            || s == MEMORY_FX2 || s == SOUL_FX2 || s == SOUL_CORPSE_FX2 || s == SONG_FX2 || s == SOUND_FX2 || s == TRANSMUTATION_FX2 || s == MODIFICATION_FX2 || s == MUD_FX2 || s == NAIL_FX2 || s == SHAKUDO_FX2
            || s == SCALE_FX2 || s == SPIKE_FX2 || s == GRAVITY_FX2 || s == SLASH_FX2 || s == SPATIAL_FX2
            || s == BLOOD_FX2 || s == AIR_FX2 || s == BLACK_OIL_FX2 || s == BRIAR_FX2 || s == BUBBLE_FX2 || s == COPPER_FX2 || s == PAINTING_FX2
            || s == SAND_FX2 || s == MIST_FX2 || s == MAGMA_FX2 || s == EXPLOSION_FX2 || s == STORM_FX2
            || s == STEEL_FX2 || s == ICE_FX2 || s == PLANT_FX2 || s == SMOKE_FX2 || s == SNOW_FX2
            || s == GLASS_FX2 || s == FUNGUS_FX2 || s == KEY_FX2 || s == GEL_FX2 || s == IRON_FX2 || s == SWORD_FX2 || s == MIRROR_FX2 || s == POISON_CURTAIN || s == SHADOW_POOL; }

    /** The power that shows an area of radius r: these read two thirds of it. */
    public static float wide(VfxShape s, double r) { return (float) (s == MERCURY_FX2 || s == TRANSMUTATION_FX2 || s == MODIFICATION_FX2 || s == AIR_FX2 || s == SMOKE_FX2 || s == SNOW_FX2 ? r / 1.5 : r); }

    /** One flat piece of before. at: 0 = a line from -> to, 1 = standing at from, 2 = standing at to. ticks 0 = as long as the new shape. power below 0 = that many times the new shape's. color 0 = the new shape's. */
    public record Old(VfxShape shape, int at, int ticks, float power, int color) {}

    private static final int GREEN = 0xFF8AFF4A;

    private static Old line(int ticks, float power) { return new Old(BRIAR_FX1, 0, ticks, power, GREEN); }
    private static Old field(int at, int ticks, float power) { return new Old(BRIAR_FX2, at, ticks, power, GREEN); }
    private static Old burst(int at, int ticks, float power) { return new Old(BRIAR_FX3, at, ticks, power, GREEN); }

    /** Is this one of the solid shapes? */
    public static boolean has(VfxShape s) { return s.ordinal() >= BLUE_ROSE_PARADISE.ordinal() && s.ordinal() <= BLOOM_LAND.ordinal(); }

    /** What a spell looked like before; empty for the shapes no spell has used yet. */
    public static List<Old> old(VfxShape s) {
        return switch (s) {
            case BLOOM_STRIKE -> List.of(line(14, .9f));
            case BLOOM_LASH -> List.of(line(10, 1), burst(2, 18, .7f));
            case BLOOM_SPIKES -> List.of(line(18, 1.2f));
            case BLOOM_JAVELIN -> List.of(line(24, .9f), burst(2, 20, .6f));
            case BLOOM_VINES -> List.of(line(12, .9f), field(2, 0, 3.2f), burst(2, 18, .8f));
            case BLOOM_CAGE -> List.of(field(1, 0, 1));
            case BLOOM_WALL -> List.of(field(1, 0, 3.5f), burst(1, 24, 1));
            case BLOOM_COAT -> List.of(burst(1, 40, 1), field(1, 0, 1.6f));
            case BLOOM_LEAP -> List.of(line(12, 1), burst(1, 20, .8f));
            case BLOOM_LAND -> List.of(burst(1, 22, 1), field(1, 30, 3));
            case BLOOM_GARDEN -> List.of(field(1, 0, -1), burst(1, 28, 1));
            case BLOOM_THICKET -> List.of(field(1, 0, -1 / 3f));
            case BLOOM_SCENT -> List.of(field(1, 60, -1), burst(1, 24, 1));
            case BLOOM_WHIRL -> List.of(burst(1, 24, -1 / 3f));
            case BLOOM_HEAL -> List.of(burst(1, 30, -1 / 3f));
            case BLOOM_SPEAR -> List.of(line(18, 1.3f), new Old(THREAD_LINE, 0, 16, 1, 0), new Old(BRIAR_FX3, 2, 22, 1.1f, 0));
            case BLOOM_TREE -> List.of(field(1, 60, 1.8f), burst(1, 34, 1.3f));
            case BLOOM_ROSES -> List.of(field(1, 0, -1), burst(1, 36, 1.4f));
            case BLOOM_QUEEN -> List.of(burst(1, 40, 1.5f), field(1, 0, 2));
            case BLUE_ROSE_PARADISE -> List.of(new Old(ELF_CIRCLE, 1, 0, -1 / 1.5f, 0), new Old(ELF_CIRCLE, 1, 0, -.55f / 1.5f, 0xFF1E3A9A), new Old(BRIAR_FX2, 1, 0, -1 / 1.5f, 0), new Old(BRIAR_FX3, 1, 24, 1.2f, 0));
            default -> List.of();
        };
    }

    /** These two play faster or slower, so the picture hits when the damage does: their own length in ticks. 0 = the length sent is only how long the spell stays. */
    public static float natural(VfxShape s) { return s == BLOOM_STRIKE ? 26 : s == BLOOM_SPEAR ? 30 : 0; }

    /** How long a strike lives that has to be at its target after {@code flight} ticks (it lands at tick 11 of 26). */
    public static int strikeTicks(double flight) { return (int) Math.max(12, Math.min(34, Math.round(flight * 26 / 11))); }
}
