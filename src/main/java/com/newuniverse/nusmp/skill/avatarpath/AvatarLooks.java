package com.newuniverse.nusmp.skill.avatarpath;

import java.util.Map;

/** The painted avatar bodies and their colour choices. Choice 0 is the race's own colour. Ramps come from the skin kit (docs/previews/avatar_looks/bodies). Pure: common to both sides and to tests. */
public final class AvatarLooks {
    private AvatarLooks() {}

    /** The colours a body is painted in, dark to light: skin, main cloth, trim, hair, and the two of the eyes. */
    public record Body(boolean slim, int[] skin, int[] main, int[] trim, int[] hair, int[] eyes) {}

    private static final int[] FAIR = {0xB9806F, 0xD9A78C, 0xF1CBAB, 0xFBE0C6, 0xFFF0DC};

    public static final Map<String, Body> BODIES = Map.ofEntries(
            Map.entry("ELF", new Body(true, FAIR, ramp(0x3F7A4A, 1.1), ramp(0xD9A93C, 1), new int[]{0x9A723B, 0xB9944E, 0xD9BB6A, 0xF1D37F, 0xFFE390}, new int[]{0x1D5A3C, 0x54B06A})),
            Map.entry("ORC", new Body(false, ramp(0x6F9A58, 1), ramp(0x6B4A34, 1.1), ramp(0xB9BAC6, 1), new int[]{0x181720, 0x21202A, 0x2B2A35, 0x34323E, 0x3D3A47}, new int[]{0x7A2B10, 0xD9732C})),
            Map.entry("OGRE", new Body(false, ramp(0xC4625A, 1), ramp(0x2C3C68, 1.1), ramp(0xD9A93C, 1), new int[]{0x95929D, 0xB4B1BE, 0xD8D6DE, 0xF1EFF7, 0xFAF7FF}, new int[]{0x8A6A10, 0xE8C24A})),
            Map.entry("BEASTFOLK", new Body(true, FAIR, ramp(0x7A4A2C, 1.1), ramp(0xC8443C, 1), new int[]{0x7B3110, 0x964A1C, 0xB06A30, 0xC58040, 0xD99853}, new int[]{0x8A6A10, 0xE8C24A})),
            Map.entry("DAEMON", new Body(false, ramp(0xB9B4CC, 1), ramp(0x2B2233, 1.1), ramp(0xB9BAC6, 1), new int[]{0x211638, 0x2C1E46, 0x3A2A55, 0x483461, 0x563E6D}, new int[]{0x8A1020, 0xFF4050})),
            Map.entry("LIZARDMAN", new Body(false, ramp(0x4F8F86, 1), ramp(0x8A5A30, 1.1), ramp(0xD9A93C, 1), new int[]{0x193B3A, 0x224B46, 0x2F5A52, 0x39665B, 0x447363}, new int[]{0x8A6A10, 0xE8C24A})),
            Map.entry("HUMAN", new Body(false, FAIR, ramp(0x4A5A6A, 1.1), ramp(0xD9A93C, 1), new int[]{0x472318, 0x593222, 0x6A4630, 0x78543B, 0x866348}, new int[]{0x1F4F8A, 0x5B9AD9})),
            Map.entry("GOBLIN", new Body(false, ramp(0x8FB04A, 1), ramp(0x8A5A30, 1.1), ramp(0xC8443C, 1), new int[]{0x2F1F16, 0x3D2B1F, 0x4A3A2A, 0x554533, 0x60503D}, new int[]{0x8A1020, 0xFF4050})),
            Map.entry("MERFOLK", new Body(true, ramp(0x7FB8C4, 1), ramp(0x2A5A8A, 1.1), ramp(0xD9A93C, 1), new int[]{0x07455F, 0x105E74, 0x1F7A8A, 0x2C939B, 0x3BACAC}, new int[]{0x6D3A78, 0xC679BD})),
            Map.entry("HARPY", new Body(true, FAIR, ramp(0xE8E0D8, 1.1), ramp(0xD9A93C, 1), new int[]{0x8E3C72, 0xAB4F85, 0xC96A9A, 0xE07EA8, 0xF794B7}, new int[]{0x8A6A10, 0xE8C24A})),
            Map.entry("SLIME", new Body(true, ramp(0x7FC8E8, 1), ramp(0x4A90C8, 1.1), ramp(0xE8F6FF, 1), new int[]{0x2D629F, 0x3E82BF, 0x5AA8E0, 0x6FCAF9, 0x7EDCFF}, new int[]{0x1F4F8A, 0x5B9AD9})),
            Map.entry("DWARF", new Body(false, FAIR, ramp(0x6A6A74, 1.1), ramp(0xD9A93C, 1), new int[]{0x750F0E, 0x8F2319, 0xA8402C, 0xBC573C, 0xD0704E}, new int[]{0x1D5A3C, 0x54B06A})),
            Map.entry("GIANT", new Body(false, ramp(0xB98A68, 1), ramp(0x6A5038, 1.1), ramp(0xB9BAC6, 1), new int[]{0x2F160F, 0x3D2216, 0x4A3020, 0x553B28, 0x604632}, new int[]{0x8A6A10, 0xE8C24A})),
            Map.entry("WIGHT", new Body(false, ramp(0xCFD2C0, 1), ramp(0x2C2F38, 1.1), ramp(0x8A8A94, 1), new int[]{0x4F5F5D, 0x627471, 0x7A8A86, 0x8A9B96, 0x9BACA5}, new int[]{0x1A6A7A, 0x5AF0E8})),
            Map.entry("VAMPIRE", new Body(false, ramp(0xDDD0D4, 1), ramp(0x1F1A26, 1.1), ramp(0xD9A93C, 1), new int[]{0x95929D, 0xB4B1BE, 0xD8D6DE, 0xF1EFF7, 0xFAF7FF}, new int[]{0x8A1020, 0xFF4050})));

    /** The undead wight (wight_undead), which the plain one stands in for when a client asks for it. */
    public static final Body UNDEAD = new Body(false, ramp(0x7F927F, 1.1), ramp(0x2F2B3A, 1.15), ramp(0x6F7F58, 1), new int[]{0x5F6C6A, 0x748480, 0x8F9C98, 0xA1AFA9, 0xB4C1BB}, new int[]{0x0D5B66, 0x5AF0E8});

    public static final String[] HAIR_NAMES = {"Own", "Black", "Brown", "Blonde", "Red", "White", "Blue", "Pink"};
    public static final int[][] HAIR = {{0x181720, 0x21202A, 0x2B2A35, 0x34323E, 0x3D3A47}, {0x472318, 0x593222, 0x6A4630, 0x78543B, 0x866348}, {0x9A723B, 0xB9944E, 0xD9BB6A, 0xF1D37F, 0xFFE390}, {0x750F0E, 0x8F2319, 0xA8402C, 0xBC573C, 0xD0704E}, {0x95929D, 0xB4B1BE, 0xD8D6DE, 0xF1EFF7, 0xFAF7FF}, {0x192675, 0x26378F, 0x3A4FA8, 0x4A68BC, 0x5C84D0}, {0x8E3C72, 0xAB4F85, 0xC96A9A, 0xE07EA8, 0xF794B7}};
    public static final String[] EYE_NAMES = {"Own", "Blue", "Green", "Amber", "Red", "Violet"};
    public static final int[][] EYES = {{0x1F4F8A, 0x5B9AD9}, {0x1D5A3C, 0x54B06A}, {0x8A6A10, 0xE8C24A}, {0x8A1020, 0xFF4050}, {0x6D3A78, 0xC679BD}};
    public static final int[] SIZES = {85, 92, 100, 108, 115};

    /** What an avatar is born holding; choice 0 is its race's own weapon (AvatarKit). */
    public static final String[] WEAPONS = {"Own", "Long Sword", "Katana", "Great Sword", "Spear", "Dagger", "Axe", "Scythe", "Bow", "Staff", "Wand", "Short Sword", "Hammer"};
    /** How well it is made. A choice carries both: the kind in the low five bits, the quality above them. */
    public static final String[] QUALITIES = {"Plain", "Fine", "Master", "Legendary"};

    public static int weapon(int type, int tier) { return Math.floorMod(type, WEAPONS.length) | Math.floorMod(tier, QUALITIES.length) << 5; }
    public static int weaponType(int weapon) { return (weapon & 31) % WEAPONS.length; }
    public static int weaponTier(int weapon) { return (weapon >> 5 & 31) % QUALITIES.length; }

    public static boolean isSize(int size) {
        for (int s : SIZES) if (s == size) return true;
        return false;
    }

    /** Hairstyles and outfits; 0 is the race's own. The files are cut_ and wear_ plus the name in lower case (docs/previews/avatar_looks/styles/bake_styles.py). */
    public static final String[] CUTS = {"Own", "Short", "Layered", "Bob", "Soft", "Side-swept", "Spiky", "Ponytail", "Twin tails", "Long", "Buns", "Fluffy", "Middle part", "Undercut", "Wolf cut", "Twin braids", "Hime cut", "Curly", "Locs", "Mohawk", "Side braid", "High ponytail", "Messy bun"};
    public static final String[] OUTFITS = {"Own", "Kimono", "Knight", "Noble coat", "Mage robe", "Rogue", "Fighter", "Paladin", "Assassin", "Berserker", "Wizard", "Samurai", "Druid", "Archer", "Ranger", "Warrior", "Sorcerer", "Ninja", "Thief", "Rune sorcerer", "Swarm sorcerer", "Ember sorcerer", "Storm sorcerer", "Star sorcerer", "Hex sorcerer", "Cleric", "Monk", "Bard", "Necromancer", "Warlock", "Artificer"};
    /** The colours each outfit was designed in: main cloth and trim. */
    private static final int[][] OUTFIT_OWN = {{0, 0}, {0x7A1F33, 0xD9A93C}, {0x2C4F86, 0xD9A93C}, {0x26304F, 0xD9A93C}, {0x4B2F78, 0xE0B84A}, {0x3B3A42, 0xA8322C}, {0xC8642C, 0x2B2A35},
            {0xF0ECE0, 0xD9A93C}, {0x2B2A36, 0x9A2430}, {0x6A5038, 0xA8322C}, {0x2F3F8A, 0xE0B84A}, {0xA02A2A, 0xD9A93C}, {0x4A5A34, 0xC98A3A},
            {0x4F7A3A, 0xD9A93C}, {0x46543A, 0xC98A3A}, {0x8A2F2A, 0xD9A93C}, {0x5A1F4A, 0xE0B84A}, {0x263352, 0xB23A34}, {0x5A2F4A, 0xD98A2C},
            {0x2A3F5A, 0xB98A4A}, {0x4A4A24, 0x8A6A2A}, {0x8A2418, 0xD9A93C}, {0x2F3F6A, 0xB9C0D4}, {0x2A2458, 0xD9B84A}, {0x2B2A30, 0x4F6A4A},
            {0xECE6D6, 0xD9A93C}, {0xC8641F, 0x7A2A1C}, {0x1F6A6A, 0xD98A2C}, {0x443F5A, 0x8A7FB0}, {0x4A1A2A, 0xB8863A}, {0x3F5470, 0xC86A2C}};
    public static final String[] CLOTH_NAMES = {"Own", "White", "Grey", "Black", "Red", "Orange", "Gold", "Brown", "Green", "Teal", "Blue", "Purple", "Pink"};
    private static final int[] CLOTH = {0xE6E2D8, 0x8A8D9A, 0x2B2A35, 0x9A2A2A, 0xC8642C, 0xD9A93C, 0x6B4A34, 0x3F7A4A, 0x2A8088, 0x2F4F9A, 0x5A3590, 0xC96A9A};
    /** Headgear: 0 is the outfit's own, 1 none, then every hat there is, to go with any outfit. The files are hat_ plus {@link #HAT_FROM}. */
    public static final String[] HAT_NAMES = {"Outfit's own", "None", "Winged circlet", "Hood and mask", "Wolf pelt", "Wizard hat", "Samurai helmet", "Antler crown", "Feather hat", "Ranger hat", "Horned helmet", "Gem circlet", "Ninja mask", "Bandana", "Sun ring cap", "Straw hat", "Plumed cap", "Bone crown hood", "Ram horn band", "Goggles"};
    /** The outfit each hat was made with, from choice 2 on. */
    public static final String[] HAT_FROM = {"Paladin", "Assassin", "Berserker", "Wizard", "Samurai", "Druid", "Archer", "Ranger", "Warrior", "Sorcerer", "Ninja", "Thief", "Cleric", "Monk", "Bard", "Necromancer", "Warlock", "Artificer"};
    /** What a hat leaves of the hair: all of it, the hair cut to fit round a circlet or under a brim (bones of the hairstyle's file), or nothing. */
    public enum Fit { BARE, BAND, HAT, FULL }
    private static final Fit[] HAT_FIT = {Fit.BAND, Fit.FULL, Fit.FULL, Fit.HAT, Fit.FULL, Fit.BAND, Fit.HAT, Fit.HAT, Fit.FULL, Fit.BAND, Fit.FULL, Fit.HAT, Fit.HAT, Fit.HAT, Fit.HAT, Fit.FULL, Fit.BAND, Fit.BAND};

    /** The clothes and hairstyle of one avatar. Always in range: {@link #of} is the only way numbers from outside come in. */
    public record Style(int cut, int outfit, int main, int trim, int hat) {
        public static final Style NONE = new Style(0, 0, 0, 0, 0);
        private static final int[] COUNTS = {CUTS.length, OUTFITS.length, CLOTH_NAMES.length, CLOTH_NAMES.length, HAT_NAMES.length};
        public static final java.util.List<String> PARTS = java.util.List.of("cut", "outfit", "main", "trim", "hat");

        /** Missing numbers count as 0. */
        public static Style of(int... v) {
            int[] c = new int[COUNTS.length];
            for (int k = 0; k < c.length && k < v.length; k++) c[k] = Math.floorMod(v[k], COUNTS[k]);
            return new Style(c[0], c[1], c[2], c[3], c[4]);
        }

        public int[] ints() { return new int[]{cut, outfit, main, trim, hat}; }

        public Style with(int part, int choice) {
            int[] v = ints();
            v[part] = choice;
            return of(v);
        }

        /** The hat on the head, by its place in {@link #HAT_FROM}, or -1. */
        private int worn() { return hat == 0 ? java.util.Arrays.asList(HAT_FROM).indexOf(OUTFITS[outfit]) : hat - 2; }

        /** The outfit the hat on the head comes from, or null. */
        public String hatFrom() { return worn() < 0 ? null : HAT_FROM[worn()]; }

        public Fit fit() { return worn() < 0 ? Fit.BARE : HAT_FIT[worn()]; }
    }

    public static String file(String name) { return name.toLowerCase(java.util.Locale.ROOT).replace(' ', '_').replace('-', '_'); }

    /** Five colours, dark to light, round a middle one: the skin kit's own rule (npc_skin_guide/tools/skin_kit.py, ramp), number for number, so painted pixels can be found again. */
    static int[] ramp(int mid, double contrast) {
        double r = (mid >> 16) / 255.0, g = (mid >> 8 & 255) / 255.0, b = (mid & 255) / 255.0, v = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), h = 0, s = 0;
        if (v != min) {
            s = (v - min) / v;
            double rc = (v - r) / (v - min), gc = (v - g) / (v - min), bc = (v - b) / (v - min);
            h = mod(((r == v) ? bc - gc : (g == v) ? 2.0 + rc - bc : 4.0 + gc - rc) / 6.0);
        }
        int[] out = new int[5];
        for (int i = 0; i < 5; i++) {
            double t = (i - 2) / 2.0, target = (t < 0 ? 250 : 50) / 360.0, dh = mod(target - h + .5) - .5;
            double hh = mod(h + Math.max(-1, Math.min(1, dh * 6)) * 9 / 360 * Math.abs(t));
            double ss = Math.min(1, Math.max(0, s * (1 - .16 * t * contrast) + (t < 0 ? .03 : 0))), vv = Math.min(1, Math.max(.04, v * (1 + (t < 0 ? .27 : .20) * t * contrast) + .03 * t));
            int k = (int) (hh * 6);
            double f = hh * 6 - k, p = vv * (1 - ss), q = vv * (1 - ss * f), u = vv * (1 - ss * (1 - f));
            double[] c = switch (k % 6) {
                case 0 -> new double[]{vv, u, p};
                case 1 -> new double[]{q, vv, p};
                case 2 -> new double[]{p, vv, u};
                case 3 -> new double[]{p, q, vv};
                case 4 -> new double[]{u, p, vv};
                default -> new double[]{vv, p, q};
            };
            out[i] = (int) Math.rint(c[0] * 255) << 16 | (int) Math.rint(c[1] * 255) << 8 | (int) Math.rint(c[2] * 255);
        }
        return out;
    }

    private static double mod(double x) { return x - Math.floor(x); }

    private static int[] cloth(int choice, int own, double contrast) { return ramp(choice == 0 ? own : CLOTH[choice - 1], contrast); }

    /** The colour a swatch shows for the main cloth (part 0) or the trim (part 1). */
    public static int shown(Body body, Style s, int part) {
        int choice = part == 0 ? s.main : s.trim;
        return choice > 0 ? CLOTH[choice - 1] : s.outfit > 0 ? OUTFIT_OWN[s.outfit][part] : (part == 0 ? body.main : body.trim)[2];
    }

    public static final int KEY_SKIN = 0, KEY_HAIR = 1, KEY_SHAVED = 4;

    /** The colours behind the key pixels of a baked hairstyle or outfit, in the order bake_styles.py numbers them: skin, hair, main, trim, shaved hair, eyes, blush. */
    public static int[][] palette(Body body, int hair, int eyes, Style s) {
        int[] h = hair > 0 ? HAIR[hair - 1] : body.hair, shaved = new int[5];
        for (int k = 0; k < 5; k++) shaved[k] = mix(h[k], .78, .78, .78, 0);
        return new int[][]{body.skin, h, cloth(s.main, s.outfit == 0 ? body.main[2] : OUTFIT_OWN[s.outfit][0], 1.1), cloth(s.trim, s.outfit == 0 ? body.trim[2] : OUTFIT_OWN[s.outfit][1], 1), shaved, eyes > 0 ? EYES[eyes - 1] : body.eyes, {mix(body.skin[2], 1, .87, .9, 6)}};
    }

    private static int mix(int rgb, double r, double g, double b, int red) {
        return Math.min(255, (int) ((rgb >> 16) * r) + red) << 16 | (int) ((rgb >> 8 & 255) * g) << 8 | (int) ((rgb & 255) * b);
    }

    /** The material of a key pixel, or -1 for one that is painted as it is. */
    public static int material(int rgb) { return (rgb & 0xFFFF) == 0xFF && rgb >> 16 <= 48 ? rgb >> 19 : -1; }

    public static int paint(int[][] palette, int rgb) {
        int m = material(rgb);
        return m < 0 ? rgb : palette[m][Math.min(rgb >> 16 & 7, palette[m].length - 1)];
    }

    /** A pixel (0xRRGGBB) of a body painted with the race's own colours, under the chosen ones. */
    public static int recolour(Body body, int hair, int eyes, Style s, int rgb) {
        if (hair > 0 && hair <= HAIR.length) for (int k = 0; k < body.hair.length; k++) if (rgb == body.hair[k]) return HAIR[hair - 1][k];
        if (eyes > 0 && eyes <= EYES.length) for (int k = 0; k < body.eyes.length; k++) if (rgb == body.eyes[k]) return EYES[eyes - 1][k];
        if (s.main > 0) for (int k = 0; k < 5; k++) if (rgb == body.main[k]) return cloth(s.main, 0, 1.1)[k];
        if (s.trim > 0) {
            int[] strong = ramp(body.trim[2], 1.1);              // a race whose trousers have the trim's colour keeps them together
            for (int k = 0; k < 5; k++) if (rgb == body.trim[k] || rgb == strong[k]) return cloth(s.trim, 0, 1)[k];
        }
        return rgb;
    }
}
