package com.newuniverse.nusmp.arc.seabed;

import com.newuniverse.nusmp.arc.ArcRoster;

/**
 * Why (5.49.0): puts Zarick and Zuta into the arcs' systems (roster entries and entity types). Called from {@code ArcCharacters.bootstrap()}, appended last so the roster order of
 * everything before stays.
 */
public final class SeabedBosses {
    private SeabedBosses() {}

    public static final String BODY = "npc_default";
    public static final float BODY_HEIGHT = 1.97f;
    private static boolean done;

    public static synchronized void registerAll() {
        if (done) return;
        done = true;
        ArcRoster.register(ZarickBoss.CHARACTER);
        ArcRoster.register(ZutaBoss.CHARACTER);
    }
}
