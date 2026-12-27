package com.newuniverse.nusmp.labyrinth.mega.enc;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

/**
 * Why: the registration entry point of the Dungeon Master (encounters, noise and light, wandering bosses), the one class {@code MegaSystem}
 * calls. It registers no block, item or entity (everything the Director makes is an existing mob), so {@code init} only adds the in-game
 * self-tests, and {@code register} wires the game-bus handlers with {@code addListener} like the rest of the mod (no annotation scanning): the
 * two tick handlers (the encounter dice, the wandering bosses), the noise sources (vanilla game events and damage), the guards of the
 * wandering bosses (who they may target, no healing in combat, no Spire key), the housekeeping (join, logout, dimension change, server stop,
 * which clear every in-memory table so nothing outlives a server) and the reload listener that reads the encounter tables and the roster of
 * bosses from the data packs. The lead registers {@link EncConfig#SPEC} as {@code anime_multiverse/labyrinth-mega-enc-server.toml} and attaches
 * {@link EncCommand#command()} under {@code /multiverse mega}.
 */
public final class EncRegistry {
    private EncRegistry() {}

    public static void init(IEventBus modBus) {
        EncSelfTests.register();
        DepthSelfTests.register();                                                    // 1.89.0: the depth rule (stronger and smarter mobs the further from the Hub)
        EncFixSelfTests.register();                                                   // 1.94.0: enc.trigger (the Director meets a party within a bounded time) and enc.spawn (the monsters stand where they should)
        ThreatMatchEvents.registerSelfTest();                                         // 7.27.0: Threat Match (20,000 EP is never matched, the table, the better mind)
        BalanceLog.registerSelfTest();                                                // 7.26.0: the balance expectation reproduces the rundown's table
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener(EncounterDirector::onServerTick);
        gameBus.addListener(WandererDirector::onServerTick);
        gameBus.addListener(NoiseEvents::onGameEvent);
        gameBus.addListener(NoiseEvents::onDamage);
        gameBus.addListener(EncounterDirector::onJoin);
        gameBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, DepthDrops::onDrops);                                       // 1.91.0: better drops the deeper (or higher) the floor
        gameBus.addListener(DepthDrops::onExperience);
        gameBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, FloorElite::onIncoming);                       // 7.34.0: elites; before the hit cap like Threat Match
        gameBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, FloorElite::onDeath);
        gameBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, ThreatMatchEvents::onIncoming);               // 7.27.0: Threat Match; must stay right above the hit cap, which has the last word
        gameBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, DungeonHitCap::onIncoming);                   // 5.28.0: no single hit takes more than a share of a player's health
        gameBus.addListener(DepthMobs::onJoin);                                         // 1.89.0: the depth rule: strength and mind for every hostile mob born in the Mega-Dungeon
        gameBus.addListener(WandererDirector::onJoin);
        gameBus.addListener(WandererGuard::onChangeTarget);
        gameBus.addListener(WandererGuard::onHeal);
        gameBus.addListener(WandererGuard::onDrops);
        gameBus.addListener(EncounterDirector::onLogout);
        gameBus.addListener(EncounterDirector::onChangedDimension);
        gameBus.addListener(WandererDirector::onLogout);
        gameBus.addListener(WandererDirector::onChangedDimension);
        gameBus.addListener(EncounterDirector::onServerStopped);
        gameBus.addListener(WandererDirector::onServerStopped);
        gameBus.addListener(BalanceLog::onServerTick);                                  // 7.26.0: the balance log (measures, changes nothing)
        gameBus.addListener(BalanceLog::onPlayerHurt);
        gameBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, BalanceLog::onDeath);   // last: a death another system cancels (boss form change, revive) is not a kill
        gameBus.addListener(BalanceLog::onLogout);
        gameBus.addListener(ThreatMatchEvents::onLogout);
        gameBus.addListener(ThreatMatchEvents::onServerStopped);
        gameBus.addListener(BalanceLog::onServerStopping);
        gameBus.addListener((AddReloadListenerEvent e) -> e.addListener(new EncData.Reload()));
    }
}
