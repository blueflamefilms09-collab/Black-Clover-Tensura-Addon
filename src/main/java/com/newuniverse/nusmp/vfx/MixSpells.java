package com.newuniverse.nusmp.vfx;

import java.util.HashMap;
import java.util.Map;

/**
 * The three spells of a mixed grimoire by name: the attack of each magic done with the other one ("Watching Lash" = the lash of Briar with Eye in it, "Thorned Glare"), and an area spell ("Watching Garden").
 * Words from the owner's pack (generator/genomes.tsv). Pure: no Minecraft class; the server names and casts with it (book.SignatureSpell), the client asks it which magic leads (client.layer.BornMagicSpells).
 */
public final class MixSpells {
    private MixSpells() {}

    /** How an attack reaches its target: LINE hurts everything on the way, SPOT what stands where it lands, SKY the same but it comes down on the ground there. */
    public enum Reach { LINE, SPOT, SKY }

    /** rank: over an area the magic with the lower number gives the shape. lands: ticks until the attack arrives, the same as in the picture. */
    public record Words(String epithet, String attack, String area, Reach reach, int lands, int rank) {}

    /** magic; epithet; attack; area; reach; lands; rank. A magic has a line here only when its spells are drawn. */
    private static final String TABLE = """
            FLAME;Burning;Lance;Field;LINE;7;8
            WATER;Surging;Javelin;Flood;LINE;6;8
            ICE;Freezing;Needles;Sheet;SPOT;10;6
            STAR;Starlit;Shot;Starfall;SPOT;11;1
            STORM;Stormy;Fork;Front;SPOT;3;0
            LIGHTNING;Charged;Strike;Web;SKY;6;8
            SWORD;Keen;Slash;Sword Grave;LINE;8;3
            GRAVITY;Heavy;Press;Well;SKY;9;8
            TIME;Timeless;Skip;Still;SPOT;15;8
            BEAST;Feral;Pounce;Pack;SPOT;11;2
            EYE;Watching;Glare;Watch;SKY;12;7
            CHAIN;Chained;Lash;Net;LINE;7;8
            BRIAR;Thorned;Lash;Garden;LINE;7;4
            SOUL_CORPSE;Deathless;Shade;Grave;SPOT;11;5
            """;

    /** Drawn, but not cast by any book yet: the owner looks at them first (/anime_multiverse grimoire mix shows them). A line that is approved moves up into TABLE. */
    private static final String PROPOSED = """
            EXPLOSION;Volatile;Shot;Minefield;SPOT;11;5
            MAGMA;Molten;Bolt;Pool;SPOT;11;6
            MERCURY;Silver;Spear;Rain;LINE;10;1
            MIST;Veiled;Dart;Bank;SPOT;10;4
            WIND;Windswept;Cutter;Tornado;LINE;8;2
            EARTH;Earthen;Boulder;Quake;SPOT;11;5
            PLANT;Verdant;Seed;Meadow;SPOT;11;5
            SAND;Sifting;Scour;Sink;LINE;8;2
            LIGHT;Radiant;Lance;Court;LINE;3;1
            DARK;Black;Cleave;Domain;LINE;8;3
            SHADOW;Shadowed;Fang;Pool;SKY;11;6
            POISON;Toxic;Spit;Mire;SPOT;11;6
            SPATIAL;Folded;Sever;Fold;LINE;8;6
            MIRROR;Mirrored;Beam;Hall;LINE;3;6
            SEALING;Binding;Brand;Array;SPOT;10;4
            REINFORCEMENT;Hardened;Blow;Stomp;SPOT;9;3
            BONE;Ivory;Spur;Field;SPOT;10;5
            BLOOD;Crimson;Whip;Pool;LINE;7;6
            CREATION;Forged;Bolt;Yard;SPOT;10;4
            COPY;Echoing;Replay;Chorus;SPOT;9;3
            ILLUSION;Phantom;Phantom;Stage;SPOT;9;4
            DREAM;Dreaming;Sheep;Realm;LINE;11;3
            ANTI_MAGIC;Denying;Cut;Zone;LINE;8;3
            STEEL;Steeled;Lance;Forest;LINE;10;5
            THREAD;Woven;Needle;Web;SPOT;10;5
            TRANSMUTATION;Changing;Shift;Works;SPOT;10;4
            ASH;Ashen;Flurry;Fall;LINE;8;1
            COTTON;Soft;Ball;Bed;SPOT;11;6
            RECOMBINATION;Joined;Ram;Rubble;LINE;11;6
            PAINTING;Painted;Stroke;Mural;LINE;11;3
            WORLD_TREE;Ancient;Branch;Grove;LINE;10;5
            DICE;Lucky;Throw;Table;SPOT;11;4
            SLASH;Severing;Cut;Flurry;LINE;8;2
            COMPASS;Guiding;Turn;Chart;SPOT;10;4
            KOTODAMA;Spoken;Command;Decree;LINE;8;3
            GAME;Playful;Move;Board;SKY;7;4
            DEMON_BEAST;Infernal;Maw;Horde;SKY;11;2
            BODY;Mighty;Fist;Stamp;SPOT;9;3
            EYEBALL;Staring;Volley;Swarm;SPOT;10;6
            CURSE;Cursed;Hex;Blight;SPOT;10;6
            CURSE_WARDING;Warding;Talisman;Circle;SPOT;10;3
            DEMON_FIRE;Hellish;Claw;Pyre;SKY;11;5
            DEMON_ICE;Bitter;Fang;Waste;SKY;11;5
            DEMON_LIGHT;Fallen;Nail;Judge;SKY;7;1
            DEMON_WATER;Drowning;Tendril;Sea;LINE;7;6
            BARRIER;Guarded;Shunt;Dome;LINE;11;3
            KEY;Unlocking;Pick;Hall;LINE;10;6
            BUTOH;Dancing;Step;Stage;LINE;8;3
            CHERRY_BLOSSOM;Blossoming;Gust;Orchard;LINE;8;2
            FUNGUS;Spored;Puff;Colony;SPOT;11;5
            FOOD;Savoury;Toss;Banquet;SPOT;11;4
            CRYSTAL;Faceted;Shard;Cluster;SPOT;10;5
            CORUNDUM;Gemmed;Drill;Reef;LINE;10;5
            BRONZE;Brazen;Toll;Yard;LINE;8;3
            COPPER;Coiled;Wire;Grid;LINE;7;5
            IRON;Iron;Slug;Rain;SPOT;11;1
            BLACK_OIL;Oily;Jet;Spill;LINE;8;6
            GEL;Gelatin;Glob;Flat;SPOT;11;6
            GLASS;Glazed;Splinter;Floor;SPOT;10;1
            BUBBLE;Bubbling;Pop;Froth;SPOT;11;6
            ICE_WEDGE;Wedged;Drop;Row;SKY;7;5
            LEGION;Marching;Charge;Ranks;LINE;11;2
            AIR;Airy;Cannon;Vacuum;SPOT;11;3
            HAIR;Braided;Lash;Mane;LINE;7;5
            MEMORY;Remembered;Flash;Haze;SPOT;10;4
            MINERAL;Veinstone;Spur;Vein;SPOT;10;5
            MODIFICATION;Grafted;Arm;Works;SPOT;9;5
            MUCUS;Slimy;Fling;Bog;SPOT;11;6
            MUD;Muddy;Clod;Bog;SPOT;11;6
            NAIL;Clawed;Shot;Bed;SPOT;10;5
            PERMEATION;Permeating;Reach;Seep;SPOT;9;3
            POISON_PLANT;Baneful;Dart;Bed;SPOT;10;5
            RED_OCHRE;Ruddy;Daub;Mural;SPOT;11;3
            ROCK;Craggy;Hurl;Slide;SPOT;11;1
            SANDSTONE;Layered;Slab;Steps;LINE;11;5
            SCALE;Scaled;Flick;Carpet;SPOT;10;2
            SHAKUDO;Burnished;Disc;Court;SPOT;10;6
            SKIN;Supple;Slap;Rug;LINE;7;3
            SMOKE;Smoky;Jab;Screen;SPOT;9;4
            SNOW;Snowbound;Ball;Fall;SPOT;11;1
            SONG;Singing;Cry;Hymn;LINE;8;3
            SOUL;Soulful;Wisp;Choir;LINE;8;6
            SOUND;Resounding;Boom;Drum;LINE;8;3
            SPIKE;Spiked;Lance;Field;LINE;10;5
            SWITCHING;Switching;Toss;Floor;SPOT;9;2
            TONGUE;Lapping;Lash;Carpet;LINE;7;3
            TREE;Wooden;Limb;Wood;LINE;7;5
            STONE;Stony;Block;Henge;SPOT;11;5
            VINE;Twining;Whip;Carpet;LINE;7;5
            VORTEX;Whirling;Twist;Pool;LINE;8;2
            WING;Winged;Quill;Molt;LINE;8;2
            """;

    private static final Map<String, Words> ALL = new HashMap<>();
    private static final java.util.Set<String> CAST = new java.util.HashSet<>();

    static {
        for (String row : TABLE.strip().split("\n")) CAST.add(row.strip().split(";")[0]);
        for (String row : (TABLE + PROPOSED).strip().split("\n")) {
            String[] f = row.strip().split(";");
            ALL.put(f[0], new Words(f[1], f[2], f[3], Reach.valueOf(f[4]), Integer.parseInt(f[5]), Integer.parseInt(f[6])));
        }
    }

    public static java.util.Set<String> magics() { return ALL.keySet(); }

    /** the magics whose named spells the owner has approved: only these are cast by a mixed grimoire */
    public static java.util.Set<String> approved() { return java.util.Collections.unmodifiableSet(CAST); }

    /** Does a book with these two magics cast its named spells? */
    public static boolean has(String a, String b) { return CAST.contains(a) && CAST.contains(b); }

    /** Are the named spells of this pair drawn, approved or not? */
    public static boolean drawn(String a, String b) { return b != null && ALL.containsKey(a) && ALL.containsKey(b); }

    /** Does the first magic give the idea of this spell? 0 = the first one's attack, 1 = the second one's, 2 = the area of the one with the clearer shape. */
    public static boolean firstLeads(String a, String b, int slot) {
        if (slot != 2) return slot == 0;
        int x = ALL.get(a).rank(), y = ALL.get(b).rank();
        return x != y ? x < y : a.compareTo(b) < 0;                              // never the order in which the wizard got them
    }

    public static Words lead(String a, String b, int slot) { return ALL.get(firstLeads(a, b, slot) ? a : b); }

    public static String name(String a, String b, int slot) {
        Words l = lead(a, b, slot), w = ALL.get(firstLeads(a, b, slot) ? b : a);
        return w.epithet() + " " + (slot == 2 ? l.area() : l.attack());
    }
}
