package com.newuniverse.nusmp.client.nameless;

import com.newuniverse.nusmp.arc.nameless.NamelessNet;
import com.newuniverse.nusmp.client.nameless.hall.HallScreen;
import net.minecraft.client.Minecraft;

/** Why: the client half of the Veldanava menu: the server's offer opens (or refreshes) the screen. Nothing here decides anything. Called once from the client set-up. */
public final class NamelessClient {
    private NamelessClient() {}

    public static void init() {
        NamelessNet.clientOffer = NamelessClient::onOffer;
        com.newuniverse.nusmp.hall.HallNet.clientOffer = NamelessClient::onHall;
        HallScreen.register();
        com.newuniverse.nusmp.client.ui.MenuDoors.register();
    }

    private static void onHall(com.newuniverse.nusmp.hall.HallNet.Offer o) {
        Minecraft mc = Minecraft.getInstance();
        if (o.answer() == com.newuniverse.nusmp.hall.HallRules.LOOK) {
            if (o.kind() == com.newuniverse.nusmp.hall.HallRules.MODES && mc.screen != null && !(mc.screen instanceof HallScreen)) { net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.newuniverse.nusmp.hall.HallNet.Pick(com.newuniverse.nusmp.hall.HallRules.LEFT)); return; }   // never over a bag or a line being typed
            if (mc.screen instanceof HallScreen h) h.replaced = true;
            mc.setScreen(new HallScreen(o));
        } else if (mc.screen instanceof HallScreen h) h.update(o);
    }

    private static void onOffer(NamelessNet.Offer o) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof HallScreen h && (o.skills().length > 0 || o.pending() <= 0)) { h.update(o); return; }
        if (mc.screen instanceof VeldanavaMenuScreen s) {
            if (o.pending() <= 0) mc.setScreen(null); else s.update(o);
        } else if (o.pending() > 0) {
            mc.setScreen(o.skills().length > 0 ? new HallScreen(o) : new VeldanavaMenuScreen(o));      // no offered skills: the old list (server setting skillsByDifficulty)
        }
    }
}
