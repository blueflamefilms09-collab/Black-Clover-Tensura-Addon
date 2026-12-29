package com.newuniverse.nusmp.gacha;

import java.util.List;

/**
 * Why (6.11.0): the followers the Unlimited Gacha can give. All original characters (not the show's), single-S rank (SR) and up, weakest to strongest. Roles: 0 warrior, 1 mage, 2 archer, 3 tank, 4 healer.
 * The list is append-only (a card is saved by its id). 17 shipped first, then 30 more (6.51.0): 47 in all.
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
            new Card("fenrir", "Fenrir", GachaRules.Rarity.SUR, 9999, 0),
            // 6.51.0 (owner: 30 more cards): appended after Fenrir, never reordered. Original characters; they wear the shared rarity x role skins.
            new Card("hearthguard", "Hearthguard Squire", GachaRules.Rarity.SR, 75, 3),
            new Card("thornbow", "Thornbow Scout", GachaRules.Rarity.SR, 85, 2),
            new Card("dusk_acolyte", "Dusk Acolyte", GachaRules.Rarity.SR, 90, 4),
            new Card("ironvine", "Ironvine Duelist", GachaRules.Rarity.SR, 95, 0),
            new Card("sparkwright", "Sparkwright Apprentice", GachaRules.Rarity.SR, 100, 1),
            new Card("mistwalker", "Mistwalker Ranger", GachaRules.Rarity.SR, 105, 2),
            new Card("emberwing_knight", "Emberwing Knight", GachaRules.Rarity.SSR, 250, 0),
            new Card("frostweaver", "Frostweaver", GachaRules.Rarity.SSR, 280, 1),
            new Card("sunpetal_cleric", "Sunpetal Cleric", GachaRules.Rarity.SSR, 350, 4),
            new Card("ravenshot", "Ravenshot", GachaRules.Rarity.SSR, 400, 2),
            new Card("granite_warden", "Granite Warden", GachaRules.Rarity.SSR, 450, 3),
            new Card("tempest_dancer", "Tempest Dancer", GachaRules.Rarity.SSR, 480, 0),
            new Card("runebound_scholar", "Runebound Scholar", GachaRules.Rarity.SSR, 500, 1),
            new Card("abyss_harpooner", "Abyss Harpooner", GachaRules.Rarity.SSSR, 1800, 2),
            new Card("stormcaller_regent", "Stormcaller Regent", GachaRules.Rarity.SSSR, 2200, 1),
            new Card("phoenix_vestal", "Phoenix Vestal", GachaRules.Rarity.SSSR, 2800, 4),
            new Card("obsidian_juggernaut", "Obsidian Juggernaut", GachaRules.Rarity.SSSR, 3200, 3),
            new Card("shadow_ronin", "Shadow Ronin", GachaRules.Rarity.SSSR, 3500, 0),
            new Card("starforge_artificer", "Starforge Artificer", GachaRules.Rarity.SSSR, 3900, 1),
            new Card("dragonbane_templar", "Dragonbane Templar", GachaRules.Rarity.UR, 5500, 0),
            new Card("tempest_archon", "Tempest Archon", GachaRules.Rarity.UR, 6500, 1),
            new Card("verdant_oracle", "Verdant Oracle", GachaRules.Rarity.UR, 7000, 4),
            new Card("nightfall_huntress", "Nightfall Huntress", GachaRules.Rarity.UR, 7500, 2),
            new Card("titan_of_ash", "Titan of Ash", GachaRules.Rarity.UR, 8000, 3),
            new Card("celestial_lancer", "Celestial Lancer", GachaRules.Rarity.UR, 8800, 0),
            new Card("world_tree_guardian", "World-Tree Guardian", GachaRules.Rarity.SUR, 9999, 3),
            new Card("eclipse_queen", "Eclipse Queen", GachaRules.Rarity.SUR, 9999, 1),
            new Card("heavenpiercer", "Heavenpiercer", GachaRules.Rarity.SUR, 9999, 2),
            new Card("primordial_dragon", "Primordial Dragon", GachaRules.Rarity.SUR, 9999, 0),
            new Card("grace_of_the_first_dawn", "Grace of the First Dawn", GachaRules.Rarity.SUR, 9999, 4));

    /** 6.81.0 (owner): the newer card designs are shown with stats but cannot be summoned yet (work in progress). A card is ready once it has its own model and kit (the World-Tree Guardian to the Grace). */
    /** 2026-12-28 (owner: all models are done, unlock them): no card is locked any more; a card whose own skills are still being made fights with its weapon. A new card without a model goes behind this number. */
    public static final int FIRST_WIP = 47;
    public static boolean isWip(int idx) { return idx >= FIRST_WIP && com.newuniverse.nusmp.skill.kit.KitCatalog.of(ALL.get(idx).id()) == null; }

    public static int index(String id) { for (int i = 0; i < ALL.size(); i++) if (ALL.get(i).id().equals(id)) return i; return -1; }

    /** The cards of one rarity, in table order. */
    public static List<Card> of(GachaRules.Rarity r) { return ALL.stream().filter(c -> c.rarity() == r).toList(); }
}
