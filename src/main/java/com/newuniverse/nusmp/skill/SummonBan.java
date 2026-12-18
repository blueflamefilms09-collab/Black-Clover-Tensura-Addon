package com.newuniverse.nusmp.skill;

import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Why: Goku's Hakai sends a player's summon home and the owner may call it again only after 60 s (CC Goku, docs/owner/goku_pack). The ban is a map from owner UUID to the game tick it ends at (server side,
 * in memory: a restart clears it). At most {@link #MAX} entries, expired ones dropped on every insert; one map lookup per summon cast. Used by {@code SummonerSkill.castCard}.
 */
public final class SummonBan {
    private SummonBan() {}

    static final int MAX = 64;
    private static final Map<UUID, Long> UNTIL = new HashMap<>();

    /** Bans this owner's Summoner casts until {@code until} (game time). */
    public static void ban(UUID owner, long now, long until) {
        if (UNTIL.size() >= MAX) UNTIL.values().removeIf(t -> t <= now);
        if (UNTIL.size() >= MAX) UNTIL.clear();
        UNTIL.put(owner, until);
    }

    /** Is this player still banned? */
    public static boolean blocked(ServerPlayer p) {
        Long u = UNTIL.get(p.getUUID());
        if (u == null) return false;
        if (p.serverLevel().getGameTime() >= u) { UNTIL.remove(p.getUUID()); return false; }
        return true;
    }

    public static void clear() { UNTIL.clear(); }
}
