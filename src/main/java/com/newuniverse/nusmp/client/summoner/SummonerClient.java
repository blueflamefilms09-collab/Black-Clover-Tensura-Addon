package com.newuniverse.nusmp.client.summoner;

import com.newuniverse.nusmp.skill.SummonerNet;
import net.minecraft.client.Minecraft;

/** Client half of the Summoner card menu (6.71.0): keeps the last view the server sent and opens the screen once. Decides nothing. */
public final class SummonerClient {
    private SummonerClient() {}

    private static SummonerNet.View view;

    public static SummonerNet.View view() { return view; }

    public static void init() { SummonerNet.clientView = SummonerClient::onView; }

    private static void onView(SummonerNet.View v) {
        view = v;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && !(mc.screen instanceof SummonerScreen)) mc.setScreen(new SummonerScreen());
    }
}
