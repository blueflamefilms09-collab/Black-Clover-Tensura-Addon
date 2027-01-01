package com.newuniverse.nusmp.client.shishou.system;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.shishou.system.SystemNet;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/** Why: the client half of the System: keeps the last card the server sent, opens the screen when the server asks, and feeds the cutscene overlay. Decides nothing. Call {@link #init} from the client setup. */
public final class SystemClient {
    private SystemClient() {}

    private static SystemNet.View view;

    public static SystemNet.View view() { return view; }

    public static void init(IEventBus modBus) {
        modBus.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(com.newuniverse.nusmp.shishou.linked.LinkedEntities.LICH.get(), LichRenderer::new));
        modBus.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(com.newuniverse.nusmp.shishou.system.SystemLadyEntities.SYSTEM_LADY.get(), SystemLadyRenderer::new));
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "shishou_system_scene"), SystemScene::render));
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "shishou_system_takeover"), SystemTakeover::render));
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "shishou_system_sight"), SystemSightOverlay::render));
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "shishou_system_hud"), SystemHud::render));
        modBus.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers e) -> {                         // the worn Armour form of Form Transformation (every player skin)
            for (var skin : e.getSkins()) if (e.getSkin(skin) instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer r) r.addLayer(new com.newuniverse.nusmp.client.shishou.ShishouArmourLayer(r, e.getEntityModels()));
        });
        SystemFxClient.init();                                                                  // lane shinso-ui: the casts' own effects
        SystemNet.clientHud = SystemHud::onHud;
        SystemNet.clientView = SystemClient::onView;
        SystemNet.clientCutscene = SystemScene::onBeat;
    }

    private static void onView(SystemNet.View v) {
        view = v;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (mc.screen instanceof SystemScreen s) s.update(v);
        else if (v.open()) mc.setScreen(ForgeSystemScreen.available() ? new ForgeSystemScreen(v) : new SystemScreen(v));
    }
}
