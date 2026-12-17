package com.newuniverse.nusmp.client.summon.hell;

import com.newuniverse.nusmp.skill.summon.hell.HellBoot;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Starts the client half of the grimoire in the hand: the packet handler, the layer on every player skin, the first-person hand and the clean-up on logout. CLIENT ONLY. */
public final class HellClient {
    private HellClient() {}

    public static void init(IEventBus modBus) {
        HellBoot.clientShow = BookInHand::receive;
        modBus.addListener((EntityRenderersEvent.AddLayers e) -> {
            for (var skin : e.getSkins()) if (e.getSkin(skin) instanceof PlayerRenderer r) r.addLayer(new BookInHand.Layer(r));
        });
        NeoForge.EVENT_BUS.addListener(BookInHand::firstPerson);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> BookInHand.clear());
    }
}
