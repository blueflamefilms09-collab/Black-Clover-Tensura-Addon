package com.newuniverse.nusmp.client.ofa;

import com.mojang.blaze3d.platform.InputConstants;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.skill.OneForAllPlusSkill;
import com.newuniverse.nusmp.skill.OneForAllSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import com.newuniverse.nusmp.skill.ofa.OfaNet;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** The power key of One For All: held, the wheel sets the percentage instead of turning the hotbar. */
public final class OfaClient {
    private OfaClient() {}

    private static final KeyMapping POWER = new KeyMapping("key.anime_multiverse.ofa_power", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_CAPS_LOCK, "key.categories.anime_multiverse");

    private static final KeyMapping SCREEN = new KeyMapping("key.anime_multiverse.ofa_screen", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, "key.categories.anime_multiverse");

    static ManasSkillInstance skill() {
        var p = Minecraft.getInstance().player;
        if (p == null) return null;
        var skills = SkillAPI.getSkillsFrom(p);
        return skills.getSkill(NUSkills.ONE_FOR_ALL_PLUS_ULTRA.getId()).or(() -> skills.getSkill(NUSkills.ONE_FOR_ALL.getId())).orElse(null);
    }

    static boolean evolved(ManasSkillInstance i) { return i.getSkill() instanceof OneForAllPlusSkill; }

    static int mastery(ManasSkillInstance i) { return i.getMaxMastery() <= 0 ? 0 : (int) Math.max(0, Math.min(100, 100.0 * i.getMastery() / i.getMaxMastery())); }

    static int power(ManasSkillInstance i) { return OneForAllSkill.power(i); }

    static int safe(ManasSkillInstance i) { return OneForAllSkill.safe(i); }

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(SCREEN));
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "ofa_hud"), (g, d) -> OfaHud.draw(g)));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            while (SCREEN.consumeClick()) if (Minecraft.getInstance().screen == null && skill() != null) Minecraft.getInstance().setScreen(new OfaScreen());
        });
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(POWER));
        NeoForge.EVENT_BUS.addListener((InputEvent.MouseScrollingEvent e) -> {
            var p = Minecraft.getInstance().player;
            if (p == null || Minecraft.getInstance().screen != null || !POWER.isDown() || e.getScrollDeltaY() == 0 || SkillAPI.getSkillsFrom(p).getSkill(NUSkills.ONE_FOR_ALL.getId()).isEmpty() && SkillAPI.getSkillsFrom(p).getSkill(NUSkills.ONE_FOR_ALL_PLUS_ULTRA.getId()).isEmpty()) return;
            PacketDistributor.sendToServer(new OfaNet.Power(e.getScrollDeltaY() > 0));
            e.setCanceled(true);
        });
    }
}
