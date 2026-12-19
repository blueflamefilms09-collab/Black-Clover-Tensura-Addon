package com.newuniverse.nusmp.client.shishou.system;

import com.newuniverse.nusmp.core.magic.profile.SafeCast;
import com.newuniverse.nusmp.shishou.system.AuthorityRules;
import com.newuniverse.nusmp.shishou.system.SystemNet;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Why (owner, 2026-12-18): the pop-up of the System Lady taking control is a designed panel, not a little picture floating in front of you. While her Authority acts (the server's HUD numbers say so:
 * {@link SystemNet.Hud#authoritySecs()}) a full-width banner slides in at the top of the screen: her portrait (head and hair from her skin) in a gold frame with a turning halo, "AUTHORITY TRANSFER" and the
 * seconds left, her line in a text box (the line changes every few seconds), her Authority gauge, a shimmer line and gold teeth along the edge. Pure drawing from a few statics: about thirty fills, three
 * strings and one blit per frame, nothing allocated, nothing decided, nothing drawn when the GUI is hidden or a screen is open. Fixed in place (see GuiMoveRegistry: a banner across the whole width has
 * nothing to move).
 */
public final class SystemTakeover {
    private SystemTakeover() {}

    private static final ResourceLocation SKIN = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/system_lady/skin_v2.png");
    private static final String[] LINES = {"Requesting authority... Received. Sit back, Master.", "Taking the controls. Do try to look dignified while I work.", "Five solutions, one coordinate.",
            "Predicted. Handled.", "Do not mind me. Just fixing your fight.", "You keep your feet. I will keep your enemies."};
    private static long shownSince;
    private static boolean active;

    public static void render(GuiGraphics g, DeltaTracker delta) { SafeCast.client("shishou.system_takeover", () -> draw(g)); }

    private static int argb(int rgb, float al) { return (Math.max(0, Math.min(255, (int) (al * 255))) << 24) | (rgb & 0xFFFFFF); }

    private static void draw(GuiGraphics g) {
        SystemNet.Hud h = SystemHud.current();
        Minecraft mc = Minecraft.getInstance();
        int secsLeft = h == null ? 0 : h.authoritySecs() - (int) (SystemHud.ageTicks() / 20L);                   // the numbers come every few seconds: count down in between
        if (h == null || secsLeft <= 0 || mc.player == null || mc.options.hideGui || mc.screen != null) { active = false; return; }
        long now = System.currentTimeMillis();
        if (!active) { active = true; shownSince = now; }
        float in = Math.min(1f, (now - shownSince) / 450f), ease = 1f - (1f - in) * (1f - in) * (1f - in);
        int w = g.guiWidth(), bh = 58, x0 = 6, x1 = w - 6, y0 = (int) (-bh + (bh + 6) * ease), y1 = y0 + bh;
        Font font = mc.font;
        g.fillGradient(x0, y0, x1, y1, argb(0x0B1530, 0.93f), argb(0x070E22, 0.93f));
        g.renderOutline(x0, y0, x1 - x0, bh, argb(0x78DCF5, 0.9f));
        g.renderOutline(x0 + 3, y0 + 3, x1 - x0 - 6, bh - 6, argb(0xEFE589, 0.45f));
        for (int tx = x0 + 6; tx < x1 - 12; tx += 24) { g.fill(tx, y1 - 2, tx + 12, y1, argb(0xEFE589, 0.8f)); g.fill(tx + 3, y1 - 4, tx + 9, y1 - 2, argb(0xEFE589, 0.8f)); }       // gold teeth along the lower edge
        float t = (now % 4000L) / 4000f;
        int sx = x0 + (int) ((x1 - x0) * t);                                                                  // a shimmer that runs along the top edge
        g.fill(Math.max(x0 + 2, sx - 30), y0 + 1, Math.min(x1 - 2, sx + 30), y0 + 3, argb(0xFFFFFF, 0.55f));
        // portrait: a gold frame, a glow, her face and hair from the skin, a halo that turns
        int px = x0 + 10, py = y0 + 7, ps = 44;
        double pulse = 0.5 + 0.5 * Math.sin(now / 350.0);
        g.fill(px - 5, py - 5, px + ps + 5, py + ps + 5, argb(0x78DCF5, (float) (0.12 + 0.12 * pulse)));
        g.fill(px - 2, py - 2, px + ps + 2, py + ps + 2, argb(0xEFE589, 0.9f));
        g.fill(px, py, px + ps, py + ps, argb(0x0E1E40, 1f));
        g.blit(SKIN, px, py, ps, ps, 8f, 8f, 8, 8, 64, 64);
        g.blit(SKIN, px, py, ps, ps, 40f, 8f, 8, 8, 64, 64);
        int hx = px + ps / 2, hy = py - 1, hw = 16 + (int) (3 * Math.sin(now / 500.0));
        g.fill(hx - hw, hy - 1, hx + hw, hy + 1, argb(0xFFFFFF, 0.95f));                                      // her halo, breathing
        g.fill(hx - hw + 4, hy - 3, hx + hw - 4, hy - 1, argb(0xFFFFFF, 0.4f));
        // title, seconds, line, gauge
        int tx0 = px + ps + 16, tw = x1 - tx0 - 14;
        g.drawString(font, "AUTHORITY TRANSFER", tx0, y0 + 8, 0xFF78DCF5, true);
        String left = "She has the controls  " + secsLeft + " s";
        g.drawString(font, left, x1 - 12 - font.width(left), y0 + 8, 0xFFA8F0D0, true);
        g.fill(tx0, y0 + 20, tx0 + tw, y0 + 42, argb(0x0A1836, 1f));
        g.renderOutline(tx0, y0 + 20, tw, 22, argb(0x5A6A90, 1f));
        String line = LINES[(int) ((now / 5000L) % LINES.length)];
        g.drawString(font, "\u300a" + font.plainSubstrByWidth(line, tw - 22) + "\u300b", tx0 + 6, y0 + 27, 0xFFFFFFFF, false);
        float f = Math.max(0f, Math.min(1f, h.authority() / (float) AuthorityRules.MAX));
        g.fill(tx0, y0 + 46, tx0 + 160, y0 + 51, argb(0x0A1236, 1f));
        g.fill(tx0, y0 + 46, tx0 + (int) (160 * f), y0 + 51, argb(0x78DCF5, 0.95f));
        g.renderOutline(tx0, y0 + 46, 160, 5, argb(0x78DCF5, 0.7f));
        String hint = "You keep your body. She steers the fight.";
        g.drawString(font, hint, x1 - 12 - font.width(hint), y0 + 45, 0xFF9FB8D8, false);
    }
}
