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

    private static final String TABLE = "cecile_meteor:30 cecile_great_meteor:38 cecile_twin_meteor:33 cecile_fire:19 cecile_ice:25 cecile_lightning:18 cecile_light:17 cecile_wind:20 cecile_star_spark:21 cecile_star_veil:40 cecile_mana_ring:48 cecile_store:44 cecile_mind:36 cecile_abyss:40 cecile_chain:22 dogora_might:30 dogora_heavy_blow:18 dogora_ground_cleave:24 dogora_war_roar:24 dogora_blast_break:18 dogora_slaughter:19 dogora_peerless_slash:18 dogora_peerless_fire:18 dogora_fighting_spirit:44 dogora_shield_bash:15 dogora_exploding_flame:24 dogora_formation_breaker:20 dogora_asura_double_hit:23 dogora_molten_hide:44 dogora_kagutsuchi:40 dogora_dual_axes:30 krena_limit:30 krena_limit_gold:30 krena_slash:12 krena_riposte:30 krena_wind_step:13 krena_true_slash:11 krena_flying_sword:19 krena_phoenix_break:22 krena_healing_sword:26 krena_overlord_sword:22 krena_guard_break:15 krena_dragon_aura:44 krena_mount_dragon:20 krena_super_charge:16 krena_rider_dive:23 krena_dimension_cut:21 krena_karma_flight:24 krena_wyrm_call:36 keel_tear:30 keel_dawn_touch:26 keel_purify:24 keel_drops:44 keel_heal:26 keel_sanctuary:48 keel_radiant_smite:22 keel_blessing:44 keel_cleanse:24 keel_holy_wall:48 keel_undead_break:22 keel_herb_garden:48 keel_cure_all:36 keel_last_prayer:48";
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
        send(p, id, mv.num("target", 0) > 0 ? spot : p.position().add(flat.scale(Math.max(1.0, mv.range()))));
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
