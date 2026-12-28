package com.newuniverse.nusmp.labyrinth.mega.goal;

import com.newuniverse.nusmp.labyrinth.mega.MegaDungeon;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;

/** Why: the one registration entry of the no-skipping rules (7.34.0), called by {@code MegaSystem} like every builder of the Mega-Dungeon. */
public final class GoalRegistry {
    private GoalRegistry() {}

    public static void init(IEventBus modBus) {
        MegaDungeon.addFloorListener(DungeonGoals.LISTENER);
        GoalSelfTests.register();
        com.newuniverse.nusmp.labyrinth.mega.path.PathSelfTests.register();
        MegaDungeon.addFloorListener(com.newuniverse.nusmp.labyrinth.mega.twist.FloorTwists.LISTENER);
        com.newuniverse.nusmp.labyrinth.mega.twist.TwistSelfTests.register();
    }

    public static void register(IEventBus bus) {
        com.newuniverse.nusmp.labyrinth.mega.path.DungeonPaths.register(bus);
        com.newuniverse.nusmp.labyrinth.mega.twist.FloorTwists.register(bus);
        bus.addListener(DungeonGoals::onServerTick);
        bus.addListener(EventPriority.LOWEST, DungeonGoals::onDeath);
        bus.addListener(DungeonGoals::onServerStopped);
        bus.addListener(DungeonFlight::onServerTick);
        bus.addListener(DungeonFlight::onChangedDimension);
        bus.addListener(DungeonFlight::onLogout);
        bus.addListener(DungeonFlight::onRespawn);
        bus.addListener(DungeonFlight::onServerStopped);
    }
}
