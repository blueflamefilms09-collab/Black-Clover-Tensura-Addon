package com.newuniverse.nusmp.arc.royal;

import com.newuniverse.nusmp.arc.ArcRoster;

/**
 * Why: the one place that puts the Royal Knights Examiner and Megicula into the arcs' systems: the roster entries (so the boss registry, the floor-boss picker,
 * the commands and the spawn egg find them like every other arc boss) and the entity types (made by the boss classes' static holders, which this class touches
 * so they register). Called from {@code ArcCharacters.bootstrap()}, appended last so the roster order of everything before stays.
 */
public final class RoyalBosses {
    private RoyalBosses() {}

    /** The shared person body that the light bosses and Sinbad wear (no model of their own exists yet). */
    public static final String BODY = "npc_default";
    public static final float BODY_HEIGHT = 1.97f;

    private static boolean done;

    /** Registers both roster entries and both entity types. Safe to call twice. */
    public static synchronized void registerAll() {
        if (done) return;
        done = true;
        ArcRoster.register(ExaminerBoss.CHARACTER);
        ArcRoster.register(MegiculaBoss.CHARACTER);
    }
}
