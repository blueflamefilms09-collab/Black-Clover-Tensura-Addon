package com.newuniverse.nusmp.client.gacha;

import com.newuniverse.nusmp.gacha.GachaCards;
import com.newuniverse.nusmp.gacha.GachaNet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;

/**
 * Why (6.40.0, owner: "it shouldn't pull up the menu when they do the roll"): the result of a roll made from the skill key, shown as a strip of
 * flipping cards at the top of the screen for a few seconds instead of the full Gacha menu. Client only, no packets; nothing is drawn when idle,
 * at most ten cards (one draw each) for {@link #SHOW_SECONDS} seconds.
 */
public final class GachaRevealHud {
    private GachaRevealHud() {}

    private static final float SHOW_SECONDS = 6f;
    private static final int[] COL = {0x707070, 0xB0B0B0, 0x6EC86E, 0x4A9BFF, 0xB070FF, 0xFFB030, 0xFF6A3C, 0xFF3C78, 0xFFFFFF};
    private static GachaNet.Reveal shown;
    private static long startNs;

    static void init() { NeoForge.EVENT_BUS.addListener(GachaRevealHud::onGui); }

    static void show(GachaNet.Reveal r) { shown = r; startNs = System.nanoTime(); }

    private static void onGui(RenderGuiEvent.Post e) {
        if (shown == null) return;
        Minecraft mc = Minecraft.getInstance();
        float t = (System.nanoTime() - startNs) / 1.0e9f;
        if (t > SHOW_SECONDS || mc.player == null) { shown = null; return; }
        if (mc.screen != null) return;                                           // a menu is open: it draws its own
        GuiGraphics g = e.getGuiGraphics();
        List<GachaNet.Result> l = shown.results();
        int n = l.size(), h = 62, w = GachaArt.width(h), x0 = g.guiWidth() / 2 - n * (w + 4) / 2, y = 24;
        float fadeOut = Math.min(1f, (SHOW_SECONDS - t) / 0.8f);
        for (int i = 0; i < n; i++) {
            float k = Math.max(0f, Math.min(1f, (t - i * 0.25f) / 0.6f));
            if (k <= 0f) continue;
            GachaNet.Result res = l.get(i);
            int col = COL[Math.min(8, res.rarity())], x = x0 + i * (w + 4);
            int a = (int) (90 * fadeOut) << 24;
            g.fill(x - 3, y - 3, x + w + 3, y + h + 3, a | (col & 0xFFFFFF));
            int idx = res.card();
            boolean face = k >= 0.5f && idx >= 0 && idx < GachaCards.ALL.size();
            int cw = Math.max(2, (int) (w * Math.abs(2f * k - 1f)));
            ResourceLocation tex = face ? GachaArt.face(GachaCards.ALL.get(idx).id()) : GachaArt.back(res.rarity());
            g.blit(tex, x + (w - cw) / 2, y, cw, h, 0f, 0f, 640, 896, 1024, 1024);
            if (face && cw == w && GachaCards.isWip(idx)) GachaArt.drawWip(g, x, y, h);
            if (k >= 1f) {
                String line = res.got() == 0 ? "NEW" : res.got() == 1 ? "+STAR" : res.got() == 2 ? "+SHARDS" : res.name();
                var font = mc.font;
                g.drawCenteredString(font, font.plainSubstrByWidth(line, w + 8), x + w / 2, y + h + 3, 0xFFFFE070);
            }
        }
    }
}
