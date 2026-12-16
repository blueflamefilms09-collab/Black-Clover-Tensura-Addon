package com.newuniverse.nusmp.gacha;

import java.util.List;

/**
 * Why (6.11.0): the followers the Unlimited Gacha can give. All original characters (not the show's), single-S rank (SR) and up, weakest to strongest. Roles: 0 warrior, 1 mage, 2 archer, 3 tank, 4 healer.
 * The list is append-only (a card is saved by its id). Phase 1 ships 16; the owner asked for 30, the rest follow in the next releases.
 */
public final class GachaCards {
    private GachaCards() {}

    public record Card(String id, String name, GachaRules.Rarity rarity, int level, int role) { }

    public static final List<Card> ALL = List.of(
            new Card("stonehide", "Stonehide Brute", GachaRules.Rarity.SR, 70, 3),
            new Card("moonblade", "Moonblade Dancer", GachaRules.Rarity.SR, 80, 0),
            new Card("tidecaller", "Wavecaller Adept", GachaRules.Rarity.SR, 100, 1),
            new Card("cinder_sage", "Cinder Sage", GachaRules.Rarity.SSR, 200, 1),
            new Card("gale_lancer", "Gale Lancer", GachaRules.Rarity.SSR, 300, 0),
            new Card("aurora_maid", "Aurora Maid", GachaRules.Rarity.SSR, 500, 4),
            new Card("void_fletcher", "Void Fletcher", GachaRules.Rarity.SSSR, 1500, 2),
            new Card("war_doll", "War-Doll Seraph", GachaRules.Rarity.SSSR, 2500, 0),
            new Card("clockwork", "Clockwork Golem", GachaRules.Rarity.SSSR, 4000, 3),
            new Card("dawnbreaker", "Dawnbreaker Knight", GachaRules.Rarity.UR, 5000, 0),
            new Card("ember_archmage", "Archmage of Embers", GachaRules.Rarity.UR, 6000, 1),
            new Card("winterfang", "Winterfang", GachaRules.Rarity.UR, 9000, 0),
            new Card("hollow_star", "Sovereign of Hollow Stars", GachaRules.Rarity.SUR, 9999, 1),
            new Card("last_bulwark", "The Last Bulwark", GachaRules.Rarity.SUR, 9999, 3),
            new Card("crimson_sovereign", "Crimson Sovereign", GachaRules.Rarity.SUR, 9999, 0),
            new Card("veil_empress", "Veil-Dancer Empress", GachaRules.Rarity.SUR, 9999, 2),
            new Card("fenrir", "Fenrir", GachaRules.Rarity.SUR, 9999, 0));

    public static int index(String id) { for (int i = 0; i < ALL.size(); i++) if (ALL.get(i).id().equals(id)) return i; return -1; }

    /** The cards of one rarity, in table order. */
    public static List<Card> of(GachaRules.Rarity r) { return ALL.stream().filter(c -> c.rarity() == r).toList(); }
}
