package com.newuniverse.nusmp.client.cloak;

import com.newuniverse.nusmp.cloak.CloakDesign;
import com.newuniverse.nusmp.cloak.CloakRules;
import com.newuniverse.nusmp.cloak.CloakTable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

/** The client side of the players' own cloaks: the layer on players and armour stands, the icon in the cloak's colours and the table's screen. */
public final class CloakClient {
    private CloakClient() {}

    public static void init(IEventBus modBus) {
        CloakTable.clientOpen = at -> Minecraft.getInstance().setScreen(new CloakScreen(at));
        modBus.addListener((RegisterClientReloadListenersEvent e) -> e.registerReloadListener((ResourceManagerReloadListener) m -> CloakLook.clear()));
        modBus.addListener((EntityRenderersEvent.AddLayers e) -> {
            for (var skin : e.getSkins()) if (e.getSkin(skin) instanceof PlayerRenderer r) r.addLayer(new CloakLayer<>(r));
            if (e.getRenderer(EntityType.ARMOR_STAND) instanceof ArmorStandRenderer r) r.addLayer(new CloakLayer<>(r));
        });
        modBus.addListener((RegisterColorHandlersEvent.Item e) -> e.register((stack, layer) -> layer > 2 ? -1 : 0xFF000000 | CloakPages.RGB[CloakRules.get(CloakDesign.of(stack).cut(), CloakRules.CLOTH + layer)], CloakTable.CLOAK.get()));
    }
}
