package com.newuniverse.nusmp.gachaarmour;

import com.newuniverse.nusmp.classarmour.ClassArmourRules.Bonus;

import java.util.ArrayList;
import java.util.List;

/**
 * 7.82.0: what every Gacha follower wears, as armour for players. Seven sets were in the mod before (their own names and numbers); the others are "follower_" + the card. Set bonuses are those of the class armours, one for SR to
 * SSSR and two for UR and SUR (table: docs/owner/armour_plan.md). Pure: common to both sides and to the tests. The files are made by tools/armour/followers/bake.py.
 */
public final class FollowerArmourRules {
    private FollowerArmourRules() {}

    /** The trust level (FollowerTrustRules) at which a follower hands over a piece: helmet Close, chest Bonded, leggings Friend, boots Acquaintance. */
    public static final int[] TRUST = {3, 4, 2, 1};

    /** @param weight L cloth, M between, H plate */
    public record Worn(String card, String set, String rank, char weight, List<Bonus> bonuses) {
        public boolean isNew() { return set.startsWith("follower_"); }
    }

    private static final String[][] TABLE = {
            {"SR", "hearthguard H KNIGHT", "thornbow L ARCHER", "dusk_acolyte L CLERIC", "ironvine M SWARM", "sparkwright M ARTIFICER", "mistwalker L RANGER", "moonblade M SAMURAI", "stonehide H WARRIOR"},
            {"SSR", "aurora_maid L BARD", "cinder_sage L MAGE", "gale_lancer L NINJA", "emberwing_knight H EMBER", "frostweaver L RUNE", "sunpetal_cleric L CLERIC", "ravenshot L ROGUE", "granite_warden H WARRIOR",
                    "tempest_dancer L FIGHTER", "runebound_scholar L MAGE_ROBE"},
            {"SSSR", "void_fletcher L ARCHER", "war_doll H PALADIN", "clockwork H ARTIFICER", "abyss_harpooner M THIEF", "stormcaller_regent L STORM", "phoenix_vestal L EMBER", "obsidian_juggernaut H WARLOCK",
                    "shadow_ronin M KIMONO", "starforge_artificer M NOBLE"},
            {"UR", "dawnbreaker H PALADIN KNIGHT", "ember_archmage=cinder_regalia L EMBER SORCERER", "winterfang=frost_hunter M RANGER HEX", "dragonbane_templar H WARRIOR RUNE", "tempest_archon L STORM MAGE",
                    "verdant_oracle L DRUID CLERIC", "nightfall_huntress L ASSASSIN ARCHER", "titan_of_ash H WARRIOR BERSERKER", "celestial_lancer M FIGHTER NINJA"},
            {"SUR", "crimson_sovereign=crimson_king M SAMURAI NECROMANCER", "eclipse_queen L STAR HEX", "fenrir=fenrir_bindings M BERSERKER ROGUE", "grace_of_the_first_dawn L CLERIC PALADIN", "heavenpiercer M ARCHER KIMONO",
                    "hollow_star=starweaver_vestments L STAR MAGE", "last_bulwark=bastion_plate H KNIGHT WARRIOR", "primordial_dragon H SORCERER RUNE", "veil_empress=imperial_veil L NINJA ASSASSIN", "world_tree_guardian H DRUID WARRIOR"}};

    public static final List<Worn> ALL = read();

    private static List<Worn> read() {
        List<Worn> all = new ArrayList<>();
        for (String[] rank : TABLE) for (int i = 1; i < rank.length; i++) {
            String[] w = rank[i].split(" "), id = w[0].split("=");
            List<Bonus> bonuses = new ArrayList<>();
            for (int k = 2; k < w.length; k++) bonuses.add(Bonus.valueOf(w[k]));
            all.add(new Worn(id[0], id.length > 1 ? id[1] : "follower_" + id[0], rank[0], w[1].charAt(0), List.copyOf(bonuses)));
        }
        return List.copyOf(all);
    }

    /** What a card's armour is, or null (class armours, cards without one). */
    public static Worn of(String card) {
        for (Worn w : ALL) if (w.card().equals(card)) return w;
        return null;
    }

    /** Armour points (helmet..boots) of the new sets: SR and SSR as the class armours, UR and SUR as the seven sets of before. */
    static int[] points(Worn w) {
        return switch (w.rank() + w.weight()) {
            case "SRL", "SSRL" -> new int[]{2, 6, 5, 2};
            case "SRM", "SSRM" -> new int[]{2, 7, 5, 3};
            case "SSSRL", "URL" -> new int[]{3, 7, 5, 2};
            case "SSSRM", "SURL" -> new int[]{3, 7, 6, 3};
            case "URH" -> new int[]{3, 8, 7, 3};
            case "SURH" -> new int[]{4, 8, 7, 3};
            default -> new int[]{3, 8, 6, 3};
        };
    }

    static float toughness(Worn w) {
        float light = switch (w.rank()) { case "SR", "SSR" -> 1f; case "SUR" -> 2.5f; default -> 2f; };
        return w.weight() == 'H' ? light + 1f - (w.rank().equals("SSSR") ? 0.5f : 0f) : w.weight() == 'M' && w.rank().endsWith("UR") ? light + 0.5f : light;
    }

    static float knockback(Worn w) { return w.weight() == 'H' ? w.rank().equals("SUR") ? 0.1f : w.rank().equals("UR") ? 0.05f : 0f : 0f; }

    static int enchant(Worn w) { return (w.weight() == 'L' ? 20 : w.weight() == 'M' ? 18 : 15) + (w.rank().endsWith("UR") ? 5 : 0); }

    /** Times the vanilla durability of the slot. */
    static int durability(Worn w) { return switch (w.rank()) { case "SR" -> 25; case "SSR" -> 28; case "SSSR" -> 33; default -> 38; }; }

    static boolean netherite(Worn w) { return w.rank().endsWith("UR"); }
}
