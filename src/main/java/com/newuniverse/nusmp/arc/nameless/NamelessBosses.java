package com.newuniverse.nusmp.arc.nameless;

import com.newuniverse.nusmp.arc.ArcEntities;
import com.newuniverse.nusmp.arc.ArcLook;
import com.newuniverse.nusmp.arc.ArcRoster;
import com.newuniverse.nusmp.arc.ArcSpawner;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/**
 * Why: the one place that puts Nameless into the arcs' systems: the roster entry (so the boss registry, the commands and the spawn egg find him the way they find every other arc boss), the
 * entity type, and the door check every summoning goes through ({@link #gate}). He is NOT a dungeon-floor boss of the Mega-Dungeon: his record has no floors; he is made by the command, the spawn
 * egg, an arena, and (later) the floating island's last hall. Called from {@code ArcCharacters.bootstrap()}, before the registry events. The model is the art kit's {@code arc_nameless}
 * (geo, animations, skin and glow skin written by tools/blockbench/nameless).
 */
public final class NamelessBosses {
    private NamelessBosses() {}

    private static boolean done;

    /** The model key: files {@code geo/entity/arc_nameless.geo.json}, {@code animations/entity/arc_nameless.animation.json}, {@code textures/entity/arc_nameless(.png|_glow.png)}. */
    public static final String BODY = "nameless";
    public static final float BODY_HEIGHT = 3.2f;

    public static boolean owns(String characterId) { return NamelessBoss.ID.equals(characterId); }

    public static ArcLook look() { return new ArcLook(BODY, BODY_HEIGHT, 1.8f, 2.8f, 0.9f, 3.0f, 2.0f, true); }

    /** Registers the roster entry and the entity type. Safe to call twice. */
    public static synchronized void registerAll() {
        if (done) return;
        done = true;
        ArcRoster.register(NamelessBoss.CHARACTER);
        ArcEntities.<NamelessBoss>boss(NamelessBoss.ID, NamelessBoss::new, 1.0f, 3.0f, look(), NamelessBoss::attributes);
        ArcRoster.register(OgreZombie.CHARACTER);                                                                     // floor 2: the horned brute
        ArcEntities.<OgreZombie>boss("ogre_zombie", OgreZombie::new, 1.1f, 3.0f, new ArcLook("ogre_zombie", 3.0f, 1.6f, 2.0f, 0.9f, 3.0f, 2.0f, true), OgreZombie::attributes);
        ArcRoster.register(ElderSpearer.CHARACTER);                                                                   // floor 8: the scarred spearwoman
        ArcEntities.<ElderSpearer>boss("elder_zombie_spearer", ElderSpearer::new, 0.7f, 2.2f, new ArcLook("elder_zombie_spearer", 2.2f, 1.3f, 2.0f, 0.9f, 3.0f, 2.0f, true), ElderSpearer::attributes);
        ArcRoster.register(LegendarySkeleton.CHARACTER);                                                              // floor 9: the skeleton knight (player-model look, looks_nameless.json)
        ArcEntities.<LegendarySkeleton>boss("legendary_skeleton", LegendarySkeleton::new, 0.8f, 2.4f, new ArcLook("legendary_skeleton", 2.4f, 1.4f, 2.0f, 0.9f, 3.0f, 2.0f, true), LegendarySkeleton::attributes);
        ArcRoster.register(FloorElites.character("zombie_captain"));                                                          // floor elite
        ArcEntities.<FloorElites.Captain>boss("zombie_captain", FloorElites.Captain::new, 0.7f, 2.1f, new ArcLook("zombie_captain", 2.1f, 1.3f, 2.0f, 0.9f, 3.0f, 2.0f, true), () -> FloorElite.attributes(EliteMath.byId("zombie_captain")));
        ArcRoster.register(FloorElites.character("deadtiger_skeleton"));                                                          // floor elite
        ArcEntities.<FloorElites.Deadtiger>boss("deadtiger_skeleton", FloorElites.Deadtiger::new, 0.8f, 2.0f, new ArcLook("deadtiger_skeleton", 2.0f, 1.3f, 2.0f, 0.9f, 3.0f, 2.0f, true), () -> FloorElite.attributes(EliteMath.byId("deadtiger_skeleton")));
        ArcRoster.register(FloorElites.character("dragonoid_zombie_saber"));                                                          // floor elite
        ArcEntities.<FloorElites.Saber>boss("dragonoid_zombie_saber", FloorElites.Saber::new, 0.8f, 2.4f, new ArcLook("dragonoid_zombie_saber", 2.4f, 1.3f, 2.0f, 0.9f, 3.0f, 2.0f, true), () -> FloorElite.attributes(EliteMath.byId("dragonoid_zombie_saber")));
        ArcRoster.register(FloorElites.character("naga_skeleton"));                                                          // floor elite
        ArcEntities.<FloorElites.Naga>boss("naga_skeleton", FloorElites.Naga::new, 0.8f, 2.3f, new ArcLook("naga_skeleton", 2.3f, 1.3f, 2.0f, 0.9f, 3.0f, 2.0f, true), () -> FloorElite.attributes(EliteMath.byId("naga_skeleton")));
        ArcRoster.register(FloorElites.character("orthros_zombie"));                                                          // floor elite
        ArcEntities.<FloorElites.Orthros>boss("orthros_zombie", FloorElites.Orthros::new, 0.9f, 1.8f, new ArcLook("orthros_zombie", 1.8f, 1.3f, 2.0f, 0.9f, 3.0f, 2.0f, true), () -> FloorElite.attributes(EliteMath.byId("orthros_zombie")));
        ArcRoster.register(FloorElites.character("chimera_skeleton"));                                                          // floor elite
        ArcEntities.<FloorElites.Chimera>boss("chimera_skeleton", FloorElites.Chimera::new, 1.0f, 2.6f, new ArcLook("chimera_skeleton", 2.6f, 1.3f, 2.0f, 0.9f, 3.0f, 2.0f, true), () -> FloorElite.attributes(EliteMath.byId("chimera_skeleton")));
    }

    /** Two of him never share an arena: a summoning closer than this (blocks, same dimension) to a standing one is refused. */
    public static final double ARENA_CLEARANCE = 40.0;

    /** May one more Nameless be summoned now? Null when yes; DISABLED when {@code enabled} is off; FAILED when {@code globalCap} of them already stand. */
    public static ArcSpawner.Outcome gate() {
        if (!NamelessConfig.enabled()) return ArcSpawner.Outcome.DISABLED;
        if (NamelessBoss.liveCount() >= NamelessConfig.globalCap()) return ArcSpawner.Outcome.FAILED;
        return null;
    }

    /** The same, and also ALREADY_PRESENT when another one stands within {@link #ARENA_CLEARANCE} blocks of {@code at} in the same dimension. */
    public static ArcSpawner.Outcome gate(ServerLevel sl, Vec3 at) {
        ArcSpawner.Outcome no = gate();
        if (no != null) return no;
        double r2 = ARENA_CLEARANCE * ARENA_CLEARANCE;
        for (NamelessBoss b : NamelessBoss.live()) if (b.level() == sl && b.position().distanceToSqr(at) < r2) return ArcSpawner.Outcome.ALREADY_PRESENT;
        return null;
    }
}
