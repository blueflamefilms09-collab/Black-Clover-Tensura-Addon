package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.PartyTable.Kind;
import com.newuniverse.nusmp.skill.PartyTable.Move;

/**
 * Cecile's own kit (docs/owner/summoner_pack/party/cecile.md, numbers approved by the owner 22 Dec 2026). Pure data, tested by CecileKitTest.
 * Extra flags read by {@link CecileSkill}: mastery=x (unlocks at that mastery fraction), bolt / big (cost class: 1 % floor 30, or 8 % floor 500), knock (throws foes back), wheel (each cast takes the next element).
 */
public final class CecileKit {
    private CecileKit() {}

    private static final Move METEOR = new Move("meteor", "Small Meteor", Kind.AREA, 24, 5, 1, 60, "target=30,ignite=4,big");

    public static final Move[] EXTRA = {
        METEOR,
        new Move("fire_bolt", "Fire Bolt", Kind.STRIKE, 8, 30, 1, 3, "ignite=4,bolt"),
        new Move("star_spark", "Star Spark", Kind.STRIKE, 8, 30, 1, 3, "bolt"),
        new Move("star_veil", "Star Veil", Kind.BUFF, 1.0, 0, 1, 20, "dur=3,speed"),
    };

    public static final Move[] UNIQUE = {
        METEOR,
        new Move("bolt_fire", "Bolt: Fire", Kind.STRIKE, 10, 30, 1, 2, "ignite=5,bolt"),
        new Move("bolt_ice", "Bolt: Ice", Kind.STRIKE, 10, 30, 1, 2, "slow,bolt"),
        new Move("bolt_lightning", "Bolt: Lightning", Kind.STRIKE, 10, 30, 1, 2, "chain=3,bolt"),
        new Move("bolt_light", "Bolt: Light", Kind.STRIKE, 10, 30, 1, 2, "undeadx2,bolt"),
        new Move("bolt_wind", "Bolt: Wind", Kind.STRIKE, 10, 30, 1, 2, "knock,bolt,mastery=0.25"),
        new Move("mana_ring", "Mana Ring", Kind.SHIELD, 20, 0, 1, 20, "dur=8,mastery=0.75"),
    };

    public static final Move[] ULTIMATE = {
        new Move("store_magic", "Store Magic", Kind.MIGHT, 3.0, 0, 1, 25, "cost=0"),
        new Move("sharpened_mind", "Sharpened Mind", Kind.BUFF, 1.3, 0, 1, 40, "dur=20,free"),
        new Move("abyss", "Abyss", Kind.AREA, 4, 10, 4, 25, "pull"),
        new Move("great_meteor", "Great Meteor", Kind.AREA, 60, 7, 1, 60, "target=40,ignite=6,big"),
        new Move("twin_meteor", "Twin Meteor", Kind.AREA, 24, 5, 2, 45, "target=30,ignite=4,big"),
        new Move("element_bolt", "Element Bolt", Kind.STRIKE, 10, 30, 1, 2, "bolt,wheel"),
        new Move("mana_ring", "Mana Ring", Kind.SHIELD, 30, 0, 1, 15, "dur=8"),
        new Move("arcane_chain", "Arcane Chain", Kind.STRIKE, 10, 30, 1, 4, "chain=3,bolt"),
    };

    /** The five bolts the Ultimate's Element Bolt goes round: the Unique's own. */
    public static final Move[] WHEEL = { UNIQUE[1], UNIQUE[2], UNIQUE[3], UNIQUE[4], UNIQUE[5] };

    /** The move list of a tier (0 Extra, 1 Unique, 2 Ultimate). */
    public static Move[] forTier(int tier) { return tier <= 0 ? EXTRA : tier == 1 ? UNIQUE : ULTIMATE; }

    /** Magicule cost of one cast: bolts 1 %, meteors 8 %, everything else the party's 2 / 4 / 6 % (all owner-approved). */
    public static double costPercent(int tier, Move m) { return m.has("bolt") ? 1.0 : m.has("big") ? 8.0 : KrenaKit.costPercent(tier); }
    public static double costFloor(int tier, Move m) { return m.has("bolt") ? 30.0 : m.has("big") ? 500.0 : KrenaKit.costFloor(tier); }

    /** The mastery fraction a move needs (0 = from the start). */
    public static double unlockAt(Move m) { return m.num("mastery", 0.0); }

    /** The baked effect of a move (assets .../party_fx, tools/party/gen_fx.py), or null. */
    public static String magic(String move) {
        String name = switch (move) {
            case "meteor", "great_meteor", "twin_meteor", "star_spark", "star_veil", "mana_ring", "abyss" -> move;
            case "fire_bolt", "bolt_fire" -> "fire";
            case "bolt_ice" -> "ice";
            case "bolt_lightning" -> "lightning";
            case "bolt_light" -> "light";
            case "bolt_wind" -> "wind";
            case "arcane_chain" -> "chain";
            case "store_magic" -> "store";
            case "sharpened_mind" -> "mind";
            default -> null;
        };
        return name == null ? null : "party_cecile_" + name;
    }
}
