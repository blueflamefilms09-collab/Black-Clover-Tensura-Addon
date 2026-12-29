package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.kit.FollowerFx;
import com.newuniverse.nusmp.vfx.VfxPayload;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * The party heroes' own cast effects, baked by tools/party/gen_fx.py into assets/anime_multiverse/party_fx and played by the follower effect player. One cast = one packet to nearby players; at most 512 faces.
 * The number of a move is its place in {@link #TABLE} (id:ticks): only append.
 */
public final class PartyFx {
    private PartyFx() {}

    private static final String TABLE = "cecile_meteor:30 cecile_great_meteor:38 cecile_twin_meteor:33 cecile_fire:19 cecile_ice:25 cecile_lightning:18 cecile_light:17 cecile_wind:20 cecile_star_spark:21 cecile_star_veil:40 cecile_mana_ring:48 cecile_store:44 cecile_mind:36 cecile_abyss:40 cecile_chain:22 dogora_might:30 dogora_heavy_blow:18 dogora_ground_cleave:24 dogora_war_roar:24 dogora_blast_break:18 dogora_slaughter:19 dogora_peerless_slash:18 dogora_peerless_fire:18 dogora_fighting_spirit:44 dogora_shield_bash:15 dogora_exploding_flame:24 dogora_formation_breaker:20 dogora_asura_double_hit:23 dogora_molten_hide:44 dogora_kagutsuchi:40 dogora_dual_axes:30 krena_limit:30 krena_limit_gold:30 krena_slash:12 krena_riposte:30 krena_wind_step:13 krena_true_slash:11 krena_flying_sword:19 krena_phoenix_break:22 krena_healing_sword:26 krena_overlord_sword:22 krena_guard_break:15 krena_dragon_aura:44 krena_mount_dragon:20 krena_super_charge:16 krena_rider_dive:23 krena_dimension_cut:21 krena_karma_flight:24 krena_wyrm_call:36 keel_tear:30 keel_dawn_touch:26 keel_purify:24 keel_drops:44 keel_heal:26 keel_sanctuary:48 keel_radiant_smite:22 keel_blessing:44 keel_cleanse:24 keel_holy_wall:48 keel_undead_break:22 keel_herb_garden:48 keel_cure_all:36 keel_last_prayer:48"
            + " sophie_spirit_burst:24 sophie_wisp:26 sophie_gale_lift:20 sophie_flame_spirit:20 sophie_tide_spirit:30 sophie_wind_spirit:40 sophie_earth_spirit:48 sophie_four_spirits:30 sophie_blessing:48 sophie_spring_of_life:48 sophie_prayer_dance:48 formar_piercing_light:16 formar_far_sight:36 formar_lightstep:16 formar_fire_dragon_shot:21 formar_hard_shot:17 formar_falcon_mark:36 formar_evasive_roll:16 formar_gale_barrage:20 formar_clear_mirror:36 formar_falling_star:22 formar_skyline:40 merle_golem_arm:18 merle_rock_shell:48 merle_rubble_throw:19 merle_rocket_arm:18 merle_vibration_fist:18 merle_shell_shield:48 merle_repair_kit:30 merle_dungeon_master:48 merle_super_combine:48 merle_eye_beams:24 merle_rail_cannon:19 luke_hunger_aura:36 luke_ravenous_bite:15 luke_fading_light:30 luke_acid_spit:19 luke_poison_cloud:40 luke_hex_mark:24 luke_spirit_ward:48 luke_yin_yang:48 luke_spirit_wall:48 luke_swamp_wave:24 luke_killing_seal:24 rosalina_hush:30 rosalina_lullaby:48 rosalina_tide_chant:36 rosalina_aria_courage:44 rosalina_hymn_tides:48 rosalina_marching_song:40 rosalina_dirge:36 rosalina_high_song:40 rosalina_sky_dance:40 rosalina_requiem:36 rosalina_siren_chorus:36 igunomas_fierce_slash:14 igunomas_tide_step:15 igunomas_thrust:16 igunomas_whirlpool:30 igunomas_water_dragon:21 igunomas_riptide:17 igunomas_leg_sweep:16 shia_wind_claws:15 shia_panther:15 shia_tiger:15 shia_bear:24 shia_wind_god:30 shia_exploding_fists:17 shia_beast_form:44 keel_prayer_light:20 keel_holy_prayer:44";
    private static final List<FollowerFx.Move> MOVES = new ArrayList<>();

    static {
        for (String e : TABLE.split(" ")) {
            int at = e.indexOf(':');
            MOVES.add(new FollowerFx.Move(MOVES.size(), "party_" + e.substring(0, at), null, 0xFFA060F0, Integer.parseInt(e.substring(at + 1))));
        }
    }

    public static List<FollowerFx.Move> moves() { return MOVES; }
    public static FollowerFx.Move move(long seed) { return seed >= 0 && seed < MOVES.size() ? MOVES.get((int) seed) : null; }

    /** Where a move thrown at a place lands: where its hit is measured from (the foe in the crosshair, else the ground looked at). */
    static Vec3 strikePoint(ServerPlayer p, double range) {
        var foe = SkillTargets.lookFoe(p, range);
        return foe != null ? foe.position() : DMUtil.lookPoint(p, range);
    }

    /** A hero without a kit class of its own: the effect named after the move, if one is baked. */
    static boolean sendOwn(ServerPlayer p, String hero, PartyTable.Move mv, Vec3 spot) {
        String id = "party_" + hero + "_" + mv.id();
        if (MOVES.stream().noneMatch(m -> m.id().equals(id))) return false;
        Vec3 look = p.getViewVector(1f), flat = new Vec3(look.x, 0, look.z).normalize();
        // thrown at a place or at one foe: ends there; a line follows the aim; anything else only needs the way the caster faces
        boolean placed = mv.num("target", 0) > 0 || mv.kind() == PartyTable.Kind.STRIKE;
        send(p, id, placed ? spot : p.position().add((mv.kind() == PartyTable.Kind.LINE ? look : flat).scale(Math.max(1.0, mv.range()))));
        return true;
    }

    /** {@code to} = where a thrown move ends; the ones round the caster ignore it. */
    static void send(ServerPlayer p, String id, Vec3 to) {
        for (FollowerFx.Move m : MOVES) {
            if (!m.id().equals(id)) continue;
            VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.PARTY_FX.ordinal(), p.position(), to, 0, m.ticks() + 1, 4f, p.getId(), m.index()));
            return;
        }
    }
}
