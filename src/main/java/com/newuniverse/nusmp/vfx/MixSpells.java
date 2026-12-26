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

    private static final Map<String, Words> ALL = new HashMap<>();

    static {
        for (String row : TABLE.strip().split("\n")) {
            String[] f = row.strip().split(";");
            ALL.put(f[0], new Words(f[1], f[2], f[3], Reach.valueOf(f[4]), Integer.parseInt(f[5]), Integer.parseInt(f[6])));
        }
    }

    public static java.util.Set<String> magics() { return ALL.keySet(); }

    /** Do both magics have named spells drawn for them? */
    public static boolean has(String a, String b) { return b != null && ALL.containsKey(a) && ALL.containsKey(b); }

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
