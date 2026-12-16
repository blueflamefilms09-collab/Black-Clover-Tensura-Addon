package com.newuniverse.nusmp.shishou.system;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

/** Why: the one entry of the Self-Evolution System: the payloads (mod bus) and the three events (game bus). Safe to call twice. */
public final class SystemBoot {
    private SystemBoot() {}

    private static boolean done;

    public static synchronized void init(IEventBus modBus, IEventBus gameBus) {
        if (done) return;
        done = true;
        modBus.addListener(SystemNet::registerPayloads);
        SystemLadyEntities.init(modBus);
        com.newuniverse.nusmp.gacha.GachaBoot.init(modBus, gameBus);
        com.newuniverse.nusmp.shishou.linked.LinkedEntities.init(modBus);
        com.newuniverse.nusmp.shishou.linked.LinkedWorlds.init(modBus, gameBus);
        gameBus.addListener((ServerTickEvent.Post e) -> SystemService.tick(e.getServer()));
        gameBus.addListener((PlayerTickEvent.Post e) -> { if (e.getEntity() instanceof ServerPlayer p) SystemService.playerTick(p); });
        gameBus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> SystemService.onLogout(e.getEntity().getUUID()));
        gameBus.addListener((ServerStoppingEvent e) -> SystemService.clear());
        gameBus.addListener(com.newuniverse.nusmp.shishou.ShishouCrystals::onPickup);
        gameBus.addListener(net.neoforged.bus.api.EventPriority.HIGH, com.newuniverse.nusmp.shishou.SkillCrystals::onDrops);       // before the sword's own drop eating
        gameBus.addListener(com.newuniverse.nusmp.shishou.SkillCrystals::onFinalize);
        gameBus.addListener(LadyPassives::onIncoming);                                                        // 7.x: Forecast and Top Priority                                 // 7.x: the 'compatible with Shinso crystal absorption' note
        SystemSelfTests.register();
    }
}
