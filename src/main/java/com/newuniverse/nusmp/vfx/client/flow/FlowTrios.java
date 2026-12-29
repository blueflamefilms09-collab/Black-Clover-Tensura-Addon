package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.SpellLooks;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

/**
 * Which shapes a {@link FlowTrio} draws, how large, and what is done with the ones that last: a chain that holds somebody for eight seconds flies as fast as any other and then stays. Approved by the owner as films first.
 * No Minecraft class is named: the tests run it. Render thread only.
 */
public final class FlowTrios {
    private FlowTrios() {}

    static final int CAST = 0, ZONE = 1, BURST = 2;
    private static final int CHAIN = 0, DARK = 1, LIGHTNING = 2, MERCURY = 3, CRYSTAL = 4, MEMORY = 5, SOUL = 6, SOUL_CORPSE = 7, SONG = 8, SOUND = 9, TRANSMUTATION = 10, MODIFICATION = 11, MUD = 12, NAIL = 13, SHAKUDO = 14,
            SCALE = 15, SPIKE = 16, GRAVITY = 17, SLASH = 18, SPATIAL = 19,
            BLOOD = 20, AIR = 21, BLACK_OIL = 22, BRIAR = 23, BUBBLE = 24, COPPER = 25, PAINTING = 26;
    /** Sand, Mist, Magma, Explosion, Storm, Steel: shapes nobody else sends, so any colour is theirs. */
    static final int ELEMENTS = 27, MAGMA = 29, STEEL = 32;
    private static final int ICE = 33, PLANT = 34, SMOKE = 35, SNOW = 36;
    static final int GLASS = 37, FUNGUS = 38, KEY = 39, GEL = 40, IRON = 41, SWORD = 42, MIRROR = 43, EARTH = 44, POISON = 45, SHADOW = 46;
    /** The thirteen drawn again from the anime (owner 2026-12-28). */
    private static final int LIGHT = 47, BARRIER = 53, BONE = 52, DICE = 48, ASH = 54;
    private static final FlowTrio[] ALL = {new ChainFlow(), new DarkFlow(), new LightningFlow(), new MercuryFlow(), new CrystalFlow(),
            new MemoryFlow(), new SoulFlow(), new SoulCorpseFlow(), new SongFlow(), new SoundFlow(), new TransmutationFlow(TransmutationFlow.METAL), new ModificationFlow(), new MudFlow(), new NailFlow(), new ShakudoFlow(),
            new ScaleFlow(), new SpikeFlow(), new GravityFlow(), new SlashFlow(), new SpatialFlow(),
            new BloodFlow(), new AirFlow(), new BlackOilFlow(), new BriarFlow(), new BubbleFlow(), new CopperFlow(), new PaintingFlow(),
            new SandFlow(), new MistFlow(), new MagmaFlow(), new ExplosionFlow(), new StormFlow(),
            new SteelFlow(), new IceFlow(), new PlantFlow(), new SmokeFlow(), new SnowFlow(),
            new GlassFlow(), new FungusFlow(), new KeyFlow(), new GelFlow(), new IronFlow(), new SwordFlow(), new MirrorFlow(), new EarthFlow(), new PoisonFlow(), new ShadowFlow(),
            new LightFlow(), new DiceFlow(), new CompassFlow(), new CherryFlow(), new WorldTreeFlow(), new BoneFlow(), new BarrierFlow(), new AshFlow(), new BeastFlow(), new BronzeFlow(), new ButohFlow(), new BodyFlow(), new ImitationFlow()};
    private static final FlowTrio FLOWERS = new TransmutationFlow(TransmutationFlow.FLOWERS), SAND = new TransmutationFlow(TransmutationFlow.SAND);
    /** From here on (Memory ...) a worn impact is drawn at the size of a body. */
    static final int LATER = MEMORY * 3;
    static final int COUNT = ALL.length * 3;
    /** Drawings of single spells, one for each of {@link SpellLooks} in its order; their ids follow the whole magics'. */
    private static final PaintSpells[] ART = {new PaintSpells(SpellLooks.BRUSH), new PaintSpells(SpellLooks.SPRING), new PaintSpells(SpellLooks.CAMO), new PaintSpells(SpellLooks.HEAT_ICE),
            new PaintSpells(SpellLooks.GIANT_ARM), new PaintSpells(SpellLooks.TEMPESTS), new PaintSpells(SpellLooks.GODS_GAME), new PaintSpells(SpellLooks.VALHALLA), new PaintSpells(SpellLooks.QUINTET),
            new PaintSpells(SpellLooks.GROUNDSWELL), new PaintSpells(SpellLooks.SIRENS), new PaintSpells(SpellLooks.LINDWORM), new PaintSpells(SpellLooks.VOUIVRE), new PaintSpells(SpellLooks.EARTH_GIANT), new PaintSpells(SpellLooks.TWILIGHT)};
    static final int SPELLS = ALL.length;

    private static final int ROSE = 0xFF9AD0, DUNE = 0xE0C080;                                // Transmutation's Flowering and Quagmire
    /** The grimoire's colour and those of the bosses with the same magic. Gold chains, pink chains and white bolts of other skills keep their look. */
    private static final int[][] COLORS = {{0xC0C8E0, 0x6E7A8C, 0xD4DCE8}, {0x5B3A8A}, {0xFFE14A}, {0xC8E8FF, 0xC9D1DB}, {0xA0E0FF, 0xA48CE8, 0xE6F4FF},
            {0xBCA8FF}, {0x72D9CC}, {0x6C7899, 0x9AA8E8, 0x6A7298}, {0xFFB4E8}, {0x70C8F0}, {0x7AF0D8, ROSE, DUNE}, {0xFF9B58}, {0x8A593D}, {0xC7B9A6}, {0x6E4946, 0xE6B450},
            {0x63BDB5}, {0x9BA8B9}, {0x7A3CC8, 0xB45AFF}, {0x48FF7A}, {0xB088FF},
            {0xB01020, 0xE0182C}, {0x9FE8FF, 0xB8F2FF}, {0x40E0A0, 0xFF2D9A}, {0x8AFF4A, 0xF0E9A8}, {0xA0D8FF}, {0xFF9A4A}, {0x3A7BFF},
            {}, {}, {}, {}, {}, {}, {0x9FE6FF, 0x7FD0FF}, {0x6CFF7A, 0xF2A0C8, 0xA8E070, 0xF8E080}, {0x82788F, 0x9A90B2}, {0xE7F7FF, 0xBFE6FF},      // Ice: also Heath Grice; Plant: also Mimosa's pages
            {0xE0FFFF}, {0xC0A04A}, {0xFFD04A}, {0x7AFFD8}, {0xB0B8C8}, {}, {0xDDEEFF, 0xB89CFF, 0xC8B0FF}, {0xB08850}, {0x8BD13C}, {0x3A3A55},      // Mirror: also the Real Double
            {0xFFF2A8}, {}, {}, {}, {}, {0xE8E0C8}, {0x6AD0FF}, {}, {}, {}, {}, {}, {}};

    /** Magic * 3 + part, or -1. */
    static int of(VfxShape s) {
        return switch (s) {
            case CHAIN_FX1 -> 0; case CHAIN_FX2 -> 1; case CHAIN_FX3 -> 2;
            case DARKFX_CAST -> 3; case DARKFX_ZONE -> 4; case DARKFX_BURST -> 5;
            case LIGHTNINGFX_CAST -> 6; case LIGHTNINGFX_ZONE -> 7; case LIGHTNINGFX_BURST -> 8;
            case MERCURY_FX1 -> 9; case MERCURY_FX2 -> 10; case MERCURY_FX3 -> 11;
            case CRYSTAL_FX1 -> 12; case CRYSTAL_FX2 -> 13; case CRYSTAL_FX3 -> 14;
            case MEMORY_FX1 -> 15; case MEMORY_FX2 -> 16; case MEMORY_FX3 -> 17;
            case SOUL_FX1 -> 18; case SOUL_FX2 -> 19; case SOUL_FX3 -> 20;
            case SOUL_CORPSE_FX1 -> 21; case SOUL_CORPSE_FX2 -> 22; case SOUL_CORPSE_FX3 -> 23;
            case SONG_FX1 -> 24; case SONG_FX2 -> 25; case SONG_FX3 -> 26;
            case SOUND_FX1 -> 27; case SOUND_FX2 -> 28; case SOUND_FX3 -> 29;
            case TRANSMUTATION_FX1 -> 30; case TRANSMUTATION_FX2 -> 31; case TRANSMUTATION_FX3 -> 32;
            case MODIFICATION_FX1 -> 33; case MODIFICATION_FX2 -> 34; case MODIFICATION_FX3 -> 35;
            case MUD_FX1 -> 36; case MUD_FX2 -> 37; case MUD_FX3 -> 38;
            case NAIL_FX1 -> 39; case NAIL_FX2 -> 40; case NAIL_FX3 -> 41;
            case SHAKUDO_FX1 -> 42; case SHAKUDO_FX2 -> 43; case SHAKUDO_FX3 -> 44;
            case SCALE_FX1 -> 45; case SCALE_FX2 -> 46; case SCALE_FX3 -> 47;
            case SPIKE_FX1 -> 48; case SPIKE_FX2 -> 49; case SPIKE_FX3 -> 50;
            case GRAVITY_FX1 -> 51; case GRAVITY_FX2 -> 52; case GRAVITY_FX3 -> 53;
            case SLASH_FX1 -> 54; case SLASH_FX2 -> 55; case SLASH_FX3 -> 56;
            case SPATIAL_FX1 -> 57; case SPATIAL_FX2 -> 58; case SPATIAL_FX3 -> 59;
            case BLOOD_FX1 -> 60; case BLOOD_FX2 -> 61; case BLOOD_FX3 -> 62;
            case AIR_FX1 -> 63; case AIR_FX2 -> 64; case AIR_FX3 -> 65;
            case BLACK_OIL_FX1 -> 66; case BLACK_OIL_FX2 -> 67; case BLACK_OIL_FX3 -> 68;
            case BRIAR_FX1 -> 69; case BRIAR_FX2 -> 70; case BRIAR_FX3 -> 71;
            case BUBBLE_FX1 -> 72; case BUBBLE_FX2 -> 73; case BUBBLE_FX3 -> 74;
            case COPPER_FX1 -> 75; case COPPER_FX2 -> 76; case COPPER_FX3 -> 77;
            case PAINTING_FX1 -> 78; case PAINTING_FX2 -> 79; case PAINTING_FX3 -> 80;
            case STEEL_FX1 -> 96; case STEEL_FX2 -> 97; case STEEL_FX3 -> 98;
            case ICE_FX1 -> 99; case ICE_FX2 -> 100; case ICE_FX3 -> 101;
            case PLANT_FX1 -> 102; case PLANT_FX2 -> 103; case PLANT_FX3 -> 104;
            case SMOKE_FX1 -> 105; case SMOKE_FX2 -> 106; case SMOKE_FX3 -> 107;
            case SNOW_FX1 -> 108; case SNOW_FX2 -> 109; case SNOW_FX3 -> 110;
            case GLASS_FX1 -> 111; case GLASS_FX2 -> 112; case GLASS_FX3 -> 113;
            case FUNGUS_FX1 -> 114; case FUNGUS_FX2 -> 115; case FUNGUS_FX3 -> 116;
            case KEY_FX1 -> 117; case KEY_FX2 -> 118; case KEY_FX3 -> 119;
            case GEL_FX1 -> 120; case GEL_FX2 -> 121; case GEL_FX3 -> 122;
            case IRON_FX1 -> 123; case IRON_FX2 -> 124; case IRON_FX3 -> 125;
            case SWORD_FX1 -> 126; case SWORD_FX2 -> 127; case SWORD_FX3 -> 128;
            case MIRROR_FX1, MIRROR_RAY -> 129; case MIRROR_FX2, MIRROR_ARRAY -> 130; case MIRROR_FX3, MIRROR_SHATTER -> 131;
            case EARTHFAM_CAST, EARTH_CLAWS -> 132; case EARTHFAM_ZONE, EARTHFAM_BURST, STONE_SPIKES, EARTH_FISSURE -> 133; case EARTH_RAMPAGE -> 134;
            case POISON_BREATH -> 135; case POISON_CURTAIN -> 136; case SHADOW_POOL -> 139;
            case LIGHT_FX1, LIGHT_BLADE -> 141; case LIGHT_FX2 -> 142; case LIGHT_FX3, LIGHT_FLARE -> 143;
            case DICE_FX1, DICE_D6 -> 144; case DICE_FX2 -> 145; case DICE_FX3 -> 146;
            case COMPASS_FX1, COMPASS_NEEDLE -> 147; case COMPASS_FX2 -> 148; case COMPASS_FX3 -> 149;
            case CHERRY_BLOSSOM_FX1 -> 150; case CHERRY_BLOSSOM_FX2 -> 151; case CHERRY_BLOSSOM_FX3 -> 152;
            case WORLD_TREE_FX1 -> 153; case WORLD_TREE_FX2 -> 154; case WORLD_TREE_FX3 -> 155;
            case BONE_FX1 -> 156; case BONE_FX2 -> 157; case BONE_FX3 -> 158;
            case BARRIER_FX1 -> 159; case BARRIER_FX2 -> 160; case BARRIER_FX3 -> 161;
            case ASH_FX1 -> 162; case ASH_FX2 -> 163; case ASH_FX3 -> 164;
            case BEAST_FX1 -> 165; case BEAST_FX2 -> 166; case BEAST_FX3 -> 167;
            case BRONZE_FX1 -> 168; case BRONZE_FX2 -> 169; case BRONZE_FX3 -> 170;
            case BUTOH_FX1 -> 171; case BUTOH_FX2 -> 172; case BUTOH_FX3 -> 173;
            case BODY_FX1 -> 174; case BODY_FX2 -> 175; case BODY_FX3 -> 176;
            case IMITATION_FX1 -> 177; case IMITATION_FX2 -> 178; case IMITATION_FX3 -> 179;
            default -> { int e = s.ordinal() - VfxShape.SAND_FX1.ordinal(); yield e >= 0 && e < 15 ? ELEMENTS * 3 + e : -1; }
        };
    }

    /** The same for one effect. Mirror, Earth, Poison and Shadow send a few shapes for everything: what it becomes is read from the way it was sent. -1 = its older look. {@code flat}: how far it goes over the ground. */
    static int sent(VfxShape s, boolean worn, double flat, float power, float dur) {
        int id = of(s); boolean still = flat < 0.5;
        return switch (s) {
            case MIRROR_FX1 -> still && !worn ? id + BURST : id;                                       // a flash of light round the caster
            case MIRROR_ARRAY -> worn || !still ? -1 : id;                                             // worn: as many mirrors as there are left
            case EARTHFAM_CAST -> still && !worn ? id + ZONE : id;
            case EARTH_CLAWS, EARTH_RAMPAGE -> worn || still ? -1 : id;
            case STONE_SPIKES, EARTH_FISSURE -> worn || flat < 4 ? -1 : id;
            case POISON_BREATH -> worn || !still ? id : dur <= 40 ? id + BURST : id + ZONE;
            case POISON_CURTAIN -> worn || still ? id : -1;                                            // Violett Schirm: a wall keeps its curtain
            case SHADOW_POOL -> worn ? id : !still ? id - ZONE : power < 1.2f && dur < 40 ? -1 : power <= 1.9f && dur >= 40 ? id - ZONE + BURST : id;      // a dash; the small mark under a step; hands that hold somebody
            case LIGHT_BLADE, DICE_D6, COMPASS_NEEDLE -> worn || still ? -1 : id;                    // thrown: a lasting or standing one keeps its older look
            case LIGHT_FLARE -> worn || !still ? -1 : id;
            default -> id;
        };
    }

    /** Shapes that were sent larger or smaller than the others of their kind. */
    static float factor(VfxShape s, int id) {
        return switch (s) { case MIRROR_SHATTER -> 0.6f; case EARTH_CLAWS -> 0.75f; case EARTHFAM_BURST -> 1.2f; case SHADOW_POOL -> id % 3 == BURST ? 0.42f : 1; default -> 1; };
    }

    static final int SMALL = 101, OTHER = 200;
    /** A look beside attack, area and impact: the small one on the ground, or {@link FlowTrio#other}. 0 = one of the three. {@code dist}: from its start to its end. */
    static int look(VfxShape s, int id, double dist) {
        return switch (s) {
            case KEY_FX2 -> dist < 0.9 ? OTHER : 0;                                                    // a single door in the air
            case EARTHFAM_BURST -> SMALL; case EARTHFAM_CAST, POISON_BREATH -> id % 3 == ZONE ? SMALL : 0;
            case STONE_SPIKES -> OTHER + EarthFlow.SPIKES; case EARTH_FISSURE -> OTHER + EarthFlow.SPLIT;
            default -> 0;
        };
    }

    static boolean takes(int id, int color, boolean worn) {
        if (worn && id % 3 == CAST && !puff(id)) return false;                                          // Gloom Cloak: something that flies, worn as a cloak
        int g = id / 3;
        if (g != LIGHT && (color == 0 || g >= ELEMENTS && g <= STEEL || g == SWORD || g >= DICE && g != BARRIER && g != BONE)) return true;     // LIGHT_BLADE and LIGHT_FLARE: only the Light book's own
        for (int c : COLORS[id / 3]) if (c == (color & 0xFFFFFF)) return true;
        return false;
    }

    /** Memory, Soul, Soul Corpse, Song and Sound wear their attack for a moment at every cast, in place of a magic circle: a small impact round the caster. */
    static boolean puff(int id) { int g = id / 3; return id % 3 == CAST && (g >= MEMORY && g <= SOUND || ringed(id)); }

    /** The magics that put an armour on their caster. */
    private static boolean arms(int g) { return g >= NAIL && g <= SPIKE; }

    /** Nail, Shakudo, Scale and Spike: a hammer or a slab would come down on the caster's own head, so at a cast their own ground opens round the feet instead, this small. */
    static boolean ringed(int id) { return id % 3 == CAST && arms(id / 3); }
    static final float RING = 1.8f, RING_SCALE = 0.5f;

    /** How much of a face (four corners, seen from the eye at 0) is left: nothing closer than 0.7 blocks, all of it from 1.7 on. A lance that leaves the hand must not fill its caster's view. */
    public static float near(float[] q) {
        float least = Float.MAX_VALUE;
        for (int i = 0; i < 12; i += 3) least = Math.min(least, q[i] * q[i] + q[i + 1] * q[i + 1] + q[i + 2] * q[i + 2]);
        if (least > 64) return 1;                                                               // no face is that long
        for (int i = 0; i < 12; i += 3) for (int o = i + 3; o < 12; o += 3) {                    // the middles of the sides and of the face: a long face passes the eye with its corners far away
            float x = (q[i] + q[o]) / 2, y = (q[i + 1] + q[o + 1]) / 2, z = (q[i + 2] + q[o + 2]) / 2; least = Math.min(least, x * x + y * y + z * z);
        }
        return least >= 2.89f ? 1 : Math.max(0, (float) Math.sqrt(least) - 0.7f);
    }

    /** Impacts that come out of the ground: their foot is 0.95 of their size below their middle. */
    static boolean stood(int id) { int g = id / 3; return id % 3 == BURST && g < SPELLS && (g == SOUL || g == SOUL_CORPSE || g == MUD || g == NAIL || g == SHAKUDO || g == SPIKE || g == GRAVITY || g >= BLOOD); }

    static final int WORN = 100;
    /** What {@link #draw} is told besides the numbers: which of the magic's looks, or that somebody wears it. */
    static int kind(int id, int color, long seed, boolean worn) {
        int g = id / 3, c = color & 0xFFFFFF;
        if (g == TRANSMUTATION) return c == ROSE ? TransmutationFlow.FLOWERS : c == DUNE ? TransmutationFlow.SAND : TransmutationFlow.METAL;
        if (worn && (id % 3 == BURST && arms(g) || id % 3 == ZONE && g > STEEL)) return WORN;
        return g < MEMORY && seed > 0 && seed <= 3 ? (int) seed : 0;
    }

    /** Longer than a flight or an impact: it stays until its time is over. */
    static boolean stays(int id, float dur) { int g = id / 3, part = id % 3; return part == CAST ? dur > 34 && (g == CHAIN || g == MERCURY || g == TRANSMUTATION || g == MODIFICATION || g == BLACK_OIL || g == BRIAR || g == COPPER || g == PAINTING) : part == BURST && dur > 60 && (g == CHAIN || g == CRYSTAL || g == PLANT); }

    /** The size the drawing is asked for. {@code power}: as the server sent it. Every magic but Dark and Lightning is shown larger than it is sent since 0.57 (VfxInstance.scaleFor). */
    static float size(int id, float power, float dur, float len) {
        int g = id / 3; boolean large = g != DARK && g != LIGHTNING; if (power <= 0) power = 1;
        if (g >= SPELLS + SpellLooks.COUNT) return id % 3 == CAST ? Math.max(0.25f, Math.min(4, power)) : Math.max(id % 3 == ZONE ? 0.7f : 0.25f, Math.min(24, power));      // a spell's own art is asked for in the size it was sent in; an Ultimate's is its radius in blocks (up to 24)
        return switch (id % 3) {
            case CAST -> Math.max(0.3f, Math.min(Math.min(3, power * (large ? 1.5f : 1)), 0.3f * len + 0.5f));
            case ZONE -> Math.max(0.7f, Math.min(14, power * (g == MERCURY || g == TRANSMUTATION || g == MODIFICATION || g == AIR || g == SMOKE || g == SNOW || g == ASH ? 1.5f : 1)));     // the true radius: these are sent as two thirds of it (SolidSpells.wide)
            default -> stays(id, dur) && g != PLANT ? power * (g == CRYSTAL ? 0.6f : 1) : Math.max(0.25f, Math.min(3.5f, power * (large ? 2 : 1)));
        };
    }

    static void draw(MagicMesh m, int id, float t, float dur, float len, float size, int kind) {
        int g = id / 3, part = id % 3;
        if (g >= SPELLS + SpellLooks.COUNT) { FlowSoft.floor = part == ZONE ? 0 : FlowSoft.AIR; MagicArts.draw(m, g - SPELLS - SpellLooks.COUNT, part, t, dur, len, size, kind); return; }
        if (g >= SPELLS) {                                                                       // a spell's own drawing: {@code kind} is its colour
            PaintSpells s = ART[g - SPELLS]; s.tint = kind; FlowSoft.floor = part == ZONE ? 0 : FlowSoft.AIR;
            if (part == CAST) s.cast(m, t, dur, len, size, 0); else if (part == ZONE) s.zone(m, t, dur, size); else s.burst(m, t, dur, size);
            return;
        }
        FlowTrio f = g != TRANSMUTATION || kind == TransmutationFlow.METAL ? ALL[g] : kind == TransmutationFlow.FLOWERS ? FLOWERS : SAND;
        FlowSoft.floor = part == ZONE ? 0 : stood(id) && kind != WORN ? -0.95f * size : FlowSoft.AIR;
        if (kind >= OTHER) { f.other(m, t, dur, len, size, kind - OTHER); return; }
        if (kind == SMALL) { f.armour(m, t, dur, size); return; }
        if (part == ZONE) { if (kind == WORN && size <= 2.5f) f.armour(m, t, dur, size); else f.zone(m, t, dur, size); return; }      // small and worn: the ring round the feet at a cast
        if (id == CRYSTAL * 3 + BURST && stays(id, dur)) { f.armour(m, t, dur, size); return; }
        if (kind == WORN) { f.armour(m, t, dur, size); return; }
        if (stays(id, dur)) {
            float full = part == CAST ? 16 : 26, hold = full * (part == CAST ? (g == CHAIN ? 0.80f : g == MERCURY ? 0.64f : 0.76f) : g == CHAIN ? 0.78f : g == PLANT ? 0.15f : 0.46f), end = full - (dur - t);
            t = Math.max(Math.min(t, hold), end); dur = full;
        }
        if (part == CAST) f.cast(m, t, dur, len, size, kind); else f.burst(m, t, dur, size);
    }
}
