package com.newuniverse.nusmp.saiyan;

import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;

/**
 * The Saiyan race tree the owner approved (docs/owner/handoff/dragonball_race_tree.md). Pure: no game type, unit-tested. Every node is a real Tensura race with id {@code anime_multiverse:<id>};
 * {@code saiyan} is the race that existed before. Deeds are counters in the CURRENT race's tag (each step starts from 0), counted by {@link SaiyanDeeds}.
 */
public final class SaiyanTree {
    private SaiyanTree() {}

    /** A deed: the counter (or check) that fills it and how many are asked. */
    public enum Deed {
        STRONG("nusmp_sy_strong", "Strong foes beaten: %s / %s"),
        RAGE("nusmp_sy_rage", "Rage (a companion falls, or you nearly die): %s / %s"),
        SSJ3("nusmp_sy_ssj3", "Super Saiyan 3 mastered: %s / %s"),
        LONG("nusmp_sy_long", "Long fights won against strong foes: %s / %s"),
        RITUAL("nusmp_sy_near", "The God ritual, or edge-of-death survivals: %s / %s"),
        CLEAN("nusmp_sy_clean", "Strong foes beaten without being touched: %s / %s"),
        EGO("nusmp_sy_ego", "Strong foes beaten while badly hurt: %s / %s"),
        FRIEND("nusmp_sy_friend", "Friends protected: %s / %s"),
        NEAR("nusmp_sy_near", "Edge-of-death survivals: %s / %s");

        public final String tag, text;

        Deed(String tag, String text) { this.tag = tag; this.text = text; }

        public String lang() { return "anime_multiverse.saiyan.need." + name().toLowerCase(java.util.Locale.ROOT); }
    }

    /** One step. {@code parent} is "" for the Saiyan and "human" for the Half-Saiyan's way in; {@code awaken} = True Hero or True Demon Lord. */
    public record Node(String id, String name, String parent, double health, double attack, double aura, double ep, boolean awaken, Deed deed, int need) {
        public int tier() { return ep >= 2_000_000 ? 5 : ep >= 300_000 ? 4 : ep >= 200_000 ? 3 : ep >= 60_000 ? 2 : 1; }
    }

    private static Node n(String id, String name, String parent, double hp, double atk, double aura, double ep, boolean awaken, Deed deed, int need) {
        return new Node(id, name, parent, hp, atk, aura, ep, awaken, deed, need);
    }

    /** A new node is appended at the END only (the config and the races follow this order). The Saiyan's EP and deeds are SaiyanBlood's. */
    public static final List<Node> ALL = List.of(
            n("saiyan", "Saiyan", "", 60, 1.5, 1_300, 20_000, false, null, 0),
            n("elite_saiyan", "Elite Saiyan", "saiyan", 150, 3, 40_000, 60_000, false, Deed.STRONG, 5),
            n("super_saiyan_blood", "Super Saiyan Blood", "elite_saiyan", 360, 4, 150_000, 200_000, false, Deed.RAGE, 3),
            n("primal_saiyan", "Primal Saiyan", "super_saiyan_blood", 700, 5.5, 450_000, 450_000, false, Deed.SSJ3, 1),
            n("legendary_saiyan", "Legendary Saiyan", "super_saiyan_blood", 750, 6, 450_000, 450_000, false, Deed.LONG, 3),
            n("divine_saiyan", "Divine Saiyan", "super_saiyan_blood", 700, 5.5, 450_000, 450_000, false, Deed.RITUAL, 6),
            n("primal_king", "Primal King", "primal_saiyan", 1300, 8, 1_200_000, 2_000_000, true, null, 0),
            n("true_legendary", "True Legendary", "legendary_saiyan", 1400, 8, 1_200_000, 2_000_000, true, null, 0),
            n("ultra_instinct_saiyan", "Ultra Instinct", "divine_saiyan", 1200, 8, 1_200_000, 2_000_000, true, Deed.CLEAN, 3),
            n("ultra_ego_saiyan", "Ultra Ego", "divine_saiyan", 1300, 8.5, 1_200_000, 2_000_000, true, Deed.EGO, 1),
            n("half_saiyan", "Half-Saiyan", "human", 50, 1, 1_200, 20_000, false, Deed.FRIEND, 3),
            n("hidden_potential_saiyan", "Hidden Potential", "half_saiyan", 400, 4.5, 250_000, 300_000, false, Deed.NEAR, 3),
            n("beast_saiyan", "Beast", "hidden_potential_saiyan", 1200, 9, 1_200_000, 2_000_000, true, Deed.RAGE, 3));

    /** The node of this id, or null. */
    public static Node of(String id) {
        for (Node n : ALL) if (n.id().equals(id)) return n;
        return null;
    }

    /** True for a full race id ({@code anime_multiverse:...}) of the tree. */
    public static boolean isSaiyanRace(String raceId) {
        return raceId != null && raceId.startsWith("anime_multiverse:") && of(raceId.substring("anime_multiverse:".length())) != null;
    }

    /** How a try to take the Saiyan blood (rare item, wish, command) ends. */
    public enum Entry { OK, ALREADY, NOT_HUMAN, FAILED }

    /** Whether the blood may be taken: {@code humansOnly} is only asked when the race link runs (without it the Saiyan is a flag on any race, as before). */
    public static Entry entry(boolean already, boolean humansOnly, boolean link, String race) {
        if (already) return Entry.ALREADY;
        return humansOnly && link && !"tensura:human".equals(race) ? Entry.NOT_HUMAN : Entry.OK;
    }

    /** The other steps of the same tier, where a wish can move {@code current}; empty before the branches (tier 4). */
    public static List<Node> paths(String current) {
        Node at = of(current);
        return at == null || at.tier() < 4 ? List.of() : ALL.stream().filter(n -> n.tier() == at.tier() && !n.id().equals(current)).toList();
    }

    /** The step of {@link #paths} whose name is in the sentence, or null. */
    public static Node switchTarget(String current, String text) {
        if (text == null) return null;
        String said = " " + words(text) + " ";
        for (Node n : paths(current)) if (said.contains(" " + words(n.name()) + " ") || said.contains(" " + words(n.id()) + " ")) return n;
        return null;
    }

    /** True for "make me a primal king": a sentence that asks to become something and ENDS with the name of a branched step ("make me a beast tamer" is not one). */
    public static boolean namesPath(String text) {
        String said = words(text == null ? "" : text);
        for (Node n : ALL) if (n.tier() >= 4 && said.matches("(.* )?(become|be|make me|into)( an?| the)? " + words(n.name()))) return true;
        return false;
    }

    private static String words(String s) { return s.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z]+", " ").trim(); }

    private static List<String> opens(String step) {
        return switch (step) {
            case "saiyan" -> List.of("kaioken", "false_super_saiyan");
            case "elite_saiyan" -> List.of("super_saiyan");
            case "super_saiyan_blood" -> List.of("super_saiyan_full_power", "super_saiyan_2", "super_saiyan_3");
            case "primal_saiyan" -> List.of("super_saiyan_4");
            case "primal_king" -> List.of("super_full_power_super_saiyan_4", "super_saiyan_4_limit_breaker");
            case "divine_saiyan" -> List.of("super_saiyan_god", "super_saiyan_blue", "perfected_super_saiyan_blue", "super_saiyan_blue_kaioken");
            case "ultra_instinct_saiyan" -> List.of("ultra_instinct_sign", "perfected_ultra_instinct", "true_ultra_instinct");
            case "half_saiyan" -> List.of("super_saiyan", "super_saiyan_2");
            case "legendary_saiyan" -> List.of("legendary_super_saiyan");
            case "true_legendary" -> List.of("legendary_super_saiyan_full_power");
            case "ultra_ego_saiyan" -> List.of("ultra_ego");
            case "hidden_potential_saiyan" -> List.of("ultimate_saiyan");
            case "beast_saiyan" -> List.of("beast");
            default -> List.of();
        };
    }

    /** The forms this step and the ones before it on its branch open; empty for an unknown step. */
    public static Set<String> forms(String id) {
        Set<String> out = new LinkedHashSet<>();
        for (Node n = of(id); n != null; n = of(n.parent())) out.addAll(opens(n.id()));
        return out;
    }

    /**
     * Whether a form becomes the Saiyan's. An empty {@code branch} (no tree step, or the setting off) is the old way: its requirements ({@code meets}). On a branch the step's forms come at once
     * and no others, except that a Son Goku Ultimate holder can still earn any form the old way.
     */
    public static boolean unlocks(Set<String> branch, String form, boolean goku, boolean meets) {
        return branch.contains(form) || (branch.isEmpty() || goku) && meets;
    }

    /** The tree step an old race stage turns into (old worlds); null when it stays where it is. */
    public static String carried(int oldStage) {
        return switch (oldStage) {
            case SaiyanRaceRules.PRIMAL -> "super_saiyan_blood";
            case SaiyanRaceRules.DIVINE -> "divine_saiyan";
            case SaiyanRaceRules.AUTONOMOUS -> "ultra_instinct_saiyan";
            default -> null;
        };
    }

    public static List<Node> next(String id) { return ALL.stream().filter(n -> n.parent().equals(id)).toList(); }
}
