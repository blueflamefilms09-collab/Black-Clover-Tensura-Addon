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
 * The party heroes' own cast effects, baked by tools/party/gen_fx.py into assets/anime_multiverse/party_fx and played by the follower effect player. One cast = one packet to nearby players; at most 444 faces.
 * The number of a move is its place in {@link #TABLE} (id:ticks): only append.
 */
public final class PartyFx {
    private PartyFx() {}

    private static final String TABLE = "meteor:30 great_meteor:38 twin_meteor:33 fire:19 ice:25 lightning:18 light:17 wind:20 star_spark:21 star_veil:40 mana_ring:48 store:44 mind:36 abyss:40 chain:22";
    private static final List<FollowerFx.Move> MOVES = new ArrayList<>();

    static {
        for (String e : TABLE.split(" ")) {
            int at = e.indexOf(':');
            MOVES.add(new FollowerFx.Move(MOVES.size(), "party_cecile_" + e.substring(0, at), null, 0xFFA060F0, Integer.parseInt(e.substring(at + 1))));
        }
    }

    public static List<FollowerFx.Move> moves() { return MOVES; }
    public static FollowerFx.Move move(long seed) { return seed >= 0 && seed < MOVES.size() ? MOVES.get((int) seed) : null; }

    /** {@code to} = where a thrown move ends; the ones round the caster ignore it. */
    static void send(ServerPlayer p, String id, Vec3 to) {
        for (FollowerFx.Move m : MOVES) {
            if (!m.id().equals(id)) continue;
            VfxSpawn.send(p.serverLevel(), new VfxPayload(VfxShape.PARTY_FX.ordinal(), p.position(), to, 0, m.ticks() + 1, 4f, p.getId(), m.index()));
            return;
        }
    }
}
