"""Bakes the approved follower effects (docs/owner/art/follower_rework/**, python shapes) into assets/anime_multiverse/follower_fx/<active>.fx.gz, read by vfx/client/follower/FollowerFxData.java.

  python3 -B tools/followers/bake_fx.py            all (needs numpy + pillow)      python3 -B tools/followers/bake_fx.py ribbon_lash   one
Every shape an effect draws is recorded at every tick and becomes a track of keys; the game slides between the keys. So the game shows the approved shapes themselves, not a rewrite of them. Keys a straight line
already gives are left out. Units: blocks, the caster at 0,0,0 looking along +z, its right hand at -x."""
import glob, gzip, importlib.util, io, math, os, struct, subprocess, sys
import numpy as np
sys.dont_write_bytecode = True
HERE = os.path.dirname(os.path.abspath(__file__)); ROOT = os.path.abspath(os.path.join(HERE, "..", "..")); ART = os.path.join(ROOT, "docs", "owner", "art", "follower_rework"); OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "anime_multiverse", "follower_fx")
sys.path.insert(0, os.path.join(ART, "_tool"))
import preview as P

DASH, NEAR, SHARE = 1, 2, 4                              # flags: the effect moves with its caster; its marks sit on allies, not on foes; its marks share the foes there are (a volley)
TURNS = 16                                               # the file also turns named groups of its follower's look
FOLLOW = DASH | 8                                        # moves with its caster and turns with the body
FACE, FACE2, PLATE, BOX, GEM, RING, EYE_RING, BALL, RIM, GLOW, LINE = range(11)
# active id: (file, target z the preview was drawn for, radius round the target that must not be stretched, flags). Target 0 = round the caster, nothing is moved
# v3/magic/solids/*: what stays solid of a move whose light is flowing magic now (vfx/client/follower/magic)
E = {
    "ribbon_lash": ("aurora_maid/fx_ribbon_lash.py", 11.2, 1.5, 0), "aurora_curtain": ("aurora_maid/fx_aurora_curtain.py", 0, 0, FOLLOW), "aurora_borealis_blessing": ("v3/magic/solids/borealis_blessing_solids.py", 0, 0, FOLLOW | NEAR),
    "burning_pages": ("cinder_sage/effects/burning_pages.py", 0, 0, SHARE), "pyre_of_the_last_library": ("v3/magic/solids/pyre_of_the_last_library_solids.py", 11, 99, 0), "smoulder_ward": ("cinder_sage/effects/smoulder_ward.py", 0, 0, FOLLOW),
    "clockface_bulwark": ("clockwork/source/clockface_bulwark.py", 0, 0, FOLLOW), "grand_chime": ("clockwork/source/grand_chime.py", 0, 0, 0), "mainspring_release": ("clockwork/source/mainspring_release.py", 7.2, 99, 0),
    "sovereign_court_of_blades": ("crimson_sovereign/effects/court_of_blades.py", 0, 0, 0), "sovereign_falling_decree": ("crimson_sovereign/effects/falling_decree.py", 0, 0, 0), "sovereign_gravewalk": ("crimson_sovereign/effects/gravewalk.py", 11, 2, 0),
    "sovereign_sword_rain": ("v3/magic/solids/sovereign_sword_rain_solids.py", 0, 99, 0),
    "dawn_aegis_of_morning": ("dawnbreaker/fx_aegis_of_morning.py", 0, 0, FOLLOW), "dawn_eternal_daybreak": ("v3/magic/solids/eternal_daybreak_solids.py", 0, 0, 0), "dawn_judgement_beam": ("v3/magic/solids/judgement_beam_solids.py", 0, 0, 0),
    "ember_caldera_throne": ("ember_archmage/effects/caldera_throne.py", 0, 0, 0), "ember_cinder_ward": ("ember_archmage/effects/cinder_ward.py", 0, 0, FOLLOW), "ember_great_phoenix_dive": ("ember_archmage/effects/great_phoenix_dive.py", 0, 0, 0),
    "gleipnir_hunt_leap": ("fenrir/effects/gleipnir_hunt_leap.py", 14, 3.5, 0), "gleipnir_ragnarok_hunt": ("fenrir/effects/gleipnir_ragnarok_hunt.py", 0, 0, 0), "gleipnir_spectral_lunge": ("fenrir/effects/gleipnir_spectral_lunge.py", 0, 0, 0),
    "cavalry_charge": ("gale_lancer/effects/cavalry_charge.py", 0, 0, DASH), "gale_spiral": ("gale_lancer/effects/gale_spiral.py", 0, 0, 0), "tempest_impale": ("gale_lancer/effects/tempest_impale.py", 5.2, 4, 0),
    "hollow_galaxy_rain": ("v3/magic/solids/galaxy_rain_solids.py", 15, 99, 0), "hollow_firmament": ("v3/magic/solids/hollow_firmament_solids.py", 0, 0, 0), "hollow_hollow_sun_pull": ("v3/magic/solids/hollow_sun_pull_solids.py", 15, 99, 0),
    "hollow_orbit_ring_ward": ("hollow_star/effects/orbit_ring_ward.py", 0, 0, FOLLOW),
    "bulwark_gate_of_judgement": ("last_bulwark/effects/gate_of_judgement.py", 0, 0, FOLLOW), "bulwark_sigil_shockwave": ("last_bulwark/effects/sigil_shockwave.py", 0, 0, 0), "bulwark_fortress_stands": ("last_bulwark/effects/the_fortress_stands.py", 0, 0, 0),
    "bulwark_tide_breaker": ("last_bulwark/effects/tide_breaker.py", 0, 0, 0),
    "eclipse_step": ("moonblade/fx_eclipse_step.py", 0, 0, 0), "lunar_eclipse": ("v3/magic/solids/lunar_eclipse_solids.py", 5.2, 99, 0), "moonlit_waltz": ("moonblade/fx_moonlit_waltz.py", 0, 0, FOLLOW),
    "avalanche_fall": ("stonehide/effects/avalanche_fall.py", 7.6, 99, 0), "fault_line": ("stonehide/effects/fault_line.py", 0, 0, 0), "monolith_stance": ("stonehide/effects/monolith_stance.py", 0, 0, FOLLOW),
    "veil_palace_garden": ("v3/magic/solids/veil_palace_garden_solids.py", 0, 0, 0), "veil_petal_arrow_rain": ("veil_empress/effects/petal_arrow_rain.py", 15, 12, 0), "veil_veil_of_light": ("veil_empress/effects/veil_of_light.py", 0, 0, FOLLOW | NEAR),
    "veil_veil_step": ("veil_empress/effects/veil_step.py", 0, 0, 0),
    "cosmic_barrage": ("void_fletcher/effects/cosmic_barrage.py", 0, 0, SHARE), "meteor_constellation": ("v3/magic/solids/meteor_constellation_solids.py", 12, 9, 0), "rift_step": ("v3/magic/solids/rift_step_solids.py", 0, 0, 0),
    "annihilation_glaive": ("war_doll/effects/annihilation_glaive.py", 0, 0, 0), "judgement_lance": ("war_doll/effects/judgement_lance.py", 0, 0, 0), "wing_dive": ("war_doll/effects/wing_dive.py", 0, 0, DASH),
    "wtree_the_tree_still_stands": ("world_tree_guardian/effects/the_tree_still_stands.py", 0, 0, 0), "totality_path_of_totality": ("eclipse_queen/effects/path_of_totality.py", 0, 0, 0), "heavenpiercer_breach_of_heaven": ("heavenpiercer/effects/breach_of_heaven.py", 0, 0, 0),
    "primordial_first_fire_breath": ("primordial_dragon/effects/the_first_fire.py", 0, 0, 0), "firstdawn_lotus_of_first_light": ("grace_of_the_first_dawn/effects/lotus_of_first_light.py", 0, 0, NEAR),
    "winter_hoarfrost_leap": ("winterfang/effects/hoarfrost_leap.py", 8, 4.5, 0), "winter_maw_bite": ("winterfang/effects/maw_bite.py", 10, 99, 0), "winter_white_hunt": ("v3/magic/solids/white_hunt_solids_v2.py", 0, 0, 0),
    # the six newer SR followers (KitRowsSr2)
    "hearthguard_open_grate": ("hearthguard/effects/open_grate.py", 0, 0, 0), "hearthguard_brick_by_brick": ("hearthguard/effects/brick_by_brick.py", 0, 0, 0), "hearthguard_coal_scuttle": ("hearthguard/effects/coal_scuttle.py", 8, 99, 0),
    "hearthguard_mind_the_door": ("hearthguard/effects/mind_the_door.py", 0, 0, DASH), "hearthguard_chimney_smoke": ("hearthguard/effects/chimney_smoke.py", 8, 99, 0), "hearthguard_red_poker": ("hearthguard/effects/red_poker.py", 0, 0, 0),
    "hearthguard_fireside_stand": ("hearthguard/effects/fireside_stand.py", 0, 0, NEAR),
    "thornbow_briar_shot": ("thornbow/effects/briar_shot.py", 0, 0, 0), "thornbow_three_wild_roses": ("thornbow/effects/three_wild_roses.py", 0, 0, SHARE), "thornbow_snare_root": ("thornbow/effects/snare_root.py", 8, 99, 0), "thornbow_hedge_gap": ("thornbow/effects/hedge_gap.py", 0, 0, DASH),
    "thornbow_thistledown": ("thornbow/effects/thistledown.py", 8, 99, 0), "thornbow_berry_poultice": ("thornbow/effects/berry_poultice.py", 0, 0, NEAR), "thornbow_bramble_volley": ("thornbow/effects/bramble_volley.py", 8, 99, 0),
    "dusk_moth_light": ("dusk_acolyte/effects/moth_light.py", 0, 0, NEAR), "dusk_shepherds_hook": ("dusk_acolyte/effects/shepherds_hook.py", 8, 99, 0), "dusk_nine_candles": ("dusk_acolyte/effects/nine_candles.py", 0, 0, 0), "dusk_long_shadow": ("dusk_acolyte/effects/long_shadow.py", 0, 0, 0),
    "dusk_lullaby": ("dusk_acolyte/effects/lullaby.py", 8, 99, 0), "dusk_stole_of_mercy": ("dusk_acolyte/effects/stole_of_mercy.py", 0, 0, FOLLOW), "dusk_lantern_of_dusk": ("dusk_acolyte/effects/lantern_of_dusk.py", 0, 0, NEAR),
    "ironvine_riposte": ("ironvine/effects/riposte.py", 0, 0, 0), "ironvine_basket_guard": ("ironvine/effects/basket_guard.py", 0, 0, FOLLOW), "ironvine_trellis_step": ("ironvine/effects/trellis_step.py", 0, 0, DASH), "ironvine_garden_shears": ("ironvine/effects/garden_shears.py", 0, 0, 0),
    "ironvine_creeping_runner": ("ironvine/effects/creeping_runner.py", 0, 0, SHARE), "ironvine_wreath_of_blades": ("ironvine/effects/wreath_of_blades.py", 0, 0, 0), "ironvine_iron_bloom": ("ironvine/effects/iron_bloom.py", 8, 99, 0),
    "sparkwright_test_discharge": ("sparkwright/effects/test_discharge.py", 0, 0, 0), "sparkwright_twin_coils": ("sparkwright/effects/twin_coils.py", 8, 99, 0), "sparkwright_magnet_trick": ("sparkwright/effects/magnet_trick.py", 8, 99, 0),
    "sparkwright_loose_screws": ("sparkwright/effects/loose_screws.py", 0, 0, SHARE), "sparkwright_short_circuit": ("sparkwright/effects/short_circuit.py", 0, 0, 0), "sparkwright_spring_boots": ("sparkwright/effects/spring_boots.py", 0, 0, DASH),
    "sparkwright_overcharged_orb": ("sparkwright/effects/overcharged_orb.py", 8, 99, 0),
    "mistwalker_rain_bolt": ("mistwalker/effects/rain_bolt.py", 0, 0, 0), "mistwalker_fog_bank": ("mistwalker/effects/fog_bank.py", 8, 99, 0), "mistwalker_curtain_of_rain": ("mistwalker/effects/curtain_of_rain.py", 0, 0, FOLLOW),
    "mistwalker_reed_step": ("mistwalker/effects/reed_step.py", 0, 0, DASH), "mistwalker_three_drops": ("mistwalker/effects/three_drops.py", 0, 0, SHARE), "mistwalker_heron_strike": ("mistwalker/effects/heron_strike.py", 8, 99, 0),
    "mistwalker_fogline_shot": ("mistwalker/effects/fogline_shot.py", 0, 0, 0),
    # the seven newer SSR followers (KitRowsSsr2)
    "emberwing_trimmed_wick": ("emberwing_knight/effects/trimmed_wick.py", 0, 0, 0),
    "emberwing_feather_fuses": ("emberwing_knight/effects/feather_fuses.py", 0, 0, SHARE),
    "emberwing_ember_wake": ("emberwing_knight/effects/ember_wake.py", 0, 0, DASH),
    "emberwing_flint_and_steel": ("emberwing_knight/effects/flint_and_steel.py", 0, 0, 0),
    "emberwing_lantern_of_wings": ("emberwing_knight/effects/lantern_of_wings.py", 0, 0, FOLLOW),
    "emberwing_thermal": ("emberwing_knight/effects/thermal.py", 0, 0, 0),
    "emberwing_falling_embers": ("emberwing_knight/effects/falling_embers.py", 8, 99, 0),
    "frostweaver_running_stitch": ("frostweaver/effects/running_stitch.py", 0, 0, 0),
    "frostweaver_snow_globe": ("frostweaver/effects/snow_globe.py", 8, 99, 0),
    "frostweaver_cross_stitch": ("frostweaver/effects/cross_stitch.py", 0, 0, SHARE),
    "frostweaver_frost_shawl": ("frostweaver/effects/frost_shawl.py", 0, 0, FOLLOW),
    "frostweaver_skaters_figure": ("frostweaver/effects/skaters_figure.py", 0, 0, DASH),
    "frostweaver_warp_and_weft": ("frostweaver/effects/warp_and_weft.py", 8, 99, 0),
    "frostweaver_winters_weave": ("frostweaver/effects/winters_weave.py", 8, 99, 0),
    "sunpetal_golden_pour": ("sunpetal_cleric/effects/golden_pour.py", 0, 0, NEAR),
    "sunpetal_seed_spitter": ("sunpetal_cleric/effects/seed_spitter.py", 0, 0, SHARE),
    "sunpetal_turning_heads": ("sunpetal_cleric/effects/turning_heads.py", 8, 99, 0),
    "sunpetal_bee_line": ("sunpetal_cleric/effects/bee_line.py", 0, 0, 0),
    "sunpetal_honeycomb_shelter": ("sunpetal_cleric/effects/honeycomb_shelter.py", 0, 0, FOLLOW),
    "sunpetal_petal_parasol": ("sunpetal_cleric/effects/petal_parasol.py", 0, 0, FOLLOW),
    "sunpetal_sunflower_field": ("sunpetal_cleric/effects/sunflower_field.py", 0, 0, NEAR),
    "ravenshot_black_quill": ("ravenshot/effects/black_quill.py", 0, 0, 0),
    "ravenshot_thiefs_errand": ("ravenshot/effects/thiefs_errand.py", 0, 0, SHARE),
    "ravenshot_one_feather_falls": ("ravenshot/effects/one_feather_falls.py", 8, 99, 0),
    "ravenshot_dead_tree_roost": ("ravenshot/effects/dead_tree_roost.py", 8, 99, 0),
    "ravenshot_folded_cloak": ("ravenshot/effects/folded_cloak.py", 0, 0, DASH),
    "ravenshot_shiny_thing": ("ravenshot/effects/shiny_thing.py", 8, 99, 0),
    "ravenshot_unkindness_of_ravens": ("ravenshot/effects/unkindness_of_ravens.py", 0, 0, 0),
    "granite_quarry_blow": ("granite_warden/effects/quarry_blow.py", 0, 0, 0),
    "granite_runaway_millstone": ("granite_warden/effects/runaway_millstone.py", 0, 0, 0),
    "granite_keystone_drop": ("granite_warden/effects/keystone_drop.py", 8, 99, 0),
    "granite_purple_vein": ("granite_warden/effects/purple_vein.py", 0, 0, 0),
    "granite_lions_greeting": ("granite_warden/effects/lions_greeting.py", 0, 0, 0),
    "granite_the_old_road": ("granite_warden/effects/the_old_road.py", 0, 0, DASH),
    "granite_lion_of_the_mountain": ("granite_warden/effects/lion_of_the_mountain.py", 0, 0, NEAR),
    "fandance_opening_bow": ("tempest_dancer/effects/opening_bow.py", 0, 0, 0),
    "fandance_borrowed_fan": ("tempest_dancer/effects/borrowed_fan.py", 0, 0, 0),
    "fandance_peacocks_eyes": ("tempest_dancer/effects/peacocks_eyes.py", 0, 0, SHARE),
    "fandance_sash_draw": ("tempest_dancer/effects/sash_draw.py", 8, 99, 0),
    "fandance_behind_the_fan": ("tempest_dancer/effects/behind_the_fan.py", 0, 0, FOLLOW),
    "fandance_turn_on_one_foot": ("tempest_dancer/effects/turn_on_one_foot.py", 0, 0, DASH),
    "fandance_nine_fan_waltz": ("tempest_dancer/effects/nine_fan_waltz.py", 0, 0, 0),
    "runebound_underline": ("runebound_scholar/effects/underline.py", 0, 0, 0),
    "runebound_ink_blot": ("runebound_scholar/effects/ink_blot.py", 8, 99, 0),
    "runebound_bookmark": ("runebound_scholar/effects/bookmark.py", 0, 0, DASH),
    "runebound_in_brackets": ("runebound_scholar/effects/in_brackets.py", 0, 0, SHARE),
    "runebound_dust_jacket": ("runebound_scholar/effects/dust_jacket.py", 0, 0, FOLLOW),
    "runebound_pop_up_chapter": ("runebound_scholar/effects/pop_up_chapter.py", 8, 99, 0),
    "runebound_unwritten_page": ("runebound_scholar/effects/unwritten_page.py", 8, 99, 0),
    "harpooner_fathomtooth": ("abyss_harpooner/effects/fathomtooth.py", 0, 0, 0),
    "harpooner_anglers_lamp": ("abyss_harpooner/effects/anglers_lamp.py", 8, 99, 0),
    "harpooner_drift_net": ("abyss_harpooner/effects/drift_net.py", 8, 99, 0),
    "harpooner_diving_bell": ("abyss_harpooner/effects/diving_bell.py", 0, 0, FOLLOW),
    "harpooner_manta_ride": ("abyss_harpooner/effects/manta_ride.py", 0, 0, DASH),
    "harpooner_reef_in_bloom": ("abyss_harpooner/effects/reef_in_bloom.py", 0, 0, 0),
    "harpooner_hook_and_line": ("abyss_harpooner/effects/hook_and_line.py", 0, 0, SHARE),
    "harpooner_krakens_anchor": ("abyss_harpooner/effects/krakens_anchor.py", 8, 99, 0),
    "harpooner_whalefall": ("abyss_harpooner/effects/whalefall.py", 8, 99, 0),
    "harpooner_the_wreck_sails_again": ("abyss_harpooner/effects/the_wreck_sails_again.py", 0, 0, 0),
    "stormcaller_first_strike": ("stormcaller_regent/effects/first_strike.py", 8, 99, 0),
    "stormcaller_a_cloud_each": ("stormcaller_regent/effects/a_cloud_each.py", 0, 0, SHARE),
    "stormcaller_kettledrum_march": ("stormcaller_regent/effects/kettledrum_march.py", 0, 0, 0),
    "stormcaller_gilded_cage": ("stormcaller_regent/effects/gilded_cage.py", 0, 0, FOLLOW),
    "stormcaller_cloud_carriage": ("stormcaller_regent/effects/cloud_carriage.py", 0, 0, DASH),
    "stormcaller_the_weathercock_turns": ("stormcaller_regent/effects/the_weathercock_turns.py", 8, 99, 0),
    "stormcaller_kite_and_key": ("stormcaller_regent/effects/kite_and_key.py", 0, 0, 0),
    "stormcaller_coronation_storm": ("stormcaller_regent/effects/coronation_storm.py", 8, 99, 0),
    "stormcaller_thrown_by_hand": ("stormcaller_regent/effects/thrown_by_hand.py", 0, 0, 0),
    "stormcaller_throne_of_weather": ("stormcaller_regent/effects/throne_of_weather.py", 0, 0, 0),
    "vestal_house_call": ("phoenix_vestal/effects/house_call.py", 0, 0, NEAR),
    "vestal_burnt_offerings": ("phoenix_vestal/effects/burnt_offerings.py", 0, 0, SHARE),
    "vestal_temple_censer": ("phoenix_vestal/effects/temple_censer.py", 8, 99, 0),
    "vestal_burning_sleeves": ("phoenix_vestal/effects/burning_sleeves.py", 0, 0, 0),
    "vestal_lifted_by_the_shoulders": ("phoenix_vestal/effects/lifted_by_the_shoulders.py", 0, 0, DASH),
    "vestal_eggshell": ("phoenix_vestal/effects/eggshell.py", 0, 0, FOLLOW),
    "vestal_sky_lanterns": ("phoenix_vestal/effects/sky_lanterns.py", 0, 0, NEAR),
    "vestal_ashes_sing_again": ("phoenix_vestal/effects/ashes_sing_again.py", 0, 0, NEAR),
    "vestal_nest_of_a_thousand_years": ("phoenix_vestal/effects/nest_of_a_thousand_years.py", 8, 99, 0),
    "vestal_seven_tail_feathers": ("phoenix_vestal/effects/seven_tail_feathers.py", 0, 0, 0),
    "juggernaut_kilnfist": ("obsidian_juggernaut/effects/kilnfist.py", 0, 0, 0),
    "juggernaut_aim_at_me": ("obsidian_juggernaut/effects/aim_at_me.py", 0, 0, 0),
    "juggernaut_broken_shackles": ("obsidian_juggernaut/effects/broken_shackles.py", 8, 99, 0),
    "juggernaut_blown_glass": ("obsidian_juggernaut/effects/blown_glass.py", 0, 0, FOLLOW),
    "juggernaut_red_river_road": ("obsidian_juggernaut/effects/red_river_road.py", 0, 0, DASH),
    "juggernaut_thin_crust": ("obsidian_juggernaut/effects/thin_crust.py", 0, 0, 0),
    "juggernaut_lava_bomb": ("obsidian_juggernaut/effects/lava_bomb.py", 8, 99, 0),
    "juggernaut_glass_mountain_fist": ("obsidian_juggernaut/effects/glass_mountain_fist.py", 8, 99, 0),
    "juggernaut_curtain_of_fire_fountains": ("obsidian_juggernaut/effects/curtain_of_fire_fountains.py", 0, 0, 0),
    "juggernaut_seven_black_pillars": ("obsidian_juggernaut/effects/seven_black_pillars.py", 0, 0, NEAR),
    "ronin_half_a_moon": ("shadow_ronin/effects/half_a_moon.py", 0, 0, 0),
    "ronin_tall_grass": ("shadow_ronin/effects/tall_grass.py", 8, 99, 0),
    "ronin_the_shadow_leaves_first": ("shadow_ronin/effects/the_shadow_leaves_first.py", 0, 0, DASH),
    "ronin_the_mask_mends": ("shadow_ronin/effects/the_mask_mends.py", 0, 0, FOLLOW),
    "ronin_five_cuts_one_sound": ("shadow_ronin/effects/five_cuts_one_sound.py", 0, 0, SHARE),
    "ronin_bamboo_waits": ("shadow_ronin/effects/bamboo_waits.py", 0, 0, 0),
    "ronin_lilies_at_the_roadside": ("shadow_ronin/effects/lilies_at_the_roadside.py", 0, 0, 0),
    "ronin_one_breath_one_cut": ("shadow_ronin/effects/one_breath_one_cut.py", 0, 0, 0),
    "ronin_the_shadow_draws_too": ("shadow_ronin/effects/the_shadow_draws_too.py", 8, 99, 0),
    "ronin_thousand_gates": ("shadow_ronin/effects/thousand_gates.py", 0, 0, DASH),
    "artificer_struck_while_hot": ("starforge_artificer/effects/struck_while_hot.py", 0, 0, 0),
    "artificer_lucky_iron": ("starforge_artificer/effects/lucky_iron.py", 0, 0, SHARE),
    "artificer_the_quenching_trough": ("starforge_artificer/effects/the_quenching_trough.py", 8, 99, 0),
    "artificer_drawn_wire": ("starforge_artificer/effects/drawn_wire.py", 0, 0, 0),
    "artificer_pocket_observatory": ("starforge_artificer/effects/pocket_observatory.py", 0, 0, FOLLOW),
    "artificer_bellows_jump": ("starforge_artificer/effects/bellows_jump.py", 0, 0, DASH),
    "artificer_big_tongs": ("starforge_artificer/effects/big_tongs.py", 8, 99, 0),
    "artificer_a_star_on_the_anvil": ("starforge_artificer/effects/a_star_on_the_anvil.py", 8, 99, 0),
    "artificer_the_bull_steps_down": ("starforge_artificer/effects/the_bull_steps_down.py", 0, 0, 0),
    "artificer_pour_the_night": ("starforge_artificer/effects/pour_the_night.py", 8, 99, 0),
    "templar_the_shoulder_bites_first": ("dragonbane_templar/effects/the_shoulder_bites_first.py", 0, 0, 0),
    "templar_the_breath_in_the_box": ("dragonbane_templar/effects/the_breath_in_the_box.py", 0, 0, 0),
    "templar_trap_for_something_bigger": ("dragonbane_templar/effects/trap_for_something_bigger.py", 8, 99, 0),
    "templar_roll_call_of_the_order": ("dragonbane_templar/effects/roll_call_of_the_order.py", 0, 0, FOLLOW),
    "templar_along_the_backbone": ("dragonbane_templar/effects/along_the_backbone.py", 0, 0, DASH),
    "templar_one_barrel_of_dragon_oil": ("dragonbane_templar/effects/one_barrel_of_dragon_oil.py", 0, 0, 0),
    "templar_the_string_breaks": ("dragonbane_templar/effects/the_string_breaks.py", 0, 0, SHARE),
    "templar_last_dragons_fall": ("dragonbane_templar/effects/last_dragons_fall.py", 8, 99, 0),
    "templar_bolt_for_a_dragon": ("dragonbane_templar/effects/bolt_for_a_dragon.py", 0, 0, 0),
    "templar_every_scale_they_ever_took": ("dragonbane_templar/effects/every_scale_they_ever_took.py", 0, 0, 0),
    "archon_one_column_then_the_next": ("tempest_archon/effects/one_column_then_the_next.py", 0, 0, 0),
    "archon_it_rains_upwards": ("tempest_archon/effects/it_rains_upwards.py", 8, 99, 0),
    "archon_storm_kept_in_jars": ("tempest_archon/effects/storm_kept_in_jars.py", 0, 0, SHARE),
    "archon_rainbow_out_of_turn": ("tempest_archon/effects/rainbow_out_of_turn.py", 0, 0, DASH),
    "archon_wool_of_the_golden_ram": ("tempest_archon/effects/wool_of_the_golden_ram.py", 0, 0, FOLLOW),
    "archon_a_windmill_no_hill": ("tempest_archon/effects/a_windmill_no_hill.py", 8, 99, 0),
    "archon_the_lyre_plays_itself": ("tempest_archon/effects/the_lyre_plays_itself.py", 0, 0, 0),
    "archon_eye_of_the_tempest": ("tempest_archon/effects/eye_of_the_tempest.py", 0, 0, 0),
    "archon_serpent_made_of_weather": ("tempest_archon/effects/serpent_made_of_weather.py", 0, 0, 0),
    "archon_old_north_wind": ("tempest_archon/effects/old_north_wind.py", 0, 0, 0),
    "oracle_two_leaves_open": ("verdant_oracle/effects/two_leaves_open.py", 0, 0, NEAR),
    "oracle_an_apple_each": ("verdant_oracle/effects/an_apple_each.py", 0, 0, NEAR),
    "oracle_maple_keys": ("verdant_oracle/effects/maple_keys.py", 0, 0, SHARE),
    "oracle_fairy_ring_after_rain": ("verdant_oracle/effects/fairy_ring_after_rain.py", 8, 99, 0),
    "oracle_beanstalk_in_a_hurry": ("verdant_oracle/effects/beanstalk_in_a_hurry.py", 0, 0, 0),
    "oracle_one_leaf_carries": ("verdant_oracle/effects/one_leaf_carries.py", 0, 0, DASH),
    "oracle_under_the_willow": ("verdant_oracle/effects/under_the_willow.py", 0, 0, FOLLOW),
    "oracle_garden_without_winter": ("verdant_oracle/effects/garden_without_winter.py", 0, 0, NEAR),
    "oracle_something_hungry_grows_here": ("verdant_oracle/effects/something_hungry_grows_here.py", 8, 99, 0),
    "oracle_the_owl_already_knows": ("verdant_oracle/effects/the_owl_already_knows.py", 0, 0, 0),
    "huntress_put_out_the_lanterns": ("nightfall_huntress/effects/put_out_the_lanterns.py", 0, 0, 0),
    "huntress_a_bat_for_every_hat": ("nightfall_huntress/effects/a_bat_for_every_hat.py", 0, 0, SHARE),
    "huntress_snare_with_silver_bells": ("nightfall_huntress/effects/snare_with_silver_bells.py", 8, 99, 0),
    "huntress_a_black_cat_crosses": ("nightfall_huntress/effects/a_black_cat_crosses.py", 0, 0, DASH),
    "huntress_hunters_blind": ("nightfall_huntress/effects/hunters_blind.py", 0, 0, FOLLOW),
    "huntress_moon_in_the_well": ("nightfall_huntress/effects/moon_in_the_well.py", 8, 99, 0),
    "huntress_twelve_arrows_at_midnight": ("nightfall_huntress/effects/twelve_arrows_at_midnight.py", 0, 0, 0),
    "huntress_night_without_moon": ("nightfall_huntress/effects/night_without_moon.py", 0, 0, 0),
    "huntress_pull_down_the_sky": ("nightfall_huntress/effects/pull_down_the_sky.py", 8, 99, 0),
    "huntress_the_moon_swings_low": ("nightfall_huntress/effects/the_moon_swings_low.py", 0, 0, SHARE),
    "titan_the_hand_says_no": ("titan_of_ash/effects/the_hand_says_no.py", 0, 0, 0),
    "titan_ram_for_the_gate": ("titan_of_ash/effects/ram_for_the_gate.py", 0, 0, 0),
    "titan_one_foot_of_the_colossus": ("titan_of_ash/effects/one_foot_of_the_colossus.py", 8, 99, 0),
    "titan_hourglass_of_ash": ("titan_of_ash/effects/hourglass_of_ash.py", 8, 99, 0),
    "titan_drawbridge_up": ("titan_of_ash/effects/drawbridge_up.py", 0, 0, FOLLOW),
    "titan_a_statue_falls_over": ("titan_of_ash/effects/a_statue_falls_over.py", 0, 0, DASH),
    "titan_masks_of_the_old_theatre": ("titan_of_ash/effects/masks_of_the_old_theatre.py", 0, 0, SHARE),
    "titan_the_walls_remember": ("titan_of_ash/effects/the_walls_remember.py", 0, 0, NEAR),
    "titan_the_aqueduct_comes_down": ("titan_of_ash/effects/the_aqueduct_comes_down.py", 0, 0, 0),
    "titan_the_buried_head_speaks": ("titan_of_ash/effects/the_buried_head_speaks.py", 0, 0, 0),
    "lancer_twelve_paces_of_crystal": ("celestial_lancer/effects/twelve_paces_of_crystal.py", 0, 0, 0),
    "lancer_swan_in_a_paper_crown": ("celestial_lancer/effects/swan_in_a_paper_crown.py", 0, 0, DASH),
    "lancer_handful_of_sugar_stars": ("celestial_lancer/effects/handful_of_sugar_stars.py", 0, 0, SHARE),
    "lancer_the_music_box_opens": ("celestial_lancer/effects/the_music_box_opens.py", 0, 0, FOLLOW),
    "lancer_kaleidoscope": ("celestial_lancer/effects/kaleidoscope.py", 8, 99, 0),
    "lancer_firework_with_a_heart": ("celestial_lancer/effects/firework_with_a_heart.py", 8, 99, 0),
    "lancer_first_prize_for_everyone": ("celestial_lancer/effects/first_prize_for_everyone.py", 0, 0, NEAR),
    "lancer_comet_charge": ("celestial_lancer/effects/comet_charge.py", 0, 0, DASH),
    "lancer_the_chandelier_comes_down": ("celestial_lancer/effects/the_chandelier_comes_down.py", 8, 99, 0),
    "lancer_last_ride_of_the_carousel": ("celestial_lancer/effects/last_ride_of_the_carousel.py", 0, 0, 0),
    "club_quake": ("stonehide/effects/club_quake.py", 0, 0, 0),
    "boulder_toss": ("stonehide/effects/boulder_toss.py", 8, 99, 0),
    "shield_bash": ("stonehide/effects/shield_bash.py", 0, 0, DASH),
    "stonewall_bellow": ("stonehide/effects/stonewall_bellow.py", 0, 0, 0),
    "crescent_rend": ("moonblade/effects/crescent_rend.py", 0, 0, 0),
    "waxing_flourish": ("moonblade/effects/waxing_flourish.py", 0, 0, 0),
    "waning_flurry": ("moonblade/effects/waning_flurry.py", 0, 0, SHARE),
    "full_moon_reverie": ("moonblade/effects/full_moon_reverie.py", 0, 0, NEAR),
    "gust_thrust": ("gale_lancer/effects/gust_thrust.py", 0, 0, 0),
    "leaf_blade_rain": ("gale_lancer/effects/leaf_blade_rain.py", 0, 0, SHARE),
    "cyclone_ring": ("gale_lancer/effects/cyclone_ring.py", 0, 0, 0),
    "winds_blessing": ("gale_lancer/effects/winds_blessing.py", 0, 0, NEAR),
    "ember_bolt": ("cinder_sage/effects/ember_bolt.py", 0, 0, 0),
    "falling_sparks": ("cinder_sage/effects/falling_sparks.py", 8, 99, 0),
    "ash_storm": ("cinder_sage/effects/ash_storm.py", 8, 99, 0),
    "rekindle": ("cinder_sage/effects/rekindle.py", 0, 0, NEAR),
    "silver_tray_draught": ("aurora_maid/effects/silver_tray_draught.py", 0, 0, NEAR),
    "healing_draught": ("aurora_maid/effects/healing_draught.py", 0, 0, NEAR),
    "lantern_flash": ("aurora_maid/effects/lantern_flash.py", 0, 0, 0),
    "cleansing_tea": ("aurora_maid/effects/cleansing_tea.py", 0, 0, NEAR),
    "dark_star_arrow": ("void_fletcher/effects/dark_star_arrow.py", 0, 0, 0),
    "star_shot": ("void_fletcher/effects/star_shot.py", 0, 0, 0),
    "triple_constellation": ("void_fletcher/effects/triple_constellation.py", 0, 0, SHARE),
    "void_net": ("void_fletcher/effects/void_net.py", 8, 99, 0),
    "singularity_arrow": ("void_fletcher/effects/singularity_arrow.py", 8, 99, 0),
    "event_horizon": ("void_fletcher/effects/event_horizon.py", 8, 99, 0),
    "star_eater_arrow": ("void_fletcher/effects/star_eater_arrow.py", 0, 0, 0),
    "halo_blade_orbit": ("war_doll/effects/halo_blade_orbit.py", 0, 0, 0),
    "glaive_sweep": ("war_doll/effects/glaive_sweep.py", 0, 0, 0),
    "halo_ring_throw": ("war_doll/effects/halo_ring_throw.py", 0, 0, SHARE),
    "cathedral_light": ("war_doll/effects/cathedral_light.py", 8, 99, 0),
    "six_wing_tempest": ("war_doll/effects/six_wing_tempest.py", 0, 0, 0),
    "halo_convergence": ("war_doll/effects/halo_convergence.py", 0, 0, 0),
    "resurrection_core": ("war_doll/effects/resurrection_core.py", 0, 0, NEAR),
    "dawn_daybreak_cleave": ("dawnbreaker/effects/dawn_daybreak_cleave.py", 0, 0, 0),
    "dawn_wingbeat_charge": ("dawnbreaker/effects/dawn_wingbeat_charge.py", 0, 0, DASH),
    "dawn_sunlance_volley": ("dawnbreaker/effects/dawn_sunlance_volley.py", 0, 0, SHARE),
    "dawn_radiant_smite": ("dawnbreaker/effects/dawn_radiant_smite.py", 8, 99, 0),
    "dawn_solar_flare": ("dawnbreaker/effects/dawn_solar_flare.py", 0, 0, 0),
    "dawn_rally_of_dawn": ("dawnbreaker/effects/dawn_rally_of_dawn.py", 0, 0, NEAR),
    "dawn_lightbringers_verdict": ("dawnbreaker/effects/dawn_lightbringers_verdict.py", 0, 0, 0),
    "dawn_morning_star_dive": ("dawnbreaker/effects/dawn_morning_star_dive.py", 0, 0, DASH),
    "dawn_sunrise_reckoning": ("dawnbreaker/effects/dawn_sunrise_reckoning.py", 0, 0, 0),
    "dawn_solar_crown": ("dawnbreaker/effects/dawn_solar_crown.py", 0, 0, NEAR),
    "winter_fang_rend": ("winterfang/effects/winter_fang_rend.py", 0, 0, 0),
    "winter_howl_of_the_white": ("winterfang/effects/winter_howl_of_the_white.py", 0, 0, 0),
    "winter_glacier_fang_slash": ("winterfang/effects/winter_glacier_fang_slash.py", 0, 0, DASH),
    "winter_frost_barrage": ("winterfang/effects/winter_frost_barrage.py", 0, 0, SHARE),
    "winter_blizzard_circle": ("winterfang/effects/winter_blizzard_circle.py", 8, 99, 0),
    "winter_pounce_rend": ("winterfang/effects/winter_pounce_rend.py", 0, 0, 0),
    "winter_ice_prison": ("winterfang/effects/winter_ice_prison.py", 8, 99, 0),
    "winter_pack_call": ("winterfang/effects/winter_pack_call.py", 0, 0, NEAR),
    "winter_eternal_frost": ("winterfang/effects/winter_eternal_frost.py", 0, 0, 0),
    "winter_winters_judgement": ("winterfang/effects/winter_winters_judgement.py", 0, 0, 0),
    "sovereign_crimson_edge": ("crimson_sovereign/effects/sovereign_crimson_edge.py", 0, 0, 0),
    "sovereign_blade_crown": ("crimson_sovereign/effects/sovereign_blade_crown.py", 0, 0, SHARE),
    "sovereign_bloody_decree": ("crimson_sovereign/effects/sovereign_bloody_decree.py", 8, 99, 0),
    "sovereign_sanguine_stride": ("crimson_sovereign/effects/sovereign_sanguine_stride.py", 0, 0, DASH),
    "sovereign_sword_stair": ("crimson_sovereign/effects/sovereign_sword_stair.py", 0, 0, 0),
    "sovereign_crimson_sky_cleave": ("crimson_sovereign/effects/sovereign_crimson_sky_cleave.py", 0, 0, DASH),
    "sovereign_throne_rift": ("crimson_sovereign/effects/sovereign_throne_rift.py", 8, 99, 0),
    "sovereign_execution_verdict": ("crimson_sovereign/effects/sovereign_execution_verdict.py", 0, 0, 0),
    "sovereign_veil_of_crimson_mist": ("crimson_sovereign/effects/sovereign_veil_of_crimson_mist.py", 8, 99, 0),
    "sovereign_blood_tithe": ("crimson_sovereign/effects/sovereign_blood_tithe.py", 0, 0, 0),
    "sovereign_thousand_cut": ("crimson_sovereign/effects/sovereign_thousand_cut.py", 0, 0, 0),
    "sovereign_blood_banner": ("crimson_sovereign/effects/sovereign_blood_banner.py", 0, 0, NEAR),
    "sovereign_red_moon_slash": ("crimson_sovereign/effects/sovereign_red_moon_slash.py", 0, 0, 0),
    "sovereign_subjugation_order": ("crimson_sovereign/effects/sovereign_subjugation_order.py", 0, 0, 0),
    "sovereign_crown_storm": ("crimson_sovereign/effects/sovereign_crown_storm.py", 0, 0, 0),
    "sovereign_blade_throne": ("crimson_sovereign/effects/sovereign_blade_throne.py", 0, 0, 0),
    "sovereign_throne_impact": ("crimson_sovereign/effects/sovereign_throne_impact.py", 8, 99, 0),
    "sovereign_last_command": ("crimson_sovereign/effects/sovereign_last_command.py", 0, 0, 0),
    "veil_petal_shot": ("veil_empress/effects/veil_petal_shot.py", 0, 0, SHARE),
    "veil_pearl_mirror": ("veil_empress/effects/veil_pearl_mirror.py", 0, 0, FOLLOW),
    "veil_rosebloom_heal": ("veil_empress/effects/veil_rosebloom_heal.py", 0, 0, NEAR),
    "veil_light_woven_volley": ("veil_empress/effects/veil_light_woven_volley.py", 0, 0, SHARE),
    "veil_rose_thorn_snare": ("veil_empress/effects/veil_rose_thorn_snare.py", 0, 0, 0),
    "veil_silver_veil_dance": ("veil_empress/effects/veil_silver_veil_dance.py", 0, 0, DASH),
    "veil_moonbeam_arrow": ("veil_empress/effects/veil_moonbeam_arrow.py", 0, 0, 0),
    "veil_pearl_rain": ("veil_empress/effects/veil_pearl_rain.py", 0, 0, SHARE),
    "veil_mirror_lake": ("veil_empress/effects/veil_mirror_lake.py", 8, 99, 0),
    "veil_veil_cage": ("veil_empress/effects/veil_veil_cage.py", 8, 99, 0),
    "veil_rain_of_blossoms": ("veil_empress/effects/veil_rain_of_blossoms.py", 8, 99, 0),
    "veil_dancing_arrow": ("veil_empress/effects/veil_dancing_arrow.py", 0, 0, SHARE),
    "veil_silver_gale": ("veil_empress/effects/veil_silver_gale.py", 0, 0, 0),
    "veil_crown_mirage": ("veil_empress/effects/veil_crown_mirage.py", 0, 0, NEAR),
    "veil_full_moon_draw": ("veil_empress/effects/veil_full_moon_draw.py", 0, 0, 0),
    "veil_petal_storm": ("veil_empress/effects/veil_petal_storm.py", 0, 0, 0),
    "veil_moonlit_mending": ("veil_empress/effects/veil_moonlit_mending.py", 0, 0, NEAR),
    "veil_empress_stun": ("veil_empress/effects/veil_empress_stun.py", 0, 0, 0),
    "ember_phoenix_dart": ("ember_archmage/effects/ember_phoenix_dart.py", 0, 0, SHARE),
    "ember_crown_flare": ("ember_archmage/effects/ember_crown_flare.py", 0, 0, 0),
    "ember_pyre_lance": ("ember_archmage/effects/ember_pyre_lance.py", 0, 0, 0),
    "ember_meteor_rain": ("ember_archmage/effects/ember_meteor_rain.py", 8, 99, 0),
    "ember_phoenix_dive": ("ember_archmage/effects/ember_phoenix_dive.py", 0, 0, DASH),
    "ember_flame_wall": ("ember_archmage/effects/ember_flame_wall.py", 8, 99, 0),
    "ember_phoenix_tears": ("ember_archmage/effects/ember_phoenix_tears.py", 0, 0, NEAR),
    "ember_inferno_chain": ("ember_archmage/effects/ember_inferno_chain.py", 0, 0, SHARE),
    "ember_phoenix_nova": ("ember_archmage/effects/ember_phoenix_nova.py", 0, 0, 0),
    "ember_rebirth_flame": ("ember_archmage/effects/ember_rebirth_flame.py", 0, 0, NEAR),
    "gleipnir_chain_lash": ("fenrir/effects/gleipnir_chain_lash.py", 0, 0, 0),
    "gleipnir_rending_pounce": ("fenrir/effects/gleipnir_rending_pounce.py", 0, 0, DASH),
    "gleipnir_frost_howl": ("fenrir/effects/gleipnir_frost_howl.py", 0, 0, 0),
    "gleipnir_storm_fang": ("fenrir/effects/gleipnir_storm_fang.py", 0, 0, SHARE),
    "gleipnir_snap": ("fenrir/effects/gleipnir_snap.py", 0, 0, 0),
    "gleipnir_lightning_maw": ("fenrir/effects/gleipnir_lightning_maw.py", 0, 0, 0),
    "gleipnir_glacial_claw": ("fenrir/effects/gleipnir_glacial_claw.py", 0, 0, 0),
    "gleipnir_aurora_howl": ("fenrir/effects/gleipnir_aurora_howl.py", 0, 0, NEAR),
    "gleipnir_fang_storm": ("fenrir/effects/gleipnir_fang_storm.py", 0, 0, 0),
    "gleipnir_gjallar_howl": ("fenrir/effects/gleipnir_gjallar_howl.py", 0, 0, 0),
    "gleipnir_iron_fang_bite": ("fenrir/effects/gleipnir_iron_fang_bite.py", 0, 0, 0),
    "gleipnir_skolls_chase": ("fenrir/effects/gleipnir_skolls_chase.py", 0, 0, DASH),
    "gleipnir_ice_spear_rain": ("fenrir/effects/gleipnir_ice_spear_rain.py", 0, 0, SHARE),
    "gleipnir_chain_web": ("fenrir/effects/gleipnir_chain_web.py", 8, 99, 0),
    "gleipnir_chain_snap_nova": ("fenrir/effects/gleipnir_chain_snap_nova.py", 0, 0, 0),
    "gleipnir_fenrir_unleashed": ("fenrir/effects/gleipnir_fenrir_unleashed.py", 0, 0, NEAR),
    "gleipnir_storm_and_blizzard": ("fenrir/effects/gleipnir_storm_and_blizzard.py", 0, 0, 0),
    "gleipnir_ragnarok_bolts": ("fenrir/effects/gleipnir_ragnarok_bolts.py", 0, 0, SHARE),
    "gleipnir_world_ending_howl": ("fenrir/effects/gleipnir_world_ending_howl.py", 0, 0, 0),
    "firstdawn_dewdrop_mending": ("grace_of_the_first_dawn/effects/firstdawn_dewdrop_mending.py", 0, 0, NEAR),
    "firstdawn_sepal_shelter": ("grace_of_the_first_dawn/effects/firstdawn_sepal_shelter.py", 0, 0, FOLLOW),
    "firstdawn_ribbon_glide": ("grace_of_the_first_dawn/effects/firstdawn_ribbon_glide.py", 0, 0, DASH),
    "firstdawn_glass_petal_fan": ("grace_of_the_first_dawn/effects/firstdawn_glass_petal_fan.py", 0, 0, 0),
    "firstdawn_six_slow_feathers": ("grace_of_the_first_dawn/effects/firstdawn_six_slow_feathers.py", 0, 0, SHARE),
    "firstdawn_lily_pad_path": ("grace_of_the_first_dawn/effects/firstdawn_lily_pad_path.py", 0, 0, NEAR),
    "firstdawn_rosy_horizon": ("grace_of_the_first_dawn/effects/firstdawn_rosy_horizon.py", 0, 0, 0),
    "firstdawn_undertow_of_roots": ("grace_of_the_first_dawn/effects/firstdawn_undertow_of_roots.py", 8, 99, 0),
    "firstdawn_morning_bell": ("grace_of_the_first_dawn/effects/firstdawn_morning_bell.py", 8, 99, 0),
    "firstdawn_quiet_pond": ("grace_of_the_first_dawn/effects/firstdawn_quiet_pond.py", 0, 0, NEAR),
    "firstdawn_the_hour_before_sunrise": ("grace_of_the_first_dawn/effects/firstdawn_the_hour_before_sunrise.py", 0, 0, 0),
    "firstdawn_one_petal_each": ("grace_of_the_first_dawn/effects/firstdawn_one_petal_each.py", 0, 0, NEAR),
    "firstdawn_crown_of_cut_glass": ("grace_of_the_first_dawn/effects/firstdawn_crown_of_cut_glass.py", 0, 0, SHARE),
    "firstdawn_wings_drawn_close": ("grace_of_the_first_dawn/effects/firstdawn_wings_drawn_close.py", 0, 0, FOLLOW),
    "firstdawn_slow_sunrise": ("grace_of_the_first_dawn/effects/firstdawn_slow_sunrise.py", 0, 0, 0),
    "firstdawn_lantern_for_the_lost": ("grace_of_the_first_dawn/effects/firstdawn_lantern_for_the_lost.py", 0, 0, NEAR),
    "firstdawn_season_of_falling_petals": ("grace_of_the_first_dawn/effects/firstdawn_season_of_falling_petals.py", 0, 0, SHARE),
    "firstdawn_stillness_of_the_pond": ("grace_of_the_first_dawn/effects/firstdawn_stillness_of_the_pond.py", 0, 0, 0),
    "firstdawn_the_dawn_waits_for_you": ("grace_of_the_first_dawn/effects/firstdawn_the_dawn_waits_for_you.py", 0, 0, NEAR),
    "firstdawn_nightfall_undone": ("grace_of_the_first_dawn/effects/firstdawn_nightfall_undone.py", 0, 0, 0),
    "firstdawn_arms_of_the_morning": ("grace_of_the_first_dawn/effects/firstdawn_arms_of_the_morning.py", 8, 99, 0),
    "piston_punch": ("clockwork/effects/piston_punch.py", 0, 0, 0),
    "steam_vent_burst": ("clockwork/effects/steam_vent_burst.py", 0, 0, 0),
    "clock_face_ram": ("clockwork/effects/clock_face_ram.py", 0, 0, DASH),
    "gear_barrage": ("clockwork/effects/gear_barrage.py", 0, 0, SHARE),
    "overclock": ("clockwork/effects/overclock.py", 0, 0, NEAR),
    "titans_descent": ("clockwork/effects/titans_descent.py", 8, 99, 0),
    "winding_wall": ("clockwork/effects/winding_wall.py", 0, 0, FOLLOW),
    "hollow_dead_star_bolt": ("hollow_star/effects/hollow_dead_star_bolt.py", 0, 0, SHARE),
    "hollow_constellation_snare": ("hollow_star/effects/hollow_constellation_snare.py", 8, 99, 0),
    "hollow_void_step": ("hollow_star/effects/hollow_void_step.py", 0, 0, DASH),
    "hollow_black_hole": ("hollow_star/effects/hollow_black_hole.py", 8, 99, 0),
    "hollow_meteor_swarm": ("hollow_star/effects/hollow_meteor_swarm.py", 8, 99, 0),
    "hollow_singularity_lance": ("hollow_star/effects/hollow_singularity_lance.py", 0, 0, 0),
    "hollow_star_tether": ("hollow_star/effects/hollow_star_tether.py", 8, 99, 0),
    "hollow_eclipse": ("hollow_star/effects/hollow_eclipse.py", 8, 99, 0),
    "hollow_nova_collapse": ("hollow_star/effects/hollow_nova_collapse.py", 0, 0, 0),
    "hollow_starfall_beam": ("hollow_star/effects/hollow_starfall_beam.py", 0, 0, 0),
    "hollow_rift_gate": ("hollow_star/effects/hollow_rift_gate.py", 0, 0, NEAR),
    "hollow_lens_ring": ("hollow_star/effects/hollow_lens_ring.py", 0, 0, FOLLOW),
    "hollow_gravity_mine": ("hollow_star/effects/hollow_gravity_mine.py", 8, 99, 0),
    "hollow_constellation_seal": ("hollow_star/effects/hollow_constellation_seal.py", 0, 0, 0),
    "hollow_sun_nova": ("hollow_star/effects/hollow_sun_nova.py", 0, 0, 0),
    "hollow_dark_corona": ("hollow_star/effects/hollow_dark_corona.py", 0, 0, 0),
    "hollow_galactic_mending": ("hollow_star/effects/hollow_galactic_mending.py", 0, 0, NEAR),
    "hollow_crack_of_stars": ("hollow_star/effects/hollow_crack_of_stars.py", 0, 0, 0),
    "wtree_elderroot_fist": ("world_tree_guardian/effects/wtree_elderroot_fist.py", 0, 0, 0),
    "wtree_rootbound_hold": ("world_tree_guardian/effects/wtree_rootbound_hold.py", 8, 99, 0),
    "wtree_moss_mantle": ("world_tree_guardian/effects/wtree_moss_mantle.py", 0, 0, FOLLOW),
    "wtree_saplings_gift": ("world_tree_guardian/effects/wtree_saplings_gift.py", 0, 0, NEAR),
    "wtree_year_ring_wall": ("world_tree_guardian/effects/wtree_year_ring_wall.py", 0, 0, FOLLOW),
    "wtree_river_cleave": ("world_tree_guardian/effects/wtree_river_cleave.py", 0, 0, 0),
    "wtree_skipping_slice": ("world_tree_guardian/effects/wtree_skipping_slice.py", 0, 0, SHARE),
    "wtree_felling_blow": ("world_tree_guardian/effects/wtree_felling_blow.py", 0, 0, 0),
    "wtree_root_drag": ("world_tree_guardian/effects/wtree_root_drag.py", 8, 99, 0),
    "wtree_canopy_rest": ("world_tree_guardian/effects/wtree_canopy_rest.py", 0, 0, NEAR),
    "wtree_grove_without_axes": ("world_tree_guardian/effects/wtree_grove_without_axes.py", 0, 0, 0),
    "wtree_antler_charge": ("world_tree_guardian/effects/wtree_antler_charge.py", 0, 0, DASH),
    "wtree_falling_bough": ("world_tree_guardian/effects/wtree_falling_bough.py", 8, 99, 0),
    "wtree_thornwood_volley": ("world_tree_guardian/effects/wtree_thornwood_volley.py", 0, 0, SHARE),
    "wtree_shoulder_falls": ("world_tree_guardian/effects/wtree_shoulder_falls.py", 0, 0, NEAR),
    "wtree_grudge_seed": ("world_tree_guardian/effects/wtree_grudge_seed.py", 8, 99, 0),
    "wtree_taproot_eruption": ("world_tree_guardian/effects/wtree_taproot_eruption.py", 0, 0, 0),
    "wtree_crownfall": ("world_tree_guardian/effects/wtree_crownfall.py", 8, 99, 0),
    "wtree_flood_of_ages": ("world_tree_guardian/effects/wtree_flood_of_ages.py", 0, 0, 0),
    "wtree_first_rain": ("world_tree_guardian/effects/wtree_first_rain.py", 0, 0, NEAR),
    "wtree_ring_of_winter": ("world_tree_guardian/effects/wtree_ring_of_winter.py", 0, 0, 0),
    "totality_falling_phase": ("eclipse_queen/effects/totality_falling_phase.py", 8, 99, 0),
    "totality_shadow_dial": ("eclipse_queen/effects/totality_shadow_dial.py", 8, 99, 0),
    "totality_sliver_shield": ("eclipse_queen/effects/totality_sliver_shield.py", 0, 0, FOLLOW),
    "totality_between_two_lights": ("eclipse_queen/effects/totality_between_two_lights.py", 0, 0, DASH),
    "totality_corona_lash": ("eclipse_queen/effects/totality_corona_lash.py", 0, 0, 0),
    "totality_black_noon": ("eclipse_queen/effects/totality_black_noon.py", 0, 0, 0),
    "totality_shard_rosary": ("eclipse_queen/effects/totality_shard_rosary.py", 0, 0, SHARE),
    "totality_tide_tug": ("eclipse_queen/effects/totality_tide_tug.py", 8, 99, 0),
    "totality_bracelet_of_dusk": ("eclipse_queen/effects/totality_bracelet_of_dusk.py", 8, 99, 0),
    "totality_sunspot_bloom": ("eclipse_queen/effects/totality_sunspot_bloom.py", 8, 99, 0),
    "totality_noon_without_sun": ("eclipse_queen/effects/totality_noon_without_sun.py", 0, 0, 0),
    "totality_halfway_mirror": ("eclipse_queen/effects/totality_halfway_mirror.py", 0, 0, FOLLOW),
    "totality_moonrise_steps": ("eclipse_queen/effects/totality_moonrise_steps.py", 0, 0, NEAR),
    "totality_pale_tide_mending": ("eclipse_queen/effects/totality_pale_tide_mending.py", 0, 0, NEAR),
    "totality_gilded_orrery": ("eclipse_queen/effects/totality_gilded_orrery.py", 0, 0, SHARE),
    "totality_the_moon_comes_down": ("eclipse_queen/effects/totality_the_moon_comes_down.py", 8, 99, 0),
    "totality_crownlight_sentence": ("eclipse_queen/effects/totality_crownlight_sentence.py", 0, 0, 0),
    "totality_coronal_throne": ("eclipse_queen/effects/totality_coronal_throne.py", 0, 0, FOLLOW),
    "totality_diamond_ring": ("eclipse_queen/effects/totality_diamond_ring.py", 8, 99, 0),
    "totality_day_given_back": ("eclipse_queen/effects/totality_day_given_back.py", 0, 0, NEAR),
    "totality_two_skies_collide": ("eclipse_queen/effects/totality_two_skies_collide.py", 8, 99, 0),
    "heavenpiercer_white_shaft": ("heavenpiercer/effects/heavenpiercer_white_shaft.py", 0, 0, 0),
    "heavenpiercer_covey_of_quills": ("heavenpiercer/effects/heavenpiercer_covey_of_quills.py", 0, 0, SHARE),
    "heavenpiercer_updraft_vault": ("heavenpiercer/effects/heavenpiercer_updraft_vault.py", 0, 0, DASH),
    "heavenpiercer_pinion_screen": ("heavenpiercer/effects/heavenpiercer_pinion_screen.py", 0, 0, FOLLOW),
    "heavenpiercer_stooping_talon": ("heavenpiercer/effects/heavenpiercer_stooping_talon.py", 8, 99, 0),
    "heavenpiercer_moulting_gale": ("heavenpiercer/effects/heavenpiercer_moulting_gale.py", 0, 0, 0),
    "heavenpiercer_jesses_of_light": ("heavenpiercer/effects/heavenpiercer_jesses_of_light.py", 8, 99, 0),
    "heavenpiercer_circling_hunt": ("heavenpiercer/effects/heavenpiercer_circling_hunt.py", 0, 0, 0),
    "heavenpiercer_pinned_shadow": ("heavenpiercer/effects/heavenpiercer_pinned_shadow.py", 8, 99, 0),
    "heavenpiercer_preening_calm": ("heavenpiercer/effects/heavenpiercer_preening_calm.py", 0, 0, NEAR),
    "heavenpiercer_highest_perch": ("heavenpiercer/effects/heavenpiercer_highest_perch.py", 0, 0, 0),
    "heavenpiercer_plucked_note": ("heavenpiercer/effects/heavenpiercer_plucked_note.py", 0, 0, 0),
    "heavenpiercer_two_headed_shot": ("heavenpiercer/effects/heavenpiercer_two_headed_shot.py", 0, 0, SHARE),
    "heavenpiercer_ground_the_sky": ("heavenpiercer/effects/heavenpiercer_ground_the_sky.py", 8, 99, 0),
    "heavenpiercer_red_banner": ("heavenpiercer/effects/heavenpiercer_red_banner.py", 0, 0, NEAR),
    "heavenpiercer_threaded_needle": ("heavenpiercer/effects/heavenpiercer_threaded_needle.py", 0, 0, 0),
    "heavenpiercer_hail_of_panes": ("heavenpiercer/effects/heavenpiercer_hail_of_panes.py", 8, 99, 0),
    "heavenpiercer_hole_in_the_blue": ("heavenpiercer/effects/heavenpiercer_hole_in_the_blue.py", 8, 99, 0),
    "heavenpiercer_mantling_wings": ("heavenpiercer/effects/heavenpiercer_mantling_wings.py", 0, 0, FOLLOW),
    "heavenpiercer_sun_in_the_claws": ("heavenpiercer/effects/heavenpiercer_sun_in_the_claws.py", 0, 0, 0),
    "heavenpiercer_thousand_quill_dawn": ("heavenpiercer/effects/heavenpiercer_thousand_quill_dawn.py", 0, 0, 0),
    "primordial_hoard_cleave": ("primordial_dragon/effects/primordial_hoard_cleave.py", 0, 0, 0),
    "primordial_wingclap": ("primordial_dragon/effects/primordial_wingclap.py", 0, 0, 0),
    "primordial_low_flight": ("primordial_dragon/effects/primordial_low_flight.py", 0, 0, DASH),
    "primordial_shed_hide": ("primordial_dragon/effects/primordial_shed_hide.py", 0, 0, FOLLOW),
    "primordial_tail_reaper": ("primordial_dragon/effects/primordial_tail_reaper.py", 8, 99, 0),
    "primordial_crossed_claws": ("primordial_dragon/effects/primordial_crossed_claws.py", 0, 0, 0),
    "primordial_coal_spit": ("primordial_dragon/effects/primordial_coal_spit.py", 0, 0, SHARE),
    "primordial_jaw_snare": ("primordial_dragon/effects/primordial_jaw_snare.py", 8, 99, 0),
    "primordial_king_silencer": ("primordial_dragon/effects/primordial_king_silencer.py", 0, 0, 0),
    "primordial_hoard_warmth": ("primordial_dragon/effects/primordial_hoard_warmth.py", 0, 0, NEAR),
    "primordial_nest_of_dusk": ("primordial_dragon/effects/primordial_nest_of_dusk.py", 0, 0, 0),
    "primordial_moonfall_bite": ("primordial_dragon/effects/primordial_moonfall_bite.py", 8, 99, 0),
    "primordial_shard_flock": ("primordial_dragon/effects/primordial_shard_flock.py", 0, 0, SHARE),
    "primordial_tidal_grip": ("primordial_dragon/effects/primordial_tidal_grip.py", 8, 99, 0),
    "primordial_crescent_guard": ("primordial_dragon/effects/primordial_crescent_guard.py", 0, 0, FOLLOW),
    "primordial_pearl_fang": ("primordial_dragon/effects/primordial_pearl_fang.py", 0, 0, 0),
    "primordial_kindle_the_age": ("primordial_dragon/effects/primordial_kindle_the_age.py", 0, 0, NEAR),
    "primordial_last_ember": ("primordial_dragon/effects/primordial_last_ember.py", 0, 0, 0),
    "primordial_true_shape": ("primordial_dragon/effects/primordial_true_shape.py", 0, 0, NEAR),
    "primordial_dead_crowns": ("primordial_dragon/effects/primordial_dead_crowns.py", 8, 99, 0),
    "primordial_age_coil": ("primordial_dragon/effects/primordial_age_coil.py", 0, 0, 0),
    "bulwark_gate_slam": ("last_bulwark/effects/bulwark_gate_slam.py", 0, 0, 0),
    "bulwark_bannerfall": ("last_bulwark/effects/bulwark_bannerfall.py", 0, 0, NEAR),
    "bulwark_sigil_wall": ("last_bulwark/effects/bulwark_sigil_wall.py", 0, 0, FOLLOW),
    "bulwark_rubble_quake": ("last_bulwark/effects/bulwark_rubble_quake.py", 0, 0, 0),
    "bulwark_bash": ("last_bulwark/effects/bulwark_bash.py", 0, 0, DASH),
    "bulwark_bannerstorm": ("last_bulwark/effects/bulwark_bannerstorm.py", 0, 0, 0),
    "bulwark_siege_breaker": ("last_bulwark/effects/bulwark_siege_breaker.py", 0, 0, 0),
    "bulwark_rampart": ("last_bulwark/effects/bulwark_rampart.py", 0, 0, NEAR),
    "bulwark_retaliation_pulse": ("last_bulwark/effects/bulwark_retaliation_pulse.py", 0, 0, 0),
    "bulwark_barricade_line": ("last_bulwark/effects/bulwark_barricade_line.py", 8, 99, 0),
    "bulwark_guardians_vow": ("last_bulwark/effects/bulwark_guardians_vow.py", 0, 0, NEAR),
    "bulwark_shatter_ground": ("last_bulwark/effects/bulwark_shatter_ground.py", 0, 0, 0),
    "bulwark_siege_horn": ("last_bulwark/effects/bulwark_siege_horn.py", 0, 0, 0),
    "bulwark_gate_sigil": ("last_bulwark/effects/bulwark_gate_sigil.py", 0, 0, NEAR),
    "bulwark_walls_challenge": ("last_bulwark/effects/bulwark_walls_challenge.py", 0, 0, 0),
    "bulwark_tide_pushback": ("last_bulwark/effects/bulwark_tide_pushback.py", 0, 0, 0),
    "bulwark_kneel_and_hold": ("last_bulwark/effects/bulwark_kneel_and_hold.py", 0, 0, FOLLOW),
    "bulwark_shadow_breaker": ("last_bulwark/effects/bulwark_shadow_breaker.py", 8, 99, 0),
}
# shapes that stand on one foe or ally: (function in the effect file, name of its loop variable, how many places) and the places themselves
MARKS = {
    "firstdawn_lotus_of_first_light": "ALLIES", "aurora_borealis_blessing": "ALLIES", "burning_pages": "FOES", "gleipnir_ragnarok_hunt": "FOES", "winter_white_hunt": "FOES", "veil_palace_garden": "FOES", "cosmic_barrage": "FOES", "veil_veil_step": "FOES", "veil_veil_of_light": "ALLY",
    "hearthguard_fireside_stand": "ALLIES", "thornbow_three_wild_roses": "FOES", "thornbow_berry_poultice": "ALLIES", "dusk_moth_light": "ALLIES", "dusk_lantern_of_dusk": "ALLIES", "ironvine_creeping_runner": "FOES", "sparkwright_loose_screws": "FOES", "mistwalker_three_drops": "FOES",
    "emberwing_feather_fuses": "FOES", "frostweaver_cross_stitch": "FOES", "sunpetal_golden_pour": "ALLIES", "sunpetal_seed_spitter": "FOES", "sunpetal_sunflower_field": "ALLIES", "ravenshot_thiefs_errand": "FOES", "granite_lion_of_the_mountain": "ALLIES", "fandance_peacocks_eyes": "FOES", "runebound_in_brackets": "FOES",
    "harpooner_hook_and_line": "FOES", "stormcaller_a_cloud_each": "FOES", "vestal_house_call": "ALLIES", "vestal_burnt_offerings": "FOES", "vestal_sky_lanterns": "ALLIES", "vestal_ashes_sing_again": "ALLIES", "juggernaut_seven_black_pillars": "ALLIES", "ronin_five_cuts_one_sound": "FOES", "artificer_lucky_iron": "FOES",
    "waning_flurry": "FOES", "full_moon_reverie": "ALLIES", "leaf_blade_rain": "FOES", "winds_blessing": "ALLIES", "rekindle": "ALLIES", "silver_tray_draught": "ALLIES", "healing_draught": "ALLIES", "cleansing_tea": "ALLIES", "triple_constellation": "FOES", "halo_ring_throw": "FOES", "resurrection_core": "ALLIES", "dawn_sunlance_volley": "FOES", "dawn_rally_of_dawn": "ALLIES", "dawn_solar_crown": "ALLIES", "winter_frost_barrage": "FOES", "winter_pack_call": "ALLIES", "sovereign_blade_crown": "FOES", "sovereign_blood_banner": "ALLIES", "veil_petal_shot": "FOES", "veil_rosebloom_heal": "ALLIES", "veil_light_woven_volley": "FOES", "veil_pearl_rain": "FOES", "veil_dancing_arrow": "FOES", "veil_crown_mirage": "ALLIES", "veil_moonlit_mending": "ALLIES",
    "templar_the_string_breaks": "FOES", "archon_storm_kept_in_jars": "FOES", "oracle_two_leaves_open": "ALLIES", "oracle_an_apple_each": "ALLIES", "oracle_maple_keys": "FOES", "oracle_garden_without_winter": "ALLIES", "huntress_a_bat_for_every_hat": "FOES", "huntress_the_moon_swings_low": "FOES", "titan_masks_of_the_old_theatre": "FOES", "titan_the_walls_remember": "ALLIES", "lancer_handful_of_sugar_stars": "FOES", "lancer_first_prize_for_everyone": "ALLIES",
    "heavenpiercer_covey_of_quills": "FOES", "heavenpiercer_preening_calm": "ALLIES", "heavenpiercer_two_headed_shot": "FOES", "heavenpiercer_red_banner": "ALLIES", "primordial_coal_spit": "FOES", "primordial_hoard_warmth": "ALLIES", "primordial_shard_flock": "FOES", "primordial_kindle_the_age": "ALLIES", "primordial_true_shape": "ALLIES", "bulwark_bannerfall": "ALLIES", "bulwark_rampart": "ALLIES", "bulwark_guardians_vow": "ALLIES", "bulwark_gate_sigil": "ALLIES",
    "hollow_dead_star_bolt": "FOES", "hollow_rift_gate": "ALLIES", "hollow_galactic_mending": "ALLIES", "wtree_saplings_gift": "ALLIES", "wtree_skipping_slice": "FOES", "wtree_canopy_rest": "ALLIES", "wtree_thornwood_volley": "FOES", "wtree_shoulder_falls": "ALLIES", "wtree_first_rain": "ALLIES", "totality_shard_rosary": "FOES", "totality_moonrise_steps": "ALLIES", "totality_pale_tide_mending": "ALLIES", "totality_gilded_orrery": "FOES", "totality_day_given_back": "ALLIES",
    "ember_phoenix_dart": "FOES", "ember_phoenix_tears": "ALLIES", "ember_inferno_chain": "FOES", "ember_rebirth_flame": "ALLIES", "gleipnir_storm_fang": "FOES", "gleipnir_aurora_howl": "ALLIES", "gleipnir_ice_spear_rain": "FOES", "gleipnir_fenrir_unleashed": "ALLIES", "gleipnir_ragnarok_bolts": "FOES", "firstdawn_dewdrop_mending": "ALLIES", "firstdawn_six_slow_feathers": "FOES", "firstdawn_lily_pad_path": "ALLIES", "firstdawn_quiet_pond": "ALLIES", "firstdawn_one_petal_each": "ALLIES", "firstdawn_crown_of_cut_glass": "FOES", "firstdawn_lantern_for_the_lost": "ALLIES", "firstdawn_season_of_falling_petals": "FOES", "firstdawn_the_dawn_waits_for_you": "ALLIES", "gear_barrage": "FOES", "overclock": "ALLIES",
}
# The few places that ask where the camera is: baked as shapes that are right from every side
PATCH = {
    "breach_of_heaven.py": [("        s = 1 if (m.eye - M) @ (T(am, 1, 1) - T(am, 1, 0)) > 0 else -1; L = lambda a, r: T(a, r, TH * 1.1 * s)\n        e = .05; m.face(", "        L = lambda a, r, s=1: T(a, r, TH * 1.1 * s)\n        e = .05; m.face([L(a0 + e * 2, .5, -1), L(a0 + e, r0 * .97, -1), L(a0, r0, -1), L(a0, .06, -1)], SUN, None); m.face(")],
    "lotus_of_first_light.py": [("        A = V(*A); x = ", "        ally = A; A = V(*A); x = "), ("    # 4 seeds of light", "    ally = None\n    # 4 seeds of light")],      # which ally a shape belongs to
    "wind.py": [("    side = f if f @ (m.eye - at(95)) > 0 else -f\n    for sg in (1, -1): plate(", "    for side, sg in ((f, 1), (f, -1), (-f, 1), (-f, -1)): plate("), ("m.gem(at(83.2) + side * 1.9 * w", "m.gem(at(83.2) + f * 1.9 * w")],
    "hollow_firmament.py": [("            near = .36 if sum((m.eye[i] - mid[i]) * o[i] for i in range(3)) > 0 else -.36 ", "            near = -.36 ")],
    "hollow_sun_pull.py": [("away = norm(add(C, tuple(m.eye), -1)); far = sqrt(sum((C[i] - m.eye[i]) ** 2 for i in range(3))); m.ball(add(C, away, r), r * (1.05 + r / far), LILAC, 1, 1, 1, 16)", "m.rim(C, r, LILAC, 16)")],
    "orbit_ring_ward.py": [("if m.eye[0] * n[0] + m.eye[1] * n[1] + m.eye[2] * n[2] > sum(foot[i] * n[i] for i in range(3)):", "if True:")],
    "fx_lunar_eclipse.py": [("e = unit(m.eye - C); m.ring(C, e + V(.05 * sin(q), .05 * cos(q), 0), 1.62 + 1.9 * brk, .08 * g, GOLD, 16, lit=False)", "m.eye_ring(C, 1.62 + 1.9 * brk, .08 * g, GOLD, 16)")],
    "moon_shapes.py": [("def phase(m, c, r, sun, lit, dark=NIGHT, rows=4):", "def phase(m, c, r, sun, lit, dark=NIGHT, rows=4): return moon(m, c, r, sun, dark=dark, lit=lit, rings=4, segs=6, turn=tau / 12, glow=True)\ndef phase_eye(m, c, r, sun, lit, dark=NIGHT, rows=4):")],
    "aurora_fx.py": [("    p = np.stack(p); mid = p.mean(0); n = unit(n)\n", "    return m.blend(p, colours, n)\n    p = np.stack(p); mid = p.mean(0); n = unit(n)\n")],
    "fx.py": [("    k = len(m.quads); m.face(pts, col, n, lit)\n", "    return m.face(pts, col, n, lit, key=(c, rank))\n    k = len(m.quads)\n")],
}
PLATE_FN = "def plate(m, pts, colour, lit=True):"

class Rec:
    """stands in for preview.Fx: same shapes, same names, but they are written down instead of drawn"""
    across = staticmethod(P.Fx.across); rgba = staticmethod(P.Fx.rgba)
    def __init__(self, marks): self.shapes, self.marks, self.busy, self.seen = {}, marks, 0, {}
    @property
    def eye(self): raise SystemExit("an effect asks for the camera: add it to PATCH")
    def tint(self, colour, n=None, lit=True): r = self.rgba(colour, .46 + .54 * max(0, P.unit(n) @ P.SUN) if lit and n is not None else 1.); return int(r[3] + .5) << 24 | int(r[0] + .5) << 16 | int(r[1] + .5) << 8 | int(r[2] + .5)
    def put(self, kind, nums, cols, a=0, b=0):
        nums = np.concatenate([np.ravel(np.array(x, float)) for x in nums]); assert np.isfinite(nums).all(), (kind, nums)
        path, mark, f = [], 0, sys._getframe(1)
        while f.f_code.co_name != "run":
            if f.f_globals is not globals():
                path.append((f.f_code.co_name, f.f_lasti, tuple((k, v) for k, v in f.f_locals.items() if type(v) is int and abs(v) < 1000)))
                if self.marks is not None and not mark: mark = self.mark(f)
            f = f.f_back
        key = (kind, a, b, len(cols), *path); n = self.seen[key] = self.seen.get(key, 0) + 1; self.shapes[(key, n)] = (kind, a, b, mark, nums, [c & 0xFFFFFFFF for c in cols])
    def mark(self, f):
        """1 + the number of the foe this call belongs to: a local of the effect that IS one of the places, or an index into them"""
        for v in f.f_locals.values():
            if isinstance(v, (tuple, list, np.ndarray)) and 2 <= len(v) <= 3 and not isinstance(v[0], (tuple, list, np.ndarray, str)):
                for i, w in enumerate(self.marks):
                    if v is w: return i + 1
        c = f.f_code.co_name
        if (c, "x") in self.pairs and "x" in f.f_locals and ("z" in f.f_locals or "zz" in f.f_locals):
            q = (f.f_locals["x"], f.f_locals.get("zz", f.f_locals.get("z")))
            for i, w in enumerate(self.marks):
                if all(np.ndim(v) == 0 for v in q) and len(w) == 2 and tuple(w) == q: return i + 1
        for name in ("i", "j"):
            if (c, name) in self.pairs and type(f.f_locals.get(name)) is int: return f.f_locals[name] % len(self.marks) + 1
        return 0
    pairs = ()
    def face(self, pts, colour, n=None, lit=True, key=None):
        p = np.array(pts, float); two = n is None
        if not two:
            n = np.array(n, float)
            if n @ n < 1e-18: two = True
            elif np.cross(p[2] - p[0], p[3] - p[1]) @ n < 0: p = p[::-1]                     # the winding says which side is outside
        c = self.tint(colour, n, lit)
        if key: self.put(FACE, [p, key[0], [key[1]]], [c])
        else: self.put(FACE2 if two else FACE, [p], [c])
    def plate(self, pts, colour, lit=True):
        p = np.array([P.V(x) for x in pts]); n = np.cross(p[2] - p[0], p[3] - p[1])
        if n @ n > 1e-12: self.put(PLATE, [p], [self.tint(colour, n, lit), self.tint(colour, -n, lit)])
    def blend(self, pts, colours, n):
        p = np.stack(pts); n = P.unit(n); k = .62 + .38 * max(0, n @ P.SUN); q = [self.rgba(c, k) for c in colours]; q = [int(r[3] + .5) << 24 | int(r[0] + .5) << 16 | int(r[1] + .5) << 8 | int(r[2] + .5) for r in q]
        if np.cross(p[2] - p[0], p[3] - p[1]) @ n < 0: p, q = p[::-1], q[::-1]
        self.put(FACE, [p], q)
    def box(self, c, ax, ay, az, colour, lit=True):
        c, A = P.V(c), [P.V(ax), P.V(ay), P.V(az)]
        if type(self.__dict__.get("face")) is not type(None):                               # the effect changed how a face is shaded (winterfang's cool): six faces with that shade
            for i in range(3):
                n, u, v = A[i], A[(i + 1) % 3], A[(i + 2) % 3]
                for s in (1, -1): self.face([c + s * n - u - v, c + s * n + u - v, c + s * n + u + v, c + s * n - u + v], colour, s * n, lit)
            return
        self.put(BOX, [c, *A], [self.tint(colour, s * n, lit) for n in A for s in (1, -1)])
    def cube(self, c, half, colour, lit=True): self.box(c, (half, 0, 0), (0, half, 0), (0, 0, half), colour, lit)
    def bar(self, a, b, half, colour, lit=True):
        a, b = P.V(a), P.V(b); d = (b - a) / 2
        if d @ d > 1e-6: x, y = self.across(d); self.box((a + b) / 2, d, x * half, y * half, colour, lit)
    def gem(self, c, up, half, length, colour, turn=0., lit=True):
        c, u = P.V(c), P.unit(up); x, y = self.across(u); X, Y = (x * math.cos(turn) + y * math.sin(turn)) * half, (-x * math.sin(turn) + y * math.cos(turn)) * half
        if "face" in self.__dict__:
            ring = [c - u * length / 6 + q for q in (X, Y, -X, -Y)]
            for tip in (c + u * length / 2, c - u * length / 2):
                for k in range(4): p, q = ring[k], ring[(k + 1) % 4]; n = np.cross(q - p, tip - p); n = n if n @ ((p + q) / 2 - c) > 0 else -n; self.face([p, q, tip, tip], colour, n, lit)
            return
        ring, cols = [c - u * length / 6 + q for q in (X, Y, -X, -Y)], []
        for tip in (c + u * length / 2, c - u * length / 2):
            for k in range(4): p, q = ring[k], ring[(k + 1) % 4]; n = np.cross(q - p, tip - p); cols.append(self.tint(colour, n if n @ ((p + q) / 2 - c) > 0 else -n, lit))
        self.put(GEM, [c, u * length / 2, X, Y], cols)
    def ring(self, c, axis, r, thick, colour, segs=20, lit=True):
        if r > .01 and thick > .001: self.put(RING, [c, P.unit(axis), [r, thick]], [colour], segs, int(lit))
    def eye_ring(self, c, r, thick, colour, segs): self.put(EYE_RING, [c, [r, thick]], [colour], segs)
    def ball(self, c, r, colour, middle=1., rim=1., rings=4, segs=14):
        if r > .01: self.put(BALL, [c, [r, middle, rim]], [colour], segs, rings)
    def rim(self, c, r, colour, segs):
        if r > .01: self.put(RIM, [c, [r]], [colour], segs)
    def glow(self, c, size, colour, strength=1.): self.put(GLOW, [c, [size, strength]], [colour])
    def glow_line(self, a, b, width, colour, strength=1.): self.put(LINE, [a, b, [width, strength]], [colour])

def load(path):
    """the effect module, its helpers patched on the way in"""
    folder = os.path.dirname(path); sys.path.insert(0, folder); used = set()
    class Finder:
        def find_spec(self, name, where=None, target=None):
            f = os.path.join(folder, name + ".py"); return importlib.util.spec_from_file_location(name, f, loader=Loader(name, f)) if os.path.isfile(f) else None
    class Loader(importlib.machinery.SourceFileLoader):
        def get_code(self, name):
            src = open(self.path, encoding="utf8").read(); base = os.path.basename(self.path)
            for old, new in PATCH.get(base, ()): assert src.count(old) >= 1, (base, old); src = src.replace(old, new); used.add(base)
            if PLATE_FN in src: src = src.replace(PLATE_FN, PLATE_FN + "\n    return m.plate(pts, colour, lit)")
            return compile(src, self.path, "exec")
    sys.meta_path.insert(0, Finder()); name = os.path.basename(path)[:-3]; return importlib.import_module(name)

def euler(r):
    """preview pose [forward, outward, twist] to a ModelPart's xRot, yRot, zRot (it turns by Rz * Ry * Rx, y down, z back)"""
    S = np.diag((1., -1., -1.)); R = S @ P.turn(r) @ S; y = math.asin(max(-1, min(1, -R[2, 0])))
    if abs(R[2, 0]) > .9999: return 0., y, math.atan2(-R[0, 1], R[1, 1])
    return math.atan2(R[2, 1], R[2, 2]), y, math.atan2(R[1, 0], R[0, 0])

LIMBS = ("arm_r", "arm_l", "leg_r", "leg_l", "head", "body")
smooth = lambda x: (lambda x: x * x * (3 - 2 * x))(max(0., min(1., x)))
# what the preview sheet did with the follower itself: (the limbs, turns of its named groups in degrees)
FOLLOWER = {"primordial_first_fire_breath": lambda e, t: (None, e.turns(t)),
            "firstdawn_lotus_of_first_light": lambda e, t: (lambda p: ({**p, **{a: [p[a][0], 0, 16 - 3.5 * (p[a][0] - 50) / 27] for a in ("arm_r", "arm_l")}}, {}))(e.pose0(t))}      # both hands stay at the lotus while they lift it

# the staffs stand upright in the hand now: arm and shaft angle at rest. A cast starts and ends there, and the shaft stays upright (62 to 98 degrees) while the arm moves; was = the shaft angle a blow was drawn with; a pose with its own "wrist" uses that.
# A third number = the twist of the weapon in its look file: the fist then also rolls the shaft, so that the decorated face keeps looking forward (or up, when it is levelled) while the arm turns in
HOLD = {"ember_archmage": ((44, 0, -48), 49, 42), "cinder_sage": ((46, 8, -24), 60), "war_doll": ((52, 0, -52), 59, 38), "gale_lancer": ((46, 6, -10), 100), "hollow_star": ((62, 10, 0), 100), "fenrir": ((24, 8, 0), 118)}
def in_fist(tilt, more, roll):
    """the shaft leans on by `more` degrees after it has rolled round itself: as the xRot, yRot, zRot of a ModelPart, in degrees"""
    if not roll: return more, 0, 0
    a, t, o = np.radians((more, tilt, -roll)); X = np.array([[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]]); u = np.array((0, -math.cos(t), -math.sin(t))); K = np.array([[0, -u[2], u[1]], [u[2], 0, -u[0]], [-u[1], u[0], 0]]); R = X @ (np.eye(3) + math.sin(o) * K + (1 - math.cos(o)) * K @ K)
    return tuple(math.degrees(x) for x in (math.atan2(R[2, 1], R[2, 2]), math.asin(max(-1, min(1, -R[2, 0]))), math.atan2(R[1, 0], R[0, 0])))
def staff(card, was=None, low=62, high=98, back=-180):
    def at(e, t):
        p, (rest, tilt, *face) = e.pose0(t), HOLD[card]; k = smooth(t / 6) * (1 - smooth((t - e.DURATION + 6) / 6)); arm = [a + (b - a) * k for a, b in zip(rest, (max(back, p["arm_r"][0]), *p["arm_r"][1:]))]; rise = arm[0] + 90 - tilt; hold = p.get("wrist", was)
        return {**p, "arm_r": arm}, {"weapon": in_fist(tilt, (hold - tilt) * k if hold else rise - max(min(low, rest[0] + 90 - tilt), min(high, rise)), 90 + arm[2] - face[0] if face else 0)}
    return at
FOLLOWER |= {"totality_path_of_totality": lambda e, t: (e.pose0(t), e.turns(t)), **{n: staff("ember_archmage") for n in ("ember_caldera_throne", "ember_cinder_ward", "ember_great_phoenix_dive")}, **{n: staff("cinder_sage") for n in ("burning_pages", "pyre_of_the_last_library", "smoulder_ward")},
             **{n: staff("hollow_star") for n in ("hollow_galaxy_rain", "hollow_firmament", "hollow_hollow_sun_pull", "hollow_orbit_ring_ward")},
             "judgement_lance": staff("war_doll"), "annihilation_glaive": staff("war_doll", 101), "wing_dive": staff("war_doll", 101), **{n: staff("gale_lancer", 100) for n in ("cavalry_charge", "gale_spiral", "tempest_impale")},
             **{n: staff("fenrir", None, -10, 112, -30) for n in ("gleipnir_hunt_leap", "gleipnir_ragnarok_hunt", "gleipnir_spectral_lunge")}}      # his two-block sabre: never lower than 10 degrees under level (it would cut the ground), never far back over the head

# the three archers hold, aim and shoot their bows the way _archers/archer.py works out
ARCHERS = ("heavenpiercer_breach_of_heaven", "cosmic_barrage", "meteor_constellation", "rift_step", "veil_palace_garden", "veil_petal_arrow_rain", "veil_veil_of_light", "veil_veil_step")

def poses(e, n):
    """per limb the angles at every tick (unwrapped so the game can slide between them), the lift of the whole body, and which worn pieces are away while the effect shows them big"""
    if not hasattr(e, "pose"): return [], [0.] * (n + 1), []
    all_ = [e.pose(t) or {} for t in range(n + 1)]; out = []
    for i, l in enumerate(LIMBS):
        if not any(l in p for p in all_): continue
        rows = []
        for p in all_:
            r = list(p.get(l, (0, 0, 0))); r = [float(x) for x in r[:3]] + [0.] * (3 - len(r))
            if l.endswith("_l"): r[1], r[2] = -r[1], -r[2]
            rows.append(euler(r))
        out.append((i, np.unwrap(np.array(rows), axis=0)))
    lift = [float(p["root"][0]) if "root" in p else 0. for p in all_]; H = getattr(e, "HIDE", None); H = None if isinstance(H, int) else H; away = {}      # one effect has a colour of that name
    for t in range(n + 1):
        for g in (H(t) if callable(H) else H[2] if H and H[0] <= t <= H[1] else ()): away.setdefault(g, []).append(t)
    if hasattr(e, "SENT"): away["lantern"] = [t for t in range(n + 1) if e.SENT(t)]
    return out, lift, [(g, min(v), max(v)) for g, v in away.items() if v]

def keys(rows, tol):
    """the ticks that must be kept so that straight lines between them stay within tol"""
    keep, i = [0], 0
    while i < len(rows) - 1:
        j = i + 1
        while j + 1 < len(rows) and j + 1 - i <= 200:
            k = np.arange(i + 1, j + 1)[:, None]; w = (k - i) / (j + 1 - i)
            if (np.abs(rows[i] * (1 - w) + rows[j + 1] * w - rows[i + 1:j + 1]) > tol).any(): break
            j += 1
        keep.append(j); i = j
    return keep

def run(e, t, marks, pairs):
    m = Rec(marks); m.pairs = pairs; e.effect(m, t); return m.shapes

def bake(name):
    path, z, rigid, flags = E[name]; e = load(os.path.join(ART, path)); n = e.DURATION; marks = None; pairs = (("effect", "i"), ("path", "i"), ("effect", "j"), ("effect", "x")) if name in ("burning_pages", "cosmic_barrage") else (("effect", "x"),)
    if name in MARKS: marks = getattr(e, MARKS[name]); marks = [marks] if MARKS[name] == "ALLY" else list(marks)
    if name == "sovereign_sword_rain": z, rigid = -e.STAND[2], 99; move = np.array((0, 0, z))
    else: move = None
    if name == "lunar_eclipse": z = float(e.SPOT[2])
    if name in ARCHERS: sys.path.insert(0, os.path.join(ART, "_archers")); import archer; rows = archer.ready(name, e); FOLLOWER[name] = lambda e, t: rows[int(t)]
    tracks = {}
    for t in range(n + 1):
        for key, (kind, a, b, mark, nums, cols) in run(e, float(t), marks, pairs).items():
            if move is not None:
                nums = nums.copy(); k = {FACE: 4, FACE2: 4, PLATE: 4, LINE: 2}.get(kind, 1)
                for i in range(k): nums[3 * i:3 * i + 3] += move
                if kind == FACE and len(nums) > 12: nums[12:15] += move
            tr = tracks.setdefault((key, len(nums)), []); 
            if tr and tr[-1][-1][0] != t - 1: tr.append([])
            if not tr: tr.append([])
            tr[-1].append((t, kind, a, b, mark, nums, cols))
    turns = {}
    if name not in FOLLOWER and hasattr(e, "turns"): FOLLOWER[name] = lambda e, t: (e.pose0(t) if e.pose0 else {}, e.turns(t))      # an effect file may say itself how the named groups of the look turn
    if name in FOLLOWER:
        e.pose0 = getattr(e, "pose", None); all_ = [FOLLOWER[name](e, float(t)) for t in range(n + 1)]
        if all_[0][0]: e.pose = lambda t: all_[t][0]
        for q in all_[0][1]: turns[q] = np.array([a[1][q] for a in all_], float) if q == "draw" else np.unwrap(np.radians([a[1][q] for a in all_]), axis=0)      # a turn in the model's own space is a ModelPart turn as it stands. "draw" is no turn: how far the bow is drawn 0..1, arrow on the string 0 / 1
    w = io.BytesIO(); W = lambda f, *v: w.write(struct.pack(">" + f, *v)); limbs, lift, away = poses(e, n)
    W("Bhffb", 1, n, z, rigid if z else 0, flags | (TURNS if turns else 0)); places = [] if marks is None else [(float(p[0]), float(p[-1] if len(p) != 3 else p[2])) for p in marks]; W("b", len(places)); [W("ff", *p) for p in places]
    W("b", len(limbs))
    for i, rows in limbs: W("b", i); [W("hhh", *(int(round(max(-32, min(32, x)) * 1000)) for x in r)) for r in rows]
    W("b", int(any(lift))); any(lift) and [W("h", int(round(x * 1000))) for x in lift]
    W("b", len(away)); [(W("b", len(g)), w.write(g.encode()), W("hh", a, b)) for g, a, b in away]
    if turns: W("b", len(turns)); [(W("b", len(g)), w.write(g.encode()), [W("hhh", *(int(round(x * 1000)) for x in r)) for r in rows]) for g, rows in turns.items()]
    runs = [r for v in tracks.values() for r in v]; runs.sort(key=lambda r: r[0][0]); W("H", len(runs)); total = 0
    for r in runs:
        t0, kind, a, b, mark, nums, cols = r[0]; X = np.stack([q[5] for q in r]); C = np.array([[c >> s & 255 for c in q[6] for s in (24, 16, 8, 0)] for q in r], float)
        big = max(1e-3, np.abs(X).max()); scale = big / 32000; keep = keys(np.concatenate([X / .006, C / 5], 1), 1.); total += len(keep)
        W("bbbbbbBhBf", kind, a, b, max(q[4] for q in r), len(nums), len(cols), t0, 0, len(keep), scale)
        w.write(bytes(r[k][0] - t0 for k in keep)); Q = np.round(X[keep] / scale).astype(int); w.write(np.diff(Q, axis=0, prepend=0).astype("int64").astype(np.uint16).astype(">u2").T.tobytes())       # wraps round on purpose: the reader adds up in 16 bits
        w.write(np.diff(C[keep].astype(int), axis=0, prepend=0).astype("int64").astype(np.uint8).T.tobytes())
    os.makedirs(OUT, exist_ok=True); data = gzip.compress(w.getvalue(), 9, mtime=0); open(os.path.join(OUT, name + ".fx.gz"), "wb").write(data)
    lone = sum(len(r) == 1 for r in runs); print(f"{name:32s} {n:3d} ticks {len(runs):5d} tracks ({lone} of one tick) {total:6d} keys {len(data) // 1024:4d} KB  marks {sorted({q[4] for r in runs for q in r})} limbs {[LIMBS[i] for i, _ in limbs]} away {[a for a, _, _ in away]}", flush=True)

if __name__ == "__main__":
    names = sys.argv[1:] or list(E)
    if len(names) == 1: bake(names[0])
    else:                                                    # one process each: many followers call their helper file the same
        from concurrent.futures import ThreadPoolExecutor
        def one(n): r = subprocess.run([sys.executable, "-B", os.path.abspath(__file__), n], capture_output=True, text=True); return n, r
        bad = 0
        with ThreadPoolExecutor(6) as pool:
            for n, r in pool.map(one, names): print(r.stdout.strip() if r.returncode == 0 else f"FAIL {n}: {r.stderr.strip()[-600:]}", flush=True); bad += r.returncode != 0
        sys.exit(bad > 0)
