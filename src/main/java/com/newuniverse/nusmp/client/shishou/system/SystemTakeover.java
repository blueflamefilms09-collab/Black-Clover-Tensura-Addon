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
        int w = g.guiWidth(), bh = 28, bw = Math.min(w - 12, 214), x0 = (w - bw) / 2, x1 = x0 + bw, y0 = (int) (-bh + (bh + 4) * ease), y1 = y0 + bh;
        Font font = mc.font;
        g.fillGradient(x0, y0, x1, y1, argb(0x0B1530, 0.9f), argb(0x070E22, 0.9f));                          // a small pill at the top centre
        g.renderOutline(x0, y0, bw, bh, argb(0x78DCF5, 0.9f));
        g.renderOutline(x0 + 2, y0 + 2, bw - 4, bh - 4, argb(0xEFE589, 0.35f));
        float t = (now % 4000L) / 4000f;
        int sx = x0 + (int) (bw * t);
        g.fill(Math.max(x0 + 2, sx - 16), y0 + 1, Math.min(x1 - 2, sx + 16), y0 + 2, argb(0xFFFFFF, 0.55f));  // shimmer along the top edge
        int ps = 20, px = x0 + 5, py = y0 + 4;                                                                // her face from the skin in a gold frame
        g.fill(px - 1, py - 1, px + ps + 1, py + ps + 1, argb(0xEFE589, 0.9f));
        g.fill(px, py, px + ps, py + ps, argb(0x0E1E40, 1f));
        g.blit(SKIN, px, py, ps, ps, 8f, 8f, 8, 8, 64, 64);
        g.blit(SKIN, px, py, ps, ps, 40f, 8f, 8, 8, 64, 64);
        int tx0 = px + ps + 6, tw = x1 - tx0 - 6;
        g.drawString(font, "AUTHORITY", tx0, y0 + 5, 0xFF78DCF5, true);
        String left = secsLeft + " s";
        g.drawString(font, left, x1 - 6 - font.width(left), y0 + 5, 0xFFA8F0D0, true);
        float f = Math.max(0f, Math.min(1f, h.authority() / (float) AuthorityRules.MAX));
        g.fill(tx0, y0 + 17, tx0 + tw, y0 + 22, argb(0x0A1236, 1f));
        g.fill(tx0, y0 + 17, tx0 + (int) (tw * f), y0 + 22, argb(0x78DCF5, 0.95f));
        g.renderOutline(tx0, y0 + 17, tw, 5, argb(0x78DCF5, 0.7f));
    }
}
