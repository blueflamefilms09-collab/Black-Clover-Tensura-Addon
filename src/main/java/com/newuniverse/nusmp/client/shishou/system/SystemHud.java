package com.newuniverse.nusmp.client.shishou.system;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.core.magic.profile.SafeCast;
import com.newuniverse.nusmp.shishou.system.AuthorityRules;
import com.newuniverse.nusmp.shishou.system.SystemNet;
import com.newuniverse.nusmp.shishou.system.SystemState;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Why: the System's bar on the screen: the name and rank, her Authority in the Forge GUI frame and gauge, and a thin mastery line under it, with the Potential Release / Transfer countdown when one runs. The server sends
 * the numbers to the wielder about every five seconds ({@link SystemNet.Hud}); this only draws them (one frame blit, one fill blit, two strings), hides itself when the numbers are stale (no wielder), when the System
 * window is open or the GUI is hidden, and sits in the shared right-hand HUD column. Never decides anything.
 */
public final class SystemHud {
    private SystemHud() {}

    private static final ResourceLocation FRAME = tex("bar_frame"), FILL = tex("bar_fill");
    private static final int W = 128, H = 30, STALE = 400;
    private static SystemNet.Hud hud;
    private static long at;

    private static ResourceLocation tex(String n) { return ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "textures/gui/system/hud/" + n + ".png"); }

    /** The last numbers from the server, or null when stale (the takeover banner reads them). */
    static SystemNet.Hud current() {
        Minecraft mc = Minecraft.getInstance();
        return hud == null || mc.level == null || mc.level.getGameTime() - at > STALE ? null : hud;
    }

    /** Game ticks since the numbers arrived (0 when none). */
    static long ageTicks() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? 0L : Math.max(0L, mc.level.getGameTime() - at);
    }

    static void onHud(SystemNet.Hud h) {
        hud = h;
        Minecraft mc = Minecraft.getInstance();
        at = mc.level == null ? 0L : mc.level.getGameTime();
    }

    public static void render(GuiGraphics g, DeltaTracker delta) { SafeCast.client("shishou.systemhud", () -> draw(g)); }

    private static void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        SystemNet.Hud h = hud;
        if (h == null || mc.player == null || mc.level == null || mc.options.hideGui || mc.screen instanceof SystemScreen) return;
        if (mc.level.getGameTime() - at > STALE) { hud = null; return; }
        int[] spot = com.newuniverse.nusmp.client.hud.HudDock.take(com.newuniverse.nusmp.client.hud.HudDock.Side.RIGHT, g.guiWidth(), g.guiHeight(), W, H, new int[]{g.guiWidth() - W - 6, g.guiHeight() - H - 70});
        int x = spot[0], y = spot[1];
        boolean lady = h.stage() >= SystemState.STAGE_LADY;
        var font = mc.font;
        String name = lady ? "System Lady" : "Shinso System";
        g.drawString(font, name, x + 2, y, 0xFFE8F4FF, true);
        String rank = "Rank " + h.rank();
        g.drawString(font, rank, x + W - 2 - font.width(rank), y, 0xFFEFE589, true);
        int by = y + 11;
        g.blit(FRAME, x, by, W, 12, 0, 0, 738, 66, 738, 66);
        float f = Math.max(0f, Math.min(1f, h.authority() / (float) AuthorityRules.MAX));
        int fw = (int) ((W - 7) * f);
        if (fw > 0) g.blit(FILL, x + 3, by + 3, fw, 6, 0, 0, Math.max(1, (int) (678 * f)), 34, 678, 34);
        String t = h.releaseSecs() > 0 ? "Release " + h.releaseSecs() + " s" : h.authoritySecs() > 0 ? "Transfer " + h.authoritySecs() + " s" : h.authLocked() ? "Authority locked" : "Authority " + h.authority();
        g.drawString(font, t, x + 2, by + 14, h.authLocked() ? 0xFF9FB8D8 : 0xFF7FE8FF, false);
        if (h.masteryPct() < 100) {
            String m = h.masteryPct() + "%";
            g.drawString(font, m, x + W - 2 - font.width(m), by + 14, 0xFFEFE589, false);
        }
    }
}
