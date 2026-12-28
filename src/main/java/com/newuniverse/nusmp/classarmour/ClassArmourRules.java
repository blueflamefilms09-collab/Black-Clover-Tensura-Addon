package com.newuniverse.nusmp.classarmour;

import java.util.List;

/** The eighteen class armours and the thirty outfits of the avatar creator as armour (outfit_*, drawn from the outfits' own files by tools/armour), in numbers. Pure: common to both sides and to tests. */
public final class ClassArmourRules {
    private ClassArmourRules() {}

    /** What a full set does, with its numbers (percent unless said otherwise), in the order the tooltip names them. */
    public enum Bonus {
        /** damage taken less, health back every 3 s */ PALADIN(15, 1),
        /** damage from behind more */ ASSASSIN(30),
        /** damage more at the edge of death */ BERSERKER(40),
        /** magicule back a second */ MAGE(1),
        /** attack speed */ SAMURAI(20),
        /** health back every 3 s on living ground */ DRUID(3),
        /** arrow damage more, fall damage less */ ARCHER(25, 60),
        /** walking speed */ RANGER(15),
        /** armour points, knockback resistance */ WARRIOR(6, 30),
        /** magic damage more */ SORCERER(20),
        /** jump strength, chance to dodge */ NINJA(40, 12),
        /** chance of one more of each plain drop, how much closer mobs must be to notice a sneaker */ THIEF(25, 50),
        /** healing received more, damage from the undead less */ CLERIC(30, 25),
        /** bare-handed: damage points more, and percent on top */ MONK(6, 30),
        /** blocks the song reaches */ BARD(8),
        /** health and magicule back for a kill */ NECROMANCER(15, 5),
        /** part of the damage taken that goes back, seconds the attacker is weakened */ WARLOCK(20, 4),
        /** digging speed, durability points mended every 3 s */ ARTIFICER(25, 2),
        /** damage more for the first hit after five seconds without a fight */ KIMONO(40),
        /** damage from the front less */ KNIGHT(20),
        /** XP from kills more */ NOBLE(20),
        /** magicule cost of skills less */ MAGE_ROBE(10),
        /** damage of critical hits more */ ROGUE(25),
        /** damage of every third blow in a row more */ FIGHTER(50),
        /** magic damage taken less */ RUNE(20),
        /** seconds of poison for whoever hits */ SWARM(3),
        /** fire damage more, damage from burning less */ EMBER(20, 100),
        /** lightning damage more */ STORM(20),
        /** magic damage at night more */ STAR(20),
        /** damage of whoever was hit less, for so many seconds */ HEX(10, 4);

        private final double[] full;

        Bonus(double... full) { this.full = full; }

        public int count() { return full.length; }

        public double full(int n) { return full[n]; }
    }

    /** Registry path of the chest piece, armour points (helmet..boots), toughness, knockback resistance, enchantability, how long it lasts, the bonus. */
    public record Set(String id, int[] points, float toughness, float knockback, int enchant, int durability, Bonus bonus) {}

    private static final int[] LIGHT = {2, 6, 5, 2}, MEDIUM = {2, 7, 5, 3}, HEAVY = {3, 8, 6, 3};       // iron, between, diamond

    /** In the order of the registry and the creative tab; new ones go at the end. */
    public static final List<Set> SETS = List.of(
            new Set("dawnward", HEAVY, 2, 0, 15, 33, Bonus.PALADIN), new Set("nightfang", LIGHT, 1, 0, 20, 25, Bonus.ASSASSIN), new Set("bloodtusk", MEDIUM, 1, 0, 15, 28, Bonus.BERSERKER),
            new Set("tidewarden", LIGHT, 1, 0, 25, 25, Bonus.MAGE), new Set("oni_guard", HEAVY, 2, 0, 15, 33, Bonus.SAMURAI), new Set("heartwood", LIGHT, 1, 0, 25, 25, Bonus.DRUID),
            new Set("skyfletch", LIGHT, 1, 0, 20, 25, Bonus.ARCHER), new Set("wildstalker", LIGHT, 1, 0, 20, 25, Bonus.RANGER), new Set("ironbreaker", HEAVY, 2, 0, 10, 33, Bonus.WARRIOR),
            new Set("voidrune", LIGHT, 1, 0, 25, 25, Bonus.SORCERER), new Set("lotus_shade", LIGHT, 1, 0, 20, 25, Bonus.NINJA), new Set("coinveil", LIGHT, 1, 0, 20, 25, Bonus.THIEF),
            new Set("sunvow", MEDIUM, 1, 0, 25, 28, Bonus.CLERIC), new Set("stillpeak", MEDIUM, 1, 0, 15, 28, Bonus.MONK), new Set("larksong", LIGHT, 1, 0, 20, 25, Bonus.BARD),
            new Set("gravebloom", LIGHT, 1, 0, 25, 25, Bonus.NECROMANCER), new Set("hexbound", MEDIUM, 1, 0, 20, 28, Bonus.WARLOCK), new Set("cogwright", MEDIUM, 1, 0, 10, 28, Bonus.ARTIFICER),
            new Set("outfit_kimono", LIGHT, 1, 0, 20, 25, Bonus.KIMONO), new Set("outfit_knight", HEAVY, 2, 0, 15, 33, Bonus.KNIGHT), new Set("outfit_noble_coat", LIGHT, 1, 0, 20, 25, Bonus.NOBLE),
            new Set("outfit_mage_robe", LIGHT, 1, 0, 20, 25, Bonus.MAGE_ROBE), new Set("outfit_rogue", LIGHT, 1, 0, 20, 25, Bonus.ROGUE), new Set("outfit_fighter", MEDIUM, 1, 0, 15, 28, Bonus.FIGHTER),
            new Set("outfit_paladin", HEAVY, 2, 0, 15, 33, Bonus.PALADIN), new Set("outfit_assassin", LIGHT, 1, 0, 20, 25, Bonus.ASSASSIN), new Set("outfit_berserker", MEDIUM, 1, 0, 15, 28, Bonus.BERSERKER),
            new Set("outfit_wizard", LIGHT, 1, 0, 25, 25, Bonus.MAGE), new Set("outfit_samurai", HEAVY, 2, 0, 15, 33, Bonus.SAMURAI), new Set("outfit_druid", LIGHT, 1, 0, 25, 25, Bonus.DRUID),
            new Set("outfit_archer", LIGHT, 1, 0, 20, 25, Bonus.ARCHER), new Set("outfit_ranger", LIGHT, 1, 0, 20, 25, Bonus.RANGER), new Set("outfit_warrior", HEAVY, 2, 0, 10, 33, Bonus.WARRIOR),
            new Set("outfit_sorcerer", LIGHT, 1, 0, 25, 25, Bonus.SORCERER), new Set("outfit_ninja", LIGHT, 1, 0, 20, 25, Bonus.NINJA), new Set("outfit_thief", LIGHT, 1, 0, 20, 25, Bonus.THIEF),
            new Set("outfit_rune_sorcerer", LIGHT, 1, 0, 20, 25, Bonus.RUNE), new Set("outfit_swarm_sorcerer", LIGHT, 1, 0, 20, 25, Bonus.SWARM), new Set("outfit_ember_sorcerer", LIGHT, 1, 0, 20, 25, Bonus.EMBER),
            new Set("outfit_storm_sorcerer", LIGHT, 1, 0, 20, 25, Bonus.STORM), new Set("outfit_star_sorcerer", LIGHT, 1, 0, 20, 25, Bonus.STAR), new Set("outfit_hex_sorcerer", LIGHT, 1, 0, 20, 25, Bonus.HEX),
            new Set("outfit_cleric", MEDIUM, 1, 0, 25, 28, Bonus.CLERIC), new Set("outfit_monk", MEDIUM, 1, 0, 15, 28, Bonus.MONK), new Set("outfit_bard", LIGHT, 1, 0, 20, 25, Bonus.BARD),
            new Set("outfit_necromancer", LIGHT, 1, 0, 25, 25, Bonus.NECROMANCER), new Set("outfit_warlock", MEDIUM, 1, 0, 20, 28, Bonus.WARLOCK), new Set("outfit_artificer", MEDIUM, 1, 0, 10, 28, Bonus.ARTIFICER));

    /** The oldest set with a bonus; its words ({@code tooltip.anime_multiverse.class_armour.<id>}) are the bonus's. */
    public static Set first(Bonus b) { return SETS.stream().filter(s -> s.bonus() == b).findFirst().orElseThrow(); }

    /** How much of the bonus so many pieces give: nothing under two, the smaller version up to three, all of it with four. */
    public static double share(int pieces, double small) { return pieces >= 4 ? 1 : pieces >= 2 ? small : 0; }

    /** The berserker's part of the bonus by health left: none at full health, all of it at a tenth or less. */
    public static double rage(double health) { return Math.clamp((1 - health) / 0.9, 0, 1); }

    /** The blow number that counts, given the last one: starts again after three seconds or on another target. */
    public static int blow(int last, long ticksSince, boolean sameTarget) { return ticksSince <= 60 && sameTarget ? last % 3 + 1 : 1; }

    /** Is someone standing at (dx, dz) from a target that faces {@code yaw} in the third of the circle behind it? */
    public static boolean behind(double dx, double dz, float yaw) {
        double far = Math.sqrt(dx * dx + dz * dz), r = Math.toRadians(yaw);
        return far > 1e-4 && (-Math.sin(r) * dx + Math.cos(r) * dz) / far < -0.5;
    }
}
