package com.newuniverse.nusmp.arc.nameless;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Why: Nameless needs three small things at start-up (its server settings file, the cleanup events and the self-tests), and the shared {@code ArcSystem.init} should gain exactly one line for
 * all of them. Called once from {@code ArcSystem.init}, before the registry events.
 */
public final class NamelessBoot {
    private NamelessBoot() {}

    private static boolean done;

    public static synchronized void init(IEventBus modBus, ModContainer modContainer) {
        if (done) return;
        done = true;
        modContainer.registerConfig(ModConfig.Type.SERVER, NamelessConfig.SPEC, "anime_multiverse/nameless-boss-server.toml");   // Nameless: his own server settings file
        modBus.addListener(com.newuniverse.nusmp.multiverse.MenuCommand::registerPayloads);                                // 7.51.0: /multiverse menu
        modBus.addListener(NamelessNet::registerPayloads);                                                              // the Veldanava menu packets
        com.newuniverse.nusmp.hall.HallServer.init(modBus, NeoForge.EVENT_BUS);                                         // 7.52.0: the hall with grimoires and relics
        JeanQuest.register(NeoForge.EVENT_BUS);                                                                         // Jean du Vix's favour: counts undead put down
        NamelessEvents.register(NeoForge.EVENT_BUS);                                                                    // he forgets a player on logout, death, dimension change and server stop
        NeoForge.EVENT_BUS.addListener(FurnaceCores::onBreak);                                                          // the three furnace cores: breaking them breaks his lock
        NeoForge.EVENT_BUS.addListener(DungeonTraps::onPlayerTick);                                                    // the dungeon traps: a player standing on a marker block
        NeoForge.EVENT_BUS.addListener(DungeonTraps::onChangeTarget);                                                  // safe circles turn undead away
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> DungeonTraps.clear());
        NeoForge.EVENT_BUS.addListener(DungeonTraps::onServerTick);                                                    // the collapse of a falling floor, a moment after the scrape
        NeoForge.EVENT_BUS.addListener(DungeonBuilder::onTick);                                                         // places a dungeon floor a few thousand blocks a tick
        NamelessSelfTests.register();                                                                                   // keys nameless.boss.*
    }
}
