package com.newuniverse.nusmp.client.hub;

import com.newuniverse.nusmp.skill.PartyTable;

import java.util.Set;

/**
 * Why: which anime a learned skill is from, for the Skills page (owner: only what the player knows, grouped by the anime). Pure: the registry namespace, the path and the class name of the skill are enough.
 * A skill nothing here knows lands in {@link #OTHER}; a new skill family is one more line.
 */
public final class SkillSeries {
    private SkillSeries() {}

    /** In the order the page shows them; Black Clover first, Tensura last but one (its long list of resistances would push the rest off the page). */
    public enum Series {
        BLACK_CLOVER("Black Clover", 0x7CF0B0), DANMACHI("DM", 0xE8C468), DRAGON_BALL("DB", 0xFF9F6A), NARUTO("Naruto", 0xFF8A50), HELL_MODE("Hell Mode", 0x9A7CFF),
        FIRE_FORCE("Fire Force", 0xFF6A5A), BLEACH("Bleach", 0xC0C8D8), HUNTER("Hunter x Hunter", 0x8FE070), FATE("Fate", 0xFFD870), MEDAKA("Medaka Box", 0xD080E0), SWORD("Reincarnated as a Sword", 0x8FD0FF),
        GLUTTONY("Berserk of Gluttony", 0xC05060), MAGI("Magi", 0xE0B050), BEAST_WILL("Beast Will", 0xB0A080), GACHA("Gacha followers", 0xF090C0), TENSURA("Tensura", 0x5CD8FF), OTHER("Multiverse", 0xB39CF0);

        public final String label;
        public final int rgb;

        Series(String label, int rgb) { this.label = label; this.rgb = rgb; }
    }

    public static final Series OTHER = Series.OTHER;

    private static final Set<String> CLOVER = Set.of("grimoire_magic", "anti_magic_spirit_lord", "wizard_king", "spirit_lord", "devil_magic", "devil_bond", "devil_awakening");
    private static final Set<String> DANMACHI = Set.of("firebolt", "argonaut", "heros_argonaut", "liaris_freese", "airiel", "hestia", "freya", "hephaestus", "loki", "wynn_fimbulvetr", "rea_laevateinn", "arcs_ray",
            "futsunomitama", "uchide_no_kozuchi", "hati");
    private static final Set<String> HELL_MODE = Set.of("summoner", "lord_of_summons", "hawk_eye", "spirit_card");
    private static final Set<String> FIRE_FORCE = Set.of("hell_walker", "hell_conqueror", "devils_footprints", "adolla_burst");

    public static Series of(String namespace, String path, String type) {
        if (type.startsWith("Grimoire")) return Series.BLACK_CLOVER;
        if (!"anime_multiverse".equals(namespace)) return namespace.startsWith("tensura") || namespace.startsWith("tr") ? Series.TENSURA : OTHER;
        switch (type) {
            case "DbSkill", "SaiyanProdigySkill", "KiSkill" -> { return Series.DRAGON_BALL; }
            case "BeastSkill" -> { return Series.BEAST_WILL; }
            case "KitExtraSkill", "KitUniqueSkill" -> { return Series.GACHA; }
            case "SinWeaponSkill", "LordOfGluttonousGreedSkill" -> { return Series.GLUTTONY; }
            case "SharinganSkill", "MangekyoSkill", "KamuiSkill" -> { return Series.NARUTO; }
            case "NenSkill" -> { return Series.HUNTER; }
            case "GateOfBabylonSkill" -> { return Series.FATE; }
            case "TheAlmightySkill", "TheVisionarySkill" -> { return Series.BLEACH; }
            case "BookMakerSkill", "AllFictionSkill" -> { return Series.MEDAKA; }
            case "ShishouUltimateSkill", "ShinsoSystemSkill", "SystemLadySkill" -> { return Series.SWORD; }
            case "SandalphonSkill", "IsrafilSkill", "JibrilSkill", "SolomonSkill", "HerculesSkill" -> { return Series.TENSURA; }
            default -> { }
        }
        if (CLOVER.contains(path) || path.startsWith("grimoire_") || path.startsWith("page_")) return Series.BLACK_CLOVER;
        if (DANMACHI.contains(path)) return Series.DANMACHI;
        if (HELL_MODE.contains(path) || PartyTable.byId(path) != null) return Series.HELL_MODE;
        if (FIRE_FORCE.contains(path)) return Series.FIRE_FORCE;
        if (path.startsWith("ws_")) return "ws_beast_will".equals(path) ? Series.BEAST_WILL : Series.MAGI;           // the vassal weapons and the Djinn Equip
        return OTHER;
    }
}
