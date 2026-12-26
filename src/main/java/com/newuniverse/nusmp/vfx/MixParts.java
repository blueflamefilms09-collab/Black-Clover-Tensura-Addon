package com.newuniverse.nusmp.vfx;

import java.util.HashMap;
import java.util.Map;

/**
 * What a magic is made of when it is mixed or signed as a wizard's own (book.SignatureSpell): a solid body, what sits on its surface, how it moves, how solid it is and its colour. Two magics make one effect: the more solid one
 * leads (big body, motion), the other one grows on it (small bodies, surface, light, hit). From the owner's pack (generator/genomes.tsv); a few bodies are split further (a slash is not a sword, snow is not a star).
 * Pure: no Minecraft class. The server writes both magics into the seed of the effect, the client reads them (vfx.client.layer.BornMagicSolid).
 */
public final class MixParts {
    private MixParts() {}

    public enum Body { TONGUE, ORB, ROCK, DROPLET, SHARD, PUFF, BLADE, CRESCENT, STAR, FLAKE, LEAF, BLOSSOM, BOLT, RIBBON, RING, CLOCK, CRYSTAL, FIST, BEAST, SKULL, SPIKE, GEAR, THREAD, VINE, DICE, EYE, WALL, KEY, CHAIN, BUBBLE, NOTE, FEATHER }

    /** In the order of the tiles in particle/mix_solid.png. */
    public enum Surface { PLAIN, THORNS, FROST, CRACKS, VEINS, INK, SCALES, SPARKS, RUST, GLINT, SMOKE, DRIPS, RUNES, PETALS, BRISTLE, STITCH, MOSS }

    public enum Motion { RISES, BURSTS, CRAWLS, SWEEPS, DARTS, WHIPS, DRIFTS, FALLS, SPIRALS, PULSES, ORBITS }

    public record Magic(String id, Body body, Surface surface, Motion motion, int presence, int color) {}

    /** magic body surface motion presence colour. Append at the end only: the place in the list goes over the network. */
    private static final String TABLE = "FLAME tongue sparks rises 5 FF7A1A; EXPLOSION orb cracks bursts 6 FFB020; MAGMA rock cracks crawls 8 FF4E1A; WATER droplet plain sweeps 4 3A9BFF; "
                + "ICE shard frost darts 7 9FE4FF; MERCURY droplet glint whips 6 C8CCDA; MIST puff smoke drifts 2 C2DCE6; WIND crescent plain sweeps 3 8FE8B0; "
                + "STAR star glint falls 4 CFD6FF; STORM puff sparks spirals 5 7AB8FF; EARTH rock moss rises 9 B08A54; PLANT leaf veins crawls 7 6FC44A; "
                + "SAND puff bristle crawls 4 E0C078; LIGHT bolt glint darts 3 FFF2A0; LIGHTNING bolt sparks falls 3 8AF0FF; SWORD blade glint falls 8 E8ECF4; "
                + "DARK orb smoke drifts 6 3A2A5A; SHADOW ribbon plain crawls 2 4A3A78; POISON droplet scales crawls 5 8AC818; SPATIAL ring runes pulses 3 7A6CFF; "
                + "MIRROR crystal glint orbits 6 D8F0FF; GRAVITY orb veins falls 5 6A4A9A; TIME clock petals orbits 6 FFD76A; SEALING ring stitch falls 7 E8B8FF; "
                + "REINFORCEMENT fist veins bursts 9 FF9A5A; BEAST beast bristle darts 8 C47A3A; BONE spike cracks rises 9 E8E0C8; BLOOD ribbon drips whips 5 B0142A; "
                + "CREATION gear glint orbits 7 7AE8D0; COPY ribbon ink orbits 4 9AB0FF; ILLUSION puff glint falls 2 E06AFF; DREAM puff petals rises 2 FFA8E8; "
                + "ANTI_MAGIC blade ink darts 9 5A1A1A; STEEL blade rust bursts 9 A8B4C4; THREAD thread stitch whips 3 FF8AB8; "
                + "TRANSMUTATION crystal runes pulses 7 D0A0FF; ASH puff cracks darts 4 9A9090; COTTON puff stitch orbits 4 FFF0F4; "
                + "RECOMBINATION gear cracks bursts 8 E0A050; PAINTING ribbon runes sweeps 5 FF6A9A; WORLD_TREE vine moss rises 9 4AB060; "
                + "DICE dice glint bursts 5 F0D040; SLASH crescent sparks rises 6 FF5A5A; COMPASS clock scales sweeps 5 6AC8C8; KOTODAMA ring smoke bursts 1 D03030; "
                + "GAME dice runes orbits 4 50E0A0; DEMON_BEAST beast scales rises 8 8A2A3A; BODY fist bristle pulses 8 E0907A; EYE eye veins pulses 1 FF4A9A; "
                + "EYEBALL eye drips orbits 3 C83A6A; CURSE thread veins crawls 3 6A1A6A; CURSE_WARDING ring bristle rises 5 F0E8B0; "
                + "DEMON_FIRE tongue cracks bursts 6 C02060; DEMON_ICE shard veins falls 7 5A78C0; DEMON_LIGHT bolt cracks crawls 4 E0C0FF; "
                + "DEMON_WATER droplet veins spirals 5 2A5A8A; BARRIER wall glint pulses 7 80D8FF; KEY key glint spirals 5 F0C860; CHAIN chain rust whips 8 8A8EA0; "
                + "BUTOH ribbon stitch spirals 3 E8D8D0; BRIAR vine thorns whips 8 3F8F3A; CHERRY_BLOSSOM blossom petals spirals 3 FFB0C8; "
                + "FUNGUS orb moss rises 6 B07AC0; FOOD orb drips darts 5 F0A840; CRYSTAL crystal petals rises 8 A8F0F0; CORUNDUM crystal cracks bursts 9 E04060; "
                + "BRONZE ring rust whips 8 C08048; COPPER thread sparks spirals 6 D87848; IRON rock rust falls 9 8C8C96; BLACK_OIL droplet smoke rises 4 2A2A3A; "
                + "GEL droplet thorns bursts 5 70E0B0; GLASS shard glint bursts 6 B8E8FF; BUBBLE bubble glint drifts 2 A0D8FF; ICE_WEDGE spike frost falls 8 6AC0F0; "
                + "LEGION fist cracks darts 7 B0A890; AIR bubble plain bursts 1 D8F4F8; HAIR thread bristle orbits 5 8A5A3A; MEMORY ring ink drifts 1 A090D0; "
                + "MINERAL crystal smoke sweeps 9 70B8A0; MODIFICATION gear stitch pulses 7 C890B0; MUCUS droplet ink drifts 4 A8D060; MUD rock drips whips 7 7A5A3A; "
                + "NAIL spike rust darts 8 C8B8A8; PERMEATION ribbon smoke drifts 2 9080A8; POISON_PLANT leaf drips falls 7 7A9A20; RED_OCHRE rock ink sweeps 7 C04A28; "
                + "ROCK rock glint bursts 9 8A8478; SANDSTONE wall bristle rises 8 D8B070; SCALE wall scales orbits 8 60A890; SHAKUDO ring glint spirals 8 5A3A50; "
                + "SKIN ribbon scales bursts 5 E0B0A0; SMOKE puff drips bursts 1 6A6A72; SNOW flake frost drifts 3 EEF6FF; SONG note petals orbits 1 90C8F0; "
                + "SOUL_CORPSE skull cracks crawls 6 60A070; SOUL tongue plain drifts 2 B0E0D0; SOUND note plain pulses 2 F0D8A0; SPIKE spike bristle bursts 9 A89888; "
                + "SWITCHING ring moss darts 4 D060C0; TONGUE ribbon veins darts 5 E06070; TREE vine bristle sweeps 9 4A7A2A; STONE wall cracks falls 9 9A9A9A; "
                + "VINE vine veins crawls 6 5AAA50; VORTEX ring plain crawls 3 60D0E0; WING feather glint sweeps 5 F4F0FF";

    private static final Magic[] ALL;
    private static final Map<String, Integer> INDEX = new HashMap<>();

    static {
        String[] rows = TABLE.split("; ");
        ALL = new Magic[rows.length];
        for (int i = 0; i < rows.length; i++) {
            String[] f = rows[i].trim().split(" ");
            ALL[i] = new Magic(f[0], Body.valueOf(f[1].toUpperCase(java.util.Locale.ROOT)), Surface.valueOf(f[2].toUpperCase(java.util.Locale.ROOT)), Motion.valueOf(f[3].toUpperCase(java.util.Locale.ROOT)), Integer.parseInt(f[4]), 0xFF000000 | Integer.parseInt(f[5], 16));
            INDEX.put(f[0], i + 1);
        }
    }

    public static int count() { return ALL.length; }

    /** Bits 8 to 23 of the seed: the first and the second magic (null = none). The colours above and the style bits below stay as they were. */
    public static long bits(String a, String b) { return (long) INDEX.getOrDefault(a, 0) << 8 | (long) (b == null ? 0 : INDEX.getOrDefault(b, 0)) << 16; }

    public static final long MASK = 0xFFFF00L;

    /** The style bit of a named spell (client.layer.BornMagicSpells); the two lowest bits say which one: 0 and 1 fly at a target, 2 covers an area. Not cast by any spell yet: the owner decides first. */
    public static final int NAMED = 128;
    private static final java.util.Set<String> WITH_SPELLS = java.util.Set.of("FLAME", "WATER", "ICE", "LIGHTNING", "STORM", "GRAVITY", "SOUL_CORPSE", "TIME", "STAR", "BRIAR", "EYE", "CHAIN", "SWORD", "BEAST");

    /** Do both magics have named spells drawn for them? */
    public static boolean named(String a, String b) { return b != null && WITH_SPELLS.contains(a) && WITH_SPELLS.contains(b); }

    /** The first (0) or second (1) magic written in a seed, or null. */
    public static Magic of(long seed, int which) {
        int i = (int) (seed >>> (which == 0 ? 8 : 16)) & 255;
        return i == 0 || i > ALL.length ? null : ALL[i - 1];
    }

    /** Does the first one lead? The more solid magic does; ties go by name, so the order in which a wizard got them never matters. */
    public static boolean firstLeads(Magic a, Magic b) { return a.presence() != b.presence() ? a.presence() > b.presence() : a.id().compareTo(b.id()) < 0; }
}
