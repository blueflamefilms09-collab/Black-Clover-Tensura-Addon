package com.newuniverse.nusmp.arc.goku;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The little state CC Goku's new attacks keep between ticks, one object per boss (never static, never shared between two bosses): the frozen aim of a move, the landmines on the ground and the
 * God Bind victim. Every list is bounded (6 mines, one victim, at most 16 remembered victims) and everything is cleared when the boss dies, is removed or a fight is reset.
 */
final class CcGokuState {
    static final int MAX_MINES = 6, MAX_SEEN = 16;

    /** The aim a move froze at the end of its warning (the Dragon Fist and the Kaio-ken Rush read it). */
    Vec3 aim;
    final List<Vec3> mines = new ArrayList<>(MAX_MINES);
    long minesUntil;
    /** The tick of the last Ultra Instinct counter (one every 4 s). */
    long counterAt = -1000L;
    UUID bindVictim;
    long bindStart, bindUntil;
    /** Who was held when: never the same target twice within 60 s. */
    final Map<UUID, Long> bindSeen = new HashMap<>();

    boolean idle() { return mines.isEmpty() && bindVictim == null; }

    void remember(Map<UUID, Long> seen, UUID id, long now) {
        if (seen.size() >= MAX_SEEN) seen.values().removeIf(t -> now - t > 1200L);
        if (seen.size() >= MAX_SEEN) seen.clear();
        seen.put(id, now);
    }

    void clear() {
        aim = null;
        mines.clear();
        bindVictim = null;
        bindSeen.clear();
    }
}
