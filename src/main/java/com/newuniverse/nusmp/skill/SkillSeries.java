package com.newuniverse.nusmp.skill;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Why (owner, 2026-12-27): one game rule for every single skill made the rule screen unusable. The skills are switched per series now, by a game rule a series, and one by one in the server setting
 * {@code skillSwitches.disabledSkills}. This is the table; a new skill gets its line here (SkillSeriesTest). Pure.
 */
public enum SkillSeries {
    BLACK_CLOVER("Black Clover", "anti_magic_spirit_lord wizard_king spirit_lord devil_magic devil_bond devil_awakening wave_lash pearl_ward tidecallers_dominion"),
    DRAGON_BALL("Dragon Ball", "ki saiyan_prodigy saiyan_ki_blast saiyan_ki_barrage saiyan_kamehameha saiyan_meteor_rush saiyan_dragon_fist saiyan_breaker saiyan_ki_sphere saiyan_god_bind saiyan_vanish "
            + "saiyan_counter saiyan_ki_barrier saiyan_rush saiyan_ki_wave sig_galick_gun sig_big_bang sig_final_flash sig_god_kamehameha sig_masenko sig_father_son sig_beast_cannon sig_eraser_cannon "
            + "sig_gigantic_meteor sig_silver_kamehameha sig_hakai"),
    NARUTO("Naruto", "sharingan mangekyo_sharingan kamui"),
    MY_HERO_ACADEMIA("My Hero Academia", "one_for_all one_for_all_plus_ultra last_embers half_cold_half_hot new_order themis"),
    DANMACHI("DanMachi", "firebolt argonaut liaris_freese airiel hestia freya hephaestus loki wynn_fimbulvetr rea_laevateinn arcs_ray futsunomitama uchide_no_kozuchi hati heros_argonaut"),
    HELL_MODE("Hell Mode", "summoner lord_of_summons limit_break sword_saint heavenly_rider_emperor full_might berserk_axe annihilation_emperor small_meteor great_mage magic_emperor drops_of_god saint "
            + "holy_emperor great_spirit_manifestation spirit_caller spirit_master arrow_of_light eagle_bow bow_emperor combine golem_pilot magic_rock_emperor hell_of_hunger curse_spirit_user onmyoji "
            + "mermaid_songstress song_princess song_emperor overlords_fierce_slash fish_world_king beast_god_fist"),
    TENSURA("Tensura", "sandalphon israfil jibril solomon hercules adaptability"),
    REINCARNATED_AS_A_SWORD("Reincarnated as a Sword", "shishou black_thunder_awakening cat_reflex predators_mark storm_charge shadow_prowl sovereigns_domain celestial_roar"),
    BERSERK_OF_GLUTTONY("Berserk of Gluttony", "lord_of_gluttonous_greed lord_of_slothful_weight lord_of_green_eyed_envy lord_of_empty_vanity lord_of_the_twin_rings seifort_holy_judgement"),
    GACHA("Unlimited Gacha", "unlimited_gacha unlimited_gacha_ultimate mana_sense_gacha"),
    SYSTEM("System and Avatars", "shinso_system system_lady creator_of_avatars god_of_avatars"),
    OTHER("Other", "hell_walker hawk_eye spirit_card unbreakable_will hell_conqueror immortal_will devils_footprints adolla_burst book_maker all_fiction the_almighty the_visionary nen gate_of_babylon "
            + "forge_lord forge_anvil silver_tongue mephisto client_under_contract");

    public final String title;
    public final List<String> skills;

    SkillSeries(String title, String skills) {
        this.title = title;
        this.skills = List.of(skills.split(" "));
    }

    private static final Map<String, SkillSeries> OF = new LinkedHashMap<>();
    static { for (SkillSeries s : values()) for (String k : s.skills) OF.put(k, s); }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    /** Does the skill have a line here? Grimoires, their pages, retired ids and instincts that only name a trait have none: no series rule touches them. */
    public static boolean known(String skill) { return OF.containsKey(skill); }

    /** The series of a skill; one that has no line yet counts as OTHER. */
    public static SkillSeries of(String skill) { return OF.getOrDefault(skill, OTHER); }

    /** "BLACK_CLOVER" -> "animeMultiverseSkillsBlackClover". */
    public String rule() {
        StringBuilder b = new StringBuilder("animeMultiverseSkills");
        for (String part : name().split("_")) b.append(part.charAt(0)).append(part.substring(1).toLowerCase(Locale.ROOT));
        return b.toString();
    }

    /** Is the skill, or its whole series, on the server's list? */
    public static boolean listed(Collection<? extends String> off, String skill) { return !off.isEmpty() && (off.contains(skill) || known(skill) && off.contains(of(skill).id())); }
}
