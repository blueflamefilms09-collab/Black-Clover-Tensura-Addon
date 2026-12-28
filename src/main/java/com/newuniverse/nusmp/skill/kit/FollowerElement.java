package com.newuniverse.nusmp.skill.kit;

import java.util.Map;

/**
 * What a follower's magic is made of (owner: "make sure they actually do the damage types they should have"): the element of its card, and of the single moves that are something else. Tensura's resistances and
 * weaknesses then answer to it. Pure table; {@code KitEngine} turns it into Tensura's damage type. SERVER {@code followerElements=false} = plain magic and blows, as before.
 */
public enum FollowerElement {
    MAGIC, FIRE, ICE, WIND, EARTH, LIGHTNING, LIGHT, DARKNESS, SPACE, GRAVITY, BLOOD, WATER;

    private static final Map<String, FollowerElement> CARD = Map.ofEntries(
            Map.entry("stonehide", EARTH), Map.entry("moonblade", LIGHT), Map.entry("cinder_sage", FIRE), Map.entry("gale_lancer", WIND), Map.entry("aurora_maid", LIGHT), Map.entry("void_fletcher", SPACE),
            Map.entry("war_doll", LIGHT), Map.entry("clockwork", MAGIC), Map.entry("dawnbreaker", LIGHT), Map.entry("ember_archmage", FIRE), Map.entry("winterfang", ICE), Map.entry("hollow_star", SPACE),
            Map.entry("last_bulwark", EARTH), Map.entry("crimson_sovereign", BLOOD), Map.entry("veil_empress", LIGHT), Map.entry("fenrir", ICE), Map.entry("world_tree_guardian", EARTH), Map.entry("eclipse_queen", DARKNESS),
            Map.entry("heavenpiercer", LIGHT), Map.entry("primordial_dragon", FIRE), Map.entry("grace_of_the_first_dawn", LIGHT),
            Map.entry("hearthguard", FIRE), Map.entry("thornbow", EARTH), Map.entry("dusk_acolyte", LIGHT), Map.entry("ironvine", EARTH), Map.entry("sparkwright", LIGHTNING), Map.entry("mistwalker", WATER),
            Map.entry("emberwing_knight", FIRE), Map.entry("frostweaver", ICE), Map.entry("sunpetal_cleric", LIGHT), Map.entry("ravenshot", DARKNESS), Map.entry("granite_warden", EARTH), Map.entry("tempest_dancer", WIND), Map.entry("runebound_scholar", MAGIC),
            Map.entry("abyss_harpooner", WATER), Map.entry("stormcaller_regent", LIGHTNING), Map.entry("phoenix_vestal", FIRE), Map.entry("obsidian_juggernaut", FIRE), Map.entry("shadow_ronin", DARKNESS), Map.entry("starforge_artificer", FIRE),
            Map.entry("dragonbane_templar", FIRE), Map.entry("tempest_archon", WIND), Map.entry("verdant_oracle", EARTH), Map.entry("nightfall_huntress", DARKNESS), Map.entry("titan_of_ash", EARTH), Map.entry("celestial_lancer", LIGHT));
    private static final Map<String, FollowerElement> MOVE = Map.ofEntries(
            Map.entry("event_horizon", GRAVITY), Map.entry("hollow_black_hole", GRAVITY), Map.entry("hollow_gravity_mine", GRAVITY), Map.entry("hollow_hollow_sun_pull", GRAVITY), Map.entry("hollow_nova_collapse", GRAVITY),
            Map.entry("hollow_singularity_lance", GRAVITY), Map.entry("hollow_dark_corona", DARKNESS), Map.entry("hollow_eclipse", DARKNESS), Map.entry("bulwark_gate_of_judgement", LIGHT),
            Map.entry("bulwark_shadow_breaker", LIGHT), Map.entry("gleipnir_lightning_maw", LIGHTNING), Map.entry("gleipnir_ragnarok_bolts", LIGHTNING), Map.entry("gleipnir_storm_fang", LIGHTNING),
            Map.entry("gleipnir_world_ending_howl", LIGHTNING),
            Map.entry("wtree_ring_of_winter", ICE),
            Map.entry("totality_corona_lash", FIRE), Map.entry("totality_sunspot_bloom", FIRE), Map.entry("totality_path_of_totality", LIGHT),
            Map.entry("totality_crownlight_sentence", LIGHT), Map.entry("totality_diamond_ring", LIGHT),
            Map.entry("heavenpiercer_updraft_vault", WIND), Map.entry("heavenpiercer_moulting_gale", WIND),
            Map.entry("heavenpiercer_sun_in_the_claws", FIRE), Map.entry("heavenpiercer_thousand_quill_dawn", FIRE),
            Map.entry("primordial_wingclap", WIND), Map.entry("primordial_tail_reaper", EARTH), Map.entry("primordial_jaw_snare", LIGHT), Map.entry("primordial_moonfall_bite", EARTH),
            Map.entry("primordial_shard_flock", LIGHT), Map.entry("primordial_tidal_grip", GRAVITY), Map.entry("primordial_pearl_fang", LIGHT), Map.entry("primordial_dead_crowns", EARTH),
            Map.entry("firstdawn_ribbon_glide", WIND), Map.entry("firstdawn_undertow_of_roots", EARTH),
            Map.entry("hearthguard_brick_by_brick", EARTH), Map.entry("dusk_long_shadow", DARKNESS), Map.entry("ironvine_riposte", MAGIC), Map.entry("ironvine_garden_shears", MAGIC), Map.entry("ironvine_wreath_of_blades", MAGIC),
            Map.entry("stormcaller_the_weathercock_turns", WIND), Map.entry("juggernaut_seven_black_pillars", EARTH), Map.entry("artificer_the_bull_steps_down", SPACE), Map.entry("artificer_pour_the_night", SPACE), Map.entry("artificer_pocket_observatory", LIGHT),
            Map.entry("templar_trap_for_something_bigger", MAGIC), Map.entry("templar_along_the_backbone", EARTH), Map.entry("templar_every_scale_they_ever_took", MAGIC),
            Map.entry("archon_one_column_then_the_next", EARTH), Map.entry("archon_it_rains_upwards", WATER), Map.entry("archon_storm_kept_in_jars", LIGHTNING), Map.entry("archon_old_north_wind", ICE),
            Map.entry("oracle_the_owl_already_knows", LIGHT), Map.entry("huntress_moon_in_the_well", LIGHT), Map.entry("huntress_the_moon_swings_low", LIGHT), Map.entry("lancer_the_chandelier_comes_down", FIRE));

    public static FollowerElement of(String card) { return CARD.getOrDefault(card, MAGIC); }

    /** The element of one move of a card. */
    public static FollowerElement of(String card, String move) { return MOVE.getOrDefault(move, of(card)); }

    /** The same when only the move is known (a player who casts a gifted skill). */
    public static FollowerElement ofMove(String move) { FollowerElement e = MOVE.get(move); return e != null ? e : HOLDER.getOrDefault(move, MAGIC); }

    private static final Map<String, FollowerElement> HOLDER = new java.util.HashMap<>();
    static { for (KitSpec.Kit k : KitCatalog.ALL) for (KitSpec.Active a : k.allActives()) HOLDER.put(a.id(), of(k.card())); }

    static java.util.Set<String> cards() { return CARD.keySet(); }
    static java.util.Set<String> moves() { return MOVE.keySet(); }
}
