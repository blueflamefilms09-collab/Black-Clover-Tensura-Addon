package com.newuniverse.nusmp.labyrinth.mega.declutter;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Why: server config of the Mega-Dungeon declutter (5.14.0), {@code anime_multiverse/labyrinth-mega-declutter-server.toml}, section {@code [declutter]}. {@code enabled=false} gives the old rooms back for floors
 * generated afterwards; floors already generated are saved blocks and never change. Plain {@code define} / {@code defineInRange} only, and every reader goes through {@link #get}, which answers the
 * default while the spec is not loaded yet (the processor runs during generation).
 */
public final class DeclutterConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED, EMPTY_CONTAINERS, UNUSED_ENTITIES, SIMPLIFY_STONE;
    public static final ModConfigSpec.DoubleValue LIGHTS, DOORS, TRAPDOORS, CHAINS, DECOR;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("declutter");
        ENABLED = b.comment("Newly built Mega-Dungeon rooms are simpler: fewer lights, doors, chains and decorations, no empty chests or barrels, no unused block entities. false = the old, detailed rooms. Floors that already exist never change.")
                .define("enabled", true);
        EMPTY_CONTAINERS = b.comment("Chests, barrels and shulker boxes of a room template that hold nothing and have no loot table are not placed (chests with a loot table, and the furniture a rest marker names, stay).")
                .define("removeEmptyContainers", true);
        UNUSED_ENTITIES = b.comment("Chiseled bookshelves become plain bookshelves; unused furnaces, smokers, dispensers, lecterns and pots are not placed (each one is a saved block entity).")
                .define("removeUnusedBlockEntities", true);
        SIMPLIFY_STONE = b.comment("Cracked deepslate / stone bricks and tiles become the plain block: fewer block kinds per chunk section, a smaller save.")
                .define("simplifyStone", true);
        LIGHTS = b.comment("The share of lanterns, torches, candles, sea lanterns, shroomlights and froglights that are kept (0.4 = four in ten). A removed full light block becomes plain wall.")
                .defineInRange("lightShare", 0.40, 0.0, 1.0);
        DOORS = b.comment("The share of ordinary doors (iron, wooden) that are kept; the mod's Gatekeeper doors are never touched.")
                .defineInRange("doorShare", 0.34, 0.0, 1.0);
        TRAPDOORS = b.comment("The share of trapdoors (the grates and shutters) that are kept.")
                .defineInRange("trapdoorShare", 0.25, 0.0, 1.0);
        CHAINS = b.comment("The share of hanging chains that are kept (never less than lightShare, so a kept lantern keeps its chain).")
                .defineInRange("chainShare", 0.50, 0.0, 1.0);
        DECOR = b.comment("The share of cobwebs, vines, carpets, banners and skulls that are kept.")
                .defineInRange("decorShare", 0.30, 0.0, 1.0);
        b.pop();
        SPEC = b.build();
    }

    private DeclutterConfig() {}

    public static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    /** The settings as the pure rules take them. */
    public static DeclutterRules.Settings settings() {
        return new DeclutterRules.Settings(get(ENABLED), get(EMPTY_CONTAINERS), get(UNUSED_ENTITIES), get(SIMPLIFY_STONE), get(LIGHTS), get(DOORS), get(TRAPDOORS), get(CHAINS), get(DECOR));
    }
}
