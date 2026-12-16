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

    private int cardH() { return Math.max(40, Math.min(84, (height - 28 - 112 - 8) / 2)); }

    private void reveal(GuiGraphics g, int cx) {
        GachaNet.Reveal r = GachaClient.reveal();
        if (r == null) return;
        float t = GachaClient.revealSeconds();
        List<GachaNet.Result> l = r.results();
        int n = l.size(), h = 58, w = GachaArt.width(h), x0 = cx - n * (w + 4) / 2;
        for (int i = 0; i < n; i++) {
            float k = Math.max(0f, Math.min(1f, (t - i * 0.25f) / 0.6f));
            if (k <= 0f) continue;
            GachaNet.Result res = l.get(i);
            int col = COL[Math.min(8, res.rarity())];
            int x = x0 + i * (w + 4), y = 46;
            int glow = (int) (70 * (1f - k) + 40) << 24;
            g.fill(x - 3, y - 3, x + w + 3, y + h + 3, glow | (col & 0xFFFFFF));
            int idx = res.card();
            boolean face = k >= 0.5f && idx >= 0 && idx < GachaCards.ALL.size();                     // the back turns to the face halfway (a flip that squeezes the width)
            int cw = Math.max(2, (int) (w * Math.abs(2f * k - 1f)));
            net.minecraft.resources.ResourceLocation tex = face ? GachaArt.face(GachaCards.ALL.get(idx).id()) : GachaArt.BACK;
            g.blit(tex, x + (w - cw) / 2, y, cw, h, 0f, 0f, 640, 896, 1024, 1024);
            if (k >= 1f) g.drawCenteredString(font, res.got() == 0 ? "NEW" : res.got() == 1 ? "+STAR" : res.got() == 2 ? "+SHARDS" : "", x + w / 2, y + h + 2, 0xFFFFE070);
        }
    }

    private void collection(GuiGraphics g, GachaNet.View v, int mx, int my) {
        int h = cardH(), w = GachaArt.width(h), step = w + 6, perRow = Math.max(4, Math.min(8, (width - 16) / step)), x0 = width / 2 - perRow * step / 2 + 3, y0 = 112;
        for (int i = 0; i < GachaCards.ALL.size(); i++) {
            GachaCards.Card c = GachaCards.ALL.get(i);
            int x = x0 + (i % perRow) * step, y = y0 + (i / perRow) * (h + 14);
            GachaNet.Slot s = v != null && i < v.slots().size() ? v.slots().get(i) : null;
            boolean own = s != null && s.stars() >= 0;
            int col = COL[c.rarity().ordinal()];
            GachaArt.draw(g, own ? GachaArt.face(c.id()) : GachaArt.BACK, x, y, h);
            boolean sel = v != null && v.selected() == i;
            g.renderOutline(x - 1, y - 1, w + 2, h + 2, sel ? 0xFFFFFFFF : 0xFF000000 | (own ? col : 0x404040));
            String line = own ? "*".repeat(Math.max(0, s.stars())) + (s.active() ? " OUT" : s.recoverSecs() > 0 ? " " + s.recoverSecs() + "s" : "") : "???";
            g.drawCenteredString(font, line, x + w / 2, y + h + 2, own ? (s.active() ? 0xFF7CFF9C : 0xFFFFD070) : 0xFF606060);
        }
        int hov = cardAt(mx, my);
        if (hov >= 0) {                                                                                  // a large preview and the facts of the card under the mouse (or the selected one)
            drawDetail(g, v, hov);
        } else if (v != null && v.selected() >= 0) drawDetail(g, v, v.selected());
    }

    private void drawDetail(GuiGraphics g, GachaNet.View v, int i) {
        if (width < 560 || i < 0 || i >= GachaCards.ALL.size()) return;
        GachaCards.Card c = GachaCards.ALL.get(i);
        GachaNet.Slot s = v != null && i < v.slots().size() ? v.slots().get(i) : null;
        boolean own = s != null && s.stars() >= 0;
        int h = Math.min(190, height - 60), x = 10, y = 40;
        GachaArt.draw(g, own ? GachaArt.face(c.id()) : GachaArt.BACK, x, y, h);
        int ty = y + h + 4, col = COL[c.rarity().ordinal()];
        if (own) {
            g.drawString(font, c.name(), x, ty, 0xFF000000 | col, false);
            g.drawString(font, NAME[c.rarity().ordinal()] + "  Lv " + c.level() + "  " + ROLE[Math.max(0, Math.min(4, c.role()))], x, ty + 10, 0xFFC8C8E0, false);
        } else g.drawString(font, "Not won yet", x, ty, 0xFF808080, false);
    }

    private static final String[] ROLE = {"Warrior", "Mage", "Archer", "Tank", "Healer"};

    private int cardAt(double mx, double my) {
        int h = cardH(), w = GachaArt.width(h), step = w + 6, perRow = Math.max(4, Math.min(8, (width - 16) / step)), x0 = width / 2 - perRow * step / 2 + 3, y0 = 112;
        for (int i = 0; i < GachaCards.ALL.size(); i++) {
            int x = x0 + (i % perRow) * step, y = y0 + (i / perRow) * (h + 14);
            if (mx >= x && mx < x + w && my >= y && my < y + h) return i;
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int i = cardAt(mx, my);
        if (i >= 0) { ask(GachaNet.SELECT, i); ask(GachaNet.OPEN, 0); return true; }               // selecting only picks the card: it never spends or summons anything
        return super.mouseClicked(mx, my, button);
    }
}
