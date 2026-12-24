package com.newuniverse.nusmp.client.shishou.system;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.client.ui.move.GuiMove;
import com.newuniverse.nusmp.core.magic.profile.SafeCast;
import com.newuniverse.nusmp.shishou.ShishouNet;
import com.newuniverse.nusmp.shishou.system.AuthorityRules;
import com.newuniverse.nusmp.shishou.system.SystemNet;
import com.newuniverse.nusmp.shishou.system.SystemState;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: the System's bar on the screen: the name and rank, her Authority in the Forge GUI frame and gauge, and a thin mastery line under it, with the Potential Release / Transfer countdown when one runs. The server sends
 * the numbers to the wielder about every five seconds ({@link SystemNet.Hud}); this only draws them (three small bars and a few strings), hides itself when the numbers are stale (no wielder), when the System
 * window is open or the GUI is hidden, and sits in the shared right-hand HUD column. Never decides anything.
 */
public final class SystemHud {
    private SystemHud() {}

    private static final ResourceLocation FRAME = tex("bar_frame_s");                       // the bar art scaled down with a real filter (tools/shishou/gen_hud_bar.py)
    private static final int W = 128, H = 34, STALE = 400;
    private static SystemNet.Hud hud;
    private static long at;

    private static ResourceLocation tex(String n) { return ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "textures/gui/system/hud/" + n + ".png"); }

    /** Is the merged panel on screen (fresh numbers from the server)? */
    public static boolean showing() { return current() != null; }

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

    /** One bar, 128 x 11: a dark track and the fill inside the frame's own opening (measured on the art; its ends tuck behind the two gems), then the frame over them. */
    private static void bar(GuiGraphics g, int x, int y, float share, int top, int bottom) {
        int fw = Math.round(112 * Math.max(0f, Math.min(1f, share)));
        g.fill(x + 8, y + 2, x + 120, y + 9, 0xC00A1022);
        if (fw > 0) {
            g.fillGradient(x + 8, y + 2, x + 8 + fw, y + 9, top, bottom);
            g.fill(x + 8, y + 3, x + 8 + fw, y + 4, 0x55FFFFFF);
        }
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(FRAME, x, y, W, 11, 0, 0, 384, 33, 384, 33);
    }

    /** A row that is too long shrinks to the panel's width instead of losing its end. */
    private static void fitted(GuiGraphics g, net.minecraft.client.gui.Font font, String line, int x, int y) {
        float k = Math.min(1f, (W - 4) / (float) Math.max(1, font.width(line)));
        g.pose().pushPose();
        g.pose().translate(x, y + 4 * (1f - k), 0f);
        g.pose().scale(k, k, 1f);
        g.drawString(font, line, 0, 0, 0xFFCFE6F5, true);
        g.pose().popPose();
    }

    private static final ResourceLocation RING = tex("ring_s");
    private static final int CW = 96, CH = 31;

    private static void small(GuiGraphics g, net.minecraft.client.gui.Font font, String line, float right, float x, float y, int colour) {
        float k = Math.min(0.75f, (CW - 2) / (float) Math.max(1, font.width(line)));
        g.pose().pushPose();
        g.pose().translate(right > 0 ? right - font.width(line) * k : x, y, 0f);
        g.pose().scale(k, k, 1f);
        g.drawString(font, line, 0, 0, colour, true);
        g.pose().popPose();
    }

    private static void thin(GuiGraphics g, int y, float share, int top, int bottom) {
        int x = 33, w = CW - x - 1, fw = Math.round(w * Math.max(0f, Math.min(1f, share)));
        g.fill(x - 1, y - 1, x + w + 1, y + 4, 0xFF8C6A2C);                                            // a thin gold edge, like the ring
        g.fill(x, y, x + w, y + 3, 0xFF0A1022);
        if (fw > 0) {
            g.fillGradient(x, y, x + fw, y + 3, top, bottom);
            g.fill(x, y, x + fw, y + 1, 0x55FFFFFF);
        }
    }

    /** The small display (owner: the panel took too much of the corner): the sword's level (the System's rank without the sword) in the ring, then authority, experience and mana as three thin bars. */
    private static void compact(GuiGraphics g, Minecraft mc, SystemNet.Hud h) {
        ShishouNet.Sync s = com.newuniverse.nusmp.client.shishou.ShishouClientState.state();
        List<String> more = new ArrayList<>();
        if (s != null) com.newuniverse.nusmp.client.shishou.ShishouHud.rows(mc.font, s, more);
        int total = CH + more.size() * 8;
        String id = com.newuniverse.nusmp.client.shishou.ShishouHud.MOVE_ID;
        int[] spot = com.newuniverse.nusmp.client.hud.HudDock.take(com.newuniverse.nusmp.client.hud.HudDock.Side.RIGHT, g.guiWidth(), g.guiHeight(), CW, total, new int[]{g.guiWidth() - CW - 6, g.guiHeight() - total - 40});
        if (GuiMove.hidden(id)) return;
        boolean moved = GuiMove.begin(g, id, spot[0], spot[1], CW, total, spot[0] + CW, spot[1] + total);
        g.pose().pushPose();
        g.pose().translate(spot[0], spot[1], 0f);
        var font = mc.font;
        g.fill(14, 0, CW, total, 0x800A1022);                                                            // a thin dark sheet, so the letters read over a bright weapon or snow
        g.fill(5, 4, 23, 23, 0xB00A1022);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(RING, 0, 0, 28, 29, 0, 0, 84, 88, 84, 88);
        String level = String.valueOf(s == null ? h.rank() : s.level());
        g.drawString(font, level, 14 - font.width(level) / 2, 9, 0xFFEFE589, true);
        boolean counting = h.releaseSecs() > 0 || h.authoritySecs() > 0;
        String left = h.releaseSecs() > 0 ? "Release " + h.releaseSecs() + " s" : h.authoritySecs() > 0 ? "Transfer " + h.authoritySecs() + " s" : h.authLocked() ? "Locked" : "Rank " + h.rank();
        small(g, font, left, 0, 32, 1, counting ? 0xFFFFD37A : h.authLocked() ? 0xFF9FB8D8 : 0xFFE8F4FF);
        thin(g, 10, h.authority() / (float) AuthorityRules.MAX, h.authLocked() ? 0xFF9FB8D8 : 0xFFFFF3C4, h.authLocked() ? 0xFF56708F : 0xFFE0A030);
        if (s != null) {
            boolean low = (s.flags() & ShishouNet.Sync.F_LOW) != 0;
            small(g, font, String.valueOf(s.mana()), CW - 1, 0, 1, low ? 0xFFFF7A7A : 0xFF6FC0FF);
            thin(g, 17, s.expShare() / 100f, 0xFFD3A6FF, 0xFF7A3FE0);
            thin(g, 24, s.maxMana() <= 0 ? 0f : s.mana() / (float) s.maxMana(), low ? 0xFFFF8A8A : 0xFF7FD8FF, low ? 0xFFB02A2A : 0xFF1F5FD8);
            int y = CH + 1;
            for (String line : more) { small(g, font, line.startsWith("Ability: ") ? line.substring(9) : line, 0, 1, y, 0xFFCFE6F5); y += 8; }
        }
        g.pose().popPose();
        GuiMove.end(g, moved);
    }

    private static void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        SystemNet.Hud h = hud;
        if (h == null || mc.player == null || mc.level == null || mc.options.hideGui || mc.screen instanceof SystemScreen) return;
        if (mc.level.getGameTime() - at > STALE) { hud = null; return; }
        if (com.newuniverse.nusmp.client.multiverse.MultiverseClientConfig.get(com.newuniverse.nusmp.client.multiverse.MultiverseClientConfig.COMPACT_SHINSO)) { compact(g, mc, h); return; }
        // one panel (owner): while the sword is held its level, experience, mana, skill and appraisal hang under the System's own bar, in the same frames; the movable id is the sword HUD's
        ShishouNet.Sync s = com.newuniverse.nusmp.client.shishou.ShishouClientState.state();
        List<String> more = new ArrayList<>();
        if (s != null) com.newuniverse.nusmp.client.shishou.ShishouHud.rows(mc.font, s, more);
        boolean mastery = h.masteryPct() < 100;
        int total = H + (mastery ? 11 : 0) + (s == null ? 0 : 68 + more.size() * 10);                                  // the sword block starts a clear gap under the Authority line
        int[] spot = com.newuniverse.nusmp.client.hud.HudDock.take(com.newuniverse.nusmp.client.hud.HudDock.Side.RIGHT, g.guiWidth(), g.guiHeight(), W, total, new int[]{g.guiWidth() - W - 6, g.guiHeight() - total - 40});
        int x = spot[0], y = spot[1];
        if (GuiMove.hidden(com.newuniverse.nusmp.client.shishou.ShishouHud.MOVE_ID)) return;
        boolean moved = GuiMove.begin(g, com.newuniverse.nusmp.client.shishou.ShishouHud.MOVE_ID, x, y, W, total, x + W, y + total);
        boolean lady = h.stage() >= SystemState.STAGE_LADY;
        var font = mc.font;
        String name = lady ? "System Lady" : "Shinso System";
        g.drawString(font, name, x + 2, y, 0xFFE8F4FF, true);
        String rank = "Rank " + h.rank();
        g.drawString(font, rank, x + W - 2 - font.width(rank), y, 0xFFEFE589, true);
        int by = y + 11;
        bar(g, x, by, h.authority() / (float) AuthorityRules.MAX, 0xFFFFF3C4, 0xFFE0A030);
        String t = h.releaseSecs() > 0 ? "Release " + h.releaseSecs() + " s" : h.authoritySecs() > 0 ? "Transfer " + h.authoritySecs() + " s" : h.authLocked() ? "Authority locked" : "Authority " + h.authority();
        g.drawString(font, t, x + 2, by + 14, h.authLocked() ? 0xFF9FB8D8 : 0xFFFFD37A, true);
        int top = y + H + 6;
        if (mastery) {                                                                                    // it stood here as a bare "80%" (owner: nobody could tell what it was)
            g.drawString(font, "System mastery " + h.masteryPct() + "%", x + 2, by + 25, 0xFFEFE589, true);
            top += 11;
        }
        if (s != null) {
            g.fill(x + 2, top, x + W - 2, top + 1, 0x66B89A4A);                                             // a gold rule between her block and the sword's
            int sy = top + 4;
            boolean low = (s.flags() & ShishouNet.Sync.F_LOW) != 0;
            g.drawString(font, "Shishou", x + 2, sy, 0xFFE8F4FF, true);                                       // built like her block: name and level, then each bar with its own number under it, in its colour
            String lv = "Level " + s.level();
            g.drawString(font, lv, x + W - 2 - font.width(lv), sy, 0xFFEFE589, true);
            g.drawString(font, "XP " + s.expShare() + "%", x + 2, sy + 23, 0xFFD3A6FF, true);
            String mana = "Mana " + s.mana() + " / " + s.maxMana();
            bar(g, x, sy + 10, s.expShare() / 100f, 0xFFD3A6FF, 0xFF7A3FE0);
            bar(g, x, sy + 34, s.maxMana() <= 0 ? 0f : s.mana() / (float) s.maxMana(), low ? 0xFFFF8A8A : 0xFF7FD8FF, low ? 0xFFB02A2A : 0xFF1F5FD8);
            g.drawString(font, mana, x + 2, sy + 47, low ? 0xFFFF7A7A : 0xFF6FC0FF, true);                       // under its bar with its name (owner), like the Authority line
            int ry = sy + 58;
            for (String line : more) { fitted(g, font, line, x + 2, ry); ry += 10; }
        }
        GuiMove.end(g, moved);
    }
}
