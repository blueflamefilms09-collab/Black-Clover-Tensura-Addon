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

    private static void bar(GuiGraphics g, int x, int y, float share, int top, int bottom) {
        g.blit(FRAME, x, y, W, 9, 0, 0, 738, 66, 738, 66);
        int fw = (int) ((W - 7) * Math.max(0f, Math.min(1f, share)));
        if (fw > 0) g.fillGradient(x + 3, y + 2, x + 3 + fw, y + 7, top, bottom);
    }

    private static void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        SystemNet.Hud h = hud;
        if (h == null || mc.player == null || mc.level == null || mc.options.hideGui || mc.screen instanceof SystemScreen) return;
        if (mc.level.getGameTime() - at > STALE) { hud = null; return; }
        // one panel (owner): while the sword is held its level, experience, mana, skill and appraisal hang under the System's own bar, in the same frames; the movable id is the sword HUD's
        ShishouNet.Sync s = com.newuniverse.nusmp.client.shishou.ShishouClientState.state();
        List<String> more = new ArrayList<>();
        if (s != null) com.newuniverse.nusmp.client.shishou.ShishouHud.rows(mc.font, s, more);
        int total = H + (s == null ? 0 : 43 + more.size() * 10);                                  // the sword block starts a clear gap under the Authority line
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
        if (s != null) {
            g.fill(x + 2, y + 36, x + W - 2, y + 37, 0x66B89A4A);                                             // a gold rule between her block and the sword's
            int sy = y + 40;
            boolean low = (s.flags() & ShishouNet.Sync.F_LOW) != 0;
            g.drawString(font, "Shishou Lv " + s.level(), x + 2, sy, 0xFFD9B8FF, true);                        // each thing its own colour (owner): her gold, XP violet, mana blue
            String mana = s.mana() + " / " + s.maxMana();
            g.drawString(font, mana, x + W - 2 - font.width(mana), sy, low ? 0xFFFF7A7A : 0xFF6FC0FF, true);
            bar(g, x, sy + 10, s.expShare() / 100f, 0xFFD3A6FF, 0xFF7A3FE0);
            bar(g, x, sy + 21, s.maxMana() <= 0 ? 0f : s.mana() / (float) s.maxMana(), low ? 0xFFFF8A8A : 0xFF7FD8FF, low ? 0xFFB02A2A : 0xFF1F5FD8);
            int ry = sy + 33;
            for (String line : more) { g.drawString(font, font.plainSubstrByWidth(line, W - 4), x + 2, ry, 0xFFCFE6F5, true); ry += 10; }
        }
        GuiMove.end(g, moved);
    }
}
