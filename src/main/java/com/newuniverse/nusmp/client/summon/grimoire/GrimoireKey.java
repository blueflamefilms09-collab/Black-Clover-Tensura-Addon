package com.newuniverse.nusmp.client.summon.grimoire;

import com.mojang.blaze3d.platform.InputConstants;
import com.newuniverse.nusmp.skill.SummonerNet;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * A key that opens the Summoner's grimoire (default B, rebind under Controls > Multiverse of Anime), next to the "Grimoire" entry of the skill menu. It only asks: the server checks that the player holds the skill
 * and answers with the book. CLIENT ONLY. Cost: one key poll per client tick, one small packet per press (the server also limits it to one per half second).
 */
public final class GrimoireKey {
    private GrimoireKey() {}
    public static final KeyMapping KEY = new KeyMapping("key.anime_multiverse.summoner_grimoire", InputConstants.Type.KEYSYM, org.lwjgl.glfw.GLFW.GLFW_KEY_B, "key.categories.anime_multiverse");

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(KEY));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            boolean pressed = false;
            while (KEY.consumeClick()) pressed = true;
            Minecraft mc = Minecraft.getInstance();
            if (pressed && mc.player != null && mc.screen == null) PacketDistributor.sendToServer(new SummonerNet.Req(SummonerNet.OPEN, 0));
        });
    }
}
