package com.newuniverse.nusmp.client.hchh;

import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/** The heat bar, an extra bar under Tensura's: ice grows to the left, fire to the right. Draws only. */
public final class HchhClient {
    private HchhClient() {}

    private static final String[] NAMES = {"Ice Path", "Ice Wall", "Frost Grip", "Flame Stream", "Flame Jet", "Warmth"};
    private static final ResourceLocation FRAME = art("gui/hchh/frame"), ICE = art("gui/hchh/ice"), FIRE = art("gui/hchh/fire"),
            CRYSTALS = art("gui/hchh/crystals"), FLAMES = art("particle/hchh_fire");

    private static ResourceLocation art(String path) {
        return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/" + path + ".png");
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "hchh_hud"), (g, d) -> draw(g)));
    }

    private static void draw(GuiGraphics g) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        var inst = SkillAPI.getSkillsFrom(mc.player).getSkill(NUSkills.HALF_COLD_HALF_HOT.getId()).orElse(null);
        if (inst == null) return;
        var tag = inst.getOrCreateTag();
        if (com.newuniverse.nusmp.client.ui.move.GuiMove.hidden("hchh_hud")) return;
        int heat = Math.max(-100, Math.min(100, tag.getInt("HchhHeat"))), part = Math.floorMod(tag.getInt("HchhPart"), NAMES.length);
        // an extra bar of Tensura's own HUD: under its status frame, wherever and however big the player put it
        var status = io.github.manasmods.tensura.handler.client.OverlayHandler.STATUS_LAYER;
        float k = status.getWidth() > 0 ? status.getWidth() / 150f : 1f;
        float left = status.getWidth() > 0 ? status.getPosX() : 2f, top = status.getWidth() > 0 ? status.getBottom() + 1 : 2f;
        boolean moved = com.newuniverse.nusmp.client.ui.move.GuiMove.apply(g, "hchh_hud", Math.round(left), Math.round(top), Math.round(150 * k), Math.round(34 * k));
        g.pose().pushPose();
        g.pose().translate(left, top, 0);
        g.pose().scale(k, k, 1f);
        long now = net.minecraft.Util.getMillis();
        int frame = (int) (now / 90 % 8), w = Math.abs(heat) * 60 / 100;
        boolean danger = Math.abs(heat) >= 60, blink = danger && now / 250 % 2 == 0;
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(FRAME, 0, 0, 0, 0, 150, 22, 150, 22);
        if (heat < 0) g.blit(ICE, 84 - w, 6, 60 - w, frame * 10, w, 10, 60, 80);
        if (heat > 0) g.blit(FIRE, 84, 6, 0, frame * 10, w, 10, 60, 80);
        if (blink) g.fill(heat < 0 ? 84 - w : 84, 6, heat < 0 ? 84 : 84 + w, 16, 0x50FFFFFF);
        g.fill(83, 3, 85, 19, 0xFFFFFFFF);
        if (heat <= -35) {                                       // frost creeps over the frame
            g.setColor(1f, 1f, 1f, Math.min(1f, (-heat - 30) / 40f));
            g.blit(CRYSTALS, 22, 0, 0, 0, 40, 22, 40, 22);
            g.setColor(1f, 1f, 1f, 1f);
        }
        if (heat >= 35) for (int n = 0; n < (danger ? 5 : 3); n++) {       // flames lick off the hot end
            int at = (int) ((now / 80 + n * 3) % 8);
            g.blit(FLAMES, 84 + n * 12 - (danger ? 4 : 0), -6, 14, 14, at * 32, 0, 32, 32, 256, 32);
        }
        String state = heat >= 60 ? "OVERHEAT" : heat <= -60 ? "FREEZING" : heat > 0 ? "HOT" : heat < 0 ? "COLD" : "EVEN";
        int tint = heat > 0 ? 0xFFFFA640 : heat < 0 ? 0xFF9CD8FF : 0xFF8CE89A;
        g.drawString(mc.font, NAMES[part], 25, 22, part <= 2 ? 0xFF9CD8FF : 0xFFFFA640, true);
        String right = state;   // no number: the bar shows the amount, and it ran into the move name
        g.drawString(mc.font, right, 146 - mc.font.width(right), 22, blink ? 0xFFFFFFFF : tint, true);
        g.pose().popPose();
        com.newuniverse.nusmp.client.ui.move.GuiMove.end(g, moved);
    }
}
