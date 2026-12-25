package com.newuniverse.nusmp.labyrinth.mega.overstay;

import com.newuniverse.nusmp.labyrinth.mega.MegaDungeon;
import net.neoforged.bus.api.IEventBus;

/** Why: the one registration entry of the Overstay Boss (7.36.0), called by {@code MegaSystem} like every builder of the Mega-Dungeon. */
public final class OverstayRegistry {
    private OverstayRegistry() {}

    public static void init(IEventBus modBus) {
        MegaDungeon.addFloorListener(OverstayDirector.LISTENER);
        OverstaySelfTests.register();
    }

    public static void register(IEventBus bus) {
        bus.addListener(OverstayDirector::onServerTick);
        bus.addListener(OverstayDirector::onLogout);
        bus.addListener(OverstayDirector::onServerStopped);
    }
}
