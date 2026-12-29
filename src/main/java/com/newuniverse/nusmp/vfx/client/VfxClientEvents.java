package com.newuniverse.nusmp.vfx.client;

import com.newuniverse.nusmp.vfx.client.flow.ThunderFlow;
import com.newuniverse.nusmp.vfx.client.flow.TimeArms;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;

/** Wires the VFX system into the client. Called once from the mod constructor on the client. */
public final class VfxClientEvents {
    private VfxClientEvents() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterClientReloadListenersEvent e) -> e.registerReloadListener(new VfxDefinitions()));
        modBus.addListener(FxRenderer::registerShaders);
        VfxVertexBuffer.textureGuard = VfxTextureGuard::resolve;                          // 1.105.0 (square bug): a missing or opaque flat sprite is drawn as the generated soft circle
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> { VfxManager.get().tick(); FxRenderer.tick(); com.newuniverse.nusmp.vfx.client.flow.ColourSwitch.tick(); });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RegisterClientCommandsEvent e) -> e.getDispatcher().register(net.minecraft.commands.Commands.literal("anime_multiverse")
            .then(net.minecraft.commands.Commands.literal("colourswitch").executes(c -> com.newuniverse.nusmp.vfx.client.flow.ColourSwitch.preview() ? 1 : 0))));   // to look at it; changes nothing in the game
        NeoForge.EVENT_BUS.addListener(VfxShake::onCameraAngles);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> { VfxManager.get().clear(); FxRenderer.clear(); TimeArms.clear(); ThunderFlow.clear(); com.newuniverse.nusmp.vfx.client.flow.MagicScreen.clear(); com.newuniverse.nusmp.vfx.client.flow.ColourSwitch.clear(); });
        NeoForge.EVENT_BUS.addListener(TimeArms::onRenderArm);                          // Time Acceleration on the arm in first person
        NeoForge.EVENT_BUS.addListener(TimeArms::onRenderHand);
        NeoForge.EVENT_BUS.addListener(VfxClientEvents::onRenderStage);
    }

    private static void onRenderStage(RenderLevelStageEvent event) {
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) ThunderFlow.edge(partial);          // Shadow Prowl round your own view, under the hand
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) com.newuniverse.nusmp.vfx.client.flow.ColourSwitch.draw(partial);
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        ThunderFlow.giveBack();                                                          // if another mod stopped the drawing in between
        ThunderFlow.darken(event.getCamera().getPosition(), partial);
        com.newuniverse.nusmp.vfx.client.flow.MagicScreen.darken(partial);
        VfxManager.get().render(event.getCamera(), new Matrix4f(event.getModelViewMatrix()), partial);
        FxRenderer.render(event.getCamera(), new Matrix4f(event.getModelViewMatrix()), partial);
    }
}
