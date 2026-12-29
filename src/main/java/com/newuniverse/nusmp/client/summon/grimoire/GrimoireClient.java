package com.newuniverse.nusmp.client.summon.grimoire;

import com.newuniverse.nusmp.client.ui.theme.UiThemeOptions;
import com.newuniverse.nusmp.skill.GrimoireServer;
import com.newuniverse.nusmp.skill.summon.grimoire.GrimoireView;
import net.minecraft.client.Minecraft;

/** Client half of the grimoire: the first view opens the book, later ones only refresh the open book. Decides nothing. CLIENT ONLY. */
public final class GrimoireClient {
    private GrimoireClient() {}

    public static void init() { GrimoireServer.clientView = GrimoireClient::onView; }

    private static void onView(GrimoireView v) {
        if (Minecraft.getInstance().player == null) return;
        if (GrimoireScreen.refresh(v)) return;                                              // the book is open: only bring it up to date
        if (System.nanoTime() - GrimoireScreen.closedAt() < 2_000_000_000L) return;         // a late answer after the player closed the book never opens it again
        GrimoireScreen.show(v, UiThemeOptions.motion(), -1);
    }
}
