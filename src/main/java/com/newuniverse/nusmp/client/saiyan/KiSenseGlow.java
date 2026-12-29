package com.newuniverse.nusmp.client.saiyan;

import com.newuniverse.nusmp.saiyan.SaiyanNet;

import java.util.HashMap;
import java.util.Map;

/** Why: Ki Sense shows the fighting spirit of nearby players and NPCs as an outline only the sensing Saiyan sees. The server picks who (at most 32); this only remembers them until the next ping. */
public final class KiSenseGlow {
    private KiSenseGlow() {}

    /** Outline colour by how strong the presence is (0 weakest .. 4). */
    private static final int[] COLOURS = {0x8FD8FF, 0x5CFF9A, 0xFFE14D, 0xFF9430, 0xFF3D3D};
    private static final Map<Integer, Integer> SEEN = new HashMap<>();
    private static long until;

    static void ping(SaiyanNet.Ping p, long now) {
        SEEN.clear();
        if (p.seconds() > 0) for (SaiyanNet.Entry e : p.entries()) SEEN.put(e.id(), COLOURS[Math.max(0, Math.min(4, e.signature()))]);
        until = now + 60;
    }

    static void clear() { SEEN.clear(); }

    /** The outline colour of this creature, or -1 when it is not felt now. */
    public static int colour(int entityId, long now) {
        if (SEEN.isEmpty() || now > until) return -1;
        return SEEN.getOrDefault(entityId, -1);
    }
}
