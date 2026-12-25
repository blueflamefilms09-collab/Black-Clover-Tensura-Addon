package com.newuniverse.nusmp.client.gacha;

import com.newuniverse.nusmp.client.gacha.menu.GachaMenuScreen;
import com.newuniverse.nusmp.client.gacha.menu.GachaSounds;
import com.newuniverse.nusmp.gacha.GachaEntities;
import com.newuniverse.nusmp.gacha.GachaNet;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Why (6.11.0): the client half of the Unlimited Gacha: keeps the last card and reveal the server sent, opens the screen when asked, registers the follower renderer. Decides nothing. */
public final class GachaClient {
    private GachaClient() {}

    private static GachaNet.View view;
    private static GachaNet.Reveal reveal;
    private static long revealAt;

    public static GachaNet.View view() { return view; }
    public static GachaNet.Reveal reveal() { return reveal; }
    public static long revealAt() { return revealAt; }

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(GachaEntities.FOLLOWER.get(), GachaFollowerRenderer::new));
        GachaNet.clientView = GachaClient::onView;
        GachaNet.clientReveal = GachaClient::onReveal;
        GachaStarFx.init();
        GachaRevealHud.init();
        GachaSounds.init();
    }

    private static void onView(GachaNet.View v) {
        view = v;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (mc.screen instanceof GachaMenuScreen s) s.view(v);
        else if (!(mc.screen instanceof GachaScreen) && v.open()) mc.setScreen(GachaStarConfig.newMenu() ? new GachaMenuScreen() : new GachaScreen());
    }

    private static void onReveal(GachaNet.Reveal r) {
        reveal = r;
        revealAt = System.nanoTime();
        if (Minecraft.getInstance().screen instanceof GachaMenuScreen s) { s.show(r); return; }      // 7.46.0: the open menu plays the whole show
        if (GachaStarFx.start(r)) return;                            // 6.22.0: the star presents it, then openRevealScreen()
        openRevealScreen();
    }

    /** Opens the result view for the last Reveal (called at once, or by the star animation when it ends). */
    static void openRevealScreen() {
        revealAt = System.nanoTime();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen instanceof GachaScreen) return;           // the open menu draws the reveal itself
        if (GachaStarConfig.resultMenu() && GachaStarConfig.newMenu() && view != null) { GachaMenuScreen s = new GachaMenuScreen(); mc.setScreen(s); s.show(reveal); }
        else if (GachaStarConfig.resultMenu()) mc.setScreen(new GachaScreen());      // the old behaviour, behind gachaResultMenu
        else GachaRevealHud.show(reveal);                                            // 6.40.0: a strip of cards on the HUD, no menu
    }

    static float revealSeconds() { return (System.nanoTime() - revealAt) / 1.0e9f; }
}
