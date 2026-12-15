package com.newuniverse.nusmp.client.gacha;

import com.newuniverse.nusmp.gacha.GachaCards;
import com.newuniverse.nusmp.gacha.GachaNet;
import com.newuniverse.nusmp.gacha.GachaRules;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/**
 * Why (6.11.0): the Gift's screen. Top: the reveal of the last roll (cards flip in one by one, glowing in their rarity colour); middle: the collection (click a card to pick it, grey = not won, dark = recovering); bottom:
 * Roll, Roll x10, Summon or Recall, and the order. It only asks; the server decides and sends the card back. Not seen in a running game by its author.
 */
public class GachaScreen extends Screen {
    private static final int[] COL = {0x707070, 0xB0B0B0, 0x6EC86E, 0x4A9BFF, 0xB070FF, 0xFFB030, 0xFF6A3C, 0xFF3C78, 0xFFFFFF};
    private static final String[] NAME = {"E", "N", "R", "SR", "SSR", "SSSR", "UR", "SUR", "EX"};
    private static final String[] ORDERS = {"Follow", "Guard", "Assist", "Stay"};

    public GachaScreen() { super(Component.literal("Unlimited Gacha")); }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) { }

    @Override
    protected void init() {
        int cx = width / 2, y = height - 28;
        addRenderableWidget(Button.builder(Component.literal("Roll"), b -> ask(GachaNet.ROLL, 0)).bounds(cx - 160, y, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Roll x10"), b -> ask(GachaNet.ROLL10, 0)).bounds(cx - 85, y, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Summon"), b -> { var v = GachaClient.view(); if (v != null) ask(GachaNet.SUMMON, v.selected()); }).bounds(cx - 10, y, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Recall"), b -> { var v = GachaClient.view(); if (v != null) ask(GachaNet.RECALL, v.selected()); }).bounds(cx + 65, y, 50, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Order"), b -> { var v = GachaClient.view(); if (v != null) ask(GachaNet.ORDER, (v.order() + 1) % 4); }).bounds(cx + 120, y, 50, 20).build());
        ask(GachaNet.OPEN, 0);
    }

    private static void ask(int kind, int arg) { PacketDistributor.sendToServer(new GachaNet.Req(kind, arg)); }

    private int gridX() { return width / 2 - 4 * 62; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        g.fill(0, 0, width, height, 0xD0080614);
        GachaNet.View v = GachaClient.view();
        int cx = width / 2;
        g.drawCenteredString(font, "Unlimited Gacha", cx, 8, 0xFFE9B0);
        if (v != null) {
            g.drawCenteredString(font, "Mana density " + v.density() + "/6 (top rarity " + NAME[GachaRules.cap(v.density())] + ")   Rolls left " + v.rollsLeft() + "   Fate Shards " + v.shards()
                    + "   MP " + v.mana() + "/" + v.maxMana() + "   Order: " + ORDERS[v.order() % 4] + (v.cooldownSecs() > 0 ? "   Ready in " + v.cooldownSecs() + " s" : ""), cx, 22, 0xB8C4FF);
            g.drawCenteredString(font, "UR pity " + v.pityUr() + "/" + GachaRules.UR_HARD_PITY + "   SUR pity " + v.pitySur() + "/" + GachaRules.SUR_HARD_PITY, cx, 33, 0x8890B8);
        }
        reveal(g, cx);
        collection(g, v, mx, my);
        super.render(g, mx, my, partial);
    }

    private void reveal(GuiGraphics g, int cx) {
        GachaNet.Reveal r = GachaClient.reveal();
        if (r == null) return;
        float t = GachaClient.revealSeconds();
        List<GachaNet.Result> l = r.results();
        int n = l.size(), w = 70, x0 = cx - n * (w + 4) / 2;
        for (int i = 0; i < n; i++) {
            float k = Math.max(0f, Math.min(1f, (t - i * 0.25f) / 0.35f));
            if (k <= 0f) continue;
            GachaNet.Result res = l.get(i);
            int col = COL[Math.min(8, res.rarity())];
            int x = x0 + i * (w + 4), h = (int) (44 * k), y = 50 + (44 - h) / 2;
            int glow = (int) (70 * (1f - k) + 40) << 24;
            g.fill(x - 3, y - 3, x + w + 3, y + h + 3, glow | (col & 0xFFFFFF));
            g.fill(x, y, x + w, y + h, 0xFF14102A);
            g.renderOutline(x, y, w, h, 0xFF000000 | col);
            if (k >= 1f) {
                g.drawCenteredString(font, NAME[Math.min(8, res.rarity())], x + w / 2, y + 4, 0xFF000000 | col);
                String nm = res.name().length() > 12 ? res.name().substring(0, 11) + "." : res.name();
                g.drawCenteredString(font, nm, x + w / 2, y + 17, 0xFFFFFFFF);
                g.drawCenteredString(font, res.got() == 0 ? "NEW" : res.got() == 1 ? "+STAR" : res.got() == 2 ? "+SHARDS" : "", x + w / 2, y + 30, 0xFFFFE070);
            }
        }
    }

    private void collection(GuiGraphics g, GachaNet.View v, int mx, int my) {
        int x0 = gridX(), y0 = 108;
        for (int i = 0; i < GachaCards.ALL.size(); i++) {
            GachaCards.Card c = GachaCards.ALL.get(i);
            int x = x0 + (i % 4) * 124, y = y0 + (i / 4) * 40;
            GachaNet.Slot s = v != null && i < v.slots().size() ? v.slots().get(i) : null;
            boolean own = s != null && s.stars() >= 0;
            int col = COL[c.rarity().ordinal()];
            g.fill(x, y, x + 120, y + 36, own ? 0xFF1A1632 : 0xFF0E0C1A);
            g.renderOutline(x, y, 120, 36, (v != null && v.selected() == i ? 0xFFFFFFFF : 0xFF000000 | (own ? col : 0x404040)));
            g.drawString(font, own ? c.name() : "???", x + 4, y + 4, own ? 0xFF000000 | col : 0xFF606060, false);
            g.drawString(font, NAME[c.rarity().ordinal()] + "  Lv " + c.level(), x + 4, y + 15, own ? 0xFFC8C8E0 : 0xFF505050, false);
            if (own) g.drawString(font, "*".repeat(s.stars()) + (s.active() ? " OUT" : s.recoverSecs() > 0 ? " recovering " + s.recoverSecs() + "s" : ""), x + 4, y + 25, s.active() ? 0xFF7CFF9C : 0xFFFFD070, false);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x0 = gridX(), y0 = 108;
        for (int i = 0; i < GachaCards.ALL.size(); i++) {
            int x = x0 + (i % 4) * 124, y = y0 + (i / 4) * 40;
            if (mx >= x && mx < x + 120 && my >= y && my < y + 36) { ask(GachaNet.SELECT, i); ask(GachaNet.OPEN, 0); return true; }
        }
        return super.mouseClicked(mx, my, button);
    }
}
