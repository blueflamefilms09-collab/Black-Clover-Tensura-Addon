package com.newuniverse.nusmp.skill.kit;

import com.newuniverse.nusmp.skill.KitEngine;
import com.newuniverse.nusmp.skill.kit.KitSpec.Active;
import com.newuniverse.nusmp.skill.kit.KitSpec.Arch;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The kit moves that have an approved effect of their own (docs/owner/art/follower_rework, baked by tools/followers/bake_fx.py). One shape, {@link VfxShape#FOLLOWER_FX}, carries all of them: the move and up to four
 * entities the effect marks ride in the seed and the colour. One packet per cast, also for a volley. Common code: the server packs, the client unpacks.
 */
public final class FollowerFx {
    private FollowerFx() {}

    /** Every move with its length in ticks. The order is the number on the wire: append only. */
    private static final String TABLE =
            "ribbon_lash:34 aurora_curtain:40 aurora_borealis_blessing:52 burning_pages:44 pyre_of_the_last_library:64 smoulder_ward:56 clockface_bulwark:64 grand_chime:58 mainspring_release:40 "
            + "sovereign_court_of_blades:84 sovereign_falling_decree:74 sovereign_gravewalk:46 sovereign_sword_rain:90 dawn_aegis_of_morning:44 dawn_eternal_daybreak:60 dawn_judgement_beam:56 "
            + "ember_caldera_throne:100 ember_cinder_ward:52 ember_great_phoenix_dive:60 gleipnir_hunt_leap:40 gleipnir_ragnarok_hunt:80 gleipnir_spectral_lunge:48 cavalry_charge:34 gale_spiral:36 "
            + "tempest_impale:46 hollow_galaxy_rain:92 hollow_firmament:80 hollow_hollow_sun_pull:96 hollow_orbit_ring_ward:48 bulwark_gate_of_judgement:46 bulwark_sigil_shockwave:52 "
            + "bulwark_fortress_stands:64 bulwark_tide_breaker:42 eclipse_step:30 lunar_eclipse:52 moonlit_waltz:40 avalanche_fall:46 fault_line:34 monolith_stance:40 veil_palace_garden:100 "
            + "veil_petal_arrow_rain:84 veil_veil_of_light:70 veil_veil_step:40 cosmic_barrage:46 meteor_constellation:76 rift_step:27 annihilation_glaive:58 judgement_lance:44 wing_dive:34 "
            + "winter_hoarfrost_leap:38 winter_maw_bite:46 winter_white_hunt:80 "
            + "wtree_the_tree_still_stands:80 totality_path_of_totality:90 heavenpiercer_breach_of_heaven:46 primordial_first_fire_breath:84 firstdawn_lotus_of_first_light:66 wtree_the_tree_goes_home:36 "
            + "hearthguard_open_grate:36 hearthguard_brick_by_brick:34 hearthguard_coal_scuttle:40 hearthguard_mind_the_door:30 hearthguard_chimney_smoke:60 hearthguard_red_poker:32 hearthguard_fireside_stand:70 "
            + "thornbow_briar_shot:34 thornbow_three_wild_roses:40 thornbow_snare_root:50 thornbow_hedge_gap:30 thornbow_thistledown:44 thornbow_berry_poultice:46 thornbow_bramble_volley:74 "
            + "dusk_moth_light:48 dusk_shepherds_hook:44 dusk_nine_candles:44 dusk_long_shadow:40 dusk_lullaby:56 dusk_stole_of_mercy:48 dusk_lantern_of_dusk:76 "
            + "ironvine_riposte:24 ironvine_basket_guard:44 ironvine_trellis_step:30 ironvine_garden_shears:34 ironvine_creeping_runner:46 ironvine_wreath_of_blades:42 ironvine_iron_bloom:70 "
            + "sparkwright_test_discharge:28 sparkwright_twin_coils:54 sparkwright_magnet_trick:50 sparkwright_loose_screws:36 sparkwright_short_circuit:40 sparkwright_spring_boots:28 sparkwright_overcharged_orb:74 "
            + "mistwalker_rain_bolt:32 mistwalker_fog_bank:62 mistwalker_curtain_of_rain:50 mistwalker_reed_step:30 mistwalker_three_drops:40 mistwalker_heron_strike:52 mistwalker_fogline_shot:70 "
            + "emberwing_trimmed_wick:34 emberwing_feather_fuses:44 emberwing_ember_wake:30 emberwing_flint_and_steel:38 emberwing_lantern_of_wings:50 emberwing_thermal:48 emberwing_falling_embers:76 "
            + "frostweaver_running_stitch:36 frostweaver_snow_globe:62 frostweaver_cross_stitch:38 frostweaver_frost_shawl:50 frostweaver_skaters_figure:30 frostweaver_warp_and_weft:46 frostweaver_winters_weave:78 "
            + "sunpetal_sunflower_field:80 sunpetal_golden_pour:48 sunpetal_seed_spitter:36 sunpetal_turning_heads:58 sunpetal_bee_line:38 sunpetal_honeycomb_shelter:54 sunpetal_petal_parasol:48 "
            + "ravenshot_unkindness_of_ravens:78 ravenshot_black_quill:32 ravenshot_thiefs_errand:46 ravenshot_one_feather_falls:54 ravenshot_dead_tree_roost:60 ravenshot_folded_cloak:30 ravenshot_shiny_thing:52 "
            + "granite_quarry_blow:36 granite_runaway_millstone:44 granite_keystone_drop:54 granite_purple_vein:44 granite_lions_greeting:50 granite_the_old_road:32 granite_lion_of_the_mountain:82 "
            + "fandance_opening_bow:32 fandance_borrowed_fan:40 fandance_peacocks_eyes:44 fandance_sash_draw:42 fandance_behind_the_fan:46 fandance_turn_on_one_foot:30 fandance_nine_fan_waltz:78 "
            + "runebound_underline:34 runebound_ink_blot:52 runebound_bookmark:30 runebound_in_brackets:38 runebound_dust_jacket:50 runebound_pop_up_chapter:56 runebound_unwritten_page:82 "
            + "ember_phoenix_dart:36 ember_crown_flare:44 ember_pyre_lance:46 ember_meteor_rain:70 ember_phoenix_dive:52 ember_flame_wall:62 ember_phoenix_tears:60 "
            + "ember_inferno_chain:46 ember_phoenix_nova:66 ember_rebirth_flame:72 gleipnir_snap:48 gleipnir_lightning_maw:52 gleipnir_glacial_claw:38 gleipnir_aurora_howl:64 "
            + "gleipnir_fang_storm:44 gleipnir_chain_lash:30 gleipnir_rending_pounce:32 gleipnir_frost_howl:50 gleipnir_storm_fang:40 gleipnir_gjallar_howl:54 gleipnir_iron_fang_bite:34 "
            + "gleipnir_skolls_chase:34 gleipnir_ice_spear_rain:56 gleipnir_chain_web:58 gleipnir_chain_snap_nova:72 gleipnir_fenrir_unleashed:60 gleipnir_storm_and_blizzard:86 gleipnir_ragnarok_bolts:70 "
            + "gleipnir_world_ending_howl:90 firstdawn_dewdrop_mending:48 firstdawn_sepal_shelter:56 firstdawn_ribbon_glide:36 firstdawn_glass_petal_fan:42 firstdawn_six_slow_feathers:58 firstdawn_lily_pad_path:56 "
            + "firstdawn_rosy_horizon:50 firstdawn_undertow_of_roots:58 firstdawn_morning_bell:62 firstdawn_quiet_pond:74 firstdawn_the_hour_before_sunrise:100 firstdawn_one_petal_each:56 firstdawn_crown_of_cut_glass:48 "
            + "firstdawn_wings_drawn_close:56 firstdawn_slow_sunrise:66 firstdawn_lantern_for_the_lost:60 firstdawn_season_of_falling_petals:70 firstdawn_stillness_of_the_pond:72 firstdawn_the_dawn_waits_for_you:72 firstdawn_nightfall_undone:72 "
            + "firstdawn_arms_of_the_morning:78 piston_punch:36 steam_vent_burst:50 clock_face_ram:38 gear_barrage:46 overclock:62 titans_descent:84 "
            + "winding_wall:76 "
            + "hollow_dead_star_bolt:38 hollow_constellation_snare:56 hollow_void_step:32 hollow_black_hole:64 hollow_meteor_swarm:66 hollow_singularity_lance:42 hollow_star_tether:46 "
            + "hollow_eclipse:74 hollow_nova_collapse:56 hollow_starfall_beam:58 hollow_rift_gate:60 hollow_lens_ring:54 hollow_gravity_mine:62 hollow_constellation_seal:58 "
            + "hollow_sun_nova:76 hollow_dark_corona:80 hollow_galactic_mending:72 hollow_crack_of_stars:64 wtree_elderroot_fist:40 wtree_rootbound_hold:58 wtree_moss_mantle:54 "
            + "wtree_saplings_gift:58 wtree_year_ring_wall:66 wtree_river_cleave:48 wtree_skipping_slice:42 wtree_felling_blow:58 wtree_root_drag:56 wtree_canopy_rest:66 "
            + "wtree_grove_without_axes:90 wtree_antler_charge:38 wtree_falling_bough:46 wtree_thornwood_volley:48 wtree_shoulder_falls:66 wtree_grudge_seed:58 wtree_taproot_eruption:78 "
            + "wtree_crownfall:84 wtree_flood_of_ages:78 wtree_first_rain:84 wtree_ring_of_winter:84 totality_falling_phase:48 totality_shadow_dial:62 totality_sliver_shield:50 "
            + "totality_between_two_lights:36 totality_corona_lash:42 totality_black_noon:56 totality_shard_rosary:50 totality_tide_tug:56 totality_bracelet_of_dusk:60 totality_sunspot_bloom:54 "
            + "totality_noon_without_sun:90 totality_halfway_mirror:54 totality_moonrise_steps:58 totality_pale_tide_mending:66 totality_gilded_orrery:62 totality_the_moon_comes_down:74 totality_crownlight_sentence:76 "
            + "totality_coronal_throne:84 totality_diamond_ring:70 totality_day_given_back:78 totality_two_skies_collide:84 "
            + "heavenpiercer_white_shaft:38 heavenpiercer_covey_of_quills:44 heavenpiercer_updraft_vault:36 heavenpiercer_pinion_screen:54 heavenpiercer_stooping_talon:50 heavenpiercer_moulting_gale:44 heavenpiercer_jesses_of_light:52 "
            + "heavenpiercer_circling_hunt:50 heavenpiercer_pinned_shadow:58 heavenpiercer_preening_calm:62 heavenpiercer_highest_perch:90 heavenpiercer_plucked_note:46 heavenpiercer_two_headed_shot:46 heavenpiercer_ground_the_sky:60 "
            + "heavenpiercer_red_banner:62 heavenpiercer_threaded_needle:48 heavenpiercer_hail_of_panes:70 heavenpiercer_hole_in_the_blue:74 heavenpiercer_mantling_wings:76 heavenpiercer_sun_in_the_claws:82 heavenpiercer_thousand_quill_dawn:72 "
            + "primordial_hoard_cleave:42 primordial_wingclap:46 primordial_low_flight:36 primordial_shed_hide:56 primordial_tail_reaper:50 primordial_crossed_claws:40 primordial_coal_spit:46 "
            + "primordial_jaw_snare:52 primordial_king_silencer:58 primordial_hoard_warmth:66 primordial_nest_of_dusk:90 primordial_moonfall_bite:58 primordial_shard_flock:50 primordial_tidal_grip:56 "
            + "primordial_crescent_guard:54 primordial_pearl_fang:42 primordial_kindle_the_age:62 primordial_last_ember:74 primordial_true_shape:84 primordial_dead_crowns:76 primordial_age_coil:84 "
            + "bulwark_gate_slam:40 bulwark_bannerfall:58 bulwark_sigil_wall:54 bulwark_rubble_quake:50 bulwark_bash:38 bulwark_bannerstorm:62 bulwark_siege_breaker:54 "
            + "bulwark_rampart:62 bulwark_retaliation_pulse:50 bulwark_barricade_line:58 bulwark_guardians_vow:60 bulwark_shatter_ground:46 bulwark_siege_horn:52 bulwark_gate_sigil:72 "
            + "bulwark_walls_challenge:74 bulwark_tide_pushback:76 bulwark_kneel_and_hold:76 bulwark_shadow_breaker:70 "
            + "harpooner_krakens_anchor:92 harpooner_whalefall:88 harpooner_the_wreck_sails_again:80 harpooner_fathomtooth:46 harpooner_anglers_lamp:62 harpooner_drift_net:54 "
            + "harpooner_diving_bell:56 harpooner_manta_ride:34 harpooner_reef_in_bloom:52 harpooner_hook_and_line:48 stormcaller_coronation_storm:96 stormcaller_thrown_by_hand:74 "
            + "stormcaller_throne_of_weather:80 stormcaller_first_strike:42 stormcaller_a_cloud_each:50 stormcaller_kettledrum_march:50 stormcaller_gilded_cage:54 stormcaller_cloud_carriage:36 "
            + "stormcaller_the_weathercock_turns:60 stormcaller_kite_and_key:46 vestal_house_call:56 vestal_burnt_offerings:46 vestal_temple_censer:62 vestal_burning_sleeves:42 "
            + "vestal_lifted_by_the_shoulders:36 vestal_eggshell:56 vestal_sky_lanterns:56 vestal_ashes_sing_again:100 vestal_nest_of_a_thousand_years:84 vestal_seven_tail_feathers:78 "
            + "juggernaut_glass_mountain_fist:94 juggernaut_curtain_of_fire_fountains:78 juggernaut_seven_black_pillars:82 juggernaut_kilnfist:42 juggernaut_aim_at_me:54 juggernaut_broken_shackles:52 "
            + "juggernaut_blown_glass:58 juggernaut_red_river_road:38 juggernaut_thin_crust:50 juggernaut_lava_bomb:56 ronin_one_breath_one_cut:90 ronin_the_shadow_draws_too:84 "
            + "ronin_thousand_gates:64 ronin_half_a_moon:40 ronin_tall_grass:60 ronin_the_shadow_leaves_first:32 ronin_the_mask_mends:52 ronin_five_cuts_one_sound:42 "
            + "ronin_bamboo_waits:46 ronin_lilies_at_the_roadside:50 artificer_a_star_on_the_anvil:98 artificer_the_bull_steps_down:82 artificer_pour_the_night:80 artificer_struck_while_hot:40 "
            + "artificer_lucky_iron:44 artificer_the_quenching_trough:58 artificer_drawn_wire:44 artificer_pocket_observatory:58 artificer_bellows_jump:36 artificer_big_tongs:50 "
            + "templar_the_shoulder_bites_first:44 templar_the_breath_in_the_box:54 templar_trap_for_something_bigger:58 templar_roll_call_of_the_order:64 templar_along_the_backbone:40 templar_one_barrel_of_dragon_oil:52 "
            + "templar_the_string_breaks:46 templar_last_dragons_fall:110 templar_bolt_for_a_dragon:84 templar_every_scale_they_ever_took:80 archon_eye_of_the_tempest:112 archon_serpent_made_of_weather:86 "
            + "archon_old_north_wind:80 archon_one_column_then_the_next:56 archon_it_rains_upwards:62 archon_storm_kept_in_jars:48 archon_rainbow_out_of_turn:38 archon_wool_of_the_golden_ram:60 "
            + "archon_a_windmill_no_hill:64 archon_the_lyre_plays_itself:56 oracle_garden_without_winter:116 oracle_something_hungry_grows_here:84 oracle_the_owl_already_knows:86 oracle_two_leaves_open:58 "
            + "oracle_an_apple_each:52 oracle_maple_keys:50 oracle_fairy_ring_after_rain:64 oracle_beanstalk_in_a_hurry:50 oracle_one_leaf_carries:38 oracle_under_the_willow:64 "
            + "huntress_put_out_the_lanterns:46 huntress_a_bat_for_every_hat:46 huntress_snare_with_silver_bells:58 huntress_a_black_cat_crosses:38 huntress_hunters_blind:56 huntress_moon_in_the_well:62 "
            + "huntress_twelve_arrows_at_midnight:54 huntress_night_without_moon:108 huntress_pull_down_the_sky:86 huntress_the_moon_swings_low:78 titan_the_walls_remember:114 titan_the_aqueduct_comes_down:88 "
            + "titan_the_buried_head_speaks:84 titan_the_hand_says_no:46 titan_ram_for_the_gate:54 titan_one_foot_of_the_colossus:52 titan_hourglass_of_ash:66 titan_drawbridge_up:58 "
            + "titan_a_statue_falls_over:50 titan_masks_of_the_old_theatre:52 lancer_comet_charge:104 lancer_the_chandelier_comes_down:86 lancer_last_ride_of_the_carousel:88 lancer_twelve_paces_of_crystal:42 "
            + "lancer_swan_in_a_paper_crown:40 lancer_handful_of_sugar_stars:44 lancer_the_music_box_opens:62 lancer_kaleidoscope:60 lancer_firework_with_a_heart:54 lancer_first_prize_for_everyone:54 "
            + "club_quake:44 boulder_toss:46 shield_bash:34 stonewall_bellow:52 crescent_rend:42 waxing_flourish:44 "
            + "waning_flurry:46 full_moon_reverie:62 gust_thrust:38 leaf_blade_rain:46 cyclone_ring:50 winds_blessing:58 "
            + "ember_bolt:42 falling_sparks:52 ash_storm:60 rekindle:60 silver_tray_draught:62 healing_draught:48 "
            + "lantern_flash:50 cleansing_tea:66 dark_star_arrow:44 star_shot:34 triple_constellation:50 void_net:60 "
            + "singularity_arrow:56 event_horizon:96 star_eater_arrow:88 halo_blade_orbit:46 glaive_sweep:44 halo_ring_throw:50 "
            + "cathedral_light:58 six_wing_tempest:56 halo_convergence:92 resurrection_core:88 dawn_daybreak_cleave:44 dawn_wingbeat_charge:36 "
            + "dawn_sunlance_volley:48 dawn_radiant_smite:50 dawn_solar_flare:46 dawn_rally_of_dawn:66 dawn_lightbringers_verdict:48 dawn_morning_star_dive:54 "
            + "dawn_sunrise_reckoning:92 dawn_solar_crown:88 winter_fang_rend:40 winter_howl_of_the_white:52 winter_glacier_fang_slash:38 winter_frost_barrage:50 "
            + "winter_blizzard_circle:64 winter_pounce_rend:44 winter_ice_prison:62 winter_pack_call:60 winter_eternal_frost:92 winter_winters_judgement:90 "
            + "sovereign_crimson_edge:42 sovereign_blade_crown:46 sovereign_bloody_decree:54 sovereign_sanguine_stride:34 sovereign_sword_stair:50 sovereign_crimson_sky_cleave:52 "
            + "sovereign_throne_rift:58 sovereign_execution_verdict:56 sovereign_veil_of_crimson_mist:62 sovereign_blood_tithe:56 sovereign_thousand_cut:46 sovereign_blood_banner:66 "
            + "sovereign_red_moon_slash:58 sovereign_subjugation_order:58 sovereign_crown_storm:90 sovereign_blade_throne:94 sovereign_throne_impact:88 sovereign_last_command:90 "
            + "veil_petal_shot:42 veil_pearl_mirror:56 veil_rosebloom_heal:58 veil_light_woven_volley:58 veil_rose_thorn_snare:52 veil_silver_veil_dance:42 "
            + "veil_moonbeam_arrow:40 veil_pearl_rain:52 veil_mirror_lake:74 veil_veil_cage:56 veil_rain_of_blossoms:62 veil_dancing_arrow:56 "
            + "veil_silver_gale:48 veil_crown_mirage:60 veil_full_moon_draw:90 veil_petal_storm:88 veil_moonlit_mending:92 veil_empress_stun:86";
    public static final int MARKS = 4;
    private static final int BITS = 19, MASK = (1 << BITS) - 1;

    /** {@code active} is null while the move has its effect but its follower has no kit yet: then only /multiverse gacha effect plays it. */
    public record Move(int index, String id, Active active, int rgb, int ticks) {}
    private static final Map<String, Move> BY_ID = new LinkedHashMap<>();
    private static final List<Move> MOVES = new ArrayList<>();

    static {
        Map<String, Active> actives = new LinkedHashMap<>();
        Map<String, Integer> rgb = new LinkedHashMap<>();
        for (KitSpec.Kit k : KitCatalog.ALL) for (KitSpec.Row r : k.rows()) for (Active a : r.actives()) { actives.putIfAbsent(a.id(), a); rgb.putIfAbsent(a.id(), k.rgb()); }
        for (String e : TABLE.split(" ")) {
            String id = e.substring(0, e.indexOf(':'));
            Move m = new Move(MOVES.size(), id, actives.get(id), rgb.getOrDefault(id, 0xFFFFFF) | 0xFF000000, Integer.parseInt(e.substring(id.length() + 1)));
            MOVES.add(m);
            BY_ID.put(id, m);
        }
    }

    public static List<Move> moves() { return MOVES; }
    public static Move of(String active) { return BY_ID.get(active); }
    /** The move a packet is about, or null when it names none (a newer server). */
    public static Move move(VfxPayload p) { if (p.shape() == VfxShape.PARTY_FX.ordinal()) return com.newuniverse.nusmp.skill.PartyFx.move(p.seed());
        int i = (int) (p.seed() & 63) | p.color() >>> BITS << 6;      // the rest of the number sits above mark 0 in the colour
        return i < MOVES.size() ? MOVES.get(i) : null; }
    /** The low bits of the id of mark {@code n}, 0 = none. */
    public static int mark(VfxPayload p, int n) { return n == 0 ? p.color() & MASK : (int) (p.seed() >>> 6 + (n - 1) * BITS) & MASK; }
    public static boolean is(Entity e, int mark) { return mark != 0 && (e.getId() & MASK) == mark; }

    /** True for a move that is thrown at a place (its effect ends on {@code to}); the others only need the direction. */
    private static boolean aimed(Active a) { return switch (a.arch()) { case LINE, CONE, DASH, BURST, PULL -> true; case CONTROL -> a.range() > 2.0; default -> false; }; }

    /** The packet of one cast. {@code spot} = the ground the move is aimed at. */
    public static VfxPayload payload(Move m, LivingEntity caster, Vec3 look, Vec3 spot, double range, List<? extends LivingEntity> marks, float power) {
        Vec3 from = caster.position(), flat = new Vec3(look.x, 0, look.z), way = spot.subtract(from);
        flat = flat.lengthSqr() < 1e-6 ? Vec3.directionFromRotation(0, caster.getYRot()) : flat.normalize();
        Vec3 to = from.add(flat.scale(0.5));
        if (m.active() != null && aimed(m.active())) {
            double level = Math.sqrt(way.x * way.x + way.z * way.z);
            if (m.active().arch() == Arch.BURST || m.active().arch() == Arch.PULL || m.active().arch() == Arch.CONTROL) to = level < 0.5 ? from.add(flat.scale(0.5)).add(0, way.y, 0) : spot;
            else to = from.add(flat.scale(range)).add(0, range * (caster instanceof Player ? KitRules.aimSlope(look.y, Math.sqrt(look.x * look.x + look.z * look.z), way.y, level, m.active().arch() == Arch.DASH)
                    : level < 1.0 ? 0.0 : Math.max(-1.0, Math.min(1.0, way.y / level))), 0);
        }
        int[] id = new int[MARKS];
        int n = 0;
        for (LivingEntity e : marks) if (e != caster && n < MARKS) id[n++] = e.getId();
        return pack(m.index(), from, to, m.ticks() + 1, power, caster.getId(), id);
    }

    public static VfxPayload pack(int index, Vec3 from, Vec3 to, int ticks, float power, int caster, int[] id) {
        long seed = index & 63;
        for (int i = 1; i < MARKS; i++) seed |= (long) (id[i] & MASK) << 6 + (i - 1) * BITS;
        return new VfxPayload(VfxShape.FOLLOWER_FX.ordinal(), from, to, id[0] & MASK | index >> 6 << BITS, ticks, power, caster, seed);
    }

    /** What the same cast looked like before: the stock shape of the move in the colour of its card. {@code marks} = where the marked entities stand (the volley drew a line to each),
     * {@code look} = the look of a player who casts, null for a follower (a player aims at an exact point, a follower at the feet of its target). */
    public static List<VfxPayload> classic(VfxPayload p, List<Vec3> marks, Vec3 look) {
        Move m = move(p);
        if (m == null || m.active() == null) return List.of();
        Arch arch = m.active().arch();
        Vec3 way = p.to().subtract(p.from());
        if (look != null && (arch == Arch.LINE || arch == Arch.CONE)) way = look.scale(Math.sqrt(way.x * way.x + way.z * way.z));
        Vec3 dir = way.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : way.normalize(), hand = p.from().add(0, 1.32, 0).add(dir.scale(0.6)), up = new Vec3(0, 1, 0), at = look == null ? p.to().add(up) : p.to();
        int shape = KitEngine.shape(m.active()).ordinal(), rgb = m.rgb();
        List<VfxPayload> out = new ArrayList<>();
        switch (arch) {
            case LINE -> out.add(new VfxPayload(shape, hand, hand.add(way), rgb, 14, 1f, -1, p.seed()));
            case CONE -> out.add(new VfxPayload(shape, hand, hand.add(way), rgb, 12, 1f, -1, p.seed()));
            case DASH -> out.add(new VfxPayload(shape, p.from().add(up), p.to().add(up), rgb, 14, 1f, -1, p.seed()));
            case BURST, PULL -> out.add(new VfxPayload(shape, at, at, rgb, 30, p.power(), -1, p.seed()));
            case CONTROL -> { Vec3 on = aimed(m.active()) ? at : p.from(); out.add(new VfxPayload(shape, on, on, rgb, 30, p.power(), -1, p.seed())); }
            case NOVA -> out.add(new VfxPayload(shape, p.from(), p.from(), rgb, 24, p.power(), -1, p.seed()));
            case GUARD, BUFF -> out.add(new VfxPayload(shape, p.from(), p.from(), rgb, 40, p.power(), p.followEntity(), p.seed()));
            case HEAL -> out.add(new VfxPayload(shape, p.from(), p.from(), rgb, 30, p.power(), p.followEntity(), p.seed()));
            case VOLLEY -> { for (Vec3 foe : marks) out.add(new VfxPayload(shape, hand, foe, rgb, 10, 1f, -1, p.seed())); }
        }
        return out;
    }
}
