package com.newuniverse.nusmp.floordrops;

import java.util.List;
import java.util.Map;

/**
 * Why (5.34.0): every floor type of the Mega-Dungeon (a {@code RegionTheme}) now pays its guardian in its own way: one named keepsake that exists only on that floor type, and two or three
 * drops that fit the place (frost floors give ice and echo, forge floors give metal and fire, the sunken temple gives the sea). Pure data, no Minecraft types, so a test can walk it.
 * Cost: a static map read once per guardian death.
 */
public final class FloorDropRules {
    private FloorDropRules() {}

    /** A plain drop: item id, chance 0..1, count range. */
    public record Drop(String item, double chance, int min, int max) {}

    /** The keepsake: a vanilla base item given a name and one line of lore, one per floor type. */
    public record Keepsake(String item, String name, String lore) {}

    public record Table(Keepsake keepsake, List<Drop> drops) {}

    private static Drop d(String item, double c, int a, int b) { return new Drop(item, c, a, b); }
    private static Table t(String item, String name, String lore, Drop... drops) { return new Table(new Keepsake(item, name, lore), List.of(drops)); }

    public static final Table DEFAULT = t("minecraft:echo_shard", "Echo of the Deep", "A guardian's last breath, kept.", d("minecraft:experience_bottle", 0.8, 4, 8), d("minecraft:amethyst_shard", 0.6, 2, 5));

    public static final Map<String, Table> TABLES = Map.ofEntries(
            Map.entry("gravity", t("minecraft:iron_block", "Weight of the Warden", "Heavy enough to stop a falling stone.", d("minecraft:iron_ingot", 0.9, 6, 12), d("minecraft:lightning_rod", 0.5, 1, 2))),
            Map.entry("blood", t("minecraft:red_dye", "Crimson Reliquary Vial", "Still warm.", d("minecraft:nether_wart", 0.9, 6, 12), d("minecraft:bone", 0.8, 6, 12), d("minecraft:ghast_tear", 0.3, 1, 2))),
            Map.entry("spatial", t("minecraft:ender_eye", "Fold of Space", "A door that opens onto nothing.", d("minecraft:ender_pearl", 0.9, 2, 5), d("minecraft:chorus_fruit", 0.7, 3, 8), d("minecraft:crying_obsidian", 0.4, 1, 3))),
            Map.entry("flame", t("minecraft:magma_cream", "Forge-Heart Ember", "It never quite cools.", d("minecraft:blaze_rod", 0.9, 3, 6), d("minecraft:fire_charge", 0.7, 4, 8), d("minecraft:netherite_scrap", 0.2, 1, 1))),
            Map.entry("frost", t("minecraft:blue_ice", "Heart of the Long Winter", "Cold enough to hear.", d("minecraft:packed_ice", 0.9, 8, 16), d("minecraft:snowball", 0.7, 8, 16), d("minecraft:echo_shard", 0.25, 1, 1))),
            Map.entry("verdant", t("minecraft:flowering_azalea", "Overgrown Seedling", "It has already forgiven the ruin.", d("minecraft:moss_block", 0.9, 8, 16), d("minecraft:glow_berries", 0.8, 6, 12), d("minecraft:spore_blossom", 0.4, 1, 2))),
            Map.entry("storm", t("minecraft:lightning_rod", "Stormglass Spindle", "Hums before the thunder.", d("minecraft:copper_ingot", 0.9, 6, 12), d("minecraft:amethyst_shard", 0.7, 3, 6), d("minecraft:trident", 0.05, 1, 1))),
            Map.entry("shadow", t("minecraft:sculk_catalyst", "Shade-Catalyst", "It remembers the last thing that died near it.", d("minecraft:sculk", 0.9, 6, 12), d("minecraft:soul_lantern", 0.4, 1, 2), d("minecraft:echo_shard", 0.3, 1, 2))),
            Map.entry("astral", t("minecraft:nether_star", "Observatory Lens", "Shows the sky behind the sky.", d("minecraft:quartz_block", 0.9, 4, 8), d("minecraft:gold_ingot", 0.7, 4, 8), d("minecraft:spyglass", 0.5, 1, 1))),
            Map.entry("radiant", t("minecraft:glowstone", "Light Rukh Feather", "A feather that is mostly light.", d("minecraft:glowstone_dust", 0.9, 8, 16), d("minecraft:gold_nugget", 0.8, 8, 16), d("minecraft:golden_apple", 0.3, 1, 1))),
            Map.entry("abyss", t("minecraft:soul_sand", "Abyssal Root", "It grew toward the dark.", d("minecraft:soul_soil", 0.9, 8, 16), d("minecraft:nether_wart", 0.7, 4, 8), d("minecraft:wither_skeleton_skull", 0.08, 1, 1))),
            Map.entry("feywild_grove", t("minecraft:pink_petals", "Wisp-Lit Bloom", "Do not give it your name.", d("minecraft:glow_berries", 0.9, 6, 12), d("minecraft:cherry_leaves", 0.8, 8, 16), d("minecraft:honey_bottle", 0.5, 1, 3))),
            Map.entry("dwarven_forgehold", t("minecraft:anvil", "Kings' Vault Rivet", "Struck once, rings forever.", d("minecraft:raw_iron", 0.9, 6, 12), d("minecraft:raw_copper", 0.8, 6, 12), d("minecraft:diamond", 0.3, 1, 2))),
            Map.entry("crystal_geode", t("minecraft:budding_amethyst", "Resonant Geode Heart", "Ring it and the whole cave answers.", d("minecraft:amethyst_shard", 0.95, 8, 16), d("minecraft:calcite", 0.7, 6, 12), d("minecraft:spyglass", 0.2, 1, 1))),
            Map.entry("sunken_temple", t("minecraft:heart_of_the_sea", "Tide-Gate Pearl", "The temple's last tide, bottled.", d("minecraft:prismarine_shard", 0.9, 6, 12), d("minecraft:prismarine_crystals", 0.8, 4, 8), d("minecraft:nautilus_shell", 0.4, 1, 2))),
            Map.entry("holy_church", t("minecraft:bell", "Cathedral Bellclapper", "Rung once for every name it kept.", d("minecraft:book", 0.8, 2, 4), d("minecraft:gold_ingot", 0.7, 3, 6), d("minecraft:totem_of_undying", 0.05, 1, 1))),
            Map.entry("celestial_court", t("minecraft:golden_carrot", "Heavenly Court Seal", "Stamped, never signed.", d("minecraft:gold_block", 0.4, 1, 2), d("minecraft:quartz", 0.9, 8, 16), d("minecraft:enchanted_golden_apple", 0.04, 1, 1))),
            Map.entry("sky_citadel", t("minecraft:phantom_membrane", "Cloud-Giant's Rivet", "Lighter than it should be.", d("minecraft:feather", 0.95, 8, 16), d("minecraft:white_wool", 0.8, 8, 16), d("minecraft:elytra", 0.02, 1, 1))),
            Map.entry("mountain_monastery", t("minecraft:paper", "Prayer-Wheel Scroll", "One line is still readable.", d("minecraft:bamboo", 0.9, 8, 16), d("minecraft:book", 0.6, 1, 3), d("minecraft:experience_bottle", 0.8, 6, 12))),
            Map.entry("cursed_archive", t("minecraft:written_book", "Chained Index", "Its last page is your own name.", d("minecraft:book", 0.9, 3, 6), d("minecraft:ink_sac", 0.8, 4, 8), d("minecraft:enchanted_book", 0.3, 1, 1))),
            Map.entry("necropolis", t("minecraft:skeleton_skull", "Ossuary Crown-Bone", "It sits straight on any head.", d("minecraft:bone_block", 0.9, 6, 12), d("minecraft:bone", 0.9, 8, 16), d("minecraft:rotten_flesh", 0.8, 6, 12))),
            Map.entry("vampire_castle", t("minecraft:redstone_block", "Mirror That Shows Nothing", "Look away first.", d("minecraft:spider_eye", 0.8, 4, 8), d("minecraft:red_candle", 0.6, 2, 4), d("minecraft:golden_apple", 0.3, 1, 1))),
            Map.entry("haunted_manor", t("minecraft:white_candle", "Nursery Music-Box Key", "It plays by itself, sometimes.", d("minecraft:candle", 0.9, 3, 6), d("minecraft:cobweb", 0.7, 4, 8), d("minecraft:totem_of_undying", 0.04, 1, 1))),
            Map.entry("fungal_underdark", t("minecraft:glow_lichen", "Underdark Spore-Lamp", "Glows brighter when you whisper.", d("minecraft:red_mushroom", 0.9, 6, 12), d("minecraft:brown_mushroom", 0.9, 6, 12), d("minecraft:shroomlight", 0.5, 2, 4))),
            Map.entry("infernal_foundry", t("minecraft:netherite_scrap", "Foundry Slag-Crown", "Still stamped with a number.", d("minecraft:iron_ingot", 0.8, 6, 12), d("minecraft:lava_bucket", 0.3, 1, 1), d("minecraft:ancient_debris", 0.1, 1, 1))),
            Map.entry("drowned_crypt", t("minecraft:nautilus_shell", "Drowned Reliquary Shell", "The sea kept it, then gave it back.", d("minecraft:kelp", 0.9, 8, 16), d("minecraft:prismarine_bricks", 0.7, 4, 8), d("minecraft:trident", 0.06, 1, 1))),
            Map.entry("spider_warrens", t("minecraft:spider_eye", "Warren-Queen's Silk Knot", "Cut it and the room comes down.", d("minecraft:string", 0.95, 10, 20), d("minecraft:cobweb", 0.8, 6, 12), d("minecraft:fermented_spider_eye", 0.4, 1, 3))));

    public static Table forTheme(String id) { return id == null ? DEFAULT : TABLES.getOrDefault(id.toLowerCase(java.util.Locale.ROOT), DEFAULT); }
}
