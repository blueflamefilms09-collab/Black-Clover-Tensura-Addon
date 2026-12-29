package com.newuniverse.nusmp.gacha;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Why (6.11.0): the one entry of the Unlimited Gacha: payloads and entity (mod bus), the follower upkeep, logout and stop (game bus), the self-test. Safe to call twice. */
public final class GachaBoot {
    private GachaBoot() {}

    private static boolean done;

    public static synchronized void init(IEventBus modBus, IEventBus gameBus) {
        if (done) return;
        done = true;
        modBus.addListener(GachaNet::registerPayloads);
        GachaEntities.init(modBus);
        gameBus.addListener((PlayerTickEvent.Post e) -> { if (e.getEntity() instanceof ServerPlayer p) GachaService.playerTick(p); });
        gameBus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) GachaService.onLogout(p); });
        gameBus.addListener((ServerStoppingEvent e) -> GachaService.clear());
        GachaSelfTests.register();
    }
}
