package com.newuniverse.nusmp.vfx;

import java.util.Map;

/**
 * 5.18.0: which impact shapes get the layered flipbook overlay of their element family (pure, no client classes).
 * Time and Ki shapes are never listed; FIRE_BURST, LIGHTNING_SPEAR and LIGHTNING_GOD are wired by hand in their own layers.
 */
public final class LayeredFamilies {
    private LayeredFamilies() {}

    public static final String[] FAMILIES = {"water", "wind", "earth", "ice", "dark", "light", "nature", "space", "seal", "fire", "lightning"};

    private static final Map<String, String> BY_SHAPE = Map.ofEntries(
            Map.entry("WATER_BURST", "water"), Map.entry("WATERFX_BURST", "water"), Map.entry("MUCUS_FX3", "water"),
            Map.entry("EARTHFAM_BURST", "earth"), Map.entry("MUD_FX3", "earth"),
            Map.entry("DARKFX_BURST", "dark"),
            Map.entry("TREE_FX3", "nature"), Map.entry("VINE_FX3", "nature"), Map.entry("PLANT_FX3", "nature"), Map.entry("POISON_PLANT_FX3", "nature"),
            Map.entry("GRAVITY_IMPACT", "space"),
            Map.entry("MANA_ZONE_BURST", "seal"),
            Map.entry("FLAME_EXPLOSION", "fire"), Map.entry("FLAMEFX_BURST", "fire"),
            Map.entry("LIGHTNINGFX_BURST", "lightning"),
            // 5.20.0: the shapes of the families whose sheets were not drawn anywhere yet, and the rest of fire and lightning
            Map.entry("FIRE_PILLAR", "fire"), Map.entry("FX_FIRE_ERUPTION", "fire"), Map.entry("FX_LIGHTNING_ARC", "lightning"),
            Map.entry("LIGHT_FLARE", "light"), Map.entry("WIND_RING", "wind"), Map.entry("FX_WIND_GUST", "wind"),
            Map.entry("ICE_WEDGE_FX1", "ice"), Map.entry("SNOW_FX1", "ice"));

    /** The element family of a shape that gets the overlay, or null. */
    public static String family(String shapeName) {
        if (shapeName == null || shapeName.startsWith("TIME_") || shapeName.startsWith("KI_")) return null;
        return BY_SHAPE.get(shapeName);
    }

    /** Camera shake power of the impact (client scales it by distance). */
    public static float shake(String family) {
        return switch (family) { case "earth", "space", "fire" -> 0.5f; case "lightning", "dark" -> 0.35f; default -> 0.2f; };
    }

    public static boolean known(String family) {
        for (String f : FAMILIES) if (f.equals(family)) return true;
        return false;
    }
}
