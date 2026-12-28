# Admin skill testing (6.28.0, standing owner rule)

Every skill, past, present and future, can be tested and bug-reproduced by operators. Nothing per skill is needed: the tools read the skill registry.

- `/skilltest list [filter]`, `grant <player> <id>`, `grant_all <player> [filter]` (cap 300), `revoke`, `cooldowns <player>`, `refill <player>`, `mastery <player> <id> <n|max>`, `check <player> <id>` (permission 2, server side).
- Game rule `animeMultiverseAdminSkillTest` (default false): operators get cooldowns cleared and magicule refilled once a second.
- Self-test `skill.admin`: every registered skill of the mod can be looked up by its typed id and makes a default instance.
- Rule for new work: a new skill needs no admin code; only keep it registered in `NUSkills` (or the registry) and the self-test proves it is testable.
- Cost: one command per use; the rule is one pass over an operator's skills (<= 400) per second per operator.

## Follower kit skills (lane KIT-A, docs/gacha/follower_kits.md)
Registered like any skill, so `/skilltest` and `animeMultiverseAdminSkillTest` cover them with no code. Ids (Extra / Unique / Ultimate), grant with `/skilltest grant <player> <id>` or `/tensura edit <player> ability grant anime_multiverse:<id>`:
- Stonehide Brute: `monolith_stance`, `canyon_heart`
- Moonblade Dancer: `eclipse_step`, `phase_dancer`
- Cinder Sage: `smoulder_ward`, `hearth_keeper` (passive), `kindled_wisdom`
- Gale Lancer: `gust_thrust`, `featherfall_coat` (passive), `zephyr_lance`
- Aurora Maid: `silver_tray_draught`, `lanterns_glow` (passive), `aurora_hospitality`
- Void Fletcher: `dark_star_arrow`, `far_seeing_eye` (passive), `starlit_quiver`, `eternal_constellation` (ultimate)
- War-Doll Seraph: `halo_blade_orbit`, `wing_lattice` (passive), `seraphic_arsenal`, `seraph_protocol` (ultimate)
- Clockwork Golem: `clockface_bulwark`, `scalding_steam` (passive), `gearwork_fortress`, `clocktower_sovereign` (ultimate)
Server kill switch `kitEnabled`; scales `kitCostScale`, `kitDamageScale`, `kitDrain`, `kitBaseDamage`. Self-test `skill.kit` (registration, classes, toggles, wheels, gift ids). Follower side: a summoned follower learns its kit and toggles the passives on at once; `/skilltest check <player> <id>` reads the player's copy only.

## Follower kit skills, ultra-rare cards (lane KIT-B, docs/gacha/kits/)
Same registry path as the lines above: `/skilltest grant <player> <id>` or `/tensura edit <player> ability grant anime_multiverse:<id>`. Ids (Extra / Unique / Ultimate):
- Dawnbreaker Knight: `dawn_daybreak_cleave`, `dawn_aegis_of_morning`, `dawn_wingbeat_charge`, `dawn_oath_of_first_light`, `dawn_dawnlight_judgement` (ultimate)
- Archmage of Embers: `ember_phoenix_dart`, `ember_cinder_ward`, `ember_crown_flare`, `ember_phoenix_covenant`, `ember_rise_of_the_great_phoenix` (ultimate)
- Winterfang: `winter_fang_rend`, `winter_hoarfrost_leap`, `winter_howl_of_the_white`, `winter_pack_alpha`, `winter_fimbulwinter_maw` (ultimate)
Gifts: first extra at Close, unique + second extra at Bonded, ultimate + third extra at Sworn. Self-test `skill.kit` already covers them (it walks the whole catalog).
Super-ultra-rare cards (lane KIT-B; Extra / Unique / Ultimate, same commands):
- Sovereign of Hollow Stars: `hollow_dead_star_bolt`, `hollow_constellation_snare`, `hollow_orbit_ring_ward`, `hollow_void_step`, `hollow_cosmos`, `hollow_sovereign_of_stars`, `hollow_collapse_of_the_hollow_sun` and `hollow_the_cracked_galaxy` (ultimates)
- The Last Bulwark: `bulwark_gate_slam`, `bulwark_bannerfall`, `bulwark_sigil_wall`, `bulwark_rubble_quake`, `bulwark_unbroken_gate`, `bulwark_siege_warden`, `bulwark_wall_that_does_not_fall`, `bulwark_holding_the_tide` (ultimates)
- Crimson Sovereign: `sovereign_crimson_edge`, `sovereign_blade_crown`, `sovereign_bloody_decree`, `sovereign_sanguine_stride`, `sovereign_throne_of_swords`, `sovereign_crimson_blood_oath`, `sovereign_ten_thousand_swords_crown`, `sovereign_final_decree` (ultimates)
- Veil-Dancer Empress: `veil_petal_shot`, `veil_pearl_mirror`, `veil_veil_step`, `veil_rosebloom_heal`, `veil_mirror_lake_court`, `veil_empress_of_petals`, `veil_ten_thousand_petal_arrows`, `veil_moonlit_empress` (ultimates)
- Fenrir: `gleipnir_chain_lash`, `gleipnir_rending_pounce`, `gleipnir_frost_howl`, `gleipnir_storm_fang`, `gleipnir_chain_breakers_rage`, `gleipnir_wolf_of_final_winter`, `gleipnir_gleipnir_breaks`, `gleipnir_ragnarok_howl` (ultimates)
- World Tree Guardian: `wtree_elderroot_fist`, `wtree_rootbound_hold`, `wtree_moss_mantle`, `wtree_saplings_gift`, `wtree_thousandfold_rings`, `wtree_keeper_of_the_canopy`, `wtree_oath_of_the_world_tree` (ultimate), `wtree_the_river_through_all_years` (ultimate)
- Eclipse Queen: `totality_falling_phase`, `totality_shadow_dial`, `totality_sliver_shield`, `totality_between_two_lights`, `totality_court_of_the_black_sun`, `totality_keeper_of_the_phases`, `totality_hidden_sun_reign` (ultimate), `totality_the_light_returns` (ultimate)
- Heavenpiercer: `heavenpiercer_white_shaft`, `heavenpiercer_covey_of_quills`, `heavenpiercer_updraft_vault`, `heavenpiercer_pinion_screen`, `heavenpiercer_high_air`, `heavenpiercer_unbroken_string`, `heavenpiercer_breach` (ultimate), `heavenpiercer_sun_eagle` (ultimate)
- Primordial Dragon: `primordial_hoard_cleave`, `primordial_wingclap`, `primordial_low_flight`, `primordial_shed_hide`, `primordial_elder_hide`, `primordial_moonbreaker`, `primordial_first_fire` (ultimate), `primordial_before_all_crowns` (ultimate)
- Grace Of The First Dawn: `firstdawn_dewdrop_mending`, `firstdawn_sepal_shelter`, `firstdawn_ribbon_glide`, `firstdawn_glass_petal_fan`, `firstdawn_garden_before_sunrise`, `firstdawn_hands_that_carry_the_morning`, `firstdawn_every_wound_before_sunrise` (ultimate), `firstdawn_no_night_without_morning` (ultimate)
The six newer SR cards (Extra / Unique, same commands; every effect alone: `/multiverse gacha effect <move>`):
- Hearthguard Squire: `hearthguard_open_grate`, `hearthguard_keeper_of_the_hearth`
- Thornbow Scout: `thornbow_briar_shot`, `thornbow_walker_of_the_hedge`
- Dusk Acolyte: `dusk_moth_light`, `dusk_last_light_of_evening`
- Ironvine Duelist: `ironvine_riposte`, `ironvine_the_iron_garden`
- Sparkwright Apprentice: `sparkwright_test_discharge`, `sparkwright_unlicensed_genius`
- Mistwalker Ranger: `mistwalker_rain_bolt`, `mistwalker_where_the_fog_goes`
Gifts at Sworn for SUR: the second unique, both ultimates and extras three and four (decision G-1).

The seven newer SSR cards (Extra / passive Extra / Unique, same commands; every effect alone: `/multiverse gacha effect <move>`; the Tempest Dancer's ids start with `fandance_`):
- Emberwing Knight: `emberwing_trimmed_wick`, `emberwing_soft_landing`, `emberwing_wings_that_burn_down`
- Frostweaver: `frostweaver_running_stitch`, `frostweaver_first_snow_fur`, `frostweaver_the_patient_loom`
- Sunpetal Cleric: `sunpetal_golden_pour`, `sunpetal_sunny_side`, `sunpetal_where_the_sun_leans`
- Ravenshot: `ravenshot_black_quill`, `ravenshot_night_plumage`, `ravenshot_two_omens`
- Granite Warden: `granite_quarry_blow`, `granite_mountains_weight`, `granite_old_as_the_mountain`
- Tempest Dancer: `fandance_opening_bow`, `fandance_hem_in_the_wind`, `fandance_dance_of_nine_winds`
- Runebound Scholar: `runebound_underline`, `runebound_reading_glass`, `runebound_book_that_reads_back`
