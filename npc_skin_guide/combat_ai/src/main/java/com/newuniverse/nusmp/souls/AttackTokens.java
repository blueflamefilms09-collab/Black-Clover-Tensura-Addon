package com.newuniverse.nusmp.souls;

import java.util.HashMap;
import java.util.Map;

/** A group never attacks one player all at once: a fighter needs a token to start a blow. The others circle, guard and cast support. One instance per level, server thread only. */
public final class AttackTokens {
    public static final int MELEE = 2, RANGED = 1;
    private record Key(int target, int holder) {}
    private record Held(boolean ranged, long until) {}
    private final Map<Key, Held> held = new HashMap<>();

    public boolean take(int target, int holder, boolean ranged, long now, int ticks) {
        held.values().removeIf(h -> h.until <= now);
        Key k = new Key(target, holder);
        if (!held.containsKey(k) && held.entrySet().stream().filter(e -> e.getKey().target == target && e.getValue().ranged == ranged).count() >= (ranged ? RANGED : MELEE)) return false;
        held.put(k, new Held(ranged, now + ticks));
        return true;
    }
    /** Would {@link #take} work? Changes nothing. */
    public boolean free(int target, int holder, boolean ranged, long now) {
        return held.entrySet().stream().filter(e -> e.getKey().target == target && e.getKey().holder != holder && e.getValue().ranged == ranged && e.getValue().until > now).count() < (ranged ? RANGED : MELEE);
    }
    public void release(int holder) { held.keySet().removeIf(k -> k.holder == holder); }
    public int size() { return held.size(); }
}
