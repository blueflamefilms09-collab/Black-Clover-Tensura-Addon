package com.newuniverse.nusmp.client.hchh;

import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/** The small heat bar, lower left: ice grows downward, fire upward, the selected move's icon beside it. Draws only. */
public final class HchhClient {
    private HchhClient() {}

    private static final String[] NAMES = {"Ice Path", "Ice Wall", "Frost Grip", "Flame Stream", "Flame Jet", "Warmth"};
    private static final ResourceLocation[] ICONS = icons("ice_path", "ice_wall", "frost_grip", "flame_stream", "flame_jet", "warmth");

    private static ResourceLocation[] icons(String... ids) {
        var out = new ResourceLocation[ids.length];
        for (int n = 0; n < ids.length; n++) out[n] = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/skill/hchh/" + ids[n] + ".png");
        return out;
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
        int heat = tag.getInt("HchhHeat"), part = Math.floorMod(tag.getInt("HchhPart"), NAMES.length), x = 44, mid = g.guiHeight() - 62;
        boolean moved = com.newuniverse.nusmp.client.ui.move.GuiMove.apply(g, "hchh_hud", x - 1, mid - 31, 120, 63);
        g.fill(x, mid - 31, x + 9, mid + 32, 0xD0101418);
        g.fill(x + 1, mid - 30, x + 8, mid + 31, 0xFF1C242C);
        int h = Math.round(Math.abs(heat) * 0.3f);
        if (heat > 0) g.fill(x + 1, mid - h, x + 8, mid, heat >= 60 ? 0xFFFF3A1E : 0xFFFF8A2A);
        if (heat < 0) g.fill(x + 1, mid + 1, x + 8, mid + 1 + h, heat <= -60 ? 0xFF2F86E8 : 0xFF8FD0FF);
        g.fill(x - 1, mid, x + 10, mid + 1, 0xFFFFFFFF);
        boolean ice = part <= 2;
        g.blit(ICONS[part], x + 13, mid - 10, 20, 20, 0, 0, 32, 32, 32, 32);
        g.renderOutline(x + 12, mid - 11, 22, 22, ice ? 0xFF8FD0FF : 0xFFFF8A2A);
        g.drawString(mc.font, NAMES[part], x + 38, mid - 8, 0xFFFFFFFF, true);
        g.drawString(mc.font, (heat > 0 ? "Hot " : heat < 0 ? "Cold " : "Even ") + (heat == 0 ? "" : Math.abs(heat)), x + 38, mid + 2, heat > 0 ? 0xFFFF8A2A : heat < 0 ? 0xFF8FD0FF : 0xFF7CE08A, true);
        com.newuniverse.nusmp.client.ui.move.GuiMove.end(g, moved);
    }
}
