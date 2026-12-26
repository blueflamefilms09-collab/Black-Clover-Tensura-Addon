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
Gifts at Sworn for SUR: the second unique, both ultimates and extras three and four (decision G-1).
