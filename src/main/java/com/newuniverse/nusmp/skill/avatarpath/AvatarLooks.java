package com.newuniverse.nusmp.skill.avatarpath;

import java.util.Map;

/** The painted avatar bodies and their colour choices. Choice 0 is the race's own colour. Ramps come from the skin kit (docs/previews/avatar_looks/bodies). Pure: common to both sides and to tests. */
public final class AvatarLooks {
    private AvatarLooks() {}

    public record Body(boolean slim, int[] hair, int[] eyes) {}

    public static final Map<String, Body> BODIES = Map.ofEntries(
            Map.entry("ELF", new Body(true, new int[]{0x9A723B, 0xB9944E, 0xD9BB6A, 0xF1D37F, 0xFFE390}, new int[]{0x1D5A3C, 0x54B06A})),
            Map.entry("ORC", new Body(false, new int[]{0x181720, 0x21202A, 0x2B2A35, 0x34323E, 0x3D3A47}, new int[]{0x7A2B10, 0xD9732C})),
            Map.entry("OGRE", new Body(false, new int[]{0x95929D, 0xB4B1BE, 0xD8D6DE, 0xF1EFF7, 0xFAF7FF}, new int[]{0x8A6A10, 0xE8C24A})),
            Map.entry("BEASTFOLK", new Body(true, new int[]{0x7B3110, 0x964A1C, 0xB06A30, 0xC58040, 0xD99853}, new int[]{0x8A6A10, 0xE8C24A})),
            Map.entry("DAEMON", new Body(false, new int[]{0x211638, 0x2C1E46, 0x3A2A55, 0x483461, 0x563E6D}, new int[]{0x8A1020, 0xFF4050})),
            Map.entry("LIZARDMAN", new Body(false, new int[]{0x193B3A, 0x224B46, 0x2F5A52, 0x39665B, 0x447363}, new int[]{0x8A6A10, 0xE8C24A})),
            Map.entry("HUMAN", new Body(false, new int[]{0x472318, 0x593222, 0x6A4630, 0x78543B, 0x866348}, new int[]{0x1F4F8A, 0x5B9AD9})),
            Map.entry("GOBLIN", new Body(false, new int[]{0x2F1F16, 0x3D2B1F, 0x4A3A2A, 0x554533, 0x60503D}, new int[]{0x8A1020, 0xFF4050})),
            Map.entry("MERFOLK", new Body(true, new int[]{0x07455F, 0x105E74, 0x1F7A8A, 0x2C939B, 0x3BACAC}, new int[]{0x6D3A78, 0xC679BD})),
            Map.entry("HARPY", new Body(true, new int[]{0x8E3C72, 0xAB4F85, 0xC96A9A, 0xE07EA8, 0xF794B7}, new int[]{0x8A6A10, 0xE8C24A})),
            Map.entry("SLIME", new Body(true, new int[]{0x2D629F, 0x3E82BF, 0x5AA8E0, 0x6FCAF9, 0x7EDCFF}, new int[]{0x1F4F8A, 0x5B9AD9})),
            Map.entry("DWARF", new Body(false, new int[]{0x750F0E, 0x8F2319, 0xA8402C, 0xBC573C, 0xD0704E}, new int[]{0x1D5A3C, 0x54B06A})),
            Map.entry("GIANT", new Body(false, new int[]{0x2F160F, 0x3D2216, 0x4A3020, 0x553B28, 0x604632}, new int[]{0x8A6A10, 0xE8C24A})),
            Map.entry("WIGHT", new Body(false, new int[]{0x4F5F5D, 0x627471, 0x7A8A86, 0x8A9B96, 0x9BACA5}, new int[]{0x1A6A7A, 0x5AF0E8})),
            Map.entry("VAMPIRE", new Body(false, new int[]{0x95929D, 0xB4B1BE, 0xD8D6DE, 0xF1EFF7, 0xFAF7FF}, new int[]{0x8A1020, 0xFF4050})));

    /** The undead wight (wight_undead), which the plain one stands in for when a client asks for it. */
    public static final Body UNDEAD = new Body(false, new int[]{0x5F6C6A, 0x748480, 0x8F9C98, 0xA1AFA9, 0xB4C1BB}, new int[]{0x0D5B66, 0x5AF0E8});

    public static final String[] HAIR_NAMES = {"Own", "Black", "Brown", "Blonde", "Red", "White", "Blue", "Pink"};
    public static final int[][] HAIR = {{0x181720, 0x21202A, 0x2B2A35, 0x34323E, 0x3D3A47}, {0x472318, 0x593222, 0x6A4630, 0x78543B, 0x866348}, {0x9A723B, 0xB9944E, 0xD9BB6A, 0xF1D37F, 0xFFE390}, {0x750F0E, 0x8F2319, 0xA8402C, 0xBC573C, 0xD0704E}, {0x95929D, 0xB4B1BE, 0xD8D6DE, 0xF1EFF7, 0xFAF7FF}, {0x192675, 0x26378F, 0x3A4FA8, 0x4A68BC, 0x5C84D0}, {0x8E3C72, 0xAB4F85, 0xC96A9A, 0xE07EA8, 0xF794B7}};
    public static final String[] EYE_NAMES = {"Own", "Blue", "Green", "Amber", "Red", "Violet"};
    public static final int[][] EYES = {{0x1F4F8A, 0x5B9AD9}, {0x1D5A3C, 0x54B06A}, {0x8A6A10, 0xE8C24A}, {0x8A1020, 0xFF4050}, {0x6D3A78, 0xC679BD}};
    public static final int[] SIZES = {85, 92, 100, 108, 115};

    /** What an avatar is born holding; choice 0 is its race's own weapon (AvatarKit). */
    public static final String[] WEAPONS = {"Own", "Long Sword", "Katana", "Great Sword", "Spear", "Dagger", "Axe", "Scythe", "Bow"};

    public static boolean isSize(int size) {
        for (int s : SIZES) if (s == size) return true;
        return false;
    }

    /** A pixel (0xRRGGBB) of a body painted with the race's own colours, under the chosen ones. */
    public static int recolour(Body body, int hair, int eyes, int rgb) {
        if (hair > 0 && hair <= HAIR.length) for (int k = 0; k < body.hair.length; k++) if (rgb == body.hair[k]) return HAIR[hair - 1][k];
        if (eyes > 0 && eyes <= EYES.length) for (int k = 0; k < body.eyes.length; k++) if (rgb == body.eyes[k]) return EYES[eyes - 1][k];
        return rgb;
    }
}
