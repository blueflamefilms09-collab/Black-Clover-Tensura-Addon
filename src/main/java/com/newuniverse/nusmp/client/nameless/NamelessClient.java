package com.newuniverse.nusmp.client.nameless;

import com.newuniverse.nusmp.arc.nameless.NamelessNet;
import net.minecraft.client.Minecraft;

/** Why: the client half of the Veldanava menu: the server's offer opens (or refreshes) the screen. Nothing here decides anything. Called once from the client set-up. */
public final class NamelessClient {
    private NamelessClient() {}

    public static void init() {
        NamelessNet.clientOffer = NamelessClient::onOffer;
    }

    private static void onOffer(NamelessNet.Offer o) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof VeldanavaMenuScreen s) {
            if (o.pending() <= 0) mc.setScreen(null); else s.update(o);
        } else if (o.pending() > 0) {
            mc.setScreen(new VeldanavaMenuScreen(o));
        }
    }
}
