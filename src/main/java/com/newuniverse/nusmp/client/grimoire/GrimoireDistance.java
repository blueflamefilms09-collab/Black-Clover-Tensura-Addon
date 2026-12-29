package com.newuniverse.nusmp.client.grimoire;

import com.mojang.blaze3d.platform.InputConstants;
import com.newuniverse.nusmp.core.magic.grimoire.GrimoireCarry;
import com.newuniverse.nusmp.grimoire.GrimoireRevampConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

/**
 * The owner asked that players can pull their open grimoire closer to the camera or push it away: hold = or - (rebind under Controls > Multiverse of Anime) while it floats in front of you in first person.
 * Only this player's own view changes, nothing is sent. Cost: two key checks per client tick, one file write when the key is let go.
 */
public final class GrimoireDistance {
    private GrimoireDistance() {}
    public static final KeyMapping CLOSER = key("grimoire_closer", GLFW.GLFW_KEY_EQUAL), FURTHER = key("grimoire_further", GLFW.GLFW_KEY_MINUS);
    private static float now, before;
    private static boolean moving;

    private static KeyMapping key(String id, int key) { return new KeyMapping("key.anime_multiverse." + id, InputConstants.Type.KEYSYM, key, "key.categories.anime_multiverse"); }

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent e) -> { e.register(CLOSER); e.register(FURTHER); });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> tick(Minecraft.getInstance()));
    }

    /** How far away the book is, 1 = the usual place; glides between two ticks while a key is held. */
    static float at(float partial) { return moving ? before + (now - before) * partial : GrimoireRevampConfig.distance(); }

    private static void tick(Minecraft mc) {
        int way = mc.player == null || mc.screen != null || !mc.options.getCameraType().isFirstPerson() || !GrimoireFloatClient.isOut(mc.player.getId()) ? 0
                : (FURTHER.isDown() ? 1 : 0) - (CLOSER.isDown() ? 1 : 0);
        if (way == 0) {
            if (moving) GrimoireRevampConfig.distance(now);
            moving = false;
            return;
        }
        if (!moving) now = GrimoireRevampConfig.distance();
        moving = true;
        before = now;
        now = GrimoireCarry.nudge(now, way);
        mc.player.displayClientMessage(Component.translatable("anime_multiverse.grimoire.distance", Math.round(now * 100)), true);
    }
}
